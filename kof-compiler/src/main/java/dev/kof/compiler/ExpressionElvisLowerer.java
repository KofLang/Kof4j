package dev.kof.compiler;

import java.util.List;

/**
 * Lowering do operador elvis {@code a ?: b} (issue #1108, D-ELVIS) — extraído
 * de {@code ExpressionBinaryLowerer} para o gate check_500 (a classe passou de
 * 599 linhas com a fatia do operador).
 */
final class ExpressionElvisLowerer {

    private ExpressionElvisLowerer() {}

    /**
     * Elvis operator `a ?: b` — se `a` pode ser null: avalia `a` UMA vez num
     * temporário; se != null o resultado é o temporário, senão avalia e
     * retorna `b` (curto-circuito). Para tipos não-nullable: retorna `a`
     * diretamente, a direita nunca é avaliada.
     *
     * <p>O null-check + retorno é um if-expression sintético
     * {@code if (tmp != null) tmp else b} sobre o temporário — reusa o
     * narrowing/join/box-unbox do lowering de if-expr nos 4 alvos. O left não
     * é re-avaliado (o desugar em if-expr duplicava o nó: `f() ?: d` chamava
     * f() duas vezes; #1108 fix 30/12).
     */
    static int lower(CompilerDriver driver, BinaryExpr bin, List<KofOperation> ops,
                     String owner, int localIdx, List<IRLocalVariable> locals) {
        Type leftType = ExpressionTyper.inferExprType(driver, bin.left(), locals);
        boolean canBeNull = leftType instanceof Type.NullableType
                || leftType instanceof Type.UnknownType;

        if (!canBeNull) {
            // Tipo nao-nullable: a direita nunca e avaliada (curto-circuito).
            localIdx = ExpressionLowerer.emitExpression(driver, bin.left(), ops, owner, localIdx, locals);
            return localIdx;
        }

        int tmpIdx = Math.max(localIdx, CompilerTroolean.nextFreeLocalIndex(locals));
        String tmpName = "$kelvis" + tmpIdx;
        locals.add(new IRLocalVariable(tmpIdx, tmpName, leftType));
        localIdx = tmpIdx + 1;

        localIdx = ExpressionLowerer.emitExpression(driver, bin.left(), ops, owner, localIdx, locals);
        ops.add(new KofStoreLocal(leftType, tmpIdx));

        IdentifierExpr tmpRef = new IdentifierExpr(bin.position(), tmpName);
        BinaryExpr cond = new BinaryExpr(bin.position(), "!=", tmpRef,
                new LiteralExpr(bin.position(), ConcreteLiteralKind.NULL, "null"));
        IfExpr ie = new IfExpr(bin.position(), cond, tmpRef, bin.right());
        return ExpressionLowerer.emitExpression(driver, ie, ops, owner, localIdx, locals);
    }
}
