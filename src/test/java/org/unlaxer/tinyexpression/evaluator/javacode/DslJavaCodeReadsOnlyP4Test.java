package org.unlaxer.tinyexpression.evaluator.javacode;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.unlaxer.StringSource;
import org.unlaxer.Token;
import org.unlaxer.context.ParseContext;
import org.unlaxer.parser.ParseException;
import org.unlaxer.parser.Parser;
import org.unlaxer.tinyexpression.CalculationContext;
import org.unlaxer.tinyexpression.Calculator;
import org.unlaxer.tinyexpression.Source;
import org.unlaxer.tinyexpression.compiler.CompileError;
import org.unlaxer.tinyexpression.loader.model.CalculatorCreatorRegistry;
import org.unlaxer.tinyexpression.p4.P4ParserEngine;
import org.unlaxer.tinyexpression.p4.P4PreferredAstMapper;
import org.unlaxer.tinyexpression.parser.ExpressionType;
import org.unlaxer.tinyexpression.parser.ExpressionTypes;
import org.unlaxer.tinyexpression.parser.FormulaParser;
import org.unlaxer.tinyexpression.parser.TinyExpressionParser;
import org.unlaxer.tinyexpression.parser.javalang.CodeParser.CodeBlock;
import org.unlaxer.tinyexpression.runtime.ExecutionBackend;

/**
 * #300: the DSL Java backends read a formula with the P4 grammar only. What the {@code JAVA_CODE}
 * grammar used to do on the side (give the code blocks, reject a name declared twice) stays the same.
 */
public class DslJavaCodeReadsOnlyP4Test {

  private static final List<ExecutionBackend> DSL = List.of(
      ExecutionBackend.DSL_JAVA_CODE, ExecutionBackend.P4_DSL_JAVA_CODE);
  private static int index;

  @Before
  public void allowCodeBlocks() {
    JavaCodeBlockPolicy.setEnabled(true);
  }

  @After
  public void resetPolicy() {
    JavaCodeBlockPolicy.reset();
  }

  @Test
  public void theTreeGivesTheCodeBlocksTheJavaCodeGrammarGives() throws Exception {
    List<String> formulas = new ArrayList<>(formulaInfo69());
    for (String row : Files.readAllLines(Path.of("src/test/resources/code-block-source.tsv"))) {
      String[] f = row.split("\t", -1);
      if (!row.startsWith("#") && f[2].equals("block")) {
        formulas.add(unescape(f[1]));
      }
    }
    formulas.add("```java:A\nclass A {}\n```\n```java:b.C\npackage b;class C {}\n```\n1+1");
    int compared = 0;
    for (String formula : formulas) {
      List<String> expected = javaCodeGrammarBlocks(formula);
      if (expected == null) {
        continue; // the JAVA_CODE grammar does not read the formula: nothing to keep
      }
      compared++;
      for (P4ParserEngine engine : P4ParserEngine.values()) {
        for (ExpressionType type : List.of(ExpressionTypes._float, ExpressionTypes.string,
            ExpressionTypes._boolean, ExpressionTypes.object)) {
          assertEquals(engine + " " + type + " " + formula, expected,
              P4ParserEngine.with(engine, () -> text(DslJavaCodeCalculator.codeBlocks(
                  P4PreferredAstMapper.parseDetailed(formula.strip(), type)))));
        }
      }
    }
    assertTrue("compared only " + compared, compared >= 10);
  }

  @Test
  public void formulaInfo69AnswersLikeJavaCode() throws Exception {
    for (String formula : formulaInfo69()) {
      for (String value : List.of("12345", "abc", "a1")) {
        Object expected = answer(ExecutionBackend.JAVA_CODE, formula, value);
        for (ExecutionBackend backend : DSL) {
          assertEquals(backend + " " + value, expected, answer(backend, formula, value));
        }
      }
      List<String> blocks = blockClasses(create(ExecutionBackend.JAVA_CODE, formula, ExpressionTypes._float));
      assertEquals(1, blocks.size());
      for (ExecutionBackend backend : DSL) {
        assertEquals(blocks, blockClasses(create(backend, formula, ExpressionTypes._float)));
      }
      JavaCodeBlockPolicy.setEnabled(false);
      for (ExecutionBackend backend : DSL) {
        CompileError denied = assertThrows(CompileError.class,
            () -> create(backend, formula, ExpressionTypes._float));
        assertTrue(denied.getMessage(), denied.getMessage().contains("JavaCodeBlockPolicy"));
      }
      JavaCodeBlockPolicy.setEnabled(true);
    }
  }

  @Test
  public void aCodeBlockAndAFormulaOnlyP4ReadsWorkTogether() {
    String formula = "```java:org.unlaxer.test.Only300\npackage org.unlaxer.test;\n"
        + "public class Only300 { public String hi(org.unlaxer.tinyexpression.CalculationContext c,"
        + " String s) { return s + \"!\"; } }\n```\n"
        + "if($vip){external returning as string org.unlaxer.test.Only300#hi($name + 'x')}else{$name + 'y'}";
    for (ExecutionBackend backend : DSL) {
      CalculationContext context = CalculationContext.newConcurrentContext();
      context.set("vip", true);
      context.set("name", "n");
      assertEquals("nx!", run(create(backend, formula, ExpressionTypes.string), context));
      context.set("vip", false);
      assertEquals("ny", run(create(backend, formula, ExpressionTypes.string), context));
    }
  }

  @Test
  public void bothOperandsOfANumberComparisonAreNumbers() {
    String[][] cases = {
        {"if($vip){$price > 0}else{false}", "true"},
        {"$price + 1 == 6", "true"},
        {"if($vip){sqrt($two) == 1.4142135}else{false}", "true"},
        {"if($vip){if($vip){$price}else{$two} >= 5}else{false}", "true"},
        {"if($vip){not($price < $two) & $vip}else{false}", "true"},
        {"if($vip){$price < $missing}else{true}", "false"},
    };
    for (String[] c : cases) {
      assertSame(ExpressionTypes._boolean, c[0], c[1]);
    }
    assertSame(ExpressionTypes.string, "if($price > $two){$name}else{'none'}", "n");
  }

  @Test
  public void aComputedValueInAStringPlaceIsItsText() {
    assertSame(ExpressionTypes._boolean, "'2.0' == if(true){2}else{3}", "true");
    assertSame(ExpressionTypes._float, "if('n' == if($vip){$name}else{'y'}){1}else{0}", "1.0");
    assertSame(ExpressionTypes._float, "$price as object", "5.0");
  }

  @Test
  public void aNameDeclaredTwiceIsStillRejected() {
    for (ExecutionBackend backend : DSL) {
      for (String formula : List.of(
          "var $x as number set if not exists 1;var $x as number set if not exists 2;$x+0",
          "var $x as number set 1;var $x as string set 'a';$x+0",
          "call f()\nfloat f(){1}\nfloat f(){2}",
          "import a.B#c as d;import a.B#e as d;1+1")) {
        assertThrows(backend + " " + formula, CompileError.class,
            () -> create(backend, formula, ExpressionTypes._float));
      }
    }
  }

  @Test
  public void anUnreadableFormulaIsAParseException() {
    for (ExecutionBackend backend : DSL) {
      for (String formula : List.of("1+1/s", "if($a", "")) {
        ParseException failure = assertThrows(ParseException.class,
            () -> create(backend, formula, ExpressionTypes._float));
        assertEquals("failed to parse:" + formula, failure.getMessage());
      }
    }
  }

  @Test
  public void aCalculatorFromAFormulaSaysSoWithoutAToken() {
    for (ExecutionBackend backend : DSL) {
      Calculator calculator = create(backend, "1+1", ExpressionTypes._float);
      assertEquals(Calculator.CreatedFrom.formula, calculator.createdFrom());
      assertNull(((DslJavaCodeCalculator) calculator).rootToken);
      Calculator restored = CalculatorCreatorRegistry.forBackend(backend).create(new Source("1+1"),
          calculator.javaCode(), ((DslJavaCodeCalculator) calculator).classNameWithHash(),
          new SpecifiedExpressionTypes(ExpressionTypes._float, ExpressionTypes._float),
          calculator.byteCode(), calculator.byteCodeHash(), List.of(), loader());
      assertEquals(Calculator.CreatedFrom.byteCode, restored.createdFrom());
      assertEquals(2f, restored.apply(CalculationContext.newConcurrentContext()));
    }
  }

  /** The DSL backends and the AST evaluator give {@code expected}. */
  private static void assertSame(ExpressionType type, String formula, String expected) {
    for (ExecutionBackend backend : List.of(ExecutionBackend.P4_AST_EVALUATOR,
        ExecutionBackend.DSL_JAVA_CODE, ExecutionBackend.P4_DSL_JAVA_CODE)) {
      CalculationContext context = CalculationContext.newConcurrentContext();
      context.set("vip", true);
      context.set("price", 5f);
      context.set("two", 2f);
      context.set("name", "n");
      assertEquals(backend + " " + formula, expected,
          String.valueOf(create(backend, formula, type).apply(context)));
    }
  }

  private static Calculator create(ExecutionBackend backend, String formula, ExpressionType type) {
    return CalculatorCreatorRegistry.forBackend(backend).create(new Source(formula),
        "OnlyP4_" + index++, new SpecifiedExpressionTypes(type, ExpressionTypes._float), loader());
  }

  private static ClassLoader loader() {
    return Thread.currentThread().getContextClassLoader();
  }

  private static Object run(Calculator calculator, CalculationContext context) {
    calculator.before(context);
    return calculator.apply(context);
  }

  private static Object answer(ExecutionBackend backend, String formula, String value) {
    CalculationContext context = CalculationContext.newConcurrentContext();
    context.set("input", value);
    context.set("inputName", value);
    return run(create(backend, formula, ExpressionTypes._float), context);
  }

  private static List<String> blockClasses(Calculator calculator) {
    return calculator.instanceAndByteCodeList().stream()
        .map(block -> block.instance().getClass().getName()).toList();
  }

  private static List<String> text(List<CodeBlock> blocks) {
    return blocks.stream().map(block -> block.schemeAndIdentifier.scheme + ":"
        + block.schemeAndIdentifier.idenitifier + "\n" + block.code).toList();
  }

  /** Null when the grammar does not read the formula. */
  private static List<String> javaCodeGrammarBlocks(String formula) {
    try (ParseContext context = new ParseContext(StringSource.createRootSource(formula))) {
      var parsed = Parser.get(FormulaParser.class).parse(context);
      if (!parsed.isSucceeded()) {
        return null;
      }
      Token root = OperatorOperandTreeCreator.SINGLETON.apply(
          VariableTypeResolver.resolveVariableType(parsed.getRootToken(true)));
      return text(TinyExpressionParser.extractCodeBlocksAsModel(root));
    } catch (Exception unreadable) {
      return null;
    }
  }

  /** The escapes of code-block-source.tsv, as in CodeBlockSourceTest. */
  private static String unescape(String text) {
    StringBuilder out = new StringBuilder();
    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      out.append(c != '\\' ? c : switch (text.charAt(++i)) {
        case 'n' -> '\n';
        case 'r' -> '\r';
        case 't' -> '\t';
        default -> '\\';
      });
    }
    return out.toString();
  }

  /** The two formulas with a Java code block, from the block to the end of the part. */
  private static List<String> formulaInfo69() throws Exception {
    String text = Files.readString(Path.of("src/test/resources/formulaInfo-test/69/formulaInfo.txt"));
    List<String> formulas = new ArrayList<>();
    for (String part : text.split("---END_OF_PART---")) {
      int start = part.indexOf("```java:");
      if (start >= 0) {
        formulas.add(part.substring(start));
      }
    }
    assertEquals(2, formulas.size());
    return formulas;
  }
}
