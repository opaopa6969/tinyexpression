"""Runs `tinyexpression check` with both engines over many inputs; writes JSONL."""
import json, subprocess, sys
from concurrent.futures import ThreadPoolExecutor
B = sys.argv[1]; inputs = json.load(open(sys.argv[2])); out = sys.argv[3]
def check(engine, text):
    p = subprocess.run([B, 'check', '--p4-engine', engine, '-'], input=text.encode(), capture_output=True, timeout=60)
    try:
        d = json.loads(p.stdout)
    except Exception:
        d = {'raw': p.stdout.decode(errors='replace')}
    return {'exit': p.returncode, 'stage': d.get('stage'), 'ok': d.get('ok'),
            'offset': (d.get('diagnostic') or {}).get('offset'), 'expected': (d.get('diagnostic') or {}).get('expected'),
            'message': d.get('message'),
            'span': d.get('span'), 'kind': (d.get('diagnostic') or {}).get('kind')}
def both(text):
    return {'text': text, 'old': check('ubnfc', text), 'new': check('type-neutral', text)}
with ThreadPoolExecutor(4) as pool, open(out, 'w') as f:
    for r in pool.map(both, inputs):
        f.write(json.dumps(r, ensure_ascii=False) + '\n')
