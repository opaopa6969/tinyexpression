/**
 * The Java evaluation process of the playground webview (issue #217), free of the `vscode`
 * module so that `npm test` runs it under node. The process is PlaygroundEvalMain of the server
 * jar: one JSON message per line, `{id, request}` in and `{id, response}` out, in order. It runs
 * the Java code blocks of a formula, so the extension creates a JavaEvaluator only while the
 * user allows it, and this class starts the process only for a request.
 */
import { ChildProcessWithoutNullStreams, spawn } from "child_process";

export const EVAL_MAIN_CLASS = "org.unlaxer.tinyexpression.playground.PlaygroundEvalMain";

/** Longer than the 10 s limit of the process itself, plus its start. */
const ANSWER_TIMEOUT_MS = 30000;

export interface JavaCommand {
  command: string;
  args: string[];
}

export function evalCommand(javaPath: string, jvmArgs: string[], jarPath: string): JavaCommand {
  return {
    command: javaPath,
    args: [...jvmArgs, "--enable-preview", "-cp", jarPath, EVAL_MAIN_CLASS, "--allow-java-code-blocks"]
  };
}

interface Pending {
  resolve: (response: unknown) => void;
  reject: (error: Error) => void;
  timer: NodeJS.Timeout;
}

export class JavaEvaluator {
  private process: ChildProcessWithoutNullStreams | undefined;
  private pending = new Map<number, Pending>();
  private sequence = 0;
  private disposed = false;

  constructor(private readonly java: JavaCommand, private readonly log: (text: string) => void = () => undefined,
    private readonly answerTimeoutMs: number = ANSWER_TIMEOUT_MS) {}

  /** The response of one request; rejects when the process cannot answer. */
  evaluate(request: unknown): Promise<unknown> {
    if (this.disposed) return Promise.reject(new Error("Java evaluation is turned off"));
    const child = this.process ?? this.start();
    const id = ++this.sequence;
    return new Promise((resolve, reject) => {
      const timer = setTimeout(() => {
        this.stop(child, new Error(`the Java process did not answer within ${this.answerTimeoutMs} ms`));
      }, this.answerTimeoutMs);
      this.pending.set(id, { resolve, reject, timer });
      child.stdin.write(`${JSON.stringify({ id, request })}\n`);
    });
  }

  dispose(): void {
    this.disposed = true;
    if (this.process) this.stop(this.process, new Error("Java evaluation is turned off"));
  }

  private start(): ChildProcessWithoutNullStreams {
    const child = spawn(this.java.command, this.java.args, { stdio: "pipe" });
    this.process = child;
    let rest = "";
    child.stdout.setEncoding("utf8");
    child.stdout.on("data", (chunk: string) => {
      if (this.process !== child) return;
      const lines = (rest + chunk).split("\n");
      rest = lines.pop() ?? "";
      for (const line of lines) this.answer(child, line);
    });
    child.stderr.setEncoding("utf8");
    child.stderr.on("data", (text: string) => this.log(text.replace(/\s+$/, "")));
    // A write to an ended process reports here; "close" settles the requests.
    child.stdin.on("error", () => undefined);
    child.on("error", (error: Error) => this.stop(child, error));
    child.on("close", (code: number | null) =>
      this.stop(child, new Error(`the Java process ended (exit code ${code ?? "none"})`)));
    return child;
  }

  private answer(child: ChildProcessWithoutNullStreams, line: string): void {
    let message: { id?: unknown; response?: unknown };
    try {
      message = JSON.parse(line) as { id?: unknown; response?: unknown };
    } catch {
      this.stop(child, new Error("the Java process wrote something that is not an answer"));
      return;
    }
    const waiting = typeof message.id === "number" ? this.pending.get(message.id) : undefined;
    if (!waiting) return;
    this.pending.delete(message.id as number);
    clearTimeout(waiting.timer);
    waiting.resolve(message.response);
    // After a timeout the process ends by itself; the next request needs a new one.
    if ((message.response as { stage?: unknown } | null)?.stage === "timeout") {
      this.stop(child, new Error("the Java process ended after an evaluation that timed out"));
    }
  }

  /** Ends `child` (once) and fails the requests it has not answered. */
  private stop(child: ChildProcessWithoutNullStreams, reason: Error): void {
    if (this.process !== child) return;
    this.process = undefined;
    child.kill("SIGKILL");
    const waiting = [...this.pending.values()];
    this.pending.clear();
    for (const { reject, timer } of waiting) {
      clearTimeout(timer);
      reject(reason);
    }
  }
}
