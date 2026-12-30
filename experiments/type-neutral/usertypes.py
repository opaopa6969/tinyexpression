"""利用者の型を、文法の外の表で渡せるかの試し。

表は 3 種類の型だけを持つ。どれもデータの形で、継承もメソッドもない。
  候補   {"candidates": [...]}            名前の付いた候補のどれか
  数     {"number": {"min": 0, "max": 9}} 範囲つきの数（計算すると、ただの数になる）
  項目   {"record": {名前: 型, ...}}       項目の組

型を足しても、文法（neutral.ubnf）も、この検査も変わらない。変わるのは TABLE だけ。
"""
from retype import B, DAYS, FUNCTIONS, MEMBERS, N, O, S, Fail, call_args, comparison_of, family_of, member_name

TABLE = {
    'types': {
        'Rank': {'candidates': ['gold', 'silver', 'bronze']},
        'Yen': {'number': {'min': 0}},
        'Item': {'record': {'name': 'string', 'price': 'Yen', 'count': 'number'}},
        'Order': {'record': {'rank': 'Rank', 'total': 'Yen', 'first': 'Item', 'paid': 'boolean'}},
    },
    'variables': {'order': 'Order', 'rank': 'Rank'},
    'functions': {'discount': {'args': ['Yen', 'Rank'], 'returns': 'Yen'}},
}

GOOD = """$order.total * 2
$order.first.price * $order.first.count
$order.rank == gold
gold == $order.rank
$order.rank.in(gold, silver)
if($order.rank == gold){$order.total}else{0}
match{$rank == gold -> 3, $rank == silver -> 2, $rank == bronze -> 1}
discount($order.total, $order.rank)
discount(100, silver) + 1
var $r as Rank set bronze; $r == gold
call price($order) Yen price($o as Order){ $o.total }
external returning as Rank classify($order.total) == gold
(Rank)$x == silver""".split('\n')

BAD = """$order.rank == gald
$order.totl + 1
$order.total.name
match{$rank == gold -> 3, $rank == silver -> 2}
match{$rank == gold -> 3, $order.total > 10 -> 2}
discount(-1, silver)
discount('100', silver)
discount(100, 'silver')
$order.rank + 1
if($order.paid){gold}else{0}
var $r as Lank set 1; $r""".split('\n')


class Check:
    """型は名前で持つ（'number' や 'Rank'）。None は「わからない」で、何にでも合う。"""

    def __init__(self, table, source):
        self.table, self.source = table, source
        self.variables, self.methods, self.errors = dict(table['variables']), {}, []

    # ── 型の表を引く ──────────────────────────────────────────────────────
    def shape(self, name, kind):
        """name が利用者の型で、kind（candidates・number・record）の形なら、その中身。"""
        return self.table['types'].get(name, {}).get(kind)

    def plain(self, name):
        """範囲つきの数は、計算や比較ではただの数。"""
        return N if self.shape(name, 'number') is not None else name

    def known(self, name, at):
        found = family_of(name) or (name if name in self.table['types'] else None)
        if found is None:
            self.error(at, '型 %s は表にない（ある型: %s）' % (name, '・'.join(self.table['types'])))
        return found

    def text(self, at):
        return self.source[at['span'][0]:at['span'][1]].strip()

    def error(self, at, message):
        self.errors.append((self.text(at), message))

    def fit(self, got, want, at):
        """got の式を、want を求める場所に置く。答えは、その場所での型。"""
        if want is None or got is None or want in (got, O) or self.plain(got) == self.plain(want):
            return got if want is None or got is not None else want
        self.error(at, 'ここは %s のはずだが、%s' % (want, got))
        return want

    # ── 式。want は場所が求める型 ───────────────────────────────────────────
    def expr(self, e, want=None):
        return getattr(self, 'on_' + e['type'])(e, e['fields'], want)

    def logic(self, e, f, want):
        if not f['op']:
            return self.expr(f['left'], want)
        for x in [f['left']] + f['right']:
            self.expr(x, B)
        return self.fit(B, want, e)

    on_Or = on_And = on_Xor = logic

    def on_Comparison(self, e, f, want):
        if not f['op']:
            return self.expr(f['left'], want)
        # 名前だけの側（`gold == $rank`）は、反対側の型で読む。だから、先に型がわかる側から決める。
        first, second = f['left'], f['right']
        if self.is_name(first):
            first, second = second, first
        left = self.expr(first)
        right = self.expr(second, left if self.table['types'].get(left) else None)
        if None not in (left, right) and self.plain(left) != self.plain(right) and not self.errors:
            self.error(e, '%s と %s は比べられない' % (left, right))
        return self.fit(B, want, e)

    def is_name(self, mem):
        text = self.text(mem)
        return text.isidentifier() and text not in ('true', 'false')

    def on_Membership(self, e, f, want):
        if f['candidates'] is None:
            return self.expr(f['value'], want)
        subject = self.expr(f['value'])
        for a in f['candidates']['fields']['values']:
            self.expr(a['fields']['value'], subject)
        return self.fit(B, want, e)

    def on_Additive(self, e, f, want):
        if not f['op']:
            return self.expr(f['left'], want)
        parts = [f['left']] + f['right']
        types = [self.expr(x) for x in parts]
        got = S if S in types and '-' not in f['op'] else N
        for x, t in zip(parts, types):
            self.fit(t, got, x)
        return self.fit(got, want, e)

    def on_Multiplicative(self, e, f, want):
        if not f['op']:
            return self.expr(f['left'], want)
        for x in [f['left']] + f['right']:
            self.expr(x, N)
        return self.fit(N, want, e)

    def on_Postfix(self, e, f, want):
        if not f['suffixes']:
            return self.expr(f['base'], want)
        got = self.expr(f['base'])
        for s in f['suffixes']:
            if s['type'] == 'Field':
                got = self.field(e, got, member_name(s))
            elif s['type'] == 'Slice':
                self.fit(got, S, e)
                got = S
            else:
                got = MEMBERS.get(member_name(s), (None,))[0]
        return self.fit(got, want, e)

    def field(self, e, owner, name):
        items = self.shape(owner, 'record')
        if items is None:
            self.error(e, '%s には項目がない' % (owner or '型のわからないもの'))
        elif name not in items:
            self.error(e, '%s に項目 %s はない（ある項目: %s）' % (owner, name, '・'.join(items)))
        else:
            return items[name]
        return None

    def on_Numeral(self, e, f, want):
        limits = self.shape(want, 'number')
        if limits is not None:
            value = float(f['text'])
            if value < limits.get('min', value) or value > limits.get('max', value):
                self.error(e, '%s の範囲の外' % want)
        return self.fit(N, want, e)

    def on_Text(self, e, f, want):
        return self.fit(S, want, e)

    def on_Name(self, e, f, want):
        name = f['text']
        if name in ('true', 'false'):
            return self.fit(B, want, e)
        candidates = self.shape(want, 'candidates')
        if name in DAYS and candidates is None:
            return 'day'
        if candidates is None:
            self.error(e, '%s が何の名前かわからない' % name)
        elif name not in candidates:
            self.error(e, '%s に %s はない（ある候補: %s）' % (want, name, '・'.join(candidates)))
        return want

    def on_Variable(self, e, f, want):
        got = self.known(f['type']['fields']['name'], e) if f['type'] else self.variables.get(f['name'])
        return self.fit(got, want, e)

    def on_Cast(self, e, f, want):
        return self.fit(self.known(f['type'], e), want, e)

    def on_Paren(self, e, f, want):
        if f['thenExpr'] is None:
            return self.expr(f['value'], want)
        self.expr(f['value'], B)
        return self.same([f['thenExpr'], f['elseExpr']], want)

    def on_If(self, e, f, want):
        self.expr(f['condition'], B)
        return self.same([f['thenExpr'], f['elseExpr']], want)

    def same(self, parts, want):
        """枝の型をそろえる。"""
        types = [self.expr(p, want) for p in parts]
        known = {self.plain(t) for t in types if t}
        if len(known) > 1:
            self.error(parts[-1], '枝の型がそろっていない（%s）' % '・'.join(sorted(known)))
        return types[0] if len(set(types)) == 1 else known.pop() if len(known) == 1 else None

    def on_Match(self, e, f, want):
        subjects, covered = set(), []
        for c in f['cases']:
            condition = c['fields']['condition']
            self.expr(condition, B)
            subject, value = self.candidate_case(condition)
            subjects.add(subject)
            covered.append(value)
        if f['default'] is None:
            self.exhaustive(e, subjects, covered)
        return self.same([c['fields']['value']['fields']['value'] for c in f['cases'] + [f['default']] if c], want)

    def exhaustive(self, e, subjects, covered):
        """default のない match は、1 つの候補の型の、すべての場合を書いてあるときだけ正しい。"""
        if len(subjects) != 1 or None in subjects:
            return self.error(e, '場合がそろっているか確かめられないので、default が要る')
        _, name = subjects.pop()
        missing = [c for c in self.shape(name, 'candidates') if c not in covered]
        if missing:
            self.error(e, '%s の場合がない: %s' % (name, '・'.join(missing)))

    def candidate_case(self, condition):
        """`$rank == gold` の形なら ((書かれた式, 型), 候補)。違えば (None, None)。"""
        try:
            f = comparison_of(condition)['fields']
        except Fail:
            return None, None
        quiet = Check(self.table, self.source)
        quiet.variables, quiet.methods = self.variables, self.methods
        if f['op'] == '==':
            name = quiet.expr(f['left'])
            if self.shape(name, 'candidates') is not None:
                return (self.text(f['left']), name), self.text(f['right'])
        return None, None

    def on_Function(self, e, f, want):
        args, own = [a['fields']['value'] for a in call_args(e)], self.table['functions'].get(f['name'])
        if own is not None:
            if len(args) != len(own['args']):
                self.error(e, '%s の引数は %d 個' % (f['name'], len(own['args'])))
            for a, t in zip(args, own['args']):
                self.expr(a, t)
            return self.fit(own['returns'], want, e)
        for a in args:
            self.expr(a)
        if f['name'] not in FUNCTIONS:
            self.error(e, '関数 %s は表にない' % f['name'])
            return None
        return self.fit(FUNCTIONS[f['name']][0], want, e)

    def on_External(self, e, f, want):
        for a in call_args(e):
            self.expr(a['fields']['value'])
        return self.fit(self.known(f['type'], e) if f['type'] else N, want, e)

    def on_Call(self, e, f, want):
        for a in call_args(e):
            self.expr(a['fields']['value'])
        return self.fit(self.methods.get(f['name']), want, e)

    # ── 全体 ────────────────────────────────────────────────────────────
    def formula(self, tree):
        f = tree['fields']
        self.methods = {m['fields']['name']: self.known(m['fields']['type'], m) for m in f['methods']}
        for d in f['declarations']:
            g = d['fields']
            want = self.known(g['type']['fields']['name'], g['type']) if g['type'] else None
            got = self.expr(g['value'], want) if g['value'] else None
            self.variables[g['name']] = want or got
        outer = self.variables
        for m in f['methods']:
            g = m['fields']
            params = g['parameters']['fields']['values'] if g['parameters'] else []
            self.variables = dict(outer, **{p['fields']['name']: p['fields']['type'] and self.known(p['fields']['type'], p)
                                            for p in params})
            self.expr(g['expression'], self.methods[g['name']])
        self.variables = outer
        return self.expr(f['expression'])
