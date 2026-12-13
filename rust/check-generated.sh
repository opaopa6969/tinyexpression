#!/usr/bin/env bash
# Verifies every generated file under rust/tinyexpression-rs/src/generated.
#
# Since issue #178 the parser is the vendored ubnfc Rust backend output, not the
# unlaxer-runtime generator, so this script no longer takes an unlaxer-parser checkout and
# rust/unlaxer-revision.txt is gone. It now checks:
#   1. src/generated/ubnfc/ and src/generated/ubnfc_formula_info/ (issue #180) against a fresh
#      ubnfc generation at the pin (and, since issue #264, the AOT translator's Java body parser
#      rust/tinyexpression-aot/src/generated/java_body/) in rust/ubnfc-pin.txt
#      (rust/scripts/regenerate-ubnfc.sh --check; the ubnfc checkout is $UBNFC_DIR or
#      ../ubnfc next to this repository). Where no ubnfc checkout exists (CI: the ubnfc
#      repository is private) the vendored files are checked against the SHA-256 manifest
#      rust/ubnfc-vendored.sha256 / rust/ubnfc-formula-info-vendored.sha256 that --write
#      records, which still catches hand edits;
#   2. src/generated/compat.rs against the two ast.rs files it is derived from.
set -euo pipefail

script_dir=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)

repo_dir=$(cd -- "$script_dir/.." && pwd)
# The offline check validates the restricted layout bridge even without ubnfc.
layout_check=$(mktemp -d)
trap 'rm -rf "$layout_check"' EXIT
python3 "$repo_dir/scripts/prepare-ubnfc-layout.py" \
  "$repo_dir/tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-p4.ubnf" \
  "$layout_check/tinyexpression-p4.ubnf" >/dev/null
# The offline check must notice a changed imported grammar too.
(cd "$repo_dir" && sed -n 's/^grammar_file //p' rust/ubnfc-pin.txt | sha256sum -c -)
if [ -d "${UBNFC_DIR:-$repo_dir/../ubnfc}" ]; then
  bash "$script_dir/scripts/regenerate-ubnfc.sh" --check
else
  echo "note: no ubnfc checkout; verifying the vendored files against rust/ubnfc-vendored.sha256" >&2
  (cd "$script_dir/tinyexpression-rs/src/generated/ubnfc" &&
    find . -type f | LC_ALL=C sort | xargs sha256sum) |
    diff - "$script_dir/ubnfc-vendored.sha256"
  echo "vendored manifest: matches"
  (cd "$script_dir/tinyexpression-rs/src/generated/ubnfc_formula_info" &&
    find . -type f | LC_ALL=C sort | xargs sha256sum) |
    diff - "$script_dir/ubnfc-formula-info-vendored.sha256"
  echo "vendored FormulaInfo manifest: matches"
  (cd "$script_dir/tinyexpression-aot/src/generated/java_body" &&
    find . -type f | LC_ALL=C sort | xargs sha256sum) |
    diff - "$script_dir/ubnfc-java-body-vendored.sha256"
  echo "vendored Java body manifest: matches"
fi
python3 "$script_dir/scripts/generate-compat.py" --check
# The pin that `tinyexpression --version` and te_version() report (issue #181).
pin_commit=$(sed -n 's/^ubnfc_commit=//p' "$script_dir/ubnfc-pin.txt")
grep -q "^pub const UBNFC_COMMIT: &str = \"$pin_commit\";" "$script_dir/tinyexpression-rs/src/api.rs" || {
  echo "tinyexpression-rs/src/api.rs UBNFC_COMMIT differs from rust/ubnfc-pin.txt ($pin_commit)" >&2
  exit 1
}
echo "api.rs UBNFC_COMMIT: matches the pin"
pin_grammar=$(sed -n 's/^grammar_sha256=//p' "$script_dir/ubnfc-pin.txt")
grep -q "^pub const GRAMMAR_SHA256: &str = \"$pin_grammar\";" "$script_dir/tinyexpression-rs/src/api.rs" || {
  echo "tinyexpression-rs/src/api.rs GRAMMAR_SHA256 differs from rust/ubnfc-pin.txt" >&2
  exit 1
}
echo "api.rs GRAMMAR_SHA256: matches the pin"
