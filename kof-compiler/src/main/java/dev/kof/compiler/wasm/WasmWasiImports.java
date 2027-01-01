package dev.kof.compiler.wasm;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** WasmWasiImports — os imports WASI preview1 do modulo (fase 4, #776): so
 * entra o que o programa usa (o import nao-grantado recusaria no HOST, nao
 * aqui). O `fd_write` e' o mesmo import do stdout. */
final class WasmWasiImports {

    private WasmWasiImports() {
    }

    static List<WasmImport> build(boolean usesArgs, boolean usesClockHost,
            boolean usesRandomHost, Set<String> ioFaces) {
        List<WasmImport> all = new ArrayList<>();
        all.add(WasmImport.wasi("fd_write", List.of(0x7f, 0x7f, 0x7f, 0x7f), List.of(0x7f)));
        all.add(WasmImport.wasi("proc_exit", List.of(0x7f), List.of()));
        if (usesArgs) {
            all.add(WasmImport.wasi("args_sizes_get", List.of(0x7f, 0x7f), List.of(0x7f)));
            all.add(WasmImport.wasi("args_get", List.of(0x7f, 0x7f), List.of(0x7f)));
        }
        if (usesClockHost) {
            all.add(WasmImport.wasi("clock_time_get", List.of(0x7f, 0x7e, 0x7f), List.of(0x7f)));
        }
        if (usesRandomHost) {
            all.add(WasmImport.wasi("random_get", List.of(0x7f, 0x7f), List.of(0x7f)));
        }
        if (!ioFaces.isEmpty()) {
            all.add(WasmWasiFs.pathOpen());
            all.add(WasmWasiFs.pathFilestatGet());
            all.add(WasmWasiFs.fdRead());
            all.add(WasmWasiFs.fdClose());
        }
        return List.copyOf(all);
    }
}
