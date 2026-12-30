package dev.kof.compiler;

import java.util.List;

/**
 * Lowering do operador elvis {@code a ?: b} (issue #1108) — extraído de
 * {@code ExpressionBinaryLowerer} para o gate check_500 (a classe passou de
 * 599 linhas com a fatia do operador).
 */
final class ExpressionElvisLowerer {

    private ExpressionElvisLowerer() {}

    /**
     * Elvis operator `a ?: b` — se `a` pode ser null: avalia `a`, se != null
     * retorna `a` (curto-circuito), senao avalia e retorna `b`.
     * Para tipos nao-nullable: retorna `a` diretamente, a direita nunca e
     * avaliada.
     *
     * <p>O null-check e' um CJMP sobre o par (a, null) com dois rotulos:
     * {@code notNull} re-avalia o left e salta ao fim; {@code null} emite o
     * right (o valor fica na pilha).
     */
    static int lower(CompilerDriver driver, BinaryExpr bin, List<KofOperation> ops,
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
}
