# 変数の値の取り出し（#305）で変わった答え

コードを作る方式（`JAVA_CODE` 系・`DSL_JAVA_CODE` 系）が、使う場所と違う種類で渡された変数の値を読めるようにしたときの、
答えの変化の一覧。決まりは [docs/type-neutral-reading.md](../../docs/type-neutral-reading.md) の「違う種類の値を渡したとき」。

- `changed-305.jsonl`: java-diff の golden（953 式）のうち、変数のある 9,653 行を前と後で計算し、答えが変わった行。
  - `id`・`f` は `rust/tinyexpression-rs/tests/java-diff/golden/` の `p4ast.jsonl` の行と `formulas.jsonl` の式の番号（0 から）、
    `values` は渡した値の組の名前、`ast` は golden の AST 系の答え。`failed` は例外。
- `run.sh <前の target/classes> <いまの target/classes>`: 一覧を作り直す（1〜2 分）。前のクラスは、#305 の前の commit
  （`1d78c838`）を `mvn test-compile` して作る。

`P4_DSL_JAVA_CODE` と `JAVA_CODE_LEGACY_ASTCREATOR` は、値を取り出すコードがそれぞれ `DSL_JAVA_CODE`・`JAVA_CODE` と同じなので、
この一覧には入れていない（6 方式の答えは `TypeDecisionsAllBackendsTest` が確かめる）。
