package dev.kof.compiler;

import dev.kof.compiler.jvm.JvmTypeMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * Lowering do dispatch json.encode/json.decode (receiver identificador "json").
 */
public final class ExpressionJsonCallLowerer {

    private ExpressionJsonCallLowerer() {}

    static int lower(CompilerDriver driver, MethodCallExpr mc, List<KofOperation> ops,
                    String owner, int localIdx, List<IRLocalVariable> locals) {
    if ("encode".equals(mc.methodName()) && mc.arguments().size() == 1) {
        SecretRevealLint.warnIfRevealed(driver, mc.arguments(), "json.encode");
        Type argType = ExpressionTyper.inferExprType(driver, mc.arguments().get(0), locals);
        if (!driver.jsonSupported(argType, false)) {
            return localIdx;
        }
        localIdx = ExpressionLowerer.emitExpression(driver, mc.arguments().get(0), ops, owner, localIdx, locals);
        List<Type> paramTypes = List.of(argType);
        if (BuiltinTypes.isList(argType)) {
            int tag = JsonDispatch.listTag(driver.listElementType(argType));
            ops.add(new KofLoadLiteral(Type.PrimitiveType.INT, tag));
            paramTypes = List.of(argType, Type.PrimitiveType.INT);
        } else if (BuiltinTypes.isMap(argType)) {
            // §106 (decisão 2b): Map -> objeto JSON com chaves sorted; o runtime
            // recebe a tag do VALOR (mesma tabela do elem de List) p/ escolher
            // o encoder tipado (v1 flat: int/string/bool).
            Type mv2 = BuiltinTypes.mapValue(argType);
            int tag = JsonDispatch.listTag(mv2);
            // §284-map (18/09): no NATIVO o slot da familia Int/Long vive em
            // caixa MAGIC — o walker do kof_json_encode_map precisa da tag 7
            // (desembale via kof_box_to_string, mesma tabela do println) para
            // nao JSONificar o PONTEIRO da caixa. List/Set seguem crus.
            if (driver.target.isNative()
                    && CollectionLoweringSupport.mapBoxablePrim(
                        mv2 instanceof Type.NullableType nt ? nt.inner() : mv2)) {
                tag = 7;
            }
            ops.add(new KofLoadLiteral(Type.PrimitiveType.INT, tag));
            paramTypes = List.of(argType, Type.PrimitiveType.INT);
        } else if (driver.target.isNative()
                && argType instanceof Type.ClassType ect
                && !BuiltinTypes.isString(argType)
                // List/Map têm caminho builtin próprio
                && !BuiltinTypes.isList(argType) && !BuiltinTypes.isMap(argType)) {
            // JSN002: compoe o JSON em compile-time a partir
            // dos campos conhecidos (sem reflection, sem
            // walker generico) — so primitivas testadas.
            String cn2 = ect.packageName().isEmpty()
                    ? ect.name() : ect.packageName() + "." + ect.name();
            java.util.List<String[]> flds = driver.classFieldsOrdered(cn2);
            // guarda o objeto em local temporario
            ops.add(new KofStoreLocal(argType, localIdx));
            locals.add(new IRLocalVariable(localIdx, "#jsonobj", argType));
            int objTmp = localIdx;
            localIdx += TypeMetrics.isDoubleWidth(argType) ? 2 : 1;
            // acc = "{"
            ops.add(new KofLoadLiteral(BuiltinTypes.STRING, "{"));
            for (int fi = 0; fi < flds.size(); fi++) {
                String fname = flds.get(fi)[0];
                Type ftype = CompilerTypes.toType(flds.get(fi)[1], driver.currentUnit);
                if (fi > 0) {
                    ops.add(new KofLoadLiteral(BuiltinTypes.STRING, ","));
                    ops.add(new KofCall(BuiltinTypes.STRING, "kof_string_concat",
                            List.of(BuiltinTypes.STRING, BuiltinTypes.STRING),
                            BuiltinTypes.STRING, KofCallKind.FUNCTION));
                }
                ops.add(new KofLoadLiteral(BuiltinTypes.STRING,
                        "\"" + fname + "\":"));
                ops.add(new KofCall(BuiltinTypes.STRING, "kof_string_concat",
                        List.of(BuiltinTypes.STRING, BuiltinTypes.STRING),
                        BuiltinTypes.STRING, KofCallKind.FUNCTION));
                // valor do campo
                ops.add(new KofLoadLocal(argType, objTmp));
                ops.add(new KofLoadField(argType, fname, ftype));
                switch (ftype instanceof Type.PrimitiveType fp
                        ? Type.canonicalPrimitiveName(fp.name()) : "") {
                    case "long":
                        ops.add(new KofCall(BuiltinTypes.STRING, "kof_long_to_string",
                                List.of(Type.PrimitiveType.LONG), BuiltinTypes.STRING,
                                KofCallKind.FUNCTION));
                        break;
                    case "bool":
                        ops.add(new KofCall(BuiltinTypes.STRING, "kof_bool_to_string",
                                List.of(Type.PrimitiveType.BOOL), BuiltinTypes.STRING,
                                KofCallKind.FUNCTION));
                        break;
                    case "int":
                        ops.add(new KofCall(BuiltinTypes.STRING, "kof_int_to_string",
                                List.of(Type.PrimitiveType.INT), BuiltinTypes.STRING,
                                KofCallKind.FUNCTION));
                        break;
                    case "double":
                        // §659c: o valor JSON de um double de campo usa o MESMO
                        // kof_json_encode_double do caminho escalar (e do JVM/JS/
                        // Script) — ABI registrada (xmm0) e NaN/±Inf → null. O
                        // kof_double_to_string anterior era um KofCall cru: o
                        // emissor genérico punha os bits em %rdi, a função lia
                        // xmm0 e o campo saía lixo (memória não inicializada).
                        ops.add(new KofCall(BuiltinTypes.STRING, "kof_json_encode_double",
                                List.of(Type.PrimitiveType.DOUBLE), BuiltinTypes.STRING,
                                KofCallKind.FUNCTION));
                        break;
                    case "float":
                        ops.add(new KofCall(BuiltinTypes.STRING, "kof_json_encode_float",
                                List.of(Type.PrimitiveType.FLOAT), BuiltinTypes.STRING,
                                KofCallKind.FUNCTION));
                        break;
                    default: // string
                        ops.add(new KofCall(BuiltinTypes.STRING, "kof_json_quote",
                                List.of(BuiltinTypes.STRING), BuiltinTypes.STRING,
                                KofCallKind.FUNCTION));
                }
                ops.add(new KofCall(BuiltinTypes.STRING, "kof_string_concat",
                        List.of(BuiltinTypes.STRING, BuiltinTypes.STRING),
                        BuiltinTypes.STRING, KofCallKind.FUNCTION));
            }
            ops.add(new KofLoadLiteral(BuiltinTypes.STRING, "}"));
            ops.add(new KofCall(BuiltinTypes.STRING, "kof_string_concat",
                    List.of(BuiltinTypes.STRING, BuiltinTypes.STRING),
                    BuiltinTypes.STRING, KofCallKind.FUNCTION));
            return localIdx;
        }
        ops.add(new KofCall(argType, JsonDispatch.encodeFunction(argType), paramTypes,
                BuiltinTypes.STRING, KofCallKind.FUNCTION));
    } else if ("decode".equals(mc.methodName()) && mc.arguments().size() == 1
            && !mc.typeArguments().isEmpty()) {
        // §538: um type-argument que é um PARÂMETRO DE TIPO ABERTO do escopo
        // (`json.decode<T>` dentro de `f<T>`) não tem token de tipo em runtime.
        // Antes o lowerer escrevia o NOME do type-var no símbolo e no cast
        // (`kof_json_decode_T` + `checkcast T`) → bytecode inválido. Recusa
        // explícita em compile-time (R6), nunca emitir símbolo inexistente.
        Type openCheck = CompilerTypes.resolveWithTypeParams(mc.typeArguments().get(0),
                driver.currentTypeParams, driver.currentUnit, driver.semanticAnalyzer);
        if (hasOpenTypeParam(openCheck)) {
            if (driver.currentDiagnostics != null) {
                SourcePosition p = mc.position();
                driver.currentDiagnostics.error(p != null ? p.file() : "",
                        p != null ? p.line() : 0, p != null ? p.column() : 0, 0,
                        "json.decode: an open type parameter has no runtime type token"
                                + " — use a concrete type (the decoder needs a Class to build the value)",
                        "JSN005");
            }
            return localIdx;
        }
        // #627-twin (KofShare control/check.kf, 02/10): o decode usava o toType de
        // 2 args (sem SymbolTable) → record DECLARADO EM UNIDADE EMPACOTADA voltava
        // ClassType("", "DeviceInfo") → mangle sem pacote → NoSuchMethodError na
        // hora (a classe gerada é kof_json_decode_<pkg>_<Nome>). qualifyDeep via
        // sa.getClass resolve o pacote do símbolo, como o typer já faz.
        Type targetType = CompilerTypes.toType(mc.typeArguments().get(0), driver.currentUnit,
                driver.semanticAnalyzer);
        if (!driver.jsonSupported(targetType, true)) {
            return localIdx;
        }
        localIdx = ExpressionLowerer.emitExpression(driver, mc.arguments().get(0), ops, owner, localIdx, locals);
        Type listElementType = driver.listElementType(targetType);
        String decodeFn = JsonDispatch.decodeFunction(targetType, listElementType);
        List<Type> decodeParams = List.of(BuiltinTypes.STRING);
        // #1177: um record/classe de usuário INSTANCIADO (Pagina<Item>) não
        // pode usar o decoder por-nome (`kof_json_decode_Pagina`) — ele
        // geraria UM método genérico sem saber quem é o T. O caminho do #633
        // (signature-guided) resolve: a assinatura CONCRETA do alvo viaja e o
        // binder substitui o tvar pelo arg (a ClassSignature ordena).
        if (targetType instanceof Type.ClassType dct2
                && !dct2.typeArguments().isEmpty()
                && !BuiltinTypes.isList(targetType) && !BuiltinTypes.isMap(targetType)
                && driver.target == Target.JVM) {
            RecordDeclarationNode rdn2 = driver.currentUnit.declarations().stream()
                    .filter(d -> d instanceof RecordDeclarationNode rd && rd.name().equals(dct2.name()))
                    .map(d -> (RecordDeclarationNode) d).findFirst().orElse(null);
            if (rdn2 != null) {
                // o decoder tipado devolve Map (o raw) — o CHECKCAST ao alvo
                // concerta a pilha com o que o consumidor espera.
                decodeFn = "kof_json_decode_typed";
                decodeParams = List.of(BuiltinTypes.STRING, BuiltinTypes.STRING);
                ops.add(new KofLoadLiteral(BuiltinTypes.STRING,
                        JvmTypeMapper.toGenericSignature(targetType)));
                ops.add(new KofCall(new Type.ClassType("java.lang", "Object", List.of()),
                        "kof_json_decode_typed", decodeParams,
                        new Type.ClassType("java.lang", "Object", List.of()), KofCallKind.FUNCTION));
                ops.add(new KofCheckCast(targetType));
                return localIdx;
            }
        }
        if (BuiltinTypes.isList(targetType)
                && driver.listElementType(targetType) instanceof Type.ClassType ect
                && !BuiltinTypes.isString(ect)
                // #735 sibling: `List<Object>` must NOT bind each element to a
                // `new Object()` — keep the raw parsed list (kof_json_decode_list).
                && !BuiltinTypes.isObject(ect)
                && !"Object".equals(ect.name())) {
            if (BuiltinTypes.isList(ect) || BuiltinTypes.isMap(ect) || BuiltinTypes.isSet(ect)) {
                // decode<List<List<T>>>: o className do elemento seria o nome
                // do builtin ("kof.List") → Class.forName crasha em runtime
                // (CNFE silencioso, violation R6). Gap honesto até o decoder
                // recursivo existir (JSN004).
                if (driver.currentDiagnostics != null) {
                    SourcePosition p = mc.position();
                    driver.currentDiagnostics.error(p != null ? p.file() : "",
                            p != null ? p.line() : 0, p != null ? p.column() : 0, 0,
                            "json.decode: nested collections (List<List<T>>) are not supported yet (JSN004)",
                            "JSN004");
                }
                return localIdx;
            }
            if (driver.target.isNative()) {
                // #1181 (a fatia residual): decode<List<T>> REAL no Native —
                // antes a recusa honesta JSN004 (o runtime nativo não tem
                // kof_json_decode_object_list). O decode de record individual
                // é INLINADO (o JSN002: find_value + escalares + ctor), então
                // a lista é um LAÇO de IR: kof_list_new + KofLabel/
                // KofConditionalJump(GE) (a mesma máquina do
                // CollectionRemoveValueLowerer); cada iteração
                // kof_json_array_elem(json, i) devolve o TEXTO CRU do elemento
                // (o runtime novo: RuntimeJsonArrayElements x86 +
                // NativeRiscvAsmJsonArray riscv; o aarch64 anda na tradução) e
                // o MESMO decode inline de record roda sobre ele; o
                // kof_list_add acumula. O gate do elemento é o MESMO do record
                // individual (os critérios fieldOk do jsonSupported).
                if (!driver.jsonSupported(ect, true)) {
                    return localIdx;
                }
                ops.add(new KofStoreLocal(BuiltinTypes.STRING, localIdx));
                locals.add(new IRLocalVariable(localIdx, "#jsonsrc", BuiltinTypes.STRING));
                int jTmp = localIdx;
                localIdx += 1;
                ops.add(new KofCall(targetType, "kof_list_new", List.of(),
                        targetType, KofCallKind.FUNCTION));
                ops.add(new KofStoreLocal(targetType, localIdx));
                locals.add(new IRLocalVariable(localIdx, "#jsonlist", targetType));
                int listTmp = localIdx;
                localIdx += 1;
                ops.add(new KofLoadLocal(BuiltinTypes.STRING, jTmp));
                ops.add(new KofCall(Type.PrimitiveType.INT, "kof_json_array_len",
                        List.of(BuiltinTypes.STRING), Type.PrimitiveType.INT,
                        KofCallKind.FUNCTION));
                ops.add(new KofStoreLocal(Type.PrimitiveType.INT, localIdx));
                locals.add(new IRLocalVariable(localIdx, "#jsonlen", Type.PrimitiveType.INT));
                int nTmp = localIdx;
                localIdx += 1;
                ops.add(new KofLoadLiteral(Type.PrimitiveType.INT, 0));
                ops.add(new KofStoreLocal(Type.PrimitiveType.INT, localIdx));
                locals.add(new IRLocalVariable(localIdx, "#jsoni", Type.PrimitiveType.INT));
                int iTmp = localIdx;
                localIdx += 1;
                int eTmp = localIdx;
                localIdx += 1;
                locals.add(new IRLocalVariable(eTmp, "#jsonelem", BuiltinTypes.STRING));
                LabelId loopL = LabelId.create();
                LabelId bodyL = LabelId.create();
                LabelId doneL = LabelId.create();
                ops.add(new KofLabel(loopL));
                ops.add(new KofLoadLocal(Type.PrimitiveType.INT, iTmp));
                ops.add(new KofLoadLocal(Type.PrimitiveType.INT, nTmp));
                ops.add(new KofConditionalJump(KofComparison.GE, doneL, bodyL));
                ops.add(new KofLabel(bodyL));
                ops.add(new KofLoadLocal(BuiltinTypes.STRING, jTmp));
                ops.add(new KofLoadLocal(Type.PrimitiveType.INT, iTmp));
                ops.add(new KofCall(BuiltinTypes.STRING, "kof_json_array_elem",
                        List.of(BuiltinTypes.STRING, Type.PrimitiveType.INT),
                        BuiltinTypes.STRING, KofCallKind.FUNCTION));
                ops.add(new KofStoreLocal(BuiltinTypes.STRING, eTmp));
                localIdx = emitRecordDecodeFromJsonLoc(driver, ops, locals,
                        localIdx, ect, eTmp);
                ops.add(new KofStoreLocal(ect, localIdx));
                locals.add(new IRLocalVariable(localIdx, "#jsonelemobj", ect));
                int objTmp = localIdx;
                localIdx += 1;
                ops.add(new KofLoadLocal(targetType, listTmp));
                ops.add(new KofLoadLocal(ect, objTmp));
                ops.add(new KofCall(targetType, "kof_list_add", List.of(ect),
                        Type.PrimitiveType.VOID, KofCallKind.INSTANCE));
                ops.add(new KofLoadLocal(Type.PrimitiveType.INT, iTmp));
                ops.add(new KofLoadLiteral(Type.PrimitiveType.INT, 1));
                ops.add(new KofBinary(KofBinaryOp.ADD, Type.PrimitiveType.INT));
                ops.add(new KofStoreLocal(Type.PrimitiveType.INT, iTmp));
                ops.add(new KofJump(loopL));
                ops.add(new KofLabel(doneL));
                ops.add(new KofLoadLocal(targetType, listTmp));
                return localIdx;
            }
            // decode<List<T>> where T is a user class: bind
            // each element to T (the element type survives the
            // generic erasure through the type system).
            decodeFn = "kof_json_decode_object_list";
            decodeParams = List.of(BuiltinTypes.STRING, BuiltinTypes.STRING);
            String className = ect.packageName().isEmpty()
                    ? ect.name() : ect.packageName() + "." + ect.name();
            ops.add(new KofLoadLiteral(BuiltinTypes.STRING, className));
        } else if (BuiltinTypes.isMap(targetType)) {
            // §103.1 (#103): decode<Map<String,T>>. Antes caía no default
            // JsonDispatch → "kof_json_decode_" + sanitize("Map") =
            // kof_json_decode_Map, método que NUNCA existiu no runtime
            // (NoSuchMethodError em runtime, passa no check). Roteia pelo
            // tipo do VALOR: classe de usuário → object_map (binda cada
            // valor); escalável/string → map (HashMap cru do parser).
            Type vt = BuiltinTypes.mapValue(targetType);
            // #735: `Object` is NOT a user class — routing it through
            // kof_json_decode_object_map made the JVM binder build a `new
            // Object()` (no fields copied) instead of returning the parsed
            // map, so a nested JSON object came back opaque and a cast to
            // `Map<String,Object>` threw ClassCastException. `Object` (bare or
            // java.lang) keeps the raw parsed structure via kof_json_decode_map.
            boolean valueIsClass = vt instanceof Type.ClassType vct
                    && !BuiltinTypes.isString(vct)
                    && !BuiltinTypes.isList(vct) && !BuiltinTypes.isMap(vct)
                    && !BuiltinTypes.isObject(vct)
                    && !"Object".equals(vct.name());
            if (driver.target.isNative()) {
                // Gap honesto (R6): o runtime nativo não tem decoder de mapa
                // (nem escalável nem de classes). Sem este ramo, Map<String,T>
                // caía no default JsonDispatch → kof_json_decode_Map e dava
                // link-fail / decodificava errado. Espelha List<Record>.
                if (driver.currentDiagnostics != null) {
                    SourcePosition p = mc.position();
                    driver.currentDiagnostics.error(p != null ? p.file() : "",
                            p != null ? p.line() : 0, p != null ? p.column() : 0, 0,
                            "json.decode: Map<String,T> not supported on the Native target yet (JSN004); use JVM/JS/interpreted",
                            "JSN004");
                }
                return localIdx;
            }
            if (valueIsClass) {
                decodeFn = "kof_json_decode_object_map";
                decodeParams = List.of(BuiltinTypes.STRING, BuiltinTypes.STRING);
                Type.ClassType vct = (Type.ClassType) vt;
                String vcn = vct.packageName().isEmpty()
                        ? vct.name() : vct.packageName() + "." + vct.name();
                ops.add(new KofLoadLiteral(BuiltinTypes.STRING, vcn));
            } else if (driver.target == Target.JVM
                    && vt instanceof Type.ClassType vct2
                    && (BuiltinTypes.isMap(vct2) || BuiltinTypes.isList(vct2))) {
                // #633: o VALOR do Map é ele mesmo uma coleção — o decoder
                // compile-time não conhece a forma aninhada; passa a ASSINATURA
                // genérica e o binder recursivo resolve (Map<K, Map<K,V>>,
                // List<T>, ...). No interpretador (target JVM + `interpreting`)
                // o runtime intercepta `kof_json_decode_typed` e refaz o bind
                // sobre as classes Kof (KofObj), via a mesma assinatura.
                decodeFn = "kof_json_decode_typed";
                decodeParams = List.of(BuiltinTypes.STRING, BuiltinTypes.STRING);
                String sig = JvmTypeMapper.toGenericSignature(targetType);
                ops.add(new KofLoadLiteral(BuiltinTypes.STRING, sig));
                // o typed devolve Object (#1177) — o cast devolve a pilha ao Map
                ops.add(new KofCall(targetType, "kof_json_decode_typed", decodeParams,
                        targetType, KofCallKind.FUNCTION));
                return localIdx;
            } else {
                decodeFn = "kof_json_decode_map";
                decodeParams = List.of(BuiltinTypes.STRING);
            }
        } else if (driver.target.isNative()
                && targetType instanceof Type.ClassType dct
                && !BuiltinTypes.isString(targetType)
                // List/Map têm caminho builtin próprio
                && !BuiltinTypes.isList(targetType) && !BuiltinTypes.isMap(targetType)) {
            // JSN002: decode composto — find_value por campo +
            // decoders escalares + construtor canonico
            // json em local temporario
            ops.add(new KofStoreLocal(BuiltinTypes.STRING, localIdx));
            locals.add(new IRLocalVariable(localIdx, "#jsonsrc", BuiltinTypes.STRING));
            int jTmp = localIdx;
            localIdx += 1;
            localIdx = emitRecordDecodeFromJsonLoc(driver, ops, locals, localIdx,
                    targetType, jTmp);
            return localIdx;
        }
        ops.add(new KofCall(targetType, decodeFn, decodeParams,
                targetType, KofCallKind.FUNCTION));
    }
    return localIdx;
    }

    /** #1181 (a fatia residual): o decode INLINE de um record/classe sobre um
     *  texto JSON JÁ EM LOCAL (`jsonLoc`) — o corpo do ramo JSN002
     *  (`kof_json_find_value` por campo + escalares + ctor), extraído para o
     *  laço de `List<Record>` reusar o MESMO padrão. O record resultante fica
     *  na pilha. O record ANINHADO segue o mesmo padrão (o find_value do
     *  pai devolve o texto bruto do sub-objeto). */
    private static int emitRecordDecodeFromJsonLoc(CompilerDriver driver,
            List<KofOperation> ops, List<IRLocalVariable> locals, int localIdx,
            Type targetType, int jsonLoc) {
        String cn = targetType instanceof Type.ClassType ct
                ? (ct.packageName().isEmpty() ? ct.name()
                  : ct.packageName() + "." + ct.name())
                : "";
        java.util.List<String[]> flds = driver.classFieldsOrdered(cn);
        List<Type> ctorTypes = new ArrayList<>();
        ops.add(new KofNewObject(targetType,
                flds.stream().map(f -> CompilerTypes.toType(f[1], driver.currentUnit)).toList()));
        ops.add(new KofDup());
        for (String[] f : flds) {
            Type ft = CompilerTypes.toType(f[1], driver.currentUnit);
            ctorTypes.add(ft);
            ops.add(new KofLoadLocal(BuiltinTypes.STRING, jsonLoc));
            ops.add(new KofLoadLiteral(BuiltinTypes.STRING, f[0]));
            ops.add(new KofCall(BuiltinTypes.STRING, "kof_json_find_value",
                    List.of(BuiltinTypes.STRING, BuiltinTypes.STRING),
                    BuiltinTypes.STRING, KofCallKind.FUNCTION));
            String dec = switch (ft instanceof Type.PrimitiveType fp
                    ? Type.canonicalPrimitiveName(fp.name()) : "") {
                case "int", "char", "byte", "short" -> "kof_json_decode_int";
                case "long" -> "kof_json_decode_long";
                case "bool" -> "kof_json_decode_bool";
                default -> null; // §516: String ja vem pronta do
            };               // find_value (sem aspas, desescapado);
            if (dec != null) { // decode_string so serve p/ literal
                // §733: campo PRIMITIVO ausente -> o find_value devolve uma
                // KofString VAZIA e o decode silenciava (0). kof_json_require
                // LANÇA JSN004 se vazio (o campo String mantem a ambiguidade).
                ops.add(new KofCall(BuiltinTypes.STRING, "kof_json_require",
                        List.of(BuiltinTypes.STRING), BuiltinTypes.STRING, KofCallKind.FUNCTION));
                ops.add(new KofCall(targetType, dec,
                        List.of(BuiltinTypes.STRING), ft, KofCallKind.FUNCTION));
            } else if (ft instanceof Type.NullableType) {
                // #1181 fatia 2: o campo nullable vem CRU do find_value
                // (o JSON null → null pela RuntimeJsonUtils); o String?
                // fica como está (o valor OU null); nenhum decodificar.
            } else if (BuiltinTypes.isList(ft) && ft instanceof Type.ClassType flct) {
                // #1238 (a fatia List): campo List<E> — o find_value acima
                // deixou o TEXTO CRU do array; o laco kof_json_array_len/elem
                // decodifica cada elemento (String/primitivo/record aninhado)
                // e o kof_list_add acumula; o campo recebe a lista no ctor.
                Type felem = driver.listElementType(flct);
                int arrTmp = localIdx;
                localIdx += 1;
                locals.add(new IRLocalVariable(arrTmp, "#farr", BuiltinTypes.STRING));
                ops.add(new KofStoreLocal(BuiltinTypes.STRING, arrTmp));
                int flistTmp = localIdx;
                localIdx += 1;
                locals.add(new IRLocalVariable(flistTmp, "#flist", ft));
                ops.add(new KofCall(ft, "kof_list_new", List.of(), ft, KofCallKind.FUNCTION));
                ops.add(new KofStoreLocal(ft, flistTmp));
                int fnTmp = localIdx;
                localIdx += 1;
                locals.add(new IRLocalVariable(fnTmp, "#fn", Type.PrimitiveType.INT));
                ops.add(new KofLoadLocal(BuiltinTypes.STRING, arrTmp));
                ops.add(new KofCall(Type.PrimitiveType.INT, "kof_json_array_len",
                        List.of(BuiltinTypes.STRING), Type.PrimitiveType.INT, KofCallKind.FUNCTION));
                ops.add(new KofStoreLocal(Type.PrimitiveType.INT, fnTmp));
                int fiTmp = localIdx;
                localIdx += 1;
                locals.add(new IRLocalVariable(fiTmp, "#fi", Type.PrimitiveType.INT));
                ops.add(new KofLoadLiteral(Type.PrimitiveType.INT, 0));
                ops.add(new KofStoreLocal(Type.PrimitiveType.INT, fiTmp));
                int feTmp = localIdx;
                localIdx += 1;
                locals.add(new IRLocalVariable(feTmp, "#felem", BuiltinTypes.STRING));
                int fvTmp = localIdx;
                localIdx += 1;
                locals.add(new IRLocalVariable(fvTmp, "#fval", felem));
                LabelId floopL = LabelId.create();
                LabelId fbodyL = LabelId.create();
                LabelId fdoneL = LabelId.create();
                ops.add(new KofLabel(floopL));
                ops.add(new KofLoadLocal(Type.PrimitiveType.INT, fiTmp));
                ops.add(new KofLoadLocal(Type.PrimitiveType.INT, fnTmp));
                ops.add(new KofConditionalJump(KofComparison.GE, fdoneL, fbodyL));
                ops.add(new KofLabel(fbodyL));
                ops.add(new KofLoadLocal(BuiltinTypes.STRING, arrTmp));
                ops.add(new KofLoadLocal(Type.PrimitiveType.INT, fiTmp));
                ops.add(new KofCall(BuiltinTypes.STRING, "kof_json_array_elem",
                        List.of(BuiltinTypes.STRING, Type.PrimitiveType.INT),
                        BuiltinTypes.STRING, KofCallKind.FUNCTION));
                ops.add(new KofStoreLocal(BuiltinTypes.STRING, feTmp));
                String fpName = felem instanceof Type.PrimitiveType fpp
                        ? Type.canonicalPrimitiveName(fpp.name()) : "";
                switch (fpName) {
                    case "int", "char", "byte", "short" -> {
                        ops.add(new KofLoadLocal(BuiltinTypes.STRING, feTmp));
                        ops.add(new KofCall(felem, "kof_json_decode_int",
                                List.of(BuiltinTypes.STRING), felem, KofCallKind.FUNCTION));
                        ops.add(new KofStoreLocal(felem, fvTmp));
                    }
                    case "long" -> {
                        ops.add(new KofLoadLocal(BuiltinTypes.STRING, feTmp));
                        ops.add(new KofCall(felem, "kof_json_decode_long",
                                List.of(BuiltinTypes.STRING), felem, KofCallKind.FUNCTION));
                        ops.add(new KofStoreLocal(felem, fvTmp));
                    }
                    case "bool" -> {
                        ops.add(new KofLoadLocal(BuiltinTypes.STRING, feTmp));
                        ops.add(new KofCall(felem, "kof_json_decode_bool",
                                List.of(BuiltinTypes.STRING), felem, KofCallKind.FUNCTION));
                        ops.add(new KofStoreLocal(felem, fvTmp));
                    }
                    default -> {
                        if (felem instanceof Type.ClassType fect && !BuiltinTypes.isString(felem)) {
                            localIdx = emitRecordDecodeFromJsonLoc(driver, ops, locals,
                                    localIdx, fect, feTmp);
                            ops.add(new KofStoreLocal(fect, fvTmp));
                        } else {
                            ops.add(new KofLoadLocal(BuiltinTypes.STRING, feTmp));
                            ops.add(new KofCall(BuiltinTypes.STRING, "kof_json_decode_string",
                                    List.of(BuiltinTypes.STRING), BuiltinTypes.STRING,
                                    KofCallKind.FUNCTION));
                            ops.add(new KofStoreLocal(BuiltinTypes.STRING, fvTmp));
                        }
                    }
                }
                ops.add(new KofLoadLocal(ft, flistTmp));
                ops.add(new KofLoadLocal(felem, fvTmp));
                ops.add(new KofCall(ft, "kof_list_add", List.of(felem),
                        Type.PrimitiveType.VOID, KofCallKind.INSTANCE));
                ops.add(new KofLoadLocal(Type.PrimitiveType.INT, fiTmp));
                ops.add(new KofLoadLiteral(Type.PrimitiveType.INT, 1));
                ops.add(new KofBinary(KofBinaryOp.ADD, Type.PrimitiveType.INT));
                ops.add(new KofStoreLocal(Type.PrimitiveType.INT, fiTmp));
                ops.add(new KofJump(floopL));
                ops.add(new KofLabel(fdoneL));
                ops.add(new KofLoadLocal(ft, flistTmp));
            } else if (ft instanceof Type.ClassType nct
                    && !BuiltinTypes.isString(ft) && !BuiltinTypes.isList(ft)
                    && !BuiltinTypes.isMap(ft)) {
                // #1181 fatia 3 (o record ANINHADO): o valor do find_value É
                // o TEXTO BRUTO do sub-objeto — o decode recursivo pelo
                // MESMO padrão do flat (o NewObject+Dup+finds+ctor do
                // interno; o resultado fica na pilha para o ctor do pai).
                String ncn = nct.packageName().isEmpty() ? nct.name()
                        : nct.packageName() + "." + nct.name();
                java.util.List<String[]> nf = driver.classFieldsOrdered(ncn);
                if (!nf.isEmpty()) {
                    int save = localIdx;
                    ops.add(new KofStoreLocal(BuiltinTypes.STRING, save));
                    locals.add(new IRLocalVariable(save, "#subjson", BuiltinTypes.STRING));
                    localIdx += 1;
                    localIdx = emitRecordDecodeFromJsonLoc(driver, ops, locals,
                            localIdx, nct, save);
                }
            }
        }
        ops.add(new KofCall(targetType, "<init>", ctorTypes,
                Type.PrimitiveType.VOID, KofCallKind.CONSTRUCTOR));
        return localIdx;
    }

    /** §538: o tipo (recursivo, inclui args de `ClassType`) carrega um
     *  type-param aberto ({@link Type.TypeVariable}/{@link Type.WildcardType})? */
    private static boolean hasOpenTypeParam(Type t) {
        if (t == null) return false;
        if (t instanceof Type.NullableType n) return hasOpenTypeParam(n.inner());
        if (t instanceof Type.TypeVariable || t instanceof Type.WildcardType) return true;
        if (t instanceof Type.ArrayType a) return hasOpenTypeParam(a.componentType());
        if (t instanceof Type.ClassType ct) {
            for (Type arg : ct.typeArguments()) {
                if (hasOpenTypeParam(arg)) return true;
            }
        }
        return false;
    }
}
