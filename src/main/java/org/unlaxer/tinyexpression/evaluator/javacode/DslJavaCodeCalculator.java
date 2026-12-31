package org.unlaxer.tinyexpression.evaluator.javacode;

import java.util.List;
import java.util.Optional;

import org.unlaxer.parser.elementary.SchemeAndIdentifier;
import org.unlaxer.parser.ParseException;
import org.unlaxer.tinyexpression.CalculationContext;
import org.unlaxer.tinyexpression.Source;
import org.unlaxer.tinyexpression.codeblock.CodeBlockSource;
import org.unlaxer.tinyexpression.compiler.JavaFileManagerContext;
import org.unlaxer.tinyexpression.p4.P4PreferredAstMapper;
import org.unlaxer.tinyexpression.p4.neutral.TypeNeutralReader;
import org.unlaxer.tinyexpression.types.TypeTable;
import org.unlaxer.tinyexpression.parser.javalang.CodeParser.CodeBlock;

/**
 * Java-code backend driven exclusively by the generated P4 AST emitter.
 * Unsupported syntax fails explicitly instead of switching to the handwritten
 * {@link JavaCodeCalculatorV3} generator.
 *
 * <p>The formula is read once, with the P4 grammar: the code blocks and the emitted class both come
 * from that tree, and the {@code JAVA_CODE} grammar is not involved (#300). So {@link #rootToken} is
 * null, as it is for a calculator restored from bytecode.
 */
public class DslJavaCodeCalculator extends JavaCodeCalculatorV3 {

  /** What the formula reads with a type of the table in effect at construction (#292). */
  private final TypeTable.Inputs typedInputs;
  // No initializers: program() assigns these while the super constructor runs.
  private volatile boolean nativeEmitterUsed;
  private volatile String dslEmitterMode;

  public DslJavaCodeCalculator(Source source, String className,
      SpecifiedExpressionTypes specifiedExpressionTypes, ClassLoader classLoader) {
    super(source, className, specifiedExpressionTypes, classLoader, null,
        new JavaFileManagerContext(), false);
    this.typedInputs = TypeNeutralReader.inputs(source.source());
  }

  public DslJavaCodeCalculator(Source source, String javaCode, String className,
      SpecifiedExpressionTypes specifiedExpressionTypes, byte[] byteCode, String byteCodeHash,
      List<ClassNameAndByteCode> classNameAndByteCodeList, ClassLoader classLoader) {
    super(source, javaCode, className, specifiedExpressionTypes,
        byteCode, byteCodeHash, classNameAndByteCodeList, classLoader);
    this.nativeEmitterUsed = false;
    this.dslEmitterMode = "precompiled-bytecode";
    this.typedInputs = TypeNeutralReader.inputs(source.source());
  }

  @Override
  public Object apply(CalculationContext calculationContext) {
    typedInputs.check(calculationContext);
    return super.apply(calculationContext);
  }

  @Override
  Program program(Source source, SpecifiedExpressionTypes specifiedExpressionTypes) {
    try {
      // Says where a formula does not fit the user's types; the parse below hides the reason.
      TypeNeutralReader.inputs(source.source());
    } catch (ParseException wrongType) {
      throw new UnreadableFormulaException(wrongType);
    }
    String formula = DslGeneratedAstJavaEmitter.formulaOf(source);
    P4PreferredAstMapper.ParsedAst parsed;
    try {
      parsed = DslGeneratedAstJavaEmitter.parse(formula, specifiedExpressionTypes);
    } catch (RuntimeException failure) {
      throw new UnreadableFormulaException(source.source(), failure);
    }
    return new Program(codeBlocks(parsed), className -> emitted(source,
        DslGeneratedAstJavaEmitter.emit(className, formula, specifiedExpressionTypes, parsed)));
  }

  /** The code blocks of the tree, as the {@code JAVA_CODE} grammar would give them. */
  static List<CodeBlock> codeBlocks(P4PreferredAstMapper.ParsedAst parsed) {
    return CodeBlockSource.fromAst(parsed).stream()
        .map(block -> new CodeBlock(
            new SchemeAndIdentifier(block.scheme(), block.identifier()), block.body()))
        .toList();
  }

  /** Emits from the P4 tree; {@code tinyExpressionToken} is not used. */
  @Override
  public String createJavaClass(String className, TinyExpressionTokens tinyExpressionToken,
      SpecifiedExpressionTypes specifiedExpressionTypes) {
    return emitted(source(), DslGeneratedAstJavaEmitter.tryEmit(
        className, source(), specifiedExpressionTypes, null));
  }

  private String emitted(Source source, Optional<DslGeneratedAstJavaEmitter.EmittedJava> emitted) {
    this.nativeEmitterUsed = emitted.isPresent();
    this.dslEmitterMode = emitted.map(DslGeneratedAstJavaEmitter.EmittedJava::mode)
        .orElse("unsupported");
    return emitted.map(DslGeneratedAstJavaEmitter.EmittedJava::javaCode)
        .orElseThrow(() -> new UnsupportedOperationException(
            "Generated DSL Java emitter cannot emit formula: " + source.source()));
  }

  @Override
  public CreatedFrom createdFrom() {
    return "precompiled-bytecode".equals(dslEmitterMode) ? CreatedFrom.byteCode : CreatedFrom.formula;
  }

  public boolean nativeEmitterUsed() {
    return nativeEmitterUsed;
  }

  public String dslEmitterMode() {
    return dslEmitterMode;
  }
}
