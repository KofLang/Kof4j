package dev.kof.compiler.nat;

/**
 * M-7 arm64 (#1135, D-NATIVE-MACOS) — o LÉXICO do aarch64 que o tradutor
 * Mach-O precisa conhecer: os nomes de REGISTRADOR (sem o {@code %} do x86)
 * e os CONDITION CODES. Extraído de {@link NativeMachO} pelo gate
 * {@code check_500} (a face arm64 levou o tradutor de 516 a 621 linhas; o
 * léxico é responsabilidade própria e o comportamento é o mesmo).
 */
final class NativeMachOAarch64 {

    private NativeMachOAarch64() {}

    /** Registrador aarch64? (GPR x/w 0..30, vector/FP v/d/s/q/h/b 0..31, e os
     *  nomes fixos) — nunca leva o {@code _} do Mach-O. */
    static boolean isRegister(String token) {
        if (token == null || token.isEmpty()) return false;
        char head = token.charAt(0);
        if (token.length() >= 2 && (head == 'x' || head == 'w' || head == 'v'
                || head == 'd' || head == 's' || head == 'q' || head == 'h' || head == 'b')
                && isAllDigits(token.substring(1))) {
            int n;
            try {
                n = Integer.parseInt(token.substring(1));
            } catch (NumberFormatException e) {
                return false;
            }
            return n >= 0 && n <= 31;
        }
        return switch (token) {
            case "sp", "xzr", "wzr", "fp", "lr", "pc" -> true;
            default -> false;
        };
    }

    /** Condition code do aarch64 ({@code eq}, {@code ne}, …) — operando de
     *  {@code cset}/{@code csel}, nunca símbolo (medido: "cset x10, _eq —
     *  invalid condition code"). */
    static boolean isCondition(String token) {
        return switch (token) {
            case "eq", "ne", "cs", "hs", "cc", "lo", "mi", "pl", "vs", "vc",
                 "hi", "ls", "ge", "lt", "gt", "le", "al", "nv" -> true;
            default -> false;
        };
    }

    private static boolean isAllDigits(String s) {
        if (s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) return false;
        }
        return true;
    }
}