//! The type-neutral reading (issue #289): the second way into the P4 language.
//!
//! The default entry decides a type while it parses: it tries the number rules, then the
//! boolean rules, then the string rules. This entry reads the shape once with
//! `tinyexpression-neutral.ubnf`, which knows no types, and decides the types afterwards, on
//! the finished tree. The result is the typed [`Ast`] the default grammar's root rule gives for the
//! same formula, so everything after it - root selection, root-hint projection, the evaluators -
//! runs unchanged.
//!
//! Two steps, neither of which backtracks:
//! 1. `expression_types` and friends compute which of number / string / boolean an expression can
//!    be, from its literals, operators and functions;
//! 2. the builders pick one of them - the type the position asks for, else a named
//!    [`HiddenRule`] - and build the tree once.
//!
//! The rules the old order of alternatives implied are named in [`HiddenRule`]. They are kept
//! as they are here; issue #291 changes them one at a time.
//!
//! The Java twin is `org.unlaxer.tinyexpression.p4.neutral.TypeNeutralReader`.

use std::cell::RefCell;
use std::collections::HashMap;

use crate::generated::ast::{Ast, AstValue};
use crate::generated::ubnfc_type_neutral::ast as neutral;
use crate::{FrontendError, Span};
use neutral::Ast as Node;
use neutral::Ast::{
    g_TinyExpressionNeutralAST_2e_Call as Call, g_TinyExpressionNeutralAST_2e_Cast as Cast,
    g_TinyExpressionNeutralAST_2e_External as External,
    g_TinyExpressionNeutralAST_2e_Function as Function, g_TinyExpressionNeutralAST_2e_If as If,
    g_TinyExpressionNeutralAST_2e_Infix as Infix, g_TinyExpressionNeutralAST_2e_Match as Match,
    g_TinyExpressionNeutralAST_2e_MemberCall as MemberCall,
    g_TinyExpressionNeutralAST_2e_Membership as Membership,
    g_TinyExpressionNeutralAST_2e_Name as Name, g_TinyExpressionNeutralAST_2e_Numeral as Numeral,
    g_TinyExpressionNeutralAST_2e_Paren as Paren, g_TinyExpressionNeutralAST_2e_Postfix as Postfix,
    g_TinyExpressionNeutralAST_2e_Slice as Slice, g_TinyExpressionNeutralAST_2e_Ternary as Ternary,
    g_TinyExpressionNeutralAST_2e_Text as Text, g_TinyExpressionNeutralAST_2e_Variable as Variable,
};

/// A decision the default entry makes only through the order in which it tries alternatives.
#[derive(Clone, Copy, Debug, Eq, PartialEq)]
pub enum HiddenRule {
    /// An expression that can be any type (a variable, a method call, an `if`) is a number.
    NumberFirst,
    /// An `if` can stand where any type is expected, whatever its branches are.
    IfIsAny,
    /// A parenthesized ternary is a number expression, whatever its branches are.
    TernaryIsNumber,
    /// `==` between two operands of unknown type compares booleans inside a condition.
    ConditionEqualityIsBoolean,
    /// A branch or argument that is a single comparison omits the boolean wrapper (shape only).
    BareComparison,
    /// A formula that is only a variable with a written type is projected to that type. The
    /// projection itself is shared with the default entry (`select_explicit_result_family`).
    RootHint,
}

impl HiddenRule {
    pub const ALL: [Self; 6] = [
        Self::NumberFirst,
        Self::IfIsAny,
        Self::TernaryIsNumber,
        Self::ConditionEqualityIsBoolean,
        Self::BareComparison,
        Self::RootHint,
    ];

    /// The name used in issue #284 and `experiments/type-neutral`.
    pub fn name(self) -> &'static str {
        match self {
            Self::NumberFirst => "number-first",
            Self::IfIsAny => "if-is-any",
            Self::TernaryIsNumber => "ternary-is-number",
            Self::ConditionEqualityIsBoolean => "cond-eq-boolean",
            Self::BareComparison => "bare-comparison",
            Self::RootHint => "root-hint",
        }
    }
}

/// [`crate::parse`] through this entry with one rule switched off, to measure which formulas
/// depend on it. The evaluators only support trees built with every rule.
pub fn parse_without(source: &str, rule: HiddenRule) -> Result<Ast, FrontendError> {
    let ast = crate::frontend::parse_neutral(source, Some(rule))?;
    if rule == HiddenRule::RootHint {
        Ok(ast)
    } else {
        crate::select_explicit_result_family(source, ast)
    }
}

#[derive(Clone, Copy, Debug, Eq, PartialEq)]
enum Type {
    Number,
    String,
    Boolean,
    Object,
}

impl Type {
    fn word(self) -> &'static str {
        match self {
            Self::Number => "number",
            Self::String => "string",
            Self::Boolean => "boolean",
            Self::Object => "object",
        }
    }

    /// The type a word written in the source names (the grammar admits only these).
    fn named(word: &str) -> Self {
        match word {
            "string" | "String" => Self::String,
            "boolean" | "Boolean" => Self::Boolean,
            "object" | "Object" => Self::Object,
            _ => Self::Number,
        }
    }
}

/// The types an expression can be read as. `object` is not among them: every expression can
/// stand for an object, and only an `external` can be nothing else.
#[derive(Clone, Copy, Debug, Eq, PartialEq)]
struct Types(u8);

impl Types {
    const NONE: Self = Self(0);
    const ANY: Self = Self(7);

    fn only(of: Type) -> Self {
        Self(match of {
            Type::Number => 1,
            Type::String => 2,
            Type::Boolean => 4,
            Type::Object => 0,
        })
    }

    fn has(self, of: Type) -> bool {
        self.0 & Self::only(of).0 != 0
    }

    fn and(self, other: Self) -> Self {
        Self(self.0 & other.0)
    }

    fn describe(self) -> String {
        let words: Vec<_> = [Type::Number, Type::String, Type::Boolean]
            .into_iter()
            .filter(|t| self.has(*t))
            .map(Type::word)
            .collect();
        if words.is_empty() {
            "not a value".to_owned()
        } else {
            words.join(" or ")
        }
    }
}

type Built<T> = Result<T, FrontendError>;

fn fail<T>(at: Span, message: String) -> Built<T> {
    Err(FrontendError::TypeMismatch { message, span: at })
}

fn span(value: [usize; 2]) -> Span {
    Span {
        start: value[0],
        end: value[1],
    }
}

fn text_of(value: &str) -> String {
    crate::generated::compat::lexical_text(value)
}

/// Typed views of the generated nodes. The grammar fixes which node stands where.
macro_rules! views {
    ($($view:ident => $kind:ident;)*) => {$(
        fn $view(node: &Node) -> &neutral::$kind {
            match node {
                Node::$kind(inner) => inner,
                other => unreachable!("the type-neutral grammar puts no {other:?} here"),
            }
        }
    )*};
}
views! {
    type_ref_ => g_TinyExpressionNeutralAST_2e_TypeRef;
    case_ => g_TinyExpressionNeutralAST_2e_Case;
    default_ => g_TinyExpressionNeutralAST_2e_Default;
    formula_ => g_TinyExpressionNeutralAST_2e_Formula;
    code_block_ => g_TinyExpressionNeutralAST_2e_CodeBlock;
    import_ => g_TinyExpressionNeutralAST_2e_Import;
    qualified_name_ => g_TinyExpressionNeutralAST_2e_QualifiedName;
    annotation_ => g_TinyExpressionNeutralAST_2e_Annotation;
    annotation_parameter_ => g_TinyExpressionNeutralAST_2e_AnnotationParameter;
    declaration_ => g_TinyExpressionNeutralAST_2e_VariableDeclaration;
    only_if_absent_ => g_TinyExpressionNeutralAST_2e_OnlyIfAbsent;
    method_ => g_TinyExpressionNeutralAST_2e_MethodDeclaration;
    method_parameters_ => g_TinyExpressionNeutralAST_2e_MethodParameters;
    method_parameter_ => g_TinyExpressionNeutralAST_2e_MethodParameter;
}

/// Operands, the operators between them and `.in(...)`, in source order: an expression, or the part
/// of one that a precedence level groups. Never empty, and starts with an operand.
type Items = [Node];

fn items(expression: &Node) -> &Items {
    match expression {
        Infix(infix) => &infix.g_items,
        operand => std::slice::from_ref(operand),
    }
}

fn span_of(items: &Items) -> Span {
    let at = |node: Option<&Node>| node.and_then(Node::span).expect("operands have positions");
    Span {
        start: at(items.first())[0],
        end: at(items.last())[1],
    }
}

/// Items grouped by the operators of one precedence level.
struct Parts<'a> {
    first: &'a Items,
    rest: Vec<(&'a str, &'a Items)>,
}

impl<'a> Parts<'a> {
    fn of(items: &'a Items, operators: &[&str]) -> Self {
        let mut rest: Vec<(&str, &Items)> = Vec::new();
        let mut end = items.len();
        for (at, item) in items.iter().enumerate().rev() {
            if let Node::Text(op) = item {
                if operators.contains(&op.as_str()) {
                    rest.push((op, &items[at + 1..end]));
                    end = at;
                }
            }
        }
        rest.reverse();
        Self {
            first: &items[..end],
            rest,
        }
    }

    fn operators(&self) -> Vec<String> {
        self.rest.iter().map(|(op, _)| (*op).to_owned()).collect()
    }

    fn right<T>(&self, build: impl Fn(&'a Items) -> Built<T>) -> Built<Vec<T>> {
        self.rest.iter().map(|(_, part)| build(part)).collect()
    }
}

// The precedence levels, weakest first. `.in(...)` stands between the comparisons and `+`.
const OR: &[&str] = &["|"];
const AND: &[&str] = &["&"];
const XOR: &[&str] = &["^"];
const COMPARE: &[&str] = &["==", "!=", "<=", ">=", "<", ">"];
const ADD: &[&str] = &["+", "-"];
const MULTIPLY: &[&str] = &["*", "/"];

/// The comparison an expression consists of, when no `|`, `&` or `^` joins it to another.
fn lone_comparison(expression: &Node) -> Option<Parts<'_>> {
    let items = items(expression);
    let joined =
        |item: &Node| matches!(item, Node::Text(op) if matches!(op.as_str(), "|" | "&" | "^"));
    (!items.iter().any(joined)).then(|| Parts::of(items, COMPARE))
}

/// The items before `.in(...)`, when there is one.
fn membership(side: &Items) -> Option<&Items> {
    let at = side.iter().position(|item| matches!(item, Membership(_)))?;
    Some(&side[..at])
}

/// The operand a part consists of, when it has no operator.
fn lone_operand(part: &Items) -> Option<&Node> {
    match part {
        [operand] => Some(operand),
        _ => None,
    }
}

/// The primary an expression consists of, when it has no operator and no suffix.
fn bare(expression: &Node) -> Option<&Node> {
    lone_operand(items(expression)).filter(|operand| !matches!(operand, Postfix(_)))
}

fn is_equality(op: &str) -> bool {
    matches!(op, "==" | "!=")
}

fn member_name(call: &neutral::g_TinyExpressionNeutralAST_2e_MemberCall) -> &str {
    call.g_name.trim_start_matches('.')
}

/// The built-in functions, in the order the typed grammar lists them in its expected sets. Every
/// name has a [`function_type`]; the diagnostics spell the token `BARE_NAME` as these names.
pub(crate) const FUNCTIONS: &[&str] = &[
    "not",
    "toUpperCase",
    "toLowerCase",
    "trim",
    "startsWith",
    "endsWith",
    "contains",
    "isPresent",
    "inTimeRange",
    "inDayTimeRange",
    "sin",
    "cos",
    "tan",
    "sqrt",
    "min",
    "max",
    "random",
    "abs",
    "round",
    "ceil",
    "floor",
    "pow",
    "log",
    "exp",
    "toNum",
    "len",
    "length",
];

/// The `.name(...)` methods; every name has a [`member_type`]. The diagnostics spell the token
/// `MEMBER` as these.
pub(crate) const MEMBERS: &[&str] = &[
    ".toUpperCase",
    ".toLowerCase",
    ".trim",
    ".startsWith",
    ".endsWith",
    ".contains",
    ".length",
];

fn function_type(name: &str) -> Option<Type> {
    Some(match name {
        "sin" | "cos" | "tan" | "sqrt" | "min" | "max" | "random" | "abs" | "round" | "ceil"
        | "floor" | "pow" | "log" | "exp" | "toNum" | "len" | "length" => Type::Number,
        "toUpperCase" | "toLowerCase" | "trim" => Type::String,
        "startsWith" | "endsWith" | "contains" | "isPresent" | "inTimeRange" | "inDayTimeRange"
        | "not" => Type::Boolean,
        _ => return None,
    })
}

/// `unknown name X`, and how to go on when `X` is a function or a word that starts a declaration.
/// The typed grammar said what it expected after these words (`sqrt` → `(`, `var` → `$`); the
/// type-neutral reading reads them as a bare name, so the message says it instead (#290). Same
/// wording as the Java `TypeNeutralReader.unknownName`.
pub(crate) fn unknown_name(name: &str) -> String {
    if function_type(name).is_some() {
        format!("unknown name {name} (a function call is written {name}(...))")
    } else if matches!(name, "var" | "variable") {
        format!("unknown name {name} (a variable declaration is written {name} $name ...;)")
    } else if name == "import" {
        "unknown name import (an import is written import Class#method as name;)".to_owned()
    } else {
        format!("unknown name {name}")
    }
}

fn member_type(name: &str) -> Option<Type> {
    Some(match name {
        "toUpperCase" | "toLowerCase" | "trim" => Type::String,
        "length" => Type::Number,
        "startsWith" | "endsWith" | "contains" => Type::Boolean,
        _ => return None,
    })
}

/// Decides the types of a type-neutral tree and builds the typed one (without the root-hint
/// projection, exactly like the default grammar's root rule).
pub(crate) fn retype(tree: &Node, without: Option<HiddenRule>) -> Built<Ast> {
    Retyper {
        without,
        seen: RefCell::default(),
    }
    .formula(tree)
}

struct Retyper {
    without: Option<HiddenRule>,
    /// Types of the expressions inside parentheses and match cases: they are asked for again
    /// at every enclosing level.
    seen: RefCell<HashMap<*const Node, Types>>,
}

impl Retyper {
    fn applies(&self, rule: HiddenRule) -> bool {
        self.without != Some(rule)
    }

    // ── Step 1: which types can this be? ────────────────────────────────────────────────

    fn expression_types(&self, expression: &Node) -> Types {
        let key: *const Node = expression;
        if let Some(types) = self.seen.borrow().get(&key) {
            return *types;
        }
        let types = match lone_comparison(expression) {
            Some(comparison) if comparison.rest.is_empty() => self.side_types(comparison.first),
            _ => Types::only(Type::Boolean),
        };
        self.seen.borrow_mut().insert(key, types);
        types
    }

    /// One side of a comparison, or an expression without one.
    fn side_types(&self, side: &Items) -> Types {
        if membership(side).is_some() {
            return Types::only(Type::Boolean);
        }
        let sum = Parts::of(side, ADD);
        let first = self.term_types(sum.first);
        if sum.rest.is_empty() {
            return first;
        }
        let all = sum
            .rest
            .iter()
            .fold(first, |types, (_, term)| types.and(self.term_types(term)));
        let strings = sum.rest.iter().all(|(op, _)| *op == "+");
        all.and(if strings {
            Types(Types::only(Type::Number).0 | Types::only(Type::String).0)
        } else {
            Types::only(Type::Number)
        })
    }

    fn term_types(&self, term: &Items) -> Types {
        let product = Parts::of(term, MULTIPLY);
        let first = self.operand_types(&product.first[0]);
        if product.rest.is_empty() {
            return first;
        }
        product
            .rest
            .iter()
            .fold(first, |types, (_, factor)| {
                types.and(self.operand_types(&factor[0]))
            })
            .and(Types::only(Type::Number))
    }

    fn operand_types(&self, operand: &Node) -> Types {
        let Postfix(postfix) = operand else {
            return self.primary_types(operand);
        };
        match postfix.g_suffixes.last() {
            Some(MemberCall(call)) => {
                member_type(member_name(call)).map_or(Types::NONE, Types::only)
            }
            _ => Types::only(Type::String),
        }
    }

    fn primary_types(&self, base: &Node) -> Types {
        match base {
            Numeral(_) => Types::only(Type::Number),
            Text(_) | Cast(_) => Types::only(Type::String),
            Variable(_) | Call(_) => Types::ANY,
            If(_) if self.applies(HiddenRule::IfIsAny) => Types::ANY,
            If(node) => self
                .expression_types(&node.g_thenExpr)
                .and(self.expression_types(&node.g_elseExpr)),
            Paren(node) => match (&node.g_thenExpr, &node.g_elseExpr) {
                (Some(_), Some(_)) if self.applies(HiddenRule::TernaryIsNumber) => {
                    Types::only(Type::Number)
                }
                (Some(then), Some(other)) => self
                    .expression_types(then)
                    .and(self.expression_types(other)),
                _ => self.expression_types(&node.g_value),
            },
            Match(node) => node
                .g_cases
                .iter()
                .map(|case| &case_(case).g_value)
                .chain([&default_(&node.g_defaultCase).g_value])
                .fold(Types::ANY, |types, value| {
                    types.and(self.expression_types(value))
                }),
            External(node) => Types::only(node.g_type.as_deref().map_or(Type::Number, Type::named)),
            Function(node) => function_type(&node.g_name).map_or(Types::NONE, Types::only),
            Name(node) if matches!(node.g_text.as_str(), "true" | "false") => {
                Types::only(Type::Boolean)
            }
            _ => Types::NONE,
        }
    }

    // ── Step 2: build the tree, once ────────────────────────────────────────────────────

    fn typed(&self, expression: &Node, wanted: Type) -> Built<Ast> {
        match wanted {
            Type::Boolean => self.boolean(expression),
            Type::Object => self.object(expression),
            Type::Number | Type::String => {
                match lone_comparison(expression).filter(|comparison| comparison.rest.is_empty()) {
                    Some(comparison) => self.side(comparison.first, wanted),
                    None => fail(
                        span_of(items(expression)),
                        format!("expected a {} expression, found boolean", wanted.word()),
                    ),
                }
            }
        }
    }

    /// One side of a comparison, or the whole of a number or string expression.
    fn side(&self, side: &Items, wanted: Type) -> Built<Ast> {
        if membership(side).is_some() {
            return fail(
                span_of(side),
                format!("expected a {} expression, found boolean", wanted.word()),
            );
        }
        if wanted == Type::Number {
            self.number(side)
        } else {
            self.string(side)
        }
    }

    fn number(&self, side: &Items) -> Built<Ast> {
        let sum = Parts::of(side, ADD);
        Ok(Ast::BinaryExpr {
            span: span_of(side),
            left: self.number_term(sum.first)?,
            op: sum.operators(),
            right: sum.right(|term| self.number_term(term))?,
        })
    }

    fn number_term(&self, term: &Items) -> Built<AstValue> {
        let product = Parts::of(term, MULTIPLY);
        Ok(node(Ast::BinaryExpr {
            span: span_of(term),
            left: self.number_factor(&product.first[0])?,
            op: product.operators(),
            right: product.right(|factor| self.number_factor(&factor[0]))?,
        }))
    }

    fn number_factor(&self, operand: &Node) -> Built<AstValue> {
        match operand {
            Postfix(postfix) => self.member(postfix, Type::Number).map(node),
            Numeral(numeral) => Ok(AstValue::Text {
                text: numeral.g_text.clone(),
                span: word_span(numeral.span, &numeral.g_text),
            }),
            base => self.primary(base, Type::Number).map(node),
        }
    }

    fn string(&self, side: &Items) -> Built<Ast> {
        let at = span_of(side);
        let sum = Parts::of(side, ADD);
        if let Some((op, _)) = sum.rest.iter().find(|(op, _)| *op != "+") {
            return fail(at, format!("{op} needs number operands"));
        }
        Ok(Ast::StringConcatExpr {
            span: at,
            left: self.string_term(sum.first, at)?,
            op: sum.operators(),
            right: sum.right(|term| self.string_term(term, at))?,
        })
    }

    fn string_term(&self, term: &Items, owner: Span) -> Built<AstValue> {
        let Some(operand) = lone_operand(term) else {
            return fail(span_of(term), "* and / need number operands".to_owned());
        };
        Ok(match operand {
            Postfix(postfix) => node(self.slices(postfix)?),
            Text(text) => AstValue::Text {
                text: text_of(&text.g_text),
                span: owner,
            },
            Cast(cast) => node(Ast::StringCastVariableRefExpr {
                span: span(cast.span),
                name: cast.g_name.clone(),
            }),
            Variable(variable)
                if variable.g_type.as_deref().map(type_ref_).is_some_and(|t| {
                    t.g_explicit.is_some() && Type::named(&t.g_name) == Type::String
                }) =>
            {
                node(Ast::StringTypedVariableRefExpr {
                    span: span(variable.span),
                    name: variable.g_name.clone(),
                })
            }
            base => node(self.primary(base, Type::String)?),
        })
    }

    /// `$x.trim()`, `$x[0:3]`, `$x.trim()[1:]`; the language has at most two slices in a row.
    fn slices(&self, postfix: &neutral::g_TinyExpressionNeutralAST_2e_Postfix) -> Built<Ast> {
        let members = postfix
            .g_suffixes
            .iter()
            .take_while(|suffix| matches!(suffix, MemberCall(_)))
            .count();
        let (head, cuts) = postfix.g_suffixes.split_at(members);
        if cuts.is_empty() {
            return self.member(postfix, Type::String);
        }
        if head.len() > 1 || cuts.len() > 2 || cuts.iter().any(|cut| !matches!(cut, Slice(_))) {
            return fail(
                span(postfix.span),
                "a slice takes a variable, a string or one method call, and at most one more slice"
                    .to_owned(),
            );
        }
        let start = postfix.span[0];
        let mut value = None;
        for cut in cuts {
            let Slice(cut) = cut else { unreachable!() };
            let at = Span {
                start,
                end: cut.span[1],
            };
            let receiver = match value.take() {
                Some(sliced) => node(sliced),
                None if head.is_empty() => self.slice_receiver(&postfix.g_base, at)?,
                None => node(self.member_of(&postfix.g_base, &head[0], start, Type::String)?),
            };
            let index = |part: &Option<Box<Node>>| {
                part.as_deref()
                    .map(|part| self.typed(part, Type::Number).map(Box::new))
                    .transpose()
            };
            value = Some(Ast::SliceExpr {
                span: at,
                value: receiver,
                start: index(&cut.g_start)?,
                end: index(&cut.g_end)?,
                step: index(&cut.g_step)?,
            });
        }
        Ok(value.expect("at least one slice"))
    }

    fn slice_receiver(&self, base: &Node, owner: Span) -> Built<AstValue> {
        Ok(match base {
            Text(text) => AstValue::Text {
                text: text_of(&text.g_text),
                span: owner,
            },
            Paren(paren) if paren.g_thenExpr.is_none() => match bare(&paren.g_value) {
                Some(Variable(variable)) => node(variable_ref(variable)),
                _ => node(self.typed(&paren.g_value, Type::String)?),
            },
            Variable(_) | Call(_) | Function(_) | External(_) => {
                node(self.primary(base, Type::String)?)
            }
            _ => return fail(primary_span(base), "this cannot be sliced".to_owned()),
        })
    }

    fn boolean(&self, expression: &Node) -> Built<Ast> {
        let or = items(expression);
        let parts = Parts::of(or, OR);
        Ok(Ast::BooleanOrExpr {
            span: span_of(or),
            left: Box::new(self.boolean_and(parts.first)?),
            op: parts.operators(),
            right: parts.right(|and| self.boolean_and(and))?,
        })
    }

    fn boolean_and(&self, and: &Items) -> Built<Ast> {
        let parts = Parts::of(and, AND);
        Ok(Ast::BooleanAndExpr {
            span: span_of(and),
            left: Box::new(self.boolean_xor(parts.first)?),
            op: parts.operators(),
            right: parts.right(|xor| self.boolean_xor(xor))?,
        })
    }

    fn boolean_xor(&self, xor: &Items) -> Built<Ast> {
        let parts = Parts::of(xor, XOR);
        Ok(Ast::BooleanXorExpr {
            span: span_of(xor),
            left: Box::new(self.boolean_factor(parts.first)?),
            op: parts.operators(),
            right: parts.right(|factor| self.boolean_factor(factor))?,
        })
    }

    fn boolean_factor(&self, factor: &Items) -> Built<Ast> {
        let comparison = Parts::of(factor, COMPARE);
        if !comparison.rest.is_empty() {
            const CONDITION: [Type; 3] = [Type::Boolean, Type::Number, Type::String];
            const NUMBER_FIRST: [Type; 3] = [Type::Number, Type::String, Type::Boolean];
            let order = if self.applies(HiddenRule::ConditionEqualityIsBoolean) {
                &CONDITION
            } else {
                &NUMBER_FIRST
            };
            return Ok(Ast::BooleanFactorExpr {
                span: span_of(factor),
                value: node(self.compare(&comparison, order)?),
            });
        }
        let at = lone_operand(factor).map_or(span_of(factor), operand_span);
        Ok(Ast::BooleanFactorExpr {
            span: at,
            value: self.boolean_atom(factor, at)?,
        })
    }

    /// The type both sides of a comparison are compared as.
    fn compared_as(&self, comparison: &Parts, order: &[Type]) -> Option<Type> {
        let [(op, right)] = comparison.rest[..] else {
            return None;
        };
        let both = self
            .side_types(comparison.first)
            .and(self.side_types(right));
        order
            .iter()
            .copied()
            .find(|of| both.has(*of) && (is_equality(op) || *of == Type::Number))
    }

    fn compare(&self, comparison: &Parts, order: &[Type]) -> Built<Ast> {
        let left = comparison.first;
        let (op, right) = comparison.rest[0];
        if let Some((second, _)) = comparison.rest.get(1) {
            let end = span_of(right).end;
            return fail(
                Span { start: end, end },
                format!("{second} cannot follow another comparison"),
            );
        }
        let at = Span {
            start: span_of(left).start,
            end: span_of(right).end,
        };
        let equality = is_equality(op);
        let op = op.to_owned();
        match self.compared_as(comparison, order) {
            Some(Type::Boolean) => Ok(Ast::BooleanEqualityExpr {
                span: at,
                left: self.boolean_atom(left, at)?,
                op,
                right: self.boolean_atom(right, at)?,
            }),
            Some(Type::String) => Ok(Ast::StringComparisonExpr {
                span: at,
                left: Box::new(self.side(left, Type::String)?),
                op,
                right: Box::new(self.side(right, Type::String)?),
            }),
            Some(_) => Ok(Ast::ComparisonExpr {
                span: at,
                left: Box::new(self.side(left, Type::Number)?),
                op,
                right: Box::new(self.side(right, Type::Number)?),
            }),
            None => {
                let (l, r) = (self.side_types(left), self.side_types(right));
                if l == Types::NONE {
                    self.explain(left)?;
                } else if r == Types::NONE {
                    self.explain(right)?;
                }
                if equality {
                    return fail(
                        span_of(left),
                        format!("{op} cannot compare {} with {}", l.describe(), r.describe()),
                    );
                }
                fail(
                    span_of(if l.has(Type::Number) { right } else { left }),
                    format!("{op} needs number operands"),
                )
            }
        }
    }

    /// Fails with the reason a side that has no possible type is wrong.
    fn explain(&self, side: &Items) -> Built<()> {
        let sum = Parts::of(side, ADD);
        let strings = sum.rest.iter().all(|(op, _)| *op == "+")
            && self.term_types(sum.first) == Types::only(Type::String);
        if strings {
            self.string(side)
        } else {
            self.number(side)
        }
        .map(drop)
    }

    fn boolean_atom(&self, side: &Items, owner: Span) -> Built<AstValue> {
        if let Some(value) = membership(side) {
            let Membership(call) = &side[value.len()] else {
                unreachable!("membership() found it")
            };
            if value.len() + 1 < side.len() {
                return fail(
                    Span {
                        start: call.span[1],
                        end: span_of(side).end,
                    },
                    "only a comparison can follow .in()".to_owned(),
                );
            }
            return Ok(node(Ast::InExpr {
                span: span_of(side),
                value: Box::new(self.string(value)?),
                candidates: call
                    .g_candidates
                    .iter()
                    .map(|candidate| self.plain(candidate, Type::String))
                    .collect::<Built<_>>()?,
            }));
        }
        match lone_operand(side) {
            None => {
                let types = self.side_types(side);
                if types == Types::NONE {
                    self.explain(side)?;
                }
                fail(
                    span_of(side),
                    format!("expected a boolean expression, found {}", types.describe()),
                )
            }
            Some(Postfix(postfix)) => self.member(postfix, Type::Boolean).map(node),
            Some(Name(name)) if matches!(name.g_text.as_str(), "true" | "false") => {
                Ok(AstValue::Text {
                    text: name.g_text.clone(),
                    span: owner,
                })
            }
            Some(base) => self.primary(base, Type::Boolean).map(node),
        }
    }

    fn object(&self, expression: &Node) -> Built<Ast> {
        let types = self.expression_types(expression);
        let value = match [Type::Number, Type::String, Type::Boolean]
            .into_iter()
            .find(|of| types.has(*of))
        {
            Some(of) => self.typed(expression, of)?,
            None => match object_external(expression) {
                Some(base) => self.primary(base, Type::Object)?,
                None => return self.no_type(expression),
            },
        };
        Ok(Ast::ObjectExpr {
            span: span_of(items(expression)),
            value: Box::new(value),
        })
    }

    /// Fails for an expression that can be no type at all, at the part that is wrong.
    fn no_type(&self, expression: &Node) -> Built<Ast> {
        if let Some(comparison) = lone_comparison(expression) {
            self.explain(comparison.first)?;
        }
        fail(
            span_of(items(expression)),
            "this expression has no type".to_owned(),
        )
    }

    // ── Primaries. Most have the same shape whatever type is wanted ──────────────────────

    fn primary(&self, base: &Node, wanted: Type) -> Built<Ast> {
        let at = primary_span(base);
        match base {
            Variable(variable) => Ok(variable_ref(variable)),
            Call(call) => Ok(Ast::MethodInvocationExpr {
                span: at,
                name: call.g_name.clone(),
                args: self.call_arguments(&call.g_args)?,
            }),
            If(node) if self.primary_types(base).has(wanted) => Ok(Ast::IfExpr {
                span: at,
                condition: Box::new(self.boolean(&node.g_condition)?),
                thenExpr: Box::new(self.branch(&node.g_thenExpr)?),
                elseExpr: Box::new(self.branch(&node.g_elseExpr)?),
            }),
            Paren(paren) => match (&paren.g_thenExpr, &paren.g_elseExpr) {
                (Some(then), Some(other)) if self.primary_types(base).has(wanted) => {
                    self.ternary(at, &paren.g_value, then, other)
                }
                (None, _) => self.typed(&paren.g_value, wanted),
                _ => self.wrong_type(base, wanted),
            },
            Match(node) => self.match_(node, wanted),
            External(node) => {
                if node.g_type.as_deref().map_or(Type::Number, Type::named) != wanted {
                    return self.wrong_type(base, wanted);
                }
                let class_name = node.g_className.as_deref().map(|c| Box::new(qualified(c)));
                let name = node.g_name.clone();
                let args = self.call_arguments(&node.g_args)?;
                Ok(match wanted {
                    Type::Number => Ast::ExternalNumberInvocationExpr {
                        span: at,
                        className: class_name,
                        name,
                        args,
                    },
                    Type::String => Ast::ExternalStringInvocationExpr {
                        span: at,
                        className: class_name,
                        name,
                        args,
                    },
                    Type::Boolean => Ast::ExternalBooleanInvocationExpr {
                        span: at,
                        className: class_name,
                        name,
                        args,
                    },
                    Type::Object => Ast::ExternalObjectInvocationExpr {
                        span: at,
                        className: class_name,
                        name,
                        args,
                    },
                })
            }
            Function(node) => match function_type(&node.g_name) {
                None => fail(at, format!("unknown function {}", node.g_name)),
                Some(of) if of != wanted => self.wrong_type(base, wanted),
                Some(_) => self.function(at, &node.g_name, &node.g_args),
            },
            Name(name) if self.primary_types(base) == Types::NONE => {
                fail(at, unknown_name(&name.g_text))
            }
            _ => self.wrong_type(base, wanted),
        }
    }

    fn wrong_type<T>(&self, base: &Node, wanted: Type) -> Built<T> {
        let found = match object_external_base(base) {
            Some(_) => Type::Object.word().to_owned(),
            None => self.primary_types(base).describe(),
        };
        fail(
            primary_span(base),
            format!("expected a {} expression, found {found}", wanted.word()),
        )
    }

    fn ternary(&self, at: Span, condition: &Node, then: &Node, other: &Node) -> Built<Ast> {
        Ok(Ast::TernaryExpr {
            span: at,
            condition: Box::new(self.boolean(condition)?),
            thenExpr: Box::new(self.branch(then)?),
            elseExpr: Box::new(self.branch(other)?),
        })
    }

    fn match_(
        &self,
        source: &neutral::g_TinyExpressionNeutralAST_2e_Match,
        wanted: Type,
    ) -> Built<Ast> {
        macro_rules! build {
            ($matched:ident, $case:ident, $default:ident, $value:ident) => {{
                let value = |node: &Node| -> Built<Box<Ast>> {
                    Ok(Box::new(Ast::$value {
                        span: span_of(items(node)),
                        value: Box::new(self.typed(node, wanted)?),
                    }))
                };
                let case = |node: &Node| -> Built<Ast> {
                    let node = case_(node);
                    Ok(Ast::$case {
                        span: span(node.span),
                        condition: Box::new(self.boolean(&node.g_condition)?),
                        value: value(&node.g_value)?,
                    })
                };
                let default = default_(&source.g_defaultCase);
                Ast::$matched {
                    span: span(source.span),
                    firstCase: Box::new(case(&source.g_cases[0])?),
                    moreCases: source.g_cases[1..].iter().map(case).collect::<Built<_>>()?,
                    defaultCase: Box::new(Ast::$default {
                        span: span(default.span),
                        value: value(&default.g_value)?,
                    }),
                }
            }};
        }
        Ok(match wanted {
            Type::String => build!(
                StringMatchExpr,
                StringCaseExpr,
                StringDefaultCaseExpr,
                StringCaseValueExpr
            ),
            Type::Boolean => build!(
                BooleanMatchExpr,
                BooleanCaseExpr,
                BooleanDefaultCaseExpr,
                BooleanCaseValueExpr
            ),
            _ => build!(
                NumberMatchExpr,
                NumberCaseExpr,
                NumberDefaultCaseExpr,
                NumberCaseValueExpr
            ),
        })
    }

    fn function(&self, at: Span, name: &str, args: &[Node]) -> Built<Ast> {
        let (least, most) = match name {
            "random" => (0, 0),
            "min" | "max" => (1, usize::MAX),
            "startsWith" | "endsWith" | "contains" => (2, usize::MAX),
            "pow" | "toNum" | "inTimeRange" => (2, 2),
            "inDayTimeRange" => (4, 4),
            _ => (1, 1),
        };
        if args.len() < least || args.len() > most {
            return fail(at, format!("{name} does not take {} arguments", args.len()));
        }
        let any = |i: usize| self.argument(&args[i]).map(Box::new);
        let typed = |i: usize, of: Type| self.plain(&args[i], of).map(Box::new);
        let rest = || -> Built<Vec<Ast>> { args[1..].iter().map(|a| self.argument(a)).collect() };
        let patterns = || -> Built<Vec<Ast>> {
            args[1..]
                .iter()
                .map(|a| self.plain(a, Type::String))
                .collect()
        };
        macro_rules! unary {
            ($kind:ident) => {
                Ast::$kind {
                    span: at,
                    arg: any(0)?,
                }
            };
        }
        macro_rules! of_string {
            ($kind:ident) => {
                Ast::$kind {
                    span: at,
                    value: typed(0, Type::String)?,
                }
            };
        }
        macro_rules! predicate {
            ($kind:ident) => {
                Ast::$kind {
                    span: at,
                    value: typed(0, Type::String)?,
                    patterns: patterns()?,
                }
            };
        }
        Ok(match name {
            "sin" => unary!(SinExpr),
            "cos" => unary!(CosExpr),
            "tan" => unary!(TanExpr),
            "sqrt" => unary!(SqrtExpr),
            "abs" => unary!(AbsExpr),
            "round" => unary!(RoundExpr),
            "ceil" => unary!(CeilExpr),
            "floor" => unary!(FloorExpr),
            "log" => unary!(LogExpr),
            "exp" => unary!(ExpExpr),
            "random" => Ast::RandomExpr { span: at },
            "min" => Ast::MinExpr {
                span: at,
                first: any(0)?,
                rest: rest()?,
            },
            "max" => Ast::MaxExpr {
                span: at,
                first: any(0)?,
                rest: rest()?,
            },
            "pow" => Ast::PowExpr {
                span: at,
                base: any(0)?,
                exponent: any(1)?,
            },
            "toNum" => Ast::ToNumExpr {
                span: at,
                value: typed(0, Type::String)?,
                defaultValue: any(1)?,
            },
            "len" | "length" => of_string!(LengthExpr),
            "toUpperCase" => of_string!(ToUpperCaseExpr),
            "toLowerCase" => of_string!(ToLowerCaseExpr),
            "trim" => of_string!(TrimExpr),
            "startsWith" => predicate!(StartsWithExpr),
            "endsWith" => predicate!(EndsWithExpr),
            "contains" => predicate!(ContainsExpr),
            "isPresent" => match bare(&args[0]) {
                Some(Variable(variable)) => Ast::IsPresentExpr {
                    span: at,
                    value: Box::new(variable_ref(variable)),
                },
                _ => {
                    return fail(
                        span_of(items(&args[0])),
                        "isPresent takes a variable".to_owned(),
                    )
                }
            },
            "inTimeRange" => Ast::InTimeRangeExpr {
                span: at,
                startHour: typed(0, Type::Number)?,
                endHour: typed(1, Type::Number)?,
            },
            "inDayTimeRange" => Ast::InDayTimeRangeExpr {
                span: at,
                startDay: day(&args[0])?,
                startHour: typed(1, Type::Number)?,
                endDay: day(&args[2])?,
                endHour: typed(3, Type::Number)?,
            },
            _ => Ast::NotExpr {
                span: at,
                value: typed(0, Type::Boolean)?,
            },
        })
    }

    /// `$x.trim()`: exactly one call on a receiver the language allows.
    fn member(
        &self,
        postfix: &neutral::g_TinyExpressionNeutralAST_2e_Postfix,
        wanted: Type,
    ) -> Built<Ast> {
        match postfix.g_suffixes.as_slice() {
            [call @ MemberCall(_)] => {
                self.member_of(&postfix.g_base, call, postfix.span[0], wanted)
            }
            [.., Slice(_)] => fail(
                span(postfix.span),
                format!("expected a {} expression, found string", wanted.word()),
            ),
            _ => fail(
                span(postfix.span),
                "a method call can only follow a variable".to_owned(),
            ),
        }
    }

    fn member_of(&self, base: &Node, call: &Node, start: usize, wanted: Type) -> Built<Ast> {
        let MemberCall(call) = call else {
            unreachable!("checked by the callers")
        };
        let at = Span {
            start,
            end: call.span[1],
        };
        let name = member_name(call);
        let args = &call.g_args;
        match member_type(name) {
            None => return fail(span(call.span), format!("unknown method .{name}()")),
            Some(of) if of != wanted => {
                return fail(
                    at,
                    format!(
                        "expected a {} expression, found {}",
                        wanted.word(),
                        of.word()
                    ),
                )
            }
            Some(of) if (of == Type::Boolean) == args.is_empty() => {
                return fail(
                    span(call.span),
                    format!(".{name}() does not take {} arguments", args.len()),
                )
            }
            Some(_) => {}
        }
        let receiver = match base {
            Variable(variable) => variable_ref(variable),
            Function(function)
                if wanted == Type::Boolean
                    && function_type(&function.g_name) == Some(Type::String) =>
            {
                self.primary(base, Type::String)?
            }
            _ => {
                return fail(
                    primary_span(base),
                    format!(".{name}() can only follow a variable"),
                )
            }
        };
        let value = Box::new(receiver);
        let patterns = args
            .iter()
            .map(|a| self.plain(a, Type::String))
            .collect::<Built<_>>()?;
        Ok(match name {
            "toUpperCase" => Ast::ToUpperCaseDotExpr { span: at, value },
            "toLowerCase" => Ast::ToLowerCaseDotExpr { span: at, value },
            "trim" => Ast::TrimDotExpr { span: at, value },
            "length" => Ast::LengthDotExpr { span: at, value },
            "startsWith" => Ast::StartsWithDotExpr {
                span: at,
                value,
                patterns,
            },
            "endsWith" => Ast::EndsWithDotExpr {
                span: at,
                value,
                patterns,
            },
            _ => Ast::ContainsDotExpr {
                span: at,
                value,
                patterns,
            },
        })
    }

    // ── Positions that ask for no type ──────────────────────────────────────────────────

    /// The type of an expression whose position accepts any.
    fn open(&self, expression: &Node) -> Option<Type> {
        let order = if self.applies(HiddenRule::NumberFirst) {
            [Type::Number, Type::Boolean, Type::String]
        } else {
            [Type::String, Type::Boolean, Type::Number]
        };
        let types = self.expression_types(expression);
        order
            .into_iter()
            .find(|of| types.has(*of))
            .or_else(|| object_external(expression).map(|_| Type::Object))
    }

    fn bare_comparison(&self, expression: &Node, order: &[Type]) -> Built<Option<Ast>> {
        lone_comparison(expression)
            .filter(|_| self.applies(HiddenRule::BareComparison))
            .filter(|comparison| self.compared_as(comparison, order).is_some())
            .map(|comparison| self.compare(&comparison, order))
            .transpose()
    }

    fn call_arguments(&self, args: &[Node]) -> Built<Option<Box<Ast>>> {
        if args.is_empty() {
            return Ok(None);
        }
        Ok(Some(Box::new(Ast::ArgumentsExpr {
            span: Span {
                start: span_of(items(&args[0])).start,
                end: span_of(items(&args[args.len() - 1])).end,
            },
            values: args
                .iter()
                .map(|a| self.argument(a))
                .collect::<Built<_>>()?,
        })))
    }

    fn argument(&self, argument: &Node) -> Built<Ast> {
        let at = span_of(items(argument));
        let value = match argument {
            Ternary(node) => {
                self.ternary(at, &node.g_condition, &node.g_thenExpr, &node.g_elseExpr)?
            }
            _ => match self.bare_comparison(argument, &[Type::Number, Type::String])? {
                Some(comparison) => comparison,
                None => self.expression(argument)?,
            },
        };
        Ok(Ast::ArgumentExpressionExpr {
            span: at,
            value: Box::new(value),
        })
    }

    /// An argument whose position asks for a type; a ternary cannot stand there.
    fn plain(&self, argument: &Node, wanted: Type) -> Built<Ast> {
        if matches!(argument, Ternary(_)) {
            return fail(
                span_of(items(argument)),
                format!("expected a {} expression, found a ternary", wanted.word()),
            );
        }
        self.typed(argument, wanted)
    }

    fn branch(&self, expression: &Node) -> Built<Ast> {
        let order = [Type::Number, Type::String, Type::Boolean];
        let value = match self.bare_comparison(expression, &order)? {
            Some(comparison) => comparison,
            None => match self.open(expression) {
                Some(of) => self.typed(expression, of)?,
                None => self.no_type(expression)?,
            },
        };
        Ok(Ast::BranchExpressionExpr {
            span: span_of(items(expression)),
            value: Box::new(value),
        })
    }

    fn expression(&self, expression: &Node) -> Built<Ast> {
        let value = match (self.open(expression), bare(expression)) {
            (Some(of), _) => self.typed(expression, of)?,
            (None, Some(Paren(paren))) if paren.g_thenExpr.is_none() => {
                self.expression(&paren.g_value)?
            }
            _ => self.no_type(expression)?,
        };
        Ok(Ast::ExpressionExpr {
            span: span_of(items(expression)),
            value: Box::new(value),
        })
    }

    // ── Declarations, methods, the whole formula ────────────────────────────────────────

    fn declaration(&self, source: &Node) -> Built<Ast> {
        let source = declaration_(source);
        let of = match (&source.g_type, &source.g_value) {
            (Some(written), _) => Type::named(&type_ref_(written).g_name),
            (None, None) => Type::Number,
            (None, Some(value)) => {
                let types = self.expression_types(value);
                [Type::Number, Type::String, Type::Boolean]
                    .into_iter()
                    .find(|of| types.has(*of))
                    .unwrap_or(Type::Object)
            }
        };
        let at = span(source.span);
        let name = source.g_name.clone();
        let absent = source.g_onlyIfAbsent.as_deref().map(|only| {
            Box::new(Ast::OnlyIfAbsentExpr {
                span: span(only_if_absent_(only).span),
            })
        });
        let value = source
            .g_value
            .as_deref()
            .map(|value| self.typed(value, of).map(Box::new))
            .transpose()?;
        let desc = source.g_description.as_deref().map(text_of);
        macro_rules! build {
            ($kind:ident) => {
                Ast::$kind {
                    span: at,
                    varName: name,
                    onlyIfAbsent: absent,
                    value,
                    desc,
                }
            };
        }
        Ok(match of {
            Type::Number => build!(NumberVariableDeclarationExpr),
            Type::String => build!(StringVariableDeclarationExpr),
            Type::Boolean => build!(BooleanVariableDeclarationExpr),
            Type::Object => build!(ObjectVariableDeclarationExpr),
        })
    }

    fn method(&self, source: &Node) -> Built<Ast> {
        let source = method_(source);
        let of = Type::named(&source.g_type);
        let at = span(source.span);
        let name = source.g_name.clone();
        let parameters = source.g_parameters.as_deref().map(|parameters| {
            let parameters = method_parameters_(parameters);
            Box::new(Ast::MethodParametersExpr {
                span: span(parameters.span),
                values: parameters
                    .g_values
                    .iter()
                    .map(|parameter| {
                        let parameter = method_parameter_(parameter);
                        Ast::MethodParameterExpr {
                            span: span(parameter.span),
                            paramName: parameter.g_name.clone(),
                            r#type: parameter.g_type.clone(),
                        }
                    })
                    .collect(),
            })
        });
        let body = Box::new(self.typed(&source.g_expression, of)?);
        macro_rules! build {
            ($kind:ident) => {
                Ast::$kind {
                    span: at,
                    methodName: name,
                    parameters,
                    expression: body,
                }
            };
        }
        Ok(match of {
            Type::Number => build!(NumberMethodDeclarationExpr),
            Type::String => build!(StringMethodDeclarationExpr),
            Type::Boolean => build!(BooleanMethodDeclarationExpr),
            Type::Object => build!(ObjectMethodDeclarationExpr),
        })
    }

    fn formula(&self, source: &Node) -> Built<Ast> {
        let source = formula_(source);
        let declarations = source
            .g_declarations
            .iter()
            .map(|declaration| self.declaration(declaration))
            .collect::<Built<_>>()?;
        // Annotations leave nothing in the typed tree, but their values must be expressions.
        for annotation in &source.g_annotations {
            for parameter in &annotation_(annotation).g_parameters {
                self.expression(&annotation_parameter_(parameter).g_value)?;
            }
        }
        Ok(Ast::FormulaExpr {
            span: span(source.span),
            imports: source.g_imports.iter().map(import).collect(),
            declarations,
            expression: Box::new(self.expression(&source.g_expression)?),
            methods: source
                .g_methods
                .iter()
                .map(|method| self.method(method))
                .collect::<Built<_>>()?,
            codeBlocks: source
                .g_codeBlocks
                .iter()
                .map(|block| {
                    let block = code_block_(block);
                    Ast::CodeBlockExpr {
                        span: span(block.span),
                        source: block.g_source.clone(),
                    }
                })
                .collect(),
        })
    }
}

fn node(ast: Ast) -> AstValue {
    AstValue::Node(Box::new(ast))
}

fn variable_ref(variable: &neutral::g_TinyExpressionNeutralAST_2e_Variable) -> Ast {
    Ast::VariableRefExpr {
        span: span(variable.span),
        name: variable.g_name.clone(),
        r#type: variable
            .g_type
            .as_deref()
            .map(|written| type_ref_(written).g_name.clone()),
    }
}

fn qualified(name: &Node) -> Ast {
    let name = qualified_name_(name);
    Ast::QualifiedNameExpr {
        span: span(name.span),
        head: name.g_head.clone(),
        tail: name.g_tail.clone(),
    }
}

fn import(source: &Node) -> Ast {
    let source = import_(source);
    Ast::ImportDeclarationExpr {
        span: span(source.span),
        className: Box::new(qualified(&source.g_className)),
        method: source.g_method.clone(),
        alias: source.g_alias.clone(),
    }
}

fn day(argument: &Node) -> Built<String> {
    match bare(argument) {
        Some(Name(name))
            if matches!(
                name.g_text.as_str(),
                "MONDAY" | "TUESDAY" | "WEDNESDAY" | "THURSDAY" | "FRIDAY" | "SATURDAY" | "SUNDAY"
            ) =>
        {
            Ok(name.g_text.clone())
        }
        _ => fail(
            span_of(items(argument)),
            "expected a day of the week (MONDAY to SUNDAY)".to_owned(),
        ),
    }
}

fn object_external_base(base: &Node) -> Option<&Node> {
    matches!(base, External(node) if node.g_type.as_deref() == Some("object")).then_some(base)
}

/// The `external returning as object` call an expression consists of.
fn object_external(expression: &Node) -> Option<&Node> {
    bare(expression).and_then(object_external_base)
}

/// A token without the blanks after it, which belong to the node that holds it.
fn word_span(node: [usize; 2], word: &str) -> Span {
    Span {
        start: node[0],
        end: node[0] + word.chars().count(),
    }
}

/// The published tree does not count the blanks after `true` as part of it.
fn primary_span(base: &Node) -> Span {
    let at = base.span().expect("a primary has a position");
    match base {
        Name(name) => word_span(at, &name.g_text),
        _ => span(at),
    }
}

fn operand_span(operand: &Node) -> Span {
    match operand {
        Postfix(postfix) => span(postfix.span),
        base => primary_span(base),
    }
}

#[cfg(test)]
mod spelled_names {
    use super::*;

    #[test]
    fn every_spelled_name_is_one_the_reader_types() {
        for name in FUNCTIONS {
            assert!(function_type(name).is_some(), "{name}");
        }
        for name in MEMBERS {
            assert!(
                member_type(name.trim_start_matches('.')).is_some(),
                "{name}"
            );
        }
    }

    #[test]
    fn unknown_names_say_how_to_go_on_after_a_function_or_a_declaration_word() {
        assert_eq!(
            unknown_name("sqrt"),
            "unknown name sqrt (a function call is written sqrt(...))"
        );
        assert_eq!(
            unknown_name("var"),
            "unknown name var (a variable declaration is written var $name ...;)"
        );
        assert_eq!(
            unknown_name("import"),
            "unknown name import (an import is written import Class#method as name;)"
        );
        assert_eq!(unknown_name("absent"), "unknown name absent");
    }
}
