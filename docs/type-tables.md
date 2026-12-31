# 型の表（利用者の型・変数・関数を渡す）

言語が持つ型は `number`・`string`・`boolean`・`object` の 4 つです。**型の表**を渡すと、文法も言語の実装も直さずに、
自分の型・変数・関数を式で使えます（[#292](https://github.com/opaopa6969/tinyexpression/issues/292)、
[#284](https://github.com/opaopa6969/tinyexpression/issues/284) の段 4）。Java と Rust が同じ表を読み、同じ答えを返します。

```json
{
  "types": {
    "Rank": {"candidates": ["gold", "silver", "bronze"]},
    "Yen": {"number": {"min": 0}},
    "Item": {"record": {"name": "string", "price": "Yen", "count": "number"}},
    "Order": {"record": {"rank": "Rank", "total": "Yen", "first": "Item", "paid": "boolean"}}
  },
  "variables": {"order": "Order", "rank": "Rank"},
  "functions": {
    "discount": {"args": ["Yen", "Rank"], "returns": "Yen", "class": "shop.Price", "method": "discount"}
  }
}
```

この表があれば、次の式が書けます。

```
$order.total * 2
$order.first.price * $order.first.count
$order.rank == gold
$order.rank.in(gold, silver)
match{$rank == gold -> 3, $rank == silver -> 2, $rank == bronze -> 1}
discount($order.total, $order.rank)
var $r as Rank set bronze; $r == gold
call price($order) Yen price($o as Order){ $o.total }
external returning as Rank shop.Price#classify($order.total) == gold
```

書き間違いは、**計算する前に**場所つきでわかります。

| 式 | 知らせ |
|---|---|
| `$order.rank == gald` | 15〜19: `Rank has no candidate gald (candidates: gold, silver, bronze)` |
| `$order.totl + 1` | 6〜11: `Order has no field totl (fields: rank, total, first, paid)` |
| `$x as Lank` | 6〜10: `unknown type Lank (types of the table: …)` |
| `match{$rank == gold -> 3, $rank == silver -> 2}` | 0〜47: `this match has no case for bronze of Rank` |
| `discount(-1, silver)` | 9〜11: `-1 is not in the range of Yen (0 or more)` |
| `$rank == 'gold'` | 9〜15: `expected Rank, found string` |

## 表の形

`types`・`variables`・`functions` は、どれも省けます。知らないキーと、同じ名前の 2 度書きは断ります。

### 型は 3 種類

型は**データの形だけ**です。継承もメソッドもありません。「どれか 1 つ」と「並び」は段 5
（[#293](https://github.com/opaopa6969/tinyexpression/issues/293)）で扱います。

| 書き方 | 意味 | 渡す値 | 言語の型としては |
|---|---|---|---|
| `{"candidates": ["gold", …]}` | 名前の付いた候補のどれか | 候補の名前の文字列 | `string` |
| `{"number": {"min": 0, "max": 9}}` | 範囲つきの数。両端を含む。片方だけでも、両方なくてもよい | 数 | `number` |
| `{"record": {"項目": "型", …}}` | 項目の組 | Java は `Map<String, ?>`、Rust は `type_table::record` | `object` |

- 項目の型には、表の型と、言語の `number`・`string`・`boolean`・`object` が書けます。
- **項目の組は、自分自身を含められません**（`A > B > A` も）。組の中の組は 64 段までです。型をたどる処理は部品へ降りるだけなので、必ず止まります。
- 名前は英字・数字・`_` で、数字では始まりません。言語が別の意味で読む名前は使えません。
  - 型: `number`・`string`・`Object` などの型の語で始まる名前（`$x as numberfoo` を、いまの文法は `$x as number` と `foo` に分けて読むため）
  - 候補: `default`・`if`・`else`・`match`・`external`・`call`・`internal` と、`true`・`false` で始まる名前
  - 項目: `in`（`.in(…)` のため）
  - 関数: 上の予約語と、組み込みの関数の名前

### 変数

`variables` に書いた変数は、**使う場所ごとに `as 型` を書いた**のと同じになります。式の中の宣言（`var $rank …`）とメソッドの引数は、
表の変数を隠します。`var $rank set gold;` のように型を書かない宣言は、表の型を使います。

表にない変数も、これまでどおり使えます。ただし型がわからないので、項目は読めず、候補の名前とも比べられません
（`$x as Rank == gold` と書けば比べられます）。

### 関数

`functions` の関数は、`external` の呼び出しの短い書き方です。`discount(100, silver)` は
`external returning as number shop.Price#discount(100, 'silver')` と同じに計算し、そのうえで引数の数と型を先に調べます。
`method` を省くと、関数と同じ名前になります。

- Java: `class` のインスタンスを、`external` と同じく文脈に入れます（`context.set(new Price())`）。メソッドの最初の引数は
  `CalculationContext` です。項目の組の引数は、`Object` で受けます。
- Rust: `ExternalHost::invoke` が、クラスとメソッドの名前で受けます。

## 渡し方

| 場所 | 書き方 |
|---|---|
| FormulaInfo のブロック（Java・Rust） | `typeTable:` に JSON を書く。何行でもよい |
| Java のコード | `CalculatorCreatorRegistry.forBackend(backend, TypeTable.parse(json))`、または `TypeTable.with(table, () -> …)` の中で計算機を作る |
| Java で検査だけ | `table.check(formula)` が、場所と文を返す |
| Rust のコード | `TypeTable::from_json(json)` と `Program::with_types(source, options, &table)`。FormulaInfo は `LoaderOptions::type_table` |
| Rust で検査だけ | `parse_with_types(source, &table)` |
| Rust の CLI | `tinyexpression check --types TABLE.json FILE`（`parse`・`load`・`run` も同じ） |
| 要求 JSON（`eval-context`・`run-context`、C ABI、wasm、Java の `EvalContextService`） | `"typeTable": {…}` |

FormulaInfo のブロックの `typeTable:` は、Java の `TypeTable.with`・Rust の `LoaderOptions::type_table`・要求の `typeTable` より優先します。

```
calculatorName:orderTotal
executionBackend:AST_EVALUATOR
typeTable:{
  "types": {"Order": {"record": {"total": "number"}}},
  "variables": {"order": "Order"}
}
formula:
$order.total * 2
---END_OF_PART---
```

項目の組の値の渡し方。

```java
context.setObject("order", Map.of("rank", "gold", "total", 200f, "paid", true));
```

```rust
context.set_object("order", type_table::record(Record::from([
    ("rank".to_owned(), Value::String("gold".to_owned())),
    ("total".to_owned(), Value::Number(200.0)),
])));
```

```json
{"name": "order", "type": "record", "value": {"rank": "gold", "total": 200, "first": {"price": 30}}}
```

要求 JSON の項目は、文字列・数（`float`）・真偽・項目の組で、`null` は渡していないのと同じです。

### 使える実行方式

| 実行方式 | 型の表 |
|---|---|
| `AST_EVALUATOR`・`P4_AST_EVALUATOR`・`DSL_JAVA_CODE`・`P4_DSL_JAVA_CODE` | 使える |
| Rust（木の評価・compile） | 使える |
| `JAVA_CODE`・`JAVA_CODE_LEGACY_ASTCREATOR` | 自分の文法で読むので使えない。表を渡すと `UnsupportedOperationException` |
| 前の入口（`p4Engine:ubnfc`・`classic`） | 使えない。表を渡すと断る |
| Rust の AOT（`tinyexpression-aot`） | 使えない。計算の前の値の検査を、作るコードにまだ入れていないため、断る |

エディタ（LSP）と playground は、まだ表を読みません。表を使う式の書き方は、そこでは構文エラーに見えます。検査には
`tinyexpression check --types` か `TypeTable.check` を使ってください。

FormulaInfo の `executionBackend` を省くと、Java は `JAVA_CODE` になります。`typeTable` を書くブロックには、使える方式を書いてください。

## 決まり

### 範囲つきの数

**外から来る値と、式に書いた数だけを調べ、計算した値は調べません。** 範囲つきの数は、計算するとただの数になります
（`$order.total - 500` の型は `number`）。

| 値 | いつ | どうなる |
|---|---|---|
| 式に書いた数を、範囲つきの数の場所に置いた（`discount(-1, …)`、`var $y as Yen set -5;`、`$rate == 2`） | 計算の前 | 場所つきで断る |
| 渡した変数・項目が範囲の外（NaN も） | 計算を始めるとき | `CalculationException`: `$order.total is not in the range of Yen (0 or more): -5.0` |
| 計算した値（`var $y as Yen set $a - $b;`、メソッドの戻り値） | – | そのまま使う。丸めも、端への寄せもしない |
| 関数・`external` が返した値 | – | そのまま使う |

丸めたり端に寄せたりしないのは、間違った値から、それらしい答えが出てしまうからです。計算した値を調べないのは、途中の値が
一時的に範囲を出る式（`$a - $b + $c`）まで断ることになるからです。

候補と項目も同じで、式が読む変数・項目の値は、計算を始めるときに表と照らします。合わなければ `CalculationException` です。

- 項目の組のはずの変数・項目に、ほかの値を渡したときも断ります（`$order.first is not a record: 5`）。
- 調べるのは**式が読むものだけ**です。`$order.total` だけを読む式は、`rank` の値が違っても計算します。`isVip($order)` のように
  組をそのまま渡す式は、中の項目を全部調べます。
- 渡していない変数・項目は、ここでは断りません。これまでの「渡し忘れ」と同じ扱いで、`isPresent($order.first)` で確かめられます。

### 候補

- 候補の名前は、**型がわかる場所にだけ**書けます: 型のわかる相手との `==`・`!=`、`.in(…)`、関数とメソッドの引数、型を書いた宣言、
  メソッドの戻り値、相手の枝の型がわかる `if`・三項・`match` の枝。ほかでは「何の候補かわからない」と断ります。
- 候補は文字列として使えます（`'rank: ' + $order.rank`、`toUpperCase($rank)`）。逆に、文字列は候補になりません
  （`$rank == 'gold'` は断る）。書き間違いを見つけられなくなるためです。
- 違う型の候補どうしは、同じ名前でも比べられません。大小もありません。

### `default` のない `match`

どの場合も、**同じ 1 つの変数（か項目）を候補と比べる**（`$rank == gold`、`$rank.in(gold, silver)`）なら、`default` を省けます。
すべての候補が書いてあるかを調べ、足りない候補を知らせます。`default` を書けば、これまでの `match` と同じで、書き漏れは調べません。

渡し忘れや、関数が返した候補の外の値で、どの場合にも合わなかったときは `CalculationException`
（`no case of the match fits: …`）になります。最後の場合の値を黙って返すことはありません。

### 項目

- `$order.first.price` のように、**変数から続けて**読みます。`if` や関数の結果からは読めません。関数の結果は、いったん変数に入れます
  （`var $o as Order set find(7); $o.total`）。`DSL_JAVA_CODE` 系は、宣言した変数を読むたびに宣言の値を計算し直すので（表と関係なく、
  前からの動き）、項目を 2 つ読むと関数を 2 回呼びます。呼ぶたびに結果が変わる関数や、呼ぶこと自体に意味がある関数では、
  `AST_EVALUATOR` 系か Rust を使ってください。
- 項目の組は、変数・引数・関数の間で受け渡しできます。比べる・足す・`if` で選ぶ・メソッドから返すことはできません（断ります）。
- 括弧の付く `.名前(…)` は、これまでどおり文字列のメソッドです。項目の名前が `trim` でも、`$o.trim` は項目、`$o.trim()` はメソッドです。

### 言語の型どうしは、これまでどおり

表の型がかかわるところだけを厳しく調べます。`number`・`string`・`boolean`・`object` どうしの食い違いは、表がないときと同じに扱うので、
表を渡して読めなくなる式はありません。表の変数・関数を使わない式の木は、表を渡しても変わりません（テストで使っている 953 式と、
でたらめな式など約 7,100 式で確かめています）。

表の関数の引数だけは、言語の型でも食い違いを断ります（`number` の引数に文字列を書いたときなど）。

## しくみ

文法（`tinyexpression-neutral.ubnf`）に足したのは、`.項目`・利用者の型の名前・`default` の省略だけです。型を足しても、文法も
評価器も変わりません。

1. 型を気にしない木を読む（[type-neutral-reading.md](type-neutral-reading.md)）。
2. 表と照らしながら、木を 1 回たどって、**言語がもともと持っている形に書き換える**。

   | 書いたもの | 書き換えた後 |
   |---|---|
   | `$order.total` | 変数 `order/total` に `as number` |
   | `gold` | 文字列 `'gold'` |
   | `$x as Rank` | `$x as string` |
   | `discount(…)` | `external returning as number shop.Price#discount(…)` |
   | `default` のない `match` | 必ず失敗する `default` を足す |

3. 型を決める側と評価器は、そのまま使う。

評価器に足したのは、**変数を引くところで、`/` のある名前なら項目へ降りる**ことだけです。`/` は変数の名前にもクラスの名前にも使えないので、
文脈に入れたほかの値とは混ざりません。
Java は `RecordFields`（`AbstractCalculationContext` が使う）、Rust は `type_table::field`（`Scope` が使う）。自分で
`CalculationContext` を実装しているときは、`getNumber("order/total")` などで `RecordFields.read` を呼んでください。

実装は Java が `org.unlaxer.tinyexpression.types.TypeTable` と `p4.neutral.TypeTableApplier`、Rust が `src/type_table.rs` と
`src/type_table/apply.rs`。同じ作りなので、片方を直したらもう片方も直します。

表を渡さなければ、足した書き方は**いままでと同じ位置の書き方の誤り**になります。

## 確かめ方

Java と Rust が、同じ表（`src/test/resources/type-table/`）を読みます。

| ファイル | 中身 |
|---|---|
| `table.json` | 型の表 |
| `cases.tsv` | 式と答え。Java の 4 方式と、Rust の木の評価・compile |
| `errors.tsv` | 断る式と、その場所・文 |
| `wrong-tables.tsv` | 読めない表と、その理由 |

試験は Java が `TypeTableTest`・`TypeTableAllBackendsTest`、Rust が `tests/type_table.rs`。要求 JSON の応答が Java と Rust で
同じことは、`eval-context-contract/` の `types-…` の行で確かめます。
