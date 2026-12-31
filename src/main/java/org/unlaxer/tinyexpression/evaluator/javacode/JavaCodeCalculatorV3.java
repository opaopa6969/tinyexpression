package org.unlaxer.tinyexpression.evaluator.javacode;

import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.function.UnaryOperator;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.unlaxer.Name;
import org.unlaxer.Token;
import org.unlaxer.tinyexpression.compiler.ClassAndByteCode;
import org.unlaxer.tinyexpression.compiler.ClassName;
import org.unlaxer.tinyexpression.compiler.CompileContext;
import org.unlaxer.tinyexpression.compiler.CompileError;
import org.unlaxer.tinyexpression.compiler.InstanceAndByteCode;
import org.unlaxer.tinyexpression.compiler.JavaFileManagerContext;
import org.unlaxer.listener.TransactionListener;
import org.unlaxer.parser.ParseException;
import org.unlaxer.parser.Parser;
import org.unlaxer.parser.elementary.SchemeAndIdentifier;
import org.unlaxer.tinyexpression.CalculationContext;
import org.unlaxer.tinyexpression.Calculator;
import org.unlaxer.tinyexpression.PreConstructedCalculator;
import org.unlaxer.tinyexpression.Source;
import org.unlaxer.tinyexpression.TokenBaseCalculator;
import org.unlaxer.tinyexpression.TokenBaseOperator;
import org.unlaxer.tinyexpression.parser.FormulaParser;
import org.unlaxer.tinyexpression.parser.javalang.CodeParser.CodeBlock;
import org.unlaxer.tinyexpression.parser.javalang.VariableDeclarationParser;
import org.unlaxer.util.Try;
import org.unlaxer.util.digest.MD5;

//import sun.misc.Unsafe;

public class JavaCodeCalculatorV3 extends PreConstructedCalculator
    implements GeneralJavaClassCreator, TokenBaseCalculator {

  public final String className;
  public final String javaCode;
  public final String classNameWithHash;

  public final byte[] byteCode;
  final String formulaHash;
  final String byteCodeHash;
  final List<Calculator> dependsOns;
  Optional<Calculator> dependsOnBy;
  final List<InstanceAndByteCode> instanceAndByteCodeList;

  TokenBaseOperator<CalculationContext> operator;

  final Source source;

  // constructors for source code

  public JavaCodeCalculatorV3(Name name, Source source , SpecifiedExpressionTypes specifiedExpressionTypes) throws CompileError {
    this(name, source, specifiedExpressionTypes ,  (Path) null);
  }

  public JavaCodeCalculatorV3(Name name, Source source, SpecifiedExpressionTypes specifiedExpressionTypes ,
      Path outputRootDirectory) throws CompileError {
    this(name, source, specifiedExpressionTypes , Thread.currentThread().getContextClassLoader(), outputRootDirectory, true,
        new JavaFileManagerContext());
  }

  public JavaCodeCalculatorV3(Name name, Source source, SpecifiedExpressionTypes specifiedExpressionTypes ,
      ClassLoader classLoader) throws CompileError {
    this(name, source, specifiedExpressionTypes , classLoader, null, true, new JavaFileManagerContext());
  }

  public JavaCodeCalculatorV3(Name name, Source source  ,
      SpecifiedExpressionTypes specifiedExpressionTypes ,
      ClassLoader classLoader, Path outputRootDirectory,
      boolean randomize, JavaFileManagerContext javaFileManagerContext) throws CompileError {
    this(source, name.getName() + "_CalculatorClass" + (randomize ? Math.abs(new Random().nextLong()) : ""),
        specifiedExpressionTypes , classLoader, outputRootDirectory, javaFileManagerContext);
  }

  public JavaCodeCalculatorV3(Source source, String className,
      SpecifiedExpressionTypes specifiedExpressionTypes ,
      ClassLoader classLoader) throws CompileError {
    this(source, className, specifiedExpressionTypes, classLoader, null, new JavaFileManagerContext());
  }

  /**
   * from formula
   * @param source
   * @param className
   * @param specifiedExpressionTypes
   * @param classLoader
   * @param outputRootDirectory
   * @param javaFileManagerContext
   * @throws CompileError
   */
  public JavaCodeCalculatorV3(Source source, String className,
      SpecifiedExpressionTypes specifiedExpressionTypes ,
      ClassLoader classLoader,
      @Nullable Path outputRootDirectory,
      JavaFileManagerContext javaFileManagerContext) throws CompileError {
    this(source, className, specifiedExpressionTypes, classLoader, outputRootDirectory,
        javaFileManagerContext, true);
  }

  /**
   * @param readsJavaCodeGrammar whether the formula is read with the {@code JAVA_CODE} grammar
   *     ({@link #rootToken}). A subclass that reads the formula in its own way passes false and
   *     overrides {@link #program} (#300).
   */
  @SuppressWarnings("unchecked")
  JavaCodeCalculatorV3(Source source, String className,
      SpecifiedExpressionTypes specifiedExpressionTypes ,
      ClassLoader classLoader,
      @Nullable Path outputRootDirectory,
      JavaFileManagerContext javaFileManagerContext,
      boolean readsJavaCodeGrammar) throws CompileError {
    super(source.source() , className, specifiedExpressionTypes ,  readsJavaCodeGrammar);

    this.source = source;

    dependsOnBy = Optional.empty();
    dependsOns = new ArrayList<>();

    try {

      this.className = className;
      formulaHash = MD5.toHex(formula);

      Program program = program(source, specifiedExpressionTypes);

      rejectUncompiledRustBlocks(program.codeBlocks());
      try (CompileContext compileContext = new CompileContext(classLoader, javaFileManagerContext)) {
        instanceAndByteCodeList = createJavaFromCodedBlock(program.codeBlocks(), compileContext);

        // ここでJavaCodesをあらかじめ先にコンパイルを行う。これもhashをつけなければならない。
        // ハッシュをつけるのでsideEffectのimport部分や直接クラス名を指定しているところをhash付きに置き換えてcreateJavaClassで
        // 生成を行分ければならない。これは難しいのでpackage xxx.v1のようにpackage名でversion管理を行う

        classNameWithHash = className + "_" + formulaHash;
        javaCode = program.javaClass().apply(classNameWithHash);

        ClassName classNameObject = new ClassName(classNameWithHash);


        if (outputRootDirectory != null) {
          try (BufferedWriter newBufferedWriter = Files
              .newBufferedWriter(outputRootDirectory.resolve(classNameWithHash + ".java"))) {
            newBufferedWriter.write(javaCode);
          } catch (IOException e1) {
            e1.printStackTrace();
          }
        }

        Try<ClassAndByteCode> classOrError = compileContext.compile(classNameObject,javaCode);
        classOrError.throwIfMatch();

        ClassAndByteCode classAndByteCode = classOrError.get();
        operator = (TokenBaseOperator<CalculationContext>) classAndByteCode.clazz.getDeclaredConstructor().newInstance();

        byteCode = classAndByteCode.bytes;
        byteCodeHash = MD5.toHex(byteCode);
      }
    } catch (CompileError e) {
      throw e;
    } catch (UnreadableFormulaException e) {
      throw new ParseException(e.getMessage(), e.getCause());
    } catch (Throwable e) {
      throw new CompileError(e);
    }
  }

  /** What a calculator compiles: the code blocks of the formula, then its class by class name. */
  record Program(List<CodeBlock> codeBlocks, UnaryOperator<String> javaClass) {}

  /** {@link #program} could not read the formula; callers of the constructor get a ParseException. */
  static final class UnreadableFormulaException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    UnreadableFormulaException(String formula, Throwable cause) {
      super("failed to parse:" + formula, cause);
    }

    /** The formula has the shape of one, but does not fit the user's types (#292). */
    UnreadableFormulaException(ParseException wrongType) {
      super(wrongType.getMessage(), wrongType);
    }
  }

  /** Called once, by the constructor: a subclass must not rely on its own field initializers. */
  Program program(Source source, SpecifiedExpressionTypes specifiedExpressionTypes) {
    TinyExpressionTokens tokens = new TinyExpressionTokens(rootToken, specifiedExpressionTypes);
    return new Program(tokens.codeBlocks,
        name -> createJavaClass(name, tokens, specifiedExpressionTypes));
  }

  /**
   * from bytecode
   * @param source
   * @param javaCode
   * @param className
   * @param specifiedExpressionTypes
   * @param byteCode
   * @param byteCodeHash
   * @param classNameAndByteCodeList
   * @param classLoader
   */
  @SuppressWarnings("unchecked")
  public JavaCodeCalculatorV3(Source source, String javaCode, String className,
      SpecifiedExpressionTypes specifiedExpressionTypes,
      byte[] byteCode, String byteCodeHash, List<ClassNameAndByteCode> classNameAndByteCodeList,
      ClassLoader classLoader) {
    super(source.source(), className, specifiedExpressionTypes , false);
    this.source = source;
    this.className = className;
    this.classNameWithHash = null;
    this.javaCode = javaCode;
    this.byteCode = byteCode;
    this.byteCodeHash = byteCodeHash;

    dependsOnBy = Optional.empty();
    dependsOns = new ArrayList<>();

    instanceAndByteCodeList = classNameAndByteCodeList.stream()
      .map(classNameAndByteCode->{
        Object newInstance = newInstance(classNameAndByteCode.className(), classNameAndByteCode.byteCode(), classLoader);
        return new InstanceAndByteCode(newInstance, classNameAndByteCode.byteCode());
      }).toList();


    formulaHash = MD5.toHex(formula);

    Class<TokenBaseOperator<CalculationContext>> calculatorClass = null;

    try {
      calculatorClass = (Class<TokenBaseOperator<CalculationContext>>) loadClass(className, byteCode, classLoader);
      operator = (TokenBaseOperator<CalculationContext>) calculatorClass.getDeclaredConstructor()
          .newInstance();

    } catch (InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException
        | NoSuchMethodException | SecurityException | NoClassDefFoundError e) {

      throw new RuntimeException(e);
    }
  }

//  /**
//   * from bytecode
//   * @param formula
//   * @param javaCode
//   * @param className
//   * @param specifiedExpressionTypes
//   * @param byteCode
//   * @param byteCodeHash
//   * @param calculatorClass
//   * @param classNameAndByteCodeList
//   * @param classLoader
//   */
//  public JavaCodeCalculatorV3(String formula, String javaCode, String className,
//      SpecifiedExpressionTypes specifiedExpressionTypes,
//      byte[] byteCode, String byteCodeHash, Class<TokenBaseOperator<CalculationContext>> calculatorClass,
//      List<ClassNameAndByteCode> classNameAndByteCodeList,
//      ClassLoader classLoader) {
//    super(formula, className, specifiedExpressionTypes ,  false);
//    this.className = className;
//    this.javaCode = javaCode;
//    this.byteCode = byteCode;
//    this.byteCodeHash = byteCodeHash;
//    this.classNameWithHash = "";
//
//    formulaHash = MD5.toHex(formula);
//
//    dependsOnBy = Optional.empty();
//    dependsOns = new ArrayList<>();
//
//    instanceAndByteCodeList = classNameAndByteCodeList.stream()
//        .map(classNameAndByteCode->{
//          Object newInstance = newInstance(classNameAndByteCode.className(), classNameAndByteCode.byteCode(), classLoader);
//          return new InstanceAndByteCode(newInstance, classNameAndByteCode.byteCode());
//        }).toList();
//
//    try {
//      operator = (TokenBaseOperator<CalculationContext>) calculatorClass.getDeclaredConstructor()
//          .newInstance();
//    } catch (InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException
//        | NoSuchMethodException | SecurityException e) {
//      throw new RuntimeException(e);
//    }
//  }

  static Class<?> loadClass(String className , byte[] byteCode , ClassLoader classLoader){
    Class<?> clazz;
    try {
      try {
        clazz = classLoader.loadClass(className);

      } catch (ClassNotFoundException e) {

        try {
          clazz = defineClass(classLoader, className, byteCode);
        } catch (Throwable e2) {
          try {
            clazz = defineClass(null, className, byteCode);
          } catch (Throwable e3) {
            clazz = defineClass(null, null, byteCode);
          }
        }
      }
    } catch (IllegalArgumentException | SecurityException | NoClassDefFoundError e) {

      throw new RuntimeException(e);
    }
    return clazz;
  }


  static Object newInstance(String classNmae , byte[] byteCode , ClassLoader classLoader){
    try {
      Class<?> loadClass = loadClass(classNmae, byteCode, classLoader);
      return loadClass.getDeclaredConstructor().newInstance();
    }catch (Exception e) {
      throw new RuntimeException(e);
    }

  }


  private static void rejectUncompiledRustBlocks(List<CodeBlock> codeBlocks) {
    // Rust bindings require the explicit native AOT path; never ignore them or
    // treat Java's global permission as permission to compile Rust.
    if (codeBlocks.stream().anyMatch(cb -> "rust".equalsIgnoreCase(cb.schemeAndIdentifier.scheme))) {
      throw new UnsupportedOperationException("CB005: Rust code blocks require an explicit AOT build");
    }
  }

  static List<InstanceAndByteCode> createJavaFromCodedBlock(List<CodeBlock> codeBlocks, CompileContext compileContext) {

    rejectUncompiledRustBlocks(codeBlocks);

    // Opt-in check: if JavaCodeBlockPolicy disables code block execution and the formula
    // contains at least one Java code block, reject with a diagnostic error so callers
    // are aware that part of their formula is not being evaluated.
    if (!JavaCodeBlockPolicy.isEnabled()) {
      List<String> javaBlockNames = codeBlocks.stream()
          .filter(cb -> "java".equalsIgnoreCase(cb.schemeAndIdentifier.scheme))
          .map(cb -> cb.schemeAndIdentifier.idenitifier)
          .toList();
      if (!javaBlockNames.isEmpty()) {
        throw new org.unlaxer.tinyexpression.compiler.CompileError(
            "Java code block execution is disabled (JavaCodeBlockPolicy). "
                + "Formula contains Java code block(s): " + javaBlockNames
                + ". Call JavaCodeBlockPolicy.setEnabled(true) to opt in.");
      }
      return new ArrayList<>();
    }

    List<InstanceAndByteCode> instanceAndByteCodeList = new ArrayList<>();
    for (CodeBlock codeBlock : codeBlocks) {
      String code = codeBlock.code;
      SchemeAndIdentifier schemeAndIdentifier = codeBlock.schemeAndIdentifier;
      if(false ==schemeAndIdentifier.scheme.equalsIgnoreCase("java")){
        continue;
      }
      ClassName className = new ClassName(codeBlock.schemeAndIdentifier.idenitifier);

      Try<ClassAndByteCode> clazzOrError = compileContext.compile(className, code, true);
      clazzOrError.throwIfMatch();
      Class<?> clazz = clazzOrError.get().clazz;

      Object newInstance;
      try {
        newInstance = clazz.getDeclaredConstructor().newInstance();
        instanceAndByteCodeList.add(new InstanceAndByteCode(newInstance,clazzOrError.get().bytes));
      } catch (InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException
          | NoSuchMethodException | SecurityException e) {
        throw new CompileError(e);
      }
    }
    return instanceAndByteCodeList;
  }

  @SuppressWarnings("rawtypes")
  public static Class defineClass(@NotNull String className, @NotNull byte[] bytes) {
    return defineClass(Thread.currentThread().getContextClassLoader(), className, bytes);
  }

  static boolean loaded(ClassLoader classLoader, String className) {
    try {
      classLoader.loadClass(className);
      return true;
    } catch (ClassNotFoundException e) {
      return false;
    }
  }

  @Override
  public Parser getParser() {
    return Parser.get(FormulaParser.class);
  }

  @Override
  public TokenBaseOperator<CalculationContext> getCalculatorOperator() {
    return operator;
  }

  @Override
  public UnaryOperator<Token> tokenReduer() {
    return OperatorOperandTreeCreator.SINGLETON;
  }

  @Override
  public String javaCode() {
    return javaCode;
  }

  @Override
  public byte[] byteCode() {
    return byteCode;
  }

  @Override
  public Object evaluate(CalculationContext context, Token token) {
    return getCalculatorOperator().evaluate(context, token);
  }

  @Override
  public String formulaHash() {
    return formulaHash;
  }

  @Override
  public String byteCodeHash() {
    return byteCodeHash;
  }

  @Override
  public String className() {
    return className;
  }

  @Override
  public String classNameWithHash() {
    return classNameWithHash;
  }

  @Override
  public Collection<TransactionListener> transactionListeners() {
    return Set.of(Parser.get(VariableDeclarationParser.class));
  }

  @SuppressWarnings("rawtypes")
  public static Class defineClass(ClassLoader classLoader, String className, byte[] byteCode) {
    Method defineClassMethod;
    try {
      defineClassMethod = ClassLoader.class.getDeclaredMethod("defineClass", String.class, byte[].class, int.class,
          int.class);
      defineClassMethod.setAccessible(true);

      return (Class) defineClassMethod.invoke(classLoader, className, byteCode, 0, byteCode.length);
    } catch (NoSuchMethodException | SecurityException | IllegalAccessException | IllegalArgumentException
        | InvocationTargetException e) {
      throw new RuntimeException(e);
    }
  }

  @SuppressWarnings("rawtypes")
  public static Class defineClassWithMethodHandle(ClassLoader classLoader, String className, byte[] byteCode) {

    try {
      MethodHandles.Lookup lookup = MethodHandles.lookup();
      MethodType methodType = MethodType.methodType(Class.class, String.class, byte[].class, int.class,
          int.class);
      MethodHandle virtual = lookup.findVirtual(ClassLoader.class, "defineClass", methodType);
      return (Class) virtual.invokeExact(classLoader, className, byteCode, 0, byteCode.length);
    } catch (Throwable e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public String returningTypeAsString() {
    return resultType().javaTypeAsString();
  }

  @Override
  public List<Calculator> dependsOns() {
    return dependsOns;
  }

  @Override
  public Optional<Calculator> dependsOnBy() {
    return dependsOnBy;
  }

  @Override
  public void setDependsOnBy(Calculator calculator) {
    dependsOnBy = Optional.of(calculator);
  }

  @Override
  public void before(CalculationContext calculationContext) {
    instanceAndByteCodeList.stream().forEach(x -> calculationContext.set(x.instance()));
  }

  @Override
  public void after(CalculationContext calculationContext) {
  }

  @Override
  public List<InstanceAndByteCode> instanceAndByteCodeList() {
    return instanceAndByteCodeList;
  }

  @Override
  public InstanceKind instanceKind() {
    return source().formulaInfo().isPresent() ?
      InstanceKind.fromFormulaInfo :
      InstanceKind.fromSource;
  }

  @Override
  public Source source() {
    return source;
  }
}
