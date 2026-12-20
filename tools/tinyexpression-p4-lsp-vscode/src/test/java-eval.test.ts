// node --test (npm test): the Java evaluation process of the playground (issue #217), with a
// node script in place of the JVM. TE_EVAL_JAR=<server jar> also runs the real process.
import { test } from "node:test";
import * as assert from "node:assert/strict";
import * as fs from "fs";
import * as path from "path";
import { EVAL_MAIN_CLASS, JavaEvaluator, evalCommand } from "../java-eval";

// Answers like PlaygroundEvalMain; the formula says how to misbehave.
const FAKE = `
  const lines = require("readline").createInterface({ input: process.stdin });
  lines.on("line", (line) => {
    const { id, request } = JSON.parse(line);
    if (request.formula === "exit") process.exit(9);
    if (request.formula === "silent") return;
    if (request.formula === "noise") return process.stdout.write("noise\\n");
    const response = request.formula === "endless"
      ? { ok: false, stage: "timeout" } : { ok: true, text: request.formula, pid: process.pid };
    const text = JSON.stringify({ id, response }) + "\\n";
    process.stdout.write(text.slice(0, 5));
    Atomics.wait(new Int32Array(new SharedArrayBuffer(4)), 0, 0, 20);
    process.stdout.write(text.slice(5));
  });`;
const fake = { command: process.execPath, args: ["-e", FAKE] };
interface Answer { ok: boolean; text?: string; pid?: number; stage?: string }
const ask = (java: JavaEvaluator, formula: string) => java.evaluate({ formula }) as Promise<Answer>;

test("the process is started with the explicit permission", () => {
  assert.deepEqual(evalCommand("java", ["-Xmx1g"], "/x/server.jar"), {
    command: "java",
    args: ["-Xmx1g", "--enable-preview", "-cp", "/x/server.jar", EVAL_MAIN_CLASS, "--allow-java-code-blocks"]
  });
});

test("one process answers every request", async () => {
  const java = new JavaEvaluator(fake);
  try {
    const [a, b] = await Promise.all([ask(java, "1"), ask(java, "日本")]);
    assert.equal(a.text, "1");
    assert.equal(b.text, "日本");
    assert.equal(a.pid, b.pid);
  } finally {
    java.dispose();
  }
});

test("a process that ends, blocks or talks nonsense fails the request and is replaced", async () => {
  const java = new JavaEvaluator(fake, () => undefined, 2000);
  try {
    await assert.rejects(ask(java, "exit"), /ended \(exit code 9\)/);
    assert.equal((await ask(java, "1")).text, "1");
    await assert.rejects(ask(java, "noise"), /not an answer/);
    const first = await ask(java, "1");
    assert.equal((await ask(java, "endless")).stage, "timeout");
    assert.notEqual((await ask(java, "1")).pid, first.pid);
    await assert.rejects(ask(java, "silent"), /did not answer/);
  } finally {
    java.dispose();
  }
});

test("turning it off fails what is waiting and starts nothing", async () => {
  const java = new JavaEvaluator(fake);
  const waiting = ask(java, "silent");
  java.dispose();
  await assert.rejects(waiting, /turned off/);
  await assert.rejects(ask(java, "1"), /turned off/);
});

test("a missing Java is reported", async () => {
  const java = new JavaEvaluator({ command: "/nonexistent/java", args: [] });
  await assert.rejects(ask(java, "1"), /ENOENT/);
  java.dispose();
});

test("the setting is off by default and out of reach of a workspace", () => {
  const manifest = JSON.parse(fs.readFileSync(path.resolve(__dirname, "..", "package.json"), "utf8"));
  const setting = manifest.contributes.configuration.properties["tinyExpressionP4Lsp.playground.allowJavaCodeBlocks"];
  assert.equal(setting.default, false);
  assert.equal(setting.scope, "application");
});

const jar = process.env.TE_EVAL_JAR;
test("the real process runs the code blocks of formulaInfo-test/69", { skip: !jar }, async () => {
  const java = new JavaEvaluator(evalCommand("java", [], jar as string));
  try {
    const document = fs.readFileSync(
      path.resolve(__dirname, "..", "..", "..", "src/test/resources/formulaInfo-test/69/formulaInfo.txt"), "utf8");
    const result = await java.evaluate({ operation: "runContext", document, variables: [], externals: [] }) as
      { ok: boolean; codeBlocks: { executed: boolean }; formulas: unknown[] };
    assert.equal(result.ok, true);
    assert.equal(result.codeBlocks.executed, true);
    assert.equal(result.formulas.length, 10);
  } finally {
    java.dispose();
  }
});
