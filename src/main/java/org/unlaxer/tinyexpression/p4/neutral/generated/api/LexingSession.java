package org.unlaxer.tinyexpression.p4.neutral.generated.api;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
/** 不変の原文と、未解析の末尾も含む遅延字句一覧。位置は code point。 */
public final class LexingSession {
    public record Lexeme(String kind, String name, Span span) {}
    /** @hidden 字句 runtime の UTF-16 境界。公開一覧は Lexeme の CP span を使う。 */
    public record Raw(String kind, String name, int start, int end, int terminal) {}
    private final String source;
    private final boolean preserveTrivia;
    private final List<Raw> seed;
    private final IntFunction<Raw> scanner;
    private List<Lexeme> parts;
    /** @hidden 字句 runtime から作る内部入口。 */
    public LexingSession(String source, boolean preserveTrivia, List<Raw> seed, IntFunction<Raw> scanner) {
        this.source = source; this.preserveTrivia = preserveTrivia; this.seed = List.copyOf(seed); this.scanner = scanner;
    }
    public String source() { return source; }
    public List<Lexeme> lexemes() {
        if (parts == null) {
            var raw = new ArrayList<>(seed);
            int position = raw.isEmpty() ? 0 : raw.get(raw.size() - 1).end();
            for (Raw part; (part = scanner.apply(position)) != null;) { raw.add(part); position = part.end(); }
            var result = new ArrayList<Lexeme>(); int cp = 0;
            for (var part : raw) {
                int end = cp + source.codePointCount(part.start(), part.end());
                if (preserveTrivia || part.kind().equals("token") || part.kind().equals("error")) result.add(new Lexeme(part.kind(), part.name(), new Span(cp, end)));
                cp = end;
            }
            parts = List.copyOf(result);
        }
        return parts;
    }
    public String text(Lexeme part) { return source.substring(source.offsetByCodePoints(0, part.span().start()), source.offsetByCodePoints(0, part.span().end())); }
}
