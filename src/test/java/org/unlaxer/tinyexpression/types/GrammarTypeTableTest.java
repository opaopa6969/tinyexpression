package org.unlaxer.tinyexpression.types;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.lang.reflect.RecordComponent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import java.util.regex.Pattern;
import org.junit.Test;
import org.unlaxer.tinyexpression.CalculationContext;
import org.unlaxer.tinyexpression.CalculationException;
import org.unlaxer.tinyexpression.Calculator;
import org.unlaxer.tinyexpression.Source;
import org.unlaxer.tinyexpression.evaluator.javacode.SpecifiedExpressionTypes;
import org.unlaxer.tinyexpression.loader.model.CalculatorCreatorRegistry;
import org.unlaxer.tinyexpression.p4.neutral.TypeNeutralReader;
import org.unlaxer.tinyexpression.parser.ExpressionTypes;
import org.unlaxer.tinyexpression.runtime.ExecutionBackend;

/**
 * #293: the type table made from the {@code @mapping}s of a grammar. The Rust side reads the same table
 * and the same formulas ({@code the_table_made_from_the_grammar_...} in {@code type_table.rs}).
 */
public class GrammarTypeTableTest {

  private static final Path GRAMMARS = Path.of("tools/tinyexpression-p4-lsp-vscode/grammar");
  private static final Path P4 = GRAMMARS.resolve("tinyexpression-p4.ubnf");

  private static String table() throws Exception {
    return Files.readString(TypeTableHost.resource("grammar/tinyexpression-p4.json"));
  }

  @Test
  public void theTableInTheRepositoryIsTheTableOfTheGrammar() throws Exception {
    assertEquals("run GrammarTypeTable with --prefix Te --variable tree again",
        GrammarTypeTable.of(P4, "Te", "tree"), table());
  }

  /** Every {@code @mapping} is a record with its {@code params} as fields. */
  @Test
  public void everyMappingIsARecord() throws Exception {
    for (String name : List.of("tinyexpression-p4.ubnf", "tinyexpression-neutral.ubnf")) {
      TypeTable table = TypeTable.parse(GrammarTypeTable.of(GRAMMARS.resolve(name), "Te", null));
      var written = Pattern.compile("(?m)^ *@mapping\\((\\w+)(?:, *params=\\[([^\\]]*)\\])?\\)")
          .matcher(Files.readString(GRAMMARS.resolve(name)));
      var names = new TreeSet<String>();
      while (written.find()) {
        names.add("Te" + written.group(1));
        var record =
            (TypeTable.RecordShape) table.shape(new TypeTable.Type("Te" + written.group(1)));
        assertEquals(written.group(1),
            written.group(2) == null ? List.of() : List.of(written.group(2).split(", *")),
            List.copyOf(record.fields().keySet()));
      }
      var records = new TreeSet<>(table.typeNames());
      records.removeIf(
          one -> !(table.shape(new TypeTable.Type(one)) instanceof TypeTable.RecordShape));
      assertEquals(name, names, records);
      if (name.contains("p4")) assertEquals(86, names.size());
    }
  }

  /**
   * The trees of the formulas stay as they are with the table, and they fit it, but the ones in
   * {@code not-in-the-grammar.tsv}. The tree read here is the one before the root-hint projection, so
   * only the ternaries of that file are left.
   */
  @Test
  public void theTableChangesNoTreeAndTheTreesFitIt() throws Exception {
    TypeTable table = TypeTable.parse(table());
    Calculator reads = calculator(table, "if(isPresent($tree)){1}else{0}");
    ObjectMapper json = new ObjectMapper();
    int count = 0;
    List<String> wrong = new ArrayList<>();
    for (String line : Files.readAllLines(
        Path.of("rust/tinyexpression-rs/tests/java-diff/golden/formulas.jsonl"))) {
      if (line.isEmpty()) continue;
      String formula = json.readTree(line).get("text").asText();
      Object plain = tree(formula);
      assertEquals(formula, plain, TypeTable.with(table, () -> tree(formula)));
      CalculationContext context = CalculationContext.newContext();
      context.setObject("tree", value(plain));
      try {
        assertEquals(formula, 1f, reads.apply(context));
      } catch (CalculationException doesNotFit) {
        String message = doesNotFit.getMessage();
        wrong.add(String.join("\t", formula, message.substring(0, message.indexOf(' ')),
            message.substring(message.lastIndexOf(' ') + 1)));
      }
      count++;
    }
    assertEquals(953, count);
    assertEquals(TypeTableHost.rows("grammar/not-in-the-grammar.tsv").stream()
        .filter(row -> row[2].equals("TeTernaryExpr")).map(row -> String.join("\t", row)).toList(),
        wrong);
  }

  @Test
  public void aFormulaReadsATree() throws Exception {
    TypeTable table = TypeTable.parse(table());
    CalculationContext context = CalculationContext.newContext();
    context.setObject("tree", value(tree("1+2-$x")));
    assertEquals(2f, calculator(table, "if($tree.expression.value == TeBinaryExpr)"
        + "{$tree.expression.value.op.size()}else{0}").apply(context));
    assertTrue(table.check("$tree.expression.value == TeNoSuchExpr").isPresent());

    @SuppressWarnings("unchecked")
    var expression = (Map<String, Object>) ((Map<?, ?>) value(tree("1"))).get("expression");
    expression.put("value", Map.of("$type", "TeSinExpr"));
    context.setObject("tree", Map.of("expression", expression));
    assertTrue(assertThrows(CalculationException.class,
        () -> calculator(table, "if(isPresent($tree)){1}else{0}").apply(context)).getMessage()
        .startsWith("$tree.expression.value is not one of TeExpressionExpr_value ("));
  }

  /** {@code NumberCaseExpr} cannot be the name of a type; a grammar without {@code @mapping} has none. */
  @Test
  public void whatATypeTableCannotSayIsRejected() throws Exception {
    assertTrue(assertThrows(IllegalArgumentException.class,
        () -> GrammarTypeTable.of(P4, "", null)).getMessage()
        .contains("cannot start with a type word"));
    assertEquals("the grammar has no @mapping", assertThrows(IllegalArgumentException.class,
        () -> of("@root A ::= 'a' ;")).getMessage());
  }

  /** Text that a rule can give beside a record stays an alternative through other rules. */
  @Test
  public void textBesideARecordIsAnAlternative() throws Exception {
    assertEquals("""
        {
          "types": {
            "Root_value": {"oneOf": ["Item", "string"]},
            "Root": {"record": {"value": "Root_value"}},
            "Item": {"record": {}}
          },
          "variables": {"tree": "Root"}
        }
        """, of("@root @mapping(Root, params=[value]) Start ::= Alias @value ;"
        + " Alias ::= '(' Alias ')' | Choice ; Choice ::= Item | 'none' ;"
        + " @mapping(Item) Item ::= 'item' ;"));
  }

  /** Rules that use one another often are read a few times, not once for each way to them. */
  @Test(timeout = 20_000)
  public void rulesThatShareRulesAreReadAtOnce() throws Exception {
    StringBuilder rules = new StringBuilder("@root @mapping(Root, params=[value])"
        + " Start ::= R40 @value ; @mapping(Leaf) R0 ::= 'z' ;");
    for (int i = 1; i <= 40; i++) {
      rules.append(" R%d ::= 'a' R%d | 'b' R%d ;".formatted(i, i - 1, i - 1));
    }
    assertTrue(of(rules.toString()).contains("\"Root\": {\"record\": {\"value\": \"Leaf\"}}"));
  }

  private static String of(String rules) throws Exception {
    Path grammar = Files.createTempFile("te293", ".ubnf");
    try {
      Files.writeString(grammar, "grammar G { " + rules + " }");
      return GrammarTypeTable.of(grammar, "", "tree");
    } finally {
      Files.delete(grammar);
    }
  }

  private static Calculator calculator(TypeTable table, String formula) {
    return CalculatorCreatorRegistry.forBackend(ExecutionBackend.AST_EVALUATOR, table).create(
        new Source(formula), "GrammarTypeTable",
        new SpecifiedExpressionTypes(ExpressionTypes._float, ExpressionTypes._float),
        Thread.currentThread().getContextClassLoader());
  }

  private static Object tree(String formula) {
    return TypeNeutralReader.read(formula).orElseThrow(() -> new AssertionError(formula)).tree();
  }

  /** A tree as the value of a record variable. */
  private static Object value(Object node) throws ReflectiveOperationException {
    if (node instanceof Optional<?> one) return one.isEmpty() ? null : value(one.get());
    if (node instanceof Collection<?> all) {
      List<Object> list = new ArrayList<>();
      for (Object one : all) list.add(value(one));
      return list;
    }
    if (!(node instanceof Record)) return node;
    Map<String, Object> record = new HashMap<>();
    record.put(RecordFields.KIND, "Te" + node.getClass().getSimpleName());
    for (RecordComponent part : node.getClass().getRecordComponents()) {
      record.put(part.getName(), value(part.getAccessor().invoke(node)));
    }
    return record;
  }
}
