package dev.kof.compiler;

import java.util.ArrayList;
import java.util.List;

/**
 * Inferência de tipo de expressões (inferExprType) do CompilerDriver.
 * Recebe o driver como host.
 */
public final class ExpressionTyper {

    private ExpressionTyper() {}

    static Type inferExprType(CompilerDriver driver, ExpressionNode expr, List<IRLocalVariable> locals) {
        return ExprTypeMemo.infer(driver, expr, locals);
    }

    static Type inferUncached(CompilerDriver driver, ExpressionNode expr, List<IRLocalVariable> locals) {
        return qualifyBareModuleType(driver, switch (expr) {
            case LiteralExpr lit -> switch (lit.kind()) {
                case ConcreteLiteralKind.INT -> Type.PrimitiveType.INT;
                case ConcreteLiteralKind.LONG -> Type.PrimitiveType.LONG;
                case ConcreteLiteralKind.FLOAT -> Type.PrimitiveType.FLOAT;
                case ConcreteLiteralKind.DOUBLE -> Type.PrimitiveType.DOUBLE;
                case ConcreteLiteralKind.STRING -> BuiltinTypes.STRING;
                case ConcreteLiteralKind.BOOLEAN -> Type.PrimitiveType.BOOL;
                case ConcreteLiteralKind.CHAR -> Type.PrimitiveType.CHAR;
                case ConcreteLiteralKind.NULL -> Type.UnknownType.UNKNOWN;
                default -> Type.UnknownType.UNKNOWN;
            };
            case QueryDslExpr q -> new Type.ClassType("kof", "List", List.of(CompilerTypes.toType(q.entityType(), driver.currentUnit)));
            case IdentifierExpr ie -> {
                if (driver.loweringMain && "args".equals(ie.name())
                        && !locals.stream().anyMatch(lv2 -> lv2.name().equals(ie.name()))) {
                    // #397: same declared-local-wins guard as the emit path —
                    // without it the typer yielded String[] for a user-declared
                    // `args` local and the unbox/checkcast followed the wrong
                    // type (the emit's list read crashed with AIOOBE).
                    if (driver.mainArgsListField) {
                        yield KofProcess.STRING_LIST;
                    }
                    yield new Type.ArrayType(BuiltinTypes.STRING);
                }
                for (int i = locals.size() - 1; i >= 0; i--) {
                    if (locals.get(i).name().equals(ie.name())) {
                        IRLocalVariable lv = locals.get(i);
                        if (driver.boxFactory.isBoxType(lv.type())) {
                            yield driver.boxFactory.boxValueType(lv.type());
                        }
                        yield lv.type();
                    }
                }
                FieldAccessExpr outerFa = CompilerCaptures.outerField(driver, ie, locals);
                if (outerFa != null) yield inferExprType(driver, outerFa, locals);
                if ("super".equals(ie.name()) && driver.semanticAnalyzer != null
                        && !locals.isEmpty()
                        && locals.get(0).type() instanceof Type.ClassType selfType
                        && !"Object".equals(selfType.name())) {
                    // `super` NÃO é variável — é o receiver `this` tipado na
                    // SUPERCLASSE. Sem isto saía UNKNOWN, o lowerField não
                    // resolvia o campo herdado e vertia o valor num
                    // temporário Object (PUTFIELD owner "?").
                    Type sup = HierarchyResolver.superTypeOf(
                            driver.semanticAnalyzer, selfType.internalName());
                    if (sup != null) yield sup;
                }
                if (driver.semanticAnalyzer != null) {
                    // Resolve field within the current class first (via 'this'
                    // at index 0) to avoid picking a same-named field from an
                    // unrelated class — e.g. Config.entries vs MemoryLayer.entries.
                    if (!locals.isEmpty() && locals.get(0).type() instanceof Type.ClassType thisType
                            && !thisType.name().equals("Object")) {
                        SymbolTable.Symbol thisField = MemberResolver.resolveFieldInHierarchy(
                                driver.semanticAnalyzer, thisType.name(), ie.name());
                        if (thisField != null) {
                            if (thisField instanceof SymbolTable.FieldSymbol fs) yield fs.type();
                            if (thisField instanceof SymbolTable.MethodSymbol ms
                                    && ms.parameterTypes().isEmpty()) yield ms.returnType();
                        }
                    }
                    SymbolTable.Symbol sym = HierarchyResolver.resolveInOwnerOrModule(ie.name(), driver.currentLoweringOwner, driver.semanticAnalyzer);
                    if (sym != null) yield sym.type();
                    SymbolTable.ClassSymbol cls = driver.semanticAnalyzer.getClass(ie.name());
                    if (cls != null) yield cls.type();
                }
                yield Type.UnknownType.UNKNOWN;
            }
            case UnaryExpr ue -> inferExprType(driver, ue.operand(), locals);
            case BinaryExpr bin -> {
                // Left-associative chains (huge string concatenations in
                // generated UIs, editors) are iterated instead of recursed:
                // deep chains would overflow the compiler's own stack.
                java.util.List<BinaryExpr> chain = new ArrayList<>();
                ExpressionNode cursor = bin;
                while (cursor instanceof BinaryExpr be) {
                    chain.add(be);
                    cursor = be.left();
                }
                Type leftType = inferExprType(driver, cursor, locals);
                for (int ci = chain.size() - 1; ci >= 0; ci--) {
                    BinaryExpr be = chain.get(ci);
                    Type rightType = inferExprType(driver, be.right(), locals);
                    if ("+".equals(be.operator())
                            && (Type.isString(leftType) || Type.isString(rightType))) {
                        leftType = BuiltinTypes.STRING;
                        continue;
                    }
                    if ("instanceof".equals(be.operator())) {
                        leftType = Type.PrimitiveType.BOOL;
                        continue;
                    }
                    if ("as".equals(be.operator())) {
                        // "x as Tipo": o tipo alvo passa pelo toType (imports)
                        if (be.right() instanceof IdentifierExpr rie
                                && rightType instanceof Type.UnknownType) {
                            Type q = CompilerTypes.toType(rie.name(), driver.currentUnit);
                            if (!(q instanceof Type.UnknownType)) leftType = q;
                            else leftType = rightType;
                        } else {
                            leftType = rightType;
                        }
                        continue;
                    }
                    if ("?:".equals(be.operator())) {
                        leftType = SemBinaryResultTyper.inferElvisResultType(
                                driver.semanticAnalyzer, leftType, rightType, be.right());
                        continue;
                    }
                    // #462: `&&`/`||` materializam `Bool` quando NENHUM lado é
                    // nulável. D-TROOL (19/09): com um `Troolean` num dos lados
                    // o resultado é tres-estado — o lowering Kleene deixa a
                    // caixa (Boolean|null) na pilha, e o consumidor precisa
                    // acreditar no tipo certo (a regra antiga forçava `Bool` e
                    // o join de arcs boxed virava VerifyError invertido).
                    if ("&&".equals(be.operator()) || "||".equals(be.operator())) {
                        boolean anyBool = CompilerTroolean.isNullableBool(leftType)
                                || CompilerTroolean.isNullableBool(
                                        ExpressionTyper.inferExprType(driver, be.right(), locals));
                        leftType = anyBool ? new Type.NullableType(Type.PrimitiveType.BOOL)
                                : Type.PrimitiveType.BOOL;
                        continue;
                    }
                    if (TypeMetrics.isComparisonOp(be.operator())) {
                        leftType = Type.PrimitiveType.BOOL;
                        continue;
                    }
                    // aritmética promove: int/long → long etc. (o lowering
                    // usa commonNumericType; a inferência precisa casar)
                    Type rType = inferExprType(driver, be.right(), locals);
                    if (switch (be.operator()) {
                        case "+", "-", "*", "/", "%" -> true;
                        default -> false;
                    } && TypeMetrics.isNumeric(leftType) && TypeMetrics.isNumeric(rType)) {
                        leftType = TypeMetrics.commonNumericType(leftType, rType);
                        continue;
                    }
                    // §167: bitwise `& | ^` promove ao tipo comum (long se
                    // qualquer lado for long); shift `<< >> >>>` tem o tipo do
                    // operando ESQUERDO promovido (JLS 15.19). Sem isto a
                    // inferência dizia INT p/ `int & long` e o box/despacho
                    // usava Integer sobre um long → VerifyError.
                    if (switch (be.operator()) {
                        case "&", "|", "^" -> true;
                        default -> false;
                    } && TypeMetrics.isInteger(leftType) && TypeMetrics.isInteger(rType)) {
                        leftType = TypeMetrics.commonNumericType(leftType, rType);
                        continue;
                    }
                    if (switch (be.operator()) {
                        case "<<", ">>", ">>>" -> true;
                        default -> false;
                    } && TypeMetrics.isInteger(leftType) && TypeMetrics.isInteger(rType)) {
                        leftType = "long".equals(TypeMetrics.primitiveName(leftType))
                                ? Type.PrimitiveType.LONG : Type.PrimitiveType.INT;
                        continue;
                    }
                }
                yield leftType;
            }
            case MethodCallExpr mc -> {
                MethodCallExpr fieldCall = driver.semanticAnalyzer == null ? null
                        : driver.semanticAnalyzer.functionFieldCall(mc); // §820
                yield MethodCallTyper.inferType(driver, fieldCall != null ? fieldCall : mc, locals);
            }
            case NewArrayExpr na -> {
                Type elemType = CompilerTypes.toType(na.elementType(), driver.currentUnit);
                for (int i = 0; i < na.moreDims().size(); i++) {
                    elemType = new Type.ArrayType(elemType);
                }
                yield new Type.ArrayType(elemType);
            }
            case NewExpr ne -> {
                // §582: the bare-name ctor of a PACKAGED record written inside an
                // imported module's body resolved through currentUnit only — the
                // merged main unit (caller's package) does not declare the type, so
                // the owner reached the emitter BARE (NoClassDefFoundError at LOAD).
                // The analyzer-aware toType qualifies cross-module symbols.
                Type t = CompilerTypes.toType(ne.typeName(), driver.currentUnit,
                        driver.semanticAnalyzer);
                Type coll = CompilerTypes.builtinCollectionType(ne.typeName(), driver.currentUnit, driver.semanticAnalyzer);
                if (coll != null) {
                    t = coll;
                }
                if (!ne.typeArguments().isEmpty() && t instanceof Type.ClassType cts) {
                    // #585: resolução ciente do analyzer — o 2-arg podia deixar
                    // um argumento reference-type sem qualificar (internal "").
                    t = new Type.ClassType(cts.packageName(), cts.name(),
                            ne.typeArguments().stream().map(n -> CompilerTypes.toType(n,
                                    driver.currentUnit, driver.semanticAnalyzer)).toList());
                } else if (ne.typeArguments().isEmpty() && t instanceof Type.ClassType cts
                        && driver.semanticAnalyzer != null) {
                    // §713: sem args explícitos, INFERE-os — o emit constrói o
                    // tipo do NewExpr independentemente do semântico, então a
                    // inferência precisa acontecer AQUI também (senão o
                    // receptor fica com args vazios e o JVM/nativo usam Object
                    // apagado). Usa o construtor resolvido pelo semântico e os
                    // tipos inferidos dos argumentos.
                    SymbolTable.ConstructorSymbol ctor = driver.semanticAnalyzer.getResolvedConstructor(ne);
                    if (ctor != null) {
                        java.util.List<Type> argTypes = new java.util.ArrayList<>();
                        for (ExpressionNode arg : ne.arguments()) {
                            argTypes.add(driver.semanticAnalyzer.getExpressionType(arg));
                        }
                        java.util.List<Type> inferred = GenericTypeArgInference.infer(
                                driver.semanticAnalyzer.typeParamNames(cts.name()),
                                ctor.parameterTypes(), argTypes);
                        if (inferred != null) {
                            t = new Type.ClassType(cts.packageName(), cts.name(), inferred);
                        }
                    }
                }
                yield t;
            }
            case ArrayAccessExpr aa -> {
                // #882: sem a anulabilidade — o receptor ESTREITADO segue `Nullable(...)` no IR.
                Type recvType = Type.withoutNullable(inferExprType(driver, aa.receiver(), locals));
                // #152/#149: `list[i]`/`m[k]` sobre coleção = get do elemento
                // (o emit baixa p/ kof_list_get/kof_map_get — espelha aqui).
                if (BuiltinTypes.isList(recvType)) {
                    Type elem = recvType instanceof Type.ClassType ct && !ct.typeArguments().isEmpty()
                            ? ct.typeArguments().get(0) : Type.UnknownType.UNKNOWN;
                    yield elem;
                }
                if (BuiltinTypes.isMap(recvType)) {
                    Type val = recvType instanceof Type.ClassType ct && ct.typeArguments().size() > 1
                            ? ct.typeArguments().get(1) : Type.UnknownType.UNKNOWN;
                    yield val;
                }
                // #878: `arrayElementType` atravessa o `NullableType` (o local ESTREITADO de `T[]?` é `Nullable(ArrayType)`).
                yield Type.arrayElementType(recvType);
            }
            case FieldAccessExpr fa -> ExpressionFieldAccessTyper.type(driver, fa, locals);
            case LambdaExpr le -> {
                List<Type> paramTypes = new ArrayList<>();
                List<IRLocalVariable> extended = new ArrayList<>(locals);
                int pidx = 0;
                for (FormalParameterNode p : le.parameters()) {
                    // §548/#710 residual: o tipo do parâmetro precisa da MESMA
                    // qualificação que CompilerLambdaClass usa no `invoke`
                    // (sobrecarga ciente do SemanticAnalyzer → qualifyDeep).
                    // A de 2 args deixava um parâmetro `Label` (kof.ui) como
                    // ClassType("","Label") no FunctionType, então a interface
                    // sintética saía `Function1_CLabel_void.invoke(Label)` com
                    // um handle `int` na pilha → VerifyError. O valor real é o
                    // handle; os dois lados têm de concordar.
                    Type pt = CompilerTypes.toType(p.type(), driver.currentUnit, driver.semanticAnalyzer);
                    paramTypes.add(pt);
                    extended.add(new IRLocalVariable(pidx++, p.name(), pt));
                }
                Type returnType = firstReturnValueType(driver, le.body(), extended);
                if (Type.UnknownType.UNKNOWN.equals(returnType)) {
                    // A lambda whose body has no return statement is void.
                    // Without this, the synthetic invoke method is lowered with
                    // an Object return and the backends misparse the bare
                    // KofReturn (empty value stack).
                    // (closures.md §1: corpo-bloco exige return EXPLÍCITO — o
                    // implícito só vale no caminho do spawn, ver
                    // inferLambdaBodyType, GitHub #141.)
                    // A body whose only returns are `return null` still returns a value.
                    returnType = LambdaReturns.hasValueReturn(le.body())
                            ? new Type.NullableType(new Type.ClassType("java.lang", "Object", List.of()))
                            : Type.PrimitiveType.VOID;
                }
                yield new Type.FunctionType(paramTypes, returnType, driver.lambdaClassNames.get(le));
            }
            case IfExpr ie -> {
                // #870: o narrowing da CONDIÇÃO vale dentro do ramo — `if (x != null) x else 0`
                // com `x: Int?` tem os DOIS ramos `Int` (senão o join caía em Object e o
                // consumidor emitia iadd sobre a caixa: VerifyError no JVM).
                Type thenType = ExpressionBranchJoin.withNarrowing(
                        inferExprType(driver, ie.thenExpr(), locals), ie.thenExpr(), ie.condition(), true);
                Type elseType = ie.elseExpr() != null
                        ? ExpressionBranchJoin.withNarrowing(
                                inferExprType(driver, ie.elseExpr(), locals), ie.elseExpr(), ie.condition(), false)
                        : Type.UnknownType.UNKNOWN;
                if (thenType.equals(elseType)) yield thenType;
                // JVM-03 (audit 0.6.0, §673): two lambda branches of the SAME
                // signature must unify to the synthetic INTERFACE, not fall to
                // commonSupertype -> Object. A Lambda0/Lambda1 pair (different
                // concrete classNames) is NOT equal, so the join yielded Object
                // and the call site emitted a phantom invokestatic returning
                // Object -> VerifyError on load. className-less == the interface.
                Type unifiedFn = ExpressionBranchJoin.unifyLambdaBranches(thenType, elseType);
                if (unifiedFn != null) yield unifiedFn;
                if (driver.semanticAnalyzer != null) {
                    // §284-map (18/09): ramo `null` literal obriga o join a
                    // ser NULLABLE do outro lado — o commonSupertype antigo
                    // colapsava `Int`+`null` p/ `Int` (a caixa do join ficava
                    // mentindo o static type: println imprimia o ponteiro da
                    // caixa, `==` derefava inteiro — medido ifexpr-intnull).
                    var joined = HierarchyResolver.commonSupertype(driver.semanticAnalyzer, thenType, elseType);
                    yield HierarchyResolver.nullableIfNullBranch(joined, ie.thenExpr(), ie.elseExpr());
                }
                List<Type> bts = ExpressionBranchJoin.ifBranchTypes(driver, ie, locals);
                if (ExpressionBranchJoin.branchTypesDiffer(bts)) {
                    // #819: mesmo join por supertipo comum do switch-expr.
                    Type sup = ExpressionBranchJoin.joinBranchSupertype(driver, bts);
                    if (sup != null) yield sup;
                    yield new Type.ClassType("java.lang", "Object", List.of());
                }
                yield thenType;
            }            case SwitchExpr se -> {
                if (!se.cases().isEmpty()) {
                    List<Type> bts = ExpressionBranchJoin.switchBranchTypes(driver, se.cases(), se.defaultValue(),
                            inferExprType(driver, se.cases().get(0).body(), locals), locals);
                    // JVM-03 twin: all branches lambdas of the same signature ->
                    // unify to the synthetic interface (never commonSupertype ->
                    // Object, which emitted a phantom Object-returning invoke).
                    Type unifiedFn = ExpressionBranchJoin.unifyAllLambdaBranches(bts);
                    if (unifiedFn != null) yield unifiedFn;
                    // #819: join real (o ramo IfExpr já fazia; o switch caía em Object → VerifyError).
                    Type sealedJoin = HierarchyResolver.joinBranchTypes(driver.semanticAnalyzer, bts);
                    if (sealedJoin != null) yield sealedJoin;
                    if (ExpressionBranchJoin.branchTypesDiffer(bts)) {
                        // #819: irmãos de uma hierarquia selada juntam no
                        // SUPERTIPO comum — Object tornava o `areturn`
                        // VerifyError (frame digitado Object p/ retorno Out).
                        Type sup = ExpressionBranchJoin.joinBranchSupertype(driver, bts);
                        if (sup != null) yield sup;
                        yield new Type.ClassType("java.lang", "Object", List.of());
                    }
                    // §284-map: mesmo contrato nullable do if-expr.
                    var sbody = inferExprType(driver, se.cases().get(0).body(), locals);
                    yield HierarchyResolver.nullableIfNullBranch(sbody, se.cases().get(0).body(),
                            se.defaultValue() != null ? se.defaultValue() : se.cases().get(0).body());
                }
                yield se.defaultValue() != null ? inferExprType(driver, se.defaultValue(), locals)
                        : Type.UnknownType.UNKNOWN;
            }
            default -> Type.UnknownType.UNKNOWN;
        });
    }

    // §571 (KofShare control/check.kf 02/10): o tipo inferido de um local pode
    // chegar sem pacote quando vem de uma via que não qualifica (ex.: o retorno
    // de `json.decode<Record>`, cujo namespace o typer runtime não conhece). O
    // dono do getfield/invokevirtual saía `DeviceInfo` (bare) → o Main linkava
    // classe inexistente → NoClassDefFoundError no LOAD. Chokepoint único: se o
    // NOME resolve num símbolo do módulo COM pacote, o tipo apaga qualificado.
    // Classe legítima de pacote padrão (símbolo com pkg vazio, ex.: Pair do
    // harness) NÃO é tocada.
    static Type qualifyBareModuleType(CompilerDriver driver, Type t) {
        if (t == null) {
            return null;
        }
        // #733 residual: a bare module type can hide INSIDE a type argument
        // (`Map<String, DeviceInfo>`) — the §571 chokepoint qualified only the
        // outer name, so the following `get` lowered a `checkcast DeviceInfo`
        // with a bare owner and the JVM died at Main LOAD. Recurse through the
        // type-argument tree (and the nullable/array wrappers) so every
        // reference is qualified.
        if (t instanceof Type.NullableType nt) {
            Type inner = qualifyBareModuleType(driver, nt.inner());
            return inner == nt.inner() ? t : new Type.NullableType(inner);
        }
        if (t instanceof Type.ArrayType at) {
            Type comp = qualifyBareModuleType(driver, at.componentType());
            return comp == at.componentType() ? t : new Type.ArrayType(comp);
        }
        if (!(t instanceof Type.ClassType ct)) {
            return t;
        }
        Type base = t;
        if (ct.packageName().isEmpty() && ct.name().indexOf('.') < 0 && driver.semanticAnalyzer != null) {
            var cs = driver.semanticAnalyzer.getClass(ct.name());
            if (cs != null && cs.packageName() != null && !cs.packageName().isEmpty()) {
                base = new Type.ClassType(cs.packageName(), ct.name(), ct.typeArguments());
            }
        }
        Type.ClassType bct = (Type.ClassType) base;
        if (bct.typeArguments().isEmpty()) {
            return base;
        }
        boolean changed = false;
        List<Type> qualified = new ArrayList<>(bct.typeArguments().size());
        for (Type arg : bct.typeArguments()) {
            Type q = qualifyBareModuleType(driver, arg);
            if (q != arg) {
                changed = true;
            }
            qualified.add(q);
        }
        if (!changed) {
            return base;
        }
        return new Type.ClassType(bct.packageName(), bct.name(), List.copyOf(qualified));
    }

    /**
     * Ramos divergem? (issue #57 generalizada p/ §70): tipos distintos entre
     * branches de if/switch. Só dispara sobre tipos CONCRETOS (primitivo
     * não-void, classe, array, nullable destrinchado); Unknown/TypeVariable/
     * Function (lambdas!) → false = status quo (nunca quebrar o que hoje
     * verifica por acidente). Distintos → cada ramo primitivo é boxeado
     * p/ SEU PRÓPRIO boxed (sem widening: `2L` continua `Long(2)`, não
     * `Double(2.0)` — paridade com o interpretador por construção) e o
     * caller pula o pós-box (join só tem referências).
     */
    /**
     * #819: o join de braços que divergem NÃO pode ser Object quando os
     * tipos são classes com supertipo comum (ex.: subclasses irmãs de uma
     * hierarquia selada) — o frame do merge digitava Object e o `areturn`
     * virava VerifyError. Reduz via HierarchyResolver.commonSupertype;
     * null = sem join melhor (o chamador mantém o Object legado).
     */

    /**
     * true = a expressão já boxeou seus ramos primitivos in-branch (#57/§70)
     * → o caller deve PULAR o box pós-expressão (senão box duplo). Cobre
     * IfExpr e SwitchExpr heterogêneos; demais nós → false.
     */
    static boolean boxesOwnBranches(CompilerDriver driver, ExpressionNode e,
                                    List<IRLocalVariable> locals) {
        if (e instanceof IfExpr ie && ie.elseExpr() != null)
            return ExpressionBranchJoin.branchTypesDiffer(ExpressionBranchJoin.ifBranchTypes(driver, ie, locals));
        if (e instanceof SwitchExpr se)
            // §149: fallback sintético (sem default) tem o tipo do RESULTADO, não
            // o do subject — alinhado ao lowering (SwitchExprLowerer.emitSwitchExpr).
            return ExpressionBranchJoin.branchTypesDiffer(ExpressionBranchJoin.switchBranchTypes(driver, se.cases(),
                    se.defaultValue(), inferExprType(driver, se, locals), locals));
        return false;
    }

    /** Boxa o ramo se primitivo (p/ SEU boxed; JVM-only via emitErasureBox). */
    static void boxPrimitiveBranch(CompilerDriver driver, List<KofOperation> ops, Type branchT) {
        // D-NULL-INTENT: Nullable(primitivo) já É boxed em TODO target
        // (slot de `Int?` físico = Integer após #438) — boxar de novo
        // emitia Object.valueOf(Integer) (NoSuchMethodError, §294-2a).
        // isPrimitiveType olha DENTRO do Nullable, então o guard precisa
        // do teste cru: só primitivo NÃO-nullable boxa aqui.
        if (branchT instanceof Type.PrimitiveType) {
            // §284-map (18/09): no NATIVE o join também boxea — o contrato de
            // `Int?` no native passa a ser FISICAMENTE boxed (caixa MAGIC,
            // null = 0), igual ao JVM pós-#438. Os consumidores (println/==/
            // aritmética) leram via soft-unbox/kof_box_equals, que aceitam
            // caixa e null; o cru residual (funções locais, caminho antigo)
            // passa no soft. Medido: sem o box do join, `if (c) 1 else null`
            // imprimia o ponteiro da caixa (`1551450144`) e o `==` derefava
            // inteiro cru — contrato misto.
            driver.emitErasureBox(ops, branchT);
        }
    }

    /**
     * Tipo de RETORNO de uma lambda (bug 29): {@code spawn { println(x) }}
     * é void — o Handle<T> da task deve carregar T=void, não o
     * FunctionType da própria lambda. Lambda sem return é void (mesma
     * regra do caso LambdaExpr acima); lambda que retorna lambda preserva
     * a FunctionType (bug 19).
     *
     * #141: corpo-bloco de UMA expressão ({@code spawn { "ok" }}) É o
     * retorno — o MESMO contrato que a emissão já aplica em
     * {@code CompilerLambdaClass} (convert `ExpressionStmt` único em
     * `ReturnStmt` quando o tipo não é void). Sem este ramo, o typer dava
     * VOID e a conversão do lowerer (gateada em !isVoid) nunca disparava →
     * {@code Handle<Void>} e `SEM033` falso-positivo no `await`. A varredura
     * de `firstReturnValueType` só enxerga `return` EXPLÍCITO; o corpo de
     * expressão única é a borda complementar (não descreve `return`).
     */
    static Type inferLambdaBodyType(CompilerDriver driver, LambdaExpr le,
                                    List<IRLocalVariable> locals) {
        List<IRLocalVariable> extended = new ArrayList<>(locals);
        int pidx = 0;
        for (FormalParameterNode p : le.parameters()) {
            Type pt = CompilerTypes.toType(p.type(), driver.currentUnit);
            extended.add(new IRLocalVariable(pidx++, p.name(), pt));
        }
        Type t = firstReturnValueType(driver, le.body(), extended);
        if (Type.UnknownType.UNKNOWN.equals(t)
                && le.body().size() == 1
                && le.body().get(0) instanceof ExpressionStmt es) {
            Type et = inferExprType(driver, es.expression(), extended);
            if (!Type.UnknownType.UNKNOWN.equals(et) && !Type.isVoid(et)) t = et;
        }
        return Type.UnknownType.UNKNOWN.equals(t) ? Type.PrimitiveType.VOID : t;
    }

    /**
     * Tipo do PRIMEIRO `return` com valor de um corpo de statements, varrendo
     * RECURSIVAMENTE if/switch/try/loops/blocos (bug 53, GitHub #28): antes só
     * se olhava o topo do corpo, então `if (x) { return "ok" } return null`
     * tipava a lambda como VOID (o `return null` é UNKNOWN) e o backend
     * descartava o valor de sucesso — o handler web respondia 404. Não desce
     * em lambdas aninhadas (o return delas pertence a outro corpo).
     */
    private static Type firstReturnValueType(CompilerDriver driver,
                                             List<StatementNode> body,
                                             List<IRLocalVariable> locals) {
        // §176: declarações locais do próprio corpo (`var x = 1; return x`)
        // precisam entrar no escopo da varredura, senão o `return x` é UNKNOWN
        // e a lambda tipa VOID (o backend descarta o valor). Cópia mutável:
        // o escopo do chamador não pode ser poluído.
        List<IRLocalVariable> scope = new ArrayList<>(locals);
        for (StatementNode s : body) {
            if (s instanceof VarDeclStmt vds) {
                Type vt = CompilerTypes.toType(vds.type(), driver.currentUnit);
                if (("var".equals(vds.type()) || "val".equals(vds.type()))
                        && vds.initializer() != null) {
                    vt = inferExprType(driver, vds.initializer(), scope);
                }
                scope.add(new IRLocalVariable(0, vds.name(), vt));
                continue;
            }
            Type t = returnValueType(driver, s, scope);
            if (!Type.UnknownType.UNKNOWN.equals(t)) return t;
        }
        return Type.UnknownType.UNKNOWN;
    }

    private static Type returnValueType(CompilerDriver driver, StatementNode s,
                                        List<IRLocalVariable> locals) {
        if (s instanceof ReturnStmt rs) {
            return rs.value() != null ? inferExprType(driver, rs.value(), locals)
                    : Type.UnknownType.UNKNOWN;
        }
        if (s instanceof BlockStmt bs) return firstReturnValueType(driver, bs.statements(), locals);
        if (s instanceof IfStmt is) {
            Type t = returnValueType(driver, is.thenBranch(), locals);
            if (!Type.UnknownType.UNKNOWN.equals(t)) return t;
            if (is.elseBranch() != null) return returnValueType(driver, is.elseBranch(), locals);
            return Type.UnknownType.UNKNOWN;
        }
        if (s instanceof SwitchStmt ss) {
            for (SwitchCase sc : ss.cases()) {
                Type t = firstReturnValueType(driver, sc.body(), locals);
                if (!Type.UnknownType.UNKNOWN.equals(t)) return t;
            }
            return firstReturnValueType(driver, ss.defaultBody(), locals);
        }
        if (s instanceof TryStmt ts) {
            Type t = firstReturnValueType(driver, ts.tryBody(), locals);
            if (!Type.UnknownType.UNKNOWN.equals(t)) return t;
            for (CatchClause cc : ts.catchClauses()) {
                t = firstReturnValueType(driver, cc.body(), locals);
                if (!Type.UnknownType.UNKNOWN.equals(t)) return t;
            }
            return firstReturnValueType(driver, ts.finallyBody(), locals);
        }
        if (s instanceof WhileStmt ws) return returnValueType(driver, ws.body(), locals);
        if (s instanceof LockStmt ls) return returnValueType(driver, ls.body(), locals);
        if (s instanceof DoWhileStmt dws) return returnValueType(driver, dws.body(), locals);
        if (s instanceof ForStmt fs) return returnValueType(driver, fs.body(), locals);
        if (s instanceof ForInStmt fis) return returnValueType(driver, fis.body(), locals);
        return Type.UnknownType.UNKNOWN;
    }



    /**
     * True quando a cadeia de superclasses a partir de internalName é
     * inteiramente conhecida pelo SemanticAnalyzer (nenhuma classe externa
     * no caminho). Só nesse caso "método não resolvido" prova inexistência.
     */
}