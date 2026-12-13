# FormulaInfo 文書の AOT

tinyexpression [#263](https://github.com/opaopa6969/tinyexpression/issues/263)。
FormulaInfo の文書（複数の式と `dependsOn`）を、一つの実行ファイルにする。
**各式は Rust のコードへ変換してコンパイルする。実行ファイルは式を parse せず、AST も評価しない。**
土台は [Rust CodeBlock AOT](rust-codeblock-aot.md)（#229）の `tinyexpression-aot` で、
runtime の取り込み・`rustc` の起動・再現情報の書き方を共有する。

- 段 1（#266）: 文書を一つの実行ファイルにする。式は起動時に parse し、typed AST の評価器で評価していた。
- 段 2: 式を Rust のコードへ変換する。範囲の外の式は build で断り、実行時に評価器へ切り替える経路はない（実行ファイルに評価器への入口がない）。

## 使い方

```sh
cargo build --locked --release --manifest-path rust/Cargo.toml -p tinyexpression-aot
rust/target/release/tinyexpression-aot check-document formulaInfo.txt
rust/target/release/tinyexpression-aot build-document --allow-compiler --out /tmp/fi-program formulaInfo.txt
echo '{"variables":[{"name":"score","type":"float","value":"3"}]}' | /tmp/fi-program/program
```

| コマンド | 動作 |
|---|---|
| `check-document [--default-backend NAME] [FILE\|-]` | 文書の検査（読み込み・循環・変換）だけ。コンパイラを起動せず、何も書かない |
| `build-document --allow-compiler --out NEW_DIRECTORY [--default-backend NAME] [--rustc PATH] [--target TRIPLE] [FILE\|-]` | 検査のあと、許可があれば変換したコードを `rustc` で実行ファイルにする |

loader の設定は `tinyexpression run` と同じ（`siteId` を multi-tenancy、`checkKind` を名前、
既定の backend は `JAVA_CODE`、`--default-backend` で変えられる）。
library では `tinyexpression_aot::check_document(document, &LoaderOptions)` と
`Builder::build_document(document, &LoaderOptions, fresh_directory)`
（`BuildOptions { allow_compiler: true, .. }`）を使う。FormulaInfo の値に書けない式
（末尾の空白など）は、読み込み済みの式から `Builder::build_formulas(&[LoadedFormula], fresh_directory)`
で同じコードにできる。

## 変換の仕組み

`tinyexpression_rs::runtime::codegen::generate` が、式ごとに Rust のモジュールを書く。
これは closure 版のコンパイラ（`runtime/compile.rs`、Java の `P4TypedAstEvaluator` と
全 corpus で一致することを `tests/java_differential.rs` が確かめている）と節点ごとに 1 対 1 に対応する。
closure 1 つが生成した関数 1 つになり、同じ評価の部品（`runtime::aot` が再公開する `ops`）を同じ順に呼ぶ。

- build のときに決めるもの: 節点の種類、演算子、`numberType` での数値リテラル、slice の添字、import、宣言した型、method の位置、code block の class。これらは定数として書く。
- 実行時に残すもの: Java が評価のときに行うこと（変数の読み書き、型の変換、external の呼び出し、乱数、時計、評価時に起きる例外）。順番も Java と同じ。

生成したコードが runtime に触れるのは `runtime::aot`（評価の部品）と
`api::NativeFormula`・`api::run_native_document_program`（要求を読んで応答を書く処理）だけで、
parser・loader・`Program`・木の評価器・closure のコンパイラは呼ばない。試験は、生成した `main.rs`
の `tinyexpression_rs::` の参照がこの 3 つだけであることを確かめる。

## 変換できる式の範囲

**範囲は次の 2 つの条件を両方満たす式である。**

1. 式が組み立てられる。`Program::new` が通る式で、`tinyexpression eval-context` が `"stage":"create"` で断らない式にあたる。
2. 式の typed AST の節点が、すべて下の表の 86 種類に入る。

範囲の外の式は build で断る（下の「診断」）。
表は P4 文法の typed AST（`rust/tinyexpression-rs/src/generated/ast.rs` の `Ast`）の全種類と同じで、
`tests/codegen_range.rs` がこの表と `Ast` の定義が一致することを確かめる。
生成器は `Ast` を網羅的に `match` するので、文法に種類が増えると生成器のコンパイルが通らず、
この表と試験の更新が必要になる。

| 分類 | 節点 |
|---|---|
| 式全体・宣言 | `FormulaExpr` `ExpressionExpr` `CodeBlockExpr` `ImportDeclarationExpr` `QualifiedNameExpr` `NumberVariableDeclarationExpr` `StringVariableDeclarationExpr` `BooleanVariableDeclarationExpr` `ObjectVariableDeclarationExpr` `OnlyIfAbsentExpr` |
| method | `NumberMethodDeclarationExpr` `StringMethodDeclarationExpr` `BooleanMethodDeclarationExpr` `ObjectMethodDeclarationExpr` `MethodParametersExpr` `MethodParameterExpr` `MethodInvocationExpr` `ArgumentsExpr` `ArgumentExpressionExpr` |
| external | `ExternalBooleanInvocationExpr` `ExternalNumberInvocationExpr` `ExternalStringInvocationExpr` `ExternalObjectInvocationExpr` |
| 数値 | `BinaryExpr` `SinExpr` `CosExpr` `TanExpr` `SqrtExpr` `MinExpr` `MaxExpr` `RandomExpr` `AbsExpr` `RoundExpr` `CeilExpr` `FloorExpr` `PowExpr` `LogExpr` `ExpExpr` `ToNumExpr` |
| 文字列 | `ToUpperCaseExpr` `ToLowerCaseExpr` `TrimExpr` `LengthExpr` `ToUpperCaseDotExpr` `ToLowerCaseDotExpr` `TrimDotExpr` `LengthDotExpr` `SliceExpr` `StringConcatExpr` `StringCastVariableRefExpr` `StringTypedVariableRefExpr` `StringComparisonExpr` |
| 述語 | `StartsWithExpr` `EndsWithExpr` `ContainsExpr` `InExpr` `StartsWithDotExpr` `EndsWithDotExpr` `ContainsDotExpr` `IsPresentExpr` `InTimeRangeExpr` `InDayTimeRangeExpr` |
| 真偽 | `BooleanOrExpr` `BooleanAndExpr` `BooleanXorExpr` `NotExpr` `BooleanEqualityExpr` `BooleanFactorExpr` `ComparisonExpr` |
| 分岐 | `TernaryExpr` `IfExpr` `BranchExpressionExpr` `NumberMatchExpr` `NumberCaseExpr` `NumberDefaultCaseExpr` `NumberCaseValueExpr` `StringMatchExpr` `StringCaseExpr` `StringDefaultCaseExpr` `StringCaseValueExpr` `BooleanMatchExpr` `BooleanCaseExpr` `BooleanDefaultCaseExpr` `BooleanCaseValueExpr` |
| 値 | `VariableRefExpr` `ObjectExpr` |

範囲の外になる式の例を挙げる。

| 範囲の外 | 診断 |
|---|---|
| 組み立てで失敗する式（構文の誤り、`resultType` に合う解釈がない式など） | `FI001`（`kind` は `formula`、`javaException` は Java の組み立ての例外） |
| ` ```rust:Label``` ` の code block を持つ式（Rust の本文を文書の実行ファイルに組み込む仕組みはない） | `FI001`（`UnsupportedOperationException`、`CB005`） |
| 表の節点だが、build のときに決まる定数を Rust で書けない式（object の定数、parser の診断を持つ定数の誤り） | `FI004`。いまの文法と評価器ではこうした定数は作られない。生成器が黙って別の扱いをしないための守りとして置いている |

` ```java:Class``` ` の code block は範囲の中にある。Java のコードは実行せず、
呼び出しは要求の `externals` の stub が答える（#216 と同じ）。

## build の検査と診断

検査（`check_document`）は、コンパイラもファイルもプロセスも使わない。
`build-document` は検査を先に行い、通らない文書は **許可の有無にかかわらず**、
出力先を作る前に断る。診断の `span` は文書の Unicode code point の `[start,end)`。

| code | 意味 |
|---|---|
| `FI001` | 文書が読み込めない（`tinyexpression_rs::formula_info::load` の失敗）。構文の誤り、loader の誤り、**組み立てられない式**、**未知の `dependsOn`** を含む。`kind`・`javaException` は `load` の失敗と同じで、`span` は `load` 失敗の `span`（#212）と同じ |
| `FI002` | `dependsOn` が循環する（自分自身への依存を含む）。実行順が決まらない。`cycle` に名前の列、`span` に循環を閉じる参照の位置。Java の loader はこの文書を読み込むが、AOT は build で断る |
| `FI003` | `--allow-compiler`（`allow_compiler`）がない。コンパイラを起動せず、何も書かない |
| `FI004` | 式が変換の範囲の外（上の表）。`span` は式の中の位置を文書の位置に直したもの |

検査のあとは #229 と同じ `CB102`（toolchain）・`CB103`（filesystem）・`CB104`（option）・
`CB101`（compiler）を返す。生成するコードは生成器の雛形だけで、文書の文字列は Rust の文字列の定数
としてしか入らないので、`CB101` は生成器か runtime の不具合を示す。

## 生成物

出力先（まだ存在しないディレクトリ）に、次のものを置く。
- #229 と同じもの: `runtime/`、`libtinyexpression_rs.rlib`、`builder.lock`、`program`（Windows は `program.exe`）。
- 文書そのもの: `document.fi`。
- 生成したコード: `main.rs`（式ごとの `mod fN`、FormulaInfo の項目の表、`main`）。

`artifact.json` の主な項目:

| 項目 | 内容 |
|---|---|
| `format` | `tinyexpression-formula-info-aot-v1` |
| `documentSha256` | 文書の SHA-256 |
| `loaderOptions` | build に使った loader の設定（`build_formulas` では `null`） |
| `formulas` | 各式の `calculatorName`・`name`・`dependsOn`・`resultType`・`numberType`・`executionBackend`・`hash`・`formulaSpan` |
| `executionOrder` | 依存する式が先に来る順（文書順の深さ優先）。式の添字の列 |
| `evaluation` | `generated-rust`（段 2。段 1 は `typed-ast-evaluator` だった） |
| ほか | `runtimeSha256`・`rustc`・`target`・`optLevel`・`buildId` など、#229 と同じ再現情報 |

## 実行

実行ファイルは、標準入力から `run-context` の要求（`document` を除く）を読み、
`run-context` と同じ形の応答を 1 行で返す。FormulaInfo の項目（`info`）は build のときに作った文字列である。

- 文書のすべての式を、それぞれ要求の context の写しで、文書の順に評価する（`run-context` と同じ）。
- `"calculators":["名前", ...]` を渡すと、その `calculatorName` の式だけを評価する。文書にない名前は要求の誤り（終了コード 2）。
- `document` を渡すなら、build した文書と完全に一致しなければならない（違えば `"stage":"link"`、終了コード 4）。比べるだけで、parse はしない。
- 空の入力は `{}` として扱う。
- `--jsonl` は 1 行に 1 要求を読み、1 行ずつ返す。終了コードは、すべて成功なら 0、そうでなければ最初に失敗した応答のもの。
- `--describe` は各式の項目だけを返す。
- 終了コードは `tinyexpression` の CLI と同じ（0 成功、2 要求・引数、5 評価の失敗、6 入出力）。

式の意味は `tinyexpression run-context` と同じで、Rust の評価器の意味（P4 の意味論）で評価する。
`executionBackend` は項目として返すが、評価の仕方は変えない（`run` と同じ。
[rust/tinyexpression-rs の README](../rust/tinyexpression-rs/README.md) の FormulaInfo loader の表）。

## コンパイラを起動するとき

コンパイラ（`rustc`）を起動するのは、`--allow-compiler` を付けた `build-document`
（library では `allow_compiler` を付けた `build_document`・`build_formulas`）と、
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
cargo test --locked --manifest-path rust/Cargo.toml -p tinyexpression-rs --test no_compiler --test codegen_range
```

- `tests/document_formula_info.rs`（FormulaInfo の golden、`rust/tinyexpression-rs/tests/formula-info/golden/java.jsonl` の全 fixture）
  - Java が断る文書は、build の検査で同じ Java 例外として断り、位置を付ける。
  - Java が読み込む文書は、実際に変換して build し、コンパイラのない `PATH` で実行する。各式の項目と評価（値・型・例外）が Java と一致する。
  - 生成した `main.rs` が評価の部品と要求の処理だけを使うことも確かめる。
- `tests/document_java_differential.rs`（Java の評価の corpus、`java-diff/golden`）
  - (式, resultType, numberType) の組を文書の 1 つの block にし、1 つの実行ファイルにして、全行を `--jsonl` で評価する。
  - Java が組み立てで失敗する組（`error@create`）は、build の検査で同じ例外として断る。
  - FormulaInfo の値に書けない式（前後の空白など）は、`build_formulas` で同じ生成コードの実行ファイルにして、同じ比べ方をする。
  - 要求の写し方は playground の parity smoke と同じ。登録された test class を呼ぶ行は除き、`random()` は種類だけを比べる。
- `tests/compiler_permission.rs`、`tinyexpression-rs/tests/no_compiler.rs`: 上の「コンパイラを起動するとき」。
- `tinyexpression-rs/tests/codegen_range.rs`: 範囲の表と `Ast` の一致、範囲の外の定数を生成器が断ること。

## 含まないもの

- Rust の code block を文書の実行ファイルに組み込むこと（` ```rust: ``` ` を持つ式は `FI001` で断る。単一の式なら #229 の `build`）。
- AOT の結果を LSP・DAP で見ること（#265）。`docs/aot-editor-and-debugger.md` にある。
- Java の本文から Rust への翻訳（#264）。
