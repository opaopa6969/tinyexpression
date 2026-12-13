package org.unlaxer.tinyexpression.dap.p4;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.unlaxer.tinyexpression.protocol.WireClient;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Issue #265: the debug adapter launches a program built by {@code tinyexpression-aot} and
 * stops at the formula that failed, over the real protocol (the adapter runs in its own JVM,
 * {@link TinyExpressionP4DapLauncherExt}). The program is a stand-in with a real
 * {@code artifact.json}, and, when {@code TINYEXPRESSION_AOT_COMMAND} names a built
 * {@code tinyexpression-aot}, a real {@code build-document} program.
 */
public class AotDebugProtocolTest {

  /** "fails" is on lines 6-7 (1-based); the description before it is not ASCII. */
  private static final String DOCUMENT = "calculatorName:ok\n"
      + "formula:\n"
      + "1+2\n"
      + "---END_OF_PART---\n"
      + "calculatorName:fails\n"
      + "description:あ\n"
      + "formula:\n"
      + "import sample.Missing#call as call;\n"
      + "external returning as number call()\n"
      + "---END_OF_PART---\n";

  private Path work;
  private WireClient client;

  @Before
  public void setUp() throws IOException {
    assumeTrue("the stand-in program is a POSIX shell script",
        !System.getProperty("os.name").startsWith("Windows"));
    work = Files.createTempDirectory("tinyexpression-dap-aot-test-");
  }

  @After
  public void tearDown() throws IOException {
    if (client != null) client.close();
    if (work != null) {
      try (var walk = Files.walk(work)) {
        walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
      }
    }
  }

  private Path source(String text) throws IOException {
    Path source = work.resolve("demo.fi");
    Files.writeString(source, text, StandardCharsets.UTF_8);
    return source;
  }

  /** An output directory as tinyexpression-aot writes it, with a program that answers {@code response}. */
  private Path fakeProgram(String format, String digestField, String source, String response, int exit)
      throws IOException {
    Path directory = work.resolve("out");
    Files.createDirectories(directory);
    JsonObject manifest = new JsonObject();
    manifest.addProperty("format", format);
    manifest.addProperty("status", "complete");
    manifest.addProperty(digestField, AotProgramSession.sha256(source));
    Files.writeString(directory.resolve("artifact.json"), manifest.toString());
    Files.writeString(directory.resolve("response.json"), response);
    Path program = directory.resolve("program");
    Files.writeString(program, String.join("\n",
        "#!/bin/sh",
        "dir='" + directory + "'",
        "cat > \"$dir/request.json\"",
        "cat \"$dir/response.json\"",
        "exit " + exit,
        ""));
    Files.setPosixFilePermissions(program, PosixFilePermissions.fromString("rwx------"));
    return directory;
  }

  private JsonObject start() throws IOException {
    client = WireClient.start(TinyExpressionP4DapLauncherExt.class.getName(), false, Map.of(),
        work.resolve("adapter.err"));
    JsonObject initialize = client.dap("initialize",
        json("{\"adapterID\":\"tinyexpression-p4\",\"linesStartAt1\":true,\"columnsStartAt1\":true}"));
    assertTrue(initialize.toString(), initialize.get("success").getAsBoolean());
    return initialize.getAsJsonObject("body");
  }

  private JsonObject launch(Path program, Path aotProgram, String extra) {
    return client.dap("launch", json("{\"program\":" + quote(program.toString())
        + ",\"aotProgram\":" + quote(aotProgram.toString()) + extra + "}"));
  }

  private static JsonObject json(String text) {
    return JsonParser.parseString(text).getAsJsonObject();
  }

  private static String quote(String text) {
    return new com.google.gson.JsonPrimitive(text).toString();
  }

  private static final String FAILED = "{\"ok\":false,\"formulas\":["
      + "{\"info\":{\"calculatorName\":\"ok\"},\"value\":{\"type\":\"float\",\"value\":3.0}},"
      + "{\"info\":{\"calculatorName\":\"fails\"},\"error\":{\"kind\":\"ClassNotFoundException\",\"message\":\"sample.Missing\"}}]}";

  @Test
  public void aFailedFormulaStopsTheSessionAtItsPlace() throws Exception {
    Path source = source(DOCUMENT);
    Path out = fakeProgram(AotProgramSession.DOCUMENT_FORMAT, "documentSha256", DOCUMENT, FAILED, 5);
    JsonObject capabilities = start();
    assertTrue(capabilities.get("supportsSetVariable").getAsBoolean());

    JsonObject launched = launch(source, out, ",\"variables\":{\"rate\":2,\"member\":true}");
    assertTrue(launched.toString(), launched.get("success").getAsBoolean());
    // What this session cannot do is withdrawn before it is configured.
    JsonObject withdrawn = client.await(WireClient.event("capabilities"), Duration.ofSeconds(30), "capabilities event")
        .getAsJsonObject("body").getAsJsonObject("capabilities");
    assertFalse(withdrawn.get("supportsSetVariable").getAsBoolean());
    assertFalse(withdrawn.get("supportsEvaluateForHovers").getAsBoolean());
    assertFalse(withdrawn.get("supportsStepBack").getAsBoolean());
    assertFalse(withdrawn.get("supportsConditionalBreakpoints").getAsBoolean());
    assertTrue(withdrawn.get("supportsExceptionInfoRequest").getAsBoolean());
    assertTrue(withdrawn.get("supportsTerminateRequest").getAsBoolean());
    client.await(WireClient.event("initialized"), Duration.ofSeconds(30), "initialized event");

    JsonObject breakpoints = client.dap("setBreakpoints", json("{\"source\":{\"path\":" + quote(source.toString())
        + "},\"breakpoints\":[{\"line\":3}]}"));
    assertFalse(breakpoints.getAsJsonObject("body").getAsJsonArray("breakpoints").get(0)
        .getAsJsonObject().get("verified").getAsBoolean());
    assertTrue(client.dap("configurationDone", null).get("success").getAsBoolean());

    JsonObject stopped = client.await(WireClient.event("stopped"), Duration.ofSeconds(30), "stopped event")
        .getAsJsonObject("body");
    assertEquals("exception", stopped.get("reason").getAsString());
    assertEquals("ClassNotFoundException: sample.Missing", stopped.get("text").getAsString());

    JsonObject frame = client.dap("stackTrace", json("{\"threadId\":1}")).getAsJsonObject("body")
        .getAsJsonArray("stackFrames").get(0).getAsJsonObject();
    assertEquals(source.toString(), frame.getAsJsonObject("source").get("path").getAsString());
    assertEquals(8, frame.get("line").getAsInt());
    assertEquals(1, frame.get("column").getAsInt());
    assertEquals(9, frame.get("endLine").getAsInt());
    assertEquals("external returning as number call()".length() + 1, frame.get("endColumn").getAsInt());
    assertTrue(frame.get("name").getAsString().startsWith("fails"));

    JsonObject info = client.dap("exceptionInfo", json("{\"threadId\":1}")).getAsJsonObject("body");
    assertEquals("ClassNotFoundException", info.get("exceptionId").getAsString());
    String variables = client.dap("variables", json("{\"variablesReference\":1}")).toString();
    assertTrue(variables, variables.contains("\"errorKind\"") && variables.contains("sample.Missing"));

    // Not supported here: answered with an error, not silently ignored.
    for (String command : List.of("next", "evaluate", "setVariable")) {
      JsonObject refused = client.dap(command, json("{\"threadId\":1,\"expression\":\"1\","
          + "\"variablesReference\":1,\"name\":\"$rate\",\"value\":\"3\"}"));
      assertFalse(command, refused.get("success").getAsBoolean());
    }

    assertTrue(client.dap("continue", json("{\"threadId\":1}")).get("success").getAsBoolean());
    JsonObject exited = client.await(WireClient.event("exited"), Duration.ofSeconds(30), "exited event");
    assertEquals(5, exited.getAsJsonObject("body").get("exitCode").getAsInt());
    client.await(WireClient.event("terminated"), Duration.ofSeconds(30), "terminated event");

    // The request carried the launch variables.
    String request = Files.readString(out.resolve("request.json"));
    JsonObject sent = json(request);
    assertEquals(2, sent.getAsJsonArray("variables").size());
    assertTrue(request, request.contains("\"name\":\"rate\",\"type\":\"float\",\"value\":\"2"));
  }

  @Test
  public void aSuccessfulRunTerminatesWithoutStopping() throws Exception {
    Path source = source(DOCUMENT);
    Path out = fakeProgram(AotProgramSession.DOCUMENT_FORMAT, "documentSha256", DOCUMENT,
        "{\"ok\":true,\"formulas\":[]}", 0);
    start();
    assertTrue(launch(source, out, ",\"calculatorName\":\"ok\"").get("success").getAsBoolean());
    client.dap("configurationDone", null);
    JsonObject exited = client.await(WireClient.event("exited"), Duration.ofSeconds(30), "exited event");
    assertEquals(0, exited.getAsJsonObject("body").get("exitCode").getAsInt());
    client.await(WireClient.event("terminated"), Duration.ofSeconds(30), "terminated event");
    assertTrue(client.all(WireClient.event("stopped")).isEmpty());
    assertEquals(List.of("ok"), List.of(json(Files.readString(out.resolve("request.json")))
        .getAsJsonArray("calculators").get(0).getAsString()));
  }

  @Test
  public void aProgramBuiltFromAnotherTextIsNotLaunched() throws Exception {
    Path source = source(DOCUMENT + "\n");
    Path out = fakeProgram(AotProgramSession.DOCUMENT_FORMAT, "documentSha256", DOCUMENT, FAILED, 5);
    start();
    JsonObject launched = launch(source, out, "");
    assertFalse(launched.get("success").getAsBoolean());
    assertTrue(launched.toString(), launched.toString().contains("different text"));
    assertFalse(Files.exists(out.resolve("request.json")));
  }

  @Test
  public void aSourceProgramFailureIsLocatedAtItsExpression() throws Exception {
    String text = "```rust:Demo\nfn x() {}\n```\n\nあ + 1\n";
    Path source = source(text);
    Path out = fakeProgram(AotProgramSession.SOURCE_FORMAT, "sourceSha256", text,
        "{\"ok\":false,\"stage\":\"apply\",\"error\":{\"kind\":\"ArithmeticException\",\"message\":\"boom\"}}", 5);
    start();
    assertTrue(launch(source, out, "").get("success").getAsBoolean());
    client.dap("configurationDone", null);
    client.await(WireClient.event("stopped"), Duration.ofSeconds(30), "stopped event");
    JsonObject frame = client.dap("stackTrace", json("{\"threadId\":1}")).getAsJsonObject("body")
        .getAsJsonArray("stackFrames").get(0).getAsJsonObject();
    assertEquals(5, frame.get("line").getAsInt());
    assertEquals(1, frame.get("column").getAsInt());
  }

  @Test
  public void aProgramOverTheTimeLimitIsStopped() throws Exception {
    Path source = source(DOCUMENT);
    Path out = fakeProgram(AotProgramSession.DOCUMENT_FORMAT, "documentSha256", DOCUMENT, FAILED, 5);
    Files.writeString(out.resolve("program"), "#!/bin/sh\necho $$ > '" + out + "/pid'\nexec sleep 60\n");
    start();
    assertTrue(launch(source, out, ",\"timeoutMillis\":500").get("success").getAsBoolean());
    client.dap("configurationDone", null);
    String output = client.await(m -> WireClient.event("output").test(m)
        && m.getAsJsonObject("body").get("output").getAsString().startsWith("Timeout"),
        Duration.ofSeconds(30), "timeout output").toString();
    assertTrue(output, output.contains("500 ms"));
    client.await(WireClient.event("terminated"), Duration.ofSeconds(30), "terminated event");
    long pid = Long.parseLong(Files.readString(out.resolve("pid")).strip());
    assertFalse(ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false));
  }

  /** A real build-document program, when the build provides tinyexpression-aot. */
  @Test
  public void theRealProgramStopsAtTheFailingFormula() throws Exception {
    String command = System.getenv("TINYEXPRESSION_AOT_COMMAND");
    assumeTrue("set TINYEXPRESSION_AOT_COMMAND to a built tinyexpression-aot", command != null && !command.isBlank());
    Path source = source(DOCUMENT);
    Path out = work.resolve("real");
    Process build = new ProcessBuilder(command, "build-document", "--allow-compiler", "--out",
        out.toString(), source.toString())
        .redirectErrorStream(true).redirectOutput(work.resolve("build.log").toFile()).start();
    assertTrue("build-document did not finish", build.waitFor(10, TimeUnit.MINUTES));
    assertEquals(Files.readString(work.resolve("build.log")), 0, build.exitValue());

    start();
    assertTrue(launch(source, out, "").get("success").getAsBoolean());
    client.await(WireClient.event("capabilities"), Duration.ofSeconds(30), "capabilities event");
    client.dap("configurationDone", null);
    JsonObject stopped = client.await(WireClient.event("stopped"), Duration.ofMinutes(1), "stopped event")
        .getAsJsonObject("body");
    assertEquals("exception", stopped.get("reason").getAsString());
    JsonObject frame = client.dap("stackTrace", json("{\"threadId\":1}")).getAsJsonObject("body")
        .getAsJsonArray("stackFrames").get(0).getAsJsonObject();
    assertEquals(8, frame.get("line").getAsInt());
    assertTrue(frame.get("name").getAsString().startsWith("fails"));
  }
}
