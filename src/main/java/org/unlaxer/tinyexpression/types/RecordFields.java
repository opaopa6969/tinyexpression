package org.unlaxer.tinyexpression.types;

import java.util.Map;
import java.util.function.Function;
import org.unlaxer.tinyexpression.CalculationContext;

/**
 * Reads a field of a record variable (issue #292). A formula's {@code $order.first.price} looks up the
 * name {@code order/first/price}, and the lookup of a context reads the variable {@code order} and goes
 * down its {@code Map}s. This is the one place where a formula reads a field.
 */
public final class RecordFields {

  /**
   * Between a variable and the fields read from it. No variable has it in its name, nor has a class
   * name, under which a context holds the objects of {@code external} calls.
   */
  public static final char SEPARATOR = '/';

  private RecordFields() {}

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
      if (!(value instanceof Map<?, ?> record)) return null;
      value = record.get(field);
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
