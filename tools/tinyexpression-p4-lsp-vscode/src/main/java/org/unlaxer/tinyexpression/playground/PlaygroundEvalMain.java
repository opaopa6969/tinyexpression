package org.unlaxer.tinyexpression.playground;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

import org.unlaxer.tinyexpression.service.CodeBlockExecutionPolicy;
import org.unlaxer.tinyexpression.service.EvalContextResponse;
import org.unlaxer.tinyexpression.service.EvalContextService;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * The evaluation process of the playground webview of the VSIX (issue #217): the real Java
 * evaluator, Java code blocks included, behind the request JSON of {@code te_eval_context} /
 * {@code te_formula_info_context}.
 *
 * <p>One JSON object per line. In: {@code {"id":1,"request":{"operation":"evalContext",...}}}.
 * Out, in the order of the requests: {@code {"id":1,"response":{...}}}, the response being the
 * one of {@link EvalContextService#dispatch(String)}.
 *
 * <p>This class always allows code blocks, so it refuses to start without
 * {@link #ALLOW_ARGUMENT}: the extension starts it only when the user turned
 * {@code tinyExpressionP4Lsp.playground.allowJavaCodeBlocks} on (ADR-003). It is a process of its
 * own: a code block that ends or blocks the JVM does not take the language server with it. An
 * evaluation that times out cannot be stopped inside the JVM, so the process answers and ends
 * with {@link #EXIT_TIMED_OUT}; the extension starts a new one for the next request.
 */
public final class PlaygroundEvalMain {

  public static final String ALLOW_ARGUMENT = "--allow-java-code-blocks";
  static final String TIMEOUT_ARGUMENT = "--timeout-millis=";

  public static final int EXIT_USAGE = 2;
  public static final int EXIT_TIMED_OUT = 3;

  private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(10);
  private static final ObjectMapper JSON = new ObjectMapper();

  private PlaygroundEvalMain() {}

  public static void main(String[] args) throws IOException {
    PrintStream protocol = System.out;
    // What a code block prints must not end up between the responses.
    System.setOut(System.err);
    int exit = run(List.of(args), System.in, protocol, System.err);
    // halt: a timed-out code block may still be running, and shutdown hooks are its code too.
    protocol.flush();
    Runtime.getRuntime().halt(exit);
  }

  static int run(List<String> args, InputStream in, PrintStream out, PrintStream err)
      throws IOException {
    Duration timeout = DEFAULT_TIMEOUT;
    boolean allowed = false;
    for (String arg : args) {
      if (ALLOW_ARGUMENT.equals(arg)) {
        allowed = true;
      } else if (arg.startsWith(TIMEOUT_ARGUMENT)) {
        timeout = timeoutOf(arg.substring(TIMEOUT_ARGUMENT.length()));
        if (timeout == null) {
          err.println("not a positive number of milliseconds: " + arg);
          return EXIT_USAGE;
        }
      } else {
        err.println("unknown argument: " + arg);
        return EXIT_USAGE;
      }
    }
    if (!allowed) {
      err.println("this process runs the Java code blocks of a formula; start it with "
          + ALLOW_ARGUMENT + " only for trusted formulas");
      return EXIT_USAGE;
    }
    try (EvalContextService service = EvalContextService.builder()
        .codeBlockPolicy(CodeBlockExecutionPolicy.ALLOW).timeout(timeout).build()) {
      BufferedReader lines = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
      for (String line; (line = lines.readLine()) != null;) {
        if (line.isBlank()) {
          continue;
        }
        JsonNode message;
        try {
          message = JSON.readTree(line);
        } catch (IOException invalid) {
          err.println("not a JSON message: " + invalid.getMessage());
          return EXIT_USAGE;
        }
        JsonNode id = message.get("id");
        JsonNode request = message.get("request");
        if (id == null || !id.isIntegralNumber() || request == null) {
          err.println("a message needs an integer \"id\" and a \"request\"");
          return EXIT_USAGE;
        }
        EvalContextResponse response = service.dispatch(request.toString());
        JsonNode body = JSON.readTree(response.json());
        byte[] answer = ("{\"id\":" + id + ",\"response\":" + body + "}\n")
            .getBytes(StandardCharsets.UTF_8);
        out.write(answer, 0, answer.length);
        out.flush();
        if ("timeout".equals(body.path("stage").asText())) {
          return EXIT_TIMED_OUT;
        }
      }
    }
    return 0;
  }

  private static Duration timeoutOf(String text) {
    try {
      long millis = Long.parseLong(text);
      return millis > 0 ? Duration.ofMillis(millis) : null;
    } catch (NumberFormatException invalid) {
      return null;
    }
  }
}
