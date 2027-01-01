[English](graphics-sdl3-backend.md) | [Português](graphics-sdl3-backend.pt_BR.md)

# BACKEND de graphics SDL3 (a janela nativa + a face de software do WASI)

**Status:** **PROMOVIDO para `docs/` 09/12** — o DoD do próprio §4 ("promover a `docs/` só quando as duas faces estiverem verdes") está CUMPRIDO com prova executada; as duas fatias pousadas com seu E2E.
**Location:** `docs/graphics-sdl3-backend.pt_BR.md` (promovido de `docs/development/` 09/12 — o DoD que o próprio plano definiu, verificado pela lane deploy-flow/quality-gate)
**Owner:** contrato de referência — as duas faces estão COMPLETAS e validadas; o porte arm/risc é um plano NOVO por ordem da mantenedora (explicitamente não é este plano)
**Natureza:** plano de implementação CONCLUÍDO — estado real + o registro de fronteira (mantido como referência do contrato WASI)

last: PROMOVIDO 09/12 (o DoD verificado na ponta: face 1 `Sdl3BackendE2ETest` 6/6 na janela SDL3 real (`/usr/lib64/libSDL3.so.0.4.16`, headless `SDL_VIDEODRIVER=dummy`, leitura de pixel + a injeção determinística de tecla); face 2 `WasmWasiSoftwareBackendE2ETest` 2/2 (a face software P6 PPM do WASI, `fd621480d`); `GameExampleE2ETest` 1/1 (o app de exemplo usando as quatro faces — janela + sprite + teclado + mouse, pousado 28/11); `Sdl3FfiCrossE2ETest` verde com skips ambientais nomeados em hosts sem o sysroot kof-cross)
doing: (nenhum — o plano está CONCLUÍDO; as duas faces medidas, o app de exemplo roda)
next: o porte arm/risc começa em `docs/development/` por ordem da mantenedora ("depois quem quiser que porte pra arm/risc"); a face biblioteca do WASI segue as admissões 15.3+ do `docs/wasm-wasi-plan.md` (o §6 abaixo segue a fronteira medida)
location: docs
state: as duas faces POUSADAS + VALIDADAS (a promoção de `docs/graphics-sdl3-backend.md` pelo DoD do próprio §4 do plano)

constraint:

* Kof-first: o backend é um arquivo Kof sobre `extern`; nenhum primitivo novo no core
* SEM KofJS neste plano (mantenedora, 22/11) — o alvo JS está fora de escopo
* cross-target honesto: toda face ou RODA ou recusa com o seu código (`FFI001` no WASI para `extern`; a face de software a substitui lá)
* a superfície pura (`Window`, `Keys`, `Mouse`, `Draw`, `Sprite`, `Clock`) é CONGELADA — o backend se encaixa, não a redefine
* `D-GRAPHICS-GAMING` continua dono da decisão do stack (SDL3, `G1`)

decision:

* ordem dos alvos: NATIVO x86-64 primeiro; o WASI ganha a face de SOFTWARE; aarch64/riscv64 são um PORTE, não este plano
* o backend é a superfície `kof.game` sobre o SDL3; o app nunca escreve `extern`
* o WASI NÃO tem janela (preview1): a face dele renderiza num PPM que o programa nomeia, e esse é o contrato honesto

---

## §1 O que está MEDIDO hoje (22/11, este host)

| fato | medido por | resultado |
|---|---|---|
| o `extern` liga o SDL3 no nativo x86-64 | um programa real | `janela=true`, `titulo=Enois`, 60 frames, `dt=16ms` |
| o renderer é real | `SDL_RenderReadPixels` + `SDL_ReadSurfacePixel` | os pixels **igualam** a cor escrita: `(10,200,90,255)` |
| o `extern` recusa no WASI | o compilador | `FFI001` — honesto, nunca fallback silencioso |
| o WASI desenha em SOFTWARE | escritor PPM | PPM P6 de 32×16, pixels exatos pelo ImageMagick |
| o loop puro roda em todo alvo | `GameWindowE2ETest` | verde |
| conversões escalares no WASI | `WasmWasiCastE2ETest` | agora verde (§1180) |

---

## §2 Fatia 1 — a face nativa

`libs/game/Sdl3Backend.kf` (`package game`):

```
var b = Sdl3Backend("Enois", 800, 600)   // janela + renderer, lança "SDL3: <err>" na falha
var w = Window("Enois")
w.frame { dt: Int, self: Window ->
    val keys = b.pollKeys()              // o event pump do SDL → List<String> (seguradas, este frame)
    if (b.quitRequested()) { self.stop() }
    b.clear(10, 20, 30)                  // fundo
    b.present(queue)                     // DrawList → o renderer
    queue.clear()
}
b.close()
```

O que a fatia 1 precisa provar:

1. a janela abre e reporta o título;
2. `present(DrawList)` desenha cada `DrawCmd` (retângulo sólido por padrão; um caminho de imagem é a fatia 2);
3. `pollKeys()` reporta as teclas seguradas no frame (o contrato `Keys.beginFrame(backend.heldKeys())`);
4. `quitRequested()` transforma o fechar-da-janela em `self.stop()`;
5. **leitura de pixel** — desenha uma cor conhecida, lê de volta, afirma a igualdade (a mesma medição que provou o FFI).

A prova é `Sdl3BackendE2ETest`, headless (`SDL_VIDEODRIVER=dummy`) no host mais a leitura.

---

## §3 Fatia 2 — a face de software do WASI

`libs/game/SoftwareBackend.kf` (`package game`, usa só `kof.io`):

```
var b = SoftwareBackend(320, 200, "frame.ppm")
b.clear(0, 0, 0)
b.present(queue)          // retângulos pintados num framebuffer Int[]
b.write()                 // PPM P6 no caminho
```

Este é o contrato honesto do WASI: janela não existe, então o frame é um ARQUIVO. Funciona hoje porque `writeText` + `as Char` estão ambos verdes (medidos em §1).

---

## §4 Como concluir — FEITO (o registro da promoção)

* fatia 1: `Sdl3Backend` + `Sdl3BackendE2ETest` — **POUSADA**, 6/6 (leitura + input + o cache de textura da fatia 1b), linha no `docs/graphics-gaming.md`
* fatia 2: `SoftwareBackend` + `WasmWasiSoftwareBackendE2ETest` — **POUSADA**, 2/2 (header do PPM + pixels), rodada WASI verde (`fd621480d`)
* promover para `docs/` só quando as duas faces estiverem verdes e o DoD do plano cumprido — **CUMPRIDO 09/12** (esta promoção)
* o porte arm/risc explicitamente NÃO é deste plano (mantenedora: "depois quem quiser que porte") — começa em `docs/development/` por ordem da mantenedora
* o app de exemplo (`examples/game/Main.kf`) está POUSADO (`GameExampleE2ETest` 1/1, 28/11) — as quatro faces ponta a ponta

## §5 Fora de escopo

* renderização via KofJS (ordem da mantenedora, 22/11)
* áudio (`kof.game.Audio` tem a sua fatia SDL3, já pousada)
* 3D (o caminho de present do `Scene3d`/`Mesh` vem depois do `DrawList` 2D)

---

## §6 A fronteira do WASI, MEDIDA (22/11) — a fatia 2 estava bloqueada pelo subset, não por este plano — ✅ FECHADA 01/01/2027 (§1182 corrigido)

A mantenedora pediu compatibilidade com o WASI. A medição diz ONDE está o muro, e ele não é o backend:

| forma | WASI (22/11) | 01/01/2027 (§1182 corrigido) | evidência |
|---|---|---|---|
| um **`_start` puro** que desenha e escreve um PPM | ✅ roda | ✅ roda | PPM 8×4, pixels exatos pelo ImageMagick |
| um record + `listOf<Cmd>()` + um `while` sobre ele, TUDO dentro do `main` | ✅ roda | ✅ roda | 2 retângulos pintados, recorte correto, PPM exato |
| o mesmo desenho movido para uma **função** (`static`, de instância ou top-level) | ❌ `WASM002` | ✅ roda, paridade JVM | era `chamada 'ppm' nao resolvida no subset escalar da unidade 15.2` |
| um `Int[]` ou `List<T>` como **parâmetro de função** | ❌ `WASM002` | ✅ roda, paridade JVM | era `chamada ... fora do subset escalar da unidade 15.2` |
| `new Int[n]` / `listOf<T>()` **dentro de um método** | ❌ `WASM002` | ✅ roda, paridade JVM | era `new Int[n] fora de '_start'` / `kof.listNew` |
| `Sdl3Backend` (a face nativa) importado | ❌ `FFI001` | ❌ `FFI001` | honesto: `extern` não existe no WASI |

A LEI DE 22/11 (guardada para o histórico): **o subset WASI 15.2 aceitava o corpo de `_start` e nada mais.** Uma rotina de desenho extraída para qualquer função — que é o que uma face de biblioteca É — era recusada. Então um `SoftwareBackend` que outros programas importam não podia existir no WASI; o que PODIA existir é um programa cujo `main` desenha direto, e isso está provado acima.

O QUE ESTE PLANO DEVIA, portanto, na fatia 2: ela estava **bloqueada nas unidades 15.3+** (a admissão de funções/coleções do subset escalar que o `docs/wasm-wasi-plan.md` agenda), NÃO no desenho do backend. **FECHADA 01/01/2027:** a admissão pousou (`known-bugs.md` §1182; `WasmWasiCallAdmissionE2ETest` 3/3 + `WasmWasiSoftwareBackendE2ETest` 2/2, paridade de oráculo JVM, `wasm-tools validate` + wasmtime) — helpers com parâmetros `Int[]`/`List`/`Map`/`Set` e retorno de array, `new Int[n]`/`listOf` dentro de métodos e métodos `static` de classe todos rodam no WASI. O requisito WASI da mantenedora está agora atendido no nível do PROGRAMA e no nível da BIBLIOTECA: o porte é um `SoftwareBackend` sobre a MESMA lei `PaintCmd` medida na segunda linha de §6. `Sdl3Backend` (FFI nativa) segue honestamente `FFI001` no WASI (não há `extern` no WASI).
