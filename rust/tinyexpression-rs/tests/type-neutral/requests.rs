//! The tables Java shares (`src/test/resources`), as `eval-context` requests.

use std::path::Path;

/// The rows of a tab-separated table without its comments.
pub fn rows<const N: usize>(table: &str) -> Vec<[String; N]> {
    let path = Path::new(env!("CARGO_MANIFEST_DIR"))
        .join("../../src/test/resources")
        .join(table);
    std::fs::read_to_string(&path)
        .unwrap_or_else(|error| panic!("{}: {error}", path.display()))
        .lines()
        .filter(|line| !line.is_empty() && !line.starts_with('#'))
        .map(|line| {
            let fields: Vec<String> = line.split('\t').map(str::to_owned).collect();
            fields.try_into().unwrap_or_else(|_| panic!("{line}"))
        })
        .collect()
}

pub fn json_string(text: &str) -> String {
    let mut out = String::from("\"");
    for c in text.chars() {
        match c {
            '"' => out.push_str("\\\""),
            '\\' => out.push_str("\\\\"),
            c => out.push(c),
        }
    }
    out.push('"');
    out
}

/// `name:kind=value,...` as the request's `variables`.
pub fn variables(spec: &str) -> String {
    if spec == "-" {
        return "[]".to_owned();
    }
    let entries: Vec<String> = spec
        .split(',')
        .map(|entry| {
            let (name, rest) = entry.split_once(':').unwrap();
            let (kind, value) = rest.split_once('=').unwrap();
            let kind = if kind == "number" { "float" } else { kind };
            format!(
                "{{\"name\":{},\"type\":\"{kind}\",\"value\":{}}}",
                json_string(name),
                json_string(value)
            )
        })
        .collect();
    format!("[{}]", entries.join(","))
}
