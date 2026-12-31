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
import org.unlaxer.tinyexpression.types.TypeTable.ListShape;
import org.unlaxer.tinyexpression.types.TypeTable.OneOf;
import org.unlaxer.tinyexpression.types.TypeTable.Range;
import org.unlaxer.tinyexpression.types.TypeTable.RecordShape;
import org.unlaxer.tinyexpression.types.TypeTable.Shape;
import org.unlaxer.tinyexpression.types.TypeTable.Type;

/**
 * Checks a type-neutral tree against a {@link TypeTable} and writes the table's types into it (issue
 * #292).
 *
 * <p>One walk, down the parts of the tree, so it always ends. What it writes is what the language
 * already has: a type ({@code as string}), a string for a candidate, a variable with a path for a field or
 * an element, an {@code external} call for a function of the table. {@link TypeNeutralReader} then runs
 * unchanged.
 *
 * <p>{@code $pay == Card} asks which of several types {@code $pay} is (issue #293). Where the answer is
 * known (the branches of an {@code if}, the values of a {@code match}), {@code $pay} has that type; see
 * {@link #learn}.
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

  /** What is left of one of several types at a place: the type and the names of its alternatives. */
  private record Left(Type type, List<String> names) {}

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
  /** What is known here of variables and paths that are one of several types. */
  private Map<String, Left> narrowed = Map.of();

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

  /** Whether the language sees a type of the table as an {@code object}: it cannot calculate with it. */
  private boolean isUserObject(Type type) {
    return table.shape(type) != null && table.plain(type).equals(Type.OBJECT);
  }

  private boolean isOneOf(Type type) {
    return table.shape(type) instanceof OneOf;
  }

  private String compareFirst(Type type) {
    return type.name() + " is one of several types; compare it with one of them first ("
        + String.join(", ", table.shape(type).cases()) + ")";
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
        // A string says itself which alternative it is; a record of the table does not.
        || table.shape(want) instanceof OneOf one && !isUserObject(got)
            && one.types().contains(table.plain(got))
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
    boolean equality = op.equals("==") || op.equals("!=");
    List<Object> first = parts.get(named ? 1 : 0);
    List<Object> second = parts.get(named ? 0 : 1);
    boolean lone = second.size() == 1 && isName(second.get(0));
    Typed asked = whole(first, lone);
    if (asked != null) {
      if (!equality || !lone) throw fail(at, compareFirst(asked.type()));
      second.set(0, alternative(second.get(0), asked.type()));
      first.set(0, askKind(asked));
      return fit(Type.BOOLEAN, want, at);
    }
    Type known = side(first, null);
    // A type of the table is asked for on the other side too; records are not compared at all.
    Type expected = known != null && known.isUser() && !isUserObject(known)
        && (equality || !isNumber(known)) ? known : null;
    Type other = side(second, expected);
    compared(op, known, other, at);
    return fit(Type.BOOLEAN, want, at);
  }

  /**
   * A lone variable or path that is one of several types, rewritten; null for everything else.
   * {@code whole}: what is known of it here does not count.
   */
  private Typed whole(List<Object> items, boolean whole) {
    if (items.size() != 1) return null;
    Object one = items.get(0);
    while (one instanceof Paren paren && paren.thenExpr().isEmpty()) one = paren.value();
    List<Object> suffixes = List.of();
    if (one instanceof Postfix postfix) {
      // Its arguments are not looked at here: they would be looked at twice.
      if (!postfix.suffixes().stream().allMatch(suffix -> suffix instanceof Field
          || suffix instanceof MemberCall call
              && call.args().stream().allMatch(Numeral.class::isInstance))) {
        return null;
      }
      suffixes = postfix.suffixes();
      one = postfix.base();
    }
    if (!(one instanceof Variable variable)) return null;
    List<Input> before = List.copyOf(inputs);
    Read got = variable(variable, suffixes, whole);
    if (got.used() == suffixes.size() && isOneOf(got.typed().type())) return got.typed();
    inputs.retainAll(before);
    return null;
  }

  /** The name of one of several types, as the string that a value says it with. */
  private Object alternative(Object node, Type type) {
    if (node instanceof Paren paren) {
      return replace(paren, new Paren(
          alternative(paren.value(), type), paren.thenExpr(), paren.elseExpr()));
    }
    String name = ((Name) node).text();
    int start = spans.get(node).start();
    Span at = new Span(start, start + name.length());
    List<String> all = table.shape(type).cases();
    if (!all.contains(name)) {
      throw fail(at, type.name() + " has no alternative " + name + " (alternatives: "
          + String.join(", ", all) + ")");
    }
    return put(at, new Text("'" + name + "'"));
  }

  /** The variable that reads which of several types the value of a rewritten one is. */
  private Variable askKind(Typed asked) {
    Variable variable = (Variable) asked.node();
    Variable kind = replace(variable, new Variable(
        asked(variable.name()) + RecordFields.SEPARATOR + RecordFields.KIND,
        plainType(variable, Type.STRING)));
    known.put(kind, asked.type());
    return kind;
  }

  /** The path a rewritten variable asks about, without the part that is not in the formula. */
  private static String asked(String name) {
    for (String end : List.of(RecordFields.KIND, RecordFields.SELF)) {
      if (name.endsWith(RecordFields.SEPARATOR + end)) {
        return name.substring(0, name.length() - end.length() - 1);
      }
    }
    return name;
  }

  /** Whether values of the two types can be compared with {@code op}. */
  private void compared(String op, Type left, Type right, Span at) {
    boolean equality = op.equals("==") || op.equals("!=");
    for (Type type : new Type[] {left, right}) {
      if (isUserRecord(type)) throw fail(at, type.name() + " is a record; compare its fields");
      if (table.shape(type) instanceof ListShape) {
        throw fail(at, type.name() + " is a list; compare its elements");
      }
      if (isOneOf(type)) throw fail(at, compareFirst(type));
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
    Membership membership = (Membership) items.get(call);
    boolean names = membership.candidates().stream().allMatch(TypeTableApplier::isName);
    Typed asked = whole(items.subList(0, call), names);
    if (asked != null) {
      if (!names) throw fail(at, compareFirst(asked.type()));
      items.set(call, replace(membership, new Membership(membership.candidates().stream()
          .map(one -> alternative(one, asked.type())).toList())));
      items.set(0, askKind(asked));
      return fit(Type.BOOLEAN, want, at);
    }
    Type subject = sum(items.subList(0, call), null);
    Type candidate = subject != null && subject.isUser() ? subject : null;
    if (candidate != null && !isUserString(candidate)) {
      throw fail(at, ".in() needs a string, found " + candidate.name());
    }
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
      if (isUserObject(type) || isUserString(type) && !joins) {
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
      Type type = branches(branches, sides(condition), want);
      return new Typed(replace(n, new Paren(
          condition, Optional.of(branches.get(0)), Optional.of(branches.get(1)))), type);
    }
    if (node instanceof Ternary n) {
      Object condition = rewritten(n.condition(), Type.BOOLEAN);
      List<Object> branches = new ArrayList<>(List.of(n.thenExpr(), n.elseExpr()));
      Type type = branches(branches, sides(condition), want);
      return new Typed(
          replace(n, new Ternary(condition, branches.get(0), branches.get(1))), type);
    }
    if (node instanceof If n) {
      Object condition = rewritten(n.condition(), Type.BOOLEAN);
      List<Object> branches = new ArrayList<>(List.of(n.thenExpr(), n.elseExpr()));
      Type type = branches(branches, sides(condition), want);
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
      got = variable(n, List.of(), isOneOf(want)).typed();
    } else if (node instanceof Postfix n) {
      got = postfix(n, isOneOf(want));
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

  /** What is left of a type at a path, after the comparisons around this place; null when it is not one. */
  private Type left(String path, Type type) {
    Left left = narrowed.get(path);
    if (left == null || !left.type().equals(type) || left.names().size() != 1) return null;
    return new Type(left.names().get(0));
  }

  /** A rewritten variable, and how many of the suffixes after it belong to it. */
  private record Read(Typed typed, int used) {}

  /**
   * A variable, and the fields and elements read from it: {@code $order.items.at(0).price} becomes the
   * variable {@code order/items/0/price} with its type written at it. {@code whole}: one of several
   * types stays that, whatever is known of it here.
   */
  private Read variable(Variable node, List<Object> suffixes, boolean whole) {
    Declared declared = variables.get(node.name());
    Type type = node.type().isPresent() ? typeOf(node.type().get())
        : declared != null ? declared.type() : table.variable(node.name());
    String path = node.name();
    Span span = spans.get(node);
    boolean oneOf = isOneOf(type);
    // What is read as an alternative is checked as a whole: the value may be another one.
    Input input = null;
    int used = 0;
    for (Object suffix : suffixes) {
      Type left = left(path, type);
      if (left != null) {
        input = input == null ? new Input(path, type) : input;
        type = left;
      }
      String part;
      if (suffix instanceof Field field) {
        part = field.name().substring(1);
        type = field(path, type, part, at(suffix));
      } else if (suffix instanceof MemberCall call && table.shape(type) instanceof ListShape list) {
        part = listMember(call, type, at(suffix));
        type = part.equals(RecordFields.SIZE) ? Type.NUMBER : list.element();
      } else {
        break;
      }
      path += RecordFields.SEPARATOR + part;
      span = new Span(span.start(), spans.get(suffix).end());
      used++;
    }
    Type left = whole ? null : left(path, type);
    // The value itself may have been given as a string, a number or a boolean.
    boolean anyKind = used == 0 && oneOf;
    if (left != null) {
      input = input == null ? new Input(path, type) : input;
      type = left;
    }
    if (type == null) return new Read(new Typed(node, null), used);
    // The table's types are written where they are used, as `as string` would be. A variable the
    // formula declares has its type at the declaration.
    boolean fromTable = used > 0 || anyKind || node.type().isEmpty() && declared == null;
    Optional<TypeRef> written = node.type();
    if (fromTable || written.isPresent() && type.isUser()) {
      written = plainType(written.isPresent() ? written.get() : node, type);
    }
    // `$x as number` says nothing about the table.
    if ((declared == null || declared.outside()) && (fromTable || type.isUser())) {
      inputs.add(input == null ? new Input(path, type) : input);
    }
    if (anyKind) path += RecordFields.SEPARATOR + RecordFields.SELF;
    Variable rewritten = put(span, new Variable(path, written));
    known.put(rewritten, type);
    return new Read(new Typed(rewritten, type), used);
  }

  /** The type of the field {@code name} of the value at {@code path}. */
  private Type field(String path, Type owner, String name, Span at) {
    if (owner == null) {
      throw fail(at, "the type of $" + path + " is not known, so it has no field " + name);
    }
    if (isOneOf(owner)) throw fail(at, compareFirst(owner));
    if (table.shape(owner) instanceof ListShape) {
      throw fail(at, owner.name() + " is a list; read an element with .at(0)");
    }
    if (!(table.shape(owner) instanceof RecordShape record)) {
      throw fail(at, owner.name() + " has no fields");
    }
    if (!record.fields().containsKey(name)) {
      throw fail(at, owner.name() + " has no field " + name + " (fields: "
          + String.join(", ", record.fields().keySet()) + ")");
    }
    return record.fields().get(name);
  }

  /** {@code .at(0)} and {@code .size()} of a list, as the part of a path. */
  private static String listMember(MemberCall call, Type list, Span at) {
    String name = call.name().substring(1);
    if (name.equals("size") && call.args().isEmpty()) return RecordFields.SIZE;
    if (!name.equals("at")) {
      throw fail(at, list.name() + " is a list; it has .at(0) and .size()");
    }
    if (call.args().size() != 1 || !(call.args().get(0) instanceof Numeral index)
        || !index.text().matches("[0-9]+")) {
      throw fail(at,
          ".at() takes a whole number written here; the first element is .at(0)");
    }
    // No list is longer than what 9 digits count.
    String digits = index.text().replaceFirst("^0+(?=.)", "");
    if (digits.length() > 9) throw fail(at, index.text() + " is too large for .at()");
    return digits;
  }

  private Typed postfix(Postfix node, boolean whole) {
    List<Object> rest = node.suffixes();
    Span at = at(node.base());
    Typed base = null;
    if (node.base() instanceof Variable variable) {
      Read read = variable(variable, rest, whole);
      base = read.typed();
      rest = rest.subList(read.used(), rest.size());
    }
    for (Object suffix : rest) {
      if (suffix instanceof Field) {
        throw fail(at(suffix), "a field can only be read from a variable");
      }
    }
    if (base == null) base = operand(node.base(), null);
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
   * {@code narrowed} is what is known in each.
   */
  private Type branches(List<Object> parts, List<Map<String, Left>> narrowed, Type want) {
    List<Span> places = parts.stream().map(this::at).toList();
    Type[] types = new Type[parts.size()];
    boolean[] names = new boolean[parts.size()];
    for (int i = 0; i < types.length; i++) {
      names[i] = isName(parts.get(i));
      if (!names[i]) types[i] = branch(parts, i, narrowed.get(i), want);
    }
    Type known = want;
    for (Type type : types) {
      if (known == null) known = type;
    }
    for (int i = 0; i < types.length; i++) {
      if (names[i]) types[i] = branch(parts, i, narrowed.get(i), known);
    }
    Type joined = null;
    boolean mixed = false;
    for (int i = 0; i < types.length; i++) {
      // The language passes a number, a string or a boolean through a choice, not an object.
      if (isUserObject(types[i])) {
        Shape shape = table.shape(types[i]);
        throw fail(places.get(i), types[i].name() + " is " + shape.called() + "; "
            + (shape instanceof ListShape ? "choose one of its elements"
                : shape instanceof OneOf ? "it cannot be chosen here" : "choose one of its fields"));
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

  private Type branch(List<Object> parts, int index, Map<String, Left> here, Type want) {
    Map<String, Left> outer = narrowed;
    narrowed = here;
    Typed one = expression(parts.get(index), want);
    narrowed = outer;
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
    // A value is reached when its condition holds and none before it does.
    Map<String, Left> left = new HashMap<>(narrowed);
    List<Map<String, Left>> known = new ArrayList<>();
    for (Object condition : conditions) {
      Map<String, Left> here = new HashMap<>(left);
      learn(condition, true, here);
      learn(condition, false, left);
      known.add(here);
    }
    known.add(left);
    Type type = branches(values, known, want);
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
  private record Covered(String variable, Type type, List<String> candidates, boolean equal) {}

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
    Left left = narrowed.get(asked(subject.variable()));
    boolean some = left != null && left.type().equals(subject.type());
    List<String> missing = table.shape(subject.type()).cases().stream()
        .filter(name -> !covered.contains(name) && (!some || left.names().contains(name))).toList();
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
    Covered covered = condition instanceof Infix infix ? compared(infix.items()) : null;
    return covered != null && covered.equal() ? covered : null;
  }

  /** The same for the parts of a comparison; {@code !=} asks for any other candidate. */
  private Covered compared(List<Object> items) {
    if (items.size() == 3 && ("==".equals(items.get(1)) || "!=".equals(items.get(1)))) {
      Object left = items.get(0);
      Object right = items.get(2);
      boolean equal = "==".equals(items.get(1));
      return left instanceof Variable
          ? covered(left, List.of(right), equal) : covered(right, List.of(left), equal);
    }
    return items.size() == 2 && items.get(1) instanceof Membership call
        ? covered(items.get(0), call.candidates(), true) : null;
  }

  private Covered covered(Object subject, Collection<Object> candidates, boolean equal) {
    if (!(subject instanceof Variable variable)) return null;
    List<String> names = new ArrayList<>();
    for (Object one : candidates) {
      while (one instanceof Paren paren && paren.thenExpr().isEmpty()) one = paren.value();
      if (!(one instanceof Text text)) return null;
      names.add(text.text().replaceAll("^'|'$", ""));
    }
    Type type = known.get(variable);
    Shape shape = table.shape(type);
    return shape == null || shape.cases() == null ? null
        : new Covered(variable.name(), type, names, equal);
  }

  /** What is known where a condition, already rewritten, holds, and where it does not. */
  private List<Map<String, Left>> sides(Object condition) {
    Map<String, Left> yes = new HashMap<>(narrowed);
    Map<String, Left> no = new HashMap<>(narrowed);
    learn(condition, true, yes);
    learn(condition, false, no);
    return List.of(yes, no);
  }

  /** Adds to {@code known} which of several types a variable is, when {@code condition} is {@code holds}. */
  private void learn(Object condition, boolean holds, Map<String, Left> known) {
    if (condition instanceof Paren paren && paren.thenExpr().isEmpty()) {
      learn(paren.value(), holds, known);
    } else if (condition instanceof Function call && call.name().equals("not")
        && call.args().size() == 1) {
      learn(call.args().get(0), !holds, known);
    } else if (condition instanceof Infix infix) {
      learnFrom(infix.items(), holds, known);
    }
  }

  private void learnFrom(List<Object> items, boolean holds, Map<String, Left> known) {
    // Every part of `a & b` holds when it does; no part of `a | b` holds when it does not.
    for (Set<String> operator : LOGIC) {
      List<List<Object>> parts = split(items, operator);
      if (parts.size() == 1) continue;
      if (operator.contains("&") && holds || operator.contains("|") && !holds) {
        parts.forEach(part -> learnFrom(part, holds, known));
      }
      return;
    }
    if (items.size() == 1) {
      learn(items.get(0), holds, known);
      return;
    }
    Covered asked = compared(items);
    if (asked == null || !isOneOf(asked.type())) return;
    String path = asked(asked.variable());
    Left before = known.get(path);
    List<String> all = before != null && before.type().equals(asked.type())
        ? before.names() : table.shape(asked.type()).cases();
    known.put(path, new Left(asked.type(), all.stream()
        .filter(one -> asked.candidates().contains(one) == (asked.equal() == holds)).toList()));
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
      if (got.type() != null && !want.equals(Type.OBJECT) && !isOneOf(want)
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
      if (isUserObject(returns)) {
        // The language reads what a method gives as a number, a string or a boolean.
        throw fail(at, returns.name() + " is " + table.shape(returns).called()
            + "; a method cannot return it");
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
