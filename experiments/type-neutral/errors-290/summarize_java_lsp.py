"""Te290CompareTest の出力（Java の文と LSP の診断、ubnfc と type-neutral）をまとめる。

    python3 summarize_java_lsp.py res-java-lsp.jsonl
"""
import collections, json, re, sys


def form(message):
    if message == 'ok':
        return 'ok'
    if re.match(r'\w+: Parse failed at offset \d+ \(.*?\): ', message):
        return 'offset+reason'
    if re.match(r'\w+: Parse failed at offset \d+: ', message):
        return 'offset'
    if re.match(r'\w+: Parse failed: ', message):
        return 'no-offset'
    return 'other: ' + message[:60]


java = collections.Counter()
lsp = collections.Counter()
for line in open(sys.argv[1], encoding='utf-8'):
    row = json.loads(line)
    old, new = row['ubnfc'], row['type-neutral']
    java[(form(old['java']), form(new['java']))] += 1
    if old.get('lsp') == new.get('lsp'):
        lsp['same'] += 1
    elif new.get('lsp') == []:
        lsp['type-neutral: no diagnostic'] += 1
    else:
        lsp['differ'] += 1
        print('LSP differs:', json.dumps(row, ensure_ascii=False)[:400])
for key, count in java.most_common():
    print('java', count, key)
for key, count in lsp.most_common():
    print('lsp', count, key)
