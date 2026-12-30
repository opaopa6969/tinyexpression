package org.unlaxer.tinyexpression.evaluator.javacode;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.unlaxer.Token;
import org.unlaxer.TypedToken;
import org.unlaxer.tinyexpression.parser.ArgumentsParser;
import org.unlaxer.tinyexpression.parser.BooleanVariableMethodParameterParser;
import org.unlaxer.tinyexpression.parser.MethodInvocationParser;
import org.unlaxer.tinyexpression.parser.NakedVariableParser;
import org.unlaxer.tinyexpression.parser.NumberVariableMethodParameterParser;
import org.unlaxer.tinyexpression.parser.ObjectVariableMethodParameterParser;
import org.unlaxer.tinyexpression.parser.StringVariableMethodParameterParser;
import org.unlaxer.tinyexpression.parser.VariableParser;

public class MethodInvocationBuilder implements TokenCodeBuilder{
  
  public static final MethodInvocationBuilder SINGLETON = new MethodInvocationBuilder();

  @Override
  public void build(SimpleJavaCodeBuilder builder, Token token, 
      TinyExpressionTokens tinyExpressionTokens) {
    
    String methodNameAsString = MethodInvocationParser.getMethodNameAsString(token);
    Optional<Token> parametersClause = MethodInvocationParser.getParametersClause(token);
    List<Token> parameterTokens =
        parametersClause.isEmpty() ? 
        Collections.emptyList():
        ArgumentsParser.parameterTokens(methodNameAsString, parametersClause.get(), tinyExpressionTokens);
    List<Token> declaredParameters = declaredParameters(methodNameAsString, tinyExpressionTokens);
    
    builder
      .append(methodNameAsString)
      .append("(calculateContext");
    
    for (int i = 0; i < parameterTokens.size(); i++) {
      builder.append(i == 0 ? "," : " , ");
      Token argument = parameterTokens.get(i);
      Token parameter = i < declaredParameters.size() ? declaredParameters.get(i) : null;
      if (false == buildUntypedVariable(builder, argument, parameter, tinyExpressionTokens)) {
        ParametersBuilder.buildParameter(builder, List.of(argument), tinyExpressionTokens);
      }
    }
    builder
      .append(")");
     return ;
  }
  
  private static List<Token> declaredParameters(String methodName, TinyExpressionTokens tinyExpressionTokens) {
    return tinyExpressionTokens.getMethodToken(methodName).stream()
        .flatMap(method -> method.flatten().stream())
        .filter(token -> token.parser instanceof NumberVariableMethodParameterParser
            || token.parser instanceof StringVariableMethodParameterParser
            || token.parser instanceof BooleanVariableMethodParameterParser
            || token.parser instanceof ObjectVariableMethodParameterParser)
        .toList();
  }

  /**
   * Writes a bare variable without a type of its own as the parameter reads it. It used to be read as
   * a number whatever the parameter is, so a string passed to an {@code object} parameter became 0
   * and two different strings compared equal in the method (#282).
   */
  private static boolean buildUntypedVariable(SimpleJavaCodeBuilder builder, Token argument, Token parameter,
      TinyExpressionTokens tinyExpressionTokens) {
    if (parameter == null || false == argument.parser instanceof NakedVariableParser
        || VariableTypeResolver.resolveFromMethodParameter(argument).isPresent()) {
      return false;
    }
    TypedToken<VariableParser> variable = argument.typed(VariableParser.class);
    String name = variable.getParser().getVariableName(variable);
    if (tinyExpressionTokens.matchedVariableDeclaration(name).isPresent()) {
      return false;
    }
    String quoted = JavaStringLiterals.quote(name);
    if (parameter.parser instanceof ObjectVariableMethodParameterParser) {
      builder.append("org.unlaxer.tinyexpression.runtime.VariableEquality.valueOf(calculateContext," + quoted + ")");
      return true;
    }
    if (parameter.parser instanceof StringVariableMethodParameterParser) {
      builder.append("calculateContext.getString(" + quoted + ").orElse(\"\")");
      return true;
    }
    if (parameter.parser instanceof BooleanVariableMethodParameterParser) {
      builder.append("calculateContext.getBoolean(" + quoted + ").orElse(false)");
      return true;
    }
    return false;
  }
}
