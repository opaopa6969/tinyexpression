package org.unlaxer.tinyexpression.p4.neutral.generated;

public sealed interface TinyExpressionNeutralAST permits TinyExpressionNeutralAST.Formula, TinyExpressionNeutralAST.CodeBlock, TinyExpressionNeutralAST.Import, TinyExpressionNeutralAST.QualifiedName, TinyExpressionNeutralAST.TypeRef, TinyExpressionNeutralAST.VariableDeclaration, TinyExpressionNeutralAST.OnlyIfAbsent, TinyExpressionNeutralAST.Annotation, TinyExpressionNeutralAST.AnnotationParameter, TinyExpressionNeutralAST.MethodDeclaration, TinyExpressionNeutralAST.MethodParameters, TinyExpressionNeutralAST.MethodParameter, TinyExpressionNeutralAST.Infix, TinyExpressionNeutralAST.Membership, TinyExpressionNeutralAST.Postfix, TinyExpressionNeutralAST.Field, TinyExpressionNeutralAST.Slice, TinyExpressionNeutralAST.MemberCall, TinyExpressionNeutralAST.Numeral, TinyExpressionNeutralAST.Text, TinyExpressionNeutralAST.Variable, TinyExpressionNeutralAST.Cast, TinyExpressionNeutralAST.Paren, TinyExpressionNeutralAST.If, TinyExpressionNeutralAST.Match, TinyExpressionNeutralAST.Case, TinyExpressionNeutralAST.Default, TinyExpressionNeutralAST.Function, TinyExpressionNeutralAST.Name, TinyExpressionNeutralAST.External, TinyExpressionNeutralAST.Call, TinyExpressionNeutralAST.Ternary {
    record Formula(java.util.List<TinyExpressionNeutralAST.CodeBlock> codeBlocks, java.util.List<TinyExpressionNeutralAST.Import> imports, java.util.List<TinyExpressionNeutralAST.VariableDeclaration> declarations, java.util.List<TinyExpressionNeutralAST.Annotation> annotations, java.lang.Object expression, java.util.List<TinyExpressionNeutralAST.MethodDeclaration> methods) implements TinyExpressionNeutralAST {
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
    record VariableDeclaration(java.lang.String name, java.util.Optional<TinyExpressionNeutralAST.TypeRef> type, java.util.Optional<TinyExpressionNeutralAST.OnlyIfAbsent> onlyIfAbsent, java.util.Optional<java.lang.Object> value, java.util.Optional<java.lang.String> description) implements TinyExpressionNeutralAST {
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
    record AnnotationParameter(java.lang.String name, java.lang.Object value) implements TinyExpressionNeutralAST {
    }
    record MethodDeclaration(java.lang.String type, java.lang.String name, java.util.Optional<TinyExpressionNeutralAST.MethodParameters> parameters, java.lang.Object expression) implements TinyExpressionNeutralAST {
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
    record Infix(java.util.List<java.lang.Object> items) implements TinyExpressionNeutralAST {
        public Infix {
            items = java.util.List.copyOf(items);
        }
    }
    record Membership(java.util.List<java.lang.Object> candidates) implements TinyExpressionNeutralAST {
        public Membership {
            candidates = java.util.List.copyOf(candidates);
        }
    }
    record Postfix(java.lang.Object base, java.util.List<java.lang.Object> suffixes) implements TinyExpressionNeutralAST {
        public Postfix {
            suffixes = java.util.List.copyOf(suffixes);
        }
    }
    record Field(java.lang.String name) implements TinyExpressionNeutralAST {
    }
    record Slice(java.util.Optional<java.lang.Object> start, java.util.Optional<java.lang.Object> end, java.util.Optional<java.lang.Object> step) implements TinyExpressionNeutralAST {
        public Slice {
            java.util.Objects.requireNonNull(start);
            java.util.Objects.requireNonNull(end);
            java.util.Objects.requireNonNull(step);
        }
    }
    record MemberCall(java.lang.String name, java.util.List<java.lang.Object> args) implements TinyExpressionNeutralAST {
        public MemberCall {
            args = java.util.List.copyOf(args);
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
    record Paren(java.lang.Object value, java.util.Optional<java.lang.Object> thenExpr, java.util.Optional<java.lang.Object> elseExpr) implements TinyExpressionNeutralAST {
        public Paren {
            java.util.Objects.requireNonNull(thenExpr);
            java.util.Objects.requireNonNull(elseExpr);
        }
    }
    record If(java.lang.Object condition, java.lang.Object thenExpr, java.lang.Object elseExpr) implements TinyExpressionNeutralAST {
    }
    record Match(java.util.List<TinyExpressionNeutralAST.Case> cases, java.util.Optional<TinyExpressionNeutralAST.Default> defaultCase) implements TinyExpressionNeutralAST {
        public Match {
            cases = java.util.List.copyOf(cases);
            java.util.Objects.requireNonNull(defaultCase);
        }
    }
    record Case(java.lang.Object condition, java.lang.Object value) implements TinyExpressionNeutralAST {
    }
    record Default(java.lang.Object value) implements TinyExpressionNeutralAST {
    }
    record Function(java.lang.String name, java.util.List<java.lang.Object> args) implements TinyExpressionNeutralAST {
        public Function {
            args = java.util.List.copyOf(args);
        }
    }
    record Name(java.lang.String text) implements TinyExpressionNeutralAST {
    }
    record External(java.util.Optional<java.lang.String> type, java.util.Optional<TinyExpressionNeutralAST.QualifiedName> className, java.lang.String name, java.util.List<java.lang.Object> args) implements TinyExpressionNeutralAST {
        public External {
            java.util.Objects.requireNonNull(type);
            java.util.Objects.requireNonNull(className);
            args = java.util.List.copyOf(args);
        }
    }
    record Call(java.lang.String name, java.util.List<java.lang.Object> args) implements TinyExpressionNeutralAST {
        public Call {
            args = java.util.List.copyOf(args);
        }
    }
    record Ternary(java.lang.Object condition, java.lang.Object thenExpr, java.lang.Object elseExpr) implements TinyExpressionNeutralAST {
    }
}
