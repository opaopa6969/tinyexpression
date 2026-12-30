package org.unlaxer.tinyexpression.p4.neutral.generated.api;
/** {@code ownerRuleId} と {@code ownerSpan} は、この capture を持つ規則の出現（#186。分からなければ null）。 */
public record Capture(long occurrenceId, String siteId, String name, Span span, long completionOrder, long ruleCompletionOrder,
                      String ownerRuleId, Span ownerSpan) {
    public Capture(long occurrenceId, String siteId, String name, Span span, long completionOrder, long ruleCompletionOrder) {
        this(occurrenceId, siteId, name, span, completionOrder, ruleCompletionOrder, null, null);
    }
    public Capture(long occurrenceId, String siteId, String name, Span span, long completionOrder) {
        this(occurrenceId, siteId, name, span, completionOrder, completionOrder);
    }
}
