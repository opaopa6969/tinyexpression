//! Issue #264: Java code blocks translated to Rust (`build --translate-java`) compute what Java
//! computes for the shared oracles, refuse what is outside the translated range at its position in
//! the Java body, and report compiler errors of the translated code at the Java node.
mod common;
use common::{run, Temp};
use serde_json::{json, Value};
use tinyexpression_aot::{BuildOptions, Builder};

fn builder() -> Builder {
    Builder::new(BuildOptions {
        allow_rust_code: true,
        translate_java: true,
        opt_level: 0,
        ..BuildOptions::default()
    })
}

/// Builds every case of `cases` (the format of native-bindings/cases.json) with `blocks` in front
/// and compares the program's answer with the case, as NativeBindingConformanceTest does in Java.
fn assert_oracle(blocks: &str, cases: &str) {
    let temp = Temp::new();
    let mut builder = builder();
    let rows: Value = serde_json::from_str(cases).unwrap();
    let mut failures = vec![];
    for (index, row) in rows.as_array().unwrap().iter().enumerate() {
        let name = row["name"].as_str().unwrap();
        let source = format!("{blocks}{}", row["formula"].as_str().unwrap());
        let artifact = builder
            .build(&source, &temp.0.join(name))
            .unwrap_or_else(|e| panic!("{name}: {e}"));
        let manifest: Value = serde_json::from_str(
            &std::fs::read_to_string(artifact.directory.join("artifact.json")).unwrap(),
        )
        .unwrap();
        assert_eq!(manifest["runtimeCacheHit"], index > 0);
        assert!(manifest["translatedJava"]
            .as_array()
            .is_some_and(|a| !a.is_empty()));
        let request = row.get("request").cloned().unwrap_or(json!({}));
        let (success, actual) = run(&artifact.binary, &request.to_string());
        if let Some(error) = row.get("error") {
            if success || actual["stage"] != "apply" || actual["error"]["kind"] != *error {
                failures.push(format!("{name}: {actual}"));
            }
        } else if !success || actual["text"] != row["text"] {
            failures.push(format!("{name}: {actual}"));
        }
        eprintln!("java translation: {name}: {actual}");
    }
    assert!(failures.is_empty(), "{}", failures.join("\n"));
}

#[test]
fn translated_native_demo_matches_java_shared_oracle() {
    let blocks = format!(
        "````java:NativeDemo\n{}````\n```java:NativeSecond\n{}```\n",
        include_str!("../../../src/test/resources/native-bindings/NativeDemo.java"),
        include_str!("../../../src/test/resources/native-bindings/NativeSecond.java")
    );
    assert_oracle(
        &blocks,
        include_str!("../../../src/test/resources/native-bindings/cases.json"),
    );
}

#[test]
fn translation_range_matches_java_shared_oracle() {
    let blocks = format!(
        "```java:TranslatedSemantics\n{}```\n",
        include_str!(
            "../../../src/test/resources/native-bindings/translation/TranslatedSemantics.java"
        )
    );
    assert_oracle(
        &blocks,
        include_str!("../../../src/test/resources/native-bindings/translation/cases.json"),
    );
}

/// The text of `source` at a diagnostic's code-point span.
fn at(source: &str, span: &Value) -> String {
    let start = span[0].as_u64().unwrap() as usize;
    let end = span[1].as_u64().unwrap() as usize;
    source.chars().skip(start).take(end - start).collect()
}

fn refusal(body: &str) -> Vec<(String, String)> {
    let temp = Temp::new();
    let source =
        format!("```java:Demo\n{body}```\nimport Demo#f as f; external returning as number f()");
    let out = temp.0.join("never-created");
    let error = builder().build(&source, &out).unwrap_err();
    assert!(!out.exists());
    error
        .diagnostics
        .iter()
        .map(|d| {
            assert_eq!(d["origin"], "translator", "{d}");
            (
                d["code"].as_str().unwrap().to_owned(),
                at(&source, &d["span"]),
            )
        })
        .collect()
}

#[test]
fn outside_the_range_is_refused_at_the_java_position() {
    let class = |members: &str| format!("public class Demo {{\n{members}\n}}\n");
    let cases: &[(&str, &str, &str)] = &[
        (
            "public float f() { int t = 0; for (int i = 0; i < 3; i++) t += i; return t; }",
            "TJ001",
            "f",
        ),
        (
            "public float f() { return Math.max(1, 2); }",
            "TJ002",
            "Math.max(1, 2)",
        ),
        (
            "public float f() { return g(); }\n    public float g() { return 1f; }",
            "TJ002",
            "g()",
        ),
        (
            "private float f() { return 1f; }",
            "TJ002",
            "private float f() { return 1f; }",
        ),
        (
            "public boolean f(String a, String b) { return a == b; }",
            "TJ002",
            "a == b",
        ),
        ("public float f() { return 010; }", "TJ002", "010"),
        (
            "public float f() { String s = \"x\"; return s.indexOf(\"x\"); }",
            "TJ002",
            "s.indexOf(\"x\")",
        ),
        (
            "public Demo() { }\n    public float f() { return 1f; }",
            "TJ002",
            "public Demo() { }",
        ),
        ("public float f() { return missing; }", "TJ003", "missing"),
        ("public int f() { long v = 1L; return v; }", "TJ003", "v"),
        (
            "public float f() { throw new java.io.IOException(); }",
            "TJ002",
            "new java.io.IOException()",
        ),
    ];
    for (members, code, text) in cases {
        let found = refusal(&class(members));
        assert!(
            found.iter().any(|(c, t)| c == code && t.starts_with(text)),
            "{members}: {found:?}"
        );
    }
    // The block must declare the class its identifier names.
    assert_eq!(
        refusal("public class Other { public float f() { return 1f; } }\n")[0].0,
        "TJ003"
    );
}

#[test]
fn java_blocks_still_need_the_translation_option_and_permission() {
    let temp = Temp::new();
    let source = "```java:Demo\npublic class Demo { public float f() { return 1f; } }\n```\nimport Demo#f as f; external returning as number f()";
    let mut plain = Builder::new(BuildOptions {
        allow_rust_code: true,
        ..BuildOptions::default()
    });
    assert_eq!(
        plain
            .build(source, &temp.0.join("a"))
            .unwrap_err()
            .diagnostics[0]["code"],
        "CB003"
    );
    let mut denied = Builder::new(BuildOptions {
        translate_java: true,
        ..BuildOptions::default()
    });
    assert_eq!(
        denied
            .build(source, &temp.0.join("b"))
            .unwrap_err()
            .diagnostics[0]["code"],
        "CB004"
    );
}

#[test]
fn compiler_errors_of_the_translation_point_into_the_java_body() {
    let temp = Temp::new();
    let body = "public class Demo {\n    public float f() { int x; return x; }\n    public float g(boolean b) { if (b) { return 1f; } }\n}\n";
    let source =
        format!("```java:Demo\n{body}```\nimport Demo#f as f; external returning as number f()");
    let out = temp.0.join("failed");
    let error = builder().build(&source, &out).unwrap_err();
    assert!(!out.join("artifact.json").exists());
    let located: Vec<String> = error
        .diagnostics
        .iter()
        .inspect(|d| assert_eq!(d["code"], "CB101", "{d}"))
        .flat_map(|d| d["locations"].as_array().cloned().unwrap_or_default())
        .filter(|l| l["translatedFrom"] == "java" && l["primary"] == true)
        .map(|l| at(&source, &l["span"]))
        .collect();
    // An uninitialized local is reported at its use; a missing return at the statement that
    // falls through.
    assert!(located.iter().any(|t| t == "x"), "{located:?}");
    assert!(
        located.iter().any(|t| t == "if (b) { return 1f; }"),
        "{located:?}"
    );
}
