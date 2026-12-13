# tinyexpression-aot — 明示許可付き Rust 本文のネイティブビルド

信頼された作者の `rustcodeblock` をコンパイルし、TinyExpression の `external` から呼ぶ
実行ファイルを作る。通常の parser / evaluator からは呼ばれない。IDE（Java の LSP）は、
ユーザーが `aotCompilerDiagnostics` を明示に有効にしたときだけ `build` を起動する（#265、
[`docs/aot-editor-and-debugger.md`](../../docs/aot-editor-and-debugger.md)）。

**Rust 本文は任意コードであり sandbox ではない。作者をアプリケーション開発者と同等に
信頼できる場合だけ `--allow-rust-code` を指定すること。** ビルド時のファイル読み取りや
実行時の I/O・プロセス終了などを防がない。生成先は信頼された親ディレクトリ内に置く。

## 実行例

リポジトリからビルドする場合（Rust 1.85 以上、対象の標準ライブラリと linker が必要）:

```sh
cargo build --locked --release --manifest-path rust/Cargo.toml -p tinyexpression-aot
rust/target/release/tinyexpression-aot build --allow-rust-code --out /tmp/tinyexpression-example-build rust/tinyexpression-aot/examples/greeting.tiny
printf '%s' '{"resultType":"string","variables":[{"name":"prefix","type":"string","value":"Hello, "},{"name":"name","type":"string","value":"Rust"}]}' | /tmp/tinyexpression-example-build/program
```

出力先はまだ存在しないディレクトリを指定する。生成済みなら別の名前を使う。
結果は `Hello, Rust`。同じ context JSON を読み、`formula` は省略可能（指定するなら
ビルド時の全文と完全一致が必要）。空 stdin は `{}`。生成物は Java / Cargo / rustc の
ない PATH でも動くが、対象 OS の通常の動的ライブラリまで不要になるわけではない。
Linux GNU 配布物は Ubuntu 22.04（glibc 2.35）の環境でビルドする。
生成した式バイナリには、その build に使った target / linker / libc の要件が適用される。

配布された `tinyexpression-aot` 自体は runtime のソースを内蔵しているため、式の build に
Cargo や Java、リポジトリ checkout は不要。`rustc` と linker は build 時だけ使う。
ソースから指定された Cargo 依存の取得や build script の実行は行わない。
CI / release の CLI archive には `greeting.tiny` も同梱する。
展開先では `./tinyexpression-aot build --allow-rust-code --out NEW_DIRECTORY greeting.tiny` で使える。

| 配布物 | 動作 |
|---|---|
| `tinyexpression parse` | 構文解析・AST 出力。本文を実行しない |
| `tinyexpression eval-context` | 汎用の typed-AST runtime。未リンクの Rust 本文は `CB005` で拒否 |
| `tinyexpression-aot build` | 明示許可を検査してから Rust 本文と runtime を compile/link |
| 生成された `program` | 固定ソースとネイティブ本文を持つ実行物。DSL は既存 typed-AST 評価器で実行 |

## runtime の再利用（`--runtime-cache`、#265）

`build`・`build-document` は毎回 runtime（`tinyexpression_rs` の rlib）をコンパイルする。`--runtime-cache DIR`
を付けると、コンパイルした runtime を DIR に置き、次の build で再利用する。別のプロセスの build でも再利用できる。

- 鍵は runtime のソース・`rustc` の版・target・最適化の設定から作る。どれかが違えば別の項目になる。
- 使うのは、記録した SHA-256 と中身が一致するときだけ。壊れた項目や書きかけの項目は使わず、コンパイルし直して置き換える。
- 式の実行ファイルは cache しない。

editor の診断（#265）は、session ごとの一時ディレクトリをこの cache にしている。

## Java の本文の翻訳（`--translate-java`、#264）

`build --allow-rust-code --translate-java` は、` ```java:Class``` ` の本文を Rust へ翻訳し、Rust の本文と同じように
compile して link する。翻訳するのは [決めた範囲](../../docs/java-to-rust-translation.md)（式・代入・`if`・
`? :`・`return`・`throw`、基本型・`String`・`Object`・`CalculationContext`・`Optional` と、一覧に載せた呼び出し）
だけで、その外は Java 本文の位置付きの `TJ001`〜`TJ003` で断る。翻訳した Rust の compile エラーは、元の Java の
位置へ戻す（`translatedFrom: "java"`）。Java の本文の parse には、Unlaxer の Java の言語 profile から派生させた
`grammar/java-body.ubnf` を ubnfc で生成した parser（`src/generated/java_body/`、vendor）を使う。

```sh
rust/target/release/tinyexpression-aot build --allow-rust-code --translate-java --out /tmp/java-build formula.tiny
```

## FormulaInfo 文書（#263）

FormulaInfo の文書（複数の式と `dependsOn`）を一つの実行ファイルにする。各式は Rust のコードへ
変換してコンパイルし、実行ファイルは式を parse せず AST も評価しない。Rust 本文を含まないので
許可は `--allow-compiler`（コンパイラの起動の許可）で、`--allow-rust-code` とは別。

```sh
rust/target/release/tinyexpression-aot check-document formulaInfo.txt
rust/target/release/tinyexpression-aot build-document --allow-compiler --out /tmp/fi-program formulaInfo.txt
printf '%s' '{"calculators":["base"]}' | /tmp/fi-program/program
```

`check-document` はコンパイラを起動しない。読み込めない文書（未知の `dependsOn` や組み立てられない式を
含む、`FI001`）、`dependsOn` の循環（`FI002`）、変換の範囲の外の式（`FI004`）は、build のときに
位置付きの診断で断る。変換できる範囲は文書に一覧で固定している。
実行ファイルは `run-context` の要求（`document` を除く）を読み、`--jsonl` で 1 行ずつ処理できる。
詳細は [FormulaInfo 文書の AOT](https://github.com/opaopa6969/tinyexpression/blob/master/docs/formula-info-aot.md)。

上の `build`（Rust 本文の組み込み）で作る実行ファイルは、DSL の式を変換しない。
式は実行時に parse し、typed AST の評価器で評価する。
詳細・Java 対応表・診断・再現情報・未対応事項は
[AOT 契約](https://github.com/opaopa6969/tinyexpression/blob/master/docs/rust-codeblock-aot.md) を参照。
