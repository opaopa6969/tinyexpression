package org.unlaxer.tinyexpression.types;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.junit.Test;
import org.unlaxer.parser.ParseException;
import org.unlaxer.tinyexpression.CalculationContext;
import org.unlaxer.tinyexpression.CalculationException;
import org.unlaxer.tinyexpression.Calculator;
import org.unlaxer.tinyexpression.Source;
import org.unlaxer.tinyexpression.evaluator.javacode.SpecifiedExpressionTypes;
import org.unlaxer.tinyexpression.loader.FormulaInfoAdditionalFields;
import org.unlaxer.tinyexpression.loader.model.CalculatorCreatorRegistry;
import org.unlaxer.tinyexpression.loader.model.FormulaInfo;
import org.unlaxer.tinyexpression.loader.model.FormulaInfoList;
import org.unlaxer.tinyexpression.p4.P4ParserEngine;
import org.unlaxer.tinyexpression.parser.ExpressionType;
import org.unlaxer.tinyexpression.parser.ExpressionTypes;
import org.unlaxer.tinyexpression.runtime.ExecutionBackend;
import org.unlaxer.tinyexpression.service.EvalContextResponse;
import org.unlaxer.tinyexpression.service.EvalContextService;

/**
 * #292: the user's types, given as a table, in the four backends that parse with the P4 grammar. The
 * cases are shared with {@code rust/tinyexpression-rs/tests/type_table.rs}.
 */
public class TypeTableAllBackendsTest {

  private static final List<ExecutionBackend> BACKENDS = List.of(ExecutionBackend.AST_EVALUATOR,
      ExecutionBackend.P4_AST_EVALUATOR, ExecutionBackend.DSL_JAVA_CODE,
      ExecutionBackend.P4_DSL_JAVA_CODE);
  private static int classes;

  private static Calculator create(ExecutionBackend backend, TypeTable table, String formula, String kind) {
    ExpressionType type = switch (kind) {
      case "string" -> ExpressionTypes.string;
      case "boolean" -> ExpressionTypes._boolean;
      default -> ExpressionTypes._float;
    };
    return CalculatorCreatorRegistry.forBackend(backend, table).create(new Source(formula),
        "TypeTable_" + backend + "_" + classes++,
        new SpecifiedExpressionTypes(type, ExpressionTypes._float),
        Thread.currentThread().getContextClassLoader());
  }

  @Test
  public void theSharedCasesHaveOneAnswerInEveryBackend() throws Exception {
    answers("cases.tsv", TypeTableHost.table(), TypeTableHost::context);
  }

  /** #293: one of several types, and lists. */
  @Test
  public void theCasesOfTheNewShapesHaveOneAnswerInEveryBackend() throws Exception {
    answers("shapes/cases.tsv", TypeShapesHost.table(), TypeShapesHost::context);
  }

  private static void answers(String cases, TypeTable table, Supplier<CalculationContext> given)
      throws Exception {
    List<String> wrong = new ArrayList<>();
    List<String[]> rows = TypeTableHost.rows(cases);
    assertTrue(rows.size() > 60);
    for (String[] row : rows) {
      for (ExecutionBackend backend : BACKENDS) {
        String answer;
        try {
          answer = String.valueOf(
              create(backend, table, row[2], row[0]).apply(given.get()));
        } catch (CalculationException noAnswer) {
          answer = "!";
        } catch (Throwable failure) {
          Throwable cause = failure.getCause() == null ? failure : failure.getCause();
          answer = failure + " / " + cause;
        }
        if (!answer.equals(row[1])) {
          wrong.add(backend + " " + row[2] + "\n  expected " + row[1] + ", got "
              + answer.substring(0, Math.min(600, answer.length())));
        }
      }
    }
    assertEquals(String.join("\n", wrong), 0, wrong.size());
  }

  @Test
  public void whatTheTableDoesNotHaveIsToldBeforeTheEvaluation() {
    for (ExecutionBackend backend : BACKENDS) {
      ParseException error = assertThrows(ParseException.class,
          () -> create(backend, TypeTableHost.table(), "$order.rank == gald", "boolean"));
      assertEquals("Parse failed at offset 15 (Rank has no candidate gald"
          + " (candidates: gold, silver, bronze)): $order.rank == gald", error.getMessage());
    }
  }

  @Test
  public void valuesFromOutsideAreCheckedAgainstTheTable() {
    String formula = "if($order.rank == gold){$order.total}else{0}";
    fails("$order.total is not in the range of Yen (0 or more): -5.0", formula,
        context -> context.setObject("order", Map.of("total", -5f)));
    fails("$order.total is not in the range of Yen (0 or more): NaN", formula,
        context -> context.setObject("order", Map.of("total", Float.NaN)));
    fails("$order.total is not a number: 5", formula,
        context -> context.setObject("order", Map.of("total", "5")));
    fails("$order.rank is not one of Rank (gold, silver, bronze): gald", formula,
        context -> context.setObject("order", Map.of("rank", "gald")));
    fails("$order.total is not in the range of Yen (0 or more): -5.0",
        "if(isVip($order)){1}else{0}", context -> context.setObject("order", Map.of("total", -5f)));
    fails("$rate is not in the range of Rate (0 to 1.5): 2.0", "$rate",
        context -> context.set("rate", 2f));
    fails("$order.first is not a record: 5", "if(isPresent($order.first.price)){1}else{0}",
        context -> context.setObject("order", Map.of("first", 5)));
    // Missing: a match without default has no answer to give.
    fails("no case of the match fits: the value is not one of the candidates",
        "match{$order.rank == gold -> 3, $order.rank.in(silver, bronze) -> 2}",
        context -> context.setObject("order", Map.of()));
  }

  private static void fails(String message, String formula, Consumer<CalculationContext> given) {
    for (ExecutionBackend backend : BACKENDS) {
      CalculationContext context = TypeTableHost.context();
      given.accept(context);
      Calculator calculator = create(backend, TypeTableHost.table(), formula, "number");
      CalculationException error =
          assertThrows(CalculationException.class, () -> calculator.apply(context));
      assertEquals(backend + " " + formula, message, error.getMessage());
    }
  }

  /** #293: one of several types is checked as a whole, a list where the formula reads it. */
  @Test
  public void valuesOfTheNewShapesAreCheckedAgainstTheTable() {
    String pay = "if($pay == Card){1}else{0}";
    failsOnShapes("$pay is not one of Payment (Card, Cash, Free): Cheque", pay, "pay",
        Map.of("$type", "Cheque"));
    failsOnShapes("$pay does not say which of Payment (Card, Cash, Free) it is: give it $type", pay,
        "pay", Map.of("limit", 1f));
    failsOnShapes("$pay is not one of Payment (Card, Cash, Free): string", pay, "pay", "Card");
    failsOnShapes("$pay.limit is not in the range of Yen (0 or more): -1.0", pay, "pay",
        Map.of("$type", "Card", "limit", -1f));
    String first = "$items.at(0).price";
    failsOnShapes("$items is not a list: 5", first, "items", 5);
    failsOnShapes("$items.at(0) is not a record: pen", first, "items", List.of("pen"));
    failsOnShapes("$items.at(0).price is not in the range of Yen (0 or more): -1.0", first, "items",
        List.of(Map.of("price", -1f)));
    List<?> secondIsWrong = List.of(Map.of("price", 2f), Map.of("price", -1f));
    failsOnShapes("$items.at(1).price is not in the range of Yen (0 or more): -1.0",
        "total($items)", "items", secondIsWrong);
    Object deep = Map.of("$type", "Leaf");
    for (int i = 0; i < 300; i++) deep = Map.of("$type", "Pair", "left", deep);
    failsOnShapes("$tree nests deeper than 256", "if($tree == Leaf){1}else{0}", "tree", deep);
    // A value held under the name of a path does not stand for the part of the value that was checked.
    for (ExecutionBackend backend : BACKENDS) {
      CalculationContext context = TypeShapesHost.context();
      context.set("cash/$type", "Card");
      context.set("p/$type", "Card");
      assertEquals(0f, create(backend, TypeShapesHost.table(), "if($cash == Card){1}else{0}", "number")
          .apply(context));
      assertEquals(0f, create(backend, TypeShapesHost.table(),
          "call f($cash) number f($p as Payment){ if($p == Card){1}else{0} }", "number")
          .apply(context));
    }
    // What the formula does not read is not checked.
    for (ExecutionBackend backend : BACKENDS) {
      CalculationContext context = TypeShapesHost.context();
      context.setObject("items", secondIsWrong);
      assertEquals(2f, create(backend, TypeShapesHost.table(), first, "number").apply(context));
    }
  }

  /** A record that a value holds in many places is looked at once. */
  @Test(timeout = 20_000)
  public void aValueThatSharesItsPartsIsCheckedAtOnce() {
    Object tree = Map.of("$type", "Leaf", "value", 1f);
    for (int i = 0; i < 60; i++) tree = Map.of("$type", "Pair", "left", tree, "right", tree);
    CalculationContext context = TypeShapesHost.context();
    context.setObject("tree", tree);
    assertEquals(1f, create(ExecutionBackend.AST_EVALUATOR, TypeShapesHost.table(),
        "if($tree == Pair){1}else{0}", "number").apply(context));
  }

  private static void failsOnShapes(String message, String formula, String name, Object value) {
    for (ExecutionBackend backend : BACKENDS) {
      CalculationContext context = TypeShapesHost.context();
      context.setObject(name, value);
      Calculator calculator = create(backend, TypeShapesHost.table(), formula, "number");
      CalculationException error =
          assertThrows(CalculationException.class, () -> calculator.apply(context));
      assertEquals(backend + " " + formula, message, error.getMessage());
    }
  }

  @Test
  public void aCalculatedValueIsNotCheckedAgainstARange() {
    for (ExecutionBackend backend : BACKENDS) {
      assertEquals(-2f, create(backend, TypeTableHost.table(),
          "var $y as Yen set $size - 5; $y", "number").apply(TypeTableHost.context()));
    }
  }

  @Test
  public void whatCannotReadATableRejectsIt() {
    for (ExecutionBackend backend : List.of(
        ExecutionBackend.JAVA_CODE, ExecutionBackend.JAVA_CODE_LEGACY_ASTCREATOR)) {
      assertThrows(UnsupportedOperationException.class,
          () -> create(backend, TypeTableHost.table(), "1", "number"));
    }
    RuntimeException error = assertThrows(RuntimeException.class,
        () -> P4ParserEngine.with(P4ParserEngine.UBNFC, () -> create(
            ExecutionBackend.AST_EVALUATOR, TypeTableHost.table(), "1", "number")));
    assertTrue(error.toString(), String.valueOf(error).contains("type-neutral")
        || String.valueOf(error.getCause()).contains("type-neutral"));
  }

  @Test
  public void aFormulaInfoBlockCarriesItsTable() throws Exception {
    String table = java.nio.file.Files.readString(TypeTableHost.resource("table.json"));
    for (ExecutionBackend backend : BACKENDS) {
      String block = "tags:NORMAL\ncalculatorName:a\nexecutionBackend:" + backend + "\ntypeTable:"
          + table + "\nformula:\n$order.total + 1\n---END_OF_PART---\n";
      var fields = new FormulaInfoAdditionalFields(null, info -> info.calculatorName);
      FormulaInfo info = FormulaInfoList.parse(block, fields,
          Thread.currentThread().getContextClassLoader()).get().get().get(0);
      assertEquals(201f, info.calculator().apply(TypeTableHost.context()));
      var wrong = FormulaInfoList.parse(block.replace("$order.total", "$order.totl"), fields,
          Thread.currentThread().getContextClassLoader());
      assertTrue(String.valueOf(wrong.throwable),
          wrong.throwable.orElseThrow().getMessage().contains("Order has no field totl"));
    }
  }

  @Test
  public void aRequestCarriesItsTable() throws Exception {
    String table = java.nio.file.Files.readString(TypeTableHost.resource("table.json"));
    String request = "{\"formula\":\"$order.total + $order.first.price\",\"typeTable\":" + table
        + ",\"variables\":[{\"name\":\"order\",\"type\":\"record\",\"value\":{\"rank\":\"gold\","
        + "\"total\":%s,\"first\":{\"price\":3},\"paid\":null}}]}";
    try (EvalContextService service = EvalContextService.withDefaults()) {
      EvalContextResponse response = service.dispatch(request.formatted("100"));
      assertTrue(response.json(), response.json().contains("\"text\":\"103.0\""));
      response = service.dispatch(request.formatted("1").replace("\"Yen\":", "\"Rank\":"));
      assertEquals(response.json(), EvalContextResponse.EXIT_USAGE, response.exitCode());
      response = service.dispatch(request.formatted("-1"));
      assertTrue(response.json(), response.json().contains("$order.total is not in the range"));
    }
  }
}
