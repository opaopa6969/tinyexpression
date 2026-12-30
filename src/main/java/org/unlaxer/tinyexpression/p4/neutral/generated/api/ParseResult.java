package org.unlaxer.tinyexpression.p4.neutral.generated.api;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.unlaxer.tinyexpression.p4.neutral.generated.rt.ScopeStore;
public record ParseResult<N>(boolean ok, int consumedCp, int matchedCp, Optional<N> ast,
    Map<Object, Span> nodeSpans, List<Capture> captures, List<Lexical> lexical,
    Scope scope, Diagnostic diagnostics, Map<String, List<Capture>> catalogs, List<Recovery> recoveries,
    Failure nativeFailure, List<ValueSpan> valueSpans, List<CaptureBoundary> captureBoundaries, LexingSession lexing) {
    /**
     * {@code @nestedCaptures} の capture boundary の木（#172）。種類は {@code value} / {@code optional} /
     * {@code list}、位置は code point。AST を作った解析だけが mapping の順に持つ。
     */
    public record CaptureBoundary(String siteId, String name, String kind, Span span, List<CaptureBoundary> children) {
        public CaptureBoundary { children = List.copyOf(children); }
    }
    public record Failure(int offset, int consumed, int matched, List<String> expected) {
        public Failure { expected = List.copyOf(expected); }
    }
    /** Adopted recovery regions; all positions are Unicode code points. */
    public record Recovery(String ruleId, String mode, Span span, String syncPattern, Span skippedSpan,
                           Span syncSpan, List<Long> captureOccurrences, Diagnostic diagnostic) {
        public Recovery { captureOccurrences = List.copyOf(captureOccurrences); }
    }
    public record Lexical(long occurrenceId, long parentOccurrenceId, String ruleId, String exprId,
                          Span span, long completionOrder, String token) {
        public Lexical(long occurrenceId, long parentOccurrenceId, String ruleId, String exprId, Span span, long completionOrder) {
            this(occurrenceId, parentOccurrenceId, ruleId, exprId, span, completionOrder, null);
        }
    }
    public record Scope(List<ScopeStore.Decl> declarations, List<ScopeStore.Reference> references,
                        List<ScopeStore.Diagnostic> diagnostics, List<ScopeEvent> events, int depth, Map<String, ScopeStore.Decl> resolved) {
        public Scope { declarations = List.copyOf(declarations); references = List.copyOf(references); diagnostics = List.copyOf(diagnostics); events = List.copyOf(events); resolved = Map.copyOf(resolved); }
        public Scope(List<ScopeStore.Decl> declarations, List<ScopeStore.Reference> references, List<ScopeStore.Diagnostic> diagnostics, List<ScopeEvent> events) {
            this(declarations, references, diagnostics, events, 0, Map.of());
        }
        public Scope(List<ScopeStore.Decl> declarations, List<ScopeStore.Reference> references, List<ScopeStore.Diagnostic> diagnostics) {
            this(declarations, references, diagnostics, List.of(), 0, Map.of());
        }
    }
    public record ScopeEvent(long order, String action, String mode, String name, int offsetCp, int lengthCp) {}
    public ParseResult {
        nodeSpans = Collections.unmodifiableMap(copySpans(nodeSpans));
        captures = List.copyOf(captures); lexical = List.copyOf(lexical); catalogs = Map.copyOf(catalogs);
        recoveries = List.copyOf(recoveries);
        valueSpans = List.copyOf(valueSpans);
        captureBoundaries = List.copyOf(captureBoundaries);
    }
    public ParseResult(boolean ok, int consumedCp, int matchedCp, Optional<N> ast, Map<Object, Span> nodeSpans,
                       List<Capture> captures, List<Lexical> lexical, Scope scope, Diagnostic diagnostics,
                       Map<String, List<Capture>> catalogs, List<Recovery> recoveries, Failure nativeFailure,
                       List<ValueSpan> valueSpans, List<CaptureBoundary> captureBoundaries) {
        this(ok, consumedCp, matchedCp, ast, nodeSpans, captures, lexical, scope, diagnostics, catalogs, recoveries, nativeFailure, valueSpans, captureBoundaries, null);
    }
    public ParseResult<N> withLexing(LexingSession session) {
        return new ParseResult<>(ok, consumedCp, matchedCp, ast, nodeSpans, captures, lexical, scope, diagnostics, catalogs, recoveries, nativeFailure, valueSpans, captureBoundaries, session);
    }
    public ParseResult(boolean ok, int consumedCp, int matchedCp, Optional<N> ast, Map<Object, Span> nodeSpans,
                       List<Capture> captures, List<Lexical> lexical, Scope scope, Diagnostic diagnostics,
                       Map<String, List<Capture>> catalogs, List<Recovery> recoveries, Failure nativeFailure, List<ValueSpan> valueSpans) {
        this(ok, consumedCp, matchedCp, ast, nodeSpans, captures, lexical, scope, diagnostics, catalogs,
            recoveries, nativeFailure, valueSpans, List.of());
    }
    public ParseResult(boolean ok, int consumedCp, int matchedCp, Optional<N> ast, Map<Object, Span> nodeSpans,
                       List<Capture> captures, List<Lexical> lexical, Scope scope, Diagnostic diagnostics,
                       Map<String, List<Capture>> catalogs, List<Recovery> recoveries, Failure nativeFailure) {
        this(ok, consumedCp, matchedCp, ast, nodeSpans, captures, lexical, scope, diagnostics, catalogs,
            recoveries, nativeFailure, List.of());
    }
    public ParseResult(boolean ok, int consumedCp, int matchedCp, Optional<N> ast, Map<Object, Span> nodeSpans,
                       List<Capture> captures, List<Lexical> lexical, Scope scope, Diagnostic diagnostics,
                       Map<String, List<Capture>> catalogs) {
        this(ok, consumedCp, matchedCp, ast, nodeSpans, captures, lexical, scope, diagnostics, catalogs, List.of(), null);
    }
    public ParseResult(boolean ok, int consumedCp, int matchedCp, Optional<N> ast, Map<Object, Span> nodeSpans,
                       List<Capture> captures, List<Lexical> lexical, Scope scope, Diagnostic diagnostics,
                       Map<String, List<Capture>> catalogs, List<Recovery> recoveries) {
        this(ok, consumedCp, matchedCp, ast, nodeSpans, captures, lexical, scope, diagnostics, catalogs, recoveries, null);
    }
    /**
     * D-079: 呼出し側の表を複製する。{@code IdentityHashMap} は配列の clone で複製でき、
     * 複製構築子（entry を 1 件ずつ取り出して入れ直す）より確保も走査も少ない。中身は同じ。
     */
    @SuppressWarnings("unchecked")
    private static Map<Object, Span> copySpans(Map<Object, Span> spans) {
        if (spans.getClass() == IdentityHashMap.class) return (Map<Object, Span>) ((IdentityHashMap<Object, Span>) spans).clone();
        return new IdentityHashMap<>(spans);
    }
    public int consumed() { return consumedCp; }
    public int matched() { return matchedCp; }
    public <T> ParseResult<T> withAst(T node, Map<Object, Span> spans) {
        return withAst(node, spans, List.of());
    }
    public <T> ParseResult<T> withAst(T node, Map<Object, Span> spans, List<ValueSpan> values) {
        return withAst(node, spans, values, List.of());
    }
    public <T> ParseResult<T> withAst(T node, Map<Object, Span> spans, List<ValueSpan> values, List<CaptureBoundary> boundaries) {
        return new ParseResult<>(ok, consumedCp, matchedCp, Optional.ofNullable(node), spans,
            captures, lexical, scope, diagnostics, catalogs, recoveries, nativeFailure, values, boundaries, lexing);
    }
}
