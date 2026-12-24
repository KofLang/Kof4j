package dev.kof.compiler.jvm;

/**
 * Core do runtime JVM: kof.time, kof.io básico, kof.concurrent (spawn/await) e kof.process.
 * Extraído de JvmRuntime.sourceCore (REFACTOR-500 Fase 5) — fragmento do
 * source do KofRuntime gerado; a concatenação preserva conteúdo byte-a-byte.
 */
public final class JvmRuntimeCore {

    private JvmRuntimeCore() {}

    static String source() {
        return """
                // ── kof.time ───────────────────────────────────────

                public static long kof_now() {
                    return System.currentTimeMillis();
                }

                // ── kof.io ─────────────────────────────────────────

                private static final java.io.BufferedReader KOF_STDIN =
                        new java.io.BufferedReader(new java.io.InputStreamReader(System.in));

                public static String kof_read_line() {
                    // BufferedReader compartilhado: criar um por chamada
                    // perdia o buffer entre leituras (OBS: readLine repetido
                    // retornava null após a primeira linha).
                    // #1232: `print("prompt> ")` antes do readLine ficava no
                    // buffer do PrintStream quando o stdin já tinha dados (pipe
                    // ou digitação rápida) — o prompt sumia do stdout. Um flush
                    // explícito antes da leitura garante que o que foi impresso
                    // aparece antes do prompt bloquear.
                    System.out.flush();
                    try {
                        return KOF_STDIN.readLine();
                    } catch (java.io.IOException e) {
                        return null;
                    }
                }

                public static String kof_read_file(String path) {
                    try {
                        return java.nio.file.Files.readString(java.nio.file.Path.of(path));
                    } catch (java.io.IOException e) {
                        return null;
                    }
                }

                public static int kof_write_file(String path, String content) {
                    try {
                        java.nio.file.Files.writeString(java.nio.file.Path.of(path), content);
                        return 0;
                    } catch (java.io.IOException e) {
                        return -1;
                    }
                }

                // ── kof.concurrent ─────────────────────────────────

                // The end of main waits for spawned tasks in a shutdown hook — the
                // JVM runs it only after main returns, and that is exactly what a
                // task like `spawn { app.listen(p) }` needs: its blocking accept()
                // wakes when the listen hook closes the socket. A NON-daemon keeper
                // thread (the first form of #1046) waited for the tasks while main
                // was still ending, so the JVM never STARTED shutting down, the
                // listen hook never closed the socket, the accept() never returned
                // and the program hung for ever (measured: the keep-alive server
                // face `ObservabilityCorrelationIdRequestBoundE2ETest`).
                //
                // The #1046 requirement — an explicit exit must not wait for a task
                // that never ends — is kept by REMOVING this hook when the program
                // calls `process.exit` (kof_process_exit/KofProcess); a direct
                // `System.exit` from the source keeps lab's behaviour.
                private static final Object KOF_TASKS_LOCK = new Object();
                private static int KOF_ACTIVE_TASKS = 0;
                private static Thread KOF_TASKS_HOOK;

                private static Thread kofTasksHook() {
                    synchronized (KOF_TASKS_LOCK) {
                        if (KOF_TASKS_HOOK == null) {
                            KOF_TASKS_HOOK = new Thread(() -> {
                                synchronized (KOF_TASKS_LOCK) {
                                    while (KOF_ACTIVE_TASKS > 0) {
                                        try { KOF_TASKS_LOCK.wait(); } catch (InterruptedException e) { return; }
                                    }
                                }
                            }, "kof-wait-tasks");
                            Runtime.getRuntime().addShutdownHook(KOF_TASKS_HOOK);
                        }
                        return KOF_TASKS_HOOK;
                    }
                }

                static void kofTaskBegin() {
                    synchronized (KOF_TASKS_LOCK) {
                        KOF_ACTIVE_TASKS++;
                    }
                    kofTasksHook();
                }

                static void kofTaskEnd() {
                    synchronized (KOF_TASKS_LOCK) {
                        if (--KOF_ACTIVE_TASKS == 0) KOF_TASKS_LOCK.notifyAll();
                    }
                }

                /** §792/#1046: an explicit exit never waits for a task. */
                private static void kofDropTasksHook() {
                    Thread hook;
                    synchronized (KOF_TASKS_LOCK) {
                        hook = KOF_TASKS_HOOK;
                    }
                    if (hook == null) return;
                    try {
                        Runtime.getRuntime().removeShutdownHook(hook);
                    } catch (IllegalStateException ignored) {
                        // already shutting down: nothing to remove
                    }
                }

                private static final ThreadLocal<Object> KOF_CURRENT_HANDLE = new ThreadLocal<>();
                private static final java.util.Set<Object> KOF_CANCELLED =
                        java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>());

                /**
                 * Thread de tarefa: virtual quando disponível (JVM 21+), platform
                 * thread no ART (Android não tem Thread.startVirtualThread).
                 * Detecta uma vez; sem reflection, sem falha em runtime antigo.
                 */
                private static final boolean KOF_VIRTUAL_OK = kofProbeVirtual();
                private static boolean kofProbeVirtual() {
                    try {
                        Thread.class.getMethod("startVirtualThread", Runnable.class);
                        return true;
                    } catch (Throwable t) {
                        return false;
                    }
                }
                static void kofStartTask(Runnable body) {
                    if (KOF_VIRTUAL_OK) {
                        try {
                            Thread.class.getMethod("startVirtualThread", Runnable.class)
                                    .invoke(null, body);
                            return;
                        } catch (Throwable ignored) {}
                    }
                    new Thread(body, "kof-task").start();
                }

                public static Object kof_spawn_result(Object task) {
                    java.util.concurrent.CompletableFuture<Object> future =
                            new java.util.concurrent.CompletableFuture<>();
                    kofTaskBegin();
                    kofStartTask(() -> {
                        KOF_CURRENT_HANDLE.set(future);
                        try {
                            future.complete(task.getClass().getMethod("invoke").invoke(task));
                        } catch (Throwable e) {
                            Throwable cause = e.getCause() != null ? e.getCause() : e;
                            // a JVM Error (NoSuchMethodError, VerifyError...) is a broken
                            // program, not a value for await: report it now, a handle
                            // nobody awaits would otherwise hide it for ever
                            if (cause instanceof Error) System.err.println("spawn task failed: " + cause);
                            future.completeExceptionally(cause);
                        } finally {
                            KOF_CURRENT_HANDLE.remove();
                            kofTaskEnd();
                        }
                    });
                    return future;
                }

                /** cancel(handle) -> true (marca; a tarefa vê via cancelled()). */
                public static boolean kof_cancel(Object handle) {
                    if (handle == null) return false;
                    KOF_CANCELLED.add(handle);
                    return true;
                }

                /** cancelled() -> a tarefa ATUAL foi marcada como cancelada? */
                public static boolean kof_cancelled() {
                    Object h = KOF_CURRENT_HANDLE.get();
                    return h != null && KOF_CANCELLED.contains(h);
                }

                /** selectAny(handles) -> valor do primeiro handle pronto. */
                public static Object kof_select_any(java.util.List<?> handles) throws Exception {
                    if (handles == null || handles.isEmpty()) {
                        throw new IllegalArgumentException("selectAny: nenhuma tarefa");
                    }
                    java.util.concurrent.CompletableFuture<?>[] arr =
                            handles.stream()
                                .map(h -> {
                                    if (!(h instanceof java.util.concurrent.CompletableFuture<?> cf)) {
                                        throw new IllegalStateException(
                                                "selectAny: argument is not a Handle");
                                    }
                                    return cf;
                                })
                               .toArray(java.util.concurrent.CompletableFuture[]::new);
                     try {
                         return java.util.concurrent.CompletableFuture.anyOf(arr).get();
                     } catch (java.util.concurrent.ExecutionException e) {
                         // §291: re-lança a causa original (mesma semântica do
                         // kof_await) — senão o wrapper ExecutionException vaza
                         // e o catch (String e) do Kof não casa com a exceção
                         // lançada dentro do worker.
                         Throwable cause = e.getCause() != null ? e.getCause() : e;
                         if (cause instanceof RuntimeException re) throw re;
                         if (cause instanceof Error err) throw err;
                         throw new RuntimeException(cause);
                     }
                 }

                public static Object kof_await(Object handle) throws Exception {
                    if (handle instanceof java.util.concurrent.Future<?> f) {
                        try {
                            return f.get();
                        } catch (java.util.concurrent.ExecutionException e) {
                            // re-lança a causa original: try/catch do Kof vê a
                            // exceção da tarefa, não o wrapper
                            Throwable cause = e.getCause() != null ? e.getCause() : e;
                            if (cause instanceof RuntimeException re) throw re;
                            if (cause instanceof Error err) throw err;
                            throw new RuntimeException(cause);
                        }
                    }
                    throw new IllegalStateException("await: invalid handle");
                }

                /** awaitTimeout(handle, timeoutMs) -> valor; lança exceção no estouro. */
                public static Object kof_await_timeout(Object handle, int timeoutMs) throws Exception {
                    if (!(handle instanceof java.util.concurrent.Future<?> f)) {
                        throw new IllegalStateException("awaitTimeout: invalid handle");
                    }
                    try {
                        return f.get(timeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS);
                    } catch (java.util.concurrent.TimeoutException te) {
                        throw new RuntimeException("awaitTimeout: estourou o tempo limite de " + timeoutMs + "ms");
                    } catch (java.util.concurrent.ExecutionException e) {
                        // re-lança a causa original (mesma semântica do kof_await)
                        Throwable cause = e.getCause() != null ? e.getCause() : e;
                        if (cause instanceof RuntimeException re) throw re;
                        if (cause instanceof Error err) throw err;
                        throw new RuntimeException(cause);
                    }
                }

                /** poll(rdi=handle) -> valor pronto | 0 (null) — não bloqueia. */
                public static Object kof_poll(Object handle) {
                    if (handle instanceof java.util.concurrent.CompletableFuture<?> cf) {
                        return cf.getNow(null);
                    }
                    if (handle instanceof java.util.concurrent.Future<?> f && f.isDone()) {
                        try { return f.get(); } catch (Exception e) { return null; }
                    }
                    return null;
                }

                /** kof_done(handle) -> true se a tarefa terminou. */
                public static boolean kof_done(Object handle) {
                    return handle instanceof java.util.concurrent.Future<?> f && f.isDone();
                }

                public static void kof_spawn(Object task) {
                    kofTaskBegin();
                    kofStartTask(() -> {
                        try {
                            task.getClass().getMethod("invoke").invoke(task);
                        } catch (Exception e) {
                            Throwable cause = e.getCause() != null ? e.getCause() : e;
                            System.err.println("spawn task failed: " + cause.getMessage());
                        } finally {
                            kofTaskEnd();
                        }
                    });
                }

                public static ArrayList<String> kof_args_list(String[] args) {
                    ArrayList<String> list = new ArrayList<>(args.length);
                    for (String a : args) list.add(a);
                    return list;
                }

                // ── kof.process — multiplatform process abstraction ──

                public static final class ProcessResult {
                    public final String stdout;
                    public final String stderr;
                    public final int exitCode;

                    public ProcessResult(String stdout, String stderr, int exitCode) {
                        this.stdout = stdout;
                        this.stderr = stderr;
                        this.exitCode = exitCode;
                    }

                    // §367: impressao por CONTEUDO (golden do corpus: record e
                    // impresso Nome[campo=valor]). O toString cru do Object
                    // vazava a identidade Java (FQCN + hash, diferente a cada
                    // execucao) na superficie do usuario. stdout/stderr vao
                    // trimados do newline FINAL; o conteudo real permanece.
                    @Override public String toString() {
                        return "ProcessResult[exitCode=" + exitCode
                                + ", stdout=" + trimTrailingNewline(stdout)
                                + ", stderr=" + trimTrailingNewline(stderr) + "]";
                    }

                    private static String trimTrailingNewline(String s) {
                        if (s == null) return "";
                        int end = s.length();
                        while (end > 0 && (s.charAt(end - 1) == 10 || s.charAt(end - 1) == 13)) end--;
                        return s.substring(0, end);
                    }
                }

                public static void kof_process_exit(int code) {
                    // process.exit(code): termina na hora, sem stack trace e SEM
                    // esperar tarefa spawnada que nunca acaba (§792/#1046): o hook
                    // que faz o join implícito (ver kofTaskBegin) é removido aqui.
                    kofDropTasksHook();
                    System.exit(code);
                }

                public static ProcessResult kof_process_run(String program, List<String> args) {                    try {
                        List<String> cmd = new ArrayList<>();
                        cmd.add(program);
                        cmd.addAll(args);
                        Process p = new ProcessBuilder(cmd)
                                .redirectErrorStream(false)
                                .redirectInput(java.lang.ProcessBuilder.Redirect.from(new java.io.File(System.getProperty("os.name").startsWith("Windows") ? "NUL" : "/dev/null")))
                                .start();
                        java.util.concurrent.FutureTask<String> outTask = new java.util.concurrent.FutureTask<>(
                                () -> new String(p.getInputStream().readAllBytes(),
                                        java.nio.charset.StandardCharsets.UTF_8));
                        java.util.concurrent.FutureTask<String> errTask = new java.util.concurrent.FutureTask<>(
                                () -> new String(p.getErrorStream().readAllBytes(),
                                        java.nio.charset.StandardCharsets.UTF_8));
                        kofStartTask(outTask);
                        kofStartTask(errTask);
                        int code = p.waitFor();
                        String out = outTask.get();
                        String err = errTask.get();
                        return new ProcessResult(out, err, code);
                    } catch (Exception e) {
                        return new ProcessResult("", e.getMessage() == null
                                ? e.getClass().getSimpleName() : e.getMessage(), -1);
                    }
                }

                // ── process.spawn — stdin/stdout vivos (F10) ────────

                private static final java.util.concurrent.ConcurrentHashMap<Long, Process> SPAWNED =
                        new java.util.concurrent.ConcurrentHashMap<>();
                private static final java.util.concurrent.ConcurrentHashMap<Long, java.io.BufferedReader> SPAWN_READERS =
                        new java.util.concurrent.ConcurrentHashMap<>();
                private static final java.util.concurrent.ConcurrentHashMap<Long, java.io.PrintWriter> SPAWN_WRITERS =
                        new java.util.concurrent.ConcurrentHashMap<>();
                private static long SPAWN_SEQ = 0;                public static Long kof_process_spawn(String program, List<String> args) {
                    try {
                        List<String> cmd = new ArrayList<>();
                        cmd.add(program);
                        cmd.addAll(args);
                        Process p = new ProcessBuilder(cmd)
                                .redirectErrorStream(false)
                                .redirectInput(java.lang.ProcessBuilder.Redirect.from(new java.io.File(System.getProperty("os.name").startsWith("Windows") ? "NUL" : "/dev/null")))
                                .start();
                        long id;
                        synchronized (KofRuntime.class) { id = ++SPAWN_SEQ; }
                        SPAWNED.put(id, p);
                        SPAWN_READERS.put(id, new java.io.BufferedReader(
                                new java.io.InputStreamReader(p.getInputStream(),
                                        java.nio.charset.StandardCharsets.UTF_8)));
                        SPAWN_WRITERS.put(id, new java.io.PrintWriter(
                                new java.io.OutputStreamWriter(p.getOutputStream(),
                                        java.nio.charset.StandardCharsets.UTF_8), true));
                        return Long.valueOf(id);
                    } catch (Exception e) {
                        return Long.valueOf(-1);
                    }
                }

                public static String kof_spawn_read_line(Long handleBoxed) {
                    long handle = handleBoxed == null ? -1 : handleBoxed;
                    var r = SPAWN_READERS.get(handle);
                    if (r == null) return "";
                    try {
                        String line = r.readLine();
                        return line == null ? "" : line;
                    } catch (Exception e) {
                        return "";
                    }
                }

                public static void kof_spawn_write(Long handleBoxed, String data) {
                    long handle = handleBoxed == null ? -1 : handleBoxed;
                    var w = SPAWN_WRITERS.get(handle);
                    if (w == null) return;
                    w.println(data);
                    w.flush();
                }

                public static int kof_spawn_exit_code(Long handleBoxed) {
                    long handle = handleBoxed == null ? -1 : handleBoxed;
                    var p = SPAWNED.get(handle);
                    if (p == null) return -1;
                    try {
                        if (p.isAlive()) return Integer.MIN_VALUE;
                        return p.exitValue();
                    } catch (Exception e) {
                        return -1;
                    }
                }

                public static void kof_spawn_kill(Long handleBoxed) {
                    long handle = handleBoxed == null ? -1 : handleBoxed;
                    var p = SPAWNED.get(handle);
                    if (p != null) {
                        p.destroyForcibly();
                        SPAWNED.remove(handle);
                        try {
                            var w = SPAWN_WRITERS.remove(handle);
                            if (w != null) w.close();
                        } catch (Exception ignored) {
                        }
                        try {
                            var r = SPAWN_READERS.remove(handle);
                            if (r != null) r.close();
                        } catch (Exception ignored) {
                        }
                    }
                }

                public static boolean kof_spawn_alive(Long handleBoxed) {
                    long handle = handleBoxed == null ? -1 : handleBoxed;
                    var p = SPAWNED.get(handle);
                    return p != null && p.isAlive();
                }

                // ── kof.shell (Stage 2 / 2.2) — sugar over the above ──────

                public static java.util.ArrayList<String> kof_shell_argv(String program, List<String> args) {
                    java.util.ArrayList<String> argv = new java.util.ArrayList<>();
                    argv.add(program);
                    if (args != null) argv.addAll(args);
                    return argv;
                }

                public static ProcessResult kof_shell_runwith(List<String> argv, String cwd,
                        java.util.Map<String, String> env) {
                    // 2.2.3: argv-first, cwd "" = herdado, env ADDITIVO (nunca
                    // limpa o ambiente em silêncio); erro de spawn = Result
                    // honesto (stderr, -1) — mesma convenção do kof_process_run.
                    try {
                        if (argv == null || argv.isEmpty()) {
                            return new ProcessResult("", "kof_shell_runwith: empty argv", -1);
                        }
                        ProcessBuilder pb = new ProcessBuilder(argv)
                                .redirectErrorStream(false)
                                .redirectInput(java.lang.ProcessBuilder.Redirect.from(new java.io.File(System.getProperty("os.name").startsWith("Windows") ? "NUL" : "/dev/null")));
                        if (cwd != null && !cwd.isEmpty()) {
                            pb.directory(new java.io.File(cwd));
                        }
                        if (env != null) {
                            pb.environment().putAll(env);
                        }
                        Process p = pb.start();
                        java.util.concurrent.FutureTask<String> outTask = new java.util.concurrent.FutureTask<>(
                                () -> new String(p.getInputStream().readAllBytes(),
                                        java.nio.charset.StandardCharsets.UTF_8));
                        java.util.concurrent.FutureTask<String> errTask = new java.util.concurrent.FutureTask<>(
                                () -> new String(p.getErrorStream().readAllBytes(),
                                        java.nio.charset.StandardCharsets.UTF_8));
                        kofStartTask(outTask);
                        kofStartTask(errTask);
                        int code = p.waitFor();
                        return new ProcessResult(outTask.get(), errTask.get(), code);
                    } catch (Exception e) {
                        return new ProcessResult("", e.getMessage() == null
                                ? e.getClass().getSimpleName() : e.getMessage(), -1);
                    }
                }

                // ── kof.ssh (Stage 2 / 2.3) — sugar over the process layer ──
                // argv-first (never a shell string): the host and the command stay
                // ONE element each, so a host/command with spaces or metacharacters
                // is never re-parsed (the sh -c injection class, same discipline as
                // kof.shell). BatchMode + ConnectTimeout keep it non-interactive and
                // bounded; a spawn/connection failure is an honest Result (never a
                // silent success, R6).

                public static java.util.ArrayList<String> kof_ssh_argv(String host, String command) {
                    java.util.ArrayList<String> argv = new java.util.ArrayList<>();
                    argv.add("ssh");
                    argv.add("-o");
                    argv.add("BatchMode=yes");
                    argv.add("-o");
                    argv.add("ConnectTimeout=5");
                    argv.add(host);
                    argv.add(command);
                    return argv;
                }

                public static ProcessResult kof_ssh_run(String host, String command) {
                    return kof_shell_runwith(kof_ssh_argv(host, command), "", java.util.Map.of());
                }

                public static ProcessResult kof_shell_pipeline(List<List<String>> stages) {
                    try {
                        if (stages == null || stages.isEmpty()) {
                            return new ProcessResult("", "kof_shell_pipeline: no stages", -1);
                        }
                        java.util.List<Process> procs = new java.util.ArrayList<>();
                        for (List<String> argv : stages) {
                            if (argv == null || argv.isEmpty()) {
                                return new ProcessResult("", "kof_shell_pipeline: empty stage", -1);
                            }
                            ProcessBuilder pb = new ProcessBuilder(argv).redirectErrorStream(false);
                            pb.redirectInput(procs.isEmpty()
                                    ? java.lang.ProcessBuilder.Redirect.from(new java.io.File(System.getProperty("os.name").startsWith("Windows") ? "NUL" : "/dev/null"))
                                    : java.lang.ProcessBuilder.Redirect.PIPE);
                            procs.add(pb.start());
                        }
                        java.util.List<Thread> pumps = new java.util.ArrayList<>();
                        for (int i = 1; i < procs.size(); i++) {
                            final Process prev = procs.get(i - 1);
                            final Process next = procs.get(i);
                            Thread pump = new Thread(() -> {
                                try (java.io.InputStream in = prev.getInputStream();
                                     java.io.OutputStream out = next.getOutputStream()) {
                                    in.transferTo(out);
                                } catch (Exception ignored) {
                                }
                            });
                            pump.setDaemon(true);
                            pumps.add(pump);
                            pump.start();
                        }
                        final Process last = procs.get(procs.size() - 1);
                        java.util.concurrent.FutureTask<String> outTask = new java.util.concurrent.FutureTask<>(
                                () -> new String(last.getInputStream().readAllBytes(),
                                        java.nio.charset.StandardCharsets.UTF_8));
                        java.util.concurrent.FutureTask<String> errTask = new java.util.concurrent.FutureTask<>(
                                () -> new String(last.getErrorStream().readAllBytes(),
                                        java.nio.charset.StandardCharsets.UTF_8));
                        kofStartTask(outTask);
                        kofStartTask(errTask);
                        int code = last.waitFor();
                        for (Thread pump : pumps) pump.join(5000);
                        for (Process p : procs) if (p.isAlive()) p.destroy();
                        return new ProcessResult(outTask.get(), errTask.get(), code);
                    } catch (Exception e) {
                        return new ProcessResult("", e.getMessage() == null
                                ? e.getClass().getSimpleName() : e.getMessage(), -1);
                    }
                }

                // ── §388-B: display de arrays primitivos ───────────
                // println de um array cru nao e identidade Java ([I@hash):
                // o formato de container da casa e "[a, b]" (§107 — oracle =
                // ArrayList.toString; o JS espelha via kofFormat, o nativo via
                // kof_list_to_string). Elemento primitivo vem pelo box (mesma
                // saida do valueOf de colecoes), aninhado recursa, e objeto/
                // record usa o toString de conteudo que ja existe.

                public static String kof_array_to_string(Object a) {
                    return kof_array_join(a);
                }

                // #1120: List.join(separator) — the elements stringified with
                // the Kof rules (String as-is, primitives via valueOf, nested
                // containers recursed) and joined by the separator. The empty
                // list yields "" (the java.util.String.join contract).
                public static String kof_list_join(java.util.List<?> list, String sep) {
                    if (list == null) return "null";
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < list.size(); i++) {
                        if (i > 0) sb.append(sep);
                        Object e = list.get(i);
                        sb.append(e instanceof java.util.Collection<?> || (e != null && e.getClass().isArray())
                                ? kof_array_join(e) : String.valueOf(e));
                    }
                    return sb.toString();
                }

                private static String kof_array_join(Object a) {
                    if (a == null) return "null";
                    if (!a.getClass().isArray()) return String.valueOf(a);
                    int n = java.lang.reflect.Array.getLength(a);
                    StringBuilder sb = new StringBuilder("[");
                    for (int i = 0; i < n; i++) {
                        if (i > 0) sb.append(", ");
                        sb.append(kof_array_join(java.lang.reflect.Array.get(a, i)));
                    }
                    return sb.append(']').toString();
                }

""";
    }
}
