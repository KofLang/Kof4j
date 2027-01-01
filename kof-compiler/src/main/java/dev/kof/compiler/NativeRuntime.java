package dev.kof.compiler;
import dev.kof.compiler.runtime.RuntimeArray;
import dev.kof.compiler.runtime.RuntimeBuffer;
import dev.kof.compiler.runtime.RuntimePlatIoAt;
import dev.kof.compiler.runtime.RuntimeProcess;
import dev.kof.compiler.runtime.RuntimeProcessResult;
import dev.kof.compiler.runtime.RuntimeProcessSpawn;
import dev.kof.compiler.runtime.RuntimeShell;
import dev.kof.compiler.runtime.RuntimeSsh;
import dev.kof.compiler.runtime.RuntimeCache;
import dev.kof.compiler.runtime.RuntimeStringCompare;
import dev.kof.compiler.runtime.RuntimeEncoding;
import dev.kof.compiler.runtime.RuntimeValidationBr;
import dev.kof.compiler.runtime.RuntimeValidationFmtBr;
import dev.kof.compiler.runtime.RuntimeValidationNet;
import dev.kof.compiler.runtime.RuntimeValidationCard;
import dev.kof.compiler.runtime.RuntimeRandom;
import dev.kof.compiler.runtime.RuntimeRng;
import dev.kof.compiler.runtime.RuntimeRings;
import dev.kof.compiler.runtime.RuntimeUuid;
import dev.kof.compiler.runtime.RuntimeChannel;
import dev.kof.compiler.runtime.RuntimeConcurrency;
import dev.kof.compiler.runtime.RuntimeConfig1;
import dev.kof.compiler.runtime.RuntimeConfig2;
import dev.kof.compiler.runtime.RuntimeEnum;
import dev.kof.compiler.runtime.RuntimeGc;
import dev.kof.compiler.runtime.RuntimeIo1;
import dev.kof.compiler.runtime.RuntimeIo2;
import dev.kof.compiler.runtime.RuntimeIo3;
import dev.kof.compiler.runtime.RuntimeIoTextBytes;
import dev.kof.compiler.runtime.RuntimeIoMeta;
import dev.kof.compiler.runtime.RuntimeIoRealPath;
import dev.kof.compiler.runtime.RuntimeIoMove;
import dev.kof.compiler.runtime.RuntimeIoCopy;
import dev.kof.compiler.runtime.RuntimeMedia;
import dev.kof.compiler.runtime.RuntimeMediaMp4;
import dev.kof.compiler.runtime.RuntimeMediaWav;
import dev.kof.compiler.runtime.RuntimeJsonArrayDecode1;
import dev.kof.compiler.runtime.RuntimeJsonArrayDecode2;
import dev.kof.compiler.runtime.RuntimeJsonArrayElements;
import dev.kof.compiler.runtime.RuntimeJsonBuilder;
import dev.kof.compiler.runtime.RuntimeJsonDecode;
import dev.kof.compiler.runtime.RuntimeJsonEncode;
import dev.kof.compiler.runtime.RuntimeJsonEncodeString;
import dev.kof.compiler.runtime.RuntimeJsonObjectEncode;
import dev.kof.compiler.runtime.RuntimeJsonUtils;
import dev.kof.compiler.runtime.RuntimeGenericEq;
import dev.kof.compiler.runtime.RuntimeList;
import dev.kof.compiler.runtime.RuntimeListLookups;
import dev.kof.compiler.runtime.RuntimeListQuantifiers;
import dev.kof.compiler.runtime.RuntimeMapLookups;
import dev.kof.compiler.runtime.RuntimeCollectionToString;
import dev.kof.compiler.runtime.RuntimeDtoaSchubfach;
import dev.kof.compiler.runtime.RuntimeLog1;
import dev.kof.compiler.runtime.RuntimeLog2;
import dev.kof.compiler.runtime.RuntimeMap;
import dev.kof.compiler.runtime.RuntimeMemory;
import dev.kof.compiler.runtime.RuntimeMath;
import dev.kof.compiler.runtime.RuntimeMathD;
import dev.kof.compiler.runtime.RuntimeMathTrig;
import dev.kof.compiler.runtime.RuntimeStrings;
import dev.kof.compiler.runtime.RuntimeMisc;
import dev.kof.compiler.runtime.RuntimeMq;
import dev.kof.compiler.nat.NativeNetFront;
import dev.kof.compiler.nat.NativeNetFrontPeer;
import dev.kof.compiler.nat.NativeNetFrontTcp;
import dev.kof.compiler.nat.NativeNetFrontUdp;
import dev.kof.compiler.runtime.RuntimeNet;
import dev.kof.compiler.runtime.RuntimeUri;
import dev.kof.compiler.runtime.RuntimeObservability1;
import dev.kof.compiler.runtime.RuntimeObservability2;
import dev.kof.compiler.runtime.RuntimeObservabilitySpans;
import dev.kof.compiler.runtime.RuntimeObservabilityExport;
import dev.kof.compiler.runtime.RuntimeObservability3;
import dev.kof.compiler.runtime.RuntimeErasureBox;
import dev.kof.compiler.runtime.RuntimeExpr;
import dev.kof.compiler.runtime.RuntimePrint;
import dev.kof.compiler.runtime.RuntimePlat;
import dev.kof.compiler.runtime.RuntimePrintNum;
import dev.kof.compiler.runtime.RuntimeScheduler;
import dev.kof.compiler.runtime.RuntimeSecurity10;
import dev.kof.compiler.runtime.RuntimeSecurity11;
import dev.kof.compiler.runtime.RuntimeSecurity1;
import dev.kof.compiler.runtime.RuntimeSecurity2;
import dev.kof.compiler.runtime.RuntimeSecurity3;
import dev.kof.compiler.runtime.RuntimeSecurity4;
import dev.kof.compiler.runtime.RuntimeSecurity5;
import dev.kof.compiler.runtime.RuntimeSecurity6;
import dev.kof.compiler.runtime.RuntimeSecurity7;
import dev.kof.compiler.runtime.RuntimeSecurity8;
import dev.kof.compiler.runtime.RuntimeSecurity9;
import dev.kof.compiler.runtime.RuntimeSecurityData;
import dev.kof.compiler.runtime.RuntimeSet;
import dev.kof.compiler.runtime.RuntimeStringBase;
import dev.kof.compiler.runtime.RuntimeStringConv;
import dev.kof.compiler.runtime.RuntimeStringEdit;
import dev.kof.compiler.runtime.RuntimeStringOps;
import dev.kof.compiler.runtime.RuntimeStringToCharArray;
import dev.kof.compiler.runtime.RuntimeStringParse;
import dev.kof.compiler.runtime.RuntimeStringParseOrDefault;
import dev.kof.compiler.runtime.RuntimeStringParseFp;
import dev.kof.compiler.runtime.RuntimeStringSearch;
import dev.kof.compiler.runtime.RuntimeTime;
import dev.kof.compiler.runtime.RuntimeTimeIso;
import dev.kof.compiler.runtime.RuntimeTimeInstantIso;
import dev.kof.compiler.runtime.RuntimeTimeMonthIso;
import dev.kof.compiler.runtime.RuntimeUi;
import dev.kof.compiler.runtime.RuntimeValidation;

import java.util.List;

/**
 * Orquestrador do runtime nativo x86-64 (gera o ASM de todo o runtime em
 * string). Cada domínio vive numa classe própria ({@code Runtime*}) — esta
 * classe só ordena as emissões e as constantes de layout compartilhadas.
 */
public final class NativeRuntime {

    private NativeRuntime() {}

    static public String generateRuntimeAssembly() {
        StringBuilder sb = new StringBuilder();
        // #113: o intervalo de raízes do GC conservador (kof_heap_root_start)
        // MOVOU-SE para o caminho de programa (NativeBackend.emit, abertura do
        // .data) — estáticos/strings/tabelas do usuário também são raízes e
        // antes ficavam ABAIXO do início do intervalo (não varridos). Aqui o
        // runtime apenas reabre .data (o sentinel .quad 0 é a primeira palavra
        // varrida da parte-runtime) e volta para .text.
        // IMPORTANTE: voltar pra .text — senão emitPrint grava kof_print em .data
        // e o executável inteiro quebra (visto: SIGSEGV em println "a").
        sb.append("            .section .data\n");
        sb.append("            .quad 0\n");
        sb.append("            .section .text\n");
        RuntimePlat.emitPlatWrite(sb);
        RuntimePlat.emitPlatTime(sb);
        RuntimePlat.emitPlatRandom(sb);
        RuntimePlat.emitPlatThreadId(sb);
        RuntimePlat.emitPlatSync(sb);
        RuntimePlat.emitPlatThreadCreate(sb);
        RuntimePlat.emitPlatIo(sb);
        RuntimePlatIoAt.emit(sb);
        RuntimePlat.emitPlatProc(sb);
        RuntimePlat.emitPlatEnv(sb);
        RuntimePlat.emitPlatNet(sb);
        RuntimePlat.emitPlatTls(sb);
        RuntimePlat.emitPlatStat(sb);
        RuntimePlat.emitPlatHttp(sb);
        RuntimePrint.emitPrint(sb);
        RuntimePrint.emitPrintln(sb);
        RuntimeErasureBox.emitBox(sb);   // §284
        RuntimeGenericEq.emit(sb);       // §553 / D-EQ-UNBOUNDED-T
        RuntimePrintNum.emitPrintInt(sb);
        RuntimePrintNum.emitPrintFloat(sb);
        RuntimePrintNum.emitPrintDouble(sb);
        RuntimeDtoaSchubfach.emitCore(sb);
        RuntimeStringConv.emitIntToString(sb);
        RuntimeStringConv.emitCharToString(sb);
        RuntimeStringConv.emitLongToString(sb);
        RuntimeStringConv.emitBoolToString(sb);
        RuntimeList.emitListFunctions(sb);
        RuntimeListLookups.emit(sb);
        RuntimeListQuantifiers.emit(sb);
        RuntimeCollectionToString.emit(sb);
        RuntimeJsonBuilder.emitJsonBuilder(sb);
        RuntimeJsonEncode.emitJsonEncode(sb);
        RuntimeJsonEncodeString.emitJsonEncodeString(sb);
        RuntimeJsonObjectEncode.emitJsonObjectEncode(sb);
        RuntimeJsonDecode.emitJsonDecode(sb);
        RuntimeJsonArrayDecode1.emit(sb);
        RuntimeJsonArrayDecode2.emit(sb);
        RuntimeJsonArrayElements.emit(sb);
        RuntimeJsonUtils.emitJsonQuote(sb);
        RuntimeJsonUtils.emitJsonFindValue(sb);
        RuntimeJsonUtils.emitJsonRequire(sb);
        RuntimeMemory.emitAlloc(sb);
        // §1274: o handler de stack-overflow é CONDICIONAL ao perfil — o
        // syscall cru do Linux acorda o gate NATIVE005 do macOS; o macOS usa
        // o exit da libSystem (a costura M-2). A chamada fica numa linha
        // ÚNICA e em UMA linha só: o prune dos slices lê ESTE fonte e casa
        // cada emit por linha (uma chamada multi-linha não casava e o slice
        // inteiro era podado; um comentário com forma de chamada tb era
        // casado — NÃO escrever chamadas dentro de comentários aqui).
        RuntimeMemory.emitStackOverflowHandler(sb);
        RuntimeMemory.emitFree(sb);
        RuntimeGc.emitGc(sb);
        RuntimeConcurrency.emitConcurrency(sb);
        RuntimeChannel.emitChannel(sb);
        dev.kof.compiler.runtime.RuntimeLock.emit(sb); // G240
        RuntimeProcess.emit(sb);
        RuntimeProcessResult.emit(sb);
        RuntimeProcessSpawn.emit(sb);
        RuntimeShell.emit(sb);
        RuntimeSsh.emit(sb);
        RuntimeScheduler.emitScheduler(sb);
        RuntimeMq.emitMq(sb);
        RuntimeGc.emitProcessExit(sb);
        RuntimeGc.emitPanic(sb);
        RuntimeGc.emitNullError(sb);
        RuntimeGc.emitBoundsError(sb);
        RuntimeStringBase.emitMemcpy(sb);
        RuntimeStringBase.emitStringFromLiteral(sb);
        dev.kof.compiler.runtime.RuntimeStringUtf8Lenient.emitStringFromUtf8(sb);
        RuntimeStringBase.emitStringLength(sb);
        RuntimeStringBase.emitStringConcat(sb);
        RuntimeStringBase.emitStringEquals(sb);
        RuntimeStringParse.emitStringToInt(sb);
        RuntimeStringParse.emitStringToLong(sb);
        RuntimeStringParse.emitStringToBool(sb);
        RuntimeStringParseFp.emitStringToDouble(sb);
        // S13b (plan-stdlib-expansion): parse com default (briefing §43) —
        // wrappers com handler local no exc_chain; nunca lançam.
        RuntimeStringParseOrDefault.emitAll(sb);
        RuntimeStringBase.emitPrintString(sb);
        RuntimeStringBase.emitPrintlnString(sb);
        RuntimeStringOps.emitStringCharAt(sb);
        // D-FULL-PARITY-050 row 11: String.toCharArray() → Char[] UTF-16.
        RuntimeStringToCharArray.emitStringToCharArray(sb);
        RuntimeStringOps.emitStringSubstring(sb);
        RuntimeStringSearch.emitStringContains(sb);
        RuntimeStringSearch.emitStringStartsWith(sb);
        RuntimeStringSearch.emitStringEndsWith(sb);
        dev.kof.compiler.runtime.RuntimeStringFind.emitStrFind(sb);
        dev.kof.compiler.runtime.RuntimeStringFind.emitStrRFind(sb);
        RuntimeStringSearch.emitStringIndexOf(sb);
        RuntimeStringSearch.emitStringLastIndexOf(sb);
        // §102: variantes com índice inicial (from) respeitado (UTF-16, JDK).
        dev.kof.compiler.runtime.RuntimeStringSearchFrom.emitStringIndexOf2(sb);
        dev.kof.compiler.runtime.RuntimeStringSearchFrom.emitStringLastIndexOf2(sb);
        dev.kof.compiler.runtime.RuntimeStringSearchFrom.emitStringStartsWith2(sb);
        RuntimeStringCompare.emit(sb);
        RuntimeStringOps.emitStringTrim(sb);
        dev.kof.compiler.runtime.RuntimeStringCase.emit(sb);
        RuntimeStringEdit.emitStringReplace(sb);
        RuntimeStringOps.emitStringEqualsIgnoreCase(sb);
        RuntimeStringEdit.emitStringSplit(sb);
        RuntimeStringEdit.emitStringSplitLimit(sb);
        RuntimeStringEdit.emitStringSplitChars(sb);
        RuntimeStringEdit.emitStringSplitStr(sb);
        RuntimeStringEdit.emitStringReplaceEmpty(sb);
        RuntimeArray.emitArrayAlloc(sb);
        RuntimeArray.emitMultiArrayAlloc(sb);
        RuntimeArray.emitArrayLength(sb);
        RuntimeArray.emitArrayGet(sb);
        RuntimeArray.emitArraySet(sb);
        RuntimeMemory.emitMemstats(sb);
        RuntimeTime.emitIoTimeFunctions(sb);
        RuntimeTime.emitKofTimeFunctions(sb);
        RuntimeTimeIso.emitTimeIsoFunctions(sb);
        RuntimeTimeInstantIso.emit(sb);
        RuntimeTimeMonthIso.emitAddMonths(sb);
        RuntimeTimeMonthIso.emitAddYears(sb);
        RuntimeTimeMonthIso.emitStartEndOf(sb);
        RuntimeCache.emitCacheFunctions(sb);
        RuntimeVk.emitVkStubs(sb);
        RuntimeLog1.emit(sb);
        RuntimeLog2.emit(sb);
        RuntimeConfig1.emit(sb);
        RuntimeConfig2.emit(sb);
        RuntimeIo1.emit(sb);
        RuntimeIo2.emit(sb);
        RuntimeIo3.emit(sb);
        RuntimeIoTextBytes.emit(sb);
        RuntimeIoMeta.emit(sb);
        RuntimeIoRealPath.emit(sb);
        RuntimeIoMove.emit(sb);
        RuntimeIoCopy.emit(sb);
        RuntimeMedia.emit(sb);
        RuntimeMediaMp4.emit(sb);
        RuntimeMediaWav.emit(sb);
        RuntimeUi.emitUiColorFunctions(sb);
        RuntimeUi.emitUiWindowFunctions(sb);
        RuntimeNet.emitNetSocket(sb);
        RuntimeNet.emitNetRead(sb);
        RuntimeNet.emitNetWrite(sb);
        NativeNetFront.emitNetHelpers(sb);
        NativeNetFrontUdp.emitNetUdpHelpers(sb);
        NativeNetFront.emitNetListen(sb);
        NativeNetFront.emitNetAccept(sb);
        NativeNetFront.emitNetConnect(sb);
        NativeNetFront.emitNetConnectAddr(sb);
        NativeNetFront.emitNetResolve(sb);
        NativeNetFrontUdp.emitNetBind(sb);
        NativeNetFrontTcp.emitNetSend(sb);
        NativeNetFrontTcp.emitNetReceive(sb);
        NativeNetFrontUdp.emitNetSendTo(sb);
        NativeNetFrontUdp.emitNetReceiveFrom(sb);
        NativeNetFrontPeer.emitNetPeer(sb);
        NativeNetFront.emitNetClose(sb);
        RuntimeMisc.emitInstanceof(sb);
        RuntimeMisc.emitCastCheck(sb);
        RuntimeSecurityData.emit(sb);
        RuntimeSecurity1.emit(sb);
        RuntimeSecurity2.emit(sb);
        RuntimeSecurity3.emit(sb);
        RuntimeSecurity4.emit(sb);
        RuntimeSecurity5.emit(sb);
        RuntimeSecurity6.emit(sb);
        RuntimeSecurity7.emit(sb);
        RuntimeSecurity8.emit(sb);
        RuntimeSecurity9.emit(sb);
        RuntimeSecurity10.emit(sb);
        RuntimeSecurity11.emit(sb);
        RuntimeValidation.emit(sb);
        RuntimeValidationBr.emit(sb);
        RuntimeValidationFmtBr.emit(sb);
        RuntimeValidationNet.emit(sb);
        RuntimeValidationCard.emit(sb);
        RuntimeUri.emit(sb);
        RuntimeMath.emit(sb);
        RuntimeMathD.emit(sb);   // MATH-D #1169: SSE/x86-64 only — the cross
                                 // refuses these seven with MATH001 (KofMath.supportedOn)
        RuntimeMathTrig.emit(sb); // MATH-TRIG (01/01/2027): sin/cos/... libm shims + toRadians/Degrees
        RuntimeStrings.emit(sb);
        RuntimeExpr.emit(sb);      // Kof.expr (D-KOF-EXPR fatia 6): as classes
                                  // de caractere + a leitura de ponto de código
        RuntimeEncoding.emit(sb);
        RuntimeUuid.emit(sb);
        RuntimeRandom.emit(sb);
        RuntimeBuffer.emit(sb);
        RuntimeRng.emit(sb);
        RuntimeObservability1.emit(sb);
        RuntimeObservability2.emit(sb);
        RuntimeObservabilitySpans.emit(sb);
        RuntimeObservabilityExport.emit(sb);
        RuntimeObservability3.emit(sb);
        RuntimeEnum.emit(sb);
        RuntimeMap.emit(sb);
        RuntimeMapLookups.emit(sb);
        RuntimeSet.emit(sb);
        RuntimeRings.emitRings(sb);
        return sb.toString();
    }

    static public void generateMethodTable(StringBuilder sb, String className, List<String> methodNames) {
        sb.append(".balign 8\n");
        sb.append(".globl ").append(className).append("_vtable\n");
        sb.append(".type ").append(className).append("_vtable, @object\n");
        sb.append(className).append("_vtable:\n");
        for (String methodName : methodNames) {
            sb.append("    .quad ").append(methodName).append("\n");
        }
        sb.append("    .quad 0\n");
    }

    static public final int KOF_STRING_TYPE_ID = 1;
    static final int KOF_STRING_HEADER_SIZE = 24;

    static final int KOF_ARRAY_TYPE_ID = 2;
    static final int KOF_ARRAY_HEADER_SIZE = 24;
}