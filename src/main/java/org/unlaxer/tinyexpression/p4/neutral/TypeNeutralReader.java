package org.unlaxer.tinyexpression.p4.neutral;

import java.util.EnumSet;
import java.util.IdentityHashMap;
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

/**
 * The type-neutral reading (issue #289): the second way into the P4 language, selected with
 * {@code P4ParserEngine.TYPE_NEUTRAL}.
 *
 * <p>The default grammar decides a type while it parses: it tries the number rules, then the
 * boolean rules, then the string rules. This reader parses the shape once with
 * {@code tinyexpression-neutral.ubnf}, which knows no types, and decides the types afterwards on
 * the finished tree. It returns the tree the default engine's parser returns for the same formula,
 * so everything after the parser (candidate selection, root-hint projection, the six backends)
 * runs on it unchanged.
 *
 * <p>Two steps, neither of which backtracks:
 * <ol>
 *   <li>{@link #typesOf(Or)} and friends compute which of number / string / boolean an expression
 *       can be, from its literals, operators and functions;</li>
 *   <li>the builders pick one of them - the type the position asks for, else a named
 *       {@link HiddenRule} - and build the tree once.</li>
 * </ol>
 *
 * <p>The Rust twin is {@code rust/tinyexpression-rs/src/type_neutral.rs}; keep the two alike.
 */
public final class TypeNeutralReader {

  /** The typed tree and the code-point span of every node in it, as the default parser returns them. */
  public record Reading(TinyExpressionP4AST.FormulaExpr tree, Map<Object, Span> spans) {}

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

  private final Set<HiddenRule> rules;
  private final Map<Object, org.unlaxer.tinyexpression.p4.neutral.generated.api.Span> source;
  private final Map<Object, Span> spans = new IdentityHashMap<>();
  /** Types of the expressions inside parentheses and match cases, asked for at every level. */
  private final Map<Or, Set<Type>> seen = new IdentityHashMap<>();

  private TypeNeutralReader(Set<HiddenRule> rules,
      Map<Object, org.unlaxer.tinyexpression.p4.neutral.generated.api.Span> source) {
    this.rules = rules;
    this.source = source;
  }

  /**
   * Reads a whole formula once.
   *
   * @return empty when the text does not have the shape of a formula
   * @throws TypeDecisionException when it has, but an expression has the wrong type
   */
  public static Optional<Reading> read(String text) {
    return retype(recognize(text), EnumSet.allOf(HiddenRule.class));
  }

  /** Only the parser, for {@link #retype} and for its diagnostics. */
  static ParseResult<TinyExpressionNeutralAST> recognize(String text) {
    return TinyExpressionNeutralParser.parseEntry("TinyExpressionNeutral", null, text,
        new ParseOptions(true, false, false, true, Map.of()));
  }

  /** Leaving a rule out only measures which formulas need it; the backends expect all of them. */
  static Optional<Reading> retype(
      ParseResult<TinyExpressionNeutralAST> result, Set<HiddenRule> rules) {
    if (!result.ok() || result.ast().isEmpty()) {
      return Optional.empty();
    }
    TypeNeutralReader reader = new TypeNeutralReader(rules, result.nodeSpans());
    FormulaExpr formula = reader.formula((Formula) result.ast().get());
    return Optional.of(new Reading(formula, reader.spans));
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

  private Set<Type> typesOf(Or expression) {
    Set<Type> known = seen.get(expression);
    if (known == null) {
      Comparison comparison = loneComparison(expression);
      known = comparison != null && comparison.op().isEmpty()
          ? typesOf(comparison.left()) : BOOLEAN;
      seen.put(expression, known);
    }
    return known;
  }

  private Set<Type> typesOf(Membership membership) {
    return membership.candidates().isPresent() ? BOOLEAN : typesOf(membership.value());
  }

  private Set<Type> typesOf(Additive additive) {
    Set<Type> types = typesOf(additive.left());
    if (additive.op().isEmpty()) {
      return types;
    }
    boolean onlyPlus = additive.op().stream().allMatch("+"::equals);
    for (Multiplicative term : additive.right()) {
      types = both(types, typesOf(term));
    }
    return both(types, onlyPlus ? Set.of(Type.NUMBER, Type.STRING) : NUMBER);
  }

  private Set<Type> typesOf(Multiplicative term) {
    Set<Type> types = typesOf(term.left());
    if (term.op().isEmpty()) {
      return types;
    }
    for (Postfix factor : term.right()) {
      types = both(types, typesOf(factor));
    }
    return both(types, NUMBER);
  }

  private Set<Type> typesOf(Postfix postfix) {
    if (postfix.suffixes().isEmpty()) {
      return primaryTypes(postfix.base());
    }
    return postfix.suffixes().get(postfix.suffixes().size() - 1) instanceof MemberCall call
        ? only(memberType(memberName(call))) : STRING;
  }

  private Set<Type> primaryTypes(Object base) {
    if (base instanceof Numeral) return NUMBER;
    if (base instanceof Text || base instanceof Cast) return STRING;
    if (base instanceof Variable || base instanceof Call) return ANY;
    if (base instanceof If node) {
      return rules.contains(HiddenRule.IF_IS_ANY) ? ANY
          : both(typesOf(node.thenExpr()), typesOf(node.elseExpr()));
    }
    if (base instanceof Paren node) {
      if (node.thenExpr().isEmpty()) return typesOf(node.value());
      return rules.contains(HiddenRule.TERNARY_IS_NUMBER) ? NUMBER
          : both(typesOf(node.thenExpr().get()), typesOf(node.elseExpr().orElseThrow()));
    }
    if (base instanceof Match node) {
      Set<Type> types = typesOf(node.defaultCase().value().value());
      for (Case entry : node.cases()) {
        types = both(types, typesOf(entry.value().value()));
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

  // ---------------------------------------------------------- step 2: build the tree, once

  private Object typed(Or expression, Type wanted) {
    return switch (wanted) {
      case NUMBER -> number(expression);
      case STRING -> string(expression);
      case BOOLEAN -> bool(expression);
      case OBJECT -> object(expression);
    };
  }

  private BinaryExpr number(Or expression) {
    return number(value(expression, Type.NUMBER));
  }

  private StringConcatExpr string(Or expression) {
    return string(value(expression, Type.STRING));
  }

  /** The addition a number or string expression consists of. */
  private Additive value(Or expression, Type wanted) {
    Comparison comparison = loneComparison(expression);
    if (comparison == null || comparison.op().isPresent()) {
      throw mismatch(at(expression), wanted, "boolean");
    }
    return value(comparison.left(), wanted);
  }

  private Additive value(Membership membership, Type wanted) {
    if (membership.candidates().isPresent()) {
      throw mismatch(at(membership), wanted, "boolean");
    }
    return membership.value();
  }

  private BinaryExpr number(Additive additive) {
    return put(at(additive), new BinaryExpr(numberTerm(additive.left()), additive.op(),
        additive.right().stream().<TinyExpressionP4AST>map(this::numberTerm).toList()));
  }

  private BinaryExpr numberTerm(Multiplicative term) {
    return put(at(term), new BinaryExpr(numberFactor(term.left()), term.op(),
        term.right().stream().map(this::numberFactor).toList()));
  }

  private TinyExpressionP4AST numberFactor(Postfix postfix) {
    if (!postfix.suffixes().isEmpty()) {
      return member(postfix, Type.NUMBER);
    }
    // The parser wraps the text of a number the same way.
    return postfix.base() instanceof Numeral numeral
        ? put(wordSpan(numeral, numeral.text()),
            new BinaryExpr(null, List.of(numeral.text()), List.of()))
        : (TinyExpressionP4AST) primary(postfix.base(), Type.NUMBER);
  }

  private StringConcatExpr string(Additive additive) {
    for (String op : additive.op()) {
      if (!op.equals("+")) throw wrong(at(additive), op + " needs number operands");
    }
    return put(at(additive), new StringConcatExpr(stringTerm(additive.left()), additive.op(),
        additive.right().stream().map(this::stringTerm).toList()));
  }

  private Object stringTerm(Multiplicative term) {
    if (!term.op().isEmpty()) {
      throw wrong(at(term), term.op().get(0) + " needs number operands");
    }
    Postfix postfix = term.left();
    if (!postfix.suffixes().isEmpty()) {
      return slices(postfix);
    }
    if (postfix.base() instanceof Text text) {
      return text.text();
    }
    if (postfix.base() instanceof Cast cast) {
      return put(at(cast), new StringCastVariableRefExpr(cast.name()));
    }
    if (postfix.base() instanceof Variable variable && variable.type().isPresent()
        && variable.type().get().explicit().isPresent()
        && Type.named(variable.type().get().name()) == Type.STRING) {
      return put(at(variable), new StringTypedVariableRefExpr(variable.name()));
    }
    return primary(postfix.base(), Type.STRING);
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

  private BooleanOrExpr bool(Or or) {
    return put(at(or), new BooleanOrExpr(booleanAnd(or.left()), or.op(),
        or.right().stream().map(this::booleanAnd).toList()));
  }

  private BooleanAndExpr booleanAnd(And and) {
    return put(at(and), new BooleanAndExpr(booleanXor(and.left()), and.op(),
        and.right().stream().map(this::booleanXor).toList()));
  }

  private BooleanXorExpr booleanXor(Xor xor) {
    return put(at(xor), new BooleanXorExpr(booleanFactor(xor.left()), xor.op(),
        xor.right().stream().map(this::booleanFactor).toList()));
  }

  private BooleanFactorExpr booleanFactor(Comparison comparison) {
    if (comparison.op().isPresent()) {
      List<Type> order = rules.contains(HiddenRule.CONDITION_EQUALITY_IS_BOOLEAN)
          ? List.of(Type.BOOLEAN, Type.NUMBER, Type.STRING) : VALUE_ORDER;
      return put(at(comparison), new BooleanFactorExpr(compare(comparison, order)));
    }
    Membership membership = comparison.left();
    Postfix postfix = membership.candidates().isPresent() ? null : lonePostfix(membership.value());
    return put(postfix == null ? at(membership) : postfixSpan(postfix),
        new BooleanFactorExpr(booleanAtom(membership)));
  }

  /** The type both sides of a comparison are compared as; null when there is none. */
  private Type comparedAs(Comparison comparison, List<Type> order) {
    boolean equality = isEquality(comparison.op().orElseThrow());
    Set<Type> both = both(typesOf(comparison.left()), typesOf(comparison.right().orElseThrow()));
    for (Type type : order) {
      if (both.contains(type) && (equality || type == Type.NUMBER)) return type;
    }
    return null;
  }

  private TinyExpressionP4AST compare(Comparison comparison, List<Type> order) {
    String op = comparison.op().orElseThrow();
    Membership left = comparison.left();
    Membership right = comparison.right().orElseThrow();
    Type type = comparedAs(comparison, order);
    if (type == null) {
      Set<Type> l = typesOf(left);
      Set<Type> r = typesOf(right);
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
    return put(at(comparison), switch (type) {
      case BOOLEAN -> new BooleanEqualityExpr(booleanAtom(left), op, booleanAtom(right));
      case STRING -> new StringComparisonExpr(
          string(value(left, type)), op, string(value(right, type)));
      default -> new ComparisonExpr(number(value(left, type)), op, number(value(right, type)));
    });
  }

  /** Fails with the reason an operand that has no possible type is wrong. */
  private void explain(Membership membership) {
    Additive additive = membership.value();
    if (additive.op().stream().allMatch("+"::equals) && typesOf(additive.left()).equals(STRING)) {
      string(additive);
    } else {
      number(additive);
    }
  }

  private Object booleanAtom(Membership membership) {
    Additive additive = membership.value();
    if (membership.candidates().isPresent()) {
      return put(at(membership), new InExpr(string(additive),
          membership.candidates().get().values().stream().map(this::plainString).toList()));
    }
    Postfix postfix = lonePostfix(additive);
    if (postfix == null) {
      if (typesOf(additive).isEmpty()) {
        explain(membership);
      }
      throw mismatch(at(additive), Type.BOOLEAN, describe(typesOf(additive)));
    }
    if (!postfix.suffixes().isEmpty()) {
      return member(postfix, Type.BOOLEAN);
    }
    return postfix.base() instanceof Name name && isTruth(name)
        ? name.text() : primary(postfix.base(), Type.BOOLEAN);
  }

  private ObjectExpr object(Or expression) {
    Type type = first(VALUE_ORDER, typesOf(expression));
    Object value;
    if (type != null) {
      value = typed(expression, type);
    } else if (isObjectExternal(bare(expression))) {
      value = primary(bare(expression), Type.OBJECT);
    } else {
      throw noType(expression);
    }
    return put(at(expression), new ObjectExpr(value));
  }

  /** The error for an expression that can be no type at all, at the part that is wrong. */
  private TypeDecisionException noType(Or expression) {
    Comparison comparison = loneComparison(expression);
    if (comparison != null) {
      try {
        explain(comparison.left());
      } catch (TypeDecisionException reason) {
        return reason;
      }
    }
    return wrong(at(expression), "this expression has no type");
  }

  // ------------------------------ primaries: most have one shape whatever type is wanted

  private Object primary(Object base, Type wanted) {
    if (base instanceof Variable variable) {
      return variable(variable);
    }
    if (base instanceof Call call) {
      return put(at(call), new MethodInvocationExpr(call.name(), call.args().map(this::arguments)));
    }
    if (base instanceof If node && primaryTypes(node).contains(wanted)) {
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
      throw wrong(primarySpan(name), "unknown name " + name.text());
    }
    throw mismatch(primarySpan(base), wanted,
        isObjectExternal(base) ? Type.OBJECT.word() : describe(primaryTypes(base)));
  }

  private VariableRefExpr variable(Variable variable) {
    return put(at(variable),
        new VariableRefExpr(variable.name(), variable.type().map(TypeRef::name)));
  }

  private TernaryExpr ternary(Or condition, Or thenExpr, Or elseExpr) {
    return new TernaryExpr(bool(condition), branch(thenExpr), branch(elseExpr));
  }

  private TinyExpressionP4AST external(External node, Type type) {
    Optional<QualifiedNameExpr> className = node.className().map(this::qualified);
    Optional<ArgumentsExpr> args = node.args().map(this::arguments);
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
    Default last = node.defaultCase();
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

  private NumberCaseValueExpr numberValue(CaseValue node) {
    return put(at(node), new NumberCaseValueExpr(number(node.value())));
  }

  private StringCaseValueExpr stringValue(CaseValue node) {
    return put(at(node), new StringCaseValueExpr(string(node.value())));
  }

  private BooleanCaseValueExpr booleanValue(CaseValue node) {
    return put(at(node), new BooleanCaseValueExpr(bool(node.value())));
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
    List<Argument> args = argumentsOf(node.args());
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
          throw wrong(at(args.get(0)), "isPresent takes a variable");
        }
        yield new IsPresentExpr(variable(variable));
      }
      case "inTimeRange" -> new InTimeRangeExpr(plainNumber(args.get(0)), plainNumber(args.get(1)));
      case "inDayTimeRange" -> new InDayTimeRangeExpr(day(args.get(0)), plainNumber(args.get(1)),
          day(args.get(2)), plainNumber(args.get(3)));
      default -> new NotExpr(bool(plain(args.get(0), Type.BOOLEAN)));
    });
  }

  private static java.util.stream.Stream<Argument> rest(List<Argument> args) {
    return args.stream().skip(1);
  }

  private String day(Argument argument) {
    if (bare(argument) instanceof Name name && DAYS.contains(name.text())) {
      return name.text();
    }
    throw wrong(at(argument), "expected a day of the week (MONDAY to SUNDAY)");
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
      throw mismatch(postfixSpan(postfix), wanted, "string");
    }
    if (suffixes.size() != 1) {
      throw wrong(postfixSpan(postfix), "a method call can only follow a variable");
    }
    return memberOf(postfix.base(), (MemberCall) suffixes.get(0), at(postfix).start(), wanted);
  }

  private TinyExpressionP4AST memberOf(Object base, MemberCall call, int start, Type wanted) {
    Span span = new Span(start, at(call).end());
    String name = memberName(call);
    Type type = memberType(name);
    List<Argument> args = argumentsOf(call.args());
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
  private Type open(Or expression) {
    Type type = first(rules.contains(HiddenRule.NUMBER_FIRST)
        ? List.of(Type.NUMBER, Type.BOOLEAN, Type.STRING)
        : List.of(Type.STRING, Type.BOOLEAN, Type.NUMBER), typesOf(expression));
    return type == null && isObjectExternal(bare(expression)) ? Type.OBJECT : type;
  }

  private static Type first(List<Type> order, Set<Type> types) {
    for (Type type : order) {
      if (types.contains(type)) return type;
    }
    return null;
  }

  private TinyExpressionP4AST bareComparison(Or expression, List<Type> order) {
    Comparison comparison = loneComparison(expression);
    return comparison != null && comparison.op().isPresent()
        && rules.contains(HiddenRule.BARE_COMPARISON) && comparedAs(comparison, order) != null
        ? compare(comparison, order) : null;
  }

  private ArgumentsExpr arguments(Arguments args) {
    return put(at(args), new ArgumentsExpr(args.values().stream().map(this::argument).toList()));
  }

  private static List<Argument> argumentsOf(Optional<Arguments> args) {
    return args.map(Arguments::values).orElse(List.of());
  }

  private ArgumentExpressionExpr argument(Argument argument) {
    Object value;
    if (argument.thenExpr().isPresent()) {
      value = put(at(argument), ternary(
          argument.value(), argument.thenExpr().get(), argument.elseExpr().orElseThrow()));
    } else {
      value = bareComparison(argument.value(), List.of(Type.NUMBER, Type.STRING));
      if (value == null) value = expression(argument.value());
    }
    return put(at(argument), new ArgumentExpressionExpr(value));
  }

  /** An argument whose position asks for a type; a ternary cannot stand there. */
  private Or plain(Argument argument, Type wanted) {
    if (argument.thenExpr().isPresent()) {
      throw mismatch(at(argument), wanted, "a ternary");
    }
    return argument.value();
  }

  private StringConcatExpr plainString(Argument argument) {
    return string(plain(argument, Type.STRING));
  }

  private BinaryExpr plainNumber(Argument argument) {
    return number(plain(argument, Type.NUMBER));
  }

  private BranchExpressionExpr branch(Or expression) {
    Object value = bareComparison(expression, VALUE_ORDER);
    if (value == null) {
      Type type = open(expression);
      if (type == null) throw noType(expression);
      value = typed(expression, type);
    }
    return put(at(expression), new BranchExpressionExpr(value));
  }

  private ExpressionExpr expression(Or expression) {
    Type type = open(expression);
    Object value;
    if (type != null) {
      value = typed(expression, type);
    } else if (bare(expression) instanceof Paren paren && paren.thenExpr().isEmpty()) {
      value = expression(paren.value());
    } else {
      throw noType(expression);
    }
    return put(at(expression), new ExpressionExpr(value));
  }

  // --------------------------------------------- declarations, methods, the whole formula

  private TinyExpressionP4AST declaration(VariableDeclaration node) {
    Type type;
    if (node.type().isPresent()) {
      type = Type.named(node.type().get().name());
    } else if (node.value().isEmpty()) {
      type = Type.NUMBER;
    } else {
      type = first(VALUE_ORDER, typesOf(node.value().get()));
      if (type == null) type = Type.OBJECT;
    }
    Optional<OnlyIfAbsentExpr> absent = node.onlyIfAbsent()
        .map(only -> put(at(only), new OnlyIfAbsentExpr()));
    return put(at(node), switch (type) {
      case NUMBER -> new NumberVariableDeclarationExpr(
          node.name(), absent, node.value().map(this::number), node.description());
      case STRING -> new StringVariableDeclarationExpr(
          node.name(), absent, node.value().map(this::string), node.description());
      case BOOLEAN -> new BooleanVariableDeclarationExpr(
          node.name(), absent, node.value().map(this::bool), node.description());
      case OBJECT -> new ObjectVariableDeclarationExpr(
          node.name(), absent, node.value().map(this::object), node.description());
    });
  }

  private TinyExpressionP4AST method(MethodDeclaration node) {
    Optional<MethodParametersExpr> parameters = node.parameters().map(all -> put(at(all),
        new MethodParametersExpr(all.values().stream().map(one -> put(at(one),
            new MethodParameterExpr(one.name(), one.type()))).toList())));
    Or body = node.expression();
    return put(at(node), switch (Type.named(node.type())) {
      case NUMBER -> new NumberMethodDeclarationExpr(node.name(), parameters, number(body));
      case STRING -> new StringMethodDeclarationExpr(node.name(), parameters, string(body));
      case BOOLEAN -> new BooleanMethodDeclarationExpr(node.name(), parameters, bool(body));
      case OBJECT -> new ObjectMethodDeclarationExpr(node.name(), parameters, object(body));
    });
  }

  private FormulaExpr formula(Formula node) {
    List<Object> declarations = node.declarations().stream().<Object>map(this::declaration).toList();
    // Annotations leave nothing in the typed tree, but their values must be expressions.
    for (Annotation annotation : node.annotations()) {
      annotation.parameters().forEach(parameter -> expression(parameter.value()));
    }
    return put(at(node), new FormulaExpr(
        node.imports().stream().map(one -> put(at(one), new ImportDeclarationExpr(
            qualified(one.className()), one.method(), one.alias()))).toList(),
        declarations,
        expression(node.expression()),
        node.methods().stream().<Object>map(this::method).toList(),
        node.codeBlocks().stream().map(one -> put(at(one), new CodeBlockExpr(one.source()))).toList()));
  }

  private QualifiedNameExpr qualified(QualifiedName name) {
    return put(at(name), new QualifiedNameExpr(name.head(), name.tail()));
  }

  // ----------------------------------------------------------------- views of the neutral tree

  /** The comparison an expression consists of, when no |, &amp; or ^ joins it to another. */
  private static Comparison loneComparison(Or or) {
    And and = or.left();
    Xor xor = and.left();
    return or.op().isEmpty() && and.op().isEmpty() && xor.op().isEmpty() ? xor.left() : null;
  }

  /** The operand an addition consists of, when it has no operator. */
  private static Postfix lonePostfix(Additive additive) {
    return additive.op().isEmpty() && additive.left().op().isEmpty() ? additive.left().left() : null;
  }

  /** The primary an expression consists of, when it has no operator and no suffix; else null. */
  private static Object bare(Or expression) {
    Comparison comparison = loneComparison(expression);
    if (comparison == null || comparison.op().isPresent()
        || comparison.left().candidates().isPresent()) {
      return null;
    }
    Postfix postfix = lonePostfix(comparison.left().value());
    return postfix == null || !postfix.suffixes().isEmpty() ? null : postfix.base();
  }

  private static Object bare(Argument argument) {
    return argument.thenExpr().isPresent() ? null : bare(argument.value());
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

  private Span postfixSpan(Postfix postfix) {
    List<Object> suffixes = postfix.suffixes();
    return suffixes.isEmpty() ? primarySpan(postfix.base())
        : new Span(at(postfix).start(),
            at((TinyExpressionNeutralAST) suffixes.get(suffixes.size() - 1)).end());
  }
}
