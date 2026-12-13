# Java の本文を Rust へ翻訳する範囲（#264）

`tinyexpression-aot build --allow-rust-code --translate-java` は、` ```java:Class``` ` の code block の
本文を Rust の登録コード（` ```rust:Class``` ` の本文と同じ `pub fn register`）へ翻訳し、Rust の本文と
同じように compile して link する。JVM は要らない。

**任意の Java の翻訳は目標にしない。** 翻訳するのは、この文書の一覧に載せた部分だけに固定する。
一覧の外は近い形に置き換えず、Java 本文の位置（code point）が付いた診断で断る。

- 実装: `rust/tinyexpression-aot/src/translate.rs`（翻訳器）、
  `rust/tinyexpression-rs/src/runtime/java_body.rs`（翻訳したコードが呼ぶ Java の規則の関数）
- 文法: `grammar/java-body.ubnf`。Unlaxer の Java の言語 profile（`language-profiles/java/Java21.ubnf`）
  から派生させ、ubnfc（pin は `rust/ubnfc-pin.txt`）で生成した parser を
  `rust/tinyexpression-aot/src/generated/java_body/` に vendor している（`rust/scripts/regenerate-ubnfc.sh`、
  検査は `rust/check-generated.sh`）。第三者の依存は増やしていない。
- 試験: `rust/tinyexpression-aot/tests/java_translation.rs` と Java の `NativeBindingConformanceTest`

## 使い方と許可

```sh
tinyexpression-aot build --allow-rust-code --translate-java --out NEW_DIRECTORY formula.tiny
```

- `--translate-java` がなければ、Java の block は今までどおり `CB003`（build の target と合わない）で断る。
- 翻訳した Java も Rust の本文と同じく、ビルドする人の権限で動くコードになる。そのため
  `--allow-rust-code` も要る（ないと `CB004`）。sandbox ではない。
- 翻訳は compiler を起動する前に済ませる。断るときは何も書かない。
- 翻訳した Rust は、成果物の `blocks/block_N.rs` に残る。`artifact.json` の `translatedJava` は翻訳した
  block の識別子の一覧、`translatorSourceSha256` は翻訳器の版を表す。
- 実行時の link（`LinkedCode::new`）は、Java の block を Rust の block と同じく扱う。原文の Java の本文が
  build のときの本文と完全に一致することを確かめ、登録には翻訳した `register` を使う。

## 診断

| code | 意味 | 位置 |
|---|---|---|
| `TJ001` | 本文が、翻訳器の文法（Java の一部）として parse できない。loop・switch・try・配列・generics など、文法にない構文もここに入る | parse が止まった位置 |
| `TJ002` | Java としては正しいかもしれないが、翻訳の範囲の外 | その構文・呼び出し・型の位置 |
| `TJ003` | 翻訳器が確かめる範囲で Java として正しくない（名前が見つからない、型が合わない、literal が範囲を超えるなど） | その式・文の位置 |
| `CB101` | 翻訳した Rust の compile エラー（未初期化の変数、return の欠けなど） | `locations[].span` が元の Java の節点の位置。`translatedFrom: "java"` が付く |

診断の `span` は、式の原文全体での code point の位置（` ```rust``` ` の本文の診断と同じ）。
compile エラーは、翻訳したコードのどの byte がどの Java の節点から来たかの対応表で戻す。
rustc が括弧付きの式を指すときは、括弧を除いてから引く。メッセージは rustc のままなので、Rust 側の名前
（局所変数は `l_名前`、field は `this.f_名前`、method は `m番号_名前`）が出ることがある。

Java の javac が行う検査を全部はくり返さない。到達できない文や、lambda の中の局所変数の実質的 final の検査など
は行わない。そうした Java は javac が断るので、Java で実行する経路と食い違う結果にはならない。
definite assignment と return の欠けは、rustc が同じ形で断る（`CB101`）。

## 翻訳する範囲（一覧）

### 本文の構造

| Java | 翻訳 | 範囲の外（TJ002） |
|---|---|---|
| `import org.unlaxer.tinyexpression.CalculationContext;`、`import org.unlaxer.tinyexpression.*;`、`import java.util.Optional;`、`import java.util.*;` | 読むだけ | それ以外の import |
| block の識別子と同じ名前の class（主の class） | 1 つの登録関数 `register` | 主の class がない（TJ003） |
| 主の class の `public` な method（static を含む） | 名前と、`CalculationContext` を除いた引数の数で登録する | `public` でない method（式からは呼べず、method どうしの呼び出しが範囲の外のため）、同じ名前・同じ引数の数の `public` な method が 2 つ（Java はどちらを選ぶか決めない）、`CalculationContext` を除く引数が 7 個以上 |
| instance の field（初期値なし、または literal の初期値） | 登録した method が共有する 1 つの instance の状態（`Rc<RefCell<State>>`） | literal でない初期値、final で初期値なし |
| `static final` の field（literal の初期値。text block を含む） | 定数 | final でない static の field |
| 補助の class（`public String toString() { return "文字列"; }` だけを持つ） | `new C()` は `HostObject::new("C", "文字列")` | それ以外の member を持つ補助の class |
| — | — | constructor、継承、interface、enum、内部 class、annotation の意味（annotation は読み飛ばす） |

修飾子は `public`・`private`・`protected`・`static`・`final` と annotation だけを受け付ける。

### 型

| Java の型 | Rust の型 | 使える場所 |
|---|---|---|
| `boolean` `byte` `short` `int` `long` `float` `double` | `bool` `i8` `i16` `i32` `i64` `f32` `f64` | 引数・戻り値・局所変数・field |
| `char` | `u16`（UTF-16 の単位） | 局所変数・field・式（引数と戻り値は範囲の外。外部呼び出しの境界に char がないため） |
| `String` | `Option<String>`（`None` が `null`） | 引数・戻り値・局所変数・field |
| `Object` と補助の class | `Value`（`Value::Null` が `null`） | 引数・戻り値・局所変数・field |
| `Number` | `Value` | 局所変数（`getNumber(..).get()` の結果） |
| `CalculationContext` | `&dyn Variables` | 引数（どの位置でもよい）と局所変数 |
| `Optional<String>` `Optional<Number>` `Optional<Boolean>` | `Option<..>` | `var` の局所変数と呼び出しの途中だけ（generics の型は書けない） |
| `void` | `()` | 戻り値 |

配列・generics・boxing された型（`Integer` など）の名前は範囲の外。

### 文

| Java | 備考 |
|---|---|
| `{ ... }` | 局所変数の scope も Java と同じ |
| 局所変数の宣言（型または `var`、`final`、初期値は任意） | 同じ名前の再宣言は TJ003 |
| 式の文（代入・複合代入・`++`・`--`・method の呼び出し・`new`） | Java が文として認めない式は TJ003 |
| `if` / `else` | 本体に宣言だけを書くのは TJ003 |
| `return` | 戻り値は代入の変換（下）で戻り値の型にする |
| `throw new E()` / `throw new E(message)` | E は `RuntimeException`・`IllegalStateException`・`IllegalArgumentException`・`UnsupportedOperationException`・`ArithmeticException`・`NullPointerException`・`IndexOutOfBoundsException`（`java.lang.` を付けてもよい） |
| `;` | |

loop（`for`・`while`・`do`）、`switch`、`try`、`break`、`continue`、label、`synchronized`、`assert` は
文法になく、TJ001 で断る。

### 式と Java の規則

| Java | 翻訳の規則 |
|---|---|
| literal | 10 進の整数（`int`、`L` で `long`）、浮動小数（`f`・`d` の接尾辞、`.`・指数）、`char`、文字列、text block（行末の正規化・付随する字下げと行末の空白の除去・escape、`\<改行>` と `\s` を含む）、`true`・`false`・`null`。範囲を超える literal と 0 に丸まる 0 でない浮動小数は TJ003。8 進は TJ002。16 進・2 進・`_` は文法になく TJ001 |
| 名前 | 局所変数、引数、field（`this.x` と、static の field は `Class.X` も） |
| `+ - * / %` | 2 項の数値の昇格（JLS 5.6）。`int`・`long` は wrap する。整数の `/`・`%` は 0 で `ArithmeticException`、`MIN / -1` は wrap。浮動小数は IEEE（Java の `%` と Rust の `%` は同じ） |
| 文字列の `+` | どちらかが `String` なら文字列変換（JLS 5.1.11）。`float`・`double` は Java の `Float.toString`・`Double.toString` の書式、`null` は `"null"` |
| `< <= > >=`、`== !=` | 数値は昇格して比べる。`boolean` どうし。参照と `null` の比較 |
| `&& \|\| !`、`? :` | 短絡は Java と同じ。`? :` の型は数値なら昇格（`byte`・`short`・`char` と、それに収まる `int` の定数はその型）、`String` と `null` は `String`、どちらかが `Object` なら `Object` |
| `-x`、`+x`、`++`・`--`（前置・後置） | 単項の昇格。`byte` などの `++` は Java と同じく元の型へ縮める |
| `=`、`+= -= *= /= %=` | 代入の変換（JLS 5.2: 拡大、`int` の定数の `byte`・`short`・`char` への縮小、`Object` への boxing）。複合代入は元の型への暗黙の cast を含む。`String +=` は連結 |
| `(byte)` などの基本型への cast | 浮動小数から `byte`・`short`・`char` へは `int` を経る。浮動小数から整数は飽和し、NaN は 0（Java と同じ） |
| `new C()` | 補助の class だけ |

範囲の外（TJ002）: 参照どうしの `==`（`equals` を使う）、
lambda（下の `chars()` の引数を除く）、lambda の中の代入、method どうしの呼び出し、`this` を値として使うこと、
`char` の boxing。`instanceof`、ビット演算、シフト、`new` の配列は文法になく TJ001。

### 呼び出し

| 受け手 | method | 結果 |
|---|---|---|
| `String` | `isEmpty()`、`length()`（UTF-16 の単位の数）、`charAt(int)`（範囲の外は `StringIndexOutOfBoundsException`）、`equals(String)`、`toString()`、`chars()` | Java と同じ。受け手が `null` なら `NullPointerException` |
| `chars()` の結果 | `allMatch(c -> ...)`、`anyMatch(c -> ...)`、`noneMatch(c -> ...)` | lambda の引数は `int`（UTF-16 の単位）、本体は `boolean` の式 |
| `CalculationContext` | `getString(String)`、`getNumber(String)`、`getBoolean(String)` | `Optional` |
| `Optional<..>` | `isPresent()`、`isEmpty()`、`get()`（空なら `NoSuchElementException`）、`orElse(..)`（`String` は `String` か `null`、`Boolean` は `boolean`、`Number` は `null` だけ） | |
| `Number` | `floatValue()`、`doubleValue()`、`intValue()`、`longValue()`、`shortValue()`、`byteValue()`、`toString()` | 中身の型（`Float`・`Double`・`Integer`・`Long` など）から Java と同じ変換 |
| `Object` | `toString()`（`null` なら `NullPointerException`） | `String.valueOf` と同じ文字列 |
| `String` の static | `String.valueOf(x)` | 文字列変換（`null` の literal は範囲の外） |

これ以外の呼び出しは TJ002。

### 例外と失敗の種類

本文が投げた例外と、上の呼び出しが Java で投げる例外（`NullPointerException`・`ArithmeticException`・
`NoSuchElementException` など）は、どれも `ExternalError::Failed` になる。式の評価の結果は、Java が
reflection で呼んだ method が例外を投げたときと同じ `UnsupportedOperationException`（stage は `apply`）。

## Java の実行と一致することの確かめ方

`src/test/resources/native-bindings/` の 2 つの oracle を、Java（`NativeBindingConformanceTest`、JVM で
本文を compile して実行）と、翻訳した Rust（`tests/java_translation.rs`、`--translate-java` で build した
program を実行）の両方で流し、値と失敗の種類が一致することを確かめる。

- `cases.json` と `NativeDemo.java`・`NativeSecond.java`: 人が書いた Rust の本文（`NativeDemo.rs`）と共有する
  29 件。Java の本文はすべて翻訳できる。
- `translation/cases.json` と `translation/TranslatedSemantics.java`: 翻訳の範囲の規則（整数の wrap と 0 での
  除算、昇格、縮小の cast、`char` の計算、文字列変換、text block、`if`・`? :`、field の状態、`null` の
  field、UTF-16 の長さ、lambda、context、`Optional`、boxing、throw）を 1 件ずつ確かめる 35 件。期待値は
  Java の実行結果。

範囲の外の拒否と compile エラーの位置は `tests/java_translation.rs` が確かめる。

## 既知の違い

- 文字列の中の対にならない surrogate は Rust の `String` で表せない。literal にあれば TJ002 で断る。
  `char` を文字列へ変換するとき対にならない surrogate は U+FFFD になる（Java はそのまま残す）。
- 状態は build した program の中で、`register` ごとに 1 つの instance として持つ。Java の評価が instance を
  作る単位（評価ごと）と同じく、1 回の評価の中で共有される。
- Java の `Object` から継承した `public` な method（`toString`・`hashCode` など）は登録しない。式から
  それらを呼ぶと、Java では呼べるが翻訳した Rust では `UnsupportedOperationException` になる。
