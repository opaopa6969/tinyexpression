package org.unlaxer.tinyexpression.p4;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.lang.reflect.RecordComponent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import org.unlaxer.tinyexpression.CalculationContext;
import org.unlaxer.tinyexpression.Calculator;
import org.unlaxer.tinyexpression.Source;
import org.unlaxer.tinyexpression.evaluator.javacode.SpecifiedExpressionTypes;
import org.unlaxer.tinyexpression.loader.model.CalculatorCreatorRegistry;
import org.unlaxer.tinyexpression.parser.ExpressionTypes;

/**
 * Issue #283: a return-type word ({@code number} / {@code float} / {@code string} /
 * {@code boolean} / {@code object}) is a type only when no identifier character follows it, so
 * {@code external numberOf(1)} calls {@code numberOf} instead of a number external named
 * {@code Of}. The fixture is shared with the Rust {@code return_type_word_boundary.rs}; every row
 * is checked on both engines.
 */
public class P4ReturnTypeWordBoundaryTest {
  private static final Path FIXTURE =
      Path.of("rust/tinyexpression-rs/tests/fixtures/return-type-word-boundary.tsv");

  private static List<String[]> rows(String kind) throws Exception {
    var rows = new ArrayList<String[]>();
    for (String line : Files.readAllLines(FIXTURE)) {
      if (line.isBlank() || line.startsWith("#")) continue;
      String[] fields = line.split("\t", -1);
      if (fields[0].equals(kind)) rows.add(fields);
    }
    return rows;
  }

  @Test
  public void aTypeWordFollowedByAnIdentifierCharacterIsPartOfTheName() throws Exception {
    List<String[]> rows = rows("external");
    assertTrue("the issue table rows are in the fixture", rows.size() >= 3);
    for (String[] row : rows) {
      assertEquals(String.join("|", row), 6, row.length);
      for (P4ParserEngine engine : P4ParserEngine.values()) {
        String label = engine + " " + row[1];
        Object ast = P4ParserEngine.with(engine, () -> P4PreferredAstMapper.parse(row[2]));
        var invocations = new ArrayList<Object>();
        collect(ast, node -> node.getClass().getSimpleName().endsWith("InvocationExpr")
            && node.getClass().getSimpleName().startsWith("External"), invocations);
        assertEquals(label + ": exactly one invocation in " + ast, 1, invocations.size());
        Object invocation = invocations.get(0);
        assertEquals(label, row[3], invocation.getClass().getSimpleName());
        assertEquals(label, row[4], qualifier(component(invocation, "className")));
        assertEquals(label, row[5], component(invocation, "name"));
      }
    }
  }

  @Test
  public void anUntypedBooleanOrStringExternalIsRejectedInsteadOfSplit() throws Exception {
    for (String[] row : rows("rejected")) {
      assertEquals(String.join("|", row), 4, row.length);
      for (P4ParserEngine engine : P4ParserEngine.values()) {
        Object ast;
        try {
          ast = P4ParserEngine.with(engine, () -> P4PreferredAstMapper.parse(row[2]));
        } catch (IllegalArgumentException expected) {
          continue;
        }
        fail(engine + " " + row[1] + ": must be rejected like an untyped `external flag(1)`,"
            + " not read as `" + row[3] + "`: " + ast);
      }
    }
  }

  @Test
  public void aCommentAfterAParameterTypeIsNotPartOfTheType() throws Exception {
    for (String[] row : rows("param")) {
      assertEquals(String.join("|", row), 4, row.length);
      for (P4ParserEngine engine : P4ParserEngine.values()) {
        Object ast = P4ParserEngine.with(engine, () -> P4PreferredAstMapper.parse(row[2]));
        var parameters = new ArrayList<Object>();
        collect(ast, node -> node.getClass().getSimpleName().equals("MethodParameterExpr"),
            parameters);
        var types = new ArrayList<Object>();
        for (Object parameter : parameters) types.add(component(parameter, "type"));
        assertEquals(engine + " " + row[1] + ": " + ast, List.of(row[3].split(",")), types);
      }
    }
  }

  @Test
  public void anImportedAliasThatStartsWithATypeWordIsCalled() {
    // The issue: P4_AST_EVALUATOR failed with "External target is not imported: Of".
    String formula = "import " + getClass().getName() + "#numberOf as numberOf;\n"
        + "external numberOf(1)";
    for (P4ParserEngine engine : P4ParserEngine.values()) {
      Object value = P4ParserEngine.with(engine, () -> {
        Calculator calculator = CalculatorCreatorRegistry.p4AstEvaluatorCreator().create(
            new Source(formula), "ReturnTypeWordBoundary_" + engine,
            new SpecifiedExpressionTypes(ExpressionTypes._float, ExpressionTypes._float),
            Thread.currentThread().getContextClassLoader());
        CalculationContext context = CalculationContext.newConcurrentContext();
        context.set(this);
        return calculator.apply(context);
      });
      assertEquals(engine.toString(), 1.5f, value);
    }
  }

  public float numberOf(CalculationContext context, float value) {
    return value + 0.5f;
  }

  private interface NodeTest {
    boolean test(Object node);
  }

  private static void collect(Object node, NodeTest test, List<Object> out) {
    if (node instanceof Optional<?> optional) {
      optional.ifPresent(value -> collect(value, test, out));
    } else if (node instanceof Collection<?> values) {
      for (Object value : values) collect(value, test, out);
    } else if (node != null && node.getClass().isRecord()) {
      if (test.test(node)) out.add(node);
      for (RecordComponent component : node.getClass().getRecordComponents()) {
        collect(read(node, component), test, out);
      }
    }
  }

  /** A component value; the mapper generators differ in wrapping optional ones. */
  private static Object component(Object record, String name) {
    for (RecordComponent component : record.getClass().getRecordComponents()) {
      if (component.getName().equals(name)) {
        Object value = read(record, component);
        return value instanceof Optional<?> optional ? optional.orElse(null) : value;
      }
    }
    throw new AssertionError(record.getClass().getSimpleName() + " has no " + name);
  }

  private static String qualifier(Object qualifiedName) {
    if (qualifiedName == null) return "-";
    var parts = new ArrayList<String>();
    parts.add((String) component(qualifiedName, "head"));
    for (Object tail : (Collection<?>) component(qualifiedName, "tail")) parts.add((String) tail);
    return String.join(".", parts);
  }

  private static Object read(Object record, RecordComponent component) {
    try {
      var accessor = component.getAccessor();
      accessor.setAccessible(true);
      return accessor.invoke(record);
    } catch (ReflectiveOperationException e) {
      throw new AssertionError(e);
    }
  }
}
