import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.unlaxer.tinyexpression.CalculationContext;
import org.unlaxer.tinyexpression.Calculator;
import org.unlaxer.tinyexpression.Source;
import org.unlaxer.tinyexpression.evaluator.javacode.SpecifiedExpressionTypes;
import org.unlaxer.tinyexpression.loader.model.CalculatorCreatorRegistry;
import org.unlaxer.tinyexpression.runtime.ExecutionBackend;

/**
 * 式と値の組（java-diff の golden と同じ形）を、選んだ実行方式で計算し、答えを TSV に並べる。
 *
 * usage: BackendProbe rows.jsonl out.tsv threads BACKEND...
 */
public final class BackendProbe {
  private static final ObjectMapper MAPPER = new ObjectMapper();

  public static void main(String[] args) throws Exception {
    Map<String, List<JsonNode>> groups = new LinkedHashMap<>();
    List<String> ids = new ArrayList<>();
    for (String line : Files.readAllLines(Path.of(args[0]))) {
      JsonNode row = MAPPER.readTree(line);
      ids.add(row.get("id").asText());
      groups.computeIfAbsent(row.get("formula").asText() + "\0" + row.get("rt").asText() + "\0"
          + row.get("nt").asText(), key -> new ArrayList<>()).add(row);
    }
    List<ExecutionBackend> backends = new ArrayList<>();
    for (int i = 3; i < args.length; i++) {
      backends.add(ExecutionBackend.valueOf(args[i]));
    }
    Map<String, String[]> answers = new ConcurrentHashMap<>();
    ids.forEach(id -> answers.put(id, new String[backends.size()]));
    ClassLoader loader = BackendProbe.class.getClassLoader();
    // 再帰する式は DSL_JAVA_CODE 系で必ずスタックがあふれるので、スタックは小さくして早く終わらせる。
    ExecutorService pool = Executors.newFixedThreadPool(Integer.parseInt(args[2]), task -> {
      Thread thread = new Thread(null, task, "probe", 4L << 20);
      thread.setContextClassLoader(loader);
      return thread;
    });
    List<Future<?>> running = new ArrayList<>();
    for (List<JsonNode> rows : groups.values()) {
      for (int b = 0; b < backends.size(); b++) {
        int backend = b;
        String className = "BackendProbe_" + running.size();
        running.add(pool.submit(
            () -> answer(backends.get(backend), className, rows, loader, answers, backend)));
      }
    }
    for (Future<?> one : running) {
      one.get();
    }
    pool.shutdown();
    try (PrintWriter out = new PrintWriter(args[1], "UTF-8")) {
      out.print("id");
      backends.forEach(backend -> out.print("\t" + backend));
      out.print("\n");
      for (String id : ids) {
        out.print(id + "\t" + String.join("\t", answers.get(id)) + "\n");
      }
    }
  }

  /** 1 つの式を 1 回だけ作り、値の組ごとに計算する。 */
  private static void answer(ExecutionBackend backend, String className, List<JsonNode> rows,
      ClassLoader loader, Map<String, String[]> answers, int column) {
    JsonNode first = rows.get(0);
    Object calculator;
    try {
      calculator = CalculatorCreatorRegistry.forBackend(backend).create(
          new Source(first.get("formula").asText()), className,
          new SpecifiedExpressionTypes(JavaDiffDriver.type(first.get("rt").asText()),
              JavaDiffDriver.type(first.get("nt").asText())), loader);
    } catch (Throwable failure) {
      calculator = failure;
    }
    for (JsonNode row : rows) {
      String shown;
      if (calculator instanceof Throwable failure) {
        shown = "CREATE " + root(failure);
      } else {
        try {
          shown = show(((Calculator) calculator).apply(context(row, loader)));
        } catch (Throwable failure) {
          shown = "APPLY " + root(failure);
        }
      }
      answers.get(row.get("id").asText())[column] =
          shown.replace("\n", "\\n").replace("\t", "\\t").replace("\r", "\\r");
    }
  }

  private static CalculationContext context(JsonNode row, ClassLoader loader) {
    CalculationContext context = CalculationContext.newContext();
    for (JsonNode variable : row.get("vars")) {
      JavaDiffDriver.bind(context, variable.get(0).asText(), variable.get(1).asText(),
          variable.get(2).asText(), variable.get(3).asText());
    }
    if (row.get("ext").asBoolean()) {
      for (String name : JavaDiffDriver.EXTERNAL_CLASSES) {
        try {
          Class<?> type = Class.forName(name, true, loader);
          context.setObject(type.getName(), type.getDeclaredConstructor().newInstance());
        } catch (ReflectiveOperationException absent) {
          // 読めないクラスは、評価するときに方式が自分で断る
        }
      }
    }
    return context;
  }

  private static String show(Object value) {
    return value == null ? "null"
        : value instanceof Number || value instanceof Boolean || value instanceof String
            ? value.getClass().getSimpleName() + ":" + value : "object:" + value.getClass().getName();
  }

  private static String root(Throwable failure) {
    Throwable root = failure;
    while (root.getCause() != null && root.getCause() != root) {
      root = root.getCause();
    }
    String message = String.valueOf(root.getMessage());
    return root.getClass().getSimpleName() + " " + message.substring(0, Math.min(90, message.length()));
  }
}
