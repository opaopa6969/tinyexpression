package org.unlaxer.tinyexpression.p4;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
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
 *   <li>The four backends of the P4 grammar ({@code AST_EVALUATOR}, {@code P4_AST_EVALUATOR},
 *       {@code DSL_JAVA_CODE} and {@code P4_DSL_JAVA_CODE}) read every one of them with the default
 *       engine and answer right; the previous default ({@code ubnfc}) rejects them. Until #300 the
 *       DSL backends also read the formula with the {@code JAVA_CODE} grammar and answered only
 *       four.</li>
 *   <li>{@code JAVA_CODE} and {@code JAVA_CODE_LEGACY_ASTCREATOR} have a grammar of their own and
 *       do not depend on the engine. #317 kept that grammar as it is: they reject the seven cases of
 *       {@code src/test/resources/newly-readable/java-code-rejected.tsv} with a
 *       {@code ParseException}, and read the rewrite written there.</li>
 * </ul>
 *
 * No backend answers wrong: each answers the fixture's value or fails. Which ones fail, and why, is
 * pinned in {@code java-code-rejected.tsv}, so that a change shows up here
 * (docs/type-neutral-reading.md).
 */
public class NewlyReadableAllBackendsTest {

  /** The backends that read the table with the default engine and answer all of it. */
  static final ExecutionBackend[] P4_BACKENDS = {
      ExecutionBackend.AST_EVALUATOR,
      ExecutionBackend.P4_AST_EVALUATOR,
      ExecutionBackend.DSL_JAVA_CODE,
      ExecutionBackend.P4_DSL_JAVA_CODE,
  };

  /** The backends with a grammar of their own (#317). */
  static final ExecutionBackend[] JAVA_CODE_BACKENDS = {
      ExecutionBackend.JAVA_CODE,
      ExecutionBackend.JAVA_CODE_LEGACY_ASTCREATOR,
  };

  /** The reasons {@code java-code-rejected.tsv} may give (docs/type-neutral-reading.md). */
  static final Set<String> REASONS = Set.of("number-first", "typed-branch", "method-suffix");

  record Case(String id, String formula, ExpressionTypes resultType, String variables,
      String expected) {}

  /** A case of {@link #cases()} that {@link #JAVA_CODE_BACKENDS} reject, and its rewrite they read. */
  record Rejected(String id, String reason, String rewrite) {}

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
        cases.add(new Case(f[0], f[1], type(f[2]), f[3], f[4]));
      }
    }
    return cases;
  }

  /**
   * The result type the fixture names. A string is {@code ExpressionTypes.string}, as a FormulaInfo
   * and {@code TypeDecisionsAllBackendsTest} give it: under the other name {@code _string},
   * {@code isString()} is false and the {@code JAVA_CODE} generator writes no expression at all
   * (#317; the P4 generator maps it to {@code string} since #300).
   */
  static ExpressionTypes type(String name) {
    return name.equals("string") ? ExpressionTypes.string : ExpressionTypes.valueOf("_" + name);
  }

  static Map<String, Rejected> rejected() throws IOException {
    Map<String, Rejected> rejected = new LinkedHashMap<>();
    try (InputStream in = NewlyReadableAllBackendsTest.class
        .getResourceAsStream("/newly-readable/java-code-rejected.tsv")) {
      String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
      for (String line : text.split("\n")) {
        if (line.isEmpty() || line.startsWith("#")) {
          continue;
        }
        String[] f = line.split("\t", -1);
        if (f.length != 3 || !REASONS.contains(f[1]) || rejected.containsKey(f[0])) {
          throw new IllegalStateException("bad line in java-code-rejected.tsv: " + line);
        }
        rejected.put(f[0], new Rejected(f[0], f[1], f[2]));
      }
    }
    return rejected;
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
  public void theP4BackendsReadTheTableWithTheDefaultEngineAndAnswerRight() throws IOException {
    List<String> wrong = new ArrayList<>();
    for (Case c : cases()) {
      for (ExecutionBackend backend : P4_BACKENDS) {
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
      for (ExecutionBackend backend : P4_BACKENDS) {
        String actual = answer(backend, P4ParserEngine.UBNFC, c);
        if (!actual.startsWith("failed: ")) {
          read.add(c.id() + " [" + backend + "] " + actual);
        }
      }
    }
    assertEquals(String.join("\n", read), 0, read.size());
  }

  @Test
  public void theJavaCodeBackendsAnswerRightOrRejectWhatTheTableSays() throws IOException {
    Map<String, Rejected> rejected = rejected();
    List<String> differences = new ArrayList<>();
    for (Case c : cases()) {
      for (ExecutionBackend backend : JAVA_CODE_BACKENDS) {
        for (P4ParserEngine engine : new P4ParserEngine[] {null, P4ParserEngine.UBNFC}) {
          String actual = answer(backend, engine, c);
          // The JAVA_CODE grammar does not depend on the engine.
          String expected = rejected.containsKey(c.id()) ? "failed: ParseException" : c.expected();
          if (!actual.equals(expected)) {
            differences.add(c.id() + " [" + backend + ", " + (engine == null ? "default" : engine.id())
                + "] " + c.formula() + " -> " + actual + " (expected " + expected + ")");
          }
        }
      }
    }
    assertEquals(String.join("\n", differences), 0, differences.size());
  }

  @Test
  public void everyBackendAnswersTheRewritesRight() throws IOException {
    Map<String, Rejected> rejected = rejected();
    List<String> wrong = new ArrayList<>();
    List<String> ids = new ArrayList<>();
    for (Case c : cases()) {
      Rejected r = rejected.get(c.id());
      if (r == null) {
        continue;
      }
      ids.add(c.id());
      Case rewritten = new Case(c.id(), r.rewrite(), c.resultType(), c.variables(), c.expected());
      List<ExecutionBackend> backends = new ArrayList<>(List.of(P4_BACKENDS));
      backends.addAll(List.of(JAVA_CODE_BACKENDS));
      for (ExecutionBackend backend : backends) {
        String actual = answer(backend, null, rewritten);
        if (!actual.equals(c.expected())) {
          wrong.add(c.id() + " [" + backend + "] " + r.rewrite() + " -> " + actual);
        }
      }
    }
    assertEquals("ids of java-code-rejected.tsv not in cases.tsv",
        new ArrayList<>(rejected.keySet()), ids);
    assertEquals(String.join("\n", wrong), 0, wrong.size());
  }
}
