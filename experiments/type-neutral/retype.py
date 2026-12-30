"""型中立の木に、後から型を付けて、いまの木（`tinyexpression parse` の JSON）に組み立て直す。

いまの文法が「候補を試す順」で決めていることを、ここでは名前の付いた決まりにした（HIDDEN_RULES）。
決まりを 1 つ外して組み立て直すと、その決まりが何式に要るかを数えられる。

型の決め方は、次の 2 つが基本になる。
  場所が型を求める   関数の引数、条件、計算の両側、宣言の型
  式の形が型を持つ   数や文字の字句、演算子、関数の答え
どちらからも決まらないときに、隠れた決まりが働く。
"""

N, S, B, O = 'number', 'string', 'boolean', 'object'
WORD = {N: 'Number', S: 'String', B: 'Boolean', O: 'Object'}
TYPE_NAMES = ('number', 'float', 'string', 'boolean', 'object')

HIDDEN_RULES = {
    'number-first': 'どの型にもなれる式（変数・メソッドの呼び出し・if）は、数とみなす',
    'if-is-any': 'if は、枝の中身の型に関係なく、どの型の式にもなれる',
    'ternary-is-number': '括弧つきの三項は、枝の中身に関係なく、数の式',
    'cond-eq-boolean': '条件の中の、型のわからないものどうしの `==` は、真偽の比較',
    'bare-comparison': '枝・引数の中の、比較 1 つだけの式は、真偽の包みを省く（形だけ）',
    'root-hint': '根が「型を書いた変数」だけのときは、書いた型の式に置き直す',
}
ALL = frozenset(HIDDEN_RULES)


class Fail(Exception):
    """この型の式としては読めない。"""


def node(kind, span, **fields):
    return {'type': kind, 'span': span, 'fields': fields}


def literal(text):
    """いまの木は、単引用符だけを外して持つ。"""
    if len(text) >= 2 and text[0] == "'" and text[-1] == "'":
        return text[1:-1]
    return text


def family_of(name):
    return {'number': N, 'float': N, 'string': S, 'boolean': B, 'object': O}.get((name or '').lower())


# 組み込みの関数の表。いまは 1 つずつが文法の規則で、足すたびに文法・評価器を直している。
#   引数: any=式なら何でも、string・number・boolean=その型の式、variable=変数だけ、day=曜日の名前
#   名前の後ろの * は 0 個以上、+ は 1 個以上
FUNCTIONS = {
    'sin': (N, 'SinExpr', [('arg', 'any')]), 'cos': (N, 'CosExpr', [('arg', 'any')]),
    'tan': (N, 'TanExpr', [('arg', 'any')]), 'sqrt': (N, 'SqrtExpr', [('arg', 'any')]),
    'abs': (N, 'AbsExpr', [('arg', 'any')]), 'round': (N, 'RoundExpr', [('arg', 'any')]),
    'ceil': (N, 'CeilExpr', [('arg', 'any')]), 'floor': (N, 'FloorExpr', [('arg', 'any')]),
    'log': (N, 'LogExpr', [('arg', 'any')]), 'exp': (N, 'ExpExpr', [('arg', 'any')]),
    'random': (N, 'RandomExpr', []),
    'min': (N, 'MinExpr', [('first', 'any'), ('rest*', 'any')]),
    'max': (N, 'MaxExpr', [('first', 'any'), ('rest*', 'any')]),
    'pow': (N, 'PowExpr', [('base', 'any'), ('exponent', 'any')]),
    'toNum': (N, 'ToNumExpr', [('value', S), ('defaultValue', 'any')]),
    'len': (N, 'LengthExpr', [('value', S)]), 'length': (N, 'LengthExpr', [('value', S)]),
    'toUpperCase': (S, 'ToUpperCaseExpr', [('value', S)]),
    'toLowerCase': (S, 'ToLowerCaseExpr', [('value', S)]),
    'trim': (S, 'TrimExpr', [('value', S)]),
    'startsWith': (B, 'StartsWithExpr', [('value', S), ('patterns+', S)]),
    'endsWith': (B, 'EndsWithExpr', [('value', S), ('patterns+', S)]),
    'contains': (B, 'ContainsExpr', [('value', S), ('patterns+', S)]),
    'isPresent': (B, 'IsPresentExpr', [('value', 'variable')]),
    'inTimeRange': (B, 'InTimeRangeExpr', [('startHour', N), ('endHour', N)]),
    'inDayTimeRange': (B, 'InDayTimeRangeExpr',
                       [('startDay', 'day'), ('startHour', N), ('endDay', 'day'), ('endHour', N)]),
    'not': (B, 'NotExpr', [('value', B)]),
}
# `$x.trim()` のように、受け手に付けて呼ぶ形。
MEMBERS = {
    'toUpperCase': (S, 'ToUpperCaseDotExpr'), 'toLowerCase': (S, 'ToLowerCaseDotExpr'),
    'trim': (S, 'TrimDotExpr'), 'length': (N, 'LengthDotExpr'),
    'startsWith': (B, 'StartsWithDotExpr'), 'endsWith': (B, 'EndsWithDotExpr'),
    'contains': (B, 'ContainsDotExpr'),
}
DAYS = frozenset(('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'))


def member_name(suffix):
    return suffix['fields']['name'].lstrip('.').strip()


def call_args(call):
    return call['fields']['args']['fields']['values'] if call['fields']['args'] else []


# ── 式の段を下りる。途中に演算子があれば Fail ──────────────────────────────
def comparison_of(e):
    for _ in range(3):      # Or → And → Xor
        if e['fields']['op']:
            raise Fail
        e = e['fields']['left']
    return e


def membership_of(cmp):
    if cmp['fields']['op']:
        raise Fail
    return cmp['fields']['left']


def additive_of(mem):
    if mem['fields']['candidates'] is not None:
        raise Fail
    return mem['fields']['value']


def postfix_of(add):
    for _ in range(2):      # Additive → Multiplicative
        if add['fields']['op']:
            raise Fail
        add = add['fields']['left']
    return add


def bare(e):
    """演算子も後置も付かない 1 つの式なら、その節。違えば None。"""
    try:
        p = postfix_of(additive_of(membership_of(comparison_of(e))))
    except Fail:
        return None
    return None if p['fields']['suffixes'] else p['fields']['base']


def own_span(p):
    """後置まで含めた 1 つの式の位置。いまの木は、`true` の後ろの空白を位置に含めない。"""
    f = p['fields']
    if f['suffixes']:
        return [p['span'][0], f['suffixes'][-1]['span'][1]]
    if f['base']['type'] == 'Name':
        return [p['span'][0], p['span'][0] + len(f['base']['fields']['text'])]
    return f['base']['span']


class Retype:
    def __init__(self, rules=ALL):
        self.rules = rules
        self.memo = {}      # (節, 型) → 組み立てた木。None は「その型では読めない」

    def as_type(self, e, family):
        key = (id(e), family)
        if key not in self.memo:
            build = {N: self.number, S: self.string, B: self.boolean, O: self.object}[family]
            try:
                self.memo[key] = build(e)
            except Fail:
                self.memo[key] = None
        if self.memo[key] is None:
            raise Fail
        return self.memo[key]

    def fits(self, e, family):
        try:
            return self.as_type(e, family)
        except Fail:
            return None

    # ── 数 ─────────────────────────────────────────────────────────────
    def number(self, e):
        return self.number_add(additive_of(membership_of(comparison_of(e))))

    def number_add(self, add):
        f = add['fields']
        return node('BinaryExpr', add['span'], left=self.number_term(f['left']), op=f['op'],
                    right=[self.number_term(r) for r in f['right']])

    def number_term(self, mul):
        f = mul['fields']
        return node('BinaryExpr', mul['span'], left=self.number_factor(f['left']), op=f['op'],
                    right=[self.number_factor(r) for r in f['right']])

    def number_factor(self, p):
        base = p['fields']['base']
        if p['fields']['suffixes']:
            return self.member(p, N)
        if base['type'] == 'Numeral':
            return base['fields']['text']
        return self.anywhere(base, N)

    # ── 文字列 ───────────────────────────────────────────────────────────
    def string(self, e):
        return self.string_add(additive_of(membership_of(comparison_of(e))))

    def string_add(self, add):
        f = add['fields']
        if any(op != '+' for op in f['op']):
            raise Fail
        return node('StringConcatExpr', add['span'], left=self.string_term(f['left']), op=f['op'],
                    right=[self.string_term(r) for r in f['right']])

    def string_term(self, mul):
        if mul['fields']['op']:
            raise Fail
        p = mul['fields']['left']
        base, f = p['fields']['base'], p['fields']['base']['fields']
        if p['fields']['suffixes']:
            return self.slices(p)
        if base['type'] == 'Text':
            return literal(f['text'])
        if base['type'] == 'Cast':
            if f['type'] not in ('string', 'String'):
                raise Fail
            return node('StringCastVariableRefExpr', base['span'], name=f['name'])
        if base['type'] == 'Variable' and f['type'] and f['type']['fields']['explicit'] \
                and family_of(f['type']['fields']['name']) == S:
            return node('StringTypedVariableRefExpr', base['span'], name=f['name'])
        return self.anywhere(base, S)

    def slices(self, p):
        """`$x[0:3]`・`$x.trim()[1:]`。いまの文法は 2 段まで。"""
        base, suffixes = p['fields']['base'], p['fields']['suffixes']
        cut = [s for s in suffixes if s['type'] == 'Slice']
        head = suffixes[:len(suffixes) - len(cut)]
        if suffixes[len(head):] != cut or len(head) > 1 or len(cut) > 2:
            raise Fail
        if not cut:
            return self.member(p, S)
        start = p['span'][0]
        if head:
            value = self.member({'span': [start, head[0]['span'][1]], 'fields': {'base': base, 'suffixes': head}}, S)
        else:
            value = self.slice_receiver(base)
        for s in cut:
            index = {k: self.as_type(v, N) if v else None for k, v in s['fields'].items()}
            value = node('SliceExpr', [start, s['span'][1]], value=value,
                         start=index['start'], end=index['end'], step=index['step'])
        return value

    def slice_receiver(self, base):
        if base['type'] == 'Text':
            return literal(base['fields']['text'])
        if base['type'] == 'Paren' and base['fields']['thenExpr'] is None:
            inner = bare(base['fields']['value'])
            if inner is not None and inner['type'] == 'Variable':
                return self.variable(inner)
            return self.as_type(base['fields']['value'], S)
        if base['type'] in ('Variable', 'Call', 'Function', 'External'):
            return self.anywhere(base, S)
        raise Fail

    # ── 真偽 ────────────────────────────────────────────────────────────
    def boolean(self, e):
        return self.tower(e, ('BooleanOrExpr', 'BooleanAndExpr', 'BooleanXorExpr'))

    def tower(self, e, kinds):
        if not kinds:
            return self.boolean_factor(e)
        f = e['fields']
        return node(kinds[0], e['span'], left=self.tower(f['left'], kinds[1:]), op=f['op'],
                    right=[self.tower(r, kinds[1:]) for r in f['right']])

    def boolean_factor(self, cmp):
        left = cmp['fields']['left']
        if cmp['fields']['op']:
            value = self.compare(cmp, (B, N, S) if 'cond-eq-boolean' in self.rules else (N, S, B))
            return node('BooleanFactorExpr', cmp['span'], value=value)
        value = self.boolean_atom(left)
        span = left['span'] if left['fields']['candidates'] is not None else own_span(postfix_of(left['fields']['value']))
        return node('BooleanFactorExpr', span, value=value)

    def compare(self, cmp, order):
        for family in order:
            if family != N and cmp['fields']['op'] not in ('==', '!='):
                continue
            try:
                return self.compare_as(cmp, family)
            except Fail:
                pass
        raise Fail

    def compare_as(self, cmp, family):
        f = cmp['fields']
        kind, side = {
            N: ('ComparisonExpr', lambda m: self.number_add(additive_of(m))),
            S: ('StringComparisonExpr', lambda m: self.string_add(additive_of(m))),
            B: ('BooleanEqualityExpr', self.boolean_atom),
        }[family]
        return node(kind, cmp['span'], left=side(f['left']), op=f['op'], right=side(f['right']))

    def boolean_atom(self, mem):
        f = mem['fields']
        if f['candidates'] is not None:
            return node('InExpr', mem['span'], value=self.string_add(f['value']),
                        candidates=[self.plain(a, S) for a in f['candidates']['fields']['values']])
        p = postfix_of(f['value'])
        base = p['fields']['base']
        if p['fields']['suffixes']:
            return self.member(p, B)
        if base['type'] == 'Name':
            if base['fields']['text'] in ('true', 'false'):
                return base['fields']['text']
            raise Fail
        return self.anywhere(base, B)

    # ── オブジェクト ───────────────────────────────────────────────────────
    def object(self, e):
        for family in (N, S, B):
            got = self.fits(e, family)
            if got:
                return node('ObjectExpr', e['span'], value=got)
        base = bare(e)
        if base and base['type'] == 'External':
            return node('ObjectExpr', e['span'], value=self.external(base, O))
        raise Fail

    # ── どの型の式の中でも同じ形のもの ───────────────────────────────────────
    def anywhere(self, base, family):
        kind, f = base['type'], base['fields']
        if kind == 'Variable':
            return self.variable(base)
        if kind == 'Call':
            return node('MethodInvocationExpr', base['span'], name=f['name'], args=self.arguments(f['args']))
        if kind == 'If':
            if 'if-is-any' not in self.rules:
                self.as_type(f['thenExpr'], family), self.as_type(f['elseExpr'], family)
            return self.choice('IfExpr', base['span'], f['condition'], f)
        if kind == 'Paren':
            if f['thenExpr'] is None:
                return self.as_type(f['value'], family)
            if 'ternary-is-number' not in self.rules:
                self.as_type(f['thenExpr'], family), self.as_type(f['elseExpr'], family)
            elif family != N:
                raise Fail
            return self.choice('TernaryExpr', base['span'], f['value'], f)
        if kind == 'Match':
            return self.match(base, family)
        if kind == 'External':
            return self.external(base, family)
        if kind == 'Function':
            return self.function(base, family)
        raise Fail

    def choice(self, kind, span, condition, f):
        return node(kind, span, condition=self.as_type(condition, B),
                    thenExpr=self.branch(f['thenExpr']), elseExpr=self.branch(f['elseExpr']))

    @staticmethod
    def variable(base):
        t = base['fields']['type']
        name = t['fields']['name'] if t else None
        if name is not None and family_of(name) is None:
            raise Fail      # 利用者の型の名前。いまの木では表せない
        return node('VariableRefExpr', base['span'], name=base['fields']['name'], type=name)

    def match(self, base, family):
        word, f = WORD[family], base['fields']
        if f['default'] is None:
            raise Fail      # いまの言語は default が要る

        def value(v):
            return node(word + 'CaseValueExpr', v['span'], value=self.as_type(v['fields']['value'], family))

        cases = [node(word + 'CaseExpr', c['span'], condition=self.as_type(c['fields']['condition'], B),
                      value=value(c['fields']['value'])) for c in f['cases']]
        default = node(word + 'DefaultCaseExpr', f['default']['span'], value=value(f['default']['fields']['value']))
        return node(word + 'MatchExpr', base['span'], firstCase=cases[0], moreCases=cases[1:], defaultCase=default)

    def external(self, base, family):
        f = base['fields']
        declared = N if f['type'] is None else family_of(f['type']) if f['type'] in TYPE_NAMES else None
        if declared != family:
            raise Fail
        return node('External%sInvocationExpr' % WORD[family], base['span'],
                    className=self.qualified(f['className']), name=f['name'], args=self.arguments(f['args']))

    @staticmethod
    def qualified(q):
        return q and node('QualifiedNameExpr', q['span'], head=q['fields']['head'], tail=q['fields']['tail'])

    def function(self, base, family):
        found = FUNCTIONS.get(base['fields']['name'])
        if found is None or found[0] != family:
            raise Fail
        args, out = call_args(base), {}
        for name, want in found[2]:
            if name[-1] in '*+':
                if name[-1] == '+' and not args:
                    raise Fail
                out[name[:-1]], args = [self.parameter(a, want) for a in args], []
            else:
                if not args:
                    raise Fail
                out[name], args = self.parameter(args[0], want), args[1:]
        if args:
            raise Fail
        return node(found[1], base['span'], **out)

    def parameter(self, arg, want):
        if want == 'any':
            return self.argument(arg)
        if want in (N, S, B):
            return self.plain(arg, want)
        base = None if arg['fields']['thenExpr'] else bare(arg['fields']['value'])
        if want == 'variable' and base and base['type'] == 'Variable':
            return self.variable(base)
        if want == 'day' and base and base['type'] == 'Name' and base['fields']['text'] in DAYS:
            return base['fields']['text']
        raise Fail

    def plain(self, arg, family):
        if arg['fields']['thenExpr'] is not None:
            raise Fail
        return self.as_type(arg['fields']['value'], family)

    def member(self, p, family):
        """`$x.trim()`。受け手は、いまの文法が許すもの（変数か、文字列の関数）だけ。"""
        base, suffixes = p['fields']['base'], p['fields']['suffixes']
        if len(suffixes) != 1 or suffixes[0]['type'] != 'MemberCall':
            raise Fail
        found, args = MEMBERS.get(member_name(suffixes[0])), call_args(suffixes[0])
        if found is None or found[0] != family or bool(args) != (family == B):
            raise Fail
        if base['type'] == 'Variable':
            receiver = self.variable(base)
        elif family == B and base['type'] == 'Function' and base['fields']['name'] in ('toLowerCase', 'toUpperCase', 'trim'):
            receiver = self.function(base, S)
        else:
            raise Fail
        if family == B:
            return node(found[1], own_span(p), value=receiver, patterns=[self.plain(a, S) for a in args])
        return node(found[1], own_span(p), value=receiver)

    def arguments(self, args):
        return args and node('ArgumentsExpr', args['span'], values=[self.argument(a) for a in args['fields']['values']])

    # ── 場所が型を求めない所 ───────────────────────────────────────────────
    def open_type(self, e):
        order = (N, B, S) if 'number-first' in self.rules else (S, B, N)
        for family in order + (O,):
            got = self.fits(e, family)
            if got is not None:
                return got
        return None

    def bare_comparison(self, e, order):
        if 'bare-comparison' not in self.rules:
            return None
        try:
            cmp = comparison_of(e)
            return self.compare(cmp, order) if cmp['fields']['op'] else None
        except Fail:
            return None

    def argument(self, a):
        f = a['fields']
        if f['thenExpr'] is not None:
            value = self.choice('TernaryExpr', a['span'], f['value'], f)
        else:
            value = self.bare_comparison(f['value'], (N, S)) or self.expression(f['value'])
        return node('ArgumentExpressionExpr', a['span'], value=value)

    def branch(self, e):
        value = self.bare_comparison(e, (N, S, B)) or self.open_type(e)
        if value is None:
            raise Fail
        return node('BranchExpressionExpr', e['span'], value=value)

    def expression(self, e):
        value = self.open_type(e)
        if value is None:
            base = bare(e)
            if not base or base['type'] != 'Paren' or base['fields']['thenExpr'] is not None:
                raise Fail
            value = self.expression(base['fields']['value'])
        return node('ExpressionExpr', e['span'], value=value)

    # ── 根に型が書いてあるとき（いまは lib.rs・select.rs・family_projection.rs の 3 か所にある） ──
    def written_types(self, e, in_match=False):
        base = bare(e)
        if base is None:
            return []
        kind, f = base['type'], base['fields']
        if kind == 'Variable' and f['type']:
            return [family_of(f['type']['fields']['name'])]
        if kind == 'Cast':
            return [S]
        if kind == 'Paren' and f['thenExpr'] is None:
            return self.written_types(f['value'], in_match)
        if kind == 'Match' and not in_match and f['default']:
            return [t for c in f['cases'] + [f['default']]
                    for t in self.written_types(c['fields']['value']['fields']['value'], True)]
        return []

    @staticmethod
    def root_match(e):
        base = bare(e)
        while base and base['type'] == 'Paren' and base['fields']['thenExpr'] is None:
            base = bare(base['fields']['value'])
        return base if base and base['type'] == 'Match' else None

    def root(self, e, document, length):
        plain = self.expression(e)
        hints = self.written_types(e) if 'root-hint' in self.rules else []
        if not hints:
            return plain
        if len(set(hints)) > 1:
            raise Fail
        family, match = hints[0], self.root_match(e)
        if match is None:
            if family == N:
                return plain
            value = self.as_type(e, family)
        else:
            if family == O:
                raise Fail
            value = self.match(match, family)
            read_as = next(t for t in (N, B, S) if self.fits(e, t))     # ヒントを見る前に決まっていた型
            if not document and read_as == family:
                return node('ExpressionExpr', plain['span'], value=value)
        # いまの実装は、置き直した式の位置を、式の全体（注釈や空白も含む）に広げる。
        if document:
            span = e['span']
        else:
            span = [value['fields']['left']['span'][0] if value['type'] == 'BooleanOrExpr' else 0, length]
        return node('ExpressionExpr', span, value=dict(value, span=span))

    # ── 宣言・メソッド・全体 ───────────────────────────────────────────────
    def declaration(self, d):
        f = d['fields']
        families = [family_of(f['type']['fields']['name'])] if f['type'] else [N, S, B, O]
        for family in families:
            value = f['value'] and family and self.fits(f['value'], family)
            if family is None or (f['value'] and value is None):
                continue
            only = f['onlyIfAbsent'] and node('OnlyIfAbsentExpr', f['onlyIfAbsent']['span'])
            return node(WORD[family] + 'VariableDeclarationExpr', d['span'], varName=f['name'], onlyIfAbsent=only,
                        value=value, desc=f['description'])
        raise Fail

    def method(self, m):
        f = m['fields']
        params = f['parameters']['fields']['values'] if f['parameters'] else []
        if f['type'] not in TYPE_NAMES or any(p['fields']['type'] not in TYPE_NAMES + (None,) for p in params):
            raise Fail
        family = family_of(f['type'])
        return node(WORD[family] + 'MethodDeclarationExpr', m['span'], methodName=f['name'],
                    parameters=f['parameters'] and node('MethodParametersExpr', f['parameters']['span'], values=[
                        node('MethodParameterExpr', p['span'], paramName=p['fields']['name'], type=p['fields']['type'])
                        for p in params]),
                    expression=self.as_type(f['expression'], family))

    def formula(self, t):
        f = t['fields']
        for a in f['annotations']:
            for p in a['fields']['parameters']:
                self.expression(p['fields']['value'])
        document = any(f[k] for k in ('imports', 'declarations', 'methods', 'codeBlocks', 'annotations'))
        return node('FormulaExpr', t['span'],
                    imports=[node('ImportDeclarationExpr', i['span'], className=self.qualified(i['fields']['className']),
                                  method=i['fields']['method'], alias=i['fields']['alias']) for i in f['imports']],
                    declarations=[self.declaration(d) for d in f['declarations']],
                    expression=self.root(f['expression'], document, t['span'][1]),
                    methods=[self.method(m) for m in f['methods']],
                    codeBlocks=[node('CodeBlockExpr', c['span'], source=c['fields']['source']) for c in f['codeBlocks']])


def rebuild(tree, rules=ALL):
    """いまの木。型が合わない式は None。"""
    try:
        return Retype(rules).formula(tree)
    except Fail:
        return None
