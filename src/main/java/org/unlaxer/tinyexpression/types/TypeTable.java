package org.unlaxer.tinyexpression.types;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Supplier;
import org.unlaxer.tinyexpression.CalculationContext;
import org.unlaxer.tinyexpression.CalculationException;
import org.unlaxer.tinyexpression.p4.neutral.TypeNeutralReader;
import org.unlaxer.tinyexpression.p4.neutral.generated.api.Json;

/**
 * Types the user of the language defines, handed over as a table (issue #292).
 *
 * <p>The language itself knows {@code number}, {@code string}, {@code boolean} and {@code object}. A
 * table adds named types, the types of variables, and functions, without a change to the grammar or
 * an evaluator:
 *
 * <pre>{@code
 * {
 *   "types": {
 *     "Rank": {"candidates": ["gold", "silver", "bronze"]},
 *     "Yen": {"number": {"min": 0}},
 *     "Order": {"record": {"rank": "Rank", "total": "Yen", "paid": "boolean"}}
 *   },
 *   "variables": {"order": "Order", "rank": "Rank"},
 *   "functions": {
 *     "discount": {"args": ["Yen", "Rank"], "returns": "Yen", "class": "shop.Price", "method": "discount"}
 *   }
 * }
 * }</pre>
 *
 * <p>A type is only the shape of data: named candidates, a number with a range, a group of fields, one
 * of several types ({@code {"oneOf": ["Card", "Cash"]}}), or a list ({@code {"list": "Item"}}), the last
 * two since issue #293. There is no inheritance and no method. A type may contain itself only where a
 * value can end (in a list, or beside another alternative), and every walk goes down the parts of a
 * value, so it ends. {@code docs/type-tables.md} has the rules.
 *
 * <p>A calculator uses the table in effect while it is created: {@link #with}, a FormulaInfo block's
 * {@value #FORMULA_INFO_KEY} field, or {@code CalculatorCreatorRegistry.forBackend(backend, table)}.
 * The value of a record variable is a {@code Map<String, ?>} given with
 * {@link CalculationContext#setObject(String, Object)}, that of a list a {@code List<?>}. A record that is
 * one of several types says which one under the key {@value RecordFields#KIND}.
 *
 * <p>The Rust twin is {@code rust/tinyexpression-rs/src/type_table.rs}.
 */
public final class TypeTable {

  /** FormulaInfo block field that holds the JSON form of the table of that block. */
  public static final String FORMULA_INFO_KEY = "typeTable";

  private static final ThreadLocal<TypeTable> SCOPED = new ThreadLocal<>();

  /** Words that stand for something else where a bare name may be written. */
  private static final Set<String> RESERVED =
      Set.of("default", "if", "else", "match", "external", "call", "internal");
  private static final List<String> TYPE_WORDS = List.of("number", "Number", "float", "Float",
      "string", "String", "boolean", "Boolean", "object", "Object");

  /** Records inside one another. Values are checked down the records, one call for each. */
  private static final int MAX_DEPTH = 64;

  /** A type may contain itself through a list or {@code oneOf}, so a value may be deeper than its type. */
  private static final int MAX_VALUE_DEPTH = 256;

  private final Map<String, Shape> types = new TreeMap<>();
  private final Map<String, Type> variables = new TreeMap<>();
  private final Map<String, Function> functions = new TreeMap<>();

  private TypeTable() {}

  // ------------------------------------------------------------------ types

  /** A type by name: one the language has, or one of the table. */
  public record Type(String name) {
    public static final Type NUMBER = new Type("number");
    public static final Type STRING = new Type("string");
    public static final Type BOOLEAN = new Type("boolean");
    public static final Type OBJECT = new Type("object");

    /** The language's own type of a word, or null. */
    public static Type builtIn(String word) {
      return switch (word) {
        case "number", "Number", "float", "Float" -> NUMBER;
        case "string", "String" -> STRING;
        case "boolean", "Boolean" -> BOOLEAN;
        case "object", "Object" -> OBJECT;
        default -> null;
      };
    }

    public boolean isUser() {
      return builtIn(name) == null;
    }
  }

  /** What a named type is made of. */
  public sealed interface Shape {

    /**
     * The names a formula can compare a value of this type with, and a {@code match} has to cover;
     * null when it has none.
     */
    default List<String> cases() {
      return null;
    }

    /** What a message calls a type that the language sees as an {@code object}. */
    default String called() {
      return "a record";
    }
  }

  public record Candidates(List<String> names) implements Shape {
    @Override public List<String> cases() {
      return names;
    }
  }

  /** Both ends belong to the range; null is no end. */
  public record Range(Double min, Double max) implements Shape {
    public boolean contains(double value) {
      return !Double.isNaN(value) && (min == null || value >= min) && (max == null || value <= max);
    }

    /** {@code 0 or more}, {@code 9 or less}, {@code 0 to 9}. */
    @Override public String toString() {
      if (min == null) return max == null ? "any number" : text(max) + " or less";
      return max == null ? text(min) + " or more" : text(min) + " to " + text(max);
    }

    private static String text(double value) {
      return value == Math.rint(value) && Math.abs(value) < 1e15
          ? Long.toString((long) value) : Double.toString(value);
    }
  }

  public record RecordShape(Map<String, Type> fields) implements Shape {}

  /**
   * Records of the table, and the language's {@code string}, {@code number} and {@code boolean}. A value
   * says which one it is: a record by its {@link RecordFields#KIND}, any other by itself.
   */
  public record OneOf(List<Type> types) implements Shape {
    @Override public List<String> cases() {
      return types.stream().map(Type::name).toList();
    }

    @Override public String called() {
      return "one of several types";
    }
  }

  public record ListShape(Type element) implements Shape {
    @Override public String called() {
      return "a list";
    }
  }

  /** {@code className} and {@code method} compute it, as {@code external Class#method(…)}. */
  public record Function(List<Type> args, Type returns, String className, String method) {}

  /** The shape of a type of the table; null for the language's own types. */
  public Shape shape(Type type) {
    return type == null ? null : types.get(type.name());
  }

  public Type variable(String name) {
    return variables.get(name);
  }

  public Function function(String name) {
    return functions.get(name);
  }

  public Set<String> typeNames() {
    return types.keySet();
  }

  /** The types that have a candidate of this name. */
  public List<String> typesWithCandidate(String name) {
    return types.entrySet().stream()
        .filter(one -> one.getValue() instanceof Candidates all && all.names().contains(name))
        .map(Map.Entry::getKey).toList();
  }

  /** The language's own type a value of this type is. */
  public Type plain(Type type) {
    Shape shape = shape(type);
    if (shape == null) return type;
    return shape instanceof Candidates ? Type.STRING
        : shape instanceof Range ? Type.NUMBER : Type.OBJECT;
  }

  // ------------------------------------------------------------------ the table in effect

  /** The table in effect on this thread; null when there is none. */
  public static TypeTable current() {
    return SCOPED.get();
  }

  /** Runs {@code action} with {@code table} in effect on this thread; null means no table. */
  public static <T> T with(TypeTable table, Supplier<T> action) {
    TypeTable outer = SCOPED.get();
    set(table);
    try {
      return action.get();
    } finally {
      set(outer);
    }
  }

  private static void set(TypeTable table) {
    if (table == null) {
      SCOPED.remove();
    } else {
      SCOPED.set(table);
    }
  }

  /** What is wrong with a formula, in code points of its text. */
  public record Problem(int start, int end, String message) {}

  /**
   * Checks what a formula says about the types of this table without evaluating it: unknown types,
   * fields and candidates, and a {@code match} that misses a candidate. Empty when nothing is wrong.
   *
   * @throws IllegalArgumentException when the text does not have the shape of a formula
   */
  public Optional<Problem> check(String formula) {
    try {
      with(this, () -> TypeNeutralReader.read(formula))
          .orElseThrow(() -> new IllegalArgumentException("Parse failed: " + formula));
      return Optional.empty();
    } catch (TypeNeutralReader.TypeDecisionException wrong) {
      return Optional.of(
          new Problem(wrong.span().start(), wrong.span().end(), wrong.getMessage()));
    }
  }

  // ------------------------------------------------------------------ values from outside

  /** A variable or a field path a formula reads from outside, and the type the table gives it. */
  public record Input(String path, Type type) {}

  /** What a formula reads from outside; checked before the formula is evaluated. */
  public record Inputs(TypeTable table, List<Input> paths) {
    public static final Inputs NONE = new Inputs(null, List.of());

    /**
     * Checks the values the formula reads. A missing value or field is not an error here: it is
     * missing for the formula too, as any variable that was not given.
     *
     * @throws CalculationException when a value does not fit its type
     */
    public void check(CalculationContext context) {
      for (Input input : paths) {
        String path = input.path();
        // What a field is read from must be a record, or the field would only seem missing.
        for (int end = path.indexOf(RecordFields.SEPARATOR); end >= 0;
            end = path.indexOf(RecordFields.SEPARATOR, end + 1)) {
          Object owner = given(context, path.substring(0, end), Type.OBJECT);
          boolean list = RecordFields.readsList(path.substring(end + 1));
          require(owner == null || (list ? owner instanceof List : owner instanceof Map), owner,
              RecordFields.shown(path.substring(0, end)), list ? "a list" : "a record");
        }
        table.check(given(context, path, table.plain(input.type())), input.type(),
            RecordFields.shown(path), 0, new IdentityHashMap<>());
      }
    }

    /**
     * The value of a variable or field, looked up as its type first. A value of another kind is there
     * under another lookup.
     */
    private static Object given(CalculationContext context, String path, Type plain) {
      Object value = read(context, path, plain);
      for (Type kind : List.of(Type.NUMBER, Type.STRING, Type.BOOLEAN, Type.OBJECT)) {
        if (value == null) value = read(context, path, kind);
      }
      return value;
    }

    private static Object read(CalculationContext context, String path, Type kind) {
      if (kind.equals(Type.NUMBER)) return context.getNumber(path).orElse(null);
      if (kind.equals(Type.STRING)) return context.getString(path).orElse(null);
      if (kind.equals(Type.BOOLEAN)) return context.getBoolean(path).orElse(null);
      return context.getObject(path, Object.class).orElse(null);
    }
  }

  /**
   * {@code depth} is how far {@code value} is inside the value that was given. {@code seen}: the records
   * and lists in it that were looked at, with their types; a value may hold one in many places.
   */
  private void check(
      Object value, Type type, String path, int depth, Map<Object, Set<Type>> seen) {
    if (value == null) return;
    if ((value instanceof Map || value instanceof List)
        && !seen.computeIfAbsent(value, one -> new HashSet<>()).add(type)) {
      return;
    }
    if (depth > MAX_VALUE_DEPTH) {
      throw new CalculationException(
          "$" + path.split("\\.")[0] + " nests deeper than " + MAX_VALUE_DEPTH);
    }
    Shape shape = shape(type);
    if (shape instanceof Candidates all) {
      require(value instanceof String name && all.names().contains(name), value, path,
          "one of " + type.name() + " (" + String.join(", ", all.names()) + ")");
    } else if (shape instanceof Range range) {
      require(value instanceof Number, value, path, "a number");
      require(range.contains(((Number) value).doubleValue()), value, path,
          "in the range of " + type.name() + " (" + range + ")");
    } else if (shape instanceof RecordShape fields) {
      require(value instanceof Map, value, path, "a record (" + type.name() + ")");
      fields.fields().forEach(
          (name, of) -> check(((Map<?, ?>) value).get(name), of, path + "." + name, depth + 1, seen));
    } else if (shape instanceof OneOf one) {
      String names = type.name() + " (" + String.join(", ", one.cases()) + ")";
      String kind = RecordFields.kindOf(value);
      if (kind == null) {
        throw new CalculationException("$" + path + " does not say which of " + names
            + " it is: give it " + RecordFields.KIND);
      }
      if (!one.cases().contains(kind)) {
        throw new CalculationException("$" + path + " is not one of " + names + ": " + kind);
      }
      check(value, new Type(kind), path, depth, seen);
    } else if (shape instanceof ListShape list) {
      require(value instanceof List, value, path, "a list (" + type.name() + ")");
      int at = 0;
      for (Object element : (List<?>) value) {
        check(element, list.element(), path + ".at(" + at++ + ")", depth + 1, seen);
      }
    } else if (type.equals(Type.NUMBER)) {
      require(value instanceof Number, value, path, "a number");
    } else if (type.equals(Type.STRING)) {
      require(value instanceof String, value, path, "a string");
    } else if (type.equals(Type.BOOLEAN)) {
      require(value instanceof Boolean, value, path, "a boolean");
    }
  }

  private static void require(boolean fits, Object value, String path, String expected) {
    if (!fits) {
      throw new CalculationException("$" + path + " is not " + expected + ": " + value);
    }
  }

  // ------------------------------------------------------------------ reading the JSON form

  /**
   * Reads the JSON form.
   *
   * @throws IllegalArgumentException when it is wrong; the message says which entry
   */
  public static TypeTable parse(String json) {
    return new TypeTable().read(Json.read(json));
  }

  private TypeTable read(Object json) {
    Map<String, Object> parts = entries(json, "the type table");
    onlyKeys(parts, List.of("types", "variables", "functions"), "the type table");
    Map<String, Object> written = section(parts, "types");
    written.keySet().forEach(TypeTable::checkTypeName);
    written.forEach((name, shape) -> types.put(name, readShape(shape, "type " + name, written)));
    checkAlternatives();
    Map<String, Integer> depths = new HashMap<>();
    types.keySet().forEach(name -> depth(name, new ArrayList<>(), depths));
    checkEnds();
    section(parts, "variables").forEach((name, type) -> {
      String what = "variable " + name;
      checkName(name, what);
      variables.put(name, readType(type, what, written));
    });
    section(parts, "functions").forEach((name, function) -> {
      String what = "function " + name;
      checkName(name, what);
      if (RESERVED.contains(name) || TypeNeutralReader.isLanguageFunction(name)) {
        throw wrong(what + ": the language already uses this name");
      }
      functions.put(name, readFunction(name, function, what, written));
    });
    return this;
  }

  private static IllegalArgumentException wrong(String message) {
    return new IllegalArgumentException(message);
  }

  private static Map<String, Object> entries(Object json, String what) {
    if (!(json instanceof Map)) throw wrong(what + " must be a JSON object");
    return Json.object(json);
  }

  private static Map<String, Object> section(Map<String, Object> parts, String key) {
    return parts.containsKey(key) ? entries(parts.get(key), key) : Map.of();
  }

  private static void onlyKeys(Map<String, Object> entries, List<String> allowed, String what) {
    for (String key : entries.keySet()) {
      if (!allowed.contains(key)) {
        throw wrong(what + ": unknown key " + key + " (expected " + String.join(", ", allowed) + ")");
      }
    }
  }

  private static void checkName(String name, String what) {
    if (!name.matches("[A-Za-z_][A-Za-z0-9_]*")) {
      throw wrong(what + ": a name is letters, digits and _, and does not start with a digit");
    }
  }

  /** {@code $x as number} has no word boundary after {@code number}. */
  private static void checkTypeName(String name) {
    String what = "type " + name;
    checkName(name, what);
    if (TYPE_WORDS.stream().anyMatch(name::startsWith)) {
      throw wrong(what + ": a type name cannot start with a type word (number, string, ...)");
    }
  }

  /** Whether a bare name means something else. {@code true} and {@code false} have no word boundary either. */
  private static boolean isTaken(String name) {
    return RESERVED.contains(name) || name.startsWith("true") || name.startsWith("false");
  }

  private static void checkCandidate(String name, String what) {
    checkName(name, what + ": candidate " + name);
    if (isTaken(name)) {
      throw wrong(what + ": candidate " + name + ": the language already uses this name");
    }
  }

  private static Type readType(Object json, String what, Map<String, Object> written) {
    if (!(json instanceof String name)) throw wrong(what + ": a type is written as its name");
    Type builtIn = Type.builtIn(name);
    if (builtIn == null && !written.containsKey(name)) {
      throw wrong(what + ": unknown type " + name);
    }
    return builtIn != null ? builtIn : new Type(name);
  }

  private static Shape readShape(Object json, String what, Map<String, Object> written) {
    Map<String, Object> entries = entries(json, what);
    if (entries.size() != 1) throw wrong(what + ": write one of candidates, number, record, oneOf, list");
    String kind = entries.keySet().iterator().next();
    Object body = entries.get(kind);
    switch (kind) {
      case "candidates" -> {
        if (!(body instanceof List<?> items)) {
          throw wrong(what + ": candidates must be a JSON array");
        }
        List<String> names = new ArrayList<>();
        for (Object item : items) {
          if (!(item instanceof String name)) {
            throw wrong(what + ": a candidate is written as its name");
          }
          checkCandidate(name, what);
          if (names.contains(name)) throw wrong(what + ": " + name + " is written twice");
          names.add(name);
        }
        if (names.isEmpty()) throw wrong(what + ": write at least one candidate");
        return new Candidates(List.copyOf(names));
      }
      case "number" -> {
        Map<String, Object> limits = entries(body, what);
        onlyKeys(limits, List.of("min", "max"), what);
        Double min = limit(limits, "min", what);
        Double max = limit(limits, "max", what);
        if (min != null && max != null && min > max) {
          throw wrong(what + ": min is greater than max");
        }
        return new Range(min, max);
      }
      case "record" -> {
        Map<String, Type> fields = new LinkedHashMap<>();
        entries(body, what).forEach((name, type) -> {
          String field = what + ": field " + name;
          checkName(name, field);
          if (name.equals("in")) throw wrong(field + ": the language already uses this name");
          fields.put(name, readType(type, field, written));
        });
        return new RecordShape(java.util.Collections.unmodifiableMap(fields));
      }
      case "oneOf" -> {
        if (!(body instanceof List<?> items)) {
          throw wrong(what + ": oneOf must be a JSON array of types");
        }
        List<Type> all = new ArrayList<>();
        for (Object item : items) {
          Type type = readType(item, what, written);
          if (all.contains(type)) throw wrong(what + ": " + type.name() + " is written twice");
          all.add(type);
        }
        if (all.isEmpty()) throw wrong(what + ": write at least one alternative");
        return new OneOf(List.copyOf(all));
      }
      case "list" -> {
        return new ListShape(readType(body, what, written));
      }
      default -> throw wrong(
          what + ": unknown key " + kind + " (expected candidates, number, record, oneOf, list)");
    }
  }

  private static Double limit(Map<String, Object> limits, String key, String what) {
    if (!limits.containsKey(key)) return null;
    if (limits.get(key) instanceof BigDecimal value && Double.isFinite(value.doubleValue())) {
      return value.doubleValue();
    }
    throw wrong(what + ": " + key + " must be a number");
  }

  private static Function readFunction(
      String name, Object json, String what, Map<String, Object> written) {
    Map<String, Object> entries = entries(json, what);
    onlyKeys(entries, List.of("args", "returns", "class", "method"), what);
    if (!(entries.get("args") instanceof List<?> args)) {
      throw wrong(what + ": args must be a JSON array of types");
    }
    List<Type> types = args.stream().map(type -> readType(type, what, written)).toList();
    if (!entries.containsKey("returns")) throw wrong(what + ": returns is required");
    Type returns = readType(entries.get("returns"), what, written);
    if (!entries.containsKey("class")) throw wrong(what + ": class is required");
    String className = text(entries, "class", what);
    String method = entries.containsKey("method") ? text(entries, "method", what) : name;
    String word = "[A-Za-z_][A-Za-z0-9_]*";
    if (!className.matches(word + "(\\." + word + ")*") || !method.matches(word)) {
      throw wrong(what + ": class and method must be Java names");
    }
    return new Function(types, returns, className, method);
  }

  private static String text(Map<String, Object> entries, String key, String what) {
    if (entries.get(key) instanceof String text) return text;
    throw wrong(what + ": " + key + " must be a string");
  }

  /** A value must say which alternative it is, so only what can say so may be one. */
  private void checkAlternatives() {
    types.forEach((name, shape) -> {
      if (!(shape instanceof OneOf one)) return;
      for (Type type : one.types()) {
        String what = "type " + name + ": alternative " + type.name();
        if (type.isUser() ? !(shape(type) instanceof RecordShape) : type.equals(Type.OBJECT)) {
          throw wrong(what + ": it must be a record of the table, string, number or boolean");
        }
        if (type.isUser() && isTaken(type.name())) {
          throw wrong(what + ": the language already uses this name");
        }
      }
    });
  }

  /**
   * Every type must have a value that ends: {@code {"A": {"record": {"b": "B"}}, "B": {"oneOf": ["A"]}}}
   * has none.
   */
  private void checkEnds() {
    List<String> open = List.copyOf(types.keySet());
    while (true) {
      Set<String> before = Set.copyOf(open);
      java.util.function.Predicate<Type> ends = type -> !before.contains(type.name());
      List<String> left = open.stream().filter(name -> {
        Shape shape = types.get(name);
        return shape instanceof RecordShape record && !record.fields().values().stream().allMatch(ends)
            || shape instanceof OneOf one && one.types().stream().noneMatch(ends);
      }).toList();
      if (left.isEmpty()) return;
      if (left.size() == open.size()) {
        throw wrong("type " + left.get(0) + ": a value of it would never end");
      }
      open = left;
    }
  }

  /**
   * How many records are inside one another. A record that contains itself would have no end.
   * {@code known} keeps the answer for each type, so every type is looked at once.
   */
  private int depth(String name, List<String> path, Map<String, Integer> known) {
    if (known.containsKey(name)) return known.get(name);
    boolean again = path.contains(name);
    path.add(name);
    if (again) {
      throw wrong("type " + name + ": a record cannot contain itself ("
          + String.join(" > ", path) + ")");
    }
    int depth = 0;
    if (types.get(name) instanceof RecordShape shape) {
      if (path.size() > MAX_DEPTH) throw tooDeep(path.get(0));
      for (Type type : shape.fields().values()) {
        if (type.isUser()) depth = Math.max(depth, depth(type.name(), path, known));
      }
      depth++;
    }
    path.remove(path.size() - 1);
    if (depth > MAX_DEPTH) throw tooDeep(name);
    known.put(name, depth);
    return depth;
  }

  private static IllegalArgumentException tooDeep(String name) {
    return wrong("type " + name + ": records nest deeper than " + MAX_DEPTH);
  }
}
