//! The type-neutral reading (issue #289): the second way into the P4 language.
//!
//! The default entry decides a type while it parses: it tries the number rules, then the
//! boolean rules, then the string rules. This entry reads the shape once with
//! `tinyexpression-neutral.ubnf`, which knows no types, and decides the types afterwards, on
//! the finished tree. The result is the same typed [`Ast`] the default entry returns for the
//! same formula (`Raw Formula`, before the root-hint projection), so every evaluator runs on it
//! unchanged.
//!
//! Two steps, neither of which backtracks:
//! 1. [`Retyper::expression_types`] and friends compute which of number / string / boolean an
//!    expression can be, from its literals, operators and functions;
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
    g_TinyExpressionNeutralAST_2e_Match as Match,
    g_TinyExpressionNeutralAST_2e_MemberCall as MemberCall,
    g_TinyExpressionNeutralAST_2e_Name as Name, g_TinyExpressionNeutralAST_2e_Numeral as Numeral,
    g_TinyExpressionNeutralAST_2e_Paren as Paren, g_TinyExpressionNeutralAST_2e_Slice as Slice,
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

    fn when(self, condition: bool) -> Self {
        if condition {
            self
        } else {
            Self::NONE
        }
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
    or_ => g_TinyExpressionNeutralAST_2e_Or;
    and_ => g_TinyExpressionNeutralAST_2e_And;
    xor_ => g_TinyExpressionNeutralAST_2e_Xor;
    comparison_ => g_TinyExpressionNeutralAST_2e_Comparison;
    membership_ => g_TinyExpressionNeutralAST_2e_Membership;
    additive_ => g_TinyExpressionNeutralAST_2e_Additive;
    multiplicative_ => g_TinyExpressionNeutralAST_2e_Multiplicative;
    postfix_ => g_TinyExpressionNeutralAST_2e_Postfix;
    arguments_ => g_TinyExpressionNeutralAST_2e_Arguments;
    argument_ => g_TinyExpressionNeutralAST_2e_Argument;
    type_ref_ => g_TinyExpressionNeutralAST_2e_TypeRef;
    case_ => g_TinyExpressionNeutralAST_2e_Case;
    default_ => g_TinyExpressionNeutralAST_2e_Default;
    case_value_ => g_TinyExpressionNeutralAST_2e_CaseValue;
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

type Postfix = neutral::g_TinyExpressionNeutralAST_2e_Postfix;
type Comparison = neutral::g_TinyExpressionNeutralAST_2e_Comparison;
type Additive = neutral::g_TinyExpressionNeutralAST_2e_Additive;
type Membership = neutral::g_TinyExpressionNeutralAST_2e_Membership;

/// The comparison an expression consists of, when no `|`, `&` or `^` joins it to another.
fn lone_comparison(expression: &Node) -> Option<&Comparison> {
    let or = or_(expression);
    let and = and_(&or.g_left);
    let xor = xor_(&and.g_left);
    (or.g_op.is_empty() && and.g_op.is_empty() && xor.g_op.is_empty())
        .then(|| comparison_(&xor.g_left))
}

/// The operand an addition consists of, when it has no operator.
fn lone_postfix(additive: &Additive) -> Option<&Postfix> {
    let term = multiplicative_(&additive.g_left);
    (additive.g_op.is_empty() && term.g_op.is_empty()).then(|| postfix_(&term.g_left))
}

/// The primary an expression consists of, when it has no operator and no suffix.
fn bare(expression: &Node) -> Option<&Node> {
    let comparison = lone_comparison(expression).filter(|c| c.g_op.is_none())?;
    let membership = membership_(&comparison.g_left);
    if membership.g_candidates.is_some() {
        return None;
    }
    let postfix = lone_postfix(additive_(&membership.g_value))?;
    postfix.g_suffixes.is_empty().then_some(&*postfix.g_base)
}

fn is_equality(op: &str) -> bool {
    matches!(op, "==" | "!=")
}

fn member_name(call: &neutral::g_TinyExpressionNeutralAST_2e_MemberCall) -> &str {
    call.g_name.trim_start_matches('.')
}

fn arguments(args: &Option<Box<Node>>) -> &[Node] {
    args.as_deref().map_or(&[], |a| &arguments_(a).g_values)
}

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
            Some(comparison) if comparison.g_op.is_none() => {
                self.membership_types(membership_(&comparison.g_left))
            }
            _ => Types::only(Type::Boolean),
        };
        self.seen.borrow_mut().insert(key, types);
        types
    }

    fn membership_types(&self, membership: &Membership) -> Types {
        if membership.g_candidates.is_some() {
            Types::only(Type::Boolean)
        } else {
            self.additive_types(additive_(&membership.g_value))
        }
    }

    fn additive_types(&self, additive: &Additive) -> Types {
        let first = self.term_types(&additive.g_left);
        if additive.g_op.is_empty() {
            return first;
        }
        let all = additive
            .g_right
            .iter()
            .fold(first, |types, term| types.and(self.term_types(term)));
        Types(
            all.and(Types::only(Type::Number)).0
                | all
                    .and(Types::only(Type::String))
                    .when(additive.g_op.iter().all(|op| op == "+"))
                    .0,
        )
    }

    fn term_types(&self, term: &Node) -> Types {
        let term = multiplicative_(term);
        let first = self.postfix_types(postfix_(&term.g_left));
        if term.g_op.is_empty() {
            return first;
        }
        term.g_right
            .iter()
            .fold(first, |types, factor| {
                types.and(self.postfix_types(postfix_(factor)))
            })
            .and(Types::only(Type::Number))
    }

    fn postfix_types(&self, postfix: &Postfix) -> Types {
        match postfix.g_suffixes.last() {
            None => self.primary_types(&postfix.g_base),
            Some(MemberCall(call)) => {
                member_type(member_name(call)).map_or(Types::NONE, Types::only)
            }
            Some(_) => Types::only(Type::String),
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
                    types.and(self.expression_types(&case_value_(value).g_value))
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
                let at = span(or_(expression).span);
                let Some(comparison) =
                    lone_comparison(expression).filter(|comparison| comparison.g_op.is_none())
                else {
                    return fail(
                        at,
                        format!("expected a {} expression, found boolean", wanted.word()),
                    );
                };
                self.operand(membership_(&comparison.g_left), wanted)
            }
        }
    }

    /// One side of a comparison, or the whole of a number or string expression.
    fn operand(&self, membership: &Membership, wanted: Type) -> Built<Ast> {
        if membership.g_candidates.is_some() {
            return fail(
                span(membership.span),
                format!("expected a {} expression, found boolean", wanted.word()),
            );
        }
        let additive = additive_(&membership.g_value);
        if wanted == Type::Number {
            self.number(additive)
        } else {
            self.string(additive)
        }
    }

    fn number(&self, additive: &Additive) -> Built<Ast> {
        Ok(Ast::BinaryExpr {
            span: span(additive.span),
            left: self.number_term(&additive.g_left)?,
            op: additive.g_op.clone(),
            right: additive
                .g_right
                .iter()
                .map(|term| self.number_term(term))
                .collect::<Built<_>>()?,
        })
    }

    fn number_term(&self, term: &Node) -> Built<AstValue> {
        let term = multiplicative_(term);
        Ok(node(Ast::BinaryExpr {
            span: span(term.span),
            left: self.number_factor(postfix_(&term.g_left))?,
            op: term.g_op.clone(),
            right: term
                .g_right
                .iter()
                .map(|factor| self.number_factor(postfix_(factor)))
                .collect::<Built<_>>()?,
        }))
    }

    fn number_factor(&self, postfix: &Postfix) -> Built<AstValue> {
        if !postfix.g_suffixes.is_empty() {
            return self.member(postfix, Type::Number).map(node);
        }
        match &*postfix.g_base {
            Numeral(numeral) => Ok(AstValue::Text {
                text: numeral.g_text.clone(),
                span: word_span(numeral.span, &numeral.g_text),
            }),
            base => self.primary(base, Type::Number).map(node),
        }
    }

    fn string(&self, additive: &Additive) -> Built<Ast> {
        let at = span(additive.span);
        if let Some(op) = additive.g_op.iter().find(|op| *op != "+") {
            return fail(at, format!("{op} needs number operands"));
        }
        Ok(Ast::StringConcatExpr {
            span: at,
            left: self.string_term(&additive.g_left, at)?,
            op: additive.g_op.clone(),
            right: additive
                .g_right
                .iter()
                .map(|term| self.string_term(term, at))
                .collect::<Built<_>>()?,
        })
    }

    fn string_term(&self, term: &Node, owner: Span) -> Built<AstValue> {
        let term = multiplicative_(term);
        if let Some(op) = term.g_op.first() {
            return fail(span(term.span), format!("{op} needs number operands"));
        }
        let postfix = postfix_(&term.g_left);
        if !postfix.g_suffixes.is_empty() {
            return self.slices(postfix).map(node);
        }
        Ok(match &*postfix.g_base {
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
    fn slices(&self, postfix: &Postfix) -> Built<Ast> {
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
        let or = or_(expression);
        Ok(Ast::BooleanOrExpr {
            span: span(or.span),
            left: Box::new(self.boolean_and(&or.g_left)?),
            op: or.g_op.clone(),
            right: or
                .g_right
                .iter()
                .map(|and| self.boolean_and(and))
                .collect::<Built<_>>()?,
        })
    }

    fn boolean_and(&self, and: &Node) -> Built<Ast> {
        let and = and_(and);
        Ok(Ast::BooleanAndExpr {
            span: span(and.span),
            left: Box::new(self.boolean_xor(&and.g_left)?),
            op: and.g_op.clone(),
            right: and
                .g_right
                .iter()
                .map(|xor| self.boolean_xor(xor))
                .collect::<Built<_>>()?,
        })
    }

    fn boolean_xor(&self, xor: &Node) -> Built<Ast> {
        let xor = xor_(xor);
        Ok(Ast::BooleanXorExpr {
            span: span(xor.span),
            left: Box::new(self.boolean_factor(comparison_(&xor.g_left))?),
            op: xor.g_op.clone(),
            right: xor
                .g_right
                .iter()
                .map(|comparison| self.boolean_factor(comparison_(comparison)))
                .collect::<Built<_>>()?,
        })
    }

    fn boolean_factor(&self, comparison: &Comparison) -> Built<Ast> {
        if comparison.g_op.is_some() {
            const CONDITION: [Type; 3] = [Type::Boolean, Type::Number, Type::String];
            const NUMBER_FIRST: [Type; 3] = [Type::Number, Type::String, Type::Boolean];
            let order = if self.applies(HiddenRule::ConditionEqualityIsBoolean) {
                &CONDITION
            } else {
                &NUMBER_FIRST
            };
            return Ok(Ast::BooleanFactorExpr {
                span: span(comparison.span),
                value: node(self.compare(comparison, order)?),
            });
        }
        let membership = membership_(&comparison.g_left);
        let at = if membership.g_candidates.is_some() {
            span(membership.span)
        } else {
            lone_postfix(additive_(&membership.g_value)).map_or(span(membership.span), postfix_span)
        };
        Ok(Ast::BooleanFactorExpr {
            span: at,
            value: self.boolean_atom(membership, at)?,
        })
    }

    /// The type both sides of a comparison are compared as.
    fn compared_as(&self, comparison: &Comparison, order: &[Type]) -> Option<Type> {
        let equality = is_equality(comparison.g_op.as_deref()?);
        let right = comparison.g_right.as_deref()?;
        let both = self
            .membership_types(membership_(&comparison.g_left))
            .and(self.membership_types(membership_(right)));
        order
            .iter()
            .copied()
            .find(|of| both.has(*of) && (equality || *of == Type::Number))
    }

    fn compare(&self, comparison: &Comparison, order: &[Type]) -> Built<Ast> {
        let at = span(comparison.span);
        let op = comparison.g_op.clone().expect("a comparison");
        let left = membership_(&comparison.g_left);
        let right = membership_(comparison.g_right.as_deref().expect("a comparison"));
        match self.compared_as(comparison, order) {
            Some(Type::Boolean) => Ok(Ast::BooleanEqualityExpr {
                span: at,
                left: self.boolean_atom(left, at)?,
                op,
                right: self.boolean_atom(right, at)?,
            }),
            Some(Type::String) => Ok(Ast::StringComparisonExpr {
                span: at,
                left: Box::new(self.operand(left, Type::String)?),
                op,
                right: Box::new(self.operand(right, Type::String)?),
            }),
            Some(_) => Ok(Ast::ComparisonExpr {
                span: at,
                left: Box::new(self.operand(left, Type::Number)?),
                op,
                right: Box::new(self.operand(right, Type::Number)?),
            }),
            None => {
                let (l, r) = (self.membership_types(left), self.membership_types(right));
                if l == Types::NONE {
                    self.explain(left)?;
                } else if r == Types::NONE {
                    self.explain(right)?;
                }
                let message = if is_equality(&op) {
                    format!("{op} cannot compare {} with {}", l.describe(), r.describe())
                } else {
                    format!("{op} needs number operands")
                };
                let numbers_on_left = !is_equality(&op) && l.has(Type::Number);
                fail(
                    span(if numbers_on_left {
                        right.span
                    } else {
                        left.span
                    }),
                    message,
                )
            }
        }
    }

    /// Fails with the reason an operand that has no possible type is wrong.
    fn explain(&self, membership: &Membership) -> Built<()> {
        let additive = additive_(&membership.g_value);
        let strings = additive.g_op.iter().all(|op| op == "+")
            && self.term_types(&additive.g_left) == Types::only(Type::String);
        if strings {
            self.string(additive)
        } else {
            self.number(additive)
        }
        .map(drop)
    }

    fn boolean_atom(&self, membership: &Membership, owner: Span) -> Built<AstValue> {
        let additive = additive_(&membership.g_value);
        if let Some(candidates) = &membership.g_candidates {
            return Ok(node(Ast::InExpr {
                span: span(membership.span),
                value: Box::new(self.string(additive)?),
                candidates: arguments_(candidates)
                    .g_values
                    .iter()
                    .map(|candidate| self.plain(candidate, Type::String))
                    .collect::<Built<_>>()?,
            }));
        }
        let Some(postfix) = lone_postfix(additive) else {
            if self.additive_types(additive) == Types::NONE {
                self.explain(membership)?;
            }
            return fail(
                span(additive.span),
                format!(
                    "expected a boolean expression, found {}",
                    self.additive_types(additive).describe()
                ),
            );
        };
        if !postfix.g_suffixes.is_empty() {
            return self.member(postfix, Type::Boolean).map(node);
        }
        match &*postfix.g_base {
            Name(name) if matches!(name.g_text.as_str(), "true" | "false") => Ok(AstValue::Text {
                text: name.g_text.clone(),
                span: owner,
            }),
            base => self.primary(base, Type::Boolean).map(node),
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
            span: span(or_(expression).span),
            value: Box::new(value),
        })
    }

    /// Fails for an expression that can be no type at all, at the part that is wrong.
    fn no_type(&self, expression: &Node) -> Built<Ast> {
        if let Some(comparison) = lone_comparison(expression) {
            self.explain(membership_(&comparison.g_left))?;
        }
        fail(
            span(or_(expression).span),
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
                Some(_) => self.function(at, &node.g_name, arguments(&node.g_args)),
            },
            Name(name) if self.primary_types(base) == Types::NONE => {
                fail(at, format!("unknown name {}", name.g_text))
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
                    let node = case_value_(node);
                    Ok(Box::new(Ast::$value {
                        span: span(node.span),
                        value: Box::new(self.typed(&node.g_value, wanted)?),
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
            "isPresent" => match lone_argument(&args[0]) {
                Some(Variable(variable)) => Ast::IsPresentExpr {
                    span: at,
                    value: Box::new(variable_ref(variable)),
                },
                _ => {
                    return fail(
                        span(argument_(&args[0]).span),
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
    fn member(&self, postfix: &Postfix, wanted: Type) -> Built<Ast> {
        match postfix.g_suffixes.as_slice() {
            [call @ MemberCall(_)] => {
                self.member_of(&postfix.g_base, call, postfix.span[0], wanted)
            }
            [.., Slice(_)] => fail(
                postfix_span(postfix),
                format!("expected a {} expression, found string", wanted.word()),
            ),
            _ => fail(
                postfix_span(postfix),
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
        let args = arguments(&call.g_args);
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
            .map(|comparison| self.compare(comparison, order))
            .transpose()
    }

    fn call_arguments(&self, args: &Option<Box<Node>>) -> Built<Option<Box<Ast>>> {
        let Some(args) = args.as_deref().map(arguments_) else {
            return Ok(None);
        };
        Ok(Some(Box::new(Ast::ArgumentsExpr {
            span: span(args.span),
            values: args
                .g_values
                .iter()
                .map(|a| self.argument(a))
                .collect::<Built<_>>()?,
        })))
    }

    fn argument(&self, argument: &Node) -> Built<Ast> {
        let argument = argument_(argument);
        let at = span(argument.span);
        let value = match (&argument.g_thenExpr, &argument.g_elseExpr) {
            (Some(then), Some(other)) => self.ternary(at, &argument.g_value, then, other)?,
            _ => match self.bare_comparison(&argument.g_value, &[Type::Number, Type::String])? {
                Some(comparison) => comparison,
                None => self.expression(&argument.g_value)?,
            },
        };
        Ok(Ast::ArgumentExpressionExpr {
            span: at,
            value: Box::new(value),
        })
    }

    /// An argument whose position asks for a type; a ternary cannot stand there.
    fn plain(&self, argument: &Node, wanted: Type) -> Built<Ast> {
        let argument = argument_(argument);
        if argument.g_thenExpr.is_some() {
            return fail(
                span(argument.span),
                format!("expected a {} expression, found a ternary", wanted.word()),
            );
        }
        self.typed(&argument.g_value, wanted)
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
            span: span(or_(expression).span),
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
            span: span(or_(expression).span),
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

/// The primary an argument consists of.
fn lone_argument(argument: &Node) -> Option<&Node> {
    let argument = argument_(argument);
    argument
        .g_thenExpr
        .is_none()
        .then(|| bare(&argument.g_value))
        .flatten()
}

fn day(argument: &Node) -> Built<String> {
    match lone_argument(argument) {
        Some(Name(name))
            if matches!(
                name.g_text.as_str(),
                "MONDAY" | "TUESDAY" | "WEDNESDAY" | "THURSDAY" | "FRIDAY" | "SATURDAY" | "SUNDAY"
            ) =>
        {
            Ok(name.g_text.clone())
        }
        _ => fail(
            span(argument_(argument).span),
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

fn postfix_span(postfix: &Postfix) -> Span {
    match postfix.g_suffixes.last().and_then(Node::span) {
        Some(last) => Span {
            start: postfix.span[0],
            end: last[1],
        },
        None => primary_span(&postfix.g_base),
    }
}
