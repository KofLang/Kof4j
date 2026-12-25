package dev.kof.compiler.nat;
import dev.kof.compiler.KofArrayLength;
import dev.kof.compiler.KofArrayLoad;
import dev.kof.compiler.KofArrayStore;
import dev.kof.compiler.KofCallKind;
import dev.kof.compiler.KofCatchStart;
import dev.kof.compiler.KofCheckCast;
import dev.kof.compiler.KofFunctionAddress;
import dev.kof.compiler.KofDup;
import dev.kof.compiler.KofDup2;
import dev.kof.compiler.KofDupX1;
import dev.kof.compiler.KofDupX2;
import dev.kof.compiler.KofInstanceOf;
import dev.kof.compiler.KofJump;
import dev.kof.compiler.KofLabel;
import dev.kof.compiler.KofPop;
import dev.kof.compiler.KofPop2;
import dev.kof.compiler.KofReturn;
import dev.kof.compiler.KofReturnVoid;
import dev.kof.compiler.KofThrow;
import dev.kof.compiler.KofContinueLabel;
import dev.kof.compiler.KofStatementIf;
import dev.kof.compiler.KofExcUnlink;
import dev.kof.compiler.KofTryEnd;
import dev.kof.compiler.KofTryStart;
import dev.kof.compiler.KofUnary;
import dev.kof.compiler.NativeRuntime;

import dev.kof.compiler.IRClass;
import dev.kof.compiler.IRMethod;
import dev.kof.compiler.KofOperation;
import dev.kof.compiler.SourcePosition;
import dev.kof.compiler.LabelId;
import dev.kof.compiler.Type;
import dev.kof.compiler.BuiltinTypes;
import dev.kof.compiler.TypeMetrics;
import dev.kof.compiler.CompilerTypes;
import dev.kof.compiler.KofCall;
import dev.kof.compiler.KofBinary;
import dev.kof.compiler.KofLoadLiteral;
import dev.kof.compiler.KofConditionalJump;
import dev.kof.compiler.KofLoadLocal;
import dev.kof.compiler.KofStoreLocal;
import dev.kof.compiler.KofNewObject;
import dev.kof.compiler.KofNewArray;
import dev.kof.compiler.KofNewMultiArray;
import dev.kof.compiler.KofLoadField;
import dev.kof.compiler.KofStoreField;
import dev.kof.compiler.KofGetStatic;
import dev.kof.compiler.KofPutStatic;
import dev.kof.compiler.IRLocalVariable;
import dev.kof.compiler.IRBasicBlock;
import java.util.ArrayList;
import java.util.List;

/** F3: emissão de métodos/operações x86 (emitMethod/emitOperation/emitStart). */
final class NativeMethodEmitter {
    private final NativeBackend nb;
    NativeMethodEmitter(NativeBackend nb) { this.nb = nb; }

    /**
     * D-CODEGEN-REWRITE: register-mapped locals for the CURRENT method, or null
     * when the method is not eligible / the feature is off. Set at the top of
     * {@link #emitMethod} and consulted by the local load/store and the returns.
     */
    private NativeRegisterLocalSupport regLocals;

    void emitMethod(StringBuilder sb, IRClass clazz, IRMethod method) {
        // #133 (§186): <clinit> AGORA é emitido (método estático normal — sem
        // `this`, sem parâmetros); era descartado, e os inicializadores
        // estáticos não-constantes nunca rodavam (ficavam 0/null/undefined).
        // O _start chama cada <clinit> antes de main.
        int bodyStart = sb.length();

        nb.currentClass = clazz;

        String mangled = NativeSymbolMangling.fnSymbol(clazz.name(), method, nb.allClassesMap);
        nb.functionMangleMap.put(NativeSymbolMangling.fnKey(clazz.name(), method, nb.allClassesMap), mangled);
        nb.functionMangleMap.put(NativeSymbolMangling.ownedKey(clazz.name(), method.name(), method.parameterTypes(), nb.allClassesMap), mangled);
        sb.append("\n.globl ").append(mangled).append("\n");
        sb.append(".type ").append(mangled).append(", @function\n");
        sb.append(mangled).append(":\n");

        // §1274: a GUARDA de stack-overflow compara o rsp DESCONTADO o frame
        // que ESTA função vai usar (frameSize é calculado abaixo — o check
        // é emitido depois do cálculo, no fim do prologue): os writes do
        // frame (`mov ...,-N(%rbp)`) são os primeiros toques na página de
        // guarda e segfaultam ANTES de qualquer próximo prólogo checar. O
        // `subq frameSize` vem antes do check; o check compara o rsp
        // pós-sub contra o piso (3 instruções sem write adicional).

        int maxSlot = method.localVariables().stream()
                .mapToInt(IRLocalVariable::index).max().orElse(0);
        // §541/§542: reserva o rascunho dos args de pilha para TODO call com
        // stack args (não só construtores) — o call-site x86 guarda os args
        // 6+/7+ em slots do frame ANTES de re-empurrá-los. A base do rascunho
        // é logo abaixo dos locais (nb.scratchOffset), então os locais reais
        // nunca são sobrescritos. Antes: offset fixo -256-s*8 colidia com
        // locais >32 slots (corrupção silenciosa no x86).
        int maxCallStackArgs = 0;
        for (IRBasicBlock bb : method.basicBlocks()) {
            for (KofOperation op : bb.operations()) {
                if (op instanceof KofCall kc) {
                    // reserva n slots de rascunho (cobre o spill genérico
                    // n-5 e os temporários por-arg do FFI, indexados por i).
                    maxCallStackArgs = Math.max(maxCallStackArgs, kc.parameterTypes().size());
                }
            }
        }
        int localsBytes = (maxSlot + 1) * 8;
        nb.frameLocalsBytes = localsBytes;
        // D-CODEGEN-REWRITE: register-mapped locals for eligible int-only methods.
        this.regLocals = NativeRegisterLocalSupport.forMethod(method, localsBytes);
        int saveBytes = regLocals == null ? 0 : regLocals.saveBytes();
        int extraFrame = maxCallStackArgs > 0 ? maxCallStackArgs * 8 : 0;
        int frameSize = Math.max(localsBytes + saveBytes, 16) + extraFrame;
        frameSize = (frameSize + 15) & ~15;
        // §1274: o prologue PRIMEIRO (pushq %rbp; movq %rsp,%rbp — os writes
        // dos locais usam -N(%rbp) e o frame tem que existir), o subq do
        // frame, e a GUARDA por ÚLTIMO (compara o rsp pós-frame contra o
        // piso: os writes do frame desta função estão cobertos pelo check;
        // o SIGSEGV só ocorreria DEPOIS do check se o frame cruzasse a
        // página — impossível com o piso 4MB acima do fim real).
        sb.append("    pushq %rbp\n");
        sb.append("    movq %rsp, %rbp\n");
        if (frameSize > 0) {
            sb.append("    subq $").append(frameSize).append(", %rsp\n");
        }
        if (!nb.freestanding) {
            // §1274: a guarda é SO para os perfis host (Linux/macOS x86-64 —
            // o `kof_main_stack_bottom` é gravado no _start deles). Os perfis
            // bare-metal (FREESTANDING/BIOS/UEFI) têm as próprias stacks (o
            // linker script) e o .bss zero é um piso 0: o guard dispararia
            // em TODA função (o UEFI quebrou com o guard incondicional).
            // #1219: a pilha de um worker `spawn` (pthread) fica ABAIXO da
            // principal -> o piso global (main_bottom - 4MB) disparava em todo
            // worker. O trampolim grava um piso POR-THREAD (TLS, 0 = main) —
            // o prólogo usa o TLS quando há, senão o global.
            // No perfil macOS o TLS ELF (`%fs:...@tpoff`) não existe: o piso
            // por thread vem da costura (pthread key), que preserva todos os
            // registradores exceto %rax — seguro no prólogo, antes dos args
            // irem para os slots.
            if (dev.kof.compiler.nat.NativeProfile.active.isMacos()) {
                sb.append("    call kof_plat_stack_limit_get\n");
            } else {
                sb.append("    movq %fs:kof_stack_limit_tls@tpoff, %rax\n");
            }
            sb.append("    testq %rax, %rax\n");
            sb.append("    jnz .Lstk_").append(mangled).append("\n");
            sb.append("    movq kof_stack_limit(%rip), %rax\n");
            sb.append(".Lstk_").append(mangled).append(":\n");
            sb.append("    cmpq %rax, %rsp\n");
            sb.append("    jbe kof_stack_overflow_handler\n");
        }

        int intArgIdx = 0;
        // bug 9: capturas de lambda NÃO são args de entrada (são carregadas
        // dos campos do objeto via ops). O prologue antigo iterava os locals
        // na ordem de inserção [this, capture, param] e consumia rsi/rdx para
        // a captura — o param real ficava com registro errado (lixo).
        // Params ocupam os slots 1..(soma das larguras) — só eles recebem
        // registros; capturas (slots acima) são preenchidas pelas ops.
        int paramSlotMax = 1;
        for (Type pt : method.parameterTypes()) paramSlotMax += NativeTypeKinds.isDoubleWidthSlot(pt) ? 2 : 1;
        String[] intRegs = {"%rdi", "%rsi", "%rdx", "%rcx", "%r8", "%r9"};
        java.util.List<IRLocalVariable> sortedLocals = new java.util.ArrayList<>(method.localVariables());
        sortedLocals.sort(java.util.Comparator.comparingInt(lv -> lv.index()));
        for (IRLocalVariable lv : sortedLocals) {
            if (NativeLambdaReceiver.isThisReceiver(lv)) {
                sb.append("    movq %rdi, -").append((lv.index() + 1) * 8).append("(%rbp)\n");
                intArgIdx++;
                continue;
            }
            if (lv.index() >= paramSlotMax) {
                // captura de lambda: preenchida pelas ops (KofLoadField) —
                // NÃO consome registro de entrada. §625: zera o slot (não deixa
                // stale) para o GC conservador não seguir lixo como ponteiro.
                // Mesmo padrão latente do cross; aqui não havia regressão
                // observada, mas o slot nunca deve carregar lixo não-ponteiro.
                sb.append("    movq $0, -").append((lv.index() + 1) * 8).append("(%rbp)\n");
                continue;
            }
            if (intArgIdx < 6) {
                sb.append("    movq ").append(intRegs[intArgIdx]).append(", -").append((lv.index() + 1) * 8).append("(%rbp)\n");
            } else {
                // Args beyond register capacity are on the stack.
                // After push %rbp, stack layout is: [saved_rbp][ret_addr][arg7][arg8]...
                int stackOffset = 16 + (intArgIdx - 6) * 8;
                sb.append("    movq ").append(stackOffset).append("(%rbp), %rax\n");
                sb.append("    movq %rax, -").append((lv.index() + 1) * 8).append("(%rbp)\n");
            }
            intArgIdx++;
        }

        if (regLocals != null) {
            // Save the used callee-saved registers into the EXTENDED frame and
            // copy each register-placed param from its staged frame slot. Use the
            // REAL param-slot count: paramSlotMax counts slot 0 as `this` even for
            // a STATIC method, so it over-counts by one there — copying the extra
            // slot would clobber a live register-placed param (MEASURED SIGSEGV).
            boolean hasThis = false;
            for (IRLocalVariable lv : sortedLocals) {
                if (lv.name().equals("this")) { hasThis = true; break; }
            }
            int realParamSlots = hasThis ? paramSlotMax : paramSlotMax - 1;
            regLocals.emitPrologue(sb, sortedLocals, realParamSlots);
        }

        boolean endsWithReturn = false;
        for (IRBasicBlock block : method.basicBlocks()) {
            for (KofOperation op : block.operations()) {
                if (op instanceof KofReturn || op instanceof KofReturnVoid) endsWithReturn = true;
                emitOperation(sb, op, method);
            }
        }

        if (!endsWithReturn) {
            if (nb.usesConcurrency && "main".equals(method.name())) {
                // join implícito: nenhuma tarefa spawnada fica orfa
                sb.append("    call kof_spawn_join_all\n");
            }
            restoreCalleeSavedForReturn(sb);
            sb.append("    movq %rbp, %rsp\n");
            sb.append("    popq %rbp\n");
            sb.append("    ret\n");
        }
        if (nb.debugInfo) {
            // frente 4 fatia 1/2: fim da funcao p/ DW_AT_high_pc (offset) + registro
            sb.append(".Lfe_").append(mangled).append(":\n");
            int declLine = 1;
            if (method.debugInfo() != null && !method.debugInfo().positions().isEmpty()) {
                for (SourcePosition pos : method.debugInfo().positions().values()) {
                    if (pos.line() > 0 && (declLine == 1 || pos.line() < declLine)) declLine = pos.line();
                }
            }
            java.util.List<NativeDwarf.Local> params = new java.util.ArrayList<>();
            java.util.List<NativeDwarf.Local> locals = new java.util.ArrayList<>();
            for (IRLocalVariable lv : method.localVariables()) {
                if (lv.name() == null || lv.name().isEmpty() || lv.name().startsWith("tmp")
                        || lv.name().startsWith("cap") || lv.name().startsWith("lambda$")) {
                    continue; // temporarios do lowering nao sao nome Kof
                }
                // §19: a register-placed local is described by its register,
                // not by a frame slot the register model never writes.
                String placed = regOf(lv.index());
                Integer regNumber = placed == null ? null : NativeDwarf.dwarfRegNumber(placed);
                NativeDwarf.Local slot = new NativeDwarf.Local(lv.name(),
                        NativeDwarf.slotOffset(lv.index()), NativeDwarf.dwarfKindOf(lv.type()),
                        regNumber);
                if (lv.index() < paramSlotMax) {
                    params.add(slot);
                } else {
                    locals.add(slot);
                }
            }
            nb.kofDwarf.add(mangled, method.name(), declLine,
                    NativeDwarf.dwarfKindOf(method.returnType()), params, locals);
        }
        // §7 x86_64 ("lower-cost instruction selection"): collapse the stack
        // machine's `pushq %X; popq %Y` pairs (adjacent, no label between) into
        // `movq %X, %Y` — one instruction instead of two.
        NativeX86Peephole.collapsePushPopPairs(sb, bodyStart);
    }

    /** The register a slot is placed in, or null when it is in the frame. */
    private String regOf(int slot) {
        return regLocals == null ? null : regLocals.register(slot);
    }

    /** Restore the used callee-saved registers at a return (no-op when inactive). */
    private void restoreCalleeSavedForReturn(StringBuilder sb) {
        if (regLocals != null) regLocals.emitReturnRestore(sb);
    }

    @SuppressWarnings("unused")
    void emitOperation(StringBuilder sb, KofOperation op, IRMethod currentMethod) {
        if (nb.debugInfo && currentMethod.debugInfo() != null) {
            SourcePosition dbg = currentMethod.debugInfo().positions().get(op);
            if (dbg != null && dbg.line() > 0) {
                // .loc <file> <line> <col>: o as gera .debug_line (DWARF)
                sb.append("    .loc 1 ").append(dbg.line()).append(" 0\n");
            }
        }
        switch (op) {
            case KofLoadLiteral lit -> {
                nb.lastPushedType = lit.type();
            }
            case KofLoadLocal ll -> {
                nb.lastPushedType = ll.type();
            }
            case KofLoadField lf -> {
                nb.lastPushedType = lf.fieldType();
            }
            case KofArrayLength _ -> {
                nb.lastPushedType = Type.PrimitiveType.INT;
            }
            case KofBinary kb -> {
                nb.lastPushedType = kb.operandType();
            }
            case KofUnary ku -> {
                nb.lastPushedType = ku.operandType();
            }
            case KofCall kc -> {
                nb.lastPushedType = kc.returnType();
            }
            case null, default -> { }  // no-op p/ null ou tipo nao-casado (paridade com o if-else)
        }

        switch (op) {
            case KofLoadLiteral lit -> nb.emitLoadLiteral(sb, lit);
            case KofLoadLocal ll -> NativeRegisterLocalAsm.loadLocal(sb, ll.index(), regOf(ll.index()));
            case KofStoreLocal sl -> NativeRegisterLocalAsm.storeLocal(sb, sl.index(), regOf(sl.index()));
            case KofLoadField lf -> {
                if (lf.ownerType() instanceof Type.ClassType ctLF && "MemEntry".equals(ctLF.name()) && "key".equals(lf.name())) {
                }
                sb.append("    popq %rdi\n");
                if (BuiltinTypes.isString(lf.ownerType()) && "length".equals(lf.name())) {
                    // String.length conta code units UTF-16 (paridade JVM/JS),
                    // não o byte length @16 (bug 43).
                    sb.append("    call kof_string_length\n");
                    sb.append("    pushq %rax\n");
                    break;
                }
                int offset = nb.resolveFieldOffset(lf.ownerType(), lf.name());
                sb.append("    movq ").append(offset).append("(%rdi), %rax\n");
                sb.append("    pushq %rax\n");
            }
            case KofStoreField sf -> {
                sb.append("    popq %rax\n");
                sb.append("    popq %rcx\n");
                int offset = nb.resolveFieldOffset(sf.ownerType(), sf.name());
                sb.append("    movq %rax, ").append(offset).append("(%rcx)\n");
            }
            case KofBinary kb -> NativeX86Arith.emitBinary(sb, kb);
            case KofUnary ku -> NativeX86Arith.emitUnary(sb, ku);
            case KofReturn _ -> {
                if (nb.usesConcurrency && "main".equals(currentMethod.name())) {
                    // join implícito no fim do main — nenhuma tarefa órfã.
                    // (main sempre termina em um return explícito/implícito,
                    //  então o join vai no epílogo do return, não no bloco
                    //  !endsWithReturn — que nunca roda para o main.)
                    sb.append("    call kof_spawn_join_all\n");
                }
                NativeReturnEmit.popReturnValue(sb);
                restoreCalleeSavedForReturn(sb);
                sb.append("    movq %rbp, %rsp\n");
                sb.append("    popq %rbp\n");
                sb.append("    ret\n");
            }
            case KofReturnVoid _ -> {
                if (nb.usesConcurrency && "main".equals(currentMethod.name())) {
                    sb.append("    call kof_spawn_join_all\n");
                }
                restoreCalleeSavedForReturn(sb);
                sb.append("    movq %rbp, %rsp\n");
                sb.append("    popq %rbp\n");
                sb.append("    ret\n");
            }
            case KofLabel kl -> sb.append(nb.resolveLabel(kl.label())).append(":\n");
            case KofCatchStart kcs -> {
                sb.append(nb.resolveLabel(kcs.handlerLabel())).append(":\n");
                sb.append("    addq $32, %rsp\n");
                // The caught exception arrives in %rdi. Store it to the local's
                // REGISTER when it is register-placed, else to its frame slot —
                // otherwise a register-placed caught var reads a stale value
                // (MEASURED: SIGSEGV when a reference local was register-placed).
                String catchReg = regOf(kcs.localIndex());
                if (catchReg != null) {
                    sb.append("    movq %rdi, %").append(catchReg).append("\n");
                } else {
                    sb.append("    movq %rdi, -").append((kcs.localIndex() + 1) * 8).append("(%rbp)\n");
                }
            }
            case KofTryStart kts -> {
                sb.append(nb.resolveLabel(kts.startLabel())).append(":\n");
                sb.append("    subq $32, %rsp\n");
                sb.append("    leaq ").append(nb.resolveLabel(kts.handlerLabel())).append("(%rip), %rax\n");
                sb.append("    movq %rax, 0(%rsp)\n");
                sb.append("    movq %rsp, 8(%rsp)\n");
                sb.append("    movq %rbp, 16(%rsp)\n");
                sb.append("    call kof_plat_tls_get        # M-4 (#1135): a cadeia pela costura\n");
                sb.append("    movq %rax, %rcx\n");
                sb.append("    movq %rcx, 24(%rsp)\n");
                sb.append("pushq %rdi\n");
                sb.append("pushq %rcx\n");
                sb.append("leaq 16(%rsp), %rdi\n");
                sb.append("call kof_plat_tls_set        # M-4 (#1135): a cadeia pela costura\n");
                sb.append("popq %rcx\n");
                sb.append("popq %rdi\n");
            }
            case KofStatementIf _ -> {
                // §267: marcador de if de statement (uso exclusivo do dispatcher JS) — no-op
            }
            case KofContinueLabel _ -> {
                // §266: marcador estrutural (fronteira corpo/update do for) — no-op
            }
            case KofExcUnlink _ -> {
                // §549/§551: pop de handler control-flow (caminho normal do try,
                // break/continue/return que atravessam região). A base do frame
                // NÃO é necessariamente `rsp` — lê do TOPO da cadeia (o TLS
                // kof_exc_chain guarda a base salva no KofTryStart), religa o
                // prev e restaura rsp antes de transferir o controle.
                sb.append("    call kof_plat_tls_get        # M-4 (#1135): a cadeia pela costura\n");
                sb.append("    movq 24(%rax), %rcx\n");
                sb.append("pushq %rdi\n");
                sb.append("pushq %rcx\n");
                sb.append("movq %rcx, %rdi\n");
                sb.append("call kof_plat_tls_set        # M-4 (#1135): a cadeia pela costura\n");
                sb.append("popq %rcx\n");
                sb.append("popq %rdi\n");
                sb.append("    movq %rax, %rsp\n");
                sb.append("    addq $32, %rsp\n");
            }
            case KofTryEnd _ -> {
                sb.append("    movq 24(%rsp), %rcx\n");
                sb.append("pushq %rdi\n");
                sb.append("pushq %rcx\n");
                sb.append("movq %rcx, %rdi\n");
                sb.append("call kof_plat_tls_set        # M-4 (#1135): a cadeia pela costura\n");
                sb.append("popq %rcx\n");
                sb.append("popq %rdi\n");
                sb.append("    addq $32, %rsp\n");
            }
            case KofJump kj -> sb.append("    jmp ").append(nb.resolveLabel(kj.target())).append("\n");
            case KofConditionalJump kc -> nb.emitConditionalJump(sb, kc);
            case KofCall kc -> nb.emitCall(sb, kc);
            case KofFunctionAddress fa -> NativeOpHelpers.emitFunctionAddress(nb, sb, fa);
            case KofNewObject no -> nb.emitNewObject(sb, no);
            case KofDup _ -> sb.append("    movq (%rsp), %rax\n    pushq %rax\n");
            case KofDup2 _ -> sb.append("""
                    movq (%rsp), %rax
                    movq 8(%rsp), %r11
                    pushq %r11
                    pushq %rax
                    """);
            case KofDupX1 _ -> sb.append("""
                    movq (%rsp), %rax
                    movq 8(%rsp), %r11
                    pushq %rax
                    pushq %r11
                    pushq %rax
                """.stripIndent());
            case KofDupX2 _ -> sb.append("""
                    movq (%rsp), %rax
                    movq 8(%rsp), %r11
                    movq 16(%rsp), %rcx
                    pushq %rax
                    pushq %rcx
                    pushq %r11
                    pushq %rax
                """.stripIndent());
            case KofPop _ -> sb.append("    addq $8, %rsp\n");
            // §142 (12/09): no nativo TODO valor de pilha é 1 qword — inclusive
            // Long/Double (o 2º slot da convenção JVM não existe aqui; o frame
            // de LOCAIS reserva 2 slots, mas o valor empilhado é 1). O POP2
            // herdado do JVM (addq $16) desbalanceava a pilha e o push seguinte
            // pisava no local — `mapOf(_,1L).put(_,2L); println(m.size)` dava
            // SIGSEGV (o mapa lido era o System.out). Descartar 1 qword.
            case KofPop2 _ -> sb.append("    addq $8, %rsp\n");
            case KofGetStatic gs -> {
                // campo estático (bug 41): slot global no .data, não no objeto.
                String sym = nb.staticSymbol(nb.staticKey(gs.ownerType()), gs.name());
                sb.append("    leaq ").append(sym).append("(%rip), %rax\n");
                sb.append("    movq 0(%rax), %rax\n");
                sb.append("    pushq %rax\n");
            }
            case KofPutStatic ps -> {
                String sym = nb.staticSymbol(nb.staticKey(ps.ownerType()), ps.name());
                sb.append("    popq %rax\n");
                sb.append("    leaq ").append(sym).append("(%rip), %rcx\n");
                sb.append("    movq %rax, 0(%rcx)\n");
            }
            case KofCheckCast cc -> NativeCastGuard.emitX86(sb, nb, cc.type());
            case KofInstanceOf io -> {
                // §678: a resolução do type id vive no NativeCastGuard (uma
                // cópia só, compartilhada com o cast ESTRITO).
                int targetTypeId = NativeCastGuard.typeId(nb, io.type());
                sb.append("    popq %rdi\n");
                sb.append("    movl $").append(targetTypeId).append(", %esi\n");
                sb.append("    call kof_instanceof\n");
                sb.append("    pushq %rax\n");
            }
            case KofNewArray na -> nb.emitNewArray(sb, na);
            case KofNewMultiArray ma -> nb.emitNewMultiArray(sb, ma);
            case KofArrayLoad al -> nb.emitArrayLoad(sb, al);
            case KofArrayStore as -> nb.emitArrayStore(sb, as);
            case KofArrayLength _ -> nb.emitArrayLength(sb);
            case KofThrow _ -> {
                sb.append("    popq %rdi\n");
                sb.append("    call kof_throw_string\n");
            }
            default -> {
                // Phase D contract (docs/assembly-optimization-plan.md):
                // the emitter lowers exactly NativeOpSupport.X86_64; the switch's
                // cases are its materialization (drift is caught by
                // NativeOpSupportTest BEFORE this can run). R6: never silent.
                assert !NativeOpSupport.supports(op.getClass())
                        : "declared-but-unhandled x86 op: " + op.getClass().getSimpleName();
                throw new UnsupportedOperationException(
                        "operation with no x86 lowering: " + op.getClass().getSimpleName()
                        + " (R6: never silent) in method " + currentMethod.name());
            }
        }
    }

    void emitStart(StringBuilder sb, IRClass clazz) { new NativeEntryEmitter(nb).emitStart(sb, clazz); }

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


}