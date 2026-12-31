//! The JSON contract shared by the `tinyexpression` CLI, the C ABI and the wasm32 exports
//! (issue #181).
//!
//! Every entry point takes UTF-8 source text and returns a [`Response`]: the exit code the CLI
//! uses and one line of JSON. The CLI prints `json` and exits with `exit_code`;
//! `tinyexpression-ffi` hands both to C and wasm callers unchanged. The JSON document, not a
//! Rust or C struct, is the stable interface: fields may be added, existing fields keep their
//! meaning (see `rust/README.md`, "ABI stability").

use crate::formula_info::{self, LoadError, LoadedFormula, LoaderOptions};
use crate::formula_info_span;
use crate::request::{self, Request};
use crate::runtime::{
    calculator_result, java_string, Context, ContextClock, ErrorKind, EvalError, ExternalHost,
    Host, NoExternals, Options, Program, TraceRecorder, XorShiftRandom,
};
use crate::{
    evaluate_with_engine, json_string, parse_with_engine, parse_with_types,
    type_neutral::{type_notes, TypeNote},
    type_table::TypeTable,
    EvaluationError, FrontendError, P4Engine, Value,
};

/// Success.
pub const EXIT_SUCCESS: u8 = 0;
/// Invalid command-line arguments (C ABI: a null pointer).
pub const EXIT_USAGE: u8 = 2;
/// Parse failure, including trailing input and FormulaInfo syntax errors.
pub const EXIT_PARSE: u8 = 3;
/// Mapping or type failure.
pub const EXIT_MAPPING: u8 = 4;
/// Evaluation failure.
pub const EXIT_EVALUATION: u8 = 5;
/// I/O failure (C ABI: input that is not UTF-8).
pub const EXIT_IO: u8 = 6;
/// FormulaInfo load failure that is not a syntax error.
pub const EXIT_LOAD: u8 = 7;
/// Internal error (C ABI only: a panic caught at the boundary).
pub const EXIT_INTERNAL: u8 = 70;

/// The crate version (shared with the Java release, see `rust/README.md`).
pub const VERSION: &str = env!("CARGO_PKG_VERSION");
/// The ubnfc commit the vendored parsers were generated from. `rust/check-generated.sh`
/// fails when it differs from `ubnfc_commit` in `rust/ubnfc-pin.txt`.
pub const UBNFC_COMMIT: &str = "4a77ba86a61231fe73ac91cf9fa8c52c912b7e7f";
/// Exact P4 grammar source identity; checked against `rust/ubnfc-pin.txt` in CI.
pub const GRAMMAR_SHA256: &str = "12b5fd5f83ef19d87dd8f15b99c1c03e6791633d3ca21ecf4a8212ed2e386c1c";

/// One JSON response and the exit code that goes with it.
#[derive(Clone, Debug, PartialEq, Eq)]
pub struct Response {
    pub exit_code: u8,
    pub json: String,
}

impl Response {
    fn ok(json: String) -> Self {
        Self {
            exit_code: EXIT_SUCCESS,
            json,
        }
    }

    fn failure(exit_code: u8, json: String) -> Self {
        Self { exit_code, json }
    }

    /// `{"ok":false,"stage":<stage>,"message":<message>}`.
    pub fn error(exit_code: u8, stage: &str, message: &str) -> Self {
        Self::failure(
            exit_code,
            format!(
                "{{\"ok\":false,\"stage\":{},\"message\":{}}}",
                json_string(stage),
                json_string(message)
            ),
        )
    }
}

/// `{"name":"tinyexpression","version":...,"ubnfc":...}`.
pub fn version_json() -> String {
    format!(
        "{{\"name\":\"tinyexpression\",\"version\":{},\"ubnfc\":{}}}",
        json_string(VERSION),
        json_string(UBNFC_COMMIT)
    )
}

fn frontend_failure(error: FrontendError) -> Response {
    match error {
        FrontendError::Parse(error) => Response::failure(
            EXIT_PARSE,
            format!(
                "{{\"ok\":false,\"stage\":\"parse\",\"diagnostic\":{}}}",
                error.canonical_json()
            ),
        ),
        FrontendError::Mapping(error) => Response::error(EXIT_MAPPING, "mapping", &error),
        FrontendError::TypeMismatch { message, span } => Response::failure(
            EXIT_MAPPING,
            format!(
                "{{\"ok\":false,\"stage\":\"type\",\"span\":[{},{}],\"message\":{}}}",
                span.start,
                span.end,
                json_string(&message)
            ),
        ),
    }
}

/// `parse`: `{"ok":true,"ast":...}`.
pub fn parse_json(source: &str) -> Response {
    parse_json_with_engine(source, P4Engine::default())
}

/// `parse --p4-engine NAME`.
pub fn parse_json_with_engine(source: &str, engine: P4Engine) -> Response {
    match parse_with_engine(source, engine) {
        Ok(ast) => Response::ok(format!("{{\"ok\":true,\"ast\":{}}}", ast.canonical_json())),
        Err(error) => frontend_failure(error),
    }
}

/// `check`: parse, map and type-check without printing the AST: `{"ok":true}`. Failures are
/// the `parse` failures.
pub fn check_json(source: &str) -> Response {
    check_json_with_engine(source, P4Engine::default())
}

/// `check --p4-engine NAME`: `{"ok":true}`, with `"notes"` where the type-neutral reading had to
/// assume a type the formula does not say (#291).
pub fn check_json_with_engine(source: &str, engine: P4Engine) -> Response {
    if let Err(error) = parse_with_engine(source, engine) {
        return frontend_failure(error);
    }
    notes_json(&match engine {
        P4Engine::TypeNeutral => type_notes(source).unwrap_or_default(),
        P4Engine::Ubnfc => Vec::new(),
    })
}

/// `parse --types FILE`: [`parse_json`] of a formula that uses the types of `types`, the JSON form of
/// a [`TypeTable`] (issue #292).
pub fn parse_json_with_types(source: &str, types: &str) -> Response {
    let ast = read_types(types)
        .and_then(|types| parse_with_types(source, &types).map_err(frontend_failure));
    match ast {
        Ok(ast) => Response::ok(format!("{{\"ok\":true,\"ast\":{}}}", ast.canonical_json())),
        Err(response) => response,
    }
}

/// `check --types FILE`: [`check_json`] of a formula that uses the types of `types`.
pub fn check_json_with_types(source: &str, types: &str) -> Response {
    let types = match read_types(types) {
        Ok(types) => types,
        Err(response) => return response,
    };
    if let Err(error) = parse_with_types(source, &types) {
        return frontend_failure(error);
    }
    match crate::frontend::parse_neutral(source, &[], Some(&types)) {
        Ok(read) => notes_json(&read.notes),
        Err(error) => frontend_failure(error),
    }
}

/// Reads a type table; a table that cannot be read is a usage error.
pub fn read_types(types: &str) -> Result<TypeTable, Response> {
    TypeTable::from_json(types).map_err(|error| Response::error(EXIT_USAGE, "types", &error))
}

fn notes_json(notes: &[TypeNote]) -> Response {
    if notes.is_empty() {
        return Response::ok("{\"ok\":true}".to_owned());
    }
    let notes: Vec<_> = notes
        .iter()
        .map(|note| {
            format!(
                "{{\"span\":[{},{}],\"message\":{}}}",
                note.span.start,
                note.span.end,
                json_string(&note.message)
            )
        })
        .collect();
    Response::ok(format!("{{\"ok\":true,\"notes\":[{}]}}", notes.join(",")))
}

/// `eval`: the context-free evaluator, `{"ok":true,"value":...}`.
pub fn eval_json(source: &str) -> Response {
    eval_json_with_engine(source, P4Engine::default())
}

/// `eval --p4-engine NAME`.
pub fn eval_json_with_engine(source: &str, engine: P4Engine) -> Response {
    match evaluate_with_engine(source, engine) {
        Ok(value) => Response::ok(format!(
            "{{\"ok\":true,\"value\":{}}}",
            value.canonical_json()
        )),
        Err(EvaluationError::Parse(error)) => frontend_failure(FrontendError::Parse(error)),
        Err(EvaluationError::Mapping(error)) => Response::error(EXIT_MAPPING, "mapping", &error),
        Err(error @ EvaluationError::TypeMismatch { .. }) => Response::failure(
            EXIT_MAPPING,
            format!(
                "{{\"ok\":false,\"stage\":\"type\",\"error\":{}}}",
                error.canonical_json()
            ),
        ),
        Err(error) => Response::failure(
            EXIT_EVALUATION,
            format!(
                "{{\"ok\":false,\"stage\":\"evaluation\",\"error\":{}}}",
                error.canonical_json()
            ),
        ),
    }
}

/// `load` / `run`: a FormulaInfo document (issue #180). The loader is configured as the Java
/// loader tests configure it (`siteId` multi-tenancy attribute, `checkKind` else
/// `calculatorName` as the name); `run` also evaluates every formula once on an empty context
/// with `random` seeded by `seed`.
pub fn formula_info_json(source: &str, options: &LoaderOptions, run: bool, seed: u64) -> Response {
    let formulas = match formula_info::load(source, options) {
        Ok(formulas) => formulas,
        Err(error) => return load_failure(source, options, error),
    };
    if run {
        let mut external = NoExternals;
        formulas_json(
            &all(&formulas),
            Some((&Context::new(), &mut external, seed)),
        )
    } else {
        formulas_json(&all(&formulas), None)
    }
}

/// The `formulas` response of `load` (no evaluation) and `run` (every formula once on its own
/// copy of `context`).
fn all(formulas: &[LoadedFormula]) -> Vec<&dyn DocumentFormula> {
    formulas.iter().map(|f| f as &dyn DocumentFormula).collect()
}

fn result_fields(value: &Value) -> String {
    format!(
        "\"value\":{},\"text\":{}",
        value.canonical_json(),
        json_string(&java_string(value))
    )
}

fn formulas_json(
    formulas: &[&dyn DocumentFormula],
    evaluation: Option<(&Context, &mut dyn ExternalHost, u64)>,
) -> Response {
    let mut failed = false;
    let mut items = Vec::with_capacity(formulas.len());
    if let Some((context, external, seed)) = evaluation {
        let mut random = XorShiftRandom::new(seed);
        let mut host = Host {
            external,
            clock: &ContextClock,
            random: &mut random,
        };
        // `formula_info::evaluate_all` over the selection: each formula on its own copy of
        // `context`, one host and one random sequence for all of them, in document order.
        for formula in formulas {
            let result = match formula.evaluate(&mut context.clone(), &mut host) {
                Ok(value) => result_fields(&value),
                Err(error) => {
                    failed = true;
                    format!("\"error\":{}", error.canonical_json())
                }
            };
            items.push(format!("{{\"info\":{},{result}}}", formula.info_json()));
        }
    } else {
        for formula in formulas {
            items.push(format!("{{\"info\":{}}}", formula.info_json()));
        }
    }
    Response::failure(
        if failed {
            EXIT_EVALUATION
        } else {
            EXIT_SUCCESS
        },
        format!("{{\"ok\":{},\"formulas\":[{}]}}", !failed, items.join(",")),
    )
}

fn read_request(text: &str, source_field: &str) -> Result<(Request, String), Response> {
    let usage = |message: String| Response::error(EXIT_USAGE, "request", &message);
    let json = request::parse_json(text).map_err(|e| usage(format!("invalid JSON: {e}")))?;
    let source = json
        .str_field(source_field)
        .ok_or_else(|| usage(format!("the request needs a string field {source_field:?}")))?
        .to_owned();
    let request = request::read_request(&json).map_err(usage)?;
    Ok((request, source))
}

/// `{"kind":<Java exception>,"message":...}` plus the parser diagnostic when there is one.
fn eval_error_json(stage: &str, error: &EvalError) -> String {
    let diagnostic = error
        .diagnostic
        .as_ref()
        .map(|d| format!(",\"diagnostic\":{}", d.canonical_json()))
        .unwrap_or_default();
    format!(
        "{{\"ok\":false,\"stage\":{},\"error\":{}{diagnostic}}}",
        json_string(stage),
        error.canonical_json()
    )
}

/// `eval-context` (issue #201): evaluates `formula` as the Java `P4_AST_EVALUATOR` calculator
/// does, with the request's result type, number type, `CalculationContext` variables and
/// stubbed externals (the request format is documented in `request.rs` and the crate README).
///
/// Success is `{"ok":true,"value":...,"text":<String.valueOf(result)>}`. A formula the
/// calculator cannot be built from fails with `"stage":"create"` (exit 3 for a parse error,
/// 4 otherwise), an evaluation failure with `"stage":"apply"` (exit 5); both carry
/// `"error":{"kind":<Java exception>,"message":...}` and, for parse errors, `"diagnostic"`.
pub fn eval_context_json(request_text: &str) -> Response {
    eval_context_response(request_text, None)
}

/// `eval-context --trace` / `te_eval_trace` (issue #201, stage 3): [`eval_context_json`] with
/// the tree walker's evaluation trace. The response is the `eval-context` response plus
/// `"trace":{"steps","recorded","truncated","root"}` (see [`crate::runtime::trace`]); a
/// formula that cannot be built has `"trace":null`. The value is the one `eval-context`
/// returns: tracing only observes the walker.
pub fn eval_trace_json(request_text: &str) -> Response {
    let mut recorder = TraceRecorder::default();
    eval_context_response(request_text, Some(&mut recorder))
}

/// `eval --trace`: a plain formula traced on an empty context (float result and numbers), the
/// `eval-context` defaults.
pub fn eval_formula_trace_json(source: &str) -> Response {
    eval_trace_json(&format!("{{\"formula\":{}}}", json_string(source)))
}

fn with_trace(json: String, trace: Option<&TraceRecorder>) -> String {
    match trace {
        None => json,
        Some(recorder) => format!(
            "{},\"trace\":{}}}",
            &json[..json.len() - 1],
            recorder.to_json()
        ),
    }
}

fn eval_context_response(request_text: &str, trace: Option<&mut TraceRecorder>) -> Response {
    let (request, formula) = match read_request(request_text, "formula") {
        Ok(read) => read,
        Err(response) => return response,
    };
    evaluate_request(request, &formula, trace, None)
}

pub(crate) fn eval_linked_context_json(
    text: &str,
    linked: &mut crate::runtime::bindings::LinkedCode,
) -> Response {
    let json = match request::parse_json(text) {
        Ok(json) => json,
        Err(e) => return Response::error(EXIT_USAGE, "request", &format!("invalid JSON: {e}")),
    };
    if json.get("formula").is_some() && json.str_field("formula") != Some(linked.source()) {
        return Response::error(
            EXIT_MAPPING,
            "link",
            "CB007: request formula differs from compiled source",
        );
    }
    let request = match request::read_request(&json) {
        Ok(request) => request,
        Err(e) => return Response::error(EXIT_USAGE, "request", &e),
    };
    let source = linked.source().to_owned();
    evaluate_request(request, &source, None, Some(linked))
}

struct LinkedExternals<'a> {
    linked: Option<&'a mut crate::runtime::bindings::Registry>,
    stubs: &'a mut request::StubExternals,
}
impl crate::runtime::ExternalHost for LinkedExternals<'_> {
    fn class_exists(&self, name: &str) -> bool {
        self.linked.as_ref().is_some_and(|r| r.class_exists(name)) || self.stubs.class_exists(name)
    }
    fn invoke(
        &mut self,
        call: &crate::runtime::ExternalCall<'_>,
        vars: &dyn crate::runtime::Variables,
    ) -> Result<crate::Value, crate::runtime::ExternalError> {
        if let Some(registry) = self
            .linked
            .as_mut()
            .filter(|r| r.class_exists(call.class_name))
        {
            registry.invoke(call, vars)
        } else {
            self.stubs.invoke(call, vars)
        }
    }
}

fn evaluate_request(
    mut request: Request,
    formula: &str,
    mut trace: Option<&mut TraceRecorder>,
    linked: Option<&mut crate::runtime::bindings::LinkedCode>,
) -> Response {
    let options = Options::new(request.result_type)
        .with_number_type(request.number_type)
        .with_engine(request.engine);
    let program = match linked.as_ref().map_or_else(
        || match &request.types {
            Some(types) => Program::with_types(formula, options, types),
            None => Program::new(formula, options),
        },
        |l| l.program(options),
    ) {
        Ok(program) => program,
        Err(error) => {
            let exit = if error.kind == ErrorKind::Parse && error.diagnostic.is_some() {
                EXIT_PARSE
            } else {
                EXIT_MAPPING
            };
            let json = eval_error_json("create", &error);
            let json = if trace.is_some() {
                format!("{},\"trace\":null}}", &json[..json.len() - 1])
            } else {
                json
            };
            return Response::failure(exit, json);
        }
    };
    let mut random = XorShiftRandom::new(request.seed);
    let mut external = LinkedExternals {
        linked: linked.map(|l| &mut l.registry),
        stubs: &mut request.externals,
    };
    let mut host = Host {
        external: &mut external,
        clock: &ContextClock,
        random: &mut random,
    };
    let result = match trace.as_deref_mut() {
        Some(recorder) => program.eval_tree_traced(&mut request.context, &mut host, recorder),
        None => program.eval_tree(&mut request.context, &mut host),
    };
    let trace = trace.as_deref();
    match calculator_result(result) {
        Ok(value) => Response::ok(with_trace(
            format!("{{\"ok\":true,{}}}", result_fields(&value)),
            trace,
        )),
        Err(error) => Response::failure(
            EXIT_EVALUATION,
            with_trace(eval_error_json("apply", &error), trace),
        ),
    }
}

/// `run-context` (issue #201): `run` on the FormulaInfo `document` of the request, every formula
/// evaluated once on its own copy of the request's context with its stubbed externals.
pub fn formula_info_context_json(request_text: &str, options: &LoaderOptions) -> Response {
    let (mut request, document) = match read_request(request_text, "document") {
        Ok(read) => read,
        Err(response) => return response,
    };
    let options = &LoaderOptions {
        type_table: request.types.take().or_else(|| options.type_table.clone()),
        ..options.clone()
    };
    match formula_info::load(&document, options) {
        Ok(formulas) => formulas_json(
            &all(&formulas),
            Some((&request.context, &mut request.externals, request.seed)),
        ),
        Err(error) => load_failure(&document, options, error),
    }
}

/// One formula of a document program: the FormulaInfo fields and how to evaluate it.
trait DocumentFormula {
    fn calculator_name(&self) -> Option<&str>;
    fn info_json(&self) -> String;
    /// One evaluation as the Java calculator's `apply` (after [`calculator_result`]).
    fn evaluate(&self, context: &mut Context, host: &mut Host<'_>) -> Result<Value, EvalError>;
}

impl DocumentFormula for LoadedFormula {
    fn calculator_name(&self) -> Option<&str> {
        self.info.calculator_name.as_deref()
    }
    fn info_json(&self) -> String {
        self.info.canonical_json()
    }
    fn evaluate(&self, context: &mut Context, host: &mut Host<'_>) -> Result<Value, EvalError> {
        LoadedFormula::evaluate(self, context, host)
    }
}

/// A formula compiled to Rust by `tinyexpression-aot build-document` (issue #263, stage 2).
/// The generated program holds a table of these; nothing is parsed when it runs.
pub struct NativeFormula {
    pub calculator_name: Option<&'static str>,
    /// [`formula_info::FormulaInfo::canonical_json`] of the formula, computed at build time.
    pub info_json: &'static str,
    /// The generated evaluation (`runtime::codegen`): the raw evaluator result.
    pub eval: fn(&mut Context, &mut Host<'_>) -> Result<Value, EvalError>,
}

impl DocumentFormula for NativeFormula {
    fn calculator_name(&self) -> Option<&str> {
        self.calculator_name
    }
    fn info_json(&self) -> String {
        self.info_json.to_owned()
    }
    fn evaluate(&self, context: &mut Context, host: &mut Host<'_>) -> Result<Value, EvalError> {
        calculator_result((self.eval)(context, host))
    }
}

/// A FormulaInfo document loaded once and evaluated per request with the typed-AST evaluator
/// (issue #263, stage 1). The program `tinyexpression-aot build-document` builds answers the
/// same requests with generated code instead ([`run_native_document_program`]).
///
/// Every request is a `run-context` request without `document` (a `document`, when given, must
/// equal the document exactly) and evaluates every formula of the document, as `run-context`
/// does. `"calculators":[names]` restricts the evaluation to the formulas whose
/// `calculatorName` is listed, in document order; a name the document does not define is a
/// request error.
pub struct DocumentProgram {
    document: String,
    formulas: Vec<LoadedFormula>,
}

impl DocumentProgram {
    /// Loads the document as `load` does; the error is the `load` failure response.
    pub fn load(document: &str, options: &LoaderOptions) -> Result<Self, Response> {
        match formula_info::load(document, options) {
            Ok(formulas) => Ok(Self {
                document: document.to_owned(),
                formulas,
            }),
            Err(error) => Err(load_failure(document, options, error)),
        }
    }

    /// The document the program was built from.
    pub fn document(&self) -> &str {
        &self.document
    }

    /// The loaded formulas, in document order.
    pub fn formulas(&self) -> &[LoadedFormula] {
        &self.formulas
    }

    /// The `load` response of the document (fields only, nothing evaluated).
    pub fn describe_json(&self) -> Response {
        formulas_json(&all(&self.formulas), None)
    }

    /// Evaluates one request (see the type documentation). The response has the shape of the
    /// `run-context` response.
    pub fn evaluate_request(&self, request_text: &str) -> Response {
        document_request(&self.document, &all(&self.formulas), request_text)
    }
}

fn document_request(
    document: &str,
    formulas: &[&dyn DocumentFormula],
    request_text: &str,
) -> Response {
    let usage = |message: String| Response::error(EXIT_USAGE, "request", &message);
    let json = match request::parse_json(request_text) {
        Ok(json) => json,
        Err(e) => return usage(format!("invalid JSON: {e}")),
    };
    if json.get("document").is_some() && json.str_field("document") != Some(document) {
        return Response::error(
            EXIT_MAPPING,
            "link",
            "request document differs from the document the program was built from",
        );
    }
    let selected: Vec<&dyn DocumentFormula> = match json.get("calculators") {
        None | Some(request::Json::Null) => formulas.to_vec(),
        Some(request::Json::Arr(names)) => {
            let mut wanted = Vec::with_capacity(names.len());
            for name in names {
                let request::Json::Str(name) = name else {
                    return usage("calculators must be an array of strings".to_owned());
                };
                if !formulas
                    .iter()
                    .any(|f| f.calculator_name() == Some(name.as_str()))
                {
                    return usage(format!("unknown calculator {name:?}"));
                }
                wanted.push(name.as_str());
            }
            formulas
                .iter()
                .copied()
                .filter(|f| {
                    f.calculator_name()
                        .is_some_and(|name| wanted.contains(&name))
                })
                .collect()
        }
        Some(_) => return usage("calculators must be an array of strings".to_owned()),
    };
    let mut request = match request::read_request(&json) {
        Ok(request) => request,
        Err(e) => return usage(e),
    };
    formulas_json(
        &selected,
        Some((&request.context, &mut request.externals, request.seed)),
    )
}

/// The `main` of a stage-1 document program (typed-AST evaluator, see [`DocumentProgram`]).
/// Arguments and input as [`run_native_document_program`]. The document is loaded once, before
/// any input is read; a document that does not load prints the `load` failure.
pub fn run_document_program(
    document: &str,
    options: &LoaderOptions,
    arguments: &[String],
    input: &mut dyn std::io::BufRead,
    output: &mut dyn std::io::Write,
) -> u8 {
    let Some(mode) = mode(arguments, output) else {
        return EXIT_USAGE;
    };
    let program = match DocumentProgram::load(document, options) {
        Ok(program) => program,
        Err(response) => {
            let _ = writeln!(output, "{}", response.json);
            return response.exit_code;
        }
    };
    serve(
        &program.document,
        &all(&program.formulas),
        mode,
        input,
        output,
    )
}

/// The `main` of a program built by `tinyexpression-aot build-document` (issue #263, stage 2):
/// `formulas` are the generated functions of the document's formulas, in document order, and
/// `document` is the document they were generated from (only compared with a request's
/// `document`; it is never parsed).
///
/// - no argument: one request from `input` (empty input is `{}`), one response line; the exit
///   code is the response's.
/// - `--jsonl`: one request per non-blank input line, one response line each; the exit code is
///   0 when every response succeeded, else the exit code of the first failing one.
/// - `--describe`: the `load` response of the document (fields only); `input` is not read.
///
/// Other arguments are a usage error (exit 2).
pub fn run_native_document_program(
    document: &str,
    formulas: &[NativeFormula],
    arguments: &[String],
    input: &mut dyn std::io::BufRead,
    output: &mut dyn std::io::Write,
) -> u8 {
    let Some(mode) = mode(arguments, output) else {
        return EXIT_USAGE;
    };
    let formulas: Vec<&dyn DocumentFormula> =
        formulas.iter().map(|f| f as &dyn DocumentFormula).collect();
    serve(document, &formulas, mode, input, output)
}

#[derive(Clone, Copy)]
enum Mode {
    Single,
    Lines,
    Describe,
}

fn mode(arguments: &[String], output: &mut dyn std::io::Write) -> Option<Mode> {
    match arguments {
        [] => Some(Mode::Single),
        [flag] if flag == "--jsonl" => Some(Mode::Lines),
        [flag] if flag == "--describe" => Some(Mode::Describe),
        _ => {
            let _ = writeln!(
                output,
                "{}",
                Response::error(
                    EXIT_USAGE,
                    "arguments",
                    "usage: program [--jsonl | --describe] < request.json"
                )
                .json
            );
            None
        }
    }
}

fn serve(
    document: &str,
    formulas: &[&dyn DocumentFormula],
    mode: Mode,
    input: &mut dyn std::io::BufRead,
    output: &mut dyn std::io::Write,
) -> u8 {
    let io_error = |output: &mut dyn std::io::Write, error: std::io::Error| {
        let _ = writeln!(
            output,
            "{}",
            Response::error(EXIT_IO, "io", &error.to_string()).json
        );
        EXIT_IO
    };
    match mode {
        Mode::Describe => {
            let response = formulas_json(formulas, None);
            if let Err(error) = writeln!(output, "{}", response.json) {
                return io_error(output, error);
            }
            response.exit_code
        }
        Mode::Lines => {
            let mut exit_code = EXIT_SUCCESS;
            let mut line = String::new();
            loop {
                line.clear();
                match input.read_line(&mut line) {
                    Ok(0) => break,
                    Ok(_) => {}
                    Err(error) => return io_error(output, error),
                }
                if line.trim().is_empty() {
                    continue;
                }
                let response = document_request(document, formulas, &line);
                if let Err(error) = writeln!(output, "{}", response.json) {
                    return io_error(output, error);
                }
                if exit_code == EXIT_SUCCESS {
                    exit_code = response.exit_code;
                }
            }
            if let Err(error) = output.flush() {
                return io_error(output, error);
            }
            exit_code
        }
        Mode::Single => {
            let mut text = String::new();
            if let Err(error) = input.read_to_string(&mut text) {
                return io_error(output, error);
            }
            if text.trim().is_empty() {
                text = "{}".to_owned();
            }
            let response = document_request(document, formulas, &text);
            if let Err(error) = writeln!(output, "{}", response.json) {
                return io_error(output, error);
            }
            response.exit_code
        }
    }
}

/// `{"ok":false,"stage":"load","error":...,"span":[start,end]}`: `span` (issue #212) is where in
/// the document the error is, in code points (`formula_info_span`); absent when not found.
fn load_failure(source: &str, options: &LoaderOptions, error: LoadError) -> Response {
    let span = formula_info_span::load_error_span(source, options, &error)
        .map(|span| format!(",\"span\":[{},{}]", span.start, span.end))
        .unwrap_or_default();
    Response::failure(
        if matches!(error, LoadError::Syntax(_)) {
            EXIT_PARSE
        } else {
            EXIT_LOAD
        },
        format!(
            "{{\"ok\":false,\"stage\":\"load\",\"error\":{}{span}}}",
            error.canonical_json()
        ),
    )
}
