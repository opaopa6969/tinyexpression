package org.unlaxer.tinyexpression.p4.neutral.generated;

public abstract class TinyExpressionNeutralEvaluator<T> {
    private DebugStrategy debugStrategy = DebugStrategy.NOOP;
    public void setDebugStrategy(DebugStrategy strategy) { debugStrategy = java.util.Objects.requireNonNull(strategy); }
    public T eval(TinyExpressionNeutralAST node) {
        debugStrategy.onEnter(node); T result = evalInternal(node); debugStrategy.onExit(node, result); return result;
    }
    private T evalInternal(TinyExpressionNeutralAST node) {
        if (node instanceof TinyExpressionNeutralAST.Formula n) return evalFormula(n);
        if (node instanceof TinyExpressionNeutralAST.CodeBlock n) return evalCodeBlock(n);
        if (node instanceof TinyExpressionNeutralAST.Import n) return evalImport(n);
        if (node instanceof TinyExpressionNeutralAST.QualifiedName n) return evalQualifiedName(n);
        if (node instanceof TinyExpressionNeutralAST.TypeRef n) return evalTypeRef(n);
        if (node instanceof TinyExpressionNeutralAST.VariableDeclaration n) return evalVariableDeclaration(n);
        if (node instanceof TinyExpressionNeutralAST.OnlyIfAbsent n) return evalOnlyIfAbsent(n);
        if (node instanceof TinyExpressionNeutralAST.Annotation n) return evalAnnotation(n);
        if (node instanceof TinyExpressionNeutralAST.AnnotationParameter n) return evalAnnotationParameter(n);
        if (node instanceof TinyExpressionNeutralAST.MethodDeclaration n) return evalMethodDeclaration(n);
        if (node instanceof TinyExpressionNeutralAST.MethodParameters n) return evalMethodParameters(n);
        if (node instanceof TinyExpressionNeutralAST.MethodParameter n) return evalMethodParameter(n);
        if (node instanceof TinyExpressionNeutralAST.Or n) return evalOr(n);
        if (node instanceof TinyExpressionNeutralAST.And n) return evalAnd(n);
        if (node instanceof TinyExpressionNeutralAST.Xor n) return evalXor(n);
        if (node instanceof TinyExpressionNeutralAST.Comparison n) return evalComparison(n);
        if (node instanceof TinyExpressionNeutralAST.Membership n) return evalMembership(n);
        if (node instanceof TinyExpressionNeutralAST.Additive n) return evalAdditive(n);
        if (node instanceof TinyExpressionNeutralAST.Multiplicative n) return evalMultiplicative(n);
        if (node instanceof TinyExpressionNeutralAST.Postfix n) return evalPostfix(n);
        if (node instanceof TinyExpressionNeutralAST.Slice n) return evalSlice(n);
        if (node instanceof TinyExpressionNeutralAST.MemberCall n) return evalMemberCall(n);
        if (node instanceof TinyExpressionNeutralAST.Numeral n) return evalNumeral(n);
        if (node instanceof TinyExpressionNeutralAST.Text n) return evalText(n);
        if (node instanceof TinyExpressionNeutralAST.Variable n) return evalVariable(n);
        if (node instanceof TinyExpressionNeutralAST.Cast n) return evalCast(n);
        if (node instanceof TinyExpressionNeutralAST.Paren n) return evalParen(n);
        if (node instanceof TinyExpressionNeutralAST.If n) return evalIf(n);
        if (node instanceof TinyExpressionNeutralAST.Match n) return evalMatch(n);
        if (node instanceof TinyExpressionNeutralAST.Case n) return evalCase(n);
        if (node instanceof TinyExpressionNeutralAST.Default n) return evalDefault(n);
        if (node instanceof TinyExpressionNeutralAST.CaseValue n) return evalCaseValue(n);
        if (node instanceof TinyExpressionNeutralAST.Function n) return evalFunction(n);
        if (node instanceof TinyExpressionNeutralAST.Name n) return evalName(n);
        if (node instanceof TinyExpressionNeutralAST.External n) return evalExternal(n);
        if (node instanceof TinyExpressionNeutralAST.Call n) return evalCall(n);
        if (node instanceof TinyExpressionNeutralAST.Arguments n) return evalArguments(n);
        if (node instanceof TinyExpressionNeutralAST.Argument n) return evalArgument(n);
        throw new IllegalStateException("unhandled node: " + node);
    }
    protected abstract T evalFormula(TinyExpressionNeutralAST.Formula node);
    protected abstract T evalCodeBlock(TinyExpressionNeutralAST.CodeBlock node);
    protected abstract T evalImport(TinyExpressionNeutralAST.Import node);
    protected abstract T evalQualifiedName(TinyExpressionNeutralAST.QualifiedName node);
    protected abstract T evalTypeRef(TinyExpressionNeutralAST.TypeRef node);
    protected abstract T evalVariableDeclaration(TinyExpressionNeutralAST.VariableDeclaration node);
    protected abstract T evalOnlyIfAbsent(TinyExpressionNeutralAST.OnlyIfAbsent node);
    protected abstract T evalAnnotation(TinyExpressionNeutralAST.Annotation node);
    protected abstract T evalAnnotationParameter(TinyExpressionNeutralAST.AnnotationParameter node);
    protected abstract T evalMethodDeclaration(TinyExpressionNeutralAST.MethodDeclaration node);
    protected abstract T evalMethodParameters(TinyExpressionNeutralAST.MethodParameters node);
    protected abstract T evalMethodParameter(TinyExpressionNeutralAST.MethodParameter node);
    protected abstract T evalOr(TinyExpressionNeutralAST.Or node);
    protected abstract T evalAnd(TinyExpressionNeutralAST.And node);
    protected abstract T evalXor(TinyExpressionNeutralAST.Xor node);
    protected abstract T evalComparison(TinyExpressionNeutralAST.Comparison node);
    protected abstract T evalMembership(TinyExpressionNeutralAST.Membership node);
    protected abstract T evalAdditive(TinyExpressionNeutralAST.Additive node);
    protected abstract T evalMultiplicative(TinyExpressionNeutralAST.Multiplicative node);
    protected abstract T evalPostfix(TinyExpressionNeutralAST.Postfix node);
    protected abstract T evalSlice(TinyExpressionNeutralAST.Slice node);
    protected abstract T evalMemberCall(TinyExpressionNeutralAST.MemberCall node);
    protected abstract T evalNumeral(TinyExpressionNeutralAST.Numeral node);
    protected abstract T evalText(TinyExpressionNeutralAST.Text node);
    protected abstract T evalVariable(TinyExpressionNeutralAST.Variable node);
    protected abstract T evalCast(TinyExpressionNeutralAST.Cast node);
    protected abstract T evalParen(TinyExpressionNeutralAST.Paren node);
    protected abstract T evalIf(TinyExpressionNeutralAST.If node);
    protected abstract T evalMatch(TinyExpressionNeutralAST.Match node);
    protected abstract T evalCase(TinyExpressionNeutralAST.Case node);
    protected abstract T evalDefault(TinyExpressionNeutralAST.Default node);
    protected abstract T evalCaseValue(TinyExpressionNeutralAST.CaseValue node);
    protected abstract T evalFunction(TinyExpressionNeutralAST.Function node);
    protected abstract T evalName(TinyExpressionNeutralAST.Name node);
    protected abstract T evalExternal(TinyExpressionNeutralAST.External node);
    protected abstract T evalCall(TinyExpressionNeutralAST.Call node);
    protected abstract T evalArguments(TinyExpressionNeutralAST.Arguments node);
    protected abstract T evalArgument(TinyExpressionNeutralAST.Argument node);
    public interface DebugStrategy {
        void onEnter(TinyExpressionNeutralAST node);
        void onExit(TinyExpressionNeutralAST node, Object result);
        DebugStrategy NOOP = new DebugStrategy() {
            public void onEnter(TinyExpressionNeutralAST node) {}
            public void onExit(TinyExpressionNeutralAST node, Object result) {}
        };
    }
    public static class StepCounterStrategy implements DebugStrategy {
        private int step;
        private final java.util.function.BiConsumer<Integer, TinyExpressionNeutralAST> onStep;
        public StepCounterStrategy(java.util.function.BiConsumer<Integer, TinyExpressionNeutralAST> onStep) { this.onStep = onStep; }
        public void onEnter(TinyExpressionNeutralAST node) { onStep.accept(step++, node); }
        public void onExit(TinyExpressionNeutralAST node, Object result) {}
    }
}
