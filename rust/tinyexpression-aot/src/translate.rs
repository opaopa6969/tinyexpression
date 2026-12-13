//! Translates the body of a ```` ```java:Class ```` code block to the Rust registration code a
//! ```` ```rust:Class ```` block would contain (issue #264). The translated range is a fixed
//! list (`docs/java-to-rust-translation.md`): what is outside it is refused with a diagnostic at
//! its position in the Java body, never approximated. Arbitrary Java is not a goal.
//!
//! The body is parsed with the parser ubnfc generates from `grammar/java-body.ubnf` (derived
//! from Unlaxer's Java language profile). The output records which Rust bytes came from which
//! Java node, so the compiler's diagnostics for the translated code point back into the body.
use crate::generated::java_body::{self as jb, Ast};
use std::collections::HashMap;

/// A code-point span `[start, end)` in the Java body.
pub type Span = [usize; 2];

#[derive(Clone, Debug, PartialEq, Eq)]
pub struct Diagnostic {
    /// `TJ001` the body does not parse; `TJ002` outside the translated range; `TJ003` not valid
    /// Java where the translator checks it (types, names, literals).
    pub code: &'static str,
    pub span: Span,
    pub message: String,
}

/// The translated Rust module (it defines `pub fn register`) and its map back to the body.
#[derive(Clone, Debug)]
pub struct Translation {
    pub rust: String,
    /// `(rust byte start, rust byte end, java span)`, outermost first.
    segments: Vec<(usize, usize, Span)>,
}

impl Translation {
    /// The Java span of the innermost translated node whose code contains the Rust byte range
    /// (else the one containing its start). `None` for the fixed scaffolding.
    pub fn java_span(&self, mut start: usize, mut end: usize) -> Option<Span> {
        // rustc reports a parenthesized operand with its parentheses, which the translation adds.
        let bytes = self.rust.as_bytes();
        while end >= start + 2
            && bytes.get(start) == Some(&b'(')
            && bytes.get(end - 1) == Some(&b')')
        {
            start += 1;
            end -= 1;
        }
        let narrowest = |fits: &dyn Fn(&(usize, usize, Span)) -> bool| {
            self.segments
                .iter()
                .filter(|s| fits(s))
                .min_by_key(|(a, b, _)| b - a)
                .map(|s| s.2)
        };
        narrowest(&|(a, b, _)| *a <= start && end <= *b)
            .or_else(|| narrowest(&|(a, b, _)| *a <= start && start < *b))
    }
}

pub fn translate(identifier: &str, body: &str) -> Result<Translation, Vec<Diagnostic>> {
    let chars: Vec<char> = body.chars().collect();
    let parsed = jb::parse(body);
    let unit = match parsed.ast {
        Some(Ast::g_JavaBodyAST_2e_CompilationUnit(unit))
            if parsed.ok && parsed.consumed_cp == chars.len() =>
        {
            unit
        }
        _ => {
            let at = parsed
                .diagnostics
                .iter()
                .map(|d| d.farthest_cp.max(d.offset_cp))
                .max()
                .unwrap_or(parsed.consumed_cp)
                .min(chars.len());
            let mut expected: Vec<&str> = parsed
                .diagnostics
                .iter()
                .flat_map(|d| d.farthest_expected.iter().chain(&d.expected).copied())
                .collect();
            expected.sort_unstable();
            expected.dedup();
            expected.truncate(8);
            let end = (at + 1).min(chars.len()).max(at);
            return Err(vec![Diagnostic {
                code: "TJ001",
                span: [at, end],
                message: if expected.is_empty() {
                    "the Java body does not parse here".into()
                } else {
                    format!(
                        "the Java body does not parse here; expected {}",
                        expected.join(", ")
                    )
                },
            }]);
        }
    };
    let mut t = Translator {
        chars,
        marks: vec![],
        diagnostics: vec![],
        context_imported: false,
        helpers: HashMap::new(),
        class_name: identifier.to_owned(),
    };
    let rust = t.unit(identifier, &unit);
    if !t.diagnostics.is_empty() {
        t.diagnostics.sort_by_key(|d| d.span);
        return Err(t.diagnostics);
    }
    Ok(t.finish(&rust))
}

// ---------------------------------------------------------------- types

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
enum Ty {
    Boolean,
    Byte,
    Short,
    Char,
    Int,
    Long,
    Float,
    Double,
    Str,
    Object,
    Number,
    Context,
    OptStr,
    OptNum,
    OptBool,
    Chars,
    Null,
    Void,
}
use Ty::*;

impl Ty {
    fn numeric(self) -> bool {
        matches!(self, Byte | Short | Char | Int | Long | Float | Double)
    }
    fn reference(self) -> bool {
        matches!(self, Str | Object | Number)
    }
    fn rust(self) -> &'static str {
        match self {
            Boolean => "bool",
            Byte => "i8",
            Short => "i16",
            Char => "u16",
            Int => "i32",
            Long => "i64",
            Float => "f32",
            Double => "f64",
            Str | OptStr => "Option<String>",
            Object | Number | Null => "Value",
            Context => "&dyn Variables",
            OptNum => "Option<Value>",
            OptBool => "Option<bool>",
            Chars => "Vec<i32>",
            Void => "()",
        }
    }
    fn java(self) -> &'static str {
        match self {
            Boolean => "boolean",
            Byte => "byte",
            Short => "short",
            Char => "char",
            Int => "int",
            Long => "long",
            Float => "float",
            Double => "double",
            Str => "String",
            Object => "Object",
            Number => "Number",
            Context => "CalculationContext",
            OptStr => "Optional<String>",
            OptNum => "Optional<Number>",
            OptBool => "Optional<Boolean>",
            Chars => "IntStream",
            Null => "null",
            Void => "void",
        }
    }
    fn default_value(self) -> &'static str {
        match self {
            Boolean => "false",
            Byte => "0i8",
            Short => "0i16",
            Char => "0u16",
            Int => "0i32",
            Long => "0i64",
            Float => "0.0f32",
            Double => "0.0f64",
            Str => "None",
            _ => "Value::Null",
        }
    }
}

/// Binary numeric promotion (JLS 5.6).
fn promote(a: Ty, b: Ty) -> Ty {
    if a == Double || b == Double {
        Double
    } else if a == Float || b == Float {
        Float
    } else if a == Long || b == Long {
        Long
    } else {
        Int
    }
}

/// Widening primitive conversion (JLS 5.1.2).
fn widens(from: Ty, to: Ty) -> bool {
    let rank = |t| match t {
        Byte => 1,
        Short => 2,
        Int => 3,
        Long => 4,
        Float => 5,
        Double => 6,
        _ => 0,
    };
    match (from, to) {
        (Char, Int | Long | Float | Double) => true,
        (Char, _) | (_, Char) => false,
        (a, b) => rank(a) > 0 && rank(a) < rank(b),
    }
}

fn fits(value: i64, to: Ty) -> bool {
    match to {
        Byte => i8::try_from(value).is_ok(),
        Short => i16::try_from(value).is_ok(),
        Char => u16::try_from(value).is_ok(),
        _ => false,
    }
}

/// A primitive cast (JLS 5.1.3): a floating value narrows to `byte`, `short` and `char`
/// through `int`; Rust's `as` already saturates and truncates as Java does otherwise.
fn cast_code(code: &str, from: Ty, to: Ty) -> String {
    if from == to {
        code.to_owned()
    } else if matches!(from, Float | Double) && matches!(to, Byte | Short | Char) {
        format!("((({code}) as i32) as {})", to.rust())
    } else {
        format!("(({code}) as {})", to.rust())
    }
}

#[derive(Clone, Debug)]
struct Ex {
    code: String,
    ty: Ty,
    /// The value of an integral constant expression (JLS 15.29), for assignment narrowing.
    constant: Option<i64>,
}

fn ex(code: impl Into<String>, ty: Ty) -> Ex {
    Ex {
        code: code.into(),
        ty,
        constant: None,
    }
}

struct Local {
    ty: Ty,
    rust: String,
    is_final: bool,
}

struct Field {
    ty: Ty,
    is_static: bool,
    is_final: bool,
}

/// The names visible in a method body.
struct Scope<'a> {
    fields: &'a HashMap<String, Field>,
    locals: Vec<Vec<(String, Local)>>,
    is_static: bool,
    /// Inside a lambda: assignments are outside the translated range.
    lambda: usize,
    returns: Ty,
}

impl Scope<'_> {
    fn local(&self, name: &str) -> Option<&Local> {
        self.locals
            .iter()
            .rev()
            .flat_map(|s| s.iter().rev())
            .find(|(n, _)| n == name)
            .map(|(_, l)| l)
    }
}

/// Where an assignment stores.
struct Place {
    code: String,
    ty: Ty,
    is_final: bool,
    name: String,
}

const EXCEPTIONS: &[&str] = &[
    "RuntimeException",
    "IllegalStateException",
    "IllegalArgumentException",
    "UnsupportedOperationException",
    "ArithmeticException",
    "NullPointerException",
    "IndexOutOfBoundsException",
];

const MARK_START: char = '\u{E000}';
const MARK_ID: char = '\u{E001}';
const MARK_END: char = '\u{E002}';

struct Translator {
    chars: Vec<char>,
    marks: Vec<Span>,
    diagnostics: Vec<Diagnostic>,
    context_imported: bool,
    /// Helper class name → what its `toString()` returns.
    helpers: HashMap<String, String>,
    class_name: String,
}

type R<T> = Result<T, Diagnostic>;

fn ident_ok(name: &str) -> bool {
    !name.contains('$')
}

impl Translator {
    // ---- spans and diagnostics ----

    /// The node span without the whitespace the parser includes after it.
    fn span(&self, ast: &Ast) -> Span {
        let [mut start, mut end] = ast.span().unwrap_or([0, 0]);
        end = end.min(self.chars.len());
        while end > start && self.chars[end - 1].is_whitespace() {
            end -= 1;
        }
        while start < end && self.chars[start].is_whitespace() {
            start += 1;
        }
        [start, end]
    }

    fn error<T>(&self, code: &'static str, ast: &Ast, message: impl Into<String>) -> R<T> {
        Err(Diagnostic {
            code,
            span: self.span(ast),
            message: message.into(),
        })
    }

    fn outside<T>(&self, ast: &Ast, what: impl std::fmt::Display) -> R<T> {
        self.error(
            "TJ002",
            ast,
            format!("{what} is outside the Java to Rust translation range"),
        )
    }

    fn invalid<T>(&self, ast: &Ast, what: impl Into<String>) -> R<T> {
        self.error("TJ003", ast, what)
    }

    /// Wraps code translated from `ast` so the compiler's spans map back to it.
    fn mark(&mut self, ast: &Ast, code: impl AsRef<str>) -> String {
        let id = self.marks.len();
        self.marks.push(self.span(ast));
        format!("{MARK_START}{id}{MARK_ID}{}{MARK_END}", code.as_ref())
    }

    fn finish(&self, marked: &str) -> Translation {
        let mut rust = String::with_capacity(marked.len());
        let mut open: Vec<(usize, Span)> = vec![];
        let mut segments = vec![];
        let mut chars = marked.chars();
        while let Some(c) = chars.next() {
            match c {
                MARK_START => {
                    let id: String = chars.by_ref().take_while(|c| *c != MARK_ID).collect();
                    let id: usize = id.parse().expect("translator mark id");
                    open.push((rust.len(), self.marks[id]));
                }
                MARK_END => {
                    let (start, span) = open.pop().expect("balanced translator marks");
                    segments.push((start, rust.len(), span));
                }
                c => rust.push(c),
            }
        }
        segments.sort_by_key(|(a, b, _)| (*a, std::cmp::Reverse(*b)));
        Translation { rust, segments }
    }

    // ---- the compilation unit ----

    fn unit(
        &mut self,
        identifier: &str,
        unit: &jb::ast::g_JavaBodyAST_2e_CompilationUnit,
    ) -> String {
        for import in &unit.g_imports {
            let Ast::g_JavaBodyAST_2e_ImportDeclaration(i) = import else {
                continue;
            };
            let name = compact(&i.g_name);
            match (name.as_str(), i.g_wildcard.is_some()) {
                ("org.unlaxer.tinyexpression.CalculationContext", false)
                | ("org.unlaxer.tinyexpression", true) => self.context_imported = true,
                ("java.util.Optional", false) | ("java.util", true) => {}
                _ => {
                    let span = self.span(import);
                    self.diagnostics.push(Diagnostic {
                        code: "TJ002",
                        span,
                        message: format!(
                            "import {name} is outside the Java to Rust translation range"
                        ),
                    });
                }
            }
        }
        let mut main = None;
        for class in &unit.g_classes {
            let Ast::g_JavaBodyAST_2e_ClassDeclaration(c) = class else {
                continue;
            };
            if c.g_name == identifier && main.is_none() {
                main = Some((class, c));
            } else if let Err(d) = self.helper(class, c) {
                self.diagnostics.push(d);
            }
        }
        let Some((class, main)) = main else {
            self.diagnostics.push(Diagnostic {
                code: "TJ003",
                span: [0, self.chars.len()],
                message: format!("the body declares no class {identifier}"),
            });
            return String::new();
        };
        self.class(class, main)
    }

    /// A helper class: only `public String toString() { return "<text>"; }`, so that
    /// `new C()` is an opaque object with a fixed text, as `HostObject` is.
    fn helper(&mut self, class: &Ast, c: &jb::ast::g_JavaBodyAST_2e_ClassDeclaration) -> R<()> {
        if c.g_name == self.class_name || self.helpers.contains_key(&c.g_name) {
            return self.invalid(class, format!("duplicate class {}", c.g_name));
        }
        let mut display = None;
        for member in &c.g_members {
            let Ast::g_JavaBodyAST_2e_MethodDeclaration(m) = member else {
                return self.outside(member, "a field or constructor of a helper class");
            };
            let returns_string = matches!(&*m.g_type, Ast::g_JavaBodyAST_2e_TypeRef(t) if t.g_name == "String" && t.g_dims.is_empty());
            let statements = match &*m.g_body {
                Ast::g_JavaBodyAST_2e_Block(b) => &b.g_statements,
                _ => return self.outside(member, "this method"),
            };
            let text = match statements.as_slice() {
                [Ast::g_JavaBodyAST_2e_ReturnStatement(r)] => r
                    .g_value
                    .as_deref()
                    .map(core)
                    .and_then(|v| self.string_literal(v).transpose())
                    .transpose()?,
                _ => None,
            };
            match text {
                Some(text)
                    if m.g_name == "toString"
                        && m.g_parameters.is_empty()
                        && returns_string
                        && display.is_none() =>
                {
                    display = Some(text)
                }
                _ => {
                    return self.outside(
                        member,
                        "a helper class method other than `public String toString() { return \"text\"; }`",
                    )
                }
            }
        }
        let Some(display) = display else {
            return self.outside(
                class,
                "a helper class without `public String toString() { return \"text\"; }`",
            );
        };
        self.helpers.insert(c.g_name.clone(), display);
        Ok(())
    }

    fn class(&mut self, class: &Ast, c: &jb::ast::g_JavaBodyAST_2e_ClassDeclaration) -> String {
        let _ = class;
        let mut fields = HashMap::new();
        let mut state = String::new();
        let mut init = String::new();
        let mut statics = String::new();
        for member in &c.g_members {
            if let Ast::g_JavaBodyAST_2e_FieldDeclaration(f) = member {
                match self.field(member, f, &fields) {
                    Ok((field, code)) => {
                        if field.is_static {
                            statics.push_str(&self.mark(
                                member,
                                format!(
                                    "#[allow(non_snake_case)]\nfn sf_{}() -> {} {{ {code} }}\n",
                                    f.g_name,
                                    field.ty.rust()
                                ),
                            ));
                        } else {
                            state.push_str(&format!("    f_{}: {},\n", f.g_name, field.ty.rust()));
                            init.push_str(&format!("            f_{}: {code},\n", f.g_name));
                        }
                        fields.insert(f.g_name.clone(), field);
                    }
                    Err(d) => self.diagnostics.push(d),
                }
            }
        }
        let mut methods = String::new();
        let mut binds = String::new();
        let mut seen: HashMap<(String, usize), ()> = HashMap::new();
        for (index, member) in c.g_members.iter().enumerate() {
            match member {
                Ast::g_JavaBodyAST_2e_MethodDeclaration(m) => {
                    match self.method(index, member, m, &fields, &mut seen) {
                        Ok((function, bind)) => {
                            methods.push_str(&function);
                            binds.push_str(&bind);
                        }
                        Err(d) => self.diagnostics.push(d),
                    }
                }
                Ast::g_JavaBodyAST_2e_ConstructorDeclaration(_) => {
                    if let Err(d) = self.outside::<()>(member, "a constructor") {
                        self.diagnostics.push(d);
                    }
                }
                _ => {}
            }
        }
        format!(
            "// Translated from the java:{name} code block by tinyexpression-aot (issue #264).\n\
             // Generated; the Java body is the source.\n\
             #![allow(unused, non_snake_case, unreachable_code, unused_parens, unused_braces)]\n\
             use tinyexpression_rs::runtime::bindings::{{BindingError, ClassBindings}};\n\
             use tinyexpression_rs::runtime::java_body as j;\n\
             use tinyexpression_rs::runtime::{{ExternalError, Variables}};\n\
             use tinyexpression_rs::Value;\n\n\
             {statics}\n\
             /// The fields of the one instance the bound methods share.\n\
             struct State {{\n{state}}}\n\
             impl State {{\n    fn new() -> Self {{\n        State {{\n{init}        }}\n    }}\n}}\n\n\
             {methods}\
             pub fn register(class: &mut ClassBindings) -> Result<(), BindingError> {{\n\
             \x20   let state = std::rc::Rc::new(std::cell::RefCell::new(State::new()));\n\
             {binds}\
             \x20   Ok(())\n}}\n",
            name = c.g_name
        )
    }

    fn modifiers(&self, member: &Ast, modifiers: &[String]) -> R<(bool, bool, bool)> {
        let (mut public, mut is_static, mut is_final) = (false, false, false);
        for m in modifiers {
            match m.as_str() {
                "public" => public = true,
                "static" => is_static = true,
                "final" => is_final = true,
                "private" | "protected" => {}
                a if a.starts_with('@') => {}
                other => return self.outside(member, format!("the modifier {other}")),
            }
        }
        Ok((public, is_static, is_final))
    }

    fn field(
        &mut self,
        member: &Ast,
        f: &jb::ast::g_JavaBodyAST_2e_FieldDeclaration,
        fields: &HashMap<String, Field>,
    ) -> R<(Field, String)> {
        let (_, is_static, is_final) = self.modifiers(member, &f.g_modifiers)?;
        if !ident_ok(&f.g_name) {
            return self.outside(member, "a name with `$`");
        }
        if fields.contains_key(&f.g_name) {
            return self.invalid(member, format!("variable {} is already defined", f.g_name));
        }
        if is_static && !is_final {
            return self.outside(member, "a static field that is not final");
        }
        let ty = self.type_ref(&f.g_type)?;
        if !matches!(
            ty,
            Boolean | Byte | Short | Char | Int | Long | Float | Double | Str | Object
        ) {
            return self.outside(&f.g_type, format!("a field of type {}", ty.java()));
        }
        let code = match &f.g_value {
            None if is_final => {
                return self.outside(member, "a final field without an initializer");
            }
            None => ty.default_value().to_owned(),
            Some(value) => {
                if !is_literal(core(value)) {
                    return self.outside(value, "a field initializer that is not a literal");
                }
                let empty = HashMap::new();
                let mut scope = Scope {
                    fields: &empty,
                    locals: vec![vec![]],
                    is_static: true,
                    lambda: 0,
                    returns: Void,
                };
                let e = self.expr(&mut scope, value)?;
                let code = self.convert(value, e, ty, true)?;
                self.mark(value, code)
            }
        };
        Ok((
            Field {
                ty,
                is_static,
                is_final,
            },
            code,
        ))
    }

    fn type_ref(&self, ast: &Ast) -> R<Ty> {
        let t = match ast {
            Ast::g_JavaBodyAST_2e_TypeRef(t) => t,
            Ast::Text(v) if v == "void" => return Ok(Void),
            _ => return self.outside(ast, "this type"),
        };
        if !t.g_dims.is_empty() {
            return self.outside(ast, "an array type");
        }
        let name = compact(&t.g_name);
        Ok(match name.as_str() {
            "boolean" => Boolean,
            "byte" => Byte,
            "short" => Short,
            "char" => Char,
            "int" => Int,
            "long" => Long,
            "float" => Float,
            "double" => Double,
            "String" | "java.lang.String" => Str,
            "Object" | "java.lang.Object" => Object,
            "Number" | "java.lang.Number" => Number,
            "org.unlaxer.tinyexpression.CalculationContext" => Context,
            "CalculationContext" if self.context_imported => Context,
            "CalculationContext" => {
                return self.invalid(ast, "CalculationContext is used without its import")
            }
            n if self.helpers.contains_key(n) => Object,
            n => return self.outside(ast, format!("the type {n}")),
        })
    }

    // ---- methods ----

    fn method(
        &mut self,
        index: usize,
        member: &Ast,
        m: &jb::ast::g_JavaBodyAST_2e_MethodDeclaration,
        fields: &HashMap<String, Field>,
        seen: &mut HashMap<(String, usize), ()>,
    ) -> R<(String, String)> {
        let (public, is_static, _) = self.modifiers(member, &m.g_modifiers)?;
        if !public {
            return self.outside(
                member,
                "a method that is not public (formulas call public methods; calls between methods are outside the range)",
            );
        }
        if !ident_ok(&m.g_name) {
            return self.outside(member, "a name with `$`");
        }
        let returns = self.type_ref(&m.g_type)?;
        if !matches!(
            returns,
            Void | Boolean | Byte | Short | Int | Long | Float | Double | Str | Object
        ) {
            return self.outside(&m.g_type, format!("a method returning {}", returns.java()));
        }
        let mut scope = Scope {
            fields,
            locals: vec![vec![]],
            is_static,
            lambda: 0,
            returns,
        };
        let mut signature = String::new();
        let mut prologue = String::new();
        let mut host_types = vec![];
        let mut host_args = vec![];
        for p in &m.g_parameters {
            let Ast::g_JavaBodyAST_2e_Parameter(param) = p else {
                continue;
            };
            let ty = self.type_ref(&param.g_type)?;
            if !ident_ok(&param.g_name) {
                return self.outside(p, "a name with `$`");
            }
            if scope.local(&param.g_name).is_some() {
                return self.invalid(p, format!("variable {} is already defined", param.g_name));
            }
            let rust = format!("l_{}", param.g_name);
            match ty {
                Context => {
                    prologue.push_str(
                        &self.mark(p, format!("    let {rust}: &dyn Variables = vars;\n")),
                    );
                    host_args.push("vars".to_owned());
                }
                Boolean | Byte | Short | Int | Long | Float | Double | Str | Object => {
                    signature.push_str(&self.mark(p, format!(", mut {rust}: {}", ty.rust())));
                    host_args.push(format!("a{}", host_types.len()));
                    host_types.push(ty.rust());
                }
                _ => {
                    return self.outside(p, format!("a parameter of type {}", ty.java()));
                }
            }
            scope.locals[0].push((
                param.g_name.clone(),
                Local {
                    ty,
                    rust,
                    is_final: param.g_final.is_some(),
                },
            ));
        }
        if host_types.len() > 6 {
            return self.outside(
                member,
                "a method with more than 6 parameters besides CalculationContext",
            );
        }
        if seen
            .insert((m.g_name.clone(), host_types.len()), ())
            .is_some()
        {
            return self.outside(
                member,
                "two public methods with one name and one argument count (Java picks either)",
            );
        }
        let body = self.block_body(&mut scope, &m.g_body, 1)?;
        let tail = if returns == Void { "    Ok(())\n" } else { "" };
        let function_name = format!("m{index}_{}", m.g_name);
        let function = self.mark(
            member,
            format!(
                "fn {function_name}(this: &mut State, vars: &dyn Variables{signature}) -> Result<{}, ExternalError> {{\n{prologue}{body}{tail}}}\n\n",
                returns.rust()
            ),
        );
        let tuple = |items: &[String]| match items.len() {
            0 => "()".to_owned(),
            1 => format!("({},)", items[0]),
            _ => format!("({})", items.join(", ")),
        };
        let types: Vec<String> = host_types.iter().map(|t| t.to_string()).collect();
        let names: Vec<String> = (0..host_types.len()).map(|i| format!("a{i}")).collect();
        let bind = self.mark(
            member,
            format!(
                "    {{\n        let state = state.clone();\n        class.bind::<{}, {}, _>({:?}, move |vars, {}| {{\n            let mut this = state.borrow_mut();\n            {function_name}(&mut this, vars{})\n        }})?;\n    }}\n",
                tuple(&types),
                returns.rust(),
                m.g_name,
                tuple(&names),
                host_args
                    .iter()
                    .filter(|a| *a != "vars")
                    .map(|a| format!(", {a}"))
                    .collect::<String>()
            ),
        );
        Ok((function, bind))
    }

    // ---- statements ----

    fn block_body(&mut self, scope: &mut Scope<'_>, block: &Ast, depth: usize) -> R<String> {
        let Ast::g_JavaBodyAST_2e_Block(b) = block else {
            return self.outside(block, "this method body");
        };
        scope.locals.push(vec![]);
        let mut out = String::new();
        for statement in &b.g_statements {
            let code = self.statement(scope, statement, depth);
            match code {
                Ok(code) => out.push_str(&code),
                Err(d) => {
                    scope.locals.pop();
                    return Err(d);
                }
            }
        }
        scope.locals.pop();
        Ok(out)
    }

    fn nested(&mut self, scope: &mut Scope<'_>, statement: &Ast, depth: usize) -> R<String> {
        if matches!(statement, Ast::g_JavaBodyAST_2e_LocalVariable(_)) {
            return self.invalid(statement, "a declaration is not allowed here");
        }
        let pad = "    ".repeat(depth);
        if matches!(statement, Ast::g_JavaBodyAST_2e_Block(_)) {
            let body = self.block_body(scope, statement, depth + 1)?;
            return Ok(self.mark(statement, format!("{{\n{body}{pad}}}")));
        }
        scope.locals.push(vec![]);
        let body = self.statement(scope, statement, depth + 1);
        scope.locals.pop();
        Ok(format!("{{\n{}{pad}}}", body?))
    }

    fn statement(&mut self, scope: &mut Scope<'_>, statement: &Ast, depth: usize) -> R<String> {
        let pad = "    ".repeat(depth);
        let code = match statement {
            Ast::g_JavaBodyAST_2e_Block(_) => {
                let body = self.block_body(scope, statement, depth + 1)?;
                format!("{{\n{body}{pad}}}")
            }
            Ast::g_JavaBodyAST_2e_EmptyStatement(_) => return Ok(String::new()),
            Ast::g_JavaBodyAST_2e_IfStatement(s) => {
                let condition = self.expr(scope, &s.g_condition)?;
                let condition = self.convert(&s.g_condition, condition, Boolean, false)?;
                let then = self.nested(scope, &s.g_then, depth)?;
                match &s.g_otherwise {
                    Some(otherwise) => {
                        let otherwise = self.nested(scope, otherwise, depth)?;
                        format!("if {condition} {then} else {otherwise}")
                    }
                    None => format!("if {condition} {then}"),
                }
            }
            Ast::g_JavaBodyAST_2e_ReturnStatement(s) => match (&s.g_value, scope.returns) {
                (None, Void) => "return Ok(());".to_owned(),
                (None, _) => return self.invalid(statement, "missing return value"),
                (Some(_), Void) => {
                    return self.invalid(statement, "a void method cannot return a value")
                }
                (Some(value), returns) => {
                    let e = self.expr(scope, value)?;
                    let code = self.convert(value, e, returns, true)?;
                    format!("return Ok({code});")
                }
            },
            Ast::g_JavaBodyAST_2e_ThrowStatement(s) => {
                let value = core(&s.g_value);
                let Ast::g_JavaBodyAST_2e_NewObject(n) = value else {
                    return self.outside(
                        &s.g_value,
                        "a throw of something other than `new <exception>(...)`",
                    );
                };
                let simple = compact(&n.g_type);
                let simple = simple
                    .strip_prefix("java.lang.")
                    .unwrap_or(&simple)
                    .to_owned();
                if !EXCEPTIONS.contains(&simple.as_str()) {
                    return self.outside(value, format!("throwing {}", n.g_type));
                }
                let args = arguments(&n.g_arguments);
                let message = match args {
                    [] => "None".to_owned(),
                    [message] => {
                        let e = self.expr(scope, message)?;
                        self.convert(message, e, Str, false)?
                    }
                    _ => {
                        return self
                            .outside(value, "an exception constructor with more than a message")
                    }
                };
                format!("return Err(j::exception(\"java.lang.{simple}\", {message}));")
            }
            Ast::g_JavaBodyAST_2e_LocalVariable(v) => {
                if !ident_ok(&v.g_name) {
                    return self.outside(statement, "a name with `$`");
                }
                if scope.local(&v.g_name).is_some() {
                    return self.invalid(
                        statement,
                        format!("variable {} is already defined", v.g_name),
                    );
                }
                let declared = match &*v.g_type {
                    Ast::Text(t) if t == "var" => None,
                    t => Some(self.type_ref(t)?),
                };
                if declared == Some(Void) || declared == Some(Chars) {
                    return self.invalid(statement, "illegal local variable type");
                }
                let (ty, value) = match (&v.g_value, declared) {
                    (None, None) => {
                        return self.invalid(
                            statement,
                            "cannot infer the type of a `var` without an initializer",
                        )
                    }
                    (None, Some(ty)) => (ty, None),
                    (Some(value), declared) => {
                        let e = self.expr(scope, value)?;
                        let ty = match declared {
                            Some(ty) => ty,
                            None if matches!(e.ty, Null | Void | Chars) => {
                                return self.invalid(
                                    value,
                                    format!("cannot infer a `var` type from {}", e.ty.java()),
                                )
                            }
                            None => e.ty,
                        };
                        (ty, Some(self.convert(value, e, ty, true)?))
                    }
                };
                let rust = format!("l_{}", v.g_name);
                let code = match value {
                    Some(value) => format!("let mut {rust}: {} = {value};", ty.rust()),
                    None => format!("let mut {rust}: {};", ty.rust()),
                };
                scope.locals.last_mut().expect("block scope").push((
                    v.g_name.clone(),
                    Local {
                        ty,
                        rust,
                        is_final: v.g_final.is_some(),
                    },
                ));
                code
            }
            Ast::g_JavaBodyAST_2e_ExpressionStatement(s) => {
                let e = core(&s.g_expression);
                let allowed = match e {
                    Ast::g_JavaBodyAST_2e_Assignment(_) | Ast::g_JavaBodyAST_2e_NewObject(_) => {
                        true
                    }
                    Ast::g_JavaBodyAST_2e_PrefixExpression(p) => {
                        matches!(p.g_op.as_str(), "++" | "--")
                    }
                    Ast::g_JavaBodyAST_2e_Postfix(p) => {
                        p.g_suffix.is_some()
                            || matches!(p.g_selectors.last(), Some(Ast::g_JavaBodyAST_2e_Selector(s)) if s.g_arguments.is_some())
                    }
                    _ => false,
                };
                if !allowed {
                    return self.invalid(statement, "not a statement");
                }
                let e = self.expr(scope, &s.g_expression)?;
                format!("{};", e.code)
            }
            other => return self.outside(other, "this statement"),
        };
        Ok(format!("{pad}{}\n", self.mark(statement, code)))
    }

    // ---- expressions ----

    fn expr(&mut self, scope: &mut Scope<'_>, ast: &Ast) -> R<Ex> {
        let mut e = self.expr_inner(scope, ast)?;
        e.code = self.mark(ast, e.code);
        Ok(e)
    }

    fn expr_inner(&mut self, scope: &mut Scope<'_>, ast: &Ast) -> R<Ex> {
        match ast {
            Ast::g_JavaBodyAST_2e_Conditional(c) => match (&c.g_then, &c.g_otherwise) {
                (Some(then), Some(otherwise)) => {
                    self.conditional(scope, ast, &c.g_condition, then, otherwise)
                }
                _ => self.expr(scope, &c.g_condition),
            },
            Ast::g_JavaBodyAST_2e_BinaryExpr(b) => {
                let Some(left) = &b.g_left else {
                    return self.outside(ast, "this expression");
                };
                let mut acc = self.expr(scope, left)?;
                for (op, right) in b.g_op.iter().zip(&b.g_right) {
                    let r = self.expr(scope, right)?;
                    acc = self.binary(ast, acc, op, r)?;
                }
                Ok(acc)
            }
            Ast::g_JavaBodyAST_2e_Parenthesized(p) => {
                let e = self.expr(scope, &p.g_value)?;
                Ok(Ex {
                    code: format!("({})", e.code),
                    ..e
                })
            }
            Ast::g_JavaBodyAST_2e_Lambda(_) => self.outside(
                ast,
                "a lambda other than the argument of chars().allMatch/anyMatch/noneMatch",
            ),
            Ast::g_JavaBodyAST_2e_Assignment(a) => {
                self.assign(scope, ast, &a.g_target, &a.g_op, &a.g_value)
            }
            Ast::g_JavaBodyAST_2e_PrefixExpression(p) => {
                self.prefix(scope, ast, &p.g_op, &p.g_operand)
            }
            Ast::g_JavaBodyAST_2e_Cast(c) => {
                let to = match c.g_type.as_str() {
                    "boolean" => Boolean,
                    "byte" => Byte,
                    "short" => Short,
                    "char" => Char,
                    "int" => Int,
                    "long" => Long,
                    "float" => Float,
                    "double" => Double,
                    other => return self.outside(ast, format!("a cast to {other}")),
                };
                let e = self.expr(scope, &c.g_value)?;
                if e.ty == to {
                    return Ok(e);
                }
                if !(e.ty.numeric() && to.numeric()) {
                    return self.invalid(
                        ast,
                        format!(
                            "incompatible types: {} cannot be cast to {}",
                            e.ty.java(),
                            to.java()
                        ),
                    );
                }
                let constant = e.constant.map(|v| match to {
                    Byte => v as i8 as i64,
                    Short => v as i16 as i64,
                    Char => v as u16 as i64,
                    Int => v as i32 as i64,
                    _ => v,
                });
                Ok(Ex {
                    code: cast_code(&e.code, e.ty, to),
                    ty: to,
                    constant: constant.filter(|_| matches!(to, Byte | Short | Char | Int)),
                })
            }
            Ast::g_JavaBodyAST_2e_Postfix(p) => self.postfix(scope, ast, p),
            Ast::g_JavaBodyAST_2e_NameRef(n) => self.name(scope, ast, &n.g_name),
            Ast::g_JavaBodyAST_2e_ThisRef(_) => self.outside(ast, "`this` as a value"),
            Ast::g_JavaBodyAST_2e_Call(_) => self.outside(
                ast,
                "a call of a method of the class (calls between methods)",
            ),
            Ast::g_JavaBodyAST_2e_NewObject(n) => {
                let name = compact(&n.g_type);
                let Some(display) = self.helpers.get(&name).cloned() else {
                    return self.outside(ast, format!("new {name}"));
                };
                if !arguments(&n.g_arguments).is_empty() {
                    return self.invalid(ast, format!("{name} has no constructor with arguments"));
                }
                Ok(ex(
                    format!("j::new_object({name:?}, {})", rust_str(&display)),
                    Object,
                ))
            }
            Ast::g_JavaBodyAST_2e_NumberLiteral(n) => self.number(ast, &n.g_text, false),
            Ast::g_JavaBodyAST_2e_BooleanLiteral(b) => Ok(ex(b.g_text.clone(), Boolean)),
            Ast::g_JavaBodyAST_2e_NullLiteral(_) => Ok(ex("None", Null)),
            Ast::g_JavaBodyAST_2e_CharLiteral(c) => {
                let inner = c
                    .g_text
                    .strip_prefix('\'')
                    .and_then(|t| t.strip_suffix('\''));
                let units = inner.map(|t| unescape(t, false)).transpose().ok().flatten();
                match units.as_deref() {
                    Some([unit]) => Ok(Ex {
                        code: format!("{unit}u16"),
                        ty: Char,
                        constant: Some(i64::from(*unit)),
                    }),
                    _ => self.invalid(ast, "an invalid character literal"),
                }
            }
            Ast::g_JavaBodyAST_2e_StringLiteral(_) | Ast::g_JavaBodyAST_2e_TextBlockLiteral(_) => {
                let text = self.string_literal(ast)?.expect("a string literal");
                Ok(ex(format!("Some(String::from({}))", rust_str(&text)), Str))
            }
            other => self.outside(other, "this expression"),
        }
    }

    /// The text of a string literal or text block (`None` for another node).
    fn string_literal(&self, ast: &Ast) -> R<Option<String>> {
        let units = match ast {
            Ast::g_JavaBodyAST_2e_StringLiteral(s) => {
                let inner = &s.g_text[1..s.g_text.len() - 1];
                unescape(inner, false)
            }
            Ast::g_JavaBodyAST_2e_TextBlockLiteral(t) => text_block(&t.g_text),
            _ => return Ok(None),
        };
        let units = match units {
            Ok(u) => u,
            Err(message) => return self.invalid(ast, message),
        };
        match String::from_utf16(&units) {
            Ok(s) => Ok(Some(s)),
            Err(_) => self.outside(ast, "a string with an unpaired surrogate"),
        }
    }

    fn number(&self, ast: &Ast, text: &str, negative: bool) -> R<Ex> {
        let last = text.chars().last().unwrap_or('0');
        let (digits, suffix) = if "fFdDlL".contains(last) {
            (&text[..text.len() - 1], Some(last.to_ascii_lowercase()))
        } else {
            (text, None)
        };
        let floating = digits.contains(['.', 'e', 'E']) || matches!(suffix, Some('f' | 'd'));
        let sign = if negative { "-" } else { "" };
        if floating {
            if suffix == Some('l') {
                return self.invalid(ast, "a malformed long literal");
            }
            let nonzero = digits
                .split(['e', 'E'])
                .next()
                .is_some_and(|m| m.chars().any(|c| ('1'..='9').contains(&c)));
            if suffix == Some('f') {
                let v: f32 = digits.parse().map_err(|_| {
                    self.invalid::<()>(ast, "a malformed float literal")
                        .unwrap_err()
                })?;
                if v.is_infinite() || (v == 0.0 && nonzero) {
                    return self.invalid(ast, "floating-point number too large or too small");
                }
                return Ok(ex(format!("({sign}{v:?}f32)"), Float));
            }
            let v: f64 = digits.parse().map_err(|_| {
                self.invalid::<()>(ast, "a malformed double literal")
                    .unwrap_err()
            })?;
            if v.is_infinite() || (v == 0.0 && nonzero) {
                return self.invalid(ast, "floating-point number too large or too small");
            }
            return Ok(ex(format!("({sign}{v:?}f64)"), Double));
        }
        if digits.len() > 1 && digits.starts_with('0') {
            return self.outside(ast, "an octal integer literal");
        }
        let Ok(magnitude) = digits.parse::<u64>() else {
            return self.invalid(ast, "integer number too large");
        };
        let (ty, max) = if suffix == Some('l') {
            (Long, i64::MAX as u64)
        } else {
            (Int, i32::MAX as u64)
        };
        if magnitude > max + u64::from(negative) {
            return self.invalid(ast, "integer number too large");
        }
        let value = if negative {
            (magnitude as i128).wrapping_neg() as i64
        } else {
            magnitude as i64
        };
        let code = match (ty, magnitude > max) {
            (Int, true) => "i32::MIN".to_owned(),
            (Long, true) => "i64::MIN".to_owned(),
            (Int, false) => format!("({value}i32)"),
            _ => format!("({value}i64)"),
        };
        Ok(Ex {
            code,
            ty,
            constant: (ty == Int).then_some(value),
        })
    }

    fn name(&mut self, scope: &Scope<'_>, ast: &Ast, name: &str) -> R<Ex> {
        if let Some(local) = scope.local(name) {
            let code = if local.ty.reference() || matches!(local.ty, OptStr | OptNum) {
                format!("{}.clone()", local.rust)
            } else {
                local.rust.clone()
            };
            return Ok(ex(code, local.ty));
        }
        self.field_read(scope, ast, name)
    }

    fn field_read(&self, scope: &Scope<'_>, ast: &Ast, name: &str) -> R<Ex> {
        let Some(field) = scope.fields.get(name) else {
            return self.invalid(ast, format!("cannot find symbol {name}"));
        };
        if field.is_static {
            return Ok(ex(format!("sf_{name}()"), field.ty));
        }
        if scope.is_static {
            return self.invalid(
                ast,
                format!("non-static variable {name} cannot be referenced from a static context"),
            );
        }
        let clone = if field.ty.reference() { ".clone()" } else { "" };
        Ok(ex(format!("this.f_{name}{clone}"), field.ty))
    }

    fn place(&self, scope: &Scope<'_>, ast: &Ast) -> R<Place> {
        let target = core(ast);
        let (name, this) = match target {
            Ast::g_JavaBodyAST_2e_NameRef(n) => (n.g_name.as_str(), false),
            Ast::g_JavaBodyAST_2e_Postfix(p) => {
                match (core(&p.g_primary), p.g_selectors.as_slice()) {
                    (Ast::g_JavaBodyAST_2e_NameRef(n), []) => (n.g_name.as_str(), false),
                    (Ast::g_JavaBodyAST_2e_ThisRef(_), [Ast::g_JavaBodyAST_2e_Selector(s)])
                        if s.g_arguments.is_none() =>
                    {
                        (s.g_name.as_str(), true)
                    }
                    _ => return self.outside(ast, "this assignment target"),
                }
            }
            _ => return self.outside(ast, "this assignment target"),
        };
        if scope.lambda > 0 {
            return self.outside(ast, "an assignment inside a lambda");
        }
        if !this {
            if let Some(local) = scope.local(name) {
                return Ok(Place {
                    code: local.rust.clone(),
                    ty: local.ty,
                    is_final: local.is_final,
                    name: name.to_owned(),
                });
            }
        }
        let Some(field) = scope.fields.get(name) else {
            return self.invalid(ast, format!("cannot find symbol {name}"));
        };
        if field.is_static || scope.is_static {
            return self.invalid(ast, format!("cannot assign a value to {name} here"));
        }
        Ok(Place {
            code: format!("this.f_{name}"),
            ty: field.ty,
            is_final: field.is_final,
            name: name.to_owned(),
        })
    }

    fn writable(&self, ast: &Ast, place: &Place) -> R<()> {
        if place.is_final {
            return self.invalid(
                ast,
                format!("cannot assign a value to final variable {}", place.name),
            );
        }
        if matches!(place.ty, Context | OptStr | OptNum | OptBool) {
            return self.outside(ast, format!("assigning a {}", place.ty.java()));
        }
        Ok(())
    }

    fn assign(
        &mut self,
        scope: &mut Scope<'_>,
        ast: &Ast,
        target: &Ast,
        op: &str,
        value: &Ast,
    ) -> R<Ex> {
        let place = self.place(scope, target)?;
        self.writable(ast, &place)?;
        let v = self.expr(scope, value)?;
        let new = if op == "=" {
            self.convert(value, v, place.ty, true)?
        } else if op == "+=" && place.ty == Str {
            let current = ex(format!("{}.clone()", place.code), Str);
            self.binary(ast, current, "+", v)?.code
        } else {
            let current = ex(place.code.clone(), place.ty);
            let result = self.binary(ast, current, &op[..1], v)?;
            if !(result.ty.numeric() && place.ty.numeric()) {
                return self.invalid(ast, format!("bad operand types for {op}"));
            }
            cast_code(&result.code, result.ty, place.ty)
        };
        Ok(ex(
            format!(
                "({{ let __new: {} = {new}; {} = __new.clone(); __new }})",
                place.ty.rust(),
                place.code
            ),
            place.ty,
        ))
    }

    fn increment(
        &mut self,
        scope: &Scope<'_>,
        ast: &Ast,
        target: &Ast,
        op: &str,
        post: bool,
    ) -> R<Ex> {
        let place = self.place(scope, target)?;
        self.writable(ast, &place)?;
        if !place.ty.numeric() {
            return self.invalid(
                ast,
                format!("bad operand type {} for {op}", place.ty.java()),
            );
        }
        let one = Ex {
            code: "1i32".into(),
            ty: Int,
            constant: Some(1),
        };
        let old = ex("__old", place.ty);
        let sum = self.binary(ast, old, &op[..1], one)?;
        let new = cast_code(&sum.code, sum.ty, place.ty);
        let t = place.ty.rust();
        let p = &place.code;
        Ok(ex(
            if post {
                format!("({{ let __old: {t} = {p}; {p} = {new}; __old }})")
            } else {
                format!("({{ let __old: {t} = {p}; let __new: {t} = {new}; {p} = __new; __new }})")
            },
            place.ty,
        ))
    }

    fn prefix(&mut self, scope: &mut Scope<'_>, ast: &Ast, op: &str, operand: &Ast) -> R<Ex> {
        match op {
            "++" | "--" => self.increment(scope, ast, operand, op, false),
            "!" => {
                let e = self.expr(scope, operand)?;
                let code = self.convert(operand, e, Boolean, false)?;
                Ok(ex(format!("(!{code})"), Boolean))
            }
            "-" => {
                if let Ast::g_JavaBodyAST_2e_NumberLiteral(n) = core(operand) {
                    return self.number(ast, &n.g_text, true);
                }
                let e = self.expr(scope, operand)?;
                if !e.ty.numeric() {
                    return self
                        .invalid(ast, format!("bad operand type {} for unary -", e.ty.java()));
                }
                let ty = promote(e.ty, Int);
                let value = cast_code(&e.code, e.ty, ty);
                Ok(Ex {
                    code: match ty {
                        Int | Long => format!("({value}).wrapping_neg()"),
                        _ => format!("(-{value})"),
                    },
                    ty,
                    constant: e
                        .constant
                        .map(|v| (v as i32).wrapping_neg() as i64)
                        .filter(|_| ty == Int),
                })
            }
            _ => {
                let e = self.expr(scope, operand)?;
                if !e.ty.numeric() {
                    return self
                        .invalid(ast, format!("bad operand type {} for unary +", e.ty.java()));
                }
                let ty = promote(e.ty, Int);
                Ok(Ex {
                    code: cast_code(&e.code, e.ty, ty),
                    ty,
                    constant: e.constant,
                })
            }
        }
    }

    fn conditional(
        &mut self,
        scope: &mut Scope<'_>,
        ast: &Ast,
        condition: &Ast,
        then: &Ast,
        otherwise: &Ast,
    ) -> R<Ex> {
        let c = self.expr(scope, condition)?;
        let c = self.convert(condition, c, Boolean, false)?;
        let a = self.expr(scope, then)?;
        let b = self.expr(scope, otherwise)?;
        let ty = match (a.ty, b.ty) {
            (x, y) if x == y && x != Null => x,
            (x, y) if x.numeric() && y.numeric() => {
                if matches!(x, Byte | Short | Char) && b.constant.is_some_and(|v| fits(v, x)) {
                    x
                } else if matches!(y, Byte | Short | Char) && a.constant.is_some_and(|v| fits(v, y))
                {
                    y
                } else if (x, y) == (Byte, Short) || (x, y) == (Short, Byte) {
                    Short
                } else {
                    promote(x, y)
                }
            }
            (Str, Null) | (Null, Str) => Str,
            (Number, Null) | (Null, Number) => Number,
            (Object, _) | (_, Object)
                if !matches!(
                    a.ty,
                    Char | Void | Context | OptStr | OptNum | OptBool | Chars
                ) && !matches!(
                    b.ty,
                    Char | Void | Context | OptStr | OptNum | OptBool | Chars
                ) =>
            {
                Object
            }
            _ => {
                return self.invalid(
                    ast,
                    format!(
                        "incompatible types in ?: ({} and {})",
                        a.ty.java(),
                        b.ty.java()
                    ),
                )
            }
        };
        let numeric = ty.numeric();
        let a_code = if numeric {
            cast_code(&a.code, a.ty, ty)
        } else {
            self.convert(then, a, ty, false)?
        };
        let b_code = if numeric {
            cast_code(&b.code, b.ty, ty)
        } else {
            self.convert(otherwise, b, ty, false)?
        };
        Ok(ex(
            format!("(if {c} {{ {a_code} }} else {{ {b_code} }})"),
            ty,
        ))
    }

    fn binary(&mut self, ast: &Ast, l: Ex, op: &str, r: Ex) -> R<Ex> {
        let bad = |t: &Self| {
            t.invalid(
                ast,
                format!(
                    "bad operand types for {op}: {} and {}",
                    l.ty.java(),
                    r.ty.java()
                ),
            )
        };
        match op {
            "&&" | "||" => {
                if l.ty != Boolean || r.ty != Boolean {
                    return bad(self);
                }
                Ok(ex(format!("({} {op} {})", l.code, r.code), Boolean))
            }
            "+" if l.ty == Str || r.ty == Str => {
                let a = self.stringify(ast, &l)?;
                let b = self.stringify(ast, &r)?;
                Ok(ex(format!("j::concat({a}, {b})"), Str))
            }
            "+" | "-" | "*" | "/" | "%" => {
                if !l.ty.numeric() || !r.ty.numeric() {
                    return bad(self);
                }
                let ty = promote(l.ty, r.ty);
                let a = cast_code(&l.code, l.ty, ty);
                let b = cast_code(&r.code, r.ty, ty);
                let constant = match (l.constant, r.constant, ty) {
                    (Some(x), Some(y), Int) => {
                        let (x, y) = (x as i32, y as i32);
                        match op {
                            "+" => Some(x.wrapping_add(y)),
                            "-" => Some(x.wrapping_sub(y)),
                            "*" => Some(x.wrapping_mul(y)),
                            "/" if y != 0 => Some(x.wrapping_div(y)),
                            "%" if y != 0 => Some(x.wrapping_rem(y)),
                            _ => None,
                        }
                        .map(i64::from)
                    }
                    _ => None,
                };
                let code = match (ty, op) {
                    (Int | Long, "+") => format!("{a}.wrapping_add({b})"),
                    (Int | Long, "-") => format!("{a}.wrapping_sub({b})"),
                    (Int | Long, "*") => format!("{a}.wrapping_mul({b})"),
                    (Int | Long, "/") => format!("j::div({a}, {b})?"),
                    (Int | Long, _) => format!("j::rem({a}, {b})?"),
                    _ => format!("({a} {op} {b})"),
                };
                Ok(Ex { code, ty, constant })
            }
            "<" | "<=" | ">" | ">=" => {
                if !l.ty.numeric() || !r.ty.numeric() {
                    return bad(self);
                }
                let ty = promote(l.ty, r.ty);
                Ok(ex(
                    format!(
                        "({} {op} {})",
                        cast_code(&l.code, l.ty, ty),
                        cast_code(&r.code, r.ty, ty)
                    ),
                    Boolean,
                ))
            }
            "==" | "!=" => {
                let code = match (l.ty, r.ty) {
                    (a, b) if a.numeric() && b.numeric() => {
                        let ty = promote(a, b);
                        format!(
                            "({} {op} {})",
                            cast_code(&l.code, a, ty),
                            cast_code(&r.code, b, ty)
                        )
                    }
                    (Boolean, Boolean) => format!("({} {op} {})", l.code, r.code),
                    (Null, Null) => (op == "==").to_string(),
                    (Null, t) | (t, Null) if t.reference() => {
                        let value = if l.ty == Null { &r.code } else { &l.code };
                        let is_null = if t == Str {
                            format!("({value}).is_none()")
                        } else {
                            format!("(({value}) == Value::Null)")
                        };
                        if op == "==" {
                            is_null
                        } else {
                            format!("(!{is_null})")
                        }
                    }
                    (a, b) if a.reference() && b.reference() => {
                        return self
                            .outside(ast, "comparing two references with == or != (use equals)")
                    }
                    _ => return bad(self),
                };
                Ok(ex(code, Boolean))
            }
            _ => self.outside(ast, format!("the operator {op}")),
        }
    }

    /// String conversion (JLS 5.1.11) of an operand of string `+`.
    fn stringify(&self, ast: &Ast, e: &Ex) -> R<String> {
        let c = &e.code;
        Ok(match e.ty {
            Str => format!("j::string_of_string(&{c})"),
            Float => format!("j::string_of_float({c})"),
            Double => format!("j::string_of_double({c})"),
            Char => format!("j::string_of_char({c})"),
            Boolean | Byte | Short | Int | Long => format!("({c}).to_string()"),
            Object | Number => format!("j::string_of_object(&{c})"),
            Null => "String::from(\"null\")".to_owned(),
            t => return self.outside(ast, format!("string conversion of {}", t.java())),
        })
    }

    /// Assignment (`assignment` true: JLS 5.2, with constant narrowing) or invocation (5.3)
    /// conversion.
    fn convert(&self, ast: &Ast, e: Ex, to: Ty, assignment: bool) -> R<String> {
        let from = e.ty;
        if from == to {
            return Ok(e.code);
        }
        if from.numeric() && to.numeric() {
            if widens(from, to)
                || (assignment
                    && matches!(from, Byte | Short | Char | Int)
                    && e.constant.is_some_and(|v| fits(v, to)))
            {
                return Ok(cast_code(&e.code, from, to));
            }
            return self.invalid(
                ast,
                format!(
                    "incompatible types: possible lossy conversion from {} to {}",
                    from.java(),
                    to.java()
                ),
            );
        }
        let c = e.code;
        Ok(match (from, to) {
            (Null, Str) => "None".to_owned(),
            (Null, Object | Number) => "Value::Null".to_owned(),
            (Str, Object) => format!("j::object_of_string({c})"),
            (Number, Object) => c,
            (Boolean, Object) => format!("Value::Boolean({c})"),
            (Byte, Object) => format!("Value::Byte({c})"),
            (Short, Object) => format!("Value::Short({c})"),
            (Int, Object) => format!("Value::Int({c})"),
            (Long, Object) => format!("Value::Long({c})"),
            (Float, Object) => format!("Value::Number({c})"),
            (Double, Object) => format!("Value::Double({c})"),
            (Char, Object) => return self.outside(ast, "boxing a char"),
            _ => {
                return self.invalid(
                    ast,
                    format!(
                        "incompatible types: {} cannot be converted to {}",
                        from.java(),
                        to.java()
                    ),
                )
            }
        })
    }

    // ---- member access and calls ----

    fn postfix(
        &mut self,
        scope: &mut Scope<'_>,
        ast: &Ast,
        p: &jb::ast::g_JavaBodyAST_2e_Postfix,
    ) -> R<Ex> {
        if let Some(suffix) = &p.g_suffix {
            return self.increment(scope, ast, ast, suffix, true);
        }
        let selectors: Vec<&jb::ast::g_JavaBodyAST_2e_Selector> = p
            .g_selectors
            .iter()
            .filter_map(|s| match s {
                Ast::g_JavaBodyAST_2e_Selector(s) => Some(s),
                _ => None,
            })
            .collect();
        let primary = core(&p.g_primary);
        let (mut current, rest) = match (primary, selectors.split_first()) {
            (Ast::g_JavaBodyAST_2e_ThisRef(_), Some((s, rest))) if s.g_arguments.is_none() => {
                (self.field_read(scope, ast, &s.g_name)?, rest)
            }
            (Ast::g_JavaBodyAST_2e_NameRef(n), Some((s, rest)))
                if scope.local(&n.g_name).is_none() && !scope.fields.contains_key(&n.g_name) =>
            {
                let class = compact(&n.g_name);
                match (class.as_str(), &s.g_arguments) {
                    ("String" | "java.lang.String", Some(args)) if s.g_name == "valueOf" => {
                        let [value] = arguments(args) else {
                            return self.outside(ast, "this String.valueOf");
                        };
                        let e = self.expr(scope, value)?;
                        if e.ty == Null {
                            return self.outside(value, "String.valueOf(null)");
                        }
                        (
                            ex(format!("Some({})", self.stringify(value, &e)?), Str),
                            rest,
                        )
                    }
                    (c, None) if c == self.class_name => {
                        let f = self.field_read(scope, ast, &s.g_name)?;
                        if !f.code.starts_with("sf_") {
                            return self.invalid(ast, format!("non-static variable {} cannot be referenced from a static context", s.g_name));
                        }
                        (f, rest)
                    }
                    _ => return self.outside(ast, format!("the member {}.{}", n.g_name, s.g_name)),
                }
            }
            (_, _) => (self.expr(scope, &p.g_primary)?, selectors.as_slice()),
        };
        for s in rest {
            let Some(args) = &s.g_arguments else {
                return self.outside(ast, format!("the field access .{}", s.g_name));
            };
            current = self.call(scope, ast, current, &s.g_name, arguments(args))?;
            current.code = self.mark(ast, current.code);
        }
        Ok(current)
    }

    fn call(
        &mut self,
        scope: &mut Scope<'_>,
        ast: &Ast,
        receiver: Ex,
        name: &str,
        args: &[Ast],
    ) -> R<Ex> {
        let r = receiver.code.clone();
        let arg = |t: &mut Self, scope: &mut Scope<'_>, i: usize, to: Ty| -> R<String> {
            let e = t.expr(scope, &args[i])?;
            t.convert(&args[i], e, to, false)
        };
        let unsupported = |t: &Self| {
            t.outside(
                ast,
                format!(
                    "the method {}.{name} with {} argument(s)",
                    receiver.ty.java(),
                    args.len()
                ),
            )
        };
        let e = match (receiver.ty, name, args.len()) {
            (Str, "isEmpty", 0) => ex(format!("j::string_is_empty(&{r})?"), Boolean),
            (Str, "length", 0) => ex(format!("j::string_length(&{r})?"), Int),
            (Str, "charAt", 1) => {
                let i = arg(self, scope, 0, Int)?;
                ex(format!("j::string_char_at(&{r}, {i})?"), Char)
            }
            (Str, "equals", 1) => {
                let e = self.expr(scope, &args[0])?;
                if !matches!(e.ty, Str | Null) {
                    return self.outside(ast, format!("String.equals of a {}", e.ty.java()));
                }
                let o = self.convert(&args[0], e, Str, false)?;
                ex(format!("j::string_equals(&{r}, &{o})?"), Boolean)
            }
            (Str, "toString", 0) => ex(format!("j::string_to_string(&{r})?"), Str),
            (Str, "chars", 0) => ex(format!("j::string_chars(&{r})?"), Chars),
            (Chars, "allMatch" | "anyMatch" | "noneMatch", 1) => {
                let function = match name {
                    "allMatch" => "all_match",
                    "anyMatch" => "any_match",
                    _ => "none_match",
                };
                let lambda = self.lambda(scope, &args[0])?;
                ex(format!("j::{function}({r}, {lambda})?"), Boolean)
            }
            (Context, "getString", 1) => {
                let n = arg(self, scope, 0, Str)?;
                ex(format!("j::context_string({r}, &{n})"), OptStr)
            }
            (Context, "getNumber", 1) => {
                let n = arg(self, scope, 0, Str)?;
                ex(format!("j::context_number({r}, &{n})"), OptNum)
            }
            (Context, "getBoolean", 1) => {
                let n = arg(self, scope, 0, Str)?;
                ex(format!("j::context_boolean({r}, &{n})"), OptBool)
            }
            (OptStr | OptNum | OptBool, "isPresent", 0) => ex(format!("({r}).is_some()"), Boolean),
            (OptStr | OptNum | OptBool, "isEmpty", 0) => ex(format!("({r}).is_none()"), Boolean),
            (OptStr, "get", 0) => ex(format!("Some(j::optional_get({r})?)"), Str),
            (OptNum, "get", 0) => ex(format!("j::optional_get({r})?"), Number),
            (OptBool, "get", 0) => ex(format!("j::optional_get({r})?"), Boolean),
            (OptStr, "orElse", 1) => {
                let o = arg(self, scope, 0, Str)?;
                ex(format!("({r}).or({o})"), Str)
            }
            (OptNum, "orElse", 1) => {
                let e = self.expr(scope, &args[0])?;
                if e.ty != Null {
                    return self.outside(ast, "Optional<Number>.orElse of a value other than null");
                }
                ex(format!("({r}).unwrap_or(Value::Null)"), Number)
            }
            (OptBool, "orElse", 1) => {
                let e = self.expr(scope, &args[0])?;
                if e.ty != Boolean {
                    return self.outside(
                        ast,
                        format!("Optional<Boolean>.orElse of a {}", e.ty.java()),
                    );
                }
                ex(format!("({r}).unwrap_or({})", e.code), Boolean)
            }
            (Number, "floatValue", 0) => ex(format!("j::number_float(&{r})?"), Float),
            (Number, "doubleValue", 0) => ex(format!("j::number_double(&{r})?"), Double),
            (Number, "longValue", 0) => ex(format!("j::number_long(&{r})?"), Long),
            (Number, "intValue", 0) => ex(format!("j::number_int(&{r})?"), Int),
            (Number, "shortValue", 0) => ex(format!("j::number_short(&{r})?"), Short),
            (Number, "byteValue", 0) => ex(format!("j::number_byte(&{r})?"), Byte),
            (Number | Object, "toString", 0) => ex(format!("j::object_to_string(&{r})?"), Str),
            (Null, _, _) => return self.invalid(ast, "a member of null"),
            _ => return unsupported(self),
        };
        Ok(e)
    }

    /// `c -> <boolean expression>` over the `int` UTF-16 units of `chars()`.
    fn lambda(&mut self, scope: &mut Scope<'_>, ast: &Ast) -> R<String> {
        let Ast::g_JavaBodyAST_2e_Lambda(l) = ast else {
            return self.outside(ast, "an argument other than a lambda `c -> ...`");
        };
        if !ident_ok(&l.g_parameter) {
            return self.outside(ast, "a name with `$`");
        }
        if scope.local(&l.g_parameter).is_some() {
            return self.invalid(
                ast,
                format!("variable {} is already defined", l.g_parameter),
            );
        }
        let rust = format!("l_{}", l.g_parameter);
        scope.locals.push(vec![(
            l.g_parameter.clone(),
            Local {
                ty: Int,
                rust: rust.clone(),
                is_final: false,
            },
        )]);
        scope.lambda += 1;
        let body = self.expr(scope, &l.g_body);
        scope.lambda -= 1;
        scope.locals.pop();
        let body = body?;
        let body = self.convert(&l.g_body, body, Boolean, false)?;
        Ok(self.mark(
            ast,
            format!("|{rust}: i32| -> Result<bool, ExternalError> {{ Ok({body}) }}"),
        ))
    }
}

// ---------------------------------------------------------------- helpers

/// The node an expression wrapper stands for: a conditional without `?`, a binary chain without
/// operators and a postfix without selectors are their single operand.
fn core(ast: &Ast) -> &Ast {
    match ast {
        Ast::g_JavaBodyAST_2e_Conditional(c) if c.g_then.is_none() => core(&c.g_condition),
        Ast::g_JavaBodyAST_2e_BinaryExpr(b) if b.g_op.is_empty() => match &b.g_left {
            Some(left) => core(left),
            None => ast,
        },
        Ast::g_JavaBodyAST_2e_Postfix(p) if p.g_selectors.is_empty() && p.g_suffix.is_none() => {
            core(&p.g_primary)
        }
        other => other,
    }
}

fn is_literal(ast: &Ast) -> bool {
    match ast {
        Ast::g_JavaBodyAST_2e_NumberLiteral(_)
        | Ast::g_JavaBodyAST_2e_BooleanLiteral(_)
        | Ast::g_JavaBodyAST_2e_NullLiteral(_)
        | Ast::g_JavaBodyAST_2e_CharLiteral(_)
        | Ast::g_JavaBodyAST_2e_StringLiteral(_)
        | Ast::g_JavaBodyAST_2e_TextBlockLiteral(_) => true,
        Ast::g_JavaBodyAST_2e_PrefixExpression(p) => {
            matches!(p.g_op.as_str(), "-" | "+")
                && matches!(core(&p.g_operand), Ast::g_JavaBodyAST_2e_NumberLiteral(_))
        }
        _ => false,
    }
}

fn arguments(ast: &Ast) -> &[Ast] {
    match ast {
        Ast::g_JavaBodyAST_2e_Arguments(a) => &a.g_values,
        _ => &[],
    }
}

/// A qualified name as written without the whitespace or comments around its dots.
fn compact(name: &str) -> String {
    name.split('.').map(str::trim).collect::<Vec<_>>().join(".")
}

/// A Rust string literal of `text`, ASCII only (so no translator mark can occur in it).
fn rust_str(text: &str) -> String {
    let mut out = String::from("\"");
    for c in text.chars() {
        match c {
            '"' => out.push_str("\\\""),
            '\\' => out.push_str("\\\\"),
            ' '..='~' => out.push(c),
            '\n' => out.push_str("\\n"),
            c => out.push_str(&format!("\\u{{{:x}}}", c as u32)),
        }
    }
    out.push('"');
    out
}

/// The UTF-16 units of a literal's text after Java's escape sequences (JLS 3.10.7);
/// `text_block` also accepts `\<line terminator>`.
fn unescape(text: &str, text_block: bool) -> Result<Vec<u16>, String> {
    let mut out = vec![];
    let mut chars = text.chars().peekable();
    while let Some(c) = chars.next() {
        if c != '\\' {
            let mut buffer = [0u16; 2];
            out.extend_from_slice(c.encode_utf16(&mut buffer));
            continue;
        }
        let Some(e) = chars.next() else {
            return Err("an unfinished escape sequence".into());
        };
        match e {
            'b' => out.push(8),
            't' => out.push(9),
            'n' => out.push(10),
            'f' => out.push(12),
            'r' => out.push(13),
            's' => out.push(32),
            '"' => out.push(34),
            '\'' => out.push(39),
            '\\' => out.push(92),
            '\n' if text_block => {}
            '0'..='7' => {
                let mut value = e.to_digit(8).unwrap_or(0);
                let max_digits = if e <= '3' { 2 } else { 1 };
                for _ in 0..max_digits {
                    match chars.peek().and_then(|c| c.to_digit(8)) {
                        Some(d) => {
                            value = value * 8 + d;
                            chars.next();
                        }
                        None => break,
                    }
                }
                out.push(value as u16);
            }
            'u' => {
                while chars.peek() == Some(&'u') {
                    chars.next();
                }
                let hex: String = chars.by_ref().take(4).collect();
                match (hex.len(), u16::from_str_radix(&hex, 16)) {
                    (4, Ok(v)) => out.push(v),
                    _ => return Err("an illegal unicode escape".into()),
                }
            }
            _ => return Err(format!("an illegal escape character \\{e}")),
        }
    }
    Ok(out)
}

/// A text block's value (JLS 3.10.6): line terminators normalized, incidental indentation and
/// trailing spaces stripped (`String.stripIndent`), then escapes interpreted.
fn text_block(literal: &str) -> Result<Vec<u16>, String> {
    let inner = literal
        .strip_prefix("\"\"\"")
        .and_then(|t| t.strip_suffix("\"\"\""))
        .ok_or("a malformed text block")?;
    let inner = inner.replace("\r\n", "\n").replace('\r', "\n");
    let content = inner
        .split_once('\n')
        .map(|(_, c)| c)
        .ok_or("a malformed text block")?;
    let lines: Vec<&str> = content.split('\n').collect();
    let blank = |l: &str| l.chars().all(java_whitespace);
    let indent = |l: &str| l.chars().take_while(|c| java_whitespace(*c)).count();
    let last = lines.len() - 1;
    let minimum = lines
        .iter()
        .enumerate()
        .filter(|(i, l)| *i == last || !blank(l))
        .map(|(_, l)| indent(l))
        .min()
        .unwrap_or(0);
    let stripped: Vec<String> = lines
        .iter()
        .map(|l| {
            if blank(l) {
                String::new()
            } else {
                l.chars()
                    .skip(minimum)
                    .collect::<String>()
                    .trim_end_matches(java_whitespace)
                    .to_owned()
            }
        })
        .collect();
    unescape(&stripped.join("\n"), true)
}

fn java_whitespace(c: char) -> bool {
    matches!(c, ' ' | '\t' | '\u{b}' | '\u{c}' | '\u{1c}'..='\u{1f}')
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn text_blocks_strip_incidental_indentation() {
        let units = text_block("\"\"\"\n    a\n      b  \n    \"\"\"").unwrap();
        assert_eq!(String::from_utf16(&units).unwrap(), "a\n  b\n");
        let units = text_block("\"\"\"\n  x\\\n  y\"\"\"").unwrap();
        assert_eq!(String::from_utf16(&units).unwrap(), "xy");
    }

    #[test]
    fn escapes_follow_java() {
        assert_eq!(
            unescape(r"\101\0\uu0041\s", false).unwrap(),
            vec![65, 0, 65, 32]
        );
        assert!(unescape(r"\q", false).is_err());
    }
}
