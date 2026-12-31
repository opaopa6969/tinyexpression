# 型を後から決める読み方（`type-neutral`）

P4 の式を読む入口。[#284](https://github.com/opaopa6969/tinyexpression/issues/284) の段 1
（[#289](https://github.com/opaopa6969/tinyexpression/issues/289)）で、もう 1 つの入口として入れ、
段 2（[#290](https://github.com/opaopa6969/tinyexpression/issues/290)）で**既定にした**。
前の既定の `ubnfc` は、戻すための入口として残してある（下の「前の入口に戻す」）。

| | `type-neutral`（既定、#290 から） | `ubnfc`（#290 までの既定） |
|---|---|---|
| 文法 | `tinyexpression-neutral.ubnf` | `tinyexpression-p4.ubnf` |
| 型の決め方 | 形だけを 1 回で読み、木ができた後に決める | 読みながら、数 → 真偽 → 文字列の順に試す |
| 返す木 | `ubnfc` が読める式では、同じ木（節・項目・値・位置） | – |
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
隠れていた決まりの直し（段 3、[#291](https://github.com/opaopa6969/tinyexpression/issues/291)）と型の表（段 4・5）を終え、
外す版を CHANGELOG で前もって知らせる。残している間は、文法を変えるときに `tinyexpression-p4.ubnf` と
`tinyexpression-neutral.ubnf` の両方を直す（片方だけでは、下の試験が落ちる）。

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

次の式は、いまの決まりをそのまま写しているので、どちらの入口も断る: 三項の結果を文字列として使う式
（`($vip ? 'a' : 'b') + 'c'`）、`.名前()` を 2 回続ける式（`$s.trim().toUpperCase()`）。

### 6 つの実行方式と Rust での答え

#284 の「読めない」式の表と、その仲間 14 個（`src/test/resources/newly-readable/cases.tsv`）を、既定の入口で計算した。
Java は `NewlyReadableAllBackendsTest`、Rust は `tests/default_engine.rs` が同じ表を読む。

| 実行方式 | 読む文法 | 表の 14 個 |
|---|---|---|
| `AST_EVALUATOR`・`P4_AST_EVALUATOR` | P4（既定の入口） | すべて正しく答える。`ubnfc` ではすべて断る |
| `DSL_JAVA_CODE`・`P4_DSL_JAVA_CODE` | P4（既定の入口）。その木から Java を作る | すべて正しく答える（[#300](https://github.com/opaopa6969/tinyexpression/issues/300) から）。`ubnfc` ではすべて断る |
| Rust（`eval-context`・木の評価・compile） | P4（既定の入口） | すべて正しく答える。`ubnfc` ではすべて断る |
| `JAVA_CODE`・`JAVA_CODE_LEGACY_ASTCREATOR` | 自分の文法（入口の選択は効かない） | 7 個を正しく答え、7 個は失敗する（#290 の前と同じ） |

この表の式では、どの方式も間違った答えは返さない。正しく答えるか、例外で断る。

`DSL_JAVA_CODE` 系は、#300 まで次の 2 つの理由で 10 個を断っていた。どちらも直した。

- 作る前に `JAVA_CODE` の文法でも読んでいた（コードブロックを取り出すため）。いまは P4 の木を 1 回だけ読み、
  コードブロックも Java のクラスもその木から作る。P4 が読めない式は `ParseException`、同じ名前を 2 回宣言した式は
  これまでどおり `CompileError` になる。
- 比較の中の、型の書いていない変数を、式の結果の型で読んでいた（真偽の式なら真偽）。いまは数の比較の両辺を、
  いつも数として読む。

`DSL_JAVA_CODE` 系と AST 系の答えが違うところは、まだ残っている（#300 の前から）。型の書いていない変数に、場所の型と違う種類の値を
渡したとき（`$x + 1` に `setObject` で入れた整数など）は、DSL 系は「渡されていない」とみなす。結果の型を object にした式の
裸の変数も、数や文字を渡すと null になる。NaN と `-0` の比較も違う。

## しくみ

1. `tinyexpression-neutral.ubnf` で読む。演算子のある式は、項と演算子を書いた順に並べた 1 つの節（`Infix`）になる。
   優先順位では分けない。
2. 式ごとに、数・文字列・真偽のどれになれるかを、字句・演算子・関数・枝から求める（下から上へ 1 回）。
3. 場所が型を求めていればその型、求めていなければ下の決まりで 1 つ選び、いまの木を 1 回で組み立てる。

3 までの結果は、`ubnfc` のパーサーが返す木と同じ。評価の根を選ぶ処理や、書いた型への投影は、`ubnfc` と同じコードが行う。

実装は Java が `org.unlaxer.tinyexpression.p4.neutral.TypeNeutralReader`、Rust が `rust/tinyexpression-rs/src/type_neutral.rs`。
同じ作りなので、片方を直したらもう片方も直す。生成物は `ubnfc` の文法と同じ手順（ubnfc）で作る
（`scripts/regenerate-ubnfc-parser.sh`、`rust/scripts/regenerate-ubnfc.sh`）。公開版の unlaxer（Classic）も、この文法から
パーサーを生成できる。ただし `classic` は退避路なので、その上の `type-neutral` は用意していない。

### 名前を付けた決まり（`HiddenRule`）

`ubnfc` の文法が「試す順番」で決めていたこと。段 1・段 2 では同じ結果になるように残した。直すのは
[#291](https://github.com/opaopa6969/tinyexpression/issues/291)。
「木が変わる式」は、その決まりを外すと、テストで使っている 953 式のうち何式の木が変わるか。

| 決まり | 意味 | 木が変わる式 |
|---|---|---:|
| `number-first` | どの型にもなれる式（変数・メソッドの呼び出し・`if`）は、数とみなす | 386 |
| `root-hint` | 式の全体が「型を書いた変数」だけのときは、書いた型の式に置き直す | 36 |
| `if-is-any` | `if` は、枝の中身の型に関係なく、どの型の式にもなれる | 15 |
| `ternary-is-number` | 括弧つきの三項は、枝の中身に関係なく、数の式 | 8 |
| `cond-eq-boolean` | 条件の中の、型のわからないものどうしの `==` は、真偽の比較 | 7 |
| `bare-comparison` | 枝・引数の中の、比較 1 つだけの式は、真偽の包みを省く（形だけ） | 5 |

`number-first` は、試験では 404（Rust）と 421（Java）になる。Rust は `root-hint` の投影が「数とみなした木」から始まるために
18 式が加わり、Java は投影の前の木で数えるために 35 式が加わる。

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
  - 型で絞らないので、`1 + ` の後にも文字列の関数が並ぶ（候補が増える側）。型に合うものだけに絞るのは、型の表（段 4）の後。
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

- `rust/tinyexpression-rs/tests/type_neutral.rs` と Java の `TypeNeutralReaderTest` が、同じ式の束を読む。
  - テストで使っている 953 式（`tests/java-diff/golden/formulas.jsonl`）。
  - `tests/type-neutral/corpus.jsonl` の約 7,100 式: いまの文法からでたらめに作った式、953 式の部分を入れ替えた式、
    テストにある断られる文字列。新しく読める式には `"new":true` の印がある。
- 全部（約 31,000 式）は [`experiments/type-neutral/run.sh`](../experiments/type-neutral/README.md) で作り直して比べる。
- 入れ子の深さも試験している。生成パーサーは木を組み立てる深さに上限があり、優先順位ごとに節を作る文法では、
  いま読める入れ子の 3 分の 1 で断っていた。文法を平らにしたので、Rust では同じくらいか、より深く読める
  （12 の形で測って、入れ子 56〜142 段まで → 113〜177 段まで。`trim(` だけを重ねた形はほぼ同じで、
  コンパイラの版によって数段前後する）。Java は呼び出し元のスタックの大きさで決まり、どちらの入口も数百段まで読める
  （既定のスタックで、括弧だけの入れ子は 1,400 段ほど → 600 段ほど）。

- 既定の入口で #284 の表が正しく答えることは、Java の `NewlyReadableAllBackendsTest`（6 方式）と Rust の
  `tests/default_engine.rs` が、同じ表（`src/test/resources/newly-readable/cases.tsv`）で確かめる。

`ubnfc` を残している間は、文法を変えるときに `tinyexpression-p4.ubnf` と `tinyexpression-neutral.ubnf` の
両方を直す。片方だけでは、上の試験が落ちる。
