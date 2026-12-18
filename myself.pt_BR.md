[English](myself.md) | [Português](myself.pt_BR.md)

# Sessão lane deploy-flow/quality-gate — contexto completo para handoff (11/12/2026)

last: 11/12 — **§1300 HTTP Response NO CRUZ POUSADA** (`2a9a92d27`): o `http.send(...).status()/.body()/.header()/.bytes()` nos cruz riscv64/aarch64 (o objeto Response era x86-only, §1198; o build riscv64 falhava o LINK com `undefined reference` — RED medido). O port (`NativeRiscvHttpResponse`, NOVO): o mesmo handle de duas palavras `{status, body}`; o status lido DEPOIS do `kof_alloc` (o allocator riscv clobbera os temporários `t*` — medido: o status lido antes virava lixo, `st=272`); put/patch/delete roteiam pelo `kof_http_core` DIRETO (`a0=url, a1=method, a2=body, a4=headers` — o núcleo riscv não tem as variantes `*_headers`); o `bytes()` anda o payload da KofString (obj+24) 1:1 para `Int[byteLen]`; o aarch64 herda pelo tradutor; o gate `lowerHttpResponse` abre para NATIVE_RISCV64/AARCH64, o JS mantém HTTP003. Prova: `HttpBytesCrossE2ETest` 2/2 (o PNG head `0x89 0x50 0x4E 0x47` EXATO em AMBOS os cruz sob qemu) + a bateria HTTP 6/6.
doing: §1300 POUSADO; a fila da ORDEM NOVA segue (o known-bugs 🟡 restante isolável: §1227 PARTIAL = o slice JVM pousado, §1228/§1229 agora cobertos pelo §1300; §1230/§1240/§1241/§1244 = a família de ambiente do harness nativo — re-medidos limpos neste host; §1269/§1270 = a frente da lane Énois)
next: (i) comentar o #1184 com o estado (JVM §1227 + NATIVE x86 §1229 + CRUZ §1300, o JS HTTP003 honesto — a issue pode FECHAR com esta cadeia); (ii) o próximo item da ORDEM NOVA (os goldens, as baterias ambientais, o #1135 M-7 runner); a cadência semanal 0.9.0 continua (a decisão 10/12: retomar o corte esta semana)
location: repository
state: ACTIVE (lane deploy-flow/quality-gate — owner = 192.168.100.14:0, flatt CLI, sem servidor opencode neste host; porta n/a)

## As leis medidas desta sessão (para quem continuar)

* **A armadilha do jar STALE (2×):** o shade do `kof-cli` empacota `kof-cli/target/classes`; um `mvn package` puro reutiliza classes de compilador STALE (o jar fica com o código velho enquanto o `CompilerDriver` direto tem sucesso). O rebuild EXIGIDO: `mvn -o -pl kof-compiler install` e depois `mvn -o -pl kof-cli clean package` (o `clean` é o que evita o cache do shade). Medido no §1298 e de novo no §1300.
* **O oráculo JAVA-PURO fecha bugs de valor:** o programa Java idêntico (`javac` + `java` num /tmp) é o juiz — §1218 (`2 2` É correto: 1+1 é 2), §1232 (o while-continue Java-idêntico é infinito também), §1246 (o javac responde `a=1 b=1` — cada chamada cria lista NOVA), §1240 (o 40/40 limpo). A família §1202/§1204/§1205/§1206 inteira veio do MESMO grader quebrado (confessado no §1197: o leitor primeira-casante-num-log-corrompido).
* **O riscv64 clobbera os temporários `t*` no `kof_alloc`:** qualquer valor vivo ACROSS o alloc precisa de registrador callee-saved (`s*`) ou ser lido DEPOIS do call. Medido no §1300 (`st=272` → `st=200`).
* **O check_500 pega o+1 desta lane:** duas classes cruzaram 600 com a unidade §1300 e foram divididas no MESMO commit (`ExpressionBuiltinInstanceCalls` 600→497 com o `lowerIo` extraído; `NativeBackend` 601→586 com o `emitRiscvHttp` movido para `NativeRiscvHttpPieces`).
* **A chave do oráculo de cross:** os toolchains + qemu estão neste host (`~/.local/share/kof-cross/usr/<arch>-linux-gnu`); o `library()` extern sem `/` liga `-l:<nome>` — o `.so` cross precisa estar no CWD com o nome que o fonte declara; o `qemu-<arch> -L <sysroot>` (ou `QEMU_LD_PREFIX`).
* **O fixture de lib importada:** o build precisa do kof.toml `[sources] app = "app"` + o pacote de lib SOB a raiz (`app/p/Calc.kf`); o irmão `libs/` é PKG006; o completamente-qualificado sem import é SEM011.

## O log da sessão (os SHAs em ordem cronológica)

* **§1293** (`6c6f7e916`) — o bissect de tamanho de módulo da §1206: LIMPO até 256 blocos (as formas print puro N=4..1024 e println-concat N=8..256, todas oracle-exatas); o tamanho sozinho não gatilha o desvio.
* **§1294** (`be1de96f1`) — a face de lib importada (o `Calc.sum` cross-package sob a raiz `[sources]`): LIMPA N=8..256; 4 ingredientes inocentes no placar da §1206.
* **§1295** (`be74421ee`) — o interleave multi-classe (o `Calc.sum` + `Head.step` alternando): LIMPO N=8..256; 5 faces inocentes.
* **§1296** (`1a4dbf2e1`) — a família §1196 varrida por N: LIMPA até 384 resultados vivos; o gatilho da §1206 isolado no statement String-heavy.
* **§1297** (`075077a2f`) — o statement String-heavy: LIMPO N=8..256; O VEREDITO CONSOLIDADO (7 unidades, 15+ pontos): nenhum ingrediente sintético reproduz o desvio — o gatilho vive na árvore real do Énois ou foi curado pelos pousos intervening.
* **§1232** (`8d94a33ea`) — FECHADA COMO NÃO-BUG: o javap mostra `goto 2` = a CONDIÇÃO do while; o programa Java idêntico é infinito também (`jcheck` rc=124); o `continueLabels.push(startLabel)` do WhileStmt está correto.
* **§1246** (`a7750c7b5`) — FECHADA COMO NÃO-BUG: cada `go()` cria lista NOVA com 1 elemento (o javac stock concorda; o UPDATE 6 do ledger já sinalizava).
* **§1240** (`efa874150`) — re-medida: o repro reduzido 40/40 LIMPO na ponta (a morte é o ambiente SDL/Fontconfig do host do Énois).
* **§1241** (`98f1f22f1`) — o reprodutor de DOIS arquivos construído e LIMPO 20/20 (o Text com handle extern Long + os statics do BlogCuerpoRich + a comparação de objetos primeiro); as notas do fixture turnkey (imports PRIMEIRO, as linhas extern-lib depois).
* **§1244** (`a384a39ab`) — as 3 sondas nomeadas TODAS LIMPAS nesta máquina (o SDL_GetTicks 40/40, o Init+Quit rc=0, a janela 60/60) — o SIGSEGV é do host do Énois (o par Fontconfig/pango DELE); o prólogo Kof ABSOLVIDO.
* **#1172** (`ae3b5d001`) — FECHADA: o fix (c) CONC0xx (`f8d26d9a3`) re-provado 4/4 na ponta; o rastro §1282-§1288 completo no issue; a linha removida do `release-blockers.tsv` (o gate rc=0).
* **#1208** (`a07dba180`) — as 3 faces re-medidas LIMPAS (o membro resolve da classe realmente importada; o import irmão package-local SEM PKG007; sem duplicação no IR) — o critério de fechamento satisfeito por medição; o fechamento fica com a lane Énois.
* **#1156** (comentário no issue) — a re-mediacao do estado real: a face 1 (String-callback) JÁ POUSADA (`FfiNativeCallbackStrE2ETest` 4/4); o residual real = o HFA aarch64 n≤4 + o BYREF.
* **§1298** (`be6fb2168`) — o HFA aarch64 n≤4 POUSADO: `crossHomogeneousFloat(Target, Type)` target-aware (aarch64=4, riscv64=2) nos 5 gates; RED por stash; GREEN: `FfiCrossHfa4E2ETest` 3/3 (VF3 6.0 + VF4 10.0 == o oráculo; o VF3 do riscv64 MEDIDO == o oráculo também — a premissa "recusa honesta em 3+" substituída por medição); a bateria FFI 23/23.
* **§1299** (`5dba60944`) — o BYREF >16 B do cruz PROVADO E2E (`FfiCrossByRefE2ETest` 2/2): o param 40 B BYREF (a0/x0) = s=15 e o sret 24 B (a0/x8) = a=7 b=14 c=21, corretos em AMBOS os cruz.
* **§1197** (`dd317d667`) — FECHADA COMO NÃO-BUG: o fillRect LANDA no readback (o teste novo `fillRectLandsAndReadsBackInsideVsOutside`: D=255,0,0 dentro vs F=10,200,90 fora; os canais na ordem SysV correta); as leituras "nada pinta" eram o grader da própria sessão.
* **§1196** (`ab555f56d`) — o repro reduzido paintCard-shaped (6 args + 5 resultados vivos + wrap + o if): 8/8 LIMPO (`out=418` = o oráculo); o frame não estoura mais na ponta.
* **§1207** (`b0e209289`) — FECHADA: a face do 8º round resolvida pelo §1251 (o `Esk.kf` SEM import COMPILE com o irmão importador; o controle sem irmão segue SEM011 honesto).
* **§1204** (`e68a70a25`) — ambas as ordens `y+f(y)+add`/`y+add+f(y)` = 1099 = o oráculo (a chamada recebe o y VELHO).
* **§1205** (`a05b58358`) — os literais do próprio ledger re-medidos verbatim (n=269; as faces de chamada 174/174).
* **§1202 + o veredito da família** (`1f5d7c1ed`) — o repro branch-var verbatim = o oráculo; as 4 leituras de 23/11 vieram do grader quebrado; as premissas de compilador descarregadas.
* **§1218** (`5ebbf3aba`) — FECHADA COMO NÃO-BUG: o Java puro (`N2.java`) byte-idêntico em TODAS as faces nos 3 alvos; o `NativeLiteralDropE2ETest` 4/4 (as expectativas dele já eram as Java-corretas).
* **§1226** (`795f0e96c`) — o SEM-SDL 5/5 LIMPO (k1=289 k2=289 k3=237); a face "segunda chamada devolve o valor menor" não reproduz sem o contexto harness/SDL.
* **§1300** (`2a9a92d27`) — o HTTP Response NO CRUZ POUSADO (o detalhe no bloco `last:` acima).

## O estado das frentes (as que NÃO são desta lane)

* **A lane Énois (`192.168.15.15:0`) está MUITO VIVA** — os rounds §K194-§K342 (o app de migração desktop, 473 testes verdes, o roteador da casca, as 101 rotas). NÃO tocar na frente dela; o WIP dela pode aparecer na árvore compartilhada (usar `git add` por caminho explícito).
* **A lane nativa/GC (§602, #1135)** — o M-7 runner (o macos-14 runner) e a face macOS do Native continuam os 1.0-blocks restantes com dono morto (órfã reatribuível).
* **A cadência 0.9.0:** o #1172 fechou (o gate de blockers rc=0, só o #1208 de pé); a decisão da mantenedora 10/12 = retomar o corte ESTA SEMANA.
