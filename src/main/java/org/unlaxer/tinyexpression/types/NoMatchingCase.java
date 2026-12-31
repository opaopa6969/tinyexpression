package org.unlaxer.tinyexpression.types;

import org.unlaxer.tinyexpression.CalculationException;

/**
 * Stands where the {@code default} of an exhaustive {@code match} would be (issue #292): the value was
 * none of the candidates, because it is missing or a function gave it.
 */
public final class NoMatchingCase {

  public static final String CLASS_NAME = "org.unlaxer.tinyexpression.types.NoMatchingCase";

  private NoMatchingCase() {}

  /** Never returns; the type lets generated code cast it to what the {@code match} gives. */
  public static Object fail() {
    throw new CalculationException(
        "no case of the match fits: the value is not one of the candidates");
  }
}
