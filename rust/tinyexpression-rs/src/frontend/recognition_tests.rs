//! One public call recognizes its source once (unlaxer-parser #1147): neither an alternate root
//! nor another result family is tried by reading the input again.

use super::RECOGNITIONS;

const PROJECTION: &str = include_str!("../../tests/fixtures/root-family-projection.tsv");
const FRAUD: &str = include_str!("../../tests/fixtures/fraud-alert.tsv");

fn count<T>(call: impl FnOnce() -> T) -> usize {
    RECOGNITIONS.with(|count| count.set(0));
    call();
    RECOGNITIONS.with(std::cell::Cell::get)
}

#[test]
fn every_public_entry_recognizes_a_source_once() {
    let mut accepted: Vec<&str> = [PROJECTION, FRAUD]
        .into_iter()
        .flat_map(str::lines)
        .filter(|line| !line.trim().is_empty() && !line.starts_with('#'))
        .map(|line| line.split('\t').nth(1).unwrap())
        .collect();
    accepted.extend([
        "1+2*3",
        "1<2",
        "$a==$b",
        "'a'+'b'",
        "($s as string)",
        "not(true)",
    ]);
    assert!(accepted.len() > 10);
    for source in accepted {
        assert!(crate::parse(source).is_ok(), "{source}");
        assert_eq!(count(|| crate::parse(source)), 1, "{source}");
        assert_eq!(count(|| crate::parse_formula_root(source)), 1, "{source}");
        assert_eq!(count(|| crate::api::parse_json(source)), 1, "{source}");
        let neutral = || crate::parse_with_engine(source, crate::P4Engine::TypeNeutral);
        assert!(neutral().is_ok(), "{source}");
        assert_eq!(count(neutral), 1, "{source}");
    }
    for source in ["", "1+", "$名 as string", "1<2@", "if(1==1){1}else{"] {
        assert!(crate::parse(source).is_err(), "{source}");
        assert_eq!(count(|| crate::parse(source)), 1, "{source}");
    }
}

#[test]
fn evaluation_reads_the_source_once() {
    for source in [
        "1+2*3",
        "1<2",
        "'a'+'b'",
        "if(1==1){1}else{if(2==2){2}else{3}}",
    ] {
        assert!(crate::evaluator::evaluate(source).is_ok(), "{source}");
        assert_eq!(count(|| crate::evaluator::evaluate(source)), 1, "{source}");
    }
}

#[test]
fn the_counter_sees_every_recognition() {
    assert_eq!(count(|| (crate::parse("1"), crate::parse("2"))), 2);
}
