package org.unlaxer.tinyexpression.evaluator.javacode;

import java.util.function.Function;
import java.util.function.Supplier;

import org.unlaxer.Token;
import org.unlaxer.tinyexpression.parser.SideEffectExpressionParser;
import org.unlaxer.tinyexpression.parser.SideEffectExpressionParser.MethodAndParameters;

public class SideEffectExpressionBuilder implements TokenCodeBuilder {

  
  public static SideEffectExpressionBuilder SINGLETON = new SideEffectExpressionBuilder();

  @Override
  public void build(SimpleJavaCodeBuilder builder, Token token , 
      TinyExpressionTokens tinyExpressionTokens) {
    
    MethodAndParameters methodAndParameters = 
        SideEffectExpressionParser.extract(token , tinyExpressionTokens);
    
    String methodName = methodAndParameters.classNameAndIdentifier.getIdentifier();
    String className = 
        tinyExpressionTokens.resolveJavaClass(
            methodAndParameters.classNameAndIdentifier.getClassName()
        );
    
        
    // calculateContext.getObject(WhiteListSetter.class)
    //   .map(_function->_function.setWhiteList(calculateContext, 1.0f)).orElseThrow(...)
    // 1 つの式として、いまの書き込み先に書く。Optional を変数にして別の置き場（Kind.Function）に宣言すると、
    // 文字列の if・match の条件や、メソッドの本体に書いた external の宣言が失われる（#303）。
    builder
      .append("calculateContext.getObject(")
      .append(className)
      .append(".class).map(_function->_function.")
      .append(methodName)
      .append("(calculateContext , ");
    
    ParametersBuilder.buildParameter(builder, methodAndParameters , 
        tinyExpressionTokens);
    
    builder
      .append(")).orElseThrow(()->new org.unlaxer.tinyexpression.CalculationException(\"class not found in CalculationContext. please set :"+className+"\"))");
    // 1st implementation : first parameter is default returning value
    // 2nd implementation : "returning as type default xxx". xxx is default returning value
    //　　　　　　　　　　　　　　　　 : if returning clause is not exists , then first parameter is default returning value
    // 3rd implementation : orElseThrow! comment out returning default
    
//    Token returningToken = methodAndParameters.returningToken;
//    Parser parser = returningToken.parser;
////    TokenPrinter.output(returningToken, System.out);
//    if(parser instanceof NumberExpression) {
//      NumberExpressionBuilder.SINGLETON.build(builder, returningToken , tinyExpressionTokens);
//    }else if(parser instanceof StringExpression){
//      StringExpressionBuilder.SINGLETON.build(builder, returningToken , tinyExpressionTokens);
//    }else {
//      BooleanExpressionBuilder.SINGLETON.build(builder, returningToken , tinyExpressionTokens);
//    }
//    
//    builder
//      .append(")");
//      ;
    
  }

  static Supplier<Float> sampleSupplier = ()->{System.out.println("");return 10.0f;};
  static Function<Float,Float> sampleFunction= (x)->{x++;return x;};

}