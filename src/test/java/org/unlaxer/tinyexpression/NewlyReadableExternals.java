package org.unlaxer.tinyexpression;

/** The externals of {@code src/test/resources/newly-readable/cases.tsv} (#290). */
public class NewlyReadableExternals {
  /** The length of the greeting, so the answer shows the argument was the whole concatenation. */
  public float greet(CalculationContext context, String greeting) {
    return greeting.length();
  }

  public float check(CalculationContext context, boolean ok) {
    return ok ? 1 : 0;
  }
}
