package dev.kof.compiler.nat;

// #1181 (a fatia residual): primitivos de ARRAY do decode JSON no runtime
// riscv64 — `kof_json_array_len(json@a0) -> a0 = count` e
// `kof_json_array_elem(json@a0, i@a1) -> a0 = KofString*` (texto cru do
// elemento i; 0 fora do alcance). Espelha RuntimeJsonArrayElements (x86).
// O walk rastreia depth de {[/] e strings com escape; elementos separam
// por ',' no depth 0. Consumidos pelo laço de IR do lowerer para o
// `json.decode<List<Record>>` nativo. O aarch64 anda na tradução do texto
// riscv (NativeAarch64Translator).
public final class NativeRiscvAsmJsonArray {

    private NativeRiscvAsmJsonArray() {}

    static final String RISCV_RUNTIME_ASM_JSON_ARRAY = """
            .globl kof_json_array_len
            kof_json_array_len:
                addi sp, sp, -80
                sd   ra, 72(sp)
                sd   s0, 64(sp)
                sd   s1, 56(sp)
                sd   s2, 48(sp)
                sd   s3, 40(sp)
                sd   s4, 32(sp)
                sd   s5, 24(sp)
                sd   s6, 16(sp)
                sd   s7, 8(sp)
                sd   s8, 0(sp)
                mv   s0, a0            # json
                lw   s2, 16(s0)        # len
                li   s1, 0             # cur (offset)
                li   s5, 0             # depth
                li   s6, 0             # in_str
                li   s7, 0             # count
                li   s8, 0             # started
            .Ljal_skip:
                bge  s1, s2, .Ljal_zero
                add  t0, s0, s1
                lbu  a0, 24(t0)
                li   t1, 32
                beq  a0, t1, .Ljal_adv
                li   t1, 9
                beq  a0, t1, .Ljal_adv
                li   t1, 10
                beq  a0, t1, .Ljal_adv
                li   t1, 13
                beq  a0, t1, .Ljal_adv
                li   t1, 91            # '['
                bne  a0, t1, .Ljal_zero
                addi s1, s1, 1
            .Ljal_loop:
                bge  s1, s2, .Ljal_zero
                add  t0, s0, s1
                lbu  a0, 24(t0)
                bnez s6, .Ljal_instr
                li   t1, 34
                beq  a0, t1, .Ljal_opstr
                li   t1, 123           # '{'
                beq  a0, t1, .Ljal_open
                li   t1, 91            # '['
                beq  a0, t1, .Ljal_open
                li   t1, 125           # '}'
                beq  a0, t1, .Ljal_close
                li   t1, 93            # ']'
                beq  a0, t1, .Ljal_end
                li   t1, 44            # ','
                beq  a0, t1, .Ljal_sep
                bnez s5, .Ljal_adv
                li   s8, 1             # content: started
                j    .Ljal_adv
            .Ljal_open:
                bnez s5, .Ljal_open2
                li   s8, 1             # '{'/'[' na profundidade 0: elemento aberto
            .Ljal_open2:
                addi s5, s5, 1
                j    .Ljal_adv
            .Ljal_close:
                addi s5, s5, -1
                j    .Ljal_adv
            .Ljal_sep:
                bnez s5, .Ljal_adv
                beqz s8, .Ljal_adv
                addi s7, s7, 1         # count++
                li   s8, 0
                j    .Ljal_adv
            .Ljal_end:
                bnez s5, .Ljal_close   # ']' aninhado
                beqz s8, .Ljal_done
                addi s7, s7, 1
            .Ljal_done:
                mv   a0, s7
            .Ljal_ret:
                ld   ra, 72(sp)
                ld   s0, 64(sp)
                ld   s1, 56(sp)
                ld   s2, 48(sp)
                ld   s3, 40(sp)
                ld   s4, 32(sp)
                ld   s5, 24(sp)
                ld   s6, 16(sp)
                ld   s7, 8(sp)
                ld   s8, 0(sp)
                addi sp, sp, 80
                ret
            .Ljal_zero:
                li   a0, 0
                j    .Ljal_done
            .Ljal_opstr:
                bnez s5, .Ljal_opstr2
                li   s8, 1             # '"' na profundidade 0: elemento aberto
            .Ljal_opstr2:
                li   s6, 1
                j    .Ljal_adv
            .Ljal_instr:
                li   t1, 92            # escape dentro de string
                beq  a0, t1, .Ljal_esc
                li   t1, 34
                beq  a0, t1, .Ljal_clstr
                j    .Ljal_adv
            .Ljal_esc:
                addi s1, s1, 2
                j    .Ljal_loop
            .Ljal_clstr:
                li   s6, 0
                j    .Ljal_adv
            .Ljal_adv:
                addi s1, s1, 1
                j    .Ljal_loop

            # kof_json_array_elem(json@a0, i@a1) -> a0 = KofString* (texto cru
            # do elemento i; 0 fora do alcance).
            kof_json_array_elem:
                addi sp, sp, -80
                sd   ra, 72(sp)
                sd   s0, 64(sp)
                sd   s1, 56(sp)
                sd   s2, 48(sp)
                sd   s3, 40(sp)
                sd   s4, 32(sp)
                sd   s5, 24(sp)
                sd   s6, 16(sp)
                sd   s7, 8(sp)
                sd   s8, 0(sp)
                mv   s0, a0            # json
                mv   s4, a1            # target i
                lw   s2, 16(s0)        # len
                li   s1, 0             # cur
                li   s5, 0             # depth
                li   s6, 0             # in_str
                li   s3, 0             # elem idx
                li   s7, 0             # start offset (0 = nenhum)
                li   s8, 0             # len final (após o trim)
            .Ljae_skip:                # pula ws + '[' (o mesmo skip do len)
                bge  s1, s2, .Ljae_out
                add  t0, s0, s1
                lbu  a0, 24(t0)
                li   t1, 32
                beq  a0, t1, .Ljae_skipadv
                li   t1, 9
                beq  a0, t1, .Ljae_skipadv
                li   t1, 10
                beq  a0, t1, .Ljae_skipadv
                li   t1, 13
                beq  a0, t1, .Ljae_skipadv
                li   t1, 91            # '['
                bne  a0, t1, .Ljae_out
                addi s1, s1, 1
                j    .Ljae_loop
            .Ljae_skipadv:
                addi s1, s1, 1
                j    .Ljae_skip
            .Ljae_loop:
                bge  s1, s2, .Ljae_out
                add  t0, s0, s1
                lbu  a0, 24(t0)
                bnez s6, .Ljae_instr
                li   t1, 34
                beq  a0, t1, .Ljae_opstr
                li   t1, 123           # '{'
                beq  a0, t1, .Ljae_open
                li   t1, 91            # '['
                beq  a0, t1, .Ljae_open
                li   t1, 125           # '}'
                beq  a0, t1, .Ljae_close
                li   t1, 93            # ']'
                beq  a0, t1, .Ljae_end
                li   t1, 44            # ','
                beq  a0, t1, .Ljae_sep
                bnez s5, .Ljae_adv
                bnez s7, .Ljae_adv
                mv   s7, s1            # primeiro content do elemento
                j    .Ljae_adv
            .Ljae_open:
                bnez s7, .Ljae_open2
                mv   s7, s1            # o '{'/'[' abre o elemento
            .Ljae_open2:
                addi s5, s5, 1
                j    .Ljae_adv
            .Ljae_close:
                addi s5, s5, -1
                j    .Ljae_adv
            .Ljae_sep:
                bnez s5, .Ljae_adv
                beq  s3, s4, .Ljae_emit # este e' o elemento pedido
                addi s3, s3, 1
                li   s7, 0
                j    .Ljae_adv
            .Ljae_end:
                bnez s5, .Ljae_close
                beq  s3, s4, .Ljae_emit
            .Ljae_out:
                li   a0, 0
                j    .Ljae_ret
            .Ljae_opstr:
                bnez s7, .Ljae_opstr2
                mv   s7, s1
            .Ljae_opstr2:
                li   s6, 1
                j    .Ljae_adv
            .Ljae_instr:
                li   t1, 92
                beq  a0, t1, .Ljae_esc
                li   t1, 34
                beq  a0, t1, .Ljae_clstr
                j    .Ljae_adv
            .Ljae_esc:
                addi s1, s1, 2
                j    .Ljae_loop
            .Ljae_clstr:
                li   s6, 0
                j    .Ljae_adv
            .Ljae_adv:
                addi s1, s1, 1
                j    .Ljae_loop
            .Ljae_emit:
                sub  s8, s1, s7        # len bruto = cur - start
            .Ljae_trim:
                beqz s8, .Ljae_mk
                add  t0, s0, s7
                add  t0, t0, s8        # json + start + len
                lbu  a0, 23(t0)        # data[start+len-1] (data base = +24)
                li   t1, 32
                beq  a0, t1, .Ljae_trimdec
                li   t1, 9
                beq  a0, t1, .Ljae_trimdec
                li   t1, 10
                beq  a0, t1, .Ljae_trimdec
                li   t1, 13
                beq  a0, t1, .Ljae_trimdec
                j    .Ljae_mk
            .Ljae_trimdec:
                addi s8, s8, -1
                j    .Ljae_trim
            .Ljae_mk:
                addi a0, s8, 25
                call kof_alloc
                li   t1, 1
                sw   t1, 0(a0)
                sw   zero, 4(a0)
                sd   zero, 8(a0)
                sw   s8, 16(a0)
                sw   zero, 20(a0)
                li   t2, 0
            .Ljae_cpy:
                bge  t2, s8, .Ljae_nul
                add  t0, s0, s7
                add  t0, t0, t2
                lbu  t3, 24(t0)
                add  t4, a0, t2
                sb   t3, 24(t4)
                addi t2, t2, 1
                j    .Ljae_cpy
            .Ljae_nul:
                add  t4, a0, s8
                sb   zero, 24(t4)
            .Ljae_ret:
                ld   ra, 72(sp)
                ld   s0, 64(sp)
                ld   s1, 56(sp)
                ld   s2, 48(sp)
                ld   s3, 40(sp)
                ld   s4, 32(sp)
                ld   s5, 24(sp)
                ld   s6, 16(sp)
                ld   s7, 8(sp)
                ld   s8, 0(sp)
                addi sp, sp, 80
                ret
            """;
}
