"""比べる式を作る: inputs-errors.json（7,139 式）と inputs-prefix.json（953 式の各語の頭、4,729 か所）。

    python3 make_inputs.py <repo>
"""
import json, re, sys

repo = sys.argv[1]
tests = repo + '/rust/tinyexpression-rs/tests/'
corpus = [json.loads(line)['text'] for line in open(tests + 'type-neutral/corpus.jsonl', encoding='utf-8')]
errors = [line.split('\t')[0] for line in open(tests + 'type-neutral/errors.tsv', encoding='utf-8')
          if line.strip() and not line.startswith('#')]
golden = [json.loads(line)['text'] for line in open(tests + 'java-diff/golden/formulas.jsonl', encoding='utf-8')]
json.dump(sorted(set(corpus + errors + golden)), open('inputs-errors.json', 'w'), ensure_ascii=False)
# playground の補完は、語の前までを te.check に渡して、expected で候補を絞る
prefixes = set()
for formula in golden:
    for word in re.finditer(r'(?<![A-Za-z0-9_$.])[A-Za-z_]', formula):
        prefixes.add(formula[:word.start()])
    prefixes.add(formula)
json.dump(sorted(prefixes), open('inputs-prefix.json', 'w'), ensure_ascii=False)
