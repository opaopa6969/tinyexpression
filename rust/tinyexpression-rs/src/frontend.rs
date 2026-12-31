//! Drives the vendored ubnfc parser and projects its result onto this crate's shapes.

use crate::diagnostic::{ParseDiagnostic, ParseError};
use crate::generated::ast::Ast;
use crate::generated::compat;
use crate::generated::ubnfc::{self, ParseOptions, ParseResult};
use crate::generated::ubnfc_type_neutral as neutral;
use crate::type_neutral::{self, HiddenRule, TypeNote};
use crate::type_table::apply::{self, TableSyntax};
use crate::type_table::{self, Inputs, TypeTable};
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
        P4Engine::TypeNeutral => parse_neutral(source, &[], None).map(|read| read.ast),
    }
}

/// A formula read through the type-neutral grammar.
pub(crate) struct NeutralReading {
    pub(crate) ast: Ast,
    /// The types it had to assume.
    pub(crate) notes: Vec<TypeNote>,
    /// What it reads from outside with a type of the table.
    pub(crate) inputs: Inputs,
}

/// [`parse_root`] of a formula that may use the types of `table`, which only the type-neutral
/// reading knows.
pub(crate) fn parse_root_with_types(
    source: &str,
    engine: P4Engine,
    table: Option<&TypeTable>,
) -> Result<(Ast, Inputs), FrontendError> {
    match (engine, table) {
        (P4Engine::Ubnfc, Some(_)) => Err(FrontendError::Mapping(
            "a type table needs the type-neutral reading (p4Engine)".to_owned(),
        )),
        (_, None) => parse_root(source, engine).map(|ast| (ast, Inputs::default())),
        (_, table) => parse_neutral(source, &[], table).map(|read| (read.ast, read.inputs)),
    }
}

/// The type-neutral reading. `old` rules work as the typed grammar had them, for comparisons only.
pub(crate) fn parse_neutral(
    source: &str,
    old: &[HiddenRule],
    table: Option<&TypeTable>,
) -> Result<NeutralReading, FrontendError> {
    #[cfg(test)]
    RECOGNITIONS.with(|count| count.set(count.get() + 1));
    let result = recognize_neutral(source);
    if !result.ok {
        let rejection = neutral_rejection(&result, source, table);
        let earlier = match table {
            Some(_) => None,
            None => earlier_table_syntax(source, rejection.offset),
        };
        return Err(FrontendError::Parse(earlier.unwrap_or(rejection)));
    }
    let mut tree = result
        .ast
        .ok_or_else(|| FrontendError::Mapping("the parser produced no AST".to_owned()))?;
    let inputs = match table {
        Some(table) => Inputs {
            paths: apply::apply(&mut tree, source, table)?,
            table: table.clone(),
        },
        None => match apply::first_table_syntax(&tree, source) {
            Some(syntax) => {
                return Err(match without_table(source, &syntax) {
                    Some(diagnostic) => FrontendError::Parse(diagnostic),
                    None => FrontendError::Mapping("a type table is needed".to_owned()),
                })
            }
            None => Inputs::default(),
        },
    };
    let (ast, notes) = type_neutral::retype(&tree, old)?;
    Ok(NeutralReading { ast, notes, inputs })
}

fn recognize_neutral(source: &str) -> neutral::ParseResult {
    neutral::parse_entry_with_options(
        "TinyExpressionNeutral",
        None,
        source,
        neutral::ParseOptions::default(),
    )
    .expect("the vendored parser knows its own root rule")
}

/// What the language without a table says about syntax only a table gives a meaning: the same
/// message at the same place as before the grammar had it. The text is read again up to there,
/// followed by a character no formula has.
fn without_table(source: &str, syntax: &TableSyntax) -> Option<ParseDiagnostic> {
    let (TableSyntax::Field(at) | TableSyntax::Other(at)) = *syntax;
    let before: String = source.chars().take(at).chain(['\0']).collect();
    let mut diagnostic = neutral_rejection(&recognize_neutral(&before), &before, None);
    if matches!(syntax, TableSyntax::Field(_)) {
        diagnostic.expected.retain(|one| one == "(");
    }
    Some(diagnostic).filter(|found| !found.expected.is_empty())
}

/// Syntax of a type table before the place where a formula without one fails. That earlier place is
/// what is wrong: the parser went past it only because a table could give it a meaning.
/// The scan only proposes places; reading up to each of them decides.
fn earlier_table_syntax(source: &str, failed: usize) -> Option<ParseDiagnostic> {
    const TRIES: usize = 16;
    let chars: Vec<char> = source.chars().collect();
    let limit = failed.min(chars.len());
    let word = |c: &char| c.is_ascii_alphanumeric() || *c == '_';
    let skip = |mut at: usize, of: &dyn Fn(&char) -> bool| {
        while chars.get(at).is_some_and(of) {
            at += 1;
        }
        at
    };
    let blank = |c: &char| c.is_whitespace();
    let mut braces: Vec<(usize, bool)> = Vec::new();
    // The syntax, and what is expected there without a table.
    let mut places: Vec<(TableSyntax, &str)> = Vec::new();
    let mut at = 0;
    while at < limit && places.len() < TRIES {
        let c = chars[at];
        if c == '.' {
            let name = skip(at + 1, &word);
            let end = skip(name, &blank);
            let comment =
                chars.get(end) == Some(&'/') && matches!(chars.get(end + 1), Some('/' | '*'));
            if name > at + 1 && chars.get(end) != Some(&'(') && !comment && end <= limit {
                places.push((TableSyntax::Field(end), "("));
            }
        } else if c == '{' {
            let blanks = chars[..at].iter().rev().take_while(|c| blank(c)).count();
            braces.push((
                at,
                chars[..at - blanks].ends_with(&['m', 'a', 't', 'c', 'h']),
            ));
        } else if c == '}' {
            if let Some((open, true)) = braces.pop() {
                let body: String = chars[open..at].iter().collect();
                if !body.contains("default") {
                    places.push((TableSyntax::Other(at), ","));
                }
            }
        } else if word(&c) {
            let end = skip(at, &word);
            let name = skip(end, &blank);
            let user = |from: usize| {
                let name: String = chars[from..skip(from, &word)].iter().collect();
                !name.is_empty() && type_table::Ty::built_in(&name).is_none()
            };
            let named = at > 0 && matches!(chars[at - 1], '$' | '.');
            if !named && chars[at..end] == ['a', 's'] && name < limit && user(name) {
                places.push((TableSyntax::Other(name), "number"));
            }
            // `Rank name(`: the head of a method.
            let method = skip(name, &word);
            let known: String = chars[at..end].iter().collect();
            if name > end
                && method > name
                && chars.get(skip(method, &blank)) == Some(&'(')
                && !named
                && !type_table::starts_with_type_word(&known)
                && !matches!(
                    known.as_str(),
                    "call" | "internal" | "external" | "as" | "returning"
                )
            {
                places.push((TableSyntax::Other(at), "EOF"));
            }
            at = end;
            continue;
        }
        at += 1;
    }
    places.into_iter().find_map(|(syntax, expected)| {
        let (TableSyntax::Field(at) | TableSyntax::Other(at)) = syntax;
        let found = without_table(source, &syntax)?;
        (found.offset == at && found.expected.iter().any(|one| one == expected)).then_some(found)
    })
}

fn neutral_rejection(
    result: &neutral::ParseResult,
    source: &str,
    table: Option<&TypeTable>,
) -> ParseDiagnostic {
    let mut diagnostic = neutral_diagnostic(result, source);
    diagnostic.expected = spell_neutral(&diagnostic.expected, table);
    if table.is_none() {
        diagnostic.farthest.expected.retain(|one| {
            !matches!(
                one.as_str(),
                "FIELDParser"
                    | "FieldParser"
                    | "USER_TYPEParser"
                    | "METHOD_USER_TYPEParser"
                    | "MethodDeclarationGroup0Parser"
                    | "MATCH_ENDParser"
                    | "MatchGroup0Parser"
            )
        });
    }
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
    diagnostic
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
pub(crate) fn spell_neutral(expected: &[String], table: Option<&TypeTable>) -> Vec<String> {
    let mut spelled: Vec<String> = Vec::with_capacity(expected.len());
    let mut push = |word: &str| {
        if !spelled.iter().any(|seen| seen == word) {
            spelled.push(word.to_owned());
        }
    };
    for label in expected {
        // Syntax of a type table: only a table makes it possible.
        match (label.as_str(), table) {
            ("FIELD" | "USER_TYPE" | "METHOD_USER_TYPE" | "MATCH_END", None) | ("FIELD", _) => {
                continue
            }
            ("USER_TYPE" | "METHOD_USER_TYPE", Some(table)) => {
                table.type_names().for_each(&mut push);
                continue;
            }
            ("MATCH_END", Some(_)) => {
                push("}");
                continue;
            }
            ("BARE_NAME", Some(table)) => table.function_names().for_each(&mut push),
            _ => {}
        }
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

pub(crate) const DAYS: &[&str] = &[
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
