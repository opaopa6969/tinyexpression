//! Drives the vendored ubnfc parser and projects its result onto this crate's shapes.

use crate::diagnostic::{ParseDiagnostic, ParseError};
use crate::generated::ast::Ast;
use crate::generated::compat;
use crate::generated::ubnfc::{self, ParseOptions, ParseResult};
use crate::generated::ubnfc_type_neutral as neutral;
use crate::type_neutral::{self, HiddenRule, TypeNote};
use crate::{FrontendError, Span};

#[cfg(test)]
mod declarative_tests;
#[cfg(test)]
mod recognition_tests;

#[cfg(test)]
thread_local! {
    /// Recognitions of a whole source on this thread; [`run`] is the only way into the parser.
    static RECOGNITIONS: std::cell::Cell<usize> = const { std::cell::Cell::new(0) };
}

/// The grammar name the vendored parser answers to.
pub(crate) const GRAMMAR: &str = "TinyExpressionP4";

/// Which reading of the P4 language produces the typed AST. The names are those of the Java
/// `P4ParserEngine` (`classic` is Java only). The default is [`P4Engine::TypeNeutral`] since
/// issue #290; [`P4Engine::Ubnfc`] stays selectable as the way back through 3.x
/// (`docs/type-neutral-reading.md`).
#[derive(Clone, Copy, Debug, Default, Eq, PartialEq)]
pub enum P4Engine {
    /// The typed grammar `tinyexpression-p4.ubnf`: types are decided while parsing. The default
    /// before issue #290.
    Ubnfc,
    /// The type-neutral grammar `tinyexpression-neutral.ubnf`: types are decided afterwards
    /// ([`crate::type_neutral`]). The default since issue #290.
    #[default]
    TypeNeutral,
}

impl P4Engine {
    pub fn parse(name: &str) -> Option<Self> {
        [Self::Ubnfc, Self::TypeNeutral]
            .into_iter()
            .find(|engine| engine.name().eq_ignore_ascii_case(name.trim()))
    }

    pub fn name(self) -> &'static str {
        match self {
            Self::Ubnfc => "ubnfc",
            Self::TypeNeutral => "type-neutral",
        }
    }
}

/// Parses a whole formula with `engine`, up to the grammar root (no root-hint projection).
pub(crate) fn parse_root(source: &str, engine: P4Engine) -> Result<Ast, FrontendError> {
    match engine {
        P4Engine::Ubnfc => parse_entry(None, source),
        P4Engine::TypeNeutral => parse_neutral(source, &[]).map(|(ast, _)| ast),
    }
}

/// The type-neutral reading, and the types it had to assume. `old` rules work as the typed grammar
/// had them, for comparisons only.
pub(crate) fn parse_neutral(
    source: &str,
    old: &[HiddenRule],
) -> Result<(Ast, Vec<TypeNote>), FrontendError> {
    #[cfg(test)]
    RECOGNITIONS.with(|count| count.set(count.get() + 1));
    let result = neutral::parse_entry_with_options(
        "TinyExpressionNeutral",
        None,
        source,
        neutral::ParseOptions::default(),
    )
    .expect("the vendored parser knows its own root rule");
    if !result.ok {
        let mut diagnostic = neutral_diagnostic(&result, source);
        diagnostic.expected = spell_neutral(&diagnostic.expected);
        if diagnostic
            .expected
            .iter()
            .any(|word| word == "inDayTimeRange")
            && in_day_time_range(source, diagnostic.offset)
        {
            // The typed grammar expected a day of the week here; a bare name is one.
            diagnostic
                .expected
                .extend(DAYS.iter().map(|day| (*day).to_owned()));
        }
        return Err(FrontendError::Parse(diagnostic));
    }
    let tree = result
        .ast
        .ok_or_else(|| FrontendError::Mapping("the parser produced no AST".to_owned()))?;
    type_neutral::retype(&tree, old)
}

pub(crate) fn options() -> ParseOptions {
    ParseOptions::default()
}

/// Parses `source` from `entry` (`None` is the grammar root) and returns the ubnfc result.
pub(crate) fn run(entry: Option<&str>, source: &str, options: ParseOptions) -> ParseResult {
    #[cfg(test)]
    RECOGNITIONS.with(|count| count.set(count.get() + 1));
    // All lexical tokens are generated, so the generated entry point is used as is: it rejects
    // any accidentally reintroduced extern token, and when the native stack budget (not
    // `max_depth`) stopped the parse it parses again on a thread with a larger stack (ubnfc
    // D-070; not on wasm32, where the budgeted result is returned as before).
    crate::generated::ubnfc::parse_entry_with_options(GRAMMAR, entry, source, options)
        .expect("the vendored parser knows every entry rule this crate asks for")
}

/// Parses `source` from `entry` and maps the result onto the published typed AST.
pub(crate) fn parse_entry(entry: Option<&str>, source: &str) -> Result<Ast, FrontendError> {
    parse_entry_clipped(entry, source, None)
}

/// Same as [`parse_entry`], with explicit parser options.
pub(crate) fn parse_entry_with_options(
    entry: Option<&str>,
    source: &str,
    options: ParseOptions,
) -> Result<Ast, FrontendError> {
    project(run(entry, source, options), source, None)
}

/// Same as [`parse_entry`], clamping every span into `clip`.
pub(crate) fn parse_entry_clipped(
    entry: Option<&str>,
    source: &str,
    clip: Option<Span>,
) -> Result<Ast, FrontendError> {
    project(run(entry, source, options()), source, clip)
}

fn project(result: ParseResult, source: &str, clip: Option<Span>) -> Result<Ast, FrontendError> {
    if !result.ok {
        return Err(FrontendError::Parse(diagnostic(&result, source)));
    }
    let ast = result
        .ast
        .ok_or_else(|| FrontendError::Mapping("the parser produced no AST".to_owned()))?;
    compat::convert_clipped(&ast, clip).map_err(FrontendError::Mapping)
}

/// Every vendored parser has its own copy of the result types; the projection is the same.
macro_rules! diagnostics_of {
    ($generated:ident, $diagnostic:ident, $kind:ident) => {
        /// Projects the ubnfc diagnostics of a failed parse onto the published diagnostic shape.
        pub(crate) fn $diagnostic(
            result: &$generated::ParseResult,
            source: &str,
        ) -> ParseDiagnostic {
            let primary = result
                .diagnostics
                .iter()
                .find(|entry| {
                    matches!(
                        entry.kind,
                        $generated::DiagnosticKind::Syntax
                            | $generated::DiagnosticKind::TrailingInput
                    )
                })
                .or_else(|| result.diagnostics.first())
                .or_else(|| result.hints.first());
            match primary {
                Some(entry) => ParseDiagnostic {
                    kind: $kind(entry.kind),
                    offset: entry.offset_cp,
                    expected: owned(&entry.expected),
                    farthest: ParseError {
                        offset: entry.farthest_cp,
                        expected: owned(&entry.farthest_expected),
                    },
                },
                // Every rejection the generated parser reports carries at least one diagnostic; this
                // keeps the published shape total rather than panicking if that ever stops holding.
                None => ParseDiagnostic {
                    kind: if result.consumed_cp < source.chars().count() {
                        "trailing_input"
                    } else {
                        "syntax"
                    },
                    offset: result.consumed_cp,
                    expected: Vec::new(),
                    farthest: ParseError {
                        offset: result.matched_cp.max(result.consumed_cp),
                        expected: Vec::new(),
                    },
                },
            }
        }

        fn $kind(kind: $generated::DiagnosticKind) -> &'static str {
            use $generated::DiagnosticKind;
            match kind {
                DiagnosticKind::TrailingInput => "trailing_input",
                DiagnosticKind::Syntax => "syntax",
                DiagnosticKind::Mapping => "mapping",
                DiagnosticKind::Resource => "resource",
                DiagnosticKind::Recovery => "recovery",
                // Kinds the P4 / FormulaInfo grammars do not produce (no COMMIT, LABEL,
                // unique-longest or name snapshots); named as ubnfc's own driver names them.
                DiagnosticKind::Commit => "commit",
                DiagnosticKind::Label => "label",
                DiagnosticKind::Ambiguity => "ambiguity",
                DiagnosticKind::EmptyChoice => "empty_choice",
                DiagnosticKind::Name(kind) => kind,
            }
        }
    };
}
diagnostics_of!(ubnfc, diagnostic, kind);
diagnostics_of!(neutral, neutral_diagnostic, neutral_kind);

/// The type-neutral grammar names some terminals by token (`BARE_NAME`, `TRUTH`, `MEMBER`, ...)
/// where the typed grammar spells the words (`sin`, `true`, `.trim`, ...). Messages list the
/// expected set and editors filter their completions by it (the playground keeps a function or a
/// keyword only when its name is expected), so the reading that is the default since #290 spells
/// these tokens out the way the typed grammar did. Only `expected` is spelled; `farthest` stays
/// the parser's own vocabulary.
pub(crate) fn spell_neutral(expected: &[String]) -> Vec<String> {
    let mut spelled: Vec<String> = Vec::with_capacity(expected.len());
    let mut push = |word: &str| {
        if !spelled.iter().any(|seen| seen == word) {
            spelled.push(word.to_owned());
        }
    };
    for label in expected {
        let words: &[&str] = match label.as_str() {
            "BARE_NAME" => type_neutral::FUNCTIONS,
            "MEMBER" => type_neutral::MEMBERS,
            "TRUTH" => &["true", "false"],
            "IN" => &[".in"],
            "AS" => &["as"],
            "TYPE_WORD" => &[
                "number", "Number", "float", "Float", "string", "String", "boolean", "Boolean",
                "object", "Object",
            ],
            "RETURN_TYPE_WORD" => &["number", "float", "string", "boolean", "object"],
            "CALLEE" => &["IDENTIFIER"],
            other => {
                push(other);
                continue;
            }
        };
        for word in words {
            push(word);
        }
    }
    spelled
}

const DAYS: &[&str] = &[
    "MONDAY",
    "TUESDAY",
    "WEDNESDAY",
    "THURSDAY",
    "FRIDAY",
    "SATURDAY",
    "SUNDAY",
];

/// Whether `offset` (code points) is directly inside the parentheses of `inDayTimeRange(`.
fn in_day_time_range(source: &str, offset: usize) -> bool {
    let before: String = source.chars().take(offset).collect();
    let mut depth = 0usize;
    for (index, c) in before.char_indices().rev() {
        match c {
            ')' => depth += 1,
            '(' if depth == 0 => {
                return before[..index].trim_end().ends_with("inDayTimeRange");
            }
            '(' => depth -= 1,
            _ => {}
        }
    }
    false
}

fn owned(values: &[&'static str]) -> Vec<String> {
    values.iter().map(|value| (*value).to_owned()).collect()
}
