package org.unlaxer.tinyexpression.p4;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import org.junit.Test;
import org.unlaxer.tinyexpression.parser.ExpressionType;
import org.unlaxer.tinyexpression.parser.ExpressionTypes;

/**
 * One public call recognizes its source once (unlaxer-parser #1147): neither an alternate root nor
 * another result family is tried by reading the input again.
 */
public class P4SingleRootRecognitionTest {
  private static final Path FIXTURES = Path.of("rust/tinyexpression-rs/tests/fixtures");

  private static List<String> accepted() throws Exception {
    var sources = new ArrayList<String>();
    for (String file : List.of("root-family-projection.tsv", "fraud-alert.tsv")) {
      for (String line : Files.readAllLines(FIXTURES.resolve(file))) {
        if (!line.isBlank() && !line.startsWith("#")) sources.add(line.split("\t", -1)[1]);
      }
    }
    // The families a short number prefix used to hide behind a second parse.
    sources.addAll(List.of("1+2*3", "1<2", "$a==$b", "'a'+'b'", "($s as string)", "not(true)"));
    return sources;
  }

  @Test
  public void everyPublicEntryRecognizesAnAcceptedSourceOnce() throws Exception {
    long deadline = 0L;
    var types = new ArrayList<ExpressionType>(
        List.of(ExpressionTypes._float, ExpressionTypes.string, ExpressionTypes._boolean, ExpressionTypes.object));
    types.add(null);
    for (String source : accepted()) {
      for (var engine : P4ParserEngine.values()) {
        assertEquals(engine + " root " + source, 1, count(engine, () -> P4PreferredAstMapper.parse(source)));
        for (var type : types) {
          // A type the source does not have may be rejected, but not by reading it again.
          int count = count(engine, () -> P4PreferredAstMapper.parseDetailed(source, type));
          assertEquals(engine + " " + type + " " + source, 1, count);
          assertEquals(engine + " candidates " + type + " " + source, 1, count(engine, () ->
              P4PreferredAstMapper.parseByAstSimpleNamesDetailed(
                  source, List.of("StringConcatExpr", "BooleanOrExpr", "BinaryExpr", "IfExpr"), deadline)));
        }
      }
    }
  }

  @Test
  public void aRejectedSourceIsNotRetriedUnderAnotherRoot() {
    for (String source : List.of("", "1+", "$名 as string", "1<2@", "if(1==1){1}else{")) {
      assertEquals(source, 1, count(P4ParserEngine.UBNFC, () -> P4PreferredAstMapper.parse(source)));
      assertEquals(source, 1, count(P4ParserEngine.TYPE_NEUTRAL, () -> P4PreferredAstMapper.parse(source)));
      // Classic repeats the same root once to collect the diagnostics it deferred.
      int classic = count(P4ParserEngine.CLASSIC, () -> P4PreferredAstMapper.parse(source));
      assertTrue(source + ": " + classic, classic == 1 || classic == 2);
    }
  }

  @Test
  public void theCounterSeesEveryRecognition() {
    Supplier<Object> twice = () -> {
      P4PreferredAstMapper.parse("1");
      return P4PreferredAstMapper.parse("2");
    };
    for (var engine : P4ParserEngine.values()) assertEquals(2, count(engine, twice));
  }

  private static int count(P4ParserEngine engine, Supplier<?> call) {
    return P4ParserEngine.with(engine, () -> P4RootRecognition.countDuring(call));
  }
}
