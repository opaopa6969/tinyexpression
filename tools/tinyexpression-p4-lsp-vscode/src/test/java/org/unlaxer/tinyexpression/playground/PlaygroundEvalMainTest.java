package org.unlaxer.tinyexpression.playground;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.Test;
import org.unlaxer.tinyexpression.CalculationContext;
import org.unlaxer.tinyexpression.evaluator.javacode.JavaCodeBlockPolicy;
import org.unlaxer.tinyexpression.loader.FormulaInfoAdditionalFields;
import org.unlaxer.tinyexpression.loader.model.FormulaInfo;
import org.unlaxer.tinyexpression.loader.model.FormulaInfoList;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

/** The evaluation process of the playground webview (issue #217). */
public class PlaygroundEvalMainTest {

  private static final ObjectMapper JSON = new ObjectMapper();
  private static final Path FORMULA_INFO_69 =
      Path.of("..", "..", "src", "test", "resources", "formulaInfo-test", "69", "formulaInfo.txt");

  private final ByteArrayOutputStream out = new ByteArrayOutputStream();
  private final ByteArrayOutputStream err = new ByteArrayOutputStream();

  @After
  public void resetPolicy() {
    JavaCodeBlockPolicy.reset();
    System.clearProperty("playground.eval.ran");
  }

  @Test
  public void runsTheCodeBlocksOfFormulaInfo69LikeFormulaInfoList() throws Exception {
    String document = Files.readString(FORMULA_INFO_69);
    ObjectNode request = JSON.createObjectNode().put("operation", "runContext");
    request.put("document", document);

    assertEquals(0, run(List.of(PlaygroundEvalMain.ALLOW_ARGUMENT), message(7, request)));

    JsonNode answer = answers().get(0);
    assertEquals(7, answer.path("id").asInt());
    JsonNode response = answer.path("response");
    assertTrue(response.toString(), response.path("ok").asBoolean());
    assertEquals("java", response.path("evaluator").asText());
    assertTrue(response.path("codeBlocks").path("executed").asBoolean());
    List<String> actual = new ArrayList<>();
    for (JsonNode formula : response.path("formulas")) {
      actual.add(formula.path("info").path("calculatorName").asText() + "="
          + sameNumberText(formula.path("value").path("value").asText()));
    }
    List<String> expected = formulaInfoListResults(document);
    assertFalse(expected.isEmpty());
    assertEquals(expected, actual);
  }

  private static List<String> formulaInfoListResults(String document) throws Exception {
    JavaCodeBlockPolicy.setEnabled(true);
    FormulaInfoList list = FormulaInfoList.parse(document,
        new FormulaInfoAdditionalFields("siteId", info -> info.calculatorName),
        Thread.currentThread().getContextClassLoader()).get();
    List<String> results = new ArrayList<>();
    for (FormulaInfo info : list.get()) {
      CalculationContext context = CalculationContext.newConcurrentContext();
      info.calculator().before(context);
      results.add(info.calculatorName + "="
          + sameNumberText(String.valueOf(info.calculator().apply(context))));
      info.calculator().after(context);
    }
    JavaCodeBlockPolicy.reset();
    return results;
  }

  /** The contract writes the float 1 as "1" (the Rust Display), {@code String.valueOf} as "1.0". */
  private static String sameNumberText(String value) {
    return value.endsWith(".0") ? value.substring(0, value.length() - 2) : value;
  }

  @Test
  public void refusesToStartWithoutThePermission() throws Exception {
    assertEquals(PlaygroundEvalMain.EXIT_USAGE, run(List.of(), message(1, marksItself())));
    assertEquals("", out.toString(StandardCharsets.UTF_8));
    assertEquals("no Java code may run", null, System.getProperty("playground.eval.ran"));

    assertEquals(0, run(List.of(PlaygroundEvalMain.ALLOW_ARGUMENT), message(1, marksItself())));
    assertEquals("the same request runs once it is allowed", "yes",
        System.getProperty("playground.eval.ran"));
  }

  @Test
  public void answersInOrderAndReportsFailures() throws Exception {
    assertEquals(0, run(List.of(PlaygroundEvalMain.ALLOW_ARGUMENT),
        message(1, formula("1+2")) + "\n" + message(2, formula("(1+2")) + message(3, formula("'日本'"))));
    List<JsonNode> answers = answers();
    assertEquals(3, answers.size());
    assertEquals("3.0", answers.get(0).path("response").path("text").asText());
    assertEquals("create", answers.get(1).path("response").path("stage").asText());
    assertEquals(3, answers.get(2).path("id").asInt());
  }

  @Test
  public void usageErrorsEndTheProcess() throws Exception {
    String allow = PlaygroundEvalMain.ALLOW_ARGUMENT;
    assertEquals(PlaygroundEvalMain.EXIT_USAGE, run(List.of(allow, "--unknown"), ""));
    assertEquals(PlaygroundEvalMain.EXIT_USAGE, run(List.of(allow, "--timeout-millis=0"), ""));
    assertEquals(PlaygroundEvalMain.EXIT_USAGE, run(List.of(allow), "not json\n"));
    assertEquals(PlaygroundEvalMain.EXIT_USAGE, run(List.of(allow), "{\"id\":\"1\",\"request\":{}}\n"));
    assertEquals("", out.toString(StandardCharsets.UTF_8));
  }

  /** A real process: printing does not break the protocol, an endless block ends the process. */
  @Test
  public void aProcessSurvivesPrintingAndEndsOnATimeout() throws Exception {
    Process process = new ProcessBuilder(
        Path.of(System.getProperty("java.home"), "bin", "java").toString(), "--enable-preview", "-cp",
        System.getProperty("java.class.path"), PlaygroundEvalMain.class.getName(),
        PlaygroundEvalMain.ALLOW_ARGUMENT, "--timeout-millis=4000")
        .redirectError(ProcessBuilder.Redirect.DISCARD).start();
    try {
      String printing = block("System.out.println(\"noise\"); return true;");
      String endless = block("while (true) { Thread.onSpinWait(); }");
      process.getOutputStream().write((message(1, formula(printing)) + message(2, formula(endless)))
          .getBytes(StandardCharsets.UTF_8));
      process.getOutputStream().flush();
      String text = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
      assertTrue(process.waitFor(30, TimeUnit.SECONDS));
      String[] lines = text.strip().split("\n");
      assertEquals(text, 2, lines.length);
      assertEquals("1.0", JSON.readTree(lines[0]).path("response").path("text").asText());
      assertEquals("timeout", JSON.readTree(lines[1]).path("response").path("stage").asText());
      assertEquals(PlaygroundEvalMain.EXIT_TIMED_OUT, process.exitValue());
    } finally {
      process.destroyForcibly();
    }
  }

  private static ObjectNode marksItself() {
    return formula(block("System.setProperty(\"playground.eval.ran\", \"yes\"); return true;"));
  }

  private static String block(String body) {
    return "```java:Probe\nimport org.unlaxer.tinyexpression.CalculationContext;\n"
        + "public class Probe {\n  public boolean check(CalculationContext context, String text) {\n    "
        + body + "\n  }\n}\n```\nimport Probe#check as probe;\n"
        + "if(external returning as boolean probe('a')){1}else{0}";
  }

  private static ObjectNode formula(String text) {
    return JSON.createObjectNode().put("operation", "evalContext").put("formula", text);
  }

  private static String message(int id, ObjectNode request) {
    ObjectNode message = JSON.createObjectNode().put("id", id);
    message.set("request", request);
    return message + "\n";
  }

  private int run(List<String> args, String input) throws Exception {
    out.reset();
    err.reset();
    return PlaygroundEvalMain.run(args, new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
        new PrintStream(out, true, StandardCharsets.UTF_8), new PrintStream(err, true, StandardCharsets.UTF_8));
  }

  private List<JsonNode> answers() throws Exception {
    List<JsonNode> answers = new ArrayList<>();
    for (String line : out.toString(StandardCharsets.UTF_8).split("\n")) {
      answers.add(JSON.readTree(line));
    }
    return answers;
  }
}
