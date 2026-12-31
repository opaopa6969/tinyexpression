//! The shared equality table (`src/test/resources/variable-equality/cases.tsv` at the repository
//! root, issue #282) through generated Rust code. The two other Rust paths, the closure compiler
//! and the tree walker, read it in `tinyexpression-rs/tests/variable_equality.rs`, the six Java
//! backends in `VariableEqualityAllBackendsTest`. The table of issue #291 goes the same way.
mod common;
use common::{assert_generated_only, outcome, run_with, Temp};
use serde_json::{json, Value};
use std::fs;
use tinyexpression_aot::{BuildOptions, Builder};
use tinyexpression_rs::formula_info::LoaderOptions;

fn variables(cell: &str) -> Vec<Value> {
    if cell == "-" {
        return vec![];
    }
    cell.split(',')
        .map(|entry| {
            let (name, rest) = entry.split_once(':').expect("name:kind=value");
            let (kind, value) = rest.split_once('=').expect("kind=value");
            match kind {
                "number" => json!({"name":name,"type":"float","value":value}),
                "object" => json!({"name":name,"type":"string","value":value,"map":"object"}),
                _ => json!({"name":name,"type":kind,"value":value}),
            }
        })
        .collect()
}

/// One row of a table: name, formula, result type, variables.
struct Case<'a>(&'a str, String, &'a str, &'a str);

/// Builds the rows into one program and returns (kind, text) of each.
fn answers(cases: &[Case], directory: &str) -> Vec<(String, String)> {
    let mut document = String::new();
    let mut requests = String::new();
    for Case(name, formula, result_type, cell) in cases {
        document.push_str(&format!(
            "calculatorName:{name}\nresultType:{result_type}\nnumberType:float\nformula:\n{formula}\n---END_OF_PART---\n"
        ));
        let request = json!({"calculators":[name],"variables":variables(cell)});
        requests.push_str(&format!("{request}\n"));
    }
    let temp = Temp::new();
    let artifact = Builder::new(BuildOptions {
        allow_compiler: true,
        ..BuildOptions::default()
    })
    .build_document(
        &document,
        &LoaderOptions::default(),
        &temp.0.join(directory),
    )
    .unwrap_or_else(|e| panic!("{e}"));
    assert_generated_only(&fs::read_to_string(artifact.directory.join("main.rs")).unwrap());
    let (_, output) = run_with(&artifact.binary, &["--jsonl"], &requests);
    let answers: Vec<_> = output
        .lines()
        .map(|line| outcome(&serde_json::from_str::<Value>(line).unwrap()["formulas"][0]))
        .collect();
    assert_eq!(answers.len(), cases.len(), "one response per row");
    answers
}

fn rows(table: &str) -> impl Iterator<Item = Vec<&str>> {
    table
        .lines()
        .filter(|row| !row.is_empty() && !row.starts_with('#'))
        .map(|row| row.split('\t').collect())
}

#[test]
fn generated_code_answers_the_shared_table() {
    let rows: Vec<_> = rows(include_str!(
        "../../../src/test/resources/variable-equality/cases.tsv"
    ))
    .collect();
    let cases: Vec<_> = rows
        .iter()
        .map(|row| Case(row[0], row[1].replace("\\n", "\n"), "float", row[2]))
        .collect();
    let mut failures = vec![];
    for (row, actual) in rows.iter().zip(answers(&cases, "equality")) {
        let expected = format!("{:.1}", row[3].parse::<f32>().unwrap());
        if actual != ("float".to_owned(), expected) {
            failures.push(format!(
                "{} {} ({}): expected {}, got {actual:?}",
                row[0], row[1], row[2], row[3]
            ));
        }
    }
    assert!(failures.is_empty(), "{}", failures.join("\n"));
}

/// The type decisions of issue #291 (`TypeDecisionsAllBackendsTest`, `tests/type_decisions.rs`).
/// The rows without an answer and the external call are left to those tests.
#[test]
fn generated_code_answers_the_type_decisions() {
    let rows: Vec<_> = rows(include_str!(
        "../../../src/test/resources/type-decisions/cases.tsv"
    ))
    .filter(|row| row[4] != "failed" && !row[1].starts_with("external "))
    .collect();
    let cases: Vec<_> = rows
        .iter()
        .map(|row| Case(row[0], row[1].to_owned(), row[2], row[3]))
        .collect();
    let mut failures = vec![];
    for (row, (kind, text)) in rows.iter().zip(answers(&cases, "decisions")) {
        let text = match row[2] {
            "float" => text.trim_end_matches(".0"),
            _ => &text,
        };
        if text != row[4] {
            failures.push(format!(
                "{} {} ({}): expected {}, got {kind} {text}",
                row[0], row[1], row[3], row[4]
            ));
        }
    }
    assert!(failures.is_empty(), "{}", failures.join("\n"));
}

/// `if` inside `if` (issues #303 and #306; `NestedIfAllBackendsTest`, `tests/nested_if.rs`), plus a
/// condition whose inner branch is a variable without a type.
#[test]
fn generated_code_answers_the_nested_if_table() {
    let mut rows: Vec<_> = rows(include_str!(
        "../../../src/test/resources/nested-if/cases.tsv"
    ))
    .collect();
    rows.push(vec![
        "condition_variable_boolean",
        "float",
        "if(if($c){if(true){$b}else{false}}else{false}){1}else{0}",
        "c:boolean=true,b:boolean=true",
        "1",
    ]);
    rows.push(vec![
        "condition_argument",
        "float",
        "if(min(if($c){if(true){$t}else{1}}else{1}, 9) > 4){1}else{0}",
        "c:boolean=true,t:string=5",
        "1",
    ]);
    let cases: Vec<_> = rows
        .iter()
        .map(|row| Case(row[0], row[2].to_owned(), row[1], row[3]))
        .collect();
    let mut failures = vec![];
    for (row, (kind, text)) in rows.iter().zip(answers(&cases, "nested")) {
        let text = match row[1] {
            "float" => text.trim_end_matches(".0"),
            _ => &text,
        };
        if text != row[4] {
            failures.push(format!(
                "{} {} ({}): expected {}, got {kind} {text}",
                row[0], row[2], row[3], row[4]
            ));
        }
    }
    assert!(failures.is_empty(), "{}", failures.join("\n"));
}
