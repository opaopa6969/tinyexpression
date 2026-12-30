package org.unlaxer.tinyexpression.p4.neutral.generated;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import org.unlaxer.tinyexpression.p4.neutral.generated.api.*;
import org.unlaxer.tinyexpression.p4.neutral.generated.internal.AstEvent;
import org.unlaxer.tinyexpression.p4.neutral.generated.internal.Ll1Machine;
import org.unlaxer.tinyexpression.p4.neutral.generated.internal.Session;
import org.unlaxer.tinyexpression.p4.neutral.generated.internal.Session.*;

public final class TinyExpressionNeutralParser {
    private TinyExpressionNeutralParser() {}
    public static ParseResult<TinyExpressionNeutralAST> parse(CharSequence source) { return parse(source, ParseOptions.DEFAULT); }
    public static ParseResult<TinyExpressionNeutralAST> parse(CharSequence source, ParseOptions options) {
        return parseEntry("TinyExpressionNeutral", "Formula", source, options);
    }
    public static ParseResult<TinyExpressionNeutralAST> parseEntry(String grammar, String entry, CharSequence source, ParseOptions options) {
        return parseEntryInternal(grammar, entry, source, options, false);
    }
    public static ParseResult<TinyExpressionNeutralAST> parseEntryRollback(String grammar, String entry, CharSequence source, ParseOptions options) {
        return parseEntryInternal(grammar, entry, source, options, true);
    }
    private static ParseResult<TinyExpressionNeutralAST> parseEntryInternal(String grammar, String entry, CharSequence source, ParseOptions options, boolean rollback) {
        boolean[] stackFlag = new boolean[1];
        ParseResult<TinyExpressionNeutralAST> result = parseEntryAttempt(grammar, entry, source, options, rollback, stackFlag);
        if (result.ok() || !stackFlag[0] || !options.scanners().isEmpty()) return result;
        return parseEntryEscalated(grammar, entry, source, options, rollback);
    }
    private static ParseResult<TinyExpressionNeutralAST> parseEntryEscalated(String grammar, String entry, CharSequence source, ParseOptions options, boolean rollback) {
        long stackBytes = Session.escalatedStackBytes(options.maxDepth());
        var box = new java.util.concurrent.atomic.AtomicReference<ParseResult<TinyExpressionNeutralAST>>();
        var error = new java.util.concurrent.atomic.AtomicReference<Throwable>();
        Thread thread = new Thread(null, () -> {
            try { box.set(parseEntryAttempt(grammar, entry, source, options, rollback, new boolean[1])); }
            catch (Throwable t) { error.set(t); }
        }, "ubnfc-parse-escalated", stackBytes);
        thread.start();
        try { thread.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new RuntimeException(e); }
        Throwable failure = error.get();
        if (failure instanceof RuntimeException re) throw re;
        if (failure instanceof Error er) throw er;
        if (failure != null) throw new RuntimeException(failure);
        return box.get();
    }
    private static ParseResult<TinyExpressionNeutralAST> parseEntryAttempt(String grammar, String entry, CharSequence source, ParseOptions options, boolean rollback, boolean[] stackFlag) {
        Call entryPoint = switch (grammar) {
            case "TinyExpressionNeutral" -> {
                if (entry == null) yield TinyExpressionNeutralParser::parseFormula_0;
                yield switch (entry) {
                    case "Formula" -> TinyExpressionNeutralParser::parseFormula_0;
                    case "CodeBlock" -> TinyExpressionNeutralParser::parseCodeBlock_1;
                    case "ImportDeclaration" -> TinyExpressionNeutralParser::parseImportDeclaration_2;
                    case "ClassName" -> TinyExpressionNeutralParser::parseClassName_3;
                    case "TypeRef" -> TinyExpressionNeutralParser::parseTypeRef_4;
                    case "VariableDeclaration" -> TinyExpressionNeutralParser::parseVariableDeclaration_5;
                    case "Description" -> TinyExpressionNeutralParser::parseDescription_6;
                    case "OnlyIfAbsent" -> TinyExpressionNeutralParser::parseOnlyIfAbsent_7;
                    case "Annotation" -> TinyExpressionNeutralParser::parseAnnotation_8;
                    case "AnnotationParameter" -> TinyExpressionNeutralParser::parseAnnotationParameter_9;
                    case "MethodDeclaration" -> TinyExpressionNeutralParser::parseMethodDeclaration_10;
                    case "MethodParameters" -> TinyExpressionNeutralParser::parseMethodParameters_11;
                    case "MethodParameter" -> TinyExpressionNeutralParser::parseMethodParameter_12;
                    case "Expression" -> TinyExpressionNeutralParser::parseExpression_13;
                    case "And" -> TinyExpressionNeutralParser::parseAnd_14;
                    case "Xor" -> TinyExpressionNeutralParser::parseXor_15;
                    case "Comparison" -> TinyExpressionNeutralParser::parseComparison_16;
                    case "CompareOp" -> TinyExpressionNeutralParser::parseCompareOp_17;
                    case "Membership" -> TinyExpressionNeutralParser::parseMembership_18;
                    case "Additive" -> TinyExpressionNeutralParser::parseAdditive_19;
                    case "AddOp" -> TinyExpressionNeutralParser::parseAddOp_20;
                    case "Multiplicative" -> TinyExpressionNeutralParser::parseMultiplicative_21;
                    case "MulOp" -> TinyExpressionNeutralParser::parseMulOp_22;
                    case "Postfix" -> TinyExpressionNeutralParser::parsePostfix_23;
                    case "Suffix" -> TinyExpressionNeutralParser::parseSuffix_24;
                    case "Slice" -> TinyExpressionNeutralParser::parseSlice_25;
                    case "MemberCall" -> TinyExpressionNeutralParser::parseMemberCall_26;
                    case "Primary" -> TinyExpressionNeutralParser::parsePrimary_27;
                    case "Numeral" -> TinyExpressionNeutralParser::parseNumeral_28;
                    case "Text" -> TinyExpressionNeutralParser::parseText_29;
                    case "Variable" -> TinyExpressionNeutralParser::parseVariable_30;
                    case "Cast" -> TinyExpressionNeutralParser::parseCast_31;
                    case "Paren" -> TinyExpressionNeutralParser::parseParen_32;
                    case "If" -> TinyExpressionNeutralParser::parseIf_33;
                    case "Match" -> TinyExpressionNeutralParser::parseMatch_34;
                    case "Case" -> TinyExpressionNeutralParser::parseCase_35;
                    case "Default" -> TinyExpressionNeutralParser::parseDefault_36;
                    case "CaseValue" -> TinyExpressionNeutralParser::parseCaseValue_37;
                    case "Function" -> TinyExpressionNeutralParser::parseFunction_38;
                    case "Name" -> TinyExpressionNeutralParser::parseName_39;
                    case "External" -> TinyExpressionNeutralParser::parseExternal_40;
                    case "CalleeClassName" -> TinyExpressionNeutralParser::parseCalleeClassName_41;
                    case "Call" -> TinyExpressionNeutralParser::parseCall_42;
                    case "Arguments" -> TinyExpressionNeutralParser::parseArguments_43;
                    case "Argument" -> TinyExpressionNeutralParser::parseArgument_44;
                    default -> throw new IllegalArgumentException("Unsupported entry: " + entry);
                };
            }
            case "StandardLayout" -> throw new IllegalArgumentException("Grammar has no parser entry");
            case "Characters" -> throw new IllegalArgumentException("Grammar has no parser entry");
            case "Numbers" -> throw new IllegalArgumentException("Grammar has no parser entry");
            case "Identifiers" -> throw new IllegalArgumentException("Grammar has no parser entry");
            case "Strings" -> throw new IllegalArgumentException("Grammar has no parser entry");
            case "Fences" -> throw new IllegalArgumentException("Grammar has no parser entry");
            default -> throw new IllegalArgumentException("Unsupported grammar: " + grammar);
        };
        var s = new Session(source, options, K0, true, true);
        if (rollback) s.ll1 = false;
        var f = new Frame(); Match match = s.parse(entryPoint, f);
        stackFlag[0] = stackFlag[0] || s.stackOverflowTripped;
        if (rollback) { s.rollback(f); return s.result(f, null, Map.of()); }
        ParseResult<TinyExpressionNeutralAST> syntax = s.result(f, match, K1);
        // D-023: 認識専用の fast path は観測を記録しない。診断を要する結果だけ決定的に再解析する。
        if (!syntax.ok() && !s.diag) return parseEntryAttempt(grammar, entry, source, options.withDiagnostics(), rollback, stackFlag);
        if (!syntax.ok() || !options.buildAst()) return syntax;
        if (match.mappingFailure()) throw s.mapping(match.start(), match.end(), "Recovered input cannot be mapped", null);
        if (match.nodes().isEmpty()) return syntax;
        if (match.nodes().size() > 1) throw s.mapping(match.end(), match.end(), "entry produced more than one AST value", null);
        AstEvent root = match.nodes().get(0);
        return syntax.withAst((TinyExpressionNeutralAST) build(root, s), s.spans(), s.valueSpans(root), s.captureBoundaries());
    }
    private static Object build(AstEvent r, Session s) {
        if (s.hasBuilt(r)) return s.built(r);
        if (r.id().equals("#recovery")) return s.remember(r, null);
        try {
        Object node = switch (r.id()) {
            case "recipe:Formula" -> b0(r, s);
            case "recipe:CodeBlock" -> b1(r, s);
            case "recipe:ImportDeclaration" -> b2(r, s);
            case "recipe:ClassName" -> b3(r, s);
            case "recipe:TypeRef" -> b4(r, s);
            case "recipe:VariableDeclaration" -> b5(r, s);
            case "recipe:OnlyIfAbsent" -> b6(r, s);
            case "recipe:Annotation" -> b7(r, s);
            case "recipe:AnnotationParameter" -> b8(r, s);
            case "recipe:MethodDeclaration" -> b9(r, s);
            case "recipe:MethodParameters" -> b10(r, s);
            case "recipe:MethodParameter" -> b11(r, s);
            case "recipe:Expression" -> b12(r, s);
            case "recipe:And" -> b13(r, s);
            case "recipe:Xor" -> b14(r, s);
            case "recipe:Comparison" -> b15(r, s);
            case "recipe:Membership" -> b16(r, s);
            case "recipe:Additive" -> b17(r, s);
            case "recipe:Multiplicative" -> b18(r, s);
            case "recipe:Postfix" -> b19(r, s);
            case "recipe:Slice" -> b20(r, s);
            case "recipe:MemberCall" -> b21(r, s);
            case "recipe:Numeral" -> b22(r, s);
            case "recipe:Text" -> b23(r, s);
            case "recipe:Variable" -> b24(r, s);
            case "recipe:Cast" -> b25(r, s);
            case "recipe:Paren" -> b26(r, s);
            case "recipe:If" -> b27(r, s);
            case "recipe:Match" -> b28(r, s);
            case "recipe:Case" -> b29(r, s);
            case "recipe:Default" -> b30(r, s);
            case "recipe:CaseValue" -> b31(r, s);
            case "recipe:Function" -> b32(r, s);
            case "recipe:Name" -> b33(r, s);
            case "recipe:External" -> b34(r, s);
            case "recipe:CalleeClassName" -> b35(r, s);
            case "recipe:Call" -> b36(r, s);
            case "recipe:Arguments" -> b37(r, s);
            case "recipe:Argument" -> b38(r, s);
            default -> throw s.mapping(r.start(), r.end(), "Cannot build recipe: " + r.id(), null);
        };
        return s.remember(r, node);
        } catch (Session.RecoveredNodeMissing missing) { return s.remember(r, null); }
    }
    private static Object b0(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        List<AstEvent.Value> l0 = s.fieldValues(r,0);
        Object[] a0 = l0.isEmpty() ? null : new Object[l0.size()]; int k0 = 0;
        for (int i = 0, n = l0.size(); i < n; i++) {
            AstEvent.Value v = l0.get(i);
            Object x = (TinyExpressionNeutralAST.CodeBlock) build(s.node(v, r), s);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/codeBlocks", k0, v, x);
                a0[k0++] = x;
            }
        }
        java.util.List<TinyExpressionNeutralAST.CodeBlock> field0 = s.listOf(a0, k0);
        List<AstEvent.Value> l1 = s.fieldValues(r,1);
        Object[] a1 = l1.isEmpty() ? null : new Object[l1.size()]; int k1 = 0;
        for (int i = 0, n = l1.size(); i < n; i++) {
            AstEvent.Value v = l1.get(i);
            Object x = (TinyExpressionNeutralAST.Import) build(s.node(v, r), s);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/imports", k1, v, x);
                a1[k1++] = x;
            }
        }
        java.util.List<TinyExpressionNeutralAST.Import> field1 = s.listOf(a1, k1);
        List<AstEvent.Value> l2 = s.fieldValues(r,2);
        Object[] a2 = l2.isEmpty() ? null : new Object[l2.size()]; int k2 = 0;
        for (int i = 0, n = l2.size(); i < n; i++) {
            AstEvent.Value v = l2.get(i);
            Object x = (TinyExpressionNeutralAST.VariableDeclaration) build(s.node(v, r), s);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/declarations", k2, v, x);
                a2[k2++] = x;
            }
        }
        java.util.List<TinyExpressionNeutralAST.VariableDeclaration> field2 = s.listOf(a2, k2);
        List<AstEvent.Value> l3 = s.fieldValues(r,3);
        Object[] a3 = l3.isEmpty() ? null : new Object[l3.size()]; int k3 = 0;
        for (int i = 0, n = l3.size(); i < n; i++) {
            AstEvent.Value v = l3.get(i);
            Object x = (TinyExpressionNeutralAST.Annotation) build(s.node(v, r), s);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/annotations", k3, v, x);
                a3[k3++] = x;
            }
        }
        java.util.List<TinyExpressionNeutralAST.Annotation> field3 = s.listOf(a3, k3);
        AstEvent.Value v4 = s.scalarValue(r,4,"expression");
        TinyExpressionNeutralAST.Or field4 = s.present((TinyExpressionNeutralAST.Or) build(s.node(v4, r), s), v4);
        if (positions != null) s.addValuePosition(positions, "/fields/expression", -1, v4, field4);
        List<AstEvent.Value> l5 = s.fieldValues(r,5);
        Object[] a5 = l5.isEmpty() ? null : new Object[l5.size()]; int k5 = 0;
        for (int i = 0, n = l5.size(); i < n; i++) {
            AstEvent.Value v = l5.get(i);
            Object x = (TinyExpressionNeutralAST.MethodDeclaration) build(s.node(v, r), s);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/methods", k5, v, x);
                a5[k5++] = x;
            }
        }
        java.util.List<TinyExpressionNeutralAST.MethodDeclaration> field5 = s.listOf(a5, k5);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Formula(field0, field1, field2, field3, field4, field5);
    }
    private static Object b1(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"source");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/source", -1, v0, field0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.CodeBlock(field0);
    }
    private static Object b2(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"className");
        TinyExpressionNeutralAST.QualifiedName field0 = s.present((TinyExpressionNeutralAST.QualifiedName) build(s.node(v0, r), s), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/className", -1, v0, field0);
        AstEvent.Value v1 = s.firstValue(r,1);
        java.util.Optional<java.lang.String> field1 = v1 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable(s.text(v1));
        if (positions != null && field1.isPresent()) s.addValuePosition(positions, "/fields/method", -1, v1, field1.get());
        AstEvent.Value v2 = s.scalarValue(r,2,"alias");
        java.lang.String field2 = s.present(s.text(v2), v2);
        if (positions != null) s.addValuePosition(positions, "/fields/alias", -1, v2, field2);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Import(field0, field1, field2);
    }
    private static Object b3(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"head");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/head", -1, v0, field0);
        List<AstEvent.Value> l1 = s.fieldValues(r,1);
        Object[] a1 = l1.isEmpty() ? null : new Object[l1.size()]; int k1 = 0;
        for (int i = 0, n = l1.size(); i < n; i++) {
            AstEvent.Value v = l1.get(i);
            Object x = s.text(v);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/tail", k1, v, x);
                a1[k1++] = x;
            }
        }
        java.util.List<java.lang.String> field1 = s.listOf(a1, k1);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.QualifiedName(field0, field1);
    }
    private static Object b4(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.firstValue(r,0);
        java.util.Optional<java.lang.String> field0 = v0 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable(s.text(v0));
        if (positions != null && field0.isPresent()) s.addValuePosition(positions, "/fields/explicit", -1, v0, field0.get());
        AstEvent.Value v1 = s.scalarValue(r,1,"name");
        java.lang.String field1 = s.present(s.text(v1), v1);
        if (positions != null) s.addValuePosition(positions, "/fields/name", -1, v1, field1);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.TypeRef(field0, field1);
    }
    private static Object b5(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"name");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/name", -1, v0, field0);
        AstEvent.Value v1 = s.firstValue(r,1);
        java.util.Optional<TinyExpressionNeutralAST.TypeRef> field1 = v1 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.TypeRef) build(s.node(v1, r), s));
        if (positions != null && field1.isPresent()) s.addValuePosition(positions, "/fields/type", -1, v1, field1.get());
        AstEvent.Value v2 = s.firstValue(r,2);
        java.util.Optional<TinyExpressionNeutralAST.OnlyIfAbsent> field2 = v2 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.OnlyIfAbsent) build(s.node(v2, r), s));
        if (positions != null && field2.isPresent()) s.addValuePosition(positions, "/fields/onlyIfAbsent", -1, v2, field2.get());
        AstEvent.Value v3 = s.firstValue(r,3);
        java.util.Optional<TinyExpressionNeutralAST.Or> field3 = v3 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.Or) build(s.node(v3, r), s));
        if (positions != null && field3.isPresent()) s.addValuePosition(positions, "/fields/value", -1, v3, field3.get());
        AstEvent.Value v4 = s.firstValue(r,4);
        java.util.Optional<java.lang.String> field4 = v4 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable(s.text(v4));
        if (positions != null && field4.isPresent()) s.addValuePosition(positions, "/fields/description", -1, v4, field4.get());
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.VariableDeclaration(field0, field1, field2, field3, field4);
    }
    private static Object b6(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.OnlyIfAbsent();
    }
    private static Object b7(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"name");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/name", -1, v0, field0);
        List<AstEvent.Value> l1 = s.fieldValues(r,1);
        Object[] a1 = l1.isEmpty() ? null : new Object[l1.size()]; int k1 = 0;
        for (int i = 0, n = l1.size(); i < n; i++) {
            AstEvent.Value v = l1.get(i);
            Object x = (TinyExpressionNeutralAST.AnnotationParameter) build(s.node(v, r), s);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/parameters", k1, v, x);
                a1[k1++] = x;
            }
        }
        java.util.List<TinyExpressionNeutralAST.AnnotationParameter> field1 = s.listOf(a1, k1);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Annotation(field0, field1);
    }
    private static Object b8(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"name");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/name", -1, v0, field0);
        AstEvent.Value v1 = s.scalarValue(r,1,"value");
        TinyExpressionNeutralAST.Or field1 = s.present((TinyExpressionNeutralAST.Or) build(s.node(v1, r), s), v1);
        if (positions != null) s.addValuePosition(positions, "/fields/value", -1, v1, field1);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.AnnotationParameter(field0, field1);
    }
    private static Object b9(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"type");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/type", -1, v0, field0);
        AstEvent.Value v1 = s.scalarValue(r,1,"name");
        java.lang.String field1 = s.present(s.text(v1), v1);
        if (positions != null) s.addValuePosition(positions, "/fields/name", -1, v1, field1);
        AstEvent.Value v2 = s.firstValue(r,2);
        java.util.Optional<TinyExpressionNeutralAST.MethodParameters> field2 = v2 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.MethodParameters) build(s.node(v2, r), s));
        if (positions != null && field2.isPresent()) s.addValuePosition(positions, "/fields/parameters", -1, v2, field2.get());
        AstEvent.Value v3 = s.scalarValue(r,3,"expression");
        TinyExpressionNeutralAST.Or field3 = s.present((TinyExpressionNeutralAST.Or) build(s.node(v3, r), s), v3);
        if (positions != null) s.addValuePosition(positions, "/fields/expression", -1, v3, field3);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.MethodDeclaration(field0, field1, field2, field3);
    }
    private static Object b10(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        List<AstEvent.Value> l0 = s.fieldValues(r,0);
        Object[] a0 = l0.isEmpty() ? null : new Object[l0.size()]; int k0 = 0;
        for (int i = 0, n = l0.size(); i < n; i++) {
            AstEvent.Value v = l0.get(i);
            Object x = (TinyExpressionNeutralAST.MethodParameter) build(s.node(v, r), s);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/values", k0, v, x);
                a0[k0++] = x;
            }
        }
        java.util.List<TinyExpressionNeutralAST.MethodParameter> field0 = s.listOf(a0, k0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.MethodParameters(field0);
    }
    private static Object b11(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"name");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/name", -1, v0, field0);
        AstEvent.Value v1 = s.firstValue(r,1);
        java.util.Optional<java.lang.String> field1 = v1 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable(s.text(v1));
        if (positions != null && field1.isPresent()) s.addValuePosition(positions, "/fields/type", -1, v1, field1.get());
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.MethodParameter(field0, field1);
    }
    private static Object b12(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"left");
        TinyExpressionNeutralAST.And field0 = s.present((TinyExpressionNeutralAST.And) build(s.node(v0, r), s), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/left", -1, v0, field0);
        List<AstEvent.Value> l1 = s.fieldValues(r,1);
        Object[] a1 = l1.isEmpty() ? null : new Object[l1.size()]; int k1 = 0;
        for (int i = 0, n = l1.size(); i < n; i++) {
            AstEvent.Value v = l1.get(i);
            Object x = s.text(v);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/op", k1, v, x);
                a1[k1++] = x;
            }
        }
        java.util.List<java.lang.String> field1 = s.listOf(a1, k1);
        List<AstEvent.Value> l2 = s.fieldValues(r,2);
        Object[] a2 = l2.isEmpty() ? null : new Object[l2.size()]; int k2 = 0;
        for (int i = 0, n = l2.size(); i < n; i++) {
            AstEvent.Value v = l2.get(i);
            Object x = (TinyExpressionNeutralAST.And) build(s.node(v, r), s);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/right", k2, v, x);
                a2[k2++] = x;
            }
        }
        java.util.List<TinyExpressionNeutralAST.And> field2 = s.listOf(a2, k2);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Or(field0, field1, field2);
    }
    private static Object b13(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"left");
        TinyExpressionNeutralAST.Xor field0 = s.present((TinyExpressionNeutralAST.Xor) build(s.node(v0, r), s), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/left", -1, v0, field0);
        List<AstEvent.Value> l1 = s.fieldValues(r,1);
        Object[] a1 = l1.isEmpty() ? null : new Object[l1.size()]; int k1 = 0;
        for (int i = 0, n = l1.size(); i < n; i++) {
            AstEvent.Value v = l1.get(i);
            Object x = s.text(v);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/op", k1, v, x);
                a1[k1++] = x;
            }
        }
        java.util.List<java.lang.String> field1 = s.listOf(a1, k1);
        List<AstEvent.Value> l2 = s.fieldValues(r,2);
        Object[] a2 = l2.isEmpty() ? null : new Object[l2.size()]; int k2 = 0;
        for (int i = 0, n = l2.size(); i < n; i++) {
            AstEvent.Value v = l2.get(i);
            Object x = (TinyExpressionNeutralAST.Xor) build(s.node(v, r), s);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/right", k2, v, x);
                a2[k2++] = x;
            }
        }
        java.util.List<TinyExpressionNeutralAST.Xor> field2 = s.listOf(a2, k2);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.And(field0, field1, field2);
    }
    private static Object b14(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"left");
        TinyExpressionNeutralAST.Comparison field0 = s.present((TinyExpressionNeutralAST.Comparison) build(s.node(v0, r), s), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/left", -1, v0, field0);
        List<AstEvent.Value> l1 = s.fieldValues(r,1);
        Object[] a1 = l1.isEmpty() ? null : new Object[l1.size()]; int k1 = 0;
        for (int i = 0, n = l1.size(); i < n; i++) {
            AstEvent.Value v = l1.get(i);
            Object x = s.text(v);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/op", k1, v, x);
                a1[k1++] = x;
            }
        }
        java.util.List<java.lang.String> field1 = s.listOf(a1, k1);
        List<AstEvent.Value> l2 = s.fieldValues(r,2);
        Object[] a2 = l2.isEmpty() ? null : new Object[l2.size()]; int k2 = 0;
        for (int i = 0, n = l2.size(); i < n; i++) {
            AstEvent.Value v = l2.get(i);
            Object x = (TinyExpressionNeutralAST.Comparison) build(s.node(v, r), s);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/right", k2, v, x);
                a2[k2++] = x;
            }
        }
        java.util.List<TinyExpressionNeutralAST.Comparison> field2 = s.listOf(a2, k2);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Xor(field0, field1, field2);
    }
    private static Object b15(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"left");
        TinyExpressionNeutralAST.Membership field0 = s.present((TinyExpressionNeutralAST.Membership) build(s.node(v0, r), s), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/left", -1, v0, field0);
        AstEvent.Value v1 = s.firstValue(r,1);
        java.util.Optional<java.lang.String> field1 = v1 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable(s.text(v1));
        if (positions != null && field1.isPresent()) s.addValuePosition(positions, "/fields/op", -1, v1, field1.get());
        AstEvent.Value v2 = s.firstValue(r,2);
        java.util.Optional<TinyExpressionNeutralAST.Membership> field2 = v2 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.Membership) build(s.node(v2, r), s));
        if (positions != null && field2.isPresent()) s.addValuePosition(positions, "/fields/right", -1, v2, field2.get());
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Comparison(field0, field1, field2);
    }
    private static Object b16(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"value");
        TinyExpressionNeutralAST.Additive field0 = s.present((TinyExpressionNeutralAST.Additive) build(s.node(v0, r), s), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/value", -1, v0, field0);
        AstEvent.Value v1 = s.firstValue(r,1);
        java.util.Optional<TinyExpressionNeutralAST.Arguments> field1 = v1 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.Arguments) build(s.node(v1, r), s));
        if (positions != null && field1.isPresent()) s.addValuePosition(positions, "/fields/candidates", -1, v1, field1.get());
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Membership(field0, field1);
    }
    private static Object b17(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"left");
        TinyExpressionNeutralAST.Multiplicative field0 = s.present((TinyExpressionNeutralAST.Multiplicative) build(s.node(v0, r), s), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/left", -1, v0, field0);
        List<AstEvent.Value> l1 = s.fieldValues(r,1);
        Object[] a1 = l1.isEmpty() ? null : new Object[l1.size()]; int k1 = 0;
        for (int i = 0, n = l1.size(); i < n; i++) {
            AstEvent.Value v = l1.get(i);
            Object x = s.text(v);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/op", k1, v, x);
                a1[k1++] = x;
            }
        }
        java.util.List<java.lang.String> field1 = s.listOf(a1, k1);
        List<AstEvent.Value> l2 = s.fieldValues(r,2);
        Object[] a2 = l2.isEmpty() ? null : new Object[l2.size()]; int k2 = 0;
        for (int i = 0, n = l2.size(); i < n; i++) {
            AstEvent.Value v = l2.get(i);
            Object x = (TinyExpressionNeutralAST.Multiplicative) build(s.node(v, r), s);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/right", k2, v, x);
                a2[k2++] = x;
            }
        }
        java.util.List<TinyExpressionNeutralAST.Multiplicative> field2 = s.listOf(a2, k2);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Additive(field0, field1, field2);
    }
    private static Object b18(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"left");
        TinyExpressionNeutralAST.Postfix field0 = s.present((TinyExpressionNeutralAST.Postfix) build(s.node(v0, r), s), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/left", -1, v0, field0);
        List<AstEvent.Value> l1 = s.fieldValues(r,1);
        Object[] a1 = l1.isEmpty() ? null : new Object[l1.size()]; int k1 = 0;
        for (int i = 0, n = l1.size(); i < n; i++) {
            AstEvent.Value v = l1.get(i);
            Object x = s.text(v);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/op", k1, v, x);
                a1[k1++] = x;
            }
        }
        java.util.List<java.lang.String> field1 = s.listOf(a1, k1);
        List<AstEvent.Value> l2 = s.fieldValues(r,2);
        Object[] a2 = l2.isEmpty() ? null : new Object[l2.size()]; int k2 = 0;
        for (int i = 0, n = l2.size(); i < n; i++) {
            AstEvent.Value v = l2.get(i);
            Object x = (TinyExpressionNeutralAST.Postfix) build(s.node(v, r), s);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/right", k2, v, x);
                a2[k2++] = x;
            }
        }
        java.util.List<TinyExpressionNeutralAST.Postfix> field2 = s.listOf(a2, k2);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Multiplicative(field0, field1, field2);
    }
    private static Object b19(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"base");
        java.lang.Object field0 = s.present((v0.nodes().isEmpty() ? null : build(s.node(v0, r), s)), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/base", -1, v0, field0);
        List<AstEvent.Value> l1 = s.fieldValues(r,1);
        Object[] a1 = l1.isEmpty() ? null : new Object[l1.size()]; int k1 = 0;
        for (int i = 0, n = l1.size(); i < n; i++) {
            AstEvent.Value v = l1.get(i);
            Object x = (v.nodes().isEmpty() ? null : build(s.node(v, r), s));
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/suffixes", k1, v, x);
                a1[k1++] = x;
            }
        }
        java.util.List<java.lang.Object> field1 = s.listOf(a1, k1);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Postfix(field0, field1);
    }
    private static Object b20(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.firstValue(r,0);
        java.util.Optional<TinyExpressionNeutralAST.Or> field0 = v0 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.Or) build(s.node(v0, r), s));
        if (positions != null && field0.isPresent()) s.addValuePosition(positions, "/fields/start", -1, v0, field0.get());
        AstEvent.Value v1 = s.firstValue(r,1);
        java.util.Optional<TinyExpressionNeutralAST.Or> field1 = v1 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.Or) build(s.node(v1, r), s));
        if (positions != null && field1.isPresent()) s.addValuePosition(positions, "/fields/end", -1, v1, field1.get());
        AstEvent.Value v2 = s.firstValue(r,2);
        java.util.Optional<TinyExpressionNeutralAST.Or> field2 = v2 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.Or) build(s.node(v2, r), s));
        if (positions != null && field2.isPresent()) s.addValuePosition(positions, "/fields/step", -1, v2, field2.get());
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Slice(field0, field1, field2);
    }
    private static Object b21(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"name");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/name", -1, v0, field0);
        AstEvent.Value v1 = s.firstValue(r,1);
        java.util.Optional<TinyExpressionNeutralAST.Arguments> field1 = v1 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.Arguments) build(s.node(v1, r), s));
        if (positions != null && field1.isPresent()) s.addValuePosition(positions, "/fields/args", -1, v1, field1.get());
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.MemberCall(field0, field1);
    }
    private static Object b22(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"text");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/text", -1, v0, field0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Numeral(field0);
    }
    private static Object b23(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"text");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/text", -1, v0, field0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Text(field0);
    }
    private static Object b24(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"name");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/name", -1, v0, field0);
        AstEvent.Value v1 = s.firstValue(r,1);
        java.util.Optional<TinyExpressionNeutralAST.TypeRef> field1 = v1 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.TypeRef) build(s.node(v1, r), s));
        if (positions != null && field1.isPresent()) s.addValuePosition(positions, "/fields/type", -1, v1, field1.get());
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Variable(field0, field1);
    }
    private static Object b25(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"name");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/name", -1, v0, field0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Cast(field0);
    }
    private static Object b26(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"value");
        TinyExpressionNeutralAST.Or field0 = s.present((TinyExpressionNeutralAST.Or) build(s.node(v0, r), s), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/value", -1, v0, field0);
        AstEvent.Value v1 = s.firstValue(r,1);
        java.util.Optional<TinyExpressionNeutralAST.Or> field1 = v1 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.Or) build(s.node(v1, r), s));
        if (positions != null && field1.isPresent()) s.addValuePosition(positions, "/fields/thenExpr", -1, v1, field1.get());
        AstEvent.Value v2 = s.firstValue(r,2);
        java.util.Optional<TinyExpressionNeutralAST.Or> field2 = v2 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.Or) build(s.node(v2, r), s));
        if (positions != null && field2.isPresent()) s.addValuePosition(positions, "/fields/elseExpr", -1, v2, field2.get());
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Paren(field0, field1, field2);
    }
    private static Object b27(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"condition");
        TinyExpressionNeutralAST.Or field0 = s.present((TinyExpressionNeutralAST.Or) build(s.node(v0, r), s), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/condition", -1, v0, field0);
        AstEvent.Value v1 = s.scalarValue(r,1,"thenExpr");
        TinyExpressionNeutralAST.Or field1 = s.present((TinyExpressionNeutralAST.Or) build(s.node(v1, r), s), v1);
        if (positions != null) s.addValuePosition(positions, "/fields/thenExpr", -1, v1, field1);
        AstEvent.Value v2 = s.scalarValue(r,2,"elseExpr");
        TinyExpressionNeutralAST.Or field2 = s.present((TinyExpressionNeutralAST.Or) build(s.node(v2, r), s), v2);
        if (positions != null) s.addValuePosition(positions, "/fields/elseExpr", -1, v2, field2);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.If(field0, field1, field2);
    }
    private static Object b28(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        List<AstEvent.Value> l0 = s.fieldValues(r,0);
        Object[] a0 = l0.isEmpty() ? null : new Object[l0.size()]; int k0 = 0;
        for (int i = 0, n = l0.size(); i < n; i++) {
            AstEvent.Value v = l0.get(i);
            Object x = (TinyExpressionNeutralAST.Case) build(s.node(v, r), s);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/cases", k0, v, x);
                a0[k0++] = x;
            }
        }
        java.util.List<TinyExpressionNeutralAST.Case> field0 = s.listOf(a0, k0);
        AstEvent.Value v1 = s.scalarValue(r,1,"defaultCase");
        TinyExpressionNeutralAST.Default field1 = s.present((TinyExpressionNeutralAST.Default) build(s.node(v1, r), s), v1);
        if (positions != null) s.addValuePosition(positions, "/fields/defaultCase", -1, v1, field1);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Match(field0, field1);
    }
    private static Object b29(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"condition");
        TinyExpressionNeutralAST.Or field0 = s.present((TinyExpressionNeutralAST.Or) build(s.node(v0, r), s), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/condition", -1, v0, field0);
        AstEvent.Value v1 = s.scalarValue(r,1,"value");
        TinyExpressionNeutralAST.CaseValue field1 = s.present((TinyExpressionNeutralAST.CaseValue) build(s.node(v1, r), s), v1);
        if (positions != null) s.addValuePosition(positions, "/fields/value", -1, v1, field1);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Case(field0, field1);
    }
    private static Object b30(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"value");
        TinyExpressionNeutralAST.CaseValue field0 = s.present((TinyExpressionNeutralAST.CaseValue) build(s.node(v0, r), s), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/value", -1, v0, field0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Default(field0);
    }
    private static Object b31(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"value");
        TinyExpressionNeutralAST.Or field0 = s.present((TinyExpressionNeutralAST.Or) build(s.node(v0, r), s), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/value", -1, v0, field0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.CaseValue(field0);
    }
    private static Object b32(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"name");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/name", -1, v0, field0);
        AstEvent.Value v1 = s.firstValue(r,1);
        java.util.Optional<TinyExpressionNeutralAST.Arguments> field1 = v1 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.Arguments) build(s.node(v1, r), s));
        if (positions != null && field1.isPresent()) s.addValuePosition(positions, "/fields/args", -1, v1, field1.get());
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Function(field0, field1);
    }
    private static Object b33(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"text");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/text", -1, v0, field0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Name(field0);
    }
    private static Object b34(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.firstValue(r,0);
        java.util.Optional<java.lang.String> field0 = v0 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable(s.text(v0));
        if (positions != null && field0.isPresent()) s.addValuePosition(positions, "/fields/type", -1, v0, field0.get());
        AstEvent.Value v1 = s.firstValue(r,1);
        java.util.Optional<TinyExpressionNeutralAST.QualifiedName> field1 = v1 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.QualifiedName) build(s.node(v1, r), s));
        if (positions != null && field1.isPresent()) s.addValuePosition(positions, "/fields/className", -1, v1, field1.get());
        AstEvent.Value v2 = s.scalarValue(r,2,"name");
        java.lang.String field2 = s.present(s.text(v2), v2);
        if (positions != null) s.addValuePosition(positions, "/fields/name", -1, v2, field2);
        AstEvent.Value v3 = s.firstValue(r,3);
        java.util.Optional<TinyExpressionNeutralAST.Arguments> field3 = v3 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.Arguments) build(s.node(v3, r), s));
        if (positions != null && field3.isPresent()) s.addValuePosition(positions, "/fields/args", -1, v3, field3.get());
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.External(field0, field1, field2, field3);
    }
    private static Object b35(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"head");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/head", -1, v0, field0);
        List<AstEvent.Value> l1 = s.fieldValues(r,1);
        Object[] a1 = l1.isEmpty() ? null : new Object[l1.size()]; int k1 = 0;
        for (int i = 0, n = l1.size(); i < n; i++) {
            AstEvent.Value v = l1.get(i);
            Object x = s.text(v);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/tail", k1, v, x);
                a1[k1++] = x;
            }
        }
        java.util.List<java.lang.String> field1 = s.listOf(a1, k1);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.QualifiedName(field0, field1);
    }
    private static Object b36(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"name");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/name", -1, v0, field0);
        AstEvent.Value v1 = s.firstValue(r,1);
        java.util.Optional<TinyExpressionNeutralAST.Arguments> field1 = v1 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.Arguments) build(s.node(v1, r), s));
        if (positions != null && field1.isPresent()) s.addValuePosition(positions, "/fields/args", -1, v1, field1.get());
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Call(field0, field1);
    }
    private static Object b37(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        List<AstEvent.Value> l0 = s.fieldValues(r,0);
        Object[] a0 = l0.isEmpty() ? null : new Object[l0.size()]; int k0 = 0;
        for (int i = 0, n = l0.size(); i < n; i++) {
            AstEvent.Value v = l0.get(i);
            Object x = (TinyExpressionNeutralAST.Argument) build(s.node(v, r), s);
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/values", k0, v, x);
                a0[k0++] = x;
            }
        }
        java.util.List<TinyExpressionNeutralAST.Argument> field0 = s.listOf(a0, k0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Arguments(field0);
    }
    private static Object b38(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"value");
        TinyExpressionNeutralAST.Or field0 = s.present((TinyExpressionNeutralAST.Or) build(s.node(v0, r), s), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/value", -1, v0, field0);
        AstEvent.Value v1 = s.firstValue(r,1);
        java.util.Optional<TinyExpressionNeutralAST.Or> field1 = v1 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.Or) build(s.node(v1, r), s));
        if (positions != null && field1.isPresent()) s.addValuePosition(positions, "/fields/thenExpr", -1, v1, field1.get());
        AstEvent.Value v2 = s.firstValue(r,2);
        java.util.Optional<TinyExpressionNeutralAST.Or> field2 = v2 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.Or) build(s.node(v2, r), s));
        if (positions != null && field2.isPresent()) s.addValuePosition(positions, "/fields/elseExpr", -1, v2, field2.get());
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Argument(field0, field1, field2);
    }
    private static Match parseFormula_0(Session s, Frame f) {
        return s.rule(f, 0, 354, false, false, TinyExpressionNeutralParser::e0, "recipe:Formula", null, "construct", K2, K3, false, K4, false, K5);
    }
    private static Match parseCodeBlock_1(Session s, Frame f) {
        return s.rule(f, 1, 355, false, false, TinyExpressionNeutralParser::e13, "recipe:CodeBlock", null, "construct", K6, K3, false, K4, false, K7);
    }
    private static Match parseImportDeclaration_2(Session s, Frame f) {
        return s.rule(f, 2, 356, false, false, TinyExpressionNeutralParser::e21, "recipe:ImportDeclaration", null, "construct", K8, K3, false, K4, false, K9);
    }
    private static Match parseClassName_3(Session s, Frame f) {
        return s.rule(f, 3, 357, false, false, TinyExpressionNeutralParser::e31, "recipe:ClassName", null, "construct", K10, K3, false, K4, false, K11);
    }
    private static Match parseTypeRef_4(Session s, Frame f) {
        return s.rule(f, 4, 358, false, false, TinyExpressionNeutralParser::e37, "recipe:TypeRef", null, "construct", K12, K3, false, K4, false, K13);
    }
    private static Match parseVariableDeclaration_5(Session s, Frame f) {
        return s.rule(f, 5, 359, false, false, TinyExpressionNeutralParser::e41, "recipe:VariableDeclaration", null, "construct", K14, K3, false, K4, false, K15);
    }
    private static Match parseDescription_6(Session s, Frame f) {
        return s.rule(f, 6, 360, false, false, TinyExpressionNeutralParser::e59, null, null, null, K16, K3, false, K4, false, K17);
    }
    private static Match parseOnlyIfAbsent_7(Session s, Frame f) {
        return s.rule(f, 7, 361, false, false, TinyExpressionNeutralParser::e63, "recipe:OnlyIfAbsent", null, "construct", K16, K3, false, K4, false, K18);
    }
    private static Match parseAnnotation_8(Session s, Frame f) {
        return s.rule(f, 8, 362, false, false, TinyExpressionNeutralParser::e67, "recipe:Annotation", null, "construct", K19, K3, false, K4, false, K20);
    }
    private static Match parseAnnotationParameter_9(Session s, Frame f) {
        return s.rule(f, 9, 363, false, false, TinyExpressionNeutralParser::e79, "recipe:AnnotationParameter", null, "construct", K21, K3, false, K4, false, K22);
    }
    private static Match parseMethodDeclaration_10(Session s, Frame f) {
        return s.rule(f, 10, 364, false, false, TinyExpressionNeutralParser::e83, "recipe:MethodDeclaration", null, "construct", K23, K3, false, K4, false, K24);
    }
    private static Match parseMethodParameters_11(Session s, Frame f) {
        return s.rule(f, 11, 365, false, false, TinyExpressionNeutralParser::e93, "recipe:MethodParameters", null, "construct", K25, K3, false, K4, false, K26);
    }
    private static Match parseMethodParameter_12(Session s, Frame f) {
        return s.rule(f, 12, 366, false, false, TinyExpressionNeutralParser::e99, "recipe:MethodParameter", null, "construct", K27, K3, false, K4, false, K28);
    }
    private static Match parseExpression_13(Session s, Frame f) {
        return s.rule(f, 13, 367, true, true, TinyExpressionNeutralParser::e106, "recipe:Expression", null, "assocLists", K29, K3, false, K4, false, K30);
    }
    private static Match parseAnd_14(Session s, Frame f) {
        return s.rule(f, 14, 368, true, true, TinyExpressionNeutralParser::e112, "recipe:And", null, "assocLists", K31, K3, false, K4, false, K32);
    }
    private static Match parseXor_15(Session s, Frame f) {
        return s.rule(f, 15, 369, true, true, TinyExpressionNeutralParser::e118, "recipe:Xor", null, "assocLists", K33, K3, false, K4, false, K34);
    }
    private static Match parseComparison_16(Session s, Frame f) {
        return s.rule(f, 16, 370, true, true, TinyExpressionNeutralParser::e124, "recipe:Comparison", null, "construct", K35, K3, false, K4, false, K36);
    }
    private static Match parseCompareOp_17(Session s, Frame f) {
        return s.rule(f, 17, 371, false, false, TinyExpressionNeutralParser::e130, null, null, null, K16, K3, false, K4, false, K37);
    }
    private static Match parseMembership_18(Session s, Frame f) {
        return s.rule(f, 18, 372, true, true, TinyExpressionNeutralParser::e137, "recipe:Membership", null, "construct", K38, K3, false, K4, false, K39);
    }
    private static Match parseAdditive_19(Session s, Frame f) {
        return s.rule(f, 19, 373, true, true, TinyExpressionNeutralParser::e145, "recipe:Additive", null, "assocLists", K40, K3, false, K4, false, K41);
    }
    private static Match parseAddOp_20(Session s, Frame f) {
        return s.rule(f, 20, 374, false, false, TinyExpressionNeutralParser::e151, null, null, null, K16, K3, false, K4, false, K42);
    }
    private static Match parseMultiplicative_21(Session s, Frame f) {
        return s.rule(f, 21, 375, true, true, TinyExpressionNeutralParser::e154, "recipe:Multiplicative", null, "assocLists", K43, K3, false, K4, false, K44);
    }
    private static Match parseMulOp_22(Session s, Frame f) {
        return s.rule(f, 22, 376, false, false, TinyExpressionNeutralParser::e160, null, null, null, K16, K3, false, K4, false, K45);
    }
    private static Match parsePostfix_23(Session s, Frame f) {
        return s.rule(f, 23, 377, true, true, TinyExpressionNeutralParser::e163, "recipe:Postfix", null, "construct", K46, K3, false, K4, false, K47);
    }
    private static Match parseSuffix_24(Session s, Frame f) {
        return s.rule(f, 24, 378, true, true, TinyExpressionNeutralParser::e167, null, null, null, K16, K3, false, K4, false, K48);
    }
    private static Match parseSlice_25(Session s, Frame f) {
        return s.rule(f, 25, 379, true, true, TinyExpressionNeutralParser::e170, "recipe:Slice", null, "construct", K49, K3, false, K4, false, K50);
    }
    private static Match parseMemberCall_26(Session s, Frame f) {
        return s.rule(f, 26, 380, true, true, TinyExpressionNeutralParser::e182, "recipe:MemberCall", null, "construct", K51, K3, false, K4, false, K52);
    }
    private static Match parsePrimary_27(Session s, Frame f) {
        return s.rule(f, 27, 381, true, true, TinyExpressionNeutralParser::e188, null, null, null, K16, K3, false, K4, false, K53);
    }
    private static Match parseNumeral_28(Session s, Frame f) {
        return s.rule(f, 28, 382, false, false, TinyExpressionNeutralParser::e200, "recipe:Numeral", null, "construct", K54, K3, false, K4, false, K55);
    }
    private static Match parseText_29(Session s, Frame f) {
        return s.rule(f, 29, 383, false, false, TinyExpressionNeutralParser::e202, "recipe:Text", null, "construct", K56, K3, false, K4, false, K57);
    }
    private static Match parseVariable_30(Session s, Frame f) {
        return s.rule(f, 30, 384, true, true, TinyExpressionNeutralParser::e204, "recipe:Variable", null, "construct", K58, K3, false, K4, false, K28);
    }
    private static Match parseCast_31(Session s, Frame f) {
        return s.rule(f, 31, 385, false, false, TinyExpressionNeutralParser::e209, "recipe:Cast", null, "construct", K59, K3, false, K4, false, K60);
    }
    private static Match parseParen_32(Session s, Frame f) {
        return s.rule(f, 32, 386, true, true, TinyExpressionNeutralParser::e218, "recipe:Paren", null, "construct", K61, K3, false, K4, false, K52);
    }
    private static Match parseIf_33(Session s, Frame f) {
        return s.rule(f, 33, 387, true, true, TinyExpressionNeutralParser::e228, "recipe:If", null, "construct", K62, K3, false, K4, false, K63);
    }
    private static Match parseMatch_34(Session s, Frame f) {
        return s.rule(f, 34, 388, true, true, TinyExpressionNeutralParser::e240, "recipe:Match", null, "construct", K64, K3, false, K4, false, K65);
    }
    private static Match parseCase_35(Session s, Frame f) {
        return s.rule(f, 35, 389, true, true, TinyExpressionNeutralParser::e251, "recipe:Case", null, "construct", K66, K3, false, K4, false, K67);
    }
    private static Match parseDefault_36(Session s, Frame f) {
        return s.rule(f, 36, 390, true, true, TinyExpressionNeutralParser::e255, "recipe:Default", null, "construct", K68, K3, false, K4, false, K69);
    }
    private static Match parseCaseValue_37(Session s, Frame f) {
        return s.rule(f, 37, 391, true, true, TinyExpressionNeutralParser::e259, "recipe:CaseValue", null, "construct", K70, K3, false, K4, false, K71);
    }
    private static Match parseFunction_38(Session s, Frame f) {
        return s.rule(f, 38, 392, true, true, TinyExpressionNeutralParser::e261, "recipe:Function", null, "construct", K72, K3, false, K4, false, K52);
    }
    private static Match parseName_39(Session s, Frame f) {
        return s.rule(f, 39, 393, false, false, TinyExpressionNeutralParser::e267, "recipe:Name", null, "construct", K73, K3, false, K4, false, K74);
    }
    private static Match parseExternal_40(Session s, Frame f) {
        return s.rule(f, 40, 394, true, true, TinyExpressionNeutralParser::e272, "recipe:External", null, "construct", K75, K3, false, K4, false, K76);
    }
    private static Match parseCalleeClassName_41(Session s, Frame f) {
        return s.rule(f, 41, 395, false, false, TinyExpressionNeutralParser::e321, "recipe:CalleeClassName", null, "construct", K77, K3, false, K4, false, K78);
    }
    private static Match parseCall_42(Session s, Frame f) {
        return s.rule(f, 42, 396, true, true, TinyExpressionNeutralParser::e327, "recipe:Call", null, "construct", K79, K3, false, K4, false, K80);
    }
    private static Match parseArguments_43(Session s, Frame f) {
        return s.rule(f, 43, 397, true, true, TinyExpressionNeutralParser::e340, "recipe:Arguments", null, "construct", K81, K3, false, K4, false, K82);
    }
    private static Match parseArgument_44(Session s, Frame f) {
        return s.rule(f, 44, 398, true, true, TinyExpressionNeutralParser::e346, "recipe:Argument", null, "construct", K83, K3, false, K4, false, K84);
    }
    private static Match e0(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e0M(s, f) : e0C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e0M : TinyExpressionNeutralParser::e0C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2495:2679:body/seq", false, false, "node", true, K4);
    }
    private static Match e0C(Session s, Frame f) {
        return s.sequence(f, K90, K89);
    }
    private static Match e0M(Session s, Frame f) {
        return s.sequence(f, K90, K89);
    }
    private static Match e1(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e1M(s, f) : e1C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e1M : TinyExpressionNeutralParser::e1C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2495:2520:body/0/repeat", true, false, "node", true, K91);
    }
    private static Match e1C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e2, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e1M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e2, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e2(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e2M(s, f) : e2C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e2M : TinyExpressionNeutralParser::e2C, K92, K93, K94, K95, K95, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2497:2506:body/0/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e2C(Session s, Frame f) {
        return parseCodeBlock_1(s, f);
    }
    private static Match e2M(Session s, Frame f) {
        return parseCodeBlock_1(s, f);
    }
    private static Match e3(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e3M(s, f) : e3C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e3M : TinyExpressionNeutralParser::e3C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2521:2551:body/1/repeat", true, false, "node", true, K91);
    }
    private static Match e3C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e4, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e3M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e4, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e4(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e4M(s, f) : e4C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e4M : TinyExpressionNeutralParser::e4C, K97, K98, K94, K95, K95, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2523:2540:body/1/0/ruleRef", false, false, "node", false, K9);
    }
    private static Match e4C(Session s, Frame f) {
        return parseImportDeclaration_2(s, f);
    }
    private static Match e4M(Session s, Frame f) {
        return parseImportDeclaration_2(s, f);
    }
    private static Match e5(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e5M(s, f) : e5C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e5M : TinyExpressionNeutralParser::e5C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2552:2589:body/2/repeat", true, false, "node", true, K91);
    }
    private static Match e5C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e6, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e5M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e6, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e6(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e6M(s, f) : e6C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e6M : TinyExpressionNeutralParser::e6C, K99, K100, K94, K95, K95, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2554:2573:body/2/0/ruleRef", false, false, "node", false, K101);
    }
    private static Match e6C(Session s, Frame f) {
        return parseVariableDeclaration_5(s, f);
    }
    private static Match e6M(Session s, Frame f) {
        return parseVariableDeclaration_5(s, f);
    }
    private static Match e7(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e7M(s, f) : e7C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e7M : TinyExpressionNeutralParser::e7C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2594:2621:body/3/repeat", true, false, "node", true, K91);
    }
    private static Match e7C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e8, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e7M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e8, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e8(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e8M(s, f) : e8C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e8M : TinyExpressionNeutralParser::e8C, K102, K103, K94, K95, K95, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2596:2606:body/3/0/ruleRef", false, false, "node", false, K20);
    }
    private static Match e8C(Session s, Frame f) {
        return parseAnnotation_8(s, f);
    }
    private static Match e8M(Session s, Frame f) {
        return parseAnnotation_8(s, f);
    }
    private static Match e9(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e9M(s, f) : e9C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e9M : TinyExpressionNeutralParser::e9C, K104, K105, K94, K95, K95, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2622:2632:body/4/ruleRef", false, false, "node", false, K96);
    }
    private static Match e9C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e9M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e10(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e10M(s, f) : e10C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e10M : TinyExpressionNeutralParser::e10C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2645:2675:body/5/repeat", true, false, "node", true, K91);
    }
    private static Match e10C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e11, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e10M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e11, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e11(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e11M(s, f) : e11C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e11M : TinyExpressionNeutralParser::e11C, K106, K107, K94, K95, K95, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2647:2664:body/5/0/ruleRef", false, false, "node", false, K24);
    }
    private static Match e11C(Session s, Frame f) {
        return parseMethodDeclaration_10(s, f);
    }
    private static Match e11M(Session s, Frame f) {
        return parseMethodDeclaration_10(s, f);
    }
    private static Match e12(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e12M(s, f) : e12C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e12M : TinyExpressionNeutralParser::e12C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2676:2679:body/6/tokenRef", false, true, "text", false, K108);
    }
    private static Match e12C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K109,K110);
    }
    private static Match e12M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K109,K110);
    }
    private static Match e13(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e13M(s, f) : e13C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e13M : TinyExpressionNeutralParser::e13C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2738:2789:body/seq", false, false, "text", false, K4);
    }
    private static Match e13C(Session s, Frame f) {
        return s.sequence(f, K113, K112);
    }
    private static Match e13M(Session s, Frame f) {
        return s.sequence(f, K113, K112);
    }
    private static Match e14(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e14M(s, f) : e14C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e14M : TinyExpressionNeutralParser::e14C, K114, K115, K94, K95, K95, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2738:2789:body/0/group", false, false, "text", false, K116);
    }
    private static Match e14C(Session s, Frame f) {
        return e15(s, f);
    }
    private static Match e14M(Session s, Frame f) {
        return e15(s, f);
    }
    private static Match e15(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e15M(s, f) : e15C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e15M : TinyExpressionNeutralParser::e15C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2740:2787:body/0/0/choice", false, false, "text", false, K117);
    }
    private static Match e15C(Session s, Frame f) {
        return s.choice(f,K118,false,null,false);
    }
    private static Match e15M(Session s, Frame f) {
        return s.choice(f,K118,false,null,false);
    }
    private static Match e16(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e16M(s, f) : e16C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e16M : TinyExpressionNeutralParser::e16C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2740:2755:body/0/0/0/tokenRef", false, true, "text", false, K119);
    }
    private static Match e16C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K120,K121);
    }
    private static Match e16M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K120,K121);
    }
    private static Match e17(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e17M(s, f) : e17C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e17M : TinyExpressionNeutralParser::e17C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2758:2787:body/0/0/1/seq", false, false, "text", true, K4);
    }
    private static Match e17C(Session s, Frame f) {
        return s.sequence(f, K124, K123);
    }
    private static Match e17M(Session s, Frame f) {
        return s.sequence(f, K124, K123);
    }
    private static Match e18(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e18M(s, f) : e18C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e18M : TinyExpressionNeutralParser::e18C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2758:2768:body/0/0/1/0/tokenRef", false, true, "text", false, K125);
    }
    private static Match e18C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K126,K127);
    }
    private static Match e18M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K126,K127);
    }
    private static Match e19(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e19M(s, f) : e19C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e19M : TinyExpressionNeutralParser::e19C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2769:2778:body/0/0/1/1/tokenRef", false, true, "text", false, K128);
    }
    private static Match e19C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K129,K130);
    }
    private static Match e19M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K129,K130);
    }
    private static Match e20(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e20M(s, f) : e20C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e20M : TinyExpressionNeutralParser::e20C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2779:2787:body/0/0/1/2/tokenRef", false, true, "text", false, K131);
    }
    private static Match e20C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K132,K133);
    }
    private static Match e20M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K132,K133);
    }
    private static Match e21(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e21M(s, f) : e21C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e21M : TinyExpressionNeutralParser::e21C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2879:2962:body/seq", false, false, "node", false, K4);
    }
    private static Match e21C(Session s, Frame f) {
        return s.sequence(f, K136, K135);
    }
    private static Match e21M(Session s, Frame f) {
        return s.sequence(f, K136, K135);
    }
    private static Match e22(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e22M(s, f) : e22C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e22M : TinyExpressionNeutralParser::e22C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2879:2887:body/0/literal", false, true, "text", false, K137);
    }
    private static Match e22C(Session s, Frame f) {
        return s.literal(f, "import", true, false, K138);
    }
    private static Match e22M(Session s, Frame f) {
        return s.literal(f, "import", true, false, K138);
    }
    private static Match e23(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e23M(s, f) : e23C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e23M : TinyExpressionNeutralParser::e23C, K139, K140, K94, K95, K95, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2888:2897:body/1/ruleRef", false, false, "node", false, K96);
    }
    private static Match e23C(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e23M(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e24(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e24M(s, f) : e24C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e24M : TinyExpressionNeutralParser::e24C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2909:2935:body/2/optional", true, false, "text", false, K141);
    }
    private static Match e24C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e25);
    }
    private static Match e24M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e25);
    }
    private static Match e25(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e25M(s, f) : e25C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e25M : TinyExpressionNeutralParser::e25C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2911:2925:body/2/0/seq", false, false, "text", false, K141);
    }
    private static Match e25C(Session s, Frame f) {
        return s.sequence(f, K144, K143);
    }
    private static Match e25M(Session s, Frame f) {
        return s.sequence(f, K144, K143);
    }
    private static Match e26(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e26M(s, f) : e26C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e26M : TinyExpressionNeutralParser::e26C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2911:2914:body/2/0/0/literal", false, true, "text", false, K141);
    }
    private static Match e26C(Session s, Frame f) {
        return s.literal(f, "#", true, false, K145);
    }
    private static Match e26M(Session s, Frame f) {
        return s.literal(f, "#", true, false, K145);
    }
    private static Match e27(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e27M(s, f) : e27C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e27M : TinyExpressionNeutralParser::e27C, K146, K147, K94, K95, K95, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2915:2925:body/2/0/1/tokenRef", false, true, "text", false, K148);
    }
    private static Match e27C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e27M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e28(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e28M(s, f) : e28C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e28M : TinyExpressionNeutralParser::e28C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2936:2940:body/3/literal", false, true, "text", false, K151);
    }
    private static Match e28C(Session s, Frame f) {
        return s.literal(f, "as", true, false, K152);
    }
    private static Match e28M(Session s, Frame f) {
        return s.literal(f, "as", true, false, K152);
    }
    private static Match e29(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e29M(s, f) : e29C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e29M : TinyExpressionNeutralParser::e29C, K153, K154, K94, K95, K95, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2941:2951:body/4/tokenRef", false, true, "text", false, K148);
    }
    private static Match e29C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e29M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e30(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e30M(s, f) : e30C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e30M : TinyExpressionNeutralParser::e30C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2959:2962:body/5/literal", false, true, "text", false, K155);
    }
    private static Match e30C(Session s, Frame f) {
        return s.literal(f, ";", true, false, K156);
    }
    private static Match e30M(Session s, Frame f) {
        return s.literal(f, ";", true, false, K156);
    }
    private static Match e31(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e31M(s, f) : e31C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e31M : TinyExpressionNeutralParser::e31C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::ClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3029:3070:body/seq", false, false, "text", false, K4);
    }
    private static Match e31C(Session s, Frame f) {
        return s.sequence(f, K157, K143);
    }
    private static Match e31M(Session s, Frame f) {
        return s.sequence(f, K157, K143);
    }
    private static Match e32(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e32M(s, f) : e32C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e32M : TinyExpressionNeutralParser::e32C, K158, K159, K94, K95, K95, "TinyExpressionNeutral::ClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3029:3039:body/0/tokenRef", false, true, "text", false, K148);
    }
    private static Match e32C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e32M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e33(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e33M(s, f) : e33C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e33M : TinyExpressionNeutralParser::e33C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::ClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3046:3070:body/1/repeat", true, false, "text", false, K160);
    }
    private static Match e33C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e34, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e33M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e34, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e34(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e34M(s, f) : e34C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e34M : TinyExpressionNeutralParser::e34C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::ClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3048:3062:body/1/0/seq", false, false, "text", false, K160);
    }
    private static Match e34C(Session s, Frame f) {
        return s.sequence(f, K161, K143);
    }
    private static Match e34M(Session s, Frame f) {
        return s.sequence(f, K161, K143);
    }
    private static Match e35(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e35M(s, f) : e35C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e35M : TinyExpressionNeutralParser::e35C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::ClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3048:3051:body/1/0/0/literal", false, true, "text", false, K160);
    }
    private static Match e35C(Session s, Frame f) {
        return s.literal(f, ".", true, false, K162);
    }
    private static Match e35M(Session s, Frame f) {
        return s.literal(f, ".", true, false, K162);
    }
    private static Match e36(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e36M(s, f) : e36C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e36M : TinyExpressionNeutralParser::e36C, K163, K164, K94, K95, K95, "TinyExpressionNeutral::ClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3052:3062:body/1/0/1/tokenRef", false, true, "text", false, K148);
    }
    private static Match e36C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e36M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e37(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e37M(s, f) : e37C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e37M : TinyExpressionNeutralParser::e37C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::TypeRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3133:3159:body/seq", false, false, "text", false, K4);
    }
    private static Match e37C(Session s, Frame f) {
        return s.sequence(f, K165, K143);
    }
    private static Match e37M(Session s, Frame f) {
        return s.sequence(f, K165, K143);
    }
    private static Match e38(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e38M(s, f) : e38C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e38M : TinyExpressionNeutralParser::e38C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::TypeRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3133:3149:body/0/optional", true, false, "text", false, K166);
    }
    private static Match e38C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e39);
    }
    private static Match e38M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e39);
    }
    private static Match e39(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e39M(s, f) : e39C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e39M : TinyExpressionNeutralParser::e39C, K167, K168, K94, K95, K95, "TinyExpressionNeutral::TypeRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3135:3137:body/0/0/tokenRef", false, true, "text", false, K169);
    }
    private static Match e39C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K170,K171);
    }
    private static Match e39M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K170,K171);
    }
    private static Match e40(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e40M(s, f) : e40C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e40M : TinyExpressionNeutralParser::e40C, K172, K173, K94, K95, K95, "TinyExpressionNeutral::TypeRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3150:3159:body/1/tokenRef", false, true, "text", false, K174);
    }
    private static Match e40C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K175,K176);
    }
    private static Match e40M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K175,K176);
    }
    private static Match e41(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e41M(s, f) : e41C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e41M : TinyExpressionNeutralParser::e41C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3314:3479:body/seq", false, false, "node", true, K4);
    }
    private static Match e41C(Session s, Frame f) {
        return s.sequence(f, K177, K89);
    }
    private static Match e41M(Session s, Frame f) {
        return s.sequence(f, K177, K89);
    }
    private static Match e42(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e42M(s, f) : e42C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e42M : TinyExpressionNeutralParser::e42C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3314:3336:body/0/group", false, false, "text", true, K178);
    }
    private static Match e42C(Session s, Frame f) {
        return e43(s, f);
    }
    private static Match e42M(Session s, Frame f) {
        return e43(s, f);
    }
    private static Match e43(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e43M(s, f) : e43C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e43M : TinyExpressionNeutralParser::e43C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3316:3334:body/0/0/choice", false, false, "text", false, K178);
    }
    private static Match e43C(Session s, Frame f) {
        return s.choice(f,K179,false,null,false);
    }
    private static Match e43M(Session s, Frame f) {
        return s.choice(f,K179,false,null,false);
    }
    private static Match e44(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e44M(s, f) : e44C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e44M : TinyExpressionNeutralParser::e44C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3316:3326:body/0/0/0/literal", false, true, "text", false, K180);
    }
    private static Match e44C(Session s, Frame f) {
        return s.literal(f, "variable", true, false, K181);
    }
    private static Match e44M(Session s, Frame f) {
        return s.literal(f, "variable", true, false, K181);
    }
    private static Match e45(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e45M(s, f) : e45C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e45M : TinyExpressionNeutralParser::e45C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3329:3334:body/0/0/1/literal", false, true, "text", false, K182);
    }
    private static Match e45C(Session s, Frame f) {
        return s.literal(f, "var", true, false, K183);
    }
    private static Match e45M(Session s, Frame f) {
        return s.literal(f, "var", true, false, K183);
    }
    private static Match e46(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e46M(s, f) : e46C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e46M : TinyExpressionNeutralParser::e46C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3337:3340:body/1/literal", false, true, "text", false, K28);
    }
    private static Match e46C(Session s, Frame f) {
        return s.literal(f, "$", true, false, K184);
    }
    private static Match e46M(Session s, Frame f) {
        return s.literal(f, "$", true, false, K184);
    }
    private static Match e47(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e47M(s, f) : e47C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e47M : TinyExpressionNeutralParser::e47C, K185, K173, K94, K95, K95, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3341:3351:body/2/tokenRef", false, true, "text", false, K148);
    }
    private static Match e47C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e47M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e48(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e48M(s, f) : e48C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e48M : TinyExpressionNeutralParser::e48C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3358:3375:body/3/optional", true, false, "node", false, K166);
    }
    private static Match e48C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e49);
    }
    private static Match e48M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e49);
    }
    private static Match e49(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e49M(s, f) : e49C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e49M : TinyExpressionNeutralParser::e49C, K186, K187, K94, K95, K95, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3360:3367:body/3/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e49C(Session s, Frame f) {
        return parseTypeRef_4(s, f);
    }
    private static Match e49M(Session s, Frame f) {
        return parseTypeRef_4(s, f);
    }
    private static Match e50(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e50M(s, f) : e50C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e50M : TinyExpressionNeutralParser::e50C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3380:3438:body/4/optional", true, false, "node", true, K188);
    }
    private static Match e50C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e51);
    }
    private static Match e50M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e51);
    }
    private static Match e51(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e51M(s, f) : e51C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e51M : TinyExpressionNeutralParser::e51C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3382:3429:body/4/0/seq", false, false, "node", true, K188);
    }
    private static Match e51C(Session s, Frame f) {
        return s.sequence(f, K189, K123);
    }
    private static Match e51M(Session s, Frame f) {
        return s.sequence(f, K189, K123);
    }
    private static Match e52(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e52M(s, f) : e52C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e52M : TinyExpressionNeutralParser::e52C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3382:3387:body/4/0/0/literal", false, true, "text", false, K188);
    }
    private static Match e52C(Session s, Frame f) {
        return s.literal(f, "set", true, false, K190);
    }
    private static Match e52M(Session s, Frame f) {
        return s.literal(f, "set", true, false, K190);
    }
    private static Match e53(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e53M(s, f) : e53C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e53M : TinyExpressionNeutralParser::e53C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3388:3418:body/4/0/1/optional", true, false, "node", false, K166);
    }
    private static Match e53C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e54);
    }
    private static Match e53M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e54);
    }
    private static Match e54(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e54M(s, f) : e54C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e54M : TinyExpressionNeutralParser::e54C, K191, K192, K94, K95, K95, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3390:3402:body/4/0/1/0/ruleRef", false, false, "node", false, K18);
    }
    private static Match e54C(Session s, Frame f) {
        return parseOnlyIfAbsent_7(s, f);
    }
    private static Match e54M(Session s, Frame f) {
        return parseOnlyIfAbsent_7(s, f);
    }
    private static Match e55(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e55M(s, f) : e55C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e55M : TinyExpressionNeutralParser::e55C, K193, K194, K94, K95, K95, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3419:3429:body/4/0/2/ruleRef", false, false, "node", false, K96);
    }
    private static Match e55C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e55M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e56(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e56M(s, f) : e56C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e56M : TinyExpressionNeutralParser::e56C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3443:3471:body/5/optional", true, false, "text", false, K166);
    }
    private static Match e56C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e57);
    }
    private static Match e56M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e57);
    }
    private static Match e57(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e57M(s, f) : e57C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e57M : TinyExpressionNeutralParser::e57C, K195, K196, K94, K95, K95, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3445:3456:body/5/0/ruleRef", false, false, "text", false, K17);
    }
    private static Match e57C(Session s, Frame f) {
        return parseDescription_6(s, f);
    }
    private static Match e57M(Session s, Frame f) {
        return parseDescription_6(s, f);
    }
    private static Match e58(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e58M(s, f) : e58C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e58M : TinyExpressionNeutralParser::e58C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3476:3479:body/6/literal", false, true, "text", false, K155);
    }
    private static Match e58C(Session s, Frame f) {
        return s.literal(f, ";", true, false, K156);
    }
    private static Match e58M(Session s, Frame f) {
        return s.literal(f, ";", true, false, K156);
    }
    private static Match e59(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e59M(s, f) : e59C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e59M : TinyExpressionNeutralParser::e59C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Description", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3500:3524:body/seq", false, false, "text", false, K4);
    }
    private static Match e59C(Session s, Frame f) {
        return s.sequence(f, K197, K123);
    }
    private static Match e59M(Session s, Frame f) {
        return s.sequence(f, K197, K123);
    }
    private static Match e60(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e60M(s, f) : e60C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e60M : TinyExpressionNeutralParser::e60C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Description", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3500:3513:body/0/literal", false, true, "text", false, K198);
    }
    private static Match e60C(Session s, Frame f) {
        return s.literal(f, "description", true, false, K199);
    }
    private static Match e60M(Session s, Frame f) {
        return s.literal(f, "description", true, false, K199);
    }
    private static Match e61(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e61M(s, f) : e61C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e61M : TinyExpressionNeutralParser::e61C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Description", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3514:3517:body/1/literal", false, true, "text", false, K22);
    }
    private static Match e61C(Session s, Frame f) {
        return s.literal(f, "=", true, false, K200);
    }
    private static Match e61M(Session s, Frame f) {
        return s.literal(f, "=", true, false, K200);
    }
    private static Match e62(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e62M(s, f) : e62C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e62M : TinyExpressionNeutralParser::e62C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Description", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3518:3524:body/2/tokenRef", false, true, "text", false, K201);
    }
    private static Match e62C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K202,K203);
    }
    private static Match e62M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K202,K203);
    }
    private static Match e63(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e63M(s, f) : e63C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e63M : TinyExpressionNeutralParser::e63C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::OnlyIfAbsent", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3572:3591:body/seq", false, false, "text", false, K4);
    }
    private static Match e63C(Session s, Frame f) {
        return s.sequence(f, K204, K123);
    }
    private static Match e63M(Session s, Frame f) {
        return s.sequence(f, K204, K123);
    }
    private static Match e64(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e64M(s, f) : e64C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e64M : TinyExpressionNeutralParser::e64C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::OnlyIfAbsent", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3572:3576:body/0/literal", false, true, "text", false, K205);
    }
    private static Match e64C(Session s, Frame f) {
        return s.literal(f, "if", true, false, K206);
    }
    private static Match e64M(Session s, Frame f) {
        return s.literal(f, "if", true, false, K206);
    }
    private static Match e65(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e65M(s, f) : e65C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e65M : TinyExpressionNeutralParser::e65C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::OnlyIfAbsent", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3577:3582:body/1/literal", false, true, "text", false, K207);
    }
    private static Match e65C(Session s, Frame f) {
        return s.literal(f, "not", true, false, K208);
    }
    private static Match e65M(Session s, Frame f) {
        return s.literal(f, "not", true, false, K208);
    }
    private static Match e66(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e66M(s, f) : e66C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e66M : TinyExpressionNeutralParser::e66C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::OnlyIfAbsent", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3583:3591:body/2/literal", false, true, "text", false, K209);
    }
    private static Match e66C(Session s, Frame f) {
        return s.literal(f, "exists", true, false, K210);
    }
    private static Match e66M(Session s, Frame f) {
        return s.literal(f, "exists", true, false, K210);
    }
    private static Match e67(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e67M(s, f) : e67C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e67M : TinyExpressionNeutralParser::e67C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3662:3766:body/seq", false, false, "node", true, K4);
    }
    private static Match e67C(Session s, Frame f) {
        return s.sequence(f, K213, K212);
    }
    private static Match e67M(Session s, Frame f) {
        return s.sequence(f, K213, K212);
    }
    private static Match e68(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e68M(s, f) : e68C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e68M : TinyExpressionNeutralParser::e68C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3662:3665:body/0/literal", false, true, "text", false, K214);
    }
    private static Match e68C(Session s, Frame f) {
        return s.literal(f, "@", true, false, K215);
    }
    private static Match e68M(Session s, Frame f) {
        return s.literal(f, "@", true, false, K215);
    }
    private static Match e69(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e69M(s, f) : e69C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e69M : TinyExpressionNeutralParser::e69C, K216, K173, K94, K95, K95, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3666:3676:body/1/tokenRef", false, true, "text", false, K148);
    }
    private static Match e69C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e69M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e70(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e70M(s, f) : e70C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e70M : TinyExpressionNeutralParser::e70C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3683:3686:body/2/literal", false, true, "text", false, K217);
    }
    private static Match e70C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e70M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e71(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e71M(s, f) : e71C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e71M : TinyExpressionNeutralParser::e71C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3687:3762:body/3/optional", true, false, "node", true, K166);
    }
    private static Match e71C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e72);
    }
    private static Match e71M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e72);
    }
    private static Match e72(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e72M(s, f) : e72C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e72M : TinyExpressionNeutralParser::e72C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3689:3760:body/3/0/seq", false, false, "node", true, K4);
    }
    private static Match e72C(Session s, Frame f) {
        return s.sequence(f, K219, K143);
    }
    private static Match e72M(Session s, Frame f) {
        return s.sequence(f, K219, K143);
    }
    private static Match e73(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e73M(s, f) : e73C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e73M : TinyExpressionNeutralParser::e73C, K220, K221, K94, K95, K95, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3689:3708:body/3/0/0/ruleRef", false, false, "node", false, K22);
    }
    private static Match e73C(Session s, Frame f) {
        return parseAnnotationParameter_9(s, f);
    }
    private static Match e73M(Session s, Frame f) {
        return parseAnnotationParameter_9(s, f);
    }
    private static Match e74(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e74M(s, f) : e74C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e74M : TinyExpressionNeutralParser::e74C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3721:3760:body/3/0/1/repeat", true, false, "node", true, K222);
    }
    private static Match e74C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e75, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e74M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e75, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e75(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e75M(s, f) : e75C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e75M : TinyExpressionNeutralParser::e75C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3723:3746:body/3/0/1/0/seq", false, false, "node", false, K222);
    }
    private static Match e75C(Session s, Frame f) {
        return s.sequence(f, K223, K143);
    }
    private static Match e75M(Session s, Frame f) {
        return s.sequence(f, K223, K143);
    }
    private static Match e76(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e76M(s, f) : e76C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e76M : TinyExpressionNeutralParser::e76C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3723:3726:body/3/0/1/0/0/literal", false, true, "text", false, K222);
    }
    private static Match e76C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K224);
    }
    private static Match e76M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K224);
    }
    private static Match e77(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e77M(s, f) : e77C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e77M : TinyExpressionNeutralParser::e77C, K225, K221, K94, K95, K95, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3727:3746:body/3/0/1/0/1/ruleRef", false, false, "node", false, K22);
    }
    private static Match e77C(Session s, Frame f) {
        return parseAnnotationParameter_9(s, f);
    }
    private static Match e77M(Session s, Frame f) {
        return parseAnnotationParameter_9(s, f);
    }
    private static Match e78(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e78M(s, f) : e78C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e78M : TinyExpressionNeutralParser::e78C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3763:3766:body/4/literal", false, true, "text", false, K226);
    }
    private static Match e78C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e78M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e79(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e79M(s, f) : e79C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e79M : TinyExpressionNeutralParser::e79C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::AnnotationParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3849:3880:body/seq", false, false, "node", false, K4);
    }
    private static Match e79C(Session s, Frame f) {
        return s.sequence(f, K228, K123);
    }
    private static Match e79M(Session s, Frame f) {
        return s.sequence(f, K228, K123);
    }
    private static Match e80(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e80M(s, f) : e80C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e80M : TinyExpressionNeutralParser::e80C, K229, K173, K94, K95, K95, "TinyExpressionNeutral::AnnotationParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3849:3859:body/0/tokenRef", false, true, "text", false, K148);
    }
    private static Match e80C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e80M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e81(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e81M(s, f) : e81C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e81M : TinyExpressionNeutralParser::e81C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::AnnotationParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3866:3869:body/1/literal", false, true, "text", false, K22);
    }
    private static Match e81C(Session s, Frame f) {
        return s.literal(f, "=", true, false, K200);
    }
    private static Match e81M(Session s, Frame f) {
        return s.literal(f, "=", true, false, K200);
    }
    private static Match e82(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e82M(s, f) : e82C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e82M : TinyExpressionNeutralParser::e82C, K230, K194, K94, K95, K95, "TinyExpressionNeutral::AnnotationParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3870:3880:body/2/ruleRef", false, false, "node", false, K96);
    }
    private static Match e82C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e82M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e83(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e83M(s, f) : e83C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e83M : TinyExpressionNeutralParser::e83C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4016:4127:body/seq", false, false, "node", true, K4);
    }
    private static Match e83C(Session s, Frame f) {
        return s.sequence(f, K233, K232);
    }
    private static Match e83M(Session s, Frame f) {
        return s.sequence(f, K233, K232);
    }
    private static Match e84(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e84M(s, f) : e84C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e84M : TinyExpressionNeutralParser::e84C, K234, K187, K94, K95, K95, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4016:4032:body/0/tokenRef", false, true, "text", false, K235);
    }
    private static Match e84C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K236,K237);
    }
    private static Match e84M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K236,K237);
    }
    private static Match e85(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e85M(s, f) : e85C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e85M : TinyExpressionNeutralParser::e85C, K238, K173, K94, K95, K95, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4039:4049:body/1/tokenRef", false, true, "text", false, K148);
    }
    private static Match e85C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e85M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e86(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e86M(s, f) : e86C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e86M : TinyExpressionNeutralParser::e86C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4056:4059:body/2/literal", false, true, "text", false, K217);
    }
    private static Match e86C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e86M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e87(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e87M(s, f) : e87C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e87M : TinyExpressionNeutralParser::e87C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4060:4092:body/3/optional", true, false, "node", false, K166);
    }
    private static Match e87C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e88);
    }
    private static Match e87M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e88);
    }
    private static Match e88(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e88M(s, f) : e88C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e88M : TinyExpressionNeutralParser::e88C, K239, K221, K94, K95, K95, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4062:4078:body/3/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e88C(Session s, Frame f) {
        return parseMethodParameters_11(s, f);
    }
    private static Match e88M(Session s, Frame f) {
        return parseMethodParameters_11(s, f);
    }
    private static Match e89(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e89M(s, f) : e89C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e89M : TinyExpressionNeutralParser::e89C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4093:4096:body/4/literal", false, true, "text", false, K226);
    }
    private static Match e89C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e89M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e90(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e90M(s, f) : e90C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e90M : TinyExpressionNeutralParser::e90C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4097:4100:body/5/literal", false, true, "text", false, K240);
    }
    private static Match e90C(Session s, Frame f) {
        return s.literal(f, "{", true, false, K241);
    }
    private static Match e90M(Session s, Frame f) {
        return s.literal(f, "{", true, false, K241);
    }
    private static Match e91(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e91M(s, f) : e91C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e91M : TinyExpressionNeutralParser::e91C, K242, K105, K94, K95, K95, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4101:4111:body/6/ruleRef", false, false, "node", false, K96);
    }
    private static Match e91C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e91M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e92(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e92M(s, f) : e92C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e92M : TinyExpressionNeutralParser::e92C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4124:4127:body/7/literal", false, true, "text", false, K243);
    }
    private static Match e92C(Session s, Frame f) {
        return s.literal(f, "}", true, false, K244);
    }
    private static Match e92M(Session s, Frame f) {
        return s.literal(f, "}", true, false, K244);
    }
    private static Match e93(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e93M(s, f) : e93C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e93M : TinyExpressionNeutralParser::e93C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MethodParameters", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4200:4255:body/seq", false, false, "node", true, K4);
    }
    private static Match e93C(Session s, Frame f) {
        return s.sequence(f, K245, K143);
    }
    private static Match e93M(Session s, Frame f) {
        return s.sequence(f, K245, K143);
    }
    private static Match e94(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e94M(s, f) : e94C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e94M : TinyExpressionNeutralParser::e94C, K246, K247, K94, K95, K95, "TinyExpressionNeutral::MethodParameters", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4200:4215:body/0/ruleRef", false, false, "node", false, K28);
    }
    private static Match e94C(Session s, Frame f) {
        return parseMethodParameter_12(s, f);
    }
    private static Match e94M(Session s, Frame f) {
        return parseMethodParameter_12(s, f);
    }
    private static Match e95(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e95M(s, f) : e95C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e95M : TinyExpressionNeutralParser::e95C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MethodParameters", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4224:4255:body/1/repeat", true, false, "node", true, K222);
    }
    private static Match e95C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e96, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e95M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e96, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e96(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e96M(s, f) : e96C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e96M : TinyExpressionNeutralParser::e96C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MethodParameters", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4226:4245:body/1/0/seq", false, false, "node", false, K222);
    }
    private static Match e96C(Session s, Frame f) {
        return s.sequence(f, K248, K143);
    }
    private static Match e96M(Session s, Frame f) {
        return s.sequence(f, K248, K143);
    }
    private static Match e97(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e97M(s, f) : e97C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e97M : TinyExpressionNeutralParser::e97C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MethodParameters", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4226:4229:body/1/0/0/literal", false, true, "text", false, K222);
    }
    private static Match e97C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K224);
    }
    private static Match e97M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K224);
    }
    private static Match e98(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e98M(s, f) : e98C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e98M : TinyExpressionNeutralParser::e98C, K249, K247, K94, K95, K95, "TinyExpressionNeutral::MethodParameters", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4230:4245:body/1/0/1/ruleRef", false, false, "node", false, K28);
    }
    private static Match e98C(Session s, Frame f) {
        return parseMethodParameter_12(s, f);
    }
    private static Match e98M(Session s, Frame f) {
        return parseMethodParameter_12(s, f);
    }
    private static Match e99(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e99M(s, f) : e99C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e99M : TinyExpressionNeutralParser::e99C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4330:4382:body/seq", false, false, "text", false, K4);
    }
    private static Match e99C(Session s, Frame f) {
        return s.sequence(f, K250, K123);
    }
    private static Match e99M(Session s, Frame f) {
        return s.sequence(f, K250, K123);
    }
    private static Match e100(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e100M(s, f) : e100C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e100M : TinyExpressionNeutralParser::e100C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4330:4333:body/0/literal", false, true, "text", false, K28);
    }
    private static Match e100C(Session s, Frame f) {
        return s.literal(f, "$", true, false, K184);
    }
    private static Match e100M(Session s, Frame f) {
        return s.literal(f, "$", true, false, K184);
    }
    private static Match e101(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e101M(s, f) : e101C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e101M : TinyExpressionNeutralParser::e101C, K251, K173, K94, K95, K95, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4334:4344:body/1/tokenRef", false, true, "text", false, K148);
    }
    private static Match e101C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e101M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e102(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e102M(s, f) : e102C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e102M : TinyExpressionNeutralParser::e102C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4351:4382:body/2/optional", true, false, "text", false, K151);
    }
    private static Match e102C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e103);
    }
    private static Match e102M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e103);
    }
    private static Match e103(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e103M(s, f) : e103C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e103M : TinyExpressionNeutralParser::e103C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4353:4374:body/2/0/seq", false, false, "text", false, K151);
    }
    private static Match e103C(Session s, Frame f) {
        return s.sequence(f, K252, K143);
    }
    private static Match e103M(Session s, Frame f) {
        return s.sequence(f, K252, K143);
    }
    private static Match e104(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e104M(s, f) : e104C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e104M : TinyExpressionNeutralParser::e104C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4353:4357:body/2/0/0/literal", false, true, "text", false, K151);
    }
    private static Match e104C(Session s, Frame f) {
        return s.literal(f, "as", true, false, K152);
    }
    private static Match e104M(Session s, Frame f) {
        return s.literal(f, "as", true, false, K152);
    }
    private static Match e105(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e105M(s, f) : e105C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e105M : TinyExpressionNeutralParser::e105C, K253, K187, K94, K95, K95, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4358:4374:body/2/0/1/tokenRef", false, true, "text", false, K235);
    }
    private static Match e105C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K236,K237);
    }
    private static Match e105M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K236,K237);
    }
    private static Match e106(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e106M(s, f) : e106C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e106M : TinyExpressionNeutralParser::e106C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4542:4574:body/seq", false, false, "node", true, K4);
    }
    private static Match e106C(Session s, Frame f) {
        return s.sequence(f, K254, K143);
    }
    private static Match e106M(Session s, Frame f) {
        return s.sequence(f, K254, K143);
    }
    private static Match e107(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e107M(s, f) : e107C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e107M : TinyExpressionNeutralParser::e107C, K255, K256, K94, K95, K95, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4542:4545:body/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e107C(Session s, Frame f) {
        return parseAnd_14(s, f);
    }
    private static Match e107M(Session s, Frame f) {
        return parseAnd_14(s, f);
    }
    private static Match e108(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e108M(s, f) : e108C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e108M : TinyExpressionNeutralParser::e108C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4552:4574:body/1/repeat", true, false, "node", true, K91);
    }
    private static Match e108C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e109, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e108M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e109, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e109(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e109M(s, f) : e109C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e109M : TinyExpressionNeutralParser::e109C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4554:4565:body/1/0/seq", false, false, "node", false, K257);
    }
    private static Match e109C(Session s, Frame f) {
        return s.sequence(f, K258, K143);
    }
    private static Match e109M(Session s, Frame f) {
        return s.sequence(f, K258, K143);
    }
    private static Match e110(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e110M(s, f) : e110C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e110M : TinyExpressionNeutralParser::e110C, K259, K260, K94, K95, K95, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4554:4557:body/1/0/0/literal", false, true, "text", false, K257);
    }
    private static Match e110C(Session s, Frame f) {
        return s.literal(f, "|", true, false, K261);
    }
    private static Match e110M(Session s, Frame f) {
        return s.literal(f, "|", true, false, K261);
    }
    private static Match e111(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e111M(s, f) : e111C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e111M : TinyExpressionNeutralParser::e111C, K262, K263, K94, K95, K95, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4562:4565:body/1/0/1/ruleRef", false, false, "node", false, K96);
    }
    private static Match e111C(Session s, Frame f) {
        return parseAnd_14(s, f);
    }
    private static Match e111M(Session s, Frame f) {
        return parseAnd_14(s, f);
    }
    private static Match e112(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e112M(s, f) : e112C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e112M : TinyExpressionNeutralParser::e112C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::And", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4666:4698:body/seq", false, false, "node", true, K4);
    }
    private static Match e112C(Session s, Frame f) {
        return s.sequence(f, K264, K143);
    }
    private static Match e112M(Session s, Frame f) {
        return s.sequence(f, K264, K143);
    }
    private static Match e113(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e113M(s, f) : e113C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e113M : TinyExpressionNeutralParser::e113C, K265, K256, K94, K95, K95, "TinyExpressionNeutral::And", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4666:4669:body/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e113C(Session s, Frame f) {
        return parseXor_15(s, f);
    }
    private static Match e113M(Session s, Frame f) {
        return parseXor_15(s, f);
    }
    private static Match e114(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e114M(s, f) : e114C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e114M : TinyExpressionNeutralParser::e114C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::And", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4676:4698:body/1/repeat", true, false, "node", true, K91);
    }
    private static Match e114C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e115, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e114M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e115, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e115(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e115M(s, f) : e115C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e115M : TinyExpressionNeutralParser::e115C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::And", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4678:4689:body/1/0/seq", false, false, "node", false, K266);
    }
    private static Match e115C(Session s, Frame f) {
        return s.sequence(f, K267, K143);
    }
    private static Match e115M(Session s, Frame f) {
        return s.sequence(f, K267, K143);
    }
    private static Match e116(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e116M(s, f) : e116C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e116M : TinyExpressionNeutralParser::e116C, K268, K260, K94, K95, K95, "TinyExpressionNeutral::And", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4678:4681:body/1/0/0/literal", false, true, "text", false, K266);
    }
    private static Match e116C(Session s, Frame f) {
        return s.literal(f, "&", true, false, K269);
    }
    private static Match e116M(Session s, Frame f) {
        return s.literal(f, "&", true, false, K269);
    }
    private static Match e117(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e117M(s, f) : e117C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e117M : TinyExpressionNeutralParser::e117C, K270, K263, K94, K95, K95, "TinyExpressionNeutral::And", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4686:4689:body/1/0/1/ruleRef", false, false, "node", false, K96);
    }
    private static Match e117C(Session s, Frame f) {
        return parseXor_15(s, f);
    }
    private static Match e117M(Session s, Frame f) {
        return parseXor_15(s, f);
    }
    private static Match e118(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e118M(s, f) : e118C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e118M : TinyExpressionNeutralParser::e118C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Xor", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4790:4836:body/seq", false, false, "node", true, K4);
    }
    private static Match e118C(Session s, Frame f) {
        return s.sequence(f, K271, K143);
    }
    private static Match e118M(Session s, Frame f) {
        return s.sequence(f, K271, K143);
    }
    private static Match e119(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e119M(s, f) : e119C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e119M : TinyExpressionNeutralParser::e119C, K272, K256, K94, K95, K95, "TinyExpressionNeutral::Xor", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4790:4800:body/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e119C(Session s, Frame f) {
        return parseComparison_16(s, f);
    }
    private static Match e119M(Session s, Frame f) {
        return parseComparison_16(s, f);
    }
    private static Match e120(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e120M(s, f) : e120C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e120M : TinyExpressionNeutralParser::e120C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Xor", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4807:4836:body/1/repeat", true, false, "node", true, K91);
    }
    private static Match e120C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e121, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e120M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e121, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e121(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e121M(s, f) : e121C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e121M : TinyExpressionNeutralParser::e121C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Xor", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4809:4827:body/1/0/seq", false, false, "node", false, K273);
    }
    private static Match e121C(Session s, Frame f) {
        return s.sequence(f, K274, K143);
    }
    private static Match e121M(Session s, Frame f) {
        return s.sequence(f, K274, K143);
    }
    private static Match e122(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e122M(s, f) : e122C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e122M : TinyExpressionNeutralParser::e122C, K275, K260, K94, K95, K95, "TinyExpressionNeutral::Xor", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4809:4812:body/1/0/0/literal", false, true, "text", false, K273);
    }
    private static Match e122C(Session s, Frame f) {
        return s.literal(f, "^", true, false, K276);
    }
    private static Match e122M(Session s, Frame f) {
        return s.literal(f, "^", true, false, K276);
    }
    private static Match e123(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e123M(s, f) : e123C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e123M : TinyExpressionNeutralParser::e123C, K277, K263, K94, K95, K95, "TinyExpressionNeutral::Xor", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4817:4827:body/1/0/1/ruleRef", false, false, "node", false, K96);
    }
    private static Match e123C(Session s, Frame f) {
        return parseComparison_16(s, f);
    }
    private static Match e123M(Session s, Frame f) {
        return parseComparison_16(s, f);
    }
    private static Match e124(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e124M(s, f) : e124C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e124M : TinyExpressionNeutralParser::e124C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Comparison", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4906:4958:body/seq", false, false, "node", true, K4);
    }
    private static Match e124C(Session s, Frame f) {
        return s.sequence(f, K278, K143);
    }
    private static Match e124M(Session s, Frame f) {
        return s.sequence(f, K278, K143);
    }
    private static Match e125(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e125M(s, f) : e125C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e125M : TinyExpressionNeutralParser::e125C, K279, K256, K94, K95, K95, "TinyExpressionNeutral::Comparison", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4906:4916:body/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e125C(Session s, Frame f) {
        return parseMembership_18(s, f);
    }
    private static Match e125M(Session s, Frame f) {
        return parseMembership_18(s, f);
    }
    private static Match e126(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e126M(s, f) : e126C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e126M : TinyExpressionNeutralParser::e126C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Comparison", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4923:4958:body/1/optional", true, false, "node", false, K166);
    }
    private static Match e126C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e127);
    }
    private static Match e126M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e127);
    }
    private static Match e127(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e127M(s, f) : e127C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e127M : TinyExpressionNeutralParser::e127C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Comparison", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4925:4949:body/1/0/seq", false, false, "node", false, K4);
    }
    private static Match e127C(Session s, Frame f) {
        return s.sequence(f, K280, K143);
    }
    private static Match e127M(Session s, Frame f) {
        return s.sequence(f, K280, K143);
    }
    private static Match e128(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e128M(s, f) : e128C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e128M : TinyExpressionNeutralParser::e128C, K281, K260, K94, K95, K95, "TinyExpressionNeutral::Comparison", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4925:4934:body/1/0/0/ruleRef", false, false, "text", false, K37);
    }
    private static Match e128C(Session s, Frame f) {
        return parseCompareOp_17(s, f);
    }
    private static Match e128M(Session s, Frame f) {
        return parseCompareOp_17(s, f);
    }
    private static Match e129(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e129M(s, f) : e129C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e129M : TinyExpressionNeutralParser::e129C, K282, K263, K94, K95, K95, "TinyExpressionNeutral::Comparison", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4939:4949:body/1/0/1/ruleRef", false, false, "node", false, K96);
    }
    private static Match e129C(Session s, Frame f) {
        return parseMembership_18(s, f);
    }
    private static Match e129M(Session s, Frame f) {
        return parseMembership_18(s, f);
    }
    private static Match e130(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e130M(s, f) : e130C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e130M : TinyExpressionNeutralParser::e130C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CompareOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4977:5014:body/choice", false, false, "text", false, K4);
    }
    private static Match e130C(Session s, Frame f) {
        return s.choice(f,K283,false,null,false);
    }
    private static Match e130M(Session s, Frame f) {
        return s.choice(f,K283,false,null,false);
    }
    private static Match e131(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e131M(s, f) : e131C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e131M : TinyExpressionNeutralParser::e131C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CompareOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4977:4981:body/0/literal", false, true, "text", false, K284);
    }
    private static Match e131C(Session s, Frame f) {
        return s.literal(f, "==", true, false, K285);
    }
    private static Match e131M(Session s, Frame f) {
        return s.literal(f, "==", true, false, K285);
    }
    private static Match e132(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e132M(s, f) : e132C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e132M : TinyExpressionNeutralParser::e132C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CompareOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4984:4988:body/1/literal", false, true, "text", false, K286);
    }
    private static Match e132C(Session s, Frame f) {
        return s.literal(f, "!=", true, false, K287);
    }
    private static Match e132M(Session s, Frame f) {
        return s.literal(f, "!=", true, false, K287);
    }
    private static Match e133(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e133M(s, f) : e133C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e133M : TinyExpressionNeutralParser::e133C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CompareOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4991:4995:body/2/literal", false, true, "text", false, K288);
    }
    private static Match e133C(Session s, Frame f) {
        return s.literal(f, "<=", true, false, K289);
    }
    private static Match e133M(Session s, Frame f) {
        return s.literal(f, "<=", true, false, K289);
    }
    private static Match e134(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e134M(s, f) : e134C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e134M : TinyExpressionNeutralParser::e134C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CompareOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4998:5002:body/3/literal", false, true, "text", false, K290);
    }
    private static Match e134C(Session s, Frame f) {
        return s.literal(f, ">=", true, false, K291);
    }
    private static Match e134M(Session s, Frame f) {
        return s.literal(f, ">=", true, false, K291);
    }
    private static Match e135(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e135M(s, f) : e135C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e135M : TinyExpressionNeutralParser::e135C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CompareOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5005:5008:body/4/literal", false, true, "text", false, K292);
    }
    private static Match e135C(Session s, Frame f) {
        return s.literal(f, "<", true, false, K293);
    }
    private static Match e135M(Session s, Frame f) {
        return s.literal(f, "<", true, false, K293);
    }
    private static Match e136(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e136M(s, f) : e136C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e136M : TinyExpressionNeutralParser::e136C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CompareOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5011:5014:body/5/literal", false, true, "text", false, K294);
    }
    private static Match e136C(Session s, Frame f) {
        return s.literal(f, ">", true, false, K295);
    }
    private static Match e136M(Session s, Frame f) {
        return s.literal(f, ">", true, false, K295);
    }
    private static Match e137(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e137M(s, f) : e137C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e137M : TinyExpressionNeutralParser::e137C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5086:5138:body/seq", false, false, "node", true, K4);
    }
    private static Match e137C(Session s, Frame f) {
        return s.sequence(f, K296, K143);
    }
    private static Match e137M(Session s, Frame f) {
        return s.sequence(f, K296, K143);
    }
    private static Match e138(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e138M(s, f) : e138C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e138M : TinyExpressionNeutralParser::e138C, K297, K194, K94, K95, K95, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5086:5094:body/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e138C(Session s, Frame f) {
        return parseAdditive_19(s, f);
    }
    private static Match e138M(Session s, Frame f) {
        return parseAdditive_19(s, f);
    }
    private static Match e139(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e139M(s, f) : e139C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e139M : TinyExpressionNeutralParser::e139C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5102:5138:body/1/optional", true, false, "node", false, K52);
    }
    private static Match e139C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e140);
    }
    private static Match e139M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e140);
    }
    private static Match e140(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e140M(s, f) : e140C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e140M : TinyExpressionNeutralParser::e140C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5104:5136:body/1/0/seq", false, false, "node", false, K52);
    }
    private static Match e140C(Session s, Frame f) {
        return s.sequence(f, K300, K299);
    }
    private static Match e140M(Session s, Frame f) {
        return s.sequence(f, K300, K299);
    }
    private static Match e141(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e141M(s, f) : e141C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e141M : TinyExpressionNeutralParser::e141C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5104:5106:body/1/0/0/tokenRef", false, true, "text", false, K301);
    }
    private static Match e141C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K302,K303);
    }
    private static Match e141M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K302,K303);
    }
    private static Match e142(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e142M(s, f) : e142C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e142M : TinyExpressionNeutralParser::e142C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5107:5110:body/1/0/1/literal", false, true, "text", false, K217);
    }
    private static Match e142C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e142M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e143(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e143M(s, f) : e143C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e143M : TinyExpressionNeutralParser::e143C, K304, K305, K94, K95, K95, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5111:5120:body/1/0/2/ruleRef", false, false, "node", false, K96);
    }
    private static Match e143C(Session s, Frame f) {
        return parseArguments_43(s, f);
    }
    private static Match e143M(Session s, Frame f) {
        return parseArguments_43(s, f);
    }
    private static Match e144(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e144M(s, f) : e144C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e144M : TinyExpressionNeutralParser::e144C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5133:5136:body/1/0/3/literal", false, true, "text", false, K226);
    }
    private static Match e144C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e144M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e145(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e145M(s, f) : e145C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e145M : TinyExpressionNeutralParser::e145C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Additive", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5241:5297:body/seq", false, false, "node", true, K4);
    }
    private static Match e145C(Session s, Frame f) {
        return s.sequence(f, K306, K143);
    }
    private static Match e145M(Session s, Frame f) {
        return s.sequence(f, K306, K143);
    }
    private static Match e146(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e146M(s, f) : e146C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e146M : TinyExpressionNeutralParser::e146C, K307, K256, K94, K95, K95, "TinyExpressionNeutral::Additive", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5241:5255:body/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e146C(Session s, Frame f) {
        return parseMultiplicative_21(s, f);
    }
    private static Match e146M(Session s, Frame f) {
        return parseMultiplicative_21(s, f);
    }
    private static Match e147(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e147M(s, f) : e147C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e147M : TinyExpressionNeutralParser::e147C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Additive", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5262:5297:body/1/repeat", true, false, "node", true, K91);
    }
    private static Match e147C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e148, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e147M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e148, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e148(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e148M(s, f) : e148C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e148M : TinyExpressionNeutralParser::e148C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Additive", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5264:5288:body/1/0/seq", false, false, "node", false, K308);
    }
    private static Match e148C(Session s, Frame f) {
        return s.sequence(f, K309, K143);
    }
    private static Match e148M(Session s, Frame f) {
        return s.sequence(f, K309, K143);
    }
    private static Match e149(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e149M(s, f) : e149C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e149M : TinyExpressionNeutralParser::e149C, K310, K260, K94, K95, K95, "TinyExpressionNeutral::Additive", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5264:5269:body/1/0/0/ruleRef", false, false, "text", false, K42);
    }
    private static Match e149C(Session s, Frame f) {
        return parseAddOp_20(s, f);
    }
    private static Match e149M(Session s, Frame f) {
        return parseAddOp_20(s, f);
    }
    private static Match e150(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e150M(s, f) : e150C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e150M : TinyExpressionNeutralParser::e150C, K311, K263, K94, K95, K95, "TinyExpressionNeutral::Additive", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5274:5288:body/1/0/1/ruleRef", false, false, "node", false, K96);
    }
    private static Match e150C(Session s, Frame f) {
        return parseMultiplicative_21(s, f);
    }
    private static Match e150M(Session s, Frame f) {
        return parseMultiplicative_21(s, f);
    }
    private static Match e151(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e151M(s, f) : e151C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e151M : TinyExpressionNeutralParser::e151C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::AddOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5312:5321:body/choice", false, false, "text", false, K4);
    }
    private static Match e151C(Session s, Frame f) {
        if (s.ll1 && !f.invert && f.c == f.m) { Match r = s.recognizeLl1(LL1, 38, f); if (r != null) return r; }
        if (s.exclusiveReady(f) && switch (s.cp(f.c)) { case 43, 45 -> false; default -> true; }) return s.exclusiveFail(f); return s.choice(f,K312,false,new boolean[]{true,true},false);
    }
    private static Match e151M(Session s, Frame f) {
        if (s.exclusiveReady(f) && switch (s.cp(f.c)) { case 43, 45 -> false; default -> true; }) return s.exclusiveFail(f); return s.choice(f,K312,false,new boolean[]{true,true},false);
    }
    private static Match e152(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e152M(s, f) : e152C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e152M : TinyExpressionNeutralParser::e152C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::AddOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5312:5315:body/0/literal", false, true, "text", false, K313);
    }
    private static Match e152C(Session s, Frame f) {
        return s.literal(f, "+", true, false, K314);
    }
    private static Match e152M(Session s, Frame f) {
        return s.literal(f, "+", true, false, K314);
    }
    private static Match e153(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e153M(s, f) : e153C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e153M : TinyExpressionNeutralParser::e153C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::AddOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5318:5321:body/1/literal", false, true, "text", false, K315);
    }
    private static Match e153C(Session s, Frame f) {
        return s.literal(f, "-", true, false, K316);
    }
    private static Match e153M(Session s, Frame f) {
        return s.literal(f, "-", true, false, K316);
    }
    private static Match e154(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e154M(s, f) : e154C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e154M : TinyExpressionNeutralParser::e154C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Multiplicative", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5436:5478:body/seq", false, false, "node", true, K4);
    }
    private static Match e154C(Session s, Frame f) {
        return s.sequence(f, K317, K143);
    }
    private static Match e154M(Session s, Frame f) {
        return s.sequence(f, K317, K143);
    }
    private static Match e155(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e155M(s, f) : e155C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e155M : TinyExpressionNeutralParser::e155C, K318, K256, K94, K95, K95, "TinyExpressionNeutral::Multiplicative", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5436:5443:body/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e155C(Session s, Frame f) {
        return parsePostfix_23(s, f);
    }
    private static Match e155M(Session s, Frame f) {
        return parsePostfix_23(s, f);
    }
    private static Match e156(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e156M(s, f) : e156C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e156M : TinyExpressionNeutralParser::e156C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Multiplicative", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5450:5478:body/1/repeat", true, false, "node", true, K91);
    }
    private static Match e156C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e157, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e156M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e157, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e157(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e157M(s, f) : e157C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e157M : TinyExpressionNeutralParser::e157C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Multiplicative", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5452:5469:body/1/0/seq", false, false, "node", false, K319);
    }
    private static Match e157C(Session s, Frame f) {
        return s.sequence(f, K320, K143);
    }
    private static Match e157M(Session s, Frame f) {
        return s.sequence(f, K320, K143);
    }
    private static Match e158(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e158M(s, f) : e158C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e158M : TinyExpressionNeutralParser::e158C, K321, K260, K94, K95, K95, "TinyExpressionNeutral::Multiplicative", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5452:5457:body/1/0/0/ruleRef", false, false, "text", false, K45);
    }
    private static Match e158C(Session s, Frame f) {
        return parseMulOp_22(s, f);
    }
    private static Match e158M(Session s, Frame f) {
        return parseMulOp_22(s, f);
    }
    private static Match e159(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e159M(s, f) : e159C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e159M : TinyExpressionNeutralParser::e159C, K322, K263, K94, K95, K95, "TinyExpressionNeutral::Multiplicative", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5462:5469:body/1/0/1/ruleRef", false, false, "node", false, K96);
    }
    private static Match e159C(Session s, Frame f) {
        return parsePostfix_23(s, f);
    }
    private static Match e159M(Session s, Frame f) {
        return parsePostfix_23(s, f);
    }
    private static Match e160(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e160M(s, f) : e160C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e160M : TinyExpressionNeutralParser::e160C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MulOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5493:5502:body/choice", false, false, "text", false, K4);
    }
    private static Match e160C(Session s, Frame f) {
        if (s.ll1 && !f.invert && f.c == f.m) { Match r = s.recognizeLl1(LL1, 41, f); if (r != null) return r; }
        if (s.exclusiveReady(f) && switch (s.cp(f.c)) { case 42, 47 -> false; default -> true; }) return s.exclusiveFail(f); return s.choice(f,K323,false,new boolean[]{true,true},false);
    }
    private static Match e160M(Session s, Frame f) {
        if (s.exclusiveReady(f) && switch (s.cp(f.c)) { case 42, 47 -> false; default -> true; }) return s.exclusiveFail(f); return s.choice(f,K323,false,new boolean[]{true,true},false);
    }
    private static Match e161(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e161M(s, f) : e161C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e161M : TinyExpressionNeutralParser::e161C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MulOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5493:5496:body/0/literal", false, true, "text", false, K324);
    }
    private static Match e161C(Session s, Frame f) {
        return s.literal(f, "*", true, false, K325);
    }
    private static Match e161M(Session s, Frame f) {
        return s.literal(f, "*", true, false, K325);
    }
    private static Match e162(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e162M(s, f) : e162C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e162M : TinyExpressionNeutralParser::e162C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MulOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5499:5502:body/1/literal", false, true, "text", false, K326);
    }
    private static Match e162C(Session s, Frame f) {
        return s.literal(f, "/", true, false, K327);
    }
    private static Match e162M(Session s, Frame f) {
        return s.literal(f, "/", true, false, K327);
    }
    private static Match e163(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e163M(s, f) : e163C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e163M : TinyExpressionNeutralParser::e163C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Postfix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5565:5599:body/seq", false, false, "node", true, K4);
    }
    private static Match e163C(Session s, Frame f) {
        return s.sequence(f, K328, K143);
    }
    private static Match e163M(Session s, Frame f) {
        return s.sequence(f, K328, K143);
    }
    private static Match e164(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e164M(s, f) : e164C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e164M : TinyExpressionNeutralParser::e164C, K329, K330, K94, K95, K95, "TinyExpressionNeutral::Postfix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5565:5572:body/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e164C(Session s, Frame f) {
        return parsePrimary_27(s, f);
    }
    private static Match e164M(Session s, Frame f) {
        return parsePrimary_27(s, f);
    }
    private static Match e165(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e165M(s, f) : e165C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e165M : TinyExpressionNeutralParser::e165C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Postfix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5579:5599:body/1/repeat", true, false, "node", true, K91);
    }
    private static Match e165C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e166, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e165M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e166, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e166(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e166M(s, f) : e166C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e166M : TinyExpressionNeutralParser::e166C, K331, K332, K94, K95, K95, "TinyExpressionNeutral::Postfix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5581:5587:body/1/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e166C(Session s, Frame f) {
        return parseSuffix_24(s, f);
    }
    private static Match e166M(Session s, Frame f) {
        return parseSuffix_24(s, f);
    }
    private static Match e167(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e167M(s, f) : e167C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e167M : TinyExpressionNeutralParser::e167C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Suffix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5616:5634:body/choice", false, false, "node", false, K4);
    }
    private static Match e167C(Session s, Frame f) {
        return s.choice(f,K338,false,null,false,K337);
    }
    private static Match e167M(Session s, Frame f) {
        return s.choice(f,K338,false,null,false,K337);
    }
    private static Match e168(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e168M(s, f) : e168C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e168M : TinyExpressionNeutralParser::e168C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Suffix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5616:5621:body/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e168C(Session s, Frame f) {
        return parseSlice_25(s, f);
    }
    private static Match e168M(Session s, Frame f) {
        return parseSlice_25(s, f);
    }
    private static Match e169(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e169M(s, f) : e169C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e169M : TinyExpressionNeutralParser::e169C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Suffix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5624:5634:body/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e169C(Session s, Frame f) {
        return parseMemberCall_26(s, f);
    }
    private static Match e169M(Session s, Frame f) {
        return parseMemberCall_26(s, f);
    }
    private static Match e170(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e170M(s, f) : e170C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e170M : TinyExpressionNeutralParser::e170C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5695:5773:body/seq", false, false, "node", true, K4);
    }
    private static Match e170C(Session s, Frame f) {
        return s.sequence(f, K339, K135);
    }
    private static Match e170M(Session s, Frame f) {
        return s.sequence(f, K339, K135);
    }
    private static Match e171(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e171M(s, f) : e171C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e171M : TinyExpressionNeutralParser::e171C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5695:5698:body/0/literal", false, true, "text", false, K340);
    }
    private static Match e171C(Session s, Frame f) {
        return s.literal(f, "[", true, false, K341);
    }
    private static Match e171M(Session s, Frame f) {
        return s.literal(f, "[", true, false, K341);
    }
    private static Match e172(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e172M(s, f) : e172C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e172M : TinyExpressionNeutralParser::e172C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5699:5720:body/1/optional", true, false, "node", false, K166);
    }
    private static Match e172C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e173);
    }
    private static Match e172M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e173);
    }
    private static Match e173(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e173M(s, f) : e173C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e173M : TinyExpressionNeutralParser::e173C, K342, K343, K94, K95, K95, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5701:5711:body/1/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e173C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e173M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e174(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e174M(s, f) : e174C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e174M : TinyExpressionNeutralParser::e174C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5721:5724:body/2/literal", false, true, "text", false, K344);
    }
    private static Match e174C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K345);
    }
    private static Match e174M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K345);
    }
    private static Match e175(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e175M(s, f) : e175C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e175M : TinyExpressionNeutralParser::e175C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5725:5744:body/3/optional", true, false, "node", false, K166);
    }
    private static Match e175C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e176);
    }
    private static Match e175M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e176);
    }
    private static Match e176(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e176M(s, f) : e176C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e176M : TinyExpressionNeutralParser::e176C, K346, K347, K94, K95, K95, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5727:5737:body/3/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e176C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e176M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e177(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e177M(s, f) : e177C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e177M : TinyExpressionNeutralParser::e177C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5745:5769:body/4/optional", true, false, "node", false, K344);
    }
    private static Match e177C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e178);
    }
    private static Match e177M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e178);
    }
    private static Match e178(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e178M(s, f) : e178C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e178M : TinyExpressionNeutralParser::e178C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5747:5761:body/4/0/seq", false, false, "node", false, K344);
    }
    private static Match e178C(Session s, Frame f) {
        return s.sequence(f, K348, K143);
    }
    private static Match e178M(Session s, Frame f) {
        return s.sequence(f, K348, K143);
    }
    private static Match e179(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e179M(s, f) : e179C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e179M : TinyExpressionNeutralParser::e179C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5747:5750:body/4/0/0/literal", false, true, "text", false, K344);
    }
    private static Match e179C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K345);
    }
    private static Match e179M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K345);
    }
    private static Match e180(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e180M(s, f) : e180C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e180M : TinyExpressionNeutralParser::e180C, K349, K350, K94, K95, K95, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5751:5761:body/4/0/1/ruleRef", false, false, "node", false, K96);
    }
    private static Match e180C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e180M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e181(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e181M(s, f) : e181C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e181M : TinyExpressionNeutralParser::e181C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5770:5773:body/5/literal", false, true, "text", false, K351);
    }
    private static Match e181C(Session s, Frame f) {
        return s.literal(f, "]", true, false, K352);
    }
    private static Match e181M(Session s, Frame f) {
        return s.literal(f, "]", true, false, K352);
    }
    private static Match e182(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e182M(s, f) : e182C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e182M : TinyExpressionNeutralParser::e182C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5838:5878:body/seq", false, false, "node", false, K4);
    }
    private static Match e182C(Session s, Frame f) {
        return s.sequence(f, K353, K299);
    }
    private static Match e182M(Session s, Frame f) {
        return s.sequence(f, K353, K299);
    }
    private static Match e183(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e183M(s, f) : e183C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e183M : TinyExpressionNeutralParser::e183C, K354, K173, K94, K95, K95, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5838:5844:body/0/tokenRef", false, true, "text", false, K355);
    }
    private static Match e183C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K356,K357);
    }
    private static Match e183M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K356,K357);
    }
    private static Match e184(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e184M(s, f) : e184C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e184M : TinyExpressionNeutralParser::e184C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5851:5854:body/1/literal", false, true, "text", false, K217);
    }
    private static Match e184C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e184M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e185(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e185M(s, f) : e185C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e185M : TinyExpressionNeutralParser::e185C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5855:5874:body/2/optional", true, false, "node", false, K166);
    }
    private static Match e185C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e186);
    }
    private static Match e185M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e186);
    }
    private static Match e186(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e186M(s, f) : e186C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e186M : TinyExpressionNeutralParser::e186C, K358, K359, K94, K95, K95, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5857:5866:body/2/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e186C(Session s, Frame f) {
        return parseArguments_43(s, f);
    }
    private static Match e186M(Session s, Frame f) {
        return parseArguments_43(s, f);
    }
    private static Match e187(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e187M(s, f) : e187C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e187M : TinyExpressionNeutralParser::e187C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5875:5878:body/3/literal", false, true, "text", false, K226);
    }
    private static Match e187C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e187M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e188(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e188M(s, f) : e188C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e188M : TinyExpressionNeutralParser::e188C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5902:6031:body/choice", false, false, "node", false, K4);
    }
    private static Match e188C(Session s, Frame f) {
        return s.choice(f,K388,false,null,false,K387);
    }
    private static Match e188M(Session s, Frame f) {
        return s.choice(f,K388,false,null,false,K387);
    }
    private static Match e189(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e189M(s, f) : e189C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e189M : TinyExpressionNeutralParser::e189C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5902:5904:body/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e189C(Session s, Frame f) {
        return parseIf_33(s, f);
    }
    private static Match e189M(Session s, Frame f) {
        return parseIf_33(s, f);
    }
    private static Match e190(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e190M(s, f) : e190C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e190M : TinyExpressionNeutralParser::e190C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5911:5916:body/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e190C(Session s, Frame f) {
        return parseMatch_34(s, f);
    }
    private static Match e190M(Session s, Frame f) {
        return parseMatch_34(s, f);
    }
    private static Match e191(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e191M(s, f) : e191C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e191M : TinyExpressionNeutralParser::e191C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5923:5931:body/2/ruleRef", false, false, "node", false, K4);
    }
    private static Match e191C(Session s, Frame f) {
        return parseExternal_40(s, f);
    }
    private static Match e191M(Session s, Frame f) {
        return parseExternal_40(s, f);
    }
    private static Match e192(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e192M(s, f) : e192C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e192M : TinyExpressionNeutralParser::e192C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5938:5942:body/3/ruleRef", false, false, "node", false, K4);
    }
    private static Match e192C(Session s, Frame f) {
        return parseCall_42(s, f);
    }
    private static Match e192M(Session s, Frame f) {
        return parseCall_42(s, f);
    }
    private static Match e193(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e193M(s, f) : e193C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e193M : TinyExpressionNeutralParser::e193C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5949:5956:body/4/ruleRef", false, false, "node", false, K4);
    }
    private static Match e193C(Session s, Frame f) {
        return parseNumeral_28(s, f);
    }
    private static Match e193M(Session s, Frame f) {
        return parseNumeral_28(s, f);
    }
    private static Match e194(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e194M(s, f) : e194C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e194M : TinyExpressionNeutralParser::e194C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5963:5967:body/5/ruleRef", false, false, "node", false, K4);
    }
    private static Match e194C(Session s, Frame f) {
        return parseText_29(s, f);
    }
    private static Match e194M(Session s, Frame f) {
        return parseText_29(s, f);
    }
    private static Match e195(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e195M(s, f) : e195C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e195M : TinyExpressionNeutralParser::e195C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5974:5982:body/6/ruleRef", false, false, "node", false, K4);
    }
    private static Match e195C(Session s, Frame f) {
        return parseVariable_30(s, f);
    }
    private static Match e195M(Session s, Frame f) {
        return parseVariable_30(s, f);
    }
    private static Match e196(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e196M(s, f) : e196C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e196M : TinyExpressionNeutralParser::e196C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5989:5993:body/7/ruleRef", false, false, "node", false, K4);
    }
    private static Match e196C(Session s, Frame f) {
        return parseCast_31(s, f);
    }
    private static Match e196M(Session s, Frame f) {
        return parseCast_31(s, f);
    }
    private static Match e197(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e197M(s, f) : e197C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e197M : TinyExpressionNeutralParser::e197C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6000:6005:body/8/ruleRef", false, false, "node", false, K4);
    }
    private static Match e197C(Session s, Frame f) {
        return parseParen_32(s, f);
    }
    private static Match e197M(Session s, Frame f) {
        return parseParen_32(s, f);
    }
    private static Match e198(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e198M(s, f) : e198C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e198M : TinyExpressionNeutralParser::e198C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6012:6020:body/9/ruleRef", false, false, "node", false, K4);
    }
    private static Match e198C(Session s, Frame f) {
        return parseFunction_38(s, f);
    }
    private static Match e198M(Session s, Frame f) {
        return parseFunction_38(s, f);
    }
    private static Match e199(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e199M(s, f) : e199C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e199M : TinyExpressionNeutralParser::e199C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6027:6031:body/10/ruleRef", false, false, "node", false, K4);
    }
    private static Match e199C(Session s, Frame f) {
        return parseName_39(s, f);
    }
    private static Match e199M(Session s, Frame f) {
        return parseName_39(s, f);
    }
    private static Match e200(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e200M(s, f) : e200C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e200M : TinyExpressionNeutralParser::e200C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Numeral", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6084:6090:body/seq", false, false, "text", false, K4);
    }
    private static Match e200C(Session s, Frame f) {
        return s.sequence(f, K389, K112);
    }
    private static Match e200M(Session s, Frame f) {
        return s.sequence(f, K389, K112);
    }
    private static Match e201(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e201M(s, f) : e201C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e201M : TinyExpressionNeutralParser::e201C, K390, K391, K94, K95, K95, "TinyExpressionNeutral::Numeral", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6084:6090:body/0/tokenRef", false, true, "text", false, K392);
    }
    private static Match e201C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K393,K394);
    }
    private static Match e201M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K393,K394);
    }
    private static Match e202(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e202M(s, f) : e202C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e202M : TinyExpressionNeutralParser::e202C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Text", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6143:6149:body/seq", false, false, "text", false, K4);
    }
    private static Match e202C(Session s, Frame f) {
        return s.sequence(f, K395, K112);
    }
    private static Match e202M(Session s, Frame f) {
        return s.sequence(f, K395, K112);
    }
    private static Match e203(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e203M(s, f) : e203C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e203M : TinyExpressionNeutralParser::e203C, K396, K391, K94, K95, K95, "TinyExpressionNeutral::Text", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6143:6149:body/0/tokenRef", false, true, "text", false, K397);
    }
    private static Match e203C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K202,K203);
    }
    private static Match e203M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K202,K203);
    }
    private static Match e204(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e204M(s, f) : e204C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e204M : TinyExpressionNeutralParser::e204C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Variable", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6216:6254:body/seq", false, false, "node", false, K4);
    }
    private static Match e204C(Session s, Frame f) {
        return s.sequence(f, K398, K123);
    }
    private static Match e204M(Session s, Frame f) {
        return s.sequence(f, K398, K123);
    }
    private static Match e205(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e205M(s, f) : e205C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e205M : TinyExpressionNeutralParser::e205C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Variable", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6216:6219:body/0/literal", false, true, "text", false, K28);
    }
    private static Match e205C(Session s, Frame f) {
        return s.literal(f, "$", true, false, K184);
    }
    private static Match e205M(Session s, Frame f) {
        return s.literal(f, "$", true, false, K184);
    }
    private static Match e206(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e206M(s, f) : e206C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e206M : TinyExpressionNeutralParser::e206C, K399, K173, K94, K95, K95, "TinyExpressionNeutral::Variable", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6220:6230:body/1/tokenRef", false, true, "text", false, K148);
    }
    private static Match e206C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e206M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e207(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e207M(s, f) : e207C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e207M : TinyExpressionNeutralParser::e207C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Variable", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6237:6254:body/2/optional", true, false, "node", false, K166);
    }
    private static Match e207C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e208);
    }
    private static Match e207M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e208);
    }
    private static Match e208(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e208M(s, f) : e208C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e208M : TinyExpressionNeutralParser::e208C, K400, K187, K94, K95, K95, "TinyExpressionNeutral::Variable", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6239:6246:body/2/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e208C(Session s, Frame f) {
        return parseTypeRef_4(s, f);
    }
    private static Match e208M(Session s, Frame f) {
        return parseTypeRef_4(s, f);
    }
    private static Match e209(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e209M(s, f) : e209C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e209M : TinyExpressionNeutralParser::e209C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6301:6347:body/seq", false, false, "text", false, K4);
    }
    private static Match e209C(Session s, Frame f) {
        return s.sequence(f, K401, K212);
    }
    private static Match e209M(Session s, Frame f) {
        return s.sequence(f, K401, K212);
    }
    private static Match e210(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e210M(s, f) : e210C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e210M : TinyExpressionNeutralParser::e210C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6301:6304:body/0/literal", false, true, "text", false, K217);
    }
    private static Match e210C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e210M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e211(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e211M(s, f) : e211C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e211M : TinyExpressionNeutralParser::e211C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6305:6328:body/1/group", false, false, "text", true, K402);
    }
    private static Match e211C(Session s, Frame f) {
        if (s.ll1 && !f.invert && f.c == f.m) { Match r = s.recognizeLl1(LL1, 52, f); if (r != null) return r; }
        return e212(s, f);
    }
    private static Match e211M(Session s, Frame f) {
        return e212(s, f);
    }
    private static Match e212(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e212M(s, f) : e212C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e212M : TinyExpressionNeutralParser::e212C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6307:6326:body/1/0/choice", false, false, "text", false, K402);
    }
    private static Match e212C(Session s, Frame f) {
        return s.choice(f,K403,false,null,false);
    }
    private static Match e212M(Session s, Frame f) {
        return s.choice(f,K403,false,null,false);
    }
    private static Match e213(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e213M(s, f) : e213C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e213M : TinyExpressionNeutralParser::e213C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6307:6315:body/1/0/0/literal", false, true, "text", false, K404);
    }
    private static Match e213C(Session s, Frame f) {
        return s.literal(f, "string", true, false, K405);
    }
    private static Match e213M(Session s, Frame f) {
        return s.literal(f, "string", true, false, K405);
    }
    private static Match e214(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e214M(s, f) : e214C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e214M : TinyExpressionNeutralParser::e214C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6318:6326:body/1/0/1/literal", false, true, "text", false, K406);
    }
    private static Match e214C(Session s, Frame f) {
        return s.literal(f, "String", true, false, K407);
    }
    private static Match e214M(Session s, Frame f) {
        return s.literal(f, "String", true, false, K407);
    }
    private static Match e215(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e215M(s, f) : e215C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e215M : TinyExpressionNeutralParser::e215C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6329:6332:body/2/literal", false, true, "text", false, K226);
    }
    private static Match e215C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e215M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e216(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e216M(s, f) : e216C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e216M : TinyExpressionNeutralParser::e216C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6333:6336:body/3/literal", false, true, "text", false, K28);
    }
    private static Match e216C(Session s, Frame f) {
        return s.literal(f, "$", true, false, K184);
    }
    private static Match e216M(Session s, Frame f) {
        return s.literal(f, "$", true, false, K184);
    }
    private static Match e217(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e217M(s, f) : e217C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e217M : TinyExpressionNeutralParser::e217C, K408, K173, K94, K95, K95, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6337:6347:body/4/tokenRef", false, true, "text", false, K148);
    }
    private static Match e217C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e217M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e218(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e218M(s, f) : e218C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e218M : TinyExpressionNeutralParser::e218C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6470:6549:body/seq", false, false, "node", true, K4);
    }
    private static Match e218C(Session s, Frame f) {
        return s.sequence(f, K409, K299);
    }
    private static Match e218M(Session s, Frame f) {
        return s.sequence(f, K409, K299);
    }
    private static Match e219(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e219M(s, f) : e219C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e219M : TinyExpressionNeutralParser::e219C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6470:6473:body/0/literal", false, true, "text", false, K217);
    }
    private static Match e219C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e219M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e220(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e220M(s, f) : e220C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e220M : TinyExpressionNeutralParser::e220C, K410, K194, K94, K95, K95, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6474:6484:body/1/ruleRef", false, false, "node", false, K96);
    }
    private static Match e220C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e220M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e221(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e221M(s, f) : e221C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e221M : TinyExpressionNeutralParser::e221C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6492:6545:body/2/optional", true, false, "node", true, K411);
    }
    private static Match e221C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e222);
    }
    private static Match e221M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e222);
    }
    private static Match e222(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e222M(s, f) : e222C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e222M : TinyExpressionNeutralParser::e222C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6494:6533:body/2/0/seq", false, false, "node", true, K411);
    }
    private static Match e222C(Session s, Frame f) {
        return s.sequence(f, K412, K299);
    }
    private static Match e222M(Session s, Frame f) {
        return s.sequence(f, K412, K299);
    }
    private static Match e223(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e223M(s, f) : e223C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e223M : TinyExpressionNeutralParser::e223C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6494:6497:body/2/0/0/literal", false, true, "text", false, K413);
    }
    private static Match e223C(Session s, Frame f) {
        return s.literal(f, "?", true, false, K414);
    }
    private static Match e223M(Session s, Frame f) {
        return s.literal(f, "?", true, false, K414);
    }
    private static Match e224(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e224M(s, f) : e224C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e224M : TinyExpressionNeutralParser::e224C, K415, K416, K94, K95, K95, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6498:6508:body/2/0/1/ruleRef", false, false, "node", false, K96);
    }
    private static Match e224C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e224M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e225(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e225M(s, f) : e225C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e225M : TinyExpressionNeutralParser::e225C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6519:6522:body/2/0/2/literal", false, true, "text", false, K344);
    }
    private static Match e225C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K345);
    }
    private static Match e225M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K345);
    }
    private static Match e226(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e226M(s, f) : e226C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e226M : TinyExpressionNeutralParser::e226C, K417, K418, K94, K95, K95, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6523:6533:body/2/0/3/ruleRef", false, false, "node", false, K96);
    }
    private static Match e226C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e226M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e227(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e227M(s, f) : e227C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e227M : TinyExpressionNeutralParser::e227C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6546:6549:body/3/literal", false, true, "text", false, K226);
    }
    private static Match e227C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e227M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e228(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e228M(s, f) : e228C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e228M : TinyExpressionNeutralParser::e228C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6617:6716:body/seq", false, false, "node", true, K4);
    }
    private static Match e228C(Session s, Frame f) {
        return s.sequence(f, K421, K420);
    }
    private static Match e228M(Session s, Frame f) {
        return s.sequence(f, K421, K420);
    }
    private static Match e229(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e229M(s, f) : e229C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e229M : TinyExpressionNeutralParser::e229C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6617:6621:body/0/literal", false, true, "text", false, K205);
    }
    private static Match e229C(Session s, Frame f) {
        return s.literal(f, "if", true, false, K206);
    }
    private static Match e229M(Session s, Frame f) {
        return s.literal(f, "if", true, false, K206);
    }
    private static Match e230(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e230M(s, f) : e230C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e230M : TinyExpressionNeutralParser::e230C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6622:6625:body/1/literal", false, true, "text", false, K217);
    }
    private static Match e230C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e230M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e231(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e231M(s, f) : e231C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e231M : TinyExpressionNeutralParser::e231C, K422, K423, K94, K95, K95, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6626:6636:body/2/ruleRef", false, false, "node", false, K96);
    }
    private static Match e231C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e231M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e232(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e232M(s, f) : e232C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e232M : TinyExpressionNeutralParser::e232C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6648:6651:body/3/literal", false, true, "text", false, K226);
    }
    private static Match e232C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e232M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e233(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e233M(s, f) : e233C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e233M : TinyExpressionNeutralParser::e233C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6652:6655:body/4/literal", false, true, "text", false, K240);
    }
    private static Match e233C(Session s, Frame f) {
        return s.literal(f, "{", true, false, K241);
    }
    private static Match e233M(Session s, Frame f) {
        return s.literal(f, "{", true, false, K241);
    }
    private static Match e234(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e234M(s, f) : e234C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e234M : TinyExpressionNeutralParser::e234C, K424, K416, K94, K95, K95, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6656:6666:body/5/ruleRef", false, false, "node", false, K96);
    }
    private static Match e234C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e234M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e235(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e235M(s, f) : e235C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e235M : TinyExpressionNeutralParser::e235C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6677:6680:body/6/literal", false, true, "text", false, K243);
    }
    private static Match e235C(Session s, Frame f) {
        return s.literal(f, "}", true, false, K244);
    }
    private static Match e235M(Session s, Frame f) {
        return s.literal(f, "}", true, false, K244);
    }
    private static Match e236(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e236M(s, f) : e236C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e236M : TinyExpressionNeutralParser::e236C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6681:6687:body/7/literal", false, true, "text", false, K425);
    }
    private static Match e236C(Session s, Frame f) {
        return s.literal(f, "else", true, false, K426);
    }
    private static Match e236M(Session s, Frame f) {
        return s.literal(f, "else", true, false, K426);
    }
    private static Match e237(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e237M(s, f) : e237C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e237M : TinyExpressionNeutralParser::e237C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6688:6691:body/8/literal", false, true, "text", false, K240);
    }
    private static Match e237C(Session s, Frame f) {
        return s.literal(f, "{", true, false, K241);
    }
    private static Match e237M(Session s, Frame f) {
        return s.literal(f, "{", true, false, K241);
    }
    private static Match e238(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e238M(s, f) : e238C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e238M : TinyExpressionNeutralParser::e238C, K427, K418, K94, K95, K95, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6692:6702:body/9/ruleRef", false, false, "node", false, K96);
    }
    private static Match e238C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e238M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e239(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e239M(s, f) : e239C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e239M : TinyExpressionNeutralParser::e239C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6713:6716:body/10/literal", false, true, "text", false, K243);
    }
    private static Match e239C(Session s, Frame f) {
        return s.literal(f, "}", true, false, K244);
    }
    private static Match e239M(Session s, Frame f) {
        return s.literal(f, "}", true, false, K244);
    }
    private static Match e240(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e240M(s, f) : e240C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e240M : TinyExpressionNeutralParser::e240C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6828:6900:body/seq", false, false, "node", true, K4);
    }
    private static Match e240C(Session s, Frame f) {
        return s.sequence(f, K428, K89);
    }
    private static Match e240M(Session s, Frame f) {
        return s.sequence(f, K428, K89);
    }
    private static Match e241(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e241M(s, f) : e241C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e241M : TinyExpressionNeutralParser::e241C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6828:6835:body/0/literal", false, true, "text", false, K429);
    }
    private static Match e241C(Session s, Frame f) {
        return s.literal(f, "match", true, false, K430);
    }
    private static Match e241M(Session s, Frame f) {
        return s.literal(f, "match", true, false, K430);
    }
    private static Match e242(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e242M(s, f) : e242C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e242M : TinyExpressionNeutralParser::e242C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6836:6839:body/1/literal", false, true, "text", false, K240);
    }
    private static Match e242C(Session s, Frame f) {
        return s.literal(f, "{", true, false, K241);
    }
    private static Match e242M(Session s, Frame f) {
        return s.literal(f, "{", true, false, K241);
    }
    private static Match e243(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e243M(s, f) : e243C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e243M : TinyExpressionNeutralParser::e243C, K431, K432, K94, K95, K95, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6840:6844:body/2/ruleRef", false, false, "node", false, K67);
    }
    private static Match e243C(Session s, Frame f) {
        return parseCase_35(s, f);
    }
    private static Match e243M(Session s, Frame f) {
        return parseCase_35(s, f);
    }
    private static Match e244(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e244M(s, f) : e244C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e244M : TinyExpressionNeutralParser::e244C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6852:6871:body/3/repeat", true, false, "node", true, K222);
    }
    private static Match e244C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e245, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e244M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e245, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e245(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e245M(s, f) : e245C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e245M : TinyExpressionNeutralParser::e245C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6854:6862:body/3/0/seq", false, false, "node", false, K222);
    }
    private static Match e245C(Session s, Frame f) {
        return s.sequence(f, K433, K143);
    }
    private static Match e245M(Session s, Frame f) {
        return s.sequence(f, K433, K143);
    }
    private static Match e246(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e246M(s, f) : e246C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e246M : TinyExpressionNeutralParser::e246C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6854:6857:body/3/0/0/literal", false, true, "text", false, K222);
    }
    private static Match e246C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K224);
    }
    private static Match e246M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K224);
    }
    private static Match e247(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e247M(s, f) : e247C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e247M : TinyExpressionNeutralParser::e247C, K434, K432, K94, K95, K95, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6858:6862:body/3/0/1/ruleRef", false, false, "node", false, K67);
    }
    private static Match e247C(Session s, Frame f) {
        return parseCase_35(s, f);
    }
    private static Match e247M(Session s, Frame f) {
        return parseCase_35(s, f);
    }
    private static Match e248(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e248M(s, f) : e248C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e248M : TinyExpressionNeutralParser::e248C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6872:6875:body/4/literal", false, true, "text", false, K222);
    }
    private static Match e248C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K224);
    }
    private static Match e248M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K224);
    }
    private static Match e249(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e249M(s, f) : e249C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e249M : TinyExpressionNeutralParser::e249C, K435, K436, K94, K95, K95, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6876:6883:body/5/ruleRef", false, false, "node", false, K69);
    }
    private static Match e249C(Session s, Frame f) {
        return parseDefault_36(s, f);
    }
    private static Match e249M(Session s, Frame f) {
        return parseDefault_36(s, f);
    }
    private static Match e250(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e250M(s, f) : e250C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e250M : TinyExpressionNeutralParser::e250C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6897:6900:body/6/literal", false, true, "text", false, K243);
    }
    private static Match e250C(Session s, Frame f) {
        return s.literal(f, "}", true, false, K244);
    }
    private static Match e250M(Session s, Frame f) {
        return s.literal(f, "}", true, false, K244);
    }
    private static Match e251(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e251M(s, f) : e251C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e251M : TinyExpressionNeutralParser::e251C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Case", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6958:6994:body/seq", false, false, "node", true, K4);
    }
    private static Match e251C(Session s, Frame f) {
        return s.sequence(f, K437, K123);
    }
    private static Match e251M(Session s, Frame f) {
        return s.sequence(f, K437, K123);
    }
    private static Match e252(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e252M(s, f) : e252C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e252M : TinyExpressionNeutralParser::e252C, K438, K423, K94, K95, K95, "TinyExpressionNeutral::Case", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6958:6968:body/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e252C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e252M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e253(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e253M(s, f) : e253C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e253M : TinyExpressionNeutralParser::e253C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Case", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6980:6984:body/1/literal", false, true, "text", false, K67);
    }
    private static Match e253C(Session s, Frame f) {
        return s.literal(f, "->", true, false, K439);
    }
    private static Match e253M(Session s, Frame f) {
        return s.literal(f, "->", true, false, K439);
    }
    private static Match e254(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e254M(s, f) : e254C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e254M : TinyExpressionNeutralParser::e254C, K440, K194, K94, K95, K95, "TinyExpressionNeutral::Case", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6985:6994:body/2/ruleRef", false, false, "node", false, K96);
    }
    private static Match e254C(Session s, Frame f) {
        return parseCaseValue_37(s, f);
    }
    private static Match e254M(Session s, Frame f) {
        return parseCaseValue_37(s, f);
    }
    private static Match e255(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e255M(s, f) : e255C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e255M : TinyExpressionNeutralParser::e255C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Default", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7054:7078:body/seq", false, false, "node", false, K4);
    }
    private static Match e255C(Session s, Frame f) {
        return s.sequence(f, K441, K123);
    }
    private static Match e255M(Session s, Frame f) {
        return s.sequence(f, K441, K123);
    }
    private static Match e256(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e256M(s, f) : e256C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e256M : TinyExpressionNeutralParser::e256C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Default", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7054:7063:body/0/literal", false, true, "text", false, K442);
    }
    private static Match e256C(Session s, Frame f) {
        return s.literal(f, "default", true, false, K443);
    }
    private static Match e256M(Session s, Frame f) {
        return s.literal(f, "default", true, false, K443);
    }
    private static Match e257(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e257M(s, f) : e257C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e257M : TinyExpressionNeutralParser::e257C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Default", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7064:7068:body/1/literal", false, true, "text", false, K67);
    }
    private static Match e257C(Session s, Frame f) {
        return s.literal(f, "->", true, false, K439);
    }
    private static Match e257M(Session s, Frame f) {
        return s.literal(f, "->", true, false, K439);
    }
    private static Match e258(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e258M(s, f) : e258C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e258M : TinyExpressionNeutralParser::e258C, K444, K194, K94, K95, K95, "TinyExpressionNeutral::Default", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7069:7078:body/2/ruleRef", false, false, "node", false, K96);
    }
    private static Match e258C(Session s, Frame f) {
        return parseCaseValue_37(s, f);
    }
    private static Match e258M(Session s, Frame f) {
        return parseCaseValue_37(s, f);
    }
    private static Match e259(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e259M(s, f) : e259C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e259M : TinyExpressionNeutralParser::e259C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CaseValue", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7142:7152:body/seq", false, false, "node", false, K4);
    }
    private static Match e259C(Session s, Frame f) {
        return s.sequence(f, K445, K112);
    }
    private static Match e259M(Session s, Frame f) {
        return s.sequence(f, K445, K112);
    }
    private static Match e260(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e260M(s, f) : e260C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e260M : TinyExpressionNeutralParser::e260C, K446, K194, K94, K95, K95, "TinyExpressionNeutral::CaseValue", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7142:7152:body/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e260C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e260M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e261(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e261M(s, f) : e261C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e261M : TinyExpressionNeutralParser::e261C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7261:7299:body/seq", false, false, "node", false, K4);
    }
    private static Match e261C(Session s, Frame f) {
        return s.sequence(f, K447, K299);
    }
    private static Match e261M(Session s, Frame f) {
        return s.sequence(f, K447, K299);
    }
    private static Match e262(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e262M(s, f) : e262C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e262M : TinyExpressionNeutralParser::e262C, K448, K173, K94, K95, K95, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7261:7265:body/0/tokenRef", false, true, "text", false, K449);
    }
    private static Match e262C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K450,K451);
    }
    private static Match e262M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K450,K451);
    }
    private static Match e263(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e263M(s, f) : e263C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e263M : TinyExpressionNeutralParser::e263C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7272:7275:body/1/literal", false, true, "text", false, K217);
    }
    private static Match e263C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e263M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e264(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e264M(s, f) : e264C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e264M : TinyExpressionNeutralParser::e264C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7276:7295:body/2/optional", true, false, "node", false, K166);
    }
    private static Match e264C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e265);
    }
    private static Match e264M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e265);
    }
    private static Match e265(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e265M(s, f) : e265C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e265M : TinyExpressionNeutralParser::e265C, K452, K359, K94, K95, K95, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7278:7287:body/2/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e265C(Session s, Frame f) {
        return parseArguments_43(s, f);
    }
    private static Match e265M(Session s, Frame f) {
        return parseArguments_43(s, f);
    }
    private static Match e266(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e266M(s, f) : e266C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e266M : TinyExpressionNeutralParser::e266C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7296:7299:body/3/literal", false, true, "text", false, K226);
    }
    private static Match e266C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e266M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e267(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e267M(s, f) : e267C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e267M : TinyExpressionNeutralParser::e267C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Name", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7465:7481:body/seq", false, false, "text", false, K4);
    }
    private static Match e267C(Session s, Frame f) {
        return s.sequence(f, K453, K112);
    }
    private static Match e267M(Session s, Frame f) {
        return s.sequence(f, K453, K112);
    }
    private static Match e268(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e268M(s, f) : e268C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e268M : TinyExpressionNeutralParser::e268C, K454, K391, K94, K95, K95, "TinyExpressionNeutral::Name", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7465:7481:body/0/group", false, false, "text", false, K455);
    }
    private static Match e268C(Session s, Frame f) {
        return e269(s, f);
    }
    private static Match e268M(Session s, Frame f) {
        return e269(s, f);
    }
    private static Match e269(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e269M(s, f) : e269C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e269M : TinyExpressionNeutralParser::e269C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Name", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7467:7479:body/0/0/choice", false, false, "text", false, K456);
    }
    private static Match e269C(Session s, Frame f) {
        return s.choice(f,K457,false,null,false);
    }
    private static Match e269M(Session s, Frame f) {
        return s.choice(f,K457,false,null,false);
    }
    private static Match e270(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e270M(s, f) : e270C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e270M : TinyExpressionNeutralParser::e270C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Name", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7467:7472:body/0/0/0/tokenRef", false, true, "text", false, K458);
    }
    private static Match e270C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K459,K460);
    }
    private static Match e270M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K459,K460);
    }
    private static Match e271(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e271M(s, f) : e271C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e271M : TinyExpressionNeutralParser::e271C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Name", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7475:7479:body/0/0/1/tokenRef", false, true, "text", false, K461);
    }
    private static Match e271C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K450,K451);
    }
    private static Match e271M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K450,K451);
    }
    private static Match e272(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e272M(s, f) : e272C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e272M : TinyExpressionNeutralParser::e272C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7571:7980:body/choice", false, false, "mixed", true, K4);
    }
    private static Match e272C(Session s, Frame f) {
        return s.choice(f,K473,false,null,false,K466,K472);
    }
    private static Match e272M(Session s, Frame f) {
        return s.choice(f,K473,false,null,false,K466,K472);
    }
    private static Match e273(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e273M(s, f) : e273C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e273M : TinyExpressionNeutralParser::e273C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7571:7742:body/0/seq", false, false, "mixed", true, K468);
    }
    private static Match e273C(Session s, Frame f) {
        return s.sequence(f, K474, K232);
    }
    private static Match e273M(Session s, Frame f) {
        return s.sequence(f, K474, K232);
    }
    private static Match e274(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e274M(s, f) : e274C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e274M : TinyExpressionNeutralParser::e274C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7571:7581:body/0/0/literal", false, true, "text", false, K475);
    }
    private static Match e274C(Session s, Frame f) {
        return s.literal(f, "external", true, false, K476);
    }
    private static Match e274M(Session s, Frame f) {
        return s.literal(f, "external", true, false, K476);
    }
    private static Match e275(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e275M(s, f) : e275C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e275M : TinyExpressionNeutralParser::e275C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7582:7606:body/0/1/optional", true, false, "text", false, K477);
    }
    private static Match e275C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e276);
    }
    private static Match e275M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e276);
    }
    private static Match e276(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e276M(s, f) : e276C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e276M : TinyExpressionNeutralParser::e276C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7584:7604:body/0/1/0/seq", false, false, "text", false, K478);
    }
    private static Match e276C(Session s, Frame f) {
        return s.sequence(f, K479, K143);
    }
    private static Match e276M(Session s, Frame f) {
        return s.sequence(f, K479, K143);
    }
    private static Match e277(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e277M(s, f) : e277C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e277M : TinyExpressionNeutralParser::e277C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7584:7595:body/0/1/0/0/literal", false, true, "text", false, K477);
    }
    private static Match e277C(Session s, Frame f) {
        return s.literal(f, "returning", true, false, K480);
    }
    private static Match e277M(Session s, Frame f) {
        return s.literal(f, "returning", true, false, K480);
    }
    private static Match e278(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e278M(s, f) : e278C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e278M : TinyExpressionNeutralParser::e278C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7596:7604:body/0/1/0/1/optional", true, false, "text", false, K151);
    }
    private static Match e278C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e279);
    }
    private static Match e278M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e279);
    }
    private static Match e279(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e279M(s, f) : e279C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e279M : TinyExpressionNeutralParser::e279C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7598:7602:body/0/1/0/1/0/literal", false, true, "text", false, K151);
    }
    private static Match e279C(Session s, Frame f) {
        return s.literal(f, "as", true, false, K152);
    }
    private static Match e279M(Session s, Frame f) {
        return s.literal(f, "as", true, false, K152);
    }
    private static Match e280(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e280M(s, f) : e280C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e280M : TinyExpressionNeutralParser::e280C, K481, K187, K94, K95, K95, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7607:7623:body/0/2/tokenRef", false, true, "text", false, K235);
    }
    private static Match e280C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K236,K237);
    }
    private static Match e280M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K236,K237);
    }
    private static Match e281(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e281M(s, f) : e281C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e281M : TinyExpressionNeutralParser::e281C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7630:7637:body/0/3/optional", true, false, "text", false, K344);
    }
    private static Match e281C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e282);
    }
    private static Match e281M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e282);
    }
    private static Match e282(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e282M(s, f) : e282C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e282M : TinyExpressionNeutralParser::e282C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7632:7635:body/0/3/0/literal", false, true, "text", false, K344);
    }
    private static Match e282C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K345);
    }
    private static Match e282M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K345);
    }
    private static Match e283(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e283M(s, f) : e283C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e283M : TinyExpressionNeutralParser::e283C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7644:7708:body/0/4/group", false, false, "mixed", true, K141);
    }
    private static Match e283C(Session s, Frame f) {
        return e284(s, f);
    }
    private static Match e283M(Session s, Frame f) {
        return e284(s, f);
    }
    private static Match e284(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e284M(s, f) : e284C(s, f); s.progress(f); return s.tree ? s.project(r, true) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e284M : TinyExpressionNeutralParser::e284C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7646:7700:body/0/4/0/choice", false, false, "mixed", false, K141);
    }
    private static Match e284C(Session s, Frame f) {
        return s.choice(f,K482,false,null,false);
    }
    private static Match e284M(Session s, Frame f) {
        return s.choice(f,K482,false,null,false);
    }
    private static Match e285(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e285M(s, f) : e285C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e285M : TinyExpressionNeutralParser::e285C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7646:7681:body/0/4/0/0/seq", false, false, "node", true, K141);
    }
    private static Match e285C(Session s, Frame f) {
        return s.sequence(f, K483, K123);
    }
    private static Match e285M(Session s, Frame f) {
        return s.sequence(f, K483, K123);
    }
    private static Match e286(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e286M(s, f) : e286C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e286M : TinyExpressionNeutralParser::e286C, K484, K140, K94, K95, K95, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7646:7655:body/0/4/0/0/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e286C(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e286M(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e287(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e287M(s, f) : e287C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e287M : TinyExpressionNeutralParser::e287C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7667:7670:body/0/4/0/0/1/literal", false, true, "text", false, K141);
    }
    private static Match e287C(Session s, Frame f) {
        return s.literal(f, "#", true, false, K145);
    }
    private static Match e287M(Session s, Frame f) {
        return s.literal(f, "#", true, false, K145);
    }
    private static Match e288(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e288M(s, f) : e288C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e288M : TinyExpressionNeutralParser::e288C, K485, K173, K94, K95, K95, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7671:7681:body/0/4/0/0/2/tokenRef", false, true, "text", false, K148);
    }
    private static Match e288C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e288M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e289(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e289M(s, f) : e289C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e289M : TinyExpressionNeutralParser::e289C, K486, K173, K94, K95, K95, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7690:7700:body/0/4/0/1/tokenRef", false, true, "textAlternative", false, K148);
    }
    private static Match e289C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e289M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e290(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e290M(s, f) : e290C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e290M : TinyExpressionNeutralParser::e290C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7715:7718:body/0/5/literal", false, true, "text", false, K217);
    }
    private static Match e290C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e290M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e291(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e291M(s, f) : e291C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e291M : TinyExpressionNeutralParser::e291C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7719:7738:body/0/6/optional", true, false, "node", false, K166);
    }
    private static Match e291C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e292);
    }
    private static Match e291M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e292);
    }
    private static Match e292(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e292M(s, f) : e292C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e292M : TinyExpressionNeutralParser::e292C, K487, K359, K94, K95, K95, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7721:7730:body/0/6/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e292C(Session s, Frame f) {
        return parseArguments_43(s, f);
    }
    private static Match e292M(Session s, Frame f) {
        return parseArguments_43(s, f);
    }
    private static Match e293(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e293M(s, f) : e293C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e293M : TinyExpressionNeutralParser::e293C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7739:7742:body/0/7/literal", false, true, "text", false, K226);
    }
    private static Match e293C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e293M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e294(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e294M(s, f) : e294C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e294M : TinyExpressionNeutralParser::e294C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7749:7862:body/1/seq", false, false, "mixed", true, K468);
    }
    private static Match e294C(Session s, Frame f) {
        return s.sequence(f, K488, K135);
    }
    private static Match e294M(Session s, Frame f) {
        return s.sequence(f, K488, K135);
    }
    private static Match e295(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e295M(s, f) : e295C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e295M : TinyExpressionNeutralParser::e295C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7749:7759:body/1/0/literal", false, true, "text", false, K475);
    }
    private static Match e295C(Session s, Frame f) {
        return s.literal(f, "external", true, false, K476);
    }
    private static Match e295M(Session s, Frame f) {
        return s.literal(f, "external", true, false, K476);
    }
    private static Match e296(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e296M(s, f) : e296C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e296M : TinyExpressionNeutralParser::e296C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7760:7763:body/1/1/literal", false, true, "text", false, K344);
    }
    private static Match e296C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K345);
    }
    private static Match e296M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K345);
    }
    private static Match e297(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e297M(s, f) : e297C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e297M : TinyExpressionNeutralParser::e297C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7764:7828:body/1/2/group", false, false, "mixed", true, K141);
    }
    private static Match e297C(Session s, Frame f) {
        return e298(s, f);
    }
    private static Match e297M(Session s, Frame f) {
        return e298(s, f);
    }
    private static Match e298(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e298M(s, f) : e298C(s, f); s.progress(f); return s.tree ? s.project(r, true) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e298M : TinyExpressionNeutralParser::e298C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7766:7820:body/1/2/0/choice", false, false, "mixed", false, K141);
    }
    private static Match e298C(Session s, Frame f) {
        return s.choice(f,K489,false,null,false);
    }
    private static Match e298M(Session s, Frame f) {
        return s.choice(f,K489,false,null,false);
    }
    private static Match e299(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e299M(s, f) : e299C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e299M : TinyExpressionNeutralParser::e299C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7766:7801:body/1/2/0/0/seq", false, false, "node", true, K141);
    }
    private static Match e299C(Session s, Frame f) {
        return s.sequence(f, K490, K123);
    }
    private static Match e299M(Session s, Frame f) {
        return s.sequence(f, K490, K123);
    }
    private static Match e300(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e300M(s, f) : e300C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e300M : TinyExpressionNeutralParser::e300C, K491, K140, K94, K95, K95, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7766:7775:body/1/2/0/0/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e300C(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e300M(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e301(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e301M(s, f) : e301C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e301M : TinyExpressionNeutralParser::e301C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7787:7790:body/1/2/0/0/1/literal", false, true, "text", false, K141);
    }
    private static Match e301C(Session s, Frame f) {
        return s.literal(f, "#", true, false, K145);
    }
    private static Match e301M(Session s, Frame f) {
        return s.literal(f, "#", true, false, K145);
    }
    private static Match e302(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e302M(s, f) : e302C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e302M : TinyExpressionNeutralParser::e302C, K492, K173, K94, K95, K95, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7791:7801:body/1/2/0/0/2/tokenRef", false, true, "text", false, K148);
    }
    private static Match e302C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e302M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e303(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e303M(s, f) : e303C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e303M : TinyExpressionNeutralParser::e303C, K493, K173, K94, K95, K95, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7810:7820:body/1/2/0/1/tokenRef", false, true, "textAlternative", false, K148);
    }
    private static Match e303C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e303M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e304(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e304M(s, f) : e304C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e304M : TinyExpressionNeutralParser::e304C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7835:7838:body/1/3/literal", false, true, "text", false, K217);
    }
    private static Match e304C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e304M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e305(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e305M(s, f) : e305C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e305M : TinyExpressionNeutralParser::e305C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7839:7858:body/1/4/optional", true, false, "node", false, K166);
    }
    private static Match e305C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e306);
    }
    private static Match e305M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e306);
    }
    private static Match e306(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e306M(s, f) : e306C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e306M : TinyExpressionNeutralParser::e306C, K494, K359, K94, K95, K95, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7841:7850:body/1/4/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e306C(Session s, Frame f) {
        return parseArguments_43(s, f);
    }
    private static Match e306M(Session s, Frame f) {
        return parseArguments_43(s, f);
    }
    private static Match e307(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e307M(s, f) : e307C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e307M : TinyExpressionNeutralParser::e307C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7859:7862:body/1/5/literal", false, true, "text", false, K226);
    }
    private static Match e307C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e307M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e308(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e308M(s, f) : e308C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e308M : TinyExpressionNeutralParser::e308C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7869:7980:body/2/seq", false, false, "mixed", true, K495);
    }
    private static Match e308C(Session s, Frame f) {
        return s.sequence(f, K496, K212);
    }
    private static Match e308M(Session s, Frame f) {
        return s.sequence(f, K496, K212);
    }
    private static Match e309(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e309M(s, f) : e309C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e309M : TinyExpressionNeutralParser::e309C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7869:7879:body/2/0/literal", false, true, "text", false, K475);
    }
    private static Match e309C(Session s, Frame f) {
        return s.literal(f, "external", true, false, K476);
    }
    private static Match e309M(Session s, Frame f) {
        return s.literal(f, "external", true, false, K476);
    }
    private static Match e310(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e310M(s, f) : e310C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e310M : TinyExpressionNeutralParser::e310C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7880:7946:body/2/1/group", false, false, "mixed", true, K141);
    }
    private static Match e310C(Session s, Frame f) {
        return e311(s, f);
    }
    private static Match e310M(Session s, Frame f) {
        return e311(s, f);
    }
    private static Match e311(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e311M(s, f) : e311C(s, f); s.progress(f); return s.tree ? s.project(r, true) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e311M : TinyExpressionNeutralParser::e311C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7882:7938:body/2/1/0/choice", false, false, "mixed", false, K141);
    }
    private static Match e311C(Session s, Frame f) {
        return s.choice(f,K497,false,null,false);
    }
    private static Match e311M(Session s, Frame f) {
        return s.choice(f,K497,false,null,false);
    }
    private static Match e312(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e312M(s, f) : e312C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e312M : TinyExpressionNeutralParser::e312C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7882:7923:body/2/1/0/0/seq", false, false, "node", true, K141);
    }
    private static Match e312C(Session s, Frame f) {
        return s.sequence(f, K498, K123);
    }
    private static Match e312M(Session s, Frame f) {
        return s.sequence(f, K498, K123);
    }
    private static Match e313(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e313M(s, f) : e313C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e313M : TinyExpressionNeutralParser::e313C, K499, K140, K94, K95, K95, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7882:7897:body/2/1/0/0/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e313C(Session s, Frame f) {
        return parseCalleeClassName_41(s, f);
    }
    private static Match e313M(Session s, Frame f) {
        return parseCalleeClassName_41(s, f);
    }
    private static Match e314(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e314M(s, f) : e314C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e314M : TinyExpressionNeutralParser::e314C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7909:7912:body/2/1/0/0/1/literal", false, true, "text", false, K141);
    }
    private static Match e314C(Session s, Frame f) {
        return s.literal(f, "#", true, false, K145);
    }
    private static Match e314M(Session s, Frame f) {
        return s.literal(f, "#", true, false, K145);
    }
    private static Match e315(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e315M(s, f) : e315C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e315M : TinyExpressionNeutralParser::e315C, K500, K173, K94, K95, K95, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7913:7923:body/2/1/0/0/2/tokenRef", false, true, "text", false, K148);
    }
    private static Match e315C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e315M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e316(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e316M(s, f) : e316C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e316M : TinyExpressionNeutralParser::e316C, K501, K173, K94, K95, K95, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7932:7938:body/2/1/0/1/tokenRef", false, true, "textAlternative", false, K502);
    }
    private static Match e316C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K503,K504);
    }
    private static Match e316M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K503,K504);
    }
    private static Match e317(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e317M(s, f) : e317C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e317M : TinyExpressionNeutralParser::e317C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7953:7956:body/2/2/literal", false, true, "text", false, K217);
    }
    private static Match e317C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e317M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e318(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e318M(s, f) : e318C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e318M : TinyExpressionNeutralParser::e318C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7957:7976:body/2/3/optional", true, false, "node", false, K166);
    }
    private static Match e318C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e319);
    }
    private static Match e318M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e319);
    }
    private static Match e319(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e319M(s, f) : e319C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e319M : TinyExpressionNeutralParser::e319C, K505, K359, K94, K95, K95, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7959:7968:body/2/3/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e319C(Session s, Frame f) {
        return parseArguments_43(s, f);
    }
    private static Match e319M(Session s, Frame f) {
        return parseArguments_43(s, f);
    }
    private static Match e320(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e320M(s, f) : e320C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e320M : TinyExpressionNeutralParser::e320C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7977:7980:body/2/4/literal", false, true, "text", false, K226);
    }
    private static Match e320C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e320M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e321(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e321M(s, f) : e321C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e321M : TinyExpressionNeutralParser::e321C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CalleeClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8053:8090:body/seq", false, false, "text", false, K4);
    }
    private static Match e321C(Session s, Frame f) {
        return s.sequence(f, K506, K143);
    }
    private static Match e321M(Session s, Frame f) {
        return s.sequence(f, K506, K143);
    }
    private static Match e322(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e322M(s, f) : e322C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e322M : TinyExpressionNeutralParser::e322C, K507, K159, K94, K95, K95, "TinyExpressionNeutral::CalleeClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8053:8059:body/0/tokenRef", false, true, "text", false, K502);
    }
    private static Match e322C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K503,K504);
    }
    private static Match e322M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K503,K504);
    }
    private static Match e323(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e323M(s, f) : e323C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e323M : TinyExpressionNeutralParser::e323C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CalleeClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8066:8090:body/1/repeat", true, false, "text", false, K160);
    }
    private static Match e323C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e324, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e323M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e324, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e324(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e324M(s, f) : e324C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e324M : TinyExpressionNeutralParser::e324C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CalleeClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8068:8082:body/1/0/seq", false, false, "text", false, K160);
    }
    private static Match e324C(Session s, Frame f) {
        return s.sequence(f, K508, K143);
    }
    private static Match e324M(Session s, Frame f) {
        return s.sequence(f, K508, K143);
    }
    private static Match e325(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e325M(s, f) : e325C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e325M : TinyExpressionNeutralParser::e325C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::CalleeClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8068:8071:body/1/0/0/literal", false, true, "text", false, K160);
    }
    private static Match e325C(Session s, Frame f) {
        return s.literal(f, ".", true, false, K162);
    }
    private static Match e325M(Session s, Frame f) {
        return s.literal(f, ".", true, false, K162);
    }
    private static Match e326(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e326M(s, f) : e326C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e326M : TinyExpressionNeutralParser::e326C, K509, K164, K94, K95, K95, "TinyExpressionNeutral::CalleeClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8072:8082:body/1/0/1/tokenRef", false, true, "text", false, K148);
    }
    private static Match e326C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e326M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e327(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e327M(s, f) : e327C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e327M : TinyExpressionNeutralParser::e327C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8143:8226:body/seq", false, false, "node", false, K4);
    }
    private static Match e327C(Session s, Frame f) {
        return s.sequence(f, K510, K212);
    }
    private static Match e327M(Session s, Frame f) {
        return s.sequence(f, K510, K212);
    }
    private static Match e328(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e328M(s, f) : e328C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e328M : TinyExpressionNeutralParser::e328C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8143:8181:body/0/group", false, false, "text", true, K511);
    }
    private static Match e328C(Session s, Frame f) {
        return e329(s, f);
    }
    private static Match e328M(Session s, Frame f) {
        return e329(s, f);
    }
    private static Match e329(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e329M(s, f) : e329C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e329M : TinyExpressionNeutralParser::e329C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8145:8179:body/0/0/choice", false, false, "text", false, K511);
    }
    private static Match e329C(Session s, Frame f) {
        return s.choice(f,K516,false,null,false,K515);
    }
    private static Match e329M(Session s, Frame f) {
        return s.choice(f,K516,false,null,false,K515);
    }
    private static Match e330(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e330M(s, f) : e330C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e330M : TinyExpressionNeutralParser::e330C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8145:8166:body/0/0/0/seq", false, false, "text", true, K511);
    }
    private static Match e330C(Session s, Frame f) {
        return s.sequence(f, K517, K143);
    }
    private static Match e330M(Session s, Frame f) {
        return s.sequence(f, K517, K143);
    }
    private static Match e331(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e331M(s, f) : e331C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e331M : TinyExpressionNeutralParser::e331C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8145:8151:body/0/0/0/0/literal", false, true, "text", false, K518);
    }
    private static Match e331C(Session s, Frame f) {
        return s.literal(f, "call", true, false, K519);
    }
    private static Match e331M(Session s, Frame f) {
        return s.literal(f, "call", true, false, K519);
    }
    private static Match e332(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e332M(s, f) : e332C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e332M : TinyExpressionNeutralParser::e332C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8152:8166:body/0/0/0/1/optional", true, false, "text", false, K520);
    }
    private static Match e332C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e333);
    }
    private static Match e332M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e333);
    }
    private static Match e333(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e333M(s, f) : e333C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e333M : TinyExpressionNeutralParser::e333C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8154:8164:body/0/0/0/1/0/literal", false, true, "text", false, K520);
    }
    private static Match e333C(Session s, Frame f) {
        return s.literal(f, "internal", true, false, K521);
    }
    private static Match e333M(Session s, Frame f) {
        return s.literal(f, "internal", true, false, K521);
    }
    private static Match e334(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e334M(s, f) : e334C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e334M : TinyExpressionNeutralParser::e334C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8169:8179:body/0/0/1/literal", false, true, "text", false, K520);
    }
    private static Match e334C(Session s, Frame f) {
        return s.literal(f, "internal", true, false, K521);
    }
    private static Match e334M(Session s, Frame f) {
        return s.literal(f, "internal", true, false, K521);
    }
    private static Match e335(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e335M(s, f) : e335C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e335M : TinyExpressionNeutralParser::e335C, K522, K173, K94, K95, K95, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8182:8192:body/1/tokenRef", false, true, "text", false, K148);
    }
    private static Match e335C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e335M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K149,K150);
    }
    private static Match e336(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e336M(s, f) : e336C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e336M : TinyExpressionNeutralParser::e336C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8199:8202:body/2/literal", false, true, "text", false, K217);
    }
    private static Match e336C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e336M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K218);
    }
    private static Match e337(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e337M(s, f) : e337C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e337M : TinyExpressionNeutralParser::e337C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8203:8222:body/3/optional", true, false, "node", false, K166);
    }
    private static Match e337C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e338);
    }
    private static Match e337M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e338);
    }
    private static Match e338(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e338M(s, f) : e338C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e338M : TinyExpressionNeutralParser::e338C, K523, K359, K94, K95, K95, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8205:8214:body/3/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e338C(Session s, Frame f) {
        return parseArguments_43(s, f);
    }
    private static Match e338M(Session s, Frame f) {
        return parseArguments_43(s, f);
    }
    private static Match e339(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e339M(s, f) : e339C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e339M : TinyExpressionNeutralParser::e339C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8223:8226:body/4/literal", false, true, "text", false, K226);
    }
    private static Match e339C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e339M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K227);
    }
    private static Match e340(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e340M(s, f) : e340C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e340M : TinyExpressionNeutralParser::e340C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Arguments", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8285:8326:body/seq", false, false, "node", true, K4);
    }
    private static Match e340C(Session s, Frame f) {
        return s.sequence(f, K524, K143);
    }
    private static Match e340M(Session s, Frame f) {
        return s.sequence(f, K524, K143);
    }
    private static Match e341(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e341M(s, f) : e341C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e341M : TinyExpressionNeutralParser::e341C, K525, K247, K94, K95, K95, "TinyExpressionNeutral::Arguments", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8285:8293:body/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e341C(Session s, Frame f) {
        return parseArgument_44(s, f);
    }
    private static Match e341M(Session s, Frame f) {
        return parseArgument_44(s, f);
    }
    private static Match e342(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e342M(s, f) : e342C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e342M : TinyExpressionNeutralParser::e342C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Arguments", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8302:8326:body/1/repeat", true, false, "node", true, K222);
    }
    private static Match e342C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e343, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e342M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e343, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e343(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e343M(s, f) : e343C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e343M : TinyExpressionNeutralParser::e343C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Arguments", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8304:8316:body/1/0/seq", false, false, "node", false, K222);
    }
    private static Match e343C(Session s, Frame f) {
        return s.sequence(f, K526, K143);
    }
    private static Match e343M(Session s, Frame f) {
        return s.sequence(f, K526, K143);
    }
    private static Match e344(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e344M(s, f) : e344C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e344M : TinyExpressionNeutralParser::e344C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Arguments", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8304:8307:body/1/0/0/literal", false, true, "text", false, K222);
    }
    private static Match e344C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K224);
    }
    private static Match e344M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K224);
    }
    private static Match e345(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e345M(s, f) : e345C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e345M : TinyExpressionNeutralParser::e345C, K527, K247, K94, K95, K95, "TinyExpressionNeutral::Arguments", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8308:8316:body/1/0/1/ruleRef", false, false, "node", false, K96);
    }
    private static Match e345C(Session s, Frame f) {
        return parseArgument_44(s, f);
    }
    private static Match e345M(Session s, Frame f) {
        return parseArgument_44(s, f);
    }
    private static Match e346(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e346M(s, f) : e346C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e346M : TinyExpressionNeutralParser::e346C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Argument", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8428:8499:body/seq", false, false, "node", true, K4);
    }
    private static Match e346C(Session s, Frame f) {
        return s.sequence(f, K528, K143);
    }
    private static Match e346M(Session s, Frame f) {
        return s.sequence(f, K528, K143);
    }
    private static Match e347(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e347M(s, f) : e347C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e347M : TinyExpressionNeutralParser::e347C, K529, K194, K94, K95, K95, "TinyExpressionNeutral::Argument", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8428:8438:body/0/ruleRef", false, false, "node", false, K96);
    }
    private static Match e347C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e347M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e348(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e348M(s, f) : e348C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e348M : TinyExpressionNeutralParser::e348C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Argument", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8446:8499:body/1/optional", true, false, "node", true, K411);
    }
    private static Match e348C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e349);
    }
    private static Match e348M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e349);
    }
    private static Match e349(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e349M(s, f) : e349C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e349M : TinyExpressionNeutralParser::e349C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Argument", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8448:8487:body/1/0/seq", false, false, "node", true, K411);
    }
    private static Match e349C(Session s, Frame f) {
        return s.sequence(f, K530, K299);
    }
    private static Match e349M(Session s, Frame f) {
        return s.sequence(f, K530, K299);
    }
    private static Match e350(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e350M(s, f) : e350C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e350M : TinyExpressionNeutralParser::e350C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Argument", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8448:8451:body/1/0/0/literal", false, true, "text", false, K413);
    }
    private static Match e350C(Session s, Frame f) {
        return s.literal(f, "?", true, false, K414);
    }
    private static Match e350M(Session s, Frame f) {
        return s.literal(f, "?", true, false, K414);
    }
    private static Match e351(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e351M(s, f) : e351C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e351M : TinyExpressionNeutralParser::e351C, K531, K416, K94, K95, K95, "TinyExpressionNeutral::Argument", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8452:8462:body/1/0/1/ruleRef", false, false, "node", false, K96);
    }
    private static Match e351C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e351M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e352(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e352M(s, f) : e352C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e352M : TinyExpressionNeutralParser::e352C, K85, K85, K85, K86, K86, "TinyExpressionNeutral::Argument", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8473:8476:body/1/0/2/literal", false, true, "text", false, K344);
    }
    private static Match e352C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K345);
    }
    private static Match e352M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K345);
    }
    private static Match e353(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e353M(s, f) : e353C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e353M : TinyExpressionNeutralParser::e353C, K532, K418, K94, K95, K95, "TinyExpressionNeutral::Argument", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8477:8487:body/1/0/3/ruleRef", false, false, "node", false, K96);
    }
    private static Match e353C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e353M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static final Ll1Machine.Op[] LL1 = ll1Table();
    private static Ll1Machine.Op[] ll1Table() {
        var ops = new Ll1Machine.Op[108];
        ll1Table0(ops);
        return ops;
    }
    private static void ll1Table0(Ll1Machine.Op[] ops) {
        ops[38] = Ll1Machine.choice(null, 0, new Ll1Machine.Edge(39, new int[]{43,43}), new Ll1Machine.Edge(40, new int[]{45,45}));
        ops[39] = Ll1Machine.literal(null, "+", false);
        ops[40] = Ll1Machine.literal(null, "-", false);
        ops[41] = Ll1Machine.choice(null, 0, new Ll1Machine.Edge(42, new int[]{42,42}), new Ll1Machine.Edge(43, new int[]{47,47}));
        ops[42] = Ll1Machine.literal(null, "*", false);
        ops[43] = Ll1Machine.literal(null, "/", false);
        ops[52] = Ll1Machine.sequence(null, new int[]{53});
        ops[53] = Ll1Machine.choice(null, 0, new Ll1Machine.Edge(54, new int[]{115,115}), new Ll1Machine.Edge(55, new int[]{83,83}));
        ops[54] = Ll1Machine.literal(null, "string", false);
        ops[55] = Ll1Machine.literal(null, "String", false);
    }
    private static final String[] K0 = new String[]{"Formula","CodeBlock","ImportDeclaration","ClassName","TypeRef","VariableDeclaration","Description","OnlyIfAbsent","Annotation","AnnotationParameter","MethodDeclaration","MethodParameters","MethodParameter","Expression","And","Xor","Comparison","CompareOp","Membership","Additive","AddOp","Multiplicative","MulOp","Postfix","Suffix","Slice","MemberCall","Primary","Numeral","Text","Variable","Cast","Paren","If","Match","Case","Default","CaseValue","Function","Name","External","CalleeClassName","Call","Arguments","Argument"};
    private static final Map<String,String> K1 = Map.ofEntries();
    private static final Fields K2 = new Fields(new Field("codeBlocks",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2497:2506:body/0/0/ruleRef/capture/0"},"node","list"),new Field("imports",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2523:2540:body/1/0/ruleRef/capture/0"},"node","list"),new Field("declarations",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2554:2573:body/2/0/ruleRef/capture/0"},"node","list"),new Field("annotations",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2596:2606:body/3/0/ruleRef/capture/0"},"node","list"),new Field("expression",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2622:2632:body/4/ruleRef/capture/0"},"node","scalar"),new Field("methods",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2647:2664:body/5/0/ruleRef/capture/0"},"node","list"));
    private static final Effect[] K3 = new Effect[]{};
    private static final Label[] K4 = new Label[]{};
    private static final Label[] K5 = new Label[]{Label.of("FormulaParser")};
    private static final Fields K6 = new Fields(new Field("source",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2738:2789:body/0/group/capture/0"},"text","scalar"));
    private static final Label[] K7 = new Label[]{Label.of("CodeBlockParser")};
    private static final Fields K8 = new Fields(new Field("className",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2888:2897:body/1/ruleRef/capture/0"},"node","scalar"),new Field("method",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2915:2925:body/2/0/1/tokenRef/capture/0"},"text","optional"),new Field("alias",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2941:2951:body/4/tokenRef/capture/0"},"text","scalar"));
    private static final Label[] K9 = new Label[]{Label.of("'import'"),Label.of("'as'"),Label.of("';'")};
    private static final Fields K10 = new Fields(new Field("head",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3029:3039:body/0/tokenRef/capture/0"},"text","scalar"),new Field("tail",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3052:3062:body/1/0/1/tokenRef/capture/0"},"text","list"));
    private static final Label[] K11 = new Label[]{Label.of("ClassNameParser")};
    private static final Fields K12 = new Fields(new Field("explicit",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3135:3137:body/0/0/tokenRef/capture/0"},"text","optional"),new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3150:3159:body/1/tokenRef/capture/0"},"text","scalar"));
    private static final Label[] K13 = new Label[]{Label.of("TypeRefParser")};
    private static final Fields K14 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3341:3351:body/2/tokenRef/capture/0"},"text","scalar"),new Field("type",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3360:3367:body/3/0/ruleRef/capture/0"},"node","optional"),new Field("onlyIfAbsent",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3390:3402:body/4/0/1/0/ruleRef/capture/0"},"node","optional"),new Field("value",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3419:3429:body/4/0/2/ruleRef/capture/0"},"node","optional"),new Field("description",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3445:3456:body/5/0/ruleRef/capture/0"},"text","optional"));
    private static final Label[] K15 = new Label[]{Label.of("'variable'"),Label.of("'var'"),Label.of("'$'"),Label.of("';'")};
    private static final Fields K16 = Fields.NONE;
    private static final Label[] K17 = new Label[]{Label.of("'description'"),Label.of("'='")};
    private static final Label[] K18 = new Label[]{Label.of("'if'"),Label.of("'not'"),Label.of("'exists'")};
    private static final Fields K19 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3666:3676:body/1/tokenRef/capture/0"},"text","scalar"),new Field("parameters",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3689:3708:body/3/0/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3727:3746:body/3/0/1/0/1/ruleRef/capture/0"},"node","list"));
    private static final Label[] K20 = new Label[]{Label.of("'@'"),Label.of("'('"),Label.of("')'")};
    private static final Fields K21 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3849:3859:body/0/tokenRef/capture/0"},"text","scalar"),new Field("value",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3870:3880:body/2/ruleRef/capture/0"},"node","scalar"));
    private static final Label[] K22 = new Label[]{Label.of("'='")};
    private static final Fields K23 = new Fields(new Field("type",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4016:4032:body/0/tokenRef/capture/0"},"text","scalar"),new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4039:4049:body/1/tokenRef/capture/0"},"text","scalar"),new Field("parameters",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4062:4078:body/3/0/ruleRef/capture/0"},"node","optional"),new Field("expression",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4101:4111:body/6/ruleRef/capture/0"},"node","scalar"));
    private static final Label[] K24 = new Label[]{Label.of("'('"),Label.of("')'"),Label.of("'{'"),Label.of("'}'")};
    private static final Fields K25 = new Fields(new Field("values",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4200:4215:body/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4230:4245:body/1/0/1/ruleRef/capture/0"},"node","list"));
    private static final Label[] K26 = new Label[]{Label.of("MethodParametersParser")};
    private static final Fields K27 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4334:4344:body/1/tokenRef/capture/0"},"text","scalar"),new Field("type",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4358:4374:body/2/0/1/tokenRef/capture/0"},"text","optional"));
    private static final Label[] K28 = new Label[]{Label.of("'$'")};
    private static final Fields K29 = new Fields(new Field("left",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4542:4545:body/0/ruleRef/capture/0"},"node","scalar"),new Field("op",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4554:4557:body/1/0/0/literal/capture/0"},"text","list"),new Field("right",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4562:4565:body/1/0/1/ruleRef/capture/0"},"node","list"));
    private static final Label[] K30 = new Label[]{Label.of("ExpressionParser")};
    private static final Fields K31 = new Fields(new Field("left",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4666:4669:body/0/ruleRef/capture/0"},"node","scalar"),new Field("op",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4678:4681:body/1/0/0/literal/capture/0"},"text","list"),new Field("right",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4686:4689:body/1/0/1/ruleRef/capture/0"},"node","list"));
    private static final Label[] K32 = new Label[]{Label.of("AndParser")};
    private static final Fields K33 = new Fields(new Field("left",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4790:4800:body/0/ruleRef/capture/0"},"node","scalar"),new Field("op",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4809:4812:body/1/0/0/literal/capture/0"},"text","list"),new Field("right",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4817:4827:body/1/0/1/ruleRef/capture/0"},"node","list"));
    private static final Label[] K34 = new Label[]{Label.of("XorParser")};
    private static final Fields K35 = new Fields(new Field("left",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4906:4916:body/0/ruleRef/capture/0"},"node","scalar"),new Field("op",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4925:4934:body/1/0/0/ruleRef/capture/0"},"text","optional"),new Field("right",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4939:4949:body/1/0/1/ruleRef/capture/0"},"node","optional"));
    private static final Label[] K36 = new Label[]{Label.of("ComparisonParser")};
    private static final Label[] K37 = new Label[]{Label.of("'=='"),Label.of("'!='"),Label.of("'<='"),Label.of("'>='"),Label.of("'<'"),Label.of("'>'")};
    private static final Fields K38 = new Fields(new Field("value",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5086:5094:body/0/ruleRef/capture/0"},"node","scalar"),new Field("candidates",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5111:5120:body/1/0/2/ruleRef/capture/0"},"node","optional"));
    private static final Label[] K39 = new Label[]{Label.of("MembershipParser")};
    private static final Fields K40 = new Fields(new Field("left",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5241:5255:body/0/ruleRef/capture/0"},"node","scalar"),new Field("op",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5264:5269:body/1/0/0/ruleRef/capture/0"},"text","list"),new Field("right",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5274:5288:body/1/0/1/ruleRef/capture/0"},"node","list"));
    private static final Label[] K41 = new Label[]{Label.of("AdditiveParser")};
    private static final Label[] K42 = new Label[]{Label.of("'+'"),Label.of("'-'")};
    private static final Fields K43 = new Fields(new Field("left",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5436:5443:body/0/ruleRef/capture/0"},"node","scalar"),new Field("op",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5452:5457:body/1/0/0/ruleRef/capture/0"},"text","list"),new Field("right",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5462:5469:body/1/0/1/ruleRef/capture/0"},"node","list"));
    private static final Label[] K44 = new Label[]{Label.of("MultiplicativeParser")};
    private static final Label[] K45 = new Label[]{Label.of("'*'"),Label.of("'/'")};
    private static final Fields K46 = new Fields(new Field("base",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5565:5572:body/0/ruleRef/capture/0"},"mixed","scalar"),new Field("suffixes",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5581:5587:body/1/0/ruleRef/capture/0"},"mixed","list"));
    private static final Label[] K47 = new Label[]{Label.of("PostfixParser")};
    private static final Label[] K48 = new Label[]{Label.of("'['"),Label.of("':'"),Label.of("']'"),Label.of("'('"),Label.of("')'")};
    private static final Fields K49 = new Fields(new Field("start",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5701:5711:body/1/0/ruleRef/capture/0"},"node","optional"),new Field("end",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5727:5737:body/3/0/ruleRef/capture/0"},"node","optional"),new Field("step",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5751:5761:body/4/0/1/ruleRef/capture/0"},"node","optional"));
    private static final Label[] K50 = new Label[]{Label.of("'['"),Label.of("':'"),Label.of("']'")};
    private static final Fields K51 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5838:5844:body/0/tokenRef/capture/0"},"text","scalar"),new Field("args",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5857:5866:body/2/0/ruleRef/capture/0"},"node","optional"));
    private static final Label[] K52 = new Label[]{Label.of("'('"),Label.of("')'")};
    private static final Label[] K53 = new Label[]{Label.of("'if'"),Label.of("'('"),Label.of("')'"),Label.of("'{'"),Label.of("'}'"),Label.of("'else'"),Label.of("'match'"),Label.of("','"),Label.of("'$'")};
    private static final Fields K54 = new Fields(new Field("text",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6084:6090:body/0/tokenRef/capture/0"},"text","scalar"));
    private static final Label[] K55 = new Label[]{Label.of("NumeralParser")};
    private static final Fields K56 = new Fields(new Field("text",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6143:6149:body/0/tokenRef/capture/0"},"text","scalar"));
    private static final Label[] K57 = new Label[]{Label.of("TextParser")};
    private static final Fields K58 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6220:6230:body/1/tokenRef/capture/0"},"text","scalar"),new Field("type",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6239:6246:body/2/0/ruleRef/capture/0"},"node","optional"));
    private static final Fields K59 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6337:6347:body/4/tokenRef/capture/0"},"text","scalar"));
    private static final Label[] K60 = new Label[]{Label.of("'('"),Label.of("'string'"),Label.of("'String'"),Label.of("')'"),Label.of("'$'")};
    private static final Fields K61 = new Fields(new Field("value",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6474:6484:body/1/ruleRef/capture/0"},"node","scalar"),new Field("thenExpr",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6498:6508:body/2/0/1/ruleRef/capture/0"},"node","optional"),new Field("elseExpr",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6523:6533:body/2/0/3/ruleRef/capture/0"},"node","optional"));
    private static final Fields K62 = new Fields(new Field("condition",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6626:6636:body/2/ruleRef/capture/0"},"node","scalar"),new Field("thenExpr",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6656:6666:body/5/ruleRef/capture/0"},"node","scalar"),new Field("elseExpr",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6692:6702:body/9/ruleRef/capture/0"},"node","scalar"));
    private static final Label[] K63 = new Label[]{Label.of("'if'"),Label.of("'('"),Label.of("')'"),Label.of("'{'"),Label.of("'}'"),Label.of("'else'")};
    private static final Fields K64 = new Fields(new Field("cases",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6840:6844:body/2/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6858:6862:body/3/0/1/ruleRef/capture/0"},"node","list"),new Field("defaultCase",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6876:6883:body/5/ruleRef/capture/0"},"node","scalar"));
    private static final Label[] K65 = new Label[]{Label.of("'match'"),Label.of("'{'"),Label.of("','"),Label.of("'}'")};
    private static final Fields K66 = new Fields(new Field("condition",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6958:6968:body/0/ruleRef/capture/0"},"node","scalar"),new Field("value",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6985:6994:body/2/ruleRef/capture/0"},"node","scalar"));
    private static final Label[] K67 = new Label[]{Label.of("'->'")};
    private static final Fields K68 = new Fields(new Field("value",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7069:7078:body/2/ruleRef/capture/0"},"node","scalar"));
    private static final Label[] K69 = new Label[]{Label.of("'default'"),Label.of("'->'")};
    private static final Fields K70 = new Fields(new Field("value",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7142:7152:body/0/ruleRef/capture/0"},"node","scalar"));
    private static final Label[] K71 = new Label[]{Label.of("CaseValueParser")};
    private static final Fields K72 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7261:7265:body/0/tokenRef/capture/0"},"text","scalar"),new Field("args",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7278:7287:body/2/0/ruleRef/capture/0"},"node","optional"));
    private static final Fields K73 = new Fields(new Field("text",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7465:7481:body/0/group/capture/0"},"text","scalar"));
    private static final Label[] K74 = new Label[]{Label.of("NameParser")};
    private static final Fields K75 = new Fields(new Field("type",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7607:7623:body/0/2/tokenRef/capture/0"},"text","optional"),new Field("className",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7646:7655:body/0/4/0/0/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7766:7775:body/1/2/0/0/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7882:7897:body/2/1/0/0/0/ruleRef/capture/0"},"node","optional"),new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7671:7681:body/0/4/0/0/2/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7690:7700:body/0/4/0/1/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7791:7801:body/1/2/0/0/2/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7810:7820:body/1/2/0/1/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7913:7923:body/2/1/0/0/2/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7932:7938:body/2/1/0/1/tokenRef/capture/0"},"text","scalar"),new Field("args",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7721:7730:body/0/6/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7841:7850:body/1/4/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7959:7968:body/2/3/0/ruleRef/capture/0"},"node","optional"));
    private static final Label[] K76 = new Label[]{Label.of("'external'"),Label.of("'('"),Label.of("')'"),Label.of("':'")};
    private static final Fields K77 = new Fields(new Field("head",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8053:8059:body/0/tokenRef/capture/0"},"text","scalar"),new Field("tail",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8072:8082:body/1/0/1/tokenRef/capture/0"},"text","list"));
    private static final Label[] K78 = new Label[]{Label.of("CalleeClassNameParser")};
    private static final Fields K79 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8182:8192:body/1/tokenRef/capture/0"},"text","scalar"),new Field("args",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8205:8214:body/3/0/ruleRef/capture/0"},"node","optional"));
    private static final Label[] K80 = new Label[]{Label.of("'internal'"),Label.of("'('"),Label.of("')'")};
    private static final Fields K81 = new Fields(new Field("values",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8285:8293:body/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8308:8316:body/1/0/1/ruleRef/capture/0"},"node","list"));
    private static final Label[] K82 = new Label[]{Label.of("ArgumentsParser")};
    private static final Fields K83 = new Fields(new Field("value",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8428:8438:body/0/ruleRef/capture/0"},"node","scalar"),new Field("thenExpr",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8452:8462:body/1/0/1/ruleRef/capture/0"},"node","optional"),new Field("elseExpr",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8477:8487:body/1/0/3/ruleRef/capture/0"},"node","optional"));
    private static final Label[] K84 = new Label[]{Label.of("ArgumentParser")};
    private static final String[] K85 = new String[]{};
    private static final boolean[] K86 = new boolean[]{};
    private static final Delimiters K87 = new Delimiters(false,new Delimiter("characters",null,null,new int[]{9,10,11,12,13,32},null,null),new Delimiter("lineComment","//",null,new int[]{},null,null),new Delimiter("blockComment","/*","*/",new int[]{},null,null));
    private static final Delimiters[] K88 = new Delimiters[]{K87,K87,K87,K87,K87,K87,K87};
    private static final Trivia K89 = new Trivia(K87,null,K88,null,null);
    private static final Call[] K90 = new Call[]{TinyExpressionNeutralParser::e1,TinyExpressionNeutralParser::e3,TinyExpressionNeutralParser::e5,TinyExpressionNeutralParser::e7,TinyExpressionNeutralParser::e9,TinyExpressionNeutralParser::e10,TinyExpressionNeutralParser::e12};
    private static final Label[] K91 = new Label[]{Label.of("Repeat")};
    private static final String[] K92 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2497:2506:body/0/0/ruleRef/capture/0"};
    private static final String[] K93 = new String[]{"codeBlocks"};
    private static final String[] K94 = new String[]{"consumedExtent"};
    private static final boolean[] K95 = new boolean[]{false};
    private static final Label[] K96 = new Label[]{Label.of("__CaptureSite")};
    private static final String[] K97 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2523:2540:body/1/0/ruleRef/capture/0"};
    private static final String[] K98 = new String[]{"imports"};
    private static final String[] K99 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2554:2573:body/2/0/ruleRef/capture/0"};
    private static final String[] K100 = new String[]{"declarations"};
    private static final Label[] K101 = new Label[]{Label.of("'$'"),Label.of("';'")};
    private static final String[] K102 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2596:2606:body/3/0/ruleRef/capture/0"};
    private static final String[] K103 = new String[]{"annotations"};
    private static final String[] K104 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2622:2632:body/4/ruleRef/capture/0"};
    private static final String[] K105 = new String[]{"expression"};
    private static final String[] K106 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2647:2664:body/5/0/ruleRef/capture/0"};
    private static final String[] K107 = new String[]{"methods"};
    private static final Label[] K108 = new Label[]{Label.of("EOFParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K109 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EOF,"",0,0,List.of())))))));
    private static final Label K110 = Label.of("EOFParser");
    private static final Delimiters[] K111 = new Delimiters[]{K87};
    private static final Trivia K112 = new Trivia(K87,null,K111,null,null);
    private static final Call[] K113 = new Call[]{TinyExpressionNeutralParser::e14};
    private static final String[] K114 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2738:2789:body/0/group/capture/0"};
    private static final String[] K115 = new String[]{"source"};
    private static final Label[] K116 = new Label[]{Label.of("CodeBlockGroup0Parser"),Label.of("__CaptureSite")};
    private static final Label[] K117 = new Label[]{Label.of("CodeBlockGroup0Parser")};
    private static final Call[] K118 = new Call[]{TinyExpressionNeutralParser::e16,TinyExpressionNeutralParser::e17};
    private static final Label[] K119 = new Label[]{Label.of("LONG_CODE_BLOCKParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K120 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BOL,"",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CAPTURE,"fence",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",4,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"`",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,":",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r\n",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\n",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BOL,"",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BACKREF,"fence",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EOL,"",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.ANY,"",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BOL,"",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BACKREF,"fence",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r\n",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\n",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EOF,"",0,0,List.of())))))))))))))))));
    private static final Label K121 = Label.of("LONG_CODE_BLOCKParser");
    private static final Delimiters[] K122 = new Delimiters[]{K87,K87,K87};
    private static final Trivia K123 = new Trivia(K87,null,K122,null,null);
    private static final Call[] K124 = new Call[]{TinyExpressionNeutralParser::e18,TinyExpressionNeutralParser::e19,TinyExpressionNeutralParser::e20};
    private static final Label[] K125 = new Label[]{Label.of("CODE_STARTParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K126 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BOL,"",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"```",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,":",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r\n",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\n",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EOF,"",0,0,List.of())))))))))))))))));
    private static final Label K127 = Label.of("CODE_STARTParser");
    private static final Label[] K128 = new Label[]{Label.of("CODE_BODYParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K129 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"```",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.ANY,"",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LOOK,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"```",0,0,List.of())))))))))))))))))));
    private static final Label K130 = Label.of("CODE_BODYParser");
    private static final Label[] K131 = new Label[]{Label.of("CODE_ENDParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K132 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BOL,"",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"```",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r\n",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\n",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EOF,"",0,0,List.of())))))))))))))))));
    private static final Label K133 = Label.of("CODE_ENDParser");
    private static final Delimiters[] K134 = new Delimiters[]{K87,K87,K87,K87,K87,K87};
    private static final Trivia K135 = new Trivia(K87,null,K134,null,null);
    private static final Call[] K136 = new Call[]{TinyExpressionNeutralParser::e22,TinyExpressionNeutralParser::e23,TinyExpressionNeutralParser::e24,TinyExpressionNeutralParser::e28,TinyExpressionNeutralParser::e29,TinyExpressionNeutralParser::e30};
    private static final Label[] K137 = new Label[]{Label.of("'import'")};
    private static final Label K138 = Label.of("'import'");
    private static final String[] K139 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2888:2897:body/1/ruleRef/capture/0"};
    private static final String[] K140 = new String[]{"className"};
    private static final Label[] K141 = new Label[]{Label.of("'#'")};
    private static final Delimiters[] K142 = new Delimiters[]{K87,K87};
    private static final Trivia K143 = new Trivia(K87,null,K142,null,null);
    private static final Call[] K144 = new Call[]{TinyExpressionNeutralParser::e26,TinyExpressionNeutralParser::e27};
    private static final Label K145 = Label.of("'#'");
    private static final String[] K146 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2915:2925:body/2/0/1/tokenRef/capture/0"};
    private static final String[] K147 = new String[]{"method"};
    private static final Label[] K148 = new Label[]{Label.of("IDENTIFIERParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K149 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))))))))));
    private static final Label K150 = Label.of("IDENTIFIERParser");
    private static final Label[] K151 = new Label[]{Label.of("'as'")};
    private static final Label K152 = Label.of("'as'");
    private static final String[] K153 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2941:2951:body/4/tokenRef/capture/0"};
    private static final String[] K154 = new String[]{"alias"};
    private static final Label[] K155 = new Label[]{Label.of("';'")};
    private static final Label K156 = Label.of("';'");
    private static final Call[] K157 = new Call[]{TinyExpressionNeutralParser::e32,TinyExpressionNeutralParser::e33};
    private static final String[] K158 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3029:3039:body/0/tokenRef/capture/0"};
    private static final String[] K159 = new String[]{"head"};
    private static final Label[] K160 = new Label[]{Label.of("'.'")};
    private static final Call[] K161 = new Call[]{TinyExpressionNeutralParser::e35,TinyExpressionNeutralParser::e36};
    private static final Label K162 = Label.of("'.'");
    private static final String[] K163 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3052:3062:body/1/0/1/tokenRef/capture/0"};
    private static final String[] K164 = new String[]{"tail"};
    private static final Call[] K165 = new Call[]{TinyExpressionNeutralParser::e38,TinyExpressionNeutralParser::e40};
    private static final Label[] K166 = new Label[]{Label.of("Optional")};
    private static final String[] K167 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3135:3137:body/0/0/tokenRef/capture/0"};
    private static final String[] K168 = new String[]{"explicit"};
    private static final Label[] K169 = new Label[]{Label.of("ASParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K170 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"as",0,0,List.of())))))));
    private static final Label K171 = Label.of("ASParser");
    private static final String[] K172 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3150:3159:body/1/tokenRef/capture/0"};
    private static final String[] K173 = new String[]{"name"};
    private static final Label[] K174 = new Label[]{Label.of("TYPE_WORDParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K175 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"number",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"Number",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"float",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"Float",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"string",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"String",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"boolean",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"Boolean",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"object",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"Object",0,0,List.of())))))));
    private static final Label K176 = Label.of("TYPE_WORDParser");
    private static final Call[] K177 = new Call[]{TinyExpressionNeutralParser::e42,TinyExpressionNeutralParser::e46,TinyExpressionNeutralParser::e47,TinyExpressionNeutralParser::e48,TinyExpressionNeutralParser::e50,TinyExpressionNeutralParser::e56,TinyExpressionNeutralParser::e58};
    private static final Label[] K178 = new Label[]{Label.of("'variable'"),Label.of("'var'")};
    private static final Call[] K179 = new Call[]{TinyExpressionNeutralParser::e44,TinyExpressionNeutralParser::e45};
    private static final Label[] K180 = new Label[]{Label.of("'variable'")};
    private static final Label K181 = Label.of("'variable'");
    private static final Label[] K182 = new Label[]{Label.of("'var'")};
    private static final Label K183 = Label.of("'var'");
    private static final Label K184 = Label.of("'$'");
    private static final String[] K185 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3341:3351:body/2/tokenRef/capture/0"};
    private static final String[] K186 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3360:3367:body/3/0/ruleRef/capture/0"};
    private static final String[] K187 = new String[]{"type"};
    private static final Label[] K188 = new Label[]{Label.of("'set'")};
    private static final Call[] K189 = new Call[]{TinyExpressionNeutralParser::e52,TinyExpressionNeutralParser::e53,TinyExpressionNeutralParser::e55};
    private static final Label K190 = Label.of("'set'");
    private static final String[] K191 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3390:3402:body/4/0/1/0/ruleRef/capture/0"};
    private static final String[] K192 = new String[]{"onlyIfAbsent"};
    private static final String[] K193 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3419:3429:body/4/0/2/ruleRef/capture/0"};
    private static final String[] K194 = new String[]{"value"};
    private static final String[] K195 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3445:3456:body/5/0/ruleRef/capture/0"};
    private static final String[] K196 = new String[]{"description"};
    private static final Call[] K197 = new Call[]{TinyExpressionNeutralParser::e60,TinyExpressionNeutralParser::e61,TinyExpressionNeutralParser::e62};
    private static final Label[] K198 = new Label[]{Label.of("'description'")};
    private static final Label K199 = Label.of("'description'");
    private static final Label K200 = Label.of("'='");
    private static final Label[] K201 = new Label[]{Label.of("STRINGParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K202 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\"",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\\",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.ANY,"",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EXCEPT,"\"\\",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\"",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"'",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\\",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.ANY,"",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EXCEPT,"'\\",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"'",0,0,List.of())))))))))))));
    private static final Label K203 = Label.of("STRINGParser");
    private static final Call[] K204 = new Call[]{TinyExpressionNeutralParser::e64,TinyExpressionNeutralParser::e65,TinyExpressionNeutralParser::e66};
    private static final Label[] K205 = new Label[]{Label.of("'if'")};
    private static final Label K206 = Label.of("'if'");
    private static final Label[] K207 = new Label[]{Label.of("'not'")};
    private static final Label K208 = Label.of("'not'");
    private static final Label[] K209 = new Label[]{Label.of("'exists'")};
    private static final Label K210 = Label.of("'exists'");
    private static final Delimiters[] K211 = new Delimiters[]{K87,K87,K87,K87,K87};
    private static final Trivia K212 = new Trivia(K87,null,K211,null,null);
    private static final Call[] K213 = new Call[]{TinyExpressionNeutralParser::e68,TinyExpressionNeutralParser::e69,TinyExpressionNeutralParser::e70,TinyExpressionNeutralParser::e71,TinyExpressionNeutralParser::e78};
    private static final Label[] K214 = new Label[]{Label.of("'@'")};
    private static final Label K215 = Label.of("'@'");
    private static final String[] K216 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3666:3676:body/1/tokenRef/capture/0"};
    private static final Label[] K217 = new Label[]{Label.of("'('")};
    private static final Label K218 = Label.of("'('");
    private static final Call[] K219 = new Call[]{TinyExpressionNeutralParser::e73,TinyExpressionNeutralParser::e74};
    private static final String[] K220 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3689:3708:body/3/0/0/ruleRef/capture/0"};
    private static final String[] K221 = new String[]{"parameters"};
    private static final Label[] K222 = new Label[]{Label.of("','")};
    private static final Call[] K223 = new Call[]{TinyExpressionNeutralParser::e76,TinyExpressionNeutralParser::e77};
    private static final Label K224 = Label.of("','");
    private static final String[] K225 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3727:3746:body/3/0/1/0/1/ruleRef/capture/0"};
    private static final Label[] K226 = new Label[]{Label.of("')'")};
    private static final Label K227 = Label.of("')'");
    private static final Call[] K228 = new Call[]{TinyExpressionNeutralParser::e80,TinyExpressionNeutralParser::e81,TinyExpressionNeutralParser::e82};
    private static final String[] K229 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3849:3859:body/0/tokenRef/capture/0"};
    private static final String[] K230 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3870:3880:body/2/ruleRef/capture/0"};
    private static final Delimiters[] K231 = new Delimiters[]{K87,K87,K87,K87,K87,K87,K87,K87};
    private static final Trivia K232 = new Trivia(K87,null,K231,null,null);
    private static final Call[] K233 = new Call[]{TinyExpressionNeutralParser::e84,TinyExpressionNeutralParser::e85,TinyExpressionNeutralParser::e86,TinyExpressionNeutralParser::e87,TinyExpressionNeutralParser::e89,TinyExpressionNeutralParser::e90,TinyExpressionNeutralParser::e91,TinyExpressionNeutralParser::e92};
    private static final String[] K234 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4016:4032:body/0/tokenRef/capture/0"};
    private static final Label[] K235 = new Label[]{Label.of("RETURN_TYPE_WORDParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K236 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"number",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"float",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"string",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"boolean",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"object",0,0,List.of()))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))));
    private static final Label K237 = Label.of("RETURN_TYPE_WORDParser");
    private static final String[] K238 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4039:4049:body/1/tokenRef/capture/0"};
    private static final String[] K239 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4062:4078:body/3/0/ruleRef/capture/0"};
    private static final Label[] K240 = new Label[]{Label.of("'{'")};
    private static final Label K241 = Label.of("'{'");
    private static final String[] K242 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4101:4111:body/6/ruleRef/capture/0"};
    private static final Label[] K243 = new Label[]{Label.of("'}'")};
    private static final Label K244 = Label.of("'}'");
    private static final Call[] K245 = new Call[]{TinyExpressionNeutralParser::e94,TinyExpressionNeutralParser::e95};
    private static final String[] K246 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4200:4215:body/0/ruleRef/capture/0"};
    private static final String[] K247 = new String[]{"values"};
    private static final Call[] K248 = new Call[]{TinyExpressionNeutralParser::e97,TinyExpressionNeutralParser::e98};
    private static final String[] K249 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4230:4245:body/1/0/1/ruleRef/capture/0"};
    private static final Call[] K250 = new Call[]{TinyExpressionNeutralParser::e100,TinyExpressionNeutralParser::e101,TinyExpressionNeutralParser::e102};
    private static final String[] K251 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4334:4344:body/1/tokenRef/capture/0"};
    private static final Call[] K252 = new Call[]{TinyExpressionNeutralParser::e104,TinyExpressionNeutralParser::e105};
    private static final String[] K253 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4358:4374:body/2/0/1/tokenRef/capture/0"};
    private static final Call[] K254 = new Call[]{TinyExpressionNeutralParser::e107,TinyExpressionNeutralParser::e108};
    private static final String[] K255 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4542:4545:body/0/ruleRef/capture/0"};
    private static final String[] K256 = new String[]{"left"};
    private static final Label[] K257 = new Label[]{Label.of("'|'")};
    private static final Call[] K258 = new Call[]{TinyExpressionNeutralParser::e110,TinyExpressionNeutralParser::e111};
    private static final String[] K259 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4554:4557:body/1/0/0/literal/capture/0"};
    private static final String[] K260 = new String[]{"op"};
    private static final Label K261 = Label.of("'|'");
    private static final String[] K262 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4562:4565:body/1/0/1/ruleRef/capture/0"};
    private static final String[] K263 = new String[]{"right"};
    private static final Call[] K264 = new Call[]{TinyExpressionNeutralParser::e113,TinyExpressionNeutralParser::e114};
    private static final String[] K265 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4666:4669:body/0/ruleRef/capture/0"};
    private static final Label[] K266 = new Label[]{Label.of("'&'")};
    private static final Call[] K267 = new Call[]{TinyExpressionNeutralParser::e116,TinyExpressionNeutralParser::e117};
    private static final String[] K268 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4678:4681:body/1/0/0/literal/capture/0"};
    private static final Label K269 = Label.of("'&'");
    private static final String[] K270 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4686:4689:body/1/0/1/ruleRef/capture/0"};
    private static final Call[] K271 = new Call[]{TinyExpressionNeutralParser::e119,TinyExpressionNeutralParser::e120};
    private static final String[] K272 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4790:4800:body/0/ruleRef/capture/0"};
    private static final Label[] K273 = new Label[]{Label.of("'^'")};
    private static final Call[] K274 = new Call[]{TinyExpressionNeutralParser::e122,TinyExpressionNeutralParser::e123};
    private static final String[] K275 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4809:4812:body/1/0/0/literal/capture/0"};
    private static final Label K276 = Label.of("'^'");
    private static final String[] K277 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4817:4827:body/1/0/1/ruleRef/capture/0"};
    private static final Call[] K278 = new Call[]{TinyExpressionNeutralParser::e125,TinyExpressionNeutralParser::e126};
    private static final String[] K279 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4906:4916:body/0/ruleRef/capture/0"};
    private static final Call[] K280 = new Call[]{TinyExpressionNeutralParser::e128,TinyExpressionNeutralParser::e129};
    private static final String[] K281 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4925:4934:body/1/0/0/ruleRef/capture/0"};
    private static final String[] K282 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4939:4949:body/1/0/1/ruleRef/capture/0"};
    private static final Call[] K283 = new Call[]{TinyExpressionNeutralParser::e131,TinyExpressionNeutralParser::e132,TinyExpressionNeutralParser::e133,TinyExpressionNeutralParser::e134,TinyExpressionNeutralParser::e135,TinyExpressionNeutralParser::e136};
    private static final Label[] K284 = new Label[]{Label.of("'=='")};
    private static final Label K285 = Label.of("'=='");
    private static final Label[] K286 = new Label[]{Label.of("'!='")};
    private static final Label K287 = Label.of("'!='");
    private static final Label[] K288 = new Label[]{Label.of("'<='")};
    private static final Label K289 = Label.of("'<='");
    private static final Label[] K290 = new Label[]{Label.of("'>='")};
    private static final Label K291 = Label.of("'>='");
    private static final Label[] K292 = new Label[]{Label.of("'<'")};
    private static final Label K293 = Label.of("'<'");
    private static final Label[] K294 = new Label[]{Label.of("'>'")};
    private static final Label K295 = Label.of("'>'");
    private static final Call[] K296 = new Call[]{TinyExpressionNeutralParser::e138,TinyExpressionNeutralParser::e139};
    private static final String[] K297 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5086:5094:body/0/ruleRef/capture/0"};
    private static final Delimiters[] K298 = new Delimiters[]{K87,K87,K87,K87};
    private static final Trivia K299 = new Trivia(K87,null,K298,null,null);
    private static final Call[] K300 = new Call[]{TinyExpressionNeutralParser::e141,TinyExpressionNeutralParser::e142,TinyExpressionNeutralParser::e143,TinyExpressionNeutralParser::e144};
    private static final Label[] K301 = new Label[]{Label.of("INParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K302 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".in",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))));
    private static final Label K303 = Label.of("INParser");
    private static final String[] K304 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5111:5120:body/1/0/2/ruleRef/capture/0"};
    private static final String[] K305 = new String[]{"candidates"};
    private static final Call[] K306 = new Call[]{TinyExpressionNeutralParser::e146,TinyExpressionNeutralParser::e147};
    private static final String[] K307 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5241:5255:body/0/ruleRef/capture/0"};
    private static final Label[] K308 = new Label[]{Label.of("AdditiveRepeat0Parser")};
    private static final Call[] K309 = new Call[]{TinyExpressionNeutralParser::e149,TinyExpressionNeutralParser::e150};
    private static final String[] K310 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5264:5269:body/1/0/0/ruleRef/capture/0"};
    private static final String[] K311 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5274:5288:body/1/0/1/ruleRef/capture/0"};
    private static final Call[] K312 = new Call[]{TinyExpressionNeutralParser::e152,TinyExpressionNeutralParser::e153};
    private static final Label[] K313 = new Label[]{Label.of("'+'")};
    private static final Label K314 = Label.of("'+'");
    private static final Label[] K315 = new Label[]{Label.of("'-'")};
    private static final Label K316 = Label.of("'-'");
    private static final Call[] K317 = new Call[]{TinyExpressionNeutralParser::e155,TinyExpressionNeutralParser::e156};
    private static final String[] K318 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5436:5443:body/0/ruleRef/capture/0"};
    private static final Label[] K319 = new Label[]{Label.of("MultiplicativeRepeat0Parser")};
    private static final Call[] K320 = new Call[]{TinyExpressionNeutralParser::e158,TinyExpressionNeutralParser::e159};
    private static final String[] K321 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5452:5457:body/1/0/0/ruleRef/capture/0"};
    private static final String[] K322 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5462:5469:body/1/0/1/ruleRef/capture/0"};
    private static final Call[] K323 = new Call[]{TinyExpressionNeutralParser::e161,TinyExpressionNeutralParser::e162};
    private static final Label[] K324 = new Label[]{Label.of("'*'")};
    private static final Label K325 = Label.of("'*'");
    private static final Label[] K326 = new Label[]{Label.of("'/'")};
    private static final Label K327 = Label.of("'/'");
    private static final Call[] K328 = new Call[]{TinyExpressionNeutralParser::e164,TinyExpressionNeutralParser::e165};
    private static final String[] K329 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5565:5572:body/0/ruleRef/capture/0"};
    private static final String[] K330 = new String[]{"base"};
    private static final String[] K331 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5581:5587:body/1/0/ruleRef/capture/0"};
    private static final String[] K332 = new String[]{"suffixes"};
    private static final int[] K333 = new int[]{9,13,32,32,47,47,91,91};
    private static final Label[] K334 = new Label[]{null,Label.of("'['"),Label.of("':'"),Label.of("']'")};
    private static final int[] K335 = new int[]{25};
    private static final Guard K336 = new Guard(K333,K334,K87,K335,1);
    private static final Guard[] K337 = new Guard[]{K336,null};
    private static final Call[] K338 = new Call[]{TinyExpressionNeutralParser::e168,TinyExpressionNeutralParser::e169};
    private static final Call[] K339 = new Call[]{TinyExpressionNeutralParser::e171,TinyExpressionNeutralParser::e172,TinyExpressionNeutralParser::e174,TinyExpressionNeutralParser::e175,TinyExpressionNeutralParser::e177,TinyExpressionNeutralParser::e181};
    private static final Label[] K340 = new Label[]{Label.of("'['")};
    private static final Label K341 = Label.of("'['");
    private static final String[] K342 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5701:5711:body/1/0/ruleRef/capture/0"};
    private static final String[] K343 = new String[]{"start"};
    private static final Label[] K344 = new Label[]{Label.of("':'")};
    private static final Label K345 = Label.of("':'");
    private static final String[] K346 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5727:5737:body/3/0/ruleRef/capture/0"};
    private static final String[] K347 = new String[]{"end"};
    private static final Call[] K348 = new Call[]{TinyExpressionNeutralParser::e179,TinyExpressionNeutralParser::e180};
    private static final String[] K349 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5751:5761:body/4/0/1/ruleRef/capture/0"};
    private static final String[] K350 = new String[]{"step"};
    private static final Label[] K351 = new Label[]{Label.of("']'")};
    private static final Label K352 = Label.of("']'");
    private static final Call[] K353 = new Call[]{TinyExpressionNeutralParser::e183,TinyExpressionNeutralParser::e184,TinyExpressionNeutralParser::e185,TinyExpressionNeutralParser::e187};
    private static final String[] K354 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5838:5844:body/0/tokenRef/capture/0"};
    private static final Label[] K355 = new Label[]{Label.of("MEMBERParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K356 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".in",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))))))))));
    private static final Label K357 = Label.of("MEMBERParser");
    private static final String[] K358 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5857:5866:body/2/0/ruleRef/capture/0"};
    private static final String[] K359 = new String[]{"args"};
    private static final int[] K360 = new int[]{9,13,32,32,47,47,105,105};
    private static final Label[] K361 = new Label[]{null,Label.of("'if'"),Label.of("'('"),Label.of("')'"),Label.of("'{'"),Label.of("'}'"),Label.of("'else'")};
    private static final int[] K362 = new int[]{33};
    private static final Guard K363 = new Guard(K360,K361,K87,K362,1);
    private static final int[] K364 = new int[]{9,13,32,32,47,47,109,109};
    private static final Label[] K365 = new Label[]{null,Label.of("'match'"),Label.of("'{'"),Label.of("','"),Label.of("'}'")};
    private static final int[] K366 = new int[]{34};
    private static final Guard K367 = new Guard(K364,K365,K87,K366,1);
    private static final int[] K368 = new int[]{9,13,32,32,47,47,101,101};
    private static final Label[] K369 = new Label[]{null,Label.of("'external'"),Label.of("':'"),Label.of("'('"),Label.of("')'")};
    private static final int[] K370 = new int[]{40};
    private static final Guard K371 = new Guard(K368,K369,K87,K370,1);
    private static final int[] K372 = new int[]{9,13,32,32,47,47,99,99,105,105};
    private static final Label[] K373 = new Label[]{null,Label.of("'call'"),Label.of("'internal'"),Label.of("'('"),Label.of("')'")};
    private static final int[] K374 = new int[]{42};
    private static final Guard K375 = new Guard(K372,K373,K87,K374,1);
    private static final int[] K376 = new int[]{9,13,32,32,36,36,47,47};
    private static final Label[] K377 = new Label[]{null,Label.of("'$'")};
    private static final int[] K378 = new int[]{30};
    private static final Guard K379 = new Guard(K376,K377,K87,K378,1);
    private static final int[] K380 = new int[]{9,13,32,32,40,40,47,47};
    private static final Label[] K381 = new Label[]{null,Label.of("'('"),Label.of("'string'"),Label.of("'String'"),Label.of("')'"),Label.of("'$'")};
    private static final int[] K382 = new int[]{31};
    private static final Guard K383 = new Guard(K380,K381,K87,K382,1);
    private static final Label[] K384 = new Label[]{null,Label.of("'('"),Label.of("')'")};
    private static final int[] K385 = new int[]{32};
    private static final Guard K386 = new Guard(K380,K384,K87,K385,1);
    private static final Guard[] K387 = new Guard[]{K363,K367,K371,K375,null,null,K379,K383,K386,null,null};
    private static final Call[] K388 = new Call[]{TinyExpressionNeutralParser::e189,TinyExpressionNeutralParser::e190,TinyExpressionNeutralParser::e191,TinyExpressionNeutralParser::e192,TinyExpressionNeutralParser::e193,TinyExpressionNeutralParser::e194,TinyExpressionNeutralParser::e195,TinyExpressionNeutralParser::e196,TinyExpressionNeutralParser::e197,TinyExpressionNeutralParser::e198,TinyExpressionNeutralParser::e199};
    private static final Call[] K389 = new Call[]{TinyExpressionNeutralParser::e201};
    private static final String[] K390 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6084:6090:body/0/tokenRef/capture/0"};
    private static final String[] K391 = new String[]{"text"};
    private static final Label[] K392 = new Label[]{Label.of("NUMBERParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K393 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"+",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"-",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",1,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",1,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",1,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"e",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"E",0,0,List.of()))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"+",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"-",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",1,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))))))))))));
    private static final Label K394 = Label.of("NUMBERParser");
    private static final Call[] K395 = new Call[]{TinyExpressionNeutralParser::e203};
    private static final String[] K396 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6143:6149:body/0/tokenRef/capture/0"};
    private static final Label[] K397 = new Label[]{Label.of("STRINGParser"),Label.of("__CaptureSite")};
    private static final Call[] K398 = new Call[]{TinyExpressionNeutralParser::e205,TinyExpressionNeutralParser::e206,TinyExpressionNeutralParser::e207};
    private static final String[] K399 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6220:6230:body/1/tokenRef/capture/0"};
    private static final String[] K400 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6239:6246:body/2/0/ruleRef/capture/0"};
    private static final Call[] K401 = new Call[]{TinyExpressionNeutralParser::e210,TinyExpressionNeutralParser::e211,TinyExpressionNeutralParser::e215,TinyExpressionNeutralParser::e216,TinyExpressionNeutralParser::e217};
    private static final Label[] K402 = new Label[]{Label.of("'string'"),Label.of("'String'")};
    private static final Call[] K403 = new Call[]{TinyExpressionNeutralParser::e213,TinyExpressionNeutralParser::e214};
    private static final Label[] K404 = new Label[]{Label.of("'string'")};
    private static final Label K405 = Label.of("'string'");
    private static final Label[] K406 = new Label[]{Label.of("'String'")};
    private static final Label K407 = Label.of("'String'");
    private static final String[] K408 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6337:6347:body/4/tokenRef/capture/0"};
    private static final Call[] K409 = new Call[]{TinyExpressionNeutralParser::e219,TinyExpressionNeutralParser::e220,TinyExpressionNeutralParser::e221,TinyExpressionNeutralParser::e227};
    private static final String[] K410 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6474:6484:body/1/ruleRef/capture/0"};
    private static final Label[] K411 = new Label[]{Label.of("'?'"),Label.of("':'")};
    private static final Call[] K412 = new Call[]{TinyExpressionNeutralParser::e223,TinyExpressionNeutralParser::e224,TinyExpressionNeutralParser::e225,TinyExpressionNeutralParser::e226};
    private static final Label[] K413 = new Label[]{Label.of("'?'")};
    private static final Label K414 = Label.of("'?'");
    private static final String[] K415 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6498:6508:body/2/0/1/ruleRef/capture/0"};
    private static final String[] K416 = new String[]{"thenExpr"};
    private static final String[] K417 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6523:6533:body/2/0/3/ruleRef/capture/0"};
    private static final String[] K418 = new String[]{"elseExpr"};
    private static final Delimiters[] K419 = new Delimiters[]{K87,K87,K87,K87,K87,K87,K87,K87,K87,K87,K87};
    private static final Trivia K420 = new Trivia(K87,null,K419,null,null);
    private static final Call[] K421 = new Call[]{TinyExpressionNeutralParser::e229,TinyExpressionNeutralParser::e230,TinyExpressionNeutralParser::e231,TinyExpressionNeutralParser::e232,TinyExpressionNeutralParser::e233,TinyExpressionNeutralParser::e234,TinyExpressionNeutralParser::e235,TinyExpressionNeutralParser::e236,TinyExpressionNeutralParser::e237,TinyExpressionNeutralParser::e238,TinyExpressionNeutralParser::e239};
    private static final String[] K422 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6626:6636:body/2/ruleRef/capture/0"};
    private static final String[] K423 = new String[]{"condition"};
    private static final String[] K424 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6656:6666:body/5/ruleRef/capture/0"};
    private static final Label[] K425 = new Label[]{Label.of("'else'")};
    private static final Label K426 = Label.of("'else'");
    private static final String[] K427 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6692:6702:body/9/ruleRef/capture/0"};
    private static final Call[] K428 = new Call[]{TinyExpressionNeutralParser::e241,TinyExpressionNeutralParser::e242,TinyExpressionNeutralParser::e243,TinyExpressionNeutralParser::e244,TinyExpressionNeutralParser::e248,TinyExpressionNeutralParser::e249,TinyExpressionNeutralParser::e250};
    private static final Label[] K429 = new Label[]{Label.of("'match'")};
    private static final Label K430 = Label.of("'match'");
    private static final String[] K431 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6840:6844:body/2/ruleRef/capture/0"};
    private static final String[] K432 = new String[]{"cases"};
    private static final Call[] K433 = new Call[]{TinyExpressionNeutralParser::e246,TinyExpressionNeutralParser::e247};
    private static final String[] K434 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6858:6862:body/3/0/1/ruleRef/capture/0"};
    private static final String[] K435 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6876:6883:body/5/ruleRef/capture/0"};
    private static final String[] K436 = new String[]{"defaultCase"};
    private static final Call[] K437 = new Call[]{TinyExpressionNeutralParser::e252,TinyExpressionNeutralParser::e253,TinyExpressionNeutralParser::e254};
    private static final String[] K438 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6958:6968:body/0/ruleRef/capture/0"};
    private static final Label K439 = Label.of("'->'");
    private static final String[] K440 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6985:6994:body/2/ruleRef/capture/0"};
    private static final Call[] K441 = new Call[]{TinyExpressionNeutralParser::e256,TinyExpressionNeutralParser::e257,TinyExpressionNeutralParser::e258};
    private static final Label[] K442 = new Label[]{Label.of("'default'")};
    private static final Label K443 = Label.of("'default'");
    private static final String[] K444 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7069:7078:body/2/ruleRef/capture/0"};
    private static final Call[] K445 = new Call[]{TinyExpressionNeutralParser::e260};
    private static final String[] K446 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7142:7152:body/0/ruleRef/capture/0"};
    private static final Call[] K447 = new Call[]{TinyExpressionNeutralParser::e262,TinyExpressionNeutralParser::e263,TinyExpressionNeutralParser::e264,TinyExpressionNeutralParser::e266};
    private static final String[] K448 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7261:7265:body/0/tokenRef/capture/0"};
    private static final Label[] K449 = new Label[]{Label.of("NAMEParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K450 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"default",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"if",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"else",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"match",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"external",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"call",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"internal",0,0,List.of()))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))))))))));
    private static final Label K451 = Label.of("NAMEParser");
    private static final String[] K452 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7278:7287:body/2/0/ruleRef/capture/0"};
    private static final Call[] K453 = new Call[]{TinyExpressionNeutralParser::e268};
    private static final String[] K454 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7465:7481:body/0/group/capture/0"};
    private static final Label[] K455 = new Label[]{Label.of("NameGroup0Parser"),Label.of("__CaptureSite")};
    private static final Label[] K456 = new Label[]{Label.of("NameGroup0Parser")};
    private static final Call[] K457 = new Call[]{TinyExpressionNeutralParser::e270,TinyExpressionNeutralParser::e271};
    private static final Label[] K458 = new Label[]{Label.of("TRUTHParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K459 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"true",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"false",0,0,List.of())))))));
    private static final Label K460 = Label.of("TRUTHParser");
    private static final Label[] K461 = new Label[]{Label.of("NAMEParser")};
    private static final int[] K462 = new int[]{};
    private static final Guard K463 = new Guard(K368,K369,K87,K462,0);
    private static final Label[] K464 = new Label[]{null,Label.of("'external'"),Label.of("'('"),Label.of("')'")};
    private static final Guard K465 = new Guard(K368,K464,K87,K462,0);
    private static final Guard[] K466 = new Guard[]{K463,K463,K465};
    private static final Call[] K467 = new Call[]{TinyExpressionNeutralParser::e275,TinyExpressionNeutralParser::e280,TinyExpressionNeutralParser::e281,TinyExpressionNeutralParser::e283,TinyExpressionNeutralParser::e290,TinyExpressionNeutralParser::e291,TinyExpressionNeutralParser::e293};
    private static final Label[] K468 = new Label[]{Label.of("'external'"),Label.of("':'"),Label.of("'('"),Label.of("')'")};
    private static final Cap K469 = new Cap(K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7571:7742:body/0/seq", false, false, "mixed", true, K468,true,true);
    private static final Call[] K470 = new Call[]{TinyExpressionNeutralParser::e296,TinyExpressionNeutralParser::e297,TinyExpressionNeutralParser::e304,TinyExpressionNeutralParser::e305,TinyExpressionNeutralParser::e307};
    private static final Cap K471 = new Cap(K85, K85, K85, K86, K86, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7749:7862:body/1/seq", false, false, "mixed", true, K468,true,true);
    private static final Group[] K472 = new Group[]{new Group(0,2,true,K232,8,new Level(TinyExpressionNeutralParser::e274,K232,0,new Branch(K467,K232,1,K469,null),new Branch(K470,K135,1,K471,null)))};
    private static final Call[] K473 = new Call[]{TinyExpressionNeutralParser::e273,TinyExpressionNeutralParser::e294,TinyExpressionNeutralParser::e308};
    private static final Call[] K474 = new Call[]{TinyExpressionNeutralParser::e274,TinyExpressionNeutralParser::e275,TinyExpressionNeutralParser::e280,TinyExpressionNeutralParser::e281,TinyExpressionNeutralParser::e283,TinyExpressionNeutralParser::e290,TinyExpressionNeutralParser::e291,TinyExpressionNeutralParser::e293};
    private static final Label[] K475 = new Label[]{Label.of("'external'")};
    private static final Label K476 = Label.of("'external'");
    private static final Label[] K477 = new Label[]{Label.of("'returning'")};
    private static final Label[] K478 = new Label[]{Label.of("'returning'"),Label.of("'as'")};
    private static final Call[] K479 = new Call[]{TinyExpressionNeutralParser::e277,TinyExpressionNeutralParser::e278};
    private static final Label K480 = Label.of("'returning'");
    private static final String[] K481 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7607:7623:body/0/2/tokenRef/capture/0"};
    private static final Call[] K482 = new Call[]{TinyExpressionNeutralParser::e285,TinyExpressionNeutralParser::e289};
    private static final Call[] K483 = new Call[]{TinyExpressionNeutralParser::e286,TinyExpressionNeutralParser::e287,TinyExpressionNeutralParser::e288};
    private static final String[] K484 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7646:7655:body/0/4/0/0/0/ruleRef/capture/0"};
    private static final String[] K485 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7671:7681:body/0/4/0/0/2/tokenRef/capture/0"};
    private static final String[] K486 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7690:7700:body/0/4/0/1/tokenRef/capture/0"};
    private static final String[] K487 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7721:7730:body/0/6/0/ruleRef/capture/0"};
    private static final Call[] K488 = new Call[]{TinyExpressionNeutralParser::e295,TinyExpressionNeutralParser::e296,TinyExpressionNeutralParser::e297,TinyExpressionNeutralParser::e304,TinyExpressionNeutralParser::e305,TinyExpressionNeutralParser::e307};
    private static final Call[] K489 = new Call[]{TinyExpressionNeutralParser::e299,TinyExpressionNeutralParser::e303};
    private static final Call[] K490 = new Call[]{TinyExpressionNeutralParser::e300,TinyExpressionNeutralParser::e301,TinyExpressionNeutralParser::e302};
    private static final String[] K491 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7766:7775:body/1/2/0/0/0/ruleRef/capture/0"};
    private static final String[] K492 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7791:7801:body/1/2/0/0/2/tokenRef/capture/0"};
    private static final String[] K493 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7810:7820:body/1/2/0/1/tokenRef/capture/0"};
    private static final String[] K494 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7841:7850:body/1/4/0/ruleRef/capture/0"};
    private static final Label[] K495 = new Label[]{Label.of("'external'"),Label.of("'('"),Label.of("')'")};
    private static final Call[] K496 = new Call[]{TinyExpressionNeutralParser::e309,TinyExpressionNeutralParser::e310,TinyExpressionNeutralParser::e317,TinyExpressionNeutralParser::e318,TinyExpressionNeutralParser::e320};
    private static final Call[] K497 = new Call[]{TinyExpressionNeutralParser::e312,TinyExpressionNeutralParser::e316};
    private static final Call[] K498 = new Call[]{TinyExpressionNeutralParser::e313,TinyExpressionNeutralParser::e314,TinyExpressionNeutralParser::e315};
    private static final String[] K499 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7882:7897:body/2/1/0/0/0/ruleRef/capture/0"};
    private static final String[] K500 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7913:7923:body/2/1/0/0/2/tokenRef/capture/0"};
    private static final String[] K501 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7932:7938:body/2/1/0/1/tokenRef/capture/0"};
    private static final Label[] K502 = new Label[]{Label.of("CALLEEParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K503 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"number",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"float",0,0,List.of()))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))))))))));
    private static final Label K504 = Label.of("CALLEEParser");
    private static final String[] K505 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7959:7968:body/2/3/0/ruleRef/capture/0"};
    private static final Call[] K506 = new Call[]{TinyExpressionNeutralParser::e322,TinyExpressionNeutralParser::e323};
    private static final String[] K507 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8053:8059:body/0/tokenRef/capture/0"};
    private static final Call[] K508 = new Call[]{TinyExpressionNeutralParser::e325,TinyExpressionNeutralParser::e326};
    private static final String[] K509 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8072:8082:body/1/0/1/tokenRef/capture/0"};
    private static final Call[] K510 = new Call[]{TinyExpressionNeutralParser::e328,TinyExpressionNeutralParser::e335,TinyExpressionNeutralParser::e336,TinyExpressionNeutralParser::e337,TinyExpressionNeutralParser::e339};
    private static final Label[] K511 = new Label[]{Label.of("'call'"),Label.of("'internal'")};
    private static final int[] K512 = new int[]{9,13,32,32,47,47,99,99};
    private static final Label[] K513 = new Label[]{null,Label.of("'call'"),Label.of("'internal'")};
    private static final Guard K514 = new Guard(K512,K513,K87,K462,0);
    private static final Guard[] K515 = new Guard[]{K514,null};
    private static final Call[] K516 = new Call[]{TinyExpressionNeutralParser::e330,TinyExpressionNeutralParser::e334};
    private static final Call[] K517 = new Call[]{TinyExpressionNeutralParser::e331,TinyExpressionNeutralParser::e332};
    private static final Label[] K518 = new Label[]{Label.of("'call'")};
    private static final Label K519 = Label.of("'call'");
    private static final Label[] K520 = new Label[]{Label.of("'internal'")};
    private static final Label K521 = Label.of("'internal'");
    private static final String[] K522 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8182:8192:body/1/tokenRef/capture/0"};
    private static final String[] K523 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8205:8214:body/3/0/ruleRef/capture/0"};
    private static final Call[] K524 = new Call[]{TinyExpressionNeutralParser::e341,TinyExpressionNeutralParser::e342};
    private static final String[] K525 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8285:8293:body/0/ruleRef/capture/0"};
    private static final Call[] K526 = new Call[]{TinyExpressionNeutralParser::e344,TinyExpressionNeutralParser::e345};
    private static final String[] K527 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8308:8316:body/1/0/1/ruleRef/capture/0"};
    private static final Call[] K528 = new Call[]{TinyExpressionNeutralParser::e347,TinyExpressionNeutralParser::e348};
    private static final String[] K529 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8428:8438:body/0/ruleRef/capture/0"};
    private static final Call[] K530 = new Call[]{TinyExpressionNeutralParser::e350,TinyExpressionNeutralParser::e351,TinyExpressionNeutralParser::e352,TinyExpressionNeutralParser::e353};
    private static final String[] K531 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8452:8462:body/1/0/1/ruleRef/capture/0"};
    private static final String[] K532 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8477:8487:body/1/0/3/ruleRef/capture/0"};
}
