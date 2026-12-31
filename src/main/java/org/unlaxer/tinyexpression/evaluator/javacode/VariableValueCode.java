package org.unlaxer.tinyexpression.evaluator.javacode;

import org.unlaxer.tinyexpression.parser.ExpressionType;
import org.unlaxer.tinyexpression.parser.ExpressionTypes;

/**
 * 変数の値を取り出す Java のコード（{@link org.unlaxer.tinyexpression.runtime.VariableValues} の呼び出し）。
 * {@code JAVA_CODE} 系と {@code DSL_JAVA_CODE} 系の生成器が、同じ取り出し方をするために使う（#305）。
 * {@code name} は {@code "} で囲んだ Java の文字列、{@code absent} は渡し忘れのときの値の式。
 */
final class VariableValueCode {

  private static final String VALUES = "org.unlaxer.tinyexpression.runtime.VariableValues.";
  private static final String TYPES = "org.unlaxer.tinyexpression.parser.ExpressionTypes.";

  private VariableValueCode() {
  }

  /** {@code Number} の式。 */
  static String number(String name, ExpressionType type, String absent) {
    return VALUES + "number(calculateContext," + name + "," + constant(type) + ",(Number)(" + absent + "))";
  }

  /** {@code value} は、別の種類の値を持つと宣言した変数の、値の式。 */
  static String numberOf(String value, String name, ExpressionType type) {
    return VALUES + "number(" + value + "," + name + "," + constant(type) + ")";
  }

  /** {@code getter}（{@code getNumber} など）の置き場に値があればそれ、なければ {@code otherwise}。 */
  static String storedOr(String getter, String name, String otherwise) {
    String stored = "calculateContext." + getter + "(" + name + ")";
    return "(" + stored + ".isPresent()?(Object)" + stored + ".get():" + otherwise + ")";
  }

  static String conditionOf(String value) {
    return VALUES + "condition(" + value + ")";
  }

  static String numberOnly(String name, String absent) {
    return VALUES + "numberOnly(calculateContext," + name + ",(Number)(" + absent + "))";
  }

  static String string(String name, String absent) {
    return VALUES + "string(calculateContext," + name + "," + absent + ")";
  }

  static String condition(String name, String absent) {
    return VALUES + "condition(calculateContext," + name + "," + absent + ")";
  }

  static String bool(String name, String absent) {
    return VALUES + "bool(calculateContext," + name + "," + absent + ")";
  }

  static String object(String name, String absent) {
    return VALUES + "object(calculateContext," + name + "," + absent + ")";
  }

  static String valueAs(String name, ExpressionType type, String absent) {
    return VALUES + "valueAs(calculateContext," + name + "," + constant(type) + ",(Object)(" + absent + "))";
  }

  private static String constant(ExpressionType type) {
    if (type instanceof ExpressionTypes known) {
      return TYPES + known.name();
    }
    return TYPES + (type.isString() ? "string" : type.isBoolean() ? "_boolean" : type.isObject() ? "object" : "number");
  }
}
