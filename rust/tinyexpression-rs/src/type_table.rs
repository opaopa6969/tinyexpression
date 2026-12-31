//! Types the user of the language defines, handed over as a table (issue #292).
//!
//! The language itself knows `number`, `string`, `boolean` and `object`. A [`TypeTable`] adds named
//! types, the types of variables, and functions, without a change to the grammar or an evaluator:
//!
//! ```json
//! {
//!   "types": {
//!     "Rank": {"candidates": ["gold", "silver", "bronze"]},
//!     "Yen": {"number": {"min": 0}},
//!     "Order": {"record": {"rank": "Rank", "total": "Yen", "paid": "boolean"}}
//!   },
//!   "variables": {"order": "Order", "rank": "Rank"},
//!   "functions": {
//!     "discount": {"args": ["Yen", "Rank"], "returns": "Yen", "class": "shop.Price", "method": "discount"}
//!   }
//! }
//! ```
//!
//! A type is only the shape of data: named candidates, a number with a range, or a group of fields.
//! There is no inheritance, no method, and a record cannot contain itself, so every walk over a
//! type ends. `docs/type-tables.md` has the rules.
//!
//! How it works: [`apply`] walks the type-neutral tree once, checks it against the table, and writes
//! what the table says into the tree in terms the language already has. `$order.total` becomes the
//! variable `order/total` with `as number` written at it, `gold` the string `'gold'`, and `discount(…)`
//! an `external` call. The reader and the evaluators then run unchanged; reading a field is one
//! place, the lookup of a variable (`runtime::Context`).
//!
//! The Java twin is `org.unlaxer.tinyexpression.types.TypeTable`.

use std::collections::BTreeMap;

use crate::request::{parse_json, Json};
use crate::runtime::{java_string, Context, ErrorKind, EvalError, HostObject, Scope, Variables};
use crate::Value;

pub(crate) mod apply;

/// The class an exhaustive `match` without `default` names where its default would be. No host is
/// asked for it: the call always fails with [`no_matching_case`].
pub(crate) const NO_MATCHING_CASE: [&str; 5] = [
    "org",
    "unlaxer",
    "tinyexpression",
    "types",
    "NoMatchingCase",
];

pub(crate) fn is_no_matching_case(class: &str) -> bool {
    class.split('.').eq(NO_MATCHING_CASE)
}

/// The value of an exhaustive `match` was none of the candidates (missing, or given by a function).
pub(crate) fn no_matching_case() -> EvalError {
    EvalError::new(
        ErrorKind::Calculation,
        "no case of the match fits: the value is not one of the candidates",
    )
}

/// A type by name: one the language has, or one of the table.
#[derive(Clone, Debug, Eq, PartialEq)]
pub(crate) enum Ty {
    Number,
    String,
    Boolean,
    Object,
    User(String),
}

impl Ty {
    pub(crate) fn name(&self) -> &str {
        match self {
            Self::Number => "number",
            Self::String => "string",
            Self::Boolean => "boolean",
            Self::Object => "object",
            Self::User(name) => name,
        }
    }

    pub(crate) fn built_in(word: &str) -> Option<Self> {
        Some(match word {
            "number" | "Number" | "float" | "Float" => Self::Number,
            "string" | "String" => Self::String,
            "boolean" | "Boolean" => Self::Boolean,
            "object" | "Object" => Self::Object,
            _ => return None,
        })
    }

    /// The words the language has for what a method or an `external` gives, and for a parameter.
    pub(crate) fn returned(word: &str) -> Option<Self> {
        Self::built_in(word).filter(|_| word.starts_with(|c: char| c.is_ascii_lowercase()))
    }
}

/// What a named type is made of.
#[derive(Clone, Debug, PartialEq)]
pub(crate) enum Shape {
    Candidates(Vec<String>),
    /// Both ends belong to the range.
    Number {
        min: Option<f64>,
        max: Option<f64>,
    },
    Record(Vec<(String, Ty)>),
}

#[derive(Clone, Debug, PartialEq)]
pub(crate) struct Function {
    pub(crate) args: Vec<Ty>,
    pub(crate) returns: Ty,
    /// The host class and method that computes it, as `external Class#method(…)` would name them.
    pub(crate) class: String,
    pub(crate) method: String,
}

/// The user's types, variables and functions. See the module documentation for the JSON form.
#[derive(Clone, Debug, Default, PartialEq)]
pub struct TypeTable {
    types: BTreeMap<String, Shape>,
    variables: BTreeMap<String, Ty>,
    functions: BTreeMap<String, Function>,
}

/// Words that stand for something else where a bare name may be written.
const RESERVED: [&str; 7] = [
    "default", "if", "else", "match", "external", "call", "internal",
];

/// Records inside one another. Values are checked down the records, one call for each.
const MAX_DEPTH: usize = 64;

fn too_deep(name: &str) -> String {
    format!("type {name}: records nest deeper than {MAX_DEPTH}")
}

impl TypeTable {
    /// Reads the JSON form. The message of an error says which entry is wrong.
    pub fn from_json(text: &str) -> Result<Self, String> {
        Self::from_value(&parse_json(text)?)
    }

    pub(crate) fn from_value(json: &Json) -> Result<Self, String> {
        let mut table = Self::default();
        let parts = entries(json, "the type table")?;
        only_keys(
            parts,
            &["types", "variables", "functions"],
            "the type table",
        )?;
        let types = section(json, "types")?;
        for (name, _) in types {
            check_type_name(name)?;
        }
        let known = |name: &str| types.iter().any(|(one, _)| one == name);
        let ty = |json: &Json, what: &str| -> Result<Ty, String> {
            let Json::Str(name) = json else {
                return Err(format!("{what}: a type is written as its name"));
            };
            Ty::built_in(name)
                .or_else(|| known(name).then(|| Ty::User(name.clone())))
                .ok_or_else(|| format!("{what}: unknown type {name}"))
        };
        for (name, shape) in types {
            let what = format!("type {name}");
            table
                .types
                .insert(name.clone(), read_shape(shape, &what, &ty)?);
        }
        let mut depths = BTreeMap::new();
        for name in table.types.keys() {
            table.depth(name, &mut Vec::new(), &mut depths)?;
        }
        for (name, of) in section(json, "variables")? {
            let what = format!("variable {name}");
            check_name(name, &what)?;
            table.variables.insert(name.clone(), ty(of, &what)?);
        }
        for (name, function) in section(json, "functions")? {
            let what = format!("function {name}");
            check_name(name, &what)?;
            if RESERVED.contains(&name.as_str())
                || crate::type_neutral::FUNCTIONS.contains(&name.as_str())
            {
                return Err(format!("{what}: the language already uses this name"));
            }
            table
                .functions
                .insert(name.clone(), read_function(name, function, &what, &ty)?);
        }
        Ok(table)
    }

    /// How many records are inside one another. A record that contains itself would have no end.
    /// `known` keeps the answer for each type, so every type is looked at once.
    fn depth<'a>(
        &'a self,
        name: &'a str,
        path: &mut Vec<&'a str>,
        known: &mut BTreeMap<&'a str, usize>,
    ) -> Result<usize, String> {
        if let Some(depth) = known.get(name) {
            return Ok(*depth);
        }
        if path.contains(&name) {
            path.push(name);
            return Err(format!(
                "type {name}: a record cannot contain itself ({})",
                path.join(" > ")
            ));
        }
        path.push(name);
        let mut depth = 0;
        if let Some(Shape::Record(fields)) = self.types.get(name) {
            if path.len() > MAX_DEPTH {
                return Err(too_deep(path[0]));
            }
            for (_, of) in fields {
                if let Ty::User(of) = of {
                    depth = depth.max(self.depth(of, path, known)?);
                }
            }
            depth += 1;
        }
        path.pop();
        if depth > MAX_DEPTH {
            return Err(too_deep(name));
        }
        known.insert(name, depth);
        Ok(depth)
    }

    pub(crate) fn shape(&self, of: &Ty) -> Option<&Shape> {
        match of {
            Ty::User(name) => self.types.get(name),
            _ => None,
        }
    }

    pub(crate) fn variable(&self, name: &str) -> Option<&Ty> {
        self.variables.get(name)
    }

    pub(crate) fn function(&self, name: &str) -> Option<&Function> {
        self.functions.get(name)
    }

    pub(crate) fn type_names(&self) -> impl Iterator<Item = &str> {
        self.types.keys().map(String::as_str)
    }

    pub(crate) fn function_names(&self) -> impl Iterator<Item = &str> {
        self.functions.keys().map(String::as_str)
    }

    /// The types that have a candidate of this name.
    pub(crate) fn types_with_candidate(&self, name: &str) -> Vec<&str> {
        self.types
            .iter()
            .filter(|(_, shape)| {
                matches!(shape, Shape::Candidates(all) if all.iter().any(|one| one == name))
            })
            .map(|(of, _)| of.as_str())
            .collect()
    }

    /// The language's own type a value of this type is.
    pub(crate) fn plain(&self, of: &Ty) -> Ty {
        match self.shape(of) {
            None => of.clone(),
            Some(Shape::Candidates(_)) => Ty::String,
            Some(Shape::Number { .. }) => Ty::Number,
            Some(Shape::Record(_)) => Ty::Object,
        }
    }

    /// Checks a value that comes from outside. A missing value or field is not an error here: it
    /// is missing for the formula too, as any variable that was not given.
    fn check(&self, value: &Value, of: &Ty, path: &str) -> Result<(), String> {
        use crate::runtime::is_number;
        let wrong =
            |expected: &str| Err(format!("${path} is not {expected}: {}", java_string(value)));
        match (self.shape(of), of) {
            _ if *value == Value::Null => Ok(()),
            (Some(Shape::Candidates(all)), _) => match value {
                Value::String(name) if all.contains(name) => Ok(()),
                _ => wrong(&format!("one of {} ({})", of.name(), all.join(", "))),
            },
            (Some(Shape::Number { min, max }), _) => {
                if !is_number(value) {
                    return wrong("a number");
                }
                match in_range(crate::runtime::to_double(value), *min, *max) {
                    true => Ok(()),
                    false => wrong(&format!(
                        "in the range of {} ({})",
                        of.name(),
                        range(*min, *max)
                    )),
                }
            }
            (Some(Shape::Record(fields)), _) => {
                let Some(record) = record_of(value) else {
                    return wrong(&format!("a record ({})", of.name()));
                };
                fields
                    .iter()
                    .try_for_each(|(name, of)| match record.get(name) {
                        Some(value) => self.check(value, of, &format!("{path}.{name}")),
                        None => Ok(()),
                    })
            }
            (None, Ty::Number) if !is_number(value) => wrong("a number"),
            (None, Ty::String) if !matches!(value, Value::String(_)) => wrong("a string"),
            (None, Ty::Boolean) if !matches!(value, Value::Boolean(_)) => wrong("a boolean"),
            _ => Ok(()),
        }
    }
}

pub(crate) fn in_range(value: f64, min: Option<f64>, max: Option<f64>) -> bool {
    !value.is_nan() && min.is_none_or(|min| value >= min) && max.is_none_or(|max| value <= max)
}

/// `0 or more`, `9 or less`, `0 to 9`.
pub(crate) fn range(min: Option<f64>, max: Option<f64>) -> String {
    match (min, max) {
        (Some(min), Some(max)) => format!("{} to {}", number(min), number(max)),
        (Some(min), None) => format!("{} or more", number(min)),
        (None, Some(max)) => format!("{} or less", number(max)),
        (None, None) => "any number".to_owned(),
    }
}

/// A limit as text, the same in Java and Rust: whole numbers without a fraction.
fn number(value: f64) -> String {
    if value.fract() == 0.0 && value.abs() < 1e15 {
        format!("{}", value as i64)
    } else {
        crate::runtime::java::double_to_string(value)
    }
}

// ------------------------------------------------------------------ values

/// The value of a record: field name → value. A field a value does not have is a missing variable.
pub type Record = BTreeMap<String, Value>;

/// Makes the value to give a variable of a record type, with [`crate::runtime::Context::set_object`].
pub fn record(fields: Record) -> Value {
    let shown: Vec<_> = fields
        .iter()
        .map(|(name, value)| format!("{name}={}", java_string(value)))
        .collect();
    Value::Object(
        HostObject::new("java.util.Map", format!("{{{}}}", shown.join(", ")))
            .with_payload(std::sync::Arc::new(fields)),
    )
}

pub(crate) fn record_of(value: &Value) -> Option<&Record> {
    match value {
        Value::Object(object) => object.payload()?.downcast_ref::<Record>(),
        _ => None,
    }
}

/// Between a variable and the fields read from it, in the name of a rewritten variable
/// (`order/first/price`). A context also holds objects under class names, which have dots.
pub(crate) const SEPARATOR: char = '/';

/// The value at `a/b/c`, from the variable `a` that `object` looks up. This is the one place where
/// a formula reads a field.
pub(crate) fn field(path: &str, object: impl FnOnce(&str) -> Option<Value>) -> Option<Value> {
    let (base, fields) = path.split_once(SEPARATOR)?;
    let mut value = object(base)?;
    for name in fields.split(SEPARATOR) {
        value = record_of(&value)?.get(name)?.clone();
    }
    (value != Value::Null).then_some(value)
}

/// The values a formula reads from outside, and the types the table gives them. They are checked
/// before the formula is evaluated.
#[derive(Clone, Debug, Default)]
pub(crate) struct Inputs {
    pub(crate) table: TypeTable,
    /// Variable or field path, and its type; sorted, without duplicates.
    pub(crate) paths: Vec<(String, Ty)>,
}

impl Inputs {
    pub(crate) fn check_context(&self, context: &mut Context) -> Result<(), EvalError> {
        if self.paths.is_empty() {
            return Ok(());
        }
        self.check(&Scope {
            base: context,
            frames: Vec::new(),
        })
    }

    fn check(&self, variables: &dyn Variables) -> Result<(), EvalError> {
        let failed = |message| EvalError::new(ErrorKind::Calculation, message);
        for (path, of) in &self.paths {
            let shown = |path: &str| path.replace(SEPARATOR, ".");
            // What a field is read from must be a record, or the field would only seem missing.
            for (end, _) in path.match_indices(SEPARATOR) {
                let owner = &path[..end];
                if let Some(value) = given(variables, owner, &Ty::Object) {
                    if record_of(&value).is_none() {
                        return Err(failed(format!(
                            "${} is not a record: {}",
                            shown(owner),
                            java_string(&value)
                        )));
                    }
                }
            }
            if let Some(value) = given(variables, path, &self.table.plain(of)) {
                self.table.check(&value, of, &shown(path)).map_err(failed)?;
            }
        }
        Ok(())
    }
}

/// The value of a variable or field, looked up as its type first. A value of another kind is there
/// under another lookup.
fn given(variables: &dyn Variables, path: &str, plain: &Ty) -> Option<Value> {
    let read = |plain: &Ty| match plain {
        Ty::Number => variables.number(path),
        Ty::String => variables.string(path).map(Value::String),
        Ty::Boolean => variables.boolean(path).map(Value::Boolean),
        Ty::Object | Ty::User(_) => variables.object(path),
    };
    read(plain).or_else(|| {
        [Ty::Number, Ty::String, Ty::Boolean, Ty::Object]
            .iter()
            .find_map(read)
    })
}

// ------------------------------------------------------------------ reading the JSON form

type Entries = [(String, Json)];

fn entries<'a>(json: &'a Json, what: &str) -> Result<&'a Entries, String> {
    let Json::Obj(entries) = json else {
        return Err(format!("{what} must be a JSON object"));
    };
    for (at, (key, _)) in entries.iter().enumerate() {
        if entries[..at].iter().any(|(earlier, _)| earlier == key) {
            return Err(format!("{what}: {key} is written twice"));
        }
    }
    Ok(entries)
}

fn section<'a>(json: &'a Json, key: &str) -> Result<&'a Entries, String> {
    json.get(key).map_or(Ok(&[]), |part| entries(part, key))
}

fn only_keys(entries: &Entries, allowed: &[&str], what: &str) -> Result<(), String> {
    match entries
        .iter()
        .find(|(key, _)| !allowed.contains(&key.as_str()))
    {
        Some((key, _)) => Err(format!(
            "{what}: unknown key {key} (expected {})",
            allowed.join(", ")
        )),
        None => Ok(()),
    }
}

fn is_identifier(name: &str) -> bool {
    let word = |c: char| c.is_ascii_alphabetic() || c == '_';
    name.starts_with(word) && name.chars().all(|c| word(c) || c.is_ascii_digit())
}

fn check_name(name: &str, what: &str) -> Result<(), String> {
    match is_identifier(name) {
        true => Ok(()),
        false => Err(format!(
            "{what}: a name is letters, digits and _, and does not start with a digit"
        )),
    }
}

/// `$x as number` has no word boundary after `number`, so a type name cannot start with such a word.
fn check_type_name(name: &str) -> Result<(), String> {
    let what = format!("type {name}");
    check_name(name, &what)?;
    match starts_with_type_word(name) {
        true => Err(format!(
            "{what}: a type name cannot start with a type word (number, string, ...)"
        )),
        false => Ok(()),
    }
}

pub(crate) fn starts_with_type_word(name: &str) -> bool {
    [
        "number", "Number", "float", "Float", "string", "String", "boolean", "Boolean", "object",
        "Object",
    ]
    .iter()
    .any(|word| name.starts_with(word))
}

/// `true` and `false` have no word boundary either.
fn check_candidate(name: &str, what: &str) -> Result<(), String> {
    check_name(name, &format!("{what}: candidate {name}"))?;
    if RESERVED.contains(&name) || name.starts_with("true") || name.starts_with("false") {
        return Err(format!(
            "{what}: candidate {name}: the language already uses this name"
        ));
    }
    Ok(())
}

type ReadType<'a> = dyn Fn(&Json, &str) -> Result<Ty, String> + 'a;

fn read_shape(json: &Json, what: &str, ty: &ReadType) -> Result<Shape, String> {
    let [(kind, body)] = entries(json, what)? else {
        return Err(format!("{what}: write one of candidates, number, record"));
    };
    match kind.as_str() {
        "candidates" => {
            let Json::Arr(items) = body else {
                return Err(format!("{what}: candidates must be a JSON array"));
            };
            let mut names: Vec<String> = Vec::new();
            for item in items {
                let Json::Str(name) = item else {
                    return Err(format!("{what}: a candidate is written as its name"));
                };
                check_candidate(name, what)?;
                if names.contains(name) {
                    return Err(format!("{what}: {name} is written twice"));
                }
                names.push(name.clone());
            }
            if names.is_empty() {
                return Err(format!("{what}: write at least one candidate"));
            }
            Ok(Shape::Candidates(names))
        }
        "number" => {
            only_keys(entries(body, what)?, &["min", "max"], what)?;
            let limit = |key: &str| match body.get(key) {
                None => Ok(None),
                Some(Json::Num(text)) => text
                    .parse::<f64>()
                    .ok()
                    .filter(|value| value.is_finite())
                    .map(Some)
                    .ok_or_else(|| format!("{what}: {key} must be a number")),
                Some(_) => Err(format!("{what}: {key} must be a number")),
            };
            let (min, max) = (limit("min")?, limit("max")?);
            if matches!((min, max), (Some(min), Some(max)) if min > max) {
                return Err(format!("{what}: min is greater than max"));
            }
            Ok(Shape::Number { min, max })
        }
        "record" => {
            let mut fields = Vec::new();
            for (name, of) in entries(body, what)? {
                let what = format!("{what}: field {name}");
                check_name(name, &what)?;
                if name == "in" {
                    return Err(format!("{what}: the language already uses this name"));
                }
                fields.push((name.clone(), ty(of, &what)?));
            }
            if fields.is_empty() {
                return Err(format!("{what}: write at least one field"));
            }
            Ok(Shape::Record(fields))
        }
        other => Err(format!(
            "{what}: unknown key {other} (expected candidates, number, record)"
        )),
    }
}

fn read_function(name: &str, json: &Json, what: &str, ty: &ReadType) -> Result<Function, String> {
    only_keys(
        entries(json, what)?,
        &["args", "returns", "class", "method"],
        what,
    )?;
    let Some(Json::Arr(args)) = json.get("args") else {
        return Err(format!("{what}: args must be a JSON array of types"));
    };
    let args = args
        .iter()
        .map(|of| ty(of, what))
        .collect::<Result<_, _>>()?;
    let returns = ty(
        json.get("returns")
            .ok_or_else(|| format!("{what}: returns is required"))?,
        what,
    )?;
    let text = |key: &str| match json.get(key) {
        None => Ok(None),
        Some(Json::Str(text)) => Ok(Some(text.clone())),
        Some(_) => Err(format!("{what}: {key} must be a string")),
    };
    let class = text("class")?.ok_or_else(|| format!("{what}: class is required"))?;
    let method = text("method")?.unwrap_or_else(|| name.to_owned());
    if !class.split('.').all(is_identifier) || !is_identifier(&method) {
        return Err(format!("{what}: class and method must be Java names"));
    }
    Ok(Function {
        args,
        returns,
        class,
        method,
    })
}
