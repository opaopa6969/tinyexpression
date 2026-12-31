#!/usr/bin/env bash
# 変数の値の取り出し（#305）で、JAVA_CODE と DSL_JAVA_CODE の答えがどう変わったかを一覧にする。
#
#   run.sh <前の target/classes> <いまの target/classes>   # changed-305.jsonl を書き直し、数を表示する
#
# java-diff の golden（953 式、12,609 行）のうち変数のある式を、前と後のクラスで計算して比べる。
# AST 系の答えは golden の記録を使う。JDK 21・Maven・python3 が要る。約 1〜2 分。
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd)
root=$(cd "$here/../.." && pwd)
diff="$root/rust/tinyexpression-rs/tests/java-diff"
before=$(cd "$1" && pwd)
after=$(cd "$2" && pwd)
scratch=$(mktemp -d ${TMPDIR:+-p "$TMPDIR"})
trap 'rm -rf "$scratch"' EXIT
(cd "$root" && mvn -q ${MVN_ARGS:--o} dependency:build-classpath -Dmdep.outputFile="$scratch/cp.txt" >&2)
cp=$(cat "$scratch/cp.txt")
mkdir "$scratch/driver"
javac -nowarn -d "$scratch/driver" -cp "$after:$cp" "$here/BackendProbe.java" "$diff/JavaDiffDriver.java" \
  "$diff/externals/CheckDigits.java" "$diff/externals/sample/v1/CheckAlphabets.java" \
  "$root/src/test/java/org/unlaxer/tinyexpression/Fee.java" \
  "$root/src/test/java/org/unlaxer/tinyexpression/parser/TestSideEffector.java"
python3 "$here/changes.py" rows "$diff/golden" "$scratch/rows.jsonl"
probe() { # <classes> <backend> <out>
  java -Xmx4g -Dtinyexpression.p4.parse.timeout.millis=0 -Dtinyexpression.p4.probe.timeout.millis=0 \
    -cp "$scratch/driver:$1:$cp" BackendProbe "$scratch/rows.jsonl" "$scratch/$3.tsv" "${THREADS:-5}" "$2" \
    > "$scratch/$3.log" 2>&1
}
pids=()
for backend in JAVA_CODE DSL_JAVA_CODE; do
  probe "$before" "$backend" "before-$backend" & pids+=($!)
  probe "$after" "$backend" "after-$backend" & pids+=($!)
done
for pid in "${pids[@]}"; do wait "$pid"; done
python3 "$here/changes.py" compare "$diff/golden" "$scratch" "$here/changed-305.jsonl"
