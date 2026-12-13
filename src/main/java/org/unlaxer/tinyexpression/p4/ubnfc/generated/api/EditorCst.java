package org.unlaxer.tinyexpression.p4.ubnfc.generated.api;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Function;

/**
 * エディタ用の CST（#186）。Classic の {@code EditorCst}（固定 pin d3ea73e8、MIT）と同じ契約。
 *
 * <p>全文の解析が失敗したら、文末に補完の断片を上限つきで足して解析し直す。足した文字は原文の span・text に現れず、
 * {@code synthetic} と {@code MISSING} の欠陥だけが残る。回復した範囲は {@code ERROR} の欠陥になる。通常の解析・AST・
 * 診断には影響しない。位置は原文の Unicode コードポイントの半開区間。
 */
public record EditorCst(String source, Status status, Reason reason, List<Node> nodes, List<Defect> defects) {
    public enum Status { COMPLETE, PARTIAL, FAILED }
    public enum Reason { NONE, REPAIRED, SYNTAX, LIMIT, NO_COMPLETION, UNSAFE }
    public enum DefectKind { MISSING, ERROR }
    public record Capture(String name, Span span, boolean synthetic, String text) {}
    public record Node(String rule, Span span, boolean synthetic, List<Capture> captures) {
        public Node { captures = List.copyOf(captures); }
    }
    public record Defect(DefectKind kind, Span span, List<String> candidateRules) {
        public Defect { candidateRules = List.copyOf(candidateRules); }
    }
    /** 足す断片の数（0 から 8）と、解析し直す回数（0 から 4096）。 */
    public record Options(int maxFragments, int maxAttempts) {
        public static final Options DEFAULT = new Options(4, 256);
        public Options {
            if (maxFragments < 0 || maxFragments > 8 || maxAttempts < 0 || maxAttempts > 4096)
                throw new IllegalArgumentException("invalid editor source or completion limit");
        }
    }
    /** 規則の id・名前・本体の式（生成 parser が渡す）。本体の式の出現が、規則の出現になる。 */
    public record Rule(String id, String name, String body) {}

    public EditorCst { nodes = List.copyOf(nodes); defects = List.copyOf(defects); }

    /** {@link #repair} の {@code attempt} が使う解析の方針（観測と入力の終わりの扱いを固定する）。 */
    public static ParseOptions observed(ParseOptions base) {
        return new ParseOptions(false, true, true, base.memo(), base.scanners(), base.maxDepth(), true, base.diagnostics(),
            base.ll1(), false, base.bindings(), base.lexingMode(), false, base.preserveTrivia());
    }
    /**
     * 別の入口・registry で解析する呼出し側の口。{@code attempt} は {@link #observed} の方針で全文を解析する。
     * 再実行すると結果が変わり得る解析なら {@code replayable} を false にする（文末の補完を試さず {@code UNSAFE}）。
     */
    public static EditorCst repair(String source, List<String> completions, Options options, List<Rule> rules, boolean replayable,
                                   Function<String, ? extends ParseResult<?>> attempt) {
        int length = source.codePointCount(0, source.length());
        if (length > 65536 || source.codePoints().anyMatch(value -> value >= 0xD800 && value <= 0xDFFF))
            throw new IllegalArgumentException("invalid editor source or completion limit");
        ParseResult<?> original = attempt.apply(source);
        if (original.ok()) return snapshot(source, length, original, rules, false);
        if (!replayable) return failed(source, Reason.UNSAFE);
        var candidates = new LinkedHashSet<String>();
        for (String value : completions)
            if (!value.isEmpty() && value.codePointCount(0, value.length()) <= 64) candidates.add(value);
        record Suffix(String text, int fragments) {}
        var pending = new ArrayDeque<Suffix>(List.of(new Suffix("", 0)));
        int attempts = 0;
        boolean depthLimit = false;
        while (!pending.isEmpty()) {
            Suffix next = pending.removeFirst();
            if (next.fragments() >= options.maxFragments()) { depthLimit = true; continue; }
            for (String completion : candidates) {
                if (attempts++ >= options.maxAttempts()) return failed(source, Reason.LIMIT);
                String suffix = next.text() + completion;
                ParseResult<?> result = attempt.apply(source + suffix);
                if (result.ok()) return snapshot(source, length, result, rules, true);
                if (farthest(result) >= length + suffix.codePointCount(0, suffix.length()))
                    pending.addLast(new Suffix(suffix, next.fragments() + 1));
            }
        }
        return failed(source, depthLimit ? Reason.LIMIT : farthest(original) < length ? Reason.SYNTAX : Reason.NO_COMPLETION);
    }
    private static EditorCst failed(String source, Reason reason) { return new EditorCst(source, Status.FAILED, reason, List.of(), List.of()); }
    private static int farthest(ParseResult<?> result) { return result.nativeFailure() == null ? 0 : result.nativeFailure().offset(); }

    private static final class Building {
        final String rule; final Span span; final boolean synthetic; final List<Capture> captures = new ArrayList<>();
        Building(String rule, Span span, int length) {
            this.rule = rule; this.span = clipped(span, length); this.synthetic = span.end() > length;
        }
        boolean contains(Span other) { return span.start() <= other.start() && other.end() <= span.end(); }
        int width() { return span.end() - span.start(); }
    }
    private static Span clipped(Span span, int length) { return new Span(Math.min(span.start(), length), Math.min(span.end(), length)); }
    private static EditorCst snapshot(String source, int length, ParseResult<?> result, List<Rule> rules, boolean repaired) {
        var names = new java.util.HashMap<String, String>();
        var bodies = new java.util.HashMap<String, String>();
        for (Rule rule : rules) { names.put(rule.id(), rule.name()); bodies.put(rule.id(), rule.body()); }
        record Owner(String rule, Span span) {}
        var owners = new java.util.HashMap<Owner, Building>();
        var nodes = new ArrayList<Building>();
        result.lexical().stream().filter(row -> row.exprId().equals(bodies.get(row.ruleId())))
            .sorted(Comparator.comparingLong(ParseResult.Lexical::occurrenceId)).forEach(row -> {
                var node = new Building(names.get(row.ruleId()), row.span(), length);
                nodes.add(node);
                owners.put(new Owner(row.ruleId(), row.span()), node);
            });
        for (var capture : result.captures()) {
            Building node = owners.get(new Owner(capture.ownerRuleId(), capture.ownerSpan()));
            if (node == null) continue;
            Span span = clipped(capture.span(), length);
            node.captures.add(new Capture(capture.name(), span, capture.span().end() > length, text(source, span)));
        }
        for (Building node : nodes)
            node.captures.sort(Comparator.comparingInt((Capture c) -> c.span().start()).thenComparingInt(c -> c.span().end()).thenComparing(Capture::name));
        // 回復した規則は本体を採用していないので規則の出現が無い。囲む最も内側の node の次に足す。
        for (var recovery : result.recoveries()) {
            var recovered = new Building(names.getOrDefault(recovery.ruleId(), recovery.ruleId()), recovery.span(), length);
            int at = nodes.size() - 1;
            while (at >= 0 && !nodes.get(at).contains(recovered.span)) at--;
            nodes.add(at + 1, recovered);
        }
        var defects = new ArrayList<Defect>();
        for (var recovery : result.recoveries()) {
            if (recovery.span().start() >= length) continue;
            Span span = clipped(recovery.span(), length);
            defects.add(new Defect(DefectKind.ERROR, span, candidateRules(nodes.stream().filter(node -> node.contains(span)).toList())));
        }
        if (repaired)
            defects.add(new Defect(DefectKind.MISSING, new Span(length, length), candidateRules(nodes.stream().filter(node -> node.synthetic).toList())));
        return new EditorCst(source, defects.isEmpty() ? Status.COMPLETE : Status.PARTIAL, repaired ? Reason.REPAIRED : Reason.NONE,
            nodes.stream().map(node -> new Node(node.rule, node.span, node.synthetic, node.captures)).toList(), defects);
    }
    private static List<String> candidateRules(List<Building> nodes) {
        return nodes.stream().sorted(Comparator.comparingInt(Building::width).thenComparing(node -> node.rule)).map(node -> node.rule).distinct().toList();
    }
    private static String text(String source, Span span) {
        int start = source.offsetByCodePoints(0, span.start());
        return source.substring(start, source.offsetByCodePoints(start, span.end() - span.start()));
    }

    /** Classic と同じ正準 JSON。位置と本文はすべて原文のもの。 */
    public String canonicalJson() {
        var out = new StringBuilder("{\"status\":\"").append(status).append("\",\"reason\":\"").append(reason)
            .append("\",\"sourceLength\":").append(source.codePointCount(0, source.length())).append(",\"nodes\":[");
        String comma = "";
        for (Node node : nodes) {
            out.append(comma).append("{\"rule\":"); comma = ",";
            quoted(out, node.rule());
            span(out, node.span()).append(",\"synthetic\":").append(node.synthetic()).append(",\"children\":[],\"captures\":[");
            String separator = "";
            for (Capture capture : node.captures()) {
                out.append(separator).append("{\"name\":"); separator = ",";
                quoted(out, capture.name());
                span(out, capture.span()).append(",\"synthetic\":").append(capture.synthetic()).append(",\"text\":");
                quoted(out, capture.text());
                out.append('}');
            }
            out.append("]}");
        }
        out.append("],\"defects\":["); comma = "";
        for (Defect defect : defects) {
            out.append(comma).append("{\"kind\":\"").append(defect.kind()).append('"'); comma = ",";
            span(out, defect.span()).append(",\"candidateRules\":[");
            String separator = "";
            for (String rule : defect.candidateRules()) { out.append(separator); separator = ","; quoted(out, rule); }
            out.append("]}");
        }
        return out.append("]}").toString();
    }
    private static StringBuilder span(StringBuilder out, Span span) {
        return out.append(",\"span\":[").append(span.start()).append(',').append(span.end()).append(']');
    }
    private static void quoted(StringBuilder out, String value) {
        out.append('"');
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '"' || ch == '\\') out.append('\\').append(ch);
            else if (ch < ' ') out.append(String.format("\\u%04x", (int) ch));
            else out.append(ch);
        }
        out.append('"');
    }
}
