"""型中立の木から、素直な決まりだけで式の型を求める（いまの木の形には合わせない）。

  1. 字句・演算子・関数は、自分の型を持つ
  2. 変数の型は、その場に書いた型 > 宣言や引数に書いた型 > 宣言の値の型。どれもなければ「わからない」
  3. if・三項・match の型は、枝の型をそろえたもの（わからないものと T なら T、違えば「混ざり」）
  4. `+` は、どちらかが文字列なら文字列。両方ともわからなければ、わからない
  5. メソッドの型は、宣言に書いた型

答えは number・string・boolean・object・day・'mixed'（混ざり）・None（わからない）。
"""
from retype import B, DAYS, FUNCTIONS, MEMBERS, N, S, call_args, family_of, member_name


def join(types):
    known = {t for t in types if t is not None}
    return None if not known else known.pop() if len(known) == 1 else 'mixed'


class Infer:
    def __init__(self):
        self.variables, self.methods = {}, {}

    def formula(self, tree):
        f = tree['fields']
        self.methods = {m['fields']['name']: family_of(m['fields']['type']) for m in f['methods']}
        for d in f['declarations']:
            g = d['fields']
            value = self.expr(g['value']) if g['value'] else None
            self.variables[g['name']] = family_of(g['type']['fields']['name']) if g['type'] else value
        return self.expr(f['expression'])

    def expr(self, e):
        k, f = e['type'], e['fields']
        if k in ('Or', 'And', 'Xor', 'Comparison'):
            return B if f['op'] else self.expr(f['left'])
        if k == 'Membership':
            return B if f['candidates'] else self.expr(f['value'])
        if k == 'Additive':
            types = [self.expr(x) for x in [f['left']] + f['right']]
            if not f['op']:
                return types[0]
            if '-' in f['op']:
                return N
            return S if S in types else N if N in types else None
        if k == 'Multiplicative':
            return N if f['op'] else self.expr(f['left'])
        if k == 'Postfix':
            if not f['suffixes']:
                return self.expr(f['base'])
            last = f['suffixes'][-1]
            return S if last['type'] == 'Slice' else MEMBERS.get(member_name(last), (None,))[0]
        if k in ('Numeral', 'Text'):
            return N if k == 'Numeral' else S
        if k == 'Name':
            return B if f['text'] in ('true', 'false') else 'day' if f['text'] in DAYS else None
        if k == 'Variable':
            return family_of(f['type']['fields']['name']) if f['type'] else self.variables.get(f['name'])
        if k == 'Cast':
            return family_of(f['type'])
        if k == 'If' or (k == 'Paren' and f['thenExpr']):
            return join([self.expr(f['thenExpr']), self.expr(f['elseExpr'])])
        if k == 'Paren':
            return self.expr(f['value'])
        if k == 'Match':
            return join([self.expr(c['fields']['value']['fields']['value'])
                         for c in f['cases'] + ([f['default']] if f['default'] else [])])
        if k == 'Function':
            return FUNCTIONS.get(f['name'], (None,))[0]
        if k == 'External':
            return family_of(f['type']) if f['type'] else N
        if k == 'Call':
            return self.methods.get(f['name'])
        raise ValueError(k)
