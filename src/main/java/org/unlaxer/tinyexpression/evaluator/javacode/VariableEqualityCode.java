package org.unlaxer.tinyexpression.evaluator.javacode;

import java.util.Optional;

import org.unlaxer.Token;
import org.unlaxer.TypedToken;
import org.unlaxer.parser.Parser;
import org.unlaxer.tinyexpression.evaluator.javacode.SimpleJavaCodeBuilder.Kind;
import org.unlaxer.tinyexpression.parser.BooleanIfExpressionParser;
import org.unlaxer.tinyexpression.parser.BooleanMatchExpressionParser;
import org.unlaxer.tinyexpression.parser.BooleanSetterParser;
import org.unlaxer.tinyexpression.parser.ExpressionType;
import org.unlaxer.tinyexpression.parser.ExpressionTypes;
import org.unlaxer.tinyexpression.parser.IfNotExistsParser;
import org.unlaxer.tinyexpression.parser.MethodInvocationParser;
import org.unlaxer.tinyexpression.parser.NakedVariableParser;
import org.unlaxer.tinyexpression.parser.NumberIfExpressionParser;
import org.unlaxer.tinyexpression.parser.NumberSetterParser;
import org.unlaxer.tinyexpression.parser.ObjectSetterParser;
import org.unlaxer.tinyexpression.parser.SetterParser;
import org.unlaxer.tinyexpression.parser.StringIfExpressionParser;
import org.unlaxer.tinyexpression.parser.StringSetterParser;
import org.unlaxer.tinyexpression.parser.VariableParser;

/**
 * Java code for an equality whose operands have no kind of their own — variables, {@code if},
 * {@code match} and method calls — in the legacy generator (#282).
 *
 * <p>The legacy grammar reads {@code $a == $b} and {@code $a == call f()} as a string comparison,
 * {@code ($a) == ($b)} as a boolean one and {@code $a as number == $b} as a number one, and compared
 * empty values when the variables held something else. The values are compared by the kind they have
 * ({@link org.unlaxer.tinyexpression.runtime.VariableEquality}) instead; a type written for a
 * variable ({@code as}, a declaration or a method parameter) decides how its value is read, and one
 * written type reads both variables.
 */
final class VariableEqualityCode {

  private static final String VARIABLE_EQUALITY = "org.unlaxer.tinyexpression.runtime.VariableEquality";
  private static final String EXPRESSION_TYPES = "org.unlaxer.tinyexpression.parser.ExpressionTypes";
  /** The code of a variable declared without a type ({@code var $p set 1}). */
  private static final GeneralJavaClassCreator OBJECTS = new GeneralJavaClassCreator() { };

  private VariableEqualityCode() {
  }

  /**
   * Writes {@code left == right} (or {@code !=}) compared by value. Writes nothing and returns false
   * when an operand has a kind of its own (a literal, arithmetic, a comparison): then the comparison
   * the grammar read applies.
   */
  static boolean build(SimpleJavaCodeBuilder builder, Token left, Token right, boolean notEqual,
      TinyExpressionTokens tinyExpressionTokens) {
    boolean leftComputed = isComputed(left);
    boolean rightComputed = isComputed(right);
    if (!leftComputed && !isVariable(left) || !rightComputed && !isVariable(right)) {
      return false;
    }
    builder.append(notEqual ? "(false==" : "(").append(VARIABLE_EQUALITY);
    if (leftComputed || rightComputed) {
      builder.append(".equalOperands(");
      buildOperand(builder, left, null, tinyExpressionTokens);
      builder.append("," + leftComputed + ",");
      buildOperand(builder, right, null, tinyExpressionTokens);
      builder.append("," + rightComputed);
    } else {
      builder.append(".equalValues(");
      buildOperand(builder, left, writtenType(right, tinyExpressionTokens), tinyExpressionTokens);
      builder.append(",");
      buildOperand(builder, right, writtenType(left, tinyExpressionTokens), tinyExpressionTokens);
    }
    builder.append("))");
    return true;
  }

  private static boolean isVariable(Token operand) {
    return operand.parser instanceof VariableParser;
  }

  private static boolean isComputed(Token operand) {
    return operand.parser instanceof MethodInvocationParser
        || operand.parser instanceof NumberIfExpressionParser
        || operand.parser instanceof StringIfExpressionParser
        || operand.parser instanceof BooleanIfExpressionParser
        || operand.parser instanceof BooleanMatchExpressionParser;
  }

  /** The type written for a variable, null without one. */
  private static ExpressionType writtenType(Token variable, TinyExpressionTokens tinyExpressionTokens) {
    return VariableTypeResolver.resolveFromMethodParameter(variable)
        .or(() -> VariableTypeResolver.resolveFromVariableParserToken(variable, tinyExpressionTokens))
        .orElse(null);
  }

  /**
   * Writes the value of an operand as an {@code Object}. {@code otherType} is the type written for
   * the other variable, which also reads this one when it has none.
   */
  private static void buildOperand(SimpleJavaCodeBuilder builder, Token operand, ExpressionType otherType,
      TinyExpressionTokens tinyExpressionTokens) {
    if (isVariable(operand)) {
      buildVariable(builder, operand, otherType, tinyExpressionTokens);
      return;
    }
    builder.append("(Object)(");
    if (operand.parser instanceof MethodInvocationParser) {
      MethodInvocationBuilder.SINGLETON.build(builder, operand, tinyExpressionTokens);
    } else if (operand.parser instanceof NumberIfExpressionParser) {
      NumberExpressionBuilder.SINGLETON.build(builder, operand, tinyExpressionTokens);
    } else if (operand.parser instanceof StringIfExpressionParser) {
      ExpressionOrLiteral string = StringClauseBuilder.SINGLETON.build(operand, tinyExpressionTokens);
      builder.append(string.toString());
      string.populateTo(builder, Kind.Function);
    } else {
      BooleanBuilder.SINGLETON.build(builder, operand, tinyExpressionTokens);
    }
    builder.append(")");
  }

  private static void buildVariable(SimpleJavaCodeBuilder builder, Token operand, ExpressionType otherType,
      TinyExpressionTokens tinyExpressionTokens) {
    TypedToken<VariableParser> variable = operand.typed(VariableParser.class);
    String name = variable.getParser().getVariableName(variable);
    if (VariableTypeResolver.resolveFromMethodParameter(operand).isPresent()) {
      builder.append("(Object)(").append(name).append(")");
      return;
    }
    if (isSetBy(NumberSetterParser.class, name, tinyExpressionTokens)) {
      buildDeclared(NumberExpressionBuilder.SINGLETON, builder, variable, NumberSetterParser.class,
          tinyExpressionTokens.numberType().zeroNumber(), ExpressionTypes.number,
          tinyExpressionTokens);
      return;
    }
    if (isSetBy(StringSetterParser.class, name, tinyExpressionTokens)) {
      buildDeclared(StringExpressionBuilder.SINGLETON, builder, variable, StringSetterParser.class,
          "\"\"", ExpressionTypes.string, tinyExpressionTokens);
      return;
    }
    if (isSetBy(BooleanSetterParser.class, name, tinyExpressionTokens)) {
      buildDeclared(BooleanBuilder.SINGLETON, builder, variable, BooleanSetterParser.class, "false",
          ExpressionTypes._boolean, tinyExpressionTokens);
      return;
    }
    if (isSetBy(ObjectSetterParser.class, name, tinyExpressionTokens)) {
      builder.append("(Object)(");
      OBJECTS.appendObjectVariableAccess(builder, tinyExpressionTokens, name);
      builder.append(")");
      return;
    }
    ExpressionType written = writtenType(operand, tinyExpressionTokens);
    ExpressionType type = written != null ? written : otherType;
    String quoted = JavaStringLiterals.quote(name);
    if (type == null || type.isObject()) {
      builder.append(VARIABLE_EQUALITY + ".valueOf(calculateContext," + quoted + ")");
      return;
    }
    String constant = type.isNumber() ? "number" : type.isString() ? "string" : "_boolean";
    builder.append(VARIABLE_EQUALITY + ".valueAs(calculateContext," + quoted + "," + EXPRESSION_TYPES
        + "." + constant + ")");
  }

  /** A variable whose declaration sets it: every use evaluates the declaration. */
  private static void buildDeclared(TokenCodeBuilder expressionBuilder, SimpleJavaCodeBuilder builder,
      TypedToken<VariableParser> variable, Class<? extends SetterParser> setter, String empty,
      ExpressionType type, TinyExpressionTokens tinyExpressionTokens) {
    builder.append("(Object)(");
    VariableBuilder.build(expressionBuilder, builder, variable, tinyExpressionTokens, setter, empty,
        (name, absent) -> VariableValueCode.valueAs(name, type, absent), "setAndGet");
    builder.append(")");
  }

  /**
   * The value of a variable whose declaration sets a value of another kind than {@code wanted}, as an
   * {@code Object}; empty without such a declaration. The builder of one kind only knows its own
   * setter, and used to read 0 or an empty text there (#305).
   */
  static Optional<String> valueSetByAnotherKind(Token variable, Class<? extends SetterParser> wanted,
      TinyExpressionTokens tinyExpressionTokens) {
    TypedToken<VariableParser> typed = variable.typed(VariableParser.class);
    String name = typed.getParser().getVariableName(typed);
    if (VariableTypeResolver.resolveFromMethodParameter(variable).isPresent()
        || isSetBy(wanted, name, tinyExpressionTokens)
        || false == (isSetBy(NumberSetterParser.class, name, tinyExpressionTokens)
            || isSetBy(StringSetterParser.class, name, tinyExpressionTokens)
            || isSetBy(BooleanSetterParser.class, name, tinyExpressionTokens)
            || isSetBy(ObjectSetterParser.class, name, tinyExpressionTokens))) {
      return Optional.empty();
    }
    SimpleJavaCodeBuilder builder = new SimpleJavaCodeBuilder();
    builder.setKind(Kind.Main);
    buildVariable(builder, variable, null, tinyExpressionTokens);
    String value = builder.getBuilder(Kind.Main).toString();
    if (setsAlways(name, tinyExpressionTokens)) {
      return Optional.of(value);
    }
    String getter = wanted == NumberSetterParser.class ? "getNumber"
        : wanted == StringSetterParser.class ? "getString" : "getBoolean";
    return Optional.of(VariableValueCode.storedOr(getter, JavaStringLiterals.quote(name), value));
  }

  private static boolean setsAlways(String name, TinyExpressionTokens tinyExpressionTokens) {
    return tinyExpressionTokens.matchedVariableDeclaration(name).stream()
        .flatMap(declaration -> declaration.flatten().stream())
        .noneMatch(token -> token.parser instanceof IfNotExistsParser);
  }

  static boolean isSetBy(Class<? extends Parser> setter, String name,
      TinyExpressionTokens tinyExpressionTokens) {
    for (Token declaration : tinyExpressionTokens.getVariableDeclarationTokens()) {
      TypedToken<NakedVariableParser> declared = declaration.getChildWithParserTyped(NakedVariableParser.class);
      if (declared.getParser().getVariableName(declared.typed(VariableParser.class)).equals(name)
          && declaration.getChildWithParserAsOptional(setter).isPresent()) {
        return true;
      }
    }
    return false;
  }
}
