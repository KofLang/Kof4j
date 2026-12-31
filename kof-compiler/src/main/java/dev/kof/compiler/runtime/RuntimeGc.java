package dev.kof.compiler.runtime;
import dev.kof.compiler.NativeRuntime;

/**
 * Emissão do ASM do GC e erros de runtime (kof_gc/kof_process_exit/kof_panic/
 * kof_null_error/kof_bounds_error) do runtime nativo. Domínio isolado do
 * NativeRuntime -- refactor preserva semântica.
 */
public final class RuntimeGc {

    private RuntimeGc() {}

    public static void emitGc(StringBuilder sb) {
        sb.append("""
            .section .data
            .Lgc_tick: .quad 0
            .section .bss
            .balign 8
            # #781 Part B: cabeca da lista intrusiva de cinzas do mark iterativo.
            # Guarda o bloco (payload-32) empilhado; o elo fica em 8(blk)
            # (free_next, campo ocioso de um bloco VIVO). Sempre 0 entre
            # chamadas (o drain esvazia). Viver em .bss e inofensivo: o mark
            # o le como raiz, mas ele so contem um bloco ja marcado.
            _kof_gc_gray: .quad 0
            .section .text
            .globl kof_gc_mark
            .type kof_gc_mark, @function
            kof_gc_mark:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                pushq %rbp
                movq %rsp, %r12
                # G-6b (16/09, causa (1) medida no §260): varre a pilha INTEIRA
                # da thread main (rsp_do_coletor .. kof_main_stack_bottom), nao
                # apenas o frame corrente [rsp..rbp]. Com o scan restrito, uma
                # String viva no frame de main enquanto um helper aloca era
                # INVISIVEL ao mark -> sweep liberava vivo (keep corrompido,
                # supervisor SIGSEGV 139 — ambos medidos com gdb 16/09). Lixo
                # stale de frames ja retornados eh conservador-safe: marca a
                # mais = leak de vida, nunca menos = corrupcao; o try_mark ja
                # filtra pelo intervalo de heap. Cap 64MB = guard contra r13
                # corrompido; fallback sp..sp+4096 mantido (harness asm sem
                # _start gravado, mesmo caminho de antes).
                movq kof_main_stack_bottom(%rip), %r13
                testq %r13, %r13
                je .Lgc_mark_stack_fallback
                cmpq %r13, %r12
                jae .Lgc_mark_stack_fallback
                movq %r13, %rax
                subq %r12, %rax
                cmpq $67108864, %rax
                ja .Lgc_mark_stack_fallback
                jmp .Lgc_mark_stack
            .Lgc_mark_stack_fallback:
                leaq 4096(%r12), %r13
            .Lgc_mark_stack:
                cmpq %r13, %r12
                jge .Lgc_mark_stack_done
                movq (%r12), %rdi
                call kof_gc_mark_transitive
                addq $8, %r12
                jmp .Lgc_mark_stack
            .Lgc_mark_stack_done:
                # raizes estaticas: varre .data+.bss ate _end -- cache/mq/config
                # vivem em .data, NAO bss. #113: kof_heap_root_start agora e
                # emitido na ABERTURA do .data do PROGRAMA (NativeBackend.emit),
                # nao no preamble do runtime — estaticos/strings do usuario
                # apontando p/ heap eram raizes ABAIXO do inicio e ficavam
                # invisiveis ao mark. O topo continua _end (fim do .bss):
                # kof_heap_root_end explicito so entra JUNTO do --gc-sections
                # x86 (S-5 #97) — hoje encolheria o intervalo e under-marcaria.
                leaq kof_heap_root_start(%rip), %r12
                leaq _end(%rip), %r13
            .Lgc_mark_bss:
                cmpq %r13, %r12
                jge .Lgc_mark_bss_done
                movq (%r12), %rdi
                call kof_gc_mark_transitive
                addq $8, %r12
                jmp .Lgc_mark_bss
            .Lgc_mark_bss_done:
            .Lgc_mark_heap_done:
                popq %rbp
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            .globl kof_gc_try_mark
            .type kof_gc_try_mark, @function
            kof_gc_try_mark:
                pushq %rbx
                pushq %r12
                pushq %r10
                xorq %r13, %r13              # #781 B: saida = bloco marcado | 0
                movq %rdi, %r12
                cmpq $0x1000, %r12
                jb .Ltry_done_pop
                testq $7, %r12
                jne .Ltry_done_pop
                movq kof_heap_low(%rip), %rbx
                testq %rbx, %rbx
                je .Ltry_heap_ok
                cmpq %rbx, %r12
                jb .Ltry_done_pop
                movq kof_heap_high(%rip), %rbx
                cmpq %rbx, %r12
                jae .Ltry_done_pop
            .Ltry_heap_ok:
                movq kof_arena_base(%rip), %rax
                testq %rax, %rax
                jne .Ltry_bm             # §542 host: bitmap O(1)
                movq kof_gc_head(%rip), %rbx
                movq $10000, %r10
            .Ltry_loop:
                testq %rbx, %rbx
                je .Ltry_done_pop
                decq %r10
                je .Ltry_done_pop
                leaq 32(%rbx), %rax
                cmpq %rax, %r12
                je .Ltry_found
                movq 0(%rbx), %rcx
                subq $32, %rcx
                leaq 32(%rbx), %rdx
                cmpq %rdx, %r12
                jb .Ltry_next
                addq %rcx, %rdx
                cmpq %rdx, %r12
                jae .Ltry_next
            .Ltry_found:
                cmpb $0, 24(%rbx)
                jne .Ltry_done_pop
                movb $1, 24(%rbx)
                jmp .Ltry_done
            .Ltry_next:
                movq 16(%rbx), %rbx
                jmp .Ltry_loop
            .Ltry_done:
                movq %rbx, %r13              # #781 B: bloco marcado p/ a worklist
                popq %r10
                popq %r12
                popq %rbx
                ret
            .Ltry_done_pop:
                popq %r10
                popq %r12
                popq %rbx
                ret
            .Ltry_bm:
                # §542 host: O(1) pelo bitmap de inícios-de-bloco (mmap'd; ver
                # _kof_bm_ptr). Só marca se r12-32 for um início de bloco real
                # (mesma semântica exata do bitmap cross).
                movq _kof_bm_ptr(%rip), %rdx
                movq %r12, %rcx
                subq %rax, %rcx          # ptr - arena_base
                subq $32, %rcx           # offset do header
                js .Ltry_done_pop
                shrq $4, %rcx
                movq %rcx, %rax
                shrq $6, %rax
                movq (%rdx,%rax,8), %rdx
                andl $63, %ecx
                shrq %cl, %rdx
                andl $1, %edx
                je .Ltry_done_pop
                leaq -32(%r12), %rbx
                cmpb $0, 24(%rbx)
                jne .Ltry_done_pop
                movb $1, 24(%rbx)
                jmp .Ltry_done

            # #781 Part B: marcar a partir de um candidato a raiz de forma
            # ITERATIVA. A varredura recursiva antiga consumia ~72 B de pilha
            # nativa por nivel de profundidade — uma lista ligada de 200 000
            # nos (~14 MiB) estourava a pilha Linux de 8 MiB e dava SIGSEGV.
            # Agora o candidato entra pelo kof_gc_try_mark (O(1) bitmap, que
            # devolve o bloco em %r13 ou 0) e o fecho e percorrido por uma
            # worklist intrusiva: o elo fica em 8(blk) (free_next, ocioso num
            # bloco vivo) e a cabeca em _kof_gc_gray. Marcar um bloco e empilhar
            # seus campos-ponteiro NAO-visitados; nada de recursao, pilha
            # nativa O(1). Preserva a semantica conservadora: todo ponteiro de
            # campo e tentado; blocos ja marcados nao re-varrem; o bitmap O(1)
            # do §542 decide inicio-de-bloco e o try_mark nao toca blocos ja
            # marcados (idempotente).
            .globl kof_gc_mark_transitive
            .type kof_gc_mark_transitive, @function
            kof_gc_mark_transitive:
                pushq %rbx
                pushq %rbp
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                call kof_gc_try_mark
                testq %r13, %r13
                je .Lmt_ret
                # empilha a raiz: link[blk] = cabeca (0 no caso comum)
                movq _kof_gc_gray(%rip), %rax
                movq %rax, 8(%r13)
                movq %r13, _kof_gc_gray(%rip)
            .Lmt_drain:
                movq _kof_gc_gray(%rip), %r13
                testq %r13, %r13
                je .Lmt_ret
            .Lmt_loop:
                movq %r13, %rbx              # blk = pop()
                movq 8(%rbx), %rax
                movq %rax, _kof_gc_gray(%rip)
                movq 0(%rbx), %rcx           # size total
                testq %rcx, %rcx
                je .Lmt_after
                leaq 32(%rbx), %r14          # inicio do payload
                leaq 32(%rbx), %r15
                addq %rcx, %r15              # fim = payload + size
            .Lmt_fields:
                cmpq %r15, %r14
                jae .Lmt_after
                movq (%r14), %rdi
                testq %rdi, %rdi
                je .Lmt_next
                pushq %r14
                pushq %r15
                call kof_gc_try_mark
                popq %r15
                popq %r14
                testq %r13, %r13
                je .Lmt_next
                # empilha: link[blk] = cabeca; cabeca = blk
                movq _kof_gc_gray(%rip), %rax
                movq %rax, 8(%r13)
                movq %r13, _kof_gc_gray(%rip)
            .Lmt_next:
                addq $8, %r14
                jmp .Lmt_fields
            .Lmt_after:
                jmp .Lmt_drain
            .Lmt_ret:
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbp
                popq %rbx
                ret

            .globl kof_gc_sweep
            .type kof_gc_sweep, @function
            kof_gc_sweep:
                # Percorre a GC list; para cada bloco:
                #   byte flags @24: bit0=mark, bit1=in-free-list
                #   mark==1       -> limpa mark (sobreviveu ao ciclo)
                #   mark==0, !free-> insere na free list (morto), seta bit1
                pushq %rbx
                pushq %r12
                movq kof_gc_head(%rip), %rbx
            .Lgc_sweep_loop:
                testq %rbx, %rbx
                je .Lgc_sweep_done
                movzbl 24(%rbx), %eax
                testb $1, %al
                jz .Lgc_sweep_free_it
                # sobreviveu: limpa mark
                andb $~1, %al
                movb %al, 24(%rbx)
                jmp .Lgc_sweep_next
            .Lgc_sweep_free_it:
                testb $2, %al
                jnz .Lgc_sweep_next         # ja esta na free list
                # insere na free list por classe de tamanho (#1257/#1258):
                # exata (< 2048, size>>3); 256 B acima (clamp 319).
                movq 0(%rbx), %r12          # size (total)
                movq %r12, %rcx
                cmpq $2048, %rcx
                jae .Lgc_sweep_blarge
                shrq $3, %rcx
                jmp .Lgc_sweep_bok
            .Lgc_sweep_blarge:
                subq $2048, %rcx
                shrq $8, %rcx
                addq $256, %rcx
                cmpq $319, %rcx
                jbe .Lgc_sweep_bok
                movq $319, %rcx
            .Lgc_sweep_bok:
                leaq kof_free_heads(%rip), %rax
                movq (%rax,%rcx,8), %rdx
                movq %rdx, 8(%rbx)          # next_free = cabeca antiga da classe
                movq %rbx, (%rax,%rcx,8)
                orb $2, 24(%rbx)            # marca como liberado
                incq .Lkof_free_count(%rip)
                addq %r12, .Lkof_free_bytes(%rip)
            .Lgc_sweep_next:
                movq 16(%rbx), %rbx         # proximo na gc list
                jmp .Lgc_sweep_loop
            .Lgc_sweep_done:
                popq %r12
                popq %rbx
                ret

            # collect sem o tick-guard: usado por kof_alloc quando a free
            # list esta esgotada (evita mmap quando ha lixo coletavel).
            # Empilha os callee-saved para que o mark conservador tambem
            # enxergue ponteiros vivos em %rbx/%r12-%r15/%rbp do caller
            # (o mark so varre a stack -- registrador puro era coletado:
            # ex.: 2.º alloc do kof_spawn_handle_new perdia o handle em %rbx).
            # G-6(a) (2.1.x native-multiarch, §260 causa-2): o DERRAME passa a
            # ser GERAL — os 9 caller-saved (rax,rcx,rdx,rsi,rdi,r8-r11) tambem
            # viram raizes visiveis na pilha durante o mark. Era exatamente o
            # buraco medido: temporarios vivos do backend no call-site do
            # kof_alloc (parse/toFloat, bloco do handle no spawn path) em
            # registrador -> mark nao via -> sweep liberava bloco VIVO -> 139.
            # Custo: 9 push/pop por coletar (nao por alloc). Um inteiro que
            # por acaso imita endereco de bloco so SUPERRETEN (try_mark confere
            # alinhamento, faixa do heap e pertencimento a gc-list) — nunca
            # corrompe.
            .globl kof_gc_collect_now
            .type kof_gc_collect_now, @function
            kof_gc_collect_now:
                # #1261: o coletor MANUAL (time.collect()) honra o MESMO gate do
                # caminho automatico — com kof_spawn_count != 0 (qualquer spawn
                # ja feito, contador cumulativo) as pilhas dos workers NAO sao
                # raizes (C-04, memory-safety): coletar aqui libertaria dados
                # que a tarefa ainda usa (medido: a lista da tarefa virava a do
                # main, rc=0 sem erro).
                cmpq $0, kof_spawn_count(%rip)
                jne .Lgc_collect_now_skip
                pushq %rax
                pushq %rcx
                pushq %rdx
                pushq %rsi
                pushq %rdi
                pushq %r8
                pushq %r9
                pushq %r10
                pushq %r11
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                pushq %rbp
                call kof_gc_mark
                call kof_gc_sweep
                popq %rbp
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                popq %r11
                popq %r10
                popq %r9
                popq %r8
                popq %rdi
                popq %rsi
                popq %rdx
                popq %rcx
                popq %rax
                ret
            .Lgc_collect_now_skip:
                ret

            .globl kof_gc_collect
            .type kof_gc_collect, @function
            kof_gc_collect:
                movq .Lgc_tick(%rip), %rax
                andq $4095, %rax
                jne .Lgc_collect_skip
                pushq %rbx
                call kof_gc_mark
                call kof_gc_sweep
                popq %rbx
            .Lgc_collect_skip:
                incq .Lgc_tick(%rip)
                ret
            .globl kof_gc_tick
            .type kof_gc_tick, @function
            kof_gc_tick:
                movq .Lgc_tick(%rip), %rax
                ret
            """);
    }

    public static void emitProcessExit(StringBuilder sb) {
        sb.append("""
            .section .text
            .globl kof_process_exit
            .type kof_process_exit, @function
            kof_process_exit:
                call kof_plat_exit
            """);
    }

    public static void emitPanic(StringBuilder sb) {
        // §129 (DECISIONS §2, option B): o handler chain é PER-THREAD (TLS
        // local-exec, `%fs:...@tpoff`) — cada thread tem o próprio topo. Antes
        // era um `.data` global compartilhado: um `throw` sem handler dentro de
        // um worker fazia longjmp no frame da MAIN (corrompia a pilha dela).
        // O x86 é dinamicamente ligado (-lc), então o ld.so já inicializa o
        // TLS da main thread e o pthread_create o das novas. riscv/aarch usam
        // a tabela por-TID `kof_exc_slots` (port 19/09) — o TLS-via-`tp` foi
        // provado ABI-inseguro (quebra a TLS da libc; ver known-bugs §129
        // adendo 19/09).
        sb.append("""
            .section .tbss,"awT",@nobits
            .balign 8
            kof_exc_chain: .quad 0
            kof_stack_limit_tls: .quad 0
            .section .text
            .globl kof_panic
            .type kof_panic, @function
            kof_panic:
                # B-1b face (i) (22/09, sessão 9093): mensagem de panic é SEMPRE
                # string (todos os call-sites passam .asciz) — usar o dispatcher
                # genérico kof_println arrastava kof_double_to_string/kof_float_to_string
                # (snprintf/strtod) para TODO objeto freestanding, mesmo sem float no programa.
                # §451 (23/09, lane baremetal 9092): kof_println_string esperava
                # KofString (length em 16(%rdi)) e imprimia LIXO com o .asciz do
                # panic — bug latente exposto pelo OOM do heap freestanding (B-1).
                # kof_print lê até o NUL (C-string), sem arrastar dtoa.
                call kof_print
                leaq .Lnewline(%rip), %rdi
                call kof_print
                movq $1, %rdi
                call kof_plat_exit
            """);
        sb.append("""
            .globl kof_throw_string
            .type kof_throw_string, @function
            kof_throw_string:
                movq %rdi, %rsi
                call kof_plat_tls_get       # M-4 (#1135): a cadeia de exceções pela costura
                testq %rax, %rax
                jz .Lkof_throw_panic
                movq 8(%rax), %rsp
                movq 16(%rax), %rbp
                movq 24(%rax), %rcx
                pushq %rdi
                pushq %rcx
                movq %rcx, %rdi
                call kof_plat_tls_set        # M-4 (#1135): a cadeia pela costura
                popq %rcx
                popq %rdi
                movq 0(%rax), %rcx
                testq %rcx, %rcx
                jz .Lkof_throw_panic
                jmp *%rcx
            .Lkof_throw_panic:
                movq %rsi, %rdi
                call kof_println_string
                movq $1, %rdi
                call kof_plat_exit
            """);
    }

    public static void emitNullError(StringBuilder sb) {
        sb.append(".Lstr_null_err: .asciz \"Runtime error: null pointer access\"\n");
        sb.append("""
            .globl kof_null_error
            .type kof_null_error, @function
            kof_null_error:
                leaq .Lstr_null_err(%rip), %rdi
                call kof_panic
            """);
    }

    public static void emitBoundsError(StringBuilder sb) {
        sb.append(".Lstr_bounds_err: .asciz \"Runtime error: array index out of bounds\"\n");
        sb.append("""
            .globl kof_bounds_error
            .type kof_bounds_error, @function
            kof_bounds_error:
                # §729: erro de bounds CAPTURAVEL (era kof_panic/aborto);
                # a mensagem e' uma KofString (o catch LE o header).
                leaq .Lstr_bounds_err(%rip), %rdi
                movl $40, %esi
                call kof_string_from_literal
                movq %rax, %rdi
                call kof_throw_string
            """);
    }

}