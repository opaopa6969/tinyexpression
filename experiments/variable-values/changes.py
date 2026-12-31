#!/usr/bin/env python3
"""run.sh の中身: golden から行を作る（rows）・前と後の答えを比べる（compare）。"""
import collections
import json
import sys


def golden(directory):
    formulas = [json.loads(line)["text"] for line in open(f"{directory}/formulas.jsonl", encoding="utf-8")]
    for line in open(f"{directory}/p4ast.jsonl", encoding="utf-8"):
        row = json.loads(line)
        row["formula"] = formulas[row["f"]]
        if "$" in row["formula"]:
            yield row


def table(path):
    lines = open(path, encoding="utf-8", newline="\n").read().split("\n")[1:-1]
    return dict(line.split("\t", 1) for line in lines)


def answer(shown):
    """種類の名前を外した答え。作れない・計算できないものは failed。"""
    if shown.startswith(("CREATE ", "APPLY ")):
        return "failed"
    return shown.split(":", 1)[-1]


def same(left, right):
    if left == right:
        return True
    try:
        return f"{float(left):.7g}" == f"{float(right):.7g}"
    except ValueError:
        return False


def compare(directory, scratch, out):
    rows = list(golden(directory))
    with open(out, "w", encoding="utf-8") as written:
        for backend in ("JAVA_CODE", "DSL_JAVA_CODE"):
            before, after = (table(f"{scratch}/{when}-{backend}.tsv") for when in ("before", "after"))
            counts, formulas = collections.Counter(), collections.defaultdict(set)
            for row in rows:
                old, new = answer(before[row["id"]]), answer(after[row["id"]])
                java = row["java"]
                ast = "failed" if java["kind"] == "error" else java.get("text", "null").replace("\n", "\\n")
                if same(old, new):
                    continue
                kind = ("値 → " if old != "failed" else "失敗 → ") + ("例外" if new == "failed" else "値")
                kind += "（AST 系と同じ）" if same(new, ast) else "（AST 系と違う）"
                counts[kind] += 1
                formulas[kind].add(row["f"])
                formulas["合計"].add(row["f"])
                written.write(json.dumps({"backend": backend, "id": row["id"], "f": row["f"],
                    "resultType": row["rt"], "values": row["profile"], "before": old, "after": new,
                    "ast": ast}, ensure_ascii=False) + "\n")
            print(backend, "合計", len(formulas["合計"]), "式", sum(counts.values()), "行")
            for kind, count in sorted(counts.items()):
                print("  ", kind, len(formulas[kind]), "式", count, "行")


if __name__ == "__main__":
    if sys.argv[1] == "rows":
        with open(sys.argv[3], "w", encoding="utf-8") as rows_file:
            for one in golden(sys.argv[2]):
                rows_file.write(json.dumps({key: one[key] for key in ("id", "formula", "rt", "nt", "vars", "ext")},
                    ensure_ascii=False) + "\n")
    else:
        compare(*sys.argv[2:5])
