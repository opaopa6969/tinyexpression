//! Drives the vendored ubnfc parser and projects its result onto this crate's shapes.

use crate::diagnostic::{ParseDiagnostic, ParseError};
use crate::generated::ast::Ast;
use crate::generated::compat;
use crate::generated::ubnfc::{Diagnostic, DiagnosticKind, ParseOptions, ParseResult};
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

/// Projects the ubnfc diagnostics of a failed parse onto the published diagnostic shape.
pub(crate) fn diagnostic(result: &ParseResult, source: &str) -> ParseDiagnostic {
    let primary = result
        .diagnostics
        .iter()
        .find(|entry| {
            matches!(
                entry.kind,
                DiagnosticKind::Syntax | DiagnosticKind::TrailingInput
            )
        })
        .or_else(|| result.diagnostics.first())
        .or_else(|| result.hints.first());
    match primary {
        Some(entry) => ParseDiagnostic {
            kind: kind(entry),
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

fn kind(entry: &Diagnostic) -> &'static str {
    match entry.kind {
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

fn owned(values: &[&'static str]) -> Vec<String> {
    values.iter().map(|value| (*value).to_owned()).collect()
}
