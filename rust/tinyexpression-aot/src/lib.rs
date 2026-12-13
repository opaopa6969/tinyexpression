//! Build-only tools for trusted authors. Never called by parse/check/eval; the editor runs the
//! CLI only when its user enabled `aotCompilerDiagnostics` (issue #265).
//! This is not a sandbox: permitted source can use the permissions of the compiler/runner.
use serde_json::{json, Value};
use sha2::{Digest, Sha256};
use std::{
    fs,
    path::{Path, PathBuf},
    process::{Command, Output},
};
use tinyexpression_rs::{
    code_blocks::{self, CodeBlock, Target},
    formula_info::{self, LoadedFormula, LoaderOptions},
    formula_info_span,
    runtime::{bindings::BINDING_ABI, codegen},
};

/// The Java body parser ubnfc generates from `grammar/java-body.ubnf` (issue #264), vendored by
/// `rust/scripts/regenerate-ubnfc.sh` and verified byte for byte, not linted.
#[doc(hidden)]
pub mod generated {
    #[rustfmt::skip]
    #[allow(clippy::all)]
    #[path = "java_body/mod.rs"]
    pub mod java_body;
}
pub mod translate;

pub const FORMAT: &str = "tinyexpression-rust-aot-v1";
/// The manifest format of a FormulaInfo document program (issue #263).
pub const DOCUMENT_FORMAT: &str = "tinyexpression-formula-info-aot-v1";

#[derive(Debug)]
pub struct BuildError {
    pub diagnostics: Vec<Value>,
}
impl std::fmt::Display for BuildError {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        write!(f, "{}", self.json())
    }
}
impl std::error::Error for BuildError {}
impl BuildError {
    pub fn json(&self) -> Value {
        json!({"ok":false,"stage":"build","diagnostics":self.diagnostics})
    }
    fn one(code: &str, origin: &str, message: impl ToString) -> Self {
        Self {
            diagnostics: vec![json!({"code":code,"origin":origin,"message":message.to_string()})],
        }
    }
}
impl From<std::io::Error> for BuildError {
    fn from(error: std::io::Error) -> Self {
        Self::one("CB103", "io", error)
    }
}

#[derive(Clone, Debug)]
pub struct BuildOptions {
    /// Trusts the Rust code blocks of a source build (`build --allow-rust-code`).
    pub allow_rust_code: bool,
    /// Permits a FormulaInfo document build to run the compiler
    /// (`build-document --allow-compiler`). Checking a document never needs it.
    pub allow_compiler: bool,
    pub rustc: PathBuf,
    pub target: Option<String>,
    pub opt_level: u8,
    /// A directory that keeps the compiled runtime rlib between builds of different processes
    /// (`--runtime-cache DIR`, issue #265: the editor checks Rust bodies on every save). An
    /// entry is named by the runtime key (runtime sources, rustc, target, options) and reused
    /// only when its recorded SHA-256 matches; otherwise the runtime is compiled again and the
    /// entry replaced. Formula programs are never cached. `None` keeps the cache in memory.
    pub runtime_cache: Option<PathBuf>,
    /// Translates the ```` ```java:Class ```` blocks of a source build to Rust and compiles them
    /// with the Rust blocks (`build --translate-java`, issue #264). Only the range of
    /// [`translate`] is translated; anything else is refused with a `TJ` diagnostic at its
    /// position in the Java body. Needs [`BuildOptions::allow_rust_code`] as Rust blocks do.
    pub translate_java: bool,
}
impl Default for BuildOptions {
    fn default() -> Self {
        Self {
            allow_rust_code: false,
            allow_compiler: false,
            rustc: "rustc".into(),
            target: None,
            opt_level: 1,
            runtime_cache: None,
            translate_java: false,
        }
    }
}
#[derive(Debug)]
pub struct Artifact {
    pub directory: PathBuf,
    pub binary: PathBuf,
    pub build_id: String,
}
impl Artifact {
    pub fn json(&self) -> Value {
        json!({"ok":true,"binary":self.binary,"manifest":self.directory.join("artifact.json"),"buildId":self.build_id})
    }
}

struct RuntimeCache {
    key: String,
    path: PathBuf,
    hash: String,
}
/// Reuses only a verified runtime rlib within this builder instance. Formula
/// binaries are always rebuilt; there is no shared/persistent executable cache.
pub struct Builder {
    pub options: BuildOptions,
    runtime: Option<RuntimeCache>,
}
impl Builder {
    pub fn new(options: BuildOptions) -> Self {
        Self {
            options,
            runtime: None,
        }
    }

    pub fn build(&mut self, source: &str, destination: &Path) -> Result<Artifact, BuildError> {
        let blocks =
            code_blocks::parse(source).map_err(|e| BuildError::one("CB100", "parser", e))?;
        let mut errors =
            code_blocks::preflight(&blocks, Target::Rust, self.options.allow_rust_code);
        if self.options.translate_java {
            // A Java block is compiled from its translation (the runtime links it the same way).
            errors.retain(|e| {
                e.code != "CB003"
                    || !blocks
                        .iter()
                        .any(|b| b.name_span == e.span && b.scheme.eq_ignore_ascii_case("java"))
            });
        }
        if !errors.is_empty() {
            return Err(BuildError { diagnostics: errors.iter().map(|e| json!({
                "code":e.code,"origin":"preflight","message":e.to_string(),"span":[e.span.start,e.span.end]
            })).collect() });
        }
        let mut translations = vec![];
        let mut diagnostics = vec![];
        for block in &blocks {
            if !block.scheme.eq_ignore_ascii_case("java") {
                translations.push(None);
                continue;
            }
            match translate::translate(&block.identifier, &block.body) {
                Ok(t) => translations.push(Some(t)),
                Err(errors) => {
                    translations.push(None);
                    diagnostics.extend(errors.into_iter().map(|d| {
                        json!({"code":d.code,"origin":"translator","message":d.message,
                            "span":[block.body_span.start + d.span[0], block.body_span.start + d.span[1]]})
                    }));
                }
            }
        }
        if !diagnostics.is_empty() {
            return Err(BuildError { diagnostics });
        }
        if !self.options.allow_rust_code {
            return Err(BuildError::one(
                "CB004",
                "preflight",
                "AOT build requires explicit host permission",
            ));
        }
        self.emit(
            Input::Source {
                source,
                blocks,
                translations,
            },
            destination,
        )
    }

    /// Builds a FormulaInfo document (every formula and its `dependsOn`) into one program
    /// (issue #263). [`check_document`] runs first, without the compiler, and translates every
    /// formula to Rust (`tinyexpression_rs::runtime::codegen`); the compiler runs only with
    /// [`BuildOptions::allow_compiler`]. The program answers `run-context` requests with the
    /// generated code (`tinyexpression_rs::api::run_native_document_program`): it does not
    /// parse formulas or evaluate an AST.
    pub fn build_document(
        &mut self,
        document: &str,
        options: &LoaderOptions,
        destination: &Path,
    ) -> Result<Artifact, BuildError> {
        let plan = check_document(document, options)?;
        if !self.options.allow_compiler {
            return Err(BuildError::one(
                "FI003",
                "permission",
                "document build requires explicit permission to run the compiler (--allow-compiler)",
            ));
        }
        self.emit(
            Input::Document {
                document,
                options: Some(options),
                plan,
            },
            destination,
        )
    }

    /// Builds already loaded formulas into one program, as [`Builder::build_document`] builds a
    /// document's (the same generated code, request loop and checks after loading: `dependsOn`
    /// cycles and the code-generation range). For formulas a FormulaInfo value cannot hold
    /// verbatim; the program has no document (a request's `document` never matches) and the
    /// diagnostics have no document span.
    pub fn build_formulas(
        &mut self,
        formulas: &[LoadedFormula],
        destination: &Path,
    ) -> Result<Artifact, BuildError> {
        let plan = plan_formulas("", formulas)?;
        if !self.options.allow_compiler {
            return Err(BuildError::one(
                "FI003",
                "permission",
                "document build requires explicit permission to run the compiler (--allow-compiler)",
            ));
        }
        self.emit(
            Input::Document {
                document: "",
                options: None,
                plan,
            },
            destination,
        )
    }

    fn emit(&mut self, input: Input<'_>, destination: &Path) -> Result<Artifact, BuildError> {
        if self.options.opt_level > 3 {
            return Err(BuildError::one(
                "CB104",
                "options",
                "opt level must be 0..3",
            ));
        }
        // No compiler or filesystem mutation before permission/preflight succeeds.
        // rustc runs in the output directory later. Preserve a caller-relative
        // executable path without canonicalizing rustup's name-sensitive symlink.
        if self.options.rustc.is_relative() && self.options.rustc.components().count() > 1 {
            self.options.rustc = std::env::current_dir()?.join(&self.options.rustc);
        }
        let version = Command::new(&self.options.rustc)
            .arg("-vV")
            .output()
            .map_err(|e| BuildError::one("CB102", "toolchain", e))?;
        if !version.status.success() {
            return Err(BuildError::one(
                "CB102",
                "toolchain",
                String::from_utf8_lossy(&version.stderr),
            ));
        }
        let version = String::from_utf8_lossy(&version.stdout).into_owned();
        let target = self
            .options
            .target
            .clone()
            .or_else(|| {
                version
                    .lines()
                    .find_map(|l| l.strip_prefix("host: ").map(str::to_owned))
            })
            .ok_or_else(|| {
                BuildError::one("CB102", "toolchain", "rustc did not report its host target")
            })?;
        let inventory: Vec<_> = tinyexpression_rs::runtime_bundle::FILES
            .iter()
            .map(|(path, body)| json!({"path":path,"sha256":digest(body.as_bytes())}))
            .collect();
        let runtime_id = digest(json!(inventory).to_string().as_bytes());
        let runtime_key = digest(
            json!([
                runtime_id,
                version,
                target,
                self.options.opt_level,
                "rlib",
                "edition2021"
            ])
            .to_string()
            .as_bytes(),
        );
        let mut manifest = match &input {
            Input::Source {
                source,
                blocks,
                translations,
            } => json!({
                "format":FORMAT,"bindingAbi":BINDING_ABI,"status":"building",
                "sourceSha256":digest(source.as_bytes()),
                // Issue #264: which Java blocks were compiled from their Rust translation.
                "translatedJava":blocks.iter().zip(translations)
                    .filter(|(_, t)| t.is_some()).map(|(b, _)| b.identifier.as_str())
                    .collect::<Vec<_>>(),
                "translatorSourceSha256":digest(include_str!("translate.rs").as_bytes()),
            }),
            Input::Document {
                document,
                options,
                plan,
            } => json!({
                "format":DOCUMENT_FORMAT,"status":"building",
                "documentSha256":digest(document.as_bytes()),
                "loaderOptions":options.map(loader_options_json),
                "formulas":plan.formulas,"executionOrder":plan.order,
                // Stage 2 of #263: every formula is generated Rust code. The program has no
                // formula parser and no AST evaluator path, and nothing falls back to one.
                "evaluation":"generated-rust",
            }),
        };
        for (key, value) in [
            ("runtimeSha256", json!(runtime_id)),
            ("runtimeVersion", json!(tinyexpression_rs::api::VERSION)),
            ("ubnfcCommit", json!(tinyexpression_rs::api::UBNFC_COMMIT)),
            (
                "grammarSha256",
                json!(tinyexpression_rs::api::GRAMMAR_SHA256),
            ),
            ("builderVersion", json!(env!("CARGO_PKG_VERSION"))),
            (
                "builderSourceSha256",
                json!(digest(include_str!("lib.rs").as_bytes())),
            ),
            ("rustc", json!(version)),
            ("target", json!(target)),
            ("optLevel", json!(self.options.opt_level)),
            ("runtimeDependencies", json!([])),
            ("runtimeFiles", json!(inventory)),
            (
                "builderDependencies",
                json!({"sha2":"0.10.9","serde_json":"1.0.151"}),
            ),
            (
                "builderLockSha256",
                json!(digest(include_bytes!(concat!(
                    env!("OUT_DIR"),
                    "/builder.lock"
                )))),
            ),
        ] {
            manifest[key] = value;
        }
        let build_id = digest(manifest.to_string().as_bytes());
        manifest["buildId"] = json!(build_id);
        // Exact fresh destination, never overwrite/clean a caller's existing directory.
        fs::create_dir(destination)?;
        let out = fs::canonicalize(destination)?;
        match &input {
            Input::Source { source, .. } => fs::write(out.join("source.tiny"), source)?,
            Input::Document { document, .. } => fs::write(out.join("document.fi"), document)?,
        }
        fs::write(
            out.join("builder.lock"),
            include_bytes!(concat!(env!("OUT_DIR"), "/builder.lock")),
        )?;
        fs::write(out.join("building.json"), manifest.to_string())?;
        let result = self.compile(&input, &out, &target, &runtime_key, &mut manifest);
        match result {
            Ok(binary) => {
                manifest["status"] = json!("complete");
                manifest["binarySha256"] = json!(digest(&fs::read(&binary)?));
                fs::write(out.join("artifact.json"), manifest.to_string())?;
                Ok(Artifact {
                    directory: out,
                    binary,
                    build_id,
                })
            }
            Err(error) => {
                // Preserve failed-build evidence, but never write the success manifest.
                let _ = fs::write(out.join("failure.json"), error.json().to_string());
                Err(error)
            }
        }
    }

    fn rustc(&self, out: &Path, target: &str) -> Command {
        let mut c = Command::new(&self.options.rustc);
        c.current_dir(out)
            .args([
                "--edition=2021",
                "--error-format=json",
                "--target",
                target,
                "-C",
            ])
            .arg(format!("opt-level={}", self.options.opt_level))
            .env("CARGO_PKG_VERSION", tinyexpression_rs::api::VERSION);
        c
    }

    fn compile(
        &mut self,
        input: &Input<'_>,
        out: &Path,
        target: &str,
        runtime_key: &str,
        manifest: &mut Value,
    ) -> Result<PathBuf, BuildError> {
        let (no_blocks, no_translations) = (Vec::new(), Vec::new());
        let (blocks, translations) = match input {
            Input::Source {
                blocks,
                translations,
                ..
            } => (blocks, translations),
            Input::Document { .. } => (&no_blocks, &no_translations),
        };
        for (path, body) in tinyexpression_rs::runtime_bundle::FILES {
            let path = out.join("runtime").join(path);
            fs::create_dir_all(path.parent().unwrap())?;
            fs::write(path, body)?;
        }
        let rlib = out.join("libtinyexpression_rs.rlib");
        let cached = self
            .runtime
            .as_ref()
            .filter(|r| r.key == runtime_key)
            .filter(|r| fs::read(&r.path).is_ok_and(|b| digest(&b) == r.hash));
        let stored = self
            .options
            .runtime_cache
            .as_deref()
            .map(|dir| stored_runtime(dir, runtime_key));
        if let Some(cache) = cached {
            fs::copy(&cache.path, &rlib)?;
            manifest["runtimeCacheHit"] = json!(true);
        } else if let Some(hash) = stored.as_ref().and_then(|s| s.read_into(&rlib)) {
            self.runtime = Some(RuntimeCache {
                key: runtime_key.into(),
                hash,
                path: rlib.clone(),
            });
            manifest["runtimeCacheHit"] = json!(true);
        } else {
            let output = self
                .rustc(out, target)
                .args([
                    "--crate-name",
                    "tinyexpression_rs",
                    "--crate-type=rlib",
                    "runtime/src/lib.rs",
                    "-o",
                    "libtinyexpression_rs.rlib",
                ])
                .output()
                .map_err(|e| BuildError::one("CB102", "toolchain", e))?;
            compiler_result(output, blocks, translations, &[])?;
            let bytes = fs::read(&rlib)?;
            if let Some(stored) = &stored {
                stored.write(&bytes)?;
            }
            self.runtime = Some(RuntimeCache {
                key: runtime_key.into(),
                hash: digest(&bytes),
                path: rlib.clone(),
            });
            manifest["runtimeCacheHit"] = json!(false);
        }
        let (generated, wrapper_spans) = match input {
            Input::Source {
                source,
                blocks,
                translations,
            } => {
                fs::create_dir(out.join("blocks"))?;
                source_main(source, blocks, translations, out)?
            }
            Input::Document { document, plan, .. } => (document_main(document, plan), vec![]),
        };
        fs::write(out.join("main.rs"), generated)?;
        let output = self
            .rustc(out, target)
            .args([
                "--crate-name",
                "tinyexpression_program",
                "main.rs",
                "--extern",
                "tinyexpression_rs=libtinyexpression_rs.rlib",
                "-o",
                "program.building",
            ])
            .output()
            .map_err(|e| BuildError::one("CB102", "toolchain", e))?;
        compiler_result(output, blocks, translations, &wrapper_spans)?;
        let binary = out.join(if target.contains("windows") {
            "program.exe"
        } else {
            "program"
        });
        fs::rename(out.join("program.building"), &binary)?;
        Ok(binary)
    }
}

/// One entry of [`BuildOptions::runtime_cache`]: `<key>.rlib` and its `<key>.sha256`.
struct StoredRuntime {
    rlib: PathBuf,
    sha256: PathBuf,
}

fn stored_runtime(dir: &Path, key: &str) -> StoredRuntime {
    StoredRuntime {
        rlib: dir.join(format!("{key}.rlib")),
        sha256: dir.join(format!("{key}.sha256")),
    }
}

impl StoredRuntime {
    /// Copies the entry to `destination` when it is complete and its hash matches.
    fn read_into(&self, destination: &Path) -> Option<String> {
        let expected = fs::read_to_string(&self.sha256).ok()?;
        let bytes = fs::read(&self.rlib).ok()?;
        let hash = digest(&bytes);
        if hash != expected.trim() {
            return None;
        }
        fs::write(destination, &bytes).ok()?;
        Some(hash)
    }

    /// Replaces the entry. Each file is written under a unique name and renamed, and the hash
    /// last, so a reader sees either no entry or a complete one (a mismatch is rebuilt).
    fn write(&self, bytes: &[u8]) -> std::io::Result<()> {
        if let Some(dir) = self.rlib.parent() {
            fs::create_dir_all(dir)?;
        }
        // Unique per process and per write: builders of one process may write concurrently.
        static NEXT: std::sync::atomic::AtomicUsize = std::sync::atomic::AtomicUsize::new(0);
        let unique = format!(
            ".{}-{}.tmp",
            std::process::id(),
            NEXT.fetch_add(1, std::sync::atomic::Ordering::Relaxed)
        );
        for (path, body) in [
            (&self.rlib, bytes.to_vec()),
            (&self.sha256, digest(bytes).into_bytes()),
        ] {
            let mut temporary = path.as_os_str().to_owned();
            temporary.push(&unique);
            fs::write(&temporary, body)?;
            fs::rename(&temporary, path)?;
        }
        Ok(())
    }
}

enum Input<'a> {
    Source {
        source: &'a str,
        blocks: Vec<CodeBlock>,
        /// The Rust translation of each Java block (issue #264), `None` for a Rust block.
        translations: Vec<Option<translate::Translation>>,
    },
    Document {
        document: &'a str,
        /// `None` for [`Builder::build_formulas`].
        options: Option<&'a LoaderOptions>,
        plan: DocumentPlan,
    },
}

type WrapperSpans = Vec<(usize, usize, tinyexpression_rs::Span)>;

/// The `main.rs` of a source build: the Rust bodies (and the translations of the Java bodies) as
/// modules, linked to the exact source.
fn source_main(
    source: &str,
    blocks: &[CodeBlock],
    translations: &[Option<translate::Translation>],
    out: &Path,
) -> Result<(String, WrapperSpans), BuildError> {
    let mut generated =
        String::from("use tinyexpression_rs::runtime::bindings::{LinkedCode,CompiledBlock};\n");
    for (i, block) in blocks.iter().enumerate() {
        let module = match translations.get(i) {
            Some(Some(translation)) => &translation.rust,
            _ => &block.body,
        };
        fs::write(out.join(format!("blocks/block_{i}.rs")), module)?;
        generated.push_str(&format!("#[path=\"blocks/block_{i}.rs\"] mod block_{i};\n"));
    }
    generated.push_str(&format!(
        "const SOURCE: &str = {source:?};\nfn main() {{\nlet declarations = [\n"
    ));
    let mut wrapper_spans = vec![];
    for (i, block) in blocks.iter().enumerate() {
        let start = generated.len();
        generated.push_str(&format!(
            "CompiledBlock {{ identifier: {:?}, body: {:?}, register: block_{i}::register }},\n",
            block.identifier, block.body
        ));
        wrapper_spans.push((start, generated.len(), block.name_span));
    }
    generated.push_str("] ;\nlet mut linked = match LinkedCode::new(SOURCE, &declarations) {\nOk(v)=>v, Err(e)=>{println!(\"{}\", e.canonical_json());std::process::exit(4)}};\n");
    generated.push_str("use std::io::Read;\nlet mut input=String::new();\nif let Err(e)=std::io::stdin().read_to_string(&mut input){eprintln!(\"{e}\");std::process::exit(6)}\nif input.trim().is_empty(){input=\"{}\".into();}\nlet response=linked.evaluate_request(&input);\nprintln!(\"{}\",response.json);\nstd::process::exit(i32::from(response.exit_code));\n}\n");
    Ok((generated, wrapper_spans))
}

/// The `main.rs` of a document build (issue #263, stage 2): one module of generated code per
/// formula (`tinyexpression_rs::runtime::codegen`), a table of them with the FormulaInfo fields
/// computed at build time, and `tinyexpression_rs::api::run_native_document_program` as `main`.
/// The document itself is a string constant, only compared with a request's `document`.
fn document_main(document: &str, plan: &DocumentPlan) -> String {
    let mut main = String::new();
    for (index, module) in plan.modules.iter().enumerate() {
        main.push_str(&format!("mod f{index} {{\n{module}}}\n"));
    }
    main.push_str(&format!(
        "const DOCUMENT: &str = {document:?};\nstatic FORMULAS: &[tinyexpression_rs::api::NativeFormula] = &[\n"
    ));
    for (index, (name, info)) in plan.infos.iter().enumerate() {
        let name = match name {
            Some(name) => format!("Some({name:?})"),
            None => "None".to_owned(),
        };
        main.push_str(&format!(
            "tinyexpression_rs::api::NativeFormula {{ calculator_name: {name}, info_json: {info:?}, eval: f{index}::eval }},\n"
        ));
    }
    main.push_str(concat!(
        "];\nfn main() -> std::process::ExitCode {\n",
        "let arguments: Vec<String> = std::env::args().skip(1).collect();\n",
        "let stdin = std::io::stdin();\nlet stdout = std::io::stdout();\n",
        "let code = tinyexpression_rs::api::run_native_document_program(DOCUMENT, FORMULAS, ",
        "&arguments, &mut stdin.lock(), &mut stdout.lock());\n",
        "std::process::ExitCode::from(code)\n}\n"
    ));
    main
}

fn loader_options_json(options: &LoaderOptions) -> Value {
    json!({
        "multiTenancyAttribute":options.multi_tenancy_attribute,
        "additionalAttributes":options.additional_attributes,
        "nameAttribute":options.name_attribute,
        "defaultBackend":options.default_backend.name(),
    })
}

/// What [`check_document`] accepted: the formulas (for the manifest) and an execution order in
/// which every formula comes after the formulas it `dependsOn`.
#[derive(Clone, Debug)]
pub struct DocumentPlan {
    pub formulas: Vec<Value>,
    pub order: Vec<usize>,
    /// The generated Rust module of every formula, in document order.
    pub modules: Vec<String>,
    /// `calculatorName` and the FormulaInfo fields as JSON, in document order.
    pub infos: Vec<(Option<String>, String)>,
}

/// Checks a FormulaInfo document for a document build, without the compiler, the file system
/// or any process (issue #263). Rejected with a diagnostic that carries the document span
/// (code points) where it can be located:
///
/// - `FI001`: the document does not load (`tinyexpression_rs::formula_info::load`: syntax, the
///   loader errors, and every formula that cannot be built, e.g. a parse error). `kind` and
///   `javaException` are those of the `load` failure.
/// - `FI002`: the `dependsOn` references form a cycle (including a formula that depends on
///   itself), so no execution order exists. Java loads such a document; the builder rejects it.
///
/// - `FI004`: a formula outside the range the code generator translates
///   (`docs/formula-info-aot.md`). The `span` points into the formula's value.
///
/// An unknown `dependsOn` name is a load error (`FI001`, `unknown_depends_on`).
pub fn check_document(document: &str, options: &LoaderOptions) -> Result<DocumentPlan, BuildError> {
    let formulas = formula_info::load(document, options).map_err(|error| {
        let mut diagnostic = json!({
            "code":"FI001","origin":"load","kind":error.kind(),
            "javaException":error.java_exception(),"message":error.to_string(),
        });
        if let Some(span) = formula_info_span::load_error_span(document, options, &error) {
            diagnostic["span"] = json!([span.start, span.end]);
        }
        BuildError {
            diagnostics: vec![diagnostic],
        }
    })?;
    plan_formulas(document, &formulas)
}

/// The checks after loading: `dependsOn` cycles (`FI002`) and code generation (`FI004`).
fn plan_formulas(document: &str, formulas: &[LoadedFormula]) -> Result<DocumentPlan, BuildError> {
    let order = execution_order(document, formulas)?;
    let mut modules = Vec::with_capacity(formulas.len());
    for formula in formulas {
        let module = codegen::generate(&formula.program).map_err(|unsupported| {
            let span = formula_span(document, formula, unsupported.span);
            BuildError {
                diagnostics: vec![json!({
                    "code":"FI004","origin":"codegen",
                    "message":format!("{}: {}", display_name(formula), unsupported.message),
                    "span":[span.start, span.end],
                })],
            }
        })?;
        modules.push(module);
    }
    Ok(DocumentPlan {
        modules,
        infos: formulas
            .iter()
            .map(|f| (f.info.calculator_name.clone(), f.info.canonical_json()))
            .collect(),
        formulas: formulas
            .iter()
            .map(|f| {
                json!({
                    "calculatorName":f.info.calculator_name,"name":f.info.name,
                    "dependsOn":f.info.depends_on,"resultType":f.info.result_type,
                    "numberType":f.info.number_type,
                    "executionBackend":f.info.execution_backend.name(),
                    "hash":f.info.hash,"formulaSpan":[f.info.formula_span.start,f.info.formula_span.end],
                })
            })
            .collect(),
        order,
    })
}

/// A span of the formula source, in the document: exact when the formula text is one
/// contiguous piece of its value, else the whole value.
fn formula_span(
    document: &str,
    formula: &LoadedFormula,
    span: tinyexpression_rs::Span,
) -> tinyexpression_rs::Span {
    if document.is_empty() {
        // build_formulas: no document, the span is the formula's own.
        return span;
    }
    let value = formula.info.formula_span;
    let raw: String = document
        .chars()
        .skip(value.start)
        .take(value.end.saturating_sub(value.start))
        .collect();
    match raw.find(&formula.info.formula_text) {
        Some(byte) => {
            let offset = value.start + raw[..byte].chars().count();
            tinyexpression_rs::Span {
                start: offset + span.start,
                end: offset + span.end,
            }
        }
        None => value,
    }
}

/// The names of `dependsOn`, as the loader wires them (`String.split(",")`, blank names
/// skipped, the name itself compared unstripped).
fn depends_on_names(formula: &LoadedFormula) -> Vec<&str> {
    let Some(value) = formula.info.depends_on.as_deref() else {
        return vec![];
    };
    let mut parts: Vec<&str> = value.split(',').collect();
    while parts.last() == Some(&"") {
        parts.pop();
    }
    parts
        .into_iter()
        .filter(|name| !name.trim().is_empty())
        .collect()
}

/// Depth-first, in document order: dependencies first. A reference to a formula still on the
/// path closes a cycle.
fn execution_order(document: &str, formulas: &[LoadedFormula]) -> Result<Vec<usize>, BuildError> {
    #[derive(Clone, Copy, PartialEq)]
    enum Mark {
        New,
        Active,
        Done,
    }
    let edges: Vec<Vec<(usize, &str)>> = formulas
        .iter()
        .map(|formula| {
            let mut targets = vec![];
            for name in depends_on_names(formula) {
                for (index, other) in formulas.iter().enumerate() {
                    if other.info.calculator_name.as_deref() == Some(name) {
                        targets.push((index, name));
                    }
                }
            }
            targets
        })
        .collect();
    let mut marks = vec![Mark::New; formulas.len()];
    let mut order = Vec::with_capacity(formulas.len());
    for root in 0..formulas.len() {
        if marks[root] != Mark::New {
            continue;
        }
        // (node, next edge) frames; `path` mirrors the active nodes.
        let mut stack = vec![(root, 0usize)];
        marks[root] = Mark::Active;
        while let Some(&mut (node, ref mut next)) = stack.last_mut() {
            if let Some(&(target, name)) = edges[node].get(*next) {
                *next += 1;
                match marks[target] {
                    Mark::Done => {}
                    Mark::New => {
                        marks[target] = Mark::Active;
                        stack.push((target, 0));
                    }
                    Mark::Active => {
                        let start = stack.iter().position(|(n, _)| *n == target).unwrap();
                        let mut cycle: Vec<String> = stack[start..]
                            .iter()
                            .map(|(n, _)| display_name(&formulas[*n]))
                            .collect();
                        cycle.push(display_name(&formulas[target]));
                        let mut diagnostic = json!({
                            "code":"FI002","origin":"dependsOn",
                            "message":format!("dependsOn cycle: {}", cycle.join(" -> ")),
                            "cycle":cycle,
                        });
                        if let Some(span) =
                            formula_info_span::depends_on_reference_span(document, node, name)
                        {
                            diagnostic["span"] = json!([span.start, span.end]);
                        }
                        return Err(BuildError {
                            diagnostics: vec![diagnostic],
                        });
                    }
                }
            } else {
                marks[node] = Mark::Done;
                order.push(node);
                stack.pop();
            }
        }
    }
    Ok(order)
}

fn display_name(formula: &LoadedFormula) -> String {
    formula
        .info
        .calculator_name
        .clone()
        .unwrap_or_else(|| "null".to_owned())
}

fn digest(bytes: &[u8]) -> String {
    format!("{:x}", Sha256::digest(bytes))
}

fn compiler_result(
    output: Output,
    blocks: &[CodeBlock],
    translations: &[Option<translate::Translation>],
    wrappers: &[(usize, usize, tinyexpression_rs::Span)],
) -> Result<(), BuildError> {
    if output.status.success() {
        return Ok(());
    }
    let mut diagnostics = vec![];
    for line in String::from_utf8_lossy(&output.stderr).lines() {
        let Ok(error) = serde_json::from_str::<Value>(line) else {
            continue;
        };
        if error["level"] != "error" {
            continue;
        }
        let mut locations = vec![];
        if let Some(spans) = error["spans"].as_array() {
            for span in spans {
                let file = span["file_name"].as_str().unwrap_or("").replace('\\', "/");
                let start = span["byte_start"].as_u64().unwrap_or(0) as usize;
                let end = span["byte_end"].as_u64().unwrap_or(0) as usize;
                let mut location =
                    json!({"file":file,"byteSpan":[start,end],"primary":span["is_primary"]});
                let block_index = file
                    .strip_prefix("blocks/block_")
                    .and_then(|s| s.strip_suffix(".rs"))
                    .and_then(|s| s.parse::<usize>().ok());
                let translation = block_index.and_then(|i| translations.get(i)?.as_ref());
                if let (Some(b), Some(t)) = (block_index.and_then(|i| blocks.get(i)), translation) {
                    // Issue #264: the translated code maps to the Java node it came from.
                    location["origin"] = json!("source");
                    location["translatedFrom"] = json!("java");
                    let span =
                        t.java_span(start, end)
                            .map_or(b.name_span, |s| tinyexpression_rs::Span {
                                start: b.body_span.start + s[0],
                                end: b.body_span.start + s[1],
                            });
                    location["span"] = json!([span.start, span.end]);
                } else if let Some(b) = block_index.and_then(|i| blocks.get(i)) {
                    if let (Some(before), Some(through)) = (b.body.get(..start), b.body.get(..end))
                    {
                        location["origin"] = json!("source");
                        location["span"] = json!([
                            b.body_span.start + before.chars().count(),
                            b.body_span.start + through.chars().count()
                        ]);
                    }
                } else if file == "main.rs" {
                    location["origin"] = json!("wrapper");
                    if let Some((_, _, name)) =
                        wrappers.iter().find(|(a, b, _)| *a <= start && end <= *b)
                    {
                        location["span"] = json!([name.start, name.end]);
                    }
                } else {
                    location["origin"] = json!("runtime");
                }
                locations.push(location);
            }
        }
        diagnostics.push(json!({"code":"CB101","origin":"compiler","message":error["message"],"compilerCode":error["code"],"locations":locations}));
    }
    if diagnostics.is_empty() {
        return Err(BuildError::one(
            "CB101",
            "compiler",
            String::from_utf8_lossy(&output.stderr),
        ));
    }
    Err(BuildError { diagnostics })
}
