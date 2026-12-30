//! Typed evaluator dispatch. Rust numeric captures remain lexemes.
#![allow(non_snake_case,unused_imports)]
use super::ast::*;
#[derive(Clone,Debug,PartialEq)] pub enum Value {Text(String),Number(f64),Bool(bool),Node(Box<Ast>),Null}
#[derive(Clone,Debug,PartialEq,Eq)] pub struct EvalError(pub String);
impl std::fmt::Display for EvalError {fn fmt(&self,f:&mut std::fmt::Formatter<'_>)->std::fmt::Result {self.0.fmt(f)}}
impl std::error::Error for EvalError {}
pub type EvalResult=Result<Value,EvalError>;
pub trait Evaluator {
    /// Called before dispatch, including recursive calls through `eval`.
    fn on_enter(&mut self, _node: &Ast) {}
    /// Called after successful dispatch, with the value that `eval` returns.
    fn on_exit(&mut self, _node: &Ast, _value: &Value) {}
    fn eval(&mut self, node: &Ast) -> EvalResult {
        self.on_enter(node);
        let value = match node {
            Ast::Text(text) => Value::Text(text.clone()),
            Ast::Null => Value::Null,
            Ast::g_TinyExpressionNeutralAST_2e_Formula(node) => self.eval_g_TinyExpressionNeutralAST_2e_Formula(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_CodeBlock(node) => self.eval_g_TinyExpressionNeutralAST_2e_CodeBlock(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Import(node) => self.eval_g_TinyExpressionNeutralAST_2e_Import(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_QualifiedName(node) => self.eval_g_TinyExpressionNeutralAST_2e_QualifiedName(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_TypeRef(node) => self.eval_g_TinyExpressionNeutralAST_2e_TypeRef(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_VariableDeclaration(node) => self.eval_g_TinyExpressionNeutralAST_2e_VariableDeclaration(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_OnlyIfAbsent(node) => self.eval_g_TinyExpressionNeutralAST_2e_OnlyIfAbsent(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Annotation(node) => self.eval_g_TinyExpressionNeutralAST_2e_Annotation(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_AnnotationParameter(node) => self.eval_g_TinyExpressionNeutralAST_2e_AnnotationParameter(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_MethodDeclaration(node) => self.eval_g_TinyExpressionNeutralAST_2e_MethodDeclaration(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_MethodParameters(node) => self.eval_g_TinyExpressionNeutralAST_2e_MethodParameters(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_MethodParameter(node) => self.eval_g_TinyExpressionNeutralAST_2e_MethodParameter(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Or(node) => self.eval_g_TinyExpressionNeutralAST_2e_Or(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_And(node) => self.eval_g_TinyExpressionNeutralAST_2e_And(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Xor(node) => self.eval_g_TinyExpressionNeutralAST_2e_Xor(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Comparison(node) => self.eval_g_TinyExpressionNeutralAST_2e_Comparison(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Membership(node) => self.eval_g_TinyExpressionNeutralAST_2e_Membership(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Additive(node) => self.eval_g_TinyExpressionNeutralAST_2e_Additive(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Multiplicative(node) => self.eval_g_TinyExpressionNeutralAST_2e_Multiplicative(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Postfix(node) => self.eval_g_TinyExpressionNeutralAST_2e_Postfix(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Slice(node) => self.eval_g_TinyExpressionNeutralAST_2e_Slice(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_MemberCall(node) => self.eval_g_TinyExpressionNeutralAST_2e_MemberCall(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Numeral(node) => self.eval_g_TinyExpressionNeutralAST_2e_Numeral(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Text(node) => self.eval_g_TinyExpressionNeutralAST_2e_Text(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Variable(node) => self.eval_g_TinyExpressionNeutralAST_2e_Variable(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Cast(node) => self.eval_g_TinyExpressionNeutralAST_2e_Cast(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Paren(node) => self.eval_g_TinyExpressionNeutralAST_2e_Paren(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_If(node) => self.eval_g_TinyExpressionNeutralAST_2e_If(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Match(node) => self.eval_g_TinyExpressionNeutralAST_2e_Match(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Case(node) => self.eval_g_TinyExpressionNeutralAST_2e_Case(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Default(node) => self.eval_g_TinyExpressionNeutralAST_2e_Default(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_CaseValue(node) => self.eval_g_TinyExpressionNeutralAST_2e_CaseValue(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Function(node) => self.eval_g_TinyExpressionNeutralAST_2e_Function(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Name(node) => self.eval_g_TinyExpressionNeutralAST_2e_Name(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_External(node) => self.eval_g_TinyExpressionNeutralAST_2e_External(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Call(node) => self.eval_g_TinyExpressionNeutralAST_2e_Call(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Arguments(node) => self.eval_g_TinyExpressionNeutralAST_2e_Arguments(node)?,
            Ast::g_TinyExpressionNeutralAST_2e_Argument(node) => self.eval_g_TinyExpressionNeutralAST_2e_Argument(node)?,
        };
        self.on_exit(node, &value);
        Ok(value)
    }
fn eval_g_TinyExpressionNeutralAST_2e_Formula(&mut self,node:&g_TinyExpressionNeutralAST_2e_Formula)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_CodeBlock(&mut self,node:&g_TinyExpressionNeutralAST_2e_CodeBlock)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Import(&mut self,node:&g_TinyExpressionNeutralAST_2e_Import)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_QualifiedName(&mut self,node:&g_TinyExpressionNeutralAST_2e_QualifiedName)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_TypeRef(&mut self,node:&g_TinyExpressionNeutralAST_2e_TypeRef)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_VariableDeclaration(&mut self,node:&g_TinyExpressionNeutralAST_2e_VariableDeclaration)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_OnlyIfAbsent(&mut self,node:&g_TinyExpressionNeutralAST_2e_OnlyIfAbsent)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Annotation(&mut self,node:&g_TinyExpressionNeutralAST_2e_Annotation)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_AnnotationParameter(&mut self,node:&g_TinyExpressionNeutralAST_2e_AnnotationParameter)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_MethodDeclaration(&mut self,node:&g_TinyExpressionNeutralAST_2e_MethodDeclaration)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_MethodParameters(&mut self,node:&g_TinyExpressionNeutralAST_2e_MethodParameters)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_MethodParameter(&mut self,node:&g_TinyExpressionNeutralAST_2e_MethodParameter)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Or(&mut self,node:&g_TinyExpressionNeutralAST_2e_Or)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_And(&mut self,node:&g_TinyExpressionNeutralAST_2e_And)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Xor(&mut self,node:&g_TinyExpressionNeutralAST_2e_Xor)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Comparison(&mut self,node:&g_TinyExpressionNeutralAST_2e_Comparison)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Membership(&mut self,node:&g_TinyExpressionNeutralAST_2e_Membership)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Additive(&mut self,node:&g_TinyExpressionNeutralAST_2e_Additive)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Multiplicative(&mut self,node:&g_TinyExpressionNeutralAST_2e_Multiplicative)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Postfix(&mut self,node:&g_TinyExpressionNeutralAST_2e_Postfix)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Slice(&mut self,node:&g_TinyExpressionNeutralAST_2e_Slice)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_MemberCall(&mut self,node:&g_TinyExpressionNeutralAST_2e_MemberCall)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Numeral(&mut self,node:&g_TinyExpressionNeutralAST_2e_Numeral)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Text(&mut self,node:&g_TinyExpressionNeutralAST_2e_Text)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Variable(&mut self,node:&g_TinyExpressionNeutralAST_2e_Variable)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Cast(&mut self,node:&g_TinyExpressionNeutralAST_2e_Cast)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Paren(&mut self,node:&g_TinyExpressionNeutralAST_2e_Paren)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_If(&mut self,node:&g_TinyExpressionNeutralAST_2e_If)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Match(&mut self,node:&g_TinyExpressionNeutralAST_2e_Match)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Case(&mut self,node:&g_TinyExpressionNeutralAST_2e_Case)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Default(&mut self,node:&g_TinyExpressionNeutralAST_2e_Default)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_CaseValue(&mut self,node:&g_TinyExpressionNeutralAST_2e_CaseValue)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Function(&mut self,node:&g_TinyExpressionNeutralAST_2e_Function)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Name(&mut self,node:&g_TinyExpressionNeutralAST_2e_Name)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_External(&mut self,node:&g_TinyExpressionNeutralAST_2e_External)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Call(&mut self,node:&g_TinyExpressionNeutralAST_2e_Call)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Arguments(&mut self,node:&g_TinyExpressionNeutralAST_2e_Arguments)->EvalResult;
fn eval_g_TinyExpressionNeutralAST_2e_Argument(&mut self,node:&g_TinyExpressionNeutralAST_2e_Argument)->EvalResult;
}
/// Automatic kinds work without overrides; semantic callbacks report a missing implementation.
pub struct DefaultEvaluator;
impl Evaluator for DefaultEvaluator {
fn eval_g_TinyExpressionNeutralAST_2e_Additive(&mut self,node:&g_TinyExpressionNeutralAST_2e_Additive)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Additive".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_And(&mut self,node:&g_TinyExpressionNeutralAST_2e_And)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_And".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Annotation(&mut self,node:&g_TinyExpressionNeutralAST_2e_Annotation)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Annotation".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_AnnotationParameter(&mut self,node:&g_TinyExpressionNeutralAST_2e_AnnotationParameter)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_AnnotationParameter".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Argument(&mut self,node:&g_TinyExpressionNeutralAST_2e_Argument)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Argument".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Arguments(&mut self,node:&g_TinyExpressionNeutralAST_2e_Arguments)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Arguments".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Call(&mut self,node:&g_TinyExpressionNeutralAST_2e_Call)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Call".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Case(&mut self,node:&g_TinyExpressionNeutralAST_2e_Case)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Case".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_CaseValue(&mut self,node:&g_TinyExpressionNeutralAST_2e_CaseValue)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_CaseValue".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Cast(&mut self,node:&g_TinyExpressionNeutralAST_2e_Cast)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Cast".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_CodeBlock(&mut self,node:&g_TinyExpressionNeutralAST_2e_CodeBlock)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_CodeBlock".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Comparison(&mut self,node:&g_TinyExpressionNeutralAST_2e_Comparison)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Comparison".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Default(&mut self,node:&g_TinyExpressionNeutralAST_2e_Default)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Default".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_External(&mut self,node:&g_TinyExpressionNeutralAST_2e_External)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_External".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Formula(&mut self,node:&g_TinyExpressionNeutralAST_2e_Formula)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Formula".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Function(&mut self,node:&g_TinyExpressionNeutralAST_2e_Function)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Function".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_If(&mut self,node:&g_TinyExpressionNeutralAST_2e_If)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_If".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Import(&mut self,node:&g_TinyExpressionNeutralAST_2e_Import)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Import".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Match(&mut self,node:&g_TinyExpressionNeutralAST_2e_Match)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Match".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_MemberCall(&mut self,node:&g_TinyExpressionNeutralAST_2e_MemberCall)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_MemberCall".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Membership(&mut self,node:&g_TinyExpressionNeutralAST_2e_Membership)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Membership".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_MethodDeclaration(&mut self,node:&g_TinyExpressionNeutralAST_2e_MethodDeclaration)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_MethodDeclaration".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_MethodParameter(&mut self,node:&g_TinyExpressionNeutralAST_2e_MethodParameter)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_MethodParameter".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_MethodParameters(&mut self,node:&g_TinyExpressionNeutralAST_2e_MethodParameters)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_MethodParameters".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Multiplicative(&mut self,node:&g_TinyExpressionNeutralAST_2e_Multiplicative)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Multiplicative".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Name(&mut self,node:&g_TinyExpressionNeutralAST_2e_Name)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Name".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Numeral(&mut self,node:&g_TinyExpressionNeutralAST_2e_Numeral)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Numeral".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_OnlyIfAbsent(&mut self,node:&g_TinyExpressionNeutralAST_2e_OnlyIfAbsent)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_OnlyIfAbsent".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Or(&mut self,node:&g_TinyExpressionNeutralAST_2e_Or)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Or".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Paren(&mut self,node:&g_TinyExpressionNeutralAST_2e_Paren)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Paren".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Postfix(&mut self,node:&g_TinyExpressionNeutralAST_2e_Postfix)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Postfix".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_QualifiedName(&mut self,node:&g_TinyExpressionNeutralAST_2e_QualifiedName)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_QualifiedName".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Slice(&mut self,node:&g_TinyExpressionNeutralAST_2e_Slice)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Slice".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Text(&mut self,node:&g_TinyExpressionNeutralAST_2e_Text)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Text".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_TypeRef(&mut self,node:&g_TinyExpressionNeutralAST_2e_TypeRef)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_TypeRef".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Variable(&mut self,node:&g_TinyExpressionNeutralAST_2e_Variable)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Variable".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_VariableDeclaration(&mut self,node:&g_TinyExpressionNeutralAST_2e_VariableDeclaration)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_VariableDeclaration".into()))}
fn eval_g_TinyExpressionNeutralAST_2e_Xor(&mut self,node:&g_TinyExpressionNeutralAST_2e_Xor)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_TinyExpressionNeutralAST_2e_Xor".into()))}
}
pub fn evaluate<E:Evaluator+?Sized>(node:&Ast,evaluator:&mut E)->EvalResult {evaluator.eval(node)}
