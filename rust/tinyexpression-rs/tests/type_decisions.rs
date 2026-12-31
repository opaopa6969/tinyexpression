//! #291: what the type decisions of the type-neutral reading answer
//! (`src/test/resources/type-decisions/cases.tsv`, shared with the Java
//! `TypeDecisionsAllBackendsTest`), and where the reading says that it assumed a type
//! (`type-neutral/notes.tsv`, shared with the Java `TypeNeutralReaderTest`).

#[path = "type-neutral/requests.rs"]
mod requests;
use requests::{json_string, rows, variables};

use tinyexpression_rs::type_neutral::type_notes;
use tinyexpression_rs::{api, P4Engine};

fn answer(row: &[String; 8], engine: P4Engine) -> String {
    let [_, formula, result_type, spec, ..] = row;
    // The Java stub: 1 for true, 0 for false; the only call in the table passes false.
    let external = "{\"class\":\"org.unlaxer.tinyexpression.NewlyReadableExternals\",\
                    \"method\":\"check\",\"arity\":1,\
                    \"result\":{\"type\":\"float\",\"value\":\"0\"}}";
    let response = api::eval_context_json(&format!(
        "{{\"formula\":{},\"resultType\":\"{result_type}\",\"p4Engine\":\"{}\",\
         \"variables\":{},\"externals\":[{external}]}}",
        json_string(formula),
        engine.name(),
        variables(spec),
    ));
    if response.exit_code != 0 {
        return "failed".to_owned();
    }
    let text = response.json.split("\"text\":\"").nth(1).unwrap();
    let text = text.split('"').next().unwrap();
    // Java's `Float.toString` of a whole number.
    if result_type == "float" {
        text.trim_end_matches(".0").to_owned()
    } else {
        text.to_owned()
    }
}

#[test]
fn the_table_answers_as_the_java_ast_backends() {
    let rows: Vec<[String; 8]> = rows("type-decisions/cases.tsv");
    assert!(rows.len() > 30);
    for row in &rows {
        assert_eq!(answer(row, P4Engine::TypeNeutral), row[4], "{}", row[0]);
        let before = if row[7] == "=" { &row[4] } else { &row[7] };
        // The stub answers whatever the argument is; Java fails to evaluate it.
        if row[0] != "argument-eq" {
            assert_eq!(&answer(row, P4Engine::Ubnfc), before, "ubnfc {}", row[0]);
        }
    }
}

#[test]
fn assumed_types_are_reported_where_they_stand() {
    for line in include_str!("type-neutral/notes.tsv")
        .lines()
        .filter(|line| !line.starts_with('#'))
    {
        let (source, expected) = line.split_once('\t').unwrap();
        let notes: Vec<_> = type_notes(source)
            .unwrap()
            .iter()
            .map(|note| format!("{}-{} {}", note.span.start, note.span.end, note.message))
            .collect();
        assert_eq!(notes.join("; "), expected, "{source}");
        let check = api::check_json(source);
        assert_eq!(check.exit_code, 0);
        assert_eq!(
            check.json == "{\"ok\":true}",
            expected.is_empty(),
            "{source}"
        );
    }
    assert_eq!(
        api::check_json("$a + $b").json,
        "{\"ok\":true,\"notes\":[{\"span\":[0,7],\"message\":\"+ of unknown types adds numbers\"}]}"
    );
    assert_eq!(
        api::check_json_with_engine("$a + $b", P4Engine::Ubnfc).json,
        "{\"ok\":true}"
    );
}
