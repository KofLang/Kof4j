package dev.kof.compiler;

import java.util.List;

/**
 * Compile-time dispatch for {@code kof.validation} (G4).
 *
 * Intention-first: {@code validation.required(name)}, {@code validation.email(email)} etc.
 * Maps to {@code kof_validation_*} runtime functions on each backend.
 * All validation predicates are available on JVM / Native / JS — no target gap.
 */
public final class KofValidation {

    private KofValidation() {}

    private static final Type STR = BuiltinTypes.STRING;
    private static final Type BOOL = Type.PrimitiveType.BOOL;
    private static final Type INT = Type.PrimitiveType.INT;

    static final List<String> NAMESPACES = List.of("validation");

    static boolean isValidationNamespace(String name) {
        return NAMESPACES.contains(name);
    }

    record ValidationCall(String function, Type returnType, List<Type> parameterTypes) {}

/** X10 fatia 3: nomes aceitos pelo dispatch real (catálogo p/ LSP).
     *  GUARDA: StdCatalogTest exige == case-literals da fonte abaixo. */
    static List<String> functions() { return List.of("required", "notBlank", "minLength", "maxLength", "lengthBetween", "isEmail", "isUrl", "matches", "isInt", "isLong", "inRange", "min", "max", "formatCpf", "formatCep", "formatCnpj", "isCpf", "isCnpj", "isCep", "isPis", "isNis", "isIpv4", "isMac", "isPort", "isCreditCard", "isIpv6", "creditCardBrand", "last4", "isDomain"); }

    static ValidationCall staticMethod(String namespace, String name, List<Type> argTypes) {
        if (!"validation".equals(namespace)) return null;
        int argc = argTypes.size();
        return switch (name) {
            case "required" -> argc == 1
                    ? new ValidationCall("kof_validation_required", BOOL, List.of(STR)) : null;
            case "notBlank" -> argc == 1
                    ? new ValidationCall("kof_validation_notBlank", BOOL, List.of(STR)) : null;
            case "minLength" -> argc == 2
                    ? new ValidationCall("kof_validation_minLength", BOOL, List.of(STR, INT)) : null;
            case "maxLength" -> argc == 2
                    ? new ValidationCall("kof_validation_maxLength", BOOL, List.of(STR, INT)) : null;
            case "lengthBetween" -> argc == 3
                    ? new ValidationCall("kof_validation_lengthBetween", BOOL, List.of(STR, INT, INT)) : null;
            case "isEmail" -> argc == 1
                    ? new ValidationCall("kof_validation_isEmail", BOOL, List.of(STR)) : null;
            case "isUrl" -> argc == 1
                    ? new ValidationCall("kof_validation_isUrl", BOOL, List.of(STR)) : null;
            case "matches" -> argc == 2
                    ? new ValidationCall("kof_validation_matches", BOOL, List.of(STR, STR)) : null;
            case "isInt" -> argc == 1
                    ? new ValidationCall("kof_validation_isInt", BOOL, List.of(STR)) : null;
            case "isLong" -> argc == 1
                    ? new ValidationCall("kof_validation_isLong", BOOL, List.of(STR)) : null;
            case "inRange" -> argc == 3
                    ? new ValidationCall("kof_validation_inRange", BOOL, List.of(INT, INT, INT)) : null;
            case "min" -> argc == 2
                    ? new ValidationCall("kof_validation_min", BOOL, List.of(INT, INT)) : null;
            case "max" -> argc == 2
                    ? new ValidationCall("kof_validation_max", BOOL, List.of(INT, INT)) : null;
            // S5 (STDLIB): documentos BR — dígitos extraídos (não-dígitos
            // ignorados), algoritmos de dígito verificador módulo 11.
            // S12 (STDLIB): pontuação BR — 11 dígitos => DDD.DDD.DDD-DD (CPF),
            // 8 => DDDDD-DDDD (CEP); null/fora-de-11/8 => original (no-op,
            // nunca lança — face leniente da lane, idêntico a isCpf/isCep).
            case "formatCpf", "formatCep" -> argc == 1
                    ? new ValidationCall("kof_validation_" + name, STR, List.of(STR)) : null;
            // S12b: 14 digitos => NN.NNN.NNN/NNNN-NN (IBGE canonico unico;
            // formatPis NAO entra — mascara 11-digitos ambigua = decisao).
            case "formatCnpj" -> argc == 1
                    ? new ValidationCall("kof_validation_formatCnpj", STR, List.of(STR)) : null;
            case "isCpf", "isCnpj", "isCep", "isPis", "isNis" -> argc == 1
                    ? new ValidationCall("kof_validation_" + name, BOOL, List.of(STR)) : null;
            // S6a (STDLIB): predicados de rede — dotted-quad / MAC (6 hex com
            // separador : ou -) / porta 1..65535. Sem ambiguidade de design.
            case "isIpv4", "isMac" -> argc == 1
                    ? new ValidationCall("kof_validation_" + name, BOOL, List.of(STR)) : null;
            case "isPort" -> argc == 1
                    ? new ValidationCall("kof_validation_isPort", BOOL, List.of(INT)) : null;
            // S6b (STDLIB): Luhn (dígitos extraídos, 12..19, soma*alternada%10).
            case "isCreditCard" -> argc == 1
                    ? new ValidationCall("kof_validation_isCreditCard", BOOL, List.of(STR)) : null;
            case "isIpv6" -> argc == 1
                    ? new ValidationCall("kof_validation_isIpv6", BOOL, List.of(STR)) : null;
            // S12c (STDLIB): marca e últimos 4 — extração de dígitos + Luhn
            // nas MESMAS regras do isCreditCard (12..19; >19 => invalido).
            // creditCardBrand: Luhn valido E 13..19 digitos; prefixos
            // Visa 4 / Mastercard 51..55 / Amex 34,37 / Discover 6011,65;
            // invalido ou sem marca conhecida => "". last4: ultimos 4 digitos
            // (>=4, sem exigi Luhn — p/ recibo); <4 digitos ou >19 => "".
            case "creditCardBrand" -> argc == 1
                    ? new ValidationCall("kof_validation_creditCardBrand", STR, List.of(STR)) : null;
            case "last4" -> argc == 1
                    ? new ValidationCall("kof_validation_last4", STR, List.of(STR)) : null;
            // S6c (STDLIB): domínio — subconjunto RFC 1123 declarado (escopo
            // v1, idem isIpv6): labels [A-Za-z0-9-] 1..63 sem hyphen em
            // ponta; >=2 labels; TLD >=2 só letras; total<=253; sem ponto
            // final, sem underscore, sem IDN (punycode xn-- passa: é ASCII).
            case "isDomain" -> argc == 1
                    ? new ValidationCall("kof_validation_isDomain", BOOL, List.of(STR)) : null;
            default -> null;
        };
    }

    /**
     * §979: {@code validation.matches} on NATIVE is a LITERAL substring search
     * (the asm compares the whole pattern byte by byte), while the contract on
     * JVM/Script/JS is a REGEX with {@code find} semantics — a silent wrong
     * value, the worst kind (rule 5). A regex engine on native is a separate
     * maintainer decision (the same one {@link StringTargetGaps} defers for
     * {@code String.matches}), so the native target refuses with {@code VAL001}.
     *
     * <p>The call site narrows it: a pattern that is provably a string literal
     * with NO regex metacharacter still passes — there the literal search IS
     * the {@code find} contract, so an existing capability is not taken away.
     *
     * @param pattern the pattern argument when the caller could prove it is a
     *                literal ({@code null} when it could not)
     */
    static boolean supportedOn(String function, Target target, String pattern) {
        // MISSÃO 1.0 A13 (01/01/2027): the regex engine landed — validation.matches
        // no longer refuses on the full Native targets (VAL001 retired there).
        // The native/JS lowering routes kof_validation_matches to the injected
        // pure-Kof engine (ExpressionNamespaceCallLowerer.lowerValidation):
        // find semantics with the JVM's malformed-pattern -> false contract.
        // The minimal MCU slices cannot carry the engine and keep VAL001.
        if ("kof_validation_matches".equals(function)
                && (target == Target.NATIVE_RISCV32 || target == Target.NATIVE_MCU_ARM
                        || target == Target.NATIVE_ESP8266)) {
            return false;
        }
        return true;
    }

    /** No regex metacharacter → the native literal search matches `find` exactly. */
    static boolean isPlainLiteral(String pattern) {
        for (int i = 0; i < pattern.length(); i++) {
            if (".[{()\\*+?^$|".indexOf(pattern.charAt(i)) >= 0) return false;
        }
        return true;
    }

    static boolean supportedOn(String function, Target target) {
        return supportedOn(function, target, "");
    }

    static String gapCode(String function) {
        return "VAL001";
    }

    private static boolean isString(Type t) {
        return t == STR || "String".equals(t.toString()) || t.toString().contains("String");
    }

    private static boolean isInt(Type t) {
        return t == INT || t == Type.PrimitiveType.INT || "int".equals(t.toString()) || "Int".equals(t.toString());
    }
}
