package dev.kof.compiler;
import java.util.ArrayList;
import java.util.List;

/**
 * FASE 3 (REFACTOR-500, check_500): o bloco {@code lowerIo} extraído de
 * {@link ExpressionBuiltinInstanceCalls} (a classe cruzou 600 linhas com o
 * gate #1184 do §1228) — refactor preserva semântica.
 */
final class ExpressionBuiltinInstanceIo {

    private ExpressionBuiltinInstanceIo() {}

    static int lowerIo(CompilerDriver driver, MethodCallExpr mc, List<KofOperation> ops,
                       String owner, int localIdx, List<IRLocalVariable> locals, Type recvType) {
        if (KofIo.isIdentityMethod(mc.methodName())) {
            return localIdx;
        }
        KofIo.IoCall ioCall = KofIo.instanceMethod(recvType, mc.methodName(), mc.arguments().size());
        if (ioCall != null) {
            // §427: the kof.io File/Path/Directory runtime is not ported to the
            // riscv64/aarch64 cross — only the kof_io_strlen/make_string
            // internals exist there (sqlite/JSON). Emitting the call is a loud
            // `ld` undefined-reference, so refuse honestly at compile time
            // (NAT006), never a link break (R6). D-FULL-PARITY-050 row 13:
            // exists()/isFile()/isDirectory() ARE ported (NativeRiscvAsmIoStat)
            // — those emit; every other face keeps the honest NAT006.
            if (ExpressionBuiltinInstanceCalls.JVM_ONLY_IO.contains(ioCall.function())
                    && (driver.target == Target.NATIVE || driver.target == Target.NATIVE_MACOS
                        || driver.target == Target.NATIVE_RISCV64
                        || driver.target == Target.NATIVE_AARCH64)) {
                if (driver.currentDiagnostics != null) {
                    SourcePosition ioPos = mc.position();
                    driver.currentDiagnostics.error(
                            ioPos != null ? ioPos.file() : "",
                            ioPos != null ? ioPos.line() : 0,
                            ioPos != null ? ioPos.column() : 0, 0,
                            "kof.io: '" + mc.methodName() + "' is not available on the " + driver.target
                                    + " target yet (NAT006) — the durable/NOFOLLOW io faces are JVM-only;"
                                    + " use --target jvm",
                            "NAT006");
                }
                return localIdx;
            }
            boolean crossIo = driver.target == Target.NATIVE_RISCV64
                    || driver.target == Target.NATIVE_AARCH64;
            if (crossIo && !ExpressionBuiltinInstanceCalls.CROSS_IO_READY.contains(ioCall.function())) {
                if (driver.currentDiagnostics != null) {
                    SourcePosition ioPos = mc.position();
                    driver.currentDiagnostics.error(
                            ioPos != null ? ioPos.file() : "",
                            ioPos != null ? ioPos.line() : 0,
                            ioPos != null ? ioPos.column() : 0, 0,
                            "kof.io: '" + mc.methodName() + "' is not available on the"
                                    + " riscv64/aarch64 native targets yet (NAT006) — the"
                                    + " read/write/dir faces are x86_64-only (exists/isFile/"
                                    + "isDirectory are ported); use --target native or the"
                                    + " JVM/JS/Script drivers",
                            "NAT006");
                }
                return localIdx;
            }
            // R6: JS has no binding for these kof.io faces — the guest module
            // import was undefined and only failed at runtime (SyntaxError).
            // Refuse at compile time (IOJS001), never a silent runtime break.
            if (driver.target == Target.JS && ExpressionBuiltinInstanceCalls.JS_MISSING_IO.contains(ioCall.function())) {
                if (driver.currentDiagnostics != null) {
                    SourcePosition ioPos = mc.position();
                    driver.currentDiagnostics.error(
                            ioPos != null ? ioPos.file() : "",
                            ioPos != null ? ioPos.line() : 0,
                            ioPos != null ? ioPos.column() : 0, 0,
                            "kof.io: '" + mc.methodName() + "' is not available on the"
                                    + " JS target yet (IOJS001) — the JS runtime has no"
                                    + " partial-read/host binding for it; use --target"
                                    + " jvm/native (or the Script driver)",
                            "IOJS001");
                }
                return localIdx;
            }
            // §388-A: parâmetro primitivo-array (writeBytes/appendBytes: Int[])
            // recebido um List era aceito em silêncio e morria no runtime (JVM
            // VerifyError na reflection do Run, Script rc=1 mudo, JS mismatch
            // silencioso) — R6 exige diagnóstico no compile time (família
            // SEM098, mas SEM gate de alvo: nenhum target rodava de verdade, a
            // regra 2 do freeze não protege o que já quebrava).
            List<Type> ioFormals = ioCall.parameterTypes();
            if (driver.currentDiagnostics != null) {
                for (int i = 0; i < mc.arguments().size() && i < ioFormals.size(); i++) {
                    if (!(ioFormals.get(i) instanceof Type.ArrayType)) continue;
                    Type ioActual = ExpressionTyper.inferExprType(driver, mc.arguments().get(i), locals);
                    if (ioActual instanceof Type.ClassType ioCt
                            && ("List".equals(ioCt.name()) || "ArrayList".equals(ioCt.name()))) {
                        SourcePosition ioPos = mc.position();
                        driver.currentDiagnostics.error(
                                ioPos != null ? ioPos.file() : "",
                                ioPos != null ? ioPos.line() : 0,
                                ioPos != null ? ioPos.column() : 0, 0,
                                "cannot pass a List to '" + mc.methodName() + "': the kof.io bytes"
                                        + " faces take an Int[] primitive array (training/language/"
                                        + "io.md contract) — a List is not an array on any target"
                                        + " (VerifyError on the JVM, crash under the interpreter,"
                                        + " silent mismatch in KofJS). Fill a primitive array:"
                                        + " val a = new Int[n] with a[i] = v, then f." + mc.methodName()
                                        + "(a)",
                                "SEM099");
                        return localIdx;
                    }
                }
            }
            // §1273: a TEXT argument (String or Char) arm of writeBytes takes
            // the byte-per-character runtime face; only the x86-64 runtime
            // implements it, so the arm is swapped on that target and the
            // honest NAT006 stays on the cross targets.
            ioCall = IoTextArm.writeBytesFace(driver, mc, ioCall, locals);
            // receiver File/Path/Directory é apagado pra String
            // path em runtime (empilhado acima); os METHOD args
            // alinham com ioCall.parameterTypes() — a conversão
            // formal (int literal → long slot no readRange)
            // evita o frame bug I/J no visitMaxs
            localIdx = driver.emitArgumentsWithFormalTypes(mc.arguments(), ioCall.parameterTypes(),
                    ops, owner, localIdx, locals);
            List<Type> ioParams = new ArrayList<>();
            ioParams.add(BuiltinTypes.STRING);
            ioParams.addAll(ioCall.parameterTypes());
            ops.add(new KofCall(new Type.ClassType("kof.io", "Io", List.of()),
                    ioCall.function(), ioParams, ioCall.returnType(), KofCallKind.FUNCTION));
            return localIdx;
        }
        return localIdx;
    }


}
