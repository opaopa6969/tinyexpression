//! Checks a type-neutral tree against a [`TypeTable`] and writes the table's types into it.
//!
//! One walk, down the parts of the tree, so it always ends. What it writes is what the language
//! already has: a type (`as string`), a string for a candidate, a dotted variable for a field, an
//! `external` call for a function of the table. `type_neutral::retype` then runs unchanged.
//!
//! Only what involves a type of the table is checked here. Between the language's own types nothing
//! is rejected, so a formula that can be read without the table can be read with it.
//!
//! Without a table, [`first_table_syntax`] finds what only a table gives a meaning.
//!
//! The Java twin is `org.unlaxer.tinyexpression.p4.neutral.TypeTableApplier`; keep the two alike.

use std::collections::HashMap;
use std::ops::Range;

use super::{in_range, range, Shape, Ty, TypeTable, NO_MATCHING_CASE};
use crate::generated::ubnfc_type_neutral::ast as neutral;
use crate::type_neutral::{function_type, member_type};
use crate::{FrontendError, Span};
use neutral::Ast as Node;
use neutral::Ast::{
    g_TinyExpressionNeutralAST_2e_Annotation as Annotation,
    g_TinyExpressionNeutralAST_2e_AnnotationParameter as AnnotationParameter,
    g_TinyExpressionNeutralAST_2e_Call as Call, g_TinyExpressionNeutralAST_2e_Case as Case,
    g_TinyExpressionNeutralAST_2e_Cast as Cast, g_TinyExpressionNeutralAST_2e_Default as Default_,
    g_TinyExpressionNeutralAST_2e_External as External,
    g_TinyExpressionNeutralAST_2e_Field as Field, g_TinyExpressionNeutralAST_2e_Formula as Formula,
    g_TinyExpressionNeutralAST_2e_Function as Function, g_TinyExpressionNeutralAST_2e_If as If,
    g_TinyExpressionNeutralAST_2e_Infix as Infix, g_TinyExpressionNeutralAST_2e_Match as Match,
    g_TinyExpressionNeutralAST_2e_MemberCall as MemberCall,
    g_TinyExpressionNeutralAST_2e_Membership as Membership,
    g_TinyExpressionNeutralAST_2e_MethodDeclaration as MethodDeclaration,
    g_TinyExpressionNeutralAST_2e_MethodParameter as MethodParameter,
    g_TinyExpressionNeutralAST_2e_MethodParameters as MethodParameters,
    g_TinyExpressionNeutralAST_2e_Name as Name, g_TinyExpressionNeutralAST_2e_Numeral as Numeral,
    g_TinyExpressionNeutralAST_2e_Paren as Paren, g_TinyExpressionNeutralAST_2e_Postfix as Postfix,
    g_TinyExpressionNeutralAST_2e_Slice as Slice, g_TinyExpressionNeutralAST_2e_Ternary as Ternary,
    g_TinyExpressionNeutralAST_2e_Text as Text, g_TinyExpressionNeutralAST_2e_TypeRef as TypeRef,
    g_TinyExpressionNeutralAST_2e_Variable as Variable,
    g_TinyExpressionNeutralAST_2e_VariableDeclaration as VariableDeclaration,
};

type Checked<T> = Result<T, FrontendError>;
/// `None`: nothing says what it is.
type Known = Option<Ty>;

fn fail<T>(at: [usize; 2], message: String) -> Checked<T> {
    Err(FrontendError::TypeMismatch {
        message,
        span: Span {
            start: at[0],
            end: at[1],
        },
    })
}

/// A node without the blanks after it.
fn trimmed(source: &[char], at: [usize; 2]) -> [usize; 2] {
    let end = at[1].min(source.len());
    let text = &source[at[0].min(end)..end];
    let blanks = text.iter().rev().take_while(|c| c.is_whitespace()).count();
    [at[0], end - blanks]
}

/// Where `word` is written in a node as a word of its own, after `skip` code points.
fn word_in(source: &[char], node: [usize; 2], skip: usize, word: &str) -> [usize; 2] {
    let word: Vec<char> = word.chars().collect();
    let part = |c: Option<&char>| c.is_some_and(|c| c.is_ascii_alphanumeric() || *c == '_');
    let end = node[1].min(source.len());
    (node[0] + skip..end)
        .find(|&at| {
            source[at..end].starts_with(&word)
                && !part(at.checked_sub(1).and_then(|before| source.get(before)))
                && !part(source.get(at + word.len()))
        })
        .map_or(node, |at| [at, at + word.len()])
}

/// The first place, in source order, that means something only with a type table.
pub(crate) enum TableSyntax {
    /// `.name` without parentheses; the offset after it, where `(` is missing.
    Field(usize),
    /// A type name the language does not have, or the end of a `match` without `default`.
    Other(usize),
}

pub(crate) fn first_table_syntax(tree: &Node, source: &str) -> Option<TableSyntax> {
    let mut found: Vec<(usize, bool)> = Vec::new();
    let mut chars: Option<Vec<char>> = None;
    let mut place = |node: &Node| {
        let mut word = |at: [usize; 2], skip: usize, name: &str| {
            let chars = chars.get_or_insert_with(|| source.chars().collect());
            (word_in(chars, at, skip, name)[0], false)
        };
        let user = |name: &str| Ty::returned(name).is_none();
        match node {
            Field(field) => found.push((field.span[1], true)),
            TypeRef(one) if Ty::built_in(&one.g_name).is_none() => {
                found.push(word(one.span, 2, &one.g_name))
            }
            MethodDeclaration(one) if user(&one.g_type) => found.push((one.span[0], false)),
            MethodParameter(one) => {
                if let Some(name) = one.g_type.as_deref().filter(|name| user(name)) {
                    let skip = 1 + one.g_name.chars().count();
                    found.push(word(one.span, skip, name));
                }
            }
            External(one) => {
                if let Some(name) = one.g_type.as_deref().filter(|name| user(name)) {
                    found.push(word(one.span, "externalreturning".len(), name));
                }
            }
            Match(one) if one.g_defaultCase.is_none() => {
                let chars = chars.get_or_insert_with(|| source.chars().collect());
                found.push((trimmed(chars, one.span)[1] - 1, false));
            }
            _ => {}
        }
    };
    walk(tree, &mut place);
    let (at, field) = found.into_iter().min_by_key(|(at, _)| *at)?;
    Some(if field {
        TableSyntax::Field(at)
    } else {
        TableSyntax::Other(at)
    })
}

fn walk(node: &Node, visit: &mut dyn FnMut(&Node)) {
    visit(node);
    let mut one = |part: &Node| walk(part, visit);
    match node {
        Formula(n) => n
            .g_declarations
            .iter()
            .chain(&n.g_annotations)
            .chain([&*n.g_expression])
            .chain(&n.g_methods)
            .for_each(one),
        VariableDeclaration(n) => n.g_type.iter().chain(&n.g_value).for_each(|n| one(n)),
        Annotation(n) => n.g_parameters.iter().for_each(one),
        AnnotationParameter(n) => one(&n.g_value),
        MethodDeclaration(n) => {
            n.g_parameters.iter().for_each(|n| one(n));
            one(&n.g_expression);
        }
        MethodParameters(n) => n.g_values.iter().for_each(one),
        Infix(n) => n.g_items.iter().for_each(one),
        Membership(n) => n.g_candidates.iter().for_each(one),
        Postfix(n) => {
            one(&n.g_base);
            n.g_suffixes.iter().for_each(one);
        }
        Slice(n) => [&n.g_start, &n.g_end, &n.g_step]
            .into_iter()
            .flatten()
            .for_each(|n| one(n)),
        MemberCall(n) => n.g_args.iter().for_each(one),
        Variable(n) => n.g_type.iter().for_each(|n| one(n)),
        Paren(n) => {
            one(&n.g_value);
            n.g_thenExpr
                .iter()
                .chain(&n.g_elseExpr)
                .for_each(|n| one(n));
        }
        If(n) => [&n.g_condition, &n.g_thenExpr, &n.g_elseExpr]
            .into_iter()
            .for_each(|n| one(n)),
        Ternary(n) => [&n.g_condition, &n.g_thenExpr, &n.g_elseExpr]
            .into_iter()
            .for_each(|n| one(n)),
        Match(n) => {
            n.g_cases.iter().for_each(&mut one);
            n.g_defaultCase.iter().for_each(|n| one(n));
        }
        Case(n) => {
            one(&n.g_condition);
            one(&n.g_value);
        }
        Default_(n) => one(&n.g_value),
        Function(n) => n.g_args.iter().for_each(one),
        External(n) => n.g_args.iter().for_each(one),
        Call(n) => n.g_args.iter().for_each(one),
        _ => {}
    }
}

/// Checks `tree` and rewrites it. Returns what the formula reads from outside, with its types.
pub(crate) fn apply(
    tree: &mut Node,
    source: &str,
    table: &TypeTable,
) -> Checked<Vec<(String, Ty)>> {
    let mut applier = Applier {
        table,
        source: source.chars().collect(),
        variables: HashMap::new(),
        methods: HashMap::new(),
        inputs: Vec::new(),
    };
    applier.formula(tree)?;
    let mut inputs = applier.inputs;
    inputs.sort_by(|a, b| a.0.cmp(&b.0).then_with(|| a.1.name().cmp(b.1.name())));
    inputs.dedup();
    Ok(inputs)
}

#[derive(Clone)]
struct Declared {
    ty: Known,
    /// Its value can come from outside: `var $x as Rank;`, or `set if not exists`.
    outside: bool,
}

struct Applier<'t> {
    table: &'t TypeTable,
    source: Vec<char>,
    /// Variables the formula declares, and the parameters in scope. They hide the table's.
    variables: HashMap<String, Declared>,
    /// Parameter types and return type.
    methods: HashMap<String, (Vec<Known>, Ty)>,
    inputs: Vec<(String, Ty)>,
}

const OR: &[&str] = &["|"];
const AND: &[&str] = &["&"];
const XOR: &[&str] = &["^"];
const COMPARE: &[&str] = &["==", "!=", "<=", ">=", "<", ">"];
const ADD: &[&str] = &["+", "-"];
const MULTIPLY: &[&str] = &["*", "/"];

/// The parts of `items[within]` between the operators of one level, and these operators.
fn split(
    items: &[Node],
    within: Range<usize>,
    operators: &[&str],
) -> (Vec<Range<usize>>, Vec<String>) {
    let (mut parts, mut found, mut start) = (Vec::new(), Vec::new(), within.start);
    for at in within.clone() {
        if let Node::Text(op) = &items[at] {
            if operators.contains(&op.as_str()) {
                parts.push(start..at);
                found.push(op.clone());
                start = at + 1;
            }
        }
    }
    parts.push(start..within.end);
    (parts, found)
}

impl Applier<'_> {
    // ── Types ──────────────────────────────────────────────────────────────────────────

    /// A type name the language does not have.
    fn written(&self, name: &str, at: [usize; 2]) -> Checked<Ty> {
        let of = Ty::User(name.to_owned());
        if self.table.shape(&of).is_some() {
            return Ok(of);
        }
        let known: Vec<_> = self.table.type_names().collect();
        fail(
            at,
            format!(
                "unknown type {name} (types of the table: {})",
                known.join(", ")
            ),
        )
    }

    fn type_ref(&self, node: &mut Node) -> Checked<Ty> {
        let TypeRef(written) = node else {
            unreachable!("only a type stands here")
        };
        let at = word_in(&self.source, written.span, 2, &written.g_name);
        let of = match Ty::built_in(&written.g_name) {
            Some(of) => of,
            None => self.written(&written.g_name, at)?,
        };
        if matches!(of, Ty::User(_)) {
            written.g_name = self.table.plain(&of).name().to_owned();
        }
        Ok(of)
    }

    /// `as` and the language's own type of `of`.
    fn plain_type(&self, span: [usize; 2], of: &Ty) -> Box<Node> {
        Box::new(TypeRef(neutral::g_TinyExpressionNeutralAST_2e_TypeRef {
            span,
            node_id: 0,
            g_explicit: Some("as".to_owned()),
            g_name: self.table.plain(of).name().to_owned(),
        }))
    }

    fn is_number(&self, of: &Ty) -> bool {
        self.table.plain(of) == Ty::Number
    }

    /// Puts an expression of type `got` where `want` is asked for. Returns its type there.
    fn fit(&self, got: Known, want: Option<&Ty>, at: [usize; 2]) -> Checked<Known> {
        let (Some(from), Some(to)) = (&got, want) else {
            return Ok(got.or_else(|| want.cloned()));
        };
        let fits = from == to
            || *to == Ty::Object
            || match (from, to) {
                // A number with a range is a number, and a number may be put into a range; a
                // literal outside is rejected where it stands.
                _ if self.is_number(from) && self.is_number(to) => true,
                // A candidate can be used as a string, but a string is not a candidate.
                (Ty::User(_), Ty::String) => self.table.plain(from) == Ty::String,
                (Ty::User(_), _) | (_, Ty::User(_)) => false,
                _ => true,
            };
        if !fits {
            return fail(
                trimmed(&self.source, at),
                format!("expected {}, found {}", to.name(), from.name()),
            );
        }
        Ok(got)
    }

    // ── Expressions. `want` is the type the position asks for ──────────────────────────

    fn expression(&mut self, node: &mut Node, want: Option<&Ty>) -> Checked<Known> {
        match node {
            Infix(infix) => {
                let all = 0..infix.g_items.len();
                self.logic(&mut infix.g_items, all, &[OR, AND, XOR], want)
            }
            operand => self.operand(operand, want),
        }
    }

    fn at(&self, items: &[Node], part: &Range<usize>) -> [usize; 2] {
        let span = |at: usize| items[at].span().expect("operands have positions");
        trimmed(&self.source, [span(part.start)[0], span(part.end - 1)[1]])
    }

    fn logic(
        &mut self,
        items: &mut [Node],
        within: Range<usize>,
        levels: &[&[&str]],
        want: Option<&Ty>,
    ) -> Checked<Known> {
        let Some((level, weaker)) = levels.split_first() else {
            return self.comparison(items, within, want);
        };
        let (parts, _) = split(items, within.clone(), level);
        if parts.len() == 1 {
            return self.logic(items, within, weaker, want);
        }
        let at = self.at(items, &within);
        for part in parts {
            self.logic(items, part, weaker, Some(&Ty::Boolean))?;
        }
        self.fit(Some(Ty::Boolean), want, at)
    }

    fn comparison(
        &mut self,
        items: &mut [Node],
        within: Range<usize>,
        want: Option<&Ty>,
    ) -> Checked<Known> {
        let (parts, operators) = split(items, within.clone(), COMPARE);
        let at = self.at(items, &within);
        let [left, right] = parts.as_slice() else {
            if parts.len() == 1 {
                return self.side(items, within, want);
            }
            for part in parts {
                self.side(items, part, None)?;
            }
            return self.fit(Some(Ty::Boolean), want, at);
        };
        // A bare name (`gold == $rank`) is read as the type of the other side.
        let named = |part: &Range<usize>| part.len() == 1 && is_name(&items[part.start]);
        let (first, second) = match named(left) {
            true => (right, left),
            false => (left, right),
        };
        let known = self.side(items, first.clone(), None)?;
        // A type of the table is asked for on the other side too; records are not compared at all.
        let expected = known
            .clone()
            .filter(|of| matches!(of, Ty::User(_)) && self.table.plain(of) != Ty::Object);
        let ordered = matches!(operators[0].as_str(), "==" | "!=")
            || !expected.as_ref().is_some_and(|of| self.is_number(of));
        let other = self.side(items, second.clone(), expected.as_ref().filter(|_| ordered))?;
        self.compared(&operators[0], &known, &other, at)?;
        self.fit(Some(Ty::Boolean), want, at)
    }

    /// Whether values of the two types can be compared with `op`.
    fn compared(&self, op: &str, left: &Known, right: &Known, at: [usize; 2]) -> Checked<()> {
        let equality = matches!(op, "==" | "!=");
        for of in [left, right].into_iter().flatten() {
            match self.table.shape(of) {
                Some(Shape::Record(_)) => {
                    return fail(at, format!("{} is a record; compare its fields", of.name()))
                }
                Some(Shape::Candidates(_)) if !equality => {
                    return fail(at, format!("{} has no order for {op}", of.name()))
                }
                _ => {}
            }
        }
        let (Some(l), Some(r)) = (left, right) else {
            return Ok(());
        };
        let user = matches!(l, Ty::User(_)) || matches!(r, Ty::User(_));
        if user && l != r && !(self.is_number(l) && self.is_number(r)) {
            return fail(
                at,
                format!("{op} cannot compare {} with {}", l.name(), r.name()),
            );
        }
        Ok(())
    }

    /// One side of a comparison.
    fn side(
        &mut self,
        items: &mut [Node],
        within: Range<usize>,
        want: Option<&Ty>,
    ) -> Checked<Known> {
        let Some(call) = within
            .clone()
            .find(|&at| matches!(items[at], Membership(_)))
        else {
            return self.sum(items, within, want);
        };
        let at = self.at(items, &within);
        let subject = self.sum(items, within.start..call, None)?;
        let candidate = subject.filter(|of| matches!(of, Ty::User(_)));
        let Membership(membership) = &mut items[call] else {
            unreachable!("found above")
        };
        if let Some(of) = &candidate {
            if self.table.plain(of) != Ty::String {
                return fail(at, format!(".in() needs a string, found {}", of.name()));
            }
        }
        for one in &mut membership.g_candidates {
            let at = one.span().expect("arguments have positions");
            let got = self.expression(one, candidate.as_ref())?;
            self.fit(got, candidate.as_ref(), at)?;
        }
        self.fit(Some(Ty::Boolean), want, at)
    }

    fn sum(
        &mut self,
        items: &mut [Node],
        within: Range<usize>,
        want: Option<&Ty>,
    ) -> Checked<Known> {
        let (parts, operators) = split(items, within.clone(), ADD);
        if parts.len() == 1 {
            return self.product(items, within, want);
        }
        let mut types = Vec::new();
        for part in &parts {
            types.push(self.product(items, part.clone(), None)?);
        }
        let text = |of: &Known| {
            of.as_ref()
                .is_some_and(|of| self.table.plain(of) == Ty::String)
        };
        let joins = operators.iter().all(|op| op == "+") && types.iter().any(text);
        for (part, of) in parts.iter().zip(&types) {
            let Some(of @ Ty::User(_)) = of else { continue };
            let fits = match self.table.plain(of) {
                Ty::Number => true,
                Ty::String => joins,
                _ => false,
            };
            if !fits {
                return fail(
                    self.at(items, part),
                    format!("{} cannot be added", of.name()),
                );
            }
        }
        let numbers = types
            .iter()
            .all(|of| of.as_ref().is_some_and(|of| self.is_number(of)));
        let got = match (joins, numbers) {
            // A candidate and a number do not add up to anything.
            (true, _) => {
                let candidate = types
                    .iter()
                    .flatten()
                    .find(|of| matches!(of, Ty::User(_)) && self.table.plain(of) == Ty::String);
                let strings = types.iter().any(|of| *of == Some(Ty::String));
                let number = types.iter().flatten().any(|of| self.is_number(of));
                if let (Some(of), false, true) = (candidate, strings, number) {
                    return fail(
                        self.at(items, &within),
                        format!("{} cannot be added to a number", of.name()),
                    );
                }
                Some(Ty::String)
            }
            (false, true) => Some(Ty::Number),
            _ if operators.iter().any(|op| op == "-") => Some(Ty::Number),
            _ => None,
        };
        self.fit(got, want, self.at(items, &within))
    }

    fn product(
        &mut self,
        items: &mut [Node],
        within: Range<usize>,
        want: Option<&Ty>,
    ) -> Checked<Known> {
        let (parts, _) = split(items, within.clone(), MULTIPLY);
        if parts.len() == 1 {
            return self.operand(&mut items[within.start], want);
        }
        for part in parts {
            self.operand(&mut items[part.start], Some(&Ty::Number))?;
        }
        self.fit(Some(Ty::Number), want, self.at(items, &within))
    }

    fn operand(&mut self, node: &mut Node, want: Option<&Ty>) -> Checked<Known> {
        let at = node.span().expect("operands have positions");
        let got = match node {
            // These hand the wanted type to their parts.
            Paren(paren) => match (&mut paren.g_thenExpr, &mut paren.g_elseExpr) {
                (Some(then), Some(other)) => {
                    self.expression(&mut paren.g_value, Some(&Ty::Boolean))?;
                    return self.branches(vec![&mut **then, &mut **other], want);
                }
                _ => return self.expression(&mut paren.g_value, want),
            },
            Ternary(node) => {
                self.expression(&mut node.g_condition, Some(&Ty::Boolean))?;
                return self.branches(vec![&mut *node.g_thenExpr, &mut *node.g_elseExpr], want);
            }
            If(node) => {
                self.expression(&mut node.g_condition, Some(&Ty::Boolean))?;
                return self.branches(vec![&mut *node.g_thenExpr, &mut *node.g_elseExpr], want);
            }
            Match(_) => return self.match_(node, want),
            Numeral(numeral) => {
                self.literal(&numeral.g_text, want, at)?;
                Some(Ty::Number)
            }
            Text(_) | Cast(_) => Some(Ty::String),
            Name(_) => self.name(node, want, at)?,
            Variable(_) => self.variable(node, &[])?,
            Postfix(_) => self.postfix(node)?,
            Function(_) => self.function(node, at)?,
            External(call) => {
                for argument in &mut call.g_args {
                    self.expression(argument, None)?;
                }
                match &mut call.g_type {
                    None => Some(Ty::Number),
                    Some(name) => {
                        let skip = "externalreturning".len();
                        let of = match Ty::returned(name) {
                            Some(of) => of,
                            None => {
                                self.written(name, word_in(&self.source, call.span, skip, name))?
                            }
                        };
                        *name = self.table.plain(&of).name().to_owned();
                        Some(of)
                    }
                }
            }
            Call(call) => {
                let signature = self.methods.get(&call.g_name).cloned();
                for (index, argument) in call.g_args.iter_mut().enumerate() {
                    let of = signature
                        .as_ref()
                        .and_then(|(parameters, _)| parameters.get(index)?.clone());
                    self.expression(argument, of.as_ref())?;
                }
                signature.map(|(_, returns)| returns)
            }
            _ => None,
        };
        self.fit(got, want, at)
    }

    /// A literal where a number with a range is asked for.
    fn literal(&self, text: &str, want: Option<&Ty>, at: [usize; 2]) -> Checked<()> {
        let Some((of, Shape::Number { min, max })) =
            want.and_then(|of| Some((of, self.table.shape(of)?)))
        else {
            return Ok(());
        };
        match text.parse::<f64>() {
            Ok(value) if !in_range(value, *min, *max) => fail(
                trimmed(&self.source, at),
                format!(
                    "{text} is not in the range of {} ({})",
                    of.name(),
                    range(*min, *max)
                ),
            ),
            _ => Ok(()),
        }
    }

    /// A bare name: a candidate where its type is asked for. Any other name is left to the reader.
    fn name(&self, node: &mut Node, want: Option<&Ty>, at: [usize; 2]) -> Checked<Known> {
        let Name(name) = node else {
            unreachable!("called for a name")
        };
        let text = name.g_text.clone();
        if matches!(text.as_str(), "true" | "false") {
            return Ok(Some(Ty::Boolean));
        }
        let at = [at[0], at[0] + text.chars().count()];
        if let Some((of, Shape::Candidates(all))) =
            want.and_then(|of| Some((of, self.table.shape(of)?)))
        {
            if !all.contains(&text) {
                return fail(
                    at,
                    format!(
                        "{} has no candidate {text} (candidates: {})",
                        of.name(),
                        all.join(", ")
                    ),
                );
            }
            *node = Text(neutral::g_TinyExpressionNeutralAST_2e_Text {
                span: at,
                node_id: 0,
                g_text: format!("'{text}'"),
            });
            return Ok(Some(of.clone()));
        }
        let owners = self.table.types_with_candidate(&text);
        if owners.is_empty() || is_day(&text) {
            return Ok(None);
        }
        let expected = match want {
            Some(of) => format!("{} is expected here", of.name()),
            None => "nothing here says so".to_owned(),
        };
        fail(
            at,
            format!(
                "{text} is a candidate of {}, but {expected}",
                owners.join(", ")
            ),
        )
    }

    /// A variable, and the fields read from it: `$order.first.price` becomes the variable
    /// `order.first.price` with its type written at it.
    fn variable(&mut self, node: &mut Node, fields: &[Node]) -> Checked<Known> {
        let Variable(variable) = node else {
            unreachable!("called for a variable")
        };
        let root = variable.g_name.clone();
        let declared = self.variables.get(&root).cloned();
        let (mut of, outside) = match (&mut variable.g_type, &declared) {
            (Some(written), declared) => (
                Some(self.type_ref(written)?),
                declared.as_ref().is_none_or(|one| one.outside),
            ),
            (None, Some(declared)) => (declared.ty.clone(), declared.outside),
            (None, None) => (self.table.variable(&root).cloned(), true),
        };
        for field in fields {
            let Field(field) = field else {
                unreachable!("the caller passes fields")
            };
            let name = field.g_name.trim_start_matches('.');
            let at = trimmed(&self.source, field.span);
            let Some(owner) = of else {
                return fail(
                    at,
                    format!(
                        "the type of ${} is not known, so it has no field {name}",
                        variable.g_name
                    ),
                );
            };
            let Some(Shape::Record(all)) = self.table.shape(&owner) else {
                return fail(at, format!("{} has no fields", owner.name()));
            };
            let Some((_, next)) = all.iter().find(|(one, _)| one == name) else {
                let known: Vec<_> = all.iter().map(|(one, _)| one.as_str()).collect();
                return fail(
                    at,
                    format!(
                        "{} has no field {name} (fields: {})",
                        owner.name(),
                        known.join(", ")
                    ),
                );
            };
            of = Some(next.clone());
            variable.g_name = format!("{}.{name}", variable.g_name);
            variable.span[1] = field.span[1];
        }
        let Some(known) = &of else { return Ok(None) };
        // The table's types are written where they are used, as `as string` would be. A variable the
        // formula declares has its type at the declaration.
        let from_table = !fields.is_empty() || (variable.g_type.is_none() && declared.is_none());
        if from_table {
            variable.g_type = Some(self.plain_type(variable.span, known));
        }
        // `$x as number` says nothing about the table.
        if outside && (from_table || matches!(known, Ty::User(_))) {
            self.inputs.push((variable.g_name.clone(), known.clone()));
        }
        Ok(of)
    }

    fn postfix(&mut self, node: &mut Node) -> Checked<Known> {
        let Postfix(postfix) = node else {
            unreachable!("called for a postfix")
        };
        let is_field = |suffix: &Node| matches!(suffix, Field(_));
        let fields = match *postfix.g_base {
            Variable(_) => postfix
                .g_suffixes
                .iter()
                .take_while(|one| is_field(one))
                .count(),
            _ => 0,
        };
        let rest = postfix.g_suffixes.split_off(fields);
        if let Some(Field(field)) = rest.iter().find(|one| is_field(one)) {
            return fail(
                trimmed(&self.source, field.span),
                "a field can only be read from a variable".to_owned(),
            );
        }
        let base = postfix.g_base.span().expect("a primary has a position");
        let mut got = match *postfix.g_base {
            Variable(_) => self.variable(&mut postfix.g_base, &postfix.g_suffixes)?,
            _ => self.operand(&mut postfix.g_base, None)?,
        };
        postfix.g_suffixes = rest;
        for suffix in &mut postfix.g_suffixes {
            self.fit(got, Some(&Ty::String), base)?;
            got = match suffix {
                MemberCall(call) => {
                    for argument in &mut call.g_args {
                        self.expression(argument, Some(&Ty::String))?;
                    }
                    member_type(call.g_name.trim_start_matches('.')).map(language_type)
                }
                Slice(slice) => {
                    for index in [&mut slice.g_start, &mut slice.g_end, &mut slice.g_step]
                        .into_iter()
                        .flatten()
                    {
                        self.expression(index, Some(&Ty::Number))?;
                    }
                    Some(Ty::String)
                }
                _ => None,
            };
        }
        if postfix.g_suffixes.is_empty() {
            let variable = std::mem::replace(&mut *postfix.g_base, Node::Null);
            *node = variable;
        }
        Ok(got)
    }

    /// The branches of an `if`, a ternary or a `match`: one type, unless only the language's own
    /// types meet. A bare name takes the type of the other branches.
    fn branches(&mut self, mut parts: Vec<&mut Node>, want: Option<&Ty>) -> Checked<Known> {
        let mut types: Vec<(usize, Known)> = Vec::new();
        for names in [false, true] {
            let known = want
                .cloned()
                .or_else(|| types.iter().find_map(|(_, of)| of.clone()));
            for (index, part) in parts.iter_mut().enumerate() {
                if is_name(part) == names {
                    let expected = if names { known.as_ref() } else { want };
                    types.push((index, self.expression(part, expected)?));
                }
            }
        }
        types.sort_by_key(|(index, _)| *index);
        // The language passes a number, a string or a boolean through a choice, not an object.
        let record =
            |of: &Known| matches!(of, Some(of @ Ty::User(_)) if self.table.plain(of) == Ty::Object);
        if let Some((index, Some(of))) = types.iter().find(|(_, of)| record(of)) {
            let at = parts[*index].span().expect("branches have positions");
            return fail(
                trimmed(&self.source, at),
                format!("{} is a record; choose one of its fields", of.name()),
            );
        }
        let mut joined: Known = None;
        for (index, of) in types {
            let (Some(before), Some(next)) = (&joined, &of) else {
                joined = joined.or(of);
                continue;
            };
            if before == next {
                continue;
            }
            let (l, r) = (self.table.plain(before), self.table.plain(next));
            let user = matches!(before, Ty::User(_)) || matches!(next, Ty::User(_));
            if user && l != r {
                let at = parts[index].span().expect("branches have positions");
                return fail(
                    trimmed(&self.source, at),
                    format!("the branches give {} and {}", before.name(), next.name()),
                );
            }
            if l != r {
                return Ok(None);
            }
            joined = Some(l);
        }
        Ok(joined)
    }

    fn match_(&mut self, node: &mut Node, want: Option<&Ty>) -> Checked<Known> {
        let Match(source) = node else {
            unreachable!("called for a match")
        };
        for case in &mut source.g_cases {
            let Case(case) = case else {
                unreachable!("a match holds cases")
            };
            self.expression(&mut case.g_condition, Some(&Ty::Boolean))?;
        }
        if source.g_defaultCase.is_none() {
            self.exhaustive(&source.g_cases, source.span)?;
        }
        let values = source
            .g_cases
            .iter_mut()
            .chain(source.g_defaultCase.as_deref_mut())
            .map(|one| match one {
                Case(case) => &mut *case.g_value,
                Default_(default) => &mut *default.g_value,
                _ => unreachable!("a match holds cases"),
            })
            .collect();
        let got = self.branches(values, want)?;
        if source.g_defaultCase.is_none() {
            let of = got.as_ref().or(want).unwrap_or(&Ty::Number);
            source.g_defaultCase = Some(Box::new(no_case(source.span, &self.table.plain(of))));
        }
        Ok(got)
    }

    /// A `match` without `default` must have a case for every candidate of one variable.
    fn exhaustive(&self, cases: &[Node], span: [usize; 2]) -> Checked<()> {
        let at = trimmed(&self.source, span);
        let mut subject: Option<(String, Ty)> = None;
        let mut covered: Vec<String> = Vec::new();
        for case in cases {
            let Case(case) = case else { continue };
            let read = self.candidates_of(&case.g_condition);
            let Some((name, of, candidates)) = read.filter(|(name, of, _)| match &subject {
                None => true,
                Some((known, known_of)) => known == name && known_of == of,
            }) else {
                return fail(
                    trimmed(&self.source, case.span),
                    "a match without default needs cases that compare one variable with its \
                     candidates; add default -> ..."
                        .to_owned(),
                );
            };
            subject = Some((name, of));
            covered.extend(candidates);
        }
        let Some((_, of)) = subject else {
            return Ok(());
        };
        let Some(Shape::Candidates(all)) = self.table.shape(&of) else {
            return Ok(());
        };
        let missing: Vec<_> = all
            .iter()
            .filter(|one| !covered.contains(one))
            .map(String::as_str)
            .collect();
        if !missing.is_empty() {
            return fail(
                at,
                format!(
                    "this match has no case for {} of {}",
                    missing.join(", "),
                    of.name()
                ),
            );
        }
        Ok(())
    }

    /// `$rank == gold`, `gold == $rank` or `$rank.in(gold, silver)`, already rewritten: the
    /// variable, its type and the candidates.
    fn candidates_of(&self, condition: &Node) -> Option<(String, Ty, Vec<String>)> {
        if let Paren(paren) = condition {
            return paren
                .g_thenExpr
                .is_none()
                .then(|| self.candidates_of(&paren.g_value))?;
        }
        let Infix(infix) = condition else { return None };
        let subject = |node: &Node| match node {
            Variable(variable) => {
                let of = self.type_of(variable)?;
                matches!(self.table.shape(&of), Some(Shape::Candidates(_)))
                    .then(|| (variable.g_name.clone(), of))
            }
            _ => None,
        };
        let candidate = |node: &Node| match node {
            Text(text) => Some(text.g_text.trim_matches('\'').to_owned()),
            _ => None,
        };
        match infix.g_items.as_slice() {
            [left, Node::Text(op), right] if op == "==" => {
                let (variable, named) = match subject(left) {
                    Some(variable) => (variable, right),
                    None => (subject(right)?, left),
                };
                Some((variable.0, variable.1, vec![candidate(named)?]))
            }
            [variable, Membership(call)] => {
                let (name, of) = subject(variable)?;
                let all = call
                    .g_candidates
                    .iter()
                    .map(candidate)
                    .collect::<Option<_>>()?;
                Some((name, of, all))
            }
            _ => None,
        }
    }

    /// The table type of a variable that has been rewritten.
    fn type_of(&self, variable: &neutral::g_TinyExpressionNeutralAST_2e_Variable) -> Known {
        if let Some((_, of)) = self
            .inputs
            .iter()
            .rev()
            .find(|(path, _)| *path == variable.g_name)
        {
            return Some(of.clone());
        }
        let mut path = variable.g_name.split('.');
        let root = path.next()?;
        let mut of = match self.variables.get(root) {
            Some(declared) => declared.ty.clone()?,
            None => self.table.variable(root)?.clone(),
        };
        for name in path {
            let Some(Shape::Record(all)) = self.table.shape(&of) else {
                return None;
            };
            of = all.iter().find(|(one, _)| one == name)?.1.clone();
        }
        Some(of)
    }

    fn function(&mut self, node: &mut Node, at: [usize; 2]) -> Checked<Known> {
        let Function(call) = node else {
            unreachable!("called for a function")
        };
        let name = call.g_name.clone();
        let Some(function) = self.table.function(&name).cloned() else {
            for (index, argument) in call.g_args.iter_mut().enumerate() {
                self.expression(argument, argument_type(&name, index).as_ref())?;
            }
            return Ok(function_type(&name).map(language_type));
        };
        if call.g_args.len() != function.args.len() {
            return fail(
                trimmed(&self.source, at),
                format!(
                    "{name} takes {} arguments, found {}",
                    function.args.len(),
                    call.g_args.len()
                ),
            );
        }
        for (argument, of) in call.g_args.iter_mut().zip(&function.args) {
            let at = argument.span().expect("arguments have positions");
            let got = self.expression(argument, Some(of))?;
            // The table says what the function takes, so the language's own types count too.
            if let Some(got) =
                got.filter(|got| *of != Ty::Object && self.table.plain(got) != self.table.plain(of))
            {
                return fail(
                    trimmed(&self.source, at),
                    format!("expected {}, found {}", of.name(), got.name()),
                );
            }
        }
        let class: Vec<&str> = function.class.split('.').collect();
        *node = external(
            at,
            &self.table.plain(&function.returns),
            &class,
            &function.method,
            std::mem::take(&mut call.g_args),
        );
        Ok(Some(function.returns))
    }

    // ── Declarations, methods, the whole formula ────────────────────────────────────────

    fn formula(&mut self, tree: &mut Node) -> Checked<()> {
        let Formula(formula) = tree else {
            unreachable!("the root is a formula")
        };
        for method in &mut formula.g_methods {
            self.signature(method)?;
        }
        for declaration in &mut formula.g_declarations {
            self.declaration(declaration)?;
        }
        for annotation in &mut formula.g_annotations {
            let Annotation(annotation) = annotation else {
                continue;
            };
            for parameter in &mut annotation.g_parameters {
                if let AnnotationParameter(parameter) = parameter {
                    self.expression(&mut parameter.g_value, None)?;
                }
            }
        }
        self.expression(&mut formula.g_expression, None)?;
        for method in &mut formula.g_methods {
            self.method(method)?;
        }
        Ok(())
    }

    fn declaration(&mut self, node: &mut Node) -> Checked<()> {
        let VariableDeclaration(source) = node else {
            unreachable!("only declarations stand here")
        };
        let name = source.g_name.clone();
        let written = match &mut source.g_type {
            Some(written) => Some(self.type_ref(written)?),
            None => self.table.variable(&name).cloned(),
        };
        if let (None, Some(of)) = (&source.g_type, &written) {
            source.g_type = Some(self.plain_type(source.span, of));
        }
        let mut of = written.clone();
        if let Some(value) = &mut source.g_value {
            let got = self.expression(value, written.as_ref())?;
            of = written.or(got);
            // `var $r set $order.rank;` holds a value of the plain type, which must be written.
            if let (None, Some(user @ Ty::User(_))) = (&source.g_type, &of) {
                source.g_type = Some(self.plain_type(source.span, user));
            }
        }
        let outside = source.g_value.is_none() || source.g_onlyIfAbsent.is_some();
        self.variables.insert(name, Declared { ty: of, outside });
        Ok(())
    }

    /// Reads the types of a method's head, and writes the plain ones.
    fn signature(&mut self, node: &mut Node) -> Checked<()> {
        let MethodDeclaration(method) = node else {
            unreachable!("only methods stand here")
        };
        let returns = match Ty::returned(&method.g_type) {
            Some(of) => of,
            None => {
                let at = word_in(&self.source, method.span, 0, &method.g_type);
                let of = self.written(&method.g_type, at)?;
                if self.table.plain(&of) == Ty::Object {
                    // The language reads what a method gives as a number, a string or a boolean.
                    return fail(
                        at,
                        format!("{} is a record; a method cannot return it", of.name()),
                    );
                }
                method.g_type = self.table.plain(&of).name().to_owned();
                of
            }
        };
        let mut parameters = Vec::new();
        if let Some(MethodParameters(all)) = method.g_parameters.as_deref_mut() {
            for one in &mut all.g_values {
                let MethodParameter(one) = one else { continue };
                let of = match &mut one.g_type {
                    None => None,
                    Some(name) => {
                        let skip = 1 + one.g_name.chars().count();
                        let at = word_in(&self.source, one.span, skip, name);
                        let of = match Ty::returned(name) {
                            Some(of) => of,
                            None => self.written(name, at)?,
                        };
                        if matches!(of, Ty::User(_)) {
                            *name = self.table.plain(&of).name().to_owned();
                        }
                        Some(of)
                    }
                };
                parameters.push(of);
            }
        }
        self.methods
            .insert(method.g_name.clone(), (parameters, returns));
        Ok(())
    }

    fn method(&mut self, node: &mut Node) -> Checked<()> {
        let MethodDeclaration(method) = node else {
            unreachable!("only methods stand here")
        };
        let (types, returns) = self.methods[&method.g_name].clone();
        let outer = self.variables.clone();
        if let Some(MethodParameters(all)) = method.g_parameters.as_deref() {
            for (one, ty) in all.g_values.iter().zip(types) {
                if let MethodParameter(one) = one {
                    let declared = Declared { ty, outside: false };
                    self.variables.insert(one.g_name.clone(), declared);
                }
            }
        }
        let result = self.expression(&mut method.g_expression, Some(&returns));
        self.variables = outer;
        result.map(drop)
    }
}

/// A name that is not `true` or `false`, alone or in parentheses.
fn is_name(node: &Node) -> bool {
    match node {
        Name(name) => !matches!(name.g_text.as_str(), "true" | "false"),
        Paren(paren) => paren.g_thenExpr.is_none() && is_name(&paren.g_value),
        _ => false,
    }
}

fn is_day(name: &str) -> bool {
    crate::frontend::DAYS.contains(&name)
}

fn language_type(of: crate::type_neutral::Type) -> Ty {
    Ty::built_in(of.word()).expect("the reader's types are the language's")
}

/// What the language's own functions take.
fn argument_type(name: &str, index: usize) -> Known {
    Some(match (name, index) {
        ("isPresent", _) | ("inDayTimeRange", 0 | 2) => return None,
        ("not", _) => Ty::Boolean,
        ("toNum", 0)
        | (
            "toUpperCase" | "toLowerCase" | "trim" | "len" | "length" | "startsWith" | "endsWith"
            | "contains",
            _,
        ) => Ty::String,
        _ => {
            function_type(name)?;
            Ty::Number
        }
    })
}

fn external(at: [usize; 2], of: &Ty, class: &[&str], method: &str, args: Vec<Node>) -> Node {
    External(neutral::g_TinyExpressionNeutralAST_2e_External {
        span: at,
        node_id: 0,
        g_type: Some(of.name().to_owned()),
        g_className: Some(Box::new(Node::g_TinyExpressionNeutralAST_2e_QualifiedName(
            neutral::g_TinyExpressionNeutralAST_2e_QualifiedName {
                span: at,
                node_id: 0,
                g_head: class[0].to_owned(),
                g_tail: class[1..].iter().map(|part| (*part).to_owned()).collect(),
            },
        ))),
        g_name: method.to_owned(),
        g_args: args,
    })
}

/// The default of an exhaustive `match`: it fails, because no case fits.
fn no_case(at: [usize; 2], of: &Ty) -> Node {
    Default_(neutral::g_TinyExpressionNeutralAST_2e_Default {
        span: at,
        node_id: 0,
        g_value: Box::new(external(at, of, &NO_MATCHING_CASE, "fail", Vec::new())),
    })
}
