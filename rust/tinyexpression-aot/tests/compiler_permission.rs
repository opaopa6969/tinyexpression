//! The compiler runs only in an explicitly permitted build (issue #263).
//!
//! `PATH` holds only recording stand-ins for `rustc`, `cargo`, `cc` and friends: each appends
//! its name and arguments to a log and fails. Checking a document, a build without
//! `--allow-compiler`, a build of a rejected document and every run of a built program must
//! leave the log empty; a permitted build must reach the stand-in `rustc` (the control that the
//! stand-ins are found at all). The normal `tinyexpression` CLI is checked the same way in
//! `tinyexpression-rs/tests/no_compiler.rs`.
#![cfg(unix)]
mod common;
use common::Temp;
use serde_json::Value;
use std::{
    fs,
    io::Write,
    os::unix::fs::PermissionsExt,
    path::{Path, PathBuf},
    process::{Command, Stdio},
};
use tinyexpression_aot::{BuildOptions, Builder};
use tinyexpression_rs::formula_info::LoaderOptions;

const TOOLS: [&str; 8] = [
    "rustc", "cargo", "rustup", "cc", "gcc", "ld", "javac", "java",
];
const DOCUMENT: &str =
    "calculatorName:a\nformula:1 + 2\n---END_OF_PART---\ncalculatorName:b\ndependsOn:a\nformula:3\n";

/// A directory of recording stand-ins and the log they write.
fn stand_ins(temp: &Temp) -> (PathBuf, PathBuf) {
    let bin = temp.0.join("bin");
    let log = temp.0.join("invoked.log");
    fs::create_dir(&bin).unwrap();
    for tool in TOOLS {
        let path = bin.join(tool);
        fs::write(
            &path,
            format!(
                "#!/bin/sh\necho \"{tool} $*\" >> '{}'\nexit 1\n",
                log.display()
            ),
        )
        .unwrap();
        fs::set_permissions(&path, fs::Permissions::from_mode(0o755)).unwrap();
    }
    (bin, log)
}

fn invoked(log: &Path) -> String {
    fs::read_to_string(log).unwrap_or_default()
}

fn aot(bin: &Path, arguments: &[&str], input: &str) -> (i32, Value) {
    let mut child = Command::new(env!("CARGO_BIN_EXE_tinyexpression-aot"))
        .args(arguments)
        .env("PATH", bin)
        .stdin(Stdio::piped())
        .stdout(Stdio::piped())
        .spawn()
        .unwrap();
    child
        .stdin
        .take()
        .unwrap()
        .write_all(input.as_bytes())
        .unwrap();
    let output = child.wait_with_output().unwrap();
    let text = String::from_utf8(output.stdout).unwrap();
    (
        output.status.code().unwrap_or(-1),
        serde_json::from_str(&text).unwrap_or_else(|e| panic!("{e}: {text}")),
    )
}

#[test]
fn only_a_permitted_build_starts_the_compiler() {
    let temp = Temp::new();
    let (bin, log) = stand_ins(&temp);
    let out = temp.0.join("out");
    let out_arg = out.to_str().unwrap();

    let (code, value) = aot(&bin, &["check-document", "-"], DOCUMENT);
    assert_eq!((code, &value["ok"]), (0, &Value::Bool(true)), "{value}");
    assert_eq!(value["executionOrder"], serde_json::json!([0, 1]));

    let (code, value) = aot(&bin, &["build-document", "--out", out_arg, "-"], DOCUMENT);
    assert_eq!(code, 4);
    assert_eq!(value["diagnostics"][0]["code"], "FI003");

    let cycle = "calculatorName:a\ndependsOn:a\nformula:1\n";
    let (code, value) = aot(
        &bin,
        &["build-document", "--allow-compiler", "--out", out_arg, "-"],
        cycle,
    );
    assert_eq!(code, 4);
    assert_eq!(value["diagnostics"][0]["code"], "FI002");
    let (code, value) = aot(&bin, &["check-document", "-"], cycle);
    assert_eq!(
        (code, &value["diagnostics"][0]["code"]),
        (4, &Value::from("FI002"))
    );

    // The source build keeps its own permission (#229).
    let (code, value) = aot(&bin, &["build", "--out", out_arg, "-"], "1 + 2");
    assert_eq!(code, 4);
    assert_eq!(value["diagnostics"][0]["code"], "CB004");
    assert_eq!(invoked(&log), "", "a compiler ran without permission");
    assert!(!out.exists());

    // Control: with permission the build reaches the (stand-in) rustc and nothing else.
    let (code, value) = aot(
        &bin,
        &["build-document", "--allow-compiler", "--out", out_arg, "-"],
        DOCUMENT,
    );
    assert_eq!(code, 4);
    assert_eq!(value["diagnostics"][0]["code"], "CB102");
    assert_eq!(invoked(&log), "rustc -vV\n");
    assert!(!out.exists());
}

#[test]
fn a_built_document_program_never_starts_a_compiler() {
    let temp = Temp::new();
    let (bin, log) = stand_ins(&temp);
    // A real build with the test environment's rustc.
    let artifact = Builder::new(BuildOptions {
        allow_compiler: true,
        opt_level: 0,
        ..BuildOptions::default()
    })
    .build_document(DOCUMENT, &LoaderOptions::default(), &temp.0.join("program"))
    .unwrap_or_else(|e| panic!("{e}"));
    for (arguments, input) in [
        (vec![], "{}"),
        (vec![], ""),
        (
            vec!["--jsonl"],
            "{\"calculators\":[\"a\"]}\n{\"calculators\":[\"b\"]}\n",
        ),
        (vec!["--describe"], ""),
        (vec![], "not json"),
    ] {
        let mut child = Command::new(&artifact.binary)
            .args(&arguments)
            .env("PATH", &bin)
            .stdin(Stdio::piped())
            .stdout(Stdio::piped())
            .spawn()
            .unwrap();
        child
            .stdin
            .take()
            .unwrap()
            .write_all(input.as_bytes())
            .unwrap();
        let output = child.wait_with_output().unwrap();
        assert!(!output.stdout.is_empty(), "{arguments:?}");
    }
    assert_eq!(invoked(&log), "", "the program started a tool");
}
