package org.unlaxer.tinyexpression.p4.neutral.generated.internal;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import org.unlaxer.tinyexpression.p4.neutral.generated.api.Span;
import org.unlaxer.tinyexpression.p4.neutral.generated.api.ValueSpan;

/** Positions collected during mapping, keyed by event so equal or shared values keep their own spans. */
final class ValuePositions {
    record Field(String path, Positioned value) {}
    record Positioned(Span span, String text, List<Field> fields) {}

    private final Map<AstEvent, Positioned> nodes = new IdentityHashMap<>();
    private final Session session;
    private Map<String, Span> scannerSpans;

    ValuePositions(Session session) { this.session = session; }

    String scannerText(String text, int start, int end) {
        // A scanner may return identical or empty lexemes at different positions.
        String occurrence = new String(text);
        if (scannerSpans == null) scannerSpans = new IdentityHashMap<>();
        scannerSpans.put(occurrence, session.span(start, end));
        return occurrence;
    }

    private Span textSpan(AstEvent.Value raw) {
        Span scanned = scannerSpans == null ? null : scannerSpans.get(raw.text());
        return scanned == null ? session.span(raw.start(), raw.end()) : scanned;
    }

    void remember(AstEvent event, List<Field> fields) {
        nodes.put(event, new Positioned(session.span(event.start(), event.end()), null, fields));
    }

    void rememberIfAbsent(AstEvent event) {
        if (!nodes.containsKey(event)) remember(event, List.of());
    }

    void add(List<Field> fields, String path, AstEvent.Value raw, Object mapped) {
        if (mapped == null) return;
        Positioned value;
        if (mapped instanceof String text) {
            value = new Positioned(textSpan(raw), text, List.of());
        } else if (mapped instanceof Number) {
            // Legacy numeric IR maps to an int in Java. The table still carries the lexeme.
            String text = raw.text() == null ? session.source.substring(raw.start(), raw.end()).strip() : raw.text();
            value = new Positioned(textSpan(raw), text, List.of());
        } else if (!raw.nodes().isEmpty()) {
            value = nodes.get(raw.nodes().get(0));
            if (value == null) throw new IllegalStateException("Missing mapped node position");
        } else {
            // The operator leaf fallback synthesizes its sole value in the op list.
            Span span = session.span(raw.start(), raw.end());
            String text = session.source.substring(raw.start(), raw.end()).strip();
            value = new Positioned(span, null, List.of(new Field("/fields/op/0", new Positioned(span, text, List.of()))));
        }
        fields.add(new Field(path, value));
    }

    List<ValueSpan> flatten(AstEvent root) {
        Positioned value = nodes.get(root);
        if (value == null) return List.of();
        var rows = new ArrayList<ValueSpan>();
        var pending = new ArrayDeque<Field>();
        pending.push(new Field("", value));
        while (!pending.isEmpty()) {
            Field next = pending.pop();
            Positioned current = next.value();
            rows.add(new ValueSpan(next.path(), current.span(), current.text()));
            for (int i = current.fields().size() - 1; i >= 0; i--) {
                Field child = current.fields().get(i);
                pending.push(new Field(next.path() + child.path(), child.value()));
            }
        }
        return rows;
    }
}
