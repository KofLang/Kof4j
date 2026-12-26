package dev.kof.compiler.nat;

/**
 * NATIVE002-stdlib: HTTP client riscv64 (asm puro) — a concatenação das peças.
 * Port de NativeHttpRuntime (x86_64) para a convenção riscv64: args em
 * a0..a7, resultado em a0, syscalls asm-generic (socket=198, connect=203,
 * write=64, read=63, close=57 — MESMA tabela do aarch64). O aarch64 herda
 * via translateRiscvToAarch64 (por isso a3 é evitado: colide com gp=x3).
 * HTTP/1.1 + Connection: close + read-ate-EOF; body após \r\n\r\n.
 * REFACTOR-500 (check_500, 11/12): extraído de NativeBackend (que cruzou
 * 600 linhas com o registro do §1228) — refactor preserva semântica.
 */
final class NativeRiscvHttpPieces {

    private NativeRiscvHttpPieces() {}

    static void emit(StringBuilder sb) {
        NativeRiscvHttpSupport.emit(sb);
        NativeRiscvHttpCore.emit(sb);
        NativeRiscvHttpVerbs.emit(sb);
        // §1228: o Response object (handle {status, body} + os accessors +
        // o bytes()) — o port do §1198 x86; o aarch64 herda pelo tradutor.
        NativeRiscvHttpResponse.emit(sb);
    }
}
