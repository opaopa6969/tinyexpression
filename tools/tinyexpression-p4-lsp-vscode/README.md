# TinyExpression P4 LSP/DAP — VS Code Extension

VS Code extension that provides Language Server (LSP) and Debug Adapter (DAP) support
for TinyExpression formulas using the P4 grammar (UBNF-generated, type-safe).

## Features

- **Syntax highlighting** — keywords, variables (`$name`), numbers, strings, operators, comments
- **Semantic tokens** — type-safe classification via Parser `instanceof` (no regex)
- **Diagnostics** — rich `TE001`–`TE025` messages, catalog-aware `TE022`/`TE024`, stable `ULX-PARSE-001` machine data, and targeted Quick Fixes
- **Completion** — P4 keywords, declarations, imports, methods, and bundled/external `.tecatalog` variables with context labels
- **Language catalog** — variable / function descriptions, keyword docs and TE error texts come from [`catalog/tinyexpression-catalog.json`](../../catalog/README.md), bundled into the server jar and shared with the [playground](https://opaopa6969.github.io/tinyexpression/). `tinyExpressionP4Lsp.catalog.overridePath` merges a (partial) catalog JSON, e.g. one edited in the playground, over the bundled one
- **Hover** — AST node type, preferred root, declarations, and catalog descriptions
- **Debug (DAP)** — step execution with P4 runtime markers in Variables panel:
  - `_tinyP4ParserUsed` — whether the P4 grammar parsed the formula
  - `_tinyP4ParserExact` — whether generated P4 parsing succeeded exactly
  - `_tinyP4ParserProbeMode` — `exact`, `semantic`, or `failed` (no heuristic parse fallback)
  - `_tinyP4AstNodeType` — sealed-interface record type of the AST root
  - `_tinyP4AstNodePath` — breadth-first path through the AST
  - `parity.*` — 6-backend evaluation comparison (JAVA_CODE / AST_EVALUATOR / DSL_JAVA_CODE / P4_AST / P4_DSL)

- **AOT (issue #265, opt-in)** — Rust code block compile errors as diagnostics at their place in the source (only when `aotCompilerDiagnostics` is enabled; built on open/save, cancelled by edits, with a time limit), and a debug session that runs a `tinyexpression-aot` program and stops at the formula that failed (`aotProgram` in `launch.json`). See [docs/aot-editor-and-debugger.md](../../docs/aot-editor-and-debugger.md).

Opt-in embedded Java diagnostics and EOF completion in the existing **Java** LSP consumer are described in [EMBEDDED-LANGUAGES.md](EMBEDDED-LANGUAGES.md). That document distinguishes the current Tiny grammar adaptation from the fixed-revision Java/Rust bridge fixtures; it does not claim a Rust Tiny LSP consumer.

## Requirements

- Java 21+
- VS Code 1.85+

## Quick start

1. Install this extension (`.vsix` install or from Marketplace)
2. Run **TinyExpression P4: Open Getting Started** for the in-editor walkthrough
3. Open a `.tinyexp`, `*.formulainfo`, or `formulaInfo.txt` file — the LSP server starts automatically
4. To debug a formula: open `Run and Debug`, select **Debug TinyExpression P4**, press `F5`

The Command Palette also provides **Open Language Guide** and **Create FormulaInfo Sample**.
The guide is bundled in the VSIX, so it remains available in an offline code-server session.

The default debug configuration stops on the first generated AST node. `F10` moves through
AST nodes, `F5` continues to the next breakpoint, and the Variables view contains the selected
backend result plus the six-backend parity comparison.

```json
{
  "type": "tinyexpressionP4",
  "request": "launch",
  "name": "Debug TinyExpression P4",
  "program": "${file}",
  "runtimeMode": "metadata",
  "steppingMode": "ast",
  "stopOnEntry": true,
  "variables": {
    "score": 42,
    "inputName": "alice"
  }
}
```

For FormulaInfo documents, add `"calculatorName": "derivedScore"` to select a block.
`runtimeMode: metadata` follows that block's `executionBackend`; plain formulas use `p4-ast`.
Dependencies execute before their consumers and appear as `formulaInfo.<name>.*` values.
To change a FormulaInfo backend, edit its `executionBackend` metadata; a conflicting explicit
`runtimeMode` is rejected so the Variables view cannot report mixed execution semantics.

Fenced Java code receives embedded Java syntax highlighting. Compiling or executing it is a
separate, privileged action and is disabled by default. Trusted, isolated sessions may set
`"allowJavaCodeBlocks": true`; never enable it for untrusted formula authors.

### Java ブロックのデバッグ（JDK 21 以上）

信頼できるファイルに限り、上の起動設定に `"allowJavaCodeBlocks": true` を追加します。
未指定または `false` なら評価用 JVM は起動せず、Java ブロックも実行しません。
JDI を含む JDK が必要です。子 JVM は利用者と同じ権限で動きます。

1. `src/test/resources/formulaInfo-test/69/formulaInfo.txt` を開き、
   `"calculatorName": "callJavaCodeBlock"` を指定します。単独の式で Java ブロックを許可した場合、
   既定の `metadata` は `javacode` を選びます。明示したバックエンドは維持します。
2. 42 行目の `return target.matches(...)` にブレークポイントを置き、F5 を押します。
   Call Stack で `CheckDigits#check` を選ぶと Variables で `target` を確認できます。
   既定の入力は `not number` です。Java の引数とローカル変数は読み取り専用です。
3. F11（stepIn）はブロック内の呼び出しに入り、F10（next）は呼び出しを越え、
   Shift+F11（stepOut）は呼び出し元へ戻ります。ブロック内の throw では例外で停止します。
   ライブラリと生成コードは表示しません。
4. 最外の Java メソッドをステップで抜けると、残りの評価を進め、ほかの停止点がなければ
   式の先頭で停止します。この例では `evaluationResultNormalized` は `0` です。
   F5 で続行した場合は評価後に `stopOnEntry` と式のブレークポイントに従います。

Java の停止は式の AST・トークンの移動より先に起きます。評価後は F10 と F5 で
式をたどります。副作用を繰り返さないため Java ブロックのセッションでは
バックエンドの比較評価と変数編集を行いません。再評価には再起動が必要です。

親が `127.0.0.1` の一時ポートで接続を待つのは最長 10 秒です。
`javaDebugTimeoutMs`（既定 300000）は停止までの実行時間と停止ごとの操作待ち時間に
個別に適用します。時間切れ、終了、切断時には子 JVM を終了します。
[ADR-003](../../docs/decisions/ADR-003-java-codeblock-safety.md) も参照してください。

The playground (`TinyExpression: Open playground`) evaluates with wasm and stub values by default. The user
setting `tinyExpressionP4Lsp.playground.allowJavaCodeBlocks` (off by default, not settable in a workspace)
adds the evaluation target "Java（本物・この PC）": the real Java evaluator in a process of its own. A formula with
code blocks runs only when you press "Java で実行"; a formula without them also shows whether wasm (Rust) gives
the same result. The same warning applies: a code block is arbitrary code with your permissions
([ADR-003](https://github.com/opaopa6969/tinyexpression/blob/master/docs/decisions/ADR-003-java-codeblock-safety.md)).

`variables` values are typed JSON values and are injected into the real `CalculationContext`.
The same context values are used by the selected backend, the parity probe, and Debug Console
evaluation. Numeric values must be JSON numbers rather than quoted strings.
While stopped, injected values can be edited from VS Code's Variables view. The adapter preserves
the original number/boolean/string type, refreshes the runtime result, and uses the new value for
subsequent Debug Console evaluations.

## Playground, evaluation trace and catalog editing (issue #201)

- **TinyExpression: Open playground** (also the ▶ button in the editor title of a TinyExpression file, or the
  `TE catalog` status bar item) opens the same playground as <https://opaopa6969.github.io/tinyexpression/> in a
  webview, packaged in the VSIX (`playground-dist/`: the web build and `tinyexpression.wasm`, no JVM needed).
  It is preloaded with the active document (the selection, the FormulaInfo block at the cursor, or the whole
  formula) and the active catalog including the override.
  - **Trace / Step**: every sub-expression with its value and type as a tree (click → the span is highlighted),
    stepping in evaluation order with the stack of partial values, and the failing step with its catalog hint.
  - **Catalog editing**: edit descriptions (ja/en), examples, fix hints; add variables, functions, error codes and
    variants; the schema is validated in the page; edits apply to completion / hover / diagnostics at once.
    "Save to workspace" writes the export to `.vscode/tinyexpression-catalog.override.json`, sets
    `tinyExpressionP4Lsp.catalog.overridePath` and restarts the language server, so the LSP's hover and diagnostics
    use the edited texts.
- **TinyExpression: Import catalog from playground export** does the same for a file exported from the web
  playground (override JSON or full catalog JSON; also in the Explorer context menu of `.json` files).
- The status bar shows the active catalog (`TE catalog: bundled` or `bundled + <override file>`); click it to open
  the playground, import, open the override file or go back to the bundled catalog
  (**TinyExpression: Use the bundled catalog only**).

The VSIX grows by about 0.6 MB with the playground (the wasm is 2.1 MB uncompressed). Build the playground before
packaging (`cd playground && npm ci && npm run build:wasm && npm run build`); `npm run package` copies it
(`scripts/copy-playground.mjs`), and CI sets `TE_REQUIRE_PLAYGROUND=1` so a VSIX without it fails.

## Extension settings

| Setting | Default | Description |
|---------|---------|-------------|
| `tinyExpressionP4Lsp.server.javaPath` | `java` | Path to Java 21+ executable |
| `tinyExpressionP4Lsp.server.jarPath` | *(bundled)* | Path to `tinyexpression-p4-lsp-server.jar` |
| `tinyExpressionP4Lsp.server.jvmArgs` | `[]` | Extra JVM arguments (e.g. `-Xmx512m`) |
| `tinyExpressionP4Lsp.runtimeMode` | `metadata` | Follow FormulaInfo metadata; plain formulas default to `p4-ast` |
| `tinyExpressionP4Lsp.catalog.overridePath` | *(empty)* | A catalog JSON (e.g. a playground export) merged over the bundled catalog; relative to the workspace folder; a change restarts the server |
| `tinyExpressionP4Lsp.catalog.path` | *(empty)* | Variables from `.tecatalog` files / a catalog `.json` instead of the bundled ones |
| `tinyExpressionP4Lsp.catalog.useBundledDefault` | `true` | Use the bundled catalog's variables when `catalog.path` is empty |
| `tinyExpressionP4Lsp.aotCompilerDiagnostics.enabled` | `false` | Compile Rust code blocks with `tinyexpression-aot` on open/save and show the compiler errors (starts the compiler; user settings only) |
| `tinyExpressionP4Lsp.aotCompilerDiagnostics.command` | *(empty)* | Path to `tinyexpression-aot` (required when enabled; user settings only) |
| `tinyExpressionP4Lsp.aotCompilerDiagnostics.timeoutMillis` | `180000` | A longer compile is stopped and reported as a warning |

`runtimeMode` selects execution semantics. `steppingMode` selects the structural view and is
normally `ast` for both P4 backends. AST mapping errors terminate the debug session explicitly;
there is no hidden token-stepping fallback.

## Supported file patterns

| Pattern | Example |
|---------|---------|
| `.tinyexp` extension | `formula.tinyexp` |
| `.formulainfo` extension | `rules.formulainfo` |
| FormulaInfo filename | `formulaInfo.txt`, `formula-info.txt` |
| `default` filename | `default` |
| `emergency` filename | `emergency` |
| `*.default` pattern | `formula.default` |
| `*.emergency` pattern | `formula.emergency` |

## Building from source

```bash
# Build the fat jar (Java 21 + Maven required)
cd tools/tinyexpression-p4-lsp-vscode
mvn package -DskipTests

# Install Node dependencies and compile TypeScript
npm install
npm run compile

# Build the playground that the VSIX embeds (Rust with wasm32 + Node)
(cd ../../playground && npm ci && npm run build:wasm && npm run build)

# Package as VSIX (copies playground/dist into playground-dist/)
npm run package
npm test   # webview / catalog import helpers
```

## Architecture

```
UBNF grammar (tinyexpression-p4.ubnf)
  → unlaxer-dsl 3.0.14 code generation
  → TinyExpressionP4Parsers / AST (sealed interface) / Mapper / Evaluator
  → P4PreferredAstMapper        (preferred-root selection + compat parse)
  → TinyExpressionP4LanguageServerExt  (type-safe LSP, instanceof-based tokens)
  → TinyExpressionP4DebugAdapterExt    (DAP with AST node path)
  → tinyexpression-p4-lsp-server.jar   (fat jar, LSP + DAP)
```

The generic DAP protocol and AST/source-span traversal are generated from UBNF. TinyExpression's
hand-written adapter only supplies language-specific runtime binding through the generated
`runtimeVariables(...)` hook. Debug Console evaluation delegates to TinyExpression itself; it
does not contain a second arithmetic parser.

The module's vocabulary conformance test extracts word literals from the UBNF and compares them
with the static LSP completion vocabulary. An intentional omission must carry a reason in the
test allow-list. The extractor is kept independent of LSP internals so the same check can later
cover TextMate grammar scopes, DAP value vocabularies, and files bundled in the VSIX.

AST stepping is currently structural: the formula result and parity snapshot are evaluated with
the launch variables, while F10 changes the selected AST node. Per-node mutable runtime state and
reverse/time-travel debugging are not provided.

See `docs/TINYEXPRESSION-P4-PIPELINE-GUIDE.md` in the repository for a detailed
walkthrough of the UBNF → ParseTree → AST → Evaluator → LSP/DAP pipeline.
