package dev.kof.compiler;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * NATIVE002 — E2E riscv64 (qemu). O backend cross emite o {@code kof_main} em
 * asm (stack machine, mesma semântica do x86_64) + runtime em asm puro
 * (raw syscalls, sem C — binário estático, {@code riscv64-linux-gnu-as} +
 * {@code riscv64-linux-gnu-ld}); o binário roda em {@code qemu-riscv64}.
 *
 * Pula (assume) quando a toolchain cruzada ou o qemu não existem, como
 * {@code NativeE2ETest} faz quando o assembler nativo falta.
 */
class NativeRiscv64E2ETest implements NativeToolchainAssumptions {

    private final CompilerDriver driver = new CompilerDriver();

    private static boolean has(String... cmds) {
        for (String c : cmds) {
            // §591: prefix-aware — KOF_CROSS_PREFIX/<tool> vence quando existe
            // (cross rootless de scripts/setup-cross-toolchain.sh); senão o PATH.
            String prefix = System.getenv("KOF_CROSS_PREFIX");
            if (prefix != null && !prefix.isBlank()
                    && new java.io.File(prefix, c).canExecute()) {
                continue;
            }
            try {
                Process p = new ProcessBuilder("sh", "-c", "command -v " + c).redirectErrorStream(true).start();
                String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
                if (p.waitFor() != 0 || out.isEmpty()) return false;
            } catch (Exception e) {
                return false;
            }
        }
        return true;
    }

    /** Bridge p/ testes de outros pacotes (KofConcurrency2Test etc.):
     *  toolchain + qemu presentes para a arch ("riscv64"/"aarch64")? */
    static boolean hasToolchain(String arch) {
        return has(arch + "-linux-gnu-as", arch + "-linux-gnu-ld", "qemu-" + arch);
    }

    /** Whether a NATIVE target's artifact can be EXECUTED on THIS host:
     *  NATIVE (Linux ELF) needs Linux; the cross targets need toolchain+qemu;
     *  NATIVE_MACOS is a Mach-O artifact — it only runs on macOS (on Linux the
     *  face is skipped: the compile/link proof on Linux is covered by the
     *  macOS-specific suites, not by execution of a Mach-O binary). */
    static boolean nativeRunnableOnThisHost(Target target) {
        String os = System.getProperty("os.name", "").toLowerCase();
        return switch (target) {
            case NATIVE -> os.contains("linux");
            case NATIVE_MACOS -> os.contains("mac");
            case NATIVE_RISCV64, NATIVE_AARCH64 -> hasToolchain(target.nativeArch());
            default -> hasToolchain(target.nativeArch());
        };
    }

    /** Como {@link #hasToolchain} mas exige TAMBÉM o compilador C cross
     *  (`<arch>-linux-gnu-gcc`). #714: testes que compilam um shim C
     *  (`compileCrossLib`) precisam do `gcc`; sem ele o `hasToolchain` (só
     *  as/ld/qemu) devolvia {@code true} e o teste morria em ERROR em vez de
     *  pular. Use este guard em qualquer teste que invoque o gcc cross. */
    static boolean hasToolchainWithGcc(String arch) {
        return has(arch + "-linux-gnu-as", arch + "-linux-gnu-ld", arch + "-linux-gnu-gcc", "qemu-" + arch);
    }

    /** Roda o binário sob qemu (QEMU_LD_PREFIX do sysroot resolvido) e
     *  devolve o stdout normalizado; falha o teste em exit != 0. */
    static String runQemu(String arch, Path binFile) throws IOException {
        ProcessBuilder pb = qemu(arch, binFile);
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String output = runBounded(p, arch + " binary");
        assertEquals(0, p.exitValue(), "Exit code should be 0, output: '" + output + "'");
        return output;
    }

    /** Shared tail for cross E2E tests whose program links a shim (so the
     *  binary needs {@code LD_LIBRARY_PATH=dir}): runs {@code bin} for
     *  {@code arch} under qemu, requires exit 0 within 60s and returns the
     *  normalised stdout. This is the block that was byte-duplicated as a
     *  private {@code runQemu} in six test classes (test-architecture Fase 5
     *  ratchet). */
    static String runQemuWithLibPath(Path dir, String arch, Path bin) throws IOException, InterruptedException {
        ProcessBuilder pb = qemu(arch, bin);
        pb.environment().put("LD_LIBRARY_PATH", dir.toString());
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String o = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertTrue(p.waitFor(60, TimeUnit.SECONDS), arch + " must finish");
        assertEquals(0, p.exitValue(), arch + " exit, output: " + o);
        return o;
    }

    /** FLT001 (15/09): programas que imprimem FP linkam DINAMICAMENTE com a
     *  libc — o loader resolve-se em {@code <QEMU_LD_PREFIX>/lib/}. Escolhe o
     *  sysroot disponível (KOF_CROSS_SYSROOT > /tmp/opencode/x > sistema). */
    static ProcessBuilder qemu(String arch, Path binFile) {
        ProcessBuilder pb = new ProcessBuilder("qemu-" + arch, binFile.toString());
        String prefix = qemuPrefix(arch);
        if (prefix != null) pb.environment().put("QEMU_LD_PREFIX", prefix);
        return pb;
    }

    static String qemuPrefix(String arch) {
        // §1259 (03/12): o espelho foi para o PRODUTOR — a ordem
        // (env > sistema > staging > SUSE > kof-cross) vive em
        // NativeCrossLink.qemuPrefixFor e um espelho que não aprende
        // a convenção nova produz o falso-vermelho "loader ausente".
        return dev.kof.compiler.nat.NativeCrossLink.qemuPrefixFor(arch);
    }

    /** §418: qemu nunca sobrevive à rodada — espera bounded (180s), mata se
     *  estourar e destroy no finally; só então o temp dir pode ser removido.
     *  (O `timeout` externo SIGKILLa o grupo inteiro; aqui a rodada normal não
     *  deixa órfão nem some com o primeiro evento do inferior.) */
    static String runBounded(Process p, String what) throws IOException {
        return runBounded(p, what, 180, TimeUnit.SECONDS);
    }

    static String runBounded(Process p, String what, long timeout, TimeUnit unit) throws IOException {
        try {
            if (!p.waitFor(timeout, unit)) {
                p.destroyForcibly();
                p.waitFor(10, TimeUnit.SECONDS);
                throw new IOException(what + " não terminou em " + timeout + " " + unit
                        + " — qemu morto (§418)");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            p.destroyForcibly();
            throw new IOException("Interrupted while running " + what, e);
        } finally {
            if (p.isAlive()) p.destroyForcibly();
        }
        return new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
    }

    /** §418 (teste do harness): um filho pendurado não sobrevive à rodada —
     *  bound estourado ⇒ destroyForcibly, e o processo morre de verdade. */
    @Test
    void hangingChildIsKilledByTheBoundedWait() throws Exception {
        Process p = new ProcessBuilder("sh", "-c", "sleep 60").start();
        long t0 = System.nanoTime();
        assertThrows(IOException.class,
                () -> runBounded(p, "hanging child", 1, TimeUnit.SECONDS));
        long ms = (System.nanoTime() - t0) / 1_000_000;
        assertTrue(ms < 30_000, "deveria desistir dentro do bound, levou " + ms + "ms");
        p.waitFor(10, TimeUnit.SECONDS);
        assertFalse(p.isAlive(), "§418: o filho pendurado tem de morrer (destroyForcibly)");
    }

    /** #714 (regra 1 — teste de regressão do fix): o guarda de toolchain com
     *  gcc cruzado NUNCA lança e concorda com a sonda {@code command -v}. Era a
     *  causa-raiz do falso-vermelho: os testes de fixture C chamavam
     *  {@code ProcessBuilder("<arch>-linux-gnu-gcc")} direto com guarda só em
     *  {@link #hasToolchain} (as/ld/qemu), então num host sem o gcc cruzado o
     *  filho estourava {@code IOException} (ERROR) em vez de pular. O
     *  {@link #hasToolchainWithGcc} devolve boolean e acrescenta o {@code gcc}
     *  ao conjunto exigido. Prova: arch inexistente ⇒ false sem exceção; e para
     *  riscv64/aarch64 o resultado bate com a sonda {@code command -v} do host —
     *  true na CI (gcc presente), false num host que só tem as/ld/qemu. */
    @Test
    void gccToolchainGuardIsANonThrowingPredicateMatchingCommandProbe() {
        assertFalse(hasToolchainWithGcc("nonexistent-arch"),
                "arch inexistente deve dar false (nunca lançar)");
        for (String arch : new String[]{"riscv64", "aarch64"}) {
            boolean viaGuard = hasToolchainWithGcc(arch);
            boolean allPresent = has(arch + "-linux-gnu-as", arch + "-linux-gnu-ld",
                    arch + "-linux-gnu-gcc", "qemu-" + arch);
            assertEquals(allPresent, viaGuard,
                    arch + ": o guarda deve refletir exatamente o conjunto exigido (command -v)");
            // direcional e robusto: se falta o C cross compiler, o guarda é SEMPRE false
            if (!has(arch + "-linux-gnu-gcc")) {
                assertFalse(viaGuard, arch + ": sem o gcc cruzado o guarda não pode dar true");
            }
        }
    }

    private String runRiscv64(Path tempDir, String source) throws IOException {
        Path src = tempDir.resolve("Main.kf");
        Files.writeString(src, source);
        Path outDir = tempDir.resolve("out");
        CompilationResult result = driver.compile(src, outDir, Target.NATIVE_RISCV64);
        assertTrue(result.success(), "Compilation should succeed: " + result.diagnostics().getDiagnostics());
        Path binFile = outDir.resolve("Default/Main");
        assertTrue(Files.exists(binFile), "Binary should exist");
        ProcessBuilder pb = qemu("riscv64", binFile);
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String output = runBounded(p, "riscv64 binary");
        assertEquals(0, p.exitValue(), "Exit code should be 0, output: '" + output + "'");
        return output;
    }


    @Test
    void riscv64CollectionMethodsStdlibGolden(@TempDir Path tempDir) throws IOException {
        // #386/#382 — os 7 métodos novos no riscv64 (NativeRiscvAsmLookups0).
        // Golden = MESMA medição do oráculo JVM (CollectionMethodsStdlibE2ETest).
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, CollectionMethodsStdlibE2ETest.PROGRAM);
        assertEquals(CollectionMethodsStdlibE2ETest.GOLDEN, out,
                "riscv64 must match the JVM oracle (regra 5)");
    }

    // §444-cross — generic class + T-ARG ctor: TypeVariable não casava ramo
    // no dispatcher do valueOf (emitia nada; box cru → println_string = lixo).
    // Fix: ramo TypeVariable → kof_box_to_string (§284). Paridade R5 com o
    // x86 (NativeE2ETest.genericCtorArgPrintsLikeJvm); aarch64 herda.
    @Test
    void riscv64GenericCtorArgPrintsLikeJvm(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            class Box<T> {
                T value
                public constructor(T value) {
                    this.value = value
                }
                get(): T {
                    return this.value
                }
            }
            main() {
                var b = Box(7)
                println(b.get())
                println(b.value)
                var s = Box("hi")
                println(s.get())
                var t = Box(true)
                println(t.get())
            }
            """);
        assertEquals("7\n7\nhi\ntrue", out, "§444: riscv64 deve casar o oráculo JVM");
    }

    // #613 — record + interface genérica + default: sem o bridge de erasure
    // param-less (`T get()` → `Object get()`) o slot da vtable apontava para o
    // concreto (`Int get()` lido como Object) → SIGSEGV no x86; no cross a peça
    // compartilhada é a MESMA (NativeSymbolMangling + collectVirtualMethods),
    // então o riscv64 tem de casar o oráculo (aarch64 herda via tradutor).
    @Test
    void riscv64RecordGenericInterfaceBridge(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            interface Box<T> {
                T get()
                default String describe() {
                    return "Box: " + get()
                }
            }
            record IntBox(Int value) implements Box<Int> {
                Int get() { return value }
            }
            main() {
                println(IntBox(42).describe())
            }
            """);
        assertEquals("Box: 42", out, "#613: bridge de erasure no record (riscv64)");
    }

    // Arestas do port §359 (add_all riscv + kof_list_cmp→String_compareTo):
    // addAll em dst populado/crescente e o compare-to do sort
    // (prefixo "app"<"apple" + iguais "apple").
    @Test
    void riscv64CrossRuntimePortsEdges(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, CrossRuntimePortsE2ETest.PROGRAM);
        assertEquals(CrossRuntimePortsE2ETest.GOLDEN, out,
                "riscv64 add_all + string_compare_to edges must match the JVM oracle (regra 5)");
    }

    @Test
    void riscv64HelloWorld(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, "main() { println(\"Hello, Kof!\") }");
        assertEquals("Hello, Kof!", out);
    }

    @Test
    void riscv64ArithmeticAndLocal(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                println("Hello")
                var x = 10
                println(x + 5)
            }
            """);
        assertEquals("Hello\n15", out);
    }

    @Test
    void riscv64IfElseComparisonsAndArithmetic(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                var x = 10
                if (x > 5) {
                    println("greater")
                } else {
                    println("smaller")
                }
                var a = 7
                var b = 3
                println(a - b)
                println(a * b)
                if (a == b) { println("eq") } else { println("ne") }
            }
            """);
        assertEquals("greater\n4\n21\nne", out);
    }

    @Test
    void riscv64DivisionModuloNegative(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                println(20 / 4)
                println(17 % 5)
                println(-7)
            }
            """);
        assertEquals("5\n2\n-7", out);
    }

    @Test
    void riscv64VirtualDispatch(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            class Animal {
                speak(): String = "animal"
            }
            class Dog extends Animal {
                speak(): String = "dog"
            }
            main() {
                var a = new Dog()
                println(a.speak())
                var b = new Animal()
                println(b.speak())
            }
            """);
        assertEquals("dog\nanimal", out);
    }

    @Test
    void riscv64FieldsAndMethods(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            class User {
                String name
                greet(): String = "oi " + name
            }
            main() {
                var u = new User()
                u.name = "Mel"
                println(u.greet())
            }
            """);
        assertEquals("oi Mel", out);
    }

    @Test
    void riscv64Arrays(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                var arr = new Int[3]
                arr[0] = 10
                arr[1] = 20
                arr[2] = 30
                println(arr[0] + arr[1] + arr[2])
                println(arr.length)
            }
            """);
        assertEquals("60\n3", out);
    }

    @Test
    void riscv64MultiDimArray(@TempDir Path tempDir) throws IOException {
        // §113 faces riscv: kof_multi_alloc recursivo (fatia B37). Golden =
        // oracle JVM medido (mesmo programa da célula array2d da matriz).
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                var m = new Int[2][3]
                println(m.length)
                println(m[1].length)
                println(m[0][2])
                m[1][2] = 7
                println(m[1][2])
                var c = new Int[2][2][2]
                println(c.length)
                println(c[0][1].length)
                c[1][0][1] = 9
                println(c[1][0][1])
                println(c[0][0][0])
            }
            """);
        assertEquals("2\n3\n0\n7\n2\n2\n9\n0", out);
    }

    @Test
    void riscv64List(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                var l = listOf(1, 2, 3)
                l.add(4)
                println(l.size)
                println(l.get(2))
            }
            """);
        assertEquals("4\n3", out);
    }

    @Test
    void riscv64SwitchInt(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                var x = 2
                switch (x) {
                    case 1: println("um")
                    case 2: println("dois")
                    default: println("outro")
                }
            }
            """);
        assertEquals("dois", out);
    }

    @Test
    void riscv64TryCatchThrow(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                try {
                    throw "boom"
                } catch (String e) {
                    println("caught: " + e)
                }
                println("done")
            }
            """);
        assertEquals("caught: boom\ndone", out);
    }

    @Test
    void riscv64PatternMatching(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                var x: Object = "hello"
                switch (x) {
                    case String s:
                        println("str:" + s)
                    default:
                        println("other")
                }
                var a: Object = "world"
                if (a instanceof String) {
                    println("is string")
                }
                var b: Object = "test" as String
                println(b)
            }
            """);
        assertEquals("str:hello\nis string\ntest", out);
    }

    @Test
    void riscv64SwitchExpression(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            record Point(Int x, Int y)
            main() {
                var op = "GET"
                var r = switch (op) {
                    case "GET" -> "buscar"
                    case "POST" -> "criar"
                    default -> "x"
                }
                println(r)
                var p = Point(3, 4)
                var s = switch (p) {
                    case Point(var x, var y) -> "pt:" + x + "," + y
                    default -> "other"
                }
                println(s)
            }
            """);
        assertEquals("buscar\npt:3,4", out);
    }

    @Test
    void riscv64JsonEncode(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            record Pessoa(String nome, Int idade)
            main() {
                var p = Pessoa("Ana", 30)
                println(json.encode(p))
                var q = Pessoa("a\\"b", 1)
                println(json.encode(q))
            }
            """);
        assertEquals("{\"nome\":\"Ana\",\"idade\":30}\n{\"nome\":\"a\\\"b\",\"idade\":1}", out);
    }

    @Test
    void riscv64JsonEncodeDecodeLists(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                println(json.encode(listOf(1, 2, 3)))
                println(json.encode(listOf("a", "b")))
                var li = json.decode<List<Int>>("[1, 2, 3]")
                println(li.size())
                println(li.get(2))
                var ls = json.decode<List<String>>("[\\"x\\", \\"y\\"]")
                println(ls.get(1))
            }
            """);
        assertEquals("[1,2,3]\n[\"a\",\"b\"]\n3\n3\ny", out);
    }

    @Test
    void riscv64StringMethods(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                var s = "Hello, Kof"
                println(s.length)
                println(s.substring(7))
                println(s.contains("Kof"))
                println(s.startsWith("He"))
                println(s.charAt(0))
            }
            """);
        // 19/09 (#259/N2, §333): `72` -> `H` — `Char` imprime o CARÁTER
        // (§216/D-PRINT); o cross ainda imprimia codepoint.
        assertEquals("10\nKof\ntrue\ntrue\nH", out);
    }

    @Test
    void riscv64Recursion(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            Int fib(Int n) {
                if (n < 2) { return n }
                return fib(n - 1) + fib(n - 2)
            }
            main() {
                println(fib(10))
            }
            """);
        assertEquals("55", out);
    }

    // NATIVE002-stdlib: http.get/post/status riscv64 (asm puro, syscalls
    // asm-generic). qemu user-mode executa sockets na pilha do host, então
    // 127.0.0.1 alcança o ServerSocket abaixo.
    @Test
    void riscv64HttpGetPostStatus(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        int port = startHttpServer();
        String out = runRiscv64(tempDir, """
            main() {
                println(http.get("http://127.0.0.1:%d/hello"))
                println(http.status("http://127.0.0.1:%d/hello"))
                println(http.post("http://127.0.0.1:%d/echo", "abc"))
            }
            """.formatted(port, port, port));
        assertEquals("Hello from Kof\n200\ngot:abc", out);
    }

    // NATIVE002-stdlib: spawn/await riscv64 (clone+futex, asm puro). qemu
    // user-mode roda threads de verdade; await sincroniza via futex no done.
    @Test
    void riscv64SpawnAwait(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            Int work(Int n) { return n * 2 }
            main() {
                val r = spawn work(21)
                println(await r)
            }
            """);
        assertEquals("42", out);
    }

    @Test
    void riscv64SpawnFireAndForgetJoins(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                println("inicio")
                spawn { println("bg") }
                println("fim")
            }
            """);
        var lines = List.of(out.split("\n"));
        assertTrue(lines.contains("inicio"), "inicio primeiro: " + lines);
        assertTrue(lines.contains("bg"), "join implícito espera o worker: " + lines);
        assertTrue(lines.contains("fim"), "main não bloqueia no spawn: " + lines);
    }

    // §545: um worker de `spawn` que chama um `extern` precisa de `tp` válido
    // (TLS da libc). Antes do fix o clone cru começava com tls=0 → SIGSEGV no
    // primeiro acesso TLS/PLT (`-1888(tp)`). Regressão: sem fallback, worker
    // chama abs() e o resultado dobra. aarch64 tem o gêmeo em NativeAarch64.
    @Test
    void riscv64SpawnExtern(@TempDir Path tempDir) throws IOException {
        // §1288 (#1172, o conserto (c)): o extern chamado de um WORKER do
        // spawn nos cruz é RECUSADO em compile-time (CONC0xx) — o caminho de
        // IO do glibc em workers de clone cru é o corruptor medido. A face
        // honesta pós-restrição: a RECUSA É o comportamento correto (o
        // Programa antigo pendurava/corrompia no runtime).
        assumeNativeRiscv64();
        Path src = tempDir.resolve("spawn-extern.kf");
        Files.writeString(src, """
            extern "libc.so.6" abs(Int x): Int
            main() {
                val r = spawn { return abs(-5) + abs(3) }
                println(await r)
            }
            """);
        CompilationResult r = driver.compile(src, tempDir.resolve("out"),
                Target.NATIVE_RISCV64);
        assertFalse(r.success(),
                "the extern-in-spawn-worker call must be refused on riscv64 (CONC0xx)");
        assertTrue(r.diagnostics().getDiagnostics().toString().contains("CONC0xx"));
    }

    // NATIVE002-stdlib: métodos String riscv64 (trim/toUpper/toLowerCase/
    // replace char+String/lastIndexOf/equalsIgnoreCase/split) — antes
    // quebriam no link com undefined reference (R6: nunca silencioso).
    @Test
    void riscv64StringTrimCaseReplaceSplit(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                println("  hi  ".trim().length)
                println("abc".toUpperCase())
                println("ABC".toLowerCase())
                println("a_b_c".replace('_', '-'))
                println("hello".replace("l", "L"))
                println("banana".lastIndexOf("na"))
                println("Hello".equalsIgnoreCase("hELLO"))
                var parts = "a,b,c".split(",")
                println(parts.length)
                println(parts[1])
            }
            """);
        assertEquals("2\nABC\nabc\na-b-c\nheLLo\n4\ntrue\n3\nb", out);
    }

    // NATIVE002-stdlib: time.now() real (clock_gettime=113) — antes era stub
    // `li a0,0` que quebrava o TTL do cache e time.now() silenciosamente (R6).
    @Test
    void riscv64TimeNow(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                var t = time.now()
                println(t > 1000000000000)
            }
            """);
        assertEquals("true", out);
    }

    // NATIVE002-stdlib: cache real (set/get/ttl) + println(null) → "null".
    // O scan loop usava t2/t3 (caller-saved) através de kof_string_equals →
    // bounds quebrados → segfault. Agora usa ponteiro-fim salvo no frame.
    @Test
    void riscv64Cache(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                cache.set("name", "Mel")
                println(cache.get("name"))
                println(cache.get("missing"))
                cache.set("t", "x", 1)
                println(cache.ttl("t") >= 0 && cache.ttl("t") <= 1)
            }
            """);
        assertEquals("Mel\nnull\ntrue", out);
    }

    // NATIVE002-stdlib: "42".toInt() — o loop derefava o VALOR do char
    // (lbu t0,24(s0) → 0x34) como endereço → SIGSEGV silencioso.
    @Test
    void riscv64StringToInt(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                println("42".toInt())
                println("-7".toInt())
                println("0".toInt())
                try { println("abc".toInt()); println("S1") } catch (String e) { println("T1") }
                try { println("12a34".toInt()); println("S2") } catch (String e) { println("T2") }
                println(" -42 ".toInt())
                println("+7".toInt())
                println("-2147483648".toInt())
                try { println("2147483648".toInt()); println("S3") } catch (String e) { println("T3") }
                try { println("999999999999".toInt()); println("S4") } catch (String e) { println("T4") }
                println("1234567890".toLong())
                println("-9223372036854775807".toLong())
                try { println("9223372036854775808".toLong()); println("S5") } catch (String e) { println("T5") }
                var v = "-9223372036854775808".toLong()
                println(v < 0)
                println(("0".toLong()) == 0)
                println(v)
            }
            """);
        assertEquals("42\n-7\n0\nT1\nT2\n-42\n7\n-2147483648\nT3\nT4\n1234567890\n-9223372036854775807\nT5\ntrue\ntrue\n-9223372036854775808", out);
    }

    // NATIVE002-stdlib: Map/Set no cross (port linear-scan do x86_64) —
    // antes mapOf/setOf quebravam no link (undefined reference).
    @Test
    void riscv64MapSet(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                var m = mapOf()
                m.put("a", 1)
                m.put("b", 2)
                println(m.get("a"))
                println(m.size())
                println(m.contains("b"))
                println(m.remove("a"))
                println(m.size())
                println(m.keys().size())
                var s = setOf("x", "x", "y")
                println(s.size())
                println(s.contains("y"))
                println(s.contains("z"))
                println(s.remove("x"))
                println(s.size())
            }
            """);
        assertEquals("1\n2\ntrue\n1\n1\n1\n2\ntrue\nfalse\ntrue\n1", out);
    }

    // §123/§126 faces CROSS: tag de chave no header do map (off 40) precisa
    // valer em riscv64 também (o emissor `NativeRiscvCrossOps.java:270-294`
    // escreve `li t0,<tag>; sw t0,40(a0)` — espelho do x86). Cobre os dois
    // casos que o `riscv64MapSet` (só String-key, default tag=1) NÃO toca:
    // (a) chave INT → tag=0 raw-cmp (senão o scan deref um Int cru = SIGSEGV);
    // (b) chave de TIPO ERRADO (String-arg num map Int / Int-arg num map
    // String) → miss seguro (null como o JVM), nunca SIGSEGV nem lixo.
    // Golden = oracle JVM medido 12/09; 18/09 §284-map/§304: o ultimo miss
    // passou de `0` p/ `null` (contrato V? com caixa real — 4-alvos identicos).
    @Test
    void riscv64MapKeyTagCross(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                var m = mapOf(1, "a", 2, "b")
                println(m.get(1))
                println(m.get("x"))
                println(m.contains(2))
                println(m.get(99))
                var s = setOf("a", "b")
                println(s.contains(5))
                println(s.contains("a"))
                var n = mapOf("k", 7)
                println(n.get(5))
                println(n.get("k"))
            }
            """);
        assertEquals("a\nnull\ntrue\nnull\nfalse\ntrue\nnull\n7", out);
    }

    // NATIVE002-stdlib: higher-order (map/filter/reduce) no cross — closure
    // ABI igual mq (a0=fn, a1..=args, invoke via vtable[0]).
    @Test
    void riscv64HigherOrder(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                var l = listOf(1, 2, 3)
                var d = l.map((x: Int) -> x * 2)
                println(d.get(2))
                var f = l.filter((x: Int) -> x > 1)
                println(f.size)
                println(l.reduce((a: Int, b: Int) -> a + b, 0))
            }
            """);
        assertEquals("6\n2\n6", out);
    }

    // NATIVE002-stdlib: json.decode<Int> escalar no cross (antes: undefined
    // reference a kof_json_decode_int — só o _int_list existia).
    @Test
    void riscv64JsonDecodeInt(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                println(json.decode<Int>("42"))
                println(json.decode<Int>("-7"))
                println(json.decode<Int>("  99  "))
                println(json.decode<Bool>("false"))
                println(json.decode<Bool>("  true"))
                println(json.decode<String>("\\"oi\\""))
                println(json.decode<Long>("-123"))
            }
            """);
        assertEquals("42\n-7\n99\nfalse\ntrue\noi\n-123", out);
    }

    // NATIVE002-stdlib: metrics() com linhas "# TYPE" no cross (paridade
    // exata com JVM/x86_64 — antes o riscv omitia o TYPE e o tradutor
    // quebrava .asciz "# TYPE " ao stripar '#' como comentário).
    @Test
    void riscv64MetricsParity(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                observability.counter("req")
                observability.increment("req", 3)
                observability.gauge("temp", 42)
                println(observability.metrics())
            }
            """);
        assertEquals("# TYPE req counter\nreq 4\n# TYPE temp gauge\ntemp 42", out);
    }

    // NATIVE002-stdlib: time.sleep real (nanosleep 101) — antes era stub
    // `ret` (não dormia; R6). Pré-requisito do scheduler.
    @Test
    void riscv64TimeSleep(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                var t0 = time.now()
                time.sleep(300)
                println(time.now() - t0 >= 280)
            }
            """);
        assertEquals("true", out);
    }

    private static int startHttpServer() throws IOException {
        java.net.ServerSocket ss = new java.net.ServerSocket(0);
        int port = ss.getLocalPort();
        Thread t = new Thread(() -> {
            while (true) {
                try (java.net.Socket s = ss.accept();
                        java.io.BufferedReader in = new java.io.BufferedReader(
                                new java.io.InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8))) {
                    String line = in.readLine();
                    if (line == null) continue;
                    String method = line.split(" ")[0];
                    int cl = 0;
                    String h;
                    while ((h = in.readLine()) != null && !h.isEmpty()) {
                        if (h.toLowerCase().startsWith("content-length:")) {
                            // Header comes from the socket (untrusted input): a malformed
                            // Content-Length must not kill the server thread — treat as absent.
                            try {
                                cl = Integer.parseInt(h.substring(15).trim());
                            } catch (NumberFormatException ignored) {
                                // fall through: cl stays 0
                            }
                        }
                    }
                    String body = "Hello from Kof";
                    if (method.equals("POST")) {
                        char[] buf = new char[cl];
                        int off = 0;
                        while (off < cl) {
                            int r = in.read(buf, off, cl - off);
                            if (r < 0) break;
                            off += r;
                        }
                        body = "got:" + new String(buf, 0, off);
                    }
                    String resp = "HTTP/1.1 200 OK\r\nContent-Length: " + body.length()
                            + "\r\nConnection: close\r\n\r\n" + body;
                    s.getOutputStream().write(resp.getBytes(StandardCharsets.UTF_8));
                    s.getOutputStream().flush();
                } catch (IOException e) {
                    return;
                }
            }
        });
        t.setDaemon(true);
        t.start();
        return port;
    }
    // NATIVE002-stdlib (residual R6, 10/09): paridade cross do CORE S1/S2/S4/S3b
    // (math/strings/encoding/uuid) — antes SO os 3 targets da ConformanceMatrix
    // (JVM/x86/JS); riscv/aarch tinham fatias (B7/B8 math, encoding, uuid.v4) sem
    // CI de execucao. 18 vetores golden JVM-medidos 10/09 — divergencia silente
    // (tipo do bug 88) fica travada nos 2 qemu.
    @Test
    void riscv64StdlibCore(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
main() {
    println(math.clamp(15, 1, 10))
    println(math.clamp(-5, 1, 10))
    println(math.sign(-7))
    println(math.sign(0))
    println(math.abs(-9))
    println(math.isEven(4))
    println(math.isOdd(4))
    println(math.min(3, 8))
    println(math.max(3, 8))
    println(strings.isAlpha("abc"))
    println(strings.isAlpha("a1"))
    println(strings.isNumeric("12"))
    println(strings.count("ababa", "ba"))
    var h = encoding.hexEncode("Hi")
    println(h)
    println(encoding.hexDecode(h))
    println(encoding.base64Encode("Hi"))
    println(encoding.base64Decode(encoding.base64Encode("Hi")))
    var u = uuid.v4()
    println(uuid.isUuid(u))
    println(uuid.isUuid("nope"))
}
            """);
        assertEquals("10\n1\n-1\n0\n9\ntrue\nfalse\n3\n8\ntrue\nfalse\ntrue\n2\n4869\nHi\nSGk=\nHi\ntrue\nfalse", out);
    }




    // NATIVE002-stdlib (residual R6, 10/09, parte 2): validacao BR/rede +
    // Luhn + IPv6/domain + escape/unescape/whitespace + net + time nos 2
    // qemu — fatias B12/B15/B16/B17/B20/B21 rodavam sem CI de execucao;
    // divergência silente cross (classe do bug 88) agora travada. Golden
    // medido no JVM — idêntico x86/riscv/aarch 10/09 (26 vetores).
    @Test
    void riscv64StdlibValidationNetTime(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
main() {
    println(validation.isCpf("529.982.247-25"))
    println(validation.isCpf("111.111.111-11"))
    println(validation.isCnpj("11.222.333/0001-81"))
    println(validation.isCep("0131010"))
    println(validation.isPis("123.4567.890-0"))
    println(validation.isIpv4("192.168.0.1"))
    println(validation.isIpv4("256.1.1.1"))
    println(validation.isMac("00:1A:2B:3C:4D:5E"))
    println(validation.isPort(443))
    println(validation.isPort(65536))
    println(validation.isCreditCard("4111111111111111"))
    println(validation.isCreditCard("4111111111111112"))
    println(validation.isIpv6("::1"))
    println(validation.isIpv6("1::2::3"))
    println(validation.isDomain("example.com"))
    println(validation.isDomain("-bad.com"))
    println(strings.escapeHtml("a<b>&\\"'c"))
    println(strings.unescapeHtml("caf&#233;"))
    println(strings.removeWhitespace("  a\\tb  ") + "|" + strings.normalizeWhitespace("  a   b  "))
    var u = "https://user:pw@host.io:8443/p?q#f"
    println(net.scheme(u) + "|" + net.host(u) + "|" + net.port(u) + "|" + net.path(u))
    println(net.queryEncode("a b&c=1"))
    println(time.isLeapYear(2000))
    println(time.isLeapYear(1900))
    println(time.daysInMonth(2024, 2))
    println(time.dayOfWeek(1970, 1, 1))
    println(time.daysBetween(2024, 1, 1, 2024, 3, 1))
}
            """);
        assertEquals("true\nfalse\ntrue\nfalse\ntrue\ntrue\nfalse\ntrue\ntrue\nfalse\ntrue\nfalse\ntrue\nfalse\ntrue\nfalse\na&lt;b&gt;&amp;&quot;&#39;c\ncafé\nab|a b\nhttps|host.io|8443|/p\na%20b%26c%3D1\ntrue\nfalse\n29\n4\n60", out);
    }

    @Test
    void nativeStringLengthAndCharAtUtf16(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        // bug 43 cross (faces 1/3): length/charAt em code units UTF-16
        // (port das faces x86 — MESMO golden do JVM medido na sessão).
        String out = runRiscv64(tempDir, """
                main() {
                    println("caf\\u00e9".length)
                    println("caf\\u00e9".charAt(3))
                    println("a\\u00e9\\u00e8".length)
                    println("a\\u00e9\\u00e8".charAt(1))
                    println("a\\u00e9\\u00e8".charAt(2))
                    println("a\\u20ac".length)
                    println("a\\u20ac".charAt(1))
                    println("a\\uD83D\\uDE00b".length)
                    println("a\\uD83D\\uDE00b".charAt(1) as Int)
                    println("a\\uD83D\\uDE00b".charAt(2) as Int)
                    println("a\\uD83D\\uDE00b".charAt(3))
                }
                """);
        // Golden atualizado 19/09 (#259/N2, §333): idem NativeAarch64E2ETest —
        // o de 11/09 é PRÉ-D-PRINT (§216: `Char` imprime o CARÁTER) e o x86 já
        // usa o formato novo com `as Int` nos surrogates soltos.
        assertEquals("4\né\n3\né\nè\n2\n€\n4\n55357\n56832\nb", out);
    }

    @Test
    void nativeStringSubstringIndexOfUtf16(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        // bug 43 cross (estágio 2): substring/indexOf/lastIndexOf em code
        // units UTF-16 — golden JVM MEDIDO (B34, trampolins p/ kof_su_*).
        String out = runRiscv64(tempDir, """
                main() {
                    println("caf\\u00e9".substring(0, 3).length)
                    println("\\u00e9abc".indexOf("a"))
                    println("\\u00e9abc".indexOf("bc"))
                    println("caf\\u00e9".indexOf(""))
                    println("\\u00e9x\\u00e9".lastIndexOf("\\u00e9"))
                    println("caf\\u00e9x".indexOf("x"))
                    println("ab\\u00e9cd".substring(1, 3) + "|")
                    println("ab\\u00e9cd".substring(3) + "|")
                    println("a\\uD83D\\uDE00b".substring(1, 3) + "|")
                    println("a\\uD83D\\uDE00b".substring(3))
                    println("a\\uD83D\\uDE00b".indexOf("b"))
                    println("a\\uD83D\\uDE00b".lastIndexOf(""))
                    println("\\u20acx\\u20ac".lastIndexOf("\\u20ac"))
                    println("caf\\u00e9".substring(2, 4) + "|")
                }
                """);
        assertEquals("3\n1\n2\n0\n2\n4\nbé|\ncd|\n😀|\nb\n3\n4\n2\nfé|", out);
    }

    @Test
    void nativeStringCompareToAndHashCodeUtf16(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        // bug 97 cross: compareTo/hashCode em code units UTF-16 (port do x86,
        // MESMOS 11 vetores golden do NativeE2ETest) — riscv64.
        String out = runRiscv64(tempDir, """
                main() {
                    println("ab".compareTo("aX"))
                    println("a\\u00e9".compareTo("a"))
                    println("abc".compareTo("abd"))
                    println("ab".compareTo("abc"))
                    println("\\uD83D\\uDE00".compareTo("a"))
                    println("a\\uD83D\\uDE00".compareTo("a\\uFFFD"))
                    println("a\\uFFFD".compareTo("a\\uD83D\\uDE00"))
                    println("abc".hashCode())
                    println("a\\u00e9".hashCode())
                    println("\\uD83D\\uDE00".hashCode())
                    println("".hashCode())
                }
                """);
        assertEquals("10\n1\n-1\n-1\n55260\n-10176\n10176\n96354\n3240\n1772899\n0", out);
    }
    @Test
    void nativeTimeAddDaysDiffDaysIso(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        // STDLIB S7c-1 (TIME002 fechado 11/09): addDays/diffDays em data ISO
        // riscv64/aarch64 — fatia B35 + tradutor. Golden stdtime2 (matriz) +
        // 3 vetores extras (overflow 9999 / borrow 0001 / fim de ano bissexto
        // de século não-bissexto) verificados byte-a-byte sob qemu vs JVM.
        String out = runRiscv64(tempDir, """
                main() {
                    println(time.addDays("2024-02-28", 1))
                    println(time.addDays("2023-02-28", 1))
                    println(time.addDays("2024-12-31", 1))
                    println(time.addDays("2024-01-01", -1))
                    println(time.addDays("2024-02-30", 1))
                    println(time.addDays("garbage", 1))
                    println(time.diffDays("2024-01-01", "2024-03-01"))
                    println(time.diffDays("2024-03-01", "2024-01-01"))
                    println(time.diffDays("x", "y"))
                    println(time.addDays("0999-12-31", 1))
                    println(time.addDays("0001-01-01", -1))
                    println(time.addDays("1700-02-28", 1))
                    println(time.addDays("9999-12-31", 1))
                    println(time.addDays("2000-02-29", -365))
                    println(time.addDays("2024-03-01", -1))
                    println(time.diffDays("2024-02-29", "2024-03-01"))
                    println(time.diffDays("1999-12-31", "2000-01-01"))
                    println(time.diffDays("", "2024-01-01"))
                }
                """);
        assertEquals("2024-02-29\n2023-03-01\n2025-01-01\n2023-12-31\n\n\n60\n-60\n0"
                + "\n1000-01-01\n\n1700-03-01\n\n1999-03-01\n2024-02-29"
                + "\n1\n1\n0", out);
    }
    @Test
    void nativeMathDoubleSeries(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        // STDLIB S1b/S1b.1 (MATH001 fechado 11/09): escalares Double puros
        // kof.math (sqrt/lerp/percentage/isInteger/isDecimal) riscv64/aarch64
        // — fatia B36 (bits crus via a0..aN, fsqrt.d/fcvt/feq cobertos no
        // tradutor). Golden = oracle JVM MEDIDO (KofMathTest SQRT_SRC+DBL_SRC;
        // inclui NaN `!=` — exige o fix da maquina NE cross `feq+seqz`).
        String out = runRiscv64(tempDir, """
                main() {
                    println(math.sqrt(4.0) == 2.0)
                    println(math.sqrt(9.0) == 3.0)
                    println(math.sqrt(2.25) == 1.5)
                    println(math.sqrt(0.0) == 0.0)
                    println(math.sqrt(-1.0) == -1.0)
                    println(math.sqrt(-1.0) != math.sqrt(-1.0))
                    println(math.lerp(0.0, 10.0, 0.5) == 5.0)
                    println(math.lerp(-4.0, 4.0, 0.75) == 2.0)
                    println(math.percentage(3.0, 4.0) == 75.0)
                    println(math.percentage(0.0, 0.0) != math.percentage(0.0, 0.0))
                    println(math.isInteger(4.0))
                    println(math.isInteger(4.5) == false)
                    println(math.isInteger(-3.0))
                    println(math.isInteger(0.0))
                    println(math.isInteger(1e20))
                    println(math.isInteger(-0.5) == false)
                    println(math.isDecimal(4.5))
                    println(math.isDecimal(4.0) == false)
                    println(math.isInteger(1.0 / 0.0) == false)
                    println(math.isDecimal(1.0 / 0.0))
                }
                """);
        assertEquals("true\ntrue\ntrue\ntrue\nfalse\ntrue\ntrue\ntrue\ntrue\ntrue"
                + "\ntrue\ntrue\ntrue\ntrue\ntrue\ntrue\ntrue\ntrue\ntrue\ntrue", out);
    }

    @Test
    void nativeCollectionPrintMatchesJvmGolden(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        // §107-cross (fatia B39): println(<coleção>) imprimia LIXO de ponteiro
        // (`@` medido no qemu antes do fix) — o valueOf cross não tinha ramo
        // List/Map/Set e caía em kof_println_string sobre o ponteiro cru. Os
        // helpers riscv kof_{list,set,map}_to_string espelham o x86. Double/
        // Float (tags 4/5) entraram em 15/09 (FLT001 fechado — slice B45).
        // 19/09 face (4) do multiarch: a linha aninhada ganhou print REAL via
        // descritor recursivo (.rodata emitido no call-site, NativePrint-
        // Descriptors) — MESMA gramática/ABI do x86 (face (3)); o `?` sobrevive
        // só p/ tipo sem como (Object sem vtable, cap 64B).
        String out = runRiscv64(tempDir, """
                main() {
                    println(listOf(1, 2, 3))
                    println(setOf(1, 2))
                    println(mapOf("k", 9))
                    println(listOf("a", "b"))
                    println(listOf(true, false))
                    println(listOf(100000000000L, 2L))
                    println(listOf('a', 'b'))
                    println(listOf())
                    println(listOf(listOf(1), listOf(2)))
                    println(mapOf("a", 1, "b", 2))
                    println(listOf(1.5, 2.0))
                    println(listOf(1.5f, 2.5f))
                }
                """);
        assertEquals("[1, 2, 3]\n[1, 2]\n{k=9}\n[a, b]\n[true, false]\n"
                + "[100000000000, 2]\n[97, 98]\n[]\n[[1], [2]]\n{a=1, b=2}\n"
                + "[1.5, 2.0]\n[1.5, 2.5]", out);
    }

    @Test
    void nativeArrayPrintMatchesJvmGolden(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        // §388-B-cross (voto da mantenedora 21/09): println de array CRU usa o
        // formato de container da casa ([65, 66]) — kof_array_to_string riscv
        // espelha o x86 (bloco [len@16][esz@20][data@24], slot de 8B, mesma
        // gramática de descritor; aninhado = tag 11). Antes: "A" (elem[0]
        // como char) no x86 — paridade reversa medida do §388-B.
        String out = runRiscv64(tempDir, """
                main() {
                    val b = new Int[2]
                    b[0] = 65
                    b[1] = 66
                    println(b)
                    val n = new Int[1][2]
                    n[0][0] = 65
                    n[0][1] = 66
                    println(n)
                    val e = new Int[0]
                    println(e)
                    val s = new String[1]
                    s[0] = "x"
                    println(s)
                    val l = new Long[2]
                    l[0] = 100000000000L
                    l[1] = 2
                    println(l)
                    val t = new Bool[2]
                    t[0] = true
                    t[1] = false
                    println(t)
                }
                """);
        assertEquals("[65, 66]\n[[65, 66]]\n[]\n[x]\n[100000000000, 2]\n[true, false]", out);
    }

    @Test
    void nativeCollectionPrintRecordNestedMatchesJvmGolden(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        // §107 record/nested (face (4), 19/09): elementos que são RECORDS,
        // LISTs/SETs/MAPs aninhados — o descritor recursivo (.rodata emitido
        // no call-site) manda o helper chamar a vtable toString (ramo 8,
        // jalr) e recursão de container com ponteiro de nó filho (9/10).
        // Golden = o MESMO programa x86 (NativeE2ETest.execCollectionPrint-
        // RecordNestedJvmGolden) — paridade nas 3 arcos.
        String out = runRiscv64(tempDir, """
                record Point(Int x, Int y)
                main() {
                    println(listOf(Point(1, 2)))
                    println(listOf(listOf(1, 2), listOf(3)))
                    println(mapOf("k", Point(7, 8)))
                    println(setOf(listOf(1)))
                    println(listOf(mapOf("a", 1)))
                    println(listOf(listOf(listOf(4))))
                    println("rec:" + Point(5, 6))
                    println(Point(3, 4))
                }
                """);
        assertEquals("[Point[x=1, y=2]]\n[[1, 2], [3]]\n{k=Point[x=7, y=8]}\n[[1]]\n"
                + "[{a=1}]\n[[[4]]]\nrec:Point[x=5, y=6]\nPoint[x=3, y=4]", out);
    }

    @Test
    void nativePrintNullRecordMatchesJvmGolden(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        // §396-cross: println CRU de record NULL (T?-API) e String? deve
        // imprimir "null" — no x86 o 8(%rax) da vtable SIGSEGVava; o guard do
        // call-site riscv vale tambem p/ o path nao-SIGSEGV nativo do riscv.
        // Golden = MESMO programa do pin x86 (NativeE2ETest).
        String out = runRiscv64(tempDir, """
                record Point(Int x, Int y)
                Point? nope() {
                    return null
                }
                String? noString() {
                    return null
                }
                main() {
                    println(nope())
                    println(noString())
                    println(Point(1, 2))
                }
                """);
        assertEquals("null\nnull\nPoint[x=1, y=2]", out);
    }

    @Test
    void nativeValueOfDoubleFloatMatchesJvmGolden(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        // FLT001 (fechado 15/09): Double/Float -> String no cross via libc
        // (snprintf/strtod, link dinâmico sob demanda). Golden = Double.toString
        // /Float.toString do JVM (decimal MAIS CURTO que faz round-trip, limiar
        // científico do Java, NaN/±Inf normalizados). O binário passa a linkar
        // DINAMICAMENTE (needsLibc detecta `call snprintf`).
        String out = runRiscv64(tempDir, """
                main() {
                    println(1.7)
                    println(3.14)
                    println(-0.5)
                    println(1000000.0)
                    println(0.0001)
                    println(123456.789)
                    println(9.99E-4)
                    println(1.0 / 0.0)
                    println(-1.0 / 0.0)
                    println(0.0 / 0.0)
                    println("v=" + 2.25)
                    println(1.5f)
                    println(3.14f)
                    println(1.0f / 0.0f)
                }
                """);
        assertEquals("1.7\n3.14\n-0.5\n1000000.0\n1.0E-4\n123456.789\n9.99E-4\n"
                + "Infinity\n-Infinity\nNaN\nv=2.25\n1.5\n3.14\nInfinity", out);
    }

    /** G-0 (native-multiarch face 1, 12/09): o guard OOM honesto. O bump riscv
     *  não tinha bounds-check e o cabeçalho de 32B triplica o consumo por bloco;
     *  um loop que aloca até estourar os 256KB de _kof_heap deve PANICAR com
     *  "out of memory" (exit != 0), nunca correr lixo nem travar (R6). Sem o
     *  guard o topo caminhava para fora do heap e corrompia .Lmq_subs/—. */
    @Test
    void riscvHeapExhaustionPanicsHonest(@TempDir Path tempDir) throws IOException, InterruptedException {
        assumeNativeRiscv64();
        Path src = tempDir.resolve("Main.kf");
        // mesmo com o coletor (G-4), a lista `l` é uma raiz VIVA (alcançável
        // pela pilha): tudo que ela referencia é marcado, então o bump estoura
        // os 256KB e o kof_alloc panica honestamente.
        Files.writeString(src, """
            main() {
                val l = listOf("")
                var i = 0
                while (true) {
                    l.add("padding " + i + " xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx")
                    i = i + 1
                }
            }
            """);
        Path outDir = tempDir.resolve("out");
        CompilationResult result = driver.compile(src, outDir, Target.NATIVE_RISCV64);
        assertTrue(result.success(), "compilação deve passar: " + result.diagnostics().getDiagnostics());
        Path binFile = outDir.resolve("Default/Main");
        ProcessBuilder pb = qemu("riscv64", binFile);
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String output = runBounded(p, "riscv64 heap-exhaustion");
        int ec = p.exitValue();
        assertNotEquals(0, ec, "esgotar o heap deve terminar com exit != 0 (não travar/lixo), output: " + output);
        assertTrue(output.contains("out of memory"),
                "esgotar o heap deve dar o panic honesto 'out of memory', foi: " + output);
    }

    /** §146 cross (12/09, #101): Double % variável no riscv64. O MOD de
     *  Float/Double caía no `default` vazio do dispatcher cross e devolvia o
     *  dividendo (mesma raiz do x86). fmod via kof_double_mod (B40 — a -
     *  trunc(a/b)*b, NaN p/ 0/Inf/NaN). Golden = oracle JVM (comparações
     *  Bool/Int, nunca println de double cru — regra bug 44). */
    @Test
    void riscvDoubleModVariables(@TempDir Path tempDir) throws IOException, InterruptedException {
        assumeNativeRiscv64();
        String output = runRiscv64(tempDir, """
            main() {
                var a = 7.5
                var b = 2.0
                println(a % b == 1.5)
                println(7.5 % 2.0 == 1.5)
                println(10.0 % 3.0 == 1.0)
                println(0.5 % 1.0 == 0.5)
                println(-7.5 % 2.0 == -1.5)
                println(7.5 % -2.0 == 1.5)
                var z = 0.0
                var r1 = 7.5 % z
                println(r1 != r1)
                var inf = 1.0 / z
                var r2 = inf % 2.0
                println(r2 != r2)
                var nan = z / z
                var r3 = nan % 2.0
                println(r3 != r3)
                var c = 10.0
                println(c % 3.0 == 1.0)
            }
            """);
        assertEquals("true\ntrue\ntrue\ntrue\ntrue\ntrue\ntrue\ntrue\ntrue\ntrue", output);
    }

    /** §142 (12/09): paridade cross do fix Pop2. O emissor riscv emitia
     *  `addi sp,sp,16` p/ KofPop2 mas a pilha cross é 8 bytes/slot — o
     *  MESMO desbalanceamento do x86 (`m.put("b",2L)` como statement +
     *  `get` depois = SIGSEGV). Prova: o cenário que crashava no x86 roda
     *  aqui sob qemu. */
    @Test
    void riscvMapPutDiscardedLongValueKeepsStackBalanced(@TempDir Path tempDir) throws IOException, InterruptedException {
        assumeNativeRiscv64();
        String output = runRiscv64(tempDir, """
            main() {
                var m = mapOf("a", 1L)
                m.put("b", 2L)
                println(m.get("b"))
                println(m.get("a"))
            }
            """);
        assertEquals("2\n1", output);
    }

    /** §181 cross (18/09): unary NEG em Double/Float era o `neg` INTEIRO no
     *  bit pattern cru (emitCrossUnaryRiscv ignorava operandType — x86 já
     *  tratava). -inf virava NaN por complemento de dois; `(-inf) as Int`
     *  imprimia 0 em vez de -2147483648. Fix = XOR do bit de sinal
     *  (tradutor-safe: aarch nao conhece fneg). Golden = oracle JVM. */
    @Test
    void riscv64NegativeFloatDoubleRuns(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                var d = 2.5
                var f = 1.5f
                println(-d)
                println(-f)
                var z = 0.0
                println(-z)
                println((0.0 - z) as Int)
                var inf = 1.0 / 0.0
                println((-inf) as Int)
                println((-f) as Int)
                var g = -2.5
                println(g)
            }
            """);
        assertEquals("-2.5\n-1.5\n-0.0\n0\n-2147483648\n-1\n-2.5", out);
    }

    /** §181 (13/09): cast Double/Float as Int/Long SATURANTE (JLS 5.1.3) no
     *  riscv64 sob qemu — o commit c90e85ee comparava o inteiro JÁ convertido,
     *  mas `fcvt.w.d` devolve o "indefinite" (0x80000000) p/ fora-de-faixa, o
     *  que nunca detecta o estouro (3.0e9 caía em INT_MIN). Aqui o clamp é
     *  feito em double (±2^31/±2^63) ANTES de converter. Golden = oracle JVM
     *  (mesmo vetor da célula `castrange` do ConformanceMatrixTest). */
    @Test
    void riscv64CastSaturation(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                var d = 3.0e9
                println(d as Int)
                var n = 0.0 / 0.0
                println(n as Int)
                println(n as Int == 0)
                var inf = 1.0 / 0.0
                println(inf as Int)
                println((-inf) as Int)
                println((1.0e19) as Long)
                println(n as Long == 0)
                println((100.7) as Int)
                println((-100.7) as Int)
                var f = 3.0e9f
                println(f as Int)
                println((-1.5) as Long)
            }
            """);
        assertEquals("2147483647\n0\ntrue\n2147483647\n-2147483648\n"
                + "9223372036854775807\ntrue\n100\n-100\n2147483647\n-1", out);
    }

    /** §181 (13/09, regressão do c90e85ee): dois casts no MESMO método emitiam
     *  labels FIXOS `.Lsat181_*` e o GNU as falhava com símbolo duplicado. O fix
     *  sufixa cada emissão (`_<seq>`). A inspeção do `.s` NÃO funciona em host
     *  COM toolchain: após `as`+`ld` linkarem com sucesso o backend APAGA o
     *  `.s` (NativeArchEmitter, exceto KOF_KEEP_ASM) — a asserção "asm should
     *  be kept" era verde só em host sem toolchain e vermelha no CI (14/09).
     *  OPCIONAL por decisão da mantenedora (14/09, DECISIONS.md): skip honesto
     *  até o desenvolvimento nativo estar completo; reativa com KOF_ASM_GATE=1.
     *  A unicidade continua provada mecanicamente nos 42 E2ES sob qemu (label
     *  duplicada = `as` falha = `success()` false). */
    @Test
    void riscvCastSaturationLabelsAreUniquePerEmission(@TempDir Path tempDir) throws IOException {
        Assumptions.assumeTrue(System.getenv("KOF_ASM_GATE") != null,
                "§181 gate de asm riscv OPCIONAL até dev nativo completo (14/09, DECISIONS); reativa com KOF_ASM_GATE=1");
        Path src = tempDir.resolve("Main.kf");
        Files.writeString(src, """
            main() {
                var a = 3.0e9
                println(a as Int)
                var b = -3.0e9
                println(b as Int)
            }
            """);
        Path outDir = tempDir.resolve("out");
        CompilationResult result = driver.compile(src, outDir, Target.NATIVE_RISCV64);
        assertTrue(result.success(), "Compilation should succeed: " + result.diagnostics().getDiagnostics());
        Path asm = outDir.resolve("Default/Main.s");
        if (Files.exists(asm)) {
            java.util.Map<String, Integer> defs = new java.util.HashMap<>();
            for (String line : Files.readAllLines(asm)) {
                String t = line.strip();
                if (t.startsWith(".Lsat181") && t.endsWith(":")) defs.merge(t, 1, Integer::sum);
            }
            assertFalse(defs.isEmpty(), "esperava labels .Lsat181_* no asm do riscv");
            List<String> dups = defs.entrySet().stream()
                    .filter(e -> e.getValue() > 1).map(java.util.Map.Entry::getKey).sorted().toList();
            assertEquals(List.of(), dups, "§181: labels de saturação duplicados (assembler falha)");
        } else {
            // toolchain presente: as+ld linkaram e apagaram o .s — prova
            // mecânica de unicidade (label duplicada = `as` falha = success()
            // false, já assertado acima). Exige o binário existir (nunca
            // success=true sem binário, R6).
            assertTrue(Files.exists(outDir.resolve("Default/Main")),
                    "sem .s E sem binário linkado — nem prova mecânica nem de texto");
        }
    }

    /** §129-addendum (19/09): FP de precisão SIMPLES no riscv64 — par do
     *  teste do aarch64. O riscv emitia `fadd.s`/`fcvt.s.w` corretos (o bug
     *  era do tradutor aarch64), mas o contrato é cross: mesmas 9 linhas.
     *  Golden = oracle JVM. */
    @Test
    void riscv64SinglePrecisionFloatAndIntToFloatCast(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, """
            main() {
                var a = 1.5 as Float
                var b = 2.5 as Float
                println(a + b)
                println(b - a)
                println(a * b)
                println(b / a)
                var i = 7
                var fi = i as Float
                println(fi)
                println(fi / (2 as Float))
                var l = 9007199254740993
                println(l as Float)
                var total = 0.0 as Float
                for (var n in listOf(1, 2, 3)) { total += n as Float }
                println(total)
                Float? x = 2.5
                x += 1.0
                println(x)
            }
            """);
        assertEquals("4.0\n1.0\n3.75\n1.6666666\n7.0\n3.5\n9.007199E15\n6.0\n3.5", out);
    }

    // #464 — mirror/trava de paridade: o riscv64 NUNCA deu NaN no compound
    // assign de precisao simples (o bug era do tradutor aarch64, §342); este
    // mesmo programa (oraculo JVM, FloatCompoundAssignE2ETest) passa aqui
    // direto e FECHA a paridade riscv == aarch == x86 na regra 5.
    @Test
    void riscv64FloatCompoundAssignIsolation(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, FloatCompoundAssignE2ETest.PROGRAM);
        assertEquals(FloatCompoundAssignE2ETest.GOLDEN, out,
                "riscv64 single-precision compound-assign must match the JVM oracle (regra 5)");
    }

    // §235 native face (riscv64): wrapper statics (parse*/is*) — before the fix
    // the link failed with `undefined reference to java_lang_Integer_parseInt`.
    // Golden = JVM oracle of the same program (WrapperStaticCallsE2ETest).
    @Test
    void riscv64WrapperStaticsParseAndPredicates(@TempDir Path tempDir) throws IOException {
        assumeNativeRiscv64();
        String out = runRiscv64(tempDir, WrapperStaticCallsE2ETest.WRAPPER_STATICS_SRC);
        assertEquals(WrapperStaticCallsE2ETest.WRAPPER_STATICS_GOLDEN, out);
    }
}
