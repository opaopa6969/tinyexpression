package org.unlaxer.tinyexpression.runtime;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Optional;

import org.unlaxer.tinyexpression.CalculationContext;
import org.unlaxer.tinyexpression.parser.ExpressionType;

/**
 * 型が書いていないものどうしの {@code ==}・{@code !=}（issue #282）。
 *
 * <p>変数・{@code if}・{@code match}・メソッドの呼び出しは、式からは値の種類が決まらない
 * （{@code $a == $b}、{@code $a == call f()}）。そこで、値の種類を実行時に見て比べる。6 つの実行方式と
 * Rust 版が同じ決まりで答える。
 *
 * <ul>
 *   <li>数と数は、値で比べる（{@code 1} と {@code 1.0} は同じ）。</li>
 *   <li>文字列と文字列、真偽と真偽は、そのまま比べる。</li>
 *   <li>種類が違えば（数と文字列など）「違う」。</li>
 *   <li>片方だけ渡されていなければ「違う」。両方とも渡されていなければ「同じ」。</li>
 * </ul>
 *
 * <p>型を書いた変数は、その型の値として読む（{@link #valueAs}）。
 *
 * <p>値は、数・文字列・真偽・オブジェクトの順に探す（{@link CalculationContext#getFromNumberOrStringOrBoolean}
 * の順のあとにオブジェクト）。オブジェクトとして置いた数・文字列・真偽は、その種類として比べる。
 * それ以外のオブジェクトどうしは {@code equals} で比べる。
 */
public final class VariableEquality {

  private VariableEquality() {
  }

  /** 名前に置かれた数・文字列・真偽・オブジェクトのどれか。どれもなければ {@code null}（渡されていない）。 */
  public static Object valueOf(CalculationContext context, String name) {
    Optional<? extends Number> number = context.getNumber(name);
    if (number.isPresent()) {
      return number.get();
    }
    Optional<String> string = context.getString(name);
    if (string.isPresent()) {
      return string.get();
    }
    Optional<Boolean> bool = context.getBoolean(name);
    if (bool.isPresent()) {
      return bool.get();
    }
    return context.getObject(name, Object.class).orElse(null);
  }

  /**
   * {@code type} を書いた変数の値。その型の値がなくて別の種類の値が渡されていれば、その値のまま返す
   * （種類が違うので、比べると「違う」になる）。何も渡されていなければ、その型の空の値（0・空文字・偽）。
   *
   * @param type 書いた型。{@code null} か object なら、{@link #valueOf} と同じ
   */
  public static Object valueAs(CalculationContext context, String name, ExpressionType type) {
    if (type == null || type.isObject()) {
      return valueOf(context, name);
    }
    Optional<?> typed = type.isNumber() ? context.getNumber(name)
        : type.isString() ? context.getString(name) : context.getBoolean(name);
    if (typed.isPresent()) {
      return typed.get();
    }
    Object other = valueOf(context, name);
    if (other != null) {
      return other;
    }
    return type.isNumber() ? (Object) 0 : type.isString() ? "" : (Object) false;
  }

  /**
   * 2 つの値が同じか。{@code null} は「渡されていない」を表す。
   */
  public static boolean equalValues(Object left, Object right) {
    if (left == null || right == null) {
      return left == null && right == null;
    }
    if (left instanceof Number leftNumber && right instanceof Number rightNumber) {
      return numbersEqual(leftNumber, rightNumber);
    }
    if (left instanceof String && right instanceof String) {
      return left.equals(right);
    }
    if (left instanceof Boolean && right instanceof Boolean) {
      return left.equals(right);
    }
    if (isScalar(left) || isScalar(right)) {
      return false;
    }
    return left.equals(right);
  }

  /**
   * どちらかが計算した値（{@code if}・{@code match}・メソッドの呼び出し）のときに、2 つの値が同じか。
   *
   * <p>{@link #equalValues} と同じく、値の種類で比べる。ただし、計算した値が真偽のときは、渡されていない
   * 変数を偽とみなす（{@code $flag == false} や {@code $flag == ($x > 1)} と同じ扱い）。
   *
   * @param leftComputed 左が計算した値か。変数の値なら {@code false}
   * @param rightComputed 右が計算した値か。変数の値なら {@code false}
   */
  public static boolean equalOperands(Object left, boolean leftComputed, Object right, boolean rightComputed) {
    if (leftComputed && left instanceof Boolean && !rightComputed && right == null) {
      return left.equals(false);
    }
    if (rightComputed && right instanceof Boolean && !leftComputed && left == null) {
      return right.equals(false);
    }
    return equalValues(left, right);
  }

  private static boolean isScalar(Object value) {
    return value instanceof Number || value instanceof String || value instanceof Boolean;
  }

  static boolean numbersEqual(Number left, Number right) {
    BigDecimal leftDecimal = toBigDecimal(left);
    BigDecimal rightDecimal = toBigDecimal(right);
    if (leftDecimal == null || rightDecimal == null) {
      // NaN・無限大は double の比較にまかせる（NaN はどれとも同じにならない）。
      return left.doubleValue() == right.doubleValue();
    }
    return leftDecimal.compareTo(rightDecimal) == 0;
  }

  private static BigDecimal toBigDecimal(Number number) {
    if (number instanceof BigDecimal decimal) {
      return decimal;
    }
    if (number instanceof BigInteger integer) {
      return new BigDecimal(integer);
    }
    if (number instanceof Integer || number instanceof Long || number instanceof Short
        || number instanceof Byte) {
      return BigDecimal.valueOf(number.longValue());
    }
    if (number instanceof Float f) {
      // 表示の桁で比べる（0.1f と 0.1 を同じにする）。
      return Float.isFinite(f) ? new BigDecimal(Float.toString(f)) : null;
    }
    if (number instanceof Double d) {
      return Double.isFinite(d) ? new BigDecimal(Double.toString(d)) : null;
    }
    try {
      return new BigDecimal(number.toString());
    } catch (NumberFormatException e) {
      return null;
    }
  }
}
