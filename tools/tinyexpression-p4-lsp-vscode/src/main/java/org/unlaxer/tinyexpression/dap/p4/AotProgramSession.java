package org.unlaxer.tinyexpression.dap.p4;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.unlaxer.tinyexpression.loader.model.FormulaInfoSourceDocument;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Runs a program built by {@code tinyexpression-aot} for the debug adapter (issue #265).
 *
 * <p>The program is the output directory of {@code tinyexpression-aot build} (a source with
 * Rust code blocks) or {@code build-document} (a FormulaInfo document): its
 * {@code artifact.json} names the format and the SHA-256 of the source it was built from. The
 * session only runs a complete build of exactly the launched source, so the positions it
 * reports are positions of that source. The program is run once with one request; a failure is
 * located in the source: the failing formula of a document, or the place a source program
 * reports (else its expression).</p>
 */
final class AotProgramSession {

  static final String SOURCE_FORMAT = "tinyexpression-rust-aot-v1";
  static final String DOCUMENT_FORMAT = "tinyexpression-formula-info-aot-v1";
  static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);

  /** Where a failure is, as UTF-16 offsets of the launched source. */
  record Location(int start, int end, String name) {}

  /** The outcome of one run. {@code location} is present when the run failed. */
  record Outcome(boolean ok, int exitCode, String response, String errorKind, String message,
      Optional<Location> location) {}

  private final Path directory;
  private final Path binary;
  private final String format;
  private final String source;
  private final Duration timeout;
  private volatile Process process;

  private AotProgramSession(Path directory, Path binary, String format, String source,
      Duration timeout) {
    this.directory = directory;
    this.binary = binary;
    this.format = format;
    this.source = source;
    this.timeout = timeout;
  }

  /**
   * Validates {@code aotProgram} (the output directory, or the program inside it) against the
   * launched {@code source}. Rejects an incomplete build and a build of another text: the
   * positions of such a program would be stale.
   */
  static AotProgramSession open(String aotProgram, String source, Duration timeout) {
    Path path = Path.of(aotProgram).toAbsolutePath().normalize();
    Path directory = Files.isDirectory(path) ? path : path.getParent();
    Path manifestPath = directory.resolve("artifact.json");
    JsonObject manifest;
    try {
      manifest = JsonParser.parseString(Files.readString(manifestPath)).getAsJsonObject();
    } catch (IOException | RuntimeException error) {
      throw new IllegalArgumentException(
          "aotProgram has no readable artifact.json (a tinyexpression-aot output directory): " + directory, error);
    }
    if (!"complete".equals(string(manifest, "status"))) {
      throw new IllegalArgumentException("aotProgram is not a complete build: " + directory);
    }
    String format = string(manifest, "format");
    String digestField;
    if (SOURCE_FORMAT.equals(format)) {
      digestField = "sourceSha256";
    } else if (DOCUMENT_FORMAT.equals(format)) {
      digestField = "documentSha256";
    } else {
      throw new IllegalArgumentException("aotProgram has an unknown format: " + format);
    }
    if (!sha256(source).equals(string(manifest, digestField))) {
      throw new IllegalArgumentException(
          "aotProgram was built from a different text than the launched program; build it again");
    }
    Path binary = Files.isDirectory(path) ? directory.resolve("program") : path;
    if (!Files.isRegularFile(binary) && Files.isRegularFile(directory.resolve("program.exe"))) {
      binary = directory.resolve("program.exe");
    }
    if (!Files.isExecutable(binary)) {
      throw new IllegalArgumentException("aotProgram has no executable program: " + binary);
    }
    return new AotProgramSession(directory, binary, format, source, timeout);
  }

  String format() {
    return format;
  }

  Path binary() {
    return binary;
  }

  /**
   * The request: {@code aotRequest} (a run-context request object), with the launch variables
   * added as {@code variables} entries and {@code calculatorName} as {@code calculators}.
   */
  static String request(Object aotRequest, Map<String, Object> variables, String calculatorName,
      boolean document) {
    Gson gson = new Gson();
    JsonObject request;
    if (aotRequest == null) {
      request = new JsonObject();
    } else {
      JsonElement element = gson.toJsonTree(aotRequest);
      if (!element.isJsonObject()) throw new IllegalArgumentException("aotRequest must be an object");
      request = element.getAsJsonObject();
    }
    if (!variables.isEmpty()) {
      JsonArray list = request.has("variables") && request.get("variables").isJsonArray()
          ? request.getAsJsonArray("variables") : new JsonArray();
      for (Map.Entry<String, Object> entry : variables.entrySet()) {
        JsonObject variable = new JsonObject();
        variable.addProperty("name", entry.getKey());
        Object value = entry.getValue();
        if (value instanceof Boolean flag) {
          variable.addProperty("type", "boolean");
          variable.addProperty("value", flag);
        } else if (value instanceof Number number) {
          variable.addProperty("type", "float");
          variable.addProperty("value", number.toString());
        } else {
          variable.addProperty("type", "string");
          variable.addProperty("value", String.valueOf(value));
        }
        list.add(variable);
      }
      request.add("variables", list);
    }
    if (document && calculatorName != null && !calculatorName.isBlank() && !request.has("calculators")) {
      JsonArray calculators = new JsonArray();
      calculators.add(calculatorName);
      request.add("calculators", calculators);
    }
    return request.toString();
  }

  /** Runs the program once; a run over the time limit is killed and reported as failed. */
  Outcome run(String request) throws IOException, InterruptedException {
    Path output = Files.createTempFile("tinyexpression-dap-aot-", ".json");
    try {
      Process started = new ProcessBuilder(binary.toString())
          .directory(directory.toFile())
          .redirectOutput(output.toFile())
          .redirectError(ProcessBuilder.Redirect.DISCARD)
          .start();
      process = started;
      try (OutputStream stdin = started.getOutputStream()) {
        stdin.write(request.getBytes(StandardCharsets.UTF_8));
      } catch (IOException closedEarly) {
        // the program may exit without reading its input; its response says why
      }
      if (!started.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
        kill();
        return new Outcome(false, -1, "", "Timeout",
            "the AOT program did not finish within " + timeout.toMillis() + " ms and was stopped",
            Optional.empty());
      }
      String response = Files.readString(output, StandardCharsets.UTF_8).strip();
      return outcome(response, started.exitValue());
    } finally {
      process = null;
      Files.deleteIfExists(output);
    }
  }

  void kill() {
    Process running = process;
    if (running != null) {
      running.descendants().forEach(ProcessHandle::destroyForcibly);
      running.destroyForcibly();
    }
  }

  Outcome outcome(String response, int exitCode) {
    JsonObject json;
    try {
      json = JsonParser.parseString(response).getAsJsonObject();
    } catch (RuntimeException notJson) {
      return new Outcome(false, exitCode, response, "ProgramFailure",
          "the AOT program exited with " + exitCode + " without a response", Optional.empty());
    }
    if (json.has("ok") && json.get("ok").getAsBoolean()) {
      return new Outcome(true, exitCode, response, null, null, Optional.empty());
    }
    if (DOCUMENT_FORMAT.equals(format) && json.has("formulas")) {
      JsonArray formulas = json.getAsJsonArray("formulas");
      for (int index = 0; index < formulas.size(); index++) {
        JsonObject item = formulas.get(index).getAsJsonObject();
        if (!item.has("error")) continue;
        JsonObject error = item.getAsJsonObject("error");
        JsonObject info = item.has("info") ? item.getAsJsonObject("info") : new JsonObject();
        String name = string(info, "calculatorName");
        return new Outcome(false, exitCode, response, string(error, "kind"), string(error, "message"),
            formulaLocation(name, index, formulas.size()));
      }
    }
    JsonObject error = json.has("error") && json.get("error").isJsonObject()
        ? json.getAsJsonObject("error") : new JsonObject();
    String kind = string(error, "kind");
    String message = error.has("message") ? string(error, "message") : string(json, "message");
    if (kind == null) kind = string(json, "stage");
    Optional<Location> location = Optional.empty();
    if (SOURCE_FORMAT.equals(format)) {
      location = diagnosticLocation(json).or(this::expressionLocation);
    }
    return new Outcome(false, exitCode, response, kind, message, location);
  }

  /** The formula section of a document: by {@code calculatorName}, else by position. */
  private Optional<Location> formulaLocation(String name, int index, int count) {
    List<FormulaInfoSourceDocument.Section> sections;
    try {
      sections = FormulaInfoSourceDocument.parse(source).sections();
    } catch (RuntimeException unreadable) {
      return Optional.empty();
    }
    FormulaInfoSourceDocument.Section section = null;
    if (name != null && !name.isEmpty()) {
      section = sections.stream().filter(s -> name.equals(s.calculatorName())).findFirst().orElse(null);
    } else if (count == sections.size() && index < sections.size()) {
      section = sections.get(index);
    }
    if (section == null) return Optional.empty();
    String text = section.debugSource();
    int start = section.sourceOffset() + (text.length() - text.stripLeading().length());
    int end = section.sourceOffset() + text.stripTrailing().length();
    return Optional.of(new Location(start, Math.max(start, end),
        name == null || name.isEmpty() ? "formula " + (index + 1) : name));
  }

  /** {@code diagnostic.span} of a source program's response (code points of the source). */
  private Optional<Location> diagnosticLocation(JsonObject json) {
    if (!json.has("diagnostic") || !json.get("diagnostic").isJsonObject()) return Optional.empty();
    JsonObject diagnostic = json.getAsJsonObject("diagnostic");
    if (!diagnostic.has("span") || !diagnostic.get("span").isJsonArray()) return Optional.empty();
    JsonArray span = diagnostic.getAsJsonArray("span");
    int start = utf16(span.get(0).getAsInt());
    int end = utf16(span.get(1).getAsInt());
    return Optional.of(new Location(start, Math.max(start, end), "expression"));
  }

  /** The expression of a source program: the text after its code blocks. */
  private Optional<Location> expressionLocation() {
    int offset = 0;
    int length = source.length();
    while (offset < length) {
      int lineEnd = source.indexOf('\n', offset);
      if (lineEnd < 0) lineEnd = length;
      String line = source.substring(offset, lineEnd).replace("\r", "");
      int ticks = 0;
      while (ticks < line.length() && line.charAt(ticks) == '`') ticks++;
      if (ticks >= 3) {
        // skip the block through its closing fence (the same number of backticks, alone)
        String fence = "`".repeat(ticks);
        int next = lineEnd + 1;
        while (next < length) {
          int end = source.indexOf('\n', next);
          if (end < 0) end = length;
          String candidate = source.substring(next, end).strip();
          next = end + 1;
          if (candidate.equals(fence)) break;
        }
        offset = Math.min(next, length);
      } else if (line.isBlank()) {
        offset = lineEnd + 1;
      } else {
        break;
      }
    }
    int start = Math.min(offset, length);
    int end = source.stripTrailing().length();
    return Optional.of(new Location(start, Math.max(start, end), "expression"));
  }

  private int utf16(int codePoints) {
    int total = source.codePointCount(0, source.length());
    return source.offsetByCodePoints(0, Math.max(0, Math.min(codePoints, total)));
  }

  /** 1-based line and column of a UTF-16 offset (as the DAP client is told: linesStartAt1). */
  int[] lineColumn(int offset) {
    int line = 1;
    int column = 1;
    for (int i = 0; i < offset && i < source.length(); i++) {
      if (source.charAt(i) == '\n') {
        line++;
        column = 1;
      } else if (source.charAt(i) != '\r') {
        column++;
      }
    }
    return new int[] {line, column};
  }

  private static String string(JsonObject object, String key) {
    if (object == null || !object.has(key) || object.get(key).isJsonNull()) return null;
    JsonElement value = object.get(key);
    return value.isJsonPrimitive() ? value.getAsString() : value.toString();
  }

  static String sha256(String text) {
    try {
      return HexFormat.of().formatHex(
          MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException impossible) {
      throw new IllegalStateException(impossible);
    }
  }
}
