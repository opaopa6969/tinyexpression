package org.unlaxer.tinyexpression.types;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.unlaxer.tinyexpression.CalculationContext;

/**
 * Reads a field of a record variable (issue #292) and an element of a list (issue #293). A formula's
 * {@code $order.items.at(0).price} looks up the name {@code order/items/0/price}, and the lookup of a
 * context reads the variable {@code order} and goes down its {@code Map}s and {@code List}s. This is the
 * one place where a formula reads a part of a value.
 */
public final class RecordFields {

  /**
   * Between a variable and the fields read from it. No variable has it in its name, nor has a class
   * name, under which a context holds the objects of {@code external} calls.
   */
  public static final char SEPARATOR = '/';

  /**
   * The key by which a record that is one of several types says which one it is. It cannot be a field of
   * a type table: {@code $} is not in a name.
   */
  public static final String KIND = "$type";

  /** At the end of a name with fields: how many elements a list has. */
  public static final String SIZE = "$size";

  /** At the end of a name: the value itself, whatever kind it was given as. */
  public static final String SELF = "$self";

  private RecordFields() {}

  /** Which of several types a value is; null when it does not say so. */
  static String kindOf(Object value) {
    if (value instanceof String) return "string";
    if (value instanceof Number) return "number";
    if (value instanceof Boolean) return "boolean";
    return value instanceof Map<?, ?> record && record.get(KIND) instanceof String kind ? kind : null;
  }

  /** Whether the first part of a path reads from a list. The name of a field does not start with a digit. */
  static boolean readsList(String path) {
    return path.startsWith(SIZE) || !path.isEmpty() && path.charAt(0) >= '0' && path.charAt(0) <= '9';
  }

  /** A path as a formula writes it: {@code items/0/price} is {@code items.at(0).price}. */
  static String shown(String path) {
    StringBuilder shown = new StringBuilder();
    for (String part : path.split(String.valueOf(SEPARATOR))) {
      if (shown.isEmpty()) {
        shown.append(part);
      } else {
        shown.append('.').append(part.equals(SIZE) ? "size()" : readsList(part) ? "at(" + part + ")" : part);
      }
    }
    return shown.toString();
  }

  private static Object part(Object value, String name) {
    if (name.equals(SELF)) return value;
    if (name.equals(KIND)) return kindOf(value);
    if (readsList(name)) {
      if (!(value instanceof List<?> list)) return null;
      if (name.equals(SIZE)) return (float) list.size();
      int at = Integer.parseInt(name);
      return at < list.size() ? list.get(at) : null;
    }
    return value instanceof Map<?, ?> record ? record.get(name) : null;
  }

  /** The variable a name with fields starts with; null for a plain name. */
  public static String base(String name) {
    int end = name == null ? -1 : name.indexOf(SEPARATOR);
    return end < 0 ? null : name.substring(0, end);
  }

  /** The value at a name with fields, from the variable {@code objects} looks up; null when missing. */
  public static Object read(String name, Function<String, ?> objects) {
    String base = base(name);
    if (base == null) return null;
    Object value = objects.apply(base);
    for (String field : name.substring(base.length() + 1).split(String.valueOf(SEPARATOR))) {
      if (value == null) return null;
      value = part(value, field);
    }
    return value;
  }

  /** For generated code: a context whose variable {@code name} is a parameter or a declared variable. */
  public static CalculationContext in(String name, Object record) {
    CalculationContext context = CalculationContext.newContext();
    context.setObject(name, record);
    return context;
  }
}
