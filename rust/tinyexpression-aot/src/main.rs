use std::{
    io::{self, Read},
    path::PathBuf,
};
use tinyexpression_aot::{check_document, BuildOptions, Builder};
use tinyexpression_rs::formula_info::{ExecutionBackend, LoaderOptions};

const HELP: &str = "tinyexpression-aot build --allow-rust-code [--translate-java] --out NEW_DIRECTORY [--rustc PATH] [--target TRIPLE] [--runtime-cache DIR] [FILE|-]
tinyexpression-aot build-document --allow-compiler --out NEW_DIRECTORY [--default-backend NAME] [--rustc PATH] [--target TRIPLE] [--runtime-cache DIR] [FILE|-]
tinyexpression-aot check-document [--default-backend NAME] [FILE|-]

build: builds trusted Rust code blocks into a native program. Requires rustc at build time,
not Java or Cargo. The resulting program reads the normal context JSON on stdin
and needs no compiler at runtime. TinyExpression itself still uses the typed-AST
evaluator; this is not direct machine-code generation for every DSL expression.
No sandbox: only enable for fully trusted authors. Existing output directories
are never overwritten. Without --allow-rust-code, nothing is compiled or written.

--translate-java: build also translates the ```java:Class``` blocks to Rust and compiles
them (issue #264). Only a fixed part of Java is translated (docs/java-to-rust-translation.md);
anything else is refused with a TJ diagnostic at its position in the Java body.

build-document: builds a FormulaInfo document (every formula and its dependsOn) into one
program. Every formula is translated to Rust and compiled: the program does not parse
formulas or evaluate an AST. The document is checked first (as check-document); a document
that does not load, has a dependsOn cycle or a formula outside the translatable range
(docs/formula-info-aot.md) is rejected with a located diagnostic. Without --allow-compiler,
nothing is compiled or written. The program reads a run-context request without
\"document\" on stdin (or one per line with --jsonl; --describe prints the fields).

check-document: the document check of build-document only. Never runs a compiler and
writes nothing.

--default-backend NAME: the executionBackend of a formula without one (as `tinyexpression run`).
--runtime-cache DIR: keeps the compiled runtime library in DIR for later builds (by any
process). An entry is reused only when its recorded SHA-256 matches; programs are never cached.";

fn main() {
    let mut args = std::env::args().skip(1);
    let command = args.next();
    if command.as_deref() == Some("--help") {
        println!("{HELP}");
        return;
    }
    let document = matches!(
        command.as_deref(),
        Some("build-document" | "check-document")
    );
    let check_only = command.as_deref() == Some("check-document");
    let mut options = BuildOptions::default();
    let mut loader = LoaderOptions::java_tests();
    let mut out = None;
    let mut input = None;
    let mut valid = document || command.as_deref() == Some("build");
    while let Some(arg) = args.next() {
        match arg.as_str() {
            "--translate-java" if command.as_deref() == Some("build") => {
                options.translate_java = true
            }
            "--allow-rust-code" if command.as_deref() == Some("build") => {
                options.allow_rust_code = true
            }
            "--allow-compiler" if !check_only && document => options.allow_compiler = true,
            "--default-backend" if document => {
                match args.next().as_deref().and_then(ExecutionBackend::parse) {
                    Some(backend) => loader.default_backend = backend,
                    None => valid = false,
                }
            }
            "--out" if !check_only => {
                out = args.next().map(PathBuf::from);
                valid &= out.is_some();
            }
            "--rustc" if !check_only => match args.next() {
                Some(p) => options.rustc = p.into(),
                None => valid = false,
            },
            "--runtime-cache" if !check_only => match args.next() {
                Some(p) => options.runtime_cache = Some(p.into()),
                None => valid = false,
            },
            "--target" if !check_only => {
                options.target = args.next();
                valid &= options.target.is_some();
            }
            _ if input.is_none() && (!arg.starts_with('-') || arg == "-") => input = Some(arg),
            _ => valid = false,
        }
    }
    if !valid || (out.is_none() && !check_only) {
        eprintln!("use tinyexpression-aot --help");
        std::process::exit(2);
    }
    let source = match input.as_deref() {
        Some(path) if path != "-" => std::fs::read_to_string(path),
        _ => {
            let mut text = String::new();
            io::stdin().read_to_string(&mut text).map(|_| text)
        }
    };
    let source = match source {
        Ok(s) => s,
        Err(e) => {
            eprintln!("{e}");
            std::process::exit(6)
        }
    };
    if check_only {
        match check_document(&source, &loader) {
            Ok(plan) => println!(
                "{}",
                serde_json::json!({"ok":true,"formulas":plan.formulas,"executionOrder":plan.order})
            ),
            Err(error) => {
                println!("{}", error.json());
                std::process::exit(4)
            }
        }
        return;
    }
    let mut builder = Builder::new(options);
    let result = if document {
        builder.build_document(&source, &loader, &out.unwrap())
    } else {
        builder.build(&source, &out.unwrap())
    };
    match result {
        Ok(artifact) => println!("{}", artifact.json()),
        Err(error) => {
            println!("{}", error.json());
            std::process::exit(4)
        }
    }
}
