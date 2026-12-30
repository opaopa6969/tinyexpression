//! Issue #283: a return-type word is a type only when no identifier character follows it, so
//! `external numberOf(1)` calls `numberOf` instead of a number external named `Of`. The fixture
//! is shared with the Java `P4ReturnTypeWordBoundaryTest`.

use tinyexpression_rs::json_string;
use tinyexpression_rs::parse;
use tinyexpression_rs::runtime::{
    calculator_result, Context, ContextClock, ExternalCall, ExternalError, ExternalHost, Host,
    Options, Program, ResultType, Variables, XorShiftRandom,
};
use tinyexpression_rs::Value;

fn rows(kind: &str) -> Vec<Vec<&'static str>> {
    include_str!("fixtures/return-type-word-boundary.tsv")
        .lines()
        .filter(|line| !line.is_empty() && !line.starts_with('#'))
        .map(|line| line.split('\t').collect::<Vec<_>>())
        .filter(|fields| fields[0] == kind)
        .collect()
}

/// The canonical JSON fragment of an invocation's type, qualifier and name.
fn invocation_fragment(ast_type: &str, class_name: &str, name: &str) -> String {
    let qualifier = match class_name.split_once('.') {
        None if class_name == "-" => "null".to_owned(),
        None => panic!("a class name in the fixture is dotted: {class_name}"),
        Some((head, tail)) => {
            let tail: Vec<_> = tail.split('.').map(json_string).collect();
            format!(
                "{{\"type\":\"QualifiedNameExpr\",\"span\":[SPAN],\"fields\":{{\"head\":{},\"tail\":[{}]}}}}",
                json_string(head),
                tail.join(",")
            )
        }
    };
    format!(
        "{{\"type\":\"{ast_type}\",\"span\":[SPAN],\"fields\":{{\"className\":{qualifier},\"name\":{},",
        json_string(name)
    )
}

/// Spans are not what this test is about: blank them so the fragments compare structure.
fn without_spans(json: &str) -> String {
    let mut out = String::with_capacity(json.len());
    let mut rest = json;
    while let Some(at) = rest.find("\"span\":[") {
        let start = at + "\"span\":[".len();
        out.push_str(&rest[..start]);
        out.push_str("SPAN");
        let end = start + rest[start..].find(']').expect("closed span");
        rest = &rest[end..];
    }
    out.push_str(rest);
    out
}

#[test]
fn a_type_word_followed_by_an_identifier_character_is_part_of_the_name() {
    let rows = rows("external");
    assert!(rows.len() >= 3, "the issue table rows are in the fixture");
    for fields in rows {
        assert_eq!(fields.len(), 6, "{fields:?}");
        let (id, source) = (fields[1], fields[2]);
        let ast = parse(source).unwrap_or_else(|error| panic!("{id}: {error}"));
        let json = without_spans(&ast.canonical_json());
        let expected = invocation_fragment(fields[3], fields[4], fields[5]);
        assert!(
            json.contains(&expected),
            "{id}: expected {expected}\n in {json}"
        );
        assert_eq!(
            json.matches("Invocation").count(),
            1,
            "{id}: exactly one invocation"
        );
    }
}

#[test]
fn an_untyped_boolean_or_string_external_is_rejected_instead_of_split() {
    for fields in rows("rejected") {
        assert_eq!(fields.len(), 4, "{fields:?}");
        let (id, source, split) = (fields[1], fields[2], fields[3]);
        match parse(source) {
            Err(_) => {}
            Ok(ast) => panic!(
                "{id}: must be rejected like an untyped `external flag(1)`, not read as `{split}`: {}",
                ast.canonical_json()
            ),
        }
    }
}

#[test]
fn a_comment_after_a_parameter_type_is_not_part_of_the_type() {
    for fields in rows("param") {
        assert_eq!(fields.len(), 4, "{fields:?}");
        let (id, source) = (fields[1], fields[2]);
        let json = parse(source)
            .unwrap_or_else(|error| panic!("{id}: {error}"))
            .canonical_json();
        let types: Vec<_> = json
            .match_indices("\"type\":\"MethodParameterExpr\"")
            .map(|(at, _)| {
                // {"type":"MethodParameterExpr","span":[..],"fields":{"paramName":..,"type":..}}
                let fields = &json[at + json[at..].find("\"fields\":{").unwrap()..];
                let fields = &fields[..fields.find('}').unwrap()];
                let value = &fields[fields.find("\"type\":").unwrap() + "\"type\":".len()..];
                value.to_owned()
            })
            .collect();
        let expected: Vec<_> = fields[3].split(',').map(json_string).collect();
        assert_eq!(types, expected, "{id}: {json}");
    }
}

struct Named;

impl ExternalHost for Named {
    fn class_exists(&self, class_name: &str) -> bool {
        class_name == "org.example.Rates"
    }

    fn invoke(
        &mut self,
        call: &ExternalCall<'_>,
        _variables: &dyn Variables,
    ) -> Result<Value, ExternalError> {
        match (call.method_name, call.args) {
            ("numberOf", [Value::Number(v)]) => Ok(Value::Number(v + 0.5)),
            _ => Err(ExternalError::MethodNotFound),
        }
    }
}

#[test]
fn an_imported_alias_that_starts_with_a_type_word_is_called() {
    // The issue: this failed with "External target is not imported: Of".
    let program = Program::new(
        "import org.example.Rates#numberOf as numberOf;\nexternal numberOf(1)",
        Options::new(ResultType::Float),
    )
    .unwrap();
    let mut random = XorShiftRandom::new(3);
    let mut host = Named;
    let tree = {
        let mut host = Host {
            external: &mut host,
            clock: &ContextClock,
            random: &mut random,
        };
        calculator_result(program.eval_tree(&mut Context::new(), &mut host))
    };
    assert_eq!(tree, Ok(Value::Number(1.5)), "tree evaluator");
    let compiled = program.compile();
    let mut host = Host {
        external: &mut host,
        clock: &ContextClock,
        random: &mut random,
    };
    assert_eq!(
        calculator_result(compiled.eval(&mut Context::new(), &mut host)),
        Ok(Value::Number(1.5)),
        "compiled evaluator"
    );
}
