//! Reading time of the 953 golden formulas with each `P4Engine` (issue #289), alternating between
//! them: the sum of every formula's fastest round.
//!
//! ```sh
//! cargo run --release --example engine-bench -- [ROUNDS]
//! ```

use std::time::Instant;

#[path = "../tests/type-neutral/jsonl.rs"]
mod jsonl;

use tinyexpression_rs::{parse_with_engine, P4Engine};

fn main() {
    let rounds: usize = std::env::args().nth(1).map_or(15, |n| n.parse().unwrap());
    let golden = concat!(
        env!("CARGO_MANIFEST_DIR"),
        "/tests/java-diff/golden/formulas.jsonl"
    );
    let formulas: Vec<String> = jsonl::texts(golden.as_ref())
        .into_iter()
        .map(|(text, _)| text)
        .collect();
    let engines = [P4Engine::Ubnfc, P4Engine::TypeNeutral];
    let mut fastest = vec![[f64::MAX; 2]; formulas.len()];
    for _ in 0..rounds {
        for (formula, fastest) in formulas.iter().zip(&mut fastest) {
            for (engine, fastest) in engines.into_iter().zip(fastest) {
                let start = Instant::now();
                let parsed = parse_with_engine(formula, engine);
                let elapsed = start.elapsed().as_secs_f64() * 1000.0;
                assert!(parsed.is_ok(), "{formula}");
                *fastest = fastest.min(elapsed);
            }
        }
    }
    for (at, engine) in engines.into_iter().enumerate() {
        let total: f64 = fastest.iter().map(|times| times[at]).sum();
        println!(
            "{}\t{} formulas\t{total:.2} ms",
            engine.name(),
            formulas.len()
        );
    }
}
