package org.unlaxer.tinyexpression.p4.ubnfc;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.unlaxer.tinyexpression.p4.ubnfc.generated.TinyExpressionP4Parser;
import org.unlaxer.tinyexpression.p4.ubnfc.generated.api.ParseOptions;
import org.unlaxer.tinyexpression.p4.ubnfc.generated.api.ParseResult;
import org.unlaxer.tinyexpression.p4.ubnfc.generated.api.Span;
import org.unlaxer.tinyexpression.p4.neutral.TypeNeutralReader;
import org.unlaxer.tinyexpression.p4.P4ParserEngine;
import org.unlaxer.tinyexpression.generated.p4.TinyExpressionP4AST;
import org.unlaxer.tinyexpression.p4.P4SourceText;
import org.unlaxer.tinyexpression.p4.P4RootProjection;
import org.unlaxer.tinyexpression.p4.P4RootRecognition;
import org.unlaxer.tinyexpression.p4.P4ResultFamilyProjection;
import org.unlaxer.tinyexpression.parser.ExpressionType;
import org.unlaxer.tinyexpression.parser.TinyExpressionParserCapabilities;

/**
 * ubnfc 生成パーサを使う P4 ファサードの中身。
 *
 * <p>公開面は {@link org.unlaxer.tinyexpression.p4.P4PreferredAstMapper} が持ち、
 * {@link org.unlaxer.tinyexpression.p4.P4ParserEngine#UBNFC}（2.0.0 の既定）のときここへ委譲する。
 * {@code ParsedAst} は facade の nested record なので、ここでは中立の {@link Result} を返し、
 * facade が包み直す。移植元は ubnfc {@code examples/p4-java-facade}（UBNFC_PIN の commit）。
 *
 * <p>旧実装との対応:
 * <ul>
 *   <li>候補列（{@code preferredAstSimpleNames} 系）と {@code selectExplicitResultFamily} の
 *       分岐は旧実装から移した。順序・fallback・{@code selectionMode} の文字列は同一。</li>
 *   <li>旧実装の「トークン木から preferred な AST を選ぶ」探索は、typed AST 上の同じ順序
 *       （preferred 優先 → 最小深さ → 開始位置が大きい方）に置き換えた。</li>
 *   <li>期限は解析の前後でのみ見る。ubnfc 生成パーサは packrat + 深さ上限で、旧実装のような
 *       指数バックトラック（issue #19/#20）を起こさないため、解析途中で割り込む必要がない。</li>
 * </ul>
 */
public final class UbnfcP4Parse {

    private UbnfcP4Parse() {}

    /** {@code ParsedAst} と同じ 3 つ組。呼び出し側の nested record へ詰め替えるための中立形。 */
    public record Result(TinyExpressionP4AST ast, String selectionMode, P4SourceText sourceText) {}

    /** パース期限超過。旧ファサードと同じく明示的なパース失敗として扱う。 */
    public static final class ParseDeadlineExceededException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        public ParseDeadlineExceededException(String message) {
            super(message);
        }
    }

    // ---------------------------------------------------------------- 入口

    public static long defaultParseDeadlineNanos() {
        long timeoutMillis = Long.getLong("tinyexpression.p4.parse.timeout.millis", 10_000L);
        if (timeoutMillis <= 0L) {
            return 0L;
        }
        return System.nanoTime() + timeoutMillis * 1_000_000L;
    }

    public static Result parseDetailed(String formula, ExpressionType preferredResultType) {
        String source = formula == null ? "" : formula;
        List<String> candidates = preferredAstSimpleNames(source, preferredResultType);
        long deadlineNanos = defaultParseDeadlineNanos();
        Result parsed = parseMappedCandidates(
            source, candidates, preferredResultType == null, deadlineNanos);
        return selectExplicitResultFamily(source, parsed);
    }

    public static Result parseByAstSimpleNameDetailed(
            String formula, String preferredAstSimpleName, long deadlineNanos) {
        String source = formula == null ? "" : formula;
        return parseMappedCandidates(
            source,
            preferredAstSimpleName == null ? List.of() : List.of(preferredAstSimpleName),
            preferredAstSimpleName == null,
            deadlineNanos);
    }

    public static Result parseByAstSimpleNamesDetailed(
            String formula, List<String> candidates, long deadlineNanos) {
        String source = formula == null ? "" : formula;
        if (candidates == null || candidates.isEmpty()) {
            throw new IllegalArgumentException("No generated AST candidates supplied");
        }
        Result parsed = parseMappedCandidates(source, candidates, false, deadlineNanos);
        int parsedIndex = candidates.indexOf(parsed.ast().getClass().getSimpleName());
        boolean earlierTypedFamily = parsedIndex > 0 && candidates.subList(0, parsedIndex).stream()
            .anyMatch(UbnfcP4Parse::isTypedFamilyRoot);
        if (!earlierTypedFamily) {
            return parsed;
        }
        Result selected = selectExplicitResultFamily(source, parsed);
        int selectedIndex = candidates.indexOf(selected.ast().getClass().getSimpleName());
        return selectedIndex >= 0 && selectedIndex <= parsedIndex ? selected : parsed;
    }

    private static boolean isTypedFamilyRoot(String candidate) {
        return switch (candidate) {
            case "StringConcatExpr", "BooleanOrExpr", "ObjectExpr",
                "NumberMatchExpr", "StringMatchExpr", "BooleanMatchExpr" -> true;
            default -> false;
        };
    }

    // ------------------------------------------------------------- 候補の列

    public static List<String> preferredAstSimpleNames(
            String formula, ExpressionType preferredResultType) {
        if (formula == null || formula.isBlank()) {
            return List.of();
        }
        return candidateAstSimpleNames(preferredResultType, CandidateProfile.PREFERRED).stream()
            .filter(candidate -> candidate != null)
            .toList();
    }

    public static List<String> astEvaluatorCandidateAstSimpleNames(
            String formula, ExpressionType preferredResultType) {
        return formula == null || formula.isBlank()
            ? List.of()
            : candidateAstSimpleNames(preferredResultType, CandidateProfile.AST_EVALUATOR);
    }

    public static List<String> generatedValueCandidateAstSimpleNames(
            String formula, ExpressionType preferredResultType) {
        return formula == null || formula.isBlank()
            ? List.of()
            : candidateAstSimpleNames(preferredResultType, CandidateProfile.GENERATED_VALUE);
    }

    public static List<String> declarationCandidateAstSimpleNames(
            String formula, ExpressionType preferredResultType) {
        return formula == null || formula.isBlank()
            ? List.of()
            : candidateAstSimpleNames(preferredResultType, CandidateProfile.DECLARATION);
    }

    private static List<String> candidateAstSimpleNames(
            ExpressionType resultType, CandidateProfile profile) {
        ArrayList<String> names = new ArrayList<>();
        addIfAbsent(names, preferredMatchAstSimpleName(resultType));
        addIfAbsent(names, "IfExpr");
        addIfAbsent(names, "TernaryExpr");
        addIfAbsent(names, externalInvocationAstSimpleName(resultType));
        if (resultType == null) {
            addIfAbsent(names, "NumberMatchExpr");
            addIfAbsent(names, "StringMatchExpr");
            addIfAbsent(names, "BooleanMatchExpr");
        }

        for (String structured : List.of(
            "SinExpr", "CosExpr", "TanExpr", "SqrtExpr", "MinExpr", "MaxExpr",
            "RandomExpr", "AbsExpr", "RoundExpr", "CeilExpr", "FloorExpr", "PowExpr",
            "LogExpr", "ExpExpr", "ToNumExpr", "ToUpperCaseExpr", "ToLowerCaseExpr",
            "TrimExpr", "LengthExpr", "ToUpperCaseDotExpr", "ToLowerCaseDotExpr",
            "TrimDotExpr", "LengthDotExpr", "StartsWithExpr", "EndsWithExpr",
            "ContainsExpr", "InExpr", "StartsWithDotExpr", "EndsWithDotExpr",
            "ContainsDotExpr", "IsPresentExpr", "InTimeRangeExpr", "InDayTimeRangeExpr",
            "SliceExpr", "MethodInvocationExpr")) {
            addIfAbsent(names, structured);
        }

        if (resultType != null && resultType.isString()) {
            addIfAbsent(names, "StringConcatExpr");
        } else if (resultType != null && resultType.isBoolean()) {
            addIfAbsent(names,
                profile == CandidateProfile.DECLARATION ? "BooleanExpr" : "BooleanOrExpr");
        } else if (resultType != null && resultType.isObject()) {
            addIfAbsent(names, "ObjectExpr");
            addIfAbsent(names, "StringConcatExpr");
            addIfAbsent(names, "BooleanOrExpr");
            addIfAbsent(names, "BinaryExpr");
        } else {
            addIfAbsent(names, "BinaryExpr");
        }

        addIfAbsent(names, "VariableRefExpr");
        addIfAbsent(names, "FormulaExpr");
        return names;
    }

    private static String externalInvocationAstSimpleName(ExpressionType resultType) {
        if (resultType == null) return null;
        if (resultType.isBoolean()) return "ExternalBooleanInvocationExpr";
        if (resultType.isNumber()) return "ExternalNumberInvocationExpr";
        if (resultType.isString()) return "ExternalStringInvocationExpr";
        if (resultType.isObject()) return "ExternalObjectInvocationExpr";
        return null;
    }

    private static String preferredMatchAstSimpleName(ExpressionType resultType) {
        if (resultType == null) return null;
        if (resultType.isString()) return "StringMatchExpr";
        if (resultType.isBoolean()) return "BooleanMatchExpr";
        if (resultType.isNumber()) return "NumberMatchExpr";
        return null;
    }

    private static void addIfAbsent(List<String> names, String candidate) {
        if (candidate != null && !candidate.isBlank() && !names.contains(candidate)) {
            names.add(candidate);
        }
    }

    private enum CandidateProfile { PREFERRED, AST_EVALUATOR, GENERATED_VALUE, DECLARATION }

    // ------------------------------------------------------------ 解析と選択

    /**
     * 1 回の解析の結果。{@code root} が入口ルールの typed AST、{@code spans} はその全ノード、
     * {@code bestByName} は「クラス単純名 -> その名前の最良の節点」を 1 回の走査で作った索引。
     * 候補は 40 件を超えることがあるので、候補ごとに木を歩き直すと入力長 × 候補数になる。
     */
    private record ParsedRoot(TinyExpressionP4AST root, P4SourceText sourceText,
                              Map<Object, int[]> spans,
                              Map<String, TinyExpressionP4AST> bestByName) {}

    private static Result parseMappedCandidates(
            String source, List<String> candidates, boolean allowDefault, long deadlineNanos) {
        // 生成文法の interleave metadata が入れ子の alternative に及ばないので、
        // オフセットを保ったままコメントだけ空白に置き換える（旧実装と同じ前処理）。
        String parserSource =
            TinyExpressionParserCapabilities.stripJavaStyleCommentsPreservingLayout(source);
        ParsedRoot parsedRoot = parseRootToken(parserSource, deadlineNanos);
        return mapCandidates(parserSource, candidates, allowDefault, parsedRoot);
    }

    /**
     * 旧実装と同じ入口順で解析する。生成文法の {@code Expression} は NumberExpression を先に
     * 試すため、素の真偽比較（{@code 1 > 0 & 2 > 1}）は Formula が EOF で失敗する (issue #23)。
     * 失敗・部分消費のときだけ boolean / string / object の族ルートを公開ディスパッチ順に再試行する。
     */
    private static ParsedRoot parseRootToken(String parserSource, long deadlineNanos) {
        checkDeadline(deadlineNanos);
        if (P4ParserEngine.current() == P4ParserEngine.TYPE_NEUTRAL) {
            return parseTypeNeutral(parserSource);
        }
        ParseResult<org.unlaxer.tinyexpression.p4.ubnfc.generated.TinyExpressionP4AST> primary =
            parseEntry("Formula", parserSource);
        if (fullyConsumed(primary, parserSource)) {
            return toParsedRoot(primary.ast().orElseThrow(), primary.nodeSpans(), parserSource);
        }
        if (!primary.ok()) {
            throw new IllegalArgumentException("Parse failed: " + parserSource);
        }
        throw new IllegalArgumentException(
            "Parse failed at offset " + utf16Offset(parserSource, primary.consumedCp())
                + ": " + parserSource);
    }

    /** 型を後から決める読み方（issue #289）。返す木は既定の入口と同じなので、この後の処理は共通。 */
    private static ParsedRoot parseTypeNeutral(String parserSource) {
        P4RootRecognition.started();
        try {
            TypeNeutralReader.Reading reading = TypeNeutralReader.read(parserSource)
                .orElseThrow(() -> new IllegalArgumentException("Parse failed: " + parserSource));
            return toParsedRoot(reading.tree(), reading.spans(), parserSource);
        } catch (TypeNeutralReader.TypeDecisionException wrongType) {
            throw new IllegalArgumentException("Parse failed at offset "
                + utf16Offset(parserSource, wrongType.span().start()) + " (" + wrongType.getMessage()
                + "): " + parserSource, wrongType);
        }
    }

    /**
     * 全消費を要求しない形で解析する。旧実装は「成功したが消費が足りない」と「失敗」を
     * 区別してメッセージを変えるので、こちらもその区別が要る。
     */
    private static ParseResult<org.unlaxer.tinyexpression.p4.ubnfc.generated.TinyExpressionP4AST> parseEntry(
            String entry, String parserSource) {
        // All lexical tokens are generated from UBNF; no external scanner bindings.
        ParseOptions options = new ParseOptions(true, false, false, true, java.util.Map.of());
        P4RootRecognition.started();
        return TinyExpressionP4Parser.parseEntry("TinyExpressionP4", entry, parserSource, options);
    }

    private static boolean fullyConsumed(
            ParseResult<org.unlaxer.tinyexpression.p4.ubnfc.generated.TinyExpressionP4AST> result, String source) {
        return result.ok() && result.ast().isPresent()
            && result.consumedCp() == source.codePointCount(0, source.length());
    }

    private static ParsedRoot toParsedRoot(
            org.unlaxer.tinyexpression.p4.ubnfc.generated.TinyExpressionP4AST tree,
            Map<Object, Span> nodeSpans, String parserSource) {
        UbnfcAstConverter converter = new UbnfcAstConverter(nodeSpans, parserSource);
        TinyExpressionP4AST root = converter.convert(tree);
        Map<Object, int[]> spans = converter.spans();
        P4SourceText sourceText = snapshot(parserSource, spans);
        Map<String, TinyExpressionP4AST> best = converter.bestByName();
        TinyExpressionP4AST canonical = P4RootProjection.canonicalRoot(root, sourceText, parserSource);
        if (canonical != null) {
            root = canonical;
            spans.put(root, new int[] {0, parserSource.codePointCount(0, parserSource.length())});
            best = new java.util.HashMap<>(best);
            best.remove("FormulaExpr");
            best.remove("ExpressionExpr");
        }
        return new ParsedRoot(root, sourceText, spans, best);
    }

    private static P4SourceText snapshot(String parserSource, Map<Object, int[]> spans) {
        return P4SourceText.fromSnapshot(parserSource, node -> {
            int[] span = spans.get(node);
            return span == null ? Optional.empty() : Optional.of(span.clone());
        });
    }

    private static Result mapCandidates(String parserSource, List<String> candidates,
            boolean allowDefault, ParsedRoot parsedRoot) {
        for (String candidate : candidates) {
            if (candidate == null || candidate.isBlank()) {
                continue;
            }
            TinyExpressionP4AST selected = select(parsedRoot, candidate);
            if (selected == null || !coversWholeSource(parserSource, parsedRoot, selected)) {
                continue;
            }
            if (candidate.equals(selected.getClass().getSimpleName())) {
                return new Result(selected, "preferred:" + candidate, parsedRoot.sourceText());
            }
        }
        if (allowDefault) {
            return new Result(parsedRoot.root(), "default", parsedRoot.sourceText());
        }
        throw new IllegalArgumentException(
            "No whole-source generated AST mapping found: " + parserSource);
    }

    /**
     * 索引は {@link UbnfcAstConverter} が変換の走査に相乗りして作る（反射なし、木を 1 回だけ歩く）。
     * 基準は旧生成 mapper の {@code findBestMappedToken}
     * （unlaxer-dsl の {@code MapperRuleEmitter#emitFindBestMappedToken}）と同じで、
     * 「preferred 一致を最優先 -> 最小深さ -> 開始位置が大きい方 -> 後に見た方」。
     *
     * <p>旧側はトークン木を歩き、こちらは typed AST を歩く。深さの数え方も木が違うぶん一致しない。
     * ただし選んだ節点は直後に {@link #coversWholeSource} で全ソースを覆うものだけに絞られるため、
     * 結果は変わらない。これは主張ではなく、パリティ 340 件で確かめた事実
     * （docs/reports/2026-09-24-te-facade.md）。
     */
    /** preferred が無い、または該当が無いときの答えは深さ 0、すなわちルート（旧側も同じ）。 */
    private static TinyExpressionP4AST select(ParsedRoot parsedRoot, String preferred) {
        if (preferred == null || preferred.isBlank()) {
            return parsedRoot.root();
        }
        return parsedRoot.bestByName().getOrDefault(preferred, parsedRoot.root());
    }

    private static boolean coversWholeSource(
            String source, ParsedRoot parsedRoot, TinyExpressionP4AST node) {
        int[] span = parsedRoot.spans().get(node);
        if (span == null) {
            return false;
        }
        return source.strip().equals(textOf(source, span).strip());
    }

    private static String textOf(String source, int[] span) {
        return source.substring(source.offsetByCodePoints(0, span[0]),
            source.offsetByCodePoints(0, span[1]));
    }

    private static void checkDeadline(long deadlineNanos) {
        if (deadlineNanos > 0L && System.nanoTime() > deadlineNanos) {
            throw new ParseDeadlineExceededException("P4 parse exceeded deadline");
        }
    }

    private static int utf16Offset(String source, int codePointOffset) {
        int total = source.codePointCount(0, source.length());
        return source.offsetByCodePoints(0, Math.max(0, Math.min(codePointOffset, total)));
    }

    // -------------------------------------------------- 認識済み AST の明示結果型への投影

    private enum ResultFamily { NUMBER, STRING, BOOLEAN, OBJECT }

    private static Result selectExplicitResultFamily(
            String source, Result parsed) {
        boolean document = isDocument(source, parsed);
        ResultFamily family = explicitResultFamily(parsed.ast());
        ResultFamily currentMatchFamily = matchFamily(parsed.ast());
        if (family == null || (!document && family == currentMatchFamily)
            || (currentMatchFamily == null && family == ResultFamily.NUMBER)) {
            return parsed;
        }
        if (currentMatchFamily != null && family == ResultFamily.OBJECT) {
            throw matchTypeMismatch(source);
        }
        String parserSource = TinyExpressionParserCapabilities.stripJavaStyleCommentsPreservingLayout(source);
        TinyExpressionP4AST.FormulaExpr documentRoot = document
            && parsed.ast() instanceof TinyExpressionP4AST.FormulaExpr formula ? formula : null;
        P4ResultFamilyProjection.Result projection;
        try {
          projection = P4ResultFamilyProjection.project(
              currentMatchFamily != null ? resultRoot(parsed.ast()) : parsed.ast(),
              family.name(), parsed.sourceText(), parserSource);
        } catch (IllegalArgumentException incompatible) {
          if (currentMatchFamily != null) throw matchTypeMismatch(source);
          throw new IllegalArgumentException("Explicit result type could not be parsed as "
              + family.name().toLowerCase(java.util.Locale.ROOT) + ": " + source, incompatible);
        }
        TinyExpressionP4AST selected = projection.ast();
        String mode = family == ResultFamily.OBJECT ? "explicit:object"
            : "preferred:" + selected.getClass().getSimpleName();
        if (documentRoot == null) return new Result(selected, mode,
        projection.sourceText().withWholeSourceNode(selected));
        TinyExpressionP4AST.ExpressionExpr expression = new TinyExpressionP4AST.ExpressionExpr(selected);
        TinyExpressionP4AST.FormulaExpr formula = new TinyExpressionP4AST.FormulaExpr(
            documentRoot.imports(), documentRoot.declarations(), expression,
            documentRoot.methods(), documentRoot.codeBlocks());
        P4SourceText base = parsed.sourceText();
        P4SourceText snapshot = P4SourceText.fromSnapshot(parserSource, value -> {
          if (value == formula) return base.spanOf(documentRoot);
          if (value == expression) return base.spanOf(documentRoot.expression());
          var projected = projection.sourceText().spanOf(value);
          return projected.isPresent() ? projected : base.spanOf(value);
        });
        return new Result(formula, "document:" + mode, snapshot);
    }

    private static ResultFamily matchFamily(TinyExpressionP4AST ast) {
        TinyExpressionP4AST root = resultRoot(ast);
        if (root instanceof TinyExpressionP4AST.NumberMatchExpr) return ResultFamily.NUMBER;
        if (root instanceof TinyExpressionP4AST.StringMatchExpr) return ResultFamily.STRING;
        if (root instanceof TinyExpressionP4AST.BooleanMatchExpr) return ResultFamily.BOOLEAN;
        return null;
    }

    private static ResultFamily explicitResultFamily(TinyExpressionP4AST ast) {
        ast = resultRoot(ast);
        ArrayList<ResultFamily> families = new ArrayList<>();
        if (ast instanceof TinyExpressionP4AST.NumberMatchExpr match) {
            addDirectFamily(families, match.firstCase().value().value());
            for (TinyExpressionP4AST.NumberCaseExpr entry : match.moreCases()) {
                addDirectFamily(families, entry.value().value());
            }
            addDirectFamily(families, match.defaultCase().value().value());
        } else if (ast instanceof TinyExpressionP4AST.StringMatchExpr match) {
            addDirectFamily(families, match.firstCase().value().value());
            for (TinyExpressionP4AST.StringCaseExpr entry : match.moreCases()) {
                addDirectFamily(families, entry.value().value());
            }
            addDirectFamily(families, match.defaultCase().value().value());
        } else if (ast instanceof TinyExpressionP4AST.BooleanMatchExpr match) {
            addDirectFamily(families, match.firstCase().value().value());
            for (TinyExpressionP4AST.BooleanCaseExpr entry : match.moreCases()) {
                addDirectFamily(families, entry.value().value());
            }
            addDirectFamily(families, match.defaultCase().value().value());
        } else {
            addDirectFamily(families, ast);
        }
        ResultFamily selected = null;
        for (ResultFamily family : families) {
            if (selected != null && selected != family) {
                throw matchTypeMismatch("captured explicit result hints");
            }
            selected = family;
        }
        return selected;
    }

    private static void addDirectFamily(List<ResultFamily> families, TinyExpressionP4AST ast) {
        ResultFamily family = directFamily(ast);
        if (family != null) families.add(family);
    }

    private static ResultFamily directFamily(TinyExpressionP4AST ast) {
        if (ast instanceof TinyExpressionP4AST.VariableRefExpr variable
            && variable.type().isPresent()) {
            String type = variable.type().orElseThrow().toLowerCase(Locale.ROOT);
            return switch (type) {
                case "number", "float" -> ResultFamily.NUMBER;
                case "string" -> ResultFamily.STRING;
                case "boolean" -> ResultFamily.BOOLEAN;
                case "object" -> ResultFamily.OBJECT;
                default -> throw new IllegalArgumentException("Unknown explicit result type: " + type);
            };
        }
        if (ast instanceof TinyExpressionP4AST.StringTypedVariableRefExpr
            || ast instanceof TinyExpressionP4AST.StringCastVariableRefExpr) {
            return ResultFamily.STRING;
        }
        if (ast instanceof TinyExpressionP4AST.BinaryExpr binary && binary.op().isEmpty()) {
            return directFamily(binary.left());
        }
        if (ast instanceof TinyExpressionP4AST.StringConcatExpr concat
            && concat.op().isEmpty() && concat.left() instanceof TinyExpressionP4AST value) {
            return directFamily(value);
        }
        if (ast instanceof TinyExpressionP4AST.BooleanOrExpr disjunction
            && disjunction.op().isEmpty()) {
            return directFamily(disjunction.left());
        }
        if (ast instanceof TinyExpressionP4AST.BooleanAndExpr conjunction
            && conjunction.op().isEmpty()) {
            return directFamily(conjunction.left());
        }
        if (ast instanceof TinyExpressionP4AST.BooleanXorExpr exclusive
            && exclusive.op().isEmpty()) {
            return directFamily(exclusive.left());
        }
        if (ast instanceof TinyExpressionP4AST.BooleanFactorExpr factor
            && factor.value() instanceof TinyExpressionP4AST value) {
            return directFamily(value);
        }
        if (ast instanceof TinyExpressionP4AST.ObjectExpr object
            && object.value() instanceof TinyExpressionP4AST value) {
            return directFamily(value);
        }
        return null;
    }

    private static TinyExpressionP4AST resultRoot(TinyExpressionP4AST ast) {
        if (ast instanceof TinyExpressionP4AST.FormulaExpr formula) {
            return resultRoot(formula.expression());
        }
        if (ast instanceof TinyExpressionP4AST.ExpressionExpr expression
            && expression.value() instanceof TinyExpressionP4AST value) {
            return resultRoot(value);
        }
        if (ast instanceof TinyExpressionP4AST.BinaryExpr binary
            && binary.op().isEmpty() && binary.right().isEmpty()) {
            return resultRoot(binary.left());
        }
        if (ast instanceof TinyExpressionP4AST.StringConcatExpr concat
            && concat.op().isEmpty() && concat.right().isEmpty()
            && concat.left() instanceof TinyExpressionP4AST value) {
            return resultRoot(value);
        }
        if (ast instanceof TinyExpressionP4AST.BooleanOrExpr disjunction
            && disjunction.op().isEmpty() && disjunction.right().isEmpty()) {
            return resultRoot(disjunction.left());
        }
        if (ast instanceof TinyExpressionP4AST.BooleanAndExpr conjunction
            && conjunction.op().isEmpty() && conjunction.right().isEmpty()) {
            return resultRoot(conjunction.left());
        }
        if (ast instanceof TinyExpressionP4AST.BooleanXorExpr exclusive
            && exclusive.op().isEmpty() && exclusive.right().isEmpty()) {
            return resultRoot(exclusive.left());
        }
        if (ast instanceof TinyExpressionP4AST.BooleanFactorExpr factor
            && factor.value() instanceof TinyExpressionP4AST value) {
            return resultRoot(value);
        }
        return ast;
    }

    private static boolean isDocument(String source, Result parsed) {
        if (!(parsed.ast() instanceof TinyExpressionP4AST.FormulaExpr formula)) return false;
        if (!formula.imports().isEmpty()
            || !formula.declarations().isEmpty()
            || !formula.methods().isEmpty()) return true;
        try {
            String parserSource = TinyExpressionParserCapabilities
                .stripJavaStyleCommentsPreservingLayout(source);
            return !parserSource.strip().equals(parsed.sourceText().text(formula.expression()).strip());
        } catch (RuntimeException unavailableSpan) {
            return true;
        }
    }

    private static IllegalArgumentException matchTypeMismatch(String source) {
        return new IllegalArgumentException(
            "P4 match type mismatch: case and default values must use one result family: " + source);
    }
}
