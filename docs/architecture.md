# TinyExpression Architecture

[日本語版](architecture-ja.md)

## Overview

TinyExpression is a **hybrid architecture** — a hand-written legacy parser stack coexists with an auto-generated P4 DSL parser stack. Both stacks feed into one of 6 execution backends.

Verified baseline as of 2026-04-24:

- `tinyexpression` `1.4.15`
- `unlaxer-common` `3.0.2`
- `unlaxer-dsl` `3.0.2`

```mermaid
flowchart TD
    F[Formula text]
    Legacy["Legacy Parser (unlaxer-common combinators)"]
    LPT[ParseTree]
    AST[AST]
    Back1["JAVA_CODE / JAVA_CODE_LEGACY / AST_EVALUATOR / DSL_JAVA_CODE"]
    P4["P4 Parser (UBNF-generated, type-safe)"]
    P4PT[P4 ParseTree]
    P4AST["P4 AST (sealed interface)"]
    Back2[P4_AST_EVALUATOR / P4_DSL_JAVA_CODE]

    F --> Legacy --> LPT --> AST --> Back1
    F --> P4 --> P4PT --> P4AST --> Back2
```

---

## Parser Layer

### Legacy Parser (unlaxer-common)

The legacy parser is a hand-written **parser combinator** stack built on `unlaxer-common`.

Key interfaces:

| Interface / Class | Role |
|-------------------|------|
| `org.unlaxer.parser.Parser` | Root parser interface |
| `org.unlaxer.parser.combinator.*` | Combinator primitives from `unlaxer-common` (`Chain`, `Choice`, `ZeroOrMore`, etc.) |
| `org.unlaxer.parser.AbstractParser` | Base class for concrete parsers |
| `org.unlaxer.tinyexpression.parser.*` | TinyExpression-specific parser implementations |

Parse results are `ParseTree` nodes (token trees). The legacy stack covers **all** language features.

### P4 Parser (UBNF-generated)

The P4 parser is generated from `tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-p4.ubnf`,
with `docs/ubnf/tinyexpression-p4-complete.ubnf` kept as a snapshot, using `unlaxer-dsl 3.0.2`.

Generated artifacts:

| Artifact | Role |
|----------|------|
| `TinyExpressionP4Parsers` | Entry-point generated parser |
| P4 AST (sealed interface hierarchy) | Type-safe AST nodes |
| `TinyExpressionP4Mapper` | ParseTree → P4 AST mapper |
| `P4PreferredAstMapper` | hand-written facade for preferred-root selection and compat parse |
| `P4TypedAstEvaluator` | Type-safe AST evaluator (PRIMARY) |

The P4 stack provides type-safe `instanceof`-based dispatch — no regex fallback in LSP/DAP.

Typed variable references retain their captured `VariableRefExpr.type` metadata. For
expression-only frontend inputs, Java and Rust use that AST metadata after the ordinary permissive
parse to reselect the `number`/`float`, `string`, `boolean`, or `object` result family. Full Formula
documents retain their outer declarations, imports, methods, and source coordinates while the
result expression subtree is reselected to the hinted family. The `as` keyword is optional and capitalized hints are
accepted. Unhinted references remain number-first, and unhinted direct matches are resolved in
Number → String → Boolean order. A match whose direct case/default values contain explicit hints
from different families is rejected as a type error instead of being misclassified as a Number
AST; object-result matches are rejected because the grammar has no object match family.
Strict-match diagnostics consume the immutable `P4SourceText` owned by the parse result. Their
spans are code-point half-open intervals; the LSP adapter converts them to UTF-16 positions only at
the protocol boundary. The legacy validator overload without `P4SourceText` remains source
compatible, but can only report the whole formula when an exact node span is unavailable.
The current grammar covers CodeBlock, boolean equality, string dot methods, slice variants,
`isPresent(...)`, `inTimeRange(...)`, `inDayTimeRange(...)`, typed `if/ternary`, and strict `match` typing.

---

## AST Layer

The legacy stack has no separate AST node types: `OperatorOperandTreeCreator` reduces the parse result
(`Token` tree) to an operator/operand `Token` tree.

The P4 stack emits **sealed interface records**:

```java
sealed interface TinyExpressionNode permits IfExpr, MatchExpr, BinaryExpr, ... {}
record IfExpr(TinyExpressionNode condition, TinyExpressionNode then, TinyExpressionNode else_) implements TinyExpressionNode {}
```

This enables exhaustive `switch` expressions and eliminates runtime cast errors.

---

## 6 Execution Backends

| Backend | Class | Strategy |
|---------|-------|----------|
| `JAVA_CODE` | `JavaCodeCalculatorV3` | Parse → generate Java source → `javac` → load → invoke |
| `JAVA_CODE_LEGACY_ASTCREATOR` | `LegacyAstCreatorJavaCodeCalculator` | Same as above with pre-refactor AST creator (frozen) |
| `AST_EVALUATOR` | `AstEvaluatorCalculator` | P4 parse → generated AST → typed tree-walking interpreter |
| `DSL_JAVA_CODE` | `DslJavaCodeCalculator` | P4 parse → generated AST → typed Java emitter |
| `P4_AST_EVALUATOR` | `P4AstEvaluatorCalculator` | P4 parse → P4 AST → `P4TypedAstEvaluator` (PRIMARY) |
| `P4_DSL_JAVA_CODE` | `P4DslJavaCodeCalculator` | P4 parse → P4 AST → DSL Java emitter |

### Generated-only failure boundary

`AST_EVALUATOR`, `P4_AST_EVALUATOR`, `DSL_JAVA_CODE`, and
`P4_DSL_JAVA_CODE` do not switch to handwritten evaluators or emitters. A P4
grammar/mapping gap is reported as an explicit parse or unsupported-operation error.

### Backend Registration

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
concrete Calculator instance
```

---

## Type System

`ExpressionTypes` enum maps formula types to Java types:

```
_byte → _short → _int → _long → _float → _double
                                  ↑
                             number (alias)
```

Type promotion rules follow Java widening conversion. `SpecifiedExpressionTypes` carries both the formula evaluation type and the result type through the pipeline.

See [decisions/ADR-002-type-promotion.md](decisions/ADR-002-type-promotion.md) for the promotion rule rationale.

---

## In-Memory Compiler

The `JAVA_CODE` family backends use an in-memory Java compiler pipeline:

```
Java source string
    │
    ▼
javax.tools.JavaCompiler (in-process)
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

Key classes:

- `org.unlaxer.tinyexpression.compiler.MemoryClassLoader`
- `org.unlaxer.tinyexpression.compiler.MemoryJavaFileManager`
- `org.unlaxer.tinyexpression.compiler.CompileContext`

`CompileContext` also hardens dynamic `javac` classpath resolution so surefire and module-separated runs
can still resolve `CalculationContext` and `TokenBaseCalculator`.

---

## Multi-Formula Execution Pipeline

```mermaid
flowchart TD
    Files["FormulaInfo files (per tenant)"]
    Parser["FormulaInfoParser → List&lt;FormulaInfo&gt;"]
    Reg["CalculatorCreatorRegistry → List&lt;Calculator&gt;"]
    Cache["FileBaseTinyExpressionInstancesCache (cached per TenantID)"]
    Exec["<b>TinyExpressionsExecutor</b><br/>- sort by Calculator.dependsOnByNestLevel()<br/>- filter by Predicate&lt;Calculator&gt;<br/>- execute in order → ResultConsumer.accept(...)"]

    Files --> Parser --> Reg --> Cache --> Exec
```

---

## LSP / DAP Integration

The P4 LSP server (`tools/tinyexpression-p4-lsp-vscode`) connects to the P4 stack:

```mermaid
flowchart TD
    Edit[.tinyexp file edit]
    LSP["<b>TinyExpressionP4LanguageServerExt (LSP)</b><br/>- diagnostics via ParseFailureDiagnostics + strict match typing (TE025)<br/>- semantic tokens via P4 AST instanceof<br/>- completion / hover via P4 AST node type and preferred root"]
    Debug[.tinyexp debug F5]
    DAP["<b>TinyExpressionP4DebugAdapterExt (DAP)</b><br/>- runs all 6 backends<br/>- exposes _tinyP4ParserUsed / _tinyP4ParserExact / _tinyP4ParserProbeMode<br/>&nbsp;&nbsp;_tinyP4AstNodeType / _tinyP4AstNodePath / parity.*"]

    Edit --> LSP
    Debug --> DAP
```

External IDE repository: [tinyexpression-group/tinyexpression-ide](https://github.com/tinyexpression-group/tinyexpression-ide)

---

## Related Documents

- [backends.md](backends.md) — backend comparison table and generated-only boundary
- [language-guide.md](language-guide.md) — language specification
- [TINYEXPRESSION-P4-UPGRADE-FOLLOWUP-ISSUE-2026-04-24.md](TINYEXPRESSION-P4-UPGRADE-FOLLOWUP-ISSUE-2026-04-24.md) — remaining work after the latest UBNF upgrade
- [TINYEXPRESSION-UNLAXERDSL-HANDBOOK.md](TINYEXPRESSION-UNLAXERDSL-HANDBOOK.md) — operational guide for regeneration and verification
- [decisions/ADR-001-p4-primary.md](decisions/ADR-001-p4-primary.md) — P4 promotion rationale
- [decisions/ADR-002-type-promotion.md](decisions/ADR-002-type-promotion.md) — type promotion rules
- [decisions/ADR-003-java-codeblock-safety.md](decisions/ADR-003-java-codeblock-safety.md) — Java code block security model
