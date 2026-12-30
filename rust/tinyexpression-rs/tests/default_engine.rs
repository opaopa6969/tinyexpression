//! #290: the type-neutral reading is the default, `ubnfc` (the typed grammar, the default before)
//! is the way back.
//!
//! - The formulas of #284's table (`src/test/resources/newly-readable/cases.tsv`, shared with the
//!   Java `NewlyReadableAllBackendsTest`) read and answer right by default, and `ubnfc` rejects them.
//! - The expected set of a syntax error spells the words out the way the typed grammar did, so
//!   messages and the playground's completion keep them.

use std::path::Path;

use tinyexpression_rs::{api, parse, P4Engine};

fn cases() -> Vec<[String; 5]> {
    let path = Path::new(env!("CARGO_MANIFEST_DIR"))
        .join("../../src/test/resources/newly-readable/cases.tsv");
    std::fs::read_to_string(path)
        .expect("cases.tsv")
        .lines()
        .filter(|line| !line.is_empty() && !line.starts_with('#'))
        .map(|line| {
            let fields: Vec<String> = line.split('\t').map(str::to_owned).collect();
            fields.try_into().unwrap_or_else(|_| panic!("{line}"))
        })
        .collect()
}

fn json_string(text: &str) -> String {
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
fn variables(spec: &str) -> String {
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

/// Rust has no Java classes: the externals answer with the value Java computes from the argument.
fn externals(expected: &str) -> String {
    let class = "org.unlaxer.tinyexpression.NewlyReadableExternals";
    ["greet", "check"]
        .iter()
        .map(|method| {
            format!(
                "{{\"class\":\"{class}\",\"method\":\"{method}\",\"arity\":1,\
                 \"result\":{{\"type\":\"float\",\"value\":\"{expected}\"}}}}"
            )
        })
        .collect::<Vec<_>>()
        .join(",")
}

fn request(case: &[String; 5], engine: Option<&str>) -> api::Response {
    let [_, formula, result_type, spec, expected] = case;
    let engine = engine
        .map(|name| format!(",\"p4Engine\":\"{name}\""))
        .unwrap_or_default();
    api::eval_context_json(&format!(
        "{{\"formula\":{},\"resultType\":\"{result_type}\"{engine},\"variables\":{},\
         \"externals\":[{}]}}",
        json_string(formula),
        variables(spec),
        if formula.starts_with("external ") {
            externals(expected)
        } else {
            String::new()
        }
    ))
}

#[test]
fn the_default_is_type_neutral() {
    assert_eq!(P4Engine::default(), P4Engine::TypeNeutral);
    assert!(parse("if($vip){$name + '様'}else{$name}").is_ok());
}

#[test]
fn the_table_of_284_reads_and_answers_right_by_default() {
    let cases = cases();
    assert!(cases.len() >= 14);
    for case in &cases {
        let answer = request(case, None);
        assert_eq!(answer.exit_code, 0, "{}: {}", case[0], answer.json);
        let expected = &case[4];
        let text = match case[2].as_str() {
            "float" => format!("\"text\":\"{}\"", format_float(expected)),
            "string" => format!("\"text\":{}", json_string(expected)),
            _ => format!("\"text\":\"{expected}\""),
        };
        assert!(
            answer.json.contains(&text),
            "{}: {} in {}",
            case[0],
            text,
            answer.json
        );
    }
}

/// Java's `Float.toString` of a whole number.
fn format_float(value: &str) -> String {
    format!("{value}.0")
}

#[test]
fn ubnfc_is_the_way_back_and_rejects_them() {
    for case in &cases() {
        let answer = request(case, Some("ubnfc"));
        assert_eq!(answer.exit_code, 3, "{}: {}", case[0], answer.json);
        assert!(
            answer.json.contains("\"stage\":\"create\""),
            "{}",
            answer.json
        );
    }
}

fn expected(source: &str) -> Vec<String> {
    let response = api::check_json(source);
    let json = response.json;
    let start = json.find("\"expected\":[").expect(&json) + "\"expected\":[".len();
    let end = start + json[start..].find(']').unwrap();
    json[start..end]
        .split(',')
        .map(|word| word.trim_matches('"').to_owned())
        .collect()
}

#[test]
fn syntax_errors_spell_the_words_the_typed_grammar_spelled() {
    for (source, words) in [
        (
            "1 + ",
            &[
                "sin",
                "toUpperCase",
                "not",
                "true",
                "false",
                "$",
                "NUMBER",
                "STRING",
            ][..],
        ),
        ("if(1>0){1", &[".trim", ".length", ".in", "+", "}"][..]),
        (
            "$s.",
            &["as", "number", "String", ".toUpperCase", ".in"][..],
        ),
        (
            "external ",
            &["returning", "number", "boolean", ":", "IDENTIFIER"][..],
        ),
        ("inDayTimeRange(", &["MONDAY", "SUNDAY", "$"][..]),
        ("if(inDayTimeRange(MONDAY,10,", &["WEDNESDAY", "NUMBER"][..]),
    ] {
        let expected = expected(source);
        for word in words {
            assert!(
                expected.contains(&(*word).to_owned()),
                "{source}: {word} in {expected:?}"
            );
        }
        for token in [
            "BARE_NAME",
            "TRUTH",
            "MEMBER",
            "IN",
            "AS",
            "TYPE_WORD",
            "RETURN_TYPE_WORD",
            "CALLEE",
        ] {
            assert!(
                !expected.contains(&token.to_owned()),
                "{source}: {token} in {expected:?}"
            );
        }
    }
    assert!(!expected("1 + ").contains(&"MONDAY".to_owned()));
}
