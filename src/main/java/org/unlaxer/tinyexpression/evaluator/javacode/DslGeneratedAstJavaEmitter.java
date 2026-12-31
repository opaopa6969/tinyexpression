package org.unlaxer.tinyexpression.evaluator.javacode;

import java.util.Optional;

import org.unlaxer.tinyexpression.Source;
import org.unlaxer.tinyexpression.generated.p4.TinyExpressionP4AST;
import org.unlaxer.tinyexpression.p4.P4PreferredAstMapper;

/** Emits Java exclusively from the generated, typed P4 AST. */
final class DslGeneratedAstJavaEmitter {

  record EmittedJava(String javaCode, String mode) {}

  private DslGeneratedAstJavaEmitter() {}

  static Optional<EmittedJava> tryEmit(String className, Source source,
      SpecifiedExpressionTypes specifiedExpressionTypes, ClassLoader classLoader) {
    if (className == null || className.isBlank() || source == null
        || specifiedExpressionTypes == null) {
      return Optional.empty();
    }
    String formula = formulaOf(source);
    if (specifiedExpressionTypes.resultType() == null || formula.isEmpty()) {
      return Optional.empty();
    }
    P4PreferredAstMapper.ParsedAst parsed;
    try {
      parsed = parse(formula, specifiedExpressionTypes);
    } catch (RuntimeException parseFailure) {
      return Optional.empty();
    }
    return emit(className, formula, specifiedExpressionTypes, parsed);
  }

  static String formulaOf(Source source) {
    return source.source() == null ? "" : source.source().strip();
  }

  static P4PreferredAstMapper.ParsedAst parse(String formula, SpecifiedExpressionTypes types) {
    return P4PreferredAstMapper.parseDetailed(formula, types.resultType());
  }

  /** Emits the class from a tree {@link #parse} already read, so that the formula is read once. */
  static Optional<EmittedJava> emit(String className, String formula,
      SpecifiedExpressionTypes specifiedExpressionTypes, P4PreferredAstMapper.ParsedAst parsed) {
    TinyExpressionP4AST ast = parsed.ast();
    if (ast == null) {
      return Optional.empty();
    }

    P4TypedJavaCodeEmitter emitter = new P4TypedJavaCodeEmitter(
        specifiedExpressionTypes, formula, parsed.sourceText());
    String expression = emitter.emitFormula(ast);
    if (expression == null || expression.isBlank()) {
      return Optional.empty();
    }
    return Optional.of(new EmittedJava(
        emitter.buildJavaClass(className, expression), "p4-typed-emitter"));
  }
}
