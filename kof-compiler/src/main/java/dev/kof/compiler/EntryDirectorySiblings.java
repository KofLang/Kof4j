package dev.kof.compiler;

import dev.kof.compiler.parser.Lexer;
import dev.kof.compiler.parser.Parser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * §1209 — os irmãos de uma ENTRADA SOLTA: a convenção `src/Main.kf` +
 * `src/Shared.kf` sem import, o mesmo layout que `kof run <dir>` coleta.
 * Um irmão que declara o próprio `main()` é outra entrada, não membro do
 * pacote, e fica de fora (as fixtures de teste moram todas no mesmo temp dir).
 */
final class EntryDirectorySiblings {

    private EntryDirectorySiblings() {}

    /**
     * §1209: uma entrada SOLTA compila junto os irmãos do SEU próprio diretório
     * (a convenção `src/Main.kf` + `src/Shared.kf` sem import). O CLI já coleta
     * a pasta; o harness de uma fonte não. Só o diretório da entrada (não
     * recursivo), só fontes Kof, e só quando o diretório pertence à raiz do
     * módulo — o mesmo layout que `kof run <dir>` entrega. Um irmão que declara
     * o PRÓPRIO `main()` é outro programa (as fixtures de teste moram todas no
     * mesmo temp dir), nunca membro do pacote: fica de fora.
     */
    static java.util.List<Path> collect(java.util.List<Path> sources, Path root) {
        if (sources.size() != 1 || root == null) return sources;
        Path entry = sources.get(0).toAbsolutePath().normalize();
        Path parent = entry.getParent();
        if (parent == null || !parent.startsWith(root.toAbsolutePath().normalize())) return sources;
        // Só um PROGRAMA (entrada com `main()`) coleta os irmãos: uma fonte de
        // biblioteca avulsa (sem main, ex.: dois snippets `record` no mesmo
        // temp dir de um teste) segue ISOLADA. A entrada do harness tem main.
        if (!declaresMainEntry(entry)) return sources;
        java.util.List<Path> merged = new java.util.ArrayList<>();
        merged.add(entry);
        if (!Files.isDirectory(parent)) return sources;
        try (var s = Files.list(parent)) {
            s.filter(Files::isRegularFile)
                    .filter(p -> CompilerImports.isKofExtSource(p.getFileName().toString()))
                    .map(p -> p.toAbsolutePath().normalize())
                    .filter(p -> !p.equals(entry))
                    .filter(p -> !declaresMainEntry(p))
                    .sorted(java.util.Comparator.comparing(Path::toString))
                    .forEach(merged::add);
        } catch (IOException ignored) {
            return sources;
        }
        return merged;
    }

    /** A fonte declara `main()`? (um irmão de diretório que declara `main()` é
     *  outra entrada, não parte do pacote; e uma entrada sem main não é um
     *  programa — os irmãos não são coletados). */
    private static boolean declaresMainEntry(Path file) {
        try {
            String code = Files.readString(file);
            String name = file.getFileName().toString();
            dev.kof.compiler.lang.LanguageProfile profile =
                    dev.kof.compiler.lang.LanguageProfile.forFileName(name);
            DiagnosticCollector silent = new DiagnosticCollector();
            Parser parser = new Parser(new Lexer(code, name, silent, profile).tokenize(),
                    silent, name, profile);
            CompilationUnitNode unit = dev.kof.compiler.lang.PortuKofParity.normalize(
                    profile, parser.parse());
            if (silent.hasErrors() || unit == null) return true;
            for (AstNode d : unit.declarations()) {
                if (d instanceof FunctionDeclarationNode fd && "main".equals(fd.name())) return true;
            }
            return false;
        } catch (IOException e) {
            return true;
        }
    }
}
