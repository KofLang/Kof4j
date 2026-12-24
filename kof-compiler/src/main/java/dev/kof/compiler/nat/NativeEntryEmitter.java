package dev.kof.compiler.nat;

import dev.kof.compiler.BuiltinTypes;
import dev.kof.compiler.IRClass;
import dev.kof.compiler.IRMethod;

/**
 * §176: a ENTRADA do programa nativo x86 (o `_start`/`main`/`kof_program_entry`)
 * e os `<clinit>` — extraídas do {@link NativeMethodEmitter} (que encostou na
 * linha vermelha de 600 linhas com a chave de mangle com dono do #1214). O
 * comportamento é o mesmo, byte a byte; só mudou o arquivo.
 */
final class NativeEntryEmitter {
    private final NativeBackend nb;
    NativeEntryEmitter(NativeBackend nb) { this.nb = nb; }

    void emitStart(StringBuilder sb, IRClass clazz) {
        if (nb.bios) {
            NativeBaremetalStartEmitter.emitStartBios(nb, sb, clazz);
            return;
        }
        if (nb.uefi) {
            NativeBaremetalStartEmitter.emitStartUefi(nb, sb, clazz);
            return;
        }
        boolean hasMain = clazz.methods().stream().anyMatch(m -> "main".equals(m.name()));
        if (!hasMain) return;
        boolean mainHasArgs = clazz.methods().stream()
                .filter(m -> "main".equals(m.name()))
                .anyMatch(m -> !m.parameterTypes().isEmpty());
        boolean asan = NativeAssembler.asanMode();
        // M-7 (#1135, D-NATIVE-MACOS): o entry do Mach-O e' o `main` que o
        // dyld chama (LC_MAIN) com a ABI C — `%edi=argc`, `%rsi=argv`. O
        // `_start` cru do ELF nao existe num executavel Mach-O (o linker
        // mediu "undefined symbol: _main"); o `main` do Kof vira `_main`
        // pela traducao e o metodo Kof `main` tem simbolo proprio
        // (`<Classe>_main`) — nunca colidem.
        boolean macos = NativeProfile.active.isMacos();
        boolean cAbiEntry = asan || macos;
        if (macos) {
            sb.append("\n.globl main\n");
            sb.append("main:\n");
        } else if (asan) {
            // §7 KOF_ASAN (16/11, a face do #1166): o binário SANITIZADO linka
            // pelo driver gcc COM o crt completo (o .init_array do ASan roda,
            // o atexit roda) — então o entry do Kof NÃO pode se chamar _start
            // (o crt já tem um) e termina via exit@PLT (o LSan reporta). O
            // `main` do crt é a ponte: a stack que ele dá é limpa (o mesmo
            // contrato do entry cru), o layout do emitter fica intacto.
            sb.append("\n.globl kof_program_entry\n");
            sb.append("kof_program_entry:\n");
        } else {
            sb.append("\n.globl _start\n");
            sb.append("_start:\n");
        }
        // §1187 (22/11): o vetor de argumentos vem de FONTES DIFERENTES por
        // modo de entrada — a leitura TEM que acontecer antes do swap de rsp
        // do freestanding, e o modo ASAN recebe a ABI C do crt (NAO a pilha
        // do kernel!). A classe NativeMainArgs tem o detalhe (o comment la
        // explica as tres fontes e o modo de falhar de cada uma).
        if (macos) {
            // M-7 (#1135): o dyld entra com rsp ≡ 8 (mod 16) — o retorno que
            // ele empilhou; o `_start` do ELF entra com rsp ≡ 0. O fundo da
            // pilha e' a pilha do dyld (antes do alinhamento) e o andq
            // reproduz a MESMA invariante do entry Linux: todo `call` do
            // entry sai com rsp 16-alinhado e o callee recebe ≡ 8.
            sb.append("    movq %rsp, kof_main_stack_bottom(%rip)\n");
            sb.append("    andq $-16, %rsp\n");
        }
        if (!macos && !nb.freestanding) {
            // #1220: o argv le (kof_array_alloc/kof_string_from_literal) ANTES
            // do bottom — a primeira alocacao pode disparar a coleta com
            // kof_main_stack_bottom==0, e o kof_gc_mark cai no scan rsp..rsp+4096
            // que le past do mapa quando o topo esta <4KiB -> SIGSEGV antes do
            // main. Registra o bottom (rsp cru da entrada) ANTES do argv. O
            // freestanding troca a pilha depois, entao la o bottom fica pos-swap.
            sb.append("    movq %rsp, kof_main_stack_bottom(%rip)\n");
        }
        if (mainHasArgs) {
            // #1231: List<String> args (lista) vs String[] args (array) — a
            // forma declarada decide o layout da lista que o _start monta. O
            // IR forca parameterTypes a String[] nos dois casos, entao a
            // declaracao real vive no IRLocalVariable do parametro `args`.
            boolean listArgs = clazz.methods().stream()
                    .filter(m -> "main".equals(m.name()) && !m.parameterTypes().isEmpty())
                    .flatMap(m -> m.localVariables().stream())
                    .anyMatch(lv -> BuiltinTypes.isList(lv.type()));
            NativeMainArgs.emit(sb, cAbiEntry, listArgs);
        }
        if (nb.freestanding) {
            // B-1: pilha vinda do linker script, nao a que o carregador deu.
            sb.append("    leaq __kof_stack_top(%rip), %rsp\n");
        }
        // G-6b (16/09): fundo da pilha da thread main (rsp na entrada, antes de
        // qualquer push) — o kof_gc_mark varre a pilha INTEIRA ate aqui, nao so
        // o frame corrente (causa (1) do §260: String viva no frame de main
        // enquanto um helper aloca era INVISIVEL ao mark -> sweep liberava vivo)
        // (o fundo e' a pilha em que o main RODA — depois do swap freestanding)
        if (!macos && nb.freestanding) {
            // freestanding: a pilha e a do linker script (pos-swap) — o bottom
            // e' a pilha em que o main roda.
            sb.append("    movq %rsp, kof_main_stack_bottom(%rip)\n");
        }
        // §1274: o PISO da pilha main — bottom - 4MB. A reserva tem que ficar
        // ABAIXO do fim REAL da stack (o ulimit Linux é tipicamente 8MB):
        // com o piso 4MB acima do fim, o guard dispara enquanto a página
        // do rsp ainda é mapeada (o handler escreve/roda) — com o piso no
        // próprio fim, o push do prólogo já SIGSEGV antes da checagem.
        sb.append("    movq kof_main_stack_bottom(%rip), %rax\n");
        sb.append("    subq $4194304, %rax\n");
        sb.append("    movq %rax, kof_stack_limit(%rip)\n");
        // grava o TID do main thread — limita GC ao main (B-0: via costura kof_plat_)
        sb.append("    call kof_plat_thread_id\n");
        sb.append("    movq %rax, kof_main_tid(%rip)\n");
        // M-4 (#1135): a chave TLS do macOS (a cadeia de excecoes por thread)
        // nasce AQUI — antes dos <clinit> e do main, single-thread (no Linux
        // o corpo e' um ret: o TLS ELF initial-exec ja existe).
        sb.append("    call kof_plat_tls_init\n");
        // §133 (§186): chama cada <clinit> antes do main (ordem de classes no
        // módulo — link-ordem estática; não há dependência dinâmica declarada).
        emitClinitCalls(nb, sb);
        if (mainHasArgs) {
            // M-4 (#1135): o array de args vive no %rbx (callee-saved) — as
            // chamadas do entry (o thread_id, o TLS init, os <clinit>) podem
            // clobberar o %rdi, entao ele e' re-materializado AQUI.
            sb.append("    movq %rbx, %rdi\n");
        }
        sb.append("    call ").append(nb.sanitizeName(clazz.name())).append("_main\n");
        // #431: com externs bindados a libc flusha o stdio DA C antes do
        // exit_group cru — puts/printf da lib ficam no buffer do processo e
        // um _start sem atexit() perde tudo (medição 19/09: puts retornava 10
        // e a linha nunca aparecia). Sem externs: binário não toca libc.
        if (!nb.ffiLibs.isEmpty()) {
            // fflush(NULL): rdi PRECISA ser 0 (lixo = SEGV, medido 19/09) e o
            // glibc usa SSE com stack 16-align — no _start cru o %rsp não é
            // garantido; mesma técnica do shim `pow` (guarda rbp-rsp em rbx,
            // andq $-16, chama, restaura).
            sb.append("    movq %rsp, %rbx\n");
            sb.append("    andq $-16, %rsp\n");
            sb.append("    xorl %edi, %edi\n");
            sb.append("    call fflush@PLT\n");
            sb.append("    movq %rbx, %rsp\n");
        }
        // M32.3: SYS_exit_group (231) — SYS_exit (60) só mata a thread
        // chamadora; com threads do driver Vulkan o processo fica pendurado.
        // B-0 (D-BAREMETAL-BOOT): a saída cruza a costura kof_plat_exit_group.
        // §7 KOF_ASAN: a saída vai pela exit@PLT do libc — o atexit do ASan
        // roda e o LSan reporta (o syscall cru pula o hook; medido no #1166).
        if (asan) {
            // A DISCIPLINA do shim fflush (a mesma do 19/09, a lição §1134 no
            // x86): o glibc usa SSE no caminho do exit/atexit (o __cxa_finalize
            // → o LSan check faz movaps) — o %rsp TEM que estar 16-aligned NO
            // CALL. O entry cru não garante (medido: rsp%16=8 no crash). Não
            // restaura — o processo termina dentro do exit.
            sb.append("    movq %rsp, %rbx\n");
            sb.append("    andq $-16, %rsp\n");
            sb.append("    xorl %edi, %edi\n");
            sb.append("    call exit@PLT\n");
            return;
        }
        sb.append("    xorl %edi, %edi\n");
        sb.append("    call kof_plat_exit_group\n");
    }

    /**
     * §7 KOF_ASAN (16/11, #1166): o stub \\`main\\` que o crt chama — só no
     * modo ASAN. O \\`kof_program_entry\\` nunca retorna (termina em
     * exit@PLT), mas o crt exige um \\`main\\` definido e a ABI de 2 args
     * (argc/argv) fica no lugar certo (rdi/rsi são descartados pelo entry).
     */
    static void emitClinitCalls(NativeBackend nb, StringBuilder sb) {
        for (IRClass c : nb.allClassesMap.values()) {
            for (IRMethod m : c.methods()) {
                if ("<clinit>".equals(m.name())) {
                    sb.append("    call ").append(NativeSymbolMangling.fnSymbol(
                            c.name(), m.name(), m.parameterTypes(), nb.allClassesMap)).append("\n");
                }
            }
        }
    }

    void emitAsanMainBridge(StringBuilder sb) {
        sb.append("\n.globl main\n");
        sb.append("main:\n");
        sb.append("    jmp kof_program_entry\n");
    }
}
