package org.unlaxer.tinyexpression.evaluator.javacode;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.unlaxer.tinyexpression.generated.p4.TinyExpressionP4AST;
import org.unlaxer.tinyexpression.generated.p4.TinyExpressionP4AST.*;
import org.unlaxer.tinyexpression.generated.p4.TinyExpressionP4Evaluator;
import org.unlaxer.tinyexpression.p4.P4EqualityOperands;
import org.unlaxer.tinyexpression.p4.P4SourceText;
import org.unlaxer.tinyexpression.parser.ExpressionType;
import org.unlaxer.tinyexpression.parser.ExpressionTypes;
import org.unlaxer.tinyexpression.types.NoMatchingCase;

/**
 * GGP concrete implementation: Java code generation from P4 AST.
 * <p>
 * Extends the generated {@link TinyExpressionP4Evaluator}{@code <String>} base class
 * and implements each {@code evalXxx()} method to emit Java source code strings
 * that can be compiled and executed via javac.
 */
public class P4TypedJavaCodeEmitter extends TinyExpressionP4Evaluator<String> {

  private final ExpressionType resultType;
  private final ExpressionType numberType;
  /**
   * What a variable without a type of its own is read as: the result type of the formula, or the
   * number type inside the operands of a number comparison (#300).
   */
  private ExpressionType valueType;
  /** Whether a boolean is only tested here, so that any other value is false (#305). */
  private boolean testing;
  /** Whether a variable without a type of its own is a number here, whatever {@link #valueType} is (#305). */
  private boolean numbers;
  /** The variable that is the whole formula, null when the formula is anything else (#305). */
  private VariableRefExpr answerVariable;
  private final P4SourceText sourceText;
  private final java.util.Map<String, TinyExpressionP4AST> methods = new java.util.LinkedHashMap<>();
  private final java.util.Map<String, TinyExpressionP4AST> declarations = new java.util.LinkedHashMap<>();
  private final java.util.Map<String, ExpressionType> declaredVariableTypes = new java.util.LinkedHashMap<>();
  private final java.util.Map<String, String> localBindings = new java.util.LinkedHashMap<>();
  /** The arguments in {@link #localBindings} as an {@code Object} of the kind they were passed as (#282). */
  private final java.util.Map<String, String> localBindingValues = new java.util.LinkedHashMap<>();
  /** Written types of the method parameters in {@link #localBindings} (#282). */
  private final java.util.Map<String, ExpressionType> localBindingTypes = new java.util.LinkedHashMap<>();
  private final java.util.Map<String, ImportTarget> imports = new java.util.LinkedHashMap<>();
  private record ImportTarget(String className, String methodName) {}
  @Override protected String evalQualifiedNameExpr(QualifiedNameExpr node) { return qualifiedName(node); }

  private static String qualifiedName(QualifiedNameExpr node) {
    if (node == null) return "";
    return node.tail().isEmpty() ? node.head() : node.head() + "." + String.join(".", node.tail());
  }

  public P4TypedJavaCodeEmitter(SpecifiedExpressionTypes types) {
    this(types, null);
  }

  public P4TypedJavaCodeEmitter(SpecifiedExpressionTypes types, String sourceFormula) {
    this(types, sourceFormula, P4SourceText.lexicalOnly());
  }

  /** The resolver must belong to the AST being emitted; slice indices retain their lexical meaning. */
  public P4TypedJavaCodeEmitter(SpecifiedExpressionTypes types, String sourceFormula,
      P4SourceText sourceText) {
    ExpressionType written = types.resultType() != null ? types.resultType() : ExpressionTypes.object;
    // `_string` is the same type under another name, but its isString() is false (#300).
    this.resultType = written.javaType() == String.class ? ExpressionTypes.string : written;
    this.numberType = resolveNumberType(types);
    this.valueType = this.resultType;
    this.sourceText = java.util.Objects.requireNonNull(sourceText, "sourceText");
  }

  private static ExpressionType resolveNumberType(SpecifiedExpressionTypes types) {
    if (types.numberType() != null) {
      return types.numberType();
    }
    if (types.resultType() != null && types.resultType().isNumber()) {
      return types.resultType();
    }
    return ExpressionTypes._float;
  }

  /** Emits the expression of a whole formula. */
  String emitFormula(TinyExpressionP4AST formula) {
    Object expression = unwrapped(formula instanceof FormulaExpr node ? node.expression() : formula);
    answerVariable = singleVariableRef(expression);
    return eval(formula);
  }

  @Override
  protected String evalFormulaExpr(FormulaExpr node) {
    org.unlaxer.tinyexpression.codeblock.CodeBlockSource.rejectUncompiledRust(node);
    for (ImportDeclarationExpr declaration : node.imports()) {
      eval(declaration);
    }
    for (Object method : node.methods()) {
      if (method instanceof TinyExpressionP4AST ast) {
        eval(ast);
      }
    }
    for (Object declaration : node.declarations()) {
      if (declaration instanceof TinyExpressionP4AST ast) {
        eval(ast);
      }
    }
    return eval(node.expression());
  }

  /**
   * A name declared twice is rejected: the emitter keeps one declaration per name, so it cannot give
   * the first one its effect. The {@code JAVA_CODE} grammar used to reject these for us (#300).
   */
  private static <T> void declareOnce(java.util.Map<String, T> declared, String kind, String name, T node) {
    if (declared.putIfAbsent(name, node) != null) {
      throw new UnsupportedOperationException("Duplicate " + kind + " declaration: " + name);
    }
  }

  @Override
  protected String evalNumberVariableDeclarationExpr(NumberVariableDeclarationExpr node) {
    declareOnce(declarations, "variable", node.varName(), node);
    declaredVariableTypes.put(node.varName(), numberType);
    return "";
  }

  @Override
  protected String evalStringVariableDeclarationExpr(StringVariableDeclarationExpr node) {
    declareOnce(declarations, "variable", node.varName(), node);
    declaredVariableTypes.put(node.varName(), ExpressionTypes.string);
    return "";
  }

  @Override
  protected String evalBooleanVariableDeclarationExpr(BooleanVariableDeclarationExpr node) {
    declareOnce(declarations, "variable", node.varName(), node);
    declaredVariableTypes.put(node.varName(), ExpressionTypes._boolean);
    return "";
  }

  @Override
  protected String evalObjectVariableDeclarationExpr(ObjectVariableDeclarationExpr node) {
    declareOnce(declarations, "variable", node.varName(), node);
    declaredVariableTypes.put(node.varName(), ExpressionTypes.object);
    return "";
  }
  @Override protected String evalArgumentsExpr(ArgumentsExpr n) { return n.values().stream().map(this::eval).collect(java.util.stream.Collectors.joining(", ")); }
  @Override protected String evalNumberMethodDeclarationExpr(NumberMethodDeclarationExpr n) { declareOnce(methods, "method", n.methodName(), n); return ""; }
  @Override protected String evalStringMethodDeclarationExpr(StringMethodDeclarationExpr n) { declareOnce(methods, "method", n.methodName(), n); return ""; }
  @Override protected String evalBooleanMethodDeclarationExpr(BooleanMethodDeclarationExpr n) { declareOnce(methods, "method", n.methodName(), n); return ""; }
  @Override protected String evalObjectMethodDeclarationExpr(ObjectMethodDeclarationExpr n) { declareOnce(methods, "method", n.methodName(), n); return ""; }
  @Override protected String evalMethodParametersExpr(MethodParametersExpr n) { return ""; }
  @Override protected String evalMethodParameterExpr(MethodParameterExpr n) { return n.paramName(); }
  @Override protected String evalOnlyIfAbsentExpr(OnlyIfAbsentExpr n) { return "true"; }
  @Override protected String evalStringCastVariableRefExpr(StringCastVariableRefExpr n) { return contextOf(n.name()) + ".getString(\"" + escapeJava(n.name()) + "\").orElse(\"\")"; }
  @Override protected String evalStringTypedVariableRefExpr(StringTypedVariableRefExpr n) { return contextOf(n.name()) + ".getString(\"" + escapeJava(n.name()) + "\").orElse(\"\")"; }
  @Override
  protected String evalBranchExpressionExpr(BranchExpressionExpr node) {
    if (unwrapped(node) instanceof VariableRefExpr variable) {
      String name = resolveVariableRefName(variable);
      if (!hasOwnValue(name) && variable.type().map(this::parseType).filter(ExpressionType::isNumber).isPresent()) {
        return renderRawVariableAccess(name, numberType);
      }
    }
    VariableRefExpr bareVariable = singleVariableRef(node.value());
    if (bareVariable != null) {
      String name = resolveVariableRefName(bareVariable);
      ExpressionType explicit = bareVariable.type().map(this::parseType).orElse(null);
      if (explicit != null) {
        return renderVariableAccess(name, explicit.isNumber() ? numberType : explicit);
      }
      ExpressionType declared = declaredVariableTypes.get(name);
      return renderVariableAccess(name, declared != null ? declared : variableType());
    }
    return node.value() instanceof TinyExpressionP4AST ast ? eval(ast) : String.valueOf(node.value());
  }

  private static VariableRefExpr singleVariableRef(Object value) {
    Object current = value;
    if (current instanceof BooleanOrExpr n && n.op().isEmpty() && n.right().isEmpty()) current = n.left();
    if (current instanceof BooleanAndExpr n && n.op().isEmpty() && n.right().isEmpty()) current = n.left();
    if (current instanceof BooleanXorExpr n && n.op().isEmpty() && n.right().isEmpty()) current = n.left();
    if (current instanceof BooleanFactorExpr n) current = n.value();
    return current instanceof VariableRefExpr variable ? variable : null;
  }
  @Override protected String evalTernaryExpr(TernaryExpr n) { return "(" + test(n.condition()) + " ? " + eval(n.thenExpr()) + " : " + eval(n.elseExpr()) + ")"; }

  public String buildJavaClass(String className, String expression) {
    String calculationContextName = "org.unlaxer.tinyexpression.CalculationContext";
    String returnType = resultType.javaTypeAsString();
    return ""
        + "import " + calculationContextName + ";\n"
        + "import org.unlaxer.Token;\n"
        + "\n"
        + "public class " + className + " implements org.unlaxer.tinyexpression.TokenBaseCalculator{\n"
        + "\n"
        + "  @Override\n"
        + "  public " + returnType + " evaluate(" + calculationContextName + " calculateContext , Token token) {\n"
        + "    " + returnType + " answer = (" + returnType + ") \n"
        + "    " + answer(expression) + "\n"
        + "    ;\n"
        + "    return answer;\n"
        + "  }\n"
        + "}\n";
  }

  /** A string formula answers the text of whatever it calculates, as the other backends show it (#305). */
  private String answer(String expression) {
    return resultType.isString() ? "java.util.Objects.toString(" + expression + ",null)" : expression;
  }

  // =========================================================================
  // BinaryExpr — numeric code generation
  // =========================================================================

  @Override
  protected String evalBinaryExpr(BinaryExpr node) {
    // #35: arithmetic is emitted from the AST walk alone (post-#44 mapper maps every
    // operand to a real node). Source-snippet shadow (renderStructuredBinaryNode) removed.
    TinyExpressionP4AST left = node.left();
    List<String> op = node.op();
    List<TinyExpressionP4AST> right = node.right();

    // Leaf: left==null, op=[literal], right=[]
    if (left == null && right.isEmpty() && op.size() == 1) {
      return renderLeafLiteral(op.get(0));
    }
    // Wrap: left!=null, op=[], right=[] — unwrap
    if (left != null && op.isEmpty() && right.isEmpty()) {
      return renderOperand(left);
    }
    if (left == null) {
      if (op.size() == 1) {
        return renderLeafLiteral(op.get(0));
      }
      return "/* unsupported BinaryExpr */0";
    }

    // Whatever the formula returns, arithmetic is on numbers (#305).
    String expr = renderNumberOperand(left);
    int count = Math.min(op.size(), right.size());
    for (int i = 0; i < count; i++) {
      String operator = op.get(i).strip();
      String rightExpr = renderNumberOperand(right.get(i));
      expr = "(" + expr + operator + rightExpr + ")";
    }
    return expr;
  }

  /** Render one arithmetic operand: stay on the BinaryExpr spine, else dispatch the
   *  factor node (AbsExpr, PowExpr, …) so function factors are not dropped. (#43) */
  private String renderOperand(TinyExpressionP4AST operand) {
    return operand instanceof BinaryExpr binary ? evalBinaryExpr(binary) : eval(operand);
  }

  private String renderNumberOperand(TinyExpressionP4AST node) {
    return readingNumbers(() -> renderOperand(node));
  }

  /**
   * An argument of a numeric function, or the value of a number declaration. A bare variable has to
   * hold a number there: the AST backends do not turn a string into one (#305).
   */
  private String renderNumberArgument(TinyExpressionP4AST node) {
    return readingNumbers(() -> {
      if (unwrapped(node) instanceof VariableRefExpr variable) {
        String name = resolveVariableRefName(variable);
        if (!hasOwnValue(name) || !localBindings.containsKey(name) && !setsAlways(declarations.get(name))
            && declarations.get(name) instanceof NumberVariableDeclarationExpr) {
          return asNumberType(
              VariableValueCode.numberOnly(contextOf(name), quoted(name), absentNumber(name)), numberType);
        }
      }
      return eval(node);
    });
  }

  private String readingNumbers(Supplier<String> render) {
    boolean previous = numbers;
    numbers = true;
    try {
      return render.get();
    } finally {
      numbers = previous;
    }
  }

  /** What a variable without a type of its own is read as here. */
  private ExpressionType variableType() {
    return numbers ? numberType : valueType;
  }

  /** Renders a boolean that is only tested: a value of another kind is false, as in the AST backends. */
  private String test(TinyExpressionP4AST node) {
    boolean previous = testing;
    testing = true;
    try {
      return eval(node);
    } finally {
      testing = previous;
    }
  }

  private static String quoted(String name) {
    return "\"" + escapeJava(name) + "\"";
  }

  /** What a number variable is when nothing was passed: the value of its declaration, or 0. */
  private String absentNumber(String name) {
    return declarations.get(name) instanceof NumberVariableDeclarationExpr declared
        && declared.value().isPresent()
            ? renderNumberArgument(declared.value().get()) : zero(numberType);
  }

  private static String zero(ExpressionType type) {
    return type.isBigDecimal() || type.isBigInteger()
        ? type.zeroNumber() : "(" + type.javaTypeAsString() + ")" + type.zeroNumber();
  }

  /** {@code number}, a {@code Number} expression, as the Java type of {@code type}. */
  private static String asNumberType(String number, ExpressionType type) {
    return type.isBigDecimal() || type.isBigInteger()
        ? "((" + type.javaTypeAsString() + ")" + number + ")" : number + "." + primitiveAccessor(type) + "()";
  }

  /** Whether the declaration gives the variable its value whatever was passed. */
  private static boolean setsAlways(TinyExpressionP4AST declaration) {
    if (declaration instanceof NumberVariableDeclarationExpr n) return n.value().isPresent() && n.onlyIfAbsent().isEmpty();
    if (declaration instanceof StringVariableDeclarationExpr n) return n.value().isPresent() && n.onlyIfAbsent().isEmpty();
    if (declaration instanceof BooleanVariableDeclarationExpr n) return n.value().isPresent() && n.onlyIfAbsent().isEmpty();
    if (declaration instanceof ObjectVariableDeclarationExpr n) return n.value().isPresent() && n.onlyIfAbsent().isEmpty();
    return false;
  }

  private String renderLeafLiteral(String rawLiteral) {
    String literal = rawLiteral == null ? "" : rawLiteral.strip();
    if (literal.startsWith("$")) {
      String varName = extractVariableName(literal);
      return renderVariableAccess(varName, numberType);
    }
    return numberType.numberWithSuffix(literal);
  }

  // =========================================================================
  // VariableRefExpr
  // =========================================================================

  @Override
  protected String evalVariableRefExpr(VariableRefExpr node) {
    String varName = resolveVariableRefName(node);
    String local = localBindings.get(varName);
    if (local != null) {
      return local;
    }
    ExpressionType explicitType = node.type().map(this::parseType).orElse(null);
    if (explicitType != null && explicitType.isObject()) {
      // `as object` holds whatever kind was passed (#300).
      return "((Object)" + renderUntypedVariableValue(varName) + ")";
    }
    if (explicitType != null) {
      ExpressionType resolvedExplicitType = explicitType == ExpressionTypes.number ? numberType : explicitType;
      ExpressionType declaredType = declaredVariableTypes.get(varName);
      return declaredType != null && sameTypeFamily(declaredType, resolvedExplicitType) && hasOwnValue(varName)
          ? renderVariableAccess(varName, declaredType)
          : renderWrittenVariableAccess(node, varName, resolvedExplicitType);
    }
    ExpressionType declaredType = declaredVariableTypes.get(varName);
    if (declaredType != null) {
      if (node == answerVariable && resultType.isString()) {
        return renderVariableText(varName);
      }
      if (node == answerVariable && resultType.isObject() && hasOwnValue(varName)) {
        return renderUntypedVariableValue(varName);
      }
      return numbers && !declaredType.isNumber()
          ? renderNumberOfAnotherKind(varName) : renderVariableAccess(varName, declaredType);
    }
    ExpressionType type = variableType();
    return renderRawVariableAccess(varName, type.isNumber() ? numberType : type);
  }

  private ExpressionType parseType(String text) {
    String normalized = text == null ? "" : text.strip().toLowerCase(java.util.Locale.ROOT);
    return switch (normalized) {
      case "number", "float" -> numberType;
      case "string" -> ExpressionTypes.string;
      case "boolean" -> ExpressionTypes._boolean;
      case "object" -> ExpressionTypes.object;
      default -> null;
    };
  }

  private static boolean sameTypeFamily(ExpressionType left, ExpressionType right) {
    return left.isNumber() && right.isNumber()
        || left.isString() && right.isString()
        || left.isBoolean() && right.isBoolean()
        || left.isObject() && right.isObject();
  }

  private String renderVariableAccess(String varName, ExpressionType type) {
    String local = localBindings.get(varName);
    if (local != null) {
      return local;
    }
    TinyExpressionP4AST declaration = declarations.get(varName);
    if (declaration != null) {
      if (testing && type.isBoolean() && !declaredVariableTypes.get(varName).isBoolean() && hasOwnValue(varName)) {
        // A condition on a variable declared as another kind: only the text `true` is true (#305).
        return VariableValueCode.conditionOf("(Object)(" + renderUntypedVariableValue(varName) + ")");
      }
      String declaredAccess = renderDeclaredVariableAccess(varName, declaration);
      if (declaredAccess != null) {
        return declaredAccess;
      }
    }
    return renderRawVariableAccess(varName, type);
  }

  /** The value of a variable without a value of its own, read as {@code type} whatever was passed (#305). */
  private String renderRawVariableAccess(String varName, ExpressionType type) {
    if (type.isNumber()) {
      return asNumberType(VariableValueCode.number(contextOf(varName), quoted(varName), type, zero(type)), type);
    }
    if (type.isBoolean()) {
      return renderBooleanAccess(varName, "false");
    }
    if (type.isString()) {
      return VariableValueCode.string(contextOf(varName), quoted(varName), "\"\"");
    }
    return VariableValueCode.object(contextOf(varName), quoted(varName), "null");
  }

  /** The number a variable declared as another kind holds: {@code var $a as string set '5'; $a + 1} (#305). */
  private String renderNumberOfAnotherKind(String varName) {
    if (!hasOwnValue(varName)) {
      return renderRawVariableAccess(varName, numberType);
    }
    String value = "(Object)(" + renderUntypedVariableValue(varName) + ")";
    if (!setsAlways(declarations.get(varName))) {
      value = VariableValueCode.storedOr("getNumber", quoted(varName), value);
    }
    return asNumberType(VariableValueCode.numberOf(value, quoted(varName), numberType), numberType);
  }

  private String renderBooleanAccess(String varName, String absent) {
    return testing ? VariableValueCode.condition(contextOf(varName), quoted(varName), absent)
        : VariableValueCode.bool(contextOf(varName), quoted(varName), absent);
  }

  /**
   * A variable with {@code as}. Inside an expression it is the value of that type, or an empty one, as
   * in the AST backends; as the whole formula, or a branch, it is read like any other variable.
   */
  private String renderWrittenVariableAccess(VariableRefExpr variable, String varName, ExpressionType type) {
    if (variable == answerVariable && !type.isString()) {
      return renderRawVariableAccess(varName, type);
    }
    if (type.isNumber()) {
      return asNumberType(contextOf(varName) + ".getNumber(" + quoted(varName) + ").map(v -> (Number)v).orElse("
          + zero(type) + ")", type);
    }
    if (type.isBoolean()) {
      return contextOf(varName) + ".getBoolean(" + quoted(varName) + ").orElse(false)";
    }
    if (type.isString()) {
      return contextOf(varName) + ".getString(" + quoted(varName) + ").orElse(\"\")";
    }
    return renderRawVariableAccess(varName, type);
  }

  /**
   * The context to look a variable up in. A field of a parameter or of a declared variable
   * ({@code $o.total}, #292) is read from the value of that variable.
   */
  private String contextOf(String varName) {
    String base = org.unlaxer.tinyexpression.types.RecordFields.base(varName);
    if (base == null || !localBindingValues.containsKey(base) && !declarations.containsKey(base)) {
      return "calculateContext";
    }
    return "org.unlaxer.tinyexpression.types.RecordFields.in(\"" + escapeJava(base) + "\","
        + renderUntypedVariableValue(base) + ")";
  }

  private String renderDeclaredVariableAccess(String varName, TinyExpressionP4AST declaration) {
    String escapedName = escapeJava(varName);
    if (declaration instanceof NumberVariableDeclarationExpr node && node.value().isPresent()) {
      String value = renderNumberArgument(node.value().get());
      if (node.onlyIfAbsent().isPresent()) {
        return asNumberType(VariableValueCode.number(quoted(varName), numberType, value), numberType);
      }
      return "((Number)calculateContext.setAndGet(\"" + escapedName + "\",(Number)(" + value
          + ")))." + primitiveAccessor(numberType) + "()";
    }
    if (declaration instanceof StringVariableDeclarationExpr node && node.value().isPresent()) {
      String value = evalStringConcatExpr(node.value().get());
      if (node.onlyIfAbsent().isPresent()) {
        return VariableValueCode.string(quoted(varName), "String.valueOf(" + value + ")");
      }
      return "calculateContext.setAndGet(\"" + escapedName + "\",String.valueOf(" + value + "))";
    }
    if (declaration instanceof BooleanVariableDeclarationExpr node && node.value().isPresent()) {
      String value = test(node.value().get());
      if (node.onlyIfAbsent().isPresent()) {
        return renderBooleanAccess(varName, "(boolean)(" + value + ")");
      }
      return "calculateContext.setAndGet(\"" + escapedName + "\",(boolean)(" + value + "))";
    }
    if (declaration instanceof ObjectVariableDeclarationExpr node && node.value().isPresent()) {
      String value = eval(node.value().get());
      if (node.onlyIfAbsent().isPresent()) {
        return VariableValueCode.object(quoted(varName), value);
      }
      return "calculateContext.setAndGetObject(\"" + escapedName + "\"," + value + ",Object.class)";
    }
    return null;
  }

  private static String primitiveAccessor(ExpressionType type) {
    if (type.isFloat()) return "floatValue";
    if (type.isDouble()) return "doubleValue";
    if (type.isInt()) return "intValue";
    if (type.isLong()) return "longValue";
    if (type.isShort()) return "shortValue";
    if (type.isByte()) return "byteValue";
    return "floatValue";
  }

  // =========================================================================
  // StringConcatExpr — string concatenation with '+'
  // =========================================================================

  @Override
  protected String evalStringConcatExpr(StringConcatExpr node) {
    String leftExpr = renderStringLeaf(node.left());
    List<String> ops = node.op();
    List<Object> rights = node.right();
    if (ops == null || ops.isEmpty()) {
      return leftExpr;
    }
    StringBuilder sb = new StringBuilder("(String.valueOf(").append(leftExpr).append(")");
    int count = Math.min(ops.size(), rights.size());
    for (int i = 0; i < count; i++) {
      sb.append("+String.valueOf(").append(renderStringLeaf(rights.get(i))).append(")");
    }
    sb.append(")");
    return sb.toString();
  }

  /** The text of a variable, whatever kind it was declared as (#305). */
  private String renderVariableText(String name) {
    TinyExpressionP4AST declaration = declarations.get(name);
    if (localBindings.containsKey(name) || declaration == null || !hasOwnValue(name)) {
      return renderVariableAccess(name, ExpressionTypes.string);
    }
    return setsAlways(declaration) ? "String.valueOf(" + renderDeclaredVariableAccess(name, declaration) + ")"
        : VariableValueCode.string(quoted(name), "String.valueOf(" + declaredValue(declaration) + ")");
  }

  private String renderStringLeaf(Object value) {
    if (value instanceof VariableRefExpr variable) {
      String name = resolveVariableRefName(variable);
      if (localBindingValues.containsKey(name) && !localBindingTypes.containsKey(name)) {
        // A parameter without a type holds what was passed, not what the result type reads (#282).
        return "java.util.Objects.toString(" + localBindingValues.get(name) + ",\"\")";
      }
      ExpressionType written = variable.type().map(this::parseType).orElse(null);
      if (written != null && !written.isObject() && !hasOwnValue(name)) {
        // `as` keeps its type here too: a value of another kind is an empty text (#305).
        String kind = written.isNumber() ? "Number" : written.isString() ? "String" : "Boolean";
        return contextOf(name) + ".get" + kind + "(" + quoted(name) + ").map(String::valueOf).orElse(\"\")";
      }
      return renderVariableText(name);
    }
    if (P4EqualityOperands.isComputed(P4EqualityOperands.withoutParentheses(value))) {
      // The text of whatever the branches hold, not of what the result type reads (#300).
      return "java.util.Objects.toString("
          + renderOperandValue(P4EqualityOperands.withoutParentheses(value)) + ",\"\")";
    }
    if (value instanceof TinyExpressionP4AST ast) {
      return eval(ast);
    }
    if (value instanceof String text) {
      String stripped = text.strip();
      String unquoted = unquoteStringLiteral(stripped);
      if (unquoted != null) {
        return "\"" + escapeJava(unquoted) + "\"";
      }
      return "\"" + escapeJava(text) + "\"";
    }
    return "\"\"";
  }

  // =========================================================================
  // BooleanOrExpr / BooleanAndExpr / BooleanXorExpr  (3-level hierarchy)
  // =========================================================================

  @Override
  protected String evalBooleanOrExpr(BooleanOrExpr node) {
    if (node.op() == null || node.op().isEmpty()) {
      return eval(node.left());
    }
    String current = "(" + test(node.left()) + ")";
    List<BooleanAndExpr> rights = node.right();
    int count = Math.min(node.op().size(), rights.size());
    for (int i = 0; i < count; i++) {
      current = "(" + current + " | " + test(rights.get(i)) + ")";
    }
    return current;
  }

  @Override
  protected String evalBooleanAndExpr(BooleanAndExpr node) {
    if (node.op() == null || node.op().isEmpty()) {
      return eval(node.left());
    }
    String current = "(" + test(node.left()) + ")";
    List<BooleanXorExpr> rights = node.right();
    int count = Math.min(node.op().size(), rights.size());
    for (int i = 0; i < count; i++) {
      current = "(" + current + " & " + test(rights.get(i)) + ")";
    }
    return current;
  }

  @Override
  protected String evalBooleanXorExpr(BooleanXorExpr node) {
    if (node.op() == null || node.op().isEmpty()) {
      return eval(node.left());
    }
    String current = "(" + test(node.left()) + ")";
    List<BooleanFactorExpr> rights = node.right();
    int count = Math.min(node.op().size(), rights.size());
    for (int i = 0; i < count; i++) {
      current = "(" + current + " ^ " + test(rights.get(i)) + ")";
    }
    return current;
  }

  @Override
  protected String evalBooleanFactorExpr(BooleanFactorExpr node) {
    Object value = node.value();
    if (value instanceof ComparisonExpr comp) {
      return eval(comp);
    }
    if (value instanceof StringComparisonExpr scomp) {
      return eval(scomp);
    }
    if (value instanceof VariableRefExpr varRef) {
      String name = resolveVariableRefName(varRef);
      return varRef.type().map(this::parseType).filter(ExpressionType::isBoolean).isPresent()
          && !hasOwnValue(name)
              ? renderWrittenVariableAccess(varRef, name, ExpressionTypes._boolean)
              : renderVariableAccess(name, ExpressionTypes._boolean);
    }
    if (value instanceof TinyExpressionP4AST ast) {
      return eval(ast);
    }
    if (value instanceof String text) {
      String stripped = text.strip();
      if (stripped.startsWith("$")) {
        String varName = extractVariableName(stripped);
        return renderBooleanAccess(varName, "false");
      }
      if ("true".equalsIgnoreCase(stripped)) return "true";
      if ("false".equalsIgnoreCase(stripped)) return "false";
    }
    if (value instanceof Boolean bool) {
      return String.valueOf(bool);
    }
    return "false";
  }

  // =========================================================================
  // ComparisonExpr / StringComparisonExpr
  // =========================================================================

  @Override
  protected String evalComparisonExpr(ComparisonExpr node) {
    // Whatever the formula returns, both operands are numbers (#300).
    String left = readingVariablesAs(numberType, () -> renderNumberOperand(node.left()));
    String right = readingVariablesAs(numberType, () -> renderNumberOperand(node.right()));
    String op = node.op() == null ? "==" : node.op().strip();
    if (numberType.isBigDecimal() || numberType.isBigInteger()) {
      String compareExpr = "new java.math.BigDecimal(String.valueOf(" + left + ")).compareTo(new java.math.BigDecimal(String.valueOf(" + right + ")))";
      return switch (op) {
        case "==" -> "(" + compareExpr + "==0)";
        case "!=" -> "(" + compareExpr + "!=0)";
        case "<"  -> "(" + compareExpr + "<0)";
        case "<=" -> "(" + compareExpr + "<=0)";
        case ">"  -> "(" + compareExpr + ">0)";
        case ">=" -> "(" + compareExpr + ">=0)";
        default -> "false";
      };
    }
    return "(" + left + op + right + ")";
  }

  /** Renders with {@link #valueType} set to {@code type}. */
  private String readingVariablesAs(ExpressionType type, Supplier<String> render) {
    ExpressionType previous = valueType;
    boolean previousNumbers = numbers;
    valueType = type;
    numbers = false;
    try {
      return render.get();
    } finally {
      valueType = previous;
      numbers = previousNumbers;
    }
  }

  @Override
  protected String evalStringComparisonExpr(StringComparisonExpr node) {
    String left = evalStringConcatExpr(node.left());
    String right = evalStringConcatExpr(node.right());
    String op = node.op() == null ? "==" : node.op().strip();
    return switch (op) {
      case "==" -> "(" + left + ").equals(" + right + ")";
      case "!=" -> "!(" + left + ").equals(" + right + ")";
      default -> "false";
    };
  }

  /** BooleanComparable operands are emitted from mapped AST nodes; raw strings are literals. */
  private String renderBooleanOperandSource(Object operand) {
    if (operand instanceof VariableRefExpr variable) {
      boolean previous = testing;
      testing = true;
      try {
        return renderVariableAccess(resolveVariableRefName(variable), ExpressionTypes._boolean);
      } finally {
        testing = previous;
      }
    }
    if (operand instanceof TinyExpressionP4AST ast) {
      return test(ast);
    }
    if (operand instanceof String literal) {
      return Boolean.parseBoolean(literal.strip()) ? "true" : "false";
    }
    return "false";
  }

  private String renderStringCandidateArguments(List<StringConcatExpr> candidates) {
    StringBuilder builder = new StringBuilder();
    for (StringConcatExpr candidate : candidates) {
      builder.append(",String.valueOf(").append(eval(candidate)).append(")");
    }
    return builder.toString();
  }

  // =========================================================================
  // IfExpr
  // =========================================================================

  @Override
  protected String evalIfExpr(IfExpr node) {
    String condition = test(node.condition());
    String thenExpr = eval(node.thenExpr());
    String elseExpr = eval(node.elseExpr());
    return "(((boolean)(" + condition + "))?(" + thenExpr + "):(" + elseExpr + "))";
  }

  // =========================================================================
  // ExpressionExpr
  // =========================================================================

  @Override
  protected String evalArgumentExpressionExpr(ArgumentExpressionExpr node) {
    Object value = node.value();
    if (value instanceof TinyExpressionP4AST ast) {
      return eval(ast);
    }
    if (value instanceof String text) {
      String stripped = text.strip();
      if (stripped.startsWith("$")) {
        String varName = extractVariableName(stripped);
        return renderVariableAccess(varName, resultType);
      }
    }
    return String.valueOf(value);
  }

  @Override
  protected String evalExpressionExpr(ExpressionExpr node) {
    Object value = node.value();
    if (value instanceof TinyExpressionP4AST ast) {
      return eval(ast);
    }
    if (value instanceof String text) {
      String stripped = text.strip();
      if (stripped.startsWith("$")) {
        String varName = extractVariableName(stripped);
        return renderVariableAccess(varName, resultType);
      }
    }
    return String.valueOf(value);
  }

  // =========================================================================
  // ObjectExpr
  // =========================================================================

  @Override
  protected String evalObjectExpr(ObjectExpr node) {
    Object value = node.value();
    if (value instanceof TinyExpressionP4AST ast) {
      return eval(ast);
    }
    if (value instanceof String text) {
      String stripped = text.strip();
      if (stripped.startsWith("$")) {
        String varName = extractVariableName(stripped);
        return renderVariableAccess(varName, resultType);
      }
      return "\"" + escapeJava(text) + "\"";
    }
    return "null";
  }

  // =========================================================================
  // Match expressions
  // =========================================================================

  @Override
  protected String evalNumberMatchExpr(NumberMatchExpr node) {
    return renderMatch(node.firstCase(), node.moreCases(), node.defaultCase());
  }

  @Override
  protected String evalStringMatchExpr(StringMatchExpr node) {
    return renderMatch(node.firstCase(), node.moreCases(), node.defaultCase());
  }

  @Override
  protected String evalBooleanMatchExpr(BooleanMatchExpr node) {
    return renderMatch(node.firstCase(), node.moreCases(), node.defaultCase());
  }

  private <C extends TinyExpressionP4AST, D extends TinyExpressionP4AST>
  String renderMatch(C firstCase, List<C> moreCases, D defaultCase) {
    StringBuilder sb = new StringBuilder();
    sb.append("(");
    appendCaseTernary(sb, firstCase);
    for (C moreCase : moreCases) {
      appendCaseTernary(sb, moreCase);
    }
    sb.append(eval(defaultCase));
    // Close one parenthesis per case plus the outer grouping opened above.
    int caseCount = 1 + moreCases.size();
    sb.append(")".repeat(caseCount + 1));
    return sb.toString();
  }

  private void appendCaseTernary(StringBuilder sb, TinyExpressionP4AST caseNode) {
    if (caseNode instanceof NumberCaseExpr c) {
      sb.append("((boolean)(").append(test(c.condition())).append("))?(").append(eval(c.value())).append("):(");
    } else if (caseNode instanceof StringCaseExpr c) {
      sb.append("((boolean)(").append(test(c.condition())).append("))?(").append(eval(c.value())).append("):(");
    } else if (caseNode instanceof BooleanCaseExpr c) {
      sb.append("((boolean)(").append(test(c.condition())).append("))?(").append(eval(c.value())).append("):(");
    }
  }

  @Override
  protected String evalNumberCaseExpr(NumberCaseExpr node) {
    return eval(node.value());
  }

  @Override
  protected String evalNumberDefaultCaseExpr(NumberDefaultCaseExpr node) {
    return eval(node.value());
  }

  @Override
  protected String evalNumberCaseValueExpr(NumberCaseValueExpr node) {
    return evalBinaryExpr(node.value());
  }

  @Override
  protected String evalStringCaseExpr(StringCaseExpr node) {
    return eval(node.value());
  }

  @Override
  protected String evalStringDefaultCaseExpr(StringDefaultCaseExpr node) {
    return eval(node.value());
  }

  @Override
  protected String evalStringCaseValueExpr(StringCaseValueExpr node) {
    return evalStringConcatExpr(node.value());
  }

  @Override
  protected String evalBooleanCaseExpr(BooleanCaseExpr node) {
    return eval(node.value());
  }

  @Override
  protected String evalBooleanDefaultCaseExpr(BooleanDefaultCaseExpr node) {
    return eval(node.value());
  }

  @Override
  protected String evalBooleanCaseValueExpr(BooleanCaseValueExpr node) {
    return evalBooleanOrExpr(node.value());
  }

  // =========================================================================
  // MethodInvocationExpr / External invocations / Import / CodeBlock
  // =========================================================================

  @Override
  protected String evalMethodInvocationExpr(MethodInvocationExpr node) {
    return withArguments(node, body -> eval(body));
  }

  /** Renders the body of the called method while its parameters are bound to the arguments. */
  private String withArguments(MethodInvocationExpr node, Function<TinyExpressionP4AST, String> render) {
    TinyExpressionP4AST method = methods.get(node.name());
    if (method == null) {
      throw new UnsupportedOperationException("Generated AST method not found: " + node.name());
    }
    List<MethodParameterExpr> parameters = methodParameters(method)
        .map(MethodParametersExpr::values).orElseGet(List::of);
    List<ArgumentExpressionExpr> arguments = node.args()
        .map(ArgumentsExpr::values).orElseGet(List::of);
    if (parameters.size() != arguments.size()) {
      throw new UnsupportedOperationException(
          "Argument count mismatch for generated AST method " + node.name());
    }
    List<ExpressionType> types = new java.util.ArrayList<>();
    List<String> codes = new java.util.ArrayList<>();
    List<String> values = new java.util.ArrayList<>();
    for (int i = 0; i < parameters.size(); i++) {
      ExpressionType type = parameters.get(i).type().map(this::parseType)
          .filter(written -> !written.isObject()).orElse(null);
      String code = renderArgument(arguments.get(i), type);
      types.add(type);
      codes.add(code);
      values.add(type != null ? "(Object)(" + code + ")" : renderValueByKind(arguments.get(i)));
    }
    java.util.Map<String, String> previous = new java.util.LinkedHashMap<>(localBindings);
    java.util.Map<String, String> previousValues = new java.util.LinkedHashMap<>(localBindingValues);
    java.util.Map<String, ExpressionType> previousTypes = new java.util.LinkedHashMap<>(localBindingTypes);
    try {
      for (int i = 0; i < parameters.size(); i++) {
        String name = parameters.get(i).paramName();
        localBindings.put(name, codes.get(i));
        localBindingValues.put(name, values.get(i));
        if (types.get(i) != null) {
          localBindingTypes.put(name, types.get(i));
        } else {
          localBindingTypes.remove(name);
        }
      }
      return render.apply(methodExpression(method));
    } finally {
      localBindings.clear();
      localBindings.putAll(previous);
      localBindingValues.clear();
      localBindingValues.putAll(previousValues);
      localBindingTypes.clear();
      localBindingTypes.putAll(previousTypes);
    }
  }

  /** An argument; a bare variable without a type of its own is read as the parameter's type (#282). */
  private String renderArgument(ArgumentExpressionExpr argument, ExpressionType parameterType) {
    if (parameterType != null && unwrapped(argument) instanceof VariableRefExpr variable) {
      String name = resolveVariableRefName(variable);
      if (writtenVariableType(variable, name) == null && !hasOwnValue(name)) {
        boolean previous = testing;
        testing = true;
        try {
          return renderVariableAccess(name, parameterType.isNumber() ? numberType : parameterType);
        } finally {
          testing = previous;
        }
      }
    }
    return readingVariablesAs(resultType, () -> eval(argument));
  }

  private static java.util.Optional<MethodParametersExpr> methodParameters(TinyExpressionP4AST method) {
    if (method instanceof NumberMethodDeclarationExpr n) return n.parameters();
    if (method instanceof StringMethodDeclarationExpr n) return n.parameters();
    if (method instanceof BooleanMethodDeclarationExpr n) return n.parameters();
    if (method instanceof ObjectMethodDeclarationExpr n) return n.parameters();
    return java.util.Optional.empty();
  }

  private static TinyExpressionP4AST methodExpression(TinyExpressionP4AST method) {
    if (method instanceof NumberMethodDeclarationExpr n) return n.expression();
    if (method instanceof StringMethodDeclarationExpr n) return n.expression();
    if (method instanceof BooleanMethodDeclarationExpr n) return n.expression();
    if (method instanceof ObjectMethodDeclarationExpr n) return n.expression();
    throw new UnsupportedOperationException("Unknown generated AST method: " + method);
  }

  @Override
  protected String evalExternalBooleanInvocationExpr(ExternalBooleanInvocationExpr node) {
    if (isNoMatchingCase(node.className())) return noMatchingCase("boolean");
    return emitExternalInvocation(node.className(), node.name(), node.args());
  }

  @Override
  protected String evalExternalNumberInvocationExpr(ExternalNumberInvocationExpr node) {
    if (isNoMatchingCase(node.className())) return noMatchingCase(numberType.javaTypeAsString());
    return emitExternalInvocation(node.className(), node.name(), node.args());
  }

  @Override
  protected String evalExternalStringInvocationExpr(ExternalStringInvocationExpr node) {
    if (isNoMatchingCase(node.className())) return noMatchingCase("String");
    return emitExternalInvocation(node.className(), node.name(), node.args());
  }

  @Override
  protected String evalExternalObjectInvocationExpr(ExternalObjectInvocationExpr node) {
    if (isNoMatchingCase(node.className())) return noMatchingCase("Object");
    return emitExternalInvocation(node.className(), node.name(), node.args());
  }

  /** The end of an exhaustive {@code match}: no case fits (#292). */
  private static boolean isNoMatchingCase(java.util.Optional<QualifiedNameExpr> className) {
    return className.filter(name -> NoMatchingCase.CLASS_NAME.equals(qualifiedName(name))).isPresent();
  }

  private static String noMatchingCase(String javaType) {
    return "((" + javaType + ")" + NoMatchingCase.CLASS_NAME + ".fail())";
  }

  private String emitExternalInvocation(QualifiedNameExpr qualifier, String name,
      java.util.Optional<ArgumentsExpr> arguments) {
    String className = qualifiedName(qualifier);
    String methodName = name == null ? "" : name.strip();
    ImportTarget imported = imports.get(methodName);
    if (className.isEmpty() && imported != null) {
      className = imported.className();
      if (imported.methodName() != null && !imported.methodName().isBlank()) {
        methodName = imported.methodName();
      }
    } else if (!className.isEmpty()) {
      ImportTarget classImport = imports.get(className);
      if (classImport != null) {
        className = classImport.className();
      }
    }
    if (className.isEmpty() || methodName.isEmpty()) {
      throw new UnsupportedOperationException("Generated AST external target is incomplete: " + name);
    }
    String args = arguments.map(ArgumentsExpr::values).orElseGet(List::of).stream()
        .map(argument -> readingVariablesAs(resultType, () -> eval(argument)))
        .collect(java.util.stream.Collectors.joining(","));
    String separator = args.isEmpty() ? "" : ",";
    String escapedClass = escapeJava(className);
    return "((" + className + ")calculateContext.getObject(\"" + escapedClass
        + "\",Object.class).orElseThrow(()->new org.unlaxer.tinyexpression.CalculationException("
        + "\"class not found in CalculationContext. please set :" + escapedClass + "\")))"
        + "." + methodName + "(calculateContext" + separator + args + ")";
  }

  private String emitExternalInvocation(java.util.Optional<QualifiedNameExpr> qualifier, String name,
      java.util.Optional<ArgumentsExpr> arguments) {
    return emitExternalInvocation(qualifier.orElse(null), name, arguments);
  }

  // =========================================================================
  // Math functions
  // =========================================================================

  @Override
  protected String evalSinExpr(SinExpr node) {
    return castToNumberType("Math.sin(calculateContext.radianAngle(" + renderNumberArgument(node.arg()) + "))");
  }

  @Override
  protected String evalCosExpr(CosExpr node) {
    return castToNumberType("Math.cos(calculateContext.radianAngle(" + renderNumberArgument(node.arg()) + "))");
  }

  @Override
  protected String evalTanExpr(TanExpr node) {
    return castToNumberType("Math.tan(calculateContext.radianAngle(" + renderNumberArgument(node.arg()) + "))");
  }

  @Override
  protected String evalSqrtExpr(SqrtExpr node) {
    return castToNumberType("Math.sqrt((double)" + renderNumberArgument(node.arg()) + ")");
  }

  @Override
  protected String evalMinExpr(MinExpr node) {
    String expr = renderNumberArgument(node.first());
    for (var r : node.rest()) {
      expr = "Math.min((double)" + expr + ",(double)" + renderNumberArgument(r) + ")";
    }
    return castToNumberType(expr);
  }

  @Override
  protected String evalMaxExpr(MaxExpr node) {
    String expr = renderNumberArgument(node.first());
    for (var r : node.rest()) {
      expr = "Math.max((double)" + expr + ",(double)" + renderNumberArgument(r) + ")";
    }
    return castToNumberType(expr);
  }

  @Override
  protected String evalRandomExpr(RandomExpr node) {
    return castToNumberType("Math.random()");
  }

  @Override
  protected String evalAbsExpr(AbsExpr node) {
    return castToNumberType("Math.abs((double)" + renderNumberArgument(node.arg()) + ")");
  }

  @Override
  protected String evalRoundExpr(RoundExpr node) {
    return castToNumberType("(double)Math.round((double)" + renderNumberArgument(node.arg()) + ")");
  }

  @Override
  protected String evalCeilExpr(CeilExpr node) {
    return castToNumberType("Math.ceil((double)" + renderNumberArgument(node.arg()) + ")");
  }

  @Override
  protected String evalFloorExpr(FloorExpr node) {
    return castToNumberType("Math.floor((double)" + renderNumberArgument(node.arg()) + ")");
  }

  @Override
  protected String evalPowExpr(PowExpr node) {
    return castToNumberType("Math.pow((double)" + renderNumberArgument(node.base()) + ",(double)" + renderNumberArgument(node.exponent()) + ")");
  }

  @Override
  protected String evalLogExpr(LogExpr node) {
    return castToNumberType("Math.log((double)" + renderNumberArgument(node.arg()) + ")");
  }

  @Override
  protected String evalExpExpr(ExpExpr node) {
    return castToNumberType("Math.exp((double)" + renderNumberArgument(node.arg()) + ")");
  }

  /** Wraps a double-producing expression with a cast to the number type read here (e.g., float). */
  private String castToNumberType(String expression) {
    if (valueType.isFloat()) {
      return "((float) " + expression + ")";
    }
    return expression;
  }

  // =========================================================================
  // String methods (function form)
  // =========================================================================

  @Override
  protected String evalToUpperCaseExpr(ToUpperCaseExpr node) {
    return "String.valueOf(" + renderStringLeaf(node.value()) + ").toUpperCase()";
  }

  @Override
  protected String evalToLowerCaseExpr(ToLowerCaseExpr node) {
    return "String.valueOf(" + renderStringLeaf(node.value()) + ").toLowerCase()";
  }

  @Override
  protected String evalTrimExpr(TrimExpr node) {
    return "String.valueOf(" + renderStringLeaf(node.value()) + ").trim()";
  }

  @Override
  protected String evalLengthExpr(LengthExpr node) {
    return castToNumberType("(double)String.valueOf(" + renderStringLeaf(node.value()) + ").length()");
  }

  // =========================================================================
  // String dot methods (delegate to same logic as function form)
  // =========================================================================

  @Override
  protected String evalToUpperCaseDotExpr(ToUpperCaseDotExpr node) {
    return "String.valueOf(" + renderStringLeaf(node.value()) + ").toUpperCase()";
  }

  @Override
  protected String evalToLowerCaseDotExpr(ToLowerCaseDotExpr node) {
    return "String.valueOf(" + renderStringLeaf(node.value()) + ").toLowerCase()";
  }

  @Override
  protected String evalTrimDotExpr(TrimDotExpr node) {
    return "String.valueOf(" + renderStringLeaf(node.value()) + ").trim()";
  }

  @Override
  protected String evalLengthDotExpr(LengthDotExpr node) {
    return castToNumberType("(double)String.valueOf(" + renderStringLeaf(node.value()) + ").length()");
  }

  // =========================================================================
  // String predicates (function form — boolean-returning)
  // =========================================================================

  @Override
  protected String evalStartsWithExpr(StartsWithExpr node) {
    return renderAnyStringPredicate(node.value(), node.patterns(), "startsWith");
  }

  @Override
  protected String evalEndsWithExpr(EndsWithExpr node) {
    return renderAnyStringPredicate(node.value(), node.patterns(), "endsWith");
  }

  @Override
  protected String evalContainsExpr(ContainsExpr node) {
    return renderAnyStringPredicate(node.value(), node.patterns(), "contains");
  }

  @Override
  protected String evalInExpr(InExpr node) {
    return "org.unlaxer.util.MultipleParamterStringPredicators.in("
        + "String.valueOf(" + renderStringLeaf(node.value()) + ")"
        + renderStringCandidateArguments(node.candidates())
        + ")";
  }

  // =========================================================================
  // String predicates (dot form — boolean-returning)
  // =========================================================================

  @Override
  protected String evalStartsWithDotExpr(StartsWithDotExpr node) {
    return renderAnyStringPredicate(node.value(), node.patterns(), "startsWith");
  }

  @Override
  protected String evalEndsWithDotExpr(EndsWithDotExpr node) {
    return renderAnyStringPredicate(node.value(), node.patterns(), "endsWith");
  }

  @Override
  protected String evalContainsDotExpr(ContainsDotExpr node) {
    return renderAnyStringPredicate(node.value(), node.patterns(), "contains");
  }

  private String renderAnyStringPredicate(Object value,
      List<StringConcatExpr> patterns, String method) {
    String receiver = "String.valueOf(" + renderStringLeaf(value) + ")";
    return patterns.stream()
        .map(pattern -> receiver + "." + method + "(String.valueOf(" + eval(pattern) + "))")
        .collect(java.util.stream.Collectors.joining(" || ", "(", ")"));
  }

  private String renderCaptured(Object value) {
    return value instanceof TinyExpressionP4AST ast ? eval(ast) : String.valueOf(value);
  }

  // =========================================================================
  // isPresent
  // =========================================================================

  @Override
  protected String evalIsPresentExpr(IsPresentExpr node) {
    String varName = resolveVariableRefName(node.value());
    return contextOf(varName) + ".isExists(\"" + escapeJava(varName) + "\")";
  }

  // =========================================================================
  // InTimeRange / InDayTimeRange
  // =========================================================================

  @Override
  protected String evalInTimeRangeExpr(InTimeRangeExpr node) {
    String startHour = renderNumberOperand(node.startHour());
    String endHour = renderNumberOperand(node.endHour());
    return "org.unlaxer.tinyexpression.function.EmbeddedFunction.inTimeRange(calculateContext,(float)" + startHour + ",(float)" + endHour + ")";
  }

  @Override
  protected String evalInDayTimeRangeExpr(InDayTimeRangeExpr node) {
    String startDay = node.startDay().strip();
    String startHour = renderNumberOperand(node.startHour());
    String endDay = node.endDay().strip();
    String endHour = renderNumberOperand(node.endHour());
    return "calculateContext.inDayTimeRange(java.time.DayOfWeek.valueOf(\"" + escapeJava(startDay) + "\"),(float)" + startHour + ",java.time.DayOfWeek.valueOf(\"" + escapeJava(endDay) + "\"),(float)" + endHour + ")";
  }

  // =========================================================================
  // Not operator
  // =========================================================================

  @Override
  protected String evalNotExpr(NotExpr node) {
    return "!((boolean)(" + test(node.value()) + "))";
  }

  @Override
  protected String evalBooleanEqualityExpr(BooleanEqualityExpr node) {
    // Parentheses decide no type: `($a) == ($b)` is `$a == $b` (#282).
    Object leftOperand = P4EqualityOperands.withoutParentheses(node.left());
    Object rightOperand = P4EqualityOperands.withoutParentheses(node.right());
    String op = node.op() == null ? "==" : node.op().strip();
    String byValue = renderVariableEquality(leftOperand, rightOperand);
    if (byValue == null) {
      byValue = renderComputedEquality(leftOperand, rightOperand);
    }
    if (byValue != null) {
      return switch (op) {
        case "==" -> byValue;
        case "!=" -> "(!" + byValue + ")";
        default -> "false";
      };
    }
    // A string variable next to a boolean by form (`$name as string == true`) is compared as text.
    if (isStringOperand(leftOperand) || isStringOperand(rightOperand)) {
      String left = renderStringLeaf(leftOperand);
      String right = renderStringLeaf(rightOperand);
      return "!=".equals(op)
          ? "!String.valueOf(" + left + ").equals(String.valueOf(" + right + "))"
          : "String.valueOf(" + left + ").equals(String.valueOf(" + right + "))";
    }
    String left = renderBooleanOperandSource(node.left());
    String right = renderBooleanOperandSource(node.right());
    return switch (op) {
      case "==" -> "((" + left + ")==(" + right + "))";
      case "!=" -> "((" + left + ")!=(" + right + "))";
      default -> "false";
    };
  }

  private static final String VARIABLE_EQUALITY = "org.unlaxer.tinyexpression.runtime.VariableEquality";

  /**
   * Equality of two variable operands (#282), the same rule as {@code P4TypedAstEvaluator}: a type
   * written for a variable ({@code as}, a declaration or a method parameter) decides how its value is
   * read, one written type reads both variables, and the values are compared by kind. Null when
   * either operand is not a variable.
   */
  private String renderVariableEquality(Object left, Object right) {
    if (!(left instanceof VariableRefExpr leftVariable) || !(right instanceof VariableRefExpr rightVariable)) {
      return null;
    }
    String leftName = resolveVariableRefName(leftVariable);
    String rightName = resolveVariableRefName(rightVariable);
    ExpressionType leftType = writtenVariableType(leftVariable, leftName);
    ExpressionType rightType = writtenVariableType(rightVariable, rightName);
    return VARIABLE_EQUALITY + ".equalValues("
        + renderVariableValue(leftName, leftType == null ? rightType : leftType) + ","
        + renderVariableValue(rightName, rightType == null ? leftType : rightType) + ")";
  }

  /** The value of a variable read as {@code type}, or as the kind it was passed as without one. */
  private String renderVariableValue(String varName, ExpressionType type) {
    if (type != null && !type.isObject() && !hasOwnValue(varName)) {
      String kind = type.isNumber() ? "number" : type.isString() ? "string" : "_boolean";
      return VARIABLE_EQUALITY + ".valueAs(" + contextOf(varName) + ",\"" + escapeJava(varName) + "\",org.unlaxer"
          + ".tinyexpression.parser.ExpressionTypes." + kind + ")";
    }
    return "(Object)(" + renderUntypedVariableValue(varName) + ")";
  }

  /** Whether the formula itself gives the variable its value: an argument, or a declaration's set. */
  private boolean hasOwnValue(String varName) {
    if (localBindings.containsKey(varName)) {
      return true;
    }
    TinyExpressionP4AST declaration = declarations.get(varName);
    return declaration != null && renderDeclaredVariableAccess(varName, declaration) != null;
  }

  /**
   * Equality when at least one operand is computed (an {@code if}, a {@code match} or a method call)
   * and the other is computed or a variable (#282): the values are compared by kind, the same rule as
   * {@code P4TypedAstEvaluator}. Null when either operand is a boolean by form.
   */
  private String renderComputedEquality(Object left, Object right) {
    boolean leftComputed = P4EqualityOperands.isComputed(left);
    boolean rightComputed = P4EqualityOperands.isComputed(right);
    if (!leftComputed && !(left instanceof VariableRefExpr)
        || !rightComputed && !(right instanceof VariableRefExpr)) {
      return null;
    }
    return VARIABLE_EQUALITY + ".equalOperands(" + renderOperandValue(left) + "," + leftComputed + ","
        + renderOperandValue(right) + "," + rightComputed + ")";
  }

  /**
   * The value of an operand as an {@code Object}. A bare variable keeps the kind it was passed as,
   * also in a branch, a case or a method body: the result type of the formula says nothing about this
   * comparison.
   */
  private String renderOperandValue(Object operand) {
    if (operand instanceof VariableRefExpr variable) {
      String name = resolveVariableRefName(variable);
      return renderVariableValue(name, writtenVariableType(variable, name));
    }
    if (operand instanceof IfExpr node) {
      return "(((boolean)(" + test(node.condition()) + "))?" + renderValueByKind(node.thenExpr())
          + ":" + renderValueByKind(node.elseExpr()) + ")";
    }
    if (operand instanceof BooleanMatchExpr node) {
      StringBuilder code = new StringBuilder("(");
      Stream.concat(Stream.of(node.firstCase()), node.moreCases().stream())
          .forEach(one -> code.append("((boolean)(").append(test(one.condition())).append("))?")
              .append(renderValueByKind(one.value())).append(':'));
      return code.append(renderValueByKind(node.defaultCase().value())).append(')').toString();
    }
    return withArguments((MethodInvocationExpr) operand, this::renderValueByKind);
  }

  /** The value of a branch, an argument or a method body, for {@link #renderOperandValue}. */
  private String renderValueByKind(TinyExpressionP4AST node) {
    Object value = unwrapped(node);
    if (P4EqualityOperands.isComputed(value)) {
      return renderOperandValue(value);
    }
    if (value instanceof VariableRefExpr) {
      // A variable that was not passed is 0 there in a number formula, as in P4TypedAstEvaluator.
      String code = renderOperandValue(value);
      return resultType.isNumber()
          ? "java.util.Objects.requireNonNullElse(" + code + ",(Object)(" + castToNumberType("0") + "))" : code;
    }
    return "(Object)(" + (value instanceof TinyExpressionP4AST ast ? eval(ast) : String.valueOf(value)) + ")";
  }

  /** The one expression inside nodes that only wrap it. A literal stays in the node that holds it. */
  private static Object unwrapped(TinyExpressionP4AST node) {
    Object current = P4EqualityOperands.withoutParentheses(node);
    while (true) {
      Object inner = null;
      if (current instanceof ArgumentExpressionExpr n) {
        inner = n.value();
      } else if (current instanceof ExpressionExpr n) {
        inner = n.value();
      } else if (current instanceof BranchExpressionExpr n) {
        inner = n.value();
      } else if (current instanceof BooleanCaseValueExpr n) {
        inner = n.value();
      } else if (current instanceof ObjectExpr n) {
        inner = n.value();
      } else if (current instanceof BinaryExpr n && n.op().isEmpty() && n.right().isEmpty()) {
        inner = n.left();
      } else if (current instanceof StringConcatExpr n && n.op().isEmpty() && n.right().isEmpty()) {
        inner = n.left();
      }
      if (!(inner instanceof TinyExpressionP4AST)) {
        return current;
      }
      current = P4EqualityOperands.withoutParentheses(inner);
    }
  }

  private String renderUntypedVariableValue(String varName) {
    String local = localBindingValues.get(varName);
    if (local != null) {
      return local;
    }
    TinyExpressionP4AST declaration = declarations.get(varName);
    if (declaration != null && !setsAlways(declaration)) {
      String absent = declaredValue(declaration);
      if (absent != null) {
        return VariableValueCode.valueAs(quoted(varName), declaredVariableTypes.get(varName), absent);
      }
    }
    String declared = declaration == null ? null : renderDeclaredVariableAccess(varName, declaration);
    return declared != null ? declared
        : VARIABLE_EQUALITY + ".valueOf(" + contextOf(varName) + ",\"" + escapeJava(varName) + "\")";
  }

  /** The value of a {@code set if not exists}, null without one. */
  private String declaredValue(TinyExpressionP4AST declaration) {
    if (declaration instanceof NumberVariableDeclarationExpr n) {
      return n.value().map(this::renderNumberArgument).orElse(null);
    }
    if (declaration instanceof StringVariableDeclarationExpr n) {
      return n.value().map(value -> "String.valueOf(" + evalStringConcatExpr(value) + ")").orElse(null);
    }
    if (declaration instanceof BooleanVariableDeclarationExpr n) {
      return n.value().map(value -> "(boolean)(" + test(value) + ")").orElse(null);
    }
    return declaration instanceof ObjectVariableDeclarationExpr n
        ? n.value().map(this::eval).orElse(null) : null;
  }

  private ExpressionType writtenVariableType(VariableRefExpr variable, String varName) {
    ExpressionType explicit = variable.type().map(this::parseType).orElse(null);
    if (explicit != null) {
      return explicit;
    }
    if (localBindings.containsKey(varName)) {
      return localBindingTypes.get(varName);
    }
    return declaredVariableTypes.get(varName);
  }

  private boolean isStringOperand(Object operand) {
    if (operand instanceof StringCastVariableRefExpr || operand instanceof StringTypedVariableRefExpr
        || operand instanceof StringConcatExpr || operand instanceof SliceExpr) {
      return true;
    }
    if (operand instanceof VariableRefExpr variable) {
      ExpressionType explicit = variable.type().map(this::parseType).orElse(null);
      if (explicit != null) {
        return explicit.isString();
      }
      String varName = resolveVariableRefName(variable);
      ExpressionType declared = localBindings.containsKey(varName)
          ? localBindingTypes.get(varName) : declaredVariableTypes.get(varName);
      return declared != null && declared.isString();
    }
    return false;
  }

  // =========================================================================
  // String slice (Python-style)
  // =========================================================================

  @Override
  protected String evalSliceExpr(SliceExpr node) {
    String valueExpr = "String.valueOf(" + renderStringLeaf(node.value()) + ")";
    // #35: indices come grammar-disambiguated as integer literals (SliceXxxIndex rules).
    String startExpr = renderSliceIndexExpr(node.start());
    String endExpr = renderSliceIndexExpr(node.end());
    String stepExpr = renderSliceIndexExpr(node.step());
    // Generate inline Java for the slice operation using Slicer
    StringBuilder sb = new StringBuilder();
    sb.append("new org.unlaxer.util.Slicer(org.unlaxer.StringSource.createRootSource(")
        .append(valueExpr).append("))");
    if (startExpr != null) {
      sb.append(".begin(new org.unlaxer.CodePointIndex((int)").append(startExpr).append("))");
    }
    if (endExpr != null) {
      sb.append(".end(new org.unlaxer.CodePointIndex((int)").append(endExpr).append("))");
    }
    if (stepExpr != null) {
      sb.append(".step((int)").append(stepExpr).append(")");
    }
    sb.append(".get().sourceAsString()");
    return sb.toString();
  }

  private String renderSliceIndexExpr(Object index) {
    String text = sourceText.text(index);
    if (text == null) {
      return null;
    }
    String stripped = text.strip();
    return stripped.isEmpty() ? null : stripped;
  }

  private static String unquoteStringLiteral(String text) {
    if (text == null || text.length() < 2) {
      return null;
    }
    char start = text.charAt(0);
    char end = text.charAt(text.length() - 1);
    if ((start == '\'' && end == '\'') || (start == '"' && end == '"')) {
      for (int i = 1; i < text.length() - 1; i++) {
        if (text.charAt(i) == start && text.charAt(i - 1) != '\\') {
          return null;
        }
      }
      return text.substring(1, text.length() - 1);
    }
    return null;
  }

  // =========================================================================
  // ToNum conversion
  // =========================================================================

  @Override
  protected String evalToNumExpr(ToNumExpr node) {
    String strExpr = eval(node.value());
    String defExpr = eval(node.defaultValue());
    return "((() -> { try { return Double.parseDouble(String.valueOf(" + strExpr + ")); } catch (NumberFormatException e) { return (double)" + defExpr + "; } }).get())";
  }

  @Override
  protected String evalCodeBlockExpr(CodeBlockExpr node) {
    org.unlaxer.tinyexpression.codeblock.CodeBlockSource.rejectUncompiledRust(node);
    return "null";
  }

  @Override
  protected String evalImportDeclarationExpr(ImportDeclarationExpr node) {
    String className = qualifiedName(node.className());
    String alias = node.alias();
    if (alias == null || alias.isBlank()) {
      int dot = className.lastIndexOf('.');
      alias = node.method().orElse(dot < 0 ? className : className.substring(dot + 1));
    }
    declareOnce(imports, "import", alias, new ImportTarget(className, node.method().orElse(null)));
    return "";
  }

  // =========================================================================
  // Utility
  // =========================================================================

  private static String extractVariableName(String raw) {
    if (raw == null || raw.isEmpty() || raw.charAt(0) != '$') {
      return null;
    }
    int end = 1;
    while (end < raw.length()) {
      char c = raw.charAt(end);
      if (Character.isLetterOrDigit(c) || c == '_') {
        end++;
      } else {
        break;
      }
    }
    return end > 1 ? raw.substring(1, end) : null;
  }

  private String resolveVariableRefName(VariableRefExpr node) {
    if (node == null) {
      return null;
    }
    String rawName = node.name();
    String variableName = extractVariableName(rawName);
    if ((variableName == null || variableName.isEmpty())
        && rawName != null
        && !rawName.isBlank()
        && !rawName.startsWith("$")) {
      variableName = rawName.strip();
    }
    return variableName;
  }

  private static boolean isExactVariableReference(String raw) {
    String variableName = extractVariableName(raw);
    return variableName != null && ("$" + variableName).equals(raw.strip());
  }

  private static String escapeJava(String raw) {
    if (raw == null) return "";
    StringBuilder sb = new StringBuilder(raw.length() + 8);
    for (int i = 0; i < raw.length(); i++) {
      char c = raw.charAt(i);
      switch (c) {
        case '\\' -> sb.append("\\\\");
        case '"' -> sb.append("\\\"");
        case '\n' -> sb.append("\\n");
        case '\r' -> sb.append("\\r");
        case '\t' -> sb.append("\\t");
        default -> sb.append(c);
      }
    }
    return sb.toString();
  }
}
