//! `if` inside a branch of another `if` (issue #303), the Rust half of the shared table
//! `src/test/resources/nested-if/cases.tsv` (repository root). The Java
//! `NestedIfAllBackendsTest` evaluates the same rows with the six Java execution backends.
//!
//! Every row is evaluated with `eval-context` (the closure compiler) and `eval-context --trace`
//! (the tree walker).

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

/// The `"text"` of a successful response (the first one; the trace has its own for every node).
fn result_text(response: &str) -> Option<&str> {
    if !response.starts_with("{\"ok\":true") {
        return None;
    }
    let start = response.find("\"text\":\"")? + "\"text\":\"".len();
    let end = start + response[start..].find('"')?;
    Some(&response[start..end])
}

#[test]
fn shared_nested_if_table() {
    let table = include_str!("../../../src/test/resources/nested-if/cases.tsv");
    let mut failures = Vec::new();
    let mut rows = 0;
    for row in table
        .lines()
        .filter(|r| !r.is_empty() && !r.starts_with('#'))
    {
        let fields: Vec<&str> = row.split('\t').collect();
        let (id, result_type, formula, variables) = (fields[0], fields[1], fields[2], fields[3]);
        let expected = match result_type {
            "string" | "boolean" => fields[4].to_owned(),
            _ => format!("{:.1}", fields[4].parse::<f32>().expect("expected number")),
        };
        let request = format!(
            "{{\"formula\":{},\"resultType\":\"{result_type}\",\"variables\":{}}}",
            json_string(formula),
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
    assert!(rows > 50, "the shared table has {rows} rows");
    assert!(
        failures.is_empty(),
        "{} mismatches:\n{}",
        failures.len(),
        failures.join("\n")
    );
}

/// A branch of an `if` inside a condition keeps the kind of its value (issue #306). The reading
/// `ubnfc` maps an `if` in a branch to a number whatever it gives, and the default reading does the
/// same when a branch is a variable without a type. Same rows as the Java
/// `NestedIfAllBackendsTest.astEvaluatorsKeepTheKindOfNestedIfInsideACondition`.
#[test]
fn nested_if_inside_a_condition_keeps_its_kind() {
    let mut failures = Vec::new();
    for (formula, expected) in [
        (
            "if(if($c){if(false){true}else{false}}else{true}){1}else{0}",
            "0.0",
        ),
        (
            "if('d' == if($c){if(false){'s'}else{'d'}}else{''}){1}else{0}",
            "1.0",
        ),
        (
            "if(if($c){if(true){$b}else{false}}else{false}){1}else{0}",
            "1.0",
        ),
        (
            "(if($c){if(true){$b}else{false}}else{false} ? 1 : 0)",
            "1.0",
        ),
        (
            "match{if($c){if(true){$b}else{false}}else{false} -> 1, default -> 0}",
            "1.0",
        ),
        // The argument of a function is still read as a number.
        (
            "if(min(if($c){if(true){$t}else{1}}else{1}, 9) > 4){1}else{0}",
            "1.0",
        ),
    ] {
        for engine in ["type-neutral", "ubnfc"] {
            let request = format!(
                "{{\"formula\":{},\"resultType\":\"float\",\"p4Engine\":\"{engine}\",\"variables\":{}}}",
                json_string(formula),
                variables_json("c:boolean=true,b:boolean=true,t:string=5")
            );
            for response in [eval_context_json(&request), eval_trace_json(&request)] {
                if result_text(&response.json) != Some(expected) {
                    failures.push(format!("[{engine}] {formula}: {}", response.json));
                }
            }
        }
    }
    assert!(failures.is_empty(), "{}", failures.join("\n"));
}
