//! 採用結果だけから構築する AST。数値 capture は字句 String。
#![allow(non_camel_case_types, non_snake_case)]
use super::api::Span;
#[derive(Clone,Debug,PartialEq)]
pub enum Ast { Text(String), Null,
g_TinyExpressionNeutralAST_2e_Formula(g_TinyExpressionNeutralAST_2e_Formula),
g_TinyExpressionNeutralAST_2e_CodeBlock(g_TinyExpressionNeutralAST_2e_CodeBlock),
g_TinyExpressionNeutralAST_2e_Import(g_TinyExpressionNeutralAST_2e_Import),
g_TinyExpressionNeutralAST_2e_QualifiedName(g_TinyExpressionNeutralAST_2e_QualifiedName),
g_TinyExpressionNeutralAST_2e_TypeRef(g_TinyExpressionNeutralAST_2e_TypeRef),
g_TinyExpressionNeutralAST_2e_VariableDeclaration(g_TinyExpressionNeutralAST_2e_VariableDeclaration),
g_TinyExpressionNeutralAST_2e_OnlyIfAbsent(g_TinyExpressionNeutralAST_2e_OnlyIfAbsent),
g_TinyExpressionNeutralAST_2e_Annotation(g_TinyExpressionNeutralAST_2e_Annotation),
g_TinyExpressionNeutralAST_2e_AnnotationParameter(g_TinyExpressionNeutralAST_2e_AnnotationParameter),
g_TinyExpressionNeutralAST_2e_MethodDeclaration(g_TinyExpressionNeutralAST_2e_MethodDeclaration),
g_TinyExpressionNeutralAST_2e_MethodParameters(g_TinyExpressionNeutralAST_2e_MethodParameters),
g_TinyExpressionNeutralAST_2e_MethodParameter(g_TinyExpressionNeutralAST_2e_MethodParameter),
g_TinyExpressionNeutralAST_2e_Or(g_TinyExpressionNeutralAST_2e_Or),
g_TinyExpressionNeutralAST_2e_And(g_TinyExpressionNeutralAST_2e_And),
g_TinyExpressionNeutralAST_2e_Xor(g_TinyExpressionNeutralAST_2e_Xor),
g_TinyExpressionNeutralAST_2e_Comparison(g_TinyExpressionNeutralAST_2e_Comparison),
g_TinyExpressionNeutralAST_2e_Membership(g_TinyExpressionNeutralAST_2e_Membership),
g_TinyExpressionNeutralAST_2e_Additive(g_TinyExpressionNeutralAST_2e_Additive),
g_TinyExpressionNeutralAST_2e_Multiplicative(g_TinyExpressionNeutralAST_2e_Multiplicative),
g_TinyExpressionNeutralAST_2e_Postfix(g_TinyExpressionNeutralAST_2e_Postfix),
g_TinyExpressionNeutralAST_2e_Slice(g_TinyExpressionNeutralAST_2e_Slice),
g_TinyExpressionNeutralAST_2e_MemberCall(g_TinyExpressionNeutralAST_2e_MemberCall),
g_TinyExpressionNeutralAST_2e_Numeral(g_TinyExpressionNeutralAST_2e_Numeral),
g_TinyExpressionNeutralAST_2e_Text(g_TinyExpressionNeutralAST_2e_Text),
g_TinyExpressionNeutralAST_2e_Variable(g_TinyExpressionNeutralAST_2e_Variable),
g_TinyExpressionNeutralAST_2e_Cast(g_TinyExpressionNeutralAST_2e_Cast),
g_TinyExpressionNeutralAST_2e_Paren(g_TinyExpressionNeutralAST_2e_Paren),
g_TinyExpressionNeutralAST_2e_If(g_TinyExpressionNeutralAST_2e_If),
g_TinyExpressionNeutralAST_2e_Match(g_TinyExpressionNeutralAST_2e_Match),
g_TinyExpressionNeutralAST_2e_Case(g_TinyExpressionNeutralAST_2e_Case),
g_TinyExpressionNeutralAST_2e_Default(g_TinyExpressionNeutralAST_2e_Default),
g_TinyExpressionNeutralAST_2e_CaseValue(g_TinyExpressionNeutralAST_2e_CaseValue),
g_TinyExpressionNeutralAST_2e_Function(g_TinyExpressionNeutralAST_2e_Function),
g_TinyExpressionNeutralAST_2e_Name(g_TinyExpressionNeutralAST_2e_Name),
g_TinyExpressionNeutralAST_2e_External(g_TinyExpressionNeutralAST_2e_External),
g_TinyExpressionNeutralAST_2e_Call(g_TinyExpressionNeutralAST_2e_Call),
g_TinyExpressionNeutralAST_2e_Arguments(g_TinyExpressionNeutralAST_2e_Arguments),
g_TinyExpressionNeutralAST_2e_Argument(g_TinyExpressionNeutralAST_2e_Argument),
}
pub type g_TinyExpressionNeutralAST = Ast;
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Formula { pub span:Span, pub node_id:usize,
pub g_codeBlocks: Vec<Ast>,
pub g_imports: Vec<Ast>,
pub g_declarations: Vec<Ast>,
pub g_annotations: Vec<Ast>,
pub g_expression: Box<Ast>,
pub g_methods: Vec<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_CodeBlock { pub span:Span, pub node_id:usize,
pub g_source: String,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Import { pub span:Span, pub node_id:usize,
pub g_className: Box<Ast>,
pub g_method: Option<String>,
pub g_alias: String,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_QualifiedName { pub span:Span, pub node_id:usize,
pub g_head: String,
pub g_tail: Vec<String>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_TypeRef { pub span:Span, pub node_id:usize,
pub g_explicit: Option<String>,
pub g_name: String,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_VariableDeclaration { pub span:Span, pub node_id:usize,
pub g_name: String,
pub g_type: Option<Box<Ast>>,
pub g_onlyIfAbsent: Option<Box<Ast>>,
pub g_value: Option<Box<Ast>>,
pub g_description: Option<String>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_OnlyIfAbsent { pub span:Span, pub node_id:usize,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Annotation { pub span:Span, pub node_id:usize,
pub g_name: String,
pub g_parameters: Vec<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_AnnotationParameter { pub span:Span, pub node_id:usize,
pub g_name: String,
pub g_value: Box<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_MethodDeclaration { pub span:Span, pub node_id:usize,
pub g_type: String,
pub g_name: String,
pub g_parameters: Option<Box<Ast>>,
pub g_expression: Box<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_MethodParameters { pub span:Span, pub node_id:usize,
pub g_values: Vec<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_MethodParameter { pub span:Span, pub node_id:usize,
pub g_name: String,
pub g_type: Option<String>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Or { pub span:Span, pub node_id:usize,
pub g_left: Box<Ast>,
pub g_op: Vec<String>,
pub g_right: Vec<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_And { pub span:Span, pub node_id:usize,
pub g_left: Box<Ast>,
pub g_op: Vec<String>,
pub g_right: Vec<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Xor { pub span:Span, pub node_id:usize,
pub g_left: Box<Ast>,
pub g_op: Vec<String>,
pub g_right: Vec<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Comparison { pub span:Span, pub node_id:usize,
pub g_left: Box<Ast>,
pub g_op: Option<String>,
pub g_right: Option<Box<Ast>>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Membership { pub span:Span, pub node_id:usize,
pub g_value: Box<Ast>,
pub g_candidates: Option<Box<Ast>>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Additive { pub span:Span, pub node_id:usize,
pub g_left: Box<Ast>,
pub g_op: Vec<String>,
pub g_right: Vec<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Multiplicative { pub span:Span, pub node_id:usize,
pub g_left: Box<Ast>,
pub g_op: Vec<String>,
pub g_right: Vec<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Postfix { pub span:Span, pub node_id:usize,
pub g_base: Box<Ast>,
pub g_suffixes: Vec<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Slice { pub span:Span, pub node_id:usize,
pub g_start: Option<Box<Ast>>,
pub g_end: Option<Box<Ast>>,
pub g_step: Option<Box<Ast>>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_MemberCall { pub span:Span, pub node_id:usize,
pub g_name: String,
pub g_args: Option<Box<Ast>>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Numeral { pub span:Span, pub node_id:usize,
pub g_text: String,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Text { pub span:Span, pub node_id:usize,
pub g_text: String,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Variable { pub span:Span, pub node_id:usize,
pub g_name: String,
pub g_type: Option<Box<Ast>>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Cast { pub span:Span, pub node_id:usize,
pub g_name: String,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Paren { pub span:Span, pub node_id:usize,
pub g_value: Box<Ast>,
pub g_thenExpr: Option<Box<Ast>>,
pub g_elseExpr: Option<Box<Ast>>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_If { pub span:Span, pub node_id:usize,
pub g_condition: Box<Ast>,
pub g_thenExpr: Box<Ast>,
pub g_elseExpr: Box<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Match { pub span:Span, pub node_id:usize,
pub g_cases: Vec<Ast>,
pub g_defaultCase: Box<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Case { pub span:Span, pub node_id:usize,
pub g_condition: Box<Ast>,
pub g_value: Box<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Default { pub span:Span, pub node_id:usize,
pub g_value: Box<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_CaseValue { pub span:Span, pub node_id:usize,
pub g_value: Box<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Function { pub span:Span, pub node_id:usize,
pub g_name: String,
pub g_args: Option<Box<Ast>>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Name { pub span:Span, pub node_id:usize,
pub g_text: String,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_External { pub span:Span, pub node_id:usize,
pub g_type: Option<String>,
pub g_className: Option<Box<Ast>>,
pub g_name: String,
pub g_args: Option<Box<Ast>>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Call { pub span:Span, pub node_id:usize,
pub g_name: String,
pub g_args: Option<Box<Ast>>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Arguments { pub span:Span, pub node_id:usize,
pub g_values: Vec<Ast>,
}
#[derive(Clone,Debug,PartialEq)] pub struct g_TinyExpressionNeutralAST_2e_Argument { pub span:Span, pub node_id:usize,
pub g_value: Box<Ast>,
pub g_thenExpr: Option<Box<Ast>>,
pub g_elseExpr: Option<Box<Ast>>,
}
impl Ast { pub fn span(&self)->Option<Span> { match self {Self::Text(_)|Self::Null=>None,
Self::g_TinyExpressionNeutralAST_2e_Formula(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_CodeBlock(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Import(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_QualifiedName(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_TypeRef(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_VariableDeclaration(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_OnlyIfAbsent(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Annotation(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_AnnotationParameter(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_MethodDeclaration(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_MethodParameters(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_MethodParameter(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Or(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_And(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Xor(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Comparison(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Membership(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Additive(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Multiplicative(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Postfix(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Slice(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_MemberCall(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Numeral(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Text(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Variable(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Cast(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Paren(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_If(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Match(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Case(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Default(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_CaseValue(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Function(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Name(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_External(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Call(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Arguments(node)=>Some(node.span),
Self::g_TinyExpressionNeutralAST_2e_Argument(node)=>Some(node.span),
}}
pub fn type_name(&self)->&'static str { match self {Self::Text(_)=>"text",Self::Null=>"null",
Self::g_TinyExpressionNeutralAST_2e_Formula(_)=>"Formula",
Self::g_TinyExpressionNeutralAST_2e_CodeBlock(_)=>"CodeBlock",
Self::g_TinyExpressionNeutralAST_2e_Import(_)=>"Import",
Self::g_TinyExpressionNeutralAST_2e_QualifiedName(_)=>"QualifiedName",
Self::g_TinyExpressionNeutralAST_2e_TypeRef(_)=>"TypeRef",
Self::g_TinyExpressionNeutralAST_2e_VariableDeclaration(_)=>"VariableDeclaration",
Self::g_TinyExpressionNeutralAST_2e_OnlyIfAbsent(_)=>"OnlyIfAbsent",
Self::g_TinyExpressionNeutralAST_2e_Annotation(_)=>"Annotation",
Self::g_TinyExpressionNeutralAST_2e_AnnotationParameter(_)=>"AnnotationParameter",
Self::g_TinyExpressionNeutralAST_2e_MethodDeclaration(_)=>"MethodDeclaration",
Self::g_TinyExpressionNeutralAST_2e_MethodParameters(_)=>"MethodParameters",
Self::g_TinyExpressionNeutralAST_2e_MethodParameter(_)=>"MethodParameter",
Self::g_TinyExpressionNeutralAST_2e_Or(_)=>"Or",
Self::g_TinyExpressionNeutralAST_2e_And(_)=>"And",
Self::g_TinyExpressionNeutralAST_2e_Xor(_)=>"Xor",
Self::g_TinyExpressionNeutralAST_2e_Comparison(_)=>"Comparison",
Self::g_TinyExpressionNeutralAST_2e_Membership(_)=>"Membership",
Self::g_TinyExpressionNeutralAST_2e_Additive(_)=>"Additive",
Self::g_TinyExpressionNeutralAST_2e_Multiplicative(_)=>"Multiplicative",
Self::g_TinyExpressionNeutralAST_2e_Postfix(_)=>"Postfix",
Self::g_TinyExpressionNeutralAST_2e_Slice(_)=>"Slice",
Self::g_TinyExpressionNeutralAST_2e_MemberCall(_)=>"MemberCall",
Self::g_TinyExpressionNeutralAST_2e_Numeral(_)=>"Numeral",
Self::g_TinyExpressionNeutralAST_2e_Text(_)=>"Text",
Self::g_TinyExpressionNeutralAST_2e_Variable(_)=>"Variable",
Self::g_TinyExpressionNeutralAST_2e_Cast(_)=>"Cast",
Self::g_TinyExpressionNeutralAST_2e_Paren(_)=>"Paren",
Self::g_TinyExpressionNeutralAST_2e_If(_)=>"If",
Self::g_TinyExpressionNeutralAST_2e_Match(_)=>"Match",
Self::g_TinyExpressionNeutralAST_2e_Case(_)=>"Case",
Self::g_TinyExpressionNeutralAST_2e_Default(_)=>"Default",
Self::g_TinyExpressionNeutralAST_2e_CaseValue(_)=>"CaseValue",
Self::g_TinyExpressionNeutralAST_2e_Function(_)=>"Function",
Self::g_TinyExpressionNeutralAST_2e_Name(_)=>"Name",
Self::g_TinyExpressionNeutralAST_2e_External(_)=>"External",
Self::g_TinyExpressionNeutralAST_2e_Call(_)=>"Call",
Self::g_TinyExpressionNeutralAST_2e_Arguments(_)=>"Arguments",
Self::g_TinyExpressionNeutralAST_2e_Argument(_)=>"Argument",
}}
pub fn type_id(&self)->&'static str {match self {Self::Text(_)=>"text",Self::Null=>"null",
Self::g_TinyExpressionNeutralAST_2e_Formula(_)=>"TinyExpressionNeutralAST.Formula",
Self::g_TinyExpressionNeutralAST_2e_CodeBlock(_)=>"TinyExpressionNeutralAST.CodeBlock",
Self::g_TinyExpressionNeutralAST_2e_Import(_)=>"TinyExpressionNeutralAST.Import",
Self::g_TinyExpressionNeutralAST_2e_QualifiedName(_)=>"TinyExpressionNeutralAST.QualifiedName",
Self::g_TinyExpressionNeutralAST_2e_TypeRef(_)=>"TinyExpressionNeutralAST.TypeRef",
Self::g_TinyExpressionNeutralAST_2e_VariableDeclaration(_)=>"TinyExpressionNeutralAST.VariableDeclaration",
Self::g_TinyExpressionNeutralAST_2e_OnlyIfAbsent(_)=>"TinyExpressionNeutralAST.OnlyIfAbsent",
Self::g_TinyExpressionNeutralAST_2e_Annotation(_)=>"TinyExpressionNeutralAST.Annotation",
Self::g_TinyExpressionNeutralAST_2e_AnnotationParameter(_)=>"TinyExpressionNeutralAST.AnnotationParameter",
Self::g_TinyExpressionNeutralAST_2e_MethodDeclaration(_)=>"TinyExpressionNeutralAST.MethodDeclaration",
Self::g_TinyExpressionNeutralAST_2e_MethodParameters(_)=>"TinyExpressionNeutralAST.MethodParameters",
Self::g_TinyExpressionNeutralAST_2e_MethodParameter(_)=>"TinyExpressionNeutralAST.MethodParameter",
Self::g_TinyExpressionNeutralAST_2e_Or(_)=>"TinyExpressionNeutralAST.Or",
Self::g_TinyExpressionNeutralAST_2e_And(_)=>"TinyExpressionNeutralAST.And",
Self::g_TinyExpressionNeutralAST_2e_Xor(_)=>"TinyExpressionNeutralAST.Xor",
Self::g_TinyExpressionNeutralAST_2e_Comparison(_)=>"TinyExpressionNeutralAST.Comparison",
Self::g_TinyExpressionNeutralAST_2e_Membership(_)=>"TinyExpressionNeutralAST.Membership",
Self::g_TinyExpressionNeutralAST_2e_Additive(_)=>"TinyExpressionNeutralAST.Additive",
Self::g_TinyExpressionNeutralAST_2e_Multiplicative(_)=>"TinyExpressionNeutralAST.Multiplicative",
Self::g_TinyExpressionNeutralAST_2e_Postfix(_)=>"TinyExpressionNeutralAST.Postfix",
Self::g_TinyExpressionNeutralAST_2e_Slice(_)=>"TinyExpressionNeutralAST.Slice",
Self::g_TinyExpressionNeutralAST_2e_MemberCall(_)=>"TinyExpressionNeutralAST.MemberCall",
Self::g_TinyExpressionNeutralAST_2e_Numeral(_)=>"TinyExpressionNeutralAST.Numeral",
Self::g_TinyExpressionNeutralAST_2e_Text(_)=>"TinyExpressionNeutralAST.Text",
Self::g_TinyExpressionNeutralAST_2e_Variable(_)=>"TinyExpressionNeutralAST.Variable",
Self::g_TinyExpressionNeutralAST_2e_Cast(_)=>"TinyExpressionNeutralAST.Cast",
Self::g_TinyExpressionNeutralAST_2e_Paren(_)=>"TinyExpressionNeutralAST.Paren",
Self::g_TinyExpressionNeutralAST_2e_If(_)=>"TinyExpressionNeutralAST.If",
Self::g_TinyExpressionNeutralAST_2e_Match(_)=>"TinyExpressionNeutralAST.Match",
Self::g_TinyExpressionNeutralAST_2e_Case(_)=>"TinyExpressionNeutralAST.Case",
Self::g_TinyExpressionNeutralAST_2e_Default(_)=>"TinyExpressionNeutralAST.Default",
Self::g_TinyExpressionNeutralAST_2e_CaseValue(_)=>"TinyExpressionNeutralAST.CaseValue",
Self::g_TinyExpressionNeutralAST_2e_Function(_)=>"TinyExpressionNeutralAST.Function",
Self::g_TinyExpressionNeutralAST_2e_Name(_)=>"TinyExpressionNeutralAST.Name",
Self::g_TinyExpressionNeutralAST_2e_External(_)=>"TinyExpressionNeutralAST.External",
Self::g_TinyExpressionNeutralAST_2e_Call(_)=>"TinyExpressionNeutralAST.Call",
Self::g_TinyExpressionNeutralAST_2e_Arguments(_)=>"TinyExpressionNeutralAST.Arguments",
Self::g_TinyExpressionNeutralAST_2e_Argument(_)=>"TinyExpressionNeutralAST.Argument",
}}
#[cfg(feature="json")] pub fn canonical_value(&self)->serde_json::Value { match self { Self::Text(value)=>serde_json::Value::String(value.clone()),Self::Null=>serde_json::Value::Null,
Self::g_TinyExpressionNeutralAST_2e_Formula(node)=>serde_json::json!({"fields":{
"annotations":node.g_annotations.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
"codeBlocks":node.g_codeBlocks.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
"declarations":node.g_declarations.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
"expression":node.g_expression.canonical_value(),
"imports":node.g_imports.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
"methods":node.g_methods.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
},"span":node.span,"type":"Formula"}),
Self::g_TinyExpressionNeutralAST_2e_CodeBlock(node)=>serde_json::json!({"fields":{
"source":node.g_source,
},"span":node.span,"type":"CodeBlock"}),
Self::g_TinyExpressionNeutralAST_2e_Import(node)=>serde_json::json!({"fields":{
"alias":node.g_alias,
"className":node.g_className.canonical_value(),
"method":node.g_method,
},"span":node.span,"type":"Import"}),
Self::g_TinyExpressionNeutralAST_2e_QualifiedName(node)=>serde_json::json!({"fields":{
"head":node.g_head,
"tail":node.g_tail,
},"span":node.span,"type":"QualifiedName"}),
Self::g_TinyExpressionNeutralAST_2e_TypeRef(node)=>serde_json::json!({"fields":{
"explicit":node.g_explicit,
"name":node.g_name,
},"span":node.span,"type":"TypeRef"}),
Self::g_TinyExpressionNeutralAST_2e_VariableDeclaration(node)=>serde_json::json!({"fields":{
"description":node.g_description,
"name":node.g_name,
"onlyIfAbsent":node.g_onlyIfAbsent.as_ref().map(|v|v.canonical_value()),
"type":node.g_type.as_ref().map(|v|v.canonical_value()),
"value":node.g_value.as_ref().map(|v|v.canonical_value()),
},"span":node.span,"type":"VariableDeclaration"}),
Self::g_TinyExpressionNeutralAST_2e_OnlyIfAbsent(node)=>serde_json::json!({"fields":{
},"span":node.span,"type":"OnlyIfAbsent"}),
Self::g_TinyExpressionNeutralAST_2e_Annotation(node)=>serde_json::json!({"fields":{
"name":node.g_name,
"parameters":node.g_parameters.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
},"span":node.span,"type":"Annotation"}),
Self::g_TinyExpressionNeutralAST_2e_AnnotationParameter(node)=>serde_json::json!({"fields":{
"name":node.g_name,
"value":node.g_value.canonical_value(),
},"span":node.span,"type":"AnnotationParameter"}),
Self::g_TinyExpressionNeutralAST_2e_MethodDeclaration(node)=>serde_json::json!({"fields":{
"expression":node.g_expression.canonical_value(),
"name":node.g_name,
"parameters":node.g_parameters.as_ref().map(|v|v.canonical_value()),
"type":node.g_type,
},"span":node.span,"type":"MethodDeclaration"}),
Self::g_TinyExpressionNeutralAST_2e_MethodParameters(node)=>serde_json::json!({"fields":{
"values":node.g_values.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
},"span":node.span,"type":"MethodParameters"}),
Self::g_TinyExpressionNeutralAST_2e_MethodParameter(node)=>serde_json::json!({"fields":{
"name":node.g_name,
"type":node.g_type,
},"span":node.span,"type":"MethodParameter"}),
Self::g_TinyExpressionNeutralAST_2e_Or(node)=>serde_json::json!({"fields":{
"left":node.g_left.canonical_value(),
"op":node.g_op,
"right":node.g_right.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
},"span":node.span,"type":"Or"}),
Self::g_TinyExpressionNeutralAST_2e_And(node)=>serde_json::json!({"fields":{
"left":node.g_left.canonical_value(),
"op":node.g_op,
"right":node.g_right.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
},"span":node.span,"type":"And"}),
Self::g_TinyExpressionNeutralAST_2e_Xor(node)=>serde_json::json!({"fields":{
"left":node.g_left.canonical_value(),
"op":node.g_op,
"right":node.g_right.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
},"span":node.span,"type":"Xor"}),
Self::g_TinyExpressionNeutralAST_2e_Comparison(node)=>serde_json::json!({"fields":{
"left":node.g_left.canonical_value(),
"op":node.g_op,
"right":node.g_right.as_ref().map(|v|v.canonical_value()),
},"span":node.span,"type":"Comparison"}),
Self::g_TinyExpressionNeutralAST_2e_Membership(node)=>serde_json::json!({"fields":{
"candidates":node.g_candidates.as_ref().map(|v|v.canonical_value()),
"value":node.g_value.canonical_value(),
},"span":node.span,"type":"Membership"}),
Self::g_TinyExpressionNeutralAST_2e_Additive(node)=>serde_json::json!({"fields":{
"left":node.g_left.canonical_value(),
"op":node.g_op,
"right":node.g_right.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
},"span":node.span,"type":"Additive"}),
Self::g_TinyExpressionNeutralAST_2e_Multiplicative(node)=>serde_json::json!({"fields":{
"left":node.g_left.canonical_value(),
"op":node.g_op,
"right":node.g_right.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
},"span":node.span,"type":"Multiplicative"}),
Self::g_TinyExpressionNeutralAST_2e_Postfix(node)=>serde_json::json!({"fields":{
"base":node.g_base.canonical_value(),
"suffixes":node.g_suffixes.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
},"span":node.span,"type":"Postfix"}),
Self::g_TinyExpressionNeutralAST_2e_Slice(node)=>serde_json::json!({"fields":{
"end":node.g_end.as_ref().map(|v|v.canonical_value()),
"start":node.g_start.as_ref().map(|v|v.canonical_value()),
"step":node.g_step.as_ref().map(|v|v.canonical_value()),
},"span":node.span,"type":"Slice"}),
Self::g_TinyExpressionNeutralAST_2e_MemberCall(node)=>serde_json::json!({"fields":{
"args":node.g_args.as_ref().map(|v|v.canonical_value()),
"name":node.g_name,
},"span":node.span,"type":"MemberCall"}),
Self::g_TinyExpressionNeutralAST_2e_Numeral(node)=>serde_json::json!({"fields":{
"text":node.g_text,
},"span":node.span,"type":"Numeral"}),
Self::g_TinyExpressionNeutralAST_2e_Text(node)=>serde_json::json!({"fields":{
"text":node.g_text,
},"span":node.span,"type":"Text"}),
Self::g_TinyExpressionNeutralAST_2e_Variable(node)=>serde_json::json!({"fields":{
"name":node.g_name,
"type":node.g_type.as_ref().map(|v|v.canonical_value()),
},"span":node.span,"type":"Variable"}),
Self::g_TinyExpressionNeutralAST_2e_Cast(node)=>serde_json::json!({"fields":{
"name":node.g_name,
},"span":node.span,"type":"Cast"}),
Self::g_TinyExpressionNeutralAST_2e_Paren(node)=>serde_json::json!({"fields":{
"elseExpr":node.g_elseExpr.as_ref().map(|v|v.canonical_value()),
"thenExpr":node.g_thenExpr.as_ref().map(|v|v.canonical_value()),
"value":node.g_value.canonical_value(),
},"span":node.span,"type":"Paren"}),
Self::g_TinyExpressionNeutralAST_2e_If(node)=>serde_json::json!({"fields":{
"condition":node.g_condition.canonical_value(),
"elseExpr":node.g_elseExpr.canonical_value(),
"thenExpr":node.g_thenExpr.canonical_value(),
},"span":node.span,"type":"If"}),
Self::g_TinyExpressionNeutralAST_2e_Match(node)=>serde_json::json!({"fields":{
"cases":node.g_cases.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
"defaultCase":node.g_defaultCase.canonical_value(),
},"span":node.span,"type":"Match"}),
Self::g_TinyExpressionNeutralAST_2e_Case(node)=>serde_json::json!({"fields":{
"condition":node.g_condition.canonical_value(),
"value":node.g_value.canonical_value(),
},"span":node.span,"type":"Case"}),
Self::g_TinyExpressionNeutralAST_2e_Default(node)=>serde_json::json!({"fields":{
"value":node.g_value.canonical_value(),
},"span":node.span,"type":"Default"}),
Self::g_TinyExpressionNeutralAST_2e_CaseValue(node)=>serde_json::json!({"fields":{
"value":node.g_value.canonical_value(),
},"span":node.span,"type":"CaseValue"}),
Self::g_TinyExpressionNeutralAST_2e_Function(node)=>serde_json::json!({"fields":{
"args":node.g_args.as_ref().map(|v|v.canonical_value()),
"name":node.g_name,
},"span":node.span,"type":"Function"}),
Self::g_TinyExpressionNeutralAST_2e_Name(node)=>serde_json::json!({"fields":{
"text":node.g_text,
},"span":node.span,"type":"Name"}),
Self::g_TinyExpressionNeutralAST_2e_External(node)=>serde_json::json!({"fields":{
"args":node.g_args.as_ref().map(|v|v.canonical_value()),
"className":node.g_className.as_ref().map(|v|v.canonical_value()),
"name":node.g_name,
"type":node.g_type,
},"span":node.span,"type":"External"}),
Self::g_TinyExpressionNeutralAST_2e_Call(node)=>serde_json::json!({"fields":{
"args":node.g_args.as_ref().map(|v|v.canonical_value()),
"name":node.g_name,
},"span":node.span,"type":"Call"}),
Self::g_TinyExpressionNeutralAST_2e_Arguments(node)=>serde_json::json!({"fields":{
"values":node.g_values.iter().map(Ast::canonical_value).collect::<Vec<_>>(),
},"span":node.span,"type":"Arguments"}),
Self::g_TinyExpressionNeutralAST_2e_Argument(node)=>serde_json::json!({"fields":{
"elseExpr":node.g_elseExpr.as_ref().map(|v|v.canonical_value()),
"thenExpr":node.g_thenExpr.as_ref().map(|v|v.canonical_value()),
"value":node.g_value.canonical_value(),
},"span":node.span,"type":"Argument"}),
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
pub const K_g_TinyExpressionNeutralAST_2e_Formula: u16 = 2;
pub const K_g_TinyExpressionNeutralAST_2e_CodeBlock: u16 = 3;
pub const K_g_TinyExpressionNeutralAST_2e_Import: u16 = 4;
pub const K_g_TinyExpressionNeutralAST_2e_QualifiedName: u16 = 5;
pub const K_g_TinyExpressionNeutralAST_2e_TypeRef: u16 = 6;
pub const K_g_TinyExpressionNeutralAST_2e_VariableDeclaration: u16 = 7;
pub const K_g_TinyExpressionNeutralAST_2e_OnlyIfAbsent: u16 = 8;
pub const K_g_TinyExpressionNeutralAST_2e_Annotation: u16 = 9;
pub const K_g_TinyExpressionNeutralAST_2e_AnnotationParameter: u16 = 10;
pub const K_g_TinyExpressionNeutralAST_2e_MethodDeclaration: u16 = 11;
pub const K_g_TinyExpressionNeutralAST_2e_MethodParameters: u16 = 12;
pub const K_g_TinyExpressionNeutralAST_2e_MethodParameter: u16 = 13;
pub const K_g_TinyExpressionNeutralAST_2e_Or: u16 = 14;
pub const K_g_TinyExpressionNeutralAST_2e_And: u16 = 15;
pub const K_g_TinyExpressionNeutralAST_2e_Xor: u16 = 16;
pub const K_g_TinyExpressionNeutralAST_2e_Comparison: u16 = 17;
pub const K_g_TinyExpressionNeutralAST_2e_Membership: u16 = 18;
pub const K_g_TinyExpressionNeutralAST_2e_Additive: u16 = 19;
pub const K_g_TinyExpressionNeutralAST_2e_Multiplicative: u16 = 20;
pub const K_g_TinyExpressionNeutralAST_2e_Postfix: u16 = 21;
pub const K_g_TinyExpressionNeutralAST_2e_Slice: u16 = 22;
pub const K_g_TinyExpressionNeutralAST_2e_MemberCall: u16 = 23;
pub const K_g_TinyExpressionNeutralAST_2e_Numeral: u16 = 24;
pub const K_g_TinyExpressionNeutralAST_2e_Text: u16 = 25;
pub const K_g_TinyExpressionNeutralAST_2e_Variable: u16 = 26;
pub const K_g_TinyExpressionNeutralAST_2e_Cast: u16 = 27;
pub const K_g_TinyExpressionNeutralAST_2e_Paren: u16 = 28;
pub const K_g_TinyExpressionNeutralAST_2e_If: u16 = 29;
pub const K_g_TinyExpressionNeutralAST_2e_Match: u16 = 30;
pub const K_g_TinyExpressionNeutralAST_2e_Case: u16 = 31;
pub const K_g_TinyExpressionNeutralAST_2e_Default: u16 = 32;
pub const K_g_TinyExpressionNeutralAST_2e_CaseValue: u16 = 33;
pub const K_g_TinyExpressionNeutralAST_2e_Function: u16 = 34;
pub const K_g_TinyExpressionNeutralAST_2e_Name: u16 = 35;
pub const K_g_TinyExpressionNeutralAST_2e_External: u16 = 36;
pub const K_g_TinyExpressionNeutralAST_2e_Call: u16 = 37;
pub const K_g_TinyExpressionNeutralAST_2e_Arguments: u16 = 38;
pub const K_g_TinyExpressionNeutralAST_2e_Argument: u16 = 39;
pub(crate) const TYPE_IDS: &[&str] = &["text","null","TinyExpressionNeutralAST.Formula","TinyExpressionNeutralAST.CodeBlock","TinyExpressionNeutralAST.Import","TinyExpressionNeutralAST.QualifiedName","TinyExpressionNeutralAST.TypeRef","TinyExpressionNeutralAST.VariableDeclaration","TinyExpressionNeutralAST.OnlyIfAbsent","TinyExpressionNeutralAST.Annotation","TinyExpressionNeutralAST.AnnotationParameter","TinyExpressionNeutralAST.MethodDeclaration","TinyExpressionNeutralAST.MethodParameters","TinyExpressionNeutralAST.MethodParameter","TinyExpressionNeutralAST.Or","TinyExpressionNeutralAST.And","TinyExpressionNeutralAST.Xor","TinyExpressionNeutralAST.Comparison","TinyExpressionNeutralAST.Membership","TinyExpressionNeutralAST.Additive","TinyExpressionNeutralAST.Multiplicative","TinyExpressionNeutralAST.Postfix","TinyExpressionNeutralAST.Slice","TinyExpressionNeutralAST.MemberCall","TinyExpressionNeutralAST.Numeral","TinyExpressionNeutralAST.Text","TinyExpressionNeutralAST.Variable","TinyExpressionNeutralAST.Cast","TinyExpressionNeutralAST.Paren","TinyExpressionNeutralAST.If","TinyExpressionNeutralAST.Match","TinyExpressionNeutralAST.Case","TinyExpressionNeutralAST.Default","TinyExpressionNeutralAST.CaseValue","TinyExpressionNeutralAST.Function","TinyExpressionNeutralAST.Name","TinyExpressionNeutralAST.External","TinyExpressionNeutralAST.Call","TinyExpressionNeutralAST.Arguments","TinyExpressionNeutralAST.Argument"];
pub(crate) const TYPE_NAMES: &[&str] = &["text","null","Formula","CodeBlock","Import","QualifiedName","TypeRef","VariableDeclaration","OnlyIfAbsent","Annotation","AnnotationParameter","MethodDeclaration","MethodParameters","MethodParameter","Or","And","Xor","Comparison","Membership","Additive","Multiplicative","Postfix","Slice","MemberCall","Numeral","Text","Variable","Cast","Paren","If","Match","Case","Default","CaseValue","Function","Name","External","Call","Arguments","Argument"];
pub(crate) const RULE_IDS: &[&str] = &["TinyExpressionNeutral::Formula", "TinyExpressionNeutral::CodeBlock", "TinyExpressionNeutral::ImportDeclaration", "TinyExpressionNeutral::ClassName", "TinyExpressionNeutral::TypeRef", "TinyExpressionNeutral::VariableDeclaration", "TinyExpressionNeutral::Description", "TinyExpressionNeutral::OnlyIfAbsent", "TinyExpressionNeutral::Annotation", "TinyExpressionNeutral::AnnotationParameter", "TinyExpressionNeutral::MethodDeclaration", "TinyExpressionNeutral::MethodParameters", "TinyExpressionNeutral::MethodParameter", "TinyExpressionNeutral::Expression", "TinyExpressionNeutral::And", "TinyExpressionNeutral::Xor", "TinyExpressionNeutral::Comparison", "TinyExpressionNeutral::CompareOp", "TinyExpressionNeutral::Membership", "TinyExpressionNeutral::Additive", "TinyExpressionNeutral::AddOp", "TinyExpressionNeutral::Multiplicative", "TinyExpressionNeutral::MulOp", "TinyExpressionNeutral::Postfix", "TinyExpressionNeutral::Suffix", "TinyExpressionNeutral::Slice", "TinyExpressionNeutral::MemberCall", "TinyExpressionNeutral::Primary", "TinyExpressionNeutral::Numeral", "TinyExpressionNeutral::Text", "TinyExpressionNeutral::Variable", "TinyExpressionNeutral::Cast", "TinyExpressionNeutral::Paren", "TinyExpressionNeutral::If", "TinyExpressionNeutral::Match", "TinyExpressionNeutral::Case", "TinyExpressionNeutral::Default", "TinyExpressionNeutral::CaseValue", "TinyExpressionNeutral::Function", "TinyExpressionNeutral::Name", "TinyExpressionNeutral::External", "TinyExpressionNeutral::CalleeClassName", "TinyExpressionNeutral::Call", "TinyExpressionNeutral::Arguments", "TinyExpressionNeutral::Argument"];
/// `super::Ast` と同じ形の、木への参照。
#[derive(Clone, Copy, Debug)]
pub enum Node<'t> { Text(&'t str), Null,
g_TinyExpressionNeutralAST_2e_Formula(g_TinyExpressionNeutralAST_2e_Formula<'t>),
g_TinyExpressionNeutralAST_2e_CodeBlock(g_TinyExpressionNeutralAST_2e_CodeBlock<'t>),
g_TinyExpressionNeutralAST_2e_Import(g_TinyExpressionNeutralAST_2e_Import<'t>),
g_TinyExpressionNeutralAST_2e_QualifiedName(g_TinyExpressionNeutralAST_2e_QualifiedName<'t>),
g_TinyExpressionNeutralAST_2e_TypeRef(g_TinyExpressionNeutralAST_2e_TypeRef<'t>),
g_TinyExpressionNeutralAST_2e_VariableDeclaration(g_TinyExpressionNeutralAST_2e_VariableDeclaration<'t>),
g_TinyExpressionNeutralAST_2e_OnlyIfAbsent(g_TinyExpressionNeutralAST_2e_OnlyIfAbsent<'t>),
g_TinyExpressionNeutralAST_2e_Annotation(g_TinyExpressionNeutralAST_2e_Annotation<'t>),
g_TinyExpressionNeutralAST_2e_AnnotationParameter(g_TinyExpressionNeutralAST_2e_AnnotationParameter<'t>),
g_TinyExpressionNeutralAST_2e_MethodDeclaration(g_TinyExpressionNeutralAST_2e_MethodDeclaration<'t>),
g_TinyExpressionNeutralAST_2e_MethodParameters(g_TinyExpressionNeutralAST_2e_MethodParameters<'t>),
g_TinyExpressionNeutralAST_2e_MethodParameter(g_TinyExpressionNeutralAST_2e_MethodParameter<'t>),
g_TinyExpressionNeutralAST_2e_Or(g_TinyExpressionNeutralAST_2e_Or<'t>),
g_TinyExpressionNeutralAST_2e_And(g_TinyExpressionNeutralAST_2e_And<'t>),
g_TinyExpressionNeutralAST_2e_Xor(g_TinyExpressionNeutralAST_2e_Xor<'t>),
g_TinyExpressionNeutralAST_2e_Comparison(g_TinyExpressionNeutralAST_2e_Comparison<'t>),
g_TinyExpressionNeutralAST_2e_Membership(g_TinyExpressionNeutralAST_2e_Membership<'t>),
g_TinyExpressionNeutralAST_2e_Additive(g_TinyExpressionNeutralAST_2e_Additive<'t>),
g_TinyExpressionNeutralAST_2e_Multiplicative(g_TinyExpressionNeutralAST_2e_Multiplicative<'t>),
g_TinyExpressionNeutralAST_2e_Postfix(g_TinyExpressionNeutralAST_2e_Postfix<'t>),
g_TinyExpressionNeutralAST_2e_Slice(g_TinyExpressionNeutralAST_2e_Slice<'t>),
g_TinyExpressionNeutralAST_2e_MemberCall(g_TinyExpressionNeutralAST_2e_MemberCall<'t>),
g_TinyExpressionNeutralAST_2e_Numeral(g_TinyExpressionNeutralAST_2e_Numeral<'t>),
g_TinyExpressionNeutralAST_2e_Text(g_TinyExpressionNeutralAST_2e_Text<'t>),
g_TinyExpressionNeutralAST_2e_Variable(g_TinyExpressionNeutralAST_2e_Variable<'t>),
g_TinyExpressionNeutralAST_2e_Cast(g_TinyExpressionNeutralAST_2e_Cast<'t>),
g_TinyExpressionNeutralAST_2e_Paren(g_TinyExpressionNeutralAST_2e_Paren<'t>),
g_TinyExpressionNeutralAST_2e_If(g_TinyExpressionNeutralAST_2e_If<'t>),
g_TinyExpressionNeutralAST_2e_Match(g_TinyExpressionNeutralAST_2e_Match<'t>),
g_TinyExpressionNeutralAST_2e_Case(g_TinyExpressionNeutralAST_2e_Case<'t>),
g_TinyExpressionNeutralAST_2e_Default(g_TinyExpressionNeutralAST_2e_Default<'t>),
g_TinyExpressionNeutralAST_2e_CaseValue(g_TinyExpressionNeutralAST_2e_CaseValue<'t>),
g_TinyExpressionNeutralAST_2e_Function(g_TinyExpressionNeutralAST_2e_Function<'t>),
g_TinyExpressionNeutralAST_2e_Name(g_TinyExpressionNeutralAST_2e_Name<'t>),
g_TinyExpressionNeutralAST_2e_External(g_TinyExpressionNeutralAST_2e_External<'t>),
g_TinyExpressionNeutralAST_2e_Call(g_TinyExpressionNeutralAST_2e_Call<'t>),
g_TinyExpressionNeutralAST_2e_Arguments(g_TinyExpressionNeutralAST_2e_Arguments<'t>),
g_TinyExpressionNeutralAST_2e_Argument(g_TinyExpressionNeutralAST_2e_Argument<'t>),
}
impl<'t> NodeRef<'t> {
/// 型ごとの参照へ分ける。
pub fn get(&self) -> Node<'t> { let (tree, id) = (self.tree, self.id); match tree.kind(id) { KIND_TEXT => Node::Text(tree.text_in(&tree.source, id)), KIND_NULL => Node::Null,
K_g_TinyExpressionNeutralAST_2e_Formula => Node::g_TinyExpressionNeutralAST_2e_Formula(g_TinyExpressionNeutralAST_2e_Formula { tree, id }),
K_g_TinyExpressionNeutralAST_2e_CodeBlock => Node::g_TinyExpressionNeutralAST_2e_CodeBlock(g_TinyExpressionNeutralAST_2e_CodeBlock { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Import => Node::g_TinyExpressionNeutralAST_2e_Import(g_TinyExpressionNeutralAST_2e_Import { tree, id }),
K_g_TinyExpressionNeutralAST_2e_QualifiedName => Node::g_TinyExpressionNeutralAST_2e_QualifiedName(g_TinyExpressionNeutralAST_2e_QualifiedName { tree, id }),
K_g_TinyExpressionNeutralAST_2e_TypeRef => Node::g_TinyExpressionNeutralAST_2e_TypeRef(g_TinyExpressionNeutralAST_2e_TypeRef { tree, id }),
K_g_TinyExpressionNeutralAST_2e_VariableDeclaration => Node::g_TinyExpressionNeutralAST_2e_VariableDeclaration(g_TinyExpressionNeutralAST_2e_VariableDeclaration { tree, id }),
K_g_TinyExpressionNeutralAST_2e_OnlyIfAbsent => Node::g_TinyExpressionNeutralAST_2e_OnlyIfAbsent(g_TinyExpressionNeutralAST_2e_OnlyIfAbsent { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Annotation => Node::g_TinyExpressionNeutralAST_2e_Annotation(g_TinyExpressionNeutralAST_2e_Annotation { tree, id }),
K_g_TinyExpressionNeutralAST_2e_AnnotationParameter => Node::g_TinyExpressionNeutralAST_2e_AnnotationParameter(g_TinyExpressionNeutralAST_2e_AnnotationParameter { tree, id }),
K_g_TinyExpressionNeutralAST_2e_MethodDeclaration => Node::g_TinyExpressionNeutralAST_2e_MethodDeclaration(g_TinyExpressionNeutralAST_2e_MethodDeclaration { tree, id }),
K_g_TinyExpressionNeutralAST_2e_MethodParameters => Node::g_TinyExpressionNeutralAST_2e_MethodParameters(g_TinyExpressionNeutralAST_2e_MethodParameters { tree, id }),
K_g_TinyExpressionNeutralAST_2e_MethodParameter => Node::g_TinyExpressionNeutralAST_2e_MethodParameter(g_TinyExpressionNeutralAST_2e_MethodParameter { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Or => Node::g_TinyExpressionNeutralAST_2e_Or(g_TinyExpressionNeutralAST_2e_Or { tree, id }),
K_g_TinyExpressionNeutralAST_2e_And => Node::g_TinyExpressionNeutralAST_2e_And(g_TinyExpressionNeutralAST_2e_And { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Xor => Node::g_TinyExpressionNeutralAST_2e_Xor(g_TinyExpressionNeutralAST_2e_Xor { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Comparison => Node::g_TinyExpressionNeutralAST_2e_Comparison(g_TinyExpressionNeutralAST_2e_Comparison { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Membership => Node::g_TinyExpressionNeutralAST_2e_Membership(g_TinyExpressionNeutralAST_2e_Membership { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Additive => Node::g_TinyExpressionNeutralAST_2e_Additive(g_TinyExpressionNeutralAST_2e_Additive { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Multiplicative => Node::g_TinyExpressionNeutralAST_2e_Multiplicative(g_TinyExpressionNeutralAST_2e_Multiplicative { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Postfix => Node::g_TinyExpressionNeutralAST_2e_Postfix(g_TinyExpressionNeutralAST_2e_Postfix { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Slice => Node::g_TinyExpressionNeutralAST_2e_Slice(g_TinyExpressionNeutralAST_2e_Slice { tree, id }),
K_g_TinyExpressionNeutralAST_2e_MemberCall => Node::g_TinyExpressionNeutralAST_2e_MemberCall(g_TinyExpressionNeutralAST_2e_MemberCall { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Numeral => Node::g_TinyExpressionNeutralAST_2e_Numeral(g_TinyExpressionNeutralAST_2e_Numeral { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Text => Node::g_TinyExpressionNeutralAST_2e_Text(g_TinyExpressionNeutralAST_2e_Text { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Variable => Node::g_TinyExpressionNeutralAST_2e_Variable(g_TinyExpressionNeutralAST_2e_Variable { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Cast => Node::g_TinyExpressionNeutralAST_2e_Cast(g_TinyExpressionNeutralAST_2e_Cast { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Paren => Node::g_TinyExpressionNeutralAST_2e_Paren(g_TinyExpressionNeutralAST_2e_Paren { tree, id }),
K_g_TinyExpressionNeutralAST_2e_If => Node::g_TinyExpressionNeutralAST_2e_If(g_TinyExpressionNeutralAST_2e_If { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Match => Node::g_TinyExpressionNeutralAST_2e_Match(g_TinyExpressionNeutralAST_2e_Match { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Case => Node::g_TinyExpressionNeutralAST_2e_Case(g_TinyExpressionNeutralAST_2e_Case { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Default => Node::g_TinyExpressionNeutralAST_2e_Default(g_TinyExpressionNeutralAST_2e_Default { tree, id }),
K_g_TinyExpressionNeutralAST_2e_CaseValue => Node::g_TinyExpressionNeutralAST_2e_CaseValue(g_TinyExpressionNeutralAST_2e_CaseValue { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Function => Node::g_TinyExpressionNeutralAST_2e_Function(g_TinyExpressionNeutralAST_2e_Function { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Name => Node::g_TinyExpressionNeutralAST_2e_Name(g_TinyExpressionNeutralAST_2e_Name { tree, id }),
K_g_TinyExpressionNeutralAST_2e_External => Node::g_TinyExpressionNeutralAST_2e_External(g_TinyExpressionNeutralAST_2e_External { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Call => Node::g_TinyExpressionNeutralAST_2e_Call(g_TinyExpressionNeutralAST_2e_Call { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Arguments => Node::g_TinyExpressionNeutralAST_2e_Arguments(g_TinyExpressionNeutralAST_2e_Arguments { tree, id }),
K_g_TinyExpressionNeutralAST_2e_Argument => Node::g_TinyExpressionNeutralAST_2e_Argument(g_TinyExpressionNeutralAST_2e_Argument { tree, id }),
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
            K_g_TinyExpressionNeutralAST_2e_Formula => {
                for &item in tree.items(id, 0) { child(item); }
                for &item in tree.items(id, 2) { child(item); }
                for &item in tree.items(id, 4) { child(item); }
                for &item in tree.items(id, 6) { child(item); }
                child(tree.slot(id, 8));
                for &item in tree.items(id, 9) { child(item); }
            }
            K_g_TinyExpressionNeutralAST_2e_Import => {
                child(tree.slot(id, 0));
            }
            K_g_TinyExpressionNeutralAST_2e_VariableDeclaration => {
                child(tree.slot(id, 1));
                child(tree.slot(id, 2));
                child(tree.slot(id, 3));
            }
            K_g_TinyExpressionNeutralAST_2e_Annotation => {
                for &item in tree.items(id, 1) { child(item); }
            }
            K_g_TinyExpressionNeutralAST_2e_AnnotationParameter => {
                child(tree.slot(id, 1));
            }
            K_g_TinyExpressionNeutralAST_2e_MethodDeclaration => {
                child(tree.slot(id, 2));
                child(tree.slot(id, 3));
            }
            K_g_TinyExpressionNeutralAST_2e_MethodParameters => {
                for &item in tree.items(id, 0) { child(item); }
            }
            K_g_TinyExpressionNeutralAST_2e_Or => {
                child(tree.slot(id, 0));
                for &item in tree.items(id, 3) { child(item); }
            }
            K_g_TinyExpressionNeutralAST_2e_And => {
                child(tree.slot(id, 0));
                for &item in tree.items(id, 3) { child(item); }
            }
            K_g_TinyExpressionNeutralAST_2e_Xor => {
                child(tree.slot(id, 0));
                for &item in tree.items(id, 3) { child(item); }
            }
            K_g_TinyExpressionNeutralAST_2e_Comparison => {
                child(tree.slot(id, 0));
                child(tree.slot(id, 2));
            }
            K_g_TinyExpressionNeutralAST_2e_Membership => {
                child(tree.slot(id, 0));
                child(tree.slot(id, 1));
            }
            K_g_TinyExpressionNeutralAST_2e_Additive => {
                child(tree.slot(id, 0));
                for &item in tree.items(id, 3) { child(item); }
            }
            K_g_TinyExpressionNeutralAST_2e_Multiplicative => {
                child(tree.slot(id, 0));
                for &item in tree.items(id, 3) { child(item); }
            }
            K_g_TinyExpressionNeutralAST_2e_Postfix => {
                child(tree.slot(id, 0));
                for &item in tree.items(id, 1) { child(item); }
            }
            K_g_TinyExpressionNeutralAST_2e_Slice => {
                child(tree.slot(id, 0));
                child(tree.slot(id, 1));
                child(tree.slot(id, 2));
            }
            K_g_TinyExpressionNeutralAST_2e_MemberCall => {
                child(tree.slot(id, 1));
            }
            K_g_TinyExpressionNeutralAST_2e_Variable => {
                child(tree.slot(id, 1));
            }
            K_g_TinyExpressionNeutralAST_2e_Paren => {
                child(tree.slot(id, 0));
                child(tree.slot(id, 1));
                child(tree.slot(id, 2));
            }
            K_g_TinyExpressionNeutralAST_2e_If => {
                child(tree.slot(id, 0));
                child(tree.slot(id, 1));
                child(tree.slot(id, 2));
            }
            K_g_TinyExpressionNeutralAST_2e_Match => {
                for &item in tree.items(id, 0) { child(item); }
                child(tree.slot(id, 2));
            }
            K_g_TinyExpressionNeutralAST_2e_Case => {
                child(tree.slot(id, 0));
                child(tree.slot(id, 1));
            }
            K_g_TinyExpressionNeutralAST_2e_Default => {
                child(tree.slot(id, 0));
            }
            K_g_TinyExpressionNeutralAST_2e_CaseValue => {
                child(tree.slot(id, 0));
            }
            K_g_TinyExpressionNeutralAST_2e_Function => {
                child(tree.slot(id, 1));
            }
            K_g_TinyExpressionNeutralAST_2e_External => {
                child(tree.slot(id, 1));
                child(tree.slot(id, 3));
            }
            K_g_TinyExpressionNeutralAST_2e_Call => {
                child(tree.slot(id, 1));
            }
            K_g_TinyExpressionNeutralAST_2e_Arguments => {
                for &item in tree.items(id, 0) { child(item); }
            }
            K_g_TinyExpressionNeutralAST_2e_Argument => {
                child(tree.slot(id, 0));
                child(tree.slot(id, 1));
                child(tree.slot(id, 2));
            }
            _ => {}
        }
    }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Formula<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Formula<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Formula").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Formula<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Formula { self.tree.project_g_TinyExpressionNeutralAST_2e_Formula(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_codeBlocks(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 0) } }
pub fn g_imports(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 2) } }
pub fn g_declarations(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 4) } }
pub fn g_annotations(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 6) } }
pub fn g_expression(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 8) } }
pub fn g_methods(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 9) } }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_CodeBlock<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_CodeBlock<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_CodeBlock").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_CodeBlock<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_CodeBlock { self.tree.project_g_TinyExpressionNeutralAST_2e_CodeBlock(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_source(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Import<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Import<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Import").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Import<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Import { self.tree.project_g_TinyExpressionNeutralAST_2e_Import(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_className(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
pub fn g_method(&self) -> Option<&'t str> { let tree = self.tree; let v = tree.slot(self.id, 1); (v != NONE).then(|| tree.text_in(&tree.source, v)) }
pub fn g_alias(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 2)) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_QualifiedName<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_QualifiedName<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_QualifiedName").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_QualifiedName<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_QualifiedName { self.tree.project_g_TinyExpressionNeutralAST_2e_QualifiedName(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_head(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_tail(&self) -> TextList<'t> { TextList { tree: self.tree, ids: self.tree.items(self.id, 1) } }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_TypeRef<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_TypeRef<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_TypeRef").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_TypeRef<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_TypeRef { self.tree.project_g_TinyExpressionNeutralAST_2e_TypeRef(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_explicit(&self) -> Option<&'t str> { let tree = self.tree; let v = tree.slot(self.id, 0); (v != NONE).then(|| tree.text_in(&tree.source, v)) }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 1)) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_VariableDeclaration<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_VariableDeclaration<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_VariableDeclaration").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_VariableDeclaration<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_VariableDeclaration { self.tree.project_g_TinyExpressionNeutralAST_2e_VariableDeclaration(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_type(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 1); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
pub fn g_onlyIfAbsent(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 2); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
pub fn g_value(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 3); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
pub fn g_description(&self) -> Option<&'t str> { let tree = self.tree; let v = tree.slot(self.id, 4); (v != NONE).then(|| tree.text_in(&tree.source, v)) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_OnlyIfAbsent<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_OnlyIfAbsent<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_OnlyIfAbsent").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_OnlyIfAbsent<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_OnlyIfAbsent { self.tree.project_g_TinyExpressionNeutralAST_2e_OnlyIfAbsent(&self.tree.source, &self.tree.nodes[self.id as usize]) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Annotation<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Annotation<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Annotation").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Annotation<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Annotation { self.tree.project_g_TinyExpressionNeutralAST_2e_Annotation(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_parameters(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 1) } }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_AnnotationParameter<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_AnnotationParameter<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_AnnotationParameter").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_AnnotationParameter<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_AnnotationParameter { self.tree.project_g_TinyExpressionNeutralAST_2e_AnnotationParameter(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_value(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 1) } }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_MethodDeclaration<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_MethodDeclaration<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_MethodDeclaration").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_MethodDeclaration<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_MethodDeclaration { self.tree.project_g_TinyExpressionNeutralAST_2e_MethodDeclaration(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_type(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 1)) }
pub fn g_parameters(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 2); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
pub fn g_expression(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 3) } }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_MethodParameters<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_MethodParameters<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_MethodParameters").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_MethodParameters<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_MethodParameters { self.tree.project_g_TinyExpressionNeutralAST_2e_MethodParameters(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_values(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 0) } }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_MethodParameter<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_MethodParameter<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_MethodParameter").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_MethodParameter<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_MethodParameter { self.tree.project_g_TinyExpressionNeutralAST_2e_MethodParameter(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_type(&self) -> Option<&'t str> { let tree = self.tree; let v = tree.slot(self.id, 1); (v != NONE).then(|| tree.text_in(&tree.source, v)) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Or<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Or<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Or").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Or<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Or { self.tree.project_g_TinyExpressionNeutralAST_2e_Or(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_left(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
pub fn g_op(&self) -> TextList<'t> { TextList { tree: self.tree, ids: self.tree.items(self.id, 1) } }
pub fn g_right(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 3) } }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_And<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_And<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_And").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_And<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_And { self.tree.project_g_TinyExpressionNeutralAST_2e_And(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_left(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
pub fn g_op(&self) -> TextList<'t> { TextList { tree: self.tree, ids: self.tree.items(self.id, 1) } }
pub fn g_right(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 3) } }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Xor<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Xor<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Xor").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Xor<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Xor { self.tree.project_g_TinyExpressionNeutralAST_2e_Xor(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_left(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
pub fn g_op(&self) -> TextList<'t> { TextList { tree: self.tree, ids: self.tree.items(self.id, 1) } }
pub fn g_right(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 3) } }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Comparison<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Comparison<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Comparison").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Comparison<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Comparison { self.tree.project_g_TinyExpressionNeutralAST_2e_Comparison(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_left(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
pub fn g_op(&self) -> Option<&'t str> { let tree = self.tree; let v = tree.slot(self.id, 1); (v != NONE).then(|| tree.text_in(&tree.source, v)) }
pub fn g_right(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 2); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Membership<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Membership<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Membership").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Membership<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Membership { self.tree.project_g_TinyExpressionNeutralAST_2e_Membership(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_value(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
pub fn g_candidates(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 1); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Additive<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Additive<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Additive").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Additive<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Additive { self.tree.project_g_TinyExpressionNeutralAST_2e_Additive(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_left(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
pub fn g_op(&self) -> TextList<'t> { TextList { tree: self.tree, ids: self.tree.items(self.id, 1) } }
pub fn g_right(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 3) } }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Multiplicative<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Multiplicative<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Multiplicative").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Multiplicative<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Multiplicative { self.tree.project_g_TinyExpressionNeutralAST_2e_Multiplicative(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_left(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
pub fn g_op(&self) -> TextList<'t> { TextList { tree: self.tree, ids: self.tree.items(self.id, 1) } }
pub fn g_right(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 3) } }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Postfix<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Postfix<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Postfix").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Postfix<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Postfix { self.tree.project_g_TinyExpressionNeutralAST_2e_Postfix(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_base(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
pub fn g_suffixes(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 1) } }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Slice<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Slice<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Slice").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Slice<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Slice { self.tree.project_g_TinyExpressionNeutralAST_2e_Slice(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_start(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 0); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
pub fn g_end(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 1); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
pub fn g_step(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 2); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_MemberCall<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_MemberCall<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_MemberCall").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_MemberCall<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_MemberCall { self.tree.project_g_TinyExpressionNeutralAST_2e_MemberCall(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_args(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 1); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Numeral<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Numeral<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Numeral").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Numeral<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Numeral { self.tree.project_g_TinyExpressionNeutralAST_2e_Numeral(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_text(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Text<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Text<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Text").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Text<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Text { self.tree.project_g_TinyExpressionNeutralAST_2e_Text(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_text(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Variable<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Variable<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Variable").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Variable<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Variable { self.tree.project_g_TinyExpressionNeutralAST_2e_Variable(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_type(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 1); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Cast<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Cast<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Cast").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Cast<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Cast { self.tree.project_g_TinyExpressionNeutralAST_2e_Cast(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Paren<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Paren<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Paren").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Paren<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Paren { self.tree.project_g_TinyExpressionNeutralAST_2e_Paren(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_value(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
pub fn g_thenExpr(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 1); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
pub fn g_elseExpr(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 2); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_If<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_If<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_If").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_If<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_If { self.tree.project_g_TinyExpressionNeutralAST_2e_If(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_condition(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
pub fn g_thenExpr(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 1) } }
pub fn g_elseExpr(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 2) } }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Match<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Match<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Match").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Match<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Match { self.tree.project_g_TinyExpressionNeutralAST_2e_Match(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_cases(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 0) } }
pub fn g_defaultCase(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 2) } }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Case<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Case<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Case").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Case<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Case { self.tree.project_g_TinyExpressionNeutralAST_2e_Case(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_condition(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
pub fn g_value(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 1) } }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Default<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Default<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Default").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Default<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Default { self.tree.project_g_TinyExpressionNeutralAST_2e_Default(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_value(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_CaseValue<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_CaseValue<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_CaseValue").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_CaseValue<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_CaseValue { self.tree.project_g_TinyExpressionNeutralAST_2e_CaseValue(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_value(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Function<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Function<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Function").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Function<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Function { self.tree.project_g_TinyExpressionNeutralAST_2e_Function(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_args(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 1); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Name<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Name<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Name").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Name<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Name { self.tree.project_g_TinyExpressionNeutralAST_2e_Name(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_text(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_External<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_External<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_External").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_External<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_External { self.tree.project_g_TinyExpressionNeutralAST_2e_External(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_type(&self) -> Option<&'t str> { let tree = self.tree; let v = tree.slot(self.id, 0); (v != NONE).then(|| tree.text_in(&tree.source, v)) }
pub fn g_className(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 1); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 2)) }
pub fn g_args(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 3); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Call<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Call<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Call").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Call<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Call { self.tree.project_g_TinyExpressionNeutralAST_2e_Call(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_name(&self) -> &'t str { let tree = self.tree; tree.text_in(&tree.source, tree.slot(self.id, 0)) }
pub fn g_args(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 1); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Arguments<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Arguments<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Arguments").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Arguments<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Arguments { self.tree.project_g_TinyExpressionNeutralAST_2e_Arguments(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_values(&self) -> NodeList<'t> { NodeList { tree: self.tree, ids: self.tree.items(self.id, 0) } }
}
#[derive(Clone, Copy)] pub struct g_TinyExpressionNeutralAST_2e_Argument<'t> { tree: &'t AstTree, id: u32 }
impl std::fmt::Debug for g_TinyExpressionNeutralAST_2e_Argument<'_> { fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result { f.debug_struct("g_TinyExpressionNeutralAST_2e_Argument").field("id", &self.id).finish() } }
impl<'t> g_TinyExpressionNeutralAST_2e_Argument<'t> {
pub fn node(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.id } }
pub fn span(&self) -> Span { span_of(&self.tree.nodes[self.id as usize]) }
pub fn node_id(&self) -> usize { self.tree.nodes[self.id as usize].node_id as usize }
pub fn to_ast(&self) -> super::g_TinyExpressionNeutralAST_2e_Argument { self.tree.project_g_TinyExpressionNeutralAST_2e_Argument(&self.tree.source, &self.tree.nodes[self.id as usize]) }
pub fn g_value(&self) -> NodeRef<'t> { NodeRef { tree: self.tree, id: self.tree.slot(self.id, 0) } }
pub fn g_thenExpr(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 1); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
pub fn g_elseExpr(&self) -> Option<NodeRef<'t>> { let v = self.tree.slot(self.id, 2); (v != NONE).then_some(NodeRef { tree: self.tree, id: v }) }
}
impl AstTree {
/// 節点を所有 `Ast` へ写す。`source` は Text の byte 範囲を読む入力。
#[doc(hidden)] pub fn project(&self, source: &str, id: u32) -> super::Ast { let node = self.nodes[id as usize]; match node.kind { KIND_TEXT => super::Ast::Text(source[node.a as usize..node.b as usize].to_owned()), KIND_NULL => super::Ast::Null,
K_g_TinyExpressionNeutralAST_2e_Formula => super::Ast::g_TinyExpressionNeutralAST_2e_Formula(self.project_g_TinyExpressionNeutralAST_2e_Formula(source, &node)),
K_g_TinyExpressionNeutralAST_2e_CodeBlock => super::Ast::g_TinyExpressionNeutralAST_2e_CodeBlock(self.project_g_TinyExpressionNeutralAST_2e_CodeBlock(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Import => super::Ast::g_TinyExpressionNeutralAST_2e_Import(self.project_g_TinyExpressionNeutralAST_2e_Import(source, &node)),
K_g_TinyExpressionNeutralAST_2e_QualifiedName => super::Ast::g_TinyExpressionNeutralAST_2e_QualifiedName(self.project_g_TinyExpressionNeutralAST_2e_QualifiedName(source, &node)),
K_g_TinyExpressionNeutralAST_2e_TypeRef => super::Ast::g_TinyExpressionNeutralAST_2e_TypeRef(self.project_g_TinyExpressionNeutralAST_2e_TypeRef(source, &node)),
K_g_TinyExpressionNeutralAST_2e_VariableDeclaration => super::Ast::g_TinyExpressionNeutralAST_2e_VariableDeclaration(self.project_g_TinyExpressionNeutralAST_2e_VariableDeclaration(source, &node)),
K_g_TinyExpressionNeutralAST_2e_OnlyIfAbsent => super::Ast::g_TinyExpressionNeutralAST_2e_OnlyIfAbsent(self.project_g_TinyExpressionNeutralAST_2e_OnlyIfAbsent(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Annotation => super::Ast::g_TinyExpressionNeutralAST_2e_Annotation(self.project_g_TinyExpressionNeutralAST_2e_Annotation(source, &node)),
K_g_TinyExpressionNeutralAST_2e_AnnotationParameter => super::Ast::g_TinyExpressionNeutralAST_2e_AnnotationParameter(self.project_g_TinyExpressionNeutralAST_2e_AnnotationParameter(source, &node)),
K_g_TinyExpressionNeutralAST_2e_MethodDeclaration => super::Ast::g_TinyExpressionNeutralAST_2e_MethodDeclaration(self.project_g_TinyExpressionNeutralAST_2e_MethodDeclaration(source, &node)),
K_g_TinyExpressionNeutralAST_2e_MethodParameters => super::Ast::g_TinyExpressionNeutralAST_2e_MethodParameters(self.project_g_TinyExpressionNeutralAST_2e_MethodParameters(source, &node)),
K_g_TinyExpressionNeutralAST_2e_MethodParameter => super::Ast::g_TinyExpressionNeutralAST_2e_MethodParameter(self.project_g_TinyExpressionNeutralAST_2e_MethodParameter(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Or => super::Ast::g_TinyExpressionNeutralAST_2e_Or(self.project_g_TinyExpressionNeutralAST_2e_Or(source, &node)),
K_g_TinyExpressionNeutralAST_2e_And => super::Ast::g_TinyExpressionNeutralAST_2e_And(self.project_g_TinyExpressionNeutralAST_2e_And(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Xor => super::Ast::g_TinyExpressionNeutralAST_2e_Xor(self.project_g_TinyExpressionNeutralAST_2e_Xor(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Comparison => super::Ast::g_TinyExpressionNeutralAST_2e_Comparison(self.project_g_TinyExpressionNeutralAST_2e_Comparison(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Membership => super::Ast::g_TinyExpressionNeutralAST_2e_Membership(self.project_g_TinyExpressionNeutralAST_2e_Membership(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Additive => super::Ast::g_TinyExpressionNeutralAST_2e_Additive(self.project_g_TinyExpressionNeutralAST_2e_Additive(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Multiplicative => super::Ast::g_TinyExpressionNeutralAST_2e_Multiplicative(self.project_g_TinyExpressionNeutralAST_2e_Multiplicative(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Postfix => super::Ast::g_TinyExpressionNeutralAST_2e_Postfix(self.project_g_TinyExpressionNeutralAST_2e_Postfix(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Slice => super::Ast::g_TinyExpressionNeutralAST_2e_Slice(self.project_g_TinyExpressionNeutralAST_2e_Slice(source, &node)),
K_g_TinyExpressionNeutralAST_2e_MemberCall => super::Ast::g_TinyExpressionNeutralAST_2e_MemberCall(self.project_g_TinyExpressionNeutralAST_2e_MemberCall(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Numeral => super::Ast::g_TinyExpressionNeutralAST_2e_Numeral(self.project_g_TinyExpressionNeutralAST_2e_Numeral(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Text => super::Ast::g_TinyExpressionNeutralAST_2e_Text(self.project_g_TinyExpressionNeutralAST_2e_Text(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Variable => super::Ast::g_TinyExpressionNeutralAST_2e_Variable(self.project_g_TinyExpressionNeutralAST_2e_Variable(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Cast => super::Ast::g_TinyExpressionNeutralAST_2e_Cast(self.project_g_TinyExpressionNeutralAST_2e_Cast(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Paren => super::Ast::g_TinyExpressionNeutralAST_2e_Paren(self.project_g_TinyExpressionNeutralAST_2e_Paren(source, &node)),
K_g_TinyExpressionNeutralAST_2e_If => super::Ast::g_TinyExpressionNeutralAST_2e_If(self.project_g_TinyExpressionNeutralAST_2e_If(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Match => super::Ast::g_TinyExpressionNeutralAST_2e_Match(self.project_g_TinyExpressionNeutralAST_2e_Match(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Case => super::Ast::g_TinyExpressionNeutralAST_2e_Case(self.project_g_TinyExpressionNeutralAST_2e_Case(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Default => super::Ast::g_TinyExpressionNeutralAST_2e_Default(self.project_g_TinyExpressionNeutralAST_2e_Default(source, &node)),
K_g_TinyExpressionNeutralAST_2e_CaseValue => super::Ast::g_TinyExpressionNeutralAST_2e_CaseValue(self.project_g_TinyExpressionNeutralAST_2e_CaseValue(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Function => super::Ast::g_TinyExpressionNeutralAST_2e_Function(self.project_g_TinyExpressionNeutralAST_2e_Function(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Name => super::Ast::g_TinyExpressionNeutralAST_2e_Name(self.project_g_TinyExpressionNeutralAST_2e_Name(source, &node)),
K_g_TinyExpressionNeutralAST_2e_External => super::Ast::g_TinyExpressionNeutralAST_2e_External(self.project_g_TinyExpressionNeutralAST_2e_External(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Call => super::Ast::g_TinyExpressionNeutralAST_2e_Call(self.project_g_TinyExpressionNeutralAST_2e_Call(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Arguments => super::Ast::g_TinyExpressionNeutralAST_2e_Arguments(self.project_g_TinyExpressionNeutralAST_2e_Arguments(source, &node)),
K_g_TinyExpressionNeutralAST_2e_Argument => super::Ast::g_TinyExpressionNeutralAST_2e_Argument(self.project_g_TinyExpressionNeutralAST_2e_Argument(source, &node)),
_ => unreachable!("unknown AST node kind"), } }
fn project_g_TinyExpressionNeutralAST_2e_Formula(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Formula { let f = &self.slots[node.a as usize..node.a as usize + 11]; super::g_TinyExpressionNeutralAST_2e_Formula { span: span_of(node), node_id: node.node_id as usize,
g_codeBlocks: self.list_at(f[0], f[1]).iter().map(|&v| self.project(source, v)).collect(),
g_imports: self.list_at(f[2], f[3]).iter().map(|&v| self.project(source, v)).collect(),
g_declarations: self.list_at(f[4], f[5]).iter().map(|&v| self.project(source, v)).collect(),
g_annotations: self.list_at(f[6], f[7]).iter().map(|&v| self.project(source, v)).collect(),
g_expression: Box::new(self.project(source, f[8])),
g_methods: self.list_at(f[9], f[10]).iter().map(|&v| self.project(source, v)).collect(),
} }
fn project_g_TinyExpressionNeutralAST_2e_CodeBlock(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_CodeBlock { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_TinyExpressionNeutralAST_2e_CodeBlock { span: span_of(node), node_id: node.node_id as usize,
g_source: self.text_in(source, f[0]).to_owned(),
} }
fn project_g_TinyExpressionNeutralAST_2e_Import(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Import { let f = &self.slots[node.a as usize..node.a as usize + 3]; super::g_TinyExpressionNeutralAST_2e_Import { span: span_of(node), node_id: node.node_id as usize,
g_className: Box::new(self.project(source, f[0])),
g_method: { let v = f[1]; (v != NONE).then(|| self.text_in(source, v).to_owned()) },
g_alias: self.text_in(source, f[2]).to_owned(),
} }
fn project_g_TinyExpressionNeutralAST_2e_QualifiedName(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_QualifiedName { let f = &self.slots[node.a as usize..node.a as usize + 3]; super::g_TinyExpressionNeutralAST_2e_QualifiedName { span: span_of(node), node_id: node.node_id as usize,
g_head: self.text_in(source, f[0]).to_owned(),
g_tail: self.list_at(f[1], f[2]).iter().map(|&v| self.text_in(source, v).to_owned()).collect(),
} }
fn project_g_TinyExpressionNeutralAST_2e_TypeRef(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_TypeRef { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_TinyExpressionNeutralAST_2e_TypeRef { span: span_of(node), node_id: node.node_id as usize,
g_explicit: { let v = f[0]; (v != NONE).then(|| self.text_in(source, v).to_owned()) },
g_name: self.text_in(source, f[1]).to_owned(),
} }
fn project_g_TinyExpressionNeutralAST_2e_VariableDeclaration(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_VariableDeclaration { let f = &self.slots[node.a as usize..node.a as usize + 5]; super::g_TinyExpressionNeutralAST_2e_VariableDeclaration { span: span_of(node), node_id: node.node_id as usize,
g_name: self.text_in(source, f[0]).to_owned(),
g_type: { let v = f[1]; (v != NONE).then(|| Box::new(self.project(source, v))) },
g_onlyIfAbsent: { let v = f[2]; (v != NONE).then(|| Box::new(self.project(source, v))) },
g_value: { let v = f[3]; (v != NONE).then(|| Box::new(self.project(source, v))) },
g_description: { let v = f[4]; (v != NONE).then(|| self.text_in(source, v).to_owned()) },
} }
fn project_g_TinyExpressionNeutralAST_2e_OnlyIfAbsent(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_OnlyIfAbsent { let _ = source; super::g_TinyExpressionNeutralAST_2e_OnlyIfAbsent { span: span_of(node), node_id: node.node_id as usize,
} }
fn project_g_TinyExpressionNeutralAST_2e_Annotation(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Annotation { let f = &self.slots[node.a as usize..node.a as usize + 3]; super::g_TinyExpressionNeutralAST_2e_Annotation { span: span_of(node), node_id: node.node_id as usize,
g_name: self.text_in(source, f[0]).to_owned(),
g_parameters: self.list_at(f[1], f[2]).iter().map(|&v| self.project(source, v)).collect(),
} }
fn project_g_TinyExpressionNeutralAST_2e_AnnotationParameter(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_AnnotationParameter { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_TinyExpressionNeutralAST_2e_AnnotationParameter { span: span_of(node), node_id: node.node_id as usize,
g_name: self.text_in(source, f[0]).to_owned(),
g_value: Box::new(self.project(source, f[1])),
} }
fn project_g_TinyExpressionNeutralAST_2e_MethodDeclaration(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_MethodDeclaration { let f = &self.slots[node.a as usize..node.a as usize + 4]; super::g_TinyExpressionNeutralAST_2e_MethodDeclaration { span: span_of(node), node_id: node.node_id as usize,
g_type: self.text_in(source, f[0]).to_owned(),
g_name: self.text_in(source, f[1]).to_owned(),
g_parameters: { let v = f[2]; (v != NONE).then(|| Box::new(self.project(source, v))) },
g_expression: Box::new(self.project(source, f[3])),
} }
fn project_g_TinyExpressionNeutralAST_2e_MethodParameters(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_MethodParameters { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_TinyExpressionNeutralAST_2e_MethodParameters { span: span_of(node), node_id: node.node_id as usize,
g_values: self.list_at(f[0], f[1]).iter().map(|&v| self.project(source, v)).collect(),
} }
fn project_g_TinyExpressionNeutralAST_2e_MethodParameter(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_MethodParameter { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_TinyExpressionNeutralAST_2e_MethodParameter { span: span_of(node), node_id: node.node_id as usize,
g_name: self.text_in(source, f[0]).to_owned(),
g_type: { let v = f[1]; (v != NONE).then(|| self.text_in(source, v).to_owned()) },
} }
fn project_g_TinyExpressionNeutralAST_2e_Or(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Or { let f = &self.slots[node.a as usize..node.a as usize + 5]; super::g_TinyExpressionNeutralAST_2e_Or { span: span_of(node), node_id: node.node_id as usize,
g_left: Box::new(self.project(source, f[0])),
g_op: self.list_at(f[1], f[2]).iter().map(|&v| self.text_in(source, v).to_owned()).collect(),
g_right: self.list_at(f[3], f[4]).iter().map(|&v| self.project(source, v)).collect(),
} }
fn project_g_TinyExpressionNeutralAST_2e_And(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_And { let f = &self.slots[node.a as usize..node.a as usize + 5]; super::g_TinyExpressionNeutralAST_2e_And { span: span_of(node), node_id: node.node_id as usize,
g_left: Box::new(self.project(source, f[0])),
g_op: self.list_at(f[1], f[2]).iter().map(|&v| self.text_in(source, v).to_owned()).collect(),
g_right: self.list_at(f[3], f[4]).iter().map(|&v| self.project(source, v)).collect(),
} }
fn project_g_TinyExpressionNeutralAST_2e_Xor(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Xor { let f = &self.slots[node.a as usize..node.a as usize + 5]; super::g_TinyExpressionNeutralAST_2e_Xor { span: span_of(node), node_id: node.node_id as usize,
g_left: Box::new(self.project(source, f[0])),
g_op: self.list_at(f[1], f[2]).iter().map(|&v| self.text_in(source, v).to_owned()).collect(),
g_right: self.list_at(f[3], f[4]).iter().map(|&v| self.project(source, v)).collect(),
} }
fn project_g_TinyExpressionNeutralAST_2e_Comparison(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Comparison { let f = &self.slots[node.a as usize..node.a as usize + 3]; super::g_TinyExpressionNeutralAST_2e_Comparison { span: span_of(node), node_id: node.node_id as usize,
g_left: Box::new(self.project(source, f[0])),
g_op: { let v = f[1]; (v != NONE).then(|| self.text_in(source, v).to_owned()) },
g_right: { let v = f[2]; (v != NONE).then(|| Box::new(self.project(source, v))) },
} }
fn project_g_TinyExpressionNeutralAST_2e_Membership(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Membership { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_TinyExpressionNeutralAST_2e_Membership { span: span_of(node), node_id: node.node_id as usize,
g_value: Box::new(self.project(source, f[0])),
g_candidates: { let v = f[1]; (v != NONE).then(|| Box::new(self.project(source, v))) },
} }
fn project_g_TinyExpressionNeutralAST_2e_Additive(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Additive { let f = &self.slots[node.a as usize..node.a as usize + 5]; super::g_TinyExpressionNeutralAST_2e_Additive { span: span_of(node), node_id: node.node_id as usize,
g_left: Box::new(self.project(source, f[0])),
g_op: self.list_at(f[1], f[2]).iter().map(|&v| self.text_in(source, v).to_owned()).collect(),
g_right: self.list_at(f[3], f[4]).iter().map(|&v| self.project(source, v)).collect(),
} }
fn project_g_TinyExpressionNeutralAST_2e_Multiplicative(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Multiplicative { let f = &self.slots[node.a as usize..node.a as usize + 5]; super::g_TinyExpressionNeutralAST_2e_Multiplicative { span: span_of(node), node_id: node.node_id as usize,
g_left: Box::new(self.project(source, f[0])),
g_op: self.list_at(f[1], f[2]).iter().map(|&v| self.text_in(source, v).to_owned()).collect(),
g_right: self.list_at(f[3], f[4]).iter().map(|&v| self.project(source, v)).collect(),
} }
fn project_g_TinyExpressionNeutralAST_2e_Postfix(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Postfix { let f = &self.slots[node.a as usize..node.a as usize + 3]; super::g_TinyExpressionNeutralAST_2e_Postfix { span: span_of(node), node_id: node.node_id as usize,
g_base: Box::new(self.project(source, f[0])),
g_suffixes: self.list_at(f[1], f[2]).iter().map(|&v| self.project(source, v)).collect(),
} }
fn project_g_TinyExpressionNeutralAST_2e_Slice(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Slice { let f = &self.slots[node.a as usize..node.a as usize + 3]; super::g_TinyExpressionNeutralAST_2e_Slice { span: span_of(node), node_id: node.node_id as usize,
g_start: { let v = f[0]; (v != NONE).then(|| Box::new(self.project(source, v))) },
g_end: { let v = f[1]; (v != NONE).then(|| Box::new(self.project(source, v))) },
g_step: { let v = f[2]; (v != NONE).then(|| Box::new(self.project(source, v))) },
} }
fn project_g_TinyExpressionNeutralAST_2e_MemberCall(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_MemberCall { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_TinyExpressionNeutralAST_2e_MemberCall { span: span_of(node), node_id: node.node_id as usize,
g_name: self.text_in(source, f[0]).to_owned(),
g_args: { let v = f[1]; (v != NONE).then(|| Box::new(self.project(source, v))) },
} }
fn project_g_TinyExpressionNeutralAST_2e_Numeral(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Numeral { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_TinyExpressionNeutralAST_2e_Numeral { span: span_of(node), node_id: node.node_id as usize,
g_text: self.text_in(source, f[0]).to_owned(),
} }
fn project_g_TinyExpressionNeutralAST_2e_Text(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Text { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_TinyExpressionNeutralAST_2e_Text { span: span_of(node), node_id: node.node_id as usize,
g_text: self.text_in(source, f[0]).to_owned(),
} }
fn project_g_TinyExpressionNeutralAST_2e_Variable(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Variable { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_TinyExpressionNeutralAST_2e_Variable { span: span_of(node), node_id: node.node_id as usize,
g_name: self.text_in(source, f[0]).to_owned(),
g_type: { let v = f[1]; (v != NONE).then(|| Box::new(self.project(source, v))) },
} }
fn project_g_TinyExpressionNeutralAST_2e_Cast(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Cast { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_TinyExpressionNeutralAST_2e_Cast { span: span_of(node), node_id: node.node_id as usize,
g_name: self.text_in(source, f[0]).to_owned(),
} }
fn project_g_TinyExpressionNeutralAST_2e_Paren(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Paren { let f = &self.slots[node.a as usize..node.a as usize + 3]; super::g_TinyExpressionNeutralAST_2e_Paren { span: span_of(node), node_id: node.node_id as usize,
g_value: Box::new(self.project(source, f[0])),
g_thenExpr: { let v = f[1]; (v != NONE).then(|| Box::new(self.project(source, v))) },
g_elseExpr: { let v = f[2]; (v != NONE).then(|| Box::new(self.project(source, v))) },
} }
fn project_g_TinyExpressionNeutralAST_2e_If(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_If { let f = &self.slots[node.a as usize..node.a as usize + 3]; super::g_TinyExpressionNeutralAST_2e_If { span: span_of(node), node_id: node.node_id as usize,
g_condition: Box::new(self.project(source, f[0])),
g_thenExpr: Box::new(self.project(source, f[1])),
g_elseExpr: Box::new(self.project(source, f[2])),
} }
fn project_g_TinyExpressionNeutralAST_2e_Match(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Match { let f = &self.slots[node.a as usize..node.a as usize + 3]; super::g_TinyExpressionNeutralAST_2e_Match { span: span_of(node), node_id: node.node_id as usize,
g_cases: self.list_at(f[0], f[1]).iter().map(|&v| self.project(source, v)).collect(),
g_defaultCase: Box::new(self.project(source, f[2])),
} }
fn project_g_TinyExpressionNeutralAST_2e_Case(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Case { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_TinyExpressionNeutralAST_2e_Case { span: span_of(node), node_id: node.node_id as usize,
g_condition: Box::new(self.project(source, f[0])),
g_value: Box::new(self.project(source, f[1])),
} }
fn project_g_TinyExpressionNeutralAST_2e_Default(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Default { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_TinyExpressionNeutralAST_2e_Default { span: span_of(node), node_id: node.node_id as usize,
g_value: Box::new(self.project(source, f[0])),
} }
fn project_g_TinyExpressionNeutralAST_2e_CaseValue(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_CaseValue { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_TinyExpressionNeutralAST_2e_CaseValue { span: span_of(node), node_id: node.node_id as usize,
g_value: Box::new(self.project(source, f[0])),
} }
fn project_g_TinyExpressionNeutralAST_2e_Function(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Function { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_TinyExpressionNeutralAST_2e_Function { span: span_of(node), node_id: node.node_id as usize,
g_name: self.text_in(source, f[0]).to_owned(),
g_args: { let v = f[1]; (v != NONE).then(|| Box::new(self.project(source, v))) },
} }
fn project_g_TinyExpressionNeutralAST_2e_Name(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Name { let f = &self.slots[node.a as usize..node.a as usize + 1]; super::g_TinyExpressionNeutralAST_2e_Name { span: span_of(node), node_id: node.node_id as usize,
g_text: self.text_in(source, f[0]).to_owned(),
} }
fn project_g_TinyExpressionNeutralAST_2e_External(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_External { let f = &self.slots[node.a as usize..node.a as usize + 4]; super::g_TinyExpressionNeutralAST_2e_External { span: span_of(node), node_id: node.node_id as usize,
g_type: { let v = f[0]; (v != NONE).then(|| self.text_in(source, v).to_owned()) },
g_className: { let v = f[1]; (v != NONE).then(|| Box::new(self.project(source, v))) },
g_name: self.text_in(source, f[2]).to_owned(),
g_args: { let v = f[3]; (v != NONE).then(|| Box::new(self.project(source, v))) },
} }
fn project_g_TinyExpressionNeutralAST_2e_Call(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Call { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_TinyExpressionNeutralAST_2e_Call { span: span_of(node), node_id: node.node_id as usize,
g_name: self.text_in(source, f[0]).to_owned(),
g_args: { let v = f[1]; (v != NONE).then(|| Box::new(self.project(source, v))) },
} }
fn project_g_TinyExpressionNeutralAST_2e_Arguments(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Arguments { let f = &self.slots[node.a as usize..node.a as usize + 2]; super::g_TinyExpressionNeutralAST_2e_Arguments { span: span_of(node), node_id: node.node_id as usize,
g_values: self.list_at(f[0], f[1]).iter().map(|&v| self.project(source, v)).collect(),
} }
fn project_g_TinyExpressionNeutralAST_2e_Argument(&self, source: &str, node: &TreeNode) -> super::g_TinyExpressionNeutralAST_2e_Argument { let f = &self.slots[node.a as usize..node.a as usize + 3]; super::g_TinyExpressionNeutralAST_2e_Argument { span: span_of(node), node_id: node.node_id as usize,
g_value: Box::new(self.project(source, f[0])),
g_thenExpr: { let v = f[1]; (v != NONE).then(|| Box::new(self.project(source, v))) },
g_elseExpr: { let v = f[2]; (v != NONE).then(|| Box::new(self.project(source, v))) },
} }
}
impl AstTree {
#[doc(hidden)] pub fn collect_value_spans(&self, source: &str, id: u32, path: &mut String, out: &mut Vec<ValueSpan>) { let _ = &source; let node = self.nodes[id as usize]; match node.kind { KIND_TEXT => out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: Some(self.text_in(source, id).to_owned()) }), KIND_NULL => {},
K_g_TinyExpressionNeutralAST_2e_Formula => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/codeBlocks"); for (i, &v) in self.items(id, 0).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/imports"); for (i, &v) in self.items(id, 2).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/declarations"); for (i, &v) in self.items(id, 4).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/annotations"); for (i, &v) in self.items(id, 6).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/expression"); self.collect_value_spans(source, self.slot(id, 8), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/methods"); for (i, &v) in self.items(id, 9).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_CodeBlock => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/source"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Import => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/className"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/method"); let v = self.slot(id, 1); if v != NONE { self.text_value_span(source, v, path, out); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/alias"); self.text_value_span(source, self.slot(id, 2), path, out); path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_QualifiedName => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/head"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/tail"); for (i, &v) in self.items(id, 1).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.text_value_span(source, v, path, out); path.truncate(len); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_TypeRef => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/explicit"); let v = self.slot(id, 0); if v != NONE { self.text_value_span(source, v, path, out); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 1), path, out); path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_VariableDeclaration => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/type"); let v = self.slot(id, 1); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/onlyIfAbsent"); let v = self.slot(id, 2); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/value"); let v = self.slot(id, 3); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/description"); let v = self.slot(id, 4); if v != NONE { self.text_value_span(source, v, path, out); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_OnlyIfAbsent => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
},
K_g_TinyExpressionNeutralAST_2e_Annotation => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/parameters"); for (i, &v) in self.items(id, 1).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_AnnotationParameter => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/value"); self.collect_value_spans(source, self.slot(id, 1), path, out); path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_MethodDeclaration => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/type"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 1), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/parameters"); let v = self.slot(id, 2); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/expression"); self.collect_value_spans(source, self.slot(id, 3), path, out); path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_MethodParameters => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/values"); for (i, &v) in self.items(id, 0).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_MethodParameter => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/type"); let v = self.slot(id, 1); if v != NONE { self.text_value_span(source, v, path, out); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Or => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/left"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/op"); for (i, &v) in self.items(id, 1).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.text_value_span(source, v, path, out); path.truncate(len); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/right"); for (i, &v) in self.items(id, 3).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_And => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/left"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/op"); for (i, &v) in self.items(id, 1).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.text_value_span(source, v, path, out); path.truncate(len); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/right"); for (i, &v) in self.items(id, 3).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Xor => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/left"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/op"); for (i, &v) in self.items(id, 1).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.text_value_span(source, v, path, out); path.truncate(len); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/right"); for (i, &v) in self.items(id, 3).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Comparison => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/left"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/op"); let v = self.slot(id, 1); if v != NONE { self.text_value_span(source, v, path, out); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/right"); let v = self.slot(id, 2); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Membership => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/value"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/candidates"); let v = self.slot(id, 1); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Additive => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/left"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/op"); for (i, &v) in self.items(id, 1).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.text_value_span(source, v, path, out); path.truncate(len); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/right"); for (i, &v) in self.items(id, 3).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Multiplicative => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/left"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/op"); for (i, &v) in self.items(id, 1).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.text_value_span(source, v, path, out); path.truncate(len); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/right"); for (i, &v) in self.items(id, 3).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Postfix => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/base"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/suffixes"); for (i, &v) in self.items(id, 1).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Slice => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/start"); let v = self.slot(id, 0); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/end"); let v = self.slot(id, 1); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/step"); let v = self.slot(id, 2); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_MemberCall => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/args"); let v = self.slot(id, 1); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Numeral => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/text"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Text => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/text"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Variable => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/type"); let v = self.slot(id, 1); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Cast => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Paren => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/value"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/thenExpr"); let v = self.slot(id, 1); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/elseExpr"); let v = self.slot(id, 2); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_If => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/condition"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/thenExpr"); self.collect_value_spans(source, self.slot(id, 1), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/elseExpr"); self.collect_value_spans(source, self.slot(id, 2), path, out); path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Match => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/cases"); for (i, &v) in self.items(id, 0).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/defaultCase"); self.collect_value_spans(source, self.slot(id, 2), path, out); path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Case => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/condition"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/value"); self.collect_value_spans(source, self.slot(id, 1), path, out); path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Default => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/value"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_CaseValue => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/value"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Function => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/args"); let v = self.slot(id, 1); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Name => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/text"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_External => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/type"); let v = self.slot(id, 0); if v != NONE { self.text_value_span(source, v, path, out); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/className"); let v = self.slot(id, 1); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 2), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/args"); let v = self.slot(id, 3); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Call => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/name"); self.text_value_span(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/args"); let v = self.slot(id, 1); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Arguments => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/values"); for (i, &v) in self.items(id, 0).iter().enumerate() { let len = path.len(); let _ = std::fmt::Write::write_fmt(path, format_args!("/{i}")); self.collect_value_spans(source, v, path, out); path.truncate(len); } path.truncate(len); }
},
K_g_TinyExpressionNeutralAST_2e_Argument => { out.push(ValueSpan { path: path.clone(), span: span_of(&node), text: None });
{ let len = path.len(); path.push_str("/fields/value"); self.collect_value_spans(source, self.slot(id, 0), path, out); path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/thenExpr"); let v = self.slot(id, 1); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
{ let len = path.len(); path.push_str("/fields/elseExpr"); let v = self.slot(id, 2); if v != NONE { self.collect_value_spans(source, v, path, out); } path.truncate(len); }
},
_ => unreachable!("unknown AST node kind"), } }
}
#[cfg(feature="json")] impl AstTree {
/// 根の canonical JSON（所有 `Ast::canonical_json` と byte 一致）。
pub fn canonical_json(&self) -> Option<String> { self.root().map(|root| serde_json::to_string(&root.canonical_value()).expect("finite canonical AST")) }
}
#[cfg(feature="json")] impl<'t> NodeRef<'t> {
pub fn canonical_value(&self) -> serde_json::Value { let (tree, id) = (self.tree, self.id); let node = tree.nodes[id as usize]; let text = |v: u32| tree.text_in(&tree.source, v); let value = |v: u32| NodeRef { tree, id: v }.canonical_value(); let _ = (&text, &value); match node.kind { KIND_TEXT => serde_json::Value::String(text(id).to_owned()), KIND_NULL => serde_json::Value::Null,
K_g_TinyExpressionNeutralAST_2e_Formula => serde_json::json!({"fields":{
"annotations":(tree.items(id, 6).iter().map(|&v| value(v)).collect::<Vec<_>>()),
"codeBlocks":(tree.items(id, 0).iter().map(|&v| value(v)).collect::<Vec<_>>()),
"declarations":(tree.items(id, 4).iter().map(|&v| value(v)).collect::<Vec<_>>()),
"expression":(value(tree.slot(id, 8))),
"imports":(tree.items(id, 2).iter().map(|&v| value(v)).collect::<Vec<_>>()),
"methods":(tree.items(id, 9).iter().map(|&v| value(v)).collect::<Vec<_>>()),
},"span":span_of(&node),"type":"Formula"}),
K_g_TinyExpressionNeutralAST_2e_CodeBlock => serde_json::json!({"fields":{
"source":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"CodeBlock"}),
K_g_TinyExpressionNeutralAST_2e_Import => serde_json::json!({"fields":{
"alias":(text(tree.slot(id, 2))),
"className":(value(tree.slot(id, 0))),
"method":({ let v = tree.slot(id, 1); (v != NONE).then(|| text(v)) }),
},"span":span_of(&node),"type":"Import"}),
K_g_TinyExpressionNeutralAST_2e_QualifiedName => serde_json::json!({"fields":{
"head":(text(tree.slot(id, 0))),
"tail":(tree.items(id, 1).iter().map(|&v| text(v)).collect::<Vec<_>>()),
},"span":span_of(&node),"type":"QualifiedName"}),
K_g_TinyExpressionNeutralAST_2e_TypeRef => serde_json::json!({"fields":{
"explicit":({ let v = tree.slot(id, 0); (v != NONE).then(|| text(v)) }),
"name":(text(tree.slot(id, 1))),
},"span":span_of(&node),"type":"TypeRef"}),
K_g_TinyExpressionNeutralAST_2e_VariableDeclaration => serde_json::json!({"fields":{
"description":({ let v = tree.slot(id, 4); (v != NONE).then(|| text(v)) }),
"name":(text(tree.slot(id, 0))),
"onlyIfAbsent":({ let v = tree.slot(id, 2); (v != NONE).then(|| value(v)) }),
"type":({ let v = tree.slot(id, 1); (v != NONE).then(|| value(v)) }),
"value":({ let v = tree.slot(id, 3); (v != NONE).then(|| value(v)) }),
},"span":span_of(&node),"type":"VariableDeclaration"}),
K_g_TinyExpressionNeutralAST_2e_OnlyIfAbsent => serde_json::json!({"fields":{
},"span":span_of(&node),"type":"OnlyIfAbsent"}),
K_g_TinyExpressionNeutralAST_2e_Annotation => serde_json::json!({"fields":{
"name":(text(tree.slot(id, 0))),
"parameters":(tree.items(id, 1).iter().map(|&v| value(v)).collect::<Vec<_>>()),
},"span":span_of(&node),"type":"Annotation"}),
K_g_TinyExpressionNeutralAST_2e_AnnotationParameter => serde_json::json!({"fields":{
"name":(text(tree.slot(id, 0))),
"value":(value(tree.slot(id, 1))),
},"span":span_of(&node),"type":"AnnotationParameter"}),
K_g_TinyExpressionNeutralAST_2e_MethodDeclaration => serde_json::json!({"fields":{
"expression":(value(tree.slot(id, 3))),
"name":(text(tree.slot(id, 1))),
"parameters":({ let v = tree.slot(id, 2); (v != NONE).then(|| value(v)) }),
"type":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"MethodDeclaration"}),
K_g_TinyExpressionNeutralAST_2e_MethodParameters => serde_json::json!({"fields":{
"values":(tree.items(id, 0).iter().map(|&v| value(v)).collect::<Vec<_>>()),
},"span":span_of(&node),"type":"MethodParameters"}),
K_g_TinyExpressionNeutralAST_2e_MethodParameter => serde_json::json!({"fields":{
"name":(text(tree.slot(id, 0))),
"type":({ let v = tree.slot(id, 1); (v != NONE).then(|| text(v)) }),
},"span":span_of(&node),"type":"MethodParameter"}),
K_g_TinyExpressionNeutralAST_2e_Or => serde_json::json!({"fields":{
"left":(value(tree.slot(id, 0))),
"op":(tree.items(id, 1).iter().map(|&v| text(v)).collect::<Vec<_>>()),
"right":(tree.items(id, 3).iter().map(|&v| value(v)).collect::<Vec<_>>()),
},"span":span_of(&node),"type":"Or"}),
K_g_TinyExpressionNeutralAST_2e_And => serde_json::json!({"fields":{
"left":(value(tree.slot(id, 0))),
"op":(tree.items(id, 1).iter().map(|&v| text(v)).collect::<Vec<_>>()),
"right":(tree.items(id, 3).iter().map(|&v| value(v)).collect::<Vec<_>>()),
},"span":span_of(&node),"type":"And"}),
K_g_TinyExpressionNeutralAST_2e_Xor => serde_json::json!({"fields":{
"left":(value(tree.slot(id, 0))),
"op":(tree.items(id, 1).iter().map(|&v| text(v)).collect::<Vec<_>>()),
"right":(tree.items(id, 3).iter().map(|&v| value(v)).collect::<Vec<_>>()),
},"span":span_of(&node),"type":"Xor"}),
K_g_TinyExpressionNeutralAST_2e_Comparison => serde_json::json!({"fields":{
"left":(value(tree.slot(id, 0))),
"op":({ let v = tree.slot(id, 1); (v != NONE).then(|| text(v)) }),
"right":({ let v = tree.slot(id, 2); (v != NONE).then(|| value(v)) }),
},"span":span_of(&node),"type":"Comparison"}),
K_g_TinyExpressionNeutralAST_2e_Membership => serde_json::json!({"fields":{
"candidates":({ let v = tree.slot(id, 1); (v != NONE).then(|| value(v)) }),
"value":(value(tree.slot(id, 0))),
},"span":span_of(&node),"type":"Membership"}),
K_g_TinyExpressionNeutralAST_2e_Additive => serde_json::json!({"fields":{
"left":(value(tree.slot(id, 0))),
"op":(tree.items(id, 1).iter().map(|&v| text(v)).collect::<Vec<_>>()),
"right":(tree.items(id, 3).iter().map(|&v| value(v)).collect::<Vec<_>>()),
},"span":span_of(&node),"type":"Additive"}),
K_g_TinyExpressionNeutralAST_2e_Multiplicative => serde_json::json!({"fields":{
"left":(value(tree.slot(id, 0))),
"op":(tree.items(id, 1).iter().map(|&v| text(v)).collect::<Vec<_>>()),
"right":(tree.items(id, 3).iter().map(|&v| value(v)).collect::<Vec<_>>()),
},"span":span_of(&node),"type":"Multiplicative"}),
K_g_TinyExpressionNeutralAST_2e_Postfix => serde_json::json!({"fields":{
"base":(value(tree.slot(id, 0))),
"suffixes":(tree.items(id, 1).iter().map(|&v| value(v)).collect::<Vec<_>>()),
},"span":span_of(&node),"type":"Postfix"}),
K_g_TinyExpressionNeutralAST_2e_Slice => serde_json::json!({"fields":{
"end":({ let v = tree.slot(id, 1); (v != NONE).then(|| value(v)) }),
"start":({ let v = tree.slot(id, 0); (v != NONE).then(|| value(v)) }),
"step":({ let v = tree.slot(id, 2); (v != NONE).then(|| value(v)) }),
},"span":span_of(&node),"type":"Slice"}),
K_g_TinyExpressionNeutralAST_2e_MemberCall => serde_json::json!({"fields":{
"args":({ let v = tree.slot(id, 1); (v != NONE).then(|| value(v)) }),
"name":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"MemberCall"}),
K_g_TinyExpressionNeutralAST_2e_Numeral => serde_json::json!({"fields":{
"text":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"Numeral"}),
K_g_TinyExpressionNeutralAST_2e_Text => serde_json::json!({"fields":{
"text":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"Text"}),
K_g_TinyExpressionNeutralAST_2e_Variable => serde_json::json!({"fields":{
"name":(text(tree.slot(id, 0))),
"type":({ let v = tree.slot(id, 1); (v != NONE).then(|| value(v)) }),
},"span":span_of(&node),"type":"Variable"}),
K_g_TinyExpressionNeutralAST_2e_Cast => serde_json::json!({"fields":{
"name":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"Cast"}),
K_g_TinyExpressionNeutralAST_2e_Paren => serde_json::json!({"fields":{
"elseExpr":({ let v = tree.slot(id, 2); (v != NONE).then(|| value(v)) }),
"thenExpr":({ let v = tree.slot(id, 1); (v != NONE).then(|| value(v)) }),
"value":(value(tree.slot(id, 0))),
},"span":span_of(&node),"type":"Paren"}),
K_g_TinyExpressionNeutralAST_2e_If => serde_json::json!({"fields":{
"condition":(value(tree.slot(id, 0))),
"elseExpr":(value(tree.slot(id, 2))),
"thenExpr":(value(tree.slot(id, 1))),
},"span":span_of(&node),"type":"If"}),
K_g_TinyExpressionNeutralAST_2e_Match => serde_json::json!({"fields":{
"cases":(tree.items(id, 0).iter().map(|&v| value(v)).collect::<Vec<_>>()),
"defaultCase":(value(tree.slot(id, 2))),
},"span":span_of(&node),"type":"Match"}),
K_g_TinyExpressionNeutralAST_2e_Case => serde_json::json!({"fields":{
"condition":(value(tree.slot(id, 0))),
"value":(value(tree.slot(id, 1))),
},"span":span_of(&node),"type":"Case"}),
K_g_TinyExpressionNeutralAST_2e_Default => serde_json::json!({"fields":{
"value":(value(tree.slot(id, 0))),
},"span":span_of(&node),"type":"Default"}),
K_g_TinyExpressionNeutralAST_2e_CaseValue => serde_json::json!({"fields":{
"value":(value(tree.slot(id, 0))),
},"span":span_of(&node),"type":"CaseValue"}),
K_g_TinyExpressionNeutralAST_2e_Function => serde_json::json!({"fields":{
"args":({ let v = tree.slot(id, 1); (v != NONE).then(|| value(v)) }),
"name":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"Function"}),
K_g_TinyExpressionNeutralAST_2e_Name => serde_json::json!({"fields":{
"text":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"Name"}),
K_g_TinyExpressionNeutralAST_2e_External => serde_json::json!({"fields":{
"args":({ let v = tree.slot(id, 3); (v != NONE).then(|| value(v)) }),
"className":({ let v = tree.slot(id, 1); (v != NONE).then(|| value(v)) }),
"name":(text(tree.slot(id, 2))),
"type":({ let v = tree.slot(id, 0); (v != NONE).then(|| text(v)) }),
},"span":span_of(&node),"type":"External"}),
K_g_TinyExpressionNeutralAST_2e_Call => serde_json::json!({"fields":{
"args":({ let v = tree.slot(id, 1); (v != NONE).then(|| value(v)) }),
"name":(text(tree.slot(id, 0))),
},"span":span_of(&node),"type":"Call"}),
K_g_TinyExpressionNeutralAST_2e_Arguments => serde_json::json!({"fields":{
"values":(tree.items(id, 0).iter().map(|&v| value(v)).collect::<Vec<_>>()),
},"span":span_of(&node),"type":"Arguments"}),
K_g_TinyExpressionNeutralAST_2e_Argument => serde_json::json!({"fields":{
"elseExpr":({ let v = tree.slot(id, 2); (v != NONE).then(|| value(v)) }),
"thenExpr":({ let v = tree.slot(id, 1); (v != NONE).then(|| value(v)) }),
"value":(value(tree.slot(id, 0))),
},"span":span_of(&node),"type":"Argument"}),
_ => unreachable!("unknown AST node kind"), } }
}
}
