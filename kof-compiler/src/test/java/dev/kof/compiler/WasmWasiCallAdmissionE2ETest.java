package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * §1182 (01/01/2027 — ordem da mantenedora MISSÃO 1.0): o subset WASI agora
 * admite CHAMADAS com arrays/coleções na assinatura e dentro de métodos —
 * antes só o corpo de `_start` existia (`docs/bugs-and-gaps/known-bugs.md`
 * §1182). Cada face compara o stdout do wasmtime com o ORACULO JVM da MESMA
 * fonte e valida o módulo no wasm-tools oficial (o contrato do
 * WasmWasiListE2ETest: um frontend nunca tem comportamento diferente entre
 * backends).
 *
 * As cinco formas medidas como recusa em 22/11:
 * 1. helper com `Int[]` como parâmetro;
 * 2. helper com `List&lt;T&gt;` como parâmetro;
 * 3. `new Int[n]` dentro de um método;
 * 4. `listOf&lt;T&gt;()` dentro de um método;
 * 5. método `static` de classe (`B.at(3, 4)`).
 */
class WasmWasiCallAdmissionE2ETest {

    private static void requireHosts() {
        assumeTrue(WasmWasiListE2ETest.host("wasmtime") != null
                && WasmWasiListE2ETest.host("wasm-tools") != null,
                "wasm hosts absent — run scripts/provision-wasmtime.sh");
    }

    @Test
    void helpersWithArrayAndCollectionSignaturesMatchTheJvmOracle(@TempDir Path dir) throws Exception {
        // Formas 1 e 2 (+ o retorno de array, o Map/Set e o List<String>):
        // o gate de assinatura (isScalarSignature / classScalarSignature) e o
        // paramWasmType recusavam os handles; o local/retorno de ArrayType
        // não tinha slot i32 no plano de locals.
        requireHosts();
        Files.writeString(dir.resolve("Main.kf"), """
                Int pick(Int[] xs) {
                    return xs.length + xs[0]
                }
                Int sum(List<Int> xs) {
                    var s = 0
                    var i = 0
                    while (i < xs.size()) { s = s + xs.get(i); i = i + 1 }
                    return s
                }
                Int count(Map<String, Int> m) {
                    return m.size()
                }
                Int total(Set<Int> s) {
                    return s.size()
                }
                Int[] make(Int n) {
                    var a = new Int[n]
                    a[0] = 42
                    return a
                }
                String join(List<String> xs) {
                    var out = ""
                    var i = 0
                    while (i < xs.size()) { out = out + xs.get(i); i = i + 1 }
                    return out
                }
                main(String[] args) {
                    var a = new Int[3]
                    a[0] = 7
                    println(pick(a))
                    println(sum(listOf(1, 2, 3)))
                    println(count(mapOf("a", 1, "b", 2)))
                    println(total(setOf(5, 6, 7)))
                    var b = make(2)
                    println(b[0])
                    println(b.length)
                    println(join(listOf("a", "b")))
                }
                """);
        WasmWasiListE2ETest.assertListFaceMatchesJvm(dir);
    }

    @Test
    void arraysAndListsInsideMethodsMatchTheJvmOracle(@TempDir Path dir) throws Exception {
        // Formas 3 e 4: os scratches de array (wIdx/sIdx) só existiam em
        // `_start` e os runtimes de coleção só eram registrados pelo scan de
        // entries + _start — o corpo de método não alcançava `kof.listNew` nem
        // o `heapAlloc`.
        requireHosts();
        Files.writeString(dir.resolve("Main.kf"), """
                class Canvas {
                    Int paint(Int[] fb, List<Int> cmds) {
                        var a = new Int[4]
                        a[0] = cmds.size()
                        a[1] = fb.length
                        return a[0] + a[1]
                    }
                    Int tally(Int n) {
                        var xs = listOf(n, 2)
                        return xs.size()
                    }
                }
                main(String[] args) {
                    var c = Canvas()
                    var fb = new Int[3]
                    var cmds = listOf(4, 5)
                    println(c.paint(fb, cmds))
                    println(c.tally(3))
                }
                """);
        WasmWasiListE2ETest.assertListFaceMatchesJvm(dir);
    }

    @Test
    void staticClassMethodsMatchTheJvmOracle(@TempDir Path dir) throws Exception {
        // Forma 5: o método static de classe resolve pelo dono QUALIFICADO
        // ("B.at") no fecho e baixa sem receiver — antes caía em
        // "chamada 'at' nao resolvida no subset escalar da unidade 15.2".
        requireHosts();
        Files.writeString(dir.resolve("Main.kf"), """
                class B {
                    static Int at(Int i, Int j) {
                        var a = new Int[4]
                        a[0] = i + j
                        return a[0]
                    }
                    static Int first(Int[] xs) {
                        return xs[0]
                    }
                    static Int sumThree(Int n) {
                        var xs = listOf(n, n + 1, n + 2)
                        return xs.get(0) + xs.get(1) + xs.get(2)
                    }
                }
                main(String[] args) {
                    println(B.at(3, 4))
                    var a = new Int[2]
                    a[0] = 9
                    println(B.first(a))
                    println(B.sumThree(10))
                }
                """);
        WasmWasiListE2ETest.assertListFaceMatchesJvm(dir);
    }
}
