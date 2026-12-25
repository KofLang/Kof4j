package dev.kof.compiler;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * §1203 (23/11, app do Énois): a raiz de import nunca é o próprio diretório de
 * uma fonte de ENTRADA. Num layout `r/app/Main.kf` + `r/enois/*.kf` o LCA dos
 * pais é `r/enois` (o diretório do irmão) e todo `import enois.X` morria em
 * PKG006; num layout `r/sub/Main.kf` + `r/enois/*.kf` (o harness que instala as
 * libs numa subpasta) é o mesmo caso via a busca nas bibliotecas. A regra sobe
 * a raiz enquanto um diretório cujo nome é um identificador Kof (pode ser
 * pacote) contiver uma fonte de entrada.
 */
final class ImportRoots {

    private ImportRoots() {}

    /**
     * §1203: a raiz é o diretório da entrada e ele é um PACOTE de verdade —
     * sem fontes próprias e sem subpasta com fontes (o `app/` só com o
     * `Main.kf`, ao lado do irmão `enois/`). O diretório do módulo
     * (`Main.kf` + `enois/`, `src/` + `app/`) fica como raiz.
     */
    static boolean structuralEntryDirectory(List<Path> entrySources, Path root) {
        if (!shadowsEntryPackage(entrySources, root)) return false;
        if (hasSubdirectoryWithSources(root, 2)) return false;
        // #1201 (a regressão do display `sem012.B`): subir SEM irmão qualifica
        // a PRÓPRIA entrada — `tmp/sem012/Main.kf` (sem kof.toml, sem irmão)
        // tinha raiz = o dir dela (pacote "" histórico) e as mensagens
        // mostravam `B`; com a subida cega a entrada ganhou o pacote `sem012`
        // e 9 contratos (o display, o JS do Base genérico, o link x86 dos
        // decoders) regrediram. O caso §1203 real tem um IRMÃO — só sobe
        // quando o PAI do dir-pacote contém OUTRA pasta com fontes.
        return siblingPackageWithSources(root, importedPackages(entrySources));
    }

    /** O PAI de {@code root} contém outro diretório-pacote COM fontes Kof? */
    private static boolean siblingPackageWithSources(Path root) {
        return siblingPackageWithSources(root, null);
    }

    /**
     * #1209 (o IRMÃO RELEVANTE): o §1203 sobe a raiz do entry solto quando o
     * diretório do entry é um PACOTE de um módulo maior (o `app/` com o
     * irmão `enois/`). O irmão TEM de ser o PACOTE IMPORTADO pelo entry —
     * qualquer outra pasta com fontes no mesmo pai NÃO é o irmão (o `/tmp` de
     * uma máquina de teste tem meia dúzia de pastas soltas; o rise cego
     * fazia a entrada ganhar o pacote do nome do diretório e o símbolo do
     * record divergia entre a DEFINIÇÃO e a REFERÊNCIA — o `kof run`
     * linkava `&lt;dir&gt;_P_init_0` contra o `P_init_1` emitido).
     */
    private static boolean siblingPackageWithSources(Path root, java.util.Set<String> importedPackages) {
        Path parent = root.getParent();
        if (parent == null) return false;
        try (var files = java.nio.file.Files.list(parent)) {
            for (Path f : files.toList()) {
                if (!java.nio.file.Files.isDirectory(f)) continue;
                if (f.toAbsolutePath().normalize().equals(root.toAbsolutePath().normalize())) continue;
                if (importedPackages == null || importedPackages.isEmpty()) {
                    // o entry NÃO importa nenhum pacote: nenhum irmão é o
                    // pacote IRRELEVANTE dele — o rise não acontece.
                    return false;
                }
                // o irmão só conta se o entry IMPORTA o pacote dele
                Path name = f.getFileName();
                if (name == null || !importedPackages.contains(name.toString())) continue;
                if (hasSubdirectoryWithSources(f, 1)) return true;
                try (var inner = java.nio.file.Files.list(f)) {
                    for (Path g : inner.toList()) {
                        if (java.nio.file.Files.isRegularFile(g)
                                && CompilerImports.isKofExtSource(g.getFileName().toString())) return true;
                    }
                }
            }
        } catch (java.io.IOException e) {
            return false;
        }
        return false;
    }

    /** Os pacotes (primeiro segmento) importados pelos sources do entry. */
    private static java.util.Set<String> importedPackages(java.util.List<Path> entrySources) {
        java.util.Set<String> out = new java.util.HashSet<>();
        if (entrySources == null) return out;
        for (Path s : entrySources) {
            String code;
            try { code = java.nio.file.Files.readString(s); } catch (java.io.IOException e) { continue; }
            for (String line : code.split("\\R")) {
                String t = line.trim();
                if (!t.startsWith("import ")) continue;
                String spec = t.substring("import ".length()).trim();
                int sp = spec.indexOf(' ');
                if (sp >= 0) spec = spec.substring(0, sp);
                int dot = spec.indexOf('.');
                if (dot <= 0) continue;
                out.add(spec.substring(0, dot));
            }
        }
        return out;
    }

    /** Alguma subpasta de {@code dir} (até {@code depth}) tem uma fonte Kof? */
    private static boolean hasSubdirectoryWithSources(Path dir, int depth) {
        if (depth <= 0) return false;
        try (var files = java.nio.file.Files.list(dir)) {
            for (Path f : files.toList()) {
                if (!java.nio.file.Files.isDirectory(f)) continue;
                try (var inner = java.nio.file.Files.list(f)) {
                    for (Path g : inner.toList()) {
                        if (java.nio.file.Files.isRegularFile(g)
                                && CompilerImports.isKofExtSource(g.getFileName().toString())) {
                            return true;
                        }
                    }
                }
                if (hasSubdirectoryWithSources(f, depth - 1)) return true;
            }
        } catch (java.io.IOException e) {
            return false;
        }
        return false;
    }

    /**
     * O diretório da entrada (pai das fontes) é um diretório de pacote e a raiz
     * o contém — a raiz de import sobe um nível. As fontes de entrada NÃO são
     * biblioteca: o caller passa as bibliotecas à parte.
     */
    static boolean shadowsEntryPackage(List<Path> entrySources, Path root) {
        if (root == null) return false;
        Path absRoot = root.toAbsolutePath().normalize();
        for (Path s : entrySources) {
            Path parent = s.toAbsolutePath().normalize().getParent();
            if (parent == null || !parent.startsWith(absRoot)) continue;
            Path name = parent.getFileName();
            if (name != null && ModuleRoots.isPackageSegment(name.toString())) return true;
        }
        return false;
    }
}
