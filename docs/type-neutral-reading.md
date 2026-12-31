# 型を後から決める読み方（`type-neutral`）

P4 の式を読む入口。[#284](https://github.com/opaopa6969/tinyexpression/issues/284) の段 1
（[#289](https://github.com/opaopa6969/tinyexpression/issues/289)）で、もう 1 つの入口として入れ、
段 2（[#290](https://github.com/opaopa6969/tinyexpression/issues/290)）で**既定にし**、
段 3（[#291](https://github.com/opaopa6969/tinyexpression/issues/291)）で、試す順番に隠れていた型の決まりを決め直した。
前の既定の `ubnfc` は、戻すための入口として残してある（下の「前の入口に戻す」）。

| | `type-neutral`（既定、#290 から） | `ubnfc`（#290 までの既定） |
|---|---|---|
| 文法 | `tinyexpression-neutral.ubnf` | `tinyexpression-p4.ubnf` |
| 型の決め方 | 形だけを 1 回で読み、木ができた後に決める | 読みながら、数 → 真偽 → 文字列の順に試す |
| 返す木 | `ubnfc` が読める式では、同じ木（節・項目・値・位置）。#291 で直した決まりに当たる式だけ違う | – |
| 評価器 | 同じものをそのまま使う | – |

## 選び方

何も書かなければ `type-neutral` で読む。

| 場所 | 書き方 |
|---|---|
| FormulaInfo のブロック（Java・Rust） | `p4Engine:type-neutral`、`p4Engine:ubnfc` |
| Java のコード | `P4ParserEngine.with(P4ParserEngine.UBNFC, …)`、`CalculatorCreatorRegistry.forBackend(backend, P4ParserEngine.UBNFC)` |
| Java の JVM 全体 | `-Dtinyexpression.p4.engine=ubnfc` |
| Rust のコード | `parse_with_engine(source, P4Engine::Ubnfc)`、`Options::new(…).with_engine(P4Engine::Ubnfc)` |
| Rust の CLI | `tinyexpression parse --p4-engine ubnfc FILE`（`check`・`eval` も同じ） |
| 要求 JSON（`eval-context`、C ABI、wasm） | `"p4Engine": "ubnfc"` |

Java で P4 の文法を使わない実行方式（`JAVA_CODE`・`JAVA_CODE_LEGACY_ASTCREATOR`）には効かない（下の「6 つの実行方式」）。
Rust の FormulaInfo は、`ubnfc` と、Java だけの `classic`（別名 `legacy`）を `ubnfc` で読み、知らない値は既定で読む。
Rust の `parse_formula_root` は、名前のとおり型つきの文法の根をそのまま返す API なので、入口の選択に関係なく
`ubnfc` の文法で読む。

## 前の入口に戻す

既定を変えて困ったときは、上の表の `ubnfc` を書けば、#290 までと同じに読む。JVM 全体なら
`-Dtinyexpression.p4.engine=ubnfc`、FormulaInfo なら困ったブロックに `p4Engine:ubnfc` を書く。Rust は
`P4Engine::Ubnfc`・`--p4-engine ubnfc`・`"p4Engine": "ubnfc"`。

**残す期間**: `ubnfc` は 3.x の間は残し、外すのは早くても 4.0 にする。外す前に、
外す版を CHANGELOG で前もって知らせる。残している間は、文法を変えるときに `tinyexpression-p4.ubnf` と
`tinyexpression-neutral.ubnf` の両方を直す（片方だけでは、下の試験が落ちる）。

## 型の表

型中立の文法は、利用者の型の書き方（`$order.total`・`$x as Rank`・`default` のない `match`）も読む
（[#292](https://github.com/opaopa6969/tinyexpression/issues/292)）。意味があるのは、型の表を渡したときだけで、
[type-tables.md](type-tables.md) に書いてある。`ubnfc` の文法にはない。表がなければ、これまでと同じ位置の書き方の誤りになる。
953 式・でたらめな式など・それぞれを途中で切ったもの、合わせて 14,224 個を #292 の前後の CLI で読むと、`offset` か `expected` が変わるのは
でたらめな式か、それを途中で切ったものの 6 個だけで、木はどれも同じだった（`farthestExpected` はパーサーの言葉なので、足した規則の分だけ変わる）。

## 新しく読める式

変数で始まる式を、枝・引数・条件・宣言の中に書ける。`ubnfc` は `$name` だけで「数の式として読めた」とみなし、
残りの `+ '様'` が余って断る。

| 式 | `ubnfc` | `type-neutral` |
|---|---|---|
| `if($vip){$name + '様'}else{$name}` | × | ○ |
| `if($a == $b.trim()){1}else{0}` | × | ○ |
| `if($vip){$price > 0 & $price < 10}else{false}` | × | ○ |
| `external greet($first + ' ' + $last)` | × | ○ |
| `max('a' != 'b' & true)` | × | ○ |
| `$x as string == $y.toLowerCase()` | × | ○ |

三項の結果を文字列や真偽として使う式（`($vip ? 'a' : 'b') + 'c'`、`toUpperCase(($vip ? 'a' : 'b'))`、
`if(($vip ? true : false)){1}else{0}`）も、#291 から読める。`.名前()` を 2 回続ける式（`$s.trim().toUpperCase()`）は、
どちらの入口も断る。

### 6 つの実行方式と Rust での答え

#284 の「読めない」式の表と、その仲間 14 個（`src/test/resources/newly-readable/cases.tsv`）を、既定の入口で計算した。
Java は `NewlyReadableAllBackendsTest`、Rust は `tests/default_engine.rs` が同じ表を読む。

| 実行方式 | 読む文法 | 表の 14 個 |
|---|---|---|
| `AST_EVALUATOR`・`P4_AST_EVALUATOR` | P4（既定の入口） | すべて正しく答える。`ubnfc` ではすべて断る |
| `DSL_JAVA_CODE`・`P4_DSL_JAVA_CODE` | P4（既定の入口）。その木から Java を作る | すべて正しく答える（[#300](https://github.com/opaopa6969/tinyexpression/issues/300) から）。`ubnfc` ではすべて断る |
| Rust（`eval-context`・木の評価・compile） | P4（既定の入口） | すべて正しく答える。`ubnfc` ではすべて断る |
| `JAVA_CODE`・`JAVA_CODE_LEGACY_ASTCREATOR` | 自分の文法（入口の選択は効かない） | 7 個を正しく答え、7 個は `ParseException` で断る（#290 の前と同じ。下の「`JAVA_CODE` 系が断る式（#317）」） |

この表の式では、どの方式も間違った答えは返さない。正しく答えるか、例外で断る。

`DSL_JAVA_CODE` 系は、#300 まで次の 2 つの理由で 10 個を断っていた。どちらも直した。

- 作る前に `JAVA_CODE` の文法でも読んでいた（コードブロックを取り出すため）。いまは P4 の木を 1 回だけ読み、
  コードブロックも Java のクラスもその木から作る。P4 が読めない式は `ParseException`、同じ名前を 2 回宣言した式は
  これまでどおり `CompileError` になる。
- 比較の中の、型の書いていない変数を、式の結果の型で読んでいた（真偽の式なら真偽）。いまは数の比較の両辺を、
  いつも数として読む。

変数に、場所の型と違う種類の値を渡したときの答えは、[#305](https://github.com/opaopa6969/tinyexpression/issues/305) で
AST 系に合わせた（下の「違う種類の値を渡したとき」）。NaN と `-0` の比較は、まだ違う（#300 の前から）。

### `JAVA_CODE` 系が断る式（#317）

[#317](https://github.com/opaopa6969/tinyexpression/issues/317) で、`JAVA_CODE`・`JAVA_CODE_LEGACY_ASTCREATOR` の
**文法は直さず、いまのまま断る**と決めた。断る式・理由・この 2 方式でも読める書き換えは
`src/test/resources/newly-readable/java-code-rejected.tsv` にあり、`NewlyReadableAllBackendsTest` が確かめる
（7 個は 2 方式とも `ParseException`、書き換えは 6 方式すべてが表の答えを返す）。

| 式 | 理由 | `JAVA_CODE` 系でも読める書き換え |
|---|---|---|
| `if($vip){$name + '様'}else{$name}`（2 個） | `typed-branch` | `if($vip){$name as string + '様'}else{$name}` |
| `if($a == $b.trim()){1}else{0}`（2 個） | `method-suffix` | `if($a == trim($b)){1}else{0}` |
| `external …#greet($first + ' ' + $last)` | `number-first` | `external …#greet($first as string + ' ' + $last as string)` |
| `$x as string == $y.toLowerCase()`（2 個） | `method-suffix` | `$x as string == toLowerCase($y)` |

理由は、どれも自分の文法（unlaxer の combinator）が**読みながら型を決める**作りから来ている。

- `number-first`: 式・引数を、数 → 真偽 → 文字列の順に試し、最初に何か読めた型から戻らない。`$first` を数の式として
  読み終えたあとの `+ ' '` は読めず、文字列として読み直さない（`ubnfc` が断るのと同じ理由。式の全体が `$name + '様'` でも断る）。
  引数は、型の書いてある式（`StrictTyped…`）を先に試すが、そこでは変数のすべてに `as string` が要る。
- `typed-branch`: `if` は、2 つの枝のどちらかが型の書いてある式であることを求める（`IfExpressionParser` の決まり。
  `if(c){$a}else{$b}` で型を決められないため）。`$name + '様'` は型の書いていない変数で始まるので、型の書いてある式にならない。
- `method-suffix`: 文字列を返す `.trim()`・`.toLowerCase()` の形がない。関数の形 `trim($b)`・`toLowerCase($y)` はある。

直さない訳:

- `number-first` と `typed-branch` を直すには、選んだ型から戻って読み直す仕組みを、選択のある場所ごとに入れることになる。
  これは #289〜#291 で P4 に新しい文法（`tinyexpression-neutral.ubnf`）を作ってやったことで、`parser` の下の 380 ほどのパーサーのクラスと、
  そこから Java を作る 2 つのコード（`JAVA_CODE` の生成と、凍結した `JAVA_CODE_LEGACY_ASTCREATOR` の生成）に同じことをするのは
  大きな作り直しになる。選択の順を変えると、いま読めている式の読み方が変わるおそれもある。
- `method-suffix` は新しい書き方で、2 つの生成の両方に足すことになる。同じことは関数の形で書ける。
- `JAVA_CODE` は Java の既定の方式（`FormulaInfoAdditionalFields` の初期値）で、`JAVA_CODE_LEGACY_ASTCREATOR` はその
  比べる相手として凍結してある（[backends.md](backends.md)）。読み方を変えると、既定のまま使っている式の答えにも
  影響しうるので、ここでは変えない。
- **P4 の木から作る形に寄せない**（#300 で `DSL_JAVA_CODE` にしたこと）。寄せると `JAVA_CODE` は `DSL_JAVA_CODE` と同じものになり、
  自分の文法で読む方式がなくなる。P4 で読んで Java を作りたいときは、式ごと（FormulaInfo の `executionBackend`）か
  全体で `DSL_JAVA_CODE`・`P4_DSL_JAVA_CODE` を選べばよい。`JAVA_CODE` が読めないときに黙って P4 に切り替えることもしない
  （どちらの文法で読んだかが見えなくなり、`JAVA_CODE` の名前で別の方式の答えを返すことになる）。

表の外で気づいたこと: Java の API で結果の型に `ExpressionTypes._string` を渡すと、`JAVA_CODE` 系は `'a'` だけの式でも
`CompileError` になる（`_string` の `isString()` が偽で、式を書き出さない）。FormulaInfo は `string` を使うので、ここには当たらない。
`NewlyReadableAllBackendsTest` は、`TypeDecisionsAllBackendsTest` と同じく `string` を渡す。

## しくみ

1. `tinyexpression-neutral.ubnf` で読む。演算子のある式は、項と演算子を書いた順に並べた 1 つの節（`Infix`）になる。
   優先順位では分けない。
2. 式ごとに、数・文字列・真偽のどれになれるかを、字句・演算子・関数・枝から求める（下から上へ 1 回）。
3. 場所が型を求めていればその型、求めていなければ、式の中の手掛かり（宣言・引数・戻り値・`as` に書いた型、枝の型）で
   1 つ選び、いまの木を 1 回で組み立てる。手掛かりがなければ下の決まりで選び、型を仮定した場所として記録する。

評価の根を選ぶ処理や、書いた型への投影は、`ubnfc` と同じコードが行う。

実装は Java が `org.unlaxer.tinyexpression.p4.neutral.TypeNeutralReader`、Rust が `rust/tinyexpression-rs/src/type_neutral.rs`。
同じ作りなので、片方を直したらもう片方も直す。生成物は `ubnfc` の文法と同じ手順（ubnfc）で作る
（`scripts/regenerate-ubnfc-parser.sh`、`rust/scripts/regenerate-ubnfc.sh`）。公開版の unlaxer（Classic）も、この文法から
パーサーを生成できる。ただし `classic` は退避路なので、その上の `type-neutral` は用意していない。

## 隠れていた型の決まりと、#291 で決めたこと

`ubnfc` の文法が「試す順番」で決めていたことが 6 つあった。段 1 で名前（`HiddenRule`）を付け、#291 で 1 つずつ、
残すか直すかを決めた。方針は 3 つ。

1. **読める式は、読めるままにする。** 書いた型や枝の型は、何通りにも読めるときに選ぶ手掛かりにだけ使い、断る理由にはしない。
2. **値がわかるまで型がわからないものは、値をそのまま通す。** 単独の変数・`if`・三項・メソッドの呼び出しは、渡された値がそのまま答えになる（#282 と同じ考え方）。
3. **それでも型を仮定したときは、場所を言う**（下の「型を仮定した場所」）。

| 決まり | 前 | 決めたこと | 理由 |
|---|---|---|---|
| `number-first` | どの型にもなれる式（変数・メソッドの呼び出し）は、数とみなす | **直す**。`+`・`==`・`match`・型のない宣言では、宣言・引数・戻り値・`as` に書いた型を先に見る。`+` は 1 つでも文字列なら文字列をつなぐ。何も書いていなければ、前と同じく数 | `var $x as string set 'p'; $x + $x` は、型が書いてあるのに数の足し算になって例外だった。何も書いていない `$price + $tax` を数とみなすのは、いちばん多い使い方なので残す |
| `if-is-any` | `if` は、枝の中身の型に関係なく、どの型の式にもなれる | **半分直す**。どこにでも書けるのは残し、何通りにも読めるときは枝の型で選ぶ | 断るようにすると、正しく答えている `'x' + if($c){1}else{2}`（`x1.0`）まで読めなくなる（953 式のうち 7 式）。一方、`if($c){'x'}else{'y'} + $a` は数の足し算になって例外だった |
| `ternary-is-number` | 括弧つきの三項は、枝の中身に関係なく、数の式 | **直す**。枝の型の式にもなれ、枝の型で選ぶ。枝の型がわからない・混ざるときは、前と同じ | `($c ? 'a' : 'b') + 'c'` が読めなかった。数として使っていた式は、そのまま読める |
| `cond-eq-boolean` | 条件の中の、型のわからないものどうしの `==` は、真偽の比較 | **残す**。ただし意味は「値の種類で比べる」 | #282 で、評価器がこの形（`BooleanEqualityExpr`）を値の種類で比べるようになった。真偽とはみなしていない |
| `bare-comparison` | 枝・引数の中の、比較 1 つだけの式は、真偽の包みを省く。型のわからない `==` は数の比較になる | **形は残し、比べ方を直す**。型のわからない `==` は、条件の中と同じ形にする | 同じ `$a == $b` が、`if($a == $b){…}` では値の種類で比べられ、`if($c){$a == $b}else{…}` では数の比較になっていた。文字列を渡すと例外、`DSL_JAVA_CODE` 系では中身が違っても true だった |
| `root-hint` | 式の全体が「型を書いた変数」や、場合に型を書いた `match` だけのときは、書いた型の式に置き直す | **残す** | 書いた型に従っていて、隠れた仮定ではない。求めた結果の型と合わない `match` を断るのも、この決まりの仕事 |

直した決まりで木が変わる式は、テストで使っている 953 式のうち 15、でたらめな式など 7,102 式のうち 189（うち 2 は新しく読める式）。
**読めなくなる式は 0。** 全部の一覧は、変わった決まりの名前つきで
`rust/tinyexpression-rs/tests/type-neutral/changed-291.jsonl` にある。

| 決まり | 953 式で木が変わる | 7,102 式で変わる |
|---|---:|---:|
| `number-first` | 15 | 171 |
| `if-is-any` | 6 | 123 |
| `ternary-is-number` | 6 | 21 |
| `bare-comparison` | 0 | 20 |
| `cond-eq-boolean`・`root-hint` | 0 | 0 |

（1 つの式に 2 つ以上の決まりが当たることがある。その決まりだけを前に戻したとき、木が変わる式を数えた。）

### 答えが変わる式

953 式（12,609 行）で答えが変わるのは 3 式・12 行で、すべて**例外だったものが値になる**変化（結果に数を求めて、文字列や真偽を返す
メソッドを呼ぶ式）。値が別の値に変わる行はない。

ほかの代表は次のとおり。前の答えは `AST_EVALUATOR` 系と Rust のもの。全部は `src/test/resources/type-decisions/cases.tsv` にある。

| 式 | 渡した値 | 前 | いま |
|---|---|---|---|
| `if($c){$a == $b}else{false}` | `x` と `y` | 例外 | false |
| 同じ | 数の 0 と、渡し忘れ | **true** | **false** |
| 同じ | 数の 1 と文字列の `'1'` | **true** | **false** |
| 同じ | 文字列の `'1'` と `'1.0'` | **true** | **false** |
| 同じ（`DSL_JAVA_CODE` 系） | 数の 1 と 2 | **true** | **false** |
| `if($c){'x'}else{'y'} + $a` | `x` | 例外 | `xx` |
| `var $x as string set 'p'; $x + $x` | – | 例外 | `pp` |
| `call s() + call s() string s(){'v'}` | – | 例外 | `vv` |
| `var $x set if($c){'p'}else{'q'}; $x` | – | 例外 | `p` |
| `($c ? 'a' : 'b') + 'c'` | – | 読めない | `ac` |
| `$a as string + $b` | 文字列の `'1'` と `'2'` | **3.0** | **`12`** |
| `if($c){'1'}else{'2'} + $a` | 文字列の `'2'` | **3.0** | **`12`** |
| `if(($c ? '1' : '2') == $a){1}else{0}` | 文字列の `'1.0'` | **1** | **0** |

太字が、値が別の値になる変化。次の 2 種類がある。

- 枝や引数の中の、型のわからない `==`・`!=`。`if($a == $b){…}` と同じ答えになった。
- **文字列とわかる式に、数として読める文字列（`'1'` など）が入っているとき**の `+`・`==`。前は数に直して計算していた。
  いまは文字列としてつなぎ、比べる。`JAVA_CODE` 系が答える式（`$a as string + $b`、`if($c){'1'}else{'2'} + $a`）では、
  前から `12` だったので、答えがそろった。`* 2` や `+ 1` のように相手が数なら、これまでどおり数に直す。

### #284 の 18 式

Java の答えの種類が 1 つに決まる 823 式のうち、木の型が答えと違っていた 18 式の扱い。

| 式 | 数 | 扱い |
|---|---:|---|
| 三項・`if` で、両方の枝の型が同じ（`(true ? 'yes' : 'no')`、`if(1<2){true}else{false}`） | 10 | 枝の型の木にした |
| 戻り値の型を書いたメソッド（`call part() string part(){…}`） | 2 | 書いた型の木にした |
| 片方の枝が、型のわからない変数（`(true?'left':$missing)`） | 4 | そのまま。答えの種類は `$missing` に渡す値で変わるので、値をそのまま通す |
| `object` を返すメソッド | 2 | そのまま。`object` は値の種類を言わない |

### 6 つの方式と Rust で同じか

直した決まりは、P4 の木を作るところにあるので、`AST_EVALUATOR` 系・`DSL_JAVA_CODE` 系・Rust に同時に効く。
`JAVA_CODE` 系は自分の文法で読むので変わらない。`cases.tsv` の 41 例を全方式で計算すると、答えが出るものは同じ答えになる。
違うのは、`JAVA_CODE` の文法が読めない式を `JAVA_CODE` 系が例外で断ることだけ。

型を書いていない `$a + $b` に文字列を渡したとき、コードを作る 4 方式は #305 まで 0 として足していた。読み方ではなく、変数の値の
取り出し方の違いだった。いまは同じ答えになる（次の節）。

### 違う種類の値を渡したとき（#305）

型を書いていない `$a + $b` の答え。`AST_EVALUATOR`・`P4_AST_EVALUATOR`・`JAVA_CODE`・`JAVA_CODE_LEGACY_ASTCREATOR`・
`DSL_JAVA_CODE`・`P4_DSL_JAVA_CODE` の 6 方式と Rust で同じ。

| 渡した値 | AST 系・Rust | `JAVA_CODE` 系・`DSL_JAVA_CODE` 系 | #305 までの `JAVA_CODE` 系・`DSL_JAVA_CODE` 系 |
|---|---|---|---|
| 数の 1 と 2 | 3 | 3 | 3 |
| 数として読める文字列の `'1'` と `'2'` | 3 | 3 | **0** |
| 数の 1 と文字列の `'2'` | 3 | 3 | **1** |
| 数として読めない文字列（`'x'`、空文字）や真偽が 1 つでもある | 例外 | 例外 | **0 として足す** |
| 渡し忘れ | 0 として足す | 0 として足す | 0 として足す |

文字列をつなぐ答えにしなかったのは、何も書いていない `+` は数の足し算と決めてあるから（上の `number-first`）。値によって
足し算と連結が入れ替わると、`'1'` と `'2'` を渡した答えが `3` か `12` か、式を見てもわからない。つなぐなら型を書く
（`$a as string + $b`）。渡し忘れを 0 とするのは前からの決まりで、変えていない。

ほかの場所も、AST 系の読み方に合わせた。使う場所の種類の値が渡されていれば、それを使う。なければ次のとおり。

| 変数を使う場所 | 別の種類の値を渡したとき |
|---|---|
| 計算と、数の比較（`$a + 1`、`$a > 1`、`$a == 18`） | 数として読める文字列は数に直す。読めなければ例外 |
| 数の関数の引数そのもの（`sqrt($a)`）と、宣言の値（`var $x as number set $a`） | 数でなければ例外。数として読める文字列も例外（`sqrt($a + 0)` なら直す） |
| 文字列（`'x' + $a`、`toUpperCase($a)`、`$a == 'x'`） | その値の文字列。数の 18 は `18.0` |
| 条件（`if($a)`、`&`、`\|`、`not`） | 文字列の `true` だけが真。ほかは偽 |
| `set if not exists` で宣言した変数 | 渡された値を、上の決まりで読む。既定の値は、何も渡されていないときだけ使う |
| 計算の中の `$a as number`、文字列の中の `$a as string` | その種類の値がなければ 0・空文字。全方式で前から同じで、変えていない |

**残る違い。** 式の全体や枝が変数だけのとき、AST 系と Rust は、渡された値を種類もそのままで返す。生成した Java のクラスは、
決まった型しか返せない。そこで結果の型に直して返し、直せなければ例外にする（黙って 0 や偽にはしない）。

| 式 | 結果の型 | 渡した値 | AST 系・Rust | コードを作る方式 |
|---|---|---|---|---|
| `$a` | 数 | 文字列の `'18'` | 文字列の `18` | 数の 18.0 |
| `$a` | 数 | 文字列の `'x'` | 文字列の `x` | 例外 |
| `$a` | 真偽 | 数の 18 | 数の 18.0 | 例外（`DSL_JAVA_CODE` 系。`JAVA_CODE` 系はこの式を作れない） |

ほかに、`match{$c -> $a, default -> $b}` のように型を書いていない `match` の答えに文字列や真偽を渡すと、AST 系は数とみなして
例外にし、`DSL_JAVA_CODE` 系は結果の型に従ってその値を返す。結果の型が文字列か真偽か object のとき、数の置き場がないと
AST 系が断る式（`$a` の渡し忘れなど）に、コードを作る方式は空・偽・null を返す。どちらも #305 の前から。
変数を `var $a as string set '5'` のようにいつも決まる値で宣言し、呼び出し元も同じ名前で別の種類の値（数の 18）を渡すと、
AST 系は呼び出し元の 18 を使うことがあり、コードを作る方式は宣言の `5` を使う。
同じ名前に 2 種類以上の値を渡したときは、AST 系は結果の型の置き場を、コードを作る方式は使う場所の置き場を先に見る。

`DSL_JAVA_CODE` 系は、結果の型を文字列にした式の `$a + $b` も数の足し算になった。#305 までは文字列としてつないでいた
（数の 1 と 2 を渡すと空文字、`'1'` と `'2'` なら `12`）。AST 系・Rust と同じく、数として足した `3.0` になる。
結果の型が文字列で、式が数や真偽になるもの（`if($a > 1){1}else{0}` など）は、作れずに例外だったが、その文字列を返す。

実装は `org.unlaxer.tinyexpression.runtime.VariableValues`。2 つの生成器は、どちらもこれを呼ぶコードを書く。答えは
`src/test/resources/type-decisions/cases.tsv` の `#305` の行で、6 方式と Rust を同じ表で確かめる。

953 式（変数のある 9,653 行）での答えの変化。1 行ずつの一覧は
[`experiments/variable-values/changed-305.jsonl`](../experiments/variable-values/README.md)。

| 変化 | `JAVA_CODE` | `DSL_JAVA_CODE` |
|---|---:|---:|
| 値 → 値（AST 系と同じ） | 67 式・266 行 | 101 式・555 行 |
| 値 → 例外（AST 系と同じ） | 66 式・314 行 | 97 式・432 行 |
| 値 → 例外（AST 系と違う） | 48 式・182 行 | 58 式・283 行 |
| 値 → 値（AST 系と違う） | 1 式・2 行 | 21 式・34 行 |
| 失敗 → 値（AST 系と同じ） | 0 | 225 式・1220 行 |
| 失敗 → 値（AST 系と違う） | 0 | 104 式・152 行 |
| 合計 | 122 式・764 行 | 284 式・2676 行 |

（1 つの式が、渡した値によって 2 つ以上の行に入ることがある。）

「AST 系と違う」の「値 → 例外」は、ほとんどが上の表の「式の全体や枝が変数だけ」の行（`match` の場合の値も）で、残りは数の引数を取る `external` に真偽を
渡した行（AST 系は 0 とみなす）。「値 → 値」と「失敗 → 値」は、同じ名前に 2 種類以上の値を渡した行と、AST 系が例外にする行
（型を書いていない `match`、`sin($a > 0 ? $a : 0)` に文字列、渡し忘れた変数を数の関数に渡した式など）が多い。作れていた式で、
作れなくなったものはない。

### 型を仮定した場所

手掛かりがなく数とみなし、そのことで答えが変わりうる場所を、位置と文で返す。答えや例外は変えない。

| 場所 | 書き方 |
|---|---|
| Rust の CLI・C ABI・wasm の `check` | `{"ok":true,"notes":[{"span":[0,7],"message":"+ of unknown types adds numbers"}]}`。なければ、これまでどおり `{"ok":true}` |
| Rust のコード | `type_neutral::type_notes(source)` |
| Java のコード | `TypeNeutralReader.read(source)` の `notes()` |

| 文 | 例 | 直し方 |
|---|---|---|
| `+ of unknown types adds numbers` | `$a + $b` | つなぐなら、どれか 1 つに `as string` を付けるか、宣言する |
| `this match of unknown types gives a number` | `match{$c -> $a, default -> $b}` | 場合の値に型を書く |
| `a variable declared without a type is a number` | `var $x set $y;` | `var $x as string set $y;` |
| `this comparison of unknown types compares numbers` | `$a + $b == $d + $e` | 型を書く |
| `this if gives a string, read as a boolean` | `if($c){'x'}else{'y'} & true` | 枝の型か、使い方を直す |

`$a == $b`（値の種類で比べる）、`$a + 1`・`$a > $b`（演算子が数を求める）、単独の `$a`（値をそのまま返す）は、仮定がないので出ない。

### 決まりのコード

`HiddenRule`（Java・Rust）に、前の意味と決めたことを書いてある。前の決まりで読む道（Java の `TypeNeutralReader.retype`、Rust の
`type_neutral::parse_with_old_rules`）は比べるためのもので、6 つ全部を前に戻すと `ubnfc` と同じ木になることを試験している。

## エラー

書き方の誤りは、`ubnfc` と同じように場所を指す。型の誤りは、合わない式の場所と理由を言う
（Rust は `"stage":"type"`、終了コード 4。Java は `IllegalArgumentException`、`Parse failed at offset 4 (expected a number expression, found boolean): 1 + true`）。
よくある書き間違い 16 個で比べた。▲ が指す場所。

| 式と、`ubnfc` が指す場所 | `type-neutral` |
|---|---|
| `if($a > 1){1}▲` | 同じ |
| `1 +▲` | 同じ |
| `if($a >▲){1}else{0}` | 同じ |
| `$a + ▲* 2` | 同じ |
| `max(1, 2▲` | 同じ |
| `if($vip){$name + ▲}else{''}` | 同じ |
| `if($vip){$name + 'x' ▲* }else{''}` | `if($vip){$name + 'x' * ▲}else{''}`。足りないのは `*` の後ろなので、より正しい |
| `external greet($first + ' ' + ▲)` | 同じ |
| `if($a == $b.trim( )▲{1}else{0}` | 同じ |
| `if($a & ▲){1}else{0}` | 同じ |
| `$a == 'x' &▲` | 同じ |
| `match{$a == 1 -> 1▲}` | 同じ |
| `1 + ▲true` | 同じ場所。理由は「数の式がいるのに真偽の式がある」 |
| `toUpperCase(▲1)` | 同じ場所。理由は「文字列の式がいるのに数の式がある」 |
| `▲foo(1)` | 同じ場所。理由は「知らない関数」 |
| `if(1▲){2}else{3}` | `if(▲1){2}else{3}`。真偽でないのは `1` |

固定している試験は `rust/tinyexpression-rs/tests/type-neutral/errors.tsv`。

### 既定を切り替えたときの、エラーの文と補完の比較（#290）

テストで使っている 953 式、`tests/type-neutral/corpus.jsonl` の 7,102 式（でたらめな式・入れ替えた式・テストにある断られる文字列）、
上の 16 個を合わせた 7,139 式を、`ubnfc` と `type-neutral` の両方で読んで比べた。補完は、953 式の各語の頭（4,729 か所）で、
その前までを読ませた。**悪くなったのは、下の 4 式の TE コード（より一般的な TE020 になる）だけ**で、どれも位置はより先を指す。

| 比べたもの | 結果 |
|---|---|
| 両方が読む | 4,028 式。木も同じ（段 1） |
| `type-neutral` だけ読む | 239 式（`corpus.jsonl` で `"new":true` の印の式） |
| `type-neutral` だけ断る | 0 式 |
| 両方が書き方の誤りとする（Rust・playground） | 1,747 式。同じ位置 898、より先 849（`ubnfc` は頭だけ読めたところで諦めるため）。TE コードは 1,647 式が同じ、96 式がより具体的に（TE020 → TE002 60、→ TE004 31、→ TE011 4、TE002 → TE004 1）、4 式が TE020 に（下） |
| `ubnfc` は書き方の誤り、`type-neutral` は型の誤り | 1,116 式。型の誤りは「場所と理由」を言う（`expected a number expression, found boolean`、`unknown name b` など）。場所は 915 式が同じ、199 式がより前（合わない式の頭）、2 式がより先 |
| 両方が型の誤り | 9 式。同じ文 |
| Java の文（`P4PreferredAstMapper`） | 書き方の誤りは、どちらも `Parse failed: …`。型の誤りの 1,116 式は `Parse failed: …` から `Parse failed at offset N (理由): …` になる。計算機（`Calculator`）の例外の文は、どちらも `generated P4 grammar rejected formula: …` で変わらない |
| LSP の診断（`tools/tinyexpression-p4-lsp-vscode`） | 6,900 式で同じ。`type-neutral` だけ読む 239 式は、構文エラーを出さない（うち 2 式は、TE020 の代わりに、`match` の場合の値に関数の呼び出しを書いた TE025 を出す）。補完はカタログの語の前方一致なので、読み方に関係しない |
| playground の補完（`expected` で候補を絞る） | 4,729 か所のうち、同じ 2,402、候補が増える 536、絞らなくなる 6（型の誤りになるところ）、両方絞らない 1,785。**消える候補は 0** |

TE020 になる 4 式。

| 式 | `ubnfc` | `type-neutral` |
|---|---|---|
| `not number` | 4 文字目、TE002（`(` がいる） | 10 文字目、TE020。`not` を名前、`number` をメソッドの宣言の頭と読み、名前が足りないと言う |
| `periodStartInclusive:2018-05-01_00:00:00` | 0 文字目、TE002 | 20 文字目（`:`）、TE020 |
| `remitterAccountHolderKana:` | 0 文字目、TE002 | 25 文字目（`:`）、TE020 |
| `@annotation(niku='meat' , age = 63 , isDead=1==1)` | 45 文字目、TE004 | 49 文字目（終わり）、TE020。注釈は正しく、後ろの式がない |

直したこと:

- **期待される入力を語で並べる。** 型中立の文法は、関数名・`true`/`false`・`.trim` などのメソッド・`.in`・`as`・型の語を、
  字句の名前（`BARE_NAME`・`TRUTH`・`MEMBER`・`IN`・`AS`・`TYPE_WORD`・`RETURN_TYPE_WORD`・`CALLEE`）で返す。
  Rust の診断の `expected` では、これを `ubnfc` と同じ語に直す（`frontend::spell_neutral`）。`inDayTimeRange(` の中では
  曜日（`MONDAY` … `SUNDAY`）も並べる。playground は `expected` にある語だけを補完に出すので、直さないと関数・`true`・曜日の候補が
  消えていた。`farthestExpected` は、パーサーの言葉のまま。
  - 型で絞らないので、`1 + ` の後にも文字列の関数が並ぶ（候補が増える側）。
- **書きかけの語には続きを言う。** `ubnfc` は `sqrt` の後に `(`、`var` の後に `$` がいると言った。`type-neutral` は名前として読むので、
  型の誤り `unknown name sqrt` に、`(a function call is written sqrt(...))`、`var`・`variable`・`import` にも書き方を添える
  （Java の `TypeNeutralReader.unknownName`、Rust の `type_neutral::unknown_name`）。
- **LSP は、既定の入口が読む式を構文エラーにしない。** LSP の構文診断は、型つきの文法（Classic）のまま。Classic が断っても、
  既定の入口（`P4PreferredAstMapper`）が読めば、構文エラーを出さず、その木を使う。`-Dtinyexpression.p4.engine=ubnfc` なら前と同じ。
- **演算子の診断の共有表**（`catalog/fixtures/operator-diagnostics.json`）: `1&&2` などの 4 行は、`type-neutral` が 2 つ目の `&` を
  指す（`1 &` までは書き方として正しいので）。`$a&&$b` などほかの行と同じ指し方になる。wasm 用の位置を `wasmFailureCp` に書いた。
  TE023 の判定は変わらない。

比べ直す道具は [`experiments/type-neutral/errors-290/`](../experiments/type-neutral/errors-290/README.md)
（`tinyexpression check --p4-engine …`、playground の `parseDiagnostic`・補完の絞り方、Java の `P4PreferredAstMapper` と
LSP の `parseDocument` を、そのまま使う）。

## 確かめ方

- `rust/tinyexpression-rs/tests/type_neutral.rs` と Java の `TypeNeutralReaderTest` が、同じ式の束を読む。決まりを全部前に戻せば
  `ubnfc` と同じ木になることと、いまの決まりで木が変わる式が `changed-291.jsonl` の一覧とちょうど一致することを確かめる
  （一覧は `TYPE_NEUTRAL_WRITE=1 cargo test --test type_neutral` で作り直す）。
  - テストで使っている 953 式（`tests/java-diff/golden/formulas.jsonl`）。
  - `tests/type-neutral/corpus.jsonl` の約 7,100 式: いまの文法からでたらめに作った式、953 式の部分を入れ替えた式、
    テストにある断られる文字列。新しく読める式には `"new":true` の印がある。
- 全部（約 31,000 式）は [`experiments/type-neutral/run.sh`](../experiments/type-neutral/README.md) で作り直して比べる。
- 入れ子の深さも試験している。生成パーサーは木を組み立てる深さに上限があり、優先順位ごとに節を作る文法では、
  いま読める入れ子の 3 分の 1 で断っていた。文法を平らにしたので、Rust では同じくらいか、より深く読める
  （12 の形で測って、入れ子 56〜142 段まで → 113〜177 段まで。`trim(` だけを重ねた形はほぼ同じで、
  コンパイラの版によって数段前後する）。Java は呼び出し元のスタックの大きさで決まり、どちらの入口も数百段まで読める
  （既定のスタックで、括弧だけの入れ子は 1,400 段ほど → 600 段ほど）。

- 決まりの答えは、Java の `TypeDecisionsAllBackendsTest`（6 方式）と Rust の `tests/type_decisions.rs` が、同じ表
  （`src/test/resources/type-decisions/cases.tsv`）で確かめる。型を仮定した場所は `tests/type-neutral/notes.tsv`。
- 既定の入口で #284 の表が正しく答えることは、Java の `NewlyReadableAllBackendsTest`（6 方式）と Rust の
  `tests/default_engine.rs` が、同じ表（`src/test/resources/newly-readable/cases.tsv`）で確かめる。
  `JAVA_CODE` 系が断る 7 個と、その書き換えは `java-code-rejected.tsv`（#317）。

`ubnfc` を残している間は、文法を変えるときに `tinyexpression-p4.ubnf` と `tinyexpression-neutral.ubnf` の
両方を直す。片方だけでは、上の試験が落ちる。
