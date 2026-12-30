package org.unlaxer.tinyexpression.equality;

import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.junit.Test;
import org.unlaxer.tinyexpression.CalculationContext;
import org.unlaxer.tinyexpression.Calculator;
import org.unlaxer.tinyexpression.Source;
import org.unlaxer.tinyexpression.evaluator.javacode.SpecifiedExpressionTypes;
import org.unlaxer.tinyexpression.loader.model.CalculatorCreatorRegistry;
import org.unlaxer.tinyexpression.parser.ExpressionTypes;
import org.unlaxer.tinyexpression.runtime.ExecutionBackend;

/**
 * 型が書いていないもの（変数・{@code if}・メソッドの呼び出し）どうしの {@code ==}・{@code !=}（issue #282）を、
 * 6 つの実行方式で同じ表（{@code src/test/resources/variable-equality/cases.tsv}）に照らす。Rust の
 * {@code tests/variable_equality.rs}（tinyexpression-rs と tinyexpression-aot）も同じ表を読む。
 */
public class VariableEqualityAllBackendsTest {

  private static final ExecutionBackend[] BACKENDS = {
      ExecutionBackend.JAVA_CODE,
      ExecutionBackend.JAVA_CODE_LEGACY_ASTCREATOR,
      ExecutionBackend.AST_EVALUATOR,
      ExecutionBackend.DSL_JAVA_CODE,
      ExecutionBackend.P4_AST_EVALUATOR,
      ExecutionBackend.P4_DSL_JAVA_CODE,
  };

  static final class Case {
    final String id;
    final String formula;
    final String variables;
    final float expected;

    Case(String id, String formula, String variables, float expected) {
      this.id = id;
      this.formula = formula;
      this.variables = variables;
      this.expected = expected;
    }
  }

  static List<Case> cases() throws IOException {
    List<Case> cases = new ArrayList<>();
    try (InputStream in = VariableEqualityAllBackendsTest.class
        .getResourceAsStream("/variable-equality/cases.tsv")) {
      String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
      for (String line : text.split("\n")) {
        if (line.isEmpty() || line.startsWith("#")) {
          continue;
        }
        String[] f = line.replace("\\n", "\n").split("\t", -1);
        cases.add(new Case(f[0], f[1], f[2], Float.parseFloat(f[3])));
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
        case "number":
          context.set(name, Float.parseFloat(value));
          break;
        case "string":
          context.set(name, value);
          break;
        case "boolean":
          context.set(name, Boolean.parseBoolean(value));
          break;
        case "object":
          context.setObject(name, value);
          break;
        default:
          throw new IllegalArgumentException("unknown kind " + kind + " in " + entry);
      }
    }
  }

  @Test
  public void everyBackendAnswersTheSharedTable() throws IOException {
    SpecifiedExpressionTypes types =
        new SpecifiedExpressionTypes(ExpressionTypes._float, ExpressionTypes._float);
    ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
    List<String> failures = new ArrayList<>();
    int index = 0;
    for (Case c : cases()) {
      for (ExecutionBackend backend : BACKENDS) {
        String actual;
        try {
          Calculator calculator = CalculatorCreatorRegistry.forBackend(backend)
              .create(new Source(c.formula), "VariableEquality_" + index++, types, classLoader);
          CalculationContext context = CalculationContext.newConcurrentContext();
          apply(context, c.variables);
          Object result = calculator.apply(context);
          if (result instanceof Number
              && new BigDecimal(result.toString()).compareTo(new BigDecimal(Float.toString(c.expected))) == 0) {
            continue;
          }
          actual = String.valueOf(result);
        } catch (Throwable e) {
          actual = e.getClass().getSimpleName() + ": " + e.getMessage();
        }
        failures.add(c.id + " [" + backend + "] " + c.formula + " (" + c.variables + ") expected "
            + c.expected + " but " + actual);
      }
    }
    assertTrue(failures.size() + " mismatches:\n" + String.join("\n", failures), failures.isEmpty());
  }
}
