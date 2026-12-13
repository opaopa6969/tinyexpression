package org.unlaxer.tinyexpression.protocol;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * A client of a real LSP or DAP server process (issue #265): the server runs in its own JVM
 * with this test's class path and is spoken to over stdin/stdout with {@code Content-Length}
 * framed JSON, exactly as an editor does. Nothing is called in-process.
 */
public final class WireClient implements AutoCloseable {

  private final Process process;
  private final OutputStream output;
  private final List<JsonObject> received = new ArrayList<>();
  private final Set<JsonObject> taken = Collections.newSetFromMap(new IdentityHashMap<>());
  private final Thread reader;
  private final boolean lsp;
  private int nextId = 1;

  private WireClient(Process process, boolean lsp) {
    this.process = process;
    this.output = process.getOutputStream();
    this.lsp = lsp;
    this.reader = new Thread(this::readLoop, "wire-client-reader");
    this.reader.setDaemon(true);
    this.reader.start();
  }

  /** Starts {@code mainClass} of the test class path; {@code environment} is added to ours. */
  public static WireClient start(String mainClass, boolean lsp, Map<String, String> environment,
      Path stderr) throws IOException {
    return start(mainClass, lsp, environment, stderr, List.of());
  }

  public static WireClient start(String mainClass, boolean lsp, Map<String, String> environment,
      Path stderr, List<String> jvmArguments) throws IOException {
    String java = ProcessHandle.current().info().command().orElse("java");
    List<String> command = new ArrayList<>(List.of(java, "--enable-preview"));
    command.addAll(jvmArguments);
    command.addAll(List.of("-cp", System.getProperty("java.class.path"), mainClass));
    ProcessBuilder builder = new ProcessBuilder(command).redirectError(stderr.toFile());
    builder.environment().putAll(environment);
    return new WireClient(builder.start(), lsp);
  }

  public long pid() {
    return process.pid();
  }

  private void readLoop() {
    try (InputStream input = new BufferedInputStream(process.getInputStream())) {
      while (true) {
        int length = -1;
        while (true) {
          String header = readLine(input);
          if (header == null) return;
          if (header.isEmpty()) break;
          if (header.toLowerCase().startsWith("content-length:")) {
            length = Integer.parseInt(header.substring("content-length:".length()).trim());
          }
        }
        byte[] body = input.readNBytes(length);
        JsonObject message = JsonParser.parseString(new String(body, StandardCharsets.UTF_8)).getAsJsonObject();
        if (lsp && message.has("method") && message.has("id")) {
          // A request of the server (e.g. registerCapability): answer it as an editor would.
          JsonObject reply = new JsonObject();
          reply.addProperty("jsonrpc", "2.0");
          reply.add("id", message.get("id"));
          reply.add("result", com.google.gson.JsonNull.INSTANCE);
          write(reply);
        }
        synchronized (received) {
          received.add(message);
          received.notifyAll();
        }
      }
    } catch (IOException | RuntimeException closed) {
      // the server exited
    }
  }

  private static String readLine(InputStream input) throws IOException {
    ByteArrayOutputStream line = new ByteArrayOutputStream();
    int c;
    while ((c = input.read()) != -1) {
      if (c == '\n') {
        String text = line.toString(StandardCharsets.US_ASCII);
        return text.endsWith("\r") ? text.substring(0, text.length() - 1) : text;
      }
      line.write(c);
    }
    return null;
  }

  private synchronized void write(JsonObject message) {
    byte[] body = message.toString().getBytes(StandardCharsets.UTF_8);
    try {
      output.write(("Content-Length: " + body.length + "\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
      output.write(body);
      output.flush();
    } catch (IOException error) {
      throw new IllegalStateException("the server is gone", error);
    }
  }

  // ── LSP ──

  public JsonObject request(String method, JsonElement params) {
    int id;
    synchronized (this) {
      id = nextId++;
    }
    JsonObject message = new JsonObject();
    message.addProperty("jsonrpc", "2.0");
    message.addProperty("id", id);
    message.addProperty("method", method);
    message.add("params", params);
    write(message);
    return await(m -> m.has("id") && !m.has("method") && m.get("id").getAsInt() == id,
        Duration.ofSeconds(60), "response to " + method);
  }

  public void notify(String method, JsonElement params) {
    JsonObject message = new JsonObject();
    message.addProperty("jsonrpc", "2.0");
    message.addProperty("method", method);
    message.add("params", params);
    write(message);
  }

  // ── DAP ──

  public JsonObject dap(String command, JsonElement arguments) {
    int seq;
    synchronized (this) {
      seq = nextId++;
    }
    JsonObject message = new JsonObject();
    message.addProperty("seq", seq);
    message.addProperty("type", "request");
    message.addProperty("command", command);
    if (arguments != null) message.add("arguments", arguments);
    write(message);
    return await(m -> "response".equals(text(m, "type")) && m.get("request_seq").getAsInt() == seq,
        Duration.ofSeconds(60), "response to " + command);
  }

  public static Predicate<JsonObject> event(String name) {
    return m -> "event".equals(text(m, "type")) && name.equals(text(m, "event"));
  }

  // ── messages ──

  /** The first message not returned before that matches, waiting up to {@code timeout}. */
  public JsonObject await(Predicate<JsonObject> predicate, Duration timeout, String what) {
    long deadline = System.nanoTime() + timeout.toNanos();
    synchronized (received) {
      while (true) {
        for (JsonObject message : received) {
          if (!taken.contains(message) && predicate.test(message)) {
            taken.add(message);
            return message;
          }
        }
        long remaining = deadline - System.nanoTime();
        if (remaining <= 0) {
          throw new AssertionError("no " + what + " within " + timeout + "; received " + received);
        }
        try {
          received.wait(Math.max(1, remaining / 1_000_000));
        } catch (InterruptedException interrupted) {
          Thread.currentThread().interrupt();
          throw new AssertionError(interrupted);
        }
      }
    }
  }

  /** Every message received so far that matches. */
  public List<JsonObject> all(Predicate<JsonObject> predicate) {
    synchronized (received) {
      return received.stream().filter(predicate).toList();
    }
  }

  public static String text(JsonObject object, String key) {
    return object.has(key) && object.get(key).isJsonPrimitive() ? object.get(key).getAsString() : null;
  }

  public static void write(Path path, String text) throws IOException {
    Files.writeString(path, text, StandardCharsets.UTF_8);
  }

  @Override
  public void close() throws IOException {
    try {
      output.close();
    } catch (IOException ignored) {
      // already closed
    }
    try {
      if (!process.waitFor(5, java.util.concurrent.TimeUnit.SECONDS)) {
        // As an editor that goes away: a normal termination first, so the server's exit hooks run.
        process.destroy();
        if (!process.waitFor(10, java.util.concurrent.TimeUnit.SECONDS)) {
          process.descendants().forEach(ProcessHandle::destroyForcibly);
          process.destroyForcibly();
          process.waitFor(5, java.util.concurrent.TimeUnit.SECONDS);
        }
      }
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
    }
  }
}
