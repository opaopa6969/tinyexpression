package org.unlaxer.tinyexpression.p4;

import org.unlaxer.tinyexpression.generated.p4.TinyExpressionP4AST.BooleanAndExpr;
import org.unlaxer.tinyexpression.generated.p4.TinyExpressionP4AST.BooleanFactorExpr;
import org.unlaxer.tinyexpression.generated.p4.TinyExpressionP4AST.BooleanMatchExpr;
import org.unlaxer.tinyexpression.generated.p4.TinyExpressionP4AST.BooleanOrExpr;
import org.unlaxer.tinyexpression.generated.p4.TinyExpressionP4AST.BooleanXorExpr;
import org.unlaxer.tinyexpression.generated.p4.TinyExpressionP4AST.IfExpr;
import org.unlaxer.tinyexpression.generated.p4.TinyExpressionP4AST.MethodInvocationExpr;

/**
 * {@code ==}・{@code !=} の片側の見分け方（issue #282）。評価器と Java コードの生成器が同じものを使う。
 *
 * <p>文法は {@code $a == if(…){10}else{20}} のような式も真偽の比較（{@code BooleanEqualityExpr}）として読む。
 * 変数・{@code if}・{@code match}・メソッドの呼び出しは、値を見るまで種類がわからない。それ以外
 * （{@code true}・{@code not(…)}・{@code $x > 1} など）は、書いた形から真偽とわかる。
 */
public final class P4EqualityOperands {

  private P4EqualityOperands() {
  }

  /**
   * 括弧を外した中身。{@code ($a)} は、演算子のない or・and・xor の段に包まれた 1 つの式として木に入る。
   */
  public static Object withoutParentheses(Object operand) {
    Object current = operand;
    while (current instanceof BooleanOrExpr or && or.op().isEmpty()) {
      BooleanAndExpr and = or.left();
      if (!and.op().isEmpty()) {
        return current;
      }
      BooleanXorExpr xor = and.left();
      if (!xor.op().isEmpty()) {
        return current;
      }
      BooleanFactorExpr factor = xor.left();
      current = factor.value();
    }
    return current;
  }

  /** 計算するまで種類がわからない式か。変数は含まない。 */
  public static boolean isComputed(Object operand) {
    return operand instanceof IfExpr || operand instanceof BooleanMatchExpr
        || operand instanceof MethodInvocationExpr;
  }
}
