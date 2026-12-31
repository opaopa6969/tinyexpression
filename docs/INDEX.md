[English](./INDEX.md) | [日本語](./INDEX.ja.md)

---

# tinyexpression Documentation Index

## Primary Guides

| Document | Description |
|----------|-------------|
| [getting-started.md](./getting-started.md) | Maven setup, single formula, multi-formula executor |
| [language-guide.md](./language-guide.md) | Complete language specification |
| [backends.md](./backends.md) | 6 backend comparison, generated-only boundary, parity contract |
| [architecture.md](./architecture.md) | Parser combinators, AST, 6 evaluators, type system |
| [declarative-lexical-modules.md](./declarative-lexical-modules.md) | Declarative UBNF v2 tokens, imported grammars, Java/Rust generation and verification (Japanese) |

## Architecture Decisions

| Document | Description |
|----------|-------------|
| [decisions/ADR-001-p4-primary.md](./decisions/ADR-001-p4-primary.md) | Why P4TypedAstEvaluator was promoted to PRIMARY |
| [decisions/ADR-002-type-promotion.md](./decisions/ADR-002-type-promotion.md) | Numeric type promotion rules |
| [decisions/ADR-003-java-codeblock-safety.md](./decisions/ADR-003-java-codeblock-safety.md) | Java code block security model |
| [decisions/ADR-004-generated-backends-no-fallback.md](./decisions/ADR-004-generated-backends-no-fallback.md) | Why generated backends fail explicitly instead of invoking handwritten fallbacks |

## Dialogue-Style Guides

| # | Document | Description |
|---|----------|-------------|
| 1 | [Implementation Guide](./implementation-guide-dialogue.en.md) | Learn the 6 backends through dialogue between Senior and Newcomer |
| 2 | [Parser Generator Comparison & @eval Strategy](./parser-generator-comparison-and-eval-strategy.en.md) | unlaxer vs ANTLR/PEG.js/Tree-sitter comparison and @eval annotation design |

## Analysis

| Document | Description |
|----------|-------------|
| [backend-coverage-matrix.md](./backend-coverage-matrix.md) | Coverage boundary for the 6 execution backends |
| [feature-parity-diff.md](./feature-parity-diff.md) | Feature parity diff between hand-written path and UBNF (P4) path |
| [test-baseline.md](./test-baseline.md) | `test-baseline.txt` / `check-test-baseline.sh` の運用（既知の失敗の管理と更新手順） |

## Other Documentation

These documents include historical plans and migration notes. When they conflict with
the primary guides or backend contract, the primary documents are authoritative.

| Document | Description |
|----------|-------------|
| [TINYEXPRESSION-BACKEND-CONTRACT.md](./TINYEXPRESSION-BACKEND-CONTRACT.md) | Backend contract specification |
| [TINYEXPRESSION-DEPENDENCY-EXTENSION-NOTES.md](./TINYEXPRESSION-DEPENDENCY-EXTENSION-NOTES.md) | Dependency extension notes |
| [TINYEXPRESSION-DESIGN-BACKLOG.md](./TINYEXPRESSION-DESIGN-BACKLOG.md) | Design backlog |
| [TINYEXPRESSION-DSL-HANDOVER-2026-02-20.md](./TINYEXPRESSION-DSL-HANDOVER-2026-02-20.md) | DSL handover document |
| [TINYEXPRESSION-DSL-ROADMAP.md](./TINYEXPRESSION-DSL-ROADMAP.md) | DSL roadmap |
| [TINYEXPRESSION-DUAL-EVALUATOR-DAP-PLAN.md](./TINYEXPRESSION-DUAL-EVALUATOR-DAP-PLAN.md) | Dual evaluator DAP plan |
| [TINYEXPRESSION-FINAL-GAP-AUDIT.md](./TINYEXPRESSION-FINAL-GAP-AUDIT.md) | Final gap audit |
| [TINYEXPRESSION-P4-UPGRADE-FOLLOWUP-ISSUE-2026-04-24.md](./TINYEXPRESSION-P4-UPGRADE-FOLLOWUP-ISSUE-2026-04-24.md) | Issue draft for the remaining work after the latest UBNF / P4 upgrade |
| [TINYEXPRESSION-RELEASE-RUNBOOK.md](./TINYEXPRESSION-RELEASE-RUNBOOK.md) | Reproducible package / install / deploy runbook (incl. /tmp escape hatch) |
| [TINYEXPRESSION-LSP-ADDITIONAL-FEATURES.md](./TINYEXPRESSION-LSP-ADDITIONAL-FEATURES.md) | LSP additional features |
| [TINYEXPRESSION-LSP-IMPLEMENTATION-BACKLOG.md](./TINYEXPRESSION-LSP-IMPLEMENTATION-BACKLOG.md) | LSP implementation backlog |
| [TINYEXPRESSION-LSP-TEST-SPEC.md](./TINYEXPRESSION-LSP-TEST-SPEC.md) | LSP test specification |
| [TINYEXPRESSION-MULTIPROJECT-PLAN.md](./TINYEXPRESSION-MULTIPROJECT-PLAN.md) | Multi-project plan |
| [TINYEXPRESSION-P4-FEATURE-GAP-ANALYSIS.md](./TINYEXPRESSION-P4-FEATURE-GAP-ANALYSIS.md) | P4 feature gap analysis |
| [TINYEXPRESSION-P4-LSP-DAP-IMPL-PLAN.md](./TINYEXPRESSION-P4-LSP-DAP-IMPL-PLAN.md) | P4 LSP/DAP implementation plan |
| [TINYEXPRESSION-P4-LSP-DAP-TASKS.md](./TINYEXPRESSION-P4-LSP-DAP-TASKS.md) | P4 LSP/DAP tasks |
| [TINYEXPRESSION-P4-PIPELINE-GUIDE.md](./TINYEXPRESSION-P4-PIPELINE-GUIDE.md) | P4 pipeline guide |
| [TINYEXPRESSION-P4-UBNF-EXTENSION-SPEC.md](./TINYEXPRESSION-P4-UBNF-EXTENSION-SPEC.md) | P4 UBNF extension specification |
| [type-tables.md](./type-tables.md) | User-defined types, variables and functions as a table (Japanese) |
| [TINYEXPRESSION-UNLAXERDSL-HANDBOOK.md](./TINYEXPRESSION-UNLAXERDSL-HANDBOOK.md) | Unlaxer DSL handbook |
| [TINYEXPRESSION-UNLAXERDSL-MIGRATION-GUIDE.md](./TINYEXPRESSION-UNLAXERDSL-MIGRATION-GUIDE.md) | Unlaxer DSL migration guide |
| [TINYEXPRESSION-VSCODE-PLUGIN-NOTES.md](./TINYEXPRESSION-VSCODE-PLUGIN-NOTES.md) | VSCode plugin notes |
