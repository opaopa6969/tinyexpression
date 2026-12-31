package org.unlaxer.tinyexpression.types;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.unlaxer.tinyexpression.CalculationContext;

/**
 * The functions of {@code src/test/resources/type-table/table.json} and the values its cases are
 * answered with. The Rust side is in {@code rust/tinyexpression-rs/tests/type_table.rs}.
 */
public class TypeTableHost {

  public float discount(CalculationContext context, float total, String rank) {
    return rank.equals("gold") ? total / 2 : total;
  }

  public String classify(CalculationContext context, float total) {
    if (total < 0) return "platinum";
    return total >= 100 ? "gold" : total >= 10 ? "silver" : "bronze";
  }

  public Object find(CalculationContext context, float id) {
    return Map.of("rank", "bronze", "total", id * 10);
  }

  public boolean isVip(CalculationContext context, Object order) {
    return "gold".equals(((Map<?, ?>) order).get("rank"));
  }

  static TypeTable table() {
    try {
      return TypeTable.parse(Files.readString(resource("table.json")));
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  static CalculationContext context() {
    CalculationContext context = CalculationContext.newContext();
    context.set(new TypeTableHost());
    context.setObject("order", Map.of("rank", "gold", "total", 200f, "paid", true,
        "first", Map.of("name", " pen ", "price", 30f, "count", 4f)));
    context.setObject("other", Map.of("rank", "silver", "total", 50f));
    context.setObject("raw", Map.of("rank", "bronze", "total", 7f));
    context.set("rank", "silver");
    context.set("color", "gold");
    context.set("memo", "gold");
    context.set("x", "bronze");
    context.set("rate", 0.5f);
    context.set("size", 3f);
    return context;
  }

  static Path resource(String name) {
    return Path.of("src/test/resources/type-table", name);
  }

  static List<String[]> rows(String name) throws IOException {
    return Files.readAllLines(resource(name)).stream()
        .filter(line -> !line.isEmpty() && !line.startsWith("#"))
        .map(line -> line.split("\t", -1)).toList();
  }
}
