package org.unlaxer.tinyexpression.evaluator.javacode;

import java.util.Optional;

import org.unlaxer.Token;
import org.unlaxer.TypedToken;
import org.unlaxer.tinyexpression.parser.BooleanSetterParser;
import org.unlaxer.tinyexpression.parser.ExpressionType;
import org.unlaxer.tinyexpression.parser.ExpressionTypes;
import org.unlaxer.tinyexpression.parser.NumberSetterParser;
import org.unlaxer.tinyexpression.parser.StringSetterParser;
import org.unlaxer.tinyexpression.parser.VariableParser;

/**
 * Java code for {@code $a == $b} in the legacy generator (#282).
 *
 * <p>The legacy grammar reads a comparison of two bare variables as a string comparison, so a
 * number or boolean pair used to compare two empty strings. When both operands are variables:
 * <ul>
 *   <li>a type written for either one ({@code as}, a declaration or a method parameter) decides the
 *       comparison, and a missing value becomes that type's empty value, as before;</li>
 *   <li>without any written type the values are compared by the kind they were passed as
 *       ({@link org.unlaxer.tinyexpression.runtime.VariableEquality}).</li>
 * </ul>
 * A written string type keeps the existing string comparison.
 */
final class VariableEqualityCode {

  private static final String VARIABLE_EQUALITY = "org.unlaxer.tinyexpression.runtime.VariableEquality";

  private VariableEqualityCode() {
  }

  /** The Java expression for {@code left == right}, or empty when the string comparison applies. */
  static Optional<String> build(Token left, Token right, TinyExpressionTokens tinyExpressionTokens) {
    if (!(left.parser instanceof VariableParser) || !(right.parser instanceof VariableParser)) {
      return Optional.empty();
    }
    ExpressionType type = writtenType(left, tinyExpressionTokens)
        .or(() -> writtenType(right, tinyExpressionTokens))
        .orElse(null);
    if (type != null && type.isString()) {
      // The string comparison handles string variables, but not a method parameter resolved to a
      // string variable; compare those here.
      if (VariableTypeResolver.resolveFromMethodParameter(left).isEmpty()
          && VariableTypeResolver.resolveFromMethodParameter(right).isEmpty()) {
        return Optional.empty();
      }
      return Optional.of("java.util.Objects.equals(String.valueOf(" + stringAccess(left, tinyExpressionTokens)
          + "),String.valueOf(" + stringAccess(right, tinyExpressionTokens) + "))");
    }
    if (type == null || type.isObject()) {
      return Optional.of(VARIABLE_EQUALITY + ".equal(calculateContext," + name(left) + ","
          + name(right) + ")");
    }
    if (type.isBoolean()) {
      return Optional.of("(((boolean)(" + booleanAccess(left, tinyExpressionTokens) + "))==((boolean)("
          + booleanAccess(right, tinyExpressionTokens) + ")))");
    }
    return Optional.of(VARIABLE_EQUALITY + ".equalValues((Object)(" + numberAccess(left, tinyExpressionTokens)
        + "),(Object)(" + numberAccess(right, tinyExpressionTokens) + "))");
  }

  private static Optional<ExpressionType> writtenType(Token variable, TinyExpressionTokens tinyExpressionTokens) {
    Optional<ExpressionType> parameter = VariableTypeResolver.resolveFromMethodParameter(variable);
    if (parameter.isPresent()) {
      return parameter;
    }
    return VariableTypeResolver.resolveFromVariableParserToken(variable, tinyExpressionTokens);
  }

  private static String name(Token variable) {
    TypedToken<VariableParser> typed = variable.typed(VariableParser.class);
    return JavaStringLiterals.quote(typed.getParser().getVariableName(typed));
  }

  private static String numberAccess(Token variable, TinyExpressionTokens tinyExpressionTokens) {
    SimpleJavaCodeBuilder code = new SimpleJavaCodeBuilder();
    ExpressionType numberType = tinyExpressionTokens.numberType();
    VariableBuilder.build(NumberExpressionBuilder.SINGLETON, code, variable.typed(VariableParser.class),
        tinyExpressionTokens, NumberSetterParser.class, numberType.zeroNumber(), "getValue", "setAndGet",
        ExpressionTypes.number);
    return code.builder.toString();
  }

  private static String stringAccess(Token variable, TinyExpressionTokens tinyExpressionTokens) {
    SimpleJavaCodeBuilder code = new SimpleJavaCodeBuilder();
    VariableBuilder.build(StringExpressionBuilder.SINGLETON, code, variable.typed(VariableParser.class),
        tinyExpressionTokens, StringSetterParser.class, "\"\"", "getString", "setAndGet",
        ExpressionTypes.string);
    return code.builder.toString();
  }

  private static String booleanAccess(Token variable, TinyExpressionTokens tinyExpressionTokens) {
    SimpleJavaCodeBuilder code = new SimpleJavaCodeBuilder();
    VariableBuilder.build(BooleanBuilder.SINGLETON, code, variable.typed(VariableParser.class),
        tinyExpressionTokens, BooleanSetterParser.class, "false", "getBoolean", "setAndGet",
        ExpressionTypes._boolean);
    return code.builder.toString();
  }
}
