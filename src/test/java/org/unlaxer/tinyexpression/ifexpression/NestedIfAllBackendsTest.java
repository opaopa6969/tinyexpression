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
import org.unlaxer.tinyexpression.p4.P4ParserEngine;
import org.unlaxer.tinyexpression.parser.TestSideEffector;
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

  /**
   * AST 系は、数を返す式の条件の中でも、枝の中の {@code if} の値をそのまま使うこと（issue #306）。前の入口
   * {@code ubnfc} は、枝の中の {@code if} をいつも数の木にするので、評価器が数に直すと例外になる。型を書いていない
   * 変数の枝は、既定の入口でも同じ木になる。
   */
  @Test
  public void astEvaluatorsKeepTheKindOfNestedIfInsideACondition() {
    String[][] rows = {
        {"boolean", "if(if($c){if(false){true}else{false}}else{true}){1}else{0}", "0"},
        {"string", "if('d' == if($c){if(false){'s'}else{'d'}}else{''}){1}else{0}", "1"},
        {"variable", "if(if($c){if(true){$b}else{false}}else{false}){1}else{0}", "1"},
        {"ternary", "(if($c){if(true){$b}else{false}}else{false} ? 1 : 0)", "1"},
        {"match", "match{if($c){if(true){$b}else{false}}else{false} -> 1, default -> 0}", "1"},
        // 関数の引数は、条件の中でも数に直す
        {"argument", "if(min(if($c){if(true){$t}else{1}}else{1}, 9) > 4){1}else{0}", "1"},
    };
    List<String> failures = new ArrayList<>();
    for (P4ParserEngine engine : new P4ParserEngine[] {P4ParserEngine.TYPE_NEUTRAL, P4ParserEngine.UBNFC}) {
      for (ExecutionBackend backend : new ExecutionBackend[] {
          ExecutionBackend.AST_EVALUATOR, ExecutionBackend.P4_AST_EVALUATOR}) {
        for (String[] row : rows) {
          P4ParserEngine.with(engine, () -> {
            check(failures, backend, engine.name() + "_" + row[0], "float", row[1],
                "c:boolean=true,b:boolean=true,t:string=5", row[2]);
            return null;
          });
        }
      }
    }
    assertTrue(failures.size() + " mismatches:\n" + String.join("\n", failures), failures.isEmpty());
  }

  /**
   * 文字列の {@code if}・{@code match} の条件と枝に書いた {@code external}。{@code JAVA_CODE} 系は、呼び出しの一部を
   * 失った Java を作っていた。内側の {@code if} を飛ばしている間は見えなかった。
   */
  @Test
  public void javaCodeKeepsExternalCallsInsideNestedStringIf() {
    String call = "external returning as number : " + TestSideEffector.class.getName() + "#setBlackList($n)";
    String text = "external returning as string : " + TestSideEffector.class.getName() + "#setBlackList('x')";
    List<String> failures = new ArrayList<>();
    for (ExecutionBackend backend : new ExecutionBackend[] {
        ExecutionBackend.JAVA_CODE, ExecutionBackend.JAVA_CODE_LEGACY_ASTCREATOR}) {
      for (int n = 0; n <= 3; n++) {
        String variables = "n:number=" + n;
        // setBlackList は 2 倍を返す
        check(failures, backend, "external_condition_n" + n, "string",
            "if(" + call + ">=2){'a'}else{'b'}", variables, n >= 1 ? "a" : "b");
        check(failures, backend, "external_nested_n" + n, "string",
            "if($n > 0){if(" + call + ">=4){'a'}else{'b'}}else{'c'}", variables,
            n >= 2 ? "a" : n == 1 ? "b" : "c");
        check(failures, backend, "external_twice_n" + n, "string",
            "if(" + call + ">=2){if(" + call + ">=4){'a'}else{'b'}}else{'c'}", variables,
            n >= 2 ? "a" : n == 1 ? "b" : "c");
        check(failures, backend, "external_compared_n" + n, "float",
            "if('a' == if($n > 0){if(" + call + ">=4){'a'}else{'b'}}else{'c'}){1}else{0}", variables,
            n >= 2 ? "1" : "0");
        check(failures, backend, "external_match_n" + n, "string",
            "match{" + call + ">=4 -> 'a', " + call + ">=2 -> 'b', default -> 'c'}", variables,
            n >= 2 ? "a" : n == 1 ? "b" : "c");
        check(failures, backend, "external_branch_n" + n, "string",
            "if($n > 0){if($n > 1){" + text + "}else{'b'}}else{" + text + "}", variables,
            n == 1 ? "b" : "x: hoge");
      }
    }
    assertTrue(failures.size() + " mismatches:\n" + String.join("\n", failures), failures.isEmpty());
  }

  private static void check(List<String> failures, ExecutionBackend backend, String id, String resultType,
      String formula, String variables, String answer) {
    ExpressionTypes type = switch (resultType) {
      case "string" -> ExpressionTypes.string;
      case "boolean" -> ExpressionTypes._boolean;
      default -> ExpressionTypes._float;
    };
    Object expected = switch (type) {
      case string -> answer;
      case _boolean -> Boolean.valueOf(answer);
      default -> Float.valueOf(answer);
    };
    Object actual;
    try {
      CalculationContext context = CalculationContext.newConcurrentContext();
      bind(context, variables);
      context.setObject(TestSideEffector.class.getName(), new TestSideEffector());
      actual = CalculatorCreatorRegistry.forBackend(backend).create(new Source(formula),
          "NestedIf_" + backend + "_" + id,
          new SpecifiedExpressionTypes(type, ExpressionTypes._float),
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
