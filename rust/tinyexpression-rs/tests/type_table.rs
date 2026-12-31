//! #292: the user's types, given as a table. The tables, formulas, answers and messages
//! (`src/test/resources/type-table/`) are shared with the Java `TypeTableAllBackendsTest` and
//! `TypeTableTest`.

#[path = "type-neutral/jsonl.rs"]
mod jsonl;

use tinyexpression_rs::runtime::{
    calculator_result, java_string, Context, ContextClock, ErrorKind, EvalError, ExternalCall,
    ExternalError, ExternalHost, Host, Options, Program, ResultType, Variables, XorShiftRandom,
};
use tinyexpression_rs::type_table::{list, record, Record, TypeTable, KIND};
use tinyexpression_rs::{api, parse, parse_with_types, FrontendError, Value};

const TABLE: &str = include_str!("../../../src/test/resources/type-table/table.json");

fn table() -> TypeTable {
    TypeTable::from_json(TABLE).unwrap()
}

fn shared(name: &str) -> Vec<Vec<String>> {
    let path = format!(
        "{}/../../src/test/resources/type-table/{name}",
        env!("CARGO_MANIFEST_DIR")
    );
    let text = std::fs::read_to_string(&path).unwrap_or_else(|e| panic!("{path}: {e}"));
    text.lines()
        .filter(|line| !line.is_empty() && !line.starts_with('#'))
        .map(|line| line.split('\t').map(str::to_owned).collect())
        .collect()
}

fn text(value: &str) -> Value {
    Value::String(value.to_owned())
}

fn fields<const N: usize>(all: [(&str, Value); N]) -> Value {
    let all = all.map(|(name, value)| (name.to_owned(), value));
    record(Record::from(all))
}

/// The values the shared cases are answered with (Java: `TypeTableHost.context`).
fn context() -> Context {
    let mut context = Context::new();
    let first = fields([
        ("name", text(" pen ")),
        ("price", Value::Number(30.0)),
        ("count", Value::Number(4.0)),
    ]);
    context.set_object(
        "order",
        fields([
            ("rank", text("gold")),
            ("total", Value::Number(200.0)),
            ("paid", Value::Boolean(true)),
            ("first", first),
        ]),
    );
    context.set_object(
        "other",
        fields([("rank", text("silver")), ("total", Value::Number(50.0))]),
    );
    context.set_object(
        "raw",
        fields([("rank", text("bronze")), ("total", Value::Number(7.0))]),
    );
    context.set_string("rank", "silver");
    context.set_string("color", "gold");
    context.set_string("memo", "gold");
    context.set_string("x", "bronze");
    context.set_float("rate", 0.5);
    context.set_float("size", 3.0);
    context
}

/// The functions of the table (Java: `TypeTableHost`).
struct TypeTableHost;

impl ExternalHost for TypeTableHost {
    fn class_exists(&self, class: &str) -> bool {
        matches!(
            class,
            "org.unlaxer.tinyexpression.types.TypeTableHost"
                | "org.unlaxer.tinyexpression.types.TypeShapesHost"
        )
    }

    fn invoke(
        &mut self,
        call: &ExternalCall<'_>,
        _: &dyn Variables,
    ) -> Result<Value, ExternalError> {
        if !matches!(call.method_name, "discount" | "classify" | "find" | "isVip") {
            return shapes_function(call);
        }
        let number = |at: usize| call.args[at].number().expect("a float");
        Ok(match call.method_name {
            "discount" if call.args[1] == text("gold") => Value::Number(number(0) / 2.0),
            "discount" => Value::Number(number(0)),
            "classify" => text(match number(0) {
                n if n < 0.0 => "platinum",
                n if n >= 100.0 => "gold",
                n if n >= 10.0 => "silver",
                _ => "bronze",
            }),
            "find" => fields([
                ("rank", text("bronze")),
                ("total", Value::Number(number(0) * 10.0)),
            ]),
            "isVip" => Value::Boolean(java_string(&call.args[0]).contains("rank=gold")),
            _ => return Err(ExternalError::MethodNotFound),
        })
    }
}

// ------------------------------------------------------------------ one of several, lists (#293)

const SHAPES: &str = include_str!("../../../src/test/resources/type-table/shapes/table.json");

fn shapes() -> TypeTable {
    TypeTable::from_json(SHAPES).unwrap()
}

fn card() -> Value {
    fields([
        (KIND, text("Card")),
        ("number", text("1234")),
        ("limit", Value::Number(300.0)),
        ("rank", text("gold")),
    ])
}

/// Its `limit` is not what the `limit` of a `Card` is.
fn cash(drawer: f32) -> Value {
    fields([
        (KIND, text("Cash")),
        ("limit", text("none")),
        ("drawer", Value::Number(drawer)),
    ])
}

fn items() -> Value {
    let item = |name: &str, rank: &str, paid: Value| {
        fields([
            ("name", text(name)),
            ("price", Value::Number(30.0)),
            ("rank", text(rank)),
            ("paid", paid),
        ])
    };
    list(vec![
        item("pen", "gold", card()),
        item(" pad ", "bronze", cash(7.0)),
    ])
}

/// The values the cases of `shapes/` are answered with (Java: `TypeShapesHost.context`).
fn shapes_context() -> Context {
    let leaf = |value: f32| fields([(KIND, text("Leaf")), ("value", Value::Number(value))]);
    let pair = |left, right| fields([(KIND, text("Pair")), ("left", left), ("right", right)]);
    let free = fields([(KIND, text("Free"))]);
    let mut context = Context::new();
    context.set_object("pay", card());
    context.set_object("cash", cash(7.0));
    context.set_object("card", card());
    context.set_object("x", cash(7.0));
    context.set_object("items", items());
    context.set_object("ranks", list(vec![text("silver"), text("bronze")]));
    let numbers = |all: &[f32]| list(all.iter().copied().map(Value::Number).collect());
    let grid = list(vec![numbers(&[1.0, 2.0]), numbers(&[4.0])]);
    context.set_object("grid", grid);
    context.set_object(
        "order",
        fields([
            ("items", items()),
            ("payment", free),
            ("ranks", list(Vec::new())),
            ("notes", list(vec![text("a"), Value::Number(7.0)])),
        ]),
    );
    context.set_string("note", "hello");
    context.set_float("count", 4.0);
    context.set_boolean("flag", true);
    context.set_object("tree", pair(pair(leaf(1.0), leaf(2.0)), leaf(3.0)));
    context.set_float("size", 3.0);
    context
}

/// The functions of `shapes/table.json` (Java: `TypeShapesHost`).
fn shapes_function(call: &ExternalCall<'_>) -> Result<Value, ExternalError> {
    let shown = || java_string(&call.args[0]);
    Ok(match call.method_name {
        "total" => Value::Number(30.0 * shown().matches("price=30.0").count() as f32),
        "describe" => text(match shown() {
            all if all.contains("$type=Card") => "Card",
            all if all.contains("$type=Cash") => "Cash",
            _ => "Free",
        }),
        "say" => text(&format!("say {}", shown())),
        "payment" => cash(call.args[0].number().expect("a float")),
        "cart" => list(vec![fields([("price", Value::Number(9.0))])]),
        _ => return Err(ExternalError::MethodNotFound),
    })
}

#[test]
fn one_of_several_types_and_lists_answer_as_in_java() {
    answers("shapes/cases.tsv", &shapes(), &shapes_context());
}

#[test]
fn a_wrong_alternative_or_element_is_told_with_its_place_before_the_evaluation() {
    rejections("shapes/errors.tsv", &shapes());
}

/// Every part of a formula is looked at once, however deep it is in the arguments of a member.
#[test]
fn a_deep_formula_is_checked_at_once() {
    let mut source = "true".to_owned();
    for _ in 0..24 {
        source = format!("$memo.contains(if({source}){{'x'}}else{{'y'}}) == true");
    }
    let start = std::time::Instant::now();
    assert!(parse_with_types(&source, &table()).is_ok());
    assert!(start.elapsed().as_secs() < 20);
}

/// One of several types is checked as a whole, a list where the formula reads it.
#[test]
fn values_of_the_new_shapes_are_checked_against_the_table() {
    let wrong = |source: &str, name: &str, value: Value| {
        let mut context = shapes_context();
        context.set_object(name, value);
        run(source, "float", &shapes(), &context)
            .map(|value| java_string(&value))
            .unwrap_or_else(|error| {
                assert_eq!(error.kind, ErrorKind::Calculation);
                error.message
            })
    };
    let pay = "if($pay == Card){1}else{0}";
    let cheque = fields([(KIND, text("Cheque"))]);
    assert_eq!(
        wrong(pay, "pay", cheque),
        "$pay is not one of Payment (Card, Cash, Free): Cheque"
    );
    assert_eq!(
        wrong(pay, "pay", fields([("limit", Value::Number(1.0))])),
        "$pay does not say which of Payment (Card, Cash, Free) it is: give it $type"
    );
    assert_eq!(
        wrong(pay, "pay", text("Card")),
        "$pay is not one of Payment (Card, Cash, Free): string"
    );
    let limit = fields([(KIND, text("Card")), ("limit", Value::Number(-1.0))]);
    assert_eq!(
        wrong(pay, "pay", limit),
        "$pay.limit is not in the range of Yen (0 or more): -1.0"
    );
    let first = "$items.at(0).price";
    assert_eq!(
        wrong(first, "items", Value::Int(5)),
        "$items is not a list: 5"
    );
    assert_eq!(
        wrong(first, "items", list(vec![text("pen")])),
        "$items.at(0) is not a record: pen"
    );
    let price = |price: f32| fields([("price", Value::Number(price))]);
    assert_eq!(
        wrong(first, "items", list(vec![price(-1.0)])),
        "$items.at(0).price is not in the range of Yen (0 or more): -1.0"
    );
    let second_is_wrong = list(vec![price(2.0), price(-1.0)]);
    assert_eq!(wrong(first, "items", second_is_wrong.clone()), "2.0");
    assert_eq!(
        wrong("total($items)", "items", second_is_wrong),
        "$items.at(1).price is not in the range of Yen (0 or more): -1.0"
    );
    // A value held under the name of a path does not stand for the part that was checked.
    let mut context = shapes_context();
    context.set_string("cash/$type", "Card");
    context.set_string("p/$type", "Card");
    for source in [
        "if($cash == Card){1}else{0}",
        "call f($cash) number f($p as Payment){ if($p == Card){1}else{0} }",
    ] {
        assert_eq!(
            run(source, "float", &shapes(), &context),
            Ok(Value::Number(0.0)),
            "{source}"
        );
    }
    let mut deep = fields([(KIND, text("Leaf"))]);
    for _ in 0..300 {
        deep = fields([(KIND, text("Pair")), ("left", deep)]);
    }
    assert_eq!(
        wrong("if($tree == Leaf){1}else{0}", "tree", deep),
        "$tree nests deeper than 256"
    );
}

// ------------------------------------------------------------------ made from a grammar (#293)

/// Made from the `@mapping`s of the P4 grammar by the Java `GrammarTypeTable`.
const GRAMMAR: &str =
    include_str!("../../../src/test/resources/type-table/grammar/tinyexpression-p4.json");

/// The JSON form of a tree (`Ast::canonical_json`), as the value of a record variable. The JSON of a
/// tree is `{"type":…,"span":…,"fields":{…}}` without blanks.
fn tree_value(json: &mut std::str::Chars) -> Value {
    match json.as_str().as_bytes()[0] {
        b'"' => Value::String(jsonl::string(json)),
        b'n' => {
            json.nth(3);
            Value::Null
        }
        b'[' => {
            let mut all = Vec::new();
            while !matches!(json.next(), Some(']')) {
                if json.as_str().starts_with(']') {
                    continue;
                }
                all.push(tree_value(json));
            }
            list(all)
        }
        b'{' => {
            assert_eq!(json.by_ref().take(8).collect::<String>(), "{\"type\":");
            let kind = text(&format!("Te{}", jsonl::string(json)));
            let mut all = Record::from([(KIND.to_owned(), kind)]);
            let start = json.as_str().find("\"fields\":").expect("fields");
            *json = json.as_str()[start + 9..].chars();
            while !matches!(json.next(), Some('}')) {
                if json.as_str().starts_with('}') {
                    continue;
                }
                let name = jsonl::string(json);
                assert_eq!(json.next(), Some(':'));
                all.insert(name, tree_value(json));
            }
            assert_eq!(json.next(), Some('}'));
            record(all)
        }
        other => panic!("{}", other as char),
    }
}

fn with_tree(source: &str, tree: Value) -> Result<Value, EvalError> {
    let mut context = Context::new();
    context.set_object("tree", tree);
    run(
        source,
        "float",
        &TypeTable::from_json(GRAMMAR).unwrap(),
        &context,
    )
}

/// With the table made from the grammar the tree of no formula changes, and every tree fits the table
/// but the ones in `not-in-the-grammar.tsv`.
#[test]
fn the_table_made_from_the_grammar_changes_no_tree_and_the_trees_fit_it() {
    let check = || {
        let table = TypeTable::from_json(GRAMMAR).unwrap();
        let read =
            Program::with_types("if(isPresent($tree)){1}else{0}", Options::default(), &table)
                .unwrap();
        let tests = std::path::Path::new(env!("CARGO_MANIFEST_DIR")).join("tests");
        let sources = jsonl::texts(&tests.join("java-diff/golden/formulas.jsonl"));
        assert_eq!(sources.len(), 953);
        let mut wrong = Vec::new();
        for (source, _) in sources {
            let plain = parse(&source).unwrap();
            assert_eq!(plain, parse_with_types(&source, &table).unwrap());
            let mut context = Context::new();
            context.set_object("tree", tree_value(&mut plain.canonical_json().chars()));
            let mut host = Host {
                external: &mut TypeTableHost,
                clock: &ContextClock,
                random: &mut XorShiftRandom::new(1),
            };
            if let Err(error) = read.eval_tree(&mut context, &mut host) {
                let (place, message) = error.message.split_once(' ').unwrap();
                let node = message.rsplit(' ').next().unwrap();
                wrong.push([source, place.to_owned(), node.to_owned()].join("\t"));
            }
        }
        let known = shared("grammar/not-in-the-grammar.tsv");
        let known: Vec<_> = known.iter().map(|row| row.join("\t")).collect();
        assert_eq!(wrong, known);
    };
    // The JSON of the deepest formula is read by recursion.
    let thread = std::thread::Builder::new().stack_size(64 << 20);
    thread.spawn(check).unwrap().join().unwrap();
}

#[test]
fn a_formula_reads_a_tree() {
    let tree = |source: &str| {
        let tree = parse(source).unwrap().canonical_json();
        tree_value(&mut tree.chars())
    };
    let source =
        "if($tree.expression.value == TeBinaryExpr){$tree.expression.value.op.size()}else{0}";
    assert_eq!(with_tree(source, tree("1+2-$x")), Ok(Value::Number(2.0)));
    let value = fields([(KIND, text("TeSinExpr"))]);
    let wrong = fields([("expression", fields([("value", value)]))]);
    let error = with_tree(source, wrong).unwrap_err().message;
    assert!(
        error.starts_with("$tree.expression.value is not one of TeExpressionExpr_value ("),
        "{error}"
    );
}

/// The answer of the tree walker and of the compiled form, which must agree.
fn run(source: &str, kind: &str, types: &TypeTable, context: &Context) -> Result<Value, EvalError> {
    let options = Options::new(ResultType::parse(kind).unwrap());
    let program = Program::with_types(source, options, types)?;
    let compiled = program.compile();
    let mut answers = Vec::new();
    for tree in [true, false] {
        let mut context = context.clone();
        let mut random = XorShiftRandom::new(1);
        let mut external = TypeTableHost;
        let mut host = Host {
            external: &mut external,
            clock: &ContextClock,
            random: &mut random,
        };
        answers.push(calculator_result(match tree {
            true => program.eval_tree(&mut context, &mut host),
            false => compiled.eval(&mut context, &mut host),
        }));
    }
    assert_eq!(answers[0], answers[1], "{source}");
    answers.remove(0)
}

#[test]
fn formulas_with_the_users_types_answer_as_in_java() {
    answers("cases.tsv", &table(), &context());
}

fn answers(cases: &str, table: &TypeTable, context: &Context) {
    let mut wrong = Vec::new();
    let rows = shared(cases);
    assert!(rows.len() > 60);
    for row in rows {
        let [kind, expected, source] = row.as_slice() else {
            panic!("{row:?}")
        };
        let answer = match run(source, kind, table, context) {
            Ok(value) => java_string(&value),
            Err(error) if error.kind == ErrorKind::Calculation => "!".to_owned(),
            Err(error) => error.to_string(),
        };
        if answer != *expected {
            wrong.push(format!("{source}\n  expected {expected}, got {answer}"));
        }
    }
    assert!(wrong.is_empty(), "{}", wrong.join("\n"));
}

#[test]
fn what_the_table_does_not_have_is_told_with_its_place_before_the_evaluation() {
    rejections("errors.tsv", &table());
}

fn rejections(cases: &str, table: &TypeTable) {
    let mut found = String::new();
    let rows = shared(cases);
    for row in &rows {
        let source = &row[0];
        let line = match parse_with_types(source, table) {
            Err(FrontendError::TypeMismatch { message, span }) => {
                format!("{source}\t{}-{}\t{message}\n", span.start, span.end)
            }
            other => format!("{source}\t{other:?}\n"),
        };
        found.push_str(&line);
        assert!(
            Program::with_types(source, Options::default(), table).is_err(),
            "{source}"
        );
    }
    let expected: String = rows.iter().map(|row| row.join("\t") + "\n").collect();
    assert!(found == expected, "found:\n{found}");
}

/// A table that cannot be read says which entry is wrong.
#[test]
fn a_wrong_table_is_told_by_its_entry() {
    for row in shared("wrong-tables.tsv") {
        assert_eq!(
            TypeTable::from_json(&row[0]).unwrap_err(),
            row[1],
            "{}",
            row[0]
        );
    }
}

/// Every type is looked at once, however often records name it.
#[test]
fn a_table_that_names_a_type_often_is_read_at_once() {
    let mut types: Vec<_> = (0..60)
        .map(|i| {
            format!(
                "\"T{i}\":{{\"record\":{{\"a\":\"T{0}\",\"b\":\"T{0}\"}}}}",
                i + 1
            )
        })
        .collect();
    types.push("\"T60\":{\"number\":{}}".to_owned());
    let table = format!("{{\"types\":{{{}}}}}", types.join(","));
    assert!(TypeTable::from_json(&table).is_ok());
}

/// The values given to a formula are checked before it is evaluated, and only those it reads.
#[test]
fn values_from_outside_are_checked_against_the_table() {
    let order = |name: &str, value: Value| {
        let mut context = context();
        context.set_object("order", fields([(name, value)]));
        context
    };
    let run = |source: &str, context: &Context| {
        run(source, "float", &table(), context).map_err(|error| {
            assert_eq!(error.kind, ErrorKind::Calculation);
            error.message
        })
    };
    let failed = |message: &str| Err(message.to_owned());
    let source = "if($order.rank == gold){$order.total}else{0}";
    assert_eq!(
        run(source, &order("total", Value::Number(-5.0))),
        failed("$order.total is not in the range of Yen (0 or more): -5.0")
    );
    assert_eq!(
        run(source, &order("total", Value::Number(f32::NAN))),
        failed("$order.total is not in the range of Yen (0 or more): NaN")
    );
    assert_eq!(
        run(source, &order("total", text("5"))),
        failed("$order.total is not a number: 5")
    );
    assert_eq!(
        run(source, &order("rank", text("gald"))),
        failed("$order.rank is not one of Rank (gold, silver, bronze): gald")
    );
    assert_eq!(
        run(
            "if(isPresent($order.first.price)){1}else{0}",
            &order("first", Value::Int(5))
        ),
        failed("$order.first is not a record: 5")
    );
    // What the formula does not read is not checked, but a record handed on is, as a whole.
    let other = order("total", Value::Number(-5.0));
    assert_eq!(run("$size", &other), Ok(Value::Number(3.0)));
    assert_eq!(
        run("if(isVip($order)){1}else{0}", &other),
        failed("$order.total is not in the range of Yen (0 or more): -5.0")
    );
    let mut wrong = context();
    wrong.set_float("rate", 2.0);
    wrong.set_object("rank", Value::Int(1));
    wrong.set_object("other", text("order"));
    assert_eq!(
        run("$rate", &wrong),
        failed("$rate is not in the range of Rate (0 to 1.5): 2.0")
    );
    assert_eq!(
        run("$rate as number", &wrong),
        Ok(Value::Number(2.0)),
        "the formula says that it is any number"
    );
    let missing = Context::new();
    let source = "match{$rank == gold -> 3, $rank == silver -> 2, $rank == bronze -> 1}";
    assert_eq!(
        run(source, &missing),
        failed("no case of the match fits: the value is not one of the candidates")
    );
}

/// A calculated value is a plain number: only literals and values from outside are checked.
#[test]
fn a_calculated_value_is_not_checked_against_a_range() {
    let source = "var $y as Yen set $size - 5; $y";
    assert_eq!(
        run(source, "float", &table(), &context()),
        Ok(Value::Number(-2.0))
    );
}

/// With a table that has none of the names a formula uses, every tree stays the same.
#[test]
fn the_table_changes_no_tree_of_the_formulas_without_its_types() {
    let table = table();
    let mut read = 0;
    let texts = |name: &str| {
        let tests = std::path::Path::new(env!("CARGO_MANIFEST_DIR")).join("tests");
        jsonl::texts(&tests.join(name))
    };
    for (source, _) in texts("java-diff/golden/formulas.jsonl")
        .into_iter()
        .chain(texts("type-neutral/corpus.jsonl"))
    {
        let plain = parse(&source);
        match (&plain, parse_with_types(&source, &table)) {
            (Ok(plain), Ok(typed)) => {
                assert_eq!(*plain, typed, "{source}");
                read += 1;
            }
            (Err(_), Err(_)) => {}
            (plain, typed) => panic!("{source}\n{plain:?}\n{typed:?}"),
        }
    }
    assert!(read > 953, "{read}");
}

#[test]
fn a_table_needs_the_type_neutral_reading() {
    let options = Options::default().with_engine(tinyexpression_rs::P4Engine::Ubnfc);
    let error = Program::with_types("1", options, &table()).unwrap_err();
    assert!(error.message.contains("type-neutral"), "{error}");
}

#[test]
fn the_json_entries_take_the_table() {
    let check = |source: &str| api::check_json_with_types(source, TABLE);
    assert_eq!(check("$order.rank == gold").json, "{\"ok\":true}");
    let response = check("$order.rank == gald");
    assert_eq!(response.exit_code, api::EXIT_MAPPING);
    assert_eq!(
        response.json,
        "{\"ok\":false,\"stage\":\"type\",\"span\":[15,19],\
         \"message\":\"Rank has no candidate gald (candidates: gold, silver, bronze)\"}"
    );
    assert_eq!(
        api::check_json_with_types("1", "{\"type\":{}}").exit_code,
        api::EXIT_USAGE
    );
    let request = |total: &str, field: &str, source: &str| {
        format!(
            "{{\"{field}\":{source},\"typeTable\":{TABLE},\"variables\":[{{\"name\":\"order\",\
             \"type\":\"record\",\"value\":{{\"rank\":\"gold\",\"total\":{total},\
             \"first\":{{\"price\":3}},\"paid\":null}}}}]}}"
        )
    };
    let formula = "\"$order.total + $order.first.price\"";
    let response = api::eval_context_json(&request("100", "formula", formula));
    assert!(
        response.json.contains("\"text\":\"103.0\""),
        "{}",
        response.json
    );
    let response = api::eval_context_json(&request("-1", "formula", formula));
    assert_eq!(response.exit_code, api::EXIT_EVALUATION);
    assert!(
        response.json.contains("$order.total is not in"),
        "{}",
        response.json
    );
    let document = "\"calculatorName:a\\nformula:\\n$order.total\\n---END_OF_PART---\\n\"";
    let response = api::formula_info_context_json(
        &request("100", "document", document),
        &tinyexpression_rs::formula_info::LoaderOptions::java_tests(),
    );
    assert!(response.json.contains("100.0"), "{}", response.json);
}

/// A FormulaInfo block carries its table in `typeTable:`.
#[test]
fn a_formula_info_block_carries_its_table() {
    use tinyexpression_rs::formula_info::{load, LoaderOptions};
    let block = |formula: &str| {
        format!("calculatorName:a\ntypeTable:{TABLE}\nformula:\n{formula}\n---END_OF_PART---\n")
    };
    let options = LoaderOptions::java_tests();
    let loaded = load(&block("$order.total + 1"), &options).unwrap();
    let mut external = TypeTableHost;
    let mut host = Host {
        external: &mut external,
        clock: &ContextClock,
        random: &mut XorShiftRandom::new(1),
    };
    assert_eq!(
        loaded[0].evaluate(&mut context(), &mut host),
        Ok(Value::Number(201.0))
    );
    let error = load(&block("$order.totl"), &options)
        .unwrap_err()
        .to_string();
    assert!(error.contains("Order has no field totl"), "{error}");
    let broken = block("1").replace("\"Yen\": {", "\"Yen\": [{");
    assert!(load(&broken, &options).is_err());
}
