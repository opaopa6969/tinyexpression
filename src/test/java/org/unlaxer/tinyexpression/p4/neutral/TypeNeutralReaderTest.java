package org.unlaxer.tinyexpression.p4.neutral;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.Test;
import org.unlaxer.tinyexpression.p4.P4ParserEngine;
import org.unlaxer.tinyexpression.p4.P4PreferredAstMapper;
import org.unlaxer.tinyexpression.p4.ubnfc.generated.TinyExpressionP4AST;
import org.unlaxer.tinyexpression.p4.ubnfc.generated.TinyExpressionP4Parser;
import org.unlaxer.tinyexpression.p4.ubnfc.generated.api.Json;
import org.unlaxer.tinyexpression.p4.ubnfc.generated.api.ParseOptions;
import org.unlaxer.tinyexpression.p4.ubnfc.generated.api.Span;
import org.unlaxer.tinyexpression.parser.ExpressionTypes;

/**
 * The type-neutral reading (issue #289) against the default parser: the same tree - nodes, fields,
 * values and code-point spans - for every formula the default accepts, and still a rejection for
 * what it rejects, except the formulas {@code corpus.jsonl} marks as newly readable. The Rust test
 * {@code tests/type_neutral.rs} reads the same files.
 *
 * <p>{@code -Dtinyexpression.type.neutral.corpus=<file.jsonl>} adds a larger corpus
 * ({@code experiments/type-neutral/run.sh}).
 */
public class TypeNeutralReaderTest {
  private static final Path TESTS = Path.of("rust/tinyexpression-rs/tests");
  private static final Path GOLDEN = TESTS.resolve("java-diff/golden/formulas.jsonl");
  private static final Path CORPUS = TESTS.resolve("type-neutral/corpus.jsonl");

  private record Formula(String text, boolean marked) {}

  private static List<Formula> formulas(Path file) throws Exception {
    List<Formula> out = new ArrayList<>();
    for (String line : Files.readString(file).split("\n")) {
      if (line.isEmpty()) continue;
      Map<String, Object> row = Json.object(Json.read(line));
      out.add(new Formula((String) row.get("text"), Boolean.TRUE.equals(row.get("new"))));
    }
    return out;
  }

  private static Optional<TypeNeutralReader.Reading> today(String text) {
    var result = TinyExpressionP4Parser.parseEntry("TinyExpressionP4", "Formula", text,
        new ParseOptions(true, false, false, true, Map.of()));
    return result.ok() && result.consumedCp() == text.codePointCount(0, text.length())
        ? Optional.of(new TypeNeutralReader.Reading(
            (TinyExpressionP4AST.FormulaExpr) result.ast().orElseThrow(), result.nodeSpans()))
        : Optional.empty();
  }

  private static Optional<TypeNeutralReader.Reading> later(String text) {
    try {
      return TypeNeutralReader.read(text);
    } catch (TypeNeutralReader.TypeDecisionException wrongType) {
      return Optional.empty();
    }
  }

  /** Every node with its span, in tree order. */
  private static String show(TypeNeutralReader.Reading reading, boolean positions) {
    StringBuilder out = new StringBuilder();
    show(reading.tree(), positions ? reading.spans() : null, out);
    return out.toString();
  }

  private static void show(Object value, Map<Object, Span> spans, StringBuilder out) {
    if (value instanceof Optional<?> optional) {
      show(optional.orElse(null), spans, out);
    } else if (value instanceof List<?> list) {
      out.append('[');
      list.forEach(one -> show(one, spans, out));
      out.append(']');
    } else if (value instanceof TinyExpressionP4AST) {
      out.append(value.getClass().getSimpleName());
      if (spans != null) {
        Span span = spans.get(value);
        out.append('@').append(span == null ? "?" : span.start() + "-" + span.end());
      }
      out.append('(');
      try {
        for (var component : value.getClass().getRecordComponents()) {
          show(component.getAccessor().invoke(value), spans, out);
          out.append(',');
        }
      } catch (ReflectiveOperationException impossible) {
        throw new AssertionError(impossible);
      }
      out.append(')');
    } else {
      out.append(value == null ? "null" : "\"" + value + "\"");
    }
  }

  @Test
  public void everyFormulaOfTheGoldenReadsAsTheSameTree() throws Exception {
    List<Formula> golden = formulas(GOLDEN);
    assertEquals(953, golden.size());
    for (Formula formula : golden) {
      assertEquals(formula.text(), show(today(formula.text()).orElseThrow(), true),
          show(later(formula.text()).orElseThrow(), true));
    }
  }

  /** The same through the public facade: candidate selection and root-hint projection included. */
  @Test
  public void theFacadeSelectsTheSameRootForEveryResultType() throws Exception {
    for (Formula formula : formulas(GOLDEN)) {
      for (var type : List.of(ExpressionTypes._float, ExpressionTypes.string,
          ExpressionTypes._boolean, ExpressionTypes.object)) {
        assertEquals(type + " " + formula.text(), facade(P4ParserEngine.UBNFC, formula.text(), type),
            facade(P4ParserEngine.TYPE_NEUTRAL, formula.text(), type));
      }
    }
  }

  private static String facade(P4ParserEngine engine, String text, ExpressionTypes type) {
    try {
      var parsed = P4ParserEngine.with(engine, () -> P4PreferredAstMapper.parseDetailed(text, type));
      return parsed.selectionMode() + " " + parsed.ast();
    } catch (IllegalArgumentException rejected) {
      return rejected.getMessage();
    }
  }

  @Test
  public void generatedMixedAndRejectedFormulasAgree() throws Exception {
    compare(formulas(CORPUS), true);
    String larger = System.getProperty("tinyexpression.type.neutral.corpus");
    if (larger != null) compare(formulas(Path.of(larger)), false);
  }

  private static void compare(List<Formula> formulas, boolean marked) {
    int same = 0;
    int fresh = 0;
    int rejected = 0;
    List<String> problems = new ArrayList<>();
    for (Formula formula : formulas) {
      var expected = today(formula.text());
      var actual = later(formula.text());
      if (expected.isPresent()) {
        same++;
        if (actual.isEmpty()) {
          problems.add("rejected: " + formula.text());
        } else if (!show(expected.get(), true).equals(show(actual.get(), true))) {
          problems.add("different tree: " + formula.text());
        }
        continue;
      }
      if (actual.isPresent()) fresh++; else rejected++;
      if (marked && actual.isPresent() != formula.marked()) {
        problems.add("newly readable " + actual.isPresent() + ", marked " + formula.marked()
            + ": " + formula.text());
      }
    }
    System.out.printf("%d formulas: same tree %d, newly readable %d, rejected by both %d%n",
        formulas.size(), same, fresh, rejected);
    assertTrue(problems.size() + " problems: "
        + String.join("\n", problems.subList(0, Math.min(20, problems.size()))), problems.isEmpty());
  }

  /** Every named rule decides some trees; the counts are those of the Rust test and issue #284. */
  @Test
  public void eachHiddenRuleDecidesSomeTrees() throws Exception {
    // These are the trees before the root-hint projection, which UbnfcP4Parse runs after the
    // reader: ROOT_HINT changes none of them, and NUMBER_FIRST also counts the formulas whose
    // projected tree issue #284 found unchanged (386 there).
    Map<HiddenRule, Integer> expected = Map.of(
        HiddenRule.NUMBER_FIRST, 421,
        HiddenRule.IF_IS_ANY, 15,
        HiddenRule.TERNARY_IS_NUMBER, 8,
        HiddenRule.CONDITION_EQUALITY_IS_BOOLEAN, 7,
        HiddenRule.BARE_COMPARISON, 5,
        HiddenRule.ROOT_HINT, 0);
    List<Formula> golden = formulas(GOLDEN);
    for (HiddenRule rule : HiddenRule.values()) {
      int changed = 0;
      for (Formula formula : golden) {
        String without;
        try {
          without = show(TypeNeutralReader.retype(TypeNeutralReader.recognize(formula.text()),
              EnumSet.complementOf(EnumSet.of(rule))).orElseThrow(), false);
        } catch (TypeNeutralReader.TypeDecisionException wrongType) {
          without = "";
        }
        if (!without.equals(show(today(formula.text()).orElseThrow(), false))) changed++;
      }
      assertEquals(rule.id(), (int) expected.get(rule), changed);
    }
  }

  /**
   * Java stops only at the stack of the calling thread, several hundred levels down with either
   * engine. How far exactly depends on what the JIT has compiled, so both get a large stack here:
   * the type-neutral reading must have no limit of its own.
   */
  @Test
  public void nestingIsNotMoreLimitedThanToday() throws Exception {
    List<Throwable> failures = new ArrayList<>();
    Thread deep = new Thread(null, TypeNeutralReaderTest::compareNesting, "nesting", 256L << 20);
    deep.setUncaughtExceptionHandler((thread, failure) -> failures.add(failure));
    deep.start();
    deep.join();
    assertEquals(List.of(), failures);
  }

  private static void compareNesting() {
    for (String[] shape : new String[][] {
        {"(", "1", ")"}, {"(", "'a'", ")"}, {"(", "true", ")"},
        {"if(true){", "1", "}else{0}"}, {"if(true){1}else{", "1", "}"},
        {"if(", "true", "){true}else{false}"}, {"max(", "1", ")"}, {"trim(", "'a'", ")"},
        {"not(", "true", ")"}, {"call f(", "1", ")"}, {"(true?", "1", ":0)"},
        {"match{true->", "1", ",default->0}"}}) {
      for (int depth : new int[] {10, 100, 400}) {
        String text = shape[0].repeat(depth) + shape[1] + shape[2].repeat(depth);
        if (readable(P4ParserEngine.UBNFC, text)) {
          assertTrue(shape[0] + " at " + depth, readable(P4ParserEngine.TYPE_NEUTRAL, text));
        }
      }
    }
  }

  private static boolean readable(P4ParserEngine engine, String text) {
    try {
      return P4ParserEngine.with(engine, () -> P4PreferredAstMapper.parse(text)) != null;
    } catch (RuntimeException | StackOverflowError rejected) {
      return false;
    }
  }

  @Test
  public void aWrongTypeIsReportedWhereItStands() {
    for (String[] sample : new String[][] {
        {"1 + ", "true"}, {"toUpperCase(", "1)"}, {"", "foo(1)"}, {"if(", "1){2}else{3}"},
        {"'😀' + ", "1"}}) {
      var error = assertThrows(TypeNeutralReader.TypeDecisionException.class,
          () -> TypeNeutralReader.read(sample[0] + sample[1]));
      assertEquals(sample[0] + sample[1], sample[0].codePointCount(0, sample[0].length()),
          error.span().start());
    }
    var facade = assertThrows(IllegalArgumentException.class, () -> P4ParserEngine.with(
        P4ParserEngine.TYPE_NEUTRAL, () -> P4PreferredAstMapper.parse("'😀' + 1")));
    assertTrue(facade.getMessage(), facade.getMessage().startsWith("Parse failed at offset 7 ("));
    assertFalse(TypeNeutralReader.read("1 +").isPresent());
  }

  /** #290: after these words the typed grammar said what comes next; the message says it too. */
  @Test
  public void anUnknownNameSaysHowToGoOnAfterAFunctionOrADeclarationWord() {
    for (String[] sample : new String[][] {
        {"sqrt", "unknown name sqrt (a function call is written sqrt(...))"},
        {"var ", "unknown name var (a variable declaration is written var $name ...;)"},
        {"variable", "unknown name variable (a variable declaration is written variable $name ...;)"},
        {"import ", "unknown name import (an import is written import Class#method as name;)"},
        {"absent", "unknown name absent"}}) {
      var error = assertThrows(TypeNeutralReader.TypeDecisionException.class,
          () -> TypeNeutralReader.read(sample[0]));
      assertEquals(sample[1], error.getMessage());
      assertEquals(0, error.span().start());
    }
  }
}
