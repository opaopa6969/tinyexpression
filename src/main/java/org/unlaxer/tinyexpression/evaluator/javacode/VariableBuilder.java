package org.unlaxer.tinyexpression.evaluator.javacode;

import java.util.List;
import java.util.Optional;

import org.unlaxer.Token;
import org.unlaxer.TokenPredicators;
import org.unlaxer.TypedToken;
import org.unlaxer.tinyexpression.parser.ExpressionInterface;
import org.unlaxer.tinyexpression.parser.ExpressionType;
import org.unlaxer.tinyexpression.parser.IfNotExistsParser;
import org.unlaxer.tinyexpression.parser.NakedVariableParser;
import org.unlaxer.tinyexpression.parser.SetterParser;
import org.unlaxer.tinyexpression.parser.VariableParser;

public class VariableBuilder {

   /** 変数の値を取り出すコード。{@code absent} は、値が渡されていないときの式（{@link VariableValueCode}）。 */
   @FunctionalInterface
   interface Access {
     String code(String quotedName, String absent);
   }

   /** {@code $a as number} のように、変数そのものに型が書いてあるか。 */
   static boolean isTypeWritten(Token variable) {
     TypedToken<VariableParser> typed = variable.typed(VariableParser.class);
     String name = typed.getParser().getVariableName(typed);
     return false == variable.getToken().map(String::strip).orElse("").equals("$" + name);
   }

   public static void build(TokenCodeBuilder parentBuilder , SimpleJavaCodeBuilder builder,
       TypedToken<VariableParser> token ,
       TinyExpressionTokens tinyExpressionTokens , Class<? extends SetterParser> setterParserClass,
       String defaultValue , Access access , String setAndGetMethod) {
     
     VariableParser variableParser = token.getParser();
     
     List<Token> variableDeclarationsTokens = tinyExpressionTokens.getVariableDeclarationTokens();
     

     String variableName = variableParser.getVariableName(token);

     Optional<ExpressionType> methodParameterType = VariableTypeResolver.resolveFromMethodParameter(token);
     if (methodParameterType.isPresent()) {
       builder.append(variableName);
       return;
     }
     
     String quotedName = JavaStringLiterals.quote(variableName);
     boolean isMatch =false;
     for (Token declarationTtoken : variableDeclarationsTokens) {
       TypedToken<? extends VariableParser> nakedVariableToken = 
           declarationTtoken.getChildWithParserTyped(NakedVariableParser.class);
       VariableParser variabvleParser = nakedVariableToken.getParser(VariableParser.class);
       
       String _variableName = variabvleParser.getVariableName(nakedVariableToken);
       
       if(_variableName.equals(variableName)) {
         Optional<Token> setterToken = declarationTtoken.getChildWithParserAsOptional(setterParserClass);
         if(setterToken.isEmpty()) {
           continue;
         }
         Token _setterToken = setterToken.get();
         Token expression = _setterToken.getChild(TokenPredicators.parserImplements(ExpressionInterface.class));
         Optional<Token> ifNotExists = _setterToken.getChildWithParserAsOptional(IfNotExistsParser.class);
         
         SimpleJavaCodeBuilder simpleJavaCodeBuilder = new SimpleJavaCodeBuilder();
         parentBuilder.build(simpleJavaCodeBuilder, expression, tinyExpressionTokens);
         String expseeionString = simpleJavaCodeBuilder.builder.toString();
//     String expseeionString = expression.getToken().orElseThrow();
         
         
         
         if(ifNotExists.isPresent()) {
           
           builder.append(access.code(quotedName, expseeionString));
         }else {
           builder.append("calculateContext."+setAndGetMethod+"(").w(variableName).append(","+expseeionString+")");
         }
         isMatch = true;
         break;
       }
     }
     if(false == isMatch) {
       builder.append(access.code(quotedName, defaultValue));
     }
   }

 }
