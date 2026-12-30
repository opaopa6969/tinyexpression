package org.unlaxer.tinyexpression.p4;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Test;
import org.unlaxer.tinyexpression.CalculationContext;
import org.unlaxer.tinyexpression.Calculator;
import org.unlaxer.tinyexpression.NewlyReadableExternals;
import org.unlaxer.tinyexpression.Source;
import org.unlaxer.tinyexpression.evaluator.javacode.SpecifiedExpressionTypes;
import org.unlaxer.tinyexpression.loader.model.CalculatorCreatorRegistry;
import org.unlaxer.tinyexpression.parser.ExpressionTypes;
import org.unlaxer.tinyexpression.runtime.ExecutionBackend;

/**
 * #290: the formulas of the #284 table that only the type-neutral reading reads
 * ({@code src/test/resources/newly-readable/cases.tsv}, shared with the Rust
 * {@code tests/default_engine.rs}).
 *
 * <ul>
 *   <li>{@code AST_EVALUATOR} and {@code P4_AST_EVALUATOR} read every one of them with the default
 *       engine and answer right; the previous default ({@code ubnfc}) rejects them.</li>
 *   <li>{@code DSL_JAVA_CODE} and {@code P4_DSL_JAVA_CODE} also read the formula with the
 *       {@code JAVA_CODE} grammar before they emit Java from the P4 tree, and their emitter reads
 *       an untyped variable in a comparison inside a boolean branch as a boolean. So they answer
 *       only part of the table; the rest fails, with either engine, as before (#300).</li>
 *   <li>{@code JAVA_CODE} and {@code JAVA_CODE_LEGACY_ASTCREATOR} have a grammar of their own and
 *       do not depend on the engine.</li>
 * </ul>
 *
 * No backend answers wrong: each answers the fixture's value or fails. Which ones fail is pinned in
 * {@link #ANSWERED}, so that a change shows up here (docs/type-neutral-reading.md).
 */
public class NewlyReadableAllBackendsTest {

  /** The backends that read the table with the default engine and answer all of it. */
  static final ExecutionBackend[] AST_BACKENDS = {
      ExecutionBackend.AST_EVALUATOR,
      ExecutionBackend.P4_AST_EVALUATOR,
  };

  /** The cases each backend answers with the default engine; it fails on the others. */
  static final Map<ExecutionBackend, Set<String>> ANSWERED = Map.of(
      ExecutionBackend.DSL_JAVA_CODE,
      Set.of("concat-same", "concat-other", "check-in", "check-out"),
      ExecutionBackend.P4_DSL_JAVA_CODE,
      Set.of("concat-same", "concat-other", "check-in", "check-out"),
      ExecutionBackend.JAVA_CODE,
      Set.of("concat-same", "concat-other", "range-in", "range-out", "range-not-vip", "check-in",
          "check-out"),
      ExecutionBackend.JAVA_CODE_LEGACY_ASTCREATOR,
      Set.of("concat-same", "concat-other", "range-in", "range-out", "range-not-vip", "check-in",
          "check-out"));

  record Case(String id, String formula, ExpressionTypes resultType, String variables,
      String expected) {}

  static List<Case> cases() throws IOException {
    List<Case> cases = new ArrayList<>();
    try (InputStream in = NewlyReadableAllBackendsTest.class
        .getResourceAsStream("/newly-readable/cases.tsv")) {
      String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
      for (String line : text.split("\n")) {
        if (line.isEmpty() || line.startsWith("#")) {
          continue;
        }
        String[] f = line.split("\t", -1);
        cases.add(new Case(f[0], f[1], ExpressionTypes.valueOf("_" + f[2]), f[3], f[4]));
      }
    }
    return cases;
  }

  static void apply(CalculationContext context, String variables) {
    if (variables.equals("-")) {
      return;
    }
    for (String entry : variables.split(",")) {
      int colon = entry.indexOf(':');
      int equals = entry.indexOf('=');
      String name = entry.substring(0, colon);
      String kind = entry.substring(colon + 1, equals);
      String value = entry.substring(equals + 1);
      switch (kind) {
        case "number" -> context.set(name, Float.parseFloat(value));
        case "string" -> context.set(name, value);
        case "boolean" -> context.set(name, Boolean.parseBoolean(value));
        default -> throw new IllegalArgumentException("unknown kind " + kind + " in " + entry);
      }
    }
  }

  private static int index;

  /** The answer as the fixture writes it, or the failure. */
  static String answer(ExecutionBackend backend, P4ParserEngine engine, Case c) {
    SpecifiedExpressionTypes types = new SpecifiedExpressionTypes(c.resultType(), ExpressionTypes._float);
    try {
      Calculator calculator = CalculatorCreatorRegistry.forBackend(backend, engine).create(
          new Source(c.formula()), "NewlyReadable_" + index++, types,
          Thread.currentThread().getContextClassLoader());
      CalculationContext context = CalculationContext.newConcurrentContext();
      apply(context, c.variables());
      context.set(new NewlyReadableExternals());
      Object result = calculator.apply(context);
      if (result instanceof Number number && c.resultType() == ExpressionTypes._float) {
        BigDecimal value = new BigDecimal(number.toString()).stripTrailingZeros();
        return value.compareTo(new BigDecimal(c.expected())) == 0 ? c.expected() : value.toPlainString();
      }
      return String.valueOf(result);
    } catch (Throwable e) {
      return "failed: " + e.getClass().getSimpleName();
    }
  }

  @Test
  public void theAstBackendsReadTheTableWithTheDefaultEngineAndAnswerRight() throws IOException {
    List<String> wrong = new ArrayList<>();
    for (Case c : cases()) {
      for (ExecutionBackend backend : AST_BACKENDS) {
        String actual = answer(backend, null, c);
        if (!actual.equals(c.expected())) {
          wrong.add(c.id() + " [" + backend + "] " + c.formula() + " -> " + actual);
        }
      }
    }
    assertEquals(String.join("\n", wrong), 0, wrong.size());
  }

  @Test
  public void thePreviousDefaultStillRejectsThem() throws IOException {
    List<String> read = new ArrayList<>();
    for (Case c : cases()) {
      for (ExecutionBackend backend : AST_BACKENDS) {
        String actual = answer(backend, P4ParserEngine.UBNFC, c);
        if (!actual.startsWith("failed: ")) {
          read.add(c.id() + " [" + backend + "] " + actual);
        }
      }
    }
    assertEquals(String.join("\n", read), 0, read.size());
  }

  @Test
  public void theOtherBackendsAnswerRightOrFailNeverWrong() throws IOException {
    List<String> differences = new ArrayList<>();
    for (Case c : cases()) {
      for (var entry : ANSWERED.entrySet()) {
        ExecutionBackend backend = entry.getKey();
        for (P4ParserEngine engine : new P4ParserEngine[] {null, P4ParserEngine.UBNFC}) {
          String actual = answer(backend, engine, c);
          // Before #290 the DSL emitters could not emit any of them; the JAVA_CODE grammar does
          // not depend on the engine.
          boolean answered = entry.getValue().contains(c.id())
              && (engine == null || !CalculatorCreatorRegistry.usesP4Parser(backend));
          boolean ok = answered ? actual.equals(c.expected()) : actual.startsWith("failed: ");
          if (!ok) {
            differences.add(c.id() + " [" + backend + ", " + (engine == null ? "default" : engine.id())
                + "] " + c.formula() + " -> " + actual);
          }
        }
      }
    }
    assertEquals(String.join("\n", differences), 0, differences.size());
  }
}
