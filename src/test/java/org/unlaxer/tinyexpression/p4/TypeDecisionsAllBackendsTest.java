package org.unlaxer.tinyexpression.p4;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import org.unlaxer.tinyexpression.parser.ExpressionTypes;
import org.unlaxer.tinyexpression.runtime.ExecutionBackend;

/**
 * #291: what the type decisions of the type-neutral reading answer
 * ({@code src/test/resources/type-decisions/cases.tsv}, shared with the Rust
 * {@code tests/type_decisions.rs}). Every backend answers the same or fails; the table says which
 * fail, and what the AST backends answered before ({@code ubnfc}).
 */
public class TypeDecisionsAllBackendsTest {

  private static final String FAILED = "failed";

  private record Row(String[] fields, NewlyReadableAllBackendsTest.Case formula) {
    String expected(ExecutionBackend backend) {
      return switch (backend) {
        case JAVA_CODE, JAVA_CODE_LEGACY_ASTCREATOR -> column(5);
        case DSL_JAVA_CODE, P4_DSL_JAVA_CODE -> column(6);
        default -> fields[4];
      };
    }

    String column(int index) {
      return fields[index].equals("=") ? fields[4] : fields[index];
    }
  }

  private static List<Row> rows() throws Exception {
    List<Row> rows = new ArrayList<>();
    try (var in = TypeDecisionsAllBackendsTest.class
        .getResourceAsStream("/type-decisions/cases.tsv")) {
      for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
        if (line.isEmpty() || line.startsWith("#")) continue;
        String[] f = line.split("\t", -1);
        ExpressionTypes type = f[2].equals("string") ? ExpressionTypes.string
            : ExpressionTypes.valueOf("_" + f[2]);
        rows.add(new Row(f, new NewlyReadableAllBackendsTest.Case(f[0], f[1], type, f[3], "0")));
      }
    }
    return rows;
  }

  private static String answer(ExecutionBackend backend, P4ParserEngine engine, Row row) {
    String answer = NewlyReadableAllBackendsTest.answer(backend, engine, row.formula());
    return answer.startsWith(FAILED) ? FAILED : answer;
  }

  @Test
  public void everyBackendAnswersTheTable() throws Exception {
    List<Row> rows = rows();
    assertTrue(rows.size() > 30);
    List<String> expected = new ArrayList<>();
    List<String> actual = new ArrayList<>();
    for (Row row : rows) {
      for (ExecutionBackend backend : new ExecutionBackend[] {ExecutionBackend.AST_EVALUATOR,
          ExecutionBackend.P4_AST_EVALUATOR, ExecutionBackend.JAVA_CODE,
          ExecutionBackend.JAVA_CODE_LEGACY_ASTCREATOR, ExecutionBackend.DSL_JAVA_CODE,
          ExecutionBackend.P4_DSL_JAVA_CODE}) {
        String at = row.fields()[0] + " " + backend + " ";
        expected.add(at + row.expected(backend));
        actual.add(at + answer(backend, null, row));
      }
    }
    assertEquals(String.join("\n", expected), String.join("\n", actual));
  }

  /** The way back still answers as before #291. */
  @Test
  public void ubnfcAnswersAsBefore() throws Exception {
    List<String> expected = new ArrayList<>();
    List<String> actual = new ArrayList<>();
    for (Row row : rows()) {
      expected.add(row.fields()[0] + " " + row.column(7));
      actual.add(row.fields()[0] + " "
          + answer(ExecutionBackend.P4_AST_EVALUATOR, P4ParserEngine.UBNFC, row));
    }
    assertEquals(String.join("\n", expected), String.join("\n", actual));
  }
}
