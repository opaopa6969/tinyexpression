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
            Ast::g_JavaBodyAST_2e_CompilationUnit(node) => self.eval_g_JavaBodyAST_2e_CompilationUnit(node)?,
            Ast::g_JavaBodyAST_2e_ImportDeclaration(node) => self.eval_g_JavaBodyAST_2e_ImportDeclaration(node)?,
            Ast::g_JavaBodyAST_2e_ClassDeclaration(node) => self.eval_g_JavaBodyAST_2e_ClassDeclaration(node)?,
            Ast::g_JavaBodyAST_2e_MethodDeclaration(node) => self.eval_g_JavaBodyAST_2e_MethodDeclaration(node)?,
            Ast::g_JavaBodyAST_2e_ConstructorDeclaration(node) => self.eval_g_JavaBodyAST_2e_ConstructorDeclaration(node)?,
            Ast::g_JavaBodyAST_2e_FieldDeclaration(node) => self.eval_g_JavaBodyAST_2e_FieldDeclaration(node)?,
            Ast::g_JavaBodyAST_2e_Parameter(node) => self.eval_g_JavaBodyAST_2e_Parameter(node)?,
            Ast::g_JavaBodyAST_2e_TypeRef(node) => self.eval_g_JavaBodyAST_2e_TypeRef(node)?,
            Ast::g_JavaBodyAST_2e_Block(node) => self.eval_g_JavaBodyAST_2e_Block(node)?,
            Ast::g_JavaBodyAST_2e_IfStatement(node) => self.eval_g_JavaBodyAST_2e_IfStatement(node)?,
            Ast::g_JavaBodyAST_2e_ReturnStatement(node) => self.eval_g_JavaBodyAST_2e_ReturnStatement(node)?,
            Ast::g_JavaBodyAST_2e_ThrowStatement(node) => self.eval_g_JavaBodyAST_2e_ThrowStatement(node)?,
            Ast::g_JavaBodyAST_2e_LocalVariable(node) => self.eval_g_JavaBodyAST_2e_LocalVariable(node)?,
            Ast::g_JavaBodyAST_2e_ExpressionStatement(node) => self.eval_g_JavaBodyAST_2e_ExpressionStatement(node)?,
            Ast::g_JavaBodyAST_2e_EmptyStatement(node) => self.eval_g_JavaBodyAST_2e_EmptyStatement(node)?,
            Ast::g_JavaBodyAST_2e_Lambda(node) => self.eval_g_JavaBodyAST_2e_Lambda(node)?,
            Ast::g_JavaBodyAST_2e_Assignment(node) => self.eval_g_JavaBodyAST_2e_Assignment(node)?,
            Ast::g_JavaBodyAST_2e_Conditional(node) => self.eval_g_JavaBodyAST_2e_Conditional(node)?,
            Ast::g_JavaBodyAST_2e_BinaryExpr(node) => self.eval_g_JavaBodyAST_2e_BinaryExpr(node)?,
            Ast::g_JavaBodyAST_2e_PrefixExpression(node) => self.eval_g_JavaBodyAST_2e_PrefixExpression(node)?,
            Ast::g_JavaBodyAST_2e_Cast(node) => self.eval_g_JavaBodyAST_2e_Cast(node)?,
            Ast::g_JavaBodyAST_2e_Postfix(node) => self.eval_g_JavaBodyAST_2e_Postfix(node)?,
            Ast::g_JavaBodyAST_2e_Selector(node) => self.eval_g_JavaBodyAST_2e_Selector(node)?,
            Ast::g_JavaBodyAST_2e_Arguments(node) => self.eval_g_JavaBodyAST_2e_Arguments(node)?,
            Ast::g_JavaBodyAST_2e_Parenthesized(node) => self.eval_g_JavaBodyAST_2e_Parenthesized(node)?,
            Ast::g_JavaBodyAST_2e_ThisRef(node) => self.eval_g_JavaBodyAST_2e_ThisRef(node)?,
            Ast::g_JavaBodyAST_2e_NewObject(node) => self.eval_g_JavaBodyAST_2e_NewObject(node)?,
            Ast::g_JavaBodyAST_2e_Call(node) => self.eval_g_JavaBodyAST_2e_Call(node)?,
            Ast::g_JavaBodyAST_2e_NameRef(node) => self.eval_g_JavaBodyAST_2e_NameRef(node)?,
            Ast::g_JavaBodyAST_2e_TextBlockLiteral(node) => self.eval_g_JavaBodyAST_2e_TextBlockLiteral(node)?,
            Ast::g_JavaBodyAST_2e_StringLiteral(node) => self.eval_g_JavaBodyAST_2e_StringLiteral(node)?,
            Ast::g_JavaBodyAST_2e_CharLiteral(node) => self.eval_g_JavaBodyAST_2e_CharLiteral(node)?,
            Ast::g_JavaBodyAST_2e_NumberLiteral(node) => self.eval_g_JavaBodyAST_2e_NumberLiteral(node)?,
            Ast::g_JavaBodyAST_2e_BooleanLiteral(node) => self.eval_g_JavaBodyAST_2e_BooleanLiteral(node)?,
            Ast::g_JavaBodyAST_2e_NullLiteral(node) => self.eval_g_JavaBodyAST_2e_NullLiteral(node)?,
        };
        self.on_exit(node, &value);
        Ok(value)
    }
fn eval_g_JavaBodyAST_2e_CompilationUnit(&mut self,node:&g_JavaBodyAST_2e_CompilationUnit)->EvalResult;
fn eval_g_JavaBodyAST_2e_ImportDeclaration(&mut self,node:&g_JavaBodyAST_2e_ImportDeclaration)->EvalResult;
fn eval_g_JavaBodyAST_2e_ClassDeclaration(&mut self,node:&g_JavaBodyAST_2e_ClassDeclaration)->EvalResult;
fn eval_g_JavaBodyAST_2e_MethodDeclaration(&mut self,node:&g_JavaBodyAST_2e_MethodDeclaration)->EvalResult;
fn eval_g_JavaBodyAST_2e_ConstructorDeclaration(&mut self,node:&g_JavaBodyAST_2e_ConstructorDeclaration)->EvalResult;
fn eval_g_JavaBodyAST_2e_FieldDeclaration(&mut self,node:&g_JavaBodyAST_2e_FieldDeclaration)->EvalResult;
fn eval_g_JavaBodyAST_2e_Parameter(&mut self,node:&g_JavaBodyAST_2e_Parameter)->EvalResult;
fn eval_g_JavaBodyAST_2e_TypeRef(&mut self,node:&g_JavaBodyAST_2e_TypeRef)->EvalResult;
fn eval_g_JavaBodyAST_2e_Block(&mut self,node:&g_JavaBodyAST_2e_Block)->EvalResult;
fn eval_g_JavaBodyAST_2e_IfStatement(&mut self,node:&g_JavaBodyAST_2e_IfStatement)->EvalResult;
fn eval_g_JavaBodyAST_2e_ReturnStatement(&mut self,node:&g_JavaBodyAST_2e_ReturnStatement)->EvalResult;
fn eval_g_JavaBodyAST_2e_ThrowStatement(&mut self,node:&g_JavaBodyAST_2e_ThrowStatement)->EvalResult;
fn eval_g_JavaBodyAST_2e_LocalVariable(&mut self,node:&g_JavaBodyAST_2e_LocalVariable)->EvalResult;
fn eval_g_JavaBodyAST_2e_ExpressionStatement(&mut self,node:&g_JavaBodyAST_2e_ExpressionStatement)->EvalResult;
fn eval_g_JavaBodyAST_2e_EmptyStatement(&mut self,node:&g_JavaBodyAST_2e_EmptyStatement)->EvalResult;
fn eval_g_JavaBodyAST_2e_Lambda(&mut self,node:&g_JavaBodyAST_2e_Lambda)->EvalResult;
fn eval_g_JavaBodyAST_2e_Assignment(&mut self,node:&g_JavaBodyAST_2e_Assignment)->EvalResult;
fn eval_g_JavaBodyAST_2e_Conditional(&mut self,node:&g_JavaBodyAST_2e_Conditional)->EvalResult;
fn eval_g_JavaBodyAST_2e_BinaryExpr(&mut self,node:&g_JavaBodyAST_2e_BinaryExpr)->EvalResult;
fn eval_g_JavaBodyAST_2e_PrefixExpression(&mut self,node:&g_JavaBodyAST_2e_PrefixExpression)->EvalResult;
fn eval_g_JavaBodyAST_2e_Cast(&mut self,node:&g_JavaBodyAST_2e_Cast)->EvalResult;
fn eval_g_JavaBodyAST_2e_Postfix(&mut self,node:&g_JavaBodyAST_2e_Postfix)->EvalResult;
fn eval_g_JavaBodyAST_2e_Selector(&mut self,node:&g_JavaBodyAST_2e_Selector)->EvalResult;
fn eval_g_JavaBodyAST_2e_Arguments(&mut self,node:&g_JavaBodyAST_2e_Arguments)->EvalResult;
fn eval_g_JavaBodyAST_2e_Parenthesized(&mut self,node:&g_JavaBodyAST_2e_Parenthesized)->EvalResult;
fn eval_g_JavaBodyAST_2e_ThisRef(&mut self,node:&g_JavaBodyAST_2e_ThisRef)->EvalResult;
fn eval_g_JavaBodyAST_2e_NewObject(&mut self,node:&g_JavaBodyAST_2e_NewObject)->EvalResult;
fn eval_g_JavaBodyAST_2e_Call(&mut self,node:&g_JavaBodyAST_2e_Call)->EvalResult;
fn eval_g_JavaBodyAST_2e_NameRef(&mut self,node:&g_JavaBodyAST_2e_NameRef)->EvalResult;
fn eval_g_JavaBodyAST_2e_TextBlockLiteral(&mut self,node:&g_JavaBodyAST_2e_TextBlockLiteral)->EvalResult;
fn eval_g_JavaBodyAST_2e_StringLiteral(&mut self,node:&g_JavaBodyAST_2e_StringLiteral)->EvalResult;
fn eval_g_JavaBodyAST_2e_CharLiteral(&mut self,node:&g_JavaBodyAST_2e_CharLiteral)->EvalResult;
fn eval_g_JavaBodyAST_2e_NumberLiteral(&mut self,node:&g_JavaBodyAST_2e_NumberLiteral)->EvalResult;
fn eval_g_JavaBodyAST_2e_BooleanLiteral(&mut self,node:&g_JavaBodyAST_2e_BooleanLiteral)->EvalResult;
fn eval_g_JavaBodyAST_2e_NullLiteral(&mut self,node:&g_JavaBodyAST_2e_NullLiteral)->EvalResult;
}
/// Automatic kinds work without overrides; semantic callbacks report a missing implementation.
pub struct DefaultEvaluator;
impl Evaluator for DefaultEvaluator {
fn eval_g_JavaBodyAST_2e_Arguments(&mut self,node:&g_JavaBodyAST_2e_Arguments)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_Arguments".into()))}
fn eval_g_JavaBodyAST_2e_Assignment(&mut self,node:&g_JavaBodyAST_2e_Assignment)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_Assignment".into()))}
fn eval_g_JavaBodyAST_2e_BinaryExpr(&mut self,node:&g_JavaBodyAST_2e_BinaryExpr)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_BinaryExpr".into()))}
fn eval_g_JavaBodyAST_2e_Block(&mut self,node:&g_JavaBodyAST_2e_Block)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_Block".into()))}
fn eval_g_JavaBodyAST_2e_BooleanLiteral(&mut self,node:&g_JavaBodyAST_2e_BooleanLiteral)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_BooleanLiteral".into()))}
fn eval_g_JavaBodyAST_2e_Call(&mut self,node:&g_JavaBodyAST_2e_Call)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_Call".into()))}
fn eval_g_JavaBodyAST_2e_Cast(&mut self,node:&g_JavaBodyAST_2e_Cast)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_Cast".into()))}
fn eval_g_JavaBodyAST_2e_CharLiteral(&mut self,node:&g_JavaBodyAST_2e_CharLiteral)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_CharLiteral".into()))}
fn eval_g_JavaBodyAST_2e_ClassDeclaration(&mut self,node:&g_JavaBodyAST_2e_ClassDeclaration)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_ClassDeclaration".into()))}
fn eval_g_JavaBodyAST_2e_CompilationUnit(&mut self,node:&g_JavaBodyAST_2e_CompilationUnit)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_CompilationUnit".into()))}
fn eval_g_JavaBodyAST_2e_Conditional(&mut self,node:&g_JavaBodyAST_2e_Conditional)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_Conditional".into()))}
fn eval_g_JavaBodyAST_2e_ConstructorDeclaration(&mut self,node:&g_JavaBodyAST_2e_ConstructorDeclaration)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_ConstructorDeclaration".into()))}
fn eval_g_JavaBodyAST_2e_EmptyStatement(&mut self,node:&g_JavaBodyAST_2e_EmptyStatement)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_EmptyStatement".into()))}
fn eval_g_JavaBodyAST_2e_ExpressionStatement(&mut self,node:&g_JavaBodyAST_2e_ExpressionStatement)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_ExpressionStatement".into()))}
fn eval_g_JavaBodyAST_2e_FieldDeclaration(&mut self,node:&g_JavaBodyAST_2e_FieldDeclaration)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_FieldDeclaration".into()))}
fn eval_g_JavaBodyAST_2e_IfStatement(&mut self,node:&g_JavaBodyAST_2e_IfStatement)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_IfStatement".into()))}
fn eval_g_JavaBodyAST_2e_ImportDeclaration(&mut self,node:&g_JavaBodyAST_2e_ImportDeclaration)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_ImportDeclaration".into()))}
fn eval_g_JavaBodyAST_2e_Lambda(&mut self,node:&g_JavaBodyAST_2e_Lambda)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_Lambda".into()))}
fn eval_g_JavaBodyAST_2e_LocalVariable(&mut self,node:&g_JavaBodyAST_2e_LocalVariable)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_LocalVariable".into()))}
fn eval_g_JavaBodyAST_2e_MethodDeclaration(&mut self,node:&g_JavaBodyAST_2e_MethodDeclaration)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_MethodDeclaration".into()))}
fn eval_g_JavaBodyAST_2e_NameRef(&mut self,node:&g_JavaBodyAST_2e_NameRef)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_NameRef".into()))}
fn eval_g_JavaBodyAST_2e_NewObject(&mut self,node:&g_JavaBodyAST_2e_NewObject)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_NewObject".into()))}
fn eval_g_JavaBodyAST_2e_NullLiteral(&mut self,node:&g_JavaBodyAST_2e_NullLiteral)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_NullLiteral".into()))}
fn eval_g_JavaBodyAST_2e_NumberLiteral(&mut self,node:&g_JavaBodyAST_2e_NumberLiteral)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_NumberLiteral".into()))}
fn eval_g_JavaBodyAST_2e_Parameter(&mut self,node:&g_JavaBodyAST_2e_Parameter)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_Parameter".into()))}
fn eval_g_JavaBodyAST_2e_Parenthesized(&mut self,node:&g_JavaBodyAST_2e_Parenthesized)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_Parenthesized".into()))}
fn eval_g_JavaBodyAST_2e_Postfix(&mut self,node:&g_JavaBodyAST_2e_Postfix)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_Postfix".into()))}
fn eval_g_JavaBodyAST_2e_PrefixExpression(&mut self,node:&g_JavaBodyAST_2e_PrefixExpression)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_PrefixExpression".into()))}
fn eval_g_JavaBodyAST_2e_ReturnStatement(&mut self,node:&g_JavaBodyAST_2e_ReturnStatement)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_ReturnStatement".into()))}
fn eval_g_JavaBodyAST_2e_Selector(&mut self,node:&g_JavaBodyAST_2e_Selector)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_Selector".into()))}
fn eval_g_JavaBodyAST_2e_StringLiteral(&mut self,node:&g_JavaBodyAST_2e_StringLiteral)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_StringLiteral".into()))}
fn eval_g_JavaBodyAST_2e_TextBlockLiteral(&mut self,node:&g_JavaBodyAST_2e_TextBlockLiteral)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_TextBlockLiteral".into()))}
fn eval_g_JavaBodyAST_2e_ThisRef(&mut self,node:&g_JavaBodyAST_2e_ThisRef)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_ThisRef".into()))}
fn eval_g_JavaBodyAST_2e_ThrowStatement(&mut self,node:&g_JavaBodyAST_2e_ThrowStatement)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_ThrowStatement".into()))}
fn eval_g_JavaBodyAST_2e_TypeRef(&mut self,node:&g_JavaBodyAST_2e_TypeRef)->EvalResult {let _=(node,);Err(EvalError("callback required: eval_g_JavaBodyAST_2e_TypeRef".into()))}
}
pub fn evaluate<E:Evaluator+?Sized>(node:&Ast,evaluator:&mut E)->EvalResult {evaluator.eval(node)}
