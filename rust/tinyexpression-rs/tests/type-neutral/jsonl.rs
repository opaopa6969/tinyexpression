//! Reads the formula corpora; shared by `tests/type_neutral.rs` and `examples/engine-bench.rs`.

use std::path::Path;

/// The `text` fields of a JSON Lines file, and whether the line says `"new":true`.
pub fn texts(path: &Path) -> Vec<(String, bool)> {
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
    string(&mut line[start..].trim_start().chars())
}

/// Reads a JSON string, from its opening quote to its closing one.
pub fn string(chars: &mut std::str::Chars) -> String {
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
