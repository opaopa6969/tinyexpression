package org.unlaxer.tinyexpression.p4.neutral.generated;

public sealed interface TinyExpressionNeutralAST permits TinyExpressionNeutralAST.Formula, TinyExpressionNeutralAST.CodeBlock, TinyExpressionNeutralAST.Import, TinyExpressionNeutralAST.QualifiedName, TinyExpressionNeutralAST.TypeRef, TinyExpressionNeutralAST.VariableDeclaration, TinyExpressionNeutralAST.OnlyIfAbsent, TinyExpressionNeutralAST.Annotation, TinyExpressionNeutralAST.AnnotationParameter, TinyExpressionNeutralAST.MethodDeclaration, TinyExpressionNeutralAST.MethodParameters, TinyExpressionNeutralAST.MethodParameter, TinyExpressionNeutralAST.Or, TinyExpressionNeutralAST.And, TinyExpressionNeutralAST.Xor, TinyExpressionNeutralAST.Comparison, TinyExpressionNeutralAST.Membership, TinyExpressionNeutralAST.Additive, TinyExpressionNeutralAST.Multiplicative, TinyExpressionNeutralAST.Postfix, TinyExpressionNeutralAST.Slice, TinyExpressionNeutralAST.MemberCall, TinyExpressionNeutralAST.Numeral, TinyExpressionNeutralAST.Text, TinyExpressionNeutralAST.Variable, TinyExpressionNeutralAST.Cast, TinyExpressionNeutralAST.Paren, TinyExpressionNeutralAST.If, TinyExpressionNeutralAST.Match, TinyExpressionNeutralAST.Case, TinyExpressionNeutralAST.Default, TinyExpressionNeutralAST.CaseValue, TinyExpressionNeutralAST.Function, TinyExpressionNeutralAST.Name, TinyExpressionNeutralAST.External, TinyExpressionNeutralAST.Call, TinyExpressionNeutralAST.Arguments, TinyExpressionNeutralAST.Argument {
    record Formula(java.util.List<TinyExpressionNeutralAST.CodeBlock> codeBlocks, java.util.List<TinyExpressionNeutralAST.Import> imports, java.util.List<TinyExpressionNeutralAST.VariableDeclaration> declarations, java.util.List<TinyExpressionNeutralAST.Annotation> annotations, TinyExpressionNeutralAST.Or expression, java.util.List<TinyExpressionNeutralAST.MethodDeclaration> methods) implements TinyExpressionNeutralAST {
        public Formula {
            codeBlocks = java.util.List.copyOf(codeBlocks);
            imports = java.util.List.copyOf(imports);
            declarations = java.util.List.copyOf(declarations);
            annotations = java.util.List.copyOf(annotations);
            methods = java.util.List.copyOf(methods);
        }
    }
    record CodeBlock(java.lang.String source) implements TinyExpressionNeutralAST {
    }
    record Import(TinyExpressionNeutralAST.QualifiedName className, java.util.Optional<java.lang.String> method, java.lang.String alias) implements TinyExpressionNeutralAST {
        public Import {
            java.util.Objects.requireNonNull(method);
        }
    }
    record QualifiedName(java.lang.String head, java.util.List<java.lang.String> tail) implements TinyExpressionNeutralAST {
        public QualifiedName {
            tail = java.util.List.copyOf(tail);
        }
    }
    record TypeRef(java.util.Optional<java.lang.String> explicit, java.lang.String name) implements TinyExpressionNeutralAST {
        public TypeRef {
            java.util.Objects.requireNonNull(explicit);
        }
    }
    record VariableDeclaration(java.lang.String name, java.util.Optional<TinyExpressionNeutralAST.TypeRef> type, java.util.Optional<TinyExpressionNeutralAST.OnlyIfAbsent> onlyIfAbsent, java.util.Optional<TinyExpressionNeutralAST.Or> value, java.util.Optional<java.lang.String> description) implements TinyExpressionNeutralAST {
        public VariableDeclaration {
            java.util.Objects.requireNonNull(type);
            java.util.Objects.requireNonNull(onlyIfAbsent);
            java.util.Objects.requireNonNull(value);
            java.util.Objects.requireNonNull(description);
        }
    }
    record OnlyIfAbsent() implements TinyExpressionNeutralAST {
    }
    record Annotation(java.lang.String name, java.util.List<TinyExpressionNeutralAST.AnnotationParameter> parameters) implements TinyExpressionNeutralAST {
        public Annotation {
            parameters = java.util.List.copyOf(parameters);
        }
    }
    record AnnotationParameter(java.lang.String name, TinyExpressionNeutralAST.Or value) implements TinyExpressionNeutralAST {
    }
    record MethodDeclaration(java.lang.String type, java.lang.String name, java.util.Optional<TinyExpressionNeutralAST.MethodParameters> parameters, TinyExpressionNeutralAST.Or expression) implements TinyExpressionNeutralAST {
        public MethodDeclaration {
            java.util.Objects.requireNonNull(parameters);
        }
    }
    record MethodParameters(java.util.List<TinyExpressionNeutralAST.MethodParameter> values) implements TinyExpressionNeutralAST {
        public MethodParameters {
            values = java.util.List.copyOf(values);
        }
    }
    record MethodParameter(java.lang.String name, java.util.Optional<java.lang.String> type) implements TinyExpressionNeutralAST {
        public MethodParameter {
            java.util.Objects.requireNonNull(type);
        }
    }
    record Or(TinyExpressionNeutralAST.And left, java.util.List<java.lang.String> op, java.util.List<TinyExpressionNeutralAST.And> right) implements TinyExpressionNeutralAST {
        public Or {
            op = java.util.List.copyOf(op);
            right = java.util.List.copyOf(right);
        }
    }
    record And(TinyExpressionNeutralAST.Xor left, java.util.List<java.lang.String> op, java.util.List<TinyExpressionNeutralAST.Xor> right) implements TinyExpressionNeutralAST {
        public And {
            op = java.util.List.copyOf(op);
            right = java.util.List.copyOf(right);
        }
    }
    record Xor(TinyExpressionNeutralAST.Comparison left, java.util.List<java.lang.String> op, java.util.List<TinyExpressionNeutralAST.Comparison> right) implements TinyExpressionNeutralAST {
        public Xor {
            op = java.util.List.copyOf(op);
            right = java.util.List.copyOf(right);
        }
    }
    record Comparison(TinyExpressionNeutralAST.Membership left, java.util.Optional<java.lang.String> op, java.util.Optional<TinyExpressionNeutralAST.Membership> right) implements TinyExpressionNeutralAST {
        public Comparison {
            java.util.Objects.requireNonNull(op);
            java.util.Objects.requireNonNull(right);
        }
    }
    record Membership(TinyExpressionNeutralAST.Additive value, java.util.Optional<TinyExpressionNeutralAST.Arguments> candidates) implements TinyExpressionNeutralAST {
        public Membership {
            java.util.Objects.requireNonNull(candidates);
        }
    }
    record Additive(TinyExpressionNeutralAST.Multiplicative left, java.util.List<java.lang.String> op, java.util.List<TinyExpressionNeutralAST.Multiplicative> right) implements TinyExpressionNeutralAST {
        public Additive {
            op = java.util.List.copyOf(op);
            right = java.util.List.copyOf(right);
        }
    }
    record Multiplicative(TinyExpressionNeutralAST.Postfix left, java.util.List<java.lang.String> op, java.util.List<TinyExpressionNeutralAST.Postfix> right) implements TinyExpressionNeutralAST {
        public Multiplicative {
            op = java.util.List.copyOf(op);
            right = java.util.List.copyOf(right);
        }
    }
    record Postfix(java.lang.Object base, java.util.List<java.lang.Object> suffixes) implements TinyExpressionNeutralAST {
        public Postfix {
            suffixes = java.util.List.copyOf(suffixes);
        }
    }
    record Slice(java.util.Optional<TinyExpressionNeutralAST.Or> start, java.util.Optional<TinyExpressionNeutralAST.Or> end, java.util.Optional<TinyExpressionNeutralAST.Or> step) implements TinyExpressionNeutralAST {
        public Slice {
            java.util.Objects.requireNonNull(start);
            java.util.Objects.requireNonNull(end);
            java.util.Objects.requireNonNull(step);
        }
    }
    record MemberCall(java.lang.String name, java.util.Optional<TinyExpressionNeutralAST.Arguments> args) implements TinyExpressionNeutralAST {
        public MemberCall {
            java.util.Objects.requireNonNull(args);
        }
    }
    record Numeral(java.lang.String text) implements TinyExpressionNeutralAST {
    }
    record Text(java.lang.String text) implements TinyExpressionNeutralAST {
    }
    record Variable(java.lang.String name, java.util.Optional<TinyExpressionNeutralAST.TypeRef> type) implements TinyExpressionNeutralAST {
        public Variable {
            java.util.Objects.requireNonNull(type);
        }
    }
    record Cast(java.lang.String name) implements TinyExpressionNeutralAST {
    }
    record Paren(TinyExpressionNeutralAST.Or value, java.util.Optional<TinyExpressionNeutralAST.Or> thenExpr, java.util.Optional<TinyExpressionNeutralAST.Or> elseExpr) implements TinyExpressionNeutralAST {
        public Paren {
            java.util.Objects.requireNonNull(thenExpr);
            java.util.Objects.requireNonNull(elseExpr);
        }
    }
    record If(TinyExpressionNeutralAST.Or condition, TinyExpressionNeutralAST.Or thenExpr, TinyExpressionNeutralAST.Or elseExpr) implements TinyExpressionNeutralAST {
    }
    record Match(java.util.List<TinyExpressionNeutralAST.Case> cases, TinyExpressionNeutralAST.Default defaultCase) implements TinyExpressionNeutralAST {
        public Match {
            cases = java.util.List.copyOf(cases);
        }
    }
    record Case(TinyExpressionNeutralAST.Or condition, TinyExpressionNeutralAST.CaseValue value) implements TinyExpressionNeutralAST {
    }
    record Default(TinyExpressionNeutralAST.CaseValue value) implements TinyExpressionNeutralAST {
    }
    record CaseValue(TinyExpressionNeutralAST.Or value) implements TinyExpressionNeutralAST {
    }
    record Function(java.lang.String name, java.util.Optional<TinyExpressionNeutralAST.Arguments> args) implements TinyExpressionNeutralAST {
        public Function {
            java.util.Objects.requireNonNull(args);
        }
    }
    record Name(java.lang.String text) implements TinyExpressionNeutralAST {
    }
    record External(java.util.Optional<java.lang.String> type, java.util.Optional<TinyExpressionNeutralAST.QualifiedName> className, java.lang.String name, java.util.Optional<TinyExpressionNeutralAST.Arguments> args) implements TinyExpressionNeutralAST {
        public External {
            java.util.Objects.requireNonNull(type);
            java.util.Objects.requireNonNull(className);
            java.util.Objects.requireNonNull(args);
        }
    }
    record Call(java.lang.String name, java.util.Optional<TinyExpressionNeutralAST.Arguments> args) implements TinyExpressionNeutralAST {
        public Call {
            java.util.Objects.requireNonNull(args);
        }
    }
    record Arguments(java.util.List<TinyExpressionNeutralAST.Argument> values) implements TinyExpressionNeutralAST {
        public Arguments {
            values = java.util.List.copyOf(values);
        }
    }
    record Argument(TinyExpressionNeutralAST.Or value, java.util.Optional<TinyExpressionNeutralAST.Or> thenExpr, java.util.Optional<TinyExpressionNeutralAST.Or> elseExpr) implements TinyExpressionNeutralAST {
        public Argument {
            java.util.Objects.requireNonNull(thenExpr);
            java.util.Objects.requireNonNull(elseExpr);
        }
    }
}
