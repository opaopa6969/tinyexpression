"""実験の確かめ（run.sh から呼ぶ）。

  check.py corpus           テストで使っている 953 式: 木が同じか、決まりごとに要る式の数、答えの種類
  check.py rejected         テストにある文字列のうち、いまのパーサーが断るもの: まだ断れるか
  check.py natural          いまは読めない、普通の式（README の表）
  check.py errors           よくある書き間違い: エラーがどこを指すか
  check.py random 種 個数    いまの文法から、でたらめに作った式
  check.py mixed 種 個数     953 式の部分を、互いに入れ替えた式
  check.py types            利用者の型の試し
  check.py write 場所        製品の試験（Java・Rust）が読む式の束を作る（full.jsonl と、その一部の corpus.jsonl）

いま読める式の木が 1 つでも違うか、読めなくなったら、1 を返す。

環境変数: TE_CLI（いまの実装の CLI）、NEUTRAL_DRIVER（型中立のパーサー）、P4_IR（いまの文法の IR）
"""
import collections
import concurrent.futures
import json
import os
import random
import re
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
sys.path.insert(0, str(HERE))
import infer  # noqa: E402
import retype  # noqa: E402
import usertypes  # noqa: E402

GOLDEN = ROOT / 'rust/tinyexpression-rs/tests/java-diff/golden'
problems = []       # 1 つでもあれば、終わりに失敗を返す


# ── 2 つのパーサーを呼ぶ ──────────────────────────────────────────────────
def today(texts, *options):
    """いまの木（型つきの文法 `ubnfc`。#290 までの既定）。断られた式は None。"""
    options = options or ('--p4-engine', 'ubnfc')
    def one(text):
        run = subprocess.run([os.environ['TE_CLI'], 'parse', *options, '-'], input=text.encode(), capture_output=True)
        return json.loads(run.stdout)['ast'] if run.returncode == 0 else None
    with concurrent.futures.ThreadPoolExecutor(8) as pool:
        return list(pool.map(one, texts))


def json_lines(output):
    # splitlines() は、文字列の中の U+2028 などでも切ってしまう
    return [json.loads(line) for line in output.decode().split('\n') if line]


def neutral(texts):
    """型中立の木。読めない式は None。1 つの式を 1 回だけ読む。"""
    return [r['ast'] if r['accepted'] and r['allConsumed'] else None for r in neutral_results(texts)]


def neutral_results(texts):
    lines = [json.dumps({'id': i, 'grammar': 'TinyExpressionNeutral', 'entry': None, 'input': t,
                         'options': {'lexical': False, 'scope': False}}, ensure_ascii=False, separators=(',', ':'))
             for i, t in enumerate(texts)]
    run = subprocess.run([os.environ['NEUTRAL_DRIVER']], input='\n'.join(lines + ['']).encode(),
                         capture_output=True, check=True)
    return sorted(json_lines(run.stdout), key=lambda r: r['id'])


def shape(tree):
    """位置を除いた木。"""
    if isinstance(tree, dict):
        return {k: shape(v) for k, v in tree.items() if k != 'span'}
    return [shape(x) for x in tree] if isinstance(tree, list) else tree


def brief(text, width=70):
    text = text.replace('\n', ' ')
    return text if len(text) <= width else text[:width] + '…'


def compare(texts, title):
    """式ごとに、いまの木と、後から型を付けた木を比べる。"""
    kinds, found = {}, collections.defaultdict(list)
    for text, now, tree in zip(texts, today(texts), neutral(texts)):
        later = tree and retype.rebuild(tree)
        kind = ('同じ木' if now == later else '違う木' if later else '読めなくなる') if now \
            else '新しく読める' if later else 'どちらも断る（型）' if tree else 'どちらも断る（書き方）'
        kinds[kind] = kinds.get(kind, 0) + 1
        found[kind].append(text)
    print('%s %d 式: %s' % (title, len(texts), '、'.join('%s %d' % kv for kv in sorted(kinds.items()))))
    for kind in ('違う木', '読めなくなる'):
        for text in sorted(found[kind], key=len)[:5]:
            print('    %s: %s' % (kind, brief(text, 200)))
        problems.extend(found[kind])
    return found


# ── 953 式 ────────────────────────────────────────────────────────────────
def corpus():
    texts = [json.loads(line)['text'] for line in open(GOLDEN / 'formulas.jsonl', encoding='utf-8')]
    return texts, neutral(texts)


def check_corpus():
    texts, trees = corpus()
    now = today(texts)
    print('953 式: いま読める %d、型中立で 1 回で読めた %d' % (sum(t is not None for t in now), sum(t is not None for t in trees)))
    different = [text for text, tree, n in zip(texts, trees, now) if n is None or tree is None or retype.rebuild(tree) != n]
    problems.extend(different)
    print('  後から型を付けた木が、節・項目・値・位置まで同じ: %d' % (len(texts) - len(different)))
    print('  隠れた決まりを 1 つ外すと、木の形が変わる式:')
    flat = [shape(n) for n in now]
    for rule, meaning in retype.HIDDEN_RULES.items():
        changed = [t for t, tree, n in zip(texts, trees, flat) if shape(retype.rebuild(tree, retype.ALL - {rule})) != n]
        print('    %4d  %-18s %s（例: %s）' % (len(changed), rule, meaning, brief(min(changed, key=len), 40) if changed else 'なし'))
    answers(texts, trees, now)


def tree_type(tree):
    """いまの木が言う、式全体の型。"""
    value = tree['fields']['expression']
    while value['type'] == 'ExpressionExpr':
        value = value['fields']['value']
    return {'BinaryExpr': 'number', 'NumberMatchExpr': 'number', 'StringConcatExpr': 'string', 'StringMatchExpr': 'string',
            'BooleanOrExpr': 'boolean', 'BooleanMatchExpr': 'boolean', 'ObjectExpr': 'object'}[value['type']]


def answers(texts, trees, now):
    """Java が実際に出した答えの種類と、いまの木の型・後から決めた型を比べる。"""
    kinds = collections.defaultdict(set)
    rows = 0
    for line in open(GOLDEN / 'p4ast.jsonl', encoding='utf-8'):
        row = json.loads(line)
        rows += 1
        kind = row['java']['kind']
        if kind != 'error':
            kinds[row['f']].add(kind if kind in ('string', 'boolean') else 'number')
    table = collections.Counter()
    for i, (tree, n) in enumerate(zip(trees, now)):
        if len(kinds[i]) == 1:
            real = next(iter(kinds[i]))
            later = infer.Infer().formula(tree)
            table['いまの木', '一致' if tree_type(n) == real else '違う'] += 1
            table['後から決めた型', '一致' if later == real else 'わからない' if later is None
                  else 'object（宣言どおり）' if later == 'object' else '違う'] += 1
    print('  Java の答え %d 件で、答えの種類が 1 つに決まる式 %d' % (rows, sum(len(k) == 1 for k in kinds.values())))
    for (who, how), count in sorted(table.items()):
        print('    %4d  %s: %s' % (count, who, how))


# ── そのほかの式 ─────────────────────────────────────────────────────────────
def check_rejected():
    for text in compare(rejected_texts(), 'テストから集めた文字列')['新しく読める']:
        print('    新しく読める:', brief(text, 200))


def check_natural():
    texts = natural_texts()
    for text, now, tree in zip(texts, today(texts), neutral(texts)):
        later = tree and retype.rebuild(tree)
        print('  いま %s  型中立 %s  %s' % ('○' if now else '×', '○' if later else '×', text))


ERRORS = """if($a > 1){1}
1 +
if($a >){1}else{0}
$a + * 2
max(1, 2
if($vip){$name + }else{''}
if($vip){$name + 'x' * }else{''}
external greet($first + ' ' + )
if($a == $b.trim( ){1}else{0}
if($a & ){1}else{0}
$a == 'x' &
match{$a == 1 -> 1}
1 + true
toUpperCase(1)
foo(1)
if(1){2}else{3}""".split('\n')


def check_errors():
    """エラーの場所に ▲ を付けて並べる。"""
    for text, result in zip(ERRORS, neutral_results(ERRORS)):
        run = subprocess.run([os.environ['TE_CLI'], 'parse', '--p4-engine', 'ubnfc', '-'], input=text.encode(),
                             capture_output=True)
        at = json.loads(run.stdout)['diagnostic']['offset']
        if result['ast']:
            later = '書き方は正しいので、型を付ける側が言う'
        else:
            far = max(d['farthestOffset'] for d in result['diagnostics'])
            later = '同じ場所' if far == at else text[:far] + '▲' + text[far:]
        print('  いま %-36s 型中立 %s' % (text[:at] + '▲' + text[at:], later))


def rejected_texts():
    """テストから式らしい文字列を集める道具（java-diff/build_corpus.py）の出力を使う。"""
    run = subprocess.run([sys.executable, str(ROOT / 'rust/tinyexpression-rs/tests/java-diff/build_corpus.py')],
                         capture_output=True, check=True)
    texts = dict.fromkeys(row['formula'] for row in json_lines(run.stdout))
    parity = json.load(open(ROOT / 'src/test/resources/p4/ubnfc-parity/te-formulas.json', encoding='utf-8'))
    texts.update(dict.fromkeys(row['source'] for row in parity))
    return list(texts)


def natural_texts():
    return [line for line in open(HERE / 'natural.txt', encoding='utf-8').read().split('\n') if line and line[0] != '#']


def check_random(seed, count):
    compare(Generator(random.Random(seed)).formulas(count), 'でたらめな式（種 %d）' % seed)


def check_mixed(seed, count):
    compare(mixed_texts(seed, count), '入れ替えた式（種 %d）' % seed)


def mixed_texts(seed, count):
    rnd = random.Random(seed)
    texts, trees = corpus()
    chosen = [(t, tree) for t, tree in zip(texts, trees) if len(t) < 700 and '`' not in t]
    slots = [(text, n['span']) for text, tree in chosen for n in nodes(tree)
             if n['type'] in ('Or', 'Comparison', 'Additive', 'Postfix')]
    pool = sorted({text[a:b].strip() for text, (a, b) in slots if b - a < 160})
    made = set()
    while len(made) < count:
        text, (a, b) = rnd.choice(slots)
        part = rnd.choice(pool)
        made.add(text[:a] + ('(%s) ' if rnd.random() < .5 else '%s ') % part + text[b:])
    return sorted(made)


def check_write(place):
    """製品の試験が読む式。種を固定してあるので、同じ版なら同じ束になる。"""
    made = [Generator(random.Random(seed), wide=seed > 2).formulas(4000) for seed in range(1, 6)]
    made += [mixed_texts(seed, 4000) for seed in (1, 2)]
    tests = natural_texts() + [t for t in rejected_texts() if '\0' not in t]
    full = list(dict.fromkeys(t for part in made + [tests] for t in part))
    small = list(dict.fromkeys([t for part in made for t in part[::8]] + [t for t in tests if len(t) < 300]))
    place = Path(place)
    with open(place / 'full.jsonl', 'w', encoding='utf-8') as out:
        out.writelines(json.dumps({'text': t}, ensure_ascii=False) + '\n' for t in full)
    flags = [n is None and later is not None
             for n, later in zip(today(small), today(small, '--p4-engine', 'type-neutral'))]
    with open(place / 'corpus.jsonl', 'w', encoding='utf-8') as out:
        out.writelines(json.dumps({'text': t, 'new': True} if new else {'text': t}, ensure_ascii=False,
                                  separators=(',', ':')) + '\n' for t, new in zip(small, flags))
    print('full.jsonl %d 式、corpus.jsonl %d 式（新しく読める %d）' % (len(full), len(small), sum(flags)))


def nodes(tree):
    yield tree
    for v in tree['fields'].values():
        for x in v if isinstance(v, list) else [v]:
            if isinstance(x, dict):
                yield from nodes(x)


class Generator:
    """いまの文法の IR をたどって、文法どおりの式を作る。"""
    TOKENS = {
        'NUMBER': ['1', '2', '0', '3.5', '-1', '+2', '.5', '10', '1e3'],
        'IDENTIFIER': ['a', 'b', 'c', 'x1', 'foo', 'bar', 'price', 'inside', 'asset', 'iffy', 'notes', 'trueish', 'defaultRate'],
        'STRING': ["'a'", "'b'", '"c"', "''", "'a b'", "'1'", "'true'", "'x+y'"],
        'EOF': [''],
        'NUMBER_TYPE_WORD': ['number', 'float'], 'STRING_TYPE_WORD': ['string'], 'BOOLEAN_TYPE_WORD': ['boolean'],
        'OBJECT_TYPE_WORD': ['object'], 'RETURN_TYPE_WORD': ['number', 'float', 'string', 'boolean', 'object'],
    }
    # 決まり文句と同じ名前・決まり文句で始まる名前。製品の試験（write）だけで使う。
    TRICKY = ['numberOf', 'string', 'number', 'floatRate', 'booleanFlag', 'object', 'asNumber', 'as', 'returning',
              'returningX', 'inRange', 'in', 'internal', 'internals', 'call', 'calls', 'default', 'defaults', 'if', 'ifx',
              'match', 'matcher', 'else', 'external', 'externals', 'true', 'trueish', 'false', 'not', 'notify', 'sin',
              'sinus', 'trim', 'length', 'MONDAY', 'set', 'description', 'var', 'variables', 'import', 'e1', '_x']
    STARTS = ['Formula'] * 5 + ['Expression', 'BranchExpression', 'IfExpression', 'BooleanExpression', 'ArgumentExpression']
    WORD = re.compile(r'\w')

    def __init__(self, rnd, wide=False):
        self.wide = wide
        meaning = json.load(open(os.environ['P4_IR'], encoding='utf-8'))['semantics']
        self.node = {e['id']: e['node'] for e in meaning['expressions']}
        self.rule = {r['symbolId'].split('::')[1]: r['body'] for r in meaning['rules']}
        self.rnd, self.depth = rnd, dict.fromkeys(self.rule, 10 ** 6)
        for _ in range(40):
            for name, body in self.rule.items():
                self.depth[name] = min(self.depth[name], self.least(body))

    def least(self, at):
        """この部分を書き終えるのに、最低何段の規則が要るか。"""
        n = self.node[at]
        kind = n['kind']
        if kind == 'seq':
            return max([self.least(x) for x in n['items']] or [0])
        if kind == 'choice':
            return min(self.least(x) for x in n['alternatives'])
        if kind == 'optional' or kind == 'repeat' and not n['min']:
            return 0
        if kind in ('group', 'repeat'):
            return self.least(n['child'])
        return 1 + self.depth[n['symbolId'].split('::')[1]] if kind == 'ruleRef' else 0

    def formulas(self, count):
        made = {}
        while len(made) < count:
            start = self.rnd.choice(self.STARTS)
            text = self.make(start)
            if start == 'ArgumentExpression':
                text = 'max(%s)' % text
            if start == 'BranchExpression':
                text = 'if($c){%s}else{%s}' % (text, self.make(start))
            if 0 < len(text) < 400:
                made[text] = True
        return list(made)

    def make(self, start):
        self.out, self.limit = [], self.rnd.randint(6, 13)
        self.write(self.rule[start], 0)
        return ''.join(self.out)

    def write(self, at, depth):
        n, rnd = self.node[at], self.rnd
        kind = n['kind']
        if kind == 'seq':
            for x in n['items']:
                self.write(x, depth)
        elif kind == 'choice':
            options = n['alternatives']
            if depth >= self.limit:
                low = min(map(self.least, options))
                options = [x for x in options if self.least(x) == low]
            self.write(rnd.choice(options), depth)
        elif kind == 'group':
            self.write(n['child'], depth)
        elif kind == 'optional':
            if depth < self.limit and rnd.random() < .4:
                self.write(n['child'], depth)
        elif kind == 'repeat':
            if 'CodeBlock' in json.dumps(self.node[n['child']]):
                return      # コードブロックは行頭が要るので作らない
            times = n['min']
            while depth < self.limit and times < 3 and rnd.random() < .3:
                times += 1
            for _ in range(times):
                self.write(n['child'], depth)
        elif kind == 'ruleRef':
            self.write(self.rule[n['symbolId'].split('::')[1]], depth + 1)
        else:
            name = n.get('symbolId', '').split('::')[-1]
            words = self.TRICKY if self.wide and name == 'IDENTIFIER' and rnd.random() < .3 else self.TOKENS.get(name)
            self.emit(n['value'] if kind == 'literal' else rnd.choice(words))

    def emit(self, text):
        if self.out and text:
            glue = self.WORD.match(self.out[-1][-1]) and self.WORD.match(text)
            if self.wide and self.rnd.random() < .05:
                glue = False        # 続けて書いた語（`asstring` など）。読めないことも多い
            p = self.rnd.random()
            self.out.append(' ' if glue or p < .25 else '\n' if p < .27 else '/*c*/' if p < .28 else '')
        if text:
            self.out.append(text)
        self.out = [x for x in self.out if x]


def check_types():
    for title, texts in (('正しい式', usertypes.GOOD), ('間違えた式', usertypes.BAD)):
        print(' ', title)
        for text, tree in zip(texts, neutral(texts)):
            check = usertypes.Check(usertypes.TABLE, text)
            got = check.formula(tree)
            print('    %s %-8s %s' % ('×' if check.errors else '○', '' if check.errors else got, text))
            for where, why in check.errors:
                print('        %s → %s' % (brief(where, 40), why))


if __name__ == '__main__':
    globals()['check_' + sys.argv[1]](*(int(a) if a.isdigit() else a for a in sys.argv[2:]))
    sys.exit(1 if problems else 0)
