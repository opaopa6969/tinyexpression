package org.unlaxer.tinyexpression.lsp.p4;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import org.eclipse.lsp4j.Diagnostic;
import org.eclipse.lsp4j.DiagnosticRelatedInformation;
import org.eclipse.lsp4j.DiagnosticSeverity;
import org.eclipse.lsp4j.Location;
import org.eclipse.lsp4j.Position;
import org.eclipse.lsp4j.Range;
import org.unlaxer.tinyexpression.loader.model.FormulaInfoSourceDocument;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Compile errors of Rust code block bodies as LSP diagnostics (issue #265).
 *
 * <p>Only enabled by the {@code aotCompilerDiagnostics} initialization option. When enabled, a
 * document with a {@code ```rust:} code block is built on open and on save with
 * {@code tinyexpression-aot build --allow-rust-code} into a fresh directory of this session,
 * and every compiler error is published at its place in the document (the AOT builder maps
 * the compiler spans back to the source). Without the option nothing here exists and no
 * compiler is ever started.</p>
 *
 * <p>Results are never stale: every edit, close or new build of a document cancels its running
 * build (the process and its children are killed) and drops its previous result, and a build
 * result is accepted only while no newer event happened for the document. A build that does not
 * finish within the configured time is killed and reported as one warning.</p>
 */
final class AotCompilerDiagnostics implements AutoCloseable {

  static final String OPTION = "aotCompilerDiagnostics";
  static final String SOURCE = "tinyexpression-aot";
  static final Duration DEFAULT_TIMEOUT = Duration.ofMinutes(3);

  private static final Pattern RUST_FENCE = Pattern.compile("(?m)^(`{3,})rust:");

  /** The validated {@code aotCompilerDiagnostics} option. */
  record Settings(String command, Optional<String> rustc, Duration timeout) {

    /**
     * {@code {"enabled":true,"command":"/path/to/tinyexpression-aot","timeoutMillis":N,
     * "rustc":"/path/to/rustc"}}. Absent, {@code false} or {@code {"enabled":false}} disable the
     * feature; anything else that is not valid is an error (never a silent default).
     */
    static Optional<Settings> parse(JsonElement options) {
      if (options == null || !options.isJsonObject() || !options.getAsJsonObject().has(OPTION)) {
        return Optional.empty();
      }
      JsonElement value = options.getAsJsonObject().get(OPTION);
      if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
        if (!value.getAsBoolean()) return Optional.empty();
        throw new IllegalArgumentException(
            OPTION + " needs an object with \"enabled\":true and \"command\"");
      }
      if (!value.isJsonObject()) throw new IllegalArgumentException(OPTION + " must be an object");
      JsonObject object = value.getAsJsonObject();
      for (String key : object.keySet()) {
        if (!List.of("enabled", "command", "timeoutMillis", "rustc").contains(key)) {
          throw new IllegalArgumentException(OPTION + " has an unknown field " + key);
        }
      }
      JsonElement enabled = object.get("enabled");
      if (enabled == null || !enabled.isJsonPrimitive() || !enabled.getAsJsonPrimitive().isBoolean()) {
        throw new IllegalArgumentException(OPTION + ".enabled must be a boolean");
      }
      if (!enabled.getAsBoolean()) return Optional.empty();
      String command = string(object, "command")
          .orElseThrow(() -> new IllegalArgumentException(OPTION + ".command is required"));
      Optional<String> rustc = string(object, "rustc");
      Duration timeout = DEFAULT_TIMEOUT;
      if (object.has("timeoutMillis")) {
        JsonElement millis = object.get("timeoutMillis");
        if (!millis.isJsonPrimitive() || !millis.getAsJsonPrimitive().isNumber()
            || millis.getAsDouble() != Math.rint(millis.getAsDouble()) || millis.getAsLong() <= 0) {
          throw new IllegalArgumentException(OPTION + ".timeoutMillis must be a positive integer");
        }
        timeout = Duration.ofMillis(millis.getAsLong());
      }
      return Optional.of(new Settings(command, rustc, timeout));
    }

    private static Optional<String> string(JsonObject object, String key) {
      if (!object.has(key)) return Optional.empty();
      JsonElement value = object.get(key);
      if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()
          || value.getAsString().isBlank()) {
        throw new IllegalArgumentException(OPTION + "." + key + " must be a non-empty string");
      }
      return Optional.of(value.getAsString());
    }
  }

  /** Receives an accepted result. Called with the owner's lock held (see {@link #check}). */
  interface Publisher {
    void publish(String uri);
  }

  /** A part of the document built on its own: the whole file, or one FormulaInfo formula. */
  record Unit(String text, int utf16Start) {}

  private record Result(int version, List<Diagnostic> diagnostics) {}

  private final class Build {
    final String uri;
    final long generation;
    volatile Process process;
    volatile boolean cancelled;

    Build(String uri, long generation) {
      this.uri = uri;
      this.generation = generation;
    }

    void cancel() {
      cancelled = true;
      kill(process);
    }
  }

  private final Settings settings;
  private final Object owner;
  private final Publisher publisher;
  private final ExecutorService executor = Executors.newCachedThreadPool(runnable -> {
    Thread thread = new Thread(runnable, "tinyexpression-aot-diagnostics");
    thread.setDaemon(true);
    return thread;
  });
  private final Map<String, String> texts = new HashMap<>();
  private final Map<String, Integer> versions = new HashMap<>();
  private final Map<String, Long> generations = new HashMap<>();
  private final Map<String, Build> builds = new HashMap<>();
  private final Map<String, Result> results = new HashMap<>();
  private Path workDirectory;
  /** Removes the session directory (and its runtime cache) when the server exits without shutdown. */
  private final Thread exitHook = new Thread(this::stopAndDelete, "tinyexpression-aot-diagnostics-exit");
  private long nextGeneration;
  private long nextBuild;
  private boolean closed;

  /**
   * @param owner the lock that guards the server's diagnostics; a finished build takes it before
   *     it decides whether its result is still current, then calls {@code publisher}.
   */
  AotCompilerDiagnostics(Settings settings, Object owner, Publisher publisher) {
    this.settings = settings;
    this.owner = owner;
    this.publisher = publisher;
    Runtime.getRuntime().addShutdownHook(exitHook);
  }

  Settings settings() {
    return settings;
  }

  /** didOpen: remembers the text and builds it. */
  synchronized void opened(String uri, int version, String text) {
    changed(uri, version, text);
    check(uri);
  }

  /** didChange: cancels the running build and drops the result of the previous text. */
  synchronized void changed(String uri, int version, String text) {
    invalidate(uri);
    texts.put(uri, text);
    versions.put(uri, version);
  }

  /** didSave: builds the current text (the result is dropped by the next edit). */
  synchronized void saved(String uri) {
    check(uri);
  }

  /** didClose: cancels and forgets the document. */
  synchronized void closedDocument(String uri) {
    invalidate(uri);
    texts.remove(uri);
    versions.remove(uri);
    generations.remove(uri);
  }

  /** The compiler diagnostics of the current text of {@code uri}, or none. */
  synchronized List<Diagnostic> current(String uri) {
    Result result = results.get(uri);
    Integer version = versions.get(uri);
    if (result == null || version == null || result.version() != version) return List.of();
    return result.diagnostics();
  }

  synchronized Integer version(String uri) {
    return versions.get(uri);
  }

  /** Whether a build of {@code uri} is running (for tests and the status of the session). */
  synchronized boolean running(String uri) {
    return builds.containsKey(uri);
  }

  @Override
  public void close() {
    try {
      Runtime.getRuntime().removeShutdownHook(exitHook);
    } catch (IllegalStateException exiting) {
      // the JVM is exiting: the hook does the same
    }
    stopAndDelete();
  }

  private void stopAndDelete() {
    synchronized (this) {
      closed = true;
      for (Build build : builds.values()) build.cancel();
      builds.clear();
      results.clear();
    }
    executor.shutdownNow();
    try {
      executor.awaitTermination(5, TimeUnit.SECONDS);
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
    }
    synchronized (this) {
      if (workDirectory != null) deleteRecursively(workDirectory);
      workDirectory = null;
    }
  }

  private void invalidate(String uri) {
    generations.put(uri, ++nextGeneration);
    Build running = builds.remove(uri);
    if (running != null) running.cancel();
    results.remove(uri);
  }

  private void check(String uri) {
    String text = texts.get(uri);
    if (text == null || closed) return;
    invalidate(uri);
    List<Unit> units = units(text);
    if (units.isEmpty()) return; // no Rust body: nothing to compile, the compiler is not started
    Build build = new Build(uri, generations.get(uri));
    int version = versions.get(uri);
    builds.put(uri, build);
    executor.execute(() -> {
      List<Diagnostic> diagnostics = run(build, text, units);
      synchronized (owner) {
        synchronized (this) {
          if (build.cancelled || builds.get(uri) != build
              || !Long.valueOf(build.generation).equals(generations.get(uri))) {
            return; // an edit, close or newer build happened: this result is stale
          }
          builds.remove(uri);
          results.put(uri, new Result(version, List.copyOf(diagnostics)));
        }
        publisher.publish(uri);
      }
    });
  }

  /** The parts of {@code text} with a Rust code block; empty when there is nothing to build. */
  static List<Unit> units(String text) {
    if (!RUST_FENCE.matcher(text).find()) return List.of();
    FormulaInfoSourceDocument document = null;
    try {
      document = FormulaInfoSourceDocument.parse(text);
    } catch (RuntimeException notFormulaInfo) {
      if (Pattern.compile("(?m)^formula:").matcher(text).find()) {
        return List.of(); // a broken FormulaInfo document: the parser diagnostics report it
      }
    }
    if (document == null) return List.of(new Unit(text, 0));
    List<Unit> units = new ArrayList<>();
    for (FormulaInfoSourceDocument.Section section : document.sections()) {
      if (RUST_FENCE.matcher(section.debugSource()).find()) {
        units.add(new Unit(section.debugSource(), section.sourceOffset()));
      }
    }
    return units;
  }

  private List<Diagnostic> run(Build build, String text, List<Unit> units) {
    long deadline = System.nanoTime() + settings.timeout().toNanos();
    List<Diagnostic> diagnostics = new ArrayList<>();
    Path directory = null;
    try {
      directory = buildDirectory();
      for (int index = 0; index < units.size() && !build.cancelled; index++) {
        Unit unit = units.get(index);
        Path input = directory.resolve("unit-" + index + ".tiny");
        Path output = directory.resolve("unit-" + index + ".json");
        Files.writeString(input, unit.text(), StandardCharsets.UTF_8);
        List<String> command = new ArrayList<>(List.of(
            settings.command(), "build", "--allow-rust-code",
            "--runtime-cache", runtimeCache().toString(),
            "--out", directory.resolve("out-" + index).toString()));
        settings.rustc().ifPresent(rustc -> {
          command.add("--rustc");
          command.add(rustc);
        });
        command.add(input.toString());
        ProcessBuilder builder = new ProcessBuilder(command)
            .directory(directory.toFile())
            .redirectInput(ProcessBuilder.Redirect.from(nullFile()))
            .redirectOutput(output.toFile())
            .redirectError(ProcessBuilder.Redirect.DISCARD);
        Process process;
        synchronized (this) {
          if (build.cancelled) break;
          process = builder.start();
          build.process = process;
        }
        long remaining = deadline - System.nanoTime();
        if (remaining <= 0 || !process.waitFor(remaining, TimeUnit.NANOSECONDS)) {
          kill(process);
          diagnostics.add(timeout(text, unit));
          break;
        }
        if (build.cancelled) break;
        diagnostics.addAll(translate(build.uri, text, unit,
            Files.readString(output, StandardCharsets.UTF_8), process.exitValue()));
      }
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
      kill(build.process);
    } catch (IOException | RuntimeException failure) {
      diagnostics.add(unavailable(text, units.get(0), "could not run "
          + settings.command() + ": " + failure.getMessage()));
    } finally {
      if (directory != null) deleteRecursively(directory);
    }
    return diagnostics;
  }

  private synchronized Path buildDirectory() throws IOException {
    if (workDirectory == null) {
      workDirectory = Files.createTempDirectory("tinyexpression-lsp-aot-");
    }
    return Files.createDirectory(workDirectory.resolve("build-" + (++nextBuild)));
  }

  private synchronized Path runtimeCache() {
    return workDirectory.resolve("runtime-cache");
  }

  /** The builder's JSON as diagnostics of the whole document (code points → UTF-16). */
  static List<Diagnostic> translate(String uri, String text, Unit unit, String json, int exitCode) {
    JsonObject response;
    try {
      response = JsonParser.parseString(json.strip()).getAsJsonObject();
    } catch (RuntimeException notJson) {
      return List.of(unavailable(text, unit,
          "the AOT builder exited with " + exitCode + " without a result"));
    }
    if (response.has("ok") && response.get("ok").getAsBoolean()) return List.of();
    List<Diagnostic> diagnostics = new ArrayList<>();
    if (!response.has("diagnostics") || !response.get("diagnostics").isJsonArray()) {
      return List.of(unavailable(text, unit, "the AOT builder failed: " + json.strip()));
    }
    for (JsonElement element : response.getAsJsonArray("diagnostics")) {
      JsonObject item = element.getAsJsonObject();
      String code = item.has("code") ? item.get("code").getAsString() : "CB101";
      String message = item.has("message") && item.get("message").isJsonPrimitive()
          ? item.get("message").getAsString() : String.valueOf(item.get("message"));
      List<JsonObject> located = new ArrayList<>();
      if (item.has("locations") && item.get("locations").isJsonArray()) {
        for (JsonElement location : item.getAsJsonArray("locations")) {
          if (location.getAsJsonObject().has("span")) located.add(location.getAsJsonObject());
        }
      }
      located.sort(Comparator.comparing(l -> !(l.has("primary") && l.get("primary").getAsBoolean())));
      int[] span = located.isEmpty() ? span(item) : span(located.get(0));
      if (span == null) {
        // Compiler summaries ("aborting due to 1 previous error") have no place of their own.
        if ("CB101".equals(code) && item.has("locations")) continue;
        if (List.of("CB102", "CB103", "CB104").contains(code)) {
          diagnostics.add(unavailable(text, unit, code + ": " + message));
          continue;
        }
        span = new int[] {0, 0};
      }
      String compilerCode = item.has("compilerCode") && item.get("compilerCode").isJsonObject()
          && item.getAsJsonObject("compilerCode").has("code")
          ? item.getAsJsonObject("compilerCode").get("code").getAsString() : null;
      Diagnostic diagnostic = new Diagnostic(range(text, unit, span),
          compilerCode == null ? message : message + " [" + compilerCode + "]",
          DiagnosticSeverity.Error, SOURCE);
      diagnostic.setCode(code);
      Map<String, Object> data = new LinkedHashMap<>();
      data.put("code", code);
      if (compilerCode != null) data.put("compilerCode", compilerCode);
      data.put("origin", item.has("origin") ? item.get("origin").getAsString() : "compiler");
      diagnostic.setData(data);
      List<DiagnosticRelatedInformation> related = new ArrayList<>();
      for (JsonObject other : located.subList(Math.min(1, located.size()), located.size())) {
        related.add(new DiagnosticRelatedInformation(
            new Location(uri, range(text, unit, span(other))), message));
      }
      if (!related.isEmpty()) diagnostic.setRelatedInformation(related);
      diagnostics.add(diagnostic);
    }
    return diagnostics;
  }

  private static int[] span(JsonObject object) {
    if (!object.has("span") || !object.get("span").isJsonArray()) return null;
    var span = object.getAsJsonArray("span");
    return new int[] {span.get(0).getAsInt(), span.get(1).getAsInt()};
  }

  /** A code point span of {@code unit} as a range of the document. */
  private static Range range(String text, Unit unit, int[] span) {
    int start = unit.utf16Start() + TinyExpressionP4LanguageServerExt.codePointOffsetToUtf16Offset(unit.text(), span[0]);
    int end = unit.utf16Start() + TinyExpressionP4LanguageServerExt.codePointOffsetToUtf16Offset(unit.text(), span[1]);
    return new Range(
        TinyExpressionP4LanguageServerExt.offsetToPositionWithOffset(text, start, 0),
        TinyExpressionP4LanguageServerExt.offsetToPositionWithOffset(text, end, 0));
  }

  /** The opening fence of the first Rust code block of the unit. */
  private static Range fence(String text, Unit unit) {
    var matcher = RUST_FENCE.matcher(unit.text());
    int start = unit.utf16Start() + (matcher.find() ? matcher.start() : 0);
    int end = start;
    while (end < text.length() && text.charAt(end) != '\n' && text.charAt(end) != '\r') end++;
    return new Range(TinyExpressionP4LanguageServerExt.offsetToPositionWithOffset(text, start, 0),
        TinyExpressionP4LanguageServerExt.offsetToPositionWithOffset(text, end, 0));
  }

  private Diagnostic timeout(String text, Unit unit) {
    Diagnostic diagnostic = new Diagnostic(fence(text, unit),
        "The Rust compile did not finish within " + settings.timeout().toMillis()
            + " ms and was stopped (aotCompilerDiagnostics.timeoutMillis)",
        DiagnosticSeverity.Warning, SOURCE);
    diagnostic.setCode("AOT_TIMEOUT");
    return diagnostic;
  }

  private static Diagnostic unavailable(String text, Unit unit, String message) {
    Diagnostic diagnostic = new Diagnostic(fence(text, unit),
        "Rust compile diagnostics unavailable: " + message, DiagnosticSeverity.Warning, SOURCE);
    diagnostic.setCode("AOT_UNAVAILABLE");
    return diagnostic;
  }

  private static void kill(Process process) {
    if (process == null) return;
    process.descendants().forEach(ProcessHandle::destroyForcibly);
    process.destroyForcibly();
  }

  private static java.io.File nullFile() {
    return new java.io.File(System.getProperty("os.name").startsWith("Windows") ? "NUL" : "/dev/null");
  }

  private static void deleteRecursively(Path path) {
    try (var walk = Files.walk(path)) {
      walk.sorted(Comparator.reverseOrder()).forEach(p -> {
        try {
          Files.deleteIfExists(p);
        } catch (IOException ignored) {
          // best effort: a killed compiler may still hold a file on some systems
        }
      });
    } catch (IOException ignored) {
      // already gone
    }
  }
}
