//! The range of the AOT code generator is fixed in `docs/formula-info-aot.md` (issue #263): its
//! table must list exactly the node kinds of the typed AST (`src/generated/ast.rs`). The
//! generator matches `Ast` exhaustively, so a new node kind does not compile until it is
//! translated; this test keeps the documented list in step.

use std::collections::BTreeSet;
use std::fs;
use std::path::Path;

fn ast_kinds() -> BTreeSet<String> {
    let source =
        fs::read_to_string(Path::new(env!("CARGO_MANIFEST_DIR")).join("src/generated/ast.rs"))
            .unwrap();
    let start = source.find("pub enum Ast {").unwrap();
    let body = &source[start..];
    let body = &body[..body.find("\n}").unwrap()];
    body.lines()
        .filter_map(|line| {
            let line = line.trim();
            let rest = line.strip_prefix("r#")?;
            let name = &rest[..rest.find(" {")?];
            Some(name.to_owned())
        })
        .collect()
}

fn documented_kinds() -> BTreeSet<String> {
    let doc = fs::read_to_string(
        Path::new(env!("CARGO_MANIFEST_DIR")).join("../../docs/formula-info-aot.md"),
    )
    .unwrap();
    let start = doc.find("## 変換できる式の範囲").unwrap();
    let section = &doc[start..];
    let section = &section[..3 + section[3..].find("\n## ").unwrap()];
    let table = &section[..section.find("範囲の外になる式").unwrap()];
    table
        .split('`')
        .skip(1)
        .step_by(2)
        .filter(|name| name.ends_with("Expr"))
        .map(str::to_owned)
        .collect()
}

#[test]
fn the_documented_range_is_every_node_kind() {
    let ast = ast_kinds();
    let documented = documented_kinds();
    assert_eq!(ast.len(), 86, "{ast:?}");
    assert_eq!(
        documented,
        ast,
        "not documented: {:?}; not in the AST: {:?}",
        ast.difference(&documented).collect::<Vec<_>>(),
        documented.difference(&ast).collect::<Vec<_>>()
    );
}
