# Changelog

All notable changes to TinyExpression are documented here.
Format follows [Keep a Changelog](https://keepachangelog.com/en/1.0.0/).

## [Unreleased]

### Added
- **型の表に「どれか 1 つ」と「並び」（#293、#284 の段 5）**: `{"oneOf": ["Card", "Cash"]}` と `{"list": "Item"}` が書ける。
  `match{$pay == Card -> $pay.limit, $pay == Cash -> $pay.drawer}` のように、型の名前と比べた枝の中では、その型の項目が読める。並びは
  `$order.items.at(0).price` と `$order.items.size()` で読む。`match` の書き漏れと、要素の型の誤りは、計算の前に場所つきで知らせる。
  - 値は、Java は `List<?>` と、`$type` に型の名前を入れた `Map`、Rust は `type_table::list` と `type_table::KIND`、要求 JSON は `"type":"list"`。
    要求 JSON の項目の組は、項目に配列も書ける（これまでは断った）。項目のない項目の組も書ける。
  - 文法の `@mapping` から型の表を作る道具 `GrammarTypeTable` を足した。tinyexpression の文法の木（86 種類）を、式から読める。
  - 文法は変えていない。`oneOf` と `list` を使わない表と式は、これまでと同じ。詳しくは [docs/type-tables.md](docs/type-tables.md)。
- **型の表（#292、#284 の段 4）**: 利用者が、文法と言語の実装を直さずに、型（候補・範囲つきの数・項目の組）・変数・関数を JSON の表で
  渡せる。`$order.total`（項目）・`$order.rank == gold`（候補の名前）・`default` のない `match` が書ける。表にない型・候補・項目の名前と
  `match` の書き漏れは、計算の前に場所つきで知らせる。範囲の外の値は、式に書いた数なら計算の前、渡した値なら計算を始めるときに断り、
  計算した値は調べない。
  - 渡し方: FormulaInfo の `typeTable:`、Java の `TypeTable`、Rust の `TypeTable`・`Program::with_types`・`parse_with_types`、
    CLI の `--types TABLE`、要求 JSON の `"typeTable"`（項目の組の値は `"type":"record"`）。
  - 使えるのは、`AST_EVALUATOR`・`P4_AST_EVALUATOR`・`DSL_JAVA_CODE`・`P4_DSL_JAVA_CODE` と Rust。`JAVA_CODE` 系・前の入口（`ubnfc`）・
    AOT に渡すと断る。
  - 表を渡さなければ何も変わらない。詳しくは [docs/type-tables.md](docs/type-tables.md)。

### Changed
- **計算の答えが変わる変更（#305）**: コードを作る方式（`JAVA_CODE`・`JAVA_CODE_LEGACY_ASTCREATOR`・`DSL_JAVA_CODE`・
  `P4_DSL_JAVA_CODE`）が、使う場所や宣言と違う種類で渡された変数の値を、黙って 0・空文字・偽・既定の値とみなすのをやめた。
  `AST_EVALUATOR` 系と Rust の答えに合わせた（AST 系と Rust は変わらない）。

  | 式 | 渡した値 | 前 | いま |
  |---|---|---|---|
  | `$a + $b` | 文字列の `'1'` と `'2'` | 0 | 3 |
  | `$a + $b` | 文字列の `'x'` と `'y'` | 0 | 例外（`CalculationException`） |
  | `if($a > 1){1}else{0}` | 文字列の `'18'` | 0 | 1 |
  | `'x' + $a` | 数の 18 | `x` | `x18.0` |
  | `if($a){1}else{0}` | 文字列の `'true'` | 0 | 1 |
  | `sqrt($a)` | 文字列の `'9'` | 0 | 例外 |
  | `$a`（結果の型は数） | 文字列の `'x'` | 0 | 例外 |
  | `var $a as string set if not exists 'p'; $a` | 数の 18 | `p` | `18.0` |
  | `$a + $b`（結果の型は文字列、`DSL_JAVA_CODE` 系） | 数の 1 と 2 | 空文字 | `3.0` |

  - **例外になって困るとき**: 文字列で渡していた数は、数として読める形にするか、`set(name, 数)` で渡す。計算の中で
    `$a as number` と書けば、数で渡した値だけを使い、文字列や真偽は（読めるものも）0 とみなす。渡し忘れは、これまでどおり
    0・空文字・偽。
  - 正しい種類の値だけを渡していれば、答えは変わらない。例外は、上の表の最後の行（結果の型が文字列の `+`）だけ。
  - `JAVA_CODE` 系は、宣言の種類と結果の型が違うときに、宣言の値を無視して 0 と答えるのもやめた
    （結果の型が数の `var $a as string set 'p'; $a` は例外）。
  - `DSL_JAVA_CODE` 系は、結果の型を文字列にした数や真偽の式（`if($a > 1){1}else{0}` など）と、結果の型を object にした
    `$a + $b`・`sqrt($a)` も計算できる（これまでは作れないか例外）。
  - 決まりと残る違いは [docs/type-neutral-reading.md](docs/type-neutral-reading.md) の「違う種類の値を渡したとき」、953 式の変化の
    一覧は [experiments/variable-values](experiments/variable-values/README.md)。
- **計算の答えが変わる変更（#291、#284 の段 3）**: 型を書いていないところの型の決め方を直した。`AST_EVALUATOR` 系・
  `DSL_JAVA_CODE` 系と Rust に効く。読めなくなる式はない。
  - **枝と引数の中の `$a == $b` / `$a != $b` を、`if($a == $b){…}` と同じく値の種類で比べる**（#282 の決まり）。
    これまでは数の比較だった。`if($c){$a == $b}else{false}` は次のように変わる。

    | 渡した値 | 前 | いま |
    |---|---|---|
    | 文字列の `x` と `y` | 例外（`DSL_JAVA_CODE` 系は true） | false |
    | 数の 1 と 2 | false（`DSL_JAVA_CODE` 系は true） | false |
    | 数の 0 と、渡し忘れ | true | false |
    | 数の 1 と文字列の `'1'` | true | false |
    | 文字列の `'1'` と `'1.0'` | true | false |

    数として比べたいときは、`$a as number == $b as number` と書いて数を渡す。`$a + 0 == $b + 0` なら、数の文字列も数に直して比べる。
  - **書いてある型を、数より先に見る。** 変数の宣言・メソッドの引数と戻り値・`as` に文字列と書いてあれば、`+` は文字列をつなぐ。
    `var $x as string set 'p'; $x + $x` は `pp`、`call s() + call s() string s(){'v'}` は `vv`。これまでは数の足し算とみなして
    例外になっていた。何も書いていない `$a + $b` は、これまでどおり数の足し算。
    **数として読める文字列は、答えの値が変わる**: 文字列の `'1'` と `'2'` を渡した `$a as string + $b` は、3 から `12` になる
    （`JAVA_CODE` 系は前から `12`）。数として足したいときは、型を書かないか、`as number` と書いて数を渡す。`$a * 2` や `$a + 1`
    のように相手が数の計算は変わらない。
  - **`if` と三項は、枝の型の式になる。** `if($c){'x'}else{'y'} + $a` は文字列をつなぐ（これまでは例外。枝も
    `$a` も数として読める文字列なら、足した数だった）。三項の結果が文字列なら、`==` も文字列として比べる。
    `($c ? 'a' : 'b') + 'c'`・`toUpperCase(($c ? 'a' : 'b'))`・`if(($c ? true : false)){1}else{0}` は、新しく読める。
  - **型を仮定した場所がわかる。** `tinyexpression check`（と C ABI・wasm の check）は、手掛かりがなく数とみなした場所を
    `"notes"` で返す（`$a + $b` → `+ of unknown types adds numbers`）。なければ、これまでどおり `{"ok":true}`。Java は
    `TypeNeutralReader.read(…)` の `notes()`、Rust は `type_neutral::type_notes`。
  - テストで使っている 953 式では、木が変わるのは 15 式、答えが変わるのは 3 式で、どれも例外だったものが値になる。
    でたらめな式を含めた一覧は `rust/tinyexpression-rs/tests/type-neutral/changed-291.jsonl`、決まりごとの理由は
    [docs/type-neutral-reading.md](docs/type-neutral-reading.md)。
  - **前の答えに戻す方法**: 前の入口を選ぶ（`p4Engine:ubnfc`、`-Dtinyexpression.p4.engine=ubnfc`、`--p4-engine ubnfc`）。
  - Rust の `type_neutral::parse_without` は `parse_with_old_rules` に変わった（比べるための関数）。
- **既定の入口を `type-neutral` にした（#290、#284 の段 2）**: P4 の文法を使う 4 方式（`AST_EVALUATOR`・`DSL_JAVA_CODE`・
  `P4_AST_EVALUATOR`・`P4_DSL_JAVA_CODE`）と Rust（ライブラリ・CLI・要求 JSON・FormulaInfo・C ABI・wasm）は、何も選ばなければ
  型を後から決める読み方で読む。
  - これまで読めた式は、同じ木と同じ答えになる（Java の差分 golden の 953 式と、でたらめな式など 7,102 式で確かめた）。
  - 変数で始まる式を、枝・引数・条件の中に書ける（`if($vip){$name + '様'}else{$name}`、`if($a == $b.trim()){1}else{0}`、
    `external greet($first + ' ' + $last)` など）。`AST_EVALUATOR`・`P4_AST_EVALUATOR` と Rust は #284 の表のすべてを
    正しく答える。`DSL_JAVA_CODE` 系も同じ（#300、下の Fixed）。
    `JAVA_CODE` 系は自分の文法で読むので変わらない（docs/type-neutral-reading.md の「6 つの実行方式」）。
  - **前の既定に戻す方法**: `p4Engine:ubnfc`（FormulaInfo のブロック）、`-Dtinyexpression.p4.engine=ubnfc`（JVM 全体）、
    `P4ParserEngine.UBNFC`（Java）、`P4Engine::Ubnfc`・`--p4-engine ubnfc`・`"p4Engine": "ubnfc"`（Rust）。
    `ubnfc` は 3.x の間は残し、外すのは早くても 4.0（外す版は前もって知らせる）。
  - Rust の FormulaInfo は、`p4Engine:classic`（別名 `legacy`）を、これまでどおり型つきの文法（`ubnfc`）で読む。
  - 構文エラーの「期待される入力」は、型つきの文法と同じように語で並べる（`BARE_NAME` などの内部名を、関数名・`true`・
    `.trim`・曜日などに直す）。playground の補完は、この並びで候補を絞るので、これまで出た候補は消えない。
    型の誤りは、場所と理由を言う（`1 + true` → `expected a number expression, found boolean`）。関数名や `var`・`import`
    だけを書きかけたときは、続きの書き方も言う（`unknown name sqrt (a function call is written sqrt(...))`）。
  - LSP（`tools/tinyexpression-p4-lsp-vscode`）は、型つきの文法で断っても既定の入口で読める式を、構文エラーにしない。
    それ以外の診断の文は変わらない。
  - 比べた結果は [docs/type-neutral-reading.md](docs/type-neutral-reading.md) の「エラー」。
  - Rust の `P4Engine::default()` は `TypeNeutral` になった。`parse_formula_root` は、これまでどおり型つきの文法の根を返す。
- **`JAVA_CODE`・`JAVA_CODE_LEGACY_ASTCREATOR` は、#284 の表の 7 個をこれからも断る（#317）**: 自分の文法は直さず、P4 の木から
  作る形にも寄せないと決めた。答えは変わらない（どれも `ParseException`）。断る理由（数を先に読む選択・`if` の枝の型の決まり・
  `.trim()` の形がない）と、この 2 方式でも読める書き換え（`$name as string + '様'`・`trim($b)` など）を
  `src/test/resources/newly-readable/java-code-rejected.tsv` と [docs/type-neutral-reading.md](docs/type-neutral-reading.md) の
  「`JAVA_CODE` 系が断る式（#317）」に書き、`NewlyReadableAllBackendsTest` で固定した。P4 で読んで Java を作るなら `DSL_JAVA_CODE` 系を選ぶ。

### Fixed
- **`DSL_JAVA_CODE`・`P4_DSL_JAVA_CODE` が、既定の入口で読める式を断らない（#300）**: P4 の木を 1 回だけ読み、コードブロックも
  Java のクラスもその木から作る。前は、コードブロックを取り出すために `JAVA_CODE` の文法でも読み、そこで断っていた。
  - `if($vip){$name + '様'}else{$name}`、`if($a == $b.trim()){1}else{0}`、`$x as string == $y.toLowerCase()`、
    `if($vip){$price > 0 & $price < 10}else{false}` などを計算できる。#284 の表の 14 個は、すべて AST 系と同じ答えになる。
  - 数の比較の両辺では、型の書いていない変数を、式の結果の型に関係なく数として読む。文字列の比較・連結の中の `if`・`match`・
    メソッドの呼び出しは、値の文字になる（`'2.0' == if(true){2}else{3}`）。`$x as object` は、渡した値の種類のまま読む。
  - これまで計算できた式の答えは変わらない（差分 golden の 953 式・12,609 行で、変わったのは `random()` だけ）。
  - 断り方の変化: P4 が読めない式は `ParseException`（前は、`JAVA_CODE` だけが読める式で `CompileError`）。宣言のないメソッドの
    呼び出しは `CompileError`（前は `ParseException`）。同じ名前を 2 回宣言した式は `CompileError`
    （前は、変数だけ `ParseException`）。
  - この 2 方式の計算機では、公開フィールド `rootToken`（`JAVA_CODE` の文法の木）が null になる。呼び出し側の `ParseDeadline` も
    効かない（AST 系と同じ。P4 の期限は `-Dtinyexpression.p4.parse.timeout.millis`）。
- **計算の答えが変わる修正（#282）**: 型が書いていないものどうしの `==` / `!=` が、中身が違っても「同じ」と答えることが
  あった。変数どうし（`if($a == $b){…}`、`match` の条件、`not($a == $b)`）、括弧で囲んだ変数（`($a) == ($b)`）、
  `if`・メソッドの呼び出しとの比較（`$a == if(…){10}else{20}`、`$a == call f($b)`）で起きる。6 つの実行方式と
  Rust 版（`eval-context` と、AOT の生成コード）のすべてで、次の決まりで比べる。
  - 値の種類で比べる。種類が違えば（数の `1` と文字列の `'1'` など）「違う」、片方だけ渡されていなければ「違う」、
    両方とも渡されていなければ「同じ」。
  - 変数に型が書いてあれば（その場の `as`・変数宣言・メソッドの引数）その型の値として読む。何も渡されていなければ
    その型の空の値、別の種類の値が渡されていれば「違う」。宣言や引数に `as number` と書いた変数どうしも、数として比べる。
  - 計算した値（`if`・メソッドの呼び出し）が真偽のときは、渡されていない変数を false とみなす。
  - 片方が数や文字の直書き（`$a == 2`、`$a == 'x'`）や、真偽とわかる式（`$flag == true`）の比較は変わらない。

  答えが変わる例: 数の 1 と 2 を渡した `$a == $b` は true から false に、`$a != $b` は false から true になる。
  文字列の `x` と `y`（P4 系・AST 系）、true と false（`JAVA_CODE` 系）、片方の渡し忘れも同じく「違う」になる。
  `JAVA_CODE` 系では、数を返すメソッドとの比較（`$a == call f($b)`）が、値が同じでも「違う」と答えていたのも直した。
  `DSL_JAVA_CODE` 系では、`$a == if(…){10}else{20}` などが作れずにエラーになっていたのが、計算できるようになった。
  コードを作る 4 方式（`JAVA_CODE` 系・`DSL_JAVA_CODE` 系）は、型のない変数をメソッドの引数に渡すと、いつも数として
  読んでいた。引数は受け取る側の型で読み、`object` の引数には渡された値のまま渡すようにした（`object` の引数に渡した
  文字列が 0 になり、違う文字列どうしが「同じ」になっていた）。
  これまでの避け方（`$a + 0 == $b + 0`、`$a as string == $b as string`、`$a as boolean == $b as boolean`）は、
  書いた型の値を渡していれば、そのまま同じ答えを返す。Java の差分 golden（953 式・12,609 行）では、この不具合に当たる
  7 式・32 行だけ答えが変わった。
  決まりの詳細は `docs/language-guide-ja.md` の「型が書いていないものどうしの `==` / `!=`」。

- **計算の答えが変わる修正（#294）**: `JAVA_CODE`・`JAVA_CODE_LEGACY_ASTCREATOR` で、真偽を返す `match` が、場合の値でなく
  条件（いつも true）を返していた。`match{$n > 0 -> false, default -> true}` は、`n` が 5 のとき false になる。
  数・文字列を返す `match` と、ほかの 4 方式は、前から正しく答えていて変わらない。

- **計算の答えが変わる修正（#306）**: 数を返す式の条件の中で、`if` の枝に書いた `if` の値を、数に直さずそのまま使う。
  `AST_EVALUATOR`・`P4_AST_EVALUATOR` と Rust（`eval-context`・trace・AOT）に効く。
  - 例外だった式が答えを返す。既定の入口では、内側の枝が型を書いていない変数の式
    （`if('x' == if($c){if(true){$s}else{'d'}}else{''}){1}else{0}`）。前の入口 `ubnfc` では、
    `if(if($c){if(false){true}else{false}}else{true}){1}else{0}` なども（既定の入口では #291 で直っていた）。
  - 内側の枝の変数が渡されていないか、数として読める文字列のとき、`==`・`!=` の答えが変わることがある。これまでは 0 や数に
    直してから比べていた。いまは入れ子でない `if` と同じ答えになる
    （`$m` を渡さない `if('' == if($c){if(true){$m}else{'d'}}else{''}){1}else{0}` は 0 から 1）。
  - 計算・大小の比較・関数の引数は、これまでどおり数に直す。Java の差分 golden の 953 式の答えは変わらない。
- **計算の答えが変わる修正（#303）**: `JAVA_CODE`・`JAVA_CODE_LEGACY_ASTCREATOR` で、文字列の `if` の枝（then・else の
  どちらでも）にもう 1 つ `if` を書くと、内側の条件に関係なく、その中の最初の文字列を返していた。内側の条件に従う。
  - 答えが変わる例: `if($c){if(false){'s'}else{'d'}}else{''}` は、`c` が true のとき `s` から `d` になる。
    文字列の `if` を比較に使う式（`'a' == if(…){if(…){'a'}else{'b'}}else{'c'}`）の答えも変わる。
  - 真偽の `if` も同じ。枝に `if` を書いた形（`if($c){if($n > 1){false}else{true}}else{false}` は、`c` が true、`n` が 0 の
    とき false から true になる）と、条件に書いた形（`if(if($n > 1){true}else{false}){false}else{true}`）で違う答えを返していた。
    結果が数の式（`if(if($n > 1){true}else{false}){1}else{0}`）は作れずにエラーになっていたのが、計算できるようになった。
    数の `if` の入れ子は前から正しく、変わらない。
  - 文字列の `if`・`match` の条件に `external` を書いた式と、`import` した名前で文字列を返す `external` を呼ぶ式は、
    作れずにエラーになっていた。計算できるようにした。
  - 前は、捨てていた内側の `if` の中に、見つからないクラスの `external` があっても答えが返った。これからは、数の `if` と
    同じくコンパイルエラーになる。
  - Java の差分 golden の 953 式を `JAVA_CODE` 系で計算すると、成否か答えが変わるのは 2 式（上の 2 項目に当たる）だけ。
    ほかの 4 方式と Rust の答えは変わらない。

### Added
- **型を後から決める読み方 `type-neutral`（#289、#284 の段 1）**: P4 の式を読む、もう 1 つの入口。式の形だけを 1 回で読み、
  型は木ができた後に決めて、いまと同じ木に組み立て直す。評価器（6 方式と Rust）はそのまま使う。既定の入口は、この段では
  変えなかった（#290 で既定にした。上の Changed）。
  - 選び方は Java が `P4ParserEngine.TYPE_NEUTRAL`・`p4Engine:type-neutral`・`-Dtinyexpression.p4.engine=type-neutral`、
    Rust が `parse_with_engine`・`Options::with_engine`・`p4Engine:type-neutral`・CLI の `--p4-engine type-neutral`・
    要求 JSON の `"p4Engine"`。
  - いま読める式は、同じ木（節・項目・値・位置）になる。変数で始まる普通の式（`if($vip){$name + '様'}else{$name}`、
    `if($a == $b.trim()){1}else{0}` など）は、枝・引数・条件の中でも読めるようになる。
  - 型の合わない所は、その場所と理由を言う（`1 + true` → 「expected a number expression, found boolean」）。
  - Rust の `runtime::Options` に項目 `engine` が増えた。構造体リテラルで全項目を書いている場合は足すか、`Options::new` を使う。
  - くわしくは [docs/type-neutral-reading.md](docs/type-neutral-reading.md)。
- VSIX playground: evaluation with the real Java evaluator, Java code blocks included (#217). Off by default; the
  user setting `tinyExpressionP4Lsp.playground.allowJavaCodeBlocks` (application scope, trusted workspaces only)
  adds the evaluation target "Java（本物・この PC）". `PlaygroundEvalMain` runs `EvalContextService` in a process of
  its own with a 10 s limit; a formula with code blocks runs only on the "Java で実行" button. Without code blocks
  and stubs the result is compared with wasm (Rust). No new third-party dependency. See ADR-003.

### Fixed
- A return-type word (`number` / `float` / `string` / `boolean` / `object`) is a type only when no letter, digit or
  `_` follows it (#283). `external numberOf(1)`, `external floatRate(1)` and `external numbers.Fee#calculate(1)` now
  call `numberOf` / `floatRate` / `numbers.Fee#calculate` instead of a number external named `Of` / `Rate` /
  `s.Fee#calculate`, in Java (both engines) and Rust. An untyped external stays a number call, so
  `if(external booleanFlag(1)){1}else{0}` and `toUpperCase(external stringOf(1))` are now syntax errors like
  `if(external flag(1)){1}else{0}` instead of calling `Flag` / `Of`; write the type (`external boolean booleanFlag(1)`).
  The grammar keeps `@literalBoundary: none`; only these words became boundary-checked tokens. The 953 formulas of
  the Java differential corpus parse to the same trees in Java and Rust as before.
- Rust: a comment after a method parameter type is no longer part of `MethodParameterExpr.type`
  (`$a as string /*name*/` gives `string`). Java already dropped it.

### Tests
- One public parse call recognizes its source once (unlaxer-parser #1147): every entry of both Java engines and of the
  Rust crate is counted over the root-family and fraud fixtures. A source that Classic rejects is read at most twice
  (the second pass, with the same root, collects the deferred diagnostics).

## [3.0.0] - 2026-12-16

Major version because of the breaking package move and removals in #227 (see Changed / Removed for the
migration). Java and Rust share the version: `org.unlaxer:tinyExpression:3.0.0` and `tinyexpression-rs 3.0.0`.

### Dependencies
- Built and tested against the Maven Central release `org.unlaxer:unlaxer-common` / `unlaxer-dsl` **3.3.0**
  (master had pointed at `3.3.0-SNAPSHOT` since the declarative P4 lexical modules; the CI source pin is an
  ancestor of `v3.3.0`). No new third-party dependency.

### Security
- MCP server (#95): listens on `127.0.0.1` by default; `TINYEXPR_BIND` (e.g. `0.0.0.0`) opts in to other
  interfaces. With `TINYEXPR_AUTH_TOKEN` set, `/mcp` requires `Authorization: Bearer <token>` (401
  otherwise; `/healthz` stays open). The server refuses to start (exit code 2, nothing bound) when it would
  listen on a non-loopback address with `TINYEXPR_ALLOW_JAVA_CODE=true` and no token. `run.sh` and
  `deploy/tinyexpression-mcp.service` set `TINYEXPR_BIND=0.0.0.0`, so the deployment the volta gateway
  reaches over the LAN keeps its address.

### Added
- `tinyexpression-aot build --allow-rust-code --translate-java`: the body of a ```` ```java:Class ```` code block
  translated to Rust and compiled like a Rust block (#264). Only a fixed range is translated
  (`docs/java-to-rust-translation.md`: public methods of the class named by the block, literal-initialised
  fields, locals, assignment and compound assignment, `++`/`--`, `if`/`else`, `?:`, `return`,
  `throw new <listed exception>`, Java's numeric promotion, wrapping, division and cast rules, string
  conversion, text blocks, and the listed `String`, `chars()`, `CalculationContext`, `Optional`, `Number`
  and `Object` calls); everything else is refused before any compiler runs with a `TJ001`–`TJ003`
  diagnostic at its position in the Java body. Compiler errors of the translation are mapped back to the
  Java node (`translatedFrom: "java"`). The Java body is parsed with a parser ubnfc generates from
  `grammar/java-body.ubnf` (derived from Unlaxer's Java language profile), vendored in
  `rust/tinyexpression-aot/src/generated/java_body/` and checked by `rust/check-generated.sh`; no new
  third-party dependency. `LinkedCode::new` links a Java block to the registration code compiled from
  exactly its body. Java (`NativeBindingConformanceTest`) and the translated Rust
  (`tests/java_translation.rs`) agree on `native-bindings/cases.json` and on the new
  `native-bindings/translation/cases.json`.
- `tinyexpression-aot build-document --allow-compiler` / `check-document`: a FormulaInfo document (every
  formula and its `dependsOn`) built into one native program (#263). Every formula is translated to Rust
  (`tinyexpression-rs` `runtime::codegen`, one generated function per closure of the closure compiler,
  calling the same evaluation primitives re-exported as `runtime::aot`) and compiled; the program does
  not parse formulas or walk an AST, and has no evaluator to fall back to. The translatable range (every
  node kind of the typed AST, for formulas that build) is listed in `docs/formula-info-aot.md` and kept
  in step with the AST by a test. The document is checked before any compiler runs; a document that
  does not load (including unknown `dependsOn`, formulas that cannot be built and Rust code blocks,
  `FI001`), has a `dependsOn` cycle (`FI002`) or a formula outside the range (`FI004`) is rejected at
  build with a located diagnostic. The program answers `run-context` requests (`"calculators"` selects
  formulas, `--jsonl` for many requests). `Builder::build_formulas` builds loaded formulas the same way.
  Tested against the FormulaInfo golden and the whole Java differential corpus, and that only a
  permitted build starts a compiler. `api::DocumentProgram` / `api::run_document_program` keep the
  stage-1 typed-AST document program as a library API. See `docs/formula-info-aot.md`.

- AOT results in the existing Java LSP and DAP (#265, `docs/aot-editor-and-debugger.md`). The LSP compiles
  the Rust code blocks of a document with `tinyexpression-aot build --allow-rust-code` on open and save, and
  publishes the compiler errors at their place in the source (code points mapped to UTF-16, each FormulaInfo
  formula at its own offset), only when the `aotCompilerDiagnostics` initialization option enables it
  (VS Code: machine-scoped `tinyExpressionP4Lsp.aotCompilerDiagnostics.*`); otherwise no compiler is started.
  An edit, close or shutdown kills the running build and drops its result, a result is published only for
  the version it was built from, and a build over `timeoutMillis` is killed (`AOT_TIMEOUT`). The DAP
  `launch` takes `aotProgram` (a `tinyexpression-aot` output directory built from exactly the launched
  source), runs it once and stops with reason `exception` at the formula that failed; a `capabilities`
  event withdraws stepping, evaluate, setVariable and breakpoints, which are refused. Both are tested over
  the real protocol with the server in its own JVM, and with the real `tinyexpression-aot` and `rustc` in CI.
- `tinyexpression-aot --runtime-cache DIR`: reuses the compiled runtime library across builds and processes;
  an entry is used only when its recorded SHA-256 matches (#265).

### Changed
- **Breaking: `org.unlaxer.compiler` is now `org.unlaxer.tinyexpression.compiler`** (#227). The 14 classes
  (`ByteArrayJavaFileObject`, `ClassAndByteCode`, `ClassName`, `CompileContext`, `CompileError`,
  `CustomClassloaderJavaFileManager`, `CustomJavaFileObject`, `InstanceAndByteCode`,
  `JavaFileManagerContext`, `MemoryClassLoader`, `MemoryJavaFileManager`, `MemoryJavaFileObjectForClass`,
  `MemoryJavaFileObjectForJava`, `PackageInternalsFinder`) had the same FQCN as the classes of the separate
  artifact `org.unlaxer:unlaxer-runtime-compiler` but different content, so a consumer of both got whichever
  came first on its classpath. Names, members and behaviour are unchanged; only the package moved.
  - **Migration:** replace `import org.unlaxer.compiler.X;` with
    `import org.unlaxer.tinyexpression.compiler.X;` (also in fully qualified names, e.g.
    `catch (org.unlaxer.compiler.CompileError e)`) and recompile. No dependency has to be added.
    `Calculator.instanceAndByteCodeList()`, `CalculationResult`, `TinyExpressionsExecutor` and
    `FormulaInfoParser` return or throw the moved types, so code that names those types needs the new import too.
  - If you use `unlaxer-runtime-compiler` itself, keep `org.unlaxer.compiler` and declare that artifact; both
    can now be on one classpath. Its 1.1.0 is not a drop-in replacement for the moved classes:
    `CompileContext.compile` returns `org.unlaxer.compiler.internal.Try` instead of `org.unlaxer.util.Try`,
    and classes in a jar without directory entries are not found when compiling.
- The production ubnfc parsers (Java `p4/ubnfc/generated`, Rust `tinyexpression-rs/src/generated/ubnfc`,
  and the FormulaInfo and Java body parsers generated with them) are generated from the P4 source grammar
  as written (#249): ubnfc `4a77ba86` reads `pkg:std/layout` from the grammar's lock and cache and lowers
  `layout.SPACES_AND_COMMENTS` itself, so the #248 compatibility adapter `scripts/prepare-ubnfc-layout.py`
  (and `scripts/test_ubnfc_layout.py`) is removed. Both pins (`UBNFC_PIN`, `rust/ubnfc-pin.txt`) move from
  `eb219625` to `4a77ba86`, and the vendored files are regenerated. The Rust frontend now calls the
  generated `parse_entry_with_options`, which parses again on a larger thread stack when the native stack
  budget (not `max_depth`) stopped it (ubnfc D-070); a program built with `opt_level: 0` needs this for
  some formulas with the new runtime.
- **ubnfc is now public** at https://github.com/opaopa6969/ubnfc (history rewritten on 2026-10-23; the
  old private repository is kept as `ubnfc-archive`). The ubnfc pin moves from `f54d6b9` to its
  rewritten counterpart `eb219625a3034c50dd4c98bc986ff42c13170737` in `UBNFC_PIN`,
  `rust/ubnfc-pin.txt` and `api::UBNFC_COMMIT`. The tree is identical, so every grammar, IR and vendored
  file hash is unchanged. Because ubnfc is public, the full grammar → IR → Java / Rust regeneration
  check can now run anywhere with `UBNFC_DIR` pointing at a checkout.

### Removed
- **Breaking:** classes outside `org.unlaxer.tinyexpression` that nothing in this repository used (#227):
  `org.unlaxer.ast.{ASTCombinator,ASTNodeMapping,ASTNodeMappings,NodeOccurs,OperatorOperandGrop}`,
  `org.unlaxer.parser.combinator.BasicCombinator` and
  `org.unlaxer.util.{TypeNode,TypeCapturePlus,CloseableClassLoader}`.
  - **Migration:** there is no replacement; copy the source from the 2.1.0 sources jar (MIT) into your own
    package if you used one. The other `org.unlaxer.ast` / `org.unlaxer.parser.combinator` classes come from
    `unlaxer-common` and are unaffected.
- **`tinyExpression-jdk17` is discontinued** (owner decision); 2.0.1 is its last release. The
  `tinyexpression-jdk17/` module, its CI job (JDK 17 full tests, class major 61, no release-21 unlaxer)
  and its deploy in `scripts/release-central.sh` / the Release Central workflow are removed.
  `install-unlaxer-if-unpublished.sh` no longer checks the `-jdk17` unlaxer artifacts. Sources keep
  their release-17-compatible forms (e.g. the reflective virtual-thread lookup in `McpServer`).

## [2.1.0] - 2026-09-30

Java 21 artifact (`tinyExpression`) only. `tinyExpression-jdk17` is not published for 2.1.0; its latest
version stays 2.0.1.

### Added
- `tinyexpression-aot`: explicit trusted Rust code-block compilation/linking into a native executable, typed `runtime::bindings`, source-verified linkage, compiler diagnostics mapped back to code-point spans, content-identified build manifests, and Java/Rust real-body conformance tests (#229). Requires rustc at build time only; the embedded DSL still uses the typed-AST runtime. Not a sandbox. See `docs/rust-codeblock-aot.md`.
- Java `CodeBlockSource` and Rust `code_blocks`: source-preserving code-block projection from committed P4 occurrences (raw body and code-point block/body/name spans), plus pure AOT preflight with shared `CB001`–`CB004` diagnostics (#228). The projection/preflight APIs never compile or execute code. See `docs/code-block-source-contract.md`.

### Fixed
- **Security: string literals could escape into the generated Java source** in the `JAVA_CODE` and
  `JAVA_CODE_LEGACY_ASTCREATOR` backends. The contents of a literal were pasted between double quotes
  unescaped, so a `"` inside `'...'` closed the Java literal and the rest of the formula was compiled and
  run as Java code, even with `JavaCodeBlockPolicy` disabled. Literal values now reach generated source
  only through `JavaStringLiterals.quote` (full escaping, printable ASCII only). Backslash sequences keep
  the meaning javac gave them (`\n`, `\'`, `\\`, `A`, octal), so every formula that compiled before
  evaluates to the same string; a literal with an escape javac rejects (`'\q'`) is still rejected.
  Literals that used to fail to compile now evaluate as data (`'q"q'` → `q"q`, a raw line break, `'"'`).
  The P4 backends already escaped their literals and are unchanged.
- Rust-block rejection in JavaCode backends happens before Java compiler initialization, including when `jdk.compiler` is unavailable (#228 follow-up). The existing `CompileError` wrapper is unchanged.
- Source-aware Java calculators and Rust evaluators now reject uncompiled Rust code blocks with `CB005` instead of silently ignoring them (#228). Java code-generation backends retain their existing `CompileError` wrapper. Java code-block permissions and Rust's Java stub behaviour are unchanged; AST-only evaluation cannot inspect blocks already discarded by the existing AST shape.
- **The jars no longer ship copies of unlaxer-common classes (#224).** `tinyExpression` and
  `tinyExpression-jdk17` (2.0.0 / 2.0.1) contained `org.unlaxer.parser.Parser`,
  `org.unlaxer.parser.AbstractParser`, `org.unlaxer.ParserFinderToChild` and `org.unlaxer.ParserTaggable`
  with the same FQCN as unlaxer-common(-jdk17) but different content (restored WIP from v1.5.0), so a
  consumer got whichever copy came first on its classpath. The copies are removed and the unlaxer-common
  classes are used. What the copies added was only reachable from dead code, also removed:
  `Parser` extended `ASTNodeContainer` (`setOperator` / `setOperand` / `opecode()` / `targetOpecodes()`
  with `Opecode`) and had a per-parser object map (`objectByName` / `getObject` / `putObject` /
  `removeObject`), `ParserFinderToChild` had an accumulator `flatten(RecursiveMode, Parsers)`, and
  `ParserTaggable` defaulted `setASTNodeKind` / `astNodeKind`; their only user was the unused
  `org.unlaxer.parser.ParentHolderParser` (removed together with `org.unlaxer.ASTNodeContainer`).
  Behaviour when tinyExpression's copy used to win: `AbstractParser` now takes part in the opt-in packrat
  memoization of unlaxer-common (off by default) and `setASTNodeKind(kind)` records the kind and its tag
  as in unlaxer-common instead of being a no-op. No unlaxer-common change is needed.
- CI: the main jar and the `-jdk17` jar must not contain a class whose FQCN is also in the unlaxer
  (`-jdk17`) jars they depend on (`scripts/ci/check_no_duplicate_classes.py`).

## [2.0.1] - 2026-09-26

### Java 17
- **New artifact `org.unlaxer:tinyExpression-jdk17`** (#220): the same sources, packages and classes as
  `tinyExpression`, compiled with `--release 17` (class file major 61) — **Java 17 users (e.g. Corretto 17)
  depend on `tinyExpression-jdk17`** instead of `tinyExpression`. It depends on `unlaxer-common-jdk17` /
  `unlaxer-dsl-jdk17` only (never on the release-21 unlaxer artifacts), generates its P4 runtime sources
  with `CodegenMain --java-release 17`, and ships sources/javadoc jars. Built from
  `tinyexpression-jdk17/pom.xml` (a standalone POM over `../src`, because the root POM has jar packaging);
  `scripts/release-central.sh` / `release-central.yml` deploy it right after `tinyExpression`.
  `tinyExpression` itself is unchanged: still Java 21 (major 65).
- The shared sources compile with `--release 17`: pattern-matching `switch` → ordered `instanceof`
  (`P4StrictMatchTypingValidator`, keeping the pattern switch's NPE on `null`; the generated
  `UbnfcAstConverter`, with `scripts/generate-ubnfc-converter.py` emitting the new form), and
  `McpServer` uses one virtual thread per request on Java 21+ as before but a cached thread pool on
  Java 17 (virtual threads do not exist there). Test-only: `List#getFirst` / `ExecutorService#close`.
- The vendored ubnfc parser is regenerated at ubnfc `15c4cbb` (ubnfc D-081: generated Java compiles with
  `--release 17`; only the Java 18–21 constructs changed, IR and observations unchanged).
- Runtime `javac` (JavaCode evaluation / Java code blocks) passes no `--release` / `-source` / `-target`,
  so it compiles for the running JVM (17 on Java 17); the emitted Java is Java 17 compatible and the
  whole suite, including the Java code block tests, passes on JDK 17 against `tinyExpression-jdk17`.
- CI: a JDK 17 job builds `tinyExpression-jdk17`, runs the full test suite on Java 17, requires major 61
  and that no release-21 unlaxer artifact is on its classpath; the main jar is required to stay major 65.

### Dependencies
- Bumped `unlaxer-common` / `unlaxer-dsl` (`unlaxer.version`) to 3.1.1 (adds the `-jdk17` artifacts and
  `CodegenMain --java-release`; default generator output unchanged). Until 3.1.1 is on Maven Central, CI
  builds it from the pinned unlaxer-parser commit (`.github/unlaxer-source-pin`,
  `scripts/ci/install-unlaxer-if-unpublished.sh`).
- Bumped `unlaxer-common` / `unlaxer-dsl` (`unlaxer.version`) from 3.0.15 to [3.1.0](https://github.com/opaopa6969/unlaxer-parser/releases/tag/3.1.0) (#209). Only the `classic` engine (`p4Engine:classic`, alias `legacy`, or `-Dtinyexpression.p4.engine=classic`) links against it; the default `ubnfc` engine is unaffected.
- `classic` parses now retain a smaller tree (-33% size / -40% object count on a 20 KB input, sub-sources are views over the root's code points) and the packrat memo table is windowed (default 1024 code points behind the parse frontier) instead of growing with input length, bounding memory to the grammar's backtracking distance.
- `classic` also gains `SAFE_FAILURES` memoization replay for safe successes and `Source.sourceRange()` for reading a token's `[start, start+length)` extent without building a `CursorRange`; neither changes observable parse/evaluation results.

### Added
- `org.unlaxer.tinyexpression.service.EvalContextService` (#221): the Rust `te_eval_context` / `te_eval_trace` / `te_formula_info_context` request/response JSON answered by the real Java evaluator (`P4_AST_EVALUATOR`), HTTP-agnostic (`evalContext` / `evalTrace` / `formulaInfoContext` / `dispatch` with an `"operation"` field). `externals[]` stubs answer `external` calls (no host class reachable, via the new `ExternalInvocationHandler` hook of `P4TypedAstEvaluator`, inactive unless a context holds one); Java code blocks run only when the caller's `CodeBlockExecutionPolicy` allows (default `DENY`; `ALLOW`, `FOLLOW_GLOBAL`), a compiled class taking precedence over a stub; per-request timeout (`"stage":"timeout"`); `EvalAuditHook` before/after each request. `EvalContextContractTest` compares 64 requests with the Rust responses recorded by `rust/tinyexpression-rs/tests/eval_context_contract.rs`; the differences are documented in the README. Playground: an evaluation target switch "wasm（仮の値） / サーバ（本物の Java）", shown only when the host answers at `../api/playground/eval` (`VITE_TE_SERVER_EVAL_URL`); GitHub Pages is unchanged.
- Language catalog `catalog/tinyexpression-catalog.json` (+ JSON schema) as the single source of variable / function / keyword descriptions, TE / FI error texts and the TE code rules; everything from the VSIX (`config/*.tecatalog`, the Ext's `ERROR_CATALOG` / snippet tables, `error-catalog.json`) migrated with matching counts. The LSP server reads it through `CatalogProvider` (hover, completion docs, diagnostics) and merges `tinyExpressionP4Lsp.catalog.overridePath` (#201).
- Playground (`playground/`, GitHub Pages <https://opaopa6969.github.io/tinyexpression/>): CodeMirror 6 + `tinyexpression.wasm`, CalculationContext panel, completion / hover / TE diagnostics from the catalog, FormulaInfo load and run; a node parity smoke runs the Java differential golden through it in CI (#201).
- Rust: evaluation with a caller-supplied CalculationContext and stubbed externals — `api::eval_context_json` / `formula_info_context_json`, CLI `eval-context` / `run-context`, C ABI and wasm `te_eval_context` / `te_formula_info_context` (#201). On wasm32 the default nested `call` depth is 48 (native 256) so deep recursion is a `StackOverflowError`, not an engine trap.
- Evaluation trace (#201 stage 3): `Program::eval_tree_traced` with a `TraceHook` (`on_enter` / `on_exit`) on the Java-compatible tree walker and the `TraceRecorder` (node kind, code-point span, value or error; bounded to 20,000 steps); `api::eval_trace_json`, CLI `eval --trace` / `eval-context --trace`, C ABI and wasm `te_eval_trace` (additive, ABI version unchanged). The Java differential gate runs every row traced and untraced and requires identical outcomes; the closure compiler is untouched.
- Playground (#201 stages 3–4): Trace panel (collapsible tree of sub-expression → value / type, click to highlight, step mode in evaluation order with the stack of partial values, failing step with the catalog hint) and Catalog panel (browse / search / edit ja-en texts, examples, fix hints, add entries and error-code variants, in-browser schema validation, export full JSON / override JSON / unified diff / JSON Patch, PR through the GitHub API with an in-memory token). `playground/scripts/catalog-roundtrip.mjs` checks in CI that an unedited export is byte-identical and the derived files regenerate byte-identically.
- VSIX (#201 stages 4–5): "TinyExpression: Open playground" (the same web build packaged as `playground-dist/`, in a webview preloaded with the active formula and catalog), "TinyExpression: Import catalog from playground export" (writes `.vscode/tinyexpression-catalog.override.json`, sets `catalog.overridePath`, restarts the server), a status bar item for the active catalog; relative `catalog.overridePath` values resolve against the workspace folder.
- `grammar/formula-info.ubnf`: the FormulaInfo block format as a UBNF v2 grammar (typed AST via `@mapping`), accepting exactly what `FormulaInfoSourceDocument.parse` accepts. `tinyexpression-rs` vendors its ubnfc Rust parser and gains a FormulaInfo loader (`formula_info::load`) plus `load` / `run` CLI subcommands; `tests/formula_info.rs` gates fields, load errors and evaluation against a golden taken from the Java loader (#180). The Java loader itself was unchanged by #180; see Fixed (#195) for the three bugs the parity check it added then found.
- Playground FormulaInfo editor (#212): the FormulaInfo panel is a CodeMirror 6 editor — key / comment / end-mark colouring with the tinyexpression colouring inside `formula:` values, completion (keys, `---END_OF_PART---`, `dependsOn` names, enum values, the formula editor's completion inside `formula:`), diagnostics (the Rust loader's error at its position, every `formula:` through `te_check` with the catalog's TE codes and hints, unknown keys, every unknown `dependsOn`) and hover. Both editors gain token colouring, depth-coloured brackets, unmatched-bracket marking and the pair at the cursor (code-point scanners, no regular expressions). Key descriptions / enum values come from the catalog `settings` (scope `formulaInfo`), which now lists every key the Java loader reads (`formula`, `hash`, `hashByByteCode`, `javaCode`, `byteCode`, `byteCode_<className>`, `siteId`, `checkKind` added); links to the UBNF grammars and the railroad diagrams.
- Rust: a failed FormulaInfo `load` / `run` response carries `"span":[start,end]` (code points of the document) from `formula_info_span::load_error_span`: the parser's offset for syntax errors, else the failing block's entry (#212). Additive: accepted documents, error kinds and Java exception names are unchanged; Java's `FormulaInfoParseException` has an offset only for partially parsed documents.

### Fixed
- **FormulaInfo loader: three bugs in the hand-written Java loader (`org.unlaxer.tinyexpression.loader`), found by the UBNF-generated parity check of #180, now rejected with an explicit `FormulaInfoParseException` instead of the previous silent/incidental behaviour (#195). `FormulaInfo` is used by production systems (e.g. fraud-alert); a document that used to load (possibly missing formulas) or crash with an unrelated JDK exception now fails loudly and specifically. `formula_info::LoadError` on the Rust side (`tinyexpression-rs`, already explicit) is unchanged in shape; only `LoadError::java_exception()` was updated to `FormulaInfoParseException` to match.**
  - A document `FormulaInfoBlocksParser` cannot consume in full (e.g. an unparsable line after a complete block) — before: `FormulaInfoList.parse` silently returned only the blocks parsed before the first unparsable line (possibly zero), with no error; after: throws `FormulaInfoParseException` ("FormulaInfo document was only partially parsed at offset N").
  - An entry whose value is empty at the end of input (a trailing `key:` with nothing after it) — before: `NoSuchElementException` from the empty value token, with no indication of which key; after: throws `FormulaInfoParseException` ("'key:' has an empty value at the end of input").
  - `dependsOn` naming a calculator the document does not define — before: `NullPointerException` while wiring the dependency back onto the unresolved (`null`) calculator; after: throws `FormulaInfoParseException` ("<calculatorName> dependsOn unknown calculator '<name>'").
- **FormulaInfo: a malformed or missing `---END_OF_PART---` line no longer merges two blocks silently (#211).** A `---END_OF_PART---` line with something after the mark used to be read as a line of the previous entry's value, so the next block's `calculatorName:` / `formula:` became entries of the same block and overwrote it: a two-block file loaded as `[b]` only, with no error, and formula `a` was gone. Same change in the Java loader (`FormulaInfoList.parse`, `FormulaInfoSourceDocument.parse`), `grammar/formula-info.ubnf` (and the vendored ubnfc parser) and the Rust loader (`tinyexpression-rs` `formula_info`); fixtures `src/test/resources/formulaInfo-ubnf/{accept-26,accept-27,reject-syntax-12..15,reject-load-10,reject-load-11}-*.fi`.
  - `---END_OF_PART---` followed only by spaces / tabs, then a line break or the end of input — before: not an end mark, the blocks merged (`[b]`); after: an end mark, both blocks load (`[a, b]`). LF and CRLF alike.
  - `---END_OF_PART---` followed by any other character (`---END_OF_PART---xyz`, `---END_OF_PART--- x`, a VT/FF) — before: a value line, the blocks merged (`[b]`); after: `FormulaInfoParseException` ("line N: '---END_OF_PART---' must be followed only by spaces or tabs up to the end of the line, but found '…'"). This also applies inside a value: such a line can no longer be part of a `description:` or `formula:` text. Rust: `LoadError::Syntax`.
  - A block with `calculatorName` twice or more (typically: the end mark line between two FormulaInfo is missing) — before: the later values silently overwrote the earlier ones (`[b]`); after: `FormulaInfoParseException` ("calculatorName appears 2 times in one block ('a', 'b'); is the ---END_OF_PART--- line between two FormulaInfo missing?"). Rust: `LoadError::DuplicateCalculatorName`. Other repeated keys are unchanged (`tags` still accumulates, other single-valued keys are still last-wins). A missing end mark between two blocks where the second has no `calculatorName` is still not detectable.
  - Unchanged: the final block may still end at the end of input without an end mark; `#` / blank / tab-only lines between or after blocks, CRLF and lone CR are accepted as before; a document may not start with an end mark.
  - `FormulaInfoParseException` (new in 2.0.1) now extends `IllegalArgumentException`, so `FormulaInfoSourceDocument.parse` raises it within its documented `IllegalArgumentException` contract.

### Performance
- Test suite time (#200): `CalculatorImplTest` (49 tests, ~150 formulas shared by 6 backend subclasses — Ast/P4Ast/P4Dsl × default/classic engine, plus `JavaCodeCalculatorV3Test`) re-verified every formula against the classic legacy grammar (`testAllMatch(calculator.getParser(), formula)`, always `FormulaParser` regardless of backend) once per subclass. The classic grammar backtracks exponentially on the deep fraud-alert formulas, so this redundant re-parsing — not `javac`, contrary to the issue's working hypothesis — was the dominant, duplicated cost. A JVM-static, formula-keyed cache (`CalculatorImplTest.verifyClassicGrammarAccepts`) now verifies each distinct formula against the classic grammar at most once per `mvn test` run instead of up to 6 times; every formula is still asserted the first time any suite sees it, so coverage is unchanged. `P4DslJavaCodeCalculatorTest` alone: 112.8s → 18.9s on the same host. Test-only change; no compiler/evaluator/engine code touched. See `docs/reports/2026-09-25-test-time-200.md`.

## [2.0.0] - 2026-09-25 (Central publish pending owner confirmation, #176)

### Breaking
- **The ubnfc-generated P4 parser is the default engine** (#183). Every backend that parses with the P4 grammar — `AST_EVALUATOR`, `DSL_JAVA_CODE`, `P4_AST_EVALUATOR`, `P4_DSL_JAVA_CODE` — now goes through a dependency-free Java parser that [ubnfc](https://github.com/opaopa6969/ubnfc) generates from the same grammar (`tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-p4.ubnf`). `P4PreferredAstMapper` keeps its public surface (four entry points, `ParsedAst`, candidate-name API, `ParseDeadlineExceededException`, failure types and messages) and returns the same AST records, `selectionMode` strings and code-point spans; `UbnfcParityTest` pins this over 350 inputs with zero differences against the fixed generator (for the published 3.0.15 generator see Fixed).
- **How to get the previous behaviour back (`classic`, alias `legacy`, removed in 3.0)**, most specific first:
  1. FormulaInfo block field `p4Engine:classic`, or `CalculatorCreatorRegistry.forBackend(backend, P4ParserEngine.CLASSIC)` / `P4ParserEngine.with(P4ParserEngine.CLASSIC, ...)`;
  2. JVM-wide escape hatch `-Dtinyexpression.p4.engine=classic`;
  3. default `ubnfc`.
  The id `legacy` is still accepted everywhere `classic` is, as a deprecated alias (logs a one-time warning). Unknown values fail instead of falling back. Calculators record the engine in the `_tinyP4ParserEngine` marker.
- **`classic` (alias `legacy`, removed in 3.0)** is deprecated and scheduled for removal in 3.0 (the unlaxer combinator path `TinyExpressionP4Parsers` + `TinyExpressionP4Mapper` behind `P4PreferredAstMapper`).
- `tinyexpression.p4.memoize` now only affects `classic` (ubnfc is always packrat). `tinyexpression.p4.parse.timeout.millis` still applies, but the ubnfc engine checks it before/after parsing only: it is packrat with a depth limit and cannot backtrack exponentially (#19, #20).

### Known issues
- `classic` engine only: `P4PackratFraudFormulaTest` fails (also on the pre-2.0.0 master `14af5ae2`, so not a regression of this release; green with the default `ubnfc` engine). Tracked for the `classic` removal in 3.0.
- CI verifies the vendored ubnfc parser by sha256 against `UBNFC_PIN`; the full grammar → IR → Java regeneration check needs read access to the private `ubnfc` repository and is run locally (report `docs/reports/2026-09-24-ubnfc-default-engine.md`).

### Fixed (visible when built against the published unlaxer-dsl 3.0.15, i.e. the release)
- The default engine does not inherit two AST bugs of the published 3.0.15 mapper generator that `classic` keeps: `import X as alias` no longer yields `method="alias", alias=""` (now `method=null, alias="alias"`), and `receiver.contains/startsWith/endsWith(p...)` no longer repeats the receiver as an extra first pattern. With the fixed generator (unlaxer-parser source pin) both engines already agree; `UbnfcParityTest` tolerates exactly these two shapes, and only when the published generator is on the classpath.

### Added
- `org.unlaxer.tinyexpression.p4.P4ParserEngine` (engine selection and precedence) and `CalculatorCreatorRegistry.forBackend(ExecutionBackend, P4ParserEngine)` / `withP4ParserEngine(...)`.
- Vendored generated parser under `org.unlaxer.tinyexpression.p4.ubnfc.generated` (22 files, JDK 21 only) plus its extern scanners (`P4Scanners`), the hand-maintained facade core `UbnfcP4Parse`, the machine-generated AST converter `UbnfcAstConverter` (86 records, 1:1) and `VariantShapes`, which adapts the 7 components whose declared type differs between the published 3.0.15 and the newer unlaxer-dsl generator (`External*InvocationExpr.className`, `SliceExpr.start/end/step`) at run time, so the same sources build against either. Pin: `src/main/java/org/unlaxer/tinyexpression/p4/ubnfc/UBNFC_PIN` (ubnfc commit, grammar/IR sha256, per-file sha256). `scripts/regenerate-ubnfc-parser.sh --check` verifies grammar and vendored files against the pin (CI) and, where the private ubnfc repository is readable, regenerates grammar → IR → Java byte-for-byte; `scripts/generate-ubnfc-converter.py --check` verifies the converter.
- Tests: `UbnfcParityTest` (classic vs ubnfc over 324 suite formulas + 16 ubnfc fixtures + 10 non-BMP inputs), `UbnfcDifferentialFuzzTest` (deterministic token-level mutants of the corpus; both engines must agree on accept/reject, AST and messages), `P4EngineModeMatrixTest` (FormulaInfo → parse → Java → javac → execute for 4 backends × 7 engine selections incl. non-BMP formulas and the `legacy` alias, and identical generated Java across engines), `P4ParserEngineTest` (incl. the `legacy` alias), and `P4DslJavaCodeCalculatorClassicEngineTest` / `P4AstEvaluatorCalculatorClassicEngineTest` (the full `CalculatorImplTest` suite under `-Dtinyexpression.p4.engine=classic`).

### Changed
- `P4PreferredAstMapperDiagnosticsTest` and the reflective helper in `P4SourceMappingTest` now target `ClassicP4PreferredAstMapper`: they pin internals (combinator root graphs, in-parse deadline listener) that only the `classic` engine has.
- `tinyexpression-p4-lsp` builds against tinyExpression 2.0.0. Its own syntax diagnostics still use the generated `TinyExpressionP4Mapper` directly (unchanged in 2.0); calls it makes through `P4PreferredAstMapper` use the default engine.
- Maven Central publication now defaults to bundle-only mode and requires the shared `org.unlaxer` monthly release guard to opt into upload. VSIX-only releases remain independent of the Central release train.
- No unlaxer upgrade is needed: 2.0.0 stays on unlaxer-common / unlaxer-dsl **3.0.15** (the ubnfc parser does not depend on unlaxer; `classic` and the `JAVA_CODE` backend keep using it). Java CI resolves the published 3.0.15 jars.

### Performance
Measured in ubnfc's facade report (`docs/reports/2026-09-24-te-facade.md` in ubnfc; same facade code, shared machine at load 15–18, so javac differences are noise). parse / Java generation / javac medians:

| Input | parse share classic | parse share ubnfc | parse+gen+javac classic | ubnfc |
|---|---:|---:|---:|---:|
| `valid-basic.tiny` | 1% | 0.3% | 57.1 ms | 31.4 ms |
| `complex.tiny` | 19% | 2.4% | 105.4 ms | 52.7 ms |
| `large-match.tiny` | 80% | 17.5% | 181.2 ms | 38.0 ms |
| fraud-alert #1 | 76% | 2.5% | 148.0 ms | 75.7 ms |
| fraud-alert #4 | 68% | 3.6% | 232.6 ms | 38.2 ms |
| fraud-alert #5 | 98% | 4.3% | 2179.3 ms | 33.4 ms |
| `complex-x64.tiny` (20 KB) | 60% | 50.0% | 2398.5 ms | 154.5 ms |

`FormulaInfoList.parse` of the five fraud-alert formulas (`backend:dsl-javacode`, load → Calculator): **2490.2 ms → 363.6 ms (6.8×)**. For small formulas javac dominates and parsing faster changes little; after the switch javac is the bottleneck on real formulas.

## [1.4.15] - 2026-08-27

### Fixed
- UBNF-generated P4 parsers now treat variable `description='...'` metadata as optional for number, string, boolean, and object declarations, matching the published DSL specification.
- TinyExpression P4 LSP/DAP 0.2.35 accepts declarations such as `var $base as float set if not exists 40;` without reporting the terminating semicolon as an error.

## [1.4.14] - 2026-08-26

### Added
- FormulaInfo documents can be debugged directly from VS Code. DAP selects a block by `calculatorName`, follows its `executionBackend` metadata, maps AST stack frames and breakpoints back to the original file, executes the document in dependency order, and shows per-formula results alongside editable `CalculationContext` inputs.
- The VSIX now recognizes `formulaInfo.txt`, `formula-info.txt`, and `*.formulainfo` automatically. Fenced Java blocks use embedded Java syntax highlighting; execution remains disabled unless `allowJavaCodeBlocks: true` is explicitly set for the isolated DAP process.
- Parser-backed `FormulaInfoSourceDocument` exposes source sections without constructing calculators or compiling Java, so editor source selection does not rely on an ad-hoc metadata scanner.
- TinyExpression `TE*` and FormulaInfo `FI*` diagnostics now carry schema-versioned `Diagnostic.data` for editor/LLM repair clients. `FI002` reports unknown execution backends and returns all six supported values.

### Changed
- Adopt unlaxer-dsl/common **3.0.14** and tinyexpression-p4-lsp **0.2.33** for the generated container-document DAP hook.
- FormulaInfo DAP evaluates the dependency graph exactly once, preventing duplicate Java or side-effect execution while still projecting the selected result into the standard Variables fields.

## [1.4.13] - 2026-08-26

### Changed
- Adopt unlaxer-dsl/common **3.0.13**. Generated LSP diagnostics now use the farthest failure position, stable code `ULX-PARSE-001`, actionable expected-value messages, and structured `Diagnostic.data` for LLM/editor repair clients.
- `tinyexpression-p4-lsp` is versioned as **0.2.32** and regenerates its LSP/DAP server from the 3.0.13 generator while preserving TinyExpression-specific `TE*` semantic diagnostics. The version follows the already deployed 0.2.31 extension so code-server upgrades instead of downgrading it.
- DAP launch variables are injected into the real `CalculationContext` as typed JSON values and can now be edited while stopped through the Variables view; runtime results and Debug Console evaluation refresh against the edited context.

### Fixed
- Invalid UBNF rule/token combinations that would resolve to the same generated parser class now fail generation with `E-RULE-TOKEN-NAME-COLLISION` instead of producing a recursively broken parser.
- Removed the remaining heuristic `P4ParseProbe` success marker. A failed generated P4 parse is now reported as `failed` and never presented as parser success based on a regular-expression guess.

## [1.4.12] - 2026-08-26

### Changed
- Restore the published Maven coordinate `org.unlaxer:tinyExpression` and migrate release publishing from the retired OSSRH service to Central Publisher Portal.
- Adopt unlaxer-dsl/common **3.0.12**, including the runnable generated DAP launcher and application runtime hook.
- `tinyexpression-p4-lsp` **0.2.4** uses standard `program` launch configuration, separates `runtimeMode` from `steppingMode`, and accepts typed JSON launch variables.

### Added
- **Usable VS Code DAP integration**: AST entry stop/step/stack/variables, selected P4 backend result, real `CalculationContext` inputs, all-six-backend parity, and Debug Console evaluation through TinyExpression itself.
- **Automated DAP integration coverage** for launch, AST stack, typed variables, P4 markers, parity, Debug Console, and the legacy `formulaSource` launch alias.
- **Opt-in packrat memoization for P4 parsing** (`-Dtinyexpression.p4.memoize=true`, wired in `P4PreferredAstMapper`). Off by default. Collapses the exponential backtracking of deeply nested fraud-detection formulas (#19/#38): the boolean/parenthesis-ambiguity formulas (#19 examples 1–4) parse in <0.5s instead of hitting the 10s parse deadline. Generated backends now report deadline/coverage failures explicitly rather than switching to a handwritten evaluator. Verified by `P4PackratFraudFormulaTest`.

### Fixed
- DAP parity flags now mean all six backends actually evaluated; `parity.equalAllWithP4` remains a compatibility alias of `parity.equalAll`.
- Unknown DAP `runtimeMode` values no longer silently select `JAVA_CODE`; blank mode defaults to generated `P4_AST_EVALUATOR`, while invalid mode returns an explicit diagnostic.
- Removed the Debug Console's handwritten regex substitution and recursive-descent arithmetic evaluator; evaluation now uses the selected TinyExpression backend.
- `P4TypedAstEvaluator`: declared variable types (`var $name as string …`) now make `$name == $other` a **string** comparison on the pure-AST path, instead of coercing both operands to boolean. Variable declarations carry `@declares` (not `@mapping`) so they are dropped from the generated AST; declared types are now threaded from `AstDeclarationRuntime` into the evaluator (mirrors the legacy `VariableTypeResolver`). Resolves the last pure-AST (if-source-shadow OFF) failure in `testTypeInference`. Consumer-only change — no unlaxer-dsl/codegen release. (#32 / handoff #44 "C")

## [1.4.11] - 2026-04-21

### Fixed
- `DSL_JAVA_CODE` / `P4_DSL_JAVA_CODE`: nested parenthesis multiplication bug resolved — `(10-2)*(7-3)` now correctly returns `32.0` across all 6 backends via `P4TypedJavaCodeEmitter`
- `P4BackendParityTest`: stale comment and missing coverage for `(10-2)*(7-3)` corrected; formula added to six-backend parity corpus

### Added
- `JavaCodeBlockPolicy`: Java code block (triple-backtick `` ```java:ClassName `` fence) execution is disabled by default and requires explicit `setEnabled(true)` opt-in for trusted formula authors.

## [1.4.10] - 2026-02-26

### Changed
- `P4TypedAstEvaluator` promoted to PRIMARY evaluator path — fallback chain is now safety net only
- DAP default runtime mode changed from `token` to `ast-evaluator`
- Migrated to unlaxer-common 2.8.0: `NoneChildCollectingParser` migration

### Fixed
- `SliceExpr` usage adapted to `Optional<BinaryExpr>` fields after P4 regeneration

## [1.4.9] - 2026-02-25

### Added
- String slice (`$msg[0:3]`) — last feature gap closed; full parity achieved across all 6 backends
- FormulaInfo LSP Phase 2 + `IncrementalParseCache` LSP integration
- String concatenation (`+`) operator
- `inTimeRange` / `inDayTimeRange` built-in functions

### Fixed
- Declaration expression extraction falls back correctly when token text is mangled

## [1.4.8] - 2026-02-24

### Added
- `MethodInvocation` + `External` invocations in `P4TypedAstEvaluator` — fallback eliminated
- Backend coverage matrix (`docs/backend-coverage-matrix.md`)
- Feature parity diff (`docs/feature-parity-diff.md`)

## [1.4.7] - 2026-02-23

### Added
- String predicates: `startsWith`, `endsWith`, `contains`, `isPresent`
- P4 fallback logging — visibility into which formulas still fall back
- LSP CodeAction: `if` ↔ ternary bidirectional conversion
- FormulaInfo LSP Phase 1: metadata completion, `dependsOn` validation

## [1.4.6] - 2026-02-22

### Added
- `ArgumentExpression` (no double parentheses)
- String dot-method chaining
- Ternary expression (`condition ? then : else`)
- String methods: `toUpperCase`, `toLowerCase`, `trim`, `length`

### Fixed
- 62 test fixes after ternary introduction

## [1.4.5] - 2026-02-21

### Added
- Math functions: `min`, `max` (variadic, 2+ arguments), `abs`, `floor`, `ceil`
- `not()` operator
- `toNum()` conversion function
- Boolean 3-level operator hierarchy: `|` (Or) < `&` (And) < `^` (Xor)
- Railroad diagrams auto-generated on `mvn compile` (91 SVGs)

## [1.4.4] - 2026-02-20

### Added
- `P4TypedAstEvaluator` as primary eval path
- Full-spec P4 Java code generation via `P4TypedJavaCodeEmitter`
- GGP concrete implementations for P4-typed AST evaluation and code generation
- `@eval` strategy design (default and template Java code emitters)

## [1.4.3] - 2026-02-19

### Added
- P4 grammar: `P4_AST_EVALUATOR` and `P4_DSL_JAVA_CODE` backends registered
- UBNF-generated type-safe parser, AST (sealed interface), Mapper, Evaluator chain

### Fixed
- Resolved 197 compile errors + 15 test failures after P4 regeneration (409 tests, 5 remaining)

## [1.4.2] - 2026-02-18

### Added
- LSP/DAP server improvements
- Grammar improvements and updates to VS Code extension

### Fixed
- AST evaluator for declarations and embedded expressions

## [1.4.1] - 2026-02-17

### Added
- `ParseFailureDiagnostics` infrastructure for type-safe LSP/DAP

## [1.4.0] - 2026-02-14

### Added
- `LegacyAstCreatorJavaCodeCalculator` — pre-refactor comparison baseline (`JAVA_CODE_LEGACY_ASTCREATOR`)
- `AstEvaluatorCalculator` — AST traversal backend (`AST_EVALUATOR`)
- `DslJavaCodeCalculator` — DSL JavaCode seam (`DSL_JAVA_CODE`)
- 4-backend parity test suite

## [1.3.0] - 2025-12-01

### Added
- `JavaCodeCalculatorV3` — current production JavaCode baseline (`JAVA_CODE`)
- `TinyExpressionsExecutor` — multi-formula dependency-ordered execution
- `FileBaseTinyExpressionInstancesCache` — file-based formula cache
- `FormulaInfo` parser with `---END_OF_PART---` block format
- `ResultConsumer` interface for pluggable result handling
- `CalculatorCreatorRegistry` — backend enum to creator mapping

## [1.2.0] - 2025-09-01

### Added
- `FormulaInfoAdditionalFields` — pluggable name resolver and global backend default
- Java code block embedding in `formula` field (triple-backtick syntax)
- External Java method import (`import pkg.Class#method as alias`)

## [1.1.0] - 2025-06-01

### Added
- `match` expression (pattern matching with `default` branch)
- User-defined methods (`float main(){...}` + `call methodName()`)
- Variable declaration (`variable $name as type set defaultValue`)

## [1.0.0] - 2025-03-01

### Added
- Initial public release
- `if`/`else` conditional expression
- Arithmetic operators: `+`, `-`, `*`, `/`
- Comparison operators: `==`, `!=`, `>`, `>=`, `<`, `<=`
- Boolean operators: `&`, `|`, `^`, `not()`
- String utilities: `toUpperCase`, `toLowerCase`, `.startsWith`, `.endsWith`, `.contains`
- `CalculationContext` — thread-safe context for variable binding
- `ExpressionTypes` enum — full numeric type ladder (`byte` through `double`, `BigDecimal`, `BigInteger`)
- Maven Central publication: `org.unlaxer:tinyExpression`
