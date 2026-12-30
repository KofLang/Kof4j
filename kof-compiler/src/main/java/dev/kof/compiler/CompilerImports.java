package dev.kof.compiler;
import dev.kof.compiler.parser.Lexer;
import dev.kof.compiler.parser.Parser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Expansão de imports de pacotes Kof (código Kof em outras pastas):
 * resolução transitiva relativa à raiz do módulo. Puro — recebe o
 * estado (moduleRoot/currentDiagnostics/declarationPackages) por parâmetro.
 */
public final class CompilerImports {

    private CompilerImports() {}

    static CompilationUnitNode expandKofImports(CompilationUnitNode unit,
                                            Path moduleRoot,
                                            DiagnosticCollector currentDiagnostics,
                                            java.util.Map<AstNode, String> declarationPackages) {
        return expandKofImports(unit, moduleRoot, currentDiagnostics, declarationPackages, null);
    }

    static CompilationUnitNode expandKofImports(CompilationUnitNode unit,
                                            Path moduleRoot,
                                            DiagnosticCollector currentDiagnostics,
                                            java.util.Map<AstNode, String> declarationPackages,
                                            ExternalClasspath externalClasspath) {
        return expandKofImports(unit, moduleRoot, currentDiagnostics, declarationPackages,
                externalClasspath, List.of());
    }

    static CompilationUnitNode expandKofImports(CompilationUnitNode unit,
                                            Path moduleRoot,
                                            DiagnosticCollector currentDiagnostics,
                                            java.util.Map<AstNode, String> declarationPackages,
                                            ExternalClasspath externalClasspath,
                                            List<Path> dependencySourceRoots) {
        return expandKofImports(unit, moduleRoot, currentDiagnostics, declarationPackages,
                externalClasspath, dependencySourceRoots, List.of());
    }

    static CompilationUnitNode expandKofImports(CompilationUnitNode unit,
                                            Path moduleRoot,
                                            DiagnosticCollector currentDiagnostics,
                                            java.util.Map<AstNode, String> declarationPackages,
                                            ExternalClasspath externalClasspath,
                                            List<Path> dependencySourceRoots,
                                            List<Path> compiledSources) {
        return expandKofImports(unit, moduleRoot, currentDiagnostics, declarationPackages,
                externalClasspath, dependencySourceRoots, compiledSources, null, compiledSources);
    }

    static CompilationUnitNode expandKofImports(CompilationUnitNode unit,
                                            Path moduleRoot,
                                            DiagnosticCollector currentDiagnostics,
                                            java.util.Map<AstNode, String> declarationPackages,
                                            ExternalClasspath externalClasspath,
                                            List<Path> dependencySourceRoots,
                                            List<Path> compiledSources,
                                            FileImports fileImports) {
        return expandKofImports(unit, moduleRoot, currentDiagnostics, declarationPackages,
                externalClasspath, dependencySourceRoots, compiledSources, fileImports, compiledSources);
    }

    /** §809: {@code fileImports} (nullable) records each library file's own imports. */
    static CompilationUnitNode expandKofImports(CompilationUnitNode unit,
                                            Path moduleRoot,
                                            DiagnosticCollector currentDiagnostics,
                                            java.util.Map<AstNode, String> declarationPackages,
                                            ExternalClasspath externalClasspath,
                                            List<Path> dependencySourceRoots,
                                            List<Path> compiledSources,
                                            FileImports fileImports,
                                            List<Path> entrySources) {
        java.util.Set<String> visitedDirs = new java.util.HashSet<>();
        // §1207: um arquivo já compilado como fonte não pode ser LIDO de novo
        // por import de DIRETÓRIO (o `P.kf` compilado voltava com o pacote
        // derivado errado, PKG004); o import por nome de tipo segue normal.
        java.util.Set<String> compiledFiles = new java.util.HashSet<>();
        for (Path compiled : compiledSources) {
            compiledFiles.add(compiled.toAbsolutePath().normalize().toString());
        }
        // #628 (root cause): a file already compiled in `sources` must NEVER be
        // re-parsed through an import — the import copy loses the package
        // (a class constant `Rotulo` instead of `dominio/Rotulo` -> the JVM
        // aborts with NoClassDefFoundError at load) and re-registers top-level
        // functions (SEM047/SEM057). Seed the per-path dedup with them.
        for (Path compiled : compiledSources) {
            visitedDirs.add(compiled.toAbsolutePath().normalize().toString());
        }
        // Raízes de biblioteca depois do módulo local: stdlib oficial PRIMEIRO, depois as fontes
        // de dependências (#566 opção b) — uma dependência nunca sombreia a stdlib.
        List<Path> libraryRoots = new ArrayList<>();
        Path officialLibraryRoot = officialLibraryRoot();
        // §1203: com a entrada numa pasta de pacote, o IRMÃO de origem também é
        // uma raiz — só o caminho de resolução, depois da biblioteca oficial
        // (a oficial não é sombreada, como a de dependência).
        if (ImportRoots.shadowsEntryPackage(entrySources, moduleRoot)
                && entrySources != null && !entrySources.isEmpty() && moduleRoot.getParent() != null) {
            libraryRoots.add(moduleRoot.getParent().toAbsolutePath().normalize());
        }
        if (officialLibraryRoot != null) libraryRoots.add(officialLibraryRoot);
        if (dependencySourceRoots != null) {
            for (Path r : dependencySourceRoots) {
                Path root = r.toAbsolutePath().normalize();
                if (Files.isDirectory(root) && !libraryRoots.contains(root)) libraryRoots.add(root);
            }
        }
        // Fase 1 (PKG007): grafo import → imports do arquivo (fechado após
        // a expansão; ciclos detectados globalmente ao fim do loop).
        java.util.Map<String, java.util.Set<String>> graph = new java.util.HashMap<>();
        List<AstNode> decls = new ArrayList<>(unit.declarations());
        List<String> imports = new ArrayList<>(unit.imports());
        java.util.ArrayDeque<String> queue = new java.util.ArrayDeque<>(imports);
        int rounds = 0;
        while (!queue.isEmpty() && rounds++ < 256) {
            String imp = queue.poll();
            boolean wildcard = imp.endsWith(".*");
            if (wildcard) {
                imp = imp.substring(0, imp.length() - 2);
            }
            Path resolutionRoot = moduleRoot;
            // §1203 (23/11): um módulo cujo próprio diretório é uma pasta de
            // pacote (o LCA dos pais é `enois/`) não resolve `enois.X` — a
            // raiz de import sobe um nível, como `CompilerPipeline.rootFor`.
            if (ImportRoots.structuralEntryDirectory(entrySources, moduleRoot)) {
                resolutionRoot = moduleRoot.getParent();
            }
            Path pkgDir = resolutionRoot != null
                    ? resolutionRoot.resolve(imp.replace('.', '/'))
                    : Path.of(imp.replace('.', '/'));
            if (!Files.isDirectory(pkgDir)) {
                for (Path libRoot : libraryRoots) {
                    Path libPackage = libRoot.resolve(imp.replace('.', '/'));
                    if (Files.isDirectory(libPackage)) {
                        pkgDir = libPackage;
                        resolutionRoot = libRoot;
                        break;
                    }
                }
            }
            // Try directory import first (import a.b -> whole package a/b)
            if (Files.isDirectory(pkgDir)) {
                String dirKey = pkgDir.toAbsolutePath().normalize().toString();
                if (!visitedDirs.add(dirKey)) {
                    continue;
                }
                graph.computeIfAbsent(imp, k -> new java.util.HashSet<>());
                try (var stream = Files.walk(pkgDir, 1)) {
                    // F7.2 (07/10): o import resolve a MESMA unidade canônica
                    // em qualquer superfície — `.kf`/`.kof`/`.ptkf` convivem no
                    // pacote; a extensão do arquivo encontrado decide o perfil
                    // (nunca heurística de conteúdo, `D-PORTUKOF` regra-ouro).
                    for (Path kf : stream.filter(p -> isKofExtSource(p.getFileName().toString()))
                            .sorted(java.util.Comparator.comparing(p -> p.getFileName().toString()))
                            .toList()) {
                        if (compiledFiles.contains(kf.toAbsolutePath().normalize().toString())) {
                            // #1207 (o §1207 face): a CÓPIA DO ARQUIVO NA BIBLIOTECA
                            // OFICIAL pode carregar imports que a cópia do módulo
                            // NÃO tem (o caso Énois: o arquivo duplicado importa
                            // o tipo que o IRMÃO usa como PARÂMETRO). A lib é a
                            // autoridade do import-graph: os imports dela entram
                            // na fila mesmo quando a cópia do módulo vence — as
                            // declarações NÃO são re-lidas (o dedup cuida).
                            for (Path libRoot : libraryRoots) {
                                if (moduleRoot == null) continue;
                                Path twin = libRoot.resolve(
                                        moduleRoot.toAbsolutePath().normalize()
                                                .relativize(kf.toAbsolutePath().normalize()));
                                if (!Files.isRegularFile(twin)) continue;
                                try {
                                    String twinCode = Files.readString(twin);
                                    String twinName = twin.getFileName().toString();
                                    dev.kof.compiler.lang.LanguageProfile tp =
                                            dev.kof.compiler.lang.LanguageProfile.forFileName(twinName);
                                    DiagnosticCollector ts = new DiagnosticCollector();
                                    Parser tpar = new Parser(new Lexer(twinCode, twinName, ts, tp).tokenize(), ts, twinName, tp);
                                    CompilationUnitNode tu = dev.kof.compiler.lang.PortuKofParity.normalize(tp, tpar.parse());
                                    if (ts.hasErrors() || tu == null) continue;
                                    if (fileImports != null) fileImports.record(tu);
                                    for (String libImp : tu.imports()) {
                                        String impKey = libImp.endsWith(".*")
                                                ? libImp.substring(0, libImp.length() - 2) : libImp;
                                        graph.computeIfAbsent(imp, k -> new java.util.HashSet<>()).add(impKey);
                                        if (!imports.contains(libImp)) { imports.add(libImp); queue.add(libImp); }
                                    }
                                } catch (IOException ignored) {
                                }
                            }
                            continue; // §1207: já é fonte da unidade
                        }
                        if (!visitedDirs.add(kf.toAbsolutePath().normalize().toString())) {
                            continue; // #628: file already compiled or already imported
                        }
                        String code = Files.readString(kf);
                        String fileName = kf.getFileName().toString();
                        dev.kof.compiler.lang.LanguageProfile profile =
                                dev.kof.compiler.lang.LanguageProfile.forFileName(fileName);
                        DiagnosticCollector silent = new DiagnosticCollector();
                        Parser parser = new Parser(new Lexer(code, fileName, silent, profile).tokenize(),
                                silent, fileName, profile);
                        CompilationUnitNode libUnit = dev.kof.compiler.lang.PortuKofParity.normalize(
                                profile, parser.parse());
                        if (silent.hasErrors()) {
                            // §CodeQL deref-null: same null-tolerance of the
                            // PKG003/PKG004 branches below (lines 74/95/126).
                            if (currentDiagnostics != null) {
                                for (Diagnostic d : silent.getDiagnostics()) currentDiagnostics.report(d);
                            }
                            continue;
                        }
                        String expectedPkg = (resolutionRoot != null
                                && resolutionRoot.equals(moduleRoot)
                                && dirKey.equals(resolutionRoot.toAbsolutePath().normalize().toString()))
                                ? "" : imp;
                        if (!libUnit.packageName().isEmpty()
                                && !libUnit.packageName().equals(expectedPkg)
                                && currentDiagnostics != null) {
                            currentDiagnostics.error(kf.toString(), 0, 0, 0,
                                    "package '" + libUnit.packageName()
                                            + "' does not match the import directory ('"
                                            + expectedPkg + "')",
                                    "PKG004");
                            continue;
                        }
                        for (String libImp : libUnit.imports()) {
                            String impKey = libImp.endsWith(".*")
                                    ? libImp.substring(0, libImp.length() - 2) : libImp;
                            graph.computeIfAbsent(imp, k -> new java.util.HashSet<>()).add(impKey);
                            if (!imports.contains(libImp)) { imports.add(libImp); queue.add(libImp); }
                        }
                        if (fileImports != null) fileImports.record(libUnit);
                        for (AstNode d : libUnit.declarations()) {
                            declarationPackages.put(d, libUnit.packageName());
                            decls.add(d);
                        }
                    }
                } catch (IOException e) {
                    if (currentDiagnostics != null) {
                        currentDiagnostics.error("", 0, 0, 0,
                                "import '" + imp + "' could not be read: " + e.getMessage(), "PKG003");
                    }
                }
                continue;
            }
            // File import (import a.b.C -> single file a/b/C.kf, .ptkf ou .kof)
            // #1268: a single-segment import (`import lib`) is a FILE import of
            // `lib.kf` at the root too — the PKG006 message always promised
            // "lib/ or lib.kf under the root" and the EBNF admits a bare id.
            int lastDot = imp.lastIndexOf('.');
            String pkgPart = lastDot > 0 ? imp.substring(0, lastDot) : "";
            String filePart = lastDot > 0 ? imp.substring(lastDot + 1) : imp;
            {
                Path pkgPath = moduleRoot != null ? moduleRoot.resolve(pkgPart.replace('.', '/')) : Path.of(pkgPart.replace('.', '/'));
                Path kfFile = firstKofExtFile(pkgPath, filePart);
                if (kfFile == null) {
                    for (Path libRoot : libraryRoots) {
                        Path candidate = firstKofExtFile(
                                libRoot.resolve(pkgPart.replace('.', '/')), filePart);
                        if (candidate != null) { kfFile = candidate; break; }
                    }
                }
                if (kfFile != null) {
                    String pkgKey = kfFile.toAbsolutePath().normalize().toString();
                    if (!visitedDirs.add(pkgKey)) {
                        continue;
                    }
                    // #1207: os IRMÃOS DO PACOTE no MÓDULO também são lidos —
                    // a semântica do módulo mesclado: os tipos do pacote
                    // resolvem MUTUAMENTE (o Esq usa o `Lib` que o IRMÃO Dup do
                    // MESMO pacote importa). Os imports dos IRMÃOS DA LIB não
                    // entram (o PKG007 auto-ref medido: o pacote da lib importa
                    // o próprio pacote e vira ciclo) — só os do módulo.
                    Path modulePkgDir = moduleRoot != null
                            ? moduleRoot.resolve(pkgPart.replace('.', '/')) : null;
                    if (modulePkgDir != null && Files.isDirectory(modulePkgDir)) {
                        try (var sib = Files.walk(modulePkgDir, 1)) {
                            for (Path sibF : sib.filter(x -> isKofExtSource(x.getFileName().toString())).toList()) {
                                if (sibF.toAbsolutePath().normalize().equals(kfFile.toAbsolutePath().normalize())) continue;
                                if (compiledFiles.contains(sibF.toAbsolutePath().normalize().toString())) continue;
                                // #1208b P2: the per-FILE record (visitedDirs, seeded with the
                                // compiled sources) must also gate the sibling walk — otherwise a
                                // sibling read here AND later imported directly adds its
                                // declarations TWICE (SEM047 "already defined"). Adding it here
                                // makes the file-branch (line ~265) skip the re-read.
                                if (!visitedDirs.add(sibF.toAbsolutePath().normalize().toString())) continue;
                                try {
                                    String sibCode = Files.readString(sibF);
                                    String sibName = sibF.getFileName().toString();
                                    dev.kof.compiler.lang.LanguageProfile sp =
                                            dev.kof.compiler.lang.LanguageProfile.forFileName(sibName);
                                    DiagnosticCollector sds = new DiagnosticCollector();
                                    Parser spar = new Parser(new Lexer(sibCode, sibName, sds, sp).tokenize(), sds, sibName, sp);
                                    CompilationUnitNode su = dev.kof.compiler.lang.PortuKofParity.normalize(sp, spar.parse());
                                    if (sds.hasErrors() || su == null) continue;
                                    if (fileImports != null) fileImports.record(su);
                                    // #1208b P1: attribute the SIBLING's imports to the sibling
                                    // itself (e.g. a.B), NOT to the current file (imp = a.A) — a
                                    // same-package mutual import must not create a false self-edge
                                    // (PKG007 "import auto-referente"). The direct file self-import
                                    // comes from the file's OWN import (below), so that frozen
                                    // check is preserved.
                                    String sibBase = sibName.replaceAll("\\.[^.]+$", "");
                                    String sibQualified = (su.packageName() == null || su.packageName().isEmpty())
                                            ? sibBase : su.packageName() + "." + sibBase;
                                    for (String libImp : su.imports()) {
                                        String impKey = libImp.endsWith(".*")
                                                ? libImp.substring(0, libImp.length() - 2) : libImp;
                                        graph.computeIfAbsent(sibQualified, k -> new java.util.HashSet<>()).add(impKey);
                                        if (!imports.contains(libImp)) { imports.add(libImp); queue.add(libImp); }
                                    }
                                    for (AstNode d : su.declarations()) {
                                        declarationPackages.put(d, su.packageName());
                                        decls.add(d);
                                    }
                                } catch (IOException ignored) {
                                }
                            }
                        } catch (IOException ignored) {
                        }
                    }
                    for (Path libRoot : libraryRoots) {
                        Path twin = libRoot.resolve(pkgPart.replace('.', '/'))
                                .resolve(kfFile.getFileName().toString());
                        if (!Files.isRegularFile(twin)) continue;
                        try {
                            String twinCode = Files.readString(twin);
                            String twinName = twin.getFileName().toString();
                            dev.kof.compiler.lang.LanguageProfile tp =
                                    dev.kof.compiler.lang.LanguageProfile.forFileName(twinName);
                            DiagnosticCollector ts = new DiagnosticCollector();
                            Parser tpar = new Parser(new Lexer(twinCode, twinName, ts, tp).tokenize(), ts, twinName, tp);
                            CompilationUnitNode tu = dev.kof.compiler.lang.PortuKofParity.normalize(tp, tpar.parse());
                            if (ts.hasErrors() || tu == null) continue;
                            if (fileImports != null) fileImports.record(tu);
                            for (String libImp : tu.imports()) {
                                String impKey = libImp.endsWith(".*")
                                        ? libImp.substring(0, libImp.length() - 2) : libImp;
                                graph.computeIfAbsent(imp, k -> new java.util.HashSet<>()).add(impKey);
                                if (!imports.contains(libImp)) { imports.add(libImp); queue.add(libImp); }
                            }
                        } catch (IOException ignored) {
                        }
                    }
                    try {
                        String code = Files.readString(kfFile);
                        String fileName = kfFile.getFileName().toString();
                        dev.kof.compiler.lang.LanguageProfile profile =
                                dev.kof.compiler.lang.LanguageProfile.forFileName(fileName);
                        DiagnosticCollector silent = new DiagnosticCollector();
                        Parser parser = new Parser(new Lexer(code, fileName, silent, profile).tokenize(),
                                silent, fileName, profile);
                        CompilationUnitNode libUnit = dev.kof.compiler.lang.PortuKofParity.normalize(
                                profile, parser.parse());
                        if (silent.hasErrors()) {
                            if (currentDiagnostics != null) {
                                for (Diagnostic d : silent.getDiagnostics()) currentDiagnostics.report(d);
                            }
                            continue;
                        }
                        if (!libUnit.packageName().isEmpty()
                                && !libUnit.packageName().equals(pkgPart)
                                && currentDiagnostics != null) {
                            currentDiagnostics.error(kfFile.toString(), 0, 0, 0,
                                    "package '" + libUnit.packageName() + "' does not match the import directory ('" + pkgPart + "')",
                                    "PKG004");
                            continue;
                        }
                        for (String libImp : libUnit.imports()) {
                            String impKey = libImp.endsWith(".*")
                                    ? libImp.substring(0, libImp.length() - 2) : libImp;
                            graph.computeIfAbsent(imp, k -> new java.util.HashSet<>()).add(impKey);
                            if (!imports.contains(libImp)) { imports.add(libImp); queue.add(libImp); }
                        }
                        if (fileImports != null) fileImports.record(libUnit);
                        for (AstNode d : libUnit.declarations()) {
                            declarationPackages.put(d, libUnit.packageName());
                            decls.add(d);
                        }
                    } catch (IOException e) {
                        if (currentDiagnostics != null) {
                            currentDiagnostics.error("", 0, 0, 0,
                                    "import '" + imp + "' could not be read: " + e.getMessage(), "PKG003");
                        }
                    }
                    continue;
                }
            }
            // Fase 1 (plataforma): import que não é externo (std/interop)
            // e não resolveu nem em diretório nem em arquivo → PKG006
            // (antes era silencioso e o erro só aparecia como SEM011).
            // §134: EXTERNO de verdade inclui o que está nos entries do
            // ExternalClasspath (--classpath/--deps: qualquer pacote — gson,
            // postgres, lib interna). A whitelist de prefixos abaixo só cobre
            // os namespaces estáticos; sem consultar os jars carregados, um
            // import legítimo de dependência virava PKG006.
            if (!isExternalImport(imp)
                    && (externalClasspath == null
                        || !externalClasspath.knowsImport(imp, wildcard))
                    && currentDiagnostics != null) {
                currentDiagnostics.error("", 0, 0, 0,
                        "import '" + imp + "' not found in the module"
                                + " (expected " + imp.replace('.', '/') + "/ or "
                                + imp.replace('.', '/') + ".kf under the root"
                                + " or the official libraries)",
                        "PKG006");
            }
            // import externo (android.* etc.) — ignora
            continue;
        }
        // Fase 1 (PKG007): AUTO-IMPORT direto é diagnóstico (arquivo que
        // importa a si mesmo). IMPORT MÚTUO entre pacotes (a.X ↔ b.Y) é
        // LEGÍTIMO no modelo de unidade mergeada — provado por
        // PackagesE2ETest.moduleRootDerivedFromCommonAncestor (congelado);
        // ciclos gerais NÃO são erro aqui.
        if (currentDiagnostics != null) {
            for (var e : graph.entrySet()) {
                if (e.getValue().contains(e.getKey())) {
                    currentDiagnostics.error("", 0, 0, 0,
                            "import auto-referente: '" + e.getKey()
                                    + "' importa a si mesmo",
                            "PKG007");
                }
            }
        }
        java.util.Map<String, String> seen = new java.util.HashMap<>();
        java.util.Map<String, String> seenFile = new java.util.HashMap<>();
        for (AstNode d : decls) {
            String n = declarationName(d);
            if (n == null) continue;
            String pkg = declarationPackages.getOrDefault(d, unit.packageName());
            String prev = seen.get(n);
            String file = d.position() != null ? d.position().file() : "";
            if (prev != null && prev.equals(pkg)
                    && !java.util.Objects.equals(seenFile.get(n), file)) {
                // Mesmo nome simples no MESMO pacote vindo de ARQUIVOS
                // diferentes é colisão real. A mesma declaração re-adicionada
                // via import transitivo (fonte explícita + import) não é.
                if (currentDiagnostics != null) {
                    currentDiagnostics.error(d,
                            "duplicate type name '" + n + "' in package '" + pkg + "'",
                            "PKG005");
                }
            }
            seen.putIfAbsent(n, pkg);
            seenFile.putIfAbsent(n, file);
        }
        return new CompilationUnitNode(unit.position(), unit.packageName(),
                imports, decls);
    }

    private static Path officialLibraryRoot() {
        String installDir = System.getProperty("kof.install.dir", "").trim();
        if (installDir.isEmpty()) return null;

        Path root = Path.of(installDir).resolve("lib").resolve("kof-libs")
                .toAbsolutePath().normalize();
        return Files.isDirectory(root) ? root : null;
    }

    static String declarationName(AstNode d) {
        if (d instanceof TypeDeclarationNode t) return t.name();
        if (d instanceof FunctionDeclarationNode f) return f.name();
        return null;
    }

    /**
     * Fase 1 (PKG007): true se {@code from} alcança {@code to} no grafo de
     * imports (DFS com limite). Usado para detectar A→B→A quando um import
     * já visitado volta à fila.
     */
    static boolean reaches(java.util.Map<String, java.util.Set<String>> graph,
                           String from, String to) {
        return reachesDfs(graph, from, to, new java.util.HashSet<>(), 0);
    }

    private static boolean reachesDfs(java.util.Map<String, java.util.Set<String>> graph,
                                      String current, String to,
                                      java.util.Set<String> seen, int depth) {
        if (depth > 256 || seen.contains(current)) return false;
        seen.add(current);
        java.util.Set<String> next = graph.get(current);
        if (next == null) return false;
        if (next.contains(to)) return true;
        for (String n : next) {
            if (reachesDfs(graph, n, to, seen, depth + 1)) return true;
        }
        return false;
    }

    /**
     * Fase 1 (PKG006): namespaces que NÃO se resolvem no filesystem e são
     * legítimos — stdlib (kof.*), interop (android.*, java.*, jakarta.*,
     * androidx.*), wildcard de pacote externo (java.awt.*). Qualquer outra
     * coisa que não resolva em arquivo/dir sob a raiz é erro de import.
     */
    static boolean isExternalImport(String imp) {
        if (imp.startsWith("kof.")) return true;
        return imp.startsWith("android.") || imp.startsWith("androidx.")
                || imp.startsWith("java.") || imp.startsWith("jakarta.")
                || imp.startsWith("javax.") || imp.startsWith("kotlin.")
                || imp.startsWith("scala.")
                || JdkReflectionResolver.isExportedComSunImport(imp);
    }

    /**
     * F7.2 (07/10) — o MESMO filtro de extensão que a CLI usa para descobrir
     * fontes (`KofCliSupport.isKofSource`): a extensão é a autoridade do
     * perfil (`.ptkf` é PortuKof; `.kf`/`.kof` são Kof). Cópia local mínima
     * porque o resolver vive no compilador e a CLI não é dependência.
     */
    static boolean isKofExtSource(String fileName) {
        String n = fileName.toLowerCase();
        return n.endsWith(".kf") || n.endsWith(".kof") || n.endsWith(".ptkf");
    }

    /** Arquivo-fonte do nome-base num diretório; prioridade .kf → .ptkf → .kof. */
    static Path firstKofExtFile(Path dir, String base) {
        for (String ext : new String[]{".kf", ".ptkf", ".kof"}) {
            Path cand = dir.resolve(base + ext);
            if (Files.isRegularFile(cand)) return cand;
        }
        // §1200 (23/11, app do Énois): o tipo pode morar num arquivo de OUTRO
        // nome do pacote (`enois/Communities.kf` declara `CommunitiesScreen`).
        // O import abre esse arquivo — os irmãos que ele declara também resolvem.
        // Sem declarante em canto nenhum: null (PKG006 continua honesto).
        return filesDeclaringType(dir, base);
    }

    /** O arquivo (topo de `dir`) que declara `type` como classe/record/interface/
     *  enum; null quando nenhum. Lê o cabeçalho de cada `.kf` do pacote. */
    static Path filesDeclaringType(Path dir, String type) {
        if (!Files.isDirectory(dir)) { return null; }
        String quote = java.util.regex.Pattern.quote(type);
        var pattern = java.util.regex.Pattern.compile(
                "(?m)^\\s*(?:public\\s+)?(?:class|record|interface|enum)\\s+" + quote + "\\b");
        try (var stream = Files.list(dir)) {
            for (Path f : stream.sorted().toList()) {
                if (!isKofExtSource(f.getFileName().toString()) || !Files.isRegularFile(f)) { continue; }
                if (pattern.matcher(Files.readString(f)).find()) { return f; }
            }
        } catch (IOException e) {
            return null;
        }
        return null;
    }
}
