package dev.kof.cli;

import dev.kof.compiler.CompilationResult;
import dev.kof.compiler.Diagnostic;
import dev.kof.compiler.CompilerDriver;
import dev.kof.compiler.Target;
import dev.kof.compiler.TargetMatrix;
import dev.kof.compiler.nat.NativeProfile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * kof run — compila o módulo do arquivo (irmãos .kf inclusos) e executa
 * no target jvm|native|native.mac|js|android. Extraído de Main (REFACTOR-500 Fase 8).
 */
final class CmdRun {

    private CmdRun() {
    }

    static void run(String[] args) {
        if (args.length < 2) { System.err.println("usage: kof run <file.kf> [--target jvm|native|native.mac|js|native.risc|native.arm|android] [--profile host|freestanding] [--module-root <dir>] [--backend <t>] [--frontend <t>] [--release] [--deps] [--jvm-option <opt>] [args...]"); return; }
        if ("--help".equals(args[1]) || "-h".equals(args[1]) || "--version".equals(args[1])) {
            System.out.println("usage: kof run <file.kf> [--target jvm|native|native.mac|js|native.risc|native.arm|android] [--profile host|freestanding] [--module-root <dir>] [--backend <t>] [--frontend <t>] [--release] [--deps] [--jvm-option <opt>] [args...]");
            return;
        }
        // O arquivo é o primeiro arg não-flag; --target/--deps/--release podem
        // vir antes ou depois dele.
        int fileIdx = 1;
        while (fileIdx < args.length && args[fileIdx].startsWith("-")) {
            if ((args[fileIdx].equals("--target") || args[fileIdx].equals("--backend")
                    || args[fileIdx].equals("--frontend") || args[fileIdx].equals("--profile")
                    || args[fileIdx].equals("--module-root"))
                    && fileIdx + 1 < args.length) fileIdx += 2;
            else if (args[fileIdx].startsWith("--target=") || args[fileIdx].startsWith("--backend=")
                    || args[fileIdx].startsWith("--frontend=")
                    || args[fileIdx].startsWith("--profile=")
                    || args[fileIdx].startsWith("--module-root=")) fileIdx += 1;
            else fileIdx += 1;
        }
        if (fileIdx >= args.length) { System.err.println("usage: kof run <file.kf> [--target ...]"); return; }
        Path file = Path.of(args[fileIdx]);
        if (!Files.exists(file)) { System.err.println("file not found: " + file); System.exit(1); return; }
        String extErr = KofCliSupport.unsupportedSourceExtension("run", file);
        if (extErr != null) { System.err.println(extErr); System.exit(1); return; }

        Target target = Target.JVM;
        Target frontendTarget = null;
        boolean targetFlagged = false;
        boolean release = false;
        boolean useDeps = false;
        // #855: opcoes da JVM repassadas a execucao (`--jvm-option -Xmx512m`).
        List<String> jvmOptions = new ArrayList<>();
        String backendFlag = null;
        String frontendFlag = null;
        String profileArg = null;
        // #1227: --module-root <dir> — a raiz do MODULO (simetrico ao `kof test`
        // e `kof check --module-root`), para um entrypoint em subpacote
        // (src/app/Main.kf com `package app`) resolver imports entre pacotes.
        Path moduleRootFlag = null;
        int argStart = fileIdx + 1;
        for (int i = 1; i < args.length; i++) {
            if (i == fileIdx) continue;
            if (args[i].startsWith("--target=")) {
                target = KofCliSupport.parseTarget(args[i].substring("--target=".length()));
                targetFlagged = true;
                argStart = i + 1;
            } else if (args[i].equals("--target") && i + 1 < args.length) {
                target = KofCliSupport.parseTarget(args[i + 1]);
                targetFlagged = true;
                argStart = i + 2;
                i++;
            } else if (args[i].startsWith("--backend=")) {
                backendFlag = args[i].substring("--backend=".length());
                argStart = i + 1;
            } else if (args[i].equals("--backend") && i + 1 < args.length) {
                backendFlag = args[i + 1];
                argStart = i + 2;
                i++;
            } else if (args[i].startsWith("--frontend=")) {
                frontendFlag = args[i].substring("--frontend=".length());
                argStart = i + 1;
            } else if (args[i].equals("--frontend") && i + 1 < args.length) {
                frontendFlag = args[i + 1];
                argStart = i + 2;
                i++;
            } else if (args[i].startsWith("--profile=")) {
                profileArg = args[i].substring("--profile=".length());
                argStart = i + 1;
            } else if (args[i].equals("--profile") && i + 1 < args.length) {
                profileArg = args[i + 1];
                argStart = i + 2;
                i++;
            } else if (args[i].startsWith("--module-root=")) {
                moduleRootFlag = Path.of(args[i].substring("--module-root=".length())).toAbsolutePath().normalize();
                argStart = i + 1;
            } else if (args[i].equals("--module-root") && i + 1 < args.length) {
                moduleRootFlag = Path.of(args[i + 1]).toAbsolutePath().normalize();
                argStart = i + 2;
                i++;
            } else if (args[i].equals("--release")) {
                release = true;
            } else if (args[i].equals("--deps")) {
                useDeps = true;
                argStart = i + 1;
            } else if (args[i].startsWith("--jvm-option=")) {
                // #855: o teto de memoria/encoding da aplicacao, no caminho de
                // DESENVOLVIMENTO (`kof run`) — antes so o jar do deploy aceitava.
                jvmOptions.add(args[i].substring("--jvm-option=".length()));
                argStart = i + 1;
            } else if (args[i].equals("--jvm-option") && i + 1 < args.length) {
                jvmOptions.add(args[i + 1]);
                argStart = i + 2;
                i++;
            }
        }
        // #855: `--jvm-option` promete um limite/opcao da JVM — onde NAO existe JVM
        // (binario nativo) ou a execucao e in-process (script) nao ha como honrar.
        // Recusa honesta (R6) em vez de ignorar em silencio.
        if (!jvmOptions.isEmpty() && (target == Target.NATIVE || target == Target.SCRIPT)) {
            System.err.println("run: --jvm-option only applies where a JVM runs"
                    + " (a native binary has no JVM; --target script runs in-process)");
            System.exit(1);
            return;
        }
        // program args: sempre após o arquivo e após as flags
        if (argStart <= fileIdx) argStart = fileIdx + 1;

        Path tempDir;
        try { tempDir = Files.createTempDirectory("kof-run-"); }
        catch (IOException e) { System.err.println("failed to create temp dir: " + e.getMessage()); System.exit(1); return; }

        CompilerDriver driver = new CompilerDriver();
        if (release) driver.setDebugInfoEnabled(false);
        // módulo = diretório do arquivo de entrada (irmãos .kf incluídos)
        java.util.List<Path> sources = new ArrayList<>();
        sources.add(file.toAbsolutePath().normalize());
        Path siblingDir = file.toAbsolutePath().normalize().getParent();
        if (siblingDir != null) {
            for (Path sib : KofCliSupport.collectShallow(siblingDir)) {
                Path abs = sib.toAbsolutePath().normalize();
                if (!abs.equals(sources.get(0)) && !sources.contains(abs)) sources.add(abs);
            }
        }
        Path runRoot = siblingDir != null ? siblingDir : file.toAbsolutePath().getParent();
        // Fase 1/2 (plataforma): se o arquivo vive num projeto com kof.toml,
        // a raiz do projeto manda (imports cross-directory resolvem).
        Path discovered = driver.resolveModuleRoot(sources);
        if (discovered != null) runRoot = discovered;
        if (moduleRootFlag != null) runRoot = moduleRootFlag;   // #1227: a flag explicita vence
        // F2-parte-4 (plataforma): --backend/--frontend sobrepõem o kof.toml.
        // --target (contrato legado, congelado) tem precedência; sem ele, o
        // backend da flag/kof.toml dirige a execução. Combinação validada pela
        // TargetMatrix ANTES de compilar (R6: erro honesto).
        if (!targetFlagged && (backendFlag != null || frontendFlag != null)) {
            try {
                KofCliSupport.Targets sel = KofCliSupport.selectTargets(backendFlag, frontendFlag, runRoot);
                if (sel.backend() != null) target = sel.backend();
                frontendTarget = sel.frontend();
            } catch (IllegalArgumentException e) {
                System.err.println("run: " + e.getMessage());
                KofCliSupport.cleanup(tempDir);
                System.exit(1);
                return;
            }
        }
        // B-1: --profile host|freestanding (BuildProfileFlag; R6: só native).
        String profileErr = BuildProfileFlag.apply(driver, "run", target, profileArg);
        if (profileErr != null) {
            System.err.println(profileErr);
            KofCliSupport.cleanup(tempDir);
            System.exit(1);
            return;
        }
        if (useDeps) {
            try {
                driver.setDependencySourceRoots(DepsSources.roots(Path.of(".")));   // #566 (b)
                List<Path> entries = Deps.classpathEntries();
                if (!entries.isEmpty()) driver.setExternalClasspath(entries);
            } catch (IOException e) {
                System.err.println("run: failed to read kofdeps: " + e.getMessage());
                KofCliSupport.cleanup(tempDir);
                System.exit(1);
                return;
            }
        }
        // D-DB-ZERODRIVER (a): drivers JDBC auto-provisionados — resolve o
        // driver do scheme usado no programa (cache ~/.kof/deps) em vez de
        // exigir download manual. Só JVM/SCRIPT consomem classpath de driver
        // aqui (native não precisa; JS roda in-process no cp da CLI =
        // follow-up medido; android só gera projeto).
        String autoDbCp = "";
        if (target == Target.JVM || target == Target.SCRIPT) {
            try {
                autoDbCp = DbDrivers.provision(Path.of("."), file);
                if (!autoDbCp.isBlank()) {
                    List<Path> merged = new ArrayList<>();
                    try {
                        merged.addAll(Deps.classpathEntries());
                    } catch (IOException ignored) {
                    }
                    for (String part : autoDbCp.split(java.util.regex.Pattern.quote(
                            java.io.File.pathSeparator))) {
                        if (!part.isBlank()) merged.add(Path.of(part));
                    }
                    driver.setExternalClasspath(merged);
                }
            } catch (IOException e) {
                System.err.println("run: cannot provision db driver: " + e.getMessage());
                KofCliSupport.cleanup(tempDir);
                System.exit(1);
                return;
            }
        }
        // KofScript: coringa de execução — interpreta a IR no mesmo frontend,
        // sem emitir .class/.native/.js/.wasm/.apk (fase 2 do plano de plataforma).
        if (target == Target.SCRIPT) {
            String[] programArgs = new String[Math.max(0, args.length - argStart)];
            for (int i = argStart; i < args.length; i++) {
                programArgs[i - argStart] = args[i];
            }
            try {
                dev.kof.compiler.KofInterpreter.Result ir =
                        driver.interpret(sources, runRoot, programArgs);
                // #678: paridade com o compile — os WARNING do frontend vão ao
                // stderr como no alvo JVM (linha abaixo do bloco compile),
                // nunca engolidos.
                for (Diagnostic d : ir.warnings()) System.err.println(d.format());
                if (!ir.stdout().isEmpty()) System.out.print(ir.stdout());
                if (!ir.stderr().isEmpty()) System.err.print(ir.stderr());
                KofCliSupport.cleanup(tempDir);
                System.exit(ir.exitCode());
            } catch (dev.kof.compiler.KofInterpretException e) {
                for (Diagnostic d : e.diagnostics().getDiagnostics()) System.err.println(d.format());
                KofCliSupport.cleanup(tempDir);
                System.exit(1);
            }
            return;
        }
        CompilationResult result = driver.compileSources(sources, tempDir, target, runRoot);
        for (Diagnostic d : result.diagnostics().getDiagnostics()) System.err.println(d.format());
        if (!result.success()) { KofCliSupport.cleanup(tempDir); System.exit(1); return; }

        // F3 (plataforma, APPLICATION_MODEL I2/P2): full-stack run — backend
        // JVM + web/ → compila o bundle e passa os caminhos ao app via env
        // (KOF_WEB_OUT/KOF_STATIC_OUT), que o backend consome com
        // config.env(...) + app.serveDir. Aditivo: sem web/ = run de hoje.
        Map<String, String> appEnv = Map.of();
        if (siblingDir != null) {
            KofCliSupport.Layout layout = KofCliSupport.detectLayout(siblingDir);
            String app001 = KofCliSupport.app001(target, layout.fullStack());
            if (app001 != null) {
                System.err.println("run: " + app001);
                KofCliSupport.cleanup(tempDir);
                System.exit(1);
                return;
            }
        }
        if (target == Target.JVM && siblingDir != null) {
            KofCliSupport.Layout layout = KofCliSupport.detectLayout(siblingDir);
            if (layout.fullStack()) {
                // 15.4 (D-WASI-FLIP-SCOPE, 25/12): the web frontend default is
                // WASI; the JVM-served dev loop still needs the JS bundle — a
                // WASI frontend cannot be served without the browser host glue
                // (phase 5), so it is a named refusal, never a silent fallback.
                Target feTarget = frontendTarget != null ? frontendTarget : Target.WASI;
                if (feTarget == Target.WASI) {
                    System.err.println("run: frontend 'wasi' does not run under 'kof run' yet —"
                            + " the browser WASM host glue is phase 5 (wasm-wasi-plan §32);"
                            + " build it with 'kof build' or pass '--frontend=kofjs' to run the JS bundle");
                    KofCliSupport.cleanup(tempDir);
                    System.exit(1);
                    return;
                }
                if (feTarget != Target.JS) {
                    System.err.println("run: frontend '" + TargetMatrix.name(feTarget)
                            + "' does not run under 'kof run' yet (kofjs only; script-SSR = Phase 8)");
                    KofCliSupport.cleanup(tempDir);
                    System.exit(1);
                    return;
                }
                KofCliSupport.buildFrontend(driver, layout, feTarget, tempDir);
                appEnv = new java.util.HashMap<>();
                appEnv.put("KOF_WEB_OUT", tempDir.resolve("frontend").toString());
                if (layout.staticDir() != null) {
                    appEnv.put("KOF_STATIC_OUT", tempDir.resolve("static").toString());
                }
            }
        }

        if (target == Target.JS) {
            String entry = KofCliSupport.findJsEntry(tempDir);
            if (entry == null) {
                System.err.println("no JS entry point found");
                KofCliSupport.cleanup(tempDir);
                System.exit(1);
                return;
            }
            // §534 (#534, D-DB-ZERODRIVER): the KofJS guest runs IN-PROCESS on
            // THIS JVM's classpath and reaches JDBC through DriverManager
            // (KofJsDbBridge), whose caller-classloader check defeats a child
            // URLClassLoader — so provisioned/declared drivers must be on the
            // app classpath. The JVM path appends them to its child classpath;
            // here the only robust way is to re-exec this JVM with the jars
            // appended (same java binary, same Main args). The re-exec child is
            // marked by kof.js.driver.cp so it never recurses.
            List<Path> driverJars;
            try {
                driverJars = jsDriverJars(useDeps, file);
            } catch (IOException e) {
                System.err.println("run: cannot provision db driver: " + e.getMessage());
                KofCliSupport.cleanup(tempDir);
                System.exit(1);
                return;
            }
            boolean reExecChild = System.getProperty("kof.js.driver.cp") != null;
            if (!driverJars.isEmpty() && !reExecChild && cliReExecCapable()) {
                String driverCp = joinPaths(driverJars);
                List<String> cmd = new ArrayList<>();
                cmd.add(KofCliSupport.javaExecutable());
                // kof4shell (CVE-2026-114938): o driver JS re-executa o CLI
                // fora do caminho do KofStdio — o flag vai aqui também.
                if (KofStdio.base64IntrinsicDisabledByDefault()) {
                    cmd.add(KofStdio.BASE64_INTRINSIC_FLAG);
                }
                cmd.addAll(jvmOptions);   // #855: o driver JS tambem e uma JVM
                for (String key : new java.util.TreeSet<>(System.getProperties().stringPropertyNames())) {
                    if (key.startsWith("kof.") && !"kof.js.driver.cp".equals(key)) {
                        cmd.add("-D" + key + "=" + System.getProperty(key));
                    }
                }
                cmd.add("-Dkof.js.driver.cp=" + driverCp);
                cmd.add("-cp");
                cmd.add(System.getProperty("java.class.path") + java.io.File.pathSeparator + driverCp);
                cmd.add("dev.kof.cli.Main");
                cmd.addAll(java.util.Arrays.asList(args));
                KofCliSupport.cleanup(tempDir);
                KofCliSupport.executeProcess(cmd, null);
                return;
            }
            if (!driverJars.isEmpty() && !reExecChild && !cliReExecCapable()) {
                // Honest fallback (never silent, R6): we cannot re-exec (e.g. a
                // reflection/IDE runner whose java.class.path holds a booter jar
                // without the CLI classes). The in-process guest will likely
                // name DB001; the message says why the fix could not apply.
                System.err.println("run: JS target needs the provisioned JDBC driver jar(s) on"
                        + " the classpath, but this JVM cannot re-exec itself (dev.kof.cli.Main"
                        + " is not on java.class.path); the in-process KofJS guest may fail with"
                        + " DB001 until the driver is on the classpath");
            }
            // The KofJS target executes the generated module with the embedded
            // JavaScript engine — no Node.js or external runtime required.
            // Windows created with kof.ui open in the system webview.
            int exitCode;
            String[] programArgs = new String[Math.max(0, args.length - argStart)];
            for (int i = argStart; i < args.length; i++) {
                programArgs[i - argStart] = args[i];
            }
            try {
                exitCode = dev.kof.runtime.KofJsRunner.run(java.nio.file.Path.of(entry),
                        KofStdio.fromUtf8(System.out), System.in, KofStdio.fromUtf8(System.err),
                        true, programArgs);
            } catch (IOException e) {
                System.err.println("failed to execute: " + e.getMessage());
                KofCliSupport.cleanup(tempDir);
                System.exit(1);
                return;
            }
            KofCliSupport.cleanup(tempDir);
            System.exit(exitCode);
            return;
        }

        // Target android: a compilação já gerou o projeto Maven; não há o
        // que executar no desktop — orientar o próximo passo
        if (target == Target.ANDROID) {
            System.out.println("Android project generated (temp): " + tempDir);
            System.out.println("For a persistent project use:");
            System.out.println("  kof build <dir> --target android --output <projeto>");
            System.out.println("Then (ANDROID_HOME apontando pro SDK):");
            System.out.println("  mvn verify              # APK em target/kof-app.apk");
            System.out.println("  adb install target/kof-app.apk");
            return;
        }

        // Q7 honest-early-refusal, same pattern as CmdTest/CmdScript: the WASM
        // target emits a REACTUATOR module (no _start — it needs an embedder),
        // so this runner cannot execute it. MEASURED before the guard: both
        // targets fell through to the JVM class lookup and printed the bare
        // "no main class found" — a message that names no cause at all.
        if (target == Target.WASM) {
            System.err.println("run: --target wasm cannot be executed by 'kof run'"
                    + " (it emits a reactactor module, without _start — it needs an"
                    + " embedder); use 'kof build --target wasm' and instantiate the"
                    + " module from JS");
            KofCliSupport.cleanup(tempDir);
            System.exit(1);
            return;
        }

        // Target WASI: um modulo de COMANDO (exporta _start) — um host WASI o
        // roda direto (a mesma forma do alvo nativo: um ELF que roda). O runner
        // procura um host (wasmtime; o node:wasi como segundo) e preabre o CWD
        // (a raiz do sandbox do app). Sem host no host, a recusa e' honesta e
        // NOMEIA o host que falta (R6 — nunca um fallback silencioso).
        if (target == Target.WASI) {
            Path wasm = tempDir.resolve("Default/Main.wasm");
            if (!Files.exists(wasm)) {
                System.err.println("no WASI module produced");
                KofCliSupport.cleanup(tempDir);
                System.exit(1);
                return;
            }
            String host = WasiRunner.hostName();
            if (host == null) {
                System.err.println("run: --target wasi needs a WASI host (wasmtime or node:wasi),"
                        + " and none was found on this machine;"
                        + " install one with scripts/provision-wasmtime.sh"
                        + " (or put 'node' on the PATH), or use"
                        + " 'kof build --target wasi' and run the module yourself");
                KofCliSupport.cleanup(tempDir);
                System.exit(1);
                return;
            }
            // os argumentos do USUARIO (o argv[0] do host e' o nome do
            // programa — o runtime WASI o descarta, a MESMA lei do
            // `main(String[] args)` da JVM: o programa ve args[0] = o
            // primeiro argumento digitado, medido contra o oráculo JVM)
            List<String> wasiArgs = new ArrayList<>();
            for (int i = argStart; i < args.length; i++) {
                wasiArgs.add(args[i]);
            }
            try {
                WasiRunner.run(wasm, wasiArgs, tempDir);
            } catch (java.io.IOException e) {
                System.err.println("failed to execute the WASI module: " + e.getMessage());
                KofCliSupport.cleanup(tempDir);
                System.exit(1);
            }
            return;
        }

        // M-8 (#1135, D-NATIVE-MACOS): o alvo `native.mac` produz um Mach-O —
        // executá-lo exige um host macOS (o runner M-7). Um `kof run` num host
        // não-Apple emitiria o binário e falharia ao executá-lo; a recusa
        // NOMEADA diz onde ele roda (nunca um "exec format error" cru).
        if (target == Target.NATIVE_MACOS) {
            if (!NativeProfile.isAppleHost()) {
                System.err.println("run: --target native.mac produces a Mach-O executable;"
                        + " it runs on macOS (the M-7 runner) — this host is not Apple."
                        + " Use `kof build --target native.mac` to emit the artifact.");
                KofCliSupport.cleanup(tempDir);
                System.exit(1);
                return;
            }
            Path bin = tempDir.resolve("Default/Main");
            if (!Files.exists(bin)) {
                System.err.println("no macOS binary produced");
                KofCliSupport.cleanup(tempDir);
                System.exit(1);
                return;
            }
            List<String> cmd = new ArrayList<>();
            cmd.add(bin.toString());
            for (int i = argStart; i < args.length; i++) cmd.add(args[i]);
            KofCliSupport.executeProcess(cmd, tempDir);
            return;
        }

        // Target nativo: executa o ELF produzido — não há classes JVM aqui
        if (target == Target.NATIVE) {
            Path bin = tempDir.resolve("Default/Main");
            if (!Files.exists(bin)) {
                System.err.println("no native binary produced");
                KofCliSupport.cleanup(tempDir);
                System.exit(1);
                return;
            }
            List<String> cmd = new ArrayList<>();
            cmd.add(bin.toString());
            for (int i = argStart; i < args.length; i++) cmd.add(args[i]);
            KofCliSupport.executeProcess(cmd, tempDir);
            return;
        }

        String className = KofCliSupport.findMainClass(tempDir);
        if (System.getProperty("kof.trace") != null) {
            System.err.println("LAUNCH className=" + className + " dir=" + tempDir);
        }
        if (className == null) {
            System.err.println("no main class found");
            KofCliSupport.cleanup(tempDir);
            System.exit(1);
            return;
        }
        List<String> javaArgs = new ArrayList<>();
        javaArgs.add(KofCliSupport.javaExecutable());
        javaArgs.addAll(KofStdio.inheritedJvmFlags());
        javaArgs.addAll(jvmOptions);   // #855
        javaArgs.add("-Dkof.root=" + file.toAbsolutePath().normalize().getParent());
        String jvmCp = tempDir.toString();
        if (useDeps) {
            try {
                String depsCp = Deps.classpath();
                if (!depsCp.isBlank()) jvmCp += java.io.File.pathSeparator + depsCp;
            } catch (IOException ignored) {
            }
        }
        if (!autoDbCp.isBlank()) jvmCp += java.io.File.pathSeparator + autoDbCp;
        // §556: o launcher da JVM mascara qualquer falha de load/link da classe
        // principal como "os componentes de runtime do JavaFX nao foram
        // encontrados"; o wrapper de diagnostico invoca main por reflexao e
        // expoe a causa real (sem ele, o launch direto historico e mantido).
        KofCliSupport.appendJvmLaunch(javaArgs, jvmCp, className);
        for (int i = argStart; i < args.length; i++) javaArgs.add(args[i]);
        KofCliSupport.executeProcess(javaArgs, tempDir, appEnv);
    }

    /** §534: existing jar files a `--target js` run must put on the JVM
     *  classpath so the in-process KofJS guest can reach JDBC via
     *  DriverManager — declared deps (`--deps`) plus the auto-provisioned
     *  driver for the scheme(s) used in the program, exactly like the JVM
     *  path builds for its child. Deduplicated; non-existent entries dropped. */
    private static List<Path> jsDriverJars(boolean useDeps, Path file) throws IOException {
        java.util.LinkedHashSet<Path> seen = new java.util.LinkedHashSet<>();
        if (useDeps) {
            addJarEntries(seen, Deps.classpath());
        }
        addJarEntries(seen, DbDrivers.provision(Path.of("."), file));
        return new ArrayList<>(seen);
    }

    private static void addJarEntries(java.util.Set<Path> out, String classpath) {
        if (classpath == null || classpath.isBlank()) return;
        for (String part : classpath.split(java.util.regex.Pattern.quote(java.io.File.pathSeparator))) {
            if (part.isBlank()) continue;
            Path p = Path.of(part);
            if (Files.isRegularFile(p)) out.add(p.toAbsolutePath().normalize());
        }
    }

    private static String joinPaths(List<Path> paths) {
        StringBuilder sb = new StringBuilder();
        for (Path p : paths) {
            if (sb.length() > 0) sb.append(java.io.File.pathSeparator);
            sb.append(p);
        }
        return sb.toString();
    }

    /** §534: re-exec is only safe when `dev.kof.cli.Main` resolves from
     *  `java.class.path` (true from the distribution/`-cp`; some
     *  reflection/IDE runners hand the JVM a booter jar instead). The guard
     *  property `kof.js.driver.cp` marks the re-exec child so it never loops. */
    private static boolean cliReExecCapable() {
        if (System.getProperty("kof.js.driver.cp") != null) return false;
        String cp = System.getProperty("java.class.path", "");
        if (cp.isBlank()) return false;
        try {
            java.security.CodeSource cs = CmdRun.class.getProtectionDomain().getCodeSource();
            if (cs == null || cs.getLocation() == null) return false;
            Path loc = Path.of(cs.getLocation().toURI()).toAbsolutePath().normalize();
            for (String part : cp.split(java.util.regex.Pattern.quote(java.io.File.pathSeparator))) {
                if (part.isBlank()) continue;
                try {
                    if (Path.of(part).toAbsolutePath().normalize().equals(loc)) return true;
                } catch (RuntimeException ignored) {
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }
}
