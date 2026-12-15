package org.unlaxer.tinyexpression.loader;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.unlaxer.Tag;
import org.unlaxer.Token;
import org.unlaxer.TokenPredicators;
import org.unlaxer.TypedToken;
import org.unlaxer.tinyexpression.compiler.CompileError;
import org.unlaxer.parser.Parser;
import org.unlaxer.parser.combinator.LazyOneOrMore;
import org.unlaxer.tinyexpression.Calculator;
import org.unlaxer.tinyexpression.Source;
import org.unlaxer.tinyexpression.evaluator.javacode.ClassNameAndByteCode;
import org.unlaxer.tinyexpression.evaluator.javacode.ResultType;
import org.unlaxer.tinyexpression.evaluator.javacode.SpecifiedExpressionTypes;
import org.unlaxer.tinyexpression.loader.FormulaInfoElementParser.KeyValue;
import org.unlaxer.tinyexpression.loader.model.CalculatorCreator;
import org.unlaxer.tinyexpression.loader.model.CalculatorCreatorRegistry;
import org.unlaxer.tinyexpression.loader.model.FormulaInfo;
import org.unlaxer.tinyexpression.runtime.ExecutionBackend;
import org.unlaxer.util.StringUtils;
import org.unlaxer.util.annotation.TokenExtractor;
import org.unlaxer.util.digest.HEX;
import org.unlaxer.util.function.Unchecked;

@SuppressWarnings("serial")
public class FormulaInfoParser extends LazyOneOrMore{

  public enum Kind{
    key,
    value
    ;
    public Tag tag() {
      return new Tag(this);
    }
  }

  @Override
  public Supplier<Parser> getLazyParser() {
    return FormulaInfoElementOrCommentParser::new;
  }

  @Override
  public Optional<Parser> getLazyTerminatorParser() {
    return Optional.empty();
//    return Optional.of(Parser.get(EndOfPartParser.class));
  }


  @TokenExtractor
  public static FormulaInfo extractFormulaInfo(TypedToken<FormulaInfoBlockParser> thisParserParsed ,
      FormulaInfoAdditionalFields formulaInfoAdditionalFields ,  ClassLoader classLoader){
    List<Token> elements = FormulaInfoElementOrCommentParser.elements(thisParserParsed);
    rejectDuplicateCalculatorName(elements);
    ExecutionBackend selectedBackend = resolveExecutionBackend(elements, formulaInfoAdditionalFields);
    CalculatorCreator calculatorCreator =
        CalculatorCreatorRegistry.forBackend(selectedBackend);

    FormulaInfo formulaInfo = new FormulaInfo(formulaInfoAdditionalFields , calculatorCreator);
    formulaInfo.executionBackend = selectedBackend.name();

    for (Token token : elements) {

      String text = token.getToken().orElse("");
      formulaInfo.text.add(text);
      Parser parser = token.parser;
      if(parser instanceof FormulaInfoElementParser) {
        TypedToken<FormulaInfoElementParser> typed = token.typed(FormulaInfoElementParser.class);
        FormulaInfoElementParser formulaInfoElementParser = typed.getParser();
        KeyValue keyValue = formulaInfoElementParser.extract(typed);

        boolean match = false;
        match |= set(keyValue, "tags", (value)->formulaInfo.tags.addAll(List.of(value.split(","))));
        match |= set(keyValue, "description", (value)->formulaInfo.description = value);
        match |= set(keyValue, "periodStartInclusive", (value)->formulaInfo.periodStartInclusive = value);
        match |= set(keyValue, "periodEndExclusive", (value)->formulaInfo.periodEndExclusive = value);
        match |= set(keyValue, "calculatorName", (value)->formulaInfo.calculatorName = value);
        match |= set(keyValue, "dependsOn", (value)->formulaInfo.dependsOn = value);
        match |= set(keyValue, "resultType", (value)->formulaInfo.resultType = new ResultType(value));
        match |= set(keyValue, "numberType", (value)->formulaInfo.numberType = new ResultType(value));
        match |= setExecutionBackend(keyValue, formulaInfo);
//        match |= set(keyValue, "outputTo", (value)->formulaInfo.outputTo = value);

        if(formulaInfoAdditionalFields.multiTenancyAttributeName().isPresent()) {
          match |= set(keyValue, formulaInfoAdditionalFields.multiTenancyAttributeName().get() /* "siteId" */,
              (value)->formulaInfo.multiTenancyId = Optional.of(value));

        }

        for(String additional : formulaInfoAdditionalFields.additionalAttributeNames()) {

          match |= set(keyValue, additional ,
              (value)->formulaInfo.addAdditional(keyValue.key, value));
        }

        match |= set(keyValue, "hash", (value)->formulaInfo.hash = value);
        match |= set(keyValue, "hashByByteCode", (value)->formulaInfo.hashByByteCode = value);
        match |= set(keyValue, "formula", (value)->formulaInfo.formulaText = value);
        match |= set(keyValue, "javaCode", (value)->formulaInfo.javaCodeText = value);
        match |= set(keyValue, "byteCode", (value)->{
          formulaInfo.byteCodeAsHex = value;
          formulaInfo.byteCode = Unchecked.supplier(()->HEX.decode(value)).get();
        });

        match |= setStartsWith(keyValue, "byteCode_", (value)->{
          String className = keyValue.key.substring("byteCode_".length());
          ClassNameAndByteCode classNameAndByteCode =
              ClassNameAndByteCode.of(
                  className,
                  Unchecked.supplier(()->HEX.decode(value)).get()
              );

          formulaInfo.classNameAndByteCodeList.add(classNameAndByteCode);
        });


        if(match == false ) {
          formulaInfo.addAdditional(keyValue.getKey(), keyValue.getValue());
        }
      }
    }
    if(formulaInfo.resultType == null) {
      formulaInfo.resultType = new ResultType("float");
    }

    boolean formulaExists = StringUtils.isNoneBlank(formulaInfo.formulaText);
    if(false == formulaExists) {
      throw new CompileError(
          "FormulaInfo must contain formula text. Stored bytecode is not executed without its source formula.");
    }

    boolean needsUpdate = formulaInfo.needsUpdate();
    if(needsUpdate) {
      formulaInfo.updateHash();
    }
    formulaInfo.updateClassName();

    // FormulaInfo files are editable documents, not authenticated binary containers.
    // byteCode, hashByByteCode, and javaCode are all supplied by the same document, so
    // a matching digest cannot establish provenance. Always rebuild under the current
    // execution policies (including JavaCodeBlockPolicy) and never execute persisted
    // bytecode merely because the stored hashes match.
    formulaInfo.classNameAndByteCodeList.clear();
    formulaInfo.updateCalculatorFromFormula(classLoader);
    return formulaInfo;
  }

  /**
   * Rejects a block with more than one {@code calculatorName} entry (issue #211).
   *
   * <p>One block is one FormulaInfo, so a second {@code calculatorName} is the sure sign that
   * two blocks were merged: the {@code ---END_OF_PART---} line between them is missing (or was
   * malformed before 2.0.1). The single-valued keys used to be overwritten by the later block,
   * so the earlier formula silently disappeared. Other repeated keys are left as they are
   * ({@code tags} accumulates, for instance).
   *
   * <p>Runs before anything else of the block is extracted, so this is the error a merged block
   * reports first. Only the {@code calculatorName} values are extracted here.
   *
   * @throws FormulaInfoParseException when {@code calculatorName} appears twice or more
   */
  public static void rejectDuplicateCalculatorName(List<Token> elements) {
    List<String> calculatorNames = new ArrayList<>();
    for (Token token : elements) {
      if (false == token.parser instanceof FormulaInfoElementParser) {
        continue;
      }
      TypedToken<FormulaInfoElementParser> typed = token.typed(FormulaInfoElementParser.class);
      TypedToken<FormulaInfoElementHeaderParser> header =
          typed.getChildWithParserTyped(FormulaInfoElementHeaderParser.class);
      if (false == "calculatorName".equals(header.getParser().extractKey(header))) {
        continue;
      }
      calculatorNames.add(typed.getParser().extract(typed).getValue());
    }
    if (calculatorNames.size() > 1) {
      throw new FormulaInfoParseException(
          "calculatorName appears " + calculatorNames.size() + " times in one block "
              + calculatorNames.stream().map(name -> "'" + name + "'")
                  .collect(Collectors.joining(", ", "(", ")"))
              + "; is the " + FormulaInfo.END_MARK + " line between two FormulaInfo missing?");
    }
  }

  static ExecutionBackend resolveExecutionBackend(List<Token> elements,
      FormulaInfoAdditionalFields formulaInfoAdditionalFields) {
    ExecutionBackend resolved = formulaInfoAdditionalFields.executionBackend();
    for (Token token : elements) {
      Parser parser = token.parser;
      if (!(parser instanceof FormulaInfoElementParser)) {
        continue;
      }
      TypedToken<FormulaInfoElementParser> typed = token.typed(FormulaInfoElementParser.class);
      FormulaInfoElementParser formulaInfoElementParser = typed.getParser();
      KeyValue keyValue = formulaInfoElementParser.extract(typed);
      if(false == isExecutionBackendKey(keyValue.getKey())) {
        continue;
      }
      resolved = ExecutionBackend.parse(keyValue.getValue()).orElseThrow(
          () -> new IllegalArgumentException("unknown executionBackend: " + keyValue.getValue()));
    }
    return resolved;
  }

  static boolean setExecutionBackend(KeyValue keyValue, FormulaInfo formulaInfo) {
    if(false == isExecutionBackendKey(keyValue.getKey())) {
      return false;
    }
    ExecutionBackend executionBackend = ExecutionBackend.parse(keyValue.getValue()).orElseThrow(
        () -> new IllegalArgumentException("unknown executionBackend: " + keyValue.getValue()));
    formulaInfo.executionBackend = executionBackend.name();
    return true;
  }

  static boolean isExecutionBackendKey(String key) {
    return "executionBackend".equalsIgnoreCase(key) || "backend".equalsIgnoreCase(key);
  }

  static boolean set(KeyValue keyValue , String targetKey , Consumer<String> valueConsumer) {
    if(keyValue.getKey().equals(targetKey)) {
      valueConsumer.accept(keyValue.getValue());
      return true;
    }
    return false;
  }
  static boolean setStartsWith(KeyValue keyValue , String targetKey , Consumer<String> valueConsumer) {
    if(keyValue.getKey().startsWith(targetKey)) {
      valueConsumer.accept(keyValue.getValue());
      return true;
    }
    return false;
  }

  @TokenExtractor
  public Map<String,String> extract(TypedToken<FormulaInfoParser> thisParserParsed){
    Map<String, String> valueByKey = thisParserParsed.flatten().stream()
        .filter(TokenPredicators.parsers(FormulaInfoElementParser.class))
        .map(token->token.typed(FormulaInfoElementParser.class))
        .map(token->token.getParser().extract(token))
        .collect(Collectors.toMap(KeyValue::getKey,KeyValue::getValue));

    return valueByKey;
  }

  public static class FormulaInfoModifier{
    final String multiTenancyAttributeName;
    final String multiTenancyAttributeValue;

    final String formulaNameAttributeName;
    final String formulaNameAttributeValue;

    public FormulaInfoModifier(String multiTenancyAttributeName, String multiTenancyAttributeValue,
        String formulaNameAttributeName, String formulaNameAttributeValue) {
      super();
      this.multiTenancyAttributeName = multiTenancyAttributeName;
      this.multiTenancyAttributeValue = multiTenancyAttributeValue;
      this.formulaNameAttributeName = formulaNameAttributeName;
      this.formulaNameAttributeValue = formulaNameAttributeValue;
    }

    public FormulaInfoModifier(String formulaNameAttributeName, String formulaNameAttributeValue) {
      super();
      this.multiTenancyAttributeName = null;
      this.multiTenancyAttributeValue = null;
      this.formulaNameAttributeName = formulaNameAttributeName;
      this.formulaNameAttributeValue = formulaNameAttributeValue;
    }

    public Optional<String> getMultiTenancyAttributeName() {
      return Optional.ofNullable(multiTenancyAttributeName);
    }

    public Optional<String> getMultiTenancyAttributeValue() {
      return Optional.ofNullable(multiTenancyAttributeValue);
    }

    public String getFormulaNameAttributeName() {
      return formulaNameAttributeName;
    }

    public String getFormulaNameAttributeValue() {
      return formulaNameAttributeValue;
    }
  }

}
