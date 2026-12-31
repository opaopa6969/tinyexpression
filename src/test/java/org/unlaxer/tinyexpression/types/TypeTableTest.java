package org.unlaxer.tinyexpression.types;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.Test;
import org.unlaxer.tinyexpression.p4.neutral.TypeNeutralReader;

/** #292: reading a type table, and what it says about a formula before the evaluation. */
public class TypeTableTest {

  @Test
  public void aWrongTableIsToldByItsEntry() throws Exception {
    for (String[] row : TypeTableHost.rows("wrong-tables.tsv")) {
      IllegalArgumentException error =
          assertThrows(row[0], IllegalArgumentException.class, () -> TypeTable.parse(row[0]));
      assertEquals(row[0], row[1], error.getMessage());
    }
  }

  /** Every type is looked at once, however often records name it. */
  @Test(timeout = 10_000)
  public void aTableThatNamesATypeOftenIsReadAtOnce() {
    StringBuilder types = new StringBuilder();
    for (int i = 0; i < 60; i++) {
      types.append("\"T%d\":{\"record\":{\"a\":\"T%d\",\"b\":\"T%d\"}},".formatted(i, i + 1, i + 1));
    }
    TypeTable.parse("{\"types\":{" + types + "\"T60\":{\"number\":{}}}}");
  }

  @Test
  public void whatTheTableDoesNotHaveIsToldWithItsPlace() throws Exception {
    TypeTable table = TypeTableHost.table();
    rejections("errors.tsv", table);
    assertTrue(table.check("$order.rank == gold").isEmpty());
    assertThrows(IllegalArgumentException.class, () -> table.check("$order.rank =="));
  }

  /** #293: one of several types, and lists. */
  @Test
  public void aWrongAlternativeOrElementIsToldWithItsPlace() throws Exception {
    rejections("shapes/errors.tsv", TypeShapesHost.table());
  }

  /** Every part of a formula is looked at once, however deep it is in the arguments of a member. */
  @Test(timeout = 20_000)
  public void aDeepFormulaIsCheckedAtOnce() {
    String formula = "true";
    for (int i = 0; i < 24; i++) {
      formula = "$memo.contains(if(" + formula + "){'x'}else{'y'}) == true";
    }
    assertTrue(TypeTableHost.table().check(formula).isEmpty());
  }

  private static void rejections(String cases, TypeTable table) throws Exception {
    StringBuilder expected = new StringBuilder();
    StringBuilder found = new StringBuilder();
    for (String[] row : TypeTableHost.rows(cases)) {
      TypeTable.Problem problem = table.check(row[0]).orElseThrow(() -> new AssertionError(row[0]));
      expected.append(String.join("\t", row)).append('\n');
      found.append(row[0]).append('\t').append(problem.start()).append('-').append(problem.end())
          .append('\t').append(problem.message()).append('\n');
    }
    assertEquals(expected.toString(), found.toString());
  }

  /** Without a table the language does not have the new syntax. */
  @Test
  public void withoutATableTheSyntaxIsRejectedAsBefore() {
    for (String formula : List.of("$x.foo", "$x as Rank", "match{$a == 1 -> 1}",
        "external returning as Rank a.B#f()", "call f() Rank f(){1}",
        "call f(1) number f($a as Rank){1}", "external returning as String a.B#f()")) {
      assertTrue(formula, TypeNeutralReader.read(formula).isEmpty());
    }
  }

  @Test
  public void theTableChangesNoTreeOfTheFormulasWithoutItsTypes() throws Exception {
    TypeTable table = TypeTableHost.table();
    Path tests = Path.of("rust/tinyexpression-rs/tests");
    ObjectMapper json = new ObjectMapper();
    int read = 0;
    for (String line : Stream.of("java-diff/golden/formulas.jsonl", "type-neutral/corpus.jsonl")
        .flatMap(name -> lines(tests.resolve(name))).toList()) {
      String formula = json.readTree(line).get("text").asText();
      String plain = tree(formula);
      assertEquals(formula, plain, TypeTable.with(table, () -> tree(formula)));
      if (!plain.equals("rejected")) read++;
    }
    assertTrue("" + read, read > 953);
  }

  private static Stream<String> lines(Path path) {
    try {
      return Files.readAllLines(path).stream().filter(line -> !line.isEmpty());
    } catch (java.io.IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  private static String tree(String formula) {
    try {
      return TypeNeutralReader.read(formula)
          .map(reading -> reading.tree() + " " + reading.spans().get(reading.tree()))
          .orElse("rejected");
    } catch (TypeNeutralReader.TypeDecisionException wrong) {
      return "rejected";
    }
  }
}
