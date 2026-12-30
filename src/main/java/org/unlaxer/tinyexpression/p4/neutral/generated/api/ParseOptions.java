package org.unlaxer.tinyexpression.p4.neutral.generated.api;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
/**
 * 観測の要求。{@code occurrences} は公開する capture 出現表（D-035 の Java 版）、
 * {@code diagnostics} は診断観測（D-023）。どちらも false の認識専用経路は Match 木も
 * 診断 DAG も作らず、失敗・末尾入力の結果だけを診断モードで決定的に再解析する。
 *
 * <p>D-057: この 2 つは {@code buildAst=true} でも効く。AST だけが要るなら
 * {@code options.withObservations(false, false)} を使うと、出現表と診断を作らずに typed AST を組む
 * （typed AST と canonical JSON は要求した場合と完全に一致する。失敗・末尾入力は決定的に再解析される）。
 */
public record ParseOptions(boolean buildAst, boolean requireFullInput, boolean lexical,
                           boolean memo, Map<String, TokenScanner> scanners, int maxDepth,
                           boolean occurrences, boolean diagnostics, boolean ll1, boolean valueSpans,
                           Map<String, List<String>> bindings, LexingMode lexingMode, boolean collectLexemes, boolean preserveTrivia) {
    public enum LexingMode { DIRECT, TRIVIA_CACHE, TOKENS_LAZY, TOKENS_EAGER; public boolean isTokens() { return this == TOKENS_LAZY || this == TOKENS_EAGER; } }
    public static final int DEFAULT_MAX_DEPTH = 10_000;
    /**
     * {@code bindings} は custom ADAPTER の context が読む parse bindings（#164）。作成時に key と
     * 値の列を複製した不変の snapshot にする（列の順序・重複・空文字を保つ）。呼出し側が元の
     * Map / List を後で変えても、この解析と診断の再解析には影響しない。
     */
    public ParseOptions {
        java.util.Objects.requireNonNull(lexingMode);
        scanners = Map.copyOf(scanners);
        var snapshot = new LinkedHashMap<String, List<String>>();
        bindings.forEach((key, values) -> snapshot.put(key, List.copyOf(values)));
        bindings = java.util.Collections.unmodifiableMap(snapshot);
        if (maxDepth < 1) throw new IllegalArgumentException("maxDepth must be positive");
    }
    public ParseOptions(boolean buildAst, boolean requireFullInput, boolean lexical, boolean memo,
                        Map<String, TokenScanner> scanners, int maxDepth, boolean occurrences, boolean diagnostics,
                        boolean ll1, boolean valueSpans, Map<String, List<String>> bindings) {
        this(buildAst, requireFullInput, lexical, memo, scanners, maxDepth, occurrences, diagnostics, ll1, valueSpans, bindings, LexingMode.DIRECT);
    }
    public ParseOptions(boolean buildAst, boolean requireFullInput, boolean lexical, boolean memo,
                        Map<String, TokenScanner> scanners, int maxDepth, boolean occurrences, boolean diagnostics,
                        boolean ll1, boolean valueSpans, Map<String, List<String>> bindings, LexingMode lexingMode) {
        this(buildAst, requireFullInput, lexical, memo, scanners, maxDepth, occurrences, diagnostics, ll1, valueSpans, bindings, lexingMode, false, true);
    }
    public ParseOptions withLexemes(boolean preserveTrivia) {
        return new ParseOptions(buildAst, requireFullInput, lexical, memo, scanners, maxDepth, occurrences, diagnostics, ll1, valueSpans, bindings, lexingMode, true, preserveTrivia);
    }
    public ParseOptions withLexingMode(LexingMode mode) {
        return new ParseOptions(buildAst, requireFullInput, lexical, memo, scanners, maxDepth, occurrences, diagnostics, ll1, valueSpans, bindings, mode, collectLexemes, preserveTrivia);
    }
    public ParseOptions(boolean buildAst, boolean requireFullInput, boolean lexical, boolean memo,
                        Map<String, TokenScanner> scanners, int maxDepth, boolean occurrences, boolean diagnostics,
                        boolean ll1, boolean valueSpans) {
        this(buildAst, requireFullInput, lexical, memo, scanners, maxDepth, occurrences, diagnostics, ll1, valueSpans, Map.of());
    }
    public ParseOptions(boolean buildAst, boolean requireFullInput, boolean lexical, boolean memo,
                        Map<String, TokenScanner> scanners, int maxDepth, boolean occurrences, boolean diagnostics,
                        boolean ll1) {
        this(buildAst, requireFullInput, lexical, memo, scanners, maxDepth, occurrences, diagnostics, ll1, false);
    }
    public ParseOptions(boolean buildAst, boolean requireFullInput, boolean lexical, boolean memo,
                        Map<String, TokenScanner> scanners, int maxDepth, boolean occurrences, boolean diagnostics) {
        this(buildAst, requireFullInput, lexical, memo, scanners, maxDepth, occurrences, diagnostics, false);
    }
    /** 既存の呼出し形。観測は従来どおり全て要求する。 */
    public ParseOptions(boolean buildAst, boolean requireFullInput, boolean lexical, boolean memo, Map<String, TokenScanner> scanners, int maxDepth) {
        this(buildAst, requireFullInput, lexical, memo, scanners, maxDepth, true, true);
    }
    public ParseOptions(boolean buildAst, boolean requireFullInput, boolean lexical, boolean memo, Map<String, TokenScanner> scanners) {
        this(buildAst, requireFullInput, lexical, memo, scanners, DEFAULT_MAX_DEPTH);
    }
    public ParseOptions(boolean buildAst, boolean requireFullInput) { this(buildAst, requireFullInput, false, true, Map.of()); }
    /** D-023 の再解析用。解析は決定的なので観測は要求して解析し直したものと同一。 */
    public ParseOptions withDiagnostics() {
        return diagnostics ? this : new ParseOptions(buildAst, requireFullInput, lexical, memo, scanners, maxDepth, occurrences, true, ll1, valueSpans, bindings, lexingMode, collectLexemes, preserveTrivia);
    }
    /** A/B 計測用に観測要求だけを差し替える。 */
    public ParseOptions withObservations(boolean occurrences, boolean diagnostics) {
        return new ParseOptions(buildAst, requireFullInput, lexical, memo, scanners, maxDepth, occurrences, diagnostics, ll1, valueSpans, bindings, lexingMode, collectLexemes, preserveTrivia);
    }
    public ParseOptions withMemo(boolean memo) {
        return new ParseOptions(buildAst, requireFullInput, lexical, memo, scanners, maxDepth, occurrences, diagnostics, ll1, valueSpans, bindings, lexingMode, collectLexemes, preserveTrivia);
    }
    /** 認識専用で LL(1) 表を試す。表のない生成物や観測ありの解析にも渡せる。 */
    public ParseOptions withLl1(boolean ll1) {
        return new ParseOptions(buildAst, requireFullInput, lexical, memo, scanners, maxDepth, occurrences, diagnostics, ll1, valueSpans, bindings, lexingMode, collectLexemes, preserveTrivia);
    }
    /** Retain the positions of mapped values when building an AST. The default is off. */
    public ParseOptions withValueSpans(boolean valueSpans) {
        return new ParseOptions(buildAst, requireFullInput, lexical, memo, scanners, maxDepth, occurrences, diagnostics, ll1, valueSpans, bindings, lexingMode, collectLexemes, preserveTrivia);
    }
    /** 解析前に固定する parse bindings を差し替える（#164）。 */
    public ParseOptions withBindings(Map<String, List<String>> bindings) {
        return new ParseOptions(buildAst, requireFullInput, lexical, memo, scanners, maxDepth, occurrences, diagnostics, ll1, valueSpans, bindings, lexingMode, collectLexemes, preserveTrivia);
    }
    /** {@code name} の bindings の値。未登録の key は空列。 */
    public List<String> bindingValues(String name) {
        return bindings.getOrDefault(name, List.of());
    }
    public static final ParseOptions DEFAULT = new ParseOptions(true, true);
    /** 認識専用（D-023 / D-035 の二段構え）。出現表も診断観測も作らない。 */
    public static final ParseOptions RECOGNIZE = new ParseOptions(false, true, false, true, Map.of(), DEFAULT_MAX_DEPTH, false, false);
    public static final ParseOptions PREFIX = new ParseOptions(true, false);
}
