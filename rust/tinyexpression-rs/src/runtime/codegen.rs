//! Rust code generation for one formula (issue #263, stage 2): the selected AST is written as
//! Rust functions that `tinyexpression-aot build-document` compiles into the program.
//!
//! This is the closure compiler (`compile.rs`) with Rust source text in place of closures:
//! every closure becomes one generated function with the same body, calling the same
//! evaluation primitives (`runtime::aot`, which re-exports `ops`). Everything `compile.rs`
//! resolves before evaluation (node kinds, operators, numeric literals for the `numberType`,
//! slice indexes, imports, declared types, method slots, the code-block classes) is resolved
//! here and written as constants; what Java evaluates at run time stays at run time, in the
//! same order. The generated code has no parser and no AST: nothing is parsed or walked when it
//! runs.
//!
//! The node kinds accepted are listed in `docs/formula-info-aot.md`; generation fails with
//! [`Unsupported`] (and the build is rejected) for a constant it cannot write as Rust, so a
//! formula is either generated completely or not at all.

#![allow(non_snake_case)]

use std::collections::HashMap;
use std::fmt::Write as _;

use super::java;
use super::ops::{self, Cmp, Declared, Equality, Math1, Op, Pred, StrFn, R};
use super::walk::{
    computed_equality_operands, computes_its_own_numbers, declare_parameters,
    exact_variable_of_binary, variable_equality_operands, without_parentheses, EqualityOperand,
};
use super::{ErrorKind, EvalError, NumberType, Program, ResultType};
use crate::generated::ast::{Ast, AstValue};
use crate::{Span, Value};

/// A part of a formula the generator does not translate.
#[derive(Clone, Debug, PartialEq, Eq)]
pub struct Unsupported {
    pub message: String,
    /// Code points of the formula source.
    pub span: Span,
}

/// Generated Rust for one formula: a module body (to be placed in `mod NAME { ... }`) that
/// defines `pub fn eval(context: &mut Context, host: &mut Host<'_>) -> Result<Value, EvalError>`
/// with the contract of [`super::Program::eval_tree`] (the raw evaluator result, before
/// [`super::calculator_result`]).
pub fn generate(program: &Program) -> Result<String, Unsupported> {
    if program.uses_types {
        // The check of the values before the evaluation would be missing (#292).
        return Err(Unsupported {
            message: "a formula with a type table".to_owned(),
            span: program
                .root
                .as_ref()
                .map_or(Span { start: 0, end: 0 }, Ast::span),
        });
    }
    let mut generator = Generator {
        program,
        number_type: program.options.number_type,
        result_type: program.options.result_type,
        in_condition: false,
        imports: HashMap::new(),
        declared: HashMap::new(),
        method_index: None,
        methods: Vec::new(),
        out: String::new(),
        next: 0,
    };
    let root = match program.root.as_ref() {
        Some(root) => Some(generator.node(root)?),
        None => None,
    };
    let mut module = String::from(
        "#![allow(unused_variables, unused_mut, unused_parens, clippy::all)]\n\
         use tinyexpression_rs::runtime::aot as rt;\n",
    );
    module.push_str("pub fn eval(context: &mut rt::Context, host: &mut rt::Host<'_>) -> rt::R {\n");
    match root {
        Some(root) => {
            let _ = writeln!(
                module,
                "let mut x = rt::Exec::new(context, host);\n{root}(&mut x)\n}}"
            );
        }
        None => module.push_str("Ok(rt::Value::Null)\n}\n"),
    }
    for (slot, (_, body)) in generator.methods.iter().enumerate() {
        let body = body.as_deref().unwrap_or("rt_null");
        let _ = writeln!(
            module,
            "fn m{slot}(x: &mut rt::Exec<'_, '_, '_>) -> rt::R {{ {body}(x) }}"
        );
    }
    module.push_str("#[allow(dead_code)] fn rt_null(_x: &mut rt::Exec<'_, '_, '_>) -> rt::R { Ok(rt::Value::Null) }\n");
    module.push_str(&generator.out);
    Ok(module)
}

type Gen = Result<String, Unsupported>;
type Params = Vec<(String, Declared)>;

struct Generator<'p> {
    program: &'p Program,
    number_type: NumberType,
    result_type: ResultType,
    /// Inside a condition: see [`computes_its_own_numbers`].
    in_condition: bool,
    imports: HashMap<String, (String, Option<String>)>,
    declared: HashMap<String, Declared>,
    method_index: Option<HashMap<String, usize>>,
    /// (parameters, body function) per method slot.
    methods: Vec<(Params, Option<String>)>,
    out: String,
    next: usize,
}

const EXEC: &str = "x: &mut rt::Exec<'_, '_, '_>";

fn s(text: &str) -> String {
    format!("{text:?}")
}

fn nt_lit(nt: NumberType) -> String {
    format!("rt::NumberType::{nt:?}")
}

fn declared_lit(declared: Declared) -> String {
    format!("rt::Declared::{declared:?}")
}

fn written_lit(written: Option<Declared>) -> String {
    match written {
        Some(kind) => format!("Some({})", declared_lit(kind)),
        None => "None".to_owned(),
    }
}

fn value_lit(value: &Value, span: Span) -> Gen {
    Ok(match value {
        Value::Number(v) => format!("rt::Value::Number(f32::from_bits({:#010x}))", v.to_bits()),
        Value::Double(v) => format!("rt::Value::Double(f64::from_bits({:#018x}))", v.to_bits()),
        Value::Int(v) => format!("rt::Value::Int({v}i32)"),
        Value::Long(v) => format!("rt::Value::Long({v}i64)"),
        Value::Short(v) => format!("rt::Value::Short({v}i16)"),
        Value::Byte(v) => format!("rt::Value::Byte({v}i8)"),
        Value::Boolean(v) => format!("rt::Value::Boolean({v})"),
        Value::String(v) => format!("rt::Value::String(String::from({}))", s(v)),
        Value::Null => "rt::Value::Null".to_owned(),
        Value::Object(_) => {
            return Err(Unsupported {
                message: "an object constant cannot be written as Rust".to_owned(),
                span,
            })
        }
    })
}

fn error_lit(error: &EvalError, span: Span) -> Gen {
    if error.diagnostic.is_some() {
        return Err(Unsupported {
            message: "a constant parse error with a parser diagnostic cannot be written as Rust"
                .to_owned(),
            span,
        });
    }
    Ok(format!(
        "rt::EvalError {{ kind: rt::ErrorKind::{:?}, message: String::from({}), diagnostic: None }}",
        error.kind,
        s(&error.message)
    ))
}

fn r_lit(value: &R, span: Span) -> Gen {
    Ok(match value {
        Ok(value) => format!("Ok({})", value_lit(value, span)?),
        Err(error) => format!("Err({})", error_lit(error, span)?),
    })
}

fn err_call(kind: ErrorKind, message: &str) -> String {
    format!("rt::err(rt::ErrorKind::{kind:?}, {})", s(message))
}

impl Generator<'_> {
    /// Emits `fn nK(x) -> ret { body }` and returns its name.
    fn function(&mut self, ret: &str, body: &str) -> String {
        let name = format!("n{}", self.next);
        self.next += 1;
        let _ = writeln!(self.out, "fn {name}({EXEC}) -> {ret} {{\n{body}\n}}");
        name
    }

    fn code(&mut self, body: &str) -> String {
        self.function("rt::R", body)
    }

    fn str_code(&mut self, body: &str) -> String {
        self.function("Result<String, rt::EvalError>", body)
    }

    fn bool_code(&mut self, body: &str) -> String {
        self.function("Result<bool, rt::EvalError>", body)
    }

    fn constant(&mut self, value: &R, span: Span) -> Gen {
        let literal = r_lit(value, span)?;
        Ok(self.code(&literal))
    }

    /// The condition of an `if`, a ternary or a `match` case (#306).
    fn condition(&mut self, node: &Ast) -> Gen {
        let outer = std::mem::replace(&mut self.in_condition, true);
        let code = self.node(node);
        self.in_condition = outer;
        code
    }

    fn node(&mut self, node: &Ast) -> Gen {
        if self.in_condition && computes_its_own_numbers(node) {
            self.in_condition = false;
            let code = self.node(node);
            self.in_condition = true;
            return code;
        }
        let nt = self.number_type;
        let span = node.span();
        Ok(match node {
            Ast::FormulaExpr {
                imports,
                declarations,
                expression,
                methods,
                ..
            } => self.formula(imports, declarations, methods, expression)?,
            Ast::CodeBlockExpr { .. }
            | Ast::MethodParametersExpr { .. }
            | Ast::MethodParameterExpr { .. }
            | Ast::ArgumentsExpr { .. } => self.constant(&Ok(Value::Null), span)?,
            Ast::ImportDeclarationExpr {
                className,
                method,
                alias,
                ..
            } => {
                let class_name = match className.as_ref() {
                    Ast::QualifiedNameExpr { head, tail, .. } => ops::qualified_name(head, tail),
                    _ => String::new(),
                };
                let alias = ops::import_alias(&class_name, method.as_deref(), alias);
                self.imports.insert(alias, (class_name, method.clone()));
                self.constant(&Ok(Value::Null), span)?
            }
            Ast::QualifiedNameExpr { head, tail, .. } => {
                self.constant(&Ok(Value::String(ops::qualified_name(head, tail))), span)?
            }
            Ast::NumberVariableDeclarationExpr {
                varName,
                onlyIfAbsent,
                value,
                ..
            }
            | Ast::StringVariableDeclarationExpr {
                varName,
                onlyIfAbsent,
                value,
                ..
            }
            | Ast::BooleanVariableDeclarationExpr {
                varName,
                onlyIfAbsent,
                value,
                ..
            }
            | Ast::ObjectVariableDeclarationExpr {
                varName,
                onlyIfAbsent,
                value,
                ..
            } => {
                let kind = match node {
                    Ast::NumberVariableDeclarationExpr { .. } => Declared::Number,
                    Ast::StringVariableDeclarationExpr { .. } => Declared::String,
                    Ast::BooleanVariableDeclarationExpr { .. } => Declared::Boolean,
                    _ => Declared::Object,
                };
                self.declared.insert(varName.clone(), kind);
                let Some(value) = value else {
                    return self.constant(&Ok(Value::Null), span);
                };
                let value = self.node(value)?;
                let name = s(varName);
                let absent = if onlyIfAbsent.is_some() {
                    format!("if x.scope.exists({name}) {{ return Ok(rt::Value::Null); }}\n")
                } else {
                    String::new()
                };
                let stored = match kind {
                    Declared::Number => format!(
                        "if value != rt::Value::Null && !rt::is_number(&value) {{ return Err({}); }}\nvalue",
                        "rt::err(rt::ErrorKind::ClassCast, format!(\"{} cannot be cast to java.lang.Number\", rt::java_class(&value)))"
                    ),
                    Declared::String => "rt::Value::String(rt::java_string(&value))".to_owned(),
                    Declared::Boolean => {
                        "rt::Value::Boolean(value == rt::Value::Boolean(true))".to_owned()
                    }
                    Declared::Object => "value".to_owned(),
                };
                self.code(&format!(
                    "{absent}let value = {value}(x)?;\nlet stored = {{ {stored} }};\nx.scope.set({name}, stored);\nOk(rt::Value::Null)"
                ))
            }
            Ast::OnlyIfAbsentExpr { .. } => self.constant(&Ok(Value::Boolean(true)), span)?,
            Ast::NumberMethodDeclarationExpr { .. }
            | Ast::StringMethodDeclarationExpr { .. }
            | Ast::BooleanMethodDeclarationExpr { .. }
            | Ast::ObjectMethodDeclarationExpr { .. } => self.constant(&Ok(Value::Null), span)?,
            Ast::ExternalBooleanInvocationExpr {
                className,
                name,
                args,
                ..
            } => self.external(className, name, args, Declared::Boolean)?,
            Ast::ExternalNumberInvocationExpr {
                className,
                name,
                args,
                ..
            } => self.external(className, name, args, Declared::Number)?,
            Ast::ExternalStringInvocationExpr {
                className,
                name,
                args,
                ..
            } => self.external(className, name, args, Declared::String)?,
            Ast::ExternalObjectInvocationExpr {
                className,
                name,
                args,
                ..
            } => self.external(className, name, args, Declared::Object)?,
            Ast::MethodInvocationExpr { name, args, .. } => self.invoke(name, args, span)?,
            Ast::TernaryExpr {
                condition,
                thenExpr,
                elseExpr,
                ..
            }
            | Ast::IfExpr {
                condition,
                thenExpr,
                elseExpr,
                ..
            } => {
                let condition = self.condition(condition)?;
                let then_code = self.node(thenExpr)?;
                let else_code = self.node(elseExpr)?;
                self.code(&format!(
                    "if rt::to_boolean(&{condition}(x)?) {{ {then_code}(x) }} else {{ {else_code}(x) }}"
                ))
            }
            Ast::ArgumentExpressionExpr { value, .. }
            | Ast::ExpressionExpr { value, .. }
            | Ast::ObjectExpr { value, .. } => {
                let inner = self.node(value)?;
                match exact_variable_of_binary(value) {
                    Some(name) => self.code(&format!(
                        "let resolved = x.scope.any({});\nif resolved != rt::Value::Null {{ return Ok(resolved); }}\n{inner}(x)",
                        s(&name)
                    )),
                    None => inner,
                }
            }
            Ast::BranchExpressionExpr { value, .. } => self.node(value)?,
            Ast::BinaryExpr { .. } => self.binary_expr(node)?,
            Ast::SinExpr { arg, .. } => self.math1(Math1::Sin, arg)?,
            Ast::CosExpr { arg, .. } => self.math1(Math1::Cos, arg)?,
            Ast::TanExpr { arg, .. } => self.math1(Math1::Tan, arg)?,
            Ast::SqrtExpr { arg, .. } => self.math1(Math1::Sqrt, arg)?,
            Ast::AbsExpr { arg, .. } => self.math1(Math1::Abs, arg)?,
            Ast::RoundExpr { arg, .. } => self.math1(Math1::Round, arg)?,
            Ast::CeilExpr { arg, .. } => self.math1(Math1::Ceil, arg)?,
            Ast::FloorExpr { arg, .. } => self.math1(Math1::Floor, arg)?,
            Ast::LogExpr { arg, .. } => self.math1(Math1::Log, arg)?,
            Ast::ExpExpr { arg, .. } => self.math1(Math1::Exp, arg)?,
            Ast::MinExpr { first, rest, .. } | Ast::MaxExpr { first, rest, .. } => {
                let function = if matches!(node, Ast::MinExpr { .. }) {
                    "rt::math_min"
                } else {
                    "rt::math_max"
                };
                let first = self.node(first)?;
                let mut body = format!("let mut acc = rt::number_arg(&{first}(x)?)?;\n");
                for next in rest {
                    let next = self.node(next)?;
                    let _ = writeln!(
                        body,
                        "{{ let value = rt::number_arg(&{next}(x)?)?; acc = {function}(acc, value); }}"
                    );
                }
                let _ = write!(body, "Ok(rt::cast_double({}, acc))", nt_lit(nt));
                self.code(&body)
            }
            Ast::RandomExpr { .. } => self.code(&format!(
                "let value = x.host.random.next_double();\nOk(rt::cast_double({}, value))",
                nt_lit(nt)
            )),
            Ast::PowExpr { base, exponent, .. } => {
                let base = self.node(base)?;
                let exponent = self.node(exponent)?;
                self.code(&format!(
                    "let b = rt::number_arg(&{base}(x)?)?;\nlet e = rt::number_arg(&{exponent}(x)?)?;\nOk(rt::cast_double({}, rt::math_pow(b, e)))",
                    nt_lit(nt)
                ))
            }
            Ast::ToNumExpr {
                value,
                defaultValue,
                ..
            } => {
                let text = self.string_of(value)?;
                let fallback = self.node(defaultValue)?;
                let nt = nt_lit(nt);
                self.code(&format!(
                    "let text = {text}(x)?;\nmatch rt::parse_double(&text) {{\n\
                     Some(parsed) => Ok(rt::cast_double({nt}, parsed)),\n\
                     None => {{ let value = {fallback}(x)?;\n\
                     let value = if rt::is_number(&value) {{ rt::double_value(&value) }} else {{ 0.0 }};\n\
                     Ok(rt::cast_double({nt}, value)) }}\n}}"
                ))
            }
            Ast::ToUpperCaseExpr { value, .. } | Ast::ToUpperCaseDotExpr { value, .. } => {
                self.str_fn(StrFn::Upper, value)?
            }
            Ast::ToLowerCaseExpr { value, .. } | Ast::ToLowerCaseDotExpr { value, .. } => {
                self.str_fn(StrFn::Lower, value)?
            }
            Ast::TrimExpr { value, .. } | Ast::TrimDotExpr { value, .. } => {
                self.str_fn(StrFn::Trim, value)?
            }
            Ast::LengthExpr { value, .. } | Ast::LengthDotExpr { value, .. } => {
                self.str_fn(StrFn::Length, value)?
            }
            Ast::StartsWithExpr {
                value, patterns, ..
            }
            | Ast::StartsWithDotExpr {
                value, patterns, ..
            } => self.pred(Pred::StartsWith, value, patterns)?,
            Ast::EndsWithExpr {
                value, patterns, ..
            }
            | Ast::EndsWithDotExpr {
                value, patterns, ..
            } => self.pred(Pred::EndsWith, value, patterns)?,
            Ast::ContainsExpr {
                value, patterns, ..
            }
            | Ast::ContainsDotExpr {
                value, patterns, ..
            } => self.pred(Pred::Contains, value, patterns)?,
            Ast::InExpr {
                value, candidates, ..
            } => self.pred(Pred::In, value, candidates)?,
            Ast::IsPresentExpr { value, .. } => {
                let name = match value.as_ref() {
                    Ast::VariableRefExpr { name, .. } => ops::variable_ref_name(name),
                    _ => None,
                };
                match name {
                    Some(name) => self.code(&format!(
                        "Ok(rt::Value::Boolean(x.scope.exists({})))",
                        s(&name)
                    )),
                    None => self.constant(&Ok(Value::Boolean(false)), span)?,
                }
            }
            Ast::InTimeRangeExpr {
                startHour, endHour, ..
            } => {
                let from = self.number_of(startHour)?;
                let to = self.number_of(endHour)?;
                self.code(&format!(
                    "let from = rt::float_value(&{from}(x)?);\nlet to = rt::float_value(&{to}(x)?);\n\
                     let now = x.host.clock.now_hour(&x.scope);\nOk(rt::Value::Boolean(rt::in_time_range(now, from, to)))"
                ))
            }
            Ast::InDayTimeRangeExpr {
                startDay,
                startHour,
                endDay,
                endHour,
                ..
            } => {
                let from_hour = self.number_of(startHour)?;
                let to_hour = self.number_of(endHour)?;
                self.code(&format!(
                    "let from_hour = rt::float_value(&{from_hour}(x)?);\nlet to_hour = rt::float_value(&{to_hour}(x)?);\n\
                     let from_day = rt::day_of_week({})?;\nlet to_day = rt::day_of_week({})?;\n\
                     Ok(rt::Value::Boolean(rt::in_day_time_range(x.host.clock, x.scope.base, from_day, from_hour, to_day, to_hour)))",
                    s(startDay),
                    s(endDay)
                ))
            }
            Ast::SliceExpr {
                value,
                start,
                end,
                step,
                ..
            } => {
                let text = self.string_leaf(value)?;
                let index = |node: &Option<Box<Ast>>| {
                    ops::slice_index(node.as_ref().map(|n| self.program.source_text(n.span())))
                };
                let indexes: Result<_, EvalError> =
                    (|| Ok((index(start)?, index(end)?, index(step)?)))();
                let option = |v: Option<i32>| match v {
                    Some(v) => format!("Some({v}i32)"),
                    None => "None".to_owned(),
                };
                let indexes = match indexes {
                    Ok((a, b, c)) => format!(
                        "Ok::<_, rt::EvalError>(({}, {}, {}))",
                        option(a),
                        option(b),
                        option(c)
                    ),
                    Err(error) => format!(
                        "Err::<(Option<i32>, Option<i32>, Option<i32>), rt::EvalError>({})",
                        error_lit(&error, span)?
                    ),
                };
                self.code(&format!(
                    "let text = {text}(x)?;\nlet (start, end, step) = {indexes}?;\nrt::slice(&text, start, end, step)"
                ))
            }
            Ast::StringConcatExpr {
                left, op, right, ..
            } => {
                let left = self.string_leaf(left)?;
                if op.is_empty() {
                    return Ok(self.code(&format!("Ok(rt::Value::String({left}(x)?))")));
                }
                let mut body = format!("let mut text = {left}(x)?;\n");
                for part in right.iter().take(op.len()) {
                    let part = self.string_leaf(part)?;
                    let _ = writeln!(body, "text.push_str(&{part}(x)?);");
                }
                body.push_str("Ok(rt::Value::String(text))");
                self.code(&body)
            }
            Ast::StringCastVariableRefExpr { name, .. }
            | Ast::StringTypedVariableRefExpr { name, .. } => self.code(&format!(
                "Ok(rt::Value::String(x.scope.string({}).unwrap_or_default()))",
                s(name)
            )),
            Ast::BooleanOrExpr {
                left, op, right, ..
            }
            | Ast::BooleanAndExpr {
                left, op, right, ..
            }
            | Ast::BooleanXorExpr {
                left, op, right, ..
            } => {
                let left = self.node(left)?;
                if op.is_empty() {
                    return Ok(left);
                }
                let operator = match node {
                    Ast::BooleanOrExpr { .. } => "|",
                    Ast::BooleanAndExpr { .. } => "&",
                    _ => "^",
                };
                let mut body = format!("let mut acc = rt::to_boolean(&{left}(x)?);\n");
                for next in right.iter().take(op.len()) {
                    let next = self.node(next)?;
                    let _ = writeln!(
                        body,
                        "{{ let value = rt::to_boolean(&{next}(x)?); acc = acc {operator} value; }}"
                    );
                }
                body.push_str("Ok(rt::Value::Boolean(acc))");
                self.code(&body)
            }
            Ast::NotExpr { value, .. } => {
                let value = self.node(value)?;
                self.code(&format!(
                    "Ok(rt::Value::Boolean(!rt::to_boolean(&{value}(x)?)))"
                ))
            }
            Ast::BooleanEqualityExpr {
                left, op, right, ..
            } => {
                let equality = format!("rt::Equality::{:?}", Equality::parse(op));
                let (bare_left, bare_right) =
                    (without_parentheses(left), without_parentheses(right));
                if let Some((l, r)) =
                    variable_equality_operands(bare_left, bare_right, &self.declared)
                {
                    return Ok(self.code(&format!(
                        "Ok(rt::Value::Boolean({equality}.test(rt::variables_equal(&x.scope, {}, {}, {}, {}), true)))",
                        s(&l.0),
                        written_lit(l.1),
                        s(&r.0),
                        written_lit(r.1)
                    )));
                }
                if let Some((l, r)) =
                    computed_equality_operands(bare_left, bare_right, &self.declared)
                {
                    let (left_computed, right_computed) = (l.is_computed(), r.is_computed());
                    let l = self.equality_operand(l)?;
                    let r = self.equality_operand(r)?;
                    return Ok(self.code(&format!(
                        "let l = {l}(x)?;\nlet r = {r}(x)?;\nOk(rt::Value::Boolean({equality}.test(rt::operands_equal(&l, {left_computed}, &r, {right_computed}), true)))"
                    )));
                }
                let string = self.declared_string(bare_left) || self.declared_string(bare_right);
                let (l, r) = if string {
                    (
                        self.equality_string(bare_left)?,
                        self.equality_string(bare_right)?,
                    )
                } else {
                    (self.boolean_operand(left)?, self.boolean_operand(right)?)
                };
                self.code(&format!(
                    "let l = {l}(x)?;\nlet r = {r}(x)?;\nOk(rt::Value::Boolean({equality}.test(l, r)))"
                ))
            }
            Ast::BooleanFactorExpr { value, .. } => match value {
                AstValue::Node(inner) => self.node(inner)?,
                AstValue::Text { text, .. } => {
                    let stripped = java::strip(text);
                    match ops::exact_variable(stripped) {
                        Some(name) => self.code(&format!(
                            "Ok(rt::Value::Boolean(rt::to_boolean(&x.scope.any({}))))",
                            s(name)
                        )),
                        None => self.constant(
                            &Ok(Value::Boolean(ops::to_boolean(&Value::String(
                                text.clone(),
                            )))),
                            span,
                        )?,
                    }
                }
            },
            Ast::StringComparisonExpr {
                left, op, right, ..
            } => {
                let equality = format!("rt::Equality::{:?}", Equality::parse(op));
                let l = self.string_of(left)?;
                let r = self.string_of(right)?;
                self.code(&format!(
                    "let l = {l}(x)?;\nlet r = {r}(x)?;\nOk(rt::Value::Boolean({equality}.test(l, r)))"
                ))
            }
            Ast::ComparisonExpr {
                left, op, right, ..
            } => {
                let cmp = format!("rt::Cmp::{:?}", Cmp::parse(op));
                let l = self.number_of(left)?;
                let r = self.number_of(right)?;
                self.code(&format!(
                    "let l = {l}(x)?;\nlet r = {r}(x)?;\nOk(rt::Value::Boolean({cmp}.test(rt::compare_numbers(&l, &r))))"
                ))
            }
            Ast::NumberMatchExpr {
                firstCase,
                moreCases,
                defaultCase,
                ..
            }
            | Ast::StringMatchExpr {
                firstCase,
                moreCases,
                defaultCase,
                ..
            }
            | Ast::BooleanMatchExpr {
                firstCase,
                moreCases,
                defaultCase,
                ..
            } => {
                let mut body = String::new();
                for case in std::iter::once(firstCase.as_ref()).chain(moreCases) {
                    if let Ast::NumberCaseExpr {
                        condition, value, ..
                    }
                    | Ast::StringCaseExpr {
                        condition, value, ..
                    }
                    | Ast::BooleanCaseExpr {
                        condition, value, ..
                    } = case
                    {
                        let condition = self.condition(condition)?;
                        let value = self.node(value)?;
                        let _ = writeln!(
                            body,
                            "if rt::to_boolean(&{condition}(x)?) {{ let result = {value}(x)?; if result != rt::Value::Null {{ return Ok(result); }} }}"
                        );
                    }
                }
                let default = self.node(defaultCase)?;
                let _ = write!(body, "{default}(x)");
                self.code(&body)
            }
            Ast::NumberCaseExpr { value, .. }
            | Ast::NumberDefaultCaseExpr { value, .. }
            | Ast::StringCaseExpr { value, .. }
            | Ast::StringDefaultCaseExpr { value, .. }
            | Ast::BooleanCaseExpr { value, .. }
            | Ast::BooleanDefaultCaseExpr { value, .. }
            | Ast::BooleanCaseValueExpr { value, .. }
            | Ast::StringCaseValueExpr { value, .. } => self.node(value)?,
            Ast::NumberCaseValueExpr { value, .. } => self.number_of(value)?,
            Ast::VariableRefExpr { name, r#type, .. } => {
                let Some(name) = ops::variable_ref_name(name) else {
                    return self.constant(&Ok(Value::Null), span);
                };
                match r#type.as_deref().and_then(ops::parse_declared) {
                    Some(declared) => self.code(&format!(
                        "Ok(x.scope.typed({}, {}))",
                        s(&name),
                        declared_lit(declared)
                    )),
                    None => self.code(&format!(
                        "Ok(x.scope.for_result({}, rt::ResultType::{:?}))",
                        s(&name),
                        self.result_type
                    )),
                }
            }
        })
    }

    fn formula(
        &mut self,
        imports: &[Ast],
        declarations: &[Ast],
        methods: &[Ast],
        expression: &Ast,
    ) -> Gen {
        for import in imports {
            let _ = self.node(import)?;
        }
        let saved_methods = self.method_index.take();
        let mut declaration_codes = Vec::new();
        for declaration in declarations {
            declaration_codes.push(self.node(declaration)?);
        }
        let mut index = HashMap::new();
        let mut bodies = Vec::new();
        for method in methods {
            if let Ast::NumberMethodDeclarationExpr {
                methodName,
                parameters,
                expression,
                ..
            }
            | Ast::StringMethodDeclarationExpr {
                methodName,
                parameters,
                expression,
                ..
            }
            | Ast::BooleanMethodDeclarationExpr {
                methodName,
                parameters,
                expression,
                ..
            }
            | Ast::ObjectMethodDeclarationExpr {
                methodName,
                parameters,
                expression,
                ..
            } = method
            {
                let slot = self.methods.len() + bodies.len();
                index.insert(methodName.clone(), slot);
                bodies.push((parameters, expression));
            }
        }
        self.method_index = Some(index);
        let base = self.methods.len();
        for (parameters, _) in &bodies {
            let params = match parameters.as_deref() {
                Some(Ast::MethodParametersExpr { values, .. }) => values
                    .iter()
                    .filter_map(|p| match p {
                        Ast::MethodParameterExpr {
                            paramName, r#type, ..
                        } => Some((
                            paramName.clone(),
                            r#type
                                .as_deref()
                                .and_then(ops::parse_declared)
                                .unwrap_or(Declared::Object),
                        )),
                        _ => None,
                    })
                    .collect(),
                _ => Vec::new(),
            };
            self.methods.push((params, None));
        }
        for (offset, (_, expression)) in bodies.iter().enumerate() {
            let saved_declared = self.declared.clone();
            declare_parameters(&mut self.declared, &self.methods[base + offset].0.clone());
            let body = self.node(expression);
            self.declared = saved_declared;
            self.methods[base + offset].1 = Some(body?);
        }
        let expression = self.node(expression)?;
        self.method_index = saved_methods;
        let mut inner = String::new();
        for declaration in &declaration_codes {
            let _ = writeln!(inner, "{declaration}(x)?;");
        }
        let _ = write!(inner, "{expression}(x)");
        let inner = self.code(&inner);
        Ok(self.code(&format!(
            "x.scope.frames.push(rt::HashMap::new());\nlet result = {inner}(x);\nx.scope.frames.pop();\nresult"
        )))
    }

    fn binary_expr(&mut self, node: &Ast) -> Gen {
        let variable = exact_variable_of_binary(node);
        let body = if self.in_condition || !self.result_type.is_number() {
            let mut current = node;
            let mut text = None;
            while let Ast::BinaryExpr {
                left, op, right, ..
            } = current
            {
                if !(op.is_empty() && right.is_empty()) {
                    break;
                }
                match left {
                    AstValue::Node(inner) => current = inner,
                    AstValue::Text { text: t, .. } => {
                        text = Some(t.clone());
                        break;
                    }
                }
            }
            match text {
                Some(text) => self.leaf(&text, node.span())?,
                None if !std::ptr::eq(current, node) => self.node(current)?,
                None => self.number_of(node)?,
            }
        } else {
            self.number_of(node)?
        };
        Ok(match variable {
            Some(name) => self.code(&format!(
                "let resolved = x.scope.any({});\nif resolved != rt::Value::Null {{ return Ok(resolved); }}\n{body}(x)",
                s(&name)
            )),
            None => body,
        })
    }

    fn leaf(&mut self, text: &str, span: Span) -> Gen {
        let literal = self.leaf_literal(text, span)?;
        Ok(match ops::exact_variable(java::strip(text)) {
            Some(name) => self.code(&format!(
                "let resolved = x.scope.any({});\nif resolved != rt::Value::Null {{ return Ok(resolved); }}\n{literal}(x)",
                s(name)
            )),
            None => literal,
        })
    }

    fn leaf_literal(&mut self, raw: &str, span: Span) -> Gen {
        let nt = self.number_type;
        let literal = java::strip(raw);
        match ops::exact_variable(literal) {
            Some(name) => Ok(self.code(&format!(
                "Ok(x.scope.number({}).unwrap_or_else(|| rt::zero({})))",
                s(name),
                nt_lit(nt)
            ))),
            None => self.constant(&ops::parse_number(nt, literal), span),
        }
    }

    fn number_of(&mut self, node: &Ast) -> Gen {
        let nt = self.number_type;
        let span = node.span();
        match node {
            Ast::BinaryExpr {
                left, op, right, ..
            } => {
                let first = self.operand(left, span)?;
                if op.is_empty() && right.is_empty() {
                    return Ok(first);
                }
                let mut body = format!("let mut current = {first}(x)?;\n");
                for (operator, operand) in op.iter().zip(right) {
                    let operator = match Op::parse(operator) {
                        Ok(op) => format!("Ok::<_, rt::EvalError>(rt::Op::{op:?})"),
                        Err(error) => {
                            format!("Err::<rt::Op, rt::EvalError>({})", error_lit(&error, span)?)
                        }
                    };
                    let operand = self.operand(operand, span)?;
                    let _ = writeln!(
                        body,
                        "{{ let value = {operand}(x)?; current = rt::apply_binary({}, {operator}?, &current, &value)?; }}",
                        nt_lit(nt)
                    );
                }
                body.push_str("Ok(current)");
                Ok(self.code(&body))
            }
            other => {
                let inner = self.node(other)?;
                Ok(self.code(&format!(
                    "let value = {inner}(x)?;\nif rt::is_number(&value) {{ return Ok(value); }}\n\
                     if value == rt::Value::Null {{ return Ok(rt::zero({nt})); }}\n\
                     rt::parse_number({nt}, &rt::java_string(&value))",
                    nt = nt_lit(nt)
                )))
            }
        }
    }

    fn operand(&mut self, value: &AstValue, span: Span) -> Gen {
        match value {
            AstValue::Text { text, .. } => self.leaf_literal(text, span),
            AstValue::Node(node) => self.number_of(node),
        }
    }

    fn string_of(&mut self, node: &Ast) -> Gen {
        let inner = self.node(node)?;
        Ok(self.str_code(&format!("Ok(rt::java_string(&{inner}(x)?))")))
    }

    fn string_leaf(&mut self, value: &AstValue) -> Gen {
        match value {
            AstValue::Text { text, .. } => {
                let stripped = java::strip(text);
                match ops::exact_variable(stripped) {
                    Some(name) => Ok(self.str_code(&format!(
                        "Ok(rt::java_string_or_empty(&x.scope.any({})))",
                        s(name)
                    ))),
                    None => {
                        let text = ops::unquote(stripped).unwrap_or(text).to_owned();
                        Ok(self.str_code(&format!("Ok(String::from({}))", s(&text))))
                    }
                }
            }
            AstValue::Node(node) => {
                let inner = self.node(node)?;
                Ok(match exact_variable_of_binary(node) {
                    Some(name) => self.str_code(&format!(
                        "let resolved = x.scope.any({});\nif resolved != rt::Value::Null {{ return Ok(rt::java_string(&resolved)); }}\n\
                         Ok(rt::java_string_or_empty(&{inner}(x)?))",
                        s(&name)
                    )),
                    None => self.str_code(&format!("Ok(rt::java_string_or_empty(&{inner}(x)?))")),
                })
            }
        }
    }

    fn math1(&mut self, function: Math1, arg: &Ast) -> Gen {
        let nt = self.number_type;
        let arg = self.node(arg)?;
        Ok(self.code(&format!(
            "let value = rt::number_arg(&{arg}(x)?)?;\nOk(rt::cast_double({}, rt::math1(rt::Math1::{function:?}, x.scope.base, value)))",
            nt_lit(nt)
        )))
    }

    fn str_fn(&mut self, function: StrFn, value: &Ast) -> Gen {
        let nt = self.number_type;
        let value = self.node(value)?;
        Ok(self.code(&format!(
            "Ok(rt::str_fn(rt::StrFn::{function:?}, &{value}(x)?, {}))",
            nt_lit(nt)
        )))
    }

    fn pred(&mut self, function: Pred, value: &Ast, patterns: &[Ast]) -> Gen {
        let value = self.string_of(value)?;
        let mut body = format!("let value = {value}(x)?;\n");
        for pattern in patterns {
            let pattern = self.string_of(pattern)?;
            let _ = writeln!(
                body,
                "if rt::pred(rt::Pred::{function:?}, &value, &{pattern}(x)?) {{ return Ok(rt::Value::Boolean(true)); }}"
            );
        }
        body.push_str("Ok(rt::Value::Boolean(false))");
        Ok(self.code(&body))
    }

    fn declared_string(&self, operand: &AstValue) -> bool {
        let AstValue::Node(node) = operand else {
            return false;
        };
        match node.as_ref() {
            Ast::StringCastVariableRefExpr { .. } | Ast::StringTypedVariableRefExpr { .. } => {
                return true
            }
            Ast::VariableRefExpr {
                r#type: Some(kind), ..
            } if ops::parse_declared(kind) == Some(Declared::String) => return true,
            _ => {}
        }
        let name = match node.as_ref() {
            Ast::VariableRefExpr { name, .. } => ops::variable_ref_name(name),
            Ast::BinaryExpr { .. } => exact_variable_of_binary(node),
            _ => None,
        };
        name.and_then(|name| self.declared.get(&name).copied()) == Some(Declared::String)
    }

    fn equality_string(&mut self, operand: &AstValue) -> Gen {
        match operand {
            AstValue::Text { text, .. } => {
                Ok(self.str_code(&format!("Ok(String::from({}))", s(text))))
            }
            AstValue::Node(node) => match node.as_ref() {
                Ast::VariableRefExpr { name, .. } => match ops::variable_ref_name(name) {
                    Some(name) => Ok(self.str_code(&format!(
                        "Ok(rt::java_string_or_empty(&x.scope.any({})))",
                        s(&name)
                    ))),
                    None => Ok(self.str_code("Ok(String::new())")),
                },
                other => {
                    let inner = self.node(other)?;
                    Ok(self.str_code(&format!("Ok(rt::java_string_or_empty(&{inner}(x)?))")))
                }
            },
        }
    }

    fn equality_operand(&mut self, operand: EqualityOperand<'_>) -> Gen {
        match operand {
            EqualityOperand::Variable(name, written) => Ok(self.code(&format!(
                "Ok(rt::written_value(&x.scope, {}, {}))",
                s(&name),
                written_lit(written)
            ))),
            EqualityOperand::Computed(node) => self.node(node),
        }
    }

    fn boolean_operand(&mut self, operand: &AstValue) -> Gen {
        match operand {
            AstValue::Node(node) => {
                let inner = self.node(node)?;
                Ok(self.bool_code(&format!("Ok(rt::to_boolean(&{inner}(x)?))")))
            }
            AstValue::Text { text, .. } => {
                let stripped = java::strip(text);
                if stripped.is_empty() {
                    return Ok(self.bool_code("Ok(false)"));
                }
                match ops::exact_variable(stripped) {
                    Some(name) => {
                        Ok(self
                            .bool_code(&format!("Ok(rt::to_boolean(&x.scope.any({})))", s(name))))
                    }
                    None => {
                        let value = ops::to_boolean(&Value::String(stripped.to_owned()));
                        Ok(self.bool_code(&format!("Ok({value})")))
                    }
                }
            }
        }
    }

    fn arguments(&mut self, args: &Option<Box<Ast>>) -> Result<Vec<String>, Unsupported> {
        match args.as_deref() {
            Some(Ast::ArgumentsExpr { values, .. }) => {
                values.iter().map(|v| self.node(v)).collect()
            }
            _ => Ok(Vec::new()),
        }
    }

    fn invoke(&mut self, name: &str, args: &Option<Box<Ast>>, span: Span) -> Gen {
        let nt = self.number_type;
        let name = java::strip(name).to_owned();
        let slot = self
            .method_index
            .as_ref()
            .and_then(|index| index.get(&name).copied());
        let Some(slot) = slot else {
            return self.constant(
                &Err(ops::err(
                    ErrorKind::UnsupportedOperation,
                    format!("Generated AST method not found: {name}"),
                )),
                span,
            );
        };
        let arguments = self.arguments(args)?;
        let params = self.methods[slot].0.clone();
        if params.len() != arguments.len() {
            // Checked before any argument is evaluated, as the closure does.
            let message = format!(
                "Argument count mismatch for method {name}: expected {} but got {}",
                params.len(),
                arguments.len()
            );
            return Ok(self.code(&format!(
                "Err({})",
                err_call(ErrorKind::UnsupportedOperation, &message)
            )));
        }
        let mut body = String::from("let mut bindings = rt::HashMap::new();\n");
        for ((param, declared), argument) in params.iter().zip(&arguments) {
            let _ = writeln!(
                body,
                "{{ let value = {argument}(x)?; bindings.insert(String::from({}), rt::coerce(value, {}, {})); }}",
                s(param),
                declared_lit(*declared),
                nt_lit(nt)
            );
        }
        let _ = write!(
            body,
            "if x.depth >= {max}usize {{ return Err({overflow}); }}\n\
             x.depth += 1;\nlet pushed = !bindings.is_empty();\n\
             if pushed {{ x.scope.frames.push(bindings); }}\n\
             let result = m{slot}(x);\n\
             if pushed {{ x.scope.frames.pop(); }}\nx.depth -= 1;\nresult",
            max = self.program.options.max_call_depth,
            overflow = err_call(ErrorKind::StackOverflow, "method call depth exceeded"),
        );
        Ok(self.code(&body))
    }

    fn external(
        &mut self,
        qualifier: &Option<Box<Ast>>,
        target: &str,
        args: &Option<Box<Ast>>,
        expected: Declared,
    ) -> Gen {
        let nt = self.number_type;
        let name = java::strip(target).to_owned();
        let mut class_name = match qualifier.as_deref() {
            Some(Ast::QualifiedNameExpr { head, tail, .. }) => ops::qualified_name(head, tail),
            _ => String::new(),
        };
        let mut method_name = name.clone();
        if class_name.is_empty() {
            if let Some((class, method)) = self.imports.get(&name) {
                class_name = class.clone();
                if let Some(method) = method {
                    method_name = method.clone();
                }
            }
        } else if let Some((class, _)) = self.imports.get(&class_name) {
            class_name = class.clone();
        }
        if class_name.is_empty() {
            return Ok(self.code(&format!(
                "Err({})",
                err_call(
                    ErrorKind::UnsupportedOperation,
                    &format!("External target is not imported: {name}")
                )
            )));
        }
        let arguments = self.arguments(args)?;
        let code_block = self.program.declares_code_block(&class_name);
        let (class, method) = (s(&class_name), s(&method_name));
        let mut body = format!(
            "if !x.host.external.class_exists({class}) {{\n\
             return Err(rt::code_block_external_error(rt::ExternalError::ClassNotFound, {class}, {method}, {code_block}));\n}}\n\
             let mut values = Vec::with_capacity({});\n",
            arguments.len()
        );
        for argument in &arguments {
            let _ = writeln!(body, "values.push({argument}(x)?);");
        }
        let _ = write!(
            body,
            "let call = rt::ExternalCall {{ class_name: {class}, method_name: {method}, args: &values }};\n\
             match x.host.external.invoke(&call, &x.scope) {{\n\
             Ok(rt::Value::Null) => Ok(rt::Value::Null),\n\
             Ok(value) => Ok(rt::coerce(value, {}, {})),\n\
             Err(error) => Err(rt::code_block_external_error(error, {class}, {method}, {code_block})),\n}}",
            declared_lit(expected),
            nt_lit(nt)
        );
        Ok(self.code(&body))
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    /// The guard of the range (`FI004`): a constant the generator cannot write as Rust is
    /// rejected with its span, never replaced by something else.
    #[test]
    fn constants_that_cannot_be_written_are_rejected() {
        let span = Span { start: 3, end: 7 };
        let object = Value::Object(super::super::HostObject::new("a.B", "b"));
        assert_eq!(value_lit(&object, span).unwrap_err().span, span);
        let parse_error: EvalError = crate::parse("1 +").unwrap_err().into();
        assert!(parse_error.diagnostic.is_some());
        assert_eq!(error_lit(&parse_error, span).unwrap_err().span, span);
        assert!(r_lit(&Err(parse_error), span).is_err());
        // What can be written is exact: bits for floating point, escapes for text.
        assert_eq!(
            value_lit(&Value::Number(0.1), span).unwrap(),
            "rt::Value::Number(f32::from_bits(0x3dcccccd))"
        );
        assert_eq!(
            value_lit(&Value::String("a\"\n😀".into()), span).unwrap(),
            "rt::Value::String(String::from(\"a\\\"\\n😀\"))"
        );
        assert_eq!(
            error_lit(&ops::err(ErrorKind::Arithmetic, "/ by zero"), span).unwrap(),
            "rt::EvalError { kind: rt::ErrorKind::Arithmetic, message: String::from(\"/ by zero\"), diagnostic: None }"
        );
    }

    #[test]
    fn generated_code_has_no_parser_or_tree() {
        let program =
            Program::new("$a * 2 + 1", super::super::Options::new(ResultType::Float)).unwrap();
        let module = generate(&program).unwrap();
        assert!(module.contains("pub fn eval("));
        assert!(!module.contains("Ast"));
        assert!(!module.contains("Program"));
    }
}
