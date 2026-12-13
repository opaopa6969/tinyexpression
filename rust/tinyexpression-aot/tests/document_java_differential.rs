//! The Java differential corpus (`tinyexpression-rs/tests/java-diff/golden`, issue #179) as one
//! FormulaInfo document built into one program (issue #263, stage 1).
//!
//! Every (formula, resultType, numberType) of the corpus becomes one block of the document.
//! A block whose formula Java cannot build (`error@create`) must be rejected by the document
//! check with the same Java exception, before any compiler. All the other blocks form one
//! document, built once into a real program; every corpus row is sent to it as a request
//! (`--jsonl`, `"calculators"` naming the row's block) with the row's variables, and must give
//! the Java outcome: kind and bits for float/double, the value for other kinds, the Java
//! exception class for errors.
//!
//! The request mapping is the playground parity smoke's (`playground/scripts/parity-smoke.mjs`):
//! the test classes are unregistered stubs, rows whose formula calls `external` with registered
//! test classes are skipped (a stub is a constant, the Java result depends on the arguments),
//! and `random()` rows compare the result kind only.
//!
//! A formula a FormulaInfo value cannot hold verbatim (the value format drops leading blank
//! lines, `#` lines and trailing blanks, and a `key:` line starts a new entry) is not a document
//! formula; those rows are counted and listed, and the corpus check of the single-formula
//! evaluator (`tinyexpression-rs/tests/java_differential.rs`) still covers them.
mod common;
use common::{run_with, Temp};
use serde_json::{json, Value};
use std::{collections::HashMap, fs, path::Path};
use tinyexpression_aot::{check_document, BuildOptions, Builder};
use tinyexpression_rs::formula_info::{parse_document, LoaderOptions};

const TEST_CLASSES: [(&str, &str, &[usize]); 9] = [
    ("org.unlaxer.tinyexpression.Fee", "calculate", &[3, 5]),
    (
        "org.unlaxer.tinyexpression.parser.TestSideEffector",
        "setBlackList",
        &[1, 2],
    ),
    (
        "org.unlaxer.tinyexpression.parser.TestSideEffector",
        "booleanToFloatMethod",
        &[1],
    ),
    (
        "org.unlaxer.tinyexpression.parser.TestSideEffector",
        "salary",
        &[2],
    ),
    (
        "org.unlaxer.tinyexpression.parser.TestSideEffector",
        "beforeSupecifiedDate",
        &[1],
    ),
    (
        "org.unlaxer.tinyexpression.parser.TestSideEffector",
        "getAge",
        &[1],
    ),
    (
        "org.unlaxer.tinyexpression.parser.TestSideEffector",
        "getYear",
        &[1],
    ),
    ("CheckDigits", "check", &[1]),
    ("sample.v1.CheckAlphabets", "check", &[1]),
];

fn golden(name: &str) -> Vec<Value> {
    let path = Path::new(env!("CARGO_MANIFEST_DIR"))
        .join("../tinyexpression-rs/tests/java-diff/golden")
        .join(name);
    fs::read_to_string(path)
        .unwrap()
        .lines()
        .map(|l| serde_json::from_str(l).unwrap())
        .collect()
}

/// `/\bexternal\b/` of the parity smoke.
fn uses_external(formula: &str) -> bool {
    let word = |c: char| c.is_ascii_alphanumeric() || c == '_';
    formula.match_indices("external").any(|(at, _)| {
        !formula[..at].chars().next_back().is_some_and(word)
            && !formula[at + 8..].chars().next().is_some_and(word)
    })
}

fn block(name: &str, rt: &str, nt: &str, formula: &str) -> String {
    format!("calculatorName:{name}\nresultType:{rt}\nnumberType:{nt}\nformula:\n{formula}\n---END_OF_PART---\n")
}

/// Whether the block holds the formula verbatim, with exactly its four entries.
fn representable(block: &str, formula: &str) -> bool {
    let Ok(document) = parse_document(block) else {
        return false;
    };
    let blocks: Vec<_> = document
        .blocks
        .iter()
        .filter(|b| !b.entries.is_empty())
        .collect();
    let [only] = blocks.as_slice() else {
        return false;
    };
    let keys: Vec<&str> = only.entries.iter().map(|e| e.key.as_str()).collect();
    keys == ["calculatorName", "resultType", "numberType", "formula"]
        && only.entries[3].value().as_deref() == Some(formula)
}

/// The golden's vocabulary: (kind, text, bits).
type Outcome = (String, String, Option<String>);

fn expected(java: &Value) -> Outcome {
    let text = |field: &str| java[field].as_str().unwrap_or("").to_owned();
    let kind = text("kind");
    match kind.as_str() {
        "error" => (kind, format!("{}@{}", text("text"), text("stage")), None),
        "float" | "double" => (kind, String::new(), Some(text("bits"))),
        _ => (kind, text("text"), None),
    }
}

fn actual(formula: &Value) -> Outcome {
    if let Some(error) = formula.get("error") {
        return (
            "error".into(),
            format!("{}@apply", error["kind"].as_str().unwrap()),
            None,
        );
    }
    let value = &formula["value"];
    let bits = |field: &str| {
        Some(
            value[field]
                .as_str()
                .unwrap()
                .trim_start_matches("0x")
                .to_owned(),
        )
    };
    let kind = value["kind"].as_str().unwrap();
    match kind {
        "number" => ("float".into(), String::new(), bits("f32Bits")),
        "double" => ("double".into(), String::new(), bits("f64Bits")),
        "string" => (kind.into(), value["value"].as_str().unwrap().into(), None),
        "null" => (kind.into(), String::new(), None),
        "object" => (kind.into(), value["class"].as_str().unwrap().into(), None),
        _ => (kind.into(), value["value"].to_string(), None),
    }
}

fn request(name: &str, row: &Value) -> Value {
    let variables: Vec<Value> = row["vars"]
        .as_array()
        .unwrap()
        .iter()
        .map(|v| json!({"name":v[2],"type":v[1],"value":v[3],"map":v[0]}))
        .collect();
    let externals: Vec<Value> = TEST_CLASSES
        .iter()
        .flat_map(|(class, method, arities)| {
            arities.iter().map(move |arity| {
                json!({"class":class,"method":method,"arity":arity,"registered":false,"result":{"type":"null"}})
            })
        })
        .collect();
    json!({"calculators":[name],"seed":7,"variables":variables,"externals":externals})
}

#[test]
fn java_differential_corpus_as_one_document_program() {
    let formulas: Vec<String> = golden("formulas.jsonl")
        .iter()
        .map(|f| f["text"].as_str().unwrap().to_owned())
        .collect();
    let rows = golden("p4ast.jsonl");
    let options = LoaderOptions::default();
    // (f, rt, nt) -> block name, or None when the block is rejected / not representable.
    let mut combos: HashMap<(usize, String, String), Result<String, String>> = HashMap::new();
    let mut document = String::new();
    let mut failures = vec![];
    let mut not_representable = std::collections::BTreeSet::new();
    let (mut rejected_rows, mut skipped_rows, mut kind_only) = (0usize, 0usize, 0usize);
    let mut requests = vec![];
    for row in &rows {
        let f = row["f"].as_u64().unwrap() as usize;
        let (rt, nt) = (row["rt"].as_str().unwrap(), row["nt"].as_str().unwrap());
        let formula = &formulas[f];
        let combo = combos
            .entry((f, rt.to_owned(), nt.to_owned()))
            .or_insert_with(|| {
                let name = format!("c{f}_{rt}_{nt}");
                let text = block(&name, rt, nt, formula);
                if !representable(&text, formula) {
                    return Err("not representable".into());
                }
                match check_document(&text, &options) {
                    Ok(_) => {
                        document.push_str(&text);
                        Ok(name)
                    }
                    Err(error) => {
                        let d = &error.diagnostics[0];
                        assert_eq!(d["code"], "FI001", "{error}");
                        assert!(d["span"].is_array(), "{error}");
                        Err(format!("{}@create", d["javaException"].as_str().unwrap()))
                    }
                }
            });
        let java = expected(&row["java"]);
        match combo {
            Err(reason) if reason == "not representable" => {
                not_representable.insert(f);
            }
            Err(create_error) => {
                rejected_rows += 1;
                if java.0 != "error" || &java.1 != create_error {
                    failures.push(format!(
                        "{} f={f} rt={rt} nt={nt}: java={java:?}, document check={create_error}",
                        row["id"]
                    ));
                }
            }
            Ok(name) => {
                if row["ext"] == true && uses_external(formula) {
                    skipped_rows += 1;
                } else {
                    requests.push((request(name, row), row, java));
                }
            }
        }
    }
    let temp = Temp::new();
    let mut builder = Builder::new(BuildOptions {
        allow_compiler: true,
        // The deeply nested fraud-alert formulas: the parser's stack sentinel is sized for
        // optimised frames (see the workspace's [profile.test]).
        opt_level: 1,
        ..BuildOptions::default()
    });
    let artifact = builder
        .build_document(&document, &options, &temp.0.join("corpus"))
        .unwrap_or_else(|e| panic!("{e}"));
    let mut input = String::new();
    for (request, _, _) in &requests {
        input.push_str(&request.to_string());
        input.push('\n');
    }
    let (_, output) = run_with(&artifact.binary, &["--jsonl"], &input);
    let lines: Vec<&str> = output.lines().collect();
    assert_eq!(lines.len(), requests.len(), "one response per request");
    for ((_, row, java), line) in requests.iter().zip(lines) {
        let response: Value = serde_json::from_str(line).unwrap();
        let evaluated = response["formulas"]
            .as_array()
            .unwrap_or_else(|| panic!("{line}"));
        assert_eq!(evaluated.len(), 1, "{line}");
        let aot = actual(&evaluated[0]);
        let formula = &formulas[row["f"].as_u64().unwrap() as usize];
        if &aot == java || (formula.contains("random(") && aot.0 == java.0) {
            if &aot != java {
                kind_only += 1;
            }
            continue;
        }
        failures.push(format!(
            "{} rt={} nt={} formula={:?}\n    java={java:?}\n    aot={aot:?}",
            row["id"],
            row["rt"],
            row["nt"],
            formula.chars().take(120).collect::<String>()
        ));
    }
    // The formulas a FormulaInfo value cannot hold: the single-formula AOT program (#229), one
    // per formula, with the result and number type in each request. A formula with a
    // ```java:``` block cannot be built by it (CB003: only Rust bodies are compiled).
    let (mut single_rows, mut single_programs, mut not_buildable) = (0usize, 0usize, vec![]);
    // The same builder: its verified runtime (in the corpus directory) is reused.
    builder.options.allow_rust_code = true;
    for f in &not_representable {
        let formula = &formulas[*f];
        let artifact = match builder.build(formula, &temp.0.join(format!("single-{f}"))) {
            Ok(artifact) => artifact,
            Err(error) => {
                assert_eq!(error.diagnostics[0]["code"], "CB003", "f={f}: {error}");
                not_buildable.push(*f);
                continue;
            }
        };
        single_programs += 1;
        for row in rows.iter().filter(|r| r["f"].as_u64() == Some(*f as u64)) {
            if row["ext"] == true && uses_external(formula) {
                skipped_rows += 1;
                continue;
            }
            let mut request = request("", row);
            request.as_object_mut().unwrap().remove("calculators");
            request["resultType"] = row["rt"].clone();
            request["numberType"] = row["nt"].clone();
            let (_, line) = run_with(&artifact.binary, &[], &request.to_string());
            let response: Value = serde_json::from_str(&line).unwrap();
            let aot = match response["stage"].as_str() {
                Some(stage @ ("create" | "apply")) => (
                    "error".to_owned(),
                    format!("{}@{stage}", response["error"]["kind"].as_str().unwrap()),
                    None,
                ),
                _ => actual(&response),
            };
            single_rows += 1;
            let java = expected(&row["java"]);
            if aot != java && !(formula.contains("random(") && aot.0 == java.0) {
                failures.push(format!(
                    "{} (single-formula program) f={f}: java={java:?} aot={aot:?}",
                    row["id"]
                ));
            }
        }
        fs::remove_dir_all(&artifact.directory).unwrap();
    }
    eprintln!(
        "corpus document: {} blocks; {} rows compared through the program ({kind_only} random() rows by kind), \
         {rejected_rows} rows rejected at build as Java rejects them at create, {skipped_rows} rows skipped \
         (registered externals); {} formulas not representable as a FormulaInfo value: {single_rows} rows \
         compared through {single_programs} single-formula programs, not buildable (java code block): {not_buildable:?}",
        combos.values().filter(|c| c.is_ok()).count(),
        requests.len(),
        not_representable.len()
    );
    assert!(
        failures.is_empty(),
        "{} differences:\n{}",
        failures.len(),
        failures.join("\n")
    );
    assert!(requests.len() > 10_000 && rejected_rows > 100);
}
