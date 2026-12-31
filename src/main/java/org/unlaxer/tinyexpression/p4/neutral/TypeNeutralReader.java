package org.unlaxer.tinyexpression.p4.neutral;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.unlaxer.tinyexpression.p4.neutral.generated.TinyExpressionNeutralAST;
import org.unlaxer.tinyexpression.p4.neutral.generated.TinyExpressionNeutralAST.*;
import org.unlaxer.tinyexpression.p4.neutral.generated.TinyExpressionNeutralParser;
import org.unlaxer.tinyexpression.p4.neutral.generated.api.ParseOptions;
import org.unlaxer.tinyexpression.p4.neutral.generated.api.ParseResult;
import org.unlaxer.tinyexpression.p4.ubnfc.generated.TinyExpressionP4AST;
import org.unlaxer.tinyexpression.p4.ubnfc.generated.TinyExpressionP4AST.*;
import org.unlaxer.tinyexpression.p4.ubnfc.generated.api.Span;
import org.unlaxer.tinyexpression.types.TypeTable;

/**
 * The type-neutral reading (issue #289): the second way into the P4 language, selected with
 * {@code P4ParserEngine.TYPE_NEUTRAL}.
 *
 * <p>The default grammar decides a type while it parses: it tries the number rules, then the
 * boolean rules, then the string rules. This reader parses the shape once with
 * {@code tinyexpression-neutral.ubnf}, which knows no types, and decides the types afterwards on
 * the finished tree. It returns a tree of the typed grammar, so everything after the parser (candidate selection, root-hint projection, the six backends)
 * runs on it unchanged.
 *
 * <p>Two steps, neither of which backtracks:
 * <ol>
 *   <li>{@link #typesOf(Object)} and friends compute which of number / string / boolean an expression
 *       can be, from its literals, operators and functions;</li>
 *   <li>the builders pick one of them - the type the position asks for, else the type the formula
 *       gives away ({@link #hint}: a declaration, a parameter, a method's return type, {@code as},
 *       the branches) - and build the tree once. What nothing gives away is read as a number, and
 *       reported ({@link TypeNote}).</li>
 * </ol>
 *
 * <p>The rules the old order of alternatives implied are named in {@link HiddenRule}. Issue #291
 * decided for each whether it stays ({@code docs/type-neutral-reading.md}).
 *
 * <p>The Rust twin is {@code rust/tinyexpression-rs/src/type_neutral.rs}; keep the two alike.
 */
public final class TypeNeutralReader {

  /** The typed tree and the code-point span of every node in it, as the default parser returns them. */
  public record Reading(TinyExpressionP4AST.FormulaExpr tree, Map<Object, Span> spans,
      List<TypeNote> notes, TypeTable.Inputs inputs) {}

  /**
   * A place where the type was assumed rather than known, and the answer depends on it (#291):
   * nothing in the formula says what the expression is, so it is read as a number; or an
   * {@code if} gives one type where another is expected. Writing a type ({@code $a as string},
   * {@code var $a as string;}) settles the first.
   */
  public record TypeNote(Span span, String message) {}

  /** The text has the shape of a formula, but an expression stands where its type cannot. */
  public static final class TypeDecisionException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final transient Span span;

    TypeDecisionException(Span span, String message) {
      super(message);
      this.span = span;
    }

    /** Where the wrong expression is, in code points. */
    public Span span() {
      return span;
    }
  }

  private enum Type {
    NUMBER, STRING, BOOLEAN, OBJECT;

    String word() {
      return name().toLowerCase(java.util.Locale.ROOT);
    }

    /** The type a word written in the source names (the grammar admits only these). */
    static Type named(String word) {
      return switch (word) {
        case "string", "String" -> STRING;
        case "boolean", "Boolean" -> BOOLEAN;
        case "object", "Object" -> OBJECT;
        default -> NUMBER;
      };
    }
  }

  // The types an expression can be read as. OBJECT is never among them: every expression can stand
  // for an object, and only an `external` can be nothing else.
  private static final Set<Type> NONE = Set.of();
  private static final Set<Type> NUMBER = Set.of(Type.NUMBER);
  private static final Set<Type> STRING = Set.of(Type.STRING);
  private static final Set<Type> BOOLEAN = Set.of(Type.BOOLEAN);
  private static final Set<Type> ANY = Set.of(Type.NUMBER, Type.STRING, Type.BOOLEAN);
  private static final List<Type> VALUE_ORDER = List.of(Type.NUMBER, Type.STRING, Type.BOOLEAN);

  private static final Set<String> DAYS = Set.of(
      "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY");

  /** A comparison asks the values first; literals and operators leave one type anyway. */
  private static final List<Type> BY_VALUE = List.of(Type.BOOLEAN, Type.NUMBER, Type.STRING);

  /** The rules that work as the typed grammar had them. */
  private final Set<HiddenRule> old;
  private final Map<Object, org.unlaxer.tinyexpression.p4.neutral.generated.api.Span> source;
  private final Map<Object, Span> spans = new IdentityHashMap<>();
  /** Types of the expressions inside parentheses and match cases, asked for at every level. */
  private final Map<Object, Set<Type>> seen = new IdentityHashMap<>();
  private final Map<Object, Optional<Type>> hints = new IdentityHashMap<>();
  /** The type written for each variable in scope, or the one of its declared value. */
  private Map<String, Type> variables = new HashMap<>();
  private final Map<String, Type> methods = new HashMap<>();
  private final Set<TypeNote> notes = new LinkedHashSet<>();

  private TypeNeutralReader(Set<HiddenRule> old,
      Map<Object, org.unlaxer.tinyexpression.p4.neutral.generated.api.Span> source) {
    this.old = old;
    this.source = source;
  }

  /**
   * Reads a whole formula once.
   *
   * @return empty when the text does not have the shape of a formula
   * @throws TypeDecisionException when it has, but an expression has the wrong type
   */
  public static Optional<Reading> read(String text) {
    return retype(text, recognize(text), Set.of());
  }

  /**
   * What the formula reads from outside with a type of the table in effect, for the calculators to
   * check before each evaluation; {@link TypeTable.Inputs#NONE} without a table.
   *
   * @throws org.unlaxer.parser.ParseException when the formula does not fit the table
   */
  public static TypeTable.Inputs inputs(String text) {
    TypeTable table = TypeTable.current();
    if (table == null || text == null || text.isBlank()) return TypeTable.Inputs.NONE;
    try {
      return read(text).map(Reading::inputs).orElse(TypeTable.Inputs.NONE);
    } catch (TypeDecisionException wrong) {
      throw new org.unlaxer.parser.ParseException("Parse failed at offset "
          + text.offsetByCodePoints(0, wrong.span().start()) + " (" + wrong.getMessage() + "): " + text,
          wrong);
    }
  }

  /** Only the parser, for {@link #retype} and for its diagnostics. */
  static ParseResult<TinyExpressionNeutralAST> recognize(String text) {
    return TinyExpressionNeutralParser.parseEntry("TinyExpressionNeutral", null, text,
        new ParseOptions(true, false, false, true, Map.of()));
  }

  /**
   * Reads with some rules as the typed grammar had them, for comparisons only. With all of them the
   * tree is the one {@code ubnfc} returns.
   */
  static Optional<Reading> retype(
      String text, ParseResult<TinyExpressionNeutralAST> result, Set<HiddenRule> old) {
    if (!result.ok() || result.ast().isEmpty()) {
      return Optional.empty();
    }
    Formula tree = (Formula) result.ast().get();
    Map<Object, org.unlaxer.tinyexpression.p4.neutral.generated.api.Span> positions = result.nodeSpans();
    TypeTable table = TypeTable.current();
    TypeTable.Inputs inputs = TypeTable.Inputs.NONE;
    if (table != null) {
      positions = new IdentityHashMap<>(positions);
      TypeTableApplier.Applied applied = TypeTableApplier.apply(table, text, tree, positions);
      tree = applied.tree();
      inputs = new TypeTable.Inputs(table, applied.inputs());
    } else if (TypeTableApplier.usesTableSyntax(tree)) {
      // Only a type table gives it a meaning; the language itself does not have this syntax.
      return Optional.empty();
    }
    TypeNeutralReader reader = new TypeNeutralReader(old, positions);
    FormulaExpr formula = reader.formula(tree);
    return Optional.of(new Reading(formula, reader.spans, reader.notes.stream()
        .sorted(Comparator.<TypeNote>comparingInt(note -> note.span().start())
            .thenComparingInt(note -> note.span().end())).toList(), inputs));
  }

  private Span at(TinyExpressionNeutralAST node) {
    var span = source.get(node);
    return new Span(span.start(), span.end());
  }

  private <T extends TinyExpressionP4AST> T put(Span span, T node) {
    spans.put(node, span);
    return node;
  }

  private static TypeDecisionException wrong(Span span, String message) {
    return new TypeDecisionException(span, message);
  }

  private static TypeDecisionException mismatch(Span span, Type wanted, String found) {
    return wrong(span, "expected a " + wanted.word() + " expression, found " + found);
  }

  private static String describe(Set<Type> types) {
    return types.isEmpty() ? "not a value"
        : String.join(" or ", VALUE_ORDER.stream().filter(types::contains).map(Type::word).toList());
  }

  // ---------------------------------------------------- step 1: which types can this be?

  private Set<Type> typesOf(Object expression) {
    Set<Type> known = seen.get(expression);
    if (known == null) {
      Parts comparison = loneComparison(expression);
      known = comparison != null && comparison.rest().isEmpty()
          ? sideTypes(comparison.first()) : BOOLEAN;
      seen.put(expression, known);
    }
    return known;
  }

  /** One side of a comparison, or an expression without one. */
  private Set<Type> sideTypes(List<Object> side) {
    if (membershipAt(side) >= 0) {
      return BOOLEAN;
    }
    Parts sum = Parts.of(side, ADD);
    Set<Type> types = termTypes(sum.first());
    if (sum.rest().isEmpty()) {
      return types;
    }
    for (List<Object> term : sum.rest()) {
      types = both(types, termTypes(term));
    }
    return both(types, sum.ops().contains("-") ? NUMBER : Set.of(Type.NUMBER, Type.STRING));
  }

  private Set<Type> termTypes(List<Object> term) {
    Parts product = Parts.of(term, MULTIPLY);
    Set<Type> types = operandTypes(product.first().get(0));
    if (product.rest().isEmpty()) {
      return types;
    }
    for (List<Object> factor : product.rest()) {
      types = both(types, operandTypes(factor.get(0)));
    }
    return both(types, NUMBER);
  }

  private Set<Type> operandTypes(Object operand) {
    if (!(operand instanceof Postfix postfix)) {
      return primaryTypes(operand);
    }
    return postfix.suffixes().get(postfix.suffixes().size() - 1) instanceof MemberCall call
        ? only(memberType(memberName(call))) : STRING;
  }

  private Set<Type> primaryTypes(Object base) {
    if (base instanceof Numeral) return NUMBER;
    if (base instanceof Text || base instanceof Cast) return STRING;
    if (base instanceof Variable || base instanceof Call) return ANY;
    if (base instanceof If) return ANY;
    if (base instanceof Paren node) {
      if (node.thenExpr().isEmpty()) return typesOf(node.value());
      // A number, as the typed grammar had it, or what its branches are.
      Type branches = old.contains(HiddenRule.TERNARY_IS_NUMBER) ? null
          : join(node.thenExpr().get(), node.elseExpr().orElseThrow());
      return branches == null || branches == Type.NUMBER ? NUMBER
          : Set.of(Type.NUMBER, branches);
    }
    if (base instanceof Match node) {
      Set<Type> types = typesOf(defaultOf(node).value());
      for (Case entry : node.cases()) {
        types = both(types, typesOf(entry.value()));
      }
      return types;
    }
    if (base instanceof External node) {
      Type type = externalType(node);
      return type == Type.OBJECT ? NONE : Set.of(type);
    }
    if (base instanceof Function node) return only(functionType(node.name()));
    return base instanceof Name name && isTruth(name) ? BOOLEAN : NONE;
  }

  private static Set<Type> both(Set<Type> left, Set<Type> right) {
    if (left.containsAll(right)) return right;
    if (right.containsAll(left)) return left;
    return Set.copyOf(left.stream().filter(right::contains).toList());
  }

  private static Set<Type> only(Type type) {
    return type == null ? NONE : Set.of(type);
  }

  // ------- what the formula gives away about an expression that can be several types

  /**
   * The type written for the parts of an expression, or null. It only chooses among the possible
   * types and rejects nothing: {@code $x * 2} stays readable when {@code $x} is declared a string.
   */
  private Type hint(Object expression) {
    if (old.contains(HiddenRule.NUMBER_FIRST)) return null;
    Optional<Type> known = hints.get(expression);
    if (known == null) {
      Parts comparison = loneComparison(expression);
      known = Optional.ofNullable(comparison != null && comparison.rest().isEmpty()
          ? sideHint(comparison.first()) : Type.BOOLEAN);
      hints.put(expression, known);
    }
    return known.orElse(null);
  }

  private Type sideHint(List<Object> side) {
    if (old.contains(HiddenRule.NUMBER_FIRST)) return null;
    Type only = single(sideTypes(side));
    if (only != null) return only;
    Parts sum = Parts.of(side, ADD);
    Type hint = termHint(sum.first());
    if (sum.rest().isEmpty()) return hint;
    // One string makes `+` a concatenation, as in `'a' + $b`.
    for (List<Object> term : sum.rest()) {
      Type next = termHint(term);
      if (hint == null || next == Type.STRING) hint = next == null ? hint : next;
    }
    return hint == Type.BOOLEAN ? null : hint;
  }

  private Type termHint(List<Object> term) {
    // A product and a postfix have one type, which sideHint has asked for.
    if (term.size() != 1) return null;
    Object operand = term.get(0);
    if (operand instanceof Variable variable) {
      return variable.type().isPresent() ? valueType(Type.named(variable.type().get().name()))
          : variables.get(variable.name());
    }
    if (operand instanceof Call call) return methods.get(call.name());
    if (operand instanceof If node) {
      return old.contains(HiddenRule.IF_IS_ANY) ? null : join(node.thenExpr(), node.elseExpr());
    }
    if (operand instanceof Paren node) {
      return node.thenExpr().isEmpty() ? hint(node.value())
          : join(node.thenExpr().get(), node.elseExpr().orElseThrow());
    }
    if (operand instanceof Match node) {
      List<Type> values = new ArrayList<>();
      node.cases().forEach(entry -> values.add(hint(entry.value())));
      values.add(hint(defaultOf(node).value()));
      return join(values);
    }
    return single(operandTypes(operand));
  }

  private Type join(Object thenExpr, Object elseExpr) {
    return join(Arrays.asList(hint(thenExpr), hint(elseExpr)));
  }

  /** The one type of several parts; null when they differ or nothing is known of any. */
  private static Type join(List<Type> parts) {
    Type joined = null;
    for (Type part : parts) {
      if (part == null) continue;
      if (joined != null && joined != part) return null;
      joined = part;
    }
    return joined;
  }

  private static Type single(Set<Type> types) {
    return types.size() == 1 ? types.iterator().next() : null;
  }

  /** {@code object} says nothing about the value it holds. */
  private static Type valueType(Type written) {
    return written == Type.OBJECT ? null : written;
  }

  /**
   * The type of an expression whose position accepts any: the written one, else the first possible
   * one of {@code order}; null when it has none.
   */
  private Type decide(Object expression, List<Type> order) {
    Set<Type> types = typesOf(expression);
    Type known = passesValueOn(expression) ? certain(expression) : hint(expression);
    if (known != null && types.contains(known)) return known;
    if (types.contains(Type.NUMBER) && types.contains(Type.STRING)) report(expression);
    return first(order, types);
  }

  /**
   * The type every value of the expression has, or null. A variable has none, even with a type
   * written for it: it may hold a value of another kind, and that is the answer (#282).
   */
  private Type certain(Object expression) {
    if (old.contains(HiddenRule.NUMBER_FIRST)) return null;
    Object bare = bare(expression);
    if (bare instanceof Variable) return null;
    if (bare instanceof If node) {
      return old.contains(HiddenRule.IF_IS_ANY) ? null : certain(node.thenExpr(), node.elseExpr());
    }
    if (bare instanceof Paren node) {
      return node.thenExpr().isEmpty() ? certain(node.value())
          : certain(node.thenExpr().get(), node.elseExpr().orElseThrow());
    }
    return hint(expression);
  }

  private Type certain(Object thenExpr, Object elseExpr) {
    Type type = certain(thenExpr);
    return type == certain(elseExpr) ? type : null;
  }

  /**
   * Whether an expression is a variable, a method call, an {@code if} or a ternary alone: it is the
   * value it has, and no operator reads it as a type.
   */
  private static boolean passesValueOn(Object expression) {
    Object bare = bare(expression);
    return bare instanceof Variable || bare instanceof Call || bare instanceof If
        || bare instanceof Paren paren
            && (paren.thenExpr().isPresent() || passesValueOn(paren.value()));
  }

  /**
   * Records that nothing says whether an expression is a number, where that changes the answer. A
   * variable, a call or an {@code if} alone is passed on as the value it has, so it does not.
   */
  private void report(Object expression) {
    Object bare = bare(expression);
    if (bare == null) {
      note(at(items(expression)), "+ of unknown types adds numbers");
    } else if (bare instanceof Match) {
      note(at(items(expression)), "this match of unknown types gives a number");
    } else if (bare instanceof Paren paren && paren.thenExpr().isEmpty()) {
      report(paren.value());
    }
  }

  private void note(Span span, String message) {
    notes.add(new TypeNote(span, message));
  }

  // ---------------------------------------------------------- step 2: build the tree, once

  private Object typed(Object expression, Type wanted) {
    return switch (wanted) {
      case NUMBER -> number(expression);
      case STRING -> string(expression);
      case BOOLEAN -> bool(expression);
      case OBJECT -> object(expression);
    };
  }

  private BinaryExpr number(Object expression) {
    return numberSide(loneSide(expression, Type.NUMBER));
  }

  private StringConcatExpr string(Object expression) {
    return stringSide(loneSide(expression, Type.STRING));
  }

  /** The items of a number or string expression, which has no comparison in it. */
  private List<Object> loneSide(Object expression, Type wanted) {
    Parts comparison = loneComparison(expression);
    if (comparison == null || !comparison.rest().isEmpty()) {
      throw mismatch(at(items(expression)), wanted, "boolean");
    }
    return comparison.first();
  }

  private void noMembership(List<Object> side, Type wanted) {
    if (membershipAt(side) >= 0) {
      throw mismatch(at(side), wanted, "boolean");
    }
  }

  private BinaryExpr numberSide(List<Object> side) {
    noMembership(side, Type.NUMBER);
    Parts sum = Parts.of(side, ADD);
    return put(at(side), new BinaryExpr(numberTerm(sum.first()), sum.ops(),
        sum.rest().stream().<TinyExpressionP4AST>map(this::numberTerm).toList()));
  }

  private BinaryExpr numberTerm(List<Object> term) {
    Parts product = Parts.of(term, MULTIPLY);
    return put(at(term), new BinaryExpr(numberFactor(product.first().get(0)), product.ops(),
        product.rest().stream().map(factor -> numberFactor(factor.get(0))).toList()));
  }

  private TinyExpressionP4AST numberFactor(Object operand) {
    if (operand instanceof Postfix postfix) {
      return member(postfix, Type.NUMBER);
    }
    // The parser wraps the text of a number the same way.
    return operand instanceof Numeral numeral
        ? put(wordSpan(numeral, numeral.text()),
            new BinaryExpr(null, List.of(numeral.text()), List.of()))
        : (TinyExpressionP4AST) primary(operand, Type.NUMBER);
  }

  private StringConcatExpr stringSide(List<Object> side) {
    noMembership(side, Type.STRING);
    Parts sum = Parts.of(side, ADD);
    if (sum.ops().contains("-")) {
      throw wrong(at(side), "- needs number operands");
    }
    return put(at(side), new StringConcatExpr(stringTerm(sum.first()), sum.ops(),
        sum.rest().stream().map(this::stringTerm).toList()));
  }

  private Object stringTerm(List<Object> term) {
    if (term.size() != 1) {
      throw wrong(at(term), "* and / need number operands");
    }
    Object operand = term.get(0);
    if (operand instanceof Postfix postfix) {
      return slices(postfix);
    }
    if (operand instanceof Text text) {
      return text.text();
    }
    if (operand instanceof Cast cast) {
      return put(at(cast), new StringCastVariableRefExpr(cast.name()));
    }
    if (operand instanceof Variable variable && variable.type().isPresent()
        && variable.type().get().explicit().isPresent()
        && Type.named(variable.type().get().name()) == Type.STRING) {
      return put(at(variable), new StringTypedVariableRefExpr(variable.name()));
    }
    return primary(operand, Type.STRING);
  }

  /** {@code $x.trim()}, {@code $x[0:3]}, {@code $x.trim()[1:]}; at most two slices in a row. */
  private Object slices(Postfix postfix) {
    List<Object> suffixes = postfix.suffixes();
    int members = 0;
    while (members < suffixes.size() && suffixes.get(members) instanceof MemberCall) members++;
    List<Object> cuts = suffixes.subList(members, suffixes.size());
    if (cuts.isEmpty()) {
      return member(postfix, Type.STRING);
    }
    if (members > 1 || cuts.size() > 2 || !cuts.stream().allMatch(Slice.class::isInstance)) {
      throw wrong(at(postfix), "a slice takes a variable, a string or one method call, "
          + "and at most one more slice");
    }
    int start = at(postfix).start();
    Object value = members == 0 ? sliceReceiver(postfix.base())
        : memberOf(postfix.base(), (MemberCall) suffixes.get(0), start, Type.STRING);
    for (Object suffix : cuts) {
      Slice cut = (Slice) suffix;
      value = put(new Span(start, at(cut).end()), new SliceExpr(value,
          cut.start().map(this::number), cut.end().map(this::number), cut.step().map(this::number)));
    }
    return value;
  }

  private Object sliceReceiver(Object base) {
    if (base instanceof Text text) {
      return text.text();
    }
    if (base instanceof Paren paren && paren.thenExpr().isEmpty()) {
      return bare(paren.value()) instanceof Variable variable
          ? variable(variable) : string(paren.value());
    }
    if (base instanceof Variable || base instanceof Call || base instanceof Function
        || base instanceof External) {
      return primary(base, Type.STRING);
    }
    throw wrong(primarySpan(base), "this cannot be sliced");
  }

  private BooleanOrExpr bool(Object expression) {
    List<Object> or = items(expression);
    Parts parts = Parts.of(or, OR);
    return put(at(or), new BooleanOrExpr(booleanAnd(parts.first()), parts.ops(),
        parts.rest().stream().map(this::booleanAnd).toList()));
  }

  private BooleanAndExpr booleanAnd(List<Object> and) {
    Parts parts = Parts.of(and, AND);
    return put(at(and), new BooleanAndExpr(booleanXor(parts.first()), parts.ops(),
        parts.rest().stream().map(this::booleanXor).toList()));
  }

  private BooleanXorExpr booleanXor(List<Object> xor) {
    Parts parts = Parts.of(xor, XOR);
    return put(at(xor), new BooleanXorExpr(booleanFactor(parts.first()), parts.ops(),
        parts.rest().stream().map(this::booleanFactor).toList()));
  }

  private BooleanFactorExpr booleanFactor(List<Object> factor) {
    Parts comparison = Parts.of(factor, COMPARE);
    if (!comparison.rest().isEmpty()) {
      return put(at(factor), new BooleanFactorExpr(compare(comparison, BY_VALUE)));
    }
    return put(factor.size() == 1 ? operandSpan(factor.get(0)) : at(factor),
        new BooleanFactorExpr(booleanAtom(factor)));
  }

  /** The type both sides of a comparison are compared as; null when there is none. */
  private Type comparedAs(Parts comparison, List<Type> order) {
    if (comparison.rest().size() != 1) return null;
    boolean equality = isEquality(comparison.ops().get(0));
    Set<Type> both = both(sideTypes(comparison.first()), sideTypes(comparison.rest().get(0)));
    if (equality && !both.contains(Type.BOOLEAN)) {
      Type written = join(Arrays.asList(
          sideHint(comparison.first()), sideHint(comparison.rest().get(0))));
      if (written != null && both.contains(written)) return written;
    }
    for (Type type : order) {
      if (both.contains(type) && (equality || type == Type.NUMBER)) return type;
    }
    return null;
  }

  private TinyExpressionP4AST compare(Parts comparison, List<Type> order) {
    String op = comparison.ops().get(0);
    List<Object> left = comparison.first();
    List<Object> right = comparison.rest().get(0);
    if (comparison.rest().size() > 1) {
      int end = at(right).end();
      throw wrong(new Span(end, end), comparison.ops().get(1) + " cannot follow another comparison");
    }
    Type type = comparedAs(comparison, order);
    if (type == null) {
      Set<Type> l = sideTypes(left);
      Set<Type> r = sideTypes(right);
      if (l.isEmpty()) {
        explain(left);
      } else if (r.isEmpty()) {
        explain(right);
      }
      boolean equality = isEquality(op);
      throw wrong(at(!equality && l.contains(Type.NUMBER) ? right : left), equality
          ? op + " cannot compare " + describe(l) + " with " + describe(r)
          : op + " needs number operands");
    }
    Span span = new Span(at(left).start(), at(right).end());
    if (type == Type.NUMBER && isEquality(op) && sideTypes(left).contains(Type.STRING)
        && sideTypes(right).contains(Type.STRING)
        && sideHint(left) == null && sideHint(right) == null) {
      note(span, "this comparison of unknown types compares numbers");
    }
    return put(span, switch (type) {
      case BOOLEAN -> new BooleanEqualityExpr(booleanAtom(left), op, booleanAtom(right));
      case STRING -> new StringComparisonExpr(stringSide(left), op, stringSide(right));
      default -> new ComparisonExpr(numberSide(left), op, numberSide(right));
    });
  }

  /** Fails with the reason a side that has no possible type is wrong. */
  private void explain(List<Object> side) {
    Parts sum = Parts.of(side, ADD);
    if (!sum.ops().contains("-") && termTypes(sum.first()).equals(STRING)) {
      stringSide(side);
    } else {
      numberSide(side);
    }
  }

  private Object booleanAtom(List<Object> side) {
    int at = membershipAt(side);
    if (at >= 0) {
      Membership call = (Membership) side.get(at);
      if (at + 1 < side.size()) {
        throw wrong(new Span(at(call).end(), at(side).end()), "only a comparison can follow .in()");
      }
      return put(at(side), new InExpr(stringSide(side.subList(0, at)),
          call.candidates().stream().map(this::plainString).toList()));
    }
    if (side.size() != 1) {
      Set<Type> types = sideTypes(side);
      if (types.isEmpty()) {
        explain(side);
      }
      throw mismatch(at(side), Type.BOOLEAN, describe(types));
    }
    Object operand = side.get(0);
    if (operand instanceof Postfix postfix) {
      return member(postfix, Type.BOOLEAN);
    }
    return operand instanceof Name name && isTruth(name)
        ? name.text() : primary(operand, Type.BOOLEAN);
  }

  private ObjectExpr object(Object expression) {
    Type type = decide(expression, VALUE_ORDER);
    Object value;
    if (type != null) {
      value = typed(expression, type);
    } else if (isObjectExternal(bare(expression))) {
      value = primary(bare(expression), Type.OBJECT);
    } else {
      throw noType(expression);
    }
    return put(at(items(expression)), new ObjectExpr(value));
  }

  /** The error for an expression that can be no type at all, at the part that is wrong. */
  private TypeDecisionException noType(Object expression) {
    Parts comparison = loneComparison(expression);
    if (comparison != null) {
      try {
        explain(comparison.first());
      } catch (TypeDecisionException reason) {
        return reason;
      }
    }
    return wrong(at(items(expression)), "this expression has no type");
  }

  // ------------------------------ primaries: most have one shape whatever type is wanted

  private Object primary(Object base, Type wanted) {
    if (base instanceof Variable variable) {
      return variable(variable);
    }
    if (base instanceof Call call) {
      return put(at(call), new MethodInvocationExpr(call.name(), arguments(call.args())));
    }
    if (base instanceof If node) {
      Type found = hint(node);
      if (found != null && found != wanted) {
        note(at(node), "this if gives a " + found.word() + ", read as a " + wanted.word());
      }
      return put(at(node), new IfExpr(
          bool(node.condition()), branch(node.thenExpr()), branch(node.elseExpr())));
    }
    if (base instanceof Paren node) {
      if (node.thenExpr().isEmpty()) {
        return typed(node.value(), wanted);
      }
      if (primaryTypes(node).contains(wanted)) {
        return put(at(node), ternary(
            node.value(), node.thenExpr().get(), node.elseExpr().orElseThrow()));
      }
    }
    if (base instanceof Match node) {
      return match(node, wanted);
    }
    if (base instanceof External node && externalType(node) == wanted) {
      return external(node, wanted);
    }
    if (base instanceof Function node) {
      Type type = functionType(node.name());
      if (type == null) throw wrong(at(node), "unknown function " + node.name());
      if (type == wanted) return function(node);
    }
    if (base instanceof Name name && !isTruth(name)) {
      throw wrong(primarySpan(name), unknownName(name.text()));
    }
    throw mismatch(primarySpan(base), wanted,
        isObjectExternal(base) ? Type.OBJECT.word() : describe(primaryTypes(base)));
  }

  private VariableRefExpr variable(Variable variable) {
    return put(at(variable),
        new VariableRefExpr(variable.name(), variable.type().map(TypeRef::name)));
  }

  private TernaryExpr ternary(Object condition, Object thenExpr, Object elseExpr) {
    return new TernaryExpr(bool(condition), branch(thenExpr), branch(elseExpr));
  }

  private TinyExpressionP4AST external(External node, Type type) {
    Optional<QualifiedNameExpr> className = node.className().map(this::qualified);
    Optional<ArgumentsExpr> args = arguments(node.args());
    return put(at(node), switch (type) {
      case NUMBER -> new ExternalNumberInvocationExpr(className, node.name(), args);
      case STRING -> new ExternalStringInvocationExpr(className, node.name(), args);
      case BOOLEAN -> new ExternalBooleanInvocationExpr(className, node.name(), args);
      case OBJECT -> new ExternalObjectInvocationExpr(className, node.name(), args);
    });
  }

  private TinyExpressionP4AST match(Match node, Type wanted) {
    Case first = node.cases().get(0);
    List<Case> more = node.cases().subList(1, node.cases().size());
    Default last = defaultOf(node);
    return put(at(node), switch (wanted) {
      case STRING -> new StringMatchExpr(stringCase(first), more.stream().map(this::stringCase).toList(),
          put(at(last), new StringDefaultCaseExpr(stringValue(last.value()))));
      case BOOLEAN -> new BooleanMatchExpr(booleanCase(first), more.stream().map(this::booleanCase).toList(),
          put(at(last), new BooleanDefaultCaseExpr(booleanValue(last.value()))));
      default -> new NumberMatchExpr(numberCase(first), more.stream().map(this::numberCase).toList(),
          put(at(last), new NumberDefaultCaseExpr(numberValue(last.value()))));
    });
  }

  private NumberCaseExpr numberCase(Case node) {
    return put(at(node), new NumberCaseExpr(bool(node.condition()), numberValue(node.value())));
  }

  private StringCaseExpr stringCase(Case node) {
    return put(at(node), new StringCaseExpr(bool(node.condition()), stringValue(node.value())));
  }

  private BooleanCaseExpr booleanCase(Case node) {
    return put(at(node), new BooleanCaseExpr(bool(node.condition()), booleanValue(node.value())));
  }

  private NumberCaseValueExpr numberValue(Object value) {
    return put(at(items(value)), new NumberCaseValueExpr(number(value)));
  }

  private StringCaseValueExpr stringValue(Object value) {
    return put(at(items(value)), new StringCaseValueExpr(string(value)));
  }

  private BooleanCaseValueExpr booleanValue(Object value) {
    return put(at(items(value)), new BooleanCaseValueExpr(bool(value)));
  }

  /**
   * {@code unknown name X}, and how to go on when {@code X} is a function or a word that starts a
   * declaration. The typed grammar said what it expected after these words ({@code sqrt} →
   * {@code (}, {@code var} → {@code $}); this reading reads them as a bare name, so the message
   * says it instead (#290). Same wording as the Rust {@code type_neutral::unknown_name}.
   */
  static String unknownName(String name) {
    if (functionType(name) != null) {
      return "unknown name " + name + " (a function call is written " + name + "(...))";
    }
    if (name.equals("var") || name.equals("variable")) {
      return "unknown name " + name + " (a variable declaration is written " + name + " $name ...;)";
    }
    if (name.equals("import")) {
      return "unknown name import (an import is written import Class#method as name;)";
    }
    return "unknown name " + name;
  }

  private static Type functionType(String name) {
    return switch (name) {
      case "sin", "cos", "tan", "sqrt", "min", "max", "random", "abs", "round", "ceil", "floor",
          "pow", "log", "exp", "toNum", "len", "length" -> Type.NUMBER;
      case "toUpperCase", "toLowerCase", "trim" -> Type.STRING;
      case "startsWith", "endsWith", "contains", "isPresent", "inTimeRange", "inDayTimeRange",
          "not" -> Type.BOOLEAN;
      default -> null;
    };
  }

  private TinyExpressionP4AST function(Function node) {
    String name = node.name();
    List<Object> args = node.args();
    int least = switch (name) {
      case "random" -> 0;
      case "startsWith", "endsWith", "contains", "pow", "toNum", "inTimeRange" -> 2;
      case "inDayTimeRange" -> 4;
      default -> 1;
    };
    boolean more = switch (name) {
      case "min", "max", "startsWith", "endsWith", "contains" -> true;
      default -> false;
    };
    if (args.size() < least || args.size() > least && !more) {
      throw wrong(at(node), name + " does not take " + args.size() + " arguments");
    }
    return put(at(node), switch (name) {
      case "sin" -> new SinExpr(argument(args.get(0)));
      case "cos" -> new CosExpr(argument(args.get(0)));
      case "tan" -> new TanExpr(argument(args.get(0)));
      case "sqrt" -> new SqrtExpr(argument(args.get(0)));
      case "abs" -> new AbsExpr(argument(args.get(0)));
      case "round" -> new RoundExpr(argument(args.get(0)));
      case "ceil" -> new CeilExpr(argument(args.get(0)));
      case "floor" -> new FloorExpr(argument(args.get(0)));
      case "log" -> new LogExpr(argument(args.get(0)));
      case "exp" -> new ExpExpr(argument(args.get(0)));
      case "random" -> new RandomExpr();
      case "min" -> new MinExpr(argument(args.get(0)), rest(args).map(this::argument).toList());
      case "max" -> new MaxExpr(argument(args.get(0)), rest(args).map(this::argument).toList());
      case "pow" -> new PowExpr(argument(args.get(0)), argument(args.get(1)));
      case "toNum" -> new ToNumExpr(plainString(args.get(0)), argument(args.get(1)));
      case "len", "length" -> new LengthExpr(plainString(args.get(0)));
      case "toUpperCase" -> new ToUpperCaseExpr(plainString(args.get(0)));
      case "toLowerCase" -> new ToLowerCaseExpr(plainString(args.get(0)));
      case "trim" -> new TrimExpr(plainString(args.get(0)));
      case "startsWith" -> new StartsWithExpr(
          plainString(args.get(0)), rest(args).map(this::plainString).toList());
      case "endsWith" -> new EndsWithExpr(
          plainString(args.get(0)), rest(args).map(this::plainString).toList());
      case "contains" -> new ContainsExpr(
          plainString(args.get(0)), rest(args).map(this::plainString).toList());
      case "isPresent" -> {
        if (!(bare(args.get(0)) instanceof Variable variable)) {
          throw wrong(at(items(args.get(0))), "isPresent takes a variable");
        }
        yield new IsPresentExpr(variable(variable));
      }
      case "inTimeRange" -> new InTimeRangeExpr(plainNumber(args.get(0)), plainNumber(args.get(1)));
      case "inDayTimeRange" -> new InDayTimeRangeExpr(day(args.get(0)), plainNumber(args.get(1)),
          day(args.get(2)), plainNumber(args.get(3)));
      default -> new NotExpr(bool(plain(args.get(0), Type.BOOLEAN)));
    });
  }

  private static java.util.stream.Stream<Object> rest(List<Object> args) {
    return args.stream().skip(1);
  }

  private String day(Object argument) {
    if (bare(argument) instanceof Name name && DAYS.contains(name.text())) {
      return name.text();
    }
    throw wrong(at(items(argument)), "expected a day of the week (MONDAY to SUNDAY)");
  }

  private static Type memberType(String name) {
    return switch (name) {
      case "toUpperCase", "toLowerCase", "trim" -> Type.STRING;
      case "length" -> Type.NUMBER;
      case "startsWith", "endsWith", "contains" -> Type.BOOLEAN;
      default -> null;
    };
  }

  private static String memberName(MemberCall call) {
    return call.name().substring(1);
  }

  /** {@code $x.trim()}: exactly one call on a receiver the language allows. */
  private TinyExpressionP4AST member(Postfix postfix, Type wanted) {
    List<Object> suffixes = postfix.suffixes();
    if (suffixes.get(suffixes.size() - 1) instanceof Slice) {
      throw mismatch(at(postfix), wanted, "string");
    }
    if (suffixes.size() != 1) {
      throw wrong(at(postfix), "a method call can only follow a variable");
    }
    return memberOf(postfix.base(), (MemberCall) suffixes.get(0), at(postfix).start(), wanted);
  }

  private TinyExpressionP4AST memberOf(Object base, MemberCall call, int start, Type wanted) {
    Span span = new Span(start, at(call).end());
    String name = memberName(call);
    Type type = memberType(name);
    List<Object> args = call.args();
    if (type == null) {
      throw wrong(at(call), "unknown method ." + name + "()");
    }
    if (type != wanted) {
      throw mismatch(span, wanted, type.word());
    }
    if ((type == Type.BOOLEAN) == args.isEmpty()) {
      throw wrong(at(call), "." + name + "() does not take " + args.size() + " arguments");
    }
    if (type != Type.BOOLEAN) {
      if (!(base instanceof Variable variable)) {
        throw wrong(primarySpan(base), "." + name + "() can only follow a variable");
      }
      VariableRefExpr receiver = variable(variable);
      return put(span, switch (name) {
        case "toUpperCase" -> new ToUpperCaseDotExpr(receiver);
        case "toLowerCase" -> new ToLowerCaseDotExpr(receiver);
        case "trim" -> new TrimDotExpr(receiver);
        default -> new LengthDotExpr(receiver);
      });
    }
    Object receiver;
    if (base instanceof Variable variable) {
      receiver = variable(variable);
    } else if (base instanceof Function inner && functionType(inner.name()) == Type.STRING) {
      receiver = function(inner);
    } else {
      throw wrong(primarySpan(base), "." + name + "() can only follow a variable");
    }
    List<StringConcatExpr> patterns = args.stream().map(this::plainString).toList();
    return put(span, switch (name) {
      case "startsWith" -> new StartsWithDotExpr(receiver, patterns);
      case "endsWith" -> new EndsWithDotExpr(receiver, patterns);
      default -> new ContainsDotExpr(receiver, patterns);
    });
  }

  // ------------------------------------------------------ positions that ask for no type

  /** The type of an expression whose position accepts any; null when it has none. */
  private Type open(Object expression) {
    Type type = decide(expression, List.of(Type.NUMBER, Type.BOOLEAN, Type.STRING));
    return type == null && isObjectExternal(bare(expression)) ? Type.OBJECT : type;
  }

  private static Type first(List<Type> order, Set<Type> types) {
    for (Type type : order) {
      if (types.contains(type)) return type;
    }
    return null;
  }

  /** A single comparison without the boolean wrapper, when it compares as one of {@code shapes}. */
  private TinyExpressionP4AST bareComparison(Object expression, List<Type> shapes) {
    List<Type> order = old.contains(HiddenRule.BARE_COMPARISON) ? shapes : BY_VALUE;
    Parts comparison = loneComparison(expression);
    Type type = comparison == null ? null : comparedAs(comparison, order);
    return type != null && shapes.contains(type) ? compare(comparison, order) : null;
  }

  private Optional<ArgumentsExpr> arguments(List<Object> args) {
    if (args.isEmpty()) {
      return Optional.empty();
    }
    Span span = new Span(at(items(args.get(0))).start(), at(items(args.get(args.size() - 1))).end());
    return Optional.of(put(span, new ArgumentsExpr(args.stream().map(this::argument).toList())));
  }

  private ArgumentExpressionExpr argument(Object argument) {
    Object value;
    if (argument instanceof Ternary node) {
      value = put(at(node), ternary(node.condition(), node.thenExpr(), node.elseExpr()));
    } else {
      // `==` between unknown types is wrapped here, like every boolean expression.
      value = bareComparison(argument, List.of(Type.NUMBER, Type.STRING));
      if (value == null) value = expression(argument);
    }
    return put(at(items(argument)), new ArgumentExpressionExpr(value));
  }

  /** An argument whose position asks for a type; a ternary cannot stand there. */
  private Object plain(Object argument, Type wanted) {
    if (argument instanceof Ternary) {
      throw mismatch(at(items(argument)), wanted, "a ternary");
    }
    return argument;
  }

  private StringConcatExpr plainString(Object argument) {
    return string(plain(argument, Type.STRING));
  }

  private BinaryExpr plainNumber(Object argument) {
    return number(plain(argument, Type.NUMBER));
  }

  private BranchExpressionExpr branch(Object expression) {
    Object value = bareComparison(expression, VALUE_ORDER);
    if (value == null) {
      Type type = open(expression);
      if (type == null) throw noType(expression);
      value = typed(expression, type);
    }
    return put(at(items(expression)), new BranchExpressionExpr(value));
  }

  private ExpressionExpr expression(Object expression) {
    Type type = open(expression);
    Object value;
    if (type != null) {
      value = typed(expression, type);
    } else if (bare(expression) instanceof Paren paren && paren.thenExpr().isEmpty()) {
      value = expression(paren.value());
    } else {
      throw noType(expression);
    }
    return put(at(items(expression)), new ExpressionExpr(value));
  }

  // --------------------------------------------- declarations, methods, the whole formula

  private TinyExpressionP4AST declaration(VariableDeclaration node) {
    Type type;
    if (node.type().isPresent()) {
      type = Type.named(node.type().get().name());
    } else if (node.value().isEmpty()) {
      type = Type.NUMBER;
    } else {
      Object value = node.value().get();
      type = hint(value);
      if (type == null && typesOf(value).equals(ANY)) {
        note(at(node), "a variable declared without a type is a number");
      }
      if (type == null || !typesOf(value).contains(type)) type = decide(value, VALUE_ORDER);
      if (type == null) type = Type.OBJECT;
    }
    Optional<OnlyIfAbsentExpr> absent = node.onlyIfAbsent()
        .map(only -> put(at(only), new OnlyIfAbsentExpr()));
    TinyExpressionP4AST declared = put(at(node), switch (type) {
      case NUMBER -> new NumberVariableDeclarationExpr(
          node.name(), absent, node.value().map(this::number), node.description());
      case STRING -> new StringVariableDeclarationExpr(
          node.name(), absent, node.value().map(this::string), node.description());
      case BOOLEAN -> new BooleanVariableDeclarationExpr(
          node.name(), absent, node.value().map(this::bool), node.description());
      case OBJECT -> new ObjectVariableDeclarationExpr(
          node.name(), absent, node.value().map(this::object), node.description());
    });
    variables.put(node.name(), valueType(type));
    return declared;
  }

  private TinyExpressionP4AST method(MethodDeclaration node) {
    Optional<MethodParametersExpr> parameters = node.parameters().map(all -> put(at(all),
        new MethodParametersExpr(all.values().stream().map(one -> put(at(one),
            new MethodParameterExpr(one.name(), one.type()))).toList())));
    // A parameter hides a variable of the same name; without a type it hides that one's too.
    Map<String, Type> outer = variables;
    variables = new HashMap<>(outer);
    node.parameters().ifPresent(all -> all.values().forEach(one ->
        variables.put(one.name(), one.type().map(Type::named).map(TypeNeutralReader::valueType)
            .orElse(null))));
    Object body = node.expression();
    TinyExpressionP4AST method = put(at(node), switch (Type.named(node.type())) {
      case NUMBER -> new NumberMethodDeclarationExpr(node.name(), parameters, number(body));
      case STRING -> new StringMethodDeclarationExpr(node.name(), parameters, string(body));
      case BOOLEAN -> new BooleanMethodDeclarationExpr(node.name(), parameters, bool(body));
      case OBJECT -> new ObjectMethodDeclarationExpr(node.name(), parameters, object(body));
    });
    variables = outer;
    return method;
  }

  /**
   * The whole formula. A {@code match} with a type written in a case is left to the projection of
   * {@link HiddenRule#ROOT_HINT}, which knows the result type asked for and rejects another one.
   */
  private ExpressionExpr root(Object expression) {
    if (!(typesOf(expression).contains(Type.NUMBER) && typedMatch(expression))) {
      return expression(expression);
    }
    return put(at(items(expression)), new ExpressionExpr(number(expression)));
  }

  /** A {@code match} alone with a case that is a variable with a type written at it. */
  private static boolean typedMatch(Object expression) {
    Object bare = bare(expression);
    if (bare instanceof Match node) {
      return typedVariable(defaultOf(node).value())
          || node.cases().stream().anyMatch(entry -> typedVariable(entry.value()));
    }
    return bare instanceof Paren paren && paren.thenExpr().isEmpty() && typedMatch(paren.value());
  }

  private static boolean typedVariable(Object value) {
    Object bare = bare(value);
    return bare instanceof Variable variable && variable.type().isPresent()
        || bare instanceof Paren paren && paren.thenExpr().isEmpty() && typedVariable(paren.value());
  }

  private FormulaExpr formula(Formula node) {
    node.methods().forEach(one -> methods.put(one.name(), valueType(Type.named(one.type()))));
    List<Object> declarations = node.declarations().stream().<Object>map(this::declaration).toList();
    // Annotations leave nothing in the typed tree, but their values must be expressions.
    for (Annotation annotation : node.annotations()) {
      annotation.parameters().forEach(parameter -> expression(parameter.value()));
    }
    return put(at(node), new FormulaExpr(
        node.imports().stream().map(one -> put(at(one), new ImportDeclarationExpr(
            qualified(one.className()), one.method(), one.alias()))).toList(),
        declarations,
        root(node.expression()),
        node.methods().stream().<Object>map(this::method).toList(),
        node.codeBlocks().stream().map(one -> put(at(one), new CodeBlockExpr(one.source()))).toList()));
  }

  private QualifiedNameExpr qualified(QualifiedName name) {
    return put(at(name), new QualifiedNameExpr(name.head(), name.tail()));
  }

  // --------------------------------------------------- what TypeTable and its applier ask

  /** Whether the language itself has a function of this name. */
  public static boolean isLanguageFunction(String name) {
    return functionType(name) != null;
  }

  static boolean isDay(String name) {
    return DAYS.contains(name);
  }

  /** The type a function or a {@code .method()} of the language gives; null for an unknown name. */
  static TypeTable.Type typeOfFunction(String name) {
    return tableType(functionType(name));
  }

  static TypeTable.Type typeOfMember(String name) {
    return tableType(memberType(name));
  }

  private static TypeTable.Type tableType(Type type) {
    return type == null ? null : new TypeTable.Type(type.word());
  }

  /** What a function of the language takes; null for a name or anything. */
  static TypeTable.Type argumentType(String name, int index) {
    return switch (name) {
      case "isPresent" -> null;
      case "inDayTimeRange" -> index % 2 == 0 ? null : TypeTable.Type.NUMBER;
      case "not" -> TypeTable.Type.BOOLEAN;
      case "toNum" -> index == 0 ? TypeTable.Type.STRING : TypeTable.Type.NUMBER;
      case "toUpperCase", "toLowerCase", "trim", "len", "length", "startsWith", "endsWith",
          "contains" -> TypeTable.Type.STRING;
      default -> isLanguageFunction(name) ? TypeTable.Type.NUMBER : null;
    };
  }

  // ----------------------------------------------------------------- views of the neutral tree

  /** Only a type table lets a default be omitted, and then {@link TypeTableApplier} has written it. */
  private static Default defaultOf(Match node) {
    return node.defaultCase().orElseThrow();
  }

  // An expression is one operand, or an Infix whose items are the operands, the operators between
  // them (strings) and .in(...) (Membership) in source order. A part of it is a non-empty sublist
  // that starts with an operand.

  private static List<Object> items(Object expression) {
    return expression instanceof Infix infix ? infix.items() : List.of(expression);
  }

  /** Items grouped by the operators of one precedence level: first (op rest)*. */
  private record Parts(List<Object> first, List<String> ops, List<List<Object>> rest) {
    static Parts of(List<Object> items, Set<String> operators) {
      if (items.size() == 1) {
        return new Parts(items, List.of(), List.of());
      }
      List<String> ops = new ArrayList<>();
      List<List<Object>> parts = new ArrayList<>();
      int start = 0;
      for (int i = 0; i < items.size(); i++) {
        if (items.get(i) instanceof String op && operators.contains(op)) {
          ops.add(op);
          parts.add(items.subList(start, i));
          start = i + 1;
        }
      }
      parts.add(items.subList(start, items.size()));
      return new Parts(parts.get(0), ops, parts.subList(1, parts.size()));
    }
  }

  // The precedence levels, weakest first. `.in(...)` stands between the comparisons and `+`.
  private static final Set<String> OR = Set.of("|");
  private static final Set<String> AND = Set.of("&");
  private static final Set<String> XOR = Set.of("^");
  private static final Set<String> COMPARE = Set.of("==", "!=", "<=", ">=", "<", ">");
  private static final Set<String> ADD = Set.of("+", "-");
  private static final Set<String> MULTIPLY = Set.of("*", "/");

  /** The comparison an expression consists of, when no |, &amp; or ^ joins it to another. */
  private static Parts loneComparison(Object expression) {
    List<Object> items = items(expression);
    for (Object item : items) {
      if (item instanceof String op && (op.equals("|") || op.equals("&") || op.equals("^"))) {
        return null;
      }
    }
    return Parts.of(items, COMPARE);
  }

  /** Where {@code .in(...)} stands in a side; -1 when there is none. */
  private static int membershipAt(List<Object> side) {
    for (int i = 0; i < side.size(); i++) {
      if (side.get(i) instanceof Membership) return i;
    }
    return -1;
  }

  /** The primary an expression consists of, when it has no operator and no suffix; else null. */
  private static Object bare(Object expression) {
    return expression instanceof Infix || expression instanceof Postfix
        || expression instanceof Ternary ? null : expression;
  }

  private Span at(List<Object> items) {
    return new Span(at((TinyExpressionNeutralAST) items.get(0)).start(),
        at((TinyExpressionNeutralAST) items.get(items.size() - 1)).end());
  }

  private static Type externalType(External node) {
    return node.type().map(Type::named).orElse(Type.NUMBER);
  }

  private static boolean isObjectExternal(Object base) {
    return base instanceof External node && externalType(node) == Type.OBJECT;
  }

  private static boolean isTruth(Name name) {
    return name.text().equals("true") || name.text().equals("false");
  }

  private static boolean isEquality(String op) {
    return op.equals("==") || op.equals("!=");
  }

  /** A token without the blanks after it, which belong to the node that holds it. */
  private Span wordSpan(TinyExpressionNeutralAST node, String word) {
    int start = at(node).start();
    return new Span(start, start + word.codePointCount(0, word.length()));
  }

  /** The typed tree does not count the blanks after {@code true} as part of it. */
  private Span primarySpan(Object base) {
    return base instanceof Name name
        ? wordSpan(name, name.text()) : at((TinyExpressionNeutralAST) base);
  }

  private Span operandSpan(Object operand) {
    return operand instanceof Postfix postfix ? at(postfix) : primarySpan(operand);
  }
}
