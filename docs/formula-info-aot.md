# FormulaInfo 文書の AOT（段 1）

tinyexpression [#263](https://github.com/opaopa6969/tinyexpression/issues/263) の段 1。
FormulaInfo の文書（複数の式と `dependsOn`）を、一つの実行ファイルにする。
土台は [Rust CodeBlock AOT](rust-codeblock-aot.md)（#229）の `tinyexpression-aot` で、
runtime の取り込み・`rustc` の起動・再現情報の書き方を共有する。

段 1 の実行ファイルは、**起動時に文書の式を parse し、typed AST の評価器で評価する**。
式を Rust のコードへ変換して実行時の parse をなくすのは段 2（#263 に残す）。
実行ファイルの中に評価の仕組みはこの評価器ひとつだけで、別の評価器へ切り替える経路はない。

## 使い方

```sh
cargo build --locked --release --manifest-path rust/Cargo.toml -p tinyexpression-aot
rust/target/release/tinyexpression-aot check-document formulaInfo.txt
rust/target/release/tinyexpression-aot build-document --allow-compiler --out /tmp/fi-program formulaInfo.txt
echo '{"variables":[{"name":"score","type":"float","value":"3"}]}' | /tmp/fi-program/program
```

| コマンド | 動作 |
|---|---|
| `check-document [--default-backend NAME] [FILE\|-]` | 文書の検査だけ。コンパイラを起動せず、何も書かない |
| `build-document --allow-compiler --out NEW_DIRECTORY [--default-backend NAME] [--rustc PATH] [--target TRIPLE] [FILE\|-]` | 検査のあと、許可があれば `rustc` で実行ファイルを作る |

loader の設定は `tinyexpression run` と同じ（`siteId` を multi-tenancy、`checkKind` を名前、
既定の backend は `JAVA_CODE`、`--default-backend` で変えられる）。
library では `tinyexpression_aot::check_document(document, &LoaderOptions)` と
`Builder::build_document(document, &LoaderOptions, fresh_directory)`
（`BuildOptions { allow_compiler: true, .. }`）を使う。

## build の検査と診断

検査（`check_document`）はコンパイラもファイルもプロセスも使わない。
`build-document` は検査を先に行い、通らない文書は **許可の有無にかかわらず**、
出力先を作る前に断る。診断の `span` は文書の Unicode code point の `[start,end)`。

| code | 意味 |
|---|---|
| `FI001` | 文書が読み込めない（`tinyexpression_rs::formula_info::load` の失敗）。構文の誤り、loader の誤り、**組み立てられない式**（parse の失敗、未リンクの Rust code block など）、**未知の `dependsOn`** を含む。`kind`・`javaException` は `load` の失敗と同じで、`span` は `load` 失敗の `span`（#212）と同じ |
| `FI002` | `dependsOn` が循環する（自分自身への依存を含む）。実行順が決まらない。`cycle` に名前の列、`span` に循環を閉じる参照の位置。Java の loader はこの文書を読み込む（実行順を決める段で止まらない）が、AOT は build で断る |
| `FI003` | `--allow-compiler`（`allow_compiler`）がない。コンパイラを起動せず、何も書かない |

検査のあとは #229 と同じ `CB102`（toolchain）・`CB103`（filesystem）・`CB104`（option）・
`CB101`（compiler）を返す。生成するコードは固定の雛形だけで、文書の中身は文字列の定数としてしか
入らないので、`CB101` は runtime か雛形の不具合を示す。

## 生成物

出力先（まだ存在しないディレクトリ）に、#229 と同じ `runtime/`・`libtinyexpression_rs.rlib`・
`builder.lock`・`main.rs`・`program`（Windows は `program.exe`）と、文書そのもの `document.fi` を置く。
`artifact.json` の主な項目:

| 項目 | 内容 |
|---|---|
| `format` | `tinyexpression-formula-info-aot-v1` |
| `documentSha256` | 文書の SHA-256 |
| `loaderOptions` | build に使った loader の設定 |
| `formulas` | 各式の `calculatorName`・`name`・`dependsOn`・`resultType`・`numberType`・`executionBackend`・`hash`・`formulaSpan` |
| `executionOrder` | 依存する式が先に来る順（文書順の深さ優先）。式の添字の列 |
| `evaluation` | `typed-ast-evaluator`（段 1） |
| ほか | `runtimeSha256`・`rustc`・`target`・`optLevel`・`buildId` など、#229 と同じ再現情報 |

## 実行

実行ファイルは標準入力から `run-context` の要求（`document` を除く）を読み、
`run-context` と同じ形の応答を 1 行で返す。

- 文書のすべての式を、それぞれ要求の context の写しで、文書の順に評価する（`run-context` と同じ）。
- `"calculators":["名前", ...]` を渡すと、その `calculatorName` の式だけを評価する。文書にない名前は要求の誤り（終了コード 2）。
- `document` を渡すなら、build した文書と完全に一致しなければならない（違えば `"stage":"link"`、終了コード 4）。
- 空の入力は `{}`。`--jsonl` は 1 行に 1 要求を読み、1 行ずつ返す（終了コードは、すべて成功なら 0、そうでなければ最初に失敗した応答のもの）。`--describe` は読み込んだ各式の項目だけを返す。
- 終了コードは `tinyexpression` の CLI と同じ（0 成功、2 要求・引数、5 評価の失敗、6 入出力）。

式の意味は `tinyexpression run-context` と同じで、Rust の評価器の意味（P4 の意味論）で評価する。
`executionBackend` は項目として返すが、評価の仕方は変えない（`run` と同じ。
[rust/tinyexpression-rs の README](../rust/tinyexpression-rs/README.md) の FormulaInfo loader の表）。
` ```java:Class``` ` の code block は Java のコードを実行せず、要求の `externals` の stub が答える
（#216 と同じ）。` ```rust:Label``` ` の code block を持つ式は、段 1 では文書に入れられない（`FI001`）。

## コンパイラを起動するとき

コンパイラ（`rustc`）を起動するのは、`--allow-compiler` を付けた `build-document` と、
`--allow-rust-code` を付けた `build`（#229）だけ。

- `check-document`、許可のない build、検査で断った文書の build は、コンパイラを起動しない。
- `tinyexpression` の `parse`・`check`・`eval`・`load`・`run`・`eval-context`・`run-context` は、コンパイラを起動しない。
- 生成した実行ファイルも、実行中にコンパイラやほかの道具を起動しない。

これを、`PATH` に「呼ばれたら記録する偽の `rustc`・`cargo`・`cc`・`javac` など」だけを置いて確かめている
（`rust/tinyexpression-aot/tests/compiler_permission.rs`、`rust/tinyexpression-rs/tests/no_compiler.rs`）。
許可を付けた build が偽の `rustc` に届くことも、同じ試験で確かめる。

## 検証

```sh
cargo test --locked --manifest-path rust/Cargo.toml -p tinyexpression-aot
cargo test --locked --manifest-path rust/Cargo.toml -p tinyexpression-rs --test no_compiler
```

- `tests/document_formula_info.rs`: FormulaInfo の golden（`rust/tinyexpression-rs/tests/formula-info/golden/java.jsonl`）の全 fixture。Java が断る文書は build の検査で同じ Java 例外として断り、位置を付ける。Java が読み込む文書は実際に build し、コンパイラのない `PATH` で実行して、各式の項目と評価（値・型・例外）が Java と一致する。
- `tests/document_java_differential.rs`: Java の評価の corpus（`java-diff/golden`）の (式, resultType, numberType) を 1 つの文書の block にし、1 つの実行ファイルにして全行を `--jsonl` で評価する。Java が組み立てで失敗する組（`error@create`）は build の検査で同じ例外として断る。要求の写し方は playground の parity smoke と同じ（登録された test class を呼ぶ行は除く、`random()` は種類だけ比べる）。FormulaInfo の値の形式で書けない式（前後の空白など。値の形式は末尾の空白と空行を落とす）は、#229 の単一式の実行ファイルで同じ行を確かめる。` ```java: ``` ` の block を持ち、そのどちらでも組めない 3 式は数を出す。

## 段 2 に残すもの

- 式を Rust のコードへ変換してコンパイルし、実行時の parse と AST の評価をなくす。変換できない式は build のときに位置付きの診断で断り、実行時に評価器へ切り替えない。
- 段 2 の受け入れ条件（corpus と golden の一致、コンパイラの起動条件）は、段 1 の試験をそのまま使う。
- 文書への Rust code block の組み込み、AOT の結果の LSP・DAP での表示（#265）は含まない。
