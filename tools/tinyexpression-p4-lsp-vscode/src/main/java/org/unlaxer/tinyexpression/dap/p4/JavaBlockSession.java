package org.unlaxer.tinyexpression.dap.p4;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;

import com.google.gson.Gson;
import com.sun.jdi.Bootstrap;
import com.sun.jdi.Location;
import com.sun.jdi.StringReference;
import com.sun.jdi.VMDisconnectedException;
import com.sun.jdi.VirtualMachine;
import com.sun.jdi.event.BreakpointEvent;
import com.sun.jdi.event.ClassPrepareEvent;
import com.sun.jdi.event.ExceptionEvent;
import com.sun.jdi.event.LocatableEvent;
import com.sun.jdi.event.VMDeathEvent;
import com.sun.jdi.event.VMDisconnectEvent;
import com.sun.jdi.request.BreakpointRequest;
import org.eclipse.lsp4j.debug.Scope;
import org.eclipse.lsp4j.debug.ScopesResponse;
import org.eclipse.lsp4j.debug.Source;
import org.eclipse.lsp4j.debug.StackFrame;
import org.eclipse.lsp4j.debug.StackTraceResponse;
import org.eclipse.lsp4j.debug.StoppedEventArguments;
import org.eclipse.lsp4j.debug.Variable;
import org.eclipse.lsp4j.debug.VariablesResponse;
import org.unlaxer.tinyexpression.codeblock.CodeBlockSource;
import org.unlaxer.tinyexpression.loader.model.FormulaInfoSourceDocument.Section;

/** JDI のイベントを評価スレッドで処理し、DAP には停止時点の値を渡す。 */
final class JavaBlockSession {
  enum Move { CONTINUE, INTO, OVER, OUT }

  record Frame(StackFrame frame, Variable[] variables) {}
  record Stop(List<Frame> frames, String exception, CompletableFuture<Move> resume) {
    StackTraceResponse trace() {
      var result = new StackTraceResponse();
      result.setStackFrames(frames.stream().map(Frame::frame).toArray(StackFrame[]::new));
      result.setTotalFrames(frames.size());
      return result;
    }

    ScopesResponse scopes(int id) {
      Scope locals = new Scope();
      locals.setName("Java 引数とローカル変数");
      locals.setVariablesReference(id);
      var response = new ScopesResponse();
      response.setScopes(new Scope[]{locals});
      return response;
    }

    VariablesResponse variables(int id) {
      var response = new VariablesResponse();
      response.setVariables(frames.stream().filter(f -> f.frame.getId() == id)
          .findFirst().map(Frame::variables).orElseGet(() -> new Variable[0]));
      return response;
    }
  }

  private final JavaEvaluation input;
  private final String path;
  private final int column;
  private final long timeout;
  private final Map<String, List<Integer>> sourceLines = new HashMap<>();
  private final Consumer<StoppedEventArguments> notifyStop;
  private volatile Set<Integer> lines = Set.of();
  private final Map<BreakpointRequest, Integer> requests = new HashMap<>();
  volatile Stop stopped;
  private Process process;
  private boolean closed;
  private int stepDepth = -1;
  private long stepThread;

  JavaBlockSession(JavaEvaluation input, List<Section> sections, String path, int lineBase,
      int column, long timeout, Consumer<StoppedEventArguments> notifyStop) {
    this.input = input;
    this.path = path;
    this.column = column;
    this.timeout = timeout;
    this.notifyStop = notifyStop;
    if (sections.isEmpty()) index(input.source(), lineBase, false);
    for (Section section : sections) index(section.debugSource(), section.lineOffset() + lineBase, true);
  }

  private void index(String text, int offset, boolean formulaInfo) {
    if (!text.contains("```")) return;
    for (var block : CodeBlockSource.parse(text)) {
      if (!"java".equalsIgnoreCase(block.scheme())) continue;
      int start = text.offsetByCodePoints(0, block.bodySpan().start());
      int number = offset + (int) text.substring(0, start).lines().count();
      List<Integer> mapping = new ArrayList<>();
      // FormulaInfoElementParser.removeInvalids はコンパイル前に空行と # コメントを除く。
      for (String line : block.body().lines().toList()) {
        if (!formulaInfo || !(line.isBlank() || line.startsWith("#"))) mapping.add(number);
        number++;
      }
      sourceLines.put(block.identifier(), mapping);
    }
  }

  boolean hasBlocks() { return !sourceLines.isEmpty(); }
  boolean returning() { return stepDepth >= 0; }

  synchronized void setLines(Set<Integer> lines) {
    this.lines = lines;
    updateRequests();
  }

  private void updateRequests() {
    if (closed) return;
    try {
      requests.forEach((request, line) -> request.setEnabled(stepDepth > 0 || lines.contains(line)));
    } catch (VMDisconnectedException finished) {
      // 評価終了と重なった場合は式側に設定した停止点だけを使う。
    }
  }

  synchronized void close() {
    closed = true;
    requests.clear();
    if (process != null && process.isAlive()) {
      process.destroyForcibly();
      process.onExit().join();
    }
    if (stopped != null) stopped.resume.complete(Move.CONTINUE);
  }

  private synchronized void start(String address, Path request, Path output) throws IOException {
    if (closed) throw new IOException("切断済み");
    process = new ProcessBuilder(ProcessHandle.current().info().command().orElse("java"),
        "--enable-preview", "-agentlib:jdwp=transport=dt_socket,server=n,suspend=y,address=" + address,
        "-cp", System.getProperty("java.class.path"), JavaEvaluation.class.getName(),
        request.toString(), output.toString())
        .redirectOutput(ProcessBuilder.Redirect.DISCARD)
        .redirectError(ProcessBuilder.Redirect.INHERIT).start();
  }

  Map<String, String> evaluate() throws Exception {
    Path dir = Files.createTempDirectory("tiny-dap-");
    Path request = dir.resolve("request.json");
    Path output = dir.resolve("result.json");
    try {
      Gson gson = new Gson();
      Files.writeString(request, gson.toJson(input));
      var listener = Bootstrap.virtualMachineManager().listeningConnectors().stream()
          .filter(c -> c.name().equals("com.sun.jdi.SocketListen")).findFirst().orElseThrow();
      var args = listener.defaultArguments();
      args.get("localAddress").setValue("127.0.0.1");
      args.get("timeout").setValue(Long.toString(Math.min(timeout, 10000)));
      String address = listener.startListening(args);
      VirtualMachine vm;
      try {
        start(address, request, output);
        vm = listener.accept(args);
      } finally {
        listener.stopListening(args);
      }
      try {
        debug(vm);
      } catch (VMDisconnectedException disconnected) {
        // 正常終了でも VMDisconnectEvent より先に切断されることがある。
      }
      if (!process.waitFor(2, TimeUnit.SECONDS)) throw new TimeoutException();
      if (process.exitValue() != 0 || !Files.exists(output)) throw new IOException("評価 JVM が異常終了しました");
      return gson.fromJson(Files.readString(output), JavaEvaluation.Result.class).values();
    } finally {
      close();
      Files.deleteIfExists(request);
      Files.deleteIfExists(output);
      Files.deleteIfExists(dir);
    }
  }

  private void debug(VirtualMachine vm) throws Exception {
    var manager = vm.eventRequestManager();
    for (String name : sourceLines.keySet()) {
      var prepare = manager.createClassPrepareRequest();
      prepare.addClassFilter(name);
      prepare.enable();
      var exceptions = manager.createExceptionRequest(null, true, true);
      exceptions.addClassFilter(name);
      exceptions.enable();
    }
    long deadline = deadline();
    while (true) {
      long remaining = deadline - System.nanoTime();
      if (remaining <= 0) throw new TimeoutException();
      var events = vm.eventQueue().remove(Math.max(1, TimeUnit.NANOSECONDS.toMillis(remaining)));
      if (events == null) throw new TimeoutException();
      for (var event : events) {
        if (event instanceof VMDeathEvent || event instanceof VMDisconnectEvent) return;
        if (event instanceof ClassPrepareEvent prepared) {
          // 全ブロックの行表を使うと、JDK や生成コードをステップせずに
          // 別クラスへの stepIn と停止中のブレークポイント変更を扱える。
          synchronized (this) {
            for (Location loc : prepared.referenceType().allLineLocations()) {
              requests.put(manager.createBreakpointRequest(loc), line(loc));
            }
            updateRequests();
          }
        } else if (event instanceof LocatableEvent hit && shouldStop(hit)) {
          pause(hit);
          deadline = deadline();
        }
      }
      events.resume();
    }
  }

  private long deadline() { return System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeout); }

  private int line(Location location) {
    return sourceLines.get(location.declaringType().name()).get(location.lineNumber() - 1);
  }

  private boolean shouldStop(LocatableEvent hit) throws Exception {
    if (hit instanceof ExceptionEvent || lines.contains(line(hit.location()))) return true;
    return hit instanceof BreakpointEvent && stepDepth > 0 && hit.thread().uniqueID() == stepThread
        && hit.thread().frameCount() <= stepDepth;
  }

  private void pause(LocatableEvent hit) throws Exception {
    var thread = hit.thread();
    List<Frame> frames = new ArrayList<>();
    for (var frame : thread.frames()) {
      Location loc = frame.location();
      String name = loc.declaringType().name();
      if (!sourceLines.containsKey(name)) continue;
      Source source = new Source();
      source.setPath(path);
      source.setName(Path.of(path).getFileName().toString());
      StackFrame visible = new StackFrame();
      visible.setId(100 + frames.size());
      visible.setSource(source);
      visible.setName(name + "#" + loc.method().name());
      visible.setLine(line(loc));
      visible.setColumn(column);
      List<Variable> variables = new ArrayList<>();
      for (var local : frame.visibleVariables()) {
        var value = frame.getValue(local);
        Variable variable = new Variable();
        variable.setName(local.name());
        variable.setType(local.typeName());
        variable.setValue(value instanceof StringReference s ? s.value() : String.valueOf(value));
        variables.add(variable);
      }
      frames.add(new Frame(visible, variables.toArray(Variable[]::new)));
    }
    String exception = hit instanceof ExceptionEvent e ? e.exception().referenceType().name() : null;
    Stop stop = new Stop(frames, exception, new CompletableFuture<>());
    StoppedEventArguments event = new StoppedEventArguments();
    event.setThreadId(1);
    event.setAllThreadsStopped(true);
    event.setReason(exception != null ? "exception" :
        lines.contains(line(hit.location())) ? "breakpoint" : "step");
    event.setDescription(exception);
    synchronized (this) {
      if (closed) return;
      stopped = stop;
      notifyStop.accept(event);
    }
    try {
      Move move = stop.resume.get(timeout, TimeUnit.MILLISECONDS);
      stepThread = thread.uniqueID();
      int depth = thread.frameCount();
      synchronized (this) {
        stepDepth = switch (move) {
          case CONTINUE -> -1;
          case INTO -> Integer.MAX_VALUE;
          case OVER -> depth;
          case OUT -> frames.size() == 1 ? 0 : depth - 1;
        };
        updateRequests();
      }
    } finally {
      stopped = null;
    }
  }
}
