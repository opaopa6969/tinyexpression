#![allow(dead_code)]
use std::{
    fs,
    io::Write,
    path::{Path, PathBuf},
    process::{Command, Stdio},
    sync::atomic::{AtomicUsize, Ordering},
};

pub struct Temp(pub PathBuf);
impl Temp {
    pub fn new() -> Self {
        static NEXT: AtomicUsize = AtomicUsize::new(0);
        let path = std::env::temp_dir().join(format!(
            "tinyexpression-aot-test-{}-{}-{}",
            std::process::id(),
            std::time::SystemTime::now()
                .duration_since(std::time::UNIX_EPOCH)
                .unwrap()
                .as_nanos(),
            NEXT.fetch_add(1, Ordering::Relaxed)
        ));
        fs::create_dir(&path).unwrap();
        Self(path)
    }
}
impl Drop for Temp {
    fn drop(&mut self) {
        let _ = fs::remove_dir_all(&self.0);
    }
}

pub fn run(binary: &Path, request: &str) -> (bool, serde_json::Value) {
    let (success, text) = run_with(binary, &[], request);
    (
        success,
        serde_json::from_str(&text).unwrap_or_else(|e| panic!("{e}: {text}")),
    )
}

/// Runs a generated program with `arguments`, `input` on stdin and an empty `PATH` (no
/// compiler or other tool can be found), and returns its exit status and stdout.
pub fn run_with(binary: &Path, arguments: &[&str], input: &str) -> (bool, String) {
    let mut child = Command::new(binary)
        .args(arguments)
        .env("PATH", "")
        .stdin(Stdio::piped())
        .stdout(Stdio::piped())
        .spawn()
        .unwrap();
    let mut stdin = child.stdin.take().unwrap();
    let input = input.to_owned();
    // Write from another thread: a large --jsonl input would otherwise fill both pipes.
    let writer = std::thread::spawn(move || stdin.write_all(input.as_bytes()).unwrap());
    let output = child.wait_with_output().unwrap();
    writer.join().unwrap();
    (
        output.status.success(),
        String::from_utf8(output.stdout).unwrap(),
    )
}

/// The Java driver's `{kind, text}` for one formula of a document program's response:
/// `{"value":...}` or `{"error":{"kind":<Java exception>,...}}`.
pub fn outcome(formula: &serde_json::Value) -> (String, String) {
    use tinyexpression_rs::runtime::java;
    if let Some(error) = formula.get("error") {
        return ("error".into(), error["kind"].as_str().unwrap().to_owned());
    }
    let value = &formula["value"];
    let kind = value["kind"].as_str().unwrap();
    let hex = |field: &str| {
        let text = value[field].as_str().unwrap();
        u64::from_str_radix(text.trim_start_matches("0x"), 16).unwrap()
    };
    match kind {
        "number" => (
            "float".into(),
            java::float_to_string(f32::from_bits(hex("f32Bits") as u32)),
        ),
        "double" => (
            "double".into(),
            java::double_to_string(f64::from_bits(hex("f64Bits"))),
        ),
        "int" | "long" | "short" | "byte" => (kind.into(), value["value"].to_string()),
        "boolean" => (kind.into(), value["value"].to_string()),
        "string" => (kind.into(), value["value"].as_str().unwrap().to_owned()),
        "null" => (kind.into(), String::new()),
        "object" => (kind.into(), value["class"].as_str().unwrap().to_owned()),
        other => panic!("unknown value kind {other}: {value}"),
    }
}

/// The generated program reaches the runtime only through the evaluation primitives
/// (`runtime::aot`) and the request loop (`api::NativeFormula`,
/// `api::run_native_document_program`): no parser, no loader, no `Program`, no tree walker or
/// closure compiler. Every runtime path in the generated code starts with `tinyexpression_rs::`
/// (each formula module imports `runtime::aot as rt`); string constants (the document, the
/// FormulaInfo fields) are data and are not looked at.
pub fn assert_generated_only(main_rs: &str) {
    let mut paths = 0;
    let mut rest = main_rs;
    while let Some(at) = rest.find("tinyexpression_rs::") {
        rest = &rest[at + "tinyexpression_rs::".len()..];
        paths += 1;
        assert!(
            rest.starts_with("runtime::aot as rt;")
                || rest.starts_with("api::NativeFormula")
                || rest.starts_with("api::run_native_document_program("),
            "generated main.rs uses tinyexpression_rs::{}",
            &rest[..rest.len().min(40)]
        );
    }
    assert!(paths > 0);
    assert!(!main_rs.contains("extern crate"));
}
