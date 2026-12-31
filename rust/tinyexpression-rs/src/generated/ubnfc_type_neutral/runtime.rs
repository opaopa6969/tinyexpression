use super::api::*;
use super::ast::tree::AstTree;
use super::rt::{
    diag::{Diag, Diagnostics, DisplayDiagnostics, DisplaySnapshot},
    input::Input,
    lexcache::{LexCache, SkipCache},
    memo::{Key, Memo, PreparedKey},
    scope::{Checkpoint, ScopeStore},
};

// issue #35 / D-070: ネイティブスタック番兵と、それに当たったときのエスカレーション先
// thread のサイズをここへ集める。Rust cannot recover from native stack overflow, so a
// proactive check must fire before the real stack is exhausted — but the check cannot
// know the calling thread's actual stack size. 既定呼出し（呼出し元 thread で直接走る）は
// 保守的な小さい値のままにし（呼出し元が明示的に小さい stack で呼んでも安全）、
// `max_depth` にまだ達していないのに番兵へ当たったときだけ、`max_depth` から見積もった
// 十分な stack を持つ専用 thread へ 1 度だけエスカレーションする（`parse_with_options` /
// `parse_entry_with_options` 側。外部 `TokenScanner` を受け取る `parse_with_scanner` は
// 任意の状態を持つ scanner を thread 境界へ渡せないので対象外 — 既知の制約として
// docs/reports/2026-09-24-runtime-limits.md に記録）。
//
// 実測（同報告）: JSON 入れ子（typed AST）は深さ単位（`enter_rule` 呼出し）あたり約 568 byte、
// P4 の括弧入れ子は約 620–750 byte。3 倍前後の安全率を見て 1 深さ単位 2048 byte とする。
/// 既定呼出し（呼出し元 thread）の番兵。旧来の固定値のまま（呼出し元が 1 MiB 未満の
/// 明示的に小さい stack で呼んでも安全）。
pub(crate) const NATIVE_STACK_SENTINEL_BYTES: usize = 256 * 1024;
/// エスカレーション先 thread が使ってよい native stack の目安（byte）。
pub(crate) fn escalated_stack_budget(max_depth: usize) -> usize {
    const BYTES_PER_DEPTH: usize = 2048;
    max_depth.saturating_mul(BYTES_PER_DEPTH)
}
/// エスカレーション先 thread に実際に確保する stack size。番兵の閾値より確実に大きくし
/// （番兵が実枯渇より先に必ず発火するように）、下限 8 MiB・上限 512 MiB に丸める。
pub(crate) fn escalated_thread_stack_bytes(max_depth: usize) -> usize {
    escalated_stack_budget(max_depth)
        .saturating_add(2 * 1024 * 1024)
        .clamp(8 * 1024 * 1024, 512 * 1024 * 1024)
}

// issue #35 / D-071: 既定の `arena_entries`（2,000,000）は 1 MB の入力を typed AST 付きで
// 解析すると足りない（実測 4.29 entries/byte、docs/reports/2026-09-24-runtime-limits.md）。
// 明示的に小さい値を設定したテスト・呼出し（`resource_limits_fail_without_partial_success` 等）
// を壊さないよう、既定値と厳密に一致するときだけ入力長に比例して引き上げる。
/// 実測の最大（Operators-512 の 9.00 entries/byte）に約 1.8 倍の安全率を見た値。
const ARENA_ENTRIES_PER_BYTE: usize = 16;
/// 既定スケーリングの上限（約 2,000,000 byte 入力相当）。それを超える入力は
/// `arena_entries` を明示するか、`ResourceLimits::default()` 以外の値を選ぶ。
const ARENA_ENTRIES_CEILING: usize = 32_000_000;
pub(crate) fn scaled_default_arena_entries(input_bytes: usize) -> usize {
    DEFAULT_ARENA_ENTRIES
        .max(input_bytes.saturating_mul(ARENA_ENTRIES_PER_BYTE))
        .min(ARENA_ENTRIES_CEILING)
}

#[derive(Clone, Copy, Debug, Default, PartialEq, Eq)]
pub(crate) struct EventId(pub usize);
#[derive(Clone, Copy, Debug)]
pub(crate) enum Event {
    Empty,
    /// 回復した領域。残りの観測（規則・mode・同期範囲・診断・公開候補）は
    /// `Session::recovery_events[detail]` にある（event arena の要素を小さく保つため）。
    Recovery {
        span: Span,
        detail: u32,
    },
    Join(EventId, EventId),
    Values {
        span: Span,
        child: EventId,
        wrap: bool,
        /// D-078: 意味値を持つ選択の text だけの候補。一致範囲の字句（空でも）を 1 つの値にする。
        text: bool,
    },
    Capture {
        token_extent: bool,
        site: usize,
        span: Span,
        child: EventId,
    },
    Rule {
        rule: usize,
        span: Span,
        child: EventId,
        /// この rule の直下 capture が `caps_flat` のどこにあるか（開始, 個数）。
        /// 出現収集が書き、AST 構築が読む。event を読むときに同じ cache line に載るので、
        /// event id で索く別表（x64 で 640 KB の疎な書き込み）を持たない。
        caps: (u32, u32),
    },
    Token {
        text_span: Option<Span>,
        content_span: Option<Span>,
        expr: usize,
        rule: usize,
        span: Span,
    },
    /// `@nestedCaptures` の境界（#172）。kind は `tree::CELL_*`、span は消費した byte 範囲。
    Nest {
        kind: u8,
        span: Span,
        child: EventId,
    },
    /// 原文でない値を返した ADAPTER の token（#164）。`span` は消費した入力、`logical` は値の
    /// 論理範囲（生成は入口の幅 0）。text は `Session::sources[text]`。入力 span と混同しない。
    Source {
        span: Span,
        logical: Span,
        text: u32,
        generated: bool,
    },
}
/// mixed の葉（#173）を表す `nested_value` の葉の種類。
pub(crate) const LEAF_MIXED: u8 = 255;
/// mixed の選択の候補の印の kind の始まり（`MIXED_MARK + tree::LEAF_*`）。
pub(crate) const MIXED_MARK: u8 = 3;
/// nested の `@typeof`（#174）が比べる capture の値の形（`typeof_key` の `shape`）。
pub(crate) const TYPEOF_TEXT: u8 = 0;
pub(crate) const TYPEOF_INTEGER: u8 = 1;
pub(crate) const TYPEOF_OPTIONAL: u8 = 2;
pub(crate) const TYPEOF_LIST: u8 = 3;
pub(crate) const TYPEOF_NODE: u8 = 4;
pub(crate) const TYPEOF_MIXED: u8 = 5;
/// 回復 event の本体（`Event::Recovery::detail` が索く）。
#[derive(Clone, Copy, Debug)]
pub(crate) struct RecoveryEvent {
    rule: usize,
    mode: &'static str,
    sync_span: Option<Span>,
    diag: Diag,
    /// `Session::recovery_hints` の添字。回復した規則の frame に属する公開候補
    /// （D-027 の表示語彙）を回復時に取っておく（診断は後段の走査で組み立てる）。
    hints: u32,
}
/// event arena の 1 要素（D-077、32 byte。`Event` のままだと 88 byte で、JSON 1 MB の
/// typed AST では 156 万 event × 88 byte の arena とその伸長が確保の 7 割を占めていた）。
/// 位置・event id・site / expr の番号は u32 に収まる（入力は `u32::MAX` byte 以下、arena は
/// `u32::MAX` 要素以下で打ち切る）。Recovery の本体は別表（`RecoveryEvent`）。
/// 読むときは `Session::ev` で `Event` に戻す（値の複製。書き換えは `set_ev`）。
/// `unpack` の結果は scalar だけなので、`match self.ev(id)` は memory へ実体化されない。
#[derive(Clone, Copy, Debug)]
pub(crate) struct PackedEvent {
    tag: u8,
    flags: u8,
    /// Token の規則（`u16::MAX` は無し）。
    rule: u16,
    w: [u32; 7],
}
const EV_EMPTY: u8 = 0;
const EV_RECOVERY: u8 = 1;
const EV_JOIN: u8 = 2;
const EV_VALUES: u8 = 3;
const EV_CAPTURE: u8 = 4;
const EV_RULE: u8 = 5;
const EV_TOKEN: u8 = 6;
const EV_SOURCE: u8 = 7;
const EV_NEST: u8 = 8;
const NO_RULE: u16 = u16::MAX;
#[inline(always)]
fn w32(value: usize) -> u32 {
    debug_assert!(value <= u32::MAX as usize);
    value as u32
}
#[inline(always)]
fn wide(value: u32) -> usize {
    if value == u32::MAX {
        usize::MAX
    } else {
        value as usize
    }
}
impl PackedEvent {
    const EMPTY: Self = Self {
        tag: EV_EMPTY,
        flags: 0,
        rule: 0,
        w: [0; 7],
    };
    #[inline(always)]
    fn pack(event: Event) -> Self {
        let mut p = Self::EMPTY;
        match event {
            Event::Empty => {}
            Event::Recovery { span, detail } => {
                p.tag = EV_RECOVERY;
                p.w[0] = w32(span[0]);
                p.w[1] = w32(span[1]);
                p.w[2] = detail;
            }
            Event::Join(a, b) => {
                p.tag = EV_JOIN;
                p.w[0] = w32(a.0);
                p.w[1] = w32(b.0);
            }
            Event::Values {
                span,
                child,
                wrap,
                text,
            } => {
                p.tag = EV_VALUES;
                p.flags = wrap as u8 | (text as u8) << 1;
                p.w[..3].copy_from_slice(&[w32(span[0]), w32(span[1]), w32(child.0)]);
            }
            Event::Nest { kind, span, child } => {
                p.tag = EV_NEST;
                p.flags = kind;
                p.w[..3].copy_from_slice(&[w32(span[0]), w32(span[1]), w32(child.0)]);
            }
            Event::Capture {
                token_extent,
                site,
                span,
                child,
            } => {
                p.tag = EV_CAPTURE;
                p.flags = token_extent as u8;
                p.w[..4].copy_from_slice(&[w32(site), w32(span[0]), w32(span[1]), w32(child.0)]);
            }
            Event::Rule {
                rule,
                span,
                child,
                caps,
            } => {
                p.tag = EV_RULE;
                p.w[..6].copy_from_slice(&[
                    w32(rule),
                    w32(span[0]),
                    w32(span[1]),
                    w32(child.0),
                    caps.0,
                    caps.1,
                ]);
            }
            Event::Token {
                text_span,
                content_span,
                expr,
                rule,
                span,
            } => {
                p.tag = EV_TOKEN;
                p.rule = if rule == usize::MAX {
                    NO_RULE
                } else {
                    debug_assert!(rule < NO_RULE as usize);
                    rule as u16
                };
                p.w[0] = w32(span[0]);
                p.w[1] = w32(span[1]);
                if let Some(t) = text_span {
                    p.flags |= 1;
                    p.w[2] = w32(t[0]);
                    p.w[3] = w32(t[1]);
                }
                if let Some(c) = content_span {
                    p.flags |= 2;
                    p.w[4] = w32(c[0]);
                    p.w[5] = w32(c[1]);
                }
                p.w[6] = if expr == usize::MAX {
                    u32::MAX
                } else {
                    w32(expr)
                };
            }
            Event::Source {
                span,
                logical,
                text,
                generated,
            } => {
                p.tag = EV_SOURCE;
                p.flags = generated as u8;
                p.w[..5].copy_from_slice(&[w32(span[0]), w32(span[1]), w32(logical[0]), w32(logical[1]), text]);
            }
        }
        p
    }
    #[inline(always)]
    fn span_at(&self, i: usize) -> Span {
        [self.w[i] as usize, self.w[i + 1] as usize]
    }
    #[inline(always)]
    fn token_rule(&self) -> usize {
        if self.rule == NO_RULE {
            usize::MAX
        } else {
            self.rule as usize
        }
    }
    #[inline(always)]
    fn unpack(self) -> Event {
        let w = self.w;
        match self.tag {
            EV_JOIN => Event::Join(EventId(w[0] as usize), EventId(w[1] as usize)),
            EV_VALUES => Event::Values {
                span: self.span_at(0),
                child: EventId(w[2] as usize),
                wrap: self.flags & 1 != 0,
                text: self.flags & 2 != 0,
            },
            EV_NEST => Event::Nest {
                kind: self.flags,
                span: self.span_at(0),
                child: EventId(w[2] as usize),
            },
            EV_CAPTURE => Event::Capture {
                token_extent: self.flags != 0,
                site: w[0] as usize,
                span: self.span_at(1),
                child: EventId(w[3] as usize),
            },
            EV_RULE => Event::Rule {
                rule: w[0] as usize,
                span: self.span_at(1),
                child: EventId(w[3] as usize),
                caps: (w[4], w[5]),
            },
            EV_TOKEN => Event::Token {
                text_span: (self.flags & 1 != 0).then(|| self.span_at(2)),
                content_span: (self.flags & 2 != 0).then(|| self.span_at(4)),
                expr: wide(w[6]),
                rule: self.token_rule(),
                span: self.span_at(0),
            },
            EV_SOURCE => Event::Source {
                span: self.span_at(0),
                logical: self.span_at(2),
                text: w[4],
                generated: self.flags != 0,
            },
            EV_RECOVERY => Event::Recovery {
                span: self.span_at(0),
                detail: w[2],
            },
            _ => Event::Empty,
        }
    }
}
#[derive(Clone, Copy, Debug)]
pub(crate) struct Step {
    pub ok: bool,
    pub state: State,
    pub events: EventId,
    pub diag: Diag,
}
impl Step {
    pub fn yes(state: State) -> Self {
        Self {
            ok: true,
            state,
            events: EventId(0),
            diag: Diag::NONE,
        }
    }
}
#[derive(Clone, Copy)]
pub(crate) struct Saved {
    consumed: u32,
    matched: u32,
    events: u32,
    diag: u32,
    diag_pos: u32,
    flags: u32,
    effects: [u32; 2],
    display: DisplaySnapshot,
}
impl Saved {
    fn new(step: Step, effects: Span, display: DisplaySnapshot) -> Self {
        Self {
            display,
            consumed: u32::try_from(step.state.consumed).expect("cursor"),
            matched: u32::try_from(step.state.matched).expect("cursor"),
            events: u32::try_from(step.events.0).expect("arena"),
            diag: step.diag.id,
            diag_pos: step.diag.pos,
            flags: step.ok as u32
                | ((step.state.invert as u32) << 1)
                | ((step.state.reset as u32) << 2),
            effects: effects.map(|p| u32::try_from(p).expect("effects")),
        }
    }
    fn step(self) -> Step {
        Step {
            ok: self.flags & 1 != 0,
            state: State {
                consumed: self.consumed as usize,
                matched: self.matched as usize,
                invert: self.flags & 2 != 0,
                reset: self.flags & 4 != 0,
            },
            events: EventId(self.events as usize),
            diag: Diag {
                id: self.diag,
                pos: self.diag_pos,
            },
        }
    }
}
/// capture の出現（site, span, 子 event）。
pub(crate) type Cap = (usize, Span, EventId);
#[derive(Clone, Copy)]
pub(crate) struct Mark {
    scope: Checkpoint,
    effects: usize,
    owned: usize,
}
// 効果は Rc で共有する。memo の save / replay は参照を複製するだけで文字列を複製しない
// （scope 側の Decl / Reference は結果 API なので所有する）。
struct MappingFailure {
    message: String,
    // 内側の構築規則が持つ byte 区間。公開診断にする段階で code point に変換する。
    span: Option<Span>,
}

type MappingResult<T> = Result<T, Box<MappingFailure>>;

fn mapping_failure(message: impl Into<String>) -> Box<MappingFailure> {
    Box::new(MappingFailure {
        message: message.into(),
        span: None,
    })
}

#[derive(Clone)]
struct Effect {
    value: std::rc::Rc<ScanEffect>,
    mode: &'static str,
    offset_cp: usize,
    length_cp: usize,
    /// D-029: enter / leave が属する規則名。declare / use は効果自身が名前を持つ。
    name: Option<&'static str>,
}
/// parse をまたいで再利用する大きな buffer（`ParseOptions::reuse_buffers`）。
/// 内容は parse ごとに捨て、確保だけを thread ごとに 1 組保持する。大きな入力を扱った後は
/// `POOL_RETAIN_BYTES` を超える組を捨てて、常駐量を抑える。結果には影響しない。
pub(crate) struct Buffers {
    arena: Vec<PackedEvent>,
    diag: Diagnostics,
    display: DisplayDiagnostics,
    memo: Memo<Saved>,
    trivia_cache: Memo<(Step, DisplaySnapshot)>,
    lex: LexCache,
    trivia_skip: SkipCache,
    effects: Vec<Effect>,
    saved_effects: Vec<Effect>,
    stacks: Vec<Vec<(EventId, bool)>>,
    captures_pool: Vec<Vec<Cap>>,
    values_pool: Vec<Vec<u32>>,
    scope_pool: Vec<Vec<(usize, Span)>>,
    /// AST の構築先（D-077）。所有 `Ast` だけを返す parse では木を捨てずに再利用する。
    tree: AstTree,
    caps_flat: Vec<Cap>,
    caps_pending: Vec<Cap>,
}
const POOL_RETAIN_BYTES: usize = 64 << 20;
/// 位置ごとの字句 cache の上限（入力長に比例するため）。超える入力では cache を使わない。
const LEX_CACHE_MAX_BYTES: usize = 256 << 20;
thread_local! {
    static POOL: std::cell::RefCell<Option<Buffers>> = const { std::cell::RefCell::new(None) };
}
impl Buffers {
    fn bytes(&self) -> usize {
        self.arena.capacity() * std::mem::size_of::<PackedEvent>()
            + self.diag.capacity_bytes()
            + self.display.capacity_bytes()
            + self.memo.capacity_bytes()
            + self.trivia_cache.capacity_bytes()
            + self.lex.capacity_bytes()
            + self.trivia_skip.capacity_bytes()
            + (self.effects.capacity() + self.saved_effects.capacity())
                * std::mem::size_of::<Effect>()
            + (self.caps_flat.capacity() + self.caps_pending.capacity())
                * std::mem::size_of::<Cap>()
    }
}
/// COMMIT / LABEL が通常失敗から変えた失敗（D-127）。失敗が伝播する間だけ session に載り、
/// 捕捉した構造（recovery・CATCH）が消す。offset は raise した演算子の開始 byte 位置。
#[derive(Clone, Copy, Debug)]
pub(crate) struct Raised {
    pub label: bool,
    pub message: &'static str,
    pub offset: usize,
    /// 名前 snapshot の失敗（#180）の種類（`unresolved_name` など）。recovery は label と同じく通す。
    pub name: Option<&'static str>,
    /// 失敗の範囲の終わり（byte）。名前の失敗は trim 後の名前の範囲、ほかは `offset` と同じ。
    pub end: usize,
}
/// 生成 parser の session。`DIAG` は診断を記録するかの単相化 flag で、`ParseOptions::diagnostics`
/// と 1 対 1 に対応する（D-036）。`false` は fast mode で、主診断 DAG と公開 farthest の配管が
/// 機械語から消える。
pub(crate) struct Session<'a, const DIAG: bool> {
    pub token_stream_profile: bool,
    pub stream_profile: Option<usize>,
    pub stream_lexemes: std::collections::BTreeMap<usize, Vec<RawLexeme>>,
    pub stream_frontiers: std::collections::BTreeMap<usize, usize>,
    pub stream_cache: std::collections::BTreeMap<(usize, usize), Option<(usize, usize)>>,
    /// 有効な字句 goal（`@lexicalContext`、#178）。0 は goal なし。規則の出入りで切り替えて戻す。
    pub lexical_goal: usize,
    /// (goal, 位置) ごとに選ばれた (terminal, 終わり)。
    pub goal_cache: std::collections::BTreeMap<(usize, usize), Option<(usize, usize)>>,
    pub raised: Option<Raised>,
    /// 入口で検証した名前 snapshot（#180）。`NAME_REQUIREMENTS` と同じ順で、名前 → TYPE か。
    pub(crate) name_tables: Vec<std::collections::HashMap<String, bool>>,
    /// `@predicate` の規則本体の choice が選んだ先読み token の byte 長（#179、Classic の返却 token）。
    pub(crate) returned: Option<usize>,
    /// unique-longest の選択が同率・空一致で失敗したか（D-129）。最終診断の kind を決める。
    pub unique_failed: bool,
    /// 0 は空の束縛集合。各要素は直前の集合を指すので、分岐を定数時間で切り替えられる。
    pub owned: usize,
    /// owned capture の束縛（名前、入力 span、直前の束縛、投影・生成 source の text の番号）。
    owned_bindings: Vec<(&'static str, Span, usize, Option<u32>)>,
    pub text: &'a str,
    pub input: Input<'a>,
    pub options: ParseOptions,
    pub scanner: &'a mut dyn TokenScanner,
    pub arena: Vec<PackedEvent>,
    /// `Event::Recovery` の本体（`Event::Recovery::detail` が索く）。
    recovery_events: Vec<RecoveryEvent>,
    /// ADAPTER が返した投影・生成 text（`Event::Source::text` が索く、#164）。
    pub(crate) sources: Vec<String>,
    pub diag: Diagnostics,
    pub display: DisplayDiagnostics,
    pub memo: Memo<Saved>,
    pub scope: ScopeStore,
    pub trivia_cache: Memo<(Step, DisplaySnapshot)>,
    /// 位置ごとの字句 cache（統合 DFA の結果）。key は位置だけ（rt/lexcache.rs の健全性議論）。
    pub lex: LexCache,
    /// trivia policy ごとの「次の非 trivia 位置」（診断を記録しない読み飛ばし）。
    pub trivia_skip: SkipCache,
    /// cache を引くか（`ParseOptions::lexical_cache` と、文法に cache 対象があるか）。
    pub lex_enabled: bool,
    effects: Vec<Effect>,
    saved_effects: Vec<Effect>,
    pub statistics: Statistics,
    /// AST の構築先（D-077）。節点・Text はここへ積み、所有 `Ast` はここから写す。
    pub tree: AstTree,
    /// AST 構築の走査用 stack の再利用 pool（再帰するので複数）。
    stacks: Vec<Vec<(EventId, bool)>>,
    /// AST 構築の作業 Vec の再利用 pool（capture 出現、field 値、field 文字列）。
    captures_pool: Vec<Vec<Cap>>,
    values_pool: Vec<Vec<u32>>,
    scope_pool: Vec<Vec<(usize, Span)>>,
    /// 出現収集で組み立てる「rule ごとの直下 capture」の並び。どの区間がどの rule のものかは
    /// `Event::Rule::caps`（開始, 個数）が持つ。AST 構築はその区間を写すだけで木を再走査しない。
    caps_flat: Vec<Cap>,
    caps_pending: Vec<Cap>,
    pub depth: usize,
    stack_anchor: Option<usize>,
    depth_failure: Option<usize>,
    /// D-070: `depth_failure` が native stack 番兵（`native_stack_budget`）によるものか。
    /// true なら `options.max_depth` へはまだ達していない失敗で、大きい stack を持つ
    /// thread へのエスカレーションで通る可能性がある（`enter_rule` は論理上限に先に
    /// 当たっていれば `limit` を呼ぶ前に `depth_failure` を確定させるので、両方が
    /// 同時に true になることはない）。
    depth_failure_is_stack: bool,
    /// この session が使ってよい native stack の目安（byte）。既定呼出しは
    /// `NATIVE_STACK_SENTINEL_BYTES`、エスカレーション後の thread は
    /// `escalated_stack_budget(options.max_depth)`。
    native_stack_budget: usize,
    /// D-071: 実効の arena 上限（byte 単位の `arena_entries`）。既定値のときだけ
    /// `scaled_default_arena_entries` で入力長に応じて引き上げたもの。
    arena_limit: usize,
    pub resource_failure: Option<(usize, &'static str)>,
    effect_work: usize,
    effect_bytes: usize,
    mapping_depth: usize,
    /// #172: mapping で作った nested capture の根の cell（site, cell）。`capture_boundaries` に写す。
    pub(crate) nested_roots: Vec<(usize, u32)>,
    mapping_anchor: Option<usize>,
    /// #86: いま値を組み立てている意味値の領域（`Values{text:false}`）の入れ子の深さ。
    /// 写像される規則の本体に入るたびに 0 から数え直す。
    value_region: u32,
    /// 回復ごとの公開候補（最遠位置 byte, label）。`Event::Recovery::hints` が索く。
    recovery_hints: Vec<Option<(usize, Vec<&'static str>)>>,
}
impl<'a, const DIAG: bool> Session<'a, DIAG> {
    // 診断の配管は `const DIAG` で単相化する（D-036）。fast mode（`ParseOptions::diagnostics ==
    // false`）は `Session::<false>` で走り、以下の wrapper が定数 false の分岐になるので、主診断
    // DAG（`Diagnostics`）と公開 farthest（`DisplayDiagnostics`）への呼出しが機械語から消える。
    // 実行時の `enabled` 検査だけでは、呼出し・引数の準備・`Step.diag` の合流が残っていた。
    // 診断モードは `Session::<true>` で従来どおり記録する。観測は両者で変わらない。
    #[inline(always)]
    pub fn diag_fail(&mut self, pos: usize, label: &'static str) -> Diag {
        if DIAG {
            self.diag.fail(pos, label)
        } else {
            Diag::NONE
        }
    }
    #[inline(always)]
    pub fn diag_join(&mut self, a: Diag, b: Diag) -> Diag {
        if DIAG {
            self.diag.join(a, b)
        } else {
            Diag::NONE
        }
    }
    #[inline(always)]
    pub fn diag_rule(&mut self, rule: usize, child: Diag) -> Diag {
        if DIAG {
            self.diag.rule(rule, child)
        } else {
            Diag::NONE
        }
    }
    /// 失敗した規則の開始位置 max(consumed, matched) を主診断の失敗位置にする（Classic #753、D-157）。
    /// 中の trivia や消費は、規則より前の先読みの到達を下げるので、規則の外でだけ分かる。
    /// 候補の label は足さない。token stream の字句解析では Classic と同じく消費位置のまま。
    #[inline(always)]
    pub fn diag_frame(&mut self, state: State, child: Diag) -> Diag {
        if DIAG
            && state.matched > state.consumed
            && !(self.token_stream_profile && self.options.lexing_mode.is_tokens())
        {
            self.diag.reach(state.matched, child)
        } else {
            child
        }
    }
    #[inline(always)]
    pub fn display_reach(&mut self, reached: usize) {
        if DIAG {
            self.display.reach(reached);
        }
    }
    #[inline(always)]
    pub fn display_failures(&mut self, pos: usize, labels: &'static [&'static str]) {
        if DIAG {
            self.display.failures(pos, labels);
        }
    }
    #[inline(always)]
    pub fn display_fail(&mut self, pos: usize, label: &'static str) {
        if DIAG {
            self.display.fail(pos, label);
        }
    }
    #[inline(always)]
    pub fn display_local_far(&self) -> Option<usize> {
        if DIAG {
            self.display.local_far()
        } else {
            None
        }
    }
    #[inline(always)]
    pub fn display_enter(&mut self, reached: usize) {
        if DIAG {
            self.display.enter(reached);
        }
    }
    #[inline(always)]
    pub fn display_leave(&mut self) {
        if DIAG {
            self.display.leave();
        }
    }
    #[inline(always)]
    pub fn display_enter_guard(&mut self, reached: usize) {
        if DIAG {
            self.display.enter_guard(reached);
        }
    }
    #[inline(always)]
    pub fn display_leave_guard(&mut self) {
        if DIAG {
            self.display.leave_guard();
        }
    }
    #[inline(always)]
    pub fn display_discard(&mut self) {
        if DIAG {
            self.display.discard();
        }
    }
    #[inline(always)]
    pub fn display_snapshot(&mut self) -> DisplaySnapshot {
        if DIAG {
            self.display.snapshot()
        } else {
            DisplaySnapshot::default()
        }
    }
    #[inline(always)]
    pub fn display_merge(&mut self, snapshot: DisplaySnapshot) {
        if DIAG {
            self.display.merge(snapshot);
        }
    }

    pub fn new(
        text: &'a str,
        mut options: ParseOptions,
        scanner: &'a mut dyn TokenScanner,
        native_stack_budget: usize,
    ) -> Self {
        let rejected = text.len() > options.limits.input_bytes.min(u32::MAX as usize);
        if options.lexing_mode.is_tokens() {
            options.scan = false;
            options.ll1 = false;
        }
        let text = if rejected { "" } else { text };
        // D-071: 既定値のときだけ入力長に応じて引き上げる（明示的に設定した値はそのまま使う）。
        let arena_limit = if options.limits.arena_entries == DEFAULT_ARENA_ENTRIES {
            scaled_default_arena_entries(text.len())
        } else {
            options.limits.arena_entries
        };
        let arena_capacity = if options.wants_ast() || options.lexical || HAS_SCOPE || HAS_RECOVERY || HAS_SOURCES {
            // P4 実測 約 4.4 event / byte（小さい入力はこの見積りで倍々伸長を避ける）。
            // D-077: 大きい入力は 2 event / byte を下限に見積もる（JSON は D-072 後 1.56、
            // P4 3.8、Operators 9.0）。以前は 32,768 で打ち切って倍々で伸ばしていたので、
            // pool の無い最初の parse は JSON 1 MB で 210 万 event 分を 7 回確保し直していた。
            text.len()
                .saturating_mul(5)
                .min(32768)
                .max(text.len().saturating_mul(2))
                .min(arena_limit)
                .saturating_add(8)
        } else {
            1
        };
        // fast mode（`ParseOptions::diagnostics == false`）は主診断 DAG も公開 farthest も
        // 記録しない。arena は確保せず、予算（limit 0）も消費しない。
        // 単相化（D-036）と `ParseOptions::diagnostics` は入口で 1 対 1 に対応する。
        let diag_on = DIAG;
        let diag_limit = if diag_on { options.limits.diagnostics } else { 0 };
        let diag_capacity = if diag_on {
            text.len().saturating_mul(24).saturating_add(64).min(1 << 20)
        } else {
            0
        };
        // memo は rule 本体単位（P4 実測 約 2.3 entry / byte。候補除外で失敗 entry が減った）。
        let memo_capacity = text.len().saturating_mul(3).saturating_add(64).min(1 << 20);
        // 字句 cache は位置で直接引く（位置は 0..=text.len()、EOF 位置を含む）。
        // 文法に cache 対象の literal / trivia policy が無ければ 0 を渡して確保しない。
        // 表は入力長に比例するので、割に合わない大きさになるときは cache を使わない。
        let lex_bytes = (text.len() + 1)
            .saturating_mul(LEX_WORDS * std::mem::size_of::<u64>() + std::mem::size_of::<u32>());
        let lex_enabled = options.lexical_cache
            && !rejected
            && lex_bytes <= LEX_CACHE_MAX_BYTES
            && (LEX_WORDS != 0 || TRIVIA_POLICIES != 0);
        let lex_words = if lex_enabled { LEX_WORDS } else { 0 };
        let skip_policies = if lex_enabled { TRIVIA_POLICIES } else { 0 };
        let lex_positions = if lex_enabled { text.len() + 1 } else { 0 };
        let pooled = if options.reuse_buffers {
            POOL.with(|p| p.borrow_mut().take())
        } else {
            None
        };
        let mut buffers = match pooled {
            Some(mut b) => {
                b.arena.clear();
                b.diag.reset(diag_limit);
                b.display.reset(options.limits.diagnostics);
                b.memo.reset(memo_capacity);
                // trivia cache は前回の entry 数を見積りにする（0 だと毎 parse 縮小と再拡張を繰り返す）。
                let trivia_capacity = b.trivia_cache.len();
                b.trivia_cache.reset(trivia_capacity);
                b.lex.reset(lex_words, lex_positions);
                b.trivia_skip.reset(skip_policies, lex_positions);
                b.effects.clear();
                b.saved_effects.clear();
                b.tree.clear();
                b.values_pool.iter_mut().for_each(Vec::clear);
                b
            }
            None => Buffers {
                arena: Vec::with_capacity(arena_capacity),
                diag: Diagnostics::with_limit_and_capacity(diag_limit, diag_capacity),
                display: DisplayDiagnostics::new(options.limits.diagnostics),
                memo: Memo::with_capacity(memo_capacity),
                trivia_cache: Memo::default(),
                lex: {
                    let mut lex = LexCache::default();
                    lex.reset(lex_words, lex_positions);
                    lex
                },
                trivia_skip: {
                    let mut cache = SkipCache::default();
                    cache.reset(skip_policies, lex_positions);
                    cache
                },
                effects: vec![],
                saved_effects: vec![],
                stacks: vec![],
                captures_pool: vec![],
                values_pool: vec![],
                scope_pool: vec![],
                tree: AstTree::default(),
                caps_flat: vec![],
                caps_pending: vec![],
            },
        };
        if HAS_RECOVERY {
            // D-161: 回復診断の候補は回復した規則の frame で決める（D-069）。
            buffers.display.keep_below_floor();
        }
        buffers.diag.enable(diag_on);
        buffers.display.enable(diag_on);
        let mut arena = buffers.arena;
        arena.push(PackedEvent::EMPTY);
        Self {
            stream_cache: Default::default(),
            lexical_goal: 0,
            goal_cache: Default::default(),
            stream_frontiers: Default::default(),
            token_stream_profile: false,
            stream_profile: None,
            stream_lexemes: Default::default(),
            text,
            input: Input::new(text),
            options,
            scanner,
            arena,
            diag: buffers.diag,
            display: buffers.display,
            memo: buffers.memo,
            scope: ScopeStore::new(),
            raised: None,
            name_tables: Vec::new(),
            returned: None,
            unique_failed: false,
            owned: 0,
            owned_bindings: Vec::new(),
            trivia_cache: buffers.trivia_cache,
            lex: buffers.lex,
            trivia_skip: buffers.trivia_skip,
            lex_enabled,
            effects: buffers.effects,
            saved_effects: buffers.saved_effects,
            statistics: Statistics::default(),
            tree: buffers.tree,
            stacks: buffers.stacks,
            captures_pool: buffers.captures_pool,
            values_pool: buffers.values_pool,
            scope_pool: buffers.scope_pool,
            caps_flat: buffers.caps_flat,
            caps_pending: buffers.caps_pending,
            depth: 0,
            stack_anchor: None,
            depth_failure: None,
            depth_failure_is_stack: false,
            native_stack_budget,
            arena_limit,
            resource_failure: rejected.then_some((0, "input byte budget exceeded")),
            effect_work: 0,
            effect_bytes: 0,
            mapping_depth: 0,
            nested_roots: Vec::new(),
            mapping_anchor: None,
            value_region: 0,
            recovery_hints: Vec::new(),
            recovery_events: Vec::new(),
            sources: Vec::new(),
        }
    }
    /// 大きな buffer を thread の pool へ返す（`finish` の最後）。
    fn recycle(&mut self) {
        if !self.options.reuse_buffers {
            return;
        }
        let mut buffers = Buffers {
            arena: std::mem::take(&mut self.arena),
            diag: std::mem::replace(&mut self.diag, Diagnostics::with_limit_and_capacity(0, 0)),
            display: std::mem::replace(&mut self.display, DisplayDiagnostics::new(0)),
            memo: std::mem::take(&mut self.memo),
            trivia_cache: std::mem::take(&mut self.trivia_cache),
            lex: std::mem::take(&mut self.lex),
            trivia_skip: std::mem::take(&mut self.trivia_skip),
            effects: std::mem::take(&mut self.effects),
            saved_effects: std::mem::take(&mut self.saved_effects),
            stacks: std::mem::take(&mut self.stacks),
            captures_pool: std::mem::take(&mut self.captures_pool),
            values_pool: std::mem::take(&mut self.values_pool),
            scope_pool: std::mem::take(&mut self.scope_pool),
            tree: std::mem::take(&mut self.tree),
            caps_flat: std::mem::take(&mut self.caps_flat),
            caps_pending: std::mem::take(&mut self.caps_pending),
        };
        if buffers.bytes() > POOL_RETAIN_BYTES {
            // 伸長の倍々で余った容量だけで上限を超えることがある（JSON 1 MB: event 156 万に
            // 容量 210 万）。使った分へ縮めて収まるなら保持する。同じ規模の次の parse は
            // 伸長しないので、縮めるのは規模が変わったときだけ。
            buffers.arena.shrink_to_fit();
            buffers.caps_flat.shrink_to_fit();
            buffers.caps_pending.shrink_to_fit();
        }
        if buffers.bytes() <= POOL_RETAIN_BYTES {
            POOL.with(|p| *p.borrow_mut() = Some(buffers));
        }
    }
    // Rust cannot recover from native stack overflow. Stop before consuming the
    // per-parse 256 KiB native stack budget, in addition to the logical rule limit.
    // Check expressions too: one rule may contain a deeply nested expression tree.
    #[inline(never)]
    pub fn limit(&mut self, state: State) -> Option<Step> {
        if self.diag.exhausted || self.display.exhausted {
            self.resource_failure
                .get_or_insert((state.consumed, "diagnostic budget exceeded"));
        }
        if let Some((offset, label)) = self.resource_failure {
            return Some(self.fail(state, offset, label));
        }
        let frame = 0u8;
        let address = std::ptr::addr_of!(frame) as usize;
        let anchor = *self.stack_anchor.get_or_insert(address);
        if self.depth_failure.is_none() && anchor.abs_diff(address) > self.native_stack_budget {
            self.depth_failure = Some(state.consumed.max(state.matched));
            self.depth_failure_is_stack = true;
        }
        self.depth_failure
            .map(|offset| self.fail(state, offset, "maximum parse depth exceeded"))
    }
    /// D-070: 直近の `depth_failure` が native stack 番兵によるものだったか
    /// （`options.max_depth` にはまだ達していない）。エスカレーション判定に使う。
    #[inline]
    pub fn stack_sentinel_tripped(&self) -> bool {
        self.depth_failure_is_stack
    }
    // 候補除外の失敗再生（§3.4、predict.rs）は rule 入口の検査を行わないので、
    // 再生中に limit / 深さ上限が発火し得る状態では本物の候補関数へ戻す。
    #[inline]
    pub fn can_replay(&self, nesting: usize) -> bool {
        self.depth + nesting <= self.options.max_depth
            && !self.diag.exhausted
            && !self.display.exhausted
            && self.resource_failure.is_none()
            && self.depth_failure.is_none()
    }
    pub fn enter_rule(&mut self, state: State) -> Option<Step> {
        if self.depth >= self.options.max_depth {
            self.depth_failure
                .get_or_insert(state.consumed.max(state.matched));
        }
        if let Some(limit) = self.limit(state) {
            return Some(limit);
        }
        self.depth += 1;
        None
    }
    pub fn cp(&self, byte: usize) -> usize {
        self.input.byte_to_cp(byte).expect("parser UTF-8 boundary")
    }
    pub fn span(&self, span: Span) -> Span {
        [self.cp(span[0]), self.cp(span[1])]
    }
    fn trimmed(&self, span: Span) -> &str {
        let [start, end] = self.trimmed_range(span);
        &self.text[start..end]
    }
    /// `trimmed` の byte 範囲（AST の Text 節点は値を複製せずこの範囲で持つ）。
    fn trimmed_range(&self, span: Span) -> [usize; 2] {
        let trim = |c: char| {
            c.is_whitespace() && !matches!(c, '\u{85}' | '\u{a0}' | '\u{2007}' | '\u{202f}')
        };
        let text = &self.text[span[0]..span[1]];
        let head = text.trim_start_matches(trim);
        let start = span[0] + (text.len() - head.len());
        [start, start + head.trim_end_matches(trim).len()]
    }
    pub fn text(&self, span: Span) -> String {
        self.trimmed(span).to_owned()
    }
    pub fn mark(&self) -> Mark {
        Mark {
            scope: self.scope.checkpoint(),
            effects: self.effects.len(),
            owned: self.owned,
        }
    }
    pub fn restore(&mut self, mark: Mark) {
        self.scope.restore(mark.scope);
        self.effects.truncate(mark.effects);
        self.owned = mark.owned;
    }
    /// `span`: 子が消費せずに成功したとき、先読みした原文（matched の範囲）を値にするか（D-164、
    /// 生成器の `owned_result_span`）。偽なら consumed の範囲（空）を値にする。
    pub fn bind_owned<const MATCH: bool>(&mut self, name: &'static str, start: usize, state: State, events: EventId, span: bool) {
        if self.owned_bindings.len() >= self.options.limits.effect_entries {
            self.resource_failure.get_or_insert((start, "owned capture budget exceeded"));
            return;
        }
        let mut end = state.position::<MATCH>().max(start);
        if !MATCH && end == start && span {
            end = state.matched.max(start);
        }
        // #166: 子の結果が投影・生成 source なら、その text を束縛する（Classic は子が返す結果の原文）。
        let source = if self.sources.is_empty() { None } else { self.result_source(events) };
        self.owned_bindings.push((name, [start, end], self.owned, source));
        self.owned = self.owned_bindings.len();
    }
    pub fn replay_owned<const MATCH: bool>(&mut self, state: State, name: &str, label: &'static str) -> Step {
        let start = state.position::<MATCH>();
        let mut binding = self.owned;
        while binding != 0 {
            let (key, [from, to], previous, source) = self.owned_bindings[binding - 1];
            if key == name {
                let text = match source {
                    Some(index) => self.sources[index as usize].as_str(),
                    None => &self.text[from..to],
                };
                let length = self.input.starts_with(start, text).then_some(text.len());
                return self.primitive::<MATCH>(state, length, label);
            }
            binding = previous;
        }
        self.fail(state, start, label)
    }
    pub fn save_effects(&mut self, mark: Mark) -> Span {
        let start = self.saved_effects.len();
        let count = self.effects.len() - mark.effects;
        let bytes = self.effects[mark.effects..]
            .iter()
            .map(Self::effect_size)
            .sum::<usize>();
        if start.saturating_add(count) > self.options.limits.effect_entries.min(u32::MAX as usize)
            || self.effect_bytes.saturating_add(bytes) > self.options.limits.effect_bytes
        {
            self.resource_failure
                .get_or_insert((0, "saved effect budget exceeded"));
            return [0, 0];
        }
        self.effect_bytes += bytes;
        self.saved_effects
            .extend_from_slice(&self.effects[mark.effects..]);
        [start, self.saved_effects.len()]
    }
    pub fn replay_effects(&mut self, span: Span) {
        for i in span[0]..span[1] {
            let effect = self.saved_effects[i].clone();
            self.effect_shared(
                effect.value,
                effect.mode,
                effect.offset_cp,
                effect.length_cp,
                effect.name,
            );
        }
    }
    fn effect_size(effect: &Effect) -> usize {
        match &*effect.value {
            ScanEffect::Declare { name, .. } | ScanEffect::Use { name, .. } => name.len(),
            ScanEffect::Diagnostic { message, .. } => message.len(),
            _ => 0,
        }
    }
    pub fn effect(&mut self, effect: ScanEffect) {
        self.effect_at(effect, "lexical", 0, 0);
    }
    pub fn effect_at(
        &mut self,
        effect: ScanEffect,
        mode: &'static str,
        offset_cp: usize,
        length_cp: usize,
    ) {
        self.effect_shared(std::rc::Rc::new(effect), mode, offset_cp, length_cp, None);
    }
    /// D-029: scope を開閉する効果は、その scope を持つ規則名を伴う。
    pub fn effect_scope_at(
        &mut self,
        effect: ScanEffect,
        mode: &'static str,
        offset_cp: usize,
        length_cp: usize,
        name: &'static str,
    ) {
        self.effect_shared(
            std::rc::Rc::new(effect),
            mode,
            offset_cp,
            length_cp,
            Some(name),
        );
    }
    fn effect_shared(
        &mut self,
        effect: std::rc::Rc<ScanEffect>,
        mode: &'static str,
        offset_cp: usize,
        length_cp: usize,
        name: Option<&'static str>,
    ) {
        // D-029: trim 後に空になった記号名は記号ではない。宣言も参照も記録しない
        // （Java の `Session.applyEffects` と同じ規則）。
        if matches!(
            &*effect,
            ScanEffect::Declare { name, .. } | ScanEffect::Use { name, .. }
if name.is_empty()
        ) {
            return;
        }
        if self.effect_work
            >= self
                .options
                .limits
                .effect_entries
                .min(u32::MAX as usize - 1)
        {
            self.resource_failure
                .get_or_insert((0, "effect budget exceeded"));
            return;
        }
        let size = match &*effect {
            ScanEffect::Declare { name, .. } | ScanEffect::Use { name, .. } => name.len(),
            ScanEffect::Diagnostic { message, .. } => message.len(),
            _ => 0,
        };
        if self.effect_bytes.saturating_add(size) > self.options.limits.effect_bytes {
            self.resource_failure
                .get_or_insert((0, "effect byte budget exceeded"));
            return;
        }
        self.effect_work += 1;
        self.effect_bytes += size;
        match &*effect {
            ScanEffect::Diagnostic {
                message,
                offset_cp,
                len_cp,
                severity,
            } => self
                .scope
                .add_diagnostic(message, *offset_cp, *len_cp, *severity),
            ScanEffect::Enter => self.scope.enter(),
            ScanEffect::Leave => self.scope.leave(),
            ScanEffect::Clear => self.scope.clear_diagnostics(),
            ScanEffect::Declare { name, offset_cp } => self.scope.declare(name, *offset_cp),
            ScanEffect::Use {
                name,
                offset_cp,
                len_cp,
            } => {
                self.scope.add_reference(name, *offset_cp, *len_cp);
                if !self.scope.is_declared(name) {
                    self.scope.add_diagnostic(
                        &format!("未定義のシンボル: '{name}'"),
                        *offset_cp,
                        *len_cp,
                        Severity::Warning,
                    );
                }
            }
        }
        self.effects.push(Effect {
            value: effect,
            mode,
            offset_cp,
            length_cp,
            name,
        });
    }
    #[inline(always)]
    pub fn memo_key(&self, key: Key) -> Option<PreparedKey> {
        if self.options.memo {
            key.prepare()
        } else {
            None
        }
    }

    pub fn lookup(&mut self, key: Option<&PreparedKey>) -> Option<Step> {
        let saved = self.memo.get_prepared(key)?;
        self.statistics.memo_hits += 1;
        self.display_merge(saved.display);
        self.replay_effects(saved.effects.map(|p| p as usize));
        Some(saved.step())
    }
    pub fn store(&mut self, key: Option<&PreparedKey>, step: Step, mark: Mark) {
        if !self.options.memo || self.depth_failure.is_some() || self.resource_failure.is_some() {
            return;
        }
        if self.memo.len() >= self.options.limits.memo_entries.min(u32::MAX as usize - 1) {
            self.resource_failure
                .get_or_insert((step.state.consumed, "memo budget exceeded"));
            return;
        }
        let effects = if step.ok {
            self.save_effects(mark)
        } else {
            [0, 0]
        };
        let snapshot = self.display_snapshot();
        self.memo
            .insert_prepared(key, Saved::new(step, effects, snapshot));
    }
    #[inline(always)]
    pub fn event(&mut self, event: Event) -> EventId {
        // 認識だけの parse（scope / recovery の無い文法）は記録しない。判定だけを呼出し側へ inline する。
        if !self.options.build_ast
            && !self.options.ast_tree
            && !self.options.lexical
            && !HAS_SCOPE
            && !HAS_RECOVERY
            && !HAS_SOURCES
        {
            return EventId(0);
        }
        self.record_event(PackedEvent::pack(event))
    }
    #[inline]
    fn record_event(&mut self, packed: PackedEvent) -> EventId {
        if self.arena.len() >= self.arena_limit.min(u32::MAX as usize) {
            self.resource_failure
                .get_or_insert((0, "arena budget exceeded"));
            return EventId(0);
        }
        let id = EventId(self.arena.len());
        self.arena.push(packed);
        id
    }
    /// event を読む（`PackedEvent` から戻した値）。
    #[inline(always)]
    pub fn ev(&self, id: EventId) -> Event {
        self.arena[id.0].unpack()
    }
    /// literal / token 参照の結果の Token event を、expr と規則を付け替えて複製する
    /// （`Event` に戻さず packed のまま写す。Token でなければ `id` をそのまま返す）。
    #[inline(always)]
    pub fn relabel_token(&mut self, id: EventId, expr: usize, rule: usize) -> EventId {
        // 認識だけの parse では event を記録しない（`id` は 0 = Empty）ので、判定だけを inline にする。
        if self.arena[id.0].tag != EV_TOKEN {
            return id;
        }
        self.relabel_token_copy(id, expr, rule)
    }
    #[inline(never)]
    fn relabel_token_copy(&mut self, id: EventId, expr: usize, rule: usize) -> EventId {
        let mut packed = self.arena[id.0];
        debug_assert!(rule < NO_RULE as usize);
        packed.rule = rule as u16;
        packed.w[6] = w32(expr);
        self.record_event(packed)
    }
    /// Rule event の直下 capture 表の区間（出現収集が書く）。
    #[inline]
    pub fn set_rule_caps(&mut self, id: EventId, caps: (u32, u32)) {
        let packed = &mut self.arena[id.0];
        if packed.tag == EV_RULE {
            packed.w[4] = caps.0;
            packed.w[5] = caps.1;
        }
    }
    /// event を書き換える（書き換える箇所は Token / Capture だけ）。
    #[inline(always)]
    pub fn set_ev(&mut self, id: EventId, event: Event) {
        self.arena[id.0] = PackedEvent::pack(event);
    }
    pub fn join(&mut self, a: EventId, b: EventId) -> EventId {
        if a.0 == 0 {
            return b;
        }
        if b.0 == 0 {
            return a;
        }
        self.event(Event::Join(a, b))
    }
    pub fn combine(&mut self, a: Step, b: Step) -> Step {
        Step {
            ok: b.ok,
            state: b.state,
            events: if b.ok {
                self.join(a.events, b.events)
            } else {
                EventId(0)
            },
            diag: self.diag_join(a.diag, b.diag),
        }
    }
    /// 失敗を記録する。現在の cursor での失敗は、Java の `fail(Frame, …)` と同じく max(consumed, matched)
    /// に置く（D-165。Classic は #706 以後 Java・Rust とも max(consumed, matched)）。
    pub fn fail(&mut self, state: State, offset: usize, label: &'static str) -> Step {
        let at = if offset == state.consumed {
            offset.max(state.matched)
        } else {
            offset
        };
        Step {
            ok: false,
            state,
            events: EventId(0),
            diag: self.diag_fail(at, label),
        }
    }
    pub fn primitive<const MATCH: bool>(
        &mut self,
        mut state: State,
        length: Option<usize>,
        label: &'static str,
    ) -> Step {
        let start = state.position::<MATCH>();
        let length = if state.invert {
            if length.is_some() {
                None
            } else {
                self.input.cp_at(start).map(|(_, n)| n)
            }
        } else {
            length
        };
        match length {
            Some(length) => {
                state.advance::<MATCH>(length);
                let mut step = Step::yes(state);
                step.events = self.event(Event::Token {
                    text_span: None,
                    content_span: None,
                    expr: usize::MAX,
                    rule: usize::MAX,
                    span: [start, start + length],
                });
                step
            }
            None => {
                // D-165: Java の `fail(f, label); f.advance(0);` と同じく、matched を戻す前の
                // max(consumed, matched) に置く。
                let at = state.consumed.max(state.matched);
                state.advance::<MATCH>(0);
                self.fail(state, at, label)
            }
        }
    }
    /// 統合 DFA の結果を位置ごとに引く。範囲外（起こらないはず）は None を返し、
    /// 呼出し側は走査へ戻る。`lex_fill` は (入力, 位置) だけの関数なので、どの parser 状態
    /// から引いても同じ答えになる。
    #[inline]
    pub fn lex_matches(&mut self, pos: usize, id: u32) -> Option<bool> {
        if self.lex.need_fill(pos)? {
            self.lex_run(pos);
        }
        Some(self.lex.test(pos, id))
    }
    /// この位置の統合 DFA を 1 回走らせて bitset を埋める（cache miss のときだけ）。
    #[inline]
    pub fn lex_run(&mut self, pos: usize) {
        let bytes = self.text.as_bytes();
        let out = self.lex.slot(pos);
        lex_fill(bytes, pos, out);
    }
    /// `boundary` は D-040 の語境界。末尾が識別子構成文字のリテラルにだけ front が
    /// 立てる。境界違反は「一致しなかった」と同じ失敗記録（同じ位置・同じ label）になる。
    pub fn literal<const MATCH: bool>(
        &mut self,
        state: State,
        word: &'static str,
        sensitive: bool,
        lit: u32,
        boundary: bool,
        label: &'static str,
    ) -> Step {
        let start = state.position::<MATCH>();
        let length = 'length: {
            if self.lex_enabled && lit != u32::MAX {
                if let Some(hit) = self.lex_matches(start, lit) {
                    break 'length hit.then_some(word.len());
                }
            }
            if sensitive {
                self.input.starts_with(start, word).then_some(word.len())
            } else {
                let mut p = start;
                let mut ok = true;
                for expected in word.chars() {
                    let Some((actual, n)) = self.input.cp_at(p) else {
                        ok = false;
                        break;
                    };
                    if !super::rt::input::equal_ignore_case(actual, expected) {
                        ok = false;
                        break;
                    }
                    p += n;
                }
                ok.then_some(p - start)
            }
        };
        let length = match length {
            Some(n) if boundary && self.input.identifier_byte_at(start + n) => None,
            other => other,
        };
        self.primitive::<MATCH>(state, length, label)
    }
    pub fn any<const MATCH: bool>(&mut self, state: State, label: &'static str) -> Step {
        self.primitive::<MATCH>(
            state,
            self.input.cp_at(state.position::<MATCH>()).map(|(_, n)| n),
            label,
        )
    }
    pub fn empty(&mut self, state: State) -> Step {
        let mut child = state.begin();
        if let Some((_, length)) = self.input.cp_at(child.matched) {
            child.matched += length;
        } else {
            self.display_fail(state.consumed.max(child.matched), "WildCardCharacterParser");
        }
        Step::yes(state.commit(child))
    }
    pub fn eof<const MATCH: bool>(&mut self, state: State, label: &'static str) -> Step {
        if state.begin().position::<MATCH>() == self.text.len() {
            self.display_fail(state.consumed.max(state.begin().matched),"WildCardCharacterParser");
            Step::yes(state)
        } else {
            self.fail(state, state.position::<MATCH>(), label)
        }
    }
    pub fn number<const MATCH: bool>(&mut self, state: State, label: &'static str) -> Step {
        // 現 pin の Classic と同じく、不完全指数は仮数まで受理しても
        // 指数内の失敗位置を診断へ残す（unlaxer-parser #717/#752）。
        let start = state.position::<MATCH>();
        let bytes = self.text.as_bytes();
        let mut p = start;
        if matches!(bytes.get(p), Some(b'+' | b'-')) { p += 1; }
        else { self.display_fail(p, "SignParser"); }
        let digits = p;
        while bytes.get(p).is_some_and(u8::is_ascii_digit) { p += 1; }
        self.display_fail(p, "DigitParser");
        let mut count = p - digits;
        if count == 0 { self.display_fail(p, "OneOrMore"); }
        if bytes.get(p) == Some(&b'.') {
            p += 1;
            let fraction = p;
            while bytes.get(p).is_some_and(u8::is_ascii_digit) { p += 1; }
            self.display_fail(p, "DigitParser");
            if p == fraction { self.display_fail(p, "OneOrMore"); }
            count += p - fraction;
            if count == 0 { self.display_fail(start,"Chain"); self.display_fail(start,"'.'"); }
        } else {
            self.display_fail(p, "'.'");
            if count == 0 { self.display_fail(digits,"Chain"); }
        }
        if count == 0 {
            self.display_fail(start,"NumberParser");
            let mut out = self.primitive::<MATCH>(state, None, label);
            if !out.ok { out.diag = self.diag_fail(p,label); }
            return out;
        }
        let mut exponent_failure = None;
        if matches!(bytes.get(p), Some(b'e' | b'E')) {
            let exponent = p;
            p += 1;
            if matches!(bytes.get(p), Some(b'+' | b'-')) { p += 1; }
            else { self.display_fail(p,"SignParser"); }
            let digits = p;
            while bytes.get(p).is_some_and(u8::is_ascii_digit) { p += 1; }
            self.display_fail(p,"DigitParser");
            if digits == p { self.display_fail(p,"OneOrMore"); exponent_failure = Some(self.diag_fail(p,label)); p = exponent; }
        } else { self.display_fail(p,"EParser"); self.display_fail(p,"ExponentParser"); }
        let mut out = self.primitive::<MATCH>(state, Some(p - start), label);
        if let Some(failure) = exponent_failure { out.diag = self.diag_join(out.diag, failure); }
        out
    }
    pub fn identifier<const MATCH: bool>(&mut self, state: State, label: &'static str) -> Step {
        let start = state.position::<MATCH>();
        let bytes = self.text.as_bytes();
        let mut p = start;
        if bytes
            .get(p)
            .is_some_and(|b| b.is_ascii_alphabetic() || *b == b'_')
        {
            p += 1;
            while bytes
                .get(p)
                .is_some_and(|b| b.is_ascii_alphanumeric() || *b == b'_')
            {
                p += 1;
            }
        }
        if p == start { self.display_fail(start,"AlphabetUnderScoreParser"); self.display_fail(start,"IdentifierParser"); }
        else { self.display_fail(p,"AlphabetNumericUnderScoreParser"); }
        self.primitive::<MATCH>(state, (p > start).then_some(p - start), label)
    }
    pub fn quoted<const MATCH: bool>(
        &mut self,
        state: State,
        quote: char,
        label: &'static str,
    ) -> Step {
        let start = state.position::<MATCH>();
        let mut p = start;
        if self.input.cp_at(p).is_none_or(|(c, _)| c != quote) {
            return self.fail(state, start, label);
        }
        p += 1;
        while let Some((c, n)) = self.input.cp_at(p) {
            p += n;
            if c == quote {
                let step = self.primitive::<MATCH>(state, Some(p - start), label);
                let mut event = self.ev(step.events);
                if let Event::Token { text_span, content_span, .. } = &mut event {
                    *text_span = Some([start, p]);
                    *content_span = Some([start + 1, p - 1]);
                    self.set_ev(step.events, event);
                }
                return step;
            }
            if c == '\\' {
                if let Some((_, n)) = self.input.cp_at(p) {
                    p += n;
                } else {
                    break;
                }
            }
        }
        self.display_fail(p, if quote == '\'' {"SingleQuoted"} else {"Quoted"});
        self.fail(state, start, label)
    }
    pub fn until<const MATCH: bool>(&mut self, state: State, terminator: &'static str, display: &'static str) -> Step {
        let mut out = state.begin();
        loop {
            if !terminator.is_empty() && self.input.starts_with(out.matched, terminator) {
                if !MATCH {
                    out.matched += terminator.len();
                }
                return Step::yes(state.commit(out));
            }
            if !terminator.is_empty() { self.display_fail(out.consumed.max(out.matched),display); }
            let Some((_, n)) = self.input.cp_at(out.position::<MATCH>()) else {
                self.display_fail(out.consumed.max(out.matched),"ANY");
                return Step::yes(state.commit(out));
            };
            out.advance::<MATCH>(n);
        }
    }
    pub fn scan<const MATCH: bool>(
        &mut self,
        state: State,
        logical_id: &'static str,
        label: &'static str,
    ) -> Step {
        let mark = self.mark();
        let result = self
            .scanner
            .scan(logical_id, self.text, state, MATCH, &self.scope);
        let valid = result.consumed_end >= state.consumed
            && (!MATCH || result.consumed_end == state.consumed)
            && result.matched_end >= result.consumed_end
            && result.value_span[0] <= result.value_span[1]
            && [
                result.consumed_end,
                result.matched_end,
                result.value_span[0],
                result.value_span[1],
            ]
            .iter()
            .all(|&p| self.input.byte_to_cp(p).is_some())
            && result
                .diagnostics
                .iter()
                .all(|d| self.input.byte_to_cp(d.offset).is_some());
        if !valid {
            return self.fail(state, state.position::<MATCH>(), "valid Extern cursor/span");
        }
        let mut step = Step::yes(State {
            consumed: result.consumed_end,
            matched: result.matched_end,
            ..state
        });
        step.ok = result.ok;
        for d in result.diagnostics {
            self.display_fail(d.offset, d.expected);
            let diag = self.diag_fail(d.offset, d.expected);
            step.diag = self.diag_join(step.diag, diag);
        }
        if step.ok {
            for effect in result.effects {
                self.effect(effect);
            }
            step.events = self.event(Event::Token {
                expr: usize::MAX,
                rule: usize::MAX,
                span: result.value_span,
                text_span: Some(result.value_span),
                content_span: None,
            });
        } else {
            self.restore(mark);
            if step.diag.id == 0 {
                step.diag = self.diag_fail(state.position::<MATCH>(), label);
            }
        }
        step
    }
    /// 左因数分解（factor.rs）: 共有要素を先頭候補の expression 関数で評価した後、採用された
    /// 候補の capture site / token expr に付け替える。共有要素の wrapper は memo されないので
    /// この event は今回の結果からしか参照されない。
    pub fn retag(&mut self, id: EventId, site: Option<usize>, expr: Option<usize>) {
        if id.0 == 0 {
            return;
        }
        let mut target = id;
        let mut event = self.ev(id);
        if let Event::Capture {
            site: current,
            child,
            ..
        } = &mut event
        {
            if let Some(site) = site {
                *current = site;
                target = *child;
                self.set_ev(id, event);
            } else {
                target = *child;
            }
        }
        let mut event = self.ev(target);
        if let (Some(expr), Event::Token { expr: current, .. }) = (expr, &mut event) {
            *current = expr;
            self.set_ev(target, event);
        }
    }
    pub fn take_stack(&mut self) -> Vec<(EventId, bool)> {
        let mut stack = self.stacks.pop().unwrap_or_default();
        stack.clear();
        stack
    }
    pub fn give_stack(&mut self, stack: Vec<(EventId, bool)>) {
        self.stacks.push(stack);
    }
    /// #172: nested capture の field 値。capture の event の下の境界（`Event::Nest`）から
    /// nested cell の木を作る（原文は解析し直さない）。整数葉は Java `String.trim()` と同じ端の
    /// 文字を除いて十進 i32 に変換し、範囲外・小数は葉の範囲の mapping 失敗にする。
    /// `leaf` は葉の種類（`tree::LEAF_*`。mixed は `LEAF_MIXED`）。
    fn nested_value(&mut self, caps: &[Cap], sites: &[usize], leaf: u8) -> MappingResult<u32> {
        let Some(&(site, _, child)) = caps.iter().find(|c| sites.contains(&c.0)) else {
            return Err(mapping_failure("nested capture requires one value"));
        };
        let mut roots = Vec::new();
        self.nest_children(child, &mut roots);
        let [root] = roots[..] else {
            return Err(mapping_failure("nested capture requires one boundary"));
        };
        let cell = self.nested_cell_of(root, leaf)?;
        self.nested_roots.push((site, cell));
        Ok(cell)
    }
    /// #174: nested の `@typeof` の private capture の束縛。出現があれば境界の木を作って公開する。
    #[allow(dead_code)]
    fn nested_private(&mut self, caps: &[Cap], site: usize, leaf: u8) -> MappingResult<()> {
        if caps.iter().any(|c| c.0 == site) {
            self.nested_value(caps, &[site], leaf)?;
        }
        Ok(())
    }
    /// #174: nested の `@typeof` が比べる外側の意味型（Java の型の単純名）と範囲（byte）。
    /// container は `Optional` / `List` で中身は比べない。空の container の範囲は所有規則の範囲
    /// `rule`（Classic と同じ）。葉は `String` / `Integer`、node と enum は型の名前、mixed は
    /// 成功した選択の候補の葉の型。capture の出現が無ければ比べない。
    #[allow(dead_code)]
    fn typeof_key(&mut self, caps: &[Cap], site: usize, shape: u8, rule: Span) -> MappingResult<Option<(&'static str, Span)>> {
        let Some(&(_, span, child)) = caps.iter().find(|c| c.0 == site) else {
            return Ok(None);
        };
        let name = match shape {
            TYPEOF_OPTIONAL | TYPEOF_LIST => {
                let mut roots = Vec::new();
                self.nest_children(child, &mut roots);
                let empty = match roots[..] {
                    [root] => match self.ev(root) {
                        Event::Nest { child, .. } => {
                            let mut inner = Vec::new();
                            self.nest_children(child, &mut inner);
                            inner.is_empty()
                        }
                        _ => true,
                    },
                    _ => true,
                };
                let name = if shape == TYPEOF_OPTIONAL { "Optional" } else { "List" };
                return Ok(Some((name, if empty { rule } else { span })));
            }
            TYPEOF_TEXT => "String",
            TYPEOF_INTEGER => "Integer",
            _ => {
                let leaf = if shape == TYPEOF_MIXED { self.mixed_leaf(child) } else { tree::LEAF_NODE };
                match leaf {
                    tree::LEAF_TEXT => "String",
                    tree::LEAF_INTEGER => "Integer",
                    _ => {
                        let mut out = self.take_values();
                        self.build_values_into(child, &mut out)?;
                        let name = out.first().map(|&v| self.tree.type_name_of(v));
                        self.give_values(out);
                        match name {
                            Some(name) => name.rsplit('.').next().unwrap_or(name),
                            None => return Ok(None),
                        }
                    }
                }
            }
        };
        Ok(Some((name, span)))
    }
    /// mixed の葉の境界の中の、成功した選択の候補の印（`Event::Nest` の kind 3〜5、#173）から
    /// 葉の種類を決める。印が無ければ text。
    fn mixed_leaf(&self, child: EventId) -> u8 {
        let mut marks = Vec::new();
        self.nest_children(child, &mut marks);
        marks
            .iter()
            .find_map(|&id| match self.ev(id) {
                Event::Nest { kind, .. }
if kind >= MIXED_MARK => Some(kind - MIXED_MARK),
                _ => None,
            })
            .unwrap_or(tree::LEAF_TEXT)
    }
    /// `root` の下の最も近い境界（`Event::Nest`）を出現順に集める。境界の中には入らない。
    fn nest_children(&self, root: EventId, out: &mut Vec<EventId>) {
        let mut stack = vec![root];
        while let Some(id) = stack.pop() {
            match self.ev(id) {
                Event::Join(a, b) => {
                    stack.push(b);
                    stack.push(a);
                }
                Event::Nest { .. } => out.push(id),
                // 境界は capture の規則の中だけにある（alias は展開済み）。参照した規則の中の境界
                // （その規則自身の nested capture）は数えない。
                Event::Capture { child, .. } | Event::Values { child, .. } => stack.push(child),
                _ => {}
            }
        }
    }
    fn nested_cell_of(&mut self, id: EventId, leaf: u8) -> MappingResult<u32> {
        let Event::Nest { kind, span, child } = self.ev(id) else {
            return Err(mapping_failure("nested capture boundary expected"));
        };
        let cp = self.span(span);
        let mut children = Vec::new();
        self.nest_children(child, &mut children);
        match kind {
            tree::CELL_OPTIONAL => {
                let inner = match children.first() {
                    Some(&c) => Some(self.nested_cell_of(c, leaf)?),
                    None => None,
                };
                Ok(self.tree.nested_cell(kind, cp, span, inner, &[], None))
            }
            tree::CELL_LIST => {
                let mut cells = Vec::with_capacity(children.len());
                for c in children {
                    cells.push(self.nested_cell_of(c, leaf)?);
                }
                Ok(self.tree.nested_cell(kind, cp, span, None, &cells, None))
            }
            _ => {
                // #173: mapped node / enum の葉は境界の中の節点 1 つ。mixed の葉は、節点が
                // あれば node、整数の候補（`Event::Values` の無い token）は i32、ほかは text。
                let leaf = if leaf == LEAF_MIXED { self.mixed_leaf(child) } else { leaf };
                if leaf == tree::LEAF_NODE {
                    let mut out = self.take_values();
                    self.build_values_into(child, &mut out)?;
                    let node = (out.len() == 1).then(|| out[0]);
                    self.give_values(out);
                    let Some(node) = node else {
                        return Err(Box::new(MappingFailure {
                            message: "nested capture requires one node".into(),
                            span: Some(span),
                        }));
                    };
                    return Ok(self.tree.nested_node_cell(cp, span, node));
                }
                let integer = leaf == tree::LEAF_INTEGER;
                let value = if integer {
                    let text = self.text[span[0]..span[1]].trim_matches(|c: char| c <= '\u{20}');
                    match text.parse::<i32>() {
                        Ok(value) => Some(value),
                        Err(_) => {
                            return Err(Box::new(MappingFailure {
                                message: format!("nested capture value is not a signed 32-bit integer: {}", &self.text[span[0]..span[1]]),
                                span: Some(span),
                            }))
                        }
                    }
                } else {
                    None
                };
                Ok(self.tree.nested_cell(tree::CELL_VALUE, cp, span, None, &[], value))
            }
        }
    }
    /// #172: mapping で作った nested capture の境界の木（公開の `CaptureBoundary`）。
    pub fn capture_boundaries(&self) -> Vec<CaptureBoundary> {
        // 境界の span は cell に code point で持つ（Classic の `boundary` と同じ）。
        fn walk<const D: bool>(s: &Session<'_, D>, site: usize, cell: u32) -> CaptureBoundary {
            let tree = &s.tree;
            let children = match tree.nested_kind(cell) {
                tree::CELL_OPTIONAL => tree.nested_some(cell).into_iter().map(|c| walk(s, site, c)).collect(),
                tree::CELL_LIST => tree.nested_items(cell).iter().map(|&c| walk(s, site, c)).collect(),
                _ => Vec::new(),
            };
            CaptureBoundary {
                site_id: SITES[site].0,
                name: SITES[site].1,
                kind: match tree.nested_kind(cell) {
                    tree::CELL_OPTIONAL => "optional",
                    tree::CELL_LIST => "list",
                    _ => "value",
                },
                span: tree.nested_span(cell),
                children,
            }
        }
        self.nested_roots.iter().map(|&(site, cell)| walk(self, site, cell)).collect()
    }
    /// rule の直下 capture 出現（完了順）を出現収集が並べた区間から写す。
    /// 以前は rule ごとに局所 event を再走査していた（`collect_captures`）。同じ木を 2 度
    /// 下るのをやめ、出現収集の 1 回の走査で rule ごとに切り出しておく。
    pub fn rule_captures(&mut self, caps: (u32, u32), out: &mut Vec<Cap>) {
        let (offset, len) = (caps.0 as usize, caps.1 as usize);
        out.extend_from_slice(&self.caps_flat[offset..offset + len]);
    }
    pub fn take_captures(&mut self) -> Vec<Cap> {
        let mut v = self.captures_pool.pop().unwrap_or_default();
        v.clear();
        v
    }
    pub fn give_captures(&mut self, v: Vec<Cap>) {
        self.captures_pool.push(v);
    }
    pub fn take_values(&mut self) -> Vec<u32> {
        let mut v = self.values_pool.pop().unwrap_or_default();
        v.clear();
        v
    }
    pub fn give_values(&mut self, v: Vec<u32>) {
        self.values_pool.push(v);
    }
    /// text 変換の field 値（recovery で直接置換された出現は除く）。
    pub fn text_values(&mut self, caps: &[Cap], sites: &[usize], out: &mut Vec<u32>) {
        for &(site, span, child) in caps {
            if sites.contains(&site) && !self.directly_recovered(child) {
                let text = self.semantic_text(child, span);
                out.push(text);
            }
        }
    }
    pub fn text_nodes(&mut self, caps: &[Cap], sites: &[usize], out: &mut Vec<u32>) {
        self.text_values(caps, sites, out);
    }
    /// node 変換の field 値。出現ごとに子の値を構築し、値が無く空でない出現は字句 Text にする。
    /// `text_sites` は中身が text だけの site で、出現 1 つが一致範囲の字句 1 つになる（#89、D-032）。
    /// `fallback` は leaf 型（Text を leaf node に昇格する recipe）。
    fn node_values(
        &mut self,
        caps: &[Cap],
        sites: &[usize],
        text_sites: &[usize],
        empty_sites: &[usize],
        fallback: Option<usize>,
        out: &mut Vec<u32>,
    ) -> MappingResult<()> {
        for &(site, span, child) in caps {
            if !sites.contains(&site) {
                continue;
            }
            let start = out.len();
            // D-163: text だけの site は、空の一致でも字句 1 つ（`""`）を値にする（Classic と同じ）。
            // ただし出現の式が省略・反復（`[ X ]{1,}` の項目など）なら、空の一致は出現が無いのと同じ。
            if text_sites.contains(&site)
                && (span[0] != span[1] || empty_sites.contains(&site))
                && !self.has_recovery(child)
            {
                let text = self.semantic_text(child, span);
                out.push(text);
            } else {
                self.build_values_into(child, out)?;
            }
            if out.len() == start
                && span[0] != span[1]
                && !self.has_recovery(child)
                && !self.has_value_group(child)
            {
                let text = self.semantic_text(child, span);
                out.push(text);
            }
            if let Some(ty) = fallback {
                let mut i = start;
                while i < out.len() {
                    if self.tree.kind(out[i]) == super::ast::tree::KIND_TEXT {
                        out[i] = self.leaf(ty, span, out[i])?;
                    }
                    i += 1;
                }
            }
        }
        Ok(())
    }
    /// field の出現のどれかが recovery を含む（値が欠けた node は作らず省略する）。
    pub fn missing_field(&mut self, caps: &[Cap], sites: &[usize]) -> bool {
        if !HAS_RECOVERY {
            return false;
        }
        for &(site, _, child) in caps {
            if sites.contains(&site) && self.has_recovery(child) {
                return true;
            }
        }
        false
    }
    pub fn selected_extent(&mut self, root: EventId, fallback: Span) -> Span {
        let mut stack = self.take_stack();
        stack.push((root, false));
        let mut span = None;
        while let Some((id, _)) = stack.pop() {
            match self.ev(id) {
                Event::Join(a, b) => {
                    stack.push((b, false));
                    stack.push((a, false));
                }
                Event::Capture { child, .. } | Event::Values { child, .. } | Event::Nest { child, .. } => {
                    stack.push((child, false))
                }
                Event::Rule { span: child, .. } | Event::Token { span: child, .. }
                | Event::Source { span: child, .. } => {
                    span = Some(span.map_or(child, |s: Span| [s[0], child[1]]));
                }
                Event::Empty => {}
                Event::Recovery { span: child, .. } => {
                    span = Some(span.map_or(child, |s: Span| [s[0], child[1]]));
                }
            }
        }
        self.give_stack(stack);
        span.unwrap_or(fallback)
    }
    pub fn significant_end(&self, root: EventId) -> Option<usize> {
        let mut stack = vec![root];
        while let Some(id) = stack.pop() {
            match self.ev(id) {
                Event::Join(a, b) => {
                    stack.push(a);
                    stack.push(b);
                }
                Event::Rule { child, .. }
                | Event::Capture { child, .. }
                | Event::Nest { child, .. }
                | Event::Values { child, .. } => stack.push(child),
                Event::Token { span, .. } => return Some(span[1]),
                _ => {}
            }
        }
        None
    }
    pub fn has_recovery(&mut self, root: EventId) -> bool {
        // recovery を持たない文法では Recovery event が無い（走査を省く）。
        if !HAS_RECOVERY {
            return false;
        }
        let mut stack = self.take_stack();
        stack.push((root, false));
        let mut found = false;
        while let Some((id, _)) = stack.pop() {
            match self.ev(id) {
                Event::Recovery { .. } => {
                    found = true;
                    break;
                }
                Event::Join(a, b) => {
                    stack.push((b, false));
                    stack.push((a, false));
                }
                Event::Capture { child, .. }
                | Event::Rule { child, .. }
                | Event::Nest { child, .. }
                | Event::Values { child, .. } => stack.push((child, false)),
                _ => {}
            }
        }
        self.give_stack(stack);
        found
    }
    pub fn directly_recovered(&self, mut root: EventId) -> bool {
        if !HAS_RECOVERY {
            return false;
        }
        loop {
            match self.ev(root) {
                Event::Recovery { .. } => return true,
                Event::Capture { child, .. } | Event::Values { child, .. } | Event::Nest { child, .. } => root = child,
                _ => return false,
            }
        }
    }
    /// 子の通常失敗だけを raised failure に変える。内側の raised failure はそのまま通す。
    #[inline]
    pub fn raise(&mut self, label: bool, message: &'static str, offset: usize) {
        if self.raised.is_none() {
            self.raised = Some(Raised { label, message, offset, name: None, end: offset });
        }
    }
    /// design v1 §3.10。mode / 同期集合 / `consume_sync` / `no_sync` は IR が正本で、
    /// ここでは推測しない。SYNC だけが同期文字列を消費し、AUTO の同期文字列（FOLLOW）は
    /// 外側が待っている字句なので残す。SKIP は同期文字列の手前まで進む別規則。
    /// recovery 境界は committed error も通常失敗と同じく回復する。label は通す。回復できなければ
    /// committed error のまま伝播する（D-127）。
    #[allow(clippy::too_many_arguments)]
    pub fn recover<const MATCH: bool>(
        &mut self,
        state: State,
        failed: Step,
        rule: usize,
        mode: &'static str,
        patterns: &[&str],
        consume_sync: bool,
        no_sync: &'static str,
    ) -> Step {
        let raised = self.raised;
        if raised.is_some_and(|r| r.label) {
            return failed;
        }
        self.raised = None;
        let out = self.recover_ordinary::<MATCH>(state, failed, rule, mode, patterns, consume_sync, no_sync);
        if !out.ok {
            self.raised = raised;
        }
        out
    }
    #[allow(clippy::too_many_arguments)]
    fn recover_ordinary<const MATCH: bool>(
        &mut self,
        state: State,
        failed: Step,
        rule: usize,
        mode: &'static str,
        patterns: &[&str],
        consume_sync: bool,
        no_sync: &'static str,
    ) -> Step {
        if self.depth_failure.is_some() || self.resource_failure.is_some() || self.diag.exhausted {
            return failed;
        }
        let start = state.position::<MATCH>();
        let one = |s: &Self, at: usize| s.input.cp_at(at).map_or(0, |(_, n)| n);
        let eof = self.input.bytes().len();
        // §3.10: AUTO の FOLLOW が空なら既定の `;`。既定文字列は FOLLOW ではないので消費する。
        let fallback = mode == "AUTO" && patterns.is_empty();
        let patterns = if fallback { &[";"][..] } else { patterns };
        let consume_sync = consume_sync || fallback;
        let mut sync_span = None;
        let mut at = start;
        while !patterns.is_empty() {
            let Some((_, n)) = self.input.cp_at(at) else {
                break;
            };
            // 最も手前の位置で、同位置なら最長（D-158）。
            if let Some(sync) = patterns
                .iter()
                .filter(|s| !s.is_empty() && self.input.starts_with(at, s))
                .max_by_key(|s| s.len())
            {
                sync_span = Some([at, at + sync.len()]);
                break;
            }
            at += n;
        }
        let end = if mode == "SKIP" {
            match sync_span {
                _ if self.input.cp_at(start).is_none() => return failed,
                None if patterns.is_empty() => start + one(self, start),
                None => eof,
                Some([found, _]) if found == start => start + one(self, start),
                Some([found, _]) => found,
            }
        } else {
            match sync_span {
                Some([found, stop]) => {
                    if consume_sync {
                        stop
                    } else {
                        found
                    }
                }
                None => match no_sync {
                    "consumeToEof" => eof,
                    "succeed" => start,
                    _ => return failed,
                },
            }
        };
        if end <= start {
            return failed;
        }
        let mut child = state.begin();
        child.advance::<MATCH>(end - start);
        let diag = self.diag_rule(rule, failed.diag);
        // D-027: 公開候補は表示語彙で、回復した規則の frame に属するものだけ
        // （生成側が回復つき規則の本体を `display_enter` / `display_leave` で囲う）。
        let hints = u32::try_from(self.recovery_hints.len()).unwrap_or(u32::MAX);
        self.recovery_hints
            .push(if DIAG { self.display.local_summary() } else { None });
        let detail = u32::try_from(self.recovery_events.len()).unwrap_or(u32::MAX);
        self.recovery_events.push(RecoveryEvent {
            rule,
            mode,
            sync_span,
            diag,
            hints,
        });
        let events = self.event(Event::Recovery {
            span: [start, end],
            detail,
        });
        Step {
            ok: true,
            state: state.commit(child),
            events,
            diag: failed.diag,
        }
    }
    pub fn has_value_group(&mut self, root: EventId) -> bool {
        let mut stack = self.take_stack();
        stack.push((root, false));
        let mut found = false;
        while let Some((id, _)) = stack.pop() {
            match self.ev(id) {
                Event::Values { .. } => {
                    found = true;
                    break;
                }
                Event::Join(a, b) => {
                    stack.push((b, false));
                    stack.push((a, false));
                }
                Event::Rule { child, .. } | Event::Capture { child, .. } | Event::Nest { child, .. } => {
                    stack.push((child, false))
                }
                _ => {}
            }
        }
        self.give_stack(stack);
        found
    }
    /// record の範囲（#166）。部分木の投影・生成 source のうち、入力の開始が rule の開始と同じ最初のものは
    /// 開始を、入力の終わりが rule の終わりと同じ最後のものは終わりを、その論理範囲にする。
    pub(crate) fn source_extent(&mut self, span: Span, root: EventId) -> Span {
        let mut stack = self.take_stack();
        stack.push((root, false));
        let (mut start, mut end) = (None, None);
        while let Some((id, _)) = stack.pop() {
            match self.ev(id) {
                Event::Join(a, b) => {
                    stack.push((b, false));
                    stack.push((a, false));
                }
                Event::Values { child, .. } | Event::Rule { child, .. } | Event::Capture { child, .. } => {
                    stack.push((child, false))
                }
                Event::Source { span: input, logical, .. } => {
                    if input[0] == span[0] && start.is_none() {
                        start = Some(logical[0]);
                    }
                    if input[1] == span[1] {
                        end = Some(logical[1]);
                    }
                }
                _ => {}
            }
        }
        self.give_stack(stack);
        [start.unwrap_or(span[0]), end.unwrap_or(span[1])]
    }
    /// 子の結果そのものが原文でない ADAPTER token（#164）なら、その text の番号（#166）。rule・capture・
    /// 値の包みと空の連接は透過し、選択は採用した候補の結果を返す。ほかの連接は消費した原文なので None。
    fn result_source(&self, mut root: EventId) -> Option<u32> {
        loop {
            match self.ev(root) {
                Event::Rule { child, .. } | Event::Capture { child, .. } | Event::Values { child, .. } => root = child,
                Event::Join(a, b) => match (self.ev(a), self.ev(b)) {
                    (Event::Empty, _) => root = b,
                    (_, Event::Empty) => root = a,
                    _ => return None,
                },
                Event::Source { text, .. } => return Some(text),
                _ => return None,
            }
        }
    }
    /// 部分木に原文でない ADAPTER token（#164）があれば、最初のものの論理開始。
    /// AST field の site はこれを見て、投影・生成 source を値にしない（Classic と同じく構文失敗）。
    pub(crate) fn noninput_source(&mut self, root: EventId) -> Option<usize> {
        if self.sources.is_empty() {
            return None;
        }
        let mut stack = self.take_stack();
        stack.push((root, false));
        let mut found = None;
        while let Some((id, _)) = stack.pop() {
            match self.ev(id) {
                Event::Join(a, b) => {
                    stack.push((b, false));
                    stack.push((a, false));
                }
                Event::Values { child, .. }
                | Event::Rule { child, .. }
                | Event::Capture { child, .. }
                | Event::Nest { child, .. } => stack.push((child, false)),
                Event::Source { logical, .. } => {
                    found = Some(logical[0]);
                    break;
                }
                _ => {}
            }
        }
        self.give_stack(stack);
        found
    }
    pub fn has_token_text(&self, mut root: EventId) -> bool {
        loop {
            match self.ev(root) {
                Event::Capture { child, .. }
                | Event::Rule { child, .. }
                | Event::Nest { child, .. }
                | Event::Values { child, .. } => root = child,
                Event::Token { text_span, .. } => return text_span.is_some(),
                _ => return false,
            }
        }
    }
    pub fn text_extent(&self, mut root: EventId, fallback: Span) -> Span {
        loop {
            match self.ev(root) {
                Event::Capture { child, .. }
                | Event::Rule { child, .. }
                | Event::Nest { child, .. }
                | Event::Values { child, .. } => root = child,
                Event::Token {
                    text_span: Some(span),
                    ..
                } => return span,
                _ => return fallback,
            }
        }
    }
    fn text_content_extent(&self, mut root: EventId, fallback: Span) -> Span {
        loop {
            match self.ev(root) {
                Event::Capture { child, .. } | Event::Rule { child, .. } | Event::Values { child, .. } | Event::Nest { child, .. } => root = child,
                Event::Token { content_span, text_span, .. } => return content_span.or(text_span).unwrap_or(fallback),
                _ => return fallback,
            }
        }
    }
    /// capture の値となる Text 節点を作る（D-077: 値は複製せず入力の byte 範囲で持つ）。
    pub fn semantic_text(&mut self, root: EventId, span: Span) -> u32 {
        // Token まで下って text_span / content_span を 1 回の走査で読む
        // （text_extent / text_content_extent / has_token_text と同じ規則）。
        let mut node = root;
        let token = loop {
            match self.ev(node) {
                Event::Capture { child, .. } | Event::Rule { child, .. } | Event::Values { child, .. } | Event::Nest { child, .. } => node = child,
                Event::Token { text_span, content_span, .. } => break Some((text_span, content_span)),
                _ => break None,
            }
        };
        let (extent, content, token_text) = match token {
            Some((Some(text), content)) => (text, content.unwrap_or(text), true),
            Some((None, content)) => (span, content.unwrap_or(span), false),
            None => (span, span, false),
        };
        let value = if token_text { content } else { self.trimmed_range(content) };
        let extent = self.span(extent);
        self.tree.text(extent, value)
    }
    pub fn take_scope(&mut self) -> Vec<(usize, Span)> {
        let mut v = self.scope_pool.pop().unwrap_or_default();
        v.clear();
        v
    }
    pub fn give_scope(&mut self, v: Vec<(usize, Span)>) {
        self.scope_pool.push(v);
    }
    /// scope イベントの capture 出現（trim 済み span）を完了順に集める。
    pub fn scope_captures(&mut self, root: EventId, sites: &[usize], out: &mut Vec<(usize, Span)>) {
        let mut stack = self.take_stack();
        stack.push((root, false));
        while let Some((id, done)) = stack.pop() {
            match self.ev(id) {
                Event::Join(a, b) => {
                    stack.push((b, false));
                    stack.push((a, false));
                }
                Event::Values { child, .. } | Event::Nest { child, .. } => stack.push((child, false)),
                Event::Capture {
                    site, span, child, ..
                } => {
                    if done {
                        if sites.contains(&site) {
                            let text = &self.text[span[0]..span[1]];
                            let leading =
                                text.len() - text.trim_start_matches(|c: char| c <= '\u{20}').len();
                            let len = text.trim_matches(|c: char| c <= '\u{20}').len();
                            out.push((site, [span[0] + leading, span[0] + leading + len]));
                        }
                    } else {
                        stack.push((id, true));
                        stack.push((child, false));
                    }
                }
                _ => {}
            }
        }
        self.give_stack(stack);
    }
}

pub mod lexical_program {
use std::collections::HashMap;

#[allow(clippy::upper_case_acronyms)]
#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub enum Op {
    LITERAL,
    ANY,
    EOF,
    BOF,
    BOL,
    EOL,
    RANGE,
    EXCEPT,
    SEQUENCE,
    CHOICE,
    REPEAT,
    LOOK,
    NOT,
    CAPTURE,
    BACKREF,
    SCOPE,
}

#[derive(Clone, Debug)]
pub struct LexicalExpression {
    pub op: Op,
    pub text: &'static str,
    pub min: i32,
    pub max: i32,
    pub children: &'static [LexicalExpression],
}

impl LexicalExpression {
    pub fn match_at(&self, source: &str, start: usize) -> Option<usize> {
        self.run(source, start, &mut HashMap::new())
    }
    fn run<'a>(
        &self,
        s: &'a str,
        p: usize,
        bindings: &mut HashMap<&'static str, &'a str>,
    ) -> Option<usize> {
        let before = bindings.clone();
        let end = self.eval(s, p, bindings);
        if end.is_none() {
            *bindings = before;
        }
        end
    }
    fn eval<'a>(
        &self,
        s: &'a str,
        p: usize,
        bindings: &mut HashMap<&'static str, &'a str>,
    ) -> Option<usize> {
        match self.op {
            Op::LITERAL => s[p..].starts_with(self.text).then_some(p + self.text.len()),
            Op::ANY => s[p..].chars().next().map(|c| p + c.len_utf8()),
            Op::EOF => (p == s.len()).then_some(p),
            Op::BOF => (p == 0).then_some(p),
            Op::BOL => {
                (p == 0 || matches!(s.as_bytes().get(p - 1), Some(b'\r' | b'\n'))).then_some(p)
            }
            Op::EOL => {
                (p == s.len() || matches!(s.as_bytes().get(p), Some(b'\r' | b'\n'))).then_some(p)
            }
            Op::RANGE => s[p..]
                .chars()
                .next()
                .filter(|c| (*c as i32) >= self.min && (*c as i32) <= self.max)
                .map(|c| p + c.len_utf8()),
            Op::EXCEPT => s[p..]
                .chars()
                .next()
                .filter(|c| !self.text.contains(*c))
                .map(|c| p + c.len_utf8()),
            Op::SEQUENCE => self
                .children
                .iter()
                .try_fold(p, |p, child| child.run(s, p, bindings)),
            Op::CHOICE => self
                .children
                .iter()
                .find_map(|child| child.run(s, p, bindings)),
            Op::REPEAT => {
                let mut end = p;
                let mut count = 0;
                while self.max < 0 || count < self.max {
                    let Some(next) = self.children[0].run(s, end, bindings) else {
                        break;
                    };
                    count += 1;
                    assert!(next != end || self.max >= 0, "nullable lexical repeat");
                    end = next;
                }
                (count >= self.min).then_some(end)
            }
            Op::LOOK | Op::NOT => {
                let matched = self.children[0].run(s, p, &mut bindings.clone()).is_some();
                (matched == (self.op == Op::LOOK)).then_some(p)
            }
            Op::CAPTURE => {
                let end = self.children[0].run(s, p, bindings)?;
                bindings.insert(self.text, &s[p..end]);
                Some(end)
            }
            Op::BACKREF => bindings
                .get(self.text)
                .filter(|text| s[p..].starts_with(**text))
                .map(|text| p + text.len()),
            Op::SCOPE => self.children[0].run(s, p, &mut HashMap::new()),
        }
    }
}


}
// LL(1) 認識専用 VM。失敗・予算超過では Session を変更せず参照経路へ戻す。
type Ll1Ranges = &'static [(u32, u32)];
#[derive(Clone, Copy)]
enum Ll1Op {
    Sequence(&'static [usize]),
    Choice(&'static [(Ll1Ranges, usize)]),
    Optional(usize),
    Repeat(usize, u64, Option<u64>),
    Call(usize),
    Literal(&'static str, bool),
    Class(Ll1Ranges),
    Eof,
}
#[derive(Clone, Copy)]
enum Ll1Frame {
    Sequence(&'static [usize], usize),
    Optional(usize),
    Repeat { target: usize, min: u64, max: Option<u64>, count: u64, last: usize },
    Call,
}
fn ll1_contains(ranges: Ll1Ranges, cp: u32) -> bool {
    ranges.iter().any(|&(lo, hi)| lo <= cp && cp <= hi)
}
impl<const DIAG: bool> Session<'_, DIAG> {
    pub fn ll1_run(&self, root: usize, start: usize, scan: impl Fn(usize,usize)->Option<Option<usize>>) -> Option<usize> {
        let mut p = start;
        let mut current = root;
        let mut frames = Vec::with_capacity(32);
        let mut calls = 0usize;
        'enter: loop {
            // 明示 stack の作業量を制限。深い再帰の資源診断は従来経路で確定する。
            if frames.len() >= 256 { return None; }
            let mut ok = true;
            if let Some(end) = scan(current, p) {
                match end { Some(end) => p = end, None => ok = false }
            } else {
            match LL1_TABLE[current] {
                Ll1Op::Sequence(items) => {
                    if let Some(&first) = items.first() {
                        frames.push(Ll1Frame::Sequence(items, 1));
                        current = first;
                        continue;
                    }
                }
                Ll1Op::Choice(rows) => {
                    let cp = self.input.cp_at(p).map(|(c, _)| c as u32);
                    if let Some((_, target)) = rows.iter().find(|(rs, _)| cp.is_some_and(|c| ll1_contains(rs, c))) {
                        current = *target;
                        continue;
                    }
                    ok = false;
                }
                Ll1Op::Optional(target) => {
                    frames.push(Ll1Frame::Optional(p));
                    current = target;
                    continue;
                }
                Ll1Op::Repeat(target, min, max) => {
                    if max == Some(0) { ok = min == 0; }
                    else {
                        frames.push(Ll1Frame::Repeat { target, min, max, count: 0, last: p });
                        current = target;
                        continue;
                    }
                }
                Ll1Op::Call(target) => {
                    if calls >= 32 || self.depth.saturating_add(calls) >= self.options.max_depth { return None; }
                    calls += 1;
                    frames.push(Ll1Frame::Call);
                    current = target;
                    continue;
                }
                Ll1Op::Literal(word, boundary) => {
                    ok = self.input.starts_with(p, word)
                        && !(boundary && self.input.identifier_byte_at(p + word.len()));
                    if ok { p += word.len(); }
                }
                Ll1Op::Class(ranges) => {
                    if let Some((c, n)) = self.input.cp_at(p).filter(|(c, _)| ll1_contains(ranges, *c as u32)) {
                        let _ = c;
                        p += n;
                    } else { ok = false; }
                }
                Ll1Op::Eof => ok = p == self.text.len(),
            }
            }
            loop {
                match frames.pop() {
                    None => return ok.then_some(p),
                    Some(Ll1Frame::Call) => calls -= 1,
                    Some(Ll1Frame::Sequence(items, next)) => {
                        if ok && next < items.len() {
                            frames.push(Ll1Frame::Sequence(items, next + 1));
                            current = items[next];
                            continue 'enter;
                        }
                    }
                    Some(Ll1Frame::Optional(start)) => {
                        if !ok { p = start; ok = true; }
                    }
                    Some(Ll1Frame::Repeat { target, min, max, count, last }) => {
                        if ok {
                            if p == last { return None; }
                            let count = count + 1;
                            if max.is_none_or(|max| count < max) {
                                frames.push(Ll1Frame::Repeat { target, min, max, count, last: p });
                                current = target;
                                continue 'enter;
                            }
                            ok = count >= min;
                        } else {
                            p = last;
                            ok = count >= min;
                        }
                    }
                }
            }
        }
    }
}

static LL1_TABLE:&[Ll1Op]=&[
Ll1Op::Literal("import",false),
Ll1Op::Literal("#",false),
Ll1Op::Literal("as",false),
Ll1Op::Literal(";",false),
Ll1Op::Literal(".",false),
Ll1Op::Literal("variable",false),
Ll1Op::Literal("var",false),
Ll1Op::Literal("$",false),
Ll1Op::Literal("set",false),
Ll1Op::Literal(";",false),
Ll1Op::Literal("description",false),
Ll1Op::Literal("=",false),
Ll1Op::Literal("if",false),
Ll1Op::Literal("not",false),
Ll1Op::Literal("exists",false),
Ll1Op::Literal("@",false),
Ll1Op::Literal("(",false),
Ll1Op::Literal(",",false),
Ll1Op::Literal(")",false),
Ll1Op::Literal("=",false),
Ll1Op::Literal("(",false),
Ll1Op::Literal(")",false),
Ll1Op::Literal("{",false),
Ll1Op::Literal("}",false),
Ll1Op::Literal(",",false),
Ll1Op::Literal("$",false),
Ll1Op::Literal("as",false),
Ll1Op::Literal("|",false),
Ll1Op::Literal("&",false),
Ll1Op::Literal("^",false),
Ll1Op::Literal("==",false),
Ll1Op::Literal("!=",false),
Ll1Op::Literal("<=",false),
Ll1Op::Literal(">=",false),
Ll1Op::Literal("<",false),
Ll1Op::Literal(">",false),
Ll1Op::Literal("+",false),
Ll1Op::Literal("-",false),
Ll1Op::Literal("*",false),
Ll1Op::Literal("/",false),
Ll1Op::Literal("(",false),
Ll1Op::Literal(",",false),
Ll1Op::Literal(")",false),
Ll1Op::Literal("[",false),
Ll1Op::Literal(":",false),
Ll1Op::Literal(":",false),
Ll1Op::Literal("]",false),
Ll1Op::Literal("(",false),
Ll1Op::Literal(",",false),
Ll1Op::Literal(")",false),
Ll1Op::Literal("$",false),
Ll1Op::Literal("(",false),
Ll1Op::Sequence(&[53]),
Ll1Op::Choice(&[(&[(115, 115)], 54),(&[(83, 83)], 55)]),
Ll1Op::Literal("string",false),
Ll1Op::Literal("String",false),
Ll1Op::Literal(")",false),
Ll1Op::Literal("$",false),
Ll1Op::Literal("(",false),
Ll1Op::Literal("?",false),
Ll1Op::Literal(":",false),
Ll1Op::Literal(")",false),
Ll1Op::Literal("if",false),
Ll1Op::Literal("(",false),
Ll1Op::Literal(")",false),
Ll1Op::Literal("{",false),
Ll1Op::Literal("}",false),
Ll1Op::Literal("else",false),
Ll1Op::Literal("{",false),
Ll1Op::Literal("}",false),
Ll1Op::Literal("match",false),
Ll1Op::Literal("{",false),
Ll1Op::Literal(",",false),
Ll1Op::Literal(",",false),
Ll1Op::Literal("}",false),
Ll1Op::Literal("->",false),
Ll1Op::Literal("default",false),
Ll1Op::Literal("->",false),
Ll1Op::Literal("(",false),
Ll1Op::Literal(",",false),
Ll1Op::Literal(")",false),
Ll1Op::Literal("external",false),
Ll1Op::Literal("returning",false),
Ll1Op::Optional(84),
Ll1Op::Literal("as",false),
Ll1Op::Optional(86),
Ll1Op::Literal(":",false),
Ll1Op::Literal("#",false),
Ll1Op::Literal("(",false),
Ll1Op::Literal(",",false),
Ll1Op::Literal(")",false),
Ll1Op::Literal("external",false),
Ll1Op::Literal("returning",false),
Ll1Op::Literal("as",false),
Ll1Op::Optional(95),
Ll1Op::Literal(":",false),
Ll1Op::Literal("#",false),
Ll1Op::Literal("(",false),
Ll1Op::Literal(",",false),
Ll1Op::Literal(")",false),
Ll1Op::Literal("external",false),
Ll1Op::Literal(":",false),
Ll1Op::Literal("#",false),
Ll1Op::Literal("(",false),
Ll1Op::Literal(",",false),
Ll1Op::Literal(")",false),
Ll1Op::Literal("external",false),
Ll1Op::Literal("#",false),
Ll1Op::Literal("(",false),
Ll1Op::Literal(",",false),
Ll1Op::Literal(")",false),
Ll1Op::Literal(".",false),
Ll1Op::Literal("call",false),
Ll1Op::Optional(114),
Ll1Op::Literal("internal",false),
Ll1Op::Literal("internal",false),
Ll1Op::Literal("(",false),
Ll1Op::Literal(",",false),
Ll1Op::Literal(")",false),
Ll1Op::Literal("?",false),
Ll1Op::Literal(":",false),
];
/// 統合 DFA の bitset 語数（literal 47 個）。0 なら cache を作らない。
const LEX_WORDS:usize=1;
/// 診断を記録しない読み飛ばし cache を持つ trivia policy 数（区切り集合で正規化済み）。
const TRIVIA_POLICIES:usize=1;
/// 全 literal 終端を 1 本にまとめた DFA（trie）。位置 `pos` から 1 回走らせ、
/// 一致した literal の id を `out` の bitset に立てる。長さは id ごとに静的。
fn lex_fill(bytes:&[u8],pos:usize,out:&mut [u64]) {
let mut p=pos;let mut state=0usize;
loop {
let Some(&c)=bytes.get(p) else {return;};
state=match state {
0=>match c {
33=>1,
35=>{out[0]|=2;3},
36=>{out[0]|=4;4},
38=>{out[0]|=8;5},
40=>{out[0]|=16;6},
41=>{out[0]|=32;7},
42=>{out[0]|=64;8},
43=>{out[0]|=128;9},
44=>{out[0]|=256;10},
45=>{out[0]|=512;11},
46=>{out[0]|=2048;13},
47=>{out[0]|=4096;14},
58=>{out[0]|=8192;15},
59=>{out[0]|=16384;16},
60=>{out[0]|=32768;17},
61=>{out[0]|=131072;19},
62=>{out[0]|=524288;21},
63=>{out[0]|=2097152;23},
64=>{out[0]|=4194304;24},
83=>25,
91=>{out[0]|=16777216;31},
93=>{out[0]|=33554432;32},
94=>{out[0]|=67108864;33},
97=>34,
99=>36,
100=>40,
101=>56,
105=>71,
109=>85,
110=>90,
114=>93,
115=>102,
118=>110,
123=>{out[0]|=17592186044416;118},
124=>{out[0]|=35184372088832;119},
125=>{out[0]|=70368744177664;120},
_=>return,
},
1=>match c {
61=>{out[0]|=1;2},
_=>return,
},
11=>match c {
62=>{out[0]|=1024;12},
_=>return,
},
17=>match c {
61=>{out[0]|=65536;18},
_=>return,
},
19=>match c {
61=>{out[0]|=262144;20},
_=>return,
},
21=>match c {
61=>{out[0]|=1048576;22},
_=>return,
},
25=>match c {
116=>26,
_=>return,
},
26=>match c {
114=>27,
_=>return,
},
27=>match c {
105=>28,
_=>return,
},
28=>match c {
110=>29,
_=>return,
},
29=>match c {
103=>{out[0]|=8388608;30},
_=>return,
},
34=>match c {
115=>{out[0]|=134217728;35},
_=>return,
},
36=>match c {
97=>37,
_=>return,
},
37=>match c {
108=>38,
_=>return,
},
38=>match c {
108=>{out[0]|=268435456;39},
_=>return,
},
40=>match c {
101=>41,
_=>return,
},
41=>match c {
102=>42,
115=>47,
_=>return,
},
42=>match c {
97=>43,
_=>return,
},
43=>match c {
117=>44,
_=>return,
},
44=>match c {
108=>45,
_=>return,
},
45=>match c {
116=>{out[0]|=536870912;46},
_=>return,
},
47=>match c {
99=>48,
_=>return,
},
48=>match c {
114=>49,
_=>return,
},
49=>match c {
105=>50,
_=>return,
},
50=>match c {
112=>51,
_=>return,
},
51=>match c {
116=>52,
_=>return,
},
52=>match c {
105=>53,
_=>return,
},
53=>match c {
111=>54,
_=>return,
},
54=>match c {
110=>{out[0]|=1073741824;55},
_=>return,
},
56=>match c {
108=>57,
120=>60,
_=>return,
},
57=>match c {
115=>58,
_=>return,
},
58=>match c {
101=>{out[0]|=2147483648;59},
_=>return,
},
60=>match c {
105=>61,
116=>65,
_=>return,
},
61=>match c {
115=>62,
_=>return,
},
62=>match c {
116=>63,
_=>return,
},
63=>match c {
115=>{out[0]|=4294967296;64},
_=>return,
},
65=>match c {
101=>66,
_=>return,
},
66=>match c {
114=>67,
_=>return,
},
67=>match c {
110=>68,
_=>return,
},
68=>match c {
97=>69,
_=>return,
},
69=>match c {
108=>{out[0]|=8589934592;70},
_=>return,
},
71=>match c {
102=>{out[0]|=17179869184;72},
109=>73,
110=>78,
_=>return,
},
73=>match c {
112=>74,
_=>return,
},
74=>match c {
111=>75,
_=>return,
},
75=>match c {
114=>76,
_=>return,
},
76=>match c {
116=>{out[0]|=34359738368;77},
_=>return,
},
78=>match c {
116=>79,
_=>return,
},
79=>match c {
101=>80,
_=>return,
},
80=>match c {
114=>81,
_=>return,
},
81=>match c {
110=>82,
_=>return,
},
82=>match c {
97=>83,
_=>return,
},
83=>match c {
108=>{out[0]|=68719476736;84},
_=>return,
},
85=>match c {
97=>86,
_=>return,
},
86=>match c {
116=>87,
_=>return,
},
87=>match c {
99=>88,
_=>return,
},
88=>match c {
104=>{out[0]|=137438953472;89},
_=>return,
},
90=>match c {
111=>91,
_=>return,
},
91=>match c {
116=>{out[0]|=274877906944;92},
_=>return,
},
93=>match c {
101=>94,
_=>return,
},
94=>match c {
116=>95,
_=>return,
},
95=>match c {
117=>96,
_=>return,
},
96=>match c {
114=>97,
_=>return,
},
97=>match c {
110=>98,
_=>return,
},
98=>match c {
105=>99,
_=>return,
},
99=>match c {
110=>100,
_=>return,
},
100=>match c {
103=>{out[0]|=549755813888;101},
_=>return,
},
102=>match c {
101=>103,
116=>105,
_=>return,
},
103=>match c {
116=>{out[0]|=1099511627776;104},
_=>return,
},
105=>match c {
114=>106,
_=>return,
},
106=>match c {
105=>107,
_=>return,
},
107=>match c {
110=>108,
_=>return,
},
108=>match c {
103=>{out[0]|=2199023255552;109},
_=>return,
},
110=>match c {
97=>111,
_=>return,
},
111=>match c {
114=>{out[0]|=4398046511104;112},
_=>return,
},
112=>match c {
105=>113,
_=>return,
},
113=>match c {
97=>114,
_=>return,
},
114=>match c {
98=>115,
_=>return,
},
115=>match c {
108=>116,
_=>return,
},
116=>match c {
101=>{out[0]|=8796093022208;117},
_=>return,
},
_=>return,
};
p+=1;
}
}

use super::ast::*;
const HAS_RECOVERY:bool=false;
const HAS_SOURCES:bool=false;
const SCOPE_MODES:&[&str]=&[];
const HAS_SCOPE:bool=false;
const RULES:&[&str]=&["TinyExpressionNeutral::Formula", "TinyExpressionNeutral::CodeBlock", "TinyExpressionNeutral::ImportDeclaration", "TinyExpressionNeutral::ClassName", "TinyExpressionNeutral::TypeRef", "TinyExpressionNeutral::VariableDeclaration", "TinyExpressionNeutral::Description", "TinyExpressionNeutral::OnlyIfAbsent", "TinyExpressionNeutral::Annotation", "TinyExpressionNeutral::AnnotationParameter", "TinyExpressionNeutral::MethodDeclaration", "TinyExpressionNeutral::MethodParameters", "TinyExpressionNeutral::MethodParameter", "TinyExpressionNeutral::Expression", "TinyExpressionNeutral::Infix", "TinyExpressionNeutral::InfixOp", "TinyExpressionNeutral::Membership", "TinyExpressionNeutral::Operand", "TinyExpressionNeutral::Postfix", "TinyExpressionNeutral::Suffix", "TinyExpressionNeutral::Field", "TinyExpressionNeutral::Slice", "TinyExpressionNeutral::MemberCall", "TinyExpressionNeutral::Primary", "TinyExpressionNeutral::Numeral", "TinyExpressionNeutral::Text", "TinyExpressionNeutral::Variable", "TinyExpressionNeutral::Cast", "TinyExpressionNeutral::Paren", "TinyExpressionNeutral::If", "TinyExpressionNeutral::Match", "TinyExpressionNeutral::Case", "TinyExpressionNeutral::Default", "TinyExpressionNeutral::Function", "TinyExpressionNeutral::Name", "TinyExpressionNeutral::External", "TinyExpressionNeutral::CalleeClassName", "TinyExpressionNeutral::Call", "TinyExpressionNeutral::Ternary"];
const EXPRESSIONS:&[&str]=&["expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3065:3249:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3065:3090:body/0/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3067:3076:body/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3091:3121:body/1/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3093:3110:body/1/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3122:3159:body/2/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3124:3143:body/2/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3164:3191:body/3/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3166:3176:body/3/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3192:3202:body/4/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3215:3245:body/5/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3217:3234:body/5/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3246:3249:body/6/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3308:3359:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3308:3359:body/0/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3310:3357:body/0/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3310:3325:body/0/0/0/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3328:3357:body/0/0/1/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3328:3338:body/0/0/1/0/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3339:3348:body/0/0/1/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3349:3357:body/0/0/1/2/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3449:3532:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3449:3457:body/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3458:3467:body/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3479:3505:body/2/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3481:3495:body/2/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3481:3484:body/2/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3485:3495:body/2/0/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3506:3510:body/3/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3511:3521:body/4/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3529:3532:body/5/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3599:3640:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3599:3609:body/0/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3616:3640:body/1/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3618:3632:body/1/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3618:3621:body/1/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3622:3632:body/1/0/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3703:3760:body/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3703:3729:body/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3703:3719:body/0/0/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3705:3707:body/0/0/0/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3720:3729:body/0/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3738:3760:body/1/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3738:3740:body/1/0/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3751:3760:body/1/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3928:4093:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3928:3950:body/0/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3930:3948:body/0/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3930:3940:body/0/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3943:3948:body/0/0/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3951:3954:body/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3955:3965:body/2/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3972:3989:body/3/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3974:3981:body/3/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3994:4052:body/4/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3996:4043:body/4/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3996:4001:body/4/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4002:4032:body/4/0/1/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4004:4016:body/4/0/1/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4033:4043:body/4/0/2/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4057:4085:body/5/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4059:4070:body/5/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4090:4093:body/6/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4114:4138:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4114:4127:body/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4128:4131:body/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4132:4138:body/2/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4186:4205:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4186:4190:body/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4191:4196:body/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4197:4205:body/2/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4276:4380:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4276:4279:body/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4280:4290:body/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4297:4300:body/2/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4301:4376:body/3/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4303:4374:body/3/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4303:4322:body/3/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4335:4374:body/3/0/1/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4337:4360:body/3/0/1/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4337:4340:body/3/0/1/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4341:4360:body/3/0/1/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4377:4380:body/4/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4463:4494:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4463:4473:body/0/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4480:4483:body/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4484:4494:body/2/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4630:4764:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4630:4669:body/0/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4632:4667:body/0/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4632:4648:body/0/0/0/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4651:4667:body/0/0/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4676:4686:body/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4693:4696:body/2/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4697:4729:body/3/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4699:4715:body/3/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4730:4733:body/4/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4734:4737:body/5/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4738:4748:body/6/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4761:4764:body/7/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4837:4892:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4837:4852:body/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4861:4892:body/1/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4863:4882:body/1/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4863:4866:body/1/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4867:4882:body/1/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4967:5035:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4967:4970:body/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4971:4981:body/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4988:5035:body/2/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4990:5027:body/2/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4990:4994:body/2/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4995:5027:body/2/0/1/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4997:5025:body/2/0/1/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4997:5013:body/2/0/1/0/0/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5016:5025:body/2/0/1/0/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5431:5586:body/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5431:5436:body/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5443:5450:body/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5457:5459:body/2/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5466:5471:body/3/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5478:5486:body/4/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5493:5497:body/5/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5504:5511:body/6/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5518:5522:body/7/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5529:5537:body/8/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5544:5548:body/9/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5555:5560:body/10/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5567:5575:body/11/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5582:5586:body/12/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5636:5762:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5636:5643:body/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5651:5704:body/1/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5653:5695:body/1/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5653:5675:body/1/0/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5653:5660:body/1/0/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5668:5675:body/1/0/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5685:5695:body/1/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5709:5762:body/2/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5711:5753:body/2/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5711:5733:body/2/0/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5711:5718:body/2/0/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5726:5733:body/2/0/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5743:5753:body/2/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5779:5858:body/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5779:5782:body/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5785:5788:body/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5791:5794:body/2/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5797:5801:body/3/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5804:5808:body/4/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5811:5815:body/5/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5818:5822:body/6/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5825:5828:body/7/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5831:5834:body/8/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5837:5840:body/9/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5843:5846:body/10/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5849:5852:body/11/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5855:5858:body/12/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5971:6063:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5971:5973:body/0/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5974:5977:body/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5978:6002:body/2/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5980:6000:body/2/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5980:5987:body/2/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5990:6000:body/2/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6015:6059:body/3/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6017:6045:body/3/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6017:6020:body/3/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6021:6045:body/3/0/1/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6023:6043:body/3/0/1/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6023:6030:body/3/0/1/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6033:6043:body/3/0/1/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6060:6063:body/4/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6081:6098:body/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6081:6088:body/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6091:6098:body/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6174:6225:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6174:6181:body/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6188:6194:body/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6205:6225:body/2/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6207:6213:body/2/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6242:6268:body/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6242:6247:body/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6250:6260:body/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6263:6268:body/2/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6339:6344:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6339:6344:body/0/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6411:6489:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6411:6414:body/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6415:6436:body/1/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6417:6427:body/1/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6437:6440:body/2/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6441:6460:body/3/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6443:6453:body/3/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6461:6485:body/4/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6463:6477:body/4/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6463:6466:body/4/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6467:6477:body/4/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6486:6489:body/5/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6554:6648:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6554:6560:body/0/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6567:6570:body/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6571:6644:body/2/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6573:6642:body/2/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6573:6597:body/2/0/0/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6575:6595:body/2/0/0/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6575:6582:body/2/0/0/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6585:6595:body/2/0/0/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6604:6642:body/2/0/1/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6606:6634:body/2/0/1/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6606:6609:body/2/0/1/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6610:6634:body/2/0/1/0/1/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6612:6632:body/2/0/1/0/1/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6612:6619:body/2/0/1/0/1/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6622:6632:body/2/0/1/0/1/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6645:6648:body/3/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6672:6801:body/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6672:6674:body/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6681:6686:body/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6693:6701:body/2/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6708:6712:body/3/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6719:6726:body/4/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6733:6737:body/5/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6744:6752:body/6/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6759:6763:body/7/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6770:6775:body/8/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6782:6790:body/9/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6797:6801:body/10/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6854:6860:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6854:6860:body/0/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6913:6919:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6913:6919:body/0/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6986:7024:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6986:6989:body/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6990:7000:body/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7007:7024:body/2/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7009:7016:body/2/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7071:7117:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7071:7074:body/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7075:7098:body/1/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7077:7096:body/1/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7077:7085:body/1/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7088:7096:body/1/0/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7099:7102:body/2/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7103:7106:body/3/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7107:7117:body/4/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7240:7319:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7240:7243:body/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7244:7254:body/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7262:7315:body/2/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7264:7303:body/2/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7264:7267:body/2/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7268:7278:body/2/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7289:7292:body/2/0/2/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7293:7303:body/2/0/3/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7316:7319:body/3/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7387:7486:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7387:7391:body/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7392:7395:body/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7396:7406:body/2/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7418:7421:body/3/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7422:7425:body/4/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7426:7436:body/5/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7447:7450:body/6/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7451:7457:body/7/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7458:7461:body/8/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7462:7472:body/9/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7483:7486:body/10/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7598:7686:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7598:7605:body/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7606:7609:body/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7610:7614:body/2/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7622:7641:body/3/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7624:7632:body/3/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7624:7627:body/3/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7628:7632:body/3/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7642:7686:body/4/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7644:7684:body/4/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7644:7672:body/4/0/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7644:7647:body/4/0/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7648:7655:body/4/0/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7669:7672:body/4/0/0/2/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7675:7684:body/4/0/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7757:7794:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7757:7767:body/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7779:7783:body/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7784:7794:body/2/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7854:7879:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7854:7863:body/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7864:7868:body/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7869:7879:body/2/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7988:8085:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7988:7997:body/0/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8004:8007:body/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8008:8081:body/2/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8010:8079:body/2/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8010:8034:body/2/0/0/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8012:8032:body/2/0/0/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8012:8019:body/2/0/0/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8022:8032:body/2/0/0/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8041:8079:body/2/0/1/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8043:8071:body/2/0/1/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8043:8046:body/2/0/1/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8047:8071:body/2/0/1/0/1/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8049:8069:body/2/0/1/0/1/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8049:8056:body/2/0/1/0/1/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8059:8069:body/2/0/1/0/1/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8082:8085:body/3/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8251:8272:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8251:8272:body/0/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8253:8270:body/0/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8253:8258:body/0/0/0/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8261:8270:body/0/0/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8362:9160:body/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8362:8587:body/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8362:8372:body/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8373:8397:body/0/1/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8375:8395:body/0/1/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8375:8386:body/0/1/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8387:8395:body/0/1/0/1/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8389:8393:body/0/1/0/1/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8398:8414:body/0/2/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8421:8428:body/0/3/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8423:8426:body/0/3/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8435:8499:body/0/4/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8437:8491:body/0/4/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8437:8472:body/0/4/0/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8437:8446:body/0/4/0/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8458:8461:body/0/4/0/0/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8462:8472:body/0/4/0/0/2/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8481:8491:body/0/4/0/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8506:8509:body/0/5/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8510:8583:body/0/6/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8512:8581:body/0/6/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8512:8536:body/0/6/0/0/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8514:8534:body/0/6/0/0/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8514:8521:body/0/6/0/0/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8524:8534:body/0/6/0/0/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8543:8581:body/0/6/0/1/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8545:8573:body/0/6/0/1/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8545:8548:body/0/6/0/1/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8549:8573:body/0/6/0/1/0/1/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8551:8571:body/0/6/0/1/0/1/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8551:8558:body/0/6/0/1/0/1/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8561:8571:body/0/6/0/1/0/1/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8584:8587:body/0/7/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8594:8814:body/1/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8594:8604:body/1/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8605:8616:body/1/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8617:8621:body/1/2/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8622:8631:body/1/3/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8638:8645:body/1/4/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8640:8643:body/1/4/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8662:8726:body/1/5/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8664:8718:body/1/5/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8664:8699:body/1/5/0/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8664:8673:body/1/5/0/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8685:8688:body/1/5/0/0/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8689:8699:body/1/5/0/0/2/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8708:8718:body/1/5/0/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8733:8736:body/1/6/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8737:8810:body/1/7/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8739:8808:body/1/7/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8739:8763:body/1/7/0/0/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8741:8761:body/1/7/0/0/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8741:8748:body/1/7/0/0/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8751:8761:body/1/7/0/0/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8770:8808:body/1/7/0/1/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8772:8800:body/1/7/0/1/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8772:8775:body/1/7/0/1/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8776:8800:body/1/7/0/1/0/1/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8778:8798:body/1/7/0/1/0/1/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8778:8785:body/1/7/0/1/0/1/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8788:8798:body/1/7/0/1/0/1/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8811:8814:body/1/8/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8821:8988:body/2/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8821:8831:body/2/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8832:8835:body/2/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8836:8900:body/2/2/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8838:8892:body/2/2/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8838:8873:body/2/2/0/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8838:8847:body/2/2/0/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8859:8862:body/2/2/0/0/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8863:8873:body/2/2/0/0/2/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8882:8892:body/2/2/0/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8907:8910:body/2/3/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8911:8984:body/2/4/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8913:8982:body/2/4/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8913:8937:body/2/4/0/0/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8915:8935:body/2/4/0/0/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8915:8922:body/2/4/0/0/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8925:8935:body/2/4/0/0/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8944:8982:body/2/4/0/1/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8946:8974:body/2/4/0/1/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8946:8949:body/2/4/0/1/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8950:8974:body/2/4/0/1/0/1/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8952:8972:body/2/4/0/1/0/1/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8952:8959:body/2/4/0/1/0/1/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8962:8972:body/2/4/0/1/0/1/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8985:8988:body/2/5/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8995:9160:body/3/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8995:9005:body/3/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9006:9072:body/3/1/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9008:9064:body/3/1/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9008:9049:body/3/1/0/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9008:9023:body/3/1/0/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9035:9038:body/3/1/0/0/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9039:9049:body/3/1/0/0/2/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9058:9064:body/3/1/0/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9079:9082:body/3/2/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9083:9156:body/3/3/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9085:9154:body/3/3/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9085:9109:body/3/3/0/0/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9087:9107:body/3/3/0/0/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9087:9094:body/3/3/0/0/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9097:9107:body/3/3/0/0/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9116:9154:body/3/3/0/1/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9118:9146:body/3/3/0/1/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9118:9121:body/3/3/0/1/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9122:9146:body/3/3/0/1/0/1/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9124:9144:body/3/3/0/1/0/1/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9124:9131:body/3/3/0/1/0/1/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9134:9144:body/3/3/0/1/0/1/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9157:9160:body/3/4/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9233:9270:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9233:9239:body/0/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9246:9270:body/1/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9248:9262:body/1/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9248:9251:body/1/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9252:9262:body/1/0/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9323:9460:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9323:9361:body/0/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9325:9359:body/0/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9325:9346:body/0/0/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9325:9331:body/0/0/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9332:9346:body/0/0/0/1/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9334:9344:body/0/0/0/1/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9349:9359:body/0/0/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9362:9372:body/1/tokenRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9379:9382:body/2/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9383:9456:body/3/optional", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9385:9454:body/3/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9385:9409:body/3/0/0/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9387:9407:body/3/0/0/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9387:9394:body/3/0/0/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9397:9407:body/3/0/0/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9416:9454:body/3/0/1/repeat", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9418:9446:body/3/0/1/0/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9418:9421:body/3/0/1/0/0/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9422:9446:body/3/0/1/0/1/group", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9424:9444:body/3/0/1/0/1/0/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9424:9431:body/3/0/1/0/1/0/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9434:9444:body/3/0/1/0/1/0/1/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9457:9460:body/4/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9564:9625:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9564:9574:body/0/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9586:9589:body/1/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9590:9600:body/2/ruleRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9611:9614:body/3/literal", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9615:9625:body/4/ruleRef"];
const BODIES:&[&str]=&["expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3065:3249:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3308:3359:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3449:3532:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3599:3640:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3703:3760:body/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3928:4093:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4114:4138:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4186:4205:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4276:4380:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4463:4494:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4630:4764:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4837:4892:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4967:5035:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5431:5586:body/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5636:5762:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5779:5858:body/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5971:6063:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6081:6098:body/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6174:6225:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6242:6268:body/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6339:6344:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6411:6489:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6554:6648:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6672:6801:body/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6854:6860:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6913:6919:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6986:7024:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7071:7117:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7240:7319:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7387:7486:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7598:7686:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7757:7794:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7854:7879:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7988:8085:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8251:8272:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8362:9160:body/choice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9233:9270:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9323:9460:body/seq", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9564:9625:body/seq"];
const RULE_NODE:&[bool]=&[true, true, true, true, true, true, false, true, true, true, true, true, true, false, true, false, true, false, true, false, true, true, true, false, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true];
const RULE_SLOTS:&[u32]=&[11, 1, 3, 3, 2, 5, 0, 0, 3, 2, 4, 2, 2, 0, 2, 0, 2, 0, 3, 0, 1, 3, 3, 0, 1, 1, 2, 1, 3, 3, 3, 2, 1, 3, 1, 5, 3, 3, 3];
const SITES:&[(&str,&str)]=&[("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3067:3076:body/0/0/ruleRef/capture/0", "codeBlocks"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3093:3110:body/1/0/ruleRef/capture/0", "imports"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3124:3143:body/2/0/ruleRef/capture/0", "declarations"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3166:3176:body/3/0/ruleRef/capture/0", "annotations"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3192:3202:body/4/ruleRef/capture/0", "expression"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3217:3234:body/5/0/ruleRef/capture/0", "methods"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3308:3359:body/0/group/capture/0", "source"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3458:3467:body/1/ruleRef/capture/0", "className"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3485:3495:body/2/0/1/tokenRef/capture/0", "method"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3511:3521:body/4/tokenRef/capture/0", "alias"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3599:3609:body/0/tokenRef/capture/0", "head"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3622:3632:body/1/0/1/tokenRef/capture/0", "tail"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3705:3707:body/0/0/0/tokenRef/capture/0", "explicit"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3720:3729:body/0/1/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3738:3740:body/1/0/tokenRef/capture/0", "explicit"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3751:3760:body/1/1/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3955:3965:body/2/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3974:3981:body/3/0/ruleRef/capture/0", "type"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4004:4016:body/4/0/1/0/ruleRef/capture/0", "onlyIfAbsent"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4033:4043:body/4/0/2/ruleRef/capture/0", "value"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4059:4070:body/5/0/ruleRef/capture/0", "description"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4280:4290:body/1/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4303:4322:body/3/0/0/ruleRef/capture/0", "parameters"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4341:4360:body/3/0/1/0/1/ruleRef/capture/0", "parameters"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4463:4473:body/0/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4484:4494:body/2/ruleRef/capture/0", "value"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4630:4669:body/0/group/capture/0", "type"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4676:4686:body/1/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4699:4715:body/3/0/ruleRef/capture/0", "parameters"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4738:4748:body/6/ruleRef/capture/0", "expression"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4837:4852:body/0/ruleRef/capture/0", "values"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4867:4882:body/1/0/1/ruleRef/capture/0", "values"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4971:4981:body/1/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4995:5027:body/2/0/1/group/capture/0", "type"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5636:5643:body/0/ruleRef/capture/0", "items"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5653:5660:body/1/0/0/0/ruleRef/capture/0", "items"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5668:5675:body/1/0/0/1/ruleRef/capture/0", "items"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5685:5695:body/1/0/1/ruleRef/capture/0", "items"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5711:5718:body/2/0/0/0/ruleRef/capture/0", "items"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5726:5733:body/2/0/0/1/ruleRef/capture/0", "items"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5743:5753:body/2/0/1/ruleRef/capture/0", "items"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5978:6002:body/2/group/capture/0", "candidates"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6021:6045:body/3/0/1/group/capture/0", "candidates"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6174:6181:body/0/ruleRef/capture/0", "base"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6188:6194:body/1/ruleRef/capture/0", "suffixes"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6207:6213:body/2/0/ruleRef/capture/0", "suffixes"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6339:6344:body/0/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6417:6427:body/1/0/ruleRef/capture/0", "start"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6443:6453:body/3/0/ruleRef/capture/0", "end"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6467:6477:body/4/0/1/ruleRef/capture/0", "step"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6554:6560:body/0/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6573:6597:body/2/0/0/group/capture/0", "args"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6610:6634:body/2/0/1/0/1/group/capture/0", "args"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6854:6860:body/0/tokenRef/capture/0", "text"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6913:6919:body/0/tokenRef/capture/0", "text"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6990:7000:body/1/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7009:7016:body/2/0/ruleRef/capture/0", "type"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7107:7117:body/4/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7244:7254:body/1/ruleRef/capture/0", "value"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7268:7278:body/2/0/1/ruleRef/capture/0", "thenExpr"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7293:7303:body/2/0/3/ruleRef/capture/0", "elseExpr"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7396:7406:body/2/ruleRef/capture/0", "condition"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7426:7436:body/5/ruleRef/capture/0", "thenExpr"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7462:7472:body/9/ruleRef/capture/0", "elseExpr"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7610:7614:body/2/ruleRef/capture/0", "cases"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7628:7632:body/3/0/1/ruleRef/capture/0", "cases"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7648:7655:body/4/0/0/1/ruleRef/capture/0", "defaultCase"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7757:7767:body/0/ruleRef/capture/0", "condition"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7784:7794:body/2/ruleRef/capture/0", "value"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7869:7879:body/2/ruleRef/capture/0", "value"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7988:7997:body/0/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8010:8034:body/2/0/0/group/capture/0", "args"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8047:8071:body/2/0/1/0/1/group/capture/0", "args"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8251:8272:body/0/group/capture/0", "text"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8398:8414:body/0/2/tokenRef/capture/0", "type"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8437:8446:body/0/4/0/0/0/ruleRef/capture/0", "className"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8462:8472:body/0/4/0/0/2/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8481:8491:body/0/4/0/1/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8512:8536:body/0/6/0/0/group/capture/0", "args"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8549:8573:body/0/6/0/1/0/1/group/capture/0", "args"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8622:8631:body/1/3/tokenRef/capture/0", "type"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8664:8673:body/1/5/0/0/0/ruleRef/capture/0", "className"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8689:8699:body/1/5/0/0/2/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8708:8718:body/1/5/0/1/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8739:8763:body/1/7/0/0/group/capture/0", "args"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8776:8800:body/1/7/0/1/0/1/group/capture/0", "args"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8838:8847:body/2/2/0/0/0/ruleRef/capture/0", "className"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8863:8873:body/2/2/0/0/2/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8882:8892:body/2/2/0/1/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8913:8937:body/2/4/0/0/group/capture/0", "args"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8950:8974:body/2/4/0/1/0/1/group/capture/0", "args"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9008:9023:body/3/1/0/0/0/ruleRef/capture/0", "className"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9039:9049:body/3/1/0/0/2/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9058:9064:body/3/1/0/1/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9085:9109:body/3/3/0/0/group/capture/0", "args"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9122:9146:body/3/3/0/1/0/1/group/capture/0", "args"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9233:9239:body/0/tokenRef/capture/0", "head"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9252:9262:body/1/0/1/tokenRef/capture/0", "tail"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9362:9372:body/1/tokenRef/capture/0", "name"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9385:9409:body/3/0/0/group/capture/0", "args"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9422:9446:body/3/0/1/0/1/group/capture/0", "args"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9564:9574:body/0/ruleRef/capture/0", "condition"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9590:9600:body/2/ruleRef/capture/0", "thenExpr"), ("expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9615:9625:body/4/ruleRef/capture/0", "elseExpr")];
impl<const DIAG: bool> Session<'_, DIAG> {
fn build_values(&mut self,root:EventId)->MappingResult<Vec<u32>> {let mut out=Vec::new();self.build_values_into(root,&mut out)?;Ok(out)}
#[inline(never)] fn build_values_into(&mut self,root:EventId,out:&mut Vec<u32>)->MappingResult<()> {let frame=0u8;let address=std::ptr::addr_of!(frame) as usize;let anchor=*self.mapping_anchor.get_or_insert(address);if self.mapping_depth>=self.options.limits.mapping_depth || anchor.abs_diff(address)>256*1024 {return Err(mapping_failure("maximum mapping depth exceeded"));}self.mapping_depth+=1;let result=self.build_values_inner(root,out);self.mapping_depth-=1;result}
fn build_values_inner(&mut self,mut root:EventId,out:&mut Vec<u32>)->MappingResult<()> {
// 大半の呼出しは Join を含まない 1 本の枝（P4 実測: complex-x64 で 10,883 回すべてが 1 event）。
// その場合は pool から stack を借りずに降りる。
loop {match self.ev(root) {
Event::Capture{child,..}|Event::Nest{child,..}=>root=child,
Event::Values{child,span,wrap,text}=>{let start=out.len();if !text {self.value_region+=1;}let built=self.build_values_into(child,out);if !text {self.value_region-=1;}built?;if text || wrap && ((out.len()==start+1 && self.tree.kind(out[start])==tree::KIND_TEXT) || (out.len()==start && span[0]!=span[1] && !self.has_recovery(child) && !self.has_value_group(child))) {let text=self.semantic_text(child,span);out.truncate(start);out.push(text);}return Ok(());},
Event::Rule{rule,span,child,caps}=>return self.build_rule(rule,caps,span,child,out),
Event::Join(..)=>break,
_=>return Ok(()),}}
let mut stack=self.take_stack();stack.push((root,false));while let Some((id,_))=stack.pop() {match self.ev(id) {Event::Join(a,b)=>{stack.push((b,false));stack.push((a,false));},Event::Capture{child,..}|Event::Nest{child,..}=>stack.push((child,false)),Event::Values{child,span,wrap,text}=>{let start=out.len();if !text {self.value_region+=1;}let built=self.build_values_into(child,out);if !text {self.value_region-=1;}built?;if text || wrap && ((out.len()==start+1 && self.tree.kind(out[start])==tree::KIND_TEXT) || (out.len()==start && span[0]!=span[1] && !self.has_recovery(child) && !self.has_value_group(child))) {let text=self.semantic_text(child,span);out.truncate(start);out.push(text);}},Event::Rule{rule,span,child,caps}=>self.build_rule(rule,caps,span,child,out)?,_=>{}}}self.give_stack(stack);Ok(())}
fn leaf(&mut self,ty:usize,span:Span,text:u32)->MappingResult<u32> {let span=self.span(span);self.tree.set_extent(text,span);let _=(span,text);Err(mapping_failure(format!("unknown leaf type {ty}")))}
fn build_rule(&mut self,rule:usize,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);let result=match rule {
0=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_0(caps,span,child,out);self.value_region=outer;built},
1=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_1(caps,span,child,out);self.value_region=outer;built},
2=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_2(caps,span,child,out);self.value_region=outer;built},
3=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_3(caps,span,child,out);self.value_region=outer;built},
4=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_4(caps,span,child,out);self.value_region=outer;built},
5=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_5(caps,span,child,out);self.value_region=outer;built},
6=>self.map_rule_6(caps,span,child,out),
7=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_7(caps,span,child,out);self.value_region=outer;built},
8=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_8(caps,span,child,out);self.value_region=outer;built},
9=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_9(caps,span,child,out);self.value_region=outer;built},
10=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_10(caps,span,child,out);self.value_region=outer;built},
11=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_11(caps,span,child,out);self.value_region=outer;built},
12=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_12(caps,span,child,out);self.value_region=outer;built},
13=>self.map_rule_13(caps,span,child,out),
14=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_14(caps,span,child,out);self.value_region=outer;built},
15=>self.map_rule_15(caps,span,child,out),
16=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_16(caps,span,child,out);self.value_region=outer;built},
17=>self.map_rule_17(caps,span,child,out),
18=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_18(caps,span,child,out);self.value_region=outer;built},
19=>self.map_rule_19(caps,span,child,out),
20=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_20(caps,span,child,out);self.value_region=outer;built},
21=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_21(caps,span,child,out);self.value_region=outer;built},
22=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_22(caps,span,child,out);self.value_region=outer;built},
23=>self.map_rule_23(caps,span,child,out),
24=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_24(caps,span,child,out);self.value_region=outer;built},
25=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_25(caps,span,child,out);self.value_region=outer;built},
26=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_26(caps,span,child,out);self.value_region=outer;built},
27=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_27(caps,span,child,out);self.value_region=outer;built},
28=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_28(caps,span,child,out);self.value_region=outer;built},
29=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_29(caps,span,child,out);self.value_region=outer;built},
30=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_30(caps,span,child,out);self.value_region=outer;built},
31=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_31(caps,span,child,out);self.value_region=outer;built},
32=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_32(caps,span,child,out);self.value_region=outer;built},
33=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_33(caps,span,child,out);self.value_region=outer;built},
34=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_34(caps,span,child,out);self.value_region=outer;built},
35=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_35(caps,span,child,out);self.value_region=outer;built},
36=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_36(caps,span,child,out);self.value_region=outer;built},
37=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_37(caps,span,child,out);self.value_region=outer;built},
38=>{let outer=std::mem::take(&mut self.value_region);let built=self.map_rule_38(caps,span,child,out);self.value_region=outer;built},
_=>Err(mapping_failure(format!("unknown rule {rule}"))),};result.map_err(|mut failure|{failure.span.get_or_insert(span);failure})}
fn map_rule_0(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut f0=self.take_values();self.node_values(&caps,&[0],&[],&[],None,&mut f0)?;
if !f0.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_CodeBlock}) {return Err(mapping_failure("codeBlocks: mapped value type mismatch"));}
let f0:Vec<u32>=f0;
let mut f1=self.take_values();self.node_values(&caps,&[1],&[],&[],None,&mut f1)?;
if !f1.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Import}) {return Err(mapping_failure("imports: mapped value type mismatch"));}
let f1:Vec<u32>=f1;
let mut f2=self.take_values();self.node_values(&caps,&[2],&[],&[],None,&mut f2)?;
if !f2.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_VariableDeclaration}) {return Err(mapping_failure("declarations: mapped value type mismatch"));}
let f2:Vec<u32>=f2;
let mut f3=self.take_values();self.node_values(&caps,&[3],&[],&[],None,&mut f3)?;
if !f3.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Annotation}) {return Err(mapping_failure("annotations: mapped value type mismatch"));}
let f3:Vec<u32>=f3;
let mut v4=self.take_values();self.node_values(&caps,&[4],&[],&[],None,&mut v4)?;
if !v4.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("expression: mapped value type mismatch"));}
if v4.is_empty() && self.missing_field(&caps,&[4]) {return Ok(());}
if v4.len()!=1 {return Err(mapping_failure("expression requires one node"));}let f4=v4.pop().unwrap();self.give_values(v4);
let f4:u32=f4;
let mut f5=self.take_values();self.node_values(&caps,&[5],&[],&[],None,&mut f5)?;
if !f5.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_MethodDeclaration}) {return Err(mapping_failure("methods: mapped value type mismatch"));}
let f5:Vec<u32>=f5;
self.give_captures(caps);let span=self.span(span);let l0=self.tree.list(&f0);self.give_values(f0);let l1=self.tree.list(&f1);self.give_values(f1);let l2=self.tree.list(&f2);self.give_values(f2);let l3=self.tree.list(&f3);self.give_values(f3);let l5=self.tree.list(&f5);self.give_values(f5);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Formula,0,span,&[l0[0],l0[1],l1[0],l1[1],l2[0],l2[1],l3[0],l3[1],f4,l5[0],l5[1]]);out.push(node);Ok(())}}
fn map_rule_1(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[6],&mut t0);if t0.is_empty() && self.missing_field(&caps,&[6]) {return Ok(());}
if t0.len()!=1 {return Err(mapping_failure("source requires one value"));}let f0=t0.pop().unwrap();self.give_values(t0);
let f0:u32=f0;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_CodeBlock,1,span,&[f0]);out.push(node);Ok(())}}
fn map_rule_2(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut v0=self.take_values();self.node_values(&caps,&[7],&[],&[],None,&mut v0)?;
if !v0.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_QualifiedName}) {return Err(mapping_failure("className: mapped value type mismatch"));}
if v0.is_empty() && self.missing_field(&caps,&[7]) {return Ok(());}
if v0.len()!=1 {return Err(mapping_failure("className requires one node"));}let f0=v0.pop().unwrap();self.give_values(v0);
let f0:u32=f0;
let mut t1=self.take_values();self.text_values(&caps,&[8],&mut t1);if t1.len()>1 {return Err(mapping_failure("method requires at most one value"));}let f1=t1.pop();self.give_values(t1);
let f1:Option<u32>=f1;
let mut t2=self.take_values();self.text_values(&caps,&[9],&mut t2);if t2.is_empty() && self.missing_field(&caps,&[9]) {return Ok(());}
if t2.len()!=1 {return Err(mapping_failure("alias requires one value"));}let f2=t2.pop().unwrap();self.give_values(t2);
let f2:u32=f2;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Import,2,span,&[f0,f1.unwrap_or(tree::NONE),f2]);out.push(node);Ok(())}}
fn map_rule_3(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[10],&mut t0);if t0.is_empty() && self.missing_field(&caps,&[10]) {return Ok(());}
if t0.len()!=1 {return Err(mapping_failure("head requires one value"));}let f0=t0.pop().unwrap();self.give_values(t0);
let f0:u32=f0;
let mut f1=self.take_values();self.text_values(&caps,&[11],&mut f1);
let f1:Vec<u32>=f1;
self.give_captures(caps);let span=self.span(span);let l1=self.tree.list(&f1);self.give_values(f1);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_QualifiedName,3,span,&[f0,l1[0],l1[1]]);out.push(node);Ok(())}}
fn map_rule_4(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[12, 14],&mut t0);if t0.len()>1 {return Err(mapping_failure("explicit requires at most one value"));}let f0=t0.pop();self.give_values(t0);
let f0:Option<u32>=f0;
let mut t1=self.take_values();self.text_values(&caps,&[13, 15],&mut t1);if t1.is_empty() && self.missing_field(&caps,&[13, 15]) {return Ok(());}
if t1.len()!=1 {return Err(mapping_failure("name requires one value"));}let f1=t1.pop().unwrap();self.give_values(t1);
let f1:u32=f1;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_TypeRef,4,span,&[f0.unwrap_or(tree::NONE),f1]);out.push(node);Ok(())}}
fn map_rule_5(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[16],&mut t0);if t0.is_empty() && self.missing_field(&caps,&[16]) {return Ok(());}
if t0.len()!=1 {return Err(mapping_failure("name requires one value"));}let f0=t0.pop().unwrap();self.give_values(t0);
let f0:u32=f0;
let mut v1=self.take_values();self.node_values(&caps,&[17],&[],&[],None,&mut v1)?;
if !v1.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_TypeRef}) {return Err(mapping_failure("type: mapped value type mismatch"));}
if v1.len()>1 {return Err(mapping_failure("type requires at most one node"));}let f1=v1.pop();self.give_values(v1);
let f1:Option<u32>=f1;
let mut v2=self.take_values();self.node_values(&caps,&[18],&[],&[],None,&mut v2)?;
if !v2.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_OnlyIfAbsent}) {return Err(mapping_failure("onlyIfAbsent: mapped value type mismatch"));}
if v2.len()>1 {return Err(mapping_failure("onlyIfAbsent requires at most one node"));}let f2=v2.pop();self.give_values(v2);
let f2:Option<u32>=f2;
let mut v3=self.take_values();self.node_values(&caps,&[19],&[],&[],None,&mut v3)?;
if !v3.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("value: mapped value type mismatch"));}
if v3.len()>1 {return Err(mapping_failure("value requires at most one node"));}let f3=v3.pop();self.give_values(v3);
let f3:Option<u32>=f3;
let mut t4=self.take_values();self.text_values(&caps,&[20],&mut t4);if t4.len()>1 {return Err(mapping_failure("description requires at most one value"));}let f4=t4.pop();self.give_values(t4);
let f4:Option<u32>=f4;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_VariableDeclaration,5,span,&[f0,f1.unwrap_or(tree::NONE),f2.unwrap_or(tree::NONE),f3.unwrap_or(tree::NONE),f4.unwrap_or(tree::NONE)]);out.push(node);Ok(())}}
fn map_rule_6(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{if self.value_region>0 {return Ok(());}let start=out.len();self.build_values_into(child,out)?;if out.len()==start && !self.has_recovery(child) && !self.has_value_group(child) {let text=self.semantic_text(child,span);out.push(text);}Ok(())}}
fn map_rule_7(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_OnlyIfAbsent,7,span,&[]);out.push(node);Ok(())}}
fn map_rule_8(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[21],&mut t0);if t0.is_empty() && self.missing_field(&caps,&[21]) {return Ok(());}
if t0.len()!=1 {return Err(mapping_failure("name requires one value"));}let f0=t0.pop().unwrap();self.give_values(t0);
let f0:u32=f0;
let mut f1=self.take_values();self.node_values(&caps,&[22, 23],&[],&[],None,&mut f1)?;
if !f1.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_AnnotationParameter}) {return Err(mapping_failure("parameters: mapped value type mismatch"));}
let f1:Vec<u32>=f1;
self.give_captures(caps);let span=self.span(span);let l1=self.tree.list(&f1);self.give_values(f1);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Annotation,8,span,&[f0,l1[0],l1[1]]);out.push(node);Ok(())}}
fn map_rule_9(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[24],&mut t0);if t0.is_empty() && self.missing_field(&caps,&[24]) {return Ok(());}
if t0.len()!=1 {return Err(mapping_failure("name requires one value"));}let f0=t0.pop().unwrap();self.give_values(t0);
let f0:u32=f0;
let mut v1=self.take_values();self.node_values(&caps,&[25],&[],&[],None,&mut v1)?;
if !v1.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("value: mapped value type mismatch"));}
if v1.is_empty() && self.missing_field(&caps,&[25]) {return Ok(());}
if v1.len()!=1 {return Err(mapping_failure("value requires one node"));}let f1=v1.pop().unwrap();self.give_values(v1);
let f1:u32=f1;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_AnnotationParameter,9,span,&[f0,f1]);out.push(node);Ok(())}}
fn map_rule_10(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[26],&mut t0);if t0.is_empty() && self.missing_field(&caps,&[26]) {return Ok(());}
if t0.len()!=1 {return Err(mapping_failure("type requires one value"));}let f0=t0.pop().unwrap();self.give_values(t0);
let f0:u32=f0;
let mut t1=self.take_values();self.text_values(&caps,&[27],&mut t1);if t1.is_empty() && self.missing_field(&caps,&[27]) {return Ok(());}
if t1.len()!=1 {return Err(mapping_failure("name requires one value"));}let f1=t1.pop().unwrap();self.give_values(t1);
let f1:u32=f1;
let mut v2=self.take_values();self.node_values(&caps,&[28],&[],&[],None,&mut v2)?;
if !v2.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_MethodParameters}) {return Err(mapping_failure("parameters: mapped value type mismatch"));}
if v2.len()>1 {return Err(mapping_failure("parameters requires at most one node"));}let f2=v2.pop();self.give_values(v2);
let f2:Option<u32>=f2;
let mut v3=self.take_values();self.node_values(&caps,&[29],&[],&[],None,&mut v3)?;
if !v3.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("expression: mapped value type mismatch"));}
if v3.is_empty() && self.missing_field(&caps,&[29]) {return Ok(());}
if v3.len()!=1 {return Err(mapping_failure("expression requires one node"));}let f3=v3.pop().unwrap();self.give_values(v3);
let f3:u32=f3;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_MethodDeclaration,10,span,&[f0,f1,f2.unwrap_or(tree::NONE),f3]);out.push(node);Ok(())}}
fn map_rule_11(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut f0=self.take_values();self.node_values(&caps,&[30, 31],&[],&[],None,&mut f0)?;
if !f0.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_MethodParameter}) {return Err(mapping_failure("values: mapped value type mismatch"));}
let f0:Vec<u32>=f0;
self.give_captures(caps);let span=self.span(span);let l0=self.tree.list(&f0);self.give_values(f0);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_MethodParameters,11,span,&[l0[0],l0[1]]);out.push(node);Ok(())}}
fn map_rule_12(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[32],&mut t0);if t0.is_empty() && self.missing_field(&caps,&[32]) {return Ok(());}
if t0.len()!=1 {return Err(mapping_failure("name requires one value"));}let f0=t0.pop().unwrap();self.give_values(t0);
let f0:u32=f0;
let mut t1=self.take_values();self.text_values(&caps,&[33],&mut t1);if t1.len()>1 {return Err(mapping_failure("type requires at most one value"));}let f1=t1.pop();self.give_values(t1);
let f1:Option<u32>=f1;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_MethodParameter,12,span,&[f0,f1.unwrap_or(tree::NONE)]);out.push(node);Ok(())}}
fn map_rule_13(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let start=out.len();self.build_values_into(child,out)?;if out.len()==start && !self.has_recovery(child) && !self.has_value_group(child) {let text=self.semantic_text(child,span);out.push(text);}else if out.len()==start+1 && self.tree.kind(out[start])==tree::KIND_TEXT {let text=self.semantic_text(child,span);out.truncate(start);out.push(text);}Ok(())}}
fn map_rule_14(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut f0=self.take_values();self.node_values(&caps,&[34, 35, 36, 37, 38, 39, 40],&[35, 38],&[35, 38],None,&mut f0)?;
if !f0.iter().all(|value|{let k=self.tree.kind(*value);k==tree::KIND_TEXT || k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Membership || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("items: mapped value type mismatch"));}
let f0:Vec<u32>=f0;
self.give_captures(caps);let span=self.span(span);let l0=self.tree.list(&f0);self.give_values(f0);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Infix,14,span,&[l0[0],l0[1]]);out.push(node);Ok(())}}
fn map_rule_15(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{if self.value_region>0 {return Ok(());}let start=out.len();self.build_values_into(child,out)?;if out.len()==start && !self.has_recovery(child) && !self.has_value_group(child) {let text=self.semantic_text(child,span);out.push(text);}Ok(())}}
fn map_rule_16(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut f0=self.take_values();self.node_values(&caps,&[41, 42],&[],&[],None,&mut f0)?;
if !f0.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Ternary || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("candidates: mapped value type mismatch"));}
let f0:Vec<u32>=f0;
self.give_captures(caps);let span=self.span(span);let l0=self.tree.list(&f0);self.give_values(f0);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Membership,16,span,&[l0[0],l0[1]]);out.push(node);Ok(())}}
fn map_rule_17(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let start=out.len();self.build_values_into(child,out)?;if out.len()==start && !self.has_recovery(child) && !self.has_value_group(child) {let text=self.semantic_text(child,span);out.push(text);}else if out.len()==start+1 && self.tree.kind(out[start])==tree::KIND_TEXT {let text=self.semantic_text(child,span);out.truncate(start);out.push(text);}Ok(())}}
fn map_rule_18(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut v0=self.take_values();self.node_values(&caps,&[43],&[],&[],None,&mut v0)?;
if !v0.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("base: mapped value type mismatch"));}
if v0.is_empty() && self.missing_field(&caps,&[43]) {return Ok(());}
if v0.len()!=1 {return Err(mapping_failure("base requires one node"));}let f0=v0.pop().unwrap();self.give_values(v0);
let f0:u32=f0;
let mut f1=self.take_values();self.node_values(&caps,&[44, 45],&[],&[],None,&mut f1)?;
if !f1.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Field || k==tree::K_g_TinyExpressionNeutralAST_2e_MemberCall || k==tree::K_g_TinyExpressionNeutralAST_2e_Slice}) {return Err(mapping_failure("suffixes: mapped value type mismatch"));}
let f1:Vec<u32>=f1;
self.give_captures(caps);let span=self.span(span);let l1=self.tree.list(&f1);self.give_values(f1);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Postfix,18,span,&[f0,l1[0],l1[1]]);out.push(node);Ok(())}}
fn map_rule_19(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let start=out.len();self.build_values_into(child,out)?;if out.len()==start && !self.has_recovery(child) && !self.has_value_group(child) {let text=self.semantic_text(child,span);out.push(text);}else if out.len()==start+1 && self.tree.kind(out[start])==tree::KIND_TEXT {let text=self.semantic_text(child,span);out.truncate(start);out.push(text);}Ok(())}}
fn map_rule_20(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[46],&mut t0);if t0.is_empty() && self.missing_field(&caps,&[46]) {return Ok(());}
if t0.len()!=1 {return Err(mapping_failure("name requires one value"));}let f0=t0.pop().unwrap();self.give_values(t0);
let f0:u32=f0;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Field,20,span,&[f0]);out.push(node);Ok(())}}
fn map_rule_21(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut v0=self.take_values();self.node_values(&caps,&[47],&[],&[],None,&mut v0)?;
if !v0.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("start: mapped value type mismatch"));}
if v0.len()>1 {return Err(mapping_failure("start requires at most one node"));}let f0=v0.pop();self.give_values(v0);
let f0:Option<u32>=f0;
let mut v1=self.take_values();self.node_values(&caps,&[48],&[],&[],None,&mut v1)?;
if !v1.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("end: mapped value type mismatch"));}
if v1.len()>1 {return Err(mapping_failure("end requires at most one node"));}let f1=v1.pop();self.give_values(v1);
let f1:Option<u32>=f1;
let mut v2=self.take_values();self.node_values(&caps,&[49],&[],&[],None,&mut v2)?;
if !v2.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("step: mapped value type mismatch"));}
if v2.len()>1 {return Err(mapping_failure("step requires at most one node"));}let f2=v2.pop();self.give_values(v2);
let f2:Option<u32>=f2;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Slice,21,span,&[f0.unwrap_or(tree::NONE),f1.unwrap_or(tree::NONE),f2.unwrap_or(tree::NONE)]);out.push(node);Ok(())}}
fn map_rule_22(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[50],&mut t0);if t0.is_empty() && self.missing_field(&caps,&[50]) {return Ok(());}
if t0.len()!=1 {return Err(mapping_failure("name requires one value"));}let f0=t0.pop().unwrap();self.give_values(t0);
let f0:u32=f0;
let mut f1=self.take_values();self.node_values(&caps,&[51, 52],&[],&[],None,&mut f1)?;
if !f1.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Ternary || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("args: mapped value type mismatch"));}
let f1:Vec<u32>=f1;
self.give_captures(caps);let span=self.span(span);let l1=self.tree.list(&f1);self.give_values(f1);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_MemberCall,22,span,&[f0,l1[0],l1[1]]);out.push(node);Ok(())}}
fn map_rule_23(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let start=out.len();self.build_values_into(child,out)?;if out.len()==start && !self.has_recovery(child) && !self.has_value_group(child) {let text=self.semantic_text(child,span);out.push(text);}else if out.len()==start+1 && self.tree.kind(out[start])==tree::KIND_TEXT {let text=self.semantic_text(child,span);out.truncate(start);out.push(text);}Ok(())}}
fn map_rule_24(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[53],&mut t0);if t0.is_empty() && self.missing_field(&caps,&[53]) {return Ok(());}
if t0.len()!=1 {return Err(mapping_failure("text requires one value"));}let f0=t0.pop().unwrap();self.give_values(t0);
let f0:u32=f0;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Numeral,24,span,&[f0]);out.push(node);Ok(())}}
fn map_rule_25(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[54],&mut t0);if t0.is_empty() && self.missing_field(&caps,&[54]) {return Ok(());}
if t0.len()!=1 {return Err(mapping_failure("text requires one value"));}let f0=t0.pop().unwrap();self.give_values(t0);
let f0:u32=f0;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Text,25,span,&[f0]);out.push(node);Ok(())}}
fn map_rule_26(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[55],&mut t0);if t0.is_empty() && self.missing_field(&caps,&[55]) {return Ok(());}
if t0.len()!=1 {return Err(mapping_failure("name requires one value"));}let f0=t0.pop().unwrap();self.give_values(t0);
let f0:u32=f0;
let mut v1=self.take_values();self.node_values(&caps,&[56],&[],&[],None,&mut v1)?;
if !v1.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_TypeRef}) {return Err(mapping_failure("type: mapped value type mismatch"));}
if v1.len()>1 {return Err(mapping_failure("type requires at most one node"));}let f1=v1.pop();self.give_values(v1);
let f1:Option<u32>=f1;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Variable,26,span,&[f0,f1.unwrap_or(tree::NONE)]);out.push(node);Ok(())}}
fn map_rule_27(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[57],&mut t0);if t0.is_empty() && self.missing_field(&caps,&[57]) {return Ok(());}
if t0.len()!=1 {return Err(mapping_failure("name requires one value"));}let f0=t0.pop().unwrap();self.give_values(t0);
let f0:u32=f0;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Cast,27,span,&[f0]);out.push(node);Ok(())}}
fn map_rule_28(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut v0=self.take_values();self.node_values(&caps,&[58],&[],&[],None,&mut v0)?;
if !v0.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("value: mapped value type mismatch"));}
if v0.is_empty() && self.missing_field(&caps,&[58]) {return Ok(());}
if v0.len()!=1 {return Err(mapping_failure("value requires one node"));}let f0=v0.pop().unwrap();self.give_values(v0);
let f0:u32=f0;
let mut v1=self.take_values();self.node_values(&caps,&[59],&[],&[],None,&mut v1)?;
if !v1.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("thenExpr: mapped value type mismatch"));}
if v1.len()>1 {return Err(mapping_failure("thenExpr requires at most one node"));}let f1=v1.pop();self.give_values(v1);
let f1:Option<u32>=f1;
let mut v2=self.take_values();self.node_values(&caps,&[60],&[],&[],None,&mut v2)?;
if !v2.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("elseExpr: mapped value type mismatch"));}
if v2.len()>1 {return Err(mapping_failure("elseExpr requires at most one node"));}let f2=v2.pop();self.give_values(v2);
let f2:Option<u32>=f2;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Paren,28,span,&[f0,f1.unwrap_or(tree::NONE),f2.unwrap_or(tree::NONE)]);out.push(node);Ok(())}}
fn map_rule_29(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut v0=self.take_values();self.node_values(&caps,&[61],&[],&[],None,&mut v0)?;
if !v0.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("condition: mapped value type mismatch"));}
if v0.is_empty() && self.missing_field(&caps,&[61]) {return Ok(());}
if v0.len()!=1 {return Err(mapping_failure("condition requires one node"));}let f0=v0.pop().unwrap();self.give_values(v0);
let f0:u32=f0;
let mut v1=self.take_values();self.node_values(&caps,&[62],&[],&[],None,&mut v1)?;
if !v1.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("thenExpr: mapped value type mismatch"));}
if v1.is_empty() && self.missing_field(&caps,&[62]) {return Ok(());}
if v1.len()!=1 {return Err(mapping_failure("thenExpr requires one node"));}let f1=v1.pop().unwrap();self.give_values(v1);
let f1:u32=f1;
let mut v2=self.take_values();self.node_values(&caps,&[63],&[],&[],None,&mut v2)?;
if !v2.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("elseExpr: mapped value type mismatch"));}
if v2.is_empty() && self.missing_field(&caps,&[63]) {return Ok(());}
if v2.len()!=1 {return Err(mapping_failure("elseExpr requires one node"));}let f2=v2.pop().unwrap();self.give_values(v2);
let f2:u32=f2;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_If,29,span,&[f0,f1,f2]);out.push(node);Ok(())}}
fn map_rule_30(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut f0=self.take_values();self.node_values(&caps,&[64, 65],&[],&[],None,&mut f0)?;
if !f0.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Case}) {return Err(mapping_failure("cases: mapped value type mismatch"));}
let f0:Vec<u32>=f0;
let mut v1=self.take_values();self.node_values(&caps,&[66],&[],&[],None,&mut v1)?;
if !v1.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Default}) {return Err(mapping_failure("defaultCase: mapped value type mismatch"));}
if v1.len()>1 {return Err(mapping_failure("defaultCase requires at most one node"));}let f1=v1.pop();self.give_values(v1);
let f1:Option<u32>=f1;
self.give_captures(caps);let span=self.span(span);let l0=self.tree.list(&f0);self.give_values(f0);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Match,30,span,&[l0[0],l0[1],f1.unwrap_or(tree::NONE)]);out.push(node);Ok(())}}
fn map_rule_31(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut v0=self.take_values();self.node_values(&caps,&[67],&[],&[],None,&mut v0)?;
if !v0.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("condition: mapped value type mismatch"));}
if v0.is_empty() && self.missing_field(&caps,&[67]) {return Ok(());}
if v0.len()!=1 {return Err(mapping_failure("condition requires one node"));}let f0=v0.pop().unwrap();self.give_values(v0);
let f0:u32=f0;
let mut v1=self.take_values();self.node_values(&caps,&[68],&[],&[],None,&mut v1)?;
if !v1.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("value: mapped value type mismatch"));}
if v1.is_empty() && self.missing_field(&caps,&[68]) {return Ok(());}
if v1.len()!=1 {return Err(mapping_failure("value requires one node"));}let f1=v1.pop().unwrap();self.give_values(v1);
let f1:u32=f1;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Case,31,span,&[f0,f1]);out.push(node);Ok(())}}
fn map_rule_32(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut v0=self.take_values();self.node_values(&caps,&[69],&[],&[],None,&mut v0)?;
if !v0.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("value: mapped value type mismatch"));}
if v0.is_empty() && self.missing_field(&caps,&[69]) {return Ok(());}
if v0.len()!=1 {return Err(mapping_failure("value requires one node"));}let f0=v0.pop().unwrap();self.give_values(v0);
let f0:u32=f0;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Default,32,span,&[f0]);out.push(node);Ok(())}}
fn map_rule_33(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[70],&mut t0);if t0.is_empty() && self.missing_field(&caps,&[70]) {return Ok(());}
if t0.len()!=1 {return Err(mapping_failure("name requires one value"));}let f0=t0.pop().unwrap();self.give_values(t0);
let f0:u32=f0;
let mut f1=self.take_values();self.node_values(&caps,&[71, 72],&[],&[],None,&mut f1)?;
if !f1.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Ternary || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("args: mapped value type mismatch"));}
let f1:Vec<u32>=f1;
self.give_captures(caps);let span=self.span(span);let l1=self.tree.list(&f1);self.give_values(f1);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Function,33,span,&[f0,l1[0],l1[1]]);out.push(node);Ok(())}}
fn map_rule_34(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[73],&mut t0);if t0.is_empty() && self.missing_field(&caps,&[73]) {return Ok(());}
if t0.len()!=1 {return Err(mapping_failure("text requires one value"));}let f0=t0.pop().unwrap();self.give_values(t0);
let f0:u32=f0;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Name,34,span,&[f0]);out.push(node);Ok(())}}
fn map_rule_35(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[74, 80],&mut t0);if t0.len()>1 {return Err(mapping_failure("type requires at most one value"));}let f0=t0.pop();self.give_values(t0);
let f0:Option<u32>=f0;
let mut v1=self.take_values();self.node_values(&caps,&[75, 81, 86, 91],&[],&[],None,&mut v1)?;
if !v1.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_QualifiedName}) {return Err(mapping_failure("className: mapped value type mismatch"));}
if v1.len()>1 {return Err(mapping_failure("className requires at most one node"));}let f1=v1.pop();self.give_values(v1);
let f1:Option<u32>=f1;
let mut t2=self.take_values();self.text_values(&caps,&[76, 77, 82, 83, 87, 88, 92, 93],&mut t2);if t2.is_empty() && self.missing_field(&caps,&[76, 77, 82, 83, 87, 88, 92, 93]) {return Ok(());}
if t2.len()!=1 {return Err(mapping_failure("name requires one value"));}let f2=t2.pop().unwrap();self.give_values(t2);
let f2:u32=f2;
let mut f3=self.take_values();self.node_values(&caps,&[78, 79, 84, 85, 89, 90, 94, 95],&[],&[],None,&mut f3)?;
if !f3.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Ternary || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("args: mapped value type mismatch"));}
let f3:Vec<u32>=f3;
self.give_captures(caps);let span=self.span(span);let l3=self.tree.list(&f3);self.give_values(f3);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_External,35,span,&[f0.unwrap_or(tree::NONE),f1.unwrap_or(tree::NONE),f2,l3[0],l3[1]]);out.push(node);Ok(())}}
fn map_rule_36(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[96],&mut t0);if t0.is_empty() && self.missing_field(&caps,&[96]) {return Ok(());}
if t0.len()!=1 {return Err(mapping_failure("head requires one value"));}let f0=t0.pop().unwrap();self.give_values(t0);
let f0:u32=f0;
let mut f1=self.take_values();self.text_values(&caps,&[97],&mut f1);
let f1:Vec<u32>=f1;
self.give_captures(caps);let span=self.span(span);let l1=self.tree.list(&f1);self.give_values(f1);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_QualifiedName,36,span,&[f0,l1[0],l1[1]]);out.push(node);Ok(())}}
fn map_rule_37(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut t0=self.take_values();self.text_values(&caps,&[98],&mut t0);if t0.is_empty() && self.missing_field(&caps,&[98]) {return Ok(());}
if t0.len()!=1 {return Err(mapping_failure("name requires one value"));}let f0=t0.pop().unwrap();self.give_values(t0);
let f0:u32=f0;
let mut f1=self.take_values();self.node_values(&caps,&[99, 100],&[],&[],None,&mut f1)?;
if !f1.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Ternary || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("args: mapped value type mismatch"));}
let f1:Vec<u32>=f1;
self.give_captures(caps);let span=self.span(span);let l1=self.tree.list(&f1);self.give_values(f1);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Call,37,span,&[f0,l1[0],l1[1]]);out.push(node);Ok(())}}
fn map_rule_38(&mut self,caps:(u32,u32),span:Span,child:EventId,out:&mut Vec<u32>)->MappingResult<()> {let _=(caps,span,child,&out);{let mut slots=self.take_captures();self.rule_captures(caps,&mut slots);let caps=slots;
let mut v0=self.take_values();self.node_values(&caps,&[101],&[],&[],None,&mut v0)?;
if !v0.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("condition: mapped value type mismatch"));}
if v0.is_empty() && self.missing_field(&caps,&[101]) {return Ok(());}
if v0.len()!=1 {return Err(mapping_failure("condition requires one node"));}let f0=v0.pop().unwrap();self.give_values(v0);
let f0:u32=f0;
let mut v1=self.take_values();self.node_values(&caps,&[102],&[],&[],None,&mut v1)?;
if !v1.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("thenExpr: mapped value type mismatch"));}
if v1.is_empty() && self.missing_field(&caps,&[102]) {return Ok(());}
if v1.len()!=1 {return Err(mapping_failure("thenExpr requires one node"));}let f1=v1.pop().unwrap();self.give_values(v1);
let f1:u32=f1;
let mut v2=self.take_values();self.node_values(&caps,&[103],&[],&[],None,&mut v2)?;
if !v2.iter().all(|value|{let k=self.tree.kind(*value);k==tree::K_g_TinyExpressionNeutralAST_2e_Call || k==tree::K_g_TinyExpressionNeutralAST_2e_Cast || k==tree::K_g_TinyExpressionNeutralAST_2e_External || k==tree::K_g_TinyExpressionNeutralAST_2e_Function || k==tree::K_g_TinyExpressionNeutralAST_2e_If || k==tree::K_g_TinyExpressionNeutralAST_2e_Infix || k==tree::K_g_TinyExpressionNeutralAST_2e_Match || k==tree::K_g_TinyExpressionNeutralAST_2e_Name || k==tree::K_g_TinyExpressionNeutralAST_2e_Numeral || k==tree::K_g_TinyExpressionNeutralAST_2e_Paren || k==tree::K_g_TinyExpressionNeutralAST_2e_Postfix || k==tree::K_g_TinyExpressionNeutralAST_2e_Text || k==tree::K_g_TinyExpressionNeutralAST_2e_Variable}) {return Err(mapping_failure("elseExpr: mapped value type mismatch"));}
if v2.is_empty() && self.missing_field(&caps,&[103]) {return Ok(());}
if v2.len()!=1 {return Err(mapping_failure("elseExpr requires one node"));}let f2=v2.pop().unwrap();self.give_values(v2);
let f2:u32=f2;
self.give_captures(caps);let span=self.span(span);let node=self.tree.record(tree::K_g_TinyExpressionNeutralAST_2e_Ternary,38,span,&[f0,f1,f2]);out.push(node);Ok(())}}
/// 出現（capture / rule / token）の収集と、AST 構築が rule ごとに読む直下 capture 表を
/// 1 回の走査で作る。以前は出現収集の後に AST 構築が rule ごとに `collect_captures` で
/// 同じ木をもう一度下っていた。
///
/// 直下 capture 表の作り方: capture は完了順に `pending` へ積む。走査は深さ優先なので
/// rule R に入った時点の `pending` の長さ `start` を覚えておけば、R が完了した時点の
/// `pending[start..]` はちょうど「R の直下 capture（間に別の rule を挟まないもの）を完了順に
/// 並べたもの」になる（内側の rule は自分の完了時に自分の分を抜き取って `pending` を
/// `start` まで戻すため、R の分だけが連続して残る）。これを `caps_flat` へ移して
/// `(開始, 個数)` を rule の event id に記録する。公開する出現（`captures` / `lexical` /
/// `tokens`）の並びと番号付けは従来どおり。
#[inline(never)]
fn occurrences<const OBSERVE: bool>(
    &mut self,
    root: EventId,
) -> (Vec<Capture>, Vec<LexicalOccurrence>, Vec<LexicalOccurrence>) {
    // 出現数は event 数で上から見積もる（capture / rule は event の一部）。伸長の複製を避ける。
    // P4 実測は capture も rule も event の 1/8 前後（complex 155+177 / 1,308、
    // complex-x64 9,731+10,824 / 80,246）。1/4 は 2 倍以上の過大確保で、x64 では
    // `Capture` 72 byte × 20,061 を確保して半分しか使っていなかった。
    let estimate = self.arena.len() / 6 + 8;
    // 公開観測を要求しない AST 走査では、出現表の分岐をコンパイル時に取り除く。
    let build_ast = !OBSERVE || self.options.wants_ast();
    let want_lexical = OBSERVE && self.options.lexical;
    // 公開する出現表は opt-in（D-035）。見積りで確保するのは要求されたときだけ
    // （AST だけのときに JSON 1 MB で 260,000 × 72 byte を確保して捨てていた）。
    let want_occurrences = OBSERVE;
    let mut captures = Vec::with_capacity(if want_occurrences { estimate } else { 0 });
    let mut lexical = Vec::new();
    let mut tokens = Vec::new();
    // AST の直下 capture 表（`pending` / `caps_flat`）は `build_ast` のままで、出現表の flag には
    // 依らない。走査の骨組み（rule ごとの開始位置）はどちらかが要るときに積む。
    let want_intervals = build_ast || want_occurrences;
    // 未完了の rule に属する capture の番号（完了順）。rule の完了時にその rule の
    // 完了順を直接書き込むので、所属表と後段の付け直しの走査は要らない。
    let mut pending_ids: Vec<u32> = Vec::with_capacity(if want_occurrences { estimate } else { 0 });
    // rule ごとの開始位置。`.0` は直下 capture 表（AST 用）、`.1` は公開出現の番号（出現表用）。
    let mut rule_starts: Vec<(u32, u32)> = Vec::new();
    let mut rule_occurrences: u32 = 0;
    let mut rule_order: u32 = 0;
    // 直下 capture 表（AST を作るときだけ）。event id で索く表は伸長だけする（本文の注記参照）。
    let mut caps_flat = std::mem::take(&mut self.caps_flat);
    let mut pending = std::mem::take(&mut self.caps_pending);
    if want_intervals {
        rule_starts.reserve(64);
    }
    if build_ast {
        caps_flat.clear();
        caps_flat.reserve(estimate);
        pending.clear();
    }
    // stack の要素は (event, 親 rule 出現, 出口か, 自身の rule 出現)。無しは u32::MAX。
    // event id も出現番号も入力 byte 数（u32 上限）で抑えられるので u32 に詰める（1 要素 16 byte）。
    const NONE: u32 = u32::MAX;
    let mut stack: Vec<(u32, u32, bool, u32)> = Vec::with_capacity(64);
    stack.push((root.0 as u32, NONE, false, NONE));
    let mut lexical_order = 0;
    // AST 木の見積り（D-077）: 完了した規則が作る record の slot 数の和。
    let mut rule_slots = 0usize;
    while let Some((mut id, mut parent, done, current)) = stack.pop() {
        // 左枝や単一の子へはそのまま降り、未訪問の右枝と完了処理だけを積む。
        // packed event から、走査の各段階で必要な欄だけを読む。
        loop {
            let event = &self.arena[id as usize];
            match event.tag {
                EV_JOIN => {
                    stack.push((event.w[1], parent, false, NONE));
                    id = event.w[0];
                }
                EV_VALUES | EV_NEST => id = event.w[2],
                EV_CAPTURE => {
                    let child = event.w[3];
                    if !done {
                        stack.push((id, parent, true, NONE));
                        id = child;
                        continue;
                    }
                    let site = event.w[0] as usize;
                    let span = event.span_at(1);
                    if build_ast {
                        let child = EventId(child as usize);
                        let extent = if event.flags != 0 {
                            self.selected_extent(child, span)
                        } else {
                            span
                        };
                        pending.push((site, extent, child));
                    }
                    if want_occurrences {
                        let order = captures.len();
                        pending_ids.push(order as u32);
                        captures.push(Capture {
                            rule_completion_order: 0,
                            occurrence_id: order,
                            site_id: SITES[site].0,
                            name: SITES[site].1,
                            span: self.span(span),
                            completion_order: order,
                        });
                    }
                    break;
                }
                EV_TOKEN => {
                    if want_lexical && event.w[6] != NONE {
                        tokens.push(LexicalOccurrence {
                            occurrence_id: tokens.len(),
                            parent_occurrence_id: (parent != NONE).then_some(parent as usize),
                            rule_id: RULES[event.token_rule()],
                            expr_id: EXPRESSIONS[event.w[6] as usize],
                            span: self.span(event.span_at(0)),
                            completion_order: lexical_order,
                        });
                        lexical_order += 1;
                    }
                    break;
                }
                EV_RULE => {
                    let rule = event.w[0] as usize;
                    if !done {
                        if want_intervals {
                            rule_starts.push((pending.len() as u32, pending_ids.len() as u32));
                        }
                        let index = if want_occurrences {
                            let index = rule_occurrences;
                            rule_occurrences += 1;
                            if want_lexical {
                                lexical.push(LexicalOccurrence {
                                    occurrence_id: index as usize,
                                    parent_occurrence_id: (parent != NONE).then_some(parent as usize),
                                    rule_id: RULES[rule],
                                    expr_id: BODIES[rule],
                                    span: self.span(event.span_at(1)),
                                    completion_order: 0,
                                });
                            }
                            index
                        } else {
                            parent
                        };
                        stack.push((id, parent, true, index));
                        id = event.w[3];
                        parent = index;
                        continue;
                    }
                    if want_intervals {
                        let (cap_start, id_start) = rule_starts.pop().unwrap_or((0, 0));
                        if build_ast {
                            rule_slots += RULE_SLOTS[rule] as usize;
                            let start = cap_start as usize;
                            let offset = caps_flat.len();
                            caps_flat.extend_from_slice(&pending[start..]);
                            pending.truncate(start);
                            self.set_rule_caps(
                                EventId(id as usize),
                                (offset as u32, (caps_flat.len() - offset) as u32),
                            );
                        }
                        if want_occurrences {
                            let start = id_start as usize;
                            // この rule の直下 capture に rule 完了順を書く（後段の走査の代わり）。
                            for &order in &pending_ids[start..] {
                                captures[order as usize].rule_completion_order =
                                    rule_order as usize;
                            }
                            pending_ids.truncate(start);
                        }
                    }
                    if current != NONE {
                        rule_order += 1;
                        if want_lexical {
                            let node: &mut LexicalOccurrence = &mut lexical[current as usize];
                            node.completion_order = lexical_order;
                        }
                        lexical_order += 1;
                    }
                    break;
                }
                _ => break,
            }
        }
    }
    for token in &mut tokens {
        token.occurrence_id += lexical.len();
    }
    if build_ast {
        // 木は所有 `Ast` だけの parse では pool に戻るので、既に足りていれば確保しない。
        // 根以外の値はどれかの capture の値なので、節点数は capture 数でほぼ決まる
        // （JSON 1 MB: capture 178,342 / 節点 178,343。P4 x64: capture 9,731 / 節点 10,434。
        // P4 は leaf 型への昇格が節点を足す）。slot は record の field 分（`RULE_SLOTS`）と
        // list の要素（capture 数が上限）。
        let captured = caps_flat.len();
        self.tree
            .reserve(captured + captured / 8 + 1, rule_slots + captured);
    }
    self.caps_flat = caps_flat;
    self.caps_pending = pending;
    (captures, lexical, tokens)
}
fn recovery_occurrences(&self, root: EventId) -> (Vec<Recovery>, Vec<Diagnostic>) {
    // D-025: `captureOccurrences` は「回復した領域を**自分の値としてそのまま持つ**
    // capture 出現」。間に AST ノードを作る（あるいは捨てる）規則が入ると、その外側の
    // capture の値はノードであって回復領域ではないので数えない。node 境界の深さを
    // 数え、capture と同じ深さにある回復だけを結び付ける。
    enum Visit {
        Enter(EventId),
        CaptureDone { start: usize, depth: u32 },
        NodeLeave,
    }
    let mut recoveries: Vec<Recovery> = Vec::new();
    // 回復ごとの node 境界の深さ（`recoveries` と同じ並び）。
    let mut recovery_depth: Vec<u32> = Vec::new();
    let mut diagnostics = Vec::new();
    let mut stack = vec![Visit::Enter(root)];
    let mut capture_order = 0;
    let mut depth = 0u32;
    while let Some(visit) = stack.pop() {
        let id = match visit {
            Visit::NodeLeave => {
                depth -= 1;
                continue;
            }
            Visit::CaptureDone { start, depth: at } => {
                // `capture_occurrence_ids` は出現表を返すかに依らない観測なので、
                // 番号付けは AST / lexical のときそのまま数える（D-035 の対象外）。
                if self.options.wants_ast() || self.options.lexical {
                    for (r, recovery) in recoveries[start..].iter_mut().enumerate() {
                        if recovery_depth[start + r] == at {
                            recovery.capture_occurrence_ids.push(capture_order);
                        }
                    }
                    capture_order += 1;
                }
                continue;
            }
            Visit::Enter(id) => id,
        };
        match self.ev(id) {
            Event::Join(a, b) => {
                stack.push(Visit::Enter(b));
                stack.push(Visit::Enter(a));
            }
            Event::Rule { rule, child, .. } => {
                if RULE_NODE[rule] {
                    depth += 1;
                    stack.push(Visit::NodeLeave);
                }
                stack.push(Visit::Enter(child));
            }
            Event::Values { child, .. } | Event::Nest { child, .. } => stack.push(Visit::Enter(child)),
            Event::Capture { child, .. } => {
                stack.push(Visit::CaptureDone {
                    start: recoveries.len(),
                    depth,
                });
                stack.push(Visit::Enter(child));
            }
            Event::Recovery { span, detail } => {
                let RecoveryEvent {
                    rule,
                    mode,
                    sync_span,
                    diag,
                    hints,
                } = self.recovery_events[detail as usize];
                // D-027: 公開する候補は表示語彙（`farthestExpected` と同じ蓄積）で、
                // 範囲は回復した規則の frame。主診断 DAG の label は Rust 内部の語彙
                // なので候補には使わず、規則経路の復元にだけ使う（D-020）。
                let path = self.diag.summary(diag).map_or(vec![], |(_, _, path)| path);
                let (far, expected) = self
                    .recovery_hints
                    .get(hints as usize)
                    .and_then(Clone::clone)
                    .unwrap_or((span[0], vec![]));
                let rule_path: Vec<_> = path.into_iter().map(|r| RULES[r]).collect();
                let span = self.span(span);
                diagnostics.push(Diagnostic {
                    kind: DiagnosticKind::Recovery,
                    offset_cp: span[0],
                    length_cp: span[1] - span[0],
                    farthest_cp: self.cp(far),
                    expected: expected.clone(),
                    farthest_expected: expected,
                    deepest_rule: rule_path.last().copied(),
                    rule_path,
                    message: Some("recovered input".into()),
                    recovery_id: Some(recoveries.len()),
                });
                recovery_depth.push(depth);
                recoveries.push(Recovery {
                    rule_id: RULES[rule],
                    mode,
                    span,
                    sync_span: sync_span.map(|s| self.span(s)),
                    capture_occurrence_ids: vec![],
                });
            }
            _ => {}
        }
    }
    (recoveries, diagnostics)
}
pub(crate) fn finish(self, step: Step) -> ParseResult {
    self.finish_checked(step).0
}
/// 結果と「診断付きで解析し直す必要があるか」を返す（`ParseOptions::diagnostics` 参照）。
/// fast mode で診断が要る結果になった入口は、同じ入力を診断モードで解析し直す。
pub(crate) fn finish_checked(mut self, mut step: Step) -> (ParseResult, bool) {
    if let Some(offset) = self.depth_failure {
        step = self.fail(State::default(), offset, "maximum parse depth exceeded");
    }
    if self.diag.exhausted || self.display.exhausted {
        self.resource_failure
            .get_or_insert((0, "diagnostic budget exceeded"));
    }
    if self.resource_failure.is_some() {
        step = Step {
            ok: false,
            ..Step::yes(State::default())
        };
    }
    // require_eof を問わず「入力が残った」ことを再解析の条件にする（保守的）。
    let incomplete = step.state.consumed != self.text.len();
    let trailing = step.ok && self.options.require_eof && incomplete;
    let ok = step.ok && !trailing;
    let consumed_cp = if step.ok {
        self.cp(step.state.consumed)
    } else {
        0
    };
    let matched_cp = if step.ok {
        self.cp(step.state.matched)
    } else {
        0
    };
    let mut diagnostics = Vec::new();
    if let Some((offset, label)) = self.resource_failure {
        diagnostics.push(Diagnostic {
            kind: DiagnosticKind::Resource,
            offset_cp: self.cp(offset),
            farthest_cp: self.cp(offset),
            expected: vec![label],
            farthest_expected: vec![label],
            deepest_rule: None,
            rule_path: vec![],
            message: Some(label.into()),
            recovery_id: None,
            length_cp: 0,
        });
    }
    // D-127: 最終の失敗は最遠失敗より raised failure を優先する（資源上限はさらに優先）。
    let raised = if step.ok || self.resource_failure.is_some() { None } else { self.raised };
    if let Some(raised) = raised {
        let offset = self.cp(raised.offset);
        diagnostics.push(Diagnostic {
            kind: match raised.name {
                Some(kind) => DiagnosticKind::Name(kind),
                None if raised.label => DiagnosticKind::Label,
                None => DiagnosticKind::Commit,
            },
            offset_cp: offset,
            farthest_cp: offset,
            expected: vec![raised.message],
            farthest_expected: vec![raised.message],
            deepest_rule: None,
            rule_path: vec![],
            message: Some(raised.message.into()),
            recovery_id: None,
            length_cp: self.cp(raised.end) - offset,
        });
    } else if let Some((pos, expected, path)) = self.diag.summary(step.diag) {
        let rule_path: Vec<_> = path.into_iter().map(|r| RULES[r]).collect();
        // D-129: 最遠位置に unique-longest の期待値が残っていれば、その種類の失敗にする（Classic と同じ）。
        let kind = if self.unique_failed && expected.contains(&"unique longest alternative") {
            DiagnosticKind::Ambiguity
        } else if self.unique_failed && expected.contains(&"nonempty unique longest alternative") {
            DiagnosticKind::EmptyChoice
        } else {
            DiagnosticKind::Syntax
        };
        diagnostics.push(Diagnostic {
            kind,
            offset_cp: self.cp(pos),
            farthest_cp: self.cp(pos),
            farthest_expected: expected.clone(),
            expected,
            deepest_rule: rule_path.last().copied(),
            rule_path,
            message: None,
            recovery_id: None,
            length_cp: 0,
        });
    }
    // D-014: farthest は失敗 frame / 成功枝内の失敗も含む独立観測。
    let (display_pos, display_expected) = self.display.summary();
    for diagnostic in &mut diagnostics {
        if matches!(diagnostic.kind, DiagnosticKind::Syntax | DiagnosticKind::Ambiguity | DiagnosticKind::EmptyChoice) {
            diagnostic.farthest_cp = self.cp(display_pos);
            diagnostic.farthest_expected = display_expected.clone();
        }
    }
    let hints = diagnostics
        .iter()
        .filter(|d| d.kind == DiagnosticKind::Syntax)
        .cloned()
        .collect();
    if trailing {
        let (mut farthest_cp, mut farthest_expected, deepest_rule, rule_path) =
            diagnostics
                .pop()
                .map_or((self.cp(display_pos), display_expected, None, vec![]), |d| {
                    (
                        d.farthest_cp,
                        d.farthest_expected,
                        d.deepest_rule,
                        d.rule_path,
                    )
                });
        if self.token_stream_profile && farthest_cp <= consumed_cp {
            farthest_cp = consumed_cp;
            farthest_expected.push("end of input");
            farthest_expected.sort_unstable();
            farthest_expected.dedup();
        }
        diagnostics.push(Diagnostic {
            kind: DiagnosticKind::TrailingInput,
            offset_cp: consumed_cp,
            farthest_cp,
            farthest_expected,
            expected: vec!["end of input"],
            deepest_rule,
            rule_path,
            message: None,
            recovery_id: None,
            length_cp: 0,
        });
    }
    if ok {
        diagnostics.clear();
    }
    // recovery を持たない文法では Recovery event が無く、走査しても空になる（走査を省く）。
    let (recoveries, recovery_diagnostics) = if step.ok && HAS_RECOVERY {
        self.recovery_occurrences(step.events)
    } else {
        (vec![], vec![])
    };
    diagnostics.splice(0..0, recovery_diagnostics);
    // 走査は AST の直下 capture 表のために `build_ast` でも要る。公開する出現表を作るかは
    // `occurrences` / `lexical` が決める（D-035）。認識だけで要求も無ければ走査ごと省く。
    // 出現表は解析全体が成立したときだけ公開する（D-158）。回復した解析は、回復領域の
    // `capture_occurrences` が表の添字を指すので、入力が残っていても公開する。
    let (captures, lexical, tokens) =
        if (ok || !recoveries.is_empty()) && (self.options.occurrences || self.options.lexical) {
            self.occurrences::<true>(step.events)
        } else if ok && self.options.wants_ast() {
            self.occurrences::<false>(step.events)
        } else {
            (vec![], vec![], vec![])
        };
    // D-077: AST は木（`self.tree`）へ作り、所有 `Ast` はそこから写す。
    let mut root = None;
    let mut mapped = false;
    self.nested_roots.clear();
    if ok && self.options.wants_ast() {
        match self.build_values(step.events).and_then(|mut nodes| {
            
            // D-160: 入口の AST 値は node（写像した規則・enum）で数える（Java は入口の node の列、
            // Classic は投影した node の数で決める）。node が無く、値が字句 1 つだけのときは、その字句を
            // AST にする（写像の無い入口の単独の text。`docs/harness-driver-protocol.md` の Rust の観測）。
            // node が無く字句が 2 つ以上なら AST なしの成功（D-028 (a)・D-156。Java も `ast: null`）。
            if nodes.len() > 1 {
                if nodes.iter().any(|&node| self.tree.kind(node) != super::ast::tree::KIND_TEXT) {
                    nodes.retain(|&node| self.tree.kind(node) != super::ast::tree::KIND_TEXT);
                } else {
                    nodes.clear();
                }
            }
            if nodes.len() == 1 {
                Ok(Some(nodes[0]))
            } else if nodes.is_empty() {
                // D-028: entry が AST 値を作らないのは mapping 失敗ではない（ast=null / mappingError=null）。
                Ok(None)
            } else {
                Err(mapping_failure("entry produced more than one AST value"))
            }
        }) {
            Ok(value) => {
                root = value;
                mapped = true;
            }
            Err(failure) => {
                let [start, end] = failure.span.map_or([consumed_cp; 2], |span| self.span(span));
                diagnostics.push(Diagnostic {
                    kind: DiagnosticKind::Mapping,
                    offset_cp: start,
                    farthest_cp: start,
                    expected: vec![],
                    farthest_expected: vec![],
                    deepest_rule: None,
                    rule_path: vec![],
                    message: Some(failure.message),
                    recovery_id: None,
                    length_cp: end - start,
                });
            }
        }
    }
    let ast = if self.options.build_ast {
        root.map(|root| self.tree.project(self.text, root))
    } else {
        None
    };
    let mut node_spans = Vec::new();
    if mapped && self.options.build_ast {
        node_spans.reserve_exact(self.tree.typed_node_count());
        self.tree.push_node_spans(&mut node_spans);
    }
    self.statistics.memo_entries = self.memo.len();
    self.statistics.memo_max_probe = self
        .memo
        .max_probe_len()
        .max(self.trivia_cache.max_probe_len());
    self.statistics.recipes = self.arena.len() - 1;
    self.statistics.ast_nodes = if mapped {
        self.tree.typed_node_count()
    } else {
        0
    };
    self.statistics.lexical_runs = self.lex.runs;
    self.statistics.lexical_probes = self.lex.probes;
    self.statistics.trivia_skip_hits = self.trivia_skip.hits.get();
    self.statistics.trivia_skip_misses = self.trivia_skip.misses.get();
    // value span は要求されたときだけ集める（D-035）。AST 自体は先に完成している。
    let mut value_spans = Vec::new();
    if let (true, Some(root)) = (self.options.value_spans, root) {
        value_spans.reserve(self.tree.node_count());
        let mut path = String::with_capacity(128);
        self.tree
            .collect_value_spans(self.text, root, &mut path, &mut value_spans);
    }
    // 木を返すときは結果へ移し（入力を 1 回複製する）、返さないときは pool へ戻す。
    let tree = match root {
        Some(root) if self.options.ast_tree => {
            let mut tree = std::mem::take(&mut self.tree);
            tree.set_root(root);
            tree.set_source(self.text);
            Some(tree)
        }
        _ => None,
    };
    let capture_boundaries = if mapped { self.capture_boundaries() } else { Vec::new() };
    let lexing = if self.options.collect_lexemes { self.stream_profile.map(|profile| LexingSession::new(self.text, self.options.preserve_trivia, profile, self.stream_lexemes.remove(&profile).unwrap_or_default(), Self::stream_next)) } else { None };
    let result = ParseResult {
        lexing,
        capture_boundaries,
        value_spans,
        ok,
        consumed_cp,
        matched_cp,
        ast,
        tree,
        captures,
        lexical,
        tokens,
        node_spans,
        diagnostics,
        hints,
        recoveries,
        declarations: if step.ok {
            self.scope.all_declarations().to_vec()
        } else {
            vec![]
        },
        references: if step.ok {
            self.scope.references().to_vec()
        } else {
            vec![]
        },
        scope_diagnostics: if step.ok {
            self.scope.diagnostics().to_vec()
        } else {
            vec![]
        },
        statistics: self.statistics,
        scope: ScopeResult {
            depth: self.scope.depth(),
            mode: SCOPE_MODES.to_vec(),
            events: if step.ok {
                self.effects
                    .iter()
                    .enumerate()
                    .map(|(order, effect)| {
                        // D-029: enter / leave / clear の name は scope を持つ規則名。
                        let owner = || effect.name.map(str::to_owned);
                        let (action, name, offset_cp, length_cp) = match &*effect.value {
                            ScanEffect::Enter => ("enter", owner(), effect.offset_cp, 0),
                            ScanEffect::Leave => ("leave", owner(), effect.offset_cp, 0),
                            ScanEffect::Clear => ("clear", owner(), effect.offset_cp, 0),
                            ScanEffect::Declare { name, offset_cp } => {
                                ("declare", Some(name.clone()), *offset_cp, effect.length_cp)
                            }
                            ScanEffect::Use {
                                name,
                                offset_cp,
                                len_cp,
                            } => ("use", Some(name.clone()), *offset_cp, *len_cp),
                            ScanEffect::Diagnostic {
                                message,
                                offset_cp,
                                len_cp,
                                ..
                            } => ("error", Some(message.clone()), *offset_cp, *len_cp),
                        };
                        ScopeEvent {
                            order,
                            action,
                            mode: effect.mode,
                            name,
                            offset_cp,
                            length_cp,
                        }
                    })
                    .collect()
            } else {
                vec![]
            },
        },
    };
    // 診断を要する結果（失敗・入力の残り・recovery / mapping / resource 診断）は fast mode では
    // 観測を持たないので、入口が診断モードで解析し直す。scope の意味診断（`scope_diagnostics`）は
    // 診断機構ではなく scope store の効果なので、fast mode でも同じものが得られる（再解析しない）。
    let escalate = !DIAG
        && (!result.ok
            || incomplete
            || !result.diagnostics.is_empty()
            || !result.recoveries.is_empty());
    self.recycle();
    (result, escalate)
}
}
