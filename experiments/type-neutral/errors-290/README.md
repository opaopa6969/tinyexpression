# 既定を切り替えたときの、エラーの文と補完の比較（#290）

[docs/type-neutral-reading.md](../../../docs/type-neutral-reading.md) の「既定を切り替えたときの、エラーの文と補完の比較」を
作り直す道具。ビルドにも配布物にも入らない。

```sh
dir=$(mktemp -d); cd "$dir"
repo=/path/to/tinyexpression
python3 $repo/experiments/type-neutral/errors-290/make_inputs.py $repo
# 1. Rust（playground と同じ te_check）: 両方の入口で check
cargo build --release --manifest-path $repo/rust/Cargo.toml -p tinyexpression-rs
cli=<CARGO_TARGET_DIR>/release/tinyexpression
python3 $repo/experiments/type-neutral/errors-290/run_check.py $cli inputs-errors.json res-errors.jsonl
python3 $repo/experiments/type-neutral/errors-290/run_check.py $cli inputs-prefix.json res-prefix.jsonl
# 2. TE コード・位置・補完の候補（playground の parseDiagnostic と、補完の絞り方そのもの。playground で npm ci しておく）
node $repo/experiments/type-neutral/errors-290/compare.mjs $repo      # v を足すと 1 式ずつ出す
# 3. Java の文と LSP の診断: Te290CompareTest.java.txt を LSP のモジュールの試験に一時的に置いて流す
#    （本体を mvn install してから。終わったら消す）
cp $repo/experiments/type-neutral/errors-290/Te290CompareTest.java.txt \
   $repo/tools/tinyexpression-p4-lsp-vscode/src/test/java/org/unlaxer/tinyexpression/lsp/p4/Te290CompareTest.java
(cd $repo/tools/tinyexpression-p4-lsp-vscode && mvn test -Dtest=Te290CompareTest \
   -Dte290.inputs=$dir/inputs-errors.json -Dte290.output=$dir/res-java-lsp.jsonl)
rm $repo/tools/tinyexpression-p4-lsp-vscode/src/test/java/org/unlaxer/tinyexpression/lsp/p4/Te290CompareTest.java
python3 $repo/experiments/type-neutral/errors-290/summarize_java_lsp.py res-java-lsp.jsonl
```

2026-12-31 の結果（7,139 式・4,729 か所）は、上の文書の表のとおり。
