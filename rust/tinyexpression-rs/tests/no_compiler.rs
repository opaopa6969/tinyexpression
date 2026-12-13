//! Parsing, checking, loading and evaluating never start a compiler (issue #263).
//!
//! Every `tinyexpression` command runs with a `PATH` that holds only recording stand-ins for
//! `rustc`, `cargo`, `cc`, `javac` and friends (each appends its name to a log and fails); the
//! log must stay empty. The inputs include a Rust code block (rejected with CB005, never
//! compiled), a Java code block and FormulaInfo documents. Only an explicitly permitted
//! `tinyexpression-aot build` / `build-document` starts a compiler
//! (`tinyexpression-aot/tests/compiler_permission.rs`).
#![cfg(unix)]
use std::{
    fs,
    io::Write,
    os::unix::fs::PermissionsExt,
    path::PathBuf,
    process::{Command, Stdio},
};

const TOOLS: [&str; 8] = [
    "rustc", "cargo", "rustup", "cc", "gcc", "ld", "javac", "java",
];

struct Temp(PathBuf);
impl Drop for Temp {
    fn drop(&mut self) {
        let _ = fs::remove_dir_all(&self.0);
    }
}

#[test]
fn no_command_of_the_cli_starts_a_compiler() {
    let temp = Temp(std::env::temp_dir().join(format!(
        "tinyexpression-no-compiler-{}-{}",
        std::process::id(),
        std::time::SystemTime::now()
            .duration_since(std::time::UNIX_EPOCH)
            .unwrap()
            .as_nanos()
    )));
    let bin = temp.0.join("bin");
    let log = temp.0.join("invoked.log");
    fs::create_dir_all(&bin).unwrap();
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
    let rust_block =
        "```rust:Demo\npub fn f() {}\n```\nimport Demo#f as f; external returning as number f()";
    let java_block = "```java:Check\npublic class Check{}\n```\nimport Check#check as check;\nexternal returning as boolean check('1')";
    let document = format!(
        "calculatorName:a\nformula:1 + 2\n---END_OF_PART---\ncalculatorName:b\ndependsOn:a\nformula:\n{java_block}\n---END_OF_PART---\ncalculatorName:c\nformula:\n{rust_block}\n"
    );
    let json = |s: &str| format!("{s:?}");
    let cases: Vec<(Vec<&str>, String)> = vec![
        (vec!["parse"], "1 + 2 * $x".into()),
        (vec!["parse"], rust_block.into()),
        (vec!["check"], rust_block.into()),
        (vec!["eval"], "1 + 2".into()),
        (vec!["eval"], rust_block.into()),
        (vec!["eval", "--trace"], "1 + 2".into()),
        (vec!["load"], document.clone()),
        (vec!["run"], document.clone()),
        (
            vec!["run"],
            document.replace("calculatorName:c", "calculatorName:a"),
        ),
        (
            vec!["eval-context"],
            format!("{{\"formula\":{}}}", json(rust_block)),
        ),
        (
            vec!["eval-context", "--trace"],
            format!("{{\"formula\":{}}}", json(java_block)),
        ),
        (
            vec!["run-context"],
            format!("{{\"document\":{}}}", json(&document)),
        ),
    ];
    for (arguments, input) in &cases {
        let mut child = Command::new(env!("CARGO_BIN_EXE_tinyexpression"))
            .args(arguments)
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
        assert!(!output.stdout.is_empty(), "{arguments:?}: no response");
    }
    assert_eq!(
        fs::read_to_string(&log).unwrap_or_default(),
        "",
        "a compiler or tool was started"
    );
}
