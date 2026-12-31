//! The type-neutral reading (issue #289, the default since #290) against the typed one (`ubnfc`,
//! the default before).
//!
//! - With the hidden rules as the typed grammar had them ([`parse_with_old_rules`]) it gives the
//!   same tree - nodes, fields, values and positions - for every formula the typed reading accepts,
//!   and still rejects what that rejects, except the formulas `corpus.jsonl` marks as newly
//!   readable.
//! - The rules issue #291 changed change exactly the formulas listed in `changed-291.jsonl`.
//!   `TYPE_NEUTRAL_WRITE=1` rewrites the list.
//!
//! `TYPE_NEUTRAL_CORPUS=<file.jsonl>` adds a larger corpus (`experiments/type-neutral/run.sh`).

use std::path::Path;

#[path = "type-neutral/jsonl.rs"]
mod jsonl;
use jsonl::texts;

use tinyexpression_rs::formula_info::{self, LoaderOptions};
use tinyexpression_rs::runtime::{
    Context, ContextClock, Host, NoExternals, Options, Program, ResultType, XorShiftRandom,
};
use tinyexpression_rs::type_neutral::{parse_with_old_rules, type_notes, HiddenRule};
use tinyexpression_rs::{api, parse_with_engine, Ast, FrontendError, P4Engine, Value};

/// The typed reading, the default before #290.
fn today(source: &str) -> Result<Ast, FrontendError> {
    parse_with_engine(source, P4Engine::Ubnfc)
}

fn neutral(source: &str) -> Option<Ast> {
    parse_with_engine(source, P4Engine::TypeNeutral).ok()
}

/// The type-neutral reading before issue #291.
fn old_rules(source: &str) -> Option<Ast> {
    parse_with_old_rules(source, &HiddenRule::ALL).ok()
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
        match today(source) {
            Ok(expected) => assert_eq!(difference(source, old_rules(source), &expected), None),
            // Mixed explicit hints: both readings end in the same type error.
            Err(expected) => {
                typed_errors += 1;
                let error = parse_with_old_rules(source, &HiddenRule::ALL).unwrap_err();
                assert_eq!(error, expected, "{source}");
            }
        }
    }
    println!("{typed_errors} of 953 end in a type error with both readings");
}

/// Trees are compared whole, including the positions `canonical_json` does not print; a failure
/// shows only where the two first differ.
fn difference(source: &str, later: Option<Ast>, expected: &Ast) -> Option<String> {
    let Some(later) = later else {
        return Some(format!("the type-neutral reading rejects {source}"));
    };
    if later == *expected {
        return None;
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
    Some(format!(
        "different trees for {source}\n later: {}\n today: {}",
        near(&later),
        near(&expected)
    ))
}

/// Returns (same tree, newly readable, rejected by both).
fn compare(formulas: &[(String, bool)], marked: bool) -> [usize; 3] {
    let mut counts = [0; 3];
    let mut problems = Vec::new();
    for (source, new) in formulas {
        let kind = match (today(source).ok(), old_rules(source)) {
            (Some(expected), later) => {
                problems.extend(difference(source, later, &expected));
                0
            }
            (None, Some(_)) => 1,
            (None, None) => 2,
        };
        counts[kind] += 1;
        if marked && (kind == 1) != *new {
            problems.push(format!(
                "newly readable: {}, marked: {new}: {source}",
                kind == 1
            ));
        }
    }
    println!(
        "{} formulas: same tree {}, newly readable {}, rejected by both {}",
        formulas.len(),
        counts[0],
        counts[1],
        counts[2]
    );
    let shown: Vec<_> = problems.iter().take(20).map(String::as_str).collect();
    assert!(
        problems.is_empty(),
        "{} problems:\n{}",
        problems.len(),
        shown.join("\n")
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

/// What a change of rules does to one formula.
fn change(before: &Option<Ast>, after: &Option<Ast>) -> Option<&'static str> {
    match (before, after) {
        (Some(before), Some(after)) => (before != after).then_some("tree"),
        (Some(_), None) => Some("rejected"),
        (None, Some(_)) => Some("readable"),
        (None, None) => None,
    }
}

fn quoted(text: &str) -> String {
    let mut out = String::from("\"");
    for c in text.chars() {
        match c {
            '"' | '\\' => out.extend(['\\', c]),
            '\n' => out.push_str("\\n"),
            '\t' => out.push_str("\\t"),
            c if (c as u32) < 32 => out.push_str(&format!("\\u{:04x}", c as u32)),
            c => out.push(c),
        }
    }
    out.push('"');
    out
}

/// Issue #291: every formula whose tree changed, how, and through which rules.
#[test]
fn the_rules_of_291_change_exactly_the_listed_formulas() {
    let mut lines = Vec::new();
    for from in [
        "java-diff/golden/formulas.jsonl",
        "type-neutral/corpus.jsonl",
    ] {
        for (source, _) in texts(&file(from)) {
            let now = neutral(&source);
            let Some(kind) = change(&old_rules(&source), &now) else {
                continue;
            };
            let rules: Vec<_> = HiddenRule::ALL
                .into_iter()
                .filter(|rule| {
                    change(&parse_with_old_rules(&source, &[*rule]).ok(), &now).is_some()
                })
                .map(|rule| format!("\"{}\"", rule.name()))
                .collect();
            // #291 rejects nothing that was readable.
            assert_ne!(kind, "rejected", "{source}");
            lines.push(format!(
                "{{\"text\":{},\"change\":\"{kind}\",\"golden\":{},\"rules\":[{}]}}\n",
                quoted(&source),
                from.contains("golden"),
                rules.join(",")
            ));
        }
    }
    let list = file("type-neutral/changed-291.jsonl");
    let lines = lines.concat();
    if std::env::var_os("TYPE_NEUTRAL_WRITE").is_some() {
        std::fs::write(&list, &lines).unwrap();
    }
    let expected = std::fs::read_to_string(&list).unwrap();
    for (line, expected) in lines.lines().zip(expected.lines()) {
        assert_eq!(line, expected);
    }
    assert_eq!(lines.lines().count(), expected.lines().count());
}

/// The evaluators start from the root [`Program`] selects, so equal roots mean equal answers. The
/// formulas `changed-291.jsonl` lists are compared by their answers (`java_differential.rs`,
/// `type_decisions.rs`).
#[test]
fn programs_select_the_same_root_for_every_result_type() {
    let root = |source: &str, result_type, engine| {
        Program::new(source, Options::new(result_type).with_engine(engine))
            .map(|program| program.root().cloned())
            .map_err(|error| (error.kind, error.message))
    };
    let changed = texts(&file("type-neutral/changed-291.jsonl"));
    for (source, _) in texts(&file("java-diff/golden/formulas.jsonl")) {
        if changed.iter().any(|(text, _)| *text == source) {
            continue;
        }
        for of in [
            ResultType::Float,
            ResultType::String,
            ResultType::Boolean,
            ResultType::Object,
        ] {
            let today = root(&source, of, P4Engine::Ubnfc);
            let later = root(&source, of, P4Engine::TypeNeutral);
            assert!(today == later, "{of:?} {source}");
        }
    }
}

/// The formulas of issue #284's table, which the typed reading rejects.
#[test]
fn formulas_that_start_with_a_variable_are_readable_everywhere() {
    let mut context = Context::new();
    context.set_boolean("vip", true);
    context.set_string("name", "Aki");
    context.set_string("a", "x");
    context.set_string("b", " x ");
    context.set_float("price", 5.0);
    for (source, of, expected) in [
        (
            "if($vip){$name + '様'}else{$name}",
            ResultType::String,
            Value::String("Aki様".to_owned()),
        ),
        (
            "if($a == $b.trim()){1}else{0}",
            ResultType::Float,
            Value::Number(1.0),
        ),
        (
            "if($a == $b + 'x'){1}else{0}",
            ResultType::Float,
            Value::Number(0.0),
        ),
        (
            "if($vip){$price > 0 & $price < 10}else{false}",
            ResultType::Boolean,
            Value::Boolean(true),
        ),
    ] {
        assert!(today(source).is_err(), "{source}");
        let program =
            Program::new(source, Options::new(of).with_engine(P4Engine::TypeNeutral)).unwrap();
        let mut externals = NoExternals;
        let mut random = XorShiftRandom::new(1);
        let mut host = Host {
            external: &mut externals,
            clock: &ContextClock,
            random: &mut random,
        };
        assert_eq!(
            program.eval_tree(&mut context, &mut host),
            Ok(expected.clone()),
            "{source}"
        );
        assert_eq!(
            program.compile().eval(&mut context, &mut host),
            Ok(expected),
            "{source}"
        );
    }
    for source in [
        "external greet($first + ' ' + $last)",
        "external check($hour > 0 & $hour < 5)",
    ] {
        assert!(
            today(source).is_err() && neutral(source).is_some(),
            "{source}"
        );
    }
}

/// Common mistakes: where each reading points. A type error names the wrong expression.
#[test]
fn errors_point_at_the_mistake() {
    let place = |source: &str, engine| match parse_with_engine(source, engine).unwrap_err() {
        FrontendError::Parse(diagnostic) => ("syntax", diagnostic.farthest.offset),
        FrontendError::TypeMismatch { span, .. } => ("type", span.start),
        other => panic!("{source}: {other}"),
    };
    for line in include_str!("type-neutral/errors.tsv")
        .lines()
        .filter(|line| !line.starts_with('#'))
    {
        let fields: Vec<_> = line.split('\t').collect();
        let [source, today, kind, later] = fields[..] else {
            panic!("{line}");
        };
        assert_eq!(
            place(source, P4Engine::Ubnfc),
            ("syntax", today.parse().unwrap()),
            "{source}"
        );
        assert_eq!(
            place(source, P4Engine::TypeNeutral),
            (kind, later.parse().unwrap()),
            "{source}"
        );
    }
}

#[test]
fn documents_and_requests_choose_the_reading_by_p4_engine() {
    let document = |field: &str| {
        format!("{field}calculatorName:one\nresultType:string\nformula:\nif(true){{$name + '様'}}else{{''}}\n")
    };
    let load = |field: &str| formula_info::load(&document(field), &LoaderOptions::java_tests());
    assert!(load("p4Engine:type-neutral\n").is_ok());
    // #290: the default; `ubnfc` and the Java-only `classic` (alias `legacy`) read the typed way.
    assert!(load("").is_ok());
    assert!(load("p4Engine:ubnfc\n").is_err());
    assert!(load("p4Engine:classic\n").is_err());
    assert!(load("p4Engine:legacy\n").is_err());
    assert!(load("p4Engine:antlr\n").is_ok());

    let request = |engine: &str| {
        api::eval_context_json(&format!(
            "{{\"formula\":\"if(true){{$name + '様'}}else{{''}}\",\"resultType\":\"string\"{engine},\
             \"variables\":[{{\"name\":\"name\",\"type\":\"string\",\"value\":\"Aki\"}}]}}"
        ))
    };
    let answer = request(",\"p4Engine\":\"type-neutral\"");
    assert_eq!(answer.exit_code, 0, "{}", answer.json);
    assert!(answer.json.contains("Aki様"), "{}", answer.json);
    assert_eq!(request("").exit_code, 0);
    assert_eq!(request(",\"p4Engine\":\"ubnfc\"").exit_code, 3);
    assert_eq!(request(",\"p4Engine\":\"antlr\"").exit_code, 2);
}

#[test]
fn the_cli_takes_the_engine_before_the_file() {
    let run = |arguments: &[&str]| {
        let path = std::env::temp_dir().join(format!("type-neutral-{}.tiny", std::process::id()));
        std::fs::write(&path, "if(1 > 0){$n + 1 > 0 & true}else{false}").unwrap();
        let output = std::process::Command::new(env!("CARGO_BIN_EXE_tinyexpression"))
            .args(arguments)
            .arg(&path)
            .output()
            .unwrap();
        std::fs::remove_file(&path).unwrap();
        output.status.code()
    };
    assert_eq!(run(&["check"]), Some(0));
    assert_eq!(run(&["check", "--p4-engine", "ubnfc"]), Some(3));
    assert_eq!(run(&["check", "--p4-engine", "type-neutral"]), Some(0));
    assert_eq!(run(&["parse", "--p4-engine", "type-neutral"]), Some(0));
    assert_eq!(run(&["check", "--p4-engine", "antlr"]), Some(2));
}

/// The generated parsers stop building a tree when it has used 256 KiB of stack, so the limit
/// moves with the compiler's frame sizes (56 to 170 levels today). Nine tenths of the default
/// reading's limit must stay readable; most shapes go twice as deep.
#[test]
fn nesting_is_not_more_limited_than_today() {
    let nested = |(open, inner, close): (&str, &str, &str), depth: usize| {
        format!("{}{inner}{}", open.repeat(depth), close.repeat(depth))
    };
    for shape in [
        ("(", "1", ")"),
        ("(", "'a'", ")"),
        ("(", "true", ")"),
        ("if(true){", "1", "}else{0}"),
        ("if(true){1}else{", "1", "}"),
        ("if(", "true", "){true}else{false}"),
        ("max(", "1", ")"),
        ("trim(", "'a'", ")"),
        ("not(", "true", ")"),
        ("call f(", "1", ")"),
        ("(true?", "1", ":0)"),
        ("match{true->", "1", ",default->0}"),
    ] {
        let deepest = (1..400)
            .take_while(|depth| today(&nested(shape, *depth)).is_ok())
            .last()
            .unwrap();
        let depth = deepest * 9 / 10;
        assert!(
            neutral(&nested(shape, depth)).is_some(),
            "{shape:?} at {depth}"
        );
    }
}
