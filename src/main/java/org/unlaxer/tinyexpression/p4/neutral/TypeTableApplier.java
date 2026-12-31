package org.unlaxer.tinyexpression.p4.neutral;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.unlaxer.tinyexpression.p4.neutral.TypeNeutralReader.TypeDecisionException;
import org.unlaxer.tinyexpression.p4.neutral.generated.TinyExpressionNeutralAST;
import org.unlaxer.tinyexpression.p4.neutral.generated.TinyExpressionNeutralAST.*;
import org.unlaxer.tinyexpression.p4.neutral.generated.api.Span;
import org.unlaxer.tinyexpression.types.NoMatchingCase;
import org.unlaxer.tinyexpression.types.RecordFields;
import org.unlaxer.tinyexpression.types.TypeTable;
import org.unlaxer.tinyexpression.types.TypeTable.Candidates;
import org.unlaxer.tinyexpression.types.TypeTable.Input;
import org.unlaxer.tinyexpression.types.TypeTable.Range;
import org.unlaxer.tinyexpression.types.TypeTable.RecordShape;
import org.unlaxer.tinyexpression.types.TypeTable.Type;

/**
 * Checks a type-neutral tree against a {@link TypeTable} and writes the table's types into it (issue
 * #292).
 *
 * <p>One walk, down the parts of the tree, so it always ends. What it writes is what the language
 * already has: a type ({@code as string}), a string for a candidate, a variable with a path for a field, an
 * {@code external} call for a function of the table. {@link TypeNeutralReader} then runs unchanged.
 *
 * <p>Only what involves a type of the table is checked here. Between the language's own types nothing is
 * rejected, so a formula that can be read without the table can be read with it.
 *
 * <p>The Rust twin is {@code rust/tinyexpression-rs/src/type_table/apply.rs}; keep the two alike.
 */
final class TypeTableApplier {

  /** The rewritten tree and what the formula reads from outside. */
  record Applied(Formula tree, List<Input> inputs) {}

  /** A rewritten expression and its type; a null type is not known. */
  private record Typed(Object node, Type type) {}

  /** {@code outside}: its value can come from outside ({@code var $x as Rank;}, {@code if not exists}). */
  private record Declared(Type type, boolean outside) {}

  private record Signature(List<Type> parameters, Type returns) {}

  private static final Set<String> COMPARE = Set.of("==", "!=", "<=", ">=", "<", ">");
  private static final List<Set<String>> LOGIC = List.of(Set.of("|"), Set.of("&"), Set.of("^"));
  private static final Set<String> ADD = Set.of("+", "-");
  private static final Set<String> MULTIPLY = Set.of("*", "/");
  private static final int EXTERNAL_RETURNING = "externalreturning".length();

  private final TypeTable table;
  private final int[] text;
  /** Positions of the tree's nodes; the nodes written here are added. */
  private final Map<Object, Span> spans;
  /** Variables the formula declares, and the parameters in scope. They hide the table's. */
  private Map<String, Declared> variables = new HashMap<>();
  private final Map<String, Signature> methods = new HashMap<>();
  private final Set<Input> inputs = new LinkedHashSet<>();
  /** The types of the variables rewritten so far. */
  private final Map<Object, Type> known = new IdentityHashMap<>();

  private TypeTableApplier(TypeTable table, String text, Map<Object, Span> spans) {
    this.table = table;
    this.text = text.codePoints().toArray();
    this.spans = spans;
  }

  static Applied apply(TypeTable table, String text, Formula tree, Map<Object, Span> spans) {
    TypeTableApplier applier = new TypeTableApplier(table, text, spans);
    Formula applied = applier.formula(tree);
    return new Applied(applied, List.copyOf(applier.inputs));
  }

  // ------------------------------------------------------------------ syntax only a table has

  /** Whether the tree uses what means something only with a type table. */
  static boolean usesTableSyntax(Object node) {
    if (node instanceof Field) return true;
    if (node instanceof TypeRef one) return Type.builtIn(one.name()) == null;
    if (node instanceof MethodDeclaration one && returned(one.type()) == null) return true;
    if (node instanceof MethodParameter one) {
      return one.type().isPresent() && returned(one.type().get()) == null;
    }
    if (node instanceof External one && one.type().isPresent()
        && returned(one.type().get()) == null) {
      return true;
    }
    if (node instanceof Match one && one.defaultCase().isEmpty()) return true;
    return parts(node).stream().anyMatch(TypeTableApplier::usesTableSyntax);
  }

  private static List<Object> parts(Object node) {
    List<Object> parts = new ArrayList<>();
    if (node instanceof Formula n) {
      parts.addAll(n.declarations());
      parts.addAll(n.annotations());
      parts.add(n.expression());
      parts.addAll(n.methods());
    } else if (node instanceof VariableDeclaration n) {
      n.type().ifPresent(parts::add);
      n.value().ifPresent(parts::add);
    } else if (node instanceof Annotation n) {
      parts.addAll(n.parameters());
    } else if (node instanceof AnnotationParameter n) {
      parts.add(n.value());
    } else if (node instanceof MethodDeclaration n) {
      n.parameters().ifPresent(parts::add);
      parts.add(n.expression());
    } else if (node instanceof MethodParameters n) {
      parts.addAll(n.values());
    } else if (node instanceof Infix n) {
      parts.addAll(n.items());
    } else if (node instanceof Membership n) {
      parts.addAll(n.candidates());
    } else if (node instanceof Postfix n) {
      parts.add(n.base());
      parts.addAll(n.suffixes());
    } else if (node instanceof Slice n) {
      n.start().ifPresent(parts::add);
      n.end().ifPresent(parts::add);
      n.step().ifPresent(parts::add);
    } else if (node instanceof MemberCall n) {
      parts.addAll(n.args());
    } else if (node instanceof Variable n) {
      n.type().ifPresent(parts::add);
    } else if (node instanceof Paren n) {
      parts.add(n.value());
      n.thenExpr().ifPresent(parts::add);
      n.elseExpr().ifPresent(parts::add);
    } else if (node instanceof If n) {
      parts.addAll(List.of(n.condition(), n.thenExpr(), n.elseExpr()));
    } else if (node instanceof Ternary n) {
      parts.addAll(List.of(n.condition(), n.thenExpr(), n.elseExpr()));
    } else if (node instanceof Match n) {
      parts.addAll(n.cases());
      n.defaultCase().ifPresent(parts::add);
    } else if (node instanceof Case n) {
      parts.addAll(List.of(n.condition(), n.value()));
    } else if (node instanceof Default n) {
      parts.add(n.value());
    } else if (node instanceof Function n) {
      parts.addAll(n.args());
    } else if (node instanceof External n) {
      parts.addAll(n.args());
    } else if (node instanceof Call n) {
      parts.addAll(n.args());
    }
    return parts;
  }

  /** The words the language has for what a method or an {@code external} gives, and for a parameter. */
  private static Type returned(String word) {
    return Character.isLowerCase(word.charAt(0)) ? Type.builtIn(word) : null;
  }

  // ------------------------------------------------------------------ positions and errors

  private static TypeDecisionException fail(Span at, String message) {
    return new TypeDecisionException(
        new org.unlaxer.tinyexpression.p4.ubnfc.generated.api.Span(at.start(), at.end()), message);
  }

  private <T extends TinyExpressionNeutralAST> T put(Span span, T node) {
    spans.put(node, span);
    return node;
  }

  /** A copy of a node, at its place. */
  private <T extends TinyExpressionNeutralAST> T replace(Object old, T node) {
    return put(spans.get(old), node);
  }

  /** The place of a node without the blanks after it. */
  private Span at(Object node) {
    return trimmed(spans.get(node));
  }

  private Span trimmed(Span span) {
    int end = Math.min(span.end(), text.length);
    while (end > span.start() && Character.isWhitespace(text[end - 1])) end--;
    return new Span(span.start(), end);
  }

  private Span at(List<Object> items) {
    return trimmed(new Span(
        spans.get(items.get(0)).start(), spans.get(items.get(items.size() - 1)).end()));
  }

  /** Where {@code word} is written in a node as a word of its own, after {@code skip} code points. */
  private Span wordIn(Object node, int skip, String word) {
    Span span = spans.get(node);
    int[] letters = word.codePoints().toArray();
    int end = Math.min(span.end(), text.length);
    for (int at = span.start() + skip; at + letters.length <= end; at++) {
      if (java.util.Arrays.equals(text, at, at + letters.length, letters, 0, letters.length)
          && !isWordPart(at - 1) && !isWordPart(at + letters.length)) {
        return new Span(at, at + letters.length);
      }
    }
    return span;
  }

  private boolean isWordPart(int at) {
    if (at < 0 || at >= text.length) return false;
    int c = text[at];
    return c == '_' || c < 128 && Character.isLetterOrDigit(c);
  }

  // ------------------------------------------------------------------ types

  /** A type name the language does not have. */
  private Type written(String name, Span at) {
    Type type = new Type(name);
    if (table.shape(type) == null) {
      throw fail(at, "unknown type " + name + " (types of the table: "
          + String.join(", ", table.typeNames()) + ")");
    }
    return type;
  }

  private Type typeOf(TypeRef written) {
    Type builtIn = Type.builtIn(written.name());
    return builtIn != null ? builtIn
        : written(written.name(), wordIn(written, 2, written.name()));
  }

  /** {@code as} and the language's own type of {@code type}. */
  private Optional<TypeRef> plainType(Object at, Type type) {
    return Optional.of(replace(at, new TypeRef(Optional.of("as"), table.plain(type).name())));
  }

  private boolean isNumber(Type type) {
    return type != null && table.plain(type).equals(Type.NUMBER);
  }

  private boolean isUserString(Type type) {
    return table.shape(type) instanceof Candidates;
  }

  private boolean isUserRecord(Type type) {
    return table.shape(type) instanceof RecordShape;
  }

  /** Puts an expression of type {@code got} where {@code want} is asked for; its type there. */
  private Type fit(Type got, Type want, Span at) {
    if (got == null || want == null) return got == null ? want : got;
    boolean fits = got.equals(want) || want.equals(Type.OBJECT)
        // A number with a range is a number, and a number may be put into a range; a literal
        // outside is rejected where it stands.
        || isNumber(got) && isNumber(want)
        // A candidate can be used as a string, but a string is not a candidate.
        || isUserString(got) && want.equals(Type.STRING)
        || !got.isUser() && !want.isUser();
    if (!fits) {
      throw fail(at, "expected " + want.name() + ", found " + got.name());
    }
    return got;
  }

  private Typed fit(Typed got, Type want, Span at) {
    return new Typed(got.node(), fit(got.type(), want, at));
  }

  // ---------------------------------------- expressions; want is the type the position asks for

  private Typed expression(Object node, Type want) {
    if (!(node instanceof Infix infix)) return operand(node, want);
    List<Object> items = new ArrayList<>(infix.items());
    Type type = logic(items, 0, want);
    return new Typed(replace(infix, new Infix(items)), type);
  }

  private Object rewritten(Object node, Type want) {
    return expression(node, want).node();
  }

  private List<Object> rewritten(List<Object> nodes, Type want) {
    return nodes.stream().map(node -> rewritten(node, want)).toList();
  }

  /** The parts of {@code items} between the operators of one level, as views that can be written. */
  private static List<List<Object>> split(List<Object> items, Set<String> operators) {
    List<List<Object>> parts = new ArrayList<>();
    int start = 0;
    for (int i = 0; i < items.size(); i++) {
      if (items.get(i) instanceof String op && operators.contains(op)) {
        parts.add(items.subList(start, i));
        start = i + 1;
      }
    }
    parts.add(items.subList(start, items.size()));
    return parts;
  }

  private static List<String> operators(List<Object> items, Set<String> operators) {
    return items.stream().filter(item -> item instanceof String op && operators.contains(op))
        .map(String.class::cast).toList();
  }

  // The functions down to `product` rewrite the items in place and return the type.

  private Type logic(List<Object> items, int level, Type want) {
    if (level == LOGIC.size()) return comparison(items, want);
    List<List<Object>> parts = split(items, LOGIC.get(level));
    if (parts.size() == 1) return logic(items, level + 1, want);
    Span at = at(items);
    parts.forEach(part -> logic(part, level + 1, Type.BOOLEAN));
    return fit(Type.BOOLEAN, want, at);
  }

  private Type comparison(List<Object> items, Type want) {
    List<List<Object>> parts = split(items, COMPARE);
    if (parts.size() == 1) return side(items, want);
    Span at = at(items);
    if (parts.size() > 2) {
      parts.forEach(part -> side(part, null));
      return fit(Type.BOOLEAN, want, at);
    }
    String op = operators(items, COMPARE).get(0);
    // A bare name (`gold == $rank`) and a literal are read as the type of the other side.
    boolean named = parts.get(0).size() == 1
        && (isName(parts.get(0).get(0)) || parts.get(0).get(0) instanceof Numeral);
    Type known = side(parts.get(named ? 1 : 0), null);
    // A type of the table is asked for on the other side too; records are not compared at all.
    boolean equality = op.equals("==") || op.equals("!=");
    Type expected = known != null && known.isUser() && !isUserRecord(known)
        && (equality || !isNumber(known)) ? known : null;
    Type other = side(parts.get(named ? 0 : 1), expected);
    compared(op, known, other, at);
    return fit(Type.BOOLEAN, want, at);
  }

  /** Whether values of the two types can be compared with {@code op}. */
  private void compared(String op, Type left, Type right, Span at) {
    boolean equality = op.equals("==") || op.equals("!=");
    for (Type type : new Type[] {left, right}) {
      if (isUserRecord(type)) throw fail(at, type.name() + " is a record; compare its fields");
      if (isUserString(type) && !equality) {
        throw fail(at, type.name() + " has no order for " + op);
      }
    }
    if (left != null && right != null && (left.isUser() || right.isUser())
        && !left.equals(right) && !(isNumber(left) && isNumber(right))) {
      throw fail(at, op + " cannot compare " + left.name() + " with " + right.name());
    }
  }

  /** One side of a comparison. */
  private Type side(List<Object> items, Type want) {
    int call = 0;
    while (call < items.size() && !(items.get(call) instanceof Membership)) call++;
    if (call == items.size()) return sum(items, want);
    Span at = at(items);
    Type subject = sum(items.subList(0, call), null);
    Type candidate = subject != null && subject.isUser() ? subject : null;
    if (candidate != null && !isUserString(candidate)) {
      throw fail(at, ".in() needs a string, found " + candidate.name());
    }
    Membership membership = (Membership) items.get(call);
    items.set(call, replace(membership,
        new Membership(rewritten(membership.candidates(), candidate))));
    return fit(Type.BOOLEAN, want, at);
  }

  private Type sum(List<Object> items, Type want) {
    List<List<Object>> parts = split(items, ADD);
    if (parts.size() == 1) return product(items, want);
    boolean minus = operators(items, ADD).contains("-");
    Span at = at(items);
    List<Span> places = parts.stream().map(this::at).toList();
    List<Type> types = new ArrayList<>();
    parts.forEach(part -> types.add(product(part, null)));
    boolean joins = !minus
        && types.stream().anyMatch(type -> Type.STRING.equals(type) || isUserString(type));
    for (int i = 0; i < types.size(); i++) {
      Type type = types.get(i);
      if (isUserRecord(type) || isUserString(type) && !joins) {
        throw fail(places.get(i), type.name() + " cannot be added");
      }
    }
    if (joins && !types.contains(Type.STRING) && types.stream().anyMatch(this::isNumber)) {
      Type candidate = types.stream().filter(this::isUserString).findFirst().orElseThrow();
      throw fail(at, candidate.name() + " cannot be added to a number");
    }
    Type got = joins ? Type.STRING
        : minus || types.stream().allMatch(this::isNumber) ? Type.NUMBER : null;
    return fit(got, want, at);
  }

  private Type product(List<Object> items, Type want) {
    List<List<Object>> parts = split(items, MULTIPLY);
    if (parts.size() == 1) {
      Typed one = operand(items.get(0), want);
      items.set(0, one.node());
      return one.type();
    }
    Span at = at(items);
    parts.forEach(part -> part.set(0, operand(part.get(0), Type.NUMBER).node()));
    return fit(Type.NUMBER, want, at);
  }

  private Typed operand(Object node, Type want) {
    // These hand the wanted type to their parts.
    if (node instanceof Paren n) {
      if (n.thenExpr().isEmpty()) {
        Typed value = expression(n.value(), want);
        return new Typed(replace(n, new Paren(value.node(), n.thenExpr(), n.elseExpr())),
            value.type());
      }
      Object condition = rewritten(n.value(), Type.BOOLEAN);
      List<Object> branches =
          new ArrayList<>(List.of(n.thenExpr().get(), n.elseExpr().orElseThrow()));
      Type type = branches(branches, want);
      return new Typed(replace(n, new Paren(
          condition, Optional.of(branches.get(0)), Optional.of(branches.get(1)))), type);
    }
    if (node instanceof Ternary n) {
      Object condition = rewritten(n.condition(), Type.BOOLEAN);
      List<Object> branches = new ArrayList<>(List.of(n.thenExpr(), n.elseExpr()));
      Type type = branches(branches, want);
      return new Typed(
          replace(n, new Ternary(condition, branches.get(0), branches.get(1))), type);
    }
    if (node instanceof If n) {
      Object condition = rewritten(n.condition(), Type.BOOLEAN);
      List<Object> branches = new ArrayList<>(List.of(n.thenExpr(), n.elseExpr()));
      Type type = branches(branches, want);
      return new Typed(replace(n, new If(condition, branches.get(0), branches.get(1))), type);
    }
    if (node instanceof Match n) return match(n, want);
    Span at = at(node);
    Typed got;
    if (node instanceof Numeral n) {
      literal(n.text(), want, at);
      got = new Typed(n, Type.NUMBER);
    } else if (node instanceof Text) {
      got = new Typed(node, Type.STRING);
    } else if (node instanceof Cast n) {
      // `(string)$rank` reads the variable too.
      Type type = variables.containsKey(n.name()) ? null : table.variable(n.name());
      if (type != null) {
        fit(type, Type.STRING, at);
        inputs.add(new Input(n.name(), type));
      }
      got = new Typed(n, Type.STRING);
    } else if (node instanceof Name n) {
      got = name(n, want);
    } else if (node instanceof Variable n) {
      got = variable(n, List.of());
    } else if (node instanceof Postfix n) {
      got = postfix(n);
    } else if (node instanceof Function n) {
      got = function(n, at);
    } else if (node instanceof External n) {
      got = external(n);
    } else if (node instanceof Call n) {
      Signature signature = methods.get(n.name());
      List<Object> args = new ArrayList<>();
      for (int i = 0; i < n.args().size(); i++) {
        args.add(rewritten(n.args().get(i), signature == null
            || i >= signature.parameters().size() ? null : signature.parameters().get(i)));
      }
      got = new Typed(replace(n, new Call(n.name(), args)),
          signature == null ? null : signature.returns());
    } else {
      got = new Typed(node, null);
    }
    return fit(got, want, at);
  }

  private Typed external(External node) {
    List<Object> args = rewritten(node.args(), null);
    Type type = Type.NUMBER;
    if (node.type().isPresent()) {
      String name = node.type().get();
      type = returned(name) != null ? returned(name)
          : written(name, wordIn(node, EXTERNAL_RETURNING, name));
    }
    String plain = table.plain(type).name();
    return new Typed(replace(node, new External(
        node.type().map(word -> plain), node.className(), node.name(), args)), type);
  }

  /** A literal where a number with a range is asked for. */
  private void literal(String number, Type want, Span at) {
    if (table.shape(want) instanceof Range range && !range.contains(Double.parseDouble(number))) {
      throw fail(at,
          number + " is not in the range of " + want.name() + " (" + range + ")");
    }
  }

  /** A bare name: a candidate where its type is asked for. Any other name is left to the reader. */
  private Typed name(Name node, Type want) {
    String name = node.text();
    if (name.equals("true") || name.equals("false")) return new Typed(node, Type.BOOLEAN);
    int start = spans.get(node).start();
    Span at = new Span(start, start + name.length());
    if (table.shape(want) instanceof Candidates all) {
      if (!all.names().contains(name)) {
        throw fail(at, want.name() + " has no candidate " + name + " (candidates: "
            + String.join(", ", all.names()) + ")");
      }
      return new Typed(put(at, new Text("'" + name + "'")), want);
    }
    List<String> owners = table.typesWithCandidate(name);
    if (owners.isEmpty() || TypeNeutralReader.isDay(name)) return new Typed(node, null);
    throw fail(at, name + " is a candidate of " + String.join(", ", owners) + ", but "
        + (want == null ? "nothing here says so" : want.name() + " is expected here"));
  }

  /**
   * A variable, and the fields read from it: {@code $order.first.price} becomes the variable
   * {@code order/first/price} with its type written at it.
   */
  private Typed variable(Variable node, List<Object> fields) {
    Declared declared = variables.get(node.name());
    Type type = node.type().isPresent() ? typeOf(node.type().get())
        : declared != null ? declared.type() : table.variable(node.name());
    String path = node.name();
    Span span = spans.get(node);
    for (Object one : fields) {
      String name = ((Field) one).name().substring(1);
      if (type == null) {
        throw fail(at(one),
            "the type of $" + path + " is not known, so it has no field " + name);
      }
      if (!(table.shape(type) instanceof RecordShape record)) {
        throw fail(at(one), type.name() + " has no fields");
      }
      if (!record.fields().containsKey(name)) {
        throw fail(at(one), type.name() + " has no field " + name + " (fields: "
            + String.join(", ", record.fields().keySet()) + ")");
      }
      type = record.fields().get(name);
      path += RecordFields.SEPARATOR + name;
      span = new Span(span.start(), spans.get(one).end());
    }
    if (type == null) return new Typed(node, null);
    // The table's types are written where they are used, as `as string` would be. A variable the
    // formula declares has its type at the declaration.
    boolean fromTable = !fields.isEmpty() || node.type().isEmpty() && declared == null;
    Optional<TypeRef> written = node.type();
    if (fromTable || written.isPresent() && type.isUser()) {
      written = plainType(written.isPresent() ? written.get() : node, type);
    }
    // `$x as number` says nothing about the table.
    if ((declared == null || declared.outside()) && (fromTable || type.isUser())) {
      inputs.add(new Input(path, type));
    }
    Variable rewritten = put(span, new Variable(path, written));
    known.put(rewritten, type);
    return new Typed(rewritten, type);
  }

  private Typed postfix(Postfix node) {
    List<Object> suffixes = node.suffixes();
    int fields = 0;
    if (node.base() instanceof Variable) {
      while (fields < suffixes.size() && suffixes.get(fields) instanceof Field) fields++;
    }
    List<Object> rest = suffixes.subList(fields, suffixes.size());
    for (Object suffix : rest) {
      if (suffix instanceof Field) {
        throw fail(at(suffix), "a field can only be read from a variable");
      }
    }
    Span at = at(node.base());
    Typed base = node.base() instanceof Variable variable
        ? variable(variable, suffixes.subList(0, fields)) : operand(node.base(), null);
    if (rest.isEmpty()) return base;
    Type type = base.type();
    List<Object> applied = new ArrayList<>();
    for (Object suffix : rest) {
      fit(type, Type.STRING, at);
      if (suffix instanceof MemberCall call) {
        applied.add(replace(call, new MemberCall(call.name(), rewritten(call.args(), Type.STRING))));
        type = TypeNeutralReader.typeOfMember(call.name().substring(1));
      } else {
        Slice slice = (Slice) suffix;
        applied.add(replace(slice, new Slice(index(slice.start()), index(slice.end()),
            index(slice.step()))));
        type = Type.STRING;
      }
    }
    return new Typed(replace(node, new Postfix(base.node(), applied)), type);
  }

  private Optional<Object> index(Optional<Object> index) {
    return index.map(one -> rewritten(one, Type.NUMBER));
  }

  /**
   * The branches of an {@code if}, a ternary or a {@code match}, rewritten in place: one type, unless
   * only the language's own types meet. A bare name takes the type of the other branches.
   */
  private Type branches(List<Object> parts, Type want) {
    List<Span> places = parts.stream().map(this::at).toList();
    Type[] types = new Type[parts.size()];
    boolean[] names = new boolean[parts.size()];
    for (int i = 0; i < types.length; i++) {
      names[i] = isName(parts.get(i));
      if (!names[i]) types[i] = branch(parts, i, want);
    }
    Type known = want;
    for (Type type : types) {
      if (known == null) known = type;
    }
    for (int i = 0; i < types.length; i++) {
      if (names[i]) types[i] = branch(parts, i, known);
    }
    Type joined = null;
    boolean mixed = false;
    for (int i = 0; i < types.length; i++) {
      // The language passes a number, a string or a boolean through a choice, not an object.
      if (isUserRecord(types[i])) {
        throw fail(places.get(i), types[i].name() + " is a record; choose one of its fields");
      }
    }
    for (int i = 0; i < types.length && !mixed; i++) {
      Type next = types[i];
      if (joined == null || next == null || joined.equals(next)) {
        joined = joined == null ? next : joined;
        continue;
      }
      Type plain = table.plain(joined);
      if (!plain.equals(table.plain(next))) {
        if (joined.isUser() || next.isUser()) {
          throw fail(places.get(i), "the branches give " + joined.name() + " and " + next.name());
        }
        mixed = true;
      }
      joined = plain;
    }
    return mixed ? null : joined;
  }

  private Type branch(List<Object> parts, int index, Type want) {
    Typed one = expression(parts.get(index), want);
    parts.set(index, one.node());
    return one.type();
  }

  private Typed match(Match node, Type want) {
    List<Object> conditions =
        node.cases().stream().map(one -> rewritten(one.condition(), Type.BOOLEAN)).toList();
    if (node.defaultCase().isEmpty()) exhaustive(node, conditions);
    List<Object> values = new ArrayList<>();
    node.cases().forEach(one -> values.add(one.value()));
    node.defaultCase().ifPresent(one -> values.add(one.value()));
    Type type = branches(values, want);
    List<Case> cases = new ArrayList<>();
    for (int i = 0; i < conditions.size(); i++) {
      cases.add(replace(node.cases().get(i), new Case(conditions.get(i), values.get(i))));
    }
    Default last = node.defaultCase().isPresent()
        ? replace(node.defaultCase().get(), new Default(values.get(values.size() - 1)))
        // It fails, because no case fits.
        : replace(node, new Default(call(node,
            type != null ? type : want != null ? want : Type.NUMBER,
            NoMatchingCase.CLASS_NAME, "fail", List.of())));
    return new Typed(replace(node, new Match(cases, Optional.of(last))), type);
  }

  private External call(Object at, Type returns, String className, String method, List<Object> args) {
    List<String> names = List.of(className.split("\\."));
    return replace(at, new External(Optional.of(table.plain(returns).name()),
        Optional.of(replace(at, new QualifiedName(names.get(0), names.subList(1, names.size())))),
        method, args));
  }

  /** What a condition of an exhaustive {@code match} compares. */
  private record Covered(String variable, Type type, List<String> candidates) {}

  /** A {@code match} without {@code default} must have a case for every candidate of one variable. */
  private void exhaustive(Match node, List<Object> conditions) {
    Covered subject = null;
    Set<String> covered = new HashSet<>();
    for (int i = 0; i < conditions.size(); i++) {
      Covered one = covered(conditions.get(i));
      if (one == null || subject != null && !(subject.variable().equals(one.variable())
          && subject.type().equals(one.type()))) {
        throw fail(at(node.cases().get(i)), "a match without default needs cases that compare one"
            + " variable with its candidates; add default -> ...");
      }
      subject = one;
      covered.addAll(one.candidates());
    }
    List<String> missing = ((Candidates) table.shape(subject.type())).names().stream()
        .filter(name -> !covered.contains(name)).toList();
    if (!missing.isEmpty()) {
      throw fail(at(node), "this match has no case for " + String.join(", ", missing) + " of "
          + subject.type().name());
    }
  }

  /**
   * {@code $rank == gold}, {@code gold == $rank} or {@code $rank.in(gold, silver)}, already rewritten;
   * null for any other condition.
   */
  private Covered covered(Object condition) {
    if (condition instanceof Paren paren) {
      return paren.thenExpr().isPresent() ? null : covered(paren.value());
    }
    if (!(condition instanceof Infix infix)) return null;
    List<Object> items = infix.items();
    if (items.size() == 3 && "==".equals(items.get(1))) {
      Object left = items.get(0);
      Object right = items.get(2);
      return left instanceof Variable
          ? covered(left, List.of(right)) : covered(right, List.of(left));
    }
    return items.size() == 2 && items.get(1) instanceof Membership call
        ? covered(items.get(0), call.candidates()) : null;
  }

  private Covered covered(Object subject, Collection<Object> candidates) {
    if (!(subject instanceof Variable variable)
        || !candidates.stream().allMatch(Text.class::isInstance)) {
      return null;
    }
    Type type = known.get(variable);
    return !isUserString(type) ? null : new Covered(variable.name(), type, candidates.stream()
        .map(one -> ((Text) one).text().replaceAll("^'|'$", "")).toList());
  }

  private Typed function(Function node, Span at) {
    TypeTable.Function function = table.function(node.name());
    if (function == null) {
      List<Object> args = new ArrayList<>();
      for (int i = 0; i < node.args().size(); i++) {
        args.add(rewritten(node.args().get(i), TypeNeutralReader.argumentType(node.name(), i)));
      }
      return new Typed(replace(node, new Function(node.name(), args)),
          TypeNeutralReader.typeOfFunction(node.name()));
    }
    if (node.args().size() != function.args().size()) {
      throw fail(at, node.name() + " takes " + function.args().size() + " arguments, found "
          + node.args().size());
    }
    List<Object> args = new ArrayList<>();
    for (int i = 0; i < node.args().size(); i++) {
      Type want = function.args().get(i);
      Typed got = expression(node.args().get(i), want);
      // The table says what the function takes, so the language's own types count too.
      if (got.type() != null && !want.equals(Type.OBJECT)
          && !table.plain(got.type()).equals(table.plain(want))) {
        throw fail(at(node.args().get(i)),
            "expected " + want.name() + ", found " + got.type().name());
      }
      args.add(got.node());
    }
    return new Typed(call(node, function.returns(), function.className(), function.method(), args),
        function.returns());
  }

  /** A name that is not {@code true} or {@code false}, alone or in parentheses. */
  private static boolean isName(Object node) {
    if (node instanceof Paren paren) return paren.thenExpr().isEmpty() && isName(paren.value());
    return node instanceof Name name
        && !name.text().equals("true") && !name.text().equals("false");
  }

  // ------------------------------------------------ declarations, methods, the whole formula

  private Formula formula(Formula node) {
    // The heads first: a call may stand before the method.
    List<MethodDeclaration> heads = node.methods().stream().map(this::signature).toList();
    List<VariableDeclaration> declarations =
        node.declarations().stream().map(this::declaration).toList();
    List<Annotation> annotations = node.annotations().stream()
        .map(one -> replace(one, new Annotation(one.name(), one.parameters().stream()
            .map(parameter -> replace(parameter, new AnnotationParameter(
                parameter.name(), rewritten(parameter.value(), null)))).toList()))).toList();
    Object expression = rewritten(node.expression(), null);
    List<MethodDeclaration> bodies = heads.stream().map(this::body).toList();
    return replace(node, new Formula(node.codeBlocks(), node.imports(), declarations, annotations,
        expression, bodies));
  }

  private VariableDeclaration declaration(VariableDeclaration node) {
    Type written = node.type().isPresent()
        ? typeOf(node.type().get()) : table.variable(node.name());
    Optional<Typed> value = node.value().map(one -> expression(one, written));
    Type type = written != null ? written : value.map(Typed::type).orElse(null);
    // `var $r set $order.rank;` holds a value of the plain type, which must be written too.
    Optional<TypeRef> head = type != null && (written != null || type.isUser())
        && (node.type().isEmpty() || type.isUser())
        ? plainType(node.type().isPresent() ? node.type().get() : node, type) : node.type();
    boolean outside = node.value().isEmpty() || node.onlyIfAbsent().isPresent();
    variables.put(node.name(), new Declared(type, outside));
    return replace(node, new VariableDeclaration(node.name(), head, node.onlyIfAbsent(),
        value.map(Typed::node), node.description()));
  }

  /** Reads the types of a method's head, and writes the plain ones. */
  private MethodDeclaration signature(MethodDeclaration node) {
    Type returns = returned(node.type());
    if (returns == null) {
      Span at = wordIn(node, 0, node.type());
      returns = written(node.type(), at);
      if (isUserRecord(returns)) {
        // The language reads what a method gives as a number, a string or a boolean.
        throw fail(at, returns.name() + " is a record; a method cannot return it");
      }
    }
    List<Type> types = new ArrayList<>();
    Optional<MethodParameters> parameters = node.parameters().map(all -> {
      List<MethodParameter> plain = new ArrayList<>();
      for (MethodParameter one : all.values()) {
        Type type = one.type().map(name -> returned(name) != null ? returned(name)
            : written(name, wordIn(one, 1 + one.name().length(), name))).orElse(null);
        types.add(type);
        plain.add(type == null || !type.isUser() ? one : replace(one,
            new MethodParameter(one.name(), Optional.of(table.plain(type).name()))));
      }
      return replace(all, new MethodParameters(plain));
    });
    methods.put(node.name(), new Signature(types, returns));
    String plain = returns.isUser() ? table.plain(returns).name() : node.type();
    return replace(node, new MethodDeclaration(plain, node.name(), parameters, node.expression()));
  }

  private MethodDeclaration body(MethodDeclaration node) {
    Signature signature = methods.get(node.name());
    Map<String, Declared> outer = variables;
    variables = new HashMap<>(outer);
    List<MethodParameter> parameters =
        node.parameters().map(MethodParameters::values).orElse(List.of());
    for (int i = 0; i < Math.min(parameters.size(), signature.parameters().size()); i++) {
      variables.put(parameters.get(i).name(),
          new Declared(signature.parameters().get(i), false));
    }
    Object expression = rewritten(node.expression(), signature.returns());
    variables = outer;
    return replace(node,
        new MethodDeclaration(node.type(), node.name(), node.parameters(), expression));
  }
}
