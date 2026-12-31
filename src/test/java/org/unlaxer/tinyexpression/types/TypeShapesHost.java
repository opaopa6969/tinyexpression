package org.unlaxer.tinyexpression.types;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import org.unlaxer.tinyexpression.CalculationContext;

/**
 * The functions of {@code src/test/resources/type-table/shapes/table.json} (issue #293) and the values its
 * cases are answered with. The Rust side is in {@code rust/tinyexpression-rs/tests/type_table.rs}.
 */
public class TypeShapesHost {

  public float total(CalculationContext context, Object items) {
    float total = 0;
    for (Object item : (List<?>) items) total += (Float) ((Map<?, ?>) item).get("price");
    return total;
  }

  public String describe(CalculationContext context, Object payment) {
    return (String) ((Map<?, ?>) payment).get("$type");
  }

  public String say(CalculationContext context, Object note) {
    return "say " + note;
  }

  public Object payment(CalculationContext context, float drawer) {
    return cash(drawer);
  }

  public Object cart(CalculationContext context) {
    return List.of(Map.of("price", 9f));
  }

  private static Map<String, Object> card() {
    return Map.of("$type", "Card", "number", "1234", "limit", 300f, "rank", "gold");
  }

  /** Its {@code limit} is not what the {@code limit} of a {@code Card} is. */
  private static Map<String, Object> cash(float drawer) {
    return Map.of("$type", "Cash", "limit", "none", "drawer", drawer);
  }

  private static Map<String, Object> item(String name, String rank, Object paid) {
    return Map.of("name", name, "price", 30f, "rank", rank, "paid", paid);
  }

  private static Map<String, Object> leaf(float value) {
    return Map.of("$type", "Leaf", "value", value);
  }

  private static Map<String, Object> pair(Object left, Object right) {
    return Map.of("$type", "Pair", "left", left, "right", right);
  }

  static TypeTable table() {
    try {
      return TypeTable.parse(Files.readString(TypeTableHost.resource("shapes/table.json")));
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  static CalculationContext context() {
    List<?> items = List.of(item("pen", "gold", card()), item(" pad ", "bronze", cash(7f)));
    CalculationContext context = CalculationContext.newContext();
    context.set(new TypeShapesHost());
    context.setObject("pay", card());
    context.setObject("cash", cash(7f));
    context.setObject("card", card());
    context.setObject("x", cash(7f));
    context.setObject("items", items);
    context.setObject("ranks", List.of("silver", "bronze"));
    context.setObject("grid", List.of(List.of(1f, 2f), List.of(4f)));
    context.setObject("order", Map.of("items", items, "payment", Map.of("$type", "Free"),
        "ranks", List.of(), "notes", List.of("a", 7f)));
    context.set("note", "hello");
    context.set("count", 4f);
    context.set("flag", true);
    context.setObject("tree", pair(pair(leaf(1f), leaf(2f)), leaf(3f)));
    context.set("size", 3f);
    return context;
  }
}
