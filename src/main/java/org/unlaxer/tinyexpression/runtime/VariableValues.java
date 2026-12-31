package org.unlaxer.tinyexpression.runtime;

import java.util.Locale;
import java.util.Optional;

import org.unlaxer.tinyexpression.CalculationContext;
import org.unlaxer.tinyexpression.CalculationException;
import org.unlaxer.tinyexpression.parser.ExpressionType;
import org.unlaxer.tinyexpression.parser.ExpressionTypes;

/**
 * 生成した Java のクラス（{@code JAVA_CODE} 系・{@code DSL_JAVA_CODE} 系）が、変数の値を取り出すところ（issue #305）。
 *
 * <p>値は、数・文字列・真偽・オブジェクトの置き場に分かれている。使う場所の種類の置き場に値があれば、それを使う。
 * なければ、別の種類で渡された値を {@code AST_EVALUATOR} 系と Rust と同じ決まりで読む。どの置き場にもないとき
 * （渡し忘れ）だけ、{@code absent}（0・空文字・偽、または {@code set if not exists} の値）になる。
 * 渡された値を、黙って 0 や空とみなすことはない。
 */
public final class VariableValues {

  private VariableValues() {
  }

  /** 計算に使う数。数として読める文字列は数に直し、読めない値は例外にする。 */
  public static Number number(CalculationContext context, String name, ExpressionType type, Number absent) {
    Object value = numberOrOther(context, name);
    return value == null ? absent : number(value, name, type);
  }

  /** {@link #number(CalculationContext, String, ExpressionType, Number)} と同じ読み方で、取り出した値を数にする。 */
  public static Number number(Object value, String name, ExpressionType type) {
    if (value instanceof Number number) {
      return number;
    }
    try {
      return (type == ExpressionTypes.number ? ExpressionTypes._float : type).parseNumber(String.valueOf(value));
    } catch (NumberFormatException e) {
      throw unusable(name, value, "a number");
    }
  }

  /** 関数の引数や宣言の値にそのまま渡す数。数でない値は、数として読める文字列も例外にする（AST 系と同じ）。 */
  public static Number numberOnly(CalculationContext context, String name, Number absent) {
    Object value = numberOrOther(context, name);
    if (value == null) {
      return absent;
    }
    if (value instanceof Number number) {
      return number;
    }
    throw unusable(name, value, "a number");
  }

  /** 文字列。別の種類の値は、その値の文字列にする（数の 18 は {@code 18.0}）。 */
  public static String string(CalculationContext context, String name, String absent) {
    Optional<String> string = context.getString(name);
    if (string.isPresent()) {
      return string.get();
    }
    Object value = VariableEquality.valueOf(context, name);
    return value == null ? absent : String.valueOf(value);
  }

  /** 条件や {@code &}・{@code |}・{@code not} の中の真偽。真偽でない値は、文字列の {@code true} だけを真とする。 */
  public static boolean condition(CalculationContext context, String name, boolean absent) {
    Object value = booleanOrOther(context, name);
    return value == null ? absent : condition(value);
  }

  /** {@link #condition(CalculationContext, String, boolean)} と同じ読み方で、取り出した値を真偽にする。 */
  public static boolean condition(Object value) {
    return value instanceof Boolean bool ? bool : "true".equals(normalized(value));
  }

  /** そのまま答えになる真偽。真偽としても {@code true}・{@code false} としても読めない値は例外にする。 */
  public static boolean bool(CalculationContext context, String name, boolean absent) {
    Object value = booleanOrOther(context, name);
    if (value == null) {
      return absent;
    }
    if (value instanceof Boolean bool) {
      return bool;
    }
    return switch (normalized(value)) {
      case "true" -> true;
      case "false" -> false;
      default -> throw unusable(name, value, "a boolean");
    };
  }

  /** 値を、渡された種類のまま。オブジェクトの置き場を先に見る。 */
  public static Object object(CalculationContext context, String name, Object absent) {
    Object value = context.getObject(name, Object.class).orElse(null);
    if (value == null) {
      value = VariableEquality.valueOf(context, name);
    }
    return value == null ? absent : value;
  }

  /**
   * {@code set if not exists} の変数を {@code ==} で比べるときの値。{@code type} の置き場を先に見て、
   * なければ渡された種類のまま返す（{@link VariableEquality#valueAs} と同じ順）。
   */
  public static Object valueAs(CalculationContext context, String name, ExpressionType type, Object absent) {
    if (type.isObject()) {
      return object(context, name, absent);
    }
    return context.isExists(name) ? VariableEquality.valueAs(context, name, type) : absent;
  }

  private static Object numberOrOther(CalculationContext context, String name) {
    Optional<? extends Number> number = context.getNumber(name);
    return number.isPresent() ? number.get() : VariableEquality.valueOf(context, name);
  }

  private static Object booleanOrOther(CalculationContext context, String name) {
    Optional<Boolean> bool = context.getBoolean(name);
    return bool.isPresent() ? bool.get() : VariableEquality.valueOf(context, name);
  }

  private static String normalized(Object value) {
    return String.valueOf(value).strip().toLowerCase(Locale.ROOT);
  }

  /** 値そのものは文にも原因の例外にも入れない（ログに個人の情報を残さないため）。 */
  private static CalculationException unusable(String name, Object value, String wanted) {
    String kind = value instanceof String ? "string" : value instanceof Number ? "number"
        : value instanceof Boolean ? "boolean" : value.getClass().getName();
    return new CalculationException(
        "variable $" + name + " holds a " + kind + " that cannot be used as " + wanted);
  }
}
