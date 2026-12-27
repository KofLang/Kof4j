package dev.kof.compiler;

import java.util.ArrayList;
import java.util.List;

/**
 * Lowering de BinaryExpr (case do emitExpression).
 */
public final class ExpressionBinaryLowerer {

    private ExpressionBinaryLowerer() {}

    /** Unknown OU Nullable(Unknown): o valor pode ser null (get sem pin). */
    /**
     * Stringifica um operando de concatenação. D-PRINT (#168, manterdora
     * 15/09): um `Char` vira o CARÁTER ("A"), nunca o code point ("65") — a
     * face numérica de §216 face 2 está SUPERSEDED (regra 4). Usa o overload
     * `String.valueOf(char)` (descritor (C)) com o valor int-width já na
     * pilha, sem boxear; nos 4 alvos o dispatch `valueOf(C)` é o mesmo de
     * `String.valueOf(c)` (§27). Os demais primitivos mantêm o box.
     */
    static void emitOperandToString(CompilerDriver driver, List<KofOperation> ops, Type type) {
        if (ProcessResultPrintGuard.refuseWholeResult(driver, type, "", 0, 0)) return;
        Type check = type instanceof Type.NullableType nt ? nt.inner() : type;
        boolean isChar = check instanceof Type.PrimitiveType p
                && "char".equals(Type.canonicalPrimitiveName(p.name()));
        if (isChar) {
            PrimitiveStringLowering.emitChar(driver, ops, type);
            return;
        }
        // D-NULL-INTENT (#278): `TypeMetrics.isPrimitiveType` desembrulha
        // Nullable — casava tanto o primitivo CRU (precisa de boxPrimitive
        // antes do valueOf) quanto um `Int?`/`Bool?` GENUÍNO (Commit B: já
        // chega boxed/aconst_null da chamada/local/map). Reboxar este
        // segundo caso chama Integer.valueOf(int) sobre uma REFERÊNCIA
        // (VerifyError JVM; NPE silenciosa no interpretador — achado em
        // `"a" + ni()` com `Int? ni() { return null }`). Native mantém o
        boolean stringified = !Type.isString(type) && (type instanceof Type.PrimitiveType pt3 && !Type.isVoid(pt3));
        // §519/#632 (JVM): handle BARE de kof.ui/midia e int-apagado (UIW050) —
        // mesma caixa do primitivo cru: boxa p/ Integer ANTES do valueOf(Object),
        // senao o verifier pega int cru em slot de referencia (`println(cor)`).
        // Nullable(handle) (get de chave ausente) chega FISICAMENTE boxed — nao
        // reboxa (mesma armadilha documentada do `Int?` acima).
        if (!stringified && driver.target == Target.JVM && !Type.isString(type)
                && type instanceof Type.ClassType && (KofUi.isUiType(type) || KofMedia.isHandleType(type))) {
            stringified = true;
        }
        if (driver.target == Target.JS
                && TypeMetrics.isFloatingPoint(
                        type instanceof Type.NullableType ntp ? ntp.inner() : type)) {
            // §264 (JS): Double/Float crus (Number no JS) — valueOf recebe o
            // tipo REAL p/ o emissor formatar no contrato do JDK; sem box.
            ops.add(new KofCall(BuiltinTypes.STRING, "valueOf",
                    List.of(type), BuiltinTypes.STRING, KofCallKind.STATIC));
            return;
        }
        // #773: no native, um primitivo CRU vai direto ao dispatch
        // `String.valueOf(<primitivo>)` — NÃO passa pelo box de erasure do
        // §284. O box `kof_box_int` é uma alocação MAGIC de 24B que, quando
        // consumida por `String.valueOf`, era imediatamente desfeita por
        // `kof_box_to_string`; o ramo #772 de `wrapperValueOfBoxFn` fazia
        // esse box vencer o açúcar de stringificação e o resultado (o box)
        // vazava para consumidores de Object (bind de DB, heap do cross),
        // regredindo 5 faces (#773). JVM/JS/Script mantêm o box (o JVM
        // precisa do Object para `String.valueOf(Object)`).
        // WASI (15.3): o backend nao tem caixa generica para `String.valueOf(Object)`
        // — ele stringifica pelo TIPO REAL (kof.intToStr/strBool/strChar). Boxar
        // aqui fazia o concat "x" + n nao casar nenhum ramo e recusar WASM002.
        // Mesma decisao ja' tomada no Native (#773): primitivo CRU, sem box.
        boolean nativeRawPrimitive = (driver.target.isNative()
                || driver.target == Target.WASI) && stringified;
        if (stringified && !nativeRawPrimitive) TypeEmitter.boxPrimitive(ops, type);
        // #1123: on JS a typed List<Double>/Set<Float> must reach the emitter
        // with its REAL type so the element kind travels to kofFormatTyped (a
        // JS number has no Int/Double distinction). Everything else keeps the
        // erased Unknown the JVM contract needs.
        Type valueOfArg = (driver.target.isNative() || driver.target == Target.WASI)
                && (nativeRawPrimitive || (!stringified && !Type.isString(type)
                        && !(type instanceof Type.PrimitiveType)))
                ? type : Type.UnknownType.UNKNOWN;
        if (driver.target == Target.JS && !Type.isString(type)
                && type instanceof Type.ClassType ct
                && ("List".equals(ct.name()) || "Set".equals(ct.name()))) {
            valueOfArg = type;
        }
        ops.add(new KofCall(BuiltinTypes.STRING, "valueOf",
                List.of(valueOfArg),
                BuiltinTypes.STRING, KofCallKind.STATIC));
    }

    static int lower(CompilerDriver driver, BinaryExpr bin, List<KofOperation> ops,
                        String owner, int localIdx, List<IRLocalVariable> locals) {
        // D-TROOL (19/09): Kleene antes de qualquer caminho de `&&`/`||` — com
        // um `Troolean` num dos lados o resultado e tres-estado (caixa do
        // §295/§306) nos 4 alvos, incluindo o JS (a exclusao de alvo aqui nao
        // se aplica ao desugar; ela protege o IF_ICMP cru do caminho antigo).
        if ("&&".equals(bin.operator()) || "||".equals(bin.operator())) {
            int kl = CompilerTroolean.lowerTrooleanAndOr(driver, bin, ops, owner, localIdx, locals);
            if (kl >= 0) return kl;
        }
        // Elvis operator `a ?: b` — se `a` pode ser null: avalia `a`, se != null
        // retorna `a`, senao avalia e retorna `b`. Para tipos nao-nullable e`
        // `a` (curto-circuito, a direita nao e avaliada).
        if ("?:".equals(bin.operator())) {
            return lowerElvis(driver, bin, ops, owner, localIdx, locals);
        }
        if ("instanceof".equals(bin.operator()) || "as".equals(bin.operator())) {
            return ExpressionBinaryInstanceOfLowerer.lower(driver, bin, ops, owner, localIdx, locals);
        }
// Short-circuit evaluation for || and &&:
// a || b → eval a; if true, jump to true_label; eval b; result = b
// a && b → eval a; if false, jump to false_label; eval b; result = b
        if (("||".equals(bin.operator()) || "&&".equals(bin.operator()))
                && driver.target != Target.JS) {
            LabelId trueLabel = LabelId.create();
            LabelId falseLabel = LabelId.create();
            LabelId endLabel = LabelId.create();
            // §306(a): `b || x` / `b && x` com `b: Bool?` — a truthiness passa
            // pelo rewrite do emitTruthinessJump (`b == true`, caminho de VALOR
            // null-safe); o IF_ICMPNE cru sobre o slot boxed (JVM) dava
            // VerifyError. #462: o RHS avaliado usa o MESMO rewrite — um RHS
            // `Bool?` chegava ao join como referência enquanto o outro arco
            // deixava int (VerifyError; `true && fb()`).
            ExpressionNode leftC = CompilerTroolean.nullableBoolTruthinessRewrite(
                    driver, bin.left(), locals);
            ExpressionNode rightC = CompilerTroolean.nullableBoolTruthinessRewrite(
                    driver, bin.right(), locals);
            // Fase E (24/10, #776): os literais sinteticos da cadeia logica
            // levam o TIPO da expressao — um `b1 && b2` de BOOLs no WASI
            // empilha i32 e o zero/um INT (i64) rompia a largura (MODULO
            // INVALIDO; os valores do join tambem tinham de casar).
            Type logicType = ExpressionTyper.inferExprType(driver, bin, locals);
            Type zeroLit = logicType instanceof Type.PrimitiveType lpt
                    && "bool".equalsIgnoreCase(lpt.name()) ? Type.PrimitiveType.BOOL : Type.PrimitiveType.INT;
            localIdx = ExpressionLowerer.emitExpression(driver, leftC, ops, owner, localIdx, locals);
            ops.add(new KofLoadLiteral(zeroLit, 0));
            if ("||".equals(bin.operator())) {
                ops.add(new KofConditionalJump(KofComparison.NE, trueLabel, falseLabel));
            } else {
                ops.add(new KofConditionalJump(KofComparison.NE, falseLabel, trueLabel));
            }
            // Fase E (26/10, #776): o JOIN da cadeia logica vai para um
            // TEMPORARIO — o valor do arco nao pode atravessar a fronteira de
            // bloco (a maquina de estados do WASI nao transporta a pilha entre
            // estados; o modulo saia INVALIDO no `b1 && b2`). Mesma maquina do
            // caminho troolean (temporario unico, IR com store nos arcos).
            boolean chainTemp = logicType instanceof Type.PrimitiveType ctp
                    && "bool".equalsIgnoreCase(ctp.name());
            int tmpIdx = -1;
            if (chainTemp) {
                tmpIdx = Math.max(localIdx, CompilerTroolean.nextFreeLocalIndex(locals));
                locals.add(new IRLocalVariable(tmpIdx, "$klogic" + tmpIdx, logicType));
                localIdx = tmpIdx + 1;
            }
    ops.add(new KofLabel(falseLabel));
    localIdx = ExpressionLowerer.emitExpression(driver, rightC, ops, owner, localIdx, locals);
    if (chainTemp) ops.add(new KofStoreLocal(logicType, tmpIdx));
    ops.add(new KofJump(endLabel));
    ops.add(new KofLabel(trueLabel));
    if ("||".equals(bin.operator())) {
        ops.add(new KofLoadLiteral(zeroLit, 1));
    } else {
        ops.add(new KofLoadLiteral(zeroLit, 0));
    }
    if (chainTemp) ops.add(new KofStoreLocal(logicType, tmpIdx));
    ops.add(new KofLabel(endLabel));
    if (chainTemp) ops.add(new KofLoadLocal(logicType, tmpIdx));
    return localIdx;
}
// Left-associative chains (huge string concatenations in
// generated UIs, editors) are emitted iteratively instead of
// recursing: deep chains would overflow the compiler stack.
// `as`/`instanceof` NÃO são associativos à esquerda — parar o
// flattening neles (bug 13: `(x as Int) + 1` crashava porque o
// `as` caía no default ADD do loop).
java.util.List<BinaryExpr> chain = new ArrayList<>();
ExpressionNode cursor = bin;
while (cursor instanceof BinaryExpr be
        && !"as".equals(be.operator())
        && !"instanceof".equals(be.operator())
        // D-TROOL: `&&`/`||` NAO achatam como filho-esquerdo — re-despachados
        // via emitExpression caem no gancho Kleene (ou no #487 p/ Bool puro);
        // no loop viravam KofBinaryOp.AND = iand sobre a caixa Boolean
        // (VerifyError medido 19/09 em `if (a && b)` com Troolean). No TOPO
        // (chain vazio) o flatten segue valendo: la o gancho/#487 ja
        // interceptaram, e parar deixaria cursor==bin -> recursao infinita.
        && (chain.isEmpty() || (!"&&".equals(be.operator()) && !"||".equals(be.operator())))) {
    chain.add(be);
    cursor = be.left();
}
localIdx = ExpressionLowerer.emitExpression(driver, cursor, ops, owner, localIdx, locals);
Type accType = ExpressionTyper.inferExprType(driver, cursor, locals);
for (int ci = chain.size() - 1; ci >= 0; ci--) {
    BinaryExpr be = chain.get(ci);
    Type rightType = ExpressionTyper.inferExprType(driver, be.right(), locals);
    boolean isArithmetic = switch (be.operator()) {
        case "+", "-", "*", "/", "%" -> true;
        default -> false;
    };
    // D-NULL-INTENT: bare primitivo NÃO-nullable dos dois lados — um
    // Nullable(primitivo) GENUÍNO (accType/rightType instanceof
    // NullableType) tem de cair no caminho null-safe mais abaixo
    // (RecordEqualityLowerer/`.equals()`, I6), nunca num if_icmp* cru
    // sobre a referência boxed (VerifyError) — TypeMetrics.isNumeric
    // desempacota Nullable, então não serve de guarda aqui sozinho.
    // Native é EXCEÇÃO (fase 2 da fila D-NULL-INTENT, DECISIONS.md — não
    // tocado): a representação de Nullable(primitivo) lá continua CRUA
    // (não boxed), então o desempacote antigo (TypeMetrics.isNumeric) é
    // seguro e necessário — `.equals()`/`java_lang_Integer_equals` não
    // existe no runtime nativo (achado na CI real, linker `undefined
    // reference`, ausente no Windows local sem `as`/`ld`).
    // D-NULL-INTENT: relacionais (<,<=,>,>=) sobre Nullable(primitivo) NÃO
    // têm caminho `.equals()` (Comparable não faz parte do I6) — precisam
    // desempacotar e comparar por VALOR primitivo cru, então SÃO elegíveis
    // aqui mesmo com um lado Nullable (o bloco abaixo já desempacota
    // accType/rightType antes do DCMPG/etc. — achado ao medir
    // ConformanceMatrixTest.conformanceCoreArithmetic, `d > 1.0` com `d`
    // vindo de Map.get: sem isto, caía no isRefOperand → if_acmp* contra um
    // double CRU não-boxado do lado direito → VerifyError). `==`/`!=`
    // continuam EXCLUÍDOS daqui mesmo com Nullable — ficam com o caminho
    // `.equals()` do I6 abaixo (nunca identidade de wrapper).
    boolean isRelationalOp = switch (be.operator()) {
        case "<", "<=", ">", ">=" -> true;
        default -> false;
    };
    boolean isNumericComparison = TypeMetrics.isComparisonOp(be.operator())
            && ((accType instanceof Type.PrimitiveType && TypeMetrics.isNumeric(accType)
                    && rightType instanceof Type.PrimitiveType && TypeMetrics.isNumeric(rightType))
                // §284-map (18/09): a familia de slot boxed SÓ vale p/ os
                // relacionais aqui — `==`/`!=` com Nullable(primitivo) ficam
                // o caminho I6 (RecordEqualityLowerer + kof_box_equals), que
                // e null-seguro (null==null -> true; sem isto o soft-unbox
                // do `nulleq` arrombava em vez de dar true/false).
                || (driver.target.isNative() && isRelationalOp
                    && TypeMetrics.isNumeric(accType) && TypeMetrics.isNumeric(rightType))
                || (isRelationalOp && ExpressionBinaryPredicates.isNullablePrimOrBarePrim(accType) && ExpressionBinaryPredicates.isNullablePrimOrBarePrim(rightType)
                    && TypeMetrics.isNumeric(accType) && TypeMetrics.isNumeric(rightType)));
    if ((isArithmetic || isNumericComparison)
            && TypeMetrics.isNumeric(accType) && TypeMetrics.isNumeric(rightType)) {
        // D-NULL-INTENT: aritmética exige o valor PRESENTE — um
        // Nullable(primitivo) GENUÍNO chega FISICAMENTE boxed agora
        // (return/local/Map do #278); sem desempacotar, IADD/etc. sobre a
        // referência é VerifyError (achado ao medir
        // KofInterpreterParityTest.printNullablePrimitiveNull, caso
        // `ni() + 1`). `null + 1` continua indefinido (NPE em runtime,
        // como Java) — narrowing explícito é responsabilidade do programa.
        if (accType instanceof Type.NullableType accNt) {
            // §284-map (18/09): SOFT no native — a caixa do slot abre, o cru
            // de variável/função passa cru, null dá o mesmo CCE honesto do
            // estrito. Era o SIGSEGV `nulleq`: unbox ESTRITO cego sobre o
            // null de get ausente.
            CompilerEmissionHelpers.emitErasureUnboxSoft(driver, ops, accNt.inner());
            accType = accNt.inner();
        }
        // OBS-009: divisão (ou resto) por zero constante é
        // detectada em compile-time — o compilador conhece a
        // intenção; o usuário não vê o ArithmeticException do
        // JVM.
        boolean integerArithmetic = Type.isInteger(accType) && Type.isInteger(rightType);
        if (integerArithmetic && ("/".equals(be.operator()) || "%".equals(be.operator()))
                && be.right() instanceof LiteralExpr lit
                && driver.isZeroLiteral(lit)) {
            if (driver.currentDiagnostics != null) {
                driver.currentDiagnostics.error(be.position() != null ? be.position().file() : "",
                        be.position() != null ? be.position().line() : 0,
                        be.position() != null ? be.position().column() : 0,
                        0,
                        "division by zero: constant " + be.operator()
                                + " by zero is not allowed",
                        "ARITH001");
            }
            return localIdx;
        }
        Type commonType = TypeMetrics.commonNumericType(accType, rightType);
        if (!driver.fpSupportedOnNative(commonType, be.position())) {
            return localIdx;
        }
        driver.emitWideningIfNeeded(ops, accType, commonType);
        localIdx = ExpressionLowerer.emitExpression(driver, be.right(), ops, owner, localIdx, locals);
        if (rightType instanceof Type.NullableType rightNt) {
            // §284-map: mesmo soft do lado esquerdo.
            CompilerEmissionHelpers.emitErasureUnboxSoft(driver, ops, rightNt.inner());
            rightType = rightNt.inner();
        }
        driver.emitWideningIfNeeded(ops, rightType, commonType);
        ops.add(new KofBinary(TypeMetrics.mapArithmeticOp(be.operator()), commonType));
        // §601: um relacional (`<`/`<=`/`>`/`>=`) sobre numéricos produz um
        // `Bool`, mas o tipo do OPERANDO (commonType) é o numérico — deixar
        // `accType` numérico aqui fazia um `&&`/`||` encadeado ver um operando
        // não-Bool e baixar para bitwise `&`/`|` no JS (sem short-circuit;
        // `i < end && b[i] != …` lia fora dos limites). Aritmética mantém o
        // tipo comum.
        accType = TypeMetrics.isComparisonOp(be.operator())
                ? Type.PrimitiveType.BOOL
                : commonType;
    } else if (ExpressionBinaryPredicates.isBitwiseOp(be.operator())
            && TypeMetrics.isInteger(accType) && TypeMetrics.isInteger(rightType)) {
        // §167: bitwise `& | ^` com Int e Long misturados. A promoção binária
        // do JVM eleva AMBOS ao tipo comum (long se qualquer lado for long);
        // sem o widening, `long & int` virava `land` sobre um int (VerifyError)
        // e `int & long` truncava o long p/ 32 bits no Native/Script (resultado
        // errado). `operandType` = tipo comum p/ os 4 targets.
        Type commonInt = TypeMetrics.commonNumericType(accType, rightType);
        if (!TypeMetrics.isInteger(commonInt)) commonInt = Type.PrimitiveType.INT;
        driver.emitWideningIfNeeded(ops, accType, commonInt);
        localIdx = ExpressionLowerer.emitExpression(driver, be.right(), ops, owner, localIdx, locals);
        driver.emitWideningIfNeeded(ops, rightType, commonInt);
        KofBinaryOp bitOp = switch (be.operator()) {
            case "&" -> KofBinaryOp.AND;
            case "|" -> KofBinaryOp.OR;
            default -> KofBinaryOp.XOR;
        };
        ops.add(new KofBinary(bitOp, commonInt));
        accType = commonInt;
    } else if (ExpressionBinaryPredicates.isShiftOp(be.operator())
            && TypeMetrics.isInteger(accType) && TypeMetrics.isInteger(rightType)) {
        // §167: shift `<< >> >>>`. O tipo do resultado é o tipo PROMOVIDO do
        // operando ESQUERDO (JLS 15.19), não o tipo comum: `int << long` tem
        // tipo int. O deslocamento é sempre int no JVM (`lshl`/`ishl` tomam
        // (long,int)/(int,int)) — um RHS long precisa de L2I, senão VerifyError.
        Type resultType = "long".equals(TypeMetrics.primitiveName(accType)) ? Type.PrimitiveType.LONG : Type.PrimitiveType.INT;
        driver.emitWideningIfNeeded(ops, accType, resultType);
        localIdx = ExpressionLowerer.emitExpression(driver, be.right(), ops, owner, localIdx, locals);
        driver.emitPrimNarrow(ops, rightType, Type.PrimitiveType.INT);
        KofBinaryOp shiftOp = switch (be.operator()) {
            case "<<" -> KofBinaryOp.SHL;
            case ">>" -> KofBinaryOp.SHR;
            default -> KofBinaryOp.USHR;
        };
        ops.add(new KofBinary(shiftOp, resultType));
        accType = resultType;
    } else if ("+".equals(be.operator())
            && (Type.isString(accType) || Type.isString(rightType)
                    // §244/#267: operandos NÃO numéricos e NÃO String (genéricos
                    // apagados p/ `Object`, Unknown, referências): o contrato
                    // Kof `String + anything → String` manda stringificar os
                    // dois lados e concatenar. Sem este ramo o `else` final
                    // emitia `ADD` sobre referências → `iadd` → VerifyError.
                    || (!TypeMetrics.isNumeric(accType) && !TypeMetrics.isNumeric(rightType)))) {
        // concatenação com float/double no Native formataria
        // os bits como inteiro — diagnóstico em vez de lixo.
        // SÓ pula quando o driver.target não suporta FP (agora os 3
        // suportam — FLT001 fechado; o return incondicional
        // descartava o operando: "a=" + 1.5 virava só "a=").
        if (((Type.isString(accType) && TypeMetrics.isFloatingPoint(rightType))
                || (Type.isString(rightType) && TypeMetrics.isFloatingPoint(accType)))
                && !driver.fpSupportedOnNative(TypeMetrics.isFloatingPoint(rightType) ? rightType : accType,
                        be.position())) {
            return localIdx;
        }
        // §125-ext (B2, 12/09): o guard do box usa isPrimitiveType (que
        // DESEMPACOTA Nullable) mas o ternário do arg do valueOf usava
        // `instanceof PrimitiveType` (que NÃO desempacota) → p/
        // `Nullable(Int)` (ex.: `"a" + ni()` c/ Int? ni()) o boxPrimitive já
        // STRINGUIFICOU o valor (kof_int_to_string) e o valueOf externo
        // stringuificava DE NOVO o ponteiro da String = lixo. Mesmo guard
        // nos dois lados: se o box já rodou, o valueOf externo é no-op
        // (UNKNOWN).
        emitOperandToString(driver, ops, accType);
        localIdx = ExpressionLowerer.emitExpression(driver, be.right(), ops, owner, localIdx, locals);
        emitOperandToString(driver, ops, rightType);
        ops.add(new KofCall(BuiltinTypes.STRING, "kof_string_concat",
                List.of(BuiltinTypes.STRING, BuiltinTypes.STRING),
                BuiltinTypes.STRING, KofCallKind.FUNCTION));
        accType = BuiltinTypes.STRING;
    } else if (("==".equals(be.operator()) || "!=".equals(be.operator()))
            && ((be.right() instanceof LiteralExpr rl
                    && rl.kind() == ConcreteLiteralKind.NULL
                    && ((accType instanceof Type.PrimitiveType apt && !Type.isVoid(apt))
                        // §519/#632: handle BARE de kof.ui/midia (View/Color/...)
                        // e int-apagado (UIW050) — nunca null em alvo nenhum; o
                        // mesmo fold do primitivo cru (`==null`→false, `!=null`→
                        // true). Nullable(handle) (ex.: get de chave ausente) NAO
                        // entra aqui — e referencia de verdade (caminho abaixo).
                        || (accType instanceof Type.ClassType && (KofUi.isUiType(accType) || KofMedia.isHandleType(accType)))))
                || (be.left() instanceof LiteralExpr ll
                    && ll.kind() == ConcreteLiteralKind.NULL
                    && ((rightType instanceof Type.PrimitiveType rpt && !Type.isVoid(rpt))
                        || (rightType instanceof Type.ClassType && (KofUi.isUiType(rightType) || KofMedia.isHandleType(rightType))))))) {
        // D-NULL-INTENT: só dispara p/ primitivo NÃO-nullable de verdade
        // (`accType`/`rightType` bare PrimitiveType, sem desempacotar
        // NullableType) — um Nullable(primitivo) GENUÍNO cai no ramo
        // abaixo (referência se_acmp*, `NullablePrimitiveContractE2ETest`).
        // Antes usava TypeMetrics.isPrimitiveType (que desempacota Nullable)
        // e fold `Int? f() { return null }; f() == null` virava `false`
        // sempre — supersede §125 opção A (DECISIONS.md 15/09).
        // primitivo nunca é null: == → false, != → true
        // (o lado não-nulo já está na pilha — descarta; 2 slots = POP2,
        //  SG-020/bug 79 — POP de Double/Long deixa o 2º slot e o
        //  verificador rejeita: VerifyError mascarado de "JavaFX")
        Type popT = be.right() instanceof LiteralExpr rl2
                && rl2.kind() == ConcreteLiteralKind.NULL ? accType : rightType;
        ops.add(TypeMetrics.isDoubleWidth(popT) ? new KofPop2() : new KofPop());
        boolean eq = "==".equals(be.operator());
        ops.add(new KofLoadLiteral(Type.PrimitiveType.BOOL, eq ? 0 : 1));
        accType = Type.PrimitiveType.BOOL;
    } else if (("==".equals(be.operator()) || "!=".equals(be.operator()))
            && !driver.isNullLiteral(be.left()) && !driver.isNullLiteral(be.right())
            && (ExpressionBinaryPredicates.isRecordLike(accType, driver) || ExpressionBinaryPredicates.isRecordLike(rightType, driver)
                // D-SECRETS face 1: `Secret == Secret` é conteúdo constant-time
                // (KofRuntime$Secret.equals) — mesmo caminho null-safe do record.
                || KofSecurity.isSecretType(accType) || KofSecurity.isSecretType(rightType)
                || (!driver.target.isNative()
                    && (ExpressionBinaryPredicates.isNullablePrimLike(accType) || ExpressionBinaryPredicates.isNullablePrimLike(rightType))
                    && ExpressionBinaryPredicates.isNullablePrimOrBarePrim(accType) && ExpressionBinaryPredicates.isNullablePrimOrBarePrim(rightType))
                // §519/#632 (JVM): Nullable(handle) de slot boxed (get de map,
                // campo) cai no MESMO caminho `.equals` null-safe do
                // Nullable(primitivo) — a caixa fisica e Integer (UIW050);
                // sem isto, `m.get(k) == m.get(k)` descia p/ if_icmpeq sobre
                // referencias boxed (VerifyError medido).
                || (driver.target == Target.JVM
                    && (ExpressionBinaryPredicates.isNullableHandleLike(accType) || ExpressionBinaryPredicates.isNullableHandleLike(rightType))
                    && ExpressionBinaryPredicates.isNullablePrimOrBarePrimOrHandle(accType) && ExpressionBinaryPredicates.isNullablePrimOrBarePrimOrHandle(rightType))
                // §284-map: fase 2 D-NULL-INTENT no native SÓ para a familia
                // com caixa fisica de slot (int/char/short/byte/long): o
                // RecordEqualityLowerer guarda os dois lados e chama
                // `.equals` — o backend roteia p/ kof_box_equals (magic).
                // Double/Bool/Float crus ficam no caminho de sempre (identidade
                // == igualdade de numero), senão o .equals deles quebraria o
                // que hoje funciona.
                || (driver.target.isNative()
                    && (ExpressionBinaryPredicates.isBoxedPrimConsumer(accType) || ExpressionBinaryPredicates.isBoxedPrimConsumer(rightType))
                    && ExpressionBinaryPredicates.isNullablePrimOrBarePrim(accType) && ExpressionBinaryPredicates.isNullablePrimOrBarePrim(rightType)))) {
        // §262 / bug 11: `record == record` é igualdade de CONTEÚDO, null-safe
        // (Objects.equals). Desugaring em RecordEqualityLowerer (JS = chamada
        // p/ helper kofRecordEq; JVM/Script/Native = ternária com jumps). O
        // `record == null` literal NAO cai aqui — é comparação de referência
        // (ramo abaixo). Aqui só se aplica o `!=` UMA vez, p/ todos os targets.
        // D-NULL-INTENT (I6): Nullable(primitivo) GENUÍNO — dos dois lados
        // (ex. `a() == b()`) OU misto com primitivo CRU (ex. `m.get("a") ==
        // 1`, o lado cru nunca é null) — entram no MESMO caminho:
        // `.equals()` do wrapper (Integer/Long/...) já faz igualdade por
        // VALOR null-safe, driver exato de I6. O lado bare precisa chegar
        // BOXED no RecordEqualityLowerer (ele guarda os DOIS em temporários
        // Object): a esquerda já emitida boxa AQUI (antes do dispatch); a
        // direita boxa dentro do lowerer, logo após ser emitida.
        // EXCETO Native (fase 2 da fila D-NULL-INTENT, DECISIONS.md — não
        // tocado): `.equals()` de wrapper JDK não existe no runtime nativo
        // (`java_lang_Integer_equals`/`java_lang_Boolean_equals` —
        // `undefined reference` no linker, achado na CI real; ausente no
        // Windows local sem `as`/`ld`). Record continua passando por aqui
        // no Native (equals de classe usuário, já suportado antes do #278).
        if ((accType instanceof Type.PrimitiveType apt4 && !Type.isVoid(apt4))
                || ExpressionBinaryPredicates.isBareHandleErasedToInt(accType)) {
            // §284-map: no native o box do lado cru entra no par Object do
            // RecordEqualityLowerer via kof_box_* (TypeEmitter e bytecode
            // JVM-only).
            if (driver.target.isNative()) {
                CompilerEmissionHelpers.emitErasureBox(driver, ops, accType);
            } else {
                TypeEmitter.boxPrimitive(ops, accType);
            }
        }
        localIdx = RecordEqualityLowerer.emit(driver, be, ops, owner, localIdx, locals,
                accType, rightType);
        if ("!=".equals(be.operator())) {
            ops.add(new KofLoadLiteral(Type.PrimitiveType.INT, 0));
            ops.add(new KofBinary(KofBinaryOp.EQ, Type.PrimitiveType.INT));
        }
        accType = Type.PrimitiveType.BOOL;
    } else if (("==".equals(be.operator()) || "!=".equals(be.operator()))
            && (Type.isString(accType) || Type.isString(rightType))
            && (TypeMetrics.isPrimitiveType(accType) || TypeMetrics.isPrimitiveType(rightType))) {
        // #338 (dossiê .15): primitivo vs String caiu no ramo do
        // kof_string_equals com um int UNBOXADO na pilha → VerifyError no JVM
        // (mascarado de JavaFX), SIGSEGV latente no Native; JS já dava `false`.
        // O contrato é um só e já existe no repo: igualdade de conteúdo entre
        // tipos diferentes é `false` em TODO target (mesma face do fold
        // String.equals(não-String) em ExpressionInstanceCallLowerer e da
        // "paridade absoluta" documentada lá). Dobrar: POP dos dois lados
        // (POP2 p/ wide — SG-020/bug 79) + BOOL constante.
        if (TypeMetrics.isPrimitiveType(accType)) {
            localIdx = ExpressionLowerer.emitExpression(driver, be.right(), ops, owner, localIdx, locals);
            ops.add(new KofPop());                                                             // String (topo)
            ops.add(TypeMetrics.isDoubleWidth(accType) ? new KofPop2() : new KofPop());        // primitivo
        } else {
            localIdx = ExpressionLowerer.emitExpression(driver, be.right(), ops, owner, localIdx, locals);
            ops.add(TypeMetrics.isDoubleWidth(rightType) ? new KofPop2() : new KofPop());      // primitivo (topo)
            ops.add(new KofPop());                                                             // String
        }
        boolean ne = "!=".equals(be.operator());
        ops.add(new KofLoadLiteral(Type.PrimitiveType.BOOL, ne ? 1 : 0));
        accType = Type.PrimitiveType.BOOL;
    } else if (("==".equals(be.operator()) || "!=".equals(be.operator()))
            && (isStringLike(accType) || isStringLike(rightType))) {
        System.err.println("DBG1276 str-branch acc=" + accType + " right=" + rightType);
        localIdx = ExpressionLowerer.emitExpression(driver, be.right(), ops, owner, localIdx, locals);
        ops.add(new KofCall(BuiltinTypes.STRING, "kof_string_equals",
                List.of(BuiltinTypes.STRING, BuiltinTypes.STRING),
                Type.PrimitiveType.BOOL, KofCallKind.FUNCTION));
        if ("!=".equals(be.operator())) {
            ops.add(new KofLoadLiteral(Type.PrimitiveType.INT, 0));
            ops.add(new KofBinary(KofBinaryOp.EQ, Type.PrimitiveType.INT));
        }
        accType = Type.PrimitiveType.BOOL;
    } else if (("==".equals(be.operator()) || "!=".equals(be.operator()))
            && !driver.isNullLiteral(be.left()) && !driver.isNullLiteral(be.right())
            && (ExpressionBinaryPredicates.isUnboundedTypeVar(accType)
                || ExpressionBinaryPredicates.isUnboundedTypeVar(rightType))) {
        // §553 / D-EQ-UNBOUNDED-T: igualdade de CONTEÚDO p/ type var sem bound
        // (o lado esquerdo já está na pilha). Corpo em ExpressionGenericEquality.
        localIdx = ExpressionGenericEquality.emit(driver, be, ops, owner, localIdx, locals);
        accType = Type.PrimitiveType.BOOL;
    } else {
        // #779 (hardening, 10/10): o fallback do lowering escolhia o operador
        // pelo tipo do lado ESQUERDO apenas. Quando o esquerdo chegava como
        // `Object`/`Unknown`/type-var e o direito era DOUBLE/FLOAT, o bytecode
        // caía em `if_icmp*` sobre slots de 2 palavras ou em `if_acmp*` sobre
        // referência vs primitivo. Recusar antes de emitir; `Unknown`/erasure vs
        // INT continua liberado (comparações físicas de listas/mapas apagados).
        if (ExpressionBinaryPredicates.isRelationalOp(be.operator())
                && ExpressionBinaryPredicates.isUnorderedAgainstFloating(accType, rightType)) {
            CompilerComparisons.reportUnorderedFloatingComparison(driver, be, accType, rightType);
            return localIdx;
        }
        // Unknown/Nullable(Unknown) vs primitivo (get de mapOf() sem pin
        // vs int): o lado nullable só pode ser null (miss) → referência
        // com o primitivo boxado (SG-008/bug 87; espelha Objects.equals).
        // O box do lado primitivo acontece ANTES do emit do lado oposto
        // (boxa o valor no topo da pilha, na ordem certa).
        // D-NULL-INTENT: só boxa se accType é primitivo CRU (bare
        // PrimitiveType) — um accType já Nullable(primitivo) chega
        // FISICAMENTE boxed (via return/local fix do #278); usar
        // TypeMetrics.isPrimitiveType (que desempacota Nullable) boxava de
        // novo um valor já-Integer → Integer.valueOf(I) com Integer na
        // pilha (VerifyError).
        boolean boxLeftNow = ("==".equals(be.operator()) || "!=".equals(be.operator()))
                && ExpressionBinaryPredicates.isMaybeNullType(rightType) && accType instanceof Type.PrimitiveType apt2 && !Type.isVoid(apt2);
        if (boxLeftNow) TypeEmitter.boxPrimitive(ops, accType);
        localIdx = ExpressionLowerer.emitExpression(driver, be.right(), ops, owner, localIdx, locals);
        Type operandType = accType;
        if (("==".equals(be.operator()) || "!=".equals(be.operator()))
                && (driver.isNullLiteral(be.left()) || driver.isNullLiteral(be.right()))) {
            Type other = driver.isNullLiteral(be.left()) ? rightType : accType;
            operandType = (other instanceof Type.ClassType || other instanceof Type.ArrayType
                    || other instanceof Type.TypeVariable || other instanceof Type.NullableType)
                    ? other : new Type.ClassType("java.lang", "Object", List.of());
        } else if (("==".equals(be.operator()) || "!=".equals(be.operator()))
                && ((ExpressionBinaryPredicates.isMaybeNullType(accType) && TypeMetrics.isPrimitiveType(rightType))
                    || (ExpressionBinaryPredicates.isMaybeNullType(rightType) && TypeMetrics.isPrimitiveType(accType)))) {
            operandType = new Type.ClassType("java.lang", "Object", List.of());
        } else if (("==".equals(be.operator()) || "!=".equals(be.operator()))
                && accType instanceof Type.UnknownType && rightType instanceof Type.UnknownType) {
            // ambos UnknownType (ex.: `var a = null; var b = null`): comparação
            // de REFERÊNCIA (if_acmp*). Unknown só surge de null/untyped-get —
            // nunca de int inferido (que dá INT) — então acmp é seguro e casa
            // com o interpretador (Objects.equals: null==null → true). Sem
            // isso, Unknown caía no default INT → if_icmpeq sobre null →
            // VerifyError (bug 36).
            operandType = new Type.ClassType("java.lang", "Object", List.of());
        }
        accType = ExpressionBinaryFallbackOps.emit(ops, be.operator(), operandType, accType);
    }
}
return localIdx;
    }

    /**
     * Elvis operator `a ?: b` — se `a` pode ser null: avalia `a`, se != null
     * retorna `a` (curto-circuito), senao descarta `a`, avalia e retorna `b`.
     * Para tipos nao-nullable (primitivo cru, nao-referencia): retorna `a`
     * diretamente, a direita nunca e avaliada.
     *
     * Pilha (caso pode-ser-null):
     *   emit(left)        -> [a]
     *   DUP               -> [a, a]
     *   LOAD_NULL         -> [a, a, null]
     *   EQ(Object)        -> [a, bool]   ; bool = (a == null) ? 1 : 0
     *   CJMP(NE, notNull, isNull)
     * isNull:
     *   POP               -> [a]        ; descarta bool
     *   POP               -> []         ; descarta a
     *   emit(right)       -> [b]
     *   JUMP(end)
     * notNull:
     *   POP               -> [a]        ; descarta bool
     *   JUMP(end)
     * end:                -> [resultado]
     */
    static int lowerElvis(CompilerDriver driver, BinaryExpr bin, List<KofOperation> ops,
                           String owner, int localIdx, List<IRLocalVariable> locals) {
        Type leftType = ExpressionTyper.inferExprType(driver, bin.left(), locals);
        boolean canBeNull = ExpressionBinaryPredicates.isMaybeNullType(leftType);

        if (!canBeNull) {
            // Tipo nao-nullable: a direita nunca e avaliada (curto-circuito).
            localIdx = ExpressionLowerer.emitExpression(driver, bin.left(), ops, owner, localIdx, locals);
            return localIdx;
        }

        LabelId labelNotNull = LabelId.create();
        LabelId labelNull = LabelId.create();
        LabelId labelEnd = LabelId.create();

        // [a] -> [a, null] -> CJMP consome ambos e pula
        //   a == null  -> labelNull  (avalia e retorna b)
        //   a != null  -> labelNotNull (re-avalia e retorna a)
        localIdx = ExpressionLowerer.emitExpression(driver, bin.left(), ops, owner, localIdx, locals);
        localIdx = ExpressionLowerer.emitExpression(driver,
                new LiteralExpr(bin.position(), ConcreteLiteralKind.NULL, "null"),
                ops, owner, localIdx, locals);
        // Compara `a` com null. Se `a != null` (NE=true), pula para labelNotNull
        // (retorna a). Se `a == null` (NE=false), cai para labelNull (avalia b).
        Type jumpType = leftType instanceof Type.NullableType nt ? nt.inner() : leftType;
        ops.add(new KofConditionalJump(KofComparison.NE, jumpType, labelNotNull, labelNull));

        // labelNotNull: pilha vazia -> re-avaliar left -> [a] -> JUMP(end)
        ops.add(new KofLabel(labelNotNull));
        localIdx = ExpressionLowerer.emitExpression(driver, bin.left(), ops, owner, localIdx, locals);
        ops.add(new KofJump(labelEnd));

        // labelNull: pilha vazia -> emit(right) -> [b]
        ops.add(new KofLabel(labelNull));
        localIdx = ExpressionLowerer.emitExpression(driver, bin.right(), ops, owner, localIdx, locals);

        ops.add(new KofLabel(labelEnd));
        return localIdx;
    }

    /** §1290 (#1182-face/§1276): `String?` conta como String para a escolha
     *  do caminho de igualdade — o gate do branch `kof_string_equals`
     *  desembrulha o `NullableType` antes de testar (o caso medido: um
     *  `String?` vindo de uma função com guarda `return null` comparado a um
     *  literal caía no caminho de IDENTIDADE e dava `false` onde o contrato
     *  de conteúdo dá `true`). */
    private static boolean isStringLike(Type t) {
        if (Type.isString(t)) return true;
        return t instanceof Type.NullableType nt && Type.isString(nt.inner());
    }

}
