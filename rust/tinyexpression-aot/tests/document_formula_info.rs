//! FormulaInfo documents built into one program (issue #263, stage 1), against the Java loader
//! golden of `tinyexpression-rs` (`tests/formula-info/golden/java.jsonl`, issue #180).
//!
//! Every fixture Java rejects must be rejected by the document check, before any compiler,
//! with the same Java exception and a located diagnostic. Every fixture Java loads is built
//! into a real program, run without any compiler on `PATH`, and must give the Java fields and
//! the Java evaluation (value, type or exception) of every formula.
mod common;
use common::{outcome, run, run_with, Temp};
use serde_json::{json, Value};
use std::{fs, path::Path};
use tinyexpression_aot::{check_document, BuildOptions, Builder};
use tinyexpression_rs::formula_info::{ExecutionBackend, LoaderOptions};

fn repo_root() -> &'static Path {
    Path::new(concat!(env!("CARGO_MANIFEST_DIR"), "/../.."))
}

fn golden() -> Vec<Value> {
    fs::read_to_string(
        repo_root().join("rust/tinyexpression-rs/tests/formula-info/golden/java.jsonl"),
    )
    .unwrap()
    .lines()
    .filter(|l| !l.trim().is_empty())
    .map(|l| serde_json::from_str(l).unwrap())
    .collect()
}

/// The Java driver's loader configuration (FormulaInfoParityDriver.additionalFields).
fn java_driver_options() -> LoaderOptions {
    LoaderOptions {
        default_backend: ExecutionBackend::P4AstEvaluator,
        ..LoaderOptions::java_tests()
    }
}

/// The ```` ```java:ClassName ```` code blocks of the fixtures. Rust never runs Java code: a
/// code-block class is answered by a request stub (rust/tinyexpression-rs README, issue #216).
/// `false` is what the Java code returns for the fixtures' inputs (`'not number'` is not all
/// digits, `'1234'` is not all letters); the Rust loader test computes the same with a host.
fn request() -> String {
    let stub = |class: &str| json!({"class":class,"method":"check","arity":1,"result":{"type":"boolean","value":false}});
    json!({"externals":[stub("CheckDigits"), stub("sample.v1.CheckAlphabets")]}).to_string()
}

/// The generated program reaches the runtime only through the evaluation primitives
/// (`runtime::aot`) and the request loop (`api::run_native_document_program`): no parser, no
/// loader, no `Program`, no tree walker or closure compiler.
pub fn assert_generated_only(main_rs: &str) {
    for forbidden in [
        "formula_info::",
        "Program",
        "eval_tree",
        "compile",
        "tinyexpression_rs::parse",
        "run_document_program",
        "generated::",
        "Ast",
    ] {
        assert!(
            !main_rs.contains(forbidden),
            "generated main.rs uses {forbidden}"
        );
    }
    let mut rest = main_rs;
    while let Some(at) = rest.find("tinyexpression_rs::") {
        rest = &rest[at + "tinyexpression_rs::".len()..];
        assert!(
            rest.starts_with("runtime::aot") || rest.starts_with("api::NativeFormula")
                || rest.starts_with("api::run_native_document_program"),
            "generated main.rs uses tinyexpression_rs::{}",
            &rest[..rest.len().min(40)]
        );
    }
}

#[test]
fn every_formula_info_fixture_matches_the_java_loader() {
    let temp = Temp::new();
    let options = java_driver_options();
    let mut builder = Builder::new(BuildOptions {
        allow_compiler: true,
        opt_level: 0,
        ..BuildOptions::default()
    });
    let mut rejecting = Builder::new(BuildOptions {
        allow_compiler: true,
        // Never reached: a rejected document fails before the compiler.
        rustc: temp.0.join("no-rustc-here"),
        ..BuildOptions::default()
    });
    let mut failures = vec![];
    let (mut built, mut rejected) = (0, 0);
    let mut first_build = true;
    for (index, row) in golden().iter().enumerate() {
        let fixture = row["fixture"].as_str().unwrap();
        let source = String::from_utf8(fs::read(repo_root().join(fixture)).unwrap()).unwrap();
        let java = &row["loader"];
        if java["ok"] != true {
            rejected += 1;
            let destination = temp.0.join(format!("rejected-{index}"));
            let error = match rejecting.build_document(&source, &options, &destination) {
                Ok(_) => {
                    failures.push(format!("{fixture}: built, Java rejects it"));
                    continue;
                }
                Err(error) => error,
            };
            let diagnostic = &error.diagnostics[0];
            if diagnostic["code"] != "FI001"
                || diagnostic["javaException"] != java["error"]
                || !diagnostic["span"].is_array()
                || destination.exists()
            {
                failures.push(format!("{fixture}: java={} aot={error}", java["error"]));
            }
            assert_eq!(
                check_document(&source, &options).unwrap_err().diagnostics,
                error.diagnostics
            );
            continue;
        }
        let destination = temp.0.join(format!("built-{index}"));
        let artifact = match builder.build_document(&source, &options, &destination) {
            Ok(artifact) => artifact,
            Err(error) => {
                failures.push(format!("{fixture}: Java loads it, aot={error}"));
                continue;
            }
        };
        built += 1;
        let manifest: Value =
            serde_json::from_str(&fs::read_to_string(destination.join("artifact.json")).unwrap())
                .unwrap();
        assert_eq!(manifest["format"], tinyexpression_aot::DOCUMENT_FORMAT);
        assert_eq!(manifest["status"], "complete");
        assert_eq!(manifest["evaluation"], "generated-rust");
        assert_generated_only(&fs::read_to_string(destination.join("main.rs")).unwrap());
        assert_eq!(
            fs::read_to_string(destination.join("document.fi")).unwrap(),
            source
        );
        let (_, response) = run(&artifact.binary, &request());
        let infos = java["infos"].as_array().unwrap();
        let formulas = response["formulas"].as_array().unwrap();
        if infos.len() != formulas.len() {
            failures.push(format!(
                "{fixture}: {} formulas in Java, {} in the program: {response}",
                infos.len(),
                formulas.len()
            ));
            continue;
        }
        let mut all_ok = true;
        for (i, (java_info, formula)) in infos.iter().zip(formulas).enumerate() {
            let info = &formula["info"];
            for field in [
                "name",
                "calculatorName",
                "dependsOn",
                "resultType",
                "numberType",
                "executionBackend",
                "formulaText",
                "hash",
                "className",
                "classNameWithHash",
                "tags",
                "extraValueByKey",
            ] {
                if java_info[field] != info[field] {
                    failures.push(format!(
                        "{fixture} #{i} {field}: java={} aot={}",
                        java_info[field], info[field]
                    ));
                }
            }
            let evaluation = &java_info["evaluation"];
            let expected = (
                evaluation["kind"].as_str().unwrap_or("").to_owned(),
                evaluation["text"].as_str().unwrap_or("").to_owned(),
            );
            let actual = outcome(formula);
            all_ok &= actual.0 != "error";
            if actual != expected {
                failures.push(format!(
                    "{fixture} #{i} evaluation: java={expected:?} aot={actual:?}"
                ));
            }
        }
        if response["ok"] != all_ok {
            failures.push(format!("{fixture}: ok={} {response}", response["ok"]));
        }
        // The program is a document program: --describe lists the loaded fields only.
        let (success, text) = run_with(&artifact.binary, &["--describe"], "");
        let described: Value = serde_json::from_str(&text).unwrap();
        assert!(success && described["formulas"].as_array().unwrap().len() == infos.len());
        assert!(described["formulas"]
            .as_array()
            .unwrap()
            .iter()
            .all(|f| f.get("value").is_none() && f.get("error").is_none()));
        // Keep the first directory: it holds the verified runtime the builder reuses.
        if !first_build {
            fs::remove_dir_all(&artifact.directory).unwrap();
        }
        first_build = false;
    }
    eprintln!("FormulaInfo documents: {built} built and run, {rejected} rejected at build");
    assert!(
        built > 20 && rejected > 20,
        "{built} built, {rejected} rejected"
    );
    assert!(failures.is_empty(), "{}", failures.join("\n"));
}

/// Documents the builder rejects although Java loads them, and the request contract.
#[test]
fn cycles_are_rejected_with_their_location_and_requests_are_checked() {
    let options = LoaderOptions::default();
    let document = "calculatorName:a\ndependsOn:b\nformula:1\n---END_OF_PART---\n\
                    calculatorName:b\ndependsOn:c,a\nformula:2\n---END_OF_PART---\n\
                    calculatorName:c\nformula:3\n";
    let error = check_document(document, &options).unwrap_err();
    let diagnostic = &error.diagnostics[0];
    assert_eq!(diagnostic["code"], "FI002", "{error}");
    assert_eq!(diagnostic["cycle"], json!(["a", "b", "a"]));
    let span = diagnostic["span"].as_array().unwrap();
    let (start, end) = (
        span[0].as_u64().unwrap() as usize,
        span[1].as_u64().unwrap() as usize,
    );
    let text: String = document.chars().skip(start).take(end - start).collect();
    assert_eq!(text, "a");
    assert!(document[..start].ends_with("dependsOn:c,"));
    // A formula that depends on itself.
    let error = check_document("calculatorName:s\ndependsOn:s\nformula:1\n", &options).unwrap_err();
    assert_eq!(error.diagnostics[0]["cycle"], json!(["s", "s"]));
    assert_eq!(error.diagnostics[0]["span"], json!([27, 28]));
    // The rest of the document check: unknown references and formulas that do not build,
    // located in the document.
    let error =
        check_document("calculatorName:x\ndependsOn:nowhere\nformula:1\n", &options).unwrap_err();
    assert_eq!(error.diagnostics[0]["kind"], "unknown_depends_on");
    assert_eq!(error.diagnostics[0]["span"], json!([27, 34]));
    let error = check_document("calculatorName:x\nformula:\n  1 +\n", &options).unwrap_err();
    assert_eq!(error.diagnostics[0]["kind"], "formula");
    assert_eq!(error.diagnostics[0]["javaException"], "ParseException");
    assert!(error.diagnostics[0]["span"].is_array());
    // A Rust code block cannot be built into a document program (stage 1): rejected at build.
    let error = check_document(
        "calculatorName:x\nformula:\n```rust:Demo\nfn f() {}\n```\n1\n",
        &options,
    )
    .unwrap_err();
    assert_eq!(error.diagnostics[0]["code"], "FI001");
    assert_eq!(
        error.diagnostics[0]["javaException"],
        "UnsupportedOperationException"
    );
    // The dependency order: every formula after the formulas it depends on.
    let plan = check_document(
        "calculatorName:late\ndependsOn:early\nformula:1\n---END_OF_PART---\ncalculatorName:early\nformula:2\n",
        &options,
    )
    .unwrap();
    assert_eq!(plan.order, vec![1, 0]);

    // The request contract, in-process (the program's main is this function).
    let run = |arguments: &[&str], input: &str| {
        let mut output = vec![];
        let code = tinyexpression_rs::api::run_document_program(
            "calculatorName:a\nformula:$x + 1\n---END_OF_PART---\ncalculatorName:b\nresultType:string\nformula:'b'\n",
            &options,
            &arguments.iter().map(|a| a.to_string()).collect::<Vec<_>>(),
            &mut input.as_bytes(),
            &mut output,
        );
        (code, String::from_utf8(output).unwrap())
    };
    let (code, text) = run(&[], "");
    assert_eq!(code, 0, "{text}");
    let value: Value = serde_json::from_str(&text).unwrap();
    assert_eq!(value["formulas"].as_array().unwrap().len(), 2);
    let (code, text) = run(
        &[],
        r#"{"calculators":["a"],"variables":[{"name":"x","type":"float","value":"2"}]}"#,
    );
    assert_eq!(code, 0, "{text}");
    let value: Value = serde_json::from_str(&text).unwrap();
    assert_eq!(value["formulas"].as_array().unwrap().len(), 1);
    assert_eq!(value["formulas"][0]["value"]["f32Bits"], "0x40400000");
    let (code, text) = run(&[], r#"{"calculators":["missing"]}"#);
    assert_eq!(code, 2, "{text}");
    let (code, text) = run(&[], r#"{"document":"calculatorName:z\nformula:1\n"}"#);
    assert_eq!(code, 4, "{text}");
    assert!(text.contains("\"stage\":\"link\""));
    let (code, text) = run(
        &["--jsonl"],
        "{\"calculators\":[\"b\"]}\n\n{\"calculators\":[\"b\"]}\n",
    );
    assert_eq!((code, text.lines().count()), (0, 2), "{text}");
    let (code, _) = run(&["--jsonl"], "{\"calculators\":[\"b\"]}\nnot json\n");
    assert_eq!(code, 2);
    let (code, _) = run(&["--other"], "");
    assert_eq!(code, 2);
}
