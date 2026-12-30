package org.unlaxer.tinyexpression.dap.p4;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.eclipse.lsp4j.debug.Variable;
import org.eclipse.lsp4j.debug.Capabilities;
import org.eclipse.lsp4j.debug.InitializeRequestArguments;
import org.eclipse.lsp4j.debug.SetVariableArguments;
import org.eclipse.lsp4j.debug.SetVariableResponse;
import org.eclipse.lsp4j.debug.VariablesArguments;
import org.eclipse.lsp4j.debug.VariablesResponse;
import org.unlaxer.tinyexpression.dap.TinyExpressionDapRuntimeBridge;
import org.unlaxer.tinyexpression.evaluator.javacode.JavaCodeBlockPolicy;
import org.unlaxer.tinyexpression.generated.p4.TinyExpressionP4AST;
import org.unlaxer.tinyexpression.generated.p4.TinyExpressionP4DebugAdapter;
import org.unlaxer.tinyexpression.loader.model.FormulaInfoSourceDocument;
import org.unlaxer.tinyexpression.p4.P4PreferredAstMapper;

/**
 * Extended DAP adapter for TinyExpression P4.
 * <p>
 * Extends the generated {@link TinyExpressionP4DebugAdapter} with:
 * <ul>
 *   <li>P4 runtime markers ({@code _tinyP4ParserUsed}, {@code _tinyP4AstNodeType}) in the
 *       variables response</li>
 *   <li>P4 AST node path visible in the variables panel when parse succeeds</li>
 *   <li>{@code variables} in {@code launch.json} — inject variable values into the debug session</li>
 *   <li>{@code evaluate()} — evaluate TinyExpression P4 expressions in the Debug Console
 *       using the injected variables</li>
 * </ul>
 * The parity probe (6-backend comparison) is already provided by
 * {@code TinyExpressionDapRuntimeBridge}, so no additional work is needed for P4-4.
 */
public class TinyExpressionP4DebugAdapterExt extends TinyExpressionP4DebugAdapter {

  // ── P4 probe state (populated in launch/configurationDone flow) ──

  private String capturedProgram = "";
  private String capturedRuntimeMode = "p4-ast";
  private String capturedOriginalSource = "";
  private String selectedCalculatorName = "";
  private FormulaInfoSourceDocument.Section selectedFormulaSection;
  private boolean p4ParserUsed = false;
  private String p4AstNodeType = "not-evaluated";
  private String p4AstNodePath = "";

  // ── Injected variables from launch.json "variables" map ──

  private final java.util.Map<String, Object> injectedVariables = new java.util.LinkedHashMap<>();

  private volatile JavaBlockSession javaSession;
  private Map<String, String> javaValues;
  private int lineBase = 1;
  private int columnBase = 1;
  private boolean configuring;

  // AOT プログラムの起動状態（#265）
  private volatile AotProgramSession aotSession;
  private String aotRequest = "";
  private volatile AotProgramSession.Outcome aotOutcome;

  // =========================================================================
  // initialize — advertise editable CalculationContext variables
  // =========================================================================

  @Override
  public CompletableFuture<Capabilities> initialize(InitializeRequestArguments args) {
    lineBase = args != null && Boolean.FALSE.equals(args.getLinesStartAt1()) ? 0 : 1;
    columnBase = args != null && Boolean.FALSE.equals(args.getColumnsStartAt1()) ? 0 : 1;
    return super.initialize(args).thenApply(capabilities -> {
      capabilities.setSupportsSetVariable(true);
      capabilities.setSupportsEvaluateForHovers(true);
      return capabilities;
    });
  }

  // =========================================================================
  // launch — capture program path and runtime mode for our own use
  // =========================================================================

  @Override
  public CompletableFuture<Void> launch(Map<String, Object> args) {
    Map<String, Object> effectiveArgs = new java.util.LinkedHashMap<>(
        args == null ? Map.of() : args);
    // Reset the process-global policy on every launch, including launches that later fail
    // validation, so a previous trusted session cannot leak its opt-in to the next one.
    closeJava();
    JavaCodeBlockPolicy.reset();
    javaValues = null;
    configuring = false;
    List<FormulaInfoSourceDocument.Section> sections = List.of();
    aotSession = null;
    aotOutcome = null;
    if (effectiveArgs.get("aotProgram") != null) {
      try {
        launchAot(effectiveArgs);
      } catch (RuntimeException invalid) {
        return CompletableFuture.failedFuture(invalid);
      }
      return CompletableFuture.completedFuture(null);
    }
    Object program = effectiveArgs.get("program");
    if (program == null || String.valueOf(program).isBlank()) {
      program = effectiveArgs.get("formulaSource");
    }
    capturedProgram = program == null ? "" : String.valueOf(program);
    capturedOriginalSource = readProgram(capturedProgram);
    selectedFormulaSection = null;
    selectedCalculatorName = String.valueOf(
        effectiveArgs.getOrDefault("calculatorName", "")).strip();

    if (looksLikeFormulaInfo(capturedOriginalSource)) {
      FormulaInfoSourceDocument document = FormulaInfoSourceDocument.parse(capturedOriginalSource);
      sections = document.sections();
      selectedFormulaSection = document.section(selectedCalculatorName).orElseThrow(() ->
          new IllegalArgumentException("Unknown FormulaInfo calculatorName: " + selectedCalculatorName));
      selectedCalculatorName = selectedFormulaSection.calculatorName();
    }

    String requestedRuntimeMode = String.valueOf(
        effectiveArgs.getOrDefault("runtimeMode", "metadata"));
    capturedRuntimeMode = resolveRuntimeMode(requestedRuntimeMode, selectedFormulaSection);
    effectiveArgs.put("runtimeMode", capturedRuntimeMode);

    // Read "variables" map from launch.json and store for evaluate() / variables()
    injectedVariables.clear();
    Object rawVariables = effectiveArgs.get("variables");
    if (rawVariables instanceof Map<?, ?> varMap) {
      for (Map.Entry<?, ?> entry : varMap.entrySet()) {
        if (entry.getKey() instanceof String key && entry.getValue() != null) {
          injectedVariables.put(key, entry.getValue());
        }
      }
    }

    if (Boolean.TRUE.equals(effectiveArgs.get("allowJavaCodeBlocks")) && capturedOriginalSource.contains("```")) {
      Object timeout = effectiveArgs.getOrDefault("javaDebugTimeoutMs", 300000);
      if (!(timeout instanceof Number millis) || millis.longValue() < 1 ||
          millis.longValue() > Integer.MAX_VALUE || millis.doubleValue() != millis.longValue()) {
        return CompletableFuture.failedFuture(new IllegalArgumentException("javaDebugTimeoutMs が範囲外です"));
      }
      boolean defaultJava = selectedFormulaSection == null &&
          (requestedRuntimeMode.isBlank() || "metadata".equalsIgnoreCase(requestedRuntimeMode));
      var input = new JavaEvaluation(capturedOriginalSource, defaultJava ? "javacode" : capturedRuntimeMode,
          selectedFormulaSection == null ? null : selectedCalculatorName, Map.copyOf(injectedVariables));
      var session = new JavaBlockSession(input, sections, capturedProgram, lineBase, columnBase,
          millis.longValue(), client::stopped);
      if (session.hasBlocks()) {
        javaSession = session;
        capturedRuntimeMode = input.runtime();
        effectiveArgs.put("runtimeMode", capturedRuntimeMode);
        if (defaultJava) effectiveArgs.putIfAbsent("steppingMode", "ast");
        var capabilities = new Capabilities();
        capabilities.setSupportsExceptionInfoRequest(true);
        capabilities.setSupportsTerminateRequest(true);
        capabilities.setSupportsSetVariable(false);
        var event = new org.eclipse.lsp4j.debug.CapabilitiesEventArguments();
        event.setCapabilities(capabilities);
        client.capabilities(event);
      }
    }
    return super.launch(effectiveArgs);
  }

  @Override
  protected DebugSource resolveDebugSource(
      String program, String originalSource, Map<String, Object> launchArguments) {
    if (javaSession != null) {
      String text = selectedFormulaSection == null ? capturedOriginalSource : selectedFormulaSection.debugSource();
      int offset = selectedFormulaSection == null ? 0 : selectedFormulaSection.lineOffset();
      // 評価済みの先頭ブロックは式のステップから外し、元の行番号を保つ。
      int end = 0;
      for (var block : org.unlaxer.tinyexpression.codeblock.CodeBlockSource.parse(text)) {
        end = text.offsetByCodePoints(0, block.span().end());
      }
      while (end < text.length() && Character.isWhitespace(text.charAt(end))) end++;
      return debugSource(text.substring(end), offset + (int) text.substring(0, end).chars()
          .filter(c -> c == '\n').count());
    }
    if (selectedFormulaSection == null) {
      return super.resolveDebugSource(program, originalSource, launchArguments);
    }
    return debugSource(
        selectedFormulaSection.debugSource(), selectedFormulaSection.lineOffset());
  }

  @Override
  protected Map<String, String> runtimeVariables(
      String source, String runtimeMode, Map<String, Object> launchArguments) {
    if (javaSession != null) return javaValues;
    if (selectedFormulaSection != null) {
      // Evaluate the dependency graph exactly once. Calling debugVariables first would execute
      // the selected formula a second time, which is observable for Java/side-effect formulas.
      return TinyExpressionDapRuntimeBridge.debugFormulaInfoVariables(
          capturedOriginalSource, selectedCalculatorName, injectedVariables);
    }
    return TinyExpressionDapRuntimeBridge.debugVariables(source, runtimeMode, injectedVariables);
  }

  // =========================================================================
  // configurationDone — run P4 probe after base parse
  // =========================================================================

  @Override
  public CompletableFuture<Void> configurationDone(
      org.eclipse.lsp4j.debug.ConfigurationDoneArguments args) {
    if (aotSession != null) {
      AotProgramSession session = aotSession;
      // The program runs off the message thread so that disconnect/terminate can stop it.
      CompletableFuture.runAsync(() -> runAot(session));
      return CompletableFuture.completedFuture(null);
    }
    JavaBlockSession session = javaSession;
    if (session != null) {
      if (configuring) return CompletableFuture.failedFuture(new IllegalStateException("評価済みです"));
      configuring = true;
      Thread.startVirtualThread(() -> evaluateJava(session, args));
      return CompletableFuture.completedFuture(null);
    }
    CompletableFuture<Void> base = super.configurationDone(args);
    return base.thenRun(this::runP4Probe);
  }

  private void evaluateJava(JavaBlockSession session, org.eclipse.lsp4j.debug.ConfigurationDoneArguments args) {
    try {
      var values = session.evaluate();
      synchronized (this) {
        if (javaSession != session) return;
        javaValues = values;
        if (session.returning()) stopOnEntry = true;
        super.configurationDone(args).join();
        runP4Probe();
      }
    } catch (Exception error) {
      synchronized (this) {
        if (javaSession != session) return;
        sendOutputEvent("stderr", "Java 評価を終了しました " + error + "\n");
        finishProcess(1);
      }
    }
  }

  synchronized void closeJava() {
    var session = javaSession;
    javaSession = null;
    if (session != null) session.close();
  }

  private JavaBlockSession.Stop javaStop() {
    var session = javaSession;
    return session == null ? null : session.stopped;
  }

  private CompletableFuture<Void> move(JavaBlockSession.Move move) {
    var stop = javaStop();
    if (stop == null || !stop.resume().complete(move)) {
      return CompletableFuture.failedFuture(new IllegalStateException("Java の停止中だけ操作できます"));
    }
    return CompletableFuture.completedFuture(null);
  }

  @Override
  public CompletableFuture<Void> stepIn(org.eclipse.lsp4j.debug.StepInArguments args) {
    return move(JavaBlockSession.Move.INTO);
  }

  @Override
  public CompletableFuture<Void> stepOut(org.eclipse.lsp4j.debug.StepOutArguments args) {
    return move(JavaBlockSession.Move.OUT);
  }

  // =========================================================================
  // variables — append P4 runtime markers
  // =========================================================================

  @Override
  public CompletableFuture<VariablesResponse> variables(VariablesArguments args) {
    var stop = javaStop();
    if (stop != null) return CompletableFuture.completedFuture(stop.variables(args.getVariablesReference()));
    if (aotSession != null) return CompletableFuture.completedFuture(aotVariables());
    return super.variables(args).thenApply(response -> {
      List<Variable> vars = new ArrayList<>(Arrays.asList(response.getVariables()));

      // Show injected variables (from launch.json "variables" map) in the Variables view
      for (Map.Entry<String, Object> entry : injectedVariables.entrySet()) {
        vars.add(makeVar("$" + entry.getKey(), String.valueOf(entry.getValue())));
      }

      // Show P4 probe metadata
      if (!"not-evaluated".equals(p4AstNodeType)) {
        addIfAbsent(vars, "_tinyP4ParserUsed", String.valueOf(p4ParserUsed));
        addIfAbsent(vars, "_tinyP4AstNodeType", p4AstNodeType);
        if (!p4AstNodePath.isEmpty()) {
          addIfAbsent(vars, "_tinyP4AstNodePath", p4AstNodePath);
        }
      }

      response.setVariables(vars.toArray(new Variable[0]));
      return response;
    });
  }

  @Override
  public CompletableFuture<SetVariableResponse> setVariable(SetVariableArguments args) {
    if (aotSession != null) return unsupportedInAot("setVariable");
    if (javaSession != null) return CompletableFuture.failedFuture(
        new IllegalStateException("Java の再実行を避けるため変数は読み取り専用です"));
    String requestedName = args.getName();
    String name = requestedName != null && requestedName.startsWith("$")
        ? requestedName.substring(1) : requestedName;
    if (args.getVariablesReference() != 1 || name == null || !injectedVariables.containsKey(name)) {
      return CompletableFuture.failedFuture(
          new IllegalArgumentException("Only injected CalculationContext variables are editable"));
    }

    Object previous = injectedVariables.get(name);
    Object value;
    try {
      value = parseEditedValue(args.getValue(), previous);
    } catch (IllegalArgumentException error) {
      return CompletableFuture.failedFuture(error);
    }
    injectedVariables.put(name, value);
    collectRuntimeProbeVariables();

    SetVariableResponse response = new SetVariableResponse();
    response.setValue(String.valueOf(value));
    response.setType(value.getClass().getSimpleName());
    response.setVariablesReference(0);
    return CompletableFuture.completedFuture(response);
  }

  // =========================================================================
  // evaluate — Debug Console expression evaluation with variable substitution
  // =========================================================================

  @Override
  public CompletableFuture<org.eclipse.lsp4j.debug.EvaluateResponse> evaluate(
      org.eclipse.lsp4j.debug.EvaluateArguments args) {
    if (aotSession != null) return unsupportedInAot("evaluate");
    String expression = args.getExpression();
    if (expression == null || expression.isBlank()) {
      org.eclipse.lsp4j.debug.EvaluateResponse response = new org.eclipse.lsp4j.debug.EvaluateResponse();
      response.setResult("");
      response.setVariablesReference(0);
      return CompletableFuture.completedFuture(response);
    }

    String result = TinyExpressionDapRuntimeBridge.evaluateForDisplay(
        expression.strip(), capturedRuntimeMode, injectedVariables);

    org.eclipse.lsp4j.debug.EvaluateResponse response = new org.eclipse.lsp4j.debug.EvaluateResponse();
    response.setResult(result);
    response.setVariablesReference(0);
    return CompletableFuture.completedFuture(response);
  }

  // =========================================================================
  // AOT program mode (issue #265)
  //
  // launch.json: "aotProgram" is the output directory of tinyexpression-aot build or
  // build-document, "program" the source it was built from. The program runs once on
  // configurationDone with one request ("aotRequest", plus "variables" and "calculatorName").
  // A failure stops with reason "exception" at the failing formula. Nothing is stepped:
  // the capabilities event withdraws what this mode cannot do, and those requests fail.
  // =========================================================================

  private void launchAot(Map<String, Object> args) {
    String program = args.get("program") == null ? "" : String.valueOf(args.get("program"));
    if (program.isBlank()) {
      throw new IllegalArgumentException("aotProgram needs \"program\": the source it was built from");
    }
    String source = readProgram(program);
    java.time.Duration timeout = AotProgramSession.DEFAULT_TIMEOUT;
    Object millis = args.get("timeoutMillis");
    if (millis != null) {
      if (!(millis instanceof Number number) || number.doubleValue() <= 0
          || number.doubleValue() != Math.rint(number.doubleValue())) {
        throw new IllegalArgumentException("timeoutMillis must be a positive integer");
      }
      timeout = java.time.Duration.ofMillis(number.longValue());
    }
    AotProgramSession session =
        AotProgramSession.open(String.valueOf(args.get("aotProgram")), source, timeout);
    injectedVariables.clear();
    if (args.get("variables") instanceof Map<?, ?> variables) {
      for (Map.Entry<?, ?> entry : variables.entrySet()) {
        if (entry.getKey() instanceof String key && entry.getValue() != null) {
          injectedVariables.put(key.startsWith("$") ? key.substring(1) : key, entry.getValue());
        }
      }
    }
    String calculatorName = String.valueOf(args.getOrDefault("calculatorName", "")).strip();
    aotRequest = AotProgramSession.request(args.get("aotRequest"), injectedVariables, calculatorName,
        AotProgramSession.DOCUMENT_FORMAT.equals(session.format()));
    pendingProgram = program;
    launchArguments = new java.util.LinkedHashMap<>(args);
    aotSession = session;
    if (client != null) {
      org.eclipse.lsp4j.debug.CapabilitiesEventArguments event =
          new org.eclipse.lsp4j.debug.CapabilitiesEventArguments();
      event.setCapabilities(aotCapabilities());
      client.capabilities(event);
      client.initialized();
    }
  }

  /** What an AOT program session can do: run, stop at its failure, terminate. */
  static Capabilities aotCapabilities() {
    Capabilities capabilities = new Capabilities();
    capabilities.setSupportsConfigurationDoneRequest(true);
    capabilities.setSupportsExceptionInfoRequest(true);
    capabilities.setSupportsTerminateRequest(true);
    capabilities.setSupportsSetVariable(false);
    capabilities.setSupportsEvaluateForHovers(false);
    capabilities.setSupportsStepBack(false);
    capabilities.setSupportsStepInTargetsRequest(false);
    capabilities.setSupportsGotoTargetsRequest(false);
    capabilities.setSupportsRestartFrame(false);
    capabilities.setSupportsConditionalBreakpoints(false);
    capabilities.setSupportsHitConditionalBreakpoints(false);
    capabilities.setSupportsFunctionBreakpoints(false);
    capabilities.setSupportsDataBreakpoints(false);
    capabilities.setSupportsInstructionBreakpoints(false);
    capabilities.setSupportsLogPoints(false);
    capabilities.setSupportsCompletionsRequest(false);
    capabilities.setSupportsReadMemoryRequest(false);
    capabilities.setSupportsDisassembleRequest(false);
    capabilities.setSupportsSteppingGranularity(false);
    return capabilities;
  }

  private void runAot(AotProgramSession session) {
    AotProgramSession.Outcome outcome;
    try {
      sendOutputEvent("console", "Running the AOT program " + session.binary() + "\n");
      outcome = session.run(aotRequest);
    } catch (Exception failure) {
      if (failure instanceof InterruptedException) Thread.currentThread().interrupt();
      outcome = new AotProgramSession.Outcome(false, -1, "", "ProgramFailure",
          "could not run the AOT program: " + failure.getMessage(), java.util.Optional.empty());
    }
    if (aotSession != session) return; // a new launch replaced this one
    aotOutcome = outcome;
    if (!outcome.response().isEmpty()) sendOutputEvent("stdout", outcome.response() + "\n");
    if (outcome.ok() || outcome.location().isEmpty()) {
      if (!outcome.ok()) sendOutputEvent("stderr", outcome.errorKind() + ": " + outcome.message() + "\n");
      finishProcess(outcome.exitCode());
      return;
    }
    AotProgramSession.Location location = outcome.location().get();
    int[] start = session.lineColumn(location.start());
    org.eclipse.lsp4j.debug.OutputEventArguments located = new org.eclipse.lsp4j.debug.OutputEventArguments();
    located.setCategory("stderr");
    located.setOutput(location.name() + " failed: " + outcome.errorKind() + ": " + outcome.message() + "\n");
    located.setSource(aotSource());
    located.setLine(start[0]);
    located.setColumn(start[1]);
    if (client != null) client.output(located);
    org.eclipse.lsp4j.debug.StoppedEventArguments stopped = new org.eclipse.lsp4j.debug.StoppedEventArguments();
    stopped.setReason("exception");
    stopped.setDescription(location.name() + " failed");
    stopped.setText(outcome.errorKind() + ": " + outcome.message());
    stopped.setThreadId(1);
    stopped.setAllThreadsStopped(true);
    if (client != null) client.stopped(stopped);
  }

  private void sendOutputEvent(String category, String text) {
    if (client == null) return;
    org.eclipse.lsp4j.debug.OutputEventArguments event = new org.eclipse.lsp4j.debug.OutputEventArguments();
    event.setCategory(category);
    event.setOutput(text);
    client.output(event);
  }

  private void finishProcess(int exitCode) {
    if (client == null) return;
    org.eclipse.lsp4j.debug.ExitedEventArguments exited = new org.eclipse.lsp4j.debug.ExitedEventArguments();
    exited.setExitCode(exitCode);
    client.exited(exited);
    client.terminated(new org.eclipse.lsp4j.debug.TerminatedEventArguments());
  }

  private org.eclipse.lsp4j.debug.Source aotSource() {
    org.eclipse.lsp4j.debug.Source source = new org.eclipse.lsp4j.debug.Source();
    source.setPath(pendingProgram);
    source.setName(Path.of(pendingProgram).getFileName().toString());
    return source;
  }

  private static <T> CompletableFuture<T> unsupportedInAot(String request) {
    return CompletableFuture.failedFuture(new org.eclipse.lsp4j.jsonrpc.ResponseErrorException(
        new org.eclipse.lsp4j.jsonrpc.messages.ResponseError(
            org.eclipse.lsp4j.jsonrpc.messages.ResponseErrorCode.InvalidRequest,
            request + " is not supported for an AOT program (see the capabilities event)", null)));
  }

  private VariablesResponse aotVariables() {
    List<Variable> variables = new ArrayList<>();
    AotProgramSession.Outcome outcome = aotOutcome;
    if (outcome != null) {
      outcome.location().ifPresent(location -> variables.add(makeVar("formula", location.name())));
      if (outcome.errorKind() != null) variables.add(makeVar("errorKind", outcome.errorKind()));
      if (outcome.message() != null) variables.add(makeVar("message", outcome.message()));
      variables.add(makeVar("exitCode", String.valueOf(outcome.exitCode())));
      variables.add(makeVar("response", outcome.response()));
    }
    for (Map.Entry<String, Object> entry : injectedVariables.entrySet()) {
      variables.add(makeVar("$" + entry.getKey(), String.valueOf(entry.getValue())));
    }
    VariablesResponse response = new VariablesResponse();
    response.setVariables(variables.toArray(new Variable[0]));
    return response;
  }

  @Override
  public CompletableFuture<org.eclipse.lsp4j.debug.StackTraceResponse> stackTrace(
      org.eclipse.lsp4j.debug.StackTraceArguments args) {
    var stop = javaStop();
    if (stop != null) return CompletableFuture.completedFuture(stop.trace());
    if (aotSession == null) return super.stackTrace(args);
    org.eclipse.lsp4j.debug.StackTraceResponse response = new org.eclipse.lsp4j.debug.StackTraceResponse();
    AotProgramSession.Outcome outcome = aotOutcome;
    if (outcome == null || outcome.location().isEmpty()) {
      response.setStackFrames(new org.eclipse.lsp4j.debug.StackFrame[0]);
      response.setTotalFrames(0);
      return CompletableFuture.completedFuture(response);
    }
    AotProgramSession.Location location = outcome.location().get();
    int[] start = aotSession.lineColumn(location.start());
    int[] end = aotSession.lineColumn(location.end());
    org.eclipse.lsp4j.debug.StackFrame frame = new org.eclipse.lsp4j.debug.StackFrame();
    frame.setId(0);
    frame.setName(location.name() + " (" + outcome.errorKind() + ")");
    frame.setSource(aotSource());
    frame.setLine(start[0]);
    frame.setColumn(start[1]);
    frame.setEndLine(end[0]);
    frame.setEndColumn(end[1]);
    response.setStackFrames(new org.eclipse.lsp4j.debug.StackFrame[] {frame});
    response.setTotalFrames(1);
    return CompletableFuture.completedFuture(response);
  }

  @Override
  public CompletableFuture<org.eclipse.lsp4j.debug.ScopesResponse> scopes(
      org.eclipse.lsp4j.debug.ScopesArguments args) {
    var stop = javaStop();
    if (stop != null) return CompletableFuture.completedFuture(stop.scopes(args.getFrameId()));
    if (aotSession == null) return super.scopes(args);
    org.eclipse.lsp4j.debug.Scope scope = new org.eclipse.lsp4j.debug.Scope();
    scope.setName("AOT program");
    scope.setVariablesReference(1);
    scope.setExpensive(false);
    org.eclipse.lsp4j.debug.ScopesResponse response = new org.eclipse.lsp4j.debug.ScopesResponse();
    response.setScopes(new org.eclipse.lsp4j.debug.Scope[] {scope});
    return CompletableFuture.completedFuture(response);
  }

  @Override
  public CompletableFuture<org.eclipse.lsp4j.debug.ExceptionInfoResponse> exceptionInfo(
      org.eclipse.lsp4j.debug.ExceptionInfoArguments args) {
    var stop = javaStop();
    if (stop != null && stop.exception() != null) {
      var info = new org.eclipse.lsp4j.debug.ExceptionInfoResponse();
      info.setExceptionId(stop.exception());
      info.setBreakMode(org.eclipse.lsp4j.debug.ExceptionBreakMode.ALWAYS);
      return CompletableFuture.completedFuture(info);
    }
    AotProgramSession.Outcome outcome = aotOutcome;
    if (aotSession == null || outcome == null || outcome.ok()) return unsupportedInAot("exceptionInfo");
    org.eclipse.lsp4j.debug.ExceptionInfoResponse response = new org.eclipse.lsp4j.debug.ExceptionInfoResponse();
    response.setExceptionId(outcome.errorKind() == null ? "error" : outcome.errorKind());
    response.setDescription(outcome.message());
    response.setBreakMode(org.eclipse.lsp4j.debug.ExceptionBreakMode.ALWAYS);
    return CompletableFuture.completedFuture(response);
  }

  @Override
  public CompletableFuture<org.eclipse.lsp4j.debug.SetBreakpointsResponse> setBreakpoints(
      org.eclipse.lsp4j.debug.SetBreakpointsArguments args) {
    if (aotSession == null) {
      var session = javaSession;
      return super.setBreakpoints(args).thenApply(response -> {
        if (session != null) {
          var points = response.getBreakpoints();
          if (points.length == 0 || points[0].isVerified()) {
            session.setLines(Arrays.stream(points).map(org.eclipse.lsp4j.debug.Breakpoint::getLine)
                .collect(java.util.stream.Collectors.toUnmodifiableSet()));
          }
        }
        return response;
      });
    }
    org.eclipse.lsp4j.debug.SourceBreakpoint[] requested = args.getBreakpoints();
    int count = requested == null ? 0 : requested.length;
    org.eclipse.lsp4j.debug.Breakpoint[] breakpoints = new org.eclipse.lsp4j.debug.Breakpoint[count];
    for (int i = 0; i < count; i++) {
      org.eclipse.lsp4j.debug.Breakpoint breakpoint = new org.eclipse.lsp4j.debug.Breakpoint();
      breakpoint.setVerified(false);
      breakpoint.setLine(requested[i].getLine());
      breakpoint.setMessage("An AOT program runs to the end; it stops only where a formula fails");
      breakpoints[i] = breakpoint;
    }
    org.eclipse.lsp4j.debug.SetBreakpointsResponse response = new org.eclipse.lsp4j.debug.SetBreakpointsResponse();
    response.setBreakpoints(breakpoints);
    return CompletableFuture.completedFuture(response);
  }

  @Override
  public CompletableFuture<Void> next(org.eclipse.lsp4j.debug.NextArguments args) {
    if (aotSession != null) return unsupportedInAot("next");
    if (javaStop() != null) return move(JavaBlockSession.Move.OVER);
    return super.next(args);
  }

  @Override
  public CompletableFuture<org.eclipse.lsp4j.debug.ContinueResponse> continue_(
      org.eclipse.lsp4j.debug.ContinueArguments args) {
    if (javaStop() != null) return move(JavaBlockSession.Move.CONTINUE).thenApply(ignored -> {
      var response = new org.eclipse.lsp4j.debug.ContinueResponse();
      response.setAllThreadsContinued(true);
      return response;
    });
    if (aotSession == null) return super.continue_(args);
    AotProgramSession.Outcome outcome = aotOutcome;
    if (outcome == null) return unsupportedInAot("continue before the program finished");
    org.eclipse.lsp4j.debug.ContinueResponse response = new org.eclipse.lsp4j.debug.ContinueResponse();
    response.setAllThreadsContinued(true);
    finishProcess(outcome.exitCode());
    return CompletableFuture.completedFuture(response);
  }

  @Override
  public CompletableFuture<Void> terminate(org.eclipse.lsp4j.debug.TerminateArguments args) {
    if (javaSession != null) {
      closeJava();
      client.terminated(new org.eclipse.lsp4j.debug.TerminatedEventArguments());
      return super.disconnect(new org.eclipse.lsp4j.debug.DisconnectArguments());
    }
    AotProgramSession session = aotSession;
    if (session == null) {
      return CompletableFuture.failedFuture(new org.eclipse.lsp4j.jsonrpc.ResponseErrorException(
          new org.eclipse.lsp4j.jsonrpc.messages.ResponseError(
              org.eclipse.lsp4j.jsonrpc.messages.ResponseErrorCode.InvalidRequest,
              "terminate is supported only for an AOT program session", null)));
    }
    session.kill();
    aotSession = null;
    if (client != null) client.terminated(new org.eclipse.lsp4j.debug.TerminatedEventArguments());
    return CompletableFuture.completedFuture(null);
  }

  @Override
  public CompletableFuture<Void> disconnect(org.eclipse.lsp4j.debug.DisconnectArguments args) {
    AotProgramSession session = aotSession;
    closeJava();
    if (session != null) session.kill();
    return super.disconnect(args);
  }

  // =========================================================================
  // Private helpers
  // =========================================================================

  private static void addIfAbsent(List<Variable> variables, String name, String value) {
    if (variables.stream().noneMatch(variable -> name.equals(variable.getName()))) {
      variables.add(makeVar(name, value));
    }
  }

  private static Object parseEditedValue(String text, Object previous) {
    String value = text == null ? "" : text.strip();
    if (previous instanceof Number) {
      try {
        return new BigDecimal(value);
      } catch (NumberFormatException error) {
        throw new IllegalArgumentException("Expected a JSON number for this variable: " + value, error);
      }
    }
    if (previous instanceof Boolean) {
      if (!"true".equalsIgnoreCase(value) && !"false".equalsIgnoreCase(value)) {
        throw new IllegalArgumentException("Expected true or false for this variable: " + value);
      }
      return Boolean.valueOf(value);
    }
    if (value.length() >= 2
        && ((value.startsWith("\"") && value.endsWith("\""))
            || (value.startsWith("'") && value.endsWith("'")))) {
      return value.substring(1, value.length() - 1);
    }
    return value;
  }

  private void runP4Probe() {
    String content = sourceContent;
    if (content == null || content.isBlank()) return;
    try {
      TinyExpressionP4AST ast = P4PreferredAstMapper.parse(content.strip());
      p4ParserUsed = true;
      p4AstNodeType = ast.getClass().getSimpleName();
      p4AstNodePath = buildAstNodePath(ast);
    } catch (Exception e) {
      p4ParserUsed = false;
      p4AstNodeType = "parse-failed";
      p4AstNodePath = "";
    }
  }

  private static String readProgram(String program) {
    if (program == null || program.isBlank()) {
      return "";
    }
    try {
      return Files.readString(Path.of(program));
    } catch (IOException error) {
      throw new IllegalArgumentException("Cannot read program: " + program, error);
    }
  }

  private static boolean looksLikeFormulaInfo(String source) {
    return source != null
        && source.contains("formula:")
        && source.contains("---END_OF_PART---");
  }

  private static String resolveRuntimeMode(
      String requested, FormulaInfoSourceDocument.Section section) {
    if (requested == null || requested.isBlank() || "metadata".equalsIgnoreCase(requested)) {
      return section == null ? "p4-ast" : section.runtimeMode();
    }
    if (section != null && !section.runtimeMode().equalsIgnoreCase(requested)) {
      throw new IllegalArgumentException(
          "FormulaInfo runtimeMode conflicts with executionBackend: requested=" + requested
              + ", metadata=" + section.runtimeMode()
              + ". Change executionBackend or use runtimeMode=metadata.");
    }
    return requested;
  }

  /**
   * Builds a breadth-first type-path string for the AST root node.
   * Uses the sealed {@link TinyExpressionP4AST} hierarchy — no reflection.
   */
  private static String buildAstNodePath(TinyExpressionP4AST ast) {
    List<String> path = new ArrayList<>();
    collectAstTypeNames(ast, path, 0, 3); // depth limit 3
    return String.join(" > ", path);
  }

  /** Type-safe AST visitor using sealed interface pattern matching. */
  private static void collectAstTypeNames(TinyExpressionP4AST node, List<String> path,
      int depth, int maxDepth) {
    if (node == null || depth > maxDepth) return;
    path.add(node.getClass().getSimpleName());
    // Recurse into meaningful child nodes (type-safe, no reflection)
    switch (node) {
      case TinyExpressionP4AST.FormulaExpr f -> {
        collectAstTypeNames(f.expression(), path, depth + 1, maxDepth);
      }
      case TinyExpressionP4AST.NumberVariableDeclarationExpr d -> {
        d.value().ifPresent(v -> collectAstTypeNames(v, path, depth + 1, maxDepth));
      }
      case TinyExpressionP4AST.StringVariableDeclarationExpr d -> {
        d.value().ifPresent(v -> collectAstTypeNames(v, path, depth + 1, maxDepth));
      }
      case TinyExpressionP4AST.BooleanVariableDeclarationExpr d -> {
        d.value().ifPresent(v -> collectAstTypeNames(v, path, depth + 1, maxDepth));
      }
      case TinyExpressionP4AST.ObjectVariableDeclarationExpr d -> {
        d.value().ifPresent(v -> collectAstTypeNames(v, path, depth + 1, maxDepth));
      }
      case TinyExpressionP4AST.ArgumentsExpr a -> {
        a.values().stream().limit(1)
            .forEach(v -> collectAstTypeNames(v, path, depth + 1, maxDepth));
      }
      case TinyExpressionP4AST.BinaryExpr b -> {
        collectAstTypeNames(b.left(), path, depth + 1, maxDepth);
        b.right().stream().limit(1)
            .forEach(r -> collectAstTypeNames(r, path, depth + 1, maxDepth));
      }
      case TinyExpressionP4AST.StringComparisonExpr sc2 -> {
        collectAstTypeNames(sc2.left(), path, depth + 1, maxDepth);
        collectAstTypeNames(sc2.right(), path, depth + 1, maxDepth);
      }
      case TinyExpressionP4AST.ComparisonExpr c -> {
        collectAstTypeNames(c.left(), path, depth + 1, maxDepth);
        collectAstTypeNames(c.right(), path, depth + 1, maxDepth);
      }
      case TinyExpressionP4AST.IfExpr i -> {
        collectAstTypeNames(i.condition(), path, depth + 1, maxDepth);
        collectAstTypeNames(i.thenExpr(), path, depth + 1, maxDepth);
      }
      case TinyExpressionP4AST.ExpressionExpr e ->
          collectAstTypeNameIfPresent(e.value(), path, depth, maxDepth);
      case TinyExpressionP4AST.BranchExpressionExpr b ->
          collectAstTypeNameIfPresent(b.value(), path, depth, maxDepth);
      case TinyExpressionP4AST.TernaryExpr t -> {
        collectAstTypeNames(t.condition(), path, depth + 1, maxDepth);
        collectAstTypeNames(t.thenExpr(), path, depth + 1, maxDepth);
      }
      case TinyExpressionP4AST.MethodInvocationExpr m ->
          m.args().ifPresent(a -> collectAstTypeNames(a, path, depth + 1, maxDepth));
      case TinyExpressionP4AST.NumberMethodDeclarationExpr m ->
          collectAstTypeNames(m.expression(), path, depth + 1, maxDepth);
      case TinyExpressionP4AST.StringMethodDeclarationExpr m ->
          collectAstTypeNames(m.expression(), path, depth + 1, maxDepth);
      case TinyExpressionP4AST.BooleanMethodDeclarationExpr m ->
          collectAstTypeNames(m.expression(), path, depth + 1, maxDepth);
      case TinyExpressionP4AST.ObjectMethodDeclarationExpr m ->
          collectAstTypeNames(m.expression(), path, depth + 1, maxDepth);
      case TinyExpressionP4AST.MethodParametersExpr p -> p.values().stream().limit(1)
          .forEach(v -> collectAstTypeNames(v, path, depth + 1, maxDepth));
      case TinyExpressionP4AST.MethodParameterExpr p -> {}
      case TinyExpressionP4AST.VariableRefExpr v -> {}
      case TinyExpressionP4AST.StringCastVariableRefExpr v -> {}
      case TinyExpressionP4AST.StringTypedVariableRefExpr v -> {}
      case TinyExpressionP4AST.QualifiedNameExpr q -> {}
      case TinyExpressionP4AST.OnlyIfAbsentExpr o -> {}
      case TinyExpressionP4AST.NumberMatchExpr nm -> {
        collectAstTypeNames(nm.firstCase(), path, depth + 1, maxDepth);
      }
      case TinyExpressionP4AST.StringMatchExpr sm -> {
        collectAstTypeNames(sm.firstCase(), path, depth + 1, maxDepth);
      }
      case TinyExpressionP4AST.BooleanMatchExpr bm -> {
        collectAstTypeNames(bm.firstCase(), path, depth + 1, maxDepth);
      }
      case TinyExpressionP4AST.NumberCaseExpr nc -> {
        collectAstTypeNames(nc.condition(), path, depth + 1, maxDepth);
      }
      case TinyExpressionP4AST.StringCaseExpr sc -> {
        collectAstTypeNames(sc.condition(), path, depth + 1, maxDepth);
      }
      case TinyExpressionP4AST.BooleanCaseExpr bc -> {
        collectAstTypeNames(bc.condition(), path, depth + 1, maxDepth);
      }
      case TinyExpressionP4AST.NumberDefaultCaseExpr nd -> {}
      case TinyExpressionP4AST.StringDefaultCaseExpr sd -> {}
      case TinyExpressionP4AST.BooleanDefaultCaseExpr bd -> {}
      case TinyExpressionP4AST.NumberCaseValueExpr nv -> {
        collectAstTypeNames(nv.value(), path, depth + 1, maxDepth);
      }
      case TinyExpressionP4AST.StringCaseValueExpr sv -> {
        collectAstTypeNames(sv.value(), path, depth + 1, maxDepth);
      }
      case TinyExpressionP4AST.BooleanCaseValueExpr bv -> {
        collectAstTypeNames(bv.value(), path, depth + 1, maxDepth);
      }
      case TinyExpressionP4AST.StringConcatExpr se -> {}
      case TinyExpressionP4AST.BooleanOrExpr be -> {}
      case TinyExpressionP4AST.ObjectExpr oe -> {}
      case TinyExpressionP4AST.CodeBlockExpr cb -> {}
      case TinyExpressionP4AST.ImportDeclarationExpr id -> {}
      case TinyExpressionP4AST.ExternalBooleanInvocationExpr eb -> {}
      case TinyExpressionP4AST.ExternalNumberInvocationExpr en -> {}
      case TinyExpressionP4AST.ExternalStringInvocationExpr es -> {}
      case TinyExpressionP4AST.ExternalObjectInvocationExpr eo -> {}
      case TinyExpressionP4AST.BooleanAndExpr ba -> {}
      case TinyExpressionP4AST.BooleanXorExpr bx -> {}
      case TinyExpressionP4AST.BooleanFactorExpr bf -> {}
      case TinyExpressionP4AST.BooleanEqualityExpr beq -> {}
      case TinyExpressionP4AST.SinExpr s -> {}
      case TinyExpressionP4AST.CosExpr s -> {}
      case TinyExpressionP4AST.TanExpr s -> {}
      case TinyExpressionP4AST.SqrtExpr s -> {}
      case TinyExpressionP4AST.MinExpr s -> {}
      case TinyExpressionP4AST.MaxExpr s -> {}
      case TinyExpressionP4AST.RandomExpr s -> {}
      case TinyExpressionP4AST.AbsExpr s -> {}
      case TinyExpressionP4AST.RoundExpr s -> {}
      case TinyExpressionP4AST.CeilExpr s -> {}
      case TinyExpressionP4AST.FloorExpr s -> {}
      case TinyExpressionP4AST.PowExpr s -> {}
      case TinyExpressionP4AST.LogExpr s -> {}
      case TinyExpressionP4AST.ExpExpr s -> {}
      case TinyExpressionP4AST.NotExpr s -> {}
      case TinyExpressionP4AST.ToNumExpr s -> {}
      case TinyExpressionP4AST.ToUpperCaseExpr s -> {}
      case TinyExpressionP4AST.ToLowerCaseExpr s -> {}
      case TinyExpressionP4AST.TrimExpr s -> {}
      case TinyExpressionP4AST.LengthExpr s -> {}
      case TinyExpressionP4AST.ToUpperCaseDotExpr s -> {}
      case TinyExpressionP4AST.ToLowerCaseDotExpr s -> {}
      case TinyExpressionP4AST.TrimDotExpr s -> {}
      case TinyExpressionP4AST.LengthDotExpr s -> {}
      case TinyExpressionP4AST.ArgumentExpressionExpr s -> {}
      case TinyExpressionP4AST.StartsWithExpr s -> {}
      case TinyExpressionP4AST.StartsWithDotExpr s -> {}
      case TinyExpressionP4AST.EndsWithExpr s -> {}
      case TinyExpressionP4AST.EndsWithDotExpr s -> {}
      case TinyExpressionP4AST.ContainsExpr s -> {}
      case TinyExpressionP4AST.ContainsDotExpr s -> {}
      case TinyExpressionP4AST.InExpr s -> {}
      case TinyExpressionP4AST.IsPresentExpr s -> {}
      case TinyExpressionP4AST.InTimeRangeExpr s -> {}
      case TinyExpressionP4AST.InDayTimeRangeExpr s -> {}
      case TinyExpressionP4AST.SliceExpr s -> {}
    }
  }

  private static void collectAstTypeNameIfPresent(Object value, List<String> path,
      int depth, int maxDepth) {
    if (value instanceof TinyExpressionP4AST ast) {
      collectAstTypeNames(ast, path, depth + 1, maxDepth);
    }
  }

  private static Variable makeVar(String name, String value) {
    Variable v = new Variable();
    v.setName(name);
    v.setValue(value);
    v.setType("String");
    v.setVariablesReference(0);
    return v;
  }
}
