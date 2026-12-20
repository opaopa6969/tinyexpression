# Java / Rust generated parser benchmark

This benchmark compares the generated Java and Rust frontends from the same
TinyExpression P4 UBNF. It is an opt-in developer benchmark, not a CI timing
gate.

Recorded results:

- [2026-12-20 Classic re-measurement with unlaxer-parser 4.0.0 and later performance PRs (unlaxer #1147: fraud ≤ 0.56 s, nested `if` ≤ 0.96 s including cold Java; Rust -72..-95%)](results/2026-12-20-classic-remeasure.md)
- [2026-09-22 unlaxer memo state version fix, safe success memo, IntegerValue reflection (unlaxer #269 / #270: facade -25% → -60% cumulative, fraud formula #5 4.7 s → 59 ms)](results/2026-09-22-memo-version-and-success-memo-experiment.md)
- [2026-09-22 single mapping per root (tinyexpression #167 / unlaxer #267: facade -13% / -20%, x64 -33% / -60%, facade scaling 86x → 66x)](results/2026-09-22-single-mapping-per-root-experiment.md)
- [2026-09-21 facade deferred diagnostics (tinyexpression #168: facade -13% / -13%, failures +52..+85%)](results/2026-09-21-facade-deferred-diagnostics-experiment.md)
- [2026-09-21 Auto diagnostics default (design proposal 2 minimal form: Rust facade -34% / -23%, Java unchanged until tinyexpression #168)](results/2026-09-21-diagnostics-auto-experiment.md)
- [2026-09-21 Java DETAILED_ON_FAILURE diagnostics experiment (opt-in: parser -17..-25%, failure +59..+79%)](results/2026-09-21-java-detailed-on-failure-experiment.md)
- [2026-09-21 DetailedOnFailure diagnostics experiment (Rust, opt-in: success -35..-51%, failure +46..+73%)](results/2026-09-21-detailed-on-failure-experiment.md)
- [2026-09-21 failure allocation trim experiment (Rust: inline single expected, static capture names, deferred rules clone)](results/2026-09-21-failure-allocation-trim-experiment.md)
- [2026-09-21 interned expected names experiment (Rust, memo drop cost)](results/2026-09-21-intern-expected-experiment.md)
- [2026-09-21 packrat memo position blocks experiment (Java, not adopted)](results/2026-09-21-memo-position-blocks-experiment.md)
- [2026-09-21 failure memo bucketing experiment (Rust, superlinear fix)](results/2026-09-21-memo-buckets-experiment.md)
- [2026-09-21 mapper linear selection experiment (Java, superlinear fix)](results/2026-09-21-mapper-linear-selection-experiment.md)
- [2026-09-21 capture mutation journal experiment (Rust, superlinear fix)](results/2026-09-21-capture-journal-experiment.md)
- [2026-09-21 input size scaling (x4 / x16 / x64 fixtures, superlinear)](results/2026-09-21-input-size-scaling.md)
- [2026-09-21 atom checkpoint elision experiment (Rust, not adopted)](results/2026-09-21-atom-checkpoint-elision-experiment.md)
- [2026-09-21 persistent parse stack snapshot experiment (Java)](results/2026-09-21-persistent-stack-snapshot-experiment.md)
- [2026-09-21 bulk memoized diagnostic replay experiment (Rust)](results/2026-09-21-bulk-diagnostic-replay-experiment.md)
- [2026-09-21 scope mutation journal experiment](results/2026-09-21-scope-mutation-journal-experiment.md)
- [2026-09-21 transaction frame pool re-evaluation (not adopted)](results/2026-09-21-transaction-frame-pool-experiment.md)
- [2026-09-21 lazy diagnostic stack snapshot experiment](results/2026-09-21-lazy-stack-snapshot-experiment.md)
- [2026-09-21 StringSource construction experiment](results/2026-09-21-string-source-construction-experiment.md)
- [2026-09-21 direct-rule-call execution tier experiment (not adopted)](results/2026-09-21-direct-rule-tier-experiment.md)
- [2026-09-21 commit-time token path Stream removal experiment](results/2026-09-21-commit-token-collection-experiment.md)
- [2026-09-21 Java innermost-frame diagnostic merge experiment](results/2026-09-21-innermost-frame-merge-experiment.md)
- [2026-09-21 ParseContext failure-diagnostic lazy hint materialization experiment](results/2026-09-21-lazy-hint-materialization-experiment.md)
- [2026-09-21 ParseContext failure-diagnostic hint collection CPU experiment](results/2026-09-21-diagnostic-hint-cpu-experiment.md)
- [2026-09-21 ParseContext failure-diagnostic bookkeeping allocation experiment](results/2026-09-21-diagnostic-tracking-alloc-experiment.md)
- [2026-09-20 ParseContext transaction frame reuse allocation audit (not adopted)](results/2026-09-20-frame-reuse-audit.md)
- [2026-09-20 ParseContext checkpoint copy-on-write experiment](results/2026-09-20-checkpoint-cow-experiment.md)
- [2026-09-20 Formula suffix factoring experiment](results/2026-09-20-formula-suffix-experiment.md)
- [2026-09-20 predictive-choice experiment](results/2026-09-20-predictive-choice-experiment.md)
- [2026-09-20 longest-choice root dispatch experiment](results/2026-09-20-longest-root-experiment.md)
- [2026-09-20 final Java/Rust complex-expression benchmark](results/2026-09-20-final-java-rust-complex.md)
- [2026-09-20 Java/Rust parser benchmark](results/2026-09-20-java-rust-parser.md)
- [2026-09-20 Rust shared-grammar follow-up](results/2026-09-20-rust-shared-grammar.md)

## Corpus

All benchmark processes read the same checked-in UTF-8 files once during trial
setup. Setup also verifies that every frontend accepts the complete document.
The benchmark is a throughput experiment, not a semantic-equivalence proof:
the repository's `P4RustSharedFixtureAcceptanceTest` separately checks canonical
Java/Rust AST and diagnostic parity on the shared conformance fixtures.

| fixture | purpose | Unicode code points | UTF-8 bytes |
|---|---|---:|---:|
| `complex.tiny` | declarations, annotation, boolean logic, functions, `if`, `match`, method declaration, non-BMP text | 325 | 332 |
| `comparison-heavy.tiny` | 16 chained arithmetic comparisons that exercise alternate root-family dispatch | 179 | 179 |
| `flat-arithmetic.tiny` | 256 operands in one left-associative arithmetic expression | 1,426 | 1,426 |
| `large-match.tiny` | declaration and 64 match cases | 1,380 | 1,380 |

## Measurement boundaries

Each language reports the same steady-state operation boundaries:

- `parse-only-off` / `parse-only-safe`: parse the complete source into its native parse tree
  with memoization disabled or with safe failure memoization.
- `map-only`: map an already parsed tree/token into the generated typed AST.
- `parse+map-off` / `parse+map-safe`: run the generated parser and mapper path from source to
  typed AST with the corresponding parse policy.
- `public-facade`: run the production-facing Java/Rust API, including root-family dispatch,
  parsing, mapping, and semantic-root projection. This row is used when an experiment changes
  work outside the direct generated `Formula` entry point.

File I/O, process startup, JSON serialization, full-input benchmark validation,
and the first lazy Java parser lookup are outside the timed region. The Java
parse path returns the committed grammar-root token without rendering or
reducing its tree. Both targets use their immutable `ParseOptions` API, and OFF versus
`SAFE_FAILURES` / `SafeFailures` is the only A/B difference. Java uses JMH and Rust uses
Criterion; their reported distributions
are more useful than a single wall-clock loop. Do not compare CLI startup
timing with these values.

These are direct generated-frontend measurements. TinyExpression's production
`P4PreferredAstMapper` facade enables the published runtime's legacy memoization by
default; the safe JMH rows measure the new explicit policy rather than that production
policy. They deliberately exclude facade-specific work. Safe failure memoization is not
promoted to the production default until its deeply nested fraud-formula performance
meets the existing deadline contract.

The current implementations do not perform identical internal setup. Java
reuses a lazy singleton parser graph and its mapper serializes access to global
identity-based source maps. Since unlaxer-parser `3c38c96`, Rust also reuses an
immutable process-wide grammar graph while keeping every mutable `ParseContext`
local. The benchmark intentionally measures the generated/runtime implementations
currently shipped while keeping the cross-target operation boundaries comparable;
other internal differences must still be considered when interpreting
language-level conclusions.

## Running

Run commands from the repository root. The Java benchmark is enabled only by
its Maven profile, and the Rust benchmark is an explicit Cargo bench target.

```sh
benchmarks/run-java-parser-benchmark.sh P4ParserBenchmark

cargo +1.85.0 bench --locked --manifest-path rust/Cargo.toml \
  -p tinyexpression-rs --features benchmarks --bench parser
```

To benchmark against an unlaxer build installed in an isolated Maven
repository, set `TINYEXPRESSION_MAVEN_REPO_LOCAL` to that repository path. The
wrapper builds the complete test/runtime classpath explicitly so JMH forked
VMs use the same generated frontend; invoking JMH through Maven's in-process
classloader is intentionally avoided.

Use an otherwise idle machine, retain the raw JMH/Criterion output, and record
the Java, Rust, OS, CPU, repository, and pinned unlaxer revisions with results.

## A/B tooling

- `benchmarks/tools/run-java-ab.sh <results-dir> <name>=<maven-repo-local> ...` runs the JMH
  facade/parse-only benchmarks alternately for several isolated unlaxer builds (3 runs each,
  idle wait before every run, then the x64 and failure fixtures).
- `benchmarks/tools/ab-summary.py <results-dir> <baseline> <candidate> ...` prints the 3-run
  medians and scaled results as Markdown tables in the format used under `results/`.
- `benchmarks/tools/MemoHistProbeTest.java.txt` is a temporary JUnit probe that counts, per
  parser class and consumed position, how often a rule is re-derived (commits at the same
  position). Copy it into `src/test/java/org/unlaxer/tinyexpression/p4/`, run it with
  `-Dtest=MemoHistProbeTest`, and delete it again. Memo hit counters alone do not show whether
  memoization is effective; redundant commits do (unlaxer #269).
