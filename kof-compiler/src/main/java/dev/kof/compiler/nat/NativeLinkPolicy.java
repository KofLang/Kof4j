package dev.kof.compiler.nat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import dev.kof.compiler.KofLoadLiteral;
import dev.kof.compiler.KofOperation;

/**
 * Política de link nativo: o gate NATIVE003 do perfil freestanding (B-1) e a
 * detecção de wire MySQL por URL literal (link-by-use). Extraída de
 * NativeBackend pelo gate ≤500 (a classe cruzou 600 com o perfil UEFI, B-2);
 * responsabilidade própria: o que pode linkar, com quais libs, por quê.
 */
final class NativeLinkPolicy {

    private NativeLinkPolicy() {}

    /** Delega o assemble/link ao NativeAssembler (script/objcopy por perfil). */
    static void assemble(NativeBackend backend, Path asmFile, Path binFile) throws IOException {
        // #1191: um `extern "libX.so"` por NOME SIMPLES resolve PRIMEIRO nos
        // dirs de libs DISTRIBUÍDAS do módulo (a peça ModuleLibResolver); nada
        // achado = o `-l:` de sistema de sempre (o soname do SQLite etc.).
        backend.moduleLibResolver.resolve(backend.ffiLibs);
        // B-1: no perfil freestanding (x86_64) o link é estático e sem libc —
        // qualquer capacidade que precise de libc é RECUSADA com diagnóstico
        // (nunca um link que falha feio nem um binário que resolve em runtime).
        if (backend.freestanding && backend.target == dev.kof.compiler.Target.NATIVE
                && (backend.usesDb || backend.usesOrm || backend.usesMysql || backend.usesConcurrency
                        || backend.usesPow || backend.usesProcess || !backend.ffiLibs.isEmpty())) {
            throw new IOException("NATIVE003: perfil freestanding nao suporta libc (db/mysql/concurrency/pow/ffi/process) "
                    + "neste alvo; use o perfil host ou remova a dependencia");
        }
        // M-1 (#1135, D-NATIVE-MACOS): as faces ELF-only que o macOS ainda
        // NÃO tem. A medição é sobre o TEXTO EMITIDO (o mesmo texto que o
        // tradutor vai converter) — o perfil recusa com o diagnóstico
        // NOMEADO (R6) em vez de gerar um binário que falha em runtime.
        //   - o TLS ELF local-exec (`%fs:X@tpoff`) → a etapa M-4 (TLV ou
        //     pthread key);
        //   - o syscall CRU do Linux (o ABI Linux) → a etapa M-2 (a costura
        //     `kof_plat_*` sobre a libSystem).
        if (NativeProfile.active.isMacos()) {
            String asm = Files.readString(asmFile);
            List<String> tls = NativeMachO.elfTlsSites(asm);
            List<String> syscalls = NativeMachO.elfSyscallSites(asm);
            if (!tls.isEmpty() || !syscalls.isEmpty()) {
                StringBuilder msg = new StringBuilder("NATIVE005: o perfil macOS ainda nao tem ");
                if (!tls.isEmpty()) {
                    msg.append("a face de TLS (o ELF local-exec `%fs:...@tpoff` — a etapa M-4 do plano #1135: "
                            + "TLV ou pthread key); ");
                }
                if (!syscalls.isEmpty()) {
                    msg.append("a face de syscall (o ABI Linux cru — a etapa M-2 do plano #1135: "
                            + "a costura `kof_plat_*` sobre a libSystem; o allocator/mmap e a etapa M-3 "
                            + "e a concorrencia e a etapa M-5); ");
                }
                msg.append("o programa emite ").append(tls.size()).append(" site(s) de TLS e ")
                   .append(syscalls.size()).append(" syscall(s) crus");
                if (!syscalls.isEmpty()) {
                    msg.append(" (nos sites: ")
                       .append(String.join(", ", NativeMachO.elfSyscallOwners(asm))).append(")");
                }
                msg.append(" — o perfil macOS nao emite um binario "
                   + "que falha em runtime (R6); a migracao e a M-2 (a costura) e a M-4 (o TLS)");
                throw new IOException(msg.toString());
            }
        }
        // M-6 (#1135, D-NATIVE-MACOS): as faces de DB e de FFI AINDA NÃO têm
        // corpo macOS: o sqlite/mariadb e os `.so` dos `extern` não existem na
        // libSystem, e a linha de link do Mach-O não os carrega — o zig
        // responderia "undefined symbol: _sqlite3_*" (erro CRU). A recusa
        // NOMEIA a etapa (R6): a M-6 do plano #1135 é quem traz essas libs.
        // (A concorrência, o pow e os sockets SÃO libSystem — não entram aqui.)
        if (NativeProfile.active.isMacos()
                && (backend.usesDb || backend.usesOrm || !backend.ffiLibs.isEmpty())) {
            StringBuilder msg = new StringBuilder("NATIVE006: o perfil macOS ainda nao tem a face de ");
            if (backend.usesDb || backend.usesOrm) {
                msg.append("DB (sqlite) ");
            }
            if (!backend.ffiLibs.isEmpty()) {
                msg.append("FFI/extern ");
            }
            msg.append("— a etapa M-6 do plano #1135 (as libs do host nao estao na libSystem; "
                    + "o link Mach-O nao as carrega). Use o perfil host ou remova a dependencia; "
                    + "o alvo macOS sem ela compila e linka (as demais faces sao libSystem)");
            throw new IOException(msg.toString());
        }
        // M-7 (#1135, D-NATIVE-MACOS): o perfil macOS exige um toolchain
        // Mach-O. Ele pode ser o do host Apple (as/ld do Xcode) OU o
        // cross-toolchain do zig (`scripts/provision-macho-toolchain.sh`) —
        // que monta E linka um executável Mach-O de verdade neste host Linux
        // (o artefato importa da libSystem; só o RUN exige o macos-14).
        // Sem NENHUM dos dois a recusa continua HONESTA e nomeada (R6).
        if (NativeProfile.active.isMacos()
                && !NativeMachoToolchain.hostIsApple()
                && NativeMachoToolchain.zig() == null) {
            throw new IOException("NATIVE004: o perfil macOS exige um toolchain Mach-O "
                    + "(o as/ld do host Apple, ou o cross-toolchain do zig) — este host nao o tem "
                    + "— provisione-o com scripts/provision-macho-toolchain.sh "
                    + "(KOF_MACHO_HOME aponta a instalacao) ou use o perfil host; "
                    + "a EXECUCAO do artefato exige o runner macos-14 (a etapa M-7)");
        }
        // R2 fatia 1 (20/09): -lm AGORA é by-use como sqlite/mariadb/pthread —
        // o shim `call pow` do monolito virou WEAK (RuntimeMath `.weak pow`),
        // então linkar sem libm fecha; usaPow só quando a fonte chama
        // kof_math_pow (scan acima — único caminho ao shim). A história do
        // 7f174a6f (arg morto, link incondicional) mora aqui.
        NativeAssembler.assemble(asmFile, binFile, backend.usesDb || backend.usesOrm,
                backend.usesConcurrency, backend.ffiLibs, backend.usesPow, backend.freestanding);
    }

    /** Detecta o protocolo do URL de conexão quando é um literal em
     *  compile-time (intenção conhecida pelo compilador). Desde §523 (27/09)
     *  o wire mysql é auto-contido e NÃO exige lib no link (S0 recusa NOMEADA
     *  no runtime para o resto); o flag restante serve ao gate freestanding
     *  (sem sockets sem libc). URLs dinâmicos seguem conservadores (true). */
    static boolean connectsToMysql(int callIndex, List<KofOperation> ops) {
        for (int j = callIndex - 1; j >= 0 && j >= callIndex - 8; j--) {
            if (ops.get(j) instanceof KofLoadLiteral lit && lit.value() instanceof String url) {
                String u = url.toLowerCase();
                // §523: sem link-by-use de libmariadb — o wire nunca chamou a
                // lib (zero simbolo, medido via readelf); sem a flag, a prova
                // hermética linka em host sem a lib (CI).
                return u.startsWith("mysql://") || u.startsWith("mariadb://")
                        || u.startsWith("jdbc:mysql://");
            }
        }
        return true;
    }
}
