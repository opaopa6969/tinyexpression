# TinyExpression アーキテクチャ

[English version](architecture.md)

## 概要

TinyExpression は **ハイブリッドアーキテクチャ** を採用しています。手書きのレガシーパーサースタックと、自動生成された P4 DSL パーサースタックが共存し、6 つの実行バックエンドのいずれかに接続します。

2026-04-24 時点の確認済みベースライン:

- `tinyexpression` `1.4.15`
- `unlaxer-common` `3.0.2`
- `unlaxer-dsl` `3.0.2`

```mermaid
flowchart TD
    F[式テキスト]
    Legacy["レガシーパーサー (unlaxer-common コンビネータ)"]
    LPT[ParseTree]
    AST[AST]
    Back1["JAVA_CODE / JAVA_CODE_LEGACY / AST_EVALUATOR / DSL_JAVA_CODE"]
    P4["P4 パーサー (UBNF 生成、型安全)"]
    P4PT[P4 ParseTree]
    P4AST["P4 AST (sealed interface)"]
    Back2[P4_AST_EVALUATOR / P4_DSL_JAVA_CODE]

    F --> Legacy --> LPT --> AST --> Back1
    F --> P4 --> P4PT --> P4AST --> Back2
```

---

## パーサー層

### レガシーパーサー（unlaxer-common）

レガシーパーサーは `unlaxer-common` を基盤とした**パーサーコンビネータ**スタックです。

主要インタフェース:

| インタフェース / クラス | 役割 |
|-----------------------|------|
| `org.unlaxer.parser.Parser` | パーサーのルートインタフェース |
| `org.unlaxer.parser.combinator.*` | `unlaxer-common` のコンビネータプリミティブ（`Chain`, `Choice`, `ZeroOrMore` 等） |
| `org.unlaxer.parser.AbstractParser` | 具象パーサーの基底クラス |
| `org.unlaxer.tinyexpression.parser.*` | TinyExpression 固有のパーサー群 |

パース結果はトークンツリー（`ParseTree`）ノードです。レガシースタックは**全言語機能**をカバーします。

### P4 パーサー（UBNF 生成）

P4 パーサーは `tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-p4.ubnf` をビルド入力、
`docs/ubnf/tinyexpression-p4-complete.ubnf` をスナップショットとして `unlaxer-dsl 3.0.2` から生成されます。

生成成果物:

| 成果物 | 役割 |
|--------|------|
| `TinyExpressionP4Parsers` | エントリーポイントとなる生成パーサー |
| P4 AST（sealed interface 階層） | 型安全な AST ノード |
| `TinyExpressionP4Mapper` | ParseTree → P4 AST マッパー |
| `P4PreferredAstMapper` | preferred root 選択と compat parse をまとめる手書き facade |
| `P4TypedAstEvaluator` | 型安全 AST エバリュエータ（PRIMARY） |

P4 スタックは `instanceof` ベースのディスパッチを提供します。LSP/DAP での正規表現フォールバックはありません。

型hint付き変数参照は、通常の寛容なパース後にcapture済みの `VariableRefExpr.type` をJava/Rustが読み、`number`/`float`、`string`、`boolean`、`object` の結果familyを再選択します。完全なFormula文書でも外側の宣言・import・methodとsource座標を保持したまま、結果expression subtreeをhint指定のfamilyへ再選択します。`as` は省略可能で、hintの先頭大文字表記も受理します。hintなしの変数参照はnumber-firstとし、hintなしのdirect matchも Number → String → Boolean の順で決定します。directなcase/defaultの明示hintが単一familyに揃わないmatchは型エラーとして拒否し、object-result matchも対応するmatch familyがないため型エラーにします。
strict match診断はparse結果が所有する不変な `P4SourceText` を利用します。spanはcode-point基準の半開区間とし、LSP境界でのみUTF-16 positionへ変換します。`P4SourceText` を受け取らない旧validator overloadはsource互換のため残しますが、正確なnode spanを取得できない場合はFormula全体を報告します。
現行文法では CodeBlock、boolean equality、string dot method、slice、`isPresent(...)`、
`inTimeRange(...)`、`inDayTimeRange(...)`、typed `if/ternary`、strict `match` typing を扱います。

---

## AST 層

レガシースタックは専用の AST ノード型を持たず、`OperatorOperandTreeCreator` がパース結果（`Token` の木）を
演算子・被演算子の `Token` の木に組み替えます。

P4 スタックは **sealed interface レコード** を出力します:

```java
sealed interface TinyExpressionNode permits IfExpr, MatchExpr, BinaryExpr, ... {}
record IfExpr(TinyExpressionNode condition, TinyExpressionNode then, TinyExpressionNode else_)
    implements TinyExpressionNode {}
```

これにより網羅的な `switch` 式が利用可能になり、実行時キャストエラーが排除されます。

---

## 6 つの実行バックエンド

| バックエンド | クラス | 戦略 |
|------------|-------|------|
| `JAVA_CODE` | `JavaCodeCalculatorV3` | パース → Java ソース生成 → `javac` → ロード → 呼び出し |
| `JAVA_CODE_LEGACY_ASTCREATOR` | `LegacyAstCreatorJavaCodeCalculator` | 上記と同様だがリファクタ前 AST クリエイターを使用（凍結） |
| `AST_EVALUATOR` | `AstEvaluatorCalculator` | P4 パース → 生成 AST → 型付きツリーウォーキング評価 |
| `DSL_JAVA_CODE` | `DslJavaCodeCalculator` | P4 パース → 生成 AST → 型付き Java エミッタ |
| `P4_AST_EVALUATOR` | `P4AstEvaluatorCalculator` | P4 パース → P4 AST → `P4TypedAstEvaluator`（PRIMARY） |
| `P4_DSL_JAVA_CODE` | `P4DslJavaCodeCalculator` | P4 パース → P4 AST → DSL Java エミッタ |

### generated-only の失敗境界

`AST_EVALUATOR`、`P4_AST_EVALUATOR`、`DSL_JAVA_CODE`、
`P4_DSL_JAVA_CODE` は手書き評価器・エミッタへ切り替えません。P4 文法や
マッピングの未対応箇所は、パースエラーまたは unsupported-operation として明示します。

### バックエンド登録

```
ExecutionBackend enum
    │
    ▼
CalculatorCreatorRegistry.forBackend(ExecutionBackend)
    │
    ▼
CalculatorCreator.create(FormulaInfo, ...)
    │
    ▼
具象 Calculator インスタンス
```

---

## 型システム

`ExpressionTypes` enum が式の型と Java の型を対応付けます:

```
_byte → _short → _int → _long → _float → _double
                                   ↑
                              number（エイリアス）
```

型昇格ルールは Java の拡大変換に従います。`SpecifiedExpressionTypes` が式評価型と結果型の両方をパイプライン全体に伝搬します。

型昇格ルールの根拠については [decisions/ADR-002-type-promotion.md](decisions/ADR-002-type-promotion.md) を参照。

---

## インメモリコンパイラ

`JAVA_CODE` 系バックエンドはインメモリ Java コンパイラパイプラインを使用します:

```
Java ソース文字列
    │
    ▼
javax.tools.JavaCompiler（プロセス内）
    │
    ▼
MemoryJavaFileManager → ByteArrayJavaFileObject
    │
    ▼
MemoryClassLoader → Class<Calculator>
    │
    ▼
Calculator.apply(CalculationContext)
```

主要クラス:

- `org.unlaxer.tinyexpression.compiler.MemoryClassLoader`
- `org.unlaxer.tinyexpression.compiler.MemoryJavaFileManager`
- `org.unlaxer.tinyexpression.compiler.CompileContext`

`CompileContext` は surefire 実行や module 分離下でも動的 `javac` が
`CalculationContext` / `TokenBaseCalculator` を見失わないよう classpath を補強します。

---

## 複数式実行パイプライン

```mermaid
flowchart TD
    Files["FormulaInfo ファイル（テナントごと）"]
    Parser["FormulaInfoParser → List&lt;FormulaInfo&gt;"]
    Reg["CalculatorCreatorRegistry → List&lt;Calculator&gt;"]
    Cache["FileBaseTinyExpressionInstancesCache（TenantID ごとにキャッシュ）"]
    Exec["<b>TinyExpressionsExecutor</b><br/>- Calculator.dependsOnByNestLevel() でソート<br/>- Predicate&lt;Calculator&gt; でフィルタ<br/>- 順序通りに実行 → ResultConsumer.accept(...)"]

    Files --> Parser --> Reg --> Cache --> Exec
```

---

## LSP / DAP 統合

P4 LSP サーバー（`tools/tinyexpression-p4-lsp-vscode`）は P4 スタックに接続します:

```mermaid
flowchart TD
    Edit[.tinyexp ファイル編集]
    LSP["<b>TinyExpressionP4LanguageServerExt（LSP）</b><br/>- ParseFailureDiagnostics + strict match typing（TE025）による診断<br/>- P4 AST instanceof によるセマンティックトークン<br/>- P4 AST ノード型 / preferred root による補完 / ホバー"]
    Debug[.tinyexp デバッグ F5]
    DAP["<b>TinyExpressionP4DebugAdapterExt（DAP）</b><br/>- 全 6 バックエンドを実行<br/>- _tinyP4ParserUsed / _tinyP4ParserExact / _tinyP4ParserProbeMode<br/>&nbsp;&nbsp;_tinyP4AstNodeType / _tinyP4AstNodePath / parity.* を公開"]

    Edit --> LSP
    Debug --> DAP
```

外部 IDE リポジトリ: [tinyexpression-group/tinyexpression-ide](https://github.com/tinyexpression-group/tinyexpression-ide)

---

## 関連ドキュメント

- [backends.md](backends.md) — バックエンド比較表と generated-only 境界
- [language-guide.md](language-guide.md) — 言語仕様
- [TINYEXPRESSION-P4-UPGRADE-FOLLOWUP-ISSUE-2026-04-24.md](TINYEXPRESSION-P4-UPGRADE-FOLLOWUP-ISSUE-2026-04-24.md) — 最新 UBNF 適用後の残課題
- [TINYEXPRESSION-UNLAXERDSL-HANDBOOK.md](TINYEXPRESSION-UNLAXERDSL-HANDBOOK.md) — 実装・再生成・検証の運用手順
- [decisions/ADR-001-p4-primary.md](decisions/ADR-001-p4-primary.md) — P4 PRIMARY 化の経緯
- [decisions/ADR-002-type-promotion.md](decisions/ADR-002-type-promotion.md) — 型昇格ルール
- [decisions/ADR-003-java-codeblock-safety.md](decisions/ADR-003-java-codeblock-safety.md) — Java コードブロックのセキュリティモデル
