package dev.kof.compiler.nat;

/**
 * known-bugs §1298-aux (issue #1184, a fatia §1228 follow-up): o
 * {@code http.send(...).status()/.body()/.header()/.bytes()} do cruz riscv64
 * NÃO tinha runtime — o backend emitia os verbos (`kof_http_get/...`) mas os
 * símbolos do tipo RESPOSTA eram x86-only (§1198) e o `ld` recusava com
 * "referência não definida" na forma idiomática.
 *
 * <p>O port espelha {@link NativeHttpResponse} (o mesmo handle de DUAS
 * palavras {status, body}): o corpo sai dos verbos riscv
 * (`kof_http_get_headers`/`post_headers`/... — devolvem a KofString do corpo)
 * e o status de `.Lhttp_last_status`, que o MESMO request acabou de gravar
 * (chamar `kof_http_status` de novo seria OUTRA request — a mesma regra do
 * §1198). O cabeçalho não é exposto pelo núcleo riscv: `header()` devolve a
 * string vazia — declarado, nunca escondido.
 *
 * <p>O primeiro byte do method decide o verbo: 'G'/'H' → get, 'P' → post/put/
 * patch (o segundo byte decide), 'D' → delete; os outros recusam com
 * HTTP002 (o mesmo texto do x86). O `bytes()` (o §1229 cross face) aloca
 * `Int[byteLen]` (`kof_array_alloc(n, 4)`) e anda os bytes 1:1 do payload
 * da KofString (obj+24) — o mesmo contrato do `File.readBytes()`.
 *
 * <p>O aarch64 herda via `translateRiscvToAarch64` (o precedente dos
 * escalares exp/ldexp e das faces do buffer) — o texto usa apenas
 * registradores a0-a7/t0-t6/s-callee-saved e os mnemonics que o tradutor
 * já cobre.
 */
public final class NativeRiscvHttpResponse {

    private NativeRiscvHttpResponse() {}

    static void emit(StringBuilder sb) {
        sb.append("""

            # ── §1228: http.send(...) no cruz riscv64 — handle {status, body} ─
            .globl kof_http_send_response
            kof_http_send_response:
                addi sp, sp, -56
                sd   ra, 48(sp)
                sd   s1, 40(sp)
                sd   s2, 32(sp)
                sd   s3, 24(sp)
                sd   s4, 16(sp)
                sd   s5, 8(sp)
                mv   s1, a0             # method (KofString*)
                mv   s2, a1             # url (KofString*)
                mv   s3, a3             # headers (KofString* | 0)
                lbu  t0, 24(s1)         # o primeiro byte do texto do method
                li   t1, 71             # 'G'
                beq  t0, t1, .Lrrs_get
                li   t1, 72             # 'H'
                beq  t0, t1, .Lrrs_get
                li   t1, 80             # 'P'
                beq  t0, t1, .Lrrs_post
                li   t1, 68             # 'D'
                beq  t0, t1, .Lrrs_delete
                la   a0, .Lrrs_msg_method
                li   a1, 62
                call kof_string_from_literal
                call kof_throw_string   # (a0 = a KofString da mensagem)
            .Lrrs_post:
                # POST/PUT/PATCH: o segundo byte ('O'/'U'/'A') escolhe o verbo.
                # Todos levam o body (a2) e os headers (s3).
                lbu  t0, 25(s1)
                li   t1, 85             # 'U'
                beq  t0, t1, .Lrrs_put
                li   t1, 65             # 'A'
                beq  t0, t1, .Lrrs_patch
                mv   a0, s2             # url
                mv   a1, a2             # body
                mv   a2, s3             # headers
                call kof_http_post_headers
                j    .Lrrs_done
            .Lrrs_put:
                # o núcleo riscv não tem put_headers — roteia pelo core DIRETO
                # (url=a0, method-name=a1, body=a2, headers=a4; a convenção dos
                # wrappers kof_http_put/patch/delete do NativeRiscvHttpVerbs).
                mv   a0, s2
                la   a1, .Lhttp_m_put
                mv   a4, s3
                call kof_http_core
                j    .Lrrs_done
            .Lrrs_patch:
                mv   a0, s2
                la   a1, .Lhttp_m_patch
                mv   a4, s3
                call kof_http_core
                j    .Lrrs_done
            .Lrrs_delete:
                mv   a0, s2
                la   a1, .Lhttp_m_delete
                li   a2, 0
                mv   a4, s3
                call kof_http_core
                j    .Lrrs_done
            .Lrrs_get:
                mv   a0, s2
                mv   a1, s3
                call kof_http_get_headers
            .Lrrs_done:
                mv   s4, a0             # corpo (KofString*)
                # o status da MESMA request: o core riscv guarda em
                # .Lhttp_last_status (o mesmo contrato do x86). LER DEPOIS do
                # kof_alloc (o allocator riscv clobbera os temporários t* —
                # medido: o status lido antes virava lixo no handle).
                li   a0, 16
                call kof_alloc
                mv   s5, a0             # o handle (caller-saved além do ret)
                la   t0, .Lhttp_last_status
                ld   t1, 0(t0)
                sd   t1, 0(s5)
                sd   s4, 8(s5)
                mv   a0, s5
                ld   ra, 48(sp)
                ld   s1, 40(sp)
                ld   s2, 32(sp)
                ld   s3, 24(sp)
                ld   s4, 16(sp)
                ld   s5, 8(sp)
                addi sp, sp, 56
                ret

            .globl kof_http_response_status
            kof_http_response_status:
                beqz a0, .Lrrs_status_zero
                ld   a0, 0(a0)
                ret
            .Lrrs_status_zero:
                li   a0, 0
                ret

            .globl kof_http_response_body
            kof_http_response_body:
                beqz a0, .Lrrs_body_empty
                ld   a0, 8(a0)
                ret
            .Lrrs_body_empty:
                la   a0, .Lrrs_empty_kstr
                ret

            .globl kof_http_response_header
            kof_http_response_header:
                # o núcleo riscv não guarda o cabeçalho: string VAZIA, declarada
                la   a0, .Lrrs_empty_kstr
                ret

            # §1228: kof_http_response_bytes(a0=Response?) -> a0 = Int[]
            # (os BYTES CRUS do corpo UTF-8 da KofString — o mesmo contrato do
            # File.readBytes(); o modelo é o kof_buffer_bytes riscv).
            .globl kof_http_response_bytes
            kof_http_response_bytes:
                addi sp, sp, -32
                sd   ra, 24(sp)
                sd   s1, 16(sp)
                sd   s2, 8(sp)
                sd   s3, 0(sp)
                bnez a0, .Lrrs_bytes_ok
                li   a0, 0
                li   a1, 4
                call kof_array_alloc
                j    .Lrrs_bytes_out
            .Lrrs_bytes_ok:
                mv   s1, a0
                ld   s2, 8(s1)          # a KofString do corpo (UTF-8 cru)
                beqz s2, .Lrrs_bytes_zero
                lw   s3, 16(s2)         # byteLen (o corpo é UTF-8 cru)
                mv   a0, s3
                li   a1, 4
                call kof_array_alloc    # Int[byteLen]
                mv   t2, a0             # o Int[]
                li   t3, 0              # i
            .Lrrs_bytes_loop:
                bgeu t3, s3, .Lrrs_bytes_done
                add  t0, s2, t3
                lbu  t1, 24(t0)         # os bytes da KofString (obj+24)
                slli t4, t3, 2
                add  t5, t2, t4
                sw   t1, 24(t5)         # o payload do Int[] (obj+24)
                addi t3, t3, 1
                j    .Lrrs_bytes_loop
            .Lrrs_bytes_done:
                mv   a0, t2
                j    .Lrrs_bytes_out
            .Lrrs_bytes_zero:
                li   a0, 0
                li   a1, 4
                call kof_array_alloc
            .Lrrs_bytes_out:
                ld   ra, 24(sp)
                ld   s1, 16(sp)
                ld   s2, 8(sp)
                ld   s3, 0(sp)
                addi sp, sp, 32
                ret

            .Lrrs_empty_kstr: .space 32
            .Lrrs_msg_method: .ascii "http.send: unsupported method on this target (HTTP002)\\0"
            .Lrrs_http002: .ascii "HTTP002\\0"
            """);
    }
}
