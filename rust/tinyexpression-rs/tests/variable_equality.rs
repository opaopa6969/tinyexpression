//! Equality of two variables (`$a == $b`, issue #282), the Rust half of the shared table
//! `src/test/resources/variable-equality/cases.tsv` (repository root). The Java
//! `VariableEqualityAllBackendsTest` evaluates the same rows with the six Java execution
//! backends.
//!
//! Every row is evaluated with `eval-context` (the closure compiler) and `eval-context --trace`
//! (the tree walker). The generated-Rust path (`tinyexpression-aot`) is covered by the Java
//! differential corpus, which contains `$a==$b`.

use tinyexpression_rs::api::{eval_context_json, eval_trace_json};

fn json_string(text: &str) -> String {
    let mut out = String::from("\"");
    for c in text.chars() {
        match c {
            '"' => out.push_str("\\\""),
            '\\' => out.push_str("\\\\"),
            '\n' => out.push_str("\\n"),
            '\t' => out.push_str("\\t"),
            c => out.push(c),
        }
    }
    out.push('"');
    out
}

fn variables_json(variables: &str) -> String {
    if variables == "-" {
        return "[]".to_owned();
    }
    let entries: Vec<String> = variables
        .split(',')
        .map(|entry| {
            let (name, rest) = entry.split_once(':').expect("name:kind=value");
            let (kind, value) = rest.split_once('=').expect("kind=value");
            let (map, kind) = match kind {
                "number" => ("", "float"),
                "object" => (",\"map\":\"object\"", "string"),
                other => ("", other),
            };
            format!(
                "{{\"name\":{},\"type\":{},\"value\":{}{map}}}",
                json_string(name),
                json_string(kind),
                json_string(value)
            )
        })
        .collect();
    format!("[{}]", entries.join(","))
}

/// The `"text"` of a successful response.
fn result_text(response: &str) -> Option<&str> {
    if !response.starts_with("{\"ok\":true") {
        return None;
    }
    let start = response.rfind("\"text\":\"")? + "\"text\":\"".len();
    let end = start + response[start..].find('"')?;
    Some(&response[start..end])
}

#[test]
fn shared_variable_equality_table() {
    let table = include_str!("../../../src/test/resources/variable-equality/cases.tsv");
    let mut failures = Vec::new();
    let mut rows = 0;
    for row in table
        .lines()
        .filter(|r| !r.is_empty() && !r.starts_with('#'))
    {
        let fields: Vec<&str> = row.split('\t').collect();
        assert_eq!(fields.len(), 4, "{row}");
        let (id, formula, variables, expected) = (fields[0], fields[1], fields[2], fields[3]);
        let formula = formula.replace("\\n", "\n");
        let expected = format!("{:.1}", expected.parse::<f32>().expect("expected number"));
        let request = format!(
            "{{\"formula\":{},\"variables\":{}}}",
            json_string(&formula),
            variables_json(variables)
        );
        for (engine, response) in [
            ("eval-context", eval_context_json(&request)),
            ("eval-context --trace", eval_trace_json(&request)),
        ] {
            if result_text(&response.json) != Some(expected.as_str()) {
                failures.push(format!(
                    "{id} [{engine}] {formula:?} ({variables}) expected {expected}: {}",
                    response.json.chars().take(300).collect::<String>()
                ));
            }
        }
        rows += 1;
    }
    assert!(rows > 30, "the shared table has {rows} rows");
    assert!(
        failures.is_empty(),
        "{} mismatches:\n{}",
        failures.len(),
        failures.join("\n")
    );
}
