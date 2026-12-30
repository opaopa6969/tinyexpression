package org.unlaxer.tinyexpression.dap.p4;

import static org.junit.Assert.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.unlaxer.tinyexpression.protocol.WireClient;

public class JavaBlockProtocolTest {
  private static final Path SAMPLE = Path.of("../../src/test/resources/formulaInfo-test/69/formulaInfo.txt");
  private Path program;
  private Path stderr;
  private WireClient client;

  @Before public void start() throws Exception {
    program = Files.createTempFile("java-dap-", ".tinyexp");
    stderr = Files.createTempFile("java-dap-", ".err");
    client = WireClient.start(TinyExpressionP4DapLauncherExt.class.getName(), false, Map.of(), stderr);
    dap("initialize", "{'adapterID':'tinyexpression-p4'}");
  }

  @After public void cleanup() throws Exception {
    if (client != null) client.close();
    System.err.print(Files.readString(stderr));
    Files.deleteIfExists(stderr);
    Files.deleteIfExists(program);
  }

  private JsonObject dap(String command, String args) {
    JsonObject response = client.dap(command, JsonParser.parseString(args));
    assertTrue(response.toString(), response.get("success").getAsBoolean());
    return response.getAsJsonObject("body");
  }

  private JsonObject event(String name) {
    JsonObject message = client.await(WireClient.event(name).or(WireClient.event("terminated")),
        Duration.ofSeconds(60), name);
    if (!name.equals(message.get("event").getAsString())) {
      System.err.println(client.await(WireClient.event("output"), Duration.ofSeconds(1), "出力"));
    }
    assertEquals(message.toString(), name, message.get("event").getAsString());
    return message.getAsJsonObject("body");
  }

  private void launch(String text, int line, String options) throws Exception {
    Files.writeString(program, text);
    dap("launch", "{'program':'" + program + "'," + options + "}");
    event("initialized");
    var bp = dap("setBreakpoints", "{'source':{'path':'" + program
        + "'},'breakpoints':[{'line':" + line + "}]}");
    assertTrue(bp.getAsJsonArray("breakpoints").get(0).getAsJsonObject().get("verified").getAsBoolean());
    dap("configurationDone", "{}");
  }

  private JsonObject stop(String reason) {
    assertEquals(reason, event("stopped").get("reason").getAsString());
    return dap("stackTrace", "{'threadId':1}").getAsJsonArray("stackFrames").get(0).getAsJsonObject();
  }

  private String value(JsonObject frame, String name) {
    var scope = dap("scopes", "{'frameId':" + frame.get("id") + "}").getAsJsonArray("scopes").get(0);
    var variables = dap("variables", "{'variablesReference':"
        + scope.getAsJsonObject().get("variablesReference") + "}").getAsJsonArray("variables");
    for (var entry : variables) {
      var item = entry.getAsJsonObject();
      if (name.equals(item.get("name").getAsString())) return item.get("value").getAsString();
    }
    throw new AssertionError(name + " " + variables);
  }

  private long child() {
    return ProcessHandle.of(client.pid()).orElseThrow().children().findFirst().orElseThrow().pid();
  }

  private static void gone(long pid) throws Exception {
    System.err.println("評価 JVM の終了確認 PID=" + pid);
    assertFalse(ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false));
    if (Files.isExecutable(Path.of("/bin/kill"))) {
      assertNotEquals(0, new ProcessBuilder("/bin/kill", "-0", Long.toString(pid)).start().waitFor());
    }
  }

  @Test public void checkDigits() throws Exception {
    launch(Files.readString(SAMPLE), 42, "'calculatorName':'callJavaCodeBlock','allowJavaCodeBlocks':true");
    var frame = stop("breakpoint");
    long pid = child();
    assertEquals(42, frame.get("line").getAsInt());
    assertEquals("CheckDigits#check", frame.get("name").getAsString());
    assertEquals("not number", value(frame, "target"));
    dap("stepOut", "{'threadId':1}");
    var expression = stop("entry");
    assertTrue(expression.toString(), expression.get("line").getAsInt() > 45);
    assertEquals("0", value(expression, "evaluationResultNormalized"));
    gone(pid);
  }

  private static final String JAVA = "'runtimeMode':'javacode','allowJavaCodeBlocks':true";
  private static final String PLAIN = """
      ```java:Unused
      public class Unused {}
      ```
      ```java:sample.Probe
      package sample;
      import org.unlaxer.tinyexpression.CalculationContext;

      public class Probe {
        public boolean check(CalculationContext context, String target) {
          String copy = target.strip();
          boolean ok = helper(copy);
          return ok;
        }
        private boolean helper(String text) {
          return text.isEmpty();
        }
      }
      ```
      import sample.Probe#check as checkDigits;
      var $input as string set if not exists 'abc' description='入力値';
      if(external returning as boolean checkDigits($input)){
        1
      }else{
        0
      }
      """;

  @Test public void stepAcrossCalls() throws Exception {
    launch(PLAIN.replace("\n", "\r\n"), 10, "'allowJavaCodeBlocks':true,'steppingMode':'ast'");
    var first = stop("breakpoint");
    assertEquals("sample.Probe#check", first.get("name").getAsString());
    dap("next", "{'threadId':1}");
    var next = stop("step");
    assertEquals(11, next.get("line").getAsInt());
    assertEquals("abc", value(next, "copy"));
    dap("stepIn", "{'threadId':1}");
    var inner = stop("step");
    assertEquals(15, inner.get("line").getAsInt());
    assertEquals("abc", value(inner, "text"));
    var frames = dap("stackTrace", "{'threadId':1}").getAsJsonArray("stackFrames");
    assertEquals(2, frames.size());
    assertEquals("abc", value(frames.get(1).getAsJsonObject(), "copy"));
    dap("stepOut", "{'threadId':1}");
    assertEquals(12, stop("step").get("line").getAsInt());
    dap("stepOut", "{'threadId':1}");
    var expression = stop("entry");
    assertEquals("0", value(expression, "evaluationResultNormalized"));
    assertTrue(expression.toString(), expression.get("name").getAsString().contains("Expr"));
  }

  @Test public void exceptionAndDisconnect() throws Exception {
    launch(PLAIN.replace("return text.isEmpty();", "throw new IllegalStateException();"), 10, JAVA);
    stop("breakpoint");
    long pid = child();
    dap("continue", "{'threadId':1}");
    assertEquals(15, stop("exception").get("line").getAsInt());
    assertEquals("java.lang.IllegalStateException",
        dap("exceptionInfo", "{'threadId':1}").get("exceptionId").getAsString());
    dap("disconnect", "{}");
    gone(pid);
  }

  @Test public void terminateWhileStopped() throws Exception {
    launch(Files.readString(SAMPLE).replace("\n", "\r\n"), 70,
        "'calculatorName':'callJavaCodeBlockWithPackage','allowJavaCodeBlocks':true");
    var frame = stop("breakpoint");
    long pid = child();
    assertEquals("sample.v1.CheckAlphabets#check", frame.get("name").getAsString());
    assertEquals("1234", value(frame, "target"));
    dap("terminate", "{}");
    event("terminated");
    gone(pid);
  }

  @Test public void timeout() throws Exception {
    launch(PLAIN.replace("return text.isEmpty();", "while (true) {}"), 99,
        JAVA + ",'javaDebugTimeoutMs':12000");
    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(8);
    var adapter = ProcessHandle.of(client.pid()).orElseThrow();
    while (adapter.children().findAny().isEmpty() && System.nanoTime() < deadline) Thread.sleep(10);
    long pid = child();
    String output = event("output").get("output").getAsString();
    assertTrue(output, output.contains("TimeoutException"));
    event("terminated");
    gone(pid);
  }

  @Test public void noChildOrExecutionWithoutOptIn() throws Exception {
    Path marker = program.resolveSibling(program.getFileName() + ".ran");
    String text = PLAIN.replace("return text.isEmpty();",
        "return new java.io.File(\"" + marker + "\").mkdir();");
    var adapter = ProcessHandle.of(client.pid()).orElseThrow();
    var seen = java.util.concurrent.ConcurrentHashMap.<Long>newKeySet();
    Thread monitor = Thread.startVirtualThread(() -> {
      while (!Thread.currentThread().isInterrupted()) {
        adapter.children().forEach(p -> seen.add(p.pid()));
        try {
          Thread.sleep(5);
        } catch (InterruptedException end) {
          return;
        }
      }
    });
    try {
      for (String extra : new String[]{"", ",'allowJavaCodeBlocks':false"}) {
        launch(text, 10, "'runtimeMode':'javacode','stopOnEntry':true" + extra);
        stop("entry");
        assertTrue(seen.toString(), seen.isEmpty());
        assertFalse(Files.exists(marker));
        dap("disconnect", "{}");
      }
    } finally {
      monitor.interrupt();
      monitor.join();
      Files.deleteIfExists(marker);
    }
  }
}
