package org.unlaxer.tinyexpression.lsp.p4;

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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.unlaxer.tinyexpression.loader.model.FormulaInfoSourceDocument;
import org.unlaxer.tinyexpression.protocol.WireClient;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Issue #265: Rust compile errors as LSP diagnostics, over the real protocol. The language
 * server runs in its own JVM ({@link TinyExpressionP4LspLauncherExt}); the compiler is a
 * recording stand-in for {@code tinyexpression-aot} (and, when
 * {@code TINYEXPRESSION_AOT_COMMAND} names a built {@code tinyexpression-aot}, the real one
 * with the real {@code rustc}).
 */
public class AotCompilerDiagnosticsProtocolTest {

  private static final String URI = "file:///work/demo.tinyexp";
  /** The emoji is one code point but two UTF-16 units: the columns after it differ. */
  private static final String BROKEN = "```rust:Demo\n"
      + "use tinyexpression_rs::runtime::bindings::{ClassBindings,BindingError};\n"
      + "pub fn register(c: &mut ClassBindings) -> Result<(), BindingError> { c.bind::<(), f32, _>(\"answer\", |_, ()| Ok(42.0)) }\n"
      + "fn broken() -> u8 { /*😀*/ \"x\" }\n"
      + "```\n"
      + "import Demo#answer as answer; external returning as number answer()";

  private Path work;
  private WireClient client;

  @Before
  public void setUp() throws IOException {
    assumeTrue("the stand-in compiler is a POSIX shell script",
        !System.getProperty("os.name").startsWith("Windows"));
    work = Files.createTempDirectory("tinyexpression-lsp-aot-test-");
  }

  @After
  public void tearDown() throws IOException {
    List<String> left = List.of();
    if (client != null) {
      try {
        client.request("shutdown", null);
        client.notify("exit", null);
      } catch (RuntimeException | AssertionError gone) {
        // the server was already stopped or refused initialize
      }
      client.close();
      client = null;
      left = sessionDirectories();
    }
    if (work != null) {
      try (var walk = Files.walk(work)) {
        walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
      }
    }
    assertEquals("the server left its session directory", List.of(), left);
  }

  /** The server's temporary directory: its session directory (with the runtime cache) goes here. */
  private Path serverTemp() {
    return work.resolve("server-tmp");
  }

  private List<String> sessionDirectories() throws IOException {
    if (!Files.isDirectory(serverTemp())) return List.of();
    try (var entries = Files.list(serverTemp())) {
      return entries.map(p -> p.getFileName().toString())
          .filter(name -> name.startsWith("tinyexpression-lsp-aot-")).toList();
    }
  }

  // ── the stand-in compiler ──

  /**
   * Logs "start PID" and "end PID", keeps the compiled text, sleeps while {@code sleep} exists,
   * then prints {@code response.json}.
   */
  private Path fakeCompiler() throws IOException {
    Path script = work.resolve("fake-aot");
    Files.writeString(script, String.join("\n",
        "#!/bin/sh",
        "dir='" + work + "'",
        "echo \"start $$ $*\" >> \"$dir/log\"",
        "for a in \"$@\"; do last=$a; done",
        "cp \"$last\" \"$dir/input-$$.tiny\"",
        "while [ -f \"$dir/sleep\" ]; do sleep 0.1; done",
        "echo \"end $$\" >> \"$dir/log\"",
        "cat \"$dir/response.json\"",
        ""));
    Files.setPosixFilePermissions(script, PosixFilePermissions.fromString("rwx------"));
    Files.writeString(work.resolve("response.json"), "{\"ok\":true}");
    return script;
  }

  private List<String> log() throws IOException {
    Path log = work.resolve("log");
    return Files.exists(log) ? Files.readAllLines(log) : List.of();
  }

  private long startedPid(int index) throws IOException {
    return Long.parseLong(log().stream().filter(l -> l.startsWith("start ")).toList()
        .get(index).split(" ")[1]);
  }

  private static void awaitGone(long pid) throws InterruptedException {
    long deadline = System.nanoTime() + Duration.ofSeconds(10).toNanos();
    while (ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false)) {
      if (System.nanoTime() > deadline) throw new AssertionError("process " + pid + " is still running");
      Thread.sleep(50);
    }
  }

  private void awaitLog(String prefix, int count) throws Exception {
    long deadline = System.nanoTime() + Duration.ofSeconds(30).toNanos();
    while (log().stream().filter(l -> l.startsWith(prefix)).count() < count) {
      if (System.nanoTime() > deadline) throw new AssertionError("log " + log());
      Thread.sleep(50);
    }
  }

  // ── protocol ──

  private JsonObject start(JsonElement aotOption) throws IOException {
    Files.createDirectories(serverTemp());
    client = WireClient.start(TinyExpressionP4LspLauncherExt.class.getName(), true, Map.of(),
        work.resolve("server.err"), List.of("-Djava.io.tmpdir=" + serverTemp()));
    JsonObject options = new JsonObject();
    if (aotOption != null) options.add(AotCompilerDiagnostics.OPTION, aotOption);
    JsonObject params = json("{\"processId\":null,\"rootUri\":null,\"capabilities\":{}}");
    params.add("initializationOptions", options);
    JsonObject response = client.request("initialize", params);
    if (response.has("result")) client.notify("initialized", new JsonObject());
    return response;
  }

  private JsonObject enabled(Path command, Long timeoutMillis) {
    JsonObject option = new JsonObject();
    option.addProperty("enabled", true);
    option.addProperty("command", command.toString());
    if (timeoutMillis != null) option.addProperty("timeoutMillis", timeoutMillis);
    return option;
  }

  private void open(String text, int version) {
    JsonObject document = new JsonObject();
    document.addProperty("uri", URI);
    document.addProperty("languageId", "tinyexpression");
    document.addProperty("version", version);
    document.addProperty("text", text);
    JsonObject params = new JsonObject();
    params.add("textDocument", document);
    client.notify("textDocument/didOpen", params);
  }

  private void change(String text, int version) {
    JsonObject params = json("{\"textDocument\":{\"uri\":\"" + URI + "\",\"version\":" + version + "}}");
    JsonArray changes = new JsonArray();
    JsonObject change = new JsonObject();
    change.addProperty("text", text);
    changes.add(change);
    params.add("contentChanges", changes);
    client.notify("textDocument/didChange", params);
  }

  private void save() {
    client.notify("textDocument/didSave", json("{\"textDocument\":{\"uri\":\"" + URI + "\"}}"));
  }

  private static boolean isPublish(JsonObject message) {
    return "textDocument/publishDiagnostics".equals(WireClient.text(message, "method"))
        && URI.equals(message.getAsJsonObject("params").get("uri").getAsString());
  }

  private static List<JsonObject> compilerDiagnostics(JsonObject publish) {
    List<JsonObject> found = new ArrayList<>();
    for (JsonElement d : publish.getAsJsonObject("params").getAsJsonArray("diagnostics")) {
      if (AotCompilerDiagnostics.SOURCE.equals(WireClient.text(d.getAsJsonObject(), "source"))) {
        found.add(d.getAsJsonObject());
      }
    }
    return found;
  }

  private JsonObject awaitCompilerPublish(Duration timeout) {
    return client.await(m -> isPublish(m) && !compilerDiagnostics(m).isEmpty(), timeout,
        "publishDiagnostics with compiler diagnostics");
  }

  private static JsonObject json(String text) {
    return JsonParser.parseString(text).getAsJsonObject();
  }

  /** A CB101 answer whose primary span is {@code needle} in {@code text} (code points). */
  private static String cb101(String text, String needle) {
    int utf16 = text.indexOf(needle);
    int start = text.codePointCount(0, utf16);
    int end = start + needle.codePointCount(0, needle.length());
    return "{\"ok\":false,\"stage\":\"build\",\"diagnostics\":["
        + "{\"code\":\"CB101\",\"origin\":\"compiler\",\"message\":\"mismatched types\","
        + "\"compilerCode\":{\"code\":\"E0308\"},\"locations\":["
        + "{\"file\":\"blocks/block_0.rs\",\"origin\":\"source\",\"primary\":false,\"span\":[" + (start - 6) + "," + (start - 4) + "]},"
        + "{\"file\":\"blocks/block_0.rs\",\"origin\":\"source\",\"primary\":true,\"span\":[" + start + "," + end + "]}]},"
        + "{\"code\":\"CB101\",\"origin\":\"compiler\",\"message\":\"aborting due to 1 previous error\",\"locations\":[]}]}";
  }

  private static void assertRange(JsonObject diagnostic, int line, int character, int endCharacter) {
    JsonObject range = diagnostic.getAsJsonObject("range");
    assertEquals(line, range.getAsJsonObject("start").get("line").getAsInt());
    assertEquals(character, range.getAsJsonObject("start").get("character").getAsInt());
    assertEquals(line, range.getAsJsonObject("end").get("line").getAsInt());
    assertEquals(endCharacter, range.getAsJsonObject("end").get("character").getAsInt());
  }

  // ── tests ──

  @Test
  public void withoutPermissionTheCompilerIsNeverStarted() throws Exception {
    Path compiler = fakeCompiler();
    JsonObject disabled = new JsonObject();
    disabled.addProperty("enabled", false);
    disabled.addProperty("command", compiler.toString());
    for (JsonElement option : new JsonElement[] {null, disabled}) {
      JsonObject result = start(option).getAsJsonObject("result");
      JsonObject aot = result.getAsJsonObject("capabilities").getAsJsonObject("experimental")
          .getAsJsonObject(AotCompilerDiagnostics.OPTION);
      assertFalse(aot.get("enabled").getAsBoolean());
      assertFalse(aot.get("startsCompiler").getAsBoolean());
      open(BROKEN, 1);
      client.await(AotCompilerDiagnosticsProtocolTest::isPublish, Duration.ofSeconds(30), "publishDiagnostics");
      save();
      change(BROKEN + " ", 2);
      save();
      client.request("shutdown", null);
      client.close();
      client = null;
      assertEquals(List.of(), log());
    }
  }

  @Test
  public void anInvalidOptionIsRejectedAtInitialize() throws Exception {
    JsonObject response = start(json("{\"enabled\":true}"));
    assertTrue(response.toString(), response.has("error"));
    assertEquals(-32602, response.getAsJsonObject("error").get("code").getAsInt());
    assertEquals(List.of(), log());
  }

  @Test
  public void compileErrorsArePublishedAtTheirPlaceInTheSource() throws Exception {
    Path compiler = fakeCompiler();
    Files.writeString(work.resolve("response.json"), cb101(BROKEN, "\"x\""));
    JsonObject aot = start(enabled(compiler, null)).getAsJsonObject("result")
        .getAsJsonObject("capabilities").getAsJsonObject("experimental")
        .getAsJsonObject(AotCompilerDiagnostics.OPTION);
    assertTrue(aot.get("enabled").getAsBoolean());
    assertTrue(aot.get("startsCompiler").getAsBoolean());
    assertEquals(180_000, aot.get("timeoutMillis").getAsLong());

    open(BROKEN, 1);
    JsonObject publish = awaitCompilerPublish(Duration.ofSeconds(30));
    assertEquals(1, publish.getAsJsonObject("params").get("version").getAsInt());
    List<JsonObject> diagnostics = compilerDiagnostics(publish);
    assertEquals(diagnostics.toString(), 1, diagnostics.size());
    JsonObject diagnostic = diagnostics.get(0);
    assertEquals("CB101", diagnostic.get("code").getAsString());
    assertEquals("mismatched types [E0308]", diagnostic.get("message").getAsString());
    assertEquals(1, diagnostic.get("severity").getAsInt());
    // Line 3: `fn broken() -> u8 { /*😀*/ "x" }`; "x" starts after 27 UTF-16 units.
    String line = BROKEN.split("\n")[3];
    int column = line.indexOf("\"x\"");
    assertEquals(27, column);
    assertRange(diagnostic, 3, column, column + 3);
    JsonObject related = diagnostic.getAsJsonArray("relatedInformation").get(0).getAsJsonObject();
    assertEquals(URI, related.getAsJsonObject("location").get("uri").getAsString());
    // The compiler got exactly the document, the permission and a fresh output directory.
    String invocation = log().get(0);
    assertTrue(invocation, invocation.contains(" build --allow-rust-code --runtime-cache "));
    assertTrue(invocation, invocation.contains(" --out "));
    try (var inputs = Files.list(work)) {
      Path input = inputs.filter(p -> p.getFileName().toString().startsWith("input-")).findFirst().orElseThrow();
      assertEquals(BROKEN, Files.readString(input, StandardCharsets.UTF_8));
    }
  }

  @Test
  public void eachFormulaOfADocumentIsBuiltAndLocatedInTheDocument() throws Exception {
    String document = "calculatorName:first\nformula:\n1+2\n---END_OF_PART---\n"
        + "calculatorName:second\ndescription:あい\nformula:\n" + BROKEN + "\n---END_OF_PART---\n";
    FormulaInfoSourceDocument.Section second = FormulaInfoSourceDocument.parse(document).sections().get(1);
    Path compiler = fakeCompiler();
    Files.writeString(work.resolve("response.json"), cb101(second.debugSource(), "\"x\""));
    start(enabled(compiler, null));
    open(document, 1);
    JsonObject diagnostic = compilerDiagnostics(awaitCompilerPublish(Duration.ofSeconds(30))).get(0);
    int lineNumber = List.of(document.split("\n")).indexOf("fn broken() -> u8 { /*😀*/ \"x\" }");
    assertEquals(10, lineNumber);
    assertRange(diagnostic, lineNumber, 27, 30);
    // Only the formula with a Rust code block is compiled.
    assertEquals(1, log().stream().filter(l -> l.startsWith("start ")).count());
  }

  @Test
  public void anEditCancelsTheBuildAndItsResultIsNeverPublished() throws Exception {
    Path compiler = fakeCompiler();
    Files.writeString(work.resolve("response.json"), cb101(BROKEN, "\"x\""));
    Files.writeString(work.resolve("sleep"), "");
    start(enabled(compiler, null));
    open(BROKEN, 1);
    awaitLog("start ", 1);
    long first = startedPid(0);

    String edited = BROKEN + " + 1";
    change(edited, 2);
    awaitGone(first);
    Files.delete(work.resolve("sleep"));
    client.await(m -> isPublish(m) && m.getAsJsonObject("params").has("version")
        && m.getAsJsonObject("params").get("version").getAsInt() == 2, Duration.ofSeconds(30), "publish of version 2");
    Thread.sleep(1500);
    assertFalse("a cancelled build finished: " + log(), log().contains("end " + first));
    assertTrue(client.all(m -> isPublish(m) && !compilerDiagnostics(m).isEmpty()).isEmpty());

    // Saving builds the current text; its result carries that version.
    Files.writeString(work.resolve("response.json"), cb101(edited, "\"x\""));
    save();
    JsonObject publish = awaitCompilerPublish(Duration.ofSeconds(30));
    assertEquals(2, publish.getAsJsonObject("params").get("version").getAsInt());

    // The next edit drops that result: the text it described is gone.
    change(edited + " + 2", 3);
    JsonObject next = client.await(m -> isPublish(m)
        && m.getAsJsonObject("params").get("version").getAsInt() == 3, Duration.ofSeconds(30), "publish of version 3");
    assertEquals(List.of(), compilerDiagnostics(next));
  }

  @Test
  public void aBuildOverTheTimeLimitIsStoppedAndReported() throws Exception {
    Path compiler = fakeCompiler();
    Files.writeString(work.resolve("sleep"), "");
    start(enabled(compiler, 1000L));
    open(BROKEN, 1);
    JsonObject diagnostic = compilerDiagnostics(awaitCompilerPublish(Duration.ofSeconds(30))).get(0);
    assertEquals("AOT_TIMEOUT", diagnostic.get("code").getAsString());
    assertEquals(2, diagnostic.get("severity").getAsInt());
    assertRange(diagnostic, 0, 0, "```rust:Demo".length());
    awaitGone(startedPid(0));
    assertFalse(log().stream().anyMatch(l -> l.startsWith("end ")));
  }

  @Test
  public void shutdownStopsARunningBuild() throws Exception {
    Path compiler = fakeCompiler();
    Files.writeString(work.resolve("sleep"), "");
    start(enabled(compiler, null));
    open(BROKEN, 1);
    awaitLog("start ", 1);
    client.request("shutdown", null);
    awaitGone(startedPid(0));
  }

  @Test
  public void anExitWithoutShutdownStillRemovesTheSessionDirectory() throws Exception {
    Path compiler = fakeCompiler();
    Files.writeString(work.resolve("response.json"), cb101(BROKEN, "\"x\""));
    start(enabled(compiler, null));
    open(BROKEN, 1);
    awaitCompilerPublish(Duration.ofSeconds(30));
    assertEquals(1, sessionDirectories().size());
    client.close(); // the editor went away: stdin closed, then a normal termination
    client = null;
    assertEquals(List.of(), sessionDirectories());
  }

  /** The real tinyexpression-aot and rustc, when the build provides them. */
  @Test
  public void theRealCompilerErrorIsLocatedInTheSource() throws Exception {
    String command = System.getenv("TINYEXPRESSION_AOT_COMMAND");
    assumeTrue("set TINYEXPRESSION_AOT_COMMAND to a built tinyexpression-aot", command != null && !command.isBlank());
    start(enabled(Path.of(command), 600_000L));
    open(BROKEN, 1);
    List<JsonObject> diagnostics = compilerDiagnostics(awaitCompilerPublish(Duration.ofMinutes(10)));
    JsonObject mismatch = diagnostics.stream()
        .filter(d -> d.get("message").getAsString().contains("E0308")).findFirst()
        .orElseThrow(() -> new AssertionError(diagnostics.toString()));
    assertEquals("CB101", mismatch.get("code").getAsString());
    assertRange(mismatch, 3, 27, 30);

    // The edit publishes once (parser), the finished build of the saved text once more.
    String fixed = BROKEN.replace("\"x\"", "7");
    change(fixed, 2);
    save();
    for (int publish = 0; publish < 2; publish++) {
      JsonObject next = client.await(m -> isPublish(m)
          && m.getAsJsonObject("params").get("version").getAsInt() == 2, Duration.ofMinutes(10),
          "publish " + publish + " of version 2");
      assertEquals(List.of(), compilerDiagnostics(next));
    }
  }
}
