//! The shared equality table (`src/test/resources/variable-equality/cases.tsv` at the repository
//! root, issue #282) through generated Rust code. The two other Rust paths, the closure compiler
//! and the tree walker, read it in `tinyexpression-rs/tests/variable_equality.rs`, the six Java
//! backends in `VariableEqualityAllBackendsTest`.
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

#[test]
fn generated_code_answers_the_shared_table() {
    let table = include_str!("../../../src/test/resources/variable-equality/cases.tsv");
    let rows: Vec<Vec<&str>> = table
        .lines()
        .filter(|row| !row.is_empty() && !row.starts_with('#'))
        .map(|row| row.split('\t').collect())
        .collect();
    let mut document = String::new();
    let mut requests = String::new();
    for row in &rows {
        let formula = row[1].replace("\\n", "\n");
        document.push_str(&format!(
            "calculatorName:{}\nresultType:float\nnumberType:float\nformula:\n{formula}\n---END_OF_PART---\n",
            row[0]
        ));
        let request = json!({"calculators":[row[0]],"variables":variables(row[2])});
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
        &temp.0.join("equality"),
    )
    .unwrap_or_else(|e| panic!("{e}"));
    assert_generated_only(&fs::read_to_string(artifact.directory.join("main.rs")).unwrap());
    let (_, output) = run_with(&artifact.binary, &["--jsonl"], &requests);
    let responses: Vec<&str> = output.lines().collect();
    assert_eq!(responses.len(), rows.len(), "one response per row");
    let mut failures = vec![];
    for (row, response) in rows.iter().zip(responses) {
        let response: Value = serde_json::from_str(response).unwrap();
        let expected = format!("{:.1}", row[3].parse::<f32>().unwrap());
        let actual = outcome(&response["formulas"][0]);
        if actual != ("float".to_owned(), expected) {
            failures.push(format!(
                "{} {} ({}): expected {}, got {actual:?}",
                row[0], row[1], row[2], row[3]
            ));
        }
    }
    assert!(failures.is_empty(), "{}", failures.join("\n"));
}
