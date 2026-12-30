//! The type-neutral reading (issue #289) against the default one: the same tree - nodes, fields,
//! values and positions - for every formula the default accepts, and still a rejection for what
//! it rejects, except the formulas `corpus.jsonl` marks as newly readable.
//!
//! `TYPE_NEUTRAL_CORPUS=<file.jsonl>` adds a larger corpus (`experiments/type-neutral/run.sh`).

use std::path::Path;

use tinyexpression_rs::type_neutral::{parse_without, HiddenRule};
use tinyexpression_rs::{parse, parse_with_engine, Ast, P4Engine};

fn neutral(source: &str) -> Option<Ast> {
    parse_with_engine(source, P4Engine::TypeNeutral).ok()
}

/// The strings of `"key":"..."` fields in a JSON Lines file, through the crate's own reader.
fn texts(path: &Path) -> Vec<(String, bool)> {
    std::fs::read_to_string(path)
        .unwrap_or_else(|error| panic!("{}: {error}", path.display()))
        .lines()
        .filter(|line| !line.is_empty())
        .map(|line| (json_text(line), line.contains("\"new\":true")))
        .collect()
}

/// The value of the `text` field (the corpora are written by Python's `json.dumps`).
fn json_text(line: &str) -> String {
    let start = line.find("\"text\":").expect("a text field") + 7;
    let mut chars = line[start..].trim_start().chars();
    assert_eq!(chars.next(), Some('"'));
    let mut units: Vec<u16> = Vec::new();
    loop {
        match chars.next().expect("an open string") {
            '"' => return String::from_utf16(&units).expect("valid UTF-16"),
            '\\' => match chars.next().expect("an escape") {
                'n' => units.push(10),
                't' => units.push(9),
                'r' => units.push(13),
                'b' => units.push(8),
                'f' => units.push(12),
                'u' => {
                    let hex: String = chars.by_ref().take(4).collect();
                    units.push(u16::from_str_radix(&hex, 16).unwrap());
                }
                other => units.push(other as u16),
            },
            other => units.extend(other.encode_utf16(&mut [0; 2]).iter()),
        }
    }
}

fn file(relative: &str) -> std::path::PathBuf {
    Path::new(env!("CARGO_MANIFEST_DIR"))
        .join("tests")
        .join(relative)
}

#[test]
fn every_formula_of_the_java_golden_reads_as_the_same_tree() {
    let formulas = texts(&file("java-diff/golden/formulas.jsonl"));
    assert_eq!(formulas.len(), 953);
    let mut typed_errors = 0;
    for (source, _) in &formulas {
        match parse(source) {
            Ok(expected) => assert_same(source, neutral(source), &expected),
            // Mixed explicit hints: both readings end in the same type error.
            Err(expected) => {
                typed_errors += 1;
                let error = parse_with_engine(source, P4Engine::TypeNeutral).unwrap_err();
                assert_eq!(error, expected, "{source}");
            }
        }
    }
    println!("{typed_errors} of 953 end in a type error with both readings");
}

/// Trees are compared whole, including the positions `canonical_json` does not print; a failure
/// shows only where the two first differ.
fn assert_same(source: &str, later: Option<Ast>, expected: &Ast) {
    let Some(later) = later else {
        panic!("the type-neutral reading rejects {source}");
    };
    if later == *expected {
        return;
    }
    let (later, expected) = (format!("{later:?}"), format!("{expected:?}"));
    let same = later
        .char_indices()
        .zip(expected.chars())
        .find(|((_, a), b)| a != b)
        .map_or(0, |((at, _), _)| at);
    let near = |text: &str| -> String {
        let from = same.saturating_sub(80);
        text.chars().skip(from).take(200).collect()
    };
    panic!(
        "different trees for {source}\n later: {}\n today: {}",
        near(&later),
        near(&expected)
    );
}

/// Returns (same tree, newly readable, rejected by both).
fn compare(formulas: &[(String, bool)], marked: bool) -> [usize; 3] {
    let mut counts = [0; 3];
    for (source, new) in formulas {
        let later = neutral(source);
        match (parse(source).ok(), later) {
            (Some(expected), later) => {
                assert_same(source, later, &expected);
                counts[0] += 1;
            }
            (None, Some(_)) => {
                assert!(!marked || *new, "newly readable, but not marked: {source}");
                counts[1] += 1;
            }
            (None, None) => {
                assert!(!marked || !*new, "marked as newly readable: {source}");
                counts[2] += 1;
            }
        }
    }
    println!(
        "{} formulas: same tree {}, newly readable {}, rejected by both {}",
        formulas.len(),
        counts[0],
        counts[1],
        counts[2]
    );
    counts
}

#[test]
fn generated_mixed_and_rejected_formulas_agree() {
    let counts = compare(&texts(&file("type-neutral/corpus.jsonl")), true);
    assert!(counts.iter().all(|count| *count > 100), "{counts:?}");
    if let Some(path) = std::env::var_os("TYPE_NEUTRAL_CORPUS") {
        compare(&texts(Path::new(&path)), false);
    }
}

#[test]
fn each_hidden_rule_decides_the_trees_issue_284_counted() {
    let formulas = texts(&file("java-diff/golden/formulas.jsonl"));
    let expected = [386, 15, 8, 7, 5, 36];
    for (rule, expected) in HiddenRule::ALL.into_iter().zip(expected) {
        let changed = formulas
            .iter()
            .filter(|(source, _)| {
                parse(source).ok().map(|tree| tree.canonical_json())
                    != parse_without(source, rule)
                        .ok()
                        .map(|tree| tree.canonical_json())
            })
            .count();
        assert_eq!(changed, expected, "{}", rule.name());
    }
}
