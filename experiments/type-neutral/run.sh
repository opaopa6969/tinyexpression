#!/usr/bin/env bash
# 型中立の読み取りの実験を、最初からやり直す（README.md）。
#
#   UBNFC_DIR=/path/to/ubnfc experiments/type-neutral/run.sh [作業用の場所]
#
# 要るもの: ubnfc の checkout（既定は隣の ../ubnfc、版は rust/ubnfc-pin.txt）、cargo、python3。
# 作業用の場所を省くと一時的な場所に作り、終わったら消す。渡すと残るので、2 回目からはビルドが速い。
set -euo pipefail
here=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
repo=$(cd -- "$here/../.." && pwd)
grammar="$repo/tools/tinyexpression-p4-lsp-vscode/grammar"
ubnfc_dir=${UBNFC_DIR:-"$repo/../ubnfc"}
revision=${UBNFC_REV:-$(sed -n 's/^ubnfc_commit=//p' "$repo/rust/ubnfc-pin.txt")}
if [[ $# -gt 0 ]]; then
  mkdir -p "$1"; work=$(cd -- "$1" && pwd)
else
  work=$(mktemp -d); trap 'rm -rf "$work"' EXIT
fi
build() { cargo build --release --offline --quiet "$@"; }

echo "[1/5] ubnfc（$revision）を作る" >&2
if [[ ! -d "$work/ubnfc-$revision" ]]; then
  mkdir "$work/ubnfc-$revision"
  git -C "$ubnfc_dir" archive "$revision" | tar -x -C "$work/ubnfc-$revision"
fi
(cd "$work/ubnfc-$revision" && CARGO_TARGET_DIR="$work/target-ubnfc" build --bin ubnfc --bin ubnfc-rust)
ubnfc="$work/target-ubnfc/release/ubnfc"

echo "[2/5] 型中立の文法から、パーサーを作る" >&2
rm -rf "$work/grammar" "$work/neutral"
mkdir "$work/grammar"
cp -R "$grammar/lexical" "$grammar/ubnf.json" "$grammar/ubnf.lock.json" "$grammar/.ubnf-cache" "$here/neutral.ubnf" "$work/grammar/"
"$ubnfc" validate --strict --grammar "$work/grammar/neutral.ubnf"
"$ubnfc" gen --grammar "$work/grammar/neutral.ubnf" --target rust --out "$work/neutral"
(cd "$work/neutral" && CARGO_TARGET_DIR="$work/target-neutral" CARGO_PROFILE_RELEASE_OPT_LEVEL=1 build --bin driver)
"$ubnfc" ir --grammar "$grammar/tinyexpression-p4.ubnf" --out "$work/p4.ir.json" 2> "$work/p4-warnings.txt"

echo "[3/5] いまの実装の CLI を作る" >&2
(cd "$repo/rust" && CARGO_TARGET_DIR="$work/target-te" build --locked -p tinyexpression-rs --bin tinyexpression)

echo "[4/5] 比べる" >&2
export TE_CLI="$work/target-te/release/tinyexpression" NEUTRAL_DRIVER="$work/target-neutral/release/driver" P4_IR="$work/p4.ir.json"
rules() { grep -cE '^  [A-Z][A-Za-z]* +::=' "$1"; }
echo "規則の数: いまの文法 $(rules "$grammar/tinyexpression-p4.ubnf")、型中立 $(rules "$here/neutral.ubnf")"
echo "ubnfc の警告「この候補には届かない」: いまの文法 $(grep -c W-CHOICE-SHADOWED-PATH "$work/p4-warnings.txt")、型中立 0"
mkdir -p "$work/out"
failed=0
together() {  # 互いに関係のない比較を同時に流し、結果は順番どおりに出す
  local pids=() i=0 args
  for args in "$@"; do
    # shellcheck disable=SC2086  # 1 つの文字列に、名前と引数を空白で区切って書いている
    python3 -B "$here/check.py" $args > "$work/out/$i" 2>&1 & pids+=($!); i=$((i + 1))
  done
  for i in "${!pids[@]}"; do wait "${pids[$i]}" || failed=1; cat "$work/out/$i"; done
}
together corpus rejected "mixed 1 4000" "mixed 2 4000"
together "random 1 4000" "random 2 4000" "random 3 4000" "random 4 4000" "random 5 4000"
echo "いまは読めない、普通の式:"; together natural
echo "よくある書き間違いで、エラーが指す場所:"; together errors
echo "利用者の型の試し:"; together types

echo "[5/5] 製品の入口（Rust の type-neutral）を、同じ式で比べる" >&2
mkdir -p "$work/corpus"
python3 -B "$here/check.py" write "$work/corpus" || failed=1
(cd "$repo/rust" && CARGO_TARGET_DIR="$work/target-te" TYPE_NEUTRAL_CORPUS="$work/corpus/full.jsonl" \
  cargo test --release --locked --offline --quiet -p tinyexpression-rs --test type_neutral -- --nocapture) || failed=1
exit "$failed"
