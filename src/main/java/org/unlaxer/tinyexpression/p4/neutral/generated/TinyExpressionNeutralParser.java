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
                    case "Slice" -> TinyExpressionNeutralParser::parseSlice_20;
                    case "MemberCall" -> TinyExpressionNeutralParser::parseMemberCall_21;
                    case "Primary" -> TinyExpressionNeutralParser::parsePrimary_22;
                    case "Numeral" -> TinyExpressionNeutralParser::parseNumeral_23;
                    case "Text" -> TinyExpressionNeutralParser::parseText_24;
                    case "Variable" -> TinyExpressionNeutralParser::parseVariable_25;
                    case "Cast" -> TinyExpressionNeutralParser::parseCast_26;
                    case "Paren" -> TinyExpressionNeutralParser::parseParen_27;
                    case "If" -> TinyExpressionNeutralParser::parseIf_28;
                    case "Match" -> TinyExpressionNeutralParser::parseMatch_29;
                    case "Case" -> TinyExpressionNeutralParser::parseCase_30;
                    case "Default" -> TinyExpressionNeutralParser::parseDefault_31;
                    case "Function" -> TinyExpressionNeutralParser::parseFunction_32;
                    case "Name" -> TinyExpressionNeutralParser::parseName_33;
                    case "External" -> TinyExpressionNeutralParser::parseExternal_34;
                    case "CalleeClassName" -> TinyExpressionNeutralParser::parseCalleeClassName_35;
                    case "Call" -> TinyExpressionNeutralParser::parseCall_36;
                    case "Ternary" -> TinyExpressionNeutralParser::parseTernary_37;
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
            case "recipe:Slice" -> b15(r, s);
            case "recipe:MemberCall" -> b16(r, s);
            case "recipe:Numeral" -> b17(r, s);
            case "recipe:Text" -> b18(r, s);
            case "recipe:Variable" -> b19(r, s);
            case "recipe:Cast" -> b20(r, s);
            case "recipe:Paren" -> b21(r, s);
            case "recipe:If" -> b22(r, s);
            case "recipe:Match" -> b23(r, s);
            case "recipe:Case" -> b24(r, s);
            case "recipe:Default" -> b25(r, s);
            case "recipe:Function" -> b26(r, s);
            case "recipe:Name" -> b27(r, s);
            case "recipe:External" -> b28(r, s);
            case "recipe:CalleeClassName" -> b29(r, s);
            case "recipe:Call" -> b30(r, s);
            case "recipe:Ternary" -> b31(r, s);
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
    private static Object b16(AstEvent r, Session s) {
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
    private static Object b17(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"text");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/text", -1, v0, field0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Numeral(field0);
    }
    private static Object b18(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"text");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/text", -1, v0, field0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Text(field0);
    }
    private static Object b19(AstEvent r, Session s) {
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
    private static Object b20(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"name");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/name", -1, v0, field0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Cast(field0);
    }
    private static Object b21(AstEvent r, Session s) {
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
    private static Object b22(AstEvent r, Session s) {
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
    private static Object b23(AstEvent r, Session s) {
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
    private static Object b24(AstEvent r, Session s) {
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
    private static Object b25(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"value");
        java.lang.Object field0 = s.present((v0.nodes().isEmpty() ? null : build(s.node(v0, r), s)), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/value", -1, v0, field0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Default(field0);
    }
    private static Object b26(AstEvent r, Session s) {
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
    private static Object b27(AstEvent r, Session s) {
        ValueFields positions = s.valueFields();
        AstEvent.Value v0 = s.scalarValue(r,0,"text");
        java.lang.String field0 = s.present(s.text(v0), v0);
        if (positions != null) s.addValuePosition(positions, "/fields/text", -1, v0, field0);
        if (positions != null) s.rememberValueFields(r, positions);
        return new TinyExpressionNeutralAST.Name(field0);
    }
    private static Object b28(AstEvent r, Session s) {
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
    private static Object b29(AstEvent r, Session s) {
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
    private static Object b30(AstEvent r, Session s) {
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
    private static Object b31(AstEvent r, Session s) {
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
        return s.rule(f, 0, 414, false, false, TinyExpressionNeutralParser::e0, "recipe:Formula", null, "construct", K2, K3, false, K4, false, K5);
    }
    private static Match parseCodeBlock_1(Session s, Frame f) {
        return s.rule(f, 1, 415, false, false, TinyExpressionNeutralParser::e13, "recipe:CodeBlock", null, "construct", K6, K3, false, K4, false, K7);
    }
    private static Match parseImportDeclaration_2(Session s, Frame f) {
        return s.rule(f, 2, 416, false, false, TinyExpressionNeutralParser::e21, "recipe:ImportDeclaration", null, "construct", K8, K3, false, K4, false, K9);
    }
    private static Match parseClassName_3(Session s, Frame f) {
        return s.rule(f, 3, 417, false, false, TinyExpressionNeutralParser::e31, "recipe:ClassName", null, "construct", K10, K3, false, K4, false, K11);
    }
    private static Match parseTypeRef_4(Session s, Frame f) {
        return s.rule(f, 4, 418, false, false, TinyExpressionNeutralParser::e37, "recipe:TypeRef", null, "construct", K12, K3, false, K4, false, K13);
    }
    private static Match parseVariableDeclaration_5(Session s, Frame f) {
        return s.rule(f, 5, 419, false, false, TinyExpressionNeutralParser::e41, "recipe:VariableDeclaration", null, "construct", K14, K3, false, K4, false, K15);
    }
    private static Match parseDescription_6(Session s, Frame f) {
        return s.rule(f, 6, 420, false, false, TinyExpressionNeutralParser::e59, null, null, null, K16, K3, false, K4, false, K17);
    }
    private static Match parseOnlyIfAbsent_7(Session s, Frame f) {
        return s.rule(f, 7, 421, false, false, TinyExpressionNeutralParser::e63, "recipe:OnlyIfAbsent", null, "construct", K16, K3, false, K4, false, K18);
    }
    private static Match parseAnnotation_8(Session s, Frame f) {
        return s.rule(f, 8, 422, false, false, TinyExpressionNeutralParser::e67, "recipe:Annotation", null, "construct", K19, K3, false, K4, false, K20);
    }
    private static Match parseAnnotationParameter_9(Session s, Frame f) {
        return s.rule(f, 9, 423, false, false, TinyExpressionNeutralParser::e79, "recipe:AnnotationParameter", null, "construct", K21, K3, false, K4, false, K22);
    }
    private static Match parseMethodDeclaration_10(Session s, Frame f) {
        return s.rule(f, 10, 424, false, false, TinyExpressionNeutralParser::e83, "recipe:MethodDeclaration", null, "construct", K23, K3, false, K4, false, K24);
    }
    private static Match parseMethodParameters_11(Session s, Frame f) {
        return s.rule(f, 11, 425, false, false, TinyExpressionNeutralParser::e93, "recipe:MethodParameters", null, "construct", K25, K3, false, K4, false, K26);
    }
    private static Match parseMethodParameter_12(Session s, Frame f) {
        return s.rule(f, 12, 426, false, false, TinyExpressionNeutralParser::e99, "recipe:MethodParameter", null, "construct", K27, K3, false, K4, false, K28);
    }
    private static Match parseExpression_13(Session s, Frame f) {
        return s.rule(f, 13, 427, true, true, TinyExpressionNeutralParser::e106, null, null, null, K16, K3, false, K4, false, K29);
    }
    private static Match parseInfix_14(Session s, Frame f) {
        return s.rule(f, 14, 428, true, true, TinyExpressionNeutralParser::e120, "recipe:Infix", null, "construct", K30, K3, false, K4, false, K31);
    }
    private static Match parseInfixOp_15(Session s, Frame f) {
        return s.rule(f, 15, 429, false, false, TinyExpressionNeutralParser::e134, null, null, null, K16, K3, false, K4, false, K32);
    }
    private static Match parseMembership_16(Session s, Frame f) {
        return s.rule(f, 16, 430, true, true, TinyExpressionNeutralParser::e148, "recipe:Membership", null, "construct", K33, K3, false, K4, false, K34);
    }
    private static Match parseOperand_17(Session s, Frame f) {
        return s.rule(f, 17, 431, true, true, TinyExpressionNeutralParser::e163, null, null, null, K16, K3, false, K4, false, K35);
    }
    private static Match parsePostfix_18(Session s, Frame f) {
        return s.rule(f, 18, 432, true, true, TinyExpressionNeutralParser::e166, "recipe:Postfix", null, "construct", K36, K3, false, K4, false, K37);
    }
    private static Match parseSuffix_19(Session s, Frame f) {
        return s.rule(f, 19, 433, true, true, TinyExpressionNeutralParser::e171, null, null, null, K16, K3, false, K4, false, K38);
    }
    private static Match parseSlice_20(Session s, Frame f) {
        return s.rule(f, 20, 434, true, true, TinyExpressionNeutralParser::e174, "recipe:Slice", null, "construct", K39, K3, false, K4, false, K40);
    }
    private static Match parseMemberCall_21(Session s, Frame f) {
        return s.rule(f, 21, 435, true, true, TinyExpressionNeutralParser::e186, "recipe:MemberCall", null, "construct", K41, K3, false, K4, false, K34);
    }
    private static Match parsePrimary_22(Session s, Frame f) {
        return s.rule(f, 22, 436, true, true, TinyExpressionNeutralParser::e203, null, null, null, K16, K3, false, K4, false, K29);
    }
    private static Match parseNumeral_23(Session s, Frame f) {
        return s.rule(f, 23, 437, false, false, TinyExpressionNeutralParser::e215, "recipe:Numeral", null, "construct", K42, K3, false, K4, false, K43);
    }
    private static Match parseText_24(Session s, Frame f) {
        return s.rule(f, 24, 438, false, false, TinyExpressionNeutralParser::e217, "recipe:Text", null, "construct", K44, K3, false, K4, false, K45);
    }
    private static Match parseVariable_25(Session s, Frame f) {
        return s.rule(f, 25, 439, true, true, TinyExpressionNeutralParser::e219, "recipe:Variable", null, "construct", K46, K3, false, K4, false, K28);
    }
    private static Match parseCast_26(Session s, Frame f) {
        return s.rule(f, 26, 440, false, false, TinyExpressionNeutralParser::e224, "recipe:Cast", null, "construct", K47, K3, false, K4, false, K48);
    }
    private static Match parseParen_27(Session s, Frame f) {
        return s.rule(f, 27, 441, true, true, TinyExpressionNeutralParser::e233, "recipe:Paren", null, "construct", K49, K3, false, K4, false, K34);
    }
    private static Match parseIf_28(Session s, Frame f) {
        return s.rule(f, 28, 442, true, true, TinyExpressionNeutralParser::e243, "recipe:If", null, "construct", K50, K3, false, K4, false, K51);
    }
    private static Match parseMatch_29(Session s, Frame f) {
        return s.rule(f, 29, 443, true, true, TinyExpressionNeutralParser::e255, "recipe:Match", null, "construct", K52, K3, false, K4, false, K53);
    }
    private static Match parseCase_30(Session s, Frame f) {
        return s.rule(f, 30, 444, true, true, TinyExpressionNeutralParser::e266, "recipe:Case", null, "construct", K54, K3, false, K4, false, K55);
    }
    private static Match parseDefault_31(Session s, Frame f) {
        return s.rule(f, 31, 445, true, true, TinyExpressionNeutralParser::e270, "recipe:Default", null, "construct", K56, K3, false, K4, false, K57);
    }
    private static Match parseFunction_32(Session s, Frame f) {
        return s.rule(f, 32, 446, true, true, TinyExpressionNeutralParser::e274, "recipe:Function", null, "construct", K58, K3, false, K4, false, K34);
    }
    private static Match parseName_33(Session s, Frame f) {
        return s.rule(f, 33, 447, false, false, TinyExpressionNeutralParser::e291, "recipe:Name", null, "construct", K59, K3, false, K4, false, K60);
    }
    private static Match parseExternal_34(Session s, Frame f) {
        return s.rule(f, 34, 448, true, true, TinyExpressionNeutralParser::e296, "recipe:External", null, "construct", K61, K3, false, K4, false, K62);
    }
    private static Match parseCalleeClassName_35(Session s, Frame f) {
        return s.rule(f, 35, 449, false, false, TinyExpressionNeutralParser::e378, "recipe:CalleeClassName", null, "construct", K63, K3, false, K4, false, K64);
    }
    private static Match parseCall_36(Session s, Frame f) {
        return s.rule(f, 36, 450, true, true, TinyExpressionNeutralParser::e384, "recipe:Call", null, "construct", K65, K3, false, K4, false, K66);
    }
    private static Match parseTernary_37(Session s, Frame f) {
        return s.rule(f, 37, 451, true, true, TinyExpressionNeutralParser::e408, "recipe:Ternary", null, "construct", K67, K3, false, K4, false, K68);
    }
    private static Match e0(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e0M(s, f) : e0C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e0M : TinyExpressionNeutralParser::e0C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2500:2684:body/seq", false, false, "node", true, K4);
    }
    private static Match e0C(Session s, Frame f) {
        return s.sequence(f, K74, K73);
    }
    private static Match e0M(Session s, Frame f) {
        return s.sequence(f, K74, K73);
    }
    private static Match e1(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e1M(s, f) : e1C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e1M : TinyExpressionNeutralParser::e1C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2500:2525:body/0/repeat", true, false, "node", true, K75);
    }
    private static Match e1C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e2, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e1M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e2, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e2(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e2M(s, f) : e2C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e2M : TinyExpressionNeutralParser::e2C, K76, K77, K78, K79, K79, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2502:2511:body/0/0/ruleRef", false, false, "node", false, K80);
    }
    private static Match e2C(Session s, Frame f) {
        return parseCodeBlock_1(s, f);
    }
    private static Match e2M(Session s, Frame f) {
        return parseCodeBlock_1(s, f);
    }
    private static Match e3(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e3M(s, f) : e3C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e3M : TinyExpressionNeutralParser::e3C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2526:2556:body/1/repeat", true, false, "node", true, K75);
    }
    private static Match e3C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e4, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e3M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e4, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e4(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e4M(s, f) : e4C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e4M : TinyExpressionNeutralParser::e4C, K81, K82, K78, K79, K79, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2528:2545:body/1/0/ruleRef", false, false, "node", false, K9);
    }
    private static Match e4C(Session s, Frame f) {
        return parseImportDeclaration_2(s, f);
    }
    private static Match e4M(Session s, Frame f) {
        return parseImportDeclaration_2(s, f);
    }
    private static Match e5(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e5M(s, f) : e5C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e5M : TinyExpressionNeutralParser::e5C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2557:2594:body/2/repeat", true, false, "node", true, K75);
    }
    private static Match e5C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e6, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e5M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e6, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e6(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e6M(s, f) : e6C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e6M : TinyExpressionNeutralParser::e6C, K83, K84, K78, K79, K79, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2559:2578:body/2/0/ruleRef", false, false, "node", false, K85);
    }
    private static Match e6C(Session s, Frame f) {
        return parseVariableDeclaration_5(s, f);
    }
    private static Match e6M(Session s, Frame f) {
        return parseVariableDeclaration_5(s, f);
    }
    private static Match e7(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e7M(s, f) : e7C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e7M : TinyExpressionNeutralParser::e7C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2599:2626:body/3/repeat", true, false, "node", true, K75);
    }
    private static Match e7C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e8, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e7M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e8, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e8(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e8M(s, f) : e8C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e8M : TinyExpressionNeutralParser::e8C, K86, K87, K78, K79, K79, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2601:2611:body/3/0/ruleRef", false, false, "node", false, K20);
    }
    private static Match e8C(Session s, Frame f) {
        return parseAnnotation_8(s, f);
    }
    private static Match e8M(Session s, Frame f) {
        return parseAnnotation_8(s, f);
    }
    private static Match e9(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e9M(s, f) : e9C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e9M : TinyExpressionNeutralParser::e9C, K88, K89, K78, K79, K79, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2627:2637:body/4/ruleRef", false, false, "node", false, K80);
    }
    private static Match e9C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e9M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e10(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e10M(s, f) : e10C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e10M : TinyExpressionNeutralParser::e10C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2650:2680:body/5/repeat", true, false, "node", true, K75);
    }
    private static Match e10C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e11, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e10M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e11, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e11(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e11M(s, f) : e11C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e11M : TinyExpressionNeutralParser::e11C, K90, K91, K78, K79, K79, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2652:2669:body/5/0/ruleRef", false, false, "node", false, K24);
    }
    private static Match e11C(Session s, Frame f) {
        return parseMethodDeclaration_10(s, f);
    }
    private static Match e11M(Session s, Frame f) {
        return parseMethodDeclaration_10(s, f);
    }
    private static Match e12(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e12M(s, f) : e12C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e12M : TinyExpressionNeutralParser::e12C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Formula", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2681:2684:body/6/tokenRef", false, true, "text", false, K92);
    }
    private static Match e12C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K93,K94);
    }
    private static Match e12M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K93,K94);
    }
    private static Match e13(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e13M(s, f) : e13C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e13M : TinyExpressionNeutralParser::e13C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2743:2794:body/seq", false, false, "text", false, K4);
    }
    private static Match e13C(Session s, Frame f) {
        return s.sequence(f, K97, K96);
    }
    private static Match e13M(Session s, Frame f) {
        return s.sequence(f, K97, K96);
    }
    private static Match e14(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e14M(s, f) : e14C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e14M : TinyExpressionNeutralParser::e14C, K98, K99, K78, K79, K79, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2743:2794:body/0/group", false, false, "text", false, K100);
    }
    private static Match e14C(Session s, Frame f) {
        return e15(s, f);
    }
    private static Match e14M(Session s, Frame f) {
        return e15(s, f);
    }
    private static Match e15(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e15M(s, f) : e15C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e15M : TinyExpressionNeutralParser::e15C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2745:2792:body/0/0/choice", false, false, "text", false, K101);
    }
    private static Match e15C(Session s, Frame f) {
        return s.choice(f,K102,false,null,false);
    }
    private static Match e15M(Session s, Frame f) {
        return s.choice(f,K102,false,null,false);
    }
    private static Match e16(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e16M(s, f) : e16C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e16M : TinyExpressionNeutralParser::e16C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2745:2760:body/0/0/0/tokenRef", false, true, "text", false, K103);
    }
    private static Match e16C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K104,K105);
    }
    private static Match e16M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K104,K105);
    }
    private static Match e17(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e17M(s, f) : e17C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e17M : TinyExpressionNeutralParser::e17C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2763:2792:body/0/0/1/seq", false, false, "text", true, K4);
    }
    private static Match e17C(Session s, Frame f) {
        return s.sequence(f, K108, K107);
    }
    private static Match e17M(Session s, Frame f) {
        return s.sequence(f, K108, K107);
    }
    private static Match e18(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e18M(s, f) : e18C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e18M : TinyExpressionNeutralParser::e18C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2763:2773:body/0/0/1/0/tokenRef", false, true, "text", false, K109);
    }
    private static Match e18C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K110,K111);
    }
    private static Match e18M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K110,K111);
    }
    private static Match e19(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e19M(s, f) : e19C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e19M : TinyExpressionNeutralParser::e19C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2774:2783:body/0/0/1/1/tokenRef", false, true, "text", false, K112);
    }
    private static Match e19C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K113,K114);
    }
    private static Match e19M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K113,K114);
    }
    private static Match e20(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e20M(s, f) : e20C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e20M : TinyExpressionNeutralParser::e20C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::CodeBlock", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2784:2792:body/0/0/1/2/tokenRef", false, true, "text", false, K115);
    }
    private static Match e20C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K116,K117);
    }
    private static Match e20M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K116,K117);
    }
    private static Match e21(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e21M(s, f) : e21C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e21M : TinyExpressionNeutralParser::e21C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2884:2967:body/seq", false, false, "node", false, K4);
    }
    private static Match e21C(Session s, Frame f) {
        return s.sequence(f, K120, K119);
    }
    private static Match e21M(Session s, Frame f) {
        return s.sequence(f, K120, K119);
    }
    private static Match e22(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e22M(s, f) : e22C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e22M : TinyExpressionNeutralParser::e22C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2884:2892:body/0/literal", false, true, "text", false, K121);
    }
    private static Match e22C(Session s, Frame f) {
        return s.literal(f, "import", true, false, K122);
    }
    private static Match e22M(Session s, Frame f) {
        return s.literal(f, "import", true, false, K122);
    }
    private static Match e23(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e23M(s, f) : e23C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e23M : TinyExpressionNeutralParser::e23C, K123, K124, K78, K79, K79, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2893:2902:body/1/ruleRef", false, false, "node", false, K80);
    }
    private static Match e23C(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e23M(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e24(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e24M(s, f) : e24C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e24M : TinyExpressionNeutralParser::e24C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2914:2940:body/2/optional", true, false, "text", false, K125);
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
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e25M : TinyExpressionNeutralParser::e25C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2916:2930:body/2/0/seq", false, false, "text", false, K125);
    }
    private static Match e25C(Session s, Frame f) {
        return s.sequence(f, K128, K127);
    }
    private static Match e25M(Session s, Frame f) {
        return s.sequence(f, K128, K127);
    }
    private static Match e26(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e26M(s, f) : e26C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e26M : TinyExpressionNeutralParser::e26C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2916:2919:body/2/0/0/literal", false, true, "text", false, K125);
    }
    private static Match e26C(Session s, Frame f) {
        return s.literal(f, "#", true, false, K129);
    }
    private static Match e26M(Session s, Frame f) {
        return s.literal(f, "#", true, false, K129);
    }
    private static Match e27(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e27M(s, f) : e27C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e27M : TinyExpressionNeutralParser::e27C, K130, K131, K78, K79, K79, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2920:2930:body/2/0/1/tokenRef", false, true, "text", false, K132);
    }
    private static Match e27C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e27M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e28(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e28M(s, f) : e28C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e28M : TinyExpressionNeutralParser::e28C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2941:2945:body/3/literal", false, true, "text", false, K135);
    }
    private static Match e28C(Session s, Frame f) {
        return s.literal(f, "as", true, false, K136);
    }
    private static Match e28M(Session s, Frame f) {
        return s.literal(f, "as", true, false, K136);
    }
    private static Match e29(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e29M(s, f) : e29C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e29M : TinyExpressionNeutralParser::e29C, K137, K138, K78, K79, K79, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2946:2956:body/4/tokenRef", false, true, "text", false, K132);
    }
    private static Match e29C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e29M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e30(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e30M(s, f) : e30C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e30M : TinyExpressionNeutralParser::e30C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::ImportDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2964:2967:body/5/literal", false, true, "text", false, K139);
    }
    private static Match e30C(Session s, Frame f) {
        return s.literal(f, ";", true, false, K140);
    }
    private static Match e30M(Session s, Frame f) {
        return s.literal(f, ";", true, false, K140);
    }
    private static Match e31(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e31M(s, f) : e31C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e31M : TinyExpressionNeutralParser::e31C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::ClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3034:3075:body/seq", false, false, "text", false, K4);
    }
    private static Match e31C(Session s, Frame f) {
        return s.sequence(f, K141, K127);
    }
    private static Match e31M(Session s, Frame f) {
        return s.sequence(f, K141, K127);
    }
    private static Match e32(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e32M(s, f) : e32C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e32M : TinyExpressionNeutralParser::e32C, K142, K143, K78, K79, K79, "TinyExpressionNeutral::ClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3034:3044:body/0/tokenRef", false, true, "text", false, K132);
    }
    private static Match e32C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e32M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e33(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e33M(s, f) : e33C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e33M : TinyExpressionNeutralParser::e33C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::ClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3051:3075:body/1/repeat", true, false, "text", false, K144);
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
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e34M : TinyExpressionNeutralParser::e34C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::ClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3053:3067:body/1/0/seq", false, false, "text", false, K144);
    }
    private static Match e34C(Session s, Frame f) {
        return s.sequence(f, K145, K127);
    }
    private static Match e34M(Session s, Frame f) {
        return s.sequence(f, K145, K127);
    }
    private static Match e35(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e35M(s, f) : e35C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e35M : TinyExpressionNeutralParser::e35C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::ClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3053:3056:body/1/0/0/literal", false, true, "text", false, K144);
    }
    private static Match e35C(Session s, Frame f) {
        return s.literal(f, ".", true, false, K146);
    }
    private static Match e35M(Session s, Frame f) {
        return s.literal(f, ".", true, false, K146);
    }
    private static Match e36(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e36M(s, f) : e36C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e36M : TinyExpressionNeutralParser::e36C, K147, K148, K78, K79, K79, "TinyExpressionNeutral::ClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3057:3067:body/1/0/1/tokenRef", false, true, "text", false, K132);
    }
    private static Match e36C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e36M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e37(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e37M(s, f) : e37C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e37M : TinyExpressionNeutralParser::e37C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::TypeRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3138:3164:body/seq", false, false, "text", false, K4);
    }
    private static Match e37C(Session s, Frame f) {
        return s.sequence(f, K149, K127);
    }
    private static Match e37M(Session s, Frame f) {
        return s.sequence(f, K149, K127);
    }
    private static Match e38(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e38M(s, f) : e38C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e38M : TinyExpressionNeutralParser::e38C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::TypeRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3138:3154:body/0/optional", true, false, "text", false, K150);
    }
    private static Match e38C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e39);
    }
    private static Match e38M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e39);
    }
    private static Match e39(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e39M(s, f) : e39C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e39M : TinyExpressionNeutralParser::e39C, K151, K152, K78, K79, K79, "TinyExpressionNeutral::TypeRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3140:3142:body/0/0/tokenRef", false, true, "text", false, K153);
    }
    private static Match e39C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K154,K155);
    }
    private static Match e39M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K154,K155);
    }
    private static Match e40(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e40M(s, f) : e40C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e40M : TinyExpressionNeutralParser::e40C, K156, K157, K78, K79, K79, "TinyExpressionNeutral::TypeRef", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3155:3164:body/1/tokenRef", false, true, "text", false, K158);
    }
    private static Match e40C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K159,K160);
    }
    private static Match e40M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K159,K160);
    }
    private static Match e41(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e41M(s, f) : e41C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e41M : TinyExpressionNeutralParser::e41C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3319:3484:body/seq", false, false, "node", true, K4);
    }
    private static Match e41C(Session s, Frame f) {
        return s.sequence(f, K161, K73);
    }
    private static Match e41M(Session s, Frame f) {
        return s.sequence(f, K161, K73);
    }
    private static Match e42(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e42M(s, f) : e42C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e42M : TinyExpressionNeutralParser::e42C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3319:3341:body/0/group", false, false, "text", true, K162);
    }
    private static Match e42C(Session s, Frame f) {
        return e43(s, f);
    }
    private static Match e42M(Session s, Frame f) {
        return e43(s, f);
    }
    private static Match e43(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e43M(s, f) : e43C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e43M : TinyExpressionNeutralParser::e43C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3321:3339:body/0/0/choice", false, false, "text", false, K162);
    }
    private static Match e43C(Session s, Frame f) {
        return s.choice(f,K163,false,null,false);
    }
    private static Match e43M(Session s, Frame f) {
        return s.choice(f,K163,false,null,false);
    }
    private static Match e44(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e44M(s, f) : e44C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e44M : TinyExpressionNeutralParser::e44C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3321:3331:body/0/0/0/literal", false, true, "text", false, K164);
    }
    private static Match e44C(Session s, Frame f) {
        return s.literal(f, "variable", true, false, K165);
    }
    private static Match e44M(Session s, Frame f) {
        return s.literal(f, "variable", true, false, K165);
    }
    private static Match e45(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e45M(s, f) : e45C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e45M : TinyExpressionNeutralParser::e45C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3334:3339:body/0/0/1/literal", false, true, "text", false, K166);
    }
    private static Match e45C(Session s, Frame f) {
        return s.literal(f, "var", true, false, K167);
    }
    private static Match e45M(Session s, Frame f) {
        return s.literal(f, "var", true, false, K167);
    }
    private static Match e46(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e46M(s, f) : e46C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e46M : TinyExpressionNeutralParser::e46C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3342:3345:body/1/literal", false, true, "text", false, K28);
    }
    private static Match e46C(Session s, Frame f) {
        return s.literal(f, "$", true, false, K168);
    }
    private static Match e46M(Session s, Frame f) {
        return s.literal(f, "$", true, false, K168);
    }
    private static Match e47(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e47M(s, f) : e47C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e47M : TinyExpressionNeutralParser::e47C, K169, K157, K78, K79, K79, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3346:3356:body/2/tokenRef", false, true, "text", false, K132);
    }
    private static Match e47C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e47M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e48(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e48M(s, f) : e48C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e48M : TinyExpressionNeutralParser::e48C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3363:3380:body/3/optional", true, false, "node", false, K150);
    }
    private static Match e48C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e49);
    }
    private static Match e48M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e49);
    }
    private static Match e49(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e49M(s, f) : e49C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e49M : TinyExpressionNeutralParser::e49C, K170, K171, K78, K79, K79, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3365:3372:body/3/0/ruleRef", false, false, "node", false, K80);
    }
    private static Match e49C(Session s, Frame f) {
        return parseTypeRef_4(s, f);
    }
    private static Match e49M(Session s, Frame f) {
        return parseTypeRef_4(s, f);
    }
    private static Match e50(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e50M(s, f) : e50C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e50M : TinyExpressionNeutralParser::e50C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3385:3443:body/4/optional", true, false, "node", true, K172);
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
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e51M : TinyExpressionNeutralParser::e51C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3387:3434:body/4/0/seq", false, false, "node", true, K172);
    }
    private static Match e51C(Session s, Frame f) {
        return s.sequence(f, K173, K107);
    }
    private static Match e51M(Session s, Frame f) {
        return s.sequence(f, K173, K107);
    }
    private static Match e52(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e52M(s, f) : e52C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e52M : TinyExpressionNeutralParser::e52C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3387:3392:body/4/0/0/literal", false, true, "text", false, K172);
    }
    private static Match e52C(Session s, Frame f) {
        return s.literal(f, "set", true, false, K174);
    }
    private static Match e52M(Session s, Frame f) {
        return s.literal(f, "set", true, false, K174);
    }
    private static Match e53(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e53M(s, f) : e53C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e53M : TinyExpressionNeutralParser::e53C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3393:3423:body/4/0/1/optional", true, false, "node", false, K150);
    }
    private static Match e53C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e54);
    }
    private static Match e53M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e54);
    }
    private static Match e54(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e54M(s, f) : e54C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e54M : TinyExpressionNeutralParser::e54C, K175, K176, K78, K79, K79, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3395:3407:body/4/0/1/0/ruleRef", false, false, "node", false, K18);
    }
    private static Match e54C(Session s, Frame f) {
        return parseOnlyIfAbsent_7(s, f);
    }
    private static Match e54M(Session s, Frame f) {
        return parseOnlyIfAbsent_7(s, f);
    }
    private static Match e55(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e55M(s, f) : e55C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e55M : TinyExpressionNeutralParser::e55C, K177, K178, K78, K79, K79, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3424:3434:body/4/0/2/ruleRef", false, false, "node", false, K80);
    }
    private static Match e55C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e55M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e56(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e56M(s, f) : e56C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e56M : TinyExpressionNeutralParser::e56C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3448:3476:body/5/optional", true, false, "text", false, K150);
    }
    private static Match e56C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e57);
    }
    private static Match e56M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e57);
    }
    private static Match e57(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e57M(s, f) : e57C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e57M : TinyExpressionNeutralParser::e57C, K179, K180, K78, K79, K79, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3450:3461:body/5/0/ruleRef", false, false, "text", false, K17);
    }
    private static Match e57C(Session s, Frame f) {
        return parseDescription_6(s, f);
    }
    private static Match e57M(Session s, Frame f) {
        return parseDescription_6(s, f);
    }
    private static Match e58(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e58M(s, f) : e58C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e58M : TinyExpressionNeutralParser::e58C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::VariableDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3481:3484:body/6/literal", false, true, "text", false, K139);
    }
    private static Match e58C(Session s, Frame f) {
        return s.literal(f, ";", true, false, K140);
    }
    private static Match e58M(Session s, Frame f) {
        return s.literal(f, ";", true, false, K140);
    }
    private static Match e59(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e59M(s, f) : e59C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e59M : TinyExpressionNeutralParser::e59C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Description", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3505:3529:body/seq", false, false, "text", false, K4);
    }
    private static Match e59C(Session s, Frame f) {
        return s.sequence(f, K181, K107);
    }
    private static Match e59M(Session s, Frame f) {
        return s.sequence(f, K181, K107);
    }
    private static Match e60(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e60M(s, f) : e60C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e60M : TinyExpressionNeutralParser::e60C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Description", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3505:3518:body/0/literal", false, true, "text", false, K182);
    }
    private static Match e60C(Session s, Frame f) {
        return s.literal(f, "description", true, false, K183);
    }
    private static Match e60M(Session s, Frame f) {
        return s.literal(f, "description", true, false, K183);
    }
    private static Match e61(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e61M(s, f) : e61C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e61M : TinyExpressionNeutralParser::e61C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Description", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3519:3522:body/1/literal", false, true, "text", false, K22);
    }
    private static Match e61C(Session s, Frame f) {
        return s.literal(f, "=", true, false, K184);
    }
    private static Match e61M(Session s, Frame f) {
        return s.literal(f, "=", true, false, K184);
    }
    private static Match e62(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e62M(s, f) : e62C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e62M : TinyExpressionNeutralParser::e62C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Description", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3523:3529:body/2/tokenRef", false, true, "text", false, K185);
    }
    private static Match e62C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K186,K187);
    }
    private static Match e62M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K186,K187);
    }
    private static Match e63(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e63M(s, f) : e63C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e63M : TinyExpressionNeutralParser::e63C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::OnlyIfAbsent", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3577:3596:body/seq", false, false, "text", false, K4);
    }
    private static Match e63C(Session s, Frame f) {
        return s.sequence(f, K188, K107);
    }
    private static Match e63M(Session s, Frame f) {
        return s.sequence(f, K188, K107);
    }
    private static Match e64(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e64M(s, f) : e64C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e64M : TinyExpressionNeutralParser::e64C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::OnlyIfAbsent", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3577:3581:body/0/literal", false, true, "text", false, K189);
    }
    private static Match e64C(Session s, Frame f) {
        return s.literal(f, "if", true, false, K190);
    }
    private static Match e64M(Session s, Frame f) {
        return s.literal(f, "if", true, false, K190);
    }
    private static Match e65(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e65M(s, f) : e65C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e65M : TinyExpressionNeutralParser::e65C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::OnlyIfAbsent", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3582:3587:body/1/literal", false, true, "text", false, K191);
    }
    private static Match e65C(Session s, Frame f) {
        return s.literal(f, "not", true, false, K192);
    }
    private static Match e65M(Session s, Frame f) {
        return s.literal(f, "not", true, false, K192);
    }
    private static Match e66(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e66M(s, f) : e66C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e66M : TinyExpressionNeutralParser::e66C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::OnlyIfAbsent", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3588:3596:body/2/literal", false, true, "text", false, K193);
    }
    private static Match e66C(Session s, Frame f) {
        return s.literal(f, "exists", true, false, K194);
    }
    private static Match e66M(Session s, Frame f) {
        return s.literal(f, "exists", true, false, K194);
    }
    private static Match e67(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e67M(s, f) : e67C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e67M : TinyExpressionNeutralParser::e67C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3667:3771:body/seq", false, false, "node", true, K4);
    }
    private static Match e67C(Session s, Frame f) {
        return s.sequence(f, K197, K196);
    }
    private static Match e67M(Session s, Frame f) {
        return s.sequence(f, K197, K196);
    }
    private static Match e68(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e68M(s, f) : e68C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e68M : TinyExpressionNeutralParser::e68C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3667:3670:body/0/literal", false, true, "text", false, K198);
    }
    private static Match e68C(Session s, Frame f) {
        return s.literal(f, "@", true, false, K199);
    }
    private static Match e68M(Session s, Frame f) {
        return s.literal(f, "@", true, false, K199);
    }
    private static Match e69(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e69M(s, f) : e69C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e69M : TinyExpressionNeutralParser::e69C, K200, K157, K78, K79, K79, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3671:3681:body/1/tokenRef", false, true, "text", false, K132);
    }
    private static Match e69C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e69M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e70(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e70M(s, f) : e70C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e70M : TinyExpressionNeutralParser::e70C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3688:3691:body/2/literal", false, true, "text", false, K201);
    }
    private static Match e70C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e70M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e71(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e71M(s, f) : e71C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e71M : TinyExpressionNeutralParser::e71C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3692:3767:body/3/optional", true, false, "node", true, K150);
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
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e72M : TinyExpressionNeutralParser::e72C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3694:3765:body/3/0/seq", false, false, "node", true, K4);
    }
    private static Match e72C(Session s, Frame f) {
        return s.sequence(f, K203, K127);
    }
    private static Match e72M(Session s, Frame f) {
        return s.sequence(f, K203, K127);
    }
    private static Match e73(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e73M(s, f) : e73C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e73M : TinyExpressionNeutralParser::e73C, K204, K205, K78, K79, K79, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3694:3713:body/3/0/0/ruleRef", false, false, "node", false, K22);
    }
    private static Match e73C(Session s, Frame f) {
        return parseAnnotationParameter_9(s, f);
    }
    private static Match e73M(Session s, Frame f) {
        return parseAnnotationParameter_9(s, f);
    }
    private static Match e74(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e74M(s, f) : e74C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e74M : TinyExpressionNeutralParser::e74C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3726:3765:body/3/0/1/repeat", true, false, "node", true, K206);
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
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e75M : TinyExpressionNeutralParser::e75C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3728:3751:body/3/0/1/0/seq", false, false, "node", false, K206);
    }
    private static Match e75C(Session s, Frame f) {
        return s.sequence(f, K207, K127);
    }
    private static Match e75M(Session s, Frame f) {
        return s.sequence(f, K207, K127);
    }
    private static Match e76(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e76M(s, f) : e76C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e76M : TinyExpressionNeutralParser::e76C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3728:3731:body/3/0/1/0/0/literal", false, true, "text", false, K206);
    }
    private static Match e76C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e76M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e77(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e77M(s, f) : e77C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e77M : TinyExpressionNeutralParser::e77C, K209, K205, K78, K79, K79, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3732:3751:body/3/0/1/0/1/ruleRef", false, false, "node", false, K22);
    }
    private static Match e77C(Session s, Frame f) {
        return parseAnnotationParameter_9(s, f);
    }
    private static Match e77M(Session s, Frame f) {
        return parseAnnotationParameter_9(s, f);
    }
    private static Match e78(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e78M(s, f) : e78C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e78M : TinyExpressionNeutralParser::e78C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Annotation", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3768:3771:body/4/literal", false, true, "text", false, K210);
    }
    private static Match e78C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e78M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e79(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e79M(s, f) : e79C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e79M : TinyExpressionNeutralParser::e79C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::AnnotationParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3854:3885:body/seq", false, false, "node", false, K4);
    }
    private static Match e79C(Session s, Frame f) {
        return s.sequence(f, K212, K107);
    }
    private static Match e79M(Session s, Frame f) {
        return s.sequence(f, K212, K107);
    }
    private static Match e80(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e80M(s, f) : e80C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e80M : TinyExpressionNeutralParser::e80C, K213, K157, K78, K79, K79, "TinyExpressionNeutral::AnnotationParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3854:3864:body/0/tokenRef", false, true, "text", false, K132);
    }
    private static Match e80C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e80M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e81(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e81M(s, f) : e81C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e81M : TinyExpressionNeutralParser::e81C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::AnnotationParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3871:3874:body/1/literal", false, true, "text", false, K22);
    }
    private static Match e81C(Session s, Frame f) {
        return s.literal(f, "=", true, false, K184);
    }
    private static Match e81M(Session s, Frame f) {
        return s.literal(f, "=", true, false, K184);
    }
    private static Match e82(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e82M(s, f) : e82C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e82M : TinyExpressionNeutralParser::e82C, K214, K178, K78, K79, K79, "TinyExpressionNeutral::AnnotationParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3875:3885:body/2/ruleRef", false, false, "node", false, K80);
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
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e83M : TinyExpressionNeutralParser::e83C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4021:4132:body/seq", false, false, "node", true, K4);
    }
    private static Match e83C(Session s, Frame f) {
        return s.sequence(f, K217, K216);
    }
    private static Match e83M(Session s, Frame f) {
        return s.sequence(f, K217, K216);
    }
    private static Match e84(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e84M(s, f) : e84C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e84M : TinyExpressionNeutralParser::e84C, K218, K171, K78, K79, K79, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4021:4037:body/0/tokenRef", false, true, "text", false, K219);
    }
    private static Match e84C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K220,K221);
    }
    private static Match e84M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K220,K221);
    }
    private static Match e85(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e85M(s, f) : e85C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e85M : TinyExpressionNeutralParser::e85C, K222, K157, K78, K79, K79, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4044:4054:body/1/tokenRef", false, true, "text", false, K132);
    }
    private static Match e85C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e85M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e86(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e86M(s, f) : e86C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e86M : TinyExpressionNeutralParser::e86C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4061:4064:body/2/literal", false, true, "text", false, K201);
    }
    private static Match e86C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e86M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e87(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e87M(s, f) : e87C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e87M : TinyExpressionNeutralParser::e87C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4065:4097:body/3/optional", true, false, "node", false, K150);
    }
    private static Match e87C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e88);
    }
    private static Match e87M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e88);
    }
    private static Match e88(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e88M(s, f) : e88C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e88M : TinyExpressionNeutralParser::e88C, K223, K205, K78, K79, K79, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4067:4083:body/3/0/ruleRef", false, false, "node", false, K80);
    }
    private static Match e88C(Session s, Frame f) {
        return parseMethodParameters_11(s, f);
    }
    private static Match e88M(Session s, Frame f) {
        return parseMethodParameters_11(s, f);
    }
    private static Match e89(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e89M(s, f) : e89C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e89M : TinyExpressionNeutralParser::e89C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4098:4101:body/4/literal", false, true, "text", false, K210);
    }
    private static Match e89C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e89M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e90(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e90M(s, f) : e90C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e90M : TinyExpressionNeutralParser::e90C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4102:4105:body/5/literal", false, true, "text", false, K224);
    }
    private static Match e90C(Session s, Frame f) {
        return s.literal(f, "{", true, false, K225);
    }
    private static Match e90M(Session s, Frame f) {
        return s.literal(f, "{", true, false, K225);
    }
    private static Match e91(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e91M(s, f) : e91C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e91M : TinyExpressionNeutralParser::e91C, K226, K89, K78, K79, K79, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4106:4116:body/6/ruleRef", false, false, "node", false, K80);
    }
    private static Match e91C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e91M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e92(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e92M(s, f) : e92C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e92M : TinyExpressionNeutralParser::e92C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MethodDeclaration", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4129:4132:body/7/literal", false, true, "text", false, K227);
    }
    private static Match e92C(Session s, Frame f) {
        return s.literal(f, "}", true, false, K228);
    }
    private static Match e92M(Session s, Frame f) {
        return s.literal(f, "}", true, false, K228);
    }
    private static Match e93(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e93M(s, f) : e93C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e93M : TinyExpressionNeutralParser::e93C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MethodParameters", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4205:4260:body/seq", false, false, "node", true, K4);
    }
    private static Match e93C(Session s, Frame f) {
        return s.sequence(f, K229, K127);
    }
    private static Match e93M(Session s, Frame f) {
        return s.sequence(f, K229, K127);
    }
    private static Match e94(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e94M(s, f) : e94C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e94M : TinyExpressionNeutralParser::e94C, K230, K231, K78, K79, K79, "TinyExpressionNeutral::MethodParameters", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4205:4220:body/0/ruleRef", false, false, "node", false, K28);
    }
    private static Match e94C(Session s, Frame f) {
        return parseMethodParameter_12(s, f);
    }
    private static Match e94M(Session s, Frame f) {
        return parseMethodParameter_12(s, f);
    }
    private static Match e95(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e95M(s, f) : e95C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e95M : TinyExpressionNeutralParser::e95C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MethodParameters", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4229:4260:body/1/repeat", true, false, "node", true, K206);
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
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e96M : TinyExpressionNeutralParser::e96C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MethodParameters", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4231:4250:body/1/0/seq", false, false, "node", false, K206);
    }
    private static Match e96C(Session s, Frame f) {
        return s.sequence(f, K232, K127);
    }
    private static Match e96M(Session s, Frame f) {
        return s.sequence(f, K232, K127);
    }
    private static Match e97(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e97M(s, f) : e97C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e97M : TinyExpressionNeutralParser::e97C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MethodParameters", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4231:4234:body/1/0/0/literal", false, true, "text", false, K206);
    }
    private static Match e97C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e97M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e98(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e98M(s, f) : e98C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e98M : TinyExpressionNeutralParser::e98C, K233, K231, K78, K79, K79, "TinyExpressionNeutral::MethodParameters", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4235:4250:body/1/0/1/ruleRef", false, false, "node", false, K28);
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
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e99M : TinyExpressionNeutralParser::e99C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4335:4387:body/seq", false, false, "text", false, K4);
    }
    private static Match e99C(Session s, Frame f) {
        return s.sequence(f, K234, K107);
    }
    private static Match e99M(Session s, Frame f) {
        return s.sequence(f, K234, K107);
    }
    private static Match e100(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e100M(s, f) : e100C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e100M : TinyExpressionNeutralParser::e100C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4335:4338:body/0/literal", false, true, "text", false, K28);
    }
    private static Match e100C(Session s, Frame f) {
        return s.literal(f, "$", true, false, K168);
    }
    private static Match e100M(Session s, Frame f) {
        return s.literal(f, "$", true, false, K168);
    }
    private static Match e101(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e101M(s, f) : e101C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e101M : TinyExpressionNeutralParser::e101C, K235, K157, K78, K79, K79, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4339:4349:body/1/tokenRef", false, true, "text", false, K132);
    }
    private static Match e101C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e101M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e102(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e102M(s, f) : e102C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e102M : TinyExpressionNeutralParser::e102C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4356:4387:body/2/optional", true, false, "text", false, K135);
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
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e103M : TinyExpressionNeutralParser::e103C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4358:4379:body/2/0/seq", false, false, "text", false, K135);
    }
    private static Match e103C(Session s, Frame f) {
        return s.sequence(f, K236, K127);
    }
    private static Match e103M(Session s, Frame f) {
        return s.sequence(f, K236, K127);
    }
    private static Match e104(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e104M(s, f) : e104C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e104M : TinyExpressionNeutralParser::e104C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4358:4362:body/2/0/0/literal", false, true, "text", false, K135);
    }
    private static Match e104C(Session s, Frame f) {
        return s.literal(f, "as", true, false, K136);
    }
    private static Match e104M(Session s, Frame f) {
        return s.literal(f, "as", true, false, K136);
    }
    private static Match e105(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e105M(s, f) : e105C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e105M : TinyExpressionNeutralParser::e105C, K237, K171, K78, K79, K79, "TinyExpressionNeutral::MethodParameter", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4363:4379:body/2/0/1/tokenRef", false, true, "text", false, K219);
    }
    private static Match e105C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K220,K221);
    }
    private static Match e105M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K220,K221);
    }
    private static Match e106(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e106M(s, f) : e106C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e106M : TinyExpressionNeutralParser::e106C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4783:4938:body/choice", false, false, "node", false, K4);
    }
    private static Match e106C(Session s, Frame f) {
        return s.choice(f,K266,false,null,false,K265);
    }
    private static Match e106M(Session s, Frame f) {
        return s.choice(f,K266,false,null,false,K265);
    }
    private static Match e107(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e107M(s, f) : e107C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e107M : TinyExpressionNeutralParser::e107C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4783:4788:body/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e107C(Session s, Frame f) {
        return parseInfix_14(s, f);
    }
    private static Match e107M(Session s, Frame f) {
        return parseInfix_14(s, f);
    }
    private static Match e108(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e108M(s, f) : e108C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e108M : TinyExpressionNeutralParser::e108C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4795:4802:body/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e108C(Session s, Frame f) {
        return parsePostfix_18(s, f);
    }
    private static Match e108M(Session s, Frame f) {
        return parsePostfix_18(s, f);
    }
    private static Match e109(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e109M(s, f) : e109C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e109M : TinyExpressionNeutralParser::e109C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4809:4811:body/2/ruleRef", false, false, "node", false, K4);
    }
    private static Match e109C(Session s, Frame f) {
        return parseIf_28(s, f);
    }
    private static Match e109M(Session s, Frame f) {
        return parseIf_28(s, f);
    }
    private static Match e110(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e110M(s, f) : e110C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e110M : TinyExpressionNeutralParser::e110C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4818:4823:body/3/ruleRef", false, false, "node", false, K4);
    }
    private static Match e110C(Session s, Frame f) {
        return parseMatch_29(s, f);
    }
    private static Match e110M(Session s, Frame f) {
        return parseMatch_29(s, f);
    }
    private static Match e111(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e111M(s, f) : e111C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e111M : TinyExpressionNeutralParser::e111C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4830:4838:body/4/ruleRef", false, false, "node", false, K4);
    }
    private static Match e111C(Session s, Frame f) {
        return parseExternal_34(s, f);
    }
    private static Match e111M(Session s, Frame f) {
        return parseExternal_34(s, f);
    }
    private static Match e112(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e112M(s, f) : e112C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e112M : TinyExpressionNeutralParser::e112C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4845:4849:body/5/ruleRef", false, false, "node", false, K4);
    }
    private static Match e112C(Session s, Frame f) {
        return parseCall_36(s, f);
    }
    private static Match e112M(Session s, Frame f) {
        return parseCall_36(s, f);
    }
    private static Match e113(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e113M(s, f) : e113C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e113M : TinyExpressionNeutralParser::e113C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4856:4863:body/6/ruleRef", false, false, "node", false, K4);
    }
    private static Match e113C(Session s, Frame f) {
        return parseNumeral_23(s, f);
    }
    private static Match e113M(Session s, Frame f) {
        return parseNumeral_23(s, f);
    }
    private static Match e114(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e114M(s, f) : e114C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e114M : TinyExpressionNeutralParser::e114C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4870:4874:body/7/ruleRef", false, false, "node", false, K4);
    }
    private static Match e114C(Session s, Frame f) {
        return parseText_24(s, f);
    }
    private static Match e114M(Session s, Frame f) {
        return parseText_24(s, f);
    }
    private static Match e115(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e115M(s, f) : e115C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e115M : TinyExpressionNeutralParser::e115C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4881:4889:body/8/ruleRef", false, false, "node", false, K4);
    }
    private static Match e115C(Session s, Frame f) {
        return parseVariable_25(s, f);
    }
    private static Match e115M(Session s, Frame f) {
        return parseVariable_25(s, f);
    }
    private static Match e116(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e116M(s, f) : e116C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e116M : TinyExpressionNeutralParser::e116C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4896:4900:body/9/ruleRef", false, false, "node", false, K4);
    }
    private static Match e116C(Session s, Frame f) {
        return parseCast_26(s, f);
    }
    private static Match e116M(Session s, Frame f) {
        return parseCast_26(s, f);
    }
    private static Match e117(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e117M(s, f) : e117C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e117M : TinyExpressionNeutralParser::e117C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4907:4912:body/10/ruleRef", false, false, "node", false, K4);
    }
    private static Match e117C(Session s, Frame f) {
        return parseParen_27(s, f);
    }
    private static Match e117M(Session s, Frame f) {
        return parseParen_27(s, f);
    }
    private static Match e118(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e118M(s, f) : e118C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e118M : TinyExpressionNeutralParser::e118C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4919:4927:body/11/ruleRef", false, false, "node", false, K4);
    }
    private static Match e118C(Session s, Frame f) {
        return parseFunction_32(s, f);
    }
    private static Match e118M(Session s, Frame f) {
        return parseFunction_32(s, f);
    }
    private static Match e119(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e119M(s, f) : e119C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e119M : TinyExpressionNeutralParser::e119C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Expression", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4934:4938:body/12/ruleRef", false, false, "node", false, K4);
    }
    private static Match e119C(Session s, Frame f) {
        return parseName_33(s, f);
    }
    private static Match e119M(Session s, Frame f) {
        return parseName_33(s, f);
    }
    private static Match e120(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e120M(s, f) : e120C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e120M : TinyExpressionNeutralParser::e120C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4988:5114:body/seq", false, false, "node", true, K4);
    }
    private static Match e120C(Session s, Frame f) {
        return s.sequence(f, K267, K107);
    }
    private static Match e120M(Session s, Frame f) {
        return s.sequence(f, K267, K107);
    }
    private static Match e121(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e121M(s, f) : e121C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e121M : TinyExpressionNeutralParser::e121C, K268, K269, K78, K79, K79, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4988:4995:body/0/ruleRef", false, false, "node", false, K80);
    }
    private static Match e121C(Session s, Frame f) {
        return parseOperand_17(s, f);
    }
    private static Match e121M(Session s, Frame f) {
        return parseOperand_17(s, f);
    }
    private static Match e122(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e122M(s, f) : e122C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e122M : TinyExpressionNeutralParser::e122C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5003:5056:body/1/group", false, false, "node", true, K270);
    }
    private static Match e122C(Session s, Frame f) {
        return e123(s, f);
    }
    private static Match e122M(Session s, Frame f) {
        return e123(s, f);
    }
    private static Match e123(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e123M(s, f) : e123C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e123M : TinyExpressionNeutralParser::e123C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5005:5047:body/1/0/choice", false, false, "node", false, K270);
    }
    private static Match e123C(Session s, Frame f) {
        return s.choice(f,K276,false,null,false,K275);
    }
    private static Match e123M(Session s, Frame f) {
        return s.choice(f,K276,false,null,false,K275);
    }
    private static Match e124(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e124M(s, f) : e124C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e124M : TinyExpressionNeutralParser::e124C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5005:5027:body/1/0/0/seq", false, false, "node", true, K4);
    }
    private static Match e124C(Session s, Frame f) {
        return s.sequence(f, K277, K127);
    }
    private static Match e124M(Session s, Frame f) {
        return s.sequence(f, K277, K127);
    }
    private static Match e125(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e125M(s, f) : e125C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e125M : TinyExpressionNeutralParser::e125C, K278, K269, K78, K79, K79, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5005:5012:body/1/0/0/0/ruleRef", false, false, "text", false, K32);
    }
    private static Match e125C(Session s, Frame f) {
        return parseInfixOp_15(s, f);
    }
    private static Match e125M(Session s, Frame f) {
        return parseInfixOp_15(s, f);
    }
    private static Match e126(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e126M(s, f) : e126C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e126M : TinyExpressionNeutralParser::e126C, K279, K269, K78, K79, K79, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5020:5027:body/1/0/0/1/ruleRef", false, false, "node", false, K80);
    }
    private static Match e126C(Session s, Frame f) {
        return parseOperand_17(s, f);
    }
    private static Match e126M(Session s, Frame f) {
        return parseOperand_17(s, f);
    }
    private static Match e127(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e127M(s, f) : e127C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e127M : TinyExpressionNeutralParser::e127C, K280, K269, K78, K79, K79, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5037:5047:body/1/0/1/ruleRef", false, false, "node", false, K34);
    }
    private static Match e127C(Session s, Frame f) {
        return parseMembership_16(s, f);
    }
    private static Match e127M(Session s, Frame f) {
        return parseMembership_16(s, f);
    }
    private static Match e128(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e128M(s, f) : e128C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e128M : TinyExpressionNeutralParser::e128C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5061:5114:body/2/repeat", true, false, "node", true, K75);
    }
    private static Match e128C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e129, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e128M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e129, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e129(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e129M(s, f) : e129C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e129M : TinyExpressionNeutralParser::e129C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5063:5105:body/2/0/choice", false, false, "node", false, K281);
    }
    private static Match e129C(Session s, Frame f) {
        return s.choice(f,K282,false,null,false,K275);
    }
    private static Match e129M(Session s, Frame f) {
        return s.choice(f,K282,false,null,false,K275);
    }
    private static Match e130(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e130M(s, f) : e130C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e130M : TinyExpressionNeutralParser::e130C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5063:5085:body/2/0/0/seq", false, false, "node", true, K4);
    }
    private static Match e130C(Session s, Frame f) {
        return s.sequence(f, K283, K127);
    }
    private static Match e130M(Session s, Frame f) {
        return s.sequence(f, K283, K127);
    }
    private static Match e131(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e131M(s, f) : e131C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e131M : TinyExpressionNeutralParser::e131C, K284, K269, K78, K79, K79, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5063:5070:body/2/0/0/0/ruleRef", false, false, "text", false, K32);
    }
    private static Match e131C(Session s, Frame f) {
        return parseInfixOp_15(s, f);
    }
    private static Match e131M(Session s, Frame f) {
        return parseInfixOp_15(s, f);
    }
    private static Match e132(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e132M(s, f) : e132C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e132M : TinyExpressionNeutralParser::e132C, K285, K269, K78, K79, K79, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5078:5085:body/2/0/0/1/ruleRef", false, false, "node", false, K80);
    }
    private static Match e132C(Session s, Frame f) {
        return parseOperand_17(s, f);
    }
    private static Match e132M(Session s, Frame f) {
        return parseOperand_17(s, f);
    }
    private static Match e133(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e133M(s, f) : e133C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e133M : TinyExpressionNeutralParser::e133C, K286, K269, K78, K79, K79, "TinyExpressionNeutral::Infix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5095:5105:body/2/0/1/ruleRef", false, false, "node", false, K34);
    }
    private static Match e133C(Session s, Frame f) {
        return parseMembership_16(s, f);
    }
    private static Match e133M(Session s, Frame f) {
        return parseMembership_16(s, f);
    }
    private static Match e134(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e134M(s, f) : e134C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e134M : TinyExpressionNeutralParser::e134C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5131:5210:body/choice", false, false, "text", false, K4);
    }
    private static Match e134C(Session s, Frame f) {
        return s.choice(f,K287,false,null,false);
    }
    private static Match e134M(Session s, Frame f) {
        return s.choice(f,K287,false,null,false);
    }
    private static Match e135(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e135M(s, f) : e135C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e135M : TinyExpressionNeutralParser::e135C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5131:5134:body/0/literal", false, true, "text", false, K288);
    }
    private static Match e135C(Session s, Frame f) {
        return s.literal(f, "|", true, false, K289);
    }
    private static Match e135M(Session s, Frame f) {
        return s.literal(f, "|", true, false, K289);
    }
    private static Match e136(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e136M(s, f) : e136C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e136M : TinyExpressionNeutralParser::e136C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5137:5140:body/1/literal", false, true, "text", false, K290);
    }
    private static Match e136C(Session s, Frame f) {
        return s.literal(f, "&", true, false, K291);
    }
    private static Match e136M(Session s, Frame f) {
        return s.literal(f, "&", true, false, K291);
    }
    private static Match e137(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e137M(s, f) : e137C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e137M : TinyExpressionNeutralParser::e137C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5143:5146:body/2/literal", false, true, "text", false, K292);
    }
    private static Match e137C(Session s, Frame f) {
        return s.literal(f, "^", true, false, K293);
    }
    private static Match e137M(Session s, Frame f) {
        return s.literal(f, "^", true, false, K293);
    }
    private static Match e138(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e138M(s, f) : e138C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e138M : TinyExpressionNeutralParser::e138C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5149:5153:body/3/literal", false, true, "text", false, K294);
    }
    private static Match e138C(Session s, Frame f) {
        return s.literal(f, "==", true, false, K295);
    }
    private static Match e138M(Session s, Frame f) {
        return s.literal(f, "==", true, false, K295);
    }
    private static Match e139(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e139M(s, f) : e139C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e139M : TinyExpressionNeutralParser::e139C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5156:5160:body/4/literal", false, true, "text", false, K296);
    }
    private static Match e139C(Session s, Frame f) {
        return s.literal(f, "!=", true, false, K297);
    }
    private static Match e139M(Session s, Frame f) {
        return s.literal(f, "!=", true, false, K297);
    }
    private static Match e140(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e140M(s, f) : e140C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e140M : TinyExpressionNeutralParser::e140C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5163:5167:body/5/literal", false, true, "text", false, K298);
    }
    private static Match e140C(Session s, Frame f) {
        return s.literal(f, "<=", true, false, K299);
    }
    private static Match e140M(Session s, Frame f) {
        return s.literal(f, "<=", true, false, K299);
    }
    private static Match e141(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e141M(s, f) : e141C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e141M : TinyExpressionNeutralParser::e141C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5170:5174:body/6/literal", false, true, "text", false, K300);
    }
    private static Match e141C(Session s, Frame f) {
        return s.literal(f, ">=", true, false, K301);
    }
    private static Match e141M(Session s, Frame f) {
        return s.literal(f, ">=", true, false, K301);
    }
    private static Match e142(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e142M(s, f) : e142C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e142M : TinyExpressionNeutralParser::e142C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5177:5180:body/7/literal", false, true, "text", false, K302);
    }
    private static Match e142C(Session s, Frame f) {
        return s.literal(f, "<", true, false, K303);
    }
    private static Match e142M(Session s, Frame f) {
        return s.literal(f, "<", true, false, K303);
    }
    private static Match e143(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e143M(s, f) : e143C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e143M : TinyExpressionNeutralParser::e143C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5183:5186:body/8/literal", false, true, "text", false, K304);
    }
    private static Match e143C(Session s, Frame f) {
        return s.literal(f, ">", true, false, K305);
    }
    private static Match e143M(Session s, Frame f) {
        return s.literal(f, ">", true, false, K305);
    }
    private static Match e144(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e144M(s, f) : e144C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e144M : TinyExpressionNeutralParser::e144C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5189:5192:body/9/literal", false, true, "text", false, K306);
    }
    private static Match e144C(Session s, Frame f) {
        return s.literal(f, "+", true, false, K307);
    }
    private static Match e144M(Session s, Frame f) {
        return s.literal(f, "+", true, false, K307);
    }
    private static Match e145(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e145M(s, f) : e145C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e145M : TinyExpressionNeutralParser::e145C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5195:5198:body/10/literal", false, true, "text", false, K308);
    }
    private static Match e145C(Session s, Frame f) {
        return s.literal(f, "-", true, false, K309);
    }
    private static Match e145M(Session s, Frame f) {
        return s.literal(f, "-", true, false, K309);
    }
    private static Match e146(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e146M(s, f) : e146C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e146M : TinyExpressionNeutralParser::e146C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5201:5204:body/11/literal", false, true, "text", false, K310);
    }
    private static Match e146C(Session s, Frame f) {
        return s.literal(f, "*", true, false, K311);
    }
    private static Match e146M(Session s, Frame f) {
        return s.literal(f, "*", true, false, K311);
    }
    private static Match e147(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e147M(s, f) : e147C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e147M : TinyExpressionNeutralParser::e147C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::InfixOp", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5207:5210:body/12/literal", false, true, "text", false, K312);
    }
    private static Match e147C(Session s, Frame f) {
        return s.literal(f, "/", true, false, K313);
    }
    private static Match e147M(Session s, Frame f) {
        return s.literal(f, "/", true, false, K313);
    }
    private static Match e148(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e148M(s, f) : e148C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e148M : TinyExpressionNeutralParser::e148C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5323:5415:body/seq", false, false, "node", true, K4);
    }
    private static Match e148C(Session s, Frame f) {
        return s.sequence(f, K314, K196);
    }
    private static Match e148M(Session s, Frame f) {
        return s.sequence(f, K314, K196);
    }
    private static Match e149(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e149M(s, f) : e149C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e149M : TinyExpressionNeutralParser::e149C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5323:5325:body/0/tokenRef", false, true, "text", false, K315);
    }
    private static Match e149C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K316,K317);
    }
    private static Match e149M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K316,K317);
    }
    private static Match e150(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e150M(s, f) : e150C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e150M : TinyExpressionNeutralParser::e150C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5326:5329:body/1/literal", false, true, "text", false, K201);
    }
    private static Match e150C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e150M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e151(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e151M(s, f) : e151C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e151M : TinyExpressionNeutralParser::e151C, K318, K319, K78, K79, K79, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5330:5354:body/2/group", false, false, "node", false, K320);
    }
    private static Match e151C(Session s, Frame f) {
        return e152(s, f);
    }
    private static Match e151M(Session s, Frame f) {
        return e152(s, f);
    }
    private static Match e152(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e152M(s, f) : e152C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e152M : TinyExpressionNeutralParser::e152C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5332:5352:body/2/0/choice", false, false, "node", false, K68);
    }
    private static Match e152C(Session s, Frame f) {
        return s.choice(f,K321,false,null,false);
    }
    private static Match e152M(Session s, Frame f) {
        return s.choice(f,K321,false,null,false);
    }
    private static Match e153(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e153M(s, f) : e153C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e153M : TinyExpressionNeutralParser::e153C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5332:5339:body/2/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e153C(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e153M(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e154(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e154M(s, f) : e154C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e154M : TinyExpressionNeutralParser::e154C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5342:5352:body/2/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e154C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e154M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e155(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e155M(s, f) : e155C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e155M : TinyExpressionNeutralParser::e155C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5367:5411:body/3/repeat", true, false, "node", true, K206);
    }
    private static Match e155C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e156, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e155M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e156, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e156(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e156M(s, f) : e156C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e156M : TinyExpressionNeutralParser::e156C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5369:5397:body/3/0/seq", false, false, "node", false, K206);
    }
    private static Match e156C(Session s, Frame f) {
        return s.sequence(f, K322, K127);
    }
    private static Match e156M(Session s, Frame f) {
        return s.sequence(f, K322, K127);
    }
    private static Match e157(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e157M(s, f) : e157C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e157M : TinyExpressionNeutralParser::e157C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5369:5372:body/3/0/0/literal", false, true, "text", false, K206);
    }
    private static Match e157C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e157M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e158(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e158M(s, f) : e158C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e158M : TinyExpressionNeutralParser::e158C, K323, K319, K78, K79, K79, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5373:5397:body/3/0/1/group", false, false, "node", false, K320);
    }
    private static Match e158C(Session s, Frame f) {
        return e159(s, f);
    }
    private static Match e158M(Session s, Frame f) {
        return e159(s, f);
    }
    private static Match e159(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e159M(s, f) : e159C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e159M : TinyExpressionNeutralParser::e159C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5375:5395:body/3/0/1/0/choice", false, false, "node", false, K68);
    }
    private static Match e159C(Session s, Frame f) {
        return s.choice(f,K324,false,null,false);
    }
    private static Match e159M(Session s, Frame f) {
        return s.choice(f,K324,false,null,false);
    }
    private static Match e160(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e160M(s, f) : e160C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e160M : TinyExpressionNeutralParser::e160C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5375:5382:body/3/0/1/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e160C(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e160M(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e161(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e161M(s, f) : e161C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e161M : TinyExpressionNeutralParser::e161C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5385:5395:body/3/0/1/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e161C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e161M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e162(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e162M(s, f) : e162C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e162M : TinyExpressionNeutralParser::e162C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Membership", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5412:5415:body/4/literal", false, true, "text", false, K210);
    }
    private static Match e162C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e162M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e163(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e163M(s, f) : e163C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e163M : TinyExpressionNeutralParser::e163C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Operand", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5433:5450:body/choice", false, false, "node", false, K4);
    }
    private static Match e163C(Session s, Frame f) {
        return s.choice(f,K325,false,null,false);
    }
    private static Match e163M(Session s, Frame f) {
        return s.choice(f,K325,false,null,false);
    }
    private static Match e164(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e164M(s, f) : e164C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e164M : TinyExpressionNeutralParser::e164C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Operand", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5433:5440:body/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e164C(Session s, Frame f) {
        return parsePostfix_18(s, f);
    }
    private static Match e164M(Session s, Frame f) {
        return parsePostfix_18(s, f);
    }
    private static Match e165(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e165M(s, f) : e165C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e165M : TinyExpressionNeutralParser::e165C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Operand", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5443:5450:body/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e165C(Session s, Frame f) {
        return parsePrimary_22(s, f);
    }
    private static Match e165M(Session s, Frame f) {
        return parsePrimary_22(s, f);
    }
    private static Match e166(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e166M(s, f) : e166C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e166M : TinyExpressionNeutralParser::e166C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Postfix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5526:5577:body/seq", false, false, "node", true, K4);
    }
    private static Match e166C(Session s, Frame f) {
        return s.sequence(f, K326, K107);
    }
    private static Match e166M(Session s, Frame f) {
        return s.sequence(f, K326, K107);
    }
    private static Match e167(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e167M(s, f) : e167C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e167M : TinyExpressionNeutralParser::e167C, K327, K328, K78, K79, K79, "TinyExpressionNeutral::Postfix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5526:5533:body/0/ruleRef", false, false, "node", false, K80);
    }
    private static Match e167C(Session s, Frame f) {
        return parsePrimary_22(s, f);
    }
    private static Match e167M(Session s, Frame f) {
        return parsePrimary_22(s, f);
    }
    private static Match e168(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e168M(s, f) : e168C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e168M : TinyExpressionNeutralParser::e168C, K329, K330, K78, K79, K79, "TinyExpressionNeutral::Postfix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5540:5546:body/1/ruleRef", false, false, "node", false, K80);
    }
    private static Match e168C(Session s, Frame f) {
        return parseSuffix_19(s, f);
    }
    private static Match e168M(Session s, Frame f) {
        return parseSuffix_19(s, f);
    }
    private static Match e169(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e169M(s, f) : e169C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e169M : TinyExpressionNeutralParser::e169C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Postfix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5557:5577:body/2/repeat", true, false, "node", true, K75);
    }
    private static Match e169C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e170, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e169M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e170, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e170(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e170M(s, f) : e170C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e170M : TinyExpressionNeutralParser::e170C, K331, K330, K78, K79, K79, "TinyExpressionNeutral::Postfix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5559:5565:body/2/0/ruleRef", false, false, "node", false, K80);
    }
    private static Match e170C(Session s, Frame f) {
        return parseSuffix_19(s, f);
    }
    private static Match e170M(Session s, Frame f) {
        return parseSuffix_19(s, f);
    }
    private static Match e171(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e171M(s, f) : e171C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e171M : TinyExpressionNeutralParser::e171C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Suffix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5594:5612:body/choice", false, false, "node", false, K4);
    }
    private static Match e171C(Session s, Frame f) {
        return s.choice(f,K337,false,null,false,K336);
    }
    private static Match e171M(Session s, Frame f) {
        return s.choice(f,K337,false,null,false,K336);
    }
    private static Match e172(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e172M(s, f) : e172C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e172M : TinyExpressionNeutralParser::e172C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Suffix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5594:5599:body/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e172C(Session s, Frame f) {
        return parseSlice_20(s, f);
    }
    private static Match e172M(Session s, Frame f) {
        return parseSlice_20(s, f);
    }
    private static Match e173(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e173M(s, f) : e173C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e173M : TinyExpressionNeutralParser::e173C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Suffix", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5602:5612:body/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e173C(Session s, Frame f) {
        return parseMemberCall_21(s, f);
    }
    private static Match e173M(Session s, Frame f) {
        return parseMemberCall_21(s, f);
    }
    private static Match e174(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e174M(s, f) : e174C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e174M : TinyExpressionNeutralParser::e174C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5673:5751:body/seq", false, false, "node", true, K4);
    }
    private static Match e174C(Session s, Frame f) {
        return s.sequence(f, K338, K119);
    }
    private static Match e174M(Session s, Frame f) {
        return s.sequence(f, K338, K119);
    }
    private static Match e175(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e175M(s, f) : e175C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e175M : TinyExpressionNeutralParser::e175C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5673:5676:body/0/literal", false, true, "text", false, K339);
    }
    private static Match e175C(Session s, Frame f) {
        return s.literal(f, "[", true, false, K340);
    }
    private static Match e175M(Session s, Frame f) {
        return s.literal(f, "[", true, false, K340);
    }
    private static Match e176(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e176M(s, f) : e176C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e176M : TinyExpressionNeutralParser::e176C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5677:5698:body/1/optional", true, false, "node", false, K150);
    }
    private static Match e176C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e177);
    }
    private static Match e176M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e177);
    }
    private static Match e177(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e177M(s, f) : e177C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e177M : TinyExpressionNeutralParser::e177C, K341, K342, K78, K79, K79, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5679:5689:body/1/0/ruleRef", false, false, "node", false, K80);
    }
    private static Match e177C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e177M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e178(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e178M(s, f) : e178C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e178M : TinyExpressionNeutralParser::e178C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5699:5702:body/2/literal", false, true, "text", false, K343);
    }
    private static Match e178C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K344);
    }
    private static Match e178M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K344);
    }
    private static Match e179(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e179M(s, f) : e179C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e179M : TinyExpressionNeutralParser::e179C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5703:5722:body/3/optional", true, false, "node", false, K150);
    }
    private static Match e179C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e180);
    }
    private static Match e179M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e180);
    }
    private static Match e180(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e180M(s, f) : e180C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e180M : TinyExpressionNeutralParser::e180C, K345, K346, K78, K79, K79, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5705:5715:body/3/0/ruleRef", false, false, "node", false, K80);
    }
    private static Match e180C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e180M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e181(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e181M(s, f) : e181C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e181M : TinyExpressionNeutralParser::e181C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5723:5747:body/4/optional", true, false, "node", false, K343);
    }
    private static Match e181C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e182);
    }
    private static Match e181M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e182);
    }
    private static Match e182(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e182M(s, f) : e182C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e182M : TinyExpressionNeutralParser::e182C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5725:5739:body/4/0/seq", false, false, "node", false, K343);
    }
    private static Match e182C(Session s, Frame f) {
        return s.sequence(f, K347, K127);
    }
    private static Match e182M(Session s, Frame f) {
        return s.sequence(f, K347, K127);
    }
    private static Match e183(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e183M(s, f) : e183C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e183M : TinyExpressionNeutralParser::e183C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5725:5728:body/4/0/0/literal", false, true, "text", false, K343);
    }
    private static Match e183C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K344);
    }
    private static Match e183M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K344);
    }
    private static Match e184(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e184M(s, f) : e184C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e184M : TinyExpressionNeutralParser::e184C, K348, K349, K78, K79, K79, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5729:5739:body/4/0/1/ruleRef", false, false, "node", false, K80);
    }
    private static Match e184C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e184M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e185(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e185M(s, f) : e185C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e185M : TinyExpressionNeutralParser::e185C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Slice", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5748:5751:body/5/literal", false, true, "text", false, K350);
    }
    private static Match e185C(Session s, Frame f) {
        return s.literal(f, "]", true, false, K351);
    }
    private static Match e185M(Session s, Frame f) {
        return s.literal(f, "]", true, false, K351);
    }
    private static Match e186(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e186M(s, f) : e186C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e186M : TinyExpressionNeutralParser::e186C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5816:5910:body/seq", false, false, "node", true, K4);
    }
    private static Match e186C(Session s, Frame f) {
        return s.sequence(f, K354, K353);
    }
    private static Match e186M(Session s, Frame f) {
        return s.sequence(f, K354, K353);
    }
    private static Match e187(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e187M(s, f) : e187C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e187M : TinyExpressionNeutralParser::e187C, K355, K157, K78, K79, K79, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5816:5822:body/0/tokenRef", false, true, "text", false, K356);
    }
    private static Match e187C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K357,K358);
    }
    private static Match e187M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K357,K358);
    }
    private static Match e188(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e188M(s, f) : e188C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e188M : TinyExpressionNeutralParser::e188C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5829:5832:body/1/literal", false, true, "text", false, K201);
    }
    private static Match e188C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e188M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e189(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e189M(s, f) : e189C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e189M : TinyExpressionNeutralParser::e189C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5833:5906:body/2/optional", true, false, "node", true, K150);
    }
    private static Match e189C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e190);
    }
    private static Match e189M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e190);
    }
    private static Match e190(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e190M(s, f) : e190C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e190M : TinyExpressionNeutralParser::e190C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5835:5904:body/2/0/seq", false, false, "node", true, K4);
    }
    private static Match e190C(Session s, Frame f) {
        return s.sequence(f, K359, K127);
    }
    private static Match e190M(Session s, Frame f) {
        return s.sequence(f, K359, K127);
    }
    private static Match e191(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e191M(s, f) : e191C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e191M : TinyExpressionNeutralParser::e191C, K360, K361, K78, K79, K79, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5835:5859:body/2/0/0/group", false, false, "node", false, K320);
    }
    private static Match e191C(Session s, Frame f) {
        return e192(s, f);
    }
    private static Match e191M(Session s, Frame f) {
        return e192(s, f);
    }
    private static Match e192(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e192M(s, f) : e192C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e192M : TinyExpressionNeutralParser::e192C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5837:5857:body/2/0/0/0/choice", false, false, "node", false, K68);
    }
    private static Match e192C(Session s, Frame f) {
        return s.choice(f,K362,false,null,false);
    }
    private static Match e192M(Session s, Frame f) {
        return s.choice(f,K362,false,null,false);
    }
    private static Match e193(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e193M(s, f) : e193C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e193M : TinyExpressionNeutralParser::e193C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5837:5844:body/2/0/0/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e193C(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e193M(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e194(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e194M(s, f) : e194C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e194M : TinyExpressionNeutralParser::e194C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5847:5857:body/2/0/0/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e194C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e194M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e195(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e195M(s, f) : e195C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e195M : TinyExpressionNeutralParser::e195C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5866:5904:body/2/0/1/repeat", true, false, "node", true, K206);
    }
    private static Match e195C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e196, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e195M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e196, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e196(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e196M(s, f) : e196C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e196M : TinyExpressionNeutralParser::e196C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5868:5896:body/2/0/1/0/seq", false, false, "node", false, K206);
    }
    private static Match e196C(Session s, Frame f) {
        return s.sequence(f, K363, K127);
    }
    private static Match e196M(Session s, Frame f) {
        return s.sequence(f, K363, K127);
    }
    private static Match e197(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e197M(s, f) : e197C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e197M : TinyExpressionNeutralParser::e197C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5868:5871:body/2/0/1/0/0/literal", false, true, "text", false, K206);
    }
    private static Match e197C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e197M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e198(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e198M(s, f) : e198C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e198M : TinyExpressionNeutralParser::e198C, K364, K361, K78, K79, K79, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5872:5896:body/2/0/1/0/1/group", false, false, "node", false, K320);
    }
    private static Match e198C(Session s, Frame f) {
        return e199(s, f);
    }
    private static Match e198M(Session s, Frame f) {
        return e199(s, f);
    }
    private static Match e199(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e199M(s, f) : e199C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e199M : TinyExpressionNeutralParser::e199C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5874:5894:body/2/0/1/0/1/0/choice", false, false, "node", false, K68);
    }
    private static Match e199C(Session s, Frame f) {
        return s.choice(f,K365,false,null,false);
    }
    private static Match e199M(Session s, Frame f) {
        return s.choice(f,K365,false,null,false);
    }
    private static Match e200(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e200M(s, f) : e200C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e200M : TinyExpressionNeutralParser::e200C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5874:5881:body/2/0/1/0/1/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e200C(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e200M(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e201(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e201M(s, f) : e201C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e201M : TinyExpressionNeutralParser::e201C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5884:5894:body/2/0/1/0/1/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e201C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e201M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e202(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e202M(s, f) : e202C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e202M : TinyExpressionNeutralParser::e202C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::MemberCall", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5907:5910:body/3/literal", false, true, "text", false, K210);
    }
    private static Match e202C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e202M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e203(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e203M(s, f) : e203C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e203M : TinyExpressionNeutralParser::e203C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5934:6063:body/choice", false, false, "node", false, K4);
    }
    private static Match e203C(Session s, Frame f) {
        return s.choice(f,K367,false,null,false,K366);
    }
    private static Match e203M(Session s, Frame f) {
        return s.choice(f,K367,false,null,false,K366);
    }
    private static Match e204(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e204M(s, f) : e204C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e204M : TinyExpressionNeutralParser::e204C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5934:5936:body/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e204C(Session s, Frame f) {
        return parseIf_28(s, f);
    }
    private static Match e204M(Session s, Frame f) {
        return parseIf_28(s, f);
    }
    private static Match e205(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e205M(s, f) : e205C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e205M : TinyExpressionNeutralParser::e205C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5943:5948:body/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e205C(Session s, Frame f) {
        return parseMatch_29(s, f);
    }
    private static Match e205M(Session s, Frame f) {
        return parseMatch_29(s, f);
    }
    private static Match e206(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e206M(s, f) : e206C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e206M : TinyExpressionNeutralParser::e206C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5955:5963:body/2/ruleRef", false, false, "node", false, K4);
    }
    private static Match e206C(Session s, Frame f) {
        return parseExternal_34(s, f);
    }
    private static Match e206M(Session s, Frame f) {
        return parseExternal_34(s, f);
    }
    private static Match e207(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e207M(s, f) : e207C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e207M : TinyExpressionNeutralParser::e207C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5970:5974:body/3/ruleRef", false, false, "node", false, K4);
    }
    private static Match e207C(Session s, Frame f) {
        return parseCall_36(s, f);
    }
    private static Match e207M(Session s, Frame f) {
        return parseCall_36(s, f);
    }
    private static Match e208(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e208M(s, f) : e208C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e208M : TinyExpressionNeutralParser::e208C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5981:5988:body/4/ruleRef", false, false, "node", false, K4);
    }
    private static Match e208C(Session s, Frame f) {
        return parseNumeral_23(s, f);
    }
    private static Match e208M(Session s, Frame f) {
        return parseNumeral_23(s, f);
    }
    private static Match e209(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e209M(s, f) : e209C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e209M : TinyExpressionNeutralParser::e209C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5995:5999:body/5/ruleRef", false, false, "node", false, K4);
    }
    private static Match e209C(Session s, Frame f) {
        return parseText_24(s, f);
    }
    private static Match e209M(Session s, Frame f) {
        return parseText_24(s, f);
    }
    private static Match e210(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e210M(s, f) : e210C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e210M : TinyExpressionNeutralParser::e210C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6006:6014:body/6/ruleRef", false, false, "node", false, K4);
    }
    private static Match e210C(Session s, Frame f) {
        return parseVariable_25(s, f);
    }
    private static Match e210M(Session s, Frame f) {
        return parseVariable_25(s, f);
    }
    private static Match e211(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e211M(s, f) : e211C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e211M : TinyExpressionNeutralParser::e211C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6021:6025:body/7/ruleRef", false, false, "node", false, K4);
    }
    private static Match e211C(Session s, Frame f) {
        return parseCast_26(s, f);
    }
    private static Match e211M(Session s, Frame f) {
        return parseCast_26(s, f);
    }
    private static Match e212(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e212M(s, f) : e212C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e212M : TinyExpressionNeutralParser::e212C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6032:6037:body/8/ruleRef", false, false, "node", false, K4);
    }
    private static Match e212C(Session s, Frame f) {
        return parseParen_27(s, f);
    }
    private static Match e212M(Session s, Frame f) {
        return parseParen_27(s, f);
    }
    private static Match e213(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e213M(s, f) : e213C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e213M : TinyExpressionNeutralParser::e213C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6044:6052:body/9/ruleRef", false, false, "node", false, K4);
    }
    private static Match e213C(Session s, Frame f) {
        return parseFunction_32(s, f);
    }
    private static Match e213M(Session s, Frame f) {
        return parseFunction_32(s, f);
    }
    private static Match e214(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e214M(s, f) : e214C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e214M : TinyExpressionNeutralParser::e214C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Primary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6059:6063:body/10/ruleRef", false, false, "node", false, K4);
    }
    private static Match e214C(Session s, Frame f) {
        return parseName_33(s, f);
    }
    private static Match e214M(Session s, Frame f) {
        return parseName_33(s, f);
    }
    private static Match e215(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e215M(s, f) : e215C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e215M : TinyExpressionNeutralParser::e215C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Numeral", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6116:6122:body/seq", false, false, "text", false, K4);
    }
    private static Match e215C(Session s, Frame f) {
        return s.sequence(f, K368, K96);
    }
    private static Match e215M(Session s, Frame f) {
        return s.sequence(f, K368, K96);
    }
    private static Match e216(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e216M(s, f) : e216C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e216M : TinyExpressionNeutralParser::e216C, K369, K370, K78, K79, K79, "TinyExpressionNeutral::Numeral", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6116:6122:body/0/tokenRef", false, true, "text", false, K371);
    }
    private static Match e216C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K372,K373);
    }
    private static Match e216M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K372,K373);
    }
    private static Match e217(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e217M(s, f) : e217C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e217M : TinyExpressionNeutralParser::e217C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Text", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6175:6181:body/seq", false, false, "text", false, K4);
    }
    private static Match e217C(Session s, Frame f) {
        return s.sequence(f, K374, K96);
    }
    private static Match e217M(Session s, Frame f) {
        return s.sequence(f, K374, K96);
    }
    private static Match e218(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e218M(s, f) : e218C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e218M : TinyExpressionNeutralParser::e218C, K375, K370, K78, K79, K79, "TinyExpressionNeutral::Text", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6175:6181:body/0/tokenRef", false, true, "text", false, K376);
    }
    private static Match e218C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K186,K187);
    }
    private static Match e218M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K186,K187);
    }
    private static Match e219(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e219M(s, f) : e219C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e219M : TinyExpressionNeutralParser::e219C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Variable", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6248:6286:body/seq", false, false, "node", false, K4);
    }
    private static Match e219C(Session s, Frame f) {
        return s.sequence(f, K377, K107);
    }
    private static Match e219M(Session s, Frame f) {
        return s.sequence(f, K377, K107);
    }
    private static Match e220(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e220M(s, f) : e220C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e220M : TinyExpressionNeutralParser::e220C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Variable", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6248:6251:body/0/literal", false, true, "text", false, K28);
    }
    private static Match e220C(Session s, Frame f) {
        return s.literal(f, "$", true, false, K168);
    }
    private static Match e220M(Session s, Frame f) {
        return s.literal(f, "$", true, false, K168);
    }
    private static Match e221(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e221M(s, f) : e221C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e221M : TinyExpressionNeutralParser::e221C, K378, K157, K78, K79, K79, "TinyExpressionNeutral::Variable", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6252:6262:body/1/tokenRef", false, true, "text", false, K132);
    }
    private static Match e221C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e221M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e222(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e222M(s, f) : e222C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e222M : TinyExpressionNeutralParser::e222C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Variable", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6269:6286:body/2/optional", true, false, "node", false, K150);
    }
    private static Match e222C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e223);
    }
    private static Match e222M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e223);
    }
    private static Match e223(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e223M(s, f) : e223C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e223M : TinyExpressionNeutralParser::e223C, K379, K171, K78, K79, K79, "TinyExpressionNeutral::Variable", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6271:6278:body/2/0/ruleRef", false, false, "node", false, K80);
    }
    private static Match e223C(Session s, Frame f) {
        return parseTypeRef_4(s, f);
    }
    private static Match e223M(Session s, Frame f) {
        return parseTypeRef_4(s, f);
    }
    private static Match e224(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e224M(s, f) : e224C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e224M : TinyExpressionNeutralParser::e224C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6333:6379:body/seq", false, false, "text", false, K4);
    }
    private static Match e224C(Session s, Frame f) {
        return s.sequence(f, K380, K196);
    }
    private static Match e224M(Session s, Frame f) {
        return s.sequence(f, K380, K196);
    }
    private static Match e225(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e225M(s, f) : e225C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e225M : TinyExpressionNeutralParser::e225C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6333:6336:body/0/literal", false, true, "text", false, K201);
    }
    private static Match e225C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e225M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e226(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e226M(s, f) : e226C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e226M : TinyExpressionNeutralParser::e226C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6337:6360:body/1/group", false, false, "text", true, K381);
    }
    private static Match e226C(Session s, Frame f) {
        if (s.ll1 && !f.invert && f.c == f.m) { Match r = s.recognizeLl1(LL1, 52, f); if (r != null) return r; }
        return e227(s, f);
    }
    private static Match e226M(Session s, Frame f) {
        return e227(s, f);
    }
    private static Match e227(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e227M(s, f) : e227C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e227M : TinyExpressionNeutralParser::e227C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6339:6358:body/1/0/choice", false, false, "text", false, K381);
    }
    private static Match e227C(Session s, Frame f) {
        return s.choice(f,K382,false,null,false);
    }
    private static Match e227M(Session s, Frame f) {
        return s.choice(f,K382,false,null,false);
    }
    private static Match e228(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e228M(s, f) : e228C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e228M : TinyExpressionNeutralParser::e228C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6339:6347:body/1/0/0/literal", false, true, "text", false, K383);
    }
    private static Match e228C(Session s, Frame f) {
        return s.literal(f, "string", true, false, K384);
    }
    private static Match e228M(Session s, Frame f) {
        return s.literal(f, "string", true, false, K384);
    }
    private static Match e229(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e229M(s, f) : e229C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e229M : TinyExpressionNeutralParser::e229C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6350:6358:body/1/0/1/literal", false, true, "text", false, K385);
    }
    private static Match e229C(Session s, Frame f) {
        return s.literal(f, "String", true, false, K386);
    }
    private static Match e229M(Session s, Frame f) {
        return s.literal(f, "String", true, false, K386);
    }
    private static Match e230(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e230M(s, f) : e230C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e230M : TinyExpressionNeutralParser::e230C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6361:6364:body/2/literal", false, true, "text", false, K210);
    }
    private static Match e230C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e230M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e231(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e231M(s, f) : e231C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e231M : TinyExpressionNeutralParser::e231C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6365:6368:body/3/literal", false, true, "text", false, K28);
    }
    private static Match e231C(Session s, Frame f) {
        return s.literal(f, "$", true, false, K168);
    }
    private static Match e231M(Session s, Frame f) {
        return s.literal(f, "$", true, false, K168);
    }
    private static Match e232(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e232M(s, f) : e232C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e232M : TinyExpressionNeutralParser::e232C, K387, K157, K78, K79, K79, "TinyExpressionNeutral::Cast", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6369:6379:body/4/tokenRef", false, true, "text", false, K132);
    }
    private static Match e232C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e232M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e233(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e233M(s, f) : e233C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e233M : TinyExpressionNeutralParser::e233C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6502:6581:body/seq", false, false, "node", true, K4);
    }
    private static Match e233C(Session s, Frame f) {
        return s.sequence(f, K388, K353);
    }
    private static Match e233M(Session s, Frame f) {
        return s.sequence(f, K388, K353);
    }
    private static Match e234(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e234M(s, f) : e234C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e234M : TinyExpressionNeutralParser::e234C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6502:6505:body/0/literal", false, true, "text", false, K201);
    }
    private static Match e234C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e234M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e235(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e235M(s, f) : e235C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e235M : TinyExpressionNeutralParser::e235C, K389, K178, K78, K79, K79, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6506:6516:body/1/ruleRef", false, false, "node", false, K80);
    }
    private static Match e235C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e235M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e236(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e236M(s, f) : e236C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e236M : TinyExpressionNeutralParser::e236C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6524:6577:body/2/optional", true, false, "node", true, K68);
    }
    private static Match e236C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e237);
    }
    private static Match e236M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e237);
    }
    private static Match e237(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e237M(s, f) : e237C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e237M : TinyExpressionNeutralParser::e237C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6526:6565:body/2/0/seq", false, false, "node", true, K68);
    }
    private static Match e237C(Session s, Frame f) {
        return s.sequence(f, K390, K353);
    }
    private static Match e237M(Session s, Frame f) {
        return s.sequence(f, K390, K353);
    }
    private static Match e238(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e238M(s, f) : e238C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e238M : TinyExpressionNeutralParser::e238C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6526:6529:body/2/0/0/literal", false, true, "text", false, K391);
    }
    private static Match e238C(Session s, Frame f) {
        return s.literal(f, "?", true, false, K392);
    }
    private static Match e238M(Session s, Frame f) {
        return s.literal(f, "?", true, false, K392);
    }
    private static Match e239(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e239M(s, f) : e239C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e239M : TinyExpressionNeutralParser::e239C, K393, K394, K78, K79, K79, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6530:6540:body/2/0/1/ruleRef", false, false, "node", false, K80);
    }
    private static Match e239C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e239M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e240(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e240M(s, f) : e240C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e240M : TinyExpressionNeutralParser::e240C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6551:6554:body/2/0/2/literal", false, true, "text", false, K343);
    }
    private static Match e240C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K344);
    }
    private static Match e240M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K344);
    }
    private static Match e241(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e241M(s, f) : e241C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e241M : TinyExpressionNeutralParser::e241C, K395, K396, K78, K79, K79, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6555:6565:body/2/0/3/ruleRef", false, false, "node", false, K80);
    }
    private static Match e241C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e241M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e242(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e242M(s, f) : e242C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e242M : TinyExpressionNeutralParser::e242C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Paren", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6578:6581:body/3/literal", false, true, "text", false, K210);
    }
    private static Match e242C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e242M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e243(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e243M(s, f) : e243C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e243M : TinyExpressionNeutralParser::e243C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6649:6748:body/seq", false, false, "node", true, K4);
    }
    private static Match e243C(Session s, Frame f) {
        return s.sequence(f, K399, K398);
    }
    private static Match e243M(Session s, Frame f) {
        return s.sequence(f, K399, K398);
    }
    private static Match e244(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e244M(s, f) : e244C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e244M : TinyExpressionNeutralParser::e244C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6649:6653:body/0/literal", false, true, "text", false, K189);
    }
    private static Match e244C(Session s, Frame f) {
        return s.literal(f, "if", true, false, K190);
    }
    private static Match e244M(Session s, Frame f) {
        return s.literal(f, "if", true, false, K190);
    }
    private static Match e245(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e245M(s, f) : e245C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e245M : TinyExpressionNeutralParser::e245C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6654:6657:body/1/literal", false, true, "text", false, K201);
    }
    private static Match e245C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e245M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e246(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e246M(s, f) : e246C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e246M : TinyExpressionNeutralParser::e246C, K400, K401, K78, K79, K79, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6658:6668:body/2/ruleRef", false, false, "node", false, K80);
    }
    private static Match e246C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e246M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e247(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e247M(s, f) : e247C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e247M : TinyExpressionNeutralParser::e247C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6680:6683:body/3/literal", false, true, "text", false, K210);
    }
    private static Match e247C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e247M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e248(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e248M(s, f) : e248C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e248M : TinyExpressionNeutralParser::e248C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6684:6687:body/4/literal", false, true, "text", false, K224);
    }
    private static Match e248C(Session s, Frame f) {
        return s.literal(f, "{", true, false, K225);
    }
    private static Match e248M(Session s, Frame f) {
        return s.literal(f, "{", true, false, K225);
    }
    private static Match e249(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e249M(s, f) : e249C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e249M : TinyExpressionNeutralParser::e249C, K402, K394, K78, K79, K79, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6688:6698:body/5/ruleRef", false, false, "node", false, K80);
    }
    private static Match e249C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e249M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e250(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e250M(s, f) : e250C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e250M : TinyExpressionNeutralParser::e250C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6709:6712:body/6/literal", false, true, "text", false, K227);
    }
    private static Match e250C(Session s, Frame f) {
        return s.literal(f, "}", true, false, K228);
    }
    private static Match e250M(Session s, Frame f) {
        return s.literal(f, "}", true, false, K228);
    }
    private static Match e251(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e251M(s, f) : e251C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e251M : TinyExpressionNeutralParser::e251C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6713:6719:body/7/literal", false, true, "text", false, K403);
    }
    private static Match e251C(Session s, Frame f) {
        return s.literal(f, "else", true, false, K404);
    }
    private static Match e251M(Session s, Frame f) {
        return s.literal(f, "else", true, false, K404);
    }
    private static Match e252(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e252M(s, f) : e252C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e252M : TinyExpressionNeutralParser::e252C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6720:6723:body/8/literal", false, true, "text", false, K224);
    }
    private static Match e252C(Session s, Frame f) {
        return s.literal(f, "{", true, false, K225);
    }
    private static Match e252M(Session s, Frame f) {
        return s.literal(f, "{", true, false, K225);
    }
    private static Match e253(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e253M(s, f) : e253C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e253M : TinyExpressionNeutralParser::e253C, K405, K396, K78, K79, K79, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6724:6734:body/9/ruleRef", false, false, "node", false, K80);
    }
    private static Match e253C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e253M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e254(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e254M(s, f) : e254C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e254M : TinyExpressionNeutralParser::e254C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::If", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6745:6748:body/10/literal", false, true, "text", false, K227);
    }
    private static Match e254C(Session s, Frame f) {
        return s.literal(f, "}", true, false, K228);
    }
    private static Match e254M(Session s, Frame f) {
        return s.literal(f, "}", true, false, K228);
    }
    private static Match e255(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e255M(s, f) : e255C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e255M : TinyExpressionNeutralParser::e255C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6860:6932:body/seq", false, false, "node", true, K4);
    }
    private static Match e255C(Session s, Frame f) {
        return s.sequence(f, K406, K73);
    }
    private static Match e255M(Session s, Frame f) {
        return s.sequence(f, K406, K73);
    }
    private static Match e256(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e256M(s, f) : e256C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e256M : TinyExpressionNeutralParser::e256C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6860:6867:body/0/literal", false, true, "text", false, K407);
    }
    private static Match e256C(Session s, Frame f) {
        return s.literal(f, "match", true, false, K408);
    }
    private static Match e256M(Session s, Frame f) {
        return s.literal(f, "match", true, false, K408);
    }
    private static Match e257(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e257M(s, f) : e257C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e257M : TinyExpressionNeutralParser::e257C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6868:6871:body/1/literal", false, true, "text", false, K224);
    }
    private static Match e257C(Session s, Frame f) {
        return s.literal(f, "{", true, false, K225);
    }
    private static Match e257M(Session s, Frame f) {
        return s.literal(f, "{", true, false, K225);
    }
    private static Match e258(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e258M(s, f) : e258C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e258M : TinyExpressionNeutralParser::e258C, K409, K410, K78, K79, K79, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6872:6876:body/2/ruleRef", false, false, "node", false, K55);
    }
    private static Match e258C(Session s, Frame f) {
        return parseCase_30(s, f);
    }
    private static Match e258M(Session s, Frame f) {
        return parseCase_30(s, f);
    }
    private static Match e259(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e259M(s, f) : e259C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e259M : TinyExpressionNeutralParser::e259C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6884:6903:body/3/repeat", true, false, "node", true, K206);
    }
    private static Match e259C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e260, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e259M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e260, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e260(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e260M(s, f) : e260C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e260M : TinyExpressionNeutralParser::e260C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6886:6894:body/3/0/seq", false, false, "node", false, K206);
    }
    private static Match e260C(Session s, Frame f) {
        return s.sequence(f, K411, K127);
    }
    private static Match e260M(Session s, Frame f) {
        return s.sequence(f, K411, K127);
    }
    private static Match e261(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e261M(s, f) : e261C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e261M : TinyExpressionNeutralParser::e261C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6886:6889:body/3/0/0/literal", false, true, "text", false, K206);
    }
    private static Match e261C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e261M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e262(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e262M(s, f) : e262C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e262M : TinyExpressionNeutralParser::e262C, K412, K410, K78, K79, K79, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6890:6894:body/3/0/1/ruleRef", false, false, "node", false, K55);
    }
    private static Match e262C(Session s, Frame f) {
        return parseCase_30(s, f);
    }
    private static Match e262M(Session s, Frame f) {
        return parseCase_30(s, f);
    }
    private static Match e263(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e263M(s, f) : e263C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e263M : TinyExpressionNeutralParser::e263C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6904:6907:body/4/literal", false, true, "text", false, K206);
    }
    private static Match e263C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e263M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e264(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e264M(s, f) : e264C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e264M : TinyExpressionNeutralParser::e264C, K413, K414, K78, K79, K79, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6908:6915:body/5/ruleRef", false, false, "node", false, K57);
    }
    private static Match e264C(Session s, Frame f) {
        return parseDefault_31(s, f);
    }
    private static Match e264M(Session s, Frame f) {
        return parseDefault_31(s, f);
    }
    private static Match e265(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e265M(s, f) : e265C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e265M : TinyExpressionNeutralParser::e265C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Match", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6929:6932:body/6/literal", false, true, "text", false, K227);
    }
    private static Match e265C(Session s, Frame f) {
        return s.literal(f, "}", true, false, K228);
    }
    private static Match e265M(Session s, Frame f) {
        return s.literal(f, "}", true, false, K228);
    }
    private static Match e266(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e266M(s, f) : e266C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e266M : TinyExpressionNeutralParser::e266C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Case", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6990:7027:body/seq", false, false, "node", true, K4);
    }
    private static Match e266C(Session s, Frame f) {
        return s.sequence(f, K415, K107);
    }
    private static Match e266M(Session s, Frame f) {
        return s.sequence(f, K415, K107);
    }
    private static Match e267(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e267M(s, f) : e267C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e267M : TinyExpressionNeutralParser::e267C, K416, K401, K78, K79, K79, "TinyExpressionNeutral::Case", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6990:7000:body/0/ruleRef", false, false, "node", false, K80);
    }
    private static Match e267C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e267M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e268(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e268M(s, f) : e268C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e268M : TinyExpressionNeutralParser::e268C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Case", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7012:7016:body/1/literal", false, true, "text", false, K55);
    }
    private static Match e268C(Session s, Frame f) {
        return s.literal(f, "->", true, false, K417);
    }
    private static Match e268M(Session s, Frame f) {
        return s.literal(f, "->", true, false, K417);
    }
    private static Match e269(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e269M(s, f) : e269C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e269M : TinyExpressionNeutralParser::e269C, K418, K178, K78, K79, K79, "TinyExpressionNeutral::Case", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7017:7027:body/2/ruleRef", false, false, "node", false, K80);
    }
    private static Match e269C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e269M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e270(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e270M(s, f) : e270C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e270M : TinyExpressionNeutralParser::e270C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Default", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7087:7112:body/seq", false, false, "node", false, K4);
    }
    private static Match e270C(Session s, Frame f) {
        return s.sequence(f, K419, K107);
    }
    private static Match e270M(Session s, Frame f) {
        return s.sequence(f, K419, K107);
    }
    private static Match e271(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e271M(s, f) : e271C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e271M : TinyExpressionNeutralParser::e271C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Default", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7087:7096:body/0/literal", false, true, "text", false, K420);
    }
    private static Match e271C(Session s, Frame f) {
        return s.literal(f, "default", true, false, K421);
    }
    private static Match e271M(Session s, Frame f) {
        return s.literal(f, "default", true, false, K421);
    }
    private static Match e272(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e272M(s, f) : e272C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e272M : TinyExpressionNeutralParser::e272C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Default", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7097:7101:body/1/literal", false, true, "text", false, K55);
    }
    private static Match e272C(Session s, Frame f) {
        return s.literal(f, "->", true, false, K417);
    }
    private static Match e272M(Session s, Frame f) {
        return s.literal(f, "->", true, false, K417);
    }
    private static Match e273(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e273M(s, f) : e273C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e273M : TinyExpressionNeutralParser::e273C, K422, K178, K78, K79, K79, "TinyExpressionNeutral::Default", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7102:7112:body/2/ruleRef", false, false, "node", false, K80);
    }
    private static Match e273C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e273M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e274(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e274M(s, f) : e274C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e274M : TinyExpressionNeutralParser::e274C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7221:7318:body/seq", false, false, "node", true, K4);
    }
    private static Match e274C(Session s, Frame f) {
        return s.sequence(f, K423, K353);
    }
    private static Match e274M(Session s, Frame f) {
        return s.sequence(f, K423, K353);
    }
    private static Match e275(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e275M(s, f) : e275C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e275M : TinyExpressionNeutralParser::e275C, K424, K157, K78, K79, K79, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7221:7230:body/0/tokenRef", false, true, "text", false, K425);
    }
    private static Match e275C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K426,K427);
    }
    private static Match e275M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K426,K427);
    }
    private static Match e276(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e276M(s, f) : e276C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e276M : TinyExpressionNeutralParser::e276C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7237:7240:body/1/literal", false, true, "text", false, K201);
    }
    private static Match e276C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e276M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e277(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e277M(s, f) : e277C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e277M : TinyExpressionNeutralParser::e277C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7241:7314:body/2/optional", true, false, "node", true, K150);
    }
    private static Match e277C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e278);
    }
    private static Match e277M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e278);
    }
    private static Match e278(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e278M(s, f) : e278C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e278M : TinyExpressionNeutralParser::e278C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7243:7312:body/2/0/seq", false, false, "node", true, K4);
    }
    private static Match e278C(Session s, Frame f) {
        return s.sequence(f, K428, K127);
    }
    private static Match e278M(Session s, Frame f) {
        return s.sequence(f, K428, K127);
    }
    private static Match e279(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e279M(s, f) : e279C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e279M : TinyExpressionNeutralParser::e279C, K429, K361, K78, K79, K79, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7243:7267:body/2/0/0/group", false, false, "node", false, K320);
    }
    private static Match e279C(Session s, Frame f) {
        return e280(s, f);
    }
    private static Match e279M(Session s, Frame f) {
        return e280(s, f);
    }
    private static Match e280(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e280M(s, f) : e280C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e280M : TinyExpressionNeutralParser::e280C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7245:7265:body/2/0/0/0/choice", false, false, "node", false, K68);
    }
    private static Match e280C(Session s, Frame f) {
        return s.choice(f,K430,false,null,false);
    }
    private static Match e280M(Session s, Frame f) {
        return s.choice(f,K430,false,null,false);
    }
    private static Match e281(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e281M(s, f) : e281C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e281M : TinyExpressionNeutralParser::e281C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7245:7252:body/2/0/0/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e281C(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e281M(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e282(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e282M(s, f) : e282C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e282M : TinyExpressionNeutralParser::e282C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7255:7265:body/2/0/0/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e282C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e282M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e283(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e283M(s, f) : e283C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e283M : TinyExpressionNeutralParser::e283C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7274:7312:body/2/0/1/repeat", true, false, "node", true, K206);
    }
    private static Match e283C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e284, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e283M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e284, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e284(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e284M(s, f) : e284C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e284M : TinyExpressionNeutralParser::e284C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7276:7304:body/2/0/1/0/seq", false, false, "node", false, K206);
    }
    private static Match e284C(Session s, Frame f) {
        return s.sequence(f, K431, K127);
    }
    private static Match e284M(Session s, Frame f) {
        return s.sequence(f, K431, K127);
    }
    private static Match e285(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e285M(s, f) : e285C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e285M : TinyExpressionNeutralParser::e285C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7276:7279:body/2/0/1/0/0/literal", false, true, "text", false, K206);
    }
    private static Match e285C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e285M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e286(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e286M(s, f) : e286C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e286M : TinyExpressionNeutralParser::e286C, K432, K361, K78, K79, K79, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7280:7304:body/2/0/1/0/1/group", false, false, "node", false, K320);
    }
    private static Match e286C(Session s, Frame f) {
        return e287(s, f);
    }
    private static Match e286M(Session s, Frame f) {
        return e287(s, f);
    }
    private static Match e287(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e287M(s, f) : e287C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e287M : TinyExpressionNeutralParser::e287C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7282:7302:body/2/0/1/0/1/0/choice", false, false, "node", false, K68);
    }
    private static Match e287C(Session s, Frame f) {
        return s.choice(f,K433,false,null,false);
    }
    private static Match e287M(Session s, Frame f) {
        return s.choice(f,K433,false,null,false);
    }
    private static Match e288(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e288M(s, f) : e288C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e288M : TinyExpressionNeutralParser::e288C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7282:7289:body/2/0/1/0/1/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e288C(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e288M(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e289(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e289M(s, f) : e289C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e289M : TinyExpressionNeutralParser::e289C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7292:7302:body/2/0/1/0/1/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e289C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e289M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e290(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e290M(s, f) : e290C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e290M : TinyExpressionNeutralParser::e290C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Function", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7315:7318:body/3/literal", false, true, "text", false, K210);
    }
    private static Match e290C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e290M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e291(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e291M(s, f) : e291C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e291M : TinyExpressionNeutralParser::e291C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Name", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7484:7505:body/seq", false, false, "text", false, K4);
    }
    private static Match e291C(Session s, Frame f) {
        return s.sequence(f, K434, K96);
    }
    private static Match e291M(Session s, Frame f) {
        return s.sequence(f, K434, K96);
    }
    private static Match e292(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e292M(s, f) : e292C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e292M : TinyExpressionNeutralParser::e292C, K435, K370, K78, K79, K79, "TinyExpressionNeutral::Name", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7484:7505:body/0/group", false, false, "text", false, K436);
    }
    private static Match e292C(Session s, Frame f) {
        return e293(s, f);
    }
    private static Match e292M(Session s, Frame f) {
        return e293(s, f);
    }
    private static Match e293(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e293M(s, f) : e293C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e293M : TinyExpressionNeutralParser::e293C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Name", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7486:7503:body/0/0/choice", false, false, "text", false, K437);
    }
    private static Match e293C(Session s, Frame f) {
        return s.choice(f,K438,false,null,false);
    }
    private static Match e293M(Session s, Frame f) {
        return s.choice(f,K438,false,null,false);
    }
    private static Match e294(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e294M(s, f) : e294C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e294M : TinyExpressionNeutralParser::e294C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Name", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7486:7491:body/0/0/0/tokenRef", false, true, "text", false, K439);
    }
    private static Match e294C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K440,K441);
    }
    private static Match e294M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K440,K441);
    }
    private static Match e295(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e295M(s, f) : e295C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e295M : TinyExpressionNeutralParser::e295C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Name", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7494:7503:body/0/0/1/tokenRef", false, true, "text", false, K442);
    }
    private static Match e295C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K426,K427);
    }
    private static Match e295M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K426,K427);
    }
    private static Match e296(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e296M(s, f) : e296C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e296M : TinyExpressionNeutralParser::e296C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7595:8166:body/choice", false, false, "mixed", true, K4);
    }
    private static Match e296C(Session s, Frame f) {
        return s.choice(f,K454,false,null,false,K447,K453);
    }
    private static Match e296M(Session s, Frame f) {
        return s.choice(f,K454,false,null,false,K447,K453);
    }
    private static Match e297(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e297M(s, f) : e297C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e297M : TinyExpressionNeutralParser::e297C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7595:7820:body/0/seq", false, false, "mixed", true, K449);
    }
    private static Match e297C(Session s, Frame f) {
        return s.sequence(f, K455, K216);
    }
    private static Match e297M(Session s, Frame f) {
        return s.sequence(f, K455, K216);
    }
    private static Match e298(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e298M(s, f) : e298C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e298M : TinyExpressionNeutralParser::e298C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7595:7605:body/0/0/literal", false, true, "text", false, K456);
    }
    private static Match e298C(Session s, Frame f) {
        return s.literal(f, "external", true, false, K457);
    }
    private static Match e298M(Session s, Frame f) {
        return s.literal(f, "external", true, false, K457);
    }
    private static Match e299(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e299M(s, f) : e299C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e299M : TinyExpressionNeutralParser::e299C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7606:7630:body/0/1/optional", true, false, "text", false, K458);
    }
    private static Match e299C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e300);
    }
    private static Match e299M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e300);
    }
    private static Match e300(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e300M(s, f) : e300C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e300M : TinyExpressionNeutralParser::e300C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7608:7628:body/0/1/0/seq", false, false, "text", false, K459);
    }
    private static Match e300C(Session s, Frame f) {
        return s.sequence(f, K460, K127);
    }
    private static Match e300M(Session s, Frame f) {
        return s.sequence(f, K460, K127);
    }
    private static Match e301(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e301M(s, f) : e301C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e301M : TinyExpressionNeutralParser::e301C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7608:7619:body/0/1/0/0/literal", false, true, "text", false, K458);
    }
    private static Match e301C(Session s, Frame f) {
        return s.literal(f, "returning", true, false, K461);
    }
    private static Match e301M(Session s, Frame f) {
        return s.literal(f, "returning", true, false, K461);
    }
    private static Match e302(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e302M(s, f) : e302C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e302M : TinyExpressionNeutralParser::e302C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7620:7628:body/0/1/0/1/optional", true, false, "text", false, K135);
    }
    private static Match e302C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e303);
    }
    private static Match e302M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e303);
    }
    private static Match e303(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e303M(s, f) : e303C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e303M : TinyExpressionNeutralParser::e303C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7622:7626:body/0/1/0/1/0/literal", false, true, "text", false, K135);
    }
    private static Match e303C(Session s, Frame f) {
        return s.literal(f, "as", true, false, K136);
    }
    private static Match e303M(Session s, Frame f) {
        return s.literal(f, "as", true, false, K136);
    }
    private static Match e304(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e304M(s, f) : e304C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e304M : TinyExpressionNeutralParser::e304C, K462, K171, K78, K79, K79, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7631:7647:body/0/2/tokenRef", false, true, "text", false, K219);
    }
    private static Match e304C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K220,K221);
    }
    private static Match e304M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K220,K221);
    }
    private static Match e305(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e305M(s, f) : e305C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e305M : TinyExpressionNeutralParser::e305C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7654:7661:body/0/3/optional", true, false, "text", false, K343);
    }
    private static Match e305C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e306);
    }
    private static Match e305M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e306);
    }
    private static Match e306(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e306M(s, f) : e306C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e306M : TinyExpressionNeutralParser::e306C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7656:7659:body/0/3/0/literal", false, true, "text", false, K343);
    }
    private static Match e306C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K344);
    }
    private static Match e306M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K344);
    }
    private static Match e307(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e307M(s, f) : e307C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e307M : TinyExpressionNeutralParser::e307C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7668:7732:body/0/4/group", false, false, "mixed", true, K125);
    }
    private static Match e307C(Session s, Frame f) {
        return e308(s, f);
    }
    private static Match e307M(Session s, Frame f) {
        return e308(s, f);
    }
    private static Match e308(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e308M(s, f) : e308C(s, f); s.progress(f); return s.tree ? s.project(r, true) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e308M : TinyExpressionNeutralParser::e308C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7670:7724:body/0/4/0/choice", false, false, "mixed", false, K125);
    }
    private static Match e308C(Session s, Frame f) {
        return s.choice(f,K463,false,null,false);
    }
    private static Match e308M(Session s, Frame f) {
        return s.choice(f,K463,false,null,false);
    }
    private static Match e309(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e309M(s, f) : e309C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e309M : TinyExpressionNeutralParser::e309C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7670:7705:body/0/4/0/0/seq", false, false, "node", true, K125);
    }
    private static Match e309C(Session s, Frame f) {
        return s.sequence(f, K464, K107);
    }
    private static Match e309M(Session s, Frame f) {
        return s.sequence(f, K464, K107);
    }
    private static Match e310(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e310M(s, f) : e310C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e310M : TinyExpressionNeutralParser::e310C, K465, K124, K78, K79, K79, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7670:7679:body/0/4/0/0/0/ruleRef", false, false, "node", false, K80);
    }
    private static Match e310C(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e310M(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e311(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e311M(s, f) : e311C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e311M : TinyExpressionNeutralParser::e311C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7691:7694:body/0/4/0/0/1/literal", false, true, "text", false, K125);
    }
    private static Match e311C(Session s, Frame f) {
        return s.literal(f, "#", true, false, K129);
    }
    private static Match e311M(Session s, Frame f) {
        return s.literal(f, "#", true, false, K129);
    }
    private static Match e312(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e312M(s, f) : e312C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e312M : TinyExpressionNeutralParser::e312C, K466, K157, K78, K79, K79, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7695:7705:body/0/4/0/0/2/tokenRef", false, true, "text", false, K132);
    }
    private static Match e312C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e312M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e313(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e313M(s, f) : e313C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e313M : TinyExpressionNeutralParser::e313C, K467, K157, K78, K79, K79, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7714:7724:body/0/4/0/1/tokenRef", false, true, "textAlternative", false, K132);
    }
    private static Match e313C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e313M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e314(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e314M(s, f) : e314C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e314M : TinyExpressionNeutralParser::e314C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7739:7742:body/0/5/literal", false, true, "text", false, K201);
    }
    private static Match e314C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e314M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e315(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e315M(s, f) : e315C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e315M : TinyExpressionNeutralParser::e315C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7743:7816:body/0/6/optional", true, false, "node", true, K150);
    }
    private static Match e315C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e316);
    }
    private static Match e315M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e316);
    }
    private static Match e316(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e316M(s, f) : e316C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e316M : TinyExpressionNeutralParser::e316C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7745:7814:body/0/6/0/seq", false, false, "node", true, K4);
    }
    private static Match e316C(Session s, Frame f) {
        return s.sequence(f, K468, K127);
    }
    private static Match e316M(Session s, Frame f) {
        return s.sequence(f, K468, K127);
    }
    private static Match e317(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e317M(s, f) : e317C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e317M : TinyExpressionNeutralParser::e317C, K469, K361, K78, K79, K79, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7745:7769:body/0/6/0/0/group", false, false, "node", false, K320);
    }
    private static Match e317C(Session s, Frame f) {
        return e318(s, f);
    }
    private static Match e317M(Session s, Frame f) {
        return e318(s, f);
    }
    private static Match e318(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e318M(s, f) : e318C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e318M : TinyExpressionNeutralParser::e318C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7747:7767:body/0/6/0/0/0/choice", false, false, "node", false, K68);
    }
    private static Match e318C(Session s, Frame f) {
        return s.choice(f,K470,false,null,false);
    }
    private static Match e318M(Session s, Frame f) {
        return s.choice(f,K470,false,null,false);
    }
    private static Match e319(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e319M(s, f) : e319C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e319M : TinyExpressionNeutralParser::e319C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7747:7754:body/0/6/0/0/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e319C(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e319M(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e320(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e320M(s, f) : e320C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e320M : TinyExpressionNeutralParser::e320C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7757:7767:body/0/6/0/0/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e320C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e320M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e321(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e321M(s, f) : e321C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e321M : TinyExpressionNeutralParser::e321C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7776:7814:body/0/6/0/1/repeat", true, false, "node", true, K206);
    }
    private static Match e321C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e322, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e321M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e322, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e322(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e322M(s, f) : e322C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e322M : TinyExpressionNeutralParser::e322C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7778:7806:body/0/6/0/1/0/seq", false, false, "node", false, K206);
    }
    private static Match e322C(Session s, Frame f) {
        return s.sequence(f, K471, K127);
    }
    private static Match e322M(Session s, Frame f) {
        return s.sequence(f, K471, K127);
    }
    private static Match e323(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e323M(s, f) : e323C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e323M : TinyExpressionNeutralParser::e323C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7778:7781:body/0/6/0/1/0/0/literal", false, true, "text", false, K206);
    }
    private static Match e323C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e323M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e324(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e324M(s, f) : e324C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e324M : TinyExpressionNeutralParser::e324C, K472, K361, K78, K79, K79, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7782:7806:body/0/6/0/1/0/1/group", false, false, "node", false, K320);
    }
    private static Match e324C(Session s, Frame f) {
        return e325(s, f);
    }
    private static Match e324M(Session s, Frame f) {
        return e325(s, f);
    }
    private static Match e325(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e325M(s, f) : e325C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e325M : TinyExpressionNeutralParser::e325C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7784:7804:body/0/6/0/1/0/1/0/choice", false, false, "node", false, K68);
    }
    private static Match e325C(Session s, Frame f) {
        return s.choice(f,K473,false,null,false);
    }
    private static Match e325M(Session s, Frame f) {
        return s.choice(f,K473,false,null,false);
    }
    private static Match e326(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e326M(s, f) : e326C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e326M : TinyExpressionNeutralParser::e326C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7784:7791:body/0/6/0/1/0/1/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e326C(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e326M(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e327(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e327M(s, f) : e327C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e327M : TinyExpressionNeutralParser::e327C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7794:7804:body/0/6/0/1/0/1/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e327C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e327M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e328(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e328M(s, f) : e328C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e328M : TinyExpressionNeutralParser::e328C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7817:7820:body/0/7/literal", false, true, "text", false, K210);
    }
    private static Match e328C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e328M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e329(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e329M(s, f) : e329C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e329M : TinyExpressionNeutralParser::e329C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7827:7994:body/1/seq", false, false, "mixed", true, K449);
    }
    private static Match e329C(Session s, Frame f) {
        return s.sequence(f, K474, K119);
    }
    private static Match e329M(Session s, Frame f) {
        return s.sequence(f, K474, K119);
    }
    private static Match e330(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e330M(s, f) : e330C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e330M : TinyExpressionNeutralParser::e330C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7827:7837:body/1/0/literal", false, true, "text", false, K456);
    }
    private static Match e330C(Session s, Frame f) {
        return s.literal(f, "external", true, false, K457);
    }
    private static Match e330M(Session s, Frame f) {
        return s.literal(f, "external", true, false, K457);
    }
    private static Match e331(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e331M(s, f) : e331C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e331M : TinyExpressionNeutralParser::e331C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7838:7841:body/1/1/literal", false, true, "text", false, K343);
    }
    private static Match e331C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K344);
    }
    private static Match e331M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K344);
    }
    private static Match e332(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e332M(s, f) : e332C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e332M : TinyExpressionNeutralParser::e332C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7842:7906:body/1/2/group", false, false, "mixed", true, K125);
    }
    private static Match e332C(Session s, Frame f) {
        return e333(s, f);
    }
    private static Match e332M(Session s, Frame f) {
        return e333(s, f);
    }
    private static Match e333(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e333M(s, f) : e333C(s, f); s.progress(f); return s.tree ? s.project(r, true) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e333M : TinyExpressionNeutralParser::e333C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7844:7898:body/1/2/0/choice", false, false, "mixed", false, K125);
    }
    private static Match e333C(Session s, Frame f) {
        return s.choice(f,K475,false,null,false);
    }
    private static Match e333M(Session s, Frame f) {
        return s.choice(f,K475,false,null,false);
    }
    private static Match e334(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e334M(s, f) : e334C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e334M : TinyExpressionNeutralParser::e334C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7844:7879:body/1/2/0/0/seq", false, false, "node", true, K125);
    }
    private static Match e334C(Session s, Frame f) {
        return s.sequence(f, K476, K107);
    }
    private static Match e334M(Session s, Frame f) {
        return s.sequence(f, K476, K107);
    }
    private static Match e335(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e335M(s, f) : e335C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e335M : TinyExpressionNeutralParser::e335C, K477, K124, K78, K79, K79, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7844:7853:body/1/2/0/0/0/ruleRef", false, false, "node", false, K80);
    }
    private static Match e335C(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e335M(Session s, Frame f) {
        return parseClassName_3(s, f);
    }
    private static Match e336(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e336M(s, f) : e336C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e336M : TinyExpressionNeutralParser::e336C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7865:7868:body/1/2/0/0/1/literal", false, true, "text", false, K125);
    }
    private static Match e336C(Session s, Frame f) {
        return s.literal(f, "#", true, false, K129);
    }
    private static Match e336M(Session s, Frame f) {
        return s.literal(f, "#", true, false, K129);
    }
    private static Match e337(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e337M(s, f) : e337C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e337M : TinyExpressionNeutralParser::e337C, K478, K157, K78, K79, K79, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7869:7879:body/1/2/0/0/2/tokenRef", false, true, "text", false, K132);
    }
    private static Match e337C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e337M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e338(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e338M(s, f) : e338C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e338M : TinyExpressionNeutralParser::e338C, K479, K157, K78, K79, K79, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7888:7898:body/1/2/0/1/tokenRef", false, true, "textAlternative", false, K132);
    }
    private static Match e338C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e338M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e339(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e339M(s, f) : e339C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e339M : TinyExpressionNeutralParser::e339C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7913:7916:body/1/3/literal", false, true, "text", false, K201);
    }
    private static Match e339C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e339M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e340(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e340M(s, f) : e340C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e340M : TinyExpressionNeutralParser::e340C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7917:7990:body/1/4/optional", true, false, "node", true, K150);
    }
    private static Match e340C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e341);
    }
    private static Match e340M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e341);
    }
    private static Match e341(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e341M(s, f) : e341C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e341M : TinyExpressionNeutralParser::e341C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7919:7988:body/1/4/0/seq", false, false, "node", true, K4);
    }
    private static Match e341C(Session s, Frame f) {
        return s.sequence(f, K480, K127);
    }
    private static Match e341M(Session s, Frame f) {
        return s.sequence(f, K480, K127);
    }
    private static Match e342(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e342M(s, f) : e342C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e342M : TinyExpressionNeutralParser::e342C, K481, K361, K78, K79, K79, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7919:7943:body/1/4/0/0/group", false, false, "node", false, K320);
    }
    private static Match e342C(Session s, Frame f) {
        return e343(s, f);
    }
    private static Match e342M(Session s, Frame f) {
        return e343(s, f);
    }
    private static Match e343(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e343M(s, f) : e343C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e343M : TinyExpressionNeutralParser::e343C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7921:7941:body/1/4/0/0/0/choice", false, false, "node", false, K68);
    }
    private static Match e343C(Session s, Frame f) {
        return s.choice(f,K482,false,null,false);
    }
    private static Match e343M(Session s, Frame f) {
        return s.choice(f,K482,false,null,false);
    }
    private static Match e344(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e344M(s, f) : e344C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e344M : TinyExpressionNeutralParser::e344C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7921:7928:body/1/4/0/0/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e344C(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e344M(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e345(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e345M(s, f) : e345C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e345M : TinyExpressionNeutralParser::e345C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7931:7941:body/1/4/0/0/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e345C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e345M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e346(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e346M(s, f) : e346C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e346M : TinyExpressionNeutralParser::e346C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7950:7988:body/1/4/0/1/repeat", true, false, "node", true, K206);
    }
    private static Match e346C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e347, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e346M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e347, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e347(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e347M(s, f) : e347C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e347M : TinyExpressionNeutralParser::e347C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7952:7980:body/1/4/0/1/0/seq", false, false, "node", false, K206);
    }
    private static Match e347C(Session s, Frame f) {
        return s.sequence(f, K483, K127);
    }
    private static Match e347M(Session s, Frame f) {
        return s.sequence(f, K483, K127);
    }
    private static Match e348(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e348M(s, f) : e348C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e348M : TinyExpressionNeutralParser::e348C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7952:7955:body/1/4/0/1/0/0/literal", false, true, "text", false, K206);
    }
    private static Match e348C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e348M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e349(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e349M(s, f) : e349C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e349M : TinyExpressionNeutralParser::e349C, K484, K361, K78, K79, K79, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7956:7980:body/1/4/0/1/0/1/group", false, false, "node", false, K320);
    }
    private static Match e349C(Session s, Frame f) {
        return e350(s, f);
    }
    private static Match e349M(Session s, Frame f) {
        return e350(s, f);
    }
    private static Match e350(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e350M(s, f) : e350C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e350M : TinyExpressionNeutralParser::e350C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7958:7978:body/1/4/0/1/0/1/0/choice", false, false, "node", false, K68);
    }
    private static Match e350C(Session s, Frame f) {
        return s.choice(f,K485,false,null,false);
    }
    private static Match e350M(Session s, Frame f) {
        return s.choice(f,K485,false,null,false);
    }
    private static Match e351(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e351M(s, f) : e351C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e351M : TinyExpressionNeutralParser::e351C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7958:7965:body/1/4/0/1/0/1/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e351C(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e351M(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e352(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e352M(s, f) : e352C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e352M : TinyExpressionNeutralParser::e352C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7968:7978:body/1/4/0/1/0/1/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e352C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e352M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e353(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e353M(s, f) : e353C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e353M : TinyExpressionNeutralParser::e353C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7991:7994:body/1/5/literal", false, true, "text", false, K210);
    }
    private static Match e353C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e353M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e354(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e354M(s, f) : e354C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e354M : TinyExpressionNeutralParser::e354C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8001:8166:body/2/seq", false, false, "mixed", true, K486);
    }
    private static Match e354C(Session s, Frame f) {
        return s.sequence(f, K487, K196);
    }
    private static Match e354M(Session s, Frame f) {
        return s.sequence(f, K487, K196);
    }
    private static Match e355(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e355M(s, f) : e355C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e355M : TinyExpressionNeutralParser::e355C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8001:8011:body/2/0/literal", false, true, "text", false, K456);
    }
    private static Match e355C(Session s, Frame f) {
        return s.literal(f, "external", true, false, K457);
    }
    private static Match e355M(Session s, Frame f) {
        return s.literal(f, "external", true, false, K457);
    }
    private static Match e356(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e356M(s, f) : e356C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e356M : TinyExpressionNeutralParser::e356C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8012:8078:body/2/1/group", false, false, "mixed", true, K125);
    }
    private static Match e356C(Session s, Frame f) {
        return e357(s, f);
    }
    private static Match e356M(Session s, Frame f) {
        return e357(s, f);
    }
    private static Match e357(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e357M(s, f) : e357C(s, f); s.progress(f); return s.tree ? s.project(r, true) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e357M : TinyExpressionNeutralParser::e357C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8014:8070:body/2/1/0/choice", false, false, "mixed", false, K125);
    }
    private static Match e357C(Session s, Frame f) {
        return s.choice(f,K488,false,null,false);
    }
    private static Match e357M(Session s, Frame f) {
        return s.choice(f,K488,false,null,false);
    }
    private static Match e358(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e358M(s, f) : e358C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e358M : TinyExpressionNeutralParser::e358C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8014:8055:body/2/1/0/0/seq", false, false, "node", true, K125);
    }
    private static Match e358C(Session s, Frame f) {
        return s.sequence(f, K489, K107);
    }
    private static Match e358M(Session s, Frame f) {
        return s.sequence(f, K489, K107);
    }
    private static Match e359(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e359M(s, f) : e359C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e359M : TinyExpressionNeutralParser::e359C, K490, K124, K78, K79, K79, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8014:8029:body/2/1/0/0/0/ruleRef", false, false, "node", false, K80);
    }
    private static Match e359C(Session s, Frame f) {
        return parseCalleeClassName_35(s, f);
    }
    private static Match e359M(Session s, Frame f) {
        return parseCalleeClassName_35(s, f);
    }
    private static Match e360(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e360M(s, f) : e360C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e360M : TinyExpressionNeutralParser::e360C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8041:8044:body/2/1/0/0/1/literal", false, true, "text", false, K125);
    }
    private static Match e360C(Session s, Frame f) {
        return s.literal(f, "#", true, false, K129);
    }
    private static Match e360M(Session s, Frame f) {
        return s.literal(f, "#", true, false, K129);
    }
    private static Match e361(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e361M(s, f) : e361C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e361M : TinyExpressionNeutralParser::e361C, K491, K157, K78, K79, K79, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8045:8055:body/2/1/0/0/2/tokenRef", false, true, "text", false, K132);
    }
    private static Match e361C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e361M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e362(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e362M(s, f) : e362C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e362M : TinyExpressionNeutralParser::e362C, K492, K157, K78, K79, K79, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8064:8070:body/2/1/0/1/tokenRef", false, true, "textAlternative", false, K493);
    }
    private static Match e362C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K494,K495);
    }
    private static Match e362M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K494,K495);
    }
    private static Match e363(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e363M(s, f) : e363C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e363M : TinyExpressionNeutralParser::e363C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8085:8088:body/2/2/literal", false, true, "text", false, K201);
    }
    private static Match e363C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e363M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e364(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e364M(s, f) : e364C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e364M : TinyExpressionNeutralParser::e364C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8089:8162:body/2/3/optional", true, false, "node", true, K150);
    }
    private static Match e364C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e365);
    }
    private static Match e364M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e365);
    }
    private static Match e365(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e365M(s, f) : e365C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e365M : TinyExpressionNeutralParser::e365C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8091:8160:body/2/3/0/seq", false, false, "node", true, K4);
    }
    private static Match e365C(Session s, Frame f) {
        return s.sequence(f, K496, K127);
    }
    private static Match e365M(Session s, Frame f) {
        return s.sequence(f, K496, K127);
    }
    private static Match e366(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e366M(s, f) : e366C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e366M : TinyExpressionNeutralParser::e366C, K497, K361, K78, K79, K79, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8091:8115:body/2/3/0/0/group", false, false, "node", false, K320);
    }
    private static Match e366C(Session s, Frame f) {
        return e367(s, f);
    }
    private static Match e366M(Session s, Frame f) {
        return e367(s, f);
    }
    private static Match e367(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e367M(s, f) : e367C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e367M : TinyExpressionNeutralParser::e367C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8093:8113:body/2/3/0/0/0/choice", false, false, "node", false, K68);
    }
    private static Match e367C(Session s, Frame f) {
        return s.choice(f,K498,false,null,false);
    }
    private static Match e367M(Session s, Frame f) {
        return s.choice(f,K498,false,null,false);
    }
    private static Match e368(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e368M(s, f) : e368C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e368M : TinyExpressionNeutralParser::e368C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8093:8100:body/2/3/0/0/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e368C(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e368M(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e369(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e369M(s, f) : e369C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e369M : TinyExpressionNeutralParser::e369C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8103:8113:body/2/3/0/0/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e369C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e369M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e370(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e370M(s, f) : e370C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e370M : TinyExpressionNeutralParser::e370C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8122:8160:body/2/3/0/1/repeat", true, false, "node", true, K206);
    }
    private static Match e370C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e371, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e370M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e371, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e371(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e371M(s, f) : e371C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e371M : TinyExpressionNeutralParser::e371C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8124:8152:body/2/3/0/1/0/seq", false, false, "node", false, K206);
    }
    private static Match e371C(Session s, Frame f) {
        return s.sequence(f, K499, K127);
    }
    private static Match e371M(Session s, Frame f) {
        return s.sequence(f, K499, K127);
    }
    private static Match e372(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e372M(s, f) : e372C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e372M : TinyExpressionNeutralParser::e372C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8124:8127:body/2/3/0/1/0/0/literal", false, true, "text", false, K206);
    }
    private static Match e372C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e372M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e373(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e373M(s, f) : e373C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e373M : TinyExpressionNeutralParser::e373C, K500, K361, K78, K79, K79, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8128:8152:body/2/3/0/1/0/1/group", false, false, "node", false, K320);
    }
    private static Match e373C(Session s, Frame f) {
        return e374(s, f);
    }
    private static Match e373M(Session s, Frame f) {
        return e374(s, f);
    }
    private static Match e374(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e374M(s, f) : e374C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e374M : TinyExpressionNeutralParser::e374C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8130:8150:body/2/3/0/1/0/1/0/choice", false, false, "node", false, K68);
    }
    private static Match e374C(Session s, Frame f) {
        return s.choice(f,K501,false,null,false);
    }
    private static Match e374M(Session s, Frame f) {
        return s.choice(f,K501,false,null,false);
    }
    private static Match e375(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e375M(s, f) : e375C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e375M : TinyExpressionNeutralParser::e375C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8130:8137:body/2/3/0/1/0/1/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e375C(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e375M(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e376(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e376M(s, f) : e376C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e376M : TinyExpressionNeutralParser::e376C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8140:8150:body/2/3/0/1/0/1/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e376C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e376M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e377(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e377M(s, f) : e377C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e377M : TinyExpressionNeutralParser::e377C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8163:8166:body/2/4/literal", false, true, "text", false, K210);
    }
    private static Match e377C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e377M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e378(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e378M(s, f) : e378C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e378M : TinyExpressionNeutralParser::e378C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::CalleeClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8239:8276:body/seq", false, false, "text", false, K4);
    }
    private static Match e378C(Session s, Frame f) {
        return s.sequence(f, K502, K127);
    }
    private static Match e378M(Session s, Frame f) {
        return s.sequence(f, K502, K127);
    }
    private static Match e379(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e379M(s, f) : e379C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e379M : TinyExpressionNeutralParser::e379C, K503, K143, K78, K79, K79, "TinyExpressionNeutral::CalleeClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8239:8245:body/0/tokenRef", false, true, "text", false, K493);
    }
    private static Match e379C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K494,K495);
    }
    private static Match e379M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K494,K495);
    }
    private static Match e380(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e380M(s, f) : e380C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e380M : TinyExpressionNeutralParser::e380C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::CalleeClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8252:8276:body/1/repeat", true, false, "text", false, K144);
    }
    private static Match e380C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e381, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e380M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e381, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e381(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e381M(s, f) : e381C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e381M : TinyExpressionNeutralParser::e381C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::CalleeClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8254:8268:body/1/0/seq", false, false, "text", false, K144);
    }
    private static Match e381C(Session s, Frame f) {
        return s.sequence(f, K504, K127);
    }
    private static Match e381M(Session s, Frame f) {
        return s.sequence(f, K504, K127);
    }
    private static Match e382(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e382M(s, f) : e382C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e382M : TinyExpressionNeutralParser::e382C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::CalleeClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8254:8257:body/1/0/0/literal", false, true, "text", false, K144);
    }
    private static Match e382C(Session s, Frame f) {
        return s.literal(f, ".", true, false, K146);
    }
    private static Match e382M(Session s, Frame f) {
        return s.literal(f, ".", true, false, K146);
    }
    private static Match e383(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e383M(s, f) : e383C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e383M : TinyExpressionNeutralParser::e383C, K505, K148, K78, K79, K79, "TinyExpressionNeutral::CalleeClassName", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8258:8268:body/1/0/1/tokenRef", false, true, "text", false, K132);
    }
    private static Match e383C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e383M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e384(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e384M(s, f) : e384C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e384M : TinyExpressionNeutralParser::e384C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8329:8466:body/seq", false, false, "node", true, K4);
    }
    private static Match e384C(Session s, Frame f) {
        return s.sequence(f, K506, K196);
    }
    private static Match e384M(Session s, Frame f) {
        return s.sequence(f, K506, K196);
    }
    private static Match e385(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e385M(s, f) : e385C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e385M : TinyExpressionNeutralParser::e385C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8329:8367:body/0/group", false, false, "text", true, K507);
    }
    private static Match e385C(Session s, Frame f) {
        return e386(s, f);
    }
    private static Match e385M(Session s, Frame f) {
        return e386(s, f);
    }
    private static Match e386(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e386M(s, f) : e386C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e386M : TinyExpressionNeutralParser::e386C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8331:8365:body/0/0/choice", false, false, "text", false, K507);
    }
    private static Match e386C(Session s, Frame f) {
        return s.choice(f,K512,false,null,false,K511);
    }
    private static Match e386M(Session s, Frame f) {
        return s.choice(f,K512,false,null,false,K511);
    }
    private static Match e387(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e387M(s, f) : e387C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e387M : TinyExpressionNeutralParser::e387C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8331:8352:body/0/0/0/seq", false, false, "text", true, K507);
    }
    private static Match e387C(Session s, Frame f) {
        return s.sequence(f, K513, K127);
    }
    private static Match e387M(Session s, Frame f) {
        return s.sequence(f, K513, K127);
    }
    private static Match e388(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e388M(s, f) : e388C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e388M : TinyExpressionNeutralParser::e388C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8331:8337:body/0/0/0/0/literal", false, true, "text", false, K514);
    }
    private static Match e388C(Session s, Frame f) {
        return s.literal(f, "call", true, false, K515);
    }
    private static Match e388M(Session s, Frame f) {
        return s.literal(f, "call", true, false, K515);
    }
    private static Match e389(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e389M(s, f) : e389C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e389M : TinyExpressionNeutralParser::e389C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8338:8352:body/0/0/0/1/optional", true, false, "text", false, K516);
    }
    private static Match e389C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e390);
    }
    private static Match e389M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e390);
    }
    private static Match e390(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e390M(s, f) : e390C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e390M : TinyExpressionNeutralParser::e390C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8340:8350:body/0/0/0/1/0/literal", false, true, "text", false, K516);
    }
    private static Match e390C(Session s, Frame f) {
        return s.literal(f, "internal", true, false, K517);
    }
    private static Match e390M(Session s, Frame f) {
        return s.literal(f, "internal", true, false, K517);
    }
    private static Match e391(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e391M(s, f) : e391C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e391M : TinyExpressionNeutralParser::e391C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8355:8365:body/0/0/1/literal", false, true, "text", false, K516);
    }
    private static Match e391C(Session s, Frame f) {
        return s.literal(f, "internal", true, false, K517);
    }
    private static Match e391M(Session s, Frame f) {
        return s.literal(f, "internal", true, false, K517);
    }
    private static Match e392(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e392M(s, f) : e392C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e392M : TinyExpressionNeutralParser::e392C, K518, K157, K78, K79, K79, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8368:8378:body/1/tokenRef", false, true, "text", false, K132);
    }
    private static Match e392C(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e392M(Session s, Frame f) {
        return org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.parse(s,f,K133,K134);
    }
    private static Match e393(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e393M(s, f) : e393C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e393M : TinyExpressionNeutralParser::e393C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8385:8388:body/2/literal", false, true, "text", false, K201);
    }
    private static Match e393C(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e393M(Session s, Frame f) {
        return s.literal(f, "(", true, false, K202);
    }
    private static Match e394(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e394M(s, f) : e394C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e394M : TinyExpressionNeutralParser::e394C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8389:8462:body/3/optional", true, false, "node", true, K150);
    }
    private static Match e394C(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e395);
    }
    private static Match e394M(Session s, Frame f) {
        return s.optional(f, TinyExpressionNeutralParser::e395);
    }
    private static Match e395(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e395M(s, f) : e395C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e395M : TinyExpressionNeutralParser::e395C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8391:8460:body/3/0/seq", false, false, "node", true, K4);
    }
    private static Match e395C(Session s, Frame f) {
        return s.sequence(f, K519, K127);
    }
    private static Match e395M(Session s, Frame f) {
        return s.sequence(f, K519, K127);
    }
    private static Match e396(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e396M(s, f) : e396C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e396M : TinyExpressionNeutralParser::e396C, K520, K361, K78, K79, K79, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8391:8415:body/3/0/0/group", false, false, "node", false, K320);
    }
    private static Match e396C(Session s, Frame f) {
        return e397(s, f);
    }
    private static Match e396M(Session s, Frame f) {
        return e397(s, f);
    }
    private static Match e397(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e397M(s, f) : e397C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e397M : TinyExpressionNeutralParser::e397C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8393:8413:body/3/0/0/0/choice", false, false, "node", false, K68);
    }
    private static Match e397C(Session s, Frame f) {
        return s.choice(f,K521,false,null,false);
    }
    private static Match e397M(Session s, Frame f) {
        return s.choice(f,K521,false,null,false);
    }
    private static Match e398(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e398M(s, f) : e398C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e398M : TinyExpressionNeutralParser::e398C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8393:8400:body/3/0/0/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e398C(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e398M(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e399(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e399M(s, f) : e399C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e399M : TinyExpressionNeutralParser::e399C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8403:8413:body/3/0/0/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e399C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e399M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e400(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e400M(s, f) : e400C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e400M : TinyExpressionNeutralParser::e400C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8422:8460:body/3/0/1/repeat", true, false, "node", true, K206);
    }
    private static Match e400C(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e401, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e400M(Session s, Frame f) {
        return s.repeat(f, TinyExpressionNeutralParser::e401, 0, Integer.MAX_VALUE, null, Trivia.NONE);
    }
    private static Match e401(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e401M(s, f) : e401C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e401M : TinyExpressionNeutralParser::e401C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8424:8452:body/3/0/1/0/seq", false, false, "node", false, K206);
    }
    private static Match e401C(Session s, Frame f) {
        return s.sequence(f, K522, K127);
    }
    private static Match e401M(Session s, Frame f) {
        return s.sequence(f, K522, K127);
    }
    private static Match e402(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e402M(s, f) : e402C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e402M : TinyExpressionNeutralParser::e402C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8424:8427:body/3/0/1/0/0/literal", false, true, "text", false, K206);
    }
    private static Match e402C(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e402M(Session s, Frame f) {
        return s.literal(f, ",", true, false, K208);
    }
    private static Match e403(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e403M(s, f) : e403C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e403M : TinyExpressionNeutralParser::e403C, K523, K361, K78, K79, K79, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8428:8452:body/3/0/1/0/1/group", false, false, "node", false, K320);
    }
    private static Match e403C(Session s, Frame f) {
        return e404(s, f);
    }
    private static Match e403M(Session s, Frame f) {
        return e404(s, f);
    }
    private static Match e404(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e404M(s, f) : e404C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e404M : TinyExpressionNeutralParser::e404C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8430:8450:body/3/0/1/0/1/0/choice", false, false, "node", false, K68);
    }
    private static Match e404C(Session s, Frame f) {
        return s.choice(f,K524,false,null,false);
    }
    private static Match e404M(Session s, Frame f) {
        return s.choice(f,K524,false,null,false);
    }
    private static Match e405(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e405M(s, f) : e405C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e405M : TinyExpressionNeutralParser::e405C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8430:8437:body/3/0/1/0/1/0/0/ruleRef", false, false, "node", false, K4);
    }
    private static Match e405C(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e405M(Session s, Frame f) {
        return parseTernary_37(s, f);
    }
    private static Match e406(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e406M(s, f) : e406C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e406M : TinyExpressionNeutralParser::e406C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8440:8450:body/3/0/1/0/1/0/1/ruleRef", false, false, "node", false, K4);
    }
    private static Match e406C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e406M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e407(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e407M(s, f) : e407C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e407M : TinyExpressionNeutralParser::e407C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Call", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8463:8466:body/4/literal", false, true, "text", false, K210);
    }
    private static Match e407C(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e407M(Session s, Frame f) {
        return s.literal(f, ")", true, false, K211);
    }
    private static Match e408(Session s, Frame f) {
        f.reset = false;
        if (s.bypassWrap) { Match r = f.matched ? e408M(s, f) : e408C(s, f); s.progress(f); return s.tree ? s.project(r, false) : r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e408M : TinyExpressionNeutralParser::e408C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Ternary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8570:8631:body/seq", false, false, "node", true, K4);
    }
    private static Match e408C(Session s, Frame f) {
        return s.sequence(f, K525, K196);
    }
    private static Match e408M(Session s, Frame f) {
        return s.sequence(f, K525, K196);
    }
    private static Match e409(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e409M(s, f) : e409C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e409M : TinyExpressionNeutralParser::e409C, K526, K401, K78, K79, K79, "TinyExpressionNeutral::Ternary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8570:8580:body/0/ruleRef", false, false, "node", false, K80);
    }
    private static Match e409C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e409M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e410(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e410M(s, f) : e410C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e410M : TinyExpressionNeutralParser::e410C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Ternary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8592:8595:body/1/literal", false, true, "text", false, K391);
    }
    private static Match e410C(Session s, Frame f) {
        return s.literal(f, "?", true, false, K392);
    }
    private static Match e410M(Session s, Frame f) {
        return s.literal(f, "?", true, false, K392);
    }
    private static Match e411(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e411M(s, f) : e411C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e411M : TinyExpressionNeutralParser::e411C, K527, K394, K78, K79, K79, "TinyExpressionNeutral::Ternary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8596:8606:body/2/ruleRef", false, false, "node", false, K80);
    }
    private static Match e411C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e411M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e412(Session s, Frame f) {
        if (s.bypassWrap) { Match r = f.matched ? e412M(s, f) : e412C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e412M : TinyExpressionNeutralParser::e412C, K69, K69, K69, K70, K70, "TinyExpressionNeutral::Ternary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8617:8620:body/3/literal", false, true, "text", false, K343);
    }
    private static Match e412C(Session s, Frame f) {
        return s.literal(f, ":", true, false, K344);
    }
    private static Match e412M(Session s, Frame f) {
        return s.literal(f, ":", true, false, K344);
    }
    private static Match e413(Session s, Frame f) {
        if (s.bypassCapture) { Match r = f.matched ? e413M(s, f) : e413C(s, f); s.progress(f); return r; }
        return s.capture(f, f.matched ? TinyExpressionNeutralParser::e413M : TinyExpressionNeutralParser::e413C, K528, K396, K78, K79, K79, "TinyExpressionNeutral::Ternary", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8621:8631:body/4/ruleRef", false, false, "node", false, K80);
    }
    private static Match e413C(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static Match e413M(Session s, Frame f) {
        return parseExpression_13(s, f);
    }
    private static final Ll1Machine.Op[] LL1 = ll1Table();
    private static Ll1Machine.Op[] ll1Table() {
        var ops = new Ll1Machine.Op[112];
        ll1Table0(ops);
        return ops;
    }
    private static void ll1Table0(Ll1Machine.Op[] ops) {
        ops[52] = Ll1Machine.sequence(null, new int[]{53});
        ops[53] = Ll1Machine.choice(null, 0, new Ll1Machine.Edge(54, new int[]{115,115}), new Ll1Machine.Edge(55, new int[]{83,83}));
        ops[54] = Ll1Machine.literal(null, "string", false);
        ops[55] = Ll1Machine.literal(null, "String", false);
    }
    private static final String[] K0 = new String[]{"Formula","CodeBlock","ImportDeclaration","ClassName","TypeRef","VariableDeclaration","Description","OnlyIfAbsent","Annotation","AnnotationParameter","MethodDeclaration","MethodParameters","MethodParameter","Expression","Infix","InfixOp","Membership","Operand","Postfix","Suffix","Slice","MemberCall","Primary","Numeral","Text","Variable","Cast","Paren","If","Match","Case","Default","Function","Name","External","CalleeClassName","Call","Ternary"};
    private static final Map<String,String> K1 = Map.ofEntries();
    private static final Fields K2 = new Fields(new Field("codeBlocks",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2502:2511:body/0/0/ruleRef/capture/0"},"node","list"),new Field("imports",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2528:2545:body/1/0/ruleRef/capture/0"},"node","list"),new Field("declarations",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2559:2578:body/2/0/ruleRef/capture/0"},"node","list"),new Field("annotations",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2601:2611:body/3/0/ruleRef/capture/0"},"node","list"),new Field("expression",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2627:2637:body/4/ruleRef/capture/0"},"mixed","scalar"),new Field("methods",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2652:2669:body/5/0/ruleRef/capture/0"},"node","list"));
    private static final Effect[] K3 = new Effect[]{};
    private static final Label[] K4 = new Label[]{};
    private static final Label[] K5 = new Label[]{Label.of("FormulaParser")};
    private static final Fields K6 = new Fields(new Field("source",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2743:2794:body/0/group/capture/0"},"text","scalar"));
    private static final Label[] K7 = new Label[]{Label.of("CodeBlockParser")};
    private static final Fields K8 = new Fields(new Field("className",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2893:2902:body/1/ruleRef/capture/0"},"node","scalar"),new Field("method",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2920:2930:body/2/0/1/tokenRef/capture/0"},"text","optional"),new Field("alias",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2946:2956:body/4/tokenRef/capture/0"},"text","scalar"));
    private static final Label[] K9 = new Label[]{Label.of("'import'"),Label.of("'as'"),Label.of("';'")};
    private static final Fields K10 = new Fields(new Field("head",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3034:3044:body/0/tokenRef/capture/0"},"text","scalar"),new Field("tail",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3057:3067:body/1/0/1/tokenRef/capture/0"},"text","list"));
    private static final Label[] K11 = new Label[]{Label.of("ClassNameParser")};
    private static final Fields K12 = new Fields(new Field("explicit",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3140:3142:body/0/0/tokenRef/capture/0"},"text","optional"),new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3155:3164:body/1/tokenRef/capture/0"},"text","scalar"));
    private static final Label[] K13 = new Label[]{Label.of("TypeRefParser")};
    private static final Fields K14 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3346:3356:body/2/tokenRef/capture/0"},"text","scalar"),new Field("type",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3365:3372:body/3/0/ruleRef/capture/0"},"node","optional"),new Field("onlyIfAbsent",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3395:3407:body/4/0/1/0/ruleRef/capture/0"},"node","optional"),new Field("value",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3424:3434:body/4/0/2/ruleRef/capture/0"},"mixed","optional"),new Field("description",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3450:3461:body/5/0/ruleRef/capture/0"},"text","optional"));
    private static final Label[] K15 = new Label[]{Label.of("'variable'"),Label.of("'var'"),Label.of("'$'"),Label.of("';'")};
    private static final Fields K16 = Fields.NONE;
    private static final Label[] K17 = new Label[]{Label.of("'description'"),Label.of("'='")};
    private static final Label[] K18 = new Label[]{Label.of("'if'"),Label.of("'not'"),Label.of("'exists'")};
    private static final Fields K19 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3671:3681:body/1/tokenRef/capture/0"},"text","scalar"),new Field("parameters",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3694:3713:body/3/0/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3732:3751:body/3/0/1/0/1/ruleRef/capture/0"},"node","list"));
    private static final Label[] K20 = new Label[]{Label.of("'@'"),Label.of("'('"),Label.of("')'")};
    private static final Fields K21 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3854:3864:body/0/tokenRef/capture/0"},"text","scalar"),new Field("value",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3875:3885:body/2/ruleRef/capture/0"},"mixed","scalar"));
    private static final Label[] K22 = new Label[]{Label.of("'='")};
    private static final Fields K23 = new Fields(new Field("type",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4021:4037:body/0/tokenRef/capture/0"},"text","scalar"),new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4044:4054:body/1/tokenRef/capture/0"},"text","scalar"),new Field("parameters",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4067:4083:body/3/0/ruleRef/capture/0"},"node","optional"),new Field("expression",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4106:4116:body/6/ruleRef/capture/0"},"mixed","scalar"));
    private static final Label[] K24 = new Label[]{Label.of("'('"),Label.of("')'"),Label.of("'{'"),Label.of("'}'")};
    private static final Fields K25 = new Fields(new Field("values",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4205:4220:body/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4235:4250:body/1/0/1/ruleRef/capture/0"},"node","list"));
    private static final Label[] K26 = new Label[]{Label.of("MethodParametersParser")};
    private static final Fields K27 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4339:4349:body/1/tokenRef/capture/0"},"text","scalar"),new Field("type",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4363:4379:body/2/0/1/tokenRef/capture/0"},"text","optional"));
    private static final Label[] K28 = new Label[]{Label.of("'$'")};
    private static final Label[] K29 = new Label[]{Label.of("'if'"),Label.of("'('"),Label.of("')'"),Label.of("'{'"),Label.of("'}'"),Label.of("'else'"),Label.of("'match'"),Label.of("','"),Label.of("'$'")};
    private static final Fields K30 = new Fields(new Field("items",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4988:4995:body/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5005:5012:body/1/0/0/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5020:5027:body/1/0/0/1/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5037:5047:body/1/0/1/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5063:5070:body/2/0/0/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5078:5085:body/2/0/0/1/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5095:5105:body/2/0/1/ruleRef/capture/0"},"mixed","list"));
    private static final Label[] K31 = new Label[]{Label.of("InfixParser")};
    private static final Label[] K32 = new Label[]{Label.of("'|'"),Label.of("'&'"),Label.of("'^'"),Label.of("'=='"),Label.of("'!='"),Label.of("'<='"),Label.of("'>='"),Label.of("'<'"),Label.of("'>'"),Label.of("'+'"),Label.of("'-'"),Label.of("'*'"),Label.of("'/'")};
    private static final Fields K33 = new Fields(new Field("candidates",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5330:5354:body/2/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5373:5397:body/3/0/1/group/capture/0"},"mixed","list"));
    private static final Label[] K34 = new Label[]{Label.of("'('"),Label.of("')'")};
    private static final Label[] K35 = new Label[]{Label.of("OperandParser")};
    private static final Fields K36 = new Fields(new Field("base",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5526:5533:body/0/ruleRef/capture/0"},"mixed","scalar"),new Field("suffixes",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5540:5546:body/1/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5559:5565:body/2/0/ruleRef/capture/0"},"mixed","list"));
    private static final Label[] K37 = new Label[]{Label.of("PostfixParser")};
    private static final Label[] K38 = new Label[]{Label.of("'['"),Label.of("':'"),Label.of("']'"),Label.of("'('"),Label.of("')'")};
    private static final Fields K39 = new Fields(new Field("start",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5679:5689:body/1/0/ruleRef/capture/0"},"mixed","optional"),new Field("end",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5705:5715:body/3/0/ruleRef/capture/0"},"mixed","optional"),new Field("step",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5729:5739:body/4/0/1/ruleRef/capture/0"},"mixed","optional"));
    private static final Label[] K40 = new Label[]{Label.of("'['"),Label.of("':'"),Label.of("']'")};
    private static final Fields K41 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5816:5822:body/0/tokenRef/capture/0"},"text","scalar"),new Field("args",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5835:5859:body/2/0/0/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5872:5896:body/2/0/1/0/1/group/capture/0"},"mixed","list"));
    private static final Fields K42 = new Fields(new Field("text",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6116:6122:body/0/tokenRef/capture/0"},"text","scalar"));
    private static final Label[] K43 = new Label[]{Label.of("NumeralParser")};
    private static final Fields K44 = new Fields(new Field("text",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6175:6181:body/0/tokenRef/capture/0"},"text","scalar"));
    private static final Label[] K45 = new Label[]{Label.of("TextParser")};
    private static final Fields K46 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6252:6262:body/1/tokenRef/capture/0"},"text","scalar"),new Field("type",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6271:6278:body/2/0/ruleRef/capture/0"},"node","optional"));
    private static final Fields K47 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6369:6379:body/4/tokenRef/capture/0"},"text","scalar"));
    private static final Label[] K48 = new Label[]{Label.of("'('"),Label.of("'string'"),Label.of("'String'"),Label.of("')'"),Label.of("'$'")};
    private static final Fields K49 = new Fields(new Field("value",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6506:6516:body/1/ruleRef/capture/0"},"mixed","scalar"),new Field("thenExpr",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6530:6540:body/2/0/1/ruleRef/capture/0"},"mixed","optional"),new Field("elseExpr",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6555:6565:body/2/0/3/ruleRef/capture/0"},"mixed","optional"));
    private static final Fields K50 = new Fields(new Field("condition",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6658:6668:body/2/ruleRef/capture/0"},"mixed","scalar"),new Field("thenExpr",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6688:6698:body/5/ruleRef/capture/0"},"mixed","scalar"),new Field("elseExpr",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6724:6734:body/9/ruleRef/capture/0"},"mixed","scalar"));
    private static final Label[] K51 = new Label[]{Label.of("'if'"),Label.of("'('"),Label.of("')'"),Label.of("'{'"),Label.of("'}'"),Label.of("'else'")};
    private static final Fields K52 = new Fields(new Field("cases",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6872:6876:body/2/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6890:6894:body/3/0/1/ruleRef/capture/0"},"node","list"),new Field("defaultCase",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6908:6915:body/5/ruleRef/capture/0"},"node","scalar"));
    private static final Label[] K53 = new Label[]{Label.of("'match'"),Label.of("'{'"),Label.of("','"),Label.of("'}'")};
    private static final Fields K54 = new Fields(new Field("condition",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6990:7000:body/0/ruleRef/capture/0"},"mixed","scalar"),new Field("value",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7017:7027:body/2/ruleRef/capture/0"},"mixed","scalar"));
    private static final Label[] K55 = new Label[]{Label.of("'->'")};
    private static final Fields K56 = new Fields(new Field("value",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7102:7112:body/2/ruleRef/capture/0"},"mixed","scalar"));
    private static final Label[] K57 = new Label[]{Label.of("'default'"),Label.of("'->'")};
    private static final Fields K58 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7221:7230:body/0/tokenRef/capture/0"},"text","scalar"),new Field("args",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7243:7267:body/2/0/0/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7280:7304:body/2/0/1/0/1/group/capture/0"},"mixed","list"));
    private static final Fields K59 = new Fields(new Field("text",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7484:7505:body/0/group/capture/0"},"text","scalar"));
    private static final Label[] K60 = new Label[]{Label.of("NameParser")};
    private static final Fields K61 = new Fields(new Field("type",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7631:7647:body/0/2/tokenRef/capture/0"},"text","optional"),new Field("className",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7670:7679:body/0/4/0/0/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7844:7853:body/1/2/0/0/0/ruleRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8014:8029:body/2/1/0/0/0/ruleRef/capture/0"},"node","optional"),new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7695:7705:body/0/4/0/0/2/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7714:7724:body/0/4/0/1/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7869:7879:body/1/2/0/0/2/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7888:7898:body/1/2/0/1/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8045:8055:body/2/1/0/0/2/tokenRef/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8064:8070:body/2/1/0/1/tokenRef/capture/0"},"text","scalar"),new Field("args",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7745:7769:body/0/6/0/0/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7782:7806:body/0/6/0/1/0/1/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7919:7943:body/1/4/0/0/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7956:7980:body/1/4/0/1/0/1/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8091:8115:body/2/3/0/0/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8128:8152:body/2/3/0/1/0/1/group/capture/0"},"mixed","list"));
    private static final Label[] K62 = new Label[]{Label.of("'external'"),Label.of("'('"),Label.of("')'"),Label.of("':'")};
    private static final Fields K63 = new Fields(new Field("head",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8239:8245:body/0/tokenRef/capture/0"},"text","scalar"),new Field("tail",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8258:8268:body/1/0/1/tokenRef/capture/0"},"text","list"));
    private static final Label[] K64 = new Label[]{Label.of("CalleeClassNameParser")};
    private static final Fields K65 = new Fields(new Field("name",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8368:8378:body/1/tokenRef/capture/0"},"text","scalar"),new Field("args",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8391:8415:body/3/0/0/group/capture/0","expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8428:8452:body/3/0/1/0/1/group/capture/0"},"mixed","list"));
    private static final Label[] K66 = new Label[]{Label.of("'internal'"),Label.of("'('"),Label.of("')'")};
    private static final Fields K67 = new Fields(new Field("condition",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8570:8580:body/0/ruleRef/capture/0"},"mixed","scalar"),new Field("thenExpr",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8596:8606:body/2/ruleRef/capture/0"},"mixed","scalar"),new Field("elseExpr",new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8621:8631:body/4/ruleRef/capture/0"},"mixed","scalar"));
    private static final Label[] K68 = new Label[]{Label.of("'?'"),Label.of("':'")};
    private static final String[] K69 = new String[]{};
    private static final boolean[] K70 = new boolean[]{};
    private static final Delimiters K71 = new Delimiters(false,new Delimiter("characters",null,null,new int[]{9,10,11,12,13,32},null,null),new Delimiter("lineComment","//",null,new int[]{},null,null),new Delimiter("blockComment","/*","*/",new int[]{},null,null));
    private static final Delimiters[] K72 = new Delimiters[]{K71,K71,K71,K71,K71,K71,K71};
    private static final Trivia K73 = new Trivia(K71,null,K72,null,null);
    private static final Call[] K74 = new Call[]{TinyExpressionNeutralParser::e1,TinyExpressionNeutralParser::e3,TinyExpressionNeutralParser::e5,TinyExpressionNeutralParser::e7,TinyExpressionNeutralParser::e9,TinyExpressionNeutralParser::e10,TinyExpressionNeutralParser::e12};
    private static final Label[] K75 = new Label[]{Label.of("Repeat")};
    private static final String[] K76 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2502:2511:body/0/0/ruleRef/capture/0"};
    private static final String[] K77 = new String[]{"codeBlocks"};
    private static final String[] K78 = new String[]{"consumedExtent"};
    private static final boolean[] K79 = new boolean[]{false};
    private static final Label[] K80 = new Label[]{Label.of("__CaptureSite")};
    private static final String[] K81 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2528:2545:body/1/0/ruleRef/capture/0"};
    private static final String[] K82 = new String[]{"imports"};
    private static final String[] K83 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2559:2578:body/2/0/ruleRef/capture/0"};
    private static final String[] K84 = new String[]{"declarations"};
    private static final Label[] K85 = new Label[]{Label.of("'$'"),Label.of("';'")};
    private static final String[] K86 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2601:2611:body/3/0/ruleRef/capture/0"};
    private static final String[] K87 = new String[]{"annotations"};
    private static final String[] K88 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2627:2637:body/4/ruleRef/capture/0"};
    private static final String[] K89 = new String[]{"expression"};
    private static final String[] K90 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2652:2669:body/5/0/ruleRef/capture/0"};
    private static final String[] K91 = new String[]{"methods"};
    private static final Label[] K92 = new Label[]{Label.of("EOFParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K93 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EOF,"",0,0,List.of())))))));
    private static final Label K94 = Label.of("EOFParser");
    private static final Delimiters[] K95 = new Delimiters[]{K71};
    private static final Trivia K96 = new Trivia(K71,null,K95,null,null);
    private static final Call[] K97 = new Call[]{TinyExpressionNeutralParser::e14};
    private static final String[] K98 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2743:2794:body/0/group/capture/0"};
    private static final String[] K99 = new String[]{"source"};
    private static final Label[] K100 = new Label[]{Label.of("CodeBlockGroup0Parser"),Label.of("__CaptureSite")};
    private static final Label[] K101 = new Label[]{Label.of("CodeBlockGroup0Parser")};
    private static final Call[] K102 = new Call[]{TinyExpressionNeutralParser::e16,TinyExpressionNeutralParser::e17};
    private static final Label[] K103 = new Label[]{Label.of("LONG_CODE_BLOCKParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K104 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BOL,"",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CAPTURE,"fence",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",4,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"`",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,":",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r\n",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\n",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BOL,"",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BACKREF,"fence",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EOL,"",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.ANY,"",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BOL,"",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BACKREF,"fence",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r\n",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\n",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EOF,"",0,0,List.of())))))))))))))))));
    private static final Label K105 = Label.of("LONG_CODE_BLOCKParser");
    private static final Delimiters[] K106 = new Delimiters[]{K71,K71,K71};
    private static final Trivia K107 = new Trivia(K71,null,K106,null,null);
    private static final Call[] K108 = new Call[]{TinyExpressionNeutralParser::e18,TinyExpressionNeutralParser::e19,TinyExpressionNeutralParser::e20};
    private static final Label[] K109 = new Label[]{Label.of("CODE_STARTParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K110 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BOL,"",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"```",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,":",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r\n",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\n",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EOF,"",0,0,List.of())))))))))))))))));
    private static final Label K111 = Label.of("CODE_STARTParser");
    private static final Label[] K112 = new Label[]{Label.of("CODE_BODYParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K113 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"```",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.ANY,"",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LOOK,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"```",0,0,List.of())))))))))))))))))));
    private static final Label K114 = Label.of("CODE_BODYParser");
    private static final Label[] K115 = new Label[]{Label.of("CODE_ENDParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K116 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.BOL,"",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"```",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r\n",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\r",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\n",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EOF,"",0,0,List.of())))))))))))))))));
    private static final Label K117 = Label.of("CODE_ENDParser");
    private static final Delimiters[] K118 = new Delimiters[]{K71,K71,K71,K71,K71,K71};
    private static final Trivia K119 = new Trivia(K71,null,K118,null,null);
    private static final Call[] K120 = new Call[]{TinyExpressionNeutralParser::e22,TinyExpressionNeutralParser::e23,TinyExpressionNeutralParser::e24,TinyExpressionNeutralParser::e28,TinyExpressionNeutralParser::e29,TinyExpressionNeutralParser::e30};
    private static final Label[] K121 = new Label[]{Label.of("'import'")};
    private static final Label K122 = Label.of("'import'");
    private static final String[] K123 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2893:2902:body/1/ruleRef/capture/0"};
    private static final String[] K124 = new String[]{"className"};
    private static final Label[] K125 = new Label[]{Label.of("'#'")};
    private static final Delimiters[] K126 = new Delimiters[]{K71,K71};
    private static final Trivia K127 = new Trivia(K71,null,K126,null,null);
    private static final Call[] K128 = new Call[]{TinyExpressionNeutralParser::e26,TinyExpressionNeutralParser::e27};
    private static final Label K129 = Label.of("'#'");
    private static final String[] K130 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2920:2930:body/2/0/1/tokenRef/capture/0"};
    private static final String[] K131 = new String[]{"method"};
    private static final Label[] K132 = new Label[]{Label.of("IDENTIFIERParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K133 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))))))))));
    private static final Label K134 = Label.of("IDENTIFIERParser");
    private static final Label[] K135 = new Label[]{Label.of("'as'")};
    private static final Label K136 = Label.of("'as'");
    private static final String[] K137 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:2946:2956:body/4/tokenRef/capture/0"};
    private static final String[] K138 = new String[]{"alias"};
    private static final Label[] K139 = new Label[]{Label.of("';'")};
    private static final Label K140 = Label.of("';'");
    private static final Call[] K141 = new Call[]{TinyExpressionNeutralParser::e32,TinyExpressionNeutralParser::e33};
    private static final String[] K142 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3034:3044:body/0/tokenRef/capture/0"};
    private static final String[] K143 = new String[]{"head"};
    private static final Label[] K144 = new Label[]{Label.of("'.'")};
    private static final Call[] K145 = new Call[]{TinyExpressionNeutralParser::e35,TinyExpressionNeutralParser::e36};
    private static final Label K146 = Label.of("'.'");
    private static final String[] K147 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3057:3067:body/1/0/1/tokenRef/capture/0"};
    private static final String[] K148 = new String[]{"tail"};
    private static final Call[] K149 = new Call[]{TinyExpressionNeutralParser::e38,TinyExpressionNeutralParser::e40};
    private static final Label[] K150 = new Label[]{Label.of("Optional")};
    private static final String[] K151 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3140:3142:body/0/0/tokenRef/capture/0"};
    private static final String[] K152 = new String[]{"explicit"};
    private static final Label[] K153 = new Label[]{Label.of("ASParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K154 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"as",0,0,List.of())))))));
    private static final Label K155 = Label.of("ASParser");
    private static final String[] K156 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3155:3164:body/1/tokenRef/capture/0"};
    private static final String[] K157 = new String[]{"name"};
    private static final Label[] K158 = new Label[]{Label.of("TYPE_WORDParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K159 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"number",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"Number",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"float",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"Float",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"string",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"String",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"boolean",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"Boolean",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"object",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"Object",0,0,List.of())))))));
    private static final Label K160 = Label.of("TYPE_WORDParser");
    private static final Call[] K161 = new Call[]{TinyExpressionNeutralParser::e42,TinyExpressionNeutralParser::e46,TinyExpressionNeutralParser::e47,TinyExpressionNeutralParser::e48,TinyExpressionNeutralParser::e50,TinyExpressionNeutralParser::e56,TinyExpressionNeutralParser::e58};
    private static final Label[] K162 = new Label[]{Label.of("'variable'"),Label.of("'var'")};
    private static final Call[] K163 = new Call[]{TinyExpressionNeutralParser::e44,TinyExpressionNeutralParser::e45};
    private static final Label[] K164 = new Label[]{Label.of("'variable'")};
    private static final Label K165 = Label.of("'variable'");
    private static final Label[] K166 = new Label[]{Label.of("'var'")};
    private static final Label K167 = Label.of("'var'");
    private static final Label K168 = Label.of("'$'");
    private static final String[] K169 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3346:3356:body/2/tokenRef/capture/0"};
    private static final String[] K170 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3365:3372:body/3/0/ruleRef/capture/0"};
    private static final String[] K171 = new String[]{"type"};
    private static final Label[] K172 = new Label[]{Label.of("'set'")};
    private static final Call[] K173 = new Call[]{TinyExpressionNeutralParser::e52,TinyExpressionNeutralParser::e53,TinyExpressionNeutralParser::e55};
    private static final Label K174 = Label.of("'set'");
    private static final String[] K175 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3395:3407:body/4/0/1/0/ruleRef/capture/0"};
    private static final String[] K176 = new String[]{"onlyIfAbsent"};
    private static final String[] K177 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3424:3434:body/4/0/2/ruleRef/capture/0"};
    private static final String[] K178 = new String[]{"value"};
    private static final String[] K179 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3450:3461:body/5/0/ruleRef/capture/0"};
    private static final String[] K180 = new String[]{"description"};
    private static final Call[] K181 = new Call[]{TinyExpressionNeutralParser::e60,TinyExpressionNeutralParser::e61,TinyExpressionNeutralParser::e62};
    private static final Label[] K182 = new Label[]{Label.of("'description'")};
    private static final Label K183 = Label.of("'description'");
    private static final Label K184 = Label.of("'='");
    private static final Label[] K185 = new Label[]{Label.of("STRINGParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K186 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\"",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\\",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.ANY,"",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EXCEPT,"\"\\",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\"",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"'",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"\\",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.ANY,"",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.EXCEPT,"'\\",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"'",0,0,List.of())))))))))))));
    private static final Label K187 = Label.of("STRINGParser");
    private static final Call[] K188 = new Call[]{TinyExpressionNeutralParser::e64,TinyExpressionNeutralParser::e65,TinyExpressionNeutralParser::e66};
    private static final Label[] K189 = new Label[]{Label.of("'if'")};
    private static final Label K190 = Label.of("'if'");
    private static final Label[] K191 = new Label[]{Label.of("'not'")};
    private static final Label K192 = Label.of("'not'");
    private static final Label[] K193 = new Label[]{Label.of("'exists'")};
    private static final Label K194 = Label.of("'exists'");
    private static final Delimiters[] K195 = new Delimiters[]{K71,K71,K71,K71,K71};
    private static final Trivia K196 = new Trivia(K71,null,K195,null,null);
    private static final Call[] K197 = new Call[]{TinyExpressionNeutralParser::e68,TinyExpressionNeutralParser::e69,TinyExpressionNeutralParser::e70,TinyExpressionNeutralParser::e71,TinyExpressionNeutralParser::e78};
    private static final Label[] K198 = new Label[]{Label.of("'@'")};
    private static final Label K199 = Label.of("'@'");
    private static final String[] K200 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3671:3681:body/1/tokenRef/capture/0"};
    private static final Label[] K201 = new Label[]{Label.of("'('")};
    private static final Label K202 = Label.of("'('");
    private static final Call[] K203 = new Call[]{TinyExpressionNeutralParser::e73,TinyExpressionNeutralParser::e74};
    private static final String[] K204 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3694:3713:body/3/0/0/ruleRef/capture/0"};
    private static final String[] K205 = new String[]{"parameters"};
    private static final Label[] K206 = new Label[]{Label.of("','")};
    private static final Call[] K207 = new Call[]{TinyExpressionNeutralParser::e76,TinyExpressionNeutralParser::e77};
    private static final Label K208 = Label.of("','");
    private static final String[] K209 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3732:3751:body/3/0/1/0/1/ruleRef/capture/0"};
    private static final Label[] K210 = new Label[]{Label.of("')'")};
    private static final Label K211 = Label.of("')'");
    private static final Call[] K212 = new Call[]{TinyExpressionNeutralParser::e80,TinyExpressionNeutralParser::e81,TinyExpressionNeutralParser::e82};
    private static final String[] K213 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3854:3864:body/0/tokenRef/capture/0"};
    private static final String[] K214 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:3875:3885:body/2/ruleRef/capture/0"};
    private static final Delimiters[] K215 = new Delimiters[]{K71,K71,K71,K71,K71,K71,K71,K71};
    private static final Trivia K216 = new Trivia(K71,null,K215,null,null);
    private static final Call[] K217 = new Call[]{TinyExpressionNeutralParser::e84,TinyExpressionNeutralParser::e85,TinyExpressionNeutralParser::e86,TinyExpressionNeutralParser::e87,TinyExpressionNeutralParser::e89,TinyExpressionNeutralParser::e90,TinyExpressionNeutralParser::e91,TinyExpressionNeutralParser::e92};
    private static final String[] K218 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4021:4037:body/0/tokenRef/capture/0"};
    private static final Label[] K219 = new Label[]{Label.of("RETURN_TYPE_WORDParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K220 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"number",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"float",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"string",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"boolean",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"object",0,0,List.of()))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))));
    private static final Label K221 = Label.of("RETURN_TYPE_WORDParser");
    private static final String[] K222 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4044:4054:body/1/tokenRef/capture/0"};
    private static final String[] K223 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4067:4083:body/3/0/ruleRef/capture/0"};
    private static final Label[] K224 = new Label[]{Label.of("'{'")};
    private static final Label K225 = Label.of("'{'");
    private static final String[] K226 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4106:4116:body/6/ruleRef/capture/0"};
    private static final Label[] K227 = new Label[]{Label.of("'}'")};
    private static final Label K228 = Label.of("'}'");
    private static final Call[] K229 = new Call[]{TinyExpressionNeutralParser::e94,TinyExpressionNeutralParser::e95};
    private static final String[] K230 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4205:4220:body/0/ruleRef/capture/0"};
    private static final String[] K231 = new String[]{"values"};
    private static final Call[] K232 = new Call[]{TinyExpressionNeutralParser::e97,TinyExpressionNeutralParser::e98};
    private static final String[] K233 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4235:4250:body/1/0/1/ruleRef/capture/0"};
    private static final Call[] K234 = new Call[]{TinyExpressionNeutralParser::e100,TinyExpressionNeutralParser::e101,TinyExpressionNeutralParser::e102};
    private static final String[] K235 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4339:4349:body/1/tokenRef/capture/0"};
    private static final Call[] K236 = new Call[]{TinyExpressionNeutralParser::e104,TinyExpressionNeutralParser::e105};
    private static final String[] K237 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4363:4379:body/2/0/1/tokenRef/capture/0"};
    private static final int[] K238 = new int[]{9,13,32,32,47,47,105,105};
    private static final Label[] K239 = new Label[]{null,Label.of("'if'"),Label.of("'('"),Label.of("')'"),Label.of("'{'"),Label.of("'}'"),Label.of("'else'")};
    private static final int[] K240 = new int[]{28};
    private static final Guard K241 = new Guard(K238,K239,K71,K240,1);
    private static final int[] K242 = new int[]{9,13,32,32,47,47,109,109};
    private static final Label[] K243 = new Label[]{null,Label.of("'match'"),Label.of("'{'"),Label.of("','"),Label.of("'}'")};
    private static final int[] K244 = new int[]{29};
    private static final Guard K245 = new Guard(K242,K243,K71,K244,1);
    private static final int[] K246 = new int[]{9,13,32,32,47,47,101,101};
    private static final Label[] K247 = new Label[]{null,Label.of("'external'"),Label.of("':'"),Label.of("'('"),Label.of("')'")};
    private static final int[] K248 = new int[]{34};
    private static final Guard K249 = new Guard(K246,K247,K71,K248,1);
    private static final int[] K250 = new int[]{9,13,32,32,47,47,99,99,105,105};
    private static final Label[] K251 = new Label[]{null,Label.of("'call'"),Label.of("'internal'"),Label.of("'('"),Label.of("')'")};
    private static final int[] K252 = new int[]{36};
    private static final Guard K253 = new Guard(K250,K251,K71,K252,1);
    private static final int[] K254 = new int[]{9,13,32,32,36,36,47,47};
    private static final Label[] K255 = new Label[]{null,Label.of("'$'")};
    private static final int[] K256 = new int[]{25};
    private static final Guard K257 = new Guard(K254,K255,K71,K256,1);
    private static final int[] K258 = new int[]{9,13,32,32,40,40,47,47};
    private static final Label[] K259 = new Label[]{null,Label.of("'('"),Label.of("'string'"),Label.of("'String'"),Label.of("')'"),Label.of("'$'")};
    private static final int[] K260 = new int[]{26};
    private static final Guard K261 = new Guard(K258,K259,K71,K260,1);
    private static final Label[] K262 = new Label[]{null,Label.of("'('"),Label.of("')'")};
    private static final int[] K263 = new int[]{27};
    private static final Guard K264 = new Guard(K258,K262,K71,K263,1);
    private static final Guard[] K265 = new Guard[]{null,null,K241,K245,K249,K253,null,null,K257,K261,K264,null,null};
    private static final Call[] K266 = new Call[]{TinyExpressionNeutralParser::e107,TinyExpressionNeutralParser::e108,TinyExpressionNeutralParser::e109,TinyExpressionNeutralParser::e110,TinyExpressionNeutralParser::e111,TinyExpressionNeutralParser::e112,TinyExpressionNeutralParser::e113,TinyExpressionNeutralParser::e114,TinyExpressionNeutralParser::e115,TinyExpressionNeutralParser::e116,TinyExpressionNeutralParser::e117,TinyExpressionNeutralParser::e118,TinyExpressionNeutralParser::e119};
    private static final Call[] K267 = new Call[]{TinyExpressionNeutralParser::e121,TinyExpressionNeutralParser::e122,TinyExpressionNeutralParser::e128};
    private static final String[] K268 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:4988:4995:body/0/ruleRef/capture/0"};
    private static final String[] K269 = new String[]{"items"};
    private static final Label[] K270 = new Label[]{Label.of("InfixGroup0Parser")};
    private static final int[] K271 = new int[]{9,13,32,33,38,38,42,43,45,45,47,47,60,62,94,94,124,124};
    private static final Label[] K272 = new Label[]{null,Label.of("'|'"),Label.of("'&'"),Label.of("'^'"),Label.of("'=='"),Label.of("'!='"),Label.of("'<='"),Label.of("'>='"),Label.of("'<'"),Label.of("'>'"),Label.of("'+'"),Label.of("'-'"),Label.of("'*'"),Label.of("'/'")};
    private static final int[] K273 = new int[]{15};
    private static final Guard K274 = new Guard(K271,K272,K71,K273,1);
    private static final Guard[] K275 = new Guard[]{K274,null};
    private static final Call[] K276 = new Call[]{TinyExpressionNeutralParser::e124,TinyExpressionNeutralParser::e127};
    private static final Call[] K277 = new Call[]{TinyExpressionNeutralParser::e125,TinyExpressionNeutralParser::e126};
    private static final String[] K278 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5005:5012:body/1/0/0/0/ruleRef/capture/0"};
    private static final String[] K279 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5020:5027:body/1/0/0/1/ruleRef/capture/0"};
    private static final String[] K280 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5037:5047:body/1/0/1/ruleRef/capture/0"};
    private static final Label[] K281 = new Label[]{Label.of("InfixRepeat0Parser")};
    private static final Call[] K282 = new Call[]{TinyExpressionNeutralParser::e130,TinyExpressionNeutralParser::e133};
    private static final Call[] K283 = new Call[]{TinyExpressionNeutralParser::e131,TinyExpressionNeutralParser::e132};
    private static final String[] K284 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5063:5070:body/2/0/0/0/ruleRef/capture/0"};
    private static final String[] K285 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5078:5085:body/2/0/0/1/ruleRef/capture/0"};
    private static final String[] K286 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5095:5105:body/2/0/1/ruleRef/capture/0"};
    private static final Call[] K287 = new Call[]{TinyExpressionNeutralParser::e135,TinyExpressionNeutralParser::e136,TinyExpressionNeutralParser::e137,TinyExpressionNeutralParser::e138,TinyExpressionNeutralParser::e139,TinyExpressionNeutralParser::e140,TinyExpressionNeutralParser::e141,TinyExpressionNeutralParser::e142,TinyExpressionNeutralParser::e143,TinyExpressionNeutralParser::e144,TinyExpressionNeutralParser::e145,TinyExpressionNeutralParser::e146,TinyExpressionNeutralParser::e147};
    private static final Label[] K288 = new Label[]{Label.of("'|'")};
    private static final Label K289 = Label.of("'|'");
    private static final Label[] K290 = new Label[]{Label.of("'&'")};
    private static final Label K291 = Label.of("'&'");
    private static final Label[] K292 = new Label[]{Label.of("'^'")};
    private static final Label K293 = Label.of("'^'");
    private static final Label[] K294 = new Label[]{Label.of("'=='")};
    private static final Label K295 = Label.of("'=='");
    private static final Label[] K296 = new Label[]{Label.of("'!='")};
    private static final Label K297 = Label.of("'!='");
    private static final Label[] K298 = new Label[]{Label.of("'<='")};
    private static final Label K299 = Label.of("'<='");
    private static final Label[] K300 = new Label[]{Label.of("'>='")};
    private static final Label K301 = Label.of("'>='");
    private static final Label[] K302 = new Label[]{Label.of("'<'")};
    private static final Label K303 = Label.of("'<'");
    private static final Label[] K304 = new Label[]{Label.of("'>'")};
    private static final Label K305 = Label.of("'>'");
    private static final Label[] K306 = new Label[]{Label.of("'+'")};
    private static final Label K307 = Label.of("'+'");
    private static final Label[] K308 = new Label[]{Label.of("'-'")};
    private static final Label K309 = Label.of("'-'");
    private static final Label[] K310 = new Label[]{Label.of("'*'")};
    private static final Label K311 = Label.of("'*'");
    private static final Label[] K312 = new Label[]{Label.of("'/'")};
    private static final Label K313 = Label.of("'/'");
    private static final Call[] K314 = new Call[]{TinyExpressionNeutralParser::e149,TinyExpressionNeutralParser::e150,TinyExpressionNeutralParser::e151,TinyExpressionNeutralParser::e155,TinyExpressionNeutralParser::e162};
    private static final Label[] K315 = new Label[]{Label.of("INParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K316 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".in",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))));
    private static final Label K317 = Label.of("INParser");
    private static final String[] K318 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5330:5354:body/2/group/capture/0"};
    private static final String[] K319 = new String[]{"candidates"};
    private static final Label[] K320 = new Label[]{Label.of("'?'"),Label.of("':'"),Label.of("__CaptureSite")};
    private static final Call[] K321 = new Call[]{TinyExpressionNeutralParser::e153,TinyExpressionNeutralParser::e154};
    private static final Call[] K322 = new Call[]{TinyExpressionNeutralParser::e157,TinyExpressionNeutralParser::e158};
    private static final String[] K323 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5373:5397:body/3/0/1/group/capture/0"};
    private static final Call[] K324 = new Call[]{TinyExpressionNeutralParser::e160,TinyExpressionNeutralParser::e161};
    private static final Call[] K325 = new Call[]{TinyExpressionNeutralParser::e164,TinyExpressionNeutralParser::e165};
    private static final Call[] K326 = new Call[]{TinyExpressionNeutralParser::e167,TinyExpressionNeutralParser::e168,TinyExpressionNeutralParser::e169};
    private static final String[] K327 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5526:5533:body/0/ruleRef/capture/0"};
    private static final String[] K328 = new String[]{"base"};
    private static final String[] K329 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5540:5546:body/1/ruleRef/capture/0"};
    private static final String[] K330 = new String[]{"suffixes"};
    private static final String[] K331 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5559:5565:body/2/0/ruleRef/capture/0"};
    private static final int[] K332 = new int[]{9,13,32,32,47,47,91,91};
    private static final Label[] K333 = new Label[]{null,Label.of("'['"),Label.of("':'"),Label.of("']'")};
    private static final int[] K334 = new int[]{20};
    private static final Guard K335 = new Guard(K332,K333,K71,K334,1);
    private static final Guard[] K336 = new Guard[]{K335,null};
    private static final Call[] K337 = new Call[]{TinyExpressionNeutralParser::e172,TinyExpressionNeutralParser::e173};
    private static final Call[] K338 = new Call[]{TinyExpressionNeutralParser::e175,TinyExpressionNeutralParser::e176,TinyExpressionNeutralParser::e178,TinyExpressionNeutralParser::e179,TinyExpressionNeutralParser::e181,TinyExpressionNeutralParser::e185};
    private static final Label[] K339 = new Label[]{Label.of("'['")};
    private static final Label K340 = Label.of("'['");
    private static final String[] K341 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5679:5689:body/1/0/ruleRef/capture/0"};
    private static final String[] K342 = new String[]{"start"};
    private static final Label[] K343 = new Label[]{Label.of("':'")};
    private static final Label K344 = Label.of("':'");
    private static final String[] K345 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5705:5715:body/3/0/ruleRef/capture/0"};
    private static final String[] K346 = new String[]{"end"};
    private static final Call[] K347 = new Call[]{TinyExpressionNeutralParser::e183,TinyExpressionNeutralParser::e184};
    private static final String[] K348 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5729:5739:body/4/0/1/ruleRef/capture/0"};
    private static final String[] K349 = new String[]{"step"};
    private static final Label[] K350 = new Label[]{Label.of("']'")};
    private static final Label K351 = Label.of("']'");
    private static final Delimiters[] K352 = new Delimiters[]{K71,K71,K71,K71};
    private static final Trivia K353 = new Trivia(K71,null,K352,null,null);
    private static final Call[] K354 = new Call[]{TinyExpressionNeutralParser::e187,TinyExpressionNeutralParser::e188,TinyExpressionNeutralParser::e189,TinyExpressionNeutralParser::e202};
    private static final String[] K355 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5816:5822:body/0/tokenRef/capture/0"};
    private static final Label[] K356 = new Label[]{Label.of("MEMBERParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K357 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".in",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))))))))));
    private static final Label K358 = Label.of("MEMBERParser");
    private static final Call[] K359 = new Call[]{TinyExpressionNeutralParser::e191,TinyExpressionNeutralParser::e195};
    private static final String[] K360 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5835:5859:body/2/0/0/group/capture/0"};
    private static final String[] K361 = new String[]{"args"};
    private static final Call[] K362 = new Call[]{TinyExpressionNeutralParser::e193,TinyExpressionNeutralParser::e194};
    private static final Call[] K363 = new Call[]{TinyExpressionNeutralParser::e197,TinyExpressionNeutralParser::e198};
    private static final String[] K364 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:5872:5896:body/2/0/1/0/1/group/capture/0"};
    private static final Call[] K365 = new Call[]{TinyExpressionNeutralParser::e200,TinyExpressionNeutralParser::e201};
    private static final Guard[] K366 = new Guard[]{K241,K245,K249,K253,null,null,K257,K261,K264,null,null};
    private static final Call[] K367 = new Call[]{TinyExpressionNeutralParser::e204,TinyExpressionNeutralParser::e205,TinyExpressionNeutralParser::e206,TinyExpressionNeutralParser::e207,TinyExpressionNeutralParser::e208,TinyExpressionNeutralParser::e209,TinyExpressionNeutralParser::e210,TinyExpressionNeutralParser::e211,TinyExpressionNeutralParser::e212,TinyExpressionNeutralParser::e213,TinyExpressionNeutralParser::e214};
    private static final Call[] K368 = new Call[]{TinyExpressionNeutralParser::e216};
    private static final String[] K369 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6116:6122:body/0/tokenRef/capture/0"};
    private static final String[] K370 = new String[]{"text"};
    private static final Label[] K371 = new Label[]{Label.of("NUMBERParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K372 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"+",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"-",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",1,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,".",0,0,List.of()),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",1,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",1,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"e",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"E",0,0,List.of()))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"+",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"-",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",1,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))))))))))));
    private static final Label K373 = Label.of("NUMBERParser");
    private static final Call[] K374 = new Call[]{TinyExpressionNeutralParser::e218};
    private static final String[] K375 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6175:6181:body/0/tokenRef/capture/0"};
    private static final Label[] K376 = new Label[]{Label.of("STRINGParser"),Label.of("__CaptureSite")};
    private static final Call[] K377 = new Call[]{TinyExpressionNeutralParser::e220,TinyExpressionNeutralParser::e221,TinyExpressionNeutralParser::e222};
    private static final String[] K378 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6252:6262:body/1/tokenRef/capture/0"};
    private static final String[] K379 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6271:6278:body/2/0/ruleRef/capture/0"};
    private static final Call[] K380 = new Call[]{TinyExpressionNeutralParser::e225,TinyExpressionNeutralParser::e226,TinyExpressionNeutralParser::e230,TinyExpressionNeutralParser::e231,TinyExpressionNeutralParser::e232};
    private static final Label[] K381 = new Label[]{Label.of("'string'"),Label.of("'String'")};
    private static final Call[] K382 = new Call[]{TinyExpressionNeutralParser::e228,TinyExpressionNeutralParser::e229};
    private static final Label[] K383 = new Label[]{Label.of("'string'")};
    private static final Label K384 = Label.of("'string'");
    private static final Label[] K385 = new Label[]{Label.of("'String'")};
    private static final Label K386 = Label.of("'String'");
    private static final String[] K387 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6369:6379:body/4/tokenRef/capture/0"};
    private static final Call[] K388 = new Call[]{TinyExpressionNeutralParser::e234,TinyExpressionNeutralParser::e235,TinyExpressionNeutralParser::e236,TinyExpressionNeutralParser::e242};
    private static final String[] K389 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6506:6516:body/1/ruleRef/capture/0"};
    private static final Call[] K390 = new Call[]{TinyExpressionNeutralParser::e238,TinyExpressionNeutralParser::e239,TinyExpressionNeutralParser::e240,TinyExpressionNeutralParser::e241};
    private static final Label[] K391 = new Label[]{Label.of("'?'")};
    private static final Label K392 = Label.of("'?'");
    private static final String[] K393 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6530:6540:body/2/0/1/ruleRef/capture/0"};
    private static final String[] K394 = new String[]{"thenExpr"};
    private static final String[] K395 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6555:6565:body/2/0/3/ruleRef/capture/0"};
    private static final String[] K396 = new String[]{"elseExpr"};
    private static final Delimiters[] K397 = new Delimiters[]{K71,K71,K71,K71,K71,K71,K71,K71,K71,K71,K71};
    private static final Trivia K398 = new Trivia(K71,null,K397,null,null);
    private static final Call[] K399 = new Call[]{TinyExpressionNeutralParser::e244,TinyExpressionNeutralParser::e245,TinyExpressionNeutralParser::e246,TinyExpressionNeutralParser::e247,TinyExpressionNeutralParser::e248,TinyExpressionNeutralParser::e249,TinyExpressionNeutralParser::e250,TinyExpressionNeutralParser::e251,TinyExpressionNeutralParser::e252,TinyExpressionNeutralParser::e253,TinyExpressionNeutralParser::e254};
    private static final String[] K400 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6658:6668:body/2/ruleRef/capture/0"};
    private static final String[] K401 = new String[]{"condition"};
    private static final String[] K402 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6688:6698:body/5/ruleRef/capture/0"};
    private static final Label[] K403 = new Label[]{Label.of("'else'")};
    private static final Label K404 = Label.of("'else'");
    private static final String[] K405 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6724:6734:body/9/ruleRef/capture/0"};
    private static final Call[] K406 = new Call[]{TinyExpressionNeutralParser::e256,TinyExpressionNeutralParser::e257,TinyExpressionNeutralParser::e258,TinyExpressionNeutralParser::e259,TinyExpressionNeutralParser::e263,TinyExpressionNeutralParser::e264,TinyExpressionNeutralParser::e265};
    private static final Label[] K407 = new Label[]{Label.of("'match'")};
    private static final Label K408 = Label.of("'match'");
    private static final String[] K409 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6872:6876:body/2/ruleRef/capture/0"};
    private static final String[] K410 = new String[]{"cases"};
    private static final Call[] K411 = new Call[]{TinyExpressionNeutralParser::e261,TinyExpressionNeutralParser::e262};
    private static final String[] K412 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6890:6894:body/3/0/1/ruleRef/capture/0"};
    private static final String[] K413 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6908:6915:body/5/ruleRef/capture/0"};
    private static final String[] K414 = new String[]{"defaultCase"};
    private static final Call[] K415 = new Call[]{TinyExpressionNeutralParser::e267,TinyExpressionNeutralParser::e268,TinyExpressionNeutralParser::e269};
    private static final String[] K416 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:6990:7000:body/0/ruleRef/capture/0"};
    private static final Label K417 = Label.of("'->'");
    private static final String[] K418 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7017:7027:body/2/ruleRef/capture/0"};
    private static final Call[] K419 = new Call[]{TinyExpressionNeutralParser::e271,TinyExpressionNeutralParser::e272,TinyExpressionNeutralParser::e273};
    private static final Label[] K420 = new Label[]{Label.of("'default'")};
    private static final Label K421 = Label.of("'default'");
    private static final String[] K422 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7102:7112:body/2/ruleRef/capture/0"};
    private static final Call[] K423 = new Call[]{TinyExpressionNeutralParser::e275,TinyExpressionNeutralParser::e276,TinyExpressionNeutralParser::e277,TinyExpressionNeutralParser::e290};
    private static final String[] K424 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7221:7230:body/0/tokenRef/capture/0"};
    private static final Label[] K425 = new Label[]{Label.of("BARE_NAMEParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K426 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"default",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"if",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"else",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"match",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"external",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"call",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"internal",0,0,List.of()))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))))))))));
    private static final Label K427 = Label.of("BARE_NAMEParser");
    private static final Call[] K428 = new Call[]{TinyExpressionNeutralParser::e279,TinyExpressionNeutralParser::e283};
    private static final String[] K429 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7243:7267:body/2/0/0/group/capture/0"};
    private static final Call[] K430 = new Call[]{TinyExpressionNeutralParser::e281,TinyExpressionNeutralParser::e282};
    private static final Call[] K431 = new Call[]{TinyExpressionNeutralParser::e285,TinyExpressionNeutralParser::e286};
    private static final String[] K432 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7280:7304:body/2/0/1/0/1/group/capture/0"};
    private static final Call[] K433 = new Call[]{TinyExpressionNeutralParser::e288,TinyExpressionNeutralParser::e289};
    private static final Call[] K434 = new Call[]{TinyExpressionNeutralParser::e292};
    private static final String[] K435 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7484:7505:body/0/group/capture/0"};
    private static final Label[] K436 = new Label[]{Label.of("NameGroup0Parser"),Label.of("__CaptureSite")};
    private static final Label[] K437 = new Label[]{Label.of("NameGroup0Parser")};
    private static final Call[] K438 = new Call[]{TinyExpressionNeutralParser::e294,TinyExpressionNeutralParser::e295};
    private static final Label[] K439 = new Label[]{Label.of("TRUTHParser")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K440 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"true",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"false",0,0,List.of())))))));
    private static final Label K441 = Label.of("TRUTHParser");
    private static final Label[] K442 = new Label[]{Label.of("BARE_NAMEParser")};
    private static final int[] K443 = new int[]{};
    private static final Guard K444 = new Guard(K246,K247,K71,K443,0);
    private static final Label[] K445 = new Label[]{null,Label.of("'external'"),Label.of("'('"),Label.of("')'")};
    private static final Guard K446 = new Guard(K246,K445,K71,K443,0);
    private static final Guard[] K447 = new Guard[]{K444,K444,K446};
    private static final Call[] K448 = new Call[]{TinyExpressionNeutralParser::e299,TinyExpressionNeutralParser::e304,TinyExpressionNeutralParser::e305,TinyExpressionNeutralParser::e307,TinyExpressionNeutralParser::e314,TinyExpressionNeutralParser::e315,TinyExpressionNeutralParser::e328};
    private static final Label[] K449 = new Label[]{Label.of("'external'"),Label.of("':'"),Label.of("'('"),Label.of("')'")};
    private static final Cap K450 = new Cap(K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7595:7820:body/0/seq", false, false, "mixed", true, K449,true,true);
    private static final Call[] K451 = new Call[]{TinyExpressionNeutralParser::e331,TinyExpressionNeutralParser::e332,TinyExpressionNeutralParser::e339,TinyExpressionNeutralParser::e340,TinyExpressionNeutralParser::e353};
    private static final Cap K452 = new Cap(K69, K69, K69, K70, K70, "TinyExpressionNeutral::External", "expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7827:7994:body/1/seq", false, false, "mixed", true, K449,true,true);
    private static final Group[] K453 = new Group[]{new Group(0,2,true,K216,8,new Level(TinyExpressionNeutralParser::e298,K216,0,new Branch(K448,K216,1,K450,null),new Branch(K451,K119,1,K452,null)))};
    private static final Call[] K454 = new Call[]{TinyExpressionNeutralParser::e297,TinyExpressionNeutralParser::e329,TinyExpressionNeutralParser::e354};
    private static final Call[] K455 = new Call[]{TinyExpressionNeutralParser::e298,TinyExpressionNeutralParser::e299,TinyExpressionNeutralParser::e304,TinyExpressionNeutralParser::e305,TinyExpressionNeutralParser::e307,TinyExpressionNeutralParser::e314,TinyExpressionNeutralParser::e315,TinyExpressionNeutralParser::e328};
    private static final Label[] K456 = new Label[]{Label.of("'external'")};
    private static final Label K457 = Label.of("'external'");
    private static final Label[] K458 = new Label[]{Label.of("'returning'")};
    private static final Label[] K459 = new Label[]{Label.of("'returning'"),Label.of("'as'")};
    private static final Call[] K460 = new Call[]{TinyExpressionNeutralParser::e301,TinyExpressionNeutralParser::e302};
    private static final Label K461 = Label.of("'returning'");
    private static final String[] K462 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7631:7647:body/0/2/tokenRef/capture/0"};
    private static final Call[] K463 = new Call[]{TinyExpressionNeutralParser::e309,TinyExpressionNeutralParser::e313};
    private static final Call[] K464 = new Call[]{TinyExpressionNeutralParser::e310,TinyExpressionNeutralParser::e311,TinyExpressionNeutralParser::e312};
    private static final String[] K465 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7670:7679:body/0/4/0/0/0/ruleRef/capture/0"};
    private static final String[] K466 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7695:7705:body/0/4/0/0/2/tokenRef/capture/0"};
    private static final String[] K467 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7714:7724:body/0/4/0/1/tokenRef/capture/0"};
    private static final Call[] K468 = new Call[]{TinyExpressionNeutralParser::e317,TinyExpressionNeutralParser::e321};
    private static final String[] K469 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7745:7769:body/0/6/0/0/group/capture/0"};
    private static final Call[] K470 = new Call[]{TinyExpressionNeutralParser::e319,TinyExpressionNeutralParser::e320};
    private static final Call[] K471 = new Call[]{TinyExpressionNeutralParser::e323,TinyExpressionNeutralParser::e324};
    private static final String[] K472 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7782:7806:body/0/6/0/1/0/1/group/capture/0"};
    private static final Call[] K473 = new Call[]{TinyExpressionNeutralParser::e326,TinyExpressionNeutralParser::e327};
    private static final Call[] K474 = new Call[]{TinyExpressionNeutralParser::e330,TinyExpressionNeutralParser::e331,TinyExpressionNeutralParser::e332,TinyExpressionNeutralParser::e339,TinyExpressionNeutralParser::e340,TinyExpressionNeutralParser::e353};
    private static final Call[] K475 = new Call[]{TinyExpressionNeutralParser::e334,TinyExpressionNeutralParser::e338};
    private static final Call[] K476 = new Call[]{TinyExpressionNeutralParser::e335,TinyExpressionNeutralParser::e336,TinyExpressionNeutralParser::e337};
    private static final String[] K477 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7844:7853:body/1/2/0/0/0/ruleRef/capture/0"};
    private static final String[] K478 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7869:7879:body/1/2/0/0/2/tokenRef/capture/0"};
    private static final String[] K479 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7888:7898:body/1/2/0/1/tokenRef/capture/0"};
    private static final Call[] K480 = new Call[]{TinyExpressionNeutralParser::e342,TinyExpressionNeutralParser::e346};
    private static final String[] K481 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7919:7943:body/1/4/0/0/group/capture/0"};
    private static final Call[] K482 = new Call[]{TinyExpressionNeutralParser::e344,TinyExpressionNeutralParser::e345};
    private static final Call[] K483 = new Call[]{TinyExpressionNeutralParser::e348,TinyExpressionNeutralParser::e349};
    private static final String[] K484 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:7956:7980:body/1/4/0/1/0/1/group/capture/0"};
    private static final Call[] K485 = new Call[]{TinyExpressionNeutralParser::e351,TinyExpressionNeutralParser::e352};
    private static final Label[] K486 = new Label[]{Label.of("'external'"),Label.of("'('"),Label.of("')'")};
    private static final Call[] K487 = new Call[]{TinyExpressionNeutralParser::e355,TinyExpressionNeutralParser::e356,TinyExpressionNeutralParser::e363,TinyExpressionNeutralParser::e364,TinyExpressionNeutralParser::e377};
    private static final Call[] K488 = new Call[]{TinyExpressionNeutralParser::e358,TinyExpressionNeutralParser::e362};
    private static final Call[] K489 = new Call[]{TinyExpressionNeutralParser::e359,TinyExpressionNeutralParser::e360,TinyExpressionNeutralParser::e361};
    private static final String[] K490 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8014:8029:body/2/1/0/0/0/ruleRef/capture/0"};
    private static final String[] K491 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8045:8055:body/2/1/0/0/2/tokenRef/capture/0"};
    private static final String[] K492 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8064:8070:body/2/1/0/1/tokenRef/capture/0"};
    private static final Label[] K493 = new Label[]{Label.of("CALLEEParser"),Label.of("__CaptureSite")};
    private static final org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression K494 = new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"number",0,0,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"float",0,0,List.of()))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.NOT,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of()))))))))))))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.REPEAT,"",0,-1,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",97,122,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",65,90,List.of()))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.LITERAL,"_",0,0,List.of()))))))))),new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SCOPE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.CHOICE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.SEQUENCE,"",0,0,List.of(new org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression(org.unlaxer.tinyexpression.p4.neutral.generated.internal.LexicalExpression.Op.RANGE,"",48,57,List.of())))))))))))))))))))))))));
    private static final Label K495 = Label.of("CALLEEParser");
    private static final Call[] K496 = new Call[]{TinyExpressionNeutralParser::e366,TinyExpressionNeutralParser::e370};
    private static final String[] K497 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8091:8115:body/2/3/0/0/group/capture/0"};
    private static final Call[] K498 = new Call[]{TinyExpressionNeutralParser::e368,TinyExpressionNeutralParser::e369};
    private static final Call[] K499 = new Call[]{TinyExpressionNeutralParser::e372,TinyExpressionNeutralParser::e373};
    private static final String[] K500 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8128:8152:body/2/3/0/1/0/1/group/capture/0"};
    private static final Call[] K501 = new Call[]{TinyExpressionNeutralParser::e375,TinyExpressionNeutralParser::e376};
    private static final Call[] K502 = new Call[]{TinyExpressionNeutralParser::e379,TinyExpressionNeutralParser::e380};
    private static final String[] K503 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8239:8245:body/0/tokenRef/capture/0"};
    private static final Call[] K504 = new Call[]{TinyExpressionNeutralParser::e382,TinyExpressionNeutralParser::e383};
    private static final String[] K505 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8258:8268:body/1/0/1/tokenRef/capture/0"};
    private static final Call[] K506 = new Call[]{TinyExpressionNeutralParser::e385,TinyExpressionNeutralParser::e392,TinyExpressionNeutralParser::e393,TinyExpressionNeutralParser::e394,TinyExpressionNeutralParser::e407};
    private static final Label[] K507 = new Label[]{Label.of("'call'"),Label.of("'internal'")};
    private static final int[] K508 = new int[]{9,13,32,32,47,47,99,99};
    private static final Label[] K509 = new Label[]{null,Label.of("'call'"),Label.of("'internal'")};
    private static final Guard K510 = new Guard(K508,K509,K71,K443,0);
    private static final Guard[] K511 = new Guard[]{K510,null};
    private static final Call[] K512 = new Call[]{TinyExpressionNeutralParser::e387,TinyExpressionNeutralParser::e391};
    private static final Call[] K513 = new Call[]{TinyExpressionNeutralParser::e388,TinyExpressionNeutralParser::e389};
    private static final Label[] K514 = new Label[]{Label.of("'call'")};
    private static final Label K515 = Label.of("'call'");
    private static final Label[] K516 = new Label[]{Label.of("'internal'")};
    private static final Label K517 = Label.of("'internal'");
    private static final String[] K518 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8368:8378:body/1/tokenRef/capture/0"};
    private static final Call[] K519 = new Call[]{TinyExpressionNeutralParser::e396,TinyExpressionNeutralParser::e400};
    private static final String[] K520 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8391:8415:body/3/0/0/group/capture/0"};
    private static final Call[] K521 = new Call[]{TinyExpressionNeutralParser::e398,TinyExpressionNeutralParser::e399};
    private static final Call[] K522 = new Call[]{TinyExpressionNeutralParser::e402,TinyExpressionNeutralParser::e403};
    private static final String[] K523 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8428:8452:body/3/0/1/0/1/group/capture/0"};
    private static final Call[] K524 = new Call[]{TinyExpressionNeutralParser::e405,TinyExpressionNeutralParser::e406};
    private static final Call[] K525 = new Call[]{TinyExpressionNeutralParser::e409,TinyExpressionNeutralParser::e410,TinyExpressionNeutralParser::e411,TinyExpressionNeutralParser::e412,TinyExpressionNeutralParser::e413};
    private static final String[] K526 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8570:8580:body/0/ruleRef/capture/0"};
    private static final String[] K527 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8596:8606:body/2/ruleRef/capture/0"};
    private static final String[] K528 = new String[]{"expr:tools/tinyexpression-p4-lsp-vscode/grammar/tinyexpression-neutral.ubnf:8621:8631:body/4/ruleRef/capture/0"};
}
