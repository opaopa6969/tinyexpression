# TinyExpression

[日本語](README.md) | English

[![Maven Central](https://maven-badges.herokuapp.com/maven-central/org.unlaxer/tinyExpression/badge.svg)](https://central.sonatype.com/artifact/org.unlaxer/tinyExpression)

A Java-embedded expression engine (UDF style) for runtime formula evaluation.

- Runtime formula evaluation
- Multi-formula execution with dependency ordering
- 6 execution backends (JavaCode / AST / P4 series)
- LSP / DAP support (VS Code extension)
- **Playground**: <https://opaopa6969.github.io/tinyexpression/> — write formulas, set a CalculationContext and evaluate them in the browser (wasm, no JVM). Completion, hover and error texts come from the language catalog [`catalog/tinyexpression-catalog.json`](catalog/README.md), which the VS Code extension's LSP server reads too.

**Docs**: [getting-started](docs/getting-started.md) | [language-guide](docs/language-guide.md) | [backends](docs/backends.md) | [architecture](docs/architecture.md) | [Rust parser frontend](rust/tinyexpression-rs/README.md)

**IDE**: [tinyexpression-group/tinyexpression-ide](https://github.com/tinyexpression-group/tinyexpression-ide) — VS Code extension (LSP + DAP)

---

## Table of Contents

- [Requirements](#requirements)
- [Maven Dependency](#maven-dependency)
- [Quick Start](#quick-start)
- [Multi-Formula Execution](#multi-formula-execution)
- [FormulaInfo Format](#formulainfo-format)
- [Java Code Blocks (Security Warning)](#java-code-blocks-security-warning)
- [Backend Configuration](#backend-configuration)
- [P4 Parser Engine (2.0.0+)](#p4-parser-engine-200)
- [Language Quick Reference](#language-quick-reference)
- [LSP / DAP](#lsp--dap)
- [Server-side evaluation (EvalContextService)](#server-side-evaluation-evalcontextservice)
- [Development](#development)

---

## Requirements

- Java 21+
- Maven 3.8+

Note: tests/runtime use reflective access and require `add-opens` options (configured in [`pom.xml`](pom.xml)).

---

## Maven Dependency

```xml
<dependency>
  <groupId>org.unlaxer</groupId>
  <artifactId>tinyExpression</artifactId>
  <version>3.0.0</version>
</dependency>
```

`tinyExpression-jdk17` (Java 17) was discontinued in 2.1.0; 2.0.1 is its last release.

---

## Quick Start

```java
import org.unlaxer.tinyexpression.CalculationContext;
import org.unlaxer.tinyexpression.PreConstructedCalculator;
import org.unlaxer.tinyexpression.Source;
import org.unlaxer.tinyexpression.evaluator.javacode.JavaCodeCalculatorV3;
import org.unlaxer.tinyexpression.evaluator.javacode.SpecifiedExpressionTypes;
import org.unlaxer.tinyexpression.parser.ExpressionTypes;

public class QuickStart {
  public static void main(String[] args) {
    CalculationContext context = CalculationContext.newConcurrentContext();
    context.set("gender", "male");

    String formula = "if($gender=='male'){500}else{1000}";
    PreConstructedCalculator calculator = new JavaCodeCalculatorV3(
        new Source(formula),
        "QuickStartCalculator",
        new SpecifiedExpressionTypes(ExpressionTypes._float, ExpressionTypes._float),
        Thread.currentThread().getContextClassLoader());

    float v1 = ((Number) calculator.apply(context)).floatValue();
    context.set("gender", "female");
    float v2 = ((Number) calculator.apply(context)).floatValue();

    System.out.println(v1); // 500.0
    System.out.println(v2); // 1000.0
  }
}
```

---

## Multi-Formula Execution

`TinyExpressionsExecutor` (plural) executes multiple formulas in dependency order.

### Directory Layout

```text
<root>/
  <tenant-id>/formulaInfo.txt
```

### formulaInfo.txt Example

```text
tags:NORMAL
description:base score
siteId:69
calculatorName:baseScore
var:baseScore
resultType:float
formula:
if($age >= 20){100}else{0}
---END_OF_PART---

tags:NORMAL
description:bonus score
siteId:69
calculatorName:bonusScore
dependsOn:baseScore
var:finalScore
backend:AST_EVALUATOR
resultType:float
formula:
$baseScore + 10
---END_OF_PART---
```

### Executor Code

```java
FormulaInfoAdditionalFields fields = new FormulaInfoAdditionalFields(
    "siteId",
    info -> info.calculatorName);
fields.setExecutionBackend(ExecutionBackend.JAVA_CODE);

FileBaseTinyExpressionInstancesCache cache = new FileBaseTinyExpressionInstancesCache(
    Path.of("src", "main", "resources", "formula-root"),
    fields);

CalculationContext ctx = CalculationContext.newConcurrentContext();
ctx.set("age", 30);

TinyExpressionsExecutor executor = new TinyExpressionsExecutor();
List<CalculationResult> results = executor.execute(
    TenantID.create(69),
    ctx,
    resultConsumer,
    cache,
    Comparator.comparingInt(Calculator::dependsOnByNestLevel),
    calculator -> true,
    Thread.currentThread().getContextClassLoader());
```

See [docs/getting-started.md](docs/getting-started.md) for a full walkthrough.

---

## FormulaInfo Format

Each block is `key:value` metadata + formula body, delimited by `---END_OF_PART---`.

| Key | Description |
|-----|-------------|
| `calculatorName` | formula identifier |
| `dependsOn` | comma-separated dependency names |
| `resultType` | return type (`string`, `boolean`, `float`, `double`, FQCN, etc.) |
| `numberType` | default number literal type inside the formula |
| `formula` | formula body |
| `executionBackend` / `backend` | backend override |
| `var` | write result to `CalculationContext` variable |
| `field` | write result to domain object field |
| `checkKind` | output key for score/risk maps |

---

## Java Code Blocks (Security Warning)

> **Warning**: Java code blocks execute arbitrary code on the JVM. Do **not** use this feature in environments where untrusted users can submit formulas.

You can embed a Java class directly inside a `formula` field:

~~~text
formula:
```java:sample.v1.CheckDigits
package sample.v1;
import org.unlaxer.tinyexpression.CalculationContext;
public class CheckDigits {
  public boolean check(CalculationContext context, String target) {
    return target.matches("\\d+");
  }
}
```
import sample.v1.CheckDigits#check as checkDigits;
if(external returning as boolean checkDigits($input)){1}else{0}
~~~

See [docs/language-guide.md](docs/language-guide.md) for details.

---

## Backend Configuration

Resolution order:

1. Global default: `FormulaInfoAdditionalFields.setExecutionBackend(...)` (default: `JAVA_CODE`)
2. Per-formula override: `executionBackend` / `backend` key
3. Implementation mapping: `CalculatorCreatorRegistry.forBackend(...)`

| Backend Name | Description |
|-------------|-------------|
| `JAVA_CODE` | Current production JavaCode (recommended) |
| `JAVA_CODE_LEGACY_ASTCREATOR` | Pre-refactor baseline (frozen) |
| `AST_EVALUATOR` | AST traversal evaluator |
| `DSL_JAVA_CODE` | DSL JavaCode seam (hybrid) |
| `P4_AST_EVALUATOR` | UBNF-generated parser + AST evaluation (PRIMARY) |
| `P4_DSL_JAVA_CODE` | UBNF-generated parser + DSL JavaCode |

DAP/runtime aliases: `token`, `ast`, `dsl-javacode`, `p4-ast`, `p4-dsl-javacode`

See [docs/backends.md](docs/backends.md) for details.

---

## P4 Parser Engine (2.0.0+)

Since 2.0.0 the backends that parse with the P4 grammar (`AST_EVALUATOR`, `DSL_JAVA_CODE`,
`P4_AST_EVALUATOR`, `P4_DSL_JAVA_CODE`) use the **ubnfc-generated parser by default**: a
dependency-free Java parser generated by [ubnfc](https://github.com/opaopa6969/ubnfc) from the same
P4 grammar and vendored under `org.unlaxer.tinyexpression.p4.ubnfc.generated` (pin:
`src/main/java/org/unlaxer/tinyexpression/p4/ubnfc/UBNFC_PIN`, regenerate with
`scripts/regenerate-ubnfc-parser.sh`). The AST, `selectionMode`, spans and failure types/messages are
identical to the previous path; `UbnfcParityTest` (340+ cases) pins this.

The previous combinator path stays selectable as **`classic`** (unlaxer Classic) throughout 2.x
(**removal planned for 3.0**). The id `legacy` is accepted as a **deprecated alias** for `classic`
(logs a one-time warning); it is removed together with the engine in 3.0.

| How | Example | Precedence |
|---|---|---|
| FormulaInfo block field | `p4Engine:classic` | 1 (highest) |
| `CalculatorCreatorRegistry.forBackend(backend, engine)` / `P4ParserEngine.with(engine, ...)` | `P4ParserEngine.CLASSIC` | 1 |
| System property (JVM-wide escape hatch) | `-Dtinyexpression.p4.engine=classic` | 2 |
| Default | `type-neutral` (since #290; `ubnfc` before) | 3 |

Values are `type-neutral` / `ubnfc` / `classic` (case-insensitive; the deprecated alias `legacy` also resolves to
`classic`); anything else is an error, never a silent fallback.
**The default is `type-neutral`** (#290): it reads the shape of a formula once and decides the types afterwards
(#289). Every formula `ubnfc` reads gets the same tree, and formulas that start with a variable inside a branch,
an argument or a condition (`if($vip){$name + '様'}else{$name}`) read too. To get the previous default back,
choose `ubnfc` (`p4Engine:ubnfc`, `-Dtinyexpression.p4.engine=ubnfc`); `ubnfc` stays through 3.x. See
[docs/type-neutral-reading.md](docs/type-neutral-reading.md) (Japanese).
Calculators carry the engine that built them in the `_tinyP4ParserEngine` marker.
`tinyexpression.p4.memoize` only affects `classic`. `tinyexpression.p4.parse.timeout.millis` applies to
both, but ubnfc (packrat + depth limit, no exponential backtracking) checks it only before/after parsing.
LSP/DAP syntax diagnostics (`tools/tinyexpression-p4-lsp-vscode`) keep the previous path in 2.0. Since #290 a
formula that the previous path rejects but the default engine reads is not reported as a syntax error.

Performance (measured in the ubnfc facade report; parse + Java generation + javac): fraud-alert formula
#5 2179 → 33 ms; `FormulaInfoList.parse` of the five fraud-alert formulas 2490 → 364 ms (6.8×). For small
formulas javac dominates and the difference is small. See [CHANGELOG](CHANGELOG.md) 2.0.0 and
[docs/reports/2026-09-24-ubnfc-default-engine.md](docs/reports/2026-09-24-ubnfc-default-engine.md).

---

## Language Quick Reference

```text
# Variables
$age  $name  $isMember

# Arithmetic
1 + 2 * 3    (1 + 2) / 3

# Comparison / Logic
10 >= 3    10 == 3    10 != 3
true | false    true & false    not(false)

# Conditional
if($age >= 20){100}else{0}

# match
match{
  $code == 'JP' -> 1,
  default -> 0
}

# Strings
toUpperCase($name)    $msg.startsWith('hello')    $msg[0:3]

# Variable declaration
variable $gender as string set if not exists 'male' description='gender';

# External method
import sample.v1.Checker#check as check;
if(external returning as boolean check($input)){1}else{0}
```

Full specification: [docs/language-guide.md](docs/language-guide.md)

---

## LSP / DAP

The existing **Java** LSP consumer offers [opt-in embedded Java diagnostics and EOF completion](tools/tinyexpression-p4-lsp-vscode/EMBEDDED-LANGUAGES.md). Its current Tiny grammar adaptation and the fixed-revision Java/Rust bridge fixtures have separate validation scopes; they do not establish a Rust Tiny LSP consumer.

The [tinyexpression-p4-lsp-vscode](tools/tinyexpression-p4-lsp-vscode/README.md) VS Code extension provides:

- Syntax highlighting and semantic tokens
- Diagnostics (TE001 parse errors)
- Completion and hover
- DAP debugging with 6-backend parity comparison

External repository: [tinyexpression-group/tinyexpression-ide](https://github.com/tinyexpression-group/tinyexpression-ide)

---

## Server-side evaluation (EvalContextService)

`org.unlaxer.tinyexpression.service.EvalContextService` (issue #221) answers the request/response JSON of the Rust
`te_eval_context` / `te_eval_trace` / `te_formula_info_context` with the real Java evaluator (`P4_AST_EVALUATOR`):
JSON string in, JSON string out, no HTTP dependency. `external` calls go to
the request's `externals[]` stubs only (no host class is reachable); Java code blocks run only when the host's
`CodeBlockExecutionPolicy` allows it (default `DENY`, like `JavaCodeBlockPolicy`; a compiled class wins over a stub);
each request has a timeout (default 5 s, `"stage":"timeout"`), and an `EvalAuditHook` sees every request and response.
`EvalContextContractTest` checks 64 requests against the recorded Rust responses; the documented differences (error
messages, no parser diagnostic, no trace, `seed`, FormulaInfo `formulaSpan`/`declaredHash`/load error kinds) and how a
host (e.g. fraud-alert on Grizzly, behind its own login, feature flag default off) embeds it and the playground's
"wasm / サーバ（本物の Java）" switch are described in the Japanese [README](README.md#サーバ評価evalcontextservice).

> **Warning**: Java code blocks compile and execute arbitrary code on the JVM. Only use this feature when formula
> authors are fully trusted. Do not expose this capability to untrusted users.

---

## Development

```bash
mvn -q test
```

CI manages known failures via `test-baseline.txt` and fails on new ones. See [docs/test-baseline.md](docs/test-baseline.md) for the workflow and update procedure.

Document index: [docs/INDEX.md](docs/INDEX.md)
