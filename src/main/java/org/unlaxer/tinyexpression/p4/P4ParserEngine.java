package org.unlaxer.tinyexpression.p4;

import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import java.util.logging.Logger;

/**
 * Which parser implementation sits behind {@link P4PreferredAstMapper}.
 *
 * <ul>
 *   <li>{@link #UBNFC} (default from 2.0.0 until issue #290): the dependency-free parser generated
 *       by ubnfc from the typed P4 grammar {@code tinyexpression-p4.ubnf}, vendored under
 *       {@code org.unlaxer.tinyexpression.p4.ubnfc.generated}
 *       (pin: {@code src/main/java/org/unlaxer/tinyexpression/p4/ubnfc/UBNFC_PIN}). Types are decided
 *       while parsing. Retained as the way back from {@link #TYPE_NEUTRAL} through 3.x (removal not before
 *       4.0); see {@code docs/type-neutral-reading.md}.</li>
 *   <li>{@link #CLASSIC} (unlaxer Classic; id {@code classic}, deprecated alias {@code legacy}):
 *       the pre-2.0 unlaxer combinator path ({@code TinyExpressionP4Parsers} +
 *       {@code TinyExpressionP4Mapper}). Retained through 2.x as an escape hatch; scheduled for
 *       removal in 3.0.</li>
 *   <li>{@link #TYPE_NEUTRAL} (id {@code type-neutral}, issue #289; <b>default since issue #290</b>):
 *       the ubnfc parser of the type-neutral grammar {@code tinyexpression-neutral.ubnf}, with the
 *       types decided after parsing ({@code org.unlaxer.tinyexpression.p4.neutral.TypeNeutralReader}).
 *       Same tree as {@link #UBNFC} for every formula both accept, and it also reads formulas that
 *       start with a variable inside a branch, an argument or a condition; see
 *       {@code docs/type-neutral-reading.md}.</li>
 * </ul>
 *
 * <p>Resolution order, most specific first:
 * <ol>
 *   <li>a scoped override: {@link #with(P4ParserEngine, Supplier)}, which is what
 *       {@code CalculatorCreatorRegistry.forBackend(backend, engine)} and a FormulaInfo block's
 *       {@code p4Engine:} field use;</li>
 *   <li>the system property {@value #SYSTEM_PROPERTY} ({@code ubnfc}, {@code classic} or
 *       {@code type-neutral}; the
 *       deprecated alias {@code legacy} is still accepted, see {@link #DEPRECATED_ALIAS});</li>
 *   <li>{@link #DEFAULT} = {@link #TYPE_NEUTRAL}.</li>
 * </ol>
 * An unrecognised value in either place is an error, never a silent fallback.
 */
public enum P4ParserEngine {
  UBNFC("ubnfc"),
  CLASSIC("classic"),
  TYPE_NEUTRAL("type-neutral");

  /** JVM-wide switch, e.g. {@code -Dtinyexpression.p4.engine=classic}. */
  public static final String SYSTEM_PROPERTY = "tinyexpression.p4.engine";

  /** FormulaInfo block field selecting the engine for that block, e.g. {@code p4Engine:classic}. */
  public static final String FORMULA_INFO_KEY = "p4Engine";

  /** Calculator marker holding the engine that built the calculator. */
  public static final String CALCULATOR_MARKER = "_tinyP4ParserEngine";

  /** The engine used when neither a scoped override nor the system property chooses one (#290). */
  public static final P4ParserEngine DEFAULT = TYPE_NEUTRAL;

  /**
   * Deprecated id for {@link #CLASSIC}, accepted anywhere an engine id is parsed. Removed in 3.0
   * along with {@link #CLASSIC} itself. Using it logs a one-time {@code WARNING}.
   */
  public static final String DEPRECATED_ALIAS = "legacy";

  private static final Logger LOGGER = Logger.getLogger(P4ParserEngine.class.getName());
  private static final AtomicBoolean DEPRECATED_ALIAS_WARNED = new AtomicBoolean(false);

  private static final ThreadLocal<P4ParserEngine> SCOPED = new ThreadLocal<>();

  private final String id;

  P4ParserEngine(String id) {
    this.id = id;
  }

  /** Lower-case identifier used by the system property and the FormulaInfo field. */
  public String id() {
    return id;
  }

  /**
   * Case-insensitive parse of {@code ubnfc} / {@code classic} / {@code type-neutral} (and the deprecated alias
   * {@code legacy}, which resolves to {@link #CLASSIC} and logs a one-time warning); empty for
   * blank or unknown.
   */
  public static Optional<P4ParserEngine> parse(String value) {
    if (value == null || value.isBlank()) {
      return Optional.empty();
    }
    String normalized = value.strip().toLowerCase(Locale.ROOT);
    for (P4ParserEngine engine : values()) {
      if (engine.id.equals(normalized)) {
        return Optional.of(engine);
      }
    }
    if (DEPRECATED_ALIAS.equals(normalized)) {
      warnDeprecatedAliasOnce();
      return Optional.of(CLASSIC);
    }
    return Optional.empty();
  }

  private static void warnDeprecatedAliasOnce() {
    if (DEPRECATED_ALIAS_WARNED.compareAndSet(false, true)) {
      LOGGER.warning("P4 parser engine id '" + DEPRECATED_ALIAS
          + "' is deprecated; use '" + CLASSIC.id() + "' instead (the alias is removed in 3.0)");
    }
  }

  /** Like {@link #parse(String)} but rejects unknown non-blank values. */
  public static Optional<P4ParserEngine> parseStrict(String value, String origin) {
    Optional<P4ParserEngine> parsed = parse(value);
    if (parsed.isEmpty() && value != null && !value.isBlank()) {
      throw new IllegalArgumentException("unknown P4 parser engine in " + origin + ": '" + value
          + "' (expected 'ubnfc', 'classic' or 'type-neutral')");
    }
    return parsed;
  }

  /** The engine in effect for the current thread (scoped override, then property, then default). */
  public static P4ParserEngine current() {
    P4ParserEngine scoped = SCOPED.get();
    if (scoped != null) {
      return scoped;
    }
    return configured();
  }

  /** The JVM-wide engine: the system property, else {@link #DEFAULT}. Ignores scoped overrides. */
  public static P4ParserEngine configured() {
    return parseStrict(System.getProperty(SYSTEM_PROPERTY), "-D" + SYSTEM_PROPERTY).orElse(DEFAULT);
  }

  /**
   * Runs {@code action} with {@code engine} in effect on this thread. {@code null} means
   * "no override" (the property / default applies). Nested calls restore the outer value.
   */
  public static <T> T with(P4ParserEngine engine, Supplier<T> action) {
    if (engine == null) {
      return action.get();
    }
    P4ParserEngine previous = SCOPED.get();
    SCOPED.set(engine);
    try {
      return action.get();
    } finally {
      if (previous == null) {
        SCOPED.remove();
      } else {
        SCOPED.set(previous);
      }
    }
  }

  public static void with(P4ParserEngine engine, Runnable action) {
    with(engine, () -> {
      action.run();
      return null;
    });
  }
}
