package org.unlaxer.tinyexpression.p4.neutral;

/**
 * A decision the default P4 grammar makes only through the order in which it tries alternatives.
 * The type-neutral reading states each one explicitly and keeps it unchanged (issue #289); issue
 * #291 changes them one at a time. The Rust twin is {@code type_neutral::HiddenRule}.
 */
public enum HiddenRule {
  /** An expression that can be any type (a variable, a method call, an {@code if}) is a number. */
  NUMBER_FIRST("number-first"),
  /** An {@code if} can stand where any type is expected, whatever its branches are. */
  IF_IS_ANY("if-is-any"),
  /** A parenthesized ternary is a number expression, whatever its branches are. */
  TERNARY_IS_NUMBER("ternary-is-number"),
  /** {@code ==} between two operands of unknown type compares booleans inside a condition. */
  CONDITION_EQUALITY_IS_BOOLEAN("cond-eq-boolean"),
  /** A branch or argument that is a single comparison omits the boolean wrapper (shape only). */
  BARE_COMPARISON("bare-comparison"),
  /**
   * A formula that is only a variable with a written type is projected to that type. The projection
   * is shared with the default engine ({@code P4ResultFamilyProjection}), after this reader.
   */
  ROOT_HINT("root-hint");

  private final String id;

  HiddenRule(String id) {
    this.id = id;
  }

  /** The name used in issue #284 and {@code experiments/type-neutral}. */
  public String id() {
    return id;
  }
}
