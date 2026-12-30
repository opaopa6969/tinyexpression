package org.unlaxer.tinyexpression.dap.p4;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import com.google.gson.Gson;
import org.unlaxer.tinyexpression.dap.TinyExpressionDapRuntimeBridge;
import org.unlaxer.tinyexpression.evaluator.javacode.JavaCodeBlockPolicy;

/** 子 JVM の入口。ユーザーコードの標準出力と評価結果を分離する。 */
record JavaEvaluation(String source, String runtime, String calculator, Map<String, Object> variables) {
  record Result(Map<String, String> values) {}

  public static void main(String[] args) throws Exception {
    Gson gson = new Gson();
    JavaEvaluation input = gson.fromJson(Files.readString(Path.of(args[0])), JavaEvaluation.class);
    JavaCodeBlockPolicy.setEnabled(true);
    Map<String, String> values = input.calculator == null
        ? TinyExpressionDapRuntimeBridge.debugVariables(input.source, input.runtime, input.variables, false)
        : TinyExpressionDapRuntimeBridge.debugFormulaInfoVariables(input.source, input.calculator, input.variables);
    Files.writeString(Path.of(args[1]), gson.toJson(new Result(values)));
  }
}
