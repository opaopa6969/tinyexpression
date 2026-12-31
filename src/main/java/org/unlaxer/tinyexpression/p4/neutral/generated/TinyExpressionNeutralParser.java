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
                    case "Infix" -> TinyExpressionNeutralParser::parseInfix_14;
                    case "InfixOp" -> TinyExpressionNeutralParser::parseInfixOp_15;
                    case "Membership" -> TinyExpressionNeutralParser::parseMembership_16;
                    case "Operand" -> TinyExpressionNeutralParser::parseOperand_17;
                    case "Postfix" -> TinyExpressionNeutralParser::parsePostfix_18;
                    case "Suffix" -> TinyExpressionNeutralParser::parseSuffix_19;
                    case "Field" -> TinyExpressionNeutralParser::parseField_20;
                    case "Slice" -> TinyExpressionNeutralParser::parseSlice_21;
                    case "MemberCall" -> TinyExpressionNeutralParser::parseMemberCall_22;
                    case "Primary" -> TinyExpressionNeutralParser::parsePrimary_23;
                    case "Numeral" -> TinyExpressionNeutralParser::parseNumeral_24;
                    case "Text" -> TinyExpressionNeutralParser::parseText_25;
                    case "Variable" -> TinyExpressionNeutralParser::parseVariable_26;
                    case "Cast" -> TinyExpressionNeutralParser::parseCast_27;
                    case "Paren" -> TinyExpressionNeutralParser::parseParen_28;
                    case "If" -> TinyExpressionNeutralParser::parseIf_29;
                    case "Match" -> TinyExpressionNeutralParser::parseMatch_30;
                    case "Case" -> TinyExpressionNeutralParser::parseCase_31;
                    case "Default" -> TinyExpressionNeutralParser::parseDefault_32;
                    case "Function" -> TinyExpressionNeutralParser::parseFunction_33;
                    case "Name" -> TinyExpressionNeutralParser::parseName_34;
                    case "External" -> TinyExpressionNeutralParser::parseExternal_35;
                    case "CalleeClassName" -> TinyExpressionNeutralParser::parseCalleeClassName_36;
                    case "Call" -> TinyExpressionNeutralParser::parseCall_37;
                    case "Ternary" -> TinyExpressionNeutralParser::parseTernary_38;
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
            case "recipe:Infix" -> b12(r, s);
            case "recipe:Membership" -> b13(r, s);
            case "recipe:Postfix" -> b14(r, s);
            case "recipe:Field" -> b15(r, s);
            case "recipe:Slice" -> b16(r, s);
            case "recipe:MemberCall" -> b17(r, s);
            case "recipe:Numeral" -> b18(r, s);
            case "recipe:Text" -> b19(r, s);
            case "recipe:Variable" -> b20(r, s);
            case "recipe:Cast" -> b21(r, s);
            case "recipe:Paren" -> b22(r, s);
            case "recipe:If" -> b23(r, s);
            case "recipe:Match" -> b24(r, s);
            case "recipe:Case" -> b25(r, s);
            case "recipe:Default" -> b26(r, s);
            case "recipe:Function" -> b27(r, s);
            case "recipe:Name" -> b28(r, s);
            case "recipe:External" -> b29(r, s);
            case "recipe:CalleeClassName" -> b30(r, s);
            case "recipe:Call" -> b31(r, s);
            case "recipe:Ternary" -> b32(r, s);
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
        java.lang.Object field4 = s.present((v4.nodes().isEmpty() ? null : build(s.node(v4, r), s)), v4);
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
        java.util.Optional<java.lang.Object> field3 = v3 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((v3.nodes().isEmpty() ? null : build(s.node(v3, r), s)));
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
        java.lang.Object field1 = s.present((v1.nodes().isEmpty() ? null : build(s.node(v1, r), s)), v1);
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
        java.lang.Object field3 = s.present((v3.nodes().isEmpty() ? null : build(s.node(v3, r), s)), v3);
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
        List<AstEvent.Value> l0 = s.fieldValues(r,0);
        Object[] a0 = l0.isEmpty() ? null : new Object[l0.size()]; int k0 = 0;
        for (int i = 0, n = l0.size(); i < n; i++) {
            AstEvent.Value v = l0.get(i);
            Object x = (v.nodes().isEmpty() ? s.text(v) : build(s.node(v, r), s));
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/items", k0, v, x);
                a0[k0++] = x;
            }
        }
        java.util.List<java.lang.Object> field0 = s.listOf(a0, k0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Infix(field0);
    }
    private static Object b13(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        List<AstEvent.Value> l0 = s.fieldValues(r,0);
        Object[] a0 = l0.isEmpty() ? null : new Object[l0.size()]; int k0 = 0;
        for (int i = 0, n = l0.size(); i < n; i++) {
            AstEvent.Value v = l0.get(i);
            Object x = (v.nodes().isEmpty() ? null : build(s.node(v, r), s));
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/candidates", k0, v, x);
                a0[k0++] = x;
            }
        }
        java.util.List<java.lang.Object> field0 = s.listOf(a0, k0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Membership(field0);
    }
    private static Object b14(AstEvent r, Session s) {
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
    private static Object b15(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"name");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/name", -1, v0, field0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Field(field0);
    }
    private static Object b16(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.firstValue(r,0);
        java.util.Optional<java.lang.Object> field0 = v0 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((v0.nodes().isEmpty() ? null : build(s.node(v0, r), s)));
        if (positions != null && field0.isPresent()) s.addValuePosition(positions, "/fields/start", -1, v0, field0.get());
        AstEvent.Value v1 = s.firstValue(r,1);
        java.util.Optional<java.lang.Object> field1 = v1 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((v1.nodes().isEmpty() ? null : build(s.node(v1, r), s)));
        if (positions != null && field1.isPresent()) s.addValuePosition(positions, "/fields/end", -1, v1, field1.get());
        AstEvent.Value v2 = s.firstValue(r,2);
        java.util.Optional<java.lang.Object> field2 = v2 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((v2.nodes().isEmpty() ? null : build(s.node(v2, r), s)));
        if (positions != null && field2.isPresent()) s.addValuePosition(positions, "/fields/step", -1, v2, field2.get());
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Slice(field0, field1, field2);
    }
    private static Object b17(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"name");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/name", -1, v0, field0);
        List<AstEvent.Value> l1 = s.fieldValues(r,1);
        Object[] a1 = l1.isEmpty() ? null : new Object[l1.size()]; int k1 = 0;
        for (int i = 0, n = l1.size(); i < n; i++) {
            AstEvent.Value v = l1.get(i);
            Object x = (v.nodes().isEmpty() ? null : build(s.node(v, r), s));
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/args", k1, v, x);
                a1[k1++] = x;
            }
        }
        java.util.List<java.lang.Object> field1 = s.listOf(a1, k1);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.MemberCall(field0, field1);
    }
    private static Object b18(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"text");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/text", -1, v0, field0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Numeral(field0);
    }
    private static Object b19(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"text");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/text", -1, v0, field0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Text(field0);
    }
    private static Object b20(AstEvent r, Session s) {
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
    private static Object b21(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"name");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/name", -1, v0, field0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Cast(field0);
    }
    private static Object b22(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"value");
        java.lang.Object field0 = s.present((v0.nodes().isEmpty() ? null : build(s.node(v0, r), s)), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/value", -1, v0, field0);
        AstEvent.Value v1 = s.firstValue(r,1);
        java.util.Optional<java.lang.Object> field1 = v1 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((v1.nodes().isEmpty() ? null : build(s.node(v1, r), s)));
        if (positions != null && field1.isPresent()) s.addValuePosition(positions, "/fields/thenExpr", -1, v1, field1.get());
        AstEvent.Value v2 = s.firstValue(r,2);
        java.util.Optional<java.lang.Object> field2 = v2 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((v2.nodes().isEmpty() ? null : build(s.node(v2, r), s)));
        if (positions != null && field2.isPresent()) s.addValuePosition(positions, "/fields/elseExpr", -1, v2, field2.get());
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Paren(field0, field1, field2);
    }
    private static Object b23(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"condition");
        java.lang.Object field0 = s.present((v0.nodes().isEmpty() ? null : build(s.node(v0, r), s)), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/condition", -1, v0, field0);
        AstEvent.Value v1 = s.scalarValue(r,1,"thenExpr");
        java.lang.Object field1 = s.present((v1.nodes().isEmpty() ? null : build(s.node(v1, r), s)), v1);
        if (positions != null) s.addValuePosition(positions, "/fields/thenExpr", -1, v1, field1);
        AstEvent.Value v2 = s.scalarValue(r,2,"elseExpr");
        java.lang.Object field2 = s.present((v2.nodes().isEmpty() ? null : build(s.node(v2, r), s)), v2);
        if (positions != null) s.addValuePosition(positions, "/fields/elseExpr", -1, v2, field2);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.If(field0, field1, field2);
    }
    private static Object b24(AstEvent r, Session s) {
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
        AstEvent.Value v1 = s.firstValue(r,1);
        java.util.Optional<TinyExpressionNeutralAST.Default> field1 = v1 == null ? java.util.Optional.empty() : java.util.Optional.ofNullable((TinyExpressionNeutralAST.Default) build(s.node(v1, r), s));
        if (positions != null && field1.isPresent()) s.addValuePosition(positions, "/fields/defaultCase", -1, v1, field1.get());
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Match(field0, field1);
    }
    private static Object b25(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"condition");
        java.lang.Object field0 = s.present((v0.nodes().isEmpty() ? null : build(s.node(v0, r), s)), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/condition", -1, v0, field0);
        AstEvent.Value v1 = s.scalarValue(r,1,"value");
        java.lang.Object field1 = s.present((v1.nodes().isEmpty() ? null : build(s.node(v1, r), s)), v1);
        if (positions != null) s.addValuePosition(positions, "/fields/value", -1, v1, field1);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Case(field0, field1);
    }
    private static Object b26(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"value");
        java.lang.Object field0 = s.present((v0.nodes().isEmpty() ? null : build(s.node(v0, r), s)), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/value", -1, v0, field0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Default(field0);
    }
    private static Object b27(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"name");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/name", -1, v0, field0);
        List<AstEvent.Value> l1 = s.fieldValues(r,1);
        Object[] a1 = l1.isEmpty() ? null : new Object[l1.size()]; int k1 = 0;
        for (int i = 0, n = l1.size(); i < n; i++) {
            AstEvent.Value v = l1.get(i);
            Object x = (v.nodes().isEmpty() ? null : build(s.node(v, r), s));
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/args", k1, v, x);
                a1[k1++] = x;
            }
        }
        java.util.List<java.lang.Object> field1 = s.listOf(a1, k1);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Function(field0, field1);
    }
    private static Object b28(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"text");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/text", -1, v0, field0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Name(field0);
    }
    private static Object b29(AstEvent r, Session s) {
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
        List<AstEvent.Value> l3 = s.fieldValues(r,3);
        Object[] a3 = l3.isEmpty() ? null : new Object[l3.size()]; int k3 = 0;
        for (int i = 0, n = l3.size(); i < n; i++) {
            AstEvent.Value v = l3.get(i);
            Object x = (v.nodes().isEmpty() ? null : build(s.node(v, r), s));
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/args", k3, v, x);
                a3[k3++] = x;
            }
        }
        java.util.List<java.lang.Object> field3 = s.listOf(a3, k3);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.External(field0, field1, field2, field3);
    }
    private static Object b30(AstEvent r, Session s) {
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
    private static Object b31(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"name");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/name", -1, v0, field0);
        List<AstEvent.Value> l1 = s.fieldValues(r,1);
        Object[] a1 = l1.isEmpty() ? null : new Object[l1.size()]; int k1 = 0;
        for (int i = 0, n = l1.size(); i < n; i++) {
            AstEvent.Value v = l1.get(i);
            Object x = (v.nodes().isEmpty() ? null : build(s.node(v, r), s));
            if (x != null) {
                if (positions != null) s.addValuePosition(positions, "/fields/args", k1, v, x);
                a1[k1++] = x;
            }
        }
        java.util.List<java.lang.Object> field1 = s.listOf(a1, k1);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Call(field0, field1);
    }
    private static Object b32(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"condition");
        java.lang.Object field0 = s.present((v0.nodes().isEmpty() ? null : build(s.node(v0, r), s)), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/condition", -1, v0, field0);
        AstEvent.Value v1 = s.scalarValue(r,1,"thenExpr");
        java.lang.Object field1 = s.present((v1.nodes().isEmpty() ? null : build(s.node(v1, r), s)), v1);
        if (positions != null) s.addValuePosition(positions, "/fields/thenExpr", -1, v1, field1);
        AstEvent.Value v2 = s.scalarValue(r,2,"elseExpr");
        java.lang.Object field2 = s.present((v2.nodes().isEmpty() ? null : build(s.node(v2, r), s)), v2);
        if (positions != null) s.addValuePosition(positions, "/fields/elseExpr", -1, v2, field2);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Ternary(field0, field1, field2);
    }
    private static Match parseFormula_0(Session s, Frame f) {
        return s.rule(f, 0, 460, false, false, TinyExpressionNeutralParser::e0, "recipe:Formula", null, "construct", K2, K3, false, K4, false, K5);
    }
    private static Match parseCodeBlock_1(Session s, Frame f) {
        return s.rule(f, 1, 461, false, false, TinyExpressionNeutralParser::e13, "recipe:CodeBlock", null, "construct", K6, K3, false, K4, false, K7);
    }
    private static Match parseImportDeclaration_2(Session s, Frame f) {
        return s.rule(f, 2, 462, false, false, TinyExpressionNeutralParser::e21, "recipe:ImportDeclaration", null, "construct", K8, K3, false, K4, false, K9);
    }
    private static Match parseClassName_3(Session s, Frame f) {
        return s.rule(f, 3, 463, false, false, TinyExpressionNeutralParser::e31, "recipe:ClassName", null, "construct", K10, K3, false, K4, false, K11);
    }
    private static Match parseTypeRef_4(Session s, Frame f) {
        return s.rule(f, 4, 464, false, false, TinyExpressionNeutralParser::e37, "recipe:TypeRef", null, "construct", K12, K3, false, K4, false, K13);
    }
    private static Match parseVariableDeclaration_5(Session s, Frame f) {
        return s.rule(f, 5, 465, false, false, TinyExpressionNeutralParser::e45, "recipe:VariableDeclaration", null, "construct", K14, K3, false, K4, false, K15);
    }
    private static Match parseDescription_6(Session s, Frame f) {
        return s.rule(f, 6, 466, false, false, TinyExpressionNeutralParser::e63, null, null, null, K16, K3, false, K4, false, K17);
    }
    private static Match parseOnlyIfAbsent_7(Session s, Frame f) {
        return s.rule(f, 7, 467, false, false, TinyExpressionNeutralParser::e67, "recipe:OnlyIfAbsent", null, "construct", K16, K3, false, K4, false, K18);
    }
    private static Match parseAnnotation_8(Session s, Frame f) {
        return s.rule(f, 8, 468, false, false, TinyExpressionNeutralParser::e71, "recipe:Annotation", null, "construct", K19, K3, false, K4, false, K20);
    }
    private static Match parseAnnotationParameter_9(Session s, Frame f) {
        return s.rule(f, 9, 469, false, false, TinyExpressionNeutralParser::e83, "recipe:AnnotationParameter", null, "construct", K21, K3, false, K4, false, K22);
    }
    private static Match parseMethodDeclaration_10(Session s, Frame f) {
        return s.rule(f, 10, 470, false, false, TinyExpressionNeutralParser::e87, "recipe:MethodDeclaration", null, "construct", K23, K3, false, K4, false, K24);
    }
    private static Match parseMethodParameters_11(Session s, Frame f) {
        return s.rule(f, 11, 471, false, false, TinyExpressionNeutralParser::e100, "recipe:MethodParameters", null, "construct", K25, K3, false, K4, false, K26);
    }
    private static Match parseMethodParameter_12(Session s, Frame f) {
        return s.rule(f, 12, 472, false, false, TinyExpressionNeutralParser::e106, "recipe:MethodParameter", null, "construct", K27, K3, false, K4, false, K28);
    }
    private static Match parseExpression_13(Session s, Frame f) {
        return s.rule(f, 13, 473, true, true, TinyExpressionNeutralParser::e116, null, null, null, K16, K3, false, K4, false, K29);
    }
    private static Match parseInfix_14(Session s, Frame f) {
        return s.rule(f, 14, 474, true, true, TinyExpressionNeutralParser::e130, "recipe:Infix", null, "construct", K30, K3, false, K4, false, K31);
    }
    private static Match parseInfixOp_15(Session s, Frame f) {
        return s.rule(f, 15, 475, false, false, TinyExpressionNeutralParser::e144, null, null, null, K16, K3, false, K4, false, K32);
    }
    private static Match parseMembership_16(Session s, Frame f) {
        return s.rule(f, 16, 476, true, true, TinyExpressionNeutralParser::e158, "recipe:Membership", null, "construct", K33, K3, false, K4, false, K34);
    }
    private static Match parseOperand_17(Session s, Frame f) {
        return s.rule(f, 17, 477, true, true, TinyExpressionNeutralParser::e173, null, null, null, K16, K3, false, K4, false, K35);
    }
    private static Match parsePostfix_18(Session s, Frame f) {
        return s.rule(f, 18, 478, true, true, TinyExpressionNeutralParser::e176, "recipe:Postfix", null, "construct", K36, K3, false, K4, false, K37);
    }
    private static Match parseSuffix_19(Session s, Frame f) {
        return s.rule(f, 19, 479, true, true, TinyExpressionNeutralParser::e181, null, null, null, K16, K3, false, K4, false, K38);
    }
    private static Match parseField_20(Session s, Frame f) {
        return s.rule(f, 20, 480, false, false, TinyExpressionNeutralParser::e185, "recipe:Field", null, "construct", K39, K3, false, K4, false, K40);
    }
    private static Match parseSlice_21(Session s, Frame f) {
        return s.rule(f, 21, 481, true, true, TinyExpressionNeutralParser::e187, "recipe:Slice", null, "construct", K41, K3, false, K4, false, K42);
    }
    private static Match parseMemberCall_22(Session s, Frame f) {
        return s.rule(f, 22, 482, true, true, TinyExpressionNeutralParser::e199, "recipe:MemberCall", null, "construct", K43, K3, false, K4, false, K34);
    }
    private static Match parsePrimary_23(Session s, Frame f) {
        return s.rule(f, 23, 483, true, true, TinyExpressionNeutralParser::e216, null, null, null, K16, K3, false, K4, false, K29);
    }
    private static Match parseNumeral_24(Session s, Frame f) {
        return s.rule(f, 24, 484, false, false, TinyExpressionNeutralParser::e228, "recipe:Numeral", null, "construct", K44, K3, false, K4, false, K45);
    }
    private static Match parseText_25(Session s, Frame f) {
        return s.rule(f, 25, 485, false, false, TinyExpressionNeutralParser::e230, "recipe:Text", null, "construct", K46, K3, false, K4, false, K47);
    }
    private static Match parseVariable_26(Session s, Frame f) {
        return s.rule(f, 26, 486, true, true, TinyExpressionNeutralParser::e232, "recipe:Variable", null, "construct", K48, K3, false, K4, false, K28);
    }
    private static Match parseCast_27(Session s, Frame f) {
        return s.rule(f, 27, 487, false, false, TinyExpressionNeutralParser::e237, "recipe:Cast", null, "construct", K49, K3, false, K4, false, K50);
    }
    private static Match parseParen_28(Session s, Frame f) {
        return s.rule(f, 28, 488, true, true, TinyExpressionNeutralParser::e246, "recipe:Paren", null, "construct", K51, K3, false, K4, false, K34);
    }
    private static Match parseIf_29(Session s, Frame f) {
        return s.rule(f, 29, 489, true, true, TinyExpressionNeutralParser::e256, "recipe:If", null, "construct", K52, K3, false, K4, false, K53);
    }
    private static Match parseMatch_30(Session s, Frame f) {
        return s.rule(f, 30, 490, true, true, TinyExpressionNeutralParser::e268, "recipe:Match", null, "construct", K54, K3, false, K4, false, K55);
    }
    private static Match parseCase_31(Session s, Frame f) {
        return s.rule(f, 31, 491, true, true, TinyExpressionNeutralParser::e283, "recipe:Case", null, "construct", K56, K3, false, K4, false, K57);
    }
    private static Match parseDefault_32(Session s, Frame f) {
        return s.rule(f, 32, 492, true, true, TinyExpressionNeutralParser::e287, "recipe:Default", null, "construct", K58, K3, false, K4, false, K59);
    }
    private static Match parseFunction_33(Session s, Frame f) {
        return s.rule(f, 33, 493, true, true, TinyExpressionNeutralParser::e291, "recipe:Function", null, "construct", K60, K3, false, K4, false, K34);
    }
    private static Match parseName_34(Session s, Frame f) {
        return s.rule(f, 34, 494, false, false, TinyExpressionNeutralParser::e308, "recipe:Name", null, "construct", K61, K3, false, K4, false, K62);
    }
    private static Match parseExternal_35(Session s, Frame f) {
        return s.rule(f, 35, 495, true, true, TinyExpressionNeutralParser::e313, "recipe:External", null, "construct", K63, K3, false, K4, false, K64);
    }
    private static Match parseCalleeClassName_36(Session s, Frame f) {
        return s.rule(f, 36, 496, false, false, TinyExpressionNeutralParser::e424, "recipe:CalleeClassName", null, "construct", K65, K3, false, K4, false, K66);
    }
    private static Match parseCall_37(Session s, Frame f) {
        return s.rule(f, 37, 497, true, true, TinyExpressionNeutralParser::e430, "recipe:Call", null, "construct", K67, K3, false, K4, false, K68);
    }
    private static Match parseTernary_38(Session s, Frame f) {
        return s.rule(f, 38, 498, true, true, TinyExpressionNeutralParser::e454, "recipe:Ternary", null, "construct", K69, K3, false, K4, false, K70);
    }
    private static Match e0(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e0M(s, f) : e0C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e0M : TinyExpressionNeutralParser::e0C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3065:3249:body/seq", false, false, "node", true, K4);
    }
    private static Match e0C(Session s, Frame f) {
        return s.sequence(f, K76, K75);
    }
    private static Match e0M(Session s, Frame f) {
        return s.sequence(f, K76, K75);
    }
    private static Match e1(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e1M(s, f) : e1C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e1M : TinyExpressionNeutralParser::e1C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3065:3090:body/0/repeat", true, false, "node", true, K77);
    }
    private static Match e1C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e2, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e1M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e2, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e2(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e2M(s, f) : e2C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e2M : TinyExpressionNeutralParser::e2C, K78, K79, K80, K81, K81, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3067:3076:body/0/0/ruleRef", false, false, "node", false, K82);
    }
    private static Match e2C(Session s, Frame f) {
        return parseCodeBlock_1(s, f);
    }
    private static Match e2M(Session s, Frame f) {
        return parseCodeBlock_1(s, f);
    }
    private static Match e3(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e3M(s, f) : e3C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e3M : TinyExpressionNeutralParser::e3C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3091:3121:body/1/repeat", true, false, "node", true, K77);
    }
    private static Match e3C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e4, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e3M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e4, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e4(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e4M(s, f) : e4C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e4M : TinyExpressionNeutralParser::e4C, K83, K84, K80, K81, K81, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3093:3110:body/1/0/ruleRef", false, false, "node", false, K9);
    }
    private static Match e4C(Session s, Frame f) {
        return parseImportDeclaration_2(s, f);
    }
    private static Match e4M(Session s, Frame f) {
        return parseImportDeclaration_2(s, f);
    }
    private static Match e5(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e5M(s, f) : e5C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e5M : TinyExpressionNeutralParser::e5C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3122:3159:body/2/repeat", true, false, "node", true, K77);
    }
    private static Match e5C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e6, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e5M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e6, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e6(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e6M(s, f) : e6C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e6M : TinyExpressionNeutralParser::e6C, K85, K86, K80, K81, K81, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3124:3143:body/2/0/ruleRef", false, false, "node", false, K87);
    }
    private static Match e6C(Session s, Frame f) {
        return parseVariableDeclaration_5(s, f);
    }
    private static Match e6M(Session s, Frame f) {
        return parseVariableDeclaration_5(s, f);
    }
    private static Match e7(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e7M(s, f) : e7C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e7M : TinyExpressionNeutralParser::e7C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3164:3191:body/3/repeat", true, false, "node", true, K77);
    }
    private static Match e7C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e8, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e7M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e8, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e8(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e8M(s, f) : e8C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e8M : TinyExpressionNeutralParser::e8C, K88, K89, K80, K81, K81, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3166:3176:body/3/0/ruleRef", false, false, "node", false, K20);
    }
    private static Match e8C(Session s, Frame f) {
        return parseAnnotation_8(s, f);
    }
    private static Match e8M(Session s, Frame f) {
        return parseAnnotation_8(s, f);
    }
    private static Match e9(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e9M(s, f) : e9C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e9M : TinyExpressionNeutralParser::e9C, K90, K91, K80, K81, K81, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3192:3202:body/4/ruleRef", false, false, "node", false, K82);
    }
    private static Match e9C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e9M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e10(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e10M(s, f) : e10C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e10M : TinyExpressionNeutralParser::e10C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3215:3245:body/5/repeat", true, false, "node", true, K77);
    }
    private static Match e10C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e11, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e10M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e11, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e11(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e11M(s, f) : e11C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e11M : TinyExpressionNeutralParser::e11C, K92, K93, K80, K81, K81, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3217:3234:body/5/0/ruleRef", false, false, "node", false, K24);
    }
    private static Match e11C(Session s, Frame f) {
        return parseMethodDeclaration_10(s, f);
    }
    private static Match e11M(Session s, Frame f) {
        return parseMethodDeclaration_10(s, f);
    }
    private static Match e12(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e12M(s, f) : e12C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e12M : TinyExpressionNeutralParser::e12C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3246:3249:body/6/tokenRef", false, true, "text", false, K94);
    }
    private static Match e12C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K95,K96);
    }
    private static Match e12M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K95,K96);
    }
    private static Match e13(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e13M(s, f) : e13C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e13M : TinyExpressionNeutralParser::e13C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3308:3359:body/seq", false, false, "text", false, K4);
    }
    private static Match e13C(Session s, Frame f) {
        return s.sequence(f, K99, K98);
    }
    private static Match e13M(Session s, Frame f) {
        return s.sequence(f, K99, K98);
    }
    private static Match e14(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e14M(s, f) : e14C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e14M : TinyExpressionNeutralParser::e14C, K100, K101, K80, K81, K81, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3308:3359:body/0/group", false, false, "text", false, K102);
    }
    private static Match e14C(Session s, Frame f) {
        return e15(s, f);
    }
    private static Match e14M(Session s, Frame f) {
        return e15(s, f);
    }
    private static Match e15(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e15M(s, f) : e15C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e15M : TinyExpressionNeutralParser::e15C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3310:3357:body/0/0/choice", false, false, "text", false, K103);
    }
    private static Match e15C(Session s, Frame f) {
        return s.choice(f,K104,false,null,false);
    }
    private static Match e15M(Session s, Frame f) {
        return s.choice(f,K104,false,null,false);
    }
    private static Match e16(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e16M(s, f) : e16C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e16M : TinyExpressionNeutralParser::e16C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3310:3325:body/0/0/0/tokenRef", false, true, "text", false, K105);
    }
    private static Match e16C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K106,K107);
    }
    private static Match e16M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K106,K107);
    }
    private static Match e17(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e17M(s, f) : e17C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e17M : TinyExpressionNeutralParser::e17C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3328:3357:body/0/0/1/seq", false, false, "text", true, K4);
    }
    private static Match e17C(Session s, Frame f) {
        return s.sequence(f, K110, K109);
    }
    private static Match e17M(Session s, Frame f) {
        return s.sequence(f, K110, K109);
    }
    private static Match e18(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e18M(s, f) : e18C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e18M : TinyExpressionNeutralParser::e18C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3328:3338:body/0/0/1/0/tokenRef", false, true, "text", false, K111);
    }
    private static Match e18C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K112,K113);
    }
    private static Match e18M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K112,K113);
    }
    private static Match e19(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e19M(s, f) : e19C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e19M : TinyExpressionNeutralParser::e19C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3339:3348:body/0/0/1/1/tokenRef", false, true, "text", false, K114);
    }
    private static Match e19C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K115,K116);
    }
    private static Match e19M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K115,K116);
    }
    private static Match e20(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e20M(s, f) : e20C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e20M : TinyExpressionNeutralParser::e20C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3349:3357:body/0/0/1/2/tokenRef", false, true, "text", false, K117);
    }
    private static Match e20C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K118,K119);
    }
    private static Match e20M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K118,K119);
    }
    private static Match e21(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e21M(s, f) : e21C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e21M : TinyExpressionNeutralParser::e21C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3449:3532:body/seq", false, false, "node", false, K4);
    }
    private static Match e21C(Session s, Frame f) {
        return s.sequence(f, K122, K121);
    }
    private static Match e21M(Session s, Frame f) {
        return s.sequence(f, K122, K121);
    }
    private static Match e22(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e22M(s, f) : e22C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e22M : TinyExpressionNeutralParser::e22C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3449:3457:body/0/literal", false, true, "text", false, K123);
    }
    private static Match e22C(Session s, Frame f) {
        return s.literal(f, "import", true, false, K124);
    }
    private static Match e22M(Session s, Frame f) {
        return s.literal(f, "import", true, false, K124);
    }
    private static Match e23(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e23M(s, f) : e23C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e23M : TinyExpressionNeutralParser::e23C, K125, K126, K80, K81, K81, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3458:3467:body/1/ruleRef", false, false, "node", false, K82);
    }
    private static Match e23C(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e23M(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e24(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e24M(s, f) : e24C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e24M : TinyExpressionNeutralParser::e24C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3479:3505:body/2/optional", true, false, "text", false, K127);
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
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e25M : TinyExpressionNeutralParser::e25C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3481:3495:body/2/0/seq", false, false, "text", false, K127);
    }
    private static Match e25C(Session s, Frame f) {
        return s.sequence(f, K130, K129);
    }
    private static Match e25M(Session s, Frame f) {
        return s.sequence(f, K130, K129);
    }
    private static Match e26(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e26M(s, f) : e26C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e26M : TinyExpressionNeutralParser::e26C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3481:3484:body/2/0/0/literal", false, true, "text", false, K127);
    }
    private static Match e26C(Session s, Frame f) {
        return s.literal(f, "#", true, false, K131);
    }
    private static Match e26M(Session s, Frame f) {
        return s.literal(f, "#", true, false, K131);
    }
    private static Match e27(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e27M(s, f) : e27C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e27M : TinyExpressionNeutralParser::e27C, K132, K133, K80, K81, K81, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3485:3495:body/2/0/1/tokenRef", false, true, "text", false, K134);
    }
    private static Match e27C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e27M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e28(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e28M(s, f) : e28C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e28M : TinyExpressionNeutralParser::e28C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3506:3510:body/3/literal", false, true, "text", false, K137);
    }
    private static Match e28C(Session s, Frame f) {
        return s.literal(f, "as", true, false, K138);
    }
    private static Match e28M(Session s, Frame f) {
        return s.literal(f, "as", true, false, K138);
    }
    private static Match e29(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e29M(s, f) : e29C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e29M : TinyExpressionNeutralParser::e29C, K139, K140, K80, K81, K81, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3511:3521:body/4/tokenRef", false, true, "text", false, K134);
    }
    private static Match e29C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e29M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e30(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e30M(s, f) : e30C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e30M : TinyExpressionNeutralParser::e30C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3529:3532:body/5/literal", false, true, "text", false, K141);
    }
    private static Match e30C(Session s, Frame f) {
        return s.literal(f, ";", true, false, K142);
    }
    private static Match e30M(Session s, Frame f) {
        return s.literal(f, ";", true, false, K142);
    }
    private static Match e31(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e31M(s, f) : e31C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e31M : TinyExpressionNeutralParser::e31C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::ClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3599:3640:body/seq", false, false, "text", false, K4);
    }
    private static Match e31C(Session s, Frame f) {
        return s.sequence(f, K143, K129);
    }
    private static Match e31M(Session s, Frame f) {
        return s.sequence(f, K143, K129);
    }
    private static Match e32(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e32M(s, f) : e32C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e32M : TinyExpressionNeutralParser::e32C, K144, K145, K80, K81, K81, "TinyExpressionNeutral::ClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3599:3609:body/0/tokenRef", false, true, "text", false, K134);
    }
    private static Match e32C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e32M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e33(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e33M(s, f) : e33C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e33M : TinyExpressionNeutralParser::e33C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::ClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3616:3640:body/1/repeat", true, false, "text", false, K146);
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
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e34M : TinyExpressionNeutralParser::e34C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::ClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3618:3632:body/1/0/seq", false, false, "text", false, K146);
    }
    private static Match e34C(Session s, Frame f) {
        return s.sequence(f, K147, K129);
    }
    private static Match e34M(Session s, Frame f) {
        return s.sequence(f, K147, K129);
    }
    private static Match e35(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e35M(s, f) : e35C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e35M : TinyExpressionNeutralParser::e35C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::ClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3618:3621:body/1/0/0/literal", false, true, "text", false, K146);
    }
    private static Match e35C(Session s, Frame f) {
        return s.literal(f, ".", true, false, K148);
    }
    private static Match e35M(Session s, Frame f) {
        return s.literal(f, ".", true, false, K148);
    }
    private static Match e36(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e36M(s, f) : e36C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e36M : TinyExpressionNeutralParser::e36C, K149, K150, K80, K81, K81, "TinyExpressionNeutral::ClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3622:3632:body/1/0/1/tokenRef", false, true, "text", false, K134);
    }
    private static Match e36C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e36M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e37(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e37M(s, f) : e37C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e37M : TinyExpressionNeutralParser::e37C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::TypeRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3703:3760:body/choice", false, false, "text", false, K4);
    }
    private static Match e37C(Session s, Frame f) {
        return s.choice(f,K151,false,null,false);
    }
    private static Match e37M(Session s, Frame f) {
        return s.choice(f,K151,false,null,false);
    }
    private static Match e38(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e38M(s, f) : e38C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e38M : TinyExpressionNeutralParser::e38C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::TypeRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3703:3729:body/0/seq", false, false, "text", true, K4);
    }
    private static Match e38C(Session s, Frame f) {
        return s.sequence(f, K152, K129);
    }
    private static Match e38M(Session s, Frame f) {
        return s.sequence(f, K152, K129);
    }
    private static Match e39(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e39M(s, f) : e39C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e39M : TinyExpressionNeutralParser::e39C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::TypeRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3703:3719:body/0/0/optional", true, false, "text", false, K153);
    }
    private static Match e39C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e40);
    }
    private static Match e39M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e40);
    }
    private static Match e40(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e40M(s, f) : e40C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e40M : TinyExpressionNeutralParser::e40C, K154, K155, K80, K81, K81, "TinyExpressionNeutral::TypeRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3705:3707:body/0/0/0/tokenRef", false, true, "text", false, K156);
    }
    private static Match e40C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K157,K158);
    }
    private static Match e40M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K157,K158);
    }
    private static Match e41(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e41M(s, f) : e41C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e41M : TinyExpressionNeutralParser::e41C, K159, K160, K80, K81, K81, "TinyExpressionNeutral::TypeRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3720:3729:body/0/1/tokenRef", false, true, "text", false, K161);
    }
    private static Match e41C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K162,K163);
    }
    private static Match e41M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K162,K163);
    }
    private static Match e42(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e42M(s, f) : e42C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e42M : TinyExpressionNeutralParser::e42C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::TypeRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3738:3760:body/1/seq", false, false, "text", true, K4);
    }
    private static Match e42C(Session s, Frame f) {
        return s.sequence(f, K164, K129);
    }
    private static Match e42M(Session s, Frame f) {
        return s.sequence(f, K164, K129);
    }
    private static Match e43(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e43M(s, f) : e43C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e43M : TinyExpressionNeutralParser::e43C, K165, K155, K80, K81, K81, "TinyExpressionNeutral::TypeRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3738:3740:body/1/0/tokenRef", false, true, "text", false, K156);
    }
    private static Match e43C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K157,K158);
    }
    private static Match e43M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K157,K158);
    }
    private static Match e44(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e44M(s, f) : e44C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e44M : TinyExpressionNeutralParser::e44C, K166, K160, K80, K81, K81, "TinyExpressionNeutral::TypeRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3751:3760:body/1/1/tokenRef", false, true, "text", false, K167);
    }
    private static Match e44C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K168);
    }
    private static Match e44M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K168);
    }
    private static Match e45(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e45M(s, f) : e45C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e45M : TinyExpressionNeutralParser::e45C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3928:4093:body/seq", false, false, "node", true, K4);
    }
    private static Match e45C(Session s, Frame f) {
        return s.sequence(f, K169, K75);
    }
    private static Match e45M(Session s, Frame f) {
        return s.sequence(f, K169, K75);
    }
    private static Match e46(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e46M(s, f) : e46C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e46M : TinyExpressionNeutralParser::e46C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3928:3950:body/0/group", false, false, "text", true, K170);
    }
    private static Match e46C(Session s, Frame f) {
        return e47(s, f);
    }
    private static Match e46M(Session s, Frame f) {
        return e47(s, f);
    }
    private static Match e47(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e47M(s, f) : e47C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e47M : TinyExpressionNeutralParser::e47C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3930:3948:body/0/0/choice", false, false, "text", false, K170);
    }
    private static Match e47C(Session s, Frame f) {
        return s.choice(f,K171,false,null,false);
    }
    private static Match e47M(Session s, Frame f) {
        return s.choice(f,K171,false,null,false);
    }
    private static Match e48(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e48M(s, f) : e48C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e48M : TinyExpressionNeutralParser::e48C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3930:3940:body/0/0/0/literal", false, true, "text", false, K172);
    }
    private static Match e48C(Session s, Frame f) {
        return s.literal(f, "variable", true, false, K173);
    }
    private static Match e48M(Session s, Frame f) {
        return s.literal(f, "variable", true, false, K173);
    }
    private static Match e49(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e49M(s, f) : e49C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e49M : TinyExpressionNeutralParser::e49C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3943:3948:body/0/0/1/literal", false, true, "text", false, K174);
    }
    private static Match e49C(Session s, Frame f) {
        return s.literal(f, "var", true, false, K175);
    }
    private static Match e49M(Session s, Frame f) {
        return s.literal(f, "var", true, false, K175);
    }
    private static Match e50(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e50M(s, f) : e50C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e50M : TinyExpressionNeutralParser::e50C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3951:3954:body/1/literal", false, true, "text", false, K28);
    }
    private static Match e50C(Session s, Frame f) {
        return s.literal(f, "$", true, false, K176);
    }
    private static Match e50M(Session s, Frame f) {
        return s.literal(f, "$", true, false, K176);
    }
    private static Match e51(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e51M(s, f) : e51C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e51M : TinyExpressionNeutralParser::e51C, K177, K160, K80, K81, K81, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3955:3965:body/2/tokenRef", false, true, "text", false, K134);
    }
    private static Match e51C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e51M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e52(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e52M(s, f) : e52C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e52M : TinyExpressionNeutralParser::e52C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3972:3989:body/3/optional", true, false, "node", false, K153);
    }
    private static Match e52C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e53);
    }
    private static Match e52M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e53);
    }
    private static Match e53(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e53M(s, f) : e53C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e53M : TinyExpressionNeutralParser::e53C, K178, K179, K80, K81, K81, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3974:3981:body/3/0/ruleRef", false, false, "node", false, K82);
    }
    private static Match e53C(Session s, Frame f) {
        return parseTypeRef_4(s, f);
    }
    private static Match e53M(Session s, Frame f) {
        return parseTypeRef_4(s, f);
    }
    private static Match e54(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e54M(s, f) : e54C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e54M : TinyExpressionNeutralParser::e54C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3994:4052:body/4/optional", true, false, "node", true, K180);
    }
    private static Match e54C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e55);
    }
    private static Match e54M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e55);
    }
    private static Match e55(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e55M(s, f) : e55C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e55M : TinyExpressionNeutralParser::e55C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3996:4043:body/4/0/seq", false, false, "node", true, K180);
    }
    private static Match e55C(Session s, Frame f) {
        return s.sequence(f, K181, K109);
    }
    private static Match e55M(Session s, Frame f) {
        return s.sequence(f, K181, K109);
    }
    private static Match e56(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e56M(s, f) : e56C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e56M : TinyExpressionNeutralParser::e56C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3996:4001:body/4/0/0/literal", false, true, "text", false, K180);
    }
    private static Match e56C(Session s, Frame f) {
        return s.literal(f, "set", true, false, K182);
    }
    private static Match e56M(Session s, Frame f) {
        return s.literal(f, "set", true, false, K182);
    }
    private static Match e57(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e57M(s, f) : e57C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e57M : TinyExpressionNeutralParser::e57C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4002:4032:body/4/0/1/optional", true, false, "node", false, K153);
    }
    private static Match e57C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e58);
    }
    private static Match e57M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e58);
    }
    private static Match e58(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e58M(s, f) : e58C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e58M : TinyExpressionNeutralParser::e58C, K183, K184, K80, K81, K81, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4004:4016:body/4/0/1/0/ruleRef", false, false, "node", false, K18);
    }
    private static Match e58C(Session s, Frame f) {
        return parseOnlyIfAbsent_7(s, f);
    }
    private static Match e58M(Session s, Frame f) {
        return parseOnlyIfAbsent_7(s, f);
    }
    private static Match e59(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e59M(s, f) : e59C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e59M : TinyExpressionNeutralParser::e59C, K185, K186, K80, K81, K81, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4033:4043:body/4/0/2/ruleRef", false, false, "node", false, K82);
    }
    private static Match e59C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e59M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e60(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e60M(s, f) : e60C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e60M : TinyExpressionNeutralParser::e60C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4057:4085:body/5/optional", true, false, "text", false, K153);
    }
    private static Match e60C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e61);
    }
    private static Match e60M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e61);
    }
    private static Match e61(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e61M(s, f) : e61C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e61M : TinyExpressionNeutralParser::e61C, K187, K188, K80, K81, K81, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4059:4070:body/5/0/ruleRef", false, false, "text", false, K17);
    }
    private static Match e61C(Session s, Frame f) {
        return parseDescription_6(s, f);
    }
    private static Match e61M(Session s, Frame f) {
        return parseDescription_6(s, f);
    }
    private static Match e62(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e62M(s, f) : e62C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e62M : TinyExpressionNeutralParser::e62C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4090:4093:body/6/literal", false, true, "text", false, K141);
    }
    private static Match e62C(Session s, Frame f) {
        return s.literal(f, ";", true, false, K142);
    }
    private static Match e62M(Session s, Frame f) {
        return s.literal(f, ";", true, false, K142);
    }
    private static Match e63(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e63M(s, f) : e63C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e63M : TinyExpressionNeutralParser::e63C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Description", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4114:4138:body/seq", false, false, "text", false, K4);
    }
    private static Match e63C(Session s, Frame f) {
        return s.sequence(f, K189, K109);
    }
    private static Match e63M(Session s, Frame f) {
        return s.sequence(f, K189, K109);
    }
    private static Match e64(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e64M(s, f) : e64C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e64M : TinyExpressionNeutralParser::e64C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Description", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4114:4127:body/0/literal", false, true, "text", false, K190);
    }
    private static Match e64C(Session s, Frame f) {
        return s.literal(f, "description", true, false, K191);
    }
    private static Match e64M(Session s, Frame f) {
        return s.literal(f, "description", true, false, K191);
    }
    private static Match e65(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e65M(s, f) : e65C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e65M : TinyExpressionNeutralParser::e65C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Description", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4128:4131:body/1/literal", false, true, "text", false, K22);
    }
    private static Match e65C(Session s, Frame f) {
        return s.literal(f, "=", true, false, K192);
    }
    private static Match e65M(Session s, Frame f) {
        return s.literal(f, "=", true, false, K192);
    }
    private static Match e66(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e66M(s, f) : e66C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e66M : TinyExpressionNeutralParser::e66C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Description", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4132:4138:body/2/tokenRef", false, true, "text", false, K193);
    }
    private static Match e66C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K194,K195);
    }
    private static Match e66M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K194,K195);
    }
    private static Match e67(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e67M(s, f) : e67C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e67M : TinyExpressionNeutralParser::e67C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::OnlyIfAbsent", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4186:4205:body/seq", false, false, "text", false, K4);
    }
    private static Match e67C(Session s, Frame f) {
        return s.sequence(f, K196, K109);
    }
    private static Match e67M(Session s, Frame f) {
        return s.sequence(f, K196, K109);
    }
    private static Match e68(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e68M(s, f) : e68C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e68M : TinyExpressionNeutralParser::e68C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::OnlyIfAbsent", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4186:4190:body/0/literal", false, true, "text", false, K197);
    }
    private static Match e68C(Session s, Frame f) {
        return s.literal(f, "if", true, false, K198);
    }
    private static Match e68M(Session s, Frame f) {
        return s.literal(f, "if", true, false, K198);
    }
    private static Match e69(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e69M(s, f) : e69C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e69M : TinyExpressionNeutralParser::e69C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::OnlyIfAbsent", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4191:4196:body/1/literal", false, true, "text", false, K199);
    }
    private static Match e69C(Session s, Frame f) {
        return s.literal(f, "not", true, false, K200);
    }
    private static Match e69M(Session s, Frame f) {
        return s.literal(f, "not", true, false, K200);
    }
    private static Match e70(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e70M(s, f) : e70C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e70M : TinyExpressionNeutralParser::e70C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::OnlyIfAbsent", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4197:4205:body/2/literal", false, true, "text", false, K201);
    }
    private static Match e70C(Session s, Frame f) {
        return s.literal(f, "exists", true, false, K202);
    }
    private static Match e70M(Session s, Frame f) {
        return s.literal(f, "exists", true, false, K202);
    }
    private static Match e71(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e71M(s, f) : e71C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e71M : TinyExpressionNeutralParser::e71C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4276:4380:body/seq", false, false, "node", true, K4);
    }
    private static Match e71C(Session s, Frame f) {
        return s.sequence(f, K205, K204);
    }
    private static Match e71M(Session s, Frame f) {
        return s.sequence(f, K205, K204);
    }
    private static Match e72(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e72M(s, f) : e72C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e72M : TinyExpressionNeutralParser::e72C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4276:4279:body/0/literal", false, true, "text", false, K206);
    }
    private static Match e72C(Session s, Frame f) {
        return s.literal(f, "@", true, false, K207);
    }
    private static Match e72M(Session s, Frame f) {
        return s.literal(f, "@", true, false, K207);
    }
    private static Match e73(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e73M(s, f) : e73C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e73M : TinyExpressionNeutralParser::e73C, K208, K160, K80, K81, K81, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4280:4290:body/1/tokenRef", false, true, "text", false, K134);
    }
    private static Match e73C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e73M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e74(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e74M(s, f) : e74C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e74M : TinyExpressionNeutralParser::e74C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4297:4300:body/2/literal", false, true, "text", false, K209);
    }
    private static Match e74C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e74M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e75(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e75M(s, f) : e75C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e75M : TinyExpressionNeutralParser::e75C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4301:4376:body/3/optional", true, false, "node", true, K153);
    }
    private static Match e75C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e76);
    }
    private static Match e75M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e76);
    }
    private static Match e76(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e76M(s, f) : e76C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e76M : TinyExpressionNeutralParser::e76C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4303:4374:body/3/0/seq", false, false, "node", true, K4);
    }
    private static Match e76C(Session s, Frame f) {
        return s.sequence(f, K211, K129);
    }
    private static Match e76M(Session s, Frame f) {
        return s.sequence(f, K211, K129);
    }
    private static Match e77(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e77M(s, f) : e77C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e77M : TinyExpressionNeutralParser::e77C, K212, K213, K80, K81, K81, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4303:4322:body/3/0/0/ruleRef", false, false, "node", false, K22);
    }
    private static Match e77C(Session s, Frame f) {
        return parseAnnotationParameter_9(s, f);
    }
    private static Match e77M(Session s, Frame f) {
        return parseAnnotationParameter_9(s, f);
    }
    private static Match e78(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e78M(s, f) : e78C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e78M : TinyExpressionNeutralParser::e78C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4335:4374:body/3/0/1/repeat", true, false, "node", true, K214);
    }
    private static Match e78C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e79, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e78M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e79, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e79(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e79M(s, f) : e79C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e79M : TinyExpressionNeutralParser::e79C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4337:4360:body/3/0/1/0/seq", false, false, "node", false, K214);
    }
    private static Match e79C(Session s, Frame f) {
        return s.sequence(f, K215, K129);
    }
    private static Match e79M(Session s, Frame f) {
        return s.sequence(f, K215, K129);
    }
    private static Match e80(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e80M(s, f) : e80C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e80M : TinyExpressionNeutralParser::e80C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4337:4340:body/3/0/1/0/0/literal", false, true, "text", false, K214);
    }
    private static Match e80C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e80M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e81(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e81M(s, f) : e81C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e81M : TinyExpressionNeutralParser::e81C, K217, K213, K80, K81, K81, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4341:4360:body/3/0/1/0/1/ruleRef", false, false, "node", false, K22);
    }
    private static Match e81C(Session s, Frame f) {
        return parseAnnotationParameter_9(s, f);
    }
    private static Match e81M(Session s, Frame f) {
        return parseAnnotationParameter_9(s, f);
    }
    private static Match e82(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e82M(s, f) : e82C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e82M : TinyExpressionNeutralParser::e82C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4377:4380:body/4/literal", false, true, "text", false, K218);
    }
    private static Match e82C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e82M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e83(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e83M(s, f) : e83C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e83M : TinyExpressionNeutralParser::e83C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::AnnotationParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4463:4494:body/seq", false, false, "node", false, K4);
    }
    private static Match e83C(Session s, Frame f) {
        return s.sequence(f, K220, K109);
    }
    private static Match e83M(Session s, Frame f) {
        return s.sequence(f, K220, K109);
    }
    private static Match e84(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e84M(s, f) : e84C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e84M : TinyExpressionNeutralParser::e84C, K221, K160, K80, K81, K81, "TinyExpressionNeutral::AnnotationParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4463:4473:body/0/tokenRef", false, true, "text", false, K134);
    }
    private static Match e84C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e84M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e85(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e85M(s, f) : e85C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e85M : TinyExpressionNeutralParser::e85C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::AnnotationParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4480:4483:body/1/literal", false, true, "text", false, K22);
    }
    private static Match e85C(Session s, Frame f) {
        return s.literal(f, "=", true, false, K192);
    }
    private static Match e85M(Session s, Frame f) {
        return s.literal(f, "=", true, false, K192);
    }
    private static Match e86(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e86M(s, f) : e86C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e86M : TinyExpressionNeutralParser::e86C, K222, K186, K80, K81, K81, "TinyExpressionNeutral::AnnotationParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4484:4494:body/2/ruleRef", false, false, "node", false, K82);
    }
    private static Match e86C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e86M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e87(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e87M(s, f) : e87C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e87M : TinyExpressionNeutralParser::e87C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4630:4764:body/seq", false, false, "node", true, K4);
    }
    private static Match e87C(Session s, Frame f) {
        return s.sequence(f, K225, K224);
    }
    private static Match e87M(Session s, Frame f) {
        return s.sequence(f, K225, K224);
    }
    private static Match e88(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e88M(s, f) : e88C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e88M : TinyExpressionNeutralParser::e88C, K226, K179, K80, K81, K81, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4630:4669:body/0/group", false, false, "text", false, K227);
    }
    private static Match e88C(Session s, Frame f) {
        return e89(s, f);
    }
    private static Match e88M(Session s, Frame f) {
        return e89(s, f);
    }
    private static Match e89(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e89M(s, f) : e89C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e89M : TinyExpressionNeutralParser::e89C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4632:4667:body/0/0/choice", false, false, "text", false, K228);
    }
    private static Match e89C(Session s, Frame f) {
        return s.choice(f,K229,false,null,false);
    }
    private static Match e89M(Session s, Frame f) {
        return s.choice(f,K229,false,null,false);
    }
    private static Match e90(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e90M(s, f) : e90C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e90M : TinyExpressionNeutralParser::e90C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4632:4648:body/0/0/0/tokenRef", false, true, "text", false, K230);
    }
    private static Match e90C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K231,K232);
    }
    private static Match e90M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K231,K232);
    }
    private static Match e91(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e91M(s, f) : e91C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e91M : TinyExpressionNeutralParser::e91C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4651:4667:body/0/0/1/tokenRef", false, true, "text", false, K233);
    }
    private static Match e91C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K234,K235);
    }
    private static Match e91M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K234,K235);
    }
    private static Match e92(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e92M(s, f) : e92C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e92M : TinyExpressionNeutralParser::e92C, K236, K160, K80, K81, K81, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4676:4686:body/1/tokenRef", false, true, "text", false, K134);
    }
    private static Match e92C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e92M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e93(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e93M(s, f) : e93C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e93M : TinyExpressionNeutralParser::e93C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4693:4696:body/2/literal", false, true, "text", false, K209);
    }
    private static Match e93C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e93M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e94(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e94M(s, f) : e94C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e94M : TinyExpressionNeutralParser::e94C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4697:4729:body/3/optional", true, false, "node", false, K153);
    }
    private static Match e94C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e95);
    }
    private static Match e94M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e95);
    }
    private static Match e95(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e95M(s, f) : e95C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e95M : TinyExpressionNeutralParser::e95C, K237, K213, K80, K81, K81, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4699:4715:body/3/0/ruleRef", false, false, "node", false, K82);
    }
    private static Match e95C(Session s, Frame f) {
        return parseMethodParameters_11(s, f);
    }
    private static Match e95M(Session s, Frame f) {
        return parseMethodParameters_11(s, f);
    }
    private static Match e96(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e96M(s, f) : e96C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e96M : TinyExpressionNeutralParser::e96C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4730:4733:body/4/literal", false, true, "text", false, K218);
    }
    private static Match e96C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e96M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e97(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e97M(s, f) : e97C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e97M : TinyExpressionNeutralParser::e97C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4734:4737:body/5/literal", false, true, "text", false, K238);
    }
    private static Match e97C(Session s, Frame f) {
        return s.literal(f, "{", true, false, K239);
    }
    private static Match e97M(Session s, Frame f) {
        return s.literal(f, "{", true, false, K239);
    }
    private static Match e98(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e98M(s, f) : e98C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e98M : TinyExpressionNeutralParser::e98C, K240, K91, K80, K81, K81, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4738:4748:body/6/ruleRef", false, false, "node", false, K82);
    }
    private static Match e98C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e98M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e99(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e99M(s, f) : e99C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e99M : TinyExpressionNeutralParser::e99C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4761:4764:body/7/literal", false, true, "text", false, K241);
    }
    private static Match e99C(Session s, Frame f) {
        return s.literal(f, "}", true, false, K242);
    }
    private static Match e99M(Session s, Frame f) {
        return s.literal(f, "}", true, false, K242);
    }
    private static Match e100(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e100M(s, f) : e100C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e100M : TinyExpressionNeutralParser::e100C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodParameters", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4837:4892:body/seq", false, false, "node", true, K4);
    }
    private static Match e100C(Session s, Frame f) {
        return s.sequence(f, K243, K129);
    }
    private static Match e100M(Session s, Frame f) {
        return s.sequence(f, K243, K129);
    }
    private static Match e101(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e101M(s, f) : e101C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e101M : TinyExpressionNeutralParser::e101C, K244, K245, K80, K81, K81, "TinyExpressionNeutral::MethodParameters", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4837:4852:body/0/ruleRef", false, false, "node", false, K28);
    }
    private static Match e101C(Session s, Frame f) {
        return parseMethodParameter_12(s, f);
    }
    private static Match e101M(Session s, Frame f) {
        return parseMethodParameter_12(s, f);
    }
    private static Match e102(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e102M(s, f) : e102C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e102M : TinyExpressionNeutralParser::e102C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodParameters", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4861:4892:body/1/repeat", true, false, "node", true, K214);
    }
    private static Match e102C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e103, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e102M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e103, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e103(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e103M(s, f) : e103C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e103M : TinyExpressionNeutralParser::e103C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodParameters", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4863:4882:body/1/0/seq", false, false, "node", false, K214);
    }
    private static Match e103C(Session s, Frame f) {
        return s.sequence(f, K246, K129);
    }
    private static Match e103M(Session s, Frame f) {
        return s.sequence(f, K246, K129);
    }
    private static Match e104(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e104M(s, f) : e104C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e104M : TinyExpressionNeutralParser::e104C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodParameters", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4863:4866:body/1/0/0/literal", false, true, "text", false, K214);
    }
    private static Match e104C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e104M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e105(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e105M(s, f) : e105C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e105M : TinyExpressionNeutralParser::e105C, K247, K245, K80, K81, K81, "TinyExpressionNeutral::MethodParameters", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4867:4882:body/1/0/1/ruleRef", false, false, "node", false, K28);
    }
    private static Match e105C(Session s, Frame f) {
        return parseMethodParameter_12(s, f);
    }
    private static Match e105M(Session s, Frame f) {
        return parseMethodParameter_12(s, f);
    }
    private static Match e106(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e106M(s, f) : e106C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e106M : TinyExpressionNeutralParser::e106C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4967:5035:body/seq", false, false, "text", false, K4);
    }
    private static Match e106C(Session s, Frame f) {
        return s.sequence(f, K248, K109);
    }
    private static Match e106M(Session s, Frame f) {
        return s.sequence(f, K248, K109);
    }
    private static Match e107(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e107M(s, f) : e107C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e107M : TinyExpressionNeutralParser::e107C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4967:4970:body/0/literal", false, true, "text", false, K28);
    }
    private static Match e107C(Session s, Frame f) {
        return s.literal(f, "$", true, false, K176);
    }
    private static Match e107M(Session s, Frame f) {
        return s.literal(f, "$", true, false, K176);
    }
    private static Match e108(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e108M(s, f) : e108C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e108M : TinyExpressionNeutralParser::e108C, K249, K160, K80, K81, K81, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4971:4981:body/1/tokenRef", false, true, "text", false, K134);
    }
    private static Match e108C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e108M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e109(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e109M(s, f) : e109C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e109M : TinyExpressionNeutralParser::e109C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4988:5035:body/2/optional", true, false, "text", false, K137);
    }
    private static Match e109C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e110);
    }
    private static Match e109M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e110);
    }
    private static Match e110(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e110M(s, f) : e110C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e110M : TinyExpressionNeutralParser::e110C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4990:5027:body/2/0/seq", false, false, "text", false, K137);
    }
    private static Match e110C(Session s, Frame f) {
        return s.sequence(f, K250, K129);
    }
    private static Match e110M(Session s, Frame f) {
        return s.sequence(f, K250, K129);
    }
    private static Match e111(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e111M(s, f) : e111C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e111M : TinyExpressionNeutralParser::e111C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4990:4994:body/2/0/0/literal", false, true, "text", false, K137);
    }
    private static Match e111C(Session s, Frame f) {
        return s.literal(f, "as", true, false, K138);
    }
    private static Match e111M(Session s, Frame f) {
        return s.literal(f, "as", true, false, K138);
    }
    private static Match e112(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e112M(s, f) : e112C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e112M : TinyExpressionNeutralParser::e112C, K251, K179, K80, K81, K81, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4995:5027:body/2/0/1/group", false, false, "text", false, K252);
    }
    private static Match e112C(Session s, Frame f) {
        return e113(s, f);
    }
    private static Match e112M(Session s, Frame f) {
        return e113(s, f);
    }
    private static Match e113(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e113M(s, f) : e113C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e113M : TinyExpressionNeutralParser::e113C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4997:5025:body/2/0/1/0/choice", false, false, "text", false, K253);
    }
    private static Match e113C(Session s, Frame f) {
        return s.choice(f,K254,false,null,false);
    }
    private static Match e113M(Session s, Frame f) {
        return s.choice(f,K254,false,null,false);
    }
    private static Match e114(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e114M(s, f) : e114C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e114M : TinyExpressionNeutralParser::e114C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4997:5013:body/2/0/1/0/0/tokenRef", false, true, "text", false, K230);
    }
    private static Match e114C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K231,K232);
    }
    private static Match e114M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K231,K232);
    }
    private static Match e115(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e115M(s, f) : e115C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e115M : TinyExpressionNeutralParser::e115C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5016:5025:body/2/0/1/0/1/tokenRef", false, true, "text", false, K255);
    }
    private static Match e115C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K168);
    }
    private static Match e115M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K168);
    }
    private static Match e116(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e116M(s, f) : e116C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e116M : TinyExpressionNeutralParser::e116C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5431:5586:body/choice", false, false, "node", false, K4);
    }
    private static Match e116C(Session s, Frame f) {
        return s.choice(f,K284,false,null,false,K283);
    }
    private static Match e116M(Session s, Frame f) {
        return s.choice(f,K284,false,null,false,K283);
    }
    private static Match e117(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e117M(s, f) : e117C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e117M : TinyExpressionNeutralParser::e117C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5431:5436:body/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e117C(Session s, Frame f) {
        return parseInfix_14(s, f);
    }
    private static Match e117M(Session s, Frame f) {
        return parseInfix_14(s, f);
    }
    private static Match e118(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e118M(s, f) : e118C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e118M : TinyExpressionNeutralParser::e118C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5443:5450:body/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e118C(Session s, Frame f) {
        return parsePostfix_18(s, f);
    }
    private static Match e118M(Session s, Frame f) {
        return parsePostfix_18(s, f);
    }
    private static Match e119(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e119M(s, f) : e119C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e119M : TinyExpressionNeutralParser::e119C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5457:5459:body/2/ruleRef", false, false, "node", false, K4);
    }
    private static Match e119C(Session s, Frame f) {
        return parseIf_29(s, f);
    }
    private static Match e119M(Session s, Frame f) {
        return parseIf_29(s, f);
    }
    private static Match e120(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e120M(s, f) : e120C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e120M : TinyExpressionNeutralParser::e120C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5466:5471:body/3/ruleRef", false, false, "node", false, K4);
    }
    private static Match e120C(Session s, Frame f) {
        return parseMatch_30(s, f);
    }
    private static Match e120M(Session s, Frame f) {
        return parseMatch_30(s, f);
    }
    private static Match e121(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e121M(s, f) : e121C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e121M : TinyExpressionNeutralParser::e121C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5478:5486:body/4/ruleRef", false, false, "node", false, K4);
    }
    private static Match e121C(Session s, Frame f) {
        return parseExternal_35(s, f);
    }
    private static Match e121M(Session s, Frame f) {
        return parseExternal_35(s, f);
    }
    private static Match e122(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e122M(s, f) : e122C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e122M : TinyExpressionNeutralParser::e122C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5493:5497:body/5/ruleRef", false, false, "node", false, K4);
    }
    private static Match e122C(Session s, Frame f) {
        return parseCall_37(s, f);
    }
    private static Match e122M(Session s, Frame f) {
        return parseCall_37(s, f);
    }
    private static Match e123(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e123M(s, f) : e123C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e123M : TinyExpressionNeutralParser::e123C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5504:5511:body/6/ruleRef", false, false, "node", false, K4);
    }
    private static Match e123C(Session s, Frame f) {
        return parseNumeral_24(s, f);
    }
    private static Match e123M(Session s, Frame f) {
        return parseNumeral_24(s, f);
    }
    private static Match e124(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e124M(s, f) : e124C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e124M : TinyExpressionNeutralParser::e124C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5518:5522:body/7/ruleRef", false, false, "node", false, K4);
    }
    private static Match e124C(Session s, Frame f) {
        return parseText_25(s, f);
    }
    private static Match e124M(Session s, Frame f) {
        return parseText_25(s, f);
    }
    private static Match e125(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e125M(s, f) : e125C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e125M : TinyExpressionNeutralParser::e125C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5529:5537:body/8/ruleRef", false, false, "node", false, K4);
    }
    private static Match e125C(Session s, Frame f) {
        return parseVariable_26(s, f);
    }
    private static Match e125M(Session s, Frame f) {
        return parseVariable_26(s, f);
    }
    private static Match e126(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e126M(s, f) : e126C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e126M : TinyExpressionNeutralParser::e126C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5544:5548:body/9/ruleRef", false, false, "node", false, K4);
    }
    private static Match e126C(Session s, Frame f) {
        return parseCast_27(s, f);
    }
    private static Match e126M(Session s, Frame f) {
        return parseCast_27(s, f);
    }
    private static Match e127(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e127M(s, f) : e127C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e127M : TinyExpressionNeutralParser::e127C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5555:5560:body/10/ruleRef", false, false, "node", false, K4);
    }
    private static Match e127C(Session s, Frame f) {
        return parseParen_28(s, f);
    }
    private static Match e127M(Session s, Frame f) {
        return parseParen_28(s, f);
    }
    private static Match e128(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e128M(s, f) : e128C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e128M : TinyExpressionNeutralParser::e128C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5567:5575:body/11/ruleRef", false, false, "node", false, K4);
    }
    private static Match e128C(Session s, Frame f) {
        return parseFunction_33(s, f);
    }
    private static Match e128M(Session s, Frame f) {
        return parseFunction_33(s, f);
    }
    private static Match e129(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e129M(s, f) : e129C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e129M : TinyExpressionNeutralParser::e129C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5582:5586:body/12/ruleRef", false, false, "node", false, K4);
    }
    private static Match e129C(Session s, Frame f) {
        return parseName_34(s, f);
    }
    private static Match e129M(Session s, Frame f) {
        return parseName_34(s, f);
    }
    private static Match e130(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e130M(s, f) : e130C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e130M : TinyExpressionNeutralParser::e130C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5636:5762:body/seq", false, false, "node", true, K4);
    }
    private static Match e130C(Session s, Frame f) {
        return s.sequence(f, K285, K109);
    }
    private static Match e130M(Session s, Frame f) {
        return s.sequence(f, K285, K109);
    }
    private static Match e131(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e131M(s, f) : e131C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e131M : TinyExpressionNeutralParser::e131C, K286, K287, K80, K81, K81, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5636:5643:body/0/ruleRef", false, false, "node", false, K82);
    }
    private static Match e131C(Session s, Frame f) {
        return parseOperand_17(s, f);
    }
    private static Match e131M(Session s, Frame f) {
        return parseOperand_17(s, f);
    }
    private static Match e132(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e132M(s, f) : e132C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e132M : TinyExpressionNeutralParser::e132C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5651:5704:body/1/group", false, false, "node", true, K288);
    }
    private static Match e132C(Session s, Frame f) {
        return e133(s, f);
    }
    private static Match e132M(Session s, Frame f) {
        return e133(s, f);
    }
    private static Match e133(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e133M(s, f) : e133C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e133M : TinyExpressionNeutralParser::e133C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5653:5695:body/1/0/choice", false, false, "node", false, K288);
    }
    private static Match e133C(Session s, Frame f) {
        return s.choice(f,K294,false,null,false,K293);
    }
    private static Match e133M(Session s, Frame f) {
        return s.choice(f,K294,false,null,false,K293);
    }
    private static Match e134(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e134M(s, f) : e134C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e134M : TinyExpressionNeutralParser::e134C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5653:5675:body/1/0/0/seq", false, false, "node", true, K4);
    }
    private static Match e134C(Session s, Frame f) {
        return s.sequence(f, K295, K129);
    }
    private static Match e134M(Session s, Frame f) {
        return s.sequence(f, K295, K129);
    }
    private static Match e135(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e135M(s, f) : e135C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e135M : TinyExpressionNeutralParser::e135C, K296, K287, K80, K81, K81, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5653:5660:body/1/0/0/0/ruleRef", false, false, "text", false, K32);
    }
    private static Match e135C(Session s, Frame f) {
        return parseInfixOp_15(s, f);
    }
    private static Match e135M(Session s, Frame f) {
        return parseInfixOp_15(s, f);
    }
    private static Match e136(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e136M(s, f) : e136C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e136M : TinyExpressionNeutralParser::e136C, K297, K287, K80, K81, K81, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5668:5675:body/1/0/0/1/ruleRef", false, false, "node", false, K82);
    }
    private static Match e136C(Session s, Frame f) {
        return parseOperand_17(s, f);
    }
    private static Match e136M(Session s, Frame f) {
        return parseOperand_17(s, f);
    }
    private static Match e137(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e137M(s, f) : e137C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e137M : TinyExpressionNeutralParser::e137C, K298, K287, K80, K81, K81, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5685:5695:body/1/0/1/ruleRef", false, false, "node", false, K34);
    }
    private static Match e137C(Session s, Frame f) {
        return parseMembership_16(s, f);
    }
    private static Match e137M(Session s, Frame f) {
        return parseMembership_16(s, f);
    }
    private static Match e138(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e138M(s, f) : e138C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e138M : TinyExpressionNeutralParser::e138C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5709:5762:body/2/repeat", true, false, "node", true, K77);
    }
    private static Match e138C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e139, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e138M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e139, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e139(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e139M(s, f) : e139C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e139M : TinyExpressionNeutralParser::e139C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5711:5753:body/2/0/choice", false, false, "node", false, K299);
    }
    private static Match e139C(Session s, Frame f) {
        return s.choice(f,K300,false,null,false,K293);
    }
    private static Match e139M(Session s, Frame f) {
        return s.choice(f,K300,false,null,false,K293);
    }
    private static Match e140(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e140M(s, f) : e140C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e140M : TinyExpressionNeutralParser::e140C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5711:5733:body/2/0/0/seq", false, false, "node", true, K4);
    }
    private static Match e140C(Session s, Frame f) {
        return s.sequence(f, K301, K129);
    }
    private static Match e140M(Session s, Frame f) {
        return s.sequence(f, K301, K129);
    }
    private static Match e141(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e141M(s, f) : e141C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e141M : TinyExpressionNeutralParser::e141C, K302, K287, K80, K81, K81, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5711:5718:body/2/0/0/0/ruleRef", false, false, "text", false, K32);
    }
    private static Match e141C(Session s, Frame f) {
        return parseInfixOp_15(s, f);
    }
    private static Match e141M(Session s, Frame f) {
        return parseInfixOp_15(s, f);
    }
    private static Match e142(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e142M(s, f) : e142C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e142M : TinyExpressionNeutralParser::e142C, K303, K287, K80, K81, K81, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5726:5733:body/2/0/0/1/ruleRef", false, false, "node", false, K82);
    }
    private static Match e142C(Session s, Frame f) {
        return parseOperand_17(s, f);
    }
    private static Match e142M(Session s, Frame f) {
        return parseOperand_17(s, f);
    }
    private static Match e143(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e143M(s, f) : e143C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e143M : TinyExpressionNeutralParser::e143C, K304, K287, K80, K81, K81, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5743:5753:body/2/0/1/ruleRef", false, false, "node", false, K34);
    }
    private static Match e143C(Session s, Frame f) {
        return parseMembership_16(s, f);
    }
    private static Match e143M(Session s, Frame f) {
        return parseMembership_16(s, f);
    }
    private static Match e144(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e144M(s, f) : e144C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e144M : TinyExpressionNeutralParser::e144C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5779:5858:body/choice", false, false, "text", false, K4);
    }
    private static Match e144C(Session s, Frame f) {
        return s.choice(f,K305,false,null,false);
    }
    private static Match e144M(Session s, Frame f) {
        return s.choice(f,K305,false,null,false);
    }
    private static Match e145(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e145M(s, f) : e145C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e145M : TinyExpressionNeutralParser::e145C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5779:5782:body/0/literal", false, true, "text", false, K306);
    }
    private static Match e145C(Session s, Frame f) {
        return s.literal(f, "|", true, false, K307);
    }
    private static Match e145M(Session s, Frame f) {
        return s.literal(f, "|", true, false, K307);
    }
    private static Match e146(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e146M(s, f) : e146C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e146M : TinyExpressionNeutralParser::e146C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5785:5788:body/1/literal", false, true, "text", false, K308);
    }
    private static Match e146C(Session s, Frame f) {
        return s.literal(f, "&", true, false, K309);
    }
    private static Match e146M(Session s, Frame f) {
        return s.literal(f, "&", true, false, K309);
    }
    private static Match e147(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e147M(s, f) : e147C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e147M : TinyExpressionNeutralParser::e147C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5791:5794:body/2/literal", false, true, "text", false, K310);
    }
    private static Match e147C(Session s, Frame f) {
        return s.literal(f, "^", true, false, K311);
    }
    private static Match e147M(Session s, Frame f) {
        return s.literal(f, "^", true, false, K311);
    }
    private static Match e148(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e148M(s, f) : e148C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e148M : TinyExpressionNeutralParser::e148C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5797:5801:body/3/literal", false, true, "text", false, K312);
    }
    private static Match e148C(Session s, Frame f) {
        return s.literal(f, "==", true, false, K313);
    }
    private static Match e148M(Session s, Frame f) {
        return s.literal(f, "==", true, false, K313);
    }
    private static Match e149(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e149M(s, f) : e149C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e149M : TinyExpressionNeutralParser::e149C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5804:5808:body/4/literal", false, true, "text", false, K314);
    }
    private static Match e149C(Session s, Frame f) {
        return s.literal(f, "!=", true, false, K315);
    }
    private static Match e149M(Session s, Frame f) {
        return s.literal(f, "!=", true, false, K315);
    }
    private static Match e150(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e150M(s, f) : e150C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e150M : TinyExpressionNeutralParser::e150C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5811:5815:body/5/literal", false, true, "text", false, K316);
    }
    private static Match e150C(Session s, Frame f) {
        return s.literal(f, "<=", true, false, K317);
    }
    private static Match e150M(Session s, Frame f) {
        return s.literal(f, "<=", true, false, K317);
    }
    private static Match e151(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e151M(s, f) : e151C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e151M : TinyExpressionNeutralParser::e151C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5818:5822:body/6/literal", false, true, "text", false, K318);
    }
    private static Match e151C(Session s, Frame f) {
        return s.literal(f, ">=", true, false, K319);
    }
    private static Match e151M(Session s, Frame f) {
        return s.literal(f, ">=", true, false, K319);
    }
    private static Match e152(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e152M(s, f) : e152C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e152M : TinyExpressionNeutralParser::e152C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5825:5828:body/7/literal", false, true, "text", false, K320);
    }
    private static Match e152C(Session s, Frame f) {
        return s.literal(f, "<", true, false, K321);
    }
    private static Match e152M(Session s, Frame f) {
        return s.literal(f, "<", true, false, K321);
    }
    private static Match e153(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e153M(s, f) : e153C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e153M : TinyExpressionNeutralParser::e153C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5831:5834:body/8/literal", false, true, "text", false, K322);
    }
    private static Match e153C(Session s, Frame f) {
        return s.literal(f, ">", true, false, K323);
    }
    private static Match e153M(Session s, Frame f) {
        return s.literal(f, ">", true, false, K323);
    }
    private static Match e154(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e154M(s, f) : e154C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e154M : TinyExpressionNeutralParser::e154C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5837:5840:body/9/literal", false, true, "text", false, K324);
    }
    private static Match e154C(Session s, Frame f) {
        return s.literal(f, "+", true, false, K325);
    }
    private static Match e154M(Session s, Frame f) {
        return s.literal(f, "+", true, false, K325);
    }
    private static Match e155(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e155M(s, f) : e155C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e155M : TinyExpressionNeutralParser::e155C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5843:5846:body/10/literal", false, true, "text", false, K326);
    }
    private static Match e155C(Session s, Frame f) {
        return s.literal(f, "-", true, false, K327);
    }
    private static Match e155M(Session s, Frame f) {
        return s.literal(f, "-", true, false, K327);
    }
    private static Match e156(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e156M(s, f) : e156C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e156M : TinyExpressionNeutralParser::e156C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5849:5852:body/11/literal", false, true, "text", false, K328);
    }
    private static Match e156C(Session s, Frame f) {
        return s.literal(f, "*", true, false, K329);
    }
    private static Match e156M(Session s, Frame f) {
        return s.literal(f, "*", true, false, K329);
    }
    private static Match e157(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e157M(s, f) : e157C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e157M : TinyExpressionNeutralParser::e157C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5855:5858:body/12/literal", false, true, "text", false, K330);
    }
    private static Match e157C(Session s, Frame f) {
        return s.literal(f, "/", true, false, K331);
    }
    private static Match e157M(Session s, Frame f) {
        return s.literal(f, "/", true, false, K331);
    }
    private static Match e158(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e158M(s, f) : e158C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e158M : TinyExpressionNeutralParser::e158C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5971:6063:body/seq", false, false, "node", true, K4);
    }
    private static Match e158C(Session s, Frame f) {
        return s.sequence(f, K332, K204);
    }
    private static Match e158M(Session s, Frame f) {
        return s.sequence(f, K332, K204);
    }
    private static Match e159(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e159M(s, f) : e159C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e159M : TinyExpressionNeutralParser::e159C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5971:5973:body/0/tokenRef", false, true, "text", false, K333);
    }
    private static Match e159C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K334,K335);
    }
    private static Match e159M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K334,K335);
    }
    private static Match e160(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e160M(s, f) : e160C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e160M : TinyExpressionNeutralParser::e160C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5974:5977:body/1/literal", false, true, "text", false, K209);
    }
    private static Match e160C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e160M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e161(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e161M(s, f) : e161C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e161M : TinyExpressionNeutralParser::e161C, K336, K337, K80, K81, K81, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5978:6002:body/2/group", false, false, "node", false, K338);
    }
    private static Match e161C(Session s, Frame f) {
        return e162(s, f);
    }
    private static Match e161M(Session s, Frame f) {
        return e162(s, f);
    }
    private static Match e162(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e162M(s, f) : e162C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e162M : TinyExpressionNeutralParser::e162C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5980:6000:body/2/0/choice", false, false, "node", false, K70);
    }
    private static Match e162C(Session s, Frame f) {
        return s.choice(f,K339,false,null,false);
    }
    private static Match e162M(Session s, Frame f) {
        return s.choice(f,K339,false,null,false);
    }
    private static Match e163(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e163M(s, f) : e163C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e163M : TinyExpressionNeutralParser::e163C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5980:5987:body/2/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e163C(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e163M(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e164(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e164M(s, f) : e164C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e164M : TinyExpressionNeutralParser::e164C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5990:6000:body/2/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e164C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e164M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e165(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e165M(s, f) : e165C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e165M : TinyExpressionNeutralParser::e165C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6015:6059:body/3/repeat", true, false, "node", true, K214);
    }
    private static Match e165C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e166, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e165M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e166, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e166(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e166M(s, f) : e166C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e166M : TinyExpressionNeutralParser::e166C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6017:6045:body/3/0/seq", false, false, "node", false, K214);
    }
    private static Match e166C(Session s, Frame f) {
        return s.sequence(f, K340, K129);
    }
    private static Match e166M(Session s, Frame f) {
        return s.sequence(f, K340, K129);
    }
    private static Match e167(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e167M(s, f) : e167C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e167M : TinyExpressionNeutralParser::e167C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6017:6020:body/3/0/0/literal", false, true, "text", false, K214);
    }
    private static Match e167C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e167M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e168(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e168M(s, f) : e168C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e168M : TinyExpressionNeutralParser::e168C, K341, K337, K80, K81, K81, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6021:6045:body/3/0/1/group", false, false, "node", false, K338);
    }
    private static Match e168C(Session s, Frame f) {
        return e169(s, f);
    }
    private static Match e168M(Session s, Frame f) {
        return e169(s, f);
    }
    private static Match e169(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e169M(s, f) : e169C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e169M : TinyExpressionNeutralParser::e169C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6023:6043:body/3/0/1/0/choice", false, false, "node", false, K70);
    }
    private static Match e169C(Session s, Frame f) {
        return s.choice(f,K342,false,null,false);
    }
    private static Match e169M(Session s, Frame f) {
        return s.choice(f,K342,false,null,false);
    }
    private static Match e170(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e170M(s, f) : e170C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e170M : TinyExpressionNeutralParser::e170C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6023:6030:body/3/0/1/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e170C(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e170M(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e171(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e171M(s, f) : e171C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e171M : TinyExpressionNeutralParser::e171C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6033:6043:body/3/0/1/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e171C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e171M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e172(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e172M(s, f) : e172C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e172M : TinyExpressionNeutralParser::e172C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6060:6063:body/4/literal", false, true, "text", false, K218);
    }
    private static Match e172C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e172M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e173(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e173M(s, f) : e173C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e173M : TinyExpressionNeutralParser::e173C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Operand", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6081:6098:body/choice", false, false, "node", false, K4);
    }
    private static Match e173C(Session s, Frame f) {
        return s.choice(f,K343,false,null,false);
    }
    private static Match e173M(Session s, Frame f) {
        return s.choice(f,K343,false,null,false);
    }
    private static Match e174(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e174M(s, f) : e174C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e174M : TinyExpressionNeutralParser::e174C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Operand", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6081:6088:body/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e174C(Session s, Frame f) {
        return parsePostfix_18(s, f);
    }
    private static Match e174M(Session s, Frame f) {
        return parsePostfix_18(s, f);
    }
    private static Match e175(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e175M(s, f) : e175C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e175M : TinyExpressionNeutralParser::e175C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Operand", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6091:6098:body/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e175C(Session s, Frame f) {
        return parsePrimary_23(s, f);
    }
    private static Match e175M(Session s, Frame f) {
        return parsePrimary_23(s, f);
    }
    private static Match e176(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e176M(s, f) : e176C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e176M : TinyExpressionNeutralParser::e176C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Postfix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6174:6225:body/seq", false, false, "node", true, K4);
    }
    private static Match e176C(Session s, Frame f) {
        return s.sequence(f, K344, K109);
    }
    private static Match e176M(Session s, Frame f) {
        return s.sequence(f, K344, K109);
    }
    private static Match e177(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e177M(s, f) : e177C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e177M : TinyExpressionNeutralParser::e177C, K345, K346, K80, K81, K81, "TinyExpressionNeutral::Postfix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6174:6181:body/0/ruleRef", false, false, "node", false, K82);
    }
    private static Match e177C(Session s, Frame f) {
        return parsePrimary_23(s, f);
    }
    private static Match e177M(Session s, Frame f) {
        return parsePrimary_23(s, f);
    }
    private static Match e178(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e178M(s, f) : e178C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e178M : TinyExpressionNeutralParser::e178C, K347, K348, K80, K81, K81, "TinyExpressionNeutral::Postfix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6188:6194:body/1/ruleRef", false, false, "node", false, K82);
    }
    private static Match e178C(Session s, Frame f) {
        return parseSuffix_19(s, f);
    }
    private static Match e178M(Session s, Frame f) {
        return parseSuffix_19(s, f);
    }
    private static Match e179(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e179M(s, f) : e179C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e179M : TinyExpressionNeutralParser::e179C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Postfix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6205:6225:body/2/repeat", true, false, "node", true, K77);
    }
    private static Match e179C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e180, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e179M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e180, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e180(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e180M(s, f) : e180C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e180M : TinyExpressionNeutralParser::e180C, K349, K348, K80, K81, K81, "TinyExpressionNeutral::Postfix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6207:6213:body/2/0/ruleRef", false, false, "node", false, K82);
    }
    private static Match e180C(Session s, Frame f) {
        return parseSuffix_19(s, f);
    }
    private static Match e180M(Session s, Frame f) {
        return parseSuffix_19(s, f);
    }
    private static Match e181(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e181M(s, f) : e181C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e181M : TinyExpressionNeutralParser::e181C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Suffix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6242:6268:body/choice", false, false, "node", false, K4);
    }
    private static Match e181C(Session s, Frame f) {
        return s.choice(f,K355,false,null,false,K354);
    }
    private static Match e181M(Session s, Frame f) {
        return s.choice(f,K355,false,null,false,K354);
    }
    private static Match e182(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e182M(s, f) : e182C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e182M : TinyExpressionNeutralParser::e182C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Suffix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6242:6247:body/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e182C(Session s, Frame f) {
        return parseSlice_21(s, f);
    }
    private static Match e182M(Session s, Frame f) {
        return parseSlice_21(s, f);
    }
    private static Match e183(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e183M(s, f) : e183C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e183M : TinyExpressionNeutralParser::e183C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Suffix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6250:6260:body/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e183C(Session s, Frame f) {
        return parseMemberCall_22(s, f);
    }
    private static Match e183M(Session s, Frame f) {
        return parseMemberCall_22(s, f);
    }
    private static Match e184(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e184M(s, f) : e184C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e184M : TinyExpressionNeutralParser::e184C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Suffix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6263:6268:body/2/ruleRef", false, false, "node", false, K4);
    }
    private static Match e184C(Session s, Frame f) {
        return parseField_20(s, f);
    }
    private static Match e184M(Session s, Frame f) {
        return parseField_20(s, f);
    }
    private static Match e185(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e185M(s, f) : e185C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e185M : TinyExpressionNeutralParser::e185C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Field", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6339:6344:body/seq", false, false, "text", false, K4);
    }
    private static Match e185C(Session s, Frame f) {
        return s.sequence(f, K356, K98);
    }
    private static Match e185M(Session s, Frame f) {
        return s.sequence(f, K356, K98);
    }
    private static Match e186(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e186M(s, f) : e186C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e186M : TinyExpressionNeutralParser::e186C, K357, K160, K80, K81, K81, "TinyExpressionNeutral::Field", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6339:6344:body/0/tokenRef", false, true, "text", false, K358);
    }
    private static Match e186C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K359,K360);
    }
    private static Match e186M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K359,K360);
    }
    private static Match e187(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e187M(s, f) : e187C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e187M : TinyExpressionNeutralParser::e187C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6411:6489:body/seq", false, false, "node", true, K4);
    }
    private static Match e187C(Session s, Frame f) {
        return s.sequence(f, K361, K121);
    }
    private static Match e187M(Session s, Frame f) {
        return s.sequence(f, K361, K121);
    }
    private static Match e188(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e188M(s, f) : e188C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e188M : TinyExpressionNeutralParser::e188C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6411:6414:body/0/literal", false, true, "text", false, K362);
    }
    private static Match e188C(Session s, Frame f) {
        return s.literal(f, "[", true, false, K363);
    }
    private static Match e188M(Session s, Frame f) {
        return s.literal(f, "[", true, false, K363);
    }
    private static Match e189(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e189M(s, f) : e189C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e189M : TinyExpressionNeutralParser::e189C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6415:6436:body/1/optional", true, false, "node", false, K153);
    }
    private static Match e189C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e190);
    }
    private static Match e189M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e190);
    }
    private static Match e190(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e190M(s, f) : e190C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e190M : TinyExpressionNeutralParser::e190C, K364, K365, K80, K81, K81, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6417:6427:body/1/0/ruleRef", false, false, "node", false, K82);
    }
    private static Match e190C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e190M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e191(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e191M(s, f) : e191C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e191M : TinyExpressionNeutralParser::e191C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6437:6440:body/2/literal", false, true, "text", false, K366);
    }
    private static Match e191C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K367);
    }
    private static Match e191M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K367);
    }
    private static Match e192(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e192M(s, f) : e192C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e192M : TinyExpressionNeutralParser::e192C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6441:6460:body/3/optional", true, false, "node", false, K153);
    }
    private static Match e192C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e193);
    }
    private static Match e192M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e193);
    }
    private static Match e193(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e193M(s, f) : e193C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e193M : TinyExpressionNeutralParser::e193C, K368, K369, K80, K81, K81, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6443:6453:body/3/0/ruleRef", false, false, "node", false, K82);
    }
    private static Match e193C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e193M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e194(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e194M(s, f) : e194C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e194M : TinyExpressionNeutralParser::e194C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6461:6485:body/4/optional", true, false, "node", false, K366);
    }
    private static Match e194C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e195);
    }
    private static Match e194M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e195);
    }
    private static Match e195(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e195M(s, f) : e195C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e195M : TinyExpressionNeutralParser::e195C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6463:6477:body/4/0/seq", false, false, "node", false, K366);
    }
    private static Match e195C(Session s, Frame f) {
        return s.sequence(f, K370, K129);
    }
    private static Match e195M(Session s, Frame f) {
        return s.sequence(f, K370, K129);
    }
    private static Match e196(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e196M(s, f) : e196C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e196M : TinyExpressionNeutralParser::e196C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6463:6466:body/4/0/0/literal", false, true, "text", false, K366);
    }
    private static Match e196C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K367);
    }
    private static Match e196M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K367);
    }
    private static Match e197(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e197M(s, f) : e197C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e197M : TinyExpressionNeutralParser::e197C, K371, K372, K80, K81, K81, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6467:6477:body/4/0/1/ruleRef", false, false, "node", false, K82);
    }
    private static Match e197C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e197M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e198(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e198M(s, f) : e198C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e198M : TinyExpressionNeutralParser::e198C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6486:6489:body/5/literal", false, true, "text", false, K373);
    }
    private static Match e198C(Session s, Frame f) {
        return s.literal(f, "]", true, false, K374);
    }
    private static Match e198M(Session s, Frame f) {
        return s.literal(f, "]", true, false, K374);
    }
    private static Match e199(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e199M(s, f) : e199C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e199M : TinyExpressionNeutralParser::e199C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6554:6648:body/seq", false, false, "node", true, K4);
    }
    private static Match e199C(Session s, Frame f) {
        return s.sequence(f, K377, K376);
    }
    private static Match e199M(Session s, Frame f) {
        return s.sequence(f, K377, K376);
    }
    private static Match e200(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e200M(s, f) : e200C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e200M : TinyExpressionNeutralParser::e200C, K378, K160, K80, K81, K81, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6554:6560:body/0/tokenRef", false, true, "text", false, K379);
    }
    private static Match e200C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K380,K381);
    }
    private static Match e200M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K380,K381);
    }
    private static Match e201(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e201M(s, f) : e201C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e201M : TinyExpressionNeutralParser::e201C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6567:6570:body/1/literal", false, true, "text", false, K209);
    }
    private static Match e201C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e201M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e202(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e202M(s, f) : e202C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e202M : TinyExpressionNeutralParser::e202C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6571:6644:body/2/optional", true, false, "node", true, K153);
    }
    private static Match e202C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e203);
    }
    private static Match e202M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e203);
    }
    private static Match e203(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e203M(s, f) : e203C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e203M : TinyExpressionNeutralParser::e203C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6573:6642:body/2/0/seq", false, false, "node", true, K4);
    }
    private static Match e203C(Session s, Frame f) {
        return s.sequence(f, K382, K129);
    }
    private static Match e203M(Session s, Frame f) {
        return s.sequence(f, K382, K129);
    }
    private static Match e204(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e204M(s, f) : e204C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e204M : TinyExpressionNeutralParser::e204C, K383, K384, K80, K81, K81, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6573:6597:body/2/0/0/group", false, false, "node", false, K338);
    }
    private static Match e204C(Session s, Frame f) {
        return e205(s, f);
    }
    private static Match e204M(Session s, Frame f) {
        return e205(s, f);
    }
    private static Match e205(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e205M(s, f) : e205C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e205M : TinyExpressionNeutralParser::e205C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6575:6595:body/2/0/0/0/choice", false, false, "node", false, K70);
    }
    private static Match e205C(Session s, Frame f) {
        return s.choice(f,K385,false,null,false);
    }
    private static Match e205M(Session s, Frame f) {
        return s.choice(f,K385,false,null,false);
    }
    private static Match e206(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e206M(s, f) : e206C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e206M : TinyExpressionNeutralParser::e206C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6575:6582:body/2/0/0/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e206C(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e206M(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e207(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e207M(s, f) : e207C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e207M : TinyExpressionNeutralParser::e207C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6585:6595:body/2/0/0/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e207C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e207M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e208(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e208M(s, f) : e208C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e208M : TinyExpressionNeutralParser::e208C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6604:6642:body/2/0/1/repeat", true, false, "node", true, K214);
    }
    private static Match e208C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e209, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e208M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e209, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e209(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e209M(s, f) : e209C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e209M : TinyExpressionNeutralParser::e209C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6606:6634:body/2/0/1/0/seq", false, false, "node", false, K214);
    }
    private static Match e209C(Session s, Frame f) {
        return s.sequence(f, K386, K129);
    }
    private static Match e209M(Session s, Frame f) {
        return s.sequence(f, K386, K129);
    }
    private static Match e210(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e210M(s, f) : e210C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e210M : TinyExpressionNeutralParser::e210C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6606:6609:body/2/0/1/0/0/literal", false, true, "text", false, K214);
    }
    private static Match e210C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e210M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e211(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e211M(s, f) : e211C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e211M : TinyExpressionNeutralParser::e211C, K387, K384, K80, K81, K81, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6610:6634:body/2/0/1/0/1/group", false, false, "node", false, K338);
    }
    private static Match e211C(Session s, Frame f) {
        return e212(s, f);
    }
    private static Match e211M(Session s, Frame f) {
        return e212(s, f);
    }
    private static Match e212(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e212M(s, f) : e212C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e212M : TinyExpressionNeutralParser::e212C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6612:6632:body/2/0/1/0/1/0/choice", false, false, "node", false, K70);
    }
    private static Match e212C(Session s, Frame f) {
        return s.choice(f,K388,false,null,false);
    }
    private static Match e212M(Session s, Frame f) {
        return s.choice(f,K388,false,null,false);
    }
    private static Match e213(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e213M(s, f) : e213C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e213M : TinyExpressionNeutralParser::e213C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6612:6619:body/2/0/1/0/1/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e213C(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e213M(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e214(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e214M(s, f) : e214C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e214M : TinyExpressionNeutralParser::e214C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6622:6632:body/2/0/1/0/1/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e214C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e214M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e215(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e215M(s, f) : e215C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e215M : TinyExpressionNeutralParser::e215C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6645:6648:body/3/literal", false, true, "text", false, K218);
    }
    private static Match e215C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e215M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e216(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e216M(s, f) : e216C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e216M : TinyExpressionNeutralParser::e216C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6672:6801:body/choice", false, false, "node", false, K4);
    }
    private static Match e216C(Session s, Frame f) {
        return s.choice(f,K390,false,null,false,K389);
    }
    private static Match e216M(Session s, Frame f) {
        return s.choice(f,K390,false,null,false,K389);
    }
    private static Match e217(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e217M(s, f) : e217C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e217M : TinyExpressionNeutralParser::e217C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6672:6674:body/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e217C(Session s, Frame f) {
        return parseIf_29(s, f);
    }
    private static Match e217M(Session s, Frame f) {
        return parseIf_29(s, f);
    }
    private static Match e218(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e218M(s, f) : e218C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e218M : TinyExpressionNeutralParser::e218C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6681:6686:body/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e218C(Session s, Frame f) {
        return parseMatch_30(s, f);
    }
    private static Match e218M(Session s, Frame f) {
        return parseMatch_30(s, f);
    }
    private static Match e219(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e219M(s, f) : e219C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e219M : TinyExpressionNeutralParser::e219C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6693:6701:body/2/ruleRef", false, false, "node", false, K4);
    }
    private static Match e219C(Session s, Frame f) {
        return parseExternal_35(s, f);
    }
    private static Match e219M(Session s, Frame f) {
        return parseExternal_35(s, f);
    }
    private static Match e220(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e220M(s, f) : e220C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e220M : TinyExpressionNeutralParser::e220C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6708:6712:body/3/ruleRef", false, false, "node", false, K4);
    }
    private static Match e220C(Session s, Frame f) {
        return parseCall_37(s, f);
    }
    private static Match e220M(Session s, Frame f) {
        return parseCall_37(s, f);
    }
    private static Match e221(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e221M(s, f) : e221C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e221M : TinyExpressionNeutralParser::e221C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6719:6726:body/4/ruleRef", false, false, "node", false, K4);
    }
    private static Match e221C(Session s, Frame f) {
        return parseNumeral_24(s, f);
    }
    private static Match e221M(Session s, Frame f) {
        return parseNumeral_24(s, f);
    }
    private static Match e222(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e222M(s, f) : e222C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e222M : TinyExpressionNeutralParser::e222C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6733:6737:body/5/ruleRef", false, false, "node", false, K4);
    }
    private static Match e222C(Session s, Frame f) {
        return parseText_25(s, f);
    }
    private static Match e222M(Session s, Frame f) {
        return parseText_25(s, f);
    }
    private static Match e223(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e223M(s, f) : e223C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e223M : TinyExpressionNeutralParser::e223C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6744:6752:body/6/ruleRef", false, false, "node", false, K4);
    }
    private static Match e223C(Session s, Frame f) {
        return parseVariable_26(s, f);
    }
    private static Match e223M(Session s, Frame f) {
        return parseVariable_26(s, f);
    }
    private static Match e224(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e224M(s, f) : e224C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e224M : TinyExpressionNeutralParser::e224C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6759:6763:body/7/ruleRef", false, false, "node", false, K4);
    }
    private static Match e224C(Session s, Frame f) {
        return parseCast_27(s, f);
    }
    private static Match e224M(Session s, Frame f) {
        return parseCast_27(s, f);
    }
    private static Match e225(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e225M(s, f) : e225C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e225M : TinyExpressionNeutralParser::e225C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6770:6775:body/8/ruleRef", false, false, "node", false, K4);
    }
    private static Match e225C(Session s, Frame f) {
        return parseParen_28(s, f);
    }
    private static Match e225M(Session s, Frame f) {
        return parseParen_28(s, f);
    }
    private static Match e226(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e226M(s, f) : e226C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e226M : TinyExpressionNeutralParser::e226C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6782:6790:body/9/ruleRef", false, false, "node", false, K4);
    }
    private static Match e226C(Session s, Frame f) {
        return parseFunction_33(s, f);
    }
    private static Match e226M(Session s, Frame f) {
        return parseFunction_33(s, f);
    }
    private static Match e227(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e227M(s, f) : e227C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e227M : TinyExpressionNeutralParser::e227C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6797:6801:body/10/ruleRef", false, false, "node", false, K4);
    }
    private static Match e227C(Session s, Frame f) {
        return parseName_34(s, f);
    }
    private static Match e227M(Session s, Frame f) {
        return parseName_34(s, f);
    }
    private static Match e228(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e228M(s, f) : e228C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e228M : TinyExpressionNeutralParser::e228C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Numeral", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6854:6860:body/seq", false, false, "text", false, K4);
    }
    private static Match e228C(Session s, Frame f) {
        return s.sequence(f, K391, K98);
    }
    private static Match e228M(Session s, Frame f) {
        return s.sequence(f, K391, K98);
    }
    private static Match e229(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e229M(s, f) : e229C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e229M : TinyExpressionNeutralParser::e229C, K392, K393, K80, K81, K81, "TinyExpressionNeutral::Numeral", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6854:6860:body/0/tokenRef", false, true, "text", false, K394);
    }
    private static Match e229C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K395,K396);
    }
    private static Match e229M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K395,K396);
    }
    private static Match e230(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e230M(s, f) : e230C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e230M : TinyExpressionNeutralParser::e230C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Text", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6913:6919:body/seq", false, false, "text", false, K4);
    }
    private static Match e230C(Session s, Frame f) {
        return s.sequence(f, K397, K98);
    }
    private static Match e230M(Session s, Frame f) {
        return s.sequence(f, K397, K98);
    }
    private static Match e231(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e231M(s, f) : e231C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e231M : TinyExpressionNeutralParser::e231C, K398, K393, K80, K81, K81, "TinyExpressionNeutral::Text", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6913:6919:body/0/tokenRef", false, true, "text", false, K399);
    }
    private static Match e231C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K194,K195);
    }
    private static Match e231M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K194,K195);
    }
    private static Match e232(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e232M(s, f) : e232C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e232M : TinyExpressionNeutralParser::e232C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Variable", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6986:7024:body/seq", false, false, "node", false, K4);
    }
    private static Match e232C(Session s, Frame f) {
        return s.sequence(f, K400, K109);
    }
    private static Match e232M(Session s, Frame f) {
        return s.sequence(f, K400, K109);
    }
    private static Match e233(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e233M(s, f) : e233C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e233M : TinyExpressionNeutralParser::e233C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Variable", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6986:6989:body/0/literal", false, true, "text", false, K28);
    }
    private static Match e233C(Session s, Frame f) {
        return s.literal(f, "$", true, false, K176);
    }
    private static Match e233M(Session s, Frame f) {
        return s.literal(f, "$", true, false, K176);
    }
    private static Match e234(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e234M(s, f) : e234C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e234M : TinyExpressionNeutralParser::e234C, K401, K160, K80, K81, K81, "TinyExpressionNeutral::Variable", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6990:7000:body/1/tokenRef", false, true, "text", false, K134);
    }
    private static Match e234C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e234M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e235(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e235M(s, f) : e235C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e235M : TinyExpressionNeutralParser::e235C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Variable", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7007:7024:body/2/optional", true, false, "node", false, K153);
    }
    private static Match e235C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e236);
    }
    private static Match e235M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e236);
    }
    private static Match e236(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e236M(s, f) : e236C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e236M : TinyExpressionNeutralParser::e236C, K402, K179, K80, K81, K81, "TinyExpressionNeutral::Variable", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7009:7016:body/2/0/ruleRef", false, false, "node", false, K82);
    }
    private static Match e236C(Session s, Frame f) {
        return parseTypeRef_4(s, f);
    }
    private static Match e236M(Session s, Frame f) {
        return parseTypeRef_4(s, f);
    }
    private static Match e237(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e237M(s, f) : e237C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e237M : TinyExpressionNeutralParser::e237C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7071:7117:body/seq", false, false, "text", false, K4);
    }
    private static Match e237C(Session s, Frame f) {
        return s.sequence(f, K403, K204);
    }
    private static Match e237M(Session s, Frame f) {
        return s.sequence(f, K403, K204);
    }
    private static Match e238(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e238M(s, f) : e238C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e238M : TinyExpressionNeutralParser::e238C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7071:7074:body/0/literal", false, true, "text", false, K209);
    }
    private static Match e238C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e238M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e239(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e239M(s, f) : e239C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e239M : TinyExpressionNeutralParser::e239C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7075:7098:body/1/group", false, false, "text", true, K404);
    }
    private static Match e239C(Session s, Frame f) {
        if (s.ll1 && !f.invert && f.c == f.m) { Match r = s.recognizeLl1(LL1, 52, f); if (r != null) return r; }
        return e240(s, f);
    }
    private static Match e239M(Session s, Frame f) {
        return e240(s, f);
    }
    private static Match e240(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e240M(s, f) : e240C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e240M : TinyExpressionNeutralParser::e240C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7077:7096:body/1/0/choice", false, false, "text", false, K404);
    }
    private static Match e240C(Session s, Frame f) {
        return s.choice(f,K405,false,null,false);
    }
    private static Match e240M(Session s, Frame f) {
        return s.choice(f,K405,false,null,false);
    }
    private static Match e241(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e241M(s, f) : e241C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e241M : TinyExpressionNeutralParser::e241C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7077:7085:body/1/0/0/literal", false, true, "text", false, K406);
    }
    private static Match e241C(Session s, Frame f) {
        return s.literal(f, "string", true, false, K407);
    }
    private static Match e241M(Session s, Frame f) {
        return s.literal(f, "string", true, false, K407);
    }
    private static Match e242(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e242M(s, f) : e242C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e242M : TinyExpressionNeutralParser::e242C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7088:7096:body/1/0/1/literal", false, true, "text", false, K408);
    }
    private static Match e242C(Session s, Frame f) {
        return s.literal(f, "String", true, false, K409);
    }
    private static Match e242M(Session s, Frame f) {
        return s.literal(f, "String", true, false, K409);
    }
    private static Match e243(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e243M(s, f) : e243C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e243M : TinyExpressionNeutralParser::e243C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7099:7102:body/2/literal", false, true, "text", false, K218);
    }
    private static Match e243C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e243M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e244(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e244M(s, f) : e244C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e244M : TinyExpressionNeutralParser::e244C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7103:7106:body/3/literal", false, true, "text", false, K28);
    }
    private static Match e244C(Session s, Frame f) {
        return s.literal(f, "$", true, false, K176);
    }
    private static Match e244M(Session s, Frame f) {
        return s.literal(f, "$", true, false, K176);
    }
    private static Match e245(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e245M(s, f) : e245C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e245M : TinyExpressionNeutralParser::e245C, K410, K160, K80, K81, K81, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7107:7117:body/4/tokenRef", false, true, "text", false, K134);
    }
    private static Match e245C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e245M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e246(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e246M(s, f) : e246C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e246M : TinyExpressionNeutralParser::e246C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7240:7319:body/seq", false, false, "node", true, K4);
    }
    private static Match e246C(Session s, Frame f) {
        return s.sequence(f, K411, K376);
    }
    private static Match e246M(Session s, Frame f) {
        return s.sequence(f, K411, K376);
    }
    private static Match e247(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e247M(s, f) : e247C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e247M : TinyExpressionNeutralParser::e247C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7240:7243:body/0/literal", false, true, "text", false, K209);
    }
    private static Match e247C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e247M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e248(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e248M(s, f) : e248C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e248M : TinyExpressionNeutralParser::e248C, K412, K186, K80, K81, K81, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7244:7254:body/1/ruleRef", false, false, "node", false, K82);
    }
    private static Match e248C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e248M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e249(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e249M(s, f) : e249C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e249M : TinyExpressionNeutralParser::e249C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7262:7315:body/2/optional", true, false, "node", true, K70);
    }
    private static Match e249C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e250);
    }
    private static Match e249M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e250);
    }
    private static Match e250(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e250M(s, f) : e250C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e250M : TinyExpressionNeutralParser::e250C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7264:7303:body/2/0/seq", false, false, "node", true, K70);
    }
    private static Match e250C(Session s, Frame f) {
        return s.sequence(f, K413, K376);
    }
    private static Match e250M(Session s, Frame f) {
        return s.sequence(f, K413, K376);
    }
    private static Match e251(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e251M(s, f) : e251C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e251M : TinyExpressionNeutralParser::e251C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7264:7267:body/2/0/0/literal", false, true, "text", false, K414);
    }
    private static Match e251C(Session s, Frame f) {
        return s.literal(f, "?", true, false, K415);
    }
    private static Match e251M(Session s, Frame f) {
        return s.literal(f, "?", true, false, K415);
    }
    private static Match e252(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e252M(s, f) : e252C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e252M : TinyExpressionNeutralParser::e252C, K416, K417, K80, K81, K81, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7268:7278:body/2/0/1/ruleRef", false, false, "node", false, K82);
    }
    private static Match e252C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e252M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e253(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e253M(s, f) : e253C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e253M : TinyExpressionNeutralParser::e253C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7289:7292:body/2/0/2/literal", false, true, "text", false, K366);
    }
    private static Match e253C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K367);
    }
    private static Match e253M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K367);
    }
    private static Match e254(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e254M(s, f) : e254C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e254M : TinyExpressionNeutralParser::e254C, K418, K419, K80, K81, K81, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7293:7303:body/2/0/3/ruleRef", false, false, "node", false, K82);
    }
    private static Match e254C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e254M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e255(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e255M(s, f) : e255C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e255M : TinyExpressionNeutralParser::e255C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7316:7319:body/3/literal", false, true, "text", false, K218);
    }
    private static Match e255C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e255M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e256(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e256M(s, f) : e256C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e256M : TinyExpressionNeutralParser::e256C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7387:7486:body/seq", false, false, "node", true, K4);
    }
    private static Match e256C(Session s, Frame f) {
        return s.sequence(f, K422, K421);
    }
    private static Match e256M(Session s, Frame f) {
        return s.sequence(f, K422, K421);
    }
    private static Match e257(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e257M(s, f) : e257C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e257M : TinyExpressionNeutralParser::e257C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7387:7391:body/0/literal", false, true, "text", false, K197);
    }
    private static Match e257C(Session s, Frame f) {
        return s.literal(f, "if", true, false, K198);
    }
    private static Match e257M(Session s, Frame f) {
        return s.literal(f, "if", true, false, K198);
    }
    private static Match e258(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e258M(s, f) : e258C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e258M : TinyExpressionNeutralParser::e258C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7392:7395:body/1/literal", false, true, "text", false, K209);
    }
    private static Match e258C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e258M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e259(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e259M(s, f) : e259C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e259M : TinyExpressionNeutralParser::e259C, K423, K424, K80, K81, K81, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7396:7406:body/2/ruleRef", false, false, "node", false, K82);
    }
    private static Match e259C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e259M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e260(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e260M(s, f) : e260C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e260M : TinyExpressionNeutralParser::e260C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7418:7421:body/3/literal", false, true, "text", false, K218);
    }
    private static Match e260C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e260M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e261(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e261M(s, f) : e261C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e261M : TinyExpressionNeutralParser::e261C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7422:7425:body/4/literal", false, true, "text", false, K238);
    }
    private static Match e261C(Session s, Frame f) {
        return s.literal(f, "{", true, false, K239);
    }
    private static Match e261M(Session s, Frame f) {
        return s.literal(f, "{", true, false, K239);
    }
    private static Match e262(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e262M(s, f) : e262C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e262M : TinyExpressionNeutralParser::e262C, K425, K417, K80, K81, K81, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7426:7436:body/5/ruleRef", false, false, "node", false, K82);
    }
    private static Match e262C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e262M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e263(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e263M(s, f) : e263C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e263M : TinyExpressionNeutralParser::e263C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7447:7450:body/6/literal", false, true, "text", false, K241);
    }
    private static Match e263C(Session s, Frame f) {
        return s.literal(f, "}", true, false, K242);
    }
    private static Match e263M(Session s, Frame f) {
        return s.literal(f, "}", true, false, K242);
    }
    private static Match e264(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e264M(s, f) : e264C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e264M : TinyExpressionNeutralParser::e264C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7451:7457:body/7/literal", false, true, "text", false, K426);
    }
    private static Match e264C(Session s, Frame f) {
        return s.literal(f, "else", true, false, K427);
    }
    private static Match e264M(Session s, Frame f) {
        return s.literal(f, "else", true, false, K427);
    }
    private static Match e265(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e265M(s, f) : e265C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e265M : TinyExpressionNeutralParser::e265C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7458:7461:body/8/literal", false, true, "text", false, K238);
    }
    private static Match e265C(Session s, Frame f) {
        return s.literal(f, "{", true, false, K239);
    }
    private static Match e265M(Session s, Frame f) {
        return s.literal(f, "{", true, false, K239);
    }
    private static Match e266(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e266M(s, f) : e266C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e266M : TinyExpressionNeutralParser::e266C, K428, K419, K80, K81, K81, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7462:7472:body/9/ruleRef", false, false, "node", false, K82);
    }
    private static Match e266C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e266M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e267(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e267M(s, f) : e267C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e267M : TinyExpressionNeutralParser::e267C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7483:7486:body/10/literal", false, true, "text", false, K241);
    }
    private static Match e267C(Session s, Frame f) {
        return s.literal(f, "}", true, false, K242);
    }
    private static Match e267M(Session s, Frame f) {
        return s.literal(f, "}", true, false, K242);
    }
    private static Match e268(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e268M(s, f) : e268C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e268M : TinyExpressionNeutralParser::e268C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7598:7686:body/seq", false, false, "mixed", true, K4);
    }
    private static Match e268C(Session s, Frame f) {
        return s.sequence(f, K429, K204);
    }
    private static Match e268M(Session s, Frame f) {
        return s.sequence(f, K429, K204);
    }
    private static Match e269(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e269M(s, f) : e269C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e269M : TinyExpressionNeutralParser::e269C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7598:7605:body/0/literal", false, true, "text", false, K430);
    }
    private static Match e269C(Session s, Frame f) {
        return s.literal(f, "match", true, false, K431);
    }
    private static Match e269M(Session s, Frame f) {
        return s.literal(f, "match", true, false, K431);
    }
    private static Match e270(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e270M(s, f) : e270C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e270M : TinyExpressionNeutralParser::e270C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7606:7609:body/1/literal", false, true, "text", false, K238);
    }
    private static Match e270C(Session s, Frame f) {
        return s.literal(f, "{", true, false, K239);
    }
    private static Match e270M(Session s, Frame f) {
        return s.literal(f, "{", true, false, K239);
    }
    private static Match e271(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e271M(s, f) : e271C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e271M : TinyExpressionNeutralParser::e271C, K432, K433, K80, K81, K81, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7610:7614:body/2/ruleRef", false, false, "node", false, K57);
    }
    private static Match e271C(Session s, Frame f) {
        return parseCase_31(s, f);
    }
    private static Match e271M(Session s, Frame f) {
        return parseCase_31(s, f);
    }
    private static Match e272(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e272M(s, f) : e272C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e272M : TinyExpressionNeutralParser::e272C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7622:7641:body/3/repeat", true, false, "node", true, K214);
    }
    private static Match e272C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e273, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e272M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e273, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e273(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e273M(s, f) : e273C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e273M : TinyExpressionNeutralParser::e273C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7624:7632:body/3/0/seq", false, false, "node", false, K214);
    }
    private static Match e273C(Session s, Frame f) {
        return s.sequence(f, K434, K129);
    }
    private static Match e273M(Session s, Frame f) {
        return s.sequence(f, K434, K129);
    }
    private static Match e274(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e274M(s, f) : e274C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e274M : TinyExpressionNeutralParser::e274C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7624:7627:body/3/0/0/literal", false, true, "text", false, K214);
    }
    private static Match e274C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e274M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e275(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e275M(s, f) : e275C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e275M : TinyExpressionNeutralParser::e275C, K435, K433, K80, K81, K81, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7628:7632:body/3/0/1/ruleRef", false, false, "node", false, K57);
    }
    private static Match e275C(Session s, Frame f) {
        return parseCase_31(s, f);
    }
    private static Match e275M(Session s, Frame f) {
        return parseCase_31(s, f);
    }
    private static Match e276(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e276M(s, f) : e276C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e276M : TinyExpressionNeutralParser::e276C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7642:7686:body/4/group", false, false, "mixed", true, K436);
    }
    private static Match e276C(Session s, Frame f) {
        return e277(s, f);
    }
    private static Match e276M(Session s, Frame f) {
        return e277(s, f);
    }
    private static Match e277(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e277M(s, f) : e277C(s, f); s.progress(f); return s.tree ? s.project(r, true) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e277M : TinyExpressionNeutralParser::e277C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7644:7684:body/4/0/choice", false, false, "mixed", false, K436);
    }
    private static Match e277C(Session s, Frame f) {
        return s.choice(f,K442,false,null,false,K441);
    }
    private static Match e277M(Session s, Frame f) {
        return s.choice(f,K442,false,null,false,K441);
    }
    private static Match e278(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e278M(s, f) : e278C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e278M : TinyExpressionNeutralParser::e278C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7644:7672:body/4/0/0/seq", false, false, "node", true, K436);
    }
    private static Match e278C(Session s, Frame f) {
        return s.sequence(f, K443, K109);
    }
    private static Match e278M(Session s, Frame f) {
        return s.sequence(f, K443, K109);
    }
    private static Match e279(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e279M(s, f) : e279C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e279M : TinyExpressionNeutralParser::e279C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7644:7647:body/4/0/0/0/literal", false, true, "text", false, K214);
    }
    private static Match e279C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e279M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e280(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e280M(s, f) : e280C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e280M : TinyExpressionNeutralParser::e280C, K444, K445, K80, K81, K81, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7648:7655:body/4/0/0/1/ruleRef", false, false, "node", false, K59);
    }
    private static Match e280C(Session s, Frame f) {
        return parseDefault_32(s, f);
    }
    private static Match e280M(Session s, Frame f) {
        return parseDefault_32(s, f);
    }
    private static Match e281(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e281M(s, f) : e281C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e281M : TinyExpressionNeutralParser::e281C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7669:7672:body/4/0/0/2/literal", false, true, "text", false, K241);
    }
    private static Match e281C(Session s, Frame f) {
        return s.literal(f, "}", true, false, K242);
    }
    private static Match e281M(Session s, Frame f) {
        return s.literal(f, "}", true, false, K242);
    }
    private static Match e282(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e282M(s, f) : e282C(s, f); s.progress(f); return s.tree ? s.textAlternative(r) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e282M : TinyExpressionNeutralParser::e282C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7675:7684:body/4/0/1/tokenRef", false, true, "textAlternative", false, K446);
    }
    private static Match e282C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K447,K448);
    }
    private static Match e282M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K447,K448);
    }
    private static Match e283(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e283M(s, f) : e283C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e283M : TinyExpressionNeutralParser::e283C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Case", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7757:7794:body/seq", false, false, "node", true, K4);
    }
    private static Match e283C(Session s, Frame f) {
        return s.sequence(f, K449, K109);
    }
    private static Match e283M(Session s, Frame f) {
        return s.sequence(f, K449, K109);
    }
    private static Match e284(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e284M(s, f) : e284C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e284M : TinyExpressionNeutralParser::e284C, K450, K424, K80, K81, K81, "TinyExpressionNeutral::Case", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7757:7767:body/0/ruleRef", false, false, "node", false, K82);
    }
    private static Match e284C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e284M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e285(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e285M(s, f) : e285C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e285M : TinyExpressionNeutralParser::e285C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Case", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7779:7783:body/1/literal", false, true, "text", false, K57);
    }
    private static Match e285C(Session s, Frame f) {
        return s.literal(f, "->", true, false, K451);
    }
    private static Match e285M(Session s, Frame f) {
        return s.literal(f, "->", true, false, K451);
    }
    private static Match e286(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e286M(s, f) : e286C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e286M : TinyExpressionNeutralParser::e286C, K452, K186, K80, K81, K81, "TinyExpressionNeutral::Case", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7784:7794:body/2/ruleRef", false, false, "node", false, K82);
    }
    private static Match e286C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e286M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e287(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e287M(s, f) : e287C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e287M : TinyExpressionNeutralParser::e287C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Default", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7854:7879:body/seq", false, false, "node", false, K4);
    }
    private static Match e287C(Session s, Frame f) {
        return s.sequence(f, K453, K109);
    }
    private static Match e287M(Session s, Frame f) {
        return s.sequence(f, K453, K109);
    }
    private static Match e288(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e288M(s, f) : e288C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e288M : TinyExpressionNeutralParser::e288C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Default", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7854:7863:body/0/literal", false, true, "text", false, K454);
    }
    private static Match e288C(Session s, Frame f) {
        return s.literal(f, "default", true, false, K455);
    }
    private static Match e288M(Session s, Frame f) {
        return s.literal(f, "default", true, false, K455);
    }
    private static Match e289(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e289M(s, f) : e289C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e289M : TinyExpressionNeutralParser::e289C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Default", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7864:7868:body/1/literal", false, true, "text", false, K57);
    }
    private static Match e289C(Session s, Frame f) {
        return s.literal(f, "->", true, false, K451);
    }
    private static Match e289M(Session s, Frame f) {
        return s.literal(f, "->", true, false, K451);
    }
    private static Match e290(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e290M(s, f) : e290C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e290M : TinyExpressionNeutralParser::e290C, K456, K186, K80, K81, K81, "TinyExpressionNeutral::Default", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7869:7879:body/2/ruleRef", false, false, "node", false, K82);
    }
    private static Match e290C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e290M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e291(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e291M(s, f) : e291C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e291M : TinyExpressionNeutralParser::e291C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7988:8085:body/seq", false, false, "node", true, K4);
    }
    private static Match e291C(Session s, Frame f) {
        return s.sequence(f, K457, K376);
    }
    private static Match e291M(Session s, Frame f) {
        return s.sequence(f, K457, K376);
    }
    private static Match e292(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e292M(s, f) : e292C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e292M : TinyExpressionNeutralParser::e292C, K458, K160, K80, K81, K81, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7988:7997:body/0/tokenRef", false, true, "text", false, K459);
    }
    private static Match e292C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K460,K461);
    }
    private static Match e292M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K460,K461);
    }
    private static Match e293(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e293M(s, f) : e293C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e293M : TinyExpressionNeutralParser::e293C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8004:8007:body/1/literal", false, true, "text", false, K209);
    }
    private static Match e293C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e293M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e294(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e294M(s, f) : e294C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e294M : TinyExpressionNeutralParser::e294C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8008:8081:body/2/optional", true, false, "node", true, K153);
    }
    private static Match e294C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e295);
    }
    private static Match e294M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e295);
    }
    private static Match e295(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e295M(s, f) : e295C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e295M : TinyExpressionNeutralParser::e295C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8010:8079:body/2/0/seq", false, false, "node", true, K4);
    }
    private static Match e295C(Session s, Frame f) {
        return s.sequence(f, K462, K129);
    }
    private static Match e295M(Session s, Frame f) {
        return s.sequence(f, K462, K129);
    }
    private static Match e296(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e296M(s, f) : e296C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e296M : TinyExpressionNeutralParser::e296C, K463, K384, K80, K81, K81, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8010:8034:body/2/0/0/group", false, false, "node", false, K338);
    }
    private static Match e296C(Session s, Frame f) {
        return e297(s, f);
    }
    private static Match e296M(Session s, Frame f) {
        return e297(s, f);
    }
    private static Match e297(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e297M(s, f) : e297C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e297M : TinyExpressionNeutralParser::e297C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8012:8032:body/2/0/0/0/choice", false, false, "node", false, K70);
    }
    private static Match e297C(Session s, Frame f) {
        return s.choice(f,K464,false,null,false);
    }
    private static Match e297M(Session s, Frame f) {
        return s.choice(f,K464,false,null,false);
    }
    private static Match e298(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e298M(s, f) : e298C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e298M : TinyExpressionNeutralParser::e298C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8012:8019:body/2/0/0/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e298C(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e298M(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e299(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e299M(s, f) : e299C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e299M : TinyExpressionNeutralParser::e299C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8022:8032:body/2/0/0/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e299C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e299M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e300(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e300M(s, f) : e300C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e300M : TinyExpressionNeutralParser::e300C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8041:8079:body/2/0/1/repeat", true, false, "node", true, K214);
    }
    private static Match e300C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e301, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e300M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e301, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e301(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e301M(s, f) : e301C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e301M : TinyExpressionNeutralParser::e301C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8043:8071:body/2/0/1/0/seq", false, false, "node", false, K214);
    }
    private static Match e301C(Session s, Frame f) {
        return s.sequence(f, K465, K129);
    }
    private static Match e301M(Session s, Frame f) {
        return s.sequence(f, K465, K129);
    }
    private static Match e302(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e302M(s, f) : e302C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e302M : TinyExpressionNeutralParser::e302C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8043:8046:body/2/0/1/0/0/literal", false, true, "text", false, K214);
    }
    private static Match e302C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e302M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e303(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e303M(s, f) : e303C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e303M : TinyExpressionNeutralParser::e303C, K466, K384, K80, K81, K81, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8047:8071:body/2/0/1/0/1/group", false, false, "node", false, K338);
    }
    private static Match e303C(Session s, Frame f) {
        return e304(s, f);
    }
    private static Match e303M(Session s, Frame f) {
        return e304(s, f);
    }
    private static Match e304(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e304M(s, f) : e304C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e304M : TinyExpressionNeutralParser::e304C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8049:8069:body/2/0/1/0/1/0/choice", false, false, "node", false, K70);
    }
    private static Match e304C(Session s, Frame f) {
        return s.choice(f,K467,false,null,false);
    }
    private static Match e304M(Session s, Frame f) {
        return s.choice(f,K467,false,null,false);
    }
    private static Match e305(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e305M(s, f) : e305C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e305M : TinyExpressionNeutralParser::e305C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8049:8056:body/2/0/1/0/1/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e305C(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e305M(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e306(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e306M(s, f) : e306C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e306M : TinyExpressionNeutralParser::e306C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8059:8069:body/2/0/1/0/1/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e306C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e306M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e307(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e307M(s, f) : e307C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e307M : TinyExpressionNeutralParser::e307C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8082:8085:body/3/literal", false, true, "text", false, K218);
    }
    private static Match e307C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e307M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e308(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e308M(s, f) : e308C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e308M : TinyExpressionNeutralParser::e308C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Name", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8251:8272:body/seq", false, false, "text", false, K4);
    }
    private static Match e308C(Session s, Frame f) {
        return s.sequence(f, K468, K98);
    }
    private static Match e308M(Session s, Frame f) {
        return s.sequence(f, K468, K98);
    }
    private static Match e309(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e309M(s, f) : e309C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e309M : TinyExpressionNeutralParser::e309C, K469, K393, K80, K81, K81, "TinyExpressionNeutral::Name", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8251:8272:body/0/group", false, false, "text", false, K470);
    }
    private static Match e309C(Session s, Frame f) {
        return e310(s, f);
    }
    private static Match e309M(Session s, Frame f) {
        return e310(s, f);
    }
    private static Match e310(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e310M(s, f) : e310C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e310M : TinyExpressionNeutralParser::e310C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Name", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8253:8270:body/0/0/choice", false, false, "text", false, K471);
    }
    private static Match e310C(Session s, Frame f) {
        return s.choice(f,K472,false,null,false);
    }
    private static Match e310M(Session s, Frame f) {
        return s.choice(f,K472,false,null,false);
    }
    private static Match e311(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e311M(s, f) : e311C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e311M : TinyExpressionNeutralParser::e311C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Name", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8253:8258:body/0/0/0/tokenRef", false, true, "text", false, K473);
    }
    private static Match e311C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K474,K475);
    }
    private static Match e311M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K474,K475);
    }
    private static Match e312(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e312M(s, f) : e312C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e312M : TinyExpressionNeutralParser::e312C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Name", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8261:8270:body/0/0/1/tokenRef", false, true, "text", false, K476);
    }
    private static Match e312C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K460,K461);
    }
    private static Match e312M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K460,K461);
    }
    private static Match e313(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e313M(s, f) : e313C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e313M : TinyExpressionNeutralParser::e313C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8362:9160:body/choice", false, false, "mixed", true, K4);
    }
    private static Match e313C(Session s, Frame f) {
        return s.choice(f,K484,false,null,false,K483);
    }
    private static Match e313M(Session s, Frame f) {
        return s.choice(f,K484,false,null,false,K483);
    }
    private static Match e314(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e314M(s, f) : e314C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e314M : TinyExpressionNeutralParser::e314C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8362:8587:body/0/seq", false, false, "mixed", true, K485);
    }
    private static Match e314C(Session s, Frame f) {
        return s.sequence(f, K486, K224);
    }
    private static Match e314M(Session s, Frame f) {
        return s.sequence(f, K486, K224);
    }
    private static Match e315(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e315M(s, f) : e315C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e315M : TinyExpressionNeutralParser::e315C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8362:8372:body/0/0/literal", false, true, "text", false, K487);
    }
    private static Match e315C(Session s, Frame f) {
        return s.literal(f, "external", true, false, K488);
    }
    private static Match e315M(Session s, Frame f) {
        return s.literal(f, "external", true, false, K488);
    }
    private static Match e316(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e316M(s, f) : e316C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e316M : TinyExpressionNeutralParser::e316C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8373:8397:body/0/1/optional", true, false, "text", false, K489);
    }
    private static Match e316C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e317);
    }
    private static Match e316M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e317);
    }
    private static Match e317(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e317M(s, f) : e317C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e317M : TinyExpressionNeutralParser::e317C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8375:8395:body/0/1/0/seq", false, false, "text", false, K490);
    }
    private static Match e317C(Session s, Frame f) {
        return s.sequence(f, K491, K129);
    }
    private static Match e317M(Session s, Frame f) {
        return s.sequence(f, K491, K129);
    }
    private static Match e318(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e318M(s, f) : e318C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e318M : TinyExpressionNeutralParser::e318C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8375:8386:body/0/1/0/0/literal", false, true, "text", false, K489);
    }
    private static Match e318C(Session s, Frame f) {
        return s.literal(f, "returning", true, false, K492);
    }
    private static Match e318M(Session s, Frame f) {
        return s.literal(f, "returning", true, false, K492);
    }
    private static Match e319(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e319M(s, f) : e319C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e319M : TinyExpressionNeutralParser::e319C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8387:8395:body/0/1/0/1/optional", true, false, "text", false, K137);
    }
    private static Match e319C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e320);
    }
    private static Match e319M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e320);
    }
    private static Match e320(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e320M(s, f) : e320C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e320M : TinyExpressionNeutralParser::e320C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8389:8393:body/0/1/0/1/0/literal", false, true, "text", false, K137);
    }
    private static Match e320C(Session s, Frame f) {
        return s.literal(f, "as", true, false, K138);
    }
    private static Match e320M(Session s, Frame f) {
        return s.literal(f, "as", true, false, K138);
    }
    private static Match e321(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e321M(s, f) : e321C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e321M : TinyExpressionNeutralParser::e321C, K493, K179, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8398:8414:body/0/2/tokenRef", false, true, "text", false, K494);
    }
    private static Match e321C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K231,K232);
    }
    private static Match e321M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K231,K232);
    }
    private static Match e322(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e322M(s, f) : e322C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e322M : TinyExpressionNeutralParser::e322C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8421:8428:body/0/3/optional", true, false, "text", false, K366);
    }
    private static Match e322C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e323);
    }
    private static Match e322M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e323);
    }
    private static Match e323(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e323M(s, f) : e323C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e323M : TinyExpressionNeutralParser::e323C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8423:8426:body/0/3/0/literal", false, true, "text", false, K366);
    }
    private static Match e323C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K367);
    }
    private static Match e323M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K367);
    }
    private static Match e324(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e324M(s, f) : e324C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e324M : TinyExpressionNeutralParser::e324C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8435:8499:body/0/4/group", false, false, "mixed", true, K127);
    }
    private static Match e324C(Session s, Frame f) {
        return e325(s, f);
    }
    private static Match e324M(Session s, Frame f) {
        return e325(s, f);
    }
    private static Match e325(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e325M(s, f) : e325C(s, f); s.progress(f); return s.tree ? s.project(r, true) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e325M : TinyExpressionNeutralParser::e325C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8437:8491:body/0/4/0/choice", false, false, "mixed", false, K127);
    }
    private static Match e325C(Session s, Frame f) {
        return s.choice(f,K495,false,null,false);
    }
    private static Match e325M(Session s, Frame f) {
        return s.choice(f,K495,false,null,false);
    }
    private static Match e326(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e326M(s, f) : e326C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e326M : TinyExpressionNeutralParser::e326C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8437:8472:body/0/4/0/0/seq", false, false, "node", true, K127);
    }
    private static Match e326C(Session s, Frame f) {
        return s.sequence(f, K496, K109);
    }
    private static Match e326M(Session s, Frame f) {
        return s.sequence(f, K496, K109);
    }
    private static Match e327(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e327M(s, f) : e327C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e327M : TinyExpressionNeutralParser::e327C, K497, K126, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8437:8446:body/0/4/0/0/0/ruleRef", false, false, "node", false, K82);
    }
    private static Match e327C(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e327M(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e328(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e328M(s, f) : e328C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e328M : TinyExpressionNeutralParser::e328C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8458:8461:body/0/4/0/0/1/literal", false, true, "text", false, K127);
    }
    private static Match e328C(Session s, Frame f) {
        return s.literal(f, "#", true, false, K131);
    }
    private static Match e328M(Session s, Frame f) {
        return s.literal(f, "#", true, false, K131);
    }
    private static Match e329(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e329M(s, f) : e329C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e329M : TinyExpressionNeutralParser::e329C, K498, K160, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8462:8472:body/0/4/0/0/2/tokenRef", false, true, "text", false, K134);
    }
    private static Match e329C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e329M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e330(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e330M(s, f) : e330C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e330M : TinyExpressionNeutralParser::e330C, K499, K160, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8481:8491:body/0/4/0/1/tokenRef", false, true, "textAlternative", false, K134);
    }
    private static Match e330C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e330M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e331(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e331M(s, f) : e331C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e331M : TinyExpressionNeutralParser::e331C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8506:8509:body/0/5/literal", false, true, "text", false, K209);
    }
    private static Match e331C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e331M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e332(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e332M(s, f) : e332C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e332M : TinyExpressionNeutralParser::e332C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8510:8583:body/0/6/optional", true, false, "node", true, K153);
    }
    private static Match e332C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e333);
    }
    private static Match e332M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e333);
    }
    private static Match e333(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e333M(s, f) : e333C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e333M : TinyExpressionNeutralParser::e333C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8512:8581:body/0/6/0/seq", false, false, "node", true, K4);
    }
    private static Match e333C(Session s, Frame f) {
        return s.sequence(f, K500, K129);
    }
    private static Match e333M(Session s, Frame f) {
        return s.sequence(f, K500, K129);
    }
    private static Match e334(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e334M(s, f) : e334C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e334M : TinyExpressionNeutralParser::e334C, K501, K384, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8512:8536:body/0/6/0/0/group", false, false, "node", false, K338);
    }
    private static Match e334C(Session s, Frame f) {
        return e335(s, f);
    }
    private static Match e334M(Session s, Frame f) {
        return e335(s, f);
    }
    private static Match e335(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e335M(s, f) : e335C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e335M : TinyExpressionNeutralParser::e335C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8514:8534:body/0/6/0/0/0/choice", false, false, "node", false, K70);
    }
    private static Match e335C(Session s, Frame f) {
        return s.choice(f,K502,false,null,false);
    }
    private static Match e335M(Session s, Frame f) {
        return s.choice(f,K502,false,null,false);
    }
    private static Match e336(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e336M(s, f) : e336C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e336M : TinyExpressionNeutralParser::e336C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8514:8521:body/0/6/0/0/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e336C(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e336M(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e337(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e337M(s, f) : e337C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e337M : TinyExpressionNeutralParser::e337C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8524:8534:body/0/6/0/0/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e337C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e337M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e338(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e338M(s, f) : e338C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e338M : TinyExpressionNeutralParser::e338C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8543:8581:body/0/6/0/1/repeat", true, false, "node", true, K214);
    }
    private static Match e338C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e339, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e338M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e339, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e339(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e339M(s, f) : e339C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e339M : TinyExpressionNeutralParser::e339C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8545:8573:body/0/6/0/1/0/seq", false, false, "node", false, K214);
    }
    private static Match e339C(Session s, Frame f) {
        return s.sequence(f, K503, K129);
    }
    private static Match e339M(Session s, Frame f) {
        return s.sequence(f, K503, K129);
    }
    private static Match e340(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e340M(s, f) : e340C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e340M : TinyExpressionNeutralParser::e340C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8545:8548:body/0/6/0/1/0/0/literal", false, true, "text", false, K214);
    }
    private static Match e340C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e340M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e341(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e341M(s, f) : e341C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e341M : TinyExpressionNeutralParser::e341C, K504, K384, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8549:8573:body/0/6/0/1/0/1/group", false, false, "node", false, K338);
    }
    private static Match e341C(Session s, Frame f) {
        return e342(s, f);
    }
    private static Match e341M(Session s, Frame f) {
        return e342(s, f);
    }
    private static Match e342(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e342M(s, f) : e342C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e342M : TinyExpressionNeutralParser::e342C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8551:8571:body/0/6/0/1/0/1/0/choice", false, false, "node", false, K70);
    }
    private static Match e342C(Session s, Frame f) {
        return s.choice(f,K505,false,null,false);
    }
    private static Match e342M(Session s, Frame f) {
        return s.choice(f,K505,false,null,false);
    }
    private static Match e343(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e343M(s, f) : e343C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e343M : TinyExpressionNeutralParser::e343C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8551:8558:body/0/6/0/1/0/1/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e343C(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e343M(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e344(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e344M(s, f) : e344C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e344M : TinyExpressionNeutralParser::e344C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8561:8571:body/0/6/0/1/0/1/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e344C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e344M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e345(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e345M(s, f) : e345C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e345M : TinyExpressionNeutralParser::e345C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8584:8587:body/0/7/literal", false, true, "text", false, K218);
    }
    private static Match e345C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e345M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e346(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e346M(s, f) : e346C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e346M : TinyExpressionNeutralParser::e346C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8594:8814:body/1/seq", false, false, "mixed", true, K506);
    }
    private static Match e346C(Session s, Frame f) {
        return s.sequence(f, K509, K508);
    }
    private static Match e346M(Session s, Frame f) {
        return s.sequence(f, K509, K508);
    }
    private static Match e347(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e347M(s, f) : e347C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e347M : TinyExpressionNeutralParser::e347C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8594:8604:body/1/0/literal", false, true, "text", false, K487);
    }
    private static Match e347C(Session s, Frame f) {
        return s.literal(f, "external", true, false, K488);
    }
    private static Match e347M(Session s, Frame f) {
        return s.literal(f, "external", true, false, K488);
    }
    private static Match e348(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e348M(s, f) : e348C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e348M : TinyExpressionNeutralParser::e348C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8605:8616:body/1/1/literal", false, true, "text", false, K489);
    }
    private static Match e348C(Session s, Frame f) {
        return s.literal(f, "returning", true, false, K492);
    }
    private static Match e348M(Session s, Frame f) {
        return s.literal(f, "returning", true, false, K492);
    }
    private static Match e349(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e349M(s, f) : e349C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e349M : TinyExpressionNeutralParser::e349C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8617:8621:body/1/2/literal", false, true, "text", false, K137);
    }
    private static Match e349C(Session s, Frame f) {
        return s.literal(f, "as", true, false, K138);
    }
    private static Match e349M(Session s, Frame f) {
        return s.literal(f, "as", true, false, K138);
    }
    private static Match e350(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e350M(s, f) : e350C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e350M : TinyExpressionNeutralParser::e350C, K510, K179, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8622:8631:body/1/3/tokenRef", false, true, "text", false, K167);
    }
    private static Match e350C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K168);
    }
    private static Match e350M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K168);
    }
    private static Match e351(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e351M(s, f) : e351C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e351M : TinyExpressionNeutralParser::e351C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8638:8645:body/1/4/optional", true, false, "text", false, K366);
    }
    private static Match e351C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e352);
    }
    private static Match e351M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e352);
    }
    private static Match e352(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e352M(s, f) : e352C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e352M : TinyExpressionNeutralParser::e352C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8640:8643:body/1/4/0/literal", false, true, "text", false, K366);
    }
    private static Match e352C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K367);
    }
    private static Match e352M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K367);
    }
    private static Match e353(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e353M(s, f) : e353C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e353M : TinyExpressionNeutralParser::e353C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8662:8726:body/1/5/group", false, false, "mixed", true, K127);
    }
    private static Match e353C(Session s, Frame f) {
        return e354(s, f);
    }
    private static Match e353M(Session s, Frame f) {
        return e354(s, f);
    }
    private static Match e354(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e354M(s, f) : e354C(s, f); s.progress(f); return s.tree ? s.project(r, true) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e354M : TinyExpressionNeutralParser::e354C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8664:8718:body/1/5/0/choice", false, false, "mixed", false, K127);
    }
    private static Match e354C(Session s, Frame f) {
        return s.choice(f,K511,false,null,false);
    }
    private static Match e354M(Session s, Frame f) {
        return s.choice(f,K511,false,null,false);
    }
    private static Match e355(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e355M(s, f) : e355C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e355M : TinyExpressionNeutralParser::e355C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8664:8699:body/1/5/0/0/seq", false, false, "node", true, K127);
    }
    private static Match e355C(Session s, Frame f) {
        return s.sequence(f, K512, K109);
    }
    private static Match e355M(Session s, Frame f) {
        return s.sequence(f, K512, K109);
    }
    private static Match e356(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e356M(s, f) : e356C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e356M : TinyExpressionNeutralParser::e356C, K513, K126, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8664:8673:body/1/5/0/0/0/ruleRef", false, false, "node", false, K82);
    }
    private static Match e356C(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e356M(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e357(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e357M(s, f) : e357C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e357M : TinyExpressionNeutralParser::e357C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8685:8688:body/1/5/0/0/1/literal", false, true, "text", false, K127);
    }
    private static Match e357C(Session s, Frame f) {
        return s.literal(f, "#", true, false, K131);
    }
    private static Match e357M(Session s, Frame f) {
        return s.literal(f, "#", true, false, K131);
    }
    private static Match e358(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e358M(s, f) : e358C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e358M : TinyExpressionNeutralParser::e358C, K514, K160, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8689:8699:body/1/5/0/0/2/tokenRef", false, true, "text", false, K134);
    }
    private static Match e358C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e358M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e359(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e359M(s, f) : e359C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e359M : TinyExpressionNeutralParser::e359C, K515, K160, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8708:8718:body/1/5/0/1/tokenRef", false, true, "textAlternative", false, K134);
    }
    private static Match e359C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e359M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e360(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e360M(s, f) : e360C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e360M : TinyExpressionNeutralParser::e360C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8733:8736:body/1/6/literal", false, true, "text", false, K209);
    }
    private static Match e360C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e360M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e361(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e361M(s, f) : e361C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e361M : TinyExpressionNeutralParser::e361C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8737:8810:body/1/7/optional", true, false, "node", true, K153);
    }
    private static Match e361C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e362);
    }
    private static Match e361M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e362);
    }
    private static Match e362(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e362M(s, f) : e362C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e362M : TinyExpressionNeutralParser::e362C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8739:8808:body/1/7/0/seq", false, false, "node", true, K4);
    }
    private static Match e362C(Session s, Frame f) {
        return s.sequence(f, K516, K129);
    }
    private static Match e362M(Session s, Frame f) {
        return s.sequence(f, K516, K129);
    }
    private static Match e363(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e363M(s, f) : e363C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e363M : TinyExpressionNeutralParser::e363C, K517, K384, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8739:8763:body/1/7/0/0/group", false, false, "node", false, K338);
    }
    private static Match e363C(Session s, Frame f) {
        return e364(s, f);
    }
    private static Match e363M(Session s, Frame f) {
        return e364(s, f);
    }
    private static Match e364(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e364M(s, f) : e364C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e364M : TinyExpressionNeutralParser::e364C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8741:8761:body/1/7/0/0/0/choice", false, false, "node", false, K70);
    }
    private static Match e364C(Session s, Frame f) {
        return s.choice(f,K518,false,null,false);
    }
    private static Match e364M(Session s, Frame f) {
        return s.choice(f,K518,false,null,false);
    }
    private static Match e365(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e365M(s, f) : e365C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e365M : TinyExpressionNeutralParser::e365C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8741:8748:body/1/7/0/0/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e365C(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e365M(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e366(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e366M(s, f) : e366C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e366M : TinyExpressionNeutralParser::e366C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8751:8761:body/1/7/0/0/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e366C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e366M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e367(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e367M(s, f) : e367C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e367M : TinyExpressionNeutralParser::e367C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8770:8808:body/1/7/0/1/repeat", true, false, "node", true, K214);
    }
    private static Match e367C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e368, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e367M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e368, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e368(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e368M(s, f) : e368C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e368M : TinyExpressionNeutralParser::e368C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8772:8800:body/1/7/0/1/0/seq", false, false, "node", false, K214);
    }
    private static Match e368C(Session s, Frame f) {
        return s.sequence(f, K519, K129);
    }
    private static Match e368M(Session s, Frame f) {
        return s.sequence(f, K519, K129);
    }
    private static Match e369(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e369M(s, f) : e369C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e369M : TinyExpressionNeutralParser::e369C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8772:8775:body/1/7/0/1/0/0/literal", false, true, "text", false, K214);
    }
    private static Match e369C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e369M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e370(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e370M(s, f) : e370C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e370M : TinyExpressionNeutralParser::e370C, K520, K384, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8776:8800:body/1/7/0/1/0/1/group", false, false, "node", false, K338);
    }
    private static Match e370C(Session s, Frame f) {
        return e371(s, f);
    }
    private static Match e370M(Session s, Frame f) {
        return e371(s, f);
    }
    private static Match e371(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e371M(s, f) : e371C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e371M : TinyExpressionNeutralParser::e371C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8778:8798:body/1/7/0/1/0/1/0/choice", false, false, "node", false, K70);
    }
    private static Match e371C(Session s, Frame f) {
        return s.choice(f,K521,false,null,false);
    }
    private static Match e371M(Session s, Frame f) {
        return s.choice(f,K521,false,null,false);
    }
    private static Match e372(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e372M(s, f) : e372C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e372M : TinyExpressionNeutralParser::e372C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8778:8785:body/1/7/0/1/0/1/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e372C(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e372M(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e373(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e373M(s, f) : e373C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e373M : TinyExpressionNeutralParser::e373C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8788:8798:body/1/7/0/1/0/1/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e373C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e373M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e374(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e374M(s, f) : e374C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e374M : TinyExpressionNeutralParser::e374C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8811:8814:body/1/8/literal", false, true, "text", false, K218);
    }
    private static Match e374C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e374M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e375(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e375M(s, f) : e375C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e375M : TinyExpressionNeutralParser::e375C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8821:8988:body/2/seq", false, false, "mixed", true, K485);
    }
    private static Match e375C(Session s, Frame f) {
        return s.sequence(f, K522, K121);
    }
    private static Match e375M(Session s, Frame f) {
        return s.sequence(f, K522, K121);
    }
    private static Match e376(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e376M(s, f) : e376C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e376M : TinyExpressionNeutralParser::e376C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8821:8831:body/2/0/literal", false, true, "text", false, K487);
    }
    private static Match e376C(Session s, Frame f) {
        return s.literal(f, "external", true, false, K488);
    }
    private static Match e376M(Session s, Frame f) {
        return s.literal(f, "external", true, false, K488);
    }
    private static Match e377(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e377M(s, f) : e377C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e377M : TinyExpressionNeutralParser::e377C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8832:8835:body/2/1/literal", false, true, "text", false, K366);
    }
    private static Match e377C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K367);
    }
    private static Match e377M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K367);
    }
    private static Match e378(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e378M(s, f) : e378C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e378M : TinyExpressionNeutralParser::e378C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8836:8900:body/2/2/group", false, false, "mixed", true, K127);
    }
    private static Match e378C(Session s, Frame f) {
        return e379(s, f);
    }
    private static Match e378M(Session s, Frame f) {
        return e379(s, f);
    }
    private static Match e379(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e379M(s, f) : e379C(s, f); s.progress(f); return s.tree ? s.project(r, true) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e379M : TinyExpressionNeutralParser::e379C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8838:8892:body/2/2/0/choice", false, false, "mixed", false, K127);
    }
    private static Match e379C(Session s, Frame f) {
        return s.choice(f,K523,false,null,false);
    }
    private static Match e379M(Session s, Frame f) {
        return s.choice(f,K523,false,null,false);
    }
    private static Match e380(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e380M(s, f) : e380C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e380M : TinyExpressionNeutralParser::e380C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8838:8873:body/2/2/0/0/seq", false, false, "node", true, K127);
    }
    private static Match e380C(Session s, Frame f) {
        return s.sequence(f, K524, K109);
    }
    private static Match e380M(Session s, Frame f) {
        return s.sequence(f, K524, K109);
    }
    private static Match e381(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e381M(s, f) : e381C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e381M : TinyExpressionNeutralParser::e381C, K525, K126, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8838:8847:body/2/2/0/0/0/ruleRef", false, false, "node", false, K82);
    }
    private static Match e381C(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e381M(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e382(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e382M(s, f) : e382C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e382M : TinyExpressionNeutralParser::e382C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8859:8862:body/2/2/0/0/1/literal", false, true, "text", false, K127);
    }
    private static Match e382C(Session s, Frame f) {
        return s.literal(f, "#", true, false, K131);
    }
    private static Match e382M(Session s, Frame f) {
        return s.literal(f, "#", true, false, K131);
    }
    private static Match e383(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e383M(s, f) : e383C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e383M : TinyExpressionNeutralParser::e383C, K526, K160, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8863:8873:body/2/2/0/0/2/tokenRef", false, true, "text", false, K134);
    }
    private static Match e383C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e383M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e384(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e384M(s, f) : e384C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e384M : TinyExpressionNeutralParser::e384C, K527, K160, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8882:8892:body/2/2/0/1/tokenRef", false, true, "textAlternative", false, K134);
    }
    private static Match e384C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e384M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e385(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e385M(s, f) : e385C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e385M : TinyExpressionNeutralParser::e385C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8907:8910:body/2/3/literal", false, true, "text", false, K209);
    }
    private static Match e385C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e385M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e386(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e386M(s, f) : e386C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e386M : TinyExpressionNeutralParser::e386C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8911:8984:body/2/4/optional", true, false, "node", true, K153);
    }
    private static Match e386C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e387);
    }
    private static Match e386M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e387);
    }
    private static Match e387(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e387M(s, f) : e387C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e387M : TinyExpressionNeutralParser::e387C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8913:8982:body/2/4/0/seq", false, false, "node", true, K4);
    }
    private static Match e387C(Session s, Frame f) {
        return s.sequence(f, K528, K129);
    }
    private static Match e387M(Session s, Frame f) {
        return s.sequence(f, K528, K129);
    }
    private static Match e388(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e388M(s, f) : e388C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e388M : TinyExpressionNeutralParser::e388C, K529, K384, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8913:8937:body/2/4/0/0/group", false, false, "node", false, K338);
    }
    private static Match e388C(Session s, Frame f) {
        return e389(s, f);
    }
    private static Match e388M(Session s, Frame f) {
        return e389(s, f);
    }
    private static Match e389(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e389M(s, f) : e389C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e389M : TinyExpressionNeutralParser::e389C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8915:8935:body/2/4/0/0/0/choice", false, false, "node", false, K70);
    }
    private static Match e389C(Session s, Frame f) {
        return s.choice(f,K530,false,null,false);
    }
    private static Match e389M(Session s, Frame f) {
        return s.choice(f,K530,false,null,false);
    }
    private static Match e390(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e390M(s, f) : e390C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e390M : TinyExpressionNeutralParser::e390C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8915:8922:body/2/4/0/0/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e390C(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e390M(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e391(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e391M(s, f) : e391C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e391M : TinyExpressionNeutralParser::e391C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8925:8935:body/2/4/0/0/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e391C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e391M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e392(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e392M(s, f) : e392C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e392M : TinyExpressionNeutralParser::e392C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8944:8982:body/2/4/0/1/repeat", true, false, "node", true, K214);
    }
    private static Match e392C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e393, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e392M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e393, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e393(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e393M(s, f) : e393C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e393M : TinyExpressionNeutralParser::e393C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8946:8974:body/2/4/0/1/0/seq", false, false, "node", false, K214);
    }
    private static Match e393C(Session s, Frame f) {
        return s.sequence(f, K531, K129);
    }
    private static Match e393M(Session s, Frame f) {
        return s.sequence(f, K531, K129);
    }
    private static Match e394(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e394M(s, f) : e394C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e394M : TinyExpressionNeutralParser::e394C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8946:8949:body/2/4/0/1/0/0/literal", false, true, "text", false, K214);
    }
    private static Match e394C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e394M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e395(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e395M(s, f) : e395C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e395M : TinyExpressionNeutralParser::e395C, K532, K384, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8950:8974:body/2/4/0/1/0/1/group", false, false, "node", false, K338);
    }
    private static Match e395C(Session s, Frame f) {
        return e396(s, f);
    }
    private static Match e395M(Session s, Frame f) {
        return e396(s, f);
    }
    private static Match e396(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e396M(s, f) : e396C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e396M : TinyExpressionNeutralParser::e396C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8952:8972:body/2/4/0/1/0/1/0/choice", false, false, "node", false, K70);
    }
    private static Match e396C(Session s, Frame f) {
        return s.choice(f,K533,false,null,false);
    }
    private static Match e396M(Session s, Frame f) {
        return s.choice(f,K533,false,null,false);
    }
    private static Match e397(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e397M(s, f) : e397C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e397M : TinyExpressionNeutralParser::e397C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8952:8959:body/2/4/0/1/0/1/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e397C(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e397M(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e398(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e398M(s, f) : e398C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e398M : TinyExpressionNeutralParser::e398C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8962:8972:body/2/4/0/1/0/1/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e398C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e398M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e399(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e399M(s, f) : e399C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e399M : TinyExpressionNeutralParser::e399C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8985:8988:body/2/5/literal", false, true, "text", false, K218);
    }
    private static Match e399C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e399M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e400(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e400M(s, f) : e400C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e400M : TinyExpressionNeutralParser::e400C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8995:9160:body/3/seq", false, false, "mixed", true, K534);
    }
    private static Match e400C(Session s, Frame f) {
        return s.sequence(f, K535, K204);
    }
    private static Match e400M(Session s, Frame f) {
        return s.sequence(f, K535, K204);
    }
    private static Match e401(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e401M(s, f) : e401C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e401M : TinyExpressionNeutralParser::e401C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8995:9005:body/3/0/literal", false, true, "text", false, K487);
    }
    private static Match e401C(Session s, Frame f) {
        return s.literal(f, "external", true, false, K488);
    }
    private static Match e401M(Session s, Frame f) {
        return s.literal(f, "external", true, false, K488);
    }
    private static Match e402(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e402M(s, f) : e402C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e402M : TinyExpressionNeutralParser::e402C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9006:9072:body/3/1/group", false, false, "mixed", true, K127);
    }
    private static Match e402C(Session s, Frame f) {
        return e403(s, f);
    }
    private static Match e402M(Session s, Frame f) {
        return e403(s, f);
    }
    private static Match e403(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e403M(s, f) : e403C(s, f); s.progress(f); return s.tree ? s.project(r, true) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e403M : TinyExpressionNeutralParser::e403C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9008:9064:body/3/1/0/choice", false, false, "mixed", false, K127);
    }
    private static Match e403C(Session s, Frame f) {
        return s.choice(f,K536,false,null,false);
    }
    private static Match e403M(Session s, Frame f) {
        return s.choice(f,K536,false,null,false);
    }
    private static Match e404(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e404M(s, f) : e404C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e404M : TinyExpressionNeutralParser::e404C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9008:9049:body/3/1/0/0/seq", false, false, "node", true, K127);
    }
    private static Match e404C(Session s, Frame f) {
        return s.sequence(f, K537, K109);
    }
    private static Match e404M(Session s, Frame f) {
        return s.sequence(f, K537, K109);
    }
    private static Match e405(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e405M(s, f) : e405C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e405M : TinyExpressionNeutralParser::e405C, K538, K126, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9008:9023:body/3/1/0/0/0/ruleRef", false, false, "node", false, K82);
    }
    private static Match e405C(Session s, Frame f) {
        return parseCalleeClassName_36(s, f);
    }
    private static Match e405M(Session s, Frame f) {
        return parseCalleeClassName_36(s, f);
    }
    private static Match e406(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e406M(s, f) : e406C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e406M : TinyExpressionNeutralParser::e406C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9035:9038:body/3/1/0/0/1/literal", false, true, "text", false, K127);
    }
    private static Match e406C(Session s, Frame f) {
        return s.literal(f, "#", true, false, K131);
    }
    private static Match e406M(Session s, Frame f) {
        return s.literal(f, "#", true, false, K131);
    }
    private static Match e407(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e407M(s, f) : e407C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e407M : TinyExpressionNeutralParser::e407C, K539, K160, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9039:9049:body/3/1/0/0/2/tokenRef", false, true, "text", false, K134);
    }
    private static Match e407C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e407M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e408(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e408M(s, f) : e408C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e408M : TinyExpressionNeutralParser::e408C, K540, K160, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9058:9064:body/3/1/0/1/tokenRef", false, true, "textAlternative", false, K541);
    }
    private static Match e408C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K542,K543);
    }
    private static Match e408M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K542,K543);
    }
    private static Match e409(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e409M(s, f) : e409C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e409M : TinyExpressionNeutralParser::e409C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9079:9082:body/3/2/literal", false, true, "text", false, K209);
    }
    private static Match e409C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e409M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e410(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e410M(s, f) : e410C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e410M : TinyExpressionNeutralParser::e410C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9083:9156:body/3/3/optional", true, false, "node", true, K153);
    }
    private static Match e410C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e411);
    }
    private static Match e410M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e411);
    }
    private static Match e411(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e411M(s, f) : e411C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e411M : TinyExpressionNeutralParser::e411C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9085:9154:body/3/3/0/seq", false, false, "node", true, K4);
    }
    private static Match e411C(Session s, Frame f) {
        return s.sequence(f, K544, K129);
    }
    private static Match e411M(Session s, Frame f) {
        return s.sequence(f, K544, K129);
    }
    private static Match e412(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e412M(s, f) : e412C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e412M : TinyExpressionNeutralParser::e412C, K545, K384, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9085:9109:body/3/3/0/0/group", false, false, "node", false, K338);
    }
    private static Match e412C(Session s, Frame f) {
        return e413(s, f);
    }
    private static Match e412M(Session s, Frame f) {
        return e413(s, f);
    }
    private static Match e413(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e413M(s, f) : e413C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e413M : TinyExpressionNeutralParser::e413C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9087:9107:body/3/3/0/0/0/choice", false, false, "node", false, K70);
    }
    private static Match e413C(Session s, Frame f) {
        return s.choice(f,K546,false,null,false);
    }
    private static Match e413M(Session s, Frame f) {
        return s.choice(f,K546,false,null,false);
    }
    private static Match e414(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e414M(s, f) : e414C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e414M : TinyExpressionNeutralParser::e414C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9087:9094:body/3/3/0/0/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e414C(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e414M(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e415(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e415M(s, f) : e415C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e415M : TinyExpressionNeutralParser::e415C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9097:9107:body/3/3/0/0/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e415C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e415M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e416(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e416M(s, f) : e416C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e416M : TinyExpressionNeutralParser::e416C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9116:9154:body/3/3/0/1/repeat", true, false, "node", true, K214);
    }
    private static Match e416C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e417, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e416M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e417, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e417(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e417M(s, f) : e417C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e417M : TinyExpressionNeutralParser::e417C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9118:9146:body/3/3/0/1/0/seq", false, false, "node", false, K214);
    }
    private static Match e417C(Session s, Frame f) {
        return s.sequence(f, K547, K129);
    }
    private static Match e417M(Session s, Frame f) {
        return s.sequence(f, K547, K129);
    }
    private static Match e418(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e418M(s, f) : e418C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e418M : TinyExpressionNeutralParser::e418C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9118:9121:body/3/3/0/1/0/0/literal", false, true, "text", false, K214);
    }
    private static Match e418C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e418M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e419(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e419M(s, f) : e419C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e419M : TinyExpressionNeutralParser::e419C, K548, K384, K80, K81, K81, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9122:9146:body/3/3/0/1/0/1/group", false, false, "node", false, K338);
    }
    private static Match e419C(Session s, Frame f) {
        return e420(s, f);
    }
    private static Match e419M(Session s, Frame f) {
        return e420(s, f);
    }
    private static Match e420(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e420M(s, f) : e420C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e420M : TinyExpressionNeutralParser::e420C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9124:9144:body/3/3/0/1/0/1/0/choice", false, false, "node", false, K70);
    }
    private static Match e420C(Session s, Frame f) {
        return s.choice(f,K549,false,null,false);
    }
    private static Match e420M(Session s, Frame f) {
        return s.choice(f,K549,false,null,false);
    }
    private static Match e421(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e421M(s, f) : e421C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e421M : TinyExpressionNeutralParser::e421C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9124:9131:body/3/3/0/1/0/1/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e421C(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e421M(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e422(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e422M(s, f) : e422C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e422M : TinyExpressionNeutralParser::e422C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9134:9144:body/3/3/0/1/0/1/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e422C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e422M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e423(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e423M(s, f) : e423C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e423M : TinyExpressionNeutralParser::e423C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9157:9160:body/3/4/literal", false, true, "text", false, K218);
    }
    private static Match e423C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e423M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e424(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e424M(s, f) : e424C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e424M : TinyExpressionNeutralParser::e424C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::CalleeClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9233:9270:body/seq", false, false, "text", false, K4);
    }
    private static Match e424C(Session s, Frame f) {
        return s.sequence(f, K550, K129);
    }
    private static Match e424M(Session s, Frame f) {
        return s.sequence(f, K550, K129);
    }
    private static Match e425(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e425M(s, f) : e425C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e425M : TinyExpressionNeutralParser::e425C, K551, K145, K80, K81, K81, "TinyExpressionNeutral::CalleeClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9233:9239:body/0/tokenRef", false, true, "text", false, K541);
    }
    private static Match e425C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K542,K543);
    }
    private static Match e425M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K542,K543);
    }
    private static Match e426(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e426M(s, f) : e426C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e426M : TinyExpressionNeutralParser::e426C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::CalleeClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9246:9270:body/1/repeat", true, false, "text", false, K146);
    }
    private static Match e426C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e427, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e426M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e427, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e427(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e427M(s, f) : e427C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e427M : TinyExpressionNeutralParser::e427C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::CalleeClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9248:9262:body/1/0/seq", false, false, "text", false, K146);
    }
    private static Match e427C(Session s, Frame f) {
        return s.sequence(f, K552, K129);
    }
    private static Match e427M(Session s, Frame f) {
        return s.sequence(f, K552, K129);
    }
    private static Match e428(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e428M(s, f) : e428C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e428M : TinyExpressionNeutralParser::e428C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::CalleeClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9248:9251:body/1/0/0/literal", false, true, "text", false, K146);
    }
    private static Match e428C(Session s, Frame f) {
        return s.literal(f, ".", true, false, K148);
    }
    private static Match e428M(Session s, Frame f) {
        return s.literal(f, ".", true, false, K148);
    }
    private static Match e429(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e429M(s, f) : e429C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e429M : TinyExpressionNeutralParser::e429C, K553, K150, K80, K81, K81, "TinyExpressionNeutral::CalleeClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9252:9262:body/1/0/1/tokenRef", false, true, "text", false, K134);
    }
    private static Match e429C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e429M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e430(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e430M(s, f) : e430C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e430M : TinyExpressionNeutralParser::e430C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9323:9460:body/seq", false, false, "node", true, K4);
    }
    private static Match e430C(Session s, Frame f) {
        return s.sequence(f, K554, K204);
    }
    private static Match e430M(Session s, Frame f) {
        return s.sequence(f, K554, K204);
    }
    private static Match e431(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e431M(s, f) : e431C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e431M : TinyExpressionNeutralParser::e431C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9323:9361:body/0/group", false, false, "text", true, K555);
    }
    private static Match e431C(Session s, Frame f) {
        return e432(s, f);
    }
    private static Match e431M(Session s, Frame f) {
        return e432(s, f);
    }
    private static Match e432(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e432M(s, f) : e432C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e432M : TinyExpressionNeutralParser::e432C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9325:9359:body/0/0/choice", false, false, "text", false, K555);
    }
    private static Match e432C(Session s, Frame f) {
        return s.choice(f,K560,false,null,false,K559);
    }
    private static Match e432M(Session s, Frame f) {
        return s.choice(f,K560,false,null,false,K559);
    }
    private static Match e433(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e433M(s, f) : e433C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e433M : TinyExpressionNeutralParser::e433C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9325:9346:body/0/0/0/seq", false, false, "text", true, K555);
    }
    private static Match e433C(Session s, Frame f) {
        return s.sequence(f, K561, K129);
    }
    private static Match e433M(Session s, Frame f) {
        return s.sequence(f, K561, K129);
    }
    private static Match e434(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e434M(s, f) : e434C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e434M : TinyExpressionNeutralParser::e434C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9325:9331:body/0/0/0/0/literal", false, true, "text", false, K562);
    }
    private static Match e434C(Session s, Frame f) {
        return s.literal(f, "call", true, false, K563);
    }
    private static Match e434M(Session s, Frame f) {
        return s.literal(f, "call", true, false, K563);
    }
    private static Match e435(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e435M(s, f) : e435C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e435M : TinyExpressionNeutralParser::e435C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9332:9346:body/0/0/0/1/optional", true, false, "text", false, K564);
    }
    private static Match e435C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e436);
    }
    private static Match e435M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e436);
    }
    private static Match e436(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e436M(s, f) : e436C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e436M : TinyExpressionNeutralParser::e436C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9334:9344:body/0/0/0/1/0/literal", false, true, "text", false, K564);
    }
    private static Match e436C(Session s, Frame f) {
        return s.literal(f, "internal", true, false, K565);
    }
    private static Match e436M(Session s, Frame f) {
        return s.literal(f, "internal", true, false, K565);
    }
    private static Match e437(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e437M(s, f) : e437C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e437M : TinyExpressionNeutralParser::e437C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9349:9359:body/0/0/1/literal", false, true, "text", false, K564);
    }
    private static Match e437C(Session s, Frame f) {
        return s.literal(f, "internal", true, false, K565);
    }
    private static Match e437M(Session s, Frame f) {
        return s.literal(f, "internal", true, false, K565);
    }
    private static Match e438(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e438M(s, f) : e438C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e438M : TinyExpressionNeutralParser::e438C, K566, K160, K80, K81, K81, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9362:9372:body/1/tokenRef", false, true, "text", false, K134);
    }
    private static Match e438C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e438M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K135,K136);
    }
    private static Match e439(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e439M(s, f) : e439C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e439M : TinyExpressionNeutralParser::e439C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9379:9382:body/2/literal", false, true, "text", false, K209);
    }
    private static Match e439C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e439M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K210);
    }
    private static Match e440(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e440M(s, f) : e440C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e440M : TinyExpressionNeutralParser::e440C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9383:9456:body/3/optional", true, false, "node", true, K153);
    }
    private static Match e440C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e441);
    }
    private static Match e440M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e441);
    }
    private static Match e441(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e441M(s, f) : e441C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e441M : TinyExpressionNeutralParser::e441C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9385:9454:body/3/0/seq", false, false, "node", true, K4);
    }
    private static Match e441C(Session s, Frame f) {
        return s.sequence(f, K567, K129);
    }
    private static Match e441M(Session s, Frame f) {
        return s.sequence(f, K567, K129);
    }
    private static Match e442(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e442M(s, f) : e442C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e442M : TinyExpressionNeutralParser::e442C, K568, K384, K80, K81, K81, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9385:9409:body/3/0/0/group", false, false, "node", false, K338);
    }
    private static Match e442C(Session s, Frame f) {
        return e443(s, f);
    }
    private static Match e442M(Session s, Frame f) {
        return e443(s, f);
    }
    private static Match e443(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e443M(s, f) : e443C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e443M : TinyExpressionNeutralParser::e443C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9387:9407:body/3/0/0/0/choice", false, false, "node", false, K70);
    }
    private static Match e443C(Session s, Frame f) {
        return s.choice(f,K569,false,null,false);
    }
    private static Match e443M(Session s, Frame f) {
        return s.choice(f,K569,false,null,false);
    }
    private static Match e444(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e444M(s, f) : e444C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e444M : TinyExpressionNeutralParser::e444C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9387:9394:body/3/0/0/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e444C(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e444M(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e445(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e445M(s, f) : e445C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e445M : TinyExpressionNeutralParser::e445C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9397:9407:body/3/0/0/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e445C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e445M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e446(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e446M(s, f) : e446C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e446M : TinyExpressionNeutralParser::e446C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9416:9454:body/3/0/1/repeat", true, false, "node", true, K214);
    }
    private static Match e446C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e447, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e446M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e447, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e447(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e447M(s, f) : e447C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e447M : TinyExpressionNeutralParser::e447C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9418:9446:body/3/0/1/0/seq", false, false, "node", false, K214);
    }
    private static Match e447C(Session s, Frame f) {
        return s.sequence(f, K570, K129);
    }
    private static Match e447M(Session s, Frame f) {
        return s.sequence(f, K570, K129);
    }
    private static Match e448(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e448M(s, f) : e448C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e448M : TinyExpressionNeutralParser::e448C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9418:9421:body/3/0/1/0/0/literal", false, true, "text", false, K214);
    }
    private static Match e448C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e448M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K216);
    }
    private static Match e449(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e449M(s, f) : e449C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e449M : TinyExpressionNeutralParser::e449C, K571, K384, K80, K81, K81, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9422:9446:body/3/0/1/0/1/group", false, false, "node", false, K338);
    }
    private static Match e449C(Session s, Frame f) {
        return e450(s, f);
    }
    private static Match e449M(Session s, Frame f) {
        return e450(s, f);
    }
    private static Match e450(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e450M(s, f) : e450C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e450M : TinyExpressionNeutralParser::e450C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9424:9444:body/3/0/1/0/1/0/choice", false, false, "node", false, K70);
    }
    private static Match e450C(Session s, Frame f) {
        return s.choice(f,K572,false,null,false);
    }
    private static Match e450M(Session s, Frame f) {
        return s.choice(f,K572,false,null,false);
    }
    private static Match e451(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e451M(s, f) : e451C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e451M : TinyExpressionNeutralParser::e451C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9424:9431:body/3/0/1/0/1/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e451C(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e451M(Session s, Frame f) {
        return parseTernary_38(s, f);
    }
    private static Match e452(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e452M(s, f) : e452C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e452M : TinyExpressionNeutralParser::e452C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9434:9444:body/3/0/1/0/1/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e452C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e452M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e453(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e453M(s, f) : e453C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e453M : TinyExpressionNeutralParser::e453C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9457:9460:body/4/literal", false, true, "text", false, K218);
    }
    private static Match e453C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e453M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K219);
    }
    private static Match e454(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e454M(s, f) : e454C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e454M : TinyExpressionNeutralParser::e454C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Ternary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9564:9625:body/seq", false, false, "node", true, K4);
    }
    private static Match e454C(Session s, Frame f) {
        return s.sequence(f, K573, K204);
    }
    private static Match e454M(Session s, Frame f) {
        return s.sequence(f, K573, K204);
    }
    private static Match e455(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e455M(s, f) : e455C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e455M : TinyExpressionNeutralParser::e455C, K574, K424, K80, K81, K81, "TinyExpressionNeutral::Ternary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9564:9574:body/0/ruleRef", false, false, "node", false, K82);
    }
    private static Match e455C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e455M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e456(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e456M(s, f) : e456C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e456M : TinyExpressionNeutralParser::e456C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Ternary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9586:9589:body/1/literal", false, true, "text", false, K414);
    }
    private static Match e456C(Session s, Frame f) {
        return s.literal(f, "?", true, false, K415);
    }
    private static Match e456M(Session s, Frame f) {
        return s.literal(f, "?", true, false, K415);
    }
    private static Match e457(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e457M(s, f) : e457C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e457M : TinyExpressionNeutralParser::e457C, K575, K417, K80, K81, K81, "TinyExpressionNeutral::Ternary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9590:9600:body/2/ruleRef", false, false, "node", false, K82);
    }
    private static Match e457C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e457M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e458(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e458M(s, f) : e458C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e458M : TinyExpressionNeutralParser::e458C, K71, K71, K71, K72, K72, "TinyExpressionNeutral::Ternary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9611:9614:body/3/literal", false, true, "text", false, K366);
    }
    private static Match e458C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K367);
    }
    private static Match e458M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K367);
    }
    private static Match e459(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e459M(s, f) : e459C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e459M : TinyExpressionNeutralParser::e459C, K576, K419, K80, K81, K81, "TinyExpressionNeutral::Ternary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9615:9625:body/4/ruleRef", false, false, "node", false, K82);
    }
    private static Match e459C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e459M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static final Ll1Machine.Op[] LL1 = ll1Table();
    private static Ll1Machine.Op[] ll1Table() {
        var ops = new Ll1Machine.Op[121];
        ll1Table0(ops);
        return ops;
    }
    private static void ll1Table0(Ll1Machine.Op[] ops) {
        ops[52] = Ll1Machine.sequence(null, new int[]{53});
        ops[53] = Ll1Machine.choice(null, 0, new Ll1Machine.Edge(54, new int[]{115,115}), new Ll1Machine.Edge(55, new int[]{83,83}));
        ops[54] = Ll1Machine.literal(null, "string", false);
        ops[55] = Ll1Machine.literal(null, "String", false);
    }
    private static final String[] K0 = new String[]{"Formula","CodeBlock","ImportDeclaration","ClassName","TypeRef","VariableDeclaration","Description","OnlyIfAbsent","Annotation","AnnotationParameter","MethodDeclaration","MethodParameters","MethodParameter","Expression","Infix","InfixOp","Membership","Operand","Postfix","Suffix","Field","Slice","MemberCall","Primary","Numeral","Text","Variable","Cast","Paren","If","Match","Case","Default","Function","Name","External","CalleeClassName","Call","Ternary"};
    private static final Map<String,String> K1 = Map.ofEntries();
    private static final Fields K2 = new Fields(new Field("codeBlocks",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3067:3076:body/0/0/ruleRef/capture/0"},"node","list"),new Field("imports",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3093:3110:body/1/0/ruleRef/capture/0"},"node","list"),new Field("declarations",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3124:3143:body/2/0/ruleRef/capture/0"},"node","list"),new Field("annotations",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3166:3176:body/3/0/ruleRef/capture/0"},"node","list"),new Field("expression",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3192:3202:body/4/ruleRef/capture/0"},"mixed","scalar"),new Field("methods",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3217:3234:body/5/0/ruleRef/capture/0"},"node","list"));
    private static final Effect[] K3 = new Effect[]{};
    private static final Label[] K4 = new Label[]{};
    private static final Label[] K5 = new Label[]{Label.of("FormulaParser")};
    private static final Fields K6 = new Fields(new Field("source",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3308:3359:body/0/group/capture/0"},"text","scalar"));
    private static final Label[] K7 = new Label[]{Label.of("CodeBlockParser")};
    private static final Fields K8 = new Fields(new Field("className",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3458:3467:body/1/ruleRef/capture/0"},"node","scalar"),new Field("method",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3485:3495:body/2/0/1/tokenRef/capture/0"},"text","optional"),new Field("alias",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3511:3521:body/4/tokenRef/capture/0"},"text","scalar"));
    private static final Label[] K9 = new Label[]{Label.of("'import'"),Label.of("'as'"),Label.of("';'")};
    private static final Fields K10 = new Fields(new Field("head",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3599:3609:body/0/tokenRef/capture/0"},"text","scalar"),new Field("tail",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3622:3632:body/1/0/1/tokenRef/capture/0"},"text","list"));
    private static final Label[] K11 = new Label[]{Label.of("ClassNameParser")};
    private static final Fields K12 = new Fields(new Field("explicit",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3705:3707:body/0/0/0/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3738:3740:body/1/0/tokenRef/capture/0"},"text","optional"),new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3720:3729:body/0/1/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3751:3760:body/1/1/tokenRef/capture/0"},"text","scalar"));
    private static final Label[] K13 = new Label[]{Label.of("TypeRefParser")};
    private static final Fields K14 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3955:3965:body/2/tokenRef/capture/0"},"text","scalar"),new Field("type",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3974:3981:body/3/0/ruleRef/capture/0"},"node","optional"),new Field("onlyIfAbsent",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4004:4016:body/4/0/1/0/ruleRef/capture/0"},"node","optional"),new Field("value",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4033:4043:body/4/0/2/ruleRef/capture/0"},"mixed","optional"),new Field("description",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4059:4070:body/5/0/ruleRef/capture/0"},"text","optional"));
    private static final Label[] K15 = new Label[]{Label.of("'variable'"),Label.of("'var'"),Label.of("'$'"),Label.of("';'")};
    private static final Fields K16 = Fields.NONE;
    private static final Label[] K17 = new Label[]{Label.of("'description'"),Label.of("'='")};
    private static final Label[] K18 = new Label[]{Label.of("'if'"),Label.of("'not'"),Label.of("'exists'")};
    private static final Fields K19 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4280:4290:body/1/tokenRef/capture/0"},"text","scalar"),new Field("parameters",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4303:4322:body/3/0/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4341:4360:body/3/0/1/0/1/ruleRef/capture/0"},"node","list"));
    private static final Label[] K20 = new Label[]{Label.of("'@'"),Label.of("'('"),Label.of("')'")};
    private static final Fields K21 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4463:4473:body/0/tokenRef/capture/0"},"text","scalar"),new Field("value",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4484:4494:body/2/ruleRef/capture/0"},"mixed","scalar"));
    private static final Label[] K22 = new Label[]{Label.of("'='")};
    private static final Fields K23 = new Fields(new Field("type",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4630:4669:body/0/group/capture/0"},"text","scalar"),new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4676:4686:body/1/tokenRef/capture/0"},"text","scalar"),new Field("parameters",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4699:4715:body/3/0/ruleRef/capture/0"},"node","optional"),new Field("expression",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4738:4748:body/6/ruleRef/capture/0"},"mixed","scalar"));
    private static final Label[] K24 = new Label[]{Label.of("'('"),Label.of("')'"),Label.of("'{'"),Label.of("'}'")};
    private static final Fields K25 = new Fields(new Field("values",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4837:4852:body/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4867:4882:body/1/0/1/ruleRef/capture/0"},"node","list"));
    private static final Label[] K26 = new Label[]{Label.of("MethodParametersParser")};
    private static final Fields K27 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4971:4981:body/1/tokenRef/capture/0"},"text","scalar"),new Field("type",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4995:5027:body/2/0/1/group/capture/0"},"text","optional"));
    private static final Label[] K28 = new Label[]{Label.of("'$'")};
    private static final Label[] K29 = new Label[]{Label.of("'if'"),Label.of("'('"),Label.of("')'"),Label.of("'{'"),Label.of("'}'"),Label.of("'else'"),Label.of("'match'"),Label.of("'$'")};
    private static final Fields K30 = new Fields(new Field("items",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5636:5643:body/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5653:5660:body/1/0/0/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5668:5675:body/1/0/0/1/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5685:5695:body/1/0/1/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5711:5718:body/2/0/0/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5726:5733:body/2/0/0/1/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5743:5753:body/2/0/1/ruleRef/capture/0"},"mixed","list"));
    private static final Label[] K31 = new Label[]{Label.of("InfixParser")};
    private static final Label[] K32 = new Label[]{Label.of("'|'"),Label.of("'&'"),Label.of("'^'"),Label.of("'=='"),Label.of("'!='"),Label.of("'<='"),Label.of("'>='"),Label.of("'<'"),Label.of("'>'"),Label.of("'+'"),Label.of("'-'"),Label.of("'*'"),Label.of("'/'")};
    private static final Fields K33 = new Fields(new Field("candidates",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5978:6002:body/2/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6021:6045:body/3/0/1/group/capture/0"},"mixed","list"));
    private static final Label[] K34 = new Label[]{Label.of("'('"),Label.of("')'")};
    private static final Label[] K35 = new Label[]{Label.of("OperandParser")};
    private static final Fields K36 = new Fields(new Field("base",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6174:6181:body/0/ruleRef/capture/0"},"mixed","scalar"),new Field("suffixes",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6188:6194:body/1/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6207:6213:body/2/0/ruleRef/capture/0"},"mixed","list"));
    private static final Label[] K37 = new Label[]{Label.of("PostfixParser")};
    private static final Label[] K38 = new Label[]{Label.of("'['"),Label.of("':'"),Label.of("']'"),Label.of("'('"),Label.of("')'")};
    private static final Fields K39 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6339:6344:body/0/tokenRef/capture/0"},"text","scalar"));
    private static final Label[] K40 = new Label[]{Label.of("FieldParser")};
    private static final Fields K41 = new Fields(new Field("start",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6417:6427:body/1/0/ruleRef/capture/0"},"mixed","optional"),new Field("end",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6443:6453:body/3/0/ruleRef/capture/0"},"mixed","optional"),new Field("step",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6467:6477:body/4/0/1/ruleRef/capture/0"},"mixed","optional"));
    private static final Label[] K42 = new Label[]{Label.of("'['"),Label.of("':'"),Label.of("']'")};
    private static final Fields K43 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6554:6560:body/0/tokenRef/capture/0"},"text","scalar"),new Field("args",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6573:6597:body/2/0/0/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6610:6634:body/2/0/1/0/1/group/capture/0"},"mixed","list"));
    private static final Fields K44 = new Fields(new Field("text",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6854:6860:body/0/tokenRef/capture/0"},"text","scalar"));
    private static final Label[] K45 = new Label[]{Label.of("NumeralParser")};
    private static final Fields K46 = new Fields(new Field("text",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6913:6919:body/0/tokenRef/capture/0"},"text","scalar"));
    private static final Label[] K47 = new Label[]{Label.of("TextParser")};
    private static final Fields K48 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6990:7000:body/1/tokenRef/capture/0"},"text","scalar"),new Field("type",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7009:7016:body/2/0/ruleRef/capture/0"},"node","optional"));
    private static final Fields K49 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7107:7117:body/4/tokenRef/capture/0"},"text","scalar"));
    private static final Label[] K50 = new Label[]{Label.of("'('"),Label.of("'string'"),Label.of("'String'"),Label.of("')'"),Label.of("'$'")};
    private static final Fields K51 = new Fields(new Field("value",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7244:7254:body/1/ruleRef/capture/0"},"mixed","scalar"),new Field("thenExpr",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7268:7278:body/2/0/1/ruleRef/capture/0"},"mixed","optional"),new Field("elseExpr",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7293:7303:body/2/0/3/ruleRef/capture/0"},"mixed","optional"));
    private static final Fields K52 = new Fields(new Field("condition",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7396:7406:body/2/ruleRef/capture/0"},"mixed","scalar"),new Field("thenExpr",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7426:7436:body/5/ruleRef/capture/0"},"mixed","scalar"),new Field("elseExpr",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7462:7472:body/9/ruleRef/capture/0"},"mixed","scalar"));
    private static final Label[] K53 = new Label[]{Label.of("'if'"),Label.of("'('"),Label.of("')'"),Label.of("'{'"),Label.of("'}'"),Label.of("'else'")};
    private static final Fields K54 = new Fields(new Field("cases",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7610:7614:body/2/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7628:7632:body/3/0/1/ruleRef/capture/0"},"node","list"),new Field("defaultCase",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7648:7655:body/4/0/0/1/ruleRef/capture/0"},"node","optional"));
    private static final Label[] K55 = new Label[]{Label.of("'match'"),Label.of("'{'")};
    private static final Fields K56 = new Fields(new Field("condition",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7757:7767:body/0/ruleRef/capture/0"},"mixed","scalar"),new Field("value",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7784:7794:body/2/ruleRef/capture/0"},"mixed","scalar"));
    private static final Label[] K57 = new Label[]{Label.of("'->'")};
    private static final Fields K58 = new Fields(new Field("value",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7869:7879:body/2/ruleRef/capture/0"},"mixed","scalar"));
    private static final Label[] K59 = new Label[]{Label.of("'default'"),Label.of("'->'")};
    private static final Fields K60 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7988:7997:body/0/tokenRef/capture/0"},"text","scalar"),new Field("args",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8010:8034:body/2/0/0/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8047:8071:body/2/0/1/0/1/group/capture/0"},"mixed","list"));
    private static final Fields K61 = new Fields(new Field("text",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8251:8272:body/0/group/capture/0"},"text","scalar"));
    private static final Label[] K62 = new Label[]{Label.of("NameParser")};
    private static final Fields K63 = new Fields(new Field("type",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8398:8414:body/0/2/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8622:8631:body/1/3/tokenRef/capture/0"},"text","optional"),new Field("className",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8437:8446:body/0/4/0/0/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8664:8673:body/1/5/0/0/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8838:8847:body/2/2/0/0/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9008:9023:body/3/1/0/0/0/ruleRef/capture/0"},"node","optional"),new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8462:8472:body/0/4/0/0/2/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8481:8491:body/0/4/0/1/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8689:8699:body/1/5/0/0/2/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8708:8718:body/1/5/0/1/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8863:8873:body/2/2/0/0/2/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8882:8892:body/2/2/0/1/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9039:9049:body/3/1/0/0/2/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9058:9064:body/3/1/0/1/tokenRef/capture/0"},"text","scalar"),new Field("args",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8512:8536:body/0/6/0/0/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8549:8573:body/0/6/0/1/0/1/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8739:8763:body/1/7/0/0/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8776:8800:body/1/7/0/1/0/1/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8913:8937:body/2/4/0/0/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8950:8974:body/2/4/0/1/0/1/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9085:9109:body/3/3/0/0/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9122:9146:body/3/3/0/1/0/1/group/capture/0"},"mixed","list"));
    private static final Label[] K64 = new Label[]{Label.of("'external'"),Label.of("'('"),Label.of("')'"),Label.of("'returning'"),Label.of("'as'"),Label.of("':'")};
    private static final Fields K65 = new Fields(new Field("head",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9233:9239:body/0/tokenRef/capture/0"},"text","scalar"),new Field("tail",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9252:9262:body/1/0/1/tokenRef/capture/0"},"text","list"));
    private static final Label[] K66 = new Label[]{Label.of("CalleeClassNameParser")};
    private static final Fields K67 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9362:9372:body/1/tokenRef/capture/0"},"text","scalar"),new Field("args",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9385:9409:body/3/0/0/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9422:9446:body/3/0/1/0/1/group/capture/0"},"mixed","list"));
    private static final Label[] K68 = new Label[]{Label.of("'internal'"),Label.of("'('"),Label.of("')'")};
    private static final Fields K69 = new Fields(new Field("condition",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9564:9574:body/0/ruleRef/capture/0"},"mixed","scalar"),new Field("thenExpr",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9590:9600:body/2/ruleRef/capture/0"},"mixed","scalar"),new Field("elseExpr",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9615:9625:body/4/ruleRef/capture/0"},"mixed","scalar"));
    private static final Label[] K70 = new Label[]{Label.of("'?'"),Label.of("':'")};
    private static final String[] K71 = new String[]{};
    private static final boolean[] K72 = new boolean[]{};
    private static final Delimiters K73 = new Delimiters(false,new Delimiter("characters",null,null,new int[]{9,10,11,12,13,32},null,null),new Delimiter("lineComment","//",null,new int[]{},null,null),new Delimiter("blockComment","/*","*/",new int[]{},null,null));
    private static final Delimiters[] K74 = new Delimiters[]{K73,K73,K73,K73,K73,K73,K73};
    private static final Trivia K75 = new Trivia(K73,null,K74,null,null);
    private static final Call[] K76 = new Call[]{TinyExpressionNeutralParser::e1,TinyExpressionNeutralParser::e3,TinyExpressionNeutralParser::e5,TinyExpressionNeutralParser::e7,TinyExpressionNeutralParser::e9,TinyExpressionNeutralParser::e10,TinyExpressionNeutralParser::e12};
    private static final Label[] K77 = new Label[]{Label.of("Repeat")};
    private static final String[] K78 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3067:3076:body/0/0/ruleRef/capture/0"};
    private static final String[] K79 = new String[]{"codeBlocks"};
    private static final String[] K80 = new String[]{"consumedExtent"};
    private static final boolean[] K81 = new boolean[]{false};
    private static final Label[] K82 = new Label[]{Label.of("__CaptureSite")};
    private static final String[] K83 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3093:3110:body/1/0/ruleRef/capture/0"};
    private static final String[] K84 = new String[]{"imports"};
    private static final String[] K85 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3124:3143:body/2/0/ruleRef/capture/0"};
    private static final String[] K86 = new String[]{"declarations"};
    private static final Label[] K87 = new Label[]{Label.of("'$'"),Label.of("';'")};
    private static final String[] K88 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3166:3176:body/3/0/ruleRef/capture/0"};
    private static final String[] K89 = new String[]{"annotations"};
    private static final String[] K90 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3192:3202:body/4/ruleRef/capture/0"};
    private static final String[] K91 = new String[]{"expression"};
    private static final String[] K92 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3217:3234:body/5/0/ruleRef/capture/0"};
    private static final String[] K93 = new String[]{"methods"};
    private static final Label[] K94 = new Label[]{Label.of("EOFParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K95 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EOF,"",0,0,List.of())))))));
    private static final Label K96 = Label.of("EOFParser");
    private static final Delimiters[] K97 = new Delimiters[]{K73};
    private static final Trivia K98 = new Trivia(K73,null,K97,null,null);
    private static final Call[] K99 = new Call[]{TinyExpressionNeutralParser::e14};
    private static final String[] K100 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3308:3359:body/0/group/capture/0"};
    private static final String[] K101 = new String[]{"source"};
    private static final Label[] K102 = new Label[]{Label.of("CodeBlockGroup0Parser"),Label.of("__CaptureSite")};
    private static final Label[] K103 = new Label[]{Label.of("CodeBlockGroup0Parser")};
    private static final Call[] K104 = new Call[]{TinyExpressionNeutralParser::e16,TinyExpressionNeutralParser::e17};
    private static final Label[] K105 = new Label[]{Label.of("LONG_CODE_BLOCKParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K106 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BOL,"",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CAPTURE,"fence",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",4,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"`",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,":",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r\n",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\n",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BOL,"",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BACKREF,"fence",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EOL,"",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.ANY,"",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BOL,"",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BACKREF,"fence",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r\n",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\n",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EOF,"",0,0,List.of())))))))))))))))));
    private static final Label K107 = Label.of("LONG_CODE_BLOCKParser");
    private static final Delimiters[] K108 = new Delimiters[]{K73,K73,K73};
    private static final Trivia K109 = new Trivia(K73,null,K108,null,null);
    private static final Call[] K110 = new Call[]{TinyExpressionNeutralParser::e18,TinyExpressionNeutralParser::e19,TinyExpressionNeutralParser::e20};
    private static final Label[] K111 = new Label[]{Label.of("CODE_STARTParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K112 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BOL,"",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"```",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,":",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r\n",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\n",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EOF,"",0,0,List.of())))))))))))))))));
    private static final Label K113 = Label.of("CODE_STARTParser");
    private static final Label[] K114 = new Label[]{Label.of("CODE_BODYParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K115 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"```",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.ANY,"",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LOOK,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"```",0,0,List.of())))))))))))))))))));
    private static final Label K116 = Label.of("CODE_BODYParser");
    private static final Label[] K117 = new Label[]{Label.of("CODE_ENDParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K118 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BOL,"",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"```",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r\n",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\n",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EOF,"",0,0,List.of())))))))))))))))));
    private static final Label K119 = Label.of("CODE_ENDParser");
    private static final Delimiters[] K120 = new Delimiters[]{K73,K73,K73,K73,K73,K73};
    private static final Trivia K121 = new Trivia(K73,null,K120,null,null);
    private static final Call[] K122 = new Call[]{TinyExpressionNeutralParser::e22,TinyExpressionNeutralParser::e23,TinyExpressionNeutralParser::e24,TinyExpressionNeutralParser::e28,TinyExpressionNeutralParser::e29,TinyExpressionNeutralParser::e30};
    private static final Label[] K123 = new Label[]{Label.of("'import'")};
    private static final Label K124 = Label.of("'import'");
    private static final String[] K125 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3458:3467:body/1/ruleRef/capture/0"};
    private static final String[] K126 = new String[]{"className"};
    private static final Label[] K127 = new Label[]{Label.of("'#'")};
    private static final Delimiters[] K128 = new Delimiters[]{K73,K73};
    private static final Trivia K129 = new Trivia(K73,null,K128,null,null);
    private static final Call[] K130 = new Call[]{TinyExpressionNeutralParser::e26,TinyExpressionNeutralParser::e27};
    private static final Label K131 = Label.of("'#'");
    private static final String[] K132 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3485:3495:body/2/0/1/tokenRef/capture/0"};
    private static final String[] K133 = new String[]{"method"};
    private static final Label[] K134 = new Label[]{Label.of("IDENTIFIERParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K135 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))))))))));
    private static final Label K136 = Label.of("IDENTIFIERParser");
    private static final Label[] K137 = new Label[]{Label.of("'as'")};
    private static final Label K138 = Label.of("'as'");
    private static final String[] K139 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3511:3521:body/4/tokenRef/capture/0"};
    private static final String[] K140 = new String[]{"alias"};
    private static final Label[] K141 = new Label[]{Label.of("';'")};
    private static final Label K142 = Label.of("';'");
    private static final Call[] K143 = new Call[]{TinyExpressionNeutralParser::e32,TinyExpressionNeutralParser::e33};
    private static final String[] K144 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3599:3609:body/0/tokenRef/capture/0"};
    private static final String[] K145 = new String[]{"head"};
    private static final Label[] K146 = new Label[]{Label.of("'.'")};
    private static final Call[] K147 = new Call[]{TinyExpressionNeutralParser::e35,TinyExpressionNeutralParser::e36};
    private static final Label K148 = Label.of("'.'");
    private static final String[] K149 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3622:3632:body/1/0/1/tokenRef/capture/0"};
    private static final String[] K150 = new String[]{"tail"};
    private static final Call[] K151 = new Call[]{TinyExpressionNeutralParser::e38,TinyExpressionNeutralParser::e42};
    private static final Call[] K152 = new Call[]{TinyExpressionNeutralParser::e39,TinyExpressionNeutralParser::e41};
    private static final Label[] K153 = new Label[]{Label.of("Optional")};
    private static final String[] K154 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3705:3707:body/0/0/0/tokenRef/capture/0"};
    private static final String[] K155 = new String[]{"explicit"};
    private static final Label[] K156 = new Label[]{Label.of("ASParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K157 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"as",0,0,List.of())))))));
    private static final Label K158 = Label.of("ASParser");
    private static final String[] K159 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3720:3729:body/0/1/tokenRef/capture/0"};
    private static final String[] K160 = new String[]{"name"};
    private static final Label[] K161 = new Label[]{Label.of("TYPE_WORDParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K162 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"number",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"Number",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"float",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"Float",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"string",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"String",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"boolean",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"Boolean",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"object",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"Object",0,0,List.of())))))));
    private static final Label K163 = Label.of("TYPE_WORDParser");
    private static final Call[] K164 = new Call[]{TinyExpressionNeutralParser::e43,TinyExpressionNeutralParser::e44};
    private static final String[] K165 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3738:3740:body/1/0/tokenRef/capture/0"};
    private static final String[] K166 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3751:3760:body/1/1/tokenRef/capture/0"};
    private static final Label[] K167 = new Label[]{Label.of("USER_TYPEParser"),Label.of("__CaptureSite")};
    private static final Label K168 = Label.of("USER_TYPEParser");
    private static final Call[] K169 = new Call[]{TinyExpressionNeutralParser::e46,TinyExpressionNeutralParser::e50,TinyExpressionNeutralParser::e51,TinyExpressionNeutralParser::e52,TinyExpressionNeutralParser::e54,TinyExpressionNeutralParser::e60,TinyExpressionNeutralParser::e62};
    private static final Label[] K170 = new Label[]{Label.of("'variable'"),Label.of("'var'")};
    private static final Call[] K171 = new Call[]{TinyExpressionNeutralParser::e48,TinyExpressionNeutralParser::e49};
    private static final Label[] K172 = new Label[]{Label.of("'variable'")};
    private static final Label K173 = Label.of("'variable'");
    private static final Label[] K174 = new Label[]{Label.of("'var'")};
    private static final Label K175 = Label.of("'var'");
    private static final Label K176 = Label.of("'$'");
    private static final String[] K177 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3955:3965:body/2/tokenRef/capture/0"};
    private static final String[] K178 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3974:3981:body/3/0/ruleRef/capture/0"};
    private static final String[] K179 = new String[]{"type"};
    private static final Label[] K180 = new Label[]{Label.of("'set'")};
    private static final Call[] K181 = new Call[]{TinyExpressionNeutralParser::e56,TinyExpressionNeutralParser::e57,TinyExpressionNeutralParser::e59};
    private static final Label K182 = Label.of("'set'");
    private static final String[] K183 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4004:4016:body/4/0/1/0/ruleRef/capture/0"};
    private static final String[] K184 = new String[]{"onlyIfAbsent"};
    private static final String[] K185 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4033:4043:body/4/0/2/ruleRef/capture/0"};
    private static final String[] K186 = new String[]{"value"};
    private static final String[] K187 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4059:4070:body/5/0/ruleRef/capture/0"};
    private static final String[] K188 = new String[]{"description"};
    private static final Call[] K189 = new Call[]{TinyExpressionNeutralParser::e64,TinyExpressionNeutralParser::e65,TinyExpressionNeutralParser::e66};
    private static final Label[] K190 = new Label[]{Label.of("'description'")};
    private static final Label K191 = Label.of("'description'");
    private static final Label K192 = Label.of("'='");
    private static final Label[] K193 = new Label[]{Label.of("STRINGParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K194 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\"",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\\",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.ANY,"",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EXCEPT,"\"\\",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\"",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"'",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\\",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.ANY,"",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EXCEPT,"'\\",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"'",0,0,List.of())))))))))))));
    private static final Label K195 = Label.of("STRINGParser");
    private static final Call[] K196 = new Call[]{TinyExpressionNeutralParser::e68,TinyExpressionNeutralParser::e69,TinyExpressionNeutralParser::e70};
    private static final Label[] K197 = new Label[]{Label.of("'if'")};
    private static final Label K198 = Label.of("'if'");
    private static final Label[] K199 = new Label[]{Label.of("'not'")};
    private static final Label K200 = Label.of("'not'");
    private static final Label[] K201 = new Label[]{Label.of("'exists'")};
    private static final Label K202 = Label.of("'exists'");
    private static final Delimiters[] K203 = new Delimiters[]{K73,K73,K73,K73,K73};
    private static final Trivia K204 = new Trivia(K73,null,K203,null,null);
    private static final Call[] K205 = new Call[]{TinyExpressionNeutralParser::e72,TinyExpressionNeutralParser::e73,TinyExpressionNeutralParser::e74,TinyExpressionNeutralParser::e75,TinyExpressionNeutralParser::e82};
    private static final Label[] K206 = new Label[]{Label.of("'@'")};
    private static final Label K207 = Label.of("'@'");
    private static final String[] K208 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4280:4290:body/1/tokenRef/capture/0"};
    private static final Label[] K209 = new Label[]{Label.of("'('")};
    private static final Label K210 = Label.of("'('");
    private static final Call[] K211 = new Call[]{TinyExpressionNeutralParser::e77,TinyExpressionNeutralParser::e78};
    private static final String[] K212 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4303:4322:body/3/0/0/ruleRef/capture/0"};
    private static final String[] K213 = new String[]{"parameters"};
    private static final Label[] K214 = new Label[]{Label.of("','")};
    private static final Call[] K215 = new Call[]{TinyExpressionNeutralParser::e80,TinyExpressionNeutralParser::e81};
    private static final Label K216 = Label.of("','");
    private static final String[] K217 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4341:4360:body/3/0/1/0/1/ruleRef/capture/0"};
    private static final Label[] K218 = new Label[]{Label.of("')'")};
    private static final Label K219 = Label.of("')'");
    private static final Call[] K220 = new Call[]{TinyExpressionNeutralParser::e84,TinyExpressionNeutralParser::e85,TinyExpressionNeutralParser::e86};
    private static final String[] K221 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4463:4473:body/0/tokenRef/capture/0"};
    private static final String[] K222 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4484:4494:body/2/ruleRef/capture/0"};
    private static final Delimiters[] K223 = new Delimiters[]{K73,K73,K73,K73,K73,K73,K73,K73};
    private static final Trivia K224 = new Trivia(K73,null,K223,null,null);
    private static final Call[] K225 = new Call[]{TinyExpressionNeutralParser::e88,TinyExpressionNeutralParser::e92,TinyExpressionNeutralParser::e93,TinyExpressionNeutralParser::e94,TinyExpressionNeutralParser::e96,TinyExpressionNeutralParser::e97,TinyExpressionNeutralParser::e98,TinyExpressionNeutralParser::e99};
    private static final String[] K226 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4630:4669:body/0/group/capture/0"};
    private static final Label[] K227 = new Label[]{Label.of("MethodDeclarationGroup0Parser"),Label.of("__CaptureSite")};
    private static final Label[] K228 = new Label[]{Label.of("MethodDeclarationGroup0Parser")};
    private static final Call[] K229 = new Call[]{TinyExpressionNeutralParser::e90,TinyExpressionNeutralParser::e91};
    private static final Label[] K230 = new Label[]{Label.of("RETURN_TYPE_WORDParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K231 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"number",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"float",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"string",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"boolean",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"object",0,0,List.of()))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))));
    private static final Label K232 = Label.of("RETURN_TYPE_WORDParser");
    private static final Label[] K233 = new Label[]{Label.of("METHOD_USER_TYPEParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K234 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LOOK,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",1,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL," ",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\t",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\n",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL," ",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\t",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\n",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"(",0,0,List.of())))))))))))));
    private static final Label K235 = Label.of("METHOD_USER_TYPEParser");
    private static final String[] K236 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4676:4686:body/1/tokenRef/capture/0"};
    private static final String[] K237 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4699:4715:body/3/0/ruleRef/capture/0"};
    private static final Label[] K238 = new Label[]{Label.of("'{'")};
    private static final Label K239 = Label.of("'{'");
    private static final String[] K240 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4738:4748:body/6/ruleRef/capture/0"};
    private static final Label[] K241 = new Label[]{Label.of("'}'")};
    private static final Label K242 = Label.of("'}'");
    private static final Call[] K243 = new Call[]{TinyExpressionNeutralParser::e101,TinyExpressionNeutralParser::e102};
    private static final String[] K244 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4837:4852:body/0/ruleRef/capture/0"};
    private static final String[] K245 = new String[]{"values"};
    private static final Call[] K246 = new Call[]{TinyExpressionNeutralParser::e104,TinyExpressionNeutralParser::e105};
    private static final String[] K247 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4867:4882:body/1/0/1/ruleRef/capture/0"};
    private static final Call[] K248 = new Call[]{TinyExpressionNeutralParser::e107,TinyExpressionNeutralParser::e108,TinyExpressionNeutralParser::e109};
    private static final String[] K249 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4971:4981:body/1/tokenRef/capture/0"};
    private static final Call[] K250 = new Call[]{TinyExpressionNeutralParser::e111,TinyExpressionNeutralParser::e112};
    private static final String[] K251 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4995:5027:body/2/0/1/group/capture/0"};
    private static final Label[] K252 = new Label[]{Label.of("MethodParameterGroup0Parser"),Label.of("__CaptureSite")};
    private static final Label[] K253 = new Label[]{Label.of("MethodParameterGroup0Parser")};
    private static final Call[] K254 = new Call[]{TinyExpressionNeutralParser::e114,TinyExpressionNeutralParser::e115};
    private static final Label[] K255 = new Label[]{Label.of("USER_TYPEParser")};
    private static final int[] K256 = new int[]{9,13,32,32,47,47,105,105};
    private static final Label[] K257 = new Label[]{null,Label.of("'if'"),Label.of("'('"),Label.of("')'"),Label.of("'{'"),Label.of("'}'"),Label.of("'else'")};
    private static final int[] K258 = new int[]{29};
    private static final Guard K259 = new Guard(K256,K257,K73,K258,1);
    private static final int[] K260 = new int[]{9,13,32,32,47,47,109,109};
    private static final Label[] K261 = new Label[]{null,Label.of("'match'"),Label.of("'{'")};
    private static final int[] K262 = new int[]{30};
    private static final Guard K263 = new Guard(K260,K261,K73,K262,1);
    private static final int[] K264 = new int[]{9,13,32,32,47,47,101,101};
    private static final Label[] K265 = new Label[]{null,Label.of("'external'"),Label.of("':'"),Label.of("'('"),Label.of("')'"),Label.of("'returning'"),Label.of("'as'")};
    private static final int[] K266 = new int[]{35};
    private static final Guard K267 = new Guard(K264,K265,K73,K266,1);
    private static final int[] K268 = new int[]{9,13,32,32,47,47,99,99,105,105};
    private static final Label[] K269 = new Label[]{null,Label.of("'call'"),Label.of("'internal'"),Label.of("'('"),Label.of("')'")};
    private static final int[] K270 = new int[]{37};
    private static final Guard K271 = new Guard(K268,K269,K73,K270,1);
    private static final int[] K272 = new int[]{9,13,32,32,36,36,47,47};
    private static final Label[] K273 = new Label[]{null,Label.of("'$'")};
    private static final int[] K274 = new int[]{26};
    private static final Guard K275 = new Guard(K272,K273,K73,K274,1);
    private static final int[] K276 = new int[]{9,13,32,32,40,40,47,47};
    private static final Label[] K277 = new Label[]{null,Label.of("'('"),Label.of("'string'"),Label.of("'String'"),Label.of("')'"),Label.of("'$'")};
    private static final int[] K278 = new int[]{27};
    private static final Guard K279 = new Guard(K276,K277,K73,K278,1);
    private static final Label[] K280 = new Label[]{null,Label.of("'('"),Label.of("')'")};
    private static final int[] K281 = new int[]{28};
    private static final Guard K282 = new Guard(K276,K280,K73,K281,1);
    private static final Guard[] K283 = new Guard[]{null,null,K259,K263,K267,K271,null,null,K275,K279,K282,null,null};
    private static final Call[] K284 = new Call[]{TinyExpressionNeutralParser::e117,TinyExpressionNeutralParser::e118,TinyExpressionNeutralParser::e119,TinyExpressionNeutralParser::e120,TinyExpressionNeutralParser::e121,TinyExpressionNeutralParser::e122,TinyExpressionNeutralParser::e123,TinyExpressionNeutralParser::e124,TinyExpressionNeutralParser::e125,TinyExpressionNeutralParser::e126,TinyExpressionNeutralParser::e127,TinyExpressionNeutralParser::e128,TinyExpressionNeutralParser::e129};
    private static final Call[] K285 = new Call[]{TinyExpressionNeutralParser::e131,TinyExpressionNeutralParser::e132,TinyExpressionNeutralParser::e138};
    private static final String[] K286 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5636:5643:body/0/ruleRef/capture/0"};
    private static final String[] K287 = new String[]{"items"};
    private static final Label[] K288 = new Label[]{Label.of("InfixGroup0Parser")};
    private static final int[] K289 = new int[]{9,13,32,33,38,38,42,43,45,45,47,47,60,62,94,94,124,124};
    private static final Label[] K290 = new Label[]{null,Label.of("'|'"),Label.of("'&'"),Label.of("'^'"),Label.of("'=='"),Label.of("'!='"),Label.of("'<='"),Label.of("'>='"),Label.of("'<'"),Label.of("'>'"),Label.of("'+'"),Label.of("'-'"),Label.of("'*'"),Label.of("'/'")};
    private static final int[] K291 = new int[]{15};
    private static final Guard K292 = new Guard(K289,K290,K73,K291,1);
    private static final Guard[] K293 = new Guard[]{K292,null};
    private static final Call[] K294 = new Call[]{TinyExpressionNeutralParser::e134,TinyExpressionNeutralParser::e137};
    private static final Call[] K295 = new Call[]{TinyExpressionNeutralParser::e135,TinyExpressionNeutralParser::e136};
    private static final String[] K296 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5653:5660:body/1/0/0/0/ruleRef/capture/0"};
    private static final String[] K297 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5668:5675:body/1/0/0/1/ruleRef/capture/0"};
    private static final String[] K298 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5685:5695:body/1/0/1/ruleRef/capture/0"};
    private static final Label[] K299 = new Label[]{Label.of("InfixRepeat0Parser")};
    private static final Call[] K300 = new Call[]{TinyExpressionNeutralParser::e140,TinyExpressionNeutralParser::e143};
    private static final Call[] K301 = new Call[]{TinyExpressionNeutralParser::e141,TinyExpressionNeutralParser::e142};
    private static final String[] K302 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5711:5718:body/2/0/0/0/ruleRef/capture/0"};
    private static final String[] K303 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5726:5733:body/2/0/0/1/ruleRef/capture/0"};
    private static final String[] K304 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5743:5753:body/2/0/1/ruleRef/capture/0"};
    private static final Call[] K305 = new Call[]{TinyExpressionNeutralParser::e145,TinyExpressionNeutralParser::e146,TinyExpressionNeutralParser::e147,TinyExpressionNeutralParser::e148,TinyExpressionNeutralParser::e149,TinyExpressionNeutralParser::e150,TinyExpressionNeutralParser::e151,TinyExpressionNeutralParser::e152,TinyExpressionNeutralParser::e153,TinyExpressionNeutralParser::e154,TinyExpressionNeutralParser::e155,TinyExpressionNeutralParser::e156,TinyExpressionNeutralParser::e157};
    private static final Label[] K306 = new Label[]{Label.of("'|'")};
    private static final Label K307 = Label.of("'|'");
    private static final Label[] K308 = new Label[]{Label.of("'&'")};
    private static final Label K309 = Label.of("'&'");
    private static final Label[] K310 = new Label[]{Label.of("'^'")};
    private static final Label K311 = Label.of("'^'");
    private static final Label[] K312 = new Label[]{Label.of("'=='")};
    private static final Label K313 = Label.of("'=='");
    private static final Label[] K314 = new Label[]{Label.of("'!='")};
    private static final Label K315 = Label.of("'!='");
    private static final Label[] K316 = new Label[]{Label.of("'<='")};
    private static final Label K317 = Label.of("'<='");
    private static final Label[] K318 = new Label[]{Label.of("'>='")};
    private static final Label K319 = Label.of("'>='");
    private static final Label[] K320 = new Label[]{Label.of("'<'")};
    private static final Label K321 = Label.of("'<'");
    private static final Label[] K322 = new Label[]{Label.of("'>'")};
    private static final Label K323 = Label.of("'>'");
    private static final Label[] K324 = new Label[]{Label.of("'+'")};
    private static final Label K325 = Label.of("'+'");
    private static final Label[] K326 = new Label[]{Label.of("'-'")};
    private static final Label K327 = Label.of("'-'");
    private static final Label[] K328 = new Label[]{Label.of("'*'")};
    private static final Label K329 = Label.of("'*'");
    private static final Label[] K330 = new Label[]{Label.of("'/'")};
    private static final Label K331 = Label.of("'/'");
    private static final Call[] K332 = new Call[]{TinyExpressionNeutralParser::e159,TinyExpressionNeutralParser::e160,TinyExpressionNeutralParser::e161,TinyExpressionNeutralParser::e165,TinyExpressionNeutralParser::e172};
    private static final Label[] K333 = new Label[]{Label.of("INParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K334 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".in",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))));
    private static final Label K335 = Label.of("INParser");
    private static final String[] K336 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5978:6002:body/2/group/capture/0"};
    private static final String[] K337 = new String[]{"candidates"};
    private static final Label[] K338 = new Label[]{Label.of("'?'"),Label.of("':'"),Label.of("__CaptureSite")};
    private static final Call[] K339 = new Call[]{TinyExpressionNeutralParser::e163,TinyExpressionNeutralParser::e164};
    private static final Call[] K340 = new Call[]{TinyExpressionNeutralParser::e167,TinyExpressionNeutralParser::e168};
    private static final String[] K341 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6021:6045:body/3/0/1/group/capture/0"};
    private static final Call[] K342 = new Call[]{TinyExpressionNeutralParser::e170,TinyExpressionNeutralParser::e171};
    private static final Call[] K343 = new Call[]{TinyExpressionNeutralParser::e174,TinyExpressionNeutralParser::e175};
    private static final Call[] K344 = new Call[]{TinyExpressionNeutralParser::e177,TinyExpressionNeutralParser::e178,TinyExpressionNeutralParser::e179};
    private static final String[] K345 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6174:6181:body/0/ruleRef/capture/0"};
    private static final String[] K346 = new String[]{"base"};
    private static final String[] K347 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6188:6194:body/1/ruleRef/capture/0"};
    private static final String[] K348 = new String[]{"suffixes"};
    private static final String[] K349 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6207:6213:body/2/0/ruleRef/capture/0"};
    private static final int[] K350 = new int[]{9,13,32,32,47,47,91,91};
    private static final Label[] K351 = new Label[]{null,Label.of("'['"),Label.of("':'"),Label.of("']'")};
    private static final int[] K352 = new int[]{21};
    private static final Guard K353 = new Guard(K350,K351,K73,K352,1);
    private static final Guard[] K354 = new Guard[]{K353,null,null};
    private static final Call[] K355 = new Call[]{TinyExpressionNeutralParser::e182,TinyExpressionNeutralParser::e183,TinyExpressionNeutralParser::e184};
    private static final Call[] K356 = new Call[]{TinyExpressionNeutralParser::e186};
    private static final String[] K357 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6339:6344:body/0/tokenRef/capture/0"};
    private static final Label[] K358 = new Label[]{Label.of("FIELDParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K359 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".in",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL," ",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\t",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\n",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"(",0,0,List.of())))))))))))));
    private static final Label K360 = Label.of("FIELDParser");
    private static final Call[] K361 = new Call[]{TinyExpressionNeutralParser::e188,TinyExpressionNeutralParser::e189,TinyExpressionNeutralParser::e191,TinyExpressionNeutralParser::e192,TinyExpressionNeutralParser::e194,TinyExpressionNeutralParser::e198};
    private static final Label[] K362 = new Label[]{Label.of("'['")};
    private static final Label K363 = Label.of("'['");
    private static final String[] K364 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6417:6427:body/1/0/ruleRef/capture/0"};
    private static final String[] K365 = new String[]{"start"};
    private static final Label[] K366 = new Label[]{Label.of("':'")};
    private static final Label K367 = Label.of("':'");
    private static final String[] K368 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6443:6453:body/3/0/ruleRef/capture/0"};
    private static final String[] K369 = new String[]{"end"};
    private static final Call[] K370 = new Call[]{TinyExpressionNeutralParser::e196,TinyExpressionNeutralParser::e197};
    private static final String[] K371 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6467:6477:body/4/0/1/ruleRef/capture/0"};
    private static final String[] K372 = new String[]{"step"};
    private static final Label[] K373 = new Label[]{Label.of("']'")};
    private static final Label K374 = Label.of("']'");
    private static final Delimiters[] K375 = new Delimiters[]{K73,K73,K73,K73};
    private static final Trivia K376 = new Trivia(K73,null,K375,null,null);
    private static final Call[] K377 = new Call[]{TinyExpressionNeutralParser::e200,TinyExpressionNeutralParser::e201,TinyExpressionNeutralParser::e202,TinyExpressionNeutralParser::e215};
    private static final String[] K378 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6554:6560:body/0/tokenRef/capture/0"};
    private static final Label[] K379 = new Label[]{Label.of("MEMBERParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K380 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".in",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))))))))));
    private static final Label K381 = Label.of("MEMBERParser");
    private static final Call[] K382 = new Call[]{TinyExpressionNeutralParser::e204,TinyExpressionNeutralParser::e208};
    private static final String[] K383 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6573:6597:body/2/0/0/group/capture/0"};
    private static final String[] K384 = new String[]{"args"};
    private static final Call[] K385 = new Call[]{TinyExpressionNeutralParser::e206,TinyExpressionNeutralParser::e207};
    private static final Call[] K386 = new Call[]{TinyExpressionNeutralParser::e210,TinyExpressionNeutralParser::e211};
    private static final String[] K387 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6610:6634:body/2/0/1/0/1/group/capture/0"};
    private static final Call[] K388 = new Call[]{TinyExpressionNeutralParser::e213,TinyExpressionNeutralParser::e214};
    private static final Guard[] K389 = new Guard[]{K259,K263,K267,K271,null,null,K275,K279,K282,null,null};
    private static final Call[] K390 = new Call[]{TinyExpressionNeutralParser::e217,TinyExpressionNeutralParser::e218,TinyExpressionNeutralParser::e219,TinyExpressionNeutralParser::e220,TinyExpressionNeutralParser::e221,TinyExpressionNeutralParser::e222,TinyExpressionNeutralParser::e223,TinyExpressionNeutralParser::e224,TinyExpressionNeutralParser::e225,TinyExpressionNeutralParser::e226,TinyExpressionNeutralParser::e227};
    private static final Call[] K391 = new Call[]{TinyExpressionNeutralParser::e229};
    private static final String[] K392 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6854:6860:body/0/tokenRef/capture/0"};
    private static final String[] K393 = new String[]{"text"};
    private static final Label[] K394 = new Label[]{Label.of("NUMBERParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K395 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"+",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"-",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",1,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",1,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",1,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"e",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"E",0,0,List.of()))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"+",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"-",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",1,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))))))))))));
    private static final Label K396 = Label.of("NUMBERParser");
    private static final Call[] K397 = new Call[]{TinyExpressionNeutralParser::e231};
    private static final String[] K398 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6913:6919:body/0/tokenRef/capture/0"};
    private static final Label[] K399 = new Label[]{Label.of("STRINGParser"),Label.of("__CaptureSite")};
    private static final Call[] K400 = new Call[]{TinyExpressionNeutralParser::e233,TinyExpressionNeutralParser::e234,TinyExpressionNeutralParser::e235};
    private static final String[] K401 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6990:7000:body/1/tokenRef/capture/0"};
    private static final String[] K402 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7009:7016:body/2/0/ruleRef/capture/0"};
    private static final Call[] K403 = new Call[]{TinyExpressionNeutralParser::e238,TinyExpressionNeutralParser::e239,TinyExpressionNeutralParser::e243,TinyExpressionNeutralParser::e244,TinyExpressionNeutralParser::e245};
    private static final Label[] K404 = new Label[]{Label.of("'string'"),Label.of("'String'")};
    private static final Call[] K405 = new Call[]{TinyExpressionNeutralParser::e241,TinyExpressionNeutralParser::e242};
    private static final Label[] K406 = new Label[]{Label.of("'string'")};
    private static final Label K407 = Label.of("'string'");
    private static final Label[] K408 = new Label[]{Label.of("'String'")};
    private static final Label K409 = Label.of("'String'");
    private static final String[] K410 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7107:7117:body/4/tokenRef/capture/0"};
    private static final Call[] K411 = new Call[]{TinyExpressionNeutralParser::e247,TinyExpressionNeutralParser::e248,TinyExpressionNeutralParser::e249,TinyExpressionNeutralParser::e255};
    private static final String[] K412 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7244:7254:body/1/ruleRef/capture/0"};
    private static final Call[] K413 = new Call[]{TinyExpressionNeutralParser::e251,TinyExpressionNeutralParser::e252,TinyExpressionNeutralParser::e253,TinyExpressionNeutralParser::e254};
    private static final Label[] K414 = new Label[]{Label.of("'?'")};
    private static final Label K415 = Label.of("'?'");
    private static final String[] K416 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7268:7278:body/2/0/1/ruleRef/capture/0"};
    private static final String[] K417 = new String[]{"thenExpr"};
    private static final String[] K418 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7293:7303:body/2/0/3/ruleRef/capture/0"};
    private static final String[] K419 = new String[]{"elseExpr"};
    private static final Delimiters[] K420 = new Delimiters[]{K73,K73,K73,K73,K73,K73,K73,K73,K73,K73,K73};
    private static final Trivia K421 = new Trivia(K73,null,K420,null,null);
    private static final Call[] K422 = new Call[]{TinyExpressionNeutralParser::e257,TinyExpressionNeutralParser::e258,TinyExpressionNeutralParser::e259,TinyExpressionNeutralParser::e260,TinyExpressionNeutralParser::e261,TinyExpressionNeutralParser::e262,TinyExpressionNeutralParser::e263,TinyExpressionNeutralParser::e264,TinyExpressionNeutralParser::e265,TinyExpressionNeutralParser::e266,TinyExpressionNeutralParser::e267};
    private static final String[] K423 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7396:7406:body/2/ruleRef/capture/0"};
    private static final String[] K424 = new String[]{"condition"};
    private static final String[] K425 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7426:7436:body/5/ruleRef/capture/0"};
    private static final Label[] K426 = new Label[]{Label.of("'else'")};
    private static final Label K427 = Label.of("'else'");
    private static final String[] K428 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7462:7472:body/9/ruleRef/capture/0"};
    private static final Call[] K429 = new Call[]{TinyExpressionNeutralParser::e269,TinyExpressionNeutralParser::e270,TinyExpressionNeutralParser::e271,TinyExpressionNeutralParser::e272,TinyExpressionNeutralParser::e276};
    private static final Label[] K430 = new Label[]{Label.of("'match'")};
    private static final Label K431 = Label.of("'match'");
    private static final String[] K432 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7610:7614:body/2/ruleRef/capture/0"};
    private static final String[] K433 = new String[]{"cases"};
    private static final Call[] K434 = new Call[]{TinyExpressionNeutralParser::e274,TinyExpressionNeutralParser::e275};
    private static final String[] K435 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7628:7632:body/3/0/1/ruleRef/capture/0"};
    private static final Label[] K436 = new Label[]{Label.of("','"),Label.of("'}'")};
    private static final int[] K437 = new int[]{9,13,32,32,44,44,47,47};
    private static final Label[] K438 = new Label[]{null,Label.of("','"),Label.of("'}'")};
    private static final int[] K439 = new int[]{};
    private static final Guard K440 = new Guard(K437,K438,K73,K439,0);
    private static final Guard[] K441 = new Guard[]{K440,null};
    private static final Call[] K442 = new Call[]{TinyExpressionNeutralParser::e278,TinyExpressionNeutralParser::e282};
    private static final Call[] K443 = new Call[]{TinyExpressionNeutralParser::e279,TinyExpressionNeutralParser::e280,TinyExpressionNeutralParser::e281};
    private static final String[] K444 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7648:7655:body/4/0/0/1/ruleRef/capture/0"};
    private static final String[] K445 = new String[]{"defaultCase"};
    private static final Label[] K446 = new Label[]{Label.of("MATCH_ENDParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K447 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"}",0,0,List.of())))))));
    private static final Label K448 = Label.of("MATCH_ENDParser");
    private static final Call[] K449 = new Call[]{TinyExpressionNeutralParser::e284,TinyExpressionNeutralParser::e285,TinyExpressionNeutralParser::e286};
    private static final String[] K450 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7757:7767:body/0/ruleRef/capture/0"};
    private static final Label K451 = Label.of("'->'");
    private static final String[] K452 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7784:7794:body/2/ruleRef/capture/0"};
    private static final Call[] K453 = new Call[]{TinyExpressionNeutralParser::e288,TinyExpressionNeutralParser::e289,TinyExpressionNeutralParser::e290};
    private static final Label[] K454 = new Label[]{Label.of("'default'")};
    private static final Label K455 = Label.of("'default'");
    private static final String[] K456 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7869:7879:body/2/ruleRef/capture/0"};
    private static final Call[] K457 = new Call[]{TinyExpressionNeutralParser::e292,TinyExpressionNeutralParser::e293,TinyExpressionNeutralParser::e294,TinyExpressionNeutralParser::e307};
    private static final String[] K458 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7988:7997:body/0/tokenRef/capture/0"};
    private static final Label[] K459 = new Label[]{Label.of("BARE_NAMEParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K460 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"default",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"if",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"else",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"match",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"external",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"call",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"internal",0,0,List.of()))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))))))))));
    private static final Label K461 = Label.of("BARE_NAMEParser");
    private static final Call[] K462 = new Call[]{TinyExpressionNeutralParser::e296,TinyExpressionNeutralParser::e300};
    private static final String[] K463 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8010:8034:body/2/0/0/group/capture/0"};
    private static final Call[] K464 = new Call[]{TinyExpressionNeutralParser::e298,TinyExpressionNeutralParser::e299};
    private static final Call[] K465 = new Call[]{TinyExpressionNeutralParser::e302,TinyExpressionNeutralParser::e303};
    private static final String[] K466 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8047:8071:body/2/0/1/0/1/group/capture/0"};
    private static final Call[] K467 = new Call[]{TinyExpressionNeutralParser::e305,TinyExpressionNeutralParser::e306};
    private static final Call[] K468 = new Call[]{TinyExpressionNeutralParser::e309};
    private static final String[] K469 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8251:8272:body/0/group/capture/0"};
    private static final Label[] K470 = new Label[]{Label.of("NameGroup0Parser"),Label.of("__CaptureSite")};
    private static final Label[] K471 = new Label[]{Label.of("NameGroup0Parser")};
    private static final Call[] K472 = new Call[]{TinyExpressionNeutralParser::e311,TinyExpressionNeutralParser::e312};
    private static final Label[] K473 = new Label[]{Label.of("TRUTHParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K474 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"true",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"false",0,0,List.of())))))));
    private static final Label K475 = Label.of("TRUTHParser");
    private static final Label[] K476 = new Label[]{Label.of("BARE_NAMEParser")};
    private static final Label[] K477 = new Label[]{null,Label.of("'external'"),Label.of("':'"),Label.of("'('"),Label.of("')'")};
    private static final Guard K478 = new Guard(K264,K477,K73,K439,0);
    private static final Label[] K479 = new Label[]{null,Label.of("'external'"),Label.of("'returning'"),Label.of("'as'"),Label.of("':'"),Label.of("'('"),Label.of("')'")};
    private static final Guard K480 = new Guard(K264,K479,K73,K439,0);
    private static final Label[] K481 = new Label[]{null,Label.of("'external'"),Label.of("'('"),Label.of("')'")};
    private static final Guard K482 = new Guard(K264,K481,K73,K439,0);
    private static final Guard[] K483 = new Guard[]{K478,K480,K478,K482};
    private static final Call[] K484 = new Call[]{TinyExpressionNeutralParser::e314,TinyExpressionNeutralParser::e346,TinyExpressionNeutralParser::e375,TinyExpressionNeutralParser::e400};
    private static final Label[] K485 = new Label[]{Label.of("'external'"),Label.of("':'"),Label.of("'('"),Label.of("')'")};
    private static final Call[] K486 = new Call[]{TinyExpressionNeutralParser::e315,TinyExpressionNeutralParser::e316,TinyExpressionNeutralParser::e321,TinyExpressionNeutralParser::e322,TinyExpressionNeutralParser::e324,TinyExpressionNeutralParser::e331,TinyExpressionNeutralParser::e332,TinyExpressionNeutralParser::e345};
    private static final Label[] K487 = new Label[]{Label.of("'external'")};
    private static final Label K488 = Label.of("'external'");
    private static final Label[] K489 = new Label[]{Label.of("'returning'")};
    private static final Label[] K490 = new Label[]{Label.of("'returning'"),Label.of("'as'")};
    private static final Call[] K491 = new Call[]{TinyExpressionNeutralParser::e318,TinyExpressionNeutralParser::e319};
    private static final Label K492 = Label.of("'returning'");
    private static final String[] K493 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8398:8414:body/0/2/tokenRef/capture/0"};
    private static final Label[] K494 = new Label[]{Label.of("RETURN_TYPE_WORDParser"),Label.of("__CaptureSite")};
    private static final Call[] K495 = new Call[]{TinyExpressionNeutralParser::e326,TinyExpressionNeutralParser::e330};
    private static final Call[] K496 = new Call[]{TinyExpressionNeutralParser::e327,TinyExpressionNeutralParser::e328,TinyExpressionNeutralParser::e329};
    private static final String[] K497 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8437:8446:body/0/4/0/0/0/ruleRef/capture/0"};
    private static final String[] K498 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8462:8472:body/0/4/0/0/2/tokenRef/capture/0"};
    private static final String[] K499 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8481:8491:body/0/4/0/1/tokenRef/capture/0"};
    private static final Call[] K500 = new Call[]{TinyExpressionNeutralParser::e334,TinyExpressionNeutralParser::e338};
    private static final String[] K501 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8512:8536:body/0/6/0/0/group/capture/0"};
    private static final Call[] K502 = new Call[]{TinyExpressionNeutralParser::e336,TinyExpressionNeutralParser::e337};
    private static final Call[] K503 = new Call[]{TinyExpressionNeutralParser::e340,TinyExpressionNeutralParser::e341};
    private static final String[] K504 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8549:8573:body/0/6/0/1/0/1/group/capture/0"};
    private static final Call[] K505 = new Call[]{TinyExpressionNeutralParser::e343,TinyExpressionNeutralParser::e344};
    private static final Label[] K506 = new Label[]{Label.of("'external'"),Label.of("'returning'"),Label.of("'as'"),Label.of("':'"),Label.of("'('"),Label.of("')'")};
    private static final Delimiters[] K507 = new Delimiters[]{K73,K73,K73,K73,K73,K73,K73,K73,K73};
    private static final Trivia K508 = new Trivia(K73,null,K507,null,null);
    private static final Call[] K509 = new Call[]{TinyExpressionNeutralParser::e347,TinyExpressionNeutralParser::e348,TinyExpressionNeutralParser::e349,TinyExpressionNeutralParser::e350,TinyExpressionNeutralParser::e351,TinyExpressionNeutralParser::e353,TinyExpressionNeutralParser::e360,TinyExpressionNeutralParser::e361,TinyExpressionNeutralParser::e374};
    private static final String[] K510 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8622:8631:body/1/3/tokenRef/capture/0"};
    private static final Call[] K511 = new Call[]{TinyExpressionNeutralParser::e355,TinyExpressionNeutralParser::e359};
    private static final Call[] K512 = new Call[]{TinyExpressionNeutralParser::e356,TinyExpressionNeutralParser::e357,TinyExpressionNeutralParser::e358};
    private static final String[] K513 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8664:8673:body/1/5/0/0/0/ruleRef/capture/0"};
    private static final String[] K514 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8689:8699:body/1/5/0/0/2/tokenRef/capture/0"};
    private static final String[] K515 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8708:8718:body/1/5/0/1/tokenRef/capture/0"};
    private static final Call[] K516 = new Call[]{TinyExpressionNeutralParser::e363,TinyExpressionNeutralParser::e367};
    private static final String[] K517 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8739:8763:body/1/7/0/0/group/capture/0"};
    private static final Call[] K518 = new Call[]{TinyExpressionNeutralParser::e365,TinyExpressionNeutralParser::e366};
    private static final Call[] K519 = new Call[]{TinyExpressionNeutralParser::e369,TinyExpressionNeutralParser::e370};
    private static final String[] K520 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8776:8800:body/1/7/0/1/0/1/group/capture/0"};
    private static final Call[] K521 = new Call[]{TinyExpressionNeutralParser::e372,TinyExpressionNeutralParser::e373};
    private static final Call[] K522 = new Call[]{TinyExpressionNeutralParser::e376,TinyExpressionNeutralParser::e377,TinyExpressionNeutralParser::e378,TinyExpressionNeutralParser::e385,TinyExpressionNeutralParser::e386,TinyExpressionNeutralParser::e399};
    private static final Call[] K523 = new Call[]{TinyExpressionNeutralParser::e380,TinyExpressionNeutralParser::e384};
    private static final Call[] K524 = new Call[]{TinyExpressionNeutralParser::e381,TinyExpressionNeutralParser::e382,TinyExpressionNeutralParser::e383};
    private static final String[] K525 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8838:8847:body/2/2/0/0/0/ruleRef/capture/0"};
    private static final String[] K526 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8863:8873:body/2/2/0/0/2/tokenRef/capture/0"};
    private static final String[] K527 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8882:8892:body/2/2/0/1/tokenRef/capture/0"};
    private static final Call[] K528 = new Call[]{TinyExpressionNeutralParser::e388,TinyExpressionNeutralParser::e392};
    private static final String[] K529 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8913:8937:body/2/4/0/0/group/capture/0"};
    private static final Call[] K530 = new Call[]{TinyExpressionNeutralParser::e390,TinyExpressionNeutralParser::e391};
    private static final Call[] K531 = new Call[]{TinyExpressionNeutralParser::e394,TinyExpressionNeutralParser::e395};
    private static final String[] K532 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8950:8974:body/2/4/0/1/0/1/group/capture/0"};
    private static final Call[] K533 = new Call[]{TinyExpressionNeutralParser::e397,TinyExpressionNeutralParser::e398};
    private static final Label[] K534 = new Label[]{Label.of("'external'"),Label.of("'('"),Label.of("')'")};
    private static final Call[] K535 = new Call[]{TinyExpressionNeutralParser::e401,TinyExpressionNeutralParser::e402,TinyExpressionNeutralParser::e409,TinyExpressionNeutralParser::e410,TinyExpressionNeutralParser::e423};
    private static final Call[] K536 = new Call[]{TinyExpressionNeutralParser::e404,TinyExpressionNeutralParser::e408};
    private static final Call[] K537 = new Call[]{TinyExpressionNeutralParser::e405,TinyExpressionNeutralParser::e406,TinyExpressionNeutralParser::e407};
    private static final String[] K538 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9008:9023:body/3/1/0/0/0/ruleRef/capture/0"};
    private static final String[] K539 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9039:9049:body/3/1/0/0/2/tokenRef/capture/0"};
    private static final String[] K540 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9058:9064:body/3/1/0/1/tokenRef/capture/0"};
    private static final Label[] K541 = new Label[]{Label.of("CALLEEParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K542 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"number",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"float",0,0,List.of()))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))))))))));
    private static final Label K543 = Label.of("CALLEEParser");
    private static final Call[] K544 = new Call[]{TinyExpressionNeutralParser::e412,TinyExpressionNeutralParser::e416};
    private static final String[] K545 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9085:9109:body/3/3/0/0/group/capture/0"};
    private static final Call[] K546 = new Call[]{TinyExpressionNeutralParser::e414,TinyExpressionNeutralParser::e415};
    private static final Call[] K547 = new Call[]{TinyExpressionNeutralParser::e418,TinyExpressionNeutralParser::e419};
    private static final String[] K548 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9122:9146:body/3/3/0/1/0/1/group/capture/0"};
    private static final Call[] K549 = new Call[]{TinyExpressionNeutralParser::e421,TinyExpressionNeutralParser::e422};
    private static final Call[] K550 = new Call[]{TinyExpressionNeutralParser::e425,TinyExpressionNeutralParser::e426};
    private static final String[] K551 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9233:9239:body/0/tokenRef/capture/0"};
    private static final Call[] K552 = new Call[]{TinyExpressionNeutralParser::e428,TinyExpressionNeutralParser::e429};
    private static final String[] K553 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9252:9262:body/1/0/1/tokenRef/capture/0"};
    private static final Call[] K554 = new Call[]{TinyExpressionNeutralParser::e431,TinyExpressionNeutralParser::e438,TinyExpressionNeutralParser::e439,TinyExpressionNeutralParser::e440,TinyExpressionNeutralParser::e453};
    private static final Label[] K555 = new Label[]{Label.of("'call'"),Label.of("'internal'")};
    private static final int[] K556 = new int[]{9,13,32,32,47,47,99,99};
    private static final Label[] K557 = new Label[]{null,Label.of("'call'"),Label.of("'internal'")};
    private static final Guard K558 = new Guard(K556,K557,K73,K439,0);
    private static final Guard[] K559 = new Guard[]{K558,null};
    private static final Call[] K560 = new Call[]{TinyExpressionNeutralParser::e433,TinyExpressionNeutralParser::e437};
    private static final Call[] K561 = new Call[]{TinyExpressionNeutralParser::e434,TinyExpressionNeutralParser::e435};
    private static final Label[] K562 = new Label[]{Label.of("'call'")};
    private static final Label K563 = Label.of("'call'");
    private static final Label[] K564 = new Label[]{Label.of("'internal'")};
    private static final Label K565 = Label.of("'internal'");
    private static final String[] K566 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9362:9372:body/1/tokenRef/capture/0"};
    private static final Call[] K567 = new Call[]{TinyExpressionNeutralParser::e442,TinyExpressionNeutralParser::e446};
    private static final String[] K568 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9385:9409:body/3/0/0/group/capture/0"};
    private static final Call[] K569 = new Call[]{TinyExpressionNeutralParser::e444,TinyExpressionNeutralParser::e445};
    private static final Call[] K570 = new Call[]{TinyExpressionNeutralParser::e448,TinyExpressionNeutralParser::e449};
    private static final String[] K571 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9422:9446:body/3/0/1/0/1/group/capture/0"};
    private static final Call[] K572 = new Call[]{TinyExpressionNeutralParser::e451,TinyExpressionNeutralParser::e452};
    private static final Call[] K573 = new Call[]{TinyExpressionNeutralParser::e455,TinyExpressionNeutralParser::e456,TinyExpressionNeutralParser::e457,TinyExpressionNeutralParser::e458,TinyExpressionNeutralParser::e459};
    private static final String[] K574 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9564:9574:body/0/ruleRef/capture/0"};
    private static final String[] K575 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9590:9600:body/2/ruleRef/capture/0"};
    private static final String[] K576 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:9615:9625:body/4/ruleRef/capture/0"};
}
