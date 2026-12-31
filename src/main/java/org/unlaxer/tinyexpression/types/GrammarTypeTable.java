package org.unlaxer.tinyexpression.types;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.unlaxer.dsl.bootstrap.UBNFAST.*;
import org.unlaxer.dsl.bootstrap.UBNFModuleLoader;

/**
 * Makes a {@link TypeTable} from the {@code @mapping}s of an UBNF grammar (issue #293).
 *
 * <p>Every {@code @mapping} is a record whose fields are its {@code params}. What a field holds is read
 * from the rule: a capture of one mapped rule is that record, a capture of a choice one of several
 * types, a repeated capture a list, and anything without a {@code @mapping} the text it matched, a
 * {@code string}. A field that may be left out needs no mark: a missing field is allowed in any record.
 *
 * <p>With the table a formula can read the trees of the grammar. The table for the trees of
 * tinyexpression itself is {@code src/test/resources/type-table/grammar/}:
 *
 * <pre>{@code
 * mvn -q exec:java -Dexec.mainClass=org.unlaxer.tinyexpression.types.GrammarTypeTable \
 *   -Dexec.args="GRAMMAR.ubnf [--prefix Te] [--variable tree] [--check TABLE.json]"
 * }</pre>
 */
public final class GrammarTypeTable {

  private static final String TEXT = "string";

  /** What a field holds: names of mapped records and {@link #TEXT}; {@code many}: a list of them. */
  private record Held(Set<String> types, boolean many) {}

  private final Map<String, RuleDecl> rules = new LinkedHashMap<>();
  private final Map<String, Map<String, Held>> records = new LinkedHashMap<>();
  private final String prefix;
  /** The JSON of every type, by name. */
  private final Map<String, String> types = new LinkedHashMap<>();
  /** One of several types that more than one field holds is written once. */
  private final Map<Set<String>, String> choices = new LinkedHashMap<>();

  private GrammarTypeTable(GrammarDecl grammar, String prefix) {
    this.prefix = prefix;
    grammar.rules().forEach(rule -> rules.put(rule.name(), rule));
  }

  /**
   * The JSON form of the table.
   *
   * @param prefix goes before every name; a name of a type cannot start with {@code Number},
   *     {@code String}, ..., which the names in a grammar may do
   * @param variable a variable to give the type of the tree of the root rule; null for none
   * @throws IllegalArgumentException when the grammar has something a type table cannot say
   */
  public static String of(Path grammar, String prefix, String variable) throws IOException {
    GrammarDecl declared = UBNFModuleLoader.load(grammar).grammars().get(0);
    String json = new GrammarTypeTable(declared, prefix).table(variable);
    TypeTable.parse(json);
    return json;
  }

  private String table(String variable) {
    rules.values().forEach(this::record);
    if (records.isEmpty()) throw new IllegalArgumentException("the grammar has no @mapping");
    records.forEach((name, fields) -> {
      List<String> written = new ArrayList<>();
      fields.forEach((field, held) ->
          written.add(quoted(field) + ": " + quoted(typeOf(name + "_" + field, held))));
      types.put(prefix + name, "{\"record\": {" + String.join(", ", written) + "}}");
    });
    String all = types.entrySet().stream().map(one -> "    " + quoted(one.getKey()) + ": " + one.getValue())
        .collect(Collectors.joining(",\n"));
    String variables = variable == null ? ""
        : ",\n  \"variables\": {" + quoted(variable) + ": " + quoted(prefix + root()) + "}";
    return "{\n  \"types\": {\n" + all + "\n  }" + variables + "\n}\n";
  }

  private String root() {
    return rules.values().stream()
        .filter(rule -> rule.annotations().stream().anyMatch(RootAnnotation.class::isInstance))
        .map(GrammarTypeTable::mapping).filter(one -> one != null).map(MappingAnnotation::className)
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("the grammar has no @root with @mapping"));
  }

  private static String quoted(String name) {
    return "\"" + name + "\"";
  }

  /** The name of the type of a field. A type that has no name of its own gets one from {@code at}. */
  private String typeOf(String at, Held held) {
    String name = held.types().size() == 1 ? named(held.types().iterator().next())
        : choices.computeIfAbsent(held.types(), all -> {
          types.put(prefix + at, "{\"oneOf\": ["
              + all.stream().map(one -> quoted(named(one))).collect(Collectors.joining(", ")) + "]}");
          return prefix + at;
        });
    if (!held.many()) return name;
    String list = prefix + "List_of_" + (name.equals(TEXT) ? name : name.substring(prefix.length()));
    types.put(list, "{\"list\": " + quoted(name) + "}");
    return list;
  }

  private String named(String type) {
    return type.equals(TEXT) ? TEXT : prefix + type;
  }

  private static MappingAnnotation mapping(RuleDecl rule) {
    return rule.annotations().stream().filter(MappingAnnotation.class::isInstance)
        .map(MappingAnnotation.class::cast).findFirst().orElse(null);
  }

  // ------------------------------------------------------------------ from rules to records

  /** Adds the record of a rule. Rules may share one: a field then holds what it holds in any of them. */
  private void record(RuleDecl rule) {
    MappingAnnotation mapping = mapping(rule);
    if (mapping == null) return;
    Map<String, Held> captured = captures(rule.body());
    Map<String, Held> fields =
        records.computeIfAbsent(mapping.className(), name -> new LinkedHashMap<>());
    for (String param : mapping.paramNames()) {
      Held held = captured.get(param);
      if (held == null) {
        throw new IllegalArgumentException(
            "rule " + rule.name() + ": nothing is captured as @" + param);
      }
      Held before = fields.get(param);
      if (before != null && before.many() != held.many()) {
        throw new IllegalArgumentException("rule " + rule.name() + ": @" + param + " of "
            + mapping.className() + " is a list in one rule and not in another");
      }
      fields.put(param, before == null ? held : both(before, held, held.many()));
    }
  }

  private static Held both(Held one, Held other, boolean many) {
    Set<String> types = new TreeSet<>(one.types());
    types.addAll(other.types());
    return new Held(types, many);
  }

  private Map<String, Held> captures(RuleBody body) {
    Map<String, Held> found = new LinkedHashMap<>();
    if (body instanceof ChoiceBody choice) {
      // Of the alternatives only one is there.
      for (SequenceBody one : choice.alternatives()) {
        captures(one).forEach((name, held) -> found.merge(name, held,
            (before, next) -> both(before, next, before.many() || next.many())));
      }
      return found;
    }
    for (AnnotatedElement one : ((SequenceBody) body).elements()) {
      Map<String, Held> inside = new LinkedHashMap<>();
      boolean repeats = repeats(one.element());
      one.captureName().ifPresent(name -> inside.put(name,
          new Held(new TreeSet<>(produced(one.element(), new HashSet<>())), repeats)));
      for (RuleBody part : bodies(one.element())) {
        captures(part).forEach((name, held) ->
            inside.put(name, new Held(held.types(), held.many() || repeats)));
      }
      // Twice in a row is a list: `X @values { ',' X @values }`.
      inside.forEach((name, held) ->
          found.merge(name, held, (before, next) -> both(before, next, true)));
    }
    return found;
  }

  private static boolean repeats(AtomicElement element) {
    return element instanceof RepeatElement || element instanceof OneOrMoreElement
        || element instanceof SeparatedElement
        || element instanceof BoundedRepeatElement bounded && bounded.max() != 1;
  }

  /** The bodies written inside an element. */
  private static List<RuleBody> bodies(AtomicElement element) {
    if (element instanceof GroupElement one) return List.of(one.body());
    if (element instanceof OptionalElement one) return List.of(one.body());
    if (element instanceof RepeatElement one) return List.of(one.body());
    if (element instanceof OneOrMoreElement one) return bodies(one.body());
    if (element instanceof BoundedRepeatElement one) return bodies(one.body());
    if (element instanceof SeparatedElement one) return bodies(one.element());
    return List.of();
  }

  /** The records an element gives, or {@link #TEXT} when it has none. {@code seen}: the rules on the way. */
  private Set<String> produced(AtomicElement element, Set<String> seen) {
    if (element instanceof OneOrMoreElement one) return produced(one.body(), seen);
    if (element instanceof BoundedRepeatElement one) return produced(one.body(), seen);
    if (element instanceof SeparatedElement one) return produced(one.element(), seen);
    if (element instanceof RuleRefElement ref) {
      RuleDecl rule = ref.namespace().isPresent() ? null : rules.get(ref.name());
      if (rule == null) return Set.of(TEXT);
      MappingAnnotation mapping = mapping(rule);
      if (mapping != null) return Set.of(mapping.className());
      // A rule that comes back to itself adds nothing new.
      if (!seen.add(rule.name())) return Set.of();
      Set<String> found = produced(rule.body(), seen);
      seen.remove(rule.name());
      return found;
    }
    List<RuleBody> bodies = bodies(element);
    return bodies.isEmpty() ? Set.of(TEXT) : produced(bodies.get(0), seen);
  }

  private Set<String> produced(RuleBody body, Set<String> seen) {
    Set<String> found = new LinkedHashSet<>();
    if (body instanceof ChoiceBody choice) {
      choice.alternatives().forEach(one -> found.addAll(produced(one, seen)));
      return found;
    }
    // `'(' NumberExpression ')'` gives the expression: text counts only when there is nothing else.
    ((SequenceBody) body).elements().forEach(one -> found.addAll(produced(one.element(), seen)));
    if (found.size() > 1) found.remove(TEXT);
    return found;
  }

  // ------------------------------------------------------------------ command line

  public static void main(String[] args) throws IOException {
    String prefix = "";
    String variable = null;
    Path check = null;
    Path grammar = null;
    for (int i = 0; i < args.length; i++) {
      boolean value = i + 1 < args.length;
      if (args[i].equals("--prefix") && value) {
        prefix = args[++i];
      } else if (args[i].equals("--variable") && value) {
        variable = args[++i];
      } else if (args[i].equals("--check") && value) {
        check = Path.of(args[++i]);
      } else if (grammar == null && !args[i].startsWith("-")) {
        grammar = Path.of(args[i]);
      } else {
        throw new IllegalArgumentException("unexpected argument " + args[i]);
      }
    }
    if (grammar == null) {
      throw new IllegalArgumentException(
          "usage: GRAMMAR.ubnf [--prefix NAME] [--variable NAME] [--check TABLE.json]");
    }
    String table = of(grammar, prefix, variable);
    if (check == null) {
      System.out.print(table);
    } else if (!table.equals(Files.readString(check))) {
      throw new IllegalStateException(check + " is not the table of " + grammar + "; make it again");
    }
  }
}
