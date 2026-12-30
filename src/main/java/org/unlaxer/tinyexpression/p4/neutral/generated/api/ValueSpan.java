package org.unlaxer.tinyexpression.p4.neutral.generated.api;

/**
 * A mapped value at a canonical AST JSON pointer with a half-open code point span.
 * Entries are visited from parent to child in record declaration and list order.
 * Text is null for records and enums.
 */
public record ValueSpan(String path, Span span, String text) {}
