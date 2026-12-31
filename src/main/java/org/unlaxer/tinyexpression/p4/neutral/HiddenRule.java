package org.unlaxer.tinyexpression.p4.neutral;

/**
 * A decision the typed grammar ({@code ubnfc}) makes only through the order in which it tries
 * alternatives, and what issue #291 made of it ({@code docs/type-neutral-reading.md}). The Rust
 * twin is {@code type_neutral::HiddenRule}.
 */
public enum HiddenRule {
  /**
   * Old: an expression that can be any type (a variable, a method call) is a number. Now: the type
   * written for it decides what {@code +}, {@code ==}, {@code match} and a declaration do with it;
   * only without one is it read as a number. Alone it is passed on as the value it has.
   */
  NUMBER_FIRST("number-first"),
  /**
   * An {@code if} can stand where any type is expected; that stays, because
   * {@code 'x' + if(…){1}else{2}} answers. Now its branches decide where the position leaves the
   * choice.
   */
  IF_IS_ANY("if-is-any"),
  /**
   * Old: a parenthesized ternary is a number expression only. Now also what its branches are, and
   * that where the position leaves the choice.
   */
  TERNARY_IS_NUMBER("ternary-is-number"),
  /**
   * Kept: {@code ==} between two operands of unknown type is a {@code BooleanEqualityExpr}, which
   * compares the kinds of the values (#282).
   */
  CONDITION_EQUALITY_IS_BOOLEAN("cond-eq-boolean"),
  /**
   * The shape is kept: a branch or argument that is a single comparison omits the boolean wrapper.
   * Old: {@code ==} between unknown operands compares numbers there. Now: as in a condition.
   */
  BARE_COMPARISON("bare-comparison"),
  /**
   * Kept: a formula that is only a variable with a written type is projected to that type. The
   * projection is shared with the typed engine ({@code P4ResultFamilyProjection}), after this
   * reader.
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
