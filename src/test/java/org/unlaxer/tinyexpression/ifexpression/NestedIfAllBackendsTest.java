package org.unlaxer.tinyexpression.ifexpression;

import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.junit.Test;
import org.unlaxer.tinyexpression.CalculationContext;
import org.unlaxer.tinyexpression.Source;
import org.unlaxer.tinyexpression.evaluator.javacode.SpecifiedExpressionTypes;
import org.unlaxer.tinyexpression.loader.model.CalculatorCreatorRegistry;
import org.unlaxer.tinyexpression.parser.ExpressionTypes;
import org.unlaxer.tinyexpression.runtime.ExecutionBackend;

/**
 * {@code if} の枝の中の {@code if} が、6 つの実行方式とも、内側の条件に従うこと（issue #303）。
 * {@code JAVA_CODE} 系は、文字列の {@code if} の枝に {@code if} などがあると、その中の最初の文字列を返していた。
 * 式と答えの表は {@code src/test/resources/nested-if/cases.tsv}。Rust の {@code tests/nested_if.rs} も同じ表を読む。
 */
public class NestedIfAllBackendsTest {

  @Test
  public void everyBackendFollowsTheInnerCondition() throws IOException {
    List<String> failures = new ArrayList<>();
    int rows = 0;
    for (String line : table().split("\n")) {
      if (line.isEmpty() || line.startsWith("#")) {
        continue;
      }
      String[] fields = line.split("\t", -1);
      rows++;
      for (ExecutionBackend backend : ExecutionBackend.values()) {
        check(failures, backend, fields[0], fields[1], fields[2], fields[3], fields[4]);
      }
    }
    assertTrue("表の行が少ない: " + rows, rows > 50);
    assertTrue(failures.size() + " mismatches:\n" + String.join("\n", failures), failures.isEmpty());
  }

  private static void check(List<String> failures, ExecutionBackend backend, String id, String resultType,
      String formula, String variables, String answer) {
    boolean string = resultType.equals("string");
    Object expected = string ? answer : (Object) Float.valueOf(answer);
    Object actual;
    try {
      CalculationContext context = CalculationContext.newConcurrentContext();
      bind(context, variables);
      actual = CalculatorCreatorRegistry.forBackend(backend).create(new Source(formula),
          "NestedIf_" + backend + "_" + id,
          new SpecifiedExpressionTypes(string ? ExpressionTypes.string : ExpressionTypes._float,
              ExpressionTypes._float),
          Thread.currentThread().getContextClassLoader()).apply(context);
    } catch (Throwable e) {
      actual = e;
    }
    if (!expected.equals(actual)) {
      failures.add(id + " [" + backend + "] " + formula + " (" + variables + ") expected " + expected
          + " but " + actual);
    }
  }

  private static void bind(CalculationContext context, String variables) {
    if (variables.equals("-")) {
      return;
    }
    for (String entry : variables.split(",")) {
      int colon = entry.indexOf(':');
      int equals = entry.indexOf('=');
      String name = entry.substring(0, colon);
      String value = entry.substring(equals + 1);
      switch (entry.substring(colon + 1, equals)) {
        case "number" -> context.set(name, Float.parseFloat(value));
        case "string" -> context.set(name, value);
        case "boolean" -> context.set(name, Boolean.parseBoolean(value));
        default -> throw new IllegalArgumentException(entry);
      }
    }
  }

  private static String table() throws IOException {
    try (InputStream in = NestedIfAllBackendsTest.class.getResourceAsStream("/nested-if/cases.tsv")) {
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }
}
