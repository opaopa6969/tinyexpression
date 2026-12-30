package org.unlaxer.tinyexpression.match;

import static org.junit.Assert.assertEquals;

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
 * 真偽を返す {@code match} が、6 つの実行方式とも、条件でなく場合の値を返すこと（issue #294）。
 * {@code JAVA_CODE} 系は、条件が真のときに条件そのもの（いつも true）を返していた。
 */
public class BooleanMatchValueAllBackendsTest {

  @Test
  public void theValueOfTheMatchedCaseIsReturned() {
    List<String> failures = new ArrayList<>();
    for (ExecutionBackend backend : ExecutionBackend.values()) {
      check(failures, backend, "if(match{$n > 0 -> false, default -> true}){1}else{0}", 5, 0);
      check(failures, backend, "if(match{$n > 0 -> false, default -> true}){1}else{0}", -5, 1);
      check(failures, backend, "if(match{$n > 0 -> true, default -> false}){1}else{0}", 5, 1);
      check(failures, backend, "if(match{$n > 0 -> 1 == 2, default -> true}){1}else{0}", 5, 0);
      check(failures, backend, "if(match{$n > 0 -> $flag, default -> true}){1}else{0}", 5, 0);
      check(failures, backend, "if(match{$n < 0 -> true, $n > 0 -> false, default -> true}){1}else{0}", 5, 0);
      check(failures, backend, "if(not(match{$n > 0 -> false, default -> true})){1}else{0}", 5, 1);
      // 数と文字列を返す match は、前から正しい。
      check(failures, backend, "match{$n > 0 -> 2, default -> 3}", 5, 2);
      check(failures, backend, "if('x' == match{$n > 0 -> 'x', default -> 'y'}){1}else{0}", 5, 1);
    }
    assertEquals(String.join("\n", failures), 0, failures.size());
  }

  private static void check(List<String> failures, ExecutionBackend backend, String formula, float n, float expected) {
    Object actual;
    try {
      CalculationContext context = CalculationContext.newConcurrentContext();
      context.set("n", n);
      context.set("flag", false);
      actual = CalculatorCreatorRegistry.forBackend(backend).create(new Source(formula),
          "BooleanMatchValue_" + backend + "_" + Integer.toHexString((formula + n).hashCode()),
          new SpecifiedExpressionTypes(ExpressionTypes._float, ExpressionTypes._float),
          Thread.currentThread().getContextClassLoader()).apply(context);
    } catch (Throwable e) {
      actual = e;
    }
    if (!Float.valueOf(expected).equals(actual)) {
      failures.add(backend + " " + formula + " (n=" + n + ") expected " + expected + " but " + actual);
    }
  }
}
