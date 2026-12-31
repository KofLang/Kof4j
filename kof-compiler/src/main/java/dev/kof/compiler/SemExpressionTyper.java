package dev.kof.compiler;

import java.util.ArrayList;
import java.util.List;

/**
 * Inferência de tipos de expressões, extraída do SemanticAnalyzer
 * (REFACTOR-500 fase 6). Sem estado próprio — recebe o analyzer (estado
 * compartilhado) por parâmetro.
 */
public final class SemExpressionTyper {

    private SemExpressionTyper() {}

    /** §677: o conjunto congelado dos NOMES de tipo primitivo (a recusa é
     *  por nome — o alvo do instanceof é um identificador de tipo, não um
     *  valor; `String` é classe e segue limpa, a fronteira medida). */
    private static boolean isPrimitiveTypeName(String name) {
        return switch (name) {
            case "Int", "Long", "Bool", "Char", "Double", "Float" -> true;
            default -> false;
        };
    }

    static Type inferType(SemanticAnalyzer sa, ExpressionNode expr, SymbolTable scope) {
        Type cached = sa.expressionTypes().get(expr);
        if (cached != null && !Type.isUnknown(cached)) return cached;
        DiagnosticCollector diag = sa.diagnostics();
        SourcePosition prev = diag == null ? null : diag.fallbackPosition();
        if (diag != null && expr != null && expr.position() != null) diag.setFallbackPosition(expr.position());
        try {
            Type result = inferTypeInternal(sa, expr, scope);
            sa.putExpressionType(expr, result);
            return result;
        } finally {
            if (diag != null) diag.setFallbackPosition(prev);
        }
    }

    static boolean isLocalName(SymbolTable scope, String name) {
        if (scope == null) return false;
        return scope.resolve(name) != null;
    }

    private static Type inferTypeInternal(SemanticAnalyzer sa, ExpressionNode expr, SymbolTable scope) {
        return switch (expr) {
            case PatternExpr pe -> {
                Type t = MemberResolver.resolveType(sa, pe.typeName(), scope);
                yield t != null ? t : Type.UnknownType.UNKNOWN;
            }
            case QueryDslExpr q -> {
                // Query DSL tipada: Entity.query(db) { ... } -> List<Entity>.
                // where/orderBy referenciam COLUNAS do schema (não variáveis
                // em escopo) — validadas no lowering; não inferir aqui (senão
                // SEM011 "undefined variable" nas colunas). dbArg e limit são
                // expressões reais.
                inferType(sa, q.dbArg(), scope);
                if (q.limit() != null) inferType(sa, q.limit(), scope);
                Type elem = MemberResolver.resolveType(sa, q.entityType(), scope);
                yield new Type.ClassType("kof", "List",
                        List.of(elem != null ? elem : Type.UnknownType.UNKNOWN));
            }
            case LiteralExpr lit -> TypeChecker.inferLiteralType(lit);
            case IdentifierExpr ie -> {
                SymbolTable.Symbol sym = scope.resolve(ie.name());
                // A bare name is a value: a field wins over a method of the same name.
                if (sym instanceof SymbolTable.MethodSymbol || sym instanceof SymbolTable.MethodSet) {
                    SymbolTable.FieldSymbol field = scope.resolveField(ie.name());
                    if (field != null) sym = field;
                }
                if (sym != null) {
                    // #345 (R6): campo de instância referido NU dentro de
                    // método `static` = `this` implícito que não existe — o
                    // emit gerava aload_0 → VerifyError "Bad local variable
                    // type" no load (medido no tip; o `check` passava limpo).
                    // Idiom: referência pela instância, ou campo `static`.
                    if (sym instanceof SymbolTable.FieldSymbol fsm
                            && (fsm.accessFlags() & AccessFlags.STATIC) == 0
                            && sa.isCurrentMethodStatic()
                            && sa.diagnostics() != null) {
                        SourcePosition pos = ie.position();
                        sa.diagnostics().error(pos != null ? pos.file() : "",
                                pos != null ? pos.line() : 0, pos != null ? pos.column() : 0, 0,
                                "static method cannot reference instance field '" + ie.name()
                                        + "' (no implicit 'this' in a static context; use an instance,"
                                        + " or declare the field 'static')",
                                "SEM075");
                    }
                    yield sym.type();
                }
                if ("args".equals(ie.name()) && "main".equals(sa.currentFunctionName())) {
                    yield new Type.ArrayType(BuiltinTypes.STRING);
                }
                // #1198: nome de TIPO do módulo como receiver (inclusive dentro do
                // próprio corpo) é a classe, não um valor — em UNKNOWN o guard de
                // namespace homônimo (Image/Video/Audio/Mic) dava SEM102 falso.
                SymbolTable.ClassSymbol ownClass = sa.allClasses().get(ie.name());
                if (ownClass != null) {
                    Type classRef = new Type.ClassType(ownClass.packageName(), ownClass.name(), List.of());
                    sa.putExpressionType(ie, classRef);
                    yield classRef;
                }
                // constante de enum não-qualificada (rótulos de case, etc.):
                // Red → Color quando algum enum declara Red
                if (sa.unit() != null && !sa.allClasses().containsKey(ie.name())) {
                    for (AstNode d0 : sa.unit().declarations()) {
                        if (d0 instanceof EnumDeclarationNode en0
                                && en0.constants().contains(ie.name())) {
                            yield new Type.ClassType(sa.packageOf(en0), en0.name(), List.of()); // #445
                        }
                    }
                }
                if ("super".equals(ie.name()) && sa.currentClassName() != null
                        && !sa.currentClassName().isEmpty()) {
                    SymbolTable.ClassSymbol cur = sa.getClass(sa.currentClassName());
                    Type sup = cur != null
                            ? HierarchyResolver.superTypeOf(sa, cur.internalName()) : null;
                    if (sup != null) {
                        sa.putExpressionType(ie, sup);
                        yield sup;
                    }
                }
                if (sa.currentClassName() != null && !sa.currentClassName().isEmpty()) {
                    SymbolTable.Symbol fieldSym = MemberResolver.resolveFieldInHierarchy(sa, sa.currentClassName(), ie.name());
                    if (fieldSym != null) {
                        sa.putExpressionType(ie, fieldSym.type());
                        yield fieldSym.type();
                    }
                }
                // §400 (voto D-CLOSEALL-BATCH, mantenedora 21/09, opção A):
                // FUNÇÃO top-level nomeada usada como VALOR em posição de
                // argumento (`job("e", probe)` com `Bool probe()`) — não é um
                // variável indefinida: diagnostica a regra real e aponta o
                // idiom lambda que já existe (`() -> probe()`).
                boolean namedTopLevelFunc = false;
                if (sa.unit() != null) {
                    for (AstNode f0 : sa.unit().declarations()) {
                        if (f0 instanceof FunctionDeclarationNode fd0
                                && ie.name().equals(fd0.name())) { namedTopLevelFunc = true; break; }
                    }
                }
                if (namedTopLevelFunc) {
                    SourcePosition pn = ie.position();
                    sa.diagnostics().error(pn != null ? pn.file() : "",
                            pn != null ? pn.line() : 0, pn != null ? pn.column() : 0,
                            0,
                            ie.name() + " is a top-level function, not a value in argument position — "
                                    + "pass the call wrapped in a lambda: () -> " + ie.name() + "()",
                            "SEM011");
                    yield Type.UnknownType.UNKNOWN;
                }
                if (SemUndefinedVarGuard.reportsUndefined(sa, ie.name())) {
                    sa.diagnostics().error(ie,
                            "Undefined variable or type: '" + ie.name() + "'", "SEM011");
                }
                yield Type.UnknownType.UNKNOWN;
            }
            case AssignmentExpr ae -> {
                // bug 12: assignment como VALOR de expressão (`var c = a = b`)
                // gerava bytecode inválido no JVM. Kof não tem assignment como
                // expressão — rejeita com diagnóstico limpo (statements passam
                // pelo ExpressionStmt, que não chega aqui).
                if (sa.diagnostics() != null) {
                    sa.diagnostics().error(ae,
                            "assignment is a statement, not an expression (use '=' on its own line)",
                            "SEM027");
                }
                Type valueType = inferType(sa, ae.value(), scope);
                Type targetType = Type.UnknownType.UNKNOWN;
                if (ae.target() instanceof IdentifierExpr ie) {
                    SymbolTable.Symbol sym = scope.resolve(ie.name());
                    // SC1: atribuição a variável nunca declarada
                    if (sym == null && sa.diagnostics() != null) {
                        boolean hasField = false;
                        if (sa.currentClassName() != null) {
                            hasField = MemberResolver.resolveInHierarchy(sa, sa.currentClassName(), ie.name()) != null;
                        }
                        if (!hasField
                                && !"json".equals(ie.name()) && !"process".equals(ie.name()) && !"shell".equals(ie.name())
                                && !"ssh".equals(ie.name())
                                && !KofWeb.isWebNamespace(ie.name())
                                && !KofConfig.isConfigNamespace(ie.name())
                                && !KofCache.isCacheNamespace(ie.name())
                                && !KofGpu.isGpuNamespace(ie.name())
                                && !KofDb.isDbNamespace(ie.name())
                                && !KofOrm.isOrmNamespace(ie.name())
                                && !KofLog.isLogNamespace(ie.name())
                                && !KofSecurity.isSecurityNamespace(ie.name())
                        && !KofValidation.isValidationNamespace(ie.name())
                        && !KofStd.isStdNamespace(ie.name())
                                && !KofObservability.isObservabilityNamespace(ie.name())
                                && !KofHttp.isHttpNamespace(ie.name())
                                && !KofMq.isMqNamespace(ie.name())
                                && !KofTime.isTimeNamespace(ie.name())
                                && !KofScheduler.isSchedulerNamespace(ie.name())
                                && !sa.allClasses().containsKey(ie.name())) {
                            sa.diagnostics().error(ie,
                                    "undefined variable: '" + ie.name() + "'", "SEM020");
                        }
                    }
                    if (sym != null) {
                        targetType = Narrowing.assignTarget(scope, ie.name(), sym).type();
                        boolean strConcat = "+=".equals(ae.operator()) && BuiltinTypes.isString(targetType);
                        if (sa.diagnostics() != null && !Type.isUnknown(targetType) && !Type.isUnknown(valueType)
                                && !strConcat
                                && !TypeChecker.isAssignable(sa, valueType, targetType)) {
                            sa.diagnostics().error(ae,
                                    "Type mismatch: cannot assign " + Type.display(valueType) + " to " + Type.display(targetType), "SEM012");
                        }
                    }
                } else if (ae.target() instanceof FieldAccessExpr fa) {
                    targetType = inferType(sa, fa, scope);
                }
                yield targetType;
            }
            case BinaryExpr bin -> {
                // SG-005: narrowing intra-expressão de `&&` — em
                // `s != null && s.length > 0`, o lado direito vê `s` narrowed
                // (o lado só é avaliado se o esquerdo passou; short-circuit).
                if ("&&".equals(bin.operator())) {
                    Type leftT = inferType(sa, bin.left(), scope);
                    SymbolTable rightScope = SemNarrowing.narrowedScope(sa, bin.left(), scope);
                    Type rightT = inferType(sa, bin.right(), rightScope);
                    yield SemBinaryResultTyper.inferBinaryResultType(sa.diagnostics(), "&&", leftT, rightT);
                }
                // #1034: narrowing intra-expressão de `||` — em
                // `t == null || t.length() == 0`, o lado direito só roda
                // quando o esquerdo FALHOU (`t != null`), então ele vê `t`
                // narrowed pela polaridade NEGADA do esquerdo (short-circuit).
                if ("||".equals(bin.operator())) {
                    Type leftT = inferType(sa, bin.left(), scope);
                    SymbolTable rightScope = SemNarrowing.narrowedScope(sa, bin.left(), scope, true);
                    Type rightT = inferType(sa, bin.right(), rightScope);
                    yield SemBinaryResultTyper.inferBinaryResultType(sa.diagnostics(), "||", leftT, rightT);
                }
                // Left-associative chains (huge string concatenations in
                // generated UIs, editors) are iterated instead of recursed:
                // deep chains would overflow the compiler's own stack.
                java.util.List<BinaryExpr> chain = new ArrayList<>();
                ExpressionNode cursor = bin;
                while (cursor instanceof BinaryExpr be) {
                    chain.add(be);
                    cursor = be.left();
                }
                Type accType = inferType(sa, cursor, scope);
                for (int ci = chain.size() - 1; ci >= 0; ci--) {
                    BinaryExpr be = chain.get(ci);
                    Type rightType = inferType(sa, be.right(), scope);
                    // "x as Char/Int/…" — o alvo é um identificador de tipo
                    // (não resolve como valor): scope.resolve dá null →
                    // rightType=Unknown (mesmo repair do ExpressionTyper:89,
                    // que só roda no lowering; o cache daqui é o que o
                    // MethodCallTyper lê para `mapOf(k, v as T)`). Sem isto o
                    // V do Map pinava Unknown e o unbox/print do char-em-
                    // coleção (§104b-ii) perdia o tipo.
                    // §677 / D-SEM-REJECTS-1210 (mantenedora 12/10): `instanceof`
                    // com alvo PRIMITIVO (`o instanceof Int`) era aceito e DIVERGIA
                    // 2-2 (Script/nativo false, JVM/JS true) — o contrato da
                    // linguagem define instanceof só para class/record. O nome de
                    // tipo primitivo no alvo leva a recusa SEM106 (compartilhada);
                    // class/record/String seguem limpos (a fronteira medida).
                    if ("instanceof".equals(be.operator())
                            && be.right() instanceof dev.kof.compiler.IdentifierExpr iie
                            && isPrimitiveTypeName(iie.name())) {
                        if (sa.diagnostics() != null) {
                            sa.diagnostics().error("", 0, 0, 0,
                                    "'instanceof' is not defined for the primitive target '"
                                            + iie.name() + "': instanceof checks a CLASS/RECORD "
                                            + "reference (the boxed form diverges per target) — "
                                            + "the value IS a " + iie.name() + " by its declared type",
                                    "SEM106");
                        }
                    }
                    if ("as".equals(be.operator()) && rightType instanceof Type.UnknownType
                            && be.right() instanceof dev.kof.compiler.IdentifierExpr rie) {
                        Type q = CompilerTypes.toType(rie.name(), sa.unit());
                        if (!(q instanceof Type.UnknownType)) rightType = q;
                    }
                    if ("?:".equals(be.operator())) {
                        accType = SemBinaryResultTyper.inferElvisResultType(
                                sa, accType, rightType, be.right());
                        continue;
                    }
                    accType = SemBinaryResultTyper.inferBinaryResultType(sa.diagnostics(), be.operator(), accType, rightType);
                }
                yield accType;
            }
            case UnaryExpr ue -> {
                Type operandType = inferType(sa, ue.operand(), scope);
                // #469: `record.x++`/`--` passava no `check` e só falhava em
                // runtime (IllegalAccessError no JVM / TypeError no JS — o
                // campo é privado/final). A escrita direta (`x = v`) e o
                // composto (`x += v`) já são SEM038 no StatementAnalyzer; o
                // incremento não passava por lá. Mesmo contrato (record
                // imutável), mesmo diagnóstico, agora em compile-time nos 4
                // alvos.
                if (("++".equals(ue.operator()) || "--".equals(ue.operator()))
                        && ue.operand() instanceof FieldAccessExpr incFa
                        && sa.diagnostics() != null) {
                    boolean incOnThis = incFa.receiver() instanceof IdentifierExpr rid2
                            && "this".equals(rid2.name());
                    Type incRecv = incOnThis
                            ? (sa.currentClassName() != null
                                    ? new Type.ClassType("", sa.currentClassName(), List.of()) : null)
                            : inferType(sa, incFa.receiver(), scope);
                    if (incRecv != null && CompilerTypes.isRecordType(incRecv, sa.unit(), sa)
                            && !(incOnThis && sa.inConstructor)) {
                        sa.diagnostics().error(incFa,
                                "cannot assign to '" + incFa.fieldName()
                                        + "': record is immutable",
                                "SEM038");
                    }
                }
                // D-TROOL (19/09): `!Troolean` = tres estados (Kleene `!U = U`)
                // — o tipo semantico tem de casar com a caixa do lowering.
                if ("!".equals(ue.operator())) yield CompilerTroolean.isNullableBool(operandType)
                        ? new Type.NullableType(Type.PrimitiveType.BOOL)
                        : Type.PrimitiveType.BOOL;
                yield operandType;
            }
            case MethodCallExpr mc -> SemMethodCallTyper.infer(sa, mc, scope);
            case NewExpr ne -> SemNewExprTyper.infer(sa, ne, scope);
            case FieldAccessExpr fa -> SemFieldAccessTyper.infer(sa, fa, scope);
            case NewArrayExpr na -> {
                // #1167: o elemento do array resolve UNIT-AWARE — uma `class
                // Handle` do usuário vence o builtin (o pin legítimo do
                // `new Handle[1]`/`pcap` vive no qualifyDeep, sob o gate de
                // shadowing); `Type.of` puro mapeava o nome nu globalmente.
                Type elemType = CompilerTypes.toType(na.elementType(), sa.unit(), sa);
                inferType(sa, na.size(), scope);
                for (ExpressionNode dim : na.moreDims()) inferType(sa, dim, scope);
                for (int i = 0; i < na.moreDims().size(); i++) {
                    elemType = new Type.ArrayType(elemType);
                }
                yield new Type.ArrayType(elemType);
            }
            case ArrayAccessExpr aa -> {
                Type recvType = inferType(sa, aa.receiver(), scope);
                CollectionMethodGates.subscriptIndex(sa, aa.index(), inferType(sa, aa.index(), scope)); // #845
                if (recvType instanceof Type.ArrayType at) {
                    yield at.componentType();
                }
                // §629: `T[n]` on a TYPE NAME is not array allocation — the
                // surface is `new T[n]`. `Int[3]`/`Foo[3]` used to compile to
                // Unknown with no diagnostic, and the JVM backend then crashed
                // in ASM COMPUTE_FRAMES instead of reporting (R6). The `as`/
                // `instanceof` RHS never reaches here (the chain loop resolves
                // type-refs before this). Builtin names are not in the symbol
                // table unless shadowed by a local, so accept either a resolved
                // ClassSymbol or a builtin name with no local shadowing it.
                if (sa.diagnostics() != null && aa.receiver() instanceof IdentifierExpr rie
                        && (scope.resolve(rie.name()) instanceof SymbolTable.ClassSymbol
                            || (scope.resolve(rie.name()) == null
                                && MemberResolver.isBuiltinTypeName(rie.name())))) {
                    var pos = aa.position();
                    sa.diagnostics().error(pos != null ? pos.file() : "",
                            pos != null ? pos.line() : 0, pos != null ? pos.column() : 0, 0,
                            "'" + rie.name() + "' is a type, not a value — array allocation is "
                                    + "`new " + rie.name() + "[n]`",
                            "SEM103");
                    yield Type.UnknownType.UNKNOWN;
                }
                // paridade absoluta (JVM=JS=X86=ARM=RISC, regra 6/R6) — mesmo
                // padrão do §96/§98/§100: `x[i]` SÓ existe para ARRAY no corpus
                // (`learn/04:84`, `new Int[n]`). Em String/Map/Set o
                // subscript era ACEITO e quebrava de um jeito em cada target
                // ("abc"[0]: JVM VerifyError, Native/Script vazios).
                // #149/#152: List[i] é suportado (roteado para kof_list_get).
                if (sa.diagnostics() != null && isKofCollectionType(recvType) && !BuiltinTypes.isList(recvType)) {
                    var pos = aa.position();
                    sa.diagnostics().error(pos != null ? pos.file() : "",
                            pos != null ? pos.line() : 0, pos != null ? pos.column() : 0, 0,
                            "`[]` only indexes arrays in Kof; for this collection use "
                                    + collectionIndexHint(recvType),
                            "SEM054");
                }
                if (BuiltinTypes.isList(recvType)) {
                    if (recvType instanceof Type.ClassType ct && !ct.typeArguments().isEmpty()) {
                        yield ct.typeArguments().get(0);
                    }
                    yield Type.UnknownType.UNKNOWN;
                }
                yield Type.UnknownType.UNKNOWN;
            }
            case LambdaExpr le -> {
                SymbolTable lambdaScope = scope.enterScope();
                List<Type> paramTypes = new ArrayList<>();
                int idx = 0;
                for (FormalParameterNode p : le.parameters()) {
                    Type paramType = MemberResolver.resolveType(sa, p.type(), scope);
                    paramTypes.add(paramType);
                    lambdaScope.define(new SymbolTable.ParameterSymbol(p.name(), paramType, idx));
                    idx++;
                }
                // #333: o corpo de LAMBDA inferiu o tipo pelo contexto (o `-> expr`
                // vira ReturnStmt sintetico no LambdaParser:142) — nunca herda a
                // rejeicao de valor da funcao envolvente.
                boolean prevEv = sa.currentExplicitVoid;
                sa.currentExplicitVoid = false;
                StatementAnalyzer.analyzeBody(sa, le.body(), lambdaScope, Type.UnknownType.UNKNOWN);
                sa.currentExplicitVoid = prevEv;
                // §630: o scan tem de RECURSAR (try/catch, if/else, switch,
                // loops) — antes só via `return` no topo do corpo ou dentro de
                // um BlockStmt de um nível, então `() -> { try { return x }
                // catch { return y } }` tipava VOID e o valor era descartado
                // (SEM033 ao usar a lambda como valor). Espelha a recursão de
                // `ExpressionTyper.returnValueType` (paridade semântica/lowering).
                Type returnType = lambdaReturnValueType(sa, le.body(), lambdaScope);
                if (returnType == null) {
                    returnType = Type.PrimitiveType.VOID;
                }
                yield new Type.FunctionType(paramTypes, returnType);
            }
            case IfExpr ie -> {
                // #770: os ramos do `if`-expressao veem o narrowing da guarda,
                // como o `if`-statement (collectNarrowing) e o lado direito de
                // `&&` (SG-005).
                Type thenType = inferType(sa, ie.thenExpr(),
                        SemNarrowing.narrowedScope(sa, ie.condition(), scope, false));
                Type elseType = ie.elseExpr() != null
                        ? inferType(sa, ie.elseExpr(), SemNarrowing.narrowedScope(sa, ie.condition(), scope, true))
                        : Type.UnknownType.UNKNOWN;
                if (thenType.equals(elseType)) yield thenType;
                yield HierarchyResolver.commonSupertype(sa, thenType, elseType);
            }
            case SwitchExpr se -> {
                Type subjectType = inferType(sa, se.expression(), scope);
                Type result = Type.UnknownType.UNKNOWN;
                int armCount = 0;
                for (SwitchExprCase sc : se.cases()) {
                    SymbolTable caseScope = scope.enterScope();
                    if (sc.value() instanceof PatternExpr pe) {
                        SemNarrowing.bindPatternVars(sa, pe, caseScope);
                        // SG-014: guarda analisada com a var do pattern bound
                        if (pe.guard() != null) {
                            inferType(sa, pe.guard(), caseScope);
                        }
                    } else {
                        inferType(sa, sc.value(), scope);
                    }
                    Type t = inferType(sa, sc.body(), caseScope);
                    if (armCount == 0) result = t;
                    armCount++;
                }
                if (se.defaultValue() != null) {
                    SymbolTable defaultScope = scope.enterScope();
                    inferType(sa, se.defaultValue(), defaultScope);
                } else {
                    MemberResolver.checkSwitchExprExhaustiveness(sa, se, subjectType);
                }
                yield result;
            }
            default -> Type.UnknownType.UNKNOWN;
        };
    }

    private static boolean isKofCollectionType(Type t) {
        if (t instanceof Type.NullableType nt) t = nt.inner();
        if (t instanceof Type.ArrayType) return false;   // array: [] é válido
        if (t instanceof Type.UnknownType) return false; // pode ser array em runtime (SG-008)
        return BuiltinTypes.isString(t) || BuiltinTypes.isList(t)
                || BuiltinTypes.isMap(t) || BuiltinTypes.isSet(t);
    }

    private static String collectionIndexHint(Type t) {
        if (t instanceof Type.NullableType nt) t = nt.inner();
        if (BuiltinTypes.isString(t)) return "charAt(i) / substring(i)";
        if (BuiltinTypes.isMap(t)) return "get(k)";
        return "get(i)";
    }

    /**
     * §630: valor do primeiro `return` de um corpo de lambda, RECURSANDO em
     * blocos, `if`/`else`, `switch`, `try`/`catch`/`finally` e loops — a mesma
     * travessia de {@code ExpressionTyper.returnValueType} (o caminho do
     * lowering). Retorna {@code null} quando nenhum `return` é alcançado
     * (corpo void). Antes só o topo do corpo e um BlockStmt de um nível eram
     * vistos, então uma lambda com `try { return x } catch { return y }`
     * tipava VOID (SEM033 ao usar o valor).
     */
    private static Type lambdaReturnValueType(SemanticAnalyzer sa,
                                              List<StatementNode> body, SymbolTable scope) {
        for (StatementNode s : body) {
            Type t = lambdaReturnOfStatement(sa, s, scope);
            if (t != null) return t;
        }
        return null;
    }

    private static Type lambdaReturnOfStatement(SemanticAnalyzer sa, StatementNode s,
                                                SymbolTable scope) {
        if (s instanceof ReturnStmt rs) {
            return rs.value() != null ? inferType(sa, rs.value(), scope)
                    : Type.PrimitiveType.VOID;
        }
        if (s instanceof BlockStmt bs) return lambdaReturnValueType(sa, bs.statements(), scope);
        if (s instanceof IfStmt is) {
            Type t = lambdaReturnOfStatement(sa, is.thenBranch(), scope);
            if (t != null) return t;
            return is.elseBranch() != null ? lambdaReturnOfStatement(sa, is.elseBranch(), scope) : null;
        }
        if (s instanceof SwitchStmt ss) {
            for (SwitchCase sc : ss.cases()) {
                Type t = lambdaReturnValueType(sa, sc.body(), scope);
                if (t != null) return t;
            }
            return lambdaReturnValueType(sa, ss.defaultBody(), scope);
        }
        if (s instanceof TryStmt ts) {
            Type t = lambdaReturnValueType(sa, ts.tryBody(), scope);
            if (t != null) return t;
            for (CatchClause cc : ts.catchClauses()) {
                t = lambdaReturnValueType(sa, cc.body(), scope);
                if (t != null) return t;
            }
            return lambdaReturnValueType(sa, ts.finallyBody(), scope);
        }
        if (s instanceof WhileStmt ws) return lambdaReturnOfStatement(sa, ws.body(), scope);
        if (s instanceof LockStmt ls) return lambdaReturnOfStatement(sa, ls.body(), scope);
        if (s instanceof DoWhileStmt dws) return lambdaReturnOfStatement(sa, dws.body(), scope);
        if (s instanceof ForStmt fs) return lambdaReturnOfStatement(sa, fs.body(), scope);
        if (s instanceof ForInStmt fis) return lambdaReturnOfStatement(sa, fis.body(), scope);
        return null;
    }
}

