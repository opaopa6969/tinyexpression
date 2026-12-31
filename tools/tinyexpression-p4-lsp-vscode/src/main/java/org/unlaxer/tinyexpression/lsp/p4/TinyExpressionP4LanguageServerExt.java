package org.unlaxer.tinyexpression.lsp.p4;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.eclipse.lsp4j.CodeAction;
import org.eclipse.lsp4j.CodeActionContext;
import org.eclipse.lsp4j.CodeActionKind;
import org.eclipse.lsp4j.CodeActionOptions;
import org.eclipse.lsp4j.CodeActionParams;
import org.eclipse.lsp4j.Command;
import org.eclipse.lsp4j.CompletionItem;
import org.eclipse.lsp4j.CompletionItemKind;
import org.eclipse.lsp4j.CompletionList;
import org.eclipse.lsp4j.CompletionOptions;
import org.eclipse.lsp4j.CompletionParams;
import org.eclipse.lsp4j.Diagnostic;
import org.eclipse.lsp4j.DiagnosticSeverity;
import org.eclipse.lsp4j.DidChangeTextDocumentParams;
import org.eclipse.lsp4j.DidCloseTextDocumentParams;
import org.eclipse.lsp4j.DidOpenTextDocumentParams;
import org.eclipse.lsp4j.DidSaveTextDocumentParams;
import org.eclipse.lsp4j.Hover;
import org.eclipse.lsp4j.HoverParams;
import org.eclipse.lsp4j.InitializeParams;
import org.eclipse.lsp4j.InsertTextFormat;
import org.eclipse.lsp4j.InitializeResult;
import org.eclipse.lsp4j.MarkupContent;
import org.eclipse.lsp4j.Position;
import org.eclipse.lsp4j.PublishDiagnosticsParams;
import org.eclipse.lsp4j.DefinitionParams;
import org.eclipse.lsp4j.Location;
import org.eclipse.lsp4j.LocationLink;
import org.eclipse.lsp4j.LinkedEditingRangeParams;
import org.eclipse.lsp4j.LinkedEditingRanges;
import org.eclipse.lsp4j.Range;
import org.eclipse.lsp4j.ReferenceParams;
import org.eclipse.lsp4j.DocumentSymbol;
import org.eclipse.lsp4j.DocumentSymbolParams;
import org.eclipse.lsp4j.SymbolInformation;
import org.eclipse.lsp4j.SymbolKind;
import org.eclipse.lsp4j.RenameParams;
import org.eclipse.lsp4j.WorkspaceEdit;
import org.eclipse.lsp4j.DocumentHighlight;
import org.eclipse.lsp4j.DocumentHighlightParams;
import org.eclipse.lsp4j.DocumentHighlightKind;
import org.eclipse.lsp4j.SignatureHelp;
import org.eclipse.lsp4j.SignatureHelpParams;
import org.eclipse.lsp4j.SignatureInformation;
import org.eclipse.lsp4j.ParameterInformation;
import org.eclipse.lsp4j.CodeLens;
import org.eclipse.lsp4j.CodeLensParams;
import org.eclipse.lsp4j.InlayHint;
import org.eclipse.lsp4j.InlayHintParams;
import org.eclipse.lsp4j.InlayHintKind;
import org.eclipse.lsp4j.FoldingRange;
import org.eclipse.lsp4j.FoldingRangeKind;
import org.eclipse.lsp4j.FoldingRangeRequestParams;
import org.eclipse.lsp4j.CallHierarchyItem;
import org.eclipse.lsp4j.CallHierarchyIncomingCall;
import org.eclipse.lsp4j.CallHierarchyIncomingCallsParams;
import org.eclipse.lsp4j.CallHierarchyOutgoingCall;
import org.eclipse.lsp4j.CallHierarchyOutgoingCallsParams;
import org.eclipse.lsp4j.CallHierarchyPrepareParams;
import org.eclipse.lsp4j.SemanticTokens;
import org.eclipse.lsp4j.SemanticTokensLegend;
import org.eclipse.lsp4j.SemanticTokensParams;
import org.eclipse.lsp4j.SemanticTokensWithRegistrationOptions;
import org.eclipse.lsp4j.ServerCapabilities;
import org.eclipse.lsp4j.TextDocumentEdit;
import org.eclipse.lsp4j.TextDocumentSyncKind;
import org.eclipse.lsp4j.TextEdit;
import org.eclipse.lsp4j.VersionedTextDocumentIdentifier;
import org.eclipse.lsp4j.WorkspaceEdit;
import org.eclipse.lsp4j.jsonrpc.messages.Either;
import org.eclipse.lsp4j.services.LanguageClient;
import org.eclipse.lsp4j.services.TextDocumentService;
import org.eclipse.lsp4j.services.WorkspaceService;
import org.unlaxer.Parsed;
import org.unlaxer.StringSource;
import org.unlaxer.Token;
import org.unlaxer.context.ParseContext;
import org.unlaxer.parser.Parser;
import org.unlaxer.parser.incremental.IncrementalParseCache;
import org.unlaxer.parser.clang.CPPComment;
import org.unlaxer.parser.clang.IdentifierParser;
import org.unlaxer.parser.elementary.NumberParser;
import org.unlaxer.parser.elementary.SingleQuotedParser;
import org.unlaxer.parser.posix.SpaceParser;
import org.unlaxer.tinyexpression.generated.p4.TinyExpressionP4AST;
import org.unlaxer.tinyexpression.generated.p4.TinyExpressionP4LanguageServer;
import org.unlaxer.tinyexpression.generated.p4.TinyExpressionP4Parsers;
import org.unlaxer.tinyexpression.evaluator.p4.P4StrictMatchTypingValidator;
import org.unlaxer.tinyexpression.p4.P4PreferredAstMapper;
import org.unlaxer.tinyexpression.runtime.ExecutionBackend;
import org.unlaxer.dsl.runtime.ScopeStore;

/**
 * Extended LSP server for TinyExpression P4.
 * <p>
 * Extends the generated {@link TinyExpressionP4LanguageServer} with:
 * <ul>
 *   <li>Type-safe semantic token classification via the token tree (no regex, no reflection)</li>
 *   <li>Enriched diagnostics with TE001 codes and snippet context</li>
 *   <li>Keyword + variable-reference completion</li>
 *   <li>Hover showing AST root node type</li>
 *   <li>{@link ParseFailureDiagnostics} sealed interface for type-safe error handling</li>
 * </ul>
 */
public class TinyExpressionP4LanguageServerExt extends TinyExpressionP4LanguageServer {

  // ── Semantic token type indices (must match legend declared in initialize()) ──

  private static final int TOKEN_TYPE_KEYWORD  = 0;
  private static final int TOKEN_TYPE_VARIABLE = 1;
  private static final int TOKEN_TYPE_NUMBER   = 2;
  private static final int TOKEN_TYPE_STRING   = 3;
  private static final int TOKEN_TYPE_OPERATOR = 4;
  private static final int TOKEN_TYPE_FUNCTION = 5;
  private static final int TOKEN_TYPE_COMMENT  = 6;
  private static final int TOKEN_TYPE_TYPE     = 7;

  private static final List<String> SEMANTIC_TOKEN_TYPES = List.of(
      "keyword", "variable", "number", "string", "operator", "function", "comment", "type");

  // ── TinyExpression P4 keyword set ──

  private static final Set<String> KEYWORD_SET = Set.of(
      "if", "else", "match", "default",
      "var", "variable", "as",
      "number", "string", "boolean", "object", "float",
      "set", "not", "exists", "description", "call",
      "import", "external", "returning", "internal",
      "true", "false");

  // ── Operator set ──

  private static final Set<String> OPERATOR_SET = Set.of(
      "+", "-", "*", "/",
      "==", "!=", "<=", ">=", "<", ">",
      "->", "=");

  // ── Completion vocabulary: read from the bundled language catalog (issue #201) ──
  //
  // catalog/tinyexpression-catalog.json is the single source of keywords, closed values,
  // function snippets and block snippets. The static views below are the bundled catalog's;
  // completion itself reads the instance catalog so an override catalog can add documentation.

  /** Keywords offered as completions (catalog "keywords", in catalog order). */
  private static final List<String> COMPLETION_KEYWORDS =
      List.copyOf(CatalogProvider.bundled().keywords().keySet());

  /** Closed grammar values that are useful as expression completions (catalog "values"). */
  private static final List<String> COMPLETION_VALUES = CatalogProvider.bundled().values().stream()
      .map(CatalogProvider.NamedValue::name).toList();

  /**
   * Snippet completions for callable functions (catalog "functions" of kind function).
   * Accepting one of these inserts the function name with balanced parens and a tab-stop on the
   * first argument (LSP InsertTextFormat.Snippet).
   */
  private static final Map<String, String> FUNCTION_SNIPPETS = new LinkedHashMap<>();

  /**
   * Block / declaration keyword snippets (catalog "keywords" that carry a snippet). Accepting
   * one of these inserts the canonical structure of the construct. Surfaced alongside the plain
   * keyword from COMPLETION_KEYWORDS so users can still pick the bare form.
   */
  private static final Map<String, String> BLOCK_SNIPPETS = new LinkedHashMap<>();

  static {
    for (CatalogProvider.FunctionDoc f : CatalogProvider.bundled().functions().values()) {
      if ("function".equals(f.kind()) && f.snippet() != null) FUNCTION_SNIPPETS.put(f.name(), f.snippet());
    }
    for (CatalogProvider.Keyword k : CatalogProvider.bundled().keywords().values()) {
      if (k.snippet() != null) BLOCK_SNIPPETS.put(k.name(), k.snippet());
    }
  }

  /**
   * Package-private conformance seam. Tests compare this vocabulary with the
   * UBNF source so a grammar addition cannot silently disappear from LSP
   * completion.
   */
  static Set<String> staticCompletionVocabulary() {
    Set<String> vocabulary = new LinkedHashSet<>(COMPLETION_KEYWORDS);
    vocabulary.addAll(FUNCTION_SNIPPETS.keySet());
    vocabulary.addAll(BLOCK_SNIPPETS.keySet());
    vocabulary.addAll(COMPLETION_VALUES);
    return Collections.unmodifiableSet(vocabulary);
  }

  /** Pattern for extracting $variable references from document text. */
  private static final Pattern VARIABLE_PATTERN =
      Pattern.compile("\\$([a-zA-Z_][a-zA-Z0-9_]*)");

  // =========================================================================
  // Error Catalog (TE0xx codes) — texts and code rules come from the language catalog
  // =========================================================================

  private String resolveCatalogMessage(String hint, String snippet, String leading) {
    String code = resolveCode(hint, snippet, leading);
    return catalog().errorCode(code).fullMessage() + " (詳細: " + hint + ")";
  }

  private String resolveCode(String hint, String snippet, String leading) {
    return catalog().resolveCode(hint, snippet, leading);
  }

  /** Fix hint of a TE/FI code from the catalog, or null. */
  private String catalogFix(String code) {
    CatalogProvider.ErrorCode entry = catalog().errorCodes().get(code);
    return entry == null ? null : entry.fix().text();
  }

  // ── State ──

  private final DocumentFilter documentFilter;
  private LanguageClient extClient;
  /** The language catalog: bundled, plus the override catalog configured at initialize. */
  private volatile CatalogProvider catalogProvider = CatalogProvider.bundled();
  private final Map<String, ExtDocumentState> extDocuments = new HashMap<>();
  /** Per-document incremental parse cache keyed by document URI. */
  private final Map<String, IncrementalParseCache> incrementalCaches = new HashMap<>();

  // =========================================================================
  // Constructors
  // =========================================================================

  /** Uses {@link DocumentFilter#autoDetect()} — handles both FormulaInfo and plain files. */
  public TinyExpressionP4LanguageServerExt() {
    this(DocumentFilter.autoDetect());
  }

  /**
   * Injects a custom {@link DocumentFilter}.
   *
   * <pre>{@code
   * // Markdown with fenced blocks:
   * new TinyExpressionP4LanguageServerExt(DocumentFilter.fenced("```tinyexp", "```"))
   *
   * // Multiple formats:
   * new TinyExpressionP4LanguageServerExt(
   *     DocumentFilter.firstMatch(DocumentFilter.formulaInfo(),
   *                               DocumentFilter.fenced("```tinyexp", "```")))
   * }</pre>
   */
  public TinyExpressionP4LanguageServerExt(DocumentFilter documentFilter) {
    this.documentFilter = documentFilter;
  }

  // =========================================================================
  // Language catalog (issue #201)
  // =========================================================================

  /** The catalog hover, completion documentation and diagnostic texts are read from. */
  public CatalogProvider catalog() {
    return catalogProvider;
  }

  /**
   * Replaces the language catalog (tests, embedding hosts). Does not touch the variable
   * resolver; call {@link #setCatalogResolver} with {@code provider.variableResolver()} to use
   * its variables too.
   */
  public void setCatalogProvider(CatalogProvider provider) {
    this.catalogProvider = provider == null ? CatalogProvider.bundled() : provider;
  }

  /**
   * Initialization options (all optional):
   * <ul>
   *   <li>{@code catalogOverridePath}: a (partial) catalog JSON merged over the bundled one
   *       (also {@code -Dtinyexpressionp4.catalog.override});</li>
   *   <li>{@code catalogPath}: legacy {@code .tecatalog} files/directories for variables, as
   *       before; a {@code .json} path is read as an override catalog instead;</li>
   *   <li>{@code useBundledVariables}: when no {@code catalogPath} is given, use the catalog's
   *       variables (hover, completion and TE022) — what the VSIX sends by default.</li>
   * </ul>
   */
  @Override
  protected void initCatalogResolver(InitializeParams params) {
    Map<?, ?> options = params != null && params.getInitializationOptions() instanceof Map<?, ?> m
        ? m : Map.of();
    String overridePath = stringOption(options, "catalogOverridePath");
    if (overridePath == null) overridePath = System.getProperty("tinyexpressionp4.catalog.override");
    if (overridePath != null && !overridePath.isBlank()) {
      applyOverride(overridePath);
    }
    String catalogPath = stringOption(options, "catalogPath");
    if (catalogPath != null && catalogPath.strip().toLowerCase(java.util.Locale.ROOT).endsWith(".json")) {
      applyOverride(catalogPath.strip());
      if (catalogResolver == null) setCatalogResolver(catalogProvider.variableResolver());
      return;
    }
    super.initCatalogResolver(params);
    if (catalogResolver == null && Boolean.TRUE.equals(options.get("useBundledVariables"))) {
      setCatalogResolver(catalogProvider.variableResolver());
    }
  }

  private void applyOverride(String path) {
    try {
      catalogProvider = catalogProvider.withOverride(java.nio.file.Path.of(path));
    } catch (Exception e) {
      System.err.println("[tinyexpression-p4-lsp] catalog override " + path + " ignored: " + e);
    }
  }

  private static String stringOption(Map<?, ?> options, String key) {
    Object value = options.get(key);
    return value instanceof String s && !s.isBlank() ? s : null;
  }

  /** Markdown hover for a catalog function / method name ({@code sqrt}, {@code .trim}), or null. */
  String functionHover(String name) {
    CatalogProvider.FunctionDoc f = catalogProvider.function(name);
    if (f == null) f = catalogProvider.function("." + name);
    if (f == null) return null;
    StringBuilder out = new StringBuilder("```\n").append(f.signature()).append("\n```\n\n")
        .append(f.description().text());
    if (f.description().en() != null && f.description().ja() != null) {
      out.append("\n\n*").append(f.description().en()).append("*");
    }
    if (!f.examples().isEmpty()) {
      out.append("\n\n**例**: `").append(String.join("`, `", f.examples())).append("`");
    }
    return out.toString();
  }

  /** Markdown hover for a keyword or closed value from the catalog, or null. */
  String keywordHover(String name) {
    CatalogProvider.Keyword k = catalogProvider.keywords().get(name);
    if (k != null) return "**" + name + "** (keyword)\n\n" + k.description().text();
    for (CatalogProvider.NamedValue v : catalogProvider.values()) {
      if (v.name().equals(name)) return "**" + name + "** (" + v.type() + ")\n\n" + v.description().text();
    }
    return null;
  }

  // =========================================================================
  // LanguageClientAware
  // =========================================================================

  private EmbeddedLanguageDiagnostics embeddedDiagnostics;
  /** Rust compile diagnostics (issue #265); null unless enabled by initialization options. */
  private AotCompilerDiagnostics aotDiagnostics;
  /** The parser/semantic diagnostics last published per document, without compiler ones. */
  private final Map<String, List<Diagnostic>> publishedParserDiagnostics = new HashMap<>();
  private final Map<String, Integer> embeddedVersions = new java.util.concurrent.ConcurrentHashMap<>();

  /** Explicit opt-in. The default released server keeps its existing parser/backend behavior. */
  public void useEmbeddedDiagnostics(EmbeddedLanguageDiagnostics provider) {
    this.embeddedDiagnostics = java.util.Objects.requireNonNull(provider);
    incrementalCaches.clear();
  }

  @Override
  public void connect(LanguageClient client) {
    super.connect(client);
    this.extClient = client;
  }

  // =========================================================================
  // initialize — register improved capabilities
  // =========================================================================

  @Override
  public CompletableFuture<InitializeResult> initialize(InitializeParams params) {
    // Call super to trigger initCatalogResolver(params) in the generated class.
    // We discard the returned capabilities and build our own below.
    var initialized = super.initialize(params);
    if (initialized.isCompletedExceptionally()) return initialized;
    Object raw = params.getInitializationOptions();
    var options = new com.google.gson.Gson().toJsonTree(raw);
    if (options.isJsonObject() && options.getAsJsonObject().has("embeddedLanguageDiagnostics")) {
      var enabled = options.getAsJsonObject().get("embeddedLanguageDiagnostics");
      if (!enabled.isJsonPrimitive() || !enabled.getAsJsonPrimitive().isBoolean())
        throw new IllegalArgumentException("embeddedLanguageDiagnostics must be a boolean");
      if (enabled.getAsBoolean()) {
        var providers = java.util.ServiceLoader.load(EmbeddedLanguageDiagnostics.class).stream().toList();
        if (providers.size() != 1) throw new IllegalArgumentException("embedded-language profile requires exactly one diagnostics provider");
        useEmbeddedDiagnostics(providers.get(0).get());
      } else {
        embeddedDiagnostics = null;
      }
    }
    try {
      if (aotDiagnostics != null) aotDiagnostics.close();
      aotDiagnostics = AotCompilerDiagnostics.Settings.parse(options)
          .map(settings -> new AotCompilerDiagnostics(settings, this, this::republishWithCompilerDiagnostics))
          .orElse(null);
    } catch (IllegalArgumentException invalid) {
      return CompletableFuture.failedFuture(new org.eclipse.lsp4j.jsonrpc.ResponseErrorException(
          new org.eclipse.lsp4j.jsonrpc.messages.ResponseError(
              org.eclipse.lsp4j.jsonrpc.messages.ResponseErrorCode.InvalidParams, invalid.getMessage(), null)));
    }

    ServerCapabilities cap = new ServerCapabilities();
    cap.setTextDocumentSync(TextDocumentSyncKind.Full);

    CompletionOptions co = new CompletionOptions();
    co.setResolveProvider(false);
    co.setTriggerCharacters(List.of("$", "(", ".", ";"));
    cap.setCompletionProvider(co);
    cap.setHoverProvider(true);

    SemanticTokensWithRegistrationOptions stOpts = new SemanticTokensWithRegistrationOptions();
    stOpts.setFull(true);
    stOpts.setLegend(new SemanticTokensLegend(SEMANTIC_TOKEN_TYPES, List.of()));
    cap.setSemanticTokensProvider(stOpts);

    CodeActionOptions caOpts = new CodeActionOptions(
        List.of(CodeActionKind.QuickFix, CodeActionKind.RefactorRewrite));
    cap.setCodeActionProvider(caOpts);
    cap.setDocumentSymbolProvider(true);
    cap.setRenameProvider(true);
    cap.setDocumentHighlightProvider(true);
    cap.setSignatureHelpProvider(new org.eclipse.lsp4j.SignatureHelpOptions(List.of("(", ",")));
    cap.setCodeLensProvider(new org.eclipse.lsp4j.CodeLensOptions(false));
    cap.setInlayHintProvider(true);
    cap.setFoldingRangeProvider(true);
    cap.setDefinitionProvider(true);
    cap.setLinkedEditingRangeProvider(true);
    cap.setWorkspaceSymbolProvider(true);
    cap.setDocumentFormattingProvider(true);

    Map<String, Object> aot = new LinkedHashMap<>();
    aot.put("enabled", aotDiagnostics != null);
    // The compiler runs only when enabled, on didOpen and didSave of a document with a Rust code
    // block; an edit cancels the running build and drops its result.
    aot.put("startsCompiler", aotDiagnostics != null);
    aot.put("triggers", List.of("didOpen", "didSave"));
    aot.put("cancelOnChange", true);
    if (aotDiagnostics != null) aot.put("timeoutMillis", aotDiagnostics.settings().timeout().toMillis());
    cap.setExperimental(Map.of(
        "embeddedLanguageDiagnostics", Map.of(
            "enabled", embeddedDiagnostics != null, "fullDocument", true, "executesUserCode", false),
        AotCompilerDiagnostics.OPTION, aot));
    return CompletableFuture.completedFuture(new InitializeResult(cap));
  }

  // =========================================================================
  // File format: FormulaInfo multi-section document
  //   tags:NORMAL
  //   description:...
  //   formula:          ← delimiter; formula content follows
  //   $x + $y
  //   ---END_OF_PART---
  // =========================================================================

  private static final String FORMULA_LINE_MARKER = "formula:";
  private static final String PART_END_MARKER     = "---END_OF_PART---";

  /**
   * Extracts the first formula section from a FormulaInfo-style document.
   * Returns null if no {@code formula:} marker is found (plain .tinyexp).
   *
   * @return FormulaSection with the formula text and the line-number offset
   *         within the original document where the formula content starts.
   */
  static FormulaSection extractFormulaSection(String fullContent) {
    String[] lines = fullContent.split("\n", -1);
    for (int i = 0; i < lines.length; i++) {
      // Strip \r so Windows (\r\n) and Unix (\n) line endings both work
      String stripped = lines[i].stripTrailing().replace("\r", "");
      if (FORMULA_LINE_MARKER.equals(stripped)) {
        int formulaLineOffset = i + 1; // first line of formula content
        StringBuilder sb = new StringBuilder();
        for (int j = formulaLineOffset; j < lines.length; j++) {
          String fline = lines[j].replace("\r", "");
          if (PART_END_MARKER.equals(fline.stripTrailing())) break;
          sb.append(lines[j].replace("\r", "")); // keep original spacing
          sb.append('\n');
        }
        return new FormulaSection(sb.toString(), formulaLineOffset);
      }
    }
    return null; // no formula: marker — plain expression file
  }

  // =========================================================================
  // parseDocument — extract formula section via DocumentFilter, then enrich
  // =========================================================================

  @Override
  public synchronized ParseResult parseDocument(String uri, String content) {
    // Every full snapshot must reach the provider, including changes outside the first formula.
    if (embeddedDiagnostics != null) incrementalCaches.remove(uri);
    FormulaSection fs = documentFilter.extract(content);

    if (fs != null) {
      // FormulaInfo file: suppress the parent's whole-file diagnostics, then parse formula portion.
      if (extClient != null && embeddedDiagnostics == null) {
        extClient.publishDiagnostics(new PublishDiagnosticsParams(uri, List.of()));
      }
      return parseAndEnrich(uri, fs.content(), fs.lineOffset(), content);
    }

    // Plain expression file: parse directly (bypasses parent so we can capture ctx diagnostics).
    return parseAndEnrich(uri, content, 0, content);
  }

  /**
   * Core parse + enrich pipeline. Parses {@code formulaContent}, captures
   * {@link org.unlaxer.context.ParseFailureDiagnostics} from the {@link ParseContext} before
   * closing it, then publishes enriched LSP diagnostics with parser-derived offset and hints.
   *
   * @param uri            document URI
   * @param formulaContent formula text to parse (may be a sub-section of the full document)
   * @param lineOffset     number of lines to add to parser positions when publishing diagnostics
   * @param fullContent    full document content (includes metadata headers)
   */
  public ParseResult parseAndEnrich(String uri, String formulaContent, int lineOffset, String fullContent) {
    // ── Incremental parse cache: detect unchanged content and skip reparse ──
    IncrementalParseCache cache = incrementalCaches.computeIfAbsent(uri, k -> new IncrementalParseCache());
    List<String> chunks = cache.splitIntoChunks(formulaContent, ",", ";");

    boolean hasChangedChunk = false;
    for (String chunk : chunks) {
      if (cache.getCached(chunk) == null) {
        hasChangedChunk = true;
        break;
      }
    }

    // If no chunks changed, reuse the previous ExtDocumentState entirely
    if (!hasChangedChunk) {
      ExtDocumentState prev = extDocuments.get(uri);
      if (prev != null) {
        IncrementalParseCache.CacheStats stats = cache.stats();
        System.err.printf("[IncrementalParseCache] uri=%s ALL_CACHED chunks=%d entries=%d hitRate=%.1f%%%n",
            uri, chunks.size(), stats.entries(), stats.hitRate() * 100);
        return prev.parseResult();
      }
    }

    // ── Full reparse (at least one chunk changed) ──
    StringSource source = createRootSource(formulaContent);
    ParseResult result;
    org.unlaxer.context.ParseFailureDiagnostics ctxDiag = null;
    List<ScopeStore.SymbolDiagnostic> scopeDiagnostics = new ArrayList<>();
    List<ScopeStore.SymbolInfo>       declarations     = new ArrayList<>();
    List<ScopeStore.ReferenceInfo>    references       = new ArrayList<>();

    if (source == null) {
      result = new ParseResult(false, 0, formulaContent.length());
    } else {
      Parser rootParser = TinyExpressionP4Parsers.getRootParser();
      ParseContext ctx = createParseContext(source);
      ScopeStore.registerDispatcher(ctx);
      Parsed parsed;
      try {
        parsed = rootParser.parse(ctx);
        ctxDiag = ctx.getParseFailureDiagnostics();

        // Extract scope information BEFORE closing context
        scopeDiagnostics.addAll(ScopeStore.getDiagnostics(ctx));
        declarations.addAll(ScopeStore.getAllDeclarations(ctx));
        references.addAll(ScopeStore.getAllReferences(ctx));
      } finally {
        ctx.close();
      }
      int consumed = 0;
      if (parsed.isSucceeded() && parsed.getConsumed() != null) {
        String s = parsed.getConsumed().source.sourceAsString();
        if (s != null) consumed = s.length();
      }
      result = new ParseResult(parsed.isSucceeded(), consumed, formulaContent.length());
    }

    // ── Update incremental cache with the current chunks ──
    int chunkLineOffset = lineOffset;
    for (String chunk : chunks) {
      if (cache.getCached(chunk) == null) {
        // Parse each changed chunk individually for cache storage
        Token chunkToken = null;
        try {
          StringSource chunkSource = createRootSource(chunk);
          if (chunkSource != null) {
            Parser chunkParser = TinyExpressionP4Parsers.getRootParser();
            ParseContext chunkCtx = createParseContext(chunkSource);
            try {
              Parsed chunkParsed = chunkParser.parse(chunkCtx);
              if (chunkParsed.isSucceeded() && chunkParsed.getConsumed() != null) {
                chunkToken = chunkParsed.getConsumed();
              }
            } finally {
              chunkCtx.close();
            }
          }
        } catch (Exception ignored) {
          // Chunk-level parse failure is fine; the full parse result is authoritative
        }
        cache.put(chunk, chunkToken, chunkLineOffset);
      }
      // Advance line offset by the number of newlines in this chunk
      for (int i = 0; i < chunk.length(); i++) {
        if (chunk.charAt(i) == '\n') chunkLineOffset++;
      }
    }

    IncrementalParseCache.CacheStats stats = cache.stats();
    System.err.printf("[IncrementalParseCache] uri=%s REPARSED chunks=%d entries=%d hits=%d misses=%d hitRate=%.1f%%%n",
        uri, chunks.size(), stats.entries(), stats.hits(), stats.misses(), stats.hitRate() * 100);

    TinyExpressionP4AST ast = null;
    P4PreferredAstMapper.ParsedAst parsedAst = null;
    if (result.succeeded() && result.consumedLength() == result.totalLength()) {
      try {
        parsedAst = P4PreferredAstMapper.parseDetailed(formulaContent);
        ast = parsedAst.ast();
      } catch (Exception ignored) {}
    } else if (source != null) {
      // #290: the default engine (type-neutral) also reads formulas the typed grammar of this
      // server rejects, e.g. `if($vip){$name + '様'}else{$name}`. Those run, so they are not
      // syntax errors here either. Everything else keeps the typed grammar's diagnostic.
      try {
        parsedAst = P4PreferredAstMapper.parseDetailed(formulaContent);
        ast = parsedAst.ast();
        result = new ParseResult(true, formulaContent.length(), formulaContent.length());
        ctxDiag = null;
      } catch (Exception stillRejected) {
        parsedAst = null;
      }
    }
    List<SemanticIssue> semanticIssues =
        computeStrictMatchSemanticIssues(formulaContent, parsedAst, result);

    ParseFailureDiagnostics failures = buildFailureDiagnostics(result, formulaContent, ctxDiag);
    extDocuments.put(uri, new ExtDocumentState(
        formulaContent,
        result,
        ast,
        failures,
        semanticIssues,
        declarations,
        references,
        lineOffset,
        fullContent));

    if (extClient != null) {
      List<Diagnostic> formulaInfoDiags = computeFormulaInfoDiagnostics(uri, fullContent);
      List<Diagnostic> catalogDiags = computeCatalogDiagnostics(formulaContent, declarations, lineOffset);
      publishEnrichedDiagnostics(uri, formulaContent, failures, semanticIssues, scopeDiagnostics, lineOffset, formulaInfoDiags, catalogDiags);
    }
    return result;
  }

  // =========================================================================
  // getTextDocumentService — return extended implementation
  // =========================================================================

  @Override
  public TextDocumentService getTextDocumentService() {
    return new ExtTextDocumentService(this);
  }

  // =========================================================================
  // getWorkspaceService — return extended implementation
  // =========================================================================

  @Override
  public WorkspaceService getWorkspaceService() {
    return new ExtWorkspaceService(this);
  }

  // =========================================================================
  // Private helpers
  // =========================================================================

  /**
   * Builds typed failure diagnostics from parse result and parser-native context diagnostics.
   *
   * <p>Priority:
   * <ol>
   *   <li>If parse succeeded fully → {@link ParseFailureDiagnostics#absent()}</li>
   *   <li>If {@code ctxDiag} is available → use farthest offset + expected-hint candidates</li>
   *   <li>Otherwise → snippet at {@code result.consumedLength()}</li>
   * </ol>
   */
  private ParseFailureDiagnostics buildFailureDiagnostics(
      ParseResult result, String content,
      org.unlaxer.context.ParseFailureDiagnostics ctxDiag) {
    if (result.succeeded() && result.consumedLength() == result.totalLength()) {
      return ParseFailureDiagnostics.absent();
    }

    if (ctxDiag != null) {
      // ctxDiag.getFarthestOffset() is code-point based (org.unlaxer.context.ParseFailureDiagnostics,
      // backed by the code-point-indexed StringSource); normalize to a UTF-16 offset here so that
      // every consumer of ParseFailureDiagnostics.Present.failureOffset() — including the fallback
      // branch below, which is already UTF-16 based (String.length()) — shares one unit.
      int offset = codePointOffsetToUtf16Offset(content, ctxDiag.getFarthestOffset());
      List<String> hints = toDisplayHints(ctxDiag);
      return ParseFailureDiagnostics.present(offset, hints);
    }

    // Fall back: snippet from consumedLength.
    int offset = result.consumedLength();
    List<String> hints = List.of();
    if (offset < content.length()) {
      String remaining = content.substring(offset, Math.min(offset + 20, content.length())).strip();
      if (!remaining.isEmpty()) {
        hints = List.of("near: '" + remaining + "'");
      }
    }
    return ParseFailureDiagnostics.present(offset, hints);
  }

  /**
   * Extracts display hints from {@link org.unlaxer.context.ParseFailureDiagnostics}.
   * Uses {@code expectedHintCandidates} (e.g. "Expected ','") when available,
   * then falls back to {@code expectedParsers} class names.
   */
  private static List<String> toDisplayHints(
      org.unlaxer.context.ParseFailureDiagnostics ctxDiag) {
    List<org.unlaxer.context.ParseFailureDiagnostics.ExpectedHintCandidate> candidates =
        ctxDiag.getExpectedHintCandidates();
    if (!candidates.isEmpty()) {
      return candidates.stream()
          .map(org.unlaxer.context.ParseFailureDiagnostics.ExpectedHintCandidate::getDisplayHint)
          .filter(h -> h != null && !h.isBlank())
          .distinct()
          .toList();
    }
    List<String> parsers = ctxDiag.getExpectedParsers();
    if (!parsers.isEmpty()) {
      return List.of("Expected: " + parsers.get(0));
    }
    return List.of();
  }

  /**
   * Compute TE022 ("利用可能な変数名ではありません") diagnostics for $variable
   * references that are neither declared in-document nor present in the
   * catalog. issue #11 §3 「変数カタログ補完が未移植」 の診断 port。
   *
   * <p>Skipped entirely when no catalog is configured — without an authoritative
   * allow-list, flagging arbitrary variables would be noisy and wrong.
   */
  private List<Diagnostic> computeCatalogDiagnostics(
      String content, List<ScopeStore.SymbolInfo> declarations, int lineOffset) {
    if (content == null || catalogResolver == null || catalogResolver.isEmpty()) {
      return List.of();
    }
    Set<String> declaredVarNames = new java.util.HashSet<>();
    for (ScopeStore.SymbolInfo d : declarations) {
      String n = d.name();
      if (n != null && n.startsWith("$")) declaredVarNames.add(n);
    }
    List<Diagnostic> out = new ArrayList<>();
    Set<Integer> reportedOffsets = new java.util.HashSet<>();
    Matcher m = VARIABLE_PATTERN.matcher(content);
    while (m.find()) {
      String dollarName = "$" + m.group(1);
      String bareName = m.group(1);
      if (declaredVarNames.contains(dollarName)) continue;
      if (catalogResolver.lookup(bareName) != null) continue;
      int offset = m.start();
      if (!reportedOffsets.add(offset)) continue;
      int length = dollarName.length();
      Position start = offsetToPositionWithOffset(content, offset, lineOffset);
      Position end = offsetToPositionWithOffset(content, offset + length, lineOffset);
      Diagnostic d = new Diagnostic();
      d.setRange(new Range(start, end));
      d.setSeverity(DiagnosticSeverity.Warning);
      d.setSource("tinyexpression-p4-catalog");
      d.setCode(Either.forLeft("TE022"));
      CatalogProvider.ErrorCode te022 = catalog().errorCode("TE022");
      String message = te022.template("UNKNOWN_VARIABLE",
          Map.of("fullMessage", te022.fullMessage(), "symbol", dollarName));
      d.setMessage(message != null ? message
          : te022.fullMessage() + " (catalog 未登録の変数: " + dollarName + ")");
      d.setData(diagnosticData(
          "TE022", "catalog", start,
          Map.of("symbol", dollarName, "fix", te022.fix().text())));
      out.add(d);
    }
    return out;
  }

  private void publishEnrichedDiagnostics(String uri, String content,
      ParseFailureDiagnostics failures,
      List<SemanticIssue> semanticIssues,
      List<ScopeStore.SymbolDiagnostic> scopeDiagnostics,
      int lineOffset,
      List<Diagnostic> formulaInfoDiags,
      List<Diagnostic> catalogDiagnostics) {
    List<Diagnostic> diagnostics = new ArrayList<>(formulaInfoDiags);
    diagnostics.addAll(catalogDiagnostics);
    // Semantic diagnostics from ScopeStore (@declares / @backref).
    //
    // De-duplicated defensively: the generated @backref semantic action registers via
    // ScopeStore.addDiagnostic(...) from a TransactionListener#onCommit callback on a
    // SafeFailureMemoizable (packrat-memoizable) parser. ScopeStore's own javadoc warns
    // that the transaction container can self-notify a listener more than once for what
    // is logically a single successful match (this is exactly why registerDispatcher()
    // was turned into a no-op upstream — calling it used to double the notification).
    // A stray duplicate notification here would surface as the exact same
    // (offset, length, severity, message) diagnostic reported twice; collapsing on that
    // identity keeps at most one LSP diagnostic per distinct scope finding regardless of
    // how many times the underlying commit callback fired.
    java.util.LinkedHashSet<ScopeStore.SymbolDiagnostic> dedupedScopeDiagnostics =
        new java.util.LinkedHashSet<>(scopeDiagnostics);
    for (ScopeStore.SymbolDiagnostic sd : dedupedScopeDiagnostics) {
      Range range = codePointOffsetToRangeWithOffset(content, sd.offset(), sd.length(), lineOffset);
      Diagnostic d = new Diagnostic();
      d.setRange(range);
      d.setSeverity(switch (sd.severity()) {
        case ERROR   -> DiagnosticSeverity.Error;
        case WARNING -> DiagnosticSeverity.Warning;
        case INFO    -> DiagnosticSeverity.Information;
        case HINT    -> DiagnosticSeverity.Hint;
      });
      d.setSource("tinyexpression-p4-scope");
      d.setMessage(sd.message());
      diagnostics.add(d);
    }
    for (SemanticIssue semanticIssue : semanticIssues) {
      Diagnostic d = new Diagnostic();
      d.setRange(codePointOffsetToRangeWithOffset(
          content, semanticIssue.offset(), semanticIssue.length(), lineOffset));
      d.setSeverity(DiagnosticSeverity.Error);
      d.setSource("tinyexpression-p4-semantic");
      d.setCode(Either.forLeft(semanticIssue.code()));
      d.setMessage(semanticIssue.message());
      String semanticFix = catalogFix(semanticIssue.code());
      d.setData(diagnosticData(
          semanticIssue.code(), "semantic", d.getRange().getStart(),
          semanticFix == null ? Map.of() : Map.of("fix", semanticFix)));
      diagnostics.add(d);
    }
    if (failures.hasFailure()) {
      int offset = failures.failureOffset();
      String snippet = content
          .substring(offset, Math.min(offset + 20, content.length()))
          .strip();

      Position start = offsetToPositionWithOffset(content, offset, lineOffset);
      // Range end: end of the failing line — more focused than end-of-file.
      int lineEnd = offset;
      while (lineEnd < content.length() && content.charAt(lineEnd) != '\n') lineEnd++;
      Position end = offsetToPositionWithOffset(content, lineEnd, lineOffset);

      Diagnostic d = new Diagnostic();
      d.setRange(new Range(start, end));
      d.setSeverity(DiagnosticSeverity.Error);
      d.setSource("tinyexpression-p4");

      String hint = failures.expectedHints().isEmpty() ? "" : failures.expectedHints().get(0);
      // Recognition may fail at either character of &&/||. Only catalog classification
      // uses this local hint; the parser offset and expectedHints metadata stay untouched.
      String operator = CatalogProvider.operatorAtFailure(content, offset);
      if (operator != null) hint = "Unexpected " + operator;
      String leading = content.substring(0, offset);
      String code = resolveCode(hint, snippet, leading);
      d.setCode(Either.forLeft(code));

      String message = resolveCatalogMessage(hint, snippet, leading);
      d.setMessage(message);
      String fix = catalogFix(code);
      Map<String, Object> details = new LinkedHashMap<>();
      details.put("offset", offset);
      details.put("consumedLength", offset);
      details.put("totalLength", content.length());
      details.put("expectedHints", failures.expectedHints());
      if (fix != null) details.put("fix", fix);
      d.setData(diagnosticData(code, "syntax", start, details));
      diagnostics.add(d);
    }
    if (embeddedDiagnostics != null) {
      try {
        diagnostics.addAll(embeddedDiagnostics.analyze(uri, embeddedVersions.getOrDefault(uri, 0),
            extDocuments.get(uri).fullContent()));
      } catch (RuntimeException failure) {
        Diagnostic diagnostic = new Diagnostic(new Range(new Position(0, 0), new Position(0, 0)),
            "Embedded language analysis unavailable: " + failure.getMessage(), DiagnosticSeverity.Warning, "tinyexpression-embedded");
        diagnostic.setCode("EMBEDDED_UNAVAILABLE");
        diagnostics.add(diagnostic);
      }
    }
    publishedParserDiagnostics.put(uri, List.copyOf(diagnostics));
    if (aotDiagnostics != null) diagnostics.addAll(aotDiagnostics.current(uri));
    var published = new PublishDiagnosticsParams(uri, diagnostics);
    if (embeddedDiagnostics != null) published.setVersion(embeddedVersions.getOrDefault(uri, 0));
    else if (aotDiagnostics != null && aotDiagnostics.version(uri) != null) published.setVersion(aotDiagnostics.version(uri));
    extClient.publishDiagnostics(published);
  }

  /** A build finished for the current text of {@code uri}: publish its errors with the rest. */
  private synchronized void republishWithCompilerDiagnostics(String uri) {
    if (extClient == null || aotDiagnostics == null) return;
    List<Diagnostic> diagnostics = new ArrayList<>(publishedParserDiagnostics.getOrDefault(uri, List.of()));
    diagnostics.addAll(aotDiagnostics.current(uri));
    var published = new PublishDiagnosticsParams(uri, diagnostics);
    if (embeddedDiagnostics != null) published.setVersion(embeddedVersions.getOrDefault(uri, 0));
    else if (aotDiagnostics.version(uri) != null) published.setVersion(aotDiagnostics.version(uri));
    extClient.publishDiagnostics(published);
  }

  @Override
  public CompletableFuture<Object> shutdown() {
    AotCompilerDiagnostics aot;
    synchronized (this) {
      aot = aotDiagnostics;
      aotDiagnostics = null;
    }
    if (aot != null) aot.close();
    return super.shutdown();
  }

  private List<SemanticIssue> computeStrictMatchSemanticIssues(
      String content,
      P4PreferredAstMapper.ParsedAst parsed,
      ParseResult result) {
    if (content == null
        || content.isBlank()
        || result == null
        || !result.succeeded()
        || result.consumedLength() != result.totalLength()) {
      return List.of();
    }

    P4StrictMatchTypingValidator.Violation violation = parsed == null
        ? null
        : P4StrictMatchTypingValidator.firstViolationDetail(
            parsed.ast(), content, parsed.sourceText()).orElse(null);
    if (violation == null) {
      return List.of();
    }
    return List.of(toStrictMatchSemanticIssue(violation));
  }

  private SemanticIssue toStrictMatchSemanticIssue(P4StrictMatchTypingValidator.Violation violation) {
    String message = catalog().errorCode("TE025").template(
        violation.kind().name(), Map.of("snippet", String.valueOf(violation.snippet())));
    if (message == null) {
      message = catalog().errorCode("TE025").fullMessage() + " (詳細: " + violation.snippet() + ")";
    }
    return new SemanticIssue("TE025", message, violation.startOffset(), violation.length());
  }

  /** Convert character offset to Position (line, character), applying line offset. */
  public static Position offsetToPositionWithOffset(String content, int offset, int lineOffset) {
    int line = 0;
    int column = 0;
    for (int i = 0; i < offset && i < content.length(); i++) {
      if (content.charAt(i) == '\n') {
        line++;
        column = 0;
      } else {
        column++;
      }
    }
    return new Position(line + lineOffset, column);
  }

  /** Convert a character offset and length to a Range, applying line offset. */
  public static Range offsetToRangeWithOffset(String content, int offset, int length, int lineOffset) {
    Position start = offsetToPositionWithOffset(content, offset, lineOffset);
    Position end = offsetToPositionWithOffset(content, offset + length, lineOffset);
    return new Range(start, end);
  }

  /**
   * Converts a single parser-native code-point offset into a UTF-16 char offset
   * into {@code content}. The unlaxer parser runtime (see {@code StringSource})
   * counts Unicode code points, while {@code String.charAt}/{@code Position.character}
   * count UTF-16 code units — these differ by one per BMP-external character
   * (e.g. U+1F600 😀) preceding the offset. Every conversion from a parser-reported
   * offset to an LSP {@link Position}/{@link Range} must go through this helper
   * (or {@link #codePointOffsetToPositionWithOffset} / {@link #codePointOffsetToRangeWithOffset}
   * built on top of it) rather than being passed directly to
   * {@link #offsetToPositionWithOffset}, which assumes its input is already a UTF-16 offset.
   */
  static int codePointOffsetToUtf16Offset(String content, int codePointOffset) {
    int codePoints = content.codePointCount(0, content.length());
    int clampedCodePoint = Math.max(0, Math.min(codePointOffset, codePoints));
    return content.offsetByCodePoints(0, clampedCodePoint);
  }

  /** Convert a single parser-native code-point offset into an LSP {@link Position}. */
  static Position codePointOffsetToPositionWithOffset(String content, int offset, int lineOffset) {
    return offsetToPositionWithOffset(content, codePointOffsetToUtf16Offset(content, offset), lineOffset);
  }

  /** Convert code-point offsets from owned AST spans into LSP UTF-16 positions. */
  static Range codePointOffsetToRangeWithOffset(
      String content, int offset, int length, int lineOffset) {
    int codePoints = content.codePointCount(0, content.length());
    int startCodePoint = Math.max(0, Math.min(offset, codePoints));
    int endCodePoint = Math.max(startCodePoint,
        Math.min(startCodePoint + Math.max(0, length), codePoints));
    int startUtf16 = content.offsetByCodePoints(0, startCodePoint);
    int endUtf16 = content.offsetByCodePoints(0, endCodePoint);
    return offsetToRangeWithOffset(content, startUtf16, endUtf16 - startUtf16, lineOffset);
  }

  // =========================================================================
  // Semantic token computation — type-safe token-tree walk
  // =========================================================================

  List<Integer> computeSemanticTokens(String content, int lineOffset) {
    StringSource source = createRootSource(content);
    if (source == null) return Collections.emptyList();

    Parser rootParser = TinyExpressionP4Parsers.getRootParser();
    ParseContext context = createParseContext(source);
    Parsed parsed;
    try {
      parsed = rootParser.parse(context);
    } finally {
      context.close();
    }
    if (!parsed.isSucceeded()) return Collections.emptyList();

    List<Token> leaves = new ArrayList<>();
    collectLeaves(parsed.getConsumed(), leaves);
    leaves.sort(Comparator.comparingInt(t -> t.source.offsetFromRoot().value()));

    List<Integer> data = new ArrayList<>();
    // prevLine/prevChar are in full-document coordinates (lineOffset applied)
    int prevLine = 0, prevChar = 0;

    for (Token leaf : leaves) {
      int tokenType = classifyLeafToken(leaf);
      if (tokenType < 0) continue;

      String text = leaf.source.sourceAsString();
      if (text == null || text.isBlank()) continue;

      // leaf.source.offsetFromRoot() is code-point based (unlaxer StringSource); convert to a
      // UTF-16 offset before line/column counting, same as diagnostic ranges below.
      int offset = codePointOffsetToUtf16Offset(content, leaf.source.offsetFromRoot().value());
      int[] lc = offsetToLineChar(content, offset);
      int line = lc[0] + lineOffset; // shift into full-document coordinates
      int col  = lc[1];
      int length = text.length();

      int deltaLine = line - prevLine;
      int deltaChar = (deltaLine == 0) ? (col - prevChar) : col;

      data.add(deltaLine);
      data.add(deltaChar);
      data.add(length);
      data.add(tokenType);
      data.add(0); // no modifiers

      prevLine = line;
      prevChar = col;
    }
    return data;
  }

  private static void collectLeaves(Token token, List<Token> out) {
    if (token == null) return;
    if (token.filteredChildren == null || token.filteredChildren.isEmpty()) {
      out.add(token);
      return;
    }
    for (Token child : token.filteredChildren) {
      collectLeaves(child, out);
    }
  }

  /**
   * Classifies a leaf token into a semantic type index.
   * Type-safe: uses {@code instanceof} pattern matching on parser type,
   * then text comparison for keywords and operators.
   *
   * @return token type index (0-6), or -1 to skip
   */
  private static int classifyLeafToken(Token token) {
    Parser parser = token.getParser();
    String text = token.source.sourceAsString();
    if (text == null || text.isBlank()) return -1;
    String stripped = text.strip();

    // Parser-type checks (no reflection)
    if (parser instanceof CPPComment) return TOKEN_TYPE_COMMENT;
    if (parser instanceof SpaceParser) return -1;
    if (parser instanceof NumberParser) return TOKEN_TYPE_NUMBER;
    if (parser instanceof SingleQuotedParser) return TOKEN_TYPE_STRING;
    if (parser instanceof org.unlaxer.parser.elementary.WildCardStringTerminatorParser) return TOKEN_TYPE_STRING;

    // Text-based classification
    if (KEYWORD_SET.contains(stripped)) return TOKEN_TYPE_KEYWORD;
    if (OPERATOR_SET.contains(stripped)) return TOKEN_TYPE_OPERATOR;
    if ("$".equals(stripped)) return TOKEN_TYPE_VARIABLE;
    if (parser instanceof IdentifierParser) return TOKEN_TYPE_VARIABLE;

    return -1;
  }

  private static int[] offsetToLineChar(String content, int offset) {
    int line = 0, col = 0;
    for (int i = 0; i < offset && i < content.length(); i++) {
      if (content.charAt(i) == '\n') { line++; col = 0; } else { col++; }
    }
    return new int[]{line, col};
  }

  // =========================================================================
  // Java code block detection and tokenization (FormulaInfo Phase 2)
  // =========================================================================

  /** Pattern matching the opening fence of a Java code block: ```java or ```java:ClassName */
  private static final Pattern JAVA_FENCE_OPEN  = Pattern.compile("^\\s*(`{3,})java(?::[A-Za-z_][A-Za-z0-9_]*(?:\\.[A-Za-z_][A-Za-z0-9_]*)*)?\\s*$");
  /** Pattern matching the closing fence of a code block: ``` */
  private static final Pattern JAVA_FENCE_CLOSE = Pattern.compile("^\\s*```\\s*$");

  /** Java keywords for syntax highlighting inside ```java blocks. */
  private static final Set<String> JAVA_KEYWORD_SET = Set.of(
      "abstract", "assert", "boolean", "break", "byte", "case", "catch",
      "char", "class", "const", "continue", "default", "do", "double",
      "else", "enum", "extends", "final", "finally", "float", "for",
      "goto", "if", "implements", "import", "instanceof", "int",
      "interface", "long", "native", "new", "package", "private",
      "protected", "public", "return", "short", "static", "strictfp",
      "super", "switch", "synchronized", "this", "throw", "throws",
      "transient", "try", "void", "volatile", "while",
      "true", "false", "null");

  /** Java built-in / common type names highlighted as "type" tokens. */
  private static final Set<String> JAVA_TYPE_SET = Set.of(
      "String", "Integer", "Long", "Double", "Float", "Boolean",
      "Object", "List", "Map", "Set", "Optional", "BigDecimal",
      "Override", "Deprecated", "SuppressWarnings");

  /** Regex patterns for Java token extraction (order matters — first match wins). */
  private static final Pattern JAVA_LINE_COMMENT  = Pattern.compile("//.*");
  private static final Pattern JAVA_STRING_LITERAL = Pattern.compile("\"(?:[^\"\\\\]|\\\\.)*\"");
  private static final Pattern JAVA_CHAR_LITERAL   = Pattern.compile("'(?:[^'\\\\]|\\\\.)*'");
  private static final Pattern JAVA_NUMBER_LITERAL = Pattern.compile("\\b(?:0[xX][0-9a-fA-F_]+|0[bB][01_]+|[0-9][0-9_]*(?:\\.[0-9_]*)?(?:[eE][+-]?[0-9_]+)?[fFdDlL]?)\\b");
  private static final Pattern JAVA_ANNOTATION     = Pattern.compile("@[A-Za-z_]\\w*");
  private static final Pattern JAVA_IDENTIFIER     = Pattern.compile("[A-Za-z_$][A-Za-z0-9_$]*");

  /**
   * Checks whether the given line (0-based, in the full document) falls inside
   * a {@code ```java} fenced code block.
   *
   * @param fullContent the full document text
   * @param line        0-based line number in the full document
   * @return true if the line is inside a Java code block (not on the fence lines themselves)
   */
  static boolean isInsideJavaCodeBlock(String fullContent, int line) {
    if (fullContent == null) return false;
    String[] lines = fullContent.split("\n", -1);
    boolean inside = false;
    String closing = null;
    for (int i = 0; i < lines.length && i <= line; i++) {
      String stripped = lines[i].stripTrailing().replace("\r", "");
      var opening = JAVA_FENCE_OPEN.matcher(stripped);
      if (!inside && opening.matches()) {
        inside = true;
        closing = opening.group(1);
        continue;
      }
      if (inside && closesJavaFence(lines[i], stripped, closing)) {
        inside = false;
        continue;
      }
    }
    return inside;
  }

  private static boolean closesJavaFence(String original, String stripped, String fence) {
    // Keep the old three-backtick editor tolerance; extended fences are exact lines.
    return fence.length() == 3 ? JAVA_FENCE_CLOSE.matcher(stripped).matches()
        : original.replace("\r", "").equals(fence);
  }

  /**
   * Represents a range of lines forming a Java code block inside a FormulaInfo document.
   * {@code startLine} is the first content line (after the opening fence),
   * {@code endLine} is exclusive (the closing fence line or end of document).
   */
  record JavaCodeBlock(int startLine, int endLine) {}

  /**
   * Finds all Java code block ranges (content lines only, excluding fences)
   * in the full document.
   */
  static List<JavaCodeBlock> findJavaCodeBlocks(String fullContent) {
    if (fullContent == null) return Collections.emptyList();
    String[] lines = fullContent.split("\n", -1);
    List<JavaCodeBlock> blocks = new ArrayList<>();
    boolean inside = false;
    int blockStart = -1;
    String closing = null;
    for (int i = 0; i < lines.length; i++) {
      String stripped = lines[i].stripTrailing().replace("\r", "");
      var opening = JAVA_FENCE_OPEN.matcher(stripped);
      if (!inside && opening.matches()) {
        inside = true;
        closing = opening.group(1);
        blockStart = i + 1;
        continue;
      }
      if (inside && closesJavaFence(lines[i], stripped, closing)) {
        blocks.add(new JavaCodeBlock(blockStart, i));
        inside = false;
        continue;
      }
    }
    // Unclosed block — treat rest of document as Java
    if (inside && blockStart >= 0) {
      blocks.add(new JavaCodeBlock(blockStart, lines.length));
    }
    return blocks;
  }

  /**
   * Simple record to hold a semantic token before it is delta-encoded.
   */
  record SemanticToken(int line, int startChar, int length, int tokenType) {}

  /**
   * Tokenizes a single line of Java code using regex-based pattern matching.
   * Returns a list of {@link SemanticToken} entries with absolute positions.
   *
   * @param line       the text of the line
   * @param lineNumber 0-based line number in the full document
   * @return list of semantic tokens found on this line
   */
  static List<SemanticToken> tokenizeJavaLine(String line, int lineNumber) {
    List<SemanticToken> tokens = new ArrayList<>();
    // Track which character positions are already claimed
    boolean[] claimed = new boolean[line.length()];

    // Pass 1: line comments (highest priority — claims rest of line)
    Matcher m = JAVA_LINE_COMMENT.matcher(line);
    while (m.find()) {
      markAndAdd(tokens, claimed, lineNumber, m.start(), m.end() - m.start(), TOKEN_TYPE_COMMENT);
    }

    // Pass 2: string literals
    m = JAVA_STRING_LITERAL.matcher(line);
    while (m.find()) {
      markAndAdd(tokens, claimed, lineNumber, m.start(), m.end() - m.start(), TOKEN_TYPE_STRING);
    }

    // Pass 3: char literals
    m = JAVA_CHAR_LITERAL.matcher(line);
    while (m.find()) {
      markAndAdd(tokens, claimed, lineNumber, m.start(), m.end() - m.start(), TOKEN_TYPE_STRING);
    }

    // Pass 4: number literals
    m = JAVA_NUMBER_LITERAL.matcher(line);
    while (m.find()) {
      if (!anyClaimed(claimed, m.start(), m.end())) {
        markAndAdd(tokens, claimed, lineNumber, m.start(), m.end() - m.start(), TOKEN_TYPE_NUMBER);
      }
    }

    // Pass 5: annotations
    m = JAVA_ANNOTATION.matcher(line);
    while (m.find()) {
      if (!anyClaimed(claimed, m.start(), m.end())) {
        markAndAdd(tokens, claimed, lineNumber, m.start(), m.end() - m.start(), TOKEN_TYPE_FUNCTION);
      }
    }

    // Pass 6: identifiers (keywords, types, or variables)
    m = JAVA_IDENTIFIER.matcher(line);
    while (m.find()) {
      if (!anyClaimed(claimed, m.start(), m.end())) {
        String word = m.group();
        int type;
        if (JAVA_KEYWORD_SET.contains(word)) {
          type = TOKEN_TYPE_KEYWORD;
        } else if (JAVA_TYPE_SET.contains(word)) {
          type = TOKEN_TYPE_TYPE;
        } else {
          continue; // plain identifier — skip
        }
        markAndAdd(tokens, claimed, lineNumber, m.start(), m.end() - m.start(), type);
      }
    }

    // Sort by start position
    tokens.sort(Comparator.comparingInt(t -> t.startChar()));
    return tokens;
  }

  /** Marks positions as claimed and adds the token, only if no overlap. */
  private static void markAndAdd(List<SemanticToken> tokens, boolean[] claimed,
      int lineNumber, int start, int length, int tokenType) {
    if (anyClaimed(claimed, start, start + length)) return;
    for (int i = start; i < start + length && i < claimed.length; i++) {
      claimed[i] = true;
    }
    tokens.add(new SemanticToken(lineNumber, start, length, tokenType));
  }

  private static boolean anyClaimed(boolean[] claimed, int start, int end) {
    for (int i = start; i < end && i < claimed.length; i++) {
      if (claimed[i]) return true;
    }
    return false;
  }

  /**
   * Computes semantic tokens for all Java code blocks in the full document.
   * Returns delta-encoded token data ready to merge with formula tokens.
   */
  List<Integer> computeJavaBlockSemanticTokens(String fullContent) {
    if (fullContent == null) return Collections.emptyList();
    List<JavaCodeBlock> blocks = findJavaCodeBlocks(fullContent);
    if (blocks.isEmpty()) return Collections.emptyList();

    String[] lines = fullContent.split("\n", -1);

    // Collect all tokens from all Java blocks
    List<SemanticToken> allTokens = new ArrayList<>();
    for (JavaCodeBlock block : blocks) {
      for (int i = block.startLine(); i < block.endLine() && i < lines.length; i++) {
        allTokens.addAll(tokenizeJavaLine(lines[i].replace("\r", ""), i));
      }
    }

    if (allTokens.isEmpty()) return Collections.emptyList();

    // Sort by (line, startChar) and delta-encode
    allTokens.sort(Comparator.comparingInt(SemanticToken::line)
        .thenComparingInt(SemanticToken::startChar));

    List<Integer> data = new ArrayList<>();
    int prevLine = 0, prevChar = 0;
    for (SemanticToken t : allTokens) {
      int deltaLine = t.line() - prevLine;
      int deltaChar = (deltaLine == 0) ? (t.startChar() - prevChar) : t.startChar();
      data.add(deltaLine);
      data.add(deltaChar);
      data.add(t.length());
      data.add(t.tokenType());
      data.add(0); // no modifiers
      prevLine = t.line();
      prevChar = t.startChar();
    }
    return data;
  }

  /** Exposes {@code setCatalogResolver} publicly for configuration and testing. */
  @Override
  public void setCatalogResolver(CatalogResolver r) {
    super.setCatalogResolver(r);
  }

  /**
   * Catalog completion with rich fields (issue #11 §3 「変数カタログ補完」 port).
   * The generated parent's {@code catalogCompletion} only forwards label /
   * kind / detail. This variant reads the {@link CatalogResolver} directly so
   * the catalog entry's {@code context} and {@code sourcePath} surface as
   * detail / documentation, and ordering is stabilized via sortText (mirrors
   * the old calculator-lsp catalog-completion shape).
   */
  public List<CompletionItem> richCatalogCompletion(String prefix) {
    if (catalogResolver == null || catalogResolver.isEmpty()) return List.of();
    List<CompletionItem> items = new ArrayList<>();
    for (CatalogEntry entry : catalogResolver.listAll()) {
      if (!prefix.isEmpty() && !entry.name().startsWith(prefix)) continue;
      CompletionItem item = new CompletionItem(entry.name());
      item.setKind(CompletionItemKind.Variable);
      String ctx = entry.context();
      String desc = entry.description();
      String detail = "catalog"
          + (ctx != null && !ctx.isBlank() ? " [" + ctx + "]" : "")
          + (desc != null && !desc.isBlank() ? " — " + desc : "");
      item.setDetail(detail);
      StringBuilder doc = new StringBuilder();
      if (desc != null && !desc.isBlank()) doc.append(desc).append("\n\n");
      if (ctx != null && !ctx.isBlank()) doc.append("**context**: ").append(ctx).append("\n");
      if (entry.sourcePath() != null && !entry.sourcePath().isBlank()) {
        doc.append("**source**: `").append(entry.sourcePath()).append("`");
      }
      if (doc.length() > 0) {
        MarkupContent mc = new MarkupContent();
        mc.setKind("markdown");
        mc.setValue(doc.toString());
        item.setDocumentation(mc);
      }
      // Sort catalog entries after declared symbols (which have no sortText)
      // but before the regex-fallback entries.
      item.setSortText("050_catalog_" + entry.name());
      items.add(item);
    }
    return items;
  }

  /** Reflection-compatible StringSource factory (same as generated code). */
  static StringSource createRootSource(String source) {
    try {
      java.lang.reflect.Method m =
          StringSource.class.getMethod("createRootSource", String.class);
      Object v = m.invoke(null, source);
      if (v instanceof StringSource s) return s;
    } catch (Throwable ignored) {}
    try {
      for (java.lang.reflect.Constructor<?> c : StringSource.class.getDeclaredConstructors()) {
        Class<?>[] types = c.getParameterTypes();
        if (types.length == 0 || types[0] != String.class) continue;
        Object[] args = new Object[types.length];
        args[0] = source;
        c.setAccessible(true);
        Object v = c.newInstance(args);
        if (v instanceof StringSource s) return s;
      }
    } catch (Throwable ignored) {}
    return null;
  }

  /** Enable packrat parsing for interactive requests to avoid exponential PEG retries. */
  static ParseContext createParseContext(StringSource source) {
    ParseContext context = new ParseContext(source);
    try {
      context.enableMemoize();
    } catch (NoSuchMethodError ignored) {
      // Memoization is a performance optimization when running against an older runtime.
    }
    return context;
  }

  // =========================================================================
  // FormulaInfo metadata — field names, value suggestions, dependsOn diagnostics
  // =========================================================================

  /** Metadata field names that may appear before the formula: line. */
  private static final List<String> METADATA_FIELD_NAMES = List.of(
      "calculatorName", "resultType", "numberType", "tags", "description",
      "dependsOn", "var", "executionBackend", "backend",
      "periodStartInclusive", "periodEndExclusive");

  /** Suggested values for resultType: field. */
  private static final List<String> RESULT_TYPE_VALUES = List.of(
      "float", "string", "boolean", "object", "double", "int", "long", "bigDecimal");

  /** Suggested values for executionBackend: field. */
  private static final List<String> EXECUTION_BACKEND_VALUES = List.of(
      "JAVA_CODE", "JAVA_CODE_LEGACY_ASTCREATOR", "AST_EVALUATOR", "DSL_JAVA_CODE",
      "P4_AST_EVALUATOR", "P4_DSL_JAVA_CODE");

  /**
   * Returns true if the given line (0-based, in the full document) is in a
   * FormulaInfo metadata section. Multi-part documents return to metadata mode
   * after each {@code ---END_OF_PART---} marker.
   */
  static boolean isMetadataLine(String fullContent, int line) {
    String[] lines = fullContent.split("\n", -1);
    boolean hasFormula = false;
    for (String candidate : lines) {
      if (FORMULA_LINE_MARKER.equals(candidate.stripTrailing().replace("\r", ""))) {
        hasFormula = true;
        break;
      }
    }
    if (!hasFormula || line < 0 || line >= lines.length) {
      return false;
    }

    boolean inFormula = false;
    for (int i = 0; i < lines.length; i++) {
      String stripped = lines[i].stripTrailing().replace("\r", "");
      if (FORMULA_LINE_MARKER.equals(stripped)) {
        if (i == line) return false;
        inFormula = true;
      } else if (PART_END_MARKER.equals(stripped)) {
        if (i == line) return false;
        inFormula = false;
      } else if (i == line) {
        return !inFormula;
      }
    }
    return false;
  }

  /**
   * Returns the text of the given line (0-based) from the full document content.
   */
  static String lineText(String fullContent, int line) {
    String[] lines = fullContent.split("\n", -1);
    if (line < 0 || line >= lines.length) return "";
    return lines[line].replace("\r", "");
  }

  /**
   * Parses a FormulaInfo multi-section document and collects all calculatorName values
   * mapped to their line numbers (0-based, in the full document).
   */
  static Map<String, Integer> collectCalculatorNames(String fullContent) {
    Map<String, Integer> result = new LinkedHashMap<>();
    String[] lines = fullContent.split("\n", -1);
    for (int i = 0; i < lines.length; i++) {
      String stripped = lines[i].stripTrailing().replace("\r", "");
      if (stripped.startsWith("calculatorName:")) {
        String name = stripped.substring("calculatorName:".length()).strip();
        if (!name.isEmpty()) {
          result.put(name, i);
        }
      }
    }
    return result;
  }

  /**
   * Collects all dependsOn values with their line numbers (0-based).
   * Each entry is [dependsOnValue, lineNumber].
   */
  static List<Map.Entry<String, Integer>> collectDependsOn(String fullContent) {
    List<Map.Entry<String, Integer>> result = new ArrayList<>();
    String[] lines = fullContent.split("\n", -1);
    for (int i = 0; i < lines.length; i++) {
      String stripped = lines[i].stripTrailing().replace("\r", "");
      if (stripped.startsWith("dependsOn:")) {
        String value = stripped.substring("dependsOn:".length()).strip();
        if (!value.isEmpty()) {
          // Support comma-separated dependsOn values
          for (String dep : value.split(",")) {
            String trimmed = dep.strip();
            if (!trimmed.isEmpty()) {
              result.add(Map.entry(trimmed, i));
            }
          }
        }
      }
    }
    return result;
  }

  /**
   * Computes diagnostics for FormulaInfo metadata: warns when dependsOn references
   * a calculatorName that does not exist within the same document.
   */
  private List<Diagnostic> computeFormulaInfoDiagnostics(String uri, String fullContent) {
    List<Diagnostic> diags = new ArrayList<>();
    if (fullContent == null) return diags;

    Map<String, Integer> calcNames = collectCalculatorNames(fullContent);
    List<Map.Entry<String, Integer>> deps = collectDependsOn(fullContent);

    for (Map.Entry<String, Integer> dep : deps) {
      String depName = dep.getKey();
      int lineNum = dep.getValue();
      if (!calcNames.containsKey(depName)) {
        String lineContent = lineText(fullContent, lineNum);
        // Find the column of the depName within the line
        int col = lineContent.indexOf(depName);
        if (col < 0) col = 0;

        Position start = new Position(lineNum, col);
        Position end = new Position(lineNum, col + depName.length());
        Diagnostic d = new Diagnostic();
        d.setRange(new Range(start, end));
        d.setSeverity(DiagnosticSeverity.Warning);
        d.setSource("formulainfo");
        d.setCode(Either.forLeft("FI001"));
        d.setMessage(catalog().errorCode("FI001").template("DEFAULT", Map.of("value", depName)));
        d.setData(diagnosticData(
            "FI001", "metadata", start,
            Map.of("field", "dependsOn", "value", depName,
                "availableCalculatorNames", List.copyOf(calcNames.keySet()))));
        diags.add(d);
      }
    }

    String[] lines = fullContent.split("\n", -1);
    for (int i = 0; i < lines.length; i++) {
      String line = lines[i].replace("\r", "");
      String stripped = line.stripLeading();
      String field = stripped.startsWith("executionBackend:")
          ? "executionBackend" : stripped.startsWith("backend:") ? "backend" : null;
      if (field == null) continue;
      String value = stripped.substring(stripped.indexOf(':') + 1).strip();
      if (value.isEmpty() || ExecutionBackend.parse(value).isPresent()) continue;

      int column = Math.max(0, line.indexOf(value));
      Position start = new Position(i, column);
      Diagnostic diagnostic = new Diagnostic();
      diagnostic.setRange(new Range(start, new Position(i, column + value.length())));
      diagnostic.setSeverity(DiagnosticSeverity.Error);
      diagnostic.setSource("formulainfo");
      diagnostic.setCode(Either.forLeft("FI002"));
      diagnostic.setMessage(catalog().errorCode("FI002").template("DEFAULT", Map.of(
          "value", value, "allowed", String.join(", ", EXECUTION_BACKEND_VALUES))));
      diagnostic.setData(diagnosticData(
          "FI002", "metadata", start,
          Map.of("field", field, "value", value, "allowedValues", EXECUTION_BACKEND_VALUES)));
      diags.add(diagnostic);
    }
    return diags;
  }

  private static Map<String, Object> diagnosticData(
      String code, String kind, Position position, Map<String, ?> details) {
    Map<String, Object> data = new LinkedHashMap<>();
    data.put("schemaVersion", 1);
    data.put("code", code);
    data.put("kind", kind);
    data.put("line", position.getLine());
    data.put("character", position.getCharacter());
    if (details != null) data.putAll(details);
    return data;
  }

  // =========================================================================
  // Inner types
  // =========================================================================

  /**
   * Extended per-document state stored by this server.
   *
   * @param content   raw document text
   * @param parseResult basic parse outcome from the generated parser
   * @param ast       typed P4 AST root (null when parse failed or was partial)
   * @param failures  typed failure diagnostics (sealed: Absent or Present)
   */
  record ExtDocumentState(
      String content,
      ParseResult parseResult,
      TinyExpressionP4AST ast,
      ParseFailureDiagnostics failures,
      List<SemanticIssue> semanticIssues,
      List<ScopeStore.SymbolInfo> declarations,
      List<ScopeStore.ReferenceInfo> references,
      int lineOffset,
      String fullContent) {}

  private record SemanticIssue(String code, String message, int offset, int length) {}

  /**
   * Extended TextDocumentService that replaces the generated no-op implementations
   * of semantic tokens, completion, and hover.
   */
  class ExtTextDocumentService implements TextDocumentService {

    private final TinyExpressionP4LanguageServerExt server;

    ExtTextDocumentService(TinyExpressionP4LanguageServerExt server) {
      this.server = server;
    }

    // ── lifecycle ──

    @Override
    public void didOpen(DidOpenTextDocumentParams params) {
      synchronized (server) {
        if (server.embeddedDiagnostics != null) {
          String uri = params.getTextDocument().getUri();
          int version = params.getTextDocument().getVersion();
          if (server.embeddedVersions.containsKey(uri) && version <= server.embeddedVersions.get(uri)) return;
          server.embeddedVersions.put(uri, version);
        }
        if (server.aotDiagnostics != null) {
          server.aotDiagnostics.changed(params.getTextDocument().getUri(),
              params.getTextDocument().getVersion(), params.getTextDocument().getText());
        }
        server.parseDocument(params.getTextDocument().getUri(), params.getTextDocument().getText());
        if (server.aotDiagnostics != null) server.aotDiagnostics.saved(params.getTextDocument().getUri());
      }
    }

    @Override
    public void didChange(DidChangeTextDocumentParams params) {
      synchronized (server) {
        if (server.aotDiagnostics != null && !params.getContentChanges().isEmpty()) {
          // Cancels a running build and drops the result of the previous text before anything
          // is published for the new one.
          Integer version = params.getTextDocument().getVersion();
          server.aotDiagnostics.changed(params.getTextDocument().getUri(), version == null ? 0 : version,
              params.getContentChanges().get(params.getContentChanges().size() - 1).getText());
        }
        if (server.embeddedDiagnostics != null) {
          String uri = params.getTextDocument().getUri();
          Integer version = params.getTextDocument().getVersion();
          if (!server.embeddedVersions.containsKey(uri) || version == null || version <= server.embeddedVersions.get(uri)
              || params.getContentChanges().isEmpty() || params.getContentChanges().stream().anyMatch(change -> change.getRange() != null)) return;
          server.embeddedVersions.put(uri, version);
          server.parseDocument(uri, params.getContentChanges().get(params.getContentChanges().size() - 1).getText());
          return;
        }
        server.parseDocument(params.getTextDocument().getUri(), params.getContentChanges().get(0).getText());
      }
    }

    @Override
    public void didClose(DidCloseTextDocumentParams params) {
      synchronized (server) {
        String closedUri = params.getTextDocument().getUri();
        server.extDocuments.remove(closedUri);
        server.incrementalCaches.remove(closedUri);
        server.publishedParserDiagnostics.remove(closedUri);
        if (server.aotDiagnostics != null) server.aotDiagnostics.closedDocument(closedUri);
        if (server.embeddedDiagnostics != null) {
          server.embeddedVersions.remove(closedUri);
          if (server.extClient != null) server.extClient.publishDiagnostics(new PublishDiagnosticsParams(closedUri, List.of()));
        }
      }
    }

    @Override
    public void didSave(DidSaveTextDocumentParams params) {
      synchronized (server) {
        if (server.aotDiagnostics != null) server.aotDiagnostics.saved(params.getTextDocument().getUri());
        if (server.embeddedDiagnostics != null) {
          String uri = params.getTextDocument().getUri();
          var state = server.extDocuments.get(uri);
          if (state != null) server.parseDocument(uri, state.fullContent());
        }
      }
    }

    // ── completion (enhanced with method/variable autocomplete + metadata) ──

    @Override
    public CompletableFuture<Either<List<CompletionItem>, CompletionList>> completion(
        CompletionParams params) {

      synchronized (server) {
        String queryUri = params.getTextDocument().getUri();
        var queryState = server.extDocuments.get(queryUri);
        if (server.embeddedDiagnostics != null && queryState != null) {
          try {
            var embedded = server.embeddedDiagnostics.complete(queryUri,
                server.embeddedVersions.getOrDefault(queryUri, 0), queryState.fullContent(), params.getPosition());
            if (embedded.isPresent()) return CompletableFuture.completedFuture(Either.forLeft(embedded.get()));
          } catch (RuntimeException failure) {
            if (server.extClient != null) server.extClient.logMessage(new org.eclipse.lsp4j.MessageParams(org.eclipse.lsp4j.MessageType.Warning,
                "Embedded completion unavailable: " + failure.getMessage()));
            return CompletableFuture.completedFuture(Either.forLeft(List.of()));
          }
        }
      }
      List<CompletionItem> items = new ArrayList<>();
      String uri = params.getTextDocument().getUri();
      ExtDocumentState state = server.extDocuments.get(uri);

      // ── FormulaInfo metadata completion ──
      if (state != null && state.fullContent() != null) {
        int cursorLine = params.getPosition().getLine();
        if (isMetadataLine(state.fullContent(), cursorLine)) {
          String line = lineText(state.fullContent(), cursorLine);
          return CompletableFuture.completedFuture(
              Either.forLeft(metadataCompletion(line, state.fullContent())));
        }
      }

      // Extract word prefix at cursor position for filtering
      String prefix = "";
      if (state != null) {
        prefix = wordAt(state.content(), params.getPosition(), state.lineOffset());
      }

      // 1. Keywords with prefix filtering
      CatalogProvider catalog = server.catalog();
      for (CatalogProvider.Keyword keyword : catalog.keywords().values()) {
        String kw = keyword.name();
        if (kw.startsWith(prefix)) {
          CompletionItem item = new CompletionItem(kw);
          item.setKind(CompletionItemKind.Keyword);
          setDocumentation(item, keyword.description().text());
          items.add(item);
        }
      }

      // 1a. Closed grammar values (currently DayOfWeek).
      for (CatalogProvider.NamedValue namedValue : catalog.values()) {
        String value = namedValue.name();
        if (value.startsWith(prefix)) {
          CompletionItem item = new CompletionItem(value);
          item.setKind(CompletionItemKind.EnumMember);
          setDocumentation(item, namedValue.description().text());
          items.add(item);
        }
      }

      // 1b. Function snippets — paren-balanced completions (issue #11 §3)
      for (CatalogProvider.FunctionDoc f : catalog.functions().values()) {
        String fn = f.name();
        if (!"function".equals(f.kind()) || f.snippet() == null) continue;
        if (fn.startsWith(prefix)) {
          CompletionItem item = new CompletionItem(fn);
          item.setKind(CompletionItemKind.Function);
          item.setInsertText(f.snippet());
          item.setInsertTextFormat(InsertTextFormat.Snippet);
          item.setDetail(f.signature());
          setDocumentation(item, server.functionHover(fn));
          items.add(item);
        }
      }

      // 1c. Block / declaration keyword snippets (issue #11 §3)
      for (CatalogProvider.Keyword keyword : catalog.keywords().values()) {
        String kw = keyword.name();
        if (keyword.snippet() == null) continue;
        if (kw.startsWith(prefix)) {
          CompletionItem item = new CompletionItem(kw);
          item.setKind(CompletionItemKind.Snippet);
          item.setInsertText(keyword.snippet());
          item.setInsertTextFormat(InsertTextFormat.Snippet);
          setDocumentation(item, keyword.description().text());
          items.add(item);
        }
      }

      // 2. Methods and variables from ScopeStore
      if (state != null) {
        Set<String> seen = new LinkedHashSet<>();

        // Add declared symbols (methods and variables)
        for (ScopeStore.SymbolInfo decl : state.declarations()) {
          String symbolName = decl.name();
          String completionLabel = symbolName.startsWith("$") ? symbolName : symbolName;

          if (completionLabel.startsWith(prefix) && seen.add(completionLabel)) {
            CompletionItem item = new CompletionItem(completionLabel);

            // Infer kind and type hint from symbol name
            if (symbolName.startsWith("$")) {
              item.setKind(CompletionItemKind.Variable);
              item.setDetail(inferVariableType(symbolName));
            } else {
              item.setKind(CompletionItemKind.Method);
              item.setDetail(inferMethodReturnType(symbolName));
            }

            items.add(item);
          }
        }

        // 3. Catalog variable completion via richCatalogCompletion (preserves
        // context / sourcePath / sortText / documentation per issue #11 §3).
        String dollarPrefix = prefix.startsWith("$") ? prefix.substring(1) : "";
        if (prefix.isEmpty() || prefix.startsWith("$")) {
          for (CompletionItem ci : server.richCatalogCompletion(dollarPrefix)) {
            String label = "$" + ci.getLabel();
            if (seen.add(label)) {
              CompletionItem item = new CompletionItem(label);
              item.setKind(ci.getKind() != null ? ci.getKind() : CompletionItemKind.Variable);
              if (ci.getDetail() != null) item.setDetail(ci.getDetail());
              if (ci.getDocumentation() != null) item.setDocumentation(ci.getDocumentation());
              if (ci.getSortText() != null) item.setSortText(ci.getSortText());
              if (ci.getInsertText() != null) {
                String insert = ci.getInsertText();
                item.setInsertText(insert.startsWith("$") ? insert : "$" + insert);
              }
              if (ci.getInsertTextFormat() != null) item.setInsertTextFormat(ci.getInsertTextFormat());
              items.add(item);
            }
          }
        }

        // 4. Variable references from document text (fallback for undeclared variables)
        Matcher m = VARIABLE_PATTERN.matcher(state.content());
        while (m.find()) {
          String varName = "$" + m.group(1);
          if (varName.startsWith(prefix) && seen.add(varName)) {
            CompletionItem item = new CompletionItem(varName);
            item.setKind(CompletionItemKind.Variable);
            item.setDetail("inferred");
            items.add(item);
          }
        }
      }

      return CompletableFuture.completedFuture(Either.forLeft(items));
    }

    private static void setDocumentation(CompletionItem item, String markdown) {
      if (markdown == null || markdown.isBlank()) return;
      MarkupContent mc = new MarkupContent();
      mc.setKind("markdown");
      mc.setValue(markdown);
      item.setDocumentation(mc);
    }

    /** Get inferred type hint for variable. */
    private String inferVariableType(String varName) {
      if (varName.contains("count") || varName.contains("number") || varName.contains("age")) {
        return "number";
      }
      if (varName.contains("name") || varName.contains("text") || varName.contains("str")) {
        return "string";
      }
      if (varName.contains("enabled") || varName.contains("flag") || varName.contains("is")) {
        return "boolean";
      }
      return "unknown";
    }

    /**
     * Provides metadata field name and value completion for FormulaInfo documents.
     * When the line contains a colon, suggests values for the field;
     * otherwise suggests field names.
     */
    private List<CompletionItem> metadataCompletion(String line, String fullContent) {
      List<CompletionItem> items = new ArrayList<>();
      String trimmed = line.stripLeading();

      // If line already has "fieldName:" — offer value completion
      if (trimmed.contains(":")) {
        String fieldName = trimmed.substring(0, trimmed.indexOf(':')).strip();
        String valuePrefix = trimmed.substring(trimmed.indexOf(':') + 1).strip();

        List<String> values = switch (fieldName) {
          case "resultType", "numberType" -> RESULT_TYPE_VALUES;
          case "executionBackend", "backend" -> EXECUTION_BACKEND_VALUES;
          case "dependsOn" -> {
            // Suggest existing calculatorName values
            Map<String, Integer> calcNames = collectCalculatorNames(fullContent);
            yield new ArrayList<>(calcNames.keySet());
          }
          default -> List.of();
        };

        for (String v : values) {
          if (v.startsWith(valuePrefix) || valuePrefix.isEmpty()) {
            CompletionItem item = new CompletionItem(v);
            item.setKind(CompletionItemKind.Value);
            item.setDetail(fieldName + " value");
            items.add(item);
          }
        }
        return items;
      }

      // No colon yet — offer field name completion
      for (String field : METADATA_FIELD_NAMES) {
        if (field.startsWith(trimmed) || trimmed.isEmpty()) {
          CompletionItem item = new CompletionItem(field + ":");
          item.setKind(CompletionItemKind.Property);
          item.setDetail("FormulaInfo field");
          item.setInsertText(field + ":");
          items.add(item);
        }
      }
      return items;
    }

    // ── hover (enhanced with symbol information) ──

    @Override
    public CompletableFuture<Hover> hover(HoverParams params) {
      String uri = params.getTextDocument().getUri();
      ExtDocumentState state = server.extDocuments.get(uri);
      if (state == null) {
        return CompletableFuture.completedFuture(null);
      }

      // Extract word at cursor position
      String word = wordAt(state.content(), params.getPosition(), state.lineOffset());

      String markdownText;

      // Try to find symbol information: catalog first, then declarations, then parse status
      if (!word.isEmpty()) {
        // 1. Catalog hover for $variable names
        if (word.startsWith("$")) {
          String varName = word.substring(1);
          String catalogDescription = server.catalogHover(varName);
          if (catalogDescription != null) {
            markdownText = "**" + word + "**\n\n" + catalogDescription + "\n\n*catalog variable*";
          } else {
            // 2. ScopeStore declared symbol hover
            String lookupName = varName;
            var declOpt = state.declarations().stream()
                .filter(d -> d.name().equals(lookupName))
                .findFirst();
            if (declOpt.isPresent()) {
              markdownText = buildSymbolHover(word, state);
            } else {
              markdownText = buildParseStatusHover(state.ast(), state.failures(), state.semanticIssues());
            }
          }
        } else {
          // Non-variable word: check declarations
          var declOpt = state.declarations().stream()
              .filter(d -> d.name().equals(word))
              .findFirst();
          String functionDoc = server.functionHover(word);
          String keywordDoc = functionDoc == null ? server.keywordHover(word) : null;
          if (declOpt.isPresent()) {
            markdownText = buildSymbolHover(word, state);
          } else if (functionDoc != null) {
            markdownText = functionDoc + "\n\n*catalog function*";
          } else if (keywordDoc != null) {
            // Keyword documentation plus the document status the hover always showed.
            markdownText = keywordDoc + "\n\n---\n\n"
                + buildParseStatusHover(state.ast(), state.failures(), state.semanticIssues());
          } else {
            markdownText = buildParseStatusHover(state.ast(), state.failures(), state.semanticIssues());
          }
        }
      } else {
        // No word at cursor, show parse status
        markdownText = buildParseStatusHover(state.ast(), state.failures(), state.semanticIssues());
      }

      MarkupContent content = new MarkupContent();
      content.setKind("markdown");
      content.setValue(markdownText);
      return CompletableFuture.completedFuture(new Hover(content));
    }

    /** Build hover content for symbol information. */
    private String buildSymbolHover(String symbolName) {
      return buildSymbolHover(symbolName, null);
    }

    /**
     * Build hover content for symbol information. When {@code state} is
     * provided and the symbol is a $variable declared in this document with a
     * {@code set <expr>} clause, the set-expression text is appended as the
     * hover's "computed/source value" — issue #11 §3 「ホバー上の計算値表示」
     * の最小実装。リテラル set 値はそのまま読めるので「計算値」として機能し、
     * 複雑な式は source 表示として有用。
     */
    private String buildSymbolHover(String symbolName, ExtDocumentState state) {
      String typeInfo;
      String prefix = "**" + symbolName + "**";

      if (symbolName.startsWith("$")) {
        String varType = inferVariableType(symbolName);
        typeInfo = prefix + ": `" + varType + "`";
      } else {
        String returnType = inferMethodReturnType(symbolName);
        typeInfo = prefix + "() → `" + returnType + "`";
      }

      String setValue = (state != null && symbolName.startsWith("$"))
          ? extractSetValue(state.content(), symbolName.substring(1))
          : null;

      String setLine = setValue == null
          ? ""
          : "\n\nSet: `" + setValue + "`";

      return typeInfo + setLine + "\n\n*TinyExpression P4 symbol*";
    }

    /**
     * Extract the {@code set} expression text for a variable declaration of
     * the form {@code var|variable $name [as TYPE] set [if not exists] EXPR
     * description='...';}. Returns the trimmed EXPR text, or {@code null} if
     * the declaration is missing or has no setter.
     */
    static String extractSetValue(String content, String varName) {
      if (content == null || varName == null) return null;
      // Locate "var|variable $varName" then look for "set <EXPR>" up to "description" or ";".
      Pattern declPat = Pattern.compile(
          "\\b(?:var|variable)\\s+\\$" + Pattern.quote(varName)
              + "\\b[^;]*?\\bset\\b\\s*(?:if\\s+not\\s+exists\\s+)?(.+?)(?=\\s+description\\b|\\s*;)",
          Pattern.DOTALL);
      Matcher m = declPat.matcher(content);
      if (m.find()) {
        return m.group(1).strip();
      }
      return null;
    }

    /** Build hover content for parse status. */
    private String buildParseStatusHover(
        TinyExpressionP4AST ast,
        ParseFailureDiagnostics failures,
        List<SemanticIssue> semanticIssues) {
      String astRootSuffix = ast == null
          ? ""
          : "\n\nAST root: `" + ast.getClass().getSimpleName() + "`";
      if (semanticIssues != null && !semanticIssues.isEmpty()) {
        SemanticIssue issue = semanticIssues.get(0);
        return "**TinyExpression P4**" + astRootSuffix
            + "\n\nSemantic issue: `" + issue.code() + "`\n\n" + issue.message();
      }
      return switch (failures) {
        case ParseFailureDiagnostics.Absent a -> {
          yield "**TinyExpression P4**" + astRootSuffix + "\n\nDocument is valid P4.";
        }
        case ParseFailureDiagnostics.Present p -> {
          String hints = p.expectedHints().isEmpty()
              ? ""
              : "\n\n**Expected**: " + String.join(", ", p.expectedHints());
          yield "**TinyExpression P4**" + astRootSuffix
              + "\n\nParse error at offset " + p.failureOffset() + hints;
        }
      };
    }

    // ── code actions (quick fixes) ──

    @Override
    public CompletableFuture<List<Either<Command, CodeAction>>> codeAction(
        CodeActionParams params) {

      String uri = params.getTextDocument().getUri();
      ExtDocumentState state = server.extDocuments.get(uri);
      List<Either<Command, CodeAction>> actions = new ArrayList<>();

      if (state == null) {
        return CompletableFuture.completedFuture(actions);
      }

      // ── Diagnostic-based quick fixes ──
      CodeActionContext ctx = params.getContext();
      List<Diagnostic> diagnostics = ctx.getDiagnostics();
      if (diagnostics != null && !diagnostics.isEmpty()) {
        for (Diagnostic diag : diagnostics) {
          String code = diag.getCode() instanceof Either<?,?> e
              ? (e.isLeft() ? String.valueOf(e.getLeft()) : String.valueOf(e.getRight()))
              : "";

          if ("TE001".equals(code)) {
            // TE001: parse error — suggest rewriting with P4 syntax
            actions.addAll(buildTE001QuickFixes(uri, state.content(), diag, state.lineOffset()));
          } else if ("TE004".equals(code)) {
            actions.add(Either.forRight(buildInsertQuickFix(
                "Insert ')' to close paren", uri, diag, ")")));
          } else if ("TE005".equals(code)) {
            actions.add(Either.forRight(buildInsertQuickFix(
                "Insert '}' to close brace", uri, diag, "}")));
          } else if ("TE006".equals(code)) {
            actions.add(Either.forRight(buildInsertQuickFix(
                "Insert ';' at statement end", uri, diag, ";")));
          } else if ("TE002".equals(code)) {
            actions.add(Either.forRight(buildInsertQuickFix(
                "Prefix '$' to make a variable reference", uri, diag, "$")));
          }
        }
      }

      // ── Refactor: if ↔ ternary conversion ──
      actions.addAll(buildIfTernaryRefactoring(uri, state, params.getRange()));

      return CompletableFuture.completedFuture(actions);
    }

    /**
     * Generic quick-fix builder: insert {@code insertText} at the diagnostic
     * start position. issue #11 §3 "クイックフィックス群が薄い" を埋める。
     */
    private CodeAction buildInsertQuickFix(
        String title, String uri, Diagnostic diag, String insertText) {
      CodeAction ca = new CodeAction(title);
      ca.setKind(CodeActionKind.QuickFix);
      ca.setDiagnostics(List.of(diag));
      Position pos = diag.getRange().getStart();
      ca.setEdit(buildEdit(uri, new Range(pos, pos), insertText));
      return ca;
    }

    private List<Either<Command, CodeAction>> buildTE001QuickFixes(
        String uri, String content, Diagnostic diag, int lineOffset) {

      List<Either<Command, CodeAction>> result = new ArrayList<>();
      int offset = positionToOffsetWithOffset(content, diag.getRange().getStart(), lineOffset);
      if (offset < 0 || offset >= content.length()) {
        return result;
      }
      String remaining = content.substring(offset).stripLeading();

      // Quick fix: "if ... else ..." → "if (...) { ... } else { ... }"
      if (remaining.startsWith("if ")) {
        CodeAction ca = new CodeAction("Rewrite 'if' to P4 syntax: if (cond) { then } else { else }");
        ca.setKind(CodeActionKind.QuickFix);
        ca.setDiagnostics(List.of(diag));

        // Build a template replacement for the whole line
        Range lineRange = wholeLinesRangeWithOffset(content, diag.getRange(), lineOffset);
        String oldLine = content.substring(
            positionToOffsetWithOffset(content, lineRange.getStart(), lineOffset),
            positionToOffsetWithOffset(content, lineRange.getEnd(), lineOffset));
        String newLine = convertIfToP4Syntax(oldLine);
        if (newLine != null) {
          ca.setEdit(buildEdit(uri, lineRange, newLine));
          result.add(Either.forRight(ca));
        }
      }

      // Quick fix: "funcName(...)" without 'call' → "call funcName(...)"
      java.util.regex.Matcher m = java.util.regex.Pattern
          .compile("^([a-zA-Z_][a-zA-Z0-9_]*)\\s*\\(")
          .matcher(remaining);
      if (m.find()) {
        String funcName = m.group(1);
        if (!KEYWORD_SET.contains(funcName)) {
          CodeAction ca = new CodeAction("Add 'call' keyword: call " + funcName + "(...)");
          ca.setKind(CodeActionKind.QuickFix);
          ca.setDiagnostics(List.of(diag));
          Position insertPos = diag.getRange().getStart();
          ca.setEdit(buildEdit(uri, new Range(insertPos, insertPos), "call "));
          result.add(Either.forRight(ca));
        }
      }

      // Generic: show P4 syntax reference as hint via a no-op command
      CodeAction hint = new CodeAction(
          "P4 syntax: use 'call func()', 'if(cond){then}else{else}', 'match{cond->val,...,default->val}'");
      hint.setKind(CodeActionKind.Empty);
      hint.setDiagnostics(List.of(diag));
      result.add(Either.forRight(hint));

      return result;
    }

    // ── if ↔ ternary bidirectional refactoring ──

    private static final Pattern IF_EXPR_PATTERN = Pattern.compile(
        "if\\s*\\((.+?)\\)\\s*\\{(.+?)\\}\\s*else\\s*\\{(.+?)\\}");

    private static final Pattern TERNARY_PATTERN = Pattern.compile(
        "\\(([^?]+?)\\?([^:]+?):([^)]+?)\\)");

    private List<Either<Command, CodeAction>> buildIfTernaryRefactoring(
        String uri, ExtDocumentState state, Range cursorRange) {

      List<Either<Command, CodeAction>> result = new ArrayList<>();
      String content = state.content();
      int lineOffset = state.lineOffset();
      if (content == null) return result;

      // Determine the line the cursor is on
      int cursorLine = cursorRange.getStart().getLine() - lineOffset;
      String[] lines = content.split("\n", -1);
      if (cursorLine < 0 || cursorLine >= lines.length) return result;
      String line = lines[cursorLine];

      // Try if-expression → ternary
      Matcher ifMatcher = IF_EXPR_PATTERN.matcher(line);
      if (ifMatcher.find()) {
        String condition = ifMatcher.group(1).strip();
        String thenExpr  = ifMatcher.group(2).strip();
        String elseExpr  = ifMatcher.group(3).strip();
        String ternary   = "(" + condition + " ? " + thenExpr + " : " + elseExpr + ")";

        int matchStart = ifMatcher.start();
        int matchEnd   = ifMatcher.end();
        Range replaceRange = new Range(
            new Position(cursorLine + lineOffset, matchStart),
            new Position(cursorLine + lineOffset, matchEnd));

        CodeAction ca = new CodeAction("Convert to ternary (condition ? then : else)");
        ca.setKind(CodeActionKind.RefactorRewrite);
        ca.setEdit(buildEdit(uri, replaceRange, ternary));
        result.add(Either.forRight(ca));
      }

      // Try ternary → if-expression
      Matcher ternaryMatcher = TERNARY_PATTERN.matcher(line);
      if (ternaryMatcher.find()) {
        String condition = ternaryMatcher.group(1).strip();
        String thenExpr  = ternaryMatcher.group(2).strip();
        String elseExpr  = ternaryMatcher.group(3).strip();
        String ifExpr    = "if(" + condition + "){ " + thenExpr + " }else{ " + elseExpr + " }";

        int matchStart = ternaryMatcher.start();
        int matchEnd   = ternaryMatcher.end();
        Range replaceRange = new Range(
            new Position(cursorLine + lineOffset, matchStart),
            new Position(cursorLine + lineOffset, matchEnd));

        CodeAction ca = new CodeAction("Convert to if-else");
        ca.setKind(CodeActionKind.RefactorRewrite);
        ca.setEdit(buildEdit(uri, replaceRange, ifExpr));
        result.add(Either.forRight(ca));
      }

      return result;
    }

    private static int positionToOffsetWithOffset(String content, Position pos, int lineOffset) {
      int targetLine = pos.getLine() - lineOffset;
      if (targetLine < 0) return 0;
      int line = 0, offset = 0;
      while (offset < content.length() && line < targetLine) {
        if (content.charAt(offset++) == '\n') line++;
      }
      return Math.min(offset + pos.getCharacter(), content.length());
    }

    private Range wholeLinesRangeWithOffset(String content, Range diag, int lineOffset) {
      Position start = new Position(diag.getStart().getLine(), 0);
      int endLine = diag.getEnd().getLine();
      int endOffset = positionToOffsetWithOffset(content, new Position(endLine, 0), lineOffset);
      // extend to end of the last line
      while (endOffset < content.length() && content.charAt(endOffset) != '\n') endOffset++;
      if (endOffset < content.length()) endOffset++; // include newline
      Position end = offsetToPositionWithOffset(content, endOffset, lineOffset);
      return new Range(start, end);
    }

    /** Simple heuristic: "if a else b" → "if (a) { b_then } else { b_else }". */
    private static String convertIfToP4Syntax(String line) {
      // match "if <cond> else <value>" (basic single-line pattern)
      java.util.regex.Matcher m = java.util.regex.Pattern
          .compile("(?i)^(\\s*)if\\s+(.+?)\\s+else\\s+(.+?)\\s*$")
          .matcher(line);
      if (!m.matches()) return null;
      String indent = m.group(1);
      String cond   = m.group(2).trim();
      String els    = m.group(3).trim();
      return indent + "if (" + cond + ") { /* then */ } else { " + els + " }";
    }

    private static WorkspaceEdit buildEdit(String uri, Range range, String newText) {
      TextEdit edit = new TextEdit(range, newText);
      VersionedTextDocumentIdentifier docId = new VersionedTextDocumentIdentifier(uri, null);
      TextDocumentEdit docEdit = new TextDocumentEdit(docId, List.of(edit));
      WorkspaceEdit we = new WorkspaceEdit();
      we.setDocumentChanges(List.of(Either.forLeft(docEdit)));
      return we;
    }

    // ── go-to-definition (formula symbols + dependsOn) ──

    @Override
    public CompletableFuture<Either<List<? extends Location>, List<? extends LocationLink>>>
        definition(DefinitionParams params) {
      String uri = params.getTextDocument().getUri();
      ExtDocumentState state = server.extDocuments.get(uri);
      if (state == null) {
        return CompletableFuture.completedFuture(Either.forLeft(List.of()));
      }

      // ── dependsOn go-to-definition ──
      // If cursor is on a dependsOn: line in the metadata section, jump to the
      // calculatorName: line that matches the referenced name.
      if (state.fullContent() != null) {
        int cursorLine = params.getPosition().getLine();
        String line = lineText(state.fullContent(), cursorLine);
        if (line.stripLeading().startsWith("dependsOn:")) {
          String depValue = line.substring(line.indexOf(':') + 1).strip();
          // Handle comma-separated: find which token the cursor is on
          int col = params.getPosition().getCharacter();
          String targetName = findDependsOnTokenAtColumn(line, col);
          if (targetName == null || targetName.isEmpty()) {
            targetName = depValue; // fallback: use whole value
          }

          Map<String, Integer> calcNames = collectCalculatorNames(state.fullContent());
          Integer targetLine = calcNames.get(targetName);
          if (targetLine != null) {
            String targetLineText = lineText(state.fullContent(), targetLine);
            int nameCol = targetLineText.indexOf(targetName);
            if (nameCol < 0) nameCol = 0;
            Range targetRange = new Range(
                new Position(targetLine, nameCol),
                new Position(targetLine, nameCol + targetName.length()));
            LocationLink link = new LocationLink();
            link.setTargetUri(uri);
            link.setTargetRange(targetRange);
            link.setTargetSelectionRange(targetRange);
            return CompletableFuture.completedFuture(Either.forRight(List.of(link)));
          }
          return CompletableFuture.completedFuture(Either.forLeft(List.of()));
        }
      }

      // ── formula symbol go-to-definition ──
      if (state.declarations().isEmpty()) {
        return CompletableFuture.completedFuture(Either.forLeft(List.of()));
      }
      String word = wordAt(state.content(), params.getPosition(), state.lineOffset());
      if (word.isEmpty()) {
        return CompletableFuture.completedFuture(Either.forLeft(List.of()));
      }

      String lookupName = word.startsWith("$") ? word.substring(1) : word;
      List<LocationLink> links = new ArrayList<>();
      for (var decl : state.declarations()) {
        if (lookupName.equals(decl.name()) || word.equals(decl.name())) {
          Range range = offsetToRangeWithOffset(state.content(), decl.sourceOffset(), decl.name().length(), state.lineOffset());
          LocationLink link = new LocationLink();
          link.setTargetUri(uri);
          link.setTargetRange(range);
          link.setTargetSelectionRange(range);
          links.add(link);
        }
      }
      return CompletableFuture.completedFuture(Either.forRight(links));
    }

    /**
     * Given a dependsOn: line and cursor column, returns the comma-separated
     * token that the cursor is positioned within.
     */
    private String findDependsOnTokenAtColumn(String line, int col) {
      int colonIdx = line.indexOf(':');
      if (colonIdx < 0 || col <= colonIdx) return null;
      String valuePart = line.substring(colonIdx + 1);
      int relCol = col - (colonIdx + 1);
      // Split by comma and find which segment contains relCol
      int pos = 0;
      for (String segment : valuePart.split(",", -1)) {
        int segEnd = pos + segment.length();
        if (relCol >= pos && relCol <= segEnd) {
          return segment.strip();
        }
        pos = segEnd + 1; // +1 for comma
      }
      return valuePart.strip();
    }

    // ── find-references ──

    @Override
    public CompletableFuture<List<? extends Location>> references(ReferenceParams params) {
      String uri = params.getTextDocument().getUri();
      ExtDocumentState state = server.extDocuments.get(uri);
      if (state == null || state.references().isEmpty()) {
        return CompletableFuture.completedFuture(List.of());
      }
      String word = wordAt(state.content(), params.getPosition(), state.lineOffset());
      if (word.isEmpty()) {
        return CompletableFuture.completedFuture(List.of());
      }
      List<Location> locations = state.references().stream()
          .filter(r -> r.name().equals(word))
          .map(r -> {
            Range range = offsetToRangeWithOffset(state.content(), r.offset(), r.length(), state.lineOffset());
            return new Location(uri, range);
          })
          .collect(java.util.stream.Collectors.toList());
      return CompletableFuture.completedFuture(locations);
    }

    // ── linked editing range ──

    @Override
    public CompletableFuture<LinkedEditingRanges> linkedEditingRange(
        LinkedEditingRangeParams params) {
      String uri = params.getTextDocument().getUri();
      ExtDocumentState state = server.extDocuments.get(uri);
      if (state == null) {
        return CompletableFuture.completedFuture(new LinkedEditingRanges(Collections.emptyList()));
      }

      // Extract word at cursor position
      String word = wordAt(state.content(), params.getPosition(), state.lineOffset());
      if (word.isEmpty()) {
        return CompletableFuture.completedFuture(new LinkedEditingRanges(Collections.emptyList()));
      }

      // Collect ranges for both declarations and references
      String lookupName = word.startsWith("$") ? word.substring(1) : word;
      Set<Range> ranges = new LinkedHashSet<>();

      // Add declaration ranges
      for (var decl : state.declarations()) {
        if (lookupName.equals(decl.name()) || word.equals(decl.name())) {
          ranges.add(offsetToRangeWithOffset(state.content(), decl.sourceOffset(), decl.name().length(), state.lineOffset()));
        }
      }

      // Add reference ranges
      for (var ref : state.references()) {
        if (lookupName.equals(ref.name()) || word.equals(ref.name())) {
          ranges.add(offsetToRangeWithOffset(state.content(), ref.offset(), ref.length(), state.lineOffset()));
        }
      }

      return CompletableFuture.completedFuture(new LinkedEditingRanges(new ArrayList<>(ranges)));
    }

    // ── document symbol (outline) ──

    @Override
    public CompletableFuture<List<Either<SymbolInformation, DocumentSymbol>>> documentSymbol(
        DocumentSymbolParams params) {
      String uri = params.getTextDocument().getUri();
      ExtDocumentState state = server.extDocuments.get(uri);
      if (state == null || state.declarations().isEmpty()) {
        return CompletableFuture.completedFuture(List.of());
      }

      // Group symbols by category for hierarchical display
      Map<String, List<DocumentSymbol>> symbolsByCategory = new LinkedHashMap<>();
      symbolsByCategory.put("variables", new ArrayList<>());
      symbolsByCategory.put("methods", new ArrayList<>());

      String content = state.content();
      for (ScopeStore.SymbolInfo decl : state.declarations()) {
        // Get symbol kind based on declaration name patterns
        SymbolKind kind = inferSymbolKind(decl.name());

        // Calculate range from offset and estimated length
        Range range = offsetToRangeWithOffset(content, decl.sourceOffset(), decl.name().length(), state.lineOffset());

        // Extract child symbols (e.g., method parameters)
        List<DocumentSymbol> children = extractChildSymbols(decl.name(), decl.sourceOffset(), content, state.lineOffset());

        DocumentSymbol symbol = new DocumentSymbol(
            decl.name(),
            kind,
            range,
            range,
            null
        );
        if (!children.isEmpty()) {
          symbol.setChildren(children);
        }

        // Categorize by symbol type
        if (decl.name().matches("[a-z][a-zA-Z0-9]*")) {
          symbolsByCategory.get("methods").add(symbol);
        } else if (decl.name().startsWith("$") || Character.isLowerCase(decl.name().charAt(0))) {
          symbolsByCategory.get("variables").add(symbol);
        }
      }

      // Build hierarchical symbols with category groups
      List<Either<SymbolInformation, DocumentSymbol>> symbols = new ArrayList<>();
      for (Map.Entry<String, List<DocumentSymbol>> entry : symbolsByCategory.entrySet()) {
        List<DocumentSymbol> categoryItems = entry.getValue();
        if (!categoryItems.isEmpty()) {
          DocumentSymbol categorySymbol = new DocumentSymbol(
              entry.getKey(),
              SymbolKind.Namespace,
              new Range(new Position(0, 0), new Position(0, 0)),
              new Range(new Position(0, 0), new Position(0, 0))
          );
          categorySymbol.setChildren(categoryItems);
          symbols.add(Either.forRight(categorySymbol));
        }
      }

      return CompletableFuture.completedFuture(symbols);
    }

    /** Infer SymbolKind from declaration name pattern */
    private SymbolKind inferSymbolKind(String declName) {
      // Variables typically appear with certain patterns
      if (declName.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
        // Could be a method; in future, check AST
        return SymbolKind.Method;
      }
      return SymbolKind.Variable;
    }

    /** Extract child symbols (e.g., method parameters) from method definition */
    private List<DocumentSymbol> extractChildSymbols(String methodName, int offset, String content, int lineOffset) {
      // Simplified: attempt to find method parameters in parentheses
      // Future: walk AST to find MethodParameter nodes
      List<DocumentSymbol> children = new ArrayList<>();

      // Find opening parenthesis after method name
      int parenPos = offset + methodName.length();
      while (parenPos < content.length() && content.charAt(parenPos) != '(') {
        parenPos++;
      }

      if (parenPos >= content.length() || content.charAt(parenPos) != '(') {
        return children;
      }

      // Find closing parenthesis
      int closeParenPos = parenPos + 1;
      int depth = 1;
      while (closeParenPos < content.length() && depth > 0) {
        char c = content.charAt(closeParenPos);
        if (c == '(') depth++;
        else if (c == ')') depth--;
        closeParenPos++;
      }

      if (depth != 0) {
        return children;
      }

      // Extract parameters from inside parentheses
      String paramString = content.substring(parenPos + 1, closeParenPos - 1).trim();
      if (paramString.isEmpty()) {
        return children;
      }

      // Split by comma and create child symbols for each parameter
      String[] params = paramString.split(",");
      int paramOffset = parenPos + 1;
      for (String param : params) {
        param = param.trim();
        if (!param.isEmpty()) {
          // Simple extraction: take first word as parameter name
          String[] parts = param.split("\\s+");
          if (parts.length > 0) {
            String paramName = parts[0];
            Range range = offsetToRangeWithOffset(content, paramOffset, paramName.length(), lineOffset);

            DocumentSymbol child = new DocumentSymbol(
                paramName,
                SymbolKind.Variable,
                range,
                range,
                null
            );
            children.add(child);
          }
        }
        paramOffset += param.length() + 1; // +1 for comma
      }

      return children;
    }

    // ── rename (refactoring) ──

    @Override
    public CompletableFuture<WorkspaceEdit> rename(RenameParams params) {
      String uri = params.getTextDocument().getUri();
      ExtDocumentState state = server.extDocuments.get(uri);
      if (state == null) {
        return CompletableFuture.completedFuture(new WorkspaceEdit(Map.of()));
      }

      // Extract word at cursor position
      String word = wordAt(state.content(), params.getPosition(), state.lineOffset());
      if (word.isEmpty()) {
        return CompletableFuture.completedFuture(new WorkspaceEdit(Map.of()));
      }

      String newName = params.getNewName();
      if (newName.isEmpty() || !newName.matches("[a-zA-Z_][a-zA-Z0-9_$]*")) {
        return CompletableFuture.completedFuture(new WorkspaceEdit(Map.of()));
      }

      // Collect all occurrences (definition + references)
      List<Integer> offsets = new ArrayList<>();

      // Add definition offset if found
      state.declarations().stream()
          .filter(d -> d.name().equals(word))
          .map(ScopeStore.SymbolInfo::sourceOffset)
          .forEach(offsets::add);

      // Add all reference offsets
      state.references().stream()
          .filter(r -> r.name().equals(word))
          .map(ScopeStore.ReferenceInfo::offset)
          .forEach(offsets::add);

      if (offsets.isEmpty()) {
        return CompletableFuture.completedFuture(new WorkspaceEdit(Map.of()));
      }

      // Create TextEdit[] for all occurrences
      List<TextEdit> edits = offsets.stream()
          .map(offset -> {
            Range range = offsetToRangeWithOffset(state.content(), offset, word.length(), state.lineOffset());
            return new TextEdit(range, newName);
          })
          .collect(java.util.stream.Collectors.toList());

      // Return WorkspaceEdit with single document URI
      return CompletableFuture.completedFuture(
          new WorkspaceEdit(Map.of(uri, edits))
      );
    }

    // ── document highlight (same identifier highlighting) ──

    @Override
    public CompletableFuture<List<? extends DocumentHighlight>> documentHighlight(DocumentHighlightParams params) {
      String uri = params.getTextDocument().getUri();
      ExtDocumentState state = server.extDocuments.get(uri);
      if (state == null || state.references().isEmpty()) {
        return CompletableFuture.completedFuture(List.of());
      }

      String word = wordAt(state.content(), params.getPosition(), state.lineOffset());
      if (word.isEmpty()) {
        return CompletableFuture.completedFuture(List.of());
      }

      List<DocumentHighlight> highlights = state.references().stream()
          .filter(r -> r.name().equals(word))
          .map(r -> {
            Range range = offsetToRangeWithOffset(state.content(), r.offset(), r.length(), state.lineOffset());
            return new DocumentHighlight(
                range,
                DocumentHighlightKind.Text
            );
          })
          .collect(java.util.stream.Collectors.toList());

      return CompletableFuture.completedFuture(highlights);
    }

    // ── signature help (parameter hints) ──

    @Override
    public CompletableFuture<SignatureHelp> signatureHelp(SignatureHelpParams params) {
      String uri = params.getTextDocument().getUri();
      ExtDocumentState state = server.extDocuments.get(uri);
      if (state == null || state.declarations().isEmpty()) {
        return CompletableFuture.completedFuture(new SignatureHelp(List.of(), null, null));
      }

      // Adjust position for line offset
      String content = state.content();
      int offset = positionToOffsetWithOffset(content, params.getPosition(), state.lineOffset());
      if (offset < 0 || offset >= content.length()) {
        return CompletableFuture.completedFuture(new SignatureHelp(List.of(), null, null));
      }

      // Scan backward to find opening parenthesis
      int parenPos = offset;
      while (parenPos > 0 && content.charAt(parenPos) != '(') {
        parenPos--;
      }
      if (parenPos <= 0 || content.charAt(parenPos) != '(') {
        return CompletableFuture.completedFuture(new SignatureHelp(List.of(), null, null));
      }

      // Extract method name before parenthesis
      int nameEnd = parenPos;
      int nameStart = parenPos - 1;
      while (nameStart >= 0 && (Character.isLetterOrDigit(content.charAt(nameStart)) || content.charAt(nameStart) == '_')) {
        nameStart--;
      }
      nameStart++;

      if (nameStart >= nameEnd) {
        return CompletableFuture.completedFuture(new SignatureHelp(List.of(), null, null));
      }

      String methodName = content.substring(nameStart, nameEnd);

      // Find method in declarations
      var methodSig = state.declarations().stream()
          .filter(d -> d.name().equals(methodName))
          .findFirst();

      if (methodSig.isEmpty()) {
        return CompletableFuture.completedFuture(new SignatureHelp(List.of(), null, null));
      }

      // Extract parameter count and return type from method name pattern
      // In future: would traverse AST to extract actual MethodParameter nodes
      String returnType = inferReturnType(methodName);
      int paramCount = estimateParameterCount(content, parenPos);

      // Build simplified parameter info (counts parameters from call site)
      List<ParameterInformation> params_info = new ArrayList<>();
      for (int i = 0; i < paramCount; i++) {
        params_info.add(new ParameterInformation(
            "$param" + (i + 1),
            "Parameter " + (i + 1)
        ));
      }

      // Create signature with estimated parameters
      String signature = buildSignature(methodName, paramCount, returnType);
      SignatureInformation sig = new SignatureInformation(
          signature,
          "Method: " + methodName,
          params_info
      );

      // Calculate active parameter from cursor position
      int activeParam = countCommasBeforeCursor(content, offset, parenPos);

      return CompletableFuture.completedFuture(
          new SignatureHelp(List.of(sig), 0, activeParam)
      );
    }

    /** Infer return type from method name pattern (simplified heuristic) */
    private String inferReturnType(String methodName) {
      if (methodName.startsWith("is") || methodName.startsWith("check")) {
        return "boolean";
      }
      if (methodName.startsWith("count") || methodName.startsWith("get_number")) {
        return "number";
      }
      if (methodName.startsWith("get_string") || methodName.startsWith("format")) {
        return "string";
      }
      return "any";
    }

    /** Estimate parameter count by analyzing method call arguments */
    private int estimateParameterCount(String content, int openParenPos) {
      int closeParenPos = openParenPos + 1;
      int depth = 1;
      while (closeParenPos < content.length() && depth > 0) {
        char c = content.charAt(closeParenPos);
        if (c == '(') depth++;
        else if (c == ')') depth--;
        closeParenPos++;
      }

      if (depth == 0) {
        String args = content.substring(openParenPos + 1, closeParenPos - 1).trim();
        if (args.isEmpty()) return 0;
        // Simple heuristic: count commas + 1
        return 1 + (int) args.chars().filter(c -> c == ',').count();
      }
      return 0;
    }

    /** Count commas before cursor to determine active parameter */
    private int countCommasBeforeCursor(String content, int cursorOffset, int openParenPos) {
      int commaCount = 0;
      for (int i = openParenPos + 1; i < cursorOffset && i < content.length(); i++) {
        if (content.charAt(i) == ',') commaCount++;
      }
      return commaCount;
    }

    /** Build signature string from method name, param count, and return type */
    private String buildSignature(String methodName, int paramCount, String returnType) {
      StringBuilder sb = new StringBuilder(methodName).append("(");
      for (int i = 0; i < paramCount; i++) {
        if (i > 0) sb.append(", ");
        sb.append("$param").append(i + 1);
      }
      sb.append(") → ").append(returnType);
      return sb.toString();
    }

    // ── code lens (DAP-integrated evaluation display) ──

    @Override
    public CompletableFuture<List<? extends CodeLens>> codeLens(CodeLensParams params) {
      String uri = params.getTextDocument().getUri();
      ExtDocumentState state = server.extDocuments.get(uri);
      if (state == null) {
        return CompletableFuture.completedFuture(List.of());
      }

      // Create code lenses for assignment statements with evaluated results
      List<CodeLens> lenses = new ArrayList<>();
      String content = state.content();
      int count = 0;
      int maxLenses = 5; // Limit to avoid overwhelming UI

      for (int i = 0; i < content.length() - 1 && count < maxLenses; i++) {
        if (content.charAt(i) == '=' && i + 1 < content.length() && content.charAt(i + 1) != '=') {
          // Extract the RHS expression (from '=' to next statement boundary)
          String rhsExpression = extractRhsExpression(content, i + 1);
          if (!rhsExpression.isEmpty()) {
            // Evaluate the expression (try to parse and get type/hint)
            String evaluationResult = evaluateExpressionHint(rhsExpression);

            Range range = offsetToRangeWithOffset(content, i, 1, state.lineOffset());

            // Create code lens with evaluation result in title
            String lensTitle = "= " + evaluationResult;
            Command cmd = new Command(
                lensTitle,
                "tinyExpressionP4Lsp.evaluateExpression",
                List.of(uri, i)
            );

            CodeLens lens = new CodeLens(range);
            lens.setCommand(cmd);
            lenses.add(lens);
            count++;
          }
        }
      }

      return CompletableFuture.completedFuture(lenses);
    }

    /** Extract RHS expression from '=' operator position. */
    private String extractRhsExpression(String content, int afterEqualPos) {
      // Find the end of the expression (next semicolon or end of line)
      int start = afterEqualPos;
      while (start < content.length() && Character.isWhitespace(content.charAt(start))) {
        start++;
      }
      if (start >= content.length()) return "";

      int end = start;
      int depth = 0;
      while (end < content.length()) {
        char c = content.charAt(end);
        if (c == '(' || c == '[') depth++;
        else if (c == ')' || c == ']') depth--;
        else if ((c == ';' || c == '\n') && depth == 0) break;
        end++;
      }

      return content.substring(start, end).trim();
    }

    // ── inline hints (variable type hints) ──

    @Override
    public CompletableFuture<List<InlayHint>> inlayHint(InlayHintParams params) {
      String uri = params.getTextDocument().getUri();
      ExtDocumentState state = server.extDocuments.get(uri);
      if (state == null) {
        return CompletableFuture.completedFuture(List.of());
      }

      // Find variable assignments and create type hints
      List<InlayHint> hints = new ArrayList<>();
      String content = state.content();
      String lowerContent = content.toLowerCase();

      // Pattern: "var" or "variable" keyword followed by identifier and assignment
      int searchPos = 0;
      while ((searchPos = lowerContent.indexOf("var", searchPos)) != -1) {
        // Check if this is a variable declaration (preceded by non-alphanumeric)
        if (searchPos == 0 || !Character.isLetterOrDigit(lowerContent.charAt(searchPos - 1))) {
          int varEnd = searchPos + 3;

          // Skip to identifier
          while (varEnd < content.length() && Character.isWhitespace(content.charAt(varEnd))) {
            varEnd++;
          }

          // Skip identifier (until '=' or whitespace)
          int idEnd = varEnd;
          while (idEnd < content.length() && Character.isLetterOrDigit(content.charAt(idEnd))) {
            idEnd++;
          }

          if (idEnd > varEnd) {
            String varName = content.substring(varEnd, idEnd).trim();

            // Look for '=' after identifier
            int eqPos = idEnd;
            while (eqPos < content.length() && content.charAt(eqPos) != '=') {
              if (content.charAt(eqPos) == ';' || content.charAt(eqPos) == '\n') break;
              eqPos++;
            }

            if (eqPos < content.length() && content.charAt(eqPos) == '=') {
              // Extract RHS expression
              String rhsExpr = extractRhsExpression(content, eqPos + 1);
              if (!rhsExpr.isEmpty()) {
                // Infer type
                String typeHint = evaluateExpressionHint(rhsExpr);

                // Create InlayHint after variable name
                Position hintPos = offsetToPositionWithOffset(content, idEnd, state.lineOffset());

                InlayHint hint = new InlayHint(
                    hintPos,
                    Either.forLeft(" : " + typeHint)
                );
                hint.setKind(InlayHintKind.Type);
                hints.add(hint);

                // Limit to 20 hints per document
                if (hints.size() >= 20) break;
              }
            }
          }
        }
        searchPos++;
      }

      return CompletableFuture.completedFuture(hints);
    }

    // ── folding range (code block folding) ──

    @Override
    public CompletableFuture<List<FoldingRange>> foldingRange(FoldingRangeRequestParams params) {
      String uri = params.getTextDocument().getUri();
      ExtDocumentState state = server.extDocuments.get(uri);
      if (state == null || state.ast() == null) {
        return CompletableFuture.completedFuture(List.of());
      }

      // Scan content for if/match keywords to create folding ranges
      List<FoldingRange> ranges = new ArrayList<>();
      String content = state.content();
      String lowerContent = content.toLowerCase();

      // Find if/then/else/endif blocks
      int searchPos = 0;
      while ((searchPos = lowerContent.indexOf("if ", searchPos)) != -1) {
        if (searchPos == 0 || !Character.isLetterOrDigit(lowerContent.charAt(searchPos - 1))) {
          // Find corresponding endif
          int endPos = lowerContent.indexOf("endif", searchPos);
          if (endPos > searchPos) {
            Position start = offsetToPositionWithOffset(content, searchPos, state.lineOffset());
            Position end = offsetToPositionWithOffset(content, endPos + 5, state.lineOffset());

            FoldingRange range = new FoldingRange(start.getLine(), end.getLine());
            range.setKind(FoldingRangeKind.Region);
            ranges.add(range);
          }
        }
        searchPos++;
      }

      // Find match blocks
      searchPos = 0;
      while ((searchPos = lowerContent.indexOf("match ", searchPos)) != -1) {
        if (searchPos == 0 || !Character.isLetterOrDigit(lowerContent.charAt(searchPos - 1))) {
          // Find corresponding 'end' or similar keyword
          int endPos = lowerContent.indexOf(" end", searchPos);
          if (endPos > searchPos) {
            Position start = offsetToPositionWithOffset(content, searchPos, state.lineOffset());
            Position end = offsetToPositionWithOffset(content, endPos + 4, state.lineOffset());

            FoldingRange range = new FoldingRange(start.getLine(), end.getLine());
            range.setKind(FoldingRangeKind.Region);
            ranges.add(range);
          }
        }
        searchPos++;
      }

      return CompletableFuture.completedFuture(ranges);
    }

    /** Provide expression type hint by analyzing expression structure (heuristic, no evaluation). */
    private String evaluateExpressionHint(String expr) {
      if (expr == null || expr.isEmpty()) return "?";

      // Try to parse and get AST for better type detection
      try {
        TinyExpressionP4AST ast = P4PreferredAstMapper.parse(expr);
        // Infer type from AST node
        return inferTypeFromAst(ast);
      } catch (Exception parseError) {
        // Fallback to pattern-based heuristics
        return inferTypeFromPattern(expr);
      }
    }

    /** Infer type from parsed AST node. */
    private String inferTypeFromAst(TinyExpressionP4AST ast) {
      if (ast == null) return "?";

      return switch (ast) {
        case TinyExpressionP4AST.ExpressionExpr e -> {
          if (e.value() instanceof TinyExpressionP4AST nested) {
            yield inferTypeFromAst(nested);
          }
          yield "expr";
        }
        case TinyExpressionP4AST.StringConcatExpr ignored -> "str";
        case TinyExpressionP4AST.BooleanOrExpr ignored -> "bool";
        case TinyExpressionP4AST.BinaryExpr b -> {
          // Check operator type from the ops list
          if (!b.op().isEmpty()) {
            String op = b.op().get(0);
            if ("==".equals(op) || "!=".equals(op) || "<".equals(op) || ">".equals(op) || "<=".equals(op) || ">=".equals(op)) {
              yield "bool";
            }
          }
          yield "num";  // arithmetic ops return number
        }
        case TinyExpressionP4AST.VariableRefExpr ignored -> "var";
        case TinyExpressionP4AST.MethodInvocationExpr m -> inferMethodReturnType(m.name());
        case TinyExpressionP4AST.NumberMatchExpr ignored -> "num";
        case TinyExpressionP4AST.StringMatchExpr ignored -> "str";
        case TinyExpressionP4AST.BooleanMatchExpr ignored -> "bool";
        case TinyExpressionP4AST.IfExpr i -> inferTypeFromAst(i.thenExpr());
        case TinyExpressionP4AST.ComparisonExpr ignored -> "bool";
        case TinyExpressionP4AST.StringComparisonExpr ignored -> "bool";
        default -> "expr";
      };
    }

    /** Infer type from expression text pattern. */
    private String inferTypeFromPattern(String expr) {
      // Numeric patterns
      if (expr.matches("^\\d+(\\.\\d+)?$")) return "number";
      if (expr.matches("^'[^']*'$")) return "string";
      if ("true".equals(expr) || "false".equals(expr)) return "boolean";

      // Variable reference
      if (expr.startsWith("$")) return "var";

      // Method call
      if (expr.contains("(") && expr.contains(")")) {
        int parenPos = expr.indexOf("(");
        String methodName = expr.substring(0, parenPos).trim();
        return inferMethodReturnType(methodName);
      }

      // Arithmetic operators suggest number
      if (expr.matches(".*[+\\-*/].*") && !expr.contains("==") && !expr.contains("!=")) return "number";

      // Comparison operators suggest boolean
      if (expr.matches(".*(==|!=|<|>|<=|>=).*")) return "boolean";

      return "expr";
    }

    /** Infer return type from method name pattern. */
    private String inferMethodReturnType(String methodName) {
      if (methodName == null) return "any";
      if (methodName.startsWith("is") || methodName.startsWith("check")) return "bool";
      if (methodName.startsWith("count") || methodName.startsWith("get_number")) return "num";
      if (methodName.startsWith("get_string") || methodName.startsWith("format")) return "str";
      return "any";
    }

    /** カーソル位置の単語を返す（$identifier の場合は $ も含める）。 */
    private String wordAt(String content, Position position, int lineOffset) {
      int line = position.getLine() - lineOffset;
      int col  = position.getCharacter();
      if (line < 0) return "";
      int offset = 0;
      String[] lines = content.split("\n", -1);
      for (int i = 0; i < line && i < lines.length; i++) offset += lines[i].length() + 1;
      offset += col;
      if (offset >= content.length()) return "";

      int s = offset, e = offset;
      // move back (including '$')
      while (s > 0 && (Character.isLetterOrDigit(content.charAt(s - 1)) || content.charAt(s - 1) == '$' || content.charAt(s - 1) == '_')) {
        s--;
      }
      // move forward
      while (e < content.length() && (Character.isLetterOrDigit(content.charAt(e)) || content.charAt(e) == '$' || content.charAt(e) == '_')) {
        e++;
      }
      return content.substring(s, e);
    }

    // ── semantic tokens ──

    @Override
    public CompletableFuture<SemanticTokens> semanticTokensFull(SemanticTokensParams params) {
      String uri = params.getTextDocument().getUri();
      ExtDocumentState state = server.extDocuments.get(uri);
      if (state == null) {
        return CompletableFuture.completedFuture(new SemanticTokens(Collections.emptyList()));
      }
      // Formula section tokens (TinyExpression parse tree)
      List<Integer> formulaData = server.computeSemanticTokens(state.content(), state.lineOffset());

      // Java code block tokens (regex-based highlighting)
      List<Integer> javaData = server.computeJavaBlockSemanticTokens(state.fullContent());

      // Merge: decode both streams into absolute tokens, sort, re-encode
      List<Integer> merged = mergeSemanticTokenData(formulaData, javaData);
      return CompletableFuture.completedFuture(new SemanticTokens(merged));
    }

    /**
     * Decodes delta-encoded semantic token data into absolute SemanticToken records.
     */
    private static List<SemanticToken> decodeTokenData(List<Integer> data) {
      List<SemanticToken> tokens = new ArrayList<>();
      int line = 0, chr = 0;
      for (int i = 0; i + 4 < data.size(); i += 5) {
        int deltaLine = data.get(i);
        int deltaChar = data.get(i + 1);
        int length    = data.get(i + 2);
        int tokenType = data.get(i + 3);
        // data.get(i + 4) is modifiers — ignored for merge
        if (deltaLine > 0) { line += deltaLine; chr = deltaChar; }
        else { chr += deltaChar; }
        tokens.add(new SemanticToken(line, chr, length, tokenType));
      }
      return tokens;
    }

    /**
     * Merges two delta-encoded semantic token streams into a single stream.
     * Tokens are sorted by (line, startChar) and re-encoded as deltas.
     */
    private static List<Integer> mergeSemanticTokenData(List<Integer> a, List<Integer> b) {
      if (a.isEmpty()) return b;
      if (b.isEmpty()) return a;

      List<SemanticToken> all = new ArrayList<>();
      all.addAll(decodeTokenData(a));
      all.addAll(decodeTokenData(b));
      all.sort(Comparator.comparingInt(SemanticToken::line)
          .thenComparingInt(SemanticToken::startChar));

      List<Integer> result = new ArrayList<>();
      int prevLine = 0, prevChar = 0;
      for (SemanticToken t : all) {
        int deltaLine = t.line() - prevLine;
        int deltaChar = (deltaLine == 0) ? (t.startChar() - prevChar) : t.startChar();
        result.add(deltaLine);
        result.add(deltaChar);
        result.add(t.length());
        result.add(t.tokenType());
        result.add(0);
        prevLine = t.line();
        prevChar = t.startChar();
      }
      return result;
    }

    // ── callHierarchy ──

    public CompletableFuture<List<CallHierarchyItem>> prepareCallHierarchy(
        CallHierarchyPrepareParams params) {
      String uri = params.getTextDocument().getUri();
      ExtDocumentState state = server.extDocuments.get(uri);
      if (state == null) {
        return CompletableFuture.completedFuture(Collections.emptyList());
      }

      // Extract word at cursor position
      String word = wordAt(state.content(), params.getPosition(), state.lineOffset());
      if (word.isEmpty()) {
        return CompletableFuture.completedFuture(Collections.emptyList());
      }

      // Check if it's a declared method name
      List<CallHierarchyItem> items = new ArrayList<>();
      for (var symbolInfo : state.declarations()) {
        if (word.equals(symbolInfo.name())) {
          // Find the range of the method name
          Range range = offsetToRangeWithOffset(state.content(), symbolInfo.sourceOffset(), word.length(), state.lineOffset());
          CallHierarchyItem item = new CallHierarchyItem();
          item.setName(word);
          item.setKind(SymbolKind.Method);
          item.setRange(range);
          item.setSelectionRange(range);
          item.setUri(uri);
          items.add(item);
          break;
        }
      }

      return CompletableFuture.completedFuture(items);
    }

    public CompletableFuture<List<CallHierarchyIncomingCall>> incomingCalls(
        CallHierarchyIncomingCallsParams params) {
      CallHierarchyItem item = params.getItem();
      String methodName = item.getName();
      String uri = item.getUri();
      ExtDocumentState state = server.extDocuments.get(uri);
      if (state == null) {
        return CompletableFuture.completedFuture(Collections.emptyList());
      }

      List<CallHierarchyIncomingCall> incoming = new ArrayList<>();

      // Find all references to methodName
      for (var ref : state.references()) {
        if (methodName.equals(ref.name())) {
          // Get the range of the reference
          Range range = offsetToRangeWithOffset(state.content(), ref.offset(), methodName.length(), state.lineOffset());

          CallHierarchyIncomingCall call = new CallHierarchyIncomingCall();
          CallHierarchyItem fromItem = new CallHierarchyItem();
          fromItem.setName(methodName);
          fromItem.setKind(SymbolKind.Method);
          fromItem.setRange(range);
          fromItem.setSelectionRange(range);
          fromItem.setUri(uri);
          call.setFrom(fromItem);
          call.setFromRanges(List.of(range));

          incoming.add(call);
        }
      }

      return CompletableFuture.completedFuture(incoming);
    }

    public CompletableFuture<List<CallHierarchyOutgoingCall>> outgoingCalls(
        CallHierarchyOutgoingCallsParams params) {
      // MVP: Return empty list (outgoing calls not yet implemented)
      return CompletableFuture.completedFuture(Collections.emptyList());
    }

    // ── formatting (Alt+Shift+F) ──

    @Override
    public CompletableFuture<List<? extends TextEdit>> formatting(
        org.eclipse.lsp4j.DocumentFormattingParams params) {
      String uri = params.getTextDocument().getUri();
      ExtDocumentState state = server.extDocuments.get(uri);
      if (state == null) {
        return CompletableFuture.completedFuture(Collections.emptyList());
      }

      String content = state.content();
      org.eclipse.lsp4j.FormattingOptions options = params.getOptions();
      int tabSize = options.getTabSize();
      String indentUnit = options.isInsertSpaces() ? " ".repeat(tabSize) : "\t";

      String formatted = formatDocument(content, indentUnit);
      if (formatted.equals(content)) {
        return CompletableFuture.completedFuture(Collections.emptyList());
      }

      // Replace whole document
      Range range = new Range(new Position(0, 0), offsetToPositionWithOffset(content, content.length(), 0));
      return CompletableFuture.completedFuture(List.of(new TextEdit(range, formatted)));
    }

    private String formatDocument(String content, String indentUnit) {
      StringBuilder sb = new StringBuilder();
      String[] lines = content.split("\n", -1);
      int indentLevel = 0;

      for (String line : lines) {
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
          sb.append("\n");
          continue;
        }

        // Simplistic P4 indent logic
        boolean dedent = trimmed.startsWith("}") || trimmed.startsWith("else") || trimmed.startsWith("default");
        int currentIndent = dedent ? Math.max(0, indentLevel - 1) : indentLevel;

        sb.append(indentUnit.repeat(currentIndent)).append(trimmed).append("\n");

        // Adjust indent level AFTER appending
        if (trimmed.endsWith("{") || (trimmed.startsWith("if") && !trimmed.contains("endif"))) {
          indentLevel++;
        }
        if (trimmed.startsWith("}") || trimmed.contains("endif")) {
          indentLevel = Math.max(0, indentLevel - 1);
        }
      }

      // Remove last trailing newline added in loop if original didn't have it
      String result = sb.toString();
      if (!content.endsWith("\n") && result.endsWith("\n")) {
        result = result.substring(0, result.length() - 1);
      }
      return result;
    }
  }

  /**
   * Workspace symbols provider.
   */
  static class ExtWorkspaceService implements WorkspaceService {
    private final TinyExpressionP4LanguageServerExt server;

    ExtWorkspaceService(TinyExpressionP4LanguageServerExt server) {
      this.server = server;
    }

    @Override
    public CompletableFuture<Either<List<? extends SymbolInformation>, List<? extends org.eclipse.lsp4j.WorkspaceSymbol>>> symbol(
        org.eclipse.lsp4j.WorkspaceSymbolParams params) {
      String query = params.getQuery().toLowerCase();
      List<SymbolInformation> results = new ArrayList<>();

      for (Map.Entry<String, ExtDocumentState> entry : server.extDocuments.entrySet()) {
        String uri = entry.getKey();
        ExtDocumentState state = entry.getValue();

        for (var decl : state.declarations()) {
          if (decl.name().toLowerCase().contains(query)) {
            Range range = TinyExpressionP4LanguageServerExt.offsetToRangeWithOffset(state.content(), decl.sourceOffset(), decl.name().length(), state.lineOffset());

            SymbolInformation info = new SymbolInformation();
            info.setName(decl.name());
            info.setKind(inferSymbolKind(decl.name()));
            info.setLocation(new Location(uri, range));
            results.add(info);
          }
        }
      }
      return CompletableFuture.completedFuture(Either.forLeft(results));
    }

    private SymbolKind inferSymbolKind(String name) {
      if (name.startsWith("$")) return SymbolKind.Variable;
      if (Character.isUpperCase(name.charAt(0))) return SymbolKind.Class;
      return SymbolKind.Method;
    }

    @Override
    public void didChangeConfiguration(org.eclipse.lsp4j.DidChangeConfigurationParams params) {}

    @Override
    public void didChangeWatchedFiles(org.eclipse.lsp4j.DidChangeWatchedFilesParams params) {}
  }

}
