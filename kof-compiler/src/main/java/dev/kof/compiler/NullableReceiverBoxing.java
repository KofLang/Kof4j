package dev.kof.compiler;

/**
 * #1218 — o receiver de um {@code toString()} sobre um {@code Nullable(primitivo)}
 * ESTREITADO: o slot ja e uma caixa (Boolean/Integer/Long/Double, #278), entao
 * o lowering nao pode boxar de novo (Integer.valueOf(int) sobre um Integer na
 * pilha = VerifyError "Bad type on operand stack"). Extraido de
 * {@code ExpressionInstanceCallLowerer} pelo gate 500 (fase "split").
 */
final class NullableReceiverBoxing {

    private NullableReceiverBoxing() {}

    /** true quando o tipo CRU do receiver e um Nullable(primitivo) (slot boxed). */
    static boolean receiverWasBoxedNullablePrimitive(Type rawReceiverType) {
        return rawReceiverType instanceof Type.NullableType nt
                && nt.inner() instanceof Type.PrimitiveType;
    }

    /** true quando o box extra deve ser pulado (o receiver ja e uma referencia). */
    static boolean skipBox(Type rawReceiverType, Type narrowedReceiverType) {
        return receiverWasBoxedNullablePrimitive(rawReceiverType)
                && TypeMetrics.isPrimitiveType(narrowedReceiverType);
    }
}
