//! 採用結果だけから構築する AST。数値 capture は字句 String。
#![allow(non_camel_case_types, non_snake_case)]
use super::api::Span;
#[derive(Clone,Debug,PartialEq)]
pub enum Ast { Text(String), Null,
g_JavaBodyAST_2e_CompilationUnit(g_JavaBodyAST_2e_CompilationUnit),
g_JavaBodyAST_2e_ImportDeclaration(g_JavaBodyAST_2e_ImportDeclaration),
g_JavaBodyAST_2e_ClassDeclaration(g_JavaBodyAST_2e_ClassDeclaration),
g_JavaBodyAST_2e_MethodDeclaration(g_JavaBodyAST_2e_MethodDeclaration),
g_JavaBodyAST_2e_ConstructorDeclaration(g_JavaBodyAST_2e_ConstructorDeclaration),
g_JavaBodyAST_2e_FieldDeclaration(g_JavaBodyAST_2e_FieldDeclaration),
g_JavaBodyAST_2e_Parameter(g_JavaBodyAST_2e_Parameter),
g_JavaBodyAST_2e_TypeRef(g_JavaBodyAST_2e_TypeRef),
g_JavaBodyAST_2e_Block(g_JavaBodyAST_2e_Block),
g_JavaBodyAST_2e_IfStatement(g_JavaBodyAST_2e_IfStatement),
g_JavaBodyAST_2e_ReturnStatement(g_JavaBodyAST_2e_ReturnStatement),
g_JavaBodyAST_2e_ThrowStatement(g_JavaBodyAST_2e_ThrowStatement),
g_JavaBodyAST_2e_LocalVariable(g_JavaBodyAST_2e_LocalVariable),
g_JavaBodyAST_2e_ExpressionStatement(g_JavaBodyAST_2e_ExpressionStatement),
g_JavaBodyAST_2e_EmptyStatement(g_JavaBodyAST_2e_EmptyStatement),
g_JavaBodyAST_2e_Lambda(g_JavaBodyAST_2e_Lambda),
g_JavaBodyAST_2e_Assignment(g_JavaBodyAST_2e_Assignment),
g_JavaBodyAST_2e_Conditional(g_JavaBodyAST_2e_Conditional),
g_JavaBodyAST_2e_BinaryExpr(g_JavaBodyAST_2e_BinaryExpr),
g_JavaBodyAST_2e_PrefixExpression(g_JavaBodyAST_2e_PrefixExpression),
g_JavaBodyAST_2e_Cast(g_JavaBodyAST_2e_Cast),
g_JavaBodyAST_2e_Postfix(g_JavaBodyAST_2e_Postfix),
g_JavaBodyAST_2e_Selector(g_JavaBodyAST_2e_Selector),
g_JavaBodyAST_2e_Arguments(g_JavaBodyAST_2e_Arguments),
g_JavaBodyAST_2e_Parenthesized(g_JavaBodyAST_2e_Parenthesized),
g_JavaBodyAST_2e_ThisRef(g_JavaBodyAST_2e_ThisRef),
g_JavaBodyAST_2e_NewObject(g_JavaBodyAST_2e_NewObject),
g_JavaBodyAST_2e_Call(g_JavaBodyAST_2e_Call),
g_JavaBodyAST_2e_NameRef(g_JavaBodyAST_2e_NameRef),
g_JavaBodyAST_2e_TextBlockLiteral(g_JavaBodyAST_2e_TextBlockLiteral),
g_JavaBodyAST_2e_StringLiteral(g_JavaBodyAST_2e_StringLiteral),
g_JavaBodyAST_2e_CharLiteral(g_JavaBodyAST_2e_CharLiteral),
g_JavaBodyAST_2e_NumberLiteral(g_JavaBodyAST_2e_NumberLiteral),
g_JavaBodyAST_2e_BooleanLiteral(g_JavaBodyAST_2e_BooleanLiteral),
g_JavaBodyAST_2e_NullLiteral(g_JavaBodyAST_2e_NullLiteral),
}
pub type g_JavaBodyAST = Ast;
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_CompilationUnit { pub span:Span, pub node_id:usize,
pub g_imports: Vec<Ast>,
pub g_classes: Vec<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_ImportDeclaration { pub span:Span, pub node_id:usize,
pub g_name: String,
pub g_wildcard: Option<String>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_ClassDeclaration { pub span:Span, pub node_id:usize,
pub g_modifiers: Vec<String>,
pub g_name: String,
pub g_members: Vec<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_MethodDeclaration { pub span:Span, pub node_id:usize,
pub g_modifiers: Vec<String>,
pub g_type: Box<Ast>,
pub g_name: String,
pub g_parameters: Vec<Ast>,
pub g_throws: Option<String>,
pub g_body: Box<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_ConstructorDeclaration { pub span:Span, pub node_id:usize,
pub g_modifiers: Vec<String>,
pub g_name: String,
pub g_body: Box<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_FieldDeclaration { pub span:Span, pub node_id:usize,
pub g_modifiers: Vec<String>,
pub g_type: Box<Ast>,
pub g_name: String,
pub g_value: Option<Box<Ast>>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_Parameter { pub span:Span, pub node_id:usize,
pub g_final: Option<String>,
pub g_type: Box<Ast>,
pub g_name: String,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_TypeRef { pub span:Span, pub node_id:usize,
pub g_name: String,
pub g_dims: Vec<String>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_Block { pub span:Span, pub node_id:usize,
pub g_statements: Vec<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_IfStatement { pub span:Span, pub node_id:usize,
pub g_condition: Box<Ast>,
pub g_then: Box<Ast>,
pub g_otherwise: Option<Box<Ast>>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_ReturnStatement { pub span:Span, pub node_id:usize,
pub g_keyword: String,
pub g_value: Option<Box<Ast>>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_ThrowStatement { pub span:Span, pub node_id:usize,
pub g_value: Box<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_LocalVariable { pub span:Span, pub node_id:usize,
pub g_final: Option<String>,
pub g_type: Box<Ast>,
pub g_name: String,
pub g_value: Option<Box<Ast>>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_ExpressionStatement { pub span:Span, pub node_id:usize,
pub g_expression: Box<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_EmptyStatement { pub span:Span, pub node_id:usize,
pub g_semicolon: String,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_Lambda { pub span:Span, pub node_id:usize,
pub g_parameter: String,
pub g_body: Box<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_Assignment { pub span:Span, pub node_id:usize,
pub g_target: Box<Ast>,
pub g_op: String,
pub g_value: Box<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_Conditional { pub span:Span, pub node_id:usize,
pub g_condition: Box<Ast>,
pub g_then: Option<Box<Ast>>,
pub g_otherwise: Option<Box<Ast>>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_BinaryExpr { pub span:Span, pub node_id:usize,
pub g_left: Option<Box<Ast>>,
pub g_op: Vec<String>,
pub g_right: Vec<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_PrefixExpression { pub span:Span, pub node_id:usize,
pub g_op: String,
pub g_operand: Box<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_Cast { pub span:Span, pub node_id:usize,
pub g_type: String,
pub g_value: Box<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_Postfix { pub span:Span, pub node_id:usize,
pub g_primary: Box<Ast>,
pub g_selectors: Vec<Ast>,
pub g_suffix: Option<String>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_Selector { pub span:Span, pub node_id:usize,
pub g_name: String,
pub g_arguments: Option<Box<Ast>>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_Arguments { pub span:Span, pub node_id:usize,
pub g_values: Vec<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_Parenthesized { pub span:Span, pub node_id:usize,
pub g_value: Box<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_ThisRef { pub span:Span, pub node_id:usize,
pub g_keyword: String,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_NewObject { pub span:Span, pub node_id:usize,
pub g_type: String,
pub g_arguments: Box<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_Call { pub span:Span, pub node_id:usize,
pub g_name: String,
pub g_arguments: Box<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_NameRef { pub span:Span, pub node_id:usize,
pub g_name: String,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_TextBlockLiteral { pub span:Span, pub node_id:usize,
pub g_text: String,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_StringLiteral { pub span:Span, pub node_id:usize,
pub g_text: String,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_CharLiteral { pub span:Span, pub node_id:usize,
pub g_text: String,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_NumberLiteral { pub span:Span, pub node_id:usize,
pub g_text: String,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_BooleanLiteral { pub span:Span, pub node_id:usize,
pub g_text: String,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_JavaBodyAST_2e_NullLiteral { pub span:Span, pub node_id:usize,
pub g_text: String,
}
impl Ast { pub fn span(&self)->Option<Span> { match self {Self::Text(_)|Self::Null=>None,
Self::g_JavaBodyAST_2e_CompilationUnit(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_ImportDeclaration(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_ClassDeclaration(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_MethodDeclaration(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_ConstructorDeclaration(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_FieldDeclaration(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_Parameter(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_TypeRef(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_Block(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_IfStatement(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_ReturnStatement(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_ThrowStatement(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_LocalVariable(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_ExpressionStatement(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_EmptyStatement(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_Lambda(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_Assignment(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_Conditional(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_BinaryExpr(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_PrefixExpression(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_Cast(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_Postfix(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_Selector(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_Arguments(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_Parenthesized(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_ThisRef(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_NewObject(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_Call(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_NameRef(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_TextBlockLiteral(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_StringLiteral(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_CharLiteral(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_NumberLiteral(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_BooleanLiteral(node)=>Some(node.span),
Self::g_JavaBodyAST_2e_NullLiteral(node)=>Some(node.span),
}}
pub fn type_name(&self)->&'static str { match self {Self::Text(_)=>"text",Self::Null=>"null",
Self::g_JavaBodyAST_2e_CompilationUnit(_)=>"CompilationUnit",
Self::g_JavaBodyAST_2e_ImportDeclaration(_)=>"ImportDeclaration",
Self::g_JavaBodyAST_2e_ClassDeclaration(_)=>"ClassDeclaration",
Self::g_JavaBodyAST_2e_MethodDeclaration(_)=>"MethodDeclaration",
Self::g_JavaBodyAST_2e_ConstructorDeclaration(_)=>"ConstructorDeclaration",
Self::g_JavaBodyAST_2e_FieldDeclaration(_)=>"FieldDeclaration",
Self::g_JavaBodyAST_2e_Parameter(_)=>"Parameter",
Self::g_JavaBodyAST_2e_TypeRef(_)=>"TypeRef",
Self::g_JavaBodyAST_2e_Block(_)=>"Block",
Self::g_JavaBodyAST_2e_IfStatement(_)=>"IfStatement",
Self::g_JavaBodyAST_2e_ReturnStatement(_)=>"ReturnStatement",
Self::g_JavaBodyAST_2e_ThrowStatement(_)=>"ThrowStatement",
Self::g_JavaBodyAST_2e_LocalVariable(_)=>"LocalVariable",
Self::g_JavaBodyAST_2e_ExpressionStatement(_)=>"ExpressionStatement",
Self::g_JavaBodyAST_2e_EmptyStatement(_)=>"EmptyStatement",
Self::g_JavaBodyAST_2e_Lambda(_)=>"Lambda",
Self::g_JavaBodyAST_2e_Assignment(_)=>"Assignment",
Self::g_JavaBodyAST_2e_Conditional(_)=>"Conditional",
Self::g_JavaBodyAST_2e_BinaryExpr(_)=>"BinaryExpr",
Self::g_JavaBodyAST_2e_PrefixExpression(_)=>"PrefixExpression",
Self::g_JavaBodyAST_2e_Cast(_)=>"Cast",
Self::g_JavaBodyAST_2e_Postfix(_)=>"Postfix",
Self::g_JavaBodyAST_2e_Selector(_)=>"Selector",
Self::g_JavaBodyAST_2e_Arguments(_)=>"Arguments",
Self::g_JavaBodyAST_2e_Parenthesized(_)=>"Parenthesized",
Self::g_JavaBodyAST_2e_ThisRef(_)=>"ThisRef",
Self::g_JavaBodyAST_2e_NewObject(_)=>"NewObject",
Self::g_JavaBodyAST_2e_Call(_)=>"Call",
Self::g_JavaBodyAST_2e_NameRef(_)=>"NameRef",
Self::g_JavaBodyAST_2e_TextBlockLiteral(_)=>"TextBlockLiteral",
Self::g_JavaBodyAST_2e_StringLiteral(_)=>"StringLiteral",
Self::g_JavaBodyAST_2e_CharLiteral(_)=>"CharLiteral",
Self::g_JavaBodyAST_2e_NumberLiteral(_)=>"NumberLiteral",
Self::g_JavaBodyAST_2e_BooleanLiteral(_)=>"BooleanLiteral",
Self::g_JavaBodyAST_2e_NullLiteral(_)=>"NullLiteral",
}}
pub fn type_id(&self)->&'static str {match self {Self::Text(_)=>"text",Self::Null=>"null",
Self::g_JavaBodyAST_2e_CompilationUnit(_)=>"JavaBodyAST.CompilationUnit",
Self::g_JavaBodyAST_2e_ImportDeclaration(_)=>"JavaBodyAST.ImportDeclaration",
Self::g_JavaBodyAST_2e_ClassDeclaration(_)=>"JavaBodyAST.ClassDeclaration",
Self::g_JavaBodyAST_2e_MethodDeclaration(_)=>"JavaBodyAST.MethodDeclaration",
Self::g_JavaBodyAST_2e_ConstructorDeclaration(_)=>"JavaBodyAST.ConstructorDeclaration",
Self::g_JavaBodyAST_2e_FieldDeclaration(_)=>"JavaBodyAST.FieldDeclaration",
Self::g_JavaBodyAST_2e_Parameter(_)=>"JavaBodyAST.Parameter",
Self::g_JavaBodyAST_2e_TypeRef(_)=>"JavaBodyAST.TypeRef",
Self::g_JavaBodyAST_2e_Block(_)=>"JavaBodyAST.Block",
Self::g_JavaBodyAST_2e_IfStatement(_)=>"JavaBodyAST.IfStatement",
Self::g_JavaBodyAST_2e_ReturnStatement(_)=>"JavaBodyAST.ReturnStatement",
Self::g_JavaBodyAST_2e_ThrowStatement(_)=>"JavaBodyAST.ThrowStatement",
Self::g_JavaBodyAST_2e_LocalVariable(_)=>"JavaBodyAST.LocalVariable",
Self::g_JavaBodyAST_2e_ExpressionStatement(_)=>"JavaBodyAST.ExpressionStatement",
Self::g_JavaBodyAST_2e_EmptyStatement(_)=>"JavaBodyAST.EmptyStatement",
Self::g_JavaBodyAST_2e_Lambda(_)=>"JavaBodyAST.Lambda",
Self::g_JavaBodyAST_2e_Assignment(_)=>"JavaBodyAST.Assignment",
Self::g_JavaBodyAST_2e_Conditional(_)=>"JavaBodyAST.Conditional",
Self::g_JavaBodyAST_2e_BinaryExpr(_)=>"JavaBodyAST.BinaryExpr",
Self::g_JavaBodyAST_2e_PrefixExpression(_)=>"JavaBodyAST.PrefixExpression",
Self::g_JavaBodyAST_2e_Cast(_)=>"JavaBodyAST.Cast",
Self::g_JavaBodyAST_2e_Postfix(_)=>"JavaBodyAST.Postfix",
Self::g_JavaBodyAST_2e_Selector(_)=>"JavaBodyAST.Selector",
Self::g_JavaBodyAST_2e_Arguments(_)=>"JavaBodyAST.Arguments",
Self::g_JavaBodyAST_2e_Parenthesized(_)=>"JavaBodyAST.Parenthesized",
Self::g_JavaBodyAST_2e_ThisRef(_)=>"JavaBodyAST.ThisRef",
Self::g_JavaBodyAST_2e_NewObject(_)=>"JavaBodyAST.NewObject",
Self::g_JavaBodyAST_2e_Call(_)=>"JavaBodyAST.Call",
Self::g_JavaBodyAST_2e_NameRef(_)=>"JavaBodyAST.NameRef",
Self::g_JavaBodyAST_2e_TextBlockLiteral(_)=>"JavaBodyAST.TextBlockLiteral",
Self::g_JavaBodyAST_2e_StringLiteral(_)=>"JavaBodyAST.StringLiteral",
Self::g_JavaBodyAST_2e_CharLiteral(_)=>"JavaBodyAST.CharLiteral",
Self::g_JavaBodyAST_2e_NumberLiteral(_)=>"JavaBodyAST.NumberLiteral",
Self::g_JavaBodyAST_2e_BooleanLiteral(_)=>"JavaBodyAST.BooleanLiteral",
Self::g_JavaBodyAST_2e_NullLiteral(_)=>"JavaBodyAST.NullLiteral",
}}
#[cfg(feature="json")] pub fn canonical_value(&self)->serde_json::Value { match self { Self::Text(value)=>serde_json::Value::String(value.clone()),Self::Null=>serde_json::Value::Null,
Self::g_JavaBodyAST_2e_CompilationUnit(node)=>serde_json::json!({"fields":{
"classes":node.g_classes.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
"imports":node.g_imports.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
},"span":node.span,"type":"CompilationUnit"}),
Self::g_JavaBodyAST_2e_ImportDeclaration(node)=>serde_json::json!({"fields":{
"name":node.g_name,
"wildcard":node.g_wildcard,
},"span":node.span,"type":"ImportDeclaration"}),
Self::g_JavaBodyAST_2e_ClassDeclaration(node)=>serde_json::json!({"fields":{
"members":node.g_members.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
"modifiers":node.g_modifiers,
"name":node.g_name,
},"span":node.span,"type":"ClassDeclaration"}),
Self::g_JavaBodyAST_2e_MethodDeclaration(node)=>serde_json::json!({"fields":{
"body":node.g_body.canonical_value(),
"modifiers":node.g_modifiers,
"name":node.g_name,
"parameters":node.g_parameters.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
"throws":node.g_throws,
"type":node.g_type.canonical_value(),
},"span":node.span,"type":"MethodDeclaration"}),
Self::g_JavaBodyAST_2e_ConstructorDeclaration(node)=>serde_json::json!({"fields":{
"body":node.g_body.canonical_value(),
"modifiers":node.g_modifiers,
"name":node.g_name,
},"span":node.span,"type":"ConstructorDeclaration"}),
Self::g_JavaBodyAST_2e_FieldDeclaration(node)=>serde_json::json!({"fields":{
"modifiers":node.g_modifiers,
"name":node.g_name,
"type":node.g_type.canonical_value(),
"value":node.g_value.as_ref().map(|v|v.canonical_value()),
},"span":node.span,"type":"FieldDeclaration"}),
Self::g_JavaBodyAST_2e_Parameter(node)=>serde_json::json!({"fields":{
"final":node.g_final,
"name":node.g_name,
"type":node.g_type.canonical_value(),
},"span":node.span,"type":"Parameter"}),
Self::g_JavaBodyAST_2e_TypeRef(node)=>serde_json::json!({"fields":{
"dims":node.g_dims,
"name":node.g_name,
},"span":node.span,"type":"TypeRef"}),
Self::g_JavaBodyAST_2e_Block(node)=>serde_json::json!({"fields":{
"statements":node.g_statements.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
},"span":node.span,"type":"Block"}),
Self::g_JavaBodyAST_2e_IfStatement(node)=>serde_json::json!({"fields":{
"condition":node.g_condition.canonical_value(),
"otherwise":node.g_otherwise.as_ref().map(|v|v.canonical_value()),
"then":node.g_then.canonical_value(),
},"span":node.span,"type":"IfStatement"}),
Self::g_JavaBodyAST_2e_ReturnStatement(node)=>serde_json::json!({"fields":{
"keyword":node.g_keyword,
"value":node.g_value.as_ref().map(|v|v.canonical_value()),
},"span":node.span,"type":"ReturnStatement"}),
Self::g_JavaBodyAST_2e_ThrowStatement(node)=>serde_json::json!({"fields":{
"value":node.g_value.canonical_value(),
},"span":node.span,"type":"ThrowStatement"}),
Self::g_JavaBodyAST_2e_LocalVariable(node)=>serde_json::json!({"fields":{
"final":node.g_final,
"name":node.g_name,
"type":node.g_type.canonical_value(),
"value":node.g_value.as_ref().map(|v|v.canonical_value()),
},"span":node.span,"type":"LocalVariable"}),
Self::g_JavaBodyAST_2e_ExpressionStatement(node)=>serde_json::json!({"fields":{
"expression":node.g_expression.canonical_value(),
},"span":node.span,"type":"ExpressionStatement"}),
Self::g_JavaBodyAST_2e_EmptyStatement(node)=>serde_json::json!({"fields":{
"semicolon":node.g_semicolon,
},"span":node.span,"type":"EmptyStatement"}),
Self::g_JavaBodyAST_2e_Lambda(node)=>serde_json::json!({"fields":{
"body":node.g_body.canonical_value(),
"parameter":node.g_parameter,
},"span":node.span,"type":"Lambda"}),
Self::g_JavaBodyAST_2e_Assignment(node)=>serde_json::json!({"fields":{
"op":node.g_op,
"target":node.g_target.canonical_value(),
"value":node.g_value.canonical_value(),
},"span":node.span,"type":"Assignment"}),
Self::g_JavaBodyAST_2e_Conditional(node)=>serde_json::json!({"fields":{
"condition":node.g_condition.canonical_value(),
"otherwise":node.g_otherwise.as_ref().map(|v|v.canonical_value()),
"then":node.g_then.as_ref().map(|v|v.canonical_value()),
},"span":node.span,"type":"Conditional"}),
Self::g_JavaBodyAST_2e_BinaryExpr(node)=>serde_json::json!({"fields":{
"left":node.g_left.as_ref().map(|v|v.canonical_value()),
"op":node.g_op,
"right":node.g_right.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
},"span":node.span,"type":"BinaryExpr"}),
Self::g_JavaBodyAST_2e_PrefixExpression(node)=>serde_json::json!({"fields":{
"op":node.g_op,
"operand":node.g_operand.canonical_value(),
},"span":node.span,"type":"PrefixExpression"}),
Self::g_JavaBodyAST_2e_Cast(node)=>serde_json::json!({"fields":{
"type":node.g_type,
"value":node.g_value.canonical_value(),
},"span":node.span,"type":"Cast"}),
Self::g_JavaBodyAST_2e_Postfix(node)=>serde_json::json!({"fields":{
"primary":node.g_primary.canonical_value(),
"selectors":node.g_selectors.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
"suffix":node.g_suffix,
},"span":node.span,"type":"Postfix"}),
Self::g_JavaBodyAST_2e_Selector(node)=>serde_json::json!({"fields":{
"arguments":node.g_arguments.as_ref().map(|v|v.canonical_value()),
"name":node.g_name,
},"span":node.span,"type":"Selector"}),
Self::g_JavaBodyAST_2e_Arguments(node)=>serde_json::json!({"fields":{
"values":node.g_values.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
},"span":node.span,"type":"Arguments"}),
Self::g_JavaBodyAST_2e_Parenthesized(node)=>serde_json::json!({"fields":{
"value":node.g_value.canonical_value(),
},"span":node.span,"type":"Parenthesized"}),
Self::g_JavaBodyAST_2e_ThisRef(node)=>serde_json::json!({"fields":{
"keyword":node.g_keyword,
},"span":node.span,"type":"ThisRef"}),
Self::g_JavaBodyAST_2e_NewObject(node)=>serde_json::json!({"fields":{
"arguments":node.g_arguments.canonical_value(),
"type":node.g_type,
},"span":node.span,"type":"NewObject"}),
Self::g_JavaBodyAST_2e_Call(node)=>serde_json::json!({"fields":{
"arguments":node.g_arguments.canonical_value(),
"name":node.g_name,
},"span":node.span,"type":"Call"}),
Self::g_JavaBodyAST_2e_NameRef(node)=>serde_json::json!({"fields":{
"name":node.g_name,
},"span":node.span,"type":"NameRef"}),
Self::g_JavaBodyAST_2e_TextBlockLiteral(node)=>serde_json::json!({"fields":{
"text":node.g_text,
},"span":node.span,"type":"TextBlockLiteral"}),
Self::g_JavaBodyAST_2e_StringLiteral(node)=>serde_json::json!({"fields":{
"text":node.g_text,
},"span":node.span,"type":"StringLiteral"}),
Self::g_JavaBodyAST_2e_CharLiteral(node)=>serde_json::json!({"fields":{
"text":node.g_text,
},"span":node.span,"type":"CharLiteral"}),
Self::g_JavaBodyAST_2e_NumberLiteral(node)=>serde_json::json!({"fields":{
"text":node.g_text,
},"span":node.span,"type":"NumberLiteral"}),
Self::g_JavaBodyAST_2e_BooleanLiteral(node)=>serde_json::json!({"fields":{
"text":node.g_text,
},"span":node.span,"type":"BooleanLiteral"}),
Self::g_JavaBodyAST_2e_NullLiteral(node)=>serde_json::json!({"fields":{
"text":node.g_text,
},"span":node.span,"type":"NullLiteral"}),
}}
#[cfg(feature="json")] pub fn canonical_json(&self)->String {serde_json::to_string(&self.canonical_value()).expect("finite canonical AST")}
}
#[cfg(feature="json")] impl serde::Serialize for Ast {fn serialize<S:serde::Serializer>(&self,serializer:S)->Result<S::Ok,S::Error> {self.canonical_value().serialize(serializer)}}
/// D-077: arena 形の AST。所有 `Ast` はこの木から写す。
pub mod tree {
#![allow(non_camel_case_types, non_snake_case, non_upper_case_globals, dead_code, clippy::all)]
// D-077: 採用結果の AST を arena（SoA）で持つ形。所有 `Ast` は常にこの木から写す。
//
// - 節点は `nodes: Vec<TreeNode>`（24 byte）に作った順で並ぶ。子は `slots: Vec<u32>` の添字で指す。
// - 文字列は持たない。Text 節点は入力の byte 範囲 `[a, b)` で、値は常に入力の部分文字列
//   （semantic text は trim 済み範囲か token の content 範囲で、どちらも入力の中にある）。
// - record の field は宣言順に slot を持つ: scalar / optional は 1 slot（空は `NONE`）、
//   list は 2 slot（`slots` 内の開始位置と個数。要素は record より先に `slots` へ積む）。
// - `#[doc(hidden)] pub` の構築用メソッドは生成 runtime 専用（driver が runtime を別 crate へ
//   `#[path]` で取り込むため crate 内可視にできない）。利用者は呼ばない。
// - 作ったが採用されなかった節点（値の包み直しで捨てた Text 等）も `nodes` に残る。
//   根から辿れないだけで観測には出ない（所有 `Ast` と同じ）。
use super::super::api::{NodeSpan, Span, ValueSpan};
/// 空の slot（optional の無値）と、根の無い木。
pub const NONE: u32 = u32::MAX;
pub const KIND_TEXT: u16 = 0;
pub const KIND_NULL: u16 = 1;
#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub(crate) struct TreeNode {
    kind: u16,
    /// 節点を作った規則（`RULE_IDS` の添字）。Text / Null は 0。
    rule: u16,
    /// 型付き節点の作成順（`NodeSpan::node_id`）。Text / Null は 0。
    node_id: u32,
    /// code point の範囲。Text は値の出自（extent）。
    span: [u32; 2],
    /// Text: byte 範囲。record: 最初の slot。enum: variant の番号。
    a: u32,
    b: u32,
}
/// `@nestedCaptures` の値の境界 1 つ（#172）。record の nested field の slot はこの添字。
#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub(crate) struct NestedCell {
    /// `CELL_VALUE` / `CELL_OPTIONAL` / `CELL_LIST`。
    kind: u8,
    /// 値の葉が i32 なら `a` が値（`CELL_VALUE` のとき）。
    integer: bool,
    /// 値の葉が mapped node / enum なら `a` が木の節点（`CELL_VALUE` のとき、#173）。
    node: bool,
    /// code point の範囲。
    span: [u32; 2],
    /// 原文の byte 範囲。
    bytes: [u32; 2],
    /// optional: 子の cell（無ければ `NONE`）。list: `cell_items` の開始。value(i32): 値。
    a: u32,
    /// list: 要素の数。
    b: u32,
}
pub const CELL_VALUE: u8 = 0;
pub const CELL_OPTIONAL: u8 = 1;
pub const CELL_LIST: u8 = 2;
/// value の境界の葉の種類（#173）。text・i32・mapped node / enum。
pub const LEAF_TEXT: u8 = 0;
pub const LEAF_INTEGER: u8 = 1;
pub const LEAF_NODE: u8 = 2;
/// 1 回の parse の AST を arena に持つ木（`ParseOptions::ast_tree`）。
#[derive(Clone, Debug, PartialEq, Eq)]
pub struct AstTree {
    source: String,
    nodes: Vec<TreeNode>,
    slots: Vec<u32>,
    cells: Vec<NestedCell>,
    cell_items: Vec<u32>,
    typed: u32,
    root: u32,
}
impl Default for AstTree {
    fn default() -> Self {
        Self {
            source: String::new(),
            nodes: Vec::new(),
            slots: Vec::new(),
            cells: Vec::new(),
            cell_items: Vec::new(),
            typed: 0,
            root: NONE,
        }
    }
}
fn to_u32(value: usize) -> u32 {
    u32::try_from(value).expect("AST tree offsets fit in u32 (input_bytes <= u32::MAX)")
}
fn span_of(node: &TreeNode) -> Span {
    [node.span[0] as usize, node.span[1] as usize]
}
impl AstTree {
    /// 解析した入力（Text 節点の値はこの部分文字列）。
    pub fn source(&self) -> &str {
        &self.source
    }
    pub fn root(&self) -> Option<NodeRef<'_>> {
        (self.root != NONE).then_some(NodeRef {
            tree: self,
            id: self.root,
        })
    }
    /// 任意の節点（`NodeRef::id` の値）。範囲外は `None`。
    pub fn node(&self, id: u32) -> Option<NodeRef<'_>> {
        ((id as usize) < self.nodes.len()).then_some(NodeRef { tree: self, id })
    }
    /// arena の節点数（Text と、根から辿れない節点を含む）。
    pub fn node_count(&self) -> usize {
        self.nodes.len()
    }
    /// 子の参照に使っている slot（u32）の数。
    pub fn slot_count(&self) -> usize {
        self.slots.len()
    }
    /// 型付き節点の数（`Statistics::ast_nodes` と同じ）。
    pub fn typed_node_count(&self) -> usize {
        self.typed as usize
    }
    /// 所有 `Ast` へ写す（`ParseOptions::build_ast` が作るものと同じ値）。
    pub fn to_ast(&self) -> Option<super::Ast> {
        self.root().map(|root| root.to_ast())
    }
    /// `ParseResult::node_spans` と同じ表（作成順）。
    pub fn node_spans(&self) -> Vec<NodeSpan> {
        let mut out = Vec::with_capacity(self.typed as usize);
        self.push_node_spans(&mut out);
        out
    }
    /// `ParseOptions::value_spans` と同じ表（canonical AST の JSON pointer 順）。
    pub fn value_spans(&self) -> Vec<ValueSpan> {
        let mut out = Vec::new();
        if self.root != NONE {
            let mut path = String::with_capacity(128);
            self.collect_value_spans(&self.source, self.root, &mut path, &mut out);
        }
        out
    }
    /// この木が確保している byte 数（容量ベース）。
    pub fn heap_bytes(&self) -> usize {
        self.source.capacity()
            + self.nodes.capacity() * std::mem::size_of::<TreeNode>()
            + self.slots.capacity() * std::mem::size_of::<u32>()
            + self.cells.capacity() * std::mem::size_of::<NestedCell>()
            + self.cell_items.capacity() * std::mem::size_of::<u32>()
    }
    #[doc(hidden)]
    pub fn push_node_spans(&self, out: &mut Vec<NodeSpan>) {
        for node in &self.nodes {
            if node.kind > KIND_NULL {
                out.push(NodeSpan {
                    node_id: node.node_id as usize,
                    rule_id: RULE_IDS[node.rule as usize],
                    node_type: TYPE_NAMES[node.kind as usize],
                    span: span_of(node),
                });
            }
        }
    }
    #[doc(hidden)]
    pub fn clear(&mut self) {
        self.source.clear();
        self.nodes.clear();
        self.slots.clear();
        self.cells.clear();
        self.cell_items.clear();
        self.typed = 0;
        self.root = NONE;
    }
    #[doc(hidden)]
    pub fn reserve(&mut self, nodes: usize, slots: usize) {
        self.nodes.reserve(nodes);
        self.slots.reserve(slots);
    }
    #[doc(hidden)]
    pub fn set_root(&mut self, root: u32) {
        self.root = root;
    }
    #[doc(hidden)]
    pub fn set_source(&mut self, source: &str) {
        self.source.clear();
        self.source.push_str(source);
    }
    #[inline]
    fn push(&mut self, node: TreeNode) -> u32 {
        let id = to_u32(self.nodes.len());
        self.nodes.push(node);
        id
    }
    /// 入力 `[bytes[0], bytes[1])` を値とする Text 節点。`extent` は値の出自（code point）。
    #[inline]
    #[doc(hidden)]
    pub fn text(&mut self, extent: Span, bytes: [usize; 2]) -> u32 {
        self.push(TreeNode {
            kind: KIND_TEXT,
            rule: 0,
            node_id: 0,
            span: [to_u32(extent[0]), to_u32(extent[1])],
            a: to_u32(bytes[0]),
            b: to_u32(bytes[1]),
        })
    }
    /// Text の出自を付け直す（leaf 型へ昇格した Text は capture の範囲を出自にする）。
    #[doc(hidden)]
    pub fn set_extent(&mut self, id: u32, extent: Span) {
        self.nodes[id as usize].span = [to_u32(extent[0]), to_u32(extent[1])];
    }
    /// list field の要素を積み、record の 2 slot（開始, 個数）を返す。
    #[inline]
    #[doc(hidden)]
    pub fn list(&mut self, items: &[u32]) -> [u32; 2] {
        let start = to_u32(self.slots.len());
        self.slots.extend_from_slice(items);
        [start, to_u32(items.len())]
    }
    /// nested の境界 1 つを積み、その添字を返す（#172）。`items` は list の要素の cell。
    #[doc(hidden)]
    pub fn nested_cell(&mut self, kind: u8, span: Span, bytes: [usize; 2], child: Option<u32>, items: &[u32], integer: Option<i32>) -> u32 {
        let (a, b) = match kind {
            CELL_OPTIONAL => (child.unwrap_or(NONE), 0),
            CELL_LIST => {
                let start = to_u32(self.cell_items.len());
                self.cell_items.extend_from_slice(items);
                (start, to_u32(items.len()))
            }
            _ => (integer.map_or(0, |v| v as u32), 0),
        };
        let id = to_u32(self.cells.len());
        self.cells.push(NestedCell {
            kind,
            integer: integer.is_some(),
            node: false,
            span: [to_u32(span[0]), to_u32(span[1])],
            bytes: [to_u32(bytes[0]), to_u32(bytes[1])],
            a,
            b,
        });
        id
    }
    /// 葉が mapped node / enum の value の境界（#173）。`node` は木の節点。
    #[doc(hidden)]
    pub fn nested_node_cell(&mut self, span: Span, bytes: [usize; 2], node: u32) -> u32 {
        let id = to_u32(self.cells.len());
        self.cells.push(NestedCell {
            kind: CELL_VALUE,
            integer: false,
            node: true,
            span: [to_u32(span[0]), to_u32(span[1])],
            bytes: [to_u32(bytes[0]), to_u32(bytes[1])],
            a: node,
            b: 0,
        });
        id
    }
    #[doc(hidden)]
    pub fn nested_value_spans(&self, source: &str, cell: u32, path: &mut String, out: &mut Vec<ValueSpan>) {
        let c = self.cells[cell as usize];
        if c.kind == CELL_VALUE && c.node {
            self.collect_value_spans(source, c.a, path, out);
            return;
        }
        match c.kind {
            CELL_OPTIONAL => {
                if c.a != NONE {
                    self.nested_value_spans(source, c.a, path, out);
                }
            }
            CELL_LIST => {
                for i in 0..c.b {
                    let item = self.cell_items[(c.a + i) as usize];
                    let len = path.len();
                    let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}"));
                    self.nested_value_spans(source, item, path, out);
                    path.truncate(len);
                }
            }
            _ => out.push(ValueSpan {
                path: path.clone(),
                span: [c.span[0] as usize, c.span[1] as usize],
                text: Some(source[c.bytes[0] as usize..c.bytes[1] as usize].to_owned()),
            }),
        }
    }
    /// nested の境界（record の nested field の値）。
    pub fn nested(&self, cell: u32) -> NestedRef<'_> {
        NestedRef { tree: self, cell }
    }
    #[inline]
    #[doc(hidden)]
    pub fn record(&mut self, kind: u16, rule: u16, span: Span, fields: &[u32]) -> u32 {
        let first = to_u32(self.slots.len());
        self.slots.extend_from_slice(fields);
        let node_id = self.typed;
        self.typed += 1;
        self.push(TreeNode {
            kind,
            rule,
            node_id,
            span: [to_u32(span[0]), to_u32(span[1])],
            a: first,
            b: to_u32(fields.len()),
        })
    }
    #[inline]
    #[doc(hidden)]
    pub fn enumeration(&mut self, kind: u16, rule: u16, span: Span, value: u32) -> u32 {
        let node_id = self.typed;
        self.typed += 1;
        self.push(TreeNode {
            kind,
            rule,
            node_id,
            span: [to_u32(span[0]), to_u32(span[1])],
            a: value,
            b: 0,
        })
    }
    #[inline]
    #[doc(hidden)]
    pub fn kind(&self, id: u32) -> u16 {
        self.nodes[id as usize].kind
    }
    #[doc(hidden)]
    pub fn type_id_of(&self, id: u32) -> &'static str {
        TYPE_IDS[self.kind(id) as usize]
    }
    #[doc(hidden)]
    pub fn type_name_of(&self, id: u32) -> &'static str {
        TYPE_NAMES[self.kind(id) as usize]
    }
    #[inline]
    fn slot(&self, id: u32, index: usize) -> u32 {
        self.slots[self.nodes[id as usize].a as usize + index]
    }
    #[inline]
    fn items(&self, id: u32, index: usize) -> &[u32] {
        let first = self.nodes[id as usize].a as usize + index;
        let (start, len) = (self.slots[first] as usize, self.slots[first + 1] as usize);
        &self.slots[start..start + len]
    }
    /// list field の要素（`slots` の開始位置と個数）。
    #[inline]
    fn list_at(&self, start: u32, len: u32) -> &[u32] {
        &self.slots[start as usize..start as usize + len as usize]
    }
    #[inline]
    fn text_in<'s>(&self, source: &'s str, id: u32) -> &'s str {
        let node = &self.nodes[id as usize];
        &source[node.a as usize..node.b as usize]
    }
    fn text_value_span(&self, source: &str, id: u32, path: &str, out: &mut Vec<ValueSpan>) {
        out.push(ValueSpan {
            path: path.to_owned(),
            span: span_of(&self.nodes[id as usize]),
            text: Some(self.text_in(source, id).to_owned()),
        });
    }
}
/// `@nestedCaptures` の値の境界（#172）。optional / list の container と text / i32 の葉。
/// 境界の種類・原文の code point 範囲・原文を持ち、所有 `Ast` の型付き値もここから写す。
#[derive(Clone, Copy)]
pub struct NestedRef<'t> {
    tree: &'t AstTree,
    cell: u32,
}
impl std::fmt::Debug for NestedRef<'_> {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        f.debug_struct("NestedRef").field("kind", &self.kind()).field("span", &self.span()).finish()
    }
}
impl<'t> NestedRef<'t> {
    fn cell(&self) -> &'t NestedCell {
        &self.tree.cells[self.cell as usize]
    }
    /// `value` / `optional` / `list`（Classic の境界の種類）。
    pub fn kind(&self) -> &'static str {
        match self.cell().kind {
            CELL_OPTIONAL => "optional",
            CELL_LIST => "list",
            _ => "value",
        }
    }
    /// 原文の code point 範囲。
    pub fn span(&self) -> Span {
        let c = self.cell();
        [c.span[0] as usize, c.span[1] as usize]
    }
    /// 原文（正規化・trim なし）。
    pub fn text(&self) -> &'t str {
        let c = self.cell();
        &self.tree.source_or_empty()[c.bytes[0] as usize..c.bytes[1] as usize]
    }
    /// optional の中身（無ければ `None`）。
    pub fn some(&self) -> Option<Self> {
        let c = self.cell();
        (c.kind == CELL_OPTIONAL && c.a != NONE).then_some(Self { tree: self.tree, cell: c.a })
    }
    /// list の要素（出現順）。optional なら中身 0〜1 個。
    pub fn children(&self) -> Vec<Self> {
        let c = self.cell();
        match c.kind {
            CELL_LIST => self.tree.cell_items[c.a as usize..(c.a + c.b) as usize]
                .iter()
                .map(|&cell| Self { tree: self.tree, cell })
                .collect(),
            CELL_OPTIONAL => self.some().into_iter().collect(),
            _ => Vec::new(),
        }
    }
    /// i32 の葉の値。
    pub fn integer(&self) -> Option<i32> {
        let c = self.cell();
        (c.kind == CELL_VALUE && c.integer).then_some(c.a as i32)
    }
    /// mapped node / enum の葉の節点（#173）。
    pub fn node(&self) -> Option<NodeRef<'t>> {
        let c = self.cell();
        (c.kind == CELL_VALUE && c.node).then_some(NodeRef { tree: self.tree, id: c.a })
    }
}
impl AstTree {
    fn source_or_empty(&self) -> &str {
        &self.source
    }
    #[doc(hidden)]
    pub fn nested_text<'s>(&self, source: &'s str, cell: u32) -> &'s str {
        let c = &self.cells[cell as usize];
        &source[c.bytes[0] as usize..c.bytes[1] as usize]
    }
    /// value の境界の葉の種類（`LEAF_TEXT` / `LEAF_INTEGER` / `LEAF_NODE`、#173）。
    #[doc(hidden)]
    pub fn nested_leaf(&self, cell: u32) -> u8 {
        let c = self.cells[cell as usize];
        if c.node {
            LEAF_NODE
        } else if c.integer {
            LEAF_INTEGER
        } else {
            LEAF_TEXT
        }
    }
    #[doc(hidden)]
    pub fn nested_node(&self, cell: u32) -> u32 {
        self.cells[cell as usize].a
    }
    #[doc(hidden)]
    pub fn nested_integer(&self, cell: u32) -> i32 {
        self.cells[cell as usize].a as i32
    }
    #[doc(hidden)]
    pub fn nested_some(&self, cell: u32) -> Option<u32> {
        let c = &self.cells[cell as usize];
        (c.a != NONE).then_some(c.a)
    }
    #[doc(hidden)]
    pub fn nested_items(&self, cell: u32) -> &[u32] {
        let c = &self.cells[cell as usize];
        &self.cell_items[c.a as usize..(c.a + c.b) as usize]
    }
    #[doc(hidden)]
    pub fn nested_span(&self, cell: u32) -> Span {
        let c = &self.cells[cell as usize];
        [c.span[0] as usize, c.span[1] as usize]
    }
    #[doc(hidden)]
    pub fn nested_kind(&self, cell: u32) -> u8 {
        self.cells[cell as usize].kind
    }
}
/// 木の 1 節点（Text / Null / 型付き節点）。
#[derive(Clone, Copy)]
pub struct NodeRef<'t> {
    tree: &'t AstTree,
    id: u32,
}
impl PartialEq for NodeRef<'_> {
    fn eq(&self, other: &Self) -> bool {
        std::ptr::eq(self.tree, other.tree) && self.id == other.id
    }
}
impl Eq for NodeRef<'_> {}
impl std::fmt::Debug for NodeRef<'_> {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        f.debug_struct("NodeRef")
            .field("id", &self.id)
            .field("type", &self.type_name())
            .finish()
    }
}
impl<'t> NodeRef<'t> {
    pub fn id(&self) -> u32 {
        self.id
    }
    pub fn tree(&self) -> &'t AstTree {
        self.tree
    }
    /// 型付き節点の範囲（code point）。Text / Null は `None`（`Ast::span` と同じ）。
    pub fn span(&self) -> Option<Span> {
        let node = &self.tree.nodes[self.id as usize];
        (node.kind > KIND_NULL).then(|| span_of(node))
    }
    pub fn type_name(&self) -> &'static str {
        self.tree.type_name_of(self.id)
    }
    pub fn type_id(&self) -> &'static str {
        self.tree.type_id_of(self.id)
    }
    /// Text 節点の値（入力の部分文字列、複製しない）。
    pub fn text(&self) -> Option<&'t str> {
        (self.tree.kind(self.id) == KIND_TEXT)
            .then(|| self.tree.text_in(&self.tree.source, self.id))
    }
    pub fn is_null(&self) -> bool {
        self.tree.kind(self.id) == KIND_NULL
    }
    pub fn to_ast(&self) -> super::Ast {
        self.tree.project(&self.tree.source, self.id)
    }
}
/// list field（要素は節点）。
#[derive(Clone, Copy)]
pub struct NodeList<'t> {
    tree: &'t AstTree,
    ids: &'t [u32],
}
impl std::fmt::Debug for NodeList<'_> {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        f.debug_list().entries(self.iter()).finish()
    }
}
impl<'t> NodeList<'t> {
    pub fn len(&self) -> usize {
        self.ids.len()
    }
    pub fn is_empty(&self) -> bool {
        self.ids.is_empty()
    }
    pub fn get(&self, index: usize) -> Option<NodeRef<'t>> {
        let tree = self.tree;
        self.ids.get(index).map(|&id| NodeRef { tree, id })
    }
    pub fn iter(&self) -> impl ExactSizeIterator<Item = NodeRef<'t>> + 't {
        let tree = self.tree;
        self.ids.iter().map(move |&id| NodeRef { tree, id })
    }
}
/// list field（要素は文字列。入力の部分文字列を返す）。
#[derive(Clone, Copy)]
pub struct TextList<'t> {
    tree: &'t AstTree,
    ids: &'t [u32],
}
impl std::fmt::Debug for TextList<'_> {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        f.debug_list().entries(self.iter()).finish()
    }
}
impl<'t> TextList<'t> {
    pub fn len(&self) -> usize {
        self.ids.len()
    }
    pub fn is_empty(&self) -> bool {
        self.ids.is_empty()
    }
    pub fn get(&self, index: usize) -> Option<&'t str> {
        let tree = self.tree;
        self.ids
            .get(index)
            .map(|&id| tree.text_in(&tree.source, id))
    }
    pub fn iter(&self) -> impl ExactSizeIterator<Item = &'t str> + 't {
        let tree = self.tree;
        self.ids
            .iter()
            .map(move |&id| tree.text_in(&tree.source, id))
    }
}
pub const K_g_JavaBodyAST_2e_CompilationUnit: u16 = 2;
pub const K_g_JavaBodyAST_2e_ImportDeclaration: u16 = 3;
pub const K_g_JavaBodyAST_2e_ClassDeclaration: u16 = 4;
pub const K_g_JavaBodyAST_2e_MethodDeclaration: u16 = 5;
pub const K_g_JavaBodyAST_2e_ConstructorDeclaration: u16 = 6;
pub const K_g_JavaBodyAST_2e_FieldDeclaration: u16 = 7;
pub const K_g_JavaBodyAST_2e_Parameter: u16 = 8;
pub const K_g_JavaBodyAST_2e_TypeRef: u16 = 9;
pub const K_g_JavaBodyAST_2e_Block: u16 = 10;
pub const K_g_JavaBodyAST_2e_IfStatement: u16 = 11;
pub const K_g_JavaBodyAST_2e_ReturnStatement: u16 = 12;
pub const K_g_JavaBodyAST_2e_ThrowStatement: u16 = 13;
pub const K_g_JavaBodyAST_2e_LocalVariable: u16 = 14;
pub const K_g_JavaBodyAST_2e_ExpressionStatement: u16 = 15;
pub const K_g_JavaBodyAST_2e_EmptyStatement: u16 = 16;
pub const K_g_JavaBodyAST_2e_Lambda: u16 = 17;
pub const K_g_JavaBodyAST_2e_Assignment: u16 = 18;
pub const K_g_JavaBodyAST_2e_Conditional: u16 = 19;
pub const K_g_JavaBodyAST_2e_BinaryExpr: u16 = 20;
pub const K_g_JavaBodyAST_2e_PrefixExpression: u16 = 21;
pub const K_g_JavaBodyAST_2e_Cast: u16 = 22;
pub const K_g_JavaBodyAST_2e_Postfix: u16 = 23;
pub const K_g_JavaBodyAST_2e_Selector: u16 = 24;
pub const K_g_JavaBodyAST_2e_Arguments: u16 = 25;
pub const K_g_JavaBodyAST_2e_Parenthesized: u16 = 26;
pub const K_g_JavaBodyAST_2e_ThisRef: u16 = 27;
pub const K_g_JavaBodyAST_2e_NewObject: u16 = 28;
pub const K_g_JavaBodyAST_2e_Call: u16 = 29;
pub const K_g_JavaBodyAST_2e_NameRef: u16 = 30;
pub const K_g_JavaBodyAST_2e_TextBlockLiteral: u16 = 31;
pub const K_g_JavaBodyAST_2e_StringLiteral: u16 = 32;
pub const K_g_JavaBodyAST_2e_CharLiteral: u16 = 33;
pub const K_g_JavaBodyAST_2e_NumberLiteral: u16 = 34;
pub const K_g_JavaBodyAST_2e_BooleanLiteral: u16 = 35;
pub const K_g_JavaBodyAST_2e_NullLiteral: u16 = 36;
pub(crate) const TYPE_IDS: &[&str] = &["text","null","JavaBodyAST.CompilationUnit","JavaBodyAST.ImportDeclaration","JavaBodyAST.ClassDeclaration","JavaBodyAST.MethodDeclaration","JavaBodyAST.ConstructorDeclaration","JavaBodyAST.FieldDeclaration","JavaBodyAST.Parameter","JavaBodyAST.TypeRef","JavaBodyAST.Block","JavaBodyAST.IfStatement","JavaBodyAST.ReturnStatement","JavaBodyAST.ThrowStatement","JavaBodyAST.LocalVariable","JavaBodyAST.ExpressionStatement","JavaBodyAST.EmptyStatement","JavaBodyAST.Lambda","JavaBodyAST.Assignment","JavaBodyAST.Conditional","JavaBodyAST.BinaryExpr","JavaBodyAST.PrefixExpression","JavaBodyAST.Cast","JavaBodyAST.Postfix","JavaBodyAST.Selector","JavaBodyAST.Arguments","JavaBodyAST.Parenthesized","JavaBodyAST.ThisRef","JavaBodyAST.NewObject","JavaBodyAST.Call","JavaBodyAST.NameRef","JavaBodyAST.TextBlockLiteral","JavaBodyAST.StringLiteral","JavaBodyAST.CharLiteral","JavaBodyAST.NumberLiteral","JavaBodyAST.BooleanLiteral","JavaBodyAST.NullLiteral"];
pub(crate) const TYPE_NAMES: &[&str] = &["text","null","CompilationUnit","ImportDeclaration","ClassDeclaration","MethodDeclaration","ConstructorDeclaration","FieldDeclaration","Parameter","TypeRef","Block","IfStatement","ReturnStatement","ThrowStatement","LocalVariable","ExpressionStatement","EmptyStatement","Lambda","Assignment","Conditional","BinaryExpr","PrefixExpression","Cast","Postfix","Selector","Arguments","Parenthesized","ThisRef","NewObject","Call","NameRef","TextBlockLiteral","StringLiteral","CharLiteral","NumberLiteral","BooleanLiteral","NullLiteral"];
pub(crate) const RULE_IDS: &[&str] = &["JavaBody::CompilationUnit", "JavaBody::ImportDeclaration", "JavaBody::QualifiedName", "JavaBody::ClassDeclaration", "JavaBody::Modifier", "JavaBody::Annotation", "JavaBody::Member", "JavaBody::MethodDeclaration", "JavaBody::ConstructorDeclaration", "JavaBody::FieldDeclaration", "JavaBody::Parameter", "JavaBody::TypeRef", "JavaBody::PrimitiveType", "JavaBody::Block", "JavaBody::Statement", "JavaBody::IfStatement", "JavaBody::ReturnStatement", "JavaBody::ThrowStatement", "JavaBody::LocalVariable", "JavaBody::ExpressionStatement", "JavaBody::EmptyStatement", "JavaBody::Expression", "JavaBody::Lambda", "JavaBody::Assignment", "JavaBody::AssignOp", "JavaBody::Conditional", "JavaBody::OrExpression", "JavaBody::AndExpression", "JavaBody::Equality", "JavaBody::Relational", "JavaBody::Additive", "JavaBody::Multiplicative", "JavaBody::Unary", "JavaBody::PrefixExpression", "JavaBody::Cast", "JavaBody::Postfix", "JavaBody::Selector", "JavaBody::Arguments", "JavaBody::Primary", "JavaBody::Parenthesized", "JavaBody::ThisRef", "JavaBody::NewObject", "JavaBody::Call", "JavaBody::NameRef", "JavaBody::Literal", "JavaBody::TextBlockLiteral", "JavaBody::StringLiteral", "JavaBody::CharLiteral", "JavaBody::NumberLiteral", "JavaBody::BooleanLiteral", "JavaBody::NullLiteral"];
/// `super::Ast` と同じ形の、木への参照。
#[derive(Clone, Copy, Debug)]
pub enum Node<'t> { Text(&'t str), Null,
g_JavaBodyAST_2e_CompilationUnit(g_JavaBodyAST_2e_CompilationUnit<'t>),
g_JavaBodyAST_2e_ImportDeclaration(g_JavaBodyAST_2e_ImportDeclaration<'t>),
g_JavaBodyAST_2e_ClassDeclaration(g_JavaBodyAST_2e_ClassDeclaration<'t>),
g_JavaBodyAST_2e_MethodDeclaration(g_JavaBodyAST_2e_MethodDeclaration<'t>),
g_JavaBodyAST_2e_ConstructorDeclaration(g_JavaBodyAST_2e_ConstructorDeclaration<'t>),
g_JavaBodyAST_2e_FieldDeclaration(g_JavaBodyAST_2e_FieldDeclaration<'t>),
g_JavaBodyAST_2e_Parameter(g_JavaBodyAST_2e_Parameter<'t>),
g_JavaBodyAST_2e_TypeRef(g_JavaBodyAST_2e_TypeRef<'t>),
g_JavaBodyAST_2e_Block(g_JavaBodyAST_2e_Block<'t>),
g_JavaBodyAST_2e_IfStatement(g_JavaBodyAST_2e_IfStatement<'t>),
g_JavaBodyAST_2e_ReturnStatement(g_JavaBodyAST_2e_ReturnStatement<'t>),
g_JavaBodyAST_2e_ThrowStatement(g_JavaBodyAST_2e_ThrowStatement<'t>),
g_JavaBodyAST_2e_LocalVariable(g_JavaBodyAST_2e_LocalVariable<'t>),
g_JavaBodyAST_2e_ExpressionStatement(g_JavaBodyAST_2e_ExpressionStatement<'t>),
g_JavaBodyAST_2e_EmptyStatement(g_JavaBodyAST_2e_EmptyStatement<'t>),
g_JavaBodyAST_2e_Lambda(g_JavaBodyAST_2e_Lambda<'t>),
g_JavaBodyAST_2e_Assignment(g_JavaBodyAST_2e_Assignment<'t>),
g_JavaBodyAST_2e_Conditional(g_JavaBodyAST_2e_Conditional<'t>),
g_JavaBodyAST_2e_BinaryExpr(g_JavaBodyAST_2e_BinaryExpr<'t>),
g_JavaBodyAST_2e_PrefixExpression(g_JavaBodyAST_2e_PrefixExpression<'t>),
g_JavaBodyAST_2e_Cast(g_JavaBodyAST_2e_Cast<'t>),
g_JavaBodyAST_2e_Postfix(g_JavaBodyAST_2e_Postfix<'t>),
g_JavaBodyAST_2e_Selector(g_JavaBodyAST_2e_Selector<'t>),
g_JavaBodyAST_2e_Arguments(g_JavaBodyAST_2e_Arguments<'t>),
g_JavaBodyAST_2e_Parenthesized(g_JavaBodyAST_2e_Parenthesized<'t>),
g_JavaBodyAST_2e_ThisRef(g_JavaBodyAST_2e_ThisRef<'t>),
g_JavaBodyAST_2e_NewObject(g_JavaBodyAST_2e_NewObject<'t>),
g_JavaBodyAST_2e_Call(g_JavaBodyAST_2e_Call<'t>),
g_JavaBodyAST_2e_NameRef(g_JavaBodyAST_2e_NameRef<'t>),
g_JavaBodyAST_2e_TextBlockLiteral(g_JavaBodyAST_2e_TextBlockLiteral<'t>),
g_JavaBodyAST_2e_StringLiteral(g_JavaBodyAST_2e_StringLiteral<'t>),
g_JavaBodyAST_2e_CharLiteral(g_JavaBodyAST_2e_CharLiteral<'t>),
g_JavaBodyAST_2e_NumberLiteral(g_JavaBodyAST_2e_NumberLiteral<'t>),
g_JavaBodyAST_2e_BooleanLiteral(g_JavaBodyAST_2e_BooleanLiteral<'t>),
g_JavaBodyAST_2e_NullLiteral(g_JavaBodyAST_2e_NullLiteral<'t>),
}
impl<'t> NodeRef<'t> {
/// 型ごとの参照へ分ける。
pub fn get(&self) -> Node<'t> { let (tree, id) = (self.tree, self.id); match tree.kind(id) { KIND_TEXT => Node::Text(tree.text_in(&tree.source, id)), KIND_NULL => Node::Null,
K_g_JavaBodyAST_2e_CompilationUnit => Node::g_JavaBodyAST_2e_CompilationUnit(g_JavaBodyAST_2e_CompilationUnit { tree, id }),
K_g_JavaBodyAST_2e_ImportDeclaration => Node::g_JavaBodyAST_2e_ImportDeclaration(g_JavaBodyAST_2e_ImportDeclaration { tree, id }),
K_g_JavaBodyAST_2e_ClassDeclaration => Node::g_JavaBodyAST_2e_ClassDeclaration(g_JavaBodyAST_2e_ClassDeclaration { tree, id }),
K_g_JavaBodyAST_2e_MethodDeclaration => Node::g_JavaBodyAST_2e_MethodDeclaration(g_JavaBodyAST_2e_MethodDeclaration { tree, id }),
K_g_JavaBodyAST_2e_ConstructorDeclaration => Node::g_JavaBodyAST_2e_ConstructorDeclaration(g_JavaBodyAST_2e_ConstructorDeclaration { tree, id }),
K_g_JavaBodyAST_2e_FieldDeclaration => Node::g_JavaBodyAST_2e_FieldDeclaration(g_JavaBodyAST_2e_FieldDeclaration { tree, id }),
K_g_JavaBodyAST_2e_Parameter => Node::g_JavaBodyAST_2e_Parameter(g_JavaBodyAST_2e_Parameter { tree, id }),
K_g_JavaBodyAST_2e_TypeRef => Node::g_JavaBodyAST_2e_TypeRef(g_JavaBodyAST_2e_TypeRef { tree, id }),
K_g_JavaBodyAST_2e_Block => Node::g_JavaBodyAST_2e_Block(g_JavaBodyAST_2e_Block { tree, id }),
K_g_JavaBodyAST_2e_IfStatement => Node::g_JavaBodyAST_2e_IfStatement(g_JavaBodyAST_2e_IfStatement { tree, id }),
K_g_JavaBodyAST_2e_ReturnStatement => Node::g_JavaBodyAST_2e_ReturnStatement(g_JavaBodyAST_2e_ReturnStatement { tree, id }),
K_g_JavaBodyAST_2e_ThrowStatement => Node::g_JavaBodyAST_2e_ThrowStatement(g_JavaBodyAST_2e_ThrowStatement { tree, id }),
K_g_JavaBodyAST_2e_LocalVariable => Node::g_JavaBodyAST_2e_LocalVariable(g_JavaBodyAST_2e_LocalVariable { tree, id }),
K_g_JavaBodyAST_2e_ExpressionStatement => Node::g_JavaBodyAST_2e_ExpressionStatement(g_JavaBodyAST_2e_ExpressionStatement { tree, id }),
K_g_JavaBodyAST_2e_EmptyStatement => Node::g_JavaBodyAST_2e_EmptyStatement(g_JavaBodyAST_2e_EmptyStatement { tree, id }),
K_g_JavaBodyAST_2e_Lambda => Node::g_JavaBodyAST_2e_Lambda(g_JavaBodyAST_2e_Lambda { tree, id }),
K_g_JavaBodyAST_2e_Assignment => Node::g_JavaBodyAST_2e_Assignment(g_JavaBodyAST_2e_Assignment { tree, id }),
K_g_JavaBodyAST_2e_Conditional => Node::g_JavaBodyAST_2e_Conditional(g_JavaBodyAST_2e_Conditional { tree, id }),
K_g_JavaBodyAST_2e_BinaryExpr => Node::g_JavaBodyAST_2e_BinaryExpr(g_JavaBodyAST_2e_BinaryExpr { tree, id }),
K_g_JavaBodyAST_2e_PrefixExpression => Node::g_JavaBodyAST_2e_PrefixExpression(g_JavaBodyAST_2e_PrefixExpression { tree, id }),
K_g_JavaBodyAST_2e_Cast => Node::g_JavaBodyAST_2e_Cast(g_JavaBodyAST_2e_Cast { tree, id }),
K_g_JavaBodyAST_2e_Postfix => Node::g_JavaBodyAST_2e_Postfix(g_JavaBodyAST_2e_Postfix { tree, id }),
K_g_JavaBodyAST_2e_Selector => Node::g_JavaBodyAST_2e_Selector(g_JavaBodyAST_2e_Selector { tree, id }),
K_g_JavaBodyAST_2e_Arguments => Node::g_JavaBodyAST_2e_Arguments(g_JavaBodyAST_2e_Arguments { tree, id }),
K_g_JavaBodyAST_2e_Parenthesized => Node::g_JavaBodyAST_2e_Parenthesized(g_JavaBodyAST_2e_Parenthesized { tree, id }),
K_g_JavaBodyAST_2e_ThisRef => Node::g_JavaBodyAST_2e_ThisRef(g_JavaBodyAST_2e_ThisRef { tree, id }),
K_g_JavaBodyAST_2e_NewObject => Node::g_JavaBodyAST_2e_NewObject(g_JavaBodyAST_2e_NewObject { tree, id }),
K_g_JavaBodyAST_2e_Call => Node::g_JavaBodyAST_2e_Call(g_JavaBodyAST_2e_Call { tree, id }),
K_g_JavaBodyAST_2e_NameRef => Node::g_JavaBodyAST_2e_NameRef(g_JavaBodyAST_2e_NameRef { tree, id }),
K_g_JavaBodyAST_2e_TextBlockLiteral => Node::g_JavaBodyAST_2e_TextBlockLiteral(g_JavaBodyAST_2e_TextBlockLiteral { tree, id }),
K_g_JavaBodyAST_2e_StringLiteral => Node::g_JavaBodyAST_2e_StringLiteral(g_JavaBodyAST_2e_StringLiteral { tree, id }),
K_g_JavaBodyAST_2e_CharLiteral => Node::g_JavaBodyAST_2e_CharLiteral(g_JavaBodyAST_2e_CharLiteral { tree, id }),
K_g_JavaBodyAST_2e_NumberLiteral => Node::g_JavaBodyAST_2e_NumberLiteral(g_JavaBodyAST_2e_NumberLiteral { tree, id }),
K_g_JavaBodyAST_2e_BooleanLiteral => Node::g_JavaBodyAST_2e_BooleanLiteral(g_JavaBodyAST_2e_BooleanLiteral { tree, id }),
K_g_JavaBodyAST_2e_NullLiteral => Node::g_JavaBodyAST_2e_NullLiteral(g_JavaBodyAST_2e_NullLiteral { tree, id }),
_ => unreachable!("unknown AST node kind"), } }
}
impl<'t> NodeRef<'t> {
    /// Visits immediate typed children in field declaration and list order.
    /// Text, null and missing values are skipped. Each occurrence is visited,
    /// including repeated enum values. No owned AST is needed.
    pub fn for_each_child(&self, mut visit: impl FnMut(Self)) {
        let (tree, id) = (self.tree, self.id);
        let mut child = |id| {
            if id != NONE && tree.kind(id) > KIND_NULL { visit(Self { tree, id }); }
        };
        match tree.kind(id) {
            K_g_JavaBodyAST_2e_CompilationUnit => {
                for &item in tree.items(id, 0) { child(item); }
                for &item in tree.items(id, 2) { child(item); }
            }
            K_g_JavaBodyAST_2e_ClassDeclaration => {
                for &item in tree.items(id, 3) { child(item); }
            }
            K_g_JavaBodyAST_2e_MethodDeclaration => {
                child(tree.slot(id, 2));
                for &item in tree.items(id, 4) { child(item); }
                child(tree.slot(id, 7));
            }
            K_g_JavaBodyAST_2e_ConstructorDeclaration => {
                child(tree.slot(id, 3));
            }
            K_g_JavaBodyAST_2e_FieldDeclaration => {
                child(tree.slot(id, 2));
                child(tree.slot(id, 4));
            }
            K_g_JavaBodyAST_2e_Parameter => {
                child(tree.slot(id, 1));
            }
            K_g_JavaBodyAST_2e_Block => {
                for &item in tree.items(id, 0) { child(item); }
            }
            K_g_JavaBodyAST_2e_IfStatement => {
                child(tree.slot(id, 0));
                child(tree.slot(id, 1));
                child(tree.slot(id, 2));
            }
            K_g_JavaBodyAST_2e_ReturnStatement => {
                child(tree.slot(id, 1));
            }
            K_g_JavaBodyAST_2e_ThrowStatement => {
                child(tree.slot(id, 0));
            }
            K_g_JavaBodyAST_2e_LocalVariable => {
                child(tree.slot(id, 1));
                child(tree.slot(id, 3));
            }
            K_g_JavaBodyAST_2e_ExpressionStatement => {
                child(tree.slot(id, 0));
            }
            K_g_JavaBodyAST_2e_Lambda => {
                child(tree.slot(id, 1));
            }
            K_g_JavaBodyAST_2e_Assignment => {
                child(tree.slot(id, 0));
                child(tree.slot(id, 2));
            }
            K_g_JavaBodyAST_2e_Conditional => {
                child(tree.slot(id, 0));
                child(tree.slot(id, 1));
                child(tree.slot(id, 2));
            }
            K_g_JavaBodyAST_2e_BinaryExpr => {
                child(tree.slot(id, 0));
                for &item in tree.items(id, 3) { child(item); }
            }
            K_g_JavaBodyAST_2e_PrefixExpression => {
                child(tree.slot(id, 1));
            }
            K_g_JavaBodyAST_2e_Cast => {
                child(tree.slot(id, 1));
            }
            K_g_JavaBodyAST_2e_Postfix => {
                child(tree.slot(id, 0));
                for &item in tree.items(id, 1) { child(item); }
            }
            K_g_JavaBodyAST_2e_Selector => {
                child(tree.slot(id, 1));
            }
            K_g_JavaBodyAST_2e_Arguments => {
                for &item in tree.items(id, 0) { child(item); }
            }
            K_g_JavaBodyAST_2e_Parenthesized => {
                child(tree.slot(id, 0));
            }
            K_g_JavaBodyAST_2e_NewObject => {
                child(tree.slot(id, 1));
            }
            K_g_JavaBodyAST_2e_Call => {
                child(tree.slot(id, 1));
            }
            _ => {}
        }
    }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_CompilationUnit<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_CompilationUnit<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_CompilationUnit").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_CompilationUnit<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_CompilationUnit { self.tree.project_g_JavaBodyAST_2e_CompilationUnit(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_imports(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 0) } }
pub fn g_classes(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 2) } }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_ImportDeclaration<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_ImportDeclaration<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_ImportDeclaration").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_ImportDeclaration<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_ImportDeclaration { self.tree.project_g_JavaBodyAST_2e_ImportDeclaration(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_wildcard(&self) -> Option<&'t str> { let tree = self.tree; let v = tree.slot(self.id, 1); (v != NONE).then(|| tree.text_in(&tree.source, v)) }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_ClassDeclaration<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_ClassDeclaration<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_ClassDeclaration").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_ClassDeclaration<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_ClassDeclaration { self.tree.project_g_JavaBodyAST_2e_ClassDeclaration(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_modifiers(&self) -> TextList<'t> { TextList { tree: self.tree, ids: self.tree.items(self.id, 0) } }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 2)) }
pub fn g_members(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 3) } }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_MethodDeclaration<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_MethodDeclaration<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_MethodDeclaration").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_MethodDeclaration<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_MethodDeclaration { self.tree.project_g_JavaBodyAST_2e_MethodDeclaration(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_modifiers(&self) -> TextList<'t> { TextList { tree: self.tree, ids: self.tree.items(self.id, 0) } }
pub fn g_type(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 2) } }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 3)) }
pub fn g_parameters(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 4) } }
pub fn g_throws(&self) -> Option<&'t str> { let tree = self.tree; let v = tree.slot(self.id, 6); (v != NONE).then(|| tree.text_in(&tree.source, v)) }
pub fn g_body(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 7) } }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_ConstructorDeclaration<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_ConstructorDeclaration<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_ConstructorDeclaration").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_ConstructorDeclaration<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_ConstructorDeclaration { self.tree.project_g_JavaBodyAST_2e_ConstructorDeclaration(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_modifiers(&self) -> TextList<'t> { TextList { tree: self.tree, ids: self.tree.items(self.id, 0) } }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 2)) }
pub fn g_body(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 3) } }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_FieldDeclaration<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_FieldDeclaration<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_FieldDeclaration").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_FieldDeclaration<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_FieldDeclaration { self.tree.project_g_JavaBodyAST_2e_FieldDeclaration(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_modifiers(&self) -> TextList<'t> { TextList { tree: self.tree, ids: self.tree.items(self.id, 0) } }
pub fn g_type(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 2) } }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 3)) }
pub fn g_value(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 4); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_Parameter<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_Parameter<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_Parameter").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_Parameter<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_Parameter { self.tree.project_g_JavaBodyAST_2e_Parameter(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_final(&self) -> Option<&'t str> { let tree = self.tree; let v = tree.slot(self.id, 0); (v != NONE).then(|| tree.text_in(&tree.source, v)) }
pub fn g_type(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 1) } }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 2)) }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_TypeRef<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_TypeRef<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_TypeRef").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_TypeRef<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_TypeRef { self.tree.project_g_JavaBodyAST_2e_TypeRef(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_dims(&self) -> TextList<'t> { TextList { tree: self.tree, ids: self.tree.items(self.id, 1) } }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_Block<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_Block<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_Block").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_Block<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_Block { self.tree.project_g_JavaBodyAST_2e_Block(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_statements(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 0) } }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_IfStatement<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_IfStatement<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_IfStatement").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_IfStatement<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_IfStatement { self.tree.project_g_JavaBodyAST_2e_IfStatement(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_condition(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
pub fn g_then(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 1) } }
pub fn g_otherwise(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 2); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_ReturnStatement<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_ReturnStatement<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_ReturnStatement").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_ReturnStatement<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_ReturnStatement { self.tree.project_g_JavaBodyAST_2e_ReturnStatement(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_keyword(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_value(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 1); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_ThrowStatement<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_ThrowStatement<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_ThrowStatement").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_ThrowStatement<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_ThrowStatement { self.tree.project_g_JavaBodyAST_2e_ThrowStatement(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_value(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_LocalVariable<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_LocalVariable<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_LocalVariable").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_LocalVariable<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_LocalVariable { self.tree.project_g_JavaBodyAST_2e_LocalVariable(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_final(&self) -> Option<&'t str> { let tree = self.tree; let v = tree.slot(self.id, 0); (v != NONE).then(|| tree.text_in(&tree.source, v)) }
pub fn g_type(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 1) } }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 2)) }
pub fn g_value(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 3); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_ExpressionStatement<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_ExpressionStatement<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_ExpressionStatement").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_ExpressionStatement<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_ExpressionStatement { self.tree.project_g_JavaBodyAST_2e_ExpressionStatement(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_expression(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_EmptyStatement<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_EmptyStatement<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_EmptyStatement").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_EmptyStatement<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_EmptyStatement { self.tree.project_g_JavaBodyAST_2e_EmptyStatement(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_semicolon(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_Lambda<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_Lambda<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_Lambda").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_Lambda<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_Lambda { self.tree.project_g_JavaBodyAST_2e_Lambda(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_parameter(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_body(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 1) } }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_Assignment<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_Assignment<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_Assignment").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_Assignment<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_Assignment { self.tree.project_g_JavaBodyAST_2e_Assignment(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_target(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
pub fn g_op(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 1)) }
pub fn g_value(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 2) } }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_Conditional<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_Conditional<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_Conditional").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_Conditional<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_Conditional { self.tree.project_g_JavaBodyAST_2e_Conditional(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_condition(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
pub fn g_then(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 1); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
pub fn g_otherwise(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 2); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_BinaryExpr<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_BinaryExpr<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_BinaryExpr").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_BinaryExpr<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_BinaryExpr { self.tree.project_g_JavaBodyAST_2e_BinaryExpr(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_left(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 0); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
pub fn g_op(&self) -> TextList<'t> { TextList { tree: self.tree, ids: self.tree.items(self.id, 1) } }
pub fn g_right(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 3) } }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_PrefixExpression<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_PrefixExpression<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_PrefixExpression").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_PrefixExpression<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_PrefixExpression { self.tree.project_g_JavaBodyAST_2e_PrefixExpression(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_op(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_operand(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 1) } }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_Cast<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_Cast<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_Cast").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_Cast<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_Cast { self.tree.project_g_JavaBodyAST_2e_Cast(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_type(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_value(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 1) } }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_Postfix<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_Postfix<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_Postfix").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_Postfix<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_Postfix { self.tree.project_g_JavaBodyAST_2e_Postfix(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_primary(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
pub fn g_selectors(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 1) } }
pub fn g_suffix(&self) -> Option<&'t str> { let tree = self.tree; let v = tree.slot(self.id, 3); (v != NONE).then(|| tree.text_in(&tree.source, v)) }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_Selector<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_Selector<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_Selector").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_Selector<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_Selector { self.tree.project_g_JavaBodyAST_2e_Selector(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_arguments(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 1); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_Arguments<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_Arguments<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_Arguments").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_Arguments<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_Arguments { self.tree.project_g_JavaBodyAST_2e_Arguments(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_values(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 0) } }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_Parenthesized<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_Parenthesized<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_Parenthesized").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_Parenthesized<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_Parenthesized { self.tree.project_g_JavaBodyAST_2e_Parenthesized(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_value(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_ThisRef<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_ThisRef<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_ThisRef").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_ThisRef<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_ThisRef { self.tree.project_g_JavaBodyAST_2e_ThisRef(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_keyword(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_NewObject<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_NewObject<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_NewObject").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_NewObject<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_NewObject { self.tree.project_g_JavaBodyAST_2e_NewObject(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_type(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_arguments(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 1) } }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_Call<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_Call<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_Call").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_Call<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_Call { self.tree.project_g_JavaBodyAST_2e_Call(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_arguments(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 1) } }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_NameRef<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_NameRef<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_NameRef").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_NameRef<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_NameRef { self.tree.project_g_JavaBodyAST_2e_NameRef(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_TextBlockLiteral<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_TextBlockLiteral<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_TextBlockLiteral").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_TextBlockLiteral<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_TextBlockLiteral { self.tree.project_g_JavaBodyAST_2e_TextBlockLiteral(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_text(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_StringLiteral<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_StringLiteral<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_StringLiteral").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_StringLiteral<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_StringLiteral { self.tree.project_g_JavaBodyAST_2e_StringLiteral(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_text(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_CharLiteral<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_CharLiteral<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_CharLiteral").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_CharLiteral<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_CharLiteral { self.tree.project_g_JavaBodyAST_2e_CharLiteral(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_text(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_NumberLiteral<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_NumberLiteral<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_NumberLiteral").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_NumberLiteral<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_NumberLiteral { self.tree.project_g_JavaBodyAST_2e_NumberLiteral(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_text(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_BooleanLiteral<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_BooleanLiteral<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_BooleanLiteral").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_BooleanLiteral<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_BooleanLiteral { self.tree.project_g_JavaBodyAST_2e_BooleanLiteral(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_text(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
}
#[derive(Clone, Copy)] pub struct g_JavaBodyAST_2e_NullLiteral<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_JavaBodyAST_2e_NullLiteral<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_JavaBodyAST_2e_NullLiteral").field("id", &self.id).finish() } }
impl<'t> g_JavaBodyAST_2e_NullLiteral<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_JavaBodyAST_2e_NullLiteral { self.tree.project_g_JavaBodyAST_2e_NullLiteral(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_text(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
}
impl AstTree {
/// 節点を所有 `Ast` へ写す。`source` は Text の byte 範囲を読む入力。
#[doc(hidden)] pub fn project(&self, source: &str, id: u32) -> super::Ast { let node = self.nodes[id as usize]; match node.kind { KIND_TEXT => super::Ast::Text(source[node.a as usize..node.b as usize].to_owned()), KIND_NULL => super::Ast::Null,
K_g_JavaBodyAST_2e_CompilationUnit => super::Ast::g_JavaBodyAST_2e_CompilationUnit(self.project_g_JavaBodyAST_2e_CompilationUnit(source, &node)),
K_g_JavaBodyAST_2e_ImportDeclaration => super::Ast::g_JavaBodyAST_2e_ImportDeclaration(self.project_g_JavaBodyAST_2e_ImportDeclaration(source, &node)),
K_g_JavaBodyAST_2e_ClassDeclaration => super::Ast::g_JavaBodyAST_2e_ClassDeclaration(self.project_g_JavaBodyAST_2e_ClassDeclaration(source, &node)),
K_g_JavaBodyAST_2e_MethodDeclaration => super::Ast::g_JavaBodyAST_2e_MethodDeclaration(self.project_g_JavaBodyAST_2e_MethodDeclaration(source, &node)),
K_g_JavaBodyAST_2e_ConstructorDeclaration => super::Ast::g_JavaBodyAST_2e_ConstructorDeclaration(self.project_g_JavaBodyAST_2e_ConstructorDeclaration(source, &node)),
K_g_JavaBodyAST_2e_FieldDeclaration => super::Ast::g_JavaBodyAST_2e_FieldDeclaration(self.project_g_JavaBodyAST_2e_FieldDeclaration(source, &node)),
K_g_JavaBodyAST_2e_Parameter => super::Ast::g_JavaBodyAST_2e_Parameter(self.project_g_JavaBodyAST_2e_Parameter(source, &node)),
K_g_JavaBodyAST_2e_TypeRef => super::Ast::g_JavaBodyAST_2e_TypeRef(self.project_g_JavaBodyAST_2e_TypeRef(source, &node)),
K_g_JavaBodyAST_2e_Block => super::Ast::g_JavaBodyAST_2e_Block(self.project_g_JavaBodyAST_2e_Block(source, &node)),
K_g_JavaBodyAST_2e_IfStatement => super::Ast::g_JavaBodyAST_2e_IfStatement(self.project_g_JavaBodyAST_2e_IfStatement(source, &node)),
K_g_JavaBodyAST_2e_ReturnStatement => super::Ast::g_JavaBodyAST_2e_ReturnStatement(self.project_g_JavaBodyAST_2e_ReturnStatement(source, &node)),
K_g_JavaBodyAST_2e_ThrowStatement => super::Ast::g_JavaBodyAST_2e_ThrowStatement(self.project_g_JavaBodyAST_2e_ThrowStatement(source, &node)),
K_g_JavaBodyAST_2e_LocalVariable => super::Ast::g_JavaBodyAST_2e_LocalVariable(self.project_g_JavaBodyAST_2e_LocalVariable(source, &node)),
K_g_JavaBodyAST_2e_ExpressionStatement => super::Ast::g_JavaBodyAST_2e_ExpressionStatement(self.project_g_JavaBodyAST_2e_ExpressionStatement(source, &node)),
K_g_JavaBodyAST_2e_EmptyStatement => super::Ast::g_JavaBodyAST_2e_EmptyStatement(self.project_g_JavaBodyAST_2e_EmptyStatement(source, &node)),
K_g_JavaBodyAST_2e_Lambda => super::Ast::g_JavaBodyAST_2e_Lambda(self.project_g_JavaBodyAST_2e_Lambda(source, &node)),
K_g_JavaBodyAST_2e_Assignment => super::Ast::g_JavaBodyAST_2e_Assignment(self.project_g_JavaBodyAST_2e_Assignment(source, &node)),
K_g_JavaBodyAST_2e_Conditional => super::Ast::g_JavaBodyAST_2e_Conditional(self.project_g_JavaBodyAST_2e_Conditional(source, &node)),
K_g_JavaBodyAST_2e_BinaryExpr => super::Ast::g_JavaBodyAST_2e_BinaryExpr(self.project_g_JavaBodyAST_2e_BinaryExpr(source, &node)),
K_g_JavaBodyAST_2e_PrefixExpression => super::Ast::g_JavaBodyAST_2e_PrefixExpression(self.project_g_JavaBodyAST_2e_PrefixExpression(source, &node)),
K_g_JavaBodyAST_2e_Cast => super::Ast::g_JavaBodyAST_2e_Cast(self.project_g_JavaBodyAST_2e_Cast(source, &node)),
K_g_JavaBodyAST_2e_Postfix => super::Ast::g_JavaBodyAST_2e_Postfix(self.project_g_JavaBodyAST_2e_Postfix(source, &node)),
K_g_JavaBodyAST_2e_Selector => super::Ast::g_JavaBodyAST_2e_Selector(self.project_g_JavaBodyAST_2e_Selector(source, &node)),
K_g_JavaBodyAST_2e_Arguments => super::Ast::g_JavaBodyAST_2e_Arguments(self.project_g_JavaBodyAST_2e_Arguments(source, &node)),
K_g_JavaBodyAST_2e_Parenthesized => super::Ast::g_JavaBodyAST_2e_Parenthesized(self.project_g_JavaBodyAST_2e_Parenthesized(source, &node)),
K_g_JavaBodyAST_2e_ThisRef => super::Ast::g_JavaBodyAST_2e_ThisRef(self.project_g_JavaBodyAST_2e_ThisRef(source, &node)),
K_g_JavaBodyAST_2e_NewObject => super::Ast::g_JavaBodyAST_2e_NewObject(self.project_g_JavaBodyAST_2e_NewObject(source, &node)),
K_g_JavaBodyAST_2e_Call => super::Ast::g_JavaBodyAST_2e_Call(self.project_g_JavaBodyAST_2e_Call(source, &node)),
K_g_JavaBodyAST_2e_NameRef => super::Ast::g_JavaBodyAST_2e_NameRef(self.project_g_JavaBodyAST_2e_NameRef(source, &node)),
K_g_JavaBodyAST_2e_TextBlockLiteral => super::Ast::g_JavaBodyAST_2e_TextBlockLiteral(self.project_g_JavaBodyAST_2e_TextBlockLiteral(source, &node)),
K_g_JavaBodyAST_2e_StringLiteral => super::Ast::g_JavaBodyAST_2e_StringLiteral(self.project_g_JavaBodyAST_2e_StringLiteral(source, &node)),
K_g_JavaBodyAST_2e_CharLiteral => super::Ast::g_JavaBodyAST_2e_CharLiteral(self.project_g_JavaBodyAST_2e_CharLiteral(source, &node)),
K_g_JavaBodyAST_2e_NumberLiteral => super::Ast::g_JavaBodyAST_2e_NumberLiteral(self.project_g_JavaBodyAST_2e_NumberLiteral(source, &node)),
K_g_JavaBodyAST_2e_BooleanLiteral => super::Ast::g_JavaBodyAST_2e_BooleanLiteral(self.project_g_JavaBodyAST_2e_BooleanLiteral(source, &node)),
K_g_JavaBodyAST_2e_NullLiteral => super::Ast::g_JavaBodyAST_2e_NullLiteral(self.project_g_JavaBodyAST_2e_NullLiteral(source, &node)),
_ => unreachable!("unknown AST node kind"), } }
fn project_g_JavaBodyAST_2e_CompilationUnit(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_CompilationUnit { let f = &self.slots[node.a as usize..node.a as usize + 4]; super::g_JavaBodyAST_2e_CompilationUnit { span: span_of(node), node_id: node.node_id as usize,
g_imports: self.list_at(f[0], f[1]).iter().map(|&v| self.project(source, v)).collect(),
g_classes: self.list_at(f[2], f[3]).iter().map(|&v| self.project(source, v)).collect(),
} }
fn project_g_JavaBodyAST_2e_ImportDeclaration(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_ImportDeclaration { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_JavaBodyAST_2e_ImportDeclaration { span: span_of(node), node_id: node.node_id as usize,
g_name: self.text_in(source, f[0]).to_owned(),
g_wildcard: { let v = f[1]; (v != NONE).then(|| self.text_in(source, v).to_owned()) },
} }
fn project_g_JavaBodyAST_2e_ClassDeclaration(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_ClassDeclaration { let f = &self.slots[node.a as usize..node.a as usize + 5]; super::g_JavaBodyAST_2e_ClassDeclaration { span: span_of(node), node_id: node.node_id as usize,
g_modifiers: self.list_at(f[0], f[1]).iter().map(|&v| self.text_in(source, v).to_owned()).collect(),
g_name: self.text_in(source, f[2]).to_owned(),
g_members: self.list_at(f[3], f[4]).iter().map(|&v| self.project(source, v)).collect(),
} }
fn project_g_JavaBodyAST_2e_MethodDeclaration(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_MethodDeclaration { let f = &self.slots[node.a as usize..node.a as usize + 8]; super::g_JavaBodyAST_2e_MethodDeclaration { span: span_of(node), node_id: node.node_id as usize,
g_modifiers: self.list_at(f[0], f[1]).iter().map(|&v| self.text_in(source, v).to_owned()).collect(),
g_type: Box::new(self.project(source, f[2])),
g_name: self.text_in(source, f[3]).to_owned(),
g_parameters: self.list_at(f[4], f[5]).iter().map(|&v| self.project(source, v)).collect(),
g_throws: { let v = f[6]; (v != NONE).then(|| self.text_in(source, v).to_owned()) },
g_body: Box::new(self.project(source, f[7])),
} }
fn project_g_JavaBodyAST_2e_ConstructorDeclaration(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_ConstructorDeclaration { let f = &self.slots[node.a as usize..node.a as usize + 4]; super::g_JavaBodyAST_2e_ConstructorDeclaration { span: span_of(node), node_id: node.node_id as usize,
g_modifiers: self.list_at(f[0], f[1]).iter().map(|&v| self.text_in(source, v).to_owned()).collect(),
g_name: self.text_in(source, f[2]).to_owned(),
g_body: Box::new(self.project(source, f[3])),
} }
fn project_g_JavaBodyAST_2e_FieldDeclaration(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_FieldDeclaration { let f = &self.slots[node.a as usize..node.a as usize + 5]; super::g_JavaBodyAST_2e_FieldDeclaration { span: span_of(node), node_id: node.node_id as usize,
g_modifiers: self.list_at(f[0], f[1]).iter().map(|&v| self.text_in(source, v).to_owned()).collect(),
g_type: Box::new(self.project(source, f[2])),
g_name: self.text_in(source, f[3]).to_owned(),
g_value: { let v = f[4]; (v != NONE).then(|| Box::new(self.project(source, v))) },
} }
fn project_g_JavaBodyAST_2e_Parameter(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_Parameter { let f = &self.slots[node.a as usize..node.a as usize + 3]; super::g_JavaBodyAST_2e_Parameter { span: span_of(node), node_id: node.node_id as usize,
g_final: { let v = f[0]; (v != NONE).then(|| self.text_in(source, v).to_owned()) },
g_type: Box::new(self.project(source, f[1])),
g_name: self.text_in(source, f[2]).to_owned(),
} }
fn project_g_JavaBodyAST_2e_TypeRef(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_TypeRef { let f = &self.slots[node.a as usize..node.a as usize + 3]; super::g_JavaBodyAST_2e_TypeRef { span: span_of(node), node_id: node.node_id as usize,
g_name: self.text_in(source, f[0]).to_owned(),
g_dims: self.list_at(f[1], f[2]).iter().map(|&v| self.text_in(source, v).to_owned()).collect(),
} }
fn project_g_JavaBodyAST_2e_Block(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_Block { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_JavaBodyAST_2e_Block { span: span_of(node), node_id: node.node_id as usize,
g_statements: self.list_at(f[0], f[1]).iter().map(|&v| self.project(source, v)).collect(),
} }
fn project_g_JavaBodyAST_2e_IfStatement(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_IfStatement { let f = &self.slots[node.a as usize..node.a as usize + 3]; super::g_JavaBodyAST_2e_IfStatement { span: span_of(node), node_id: node.node_id as usize,
g_condition: Box::new(self.project(source, f[0])),
g_then: Box::new(self.project(source, f[1])),
g_otherwise: { let v = f[2]; (v != NONE).then(|| Box::new(self.project(source, v))) },
} }
fn project_g_JavaBodyAST_2e_ReturnStatement(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_ReturnStatement { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_JavaBodyAST_2e_ReturnStatement { span: span_of(node), node_id: node.node_id as usize,
g_keyword: self.text_in(source, f[0]).to_owned(),
g_value: { let v = f[1]; (v != NONE).then(|| Box::new(self.project(source, v))) },
} }
fn project_g_JavaBodyAST_2e_ThrowStatement(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_ThrowStatement { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_JavaBodyAST_2e_ThrowStatement { span: span_of(node), node_id: node.node_id as usize,
g_value: Box::new(self.project(source, f[0])),
} }
fn project_g_JavaBodyAST_2e_LocalVariable(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_LocalVariable { let f = &self.slots[node.a as usize..node.a as usize + 4]; super::g_JavaBodyAST_2e_LocalVariable { span: span_of(node), node_id: node.node_id as usize,
g_final: { let v = f[0]; (v != NONE).then(|| self.text_in(source, v).to_owned()) },
g_type: Box::new(self.project(source, f[1])),
g_name: self.text_in(source, f[2]).to_owned(),
g_value: { let v = f[3]; (v != NONE).then(|| Box::new(self.project(source, v))) },
} }
fn project_g_JavaBodyAST_2e_ExpressionStatement(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_ExpressionStatement { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_JavaBodyAST_2e_ExpressionStatement { span: span_of(node), node_id: node.node_id as usize,
g_expression: Box::new(self.project(source, f[0])),
} }
fn project_g_JavaBodyAST_2e_EmptyStatement(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_EmptyStatement { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_JavaBodyAST_2e_EmptyStatement { span: span_of(node), node_id: node.node_id as usize,
g_semicolon: self.text_in(source, f[0]).to_owned(),
} }
fn project_g_JavaBodyAST_2e_Lambda(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_Lambda { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_JavaBodyAST_2e_Lambda { span: span_of(node), node_id: node.node_id as usize,
g_parameter: self.text_in(source, f[0]).to_owned(),
g_body: Box::new(self.project(source, f[1])),
} }
fn project_g_JavaBodyAST_2e_Assignment(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_Assignment { let f = &self.slots[node.a as usize..node.a as usize + 3]; super::g_JavaBodyAST_2e_Assignment { span: span_of(node), node_id: node.node_id as usize,
g_target: Box::new(self.project(source, f[0])),
g_op: self.text_in(source, f[1]).to_owned(),
g_value: Box::new(self.project(source, f[2])),
} }
fn project_g_JavaBodyAST_2e_Conditional(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_Conditional { let f = &self.slots[node.a as usize..node.a as usize + 3]; super::g_JavaBodyAST_2e_Conditional { span: span_of(node), node_id: node.node_id as usize,
g_condition: Box::new(self.project(source, f[0])),
g_then: { let v = f[1]; (v != NONE).then(|| Box::new(self.project(source, v))) },
g_otherwise: { let v = f[2]; (v != NONE).then(|| Box::new(self.project(source, v))) },
} }
fn project_g_JavaBodyAST_2e_BinaryExpr(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_BinaryExpr { let f = &self.slots[node.a as usize..node.a as usize + 5]; super::g_JavaBodyAST_2e_BinaryExpr { span: span_of(node), node_id: node.node_id as usize,
g_left: { let v = f[0]; (v != NONE).then(|| Box::new(self.project(source, v))) },
g_op: self.list_at(f[1], f[2]).iter().map(|&v| self.text_in(source, v).to_owned()).collect(),
g_right: self.list_at(f[3], f[4]).iter().map(|&v| self.project(source, v)).collect(),
} }
fn project_g_JavaBodyAST_2e_PrefixExpression(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_PrefixExpression { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_JavaBodyAST_2e_PrefixExpression { span: span_of(node), node_id: node.node_id as usize,
g_op: self.text_in(source, f[0]).to_owned(),
g_operand: Box::new(self.project(source, f[1])),
} }
fn project_g_JavaBodyAST_2e_Cast(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_Cast { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_JavaBodyAST_2e_Cast { span: span_of(node), node_id: node.node_id as usize,
g_type: self.text_in(source, f[0]).to_owned(),
g_value: Box::new(self.project(source, f[1])),
} }
fn project_g_JavaBodyAST_2e_Postfix(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_Postfix { let f = &self.slots[node.a as usize..node.a as usize + 4]; super::g_JavaBodyAST_2e_Postfix { span: span_of(node), node_id: node.node_id as usize,
g_primary: Box::new(self.project(source, f[0])),
g_selectors: self.list_at(f[1], f[2]).iter().map(|&v| self.project(source, v)).collect(),
g_suffix: { let v = f[3]; (v != NONE).then(|| self.text_in(source, v).to_owned()) },
} }
fn project_g_JavaBodyAST_2e_Selector(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_Selector { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_JavaBodyAST_2e_Selector { span: span_of(node), node_id: node.node_id as usize,
g_name: self.text_in(source, f[0]).to_owned(),
g_arguments: { let v = f[1]; (v != NONE).then(|| Box::new(self.project(source, v))) },
} }
fn project_g_JavaBodyAST_2e_Arguments(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_Arguments { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_JavaBodyAST_2e_Arguments { span: span_of(node), node_id: node.node_id as usize,
g_values: self.list_at(f[0], f[1]).iter().map(|&v| self.project(source, v)).collect(),
} }
fn project_g_JavaBodyAST_2e_Parenthesized(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_Parenthesized { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_JavaBodyAST_2e_Parenthesized { span: span_of(node), node_id: node.node_id as usize,
g_value: Box::new(self.project(source, f[0])),
} }
fn project_g_JavaBodyAST_2e_ThisRef(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_ThisRef { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_JavaBodyAST_2e_ThisRef { span: span_of(node), node_id: node.node_id as usize,
g_keyword: self.text_in(source, f[0]).to_owned(),
} }
fn project_g_JavaBodyAST_2e_NewObject(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_NewObject { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_JavaBodyAST_2e_NewObject { span: span_of(node), node_id: node.node_id as usize,
g_type: self.text_in(source, f[0]).to_owned(),
g_arguments: Box::new(self.project(source, f[1])),
} }
fn project_g_JavaBodyAST_2e_Call(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_Call { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_JavaBodyAST_2e_Call { span: span_of(node), node_id: node.node_id as usize,
g_name: self.text_in(source, f[0]).to_owned(),
g_arguments: Box::new(self.project(source, f[1])),
} }
fn project_g_JavaBodyAST_2e_NameRef(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_NameRef { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_JavaBodyAST_2e_NameRef { span: span_of(node), node_id: node.node_id as usize,
g_name: self.text_in(source, f[0]).to_owned(),
} }
fn project_g_JavaBodyAST_2e_TextBlockLiteral(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_TextBlockLiteral { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_JavaBodyAST_2e_TextBlockLiteral { span: span_of(node), node_id: node.node_id as usize,
g_text: self.text_in(source, f[0]).to_owned(),
} }
fn project_g_JavaBodyAST_2e_StringLiteral(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_StringLiteral { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_JavaBodyAST_2e_StringLiteral { span: span_of(node), node_id: node.node_id as usize,
g_text: self.text_in(source, f[0]).to_owned(),
} }
fn project_g_JavaBodyAST_2e_CharLiteral(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_CharLiteral { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_JavaBodyAST_2e_CharLiteral { span: span_of(node), node_id: node.node_id as usize,
g_text: self.text_in(source, f[0]).to_owned(),
} }
fn project_g_JavaBodyAST_2e_NumberLiteral(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_NumberLiteral { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_JavaBodyAST_2e_NumberLiteral { span: span_of(node), node_id: node.node_id as usize,
g_text: self.text_in(source, f[0]).to_owned(),
} }
fn project_g_JavaBodyAST_2e_BooleanLiteral(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_BooleanLiteral { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_JavaBodyAST_2e_BooleanLiteral { span: span_of(node), node_id: node.node_id as usize,
g_text: self.text_in(source, f[0]).to_owned(),
} }
fn project_g_JavaBodyAST_2e_NullLiteral(&self, source: &str, node: &TreeNode) -> super::g_JavaBodyAST_2e_NullLiteral { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_JavaBodyAST_2e_NullLiteral { span: span_of(node), node_id: node.node_id as usize,
g_text: self.text_in(source, f[0]).to_owned(),
} }
}
impl AstTree {
#[doc(hidden)] pub fn collect_value_spans(&self, source: &str, id: u32, path: &mut String, out: &mut Vec<ValueSpan>) { let _ = &source; let node = self.nodes[id as usize]; match node.kind { KIND_TEXT => out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: Some(self.text_in(source, id).to_owned()) }), KIND_NULL => {},
K_g_JavaBodyAST_2e_CompilationUnit => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/imports"); for (i, &v) in self.items(id, 0).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/classes"); for (i, &v) in self.items(id, 2).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
},
K_g_JavaBodyAST_2e_ImportDeclaration => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/wildcard"); let v = self.slot(id, 1); if v != NONE { self.text_value_span(source, v, path, out); } path.truncate(len); }
},
K_g_JavaBodyAST_2e_ClassDeclaration => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/modifiers"); for (i, &v) in self.items(id, 0).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.text_value_span(source, v, path, out); path.truncate(len); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 2), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/members"); for (i, &v) in self.items(id, 3).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
},
K_g_JavaBodyAST_2e_MethodDeclaration => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/modifiers"); for (i, &v) in self.items(id, 0).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.text_value_span(source, v, path, out); path.truncate(len); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/type"); self.collect_value_spans(source, self.slot(id, 2), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 3), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/parameters"); for (i, &v) in self.items(id, 4).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/throws"); let v = self.slot(id, 6); if v != NONE { self.text_value_span(source, v, path, out); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/body"); self.collect_value_spans(source, self.slot(id, 7), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_ConstructorDeclaration => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/modifiers"); for (i, &v) in self.items(id, 0).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.text_value_span(source, v, path, out); path.truncate(len); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 2), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/body"); self.collect_value_spans(source, self.slot(id, 3), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_FieldDeclaration => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/modifiers"); for (i, &v) in self.items(id, 0).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.text_value_span(source, v, path, out); path.truncate(len); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/type"); self.collect_value_spans(source, self.slot(id, 2), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 3), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/value"); let v = self.slot(id, 4); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
},
K_g_JavaBodyAST_2e_Parameter => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/final"); let v = self.slot(id, 0); if v != NONE { self.text_value_span(source, v, path, out); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/type"); self.collect_value_spans(source, self.slot(id, 1), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 2), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_TypeRef => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/dims"); for (i, &v) in self.items(id, 1).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.text_value_span(source, v, path, out); path.truncate(len); } path.truncate(len); }
},
K_g_JavaBodyAST_2e_Block => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/statements"); for (i, &v) in self.items(id, 0).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
},
K_g_JavaBodyAST_2e_IfStatement => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/condition"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/then"); self.collect_value_spans(source, self.slot(id, 1), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/otherwise"); let v = self.slot(id, 2); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
},
K_g_JavaBodyAST_2e_ReturnStatement => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/keyword"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/value"); let v = self.slot(id, 1); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
},
K_g_JavaBodyAST_2e_ThrowStatement => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/value"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_LocalVariable => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/final"); let v = self.slot(id, 0); if v != NONE { self.text_value_span(source, v, path, out); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/type"); self.collect_value_spans(source, self.slot(id, 1), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 2), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/value"); let v = self.slot(id, 3); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
},
K_g_JavaBodyAST_2e_ExpressionStatement => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/expression"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_EmptyStatement => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/semicolon"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_Lambda => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/parameter"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/body"); self.collect_value_spans(source, self.slot(id, 1), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_Assignment => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/target"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/op"); self.text_value_span(source, self.slot(id, 1), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/value"); self.collect_value_spans(source, self.slot(id, 2), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_Conditional => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/condition"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/then"); let v = self.slot(id, 1); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/otherwise"); let v = self.slot(id, 2); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
},
K_g_JavaBodyAST_2e_BinaryExpr => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/left"); let v = self.slot(id, 0); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/op"); for (i, &v) in self.items(id, 1).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.text_value_span(source, v, path, out); path.truncate(len); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/right"); for (i, &v) in self.items(id, 3).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
},
K_g_JavaBodyAST_2e_PrefixExpression => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/op"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/operand"); self.collect_value_spans(source, self.slot(id, 1), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_Cast => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/type"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/value"); self.collect_value_spans(source, self.slot(id, 1), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_Postfix => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/primary"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/selectors"); for (i, &v) in self.items(id, 1).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/suffix"); let v = self.slot(id, 3); if v != NONE { self.text_value_span(source, v, path, out); } path.truncate(len); }
},
K_g_JavaBodyAST_2e_Selector => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/arguments"); let v = self.slot(id, 1); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
},
K_g_JavaBodyAST_2e_Arguments => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/values"); for (i, &v) in self.items(id, 0).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
},
K_g_JavaBodyAST_2e_Parenthesized => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/value"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_ThisRef => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/keyword"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_NewObject => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/type"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/arguments"); self.collect_value_spans(source, self.slot(id, 1), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_Call => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/arguments"); self.collect_value_spans(source, self.slot(id, 1), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_NameRef => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_TextBlockLiteral => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/text"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_StringLiteral => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/text"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_CharLiteral => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/text"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_NumberLiteral => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/text"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_BooleanLiteral => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/text"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
},
K_g_JavaBodyAST_2e_NullLiteral => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/text"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
},
_ => unreachable!("unknown AST node kind"), } }
}
#[cfg(feature="json")] impl AstTree {
/// 根の canonical JSON（所有 `Ast::canonical_json` と byte 一致）。
pub fn canonical_json(&self) -> Option<String> { self.root().map(|root| serde_json::to_string(&root.canonical_value()).expect("finite canonical AST")) }
}
#[cfg(feature="json")] impl<'t> NodeRef<'t> {
pub fn canonical_value(&self) -> serde_json::Value { let (tree, id) = (self.tree, self.id); let node = tree.nodes[id as usize]; let text = |v: u32| tree.text_in(&tree.source, v); let value = |v: u32| NodeRef { tree, id: v }.canonical_value(); let _ = (&text, &value); match node.kind { KIND_TEXT => serde_json::Value::String(text(id).to_owned()), KIND_NULL => serde_json::Value::Null,
K_g_JavaBodyAST_2e_CompilationUnit => serde_json::json!({"fields":{
"classes":(tree.items(id, 2).iter().map(|&v| value(v)).collect::<Vec<_>>()),
"imports":(tree.items(id, 0).iter().map(|&v| value(v)).collect::<Vec<_>>()),
},"span":span_of(&node),"type":"CompilationUnit"}),
K_g_JavaBodyAST_2e_ImportDeclaration => serde_json::json!({"fields":{
"name":(text(tree.slot(id, 0))),
"wildcard":({ let v = tree.slot(id, 1); (v != NONE).then(|| text(v)) }),
},"span":span_of(&node),"type":"ImportDeclaration"}),
K_g_JavaBodyAST_2e_ClassDeclaration => serde_json::json!({"fields":{
"members":(tree.items(id, 3).iter().map(|&v| value(v)).collect::<Vec<_>>()),
"modifiers":(tree.items(id, 0).iter().map(|&v| text(v)).collect::<Vec<_>>()),
"name":(text(tree.slot(id, 2))),
},"span":span_of(&node),"type":"ClassDeclaration"}),
K_g_JavaBodyAST_2e_MethodDeclaration => serde_json::json!({"fields":{
"body":(value(tree.slot(id, 7))),
"modifiers":(tree.items(id, 0).iter().map(|&v| text(v)).collect::<Vec<_>>()),
"name":(text(tree.slot(id, 3))),
"parameters":(tree.items(id, 4).iter().map(|&v| value(v)).collect::<Vec<_>>()),
"throws":({ let v = tree.slot(id, 6); (v != NONE).then(|| text(v)) }),
"type":(value(tree.slot(id, 2))),
},"span":span_of(&node),"type":"MethodDeclaration"}),
K_g_JavaBodyAST_2e_ConstructorDeclaration => serde_json::json!({"fields":{
"body":(value(tree.slot(id, 3))),
"modifiers":(tree.items(id, 0).iter().map(|&v| text(v)).collect::<Vec<_>>()),
"name":(text(tree.slot(id, 2))),
},"span":span_of(&node),"type":"ConstructorDeclaration"}),
K_g_JavaBodyAST_2e_FieldDeclaration => serde_json::json!({"fields":{
"modifiers":(tree.items(id, 0).iter().map(|&v| text(v)).collect::<Vec<_>>()),
"name":(text(tree.slot(id, 3))),
"type":(value(tree.slot(id, 2))),
"value":({ let v = tree.slot(id, 4); (v != NONE).then(|| value(v)) }),
},"span":span_of(&node),"type":"FieldDeclaration"}),
K_g_JavaBodyAST_2e_Parameter => serde_json::json!({"fields":{
"final":({ let v = tree.slot(id, 0); (v != NONE).then(|| text(v)) }),
"name":(text(tree.slot(id, 2))),
"type":(value(tree.slot(id, 1))),
},"span":span_of(&node),"type":"Parameter"}),
K_g_JavaBodyAST_2e_TypeRef => serde_json::json!({"fields":{
"dims":(tree.items(id, 1).iter().map(|&v| text(v)).collect::<Vec<_>>()),
"name":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"TypeRef"}),
K_g_JavaBodyAST_2e_Block => serde_json::json!({"fields":{
"statements":(tree.items(id, 0).iter().map(|&v| value(v)).collect::<Vec<_>>()),
},"span":span_of(&node),"type":"Block"}),
K_g_JavaBodyAST_2e_IfStatement => serde_json::json!({"fields":{
"condition":(value(tree.slot(id, 0))),
"otherwise":({ let v = tree.slot(id, 2); (v != NONE).then(|| value(v)) }),
"then":(value(tree.slot(id, 1))),
},"span":span_of(&node),"type":"IfStatement"}),
K_g_JavaBodyAST_2e_ReturnStatement => serde_json::json!({"fields":{
"keyword":(text(tree.slot(id, 0))),
"value":({ let v = tree.slot(id, 1); (v != NONE).then(|| value(v)) }),
},"span":span_of(&node),"type":"ReturnStatement"}),
K_g_JavaBodyAST_2e_ThrowStatement => serde_json::json!({"fields":{
"value":(value(tree.slot(id, 0))),
},"span":span_of(&node),"type":"ThrowStatement"}),
K_g_JavaBodyAST_2e_LocalVariable => serde_json::json!({"fields":{
"final":({ let v = tree.slot(id, 0); (v != NONE).then(|| text(v)) }),
"name":(text(tree.slot(id, 2))),
"type":(value(tree.slot(id, 1))),
"value":({ let v = tree.slot(id, 3); (v != NONE).then(|| value(v)) }),
},"span":span_of(&node),"type":"LocalVariable"}),
K_g_JavaBodyAST_2e_ExpressionStatement => serde_json::json!({"fields":{
"expression":(value(tree.slot(id, 0))),
},"span":span_of(&node),"type":"ExpressionStatement"}),
K_g_JavaBodyAST_2e_EmptyStatement => serde_json::json!({"fields":{
"semicolon":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"EmptyStatement"}),
K_g_JavaBodyAST_2e_Lambda => serde_json::json!({"fields":{
"body":(value(tree.slot(id, 1))),
"parameter":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"Lambda"}),
K_g_JavaBodyAST_2e_Assignment => serde_json::json!({"fields":{
"op":(text(tree.slot(id, 1))),
"target":(value(tree.slot(id, 0))),
"value":(value(tree.slot(id, 2))),
},"span":span_of(&node),"type":"Assignment"}),
K_g_JavaBodyAST_2e_Conditional => serde_json::json!({"fields":{
"condition":(value(tree.slot(id, 0))),
"otherwise":({ let v = tree.slot(id, 2); (v != NONE).then(|| value(v)) }),
"then":({ let v = tree.slot(id, 1); (v != NONE).then(|| value(v)) }),
},"span":span_of(&node),"type":"Conditional"}),
K_g_JavaBodyAST_2e_BinaryExpr => serde_json::json!({"fields":{
"left":({ let v = tree.slot(id, 0); (v != NONE).then(|| value(v)) }),
"op":(tree.items(id, 1).iter().map(|&v| text(v)).collect::<Vec<_>>()),
"right":(tree.items(id, 3).iter().map(|&v| value(v)).collect::<Vec<_>>()),
},"span":span_of(&node),"type":"BinaryExpr"}),
K_g_JavaBodyAST_2e_PrefixExpression => serde_json::json!({"fields":{
"op":(text(tree.slot(id, 0))),
"operand":(value(tree.slot(id, 1))),
},"span":span_of(&node),"type":"PrefixExpression"}),
K_g_JavaBodyAST_2e_Cast => serde_json::json!({"fields":{
"type":(text(tree.slot(id, 0))),
"value":(value(tree.slot(id, 1))),
},"span":span_of(&node),"type":"Cast"}),
K_g_JavaBodyAST_2e_Postfix => serde_json::json!({"fields":{
"primary":(value(tree.slot(id, 0))),
"selectors":(tree.items(id, 1).iter().map(|&v| value(v)).collect::<Vec<_>>()),
"suffix":({ let v = tree.slot(id, 3); (v != NONE).then(|| text(v)) }),
},"span":span_of(&node),"type":"Postfix"}),
K_g_JavaBodyAST_2e_Selector => serde_json::json!({"fields":{
"arguments":({ let v = tree.slot(id, 1); (v != NONE).then(|| value(v)) }),
"name":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"Selector"}),
K_g_JavaBodyAST_2e_Arguments => serde_json::json!({"fields":{
"values":(tree.items(id, 0).iter().map(|&v| value(v)).collect::<Vec<_>>()),
},"span":span_of(&node),"type":"Arguments"}),
K_g_JavaBodyAST_2e_Parenthesized => serde_json::json!({"fields":{
"value":(value(tree.slot(id, 0))),
},"span":span_of(&node),"type":"Parenthesized"}),
K_g_JavaBodyAST_2e_ThisRef => serde_json::json!({"fields":{
"keyword":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"ThisRef"}),
K_g_JavaBodyAST_2e_NewObject => serde_json::json!({"fields":{
"arguments":(value(tree.slot(id, 1))),
"type":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"NewObject"}),
K_g_JavaBodyAST_2e_Call => serde_json::json!({"fields":{
"arguments":(value(tree.slot(id, 1))),
"name":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"Call"}),
K_g_JavaBodyAST_2e_NameRef => serde_json::json!({"fields":{
"name":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"NameRef"}),
K_g_JavaBodyAST_2e_TextBlockLiteral => serde_json::json!({"fields":{
"text":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"TextBlockLiteral"}),
K_g_JavaBodyAST_2e_StringLiteral => serde_json::json!({"fields":{
"text":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"StringLiteral"}),
K_g_JavaBodyAST_2e_CharLiteral => serde_json::json!({"fields":{
"text":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"CharLiteral"}),
K_g_JavaBodyAST_2e_NumberLiteral => serde_json::json!({"fields":{
"text":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"NumberLiteral"}),
K_g_JavaBodyAST_2e_BooleanLiteral => serde_json::json!({"fields":{
"text":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"BooleanLiteral"}),
K_g_JavaBodyAST_2e_NullLiteral => serde_json::json!({"fields":{
"text":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"NullLiteral"}),
_ => unreachable!("unknown AST node kind"), } }
}
}
