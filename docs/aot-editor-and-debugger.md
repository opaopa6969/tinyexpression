# AOT の結果を LSP と DAP で見る（#265）

`tinyexpression-aot` は Rust 本文（` ```rust:Label``` ` の code block）のコンパイルエラーを元の位置へ戻せる。
#265 では、それを既存の Java の LSP・DAP（`tools/tinyexpression-p4-lsp-vscode`）につないだ。
新しい server は作っていない。

- LSP: 設定で明示に許可したときだけ、Rust 本文のコンパイルエラーを診断として元の位置に出す。
- DAP: `tinyexpression-aot` が作った実行ファイルを起動し、失敗した式の位置で止まる。

## LSP: Rust 本文のコンパイルエラー

### 許可

既定では無効。`initialize` の `initializationOptions` に次を渡したときだけ有効になる。

```json
{"aotCompilerDiagnostics": {"enabled": true, "command": "/path/to/tinyexpression-aot", "timeoutMillis": 180000}}
```

| 項目 | 意味 |
|---|---|
| `enabled` | `true` のときだけコンパイラを起動する。省略・`false`・項目そのものがない場合は無効 |
| `command` | `tinyexpression-aot` の実行ファイル。`enabled` が `true` なら必須（`PATH` から推測しない） |
| `timeoutMillis` | 1 回の build の上限。既定は 180000（3 分）。最初の build は runtime もコンパイルする |
| `rustc` | 省略可。`tinyexpression-aot --rustc` に渡す |

形の違う値（`enabled` が真偽値でない、`command` がない、未知の項目など）は、`initialize` を
`InvalidParams` で断る。黙って既定値にはしない。

無効のとき、server はコンパイラも `tinyexpression-aot` も起動しない。`initialize` の応答の
`capabilities.experimental.aotCompilerDiagnostics` に状態を返す。

```json
{"enabled": true, "startsCompiler": true, "triggers": ["didOpen", "didSave"], "cancelOnChange": true, "timeoutMillis": 180000}
```

VS Code 拡張では、`tinyExpressionP4Lsp.aotCompilerDiagnostics.enabled`・`.command`・`.timeoutMillis` の設定になる。
これらは `scope: machine` で、ユーザーの設定でしか変えられない。開いた workspace の
`.vscode/settings.json` から、コンパイラの起動を有効にしたり、起動する実行ファイルを変えたりはできない。
変えると server が起動し直す。

### いつ build するか

- `didOpen` と `didSave` のとき、文書に Rust の code block があれば build する。編集のたびには build しない。
  Rust の code block がない文書では、コンパイラを起動しない。
- 普通の式のファイルは全体を、FormulaInfo の文書は Rust の code block を持つ式ごとに build する。
- 1 回の build は `tinyexpression-aot build --allow-rust-code --runtime-cache DIR --out NEW_DIR FILE` を実行する。
  - 文書と出力先は、session ごとに作る一時ディレクトリに置き、build のあとに消す。
  - runtime の rlib は、session の中で `--runtime-cache` を使って再利用する。2 回目からは本文と main だけをコンパイルする。
  - session の一時ディレクトリは、`shutdown` のときに消す。`shutdown` なしに終了したとき（editor が落ちたときなど）も、
    JVM の終了の hook で消す。

### 古い結果を出さない

- `didChange` は、その文書の build を取り消す。`tinyexpression-aot` と、その子の `rustc` を kill する。
  前の結果も捨てる。そのあとに公開する診断には、コンパイラの診断を含めない。
- `didClose` と `shutdown` も、build を取り消す。
- 終わった build の結果は、build を始めてから同じ文書に何も起きていないときだけ採る。
  採った結果は、その版（`version`）の診断として公開する。
- 上限の時間を過ぎた build は kill し、`AOT_TIMEOUT` の警告を 1 つ出す。位置は最初の Rust の code block の開きの行。

### 診断

| `code` | 重さ | 意味 |
|---|---|---|
| `CB101` | Error | rustc のエラー。範囲は `tinyexpression-aot` が元の文書へ戻した位置。rustc の番号は `[E0308]` のように本文の末尾に付ける。主でない位置は `relatedInformation` に入れる |
| `CB001`〜 | Error | build の前の検査（`preflight`）の誤り。位置は `tinyexpression-aot` の `span` |
| `AOT_TIMEOUT` | Warning | 上限の時間を過ぎた |
| `AOT_UNAVAILABLE` | Warning | `tinyexpression-aot` や `rustc` を起動できない、または結果を読めない（`CB102`・`CB103`・`CB104` を含む） |

`source` は `tinyexpression-aot`。位置は Unicode の code point から UTF-16 に直す。
本文の前に、BMP の外の文字があっても位置はずれない。
`aborting due to 1 previous error` のように位置を持たない rustc のまとめの行は出さない。

## DAP: AOT の実行ファイルを起動する

`launch` に `aotProgram` を付けると、インタプリタでなく `tinyexpression-aot` が作った実行ファイルを起動する。

```json
{
  "type": "tinyexpression-p4", "request": "launch", "name": "AOT program",
  "program": "${workspaceFolder}/rules.fi",
  "aotProgram": "${workspaceFolder}/build/rules",
  "calculatorName": "fee",
  "variables": {"price": 100, "member": true},
  "aotRequest": {"externals": []},
  "timeoutMillis": 30000
}
```

- `aotProgram` は `build` か `build-document` の出力ディレクトリ（中の `program` でもよい）。
- `program` は、その実行ファイルを build したときの原文。`artifact.json` の `sourceSha256`・`documentSha256` と
  一致しなければ、launch を断る（位置が古くなるため）。build が終わっていない（`status` が `complete` でない）ものも断る。
- 要求は `aotRequest`（run-context の要求）に、`variables` と、文書なら `calculatorName`（`calculators`）を足したもの。
  `variables` の値は、真偽値を `boolean`、数を `float`、そのほかを `string` として渡す。細かい型は `aotRequest` で書く。
- 実行は `configurationDone` で 1 回だけ行う。`timeoutMillis`（既定 30 秒）を過ぎたら kill して終える。

### 失敗した式の位置

- 成功したときは、応答を出力し、`exited`（実行ファイルの終了コード）と `terminated` を送る。
- 文書の式が失敗したときは、`stopped`（`reason: "exception"`）を送る。`stackTrace` の 1 つの frame が、失敗した式の範囲を指す。
  - 範囲は `line`・`column`・`endLine`・`endColumn` で、式は `calculatorName` で探す。名前のない式は、文書の中の順番で探す。
  - `exceptionInfo` は Java の例外の種類と message を返す。`variables` は、種類・message・終了コード・応答を返す。
  - 位置を付けた `output` も送る。`continue` で `exited` と `terminated` を送る。
- `build` の実行ファイル（式 1 つ）が失敗したときは、応答の `diagnostic.span` の位置で止まる。
  `span` がなければ、code block のあとの式の位置で止まる。
- 応答を読めない・時間切れなど、位置が決まらない失敗は、`stderr` に出力して終える。

### 対応しない操作

launch で `aotProgram` を受けると、`initialized` の前に `capabilities` のイベントを送る。
このイベントで、対応しない操作を取り下げる。

- 取り下げるもの: `supportsSetVariable`、`supportsEvaluateForHovers`、`supportsStepBack`、
  `supportsConditionalBreakpoints` などの breakpoint の種類、`supportsStepInTargetsRequest`、
  `supportsGotoTargetsRequest`、`supportsRestartFrame`、`supportsCompletionsRequest`、
  `supportsReadMemoryRequest`、`supportsDisassembleRequest`、`supportsSteppingGranularity`。
  これらはすべて `false` になる。
- `true` にするもの: `supportsExceptionInfoRequest`、`supportsTerminateRequest`。

`next`・`evaluate`・`setVariable` は、誤りの応答で断る。黙って無視はしない。
`setBreakpoints` は、すべての breakpoint を `verified: false` と理由付きで返す。
実行ファイルは最後まで走り、止まるのは式が失敗したところだけになる。

## 試験

試験は、server を別の JVM で起動し、stdin/stdout の Content-Length の枠の JSON で話す。
editor と同じ通信で、同じプロセスの中の呼び出しはしない（`src/test/java/.../protocol/WireClient.java`）。

- `AotCompilerDiagnosticsProtocolTest`（LSP）
  - 起動を記録する偽の `tinyexpression-aot` を使って、次を確かめる。
    - 許可がなければ、開く・保存・編集のどれでも起動しない。
    - 形の違う設定は、`initialize` で断る。
    - 位置を UTF-16 で正しく出す。FormulaInfo の文書でも、元の行に出る。
    - 編集で build が kill され、その結果は公開されない。保存した版の結果を、その版として出す。
      次の編集で、その結果を捨てる。
    - 上限の時間で kill して警告を出す。
    - `shutdown` で build を止める。
    - `shutdown` なしの終了でも、session の一時ディレクトリが残らない（どの試験も、終わりに残っていないことを確かめる）。
  - `TINYEXPRESSION_AOT_COMMAND` に build した `tinyexpression-aot` を指定したときは、本物の `rustc` でも確かめる。
    rustc の `E0308` が元の位置に出ること、直した本文の結果に診断がないことを確かめる。
- `AotDebugProtocolTest`（DAP）
  - 本物の形の `artifact.json` と、応答を返す偽の実行ファイルを使って、次を確かめる。
    - `capabilities` のイベント、breakpoint の扱い、失敗した式の範囲。
    - `exceptionInfo`・`variables`、対応しない要求を断ること、終了コード。
    - launch の変数が要求に入ること。
    - 別の原文から build したものは断ること。
    - `build` の実行ファイルの位置、時間切れの kill。
  - `TINYEXPRESSION_AOT_COMMAND` があれば、本物の `build-document` の実行ファイルを起動し、失敗した式の行で止まることを確かめる。
- `rust/tinyexpression-aot/tests/build.rs` の `runtime_cache_is_shared_between_processes_and_verified`: `--runtime-cache` を確かめる。
  - 別のプロセスの CLI が runtime を再利用する。
  - 壊れた cache は使わずに作り直す。

CI の Full verify は、`tinyexpression-aot` を build して `TINYEXPRESSION_AOT_COMMAND` に入れる。
そのため、本物のコンパイラの試験も毎回流れる。
