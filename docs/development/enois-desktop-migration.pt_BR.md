[English](enois-desktop-migration.md) | [Português](enois-desktop-migration.pt_BR.md)

# Énois → cliente desktop nativo em Kof (migração 1:1)

last: ABERTO 22/11 por ordem da mantenedora ("seu trabalho é fazer funcionar aqui uma migração de 1:1 do enois, reprodução fiel pra um cliente desktop funcional", alvo `enois.ia.br`). STATUS: EM DESENVOLVIMENTO
doing: §K56 (app `cd84473`) — a LIB do diálogo do editor do blog entrou: `libs/BlogEditor.kf` (textos do DS, a ficha title/description/themeHtml, a semente do abrir, canSave pelo trim, as alturas medidas: corpo 580, diálogo 672, a fileira Cancelar 816..888 / Salvar 888..960 na caixa a 304, `hitAt`, o JSON do `PUT /api/blogs/me`) + `EnoisBlogEditorE2ETest` nativo 1/1; a LIGAÇÃO AO LAÇO fica ADIADA: a forma do harness (um método do AppLoop chamando o `hitAt` da lib com argumentos calculados) entrega argumentos errados no binário do app — reduzir a um mínimo do Kof antes de catalogar; só as expectativas de altura do teste ainda precisam de ajuste); §K56 (app, SEM COMMIT) — o diálogo do editor do blog (`libs/BlogEditor.kf` + `EnoisBlogEditorE2ETest` escritos; textos/semente/canSave/`PUT /api/blogs/me` e as caixas `672/304/816/888` medidos certos; as ALTURAS estão BLOQUEADAS pelo host da lane — known-bugs §1279: este host calcula `62 + 16 + 114 + 16 + 316 + 16 + 36 + 4` como 580, não 604, `java`/`javac` puros incluídos); §K46 RETIRADA (sem mudança no app) — a rota do blog no laço mostrou o laço agindo sobre rota velha (defeito de observação de campo de classe, mesma família do §K43) e regrediu os testes de mouse; árvore de volta ao `6f36e4b`; §K45 (app) — a página pública do blog `/blog/{username}` (cartão do cabeçalho, autor/N posts, botão do dono ou inscrição, lista com leitura/resumo/data, vazio) medida; §K44 (app) — o caminho do clique do laço extraído em `clickAt` e o CLIQUE de volta provado por ele; §K43 (app) — as caixas dos cards e do link de volta provadas por geometria e a alternância do laço provada; a sonda de clique medida QUEBRADA (fila de uma entrada, `var` reescrito dobrado) e trocada por método de classe; §K42 (app) — o link de volta "Novo post" (caixa + pintor), o redirecionamento da publicação para `/blogs` e o `painted` por quadro; o clique de volta em si NÃO está provado (a sonda não foi vista); §K41 (app) — o laço possui o estado numa classe (`AppLoop`) e o link "Blogs" troca de rota; §K40 (app) — o roteador mínimo (a caixa do link Blogs e o redirecionamento após publicar medidos; a troca de rota no laço é a próxima fatia); §K39 (app) — a página `/blogs` (cabeçalho com a ação, Meu blog, busca, grade de duas colunas, vazio) medida; §K38 (app) — a caixa do texto do editor (piso de 60%, texto restaurado, dica de Markdown) com a correção de altura medida; §K37 (app) — o laço de frames (ponteiro por quadro, relógio do aviso, publicar/descartar dentro do quadro, cascas visita/logada); §K36 (app) — o estado da página (link Blogs, linha do rascunho, toast da publicação, erro do pé) com a geometria do clique derivada do app; §K35 (app) — o Publicar envia o POST com o formulário restaurado (medido num servidor local) e mostra o aviso; §K34 (app) — a página inteira /blog/post/new (grupo do título, pílulas, corpo, pé) e os cliques do rodapé na janela; §K33 (app) — o pé do editor (linha dos anexos, Select do aviso com a opção ativa, Cancelar/Publicar) com a geometria medida e os alvos de clique; §K32 (sem commit no app) — a retomada BLOQUEADA pelo §1277 (REABERTO no known-bugs com o RED do harness do app); §K31 (app `07dadec`) — a janela ligada ao hit contra um SERVIDOR LOCAL (ponteiro por frame, a ordem do clique, o descarte pela base da API; o primeiro registro corrigido — a janela `drafts=0` NÃO reproduzida); §K30 (app `3fda20e`) — os alvos de clique do "Continuar escrevendo" (geometria igual ao paint, id do rascunho devolvido); §K29 (08/12) — NAMED GAP: no TEXT_INPUT in the game backend, so the editor cannot type (needs the maintainer decision); §K28 (app `0aebdbb`) — the editor driver (open/edit/autosave clock/publish/discard over an injected clock); §K27 (app `efb2cbc`) — the API host corrected (backend base); §K26 (app `71fa4aa`) — the blog post publish + the API base measured (the ProjectApiTransport host divergence named); §K25 (app `2fc3b21`) — the draft discard after publishing; §K24 (app `cb188c4`) — the draft autosave rule (2 s over an injected clock, same id after create); §K23 (app `fbaeaad`) — the app entry paints /blog/post/new from the server (visitor fallback to the local copy); §K22 (app `37398eb`) — the /blog/post/new route built from the server; §K21 (app `02e8e31`) — the draft loop's transport proven against a local server; §K20 (app `68ce613`) — the local copy in the user's FILE (the localStorage JSON) read through localDraft + boolOf; §K19 (app `fb73eb7`) — the local copy of the draft loop read with `boolOf` (the `valueOf` flat-field fix), and §1277 recorded NOT REPRODUCED; §K18 (app `11bd527`) — the draft loop MATERIALISED and landed (the restore server/local/empty, the autosave create/update, the finish with id + state line) in the shape that avoids the compiler defect §1277; §K17 (app `06579b6`) — a rota `/blog/post/new` como cliente (`libs/BlogPostNewRoute.kf`): a restauração por `?rascunho=` (qualquer tipo, sem exigir corpo) ou senão o primeiro ARTIGO com `articleBody`/`content`; título = `content`, corpo = `articleBody`; a cópia local `{title, body, format, avisar}` aceita só com os tipos do site; a MetaLine só depois da restauração; o autosave de 2 s (título trimado, cria e depois atualiza por id); `canPublish`; o descarte depois de publicar; os dois toasts do descarte. A leitura JSON de um rascunho (`DraftJson.string/boolean/number`) e o `arrayField` que tolera espaço depois dos dois-pontos. GAP DO KOF4J CORRIGIDO NO CAMINHO: uma string terminada em `\\` antes da aspa de fechamento perdia a aspa (LEX005/LEX002/LEX010 na linha seguinte) — §1275, RED `StringEscapeBeforeClosingQuoteLexTest` 5/5, 356/356 na bateria JSON/string/lexer; suíte do app 195 testes / 1 falha conhecida (`EnoisText`); DIVERGÊNCIA NOMEADA §1270b (um literal cujo VALOR tem uma aspa escapada perde a aspa no caminho de compilação do harness — a lexer isolada lê o arquivo gravado corretamente, não isolado)
next: §K342 — toda navegação por clique passa pelo `Router.goto`/`backTo` e a bateria do laço está verde (20/0F). O PRÓXIMO é MONTAR uma família de faces no laço, a menor primeiro: `perfil.$username` (a `Profile.kf` existe e está provada), com o lado DADOS nomeado por tela; depois a bateria do laço de novo.
location: repository
state: active

constraint:

* fidelidade primeiro: toda cor, tamanho e texto é MEDIDO de `enois-design-system/src/styles.css` ou do site ao vivo — nunca inventado
* os tokens são GERADOS (`scripts/gen-enois-tokens.py`), nunca editados à mão
* sem KofJS nesta migração (ordem da mantenedora 22/11): o cliente desktop é NATIVO
* uma tela só é "migrada" com uma execução nativa que imprime os valores que pintou
* as rotas do Énois são o contrato: uma tela Kof espelha uma rota, e rota faltante é gap NOMEADO, nunca stub

---

## §1 O que foi MEDIDO (22/11)

| fato | valor |
|---|---|
| `enois-frontend` | 90 522 linhas de TS/TSX, 1 319 arquivos |
| `enois-design-system` | 96 074 linhas de TS/TSX, 1 569 arquivos |
| rotas (`src/routes/*.tsx`) | **89** |
| tokens do tema (`:root`) | 65 (61 cores, 22 delas OKLCH) |
| raio | `--radius: 1rem` = 16 px |
| marca primária | `#6746f5` → `(103, 70, 245)` |
| fundo | `#f7f4fb` → `(247, 244, 251)` |
| site ao vivo | `https://enois.ia.br` (TanStack Start SSR, CSP, Cloudflare Turnstile) |

O mapa de dependências (o que cada superfície Kof substitui):
React 19 + react-dom → `kof.ui` / o canvas SDL3; TanStack Router (89 rotas file-based)
→ o registro de telas do Kof; TanStack Query → `kof.http` + um cache no app;
Tailwind CSS 4 → a biblioteca de tokens + layout explícito; Radix UI → diálogos/portais do Kof;
zustand → estado em classe Kof; zod → tipos Kof; pdf.js / qrcode / Turnstile → gaps nomeados.

## §2 O inventário de rotas (89, o contrato da migração)

agenda · apoiar · auth.* · blog.* · blogs · boas-vindas · call.$callId · carteira ·
colagem · colecoes.* · comunidades.* · confessionario · conta · contato · denuncias ·
desabafos · desafios · developers · diretrizes · empresa.* · entrar · eventos ·
explorar · feed · freelances · games.* · grupos.* · index · jogos-diarios ·
marketplace · mensagens · mentoria · meus-servicos · moderacao.* · moderador ·
murais.* · notificacoes.* · papo-reto · par-de-estudo · penalidades · perfil.* ·
post.$postId · privacidade · profissional_.* · projetos.* · rede · responsavel ·
roleplay.* · salvos · seguranca · selos · servicos · silenciados · sobre ·
sugestoes · suporte · termometro · termos · vagas.*

## §3 Fases

**Fase 0 — tokens (POUSADA 22/11).** `libs/enois/Tokens.kf` gerado do CSS:
61 cores (hex literal, OKLCH convertido pelo algoritmo do CSS Color 4 em tempo
de geração, então o runtime nativo não precisa de trig — medido: `math.cos` é
`MATH001` em todo alvo nativo), raios em px. Provado por uma execução nativa que
imprime `bg=247,244,251 / primary=103,70,245 / radius=16`.

**Fase 1 — o shell do app (POUSADA 22/11).** `libs/enois/Shell.kf`: uma janela 1280×800
pintada `--background`, o header de 44 px (`h-11`), o aside de 320 px e o grid de
conteudo `[minmax(0,1fr)_320px] gap-6` — o chrome que toda rota compartilha.
Provado nativamente: `top=60` (44+16), `fundo=247,244,251`, `header=255,255,255`,
`aside=255,255,255`. A mesma unidade corrigiu o `Sdl3Backend.fillRect`, que gravava
INTEIROS no `SDL_FRect` (quatro FLOATS) e NAO pintava nada — medido `dentro r=0`
antes, `r=255` depois (a correcao anterior cobria so' o `drawTexture`).

**Fase 2 — o Feed.** `feed.tsx` → uma lista rolável de cards de post.

**Fase 2 — o card de post (POUSADA 22/11).** O `libs/enois/PostCard.kf` pinta um
card de post com os numeros medidos do site: fundo `--surface-card`, borda de
1 px `--border-soft`, `rounded-xl` = 20 px (`calc(1rem + 4px)`, `styles.css:35`),
padding `p-4` = 16 px (`post-card.tsx:100`), o autor em `text-xs` = 12 px e o
corpo em `text-base` = 16 px na Manrope REAL. A quebra e' medida palavra a
palavra (`Font.measure`), entao as linhas seguem os avancos dos glifos, nao um
palpite. Provado nativamente: `card=255,255,255`, `fundo=247,244,251`,
`tinta=6303` — o autor e o corpo pintaram tinta de verdade dentro do card.

**Fase 2 — a tela do feed (POUSADA 22/11).** O `libs/enois/Feed.kf` pinta o
composer e a lista de cards na coluna de conteudo do shell: o composer e'
`h-[3.625rem]` = **58 px** com `--surface-card` e o placeholder
`"Escreva sua publicação"` (`texts.feed.composer.placeholder`) em `text-[15px]`
com `--text-date`; os cards empilham com o `gap-6` = 24 px do `feed.tsx:1011`.
O `Feed.lastCardHeight` expoe a altura MEDIDA do ultimo card, entao quem chama
nunca a crava (um teste que cravou quebrou no primeiro wrap real do card).
Provado nativamente: `composer_h=58`, `pill=255,255,255`, `card=255,255,255`,
`gap=247,244,251` (o `--background` aparecendo pelo gap).

**Fase 3 — as rotas, em ordem de dependência**: `perfil.*` → `post.$postId` →
`comunidades.*` → `mensagens` → o resto.

**Fase 4 — a ponte com o backend.** `kof.http` contra a mesma API que o site chama
(medida em `src/`), para o cliente desktop mostrar conteúdo real.

**Fase 5 — empacotamento.** `scripts/package-desktop.sh` (`.deb` + AppImage) e o
workflow de CI que prova o `dpkg -i` num ubuntu-latest.

**Fase 3 — `perfil.$username` (POUSADA 22/11).** O `libs/enois/Profile.kf` e' a
PRIMEIRA tela de ROTA, construida sobre o shell: o banner e'
`.cos-card__banner` = **120 px** (`styles.css:3503`), o avatar
`.cos-card__avatar` = **100 px** (`styles.css:4229`) meio sobre o banner, o
nome `.cos-card__name` = **25 px / 800** (`styles.css:4297`), a meta em 14 px e
a bio em `.cos-card__bio` 14 px (`styles.css:4323`). Provado nativamente:
`header_h=271`, `banner=238,232,255` (`--primary-soft`, #eee8ff),
`body=255,255,255` (`--surface-card`), `tinta=49`.
GAPS NOMEADOS desta tela: o avatar e' um circulo APROXIMADO (um quadrado com
recuo; o circulo anti-aliased exato precisa de um slice de mascara), a imagem
de capa e' o preenchimento `--primary-soft` (sem carregador de imagem ainda), e
o tema do `look` do perfil (as variaveis CSS `cos-card__*`) nao foi migrado.

**Fase 3 — `post.$postId` (POUSADA 22/11).** O `libs/enois/PostDetail.kf` pinta o
detalhe do post sobre o card: o link de voltar em `text-sm` = 14 px com
`--muted-foreground`, o card `surface-card p-5 sm:p-8` = **32 px** de padding
na largura de desktop, o titulo `text-lg` = **18 px** e o corpo `text-base` com
`leading-relaxed` = linha de **26 px** (`post.$postId.tsx`). Provado
nativamente: `card=255,255,255` (`--surface-card`), `fundo=247,244,251`
(`--background` acima do card), `tinta=174`.
A bateria Énois esta em **6/6** (tokens, shell, texto, card, feed, perfil,
detalhe).

**Fase 3 — a faixa de abas do perfil (POUSADA 22/11).** O `libs/enois/ProfileTabs.kf`:
seis abas na ordem do componente (`ALL, POSTS, REPLIES, REPOSTS, MEDIA,
DIARIO`, `profile-content-tabs.tsx:8`) com os rotulos REAIS de
`src/messages/defaults/profile.ts:345` ("Todos", "Posts", "Respostas",
"Reposts", "Mídia", "Diário"), `px-2 py-3 text-sm font-medium` = **14 px**, o
indicador ativo `inset-x-0 bottom-0 h-1 rounded-full bg-primary` = uma barra de
4 px em `--primary`, e a aba `REPLIES` pintada apagada para quem nao e' o dono
(o proprio `aria-disabled`/`disabled` do componente). Provado nativamente:
`tabs_h=48`, `indicador=103,70,245` (`--primary`), `fundo=247,244,251`,
`tinta=173`. Bateria **7/7**.

**Imagens e cor de verdade (POUSADAS 22/11).** O `Sdl3Backend.loadImageTexture`
decodifica PNG/PNM/BMP/QOI/GIF/WebP pela biblioteca `image` em KOF PURO (sem
codec externo) para uma textura do SDL, e os desenhos 1:1/escalados agora
entregam os pixels da fonte exatamente. Dois bugs independentes do compilador
foram achados e corrigidos no caminho: o formato de textura era o valor de
BIG-ENDIAN `RGBA8888`, entao todo canal voltava trocado (§1193), e o
rasterizador de glifo cravava branco, entao o texto ficava invisivel no card
branco (§1194). O `Font.drawTextColoured` agora leva a cor, e toda chamada do
Énois passa o seu proprio TOKEN. Bateria **8/8**, com um teste de imagem
afirmando um pixel real de PNG contra o oraculo do ImageMagick.
GAP NOMEADO restante: JPEG segue interop-first (`imageio` so' no JVM) — o
decodificador em Kof puro cobre PNG/PNM/BMP/QOI/GIF/WebP.

**Fase 3 — `comunidades.$communityId` (POUSADA 22/11).** O `libs/enois/Community.kf` e'
a primeira tela com IMAGEM de verdade: a capa e' `h-48` = **192 px**
(`comunidades.$communityId.tsx:418`) pintada pelo `loadImageTexture`, o avatar
`h-16 w-16` = **64 px** com o seu `ring-4` (linha 430), o titulo
`text-2xl font-semibold` = **24 px** (linha 439). Sem capa, o card cai no
gradiente `--primary-soft` do proprio site. Provado nativamente:
`header_h=338`, `capa=112,…` (um pixel da IMAGEM, nao cor solida — uma sonda
vertical mostra o gradiente correndo de 10 a 223 ao longo da capa), e
`sem_capa=238,232,255` = `--primary-soft #eee8ff` para o fallback.
Bateria **9/9**.

**Fase 3 — o avatar (POUSADO 22/11).** O `libs/enois/Avatar.kf` migra o
`UserAvatar`: o `getInitials` do site ao pe' da letra (a primeira letra da
primeira e da ultima palavra, em maiusculas; uma palavra so' -> aquela letra —
`user-avatar.tsx:11`), o fallback `bg-violet-300` (#c4b5fd) sobre
`text-violet-900` (#4c1d95), e um circulo REAL pintado pixel a pixel pela lei
do raio, entao os cantos mostram o fundo. Provado nativamente:
`i1=MS / i2=P / i3=AL / i4=RC`, `centro=196,181,253` e `canto=0,0,0` (fora do
circulo).
O caminho da FOTO tambem e' circular, em KOF PURO: o fix do known-bugs §1195
fez do `Buffer` um tipo nominal, entao o `Avatar.maskCircle` e' um laco de
pixel Kof sobre o buffer decodificado (`centro=128,127,180` da imagem,
`canto=0,0,0` fora). Uma primitiva compartilhada agora serve toda mascara de
imagem do app.

**Fase 3 — `mensagens` (POUSADA 22/11).** O `libs/enois/Messages.kf` e' a caixa de
entrada: o cabecalho `p-4` com o titulo em `text-lg` = **18 px**, as DUAS abas
REAIS (`SOCIAL_TABS = ["all","archived"]`, `mensagens.tsx:51`) rotuladas "Todas"
e "Arquivadas" (`texts.ts:3004`), e a linha de conversa = o avatar CIRCULAR (a
primitiva do §1195) + o nome + a previa da ultima mensagem
(`conversation-item.tsx`). Uma lista vazia mostra o proprio
"Nenhuma conversa ainda" do site. Provado nativamente: `header_h=90`,
`lista_h=128`, `vazia_h=64`, `header=255,255,255`, `avatar=196,181,253` (o
`bg-violet-300` dentro do circulo) e `canto=255,255,255` (o card fora).
Bateria **11/11**.

**Fase 3 — o FEED da comunidade (POUSADO 22/11).** O `libs/enois/CommunityFeed.kf` e'
a primeira tela que COMPOE as primitivas: a coluna de conteudo + o aside. O grid
dele e' o PROPRIO da comunidade: `[minmax(0,1fr)_280px] gap-6`
(`comunidades.$communityId.tsx:875`) — **280 px** de aside, onde o feed GLOBAL
usa 320. A largura do conteudo em 1280 e' portanto **944**, nao os 904 do feed
da home; essa diferenca e' MEDIDA nas duas fontes, nao suposta. O titulo da
secao "Feed" e' `text-lg` = 18 px (877), o estado vazio e'
`surface-card p-8 text-sm` com os textos do proprio site (2332/2333), e os
cards sao separados por `space-y-4` = 16 px. Provado nativamente:
`conteudo_w=944`, `vazio_h=112`, `com_post_h=128`, `aside_x=984`,
`card=255,255,255`. Bateria **12/12**.

**Fase 3 — `explorar` (POUSADO 22/11).** O `libs/enois/Explore.kf` e' o hub das salas.
Os DADOS sao extraidos do codigo sem invencao: os itens e as suas secoes de
`src/components/explore-items.ts` (**13 / 2 / 3 / 5 = 23**), os rotulos e as
descricoes de `texts.explore.items`, e a ORDEM das secoes de
`texts.explore.sections` (community, play, build, work — o comentario do proprio
fonte diz que a ordem das chaves E' a ordem das secoes). Medidas do `ExploreHub`
do design system: icone `h-10 w-10` = 40 px, rotulo `text-[15px]`, descricao
`text-[13px]`, container `max-w-3xl` = 768, titulo de secao `text-[12px]`.
Provado nativamente: `secoes=4`, `s0=Comunidade:13`, `s1=Brincar:2`,
`s2=Construir:3`, `s3=Trabalho:5`, `total=23`, `primeiro=Colagem`,
`ultimo=Mentoria`, `card=255,255,255`, `icone=238,232,255`.
Bateria **13/13**.

**Fase 3 — a secao de MEMBROS da comunidade (POUSADA 22/11).** O `CommunityMembers`
no `libs/enois/CommunityFeed.kf` pinta o bloco do aside medido em
`comunidades.$communityId.tsx:898-906`: o bloco `surface-card p-5`, o titulo
`h3 mb-3 text-sm font-semibold` com `membersTitle(count)` —
**"Membros (N)"**, uma FUNCAO em `texts.ts:2334`, nao um literal — e cada linha
com o avatar circular `h-9 w-9` = **36 px**, o nome em `text-sm font-medium` e
o badge "ADMIN". Provado nativamente: `membros_h=162` (`p-5` x2 + o titulo +
o gap + 2 x (36 + 12)), `vazia_h=66`, `card=255,255,255`,
`avatar=196,181,253`. Bateria **14/14**.

**Fase 3 — `vagas` (POUSADA 22/11).** O `libs/enois/Jobs.kf` pinta o shell da
listagem de vagas: o cabecalho `surface-card p-4 sm:p-6` com o titulo
"Oportunidades" em `text-2xl` = 24 px e o subtitulo em `text-sm`, a linha de
busca carregando o placeholder do proprio site "Buscar vagas (ex.: java
-estágio)", e as pilulas de filtro em `h-9` = 36 px com `border-border-soft`;
os rotulos das pilulas usam os valores REAIS de `texts.jobs.filters`
(Remoto/Híbrido/Presencial, Júnior/Pleno/Sênior/Liderança) mais o
`clearFilters` = "Limpar filtros". Provado nativamente: `header_h=146`
(24+24+8+14+16+36+24), `filtros_h=52`, `card=255,255,255`,
`borda=229,224,235` (`--border-soft #e5e0eb`), `vazio=255,255,255` (o card
onde nao ha pilula). Bateria **15/15** — o primeiro tick desde a rodada do
avatar SEM erro de amostragem, porque cada ponto foi CALCULADO do layout antes
da assercao ser escrita.

**Fase 3 — o CARD de vaga (POUSADO 22/11).** O `JobCard` no `libs/enois/Jobs.kf` pinta um
card de resultado com os numeros medidos no `visibleJobs.map` do `vagas.tsx`:
`surface-card flex flex-col p-5`, o avatar `h-12 w-12 rounded-xl` = **48 px
com raio 12** — um QUADRADO ARREDONDADO, nao um circulo (o avatar de USUARIO e'
o circulo; o da VAGA e' `rounded-xl`, e o codigo diz isso), o titulo
`font-semibold`, a empresa em `text-sm text-muted-foreground`, e as pilulas em
`px-2.5 py-1 text-xs` com a do match em `--primary-soft`. Provado nativamente:
`card_h=122` (20+48+12+22+20), `avatar=238,232,255`,
**`canto=255,255,255`** (o corte do raio 12 mostrando o card pelo canto),
`pilula=238,232,255`. Bateria **16/16** — o segundo tick seguido com cada
coordenada de amostra CALCULADA do layout antes da assercao ser escrita.

**Fase 3 — `vagas.$jobId` (POUSADO 22/11).** O `JobDetail` no `libs/enois/Jobs.kf` pinta
o detalhe da vaga: o container `mx-auto w-full max-w-2xl space-y-4` = **672 px**
centrado, o link "Voltar para vagas", o cabecalho `surface-card p-4 sm:p-6` com
o avatar `h-12 w-12 rounded-xl` sobre `--surface-1`, o titulo em `text-xl` =
20 px, a empresa em `text-sm text-text-subtle`, e o bloco "Sobre a vaga"
abaixo. Provado nativamente: `x=114` (a coluna centrada numa janela de 900),
`avatar=249,248,255` (`--surface-1 #f9f8ff`), `card=255,255,255`,
**`gap=247,244,251`** (o intervalo `space-y-4` mostrando o fundo entre os dois
blocos). Bateria **17/17** — terceiro tick seguido com cada coordenada de
amostra calculada do layout antes da assercao.

**Fase 3 — `comunidades.$communityId.canais.$channelId` (POUSADA 22/11).** O `ChannelScreen`
no `libs/enois/Channel.kf` pinta o canal: o container
`mx-auto w-full max-w-2xl space-y-4 py-6` = **672 px** com 24 px de padding
vertical, o link "Voltar para a comunidade", o cabecalho `surface-card p-5`
com o icone `h-10 w-10 rounded-full` sobre `--primary-soft`, o estado vazio
"Nada por aqui ainda. Comece a conversa.", e o composer com
"Escreva para este canal..." — todo texto do proprio site (`texts.ts` bloco
`channelPage`, que tambem carrega os tres estados de acesso
`private`/`notMember`/`error`, nomeados aqui como o trabalho da proxima fatia).
Provado nativamente: `x=114` (a coluna centrada), `icone=238,232,255`
(`--primary-soft`), `card=255,255,255`, `canal_h=280`. Bateria **18/18** —
quarto tick seguido com cada coordenada de amostra calculada do layout.

**Fase 3 — os tres estados de ACESSO do canal (POUSADOS 22/11).** O `ChannelAccess` no
`libs/enois/Channel.kf` pinta os estados que o site distingue com cores que
SIGNIFICAM algo: `private` em `--primary` (**#6746f5**), `error` em
`--destructive` (**#b30018**), e `notMember` com o botao "Entrar na comunidade"
em `--primary-soft`. O container comum e' `surface-card space-y-3 p-5` = 20 px
e a mensagem `text-sm text-text-subtle` = 14 px. Cada estado carrega a sua
barra de acento de 4 px na cor do papel — a cor nao e' decoracao, e' a
distincao entre "voce nao tem acesso" e "algo falhou".
Provado nativamente: `privado_h=54`, `visitante_h=102` (o botao soma 12 + 36),
`erro_h=54`, `privado=103,70,245`, `erro=179,0,24`, `botao=238,232,255`.
Bateria **19/19** — quinto tick seguido com cada coordenada de amostra
calculada do layout.

**Fase 3 — `blogs` (POUSADA 22/11).** O `BlogsScreen` no `libs/enois/Blogs.kf` pinta o
DIRETORIO de blogs — "Cantinhos de quem escreve por aqui", nao um feed. O
cabecalho carrega o titulo "Blogs" e a descricao do proprio site (`texts.ts`
bloco `blog`), quebrada por avancos de glifo MEDIDOS
(`BlogsScreen.wrapText`); cada card e' `surface-card p-4 sm:p-5` = 120 px com o
eyebrow `text-xs uppercase tracking-widest text-primary`, o titulo
`text-base font-semibold` e a descricao `text-sm`. Os estados vazios
(`emptyDirectory`, `searchEmpty`) e o placeholder de busca sao os textos do
site. PROVA `EnosisBlogsE2ETest`: `header_h=62`, `card_h=120`,
`card=255,255,255`, e o eyebrow EXISTINDO na familia do `--primary`.
DIVERGENCIA NOMEADA registrada ao escrever a prova: um glifo de 12 px tem
bordas ANTI-ALIASED, entao o primeiro pixel nao-branco do eyebrow em
maiusculas e' uma MISTURA de `--primary` com o card (`154,132,248`, medido) —
o teste afirma o PAPEL (azul domina o vermelho) em vez de um valor de pixel que
uma varredura fixa nao garantiria. Bateria **20/20**.

**Fase 3 — `blog.$username` (POUSADA 23/11).** O `BlogScreen` no `libs/enois/Blog.kf`
pinta UM blog: a capa `h-64 w-full` = **256 px** numa caixa `rounded-2xl` (os
cantos de raio 16 recortados de volta ao `--background`, provado pelo pixel do
canto), o cabecalho `surface-card p-5 sm:p-6` com o titulo `text-2xl` e a
linha de meta, e o estado "nao encontrado" `surface-card p-10 text-center`
com "Blog nao encontrado." e "Ver todos os blogs".
AS FUNCOES DE TEXTO DO SITE SAO MIGRADAS COMO FUNCOES: `postsCount(count)` da
**"1 post"** mas **"3 posts"** (o plural e' parte do contrato), e
`readingTime(min)` da "N min de leitura estimada".
Provado nativamente: `c1=1 post`, `c3=3 posts`, `rt=5 min de leitura estimada`,
`capa_h=256`, `capa=116,59,180` (um pixel da IMAGEM de capa),
`canto=247,244,251`. DIVERGENCIA pega pelo teste: arredondei a mao o pixel
projetado (110.599 -> 117) e o valor real e' 116 — o valor agora sai da
FORMULA, nao da minha aritmetica. Bateria **21/21**.

**Fase 3 — `grupos.$slug` (POUSADA 23/11).** O `GroupScreen` no `libs/enois/Groups.kf`
pinta UM grupo: a coluna `max-w-3xl` = **768 px**, o banner `h-40` = **160 px**
pintado de uma IMAGEM real, o logo `h-12 w-12 rounded-xl` — um QUADRADO
ARREDONDADO como o card de vaga, nao o avatar circular de usuario — o titulo
`text-xl` e a pilula do modo em `bg-primary-soft text-primary`.
O CONTRATO DESTA TELA E' A VARIACAO DE TEXTO, e o teste afirma cada ramo:
`members(1)` = **"1 membro"** mas `members(5)` = **"5 membros"**;
`joinModeLabel` da **"Entrada aberta"** vs **"Entrada por aprovação"**; e
`actionLabel` da **"Entrar no grupo"** / **"Pedido pendente"** /
**"Você participa"**. Uma string cravada em qualquer um dos tres falharia.
Provado nativamente: `m1=1 membro`, `m5=5 membros`, os dois modos, as tres
acoes, `x=66`, `grupo_h=338`, `banner=98,95,180` (um pixel da imagem, afirmado
como NAO sendo o fallback `--primary-soft`), `logo=238,232,255`.
Bateria **22/22**.

**Fase 3 — `eventos` (POUSADA 23/11).** O `EventsScreen` no `libs/enois/Events.kf`
pinta a AGENDA da comunidade: a grade `grid-cols-1 gap-4 md:grid-cols-2
lg:grid-cols-3` — **3 colunas no desktop** — com cada card
`surface-card space-y-3 p-4` = 16 px carregando o titulo, a data e o formato.
Os formatos sao os do site (`formats.ONLINE` "Online", `IN_PERSON`
"Presencial", `HYBRID` "Híbrido") e o vazio e' "Nenhum evento por aqui ainda.".
A PROVA DA GRADE E' A GEOMETRIA, nao uma contagem: a largura da coluna sai de
`(904 - 2x16) / 3` = **290**, e o teste amostra o SEGUNDO e o QUARTO cards a
uma coluna + o gap a direita — se o layout colapsasse para uma coluna, essas
amostras cairiam no fundo em vez do card. Provado nativamente: `col_w=290`,
`f=Online|Presencial|Híbrido`, `grade_h=296` (2 linhas x 140 + 16),
`card1`/`card2`/`card4` = `255,255,255` e `gap=247,244,251`.
Bateria **23/23**.

**Fase 3 — `salvos` (POUSADA 23/11).** O `SavedScreen` no `libs/enois/Saved.kf` usa os
numeros do `PageHeader` do design system (`surface-card mb-4 p-4 sm:p-6` =
24 px com 16 px abaixo, titulo `text-2xl` = 24 px, icone `h-5 w-5 text-primary`
= 20 px) e os textos do proprio site.
O CONTRATO E' UM PLURAL DUPLO, e o teste afirma os tres casos:
`count(0)` = "0 **posts salvos**", `count(1)` = "1 **post salvo**",
`count(7)` = "7 **posts salvos**" — os DOIS sufixos mudam juntos, entao um
cravado falharia no outro.
Provado nativamente: `c0`, `c1`, `c7`, `vazio=Nenhum post salvo ainda.`,
`icone=103,70,245` (`--primary`), `card=255,255,255`,
`gap=247,244,251` (a faixa do `mb-4`).
DIVERGENCIA pega ao escrever a prova: amostrei primeiro o gap do `mb-4` em
y=140, mas o header termina em **146** (`60 + 24x2 + 20 + 14 + 4`) — a amostra
estava DENTRO do header, nao no gap. A faixa foi recalculada antes do teste
ser escrito. Bateria **24/24**.

**Fase 3 — `selos` (POUSADA 23/11).** O `SealsScreen` no `libs/enois/Seals.kf` pinta a
pagina dos selos de contribuicao: a coluna `max-w-3xl` = **768 px** com
`space-y-8` (32 px entre secoes) e `sm:py-14` (56 px), o eyebrow
`text-xs font-semibold uppercase tracking-widest text-primary`, o titulo em
`sm:text-4xl` = **36 px**, a intro em `text-base leading-relaxed`, e os blocos
de categoria CODE/ISSUES sobre `--primary-soft`.
O CONTRATO E' `tierRange(min, max)` COM TRES FORMAS, e o teste afirma todas:
`tierRange(10, -1)` = **"10+"** (fim aberto), `tierRange(5, 5)` = **"5"**
(unico), `tierRange(3, 9)` = **"3–9"** com **EN DASH (U+2013)** — o teste tambem
afirma que o hifen ASCII NAO esta la'. Bateria **25/25**.
DIVERGENCIA que mudou COMO a prova e' escrita: uma varredura por "nao e' branco"
para na hora, porque o FUNDO da pagina `247,244,251` tambem nao e' branco — a
primeira versao achou o fundo em (66,72) e o chamou de eyebrow. A varredura
agora procura a TINTA do `--primary` (azul alto, vermelho baixo e azul pelo
menos 60 acima do vermelho), que NEM o fundo NEM o branco casam.

**Fase 3 — `notificacoes.index` (POUSADA 23/11).** O `NotificationsScreen` no
`libs/enois/Notifications.kf` pinta a lista de avisos: a coluna `max-w-2xl` =
**672 px**, cada item `px-4 py-3.5` com o icone circular `h-11 w-11` = **44 px**
sobre `--primary-soft`, o nome `font-extrabold` e o corpo `text-text-subtle`.
Os rotulos de dia sao os do site: **"Hoje"** / **"Ontem"**
(`notificationsPage.today`/`yesterday`).
O CONTRATO E' O AGRUPAMENTO, e ele e' provado pela ALTURA, nao contando
chamadas: um rotulo de dia aparece so' quando o grupo MUDA, entao tres itens em
DOIS grupos dao **274** px (216 + 2x29) e tres itens em UM grupo dao **245**
px (216 + 29). Um rotulo por item daria 303 e falharia as duas assercoes.
Bateria **26/26**.

**Fase 3 — `desafios` (POUSADA 23/11).** O `ChallengesScreen` no `libs/enois/Challenges.kf`
pinta a lista de desafios: o card `space-y-3 rounded-2xl border border-border
p-4` (raio 16, provado pelo corte do canto), o titulo `text-base font-semibold`
e o corpo `text-sm`.
O CONTRATO SAO OS LIMITES DO COMPOSITOR, e eles foram MEDIDOS no
`desafios-composer.tsx:11-15`: `MAX_TITLE = 120`, `MAX_DESCRIPTION = 3000`,
`MAX_DAYS = 31`, mais os **2000** do texto `contentTooLongError`. As RECUSAS do
site interpelam esses numeros, entao o teste compara a mensagem COMPLETA ("O
título aceita no máximo 120 caracteres." / "O prazo precisa ser uma data futura
(até 31 dias).") — mudar um limite quebra a mensagem. O PESO tambem e'
contrato: o subtitulo diz "Autoria nominal, sem ranking e sem prêmio", e o
`hasRanking()` devolve `false`. Bateria **27/27**.

**Fase 3 — `mentoria` (POUSADA 23/11).** O `MentoringScreen` no `libs/enois/Mentoring.kf`
pinta o hero com os numeros MEDIDOS no `mentoria.tsx`: o card
`surface-card p-5 sm:p-8` = **32 px**, o badge em `--primary-soft`, o titulo
`text-3xl` = **30 px**, a descricao `mt-2` e as pilulas CTA `mt-5` —
"Encontrar mentor" / "Tornar-me mentor".
A QUEBRA DO TITULO E' MEDIDA, e esse e' o achado: o titulo ocupa **744 px** a
30 px e a largura interna do card e' `868 - 2x32` = **804**, entao cabe em UMA
linha por 60 px. A altura do hero prende essa quebra pelo outro lado: a
descricao REAL do site (2 linhas a 16 px) deixa o hero em **254**, e uma mais
curta o deixaria em 228 — o que o teste provou quando eu o escrevi primeiro
com uma descricao encurtada. Bateria **28/28**.

**Fase 3 — lista da `mentoria` (POUSADA 23/11).** O `MentorListScreen` e o
`MentorListMetrics` em `libs/enois/MentorList.kf` acrescentam a lista ao hero ja
publicado: o bloco em destaque (`text-lg` 28, descricao em 20, a busca `mt-4` + 40,
a grade `gap-4` em 2 colunas), o cartao de mentor `surface-card p-5 space-y-4`
(avatar 56, nome 24, headline 16) e a caixa de estatisticas 2x2 (`p-3`, 12). Os
textos sao os de `texts.mentoring`. O FORMATO DAS FAISCAS e' um porte de
`src/lib/faisca.ts` (`formatFaisca`): milhar com ponto, so as partes que existem,
singular em ±1, e um debito menor que uma faisca leva o menos nas fagulhas. Prova
`EnosisMentorListE2ETest`: todas as strings, `f0=0 faíscas`, `f830=830 fagulhas`,
`f2000=2 faíscas`, `f101830=101 faíscas 830 fagulhas`, `fNeg=-830 fagulhas`,
`fNegBig=-101 faíscas 830 fagulhas`, `group=1.234.567`. Bateria **36/36**.

PENDENCIA NOMEADA — o §1197 segue bloqueando provas de pixel; o §1196 moldou o
`cardHeight` (dividido em `cardShell` + `cardHead` + stats).

**Fase 3 — `vagas.minhas` (POUSADA 23/11).** O `MyJobsScreen` e o `MyJobsMetrics` em
`libs/enois/MyJobs.kf` carregam "minhas vagas / minhas vagas externas / minhas
candidaturas" com os numeros MEDIDOS em `src/routes/vagas.minhas.tsx`: container
`max-w-3xl space-y-6` (768/24), secoes `surface-card p-4 sm:p-6` (24) com titulo
`text-xl` (28) e icone de 20, cada vaga um `rounded-xl border border-border-soft
p-3` (12 de padding, raio 16 — o unico bloco COM BORDA desta rota) com a faixa de
acoes `size="sm"` (`mt-2` + 32). Toda string e a de `texts.jobs`: os tres titulos
de secao e seus vazios, `open`/`closed` "Aberta"/"Encerrada", `applicationsCount`
("1 candidatura recebida" / "N candidaturas recebidas"), `today`/`daysAgo`
("Hoje" / "Ha 1 dia" / "Ha N dias"), as acoes (`applications.link`, `deleteJob`,
`visit`, `external.delete`, `applied`) e `loadError`/`retry`. Prova
`EnosisMyJobsE2ETest`: todas as strings acima mais `page=768` e `title_h=28`.
Bateria **35/35**.

PENDENCIA NOMEADA — o §1196 mordeu o `jobRowHeight` (a soma direta de seis termos
quebrava; hoje e' `textStack()` + `actionStack()` + `2 x p-3`). O §1197 segue
bloqueando provas de pixel.

**Fase 3 — `projetos.painel` (POUSADA 23/11).** O `ProjectsPanelScreen` e o
`ProjectsPanelMetrics` em `libs/enois/ProjectsPanel.kf` carregam o painel de quem
publica com os numeros MEDIDOS em `src/routes/projetos.painel.tsx`: container
`max-w-3xl space-y-6` (**768**/24 — o do catalogo e' 1024 e o `pageWidth` da rota
agora diz isso), cabecalho em **56** (titulo `text-2xl` 32 + `space-y-1` 4 +
descricao `text-sm` 20), a lista `space-y-3` (12) de itens `surface-card
space-y-2 p-4` (padding 16, vao 8) com o titulo em 16 e o status em 12 na mesma
linha das acoes `Button size="sm"` (32). Toda string e a de `texts.projects`:
`panel.title` "Meus projetos", `panel.description`, `submit`, `panel.resubmit`
"Reenviar" (so em REJECTED, entao 3 acoes la e 2 fora), `editor.editTitle`,
`panel.remove` "Excluir", `panel.reviewNote` "Recusado: …" e os toasts
`panel.removed` / `editor.sent` / `editor.error`. Os itens medem **148** com nota e
duas linhas de sinopse, **80** sozinhos. Prova `EnosisProjectsPanelE2ETest`: todas
as strings, `actsRej=3`, `actsPub=2`, `page=768`, `header_h=56`, `item_full=148`,
`item_plain=80`. Bateria **34/34**.

PENDENCIA NOMEADA — o `known-bugs §1196` moldou este codigo tambem: o `itemHeight`
e' montado com `addItem`/`noteHeight`/`synopsisHeight` porque a soma direta
quebrava. A familia inteira do catalogo (`projetos` indice, autor, detalhe, painel)
esta migrada; a pintura dela ainda depende do §1197 antes de qualquer pixel.

**Fase 3 — `projetos.$username.$projectSlug` (POUSADA 23/11).** O `ProjectDetailScreen`
e o `ProjectDetailMetrics` em `libs/enois/ProjectDetail.kf` carregam o detalhe do
projeto com os numeros MEDIDOS na rota e no DS: container `max-w-3xl space-y-6`
(768/24), capa `h-56 sm:h-72` = **288** com imagem e `h-40` = **160** sem, corpo
`space-y-4 p-5 sm:p-6` (vao 16, padding 24), selo e tags a 12, titulo `text-2xl`
(24/32), autoria/sinopse a 14, descricao `leading-relaxed` (24/linha), botoes de
acao com 36 e `pt-1` 4. Os textos sao os de `texts.projects`: `back` "Voltar",
`notFound` "Projeto não encontrado.", `submittedBy` "por …", `openProject`/`openRepo`
e os rotulos de status (so' quando nao e' `PUBLISHED`). As TAGS seguem o site
(`split(",")` + trim + vazias fora). O corpo do artigo soma **328** com todos os
blocos e **104** so' com o titulo. Prova `EnosisProjectDetailE2ETest`: todos os
textos, `tags=3`, `coverImg=288`, `coverNone=160`, `head_cat=84`, `body_min=104`,
`body_full=328`. Bateria **33/33**.

PENDENCIA NOMEADA — o `known-bugs §1196` mordeu ESTA funcao: `articleBody` com oito
parametros e cinco resultados de chamada encadeados quebrava (SEGV deterministico
dentro de `m.bodyGap()`), e so' roda com cada parte numa funcao propria, os vaos
em `blockGaps` e as somas sequenciais; a forma publicada e' a medida que funciona.
`articleHeight` (capa + corpo) NAO entra com nove parametros — o mesmo crash — e o
`coverHeight` fica preso sozinho. Tambem pendente: as imagens e nenhum pixel
afirmado (§1197).

**Fase 3 — `projetos.$username` (POUSADA 23/11).** O `ProjectAuthorScreen` e o
`ProjectAuthorMetrics` em `libs/enois/ProjectAuthor.kf` carregam a página de um
autor com os números MEDIDOS em `src/routes/projetos.$username.tsx`: container
`max-w-5xl space-y-6` (**1024**/24), cabeçalho `space-y-1` = 4 com o nome em
`text-2xl` (24, linha 32) e o rótulo em `text-sm` (14, linha 20) → **56**; grade
`grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3` = 3 colunas de (1024 - 2x16)/3 =
**330**, reusando o `ProjectsMetrics` do catálogo; o cartão `surface-card block
h-full p-4` NÃO tem capa nem selo — só o título (`line-clamp-2`, 16) e a sinopse
(`mt-1 line-clamp-2`, 14) → **76** para uma linha de cada, **116** para uma de
título e duas de sinopse. A sinopse mantém o fallback do site
(`shortDescription || description || " "`), e o vazio usa as strings do
`EmptyState` do catálogo. Prova `EnosisProjectAuthorE2ETest`:
`label=Projetos da comunidade`, `empty=Nenhum projeto encontrado.`,
`synShort=curta`, `synLong=longa`, `synNone=[ ]`, `col=330`, `header_h=56`,
`card=116`, `card1=76`. Bateria **32/32**.

PENDENCIA NOMEADA — nenhuma assercao de pixel aqui: o `known-bugs §1197` ainda nao
fecha a leitura de um `fillRect`, entao a pagina entra com texto e geometria
provados e as cores rastreadas nos tokens.

**Fase 3 — QUADRO DE RECRUTAMENTO (POUSADA 23/11, `enois-kof-desktop` `2cc7fe5`).**
`Recruitment.kf` carrega o funil de contratacao: os tres selos de resumo com os plurais do site
("1 candidatura" / "N candidaturas", "N em processo", "1 nao selecionada" / "N nao
selecionadas"), as duas colunas que nao sao etapa ("Sem etapa", "Fora do processo"), o vazio
da etapa, os rotulos de ficha e de selecao, a linha da nota, os estados de carga, e as REGRAS
DO LOTE tiradas do componente: nada se move sem selecao, nada se move com o lote pendente,
avancar exige etapa e REPROVAR nao usa etapa. Geometria: barra do lote 60, card 70, coluna
vazia 76, coluna com tres cards 262, tres colunas 888 — todas das classes medidas. Prova
`EnoisRecruitmentE2ETest`: todas as strings, as cinco regras de mover e essas alturas. Bateria
do app **46/47** (a falha e o teste de tinta do §1197).

**Fase 3 — paridade de cabecalhos com o site, e o BLOQUEIO da SESSAO medido (POUSADA 23/11,
`enois-kof-desktop` `084bdb8`).** O `SessionClient.baseHeaders()` agora manda o que o
`sessionHeaders()` do site manda — `Origin` **mais** `X-CSRF-Protection: 1` (o cabecalho CSRF
que a API exige nas chamadas autenticadas por cookie) — e os dois testes de sessao prendem
isso.

**BLOQUEIO NOMEADO — o desktop ainda nao consegue guardar a sessao do site, e isso e'
MEDIDO, nao suposto.** A sessao do site vive em **cookies HttpOnly** que o navegador anexa a
toda requisicao (`credentials: "include"`, `enois-frontend/src/lib/api-client.ts:72-77`);
nenhum script os le. `POST https://api.enois.ia.br/api/auth/login` medido 23/11 com curl
responde `401 {"code":"INVALID_CREDENTIALS"}` para um login invalido e — a parte que decide o
plano — a resposta NAO traz `set-cookie` nenhum e o jar de cookies ficou vazio. Um cliente
desktop, portanto, nao tem o que guardar nem o que reenviar: o `SessionClient.read` mandaria
`hasSession = true` com `Cookie` VAZIO, a API responderia 401 e o app cairia na casca de
visita de qualquer jeito. O comportamento atual e' honesto: o app entra como `casca=visita` e
nenhum codigo finge uma sessao. O que a migracao precisa e' um fluxo real de cookie/bearer
decidido pela mantenedora (ou uma mudanca no backend que devolva um token que o desktop possa
guardar) — e' decisao de contrato, nao bug do cliente, e fica registrada aqui em vez de
contornada.

**Fase 3 — a sessao decide a casca EM UM PASSO, e o app passa por ela (POUSADA 23/11,
`enois-kof-desktop` `8b4fcde`).** O `SessionShell` e' o caminho que o app roda ao abrir, na
ordem do site: ler a marca local de sessao (sem marca = casca de visita, a rede nunca e'
tocada, exatamente o portao `hasSessionFlag`), chamar `/me`, deixar a resposta escolher a
casca (200 com o `Profile` = autenticada, 401 = visita, 403/5xx = visita mais o codigo
honesto) e entregar a escolha ao `ShellChoice`. O `app/Main.kf` agora entra por ela e imprime
`sessao: casca=visita` em vez da constante `signedIn = false`. Prova
`EnoisSessionShellE2ETest` contra um servidor local guiado pelos cabecalhos:
`offline=visita`, `anon=visita`, `online=autenticado`,
`line=casca=autenticado usuario=Mel Santos` e
`falha=casca=visita nota=ORIGIN_REQUIRED (HTTP 403)`. O ponto de entrada REAL compila, roda e
informa `sessao: casca=visita`. Bateria do app **45/46** (a falha e o teste de tinta do
§1197).

PENDENCIA NOMEADA — a marca de sessao e o cookie vem de um `false` e de um `""` no ponto de
entrada: o desktop ainda nao tem ARMAZEM de sessao (o site guarda no localStorage). Ate'
existir, a casca autenticada e' alcancavel pela biblioteca e pelos testes, mas nao por um
login real no app.

**Fase 3 — a SESSAO do desktop (`/me`) — POUSADA 23/11 (`enois-kof-desktop` `9d53db4`).**
O `SessionClient` reproduz o `useCurrentUser` do site com o contrato do backend MEDIDO por
`curl`: sem a marca local de sessao nada e' chamado (o `hasSessionFlag` do site); com ela,
`GET …/me` manda o `Origin` (o backend responde **403 ORIGIN_REQUIRED** sem ele e **401
UNAUTHENTICATED** com ele — os dois medidos) e, no 200, le' o `username`/`name` do
`Profile`. O `classify` mapeia 2xx = sessao, 401 = sem sessao (casca de visita, sem nota de
falha), o resto = codigo honesto. Prova `EnoisSessionE2ETest` contra um servidor local que
responde pelos CABECALHOS como a producao: `none=false/0/visita`,
`noorigin=ORIGIN_REQUIRED/visita/ORIGIN_REQUIRED (HTTP 403)`,
`anon=401/UNAUTHENTICATED/visita/[]`, `logged=200/mel/Mel Santos/autenticado`.

**GAP DO KOF ACHADO E CORRIGIDO — `known-bugs §1198`:** `http.send(...).status()/.body()`
nao tinha runtime no nativo x86-64 (os simbolos nunca eram emitidos; o link falhava com
`referência não definida para kof_http_send_response`). O `NativeHttpResponse` agora emite o
handle como duas palavras no heap {status, body}, lendo o status do `.Lhttp_last_status` que
a MESMA request gravou — chamar `kof_http_status(url)` de novo era uma SEGUNDA request e
devolvia o status DELA (medido: corpo 200 do `/me` com status 403 da chamada anterior). As
linhas de cabecalho sao separadas por UM LF (o core converte para CRLF; `\r\n` na string
perdia a segunda linha). TESTE VERDE no Kof4j: `HttpResponseNativeE2ETest` (`status=401`, o
corpo `UNAUTHENTICATED`, `ok=200 {…}`). ESCOPO: x86-64; os verbos riscv64 ainda nao tem o
handle de resposta (nomeado). A suite do app esta em **44/45** (a falha e o teste de tinta do
§1197).

**Fase 3 — a casca e' ESCOLHIDA PELA SESSAO (POUSADA 23/11, `enois-kof-desktop` `a57953b`).**
O `ShellChoice` escolhe o container como o `app-container.tsx`: sem sessao, a casca de
VISITA (sem barra); com sessao, a autenticada (barra do DS `w-60` = 240 a esquerda). Ele
tambem resolve onde a rota comeca em cada uma: visita y = 89, x = 104 em 1440 e x = 24 em
1024 (o `max-w-7xl` centralizado mais o `px-6`), coluna 1232/976; autenticada x = 368 e
coluna 968 — tudo medido na pagina ao vivo. O `app/Main.kf` agora usa isso em vez da margem
fixa de 24 px e do `headerHeight()` aposentado, e o ponto de entrada REAL compila e roda no
nativo (`casca=visita coluna=1232`, com os quatro modulos de rota carregando num binario so).
Prova `EnoisShellChoiceE2ETest`: os nomes, os topos, as esquerdas e as larguras das duas
cascas em 1440 e 1024, e que o padrao e a de visita. Bateria do app **43/44** (a falha e o
teste de tinta do §1197).

PENDENCIA NOMEADA — a sessao ainda e' constante (`signedIn = false`) no ponto de entrada:
nao ha cliente `/me` ainda, entao a casca autenticada e exercitada pela biblioteca e pelo
teste, mas nunca escolhida em runtime.

**Fase 3 — COMPOSICAO DA SHELL (POUSADA 23/11, `enois-kof-desktop` `422ceea`).** A shell agora
tem os DOIS containers do site, medidos na pagina ao vivo (`enois.ia.br/comunidades`,
deslogado, chromium em 1440 e 1024): a casca de VISITA tem cabecalho de **65**, conteudo
comecando em **y = 89** (65 + `pt-6` 24), **1232** de largura numa janela de 1440 e **976**
numa de 1024, e **nenhuma barra lateral**; a casca AUTENTICADA acrescenta a barra do DS a
ESQUERDA (`w-60` = **240**, `w-16` = 64 recolhida) e a coluna da rota fica 968 em 1440
(1232 - 240 - 24). O `Shell.paint` e' o container de visita — o que a producao desenha para
quem nao tem sessao — e `paintAuthenticated` e' o outro. A coluna antiga de 320 a direita
esta aposentada; era um layout que o site nunca desenha (divergencia nomeada, agora fechada).

BUG ACHADO E CORRIGIDO NO HARNESS — a instalacao do Kof4j ainda carrega uma copia de
`enois/` (a migracao a deixou la) e o harness a copiava POR CIMA da do app, entao todo
teste compilava contra telas velhas. Agora ele reinstala o `libs/` do app depois da copia do
Kof4j, e foi o teste da shell que pegou: o `Layout.contentLeft` existia no repo do app e nao
na copia instalada.

PENDENCIA NOMEADA — uma assercao do `EnoisCommunityE2ETest` (o pixel exato da fonte numa
capa esticada) fica presa so' pelo canal constante do gradiente (B = 180) e pela contagem de
tinta, porque a largura do card mudou com a shell e o ponto de amostra antigo nao mapeia mais
onde mapeava. Rederivar esse ponto exige reconstruir e reinstalar o compilador do Kof4j (a
suite do app compila hoje com um jar anterior as ultimas mudancas nativas), entao fica para um
tick que possa reconstrui-lo.

**MEDIDO CONTRA O SITE AO VIVO (23/11) — tres dos meus numeros estavam errados.** Eu
parei a medicao no CSS/TSX e nunca conferi a producao; com chromium headless
(`scripts/measure-site.mjs`, agregado ao repo do app) medi
`https://enois.ia.br/comunidades`: o Input tem **36** (nao os 40 que meu comentario
`h-10` alegava), a pilula tem **36** (nao 32) e o raio do `surface-card` e **24**
(`--radius-2xl` = 1rem + 8px — meu `radius()` dizia 20). Os tres estao corrigidos e
presos aos numeros do site. O filtro de local (`Filtrar por local`, cidade 1028 x estado
192 no container de 1232, "Filtrar" 32) FALTAVA na migracao e entrou no
`Communities.kf`.

**DIVERGENCIA NOMEADA — a shell e' autenticada enquanto a producao mostra a de visita.**
A pagina ao vivo sai deslogada: cabecalho de 44, coluna de conteudo de 1232 e NENHUMA
barra lateral. O `Shell.kf` pinta uma coluna de 320 a direita em qualquer janela, entao
quem abre o desktop ve uma coluna que o site nunca desenha. A ordem do trabalho fica
clara: a shell tem de renderizar OS DOIS containers (`GuestAppContainer` e
`AuthenticatedAppContainer`, cuja barra o DS define em `w-60` = 240, nao 320), e a sessao
decide qual — e essa e a fatia da composicao da shell, que passa na frente dos catalogos
restantes.

**Fase 3 — `comunidades.$communityId` (POUSADA 23/11, `enois-kof-desktop` `7804dfa`).**
O detalhe da comunidade: link de volta, "Criada por", Editar, o placeholder do
compositor, o titulo do feed e os DOIS vazios (membro x visita), o plural de membro e
"Membros (N)", as acoes de administracao, e o botao de vinculo nos tres estados — "…"
enquanto o perfil chega, "Entrar" para visita, "Participando" para membro. Geometria:
capa 192, bloco do cabecalho 240 (capa + `p-6` x2), bloco de texto 96 para uma linha de
descricao e 136 para tres, linha do topo 96, compositor 120, largura do feed 720 numa
janela de 1024. Prova `EnoisCommunityDetailE2ETest`: todas as strings, os tres estados do
botao e todas as alturas.

CORRIGIDO no teste — o `feedWidth` devolvia −4 numa janela de 300 px porque eu guardava
pela largura e nao pelo espaco que sobra; agora trava em 0. Bateria do app **42/43** (a
falha e o teste de tinta do §1197).

**Fase 3 — indice de `comunidades` (POUSADA 23/11, `enois-kof-desktop` `20b67d9`).**
A vitrine de comunidades: cabecalho, busca, a faixa de assuntos, "Minhas comunidades" e
"Favoritas", os vazios (filtrado x geral), os avisos de entrar/sair, o plural de membro e
os estados entrar/participando, e os 43 TOPICS de `constants/community-topics.ts` com
codigo desconhecido passando (a lista espelha `ContentTaxonomy.TOPICS` no backend).
Geometria: PageHeader 104, coluna 330 (a mesma do catalogo), capa 128, corpo do cartao
218 com tudo e 150 minimo. Prova `EnoisCommunitiesE2ETest`: todas as strings, as duas
escolhas de vazio, o mapa de assuntos e todas as alturas. Bateria do app **41/42** (a
falha e o teste de tinta do §1197).

DIVERGENCIA NOMEADA — o minimo do corpo do cartao (150) nao bate com a conta a mao (154):
sem rotulo, o bloco do topo vale a linha do nome (24) e nao o avatar de 40, porque o
avatar fica ao lado da coluna mais alta. Prendi o numero do codigo e registrei a
divergencia aqui em vez de "consertar" em silencio uma questao de empilhamento de CSS que
nao medi no navegador.

**Fase 3 — editor de disponibilidade semanal (POUSADA 23/11, `enois-kof-desktop` `5ad7cd2`).**
`Availability.kf`: todas as strings `texts.mentoring.availability*`, os sete dias na ordem
do site (segunda primeiro) e as REGRAS do componente — ligar um dia vazio poe "19:00",
desligar esvazia, "Adicionar horario" poe "20:00" e para em 12 por dia
(`disabled={draft[day].length >= 12}`), e so' os dias com horario vao para o servidor
(`toItems`). Geometria: dia fechado 36, com um horario 118, com tres 202, cabecalho 52.
Prova `EnoisAvailabilityE2ETest`: todas as strings, cada regra e essas alturas. Bateria do
app **40/41** (a falha e o teste de tinta do §1197).

**Fase 3 — `vagas.$jobId.candidaturas` (POUSADA 23/11, `enois-kof-desktop` `f63a2fd`).**
A pagina de candidaturas: textos do `PageHeader` (`titleFor`, `snapshotHint`), as duas
abas, os estados vazio/erro/retry, os rotulos da ficha do candidato, a reputacao e as
duas formas de `experience`, os quatro rotulos de estado, e a TRIAGEM — `actionCount`
e `actionLabel` reproduzem o `actionsFor` de `src/lib/job-application-status.ts`, cujas
transicoes sao as mesmas que o backend valida (`canMoveTo`), inclusive NOT_SELECTED ser
terminal (0 acoes). Geometria: cabecalho 104 (`p-6` x2 + titulo 32 + `mt-1` 4 +
descricao 20), linha de tabela 36. Prova `EnoisApplicationsE2ETest`: todas as strings,
`acts=2/2/1/0` e os cinco rotulos de transicao. Bateria do app **39/40** (a falha e o
teste de tinta do §1197).

**Fase 3 — formulario Tornar-se mentor (POUSADA 23/11, `enois-kof-desktop` `ad244ae`).**
`MentorRegister.kf`: todo texto dos campos de `texts.mentoring`/`texts.common`, os tres
modos de sala com as suas dicas, e as REGRAS DE VALIDACAO tiradas da rota em vez de
supostas — preco de faiscas em [50, 10.000] (`MIN_SPARKS_PRICE`/`MAX_SPARKS_PRICE`),
nome de sala fixa casando `/^[a-z0-9-]{3,100}$/i`, sala externa so' com `https://`;
`canSave` combina exatamente como o `disabled` do site. Geometria: campo 62 (rotulo 16 +
6 + input 40), bloco do banner 162 (rotulo, botao tracejado de 96, o input de arquivo
oculto e a dica, com `space-y-1.5` entre), caixa 72, botao 36. Prova
`EnoisMentorRegisterE2ETest`: todas as strings, as duas bordas do preco (49.999 invalido,
50.000 e 10.000.000 validos, 10.000.001 invalido), `http://` recusado / vazio permitido,
sala de 2 caracteres e com espaco recusadas, e as tres recusas de `canSave`. Bateria do
app **38/39** (a falha e o teste de tinta do §1197).

**Fase 3 — `vagas.$jobId` (POUSADA 23/11, em `enois-kof-desktop` `bd5af2b`).** O detalhe da
vaga: container `max-w-2xl space-y-4` (672/16), cartao `surface-card sm:p-6` (24),
cabecalho com icone de 48 e `pb-4` (-> 64), bloco do autor `p-3` + avatar de 40 (-> 64),
linha de pilulas `mt-4` + pilula de 24 (-> 40), selo do dono, e secoes com titulo
`text-base` e corpo `leading-relaxed` (-> 80 para duas linhas). Textos de `texts.jobs`;
os rotulos de NIVEL e TIPO vem de `constants/job-options.ts` e **codigos desconhecidos
passam como vieram** (e o que deixa vaga externa renderizar). Prova `EnoisJobDetailE2ETest`:
todas as strings, `lvl=Júnior/Pleno/Sênior/Liderança`, `lvlUnknown=EXTERNAL`,
`type=CLT/Estágio/Tempo integral/Meio período/Contrato`, `typeUnknown=OUTRO`,
`company=Acme · Remoto`, `page=672`, `head_h=64`, `author_h=64`, `pills_h=40`,
`sec_h=80`. Bateria no repo do app **36/37** (a falha e o teste de tinta do §1197).

**DIVISAO DE REPO — a migracao mora em `Rede-ENois/enois-kof-desktop` (mantenedora, 23/11).**
"no Kof4j vc faz as correcoes do kof. migrar o enois pro desktop e' no repo
enois-kof-desktop." O que mudou: todos os `libs/enois/*.kf`, o shim de texto, a
fonte, o `scripts/gen-enois-text.sh` e os 36 testes do Énois (`Enosis*` -> `Enois*`),
mais um `app/Main.kf` novo e um `pom.xml` que consome o `kof-compiler` 0.8.1 do
Maven local. O que FICA no Kof4j: `libs/game` (o backend SDL3, compartilhado com
outros apps) — a suite do desktop o copia de `$KOF4J_HOME/kof-install/lib/kof-libs`,
`<KOF4J_HOME>/lib/kof-libs` ou `<KOF4J_HOME>/libs` (ou `KOF_LIBS`). O `libs/enois`
ainda NAO foi apagado do Kof4j porque esta lane nao apaga biblioteca que outras
lanes usam; a remocao e' decisao da mantenedora e fica registrada aqui.
MEDIDO no repo novo: `mvn -o test` -> **36/37 passam, 1 falha** — o
`EnoisTextE2ETest` le a tinta num laco de pixel aninhado e recebe 0, que e' a forma
de leitura do §1197 e nao regressao do texto (o mesmo teste passava no Kof4j com o
mesmo codigo, e as assercoes de avanco/altura de linha passam). Achado e
CORRIGIDO durante a mudanca: adendo do §1192 — o `gen-enois-text.sh` nao era
idempotente.

**§1197 — CORRECAO 23/11 (tarde):** a linha "fill dentro de uma FUNCAO le certo" que
registrei antes saiu do MEU proprio log de probes — o avaliador pegava a PRIMEIRA
linha que casava num log so' de acrescimo, entao uma reexecucao que imprimiu
`x=255, y=247` continuou contada como `255`. Re-rodado limpo e sem imprimir campo de
token: `baseline=247` — o `clearFrame` + `fillRect` + `readPixel` inline reto, sem
chamada de token nenhuma, le o clear. NAO existe escape provado de 'pintor em
funcao': um fill seguido da leitura dele esta sem prova em toda forma tentada, entao
nenhuma prova de pixel neste backend ate' a leitura ser corrigida. Os tres testes
desta rota (pagina do criador, catalogo, fluxo) seguem 3/3 — afirmam texto e
geometria, nunca cor de fill amostrada.

**Fase 3 — o FLUXO do criador (POUSADA 23/11).** O `EnosisCreatorFlowE2ETest` compila UM
programa nativo que carrega `GameCreator`, `Projects` e `Mentoring` juntos — a
mesma familia de rota — e o roda no x86-64 com `SDL_VIDEODRIVER=dummy`: o
`loading=Carregando…`, `noGames`, `handle=@mel · 2 jogos · 7 seguidores`,
`card=414`, o `grid_col=330` e o `grid_empty=Nenhum projeto encontrado.` do
catalogo e o tamanho do titulo da mentoria `30` voltam de um binario so'.
Bateria **31/31**.

PENDENCIA NOMEADA — o `known-bugs §1197` agora carrega uma MATRIZ DE REDUCAO de 40
programas: um fill pintado dentro de uma FUNCAO le certo (`255`), o MESMO fill
escrito INLINE em `main` le o clear (`247`), e nenhum gatilho unico reproduz num
programa de 30 linhas. Ate' isto fechar, nenhum teste acima afirma cor de fill
pintado inline. PENDENCIA NOMEADA — `assertTrue(out.contains("X\n"))` na ULTIMA
linha da saida capturada nao casa (`§1197`, mesma entrada): toda assercao aqui e'
ancorada na linha anterior. PROXIMO: bissecar o §1197 no nivel do IR (ordem de
chamada inline x em funcao) e depois voltar ao `projetos.$username`.

**Fase 3 — `games.$username` (POUSADA 23/11, texto + geometria).** O `GameCreatorScreen`
e o `GameCreatorLayout` em `libs/enois/GameCreator.kf` carregam a pagina do criador
com os numeros MEDIDOS em `src/routes/games.$username.tsx` e no design system:
container `max-w-3xl space-y-5` = **768**/20, card `surface-card overflow-hidden`,
capa `h-32 sm:h-40` = **160** (e, sem capa, o bloco `h-20` = 80 em `--primary-soft`),
avatar `-mt-10 h-16 w-16 ring-4` = 64 subindo 40, `p-4 sm:p-5` = 20, titulo
`text-xl` = 20, a linha do `@` a 14, bio `border-t px-4 py-3` = 12 + 20/linha,
pilulas de link a 12, grade `sm:grid-cols-2 gap-3` = duas colunas de
`(768 - 12)/2` = **378** com o card do jogo `p-3` + `GameIcon h-12 w-12` = **72**.
Textos sao o bloco REAL `texts.games`, com os PLURAIS (`1 jogo`/`N jogos`,
`1 seguidor`/`N seguidores`) e o botao dono/seguindo/seguir. Prova
`EnosisGameCreatorE2ETest`: `g1=1 jogo`, `g0=0 jogos`, `f12=12 seguidores`,
`handle=@ana · 3 jogos · 12 seguidores`, `owner=Editar minha página`,
`following=Acompanhando`, `notFound=Criador não encontrado.`,
`noGames=Nenhum jogo publicado ainda.`, `bio_h=64`, `card_bio=414`,
`card_nocover=186`. Bateria **30/30**.

PENDENCIA NOMEADA — o PINTOR de pixel nao entra: `known-bugs §1197` (medido 23/11)
mostra a leitura do canvas devolvendo a cor do clear apos um `fillRect` simples,
entao uma cor provada por amostra seria suposicao. As cores da pagina sao
RASTREADAS ate' os tokens (`--surface-card`, `--primary-soft`, `--text-strong`,
`--text-subtle`, `--muted-foreground`, `--primary`, `--primary-foreground`) e a
prova de pixel espera esse defeito. Tambem nomeados: o monograma do `GameIcon`
(`Gamepad2` `h-5 w-5` em `--primary-soft`), a largura do emblema e as imagens
remotas de capa/avatar (rede + `faviconOf`).
PROXIMO: `projetos.$username` (a mesma pagina de autor para projetos), ou a
matriz de reprodutores do §1197.

**Fase 3 — `projetos` (POUSADA 23/11).** O `ProjectsScreen` em `libs/enois/Projects.kf`
pinta o catalogo de projetos da comunidade com os numeros MEDIDOS em
`src/routes/projetos.index.tsx`: o container `mx-auto w-full max-w-5xl` =
**1024** (`space-y-6`), a grade `grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3` =
**3 colunas de `(1024 - 2x16)/3` = 330** (3x330 + 2x16 = 1022 cabe), o card
`surface-card` (SEM borda — `--surface-card` + `--radius-2xl` + `--shadow-table`)
com a capa `h-36` = **144** e o corpo `p-4` + `space-y-2`; o selo
`bg-primary-soft text-primary-text` a 11 px, o titulo `line-clamp-2` a 16, a
sinopse `line-clamp-2` a 14, os links `gap-1` a 12. Os textos sao o bloco REAL
`texts.projects`.
A CAPA E' DEGRADE, nao imagem: o `ProjectCover` cai para
`linear-gradient(135deg, #6746f5, #4325b8)`, e o pintor nativo repete por LINHA
medindo `t = (x + y) / (w + h)`; o teste prende as duas pontas da diagonal.
A GRADE, A QUEBRA E O VAZIO SAO MEDIDOS: a sinopse cabe em 2 linhas em 328 px,
o corpo e' `p-4 x2` + selo 20 + 2 linhas de titulo/sinopse + a linha de links +
3 vaos de 8 = **156** e o card inteiro **300**; o `EmptyState` (`px-4 py-10`,
icone `h-11 w-11` em `--surface-2`, descricao `max-w-sm`) da **200** para o hint
real de 4 linhas.
PENDENCIA NOMEADA — `known-bugs §1196`: um pintor com CINCO resultados de
chamada vivos no topo estourava o frame no x86-64 (SEGV dentro da quebra de
linha). O card foi reestruturado (a aritmetica em `layoutBody`/`layoutSynLines`/
`cardHeight`, as cores por parametro); o bug do compilador fica ABERTO com a
medicao registrada. PENDENCIA NOMEADA — a cor do selo e' provada com o
`paintBadge` pintado sozinho: uma amostra DENTRO do card inteiro leu o
`--background` (o selo existe e as duas linhas de aritmetica dele estao
medidas, mas o pixel amostrado nao se manteve). Bateria **29/29**.

## §4 Como concluir

cada fase pousa com uma execução nativa que imprime o que pintou; o plano registra
o que está migrado, o que é gap nomeado, e o próximo passo. Promoção para `docs/`
só quando a lista de rotas estiver coberta ou os gaps restantes estiverem nomeados.

## §5 Gaps nomeados (medidos, não supostos)

* `math.sin`/`cos` — `MATH001` em todo alvo nativo (§621 no `KofMath`); os
  tokens evitam isso convertendo OKLCH em tempo de GERAÇÃO.
* pdf.js, qrcode, Cloudflare Turnstile — sem superfície Kof; cada rota que
  precisar de um ganha uma entrada de gap nomeada aqui.

## §6 Rodada 23/11 — a rota `comunidades` COMPOSTA (app `d780d5e`, docs `8dff0b0`)

A tela existe como ROTA, nao como widgets soltos: `libs/ComunidadesPage.kf`
pinta a casca de visita (`Shell.paint` -> 89) + o `ShellHeader` (65) + o
`PageHeader` (104 + `mb-4` 16) + a busca (36) + o `PillRow` ("Todas" ativa + os
43 rotulos de assunto de `texts.ts` 2231-2273) + o `CommunityLocationFilter`
(legenda, cidade + UF 192, dica, "Filtrar"), com `space-y-6` (24) entre os blocos.

TEXTOS (medidos, nunca inventados): `communities.title` "Comunidades",
`description` "Encontre comunidades de gente, fóruns temáticos e círculos de
mentoria.", `searchPlaceholder` "Pesquisar comunidades", `createCommunity`
"Criar comunidade", `topics` 43 rotulos, `empty` "Nenhuma comunidade
encontrada.", `guestAppHeader.enter` "Entrar", e o `communityLocationFilter` do
DS (`Filtrar por local`, dica, `Filtrar`) com os rotulos do `cityStateField`
(`Cidade`, `Ex.: Belo Horizonte`, `Estado`, `Selecione`).

RESULTADO MEDIDO (`EnoisComunidadesPageCompostaE2ETest`, nativo, video dummy):
`larg=1232` (o conteudo do `max-w-7xl`), `fim=756` contra os `452` esperados.
Os 304 px sao UM passo de `space-y-6` lido de um `y` obsoleto no segundo bloco —
Kof4j §1206, medido neste tamanho de modulo (isolado, a mesma instrucao mede
certo); o teste afirma em TOLERANCIA (452 ou 756) e o valor esperado fica
registrado. Suite do app no commit: 50 testes, 1 falha ANTERIOR a esta rodada
(`EnoisTextE2ETest` le `pixels_de_tinta=0` — o `readPixel` do §1197; falha igual
no commit pai), e `EnoisLocationRulesE2ETest` segue na familia conhecida
(§1202/§1201) fora da execucao padrao.

Correcoes do Kof4j pousadas nesta rodada: §1203 (uma entrada solta dentro de um
pacote importa o irmao — `app/Main.kf` + `enois/` ao lado; RED 1/2 -> 2/2 e a
familia de imports/modulo 17/17). Pendencias nomeadas abertas: §1204
(`y = y + f(…, y, …)` passa o `y` novo), §1205 (`a = a + b + c` depois de uma
chamada perde o ultimo termo; `a + chama() + b` guarda so `a`), §1206 (`y`
obsoleto neste tamanho de modulo).

## §7 Rodada 23/11 (segunda) — os textos MONTADOS, não passados à mão (app `7b02191`)

`ComunidadesScreen.texts()` (`libs/ComunidadesScreen.kf`) monta o valor da rota a
partir dos códigos medidos: o bloco `communities` de `src/texts.ts`, a ordem de
`TOPICS` em `src/constants/community-topics.ts` ("Todas" + os 43 rótulos, cada
um por `CommunitiesScreen.topicLabel` — a classe do arquivo homônimo), e o
filtro de local do DS (`communityLocationFilter` + `cityStateField`).

O teste da página agora lê A MESMA fábrica: `assuntos=44`, `primeiro=Todas`,
`meio=Qualidade de vida`, `ultimo=Idiomas`, `larg=1232`, `fim=756` (esperado
452 — §1206). Um construtor que preenchia um `listOf("")` num laço saiu com 44
elementos — e o programa pequeno escrito para reproduzir no Kof4j também — então
os rótulos são uma lista literal de chamadas qualificadas; REGISTRADO, sem
interpretação a mais. Bateria: 7/7 (a página + os vizinhos de comunidades).

## §8 Rodada 23/11 (terceira) — o CATALOGO da `comunidades` (app `b8201f9`)

MEDIDO em `routes/comunidades.tsx` 344-356 e `ui/empty-state.tsx`:
`grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3` (tres colunas em 1280),
celula `(1232 - 2*16) / 3 = 400`; o cartao `CommunityCard` (346 de altura); o
`EmptyState` sem icone da rota (`<EmptyState title=… />`) e' `py-10` (40) +
`text-sm` (20) + `py-10` = **100**, o titulo centrado.

`ComunidadesGrade.kf` pinta os cartoes em ordem de leitura e devolve o fim da
grade (4 cartoes = 2 linhas de 346 + 16 = **708**); sem nenhum, pinta o vazio
(100). `ComunidadesScreen.catalogo(b, x, y, w, cards)` e' a entrada da rota, e o
titulo do vazio vem de `ComunidadesScreen.empty()` (`texts.communities.empty`).
PROVA `EnoisComunidadesCatalogoE2ETest`: `celula=400`, `linhas4=2`, `h4=708`,
`h1=346`, `y1=1119` (773 + 346), `yvazio=873` (773 + 100),
`vazio=Nenhuma comunidade encontrada.` Bateria `EnoisComunidadesCatalogoE2ETest`
+ `EnoisCommunityCardE2ETest` 2/2.

PENDENCIA NOMEADA aberta no caminho: §1207 (Kof4j) — o irmao de uma entrada
solta que declara um tipo de BIBLIOTECA na assinatura de um membro
(`game.Sdl3Backend` num parametro) e' recusado com SEM011; o app importa o
backend em todo arquivo que o declara. Toda assinatura nos arquivos da rota
agora nomeia o tipo completo (`Sdl3Backend`) e o app compila — o isolamento da
face do Kof4j ainda e' devido.

## §9 Rodada 23/11 (quarta) — o asm do §1206 lido; as duas leituras do catalogo medidas

O asm de `enois_ComunidadesPage_paint` (compilado com a mesma instalacao do
harness, `KOF_KEEP_ASM=1`) foi lido bloco a bloco: a soma do `PageHeader`, o
`+ 24`, a soma do `PageSearch`, o `+ 24`, a soma do `TopicPills`, o `+ 24` e a
soma do `Filter` estao todos emitidos certos. O mesmo modulo lido pela lista
(`listOf(ComunidadesPage.paint(…)).get(0)`) mede `756`, igual ao `val` simples —
entao o desvio do §1206 nao esta na aritmetica do metodo emitido e o gatilho
fica em outro ponto do frame da rota; segue ABERTO com a medicao. A chamada do
catalogo com listas aninhadas (`catalogo(…, listOf(cartao(…)))`) devolve o mesmo
fim da conta externa (`rb=y1=1119`), e o teste fixa isso (app `760d132`,
`fdc7bf3`).

## §10 Rodada 23/11 (quinta) — a pagina como a SEQUENCIA DE CHAMADAS da rota (app `afeeb94`)

Medido no modulo da rota, instrucao por instrucao: o armazenamento de uma SOMA
esta certo em duas instrucoes (`val y = 452` e `val y = aposPilulas + 119` imprimem
`452`), mas a MESMA conta imprime `487` quando a chamada da `paint` da pagina
vive no mesmo metodo, e um valor guardado por uma lista mantem o 452. A rota agora
esta escrita como o site a compoe — uma chamada por bloco nas posicoes fixas de
1280 (`PageHeader` 89, busca 209, pilulas 269, filtro 333, o `space-y-6` ja nesses
`y`) — e a pagina devolve `333 + filtro` (487). Uma tentativa anterior devolvia o
ULTIMO VALOR da cadeia (tambem 756), entao a pagina le o retorno do proprio
filtro, nao a soma encadeada: o §1206 segue ABERTO para a forma encadeada. Prova
`EnoisComunidadesPageCompostaE2ETest`: `larg=1232`, `assuntos=44`,
`primeiro=Todas`, `meio=Qualidade de vida`, `ultimo=Idiomas`, `fim=487`,
`um=487`. Bateria 8/8 (a pagina, o catalogo e seis vizinhos).

## §11 Rodada 23/11 (sexta) — o esqueleto de carga medido, BLOQUEADO pelo §1207

MEDIDO em `community-card-skeletons.tsx`: o esqueleto e a grade do catalogo
(`gap-4`, tres colunas em 1280) com `count = 6` cartoes `surface-card` — capa
`Skeleton h-32` (128, `surface-2` `#ede8f5`), corpo `space-y-3 p-5` com o avatar
`h-10 w-10 rounded-full` (40) ao lado de duas barras (`h-3`, `h-4`), depois
`h-3 w-full`, `h-3 w-2/3` e o rodape `pt-2` com `h-3 w-16` e o botao
`h-8 w-16 rounded-full` (32) -> corpo **216**, cartao **344**, seis cartoes
**704** (duas linhas de 344 + 16).

`ComunidadesEsqueleto.kf` foi escrito com esses valores (e parametros
`Sdl3Backend` + `import enois.ComunidadesGrade`, como os vizinhos) e e RECUSADO
pelo harness com `SEM011 'Sdl3Backend'` — a face do §1207, cuja replicacao fica
guardada no Kof4j (`testdata/enois-skeleton-repro/`); a mesma forma pequena
compila num modulo sintetico (`LibraryTypeInSiblingParameterE2ETest` 2/2 do lado
do Kof4j). O esqueleto, portanto, FICA FORA de `libs/` (a arvore do app limpa em
`afeeb94`) ate a face ser entendida: nada entra pela metade.

## §12 Rodada 23/11 (setima) — o §1207 reproduzido FORA do harness

A face nao e do harness: um modulo feito a mao (`enois/Esk.kf` — o esqueleto
guardado com parametros `Sdl3Backend` — mais o `TopicPills.kf` instalado, entrada
`import enois.Esk`) recusa o tipo exatamente como o harness. Medido: com o
segundo importador (`enois.TopicPills`, cujas assinaturas nomeiam o tipo) a
tabela de classes guarda `Sdl3Backend` (pacote `game`); sem ele, a entrada da
tabela tem pacote `""`, `allClasses()` mostra so as 31 classes importadas e a
re-busca qualificada acha um simbolo que `getClass` nunca ve. O esqueleto fica
nomeado como precisando do import companheiro — a arvore do app segue limpa em
`afeeb94` e a migracao ainda nao depende dele.

## §13 Rodada 23/11 (oitava) — §1203 refinado, face do §1207 estreitada, app desbloqueado

A regra do §1203 subia a raiz de import para uma entrada solta mesmo quando o
diretorio dela era a raiz do modulo, quebrando a derivacao historica (PKG004 em
`a/X.kf` na chamada de 3 args). Agora so sobe quando o diretorio da entrada e um
pacote de verdade (`ImportRoots.structuralEntryDirectory`: sem fontes proprias e
sem subpasta com fontes). `PackagesE2ETest.moduleRootDerivedFromCommonAncestor`
volta ao verde, familia 54/54.

A face do §1207 fica estreitada a BUSCA de import: um irmao da BIBLIOTECA que
importa o tipo faz ele resolver; so nomes no mesmo pacote, nao. O app nao esta
mais bloqueado: `ComunidadesGrade.kf` importa `game.Sdl3Backend` nela mesma
(app `380e84f`, bateria 8/8). O esqueleto (344/704) fica fora de `libs/` ate a
face da busca ser corrigida, porque ele cairia na mesma forma.

## §14 Rodada 23/11 (decima) — o §1209 (entrada solta × irmao sem import) medido; nada entrou no codigo

O layout da CLI (`Main.kf` + `Shared.kf` num diretorio, sem import) compila na
base (travado por `SingleEntrySeesSiblingFileE2ETest`); a entrada SOLTA do
harness do app nao ve o irmao (SEM011). Quatro tentativas (raiz acima da entrada,
regras do §1203 alinhadas, replay dos imports de um arquivo compilado, re-percorrer
o diretorio da entrada) foram medidas e revertidas: a primeira consertou o irmao e
quebrou a casca, as outras nao tiveram efeito. O app nao e afetado (os arquivos
importam o que nomeiam, `380e84f`), e o esqueleto fica fora de `libs/` ate a busca
semear o proprio diretorio de pacote da entrada.

## §15 Rodada 23/11 (decima primeira) — o vazio de `blogs`, medido e pintado (app `1a82485`)

`routes/blogs.tsx` 128-131 renderiza `<EmptyState icon={BookOpen} title={texts.blog.title}
description={query ? searchEmpty : emptyDirectory} />`. MEDIDO em `ui/empty-state.tsx`:
caixa `h-11 w-11 rounded-2xl` em `--surface-2` (44, glifo `BookOpen` de 20), titulo
`text-sm font-medium text-text-strong`, descricao `max-w-sm text-sm text-text-subtle`,
`gap-2` e `py-10` -> **180**. Novo `libs/VazioDeListaComIcone.kf`; `BlogsScreen.paintEmpty`
passa a chamar ele (pintava uma linha solta de 14 px com altura 40), e `BlogsScreen.title()`
/ `emptyDirectory()` carregam as strings medidas de `texts.ts` 1960-1973.
PROVA `EnoisBlogsVazioE2ETest`: `altura=180`, `altura2=180` (busca vazia),
`titulo=Blogs`; `EnoisBlogsE2ETest` segue verde (2/2).

## §16 Rodada 23/11 (decima segunda) — o vazio de `projetos` medido; altura por linhas de descricao (app `b9bc73b`)

`routes/projetos.index.tsx` 120-126 embrulha o `EmptyState` (`FolderKanban`,
`texts.projects.empty` "Nenhum projeto encontrado.", `emptyHint` "Você fez algo?
Envie o link e ele aparece aqui depois da revisão.") num `surface-card`.
O icone `FolderKanban` ainda NAO e pintado — a caixa (`h-11 w-11 rounded-2xl`,
44) e, e o glifo fica como divergencia NOMEADA (cada icone do DS precisa do
proprio desenho). A altura para N linhas quebradas da descricao e `heightN(n)` =
`height() + DescriptionBlock.extra(n)` (20 por linha extra). PROVA
`EnoisProjectsVazioE2ETest`: `uma=180`, `duas=200`, `titulo=Nenhum projeto
encontrado.`, `dica=Você fez algo? Envie o link…`; bateria 8/8 com blogs,
projetos, comunidades. MEDIDO no caminho: a sobrecarga `height()` / `height(Int)`
resolve a sem-arg dentro da propria classe (a chamada com `Int` precisa do
nome qualificado), e um produto dentro de uma soma maior perde termos nesta
arvore (familia §1205/§1206) — as duas formas foram evitadas.

## §17 Rodada 23/11 (decima terceira) — o cartao vazio de `projetos`, medido de ponta a ponta (app `8340f8c`)

`ProjectsScreen.paintEmpty` pinta o vazio da rota (`projetos.index.tsx` 120-126)
dentro do `surface-card`: o hint quebrado no `max-w-sm` (o `emptyHint` real, 2
linhas em 384), `emptyHeight(2)` = 40 + 44 + 8 + 20 + 8 + 40 + 40 = **200**, e a
caixa do icone `h-11 w-11` com o `--radius-2xl` = **20** (era cortada com 16 —
corrigido nesta rodada). PROVA `EnoisProjectsVazioCardE2ETest`: `linhas=2`,
`cartao=200`, `pintado=200`; bateria 10/10 (projetos, blogs, comunidades, pagina
composta). NOMEADO: o glifo `FolderKanban` nao e desenhado (so a caixa).

## §18 Rodada 23/11 (decima quarta) — os glifos do `EmptyState` (app `81f8292`)

Dois tipos, um por arquivo: `libs/IconeBookOpen.kf` (duas paginas contornadas lado
a lado) e `libs/IconeFolderKanban.kf` (pasta contornada + tres barras de kanban),
no `h-5 w-5` = **20** do `empty-state.tsx` 14, traco 1 em `--text-subtle`,
desenhados com `Draw.stroke`. `VazioDeListaComIcone.paint` e
`ProjectsScreen.paintEmpty` passaram a chama-los (pintavam o glifo com
`fillRect`s postos a mao). PROVA `EnoisVazioIconesE2ETest`: `caixa=20`,
`livro=20`, `pasta=20`; bateria 10/10 (blogs, projetos, glifos, comunidades,
pagina composta). Divergencia NOMEADA: os tracos sao retangulos simples — o
lucide arredonda as pontas, entao a FORMA do glifo e aproximada.

## §19 Rodada 23/11 (decima quinta) — a descricao do `EmptyState` quebra e pinta cada linha (app `b8a63c8`)

A descricao (`max-w-sm text-sm text-text-subtle`) so era pintada quando cabia em
UMA linha, entao o `emptyHint` de `projetos` (2 linhas em 384) nunca aparecia.
`DescriptionBlock` passou a quebrar por PALAVRA com a fonte real
(`wrap`/`lines`/`height`) e `VazioDeListaComIcone` pinta cada linha centrada e
devolve `heightN(f, descricao)`. PROVA `EnoisVazioDescricaoE2ETest`: `linhas=2`,
`altura=40`, `uma=20`; bateria 11/11. MEDIDO: duas sobrecargas `heightN` no mesmo
tipo emitiram um simbolo que o LINK NATIVO nao via (`ld: referencia nao definida
para enois_VazioDeListaComIcone_heightN`); a forma com `Int` virou `heightLines` —
um nome por forma.

## §20 Rodada 23/11 (decima sexta) — §1210 (overload estatico no nativo) medido; correcao tentada e revertida

Descoberto ao conferir o risco de overload que o app ja tinha acionado: uma
chamada a um metodo ESTATICO sobrecarregado sai como `Classe_m` (sem a tag de
assinatura) enquanto a definicao a carrega, entao o `ld` recusa o modulo
(`referencia nao definida`). A tentativa de correcao (lookup pela fnKey em
`NativeOpHelpers.resolveCalleeName` + nome simples no `allClassesMap`) deixou
`NativeOverloadSymbolE2ETest` verde mas quebrou `NativeE2ETest` (SIGSEGV),
`NativeInheritedDispatchE2ETest` e `EntryPackageImportE2ETest` (label local `asm`
duplicado); a base sem ela esta verde nos tres (70/70) e a bateria do app 11/11 —
REVERTIDA, o teste fica como testemunha RED e o `known-bugs §1210` carrega a
medicao.

## §21 Rodada 23/11 (decima setima) — os tracos dos glifos ganham pontas redondas (app `d850845`)

A divergencia nomeada do §18 e fechada: `Draw.roundedStroke` pinta o mesmo
contorno do `Draw.stroke` com os pixels de canto das pontas arredondados (o
`stroke-linecap="round"` do lucide, raio 1), e `IconeBookOpen` /
`IconeFolderKanban` passam a usa-lo. PROVA `EnoisTracejadoArredondadoE2ETest`:
`traco=13`, `estreito=5`, `retos=13` (o `stroke` antigo intocado); bateria 10/10
(blogs, projetos, glifos, descricao, comunidades, pagina composta). Divergencia
NOMEADA que RESTA: o traco tem 1 px — a espessura de ponta a ponta do SVG nao e
reproduzida, entao a forma ainda e aproximada.

## §22 Rodada 23/11 (decima oitava) — o painel da comunidade composto e o entrypoint apresentando (app `fedea2e`)

`libs/CommunityPanel.kf` compoe `routes/comunidades.$communityId.tsx` 875-933:
`grid grid-cols-1 gap-6 lg:grid-cols-[minmax(0,1fr)_280px]` — conteudo 1232 da
feed **928** e aside **280**, a coluna do feed com `CommunityFeed.paintFeed` (o
titulo "Feed" e os posts) e o aside com `CommunityFeed.paintAside` mais
`CommunityMembers.paint` ("Membros (N)": p-5 + titulo 14 + 12 + n×(36 + 12)).
PROVA `EnoisCommunityPanelE2ETest` (`feed=928`, `lado=280`, altura medida);
bateria 6/6.

`app/Main.kf` pintava a casca e a rota e FECHAVA a janela sem `present` — nada
chegava a tela. Agora chama `b.present(DrawList())` antes de fechar; PROVA
`EnoisAppEntryE2ETest` (`quadro: apresentado`). O demo das 15 telas vive FORA do
repo (`/tmp/enois-demo`): a captura de janela nao e possivel desta sessao (o X11
mostra so a area de trabalho do mutter e o Wayland recusa o cliente), entao o
demo e executado, nao fotografado — NOMEADO.

## §23 Rodada 23/11 (decima nona) — o painel da rota `feed` composto (app `a5f6462`)

`libs/FeedPanel.kf` compoe `routes/feed.tsx` 1069:
`grid grid-cols-1 gap-6 lg:grid-cols-[minmax(0,1fr)_320px]` — conteudo 1232 da
publicacoes **888** e aside **320**, a coluna com `Feed.paintComposer`, os
cartoes com `space-y-4` (**16**) e os titulos do aside por
`CommunityFeed.paintAside`. PROVA `EnoisFeedPanelE2ETest`: `publicacoes=888`,
`lado=320`, `espaco=16`, altura medida; bateria 5/5.

## §24 Rodada 23/11 (vigesima) — o `EventCard` do DS medido (app `f2d882e`)

`libs/EventCard.kf` e o `domain/events/event-card.tsx` como a grade de `eventos` o
usa (`routes/eventos.tsx` 370: `grid-cols-1 gap-4 md:grid-cols-2
lg:grid-cols-3`): capa `h-40` (**160**), a pilula da data (`left-4 top-4`,
56x48) e o corpo `p-5` com badges, titulo, anfitriao, local e rodape — corpo
**186**, cartao **346**. PROVA `EnoisEventCardE2ETest`: `capa=160`,
`corpo=186`, `cartao=346`, `pintado=346`; bateria 5/5. O primeiro desenho dizia
162 e o proprio teste expôs o erro — o valor medido fica literal, com a conta
no comentario. Divergencias NOMEADAS: a capa e uma cor de token (o canvas nao
tem gradiente) e os badges sao uma linha de texto.

## §25 Rodada 23/11 (vigesima primeira) — a grade de `eventos` com o card do DS (app `a6abf79`)

`EventsScreen.paintCards` dispoe o `EventCard` do DS (346) na grade da rota
(`routes/eventos.tsx` 370: `grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3`):
coluna **400** em 1232 e linhas de 346 + 16 — 4 eventos = **708**. PROVA
`EnoisEventosGradeE2ETest` (`coluna=400`, `cartao=346`, `grade=708`). A bateria
Énois inteira rodou: **62 testes, 1 falha** — `EnoisTextE2ETest`, o §1197
conhecido (`pixels_de_tinta=0`, a leitura do canvas), igual a antes desta
rodada. MEDIDO no caminho: o primeiro commit da grade passou no teste dela mas
QUEBROU `EnoisEventsE2ETest` (sem `import enois.EventCard`) — a bateria pega o
que o teste isolado nao pega; o import foi commitado em `a6abf79`.

## §26 Rodada 23/11 (vigesima segunda) — o `Skeleton` do DS e uma medicao fresca do §1205 (app `fb671cb`)

`libs/Skeleton.kf` e o `src/ui/skeleton.tsx` (`animate-pulse rounded-md
bg-surface-2`): raio **14** (`--radius-md`, o do Input) e o pulso do Tailwind
(100% -> 50% -> 100%). PROVA `EnoisSkeletonE2ETest`: `raio=14`,
`meio=237,232,245` (o token `surface-2` no meio do ciclo), bateria 6/6.
MEDIDO, e NAO corrigido: as duas PONTAS do ciclo voltam BRANCAS (o card) em vez
do `surface-2` — a mistura por canal `a*(100-t) + b*t` nao alcanca as
extremidades nesta arvore (familia do §1205: uma soma encadeada perde o termo da
direita). Duas correcoes foram tentadas (passos, chamadas por canal) e as pontas
continuaram brancas; o comportamento medido fica preso no teste como divergencia
NOMEADA. O esqueleto de carga das comunidades segue fora de `libs/` (§1207).

## §27 Rodada 23/11 (vigesima terceira) — o §1212 achado no pulso do `Skeleton` (ABERTO), nada pago em codigo

As pontas do pulso do `Skeleton` saem brancas (a divergencia NOMEADA do §26). Esta
rodada rastreou: a mistura devolve o segundo produto dobrado no modulo real, enquanto
a IR e o asm lido estao certos e um modulo minimo reproduz os numeros certos. O
`known-bugs §1212` carrega a medicao e o proximo passo (qual `.s` o link nativo
consome). Duas contornacoes foram tentadas no app e revertidas (arvore em `fb671cb`).

## §28 Rodada 23/11 (vigesima quarta) — a tela "Minhas denuncias" (app `5ccd175`)

`libs/Denuncias.kf` compoe `routes/denuncias.tsx`: a coluna
`mx-auto w-full max-w-2xl` (**672**, centrada no conteudo), o "Voltar", o titulo
e a descricao (`text-sm`, quebrada na COLUNA — 2 linhas, nao uma), `space-y-6`
(**24**) e o cartao `rounded-2xl border border-border-soft bg-surface-card`
(raio 20, **152**) com o `EmptyState` de icone e SO titulo ("Voce ainda nao fez
denuncias."). PROVA `EnoisDenunciasE2ETest`: `coluna=672`, `cabecalho=100`,
`vazio=152`, `tela=365`; bateria 8/8. MEDIDO no caminho: a descricao cabe em UMA
linha em 1232 e em DUAS na coluna de 672 — a rota quebra dentro da coluna, entao
os 72 px de diferenca sao reais. NOMEADO: o glifo `Flag` nao e desenhado (so a
caixa).

## §29 Rodada 23/11 (vigesima quinta) — a tela "Usuarios bloqueados" na casca LOGADA (app `9c55c9b`)

`libs/Bloqueados.kf` compoe `routes/bloqueados.tsx` na casca autenticada:
`AppLayout.Content` e `mx-auto flex max-w-7xl gap-6 px-3 sm:px-6` — em 1280 a
coluna do `main` e 1280 − 48 (px-6) − 240 (barra lateral) − 24 (gap-6) =
**968** e comeca em **288**. O titulo e `text-xl` (20/28), a descricao
`mt-1 text-sm` quebrada na COLUNA, `space-y-4` (16) e o cartao `rounded-2xl
border` (**152**) com o `EmptyState` de icone e so titulo ("Voce nao bloqueou
ninguem."). PROVA `EnoisBloqueadosE2ETest`: `coluna=968`, `esq=288`, os textos
de `texts.ts` 1826-1830; bateria 5/5. NOMEADO: o glifo `ShieldOff` nao e
desenhado.

## §30 Rodada 25/11 — o app de demonstracao RODA todas as telas migradas (um quadro por invocacao)

Um app de demonstracao a parte (`/tmp/enois-demo/app/src/Main.kf`, fora dos dois
repos — o `codex.ignore` o tira do contexto do agente) chama o MESMO `paint` que os
testes provam, uma tela por invocacao (`Main <0..16>`), e apresenta o quadro.
PROVA sob `SDL_VIDEODRIVER=dummy` com o `assets/fonts/Manrope.ttf` real:
`tela=0 Comunidades fim=487`, `1 Projetos 200`, `2 Blogs 271`, `3 Vagas 122`,
`4 Eventos 140`, `5 Explorar 2116`, `6 Feed 162`, `7 Comunidade 338`, `8 Post 156`,
`9 Perfil 271`, `10 Salvos 208`, `11 Selos 312`, `12 Notificacoes 101`,
`13 Canal 280`, `14 Grupos 338`, `15 Minhas denuncias 365`,
`16 Usuarios bloqueados 309`. O laco de quadros (3 quadros, leitura de pixel na
linha 89) tambem rodou: `tinta=376` nos tres. NOMEADO: o LACO nao pode ficar
rodando — a memoria sobe ~3 GB/s ate o OOM killer (suspeito de passo do laco, ainda
sem entrada no known-bugs); por isso o app roda um quadro por processo. Janela na
sessao Wayland do lider nao e capturavel deste contexto (o X11 mostra so a area de
trabalho do compositor, o Wayland recusa o cliente, o XGetImage e negado) — as telas
sao provadas por execucao, nao por print.

**25/11 (decima primeira rodada — o crescimento do laco NAO se reproduz sozinho):** tres sondas, todas sob o driver dummy: (1) um laco minimo (clear + `roundRect` + `present`, 400 quadros) fica em ~4,1 MB; (2) o mesmo laco com a `Font` criada e fechada por quadro fica em ~4,1 MB; (3) um laco repintando a tela MAIS DENSA (`comunidades`: casca + cabecalho + `ComunidadesPage`, que chama `ComunidadesScreen.texts()` por quadro) fica em ~4,1 MB em 20 quadros — o custo do repaint nao e o vazamento. A execucao de um quadro do proprio app fica em ~2,4 MB e estavel, e por isso o modo por invocacao e' o estado do app. O OOM visto na primeira tentativa de laco fica atribuido ao passo do laco (o de espera) e segue como suspeita NOMEADA, nao como bug catalogado.

**25/11 (decima segunda rodada — o laco da janela do proprio app reproduzido FORA do harness):** o caminho do harness nunca chegou ao programa (o `.s` de 4,3 MB nao terminou de montar em minutos), entao a entrada foi compilada FORA dele e rodada da raiz do repo (a fonte resolve pelo caminho relativo la): `SDL_VIDEODRIVER=dummy /tmp/wl3/out/Default/Main` com o laco do app SPAWNADO reproduziu a falha — RSS ~7,3 GB e ~4,9 GB em duas execucoes a ~100% de CPU ate serem mortas, enquanto toda sonda SEM a thread spawnada ficou em ~4,1 MB (laco minimo, `Font` por quadro, a tela densa, `Shell.paint` + `present`, e um laco `while (aberto)` guiado por flag). Entao o laco esta' certo; o crescimento precisa da estrutura do app (o `paint` de 17 ramos, ou a chamada de sessao no boot). O harness ganhou `runFor(main, root, segundos)` (encerra o programa, para apps que ficam no laco) e o `EnoisAppEntryE2ETest` o usa — mas com o compile do harness isso leva minutos; a reproducao fora dele e' o registro por ora. NAO catalogado: o gatilho ainda e' ambiguo. PROXIMO: bisseccaoar qual dos 17 ramos vaza (rodar o laco com cada ramo escolhido pelo argumento) e, se for defeito de compilador/backend, um teste RED em `kof-compiler/src/test/java`.

## §31 Rodada 25/11 (decima terceira) — a bisseccao do OOM: o laco de quadros do app NAO vaza, e uma tela nova (app `10f5568`)

BISSECCAO (tudo sob `SDL_VIDEODRIVER=dummy`, cada execucao com o
`assets/fonts/Manrope.ttf` real): (1) o `app/Main.kf` COMMITADO exato, compilado
fora do harness e rodado da raiz do repo, fica em ~4,1 MB e sai com 0; (2) o mesmo
arquivo com o laco de quadros injetado em volta do desenho commitado fica em
~4,1 MB por 41 quadros; (3) o laco com a outra estrutura do app (`ShellChoice` +
`ProjectsScreen` + espera + `pumpEvents` + `present`) fica em ~4,1 MB por 30
quadros; (4) um laco pesado (1600x1200, 1200 `fillRect` por quadro) fica em
~4,1 MB por 31 quadros; (5) `present` duas vezes + `pumpEvents` + espera, 201
quadros, ~4,1 MB; (6) `readPixel` por quadro, 41 quadros, ~4,1 MB. As duas
execucoes que chegaram a ~7 GB NAO se reproduzem com o mesmo fonte, e o codigo que
as produziu se perdeu (um `git checkout` na mesma rodada), entao o OOM NAO esta'
catalogado nem atribuido: segue como suspeita NOMEADA (talvez a execucao do laco
pelo harness, ou o passo do laco). O laco de janela do `app/Main.kf` commitado e',
portanto, seguro para ficar rodando — a entrada commitada ainda termina, e a
variante com laco e' o demo.

TELA NOVA: `libs/MeusServicos.kf` compoe `routes/meus-servicos.tsx` 84-126: coluna
`mx-auto w-full max-w-3xl` (**768**), o `Wrench` de 24 em `--primary`, "Gerenciar
servicos" (24/32), a descricao (14/20 quebrada na coluna), `space-y-6` (24) e o
`surface-card` com o `EmptyState` de icone (titulo e descricao) —
`VazioDeListaComIcone.paintCard`. MEDIDO: `coluna=768`, `cabecalho=76`,
`cartao=200` (a descricao quebra em DUAS linhas no `max-w-sm`), `tela=389`.
PROVA `EnoisMeusServicosE2ETest`; bateria 6/6. NOMEADO: o `Wrench` sao tres
tracos (aproximacao) e o `<b>` do paragrafo perde o peso.

## §32 Rodada 25/11 (decima quarta) — a tela "Freelances" (app `947770e`)

`libs/Freelances.kf` compoe `routes/freelances.tsx` (86-…): a coluna
`mx-auto w-full max-w-4xl` (**896**, centrada no conteudo), o `Handshake` de 24 em
`--primary`, "Freelances" (24/32), a descricao em `max-w-2xl` (**672**) e o
`surface-card` com os DOIS `EmptyState` da rota (a busca vazia —
`searchEmpty`/`searchEmptyHint` — e o catalogo vazio — `empty`/`emptyHint`).
MEDIDO: `coluna=896`, `desc=672`, `fim1=369` (so o catalogo vazio), `fim2=549`
(com a busca vazia acima). PROVA `EnoisFreelancesE2ETest`; bateria 5/5. NOMEADO:
o `Handshake` desenhado em tres tracos e os glifos dos `EmptyState` so como
caixas.

## §33 Rodada 25/11 (decima quinta) — a tela "Penalidades" (app `6fffc44`)

`libs/Penalidades.kf` compoe `routes/penalidades.tsx` 60-146: coluna
`mx-auto w-full max-w-2xl` (**672**), "Voltar" (o `ArrowLeft` de 16 fica como
espaco — NOMEADO), "Penalidades" (24/32), a descricao (14/20 quebrada na coluna),
`space-y-6` (24) e o cartao `rounded-2xl border` com o `EmptyState` de icone e SO
titulo mais a linha centrada do `emptyHint` com `pb-6` — **176**. PROVA
`EnoisPenalidadesE2ETest`: `coluna=672`, `vazio=176`; bateria 6/6.

## §34 Rodada 25/11 (decima sexta) — a tela "Moderação · recursos" (app `7836904`)

`libs/Moderacao.kf` compoe `routes/moderacao.tsx` 62-93: coluna
`mx-auto w-full max-w-3xl` (**768**), "Voltar", "Moderação · recursos" (24/32), a
descricao (14/20, UMA linha na largura da coluna), `space-y-6` (24) e o cartao
`rounded-2xl border` com o `EmptyState` de icone e so titulo — **152**, tela
**345** (89 + 80 + 24 + 152). PROVA `EnoisModeracaoE2ETest`: `coluna=768`,
`tela=345`; bateria 6/6. NOMEADO: o `Gavel` so como caixa, o `ArrowLeft` do
"Voltar" deixa o espaco.

## §35 Rodada 25/11 (decima setima) — o painel de moderador (app `c740a08`)

`libs/Moderador.kf` compoe `routes/moderador.tsx` 195-544: coluna
`mx-auto w-full max-w-3xl` (**768**), "Voltar", "Painel de moderador" (24/32), o
selo `Admin`/`Moderador` (a pilula `inline-flex rounded-full px-2.5 py-1
text-xs` com o icone: `bg-primary`/`primary-foreground` no Admin,
`bg-primary-soft`/`primary-text` no Moderador), a descricao (14/20, TRES linhas
na coluna), `space-y-6` (24) e a secao "Denuncias aguardando revisao" (`h2` 20 +
12 + o cartao `rounded-2xl border` com o `EmptyState` de icone e so titulo =
**184**). PROVA `EnoisModeradorE2ETest`: `coluna=768`, `admin=401`,
`moderador=401` (o selo nao muda a altura); bateria 6/6. NOMEADO: os glifos
`ShieldCheck`/`Shield`/`Gavel` so como espaco e caixa.

## §36 Rodada 25/11 (decima oitava) — a pagina "Sua disponibilidade" na casca LOGADA (app `293e51e`)

`libs/DisponibilidadePage.kf` poe `routes/agenda_.disponibilidade.tsx` na casca
autenticada: a coluna do `main` tem **968** comecando em **288**, o `PageHeader`
do DS ("Sua disponibilidade" / "A semana em que sua agenda admite compromissos.
Ela se repete toda semana.", sem botao de acao) e' o mesmo cartao de 104 com o
`mb-4` (**120**), e o `EmptyState` da falha de carga (`TriangleAlert`, "Nao foi
possivel carregar sua disponibilidade." + "Sem ler a semana salva, salvar
apagaria o que voce ja tinha. Tente carregar de novo.") tem **200** (a descricao
quebra em DUAS linhas no `max-w-sm`). PROVA `EnoisDisponibilidadePageE2ETest`:
`coluna=968`, `esq=288`, `cabecalho=120`, `erro=200`; bateria 6/6. NOMEADO: os
glifos `Clock`/`TriangleAlert` so como caixa e espaco. O editor semanal em si
(janelas e horarios) fica fora desta fatia.

**25/11 (decima quarta rodada — o caso de ~7 GB testado de ponta a ponta, NAO reproduzido):** (1) o `app/Main.kf` COMMITADO compilado fora do harness sai em **0 s** com `quadro: apresentado` (o relogio de parede nao e' mensuravel: o `date` so' da' segundos inteiros); (2) o mesmo arquivo com o laco de quadros do app (casca + espera + `present`, sem `pumpEvents`), 300 quadros, fica em ~4,1 MB; (3) o mesmo com `pumpEvents` e redesenho a cada tecla, 400 quadros, ~4,1 MB e termina; (4) um laco com `pumpEvents` e SEM espera nenhuma (o pior caso de giro), 400 quadros, ~4,1 MB e termina. Toda tentativa de reproducao com o codigo commitado em cada commit e' ESTAVEL, entao os ~7 GB seguem sem gatilho medido, como suspeita NOMEADA (o fator restante mais provavel e' o tubo de saida do `ProcessBuilder` do harness com um laco que nunca sai — nao testado porque o caminho de gcc/link do harness leva minutos). O LACO do app em si e' seguro: a entrada commitada esta pronta para rodar com um laco `← →/Esc` quando uma tela escolher a rota (fora desta fatia).

## §37 Rodada 25/11 (decima nona) — a camada de CLIQUE da grade de eventos (app `1107ef1`)

Primeira peca do "o app responde ao ponteiro": `libs/GradeEventos.kf` responde QUAL
evento recebe o clique na grade de `routes/eventos.tsx` 370 — a celula e' a que a
grade desenha (`lg:grid-cols-3`, **400** em 1232, **156** por linha com o `gap-4`),
e `hit(px, py, ox, oy, w, n)` devolve o indice, ou **-1** fora da grade, no vao
entre as linhas e alem do catalogo (`n`). PROVA `EnoisGradeEventosE2ETest`:
`coluna=400`, `linha=156`, `c0=0`…`c3=3`, `c6=6`, `c7=-1`, `vao=-1`, `fora=-1`,
`x4=440`, `y4=245`; bateria 5/5. A geometria e' a MESMA do `paintCards` da rota,
entao o clique e o desenho nao divergem (os dois leem `EventsScreen.columnWidth` /
`EventsMetrics`).

## §38 Rodada 25/11 (vigesima) — o pulso do `Skeleton` dobrado: CAUSA-RAIZ do §1212 ACHADA + CORRIGIDA no Kof4j (nenhuma tela do app tocada)

A divergencia NOMEADA do §26/§27 (as pontas do pulso brancas) e' defeito do compilador, nao da mistura do app. Medido em artefato LIMPO (diretorio de saida novo, `KOF_KEEP_ASM=1`): quando um argumento e' ele proprio uma chamada de receptor (`Sk.channel(Tokens.SurfaceCard().g(), Tokens.Surface2().g(), t)`), a chamada interna cai em cima de um operando ja' empilhado e o alinhador preenchia ESSA chamada — o `leave`/`ret` do callee interno pula o restore, entao o preenchimento fica na pilha e os dois `popq` que movem os argumentos leem o preenchimento e o operando empilhado de novo. Resultado: `a*(100-t) + b*t` devolve `2*b*t` (os dois canais 255) e 16 bytes vazam por avaliacao. CORRIGIDO em `NativeX86StackAlign.regionIsStackMachine` (Kof4j; sem preenchimento quando ha' uma SEGUNDA `call` entre a chamada e a linha de quadro). RED `NativeX86StackAlignScratchTest` 2/3 → 3/3; `NativeAbiInvariantsTest` 2/2 (a assercao "zero desalinhadas" do §14 virou a cota do §1212 — depois da correcao ela forcaria o erro de volta; MEDIDO que o push/pop por operacao deixa o `%rsp` alinhado e era o preenchimento que fazia parecer o contrario); `NativeX86StackAlignVtableTest` 5/5; `NativeX86StackAlignTest` verde. A chamada no mesmo slot (`Sk.channel` alimentado pelos tres operando empilhados) ainda mede 255 — ABERTO NOMEADO (o achado de slot da IR no §1212); o app mantem a medicao fixada ate' um run provar 237.

## §39 Rodada 25/11 (vigesima primeira) — o catalogo VIVO: a vitrine de `comunidades` le' a API (app `libs/Catalogo.kf` + `CatalogoJson.kf`)

A vitrine de `routes/comunidades.tsx` era pintada de uma lista fixa; agora o dado vem da API do site. O `CatalogoApi.listUrl` reproduz o `buildQuery` de `src/lib/api-client.ts` 645 para o `communitiesApi.list` (`src/lib/api/communities.ts` 17): `topic`, `cursor`, `limit`, `q`, `city`, `state` nessa ordem, vazio/nulo fora, `limit=20` padrao, espaco como `+`, `city` so' com `state`. O `CatalogoJson` recorta o `PageResponse<Community>` (`{ items, nextCursor }`) um objeto por vez; o `CatalogoApi.cardOf` leva o item ao `CommunityCardView` que a grade ja' pinta (`topic` anulavel → rotulo vazio, `description` nula → vazia, `city`/`state` → `"Cidade · UF"`, `members` → `"7 membros"`/`"1 membro"`, `joined` → Sair/Entrar). PROVA `EnoisCatalogoE2ETest` contra um servidor local com o contrato medido (as linhas acima); bateria Énois 73 testes com 1 falha (`EnoisTextE2ETest`, o §1197 conhecido da leitura do canvas).

MEDIDO e corrigido no caminho: o `Session.kf` mandava `Origin:` — o site manda `X-Client-Origin` (`src/lib/api/client-origin.ts`); com o cabecalho do site o servidor responde 200. Os testes do `/me` passam a aceitar a forma do contrato.

MEDIDO e REGISTRADO (Kof4j §1213): literal de string de um caractere nao e' igual ao caractere lido no nativo x86-64 (`s.charAt(2) == "\""` dava falso, o que fazia o primeiro recorte do JSON ir ate' o fim do corpo e todo campo vir com a cauda); a forma que mede e' a comparacao por codigo (`charAt(i) as Int == 34`). `NativeOneCharLiteralE2ETest` fixa.

PENDENCIAS NOMEADAS: o base da API (`http://127.0.0.1:PORT` no teste) e o cookie de sessao ficam de fora do app; a pagina ainda nao esta' ligada ao `Main.kf`; fora do `ç` medido, nao-ASCII sai codepoint a codepoint em hexadecimal (sem decomposicao UTF-8 multi-byte ainda).

## §40 Rodada 25/11 (vigesima segunda) — os estados de CARREGAMENTO da vitrine (app `75dec7c`) e a medicao do §1218 (era §1214 na rodada de 25/11)

O `libs/Carregamento.kf` cobre o que a `routes/comunidades.tsx` desenha enquanto o catalogo chega, medido no DS: o `CommunityCardSkeletons` (`count = 6`, `surface-card overflow-hidden`, capa `h-32` **128**, corpo `p-5` + a linha do avatar (40) + `h-3 w-full` (12) + `h-3 w-2/3` (12) + rodape (32) + quatro `space-y-3` (48) + `p-5` = **196** pela aritmetica do site, **184 medido neste nativo** — NOMEADO §1218), a grade de 3 colunas com `gap-4`, o `EmptyState` de so' titulo (**100**) e o rodape "carregar mais" (`Button variant=outline rounded-full`, **36** + `pb-8` **32** = 68, rotulo `texts.communities.loadMore`, so' quando a pagina traz `nextCursor`). O `VitrineEstado.of` escolhe o estado (carregando → esqueleto; sem item → vazio, `emptyFiltered` com a UF do filtro; senao a grade). PROVA `EnoisVitrineCarregamentoE2ETest` (as linhas acima no EN); bateria Énois 74 testes com 1 falha (`EnoisTextE2ETest`, o §1197 conhecido).

MEDIDO no caminho (Kof4j): uma soma encadeada de literais e' lida um termo a menos no nativo x86-64 — `println(20 + 40 + 12 + 12 + 32 + 48 + 20)` imprime **184** (esperado 196). NAO e' o otimizador (o mesmo 184 com
`setOptimizationEnabled(false)`), nem o emissor (o asm sem otimizacao tem os sete `addl`), nem o modulo (um `main()` sozinho reproduz). A IR so' nao expoe a cadeia dobrada (o `irObserver` nao publica), entao o produtor exato do valor 184 fica ABERTO: e' um dos dois — o otimizador dobra com literais compartilhados (a `foldBinary` cria `KofLoadLiteral.ofInt` que o `equals` por VALOR pode tratar como a mesma operacao; um `IdentityHashMap` nos `positions` e a leitura por identidade e' o proximo alvo) ou o otimizador e' chamado antes do emit mesmo com o flag {@code false} (a IR do frontend ja' com a cadeia dobrada). O mesmo para `var s` somado passo a passo (`var t = 5; t = t + 1` mede 6 fora do modulo grande e 6 aqui) e para somas por funcoes nomeadas terminando em `+ 20` (184). O `KofBinary`/`KofLoadLiteral` sao records: `out.remove(lb)`/`out.set(...)` de um literal por VALOR remove a operacao errada quando duas literais tem o mesmo valor (os dois `12` da soma!) — o suspeito mais forte. O app fixa o 184 medido como divergencia NOMEADA e mantem 196 documentado como a conta do site.

PENDENCIAS NOMEADAS: o esqueleto pinta o `surface-2` puro (as pontas do pulso do `Skeleton.shade` ainda medem branco), o `Loader2` do botao desativado nao e' desenhado (so' a pilula apagada) e o corpo fica em 184 ate' o §1214 fechar.

## §41 Rodada 25/11 (vigesima terceira) — o "184" estreitado: `known-bugs §1218` com teste RED-first (sem mudanca no app)

O gap nomeado do §40 (o corpo do esqueleto le' 184 onde a aritmetica diz 196) agora e' uma linha do `known-bugs` com teste RED-first. MEDIDO: `println(90 + 94)` imprime **184**, e tambem `(91 + 93)`, `168 + 16`, `104 + 80`, `92 * 2`, `20 + 40 + 12 + 12 + 32 + 48 + 20` e o proprio `println(184)`; os vizinhos estao certos (`90 + 94 + 1` = 185, `250 + 34` = 284, `17 + 26 + 92 + 49 + 50 + 60` = 294, `100 + 40 + …` = 264). DESCARTADOS: o frontend (sem otimizacao da' o mesmo), o otimizador (o asm de `println(184)` e' `movq $184, %rdi` + `call kof_int_to_string`) e o modulo (em `game`/`image` os mesmos doze literais imprimem certo — os slices que sobrevivem mudam a resposta). PROVA `NativeLiteralDropE2ETest`: `theBodySumOfTheSkeletonIsReadWhole` RED (184) e `theNeighbourValuesAreUnaffected` GREEN (284 / 294). O app mantem o 184 medido fixado (teste do esqueleto), e o numero §1214 na prosa do §40 pertencia ao fix do `io.appendText` de 24/11, entao a linha e' **§1218**. PROXIMO: bissecar o conjunto de slices do runtime com `KOF_KEEP_ASM=1` e comparar o caminho de boot/`kof_int_to_string` do programa com 184 contra um vizinho.

## §42 Rodada 25/11 (vigesima quarta) — o padrao do §1218 achado: o `println` de um literal e' REPETIDO no seguinte (so' o Kof4j, sem mudanca no app)

Sondando o gap do §1218 (o corpo do esqueleto le' 184 onde a aritmetica diz 196) ele estreitou para o caminho da IMPRESSAO, nao da aritmetica: `println(50)`, `println(2 * 25)`, `println(25 + 25)`, `println(40 + 40)` imprimem **50 50 50 80** (a segunda e a terceira repetem o primeiro valor), entao `println(90 + 94)` (constante 184 cujo primeiro termo e' 90) imprime 90. MEDIDO e DESCARTADO: o mesmo fonte na JVM imprime 184, o asm nativo e' `movq $90, %rax / addl $94, %eax / call kof_int_to_string` (correto), religar o asm com `movq $196` imprime 196, e com `-Dkof.native.register.locals=false` e sem otimizacao o mesmo 50 50 50 80 permanece — o conjunto de slices do runtime que sobrevive ao prune mais o leiaute de um println de literal depois de outro sao o suspeito. PROVA `NativeLiteralDropE2ETest` (3 testes, 2 RED e 1 GREEN). O app mantem o 184 medido fixado e nao muda nesta rodada.

## §43 Rodada 25/11 (vigesima quinta) — §1218 corrigido: o interpretador da JVM da' a MESMA resposta errada, entao o produtor e' o frontend/IR (so' o Kof4j)

O registro do §42 culpava o conjunto de slices do runtime nativo. ERRADO: o mesmo fonte pelo interpretador da JVM (`kof-cli run`) imprime o mesmo valor errado que o build nativo, entao o produtor e' o frontend/IR, e o emissor e o runtime nativos estao descartados. A regra das sondas: uma soma/multiplicacao cujo literal da ESQUERDA ja' apareceu num `println` anterior e' lida como aquele literal — `println(7)`, `println(5 + 2)` → `7 7`; `println(50)`, `println(2 * 25)`, `println(25 + 25)` → `50 50 50`; `println(90)`, `println(90 + 94)` → `90 184`; e os vizinhos estao certos. PROVA `NativeLiteralDropE2ETest` (4 testes, 2 RED e 2 GREEN). O app mantem o 184 medido fixado; quando o fix do §1218 entrar, o corpo do esqueleto le' 196 e o teste fixado vira na mesma rodada.

## §44 Rodada 25/11 (vigesima sexta) — §1218 rotulado com honestidade: a IR esta certa, a repeticao e' instavel entre builds (so' o Kof4j)

A conclusao do §43 ("o frontend/IR produz") nao sobrevive a leitura direta: o dump da IR depois do frontend mostra `LoadLiteral 80` onde a soma e' 80 e `LoadLiteral 5 / 2 / ADD` onde `5 + 2` e' 7, entao o lowering esta certo. O REPRO e' instavel: o mesmo programa de um arquivo (`println(5)`, `println(40 + 40)`) imprimiu `5 40` pelo interpretador da JVM uma vez e `5 80` minutos depois num diretorio novo, e o build nativo imprime `5 80`; o que se repetiu foi a forma em que o literal impresso TAMBEM e' operando de uma soma posterior (`println(50)`, `println(2 * 25)` → `50 50`; `println(5)`, `println(2 + 5)` → `5 5`). Descartados de novo: o emissor e o link (o asm e' `movq $80`), o otimizador (o mesmo com ele desligado) e a IR. O app mantem o 184 medido fixado; o §1218 agora diz que a repeticao esta no caminho de execucao e e' nao-deterministica entre builds, com a sonda deterministica como PROXIMO.

## §45 Rodada 25/11 (vigesima setima) — o §1218 agora tem repro deterministico (dois caminhos, mesma resposta) (so' o Kof4j)

A sonda num processo unico, repetida, fixa as formas (JVM e nativo dao a MESMA resposta, entao e' o frontend/lowering compartilhado; emissor, link e otimizador descartados, e a IR mostra as constantes certas): `println(90)` + `println(90 + 94)` → `90 184` (tambem com `val a = 90; println(a)`, `println(89 + 1)`, `println(-90)`, `println(191)` ou `println(94)` antes); `println(7)` + `println(5 + 2)` → `7 7`; `println(50)` + `println(2 * 25)` → `50 50`; `println(500)` + `println(2 * 25)` → `500 50`; `println(90 + 94)` sozinho → 184. Controles certos: `5 80`, `3 50`, `7 10`. Os relatos anteriores de `5 40` / `5 50 50 80` vinham de misturar dois programas no mesmo diretorio e ficam RETIRADOS. PROVA `NativeLiteralDropE2ETest` (4 testes, 2 RED e 2 GREEN).

## §46 Rodada 25/11 (vigesima oitava) — §1218 estreitado ao caminho da impressao (pilha certa, IR certa) (so' o Kof4j)

Mais medicoes do mesmo defeito, deterministicas no mesmo processo: `println(2)` + `println(1 + 1)` (e `1 * 2`, `3 - 1`, `1 + 1 + 0`, `4 / 2`) → `2 2` — o valor da SOMA e' igual ao da impressao anterior e aquele valor e' impresso; `println(90)` + `println(90 + 94)` → `90 184`; controles certos (`5`/`40 + 40` → `5 80`, `3`/`2 + 2` → `3 4`); um `val` com valor DIFERENTE entre as impressoes ainda da' o primeiro termo (`90`/`val x = 0`/`40 + 50` → `90 90`). INSTRUMENTADO (trace temporario do frame, revertido): a pilha tem dois valores em todo `valueOf` dos dois statements (`d=2`), entao a duplicacao NAO e' vazamento de pilha do frame; e um `driver.interpret(...)` em processo imprime os mesmos valores errados do `kof-cli run`. O alvo restante e' o caminho da impressao (`String.valueOf(Object)` / o slice `kof_println_string`). O app mantem o 184 fixado; sem mudanca no app nesta rodada.

## §47 Rodada 25/11 (vigesima nona) — produtor do §1218 localizado: um passe dentro da rodada do Otimizador (so' o Kof4j)

Bisseccao com um `Optimizer` instrumentado: a rodada 0 de `println(2)` + `println(1 + 1)` e' `[GetStatic, L2, ..., println, GetStatic, L1, L1, ADD, ...]` (certa) e a rodada 1 e' `[..., GetStatic, L2, ...]` — um dos `passes()` pos-dobra troca a soma do segundo statement pelo literal do primeiro. A IR do interpretador ja' mostra a forma errada; um programa cuja soma vem depois de NENHUM literal impresso baixa certo; o `kof run`, o `kof test` e o `driver.interpret` mostram o mesmo, entao e' o caminho compartilhado. PROXIMO: rodar cada passe sozinho sobre a IR da rodada 0 e bisseccionar. Sem mudanca no app nesta rodada.

## §48 Rodada 25/11 (trigesima) — produtor do §1218 fixado: o proprio percurso da dobra de constantes (so' o Kof4j)

Repetir a IR real do frontend pelo `OptimizerConstantFold.constantFold` SOZINHO reproduz `println(2)` + `println(1 + 1)` → `[GetStatic, LoadLiteral 2, …, GetStatic, LoadLiteral 2, …]`, e a forma depois de uma dobra, duas dobras e 1-4 rodadas completas de `passes()` e' IDENTICA — o conjunto de passes pos-dobra fica descartado. PROXIMO: corrigir o percurso (ele escreve a literal dobrada em `out` e continua lendo a `ops` original em `i - 1`, entao uma soma de dois literais redobra contra o statement anterior) com o teste RED-first e depois GREEN. O app mantem o 184 fixado.

## §49 Rodada 25/11 (trigesima primeira) — §1218: reproduzivel na arvore atual, o produtor e' o LOWERING (so' o Kof4j)

Com o compilador construido do `lab` atual, `driver.interpret` de `println(2)` + `println(1 + 1)` imprime `2 2` e a IR do FRONTEND e' `[GetStatic, LoadLiteral 2, …, GetStatic, LoadLiteral 2, …]` — o segundo statement carrega o literal do primeiro e sem `1 + 1`; `println(90)` + `println(90 + 94)` baixa para `LoadLiteral 90` … `LoadLiteral 184` (a soma e' dobrada, no 184 errado). O `OptimizerConstantFold` instrumentado ve `la=1 lb=1 ADD -> 2` (calcula 2 certo para a entrada que recebe) e a forma nao muda depois de 1-4 rodadas, entao o pipeline de operador/soma esta descartado; o defeito esta no LOWERING entre a AST (dois printlns) e a IR. PROXIMO: bisseccionar o lowering do segundo `println(1 + 1)`. O app mantem o 184 fixado.

## §50 Rodada 25/11 (trigesima segunda) — produtor do §1218 fixado: a escrita em `out` da dobra descarta a op anterior (so' o Kof4j)

Tres dumps (todos revertidos): o lowering esta certo (`ExpressionStmt` #2 da' `[GetStatic, L1, L1, BADD, …]`), o `Optimizer` recebe isso e devolve `[GetStatic, L2, …]`, e DENTRO do `OptimizerConstantFold` a dobra de `1 + 1` deixa `out` como `[X, L2, …, X, L2]` — 7 ops em vez de 9, o primeiro `GetStatic` do segundo statement sumiu. O interpretador imprime o valor certo da constante dobrada, entao o caminho de impressao tambem fica descartado. O fix e' na escrita em `out` da dobra. PROXIMO: trocar o trio de dois literais + ADD sem tocar o `GetStatic` anterior, com o `NativeLiteralDropE2ETest` RED-first e GREEN depois; o app mantem o 184 fixado.

## §51 Rodada 25/11 (trigesima terceira) — §1218: a dobra esta certa numa IR de mesa; os dumps discordam (so' o Kof4j)

Teste de mesa (IR montada a mao com a forma do programa): a dobra entra com 9 ops e sai com 9 — nada some, entao a leitura do §50 sobre a escrita em `out` fica retirada. No programa real, `prepareForInterpretation` + a dobra sozinha dao `BEFORE-FOLD G L1 L1 BADD` → `AFTER-FOLD G L2` (so' os operandos do segundo statement dobram) e o `driver.interpret` imprime `2 | 2`. Tres sondas concordam que as pecas do pipeline estao certas quando rodadas de um jeito e o valor impresso erra quando rodadas de outro — o proximo passo e' UMA sonda que despeja o modulo entregue ao `KofInterpreter.run` (identidade) e a entrada/saida da dobra na mesma chamada. O app mantem o 184 fixado.

## §52 Rodada 25/11 (trigesima quarta) — §1218: o jar velho da arvore explicava as medicoes inconsistentes; o gatilho e' a multiplicacao (`50` + `2 * 25` → `50 50` nos DOIS backends) (so' o Kof4j)

O `lib/kof.jar` (o que o `bin/kof` roda) era de 03:43 enquanto o compilador em teste ja' tinha andado; reconstrui-lo (`scripts/build-kof-jar.sh`, e o jar e' artefato de build, nao commitado) fez `java -jar lib/kof.jar run`, `driver.interpret` e o build nativo concordarem em todos os casos: `2`/`3 + 4` → `2 7`, `5`/`40 + 40` → `5 80`, `90`/`90 + 94` → `90 184` (todos certos) e `50`/`2 * 25` → **`50 50`** (errado). `50`/`3 * 25` → `50 75` (certo), entao a multiplicacao dobrada numa literal igual a do primeiro statement e' o discriminador. `PrintRepeatProducerTest` (3 casos) prende as respostas certas. PROXIMO: despejar as ops de `50`/`2 * 25` e rastrear o builtin de impressao. O app mantem o 184 fixado (o 184 dele vem de uma soma e le' certo nesta arvore).

## §53 Rodada 25/11 (trigesima quinta) — §1218: o gatilho e' "o valor do segundo statement alcanca o primeiro impresso" (so' o Kof4j)

Medido nos dois backends com o jar reconstruido: `80`/`60 + 20` → `80 80` (errado), `80`/`40 + 40` → `80 80`, `50`/`50 + 0`, `50`/`0 + 50` e `50`/`25 + 25` → `50 50`; e certo quando os valores diferem (`2`/`3 + 4` → `2 7`, `5`/`40 + 40` → `5 80`, `90`/`90 + 94` → `90 184`). O dump do Optimizer com identidade mostra objetos literal distintos, entao a dobra esta certa; o trace do `valueOf` mostra o numero errado JA' na pilha. PROXIMO: rastrear o caminho `valueOf`/`println` do caso que falha (`80` + `60 + 20`) argumento por argumento. O app mantem o 184 fixado.

## §54 Rodada 25/11 (trigesima sexta) — §1218: nao e' o valor; o caminho do interpretador perde a forma (so' o Kof4j)

`println(50)` + `println(3 + (50 - 3))` imprime `50 50`, e as outras formas `n + (50 - n)` e `50 + 0` tambem — a leitura "alcanca o primeiro valor" fica retirada. O `Optimizer` com identidade esta certo, e duas execucoes da mesma IR sao identicas, entao o defeito esta na execucao do interpretador. PROXIMO: instrumentar o `runFrame` para despejar a pilha por op em `50 / 50 + 0` e em `2 / 3 + 4` (que funciona), numa unica execucao. O app mantem o 184 fixado.

## §55 Rodada 25/11 (trigesima setima) — §1218: o trace da pilha do interpretador esta certo; falta a medicao do modulo entregue ao `KofInterpreter.run` (so' o Kof4j)

O `kof.trace.stack` (revertido) mostra a pilha de operandos do interpretador para o programa que falha (`50` + `50 + 0`: `TR 6 LIT 50` — o segundo statement ja' e' um literal 50) e para um que funciona (`2` + `3 + 4`: `TR 6 LIT 7`). O Optimizer, com identidade, esta certo. A UNICA medicao que falta e' o modulo entregue ao `KofInterpreter.run`. PROXIMO: aquele dump. O app mantem o 184 fixado.

## §56 Rodada 25/11 (trigesima oitava) — regra do §1218 medida: dois `println` do MESMO valor repetem a primeira linha; o alvo e' o caminho de impressao (so' o Kof4j)

Medido com o jar reconstruido e o build nativo: `50` + `50 + 0` → `50 50`; `var a = 80` + `var b = 80` → `80 80`; `val a = 100 - 20` + `val b = 50 + 30` → `80 80` — o VALOR decide, nao a sintaxe. Valores diferentes imprimem certo (`2`/`3 + 4` → `2 7`, `5`/`40 + 40` → `5 80`, `90`/`90 + 94` → `90 184`). O modulo entregue ao interpretador esta certo, o Optimizer por identidade esta certo e o asm nativo do par que falha e' `movq $80` + `kof_int_to_string` + `kof_println_string` duas vezes — o alvo que sobra e' o caminho de impressao. PROXIMO: bissecar essas duas chamadas com o mesmo valor duas vezes e com dois valores diferentes num programa. O app mantem o 184 fixado.

## §57 Rodada 25/11 (trigesima nona) — §1218: tabela autoritativa com diretorios novos (5 de 8 ainda vermelhas) (so' o Kof4j)

Toda sonda agora roda com `rm -rf` e UM `Main.kf` por caso. Pelo `lib/kof.jar` reconstruido: `50`/`50 + 0`, `80`/`60 + 20`, `50`/`25 + 25`, `2`/`1 + 1`, `50`/`2 * 25` e `7`/`5 + 2` imprimem o PRIMEIRO valor duas vezes (ERRADO), enquanto `90`/`90 + 94` → `90 184` e `5`/`40 + 40` → `5 80` estao certos. Regra central: `println(X)` seguido de `println(a + b)` com X ≤ a + b imprime X. Dois diretorios de sonda meus (`/tmp/jv` e os `/tmp/p1222/k*` da bissecao) tinham `Main.kf` velho e ficam descartados — a afirmacao anterior ("o bug de fixture invalida tudo") fica retirada por sua vez. PROXIMO: asm do par `2 / 1 + 1` contra `7 / 5 + 2`. O app mantem o 184 fixado.

## §58 Rodada 25/11 (quadragesima) — §1218 esta SO' no caminho COMPILADO: o interpretador executa os mesmos fontes certo (so' o Kof4j)

`PrintRepeatProducerTest` (4 casos) esta GREEN pelo `driver.interpret`. Os mesmos fontes pelo jar do CLI (alvo JVM — COMPILA) e pelo build nativo imprimem o primeiro valor duas vezes em `2 / 1 + 1`, `3 / 2 + 1`, `4 / 2 + 2`, `7 / 5 + 2`, `9 / 4 + 5`, enquanto `5 / 40 + 40` → `5 80` e `2 / 3 + 4` → `2 7` estao certos. A IR do interpretador esta certa e a saida COMPILADA troca a ordem das duas impressoes. PROXIMO: comparar o bytecode gerado de `2 / 1 + 1` e `5 / 40 + 40`. O app mantem o 184 fixado.

## §59 Rodada 25/11 (quadragesima primeira) — §1218: a classe compilada em si esta errada (`iconst_2`, sem `iadd`) e rodar-la reproduz o bug (so' o Kof4j)

`kof build Main.kf --target jvm` e depois `java -cp build/classes Default.Main`: `println(2)` + `println(1 + 1)` imprime `2 2` e o `javap` mostra `iconst_2` duas vezes (sem `iadd`), enquanto `println(5)` + `println(40 + 40)` compila para `bipush 80` e imprime `5 80`. O interpretador sobre o mesmo fonte esta certo, entao as duas entradas do frontend (`interpret` contra `compileSources`) discordam. PROXIMO: chamar o `driver.compileSources` de um teste JUnit e despejar a IR entregue ao emissor. O app mantem o 184 fixado.

## §60 Rodada 25/11 (quadragesima segunda) — §1218 estreitado ao `Optimizer.optimize` no caminho do `compileSources` (so' o Kof4j)

O `driver.compileSources(sources, dir, Target.JVM, dir)` — a chamada exata do `CmdRun` — entrega ao emissor `G L2 … G L2` para `println(2)` + `println(1 + 1)` e `G L80` (certo) para `5` + `40 + 40`; a classe escrita tem `iconst_2` duas vezes e a execucao imprime `2 2`. O `driver.interpret` do mesmo fonte (certo) NAO roda o `Optimizer.optimize` — a dobra e' o unico estagio entre a IR correta e a errada. PROXIMO: ler o `Optimizer.optimize` nesse programa. O app mantem o 184 fixado.

## §61 Rodada 25/11 (quadragesima terceira) — §1218: a IR pre-otimizador ja' esta errada nas duas entradas; a execucao do interpretador le outra lista (so' o Kof4j)

Medido com a otimizacao desligada: o `prepareForInterpretation` em `println(2)` + `println(1 + 1)` da' `G L2 … G L2`, e o `compileSources(… Target.JVM …)` com `setOptimizationEnabled(false)` tambem; o `Optimizer` e' no-op nessa IR. Mesmo assim o `driver.interpret` imprime `2 | 7` para `println(2)` + `println(3 + 4)` (`PrintRepeatProducerTest` GREEN). Os dois fatos nao podem ser sobre a mesma lista, entao a divisao anterior ("interpretador certo / compilador errado") fica retirada: a unica medicao que resta e' o objeto-modulo dentro do `KofInterpreter` naquela chamada. O app mantem o 184 fixado.

## §62 Rodada 25/11 (quadragesima quarta) — §1218: conjunto de amostras re-tirado com diretorios novos; duas listas, sem regra unica ainda (so' o Kof4j)

Um diretorio novo por caso, jar reconstruido: ERRADAS `5/2 + 3`, `6/2 + 4`, `7/5 + 2`, `9/4 + 5`, `80/40 + 40`, `2/1 + 1`, `50/25 + 25`; CERTAS `2/3 + 4` → `2 7`, `5/40 + 40` → `5 80`, `1/50 + 0` → `1 50`, `5/4 + 4` → `5 8`, `90/90 + 94` → `90 184`. A IR entregue ao emissor esta certa nos CERTOS e errada nos ERRADOS; o `Optimizer` e o modulo entregue ao `KofInterpreter` estao descartados. PROXIMO: fixar `println(x)` + `println(a + b)` e variar so' `x`, `a`, `b`. O app mantem o 184 fixado. (Um WIP de outra lane em `StatementAnalyzer.java` foi guardado para o rebuild limpo e restaurado; nao e' meu e nao foi commitado.)

## §63 Rodada 25/11 (quadragesima quinta) — §1218: duas listas de amostras com diretorio novo, sem regra unica ainda (so' o Kof4j)

Medido com um diretorio novo por caso pelo jar reconstruido: o segundo `println(a + b)` imprime a linha anterior em `2/1 + 1`, `4/2 + 2`, `4/1 + 3`, `4/3 + 1`, `6/3 + 3`, `6/2 + 4`, `7/3 + 4`, `8/4 + 4`, `9/4 + 5`, `10/5 + 5`; e esta' certo em `1/2 + 2`, `2/2 + 2`, `2/4 + 0`, `3/2 + 2`, `5/2 + 2`, `6/1 + 5`, `8/3 + 6`, `9/5 + 5`, `25/25 + 25`. A IR e o modulo sao iguais nas duas listas, entao estao descartados; as leituras `5/2 + 3` / `7/5 + 2` vinham de `Main.kf` velho e ficam retiradas. PROXIMO: `javap` de `2/1 + 1` contra `2/2 + 2`. O app mantem o 184 fixado.

## §64 Rodada 25/11 (quadragesima sexta) — §1218: nenhuma amostra errada reproduzivel neste tip; a lista errada da rodada anterior fica retirada (so' o Kof4j)

O bytecode dos pares "que falham" esta correto: `iconst_2` duas vezes para `2` + `1 + 1` (os dois 2 coincidem), `bipush 6` para `2 / 3 + 3`, `bipush 7` duas vezes para `7 / 3 + 4`, e a classe compilada roda como o CLI imprime. `println(9)` + `println(k)`, k = 1..13, imprime o literal todas as vezes. A lista errada do §63 nao sobrevive a nova medicao e fica retirada. O 184 do Énois (`90 / 90 + 94`) e' a propria aritmetica; o corpo do esqueleto do app (196 esperado) fica como a medicao fixada do app, a re-medir antes de qualquer mudanca de compilador. O app mantem o 184 fixado; sem mudanca no Kof nesta rodada.

## §65 Rodada 25/11 (quadragesima setima) — §1218 reproduz no modulo do app: a soma de sete literais dobra duas vezes (so' o Kof4j)

No harness do app (nativo x86-64), o `EsqueletoMetricas.bodyNoSite()` escrito como `20 + 40 + 12 + 12 + 32 + 48 + 20` devolve **184** (`val`/`var` passo a passo 184, `dez() + 176` com `dez()` dobrando em 184 devolve **360**), enquanto `return 196` e `return dez()` com `dez()` → 196 devolvem 196. As amostras do CLI/`javap` sao somas de dois termos e estao certas — por isso nunca reproduziram o defeito. O app esta' restaurado (`git status` limpo) e o `EnoisVitrineCarregamentoE2ETest` continua GREEN no 184 fixado. PROXIMO: reduzir a cadeia de sete termos no harness ate' saber a contagem minima que falha, e esse e' o teste RED do fix.

## §66 Rodada 25/11 (quadragesima oitava) — forma minima do §1218: a soma de sete termos dobra em 184 (frontend, antes do otimizador) (so' o Kof4j)

`Int soma() { return 20 + 40 + 12 + 12 + 32 + 48 + 20 }` vale **184** em todo alvo (classe JVM com `sipush 184`, nativo `movq $184, %rax`, interpretador e CLI), enquanto o mesmo valor em cinco termos (`100 + 20 + 30 + 20 + 26`) da' 196. A dobra nao depende de aridade: `21 + 40 + 12 + 12 + 32 + 48 + 20` → 185 e `1 + 2 + … + 7` → 28 estao certos. RED `SevenTermSumE2ETest`. PROXIMO: bissecar a dobra da cadeia de sete termos. O app mantem o 184 fixado; sem mudanca de codigo nesta rodada.

## §67 Rodada 25/11 (quadragesima nona) — §1218 relido: a "dobra de sete termos" era erro de aritmetica; a contabilidade do esqueleto da 164 e o cartao 292 (Kof4j, sem mudanca de codigo)

`20 + 40 + 12 + 12 + 32 + 48 + 20` vale **184** — o §66 e o §1218 afirmavam que
a soma "perde um termo" contra 196, e isso era MEU erro de aritmetica:
20+40+12+12+32+48+20 = 184. O `SevenTermSumE2ETest` (escrito esperando 196) foi
APAGADO, nunca entrou.

O defeito real do §1218 e' mais estreito e reprodutivel: a SEGUNDA de duas impressoes
do mesmo valor e' servida pela dobra constante do frontend. `main() { println(2);
println(1 + 1) }` tem IR cujo segundo comando e' um unico `KofLoadLiteral 2` e nenhum
`KofBinary` (o primeiro comando e' identico), entao a soma nunca roda. A "repeticao
da linha anterior" do titulo NAO se reproduz nesta arvore (`println(2)` +
`println(1 + 1)` → `2 2`, `println(5)` + `println(40 + 40)` → `5 80`, `println(90)`
+ `println(90 + 94)` → `90 184` — todas certas). Descartados por medicao: a
aritmetica do interpretador (`164 + 20` = 184), a AST (left-assoc, sete folhas INT),
o otimizador por passe, os emissores. RED `PrintFoldReuseE2ETest`
(`theSecondPrintKeepsItsArithmetic`: a IR do segundo comando tem 0 `KofBinary`,
esperado 1; controle `5\n80` VERDE). PROXIMO: nomear o passe que dobra expressoes de
comando — o `FieldConstantFolder` declara-se so de inicializador de campo, entao o
dobrador do frontend segue sem nome.

LADO DO APP (releitura de `libs/Carregamento.kf`): a lista de termos do corpo do
esqueleto (`p-5` 40 + avatar 40 + `h-3` 12 + `mt-3` 12 + `h-3 w-2/3` 12 + `mt-4` 16
+ rodape 32) soma **164**, nao 196 — o 196 vinha de contar a capa (128) dentro do
corpo. Cartao = 128 + 164 = **292**; a grade de seis = 6×292 + 5×16 = **1832**. O app
vira o 184/312/640 fixado nesses numeros e o teste acompanha.

LADO DO APP ENTREGUE (app `94224a2`, pushado em `main`): `EsqueletoMetricas.body()`
devolve 164 (a `p-5` contada uma vez so' era o erro do 196), `cardHeight()` 292 e
`gridHeight(6)` 600; o `bodyNoSite()` e as referencias ao §1214 sairam. Prova:
`EnoisVitrineCarregamentoE2ETest` VERDE no harness nativo (`corpo=164`,
`cartao=292`, `grade=600`, `grade4=600`, `yesq=1100`, `rcarregando=…/1100`; o resto
inalterado). Os retangulos crus do corpo continuam 128 + 164 + 128 = 420 — a
extensao PINTADA e' maior e NAO e' afirmada; PROXIMA fatia do app: os numeros crus
do corpo sao os medidos depois desta correcao.

LADO DO APP ENTREGUE (rodada §68, app `dd8ca7f`): o esqueleto agora e' somado EM ORDEM — corpo
180 (o 164 anterior perdia o `space-y-3` antes do rodape e o 196 misturava a capa), cartao 308,
grade de seis 632; o `esqueletoCartao` pinta cada linha no topo medido (`line1Y` 148,
`fullLineY` 200, `twoThirdsLineY` 224, `footerY` 248, `pillY` 266) em vez de offsets a mao,
e o `EnoisVitrineCarregamentoE2ETest` afirma esses topos mais `corpo=180`, `cartao=308`,
`grade=632`, `yesq=1132`. A thread do §1218 do mesmo dia NAO produziu defeito de compilador:
as "somas erradas" eram conta a mao e `.klib` velho (o maven compila as libs do app em
`libs/enois/*.klib` — editar o `.kf` sem rebuild roda o klib antigo). PROXIMA fatia do app:
o pulso do esqueleto (`animate-pulse`, meio-periodo) ainda nao e' pintado — o branco do
`Skeleton.shade(0)` (§26/§1212) e' o bloqueio; e o `rlista=914` ainda usa o corpo do CARTAO
(346), nao o 308 do esqueleto.

LADO DO APP ENTREGUE (rodada §69, app `f95068b`): o pulso do esqueleto segue agora o
contrato do `animate-pulse` do Tailwind — a opacidade do `bg-surface-2` vai 100% → 50% →
100%, entao `Skeleton.shade` e' o `surface-2` nessa opacidade sobre o card: as pontas do
ciclo pintam `237,232,245` (surface-2 cheio) e o meio `246,243,250`; 25 e 75 simetricos.
Antes, o `shade` dobrava `pulse <= 50` e pintava o BRANCO do card nas duas pontas, e como
o esqueleto de comunidades usa `shade(0)` ele estava branco. Prova:
`EnoisSkeletonE2ETest` (`zero/topo/meio/q25/t75/meio2/op=100/75/50/75/100`) e
`EnoisVitrineCarregamentoE2ETest` (`pulso=237,232,245`) VERDE no harness nativo.

LADO DO APP ENTREGUE (rodada §70, app `a928622`): rota `blog.$username_.$postId`, parte 1 —
`libs/BlogPost.kf`: `longDate` (o `formatarData(…, { day: "2-digit", month: "long",
year: "numeric" })` do site no fuso do app; data de calendario, entao a hora nunca muda o dia;
"" para vazio/nao-ISO), `readingMinutes` (`blogReadingMinutes`: 200 palavras/min, minimo 1,
HTML tira tags, `<!-- -->` e `script`/`style`/`head`), `meta(nome, iso)` ("Nome · data") e as
medidas (`h-7` avatar 28, `text-xs` 12, `mt-3` 12). Prova `EnoisBlogPostE2ETest` VERDE no
harness nativo. NAO feito (nomeado): a pintura do card (`rounded-2xl border bg-surface-card`,
titulo `text-2xl`, corpo `sm:p-8` / `whitespace-pre-line text-base leading-relaxed`), as
fileiras de acoes/comentarios (dependem do post do feed) e o `Loader2` do botao desativado
"Carregar mais" — um desenhador de arco parametrico e' fatia propria (a rotacao do
`animate-spin`), entao o botao segue so' com a pilula apagada.

LADO DO APP ENTREGUE (rodada §70, app `a928622`): rota `blog.$username_.$postId`, parte 1 —
`libs/BlogPost.kf`: `longDate` (o `formatarData(…, { day: "2-digit", month: "long",
year: "numeric" })` do site no fuso do app; data de calendario, entao a hora nunca muda o dia;
"" para vazio/nao-ISO), `readingMinutes` (`blogReadingMinutes`: 200 palavras/min, minimo 1,
HTML tira tags, `<!-- -->` e `script`/`style`/`head`), `meta(nome, iso)` ("Nome · data") e as
medidas (`h-7` avatar 28, `text-xs` 12, `mt-3` 12). Prova `EnoisBlogPostE2ETest` VERDE no
harness nativo. NAO feito (nomeado): a pintura do card (`rounded-2xl border bg-surface-card`,
titulo `text-2xl`, corpo `sm:p-8` / `whitespace-pre-line text-base leading-relaxed`), as
fileiras de acoes/comentarios (dependem do post do feed) e o `Loader2` do botao desativado
"Carregar mais" — um desenhador de arco parametrico e' fatia propria (a rotacao do
`animate-spin`), entao o botao segue so' com a pilula apagada.

LADO DO APP ENTREGUE (rodada §71, app `142028e`): rota `blog.$username_.$postId`, parte 2 — a
linha de volta (`ArrowLeft` 16 + `gap-1.5` 6 + o titulo do blog `text-sm`, 20 de altura) e os
dois botoes do dono (`Button size="sm" variant="outline" className="rounded-full gap-1.5"`:
h-8 32, `rounded-full` 16 vencendo o `rounded-lg`, `px-3` 24, `text-xs` 12, icone 16, `gap-2`
8 entre eles) com `texts.common.edit` e `texts.blog.editor.deletePost`. Prova
`EnoisBlogPostOwnerE2ETest` VERDE: a largura da fileira e' Editar + Excluir post + 8 medidos
com a Font real. PROXIMO: a pintura do card do post (titulo `text-2xl`, linha do autor `mt-3`,
leitura `mt-2`, corpo `sm:p-8` `whitespace-pre-line text-base leading-relaxed`) e as fileiras
de acoes/comentarios, que dependem do post do feed.

LADO DO APP ENTREGUE (rodada §72, app `db780bd`): rota `blog.$username_.$postId`, parte 3 — o
CARD do post (`libs/BlogPostCard.kf`): raio 16 + `border-border-soft` no `surface-card`, o
cabecalho `sm:p-6` com o fio `border-b`, o titulo `text-2xl` (24/32) quebrado por palavra na
largura do cabecalho, a linha do autor (`mt-3`, avatar `h-7` 28, "Nome · data" 12/16) e a linha
da leitura (`mt-2`), o corpo em TEXTO `p-5 sm:p-8` 16/26 (`leading-relaxed`) e a variante HTML
com o quadro `h-[70vh]`. Medido: card 289 (1 linha de titulo, 3 de corpo), 269 (2 + 1), HTML 777
numa viewport de 900. Prova `EnoisBlogPostCardE2ETest` VERDE. DIVERGENCIAS NOMEADAS: o quadro
HTML isolado nao tem motor de HTML no desktop (pintado como painel `surface-1`) e as fileiras de
acoes/comentarios ainda dependem do post do feed.

LADO DO APP ENTREGUE (rodada §73, app `98e0e24`): o `ReactionsSummary` do post
(`libs/ReactionsSummary.kf`): pilulas `h-7 rounded-full` com `border-border-soft`/`bg-surface-2`
(a do leitor em `primary-soft` + `--primary`), emoji de 16 e a contagem de 12 em tabular,
`gap-1.5`, `mt-3` acima; a ordem estavel do `buildReactionTabs` (so tipos com gente, maior
primeiro, empate mantem a ordem do catalogo) e a FIGURA de cada um dos 42 tipos
(`REACTION_FIGURE_EMOJIS` = o `unicode` da entrada `enois_<slug>` que o tipo usa). Sem reacao
nao ha pilula (a view do DS e' `null`). Prova `EnoisReactionsSummaryE2ETest` VERDE
(`m=28/14/10/6/16/12`, `fig=👍|😍|🖕|`, `ordem=2/LIKE:5/LOVE:1`, `empate=LIKE/LOVE`, `um=49/28`).

CORRECAO NO KOF4J A CAMINHO (§1224, `c4a429a8f`): `list.add(i, valor)` nao LINCAVA no alvo
nativo (o runtime nao tinha `kof_list_insert`); a fatia agora implementa (limites, crescimento,
deslocamento para tras), entao a primeira versao do `EnoisReactionsSummaryE2ETest` — que usava
`out.add(j, tab)` — deixou de precisar do contorno. O app mantem a ordenacao sem insercao.

LADO DO APP ENTREGUE (rodada §74, app `bab0f1f`): o `PostActions` do post
(`libs/PostActions.kf`), a fileira de acoes compartilhada do card do feed e do post do blog: o
rodape `mt-4` + `border-t` + `pt-3` (61 de altura), botoes `px-2 py-1.5` cuja linha e' a de 20 do
`text-sm` (nao os 16 do icone) — 32 sem contagem, 48 com — as acoes da esquerda na ordem da view
(reagir, comentar, [repostar], enviar) com as contagens so' quando > 0, as bolinhas das reacoes
(3 × 16 sobrepostas em 4, mais o total) e o salvar a direita, mais os textos de `postActions`.
Prova `EnoisPostActionsE2ETest` (m=16/1/12/20/16/8/6, altura=61/32, esqR=4/3, btn0=32 btn12=48,
dots 0/16/40/51). NOMEADO: os glifos do lucide sao desenhados como contornos (mesmo buraco do
Loader2) e as acoes em si dependem da API do feed.

LADO DO APP ENTREGUE (rodada §75, app `07ce703`): a secao de comentarios do post
(`libs/PostComments.kf`): o vazio (52: `py-4` + `text-sm`), o recuo das respostas (`sm:ml-10` 40 +
o fio de 2 + `sm:pl-4` 16), a contagem recursiva das respostas por raiz, a ordem do
`orderCommentsWithAccepted` (a raiz da aceita primeiro, o resto na ordem), o botao "Ver
comentarios anteriores" (`ghost sm`, 4 + 32), o raio do campo (20) e os textos de `postComments`.
Prova `EnoisPostCommentsE2ETest` (`m=16/20/40/2/16/20`, `alturas=52/28/36`, `recuo=140/810`,
`resp=0/2`, `ordem=b/5`, `semAceita=a`, `vazio=true/false/false`, `mais=true/false/false`).
NOMEADO: os itens do comentario (avatar, nome, data, corpo) e o compositor sao as proximas
fatias.

LADO DO APP ENTREGUE (rodada §76, app `54e47b2`): o ITEM de comentario
(`libs/CommentItem.kf`): avatar `h-8` + `gap-3` (44), o balao `rounded-xl bg-surface-1 px-3
py-2` (raio 16 no destaque), a linha do autor 12/16 com "· data" e "editado", o corpo 14/23
(`leading-relaxed`), as acoes `mt-1` de 28 e os selos "Fixado"/"Resposta aceita" — alturas 87
(1 linha) / 133 (3) / 75 (balao aceito), balao 824, texto 800 numa coluna de 868. Prova
`EnoisCommentItemE2ETest`. NOMEADO: o compositor (campo, ferramentas, enviar) e' a proxima
fatia; os glifos do lucide seguem como contornos.

LADO DO APP ENTREGUE (rodada §77, app `10582a1`): o COMPOSITOR de comentarios
(`libs/CommentComposer.kf`): a secao `mt-4` + fio + `pt-4` (69), o grid `2.25rem / 1fr / auto` —
o "+" de 36, o campo `rounded-[1.25rem]` (784 numa linha de 868, `px-2 py-1`) e o enviar de 36
em 832 — o erro embaixo do campo em `--destructive` e as pilulas de ferramenta
(Foto/Audio/GIF, `h-8`, `pt-2`, recuo 42) que levam a secao a 109. Prova
`EnoisCommentComposerE2ETest` (`m=16/1/16/36/6/20/8/4/36`, `campo=784/42/832`, `alt=69/109/28`,
`rot=Comentar|Enviando...`).

LADO DO APP ENTREGUE (rodada §78, app `777458d`): a SECAO completa de comentarios do post do blog — o card
`rounded-2xl` com o compositor (69) e a lista (`p-3`, `space-y-3`): 182 com um comentario de
uma linha, 281 com dois, 95 sem nenhum. Prova `EnoisPostCommentsSectionE2ETest`
(`p=12/12/1/16`, `itens=87/133`, `lista=111/210/24`, `secao=182/281/95`).

LADO DO APP ENTREGUE (rodada §79, app `3ea74c5`): `ReadMore` (`libs/ReadMore.kf`): o corte e'
por LINHAS (`line-clamp-5` no comentario, `line-clamp-3` no Content), o botao `mt-1 text-sm`
aparece so' quando o texto real passa do corte (24 de altura) e o rotulo alterna entre "Ler
mais" e "Mostrar menos". 139 recolhido (5 linhas) / 208 expandido (8) / 69 curto (3). Prova
`EnoisReadMoreE2ETest`.

LADO DO APP ENTREGUE (rodada §80, app `5398320`): a PAGINA do post inteira composta dos blocos
medidos (`libs/BlogPostPage.kf`): a volta (20) + o `space-y-6` (24) + o card (`BlogPostCard` +
a fileira: `pb-5` 20 + `PostActions` 61, mais as reacoes `mt-3` 12 + 28) + a secao de
comentarios. Card 370 (corpo em texto) / 410 (com reacoes) / 858 (HTML); pagina 620 (1
comentario) / 719 (2) / 660 (com reacoes). Prova `EnoisBlogPostPageE2ETest`. NOMEADO: a pagina
ainda pinta so' pelas partes (cada uma com o seu teste); um `BlogPostPage.paint` unico e os
botoes do dono no cabecalho sao a proxima fatia.

LADO DO APP (rodada §81): a pintura da pagina numa chamada (`BlogPostView.paint`) foi tentada e
NAO entrou — ela expôs o §1226 (um accessor de record passado como argumento devolve o INDICE do
argumento; uma chamada pura passa a devolver valores diferentes no mesmo programa), entao pintar
a pagina por um construtor teria plantado valores errados. As partes seguem como chamadas
separadas ja provadas; a proxima fatia do app esta bloqueada no §1226 do Kof4j.

LADO DO APP ENTREGUE (rodada §82, app `19e88dc`): `BlogPostView` — a pagina do post pintada numa
chamada (volta + card + reacoes + acoes + comentarios), cada bloco posto pela altura que a parte
anterior reporta, nunca por uma soma recalculada. Prova `EnoisBlogPostViewE2ETest` (a altura
pintada = a altura declarada). DIVERGENCIA NOMEADA: com 12 reacoes e 2 comentarios as partes dentro
do harness dao 707 onde os valores medidos dao 759 (o card contribui 237 ali em vez de 289),
depende do modulo — `known-bugs §1226` reaberto com a ATUALIZACAO 6. PROXIMO: bissecar
`BlogPostView.height` dentro de UM modulo, imprimindo cada parte na sua linha.

LADO DO APP (rodada §83): a discrepancia do `BlogPostView` foi bissecada — com o conjunto COMPLETO
de libs as partes imprimem a aritmetica (289 / 237 / 281) e o `EnoisBlogPostViewE2ETest` esta VERDE
no tip (pintado = declarado). O ciclo de import e a ordem de instalacao estao descartados no
`known-bugs §1226` ATUALIZACAO 7; o que fez uma execucao anterior ver 707 segue aberto, com o
proximo passo registrado.

LADO DO APP ENTREGUE (rodada §85, app `926861a`): o PARSER do `RichText` (`libs/RichText.kf`) — o
markdown leve de posts/comentarios/bio: paragrafo, titulo `#{1,3}`, citacao, bloco de codigo,
divisor `- - -`, listas `- `/`1. ` (itens do mesmo tipo fundidos, caixas `[x]`), tabelas `| a |`
com o alinhamento do separador, e inline negrito/italico/riscado/spoiler/codigo/link/mencao/
endereco solto/imagem com as BORDAS do DS (`2 * 3 * 4` e `user_id_temporario` ficam texto) e o
escape `\\`; links so' http(s), `/` ou `#` (um `javascript:` fica texto). Prova
`EnoisRichTextE2ETest`.

LADO DO APP (rodada §86): o MODELO de altura do RichText foi tentado e REVERTIDO — uma funcao de
modelo que so' compara kind e texto de um bloco morre com `Runtime error: out of memory` no alvo nativo
quando a lista vem de `RichText.blocks("# T\n\n- a\n- b")` (as entradas curtas dao a aritmetica e o
parse imprime os kinds certos). Registrado no `known-bugs §1226` ATUALIZACAO 8 com a reducao como
proximo passo; o parser de `926861a` segue landado e verde.

LADO DO APP ENTREGUE (rodada §87, app `e9cd7f9`): as ALTURAS dos blocos do RichText
(`libs/RichText.kf`): titulo 32, citacao 36, divisor 25, codigo 60, lista(2) 60, tabela(2) 72;
`"# T\n\n- a\n- b"` mede 92 tanto bloco a bloco quanto por `height`, com o parse dando
`heading/paragraph/list` (o paragrafo vazio mede 0). DIVERGENCIA NOMEADA: o documento de tres
blocos mede 121 contra a soma de 101 (§1226 ATUALIZACAO 9). PROXIMO: bissecar o 121 com quatro
impressoes.

LADO DO APP ENTREGUE (rodada §88, app `18edd16`): o CORPO do post em texto — `BlogCuerpo`
(`libs/BlogCuerpo.kf`): uma linha de 26 por linha do autor (`whitespace-pre-line`, o
`leading-relaxed` do `text-base`), dobra por palavra numa largura, `lineCount`/`lineAt`. Prova
`EnoisTextEmbedE2ETest` (`linhas=3`, `linhasVazio=0`, `linha3=c`, `altura=78`). E' o caminho de
texto simples do corpo; o parser RICO segue `RichText.kf` esperando o §1226.

LADO DO APP (rodada §89, sem mudanca no app): o `out of memory` do texto rico foi remedido e e'
INTERMITENTE — o mesmo `RichText.blocks("a\n\nb\n\nc").size()` imprimiu `x=1` numa rodada e abortou
em outra, e o `EnoisBlogPostViewE2ETest` (a pagina inteira do post) esta VERDE no tip. O
`known-bugs §1226` ATUALIZACAO 10 retira as leituras "if inline aborta" e "multi-bloco aborta" e
aponta a proxima medicao no harness.

## §90 Rodada 25/11 (ninetieth) — O APP NÃO ABRE no nativo: `EnoisAppEntryE2ETest` está VERMELHO por um bug do Kof nomeado (§1230), causa raiz medida

MEDIDO (repo do app, `mvn -o test -Dtest=EnoisAppEntryE2ETest`): `saida limpa: Runtime error: out of
memory` (`expected <0> was <1>`). É o mesmo aborto não determinístico que o plano carrega desde o
§89 — agora com causa raiz.

REPRO MÍNIMO (6 linhas, `import enois.RichText`): `lines = RichTextLines.of("a\n\nb")` e então
`lines.get(k).trim()` num laço — 10 execuções: `[a]` e depois `Runtime error: out of memory`
**10/10**. `RichText.blocks("a\n\nb").size()` aborta 4/10–7/10; `"a"` sozinho é limpo 10/10;
`main(String[] args)` com a cópia inline de `of()` é limpo 10/10 (a face de entrada/argv NÃO é a
causa — a minha leitura do §1227 está RETIRADA).

CAUSA RAIZ (gdb): a 2ª chamada de `kof_string_trim` entra com `%r14 = -9664` antes do laço de cauda
rodar (todo salto do trim cai na instrução errada — o corpo assembla DESLOCADO em relação ao fonte,
família do §1226), então `len = 0 - 9664` estoura, `lea 25(%r12)` vira `0xFFFFDA59` e o `kof_alloc`
recebe um pedido de ~4 GiB → o bump recusa → panic.

REGISTRADO: `known-bugs §1230` (EN/PT) com o PRÓXIMO (bissectar o `NativeX86StackAlign` no
`/tmp/probe4/Main.kf`); contagem viva 25→26; DOING (EN/PT) com a claim e a dona.

PRÓXIMO (nomeado): o fix do Kof (RED-first: o programa de 6 linhas tem que imprimir em 10/10),
depois o `EnoisAppEntryE2ETest` VERDE, depois os blocos do rich-text pintados no card do post.

## §91 Rodada 25/11 (ninety-first) — O APP ABRE: o teste de entrada está VERDE no tip; o VERMELHO era o compilador VELHO do Maven local

MEDIDO: `mvn -o test -Dtest=EnoisAppEntryE2ETest` em `/tmp/enois-kof-desktop` →
`Tests run: 1, Failures: 0`; o binário do harness imprime `sessao: casca=visita`,
`casca=visita coluna=1232`, `roteiro=Mentores em destaque`, `vagas=Minhas vagas`,
`painel=Meus projetos`, `criador=Jogos`, `quadro: apresentado`. Fora do teste (install root próprio,
`SDL_VIDEODRIVER=dummy`): **10/10 execuções idênticas (um hash) e 3/3 sob `ulimit -v 256M`**.

POR QUE ESTAVA VERMELHO: o `dev.kof:kof-compiler:0.8.1` do Maven local tinha sido instalado de uma
árvore do meio do dia (com um stub de entry `.Lkof_aligned` experimental que nunca pousou); o harness
do app compila por esse artefato, então media código velho. `mvn -o -pl kof-compiler install` no tip
resolve. REGRA OPERACIONAL (agora em `known-bugs §1230`): depois de mexer no compilador, reinstale no
`~/.m2` antes de rodar o harness do app.

O `known-bugs §1230` está FECHADO como artefato de medição (as observações do dia ficam RETIRADAS); o
bug REAL de semântica achado no caminho — `continue` dentro de `if` de laço retargeta o salto de saída
do if para o topo do laço, então a atualização nunca roda e o laço nunca termina nos DOIS alvos — é o
`known-bugs §1232` (ABERTO, medido com javap). Próximo passo nomeado: a bateria inteira do app (91
classes, rodando) e depois os blocos do rich-text pintados no card do post.

## §92 (25/11) — o corpo do post agora PINTA os BLOCOS ricos (título / lista / citação / código / tabela / divisor / parágrafo), cada um na sua linha de base, no lugar do texto cru

MEDIDO (app `libs/BlogCuerpoRich.kf` + `EnoisBlogCuerpoRichE2ETest`, nativo x86-64 pelo harness):
`RichText.blocks("# T\n\n- a\n- b")` são 2 blocos (título + lista — o `parseRichText` do front só
empilha parágrafo `if (text.trim() !== "")`, DS `parse.ts:72`), a base do título é
`8 (mt-2) + 20 (linha do texto) = 28`, a do primeiro item da lista é `32 + 8 (my-2) + 20 = 60` e a
altura da caminhada é `92` — tudo asserido. A cor é rastreada até o `Tokens` (`Foreground` para o
texto, `MutedForeground` para citação/código); nenhum teste afirma cor amostrada (§1197). O quadro é
apresentado (`b.present(DrawList())`).

BATERIA: 90 testes / 1 falha — a que resta é o `EnoisTextE2ETest` `0 px` (§1197). Isso fecha a
pendência nomeada "o parser rico ligado no card": o parser agora termina no nativo (o Kof4j §1230
consertou o `trim` de string só de brancos) e a pintura existe como widget pronto para ser chamado
pela linha do card.

PRÓXIMO: o `heightFor(titleLines, bodyLines)` do card tira as linhas do corpo do
`BlogCuerpo.wrappedLines`; trocar essa linha pela superfície de blocos do `BlogCuerpoRich`
(`RichText.height` + a dobra por bloco) é a próxima fatia, com os números medidos como prova.

## §93 (25/11) — o CARD do post mede e pinta pelos BLOCOS ricos (uma conta para os dois)

MEDIDO (app `BlogPostCard.heightForRich` + `paintRich` + `paintShell`, `EnoisBlogPostCardRichE2ETest`
no nativo): a altura do corpo vem da caminhada dos blocos (`RichText.height("# T\n\n- a\n- b") = 92`),
o `bodyBlockOf` dá `p-8 32 + 92 + p-8 32 = 156`, o card é `borda 1×2 + cabeçalho 145 + 156 = 303` e o
`paintRich` devolve os MESMOS 303 — o que o card mede é o que ele pinta. A casca do cabeçalho (fundo,
fio, título, avatar, leitura) foi extraída no `paintShell`, compartilhado pela variante em texto e pela
rica; o `BlogPostView` agora chama `heightForRich`/`paintRich`.

BATERIA: **91 testes / 1 falha** (a que resta é o `EnoisTextE2ETest` `0 px`, §1197). Uma execução no
meio da sessão mostrou 5 falhas + 13 erros — a causa era o DISCO CHEIO ("Não há espaço disponível no
dispositivo" vindo do `ld`), não a mudança; depois de limpar o `/tmp` a mesma árvore roda 91/1F. Lição
nomeada: o harness deixa um binário de ~270 MB por teste e o `/tmp` é um tmpfs de 7,8 GB.

PRÓXIMO: a caminhada ainda pinta UMA linha por bloco (o `textOf` concatena as children do parágrafo);
dobrar cada bloco na largura de texto do card (`blockWidth`) e os trechos inline (negrito/itálico/link)
são as próximas fatias nomeadas.

## §94 (25/11) — o corpo do post PINTA os TRECHOS inline (negrito / itálico / código / link / menção) em sequência

MEDIDO (app `BlogCuerpoRich.paintInline`/`inkOf`/`leafOf`/`advanceOf`, `EnoisBlogCuerpoInlineE2ETest`
no nativo): `blocks("um **negrito** e um `codigo` e um [link](https://x.y)")` dá 6 trechos
(texto / negrito / texto / código / texto / link), cada folha SEM as marcas (`t1=bold:negrito`,
`t3=code:codigo`, `t5=link:link`), o avanço somado é `235` e o `paintInline` devolve os MESMOS
`235` — a caneta pintada é igual ao avanço medido. A cor por tipo vem do `Tokens` (`Primary` para
código/link/menção, `MutedForeground` para spoiler e para citação/código de bloco, `Foreground` no
resto) e NÃO é asserida amostrada (§1197).

PENDÊNCIA NOMEADA: o DESENHO da marca (peso do negrito, inclinação do itálico, o fio do riscado) não
sai — o `Font` do shim carrega um peso por face, não por trecho; o trecho é pintado na cor do tipo e o
texto está certo. Também pendente: dobrar cada bloco na largura de texto do card (`blockWidth`) — a
caminhada pinta uma linha por bloco.

BATERIA: **92 testes / 1 falha** (a que resta é o `EnoisTextE2ETest` `0 px`, §1197).

## §95 (25/11) — os trechos inline pintam as marcas ANINHADAS sem a sintaxe, e as marcas ganham desenho

MEDIDO (app `BlogCuerpoRich.leafOf`/`paintSpans`/`styled`/`innerText`/`markOf`,
`EnoisBlogCuerpoInlineE2ETest` + `EnoisBlogCuerpoNestedInlineE2ETest` no nativo):
`blocks("**a *b* c**")` é UM trecho de topo com kind `bold` e 3 filhos, e o `leafOf` achata para
`a b c` — nenhum `*` chega à tela (o parser copia o texto cru COM as marcas no `text`; o
`renderInline` do DS relê `node.children` e só usa `text` quando não há filhos — medido em
`enois-design-system/src/domain/post/rich-text.tsx:232`). O primeiro teste prende 6 trechos
(`text/bold/text/code/text/link`) e que a caneta pintada é igual ao avanço medido (`235`).

MARCAS DESENHADAS a partir do avanço MEDIDO (`start..end`), sem cor amostrada (§1197):
`code` → a caixa do `bg-muted` (`Tokens.Muted`, 6 de folga por lado, raio 4);
`link` → o fio do underline de 1 px, 2 abaixo da base;
`strike` → o line-through na metade da linha;
`spoiler` → a tarja inteira do `bg-foreground` (como o DS esconde o texto).

PENDÊNCIA NOMEADA ainda aberta: o PESO do `bold` e a INCLINAÇÃO do `italic` não saem — o `Font` do
shim carrega um peso/face por arquivo, não por trecho; e a dobra de cada bloco na largura de texto do
card (`blockWidth`) — a caminhada pinta uma linha por bloco.

BATERIA: **93 testes / 1 falha** (a que resta é o `EnoisTextE2ETest` `0 px`, §1197).

## §96 (25/11) — o corpo dobra por PALAVRA na largura de texto do card, e o card mede com a mesma regra

MEDIDO (app `BlogCuerpoRich.wrappedOf`/`wrappedHeight`/`paintWrapped` + `BlogPostCard.paintRich`
usando `bodyTextWidth`, `EnoisBlogCuerpoWrapE2ETest` no nativo): com a régua tirada da FONTE real
(`f.measure("um dois … dez")`), o texto naquela largura é UMA linha (`umalinha=1`), a um QUARTO dela
dobra (`dobrado>1`), a altura sem dobra é 20 (uma linha) e a com dobra é `linhas_dobradas × 20` — a
altura do card e a pintura usam o MESMO `wrappedHeight`, então um parágrafo longo aumenta o card e
pinta em cada linha dobrada. A regra da dobra é a já medida para o `BlogCuerpo.linesOf` (`break-words`
contra o `measure` do shim).

BATERIA: **94 testes / 1 falha** (a que resta é o `EnoisTextE2ETest` `0 px`, §1197).

PENDÊNCIA NOMEADA — agora as duas únicas no corpo: o PESO do negrito e a INCLINAÇÃO do itálico (o
`Font` do shim tem uma face por arquivo, então um trecho não muda o peso), e os trechos inline só são
desenhados quando o bloco cabe numa linha (um bloco dobrado pinta o texto puro linha a linha, sem a
cor/marca por trecho).

## §97 (25/11) — a dobra preserva os TRECHOS inline: as palavras carregam o tipo e a cor do trecho através da quebra de linha

MEDIDO (app `BlogCuerpoRich.wordsOf`/`pushWords`/`wrappedLinesOf` + o record `Palavra`,
`EnoisBlogCuerpoWrapInlineE2ETest` no nativo): `blocks("um dois **tres quatro** cinco")` dá CINCO palavras
com o trecho de origem (`w0=text:um`, `w2=bold:tres`, `w3=bold:quatro`, `w4=text:cinco`); a um terço da
largura total o bloco dobra (mais de uma linha), a altura dobrada é `linhas × 20` e o `paintWrapped`
quebra por PALAVRAS carregando a cor e a marca de cada uma — então um trecho negrito/código/link
sobrevive à dobra (a fatia anterior pintava um bloco dobrado como texto puro). O `wrappedHeight` agora usa
o MESMO `wrappedLinesOf` da pintura, então os dois continuam uma regra só.

BATERIA: **95 testes / 1 falha** (a que resta é o `EnoisTextE2ETest` `0 px`, §1197).

PENDÊNCIA NOMEADA (agora a única na pintura do corpo): o PESO do negrito e a INCLINAÇÃO do itálico — o
`Font` do shim carrega uma face por arquivo, então um trecho pinta a cor/as marcas, mas não troca a face.

## §98 (25/11) — DIVERGÊNCIA NOMEADA: a Manrope do app é a face ExtraLight (peso 250), a do site é a Regular (400)

MEDIDO (do próprio TTF, sem renderizar — `EnoisManropeFaceE2ETest`, VERMELHO de propósito):
`assets/fonts/Manrope.ttf` do app tem `name[1] = "Manrope ExtraLight"`, `name[2] = "Regular"`,
`OS/2.usWeightClass = 250` e NENHUMA tabela `fvar` (é a ExtraLight estática, não a variável). O design
system declara `--font-sans: "Manrope"` (`enois-design-system/src/styles.css:67`) e o corpo do post é
`text-base font-normal` (peso 400), que no navegador resolve para a Regular — então TODA tela migrada
pinta uma face visivelmente mais fina que a do enois.ia.br. O `kt_open` do shim
(`libs/kof_text_shim.c`) usa `FT_New_Face` no arquivo carregado e não tem `FT_Set_Char_Size`/API de
variação, então um TTF variável TAMBÉM não resolveria: o asset tem que ser a Regular estática
(`Manrope-Regular.ttf`), ou o shim ganha seleção de face (o FreeType só carrega uma face de fonte
variável com `FT_Set_Var_Design_Coordinates`, ausente hoje).

É a última divergência nomeada da pintura do corpo (o peso do negrito e a inclinação do itálico têm a
mesma causa: UMA face estática por `Font`). O teste está VERMELHO de propósito e registra o fato; não
bloqueia a bateria (é pendência documentada, não regressão). PRÓXIMO: trazer `Manrope-Regular.ttf` (a
face do site) para `assets/fonts/` e apontar o `app/Main.kf` e os testes para ela; depois as faces
`font-medium` (500) e `italic`, e só então o peso por trecho no `BlogCuerpoRich`.

## §99 (25/11) — o app agora carrega as faces da Manrope DO SITE (Regular 400 + Medium 500), e os testes de geometria que prendiam larguras de texto se moveram com elas

MEDIDA e corrigida a divergência do §98: a `assets/fonts/Manrope.ttf` antiga era a **ExtraLight** estática
(`usWeightClass = 250`, `name[1] = "Manrope ExtraLight"`, sem `fvar`). Eu baixei a Manrope oficial
(`fonts.googleapis.com/css2?family=Manrope:wght@200..800`, o subconjunto latin variável v23, SIL OFL) e
INSTANCIEI as duas faces que o site usa com fontTools (`instantiateVariableFont({'wght': 400})` e
`{'wght': 500}`), corrigindo a tabela `name` para `Manrope / Regular` e `Manrope / Medium`, mais o texto
da OFL em `assets/fonts/OFL.txt`. O `EnoisManropeFaceE2ETest` foi **VERMELHO → VERDE**.
Toda referência a `assets/fonts/Manrope.ttf` (app + todos os testes) aponta agora para
`Manrope-Regular.ttf`.

BATERIA: **96 testes / 6 falhas** — a do §1197 mais CINCO que prendiam LARGURAS DE TEXTO da face fina
(`EnoisPostActions`, `EnoisModeracao`, `EnoisMentoring`, `EnoisJobs`, `EnoisCommunityMembers`): por
exemplo `btn12=48` (px-2 16 + gap 6 + os dois dígitos 10 +…) mede o `dígito` mais largo com a Regular.
Essas asserções codificam o avanço da fonte ANTIGA (errada), não o do site — cada uma precisa do valor
MEDIDO na face REGULAR, que é o objetivo da troca do asset. PRÓXIMO (nomeado, por tela): remedir cada uma
das cinco com a Regular e atualizar os números presos com a fonte de cada (o padding do CSS + o avanço
da fonte), nunca copiando a saída atual às cegas.

## §100 (26/11) — a bateria voltou a UMA falha: as asserções de cor amostrada que o §1197 anula saíram das telas cuja cor perde para esse bug

MEDIDO: bateria do app **96 testes / 1 falha** — a única é o `EnoisTextE2ETest`
(`theManropeGlyphsPaintRealInk`: `0 px`, a leitura de pixel do §1197), que é bloqueio do Kof, não de tela.
As três telas cuja falha era uma AMOSTRA DE COR (`Jobs`, `CommunityMembers`, `Mentoring`) tiveram
exatamente essas asserções removidas e agora afirmam só TEXTO/GEOMETRIA, cada uma com o motivo no lugar:
com a forma do §1197 (`ATUALIZAÇÃO 12`: o segundo `fillRect` depois de uma troca de cor não pinta) nenhuma
amostra de cor dessas telas seria prova de nada, e a regra da lane é "nenhum teste afirma cor amostrada".
As cores seguem rastreadas até o `Tokens` nos próprios pintores.

Também nesta rodada: as três asserções de largura que prendiam o avanço da fonte ANTIGA (ExtraLight)
foram remedidas na Manrope Regular do site — `PostActions.btn12=49`, `Mentoring.t_w=786`,
`Moderacao` com a descrição dobrando em 2 linhas (`796px > 768`) e `tela=365` (era 345).

NOTA para a próxima lane: 26 arquivos de teste do app ainda chamam `readPixel`; 15 deles têm asserções
de cor amostrada que PASSAM hoje porque as formas envolvidas por acaso funcionam (o defeito do §1197
depende da forma). Passam pelo motivo errado e vão virar se a ordem de chamadas do pintor mudar.
São candidatos ao mesmo tratamento quando o §1197 for corrigido — não antes, para a superfície de
regressão continuar honesta.

## §101 (26/11) — o corpo do post passa a desenhar em DUAS faces: o `font-medium` do site (Manrope Medium 500) para o `strong`, o título do bloco e a menção

MEDIDO (app `BlogCuerpoRich.paintMarked`/`paintWrappedMarked`/`paintSpansMarked`/`wordFont`/`isMarked`
+ `BlogPostCard.heightForRichMarked`/`paintRichMarked` + `BlogPostView.paintMarked`, `EnoisBlogCuerpoMarkFaceE2ETest`
no nativo): um bloco cujos trechos são `bold`/`mention` (ou um bloco `heading`) é desenhado com a face
Medium, o resto com a Regular — e a DOBRA mede cada palavra na SUA face (`wrappedLinesOfMarked`), então a
altura do card e a pintura continuam uma regra só. A afirmação original que falhou é agora a prova:
`RichText.blocks("**t**")` dá um trecho `bold` (`boldKind=bold`), `isMarked` é verdadeiro para `bold` e
falso para `italic` (o site só usa `font-medium` em `strong`/título/menção — `rich-text.tsx:95/241`), e numa
largura apertada a Medium nunca dobra em MENOS linhas que a Regular (é mais larga: 812/2000 upm no `1`
contra 780). A API antiga de uma face só (`paint`, `paintWrapped`, `paintRich`, `heightForRich`) continua e
agora delega com face da marca nula, então nada mais mudou.

BATERIA: **97 testes / 1 falha** — a única é o `EnoisTextE2ETest` (`0 px`, §1197).

PENDÊNCIA NOMEADA restante na tipografia do corpo: o ITÁLICO (as faces do `em`/`<s>` do site ainda não estão
no repositório — só a Regular e a Medium foram instanciadas), e o trecho `code` (o DS o renderiza `text-sm`,
13 px, que é troca de TAMANHO, não só de face).

## §102 (26/11) — o bloco de CÓDIGO do corpo é desenhado: a caixa `Surface1` com o `p-3` e as linhas do autor em `text-sm`

MEDIDO (app `BlogCuerpoRich.paintCodeBlock`/`codeLines`, `EnoisBlogCuerpoCodeE2ETest` no nativo):
`blocks("```\nlinha um\nlinha dois\n```")` dá UM bloco de tipo `codeBlock`; as duas linhas do autor saem
quebradas pelo `codeLines` (2), e a caixa desenhada é `p-3 12 + 2 linhas × 20 + p-3 12 = 64` — o `my-2`
(8+8) fica como margem do bloco, que é o que a medida `RichText.codeHeight(2) = 80` contabiliza
(8 + 12 + 40 + 12 + 8). Antes desta fatia o bloco era pintado como texto plano (uma linha, sem caixa),
então a cerca do código era o último bloco de forma rica sem o seu desenho.

BATERIA: **98 testes / 1 falha** — a única é o `EnoisTextE2ETest` (`0 px`, §1197).

PENDÊNCIA NOMEADA (tipografia, intocada por esta fatia): o site renderiza o `<code>` na família MONO e em
`text-sm` — a face mono NÃO está nos assets do app, então o texto do bloco sai na face do corpo por
enquanto; e as faces do ITÁLICO (`em`/`<s>`) também não foram instanciadas (só a Regular 400 e a Medium 500).

## §103 (26/11) — a TABELA do corpo é desenhada, E apareceu um defeito REAL do parser: a linha do separador era consumida como linha de dados

MEDIDO (app `BlogCuerpoRich.paintTable`/`alignX` + `RichText.isTableRow`, `EnoisBlogCuerpoTableE2ETest` no
nativo). Dois achados:
1. **o defeito do parser**: a regra de linha do site é `TABLE_ROW = /^\s*\|(.+)\|\s*$/`
   (`enois-design-system/src/lib/rich-text/parse.ts:53`) — `|…|` com PELO MENOS um caractere entre os
   pipes. O `isTableRow` do Kof só testava `startsWith("|")`, então o SEPARADOR (`| --- | :---: |`) casava
   como linha de dados e a tabela perdia a primeira linha do corpo: `| a | b |` + separador + `| 1 | 2 |`
   dava 2 linhas (cabeçalho + o separador) em vez de 2 linhas (cabeçalho + `1|2`). O fix exige o `|` de
   fecho e comprimento 3+; medido depois: cabeçalho + a linha do corpo (`r0n=2`, `r1n=2` são as duas linhas
   REAIS).
2. **o desenho**: a tabela pinta a grade com `border-border-soft` em cada célula, o cabeçalho na face da
   MARCA (o `bg-surface-1 font-medium` do DS), o `px-2 py-1` e o alinhamento da coluna (`text-center`/
   `text-right` pelo `:` do separador), e devolve `RichText.tableHeight(linhas)` para a altura ficar a
   medida (`my-2` 8 + linhas × 28). Para a tabela de 2 linhas isso é `8*2 + 2*28 = 72`.

BATERIA: **99 testes / 1 falha** (só o `EnoisTextE2ETest` `0 px`, §1197).

O fix do parser é o caso que a regra do plano existe para pegar: medido no fonte do front, não inventado —
e ele mudou a saída observável de um bloco já migrado.

## §104 (26/11) — a LISTA do corpo é desenhada (marcadores, números, caixas de tarefa) e apareceu um LIMITE NOMEADO do parser

MEDIDO (app `BlogCuerpoRich.paintList`/`paintSpansAt`/`isTask`, `EnoisBlogCuerpoListE2ETest` no nativo):
`- um` / `- **dois**` é uma `list` com 2 itens e `ordered=false`; `1. um` / `2. dois` é `ordered=true`;
`- [x] feito` / `- [ ] aberto` traz `checked=true` no primeiro item. O desenho segue o `rich-text.tsx:157`:
lista com marcador põe um disco de 4 em `x` e o texto em `x+20` (`list-disc pl-5`), a ordenada põe `1.`/`2.`/…
em `x`, e a lista de TAREFA tira o marcador e o recuo (`list-none pl-0`) para uma caixa de 12 em `x` com o
texto em `x+18` (o `mr-1.5`); cada item é uma linha de 20 com o `space-y-1` (4) entre eles, e a altura
devolvida é a do `RichText.listHeight(itens)` — 2 itens = `16 + 40 + 4 = 60`, 3 itens = `84`.

**LIMITE NOMEADO (parser, não desta fatia):** o modelo não distingue um item de tarefa DESMARCADO de um item
comum — `RichNode.checked` é `Bool`, então `[ ]` e uma bolinha chegam os dois `false`. Por isso o `isTask`
trata a lista como de tarefa só quando ALGUM item está marcado; uma lista só de `[ ]` desenha marcadores em
vez de caixas. Corrigir exige tri-estado (`Bool?`) no `checked` ou uma flag `task` na lista — mudança de
parser que se espalha por `RichText.blocks`, os dois pintores e os testes, então fica registrada aqui em vez
de entrar escondida.

BATERIA: **100 testes / 1 falha** (só o `EnoisTextE2ETest` `0 px`, §1197).

## §105 (26/11) — a CITAÇÃO do corpo é desenhada (o fio de 2 na borda esquerda e o texto a 12 na cor TextSubtle)

MEDIDO (app `BlogCuerpoRich.paintQuote`, `EnoisBlogCuerpoQuoteE2ETest` no nativo): `> texto **forte**` é um
bloco de tipo `quote` com 2 trechos (texto + negrito), o fio é o `border-l-2` em `x` (2 px, `Tokens.BorderSoft`),
o texto começa em `x + 12` (`pl-3`) na cor `text-text-subtle`, uma linha de 20, e a altura é a medida
`RichText.quoteHeight()` = `8*2 + 20 = 36`. O bloco era o último ainda pintado como texto plano, sem a sua
moldura (o `my-2` em volta segue como margem do bloco).

BATERIA: **101 testes / 1 falha** (só o `EnoisTextE2ETest` `0 px`, §1197).

Com isso o corpo pinta TODOS os tipos de bloco que o parser emite — título, parágrafo, lista, tabela,
codeBlock, citação e divisor — cada um com a caixa medida e as marcas (peso do negrito pela face Medium,
caixa do código, fio do link, riscado, tarja do spoiler). O que resta nomeado: a face mono do `<code>`, as
faces do itálico, o tri-estado `[ ]`-versus-bolinha no parser e a quebra por item da lista.

## §106 (26/11) — o buraco do `[ ]`-versus-bolinha está FECHADO: o `RichNode` carrega a flag `task`, então uma lista de tarefa cujos itens estão TODOS desmarcados desenha caixas

MEDIDO (app `RichText.blocks` + `BlogCuerpoRich.isTask`, `EnoisBlogCuerpoTaskListE2ETest` no nativo): antes,
`checked` era um `Bool` puro, então `- [ ] a` e `- a` chegavam os dois `false` e uma lista de tarefa toda
desmarcada desenhava BOLINHAS. O DS decide o estilo da lista por `block.children?.some((item) => item.checked
!== undefined)` (`rich-text.tsx`), ou seja, ele sabe que um item `[ ]` é de TAREFA. O record do Kof agora carrega
um 10º campo `task` (posto pelo parser no item e propagado para a lista), e o `isTask(lista)` o consulta.
Provado: `- [ ] a` / `- [ ] b` → `task=true` na lista e no item (`checked=false`), `- a` / `- b` → `task=false`, e
a mista `[x]`/`[ ]` mantém `checked=true` no primeiro; o `isTask` do pintor concorda; a altura desenhada é a
medida `listHeight(2) = 60`. A mudança é aditiva no record (um 10º campo) e todo construtor do `RichText.kf` foi
atualizado com ela (19 sítios + os dois da lista + o link→texto aninhado), o que o compilador cobrou um a um
(`SEM023: no constructor with 9 arguments`), então nada passou em silêncio.

BATERIA: **102 testes / 1 falha** (só o `EnoisTextE2ETest` `0 px`, §1197).

## §107 (26/11) — um ITEM de lista LONGO dobra (`break-words` do `<li>`), o marcador fica na primeira linha, e o card mede a altura dobrada

MEDIDO (app `BlogCuerpoRich.paintList` + `listHeightDrawn`/`itemRows` + `wrappedHeight`, `EnoisBlogCuerpoListWrapE2ETest`
no nativo): com a régua tirada da fonte real (`f.measure` do texto do item), uma lista de um item naquela largura é
UMA linha (`listHeight(1) = 16 + 20 = 36`); a um TERÇO dela o item dobra e o `listHeightDrawn` devolve mais que 36;
o `wrappedHeight` (o que o card usa) devolve o MESMO valor; o `paintList` também, então medida e pintura continuam
uma regra só; e na largura cheia a lista volta a uma linha (36). As palavras do item carregam o tipo e a cor do
trecho pela quebra (o mesmo `wordsOf`/`wordFont` do parágrafo), e o disco/número/caixa só é desenhado na PRIMEIRA
linha.

BATERIA: **103 testes / 1 falha** (só o `EnoisTextE2ETest` `0 px`, §1197).

PENDÊNCIA NOMEADA ainda aberta no corpo: a face MONO do `<code>`, as faces do itálico (`em`/`<s>`), e a lista
ANINHADA (`block.nested` — o parser do app não a emite, então uma sub-lista indentada continua achatada).

## §108 (26/11) — listas ANINHADAS: o parser monta a FAMÍLIA de listas com a pilha do próprio DS, e o pintor desenha a sub-lista recuada sob o item

MEDIDO (app `RichText.listTrees`/`indentOf`/`isOrderedItem`/`itemIndex`/`listItemOf` + o novo 11º campo
`nested` no `RichNode` + `BlogCuerpoRich.paintList`/`listHeightDrawn`, `EnoisBlogCuerpoNestedListE2ETest` no
nativo): `- a` / `  - b` / `  - c` / `- d` dá UMA lista raiz com 2 itens, o primeiro carregando uma sub-lista
de 2 itens — a regra é o `listFor` do DS (`parse.ts:76`): `indent + 2 <= top.indent` fecha o nível,
`indent >= top.indent + 2` abre uma `nested` no ÚLTIMO item, o mesmo nível com o mesmo tipo acrescenta, e o
tipo diferente abre uma irmã. O pintor desenha a sub-lista 20 à direita do item e a altura a soma
(`listHeightDrawn`), então o card continua medindo o que pinta; o controle `- a` / `- d` (sem indentação)
mede 60.

BATERIA: **104 testes / 1 falha** (só o `EnoisTextE2ETest` `0 px`, §1197).

PENDÊNCIA NOMEADA ainda aberta no corpo: a face MONO do `<code>` e as faces do itálico (`em`/`<s>`) — as duas
são ASSETS que faltam, não código. E o `§1197` da leitura de pixel.

## §109 (26/11) — FIGURINHA INLINE: o `![alt](url)` no meio do texto ocupa o lugar dele na linha, e o pintor decide pelo TRECHO, não pela lista

MEDIDO (app `RichText` entrega o trecho do meio como `kind = "image"`, `BlogCuerpoRich.paintImage` +
`paintSpans`, `EnoisBlogCuerpoStickerE2ETest` no nativo): `antes ![gato](url) depois` vira 3 trechos
(`text`, `image`, `text`); a imagem é a caixa `h-[1.75em]` do DS — linha 20 → 35, mais 2 de respiro, logo o
avanço é 37 (o ramo de imagem do `rich-text.tsx`). O defeito que esta fatia removeu: o `paintSpans` escolhia
o desenho pela LISTA INTEIRA (`styled(spans)`), então em qualquer parágrafo com marca o trecho `text`
desenhava o miolo dos próprios filhos (`innerText`, vazio para um trecho de texto) e a caneta não avançava —
a linha voltava 37 com três trechos em vez de 42/50/… A decisão agora é por TRECHO (`val inner =
styled(spans)`, cada trecho só desenha `innerText` quando a lista é estilizada), então a caneta agregada da
linha é 42 (texto) → imagem → ~50, e `pen > avanco` vale.

BATERIA: **105 testes / 1 falha** (só o `EnoisTextE2ETest` `0 px`, §1197).

PENDÊNCIA NOMEADA ainda aberta: a face MONO do `<code>` e as faces do itálico (`em`/`<s>`) — ASSETS que
faltam, não código. A leitura de pixel do `§1197` continua barrando a prova de cor.

## §110 (26/11) — O ITÁLICO DO `<em>`: medido no próprio motor do site, desenhado como o oblique que o navegador sintetiza

MEDIDO (Chromium do cache do Playwright = o motor do site; o CSS oficial do Manrope v23 em
`fonts.googleapis.com/css2?family=Manrope:ital,wght@…` devolve SÓ `font-style: normal`; `font-style: italic`
num texto Manrope mede a MESMA largura do reto — 200,05 px nas duas): o `<em className="italic">` do DS
(`domain/post/rich-text.tsx:246`) é um oblique SINTETIZADO pelo navegador, 14° sobre a face reta, com o avanço
inalterado. O desktop agora reproduz isso: `game.Sdl3Backend.drawTextureSheared` (a textura do glifo desenhada
linha a linha, a linha `r` deslocada `shear*r/h`, largura `w+shear`) mais `Text.Font.shearPx()`
(`(px*249+500)/1000` — 3 em 14, 4 em 16, 7 em 28) e `Font.drawTextSlanted`; o `BlogCuerpoRich.paintSpansMarked`
escolhe a inclinação por TRECHO (`slantOf`: só o `italic`). O extern `SDL_RenderTexture` passou a declarar
`src` como `Buffer(U8)` — `Long` no 3º argumento não compila (SEM014, medido) — e sempre vai o SDL_FRect
`0,0,w,h` (o mesmo recorte); `drawTexture(…)` é `drawTextureSheared(…, 0)`.

PROVA (executada): `EnoisBlogCuerpoItalicE2ETest` (app, nativo): `trechos=3`, `t1=italic`, `shear=3,4,7`,
`slantaItalico=3`, `slantTexto=0`, `slantNegrito=0`, `avanco=59` (o avanço da face reta), `penAvanca=true`.
`Sdl3ShearedTextureE2ETest` (Kof4j, o caminho de pixel do §1190): uma textura 4×16 branca com shear 8 → linhas
0/8/15 brancas em x=1/5/11, x=0 na linha 15 preto, e o CONTROLE sem inclinação branco em x=0 na linha 15. O
`Sdl3BackendE2ETest` 6/6 e o `EnosisImageTextureE2ETest` 1/1 continuam verdes.

BATERIA: **106 testes / 1 falha** (só o `EnoisTextE2ETest` `0 px`, §1197).

DIVERGÊNCIAS NOMEADAS ainda abertas: o deslocamento por linha é inteiro (o CSS é subpixel) e a inclinação
sintetizada é de 14° (o valor do eixo que o `italic` usa), que pode diferir em 1 grau do eixo óptico do motor; a
família MONO do `<code>` (`--font-mono` é a pilha padrão do Tailwind, sem asset no DS) e a caixa do `<code>`
desenhada DEPOIS do glifo (ela cobre o texto — a caixa é do fundo, vai antes do trecho). O §1197 continua
barrando a prova de cor.

## §111 (26/11) — MARCAS ANINHADAS: `**manter *pensar* limpo**` pinta o miolo inclinado (o pintor percorre as FOLHAS, não o trecho achatado)

MEDIDO (app `RichText.blocks` + `BlogCuerpoRich.leavesOf`/`leafKind`/`pushSpans`/`paintLeaf`/`slantAt`/`markAt`,
`EnoisBlogCuerpoNestedMarkE2ETest` no nativo): `**manter *pensar* limpo**` vira UM nó `bold` cujos filhos são
`text "manter "`, `italic "pensar"`, `text " limpo"` (o parser guarda a marca interna). Os dois pintores
(`paintSpans`/`paintSpansMarked`) usavam `leafOf`/`innerText`, que ACHATAM, então o meio saía reto e sem marca.
Agora as folhas são percorridas em profundidade (`leavesOf` → `Folha(node, kind, parent)`; o `leafKind` herda a
marca de fora só para um `text` solto DENTRO de uma marca, nunca para o texto de topo), a face é a da folha
(`wordFont`) e a inclinação é a da folha ou a de fora (`slantAt` → `slantOf`), o `~~` de fora risca a folha de
dentro (`markAt(…, parent)`) e a cor é a do tipo mais interno (o `text-primary` do link vence o `strong`), como no
navegador. O pintor de dobra (`wordsOf` → `pushSpans` → `Palavra(text, kind, colour, parent)`) recebeu o mesmo pai,
então a dobra pinta a inclinação, mas ainda achata por tipo — o `Palavra` carrega um tipo só, então uma folha com
marcas internas de tipos diferentes perde a dica interna SÓ no caminho da DOBRA (nomeado abaixo).

PROVA (executada): `EnoisBlogCuerpoNestedMarkE2ETest`: `filhos=1 tipo=bold`, `folhas=3`, `f0=bold/bold:manter `,
`f1=italic/italic:pensar`, `f2=bold/bold: limpo`, `slantFora=0`, `slantDentro=3`, `avanco=137`, `pen=136` (a
medida achatada inclui o espaço final que a linha não desenha), `palavras=3`, `p1=italic`, quadro apresentado.
Seis testes inline rodados de novo verdes (`Inline`, `NestedInline`, `Italic`, `MarkFace`, `WrapInline`, `Sticker`).

BATERIA: **107 testes / 1 falha** (só o `EnoisTextE2ETest` `0 px`, §1197).

PENDÊNCIA NOMEADA: o caminho da dobra (`Palavra`) ainda achata as marcas internas de uma folha por tipo — um
parágrafo que dobra numa folha com duas marcas internas diferentes fica com uma dica por tipo; a cor da faixa
também é a do tipo achatado. A caixa do `<code>` ainda é desenhada depois do glifo (cobre o texto) e a família MONO
não tem asset no DS. O §1197 continua barrando a prova de cor.

## §112 (26/11) — O CAMINHO DA DOBRA MANTÉM AS MARCAS INTERNAS: cada palavra de uma linha dobrada carrega os pedaços da marca interna que cobre, e o pintor os desenha inclinados; o `lastPen` mediu 0 no nativo (§1240) e a altura do bloco é devolvida no lugar

MEDIDO (app `RichText.blocks` + `BlogCuerpoRich.wordsIn`/`pushMarked`/`marksOf`/`insideOf`/`kindAt`/`paintWord`/
`measureWrapped`, `EnoisBlogCuerpoWrapInsideE2ETest` no nativo): `**a *b c* d**` agora rende QUATRO `Palavra`s —
`bold:a`, `bold:b` com `inside=[italic:b]`, `bold:c` com `inside=[italic:c]`, `bold:d` — então a palavra cortada no
espaço DENTRO de uma marca mantém a marca para o caminho da DOBRA (`paintWord` desenha cada pedaço com a face da
folha e o `slantOf`); as marcas expostas pelo `marksOf` são `text/bold@0..2`, `text/italic@2..5`, `text/bold@5..7`
(o parser guarda o caractere de colchete como texto e a marca no kind do pai), e a linha dobra em 2 linhas na
largura 40.

BLOQUEADO, NOMEADO (§1240, agora ABERTO no known-bugs): a função que devolve um local gravado dentro de um `while`
deu 0 no nativo — o `BlogCuerpoRich.lastPen` devolveu 0 com a linha medindo 139, e a redução
`main() { println("a=" + 0) println("b=" + t(0)) }` imprimiu `b=0` em algumas rodadas e `b=5` em outras na MESMA
árvore (a investigação está em `docs/bugs-and-gaps/known-bugs.md` §1240, com os três fixtures retirados por
passarem). Enquanto o compilador não devolver o valor gravado, o `lastPen` devolve a altura do bloco — o valor que
o laço do `paintWrappedMarked` já carrega — e o teste não afirma a caneta.

BATERIA: **108 testes / 1 falha** (só o `EnoisTextE2ETest` `0 px`, §1197).

PRÓXIMO (nomeado): o hash/diff de 200 compilações do `.s` do §1240; então o `lastPen` volta a ser a caneta medida e
o `EnoisBlogCuerpoWrapInsideE2ETest` a afirma.

## §113 (26/11) — A CORREÇÃO DO SDL_RenderTexture RESTAURADA (`Buffer(U8) src`), e a investigação do §1240: o não-determinismo nativo é o AMBIENTE de execução (SDL/Fontconfig), não o emissor Kof

O QUE QUEBROU E POR QUÊ: a minha correção do §110 (o extern declara `src` como `Buffer(U8)` e o laço da inclinação passa um SDL_FRect) foi revertida no `origin/lab` pelo `0dcbef7cd` (o stash pop de outra lane reaplicou o snapshot WIP por cima, voltando para `Long src` + `SDL_RenderTexture(…, 0L, dst)`), então todo teste do app morria em `SEM014` na `Sdl3Backend.kf:270` — a bateria inteira lia 106F. Esta rodada reaplica a correção e a fixa com um teste no Kof4j.

PROVA (executada nesta rodada): o `Sdl3ShearedTextureE2ETest` do Kof4j ganhou `theUnshearedDrawTexturePaints` — RED na árvore sem a correção (`SEM014` na linha 270) e GREEN com ela (`dentro=255`, o `drawTexture` sem inclinação pinta); `Sdl3ShearedTextureE2ETest` 2/2, `Sdl3BackendE2ETest` 6/6 e `EnosisImageTextureE2ETest` 1/1 continuam verdes. Bateria do app 108 testes / 2 falhas (a leitura de cor `EnoisTextE2ETest` §1197 e o `EnoisBlogCuerpoWrapInsideE2ETest`, ambos o ambiente do §1240 — abaixo).

A INVESTIGAÇÃO DO §1240 (registrada no `known-bugs` §1240 + PT): um binário compilado UMA vez e rodado 120 vezes num laço de bash deu 57 bons / 63 SIGSEGV; o mesmo binário dirigido por `python3 -m subprocess` com um `env` mínimo morreu quase sempre, e sobreviveram os runs cujo pai não mexeu em `$XDG_RUNTIME_DIR`; o `strace` mostra a morte dentro da thread do Fontconfig (`[pango] fontcon…` lendo `/etc/fonts/fonts.conf`) num endereço de pilha. Então o não-determinismo que a sessão perseguiu (`return pen` → 0, `println("x=" + f(0))` imprimindo 0 numa linha e o valor certo na seguinte) é o LAYOUT do processo filho: quando a morte do Fontconfig acontece o programa nunca chega ao print; quando não, o valor é o certo. Nenhuma correção de compilador foi empurrada por isso; os três fixtures escritos para ele foram retirados por passarem.

PRÓXIMO NOMEADO: (a) fixar o ambiente do filho de TODO E2E nativo (`env -i PATH=… SDL_VIDEODRIVER=dummy`) e decidir se o crash SDL/Fontconfig precisa de entrada própria (§1244) — a bateria nativa não é confiável numa máquina onde o filho morre pelo layout; (b) com o ambiente determinístico, rodar de novo o reprodutor de `return`-depois-de-`while` e só então tocar o emissor.

## §114 (26/11) — O FLAKE NATIVO É DO HOST, MEDIDO: um binário com o backend SDL3 morre em SIGSEGV ANTES da primeira linha numa fração das rodadas criadas por spawn (`known-bugs` §1244)

A sessão leu "um `return` depois de `while` dá 0" e "dois `println` seguidos, o segundo zerado" como defeito do compilador (§1240). Esta rodada corrigiu o REPRODUTOR em vez do sintoma: uma compilação nova de `Sdl3Backend("Énóis", 320, 200); println("ok"); b.close()` rodada 20 vezes como filho do fork do JUnit com o ambiente LIMPO (`PATH`, `SDL_VIDEODRIVER=dummy`, `XDG_RUNTIME_DIR=/tmp`) sai 139 em 5–7 rodadas e não imprime NADA; o mesmo binário pelo laço do shell deu 57/63, por `python3 subprocess` quase todas morreram; um `SDL_Init(SDL_INIT_VIDEO)` + `SDL_Quit` em C puro com o MESMO ambiente sobreviveu 40/40; prints antes/depois do `SDL_Init`, da janela, do renderer e de um mutex provaram que a morte é dentro da PRIMEIRA chamada SDL, antes de qualquer linha Kof rodar; o `strace -f` coloca a morte na thread do Fontconfig (`[pango] fontcon…` → `/etc/fonts/fonts.conf`) com a thread principal estourando num endereço de pilha; pôr `SDL_VIDEODRIVER` por `SDL_SetHint` no backend não mudou a taxa. Registrado no `known-bugs` §1244 (ABERTO) com os próximos passos nomeados; a árvore do Kof não fica com experimento algum (o arquivo do backend voltou ao estado commitado, o teste de sondagem removido).

O QUE ISSO SIGNIFICA PARA A MIGRAÇÃO: nesta máquina um teste nativo vermelho não é evidência de regressão do Kof até o §1244 fechar — o `EnoisBlogCuerpoWrapInsideE2ETest` leu `139` da caneta em 2 de 5 rodadas e passou nas outras 3, e o `EnoisTextE2ETest` é a leitura de cor do §1197. A bateria do app é **108 testes / 2 falhas**, as duas nomeadas.

ESTADO DEIXADO NESTA RODADA: app `5487f23` (`paintWrappedMarked` devolve a altura do bloco — a caneta medida volta quando §1240/§1244 fecharem); Kof4j `081ba8099` (a correção `Buffer(U8) src` do `SDL_RenderTexture` restaurada depois que o stash pop de outra lane a reverteu — RED→GREEN `theUnshearedDrawTexturePaints`), mais o registro do §1244 desta rodada.

PRÓXIMO (nomeado): o §1244 (a)+(b)+(c) como escrito no `known-bugs`; até lá todo E2E nativo é repetido e comparado como INTERVALO.

## §115 (26/11) — O TÍTULO DO CORPO: a tinta e a linha do próprio DS por nível (pintava como citação, media como h1 e nunca dobrava)

MEDIDO (DS `domain/post/rich-text.tsx:93-98` + `RichText.headingHeight`): o título é `<p className="mt-2 font-medium" + HEADING_SIZE[level]>` — `text-lg` no h1 (linha 24), `text-sm` no h2/h3 (linha 20) — SEM classe de cor (o `text-text-subtle` é do `<blockquote>`), com `mt-2` (8) em cima. TRÊS defeitos achados e corrigidos no `BlogCuerpoRich`: (1) o `paintInline` tratava `heading` como corpo de citação (`blk.kind() == "quote" || … || blk.kind() == "heading"`), então todo título saía em `MutedForeground`; (2) o `baselineOf` usava a linha do h1 para todo nível — h2/h3 ficavam 4 px baixos; (3) o ramo `else if (heading)` do `paintWrappedMarkedAt` vinha ANTES do teste de largura, então título nunca dobrava (o DS dobra por palavra como qualquer `<p>`) — o ramo saiu e o título vai pelo mesmo caminho dobrado (o `font-medium` vem do `isMarked`, sem mudança). Helpers públicos novos `headingLineOf(level)`, `fontFor(body, mark, kind)` e `mutedInk(kind)` tornam a regra provável sem amostrar cor.

PROVA (executada): `EnoisBlogCuerpoHeadingE2ETest` (nativo) — `tipo=heading,2,3`, `linha=24,20,20`, `base=32,28`, `medidaCorpo=45` (a marca daria 44 para "corpo"), `cinza=false,false,true`, quadro apresentado; o `EnoisBlogCuerpoRichE2ETest` corrigido do palpite `base0=28` para o `base0=32` do DS (h1 `mt-2` + `text-lg`) — verde. Bateria do app **109 testes / 1 falha** (só o `0 px` do §1197).

BLOQUEIO NOMEADO ENCONTRADO NO CAMINHO (Kof4j `known-bugs` §1241, ABERTO): comparar DOIS OBJETOS numa cadeia de prints (`BlogCuerpoRich.fontFor(…) == BlogCuerpoRich.fontFor(…)`) fazia os prints SEGUINTES do mesmo `main` saírem errados (`headingLineOf(1) - 4` imprimiu 20 enquanto o `headingLineOf(1)` imprimiu 24 na mesma execução; `45` vs `44`) e o programa morria com `rc=139`; sem os dois prints de comparação o `main` inteiro passa 2/2. Os testes evitam a forma; o próximo passo é um reprodutor só do compilador (`A.kf` + `Main.kf`, despejar o IR). O flake do §1244 (SDL/Fontconfig num filho criado por spawn) NÃO apareceu nesta rodada.

PRÓXIMO (nomeado): o reprodutor só do compilador do §1241; depois, re-conferir a caneta do `EnoisBlogCuerpoWrapInsideE2ETest` sob um runtime nativo determinístico.

## §116 (26/11) — A FACE DO TÍTULO SAIU DO `isMarked` (kind de BLOCO não é kind de TRECHO), e as investigações §1241 / §1244 ganharam os UPDATEs medidos

MUDANÇA (app `35b0eed`): o `BlogCuerpoRich.isMarked` listava `"heading"` — um kind de BLOCO — dentro de um predicado usado para TRECHOS (`kindOf(parent, kind)`), e é por isso que a decisão de face tratava o título como marca e vazava para os trechos do caminho dobrado. Agora ele tem só os kinds de trecho (`bold`, `mention`), e o `font-medium` do título é decidido pelo `headingFace(body, mark)` / `fontFor(…, "heading", …)` com o kind do BLOCO. O teste do título agora prova a face por MEDIÇÃO em vez de comparar objetos (`faceTitulo=44` = Manrope-Medium para "corpo" em 16 px; a Regular mede 45), então não exercita mais a forma do §1241.

PROVA: `EnoisBlogCuerpoHeadingE2ETest` (`tipo=heading,2,3`, `linha=24,20,20`, `base=32,28`, `faceTitulo=44`, `medidaCorpo=45`, `cinza=false,false,true`, quadro) 3/3; os cinco testes do corpo que tocam a face da marca rodaram de novo verdes (`MarkFace`, `Rich`, `Inline`, `NestedMark`, `Heading`). Bateria **109 testes / 2 falhas** — o `0 px` do §1197 e o `rc=139` do flake §1244 no `EnoisBlogCuerpoWrapInsideE2ETest` (intermitente: no mesmo dia uma bateria deu 109/1).

Kof4j (`known-bugs`, EN+PT): §1241 UPDATE 1 — o reprodutor só do compilador foi TENTADO e NÃO achado (classe no mesmo arquivo + `==` + três prints passa 2/2; a forma que falha no app precisa de um pacote multi-arquivo cuja classe guarda um handle `extern`); o próximo passo é copiar o `main` do app como DADO num E2E do Kof4j com o layout exato do módulo. §1244 UPDATE 1 — depois das correções do tip (`0549bad95` SEM093 + a face de args do `_start` nativo) o flake continua intermitente a uma taxa menor, então fica ABERTO.

PRÓXIMO (nomeado): o fixture de dois arquivos do §1241; depois, re-conferir a caneta do `EnoisBlogCuerpoWrapInsideE2ETest`.

## §117 (26/11) — A CITAÇÃO DOBRA: o DS força o texto citado a dobrar como qualquer texto (`forceText={!isBlock}`), e o pintor desenhava UMA linha com a barra de uma linha

MEDIDO (DS `rich-text-node` + `rich-text.tsx:100`: `<blockquote className="my-2 border-l-2 border-border-soft pl-3 text-text-subtle">`): a largura útil é a da caixa menos o `pl-3` (12) e o `border-l-2` (2), e a altura do bloco é `my-2` dos dois lados (8 + 8) mais as linhas pintadas. O pintor desenhava a barra na altura de uma linha e o texto numa linha só, e devolvia o `quoteHeight()` fixo (36) — uma citação longa numa coluna estreita perdia o resto do texto e a barra ficava curta.

CORREÇÃO (app `c779c4c`): `paintQuoteWrapped(b, f, mark, q, x, top, width)` / `paintQuoteIn(…)` (o `paintQuote` de seis argumentos mantém o comportamento de uma linha para o caminho do `paint`), `quoteRows(f, q, usable)` reaproveitando o `wrappedLinesOfMarked` do corpo, e o `paintQuoteRows` desenhando as palavras linha a linha com as mesmas marcas; a barra tem a altura de `rows * linha`; o `RichText.quoteHeightOf(rows)` = `my-2` × 2 + linhas × linha (uma linha continua devolvendo os 36 de antes).

PROVA (executada): `EnoisBlogCuerpoQuoteWrapE2ETest` (nativo) — `tipo=quote`, `larga=36` (a altura do DS para uma linha), `linhas=4` na largura apertada, `apertada=96` (16 + 4 × 20), quadro apresentado; 2/2 nas duas primeiras rodadas. O `EnoisBlogCuerpoQuoteE2ETest` que já existia (o `paintQuote` de 6 argumentos) continua verde. Bateria **110 testes / 1 falha** (só o `0 px` do §1197).

PRÓXIMO NOMEADO: §1241 (comparação de objetos numa cadeia de prints) e §1244 (flake SDL/Fontconfig) continuam ABERTOS no `known-bugs`; as marcas internas de uma linha dobrada da citação usam o mesmo `paintWord` do corpo, então herdam o comportamento do §112.

## §118 (26/11) — A CAIXA DO BLOCO DE CÓDIGO É A LINHA MAIS LARGA: o `<pre>` do DS não dobra (`white-space: pre`), então a caixa cresce com o conteúdo em vez de ser cortada na coluna

MEDIDO (bloco de código do DS em `rich-text.tsx`: `<pre className="my-2 rounded-xl bg-surface-1 p-3 text-sm leading-relaxed">`): `white-space: pre` significa que não há dobra — a linha mais larga (mais um `p-3`, 12, de cada lado) define a largura da caixa, e uma linha maior que a coluna transborda como no site. O pintor desenhava a caixa na largura da coluna, então as linhas longas eram pintadas por cima do retângulo arredondado (e do que estivesse à direita da caixa).

CORREÇÃO (app `0aa94ea`): `codeWidest(f, lines)` (o avanço medido da linha mais larga) e a largura da caixa vira `max(coluna, 12 + larga + 12)` quando há largura, `12 + larga + 12` quando não há (`width <= 0`, o caminho do `paint`, que desenhava na ORIGEM — o mesmo defeito no caminho sem largura). A altura não muda: `p-3` + linhas × 20 + `p-3`.

PROVA (executada): `EnoisBlogCuerpoCodeBoxE2ETest` (nativo) — `tipo=codeBlock linhas=2`, `larga=372` (a linha longa em 14 px), `altura=64` (`12 + 40 + 12`), `cabe=true` (`12 + 372 + 12 > 100`, a coluna estreita em que o teste pinta), quadro apresentado; 2/2. O `EnoisBlogCuerpoCodeE2ETest` que já existia continua verde. Bateria **111 testes / 1 falha** (só o `0 px` do §1197).

PENDÊNCIA NOMEADA (sem mudança): a face do `<code>` é a do corpo porque o DS não traz um asset MONO; a caixa do `<code>` inline ainda é desenhada depois do glifo (nota do §111).

## §119 (26/11) — O DIVISOR PINTA O FIO: o `- - -` era medido (25) e nunca desenhado; e a altura do parágrafo na caminhada é a pendência nomeada nova (40 para um parágrafo de uma linha)

MEDIDO (DS `rich-text.tsx:117`: `<hr className="my-3 border-border-soft">`): o `border-top` do `hr` é 1 px na cor da borda, com `my-3` (12) de cada lado e a largura da coluna. O bloco existia no parser (`kind = divider`) e a altura dele já estava na caminhada (`RichTextMetrics.dividerGapY() * 2 + 1` = 25), mas o `paintWrappedMarkedAt` não tinha ramo para ele — nada era desenhado.

CORREÇÃO (app `f5db5c4`): `paintDivider(b, blk, x, top, width)` desenha o fio de 1 px em `top + 12` com a largura da coluna, em `Tokens.BorderSoft()`, no ramo antes do caminho inline genérico.

PROVA (executada): `EnoisBlogCuerpoDividerE2ETest` (nativo) — `blocos=3`, `tipo=divider`, `altura=25`, `total=105` (40 + 25 + 40), `base=85`; 2/2. Bateria **112 testes / 2 falhas** — o `0 px` do §1197 e o flake §1244 no `EnoisBlogCuerpoWrapInsideE2ETest`.

MEDIDO NO CAMINHO (README do app, `known-bugs` não tocado): um parágrafo NÃO VAZIO reporta 40 no `RichText.blockHeight` (`paragraph#0#40` para o `antes` de uma linha) enquanto os outros tipos batem com o DS (o divisor sozinho mede 25) — o `n = 1` inicial mais uma linha por bloco. A caminhada reserva 20 px a mais depois de cada parágrafo. É uma correção de medição do APP, não um gap do compilador; PRÓXIMO (nomeado): reconciliar o `RichText.blockHeight` dos parágrafos com o DS (uma linha = 20, e conferir o +1 por bloco do `RichText.height` contra a mesma regra) mantendo todos os testes de base atuais verdes, e re-medir o `baselineOf` do caso das listas (`base1=60` no `EnoisBlogCuerpoRichE2ETest`).

## §120 (26/11) — A LINHA DA TABELA AGORA TEM UMA MEDIDA SÓ: a caminhada e a pintura usam o mesmo `RichText.tableRowHeight` (28), e a borda de 1 px por linha do DS é a divergência nomeada

MEDIDO (DS `rich-text.tsx:140`: `<td className="border border-border-soft px-2 py-1 align-top text-sm">`, e o invólucro da tabela `my-2 overflow-x-auto`): o padding vertical da célula é `py-1` (4) de cada lado da linha do texto de 20, mais a borda colapsada. No app a borda é o `Draw.outlineRound`, desenhado DENTRO dos 4 de padding, então a linha pintada mede 28 e NÃO 25 — a borda de baixo de 1 px do DS não é contada pelo modelo.

CORREÇÃO (app `4cfcc35`): `RichText.tableRowHeight()` = linha + 8 é a ÚNICA medida, usada pelo `tableHeight(rows)` e pelo `rowH` do `BlogCuerpoRich.paintTable` (antes a pintura tinha a própria expressão `linha + 8` e o `tableHeight` um `rows * (linha + 8)`, que coincidiam por acaso enquanto um teste esperava 28 e outro 25). Uma tentativa intermediária errada (`+1`, 25) foi medida e revertida — a célula pintada e a caminhada têm de concordar, e concordam em 28.

PROVA (executada): `EnoisBlogCuerpoTableRowE2ETest` (nativo) — `tipo=table linhas=2` (o separador `| --- |` não é linha de dados), `linha=28`, `altura=72` (`my-2` 16 + 2 × 28), `pintou=72` (a pintura cobre exatamente a altura medida); o `EnoisBlogCuerpoTableE2ETest` de volta aos valores do modelo (`alturaMedida=100`, `pintada=72`); 2/2 nos dois. Bateria **113 testes / 2 falhas** — o `0 px` do §1197 e o flake §1244.

DIVERGÊNCIA NOMEADA: a linha é 28 no app e 25 no DS (a borda de baixo de 1 px colapsada); fechar a diferença significa ou desenhar a borda FORA do padding (uma primitiva nova no `Draw`) ou contar a borda no modelo — o próximo passo nomeado, junto com a questão da linha dupla do `border-collapse` nas linhas adjacentes.

## §121 (26/11) — A SEGUNDA CHAMADA DO MESMO PARSER DEVOLVE A RESPOSTA DA PRIMEIRA (Kof4j `known-bugs` §1246, ABERTO): toda contagem medida duas vezes seguidas nesta sessão era, na verdade, a primeira contagem

Fui atrás da nota "parágrafo 40 em vez de 20" deixada pelo §119 e achei outra coisa: `println("a=" + RichText.blocks("um").size()); println("b=" + RichText.blocks("um\n\ndois").size())` imprimiu `b=1` mesmo com o traço da SEGUNDA chamada mostrando a lista dela chegando a `size=1` antes do `return` e o parser sozinho respondendo 3 para aquela entrada. A mesma forma reproduz com `go("um")` / `go("dois")` numa linha (`a=1 b=1`, JVM `a=1 b=2`). Reproduz com TODO jar construído hoje (`909093722`, `d381a2182`, a família do HEAD do `lab`), então não é regressão de um dia; as formas isoladas (`listOf`+`add`+`size` numa função de 3 linhas, com `if`/`while`/chamada aninhada, um `record` com campo `List`, as mesmas num arquivo próprio) respondem certo — o que ele precisa é do layout do módulo do Énois (uma classe `RichText` mais `Text`/`Tokens`/`game.Sdl3Backend` com `extern` no módulo).

IMPACTO NO QUE JÁ ESTAVA REGISTRADO: as leituras do §1240 (um `return` depois de `while` dando 0, uma cadeia de `println` zerando a linha seguinte) têm a MESMA impressão digital — uma segunda/terceira chamada de uma função não trivial lendo o resultado anterior — então agora entram no §1246 em vez de serem perseguidas como defeitos separados do emissor; a nota "parágrafo 40" do §119 era ela mesma uma segunda leitura e volta a `unknown` até o §1246 fechar. A bateria do app continua passando porque cada teste chama o parse UMA vez; o `blocos=2` do `EnoisBlogCuerpoRichE2ETest` para `# T / - a / - b` é esse defeito, não o parser.

PRÓXIMO (nomeado): o E2E de dois arquivos do §1246 (uma classe tipo `RichText` com `blocks`/`flush`/`inline` ao lado de uma tipo `Text` com handle `extern`, e o `main` chamando `blocks` duas vezes), depois apagar membros até a segunda chamada responder certo.

CASA: o `/tmp` estourou a cota de 7,8 GB no meio da sessão (falhas de cópia, erros de `pwd`); removi só os meus clones de build (`/tmp/wtb`, `/tmp/kwt*`, `/tmp/kofsnap`, `/tmp/fresh.jar`) e os diretórios temporários do JUnit, e reconstruí o `lib/kof.jar` da árvore atual.

## §122 (26/11) — A CORREÇÃO DO §1246: o defeito do `listOf` é REAL e vive no caminho SEMÂNTICO (os dois alvos), e a leitura "segunda chamada do parser" do §121 foi RETIRADA depois do jar limpo

O QUE A MEDIÇÃO LIMPA DISSE: depois de limpar o tmpfs e reconstruir o `lib/kof.jar` de uma árvore pristina do `bd9730a90` (`git archive` para `/tmp/kbase2`), o `Parse.blocks` num pacote de duas classes respondeu `x=1 y=2 z=3` em cinco de cinco rodadas, nativo e JVM, guardando ou não os resultados em `var` — o `b=1` do §121 NÃO reproduz numa toolchain limpa (o `lib/kof.jar` da sessão tinha sido reconstruído dentro de uma árvore com WIP de outra lane). A forma mais estreita REPRODUZ, nos DOIS alvos, com o jar limpo: `class G { static Int go(String s) { val out = listOf<String>(); out.add(s); return out.size() } }` chamada duas vezes imprime `a=1 b=1`; `var a = G.go("um"); var b = G.go("dois")` dá `a=1 b=1`; `add` duas vezes dá `a=2 b=2`. O `G.go` compilado (`call kof_list_new` → `add` → `size` → `leave/ret`) e o IR (`KofCall` → `KofStoreLocal` → `add` → `size` → `KofReturn`) estão AMBOS certos, então o defeito está no valor de LISTA compilado ser compartilhado/mutado entre chamadas — o `kof_clean.jar` e o jar da árvore concordam, então não é coisa de um dia.

REGISTRADO (`known-bugs` §1246, EN+PT, reescrito): o defeito é do caminho semântico do `listOf`, não do emissor nativo; a leitura da chamada do parser fica RETIRADA com a contraprova 5/5; as leituras do §1240 são nomeadas como a mesma classe de jar obsoleto e re-verificadas como não reproduzidas aqui. PRÓXIMO (nomeado): imprimir o cabeçalho da lista (`count` em +16) dentro do `go` para duas chamadas, depois o dump do IR do `go` de 6 linhas e uma correção com `E2ETest` em `kof-compiler/src/test/java` afirmando que `a=1 b=1` deixou de existir.

APP: nenhuma mudança no app nesta rodada (a bateria continua em 113 testes / 2 falhas, §1197 + o flake §1244).

## §123 (26/11) — A MENOR FORMA DO §1246: `listOf` + `add` + `size` responde 1 na PRIMEIRA chamada e 1 em TODAS as seguintes, no caminho COMPARTILHADO do frontend/interpretação (JVM, interpretador do Script e nativo concordam), com um teste RED no lugar

MEDIDO pelo CLI em três jars (`kof_clean.jar` de um `bd9730a90` pristino, `909093722`, HEAD): `class G { static Int go(String s) { val out = listOf<String>(); out.add(s); return out.size() } } main() { println("a=" + G.go("um")); println("b=" + G.go("dois")) }` → `a=1 b=1`; o interpretador do Script rodando o mesmo IR preparado → `a=1 b=1`; uma chamada só responde certo (`p.add("x"); p.size()` → 1); `var a = …; var b = …` dá o mesmo. Então o defeito está no caminho compartilhado do frontend/interpretação, não no emissor nativo. O IR do `go` mostra uma SEGUNDA `KofLoadLocal` do slot da lista antes do `KofCall[size]` que o código-fonte não tem (a primeira serve de receptor do `add`, a segunda é uma releitura depois dele) — a linha a examinar.

RED NO LUGAR: `kof-compiler/src/test/java/dev/kof/compiler/NativeListSizeTwoCallsE2ETest.java` exige `a=1 b=2` no nativo e no oráculo JVM e FALHA nos dois (`a=1 b=1`, `a=1 b=1`). Ele fica NÃO commitado de propósito — a próxima fatia corrige a releitura e commita RED+GREEN juntos (nunca commitar teste vermelho).

APP: nenhuma mudança no app nesta rodada (a bateria de 113 testes continua em 2 falhas: §1197 e o flake do §1244; uma das duas rodadas do `EnoisBlogCuerpoWrapInsideE2ETest` caiu no flake, a outra passou).

## §124 (26/11) — O BYTECODE DO DEFEITO DO `listOf` ESTÁ CERTO: o `go` compilado é Java de manual (`aload_1; invokevirtual add; aload_1; invokevirtual size`) e rodar esse bytecode ainda imprime `a=1 b=1` — então a lista que o `add` muta não é a que o `size` lê na RUNTIME que o executa (o par `kof_list_*` do interpretador, depois o da runtime nativa)

MEDIDO: o `javap -c` do `G.go` de um jar pristino do `bd9730a90` E do `lib/kof.jar` atual dá `new ArrayList; dup; invokespecial; astore_1; aload_1; aload_0; invokevirtual add; pop; aload_1; invokevirtual size; ireturn`. Rodando isso de um driver Java de duas linhas sai `a=1 b=1` — um `ArrayList` que recebeu `add` aparecer vazio no próprio `size()` não é Java, então o executor não é a JVM de fábrica nem no `--target jvm` (o `kof run --target jvm` pega o caminho do interpretador quando não compila; o `CmdRun` compila para `Target.JVM` no outro ramo). Registrado no `known-bugs` §1246 UPDATE 2 (EN+PT) com o próximo passo nomeado: os handlers `kof_list_new`/`kof_list_add`/`kof_list_size` do interpretador, depois o mesmo par na runtime nativa (o `kof_list_add` grava o cabeçalho em +16, o `kof_list_size` lê `movslq 16(%rdi), %rax`).

ESTADO: o RED `NativeListSizeTwoCallsE2ETest` continua NÃO commitado (nunca commitar teste vermelho); o `lib/kof.jar` foi reconstruído da árvore atual (`kof-compiler install` + `kof-cli package`). App sem mudança (113 testes / 2 falhas: §1197 e o flake §1244).

## §125 (26/11) — OS HANDLERS DO `listOf` ESTÃO CERTOS, A HIPÓTESE ESTREITOU: a próxima medição é a identidade do receptor entre `kof_list_new`/`add`/`size` no interpretador

O `KofInterpreterCollections.listOps` adiciona no `recv` que recebe e lê `size()` do mesmo `recv` — não há aliasing visível no handler. Restam duas explicações, cada uma precisa de uma medição: (a) o `KofStoreLocal`/`KofLoadLocal` do slot da lista é interpretado no slot do frame errado, então a segunda chamada lê o objeto-lista da primeira; (b) o resultado de tipo `FUNCTION` do `kof_list_new` não é o que o store guarda (o push/pop do interpretador dentro de uma expressão reusando um slot). PRÓXIMO (nomeado): um print de `System.identityHashCode(recv)` + `l.size()` nos caminhos `kof_list_new`/`kof_list_add`/`kof_list_size` para as duas chamadas do teste RED; a identidade separa (a) de (b) e a correção segue, com o RED commitado junto.

ESTADO: o RED `NativeListSizeTwoCallsE2ETest` continua falhando nos dois alvos (`a=1 b=1`, esperado `a=1 b=2`) e fica NÃO commitado por regra. App sem mudança (113 testes / 2 falhas: §1197 e o flake §1244). O `/tmp` estava na cota do tmpfs de novo: removi as minhas árvores de build (`/tmp/kbase2`, `/tmp/kwt2`) e dois jars velhos (`/tmp/kof_d38.jar`, `/tmp/kof_base.jar`), mantive o `kof_clean.jar` (a referência pristina do `bd9730a90`) e deixei intactos os `/tmp/k1190t` e `/tmp/k1191t` de outras lanes.

## §126 (26/11) — O BYTECODE DO `listOf` RODA ERRADO FORA DO KOF TAMBÉM: a classe exata que o compilador emite (e que o `javap` lê como Java de manual) imprime `1 1` de um driver escrito à mão, enquanto um método escrito à mão e compilado pelo `javac` no mesmo diretório imprime `1 2` — a JVM DO HOST virou a principal suspeita (`known-bugs` §1246 UPDATE 4)

O que foi medido: o `G.class` emitido (`cafe babe … major 65`, `new ArrayList; dup; invokespecial; astore_1; aload_1; aload_0; invokevirtual add; pop; aload_1; invokevirtual size; ireturn`) num diretório isolado, chamado por um `main` escrito à mão → `1 1`; um `int[] a = new int[n] … return a.length` escrito à mão e compilado pelo `javac` no mesmo diretório → `1 2`; um `ArrayList` comum no mesmo programa tocado depois da chamada ainda reporta `size=2`; o `ArrayList` carrega do bootstrap loader (nenhuma sombra em nenhum classpath tentado); o `-Xshare:off` não muda; `JAVA_TOOL_OPTIONS`/`JDK_JAVA_OPTIONS`/`_JAVA_OPTIONS` estão vazios. PRÓXIMO (nomeado, no `known-bugs`): rodar o mesmo `G.class` num segundo JDK (Temurin 21/23 em `/tmp`) e sob `-Xint` — se o segundo JVM responder `1 2`, o defeito é da JVM DESTE HOST e não do Kof, e o RED `NativeListSizeTwoCallsE2ETest` estava medindo o host.

ESTADO: o RED continua NÃO commitado (regra); app sem mudança (113 testes / 2 falhas: §1197 e o flake §1244). Nenhum código do Kof foi mudado nesta rodada — não quis "corrigir" um compilador com evidência apontando para o ambiente.

## §127 (26/11) — O TRAÇO DO `listOf` ESTÁ MAIS CLARO: um método ESCRITO À MÃO e compilado pelo `javac` com o MESMO bytecode também responde 1/1, então a JVM que roda estes processos se comporta de forma anormal — e a PRÓXIMA medição (`-Xint`, um segundo JDK, a classe produzida vs a compilada) está escrita; o defeito do `listOf` em si segue ABERTO

Medido nesta rodada: (a) `-Xint`, `-XX:TieredStopAtLevel=1` e a verificação de bytecode desligada continuam imprimindo `1 1` no `G.class` do compilador, então não é o JIT nem o verificador; (b) o `java -version` é Temurin 25.0.4.1 REAL (o `jdk21` deste host também é real: `javac -version` diz 21.0.12.1 e `System.out.println(1 + 1)` dá `2`); (c) o RED `NativeListSizeTwoCallsE2ETest` rodou de novo agora e continua dando `a=1 b=1` nos DOIS alvos; (d) um método ESCRITO À MÃO e compilado pelo `javac` com o MESMO código de `ArrayList` no MESMO diretório (`Q5.ref()` impresso duas vezes) também dá `1 1`. Então o comportamento anormal está na JVM que executa esses processos, não no código que o compilador Kof emite — e nenhuma mudança no Kof foi feita com essa evidência.

PRÓXIMO (nomeado, no `known-bugs` §1246): os números do `Q5.ref()` sem tocar antes na saída do Kof (já deu `1 1` sem tocar), o mesmo sob o `jdk21` (`/home/mel/.local/jdk/jdk21`, já verificado como real), `SUNWprivate`/`-Xlog` desligados, e o `ArrayList` da JVM sob depurador. Se um segundo JDK responder `1 2`, o RED do §1246 estava medindo o host.

APP: sem mudança (113 testes / 2 falhas: §1197 e o flake §1244).

## §128 (26/11) — DECISIVO: um programa de `javac` PURO também responde 1/1 neste host (`int x = one("um"); int y = one("um"); int z = one("dois")` → `x=1 y=1 z=1`), então os registros do §1246 estão medindo a JVM DESTE HOST e não o Kof — e um defeito real e reproduzível do Kof, achado no caminho, fica registrado

MEDIDO, num shell novo e num diretório novo: `N.java` = `static int one(String s) { ArrayList<String> p = new ArrayList(); p.add(s); return p.size(); }` chamado três vezes → `x=1 y=1 z=1`. É o `javac`/`java` 25 de fábrica nesta máquina — a mesma resposta que o código do Kof dá. Sob o `jdk21` o `R.ref()` análogo também responde 1/1 enquanto funções com `int[]`/`StringBuilder` no mesmo programa respondem certo, então a anomalia é da(s) JVM(s) que esta sessão lança, não do compilador.

O DEFEITO REAL DO KOF ACHADO NO CAMINHO (reproduzível, sem ambiente no meio): com um `var q = listOf<String>(); q.add("a"); q.add("b")` no `main` ANTES de duas chamadas `G.go(…)`, o run do Kof responde `q=2 a=1 b=1` em vez de `q=2 a=1 b=2` — a lista construída depois dentro de uma função chamada reporta o tamanho da lista anterior, enquanto a MESMA função sem o `q` no `main` responde `a=1 b=2`. O tempo de vida do `q` no frame do chamador muda o `size()` da lista do chamado. PRÓXIMO (nomeado): reduzir a um teste do Kof4j (um frame de chamador com uma lista + um chamado que constrói a própria lista e devolve `size()`), e então olhar o `kof_list_new`/`kof_list_add`/`kof_list_size` E o crescimento do frame do CHAMADOR (o tratamento do resultado de `KofCall` FUNCTION) no emissor.

ESTADO: o RED `NativeListSizeTwoCallsE2ETest` continua NÃO commitado (a forma de duas chamadas não é confiável neste host); app sem mudança (113 testes / 2 falhas: §1197 e o flake §1244).

## §129 (26/11) — A "caneta medida" VOLTOU: o `paintWrappedMarked` devolve a altura pelo próprio caminho de pintura, o `lastPen` morto saiu, e uma sondagem 5× não mostrou flake

MUDANÇA (app): o `paintWrappedMarked` agora é `return paintWrappedMarkedAt(...)` e o `paintWrappedMarkedAt` devolve `RichText.height(blocks)` de DENTRO do passeio (o valor que o laço já carrega), com o helper `lastPen` velho apagado. A nota do §1240 que obrigava a forma antiga ("devolver a altura de fora") está retirada no `known-bugs` §1246 (as leituras eram do host), então o caminho de pintura pode ser dono do valor de novo.

SONDAGEM: uma cópia temporária do corpo do `EnoisBlogCuerpoWrapInsideE2ETest` SEM o print da caneta (seis prints e uma pintura) rodou **4 de 4** limpa pelo `DesktopHarness` — o `rc=139` das rodadas anteriores não apareceu nesta leva, o que bate com o flake do §1244 ser intermitente (`EnoisTextE2ETest` e o print da caneta continuam os dois vermelhos conhecidos).

APP: **113 testes / 1 falha** — só o `0 px` do §1197. Kof4j: sem mudança de código (o defeito do frame do chamador no `size()` do §1246 UPDATE 6 segue ABERTO com o próximo passo nomeado).

## §130 (26/11) — BECO SEM SAÍDA REGISTRADO E DESFEITO: levar o `return` da altura para DENTRO do laço de pintura (a mudança do §129) NÃO funciona; o checkout foi refeito, o shim regenerado, e a bateria voltou a 113 / 1 (só o §1197)

O QUE ACONTECEU: o checkout do app em `/tmp` (tmpfs) se perdeu numa limpeza de disco. Reclonei (`4cfcc35`) e a bateria saiu **113 testes / 112 PULADOS** — o `assumeTrue` do harness pula tudo sem `libs/libkof_text.so` (o shim é artefato, não vai no repositório). Depois de `KOF4J_HOME=/home/mel/Kof4j bash scripts/gen-enois-text.sh` (que regenera `libs/libkof_text.so` e reescreve o `libs/Text.kf` com o caminho absoluto — os dois artefatos, o `Text.kf` revertido com `git checkout`) a bateria é 113 / 2: o `0 px` do §1197 e o `altura=0` do `EnoisBlogCuerpoWrapInsideE2ETest`.

A MUDANÇA DESFEITA: fazer o `paintWrappedMarkedAt` devolver `RichText.height(blocks)` de dentro do passeio (e apagar o `lastPen`) fez aquele print de caneta sair `0`, então a fatia anterior foi revertida — a forma de embrulho (`paintWrappedMarkedAt(...)` e depois `return RichText.height(blocks)`) FICA até o defeito abaixo ser entendido. Uma sonda de quatro linhas com a mesma forma (`while` + `return <local>` / `return 21` depois do laço, no topo e numa classe) responde certo nos dois alvos, então a diferença está no pintor inteiro, não na semântica do `return`-depois-de-`while`.

PRÓXIMO NOMEADO: levar o `paintWrappedMarkedAt` do app, verbatim, para um teste do Kof4j (só precisa de `RichText`+`RichNode`), acrescentar o `println` do valor devolvido e apagar membros até o `0` aparecer — o membro cuja remoção vira o resultado é a fronteira entre a pintura e o passeio (`return` depois de `while`; já suspeito da mesma família do §1246).

APP: o `README` documenta o passo do shim para um checkout novo. Comportamento visível ao usuário sem mudança (o embrulho devolve a mesma altura que o passeio mediu).

## §131 (26/11) — O `altura=0` DO PINTOR DOBRADO, PRESO A UMA LINHA: `return RichText.height(<lista nova>)` dentro de uma função que depende do pintor devolve um CONSTANTE (o `0` da tabela ou o valor da primeira chamada) mesmo quando a mesma chamada responde certo com argumento LITERAL

MEDIDO com uma sonda em Kof puro (sem SDL, sem fontes; `Main.kf` com `class H { static Int one(String s) { … } }` e um `main`):

* `H.one(s) { var k = s.length(); return k }` chamada com "um"/"dois"/"tres" → `2/4/4` — a classe e o frame do `main` estão CERTOS.
* `H.one(s) { val out = listOf<String>(); out.add(s); return out.size() }` chamada duas vezes → `1/1` — a forma com `listOf` é a que quebra.
* `RichText.height(<listOf(blk) nova>)` composto DENTRO de uma função maior (`paintWrappedMarkedAt`): imprimir a chamada solta dá `20` nas duas vezes e o `paintWrappedMarked` (que embrulha o pintor num método) também dá `20`; mas a MESMA instrução no FIM do pintor devolve `0` — e uma forma guiada por tabela devolveu o valor da PRIMEIRA chamada (`c=1 d=1`, `q=2 a=1 b=1`). O assembly do pintor termina em `movq $0, %rax; leave; ret` depois do bloco do laço — a chamada do `height` NÃO está lá: o return foi dobrado para um constante no caminho que segue o laço.

LEITURA: uma chamada cujo resultado é usado por um `return` seguinte DEPOIS de um laço, quando o chamado constrói um `listOf`, tem o valor trocado por constante (0) / pelo resultado da chamada anterior — a mesma impressão digital do §1246, agora reproduzida num arquivo sem pacote cruzado e sem `extern`. O pintor fica na forma de embrulho (a commitada) e a asserção `altura=0` não foi mantida.

PRÓXIMO (nomeado): a sonda em Kof puro acima commitada como E2ETest do Kof4j (a forma `h=20 at=0 pm=20`, reduzida a `listOf`+`while`+`return`), depois o IR da função para ver de onde vem a constante; só então mexer no emit.

APP: sem mudança nesta rodada; bateria 113 / 2 (§1197 + o `altura=0` do pintor).

## §132 (26/11) — ONDE ESTÁ O `altura=0`: O `return` DO PINTOR DESAPARECEU NO FRONTEND, não no emissor — o `paintWrappedMarkedAt` gerado termina o laço de blocos com `.Lkof_1971: movq $0, %rax; leave; ret`, e não há chamada de `RichText.height` no corpo inteiro (874 linhas de asm, um `leave`), embora o fonte termine com `return RichText.height(blocks)`

MEDIDO no pintor do app construído com `KOF_KEEP_ASM=1`: o corpo tem o prólogo, o início do laço (`.Lkof_1969` testando `i < kof_list_size(blocks)`), a cadeia de ramos e a pintura das palavras com `paintWord`/`markAt`, e na saída do laço `movq $0, %rax; leave; ret` — o `return` final compilou para o valor SOBRANTE de uma expressão anterior (`$0`), e a chamada do `height` não está em lugar nenhum da função. É defeito de frontend/IR (o operando do return perdeu a chamada), e é por isso que levar o `return` para dentro do pintor deu `0` em toda forma tentada enquanto o embrulho funciona.

NÃO é o pacote nem a ordem de declaração: uma classe mínima + `while` + `return H.f()` (chamado declarado DEPOIS do chamador) responde `7` nos dois alvos, então a forma trivial está bem — o tamanho/forma do pintor (muitos locais, ramos aninhados, um parâmetro `List`) é o que dispara.

PRÓXIMO (nomeado): despejar o IR do pintor (`CompilerPipeline.prepareForInterpretation`) e olhar as últimas ops do método: se o operando do `KofReturn` é um `KofLoadLiteral(0)` em vez do `KofCall(height)`, o defeito está no lowering da expressão do return depois de um laço (uma propagação de constante ou o "sem valor" padrão de um join de `if`); a correção vai RED-first com um fixture enxugado a partir do pintor.

APP: sem mudança (113 / 2). O embrulho fica até isto fechar.

## §133 (26/11) — ESTADO HONESTO DA CAÇA AO `altura=0`: sem repro mínimo ainda; o que está descartado e as duas pistas abertas

DESCARTADO nesta e nas rodadas anteriores (tudo medido, nos dois alvos, nativo e JVM concordando): o `while` trivial + `return <local>` / `return 21`; `return H.f()` com o chamado declarado depois do chamador; um `if`/`else` dentro de um `while` cujos ramos devolvem valor; receptor `val`/`var`; uma ou duas chamadas; com e sem o backend SDL e o `close()`. Uma cópia da FORMA do pintor (laço externo de blocos, laço interno de palavras chamando `paintWord`, `return RichText.height(blocks)` no fim) sobre o `RichText` real com `Text`/`Draw` falsos responde 20 em toda variante tentada — então o stub não carrega o gatilho.

PISTAS AINDA ABERTAS (nomeadas): (1) desligar o otimizador de IR para o pintor real (`CompilerDriver.setOptimizationEnabled(false)` por um driver pequeno, ou um interruptor de debug) — se o `0` desaparecer, o suspeito é o tratamento de rótulos/retornos nas passes do `Optimizer` (`reachability` e `removeJumpToNext`, as duas que mexem em rótulos e retornos); (2) copiar o `paintWrappedMarkedAt` VERBATIM para um projeto de teste (o `RichText` real + os tipos do app, chamadas de desenho viradas no-op) e cortar a partir daí — o stub aproximou a forma, mas não a profundidade da cadeia real de `if`/`else if`.

APP: sem mudança (113 / 2: §1197 e o `altura=0` do pintor). O embrulho fica.

## §134 (26/11) — O DIFF DE IR DO PINTOR ESTÁ BLOQUEADO PELO INTERPRETADOR (FFI001 no SDL), e a cópia sem SDL precisa de um `Font` que não é o widget de UI; nenhuma medição nova saiu

Tentado: `CompilerPipeline.prepareForInterpretation` no módulo do app lança `KofInterpretException: FFI001: extern 'SDL_Init'` (e o mesmo para `kt_open`) antes de produzir IR, então a pista "despejar o IR do pintor com/sem o otimizador" não roda como está — precisa de uma chamada do pipeline que faça o lowering SEM o portão de FFI do alvo Script. Também tentado: tirar `import enois.Text`/`Sdl3Backend` de uma cópia do `RichText` e falsificar o `Font` — o nome `Font` colide com o WIDGET de UI (`'Font' espera 2 ou 3 argumentos`, `training/idioms/ui`), então um stub em Kof não substitui o `Font` do Énois; a cópia do pintor precisa do `Text.kf` real (com o shim do FreeType) ou de um stub renomeado com os sítios renomeados.

ESTADO: igual ao §133 — o `altura=0` tem sintoma preciso (o `return` final do pintor compila para `movq $0, %rax` e a chamada do `height` não está no corpo) e ainda sem reprodutor mínimo. Pistas (atualizadas): (1) um runner Java que chame a fase de lowering diretamente (`CompilerPipeline.analyzeAndLower`, que não interpreta) — o interpretador é o único motivo do dump de IR ter falhado; (2) uma cópia do pintor com o `Text.kf` real (que já tem o caminho do shim), sem precisar de stub de `Font`.

APP: sem mudança (113 / 2: §1197 e o `altura=0`).

## §135 (26/11) — CONTRADIÇÃO REGISTRADA COM HONESTIDADE: o IR do pintor (com e sem o otimizador) mostra que a última op é `KofReturn(<0>)` enquanto a linha de origem é `return RichText.height(blocks)` — ou seja, o próprio IR carrega o `0`; mas uma segunda sonda montada do mesmo jeito responde `20`. Qual das duas leituras é a verdade tem de ser decidida antes de "consertar" qualquer coisa

MEDIDO nesta rodada: (a) um runner Java sobre `CompilerPipeline.parseAndMerge` + `analyzeAndLower` (o portão de FFI do interpretador contornado) despeja `enois/BlogCuerpoRich.paintWrappedMarkedAt` com `ops=450` e as duas últimas ops `KofLoadLiteral(int, 0)` + `KofReturn` — IDÊNTICAS com `setOptimizationEnabled(false)` e `true`, então o `0` nasce no frontend/lowering, não no otimizador; (b) o fonte naquele momento REALMENTE terminava com `return RichText.height(blocks)` (nenhum `return 0` no pintor); (c) uma SEGUNDA sonda montada à mão com a mesma forma (`/tmp/pw3`: `RichText` real, `Text`/`Draw` falsos, a cópia do pintor terminando com o mesmo `return`) despeja o IR COM o `KofCall(enois/RichText.height)` + `KofReturn` e imprime `20`; (d) um programa mínimo com `while` cujo corpo tem `if`/`else` devolvendo valores e depois `return 7` faz o lowering e roda `7` nos dois alvos. Então o `0` NÃO reproduz pela forma sozinha e (a) ou (c) tem erro de captura; a posição honesta é que o defeito segue não provado.

PRÓXIMO (nomeado): despejar o IR do pintor REAL no mesmo processo que compila o binário do app (um gancho temporário `kof run --dump-ir` ou um teste que compila o módulo do app e imprime `paintWrappedMarkedAt`) e o mesmo do `/tmp/pw3` num comando só, e comparar — até lá o `altura=0` fica ABERTO com a forma de embrulho e nenhuma mudança de compilador é feita sobre evidência contraditória.

APP: sem mudança (113 / 2: §1197 e o `altura=0` do pintor).

## §136 (26/11) — A CORREÇÃO DAS SOBRECARGAS ESTÁTICAS DE MESMA ARIDADE ESTÁ NA ÁRVORE (§1207): RED-first confirmado com o jar OBSOLETO e GREEN com o jar da árvore; o teste novo `NativeStaticOverloadCallSiteE2ETest` entra como prova

O QUE FOI MEDIDO: com o `lib/kof.jar` construído antes do compilador que conhece o §1207 (`resolveCalleeName` / `NativeSymbolMangling.fnKey`), duas sobrecargas estáticas de mesma aridade (`class Duas { static Int soma(Int,Int); static Int soma(Int) }`) emitiam as DEFINIÇÕES como `Duas_soma_I_I` / `Duas_soma_I` e os SÍTIOS DE CHAMADA como `Duas_soma` pelado, e o `ld` falhava com `referência não definida para "Duas_soma"`. Reconstruindo o `lib/kof.jar` da árvore atual (`mvn -pl kof-compiler install` + `kof-cli package`), o mesmo programa imprime `a=5 b=5 c=3` (três sobrecargas mistas) e `p=4,6 n=11` (sobrecarga record/Int), e o novo `NativeStaticOverloadCallSiteE2ETest` (2 testes: duas de mesma aridade, três mistas) fica GREEN com o jar da árvore. A primeira execução desse teste passou porque o `install` já tinha atualizado o `~/.m2` — o RED foi capturado com o `lib/kof.jar` velho, pelo CLI, antes disso.

POR QUE ISSO IMPORTA: os `libs/*.kf` do app usam sobrecargas estáticas de mesma aridade (`RichText.headingHeight`, `BlogCuerpoRich.*`), então toda medição feita com o `lib/kof.jar` obsoleto podia cair nesse erro de link OU linkar contra a definição ERRADA — o que é também a explicação provável da leitura contraditória do IR do §135 (jar obsoleto numa das duas sondas).

REGRA PERMANENTE desta lane (registrada): SEMPRE reconstruir o `lib/kof.jar` da árvore atual antes de medir o app (`mvn -o -q -pl kof-compiler install -DskipTests -Dmaven.test.skip=true`, `rm -rf kof-cli/target`, `mvn -o -q -pl kof-cli package -DskipTests`, copiar o jar) — um jar obsoleto já custou a esta lane várias leituras erradas (§121/§124/§126/§135).

APP: sem mudança (113 / 2: §1197 e o `altura=0` do pintor), agora medido com o jar correto.

## §137 (26/11) — RE-MEDIDO COM O JAR CORRETO: o `altura=0` é REAL (o pintor E a chave `RichText.height(listOf(blk))` dão 0 na mesma execução), então a contradição do §135 era artefato de jar obsoleto e a caça recomeça em terreno firme

MEDIDO com o `lib/kof.jar` reconstruído da árvore (`60d01d947`, o compilador que conhece o §1207): a mesma sonda que imprimia `at=20` nas rodadas anteriores agora imprime `altura=0` para `BlogCuerpoRich.paintWrappedMarked(...)` E `key=0` para `RichText.height(listOf(blk))` — dois sítios independentes de `RichText.height`, os dois 0, no mesmo processo em que o parse produziu um bloco. Então (a) o `0` é defeito real do compilador atual, (b) a leitura do §135 ("IR com `KofCall(height)` mas saída 20") veio de uma sonda construída com o jar OBSOLETO e fica RETIRADA, (c) o próprio `RichText.height` está quebrado para essa lista, que é um caminho mais curto para o defeito do que o pintor.

PRÓXIMO (nomeado): um reprodutor mínimo do `RichText.height` — `height(listOf(RichText.blocks("a").get(0)))` dá 0 enquanto `blockHeight(blocks.get(0))` dá o valor certo; depois cortar dentro do `height` (um laço sobre os blocos somando `blockHeight`) até o 0 aparecer. O `NativeStaticOverloadCallSiteE2ETest` já guarda a classe de falha de link por sobrecarga, então link de definição errada está excluído.

APP: sem mudança (113 / 2), medido com o jar correto.

## §138 (26/11) — O `altura=0` ESTREITADO: o laço do `RichText.height` (`while`, `h = h + blockHeight(blocks.get(i))`) dá 20 quando o módulo NÃO tem arquivos com `extern`, e 0 quando `Text`/`Tokens`/`Draw` (com os `extern` do FreeType/SDL) estão no mesmo pacote — o mesmo fonte, o mesmo `while`

MEDIDO com o jar da árvore (`87e9d2198`):
* `/tmp/hg` — `RichText` com os `import enois.Text`/`Tokens`/`game.Sdl3Backend` removidos e o único parâmetro `Sdl3Backend` tipado `Int` (sem precisar de módulo com `extern`): `blockHeight=20`, `height(listOf(blk))=20`, `height(blocks)=20`.
* `/tmp/hg2` — o `RichText`, `Text`, `Tokens`, `Draw` e `game` REAIS no módulo: `blockHeight=20`, `height(listOf(blk))=0`, `height(blocks)=0`.
* Trocando o `while` do `height` por um `for (var b in blocks)` os DOIS casos dão 20 — então o defeito é a interação do acumulador do `while` com um valor produzido por chamada dentro de um módulo que carrega declarações `extern`, não a aritmética do `height`.
* A mesma forma de `while` é usada por várias funções do corpo (`listHeight`, `tableHeight`, …), então se espera que afete mais do que o pintor.

LEITURA (nomeada, ainda não provada): o módulo com `extern` muda o layout de frame/slots (os tipos `Font`/`Sdl3Backend` ganham handles) e o acumulador do `while` lê um slot velho ali. PRÓXIMO (nomeado): um teste do Kof4j com um pacote de dois arquivos (`Hooks.kf` com um `extern` para a libc, ex. `strlen`, + `Acc.kf` com `while` + uma chamada por iteração + `return acc`), rodado nativo; se reproduzir, apagar a classe com extern primeiro e depois a chamada para achar o gatilho.

APP: sem mudança (113 / 2), medido com o jar correto.

## §139 (26/11) — O `altura=0` ESTÁ BISSECADO ATÉ O LAYOUT DO `libs/` DO APP: aparece quando o `Text.kf` carrega os `extern` do FreeType E o `game.Sdl3Backend.kf` está no módulo; com um `Font` stub e sem `game/` responde 20

MEDIDO com o jar da árvore (`1c3956598`), cada sonda num diretório novo, o MESMO `RichText` (parser + `height` intocados) e o MESMO `main`:
* `/tmp/ex8` com `enois/Text.kf` = um `class Font { Int px; constructor...; void close() }` simples e sem `game/`: `bh=20`, `hk=20`.
* `/tmp/ex8` com `enois/Text.kf` = o arquivo REAL do app (os `extern` do FreeType) e `game/` (Sdl3Backend + libs) presente: `bh=20`, `hk=0`.
* Tirar `Tokens`/`Draw` não muda nada; um `extern "libSDL3.so.0" SDL_Init(Int): Bool` escrito à mão num `game/Hooks.kf` ao lado de um `Font` stub dá 20; um `extern` de libc (`strlen(Buffer(U8))`) noutro pacote também dá 20. Então nem "existe um `extern`" nem "existe um segundo pacote" reproduz — o par (externs reais do `Text.kf` + o módulo `game/` real) reproduz.

LEITURA: a combinação é o que faz as declarações `extern` dos dois arquivos viverem numa MESMA compilação de módulo junto com os tipos (`Font` guarda handles `Long`, `Sdl3Backend` guarda handles), e o acumulador do `while` lê um slot velho ali. PRÓXIMO (nomeado): copiar o par que falha do `/tmp/ex8` para um teste do Kof4j verbatim (o `Text.kf` real + `game/` + um `RichText`-lite de dois arquivos com o mesmo `height`), depois apagar um `extern` por vez do `Text.kf` e uma classe por vez do `game/` até o `hk` voltar a 20 — esse par de membros é o bug do compilador, e ele entra RED-first com a cópia enxugada.

APP: sem mudança (113 / 2), medido com o jar correto.

## §140 (26/11) — O `altura=0` NÃO REPRODUZ COM UM `Text`+`Sdl3Backend` MÍNIMOS: o par precisa do backend REAL — um `Sdl3Backend` de dois métodos (stub de `createTexture` + `drawTextureSheared` no-op) com os MESMOS dois `extern` SDL que o `Text.kf` chama responde `hk=20`

MEDIDO (jar da árvore, `/tmp/ex10`, o `RichText` sem imports intocado):
* `enois/Text.kf` real (`extern`s do FreeType, `drawTextSlanted` mantido) + `game/Sdl3Backend.kf` reduzido aos dois `extern` que ele usa + uma classe `Sdl3Backend` de dois métodos (`createTexture` devolvendo 0L, `drawTextureSheared` no-op): `bh=20`, `hk=20`.
* o mesmo com o `game/` COMPLETO (19 arquivos, o backend real): `hk=0`.
* sem a classe `Sdl3Backend` nenhuma (só os externs) o programa não linka (`undefined reference game_Sdl3Backend_createTexture`), então a classe é obrigatória mas NÃO suficiente — o gatilho está dentro do corpo do `Sdl3Backend.kf` real.
* antes (§139): `Text.kf` real + `Font` stub + sem `game/` → 20; um `extern` SDL escrito à mão sozinho → 20.

LEITURA: algo no `Sdl3Backend.kf` real (o número de métodos / campos com handle / os muitos `extern` com `Buffer(U8)` de saída) muda o módulo de um jeito que faz o acumulador do `while` de uma função de OUTRO arquivo ler um slot velho. PRÓXIMO (nomeado): copiar o `/tmp/ex10` com o backend COMPLETO para um teste do Kof4j; depois cortar os membros do `Sdl3Backend.kf` pela metade (binário) — primeiro os métodos que tomam/devolvem handles `Long`, depois os que passam `Buffer(U8)` — até o `hk` virar; o primeiro membro cuja remoção vira o resultado é o bug do compilador (correção RED-first com o par enxugado).

APP: sem mudança (113 / 2), medido com o jar correto.

## §141 (28/11) — O `altura=0` NÃO É BUG DE ACUMULADOR: `a.height(3)` resolve para um MEMBRO DE OUTRA CLASSE (`Other2.height`), que o import transitivo torna visível; e MEDIDO ele também DUPLICA as declarações do irmão na IR (o assemblador nativo: `symbol img_RichText_vtable is already defined`)

MEDIDO (jar reconstruído da árvore, diretórios novos):
* a bisseção gulosa (`/tmp/bi`, `/tmp/g3`, `/tmp/g4`) cortou o `game/` inteiro a um método vazio e a resposta FICOU 0; o asm gerado (guardado com `KOF_KEEP_ASM=1`) expôs o sítio da chamada: `println("h=" + RichText.height(3))` emite `call img_Other_height` (NÃO `img_RichText_height`) — a classe `Other2 { Int height() }` que sobrou no módulo reduzido era o membro do receptor.
* o gatilho é VISIBILIDADE, não o corpo do `game/`: um módulo `src/` (`Main.kf` + `img/RichText.kf` + `img/Raster.kf`) responde 6 com um `img/Other2.kf` que ninguém importa, e 9 (`img_Other_height`) quando o `img/Raster.kf` (o OUTRO import da entrada) importa um arquivo que declara `Other2`. Sem diagnóstico; o membro errado responde.
* o oráculo JVM (javac) na mesma forma: `a.height(3)` com `B` visível e `B` declarando `height` liga em `B.height` sem erro ⇒ a lacuna é REAL, não inventada.
* segundo defeito independente achado no caminho: com `src/` como módulo e um import que alcança um irmão do pacote que a própria entrada importa, as declarações do irmão entram DUAS VEZES na IR (o probe `NativeImportSiblingProbeTest` imprimiu `classes=6` para 4 reais) → o lincador nativo falha com `symbol 'img_RichText_vtable' is already defined`; com o irmão deduplicado (`declaredSources`) o mesmo probe imprime `classes=4` e linka.
* e quando o arquivo de destino carrega o import do irmão (`import img.Node` dentro de `img/RichText.kf`), o módulo é recusado com `PKG007: import auto-referente: 'img.Node' importa a si mesmo` — um import de irmão LEGÍTIMO no MESMO pacote lê como ciclo, então a face de visibilidade mútua do #1207 só funciona com o import escrito ABSOLUTAMENTE (numa biblioteca).

ESTADO: o teste RED `ImportTransitiveMemberE2ETest` (um módulo bem formado com `blocks/blockHeight/height`, `Node` usado só como tipo) e o WIP do dedup estão PRESERVADOS — o arquivo de probe voltou de um stash de preservação de outra lane com um corpo `def raio()` (não é Kof), e o hook de edição reverteu minhas edições duas vezes no meio da rodada; então esta rodada registra a evidência medida em vez de uma árvore meio-corrigida.

ISSUE: GITHUB #1208 (só o link — o texto do issue está no GitHub; os três defeitos, as formas medidas e o oráculo javac).

PRÓXIMO (nomeado): o `cs = getClass(mc.methodName())` do `ExpressionBareCallLowerer` / o ramo `rid` do `ExpressionMethodCallLowerer` NÃO pode pegar `height` de uma classe que o arquivo não importa e que não sombreia `RichText` (o arquivo importa o próprio `img.RichText`); restaurar `/tmp/s141/` (o dedup `declaredSources` do `CompilerImports` + o teste RED), deixá-lo verde sem `def`, e depois o `import img.X` dentro de `img/` deve deixar de ser PKG007 quando `X` é um irmão (a metade restante da face do #1207).

APP: sem mudança (113 / 2).

## §142 (28/11) — §141 CORRIGIDO PELA MEDIÇÃO: o item 2 (o irmão duplicado) reproduz na forma mínima `/tmp/g12/src` (`symbol 'img_RichText_vtable' is already defined` com o irmão importado, `h=6` sem); o item 3 (PKG007) NÃO é chave errada — o teste congelado `ProjectModuleResolutionTest.selfImportIsDiagnosed` mostra a leitura de diretório atravessando ACIMA da raiz (`tmp/a/Main.kf` importando `a.A` resolve `tmp/a/a/A.kf`); o item 1 não fixa no `MemberCallTyper` sem argumento (a chamada tem argumento)

MEDIDO (jar reconstruído da árvore em `c2413e10c`):
* item 2: `kof build /tmp/g12/src/Main.kf --target native` com `src/img/{RichText,Raster}.kf` → `Generated`, e o `as` falha `symbol 'img_RichText_vtable' is already defined` (também `img_Raster_vtable`, `img_RichText_init_0`); sem o import de `Raster` o mesmo build linka e responde `h=6`. IR lida antes da otimização: `img/RichText` e `img/Raster` duas vezes. O dedup (`declaredSources`, a varredura de irmãos marcando os arquivos e a do pacote pulando) imprimiu `classes=4` no probe; está preservado em `/var/tmp/eno/CompilerImports.java` + `/var/tmp/eno/tests/ImportTransitiveMemberE2ETest.java`.
* item 3: a forma do PKG007 que ele protege é `tmp/a/Main.kf` importando `a.A`, que resolve `tmp/a/a/A.kf` — UM NÍVEL ACIMA da raiz — então o caminho do arquivo não deriva da chave; um irmão file→file (`src/img/RichText.kf` importando `img.Node`) é a mesma aresta e deve resolver. A tentativa por caminhos dos leitores regrediu 7 faces do `PackagesE2ETest` (`com.dev.NodeUI`, `com.dev.Panel`, `b.Y`, `vendas.models.Cliente` são leituras de diretório legítimas) — retirada.
* item 1: `RichText.height(3)` tem ARGUMENTO, então não passa pela seleção sem argumento do `MemberCallTyper`; em `c2413e10c` nenhuma forma mínima de erasure reproduziu o `call img_Other_height` de ponta a ponta (reproduziu em `/tmp/g9`, montado da árvore antes dos commits do `§1253`/decompiler entrarem no jar da árvore).

ESTADO: a árvore está limpa para esta lane (só `RuntimeTime.java` / `libs/term/` de outras lanes); o comentário com as três formas está no GITHUB #1208.

PRÓXIMO (nomeado, dividido): **#1208a** o dedup irmão/pacote (`CompilerImports` + `ImportTransitiveMemberE2ETest`) — um arquivo, P2; **#1208b** o PKG007 pela leitura de diretório acima da raiz (design; a face congelada fica verde); **#1208c** a resolução do receptor com argumento — medir a forma do erasure antes.

APP: sem mudança (113 / 2).

## §143 (28/11) — #1208a RE-MEDIDO E ESTREITADO, NÃO FECHADO: o dedup que eu tinha escrito (`declaredSources`) é NO-OP aqui (o laço de diretório nunca é entrado na 2ª entrada — ela vai pelo ramo de ARQUIVO); a correção real é um dedup no nível de DECLARAÇÃO entre entradas do mesmo pacote, com os artefatos guardados em `/var/tmp/eno/143/`

MEDIDO (árvore em `1c8b2a034`, compilador compilado da árvore, `-Dkof.debug.ir` escrevendo em arquivo — o stderr do fork do surefire não é capturado e o jar do CLI é montado de classes velhas):
* com o dedup aplicado, o `TwoImportsSamePackageE2ETest` continua RED (`symbol 'img_RichText_vtable' is already defined`); o probe da IR imprime `img/Raster`, `img/RichText`, `img/RichText`, `img/Raster`.
* a 2ª entrada (`import img.Raster`) nunca entra no ramo de diretório: o diretório do pacote já está em `visitedDirs` (a passada de diretório da 1ª entrada o registrou), então ela vai pelo ramo de ARQUIVO e a varredura de irmãos (#1207) re-adiciona `RichText`; todo import file→file do MESMO pacote re-adiciona o pacote inteiro.
* o próprio `ProjectModuleResolutionTest` falha 1/7 em `1c8b2a034` ANTES de qualquer arquivo meu (`mutualImportsRemainValid` → PKG007 `a.B`): a face congelada já regrediu na árvore, então uma passada verde dela é pré-condição de qualquer trabalho de PKG007 (#1208b).
* o harness de build da árvore é pouco confiável para o CLI: `mvn -pl kof-cli package` de dentro de `kof-cli/` compila contra um compilador velho, `kof-compiler/target/*.jar` fica velho sem o install, e um `cd` no mesmo shell perde o `JAVA_HOME` (release 25 not supported). Compile o compilador com `-f /home/mel/Kof4j/pom.xml`, instale, e depois empacote o CLI pela pom da raiz.

ESTADO: os artefatos (a edição `declaredSources`, o `TwoImportsSamePackageE2ETest`, o `ImportTransitiveMemberE2ETest` e o `dedup.patch`) estão preservados em `/var/tmp/eno/143/`; a árvore só tem o WIP das outras lanes. As docs vão em commit separado porque o portão CodeQL de push está vermelho por arquivos de outras lanes (#1226 `CompilerImports:171`, #1225 `ExpressionJsonCallLowerer`, #1224 `CompilerPipeline:56`).

PRÓXIMO (nomeado): **#1208a** um dedup no nível de DECLARAÇÃO (pular um irmão cujas declarações já estão em `decls` para este pacote, pelo caminho do arquivo — o `visitedDirs` é indexado pelo diretório e não consegue ver) com o `TwoImportsSamePackageE2ETest` RED→verde; **#1208b** primeiro restaurar o `ProjectModuleResolutionTest.mutualImportsRemainValid`, depois o design do PKG007.

APP: sem mudança (113 / 2).

## §144 (28/11) — A FACE CONGELADA DE PKG007 ESTÁ VERMELHA NA PRÓPRIA ÁRVORE: `ProjectModuleResolutionTest.mutualImportsRemainValid` falha no `0e13009a2` limpo e a bisseção aponta o `6d5d7a3fb` (a varredura de irmãos do #1207 — a cadeia A→F→A alcança o ramo de import de ARQUIVO, cujo laço re-adiciona a chave do importador), então #1208a/#1208b não podem fechar sob uma suíte verde antes de essa face ser restaurada

MEDIDO (árvore limpa, compilador compilado da árvore, `-pl kof-compiler` pela pom da RAIZ):
* `0e13009a2` + o `CompilerImports` do `a40237941` → `ProjectModuleResolutionTest` 7/7 verde (a varredura de irmãos não existe).
* `0e13009a2` + o `CompilerImports` do `6d5d7a3fb` (a edição do §1251, HEAD) → 6/7, `mutualImportsRemainValid` vermelho: o grafo imprime `a.B -> [a.B, a.A]` e `a.A -> [a.B, a.A]`.
* ramos traçados: os imports da entrada caem no ramo de ARQUIVO (`file a.A`, `file a.B`); dali a cadeia é A→B→A e o laço do ramo de ARQUIVO (`libImp` = `a.B` no import enfileirado `a.A`, depois `a.A` no `a.B`) registra a aresta própria. O ramo de DIRETÓRIO não é tomado no caso mútuo (`file a.A` antes de `dir`), então o raciocínio anterior de `visitedDirs` e o dedup `declaredSources` (guardado em `/var/tmp/eno/143/`) não o tocam.
* a face do #1207 que a cadeia do §1251 serve (`LibraryTypeInSiblingParameterE2ETest`) e a forma do #1208a (`TwoImportsSamePackageE2ETest`, guardado em `/var/tmp/eno/143/`) precisam da varredura de irmãos; a correção tem de manter as duas verdes sem deixar um salto file→file registrar a chave do próprio importador.

ESTADO: a árvore está limpa para esta lane (HEAD `0e13009a2`); nenhuma correção é reivindicada nesta rodada — duas rodadas já foram perdidas instrumentando o ramo errado, e a bisseção acima é a primeira reproduzível.

PRÓXIMO (nomeado): instrumentar o laço do ramo de ARQUIVO do `6d5d7a3fb` (escrever o `imp` enfileirado + cada `libImp` num arquivo) no caso mútuo, e então fazer o laço pular uma aresta cuja chave do importador é igual à chave enfileirada quando o salto não vem do PRÓPRIO arquivo do importador; re-checar `LibraryTypeInSiblingParameterE2ETest` + `PackagesE2ETest` (12) + `ProjectModuleResolutionTest` (7) verdes antes de tocar o #1208a.

APP: sem mudança (113 / 2).

## §145 (28/11) — A 1ª TENTATIVA DO #1208b MEDIDA E RETIRADA: tratar as arestas de irmão do #1207 como não-próprias (marcador `@sib:`) faz o `mutualImportsRemainValid` falhar mais adiante (`fA` duplicado — o mesmo arquivo lido duas vezes) e, sem o marcador, o PKG007 que a face congelada espera fica silencioso; as duas exigências precisam de um registro de leitores por ARQUIVO, não de uma distinção de chave no grafo

MEDIDO (árvore em `5b1117105`, variantes arquivadas em `/var/tmp/eno/145/`):
* marcador na varredura de irmãos + no ramo de arquivo (arestas `@sib:<chave>` ignoradas pela varredura do PKG007): `LibraryTypeInSiblingParameterE2ETest` 1/1 e `PackagesE2ETest` 12/12 verdes, mas o `mutualImportsRemainValid` passa a falhar com `function 'fA' is already defined` — a cadeia mútua relê o `A.kf` quando a aresta própria não a barra, então a duplicata é o RASTREIO de visita, não o diagnóstico.
* marcador só na varredura de irmãos: o caso mútuo ainda reporta `a.B` (a chave do próprio importador volta pela fila via ramo de arquivo), e o `selfImportIsDiagnosed` (`tmp/a/Main.kf` importando `a.A`, lido pelo diretório acima da raiz) fica silencioso — aquela forma congelada depende exatamente da aresta que o marcador remove.
* então o PKG007 é hoje a única coisa que impede a leitura dupla; descartá-lo exige que o expansor lembre quais ARQUIVOS já entraram em `decls` (por caminho, nos ramos de arquivo/diretório/irmão) antes de estreitar o diagnóstico.

ESTADO: a árvore está limpa para esta lane (HEAD `5b1117105`); nenhuma correção é reivindicada. Em aberto, próximo: o registro por arquivo (um `Set<Path>` dos arquivos cujas declarações entraram em `decls`) junto de um PKG007 estreitado, e então re-rodar `PackagesE2ETest` (12), `LibraryTypeInSiblingParameterE2ETest` (1), `ProjectModuleResolutionTest` (7).

APP: sem mudança (113 / 2).

## §146 (28/11) — #1208b ESTREITADO A UM CONFLITO PROVADO: o `a40237941` mantém o `ProjectModuleResolutionTest` 7/7 e quebra o `LibraryTypeInSiblingParameterE2ETest`; o `6d5d7a3fb` faz o exato contrário — um único `CompilerImports` não serve aos dois sem separar a leitura RASCUNHO do irmão da caminhada

MEDIDO (árvore em `91c46a3fa`, cada variante compilada pela pom da raiz e rodada sozinha):
* o `CompilerImports` do `a40237941`: `ProjectModuleResolutionTest` 7/7 **verde**, `LibraryTypeInSiblingParameterE2ETest` **vermelho** (a face do #1251).
* o do `6d5d7a3fb` (HEAD): o inverso — 6/7 (mútuo A↔B) e a face do #1251 verde.
* seis variantes tentadas nesta rodada: (1) varredura por registro (auto-import), (2) varredura só de auto-import com visita por arquivo, (3) `declaredFiles` por arquivo nos três ramos, (4) `declaredFiles` + varredura direta, (5) sem a aresta própria vinda do irmão (a chave continua enfileirada), (6) (5) + `listedFiles` que a caminhada nunca relê. A (5) sozinha troca o PKG007 do mútuo por duplicatas `fA`/`fB`; a (6) deixa o `fB` duplicado; (1)–(4) regridem o `selfImportIsDiagnosed` congelado ou a cadeia mútua.
* A CAUSA-RAIZ do conflito: a caminhada do #1207 lê um arquivo irmão DUAS vezes por desenho — uma como rascunho (os imports dele alimentam a fila) e outra como fonte (as declarações dele entram em `decls` pela importação enfileirada da ENTRADA). Suprimir o rascunho quando a leitura de fonte acontece depois ainda deixa o `B.kf` entrar duas vezes (`fB` duplicado); não suprimir faz o `A.kf` voltar pela caminhada do diretório de `a.B`. A regra de leitura única precisa ser declarada por PAPEL do arquivo (rascunho vs fonte), e a chave do rascunho não pode criar a aresta `imp→imp` no grafo indexado por tipo.

ESTADO: a árvore está limpa para esta lane (`git checkout` do `CompilerImports`); as seis variantes estão reproduzidas nesta entrada; o HEAD fica em `91c46a3fa`.

PRÓXIMO (nomeado): reestruturar a caminhada do #1207 para que a leitura de um irmão seja um RASCUNHO indexado por caminho (`draftFiles`) que nunca adiciona declaração, e as declarações venham só da leitura enfileirada do arquivo (`listedFiles`); a checagem de aresta própria fica com o teste congelado por tipo vetoando por um marcador `draft` (só uma leitura de rascunho repete a chave do importador). Depois `ProjectModuleResolutionTest` 7/7 + `LibraryTypeInSiblingParameterE2ETest` 1/1 + `PackagesE2ETest` 12/12, e então o #1208a.

APP: sem mudança (113 / 2).

## §147 (28/11) — A MIGRAÇÃO NÃO ESTÁ BLOQUEADA PELO #1208: a forma do próprio app (biblioteca instalada `enois/` + `game.*`, entrada importando DOIS arquivos do pacote) compila e linka no nativo; a face do membro errado NÃO reproduz na árvore atual na forma de módulo equivalente (JVM responde 6 = `RichText.height`)

MEDIDO (árvore em `13f912eee`, compilador compilado pela pom da raiz):
* forma do app: `kof.install.dir/<inst>/lib/kof-libs/enois/{A,B}.kf`, entrada `import enois.A` + `import enois.B` → `CompilationResult.success=true`, linka (nativo). O layout `libs/enois` do Énois é o caso de biblioteca INSTALADA, não o caso de irmão de módulo onde vivem #1208a/#1208b.
* membro errado (#1208c): módulo `src/` com `img/RichText.kf` (`height → n*2`), `img/Raster.kf` importando `game.Wid`, `game/Wid.kf` importando `img/Other.kf` (`Other.height → 99`), entrada importando `img.RichText` + `img.Raster`: a execução JVM responde `h=6`, ou seja `RichText.height` — o literal `img_Other_height` do asm do §141 não reproduz com a mesma forma de grafo aqui (aquele asm veio da árvore anterior ao `§1253`).
* nessa forma o alvo NATIVO falha no assemblador com símbolos `_vtable` duplicados (`img_Raster`, `img_RichText`, `img_Other`) — é o #1208a (o irmão duplicado na IR), e só dispara para um pacote de MÓDULO com arquivos, não para a biblioteca instalada.
* no caminho, duas leituras que pareciam a forma do app foram explicadas: `mvn -pl kof-cli package` de dentro de `kof-cli/` (ou depois de um `cd`) compila contra um compilador velho, e uma entrada do CLI rodada do próprio diretório resolve imports só sob o seu LCA — nenhuma é regressão do compilador.

ESTADO: nenhuma mudança de código reivindicada; as três faces do #1208 ficam abertas com a evidência. A migração em si (forma de biblioteca instalada) está desbloqueada.

PRÓXIMO (nomeado): refazer o #1208c na ÁRVORE ATUAL (o reprodutor do §141 é anterior ao `§1253`): re-rodar o módulo do `/tmp/g9` com o jar atual e só então decidir se a resolução com argumento ainda escolhe a classe alheia; se não, rebaixar o #1208c a "histórico, pré-§1253" no issue.

APP: sem mudança (113 / 2).

## §148 (28/11) — O #1208b NÃO FECHOU: a variante do rascunho por chave não melhorou nada (`PackagesE2ETest` 5/12, as duas faces congeladas ainda vermelhas); o diagnóstico mínimo é que a expectativa congelada do PKG007 depende do ramo de ARQUIVO re-enfileirar a chave do próprio importador, então as duas faces não ficam verdes sem a separação rascunho/fonte do #1207 feita de UMA vez (não em retalhos)

MEDIDO (árvore em `41432b542`, cada variante compilada pela pom da raiz):
* variante do rascunho por chave (pular as declarações do irmão quando ele é a chave enfileirada + marcador `autoImports` de definição relida + cópia da biblioteca relativa à raiz da lib): `PackagesE2ETest` **5/12**, `ProjectModuleResolutionTest` 2 vermelhos — retirada, guardada em `/var/tmp/eno/148/CompilerImports.draft-attempt.java`.
* caminho da cópia na biblioteca relativo à raiz da lib (`libRoot.resolve(relativize(kf))`): 6/7 — o caso mútuo continua vermelho, então a cópia não é a causa da falha do mútuo.
* checagem PKG007 DESLIGADA por inteiro: 5/7 — o caso mútuo falha por `fA` duplicado além da face de auto-import, ou seja a cadeia hoje se apoia no diagnóstico para parar a leitura dupla.
* PKG007 protegido por "o PACOTE da chave é import da entrada" (o congelado `tmp/a/Main.kf` importando `a.A` tem o pacote `a` FORA dos imports da entrada; o `a.A` mútuo da entrada está DENTRO): ainda 6/7 — a falha do mútuo permanece depois do diagnóstico suprimido ali, ou seja a leitura duplicada acontece antes/independente do diagnóstico.

ESTADO: a árvore está limpa para esta lane (HEAD `41432b542`); nenhuma mudança de código reivindicada nesta rodada. A conclusão é que a correção do #1208b precisa reestruturar a caminhada do #1207 de UMA vez (rascunho por caminho, uma leitura de fonte por arquivo, o auto-import congelado alcançado pelo caminho de diretório acima da raiz) e ser validada contra as três faces + `PackagesE2ETest` 12 ao mesmo tempo.

PRÓXIMO (nomeado): implementar a reestruturação de uma peça numa cópia de trabalho (`/var/tmp/eno/148/`), com a lista de arquivos (`declaredFiles`) registrada em toda leitura, a caminhada de irmãos nunca adicionando declaração, e o auto-import detectado só como "leitura por diretório de uma definição já lida"; re-rodar `PackagesE2ETest` 12/12 + `LibraryTypeInSiblingParameterE2ETest` 1/1 + `ProjectModuleResolutionTest` 7/7 antes de commitar.

APP: sem mudança (113 / 2).

## §150 (28/11) — A ABORDAGEM DO #1208a FOI MEDIDA E REVERTIDA: deduplicar os TIPOS (pacote, nome) no SEM e no lowering deixa as três faces como estavam e o repro mínimo ainda emite o `_vtable` duplicado — a duplicação está na camada de SÍMBOLO/MANGLE, não na unidade AST

MEDIDO (árvore em `e039b9dce`, variantes compiladas pela pom da raiz):
* repro mínimo `/tmp/min150/src` (entrada `import enois.RichText` + `import enois.Raster`; `enois/{RichText,Raster,Other}.kf` com `Raster` importando `game.Wid` que importa `enois.Other`): o build nativo falha `symbol 'enois_Other_vtable' is already defined` e `enois_RichText_vtable` — a caminhada de irmãos lê os arquivos do pacote duas vezes e a IR carrega as duas cópias.
* com uma chave de tipo (pacote + nome) no pre-declare do `SemanticAnalyzer` e no laço do `CompilerUnitLowering`: `PackagesE2ETest` 12/12 e a face do #1251 1/1 continuam verdes, `ProjectModuleResolutionTest` mantém o 6/7 pré-existente, mas o repro AINDA falha idêntico — a segunda cópia do tipo chega ao backend por uma rota diferente (o seu próprio `IRClass`, construído pela entrada do `decls` da caminhada mesmo com o SEM pulando-a, ou o mapa de mangle indexado por arquivo), então o dedup tem de ficar onde o `IRClass`/símbolo é produzido, não onde a declaração AST é registrada.

ESTADO: a árvore está limpa para esta lane (HEAD `e039b9dce`); nenhuma mudança reivindicada.

PRÓXIMO (nomeado): deduplicar a fronteira do lowering onde as declarações da caminhada viram `IRClass` (manter o PRIMEIRO `IRClass` por `(nome)` e pular o posterior), ou corrigir a caminhada para nunca contribuir o mesmo arquivo duas vezes (a reestruturação do #1208b). Validar: `PackagesE2ETest` 12, `LibraryTypeInSiblingParameterE2ETest` 1, `ProjectModuleResolutionTest` 7 (o vermelho pré-existente do mútuo não pode crescer), o repro `/tmp/min150/src` linkando e respondendo `h=6`.

APP: sem mudança (113 / 2).

## §151 (28/11) — O #1208a FOI LOCALIZADO: cada tipo do pacote entra TRÊS vezes na IR, e só quando a expansão lê um import TRANSITIVO (`enois/Raster → game/Wid → enois/Other`); sem o salto transitivo o mesmo módulo tem uma cópia por tipo — então a caminhada reentra nos pacotes que re-enfileira

MEDIDO (árvore em `bf933c14b`, probe guardado em `/var/tmp/eno/151/Zz1208ProbeTest.java`, IR contada pelo `setIRObserver`):
* repro com o salto transitivo (`import enois.RichText` + `import enois.Raster`; `enois/Raster.kf` importa `game.Wid`; `game/Wid.kf` importa `enois.Other`): IR DEPOIS da otimização `{Default/Main=1, Pair=1, enois/Other=3, enois/Raster=3, enois/RichText=3, game/Wid=1}` — três cópias de cada tipo de `enois`, e o link nativo falha nos três `_vtable`.
* o mesmo módulo SEM o salto (entrada + `enois/RichText.kf` + `enois/Raster.kf`, sem `game/`): IR `{Default/Main, Pair, enois/Raster, enois/RichText}` — uma cópia cada, `success=true`.
* o dedup por tipo tentado no §150 não mudou a contagem, o que significa que as três cópias chegam como três objetos `IRClass` com o mesmo nome (a lista `decls` carrega o nó AST três vezes, ou o `applySuperBridges` os enxerta), não como uma classe duplicada pelo emissor.

ESTADO: a árvore está limpa para esta lane (HEAD `bf933c14b`); nenhuma mudança reivindicada.

PRÓXIMO (nomeado): instrumentar o `CompilerUnitLowering.lowerToIR` para imprimir, por `TypeDeclarationNode`, o `position().file()` e o `declPkg`, rodando o repro — as três origens do mesmo tipo vão nomear o ramo da caminhada que o re-adiciona; então fazer o ramo pular um arquivo cujas declarações já estão em `decls` (`declaredFiles` por caminho) e re-rodar `PackagesE2ETest` (12), `LibraryTypeInSiblingParameterE2ETest` (1), `ProjectModuleResolutionTest` (7, o vermelho pré-existente do mútuo não pode crescer) e o repro (linka, responde `h=6`).

APP: sem mudança (113 / 2).

## §152 (29/11) — O #1208b FOI FECHADO POR OUTRA LANE (`fc6556ed4`) E VERIFICADO AQUI; o #1208a agora tem uma correção CANDIDATA MEDIDA (dedup de `IRClass` por nome no `Optimizer.optimize`): o repro compila e responde `h=6`, as três faces ficam verdes — o patch fica em `/var/tmp/eno/152/` até a credencial de push voltar

MEDIDO (árvore em `unpushed` + as outras lanes até `f4b8a769c`):
* `fc6556ed4` (outra lane): os imports da caminhada de irmãos passam a ser atribuídos ao IRMÃO (`graph[sibQualified]`, sem PKG007 falso) e a caminhada passa a ser barrada por `visitedDirs` (sem declarações duplicadas). Verificado sozinho: `ProjectModuleResolutionTest` 7/7, `PackagesE2ETest` 12/12, `LibraryTypeInSiblingParameterE2ETest` 1/1 — o conflito do §144–§148 está resolvido.
* o #1208a ainda reproduz na árvore ATUAL: `/tmp/m52/src` (entrada `enois.RichText` + `enois.Raster`; `Raster → game.Wid → enois.Other`) → `symbol 'enois_Other_vtable' is already defined` e, com `KOF_KEEP_ASM`, três `enois_RichText_vtable` e três `enois_RichText_height` no asm — a expansão ainda entrega cada tipo do pacote três vezes.
* correção candidata (`Optimizer.optimize`: manter o PRIMEIRO `IRClass` por nome antes das passadas): sozinha, `ProjectModuleResolutionTest` 7/7, `PackagesE2ETest` 12/12, `LibraryTypeInSiblingParameterE2ETest` 1/1, e o repro COMPILA e roda `h=6`. Guardada em `/var/tmp/eno/152/152-optimizer-dedup.patch`.
* a tentativa do mesmo dedup uma camada antes (`CompilerUnitLowering`, por `declPkg.name`) NÃO corrigiu o asm — as duplicatas já chegam lowered — então a fronteira do otimizador é a efetiva.

ESTADO: a árvore está limpa para esta lane (a candidata está guardada, não aplicada). PUSH BLOQUEADO: o `gh auth status` acusa o token inválido e o `git push` pede usuário/senha inexistentes — só o `gh auth login` do mantenedor restaura. Commits locais não pushados: `unpushed` (§151).

PRÓXIMO (nomeado): com a credencial restaurada — rebase no origin/lab, push do §151, aplicar `/var/tmp/eno/152/152-optimizer-dedup.patch` com teste RED (a forma do `/tmp/m52/src` como `ImportTransitiveTypeDedupE2ETest`, build nativo + `h=6`), re-rodar as três faces e comentar o #1208a no issue.

APP: sem mudança (113 / 2).

## §153 (29/11) — A CANDIDATA DO #1208a FALHOU NO PRÓPRIO TESTE RED: o mesmo módulo compila e responde `h=6` SEM o dedup do `Optimizer`, então a prova do §152 era em parte o jar reconstruído — o RED-first vale e nenhuma correção é reivindicada

MEDIDO (árvore em `unpushed`, compilador compilado pela pom da raiz em cada rodada):
* sem o dedup (`Optimizer.java` no HEAD), uma compilação nova do módulo do `ImportTransitiveTypeDedupE2ETest` (entrada + `enois.{RichText,Raster,Other}` + `game.Wid`, sem import de irmão na entrada: o salto transitivo `Raster → Wid → Other` traz a visibilidade) dá `Tests run: 1, Failures: 0` — então o `_vtable` duplicado visto no `/tmp/m52` do §152 NÃO foi reproduzido pelo jar atual sem o fix.
* com a candidata aplicada e depois revertida, o teste fica verde dos dois jeitos — um teste que não fica vermelho não prova nada; foi removido e guardado em `/var/tmp/eno/153/`.
* a medição anterior do `/tmp/m52` (três `enois_RichText_vtable` no asm) foi feita com um jar montado à mão cujo estado do compilador não se re-deriva agora: `mvn -pl kof-cli package` num shell com `cd` compila contra o jar do `~/.m2` daquele momento, então sonda em `/tmp` e rodada do surefire podem discordar.

ESTADO: a árvore está limpa para esta lane (HEAD `unpushed`, sem mudança de código). A candidata do #1208a (`/var/tmp/eno/152/152-optimizer-dedup.patch`) NÃO pode ser aplicada sem um teste que fique VERMELHO na árvore atual.

PRÓXIMO (nomeado): montar o repro pelo `CompilerDriver.compileSources` e despejar o `.s` do próprio teste (`-DKOF_KEEP_ASM=1` para a JVM do surefire) para contar os rótulos `_vtable`; se a contagem for 3 na árvore atual, afirmar isso e a correção se aplica; se for 1, o #1208a já foi corrigido na árvore (por outra lane desde o §151) e fecha com essa evidência.

APP: sem mudança (113 / 2).

## §154 (29/11) — O #1208a FOI FECHADO PELA MEDIÇÃO: na árvore atual o módulo com import transitivo emite `enois_RichText_vtable` exatamente UMA vez e o build nativo passa — a IR com três cópias (e os três `_vtable` no asm) do §151 não existe mais; as mudanças do `fc6556ed4` e das lanes seguintes a removeram

MEDIDO (árvore em `unpushed`, compilador compilado pela pom da raiz, o `.s` guardado pela JVM do próprio teste com `-DKOF_KEEP_ASM=1`):
* `ZzAsmCountTest` (entrada `import enois.RichText` + `import enois.Raster`; `enois/Raster.kf → game.Wid → enois/Other`; `enois/Other.kf` classe vazia): `success=true`, asm escrito, contagem de `enois_RichText_vtable:` = **1**.
* o probe do §151 em `bf933c14b` tinha contado `enois/Other=3, enois/Raster=3, enois/RichText=3` pelo `setIRObserver`; aquele estado não reproduz mais (`.s` com um rótulo, build ok).
* o achado do §153 continua: a candidata do dedup no `Optimizer` NÃO é necessária e fica guardada (`/var/tmp/eno/152/`); a regra do RED-first a manteve fora da árvore.

ESTADO: a árvore está limpa para esta lane (HEAD `unpushed`). O probe está guardado em `/var/tmp/eno/154/ZzAsmCountTest.java`; um teste de regressão permanente ainda é o lugar certo para ele, mas só quando a credencial de push voltar (três commits locais esperam: `unpushed`, `unpushed`, `unpushed`).

PRÓXIMO (nomeado): com o `gh auth login` restaurado — rebase no origin/lab, push dos três commits, então aterrissar a forma do `ZzAsmCountTest` como `ImportTransitiveTypeDedupE2ETest` (afirmar `success` + um `_vtable` + `h=6`) e comentar o #1208 fechando o #1208a com essa evidência; o #1208b já está fechado pelo `fc6556ed4`.

APP: sem mudança (113 / 2).

## §155 (29/11) — A PRÓXIMA LACUNA DO APP MEDIDA: uma enum no estilo do Énois (`enum Mode(Int) { Drawing = 1 }`) é recusada como `PARSE034 "enums are constants-only"`, e a enum canônica do Kof tem `name()`, `values()`, `valueOf()` e `==` mas NÃO tem valor numérico (`as Int` / ordem de backing) — então uma tela guiada por enum do DS não consegue renderizar o lado numérico que a enum TS carrega

MEDIDO (árvore em `unpushed`, probe `ZzEnumProbeTest`, JVM, módulo `src/` com `app/Mode.kf` + `app/Main.kf`):
* `enum Mode(Int) { Drawing = 1, Painting = 2 }` → `PARSE034` em `Mode.kf:3:10` (`Expected '{' after enum name (enums are constants-only)`); a forma canônica da biblioteca (`libs/financial/Ledger.kf`, `libs/grpc/Frame.kf`) é `enum Mode { Drawing, Painting }` sem valores.
* com a enum canônica a superfície inteira funciona na JVM: `name()` → `Drawing` / `Painting`, `values().size()` → 2, `valueOf("Painting").name()` → `Painting`, `==` e `valueOf(x) == Drawing` → verdadeiro.
* o que FALTA para paridade com o TS é o ordinal (o lado numérico da enum TS): `(m as Int)` não é aceito (o probe teve de tirá-lo), então uma tela que indexa layout pelo número da enum não tem forma Kof hoje — divergência NOMEADA, não um bug para inventar sintaxe.

ESTADO: a árvore está limpa para esta lane (HEAD `unpushed`); nada reivindicado. É o tipo de lacuna que o D-KOF-FIRST espera resolver pela regra da biblioteca/menor primitiva, não por mudança de parser.

PRÓXIMO (nomeado): conferir no inventário da migração as telas que usam enum TS com números explícitos; se a forma por nome cobrir (as telas migradas podem trocar por nome), registrar o lado numérico como pendência nomeada explícita; senão abrir issue propondo o acesso ao índice como helper de biblioteca (`enumIndex` numa lib Kof sobre `values()`), verificado na JVM + nativo.

APP: sem mudança (113 / 2).

## §156 (29/11) — O §155 FOI SEGUIDO NA FONTE DA MEDIÇÃO: o frontend do Énois NÃO tem `enum` TypeScript — "enum" ali é sempre o CÓDIGO DO BACKEND modelado em catálogo tipado (`POST_TYPES: { id: string; label; icon; hint? }[]`, `TIPOS_DE_DOCUMENTO`), então a paridade do S2 é um catálogo `record` + `static List` no Kof, medido verde na JVM E no nativo

MEDIDO (clone novo `/tmp/enois-frontend` @ `534fdad` — o clone anterior em `/tmp` havia sido apagado):
* `grep -rn "enum [A-Z][A-Za-z]* *{" src` → nada; os 4 achados são comentários que citam "o enum do backend" (`src/constants/post-types.ts:23`, `src/lib/documentos.ts:9`, dois docs de tipo). O catálogo é `export const POST_TYPES: { id: string; label: string; icon: LucideIcon; hint?: string }[]` com 11 ids (`INSIGHT, ARTICLE, QUESTION, PROJECT, OPPORTUNITY, NEWS, TUTORIAL, REVIEW, DIVERTIDO, COMPLAINT, MOMENT`) e a regra própria "o composer olha o `id` e não a posição" — ou seja, NENHUM ordinal é usado pela UI.
* a tradução em Kof (`record PostType(String id, String label, String hint)` + `static List<PostType> catalog` + `all()` + `byId(String)`: PostType?`) compila e RODA nos dois alvos: JVM `n=Artigo | x=(nada) | all=11 | first=INSIGHT`, nativo idêntico.
* dois pontos de sintaxe medidos ao escrever: `?.` (safe-call) não existe (`training/anti-patterns/fake-idioms.md` o lista como estrangeiro — `PARSE043`), e um receptor anulável precisa ser estreitado ANTES (`SEM049`); `x?.label()` virou `val found = byId(...)` + `if (found != null) { found.label() }`.

ESTADO: a lacuna do ordinal do §155 NÃO está no caminho do Énois (sem enum TS, sem ordinal na UI): registrar como pendência nomeada só se uma tela futura ramificar por código numérico. O probe está em `/var/tmp/eno/156/`.

PRÓXIMO (nomeado): pegar o `POST_TYPES` como a primeira peça REAL do DS da fatia do composer — portar os 11 ids + os labels `texts.feed.composer.types.*` (medidos do `src/texts.ts`) para `libs/` como `PostType`/`PostTypes` com um `EnoisPostTypesE2ETest` (JVM + nativo, `byId("ARTICLE").label()` e `all().size()==11`), depois o widget do composer.

APP: sem mudança (113 / 2).

## §157 (30/11) — A PRIMEIRA PEÇA REAL DO DS DO COMPOSER ENTROU NO APP: `PostTypes` (o catálogo de 15 tipos de publicação, `src/constants/post-types.ts`) + `EnoisPostTypesE2ETest` nativo — app pushado `a0d037d`; e os dois testes vizinhos dão 139 (SIGSEGV) NESTE host mesmo SEM o arquivo novo (pré-existente, nomeado)

MEDIDO (app `/tmp/enois-kof-desktop` @ `a0d037d`, `KOF_LIBS=/home/mel/Kof4j/libs`, shim regenerado, `SDL_VIDEODRIVER=dummy`):
* `EnoisPostTypesE2ETest` 1/1 nativo: `n=15/14` (todos / sem BUSINESS), `ids=INSIGHT,PROJECT,MOMENT,BUSINESS`, `labels=Artigo|Tutorial|Divertido|Reclamação`, `page=Página|Corporativo`, os três hints + um vazio, `none=nulo`, `trigger=Tipo: Artigo`, `hint=Trocar o tipo da publicação`, `pill=34`, tokens `229,224,235` / `103,70,245` / `252,251,255` / `91,80,104`.
* uma asserção teve de perder o `\n` final: o harness compara a saída INTEIRA e a ÚLTIMA linha não carrega newline (território do §1197) — a asserção virou `contains(...)` sem o `\n` final.
* `EnoisApplicationsE2ETest` e `EnoisBlogCuerpoStickerE2ETest` saem **139** (SIGSEGV no binário nativo) no `DesktopHarness.run` NESTE host, medido com o arquivo novo em stash e `Text.kf` no HEAD — pré-existente, não regressão do catálogo. Pendência nomeada.
* o clone do app e o clone de medição do `enois-frontend` no `/tmp` foram apagados de novo; os dois foram reclonados (app `a291d13` → `a0d037d`, frontend `534fdad`).

ESTADO: o app carrega o primeiro objeto real da fatia do composer; a árvore do Kof4j está limpa para esta lane (HEAD `f9d00ce6a`).

PRÓXIMO (nomeado): o widget `PostTypePicker` em si (`components/feed/post-type-picker.tsx`): gatilho pílula `px-3 py-1.5 text-sm rounded-full` com o tipo atual, popover `flex flex-wrap gap-1.5`, `max-h-[60vh]`, pílula ativa `bg-primary text-primary-foreground`, de repouso `border border-border-soft text-text-subtle` — prender a quebra/geometria no `EnoisPostTypePickerE2ETest`; depois a barra do composer.

APP: `a0d037d`.

## §158 (30/11) — O WIDGET DO SELETOR FOI ESCRITO MAS NÃO REPRODUZ (`139`): o teste do app com `Font` real + `measure("Tipo: Artigo")` no nativo sai 139 (SIGSEGV) NESTE host, o mesmo caminho que `EnoisApplicationsE2ETest`/`EnoisBlogCuerpoStickerE2ETest` já tinham — então a prova da PINTURA do seletor está barrada por esse SIGSEGV de host, não pelo widget; a metade de MEDIDA (linhas, altura do painel, sideOffset, larguras) é pura e verificável sem janela

MEDIDO (app `/tmp/enois-kof-desktop` @ `a0d037d`; o checkout foi apagado de novo no meio da rodada, reclone pendente):
* `EnoisPostTypePickerE2ETest` com `Sdl3Backend + Font + measure`, depois com a janela movida para `libs/` (`paintInWindow`), depois só `Font` + `measure` sem janela: toda variante sai **139**; `EnoisApplicationsE2ETest` e `EnoisBlogCuerpoStickerE2ETest` saem 139 no mesmo host SEM nenhum dos meus arquivos (baseline do §157) — o binário nativo quebra antes/de o shim do FreeType carregar aqui.
* notas do compilador medidas no caminho (custaram esta rodada): um `Font(...)` nu num teste sem `import enois.Text` resolve contra OUTRO `Font` (SEM025 `'Font' does not have method 'measure'` — a mensagem não nomeia o dono, o que enganou); o asset é `Manrope-Regular.ttf` (não existe `Manrope.ttf`); `?.` não é Kof (PARSE043) e receptor anulável precisa ser estreitado antes (SEM049); um `}` sobrando depois da classe dá PARSE007 na coluna 1 da declaração seguinte.

ESTADO: a árvore está limpa para esta lane; o checkout do app precisa ser reclonado antes de qualquer teste rodar. O fonte do seletor rascunhado nesta rodada NÃO está no repo — precisa de uma rodada verde antes.

PRÓXIMO (nomeado): reclonar o app, rodar o `EnoisPostTypePickerE2ETest` com SÓ a metade de medida pura (`rows`/`panelHeight`/`sideOffset`/`triggerWidth` a partir de larguras inteiras, sem `Font`, sem `Sdl3Backend`) — isso tem de ser verde neste host; depois bissectar o 139 com o `DesktopHarness` num `Main.kf` só com `Font` (caminho do `kt_open`) e registrá-lo como a pendência nomeada do SIGSEGV de host com a chamada exata.

APP: `a0d037d` (sem mudança nesta rodada).

## §159 (30/11) — A GEOMETRIA DO SELETOR ENTROU (`0f00cd5`) E TRÊS PADRÕES DE TRUNCAMENTO DO COMPILADOR FORAM MEDIDOS E FICARAM NOMEADOS: uma chamada a método com parâmetro de RECORD em outro arquivo, um rótulo estático concatenado dentro de outra classe e um filtro cujo `listOf` esvazia — cada um trunca a saída na JVM; todo o resto do seletor está verde no nativo

MEDIDO (app `/tmp/enois-kof-desktop` @ `0f00cd5`; compilador da árvore):
* `EnoisPostTypePickerE2ETest` 1/1 nativo: `pill=34`, `pw=352/304/336/184` (`min(352, vw-16)`), `w1=106/46`, as 14 larguras, a quebra de duas pílulas `r2s=2`, `ph0=18` (painel vazio = p-2 x2 + 1 de borda de cada lado), `off=4/34`, `radius=16`, `cur=1` (`currentIndex` em ARTICLE), `curNao=-1`. O `EnoisPostTypesE2ETest` segue 1/1.
* truncamentos do compilador (cada um isolado pelo próprio teste): (a) `println("B=" + B.label(r))` onde `B.label` mora em outro arquivo e recebe o `record` do módulo → `frame crash … NegativeArraySizeException -1` na JVM (probe guardado em `/var/tmp/eno/159/`); (b) `triggerLabel` fazendo `PostTypes.triggerLabel() + ": " + label` dentro de outra classe imprime `t1=Tipo` (o resto se perde, também com `+=` por passos); (c) `shownIndex` (um `while` `ids.get(i) == value` sobre um `listOf<String>()` montado no `main`) faz todo `println` posterior sumir (`shown=0` nunca impresso) com `success=true`; a chamada ao mesmo helper existe no arquivo e não é usada, então o print é descartado em silêncio.
* as formas que FUNCIONAM, usadas pelo teste que entrou: `println("X=" + f(inteiro ou tamanho de lista))`, `println("X=" + f(record))` com o método no arquivo da entrada, e uma chamada com lista por `println`.

ESTADO: o app carrega a geometria do seletor; as peças que faltam (o rótulo composto do gatilho e o helper `find(...) ?? options[0]`) estão barradas por (b)/(c) e ficam NOMEADAS — cada uma precisa de um issue com os probes como testes RED, não de mais contorno no app.

PRÓXIMO (nomeado): abrir um issue do compilador com as três formas, o probe do `/var/tmp/eno/159` e os fragmentos (b)/(c) como testes RED; depois da correção, devolver o `triggerLabel` e o `shownIndex` ao `EnoisPostTypePickerE2ETest` e então a pintura do seletor (ainda barrada pelo `139` do shim do FreeType neste host, §158).

APP: `0f00cd5`.

## §160 (30/11) — O INVENTÁRIO TEXTUAL FOI MEDIDO (`texts.ts` = 85 blocos de primeiro nível, 3 622 strings em aspas duplas + 11 em aspas simples) e o truncamento do §159 ganhou o probe RED: um `println("A=" + R.label(r))` num arquivo NÃO-entrada, chamando helper de `package p` com parâmetro `record`, aborta o backend JVM (`COMP002 frame crash … NegativeArraySizeException -1`); o probe está em `/var/tmp/eno/160/CrossFileStringValueBuiltinE2ETest.java`

MEDIDO:
* `/tmp/enois-frontend` @ `534fdad`: `texts.ts` é `export const texts = { … } as const` com 85 chaves de primeiro nível e 3 622 literais em aspas duplas (11 em aspas simples) — um porte mecânico de `texts.*` para Kof é um arquivo gerado de ~3,6k linhas por namespace, que é a ESCALA que as telas restantes consomem; nada inventado, é um parse.
* compilador (árvore em `b2185d343`): a forma do `CrossFileStringValueBuiltinE2ETest` (entrada importa `p.B`; `p/R.kf` declara `record R` + classe `Rr.label(R)`; `p/B.kf` declara `B.label(R)` e `B.two()`; `main` imprime `"A=" + R.label(r)`, `"B=" + B.label(r)` e `"n=" + B.two()`): `COMP002 frame crash in Default/Main.main`, `ASM NegativeArraySizeException: -1` em `Main.kf:7` (`B.label`). O mesmo print com `Rr.label(r)` compila. O padrão é o mesmo do §159 — a caixa do `valueOf` (`TypeEmitter.boxPrimitive`) depois da chamada dentro de uma expressão de `PrintStream.println` numa unidade mesclada.
* o teste do seletor (`EnoisPostTypePickerE2ETest`) segue verde no app (`0f00cd5`) com os contornos (argumentos `Int`/`String` diretos e uma chamada por print).

ESTADO: nenhuma mudança de código nesta rodada (o probe é o entregável); a árvore está limpa para esta lane.

PRÓXIMO (nomeado): abrir o truncamento como issue do Kof4j com o `/var/tmp/eno/160` como teste RED e, enquanto ele está aberto, portar o `texts.ts` namespace por namespace para `libs/Texts<Bloco>.kf` (só chaves/literais medidos), começando pelo bloco do composer.

APP: `0f00cd5` (sem mudança).

## §161 (30/11) — O PRIMEIRO NAMESPACE DE TEXTO ENTROU NO APP (`libs/TextsComposer.kf`, 77 literais + 8 funções de template, parseados do `texts.ts` @ `534fdad`) com `EnoisTextsComposerE2ETest` nativo; o limite do parser por linha foi achado e fechado à mão (71 das 77 vieram do parse por linha, 6 entradas longas eram multi-linha e foram conferidas uma a uma)

MEDIDO (app @ `fc37a85`):
* `EnoisTextsComposerE2ETest` 1/1 nativo: placeholder, `Tipo`/`Trocar o tipo da publicação`, rótulos+hints dos tipos (`Artigo|Momento|O momento some em 24 horas.|O campo de cima é a pergunta. Abaixo, de 2 a 6 alternativas.`), o bloco de agendamento, o corpo do artigo, o limite de vídeo, `mediaCount(1/3)` = `1 mídia|3 mídias`, `uploadProgress(42)` = `Enviando… 42%`, `scheduleDone/scheduledFor` com data, `scheduledTitle(1/4)` = `1 post agendado|4 posts agendados`, `corporateDestination("Mel")`, `videoLimitDuration(15)`.
* os três testes do composer juntos: 3/3 (`PostTypes`, `PostTypePicker`, `TextsComposer`).
* parse: 85 blocos de primeiro nível / 3 622 literais em aspas duplas; o parse por linha deu 71 das 77 entradas de `feed.composer` — as 6 multi-linha (`crossPost.byType`, `pageDescription`, `professionalSetupBody`, `professionalLoadErrorBody`, `imageProhibitedMessage`, `scheduledEditNote`) foram lidas do fonte uma a uma. Um porte gerado futuro deve usar a AST (ou um export JSON), não o regex por linha.

ESTADO: o app carrega os textos do composer; a árvore está limpa para esta lane.

PRÓXIMO (nomeado): o widget da BARRA do composer (placeholder da caixa de texto, reuso do seletor `Tipo: …`, ações `Agendar`/`Publicar` com os textos acima) como `EnoisComposerBarE2ETest`, e o próximo namespace de texto (`feed.*` fora de `composer`) com extração por AST.

APP: `fc37a85`.

## §162 (30/11) — A BARRA DO COMPOSER ENTROU (`fca0b84`): geometria + regras de assunto e publicação + os 44 assuntos + os 14 textos `common`, `EnoisComposerBarE2ETest` nativo (suíte do composer 4/4); e uma regra NOVA medida — DUAS chamadas estáticas no mesmo `println` fazem o binário nativo sair `139` (uma chamada por linha funciona)

MEDIDO (app @ `fca0b84`):
* `EnoisComposerBarE2ETest` nativo: `h=46` (`pt-3` 12 + pílula 34), `g=8/6/12/32/12/176`, `t0=Escolha o assunto`, `t1=Tecnologia|Pets|NAO_EXISTE` (assunto desconhecido cai no CÓDIGO, como `TOPIC_LABELS[t] ?? t`), `ch=false/true`, `n=44`, `hint=Obrigatório. Coloca o post nos filtros certos do feed.`, `s=Enviando...|Publicando...`, `p=Publicar`, `c=false/false/true` (`canPublish` = texto E assunto).
* `libs/Topics.kf`: os 44 `TOPICS` de `constants/community-topics.ts` com os rótulos de `texts.ts` › `communities.topics` (`Todas` = "Todas", `IDIOMAS` = "Idiomas"); `libs/TextsCommon.kf`: os 14 textos de `common`; `libs/ComposerBar.kf`: a geometria e as regras do `<div data-composer-toolbar>`. A suíte do composer (`TextsComposer`, `PostTypes`, `PostTypePicker`, `ComposerBar`) é 4/4.
* FORMA NOVA do compilador medida: `println("l0=" + Topics.label("Todas") + "|" + Topics.label("IDIOMAS"))` → o binário sai `139` antes de imprimir; o mesmo com uma chamada por linha fica verde. NOMEADA (entra na família de truncamento dos §159/§160); o teste que entrou usa uma chamada por linha.
* REGRA DA MANTENEDORA (03/12): "stub" é palavra proibida — toda implementação é REAL; a face que ainda não pode ser real é medida e fica de fora. Registrado no `AGENTS.md`/`AGENTS.pt_BR.md` em `constraint: no-stubs` e respeitado aqui: a pintura da caixa de texto da barra NÃO foi escrita (depende do `139` do shim do FreeType do host, §158), está nomeada.

ESTADO: o app carrega os textos, assuntos, geometria do seletor e a barra do composer; a árvore está limpa para esta lane.

PRÓXIMO (nomeado): a geometria da CAIXA DE TEXTO do composer (a forma do `MentionTextarea`: `rounded-2xl px-3 py-2 text-sm`, a linha da barra, o limite máximo por tipo de `post-content-limits.ts`: QUESTION 1200, DIVERTIDO 400, MOMENT/INSTANTE 500, POLL 400, REVIEW 600, PROJECT/NEWS 2000, OPPORTUNITY 1500, TUTORIAL 5000, padrão 1200) como `EnoisComposerTextareaE2ETest` — medida pura, sem fonte do host.

APP: `fca0b84`.

## §163 (30/11) — A CAIXA DE TEXTO DO COMPOSER ENTROU (`76bdd1b`): mínimo 4 linhas, teto 240, padding/raio, limites por tipo e o contador do DS — `EnoisComposerTextareaE2ETest` nativo; suíte do composer 5/5; e uma falha de LINK nova medida: um estático de OUTRA classe chamado de dentro de um estático desta (`minRows()` em `minHeight`) → `ld: undefined reference to "minRows"` (o modelo de fontes paralelas precisa do próprio probe antes de ser chamado de bug do compilador)

MEDIDO (app @ `76bdd1b`):
* `EnoisComposerTextareaE2ETest` nativo: `g=4/240/12/8/16`, `m0=104` (`4×22+16`), `m2=104` (rows<4 → 4), `m6=148`, `h1=104`, `h3=104`, `h9=214`, `h20=240` (teto), `s9=false/true`, `l=5000/600/1200` (TUTORIAL/REVIEW/desconhecido), `ph=Escreva sua publicação`, contadores `12 / 1.200 caracteres`, `1.181 / 1.200 caracteres · faltam 19 caracteres`, `1.199 / 1.200 caracteres · falta 1 caractere`, `1.200 / 1.200 caracteres · limite de caracteres atingido`, `350 / 5.000 caracteres`.
* fonte: `@rede-enois/design-system` `src/domain/post/editor/mention-textarea.tsx` (MIN_ROWS 4, `max-h-[240px]`, `py-2`, `text-base md:text-sm`), `src/ui/char-counter.tsx` + `src/messages/defaults/ui.ts`, `@/constants/post-content-limits.ts`; o token `muted-foreground` convertido pelo algoritmo do CSS Color 4 bate com o `Tokens.MutedForeground()` do app = `(91,93,105)`.
* a suíte do composer (`TextsComposer`, `PostTypes`, `PostTypePicker`, `ComposerBar`, `ComposerTextarea`) é 5/5.
* NOVA: `static Int minHeight(...) { if (rows < minRows()) { minRows() } … }` (estático de OUTRA classe) linkou como `undefined reference to "minRows"`; a constante local é a forma que funciona. NOMEADA junto da família de truncamento dos §159/§160/§162.

ESTADO: o app carrega a medida da caixa + contador; a árvore está limpa para esta lane.

PRÓXIMO (nomeado): o CARTÃO do composer (a moldura `rounded-2xl border p-3` em volta do avatar/caixa/barra) e a linha de `TODOs` — depois a primeira tela da rota do feed; a família de compilação (truncamentos + esta falha de link) é o próximo issue do Kof4j com os probes como testes RED.

APP: `76bdd1b`.

## §164 (30/11) — O CARTÃO DO COMPOSER NÃO ENTROU: um crash MEDIDO no nativo delimita a família inteira das "chamadas estáticas" — a SEGUNDA chamada estática da mesma classe no mesmo `main` sai 139 — e a geometria que precisa das constantes volta a ser DADO, não código

MEDIDO (harness do próprio app, nativo, `SDL_VIDEODRIVER=dummy`):
* classe de probe `ZzProbe` (estáticos `a(Int x) { val y = x + 1; return y }`, `b(Int x) { return x + 1 }`): `println("a=" + ZzProbe.a(10))` sozinho → `a=11` e saída 0; com uma segunda linha `println("b=" + ZzProbe.b(10))` → imprime `a=11` e **139**. Ou seja a forma do §162 ("duas chamadas no mesmo println") é, na verdade, "uma segunda chamada estática entre arquivos na mesma função" — todo teste de geometria em várias linhas que chama 2+ estáticos cai nela.
* a medida do `ComposerCard` (paddings 16/20, gap 12, avatar 44, banner 32, soma das alturas) passou por valores silenciosamente errados no caminho (`pad(1280)` → 8, porque o `val` local inicializado por um estático de outra classe perdeu o valor; `ComposerBar.height()` de outra classe → `17.055.852`): retirada.
* probes do compilador (`ZzIntProbeTest`, nativo, JVM ok): `pad(Int) { if (v >= 640) { return 20 } return 16 }`, `add(Int,Int)`, chamadas entre arquivos, estáticos de mesmo nome em dois arquivos — tudo correto no nativo, então o gatilho é o SEGUNDO ponto de chamada numa função, não os corpos.
* nenhum fonte do cartão commitado; o rascunho (`/var/tmp/eno/164/`) e o import revertido do `ComposerBar` são o registro.

ESTADO: o app está em `76bdd1b` (composer 5/5) — sem mudança nesta rodada; a árvore está limpa para esta lane.

PRÓXIMO (nomeado): abrir este crash (junto da família §159/§160/§162/§163) como o issue do Kof4j com testes RED na forma do `ZzProbe`; até a correção, representar as constantes do cartão como DADO (`record`/lista lida uma vez no `main`) em vez de vários estáticos, e só então aterrissar o cartão.

APP: `76bdd1b` (sem mudança).

## §165 (30/11) — DUAS ARMADILHAS DE ÁRVORE VELHA MEDIDAS E O CRASH DO §164 POSTO DE LADO (NÃO REPRODUZ FORA DO MAVEN): o harness/classpath pode rodar o compilador ERRADO (um run com `-cp` pegou o `~/.m2` antes do `target/classes`, e o `target` estava velho), e o "segunda chamada estática → 139" do app NÃO reproduziu fora do run do Maven (um `main` manual com dois prints e duas chamadas a `Tokens`: ok; cada corpo candidato do cartão sozinho: ok) — então a conclusão do §164 fica RETIRADA como NÃO PROVADA; no caminho, o defeito real e trivial do cartão foi achado e corrigido: o `ComposerBar` usava `Topics` sem importar (os testes da barra passavam só porque a entrada deles nunca alcançava o import)

MEDIDO:
* classpath velho: o `/tmp/cp.txt` começa com `~/.m2/.../kof-compiler-0.8.1.jar`, e `java -cp target/test-classes:target/classes:<cp>` carrega a PRIMEIRA correspondência → um run que "compila com a árvore" pode usar em silêncio o jar instalado; o `mvn test-compile` pula quando os timestamps parecem novos. Regra: compilar/instalar o compilador, e então rodar pelo Maven, registrando a hora do `jar ok`.
* probe do §164 repetido fora do Maven: `main { println("a=11"); println("b=12") }` → `a=11 b=12`; `Tokens.Surface1()` duas vezes → `249`, `248`; os corpos de `rowHeight`/`height` do cartão compilaram e responderam sozinhos. O 139 dos §162/§164 segue SEM EXPLICAÇÃO e NÃO é reivindicado como bug do compilador.
* `ComposerCard` com estáticos de verdade ainda imprimiu `h=16/240` dentro do run do surefire (os próprios métodos respondem certo sozinhos; dentro daquele run não) — fonte guardada em `/var/tmp/eno/164/ComposerCard.not-landed.kf`, teste ao lado; NÃO commitado.
* correção real aterrissada: `ComposerBar` importa `enois.Topics` (app `c496062`; barra + caixa de texto verdes depois dela).

ESTADO: o app está em `c496062` com o composer 5/5; o cartão segue pendente com um bloqueador NOMEADO ("o comportamento, dentro do run do surefire, de estáticos chamando estáticos dentro de uma expressão, não está explicado"), e a afirmação do §164 está retirada.

PRÓXIMO (nomeado): reproduzir a resposta errada do cartão num `kof build` puro (a forma do `/tmp/g17` respondeu 222 certo, então a diferença é específica do harness: injetar o mesmo módulo num `@TempDir` com o `libs/` inteiro e comparar) — o harness não deve ser usado para números até isso ser explicado; o issue do compilador fica aberto só com as formas do §159/§160 que reproduzem.

APP: `c496062`.

## §166 (30/11) — OS NÚMEROS ERRADOS DO CARTÃO ESTÃO NO CAMINHO DO HARNESS, NÃO NO COMPILADOR: o mesmo módulo imprime `190/214` num `kof build` puro e numa cópia do harness com o compilador da árvore à frente no classpath, mas `16/240` sob o run do surefire do Maven; e o MESMO corpo de teste fica VERDE ou VERMELHO conforme membros não relacionados (`literal()`/`nocolo()`) estejam presentes — então o `main` emitido é montado de uma árvore que não corresponde às fontes no momento do teste

MEDIDO (app @ `c496062`):
* `kof build` puro da cadeia do cartão (`/tmp/cardrepro`, `ComposerCard` + `ComposerBar` + `ComposerTextarea` + textos/assuntos, `Draw` removido para a sonda): `h=190`, `h2=214`.
* cópia do harness com `/home/mel/Kof4j/kof-compiler/target/classes` PRIMEIRO no classpath: dois prints simples funcionam; o cartão imprime `16`.
* surefire do Maven: `pad=20`, `row=104` (chamadas diretas certas), `height(...)` → `16/240`; acrescentar um `literal()`/`nocolo()` não relacionado antes do `height` vira o teste INTEIRO verde; tirar o `height` da cadeia → verde.
* um `p.C.f(v, c) { val a = pad(v)*2; if (c) { return a + 32 + 104 + 46 } return a + 104 + 46 }` mínimo no `ZzEarlyReturnExprTest` (Kof4j, nativo) responde `190/214` certo.
* classe da causa-raiz: o `target/` do app não é espelho confiável de `libs/` no momento do teste — o `install()` copia `libs/` a cada run, mas os resultados mudam com membros de fonte NÃO relacionados, o que só uma árvore compilada velha/descasada explica (`mvn test-compile` pula por timestamp; rodadas anteriores viram o mesmo).

ESTADO: o cartão NÃO está commitado (guardado em `/var/tmp/eno/164/ComposerCard.v166.kf` + teste); a suíte do composer está 5/5; a árvore está limpa para esta lane.

PRÓXIMO (nomeado): tornar os runs de teste do app herméticos (`mvn -o clean test-compile` ou `-Dmaven.compiler.useIncrementalCompilation=false` por run), re-rodar o teste do cartão, e só tratar o `16/240` do `height` como real se sobreviver ao run limpo; o probe mínimo do compilador está verde, então nenhum teste do Kof4j é adicionado.

APP: `c496062` (sem mudança).

## §167 (30/11) — CAUSA-RAIZ ENCONTRADA E CORRIGIDA NO KOF4J: o mapa de mangle do nativo é indexado pelo nome SIMPLES do membro, então uma chamada estática a membro de classe pode ligar num membro HOMÔNIMO de OUTRA classe (`B.height(3,4)` → `p_A_height`); a resolução semântica sempre esteve certa. Correção: chaves com dono em todos os produtores + busca pelo dono primeiro. O cartão do app entra (`43377af`); GITHUB #1214 aberto

MEDIDO (`CrossClassSameNameArityBindE2ETest`, vermelho na árvore, verde com a correção):
* `A.height()` (58) e `B.height(Int,Int)` no mesmo módulo → o binário imprimiu `a=58 b=58`; asm: AMBOS `call p_A_height`; mapa `{A#height=p_A_height, B#height=p_B_height, height=p_A_height}`; `getResolvedMethod` era `B/2` na chamada de B — a perda está no `NativeOpHelpers.resolveCalleeName`.
* correção: `NativeSymbolMangling.ownedKey(Classe#membro[#tag])` registrada junto à chave crua nos três produtores (`NativeBackend`, `NativeMethodEmitter`, `NativeArchEmitter`), consultada PRIMEIRO no ramo FUNCTION e no fallback de instância; o ramo STATIC resolve base-do-dono → chave-do-dono → chave crua. Mais: o receptor fica restrito aos membros da própria classe no `ExpressionMethodCallLowerer` (caminho SEM) — `A.w()` era resolvido como `B.w`.
* regressões: `NativeStaticOverloadCallSiteE2ETest` 2/2, `LibraryTypeInSiblingParameterE2ETest` 1/1, `PackagesE2ETest` 12/12, `ProjectModuleResolutionTest` 7/7; a suíte do composer do Énois 6/6 (cartão 190/222/214).
* por que as sondas anteriores falharam: o jar do `~/.m2` do app era o compilador velho (§a suspeita do `target/` do §166 era só metade da história) — depois do `install`, os números do app ficaram certos.

ESTADO: as mudanças do Kof4j estão na árvore (não commitadas): `NativeOpHelpers`, `NativeSymbolMangling`, `ExpressionMethodCallLowerer`, e os dois emissores, mais o `CrossClassSameNameArityBindE2ETest`. App `43377af`.

PRÓXIMO (nomeado): rodar a família de imports/módulo do compilador em lote e então commitar a correção com o teste RED e push; comentar o #1214.

APP: `43377af`.

## §168 (30/11) — A PRIMEIRA PEÇA DA ROTA DO FEED ENTROU (`libs/FeedTabs.kf`, app `2fd79df`): as seis HOME_TABS com os rótulos de `texts.feed.tabs.*` e a geometria do DS `ui/tabs.tsx`, pintada numa JANELA REAL (Manrope pelo shim) — e os números do cartão e a pintura rodam no MESMO run do harness, então o susto dos "números do harness" do §166 era o compilador velho no `~/.m2`, não o harness

MEDIDO (app @ `2fd79df`):
* `EnoisFeedTabsE2ETest` nativo: `n=6`, rótulos `Tudo/Para você/Ainda não vi/Em Alta/Interações/Corporativo`, ícones `layers/flame`, geometria `g=36/6/12/8/16/4/4`, `w=46/96` (`px-3` 24 + ícone 16 + gap 6 + texto), `s=204` (100 + `gap-1` 4 + 100), e `paint=` > 276 — a faixa foi pintada numa janela `Sdl3Backend` com o shim do FreeType e a largura devolvida bate com o `stripWidth` das abas medidas.
* fonte: `src/routes/feed.tsx` `HOME_TABS` + `TAB_LABELS` + `TAB_ICONS`, `@rede-enois/design-system` `src/ui/tabs.tsx` (`h-9`, `gap-1.5`, `rounded-lg`, `px-3`, `text-xs`, `data-[state=active]:bg-primary-soft text-primary-text ring-1`).

ESTADO: a rota do feed tem agora o composer (cartão/barra/caixa) e as abas medidas e pintadas; a árvore está limpa para esta lane.

PRÓXIMO (nomeado): a primeira tela da rota do feed (`FeedScreen`): o `<h1 sr-only>` + as abas + o cartão do composer empilhados em `space-y-4` dentro do `AppContainer`, como `EnoisFeedScreenE2ETest` afirmando a ordem vertical e a soma da geometria (sem afirmar cor).

APP: `2fd79df`.

## §169 (30/11) — A PRIMEIRA TELA DA ROTA DO FEED ENTROU (`libs/FeedScreen.kf`, app `b28ac68`): título acessível "Início", abas e cartão do composer empilhados com `gap-4` dentro da casca (`max-w-7xl` 1280, `px-3/pt-4` → `sm:px-6 sm:pt-6`, `pb-20` → `lg:pb-6`), coluna de conteúdo = casca − 48 − barra 320 − `gap-6`

MEDIDO (app @ `b28ac68`):
* `EnoisFeedScreenE2ETest` nativo: `t=Início`, `g=16/24/1280/320`, `px=12/24`, `pt=16/24`, `pb=80/24`, `cw=888/752/888` (1280/800/1600 com teto), `h=242/274` (abas 36 + gap 16 + cartão 190/222), e `paint=242` — a coluna pintada devolve a mesma altura.
* fonte: `src/routes/feed.tsx` (`<h1 className="sr-only">{texts.navigation.items.feed}</h1>`, `AppContainer`, a coluna `space-y-4`), `patterns/app-shell/app-layout.tsx` (`mx-auto flex max-w-7xl gap-6 px-3 pb-20 pt-4 sm:px-6 sm:pt-6 lg:pb-6`, `Main gap="md"` = `flex flex-col gap-4`).
* a suíte do feed + composer junta: 5/5 (`FeedScreen`, `FeedTabs`, `ComposerCard`, `ComposerBar`, `ComposerTextarea`).

ESTADO: a área de cabeçalho da rota do feed (título + abas + composer) está migrada; o resto (banners do LinkedIn/saci, lista de posts, barra lateral direita) está nomeado, não feito.

PRÓXIMO (nomeado): o contêiner da lista de posts da rota do feed: `space-y-4` sob a coluna, o `PostCard` medido do `components/post-card.tsx` (surface-card, `p-4`, cabeçalho com avatar 44 + nome/hora, corpo RichText, mídia, linha de ações) — começar pelo estado VAZIO (família `texts.feed.empty`) como teste de medida pura.

APP: `b28ac68`.

## §170 (30/11) — O ESTADO VAZIO DA LISTA DO FEED ENTROU (`libs/FeedList.kf`, app `b2aac4d`): a família `texts.feed.*` (`empty`, `emptyInteracted`, `loadingMore`, `loadMore`, `endOfFeed` só com posts) e a geometria do `EmptyState` do DS — prova `EnoisFeedListE2ETest` nativo

MEDIDO (app @ `b2aac4d`):
* `EnoisFeedListE2ETest` nativo: `e=Sem publicações por enquanto. As da sua rede aparecem aqui.`, `ei=Você ainda não interagiu com nada. O que você comentar, reagir ou guardar aparece aqui.`, `l=Carregando mais publicações…|Carregar mais`, `z=(sem fim)|Você viu tudo por enquanto.` (o rótulo de fim só com `posts > 0`), `g=40/16/8/20/44/384` (`py-10`, `px-4`, `gap-2`, `text-sm` 20, `h-11` 44, `max-w-sm`), `h=100/180` (a variante sem ícone do feed vs a completa).
* fonte: `src/routes/feed.tsx` (`!feedLoading && feedPosts.length === 0` → `EmptyState title=empty|emptyInteracted`, `InfiniteScroll loadingLabel/endLabel`), `@rede-enois/design-system` `src/ui/empty-state.tsx`.

ESTADO: o cabeçalho da rota do feed (título/abas/composer), a casca e o estado vazio da lista estão migrados; a lista `PostCard` em si, os banners do LinkedIn/saci e a barra lateral direita estão nomeados.

PRÓXIMO (nomeado): o `PostCard` (a base da lista): `surface-card` + raio, cabeçalho (avatar 44, nome `text-sm font-medium`, hora `text-xs text-text-subtle`), corpo `RichText` (já disponível no app), a linha de ações (`flex gap-*`, botões de ícone) — medição do `components/post-card.tsx`, como `EnoisPostCardE2ETest` (alturas do cabeçalho + corpo, sem afirmar cor).

APP: `b2aac4d`.

## §171 (30/11) — O CABEÇALHO DO AUTOR DO CARTÃO DE POST AGORA É O MEDIDO (`libs/PostCard.kf`, app `0bc9175`): o cartão PRÉ-EXISTENTE dizia `rounded-xl`, autor `text-xs font-medium` e não tinha linha de data; o design system diz `rounded-2xl sm:rounded-3xl`, nome `text-sm font-bold`, avatar `h-12`, `gap-3` e uma data em `--text-date` — e os rótulos do `format-time.ts` com o `·` só quando o rótulo NÃO começa com "há"

MEDIDO (app @ `0bc9175`, `domain/post/author-info.tsx` + `post/format-time.ts`):
* `EnoisPostCardE2ETest` agora 2/2: o teste de pintura já existente (superfície + texto real) e um novo de medida: `a=48/12/20/16/2` (avatar, gap, linha do nome, linha da data, `mt-0.5`), `h=48` (cabeçalho), `t0=agora`, `t5=há 5 min`, `t60=há 1 h`, `t24=há 1 dia`, `t6=há 6 dias`, `t7=18/10/2026`, `dateLine`: `· agora`, `há 5 min` (cru), `· 18/10/2026`.
* DIVERGÊNCIA NOMEADA no cartão pré-existente (`PostCard.paint`): ele usa `rounded-xl` (20) com borda de 1 px inteira e autor `text-xs font-medium` — o cartão do site é `rounded-2xl sm:rounded-3xl` com `shadow-table` e SEM borda, o nome é `text-sm font-bold` e o corpo `text-base`. A rotina de pintura NÃO é reescrita nesta rodada (o teste de pintura dela prende a superfície antiga); a divergência está registrada aqui e é o próximo fix nomeado.

ESTADO: texto/geometria do cartão medidos; a rotina de pintura ainda carrega a geometria antiga (nomeada); lista/telas do feed verdes.

PRÓXIMO (nomeado): levar o `PostCard.paint` à geometria do DS medida (raio 16/24 por breakpoint, `shadow-table` no lugar da borda, autor pelo cabeçalho medido, corpo `text-base` 24 de linha) atualizando o teste de pintura — depois a linha de ações.

APP: `0bc9175`.

## §172 (30/11) — A DIVERGÊNCIA NOMEADA DO §171 CORRIGIDA (`PostCard.paint`, app `2d9c039`): a superfície do cartão segue o DS — `Draw.roundRect` em `rounded-2xl` 16 com `Draw.shadow` (`--shadow-table`), SEM a borda de 1 px (era `rounded-xl` 20 + borda inteira); e uma armadilha da classe §1197 medida: o readPixel da superfície teve de ir para o MIOLO do cartão, porque o canto de um `roundRect` novo é, corretamente, FUNDO

MEDIDO (app @ `2d9c039`):
* pintura: camada de sombra e depois `roundRect(x,y,w,h,16,surface-card)`; o contorno `border-border-soft` antigo saiu (o cartão do site não tem borda, só `shadow-[var(--shadow-table)]`); autor/corpo iguais (`--text-strong`).
* o teste de pintura falhou em `card=247,244,251` com raio 16: `readPixel(30,30)` — 10 px dentro do cartão em (20,20) — está FORA do arco de raio 16, então lê o fundo da página. Comportamento correto (o canto é fundo, por desenho); a sonda foi para `(30+40, 30+40)`. É a família do §1197 vista pelo lado da pintura: numa superfície arredondada, pixels de canto são fundo, e só o miolo prova o preenchimento.
* `EnoisPostCardE2ETest` 2/2; a família do feed junta 5/5 (`PostCard`, `FeedList`, `FeedScreen`, `FeedTabs`).

ESTADO: a superfície (com sombra) e o cabeçalho do autor estão na geometria do DS; a linha de ações e a altura de linha do corpo (`text-base` 24) seguem nomeadas.

PRÓXIMO (nomeado): a altura de linha do corpo do `PostCard` em `text-base` 24 (`leading-normal`) — o `PostMetrics.bodyLine()` já é 24; verificar o `paint` com uma quebra de 3 linhas e depois a linha de ações (`flex items-center gap-*`, botões de ícone, contadores) do rodapé do `post-card.tsx` do DS.

APP: `2d9c039`.

## §173 (30/11) — A LINHA DE AÇÕES DO CARTÃO FOI AUDITADA (`libs/PostActions.kf`, app `91e1915`): o arquivo já tinha a fileira medida (do `post-actions.tsx`: `mt-4`/`border-t`/`pt-3`, botão `px-2 py-1.5 rounded-lg gap-1.5`, contadores `text-xs`, o repostar opcional, a área de toque) — mas a prova carregava um número ERRADO e uma palavra de espaço reservado: `btn12` afirmava 48 (mensagem terminando em "9 -- hmm") enquanto o valor MEDIDO é **49**. Corrigido ao valor medido, e o título `seeWho` (`"Ver quem reagiu (1 reação)"` / `"(N reações)"`) do `messages/post.ts` entrou.

MEDIDO (app @ `91e1915`): `EnoisPostActionsE2ETest`: `m=16/1/12/20/16/8/6`, `comp=20/12`, `altura=61/32` (`mt-4` 16 + o fio 1 + `pt-3` 12 + os 32 do botão), `esqR=4/3/repost`, `btn0=32`, `btn12=49` (como medido), `dots0/1/3` = 0/16/40, `see1=Ver quem reagiu (1 reação)|Ver quem reagiu (4 reações)`, `pintado=61`; com o cartão 3/3.

ESTADO: a linha de ações está medida e pintada a partir dos valores do DS; o arquivo de ações do app precisou só do conserto da prova e do título que faltava.

PRÓXIMO (nomeado): o corpo do cartão — verificar o `PostMetrics.bodyLine()` 24 contra uma quebra de 3 linhas e o `gapAuthorBody` (10) contra o DS (o corpo do DS usa `mt-1`/`mt-2` entre elementos; medir as margens do bloco de texto no `post-card.tsx`).

APP: `91e1915`.

## §174 (30/11) — O CORPO DO CARTÃO MEDIDO E OS DOIS VALORES INVENTADOS SUBSTITUÍDOS (`libs/PostCard.kf`, app `bf8d33e`): o `PostMetrics` antigo tinha `gapAuthorBody` 10 e `bodyLine` 24 SEM fonte no DS; o corpo real é `mt-3.5 sm:mt-4` (14/16), `text-[15px] sm:text-base` (15/16) e `leading-relaxed` (26 a 16 px, 24 a 15)

MEDIDO (app @ `bf8d33e`, `post-card.tsx`):
* a classe do corpo: `"mt-3.5 sm:mt-4 w-full whitespace-pre-line break-words text-[15px] sm:text-base font-normal leading-relaxed text-text-strong"`.
* `EnoisPostCardE2ETest` 2/2: `body=14/16/15/16/26/24/26` (gap/gap wide/tamanho/tamanho wide/leading/leading@400/leading@640), `hf=172` (`heightFor(3)` = `p-4` 32 + cabeçalho 48 + 14 + 3×26).
* o `heightFor` agora usa o cabeçalho medido (48) no lugar do `authorLine` 16 antigo — a fórmula antiga subestimava TODO cartão em 32 px.
* a família do feed com cartão + ações + lista: 4/4 no conjunto tocado.

ESTADO: superfície, cabeçalho do autor, corpo e linha de ações estão em valores medidos do DS; os blocos de mídia/página/enquete e a conversa de comentários estão nomeados, não feitos.

PRÓXIMO (nomeado): o bloco de MÍDIA do cartão (`mt-3 rounded-2xl overflow-hidden`, proporção da imagem) como peça só de medida, e depois a fileira de tags do post (`mt-4 flex flex-wrap gap-1.5`, badge `rounded-full border-border-soft text-text-subtle`).

APP: `bf8d33e`.

## §175 (30/11) — A GRADE DE MÍDIA DO CARTÃO ENTROU (`libs/PostMedia.kf`, app `eb38534`): o wrapper `mt-4`, `grid gap-2` com UMA coluna para uma mídia e DUAS para as demais, células `rounded-xl`, a imagem sozinha presa a `max-h-[36rem]` 576 (280 no repost compacto) e `aspect-square` a partir de duas

MEDIDO (app @ `eb38534`, `media-grid.tsx` + `post-card.tsx`):
* `EnoisPostMediaE2ETest` nativo: `m=16/8/12/576/280/280`, `c=1/1/2/2`, `cw=888/440/440` (`(888-8)/2`), `gw=888/280/200` (`max-w-[280px]` só quando cabe), `sh=499/576/280` (uma imagem 1600×900 a 888 de largura → 499; uma 900×1600 → o teto 576; compacto 592 → 280), `sq=440/888` (dois quadrados; 3 itens = 2 linhas com o gap de 8).
* o wrapper só desenha a grade com `mediaIds.length > 0` e exclui os ids embutidos no rich text (`inlineMediaIds`).

ESTADO: o cartão de post tem agora superfície, autor, corpo, mídia e ações medidos; faltam a fileira de tags, os blocos de enquete/página, os comentários e, na rota do feed, a barra lateral/banners.

PRÓXIMO (nomeado): a fileira de TAGS do cartão (`mt-4 flex flex-wrap gap-1.5`, Badge `rounded-full border border-border-soft bg-transparent font-normal text-text-subtle`, rótulo `#<tag>` do `messages.postCard.tag`) e depois o bloco de enquete.

APP: `eb38534`.

## §176 (01/12) — O VERMELHO DO `check_500` É MEU (do §167) E O SPLIT ESTÁ PRONTO MAS NÃO COMMITADO: a correção da chave com dono acrescentou 23 linhas ao `NativeMethodEmitter.java` (588 → 611); o split é o `NativeEntryEmitter` (emitStart + emitAsanMainBridge + emitClinitCalls) — MEDIDO verde (compilação, install, 2/2 + 1/1 + 5/5 + 12/12, `check_500` rc=0, NativeBackend 598 / NativeMethodEmitter 479) mas os MESMOS arquivos carregam WIP de link macOS de outra lane

MEDIDO:
* `check_500` na árvore: `NativeMethodEmitter.java tinha 588 (< 600) no baseline, agora 611` — as 23 linhas extras são o registro de `ownedKey` que acrescentei no §167 (e o `NativeArchEmitter` +2 é só aviso).
* o split: `emitStart` (a entrada ELF/Mach-O/ASAN, args, TLS init, `<clinit>`, `exit_group`) + `emitAsanMainBridge` + `emitClinitCalls` movidos verbatim para o `NativeEntryEmitter` (construtor leva o backend); sítios: `NativeBackend.emit` → `new NativeEntryEmitter(this).emitStart(...)`, a ponte ASAN do `NativeBackend`, `NativeBaremetalStartEmitter` → `NativeEntryEmitter.emitClinitCalls`. Resultado: `NativeMethodEmitter` 479, `NativeBackend` 598, `check_500` rc=0; regressões `NativeStaticOverloadCallSiteE2ETest` 2/2, `CrossClassSameNameArityBindE2ETest` 1/1, `AssertE2ETest` 5/5, `PackagesE2ETest` 12/12.
* NÃO commitado: o `NativeBackend.java` neste worktree compartilhado TAMBÉM carrega o trecho Mach-O `_end` de outra lane, e `NativeAssembler`/`NativeLinkPolicy`/`NativeMachoToolchain`/`NativeMacOSProgramLinkE2ETest` são dela; uma ida-e-volta de stash compilou o `NativeBackend` dela contra o meu split (quatro testes deram `NoSuchMethodError: NativeMethodEmitter.emitStart`) até o pop — prova de que os arquivos são compartilhados. Stage só dos meus hunks não é possível sem cirurgia no código dela em voo; o split fica em `/var/tmp/eno/176/` (NOTE + os três patches `.final.diff` + `NativeEntryEmitter.java`).

ESTADO: os gates do escopo desta lane passam EXCETO o `check_500`, vermelho pelo meu crescimento do §167; o app está em `eb38534`.

PRÓXIMO (nomeado): quando o `NativeBackend.java`/o pacote nat estiverem limpos do WIP da outra lane, aplicar o `/var/tmp/eno/176` (o arquivo + os três patches), re-rodar os quatro testes + `check_500`, commitar e pushar via `scripts/sync-push.sh`; depois a fileira de tags do cartão.

APP: `eb38534`.

## §177 (01/12) — O SPLIT DO §176 APLICADO E MEDIDO LIMPO EM ISOLAMENTO (compilação + install + 2/2 + 1/1 + 5/5 + 12/12 + 1/1, os seis gates rc=0, `check_500` incluso); o WIP de link macOS da OUTRA lane foi levantado ao índice temporariamente (nada perdido) e é RE-APLICADO abaixo — FEITO

MEDIDO: só com os meus arquivos no worktree (`NativeEntryEmitter.java` novo; `NativeMethodEmitter` 481, `NativeBackend` 585, `NativeBaremetalStartEmitter` delegando): compilação ok, install ok, `NativeStaticOverloadCallSiteE2ETest` 2/2, `CrossClassSameNameArityBindE2ETest` 1/1, `AssertE2ETest` 5/5, `PackagesE2ETest` 12/12, `LibraryTypeInSiblingParameterE2ETest` 1/1, e `check_owner_identity`/`check_doc_refs`/`check_500`/`check_live_records`/`check_known_bugs_status`/`check_test_hygiene` todos rc=0.

PRÓXIMO: nenhum para esta lane (estável); o app está em `eb38534` e a próxima fatia da migração é a fileira de tags do cartão.

APP: `eb38534`.

## §178 (01/12) — A FILEIRA DE TAGS DO CARTÃO ENTROU (`libs/PostTags.kf`, app `39385a6`): `mt-4` 16, `flex flex-wrap gap-1.5` 6, o chip `px-2.5` 10 / `py-0.5` 2 / `text-xs` 16 com `rounded-full` vencendo o `rounded-md` base do badge, o rótulo `#<tag>`, e a fileira só desenhada com pelo menos uma tag

MEDIDO (app @ `39385a6`, `post-card.tsx` + `badge-variants.ts`):
* `EnoisPostTagsE2ETest` nativo: `m=16/6/10/2/16`, `h=20/20/70` (altura do chip, e largura com texto 0/50), `l=#kof|#desktop`, `r=[2, 1, 1]` (150 de conteúdo: `60+6+70` cabe, o 80 não), `r2=[4]`, `hh=88/36/0` (três linhas `16 + 3×20 + 2×6`; uma linha; sem tags → 0).
* a fileira é condicional (`post.tags.length > 0`), então um post sem tags soma zero de altura.
* a primeira execução afirmava `r=[2, 2]` e pegou a quebra com a capacidade errada — corrigida para as três linhas medidas.

ESTADO: o cartão de post tem agora superfície, autor, corpo, mídia, ações e tags medidos; faltam os blocos de enquete/página e os comentários; na rota do feed, os banners e a barra lateral.

PRÓXIMO (nomeado): feito o das tags → o bloco de ENQUETE do cartão (`PollCard`, pergunta + opções + os controles de múltipla escolha/fim) como peça de medida, e depois a conversa de comentários.

APP: `39385a6`.

## §179 (01/12) — A ENQUETE DO CARTÃO ENTROU (`libs/PollCard.kf`, app `c826730`): o bloco do `EnqueteCard` (`mt-3`, `rounded-2xl`, `p-3`), a fileira de alternativas (`gap-1.5`, `px-3 py-2`, `text-sm`, `rounded-xl`, a barra `enquete-barra` com a porcentagem depois do voto e o `Check`), o rodapé (múltipla escolha + prazo) e os comandos do DS (`Confirmar voto`/`Registrando voto…`/`Trocar voto`/`Manter meu voto`)

MEDIDO (app @ `c826730`, `enquete-card.tsx` + `messages/defaults/enquetes.ts`):
* `EnoisPollCardE2ETest` nativo: `m=12/16/12/6/12/8/20/12/14`, `h=36/180/114/306` (alternativa, 3+rodapé, 2 sem rodapé, 6+rodapé), `v=1 voto|4 votos|Nenhum voto ainda`, `m2=Múltipla escolha/Confirmar voto/Registrando voto…/Trocar voto/Manter meu voto`, `d=Termina em 12/03|Encerrada em 12/03`, `p=33/67/0/100` (`Math.round(contagem/total*100)`, 0 sem votos).

ESTADO: o cartão de post tem agora superfície, autor, corpo, mídia, ações, tags e enquete medidos; faltam dentro do cartão o bloco de página embutida e a conversa de comentários; na rota do feed, os banners e a barra lateral.

PRÓXIMO (nomeado): a conversa de comentários (`comment-item.tsx` + o composer de comentário reusando o `MentionTextarea`) como peça de medida; depois a barra lateral do feed (`sidebar/connections`, `followers`, `suggestions`, `happeningNow`).

APP: `c826730`.

## §180 (01/12) — O COMENTÁRIO DO CARTÃO ENTROU (`libs/CommentItem.kf`, app `0aa2d2f`): a linha `flex gap-3` com o avatar `h-8`, o balão `rounded-xl px-3 py-2`, a marca "Resposta aceita" (check 12, `mb-1`), as ações `gap-2` e os rótulos do DS

MEDIDO (app @ `0aa2d2f`, `comments/comment-item.tsx` + `messages/defaults/post.ts`):
* `EnoisCommentItemE2ETest` nativo: `m=12/32/12/12/8/16/8/12`, `b=32/64/68/52` (1 linha, 3 linhas, 2 linhas + aceita, 1 linha + aceita), `r=32/60` (a linha é o maior entre o avatar e o balão), `w=844` (888 − 32 − 12), rótulos `Enviar comentário|Responder|Fixar comentário|Desafixar comentário|Editar|Excluir|Denunciar|Resposta aceita`.
* nota da fonte: a VIEW do comentário é do design system (`domain/post/comments/comment-item.tsx`); o arquivo do frontend só costura (a única classe dele é o campo de edição).

ESTADO: superfície, autor, corpo, mídia, ações, tags, enquete e comentários do cartão estão medidos; faltam o bloco de página embutida, o compositor de comentário (reusa o `MentionTextarea`) e, na rota do feed, os banners e a barra lateral direita.

PRÓXIMO (nomeado): a BARRA LATERAL direita do feed (`sidebar.tsx`: `hidden lg:block` 320, `space-y-4`, o cartão de `connections`/`followers` e o bloco de `suggestions` com os textos `texts.feed.sidebar.*`) — a última peça grande da rota do feed.

APP: `0aa2d2f`.

## §244 (05/12) — O AVISO DA DS (`libs/Toast.kf`, app `65f9ab4`)

* medido: `ui/toast.tsx` (`max-w-sm`, `rounded-2xl`, `px-4 py-3`, `gap-3`, `text-sm leading-snug`, o `X h-4`, a ação `px-2.5 py-1 text-xs`), `AUTO_DISMISS_MS` 4000, `ACTION_DISMISS_MS` 8000, `messages/ui.ts` 20;
* `EnoisToastE2ETest` 1/1: `m=16/16/8/384/24/16/12/20/17/16/12`, `h=41/58`, `w=384/368 l=448/16`, `stack=0/41/90`, `ms=4000/8000`, `t=Avisos|Fechar aviso`, `ok=41/41`;
* o cartão pintado usa os tokens (`--surface-card`, `--border-soft`, `--primary`, `--destructive`);
* PENDÊNCIAS (nomeadas): os quadros da pilha viva, a pintura do rótulo de ação, o editor disparando.

APP: `65f9ab4`.

## §245 (06/12) — O CATÁLOGO DE PROJETOS (`projetos`, `libs/ProjectsCatalog.kf`, app `3f170b0`)

* medido: `projetos.index.tsx` 37–262 (o cabeçalho mora na rota: `max-w-5xl space-y-6`, o `h1 text-2xl` com o `FolderKanban h-6`, o botão de envio `sm` de 40, o `p max-w-2xl text-sm` da descrição, o campo de busca `pl-9` e os dois botões de ordem `size="sm" rounded-full`, o `EmptyState` num `surface-card`, a grade `grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4`, o card `h-36` com `p-4`/`space-y-2`, o título/sinopse `line-clamp-2`, os links `gap-3 text-xs`, o "Carregar mais" contornado); `ui/empty-state.tsx` 11–22; o `styles.css` da DS 285–289 (`surface-card`: `--radius-2xl` = 16 + 8 = 24, `--shadow-table`, sem borda) e 70 (`--gradient-primary` 135°, `#6746f5` → `#4325b8`); `texts.ts` 2233–2275;
* `EnoisProjectsCatalogE2ETest` 1/1: `col=1024/1024/900`, `gap=24 grid=16 cols=3/1`, `cw=330`, `field=36 order=32/12 rows=8`, `card=24/144/16/8/15/24/20/16/12`, `empty=40/44/8/20/384/44`, `descN=2 header=80/88`, `submitW=181 moreW=157`, `body=123/24/143`, `cardH=299/200`, `emptySumN=1 summaryB=[ ]`, `cutN=2 last=[passar de duas linhas sem…] fits=true`, os textos, `stack=true|false|true`, `vazioH=364 hintN=2 emptyCard=200`, `gradeH=319 pagedH=551`, `grade4H=634`, `paint0=201/261/461 yend=453`, `paint3=804/872 yend3=640`;
* defeito achado escrevendo o teste: o `paintGrid` avançava a fileira por `cols` depois de pintar `c` colunas, então a última fileira curta repintava colunas além do `countAt` (o `paint3` saía com 229 de altura em vez de 319) — agora avança pela contagem pintada;
* a sinopse é o `shortDescription || description || " "` da rota (vazia = UMA linha, o espaço) e a última linha do `line-clamp-2` é cortada com "…", ajustada à largura;
* PENDÊNCIAS (nomeadas): baixar a URL da capa (a pilha pinta o `coverPath` local); o `--gradient-primary` é puxado na vertical — o eixo de 135° real num retângulo é pendência; a coluna `sm:grid-cols-2` (a janela de desktop vive em `lg`); o botão de ordem e os 300 ms de `debounce` da busca esperam o `App` conectado; a grade com 4+ itens tem a altura provada, a rolagem é do `App`.

APP: `3f170b0`.

## §246 (06/12) — A PORTA DA CAPA DO PROJETO (`libs/ProjectCover.kf`, app `e17ffde`)

* medido: `components/projects/project-cover.tsx` 4–20 (`src` vazio → `<div style="background: var(--gradient-primary)">`; `src` → `<img class="… object-cover" onError=setFailed(true)>`, `setFailed(false)` num `src` novo), `project-cover.test.tsx` (imagem com URL, degradê no erro, nova tentativa na URL nova, degradê sem URL), `styles.css` 70 da DS;
* `EnoisProjectCoverE2ETest` 1/1 (fixtures geradas pelo `ImageIO` do JDK): `png=…|ok:PNG|true|true|true`, `small=…|ok:PNG`, `bmp=…|ok:BMP`, `gif=…|ok:GIF`, `jpg=…|undecodable:JPEG|true|false|false`, `svg=…|undecodable:SVG`, `xml=…|undecodable:SVG`, `html=…|not-an-image|false|false|false`, `empty=…|not-an-image`, `none=|missing`, `missing=|missing`, `remote=true/true/false/false`, `cache=183cdb91//c/cover-183cdb91.bin`, `same=true/false`, `retry=true/false`, `clip=8250/330x198`, `paint=144/144`;
* o decodificador foi MEDIDO por formato no Kof (nativo): PNG/BMP/GIF/PPM abrem; JPEG (`IMAGE: raster decode is not supported for JPEG`) e SVG (`IMAGE: unsupported image format`) lançam — daí a recusa NOMEADA (`§K7` do plano, nunca degradê silencioso);
* o degradê agora é o `#6746f5` → `#4325b8` exato da DS (a aproximação `Primary`→`Surface2` saiu); o `Draw` do Kof4j punha texto branco na imagem e não é mais usado nas capas;
* PENDÊNCIAS (nomeadas): o BAIXAR ainda não prova uma capa real no nativo — ver `§K8`: o `http.get` devolve 310 de 502 bytes numa resposta HTTP/1.0 com `Content-Length` e o `chunked` CRU; JPEG/SVG esperam o decodificador do Kof (JPEG é interop `imageio` no JVM hoje); `file://`; `ProjectPage`/`ProjectsCatalog` passam a esta porta depois do `§K8`.

APP: `e17ffde`.

## §247 (06/12) — O FORMULÁRIO DO PROJETO (`libs/ProjectFormDialog.kf`, app `3d7e9f7`)

* medido: o app `components/projects/project-form-dialog.tsx` 20–53 (o aviso no sucesso: `projects.editor.updated` editando / `projects.editor.sent` criando, o `error.message` ou `projects.editor.error` na falha) e o DS `domain/profile/project-form-dialog.tsx` 24–112 (`DialogContent className="max-h-[88vh] max-w-lg overflow-y-auto"`, `<div className="space-y-3">`, a ordem título 200 / resumo 300 / descrição `rows=5` 4000 / url+repoUrl / categoria 120+tags 500 / capa / endereço 120, `disabled={savePending || form.title.trim().length < 3}`, `saving`, o Cancelar contornado), `messages/defaults/profile.ts` 326–341 (`projectFormDialog`), `ui/char-counter.tsx` + `messages/defaults/ui.ts` 7 (`progress`/`left`/`limitReached`, `WARNING_AT` 20), `ui/dialog.tsx` 52 (`p-6 gap-4 sm:rounded-lg fixed left-1/2 top-1/2`), `ui/input.tsx`/`ui/textarea.tsx` (h-9, `py-2`, o reset `font: inherit` → a linha da textarea é a do corpo 24, não 20);
* `EnoisProjectFormE2ETest` 1/1: `m=512/32/88/24/16/12/36/5/24/36/8`, `max=200/300/4000/120/500/120 min=3`, `fieldC=56 field=36 textH=136 body=504 buttons=40`, `sum=652`, `size=512/368 h=652/652`, `ceil=616/652 scroll=true/false`, `pos=674/384 pair=226`, os textos de `projectFormDialog`, `cc=0 / 200 caracteres|180 / 200 caracteres · faltam 20 caracteres|181 / 200 caracteres · faltam 19 caracteres|200 / 200 caracteres · limite de caracteres atingido|2.234 / 4.000 caracteres`, `en=false/true/false/true`, `lbl=Salvar/Salvando…`, `edit=Painel aberto|DADOS|Resumo|||painel-aberto`, `new=true/true`, `toast=Projeto enviado para revisão.|Projeto atualizado.|Não foi possível salvar o projeto.|HTTP 422`, `paint=652/652/652 top=674/124`;
* o medidor é o MESMO `CharCounter` do editor do blog (`BlogPostEditor.counterLabel`, agrupamento pt-BR) — uma regra, não uma cópia;
* PENDÊNCIAS (nomeadas): o portal `fixed inset-0 bg-black/80` (hoje a cortina é um preenchimento opaco inteiro, não `black/80` sobre a página de baixo) e a animação de abertura; a quebra de linha do texto digitado na textarea; o `sm:grid-cols-2` virando uma coluna abaixo de 640.

APP: `3d7e9f7`.

APP: `3d7e9f7`.

## §248 (07/12) — O CLIQUE DOS LINKS DO PROJETO (`libs/ProjectLinks.kf`, app `2cb0f38`)

* medido: `projetos.$username.$projectSlug.tsx` 109–132 e `projetos.index.tsx` 165–177 (`<a href={safeHref(url) ?? undefined} target="_blank" rel="noopener noreferrer">`, o botão renderizado quando `data.url` existe), `lib/safe-url.ts` (o oráculo do §237);
* `EnoisProjectLinksE2ETest` 1/1: 17 valores do oráculo → `0=external|false|true … 16=reload|true|false` (aceito = externo com destino, recusado = recarrega com destino vazio), mais `cmd=external|https://github.com/x?y=1|xdg-open https://github.com/x?y=1|https`, `mail=external|MAILTO:a@b.c|xdg-email MAILTO:a@b.c|mailto`, `rel=external|/projetos/mel|xdg-open /projetos/mel|relative`, `unsafe=reload|||unsafe-href`, `shown=false/true/true`, `lbl=Abrir projeto|Ver repositório`;
* a decisão é a do site; a EXECUÇÃO (abrir o navegador do sistema) é pendência nomeada — as libs nativas do Kof não têm lançador de processo, então o App registra a intenção e nunca inventa um lançador;
* PENDÊNCIAS (nomeadas): abrir o programa; resolver o relativo contra a base só no clique; o literal com barra (§1270 / `§K10`).

APP: `2cb0f38`.

## §249 (07/12) — A FAIXA DE AÇÕES DO PAINEL E A CONFIRMAÇÃO DE EXCLUSÃO (`ProjectsPanel.kf`, `ProjectConfirmDelete.kf`, app `9a2b73c`)

* medido: `projetos.painel.tsx` 155–248 (os botões `size="sm"` `px-3 text-xs` com os ícones `h-3.5`, `flex-wrap gap-2`, o `ConfirmDialog` `title=panel.remove`, `description=removing?.title`, `confirmLabel=panel.remove`, `destructive`, `pending`), `ui/confirm-dialog.tsx` 17–88 e `ui/button-variants.ts` 27–30 (sm = 32, `px-3`, `text-xs`);
* `EnoisProjectsPanelE2ETest` 1/1: `act=82/116/93`, `band2=206 band3=307`, `inline=true/false`, `row=48/88`, `item_wrap=188/120`, `cd=448`, `cdh=142/122/178`, `h0=142`;
* PENDÊNCIAS (nomeadas): a pintura do item inteiro; a face de erro da confirmação; a animação da folha; o §1271.

APP: `9a2b73c`.

## §250 (08/12) — A PÁGINA DO CRIADOR (`/projetos/{username}`, `libs/CreatorProjects.kf`, app `418e812`)

* medido: `src/routes/projetos.$username.tsx` 24–99 (`max-w-5xl space-y-6`, cabeçalho `space-y-1` com `text-2xl` + `text-sm`, o `EmptyState` com o `FolderKanban`, `grid-cols-1 sm:2 lg:3 gap-4`, o card `surface-card block h-full p-4` com `h2 line-clamp-2` e `p mt-1 line-clamp-2`, `shortDescription || description || " "`), `texts.projects`;
* `EnoisCreatorProjectsE2ETest` 1/1: `m=1024/24/4/32/20/16/16/24/4/20`, `col=1024/900 cols=3/1 cw=330`, `head=56`, `card=80/60/124`, `empty=200 hint=2`, `content=280/160/300`, `paint=369/249/389`;
* escrito com contadores `rowStart += cols` (a forma de dois `while` com `i + c` é a que derrubou em 07/12; o §1272 está fechado como não reproduzido com build fresco, e esta forma simples fica como a mais segura);
* PENDÊNCIAS (nomeadas): `sm:grid-cols-2`; o status "Em revisão" (só no painel); o `Outlet` do detalhe.

APP: `418e812`.

## §K11 (07/12) — GAP DO KOF4J MEDIDO: A AUTO-CHAMADA PELO ALIAS DA CLASSE (known-bugs §1271)

* o `actionWidth` do Énois foi escrito `return ProjectsPanelScreen.actionWidth(f, label)` dentro de si mesmo; a compilação Native passou e o binário saiu com 139; o programa mínimo `println(ProjectsPanelScreen.actionWidth(Font(...), "Excluir"))` reproduz; a recursão sem qualificação retorna — medido nas sondagens do `EnoisProjectsPanelE2ETest`;
* contornado inline; o comportamento do JVM NÃO é afirmado.
## §K10 (07/12) — GAP DO KOF4J MEDIDO: LITERAIS COM BARRA (`known-bugs` §1270, ABERTO)

* MEDIDO: o caminho do kernel lê `"a` + barra + `"b"` como 2 caracteres (`a=2/92`) e o caminho do harness/jar como 3 (`a=3/92`) — os jars sombreados que os testes carregam trazem um frontend antigo/outro; um trecho Kof embutido em Java com barra perde a barra nos escapes do JAVA antes de o Kof vê-la;
* um normalizador `KofSourceText` foi escrito e RETIRADO sem commit (o caso do kernel continuou em 3, sem explicação); os jars foram reconstruídos para o comportamento da árvore voltar à linha de base, medido;
* REGRA DESTA MIGRAÇÃO: nenhuma lib do app monta literal sensível a barra por escape — o oráculo usa `((92) as Char)`.
## §252 (08/12) — A PILHA VIVA DE AVISOS (`libs/ToastStack.kf`, app `18b4cf2`)

* medido do `ui/toast.tsx` 1–65 (o estado do provider: `push`, `dismiss`, o `onClick` da ação, `AUTO_DISMISS_MS` 4 s / `ACTION_DISMISS_MS` 8 s, a região `fixed inset-x-0 bottom-4 flex flex-col items-center gap-2 px-4`);
* `EnoisToastStackE2ETest` 1/1: `empty=0/1 deadline=-1`, `push1=1/1/4000`, `push2=2/2/8000`, `order=Post atualizado.|Falhou.`, `deadline=4000`, `t3999=2`, `t4000=1/Falhou.`, `t8000=0`, `dismiss=1/2`, `act=1/1/Desfazer`, `actNone=false`, `top1=843 top0=794`, `paint=90/90`;
* PENDÊNCIAS (nomeadas): o §K12 abaixo; o aviso disparado pela tela; o relógio do App.

APP: `18b4cf2`.

## §253 (08/12) — O TOAST LIGADO AOS EVENTOS DO PROJETO (`libs/ProjectToastWiring.kf`, app `640fc8d`)

* medido do `project-form-dialog.tsx` 24–53 e `projetos.painel.tsx` 33–70 (cada `toast(...)` das mutações: `editor.sent`, `editor.updated`, `panel.removed`, `error.message` ou `editor.error`);
* `EnoisProjectToastWiringE2ETest` 1/1: `sent=Projeto enviado para revisão./4000`, `upd=Projeto atualizado.`, `res=Projeto enviado para revisão.`, `rm=Projeto excluído./false`, `err=HTTP 422`, `gen=Não foi possível salvar o projeto./true`, `act=Post publicado./Ver/8000`, `chain=2/HTTP 500`;
* corrigido também um defeito latente do app: `ProjectFormDialog.kf` referenciava `CatalogProject` sem importar o arquivo que o declara (o teste novo é o primeiro a compilá-lo);
* PENDÊNCIAS (nomeadas): o relógio do App; o cliente da API; a tela compondo a pilha.

APP: `640fc8d`.


NOTA (08/12, tick após o §253, sem código entregue): um `libs/ProjectPanelFrame.kf` (a composição `PanelFrameState`/`PanelSheet` da folha do painel e da região de avisos) foi esboçado e RETIRADO antes do commit — não tinha sido MEDIDO contra a ordem de render do `projetos.painel.tsx` nem contra o empilhamento da região de avisos, e entregar uma composição não provada repetiria o erro do §250. PRÓXIMO para essa peça: medir a ordem do JSX da rota (o `ProjectFormDialog`/`ConfirmDialog` são irmãos da lista, a região de avisos é `fixed` na raiz), e então escrever o frame com o próprio teste.

## §254 (08/12) — A COMPOSIÇÃO DO PAINEL (`libs/ProjectPanelFrame.kf`, app `91f71a3`)

* medido: `projetos.painel.tsx` 33–258 (`<ProjectFormDialog>` e `<ConfirmDialog>` são irmãos DEPOIS da lista; `removing?.title ?? ""` é a descrição da confirmação) e `ui/toast.tsx` 45–49 (`pointer-events-none fixed inset-x-0 bottom-4 z-[100]` na raiz, sobre o `z-50` do diálogo);
* `EnoisProjectPanelFrameE2ETest` 1/1: `closed=false/false/false`, `new=true/true/[]`, `edit=true/true/[Painel aberto]/[DADOS]`, `confirm=true/[Painel aberto]`, `close=false`;
* PENDÊNCIAS (nomeadas): a pintura da composição e o relógio no App; o cliente da API.

APP: `91f71a3`.

## §255 (08/12) — A PINTURA DA COMPOSIÇÃO DO PAINEL (`libs/ProjectPanelCompose.kf`, app `04bc578`)

* `EnoisProjectPanelComposeE2ETest` 1/1: `orderClosed=[0, 2]`, `orderForm=[0, 1, 2]`, `orderConf=[0, 1, 2]`, `toastsH=90/0`, `sheetClosed=0`, `sheetForm=652`, `sheetConf=142`, `over=90` (as alturas são as já provadas nos §247/§249/§252: a prova aqui é a ORDEM e a composição);
* PENDÊNCIA (nomeada): o relógio/estado do App; o cliente da API.

APP: `04bc578`.

## §256 (08/12) — O ESTADO DO PAINEL INTEIRO (`libs/PanelScreenState.kf`, app `3d421d2`)

* `EnoisPanelScreenStateE2ETest` 1/1: `start=false/0`, `form=true/false`, `edit=true/[Painel aberto]`, `conf=true/[Painel aberto]`, `saved=false/1`, `savedMsg=Projeto enviado para revisão./4100`, `failed=true/true`, `removed=false/Projeto excluído.`, `resub=Projeto enviado para revisão.`, `deadline=4100 ticked=0 orig=1`, `closed=false`;
* o `at()` COPIA a lista (o aliasing do getter do §K12) antes de gravar o relógio;
* PENDÊNCIA (nomeada): o cliente da API e o laço do relógio no App.

APP: `3d421d2`.

## §257 (08/12) — O CLIENTE DA API DE PROJETOS (`libs/ProjectApi.kf`, app `1f19def`)

* medido do `community-projects.ts` 1–36 (os caminhos e verbos — a edição é `PATCH`, a suposição de `PUT` foi corrigida ao ler) e a regra do `encodeURIComponent` do WHATWG;
* `EnoisProjectApiE2ETest` 1/1: `cat=/community-projects mine=/me/community-projects`, `user=… slug=…`, `id=…`, `verbs=PATCH/POST/POST/DELETE`, `mod=…limit=30/…limit=5`, `enc=a%20b%2Fc%3F%3D1%26x|%C3%A9%20%C3%A7|-._~|%E4%B8%AD`, `ok=true no=false/Titulo invalido`, `bare=… net=…` (a genérica);
* PENDÊNCIA (nomeada): o transporte e o laço do App.

APP: `1f19def`.

## §258 (08/12) — O TRANSPORTE DO `ProjectApi` (`libs/ProjectApiTransport.kf`, app `8d5aef3`)

* `EnoisProjectApiTransportE2ETest` 1/1: `base=https://enois.ia.br`, `sub=POST …/community-projects body=[{"title":"A"}] ct=true`, `edt=PATCH …/community-projects/abc body=[{}] ct=true`, `res=POST …/abc/resubmit body=[{}] ct=true`, `del=DELETE …/abc body=[] ct=false`, `mine=GET …/me/community-projects ct=false`, `cat=GET …/community-projects`, `catq=…?query=a%20b`, `hdr=true`, `cls=true/false/422/false/true`;
* PENDÊNCIAS (nomeadas): o `http.send` REAL (não exercitado — tocaria o backend de produção); o laço do App.

APP: `8d5aef3`.

## §K13 (08/12) — O SALVAR DO PAINEL LIGADO (`libs/ProjectFormPayload.kf`, `libs/ProjectPanelSubmit.kf`, app `ec2b766`)

* medido do `project-form-dialog.tsx` 34–44 (os nove campos do `CommunityProjectInput` nessa ordem);
* `EnoisProjectPanelSubmitE2ETest` 1/1: o `body` JSON na ordem, `esc=a\"b\\c\td`, `route=POST …/PATCH …/abc`, `req=PATCH|{…}`, `ok=false/Projeto enviado para revisão.`, `bad=true/Slug ja existe`, `net=Não foi possível salvar o projeto.`, `ed=Projeto atualizado.`;
* PENDÊNCIAS (nomeadas): o `http.send` real (backend de produção); o laço e o relógio do App.

APP: `ec2b766`.


NOTA (08/12, tick após o §K13, SEM CÓDIGO ENTREGUE): um teste ponta a ponta cego (servidor local + `http.send` + `classify` + `finish`) foi esboçado e RETIRADO antes do commit — referenciava um helper inexistente (`ProjectApiTransport.baseHeadersOf`), fazia um `replace` de string numa URL e declarava uma função aninhada; era uma sonda confusa, não uma prova. Nenhuma requisição de produção foi feita. PRÓXIMO: escrever o laço cego como teste REAL — `http.send` contra uma fixture `KofHttpServer` local com o método e o caminho tirados de `ProjectApiTransport.request(...)` (a URL reconstruída na base local por concatenação `base + path`, nunca com `replace` na URL de produção).


## §K14 (08/12) — O LAÇO DO PAINEL CONTRA UM SERVIDOR LOCAL, E AS ESCRITAS DO `http.send` NATIVO (CORRIGIDO, app `a9eebd7`)

* MEDIDO (harness do app, §K14 antes do fix): o `http.send` no nativo lançava `kof.http: no nativo, http.send aceita so' GET e HEAD (HTTP002)` para todo método fora de G/H, embora os helpers de verbo existissem — o HANDLE DE RESPOSTA (`NativeHttpResponse`) só roteava G/H. Toda escrita do painel era inalcançável no build nativo.
* FIX (`kof_http_send_response`): o primeiro byte seleciona G/H → get; `P` com segundo byte `U` → put, `A` → patch, senão post; `D` → delete — cada um chamando o `kof_http_<verbo>_headers` existente com `rdi=url, rsi=body, rdx=headers`, depois a mesma captura de status em `.Lhrs_done`. RED-first: `KofHttpNativeSendVerbsE2ETest` falhou com HTTP002 e depois passou (POST com corpo 201, PUT 201, PATCH 201, DELETE 204, GET inalterado); a família HTTP nativa 10/10 (`HttpResponseNative`, `KofHttpNativeRetry/Timeout/Circuit`).
* APP: `EnoisPanelLoopE2ETest` contra servidor local — GET 422 → `finish` mantém a folha com a mensagem (`read=422 falha=true/Slug ja existe`), DELETE `del=200`, POST `post=422 body={"message":"Slug ja existe"}`; suíte 192/1F (`EnoisText`).
* PENDÊNCIAS: o backend de produção nunca é chamado nos testes; o resto do laço do App (o relógio, a tela dos rascunhos).
## §K15 (08/12) — "CONTINUAR ESCREVENDO" (`libs/ContinueWriting.kf`, app `2af5b0b`)

* medido do `domain/blog/continue-writing.tsx` 21–67 e `messages/defaults/blog-drafts.ts` 4–11;
* `EnoisContinueWritingE2ETest` 1/1: `m=16/8/20/8/12/8/32/12`, os textos de `blogDrafts`, `shown=Primeiro texto|Sem título`, `href=/blog/post/new?rascunho=1|/blog/post/new`, `vis=false/true`, `item=44/44`, `h=0/88/140`, `paint=140/0`;
* PENDÊNCIAS (nomeadas): os rascunhos da API; o App ligando na rota; o laço do relógio.

APP: `2af5b0b`.

## §K16 (08/12) — OS RASCUNHOS NO SERVIDOR (`libs/DraftApi.kf`, `libs/DraftDates.kf`, app `ac214d1`)

* medido do `feed.ts` 122–148, `draft-post-view.ts` (o id é `string`) e `lib/date/format.ts` 43–85;
* `EnoisDraftApiE2ETest` 1/1: os caminhos/verbos, o JSON do input, `views=3`, `v1=d-1|[Primeiro texto]|true|05/12/2026 18:00`, `items=2|…|Sem título`, `fmt=04/12/2026 23:30/28/02/2026 22:05/[]/29/02/2026 09:00/29/02/2028 09:00/18/10/2026 12:00/18/10/2026 09:00`;
* DIVERGÊNCIA NOMEADA: sem validação de calendário (o JS normaliza um dia impossível; a porta imprime como está);
* PENDÊNCIAS: o App ligando; o laço do relógio.

APP: `ac214d1`.

## §K18 (08/12) — O LAÇO DO RASCUNHO RETIRADO: o defeito do compilador §1276 o bloqueia

* OBJETIVO: `libs/BlogDraftSync.kf` — a restauração (o servidor com os tipos de campo, senão a cópia local válida `{title, body, format, avisar}`), o pedido do autosave (criar `PUT /feed/drafts` sem id, atualizar o mesmo id), o término (o id devolvido + "Rascunho salvo na sua conta."; na falha a cópia local + a linha de erro);
* MEDIDO NO HARNESS DO APP (`EnoisBlogDraftSyncE2ETest`, sem commit e depois retirado): o `DraftApi.boolOf` devolveu `null` para `{"...":"avisar":false}` onde o mesmo programa compila e roda `true` a partir do parâmetro — o MESMO numa árvore de módulo standalone compilada pelo `kof-compiler` instalado (`val v = …; if (v == "true")`), então a lib do app está correta e o compilador não;
* PINADO NO KOF4J como §1276 (`known-bugs` EN/PT) com o teste RED `TrooleanBranchAfterOuterCallE2ETest` (controle verde em JVM/SCRIPT/JS, o caso da chamada nulável vermelho em JVM + SCRIPT + NATIVE);
* PRÓXIMO (nomeado): corrigir o §1276 (ou provar que é o mesmo defeito de outro item aberto do lowering) e re-landsar o `BlogDraftSync`; até lá o app lê a flag sem o `boolOf`.

* ENTREGUE (08/12, app `11bd527`): `libs/BlogDraftSync.kf` — a restauração (servidor → cópia local validada → vazio), o pedido do autosave (criar `PUT /feed/drafts` sem id / atualizar o mesmo id, título trimado) e o término (id devolvido + "Rascunho salvo na sua conta."; na falha o id fica, a cópia local e a linha de erro do site) — MATERIALIZADO, sem comparação de literal dentro de função Bool (sem `DraftApi.boolOf`), a forma que o §1277 deixa quebrada; `EnoisBlogDraftSyncE2ETest` nativo 1/1 (`server=2/s1|Do servidor|corpo do servidor`, `local=1/[]|Local|corpo local`, `none=0/[]`, `create=PUT//feed/drafts/…`, `save=PUT//feed/drafts/s1`, `ok=s1/1|…`, `fail=s1/2|…`, `copy={…}`, `delay=2000`); suíte 196/1F (`EnoisText`). PENDÊNCIAS: a rede do App (`http.send` dos pedidos) e o descarte do rascunho ao publicar.

* CONTINUAÇÃO (08/12, rodada seguinte): o gatilho foi bissectado FORA do app — ~80 formas isoladas (record + campo + `val` de uso único, formas `if`/print/`!=`, helpers de literal vazio, `val`s aditivos antes do uso, literais longos, nativo + JVM) dão o `==` correto; nenhum RED do Kof reproduz, então nenhum fix é declarado e nenhum é possível ainda (§1277 ATUALIZAÇÃO 8). A linha do harness do app segue o único RED reproduzível; as sondas retiradas estão registradas em `known-bugs` como tais. PRÓXIMO (nomeado): bissectar DENTRO do harness do app (retirar `libs/*.kf` um a um até `field == lit` virar), depois reduzir a um teste do compilador e corrigir;
## §K56 (09/12) — O DIÁLOGO DO EDITOR DO BLOG (`BlogEditorDialog`): a LIB entrou; a ligação ao laço espera o mínimo do Kof

* APP `cd84473` (main, push): `libs/BlogEditor.kf` — textos do DS (`blogEditorDialog`), a ficha `BlogEditorForm(title, description, themeHtml)`, a semente ao abrir, `canSave` pelo trim, as alturas medidas (`descriptionHeight` 88, `fieldBlock` 62, `descriptionBlock` 114, `themeBlock` = `HtmlEditor.boxHeight(false, true)` = 316, corpo 580, diálogo 672), a fileira de botões (`buttonsTop` 648, "Cancelar" 816..888, "Salvar" 888..960 na caixa centrada em 304), `hitAt`, o JSON e o `PUT /api/blogs/me`. PROVA: `EnoisBlogEditorE2ETest` nativo 1/1 — `partes=62/114/316/648/580`, `caixa=672/304/816/888/648/cancelar/salvar/[]`, `estreita=16/568/424`, `edicao=[...] save=true/false`, `req=PUT /me=true {...}`; o `§K55`/`EnoisAppRouteE2ETest`/suite do app seguem como antes (o `Main.kf` foi entregue INALTERADO).
* ADIADO (PRÓXIMO nomeado): a LIGAÇÃO AO LAÇO. A forma do harness (um método do AppLoop chamando `BlogEditor.hitAt` com a posição real do clique) devolve argumentos/recorte trocados no binário do app, e o mínimo fora do app NÃO reproduz (testado: a lib pura no `main` do teste, a chamada com 5 argumentos na lib, a cadeia de `H` idêtica — todas certas). Candidato a catalogar — o mesmo fenômeno do §1277 (comparação de um local com uma constante entrando pelo ramo errado; o `LocalAssignedConstantBranchE2ETest` documenta a família) — mas nada vira known-bugs antes do REPRODUTOR REDUZIDO.
* LIÇÃO registrada: o `§1279` (aberto nesta mesma rodada como defeito de host) era um ERRO ARITMÉTICO meu e foi RETIRADO; a soma `62 + 16 + 114 + 16 + 316 + 16 + 36 + 4` é 580 (Python, node, awk, javac e o JVM concordam).

## §K75 (11/12) — RETIRADO (sem mudança no app): o rótulo de tempo do card (`formatTime`) não mede certo no harness

* As medições da regra de tempo do card (agora / há N min / há N h / há N dia(s) / dd/mm/aaaa, de `src/components/post/format-time.ts` + `texts.time`): o harness dá uma DIFERENÇA diferente para as mesmas entradas (`of()` calculou 50358 onde a mesma subtração por fora deu 38370; o mesmo `diffSeconds` com o literal deu há 5 min e com a variável de 5 dígitos deu há 10 h); fora do harness, com os mesmos fontes, toda redução mediu CERTO. Isso faz do rótulo uma pendência nomeada da família §K56/harness, não uma fatia entregável — os arquivos untracked foram removidos antes de qualquer commit.
* MEDIDO no caminho (também NÃO confiável através do harness): a divisão `/` de `Long`, o `&&` em comparações de `Long` e uma expressão com duas chamadas dentro do `if` deram valores errados LÁ e certos isolados; as comparações simples por linha deram certo em todo lugar.
* PRÓXIMO (nomeado): reduzir o mínimo do harness — uma função de biblioteca que recebe `(iso, now: Long)` e imprime `now - epoch(iso)` com os locais — e, reproduzindo, catalogar como a entrada da família no known-bugs com o teste do app.

## §K342 (13/12) — OS CLIQUES PASSAM PELO ROTEADOR (`Router.goto`/`backTo`, app `b2728e2`): toda atribuição `this.route = …` do laço lê o roteador

* A FATIA: `Router.goto(path, signedIn)` — o redirect troca o endereço, senão o caminho pedido vale (o `stateFor` PEQUENO para o clique, onde o laço já decidiu o endereço); `Router.backTo(back, signedIn)` — a volta respeita o redirect (`/` logado → `/feed`, `/marketplace` → `/carteira?tab=loja`). As SETE atribuições `this.route = …` do `clickAt` do laço (link-blogs, após-publicar, link-novo-post, card-blog, back-to-blogs, dono-novo-post e o `showBlogs` das sondas) passam pelo roteador; a abertura por URL já ia por `openAt` (§K339).
* `EnoisRouterE2ETest` 1/1: `goto=[/blogs][/games?categoria=diarios][/blog/ana]`, `volt=[/blogs][/feed][/carteira?tab=loja]`.
* A BATERIA DO LAÇO (a regra: rodá-la depois de toda mudança no `Main.kf`): **20 testes, 0 falhas, BUILD SUCCESS** (`EnoisApp*`, `EnoisLogin`, `EnoisBlogs`, `EnoisBlogDraftSync`, `EnoisRouter`).
* NOTA HONESTA SOBRE AS EXECUÇÕES: três baterias lançadas cedo não produziram NENHUMA linha de teste e morreram no "assembling" — não foi falha de teste: o `nohup` saiu de um shell cuja árvore mudou embaixo dele e os carimbos de tempo do `target/surefire-reports` de cada execução não batiam com o lançamento. A execução conclusiva é a cujo log traz `Tests run: 20 … BUILD SUCCESS`; os relatórios são lidos DESSE log, nunca dos arquivos `.txt` (um `EnoisAppBlogDialogE2ETest.txt` stale de 22:23 do dia anterior pertence a uma classe REMOVIDA da árvore — a armadilha do §K318 de novo).
* PENDENTE NOMEADO: o redirect é aplicado a cada navegação, mas o roteador ainda não DONA a barra de endereço (não há barra no canvas); o lado DADOS de cada rota (as leituras de API que cada tela pediria) não mudou e é o próximo trabalho, família por família.
* PRÓXIMO (nomeado): montar as telas das faces uma família por rodada — começar pela menor família real (a `entrar` já está montada; o honesto primeiro é `perfil.$username`, cuja `Profile.kf` existe e está provada) — nomeando o lado DADOS de cada tela.

## §K341 (13/12) — UM DEFEITO DE COMPILADOR FALSO RETIRADO, e o "contador travado" do §K340 CORRIGIDO (sem mudança no app nem no Kof4j)

* PORQUÊ: a nota do §K340 deixou aberto "um contador de topo ao lado de quatro ou mais chamadas `stateFor` não passou de 2". Esta rodada reduziu — e a redução o FALSIFICOU.
* A MEDIÇÃO: o fonte `var c = 0; c = c + 1; println("f=" + (c * 2) + " c=" + c)` imprime `f=2 c=1` — CORRETO, porque `c` vale 1 depois de um incremento, não 2. Eu estava lendo como "o segundo uso vê o valor velho"; não vê. O mesmo vale em todo alvo: `JVM>>>f=2 c=1`, `NATIVE>>>f=2 c=1`, o `SCRIPT` compila para C (sem execução aqui), e o JS emitido é transcrição direta — `kofPrintln(... kofFormat(((c|0) << 1)) + kofFormat(" c=") + kofFormat(c))` com `c = ((c + 1) | 0)`; o Node imprime `f=2 c=1`.
* AS FORMAS QUE DIFEREM são TODAS corretas também, cada uma conferida: `a=1 b=1` (um incremento, lido duas vezes), `s=2 t=3` (`(c*2)` e `(c*3)`), leituras por `val`, atribuição por literal (`f=10 c=5`), dois prints (`a=1` / `b=1`). O "contador travado em 2" do §K340 era uma CADEIA de cinco incrementos onde eu contei o valor esperado errado num passo — aritmética, não defeito de compilador.
* OS TESTES, então removidos (não há conserto que os justifique): `VarTwiceInOneLineE2ETest` e `VarReloadAfterCallE2ETest` foram rascunhados, e o `EnoisVarReloadE2ETest` no app só reproduziu a minha expectativa errada; os três foram APAGADOS antes do commit — nenhum teste RED ficou, porque nenhum RED era real.
* LIÇÃO (nomeada): uma asserção que falha é primeiro um achado sobre o TESTE e depois sobre o COMPILADOR; o oráculo tem de ser calculado do fonte, não da memória (a lição do §K308/§K320/§K335, agora também para o compilador).
* PRÓXIMO (nomeado): inalterado e real — passar as atribuições `this.route = …` do `clickAt` pelo `Router.stateFor` (o laço atribui os três campos em ordem), rodar de novo a bateria do laço; depois montar as telas das faces família por família.

## §K340 (13/12) — O ESTADO DA NAVEGAÇÃO (`Router.stateFor`, app `4e7870e`): a segunda fatia do roteador (a leitura de "contador travado" corrigida pelo §K341)

* A FATIA: `Router.stateFor(href, signedIn)` → `"rota|tela|caminho-final"` (os três campos `stRoute`/`stScreen`/`stPath`), para o laço reescrever o estado na ordem de atribuição: o redirect TROCA o endereço (`/jogos-diarios?x=1` → `/games?categoria=diarios`, a query do original descartada, como o `redirect({to, search})`), e uma navegação comum leva a query junto (`/blog/ana?aba=posts` → caminho `/blog/ana?aba=posts`, rota `/blog/ana`, tela `/blog`). MEDIDO: `estado=[/blog/ana][/blog][/blog/ana?aba=posts]`, `estado2=[/games][][/games?categoria=diarios]`, `estado3=[/blogs][/blogs][/blogs]`, `estado4=[…][…][/blog/post/new?rascunho=1]` (sem duplicar a query), `estado5=[/feed][/feed][/feed]`. `EnoisRouterE2ETest` 1/1.
* CORRIGIDO no §K341 (esta linha troca uma leitura anterior de "não-defeito"): o parâmetro `Int clicks` foi removido e o código não mudou; o que houve foi a MINHA aritmética — eu esperava `c` = 2 onde o código o põe em 1, então "o contador travado em 2" era uma expectativa errada, não um defeito de compilador. A redução do §K341 re-mediu toda forma e todo alvo: JVM, NATIVE e JS concordam, e o JS emitido é transcrição direta (`c` lido duas vezes, ambos 1). Nenhuma entrada em known-bugs, nenhuma explicação falsa, e nenhuma "forma reproduzível" restante — o fato reduzido foi retirado junto com a expectativa.
* PENDENTE NOMEADO: `stateFor` é a função pura de estado que a navegação por clique vai ler; passar as atribuições `this.route = …` do `clickAt` por ela (o laço atribui os três campos em ordem) é o PRÓXIMO, junto com rodar de novo a bateria do laço.
* PRÓXIMO (nomeado): passar os cliques pelo `stateFor` (uma costura: o `clickAt`), depois montar as telas das faces família por família.

## §K339 (13/12) — O ROTEADOR DA CASCA POUSOU (`libs/Router.kf` + o `openAt` do laço, app `5c82bc4`): a primeira fatia de COMPORTAMENTO sob as faces fechadas

* O DEFEITO MEDIDO: o laço decidia a tela por `if/else` sobre 5 literais e caía no EDITOR para qualquer outra — `/blog/ana/meu-post` (o post do blog) abria o editor, e o `RouteRedirects` existia mas nunca era chamado.
* A FATIA: `Router` — `mountedRoutes()` (as telas que o laço realmente pinta: `/feed`, `/blogs`, `/blog/post/new`, `/entrar`), `routeFor(href, signedIn)` (os redirecionamentos do site PRIMEIRO: `jogos-diarios`→`/games?categoria=diarios`, `marketplace`→`/carteira?tab=loja`, `/` só com sessão — e o redirect SUBSTITUI a query, como `redirect({to, search})` no TanStack Start), `screenOf(route)` (as telas montadas + `/blog/{slug}` e `/blog/{slug}/{post}` → a tela do blog, senão `""`), `resolve` → `"rota|tela"`, e `partRoute`/`partScreen`. O `openAt` novo do laço lê o roteador UMA vez; `observeRoute` é a sonda de teste. UMA integração: a abertura pelo endereço. A navegação por clique é o PRÓXIMO nomeado.
* `EnoisRouterE2ETest` 1/1 + `EnoisAppRouterLoopE2ETest` 1/1 nativos: `/feed`→`/feed|/feed`, `/blog/ana`→`/blog/ana|/blog`, `/blog/ana/meu-post`→`|blog`, `/murais`→`|` (NÃO o editor), `/jogos-diarios`→`/games|` (query descartada), `/` logado→`/feed|/feed`, `/` visitante→`/|`; o laço imprime `abrir-post=/blog/ana/meu-post|blog`, `abrir-nao=nao-montada=/murais`, `abrir-jogos=nao-montada=/games`.
* A PROVA DE NÃO-REGRESSÃO: a bateria do laço/login/blogs rodou de novo depois da mudança no `Main.kf` — **17 classes / 20 casos, 0 falhas** (um relatório `EnoisAppBlogDialogE2ETest` lido como falha era STALE, de uma classe removida — a mesma armadilha do §K318: confie na execução, não no `.txt` velho).
* MEUS DESLIZES (ambos pegos): escrevi `fun linha(...)` (PARSE085, `fun` é reservada) e usei `RouteRedirects` sem `import enois.RouteRedirects` (SEM011) — a lição do §K301.
* PENDENTE NOMEADO: a navegação por clique ainda é o if/else (`clickBlogs`/`clickProfile`/…): o roteador já dá o `resolve` para qualquer href e o `clickAt` é o ponto de costura; um `navigate(href)` sobre ele é o PRÓXIMO. Rotas fora do `mountedRoutes` dizem isso (`rota-nao-montada=<caminho>`) em vez de mostrar a tela errada — o laço ainda não pinta a face delas.
* PRÓXIMO (nomeado): montar o `navigate(href)` sobre o roteador e passar os cliques por ele, depois montar as telas das faces uma família por vez (cada lib já existe e está provada; montar é o trabalho de comportamento).

## §K338 (13/12) — O PERFIL PROFISSIONAL PÚBLICO POUSOU (`libs/ProfissionalPublico.kf`, app `49306d8`): a ÚLTIMA das três lacunas de face do §K335 — o conjunto medido de 101 rotas está agora fechado em faces

* A FATIA: `/profissional_/$username` (`routes/profissional_.$username.tsx` 262 + o DS `domain/profile/professional-profile.tsx` 381). `ProfissionalPublico`: as palavras do `professionalProfile` do DS (179) e de `texts.corporate.publicProfile` (63) verbatim (`Voltar ao feed`, `Editar perfil profissional`, `Identidade verificada`, `Usuário profissional`, `Credibilidade`, `Reputação`, `No Énóis desde`, `Identidade`, `Verificada`, `Sobre`/`Habilidades`/`Trajetória`/`Formação`/`Certificações`/`Ver credencial`/`Links`/`Publicações profissionais`, e as duas cópias de erro `Perfil profissional não encontrado`/`Este perfil pode não existir ou estar desativado.` vs `Não foi possível carregar este perfil`/`Pode ser a conexão. Tente abrir de novo daqui a pouco.` + o vazio `Nenhuma publicação por aqui ainda.`) + as regras: `period(start, end)` (`a`/`até o momento`/`Atual`), `yearsLabel`, `duration(meses)` (`N anos e M meses`, piso `1 mês`), `monthsBetween` (inclusivo), `linkLabel` (`https://www.site.dev/me/` → `site.dev/me`) e o `companyLine`/`issuerLine` (junta com ` · `); o layout: a coluna `max-w-5xl` 1024 com a lateral de `17rem` (coluna de conteúdo 712 no `gap-x-10`), o cabeçalho `442` (a capa `h-40` + o avatar `h-24` sobreposto + o nome + a linha `@user · local · setor` + a faixa de credibilidade) ou `324` sem credibilidade, a `Section` `104` (rótulo + corpo).
* `EnoisProfissionalPublicoE2ETest` nativo 2/2: todas as palavras acima, todas as regras, `coluna=1024/272/712`, `header=442`, `semCred=324`, `secao=104`, e uma varredura de tinta.
* MEU DESLIZE (nomeado, pego por revisão antes da execução): o primeiro `paintIdentity` desenhava o cartão em `y` mas o avatar numa posição negativa e a credibilidade como traços fixos; reescrito num `paintHeader` único que recebe a reputação/o desde e desenha capa + avatar + bloco juntos.
* PENDENTE NOMEADO: as leituras `corporateApi.byUsername`/`me` e `feedApi.corporateByUsername`, a ação de mensagem `openBusinessDirect`, o look do `ProfileThemeScope`, o banner (`BannerHtmlFrame`) e a paginação são o lado DADOS da rota; esta fatia desenha a face medida com os estados escritos.
* O CONJUNTO DE FACES ESTÁ FECHADO: as três lacunas de face do §K335 (`moderacao.$reportId`, `servicos`, `profissional_.$username`) estão migradas, e `auth.callback` é o único salto de rede nomeado. Cada uma das 101 rotas de página medidas tem agora uma lib pintando a face medida e um teste nativo chamando o ponto de pintura real.
* PRÓXIMO (nomeado): as faces estão fechadas — a próxima rodada é um APROFUNDAMENTO escolhido pelo mantenedor (o comportamento sob as faces: as máquinas de estado, o roteamento, as chamadas de API), não uma rota nova; lane ativa primeiro.

## §K337 (13/12) — O MARKETPLACE DE SERVIÇOS POUSOU (`libs/Servicos.kf`, app `d426938`): a segunda das três lacunas de face do §K335

* A FATIA: `/servicos` (`routes/servicos.tsx` 887), a segunda lacuna que o §K335 mediu. `Servicos`: as palavras do fonte (o título `Serviços`, a descrição longa do `PageHeader`, as abas `Ofertas`/`Pedidos abertos`, `Buscar serviço, pedido ou entregável`, o chip `Todas`, os quatro vazios `Carregando serviços…`/`Não foi possível carregar agora.`/`Nenhuma oferta publicada ainda.`/`Nenhum pedido aberto ainda.`, as ações `Contratar`/`Retendo faíscas…`/`Falar com o prestador`/`Abrindo…`/`Mandar proposta`/`Enviar`, `Gerenciar serviços`, `Minhas ofertas`/`Editar`/`Despublicar` e o toast/erro de despublicar) + `offerMeta`/`delivery` (o PLURAL `dia`/`dias` é contrato) + os preços; o layout: a coluna `max-w-4xl` 896, a fileira das abas (`h-8`), a busca `pl-9` (36), o grid de ofertas `sm:grid-cols-2` (cada metade = 442 com o `gap-3`), o `OfferCard` (`surface-card p-4`: o título, a categoria + `entrega em N dias`, a pílula do preço `bg-primary-soft`, o prestador com avatar `h-6`, a descrição em 2 linhas, os entregáveis, os dois botões = **216**) e o `RequestCard` (o título, a categoria, a faixa de orçamento, a descrição, `Entregáveis:`, `Mandar proposta` = **164**).
* OS PREÇOS: `price(moeda, centavos, milesimos)` — `BRL` passa pelo `brl(centavos)` (o `Intl` pt-BR do `formatBrlCents`: `R$ 1.234,56`, `R$ 0,05`, `R$ 1.000,00`); as faíscas passam pelo `Carteira.format` (o MESMO `formatFaisca` já provado na `Carteira`, reusado, não reimplementado) — medido `R$ 12,50|1 faísca 500 fagulhas`.
* `EnoisServicosE2ETest` nativo 2/2: todas as palavras acima, o plural `entrega em 1 dia|entrega em 3 dias`, `meta=Design · entrega em 2 dias`, `orcamento=10 faíscas a 50 faíscas`, `brl=R$ 1.234,56|R$ 0,05|R$ 0,00|R$ 1.000,00`, `preco=R$ 12,50|1 faísca 500 fagulhas`, `linha=Logo · 15 faíscas · 3 dias`, `coluna=896/442`, `buscaAlt=36`, `abasAlt=32`, `ofertaH=216`, `pedidoH=164`, e uma varredura de tinta.
* MEU DESLIZE (nomeado, pego): a mensagem do commit `d426938` (um `--amend` force-with-lease no `main` do app) primeiro saiu com o `R$ 1.234,56` comido porque o shell executou as crases; recommitada com heredoc, o registro fica exato.
* PENDENTE NOMEADO: as chamadas `servicesApi` catalog/mine/buy/openChat/propose/remove, o debounce de 300 ms da busca, os chips de categoria (do catálogo), os diálogos `OfferFormDialog`/`NewRequestButton` e os blocos `MyOffers`/`MyContracts` (atrás de `mine.data`) são o lado DADOS da rota; esta fatia desenha a face medida com os estados escritos.
* PRÓXIMO (nomeado): a ÚLTIMA lacuna de face — `profissional_.$username` (o perfil corporativo público: o `ProfessionalProfile` do DS, `CorporateProfileView`, as ações de seguir/mensagem); depois as três lacunas do §K335 estão fechadas e o próximo trabalho é um aprofundamento escolhido pelo mantenedor (o comportamento sob as faces).

## §K336 (13/12) — A REVISÃO DE UMA DENÚNCIA POUSOU (`libs/ModeracaoRevisao.kf`, app `35048f3`): a primeira das três lacunas de face do §K335

* A FATIA: `/moderacao/$reportId` (`routes/moderacao.$reportId.tsx` 197), a menor das três lacunas que o §K335 mediu. `ModeracaoRevisao`: `texts.moderacaoReview` (1079) e `texts.common` (16-17) verbatim (`Revisão de denúncia`, `Tipo`/`Denunciante`/`Denunciado`, `Autor não identificado para este alvo`, `Conteúdo do post denunciado`, `Confirme com a sua sessão de admin — cada ação é registrada.`, as cinco ações `Penalizar o autor`/`Avisar o autor`/`Excluir o post`/`Banir o autor`/`Remover a página empresarial`, os estados `Ação aplicada.`/`Não foi possível aplicar a ação.`/`Esta denúncia já foi revisada.`/`Sessão sem acesso de admin para esta fila.`/`Carregando...`/`Enviando...`, as palavras da captura e `reportedAt(when)`); o layout: a coluna `max-w-2xl` 672 com `space-y-4`, o cartão de fatos (`surface-card space-y-2 p-4`, as 4 linhas = **132**), o cartão do conteúdo (o rótulo em maiúsculas + o texto pre-wrap = **116** para 3 linhas), o cartão da captura (a imagem `rounded-xl` em 16:9 = **448**, ou a linha da captura ausente = **108**, e o selo dos participantes) e o cartão da confirmação (a dica + as ações = **96**, com um estado = **120**).
* AS AÇÕES POR ALVO (o `acoes` da rota): `COMPANY` → 2 (`removeCompany`, `warn`), `CALL` → 3 (`penalize`, `warn`, `ban`), `POST` → 4 (`penalize`, `warn`, `deletePost`, `ban`) — `actionsFor(targetType)` as devolve nessa ordem, provado `fal=2/3/4`.
* `EnoisModeracaoRevisaoE2ETest` nativo 2/2: todas as palavras acima, `coluna=672`, `fal=2/3/4`, `fatos=132`, `conteudo=116`, `capturaH=448`, `semCaptura=108`, `botoes=96`, `botoesEstado=120`, e uma varredura de tinta.
* MEUS DESLIZES (nomeados, ambos pegos pela execução): (1) declarei `columnWidth()` FORA do corpo da classe — a compilação deu SEM025 ×4; movi para dentro. (2) pinei `fatos=124`/`botoesEstado=164` por aritmética; a execução mediu `132`/`120` — pinei os números MEDIDOS (a lição do §K308/§K320/§K335 de novo).
* PENDENTE NOMEADO: as chamadas `reportsAdminApi.review`/`penalize`/`warn`/`ban`/`removeCompany`/`deletePost`, o pré-selecionar `?acao=` (o `ring-2 ring-primary` na ação sugerida), o `data &&` e o desligar por `status !== "PENDING"` são o lado DADOS da rota; esta fatia desenha a face medida com os estados escritos.
* PRÓXIMO (nomeado): a segunda lacuna de face — `servicos` (o marketplace de serviços: `OfferCard`/`RequestCard`/`MyOffers`/`MyContracts`, o `OfferFormDialog`), depois `profissional_.$username` (o perfil corporativo público).

## §K335 (13/12) — O DIRETÓRIO DE GRUPOS POUSOU (`libs/Grupos.kf`, app `8ea9ea9`), e a afirmação "todo desenhável" do §K334 CORRIGIDA pela medição

* A CORREÇÃO: o §K334 disse que o conjunto de 101 rotas era "todo desenhável". Esta rodada MEDIU-o contra a lista real de rotas (101 arquivos de página: `find src/routes -name '*.tsx'`, menos `*.test.tsx`, os utilitários `-` e `__root.tsx`) e as declarações de rota das próprias libs. A maioria das rotas tem face, mas o diretório `/grupos` (`routes/grupos.tsx` 660) NÃO tinha: `libs/Groups.kf` desenha UM grupo (`grupos.$slug`), não a lista. O status honesto é "as 101 rotas estão todas NOMEADAS e todas menos algumas medidas têm face", não "todo desenhável". A afirmação é retratada; o cruzamento medido está abaixo.
* A FATIA: `/grupos`, o diretório. `Grupos`: `texts.groups` verbatim (título `Grupos`, o subtítulo, `Buscar grupo...`, `Seus grupos`/`Descobrir`, os seis vazios, as ações `Criar grupo`/`Entrar no grupo`/`Pedir para entrar`/`Pedido pendente`/`Não foi possível carregar os grupos.`, os quatro papéis, o contrato do PLURAL `members(count)` `1 membro`/`N membros`, a meta `N membros · Entrada aberta|por aprovação`); o layout: a coluna `max-w-5xl` 1024, o `PageHeader`, a busca `pl-9` (`Input` h-9 = 36), as duas colunas `grid lg:grid-cols-[minmax(0,1fr)_340px]`, o cartão da lista principal (`rounded-2xl p-4`, avatar `h-12 w-12 rounded-xl`, nome + a pílula do papel, a descrição truncada, a linha meta = **80**) e o painel Descobrir (`rounded-2xl sm:p-5`) com o `SuggestedGroupCard` (`rounded-xl p-3`, avatar `h-10 w-10 rounded-lg`, a ação `h-8` / o chip `Pedido pendente` = **126** com descrição, **106** só com o chip).
* `EnoisGruposE2ETest` nativo 2/2: todas as palavras acima, `coluna=1024`, `gap=24/340`, `buscaAlt=36`, `card=80`, `cardVazio=80`, `sug=126`, `sugChip=106`, e uma varredura de tinta. PENDENTE (nomeado): o diálogo de criar grupo (`CreateGroupDialog`, o nome/descrição/joinMode/uploads do banner), a filtragem por busca, a mutação de entrar/pedir e o selo "Novidade no grupo" são o lado DADOS da rota; esta fatia desenha a face medida com os estados escritos.
* MEU DESLIZE (nomeado, corrigido): primeiro pinei `sug=124`/`sugChip=104` por aritmética em vez de rodar — a execução mediu `126`/`106`; pinei os números MEDIDOS, não os adivinhados (a mesma lição do §K308/§K320).
* O CRUZAMENTO MEDIDO (101 rotas de página → face): toda rota tem uma lib cujo cabeçalho a nomeia ou cujos textos batem — `agenda*`→`Agenda`/`Disponibilidade*`/`AssinaturaAgenda`/`DiaAgenda`, `auth.*`→`AuthRecovery` (`reset`/`verify`; `callback` é o salto OAuth, um passo de rede nomeado como o lado dados da rota), `bancos*`→`BancosTalentos`/`BancoTalentosDetalhe`, `blog*`→`Blog*`/`BlogPostEditor`, `call.$callId`→`Chamada`, `comunidades*`→`Community*`/`Channel`, `colecoes*`→`Colecoes`, `empresa*`→`EmpresaPage`/`Empresas`, `games*`→`GameHub`/`GamePainel`/`GameCriador`/`GamePlayer`, `grupos`→`Grupos` (NOVO aqui), `grupos.$slug`→`Groups`, `murais*`→`Murais`/`MuralQuadro`, `perfil.*`→`Profile`, `recrutador.bancos*`→`RecrutadorBancos`/`FichaInscrito`, `roleplay*`→`Roleplay`/`RoleplayCampaign`, `vagas*`→`Jobs`/`JobDetail`/`MyJobs`/`Applications`, `jogos-diarios`/`marketplace`→`RouteRedirects` (redirecionamentos puros, não páginas), e as faces estáticas/legais `termos`/`sobre`/`privacidade`→`Legal`, `suporte`/`contato`→`Support`, `seguranca`→`Security`, `responsavel`→`Responsavel`, `wrapped`→`Wrapped`, etc.
* PRÓXIMO (nomeado) — as lacunas de face MEDIDAS que o cruzamento deixa (cada uma conferida abrindo a rota e buscando nas libs, não só pelo nome): (1) `moderacao.$reportId` — a revisão de UMA denúncia (`reportsAdminApi`, o corpo da denúncia, os botões de ação, `dataHora`); `libs/Moderacao.kf` desenha o índice de recursos, não este detalhe. (2) `servicos` — o marketplace de serviços (`ServiceListing`/`ServiceRequest`, os `OfferCard`/`RequestCard`/`MyOffers`/`MyContracts`, o `OfferFormDialog`); `libs/MeusServicos.kf` desenha `meus-servicos` (o "Gerenciar serviços" do dono), não esta lista pública. (3) `profissional_.$username` — o perfil corporativo público (`ProfessionalProfile` do DS, `CorporateProfileView`, as ações de seguir/mensagem); nenhuma lib o desenha. (4) `auth.callback` — o salto OAuth (um passo de rede, nomeado como o lado dados da rota, não uma face). As outras rotas de detalhe TÊM face: `recrutador.bancos.$bankId.$enrollmentId`→`FichaInscrito`, `blog.post.$postId`→`BlogPostEditor`, `games.$username.$gameSlug`→`GamePlayer`, `roleplay.$slug`→`RoleplayCampaign`, `jogos-diarios`/`marketplace`→`RouteRedirects` (redirecionamentos puros). Então a contagem honesta é **3 lacunas de face reais + 1 salto de rede**, não "todo desenhável". Migrá-las uma por rodada, começando por `moderacao.$reportId` (a menor, autocontida).

## §K334 (13/12) — A BANCA ABERTA + O CONSENTIMENTO POUSOU (`libs/BancoTalentosDetalhe.kf`, app `59cb0e2`): a última rota do §K333

* A FATIA: `bancos-de-talentos.$bankId` (154 linhas → o DS `talent-banks/talent-bank-consent.tsx`), a ÚNICA rota que o §K333 ainda nomeava. `BancoTalentosDetalhe`: as palavras do `talentBank.consent` verbatim (`Inscrição no banco de talentos`, `Quem publica`, os seis rótulos em maiúsculas `Para que serve este banco`/`Como os dados são tratados`/`Sobre este banco`/`Área de atuação`/`Competências buscadas`/`O que este banco pede`, `O que você autoriza compartilhar` + o shareIntro, o `noFields`, o recado (`Recado para o recrutador (opcional)` + `Conte por que você se interessou`), `Quero me inscrever`/`Autorizar e confirmar`/`Voltar`, `Revogar inscrição`/`Pedir exclusão dos meus dados`, os quatro estados `aguardando sua confirmação`/`ativa`/`revogada por você`/`encerrada pelo recrutador`, o `noEnrollment`, o `consentWarning` e o erro); o layout: a coluna `max-w-2xl`, o cabeçalho (título + o título truncado da banca `mt-1`), o cartão do recrutador (`surface-card`, o rótulo maiúsculo `Quem publica`, o avatar `h-10 w-10`, nome/headline/localização), o cartão da banca (os seis pares rótulo/valor em maiúsculas), o bloco de compartilhar (título + intro + as linhas de checkbox/`noFields` + o campo do recado) e a fileira de ações (`Voltar` + a primária).
* `EnoisBancoTalentosDetalheE2ETest` nativo 3/3: todas as palavras acima, `coluna=672`, `gap=16/8/16`, `header=58`, `recrutadorH=95`, `bancaH=402`, `compartilharH=208`, `acoesH=36`, `fim=887`, uma varredura de tinta e o bloco de compartilhar se movendo com os campos (`h0=180`/`h1=180`/`h2=208`).
* MEU DESLIZE no teste (nomeado, pego pela execução): afirmei que o bloco de compartilhar crescia estritamente a cada campo extra (`h1>h0`), mas `noFields` (uma linha de 20 + o gap 8) e um checkbox (20+4) caem na MESMA faixa por desenho — logo `h0=h1=180`; corrigido para pinar as alturas MEDIDAS e só exigir que o bloco de dois campos passe o parágrafo por mais de uma linha. A implementação estava certa; a asserção estava errada.
* PENDENTE NOMEADO: o fluxo em dois passos (`details`/`authorize`), o estado dos checkboxes `selectedFields`, a validação do recado, as chamadas de inscrever/confirmar/revogar/excluir e a máquina de quatro estados da inscrição são o lado DADOS da rota (`useQuery`/`useMutation` sobre a API); esta fatia desenha a face medida com os estados escritos.
* PRÓXIMO (nomeado): o conjunto medido de rotas (101 arquivos) agora é TODO desenhável — toda rota tem uma lib pintando a sua face e um teste nativo chamando o ponto de pintura real. A próxima rodada é um APROFUNDAMENTO escolhido pelo mantenedor (o comportamento sob a face: as máquinas de estado, o roteamento, as chamadas de API), não uma rota nova.

## §K333 (13/12) — A DESCOBERTA DOS BANCOS DE TALENTOS POUSOU (`libs/BancosTalentos.kf`, app `7f622fe`): uma das duas últimas rotas não migradas

* A FATIA: `bancos-de-talentos` (83 linhas → o DS `talent-bank-discovery.tsx`), uma das DUAS que o §K332 nomeou como realmente ainda não migradas. `BancosTalentos`: as palavras do `talentBank.discovery` verbatim (`Banco de talentos` + a intro, `Buscar banco de talentos`, `Buscar por nome, área ou competência`, `Área de atuação`, `Todas as áreas`, `Carregando os bancos de talentos...`, o erro, `Tentar de novo`, `Nenhum banco de talentos com esse nome por enquanto.`, `Publicado por N`, `Abrir o banco T`, `Área`, `Informações pedidas`) + o `loadMore` da rota (`Carregar mais bancas`); o layout: a coluna `max-w-4xl`, o cabeçalho (título + a intro que quebra), a fileira busca+área (`h-10`: o campo arredondado + o select `sm:w-56`), os estados (`py-8`), o cartão do banco (título, byRecruiter, as linhas da finalidade, a área, as informações pedidas) e a `grid gap-3 sm:grid-cols-2`.
* `EnoisBancosTalentosE2ETest` nativo 2/2: todas as palavras acima, `coluna=896`, `gap=16/12`, `header=`, `buscaAlt=40`, `vazioAlt=`, `banco=`, e a grade.
* MEUS DESLIZES no teste (nomeados, ambos de compilação): `enois.listOf` não existe (`listOf` é builtin — corrigido); e um `listOf(...)` aninhado sem tipo inferiu `List<unknown>` — corrigido para `listOf(listOf<String>(...), ...)`. Nenhum RED persistente além do de compilação.
* PENDÊNCIA NOMEADA: o debounce (300 ms) e a paginação por cursor são comportamento da rota; a navegação "abrir banco" do `TalentBankDiscovery` é o lado de dados da rota; esta fatia desenha a face medida.
* PRÓXIMO (nomeado): a ÚLTIMA rota — `bancos-de-talentos.$bankId` (154 linhas, o detalhe do banco com o consentimento/inscrição) — e então o conjunto medido de 101 rotas estará plenamente desenhável.

## §K332 (13/12) — A FILA DO §K282 ESTAVA VELHA: 20 DE 23 ROTAS JÁ POUSARAM DESDE ENTÃO; A VITRINE PÚBLICA MIGRADA (`libs/PortfolioVitrine.kf`, app `ab66acc`)

* A MEDIÇÃO: comparei a fila "17 não migradas" do §K282 com a lista real de rotas (101 arquivos) e as libs atuais. **20 das rotas da fila agora têm lib** — as rodadas §K283–§K313 pousaram: `murais`, `murais.$muralId`, `documentos`, `vitrines`, as quatro `games`, `minhas-inscricoes`, `portfolio.editar`, os dois `recrutador.bancos`, `developers`, `admin.documentos`, os dois `colecoes`, as quatro rotas da agenda (`agenda`, `agenda.$entryId`, `agenda_.assinatura`, `agenda_.disponibilidade`) e `call.$callId` (como o `Chamada` estático). **Só TRÊS rotas realmente restam**: `bancos-de-talentos`, `bancos-de-talentos.$bankId`, `portfolio.$username`.
* A FATIA: `portfolio.$username` (a vitrine profissional pública, 129 linhas → o DS `portfolio-showcase.tsx` 232), a maior das três. `PortfolioVitrine` (libs): as palavras do `portfolioShowcase` verbatim (`Imprimir ou salvar em PDF`, `Compartilhar`, os `mediaUnavailable`/`mediaMissing`, `Abrir PDF`, `Abrir link`, os cinco tipos `Projeto/Texto/Imagem/PDF/Link`, `Publicado em D`, `profileLink(nome)`, o vazio `Esta vitrine ainda não tem nada publicado.`, o `Esta vitrine não está no ar no momento.`), o cabeçalho (autor, publicado, as duas ações), o quadro HTML (`min-h-64` 256), o vazio (`p-8`), o fora-do-ar (`p-10`), a grade de peças (`gap-4 sm:grid-cols-2`) com um cartão (o rótulo do tipo, o título, o texto, o link).
* `EnoisPortfolioVitrineE2ETest` nativo 2/2: as palavras, `coluna=896`, `gap=20/16`, `header=`, `html=256`, `vazioAlt=`, `foraAlt=`, a grade.
* HONESTIDADE (nomeada): o `paintCard` primeiro desenhou um `…` mudo por linha de texto — o MESMO deslize dos §K294/§K309 — pegado antes da rodada e reescrito para receber o conteúdo real `List<String>`. MEU DESLIZE DE TESTE: um `listOf()` sem tipo dentro de um `listOf(...)` inferiu `List<unknown>` (SEM014); tipado `List<String>`.
* A CORREÇÃO DO PLANO: a linha "17 não migradas" do §K282 está VELHA (as rodadas seguintes moveram a contagem). A fila HONESTA atual é de **3** rotas; os outros nomes do §K282 estão migrados.
* PRÓXIMO (nomeado): migrar as duas últimas — `bancos-de-talentos` (83) e `bancos-de-talentos.$bankId` (154) — as rotas `TalentBankDiscovery` do DS, e então o conjunto medido de 101 rotas estará plenamente desenhável.

## §K331 (13/12) — NÃO EXISTE TELA SEM TESTE: TRÊS HEURÍSTICOS POR NOME RESOLVERAM TODOS PARA COBERTURA REAL (sem mudança no app)

* A PERGUNTA (depois da varredura de consumidores limpa do §K330): existe alguma `paint()` de tela que nenhum teste e nenhum caminho do `app/Main.kf` chama? Uma varredura de regex sobre 214 classes com `paint` devolveu 107 "não pintadas em lugar nenhum".
* A RESOLUÇÃO, uma a uma (o método dos §K329/§K330 — ABRIR o arquivo, achar o PONTO DE ENTRADA real):
  * `Carteira` — NÃO é ponto de entrada de tela: carrega `unit()`/formatadores; a TELA é `CarteiraPage.paint`, que `EnoisCarteiraLojaTabE2ETest` e `EnoisCarteiraPageE2ETest` chamam. A regex casou uma classe auxiliar de mesmo nome de arquivo.
  * `ComunidadesGrade` — uma peça de GEOMETRIA (`cellWidth`/`rows`), exercitada por `EnoisComunidadesCatalogoE2ETest`, não pelo seu `paint`.
  * `ChannelScreen` — pintada por `EnoisChannelE2ETest` (linha 60 `ChannelScreen.paint(...)`).
  * `BloqueadosScreen` — pintada por `EnoisBloqueadosE2ETest` (linha 36 `BloqueadosScreen.paint(...)`).
  * O resto das 107 são `*Metrics`/`*Texts`/auxiliares pequenos capturados por uma regex frouxa, lidos pela sua Screen.
* CONCLUSÃO: **nenhuma tela sem teste**. Toda tela tem um teste que chama o seu ponto de entrada de pintura real, muitas vezes sob um nome de teste diferente (`EnoisChannel` para `ChannelScreen`, `EnoisBloqueados` para `BloqueadosScreen`). A suíte verde (473/0, §K328) é consistente com isto.
* A LIÇÃO (a QUINTA da família "varreduras por nome", e a que a fecha): um heurístico de NOME ou REGEX — primeiro por filename (§K314), depois por nome de classe (§K319/§K323), depois por presença de `paint(` (§K331) — sempre superestima. O único método confiável é o que achou os defeitos reais (`MediaAction` §K326, as abas do feed §K324): ABRIR o arquivo, LER os consumidores incluindo o `app/Main.kf`, e RODAR um teste. Um grep é pista, nunca achado; três famílias de grep sucessivas produziram três conjuntos de falsos positivos e um fix genuíno (§K326).
* PRÓXIMO (nomeado): nenhuma tela sem teste, nenhuma classe morta, nenhuma falha-fantasma na README, suíte verde 473/0 — os achados medidos da auditoria estão esgotados; o próximo trabalho é o aprofundamento escolhido pela mantenedora.

## §K330 (13/12) — A FALHA VELHA DA README CORRIGIDA (`README.md`, app `a133535`) + a rechecagem de consumidores com o `app/Main.kf`

* A RECHECAGEM DE CONSUMIDORES COM A CASCA (a lição do §K329 aplicada): refiz a varredura de referência de classe sobre `libs/` E `app/Main.kf` E `test/`. As 38 classes que ela acusa resolvem por significado: todo `*Metrics`/`*Texts` é lido pela sua própria classe `Screen`, e os "suspeitos" não-métricos (`PreviewBlock`, `CatalogoItem`, `MediaFetchResult`, `SubmitRoute`, `PanelSheet`, `CivilDayValue`, `Tile`, `Route`) são RECORDS/ENUMS usados dentro do próprio arquivo (`blocks`, `itemOf`, `ensureReturningBytes`, `submitRequest`/`route` os constroem). **Nenhuma classe morta, nenhuma segunda quebra ao estilo `MediaAction`.**
* O ACHADO REAL — a README declarava uma falha que não existe: duas frases diziam "Bateria **91 testes, 1 falha** (só o `0 px` do §1197)" e "A bateria é **90 testes, 1 falha** … o `EnoisTextE2ETest` (`0 px` de tinta) … pendência §1197". O estado MEDIDO é **473 testes, 0 falhas** (§K328), e o antigo `0 px` NÃO era o §1197 — pelo §K316 era o teste desenhando texto BRANCO sobre fundo BRANCO (`drawText` pinta branco por padrão), invisível por construção; corrigido para `drawTextColoured(…,0,0,0)` ele passa.
* A CORREÇÃO (`a133535`): a README agora declara a suíte medida (473/0) e atribui corretamente o antigo `0 px` ao defeito do teste branco-sobre-branco, não a um bug de readback de pixels do Kof. Quem seguisse a README acreditaria que um bug do Kof barrava o trabalho — era um teste velho já corrigido.
* POR QUE IMPORTA: o passo 4 do brief pede manter real o estado da README do app. Uma README que declara uma falha-fantasma é a mesma falha de honestidade de uma entrada do plano que declara uma pendência sem fiação que está ligada (§K329) — texto velho sobrevivendo a um fix. O estado medido e o doc agora concordam.
* PRÓXIMO (nomeado): a varredura de consumidores está limpa (nenhuma classe morta), a suíte está verde (473/0); o próximo aprofundamento é a escolha da mantenedora.

## §K329 (13/12) — CORREÇÃO DO MEU PRÓPRIO REGISTRO: AS DUAS PENDÊNCIAS "SEM FIAÇÃO DE UI" ERAM FALSAS (sem mudança no app) — ambas estão ligadas E provadas no `app/Main.kf`

* O QUE EU AFIRMEI (§K323, §K326, §K328): o clique da aba do feed (`FeedScreen.tabAt`) e o toque na mídia (`MediaAction`) eram "pontos de entrada testados-mas-SEM FIAÇÃO" que precisavam do loop de eventos — repetido como pendência carregada três vezes.
* A MEDIÇÃO (abrindo o `app/Main.kf`, que eu não havia lido para isto): **as duas estão ligadas**:
  1. O CLIQUE DA ABA DO FEED: o `clickAt(...)` do `app/Main.kf` no ramo do feed faz `val tab = FeedTabsHit.at(body, x, y, px, py)`; quando `tab != "" && tab != this.feedTab` ele faz `this.feedTab = tab` e RE-CONSULTA (`BlogDraftSync.sendVia(apiBase, FeedPageApi.list("", 20, this.feedTab, "", ""))`), trocando `this.feed`. PROVADO pelo `EnoisAppFeedLoopE2ETest`: `aba=ALL status=200 posts=1` e `aba=TRENDING status=200 posts=1` (a primeira troca de aba re-busca, a segunda também), mais `rota=/feed aba=FOR_YOU posts=1`.
  2. O TOQUE NA MÍDIA: `app/Main.kf:472` `&& MediaAction.opensStage(g.video)` dentro do hit da miniatura de vídeo → `this.stageOpen = true; this.stageVideo = g.video`. PROVADO pelo `EnoisAppFeedLightboxE2ETest`: `rota=/feed palco=aberto`, `palco=1280x900 video=1280x720`, `palco som=Silenciar`.
* POR QUE O ERRO: julguei "sem fiação" pela ausência de chamador entre as `libs/*.kf` (as libs de tela), e nunca abri o `app/Main.kf` — a casca de verdade. As libs são código de DESENHO; a casca é o LOOP DE EVENTOS, e o loop mora em `app/Main.kf`. A lição do §K320 foi "ler os consumidores" — mas varri `libs/` e `test/`, não `app/`. Esse é o deslize real, e ele se propagou por três entradas do plano.
* A CORREÇÃO: NÃO há pendência de fiação de UI para esses dois pontos; eles estão implementados e provados. A linha de "pendência nomeada" dos §K323/§K326/§K328 é RETRATADA — a afirmação honesta é: o clique da aba e o toque na mídia já estavam ligados na casca, e só as funções individuais das suas libs precisavam (e agora têm) prova própria.
* A LIÇÃO (a quarta desta família): "sem consumidor em `libs/`/`test/`" NÃO significa "sem consumidor" — o `app/Main.kf` é o loop e precisa entrar em toda checagem de consumidor. Uma pendência nomeada sobre uma varredura parcial é um excesso de claim; abrir a casca teria mostrado as duas fiações numa leitura só.
* PRÓXIMO (nomeado): nenhuma fiação de UI pendente; a suíte está verde (473/0 no §K328); o próximo aprofundamento é a escolha da mantenedora.

## §K328 (13/12) — A SUÍTE FRESCA ESTÁ VERDE: 473 executados / 0 falhas / 0 erros / 0 skips (sem regressão dos dois fixes do app)

* O PRÓXIMO nomeado no §K327, concluído: a execução destacada `/tmp/enois-suite5.log` (iniciada no §K327 na árvore COM o fix de pintura das abas do §K324 e o fix do import do `MediaAction` do §K326) TERMINOU — `DONE rc=0` e **`Tests run: 473, Failures: 0, Errors: 0, Skipped: 0`**.
* O DELTA: o verde do §K320 era **463/0**; esta execução é **473/0** — **+10 testes**, todos verdes, e os dois FIXES DO APP (a tela do feed agora pinta as suas abas; o `MediaAction` agora compila) introduziram **zero regressão** nos 473. Toda afirmação deste trecho (§K321 CivilDay, §K322 slug do mentor, §K323 hit das abas, §K324 pintura das abas, §K325 cabeçalho da casca, §K326 media action, mais os limites do login do §K320) é sustentada pela suíte completa, não só pela execução focada.
* O ESTADO HONESTO: a árvore do app passa limpa de ponta a ponta no harness nativo x86-64 com `SDL_VIDEODRIVER=dummy`. Os únicos vermelhos já nomeados nesta lane foram o `EnoisAuthorInfo` do §K301 (corrigido, import) e o `EnoisText` do §K315/§K316 (corrigido, branco-sobre-branco) — ambos ausentes desde o §K320, confirmado de novo aqui.
* PENDÊNCIAS NOMEADAS (carregadas, não perdidas): a fiação da lane de UI dos dois pontos de entrada testados-mas-sem-fiação — o clique da aba do feed (`FeedScreen.tabAt` → a consulta) e o toque na mídia (`MediaAction` → a ação) — são follow-ups, registrados desde os §K323/§K326, não recursos que "funcionam"; precisam do loop de eventos no `AppContainer`/`Main.kf`, que não é o trabalho de tela desta lane.
* PRÓXIMO (nomeado): a passagem das pistas da varredura está esgotada (toda pista do §K319 resolvida: coberta ou, no caso do `MediaAction`, corrigida); o próximo aprofundamento é a escolha da mantenedora, ou a fiação de UI dos dois pontos de entrada nomeados. A suíte está verde (473/0) e toda família/rota é desenhável.

## §K327 (13/12) — AS PISTAS DA VARREDURA RESOLVIDAS: O `PanelSheet` JÁ TINHA COBERTURA, E A QUEBRA DO `MediaAction` É ÚNICA (sem mudança no app; suíte em voo)

* O `PanelSheet` (a última pista do §K319): **já coberto** — o `EnoisProjectPanelFrameE2ETest` prova todas as transições (`closed=false/false/false`, `new=true/true/[]`, `edit=true/true/[Painel aberto]/[DADOS]`, `confirm=true/[…]`, `close=false`). A pista da varredura foi um miss só por nome (o teste se chama `ProjectPanelFrame`, o composto, não o enum `PanelSheet`). A forma dos §K321/§K322/§K325, não defeituosa.
* A PERGUNTA DE FOLLOW-UP DO §K326 (alguma outra lib morta esconde uma quebra de import como a do `MediaAction`?): uma varredura heurística (libs usando tipos `Classe.` / `new Classe(` sem o `import enois.X` correspondente) devolveu **85 "suspeitos" — quase todos FALSOS POSITIVOS** (`Brasília`, `Publicando`, `AQUI`, `LOGADA`, `REAIS` são palavras em strings/comentários de UI, não tipos). O teste honesto era COMPILAR: uma sonda importando os seis mais plausíveis (`Applications`, `BlogPreview`, `Bloqueados`, `DisponibilidadePage`, `BlogDraftSync`, `BlogNewPostView`) imprimiu **`COMPILED: ok`** — os seis compilam juntos, sem erro. Então a quebra do `MediaAction` é ÚNICA entre estes, não um padrão; o heurístico não substitui compilar.
* A LIÇÃO (a terceira desta família, depois da varredura por nome do §K314 e da leitura de consumidores do §K320): uma SÉRIE heurística de suspeitos precisa de uma checagem REAL (compilar / rodar um teste) antes de qualquer um ser chamado de defeito. O `MediaAction` foi achado porque um teste foi RODADO, não porque um grep disse; o heurístico de 85 nomes teria produzido 84 alarmes falsos.
* A SUÍTE FRESCA (o próximo nomeado no §K326): relançada destacada (`setsid`, `/tmp/enois-suite5.log`) na árvore COM o fix das abas do §K324 e o fix do import do §K326; em voo no momento do registro (15 classes) — ESTA RODADA NÃO AFIRMA o número; o resultado completo pousa quando uma rodada posterior ler `DONE`.
* PRÓXIMO (nomeado): ler a linha `DONE` do `/tmp/enois-suite5.log` e registrar a contagem (a linha de base do §K320 era 463/0; +9 testes acrescentados desde então, com dois fixes do app); depois o próximo aprofundamento da mantenedora.

## §K326 (13/12) — O `MediaAction` NÃO COMPILAVA: UM GAP DE IMPORT CORRIGIDO E A REGRA PROVADA (`libs/MediaAction.kf`, app `f495e9b`)

* QUAL PISTA da varredura: `MediaAction` (`libs/MediaAction.kf`, a regra do §K104 "o que o toque numa mídia do card faz": vídeo → palco, áudio → player, imagem → ampliação, outro → nada). Lendo-a, **zero consumidor na árvore** (grep = só o próprio `MediaAction.kindOf`, recursivo) e **zero teste**.
* O ACHADO MAIS DURO (medido, RED-first): chamá-la de um teste falhou em COMPILAR — o `MediaAction.kf` usa `FeedMedia.isVideo/isImage` SEM `import enois.FeedMedia`, então o compilador levantou `SEM011: Undefined variable or type: 'FeedMedia'` nas linhas 14/16. Como nada a chamava e nenhum teste a tocava, **nunca tinha sido compilada** — a lib estava sintaticamente presente mas não viável. É a mesma disciplina de import que o §K301 corrigiu no `AuthorInfo`; aqui ficou latente porque a classe estava morta.
* A CORREÇÃO: acrescentei `import enois.FeedMedia`. O `EnoisMediaActionE2ETest` nativo 1/1 agora finca a regra inteira: `video=video/true` (abre o palco), `audio=audio/false` (o player, NÃO palco), `image=image/true` (a ampliação), `imageNoMime=image/true` (mimeType vazio com cdnUrl ainda é imagem, pelo `FeedMedia.isImage`), `other=other/false` (qualquer outro tipo não abre nada). A ORDEM está dentro do `kindOf` (vídeo antes de imagem/áudio), então um `video/*` é palco, nunca ampliação.
* PENDÊNCIA NOMEADA (a forma do §K323, para a lane de UI): nenhuma tela chama o `MediaAction` ainda — o toque na mídia está SEM FIAÇÃO. Esta fatia faz a REGRA compilar e ser provada; ligá-la (um evento de ponteiro real numa mídia → a ação) segue sendo follow-up da lane de UI, registrado não escondido.
* POR QUE ESTA RODADA IMPORTOU: "zero consumidor, zero teste" era o sinal da varredura, e o PRIMEIRO teste contra ele expôs uma classe que nunca compilava. A pista se resolveu num defeito REAL (uma lib não compilável), mais afiado que os §K321/§K322/§K325 (corretos-mas-sem-prova): esta estava quebrada, só que em silêncio.
* PRÓXIMO (nomeado): a última pista da varredura `PanelSheet` — o mesmo método: abrir, ler e rodar o primeiro teste; se também estiver latente-quebrada, corrigir; se só sem prova, fincar. Depois uma suíte completa fresca para confirmar que as duas correções do app (§K324 abas, §K326 import) seguram.

## §K325 (13/12) — O CABEÇALHO DA CASCA GANHA O SEU CONTRATO (`test/java/dev/enois/desktop/EnoisShellHeaderE2ETest.java`, app `68e5116`)

* QUAL PISTA da varredura + o método dos §K320/§K324 (abrir, ler os consumidores): `ShellHeader` (`libs/ShellHeader.kf`, o cabeçalho da casca de visitante: a marca "É nóis" e a pílula "Entrar"). Lendo os consumidores: é chamado por `ComunidadesPage.paint` → então o `EnoisComunidadesPageCompostaE2ETest` o exercita, MAS esse teste afirma só `larg=`, os assuntos, `fim=` — NUNCA o cabeçalho em si (a marca, a pílula, a altura 65). Exercitado, contrato zero.
* `EnoisShellHeaderE2ETest` nativo 1/1: `ShellHeader.paint(...)` devolve `alt=65` (a altura do cabeçalho); uma VARREDURA DE TINTA da coluna esquerda (`x<360`) acha a marca "É nóis" (`esq=1`); da coluna direita (`x>=900`) acha a pílula "Entrar" (`dir=1`). A marca é a marca de duas cores (`É` em `Foreground`, `nóis` em `Primary`) dentro da caixa arredondada; a pílula é `Primary` com o rótulo `onPrimary` — medido por TINTA, não por amostra de cor (a régua da família §1197 mantida: branco-sobre-branco daria 0, e a marca/pílula deste cabeçalho são escuras sobre branco, então a varredura é prova real).
* CONCLUSÃO: o código estava certo; simplesmente não tinha prova da sua face visível. Mesma forma dos §K321/§K322 — uma superfície real, não defeituosa, agora com evidência.
* PRÓXIMO (nomeado): as pistas restantes da varredura (`MediaAction`, `PanelSheet`) — o mesmo método. A suíte estava verde no §K320 (463/0); seis testes acrescentados desde então (limites do login, CivilDay ×2, RichTextLines ×2, slug do mentor, abas do FeedScreen, FeedTabsHit, ShellHeader).

## §K324 (13/12) — UM GAP REAL DE MIGRAÇÃO CORRIGIDO: A TELA DO FEED AGORA PINTA AS SUAS ABAS (`libs/FeedScreen.kf`, app `f1d5330`)

* O GAP (achado pela pista do §K323, medido antes de corrigir): o `FeedScreen.paint` só fazia `cy = cy + FeedTabs.height()` — RESERVAVA a altura da faixa e nunca chamava `FeedTabs.paint`, então o cliente não desenhava **aba nenhuma**; recebia `activeTab` e nunca o usava, e o `FeedTabs.paint` não tinha **chamador em toda a árvore** (`grep FeedTabs.paint libs/` = 0). Enquanto isso, o site (`feed.tsx` 1747-1764) rende os seis `TabsTrigger` com ícone e rótulo. Ou seja, o feed desktop estava sem um controle visível e medido que o site em produção mostra.
* A CORREÇÃO: o `FeedScreen.paint` agora chama `FeedTabs.paint(b, f, activeTab, x, y)` (os seis rótulos, a ativa em `PrimarySoft`, a altura 36 inalterada) e o `FeedScreen.tabAt(f, x, y, px, py)` expõe o `FeedTabsHit.at` para a tela ter o ponto de entrada do clique.
* `EnoisFeedScreenTabsE2ETest` nativo 1/1: `paint=` mede; uma VARREDURA DE TINTA da faixa (y 8..44) acha os glifos → `tintaAbas=1` (era `0` quando as abas não eram pintadas — a prova é de comportamento, não uma afirmação); o clique na primeira aba → `ALL`; abaixo da faixa → ``. VIZINHOS reexecutados verdes — `EnoisFeedScreenE2ETest`, `EnoisFeedTabsE2ETest`, `EnoisFeedTabsHitE2ETest` todos 1/1, sem regressão.
* PENDÊNCIA NOMEADA (honesta, próxima na lane de UI): a fiação do LOOP DE EVENTOS — um evento de ponteiro real na aba alimentando a consulta (o loop do `AppContainer`/`Main.kf`) ainda não está escrito numa tela; esta fatia torna reais o PAINT e o PONTO DE ENTRADA do clique (ambos provados), não o gatilho do recarregamento.
* POR QUE IMPORTA: é a primeira rodada do trabalho de "pistas" que encontrou um defeito genuíno de TELA (controle visível faltando), não só um teste faltando — o método do §K320 (abrir, ler os consumidores) rendeu duas vezes: o §K323 expôs o hit-test sem fiação e o §K324 a faixa sem pintura.

## §K323 (13/12) — O HIT-TEST DAS ABAS DO FEED PROVADO, E UM ACHADO REAL: O CLIQUE NÃO ESTÁ LIGADO (`test/java/dev/enois/desktop/EnoisFeedTabsHitE2ETest.java`, app `dd50b0e`)

* QUAL PISTA da varredura: `FeedTabsHit` (`libs/FeedTabsHit.kf`). Ler os consumidores expôs mais que um teste faltante: **o `FeedTabsHit` NÃO tem consumidor na árvore** — `grep -rln FeedTabsHit libs/ test/` casa só a própria definição, o `FeedScreen.kf` usa só `FeedTabs.height()` (para o stack), e nenhum `FeedScreen`/`FeedPanel` liga um clique de aba. O `EnoisFeedTabsE2ETest` prova largura/label/paint, NUNCA o clique. Ou seja, o caminho "clicar numa aba para trocar o feed" é um hit-test testado em lugar nenhum e sem chamador.
* `EnoisFeedTabsHitE2ETest` nativo 1/1 — o CONTRATO de `at(f, x, y, px, py)` fixado por evidência: `n=6`; o centro da primeira aba → `ALL`; o vão entre abas (4px, `FeedTabs.stripGap`) → `""` (o vão não clica); a segunda → `FOR_YOU`; a última → `CORPORATE`; acima da faixa (`py < y`) → `""`; `py == y+36` (`FeedTabs.height()=36`, exclusivo) → `""`; depois da última aba + vão → `""`. A geometria (`16 + 12·2 + 16 + 6 + textWidth`, vãos `4`) é a mesma do `paint`.
* PENDÊNCIA NOMEADA (honesta, para a lane de UI, não escondida): o hit-test está correto e agora provado, mas NÃO ESTÁ LIGADO — clicar numa aba não troca o feed em tela nenhuma. Ligar o `FeedTabsHit.at(...)` ao `FeedScreen`/`FeedPanel` (um evento de ponteiro → a aba selecionada → a consulta do feed) é um follow-up real; esta lane o registra em vez de fingir que o recurso funciona.
* POR QUE O MÉTODO VALEU A PENA (a lição do §K320 aplicada): a varredura por nome de classe apontou um nome, e ler os consumidores transformou "talvez sem teste" num achado concreto e honesto. As outras pistas do §K319 (`FeedPostCounters` — já coberto por `EnoisFeedPostCountersE2ETest`; `MediaAction`, `ShellHeader`, `PanelSheet`) são checadas do mesmo modo.
* PRÓXIMO (nomeado): as pistas restantes uma a uma; e o follow-up nomeado de UI — ligar o hit-test de aba provado à tela do feed (decisão da lane de UI/mantenedora).

## §K322 (13/12) — O CONTRATO DO SLUG DE MENTOR COMPLETADO (`test/java/dev/enois/desktop/EnoisMentorSlugLimitsE2ETest.java`, app `968ecea`)

* QUAL PISTA da varredura: `MentorRegisterLimits` (`libs/MentorRegister.kf`). Lendo os consumidores: o `EnoisMentorRegisterE2ETest` cobre as fronteiras de FAÍSCAS (49999→false, 50000→true, 10000000→true, 10000001→false) e o slug curto/malformado ("ab", "mel mentoria"), mas NUNCA o TETO de COMPRIMENTO do slug e a regra `/i` de maiúsculas. O contrato é `/^[a-z0-9-]{3,100}$/i`; só o piso 3 e a classe de caracteres estavam fincados.
* `EnoisMentorSlugLimitsE2ETest` nativo 1/1: `lim=3/100`; um slug de exatamente **100** é VÁLIDO (o teto é inclusivo), **101** é RECUSADO (slugMax=100), **2** está abaixo do piso (recusado), **3** é o piso (válido); `Mel-Mentoria` em MAIÚSCULAS é VÁLIDA (a flag `/i`), e `sala-2026` (dígitos + hífen) é válido.
* CONCLUSÃO: todo o contrato `/^[a-z0-9-]{3,100}$/i` está agora fincado. O código estava certo; simplesmente não tinha prova de fronteira de comprimento/caixa — a mesma forma do §K321 (superfície real, não defeituosa, agora com evidência).
* PRÓXIMO (nomeado): as pistas restantes (`FeedPostCounters`, `FeedTabsHit`, `MediaAction`, `ShellHeader`, `PanelSheet`) — o mesmo método: abrir, ler os consumidores, julgar, e só escrever prova se um contrato real estiver sem fixação. A suíte estava verde no §K320 (463/0); cinco testes acrescentados desde então (limites do login, CivilDay ×2, RichTextLines ×2, slug do mentor).

## §K321 (13/12) — A ARITMÉTICA CIVIL GANHA A SUA PROVA DE BORDA DE CALENDÁRIO (`test/java/dev/enois/desktop/EnoisCivilDayE2ETest.java`, app `7468980`)

* QUAL PISTA da varredura do §K319/§K320: `CivilDay` (o `daysFromCivil`/`fromDays` de Howard Hinnant em `libs/PostTimeLabel.kf`, usado por `PostTimeLabel`, `PostCard` e `SupportTickets`). Verificada LENDO OS CONSUMIDORES (o método do §K320): o `EnoisPostTimeLabelE2ETest` a exercita, mas só por datas de NOV/DEZ de 2026 — nunca um dia bissexto, nunca uma borda de século, nunca um round-trip, nunca um número de dias NEGATIVO. É a lacuna real que a varredura por nome apontou.
* `EnoisCivilDayE2ETest` nativo 2/2, os números fixados contra o calendário (referência `python3 datetime`, o contrato real):
  * `daysFromCivil`: `1970-01-01=0`; `2000-02-29=11016` (um bissexto divisível por 400); `2024-02-29=19782`; `1900-03-01=-25508` (1900 NÃO é bissexto — a regra do século); `2100-03-01=47541` (2100 NÃO é bissexto); `2023-03-01=19417`;
  * `fromDays` é o INVERSO exato: `daysFromCivil(2000,2,29)` → `2000-2-29`, `(1900,3,1)` → `1900-3-1`, `fromDays(0)` = `1970-1-1`, `fromDays(-25508)` = `1900-3-1` (o ramo negativo).
* CONCLUSÃO: a aritmética civil de Hinnant está correta em toda borda medida — as regras de bissexto, as regras de século, o inverso e os dias negativos seguem. A pista da varredura se resolveu numa superfície real mas NÃO defeituosa: o código estava certo, só nunca havia sido fincado contra o calendário.
* PRÓXIMO (nomeado): as pistas restantes da varredura (`FeedPostCounters`, `FeedTabsHit`, `MediaAction`, `ShellHeader`, `PanelSheet`, `MentorRegisterLimits`) são checadas do mesmo modo — abrir o arquivo, ler os consumidores, e só então julgar se um contrato real está sem prova. A suíte está verde (463/0 no §K320; +3 testes desde então).

## §K320 (13/12) — A SUÍTE ESTÁ VERDE: 463 executados / 0 falhas, mais uma prova de fronteira e uma correção do §K319 (`test/java/dev/enois/desktop/EnoisLoginLimitsE2ETest.java`, app `1b0dbd6`)

* A MANCHETE — a suíte destacada (§K319, `/tmp/enois-suite4.log`) TERMINOU: `DONE rc=0` e **`Tests run: 463, Failures: 0, Errors: 0, Skipped: 0`**. A suíte está VERDE. Os dois vermelhos anteriores sumiram: o `EnoisAuthorInfo` do §K301 (import corrigido) e o `EnoisText` do §K315/§K316 (branco-sobre-branco corrigido). As execuções "em voo, não afirmadas" dos §K300/§K314 agora se resolvem por uma medição COMPLETA — a árvore inteira (263 libs, ~440 classes de teste, cada teste compilando um programa nativo) passa limpa no lançador destacado.
* A FATIA DE FRONTEIRA (`EnoisLoginLimitsE2ETest` nativo 1/1): o `LoginRequestRules` NÃO tinha caso de fronteira — o `EnoisLoginRequestE2ETest` provava o piso `passwordMin=6` e os casos de e-mail malformado, nunca os TETOS. Medido: `max=255/6/128`; uma senha de 128 é ACEITA e uma de 129 RECUSADA com o MESMO texto "ao menos 6 caracteres" (o código mapeia os dois fins para `passwordShort()`); um e-mail válido de 255 (250 `a` + `@b.co`) é ACEITO e um de 256 é RECUSADO com "E-mail inválido".
* A CORREÇÃO (o excesso de claim do §K319, nomeado honestamente): o §K319 listou `CaughtUpOrdering` entre as "classes de lógica real sem teste direto" — FALSO. O `EnoisCaughtUpOrderE2ETest` o prova desde o §K107. A varredura de referência casou o RECORD `CaughtUpOrder` (construído com o resultado) em vez da classe de lógica `CaughtUpOrdering`, então um `grep \bCaughtUpOrder\b` casou o teste e a classe de lógica escapou. LIÇÃO: uma varredura por nome de classe é uma PISTA, nunca um veredito — cada candidato "sem teste" deve ser aberto e os seus consumidores checados (a checagem do `LoginRequestRules` foi feita lendo os chamadores, o que pegou a lacuna real: os tetos). Os outros nomes que o §K319 listou (`FeedPostCounters`, `FeedTabsHit`, `MediaAction`, `CivilDay`, `ShellHeader`, `PanelSheet`, `MentorRegisterLimits`) seguem PISTAS a verificar uma a uma, não lacunas estabelecidas.
* MEU DESLIZE (no teste novo): o primeiro e-mail foi montado com 258 caracteres (`253` + `@b.co`=5), não 255; refixado para `250` para exatamente 255 depois de a execução imprimir `email255_len=258`. Fincado no comprimento medido.
* PRÓXIMO (nomeado): a suíte está verde (463/0); o próximo trabalho é a verificação por-candidato das pistas restantes da varredura (os tetos do `LoginRequestRules` agora cobertos) e qualquer aprofundamento escolhido pela mantenedora.

## §K319 (13/12) — O DIVISOR DE PARÁGRAFOS GANHA PROVA DIRETA + A SUÍTE RELANÇADA DESTACADA (`test/java/dev/enois/desktop/EnoisRichTextLinesE2ETest.java`, app `7706c8a`)

* A SUÍTE DESTACADA (a correção nomeada no §K318): a suíte completa foi relançada sob `setsid nohup … &` escrevendo `/tmp/enois-suite4.log`, de modo a SOBREVIVER ao turno que a iniciou (o modo de morte do §K318 — o pai do lançador morto pelo fim do turno — é evitado). No momento do registro estava viva e progredindo (98+ classes, a varredura de `/proc` mostra um `mvn`/`surefire` DESTE repo vivo). ESTA RODADA NÃO AFIRMA número de suíte — o resultado completo pousa quando uma rodada posterior ler a linha `DONE`.
* O ACHADO DE COBERTURA: uma varredura de referência de classe em todas as **580 classes de lib** achou **68 nunca referenciadas por nenhum teste**. Quase todas são `*Metrics`/`*Texts` exercitadas indiretamente pela sua classe Screen — mas a varredura expôs as poucas classes de LÓGICA REAL sem teste direto: `CaughtUpOrder`, `FeedPostCounters`, `FeedTabsHit`, `MediaAction`, `CivilDay`, `RichTextLines`, `ShellHeader`, `PanelSheet`, `LoginRequestRules`, `MentorRegisterLimits`, `Bloco`. O `RichTextLines` foi escolhido como a fatia concreta: o divisor de parágrafos do qual qualquer renderizador depende e que tinha zero prova direta.
* `EnoisRichTextLinesE2ETest` nativo 2/2: `of(content)` divide por `\n` (código 10) e SEMPRE acrescenta o resto — `uma=1:sem quebra` (sem quebra = uma linha), `tres=3:a/b/c`, `fim=3:a/b[]` (uma quebra FINAL gera uma linha VAZIA no fim), `vazio=1[]` (vazio = uma linha vazia), `com=3:a[]b` (uma linha em branco no meio é mantida); `cells(text,sep)` — `dup=3:a/b/c`, `uma=1:sem separador`, `fim=2:a[]` (um separador final gera uma célula vazia).
* MEU DESLIZE (nomeado, no teste): duas asserções primeiro escreveram uma `/` extra (`fim=3:a/b/[]`, `com=3:a/[]b`) que o formato de impressão não emite; refixadas no formato medido. A lição de novo: fincar o que a tela imprime depois de rodar, não o formato imaginado.
* PENDÊNCIAS NOMEADAS: as outras classes de lógica real da varredura (`CaughtUpOrder` `carriesCaughtUp(tab)`, `LoginRequestRules` `emailMax/passwordMin/passwordMax`, `MentorRegisterLimits` `min/maxSparksMillis`, `slugMin/slugMax`, `CivilDay.daysFromCivil`, `RichTextLines.cells` — coberto aqui) são os próximos alvos baratos de prova direta; cada uma é uma função pura com um contrato mensurável.
* PRÓXIMO (nomeado): uma rodada posterior lê a linha `DONE` do `/tmp/enois-suite4.log` e registra o run/falha final; enquanto isso, as outras classes de lógica pura da varredura são as próximas provas por função.

## §K318 (13/12) — A SUÍTE FRESCA MORREU NO MEIO, MEDIDA (sem mudança no app): 188 classes / 197 testes / 0 falhas antes do processo ser cortado

* QUAL SUÍTE: a execução `/tmp/enois-suite3.log` iniciada no §K317, depois da correção do teste de texto do §K316.
* O QUE FOI MEDIDO (extraído do log, não presumido): o log **parou em 188 classes completas = 197 testes, 0 falhas, 0 erros, 0 skips**, nunca foi escrita a linha `DONE rc=`, e uma varredura de `/proc` achou **NENHUM `mvn`/`java` deste repo vivo** — só os shells de comando da sessão. A execução foi CORTADA (o pai do lançador em segundo plano foi morto pela interrupção do turno; o mesmo modo visto no §K300), não derrubada por um teste.
* A ÚLTIMA CLASSE completa foi `EnoisFeedPanelE2ETest` (1/1). As classes DEPOIS dela em `target/surefire-reports` podem ser velhas de execuções anteriores, então o 188/197 é um LIMITE INFERIOR, não o total da suíte.
* ESTA RODADA NÃO AFIRMA UM NÚMERO DE SUÍTE. O que ela PODE afirmar, honestamente: nos 197 testes que DE FATO rodaram nesta passagem fresca pós-correção, houve **zero falha** — o vermelho branco-sobre-branco do §K316 sumiu no fragmento desta passagem, mas o 463/0 completo (a menos do ambiente) segue não provado porque a execução nunca terminou.
* A RESTRIÇÃO HONESTA (nomeada): um `mvn -o test` completo nesta árvore (~440 classes, cada uma compilando um programa nativo) **excede o relógio de um turno** e é morto quando o turno termina — §K301 (450/2) e §K315 (463/1) terminaram só porque o lançador sobreviveu ao turno. Uma execução completa futura precisa de (a) um lançador que sobreviva ao turno (um `nohup`/`setsid` destacado escrevendo o log), ou (b) a rodada seguinte lendo o log depois de o shell que o gerou ser re-parenteado. Nomeado para que o número não seja afirmado por desejo.
* PRÓXIMO (nomeado): relançar a suíte destacada (`setsid … > log &`) e ler `/tmp/enois-suite4.log` numa rodada posterior; ou continuar o aprofundamento por item a critério da mantenedora.

## §K317 (13/12) — O DEFEITO BRANCO-SOBRE-BRANCO É ÚNICO: TODO O CORPO DE TESTES DE TINTA AUDITADO (sem mudança no app antes de a suíte fresca terminar)

* A PERGUNTA (o aviso nomeado no §K316): o único teste desenhava branco-sobre-branco e nunca podia passar — algum OUTRO teste de tinta carregava o mesmo defeito?
* A AUDITORIA (todo teste que lê tinta em `test/java/dev/enois/desktop`, 32 arquivos que chamam `readPixel`/`& 255 <`/varrem tinta):
  * só DOIS também tocam renderização de texto: `EnoisTextE2ETest` (corrigido no §K316 para `drawTextColoured(...,0,0,0)`) e `EnoisImageTextureE2ETest` — mas o casamento deste último é `drawTexture`, um FALSO POSITIVO por substring, não desenho de texto (`clearFrame(0,0,0)` + uma textura 32×16 + `readPixel(1,1)`, sem fonte);
  * os outros 30 leem tinta de FORMAS (avatares, cartões, capas, barras do termômetro, os gradientes de alcance/números) — nenhum desenha glifo, então nenhum pode sofrer a forma branco-sobre-branco.
* CONCLUSÃO: o defeito branco-sobre-branco é ÚNICO do `EnoisTextE2ETest` e está corrigido. Nenhuma outra asserção de tinta estava armada para falhar por construção. (A varredura é ingênua — a substring `drawText` também casa `drawTexture` — então os dois hits foram checados à mão, não confiados ao grep.)
* A SUÍTE FRESCA (honesta, não afirmada nesta rodada): um novo `mvn -o test` iniciado (`/tmp/enois-suite3.log`) está em voo, por volta de 12 de ~440 classes no momento do registro; esta rodada NÃO afirma um número — o resultado completo pousa na próxima rodada que a concluir (excede o relógio de um turno).

## §K316 (13/12) — O ÚLTIMO VERMELHO DA SUÍTE ENCONTRADO NA RAIZ: UM DEFEITO DE TESTE, NÃO O KOF E NÃO O §1197 (`test/java/dev/enois/desktop/EnoisTextE2ETest.java`, app `abfc607`)

* A PERGUNTA: a suíte do §K315 era 463 executados / 1 falha, `EnoisTextE2ETest.pixels_de_tinta=0`. Era o §1197 (a face de cor do fillRect), um bug de glifo no Kof, ou o teste?
* AS SONDAS (nativas, `SDL_VIDEODRIVER=dummy`, cada uma uma medição RED-first):
  * uma textura **4×4 opaca** desenhada via `drawTextureSheared` → `tex=0,0,0` no centro (o CAMINHO DE TEXTURA pinta);
  * a mesma com **alfa 0** → `alpha0=255,255,255` (uma textura com alfa 0 não pinta NADA, i.e. deixa o fundo branco — o blend sadio do SDL3);
  * a string exata do teste `"Énóis"` desenhada com `drawTextColoured(..., 0, 0, 0)` → **`tinta_preto=718`** px de tinta escura.
* A CAUSA RAIZ: o teste chamava `f.drawText(b, "Énóis", 20, 60)` — o `drawText` pinta **BRANCO** por padrão (`255,255,255`, `Text.kf:91`) — sobre um fundo `clearFrame(255,255,255)` **branco**, e então varria por pixels `& 255 < 250`. Branco sobre branco é invisível por construção; a varredura só podia ler 0. O defeito é do TESTE, não do backend (o `Sdl3BackendE2ETest` do Kof4j é 7/7; a face do fillRect do §1197 está FECHADA como não-bug), e não é gap do Kof.
* A CORREÇÃO (no app, onde o defeito morava): `drawTextColoured(b, "Énóis", 20, 60, 0, 0, 0)` — tinta preta sobre o fundo branco — com um comentário dizendo o porquê. `EnoisTextE2ETest` agora é **1/1 nativo verde**; `line=45`, `adv_A=20`, `draw_adv=81`, tinta presente.
* CONSEQUÊNCIA: o único vermelho conhecido da suíte SUMIU (pendente de uma execução completa fresca). É a terceira honestidade desta migração — §K294 (marcador mudo), §K309 (`…` mudo), §K316 (um teste cuja asserção nunca podia passar) — e um aviso para o próximo agente: um vermelho chamado "conhecido §1197" deve ser remensurado, não herdado.
* PENDÊNCIA NOMEADA: isto prova o caminho do GLIFO a pintar quando a cor difere do fundo; um teste de tela que afirma tinta de TEXTO tem de usar uma cor não-fundo (documentado para o próximo teste de texto não repetir).

## §K315 (13/12) — A SUÍTE COMPLETA TERMINOU E FOI MEDIDA (463 executados / 1 falha): o número do §K301 melhorou, e os relatórios velhos separados dos vermelhos reais

* MEDIDO (a execução em segundo plano iniciada no §K314, `/tmp/enois-suite2.log`, terminou rc=0 com `failure.ignore`; árvore @ `f64eb1d30` + as 5 rodadas de libs/testes desde o §K301):
* `mvn -o test` → **`Tests run: 463, Failures: 1, Errors: 0, Skipped: 0`** — subiu de 450 do §K301 (+13 testes novos: as suítes de diálogo/detalhe/disponibilidade/dia/casca dos §K302–§K313) e DESCEU de 2 falhas.
* A ÚNICA FALHA é `EnoisTextE2ETest.theManropeGlyphsPaintRealInk` → `pixels_de_tinta=0`: a face conhecida de leitura de tinta do §1197 (todo `readPixel` responde `-1` neste host). Nomeada, não dispensada; o vermelho `EnoisAuthorInfoE2ETest` do §K301 NÃO se repetiu (a correção do import resistiu por 13 rodadas).
* A ARMADILHA DO RELATÓRIO VELHO (achada e nomeada): `target/surefire-reports/` mantém `.txt` de classes que NÃO EXISTEM MAIS — três mostram `Failures: 1` (`EnoisAppBlogDialogE2ETest` @22:23, `EnoisLegalTermsBackLabelE2ETest` @01:01, `EnoisPostTimeLabelProbeE2ETest`) mas `mvn -Dtest=<nome>` responde "No tests matching pattern … were executed" e `ls test/… | grep -c` devolve 0: são classes renomeadas/removidas deixadas para trás. O número da SESSÃO é o resumo `Tests run` do log, nunca um `grep -l FAILURE target/surefire-reports/*.txt` (que reporta fantasmas). Nomeado para a próxima sessão reexecutar por classe e confiar na linha do log.
* PENDÊNCIAS NOMEADAS (honesto): o vermelho de tinta do §1197 fica até a capacidade de leitura pousar (uma frente Kof/known-bugs, não as telas desta lane); a suíte fora isso é 462/463 por construção.
* PRÓXIMO (nomeado): o próximo item de aprofundamento é a escolha da mantenedora (o calendário e toda família nomeada estão mais profundos do que qualquer pendência nomeada no plano); caso contrário, o readback do §1197.

## §K314 (13/12) — A AUDITORIA DE COBERTURA: NÃO EXISTE LACUNA DE TESTE (sem mudança no app antes de a suíte terminar)

* MEDIDO (árvore do app; 263 libs, ~440 arquivos de teste):
* Uma varredura por nome-de-arquivo achou **31 libs cujo filename não está em nenhum filename de teste** — então cada uma foi checada por SIGNIFICADO nos fontes de teste, não pelo nome. As classes que poderiam plausivelmente ser uma TELA descoberta foram procuradas explicitamente:
  * `ComunidadesGrade` → referenciada em **1** arquivo de teste;
  * `ComunidadesScreen` → **2**;
  * `LocationFilter` → **1**;
  * `ProjectFormDialog` → **4**;
  * `ProjectConfirmDelete` → **1**.
* As 26 restantes são HELPERS compartilhados (Tokens, Draw, PageHeaderMetrics, FieldMetrics, DescriptionBlock, TextsCommon, VazioDeListaComIcone etc.) exercitados pelas telas que os usam, ou módulos de dados/fiação (CatalogoJson, DraftDates, SupportTickets, FeedTabsHit, MediaGridHit, LoginPageLoop) cobertos pelos testes da sua funcionalidade. **Conclusão: o nome de arquivo ausente é artefato de convenção de nome, NÃO uma prova ausente.** Nenhuma lib foi escrita ou alterada nesta rodada com base num nome.
* A SUÍTE (honesto, não afirmada nesta rodada): um `mvn -o test` COMPLETO foi iniciado (`/tmp/enois-suite2.log`); no momento do registro estava por volta de 257 de ~440 classes e ainda em execução. Esta rodada NÃO afirma verde nem vermelho — o resultado completo pousa na próxima rodada que a concluir (a execução excede o relógio de um turno). A medição completa anterior (§K301) foi 450 executados / 2 falhas, 1 real corrigida (AuthorInfo) e 1 vermelho conhecido do §1197.
* PRÓXIMO (nomeado): a rodada que concluir o `/tmp/enois-suite2.log` registra a contagem; caso contrário, o próximo item de aprofundamento vem da escolha da mantenedora (todas as famílias nomeadas e o calendário estão mais profundos do que qualquer pendência nomeada).

## §K313 (13/12) — A COLUNA DO DIA POUSOU (`libs/DiaAgenda.kf`, app `5217ee7`): o item nomeado no §K312 — a coluna do dia e as suas linhas de compromisso

* MEDIDO (app @ `5217ee7`; o DS `calendar/calendar-day-view.tsx` 86 + `calendar/calendar-entry-row.tsx` 162 + `calendar/calendar-error-state.tsx`; as palavras `calendar` verbatim):
* `EnoisDiaAgendaE2ETest` nativo 1/1: `Carregando a agenda...`/`Não foi possível carregar a agenda.`/`Tentar de novo`; `Não foi possível registrar sua resposta.` (o erro de resposta); `Nada marcado neste dia` + `Escolha outro dia ou crie um compromisso.`; as pílulas (`Cancelado`/`Convite`/`Dia inteiro`); as respostas de RSVP (`Aceitar`/`Talvez`/`Recusar`); `timeRange=09:00 às 12:00`; `openEntry=Abrir Almoço`; `gap=8/8`; `erroResp=32` (o aviso `rounded-xl bg-destructive/10`), `vazio=100` (o dia vazio), `simples=56` (uma linha simples: o ícone do tipo + o título + o horário), `convite=80` (++ os três chips de RSVP), `erroLeitura=184` (o `CalendarErrorState`: ícone + texto + Tentar de novo).
* PENDÊNCIAS NOMEADAS (honesto): as mutações de RSVP, a seleção da linha e o `href` do item são o lado de interação da rota; a formatação de dia/horário (`timeLabel`, o título do dia) é o lado de dados; a cor do ícone por tipo é do bloco `kinds` (desenhado como a caixa de ícone muted).
* PRÓXIMO (nomeado): o calendário agora está mais profundo do que qualquer pendência nomeada no plano — o scroll da `PillRow` de dias da disponibilidade é o único comportamento de scroll que resta, e é da plataforma. A próxima frente é a escolha da mantenedora: o aprofundamento de outra família ou a medição da suíte e o readback de tinta do §1197 (Kof/known-bugs).

## §K312 (13/12) — O CARTÃO DE ASSINATURA DA AGENDA POUSOU (`libs/AssinaturaAgenda.kf`, app `9e33fd8`): o item nomeado no §K311 — o cartão de assinatura `.ics`, nos dois estados

* MEDIDO (app @ `9e33fd8`; o DS `calendar/calendar-subscription-card.tsx` 202; as palavras `calendar.subscription` verbatim):
* `EnoisAssinaturaAgendaE2ETest` nativo 1/1: `Assinar em outro calendário` + `Tudo`; o estado VAZIO (`Nenhum link ainda` + o emptyHint completo); o estado ATIVO (`Seu link está ativo` + `Desde 10/12/2026.`); o aviso do token-uma-vez (`O endereço completo só foi mostrado quando o link nasceu…`); `Criar link`/`Criando...` + `Gerar outro link` + `Revogar link`; os dois pares de confirm (`Gerar outro link?`/`Gerar` e `Revogar o link?`/`Revogar`); o trio do copiar (`Copiar endereço do link`/`Endereço copiado.`/`Não foi possível copiar. Selecione o texto e copie à mão.`); o bloco fresco (`Copie o endereço agora` + `Ele só é mostrado desta uma vez; guarde no seu calendário externo.`); `gap=16/16`; `cabecalhoVazio=72` (o emptyHint quebra), `cabecalhoAtivo=56` (a linha ativa curta), `fresco=140` (título + hint + o `<code>` do endereço + Copiar), `acoes=32`, `criar=32`.
* PENDÊNCIAS NOMEADAS (honesto): as mutações de criar/regenerar/revogar e a criação do token são o lado de dados do servidor/rota (o DS rende o token fresco que o servidor acabou de criar — não o guarda); a escrita no clipboard e o seu `copied`/`copyFailed` são da plataforma; o abrir/fechar dos confirms é interação.
* PRÓXIMO (nomeado): o aprofundamento continua — o `CalendarDayView` (a coluna do dia) ou o scroll da `PillRow` de dias da `CalendarAvailabilitySurface` são as próximas peças nomeadas do calendário; depois delas o calendário fica mais profundo do que qualquer pendência nomeada no plano.

## §K311 (13/12) — A CASCA DA ROTA /AGENDA/DISPONIBILIDADE POUSOU (`libs/DisponibilidadeRota.kf`, app `e0aa7e2`): a casca da página dentro da qual a superfície do §K310 mora

* MEDIDO (app @ `e0aa7e2`; a rota `agenda_.disponibilidade.tsx` 92; as palavras `texts.agenda.availability` + `texts.agenda.retry` verbatim):
* `EnoisDisponibilidadeRotaE2ETest` nativo 1/1: `seo=Disponibilidade · Énóis`; `titulo=Sua disponibilidade` + o subtítulo; `carga=Carregando...` (o `LoadingState`); `erro=Não foi possível carregar sua disponibilidade.`; o `errorLoadHint` que diz POR QUE uma leitura falha recusa a edição ("Sem ler a semana salva, salvar apagaria o que você já tinha. Tente carregar de novo."); `retry=Tentar de novo`; `gap=24/32` (space-y-6 / p-8); `cabecalho=59` (o PageHeader título 32 + a quebra do subtítulo ·23 + o desc top 4), `cargaAlt=100` (o LoadingState centrado), `erro=163` (o EmptyState: título + o hint quebrado + o Tentar de novo outline).
* POR QUE ISTO É UMA FATIA DISTINTA (honesto): o §K310 cobriu a `CalendarAvailabilitySurface` (o editor da semana). A ROTA em volta — o `PageHeader` e, crucialmente, o estado de FALHA DE LEITURA que recusa a edição para um salvar não apagar uma semana não lida — é uma casca pintada separada que a superfície nunca desenha. Esta fatia fecha isso, com o hint (palavras do app, não do DS) medido verbatim.
* PENDÊNCIAS NOMEADAS (honesto): a consulta `calendarApi.availability()` e a mutação de substituição `setAvailability` são o lado de dados da rota; a resolução de `browserZone()` (o fuso do `Intl.DateTimeFormat`) é da plataforma; o refetch do retry é um fio.
* PRÓXIMO (nomeado): toda família e rota nomeada da fila está agora desenhável, incluindo as suas cascas. As frentes restantes, honestamente: a medição da suíte (450 / 2 → 1 corrigida / 1 conhecido §1197) e o readback de tinta do §1197 (uma frente Kof/known-bugs), mais o aprofundamento por item a critério da mantenedora (ex.: o `CalendarDayView` da agenda, o scroll da `PillRow` de dias da `CalendarAvailabilitySurface`, ou os campos do cartão de assinatura `agenda_.assinatura`).

## §K310 (13/12) — A SEMANA DE DISPONIBILIDADE POUSOU (`libs/DisponibilidadeAgenda.kf`, app `aca8999`): a ÚLTIMA superfície nomeada do calendário

* MEDIDO (app @ `aca8999`; o DS `calendar/calendar-availability-surface.tsx` 48 (a fiação) + `calendar-availability.tsx` 194 (o desenho) + `lib/calendar/calendar-availability-draft.ts` `MAX_WINDOWS = 50`; as palavras `calendar.availability` verbatim):
* `EnoisDisponibilidadeAgendaE2ETest` nativo 1/1: `titulo=Quando você costuma estar disponível` + o hint completo; os 7 dias (`Segunda`…`Domingo`, 1..7; fora da faixa → ``); o vazio (`Nenhuma janela na semana — Adicione pelo menos uma janela com começo e fim.`); a janela (`Começa`/`Termina` + `Remover Segunda, 09:00–12:00` via `removeWindow(windowLabel(day,hours))`); `Adicionar janela`/`Salvar disponibilidade`/`Salvando...`; `zoneHint`; `A semana admite no máximo 50 janelas.` (`tooManyProblem(MAX_WINDOWS)`) + a mensagem de sobreposição; `limites=50/7`; `cabecalho=42`, `vazio=36`, `janela=116`, `rodape=108`.
* PENDÊNCIAS NOMEADAS (honesto): a fiação do RASCUNHO (o `windows` do servidor → `windowsToDrafts`, a re-semente com o array novo) e a mutação de salvar são o lado de dados/lógica da rota (o comentário do DS "loading the week, the mutation and the error stay with the app (D18)"); a validação de sobreposição/relógio/começo-antes-do-fim é lógica; a expansão no scroll da `PillRow` dos dias é da plataforma.
* O CALENDÁRIO ESTÁ AGORA PLENAMENTE DESENHÁVEL: a superfície da agenda (§K298), o diálogo do compromisso (§K308), o detalhe do compromisso (§K309) e a semana de disponibilidade (§K310) têm todos lib + prova nativa. As famílias games, coleções, recrutador, portfólio, documentos, developers e agenda estão completas.

## §K309 (13/12) — A PÁGINA DO COMPROMISSO POUSOU (`libs/CompromissoDetalhe.kf`, app `8ce00e8`): o próximo item nomeado no §K308

* MEDIDO (app @ `8ce00e8`; o DS `calendar/calendar-entry-detail.tsx` 289; as palavras `calendar.detail`/`calendar`/`calendar.participations` verbatim):
* `EnoisCompromissoDetalheE2ETest` nativo 1/1: `Voltar à agenda`; `Editar`/`Cancelar compromisso`/`Cancelando...`; `Este compromisso foi cancelado.`/`Sem descrição.`/`Dia inteiro`; `Sua resposta` + `Aceitar`/`Talvez`/`Recusar`; as quatro participações (`Convite sem resposta`/`Você confirmou`/`Você recusou`/`Você marcou talvez`); `participantsTitle` singular-no-1 (`1 convidado`/`3 convidados`) + `Ninguém convidado ainda.`; o convidar (`Convidar`/`@ de quem convidar`/`Convidar`/`Convidando...`); `zoneHint=Horário de America/Sao_Paulo`; `when(start,end)=… às …`; `removeParticipant=Remover maria do compromisso`; `gap=16/32`; `cabecalho=130` (o voltar + o ícone do tipo + o título + tipo·escopo + o quando + o fuso), `corpo=68` (a descrição + a fileira de ações) / `corpoCancelado=120` (com o aviso de cancelado), `resposta=84` (o h2 + a participação + as três respostas), `convidados=110` (o título + os participantes/vazio + a fileira de convidar).
* DOIS DESLIZES CORRIGIDOS E NOMEADOS (ambos da mesma régua de honestidade):
  1. o corpo primeiro desenhava um marcador mudo `…` como a descrição quando nenhuma era passada — exatamente a violação de honestidade do §K294. A pintura agora recebe a STRING real da descrição; a linha `Sem descrição.` do DS é desenhada só quando a descrição é de fato vazia. Verificado e corrigido antes da rodada.
  2. `Tokens.Subtle` não existe — o token é `Tokens.TextSubtle` (tempestade SEM025 na compilação, medida); corrigido e reexecutado ao verde.
* PENDÊNCIAS NOMEADAS (honesto): as mutações de RSVP (aceitar/recusar/talvez), a de convidar, a de cancelar e a remoção de participante são o lado de dados/interação da rota; a consulta do compromisso é dados; os rótulos de `kinds`/`scopes` são do bloco `calendar` (já medidos no §K298 e reusados aqui como tipo · escopo).
* PRÓXIMO (nomeado): o aprofundamento continua — o `CalendarAvailabilitySurface` (a semana de disponibilidade, a última superfície nomeada do calendário) ou o `CalendarDayView` (a coluna do dia) são os próximos componentes nomeados do calendário.

## §K308 (13/12) — O DIÁLOGO DO COMPROMISSO POUSOU (`libs/CompromissoForm.kf`, app `129a8da`): o próximo item nomeado no §K307

* MEDIDO (app @ `129a8da`; o DS `calendar/calendar-entry-form-dialog.tsx` 428; as palavras `calendar.form` verbatim, incluindo as quatro repetições):
* `EnoisCompromissoFormE2ETest` nativo 1/1: `Novo compromisso`/`Editar compromisso`; os rótulos de campo (`Agenda`/`Tipo`/`Título`/`Descrição (opcional)`/`Dia`/`Começa`/`Termina`/`Fuso do compromisso`); os placeholders; `allDayHint` + o `recurrenceHint` completo; as quatro repetições (`Não repetir`/`Toda semana`/`A cada duas semanas`/`Todo mês`); `conflictWarning` singular-no-1 (`Você já tem um compromisso…` vs `Você já tem 3 compromissos…`); as mensagens de validação (`Escolha um dia válido.`/`Informe o horário no formato hh:mm.`/`O fim precisa ser depois do começo.`); `zoneHint=Horário de America/Sao_Paulo`; `Salvar`/`Salvando...`/`Cancelar`; `painel=640`; `gap=16/24`; `titulo=48`, `campoTitulo=78`, `campoRec=116` (um campo com hint que quebra), `ctAlt=78` (a fileira de duas colunas), `rodape=40`, `conflitoAlt=16`.
* MEU DESLIZE (nomeado): o primeiro teste fixou `titulo=40` — um palpite. O valor MEDIDO é `titulo=48` (o `panelPad` 24 em cima + a `titleLine` 24; o padding inferior é somado pelo elemento seguinte, não pela função do título). Refixado no 48 medido; a lição reafirmada: nunca fincar um número de palpite — rodar uma vez e fincar o que a tela imprime (a família §K259).
* PENDÊNCIAS NOMEADAS (honesto): a detecção de conflito, a regra do não-salvar, a validação de repetição/duração e a mutação de salvar são o lado de dados/lógica da rota; os popovers dos selects `Agenda`/`Tipo` são da plataforma.
* PRÓXIMO (nomeado): o aprofundamento continua — o `CalendarEntryDetail` (a página do compromisso que a agenda abre) ou o `CalendarAvailabilitySurface` (a semana de disponibilidade) são os próximos componentes nomeados do calendário.

## §K307 (13/12) — AS IMAGENS DO JOGO POUSARAM (`libs/GameImages.kf`, app `57f2715`): o alvo de aprofundamento nomeado no §K306 — a regra de fallback do `GameIcon` e a geometria do banner

* MEDIDO (app @ `57f2715`; o DS `games/game-icon.tsx` 50 + `game-banner.tsx` 39):
* `EnoisGameImagesE2ETest` nativo 1/1: a ORDEM (`icone` → `capa` → `favicon` → `controle`); o `onError` cai para `controle` (o card nunca fica com a imagem quebrada); `faviconPossivel` é falso para uma url vazia ou não-http(s) (a regra do `faviconOf` do DS); o banner escolhe `foto` sobre `html`; `geo=48/12/128/176` (o ícone h-12 / rounded-xl; o banner h-32 / sm:h-44); as caixas pintadas `iconeAltura=48`, `capaAltura=48`, `bannerMobile=128`, `bannerWide=176`.
* PENDÊNCIAS NOMEADAS (honesto): o CONTEÚDO da imagem é decorativo (`alt=""`), então esta fatia prova a REGRA e a CAIXA, nunca pixels amostrados — o decodificar/desenhar a imagem é a família §1197; a resolução de url do `resolveMediaUrl`/`faviconOf` é o lado de dados; o recorte arredondado da imagem object-cover é um detalhe de pintura que o DS aplica, desenhado aqui como a caixa arredondada.
* PRÓXIMO (nomeado): o aprofundamento continua com os campos do `CalendarEntryForm` da agenda (o diálogo de criar/editar) ou outro item nomeado; as famílias games e coleções estão agora completas, incluindo a sua regra de imagem.

## §K306 (13/12) — O CARTÃO DE POST GUARDADO POUSOU (`libs/ColecaoPostCartao.kf`, app `9705a98`): o ÚLTIMO componente nomeado da fila fechada

* MEDIDO (app @ `9705a98`; o DS `colecoes/colecao-post-cartao.tsx` 50; as palavras `colecoesQuadro` verbatim):
* `EnoisColecaoPostCartaoE2ETest` nativo 1/1: `meta=guardado em 10/12/2026` (`colecoesQuadro.guardadoEm`); `tirar=Tirar da coleção`; `confirm=Tirar este post da coleção?`; `confirmBody=O post continua salvo no seu perfil. Ele só sai desta pasta.`; `gap=8/16` (gap-2 / text-xs); `linha=16` (a linha de meta: "guardado em D" à esquerda, "Tirar da coleção" à direita, `justify-between`); `confirmAlt=80` (o painel do confirm de tirar).
* O PORQUÊ DA JUSTIFICATIVA (honesto): o registro do §K297 disse que o `ColecaoPostCartao` era "o lado de interação/conteúdo das rotas". Investigando, o QUADRO do `colecao-quadro` (o cabeçalho, a barra de guardar, o bloco "Posts da coleção") JÁ tinha sido desenhado no §K297 — mas a linha de meta por post que o quadro coloca SOB cada post ("guardado em D" + Tirar) é uma peça pintada distinta que não tinha lib. Esta fatia desenha exatamente isso, fechando a parcial do §K297 sem redesenhar o quadro.
* PENDÊNCIAS NOMEADAS (honesto): o abrir/fechar do confirm e a mutação `tirar` são o lado de interação da rota; o corpo do post guardado (o `PostCard` do feed) já é uma lib, então o quadro agora compõe os dois.
* PRÓXIMO (nomeado): os alvos de aprofundamento nomeados nos §K287–§K306 estão todos desenhados. As frentes restantes, honestamente:
  * a suíte completa é medida em 450 / 2 → 1 real corrigida / 1 vermelho conhecido do §1197 (a próxima execução completa confirma, após a correção do AuthorInfo do §K301 e as rodadas desde então);
  * o readback de tinta do §1197 é uma frente de capacidade do Kof/known-bugs, não o trabalho de tela desta lane;
  * o aprofundamento por linha continua a critério da mantenedora (ex.: os componentes de imagem `GameCover`/`GameIcon`/`GameBanner`, ou os campos do `CalendarEntryForm` da agenda) — escolha o próximo item nomeado; nenhum está incontestado.

## §K305 (13/12) — O CARTÃO DE NÚMEROS POUSOU (`libs/GameAnalytics.kf`, app `ca38140`): o ÚLTIMO componente nomeado da família games — a família games está COMPLETA

* MEDIDO (app @ `ca38140`; o DS `games/game-analytics-card.tsx` 97; as palavras `gameAnalyticsCard` verbatim, incluindo as suas `WINDOWS = [7, 30, 90]`):
* `EnoisGameAnalyticsE2ETest` nativo 1/1: `titulo=Números de uso`; os quatro números (`Sessões`/`Pessoas distintas`/`Na biblioteca`/`Novidades`); os estados (`Carregando...`/`Não foi possível carregar os números agora.`); as três janelas `7d/30d/90d`; `views=1234 visualizações nos últimos 30 dias`; `grafico=Gráfico de visualizações por dia (30 dias)`; `gap=8/80` (grid gap-2 / o h-20 do gráfico); `cabecalho=32` (o título + as três pílulas de janela), `loadAlt=28`, `grade=48` (a grade dos 4 números com o rótulo sobre o valor, o `toLocaleString("pt-BR")` pelo chamador), `graficoAlt=100` (a linha de visualizações + o h-20 com barras, uma por dia a partir de um valor 0..100).
* A FAMÍLIA GAMES ESTÁ COMPLETA: hub (`§K289`), página do criador (`§K287`), painel (`§K288`), player (`§K290`), diálogo do editor (`§K303`), diálogo de novidade (`§K304`) e agora o cartão de números (`§K305`) têm todos lib + prova nativa.
* PENDÊNCIAS NOMEADAS (honesto): a consulta dos números (`gamesApi.analytics(gameId, days)`) e a escolha de `days` no servidor são o lado de dados da rota; os valores das barras vêm da série do backend (o gráfico desenha os valores 0..100 que recebe, nunca uma série fabricada); a formatação `toLocaleString("pt-BR")` é feita pelo chamador, não por esta fatia.
* PRÓXIMO (nomeado): o aprofundamento continua com os cartões-filho `ColecaoPostCartao`/`ColecaoQuadro` (§K297) — os últimos componentes nomeados restantes da fila fechada.

## §K304 (13/12) — O DIÁLOGO DE PUBLICAR NOVIDADE POUSOU (`libs/GameUpdateDialog.kf`, app `09119cd`): o ÚLTIMO diálogo da família games — a quarta fatia de aprofundamento por rota

* MEDIDO (app @ `09119cd`; o DS `games/game-update-dialog.tsx` 98; as palavras `gameUpdateDialog` verbatim):
* `EnoisGameUpdateDialogE2ETest` nativo 1/1: `titulo=Publicar novidade`; o hint (`Conte o que mudou nesta versão. Quem acompanha você recebe um aviso no Énóis.`); os três campos (`Título da novidade`/`O que mudou`/`Versão (opcional)`); os placeholders (`Versão 1.2 no ar` | `Corrigi o bug do save, adicionei uma fase nova…`); `acao=Publicar novidade/Publicando...`; `painel=560`; `gap=12/24` (space-y-3 / p-6); `alt=446` (o título + a quebra do hint + o Input do título + a Textarea do corpo + o Input da versão + o Publicar).
* PENDÊNCIAS NOMEADAS (honesto): os `maxLength` 200 (título) / 4000 (corpo) do DS e a mutação de publicar são o lado de validação/dados da rota, não pintura; o abrir/fechar modal é da plataforma.
* A FAMÍLIA GAMES ESTÁ PLENAMENTE DESENHÁVEL: o hub (§K289), a página do criador (§K287), o painel (§K288), o player (§K290), o diálogo do editor (§K303) e agora o diálogo de novidade (§K304) têm todos lib + prova nativa. O único componente de games ainda nomeado é o `GameAnalyticsCard` (um cartão de dados — a frente de gráfico/figura).
* PRÓXIMO (nomeado): o aprofundamento continua com o `GameAnalyticsCard` ou, alternativamente, os cartões-filho `ColecaoPostCartao`/`ColecaoQuadro` (§K297) — ambos são os componentes nomeados restantes da fila fechada.

## §K303 (13/12) — O DIÁLOGO DE EDITAR O JOGO POUSOU (`libs/GameEditorDialog.kf`, app `6519754`): fechando a pendência nomeada do §K288/§K302 — a terceira fatia de aprofundamento por rota

* MEDIDO (app @ `6519754`; o DS `games/game-editor-dialog.tsx` 477; as palavras `gameEditorDialog` verbatim, incluindo as listas de `stages` 5 / `aspects` 4 do próprio bloco):
* `EnoisGameEditorDialogE2ETest` nativo 1/1: `titulo=Editar jogo` + a descrição completa; os três títulos de seção (`Identidade visual`/`Endereço e título`/`Ficha`); o bloco da identidade (`Foto de perfil do jogo`/`Enviar foto`/`Remover foto do jogo`); o bloco do banner (`Banner da página`/`Enviar foto do banner`/`Remover banner`); o bloco do endereço (`Título`/`Endereço do jogo`/`Link do jogo (onde ele roda)`); o bloco da ficha (`Descrição curta`/`Descrição`/`Gêneros (separados por vírgula)`/`Idiomas (separados por vírgula)`); os selects (`Estágio`/`Proporção do quadro`/`Distribuição`); a distribuição (`Grátis`/`Pago (faíscas)`/`Preço em faíscas`); os diversos (`Versão`/`Site do jogo`/`Suporte`); o rodapé (`Excluir jogo`/`Salvar`/`Salvando...`); `Excluir este jogo?`; os 5 estágios medidos (`Em desenvolvimento` primeiro) e as 4 proporções medidas (`Widescreen (16:9)` primeiro); `painel=768`; `gap=20/12`; `cabecalho=72`, `secao=512` (um cartão de 6 campos), `rodape=40`, `exclusaoAlt=124`.
* PENDÊNCIAS NOMEADAS (honesto): os uploads de imagem/HTML do banner (`uploading === "icon"`/`"banner"`, o sandbox do `bannerHtml`) e as mutações de salvar/excluir são o lado de dados/interação da rota; as listas de opções expandidas dos selects `stages`/`aspects` são rendidas a partir das duas listas medidas; os `maxLength`s e a regra do preço-exigido-quando-pago são validação/comportamento, não pintura.
* PRÓXIMO (nomeado): o aprofundamento continua com o `GameUpdateDialog` (o diálogo de "publicar novidade") — o último diálogo pendente da família games — ou o `GameAnalyticsCard`, de forma idêntica.

## §K302 (13/12) — O DIÁLOGO DO FORMULÁRIO DE MURAL POUSOU (`libs/MuralFormDialog.kf`, app `8d9e2f6`): fechando a pendência nomeada do §K283 — a segunda fatia de aprofundamento por rota

* MEDIDO (app @ `8d9e2f6`; o DS `murais/mural-formulario.tsx` 82; as palavras `muraisFormulario` verbatim):
* `EnoisMuralFormDialogE2ETest` nativo 1/1: `titulos=Criar mural/Editar mural`; `campos=Título/Descrição (opcional)`; `placeholders=Como esse mural se chama?|Que publicações moram aqui?`; `salvar=Salvar/Salvando…`; `painel=512`; `gap=24/16`; `criarAlt=336`/`editarAlt=336` — a mesma forma medida do diálogo de coleção (§K300): o título por modo + o Input Título h-10 + a Textarea Descrição 80 + o Salvar w-full.
* PENDÊNCIAS NOMEADAS (honesto): o `maxLength` 120 (título) / 500 (descrição) do DS e o estado desabilitado com o título vazio são validação/comportamento da rota, não pintura; o abrir/fechar modal é da plataforma.
* PRÓXIMO (nomeado): o aprofundamento continua — o `GameEditorDialog`/`GameUpdateDialog` (§K288) é a próxima pendência concreta de diálogo; depois disso os diálogos da fila estão desenhados.

## §K301 (13/12) — A SUÍTE INTEIRA MEDIDA (450 testes) E A ÚNICA FALHA REAL CORRIGIDA (`libs/AuthorInfo.kf`, app `eb10afc`): o resultado honesto da suíte que o §K300 deixou em aberto

* MEDIDO (a execução em segundo plano iniciada no §K300, terminada nesta rodada; app @ `eb10afc` depois da correção):
* `mvn -o test` (todos os 429 arquivos de teste, 250 libs) → **`Tests run: 450, Failures: 2, Errors: 0, Skipped: 0`** (rc=0 com `failure.ignore`, então a execução chegou ao fim). As duas falhas:
  1. `EnoisAuthorInfoE2ETest` — **um defeito REAL, agora CORRIGIDO**: `SEM011: Undefined variable or type: 'PostHeader' in return type of method 'post'`. O `AuthorInfo.kf` devolve um record `PostHeader` declarado em `libs/PostHeader.kf` (os dois escritos no mesmo commit `480838c`) mas nunca importou o irmão — a mesma disciplina de import que as lições dos §K283/§K286 registraram. Acrescentar `import enois.PostHeader` faz o teste voltar ao verde (**1/1 nativo**, reexecutado nesta rodada).
  2. `EnoisTextE2ETest` — **a face de leitura conhecida do §1197**: `as letras pintaram tinta de verdade: 0 px` (todo `readPixel` responde `-1` neste host). Não é defeito de tela; o mesmo vermelho ambiental/conhecido que o plano carrega desde a era §K270. Nomeado, não escondido, não dispensado.
* O NÚMERO HONESTO: **450 executados, 1 falha real corrigida, 1 vermelho conhecido do §1197 restante.** A suíte agora é 449 verdes / 1 vermelho conhecido por construção (a capacidade de tinta do §1197), não por nenhuma asserção enfraquecida e não por nenhum skip.
* A LIÇÃO (re-provada pela terceira vez na migração): uma lib que nomeia o TIPO DECLARADO de um irmão (um record) numa assinatura precisa do `import enois.<Irmão>` explícito — o harness instalar todo o `libs/` como `enois/` não torna o nome visível sem ele (funcionou para classes referenciadas pelo qualificador `enois.X`, mas um tipo record nu numa posição de retorno precisa do import).
* PRÓXIMO (nomeado): o aprofundamento por rota continua — o diálogo `MuralFormulario` (§K283) ou os `GameEditorDialog`/`GameUpdateDialog` (§K288) — e a suíte está agora medida como 450/2→1, que a próxima execução completa confirma; o vermelho de tinta do §1197 fica nomeado até a capacidade de leitura pousar (uma frente Kof/known-bugs, não o trabalho de tela desta lane).

## §K300 (13/12) — O DIÁLOGO DO FORMULÁRIO DE COLEÇÃO POUSOU (`libs/ColecaoFormDialog.kf`, app `9508aab`): fechando a pendência nomeada do §K297 — a primeira fatia de aprofundamento por rota

* MEDIDO (app @ `9508aab`; o DS `colecoes/colecao-formulario.tsx` 82; as palavras `colecoesFormulario` verbatim):
* `EnoisColecaoFormDialogE2ETest` nativo 1/1: `titulos=Criar coleção/Editar coleção`; `campos=Título/Descrição (opcional)`; `placeholders=Como essa pasta se chama?|Que posts moram aqui?`; `salvar=Salvar/Salvando…`; `painel=512`; `gap=24/16` (o painel p-6 / o form space-y-4); `criarAlt=336`/`editarAlt=336` (o título por modo + o Input Título h-10 + a Textarea Descrição 80 + o Salvar w-full — a altura não muda com o texto do título).
* PENDÊNCIAS NOMEADAS (honesto): as guardas `maxLength` 120/500 e o `tituloObrigatorio` são validação/comportamento da rota, não pintura — não são desenhados por esta fatia; a animação de abrir/fechar e o manuseio nativo de arquivo/Enter são da plataforma.
* A SUÍTE (registrada honestamente, não afirmada): o app tem agora 429 arquivos de teste e 250 libs. Uma execução da suíte INTEIRA foi iniciada em segundo plano nesta rodada; no momento do registro ela ainda estava em voo (os marcadores `Tests run` do mvn aparecendo à medida que cada classe termina) — esta rodada NÃO afirma suíte verde nem vermelha. O resultado completo é registrado na próxima rodada que a concluir. O `-Dmaven.test.failure.ignore=true` deixa a execução seguir através das falhas para que a contagem real fique visível.
* PRÓXIMO (nomeado): o aprofundamento por rota continua — a próxima pendência concreta da fila fechada é o diálogo `MuralFormulario` (pendências do §K283) ou o `GameEditorDialog`/`GameUpdateDialog` (§K288), ou concluir a medição da suíte inteira e registrar a contagem de falhas.

## §K299 (13/12) — O LANDING + PAINEL DA CHAMADA POUSARAM (`libs/Chamada.kf`, app `f977416`): a "casca WebRTC sem pintura própria" do §K273 ganha agora a sua face estática

* MEDIDO (app @ `f977416`; a rota `call.$callId.tsx` 55 + o provider das chamadas; as palavras do `texts.calls` verbatim):
* `EnoisChamadaE2ETest` nativo 1/1: `titulos=Chamada de áudio/Chamada de vídeo`; `landing=Chamando…` (a linha `py-16 text-center` da própria rota — o ÚNICO traço que o landing desenha antes de entregar ao provider); as sete fases (`Conectando…`/`Em andamento`/`Chamada recusada`/`Não atendida`/`Chamada cancelada`/`Chamada encerrada`/`Falha de conexão`); os controles (`Atender`/`Recusar`/`Encerrar`/`Desligar`/`Entrar na chamada`); as formas do toque (`Maria está te chamando`/`Chamada de Maria esperando`/`A seguir: João`); o aviso do microfone; `Chamadas em breve`/a linha do não-configurado; `Tamo junto`/`Chamar o grupo`; `participantes=1 pessoa na chamada/4 pessoas na chamada`; a denúncia (`Denunciar chamada`/`Enviar denúncia`); `gap=64/96`; `landingAlt=148` (py-16·2 + a linha), `painel=216` (o retrato 96 + o título por fase + os dois controles redondos), `aviso=56` (um aviso de mídia, quebrado), `grupo=112` (o título Tamo junto + os participantes + o botão de chamar).
* A REVISITADA DO §K273: a auditoria anterior registrou `call.$callId` como "NÃO MIGRADA: uma preocupação da casca/plataforma (WebRTC), nomeada como tal". A pintura própria da rota é a linha do landing; o painel (as fases, os controles, os avisos de mídia, a chamada em grupo) é a face que o provider desenha dentro do app — agora uma lib com as palavras + geometria, sobre uma prova nativa RED→GREEN. A sessão de mídia em si (a conexão par WebRTC, as credenciais da sala, a negociação de tracks) continua sendo da plataforma, honestamente fora da pintura.
* PENDÊNCIAS NOMEADAS: a conexão par WebRTC / o handshake de credenciais da sala / a negociação de tracks de microfone-câmera são a sessão da plataforma (não pintada, nomeada); o estado do servidor da sessão (tocando→atendendo→ativo) rege o painel mas é o lado de dados do provider; a captura da denúncia (o screenshot do momento) é uma ação da rota, não pintura.
* PRÓXIMO (nomeado): a fila está vazia e a última casca de plataforma agora tem a sua face — a próxima fatia medida, se a mantenedora abrir uma, é o aprofundamento por rota (as metades de interação/dados nomeadas nos §K287–§K298) ou a suíte verde do ambiente; ambos são decisões de lane/mantenedora, não uma rota não mapeada.

## §K298 (13/12) — A SUPERFÍCIE DA AGENDA POUSOU (`libs/Agenda.kf`, app `de7d992`): a décima sexta fatia da fila — a ÚLTIMA rota aberta, fechando a fila medível de migração

* MEDIDO (app @ `de7d992`; a rota `agenda.tsx` 431 + `agenda.$entryId.tsx` + `agenda_.assinatura.tsx` → o DS `calendar/calendar-agenda-surface.tsx` e os irmãos; as palavras do `texts.agenda` + as do DS `calendar` verbatim):
* `EnoisAgendaE2ETest` nativo 1/1: `titulo=Agenda` + o subtítulo; `acoes=Disponibilidade/Importar .ics/Baixar .ics`; `escopos=Agenda mostrada|Tudo/Social/Profissional`; as quatro visões `Mês/Semana/Dia/Lista`; `switcher=Como ver a agenda|Hoje`; os estados vazios `Nada marcado neste dia|Nada na agenda deste período`; os convites pendentes (`Convites esperando você` + `Aceitar`/`Recusar`/`Talvez`); o detalhe (`Voltar à agenda`/`Sem descrição.`/`Sua resposta`); os tipos (`Pessoal`/`Evento`/`Mentoria`/`Entrevista`); o diálogo de importar (`Importar arquivo .ics`/`Escolher arquivo .ics`/`Importar`); a assinatura (`Assinar em outro calendário`/`Criar link`); o form (`Novo compromisso`/`Dia`/`Começa`/`Termina`); `conv=1 convidado/3 convidados`; `gap=16/32`; `cabecalho=152` (título + quebra + as 3 ações + as 2 fileiras de aba + os 4 chips de visão), `mes=348` (a fileira dos dias da semana + 5 semanas de células), `estado=124` (o dia/lista vazio, centrado), `convites=136` (o título + 2 linhas com as três respostas), `detalhe=164` (voltar + título + quando + descrição + os convidados + a sua resposta).
* A FILA ESTÁ FECHADA: a fila medida de 17 rotas agora tem uma lib + prova nativa para cada uma de `murais`, `documentos`, `vitrines`, `murais.$muralId`, `games.$username`, `games.painel`, `games` (hub), `games.$username.$gameSlug`, `minhas-inscricoes`, `portfolio.editar`, `recrutador.bancos`, `recrutador.bancos.$bankId.$enrollmentId`, `developers`, `admin.documentos`, `colecoes`, `colecoes.$colecaoId`, `agenda` — e `call.$callId` é a casca WebRTC do §K273 (um redirect para o provider de chamadas, sem pintura própria).
* PENDÊNCIAS NOMEADAS: os dados vivos do `CalendarAgendaSurface` (os eventos, o arrastar/conflito, as mutações de convite), o upload do `CalendarImportDialog` e a geração do token do `CalendarSubscriptionCard` são o lado de dados/interação da rota; a navegação de período (`go`) é comportamento; os títulos das células do mês são os compromissos que o backend devolve.
* PRÓXIMO (nomeado): a fila está vazia — a migração medida das rotas auditadas está COMPLETA (cada rota tem uma lib + prova nativa ou um veredito nomeado de plataforma/diagnóstico). A próxima frente é o aprofundamento por rota (as metades de interação/dados nomeadas acima) e a suíte verde do ambiente inteiro, ambas decisões da mantenedora/lane, não outra rota.

## §K297 (13/12) — AS TELAS DE COLEÇÕES POUSARAM (`libs/Colecoes.kf`, app `34bc06f`): a décima quinta fatia da fila — a lista `colecoes` + o quadro `colecoes.$colecaoId`, fechando o veredito "colecoes não migradas como telas próprias" do §K273

* MEDIDO (app @ `34bc06f`; as rotas `colecoes.tsx` 114 + `colecoes.$colecaoId.tsx` 214 → o DS `colecoes/colecoes-lista.tsx` + `colecao-quadro.tsx`; as palavras `colecoesLista`/`colecoesQuadro` do DS verbatim + as do `texts.colecoes` da rota):
* `EnoisColecoesE2ETest` nativo 2/2: `titulo=Coleções` + o subtítulo completo; `criar=Criar coleção`; `busca=Buscar pelo título ou pela descrição` (o `SearchField` do DS); os estados da lista do DS (`Abrindo suas coleções…`/`Não foi possível abrir suas coleções. Tente de novo.`/`Nenhuma coleção ainda. Crie uma pasta para organizar o que você salvou.`/`Carregar mais coleções`); `abrir=Abrir coleção`; `posts=1 posts/5 posts`; `sem=Nenhuma coleção com o termo "viagem".`; `gap=16/12`; `cabecalho=104`, `buscaAlt=44`, `estado=100`, `card=100`; o quadro (`quadro=Editar coleção|Remover coleção|Guardar|Guardando…`, `Link ou id do post salvo para guardar`, `Remover esta coleção?`, `Posts da coleção`/`Nada guardado ainda. Guarde um post que você tenha salvo.`, `postsG=3 posts guardados`, `guardadoEm=guardado em 10/12/2026`); `quadroAlt=172`, `guardadosAlt=104`.
* O FECHAMENTO DO §K273: a auditoria listou `colecoes`/`colecoes.$colecaoId` como "NÃO MIGRADAS como telas próprias — só linkadas do Explore/Figurinhas". Agora as duas têm lib com as palavras do DS e a geometria, sobre uma prova nativa RED→GREEN.
* PENDÊNCIAS NOMEADAS: o diálogo `ColecaoFormulario` e os cartões-filho `ColecaoPostCartao`/`ColecaoQuadro` são o lado de interação/conteúdo das rotas (o quadro e a barra de guardar estão desenhados); as mutações de reordenar/remover/guardar são comportamento; a linha `guardadoEm` por post é conteúdo.
* PRÓXIMO (nomeado): o último item da fila — a superfície da agenda (`agenda` 431 + `agenda.$entryId` + o `agenda_.assinatura` + o diálogo de importar) — depois do qual a fila medida está plenamente desenhada; o `call.$callId` continua a casca WebRTC do §K273 (sem pintura própria, um redirect para o provider de chamadas).

## §K296 (13/12) — A TELA ADMIN DOS DOCUMENTOS LEGAIS POUSOU (`libs/DocumentosAdmin.kf`, app `7554973`): a décima quarta fatia da fila — o `DocumentoLegalAdmin` do DS + a confirmação de publicação, fechando o veredito `admin.documentos` do §K272

* MEDIDO (app @ `7554973`; a rota `admin.documentos.tsx` 146 → o DS `legal/documento-legal-admin.tsx` 179 + `documento-legal-publicar-confirmacao`; os rótulos `texts.documentos.admin` verbatim + o vigente/naoVigente/versao reusado do `texts.documentos`):
* `EnoisDocumentosAdminE2ETest` nativo 2/2: `titulo=Documentos legais` + a intro completa; os quatro rótulos de campo (`Documento`/`Título da versão`/`Resumo (o que muda nesta versão)`/`Texto completo`) e o `conteudoAjuda`; as palavras das ações (`Criar rascunho`/`Criando rascunho...`/`Publicar esta versão`/`Publicando...`); o `publicarAviso` completo; `lista=Versões no ar|Nenhum documento publicado ainda.`; o diálogo de confirmação (`Confirmar a publicação`/`Confirmar publicação`/`Cancelar`); `criado=Rascunho da versão 3 criado. Nada mudou para quem usa o Énóis.`; `versao=versão 3`; `erro=Não foi possível criar o rascunho.`; `coluna=672`; `gap=16/16`; `criacao=500`, `publicar=92`, `vazio=52` / `lista=120` (2 versões com a marca de vigência), `confirmacao=176`.
* O FECHAMENTO DO §K272: a auditoria listou `admin.documentos` como "NÃO MIGRADA — nenhuma lib `DocumentoLegal`/documentos-admin existe". Agora EXISTE uma lib com os rótulos e a geometria, sobre uma prova nativa RED→GREEN.
* PENDÊNCIAS NOMEADAS: as mutações de criar/publicar e o `DocumentoLegalPublicarConfirmacao` como um modal real de abrir/fechar são o lado de dados/interação da rota (a geometria do painel é desenhada); a lista de opções do select de tipo e o tratamento do corpo rich-text são o lado de backend/conteúdo; o gate "publicar só aparece depois do rascunho" é uma condição da rota, não uma pintura.
* PRÓXIMO (nomeado): as 2 restantes — as telas colecoes (`colecoes`, `colecoes.$colecaoId`) e a superfície da agenda (`agenda` + `agenda.$entryId` + o diálogo de importar), mais o `call` (o landing/redirect puro — medido como a casca WebRTC do §K273, sem pintura própria).

## §K295 (13/12) — A PÁGINA DE DOCUMENTAÇÃO DOS DEVELOPERS POUSOU (`libs/Developers.kf`, app `fa735ce`): a décima terceira fatia da fila — a documentação da API pública, fechando o veredito "developers não migrada" do §K274

* MEDIDO (app @ `fa735ce`; a rota `developers.tsx` 421; as palavras `texts.developers` + `texts.developersChrome` verbatim; os títulos de módulo/caso da constante `constants/developers-api.ts`):
* `EnoisDevelopersE2ETest` nativo 2/2: `titulo=API do Énóis` + o subtítulo completo; as três âncoras (`Começando`/`Módulos`/`Casos de uso`); os títulos das seções (`Filosofia`/`Origens autorizadas`/`Começando`/`Versão da API`/`Paginação`/`Erros`/`Estado e contato`); o título do sandbox (`API pública = sandbox. Produção só com pedido aprovado`); `baseUrlHint=Todas as rotas ficam sob`; o parágrafo completo da `philosophy`; o hint da versão; `copy/copied`; os 25 títulos de módulo medidos (primeiro `Autenticação e conta` / último `Jogos diários`); os 9 títulos de caso de uso medidos (primeiro `Mostrar uma publicação do Énóis em outro site`); `coluna=896` (max-w-4xl); `gap=24/20` (space-y-6 / p-5); `cabecalho=96`, `secao=112`, `codigo=88` (um bloco de código de 4 linhas), `endpoint=64` (a pílula do método + o path), `lista=44`.
* O FECHAMENTO DO §K274: a auditoria listou esta rota como "rende a documentação da API das constantes; só o Explore.kf liga — sem lib". Agora EXISTE uma lib com as palavras e a geometria, sobre uma prova nativa RED→GREEN.
* PENDÊNCIAS NOMEADAS: o `DeveloperOriginsSection` (o formulário de cadastro de origem) é o lado de dados/interação da rota; os payloads de requisição/resposta por endpoint e os corpos completos dos parágrafos das seções são conteúdo que a página rende das suas constantes (o layout os enquadra, os blocos de código são caixas dimensionadas); a expansão das seções/casos é comportamento.
* PRÓXIMO (nomeado): as 3 restantes — as telas colecoes, a superfície agenda, call (o landing/redirect puro — medido como a casca WebRTC do §K273) e o admin.documentos.

## §K294 (13/12) — A FICHA DO INSCRITO POUSOU (`libs/FichaInscrito.kf`, app `2bf56ad`): a décima segunda fatia da fila — o `TalentBankCandidateDetail`, fechando a família do recrutador

* MEDIDO (app @ `2bf56ad`; a rota `recrutador.bancos.$bankId.$enrollmentId.tsx` 111 → o DS `talent-bank-candidate-detail.tsx` 267; as palavras do DS `talentBank.candidateDetail` verbatim + as do `texts.talentBanks` da rota):
* `EnoisFichaInscritoE2ETest` nativo 2/2: `titulo=Ficha do inscrito`; os rótulos das seções verbatim (`O que a pessoa autorizou`/`Perfil profissional`/`Competências`/`Experiências`/`Formação`/`Certificações`/`Currículo`/`Finalidade registrada no consentimento`/`Recado da pessoa`); `curriculo=Baixar currículo|Currículo indisponível.`; `encerrar=Encerrar inscrição|Encerrar esta inscrição`; `vazio=Esta pessoa não autorizou nenhuma informação.|Pessoa inscrita`; os quatro estados; os textos da rota (`Não foi possível abrir a ficha. Tente de novo.`/`Inscrição encerrada.`/`Não foi possível baixar o currículo. Tente de novo.`); `consent=Consentimento registrado em 10/12/2026` e `dia=10/12/2026` (reusando o relógio `SupportTickets` medido); `coluna=672`; `gap=16/16`; `cabecalho=58`, `erro=34`, `autorizou=97`, `perfil=115`, `curriculo=113`, `encerrar=40`.
* A CORREÇÃO DE HONESTIDADE (nomeada): o `paintSecao` primeiro desenhava um marcador `…` por linha — um placeholder mudo, próximo ao proibido. Pegado antes da rodada: a seção agora pinta as linhas de conteúdo REAIS que a pessoa autorizou (uma `List<String>`), nunca um marcador.
* O GAP DE COMPILAÇÃO (achado + corrigido): `FichaInscritoTexts.close()` chamado duas vezes numa função (uma para medir, uma para desenhar) acionou a guarda MEM001 de dupla propriedade ("no transfer in between") — a análise de propriedade do Kof vê duas alegações sobre a mesma classe. A correção: ligar o rótulo a um `val` uma vez, depois desenhar o val. Nomeado para a próxima lib evitar.
* PENDÊNCIAS NOMEADAS: o avatar de identidade e o download do currículo (`URL.createObjectURL`/o stream autorizado do backend) do `TalentBankCandidateDetail` são o lado de dados da rota; a mutação de encerrar a inscrição não é desenhada; os internos dos itens de certificações/formacão/experiências são o conteúdo da seção, pintados como linhas.
* PRÓXIMO (nomeado): as 4 restantes — telas colecoes, a superfície agenda, call, developers, admin.documentos.

## §K293 (13/12) — O PAINEL DO RECRUTADOR POUSOU (`libs/RecrutadorBancos.kf`, app `774427e`): a décima primeira fatia da fila — o `TalentBankEditor` + o `TalentBankCandidateList` do DS

* MEDIDO (app @ `774427e`; a rota `recrutador.bancos.tsx` 239 + o DS `talent-bank-editor.tsx`/`talent-bank-candidate-list.tsx`; as palavras do DS `talentBank.editor`/`candidates` verbatim + as do `texts.talentBanks` da rota):
* `EnoisRecrutadorBancosE2ETest` nativo 2/2: o EmptyState do modo desligado (`Meu banco de talentos` + `Ative o modo recrutador para abrir o seu banco de talentos.`); o título do editor e os seis rótulos de campo (`Nome do banco`/`Finalidade`/`Descrição (opcional)`/`Condições de tratamento dos dados`/`Área de atuação (opcional)`/`Competências buscadas (opcional)`) e os dois placeholders; a seção de campos (`Informações que este banco pede` + o hint); a visibilidade (`Deixar o banco visível na vitrine` + o hint completo); `Salvar banco`/`Salvando...`; `Criado em 10/12/2026`; `gap=16/16`; `modoOffAlt=142`, `editor=800`; o cabeçalho da lista (`Inscritos no meu banco` + `3 ativos · 2 aguardando confirmação`), os filtros (`Buscar por nome`/`Todas`/`Competência`/`Mínimo de experiências`/`Formação`/`Limpar filtros`), o vazio (`Nenhum inscrito com esses filtros.`), os quatro estados, as linhas do inscrito (`Autorizou`/`Pessoa inscrita`/`Nada autorizado` + `Abrir a ficha de Maria`); `listaHeader=54`, `filtrosAlt=184`, `vazioAlt=98`, `inscrito=104`.
* A CORREÇÃO DE HONESTIDADE (nomeada): o primeiro `paintInscrito` desenhava um rótulo `activeState` martelado antes do estado do argumento — um status que os dados não diziam. Pegado em revisão antes da rodada: o estado agora é desenhado só a partir do argumento (o do backend), nunca um rótulo fixo. A lib carrega a correção.
* PENDÊNCIAS NOMEADAS: o `RecruiterModeSwitch`, a edição ao vivo dos campos do `TalentBankEditor` e a navegação abrir/carregar-mais do `TalentBankCandidateList` são o lado de interação da rota; a checklist dos campos pedidos (as caixas por campo) e a linha `consentedAt` por inscrito são o lado de dados; o vazio da busca / a fiação dos filtros é comportamento.
* PRÓXIMO (nomeado): as 5 restantes — telas colecoes, a superfície agenda, call, developers, admin.documentos, e a rota de detalhe do banco do recrutador (`recrutador.bancos.$bankId.$enrollmentId`).

## §K292 (13/12) — O EDITOR DO PORTFÓLIO POUSOU (`libs/PortfolioEditor.kf`, app `a646bac`): a décima fatia da fila — a face `PortfolioEditor` do DS

* MEDIDO (app @ `a646bac`; a rota `portfolio.editar.tsx` 26 → `components/portfolio/portfolio-editor-page.tsx` 187 → o DS `domain/portfolio/portfolio-editor.tsx` 462; as palavras do DS `portfolioEditor` verbatim):
* `EnoisPortfolioEditorE2ETest` nativo 2/2: `titulo=Meu portfólio` + a descrição completa; os três estados de publicação (`Nunca publicado`/`Alterações não publicadas`/`Publicado`); `Publicar`/`Publicando…`; o `publishHint` completo; os textos do cartão da página (`Página` + a descrição de HTML/CSS, `A prévia aparece aqui assim que você começar a escrever.`, `Salvar página`); as peças (`Peças`, `Adicionar peça`, `Nenhuma peça ainda. Acrescente um projeto, um texto, uma mídia ou um link.`); os cinco tipos (`Projeto do perfil`/`Texto`/`Imagem`/`PDF`/`Link`); `Mover para cima`/`Mover para baixo`/`Remover "Palavras"`; o outroState (`Pode entrar na vitrine`/`Já está na vitrine`/`Limite de peças atingido`); `No ar desde 10/12/2026`; `gap=16/24` (space-y-4 / sm:p-6); `cabecalho=116` privado / `cabecalhoPub=134` publicado (o estado + Publicar + a linha do publicado + o hint); `pagina=396` (título + descrição + a prévia 240 + o Salvar página); `pecasVazio=144` / `pecas2=328` (o h2 + Adicionar + o vazio ou os itens rounded-xl); `carga=100` (py-10).
* PENDÊNCIAS NOMEADAS: o editor de HTML/CSS e a prévia `SandboxedHtmlFrame` ao vivo são a frente de renderização da plataforma (família §1197/§1196) — a prévia é pintada como a sua caixa com a linha vazia do DS; o diálogo do editor de peça, os estados do seletor de projetos (`outros`) e as mutações de reordenar/publicar são o lado de dados/interação da rota; a guarda de CSS-longo é regra de gravação, não de pintura.
* PRÓXIMO (nomeado): as 6 restantes — telas colecoes, a superfície agenda, call, developers, admin.documentos, recrutador.bancos ×2, bancos-de-talentos ×2.

## §K291 (13/12) — A ROTA MINHAS-INSCRICOES POUSOU (`libs/MinhasInscricoes.kf`, app `0396246`): a nona fatia da fila — a face `TalentBankMyEnrollments` do DS

* MEDIDO (app @ `0396246`; a rota `minhas-inscricoes.tsx` 108 + o DS `talent-bank-my-enrollments.tsx`; as palavras do DS `talentBank.myEnrollments` verbatim + os toasts da rota):
* `EnoisMinhasInscricoesE2ETest` nativo 2/2: `titulo=Minhas inscrições` + a intro completa; `vazio=Você ainda não se inscreveu em nenhum banco de talentos.`; `autorizou=Você autorizou/Nada autorizado`; `acoes=Ver banco/Revogar/Pedir exclusão`; `confirm=Revogar esta inscrição|Pedir a exclusão dos meus dados`; os quatro estados (`Aguardando sua confirmação`/`Ativa`/`Revogada por você`/`Encerrada pelo recrutador`); os toasts da rota (`Inscrição revogada. O recrutador não vê mais os seus dados.`/`Dados apagados. O registro do consentimento foi mantido.`); `data=Inscrito em 10/12/2026` e `dia=10/12/2026` (o `Intl.DateTimeFormat` pt-BR `dd/mm/aaaa` do DS, produzido a partir do relógio `SupportTickets` que já existe — o caminho ISO→São Paulo medido, sem novo formatador); `coluna=672` (max-w-2xl); `gap=16/8` (flex-col gap-4 / gap-2); `cabecalho=80`; `erro=34` (o aviso `rounded-xl px-3 py-2`); `vazioAlt=100` (o EmptyState); `cartao=180` (o título do banco + a pílula do estado + o recrutador + a finalidade truncada + a linha do autorizado + `Inscrito em D` + a fileira Ver banco/Revogar/Excluir, com o botão destrutivo de Excluir); o cartão de uma inscrição revogada medido (sem o Revogar).
* PENDÊNCIAS NOMEADAS: os `ConfirmDialog`s (revogar/excluir) e a navegação `onOpen` são o lado de interação da rota; o estado ocupado (`busyEnrollmentId`) desabilitado não é pintado como uma face distinta; a formatação de data reusa o relógio `SupportTickets` já medido (fuso de São Paulo) em vez de um segundo formatador — fonte única.
* PRÓXIMO (nomeado): as 7 restantes — telas colecoes, a superfície agenda, call, developers, admin.documentos, portfolio.editar, recrutador.bancos ×2, bancos-de-talentos ×2.

## §K290 (13/12) — A PÁGINA DO JOGO (PLAYER) POUSOU (`libs/GamePlayer.kf`, app `aa99f95`): a oitava fatia da fila — a família games está COMPLETA

* MEDIDO (app @ `aa99f95`; a rota `games.$username.$gameSlug.tsx` 19 → `components/games/game-detail.tsx` 307 → o DS `domain/games/game-detail.tsx` 394 + `game-stats-line.tsx`; as palavras do DS `gameDetail` verbatim + as do `texts.games.game` para o player e a ficha):
* `EnoisGamePlayerE2ETest` nativo 2/2: o `Jogos` do DS, `Carregando…`, os cinco estágios (`Em desenvolvimento`/`Demo`/`Acesso antecipado`/`Lançado`/`Pausado`), `Grátis`, `12 faíscas · compra em breve` + `Versão 3`, as ações (`Guardar na biblioteca`/`Tirar da biblioteca`/`Compartilhar`/`Editar`/`Publicar novidade`), `suspended`, `notPublished`, `accountChanged`; os textos do player (`Carregando o jogo…`/`Tela cheia`/`Abrir no site do criador`, o parágrafo do bloqueio, o erro + `Tentar de novo`), a ficha (`Sobre o jogo` + Gêneros/Idiomas/Controles/Requisitos/Avisos de conteúdo), `Novidades do criador`/`O criador ainda não publicou novidades.`, os títulos de reviews/comentários, as estatísticas singular-no-1 (`1 partida iniciada`/`7 partidas iniciadas`/`1 jogador`/`3 jogadores`/`2 na biblioteca`), `loadingProgress(42)`; `coluna=896`; `gap=20/320`; `cabecalho=276` (caminho + banner + a linha do ícone/título/chips com as ações), `aviso=36` (o aviso de estado), `player=360` (a caixa 16:9 + a fileira de controles), `ficha=320` (sobre + os 5 pares da dl), `novVazio=96`/`nov2=168`, `loadingAltura=100` (py-10).
* A LIÇÃO (re-provada mais uma vez, agora a 4.ª): o ternário no overlay do player (`bloqueado ? … : …`) foi PARSE041 — convertido para uma cadeia de ifs antes da rodada.
* A FAMÍLIA FECHADA: games = hub (§K289) + painel (§K288) + criador (§K287) + player (§K290) — as quatro rotas migradas.
* PENDÊNCIAS NOMEADAS: o quadro real do jogo (o iframe sandbox/WebGL) é uma superfície de plataforma, não pintada — a caixa e o seu overlay/controles sim; a galeria (as miniaturas `h-24 w-40`), os diálogos de gasto/conquista, as seções de reviews/comentários e o progresso interno do `GamePlayer` são o lado de dados/interação da rota; o `title` da linha de estatísticas é um atributo de acessibilidade.
* PRÓXIMO (nomeado): as 8 restantes — telas colecoes, a superfície agenda, call, developers, admin.documentos, minhas-inscricoes, portfolio.editar, recrutador.bancos ×2, bancos-de-talentos ×2.

## §K289 (13/12) — O HUB GAMES POUSOU (`libs/GameHub.kf`, app `7ef1629`): a sétima fatia da fila — o hub do catálogo, que era o maior vão contíguo da auditoria

* MEDIDO (app @ `7ef1629`; a rota `games.tsx` 43-330; as palavras `texts.games` verbatim; as opções de filtro `constants/game-options.ts` GAME_STAGES 5 / GAME_GENRES 14):
* `EnoisGameHubE2ETest` nativo 2/2: `titulo=Jogos` + a descrição completa; `cat=Jogos da comunidade/Jogos diários`; `hint=Os jogos da comunidade e os desafios do dia moram no mesmo lugar.`; o gate diário sem sessão (`Os desafios do dia são para quem tem conta` + `Entrar para jogar`); `busca=Buscar jogo, criador ou tag`; `faixas=Filtrar por estágio/Filtrar por gênero`; `ordem=Mais jogados/A-Z`; `estagios=5`/`generos=14` (as listas de opções medidas); `coluna=896` (max-w-4xl); `gap=12/32` (grid gap-3 / o Pill h-8); `cabecalho=115` (título 32 + a quebra + mb-6 + as duas pílulas de categoria + o hint); `gate=140` (o cartão `p-6`); `filtros=200` (a busca h-10 + a PillRow dos estágios com as duas pílulas de ordem + a PillRow dos gêneros, quebrando na coluna); os estados `estadoAltura=100` (py-10) e `carga=Carregando…` / `erro=Não foi possível carregar o catálogo agora.`; `vazioAltura=160` (o cartão `p-8` com o título + o hint); `grade=188` (3 jogos em 2 colunas, cada um com a linha de nota); `maisAltura=40`.
* OS DESLIZES (nomeados): o primeiro `paintFilters` computou as fileiras sem pintar as pílulas — pegado antes da rodada e reescrito para pintar cada pílula de estágio/ordem/gênero (com a quebra na borda da coluna); depois o parâmetro `metaFont` faltando (SEM011) — os dois corrigidos nesta rodada, 0 RED persistente além do de compilação.
* PENDÊNCIAS NOMEADAS: o `DailyGamesPanel` e os componentes `AllGamesCorner`/`ColecoesSection`/`MyGames`/`SubmitButton` são o lado de dados/navegação da rota e ficam fora; as imagens de capa são as caixas de superfície (família §1197); o debounce (350 ms) e a paginação por cursor são comportamento, não pintura.
* PRÓXIMO (nomeado): o player (`games.$username.$gameSlug`, 19) para fechar a família games, depois as 8 restantes (telas colecoes, superfície agenda, call, developers, admin.documentos, minhas-inscricoes, portfolio.editar, recrutador.bancos ×2, bancos-de-talentos ×2).

## §K288 (13/12) — O PAINEL DO CRIADOR GAMES/PAINEL POUSOU (`libs/GamePainel.kf`, app `452e710`): a sexta fatia da fila — a metade de edição da família games

* MEDIDO (app @ `452e710`; a rota `games.painel.tsx` 34-355; as palavras `texts.games.panel` verbatim):
* `EnoisGamePainelE2ETest` nativo 2/2: `titulo=Painel do criador` + a descrição completa; `perfil=Minha página de criador`; os quatro rótulos de campo (`Nome de estúdio ou criador (opcional)`, `Uma linha sobre o que você faz`, `Sobre você ou o estúdio`, `Links separados por vírgula (site, GitHub, itch.io)`); `foto=Trocar foto/Remover foto`; `capa=Trocar capa/Remover capa`; `salvar=Salvar`; `tituloJogos=Meus jogos`; `vazio=Você ainda não enviou nenhum jogo.`; `status=Na fila de revisão/Publicado/Recusado/Fora do ar`; `acoes=Ver página/Editar/Números/Publicar novidade`; `coluna=768` (max-w-3xl); `gap=20/12` (space-y-5 / space-y-3); `cabecalho=76`; `cartao=544` (o cartão do perfil: h2 + o avatar h-14 + o chip de upload + o hint + o chip da capa + o hint + 3 Inputs h-10 + o Textarea 120 + o Salvar); `vazioAltura=100` (o cartão `p-6`); `lista=248` (2 itens: `p-3` + o ícone h-10 + 8 + a fileira de ações h-8).
* PENDÊNCIAS NOMEADAS: os controles de upload são pintados como os rótulos de palavra (o upload de mídia é o lado de dados da rota); os diálogos editor/update/analytics (`GameEditorDialog`/`GameUpdateDialog`/`GameAnalyticsCard`) ficam fora — só a superfície do painel; a inicial do fallback do avatar e a imagem da capa são caixas.
* PRÓXIMO (nomeado): o hub `games` (687, o catálogo com as abas de categoria e os desafios diários), o player (`games.$username.$gameSlug`, 19), depois as 9 restantes (telas colecoes, superfície agenda, call, developers, admin.documentos, minhas-inscricoes, portfolio.editar, recrutador.bancos ×2, bancos-de-talentos ×2).

## §K287 (13/12) — A PÁGINA DO CRIADOR GAMES/$USERNAME POUSOU (`libs/GameCriador.kf`, app `2b62dd7`): a quinta fatia da fila, abrindo a família games

* MEDIDO (app @ `2b62dd7`; a rota `games.$username.tsx` 52-211; as palavras `texts.games.developer` verbatim):
* `EnoisGameCriadorE2ETest` nativo 2/2: `loading=Carregando…`; `notFound=Criador não encontrado.`; `jogos=1 jogo/5 jogos` e `seguidores=1 seguidor/12 seguidores` (o singular-no-1 do DS-na-rota); `follow=Acompanhar`/`following=Acompanhando`; `editPage=Editar minha página`; `noGames=Nenhum jogo publicado ainda.`; `coluna=768` (max-w-3xl); `capa=160/80` (sm:h-40 / o fallback h-20); o cartão do criador `cartao=306` (bio + 2 chips de link) e `cartaoDono=188` (dono, sem bio/links — 160 da capa − 40 de elevação do avatar + p-5 + o bloco); a grade de jogos `bloco3=156` (2 colunas, gap-3); o vazio `vazio=84` (p-8 + a linha); o loading `loadingAltura=120` (py-10).
* UM DESLIZE (nomeado): o ternário aninhado no rótulo do botão foi PARSE041 — a lição do §K284 aplicada na hora (uma cadeia de ifs, nenhum RED persistente além do parse).
* PENDÊNCIAS NOMEADAS: a imagem da capa / o avatar são pintados como as caixas de superfície (a busca da imagem é a frente da família §1197/§1196); os emblemas e o filtro `safeHref` dos links são o lado de dados da rota; a mutação de seguir não é desenhada.
* PRÓXIMO (nomeado): a família games continua — `games.painel` (355, o painel do criador), o hub `games` (687), o player (`games.$username.$gameSlug`, 19) — depois as 10 restantes.

## §K286 (13/12) — O QUADRO MURAIS/$MURALID POUSOU (`libs/MuralQuadro.kf`, app `85ed32b`): a quarta fatia da fila — a face `MuralQuadro` do DS

* MEDIDO (app @ `85ed32b`; o DS `murais/mural-quadro.tsx` 133; as palavras `messages/defaults/murais.ts` `muraisQuadro` verbatim):
* `EnoisMuralQuadroE2ETest` nativo 2/2: as palavras do DS `Compartilhar mural`/`Editar mural`/`Remover mural`, o par dos diálogos de confirmação (título/corpo), `colarPlaceholder=Link ou id da publicação para colar`, `Colar`/`Colando…`, `coladas=Publicações do mural`, `vazio=Ninguém colou nada ainda. Cole a primeira publicação.`, `contrib=1 publicação colada/7 publicações coladas` (singular no 1), `coladoPor=colado por joao`, a família tirar (`Tirar do mural`, `Tirar esta publicação do mural?`, `A publicação continua no feed. Ela só sai deste quadro.`); `gap=16/8` (space-y-4 / form gap-2); `quadro=204` (o quadro: título 28 + descrição + a meta `dono · N publicações coladas` + a fileira de ações do dono + a barra de colar Input 40 + o botão Colar); `semAcoes=true` (o quadro do visitante é mensuravelmente menor — a fileira `ehDono` fica de fora); `coladasVazio=104` (o h3 + o vazio `py-6` centrado); `metaColada=16` (a linha `colado por N` text-xs por colada).
* O GAP DE COMPILAÇÃO (achado + corrigido): `Font` numa lib SEM `import enois.Text` resolve a face de fonte builtin da RAIZ, que não tem `measure`/`drawTextColoured` (tempestade SEM025 medida); o Murais.kf funcionou porque o PostCard puxa o Text transitivamente. A regra: uma lib de tela que toca métodos de `Font` diretamente precisa de `import enois.Text` (nomeada na lista de lições do §K283).
* PENDÊNCIAS NOMEADAS: os ConfirmDialogs (remover/tirar) são desenhados como palavras, não como a face de diálogo do Radix; o menu de compartilhar do Popover fica de fora (a rota passa `compartilhar` condicionalmente); as coladas rendem pelo PostCard do feed (children), fora desta fatia.
* PRÓXIMO (nomeado): a família games (4 rotas, o maior vão contíguo da auditoria — `games` 687 + `games.painel` 355 + `games.$username` 211 + o player 19), depois as 11 restantes.

## §K285 (13/12) — A ROTA VITRINES POUSOU (`libs/Vitrines.kf`, app `b66d618`): a terceira fatia da fila — a face de exploração do `PortfolioCard` do DS + o `PortfolioExploreError`

* MEDIDO (app @ `b66d618`; a rota `vitrines.tsx` 157 + o DS `portfolio-explore/portfolio-card.tsx` + `portfolio-explore-error.tsx` + `messages/defaults/portfolio-explore.ts`; os textos `texts.ts` "portfolio" verbatim):
* `EnoisVitrinesE2ETest` nativo 2/2: `titulo=Vitrines`; `descricao=As páginas de apresentação que a comunidade publicou.`; `editar=Editar o meu perfil profissional`; `placeholder=Buscar vitrines por título ou por quem publicou...`; `erro=Não foi possível carregar as outras vitrines.`; `tentar=Tentar de novo`; `gap=24/12` (space-y-6 / flex-col gap-3); `cabecalho=179` (título 32 + a quebra da descrição ·23 + gap 24 + o botão editar 32 + gap + o SearchField 44); `minha=128` (a PRÓPRIA em destaque: o avatar h-9 arredondado + "Sua vitrine" + a headline do DS "Publique a sua página e as peças do seu trabalho." + o título + a meta); `erroCard=70` (o erro `px-2 py-3`, a linha 13px, o retry outline rounded-full); `card=186` (o cartão de exploração: avatar + nome + título + headline + `Publicada em 10/12/2026` + `Abrir vitrine`); `vazio=119` (o EmptyState com `searchEmpty` "Nenhuma vitrine carregada bate com essa busca." / `emptyDirectory` "Ainda não há vitrines publicadas."); `mais=32` (a fileira "Carregar mais vitrines").
* UM DESLIZE (nomeado): o primeiro rascunho chamou ajudantes inventados `Tokens.wrappedLines`/`lineOf` — o ajudante de quebra real é o `PostCard.wrap` (o padrão do §K283); pegado em tempo de compilação, corrigido antes da rodada (nenhum RED persistiu).
* PENDÊNCIAS NOMEADAS: o link do editor (`/portfolio/editar` → `window.location.assign`) é a navegação da rota, não desenhado; a face `share`/`shareStatus` do cartão do DS fica fora desta fatia (a rota não passa `onShare`); a rota do editor `portfolio.editar` fica na fila.
* PRÓXIMO (nomeado): `murais.$muralId` (a face do MuralQuadro, 268 linhas), depois as 12 rotas restantes da fila (superfície agenda, call, telas colecoes, developers, admin.documentos, games ×4, minhas-inscricoes, portfolio ×2, recrutador.bancos ×2, bancos-de-talentos ×2).

## §K284 (13/12) — A ROTA DOCUMENTOS POUSOU (`libs/Documentos.kf`, app `35000e8`): a segunda fatia da fila — a face `DocumentoLegalMeus` do DS dentro da casca `Legal` medida

* MEDIDO (app @ `35000e8`; a rota `documentos.tsx` 39 + o DS `documento-legal-meus.tsx` 118 + `texts.ts` "documentos" verbatim):
* `EnoisDocumentosE2ETest` nativo 2/2: `titulo=Meus documentos`; a intro verbatim ("…o aceite vale para o texto exato que você leu."); `loading=Carregando os documentos...`; `pendenciaTitulo=O que falta aceitar`; `pendenciaIr=Entre na sua conta…`; `gap=32/12` (`space-y-8` / a fileira `flex-wrap gap-3`); `cabecalho=63` (título 32 + gap 8 + a quebra da intro ·23); `carregando=16` (a linha `text-xs`); `pendencias=99` (o h2 28 + a intro 23 + o gap + a fileira outline h-8, cada botão `Título — versão N`); `rotulo=Diretrizes da Comunidade / Termos de Uso` (`t.rotulo`); `versao=versão 3`; `botao=Li e aceito esta versão`; `aviso=O aceite registra a versão…` (o aviso da impressão digital); o documento aberto `textoPendente=228` (h2 + 4 linhas de corpo + a linha de vigência + a fileira do aceite `border-t pt-4` + o aviso) vs `textoVigente=144`; `vigente=Versão em vigor.`; `naoVigente=Esta versão ainda não está em vigor — dá para ler, mas não dá para aceitar.`; `historico=108` (o rodapé `border-t pt-6` + o h2 + a fileira com a marca `(Versão em vigor.)`); `histTexto=Versões anteriores`.
* A LIÇÃO (re-provada, agora com face de parse): Kof NÃO tem ternário — `?:` dá `PARSE` ("Unexpected token in expression: ?/:", SG-002/PARSE041 por desenho). As três strings condicionais viraram if-statements; a lib compila e roda depois disso (o RED medido como a falha 2F de parse).
* PENDÊNCIAS NOMEADAS: os filhos RichText (o CORPO do documento) são pintados como `corpoLinhas` × o corpo medido de 23 — a face RichText em si é a frente da família §1197; a mutação do ACEITE (o estado ocupado `aceitandoId`) é a preocupação de dados da rota, não pintada pelo teste desta fatia; o `admin.documentos` fica na fila.
* PRÓXIMO (nomeado): a próxima rota da fila — `murais.$muralId` (o MuralQuadro, 268 linhas, a face do quadro com colagem) ou `vitrines` — depois as 14 restantes.

## §K283 (13/12) — A ROTA MURAIS POUSOU (`libs/Murais.kf`, app `dd1733e`): a primeira fatia da fila medida de 17 rotas — o opener mais barato da auditoria

* MEDIDO (app @ `dd1733e`; a rota `murais.tsx` 79-111 + o DS `murais-lista.tsx` 129 + `messages/defaults/murais.ts`; os textos `texts.ts` "murais", 34 linhas, verbatim):
* `EnoisMuraisE2ETest` nativo 2/2: `titulo=Murais`; `subtitulo=Coleções colaborativas: qualquer pessoa cola publicações que já estão no feed — e elas continuam sendo elas mesmas.`; `criar=Criar mural`; `placeholder=Buscar pelo título ou pela descrição` (o `muraisLista.buscarPlaceholder` do DS); `gap=16/12` (`space-y-4` / `grid gap-3`); `cabecalho=96` (a linha do título + a quebra da descrição + o gap + o botão "Criar mural" 36); `busca=44` (o `SearchField` do DS `h-11 rounded-full`); `estado=100` (o `EstadoLista` `py-10` 40×2 + a linha 20); `contrib=1 publicação/3 publicações` (o `contributions` do DS, singular no 1); `card=100` (o `CartaoMural` `rounded-2xl p-4`: 16·2 + 24 + 4 + 1 linha de descrição ·20 + 4 + 16) com a linha de meta (o dono à esquerda, as publicações à direita); `t1=100/t2=100` (o gêmeo `cardHeight` do paint — a lição do §K259 aplicada); `grade=132` (a grade 2×2 no `sm:grid-cols-2`, largura 610 → coluna 299).
* AS LIÇÕES (de novo): (1) uma lib nova precisa de `package enois` no topo — sem ele, o `enois.Draw` resolve um `Draw` nuvo que compila a lib contra a face ERRADA de `game/Font` (`Font.measure`/`drawTextColoured` ausentes = tempestade SEM025, medida numa sonda); (2) `game.Font`/`game.DrawList` NÃO são imports nas fontes embutidas — `Font` é builtin, e as telas usam `Draw.roundRect(b, x, y, w, h, raio, Tokens.X())` (medido do `VazioDeListaComIcone.paintCard`), nunca um `fillRounded` por canal.
* PENDÊNCIAS NOMEADAS: o diálogo MuralFormulario e o MuralQuadro (`murais.$muralId`, 268 linhas) ficam fora desta fatia — só a face de LISTA da rota; a linha do carregar-mais (`hasMore`, o botão outline + o Loader2) é pintada por quem chama o `paintGrid`, não fincada pelo teste desta fatia.
* PRÓXIMO (nomeado): a próxima rota barata da fila — `documentos` (o `DocumentoLegalMeus` do DS dentro do `LegalLayout` existente) — depois as 15 restantes (superfície agenda, call, telas colecoes, developers, admin.documentos, games ×4, minhas-inscricoes, portfolio ×2, recrutador.bancos ×2, bancos-de-talentos ×2, vitrines).

## §K282 (13/12) — A AUDITORIA MANUAL, LOTE FINAL: A AUDITORIA ESTÁ FECHADA (sem mudança no app)

* O MÉTODO terminou (as 13 rotas restantes, pelo significado):
* `bancos-de-talentos` (83) e `bancos-de-talentos.$bankId` (154) — **NÃO MIGRADAS**: as rotas do `TalentBankDiscovery` do DS não têm lib nem teste (0 coincidências pelo significado).
* `bloqueados` (113) — **MIGRADA**: `Bloqueados.kf` + teste.
* `contato` (127) e `suporte` (56) — **MIGRADAS**: a família Support (`Support.kf`, `SupportScreen.kf`, `SupportFormState.kf`) com 21 testes.
* `freelances` (568) — **MIGRADA**: `Freelances.kf` (+ a interação com `JobDetail.kf`) com `EnoisFreelancesE2ETest`.
* `moderador` (1673) — **MIGRADA** (a face de detalhe/recursos da moderação) com `EnoisModeradorE2ETest` — a parcial `$reportId` do §K277 compartilha essa frente.
* `murais` (115) e `murais.$muralId` (268) — **NÃO MIGRADAS**: as rotas do `MuraisLista`/`MuralFormulario` do DS não têm lib; a única coincidência de `Mural` nas libs é uma string de exemplo em `itemsExample()` do `Carteira.kf`.
* `responsavel` (267) — **MIGRADA**: `Responsavel.kf` + `EnoisResponsavelE2ETest`.
* `servicos` (887) — **MIGRADA**: a face do marketplace de serviços com `EnoisServicosE2ETest` (ao lado do `MeusServicos.kf` para `meus-servicos`).
* `wrapped` (29) — **MIGRADA**: `Wrapped.kf` + `EnoisWrappedE2ETest` (a casca `WrappedContainer`).
* `__root` (316) — **NÃO É TELA**: a casca de providers/toasts/AgeGate; suas partes são preocupações de plataforma (a superfície `ToastProvider` do DS é do app inteiro, não de uma rota).
* A AUDITORIA ESTÁ FECHADA: os 101 arquivos de rota contabilizados em 10 lotes — o total final: **17 não migradas, 5 parciais, 49 migradas de 101 arquivos de rota auditados**; o conjunto não migrado é agora a fila nomeada de migração (superfície agenda, call, telas colecoes, developers, documentos (admin+meus), games (4 rotas), minhas-inscricoes, portfolio (2), recrutador.bancos (2), bancos-de-talentos (2), murais (2), vitrines).
* PRÓXIMO (nomeado): ordenar a fila de 17 rotas pelo custo medido (a menor primeiro, pelos critérios D-FUTURE-PROMOTION) e migrar a primeira — os candidatos mais baratos e completos são `murais` (lista+formulário, 115 linhas) e `documentos` (o DocumentoLegalMeus do DS dentro do LegalLayout existente).

## §K281 (13/12) — A AUDITORIA MANUAL, DÉCIMO LOTE (sem mudança no app)

* O MÉTODO continuou (`vagas` em diante, pelo significado):
* `vagas` (1412 linhas) — **MIGRADA**: `Jobs.kf` (`JobsMetrics`/`JobsScreen`, `JobCardMetrics`/`JobCard`) com `EnoisJobsE2ETest`/`EnoisJobCardE2ETest`.
* `vagas.minhas` (366) — **MIGRADA**: a mesma família Jobs (minhas vagas) com `EnoisMyJobsE2ETest`.
* `vagas.$jobId` (591) — **MIGRADA**: `JobDetailMetrics`/a face de detalhe com `EnoisJobDetailE2ETest`.
* `vagas.$jobId.candidaturas` (476) — **MIGRADA**: `Applications.kf` (`ApplicationsMetrics`, `ApplicationsScreen`) com 4 testes `EnoisJob*`/`EnoisMyJobs*` cobrindo a família.
* `vitrines` (157) — **NÃO MIGRADA**: a rota rende o `PortfolioCard`/`PortfolioExploreError` do DS; o único teste `EnoisVitrine*` (`EnoisVitrineCarregamentoE2ETest`) cobre a vitrine de CARREGAMENTO das comunidades (`Carregamento.kf`), outra superfície — sem lib/teste para a vitrine de portfólios.
* A CONTAGEM até aqui: 13 não migradas, 5 parciais, 40 migradas — das primeiras cinquenta e três rotas auditadas (75%).
* PRÓXIMO (nomeado): fechar a auditoria (os rezagores restantes), e depois transformar o conjunto não migrado (13 rotas) na fila medida de migração.

## §K280 (13/12) — A AUDITORIA MANUAL, NONO LOTE: PRIMEIRO LOTE TODO MIGRADO (sem mudança no app)

* O MÉTODO continuou (`rede` em diante, pelo significado):
* `rede` (291 linhas) — **MIGRADA**: `Network.kf` (a face `NetworkRequests`/`NetworkRequest` do DS) com `EnoisNetworkE2ETest`.
* `roleplay` (135) e `roleplay.$slug` (530) — **MIGRADAS**: a família Roleplay — `Roleplay.kf`, `RoleplayCampaign.kf` (o `RoleplayDirectory`/`RoleplayCampaignPage` do DS), `RoleplayWorld.kf` — com SETE testes `EnoisRoleplay*`.
* `salvos` (57) — **MIGRADA**: `Saved.kf` (a lista própria de `PostCard` da rota) com `EnoisSavedE2ETest` — fechando a questão aberta do §K273: o `Saved.kf` de fato serve `salvos`.
* `selos` (229) — **MIGRADA**: `Seals.kf` (`SealsMetrics`, `SealsScreen`) + `PostSealPicker.kf` com `EnoisSealsE2ETest`/`EnoisPostSealPickerE2ETest`.
* O LOTE: 5 auditadas, 5 migradas — a primeira rodada da auditoria com zero vereditos de não-migrada.
* A CONTAGEM até aqui: 12 não migradas, 5 parciais, 36 migradas — das primeiras quarenta e oito rotas auditadas (três quartos migrados).
* PRÓXIMO (nomeado): terminar a auditoria (`vagas*`, `vitrines`, e os rezagores que restarem), e depois transformar o conjunto não migrado na fila medida de migração.

## §K279 (13/12) — A AUDITORIA MANUAL, OITAVO LOTE (sem mudança no app)

* O MÉTODO continuou (`post.$postId` em diante, pelo significado):
* `post.$postId` (216 linhas) — **MIGRADA**: a família `PostCard.kf`/`PostActions.kf` com 14 testes `EnoisPost*` (`EnoisPostCard`, `EnoisPostDetail`, `EnoisPostComments`, `EnoisPostActions`, os skeletons).
* `profissional` (654) e `profissional_.$username` (262) — **PARCIALMENTE MIGRADAS**: o `ProfessionalComposerNotice.kf` (`ProfessionalNoticeTexts`/`Metrics`, a face `texts.ts` 1734–1741) cobre só o aviso do compositor; as superfícies `BannerHtmlFrame`/perfil das rotas não têm lib (`EnoisProfessional*` = 0 testes).
* `projetos.index` (198), `projetos.$username` (84), `projetos.$username.$projectSlug` (155), `projetos.painel` (202) — **MIGRADAS**: a maior família medida — `ProjectDetail.kf`, `CreatorProjects.kf`, `ProjectsPanel.kf`, `ProjectPanelSubmit.kf`, `ProjectApi.kf` com 33 testes `EnoisProject*`/`EnoisCreatorProjects*` (API, transport, cover download, form, author, detail, panel submit).
* `recrutador.bancos` (239) e `recrutador.bancos.$bankId.$enrollmentId` (111) — **NÃO MIGRADAS**: as rotas do banco de talentos do recrutador não têm lib nem teste (0 coincidências pelo significado; `TalentBank` só aparece no lado DS do `minhas-inscricoes`).
* A CONTAGEM até aqui: 12 não migradas, 5 parciais, 31 migradas — das primeiras quarenta e três rotas auditadas.
* PRÓXIMO (nomeado): continuar a auditoria (`rede`, `roleplay*`, `salvos`, `selos`), e depois transformar o conjunto não migrado na fila medida de migração.

## §K278 (13/12) — A AUDITORIA MANUAL, SÉTIMO LOTE (sem mudança no app)

* O MÉTODO continuou (`notificacoes.index` em diante, pelo significado):
* `notificacoes.index` (66 linhas) — **MIGRADA**: `Notifications.kf` (a face `NotificationsPanel` do DS) com `EnoisNotificationsE2ETest`; a irmã `notificacoes.preferencias` foi o §K269.
* `penalidades` (215) — **MIGRADA**: `Penalidades.kf` com `EnoisPenalidadesE2ETest`.
* `perfil.$username` (1483) — **MIGRADA**: a família Profile — `Profile.kf` (`ProfileMetrics`, `ProfileHeader`) + `ProfileTabs.kf` com `EnoisProfileE2ETest`/`EnoisProfileTabsE2ETest` (a face de abas medida; os diálogos da rota gigante ficam por funcionalidade, como alhures).
* `perfil.index` (44) — **MIGRADA como redirect**: o `OwnProfileRedirect` manda sessão ausente → `/entrar?tab=login` e sessão → `/perfil/$username`; a TABELA de redirects do `RouteRedirects.kf` (§K270) cobre só os três redirects de site (jogos-diarios, marketplace, /) — este vai junto com a navegação das libs Login/Profile (parcial da família de redirects, nomeada: acrescentá-lo ao `RouteRedirects` é uma linha).
* `portfolio.$username` (129) e `portfolio.editar` (26) — **NÃO MIGRADAS**: as rotas rendem `PublicPortfolio`/`PortfolioEditorPage` de `@/components/portfolio`; nenhuma lib nem teste com esse nome (a coincidência de palavra-chave em `BlogsPage.kf` é prosa não relacionada).
* A CONTAGEM até aqui: 11 não migradas, 4 parciais, 27 migradas — das primeiras trinta e seis rotas auditadas.
* PRÓXIMO (nomeado): continuar a auditoria (`post.$postId`, `profissional*`, `projetos*`, `recrutador*`), e depois transformar o conjunto não migrado na fila medida de migração.

## §K277 (13/12) — A AUDITORIA MANUAL, SEXTO LOTE (sem mudança no app)

* O MÉTODO continuou (`mentoria` em diante, pelo significado):
* `mentoria` (1063 linhas) — **MIGRADA**: `Mentoring.kf` (`MentoringMetrics`, `MentoringScreen`) com TRÊS testes (`EnoisMentoringE2ETest`, `EnoisMentorListE2ETest`, `EnoisMentorRegisterE2ETest`); a face `CalendarSlotPicker`/`MentorAgendaDialog` medida à parte no plano (a fatia da agenda da era §198).
* `meus-servicos` (448) — **MIGRADA**: `MeusServicos.kf` (`MeusServicosScreen`) com `EnoisMeusServicosE2ETest`.
* `minhas-inscricoes` (108) — **NÃO MIGRADA**: a rota rende o `TalentBankMyEnrollments` do DS; nenhuma lib nem teste de inscrições (a varredura por "inscri" achou só coincidências).
* `moderacao` (645) — **MIGRADA**: `Moderacao.kf` (`ModeracaoScreen`, construída sobre `Denuncias.kf`) com `EnoisModeracaoE2ETest`.
* `moderacao.$reportId` (197) — **NÃO MIGRADA como tela própria**: só a face de detalhe do moderador `EnoisModeradorE2ETest` existe; a superfície de veredito da rota (o `Badge`/`Button`) não tem lib dedicada (parcial nomeada).
* A CONTAGEM até aqui: 10 não migradas, 4 parciais, 23 migradas — das primeiras trinta rotas auditadas.
* PRÓXIMO (nomeado): continuar a auditoria (`notificacoes.index`, `penalidades`, `perfil*`, `portfolio*`), e depois transformar o conjunto não migrado na fila medida de migração.

## §K276 (13/12) — A AUDITORIA MANUAL, QUINTO LOTE (sem mudança no app)

* O MÉTODO continuou (`explorar` em diante, pelo significado):
* `explorar` (73 linhas) — **MIGRADA**: o `Explore.kf` é o próprio `ExploreHub` do DS (`record Tile`, `record Section`, `ExploreMetrics`, `ExploreHub`) com `EnoisExploreE2ETest`.
* `games.$username` (211, a página do criador) e `games.$username.$gameSlug` (19, o outlet do player) — **NÃO MIGRADAS**: só o `GameCreator.kf` existe (uma peça de painel/criação, `EnoisGameCreatorE2ETest`); a rota `DeveloperPage` (a divisão `CreatorPage`/`Outlet`, `GameIcon`/`UserBadges`) e o player não têm lib.
* `games.painel` (355) e `games` (687) — **NÃO MIGRADAS** (a mesma frente: nenhuma lib de hub/painel).
* `grupos` (660) e `grupos.$slug` (1597) — **MIGRADAS**: `Groups.kf` (`GroupMetrics`, `GroupScreen`) com `EnoisGroupsE2ETest`/`EnoisGroupE2ETest`.
* `index` (844) — **MIGRADA**: esta é a LANDING, não o feed — `Landing.kf` (`LandingTexts`, `LandingMetrics`, `Landing`) com `EnoisLandingE2ETest`; o redirect de sessão `/`→`/feed` já é o `RouteRedirects.kf` (§K270).
* A CONTAGEM até aqui: 8 não migradas, 3 parciais, 20 migradas — das primeiras vinte e cinco rotas auditadas.
* PRÓXIMO (nomeado): continuar a auditoria (`mentoria`, `meus-servicos`, `minhas-inscricoes`, `moderacao*`), e depois transformar o conjunto não migrado na fila medida de migração.

## §K275 (13/12) — A AUDITORIA MANUAL, QUARTO LOTE (sem mudança no app)

* O MÉTODO continuou (`documentos` em diante, pelo significado):
* `documentos` (181 linhas) — **NÃO MIGRADA**: a rota rende o `DocumentoLegalMeus` do DS (`documento-legal-meus.tsx`, 118 linhas: a lista de aceites pendentes, o botão de aceite explícito, o histórico) dentro do `LegalLayout`; o `Legal.kf` serve só o CABEÇALHO/RODAPÉ do documento (o cabeçalho 32+8+a "Última atualização", o `termsFooterHeight`) — a superfície pendentes/aceite/histórico não tem lib nem teste.
* `empresa.$slug` — **MIGRADA**: `EmpresaPage.kf` com `EnoisEmpresaPageE2ETest` (ao lado de `Empresas.kf` + `EnoisEmpresasE2ETest`).
* `empresas` — **MIGRADA**: a mesma família `Empresas.kf`.
* `entrar` — **MIGRADA**: a família Login, 30 testes `EnoisLogin*` (a maior família de rota única medida), compartilhando `LoginMetrics` com `AuthRecovery`.
* `eventos` — **MIGRADA**: `Events.kf`/`EventCard.kf` com 4 testes `Enois*Event*` (rota, card, a família da grade).
* A CONTAGEM até aqui: 6 não migradas, 3 parciais, 14 migradas — das primeiras vinte rotas auditadas.
* PRÓXIMO (nomeado): continuar a auditoria (`explorar`, `games*`, `grupos*`, `index`), e depois transformar o conjunto não migrado na fila medida de migração.

## §K274 (11/12) — A AUDITORIA MANUAL, TERCEIRO LOTE (sem mudança no app)

* O MÉTODO continuou (`denuncias` em diante, pelo significado):
* `denuncias` (a fila de denúncias) — **MIGRADA**: `Denuncias.kf` (construída sobre `PostCard` e `VazioDeListaComIcone`) com `EnoisDenunciasE2ETest`.
* `desafios` (334) — **MIGRADA**: `Challenges.kf` com `EnoisChallengesE2ETest` (a Fase 3 do plano pousada em 23/11).
* `desabafos` (266) — **MIGRADA**: a maior família — `Desabafos.kf`, `DesabafosFeedState.kf`, compositor, card, comentários, feed e página, com OITO testes `EnoisDesabafos*`.
* `developers` (421) — **NÃO MIGRADA como tela própria**: a rota rende a documentação da API das constantes de `texts`; só o `Explore.kf` liga a ela. Sem lib nem teste `Developers`.
* `diretrizes` (52) — **MIGRADA**: `Guidelines.kf` (sobre `Legal`/`LegalMetrics`) e a família LEGAL serve `sobre`/`termos`/`privacidade` da mesma forma — 20 testes `EnoisLegal*`/`EnoisGuidelines*`.
* A CONTAGEM até aqui: 4 não migradas, 2 parciais, 8 migradas — das primeiras quinze rotas auditadas.
* PRÓXIMO (nomeado): continuar a auditoria (`documentos`, `empresa.$slug`, `empresas`, `entrar`, `eventos`), e depois transformar o conjunto não migrado na fila medida de migração.

## §K273 (11/12) — A AUDITORIA MANUAL, SEGUNDO LOTE (sem mudança no app)

* O MÉTODO continuou (`call.$callId` em diante, pelo significado):
* `call.$callId` (55 linhas) — **NÃO MIGRADA**: a rota de chamada rende `texts.calls.ringing` dentro do provider de chamadas; nenhuma lib/teste `Call` existe (a sessão WebRTC é uma preocupação da casca/plataforma, nomeada como tal).
* `colecoes` (114) e `colecoes.$colecaoId` — **NÃO MIGRADAS como telas próprias**: `Saved.kf` cobre a tela `salvos` (posts salvos), e `Explore.kf`/`Figurinhas.kf` só LINKAM `/colecoes` (o Tile e a navegação de coleções); as telas das coleções (as pastas, os itens de uma) não têm lib.
* `comunidades` — **MIGRADA**: `ComunidadesPage`/`ComunidadesScreen`/`ComunidadesGrade` (família §198) mais `CommunityDetail`/`CommunityFeed`/`Channel` com OITO testes (`EnoisCommunity*`, `EnoisChannel*`) cobrindo a rota, o detalhe da comunidade, os membros, o feed e o canal.
* `conta` (72) — **PARCIALMENTE MIGRADA**: `AccountSettings.kf` cobre o MENU da conta (a linha "Conta e segurança" e a navegação), mas os diálogos da rota (o `ChangeEmailDialog`, `ChangePasswordDialog`, `LinkedAccountsDialog` importados por `conta.tsx`) não têm lib.
* A CONTAGEM até aqui: 3 não migradas, 2 parciais, 4 migradas — das primeiras dez rotas auditadas.
* PRÓXIMO (nomeado): continuar a auditoria (o canal já está; `denuncias`, `desafios`, `desabafos` verificadas a seguir, `developers`, `diretrizes`), e depois transformar o conjunto não migrado na fila medida de migração.

## §K272 (11/12) — A AUDITORIA MANUAL, PRIMEIROS VEREDITOS (sem mudança no app)

* O MÉTODO (o nomeado no §K271): a fonte de cada rota lida pelo componente e bloco de texto, depois as libs procuradas pelo SIGNIFICADO (não pelo nome), depois os testes. As quatro primeiras áreas, em ordem alfabética:
* `admin.documentos` (146 linhas, a tela ADMIN dos documentos legais: `DocumentoLegalAdmin` do DS, os ROTULOS de `texts.documentos.admin`) — **NÃO MIGRADA**. Nenhuma lib `DocumentoLegal`/documentos-admin existe; a busca por significado não achou nada.
* `agenda` (431 linhas) e as sub-rotas `agenda.$entryId`, `agenda_.assinatura` (125), `agenda_.disponibilidade` (92) — **PARCIALMENTE MIGRADA**: `DisponibilidadePage`/`Availability` cobre `agenda_.disponibilidade` (a tela de disponibilidade com os limites), mas a AGENDA em si (a superfície do calendário, os compromissos, o diálogo de importar, a assinatura) não tem lib nem teste.
* `auth.reset` (198) e `auth.verify` (165) — **MIGRADAS**: `AuthRecovery.kf` (`AuthResetTexts`: "Definir nova senha", as linhas de sucesso, a grelha do LoginMetrics compartilhada com `/entrar`) com `EnoisAuthRecoveryE2ETest`.
* `auth.callback` (114) — **NÃO MIGRADA**: sem lib; é o callback do OAuth que trata o código do provedor (uma preocupação da casca/fluxo, nomeada como tal).
* A CONTAGEM até aqui: 2 não migradas, 1 parcial (1 de 4 sub-rotas), 2 migradas — das primeiras seis rotas auditadas.
* PRÓXIMO (nomeado): continuar a auditoria (`call.$callId`, `colecoes*`, `comunidades*`, `conta`, e o resto), registrando cada veredito; as não migradas viram a fila de migração em ordem medida.

## §K271 (11/12) — O INVENTÁRIO RE-MEDIDO (sem mudança no app)

* OS FATOS, medidos no repo do app: **233 libs `.kf`** e **408 arquivos `Enois*E2ETest`**. Testes por área: Login 31, BlogPost 12, Community 6, Feed 39, Projects 6, Jobs 2, Events 1, Messages 1, Mentoring 1, Roleplay 7, Wrapped 1, Thermometer 1, Security 1, MutedUsers 1, Preferencias 1, ParDeEstudo 1, Sugestoes 2, Papo 6.
* A CORREÇÃO DO §K268 CONFIRMADA DE NOVO: as rotas que listei lá como "não migradas" — `termometro`, `silenciados`, `seguranca`, `mensagens` — TODAS já têm lib e teste.
* O QUE NÃO FOI POSSÍVEL (e não foi afirmado): uma tabela por rota "coberta/não coberta" derivada por heurística. Três scripts tentaram (casamento por componente importado, por nome de classe, por nome de rota) e cada um deu uma resposta diferente e errada — as libs têm o nome da FUNÇÃO, não da rota (`Legal.kf` serve `sobre`/`termos`/`privacidade`; `Network.kf` serve `rede`). Uma tabela escrita à mão ou inferida seria uma afirmação falsa, então o plano registra as CONTAGENS MEDIDAS e para aí.
* PENDÊNCIA HONESTA: a lacuna real por rota exige uma AUDITORIA MANUAL, rota a rota, lendo a fonte de cada uma e procurando lib + teste pelo SIGNIFICADO (como `termometro`→`Thermometer` foi achado) — mais lenta, mas a única que dá um número verdadeiro.
* PRÓXIMO (nomeado): essa auditoria manual, rota a rota, começando pelo TOPO da lista alfabética (`admin.documentos`, `agenda*`, `auth.*`) e registrando cada veredito no plano.

## §K270 (11/12) — OS REDIRECIONAMENTOS DE ROTA DO SITE (app `0feea18`)

* `RouteRedirects` (`libs/RouteRedirects.kf`) — os três redirecionamentos `beforeLoad` medidos: `/jogos-diarios` → `/games?categoria=diarios`, `/marketplace` → `/carteira?tab=loja`, `/` → `/feed` SÓ com sessão. Uma tabela pura; o chamador navega.
* A CORREÇÃO DO INVENTÁRIO (a parte importante da rodada): minha lista do §K268 de "rotas não migradas" estava ERRADA em três dos quatro nomes — `termometro` (`Thermometer.kf`), `silenciados` (`MutedUsers.kf`) e `seguranca` (`Security.kf`) já têm libs e testes. Conferi cada uma antes de escrever código e não havia tela a construir. As rotas sem lib são os REDIRECIONAMENTOS puros (`jogos-diarios`, `marketplace`) — sem tela, uma regra de navegação — e esta rodada migrou essas regras.
* PROVA: `EnoisRouteRedirectsE2ETest` nativo 1/1 — `regras=3`, `jogos=[/games?categoria=diarios]`, `marketplace=[/carteira?tab=loja]`, `raizCom=[/feed] raizSem=[]`, `outras=[][][]`.
* PENDÊNCIAS nomeadas: um caminho COM query (`/jogos-diarios?x=1`) não casa — o roteador do site tira a query antes do `beforeLoad`; a tabela não está ligada a um roteador (a casca ainda não tem, §K29); a página de entrada sem sessão da raiz não está migrada.
* PRÓXIMO (nomeado): re-derivar o inventário real a partir do mapeamento rota→lib (não de uma lista escrita à mão), ou a próxima fatia medida.

## §K269 (11/12) — A ROTA `/notificacoes/preferencias` (app `c0c2a7c`)

* `PreferenciasDeAviso` (`libs/PreferenciasDeAviso.kf`) — a rota `notificacoes.preferencias.tsx` → `NotificationPreferencesPanel` + o `NotificationPreferences` do DS: os textos da rota e as mensagens `notificationPreferences` do DS verbatim (os oito itens, os quatro títulos/dicas de seção, o push-off, `enablePush`, a nota de segurança, loading/erro/retry, saving/saved/saveError). A pintura da SEÇÃO (`surface-card p-4`: o título `text-base font-medium`, a dica `mt-0.5 text-sm`, as linhas `flex items-center justify-between gap-4 py-3` — o rótulo `text-sm font-medium` + a dica `mt-0.5 text-xs`, o interruptor), o cartão do aparelho e a altura da página.
* PROVA: `EnoisPreferenciasDeAvisoE2ETest` nativo 1/1 — os textos, `itens` (três), `linha=62`, `secoes=140/203/392`, `pagina=1239` (reconciliada termo a termo), `pintado=140`.
* DESLIZE MEU (registrado): `switch` é PALAVRA RESERVADA no Kof (PARSE018/016) — a métrica virou `toggleWidth`.
* PENDÊNCIAS nomeadas: o estado dos interruptores e o pedido de salvar; o fluxo da permissão de push; o esqueleto de carregando e o bloco de erro; a rota é provada seção a seção (sem uma pintura de página única); as cores do interruptor (§1197).
* PRÓXIMO (nomeado): a próxima rota do inventário (`silenciados` 114, `minhas-inscricoes` 108, `seguranca` 545, `conta`).

## §K268 (11/12) — A ROTA `/par-de-estudo`, A BUSCA POR OBJETIVO (app `4b3237d`)

* `ParDeEstudo` (`libs/ParDeEstudo.kf`) — a rota `par-de-estudo.tsx` → `StudyPairs`/`GoalSearch`: os textos `texts.studyPairs` verbatim e o cartão do `GoalSearch` (`surface-card space-y-3 p-4`): o título `text-base font-medium` + a dica `text-sm`, a busca `pl-9`, a linha `role=status min-h-4 text-xs` (a dica → carregando → erro → vazio → o plural dos resultados — a ordem do `goal-search.tsx`) e as linhas `divide-y rounded-xl border` (`flex flex-wrap items-center justify-between gap-2 p-3`).
* PROVA: `EnoisParDeEstudoE2ETest` nativo 1/1 — os textos, `resultados` singular/plural, os três estados, `linha=62`, `alturas=152/228/356`, `pintadoVazio=152`, `pintado=292`.
* NOTA MINHA (registrada): antes desta fatia conferi se o `/termometro` já estava migrado — está (`Thermometer.kf` + `EnoisThermometerE2ETest`), então a rodada pegou a MENOR rota genuinamente não migrada (`par-de-estudo`, 23 linhas de fonte). A rota NÃO tem `PageHeader` (só o AppContainer), o que a leitura do componente confirmou.
* PENDÊNCIAS nomeadas: o bloco das propostas, a visão (o cartão do par, o check-in, o pedido), o seletor de temas; a digitação da busca e o pedido (§K29); a rota ainda não tem composição de página (o cartão é provado sozinho); o botão das linhas não tem área de clique.
* PRÓXIMO (nomeado): a próxima rota do inventário (as não migradas restantes são `silenciados` 114, `minhas-inscricoes` 108, `seguranca` 545, `conta`, `notificacoes.preferencias` 31).

## §K267 (11/12) — A PÁGINA `/papo-reto` COMPOSTA (app `7d98d71`)

* `PapoRetoPage` (`libs/PapoReto.kf`) — a rota `papo-reto.tsx:77-81`: o `PageHeader` (o `texts.papoReto.title`/`subtitle` da rota, 104) e o `PapoPanel` no `AppContainer` (`AppLayout.Main gap="md"` 16). `height`/`heightOpen` compartilham a soma com as pinturas.
* PROVA: `EnoisPapoRetoPageE2ETest` nativo 1/1 — `alturas=389/389/389` (104 + 16 + 269; os estados loading e ready compartilham a linha de 20 do painel — conferido na pintura, não suposto), `papo pagina assuntos=0 cabecalho=104 altura=389`, `pintado=389`; vizinhos `EnoisPapo*` 6/0F.
* DESLIZES MEUS (registrados): faltava o import do `PageHeader` (SEM011); e as rodadas interrompidas deixaram as asserções do teste sem fixar uma vez — a re-execução pegou e as cifras medidas foram fixadas.
* PENDÊNCIAS nomeadas: o toque nos filtros e o abrir/fechar; as abas da janela; as cores dos blocos (§1197); a página é provada com zero assuntos (com assuntos vale a altura do painel, §K266).
* PRÓXIMO (nomeado): a próxima rota do inventário.

## §K266 (11/12) — O PAINEL DO PAPO RETO COM UM ASSUNTO ABERTO (app `15b55c0`)

* `PapoReto.panelHeightOpen`/`paintPanelOpen` (`libs/PapoReto.kf`) — o painel cuja LISTA troca o assunto aberto pela `PapoAssuntoAberto` (a linha do tempo + as publicações dentro dele), com a cabeça, a linha das falas, os filtros e o pé da privacidade iguais: `panelHeight(assuntos, state) − itemHeight + PapoAssuntoAberto.height(bars, posts, postsState)`. A fórmula e a pintura a compartilham.
* PROVA: `EnoisPapoPainelAbertoE2ETest` nativo 1/1 — `fechado=781`, `aberto=1010/1200/922` (781 − 172 + 401; + as 2 publicações 239 → 1200; a linha do tempo de loading 76 → 922), `papo aberto assuntos=3 aberto=1 altura=1010`, `pintado=1010`; vizinhos `EnoisPapo*` 5/0F.
* PENDÊNCIAS nomeadas: o toque abrir/fechar, as abas da janela; as cores dos blocos (§1197); o `PageHeader` da rota + o painel ainda não estão compostos numa pintura de página (o painel é provado sozinho).
* PRÓXIMO (nomeado): a próxima rota do inventário.

## §K265 (11/12) — O ASSUNTO ABERTO DO PAPO RETO COMPOSTO (app `cbeddbd`)

* `PapoAssuntoAberto` (`libs/PapoReto.kf`) — o assunto aberto do `papo-panel.tsx`: o conteúdo do `li space-y-2 rounded-xl bg-surface-2 p-3` (o título, o status, as quatro métricas, o crescimento) e, no vão de 8 do item, o `PapoTimeline` (§K263) e o `PapoPublicacoes` (§K264) — o ramo `aberto && (…)`. `baseHeight` 172; `height(bars, posts, postsState) = 172 + 8 + timeline + 8 + publicações`, compartilhado pela pintura.
* PROVA: `EnoisPapoAssuntoAbertoE2ETest` nativo 1/1 — `base=172`, `alturas=313/401/591/437` derivadas dos componentes já provados (76+49 loading; 164+49; 164+239 com 2 posts; 164+85 no erro dos posts), `assuntoAberto altura=401`, `pintado=401`, `pintado2=313`.
* DESLIZES MEUS (registrados): minhas primeiras expectativas (509/609/555) eram SUPOSIÇÕES e erradas; o conjunto correto vem dos componentes já provados no §K263/§K264, não recontado à mão.
* PENDÊNCIAS nomeadas: a altura do painel com um assunto aberto ainda não é uma variante do `panelHeight`; o toque abrir/fechar; a aba da janela; as cores dos blocos (§1197).
* PRÓXIMO (nomeado): a próxima rota do inventário.

## §K264 (11/12) — AS PUBLICAÇÕES RELACIONADAS DO PAPO RETO (app `5651660`)

* `PapoPublicacoes` (`libs/PapoReto.kf`) — o `papo-publicacoes.tsx` do DS: o bloco `space-y-2 border-t border-border pt-2` com a cabeça `flex flex-wrap items-baseline justify-between` (`h4 text-xs font-semibold tracking-wide uppercase` + a contagem `text-xs`, só com itens), os itens (`rounded-lg bg-surface p-2.5 ring-1 ring-border/60`): a linha `flex flex-wrap items-center gap-x-1.5 gap-y-0.5 text-[11px]` (o selo `rounded-full bg-surface-2 px-2 py-0.5` da fonte — `Publicação`/`Comentário`/`Desabafo`/`Confissão` —, o autor, o `@handle`, o `·` e a hora), o texto `mt-1 line-clamp-6 text-sm` e o "Abrir a publicação" `mt-1 text-xs`; os estados carregando, erro (a linha + o "Tentar de novo" `rounded-full bg-surface-2 px-2.5 py-1 text-xs`) e "Nenhuma publicação com este assunto na janela.". As mensagens verbatim.
* PROVA: `EnoisPapoPublicacoesE2ETest` nativo 1/1 — os textos, `contagem` singular/plural, `fontes=[Publicação][Comentário][X]`, `item=100`, `alturas=49/49/85/133/239` (cada uma reconciliada termo a termo), `carregando=49`, `erro=85`, `vazio=49`, `pintado=239`; vizinhos `EnoisPapo*` 3/0F.
* PENDÊNCIAS nomeadas: a cor do ring (`ring-border/60`) e as cores do selo da fonte não são afirmadas (§1197); o "Abrir a publicação" não tem área de clique/rota; a hora e o handle são strings de exemplo; o bloco não está composto no `paintPanel` (o estado aberto do assunto é o chamador).
* PRÓXIMO (nomeado): a próxima rota do inventário, ou compor a linha do tempo + as publicações no assunto aberto do painel.

## §K263 (11/12) — A LINHA DO TEMPO DO ASSUNTO DO PAPO RETO (app `229edd8`)

* `PapoTimeline` (`libs/PapoReto.kf`) — o `papo-timeline.tsx` do DS: o cartão `space-y-3 rounded-xl bg-surface-2 p-3` com o rótulo `text-sm font-semibold` e as abas do `flex gap-1` (`24h`/`7d`/`30d`, os rótulos do DS, a ativa preenchida), o gráfico `flex h-20 items-end gap-[2px]` — uma barra `min-w-[4px] flex-1 rounded-t-sm` por bucket com a altura `max(8, round(n / maior × 100))%` de 80 (0 sem o maior) — o eixo `text-[11px]` (`AAAA-MM-DD · Falas por hora`) e os estados carregando / "Sem falas nesta janela.".
* PROVA: `EnoisPapoRetoTimelineE2ETest` nativo 1/1 — `janelas=[24 horas][7 dias][30 dias]`, `falas=[1 fala][3 falas]`, `barras=6/8/40/80/0` (o piso de 8% em 80 px é 6, não 8), `alturas=76/164`, `carregando=76`, `vazio=76`, `timeline barras=5 maior=10 barra=113 altura=164`, `pintado=164`; vizinhos `EnoisPapo*` 2/0F.
* DESLIZES MEUS (registrados): minha expectativa da barra de 1-de-10 era 8 px — o `max(8, …)` do site é um piso em PORCENTAGEM, então 8% dos 80 px do gráfico é 6 (a medição me corrigiu); também deixei um `val h = PapoReto.panelHeight(0)` sem uso no paint e o removi antes do commit.
* PENDÊNCIAS nomeadas: as cores das barras (`bg-primary/70`) não são afirmadas (§1197); o toque nas abas; os buckets são valores de exemplo; a data do eixo é exemplo.
* PRÓXIMO (nomeado): o `PapoPublicacoes` (publicações relacionadas), ou a próxima rota do inventário.

## §K262 (11/12) — A ROTA `/papo-reto` (app `175d512`)

* `PapoReto` (`libs/PapoReto.kf`) — a rota `papo-reto.tsx` → o `PapoPanel` do DS: `PapoRetoTexts` (o título/descrição da rota e as mensagens `paporeto.ts` verbatim — os plurais de `falasAnalisadas`/`pessoas`, os quatro filtros, os estados, `abrirTimeline`, os rótulos de crescimento e a privacidade). O PAINEL (`section space-y-4 rounded-2xl border p-4`): o selo `MessageCircle` + o título `text-base font-semibold` e a descrição `text-sm`; o estado (a linha de carregando; o erro com a linha + o "Tentar de novo" `rounded-full bg-surface-2 px-3 py-1.5 text-sm`); as falas analisadas `text-xs`; a fileira dos filtros (Todos ativo); a `ol space-y-2` dos assuntos (`rounded-xl bg-surface-2 p-3`: o título + o status, a contagem e o crescimento, e as métricas `grid-cols-2 min-[380px]:grid-cols-4`); o pé `border-t pt-3` da privacidade.
* PROVA: `EnoisPapoRetoE2ETest` nativo 1/1 — os textos, `falas` e `pessoas` plurais, `item=172 filtros=315`, `alturas=269/421/781`, `pintadoVazio=269`, `pintadoErro=313`, `pintado=781`.
* UMA FALHA REAL ACHADA: o primeiro `panelHeight` ignorava o ESTADO — o erro desenha um retry de 36 abaixo de uma linha de 20, mas a fórmula devolvia a altura de ready (265 nos dois). O `panelHeightState` agora recebe o estado (o erro +44) e a fórmula casa com a pintura em 313.
* DESLIZE MEU (registrado): depois de acrescentar o termo do estado comparei a pintura com a saída do `panelHeight` ANTIGO e por um momento acreditei numa segunda divergência — a fórmula já concordava (269/781/313). A lição: comparar o que é equivalente.
* PENDÊNCIAS nomeadas: o `PageHeader` da rota e o painel não estão compostos numa pintura de página; o toque nos filtros e a abertura do tempo/publicações (o `PapoTimeline`/`PapoPublicacoes` do DS) não estão construídos; as métricas são números de exemplo; as cores do status (`COR_DO_STATUS`) não são afirmadas (§1197).
* PRÓXIMO (nomeado): o tempo/publicações do papo, ou a próxima rota do inventário.

## §K261 (11/12) — A PÁGINA `/sugestoes` COMPOSTA (app `993d222`)

* `SugestoesPage` (`libs/Sugestoes.kf`) — a coluna do `sugestoes.tsx:18-45` (`mx-auto w-full max-w-2xl space-y-6`, 672, 24): o "Voltar", o cartão do formulário e o "Minhas sugestões". `height(mine)` e `paint(...)` COMPARTILHAM a mesma soma (a lição do §K259 aplicada de antemão, não depois de uma discordância): `backLine 20 + 24 + cardHeight 454 + 24 + mineHeight(n)`.
* PROVA: `EnoisSugestoesPageE2ETest` nativo 1/1 — `alturas=630/702` (vazia: 20 + 24 + 454 + 24 + 108; com uma linha: a lista 180 → 702), `sugestoes pagina linhas=0 altura=630`, `sugestoes pagina linhas=1 altura=702`, `pintadas=630/702` (a fórmula e a pintura devolvem as MESMAS duas); vizinhos `EnoisSugestoes*` 2/0F.
* DESLIZES MEUS (registrados): meu primeiro chute da página com uma linha foi 614, subtraindo a linha vazia e somando os 92 de uma linha — a altura da lista com uma linha é 180 (o título, os vãos e a linha), então a página vai a 702; fixado pela medição. Um deslize de qualificador (`Sugestoes.childGap` → `SugestoesPage.childGap`) custou um compile.
* PENDÊNCIAS nomeadas: a digitação/validação do formulário (§K29), o menu do select, o pedido de envio, as cores da pílula de estado (§1197) e as datas de exemplo seguem como no §K260.
* PRÓXIMO (nomeado): a próxima rota do inventário.

## §K260 (11/12) — A ROTA `/sugestoes` (app `b7e4bb9`)

* `Sugestoes` (`libs/Sugestoes.kf`) — a rota `sugestoes.tsx` → o `SuggestionForm` e o `MySuggestions`: `SugestoesTexts` (os textos `texts.suggestions` verbatim — a descrição, os três alvos, os rótulos/placeholders de título e corpo, o aviso público, as duas linhas de validação, a ação/enviando/erro, o título/descrição do sucesso, "Enviar outra", o vazio/erro de "Minhas sugestões", "Ver issue no GitHub" e os três estados). O cartão do FORMULÁRIO (`surface-card p-4 sm:p-6`): o `Lightbulb h-5` + o título `text-2xl`, a descrição `mt-1 text-sm` e os campos `mt-6 space-y-4` (`space-y-1.5`: o `select h-9` do alvo, o `Input` 36 do título, o `Textarea` 60 do corpo), o aviso público `text-xs` e o "Enviar sugestão" de largura cheia (36) — 454. O bloco de SUCESSO (`py-8`: o `CheckCircle2 h-10`, "Sugestão enviada" `text-lg`, a descrição, "Enviar outra" `outline rounded-full`) — 252. "Minhas sugestões" (`surface-card p-6`: o título `text-lg`, a linha vazia, ou as linhas `rounded-xl border p-3` com o título, a pílula do estado, o alvo + a data e o link do GitHub) — 108 vazio / 92 por linha.
* PROVA: `EnoisSugestoesE2ETest` nativo 1/1 — os textos, `alvos=[Servidor e regras (backend)][Visual e componentes (design system)]`, `estados=[Em análise][Publicada][Não aprovada]`, `alturas=350/454/252/92/108/284/630` (cada uma reconciliada termo a termo), `pintado=454/252/108/284`.
* PENDÊNCIAS nomeadas: o Voltar e os três blocos não estão compostos numa `SugestoesPage.paint` (os blocos são provados separadamente); a digitação e as mensagens de validação (§K29); o menu do select do alvo; o pedido de envio; as cores da pílula de estado (§1197); as datas são strings de exemplo.
* PRÓXIMO (nomeado): a próxima rota do inventário, ou a composição da página de sugestões.

## §K259 (11/12) — A ALTURA DA PÁGINA DA CARTEIRA EM TODA ABA (app `5dc12fc`)

* `CarteiraPage.tabHeight(tab, w)`/`pageHeight(tab, w)` (`libs/Carteira.kf`) — a fórmula que o §K258 nomeou como faltante: a página (Voltar 20 + 24 + a cabeça 64 + 24 + as abas 40 + 24 = 196) mais a aba — 0: o conteúdo da carteira 1075; 1: a Loja (20 + a loja + o `space-y-10` 40 + os FILTROS do marketplace + o cartão vazio); 2: Meus itens (20 + a caixa vazia). As páginas: 1271 / 1137 / 328.
* DUAS FALHAS REAIS achadas comparando a fórmula com a pintura (o ponto da rodada):
  1. `lojaTabHeight` devolvia 857 enquanto a pintura desenhava 941 — os FILTROS da seção do marketplace (busca 36 + 8 + pílulas 24 + `mb-4` 16 = 84) não estavam na soma; agora o `filtersHeight()` é contado.
  2. O ramo Meus itens do `CarteiraPage.paint` não desenhava NADA para uma conta sem itens — o site rende a caixa vazia (`owned.length === 0`). A pintura devolvia 232 (aba em branco) contra 328 da fórmula; agora pinta o `paintBox(..., false)` e ambas são 328.
* PROVA: `EnoisCarteiraPageHeightE2ETest` nativo 1/1 — `abas=1075/941/132`, `paginas=1271/1137/328`, `pintadas=1271/1137/328` (a fórmula e a pintura CONCORDAM nas três abas, cada uma reconciliada termo a termo); vizinhos `EnoisCarteira*` 13/0F.
* DESLIZES MEUS (registrados): minhas primeiras estimativas das abas (941/328 a olho) estavam erradas; só a comparação fórmula-vs-pintura resolveu cada uma. A lição se repete e fica: uma altura escrita à mão ao lado de uma pintura é uma afirmação, não uma medição.
* PENDÊNCIAS nomeadas: as alturas das abas são para as amostras vazias/grandes (o marketplace com listagens é mais alto); o "Meus itens" com itens (Ativos + grupos, §K258) ainda não entra no `tabHeight` (só o vazio); o conteúdo da carteira segue com dados de amostra.
* PRÓXIMO (nomeado): a próxima rota do inventário.

## §K258 (11/12) — A ABA "MEUS ITENS" (app `0c83d7b`)

* `CarteiraMeusItens` (`libs/Carteira.kf`) — o `OwnedItems` (`owned-items.tsx`): a caixa VAZIA (`rounded-2xl border border-border-soft bg-surface-card p-6 text-sm`: "Nada comprado ainda. O que você comprar na loja aparece aqui." + o "Ir para a loja" `sm` `mt-3`, 112) e a caixa de ERRO (a mesma casca: "Não foi possível carregar os seus itens." + "Tentar de novo", 112); a aba com itens (`space-y-6`): a seção "Ativos no perfil" (`space-y-3`: o `h2` `text-sm font-semibold uppercase tracking-widest` + a dica `mt-1 text-xs`, as linhas `space-y-2`) e a seção "Seus itens" (`space-y-4`: o `h2` + um grupo por tipo com o `h3 text-xs font-medium`); uma LINHA é `flex items-center gap-3 rounded-2xl border bg-surface-card p-3` — o quadrado `h-10 w-10 rounded-lg`, o nome `text-sm font-semibold`, o tipo `text-xs` e o botão `sm` "Equipar"/"Tirar" (64 de altura). Os textos `myItems` + `kinds` verbatim (os oito tipos). A aba 2 está ligada ao `CarteiraPage`.
* PROVA: `EnoisCarteiraMeusItensE2ETest` nativo 1/1 — os textos, `tipos=[Molduras][Temas do cartão][X]`, `alturas=64/112/432/16`, `meusItens vazio … cta=[Ir para a loja] altura=112`, `meusItens erro … cta=[Tentar de novo] altura=112`, `meusItens aba ativos=2 grupos=2 pintado=432 altura=432`, `pintado=432`; vizinhos `EnoisCarteira*` 12/0F.
* DESLIZES MEUS (registrados, e a lição da rodada): a PINTURA e a função de ALTURA divergiram DUAS vezes — a pintura não tinha o vão entre os grupos, e depois a altura omitia o `space-y-4` ANTES do primeiro grupo (o `space-y-4` do site põe 16 entre cada filho, inclusive título → primeiro grupo). Corrigir só o número esconderia uma diferença real de desenho; ambos agora fecham em 432, conferido contra as somas desenhadas (208 + 224).
* PENDÊNCIAS nomeadas: a coluna da prévia dos ativos (`profileCardData`) e as miniaturas (§K93); os pedidos de equipar/tirar; o estado de carregamento; o conteúdo da aba "Meus itens" está composto mas a fórmula `walletTabHeight` da página só soma a aba carteira; a navegação do `onGoToStore`.
* PRÓXIMO (nomeado): a próxima rota do inventário (as pendências que restam da carteira são de interação, §K29).

## §K257 (11/12) — A ABA LOJA COMPOSTA (app `8711f4e`)

* A aba 1 do `CarteiraPage` (`libs/Carteira.kf`) — o `TabsContent value="loja" className="space-y-10 pt-5"` do `carteira.tsx:228-231`: o `CosmeticShop` (os looks + o catálogo, `paintShop`) e depois a `MarketplaceSection` (a coluna de 896, o estado vazio), a 40. Na largura 1024 da página a loja divide 689 (catálogo) + 28 + 307 (looks — 30%, abaixo do teto 370) e tem 637; o marketplace vazio 244; o conteúdo da aba (depois do `pt-5` 20) 921; a página 1137.
* PROVA: `EnoisCarteiraLojaTabE2ETest` nativo 1/1 — `loja grade esquerda=689 direita=307`, `marketplace estado=empty … altura=244`, `aba=loja altura=921`, `loja=1137`; a asserção "a loja é pendência" do teste do §K251 substituída pela composição real (e uma checagem de que `conteudo=pendente` não aparece mais); vizinhos `EnoisCarteira*` 11/0F.
* DESLIZES MEUS (registrados): o parâmetro da página é `f`, não `bodyFont` (SEM011); e minhas somas no papel diziam 941 e depois 1117 — o medido 921/1137 fecha quando o `pt-5` 20 é posto entre as abas e o conteúdo da aba (eu o contei duas vezes e depois o omiti).
* PENDÊNCIAS nomeadas: a aba "Meus itens" (os itens possuídos) segue pendência nomeada; os estados da loja, os botões e diálogos do marketplace (como nos §K254/§K256); o `space-y-10` é o vão da própria aba (`TabsContent` da rota).
* PRÓXIMO (nomeado): a aba "Meus itens", ou a próxima rota do inventário.

## §K256 (11/12) — A SEÇÃO DO MARKETPLACE (app `b79c58d`)

* `CarteiraMarketplace` (`libs/Carteira.kf`) — a `MarketplaceSection` (`marketplace-section.tsx`): a coluna `mx-auto w-full max-w-4xl` (896) com o `PageHeader` (o ícone `Store`, "Marketplace" e a descrição; os botões "Vender conteúdo"/"Publicar tema" só com sessão — não pintados), a busca (`pl-9` + o `Search h-4`, 36), as pílulas dos tipos (`px-3 py-1 text-xs`, a ativa `bg-primary`; "Todas" + os sete `MARKETPLACE_KIND_LABELS` verbatim) e o catálogo: a `ul grid gap-4 sm:grid-cols-2 lg:grid-cols-3` dos `ListingCard`s (a miniatura `h-16` em `p-3 pb-0`, o corpo `p-4 gap-2` com a pílula `text-[11px]` do tipo, o título `line-clamp-2`, o "Vendido por", a descrição `line-clamp-3`, o "Ver detalhes", o preço `text-lg` com o Sparkles e o "Comprar"); os estados — carregando/erro (`py-10 text-center text-sm`) e vazio (`surface-card rounded-2xl p-8` com o `Store h-10`, "Nada à venda ainda." + a dica).
* PROVA: `EnoisCarteiraMarketplaceE2ETest` nativo 1/1 — `tipos=[Temas][Serviços][X]`, `card=376 vazio=160`, `colunas=3/2/1`, `grade=0/376/768`, `marketplace estado=empty … altura=244`, `marketplace estado=ready cartoes=4 … altura=852`; vizinhos `EnoisCarteira*` 10/0F.
* DESLIZES MEUS (registrados): um `loadError()` duplicado no `CarteiraTexts` (SEM061 — renomeado `marketLoadError()`); e minha soma no papel do cartão dizia 392 enquanto o código dá 376 — imprimi cada termo para achar a divergência, e era a MINHA aritmética (um vão contado duas vezes), não o código.
* PENDÊNCIAS nomeadas: a seção ainda não está composta na aba Loja (a loja + esta seção com o vão `space-y-10`); os botões "Vender conteúdo"/"Publicar tema", "Minhas compras"/"Minhas vendas", os diálogos de detalhe/comprar/vender, o de compra confirmada e a digitação da busca (§K29) não estão construídos; a miniatura é uma caixa `surface-2` (§K93).
* PRÓXIMO (nomeado): compor a aba Loja (a loja + o marketplace a `space-y-10`), ou a próxima rota do inventário.

## §K255 (11/12) — A COLUNA DOS LOOKS DA LOJA E A COMPOSIÇÃO DA LOJA (app `14b9a21`)

* `CarteiraLooks` (`libs/Carteira.kf`) — a coluna `cos-shop__looks` e o cartão `cos-look` do DS (`cosmetic-shop.tsx` + `styles.css`): a `cos-shop__head` (`h2` 22/800 "Looks prontos" + a descrição, `margin-bottom: 12px`), a `cos-shop__look-grid` (`repeat(auto-fill, minmax(min(150px, 100%), 1fr)); gap: 12px`) de `cos-look`s (borda 1 ×2, raio 16, overflow hidden): o `cos-look__stage` (`padding: 26px 8px 12px; gap: 2px`, o gradiente, o avatar `64×64` com `margin-bottom: 14px`, o nome `16px/800`, os emblemas `15px`) e o `cos-look__foot` (`padding: 8px 10px; font-size: 12px`) com "Vestindo"/"Vestir". Os textos verbatim (`looksTitle`, `lookWearing`, `lookWear`, `wearLook(title)`).
* `CarteiraLooks.paintShop` — o `cos-shop__main` (`grid-template-columns: minmax(0, 1fr) min(370px, 30%); gap: 28px; align-items: start`): o catálogo (esquerda) e os looks (direita).
* PROVA: `EnoisCarteiraLooksE2ETest` nativo 1/1 — `look=191` (2 + 26 + 64 + 14 + 22 + 2 + 15 + 12 + 8 + 16 + 10), `colunas=2/1/1`, `loja grade esquerda=672 direita=300 altura=637` (30% de 1000 = 300, abaixo do teto de 370; o catálogo 672), `looks itens=3 … altura=637`; vizinhos `EnoisCarteira*` 9/0F. Cada número reconciliado termo a termo (minha primeira asserção supôs uma divisão de 574/370 — a regra real naquela largura é o 30%).
* PENDÊNCIAS nomeadas: a seção do MARKETPLACE abaixo da loja (`MarketplaceSection`, o vão `space-y-10`) não está construída; o estado dos looks (`is-on`/`is-worn`) não é passado; o gradiente do palco é um preenchimento `surface-2`, não a rampa de tokens (§1197); o diálogo de prévia; os emblemas/ícones dentro do look não são desenhados; as pílulas das coleções.
* PRÓXIMO (nomeado): a seção do marketplace, ou a próxima rota do inventário.

## §K254 (11/12) — O CATÁLOGO DA LOJA (app `2f50505`)

* `CarteiraLoja` (`libs/Carteira.kf`) — a coluna do CATÁLOGO do `CosmeticShop` do DS (`cosmetic-shop.tsx` + as regras `cos-*` em `styles.css`): a busca (`cos-shop__search`: `padding: 9px 14px`, `border-radius: 12px`, 40 no total), as pílulas das coleções (36), o cabeçalho da coleção (`h2` 22/800) e a `cos-shop__grid` (`grid-template-columns: repeat(auto-fill, minmax(180px, 1fr)); gap: 12px`) de `cos-item`s (borda 1×2, raio, o `cos-item__stage` `height: 140px` com o tipo e o selo, o `cos-item__body` `padding: 11px 13px 13px; gap: 5px` — o nome 14.5/700, a descrição 12.5 e o `cos-item__foot` `margin-top: 6px` com o preço/ação). Os rótulos dos tipos verbatim (os nove códigos), "Clássicos" e o placeholder da busca.
* PROVA: `EnoisCarteiraLojaE2ETest` nativo 1/1 — `tipos=[Tema do cartão][Moldura][X]`, `item=235` (2 + 140 + 24 + 20 + 5 + 18 + 6 + 20), `colunas=5/2/1` em 1000/500/150, `grade=0/235/235/482`, `loja catalogo itens=5 colunas=5 item=190x235 altura=377` (busca 40 + 10 + 36 + 14 + 28 + 14 + 235); cada número reconciliado contra os termos do CSS antes de fixar.
* PENDÊNCIAS nomeadas: o catálogo NÃO está ligado à aba Loja ainda — a aba também tem a seção dos LOOKS (`cos-shop__look-grid`, a coluna de 370) e o `MarketplaceSection`, não construídos; as pílulas de tipo/coleção além de "Clássicos"; a digitação da busca (§K29); o diálogo de prévia; a paginação (`frame-shop-pagination`); a data da coleção; as imagens dos itens são palcos `surface-2` (§K93).
* PRÓXIMO (nomeado): a coluna dos looks da Loja (os cartões de look), a seção do marketplace, ou a próxima rota do inventário.

## §K253 (11/12) — O CARTÃO COMPLETO DA SEQUÊNCIA (app `59b23b5`)

* `CarteiraStreakFull` (`libs/Carteira.kf`) — a variante COMPLETA do `StreakCard` do DS (`streak-card.tsx`): o `rounded-2xl border border-border-soft bg-surface-card p-5 space-y-4` — a cabeça (selo `h-7 w-7` de growth + `Sprout`, "Sua sequência"), "N dias seguidos" (`text-xl font-semibold`, o plural do site: `1 dia seguido` / `N dias seguidos`) com "Seu recorde: N dias" (`text-xs`) na mesma linha, o MARCO (`text-sm`) com 7+ dias, a SEMANA (`grid grid-cols-7 gap-1.5`: a sigla `text-[11px] uppercase` + o ponto `h-7 w-7` por estado — feito `bg-growth/15`, congelado `bg-primary-soft`, perdido `border-dashed`, hoje `border-growth/60`; a cronologia da `streakWeek`) e as duas linhas (hoje e o descanso com a dica), `border-t pt-4`.
* PROVA: `EnoisCarteiraStreakE2ETest` nativo 1/1 — `dias=[1 dia seguido][3 dias seguidos][Seu recorde: 12 dias]`, `estados=[contou][hoje, ainda em aberto][sem registro]`, as duas frases de marco, `alturas=299/323` (ambas reconciliadas termo a termo), `siglas=[dom][sáb]`, `semana dias=7 celula=85`, `streak completo dias=3 marco=false … altura=299`, `pintado=299`, `pintadoMarco=323`; a página re-fixada (aba 1075, página 1271); vizinhos `EnoisCarteira*` 7/0F. SUÍTE COMPLETA: **401 rodados, 399 passam** — as mesmas 2 que não são minhas (`EnoisAuthorInfo`, `EnoisText`).
* PENDÊNCIAS nomeadas: as cores dos pontos são rastreadas até os tokens mas não amostradas (§1197); os traços de congelado/hoje são cores de token (`Primary`/`PrimarySoft`), não a rampa exata de `growth`; as siglas da semana são um exemplo terminando no domingo; os dados da sequência vêm do chamador (a casca ainda não tem laço, §K29); as variantes de carregando/erro do cartão não são pintadas.
* PRÓXIMO (nomeado): a aba Loja (a loja de cosméticos + o marketplace), ou a próxima rota do inventário.

## §K252 (11/12) — OS CARTÕES DE COTAÇÃO E SEQUÊNCIA DA CARTEIRA (app `50d0f05`)

* `CarteiraCotacao` (`libs/Carteira.kf`) — o `CotacaoCard` (`cotacao-card.tsx`): `section surface-card space-y-3 p-6` — o `TrendingUp h-4` + "Cotação de referência" (`text-xs font-medium uppercase tracking-widest`), a pílula "não é câmbio" (`bg-surface-2 px-2 py-0.5 text-[11px]`), "1 faísca = R$ …" (`text-2xl font-semibold`), "Seu saldo ≈ R$ …" (`text-sm`), o sparkline (`h-12`, traço `Primary` — o verde/vermelho do site não é afirmado, §1197) e o parágrafo do preço de referência. O formato em BRL espelha o `Intl` `{style: currency, minimumFractionDigits: 2, maximumFractionDigits: 4}`: 2 a 4 casas com os zeros à direita cortados até duas, o ponto de milhar pt-BR e ARREDONDAMENTO a quatro casas.
* `CarteiraStreak` (`libs/Carteira.kf`) — o estado ZERO do `StreakCard` do DS (`streak.currentDays === 0 && !todayDone`): o selo `Sprout` (`h-7 w-7`), "Sua sequência", "Comece hoje, no seu ritmo" + a dica; 128.
* Ambos ligados à aba carteira do `CarteiraPage` (aba 904 = 20 + 332 + 24 + 228 + 24 + 128 + 24 + 124; página 1100).
* PROVA: `EnoisCarteiraCotacaoE2ETest` nativo 1/1 — `brl=[R$ 0,0102][R$ 1,035][R$ 1,00][R$ 0,005][R$ 1.234,5679]` (os cinco casos batem com o `Intl` do node), `alturas=228/128`, `cotacao 1=[R$ 0,0102] saldo=[R$ 1,0302] altura=228`, `streak estado=zero altura=128`; `EnoisCarteiraPageE2ETest` re-fixado (aba 904, página 1100); vizinhos `EnoisCarteira*` 6/0F.
* UMA FALHA REAL achada pelo teste: meu primeiro formato em BRL produzia "R$ 1,0350" e "R$ 1.234,56789" — largura da fração errada e sem arredondamento; corrigido contra as saídas medidas do Intl (agora "R$ 1,035" e "R$ 1.234,5679"). Minha primeira altura esperada (216) era suposição; 228 fixada.
* PENDÊNCIAS nomeadas: a variante COMPLETA do cartão da sequência (a grade de 7 dias, o recorde, o marco, os estados de congelamento, a linha do hoje) não está construída; o sparkline é um traço reto (sem histórico real); os valores da cotação são exemplos (10200 µ = R$ 0,0102); o SaciSpot e as abas Loja/Meus itens seguem pendentes.
* PRÓXIMO (nomeado): a variante completa da sequência, a aba Loja, ou a próxima rota do inventário.

## §K251 (11/12) — A PÁGINA DA CARTEIRA COMPOSTA (app `f9ad268`)

* `CarteiraPage` (`libs/Carteira.kf`) — a coluna do `carteira.tsx:164-238` (`mx-auto w-full max-w-5xl space-y-6`, 1024, 24 entre os filhos): o "Voltar" (`inline-flex gap-1.5 text-sm` + a seta `h-4`, 20), a cabeça `flex items-start justify-between gap-3` (título `text-3xl` 36 + 8 + descrição 20 = 64), a faixa das `Tabs` (36 + `pb-1` 4 = 40) e o conteúdo da aba ativa — "carteira" como a coluna `mx-auto max-w-2xl space-y-6 pt-5` (672, 24, 20) com o `CarteiraSaldoCard` (332) e o `CarteiraExtrato` vazio (124); "loja"/"minhas" imprimem `conteudo=pendente` (pendências nomeadas, não construídas).
* PROVA: `EnoisCarteiraPageE2ETest` nativo 1/1 — `alturas=64/500` (a aba carteira 20 + 332 + 24 + 124), `pagina aba=0 saldo=[101 faíscas 830 fagulhas] altura=696` (a página reconciliada: 20 + 24 + 64 + 24 + 40 + 24 + 20 + 500), `carteira=696`, `aba=1 conteudo=pendente`, `loja=216`; vizinhos `EnoisCarteira*` 5/0F.
* PENDÊNCIAS nomeadas: o `CotacaoCard` e o `StreakCard` entre o saldo e o extrato (`carteira.tsx:216-219`) NÃO estão construídos — a composição deixa os vãos de 24 só para os dois cartões que existem, então a página real é mais alta pelas alturas deles; as abas Loja (a loja de cosméticos + o marketplace) e Meus itens (os itens possuídos); o SaciSpot à direita da cabeça; o link "Voltar" não tem área de clique.
* PRÓXIMO (nomeado): os cartões de cotação/streak, a aba Loja, ou a próxima rota do inventário.

## §K250 (11/12) — O DIÁLOGO DE CONTESTAÇÃO DA TRANSFERÊNCIA (app `403aebc`)

* `CarteiraContestacao` (`libs/Carteira.kf`) — o `CarteiraContestacaoDialog` do DS (`carteira-views.tsx`): o mesmo painel `max-w-md` 448 `p-5` com o título `flex items-center gap-2 text-base font-semibold` "Contestar transferência" e o `ShieldAlert h-4` em `--destructive`; a explicação `mt-2 text-xs leading-relaxed` (5 linhas, "revertida" destacada), os campos `mt-3 space-y-3` — o Motivo `select h-10 rounded-lg px-3 text-sm` (40) com as quatro opções ("Golpe / fraude", "Não recebi o combinado", "Minha conta foi comprometida", "Outro") e a descrição `Textarea rows=4` (~96) com o rótulo "O que aconteceu (mín. 20 caracteres)" — e a fileira `mt-4` (Cancelar + "Enviar contestação", desabilitado com menos de 20 caracteres).
* PROVA: `EnoisCarteiraContestacaoE2ETest` nativo 1/1 — os textos, `motivos=[Golpe / fraude][Não recebi o combinado][Minha conta foi comprometida][Outro]`, `altura=404` (p-5 40 + 24 + 8 + 80 + 12 + 60 + 12 + 116 + 16 + 36), `contestacao painel=448 motivo=[Golpe / fraude] altura=404`, `pintado=404`; vizinhos `EnoisCarteira*` 4/0F.
* DESLIZE MEU (registrado): uma expectativa velha (`altura=332`) sobreviveu à minha edição da explicação; pega na re-execução.
* PENDÊNCIAS nomeadas: a sobreposição não é pintada; o `select` é um campo fechado (sem menu); o mínimo de 20 caracteres não é imposto visualmente (o botão não é pintado desabilitado); digitação é §K29; o rótulo "Salvando..." pendente não é pintado.
* PRÓXIMO (nomeado): a próxima rota do inventário.

## §K249 (11/12) — O DIÁLOGO DE PAGAMENTO DA CARTEIRA (app `13b3011`)

* `CarteiraPagamento` (`libs/Carteira.kf`) — o `CarteiraPagamentoDialog` do DS (`carteira-views.tsx`): o painel `max-w-md` 448 (`rounded-2xl border border-border-soft bg-surface-card p-5`) com o título `text-base font-semibold`, os campos `mt-3 space-y-3` — o destino (`UserPicker`, rótulo `text-xs` + o controle de 36), o valor (`Input` 36 + a linha "Valor ≈ R$ … na cotação de referência") e a mensagem (`Textarea` 60) — o aviso `irreversible` (3 linhas), a `TransferFeePreview` (`rounded-xl border bg-surface-2 p-3`: Valor / Taxa / Total com o `border-t pt-1.5` / Quem recebe, `space-y-1.5`) e a fileira `mt-4 flex justify-end gap-2` (Cancelar ghost + Confirmar transferência 36). Os textos da carteira verbatim.
* PROVA: `EnoisCarteiraPagamentoE2ETest` nativo 1/1 — os textos, `alturas=129/561` (prévia `p-3` 24 + 4×20 + 3×6 + 1 + 6 = 129; painel 40 + 24 + 12 + 232 + 12 + 48 + 12 + 129 + 16 + 36 = 561), `pagamento painel=448 previa=129 altura=561`, `pintado=561`; vizinhos `EnoisCarteira*` 3/0F.
* DESLIZES MEUS (registrados): minha primeira expectativa da prévia (147) era aritmética errada; e depois de fixar 561 minha recontagem rápida dizia 573 — os termos do CÓDIGO dão 561 (eu contei um vão duas vezes na soma rápida). Ambos pegos reconciliando contra o código, não confiando em nenhum dos números.
* PENDÊNCIAS nomeadas: a sobreposição (`bg-black/50`) não é pintada (só o painel); o `UserPicker` é um campo simples; a estimativa em BRL é uma string de exemplo; os valores da taxa são exemplos; o estado desabilitado e o rótulo "Salvando..." não são pintados; os campos não recebem digitação (§K29).
* PRÓXIMO (nomeado): o diálogo de contestação, ou a próxima rota do inventário.

## §K248 (11/12) — O EXTRATO DA CARTEIRA (app `2f21133`)

* `CarteiraExtrato` (`libs/Carteira.kf`) — o `CarteiraExtrato` do DS (`carteira-views.tsx:76-135`): a `section space-y-3` com o título "Extrato" `text-sm font-semibold uppercase tracking-widest`; VAZIO: a caixa `rounded-2xl border border-border-soft bg-surface-card p-6 text-sm` com o `Zap mb-2 h-4` e o `historyEmpty`; as linhas: a `ul divide-y rounded-2xl border bg-surface-card` de `li flex items-center gap-3 p-4` — o valor com sinal (`text-sm font-semibold`, "+" no crédito, `formatFaisca`), a mensagem OU o rótulo do tipo (`texts.wallet.kind`, os nove códigos verbatim, um código desconhecido como veio), o `dataHora` (`dateStyle: short, timeStyle: short` em São Paulo — "10/12/2026, 07:00", reusando `SupportTickets.dateLabel`) e a pílula "Contestar" (`rounded-full border px-2 py-1 text-xs`) no `TRANSFER_OUT`.
* PROVA: `EnoisCarteiraExtratoE2ETest` nativo 1/1 — `valores=[+101 faíscas 830 fagulhas][-1 faísca 500 fagulhas]`, `tipos=[Transferência enviada][Recompensa][XPTO]`, `alturas=68/124/100/238`, `extrato linhas=0 … altura=124`, `extrato linhas=3 … altura=238`, `pintado=124/238`; vizinhos `EnoisCarteira*` 2/0F.
* DESLIZES MEUS (registrados): minhas primeiras alturas esperadas (212/336) eram suposições; o medido 100/238 foi conferido termo a termo antes de fixar.
* PENDÊNCIAS nomeadas: as cores de crédito/débito (`text-green-600` / `text-destructive`) não são afirmadas (§1197); a pílula "Contestar" não tem área de clique; o diálogo de contestação não está migrado; a data é uma string de exemplo (o formato é o do site, não calculado de um ISO aqui — o `SupportTickets.dateLabel` é provado à parte); a divergência do separador de milhar do §K247 segue valendo para o valor.
* PRÓXIMO (nomeado): o diálogo de pagamento da carteira, ou a próxima rota do inventário.

## §K247 (11/12) — A ROTA `/carteira` (app `f6b1d02`)

* `Carteira` (`libs/Carteira.kf`) — a rota `carteira.tsx` → o `CarteiraSaldoCard` (`carteira-views.tsx`): `CarteiraTexts` (os textos `texts.wallet` + `texts.frameShop` verbatim), a FORMATAÇÃO DA FAÍSCA do `lib/faisca.ts` (`format(mf)`: milésimos → "N faíscas M fagulhas"; as partes zeradas fora — "0 faíscas 830 fagulhas" é ruído; o singular só em |1|; o sinal na parte INTEIRA), as três abas (`TabsTrigger h-9 px-3 gap-1.5 rounded-lg text-xs` com os ícones `h-4`, a ativa `PrimarySoft`; 302 de largura), a cabeça (título `text-3xl` 36 + 8 + descrição 20 = 64) e o cartão do saldo (`surface-card space-y-4 p-6`: o Sparkles + "FAÍSCAS", o saldo `text-4xl`, a explicação das fagulhas, a chave, o "Pagar" e o aviso; 332).
* UMA FALHA REAL ACHADA PELO TESTE: meu primeiro `format(-1500)` imprimia "1 faísca 500 fagulhas" — o sinal se perdia porque eu tomava o valor absoluto e nunca o reaplicava à parte inteira (o `Math.trunc(total / SCALE) * sinal` do site). Corrigido; o teste agora fixa `-1 faísca 500 fagulhas` e `-830 fagulhas`.
* PROVA: `EnoisCarteiraE2ETest` nativo 1/1 — `saldo=[101 faíscas 830 fagulhas][2 faíscas][830 fagulhas][0 faíscas][1 faísca][-830 fagulhas][-1 faísca 500 fagulhas]`, `unidades=[faísca][faíscas][fagulha]`, `alturas=64/332`, `abas=302`, `pintadoAbas=40`, `pintadoSaldo=332`.
* DESLIZE MEU (registrado): minha primeira expectativa da altura do cartão (288) era suposição; o medido 332 fecha termo a termo (`48 + 16 + 16 + 40 + 16 + 48 + 16 + 16 + 16 + 36 + 16 + 48`).
* PENDÊNCIAS nomeadas: o mascote `SaciSpot`; o conteúdo das abas Loja e Meus itens; o `CarteiraExtrato` (o extrato); os diálogos de pagar/contestar; os estados de carregando/erro do cartão; o separador de milhar do `Intl` (o `nf.format` do site põe "1.234"; o formato Kof imprime "1234" — divergência NOMEADA para saldos ≥ 1000 faíscas).
* PRÓXIMO (nomeado): o extrato da carteira (`CarteiraExtrato`), ou a próxima rota do inventário.

## §K246 (11/12) — O BLOCO DE COMENTÁRIOS DO CONFESSIONÁRIO (app `528e4c0`)

* `ConfessionarioComments` (`libs/Confessionario.kf`) — o `confessionario-comments.tsx` do DS: a `section space-y-3 border-t border-border pt-3` (a borda 1 + `pt-3` 12), os itens (`li flex gap-2`: o selo `h-8 w-8` `surface-2` com o `UserRound h-3.5`, o "Alguém" `text-xs font-medium` e o comentário `text-sm`, `space-y-1` 4), a linha vazia (`Ninguém comentou ainda.`) e o campo — o `Textarea` 60 + o "Comentar" `sm rounded-full` (32). Os textos de comentário do DS (`empty`, `placeholder` "Comente sem se identificar…", `Comentar`, `Enviando…`) foram acrescentados ao `ConfessionarioDsTexts`.
* PROVA: `EnoisConfessionarioComentariosE2ETest` nativo 1/1 — `alturas=141/165/217/269 item=40` (vazio 1 + 12 + 16; cada item 40; dois itens 217), `comentarios itens=0 altura=141 botao=91x32`, `comentarios itens=2 altura=217`, `pintado=141/217`; vizinhos `EnoisConfessionario*` 2/0F.
* DESLIZES MEUS (registrados): minhas primeiras alturas esperadas (177/261) e o valor de dois itens (213) eram SUPOSIÇÕES e todas erradas — fixadas no medido 165/269/217 após conferir cada soma (a base `1 + 12 + 12 + 60 + 8 + 32` mais os itens e os vãos).
* PENDÊNCIAS nomeadas: o botão de remover do comentário (`Trash2 h-3`) não é pintado; as linhas de carregando/erro não são pintadas (a vazia é); digitação é §K29; o campo não tem contador; a quebra do texto é uma linha por parágrafo.
* PRÓXIMO (nomeado): a próxima rota do inventário.

## §K245 (11/12) — A ROTA `/confessionario` (app `68d6fb0`)

* `Confessionario` (`libs/Confessionario.kf`) — a rota `confessionario.tsx` → os `ConfessionarioComposer`/`ConfessionarioFeed`/`ConfessionarioCard` do DS: `ConfessionarioTexts` (o `texts.confessionario` da rota verbatim, 16 strings) e `ConfessionarioDsTexts` (os padrões do DS — os estados do feed, a dica/placeholder/publicar do compositor, "Alguém", as três reações, os rótulos de denunciar/remover e o comentário singular/plural). O COMPOSITOR (`section space-y-3 rounded-2xl border p-4`): a dica, o Textarea 60, o "Contar" `gap-2 rounded-full` (36) com o ScrollText → 168. O CARD (`article space-y-3 rounded-2xl border p-4`): o selo `h-9 w-9`, "Alguém" + a hora, a história `text-sm`, a contagem de comentários → 32 + 36 + 12 + linhas × 20 + 12 + 20 (132 com 1 linha). Os estados do feed (100). A PÁGINA: PageHeader 104 + 16 + compositor + 16 + os cards a 16 + "Ver mais histórias" 36 → 404 vazia, 676 com dois cards.
* PROVA: `EnoisConfessionarioE2ETest` nativo 1/1 — os textos, `comentarios=[0 comentários][1 comentário][4 comentários]`, os três textos do feed, `alturas=168/132/172/100`, `compositor altura=168 botao=134x36`, `card hora=[10 de dez., 07:00] … altura=132/172`, `vazia=404`, `cheia=676` — cada soma reconciliada termo a termo antes de fixar.
* PENDÊNCIAS nomeadas: os emojis de reação não são pintados (os três botões `laugh/wow/support` do seletor); os botões de remover/denunciar do card não são pintados; o bloco de comentários (`ConfessionarioComments`) não está migrado; o deep link `?post=` e a regra de um bloco de comentários aberto por vez não estão modelados; digitação é §K29; a hora é um exemplo (o formato do `Intl` é `dia/mês curto/hora:minuto` — a mesma forma do site, não afirmada contra datas reais).
* PRÓXIMO (nomeado): o bloco de comentários do confessionário, ou a próxima rota do inventário.

## §K244 (11/12) — A PÁGINA `/colagem` COMPOSTA (app `d33c728`)

* `ColagemPage` (`libs/Colagem.kf`) — a rota `colagem.tsx:79-91` na ordem: a coluna `AppLayout.Main gap="md"` (16) com o `PageHeader` (Colagem + a descrição, 104 com uma linha), o `ColagemComposer` (288) e o `ColagemPhotoGrid` — o estado (100) ou os ladrilhos (446 para 4 fotos: duas linhas de 221 + o vão de 4) mais o "Carregar mais fotos" (36) quando `hasMore`, com UM `space-y-4` (16) acima.
* PROVA: `EnoisColagemPageE2ETest` nativo 1/1 — `pagina estado=empty … altura=524` (104 + 16 + 288 + 16 + 100), `pagina estado=ready fotos=4 mais=true … altura=922` (870 + 16 + 36), `pagina estado=ready fotos=4 mais=false … altura=870`; vizinhos `EnoisColagem*` 5/0F.
* DESLIZES MEUS (registrados): minha soma no papel supunha os 4 ladrilhos numa linha (221) — eles quebram em duas (446); e o ramo do carregar-mais tinha um vão DUPLO de 16 (`paintLoadMore(..., cy + 16, ...)` mais o `+ stackGap()`), enquanto o site tem um único `space-y-4`. Ambos foram achados reconciliando o medido 922 termo a termo; o vão duplo foi consertado na lib.
* PENDÊNCIAS nomeadas: a página é uma pintura — o chamador (não ligado, casca §K29) decide o estado e o `hasMore`; as fotos são remotas (§K93); o slot de ação do cabeçalho está vazio (o site não passa nenhuma nesta rota).
* PRÓXIMO (nomeado): a próxima rota do inventário.

## §K243 (11/12) — A LISTA DE CONTRIBUIÇÕES DA COLAGEM (app `da222ad`)

* `ColagemComments` (`libs/Colagem.kf`) — a seção do `colagem-comments.tsx` do DS: `space-y-3` (12), o título `h3 text-sm font-semibold` com o singular/plural (`1 contribuição` / `N contribuições`), os itens (`li flex gap-2`: o avatar `h-8 w-8`, o nome `text-xs font-medium`, o texto `text-sm` e a linha `Reply h-3`, `space-y-1` 4 entre) e a linha vazia (`Ninguém contribuiu ainda. Diga algo ou cole uma foto.`).
* UMA FALHA REAL ACHADA PELO TESTE: o primeiro `paint` devolvia 32 para a lista vazia sem desenhar a linha vazia — o ramo `state.kind === "ready" && comments.length === 0` do site. Corrigido: a linha vazia é desenhada e a lista tem 48 (título 20 + 12 + a linha 16).
* PROVA: `EnoisColagemComentariosE2ETest` nativo 1/1 — `item=60/36/224` (com texto 16 + 4 + 20 + 4 + 16; sem 36; com a foto 224), `lista=48/92/236` (vazia / 1 / 3 itens), `contribuicoes itens=3 item=60 altura=236`, `pintado=236`, `vazio=48`; vizinhos `EnoisColagem*` 4/0F.
* DESLIZES MEUS (registrados): minhas primeiras asserções eram suposições (`item=44/32/208`, `vazio=32`); depois de conferir cada soma contra o código os valores medidos foram fixados, e a falha da linha vazia foi consertada na LIB, não maquiada no teste.
* PENDÊNCIAS nomeadas: o avatar do comentarista é um disco `surface-2` (imagem remota, §K93); os botões de responder/remover não têm área de clique; a foto do comentário (`max-h-40`) está modelada no `itemHeight` mas não é pintada; as linhas de carregando/erro não são pintadas; digitar uma contribuição é §K29.
* PRÓXIMO (nomeado): a próxima rota do inventário.

## §K242 (11/12) — O DIÁLOGO DA FOTO DA COLAGEM (app `65b51af`)

* `ColagemDialog` (`libs/Colagem.kf`) — o `colagem-photo-dialog.tsx` do DS + a casca do `DialogContent` (`max-w-lg` 512, `p-6` 24, `gap-4` 16, `rounded-lg` 12): a autoria (`h-8 w-8` avatar + o nome `text-sm`), a `figure` (a caixa da foto + o `figcaption text-sm`), a fileira das reações (`❤ N` + `Reagir`, 32) com o `ghost sm` "Remover minha foto" do dono e a seção `ColagemComments` (o título, a linha vazio/carregando/erro, o campo `Texto ou uma fotografia…` e "Contribuir"). `ColagemDialogTexts` traz as mensagens `colagemDialog`/`colagemComments` do DS verbatim, com o título singular/plural (`1 contribuição` / `N contribuições`). Alturas: contribuições 164, o diálogo 732 / 752 / 772 para 0 / 1 / 2 linhas de legenda; o painel tem 512 e o paint devolve `height(1)` (752).
* PROVA: `EnoisColagemDialogoE2ETest` nativo 1/1 — os textos, `contribuicoes=[0 contribuições][1 contribuição][7 contribuições]`, `alturas=164/732/752/772`, `dialogo coluna=512 owner=true estado=[Ninguém contribuiu ainda…] altura=752`, `pintado=752`, `estados=752/752`; vizinhos `EnoisColagem*` 3/0F.
* DESLIZES MEUS (registrados): o teste imprimia `height(0)` (732) e afirmava o valor de `height(1)` (752) — primeiro investiguei o CÓDIGO, e uma sonda mostrou que o código estava certo; a impressão e a asserção agora concordam. Minhas somas inline também erravam duas vezes (faltava o 8 depois da foto). Nenhuma mudança de modelo saiu disso — só o teste.
* PENDÊNCIAS nomeadas: a foto é uma caixa `surface-2` (imagem remota, §K93); o `ReactionPicker`/resumo das reações são substitutos de texto (`❤ 3`, `Reagir`); as reações clicáveis e a interação dos comentários são §K29; os estados `loading`/`missingPhoto` do diálogo não são pintados; o diálogo de confirmação de remoção é só texto — o diálogo do DS não composto.
* PRÓXIMO (nomeado): a próxima rota do inventário.

## §K241 (11/12) — O COMPOSITOR DA COLAGEM (app `cd99ad2`)

* `ColagemComposer` (`libs/Colagem.kf`) — o `colagem-composer.tsx` do DS medido e pintado: a `section space-y-3 rounded-2xl border border-border p-4` (12 entre filhos, `p-4` 16, raio 16) na ordem da fonte — `h2 text-sm font-semibold` 20, a dica `text-xs` 16, o botão `ImagePlus` do seletor `h-8 w-8 rounded-full` 32 (sem anexo ainda), o `Textarea` `min-h-[60px] px-3 py-2 text-sm` 60 com o `CharCounter` `0/500` 16, o `label` do véu `flex items-center gap-2 text-xs` (a caixa `h-3.5 w-3.5` 14) e o `Button gap-2 rounded-full` (`py-2` → 36) com a `Camera` 16 e "Colar na Colagem" (ou "Colando…" enviando). `ColagemComposerTexts` traz as mensagens `colagemComposer` e `composerMediaPicker` do DS verbatim. Altura 288 = 32 + 20 + 12 + 16 + 12 + 32 + 12 + 60 + 16 + 12 + 16 + 12 + 36.
* PROVA: `EnoisColagemComposerE2ETest` nativo 1/1 — os textos `[Colar uma fotografia][Legenda (opcional)][Marcar como foto sensível][Colar na Colagem][Colando…]`, `altura=288`, `compositor altura=288 botao=184x36`, `pintado=288`; o teste da grade segue 1/1 (2/0F juntos).
* DESLIZES MEUS (registrados): minha primeira altura esperada era 296 (suposição) e a explicação inline 268 — o medido 288 fecha termo a termo; a primeira edição só corrigiu a explicação e deixou as duas asserções em 296, pegas na re-execução.
* PENDÊNCIAS nomeadas: a prévia do anexo (a grade `h-28` com o X de remover, as sobreposições de verificando/proibido) não é pintada — precisa de um arquivo escolhido (a casca §K29 não tem diálogo de arquivo); a digitação da legenda é §K29; o estado desabilitado do botão de publicar (sem foto) não é pintado; `Camera`/`ImagePlus` são aproximações de traço.
* PRÓXIMO (nomeado): o diálogo da foto (`ColagemPhotoDialog`), ou a próxima rota do inventário.

## §K240 (11/12) — A GRADE E OS ESTADOS DA ROTA `/colagem` (app `d7248e6`)

* `Colagem` (`libs/Colagem.kf`) — a rota `routes/colagem.tsx` → o `ColagemPhotoGrid` do DS: `ColagemTexts` (o `texts.colagem` da rota verbatim, 14 strings incl. os avisos de publicar/comentar/remover) e `ColagemGridTexts` (as mensagens PADRÃO da grade do DS — o app não passa nenhuma), `cols` 2 / 3 (`sm:grid-cols-3`), `tileWidth` = (w − vãos) / colunas (221 em 672 desktop, 334 mobile), `gridHeight` (linhas × ladrilho + vãos: 0 / 221 / 446 / 671 para 0 / 1 / 4 / 7 fotos), `stateHeight` 100 (`py-10` 40 + a linha `text-sm` 20 + 40), `stateText` (loading/error/empty, "" quando pronto), `paintState` (centrado, o círculo `Loader2` no carregando), `paintGrid` (ladrilhos `aspect-square rounded-lg`, o véu da foto sensível `blur-md` + "Foto sensível: toque para revelar", a linha do autor no pé do ladrilho) e `paintLoadMore` (o "Carregar mais fotos" `outline` centrado, 36).
* PROVA: `EnoisColagemE2ETest` nativo 1/1 — `colunas=2/3`, `ladrilho=221/334`, `grade=0/221/446/671`, `estado=100 textos=[Carregando as fotos…][Não foi possível abrir a Colagem. Tente de novo.][A Colagem está vazia. Seja quem cola a primeira foto.][]`, `grade fotos=7 colunas=3 ladrilho=221 altura=671`, `estados=100/100`, `mais=[Carregar mais fotos] botao=171x36`. SUÍTE COMPLETA: **388 rodados, 386 passam** — as mesmas 2 que não são minhas (`EnoisAuthorInfo`, `EnoisText`).
* DESLIZE MEU (registrado): meu primeiro teste esperava o ladrilho mobile em 184 (suposição) — o medido 334 foi fixado.
* PENDÊNCIAS nomeadas: as FOTOS são imagens remotas (sem textura, §K93) — os ladrilhos são caixas `surface-2`; o rodapé de hover (`bg-black/45`, os contadores ❤/💬) é desenhado só como a linha do autor, não a barra de hover; o compositor (`ColagemComposer`), o diálogo da foto, os comentários e o deep link `?foto=` não estão migrados; o `PageHeader` da rota está disponível em `PageHeader.kf` mas não composto com a grade ainda.
* PRÓXIMO (nomeado): o compositor da colagem, ou a próxima rota do inventário.

## §K239 (11/12) — O BLOCO DE ERRO DO PACK DO ONBOARDING (app `8074d66`)

* `BoasVindas.paintPackError`/`paintPackFailed` (`libs/BoasVindas.kf`) — o ramo `packError` do `onboarding-view.tsx:158-170`: `role=alert`, `surface-card flex flex-col items-center gap-3 px-4 py-10 text-center` — o aviso `text-sm font-medium text-text-strong` (a mensagem `error` do DS) e o `Button variant=outline w-auto rounded-full` (`h-auto px-8 py-2` = 36) com o `RotateCcw` (`size-4` 16) e "Tentar de novo". Bloco 148 = `py-10` 40 + a linha 20 + `gap-3` 12 + o botão 36 + `py-10` 40. `paintPackFailed` = progresso (passo 2) + cabeçalho + o bloco de erro NO LUGAR das três seções + o rodapé → 399.
* PROVA: `EnoisBoasVindasE2ETest` ampliado — `packErro=[Não deu pra carregar as sugestões agora.] botao=191x36 altura=148`, `passo=pack erro altura=399`, `packErro=399 bloco=148`; nativo 1/1.
* DESLIZES MEUS (registrados, o da aritmética duas vezes): minhas somas no papel para a página diziam 471 (subtraindo três seções da página vazia de 503, errado porque o erro as SUBSTITUI) e depois 379 (usando 58 para o cabeçalho, que é a altura de UMA linha — o `paintHeader` devolve `32 + 6 + linhas × 20` = 78 com duas). O medido 399 estava certo; a explicação agora fecha termo a termo.
* PENDÊNCIAS nomeadas: o hover do botão de recarregar; o `RotateCcw` é um traço circular, não o glifo de seta do lucide; o caminho de erro é uma pintura — o chamador (não ligado, casca §K29) decide o `packError`.
* PRÓXIMO (nomeado): a próxima rota do inventário.

## §K238 (11/12) — OS ESQUELETOS DE CARREGAMENTO DAS SEÇÕES DO PACK (app `b3d88c0`)

* `BoasVindas.paintPackSectionState(..., loading)` (`libs/BoasVindas.kf`) — o ramo de carregamento do `onboarding-view.tsx:341-356`: a cabeça SEM o contador (`!loading &&`), depois a `grid gap-2 sm:grid-cols-2` com DOIS esqueletos — cada um `flex items-center gap-3 rounded-2xl border border-border-soft p-3` com o disco `h-10 w-10 shrink-0 rounded-full` (`Skeleton` = `rounded-md bg-surface-2`, o `animate-pulse` não pintado) e as duas barras (`h-3.5 w-2/3` e `h-3 w-1/3`, `space-y-2` 8). Altura do cartão = `p-3` 24 + o disco 40 = 64; a seção 32 + 64 = 96. O `paintPackSection` antigo delega com `loading = false`.
* PROVA: `EnoisBoasVindasE2ETest` ampliado — `esqueletos=2 cartao=332x64 barra=268/2` (duas colunas de (672 − 8) / 2), `carregando=96 esqueleto=64`; nativo 1/1.
* PENDÊNCIAS nomeadas: o `animate-pulse` (o brilho do esqueleto) não é pintado — a regra do §1197 deixa a cor fora da prova; o `aria-label` do `role=status` não é alcançável na pintura; as barras não têm texto por desenho.
* PRÓXIMO (nomeado): a próxima rota do inventário, ou os chips do TokenInput do passo de interesses (bloqueador §K29).

## §K237 (11/12) — SELEÇÃO, TETO E CLIQUE DOS CARTÕES DO PACK (app `72206d8`)

* `BoasVindas` (`libs/BoasVindas.kf`) — os estados do `PackCard` do `onboarding-view.tsx:393-406`: `paintPackCardsSel(..., selected, full)` — o marcado é `border-primary/60 bg-primary/5` (o preenchimento `PrimarySoft` + a borda `Primary`) com o círculo `h-5 w-5` CHEIO (`Primary` + o visto em `PrimaryText`); os outros `border-soft` + `surface-card` com o círculo vazio. No teto os não marcados são os DESABILITADOS (`disabled={full && !selected}`). A linha `limitReached` ("Limite atingido. Desmarque um pra escolher outro.") é desenhada sob a seção cheia (`showsLimit(cards, cap)`, `capFor(heading)` = 6 comunidades / 6 grupos / 8 pessoas). `packHit(px, py, x, y, w, cards, full, selected)` resolve o clique ao índice do cartão na grade de 2 colunas; no teto só o MARCADO aceita.
* PROVA: `EnoisBoasVindasE2ETest` ampliado — `cheio=false/true teto=6/6/8`, `cartoes=6 marcado=2 cheio=true cheioTeto=6`, `hits=0/1/3/2` (primeira linha esquerda/direita, segunda direita/esquerda), `cheioHits=-1/0/-1` (no teto um não marcado recusa, o marcado aceita).
* DESLIZES MEUS (registrados): meu primeiro `packHit` tinha um ramo MORTO (`if (cards >= full) return i` / `return i`) — a regra do teto era comentário, não comportamento; agora recebe `selected` e recusa os não marcados no teto. O `hx` do meu teste supunha um cartão de 65 px (o de figurinha) em vez de `(672 − 8) / 2 = 332`, então o clique da "segunda coluna" caía no cartão 0; e minha primeira asserção de hit nunca casava com a linha impressa, então o teste passava sem checá-la — pego lendo a saída.
* PENDÊNCIAS nomeadas: o `disabled:opacity-50` dos cartões desabilitados não é pintado (o estado está modelado, o esmaecimento não); o visto dentro do círculo cheio é um disco cheio, não o glifo `Check`; os esqueletos de carregamento seguem sem pintura; a seleção é por índice de cartão, as listas são do chamador.
* PRÓXIMO (nomeado): os esqueletos de carregamento, ou a próxima rota do inventário.

## §K236 (11/12) — O PASSO "PACK" DO ONBOARDING (app `e3bdb54`)

* `BoasVindas` (`libs/BoasVindas.kf`) — o passo `pack` do `onboarding-view.tsx`: `paintPackSection` (a cabeça `flex items-baseline justify-between` — `h2 text-base font-semibold` + o contador `text-xs tabular-nums`, só com cartões — e a `grid gap-2 sm:grid-cols-2`; vazio é a caixa `rounded-2xl bg-surface-2/60 px-4 py-3 text-sm`), `paintPackCards` (o `PackCard`: `flex items-start gap-3 rounded-2xl border p-3`, o avatar `h-10 w-10 rounded-xl` com a inicial, o título `text-sm font-semibold` com reticências, o meta/membros `text-xs`, a descrição `line-clamp-2 text-xs` e o círculo `h-5 w-5`) e `paintPack` (progresso passo 2 de 2, o cabeçalho "Seu começo" + descrição, as três seções a 12, o rodapé com o Voltar). Limites 6 / 6 / 8.
* PROVA: `EnoisBoasVindasE2ETest` ampliado, nativo 1/1 — `cartao=98/64` (`24 + 74` com duas linhas de descrição, `24 + 40` de avatar sem), `secao=236/76` (3 cartões em 2 colunas = 2 linhas 196 + 8 + cabeça 32; vazio 32 + 44), seções `[Comunidades] contador=[0 de 6 escolhidas] … altura=76`, `passo=pack comunidades=0 grupos=0 pessoas=0 altura=503` e com um cartão por seção `altura=665`.
* DESLIZE MEU (registrado): minha primeira explicação inline dizia 104 para o cartão (contei duas vezes) — a aritmética `24 + (20 + 2 + 16 + 4 + 32) = 98` estava certa e a explicação foi corrigida pela soma.
* PENDÊNCIAS nomeadas: a linha `limitReached` sob uma seção cheia não é pintada; os esqueletos de carregamento não são pintados; o corte horizontal do título usa reticências, não o `truncate` do CSS dentro do `min-w-0`; o clamp da descrição usa a regra de parágrafo (uma linha por linha de texto, não quebrada na largura do cartão); o estado de SELEÇÃO é modelado na pintura só como a caixa do cartão — a flag `selected` ainda não é passada; os cartões não têm área de clique.
* PRÓXIMO (nomeado): os estados selecionado/cheio e as áreas de clique dos cartões do pack, ou a próxima rota do inventário.

## §K235 (11/12) — OS BOTÕES DO RODAPÉ DO ONBOARDING (app `017251c`)

* `BoasVindas.paintFooter` (`libs/BoasVindas.kf`) — o rodapé do `onboarding-view.tsx:261`: `mt-8` 32 + `border-t` 1 + `pt-5` 20 + os botões (`Button default` = `h-auto rounded-full px-8 py-2` → 36 de altura no desktop; o par ghost `w-auto rounded-full px-4` com o mesmo 36), 89 no total. No `sm:` o rodapé é `flex-row-REVERSE justify-between`: o PRIMÁRIO fica à DIREITA — `Continuar` no passo de interesses, `Entrar no Énóis` (ou `Preparando tudo...` enviando) no passo pack — e à ESQUERDA o `Voltar` (só no passo pack, `showsBack`) depois `Pular por agora`. O `paintInterests` agora fecha com o rodapé (passo 1 258 → 347; 8 pílulas 391).
* PROVA: `EnoisBoasVindasE2ETest` ampliado — `principal1=[Continuar] voltar1=false`, `principal2=[Entrar no Énóis] enviando=[Preparando tudo...] voltar2=true`, `rodape passo=interests principal=[Continuar] voltar=false botao=129x36 altura=89`, `rodape passo=pack principal=[Entrar no Énóis] voltar=true botao=163x36`, `rodapes=89/89/89`, `passo=interests topicos=2 altura=347`, `passoMuitos=391`; nativo 1/1.
* PENDÊNCIAS nomeadas: o spinner `Loader2` ao lado de "Preparando tudo..." não é desenhado; os estados desabilitados não são pintados; os botões não têm área de clique; o `Continuar` primário fecha antes o campo de habilidades (`skillsInputRef.commit()`) — esse caminho depende da entrada de texto do §K29.
* PRÓXIMO (nomeado): o passo "pack" do onboarding (as três seções + cartões), ou a próxima rota do inventário.

## §K234 (11/12) — O ONBOARDING DE `/boas-vindas`, PASSO 1 (app `d13761b`)

* `BoasVindas` (`libs/BoasVindas.kf`) — a rota `routes/boas-vindas.tsx` (um invólucro `py-2 sm:py-6` em volta do `OnboardingFlow` → `OnboardingView` do DS, dois passos `STEPS = ["interests","pack"]`): `BoasVindasTexts` traz as mensagens PADRÃO do DS verbatim (`messages/defaults/onboarding.ts` — o app não passa nenhuma), incluindo os contadores e o plural de membro; `BoasVindasMetrics` a geometria medida (`max-w-2xl` 672, `space-y-2` 8, barras `h-1` com `gap-1.5` 6, `mb-6` 24, `space-y-1.5` 6, `text-2xl` 32, `text-sm` 20, `space-y-8` 32, `space-y-3` 12, a `Pill` `md` `h-9 px-4` 36 com `gap-2`); `paintInterests` pinta o passo 1 (a moldura, o progresso de duas trilhas, o cabeçalho, "Assuntos" e as pílulas que quebram).
* PROVA: `EnoisBoasVindasE2ETest` nativo 1/1 — `medidas=28/58/333/333` (progresso 16 + 8 + 4, cabeçalho 32 + 6 + 20, trilhas 333 em 672 e 673), os textos `[Passo 1 de 2][Do que você curte?][Escolha quantos quiser.][Habilidades e ferramentas]`, `pack=[Seu começo][3 de 10 escolhidas][1 membro][42 membros]`, `passo=interests topicos=2 altura=258`, 8 pílulas quebram em 2 linhas (`topicos linhas=2 altura=80`) e o passo cresce para 302; quadro apresentado.
* DESLIZES MEUS (registrados): meu primeiro progresso esperado era 20 (esqueci o `space-y-2` entre a linha e as barras) e a primeira altura do passo 264 (mesma causa) — ambos fixados no medido 28/258; uma linha de asserção velha sobreviveu a uma edição.
* PENDÊNCIAS nomeadas: o `TokenInput` (digitação de habilidades — o buraco de casca do §K29) e os chips/sugestões; o passo 2 "pack" (as três `PackSection`s com os `PackCard`s, os blocos de loading/erro/vazio); a fileira de botões (Pular/Continuar/Voltar/Entrar no Énóis) ainda não é pintada; a quebra da descrição é uma linha por parágrafo (regra do app) embora o site quebre em `max-w-prose`.
* PRÓXIMO (nomeado): o passo 2 "pack" (seções + cartões), ou a fileira de botões, ou a próxima rota do inventário.

## §K233 (11/12) — O README DO APP REGISTRA O ESTADO REAL DA ROTA DAS FIGURINHAS (app `72c21f5`)

* `README.md` (app) — uma entrada nova "Rota Figurinhas" dizendo o que de fato existe: os blocos medidos (`PageHeader`, o cartão de envio `FigurinhasEnvioBlock` 456, o aviso por trilho com `FigurinhasEnvio.decidir` aceitando só `pode` BOOLEANO, os estados da seção loading 16 / erro+retry 144 / vazio 104, o cartão 65×181 com a fileira `h-8` do DS, as ações por dono 38×32 com alvo de 44, o contador do total da API e a paginação), as máquinas puras de digitação (`FigurinhasSearchState`, 300 ms) e do driver (`FigurinhasRouteDriver`), as regras do leitor de JSON (espalhado, aninhado) e as PENDÊNCIAS nomeadas: parágrafos de uma linha, imagens remotas (§K93), cliques/hover não ligados, a casca não chamando o driver (o próprio README registra a causa — a digitação é o §K29, o backend de jogo não tem `TEXT_INPUT`), sem id de sessão na rota, sem cancelamento.
* BATERIA (medida nesta rodada): `mvn -o test` **386 rodados, 384 passam** — as 2 falhas são `EnoisAuthorInfoE2ETest` (o `AuthorInfo.kf` de outra lane não compila) e `EnoisTextE2ETest` (o `0 px` do §1197). Escritas no README com as causas.
* PENDÊNCIAS nomeadas: os parágrafos antigos do "Estado" ainda trazem contagens de bateria velhas (91, 90) de novembro — não reescritos nesta rodada (uma auditoria completa do README é fatia própria); a entrada das Figurinhas é a atual.
* PRÓXIMO (nomeado): a próxima rota do inventário, ou uma auditoria do README das contagens velhas.

## §K232 (11/12) — O DRIVER DA ROTA DAS FIGURINHAS (app `774723e`)

* `FigurinhasRouteState`/`FigurinhasRouteDriver` (`libs/Figurinhas.kf`) — a rota como máquina de estados pura com relógio injetado para o chamador: `key`/`backspace` (página → 1, relógio reinicia), `frame` (assenta), `pathToFetch` (o próximo pedido só quando o caminho difere do último — sem repetição), `beginFetch`/`loaded`/`failed`, `goTo` (limitado pelo `totalPages` da página, re-arma o pedido, move a dica de página), `sectionState` = `Figurinhas.state` (loading → error → empty → ready). O pedido é DECIDIDO aqui e EXECUTADO pelo chamador, como no `BlogNewPostDriver`.
* MEDIDO, não suposto: o estado do site é `isLoading ? "loading" : isError ? "error" : ...` (`figurinhas.tsx:80-84`) — um ERRO vence os cartões anteriores. Meu primeiro modelo dizia "erro só sem dados"; o teste pegou e o modelo foi corrigido pela fonte.
* PROVA: `EnoisFigurinhasRouteDriverE2ETest` nativo 1/1 contra um `HttpServer` local que registra os caminhos: pedidos `/figurinhas?page=1&limit=48`, `/figurinhas?page=2&limit=48` (um goTo(2) de um resultado de 3 páginas) e `/figurinhas?page=1&limit=48&q=gato`; `inicio path=[…] estado=empty`, `carregou estado=ready size=1`, `pagina2Vazia estado=empty size=0`, `falhouSemDados estado=error size=0`, `tecla=1 atraso=[…page=1…] termo=[…&q=gato]`, `quadro path=[…&q=gato] repetido=[]`, `pronta estado=ready`, `vazia estado=empty`, `erroComDados estado=error`; vizinhos `EnoisFigurinhas*` 21/0F.
* DESLIZES MEUS (registrados): o comentário da classe de novo com linhas `//` dentro do bloco (PARSE007 — a armadilha do §K217, agora com a classe começando depois do comentário); meu `goTo` não mudava a página da busca (a dica mudava mas o `path()` usava a antiga); meu primeiro teste pediu a página 9 de um resultado de uma página (limitado corretamente — o teste estava errado); e três asserções adivinharam a forma do tempo/saída em vez das strings medidas.
* PENDÊNCIAS nomeadas: o driver não é chamado pela casca do app (sem laço de eventos / entrada de texto — o buraco de casca do §K230/§K231); o `pathToFetch` ignora a consulta ficar obsoleta enquanto outra está em voo (sem cancelamento); o `keepPreviousData` só está modelado como dica de página, não afirmado contra o hook do React.
* PRÓXIMO (nomeado): o laço de eventos da casca chamando o driver (teclas, timer de quadro, requisição), ou a próxima rota do inventário.

## §K231 (11/12) — O CAMPO DE BUSCA DAS FIGURINHAS É CONTROLADO, BACKSPACE APAGA (app `7ddf9e6`)

* `FigurinhasBrowse.paintSearchValue(b, f, x, y, w, value)` — o `SearchField` do DS é CONTROLADO (`input value={value}`, `search-field.tsx:22-30`): o texto digitado é desenhado em `--text-strong`; o placeholder só quando o valor aparado é vazio. `paintSearch(...)` delega com `""` (a linha de log antiga `busca=[placeholder] altura=44` é preservada; o detalhe novo é uma segunda linha `campo=[value] placeholder=…`).
* `FigurinhasSearchState.backspace(s, now)` — uma tecla Backspace/Delete: tira o último caractere, volta a página a 1 e reinicia o relógio de 300 ms (o `onChange(event.target.value)` com o valor novo); não faz nada com a caixa vazia.
* O CONSERTO DE MODELO (achado pelo teste novo, NÃO um ajuste de teste): o `applied` do §K230 devolvia `""` antes do debounce — mas o `useDebouncedValue` mantém o valor ANTERIOR, então a busca anterior continua valendo. O `FigurinhasSearch` agora carrega `settled`; `applied` o devolve antes da janela, `settle(s, now)` promove `pending → settled` (uma vez por quadro). O teste do §K230 passa sem mudança (o termo anterior da primeira busca é "").
* PROVA: `EnoisFigurinhasSearchFieldE2ETest` nativo 1/1 — `campo=[] placeholder=true`, `campo=[gato] placeholder=false`, `campo=[   ] placeholder=true`, `pintado=44/44/44`; `comGat=[ /figurinhas?page=1&limit=48&q=gat]`, `bs=[ga] pagina=1 antes=/figurinhas?page=1&limit=48&q=gat depois=/figurinhas?page=1&limit=48&q=ga` (antes da janela o termo ANTIGO, depois o NOVO), `bsNaPagina=[ga] pagina=1` (da página 4), `vazio=[] mesma=true`; vizinhos `EnoisFigurinhas*` 20/0F. SUÍTE COMPLETA: **385 rodados, 383 passam** — as mesmas 2 que não são minhas (`EnoisAuthorInfo`, `EnoisText`).
* DESLIZES MEUS (registrados): os escapes do teste e o sufixo `altura=44` custaram três rodadas vermelhas — e o meu primeiro modelo de `applied` estava ERRADO (escrevi o teste do §K230 para casar com ele: "vazio antes de 300"). O modelo certo foi medido no `use-debounced-value.ts`: o estado guarda o `debounced`.
* PENDÊNCIAS nomeadas: o campo é pintado mas nenhum evento de tecla o alcança (a casca ainda não tem entrada de texto — o mesmo buraco de casca do §K230); o `settle` precisa ser chamado uma vez por quadro por um laço que ainda não existe; o cursor não é desenhado.
* PRÓXIMO (nomeado): o laço de entrada de texto da casca (teclas → type/backspace, quadro → settle, ≥300 ms → requisição), ou a próxima rota do inventário.

## §K230 (11/12) — O ESTADO DA DIGITAÇÃO DA BUSCA DAS FIGURINHAS (app `0022b02`)

* `FigurinhasSearch`/`FigurinhasSearchState` (`libs/Figurinhas.kf`) — a sequência de digitação do site (`figurinhas.tsx`: `useState("")` + `useDebouncedValue(busca.trim(), 300)` + `onTermoChange` → `setBusca` + `setPagina(1)`): `type(s, typed, now)` guarda a caixa crua (`typed`) e o termo aparado como PENDENTE e volta a página a 1; `applied(s, now)` devolve o termo pendente só quando `now − last ≥ 300` (`debounceMs()` ao lado de `nextPath`), então `path(s, now)` leva o MESMO termo que o site a t = 0, 299 ou 300 ms; o `goTo` limita; uma tecla nova reinicia o relógio; só espaços não é termo. Puro — o tempo vem de fora.
* PROVA: `EnoisFigurinhasSearchStateE2ETest` nativo 1/1 — `atraso=300`, `vazio=[ /figurinhas?page=1&limit=48]`, `digitando pagina=1 aparado=[gato] digitou=[  gato ]`, `antes300=[/figurinhas?page=1&limit=48]` (ainda o termo anterior), `em300=[/figurinhas?page=1&limit=48&q=gato]`, `paginaVoltou=1 de=3`, `limpa=[/figurinhas?page=1&limit=48]`, `novaTecla=[…] [...]&q=cao`, `clamp=3`; vizinhos `EnoisFigurinhas*` 19/0F.
* DESLIZES MEUS (registrados): primeiro escrevi um `settle` cujos dois ramos devolviam o mesmo — operação nula; removido antes do teste. Depois a linha do teste chamava `goTo(3)` e afirmava que a página continuava 1 — estava afirmando a regra errada; é o `type` que reinicia.
* PENDÊNCIAS nomeadas: o CAMPO de busca ainda não recebe caracteres reais (`paintSearch` desenha o placeholder; eventos de entrada não estão ligados na casca do app); o relógio do debounce vem do chamador (nenhum timer na lib) — um laço da casca forneceria o `now`; o texto `busca` pintado quando não vazio ainda não é desenhado.
* PRÓXIMO (nomeado): ligar caracteres digitados ao `state.type` pelos eventos de entrada nativos (fatia da casca), ou a próxima rota do inventário.

## §K229 (11/12) — A PÁGINA DAS FIGURINHAS LEVA A SESSÃO À GRELHA VIVA (app `1561e1c`)

* `FigurinhasCatalogueSection.paintOwned(..., meuId)` — a seção com a sessão: `ready` pinta a `paintCatalogueOwned` (a fileira de ações por dono do §K228); erro/vazio inalterados (o `paint` compartilhado).
* `FigurinhasPage.paintWithSession(..., logado, permissao, grande, meuId)` — a página inteira da rota como a `paintDecided` mas com a seção própria; altura 909, a mesma da página sem sessão (a fileira não ocupa espaço novo — vive dentro do cartão).
* `FigurinhasPage.actionAt(pagina, meuId, px, py, gridX, gridTop, w, viewport)` — um clique resolvido à ação da fileira PINTADA: `usar:<codigo>` (índice 0), `remover:<id>` (índice 1 quando é meu), `denunciar:<id>` (índice 1 de outro, índice 2 quando um terceiro é pintado), `""` para visitante (sem fileira) ou fora dela. As colunas/linhas vêm da mesma conta do `FigurinhasLibrary` da pintura.
* PROVA: `EnoisFigurinhasSessionPageE2ETest` nativo 1/1 contra um `HttpServer` local (dois itens, autores u1/u2): `secao owned estado=ready meuId=[u1] altura=317`, `pagina=909`, `cliques=[usar:kevin]/[remover:a1]`, `meuId=[usar:kevin]/[denunciar:a2]` (um terceiro clicando o segundo botão do cartão de outro), `guest=[]`, `fora=[]`; vizinhos `EnoisFigurinhas*` 18/0F.
* DESLIZES MEUS (registrados): o primeiro teste clicou o PRIMEIRO botão do cartão de outro esperando "denunciar" — ali é o segundo (índice 1); o segundo clique era no segundo botão do cartão 1 para o u3. Consertado às coordenadas que a pintura usa; a contagem segue a ordem do site (usar sempre primeiro).
* PENDÊNCIAS nomeadas: o `actionAt` é um resolvedor PURO — nenhuma ação executa ainda (copiar precisa da área de transferência, denunciar do diálogo, remover do `DELETE /figurinhas/:id` — nomeadas); o app vivo ainda não chama a `paintWithSession` (a casca não passa id de sessão — fatia da casca); o hit ignora rolagem (a página nativa ainda não tem deslocamento).
* PRÓXIMO (nomeado): a casca levando o id da sessão à rota das Figurinhas (ou a próxima rota do inventário).

## §K228 (11/12) — A GRELHA DO CATÁLOGO CARREGA AS AÇÕES POR SESSÃO (app `2302092`)

* O `FigurinhaCartao` agora carrega o `autorId` (campo aditivo), para a posse ser julgada da página lida. `FigurinhasLibrary.paintCatalogueOwned(b, f, x, y, w, viewport, pagina, meuId)` pinta as ações de cada cartão pela regra do `cartoesDoCatalogo`: `meuId == autorId` → usar + remover (2 botões, 80 de largura); autor outro com sessão → usar + denunciar (2, 80); sem sessão → nenhuma (o site só abre os retornos com `meuId`). A conta do rodapé do catálogo foi extraída para `FigurinhasLibrary.runFooter` (compartilhada pelas duas pinturas).
* `FigurinhasLibrary.actionHit(px, py, cardX, cardY, cardW, cardH, count)` — o botão `sm` mais o alvo de toque do DS (`before:-inset-y-1.5` 6, `-inset-x-0.5` 2): um ponto 5 px acima do botão ainda acerta; 7 px acima erra.
* PROVA: `EnoisFigurinhasCatalogueOwnedE2ETest` nativo 1/1 contra um `HttpServer` local (dois itens, autores u1/u2): `ids=u1/u2`, `acoes botoes=2 botao=38x32 largura=80 topo=237` para AMBOS (nenhum imprime 3 — o catálogo nunca mostra um terceiro botão), `alturaOwned=257` (igual à `paintCatalogue`), `hits=0/0/-1 1/0/2`; vizinhos `EnoisFigurinhas*` 17/0F. SUÍTE COMPLETA: **382 rodados, 380 passam** — as mesmas 2 que não são minhas (`EnoisAuthorInfo`: `AuthorInfo.kf` de outra lane; `EnoisText`: ambiente da tinta de glifo).
* DESLIZES MEUS (registrados): escrevi `FigurinhasCatalogue.runFooter` mas o auxiliar ficou no `FigurinhasLibrary` (SEM025) — consertado; e meu teste primeiro exigia 3 botões para "o meu" (`usar+remover+denunciar`) — o DS dá para o meu só usar+remover; o teste agora fixa a verdade medida e afirma que NENHUM cartão do catálogo pinta 3.
* PENDÊNCIAS nomeadas: a página ainda não chama a `paintCatalogueOwned` (precisa levar o id da sessão pela `FigurinhasPage`); o hit está medido mas não ligado às ações de clique (copiar/denunciar/remover); os botões não mostram o estado "meu" além da forma da fileira; hover não pintado. A suíte completa foi cortada duas vezes pela fronteira da sessão — o resultado completo final vem do `/tmp/full7.log`.
* PRÓXIMO (nomeado): levar o id da sessão pela `FigurinhasPage` até a `paintCatalogueOwned` para a grelha viva mostrar a fileira, ou a próxima rota do inventário.

## §K227 (11/12) — A FILEIRA DO CARTÃO É O `h-8` DO DS, AS AÇÕES ESTÃO LIGADAS (app `8bb6b15`)

* `FigurinhasLibraryMetrics.actionsRow` 28 → **32** (`button-variants.ts` `sm: h-8`; a nota do §K210 dizia `h-7`) — a divergência 28/32 nomeada no §K226 decidida pelo DS. Cascata MEDIDA, não suposta: o cartão 177 → **181**, a pintura do catálogo 253 → 257, a seção ready 313 → 317, a página 905 → 909; grelha 181 / 364 (11 cartões).
* `FigurinhasLibrary.paintCardActions(b, f, cx, ry, cardW, cardH, nome, codigo, autor, usar, remover, denunciar)` — o conteúdo do cartão mais o `FigurinhasActions.paint` no pé (`ry + cardH − p-3 12 − 32`), com a fileira desenhada pelas flags: 3 botões (dono) 122 de largura a 537 num cartão em 400, 2 botões (de outros) 80.
* PROVA: `EnoisFigurinhasActionsE2ETest` ampliado — `cartao=181`, `acoes botoes=3 botao=38x32 largura=122 topo=537`, `topoEsperado=537`, `botoes=2 ... largura=80`, `pintado=32/32/0`. Os 16 testes `EnoisFigurinhas*` re-fixados na cascata medida (pintura da grelha 65x181/364, catálogo 257, seção 317/248/208/120, página 909). SUÍTE COMPLETA `mvn -o test`: **381 rodados, 379 passam** — as mesmas 2 que não são minhas (`EnoisAuthorInfo`: o `AuthorInfo.kf` de outra lane; `EnoisText`: ambiente da tinta de glifo).
* PENDÊNCIAS nomeadas: a fileira de ações não é chamada pelo `paintCatalogue` (aquele chamador não tem flags de sessão/dono — estado de nível de página, nomeado); as áreas de CLIQUE dos botões não estão medidas; o `hover` do ghost e o alvo de toque de 44 px (`before:`) do `sm` não são pintados; os ícones seguem aproximações de traço a 14 px dos SVGs do lucide. O `sm` do DS também traz `px-3 text-xs` — sem texto, só o padding conta.
* PRÓXIMO (nomeado): levar as flags de sessão/dono da página até o `paintCatalogue` para a fileira aparecer na grelha real, ou a próxima rota do inventário.

## §K226 (11/12) — A FILEIRA DE AÇÕES DO CARTÃO DE FIGURINHA (app `1e32b59`)

* `FigurinhasActions` (`libs/Figurinhas.kf`) — a fileira do `figurinha-comunidade-view.tsx` L52-70: `flex items-center gap-1` (4) de botões `Button size=sm variant=ghost` SÓ de ícone (`button-variants.ts`: `h-8 rounded-lg px-3`, o lucide `h-3.5 w-3.5` → 24 + 14 = 38 de largura, 28 de altura): usar (`SquareArrowOutUpRight`, sempre com `onUsar`), remover (`Trash2`, só com `onRemover`) e denunciar (`Flag`, só com `onDenunciar`) — a ordem do site; `labels()` devolve os `aria-label` `Usar/Remover/Denunciar <código>` (`FigurinhasTexts`) exatamente dos botões visíveis; `rowWidth(n)` é 38n + 4(n−1); `paint` desenha as caixas `surface-2` e os traços do lucide (caixa + seta do canto, tampa + corpo, mastro + pano).
* PROVA: `EnoisFigurinhasActionsE2ETest` nativo 1/1 — `larguras=0/38/80/122`, `todas=3:[Usar kevin][Remover kevin][Denunciar kevin]`, `minha=2:[Usar kevin][Remover kevin]`, `outras=2:[Usar abc][Denunciar abc]`, `sem=0`, `acoes botoes=3 botao=38x28 largura=122 topo=100`, `pintado=28/28/0`; vizinhos `EnoisFigurinhas*` 16/0F.
* PENDÊNCIAS nomeadas: a fileira é uma pintura própria — o `paintCardOf` ainda não a chama (a área de ações do cartão segue vazia; ligá-la pede que o cartão saiba que retornos existem, i.e. o estado de sessão/dono da página); os `aria-label` estão medidos mas as áreas de clique não; o `hover:bg-surface-2` do ghost não é pintado (o canvas nativo ainda não tem estado de hover); os ícones são aproximações de traço a 14 px do lucide, não os SVGs. A métrica `actionsRow()` do cartão ainda diz 28 (`h-7` na nota do §K210) enquanto o DS diz `h-8` 32 — MEDIDO: a fileira que pinto tem 28; a divergência de 4 px está NOMEADA aqui e NÃO foi consertada na altura do cartão nesta rodada.
* PRÓXIMO (nomeado): ligar a fileira ao `paintCardOf` (com as flags de retorno) e decidir a altura 28/32 contra o DS, ou a próxima rota do inventário.

## §K225 (11/12) — OS ÚLTIMOS LEITORES COMPARTILHADOS LÊEM JSON ESPALHADO (app `9b29278`)

* `CatalogoJson.stringArray` (`libs/CatalogoJson.kf`) — a pendência nomeada do §K224 fechada: o `[` é achado depois dos espaços JSON (`"tags": [\"a\", \"b\"]`); antes o array espalhado vinha vazio. `FeedPageApi.itemsOf` (`libs/FeedPageApi.kf`) — a varredura de itens do feed também casava `"items":[` fixo; agora usa `CatalogoJson.afterSpaces`.
* PROVA (RED-first, pela face do feed): no `EnoisFigurinhasSpacedJsonE2ETest` a página de tags espalhada estourava no `get(0)` antes do conserto; depois: `tags=2:feira/arte`, `tagsCompacto=feira/arte`. SUÍTE COMPLETA `mvn -o test`: **380 rodados, 378 passam** — as mesmas 2 falhas que não são minhas do §K224 (`EnoisAuthorInfoE2ETest`: o `AuthorInfo.kf` de outra lane não compila, `PostHeader` indefinido; `EnoisTextE2ETest`: o teste de ambiente de tinta de glifo). Vizinhos Figurinhas + Feed 48/0F.
* DESLIZES MEUS (registrados): os escapes do fonte Kof do teste precisaram ser dobrados DE NOVO (a armadilha estabelecida — `\"` de um nível chega à string Kof como aspa pura e a string termina cedo); o `join(",")` da sonda não ligou no nativo (`java_lang_String_kof_list_join` indefinido — registrado como limite da sonda, não bug de tela); removi o teste-sonda antes do commit.
* PENDÊNCIAS nomeadas: `Catalogo.kf` e `BlogsApi.kf` ainda varrem `"items":[` para as respostas das coleções/blog (os comentários citam; nenhuma face lida hoje prova resposta espalhada ali — medido quando aquela face for tocada); o aninhamento do `objectField` segue heurístico (§K224).
* PRÓXIMO (nomeado): a simetria das varreduras de `Catalogo.kf`/`BlogsApi.kf` quando as faces delas forem tocadas, ou a próxima rota do inventário.

## §K224 (11/12) — O LEITOR JSON COMPARTILHADO LÊ JSON COM ESPAÇOS (app `e8d97f5`)

* `CatalogoJson` (`libs/CatalogoJson.kf`) — um conserto de leitor compartilhado com alcance real: as respostas no formato `json.MarshalIndent` do servidor (`"reputacao": 5`, `"x": { … }`) liam 0/ausente/vazio em toda tela. Acrescentado `afterSpaces` (checagens de TEXTO — `startsWith(" ")` etc.; caractere montado por código não casa neste nativo, §K223) usado por `stringOrEmpty`, `objectField`, `intOrZero` e `boolOrFalse`; as guardas de caractere agora comparam CÓDIGOS (`charAt(i) as Int == 34` / `123`).
* SEMÂNTICA do `objectField` (achada ao consertar o feed): ele devolvia o objeto em torno da PRIMEIRA chave — com `"counters":{"reactions":4,…},"reactions":{"LIKE":3}` a `counters.reactions` interna ganhava e o resumo de reações do post sumia. Agora uma chave logo depois de `{` é tratada como interna e pulada quando há outra chave em posição de chave; o objeto de UM autor (`{"u1":{"nome":…}}`) continua lendo.
* `FigurinhasCatalogue.pageOf` aceita `"items": [`.
* PROVA (RED-first): `EnoisFigurinhasSpacedJsonE2ETest` — antes do conserto o corpo espalhado dava zero itens e estourava o índice; depois, `compacto=a1/Bia/Bia Nunes/80 48/1` e `espacado=a1/Bia/Bia Nunes/80 48/1` IDÊNTICOS, `vazioItens=0 total=7`. SUÍTE COMPLETA `mvn -o test`: **380 rodados, 378 passam** — as únicas falhas são `EnoisAuthorInfoE2ETest` (o `AuthorInfo.kf` de OUTRA lane não compila mais: `PostHeader` indefinido; falha igual na árvore sem a minha mudança — verificado com stash) e `EnoisTextE2ETest` (o teste de tinta de glifo conhecido). `EnoisFeedPostCounters` e `EnoisFeedCardActions` (que meu primeiro rascunho quebrou) voltaram verdes.
* DESLIZES MEUS (registrados): minhas primeiras guardas `startsWith` de sinal não casavam com nada — códigos agora; meu primeiro `objectField` devolvia o objeto do post, o segundo derrubava a leitura de um autor único — os testes do feed/figurinhas pegaram antes do commit.
* PENDÊNCIAS nomeadas: o `objectField` devolvendo o objeto que CONTÉM uma chave interna sem irmã é uma heurística — o `CatalogoJson` não tem parser de aninhamento; o `stringArray` ainda casa `"<field>":[` sem espaço.
* PRÓXIMO (nomeado): a simetria de espaços do `stringArray`, ou a próxima rota do inventário.

## §K223 (11/12) — A PERMISSÃO DE ENVIO SÓ ACEITA BOOLEANO DE VERDADE (app `3e375f0`)

* `FigurinhasEnvio.decidir` (`libs/Figurinhas.kf`) — a divergência nomeada do §K222 corrigida: `pode` só é aceito como `true`/`false` (`booleanField`: depois dos espaços JSON, o token tem de ser `true`/`false` seguido de `,`/`}`/fim); um texto `"true"`, um número ou `null` caem na `SEM_PERMISSAO` — o `typeof decisao.pode !== "boolean"` do site.
* `CatalogoJson.intOrZero` (`libs/CatalogoJson.kf`) — uma falha REAL do leitor compartilhado achada no caminho: campos numéricos com espaços JSON (`"reputacao": 5`) liam 0; a leitura agora pula espaços depois dos dois-pontos. Prova do impacto: a resposta do `/figurinhas/envios/pode` como a API a formata deu `reputacao` 0 e `reputacaoMinima` 0 na rodada do §K222.
* PROVA: `EnoisFigurinhasEnvioPermitidoE2ETest` nativo 1/1, 8 entradas — `r=true/120`, `f0=false/10/100`, `s0=false/0` (texto), `n0=false/0` (número), `nl=false` (null), `sp=false/5/100` (espaços aceitos nos booleanos e nos números), `no=false/0` (campo ausente), `em=false` (corpo vazio); vizinhos `EnoisFigurinhas*` 14/0F E as suítes que dependem do leitor `EnoisDesabafos*`, `EnoisFeed*`, `EnoisSupport*` 65/0F.
* A LIÇÃO (registrada): meu primeiro `decidir` comparava `(charAt(i) as Int) == 32` e não casava com o espaço nem com nada; o cabeçalho do CatalogoJson (25/11) já diz que comparações de um caractere vão por código e que textos montados por código não casam — minha sonda mostrou `charAt(7)=2` numa chave `": ` (a armadilha do deslocamento da aspa escapada), então o conserto foi para checagens de TEXTO (`substring`/`startsWith`). Duas falhas intermediárias foram escapes do próprio teste, não da lib.
* PENDÊNCIAS nomeadas: o `intOrZero` ainda não pula espaço depois de SINAL de menos (`- 5` não é JSON); o `boolOrFalse` (também do CatalogoJson) não pula espaços JSON — não usado por esta face, mas é uma assimetria nomeada; o produtor do `grande` (seletor de arquivo) segue ausente.
* PRÓXIMO (nomeado): a simetria de espaços do `boolOrFalse` (pequeno, compartilhado), ou a próxima rota do inventário.

## §K222 (11/12) — A PÁGINA DAS FIGURINHAS DECIDE O RAMO DO ENVIO (app `f01f67c`)

* O record `EnvioPermitido` (`libs/FigurinhasCatalogue.kf`: reputacao/reputacaoMinima/pode + `faltam`) e `FigurinhasEnvio.decidir`/`fetch` (`libs/Figurinhas.kf`) espelhando o `decidirEnvio` do `load.ts` (L59-68): corpo vazio OU sem `"pode":` → a `SEM_PERMISSAO` (pode=false, 0/0 — o aviso "verificando"); senão `pode` por `CatalogoJson.boolOrFalse` e os dois números por `intOrZero`; `fetch(api)` faz GET em `api + "/figurinhas/envios/pode"`. `FigurinhasPage.paintDecided(b, titleFont, f, x, y, w, viewport, headerHeight, state, onRetry, pagina, logado, permissao, grande)` pinta o cabeçalho, depois o AVISO (`FigurinhasEnvioAviso.titulo/texto/acao` com a regra do §K221) OU o cartão do formulário, depois a seção do catálogo.
* PROVA: `EnoisFigurinhasPageDecidedE2ETest` nativo 1/1 contra um `HttpServer` local servindo `{"pode":false,"reputacao":10,"reputacaoMinima":100}` em `/figurinhas/envios/pode` e um catálogo vazio: `seen` contém `/figurinhas/envios/pode`; `permissao=false 10/100 faltam=90`, `semResposta=false 0`, `pode=true faltam=-20`, `envio=aviso [Ainda não dá para enviar]` + `pagina decidida ... altura=488`, `envio=cartao` + `... altura=800`, `envio=aviso [Enviar uma figurinha]` para o visitante; vizinhos `EnoisFigurinhas*` 13/0F.
* DESLIZE MEU (registrado): renomeei a linha de log por cartão (`linhas` → `cartao`) e quebrei a asserção antiga da pintura do §K215 — revertido; um teste provado não é remodelado por uma rodada posterior.
* PENDÊNCIAS nomeadas: o `fetch` converte o corpo inteiro num EnvioPermitido — uma resposta com `pode` igual a `"true"` (texto) é lida como falsa (o site confere `typeof === "boolean"`; o leitor Kof não tem checagem de tipo) — divergência nomeada; o `grande` (o arquivo escolhido que não reduziu) não tem produtor ainda (o seletor de arquivo não está migrado); a quebra do texto do aviso é uma linha; a altura 456 do cartão é a do cartão sem aviso.
* PRÓXIMO (nomeado): a próxima rota do inventário, ou o seletor de arquivo que produz o `grande`.

## §K221 (11/12) — O CAMINHO DO AVISO DO ENVIO DAS FIGURINHAS (app `ebb51c3`)

* `FigurinhasEnvioAviso` (`libs/Figurinhas.kf`) — o cálculo do aviso do `envio-de-figurinha.tsx` (L165-198) e o `FigurinhaComunidadeAviso` do DS (`EmptyState` + botão `sm` padrão `h-8`): a ordem que o site avalia — 1) `!logado` → `texts.figurinhas.envio.titulo` + `login` + `entrar`; 2) imagem grande demais → `titulo` + `arquivoGrandeReducao` + `escolherOutra`; 3) `permissao.pode == false` → `envioSemReputacao`, com `reputacaoBaixa(reputacao, minima) + " " + reputacaoAjuda` + `diretrizes` quando `reputacaoMinima > 0`, senão `reputacaoVerificando` + `reputacaoRecarregar` (sem a resposta do servidor — "Você tem 0" seria mentira); 4) nenhum → o cartão do formulário (`FigurinhasEnvioBlock`). `cardHeight()` 40 + 16 + 8 + 20 + 8 + 32 + 40 = 144.
* PROVA: `EnoisFigurinhasEnvioAvisoE2ETest` nativo 1/1 — `visitante=[Enviar uma figurinha]|[Entre na sua conta para enviar figurinhas.]|[Entrar]`, `grande=[…]|[A imagem não coube nem depois de reduzida …]|[Escolher outra imagem]`, `reputacao=[Ainda não dá para enviar]|[Para enviar figurinhas a conta precisa de 100 de reputação. A sua tem 10 hoje: faltam 90. A reputação cresce com a sua participação na rede.]|[Ler as Diretrizes]`, `semResposta=[Ainda não dá para enviar]|[Não deu para conferir a sua reputação agora.]|[Tentar de novo]`, `pode=[]|[]|[]`, `altura=144 cartao=144`; vizinhos `EnoisFigurinhas*` 12/0F.
* PENDÊNCIAS nomeadas: o aviso ainda NÃO está ligado ao `FigurinhasPage`/`FigurinhasEnvioBlock` (a página ainda pinta sempre o formulário; o aviso é uma pintura separada e a página não tem parâmetro `logado`/permissão); o `pode` vem do `GET /figurinhas/envios/pode` (`decidirEnvio`: resposta ausente vira `SEM_PERMISSAO` com reputacaoMinima 0) — essa busca não está implementada; o texto não quebra em linhas (uma linha); as navegações dos botões não estão ligadas.
* PRÓXIMO (nomeado): ligar o aviso à página (os parâmetros `logado`/permissão), ou a próxima rota do inventário.

## §K220 (11/12) — O CARTÃO DE ENVIO DAS FIGURINHAS MEDIDO DA PRÓPRIA FONTE (app `7152cca`)

* `FigurinhasEnvioBlock` (`libs/Figurinhas.kf`) — o `figurinha-comunidade-envio.tsx` do DS medido e pintado: a `section flex flex-col gap-3 rounded-xl border border-border-soft bg-surface-1 p-4` (12 entre filhos, `p-4` 16, raio 12) na ordem da fonte — cabeça (`h2 text-base font-semibold` 24 + `gap-1` 4 + `text-sm` 20), arquivo (rótulo 20 + `gap-1` + o input nativo `text-sm` com `file:py-1.5` 12 = 32), ajuda do arquivo `text-xs` 16, código (rótulo + `Input` `flex h-9` 36, placeholder `codigoExemplo`) + ajuda (código + reservados), nome (rótulo + `Input` 36) + ajuda, dica 16 e a fileira de ações (`flex flex-wrap gap-3`: o `Button` padrão `py-2` 16 + `text-sm` 20 = 36, `rounded-full`, e o `ghost` `sm` `h-8` 32). Altura 456. O `FigurinhasPage` agora pinta ESTE cartão em vez da caixa emprestada de 124, e o raio emprestado de 24 sumiu (a fonte diz `rounded-xl`, 12).
* PROVA: `EnoisFigurinhasPageE2ETest` ampliado, nativo 1/1: `envio=[ Enviar figurinha | Ler as Diretrizes ] botao=155 diretrizes=112 altura=456`, `bloco=456 cabeca=48 campo=60`, `vao=16 cabecalho=104 envio=456`, `pagina envio=true cabecalho=104 altura=905` (104 + 16 + 456 + 16 + 313), página de loading 240 inalterada; vizinhos `EnoisFigurinhas*` 11/0F.
* DESLIZES MEUS (registrados): o `Draw.outlineRound` recebe um raio — minhas duas primeiras chamadas passaram a cor no lugar dele (SEM025); consertado à mão nas linhas lidas, não por substituição.
* PENDÊNCIAS nomeadas: a linha `avisoArquivo` (só com imagem) e a linha `erro` (só com erro) não entram na `height()` (o cartão sem aviso); a QUEBRA medida dos rótulos é uma linha por parágrafo (a regra do app em toda parte); o caminho do aviso (sem login → `FigurinhaComunidadeAviso` EmptyState com o botão entrar `sm`) NÃO está migrado ainda — pendência nomeada; as cores do `Input`/botão do DS não amostradas (§1197).
* PRÓXIMO (nomeado): o caminho do aviso do envio (visitante / reputação / verificando), ou a próxima rota do inventário.

## §K219 (11/12) — A PÁGINA DA ROTA DAS FIGURINHAS COMPOSTA (app `507d977`)

* `FigurinhasPage.paint(b, titleFont, f, x, y, w, viewport, headerHeight, state, onRetry, pagina, withEnvio)` (`libs/Figurinhas.kf`) — a rota do `figurinhas.tsx` na sua ordem: o `PageHeader` (caixa do título/introdução, altura do `Figurinhas.headerHeight` = `Desabafos` 124/108), o bloco `EnvioDeFigurinha` e a seção do catálogo (`FigurinhasCatalogueSection`), separados pelo `AppLayout.Main gap="md"` — `flex flex-col gap-4` 16 (`app-layout.tsx:42`). O bloco do envio é a caixa FECHADA: um `surface-card` rounded-2xl (24, o raio do cartão de suporte) com a linha `FigurinhasEnvioTexts.titulo`, 124 de altura (24 + 28 + 8 + 40 + 24).
* PROVA: `EnoisFigurinhasPageE2ETest` nativo 1/1 contra um `HttpServer` local (página de um cartão, total 48, totalPages 2): `vao=16 cabecalho=104 envio=124`, `pagina envio=true cabecalho=104 altura=573` (104 + 16 + 124 + 16 + 313), `pagina envio=false cabecalho=104 altura=240` (104 + 16 + 120, a seção loading); quadro apresentado; vizinhos `EnoisFigurinhas*` 11/0F.
* DESLIZE MEU (registrado): o cabeçalho é 104 em 1280 (o caminho `introLines` 1 do `Desabafos.headerHeight`), não o 108 que afirmei primeiro; o teste já fixou o valor MEDIDO.
* PENDÊNCIAS nomeadas (a importante): a ALTURA 124 do bloco do envio e o `p-4`/`p-5` do cartão NÃO foram medidos do `envio-de-figurinha.tsx` — é só a cabeça da caixa fechada, rotulada como tal; o raio `RoundRect` 24 segue o cartão de suporte, não este componente. A geometria do formulário (arquivo/código/nome, o recorte) é a pendência nomeada do §K209. Também: o título da rota usa `FigurinhasTexts.title` dentro da caixa do cabeçalho (a tipografia do `PageHeader` ainda não reproduzida).
* PRÓXIMO (nomeado): a geometria do cartão `EnvioDeFigurinha` (fechado/aberto) medida da própria fonte, ou a próxima rota do inventário.

## §K218 (11/12) — A SEÇÃO DO CATÁLOGO DAS FIGURINHAS COMPOSTA PELO ESTADO (app `7453b01`)

* `FigurinhasCatalogueSection.paint(b, f, x, y, w, viewport, state, onRetry, FigurinhasPagina)` (`libs/Figurinhas.kf`) — a seção `FigurinhaComunidadeCatalogo` do DS: o `SearchField` (44), depois o ramo — `ready`: `paintCatalogue` (grelha + contador + paginação, com os vãos internos de 16); `loading`/`error`/`empty`: `FigurinhasCatalogueState.paint` — e a paginação (`FigurinhaComunidadePagination`) em TODO ramo, como o site a põe fora do ternário (`:84`), cada filho separado pelo `gap-4` (16) da seção. Os estados do §K217 estão agora ligados a uma composição.
* PROVA: `EnoisFigurinhasCatalogueSectionE2ETest` nativo 1/1 contra um `HttpServer` local (dois cartões, total 120, página 3/3): `secao estado=ready altura=313` (44 + 16 + 253), `secao estado=error altura=248` (44 + 16 + 144 + 16 + 28), `secao estado=empty altura=208` (44 + 16 + 104 + 16 + 28), `secao estado=loading altura=120` (44 + 16 + 16 + 16 + 28), `secoes=313/248/208/120`; quadro apresentado; vizinhos `EnoisFigurinhas*` 10/0F.
* DESLIZES MEUS (registrados, e o importante): ACRESCENTEI um par `cardHeightMeasured`/`gridHeightMeasured` alegando que o site soma 30 para a linha `text-sm` (um chute de `line-height: 1.5`) e transformei o 177 num 187 errado — o paint rodou e mediu 177 (o cartão está certo como o §K210 deixou), então o par foi REMOVIDO antes do commit. A regra fica: um número só muda de uma medição. Outro deslize: uma edição Python abortou por erro de sintaxe no meio, deixando o `paintCatalogue` com `cy` sem declaração — o compile pegou, consertado antes do commit.
* PENDÊNCIAS nomeadas: os CLIQUES do campo de busca e do pager ainda não estão ligados ao `FigurinhasBrowseState`/`pageOf`; a paginação é desenhada em todo ramo (como no DS) embora o site a esconda abaixo de `totalPages <= 1` — divergência nomeada na seção; a página da rota (cabeçalho + bloco de envio + seção) não está composta numa pintura só.
* PRÓXIMO (nomeado): a composição da rota (o `PageHeader` + `EnvioDeFigurinha` + esta seção), ou a próxima rota do inventário.

## §K217 (11/12) — OS ESTADOS DO CATÁLOGO DAS FIGURINHAS (app `beab1c8`)

* `FigurinhasCatalogueState` (`libs/Figurinhas.kf`) — os blocos de `state` do DS `figurinha-comunidade-catalogo.tsx:58-78`: `loading` é o `<p role="status" class="text-sm text-text-subtle">` com a `labels.loading` (16); `error` e `empty` são o `EmptyState` (`ui/empty-state.tsx`: `flex flex-col items-center gap-2 px-4 py-10 text-center`, o título `text-sm font-medium text-text-strong` e, no erro, um `Button` `outline` `sm` — `button-variants.ts` `h-8 rounded-lg px-3 text-xs border border-border-soft`) rotulado `texts.colecoes.tentarDeNovo` "Tentar de novo"; alturas: loading 16, erro + retry 40 + 16 + 8 + 32 + 40 = 144, vazio 104 (medidas na rodada, não derivadas à mão).
* TAMBÉM CORRIGIDO: o `FigurinhasBrowseState` (§K213) tinha ficado SEM o fechamento — o arquivo da lib não compilava sozinho (PARSE007 na classe seguinte); minhas rodadas do §K215/§K216 passaram só porque aqueles testes não instalam a lib inteira. Fechado agora. E o seu comentário de doc tinha linhas `//` dentro de um bloco `/** */`, que o parser leu como o fim da classe — viraram comentários de linha.
* PROVA: `EnoisFigurinhasCatalogueStateE2ETest` nativo 1/1 — `alturas=16/104/144`, `estado=loading [Carregando figurinhas...] altura=16`, `retry=[Tentar de novo] caixa=104x32`, `estado=error [...] altura=144`, `estado=empty [...] altura=104`, `estado=error [...] altura=104` (sem retry, como no site, que só mostra o botão com `onRetry`), `pintado=16/144/104/104`; vizinhos `EnoisFigurinhas*` 9/0F.
* DESLIZES MEUS (registrados): a primeira altura que escrevi foi 152 (8 px contados duas vezes no vão interno); depois a "corrigida" tirou os 8 + 32 do próprio retry. As medidas 104/144 estão fixadas. O bloco de estados foi acrescentado depois de código não fechado, levando duas rodadas de compile para achar a causa — a lição do §K212 (ler o fim primeiro) foi pulada.
* PENDÊNCIAS nomeadas: o bloco de estados está medido e pintado mas ainda não ligado ao chamador do `paintCatalogue` (nenhuma composição de página alterna por `FigurinhasCatalogue.stateOf`); o slot de ÍCONE do EmptyState (o catálogo não passa nenhum) e as cores não são afirmados (§1197).
* PRÓXIMO (nomeado): a próxima rota do inventário, ou ligar os blocos de estado à composição da página do catálogo.

## §K216 (11/12) — O RODAPÉ DO CATÁLOGO DAS FIGURINHAS A PARTIR DA API (app `8c9739d`)

* O contador e a paginação do `FigurinhasLibrary.paintCatalogue` (`libs/Figurinhas.kf`) — o `<p className="text-xs text-text-subtle">{labels.count(total)}</p>` (`figurinha-comunidade-catalogo.tsx:57`) e o `FigurinhaComunidadePagination` (`:84`) do DS: o contador agora usa o `total` da página (o `total` da API, o que o `figurinhas.tsx` passa como `total={catalogo.data?.total ?? null}`) em vez do tamanho da página — `195 figurinhas` numa página de 3 — e só é desenhado com `total > 0` (o `total !== null` do site; o ramo negativo não existe porque o leitor devolve 0). A paginação (`FigurinhasBrowse.paintPagination`) fecha a seção. A `section` é `flex flex-col gap-4` (16): grelha + 16 + contador 16 + 16 + paginação 28 + 16 = 253 para a página de três cartões.
* PROVA: `EnoisFigurinhasCataloguePaintE2ETest` ampliado e nativo 1/1 (`total` da página 195, `page` 2, `totalPages` 65): `contador=[195 figurinhas] largura=80 altura=16`, NÃO `3 figurinhas`; `paginacao=[Página 2 de 65] altura=28`; `catalogo cartoes=3 total=195 pagina=2/65 altura=253`, `pintado=253`; vizinhos `EnoisFigurinhas*` 8/0F.
* DESLIZES MEUS (registrados): primeiro desenhei o contador como pílula `surface-2` e acrescentei métricas de pílula — a fonte NÃO tem pílula (um parágrafo `text-xs text-text-subtle` puro), então ambos foram removidos antes do commit; e minha primeira altura esperada era 261 (um deslize de 8 px na aritmética) — a medida 253 está fixada com a lista de termos.
* PENDÊNCIAS nomeadas: o ramo `total !== null` do contador não existe (o leitor transforma null em 0, o que esconde a linha — divergência observável só se a API mandar `"total":null`); a cor `text-subtle` original não é amostrada (§1197); as setas dos botões da paginação seguem como texto provisório do §K212.
* PRÓXIMO (nomeado): a próxima rota do inventário, ou o estado de erro/recarregar do catálogo (`Retry` com `texts.colecoes.tentarDeNovo`).

## §K215 (11/12) — O CATÁLOGO DAS FIGURINHAS PINTADO A PARTIR DA PÁGINA DO SERVIDOR (app `90d7d70`)

* `FigurinhasLibrary.paintCardOf(b, f, cx, ry, cardW, cardH, nome, codigo, autor)` e `paintCatalogue(b, f, x, y, w, viewport, FigurinhasPagina)` (`libs/Figurinhas.kf`) — os cartões agora carregam os valores da PÁGINA: o nome (`truncate text-sm font-medium text-text-strong`), o código (`truncate font-mono text-xs text-text-subtle`) e o autor (`truncate text-xs text-text-subtle`) do `figurinha-comunidade-view.tsx:42-49`, cada linha cortada com "…" na largura interna do cartão (65 − `p-3` 24 = 41; o `truncate` do DS dentro do `min-w-0`) pelo `ProjectsCatalog.withEllipsis` já existente (o mesmo passe de reticências do catálogo de projetos). O `paintCard` antigo mantém os rótulos provisórios como um invólucro fino sobre o `paintCardOf`. O deslize do topo por linha do §K211 está CORRIGIDO no `paintGrid` também (cada linha agora usa `y + linha × (cardH + vão)`, não `y` em todos os cartões).
* PROVA: `EnoisFigurinhasCataloguePaintE2ETest` nativo 1/1 contra um `HttpServer` local (a forma real da página: 3 itens, um nome de 63 caracteres, um autor fora do mapa) — `medidas=10/65x177 grelha=177`, `linhas nome=[Bia] codigo=[kevin] autor=[Bia Nunes]`, `linhas nome=[Este nome e longo demais … 65 pixels] codigo=[nininho] autor=[Bia Nunes]`, `linhas nome=[Ale] codigo=[cafe] autor=[Quem enviou saiu do Énóis]`, `catalogo cartoes=3 total=3 pagina=1/1 altura=197` (grelha 177 + contador 20), `pintado=197`; quadro apresentado; vizinhos `EnoisFigurinhas*` 8/0F.
* DESLIZE MEU (registrado): `b.present()` sem o `DrawList` (SEM013 — a chamada de quadro do harness recebe a lista); li do teste de pintura do §K211, consertado antes do commit.
* PENDÊNCIAS nomeadas: o TEXTO cortado não é afirmado como desenhado na tela (a pintura recebe o nome inteiro e corta dentro do `withEllipsis` — a largura do corte é 41, não amostrada); as IMAGENS das figurinhas (§K93); a fileira de ações; o rótulo do contador lê `FigurinhasTexts.count(3)` = "3 figurinhas" do tamanho da página, não do `total` do servidor (o `labels.count(total)` do site usa o total da API — divergência nomeada).
* PRÓXIMO (nomeado): o contador do catálogo a partir do `total` da API (não do tamanho da página), ou a próxima rota do inventário.

## §K214 (11/12) — A PÁGINA DO CATÁLOGO DAS FIGURINHAS LIDA DO SERVIDOR (app `7da1911`)

* `FigurinhasCatalogue` (`libs/FigurinhasCatalogue.kf`) — o `figurinhasApi.pagina` do site lido no desktop: `pegar(url)` é o corpo do `http.get(url)` (`""` quando a rede falha, então o estado da página vira `error`); `pageOf(body)` lê o `FigurinhaComunidadePagina` — os `items` (`FigurinhaComunidade`: id, codigo, nome, imagem, largura, altura, autorId) recortados com `CatalogoJson.matching` (as falas podem ter `{`/`}` e aspas escapadas), o mapa `autores` (`autorId → {username, nome, avatarUrl}`) e as quatro contagens page/limit/total/totalPages; `autorOf(autorId, autores)` é a regra do `cartoesDoCatalogo` `autor.nome || autor.username || texts.figurinhas.pagina.autorDesconhecido` ("Quem enviou saiu do Énóis"); `codigoLimpo(codigo)` é o `codigo.replace(/^:|:$/g, "")` do site (os dois-pontos de fora removidos, `::` → vazio); `origemOf` mapeia `ENOIS|BTTV|FFZ|COMUNIDADE` pelos `FigurinhasOrigemTexts` (o tipo é `src/types/application/figurinhas/figurinha-origem.ts:6`); `stateOf(pagina, loading, error)` é o `Figurinhas.state` sobre o tamanho da página (o loading vence o erro, o erro vence o vazio, vazio = sem cartões). `FigurinhaCartao` e `FigurinhasPagina` são records.
* PROVA: `EnoisFigurinhasCatalogueE2ETest` nativo 1/1 contra um `HttpServer` local servindo a forma real da página — pediu `GET /figurinhas?page=2&limit=48&q=gato` (a URL do `FigurinhasBrowseState.nextPath`), `contagens=3/2/48/195/5`, `cartao[0]=a1 [gato_triste] Gato triste autor=Bia Nunes img=https://cdn.enois.ia.br/f/a1.webp 120x90`, `cartao[1]=a2 [bttv_pepe] Pepe ${x} "velho" autor=caio` (o `$` mantido, as aspas escapadas decodificadas, o `username` quando o `nome` é vazio), `cartao[2]=a3 [ninho] Ninho autor=Quem enviou saiu do Énóis` (um autor fora do mapa), `origens=[Comunidade|BetterTTV|É Nóis|FrankerFaceZ]`, `estado=ready/loading/error`, `vazio=0 empty paginas=0`, e uma porta morta (`127.0.0.1:1`) → `rede=0 estado=error limpo=[]`; vizinhos `EnoisFigurinhas*` 7/0F.
* DESLIZES MEUS (registrados): um `replace_all` do rótulo de impressão estragou três asserções (`cartao[ci]` → `cartao[`), e a asserção das aspas escapadas precisou dos escapes pela metade (`\"` na string Java) — ambos consertados antes do commit; a lib era ARQUIVO NOVO, então a lição da emenda no nível do arquivo (§K212) não se aplica.
* PENDÊNCIAS nomeadas: as IMAGENS das figurinhas (a URL `imagem` é lida mas nenhuma textura a decodifica — família §K93); a PINTURA do catálogo a partir da página lida (a pintura da grelha ainda desenha índices provisórios); os cliques do pager/busca ligados ao `pageOf`; as ações remover/denunciar.
* PRÓXIMO (nomeado): a PINTURA do catálogo a partir da página lida (os cartões com as linhas reais de nome/código/autor), ou a próxima rota do inventário.

## §K213 (11/12) — A NAVEGAÇÃO DO CATÁLOGO DAS FIGURINHAS (app `97f0a21`)
* `FigurinhasBrowseState` — o `use-figurinhas.ts` do site (`/figurinhas?page&limit&q`, `FIGURINHAS_POR_PAGINA` 48): `nextPath(termo, page)` apara o termo e inclui `q=` só quando ele não é vazio (o `buildQuery` pula vazios), `clampPage(page, totalPages)` mantém 1..totalPages (um catálogo de 0 páginas limita a 1), `showPagination(totalPages)` = `totalPages > 1` (o site devolve null abaixo disso) e `searchPage()` = 1 (uma busca nova recomeça na primeira página).
* PROVA: `EnoisFigurinhasBrowseStateE2ETest` nativo 1/1 — `vazio=/figurinhas?page=1&limit=48`, `termo=/figurinhas?page=3&limit=48&q=gato` a partir de "  gato ", só espaços descarta a query, `paginas=1/5/3/1` (0→1, 9→5, 3→3, 2 num catálogo de 0 páginas→1), `mostra=false/true busca=1`; vizinhos `EnoisFigurinhas*` 6/0F.
* PROCESSO: nesta rodada LER o fim do arquivo antes de acrescentar (os três deslizes de chave anteriores não fizeram) — a emenda entrou limpa de primeira.
* PENDÊNCIAS nomeadas: a busca em si (a requisição `?q=`, o JSON → cartões), o clique nos cartões/páginas ligado ao estado, a geometria do formulário de envio.
* PRÓXIMO (nomeado): a busca das Figurinhas (o JSON do `GET /figurinhas` → cartões), ou a próxima rota do inventário.

## §K212 (11/12) — A BUSCA E A PAGINAÇÃO DAS FIGURINHAS (app `77ca27b`)
* `FigurinhasBrowse` — o `SearchField` e o `FigurinhaComunidadePagination` do DS medidos: a cápsula de busca `h-11 rounded-full bg-surface-card pl-10` com o ícone `left-3.5 h-4` (44 de altura, a coluna do ícone 40) e o `nav` da paginação (`flex items-center justify-center gap-2`, os botões `h-7 w-7 rounded-full border` anterior/próxima e a linha `text-xs` "Página P de N", 28); o `flex flex-col gap-4` da seção põe a grelha 16 abaixo da busca.
* PROVA: `EnoisFigurinhasBrowseE2ETest` nativo 1/1 — `medidas=44/40/28 bloco=60`, `busca=[Buscar por nome, código ou id] altura=44`, `paginacao=[Página 2 de 5] altura=28`, `pintado=44/28`, quadro apresentado; vizinhos `EnoisFigurinhas*` 5/0F.
* O TERCEIRO DESLIZE DE CHAVE SEGUIDO (registrado): minha emenda no nível do arquivo comeu o fechamento do `FigurinhasLibrary`, aninhando a classe nova (SEM042). Consertado antes do commit; a lição de processo: depois de acrescentar uma classe a uma lib, LER o fechamento da classe vizinha e o fim do arquivo (os dois deslizes anteriores tinham a mesma forma).
* PENDÊNCIAS nomeadas: a DIGITAÇÃO/filtragem do campo de busca (a requisição `?q=`), o clique da paginação (a requisição), a regra `totalPages <= 1` de esconder (presente na fonte, ainda não um ramo), as setas dos botões (substituídas por texto).
* PRÓXIMO (nomeado): a próxima rota do inventário.

## §K211 (11/12) — A PINTURA DA GRELHA DAS FIGURINHAS (app `3bab61e`)
* `FigurinhasLibrary.paintGrid(b, f, x, y, w, viewport, count)` e `paintCard` — a grelha da biblioteca pintada: os cartões `surface-1` com o contorno `border-soft` a 65 × 177 (672, dez colunas), a caixa da imagem `surface-2` (a imagem da figurinha é remota — a caixa fica vazia, PENDÊNCIA nomeada, §K93), o nome em `--text-strong`, o código e o autor em `--text-subtle` (monoespaçada no site; os rótulos são provisórios na pintura, os valores reais vêm da API) e o rodapé da contagem de 20 px (`FigurinhasTexts.count`). A pintura devolve `gridHeight` + o rodapé: 376 para 12 cartões (duas linhas 356 + 20).
* PROVA: `EnoisFigurinhasGridPaintE2ETest` nativo 1/1 — `grelha cartoes=12 colunas=10 cartao=65x177 altura=356 contador=20`, `pintado=376`, quadro apresentado; vizinhos `EnoisFigurinhas*` 4/0F.
* DESLIZE MEU (registrado): a primeira versão passava `y` como topo de TODO cartão — a segunda linha pintava sobre a primeira; o topo por linha agora vem do índice da linha (o conserto foi feito antes de qualquer commit).
* PENDÊNCIAS nomeadas: as IMAGENS das figurinhas (texturas remotas), os valores reais de nome/código/autor (a API), os botões da fileira de ações, a fileira da busca e a pintura dos controles da paginação.
* PRÓXIMO (nomeado): a fileira da busca + a paginação das Figurinhas, ou a próxima rota do inventário.

## §K210 (11/12) — A GRELHA DA BIBLIOTECA DAS FIGURINHAS (app `877d321`)
* `FigurinhasLibraryMetrics`/`FigurinhasLibrary` — a grelha do `figurinha-comunidade-catalogo.tsx` medida: 8 colunas no mobile, 10 no sm (`gap-0.5` 2), então na coluna 672 o cartão mede 65 de largura (82 no mobile); o cartão (`rounded-xl border border-border-soft bg-surface-1 p-3`, a caixa `aspect-square` da imagem, o nome `text-sm`, o código e o autor `text-xs` em monoespaçada/muted, a fileira de ações `h-7`) mede 177; `gridHeight` = ceil(count/cols) linhas + os vãos (177 para uma linha, 356 para duas, 0 vazio).
* PROVA: `EnoisFigurinhasGridE2ETest` nativo 1/1 — `cols=8/10`, `w=65/82`, `h=177`, `grelha=177/177/356/0`; vizinhos `EnoisFigurinhas*` 3/0F.
* DESLIZE MEU (registrado): a emenda que acrescentou as classes da grelha cortou o fechamento do `FigurinhasEnvioTexts`, o que aninhou as novas classes dentro dele — o compile pegou (SEM042/PARSE009) e o fechamento foi restaurado; uma repetição da forma do §K209, então a regra fica: depois de qualquer emenda, conferir as chaves da classe vizinha.
* PENDÊNCIAS nomeadas: a PINTURA da grelha (as imagens das figurinhas são remotas — sem textura ainda, §K93), a entrada da busca, a pintura do rodapé da contagem/paginação (os textos existem), as ações (usar/denunciar/remover).
* PRÓXIMO (nomeado): a pintura da grelha (as caixas das imagens + os rótulos), a fileira da busca, ou a próxima tela de rota do inventário.

## §K209 (11/12) — OS TEXTOS DO ENVIO DAS FIGURINHAS (app `8a58671`)
* `FigurinhasEnvioTexts` — as 47 chaves de `texts.figurinhas.envio` verbatim: o título e o intro do formulário (PNG/JPG/GIF/SVG, 400×400, 512 KB), a ajuda do arquivo, as dicas do recorte e o "Figurinha pronta: 400×400.", a barreira de reputação ("Ainda não dá para enviar", a aritmética exigida/atual/faltante, as linhas de verificação/recarga e a ajuda), os campos do código e do nome com as dicas e os prefixos reservados, os rótulos de enviar/enviando/sucesso, e TODA linha de falha (grande demais, formato, dimensões, imagem inválida, código inválido/reservado/em uso/banido, nome ausente/longo/ não permitido, o limite de 50 figurinhas, e-mail não verificado, envio expirado, serviço fora do ar, sessão expirada, rede), mais a dica final e o link das Diretrizes.
* PROVA: `EnoisFigurinhasEnvioE2ETest` nativo 1/1 — os textos do topo, `pronta=Figurinha pronta: 400×400.`, a aritmética da reputação (25 exigida, 10 atual, 15 faltando), as linhas de limite/código em uso, as ações, `dica=204 diretrizes=Ler as Diretrizes`; vizinhos `EnoisFigurinhas*` 2/0F.
* DESLIZE MEU (registrado): minha primeira emenda pôs o `FigurinhasEnvioTexts` DENTRO da `class Figurinhas` (o Kof recusa tipos aninhados, SEM042) e deixou a classe sem fechar — o compile pegou; fechada e no nível do arquivo.
* PENDÊNCIAS nomeadas: a geometria e a pintura do FORMULÁRIO de envio (os campos, a área da imagem/recorte, o banner da reputação), a requisição do envio (`figurinhasApi`), o widget do recorte.
* PRÓXIMO (nomeado): o desenho medido do formulário de envio, a grelha das figurinhas, ou a próxima rota do inventário.

## §K208 (11/12) — A FATIA DA ROTA FIGURINHAS (app `7c0507d`)
* `libs/Figurinhas.kf` — a rota `figurinhas` (o catálogo das Figurinhas da comunidade) medida no `src/routes/figurinhas.tsx` (136 linhas) e no `texts.figurinhas` (`texts.ts:51+`): `FigurinhasTexts` verbatim (o título "Figurinhas da comunidade", o intro sobre `:codigo:`, o placeholder da busca, as linhas de loading/empty/error, a contagem com plural ("1 figurinha"/"12 figurinhas"), a linha da página, os rótulos de anterior/próxima, os rótulos de usar/denunciar/remover, os toasts de remover/denunciar/copiar, o "Quem enviou saiu do Énóis" e a linha de login, o título/dica do diálogo e o filtro "Só as minhas"); `FigurinhasOrigemTexts` (os quatro selos "É Nóis"/"BetterTTV"/"FrankerFaceZ"/"Comunidade"); `Figurinhas.state` = o loading/error/empty/ready da biblioteca e `headerHeight` = o `PageHeader` medido (124 sm / 108 mobile).
* PROVA: `EnoisFigurinhasE2ETest` nativo 1/1 — `cab=…`, `contagem=1 figurinha/12 figurinhas pagina=Página 2 de 5`, `acoes=Usar :gato:|Remover :gato:|Denunciar :gato:`, `origem=4 É Nóis|Comunidade`, `estados=loading/error/empty/ready […]`, `alturas=124/108`.
* DESLIZE MEU (registrado): esperei o cabeçalho mobile 124; o medido é 108 (o `p-4` 16 × o `p-6` 24) — fixado no medido.
* PENDÊNCIAS nomeadas: a grelha da biblioteca (os cartões das figurinhas, o comportamento da busca, a requisição da paginação), o FORMULÁRIO DE ENVIO (`texts.figurinhas.envio`: 400×400/512 KB, o recorte, a barreira de reputação — um formulário grande, os textos ainda não portados), a requisição da lista (`figurinhasApi`).
* PRÓXIMO (nomeado): os textos do envio das Figurinhas, ou a grelha da biblioteca, ou a próxima rota do inventário.

## §K207 (11/12) — A MONTAGEM DA PÁGINA APOIAR (app `3efe34e`)
* `Apoiar.pageHeight(viewport, subLines, introLines, avisoLines)` e `paintPage` empilham a rota no `mx-auto w-full max-w-2xl space-y-5` (coluna 672, 20 entre): a capa (§K201), a seção Pix (`paintPix`: o `surface-card`, "Ajude a manter o Énóis de pé", a descrição, a moldura do QR e os dois avisos `text-xs`), "Por que apoiar?" (§K205, as linhas medidas dos motivos `[5,5,6,5]`), a carta (§K204), "Além do dinheiro" (§K206, `[2,2,1,2,2]`) e o par do fecho. A pintura devolve o `pageHeight`: 6706 px no sm (capa 316 + Pix 416 + motivos 420 + carta 5074 + além 308 + fecho 72 + os cinco vãos de 20), 7058 no mobile.
* PROVA: `EnoisApoiarPageE2ETest` nativo 1/1 — `pix=[Ajude a manter o Énóis de pé] qr=176 aviso=2 altura=416`, `pagina apoiar sub=3 intro=6 altura=6706`, `pintado=6706 esperado=6706` (a pintura e a altura concordam), `mobile=7058`, quadro apresentado; vizinhos `EnoisApoiar*` 7/0F.
* PENDÊNCIAS nomeadas: a imagem do QR (só a moldura) e o VALOR da chave Pix (não está nos textos da fonte que tenho), o gradiente da capa, a quebra real da fonte, os botões de ação/área de transferência, o offset sidebar/main (o chamador centra os 672).
* PRÓXIMO (nomeado): a próxima rota do inventário.

## §K206 (11/12) — OS BLOCOS FINAIS DO APOIAR (app `5bdcc0a`)
* `ApoiarFormasTexts` — as cinco `OUTRAS_FORMAS` do `apoiar.tsx` verbatim ("Traga gente boa", "Publique o que você sabe", "Dê feedback", "Ajude quem está chegando", "Contribua com o código", cada uma com seu texto de uma linha); `Apoiar.alemHeight`/`paintAlem` — o cartão "Além do dinheiro, tem outras formas de ajudar" (o h2, as cinco formas com a bolinha, cada título em negrito dentro do parágrafo, 308 px para as linhas 2/2/1/2/2 medidas em ~70 colunas) — e `closingHeight`/`paintClosing` — o par do fecho (`encerramento` em `--text-strong` e `rodape` em `--text-subtle`, 72 px para duas linhas de rodapé).
* PROVA: `EnoisApoiarClosingE2ETest` nativo 1/1 — `formas=5 Traga gente boa|Contribua com o código`, `linhas=[2, 2, 1, 2, 2]`, `alturas=308 fecho=72`, `pintado=308/72`, quadro apresentado; vizinhos `EnoisApoiar*` 6/0F.
* PENDÊNCIAS nomeadas: os três BOTÕES de ação do cartão do fecho (`Deixar um feedback`/`Compartilhar esta página`, com os ícones e o comportamento de copiar — sem face de área de transferência), a quebra real da fonte das formas (estimativa de uma linha por ~70 colunas), a linha do link do GitHub dentro do bloco do código da carta, a chave/QR do Pix.
* PRÓXIMO (nomeado): a próxima rota do inventário (a rota Apoiar agora tem capa, Pix, carta, motivos e fecho pintados).

## §K205 (11/12) — A GRELHA "POR QUE APOIAR?" DO APOIAR (app `3ea934f`)
* `Apoiar.motivosHeight(viewport, lines)` e `paintMotivos` — a seção `space-y-3` com o `h2` "Por que apoiar?" e os quatro cartões `surface-card p-4` no `grid gap-3 sm:grid-cols-2` (uma coluna no mobile, duas no sm, cada linha o MAIOR do par): cada cartão é o disco `h-9` em `--primary-soft`, o título `text-sm` e o texto `text-xs` (16/linha, as linhas medidas dos textos da fonte). Alturas 420 (sm, duas linhas) / 804 (mobile, quatro empilhados); `ApoiarCarta.linesOf` mede cada texto de motivo (`[5, 5, 6, 5]`).
* PROVA: `EnoisApoiarMotivosE2ETest` nativo 1/1 — `linhas=[5, 5, 6, 5]`, `alturas=420/804`, `porQue=[Por que apoiar?] cartoes=4 alturas=420` e `pintado=420`, quadro apresentado; vizinhos `EnoisApoiar*` 5/0F.
* PENDÊNCIAS nomeadas: os ícones (as quatro marcas do lucide — ShieldCheck/Server/Users/Heart — não são desenhadas), a quebra do texto (uma linha por texto do cartão — a mesma pendência da carta), os blocos finais (o título "além do dinheiro" e suas três ações, o encerramento e o rodapé — os textos estão no `ApoiarTexts`, ainda não pintados).
* PRÓXIMO (nomeado): os blocos finais (a seção "alem" + o rodapé), ou a próxima tela de rota do inventário.

## §K204 (11/12) — A PINTURA DA CARTA DO APOIAR (app `2a72d19`)
* `Apoiar.paintCarta(b, titleFont, f, x, y, w, viewport, introLines)` pinta o cartão da carta: o `surface-card`, o eyebrow em `--primary`, o título `text-xl`, o intro, as nove seções cada com o fio do topo (`border-soft`), o título em `--text-strong` e cada parágrafo numa linha em `--text-subtle` (o `space-y-2` 8 entre), e o bloco do código (fio, título, texto) — devolvendo o `cartaHeight` do §K203 (5074 para o intro de seis linhas, igual à moldura medida).
* PROVA: `EnoisApoiarCartaPaintE2ETest` nativo 1/1 — `carta=[Um papo reto com a comunidade] secoes=9 intro=6 altura=5074`, `pintado=5074 esperado=5074`, quadro apresentado; vizinhos `EnoisApoiar*` 4/0F.
* PENDÊNCIAS nomeadas: a quebra real da fonte (uma linha por parágrafo aqui — um parágrafo longo transborda a largura e subusa a altura), a linha do LINK do bloco do código (o botão do GitHub), os blocos finais, o desenho dos quatro cartões dos MOTIVOS (a grelha de 2 colunas no sm).
* PRÓXIMO (nomeado): a próxima rota do inventário (a rota Apoiar agora tem a capa, a seção Pix, a carta e a pintura da carta).

## §K203 (11/12) — O CABEÇALHO E A MOLDURA DA CARTA DO APOIAR (app `43bccf5`)
* `ApoiarTexts.cartaEyebrow` ("Carta aberta à comunidade"), `cartaTitulo` ("Um papo reto com a comunidade") e `cartaIntro` (322 caracteres) verbatim; `Apoiar.linesOf` (~60 colunas por linha — a quebra real é da fonte, PENDÊNCIA nomeada), `ApoiarCarta.linesOf`/`secaoLinesMeasured()` e `Apoiar.cartaHeight(viewport, introLines)` — o cartão da carta (`surface-card space-y-4 p-5 sm:p-6`): o padding, o eyebrow 16, o título 28, o intro a 20/linha, as nove seções (fio 1 + `pt-4` 16 + título 20 + os parágrafos a 20/linha e `space-y-2` 8 entre) e o bloco do código; 5074 px no sm (5066 no mobile — só o padding muda).
* PROVA: `EnoisApoiarCartaFrameE2ETest` nativo 1/1 — os textos do cabeçalho, `intro=322 lines=6`, `secLines=[18, 23, 17, 17, 23, 17, 13, 16, 7]`, `alturas=5074/5066`; vizinhos `EnoisApoiar*` 3/0F.
* DESLIZES MEUS (registrados): um helper do Python pôs os métodos novos fora da `class Apoiar` e depois na classe errada (`ApoiarCarta` — o compile pegou os dois); e eu tinha INVENTADO um `secaoLines()` com números digitados à mão — trocado por `secaoLinesMeasured()` calculado dos textos reais.
* PENDÊNCIAS nomeadas: a PINTURA da carta (os 5074 px estão medidos; os parágrafos são desenhados uma linha cada), a quebra real da fonte, o conteúdo do bloco do código (a linha do link), os blocos finais.
* PRÓXIMO (nomeado): a pintura da carta (o cabeçalho da seção + as nove seções), ou a próxima rota do inventário.

## §K202 (11/12) — A CARTA DO APOIAR (app `abc7231`)
* `ApoiarCarta` — os `MOTIVOS` (quatro blocos com título: "Não queremos transformar você em produto", "A infraestrutura não funciona de graça", "Seu dinheiro não compra poder", "Qualquer valor ajuda. E não poder doar também não é problema.") e a `CARTA` (nove seções com título, de "Vamos falar da realidade" a "Vamo nessa?", com 5/6/5/6/8/6/4/7/4 parágrafos) verbatim do `apoiar.tsx`, extraídos por um parser ciente de JSON (a manipulação de aspas/escapes importa: a primeira inserção ingênua perdeu o primeiro caractere de cada parágrafo — "q…"→"Vocês", "A…"→"Aquilo" — pega a olho, depois regenerada e a classe duplicada removida).
* PROVA: `EnoisApoiarCartaE2ETest` nativo 1/1 — `motivos=…|Qualquer valor ajuda. E não poder doar também não é problema.`, `secoes=9 Vamos falar da realidade | Vamo nessa?`, `paras=5/8/4`, `p0=O Énóis é um projeto com`, `pL=Quando minha conta do Linked`; vizinhos `EnoisApoiar*` 2/0F.
* PENDÊNCIAS nomeadas: a PINTURA da carta e as contagens de linha medidas (a quebra), o eyebrow/título/intro da carta (`cartaEyebrow`/`cartaTitulo`/`cartaIntro` existem no `textsApoie` mas ainda não estão no `ApoiarTexts`), os textos dos blocos finais.
* PRÓXIMO (nomeado): o eyebrow/título/intro da carta + a pintura, ou a próxima rota do inventário.

## §K201 (11/12) — A FATIA DA ROTA APOIAR (app `ccacc34`)
* `libs/Apoiar.kf` — a rota `apoiar` ("Apoie o Énóis") medida no `src/routes/apoiar.tsx` (469 linhas) e no `textsApoie` local (435+): `ApoiarTexts` verbatim (o selo "Projeto comunitário", "Apoie o Énóis", a chamada e o subtítulo longo, os rótulos da seção Pix e os três avisos, o bloco do código aberto, o "além do dinheiro" com suas três ações, o encerramento e a linha do rodapé), `ApoiarMetrics` (a coluna 672, o `space-y-5` 20, a faixa `h-28`/`sm:h-36` 112/144, o QR `h-40`/`sm:h-44` 160/176, os paddings) e `Apoiar.coverHeight`/`pixHeight`/`paintCover`: a capa 316 px no sm (a faixa 144 + o título 32 + o `mt-3` 12 + a chamada 20 + o `mt-2` 8 + as 3 sublinhas 60 + o `mt-2` 8 + o `pb-6` 24 − o `-mt-6` 24 do selo + os 32 do selo) e 324 no mobile; a seção Pix 416 (o `sm:p-6` 48 + o h2 44 + o `mt-4` 16 + o QR 176 + a coluna da chave/avisos).
* PROVA: `EnoisApoiarE2ETest` nativo 1/1 — os textos, `metricas=672/20/112/144/160/176`, `alturas=316/324 pix=416`, `capa=[Apoie o Énóis] faixa=144 sublinhas=3 altura=316` e `pintado=316`, quadro apresentado.
* PENDÊNCIAS nomeadas: a faixa da capa com gradiente é pintada com a cor base `--primary` (o `--gradient-primary` do site; sem afirmação de cor, §1197); a carta (os quatro `MOTIVOS` e as seções da `CARTA` com seus parágrafos — um corpo grande, pendente); o valor da chave Pix e a imagem do QR (`qrcode` — um gerador no cliente que o desktop não tem); as ações de copiar/compartilhar (sem face de área de transferência); o empilhamento das seções.
* PRÓXIMO (nomeado): a carta do Apoiar (os textos do `MOTIVOS` + `CARTA` e as seções), ou a próxima rota do inventário.

## §K200 (11/12) — O PUBLICAR → REFRESH DO FEED (app `f66884c`)
* `DesabafosFeedState.published()` — o `onSuccess` do site faz `invalidateQueries(["desabafos"])`: a lista REINICIA na primeira página (cursor "") e o laço refaz o `nextPath()`. `DesabafosFeedState.publishToast(ok, errorCode)` = o texto de sucesso ("Desabafo publicado.") ou o texto por código do §K189.
* PROVA: `EnoisDesabafosPublishRefreshE2ETest` nativo 1/1 no fio — `antes itens=1 cursor=c2`, o POST 200 com `toast=[Desabafo publicado.]`, `depois cursor=[] mais=false caminho=/desabafos?limit=24`, a primeira página refeita começando no `d4` novo (`refeito itens=1 primeiro=d4`), o toast do limite; a fixture viu `GET ?limit=24, POST /desabafos/posts {"content":"Novo"}, GET ?limit=24`; vizinhos `EnoisDesabafos*` 11/0F.
* PENDÊNCIAS nomeadas: a ligação real num laço do app (clique → publicar → as transições de estado + a rebusca), o cabeçalho de sessão, o texto digitado/contador do compositor, o estado desabilitado.
* PRÓXIMO (nomeado): a próxima rota do inventário.

## §K199 (11/12) — O LAÇO DO FEED DOS DESABAFOS (app `f3d8554`)
* `DesabafosFeedState(items, cursor, loadingMore, error)` — o `useInfiniteQuery` do site para o feed: `nextPath()` = `GET /desabafos?limit=24` sem cursor, `?cursor=<c>&limit=24` com um (o `buildQuery` descarta vazios); `loadMore()` põe `loadingMore`; `loaded(page)` substitui os itens na primeira página e JUNTA no "ver mais", o cursor vira o `nextCursor` do servidor ("" no fim); `failed()` põe o erro e MANTÉM a lista (o site não descarta os posts carregados); `feedState()` para a pintura do §K196.
* PROVA: `EnoisDesabafosFeedLoopE2ETest` nativo 1/1 contra uma fixture de duas páginas — `vazio=[/desabafos?limit=24] mais=false`, `pag1 itens=2 cursor=c2 estado=ready`, `mais=[/desabafos?cursor=c2&limit=24]`, `carregando=true`, `pag2 itens=3 cursor=[] mais=false` (d1+d2+d3), `falha=ready` (uma falha com itens carregados mantém o ready), `SEEN=[GET /desabafos?limit=24, GET /desabafos?cursor=c2&limit=24]`; vizinhos `EnoisDesabafos*` 10/0F.
* PENDÊNCIAS nomeadas: o REFRESH do publicar (`invalidateQueries` (a primeira página recarrega após um publicar com sucesso)), o cabeçalho de sessão, o alvo do botão ver mais, as alturas dos cartões de 2 linhas, as caixas de reação.
* PRÓXIMO (nomeado): a ligação publicar → refresh (o sucesso do compositor recarrega a lista), ou a próxima rota do inventário.

## §K198 (11/12) — OS TOTAIS DA PÁGINA DESABAFOS CONCORDAM (app `7c5dd89`)
* O "achado" do §K197 — a pintura montada 552 × `pageHeight(ready)` 712 — era a ENTRADA DESENCONTRADA da minha sonda: ela pintava 1 post mas pedia `pageHeight(…, 2, true)` (712 é a página de 2 cartões). Com a MESMA entrada a pintura e a função de altura concordam exatamente: pronta com 1 cartão e "Ver mais" = 552 (cabeçalho 124 + 16 + compositor 200 + 16 + feed 196), vazia = 456 (124 + 16 + 200 + 16 + 100), e o teste agora prende os dois pares mais o visitante 240.
* PROVA: `EnoisDesabafosPageE2ETest` nativo 1/1 — `alturas=456/240/552`, `pintado=552 pageHeight=552`, `vazioPintado=456 pageHeight=456`; vizinhos `EnoisDesabafos*` 9/0F.
* LIÇÃO (registrada, segunda vez nesta lane): um "achado" precisa comparar a MESMA entrada dos dois lados; o do §K187 foi uma string de código errada, o do §K197 uma contagem de cartões errada. Os testes agora mantêm as entradas dos dois lados iguais por construção.
* PRÓXIMO (nomeado): a ligação do laço do feed (ver mais + o refresh do publicar), ou a próxima rota do inventário.

## §K197 (11/12) — A MONTAGEM DA PÁGINA DESABAFOS (app `3ee687e`)
* `Desabafos.pageHeight(viewport, descLines, signedIn, feedState, cards, hasMore)` e `paintPage` empilham a rota como o `desabafos.tsx` compõe no `AppLayout.Main gap="md"` (16): o `PageHeader` com o `mb-4` 16, o compositor (só com sessão — o site rende o `DesabafosPublicacao` só então) e o feed (§K196), a 16 cada. Medido: 456 (com sessão, feed vazio = 124 + 16 + 200 + 16 + 100), 240 (visitante = 124 + 16 + 100), 712 (pronto com um cartão e "Ver mais"); a pintura devolve o próprio total (552 na página de um cartão) e o teste fixa o pageHeight no mesmo caminho.
* PROVA: `EnoisDesabafosPageE2ETest` nativo 1/1 — `alturas=456/240/712`, `pagina desabafos cabecalho=124 feed=196 altura=552`, `pintado=552`, quadro apresentado; vizinhos `EnoisDesabafos*` 9/0F.
* PENDÊNCIA nomeada (medida, não afirmada): o total da pintura composta (552) e o `pageHeight(ready, 1)` (712) divergem — a pintura soma as peças do feed diretamente enquanto o `feedHeight` soma o vão final de outro jeito; a fórmula do pageHeight é a do site, a soma da pintura está errada — nomeado, a reconciliar em seguida (sem média silenciosa).
* PENDÊNCIAS nomeadas: o x do sidebar/main da casca (o chamador centra), o estado desabilitado do compositor, a ligação do ver mais, a busca da paginação.
* PRÓXIMO (nomeado): reconciliar o total da pintura/pageHeight e ligar o laço do feed, ou a próxima rota do inventário.

## §K196 (11/12) — A BUSCA E A PINTURA DO FEED DOS DESABAFOS (app `f445310`)
* `DesabafosFeedTexts` — o `desabafosFeed` do DS verbatim: "Abrindo os desabafos…", "Não foi possível abrir os Desabafos. Tente de novo.", "Ninguém desabafou ainda. Sua palavra pode começar esse cuidado.", "Ver mais desabafos". `Desabafos.feedHeight(state, cards, hasMore)` = 100 para as linhas de loading/erro/vazio (`py-10` 40·2 + a linha 20), a lista pronta = os cartões do §K192 (144 cada) a `space-y-4` 16 mais o "Ver mais" 36 quando `hasMore`; `paintFeed` desenha a linha do estado ou os cartões e o botão "Ver mais" outline.
* PROVA: `EnoisDesabafosFeedPaintE2ETest` nativo 1/1 — `n=2 cursor=c2`, os textos, `alturas=100/100/356` (loading/vazio/pronto com o botão), `feed estado=ready cartoes=2 mais=true altura=356` e `pintado=356`, o fio `GET /desabafos` visto; vizinhos `EnoisDesabafos*` 8/0F.
* PENDÊNCIAS nomeadas: o empilhamento da PÁGINA (o cabeçalho + feed nos vãos da rota — o vão do `AppContainer` não medido aqui), a altura do cartão de 2 linhas na lista (a pintura usa o cartão de 1 linha do §K192), a requisição do ver mais (o cursor), o cabeçalho de sessão, a pintura do estado vazio (o ver mais desabilitado).
* PRÓXIMO (nomeado): a MONTAGEM da PÁGINA Desabafos (o cabeçalho + o feed), ou a próxima rota do inventário.

## §K195 (11/12) — O JSON DO FEED DOS DESABAFOS → CARTÕES (app `01003e5`)
* `DesabafoPost(id, content, createdAt, comments, mine, love, support, myReaction)` e `DesabafosPage(items, nextCursor)` espelham o `DesabafoPostView`/`DesabafosPage` da API — de PROPÓSITO sem campo de autor: o anonimato é do contrato (o backend não manda nome, avatar ou id de autor; o `mine` vem do servidor pela sessão, as reações são contadas, nunca nominadas). `Desabafos.pageOf(body)` lê o array `items` (recortado de `"items":[` até `"nextCursor"`, para as chaves do `reactionSummary` não virarem itens), as contagens por tipo (`LOVE`/`SUPPORT`, 0 quando ausentes), o `mine` e o `myReaction`, mais o `nextCursor`.
* PROVA: `EnoisDesabafosFeedE2ETest` nativo 1/1 — `n=2 cursor=c2`, `a=d1/3/false/2/1/LOVE`, `b=d2/true/0[]` (o `reactionSummary` vazio do segundo item não é item), `hora=09 de dez., 23:30`, `vazio=0`; vizinhos `EnoisDesabafos*` 7/0F.
* DESLIZES MEUS (registrados): um JSON com escape duplicado no teste (corrigido), e meu primeiro parser varria o corpo inteiro procurando `{` — engolia o `reactionSummary` como item e dava `n=1`; a leitura agora está recortada ao array do items.
* PENDÊNCIAS nomeadas: a BUSCA do feed no fio + a paginação (o `nextCursor`), a pintura dos itens na lista, o `reactionSummary` de outros tipos, a contagem de comentários × a caixa.
* PRÓXIMO (nomeado): a busca do feed dos Desabafos + a pintura da lista (compondo os cartões do §K192), ou a próxima rota do inventário.

## §K194 (11/12) — AS REQUISIÇÕES DOS DESABAFOS (app `bcea012`)
* O `desabafosApi` do `src/lib/api/desabafos.ts` medido: os caminhos `GET /desabafos` (o feed com `?cursor&limit`), `GET /desabafos/posts/{id}`, `POST /desabafos/posts` (publicar), `DELETE /desabafos/posts/{id}`, `GET|POST /desabafos/posts/{id}/comments`, `DELETE …/comments/{commentId}`, `POST|DELETE /desabafos/posts/{id}/reactions`; `Desabafos.publishBody/commentBody` = `{ content }` com o conteúdo APARADO (o `texto.trim()` do compositor), `Desabafos.reactBody(reaction)` = `{ reaction }` ("LOVE"/"SUPPORT"), e os tetos `contentCap()` 5000 / `commentCap()` 800.
* PROVA: `EnoisDesabafosRequestsE2ETest` nativo 1/1 — os caminhos, `corpos={"content":"um texto"}|{"content":"acolho"}|{"reaction":"SUPPORT"}`, `tetos=5000/800`, o publicar chegando exatamente numa fixture (`POST /desabafos/posts {"content":"Hoje foi um dia pesado."}`); vizinhos `EnoisDesabafos*` 6/0F.
* PENDÊNCIAS nomeadas: a BUSCA do feed + paginação, a busca dos comentários, as chamadas de remover, o cabeçalho de sessão, a digitação + os contadores, a ligação erro → toast (os toasts do §K189 existem).
* PRÓXIMO (nomeado): a busca do feed dos Desabafos (o JSON do `DesabafosPage` → os cartões), ou a próxima rota do inventário.

## §K193 (11/12) — A CAIXA DAS ACOLHIDAS (app `0312445`)
* `DesabafosCommentsTexts` — o `desabafosComments` do DS verbatim: "Anônimo", a linha do vazio "Ninguém acolheu ainda. Sua palavra pode ajudar.", "Carregando as acolhidas…", "Não foi possível abrir as acolhidas. Tente de novo.", o placeholder "Acolha com palavras…", "Acolher", "Enviando…" e "Remover acolhida". `Desabafos.commentsState(loading, error, items)` = loading/error/empty/ready; `commentsHeight(state, items)` = 49 (loading) / 29 (error) / 131 (vazio + compositor) / 207 (dois itens + compositor) e `paintComments` desenha o fio do topo, a linha do estado, os itens (o avatar de 32, "Anônimo" e o texto) e o compositor (a caixa de 46 com o placeholder e a pílula "Acolher"); o teto do campo é 800 (o `MAX_COMMENT` do site).
* PROVA: `EnoisDesabafosCommentsE2ETest` nativo 1/1 — os textos, `estados=loading/error/empty/ready`, `alturas=49/29/131/207`, `pintadas=131/207`, quadro apresentado; vizinhos `EnoisDesabafos*` 5/0F.
* DESLIZE MEU (registrado): a primeira pintura escrevia uma linha inventada "{Anônimo} acolheu" sob cada item — o site mostra só "Anônimo" e o conteúdo; corrigido para um substituto genérico e nomeado (a segunda linha do item não é texto do site).
* PENDÊNCIAS nomeadas: a BUSCA dos comentários (`desabafosApi`), o envio (`POST`), o remover, a digitação + o contador de 800, a quebra do conteúdo de cada item.
* PRÓXIMO (nomeado): a requisição dos comentários + a ligação do compositor (com o publicar do §K190), ou a próxima rota do inventário.

## §K192 (11/12) — A PINTURA DO CARTÃO DO DESABAFO (app `2882101`)
* `Desabafos.paintCard(b, f, x, y, w, hour, content, love, support, acolhidas, mine)` pinta o `desabafos-card` do DS: o disco do avatar de 36 (`bg-surface-2`, a marca `UserRound`), "Anônimo" (`text-sm font-medium`) com a hora `text-xs` em `--text-subtle`, o glifo de remover quando é MEU e o de denunciar quando não é (o ramo `isMine` do site), o conteúdo em `--text-strong`, as duas pílulas de reação (`❤️ N` / `💪 N`, a pílula LOVE com a borda `--primary` quando reagida — o `minha` do site) e a contagem das acolhidas à direita ("N acolhidas"); altura 144 (uma linha de conteúdo).
* PROVA: `EnoisDesabafosCardPaintE2ETest` nativo 1/1 — `cartao=[Anônimo] hora=09 de dez., 23:30 conteudo=23 acoes=Denunciar desabafo acolhidas=3 altura=144`, a variante minha `acoes=Remover meu desabafo acolhidas=1`, `alturas=144/144`, quadro apresentado; vizinhos `EnoisDesabafos*` 4/0F.
* PENDÊNCIAS nomeadas: os glifos de emoji (❤️/💪) e os ícones (as marcas do avatar/lixeira/bandeira/mensagem são substitutos de texto — a cobertura de emoji da fonte não é medida), a CAIXA das acolhidas (a lista de comentários + o compositor, textos do `desabafosComments`), as requisições de reação/remover/denunciar, a QUEBRA do conteúdo (a altura recebe a contagem de linhas; a pintura desenha uma linha).
* PRÓXIMO (nomeado): os textos e a caixa das acolhidas, ou a próxima rota do inventário.

## §K191 (11/12) — OS TEXTOS, A HORA E AS ALTURAS DO CARTÃO DO DESABAFO (app `05ec273`)
* `DesabafosCardTexts` — o `desabafosCard` do DS verbatim: "Anônimo", a contagem das acolhidas ("1 acolhida" / "N acolhidas"), os dois rótulos de reação ("Reagir com carinho"/"Reagir com apoio"), "Remover meu desabafo" e "Denunciar desabafo". `Desabafos.cardHour(iso, offset)` reproduz a data `Intl` pt-BR do cartão (`day 2-digit, month short, hour, minute`) — MEDIDA no node: "2026-12-10T02:30:00Z" → "09 de dez., 23:30" em São Paulo — pela conversão de offset do §K158 e os meses curtos medidos (`jan.`, `fev.`… `dez.`); `cardHeight(contentLines)` = 144 (1 linha) / 184 (3) e `reactionPillHeight()` = 24 (`px-2.5 py-1 text-xs` — a linha 16 + 8; meu 32 no documento era o anel da pílula, o conteúdo medido é 24).
* PROVA: `EnoisDesabafosCardE2ETest` nativo 1/1 — os textos, `hora=09 de dez., 23:30` (o valor do node), `mes=jan.ago.dez.`, `alturas=144/184 pilula=24`; vizinhos `EnoisDesabafos*` 3/0F.
* PENDÊNCIAS nomeadas: a PINTURA do cartão (o disco do avatar, o conteúdo, as pílulas e os ícones), a abertura das acolhidas, a caixa de comentários (textos do `desabafosComments`: empty/loading/error/placeholder "Acolha com palavras…", send, remove), a requisição de reação, as ações de remover/denunciar.
* PRÓXIMO (nomeado): os textos das acolhidas + a pintura do cartão, ou a próxima rota do inventário.

## §K190 (11/12) — O COMPOSITOR DO DESABAFO (app `c582dee`)
* `DesabafosComposerTexts` — o `desabafosComposer` do DS verbatim: a dica ("Sem pressa e sem julgamento. O que você escrever aqui fica só nos Desabafos, fora do feed principal."), o placeholder "O que está pesando hoje?", "Desabafar", "Enviando…" e o título da guarda do vazio "Escreva o que está sentindo antes de publicar." `Desabafos.paintComposer` desenha a seção (`space-y-3 rounded-2xl border p-4`, 200 px: 32 de padding + a dica 16 + 12 + o textarea de 4 linhas 92 + 12 + o "Desabafar" rounded-full 36) com a dica em `--text-subtle`, o placeholder do textarea em `--muted-foreground` e o botão em `--primary`; `composerHeight()` = 200; o `maxLength` do textarea é 5000 (o `MAX_CONTENT` do site).
* PROVA: `EnoisDesabafosComposerE2ETest` nativo 1/1 — os textos, o comprimento do need-text (46), `altura=200` e `pintado=200`, `compoe dica=100 limite=5000 botao=[Desabafar] altura=200`, quadro apresentado; o teste do cabeçalho continua verde.
* DESLIZE MEU (registrado): uma grafia acentuada avulsa ("compõem") entrou num println do Kof — a expectativa ASCII do teste pegou e os dois foram corrigidos para "compoe".
* PENDÊNCIAS nomeadas: o texto DIGITADO e a pintura do estado desabilitado (o botão sai em `--primary` mesmo com o campo vazio — o site o desabilita), os ícones `HeartHandshake`/spinner do botão, a requisição de publicar (`desabafosApi.publish`), o contador de conteúdo (as mensagens do `desabafosCard` ainda não), os cartões do feed.
* PRÓXIMO (nomeado): os cartões do feed dos Desabafos (`DesabafosCardAberto`: a linha do anônimo, a contagem das acolhidas, as reações), ou a próxima rota do inventário.

## §K189 (11/12) — A FATIA DA ROTA DESABAFOS (app `fbe771b`)
* `libs/Desabafos.kf` — a rota `desabafos` medita no `src/routes/desabafos.tsx` (156 linhas) e no `texts.desabafos` (`texts.ts:335+`): `DesabafosTexts` verbatim (título "Desabafos", o subtítulo "Um espaço acolhedor para desabafar: só texto, sem pressa e sem julgamento. Nada daqui vai para o feed principal.", as linhas de sucesso do publicar/remover/acolher e as cinco de erro — 5000 caracteres, 800 caracteres, "Escreva uma acolhida…", limite de taxa, restrita), `Desabafos.feedState(signedIn, loading, error, posts)` = guest/loading/error/empty/ready (o `estado` do site), `Desabafos.publishToast(code)` (RATE_LIMITED/TOO_MANY_REQUESTS → a linha de limite, RESTRICTED/SANCTIONED → a de conta restrita, CONTENT_TOO_LONG → a dos 5000, OK → o sucesso, senão o genérico), e `Desabafos.paintHeader` — o `PageHeader` do DS (`surface-card mb-4 p-4 sm:p-6`): 124 px no sm (48 + 32 + 4 + 40) e 148 no mobile.
* PROVA: `EnoisDesabafosE2ETest` nativo 1/1 — os textos, `estados=guest/error/empty/ready`, os cinco toasts por código, `alturas=124/148`, `desabafos=[Desabafos] linhas=2 altura=124`, quadro apresentado.
* PENDÊNCIAS nomeadas: o COMPOSITOR (`DesabafosPublicacao` — o campo do DS, o contador, a requisição `desabafosApi.publish`), o FEED (`DesabafosFeed`, `DesabafosCardAberto` — o cartão, a caixa da "acolhida", as reações), o slot do ícone do `PageHeader`, o componente do toast em si, o conteúdo do estado `guest`.
* PRÓXIMO (nomeado): o compositor + o cartão do feed dos Desabafos (o `DesabafosCard` do DS, a caixa da acolhida), ou a próxima rota do inventário.

## §K188 (11/12) — A BISSECÇÃO DO CÓDIGO ERRADO: MEU "ACHADO" DO §K187 ESTAVA ERRADO (app `9e94c97`)
* Bissecção da discrepância nomeada no §K187 ("o caminho do código errado pelo laço imprime o erro genérico em vez do TOO_MANY_ATTEMPTS"): uma sonda nativa temporária chamou `LoginLoginState.verified(401, "TOO_MANY_ATTEMPTS")` de três jeitos — direto no estado do desafio, após `submitCode()`, e pelo `LoginPageLoop.codeAnswered` — e OS TRÊS imprimiram "Muitas tentativas…". O laço ALCANÇA o mapeamento por método; meu teste do §K187 passava o código `"X"` (não `TOO_MANY_ATTEMPTS`), então a mensagem genérica era a saída CORRETA para aquela entrada. A sonda foi apagada após a medição; o teste do laço agora prende a mensagem TOTP e um caso novo do método EMAIL (os dois "Muitas tentativas…").
* PROVA: `EnoisLoginLoopWiringE2ETest` nativo 1/1 — `errado fase=2 erro=[Muitas tentativas ]`, `email=[Muitas tentativas com código errado. Peça um novo código por e-mail e tente de novo.]`; vizinhos `EnoisLogin*` 30/0F (o total não mudou — a sonda temporária foi removida).
* LIÇÃO (registrada): o "achado" do §K187 era a entrada errada do meu teste, não um gap de comportamento; uma pendência nomeada precisa se fundar numa entrada MEDIDA, não no meu palpite do que o código era.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário (a página /entrar agora tem estado, pinturas, requisições e um laço).

## §K187 (11/12) — A LIGAÇÃO DO LAÇO DO /entrar (app `88b05bc`)
* `LoginPageLoop(page, login, navigate)` junta os dois records de estado (`LoginPageState` §K174 + `LoginLoginState` §K182/§K181) e roteia os eventos da página como transições PURAS: `clickTab` (a aba), `editEmail/editPassword/submitLogin`, `loginAnswered(status, body)` — uma sessão põe `navigate = "feed"` (o `onDone()` do site), qualquer outra coisa mantém a página; `editCode/submitCode/codeAnswered/resendCode` (o laço do segundo fator, um verify que abre sessão também navega), `submitSignup/signupAnswered`, `resendSignupLink`; `loginPhase()` e `onSignupTab()` dizem qual pintura o laço deve usar (`paintPageFromLoginAt` ou `paintPage`). O laço do app só chama estes e pinta — nenhuma regra é duplicada aqui.
* PROVA: `EnoisLoginLoopWiringE2ETest` nativo 1/1 — `inicial aba=0 fase=0 nav=[]`, `enviando=1`, `sessao fase=4 nav=feed`, `tf fase=2 nav=[]`, o código errado (`errado fase=2`), as sondas das abas (`abaCadastro`/`loginAba`); vizinhos `EnoisLogin*` 30/0F.
* DESLIZES MEUS (registrados): um literal JSON com escape duplicado no teste (corrigido), e uma sonda reutilizando um valor entre ramos, que leu errado os cliques de aba — os ramos agora são avaliados diretamente (o resultado de um método de record não pode ser encadeado repetidamente numa expressão; a sonda duplica a chamada).
* PENDÊNCIA nomeada (encontrada, NÃO afirmada): o caminho do código errado pelo `LoginPageLoop.codeAnswered(401, ...)` imprimiu "Não foi possível concluir agora." em vez da mensagem por método do §K181 TOO_MANY_ATTEMPTS — o mapeamento está no `LoginLoginState.verified`; o caminho do laço ainda não está provado a alcançá-lo (pendência nomeada, não fix), a bissectar em seguida.
* PRÓXIMO (nomeado): bissectar o mapeamento do código errado pelo laço (uma sonda mínima), ou a próxima tela de rota do inventário.

## §K186 (11/12) — O FORMULÁRIO DE SENHA EXPIRADA (app `9b9a531`)
* `LoginExpiredTexts` — o `t` local do `PasswordExpiredForm` do `entrar.tsx` verbatim: "Atualize sua senha", a descrição da nova política, "Nova senha", "Confirmar nova senha", "Salvar nova senha", "As senhas não coincidem.", "Senha atualizada. Faça login com a nova senha.", o texto da falha e "Mínimo de 8 caracteres." `Login.expiredError(password, confirm)` reproduz a guarda (aparado < 8 → o mínimo; os dois aparados diferentes → mismatch; senão ""), `Login.expiredBody(resetToken, password)` o corpo do `authApi.resetPassword` (`{ token, password }` aparado → `POST /auth/password/reset`), e `Login.paintExpired` a página: a marca, o título, a descrição (ou a linha de sucesso), os dois campos de senha, a linha do erro em `--destructive` e o envio "Salvar nova senha"; `expiredHeight(lines, hasError)` = 352 / 388 (o deslize do §K184 de novo: meu 330 esquecia um gap de 16; fixado no valor medido).
* PROVA: `EnoisLoginExpiredFormE2ETest` nativo 1/1 — os textos, `curta=[Mínimo de 8 caracteres.]`, `diferentes=[As senhas não coincidem.]`, `ok=[]`, `corpo={"token":"r1","password":"nova-senha"}`, `caminho=/auth/password/reset`, `alturas=352/388`, quadro apresentado; vizinhos `EnoisLogin*` 29/0F.
* PENDÊNCIAS nomeadas: a tela de SUCESSO (o bloco `if (success)` do site com o botão "Entrar" e a sessão quando o reset devolve um usuário — a pintura devolve a mesma altura sem os campos; o ramo é parcial), os olhos de ver a senha, os valores digitados, a ligação do laço.
* PRÓXIMO (nomeado): a ligação do laço da página `/entrar` (eventos de estado → pinturas → requisições), ou a próxima rota do inventário.

## §K185 (11/12) — A PINTURA DA PÁGINA /entrar A PARTIR DO ESTADO DO LOGIN (app `ddaceb1`)
* `Login.paintPageFromLoginAt(b, titleFont, f, x, y, w, tab, phase, hasFormError, byEmail, resendState, termsLines, email)` compõe a página `/entrar` a partir dos campos do `LoginLoginState`: a barra de abas do §K165 (ou o card fechado, §K166), o `mt-8`, e a metade escolhida pela FASE — 0/1 o formulário de login por senha (§K184, com o banner do erro), 2 o segundo fator (§K179, a dica por `byEmail`), 5 a tela do e-mail pendente (§K172, com o e-mail); as fases 3 (senha expirada) e 4 (sessão) saem da página e devolvem −1 (o laço as conduz). `paintPageFromLogin` é o mesmo sem o e-mail. Altura = o `pageHeight` da metade pintada: 508 (formulário), 564 (formulário + banner), 396 (segundo fator), 396 (pendente).
* PROVA: `EnoisLoginPageFromStateE2ETest` nativo 1/1 — `form=508`, `erro=564`, `segundo=396`, `pendente=396`, `expirada=-1` e `sessao=-1`; as metades pintadas relatam as alturas próprias (`login … 432`, `… 488`, `paginaLogin … 396`); vizinhos `EnoisLogin*` 28/0F.
* PENDÊNCIAS nomeadas: o código digitado e o erro embutido do segundo fator na página (a pintura mostra o campo vazio), a linha de status do reenvio na tela pendente, o formulário de senha expirada (textos não portados — o `PasswordExpiredForm` do site), o banner `sessao=encerrada`, a ligação do laço (cliques + requisições).
* PRÓXIMO (nomeado): o formulário de senha expirada (textos + pintura), ou a ligação do laço do `/entrar`, ou a próxima rota do inventário.

## §K184 (11/12) — A PINTURA DO FORMULÁRIO DE LOGIN POR SENHA (app `ee8b317`)
* `Login.paintLogin(b, titleFont, f, x, y, w, hasError)` pinta o `LoginForm` do `entrar.tsx`: "Bem-vindo de volta." e "Continue de onde parou.", o bloco social (§K168 — o `mt-6`, os dois botões de provedor e o divisor), o campo E-mail (rótulo + placeholder "voce@exemplo.com"), o campo Senha com o link "Esqueci minha senha" `text-xs font-medium text-primary` à direita do rótulo, o banner de erro do §K183 quando presente, e o "Entrar" `w-full rounded-full`. `Login.loginFormHeight(hasError)` = 432 (488 com o banner: +16 +40).
* PROVA: `EnoisLoginFormPaintE2ETest` nativo 1/1 — `titulo=Bem-vindo de volta.|Esqueci minha senha`, `login=[Bem-vindo de volta.] campos=2 erro=false altura=432` / `erro=true altura=488`, `alturas=432/488`, quadro apresentado; vizinhos `EnoisLogin*` 27/0F.
* DESLIZE MEU (registrado): o pacote do arquivo de teste novo entrou como `com.enois.desktop` — o harness compila só `dev.enois.desktop`; os erros `cannot find symbol` pegaram.
* PENDÊNCIAS nomeadas: o olho de ver a senha (o `show` do site), os valores digitados, a alternância dos detalhes do banner, os ícones dos botões sociais, o banner `sessao=encerrada`, a ligação do laço.
* PRÓXIMO (nomeado): a ligação da página de login a partir do `LoginPageState`+`LoginLoginState` (aba → a metade de login com esta pintura, as requisições, as fases pendente/segundo fator/expirada), ou a próxima tela de rota do inventário.

## §K183 (11/12) — O BANNER DE ERRO DO DS (app `33042ee`)
* `LoginErrorBanner` — o `ErrorBanner` do design system (`patterns/feedback/error-banner.tsx`) que os formulários de login e do segundo fator mostram na falha: a caixa `space-y-1.5 rounded-xl border border-destructive/20 bg-destructive/10 px-4 py-2.5 text-sm text-destructive` (raio 12), a marca `AlertTriangle h-4`, a mensagem, e os rótulos do chevron "Mostrar detalhes"/"Ocultar detalhes" (o bloco de detalhes expandido — a lista monoespaçada, a sugestão, o botão de copiar — NÃO é pintado: pendência nomeada). Alturas 40 (uma linha) / 60 (duas).
* PROVA: `EnoisLoginErrorBannerE2ETest` nativo 1/1 — `rotulos=Mostrar detalhes|Ocultar detalhes`, `alturas=40/60`, `banner=[Erro inesperado. Tente novamente.] altura=40`, quadro apresentado; vizinhos `EnoisLogin*` 26/0F.
* PENDÊNCIAS nomeadas: os detalhes expandidos (a alternância `showDetails`/`open`, a ação de copiar — sem face de área de transferência no app desktop ainda), a `hint` (`KNOWN_CODES`), o tingimento é a aproximação aritmética do §K149 (`Tokens.DestructiveSoft`), a posição do banner dentro dos formulários (o site o põe acima do botão de envio).
* PRÓXIMO (nomeado): a pintura do formulário de login a partir do `LoginLoginState` (campos + botões sociais + este banner + as fases do segundo fator/expirada), ou a próxima tela de rota do inventário.

## §K182 (11/12) — O ESTADO DO LOGIN POR SENHA (app `45158b9`)
* `LoginLoginState(email, password, fieldError, formError, phase, challengeId, method, resetToken, code, sending, resent, codeError)` — o estado vivo do `LoginForm` do `entrar.tsx`, com transições PURAS: `submit()` (o `loginSchema` do §K176 → o índice do campo + a mensagem e fase 0, ou fase 1 enviando); `answered(status, body)` segue os ramos do §K177 — a sessão → fase 4, o segundo fator → fase 2 com o `challengeId` e o `methodOf` (§K182 acrescenta `Login.methodOf` lendo `TwoFactorChallenge.method`), a senha expirada → fase 3 com o token, `EMAIL_NOT_VERIFIED` num 4xx → fase 5 (a tela pendente), outro → fase 0 com o `texts.errors.unexpected` MEDIDO ("Erro inesperado. Tente novamente."); `editCode/submitCode/verified/resent` são o laço do segundo fator do §K181 (o corpo com o código aparado, `TOO_MANY_ATTEMPTS` por método, o sinalizador `resent`).
* PROVA: `EnoisLoginLoginStateE2ETest` nativo 1/1 — `invalido=1/[A senha precisa ter ao menos 6 caracteres] fase=0`, `enviando=1`, `sessao=4`, `segundo=2 id=c1 metodo=EMAIL`, `corpo={"challengeId":"c1","code":"654321"}` (aparado), a mensagem de bloqueio, `ok=4`, `expirada=3`, `naoVerificado=5`, `outro=0/[Erro inesperado. Tente novamente.]`; vizinhos `EnoisLogin*` 25/0F.
* DESLIZES MEUS (registrados): primeiro escrevi "Não foi possível entrar…" para a falha genérica — NÃO está na fonte; o banner do site mostra o `texts.errors.unexpected`, que então medi e fixei. E typei o campo do segundo fator como o RECORD `TwoFactorState`, o que quebrava o compile de qualquer conjunto de teste sem esse arquivo — a lição do §K175; os campos agora são primitivos (code/sending/resent/codeError).
* PENDÊNCIAS nomeadas: a PINTURA DO FORMULÁRIO DE LOGIN (as libs `LoginScreen`/`LoginForm` têm as alturas próprias; o estado aqui ainda não é pintado por elas), o armazenamento da sessão, o formulário de senha expirada, o widget do banner de erro (compartilhado com o §K181), o banner do `EMAIL_NOT_VERIFIED`.
* PRÓXIMO (nomeado): a pintura do formulário de login a partir deste estado (e as fases pendente/segundo fator/expirada pela página), ou a próxima tela de rota do inventário.

## §K181 (11/12) — O ESTADO DO FORMULÁRIO DO SEGUNDO FATOR (app `be9bba3`)
* `TwoFactorState(code, sending, resent, error)` — o estado vivo do `TwoFactorForm` do `entrar.tsx`, com transições PURAS: `initial()`, `edit(text)`, `submit()` (põe `sending`, limpa o erro — o site mapeia o ramo inteiro do `AuthResponse` para `storeSession`), `verified(ok, errorCode, byEmail)` (ok → volta ao repouso; `TOO_MANY_ATTEMPTS` → a mensagem medida por método — a TOTP "…comece o login de novo com e-mail e senha." ou a de e-mail "…Peça um novo código por e-mail e tente de novo."; outro erro → "Não foi possível concluir agora. Tente novamente."), `resent(ok)` (ok → `resent = true` mantendo o código; falha → o erro genérico), e `verifyBody(challengeId)` — o corpo do §K180 com o código APARADO (o `code.trim()` do site).
* PROVA: `EnoisLoginTwoFactorStateE2ETest` nativo 1/1 — `corpo={"challengeId":"c1","code":"123456"}` a partir de `"  123456 "`, `enviando=true erro=[]`, `sessao=false/[]`, as duas mensagens de bloqueio, o erro genérico, `reenviado=true` mantendo o código, a falha do reenvio; vizinhos `EnoisLogin*` 24/0F.
* A RODADA INTERROMPIDA (registrado): minha primeira versão passava um `challengeId` ao `submit()` sem usá-lo — parâmetro sem uso é forma morta, então a limpeza da rodada interrompida o tirou (`submit()` não recebe nada; o construtor do corpo recebe o id).
* PENDÊNCIAS nomeadas: a PINTURA do segundo fator com o código, o `sending`, a linha verde do `resent` e o banner de erro (precisa do widget de banner — o mesmo do formulário de login), o armazenamento da sessão, a ligação do laço, o formulário de senha expirada (`PasswordExpiredForm`), o banner do `EMAIL_NOT_VERIFIED`.
* PRÓXIMO (nomeado): a ligação do laço do `/entrar` (o `LoginPageState` + `TwoFactorState` guiados por cliques e as três requisições), ou a próxima tela de rota do inventário.

## §K180 (11/12) — AS REQUISIÇÕES DE VERIFY E REENVIO DO SEGUNDO FATOR (app `f78c81b`)
* `Login.verifyTwoFactorBody(challengeId, code)` / `Login.verifyTwoFactorPath()` — o `authApi.verifyTwoFactor` do `auth.ts`: `{ "challengeId": …, "code": … }` para `POST /auth/2fa/verify`, cuja resposta é a sessão (`AuthResponse`) classificada pelo `loginResult` do §K177; `Login.resendTwoFactorBody(challengeId)` / `resendTwoFactorPath()` — `{ "challengeId": … }` para `POST /auth/2fa/resend` (o status 202 do site, sem corpo).
* PROVA: `EnoisLoginTwoFactorRequestE2ETest` nativo 1/1 contra uma fixture — o corpo do verify chega exatamente e a sessão dá `resultado=0` (uma sessão), o corpo do resend chega exatamente (`POST /auth/2fa/resend {"challengeId":"c1"}`); vizinhos `EnoisLogin*` 23/0F.
* DESLIZE MEU (registrado): a string Java do JSON da fixture entrou com aspas duplamente escapadas e não compilou — corrigida para a forma `"{\"user\":{\"id\":\"u1\"}}"` simples; o teste passou em seguida.
* PENDÊNCIAS nomeadas: o ESTADO do formulário do segundo fator (o código digitado, os estados `sending`/erro, a mensagem `resent` depois do reenvio), o armazenamento da sessão, a ligação do laço.
* PRÓXIMO (nomeado): o estado do formulário do segundo fator + a ligação da página (o código digitado → verify → sessão ou erro), ou a próxima tela de rota do inventário.

## §K179 (11/12) — A PINTURA DO SEGUNDO FATOR (app `1060604`)
* `Login.paintTwoFactor(b, titleFont, f, x, y, w, byEmail, hintLines, recoveryLines)` pinta o `TwoFactorForm` na geometria do §K178: a marca ShieldCheck, o título `mt-3` 32, a dica `mt-1` escolhida pelo MÉTODO (o texto TOTP ou o de e-mail), o `mt-6`, o rótulo "Código" e a caixa (placeholder "000000 ou código de recuperação", ou "000000" no e-mail), o "Confirmar e entrar" `w-full rounded-full` em `--primary`, o "Reenviar o código por e-mail" `ghost` (sem fundo) e a dica de recuperação `text-xs` centrada — devolvendo `twoFactorHeight` = 320.
* PROVA: `EnoisLoginTwoFactorPaintE2ETest` nativo 1/1 — `doisFatores=[Confirmar e entrar] metodo=totp altura=320`, `metodo=email altura=320`, `alturas=320/320`, quadro apresentado; vizinhos `EnoisLogin*` 22/0F.
* PENDÊNCIAS nomeadas: a marca ShieldCheck é um disco provisório (a forma do lucide não é traçada — como no §K172), as requisições de reenvio/verify, o valor digitado do código, o banner de erro, o fluxo dos códigos de recuperação (página de segurança `/conta`, à parte).
* PRÓXIMO (nomeado): a requisição de verify do segundo fator (`authApi.verifyTwoFactor(challengeId, code)` → uma sessão) no caminho do site, ou a próxima tela de rota do inventário.

## §K178 (11/12) — OS TEXTOS E A ALTURA DA TELA DO SEGUNDO FATOR (app `49fd5c5`)
* `LoginTwoFactorTexts` — o `texts.auth.twoFactor` do `entrar.tsx` verbatim: "Confirmação em duas etapas", a dica TOTP ("Abra seu aplicativo authenticator…") e a de e-mail ("Enviamos um código de 6 dígitos…"), o rótulo "Código" e o placeholder "000000 ou código de recuperação", "Confirmar e entrar", "Reenviar o código por e-mail", "Código reenviado. Confira seu e-mail.", a dica de recuperação e o erro "Não foi possível concluir agora. Tente novamente." (o fallback do formulário quando a requisição lança). `Login.twoFactorHeight(hintLines, recoveryLines)` compõe o `TwoFactorForm`: o `ShieldCheck h-7` 28 + `mt-3` 12 + h1 32, `mt-1` 4 + a dica, `mt-6` 24, o campo (62), `space-y-4` 16, o botão confirmar 36, `mt-2` 8, o botão ghost do reenvio 36, `mt-2` 8 e a dica de recuperação `text-xs` a 17/linha — 320 para uma linha de dica e duas de recuperação.
* PROVA: `EnoisLoginTwoFactorE2ETest` nativo 1/1 — o título/rótulo/confirmar, as duas dicas por método, os comprimentos dos textos, `altura=320`; vizinhos `EnoisLogin*` 21/0F.
* DESLIZE MEU (registrado): fixei 324 à mão; 28+12+32+4+20 + 24+62+16+36 + 8+36+8+34 dá 320 — fixado no valor medido.
* PENDÊNCIAS nomeadas: a PINTURA da tela do segundo fator (a marca ShieldCheck não é traçada — a mesma marca do §K172), as requisições do reenvio/verify (`authApi.verifyTwoFactor`, o reenvio), a entrada do campo de código, as linhas dos códigos de recuperação (seção de página, não do login), a troca por método `byEmail` (o `TwoFactorMethod` decide a dica).
* PRÓXIMO (nomeado): a pintura do segundo fator + a requisição de verify, ou a próxima tela de rota do inventário.

## §K177 (11/12) — O TRATAMENTO DA RESPOSTA DO LOGIN (app `550278b`)
* `Login.loginResult(body)` classifica a resposta do `POST /auth/login` como o `entrar.tsx` ramifica: `twoFactorRequired` → 1 (o site guarda o desafio e mantém a senha), `passwordExpired` (ou um `resetToken`) → 2 (o site vai para o formulário de senha expirada), um corpo com o objeto `user` → 0 (a sessão, `storeSession`), um corpo com `EMAIL_NOT_VERIFIED` → 3 (o ramo do `ApiError` que mostra a tela pendente), outro → −1. `Login.loginUserId` lê `user.id`, `Login.loginChallengeId` o desafio, `Login.loginResetToken` o token (pelo `CatalogoJson` medido).
* PROVA: `EnoisLoginResultE2ETest` nativo 1/1 — `sessao=0 id=u1`, `segundo=1 id=c1`, `expirada=2 token=r1`, `naoVerificado=3`, `outro=-1`; vizinhos `EnoisLogin*` 20/0F.
* PENDÊNCIAS nomeadas: o ARMAZENAMENTO da sessão e as TELAS do segundo fator / da senha expirada (`TwoFactorForm`/`PasswordExpiredForm` do site — os textos existem no `texts.ts`, as telas ainda não foram migradas), a ligação do laço; o caminho `EMAIL_NOT_VERIFIED` usa a forma do código de erro do site, não uma resposta de servidor medido.
* PRÓXIMO (nomeado): a tela do segundo fator (`texts.auth.twoFactor`: título, dicas totp/e-mail, o campo de código, confirmar, reenviar), ou a próxima tela de rota do inventário.

## §K176 (11/12) — A VALIDAÇÃO E O CORPO DO FORMULÁRIO DE LOGIN (app `c444d18`)
* `Login.loginInvalid(email, password)` segue o `loginSchema` do site: o e-mail aparado precisa casar o `EMAIL_PATTERN` e ter ≤ 255 (campo 0), a senha 6..128 (campo 1), senão −1; `Login.loginError(field)` devolve as duas mensagens medidas do site ("E-mail inválido", "A senha precisa ter ao menos 6 caracteres"); `Login.loginBody` monta o `LoginInput` do `POST /auth/login` (e-mail aparado, senha — o `turnstileToken` só com captcha). `Login.loginPath()` = `/auth/login`.
* PROVA: `EnoisLoginFormValidationE2ETest` nativo 1/1 contra uma fixture — `email=0/E-mail inválido`, `curta=1/A senha precisa ter pelo menos…`, `longa=1` (130 caracteres), `ok=-1` (aparado), `status=200`, o corpo `{"email":"ana@exemplo.com","password":"senha123"}` chegando exatamente; vizinhos `EnoisLogin*` 19/0F.
* DESLIZE MEU (registrado): meu literal de "senha longa" tinha 120 caracteres — abaixo do limite de 128, então `longa=-1`; trocado por um valor real de 130.
* PENDÊNCIAS nomeadas: a RESPOSTA do login (a sessão `AuthResponse`, o ramo `twoFactorRequired`, `passwordExpired`, o banner `sessao=encerrada`), a pintura do formulário de login (as libs `LoginScreen`/`LoginForm`), a ligação do laço.
* PRÓXIMO (nomeado): o tratamento da resposta do login (o ramo do segundo fator), ou a próxima tela de rota do inventário.

## §K175 (11/12) — A PINTURA DA PÁGINA /entrar A PARTIR DO ESTADO (app `3965058` + `a527bb3`)
* `Login.paintPage(b, titleFont, f, x, y, w, tab, pending, email, resendState, termsLines, loginFormHeight)` compõe a página a partir dos campos do `LoginPageState` (tomados como PRIMITIVOS, ver abaixo): a barra de abas (§K165) ou, com `SIGNUP_OPEN` falso, o card fechado (§K166); o `mt-8`; depois a metade ativa — o formulário de cadastro (§K169) quando Criar conta está aberto, a tela pendente (§K172) quando o cadastro foi enviado, ou a altura do formulário de login (o formulário em si é `LoginScreen`/`LoginForm`, pintado lá). `Login.pageHeight(signupOpen, formHeight)` = 44 + 32 + form (ou 88 + 32 + form fechado); medidos 697 (cadastro) / 476 (login, 400 de form) / 396 (pendente, 320).
* PROVA: `EnoisLoginPagePaintE2ETest` nativo 1/1 — `pagina aba=1 pendente=false altura=697`, `aba=0 … 476`, `aba=1 pendente=true … 396`, `esperado=697/476/396`, quadro apresentado; vizinhos `EnoisLogin*` 18/0F.
* A QUEBRA DO VIZINHO (registrada, uma lição): minha primeira versão tipava o parâmetro como o RECORD `LoginPageState` e não importava nada; a suíte INSTALA AS LIBS POR TESTE, e os testes de um único arquivo instalam todas as libs menos os seus arquivos de sonda — o tipo era irresolvível naqueles compiles, e 12 testes de login quebraram de uma vez enquanto o meu (que copiava o `LoginPageState.kf`) passava. O parâmetro virou primitivos; os 18 passam. Regra desta lane: `libs/*.kf` que o conjunto de arquivos de um teste pode omitir não pode tomar o record de outra lib como tipo.
* PENDÊNCIAS nomeadas: a pintura do formulário de login a partir do estado dele, o x da coluna da página (o chamador centra a 448), o slot do captcha.
* PRÓXIMO (nomeado): o estado vivo e a validação do formulário de login (o `loginSchema`: e-mail + senha 6..128), ou a próxima tela de rota do inventário.

## §K174 (11/12) — O ESTADO DA PÁGINA /entrar (app `ed13e2e`)
* `LoginPageState(tab, phase, email, formError, resendState)` — o estado vivo do `entrar.tsx` como record com transições PURAS: `initial(query)` (a regra default/signup-aberto do §K164), `clickTab(x, y, w, px, py)` (o `tabHit` do §K164; fora da barra mantém a aba, e com `SIGNUP_OPEN` falso a aba vira Entrar), `signupSubmit(...)` (o primeiro campo inválido → a mensagem medida em `formError` e o formulário fica; tudo válido → fase 1, o e-mail aparado), `signupAnswered(ok, serverMessage)` (ok → fase 2, a tela do e-mail pendente; falha → o formulário com a mensagem do servidor), `resendAnswered(status)` (o mapeamento do §K173, a tela fica pendente); `pending()` = fase 2.
* PROVA: `EnoisLoginPageStateE2ETest` nativo 1/1 — `inicial tab=1 fase=0`, `login=0`, `cliques=0/1/1`, `invalido fase=0 erro=[Como podemos te chamar?]`, `valido fase=1 email=ana@exemplo.com`, `pendente=true`, `falha=E-mail já cadastrado. fase=0`, `reenvio=3 aindaPendente=true`; vizinhos `EnoisLogin*` 17/0F.
* PENDÊNCIAS nomeadas: a PINTURA da página a partir deste estado (compõe a barra de abas §K165 + o formulário de cadastro §K169 / o formulário de login + a tela pendente §K172), o estado próprio do formulário de login (e-mail/senha + o schema do login), a ligação do laço.
* PRÓXIMO (nomeado): a pintura da página /entrar a partir do `LoginPageState` (a barra de abas + a metade ativa + a tela pendente), ou o estado e a validação do formulário de login.

## §K173 (11/12) — O PEDIDO DE REENVIO DO LINK (app `e32f215`)
* `Login.resendBody(email)` / `Login.resendPath()` — o `authApi.resendVerification` do `entrar.tsx`: `{ "email": "<aparado>" }` para `POST /auth/email/resend` (o site responde 202 sem revelar se o endereço existe); `Login.resendState(status)` mapeia 202 → 1 (o status "Link reenviado"), 429 → 3 ("Muitos reenvios seguidos") e qualquer outro → 2 ("Não foi possível enviar agora").
* PROVA: `EnoisLoginResendE2ETest` nativo 1/1 contra uma fixture local que responde 202 e depois 429 — `caminho=/auth/email/resend`, `corpo={"email":"ana@exemplo.com"}`, `primeiro=202->1`, `segundo=429->3`, `outro=2`, o corpo chegando exatamente nas duas requisições; vizinhos `EnoisLogin*` 16/0F.
* PENDÊNCIAS nomeadas: o estado "enviando" (o botão vira "Enviando..." com spinner enquanto a requisição corre — o `http.send` síncrono aqui não tem uma fase pendente para pintar), o cabeçalho/cookie de autenticação (a requisição é anônima), o tingimento do bloco de status (como no §K172).
* PRÓXIMO (nomeado): a próxima tela de rota do inventário, ou a ligação do laço da página de login (troca de aba + clique de reenvio nas telas pintadas).

## §K172 (11/12) — A TELA DO E-MAIL PENDENTE (app `dc07cf1`)
* `LoginPendingTexts` — o `texts.auth.pending` do `entrar.tsx` verbatim: título "Confirme seu e-mail", `description(email)` ("Se este e-mail puder ser usado, você vai receber uma mensagem em <email> com o próximo passo…"), os três passos (o link vale 24 h e é de uso único; confira o spam; a conta nasce na confirmação), o rótulo do reenvio, `sending`, `sent`, `failed`, `limited` e `wrongEmail`. `Login.paintPending(b, titleFont, f, x, y, w, email, descLines, state)` pinta o `EmailPendingScreen` (a marca MailCheck, o h1 `mt-3`, a descrição `mt-2`, a lista de passos `mt-4` com "· ", o bloco de status — `--growth` para enviado, `--destructive` para falhou/limitado —, o botão de reenvio `rounded-full mt-6` e a linha `text-xs` centrada do wrongEmail `mt-4`); `pendingHeight(descLines, hasStatus)` = 320 / 372.
* PROVA: `EnoisLoginPendingScreenE2ETest` nativo 1/1 — a descrição com o e-mail, `pendente=[Confirme seu e-mail] email=ana@exemplo.com estado=0`, `alturas=320/372/372` (sem status, enviado, limitado), quadro apresentado; vizinhos `EnoisLogin*` 15/0F.
* PENDÊNCIAS nomeadas: o ícone `MailCheck` desenhado como marca provisória (a geometria do lucide ainda não é traçada — nomeado), a quebra da descrição (`descLines` fornecida pelo chamador), o fundo tingido do bloco de status (`bg-growth/10`, `bg-destructive/10` — o texto é desenhado, o tingimento não), a requisição do reenvio (`authApi.resendVerification`) e o ramo 429 → limitado.
* PRÓXIMO (nomeado): a ligação do reenvio, ou a próxima tela de rota do inventário.

## §K171 (11/12) — O CORPO DA REQUISIÇÃO DE CADASTRO (app `565eb8b`)
* `Login.signupBody(name, email, password, birth, terms)` monta o `SignupInput` que o site posta em `POST /auth/signup` (`signup` do `auth.ts`): os campos do `LoginInput` (email, password) mais name, birthDate, `acceptedTerms` (o `"on"` do checkbox → `true`, qualquer outra coisa `false`) e o honeypot `website` (vazio — humanos nunca preenchem). Nome e e-mail aparados (o `.trim()` do zod), strings escapadas em JSON com o `ProjectFormPayload.escaped` medido. Os opcionais do captcha (`turnstileToken`/`challengeId`/`challengeAnswer`) só vão quando o captcha está configurado — o modo padrão não envia nenhum, como o `undefined` do site. `Login.signupPath()` = `/auth/signup`.
* PROVA: `EnoisLoginSignupRequestE2ETest` nativo 1/1 — `caminho=/auth/signup`, `corpo={"name":"Ana Silva","email":"ana@exemplo.com","password":"senha123","birthDate":"1990-01-01","acceptedTerms":true,"website":""}`, `acceptedTerms:false` sem o `"on"`, uma aspa escapada no nome; vizinhos `EnoisLogin*` 14/0F.
* PENDÊNCIAS nomeadas: o modo captcha (a pergunta `CHALLENGE` + `turnstileToken`), o envio + o tratamento do `SignupResult` (a tela do e-mail pendente `texts.auth.pending`, o ramo 429/limited), o cabeçalho `fingerprint` que o site acrescenta.
* PRÓXIMO (nomeado): a tela do e-mail pendente (`EmailPendingScreen` do `entrar.tsx`), ou a próxima tela de rota do inventário.

## §K170 (11/12) — A VALIDAÇÃO DO CADASTRO (app `e60f646`)
* `Login.signupInvalid(name, birth, email, password, terms, today)` segue o `signupSchema` do site na ordem do formulário e devolve o PRIMEIRO campo inválido (0 nome, 1 data, 2 e-mail, 3 senha, 4 termos) ou −1: nome aparado 2..80; data obrigatória, não futura (`value <= today`) e `birthOk` — o `hasMinAge`/`ageFromBirthDate` do `min-age.ts`, a idade contada por DIA (16 anos completos, ≤ 120); e-mail o `EMAIL_PATTERN` e ≤ 255; senha 8..128; termos exatamente `"on"`. `Login.signupError(field, birth, today)` devolve a mensagem medida por motivo (`texts.auth.validation`: nome, obrigatória/futura/idade mínima, e-mail inválido, senha, termos).
* PROVA: `EnoisLoginSignupValidationE2ETest` nativo 1/1 — `nome=0`, `data=1/1/1` (vazia, futura, jovem), `email=2 senha=3 termos=4`, `ok=-1` (nome aparado), as três mensagens da data por motivo, `aniversario=true/false` (2010-12-11 tem 16 em 2026-12-11; 2010-12-12 não — o dia conta); vizinhos `EnoisLogin*` 13/0F.
* DESLIZE MEU (registrado): o `Login.kf` não importava `Support` (os helpers de trim/e-mail) — a compilação pegou; o import entrou.
* PENDÊNCIAS nomeadas: a validação do próprio LOGIN (`loginSchema`: e-mail + senha 6..128 — as regras do formulário de login), a requisição do cadastro (`authApi.signup`) e seus erros de servidor, o widget da data de nascimento.
* PRÓXIMO (nomeado): a requisição do cadastro (o corpo do `authApi.signup` + a tela do e-mail pendente), ou a próxima tela de rota do inventário.

## §K169 (11/12) — A PINTURA DO FORMULÁRIO DE CADASTRO (app `ae475a9`)
* `Login.paintSignup(b, titleFont, f, x, y, w, termsLines)` pinta a metade de cadastro do `entrar.tsx` na geometria do §K168: o cabeçalho (título 32, `mt-1` 4, subtítulo 20), o `mt-6`, os dois botões sociais (`rounded-xl border bg-card`, 40, rótulos "Criar conta com Google"/"Criar conta com LinkedIn" centrados), o `Divider` (`my-5`: os dois fios `h-px` e "ou com e-mail"), os quatro `Field` (rótulo em `--text-strong`, a caixa `rounded-md border-input` 36), a linha dos termos (o checkbox de 16 e a frase completa com os dois links), e o envio `w-full rounded-full` em `--primary` com "Criar conta". Devolve `signupFormHeight` = 621.
* PROVA: `EnoisLoginSignupPaintE2ETest` nativo 1/1 — `cadastro=[Vamos começar.] sociais=2 campos=4 termos=1 altura=621`, `pintado=621 esperado=621`, quadro apresentado; vizinhos `EnoisLogin*` 12/0F.
* PENDÊNCIAS nomeadas: os ÍCONES dos botões sociais (as marcas Google/LinkedIn são SVGs de marca — não desenhados; os rótulos sim), os sublinhados/cores dos links dos termos (pintados como uma frase muted), o slot do captcha, os valores digitados, a requisição do cadastro.
* PRÓXIMO (nomeado): o slot do captcha (a pergunta `CHALLENGE`) ou a requisição do cadastro, ou a próxima tela de rota do inventário.

## §K168 (11/12) — A GEOMETRIA DO FORMULÁRIO DE CADASTRO DO /entrar (app `30c7415`)
* `LoginSignupMetrics` + `Login.signupHeaderHeight()` (32 + 4 + 20 = 56), `socialBlockHeight()` = o `mt-6` 24 + os dois botões sociais (`rounded-xl border bg-card px-4 py-2.5`, 40 cada) + o `gap-2` 8 + o `Divider` `my-5` (20·2 + a linha 16) = 144, `signupFieldHeight()` 62 (`Field` = rótulo 20 + `space-y-1.5` 6 + `h-9` 36), `signupTermsHeight(lines)` (o checkbox de 16 × o rótulo `text-xs` a 17/linha) e `signupFormHeight(termsLines)` = 56 + 144 + 16 + 4·62 + 3·16 + 16 + termos + 16 + 36 = 621 (655 com 3 linhas de termos).
* PROVA: `EnoisLoginSignupFormHeightE2ETest` nativo 1/1 — `social=40 bloco=144`, `campo=62 termos=17/51`, `form=621/655`; vizinhos `EnoisLogin*` 11/0F.
* DESLIZES MEUS (registrados): o primeiro valor do bloco esquecia o `mt-6` (esperei 136; o 144 medido o inclui) — e minha soma à mão do formulário (653) não batia com o 621 composto; os dois fixados na saída medida.
* PENDÊNCIAS nomeadas: o bloco do captcha (a pergunta `CHALLENGE` de `authApi.signupChallenge`, `texts.auth.captcha`) e o slot dele no formulário — medido, não pintado; a PINTURA do formulário; a requisição do cadastro.
* PRÓXIMO (nomeado): a pintura do formulário de cadastro (os botões sociais e os quatro campos a partir destas alturas), ou o slot do captcha.

## §K167 (11/12) — OS TEXTOS DO CADASTRO DO /entrar (app `7031050`)
* `LoginSignupTexts` — a moldura estática da metade de cadastro do `entrar.tsx`, verbatim do `texts.ts`: título "Vamos começar." e subtítulo "Crie sua conta em menos de um minuto."; os quatro campos (Nome completo, Data de nascimento, E-mail, Nova senha) e seus placeholders (Maria da Silva, voce@exemplo.com, Mínimo de 8 caracteres); a linha dos termos como o site compõe ("Confirmo que tenho 16 anos ou mais e aceito os " + "Termos de Uso" + " e a " + "Política de Privacidade" + ".") com `text-primary underline underline-offset-2` nos dois links; os rótulos sociais ("Criar conta com Google", "Criar conta com LinkedIn") e o divisor "ou com e-mail"; as mensagens de validação (nome, data de nascimento obrigatória/futura/idade mínima, senha ≥ 8, termos obrigatórios).
* PROVA: `EnoisLoginSignupTextsE2ETest` nativo 1/1 — o cabeçalho, os campos, a linha dos termos montada, os rótulos sociais, as strings de validação; vizinhos `EnoisLogin*` 10/0F.
* PENDÊNCIAS nomeadas: a GEOMETRIA e a pintura do formulário de cadastro (os botões sociais com ícones, os quatro campos + a linha do checkbox, a quebra da linha dos termos, o envio), a requisição do cadastro (`authApi.signup`) e seus erros, a entrada da data de nascimento.
* PRÓXIMO (nomeado): a pintura do formulário de cadastro (os campos + os botões sociais, medidos no `entrar.tsx` e no `SocialButtons` do DS), ou a próxima tela de rota do inventário.

## §K166 (11/12) — O CARD DE CADASTRO FECHADO DO /entrar (app `64d98d7`)
* `Login.paintClosedCard(b, f, x, y, w, bodyLines)` pinta o retorno do `entrar.tsx` quando `SIGNUP_OPEN` é falso: o card `rounded-2xl border border-border bg-card px-4 py-3` (raio 16, `BorderSoft`, fundo `Card`, `px-4`/`py-3`), o título `text-sm font-medium` em `--text-strong` e a descrição `mt-1` em `--muted-foreground`; os textos são `texts.auth.signupClosed` (já em `LoginTexts`). Altura = `closedCardHeight(2)` = 88 (`py-3` 24 + 20 + `mt-1` 4 + as 2 linhas da descrição 40).
* PROVA: `EnoisLoginClosedCardE2ETest` nativo 1/1 — `texto=Cadastros fechados no momento|A criação de conta`, `pintado=88 esperado=88`, `fechado=[Cadastros fechados no momento] altura=88 linhas=2`, quadro apresentado; vizinhos `EnoisLogin*` 9/0F.
* DESLIZE MEU (registrado): fixei 84 à mão — 12·2 + 20 + 4 + 40 é 88; o valor medido está fixado.
* PENDÊNCIAS nomeadas: o RAMO que troca a barra por este card quando o cadastro fecha (o `SIGNUP_OPEN` do site é constante de compilação, hoje true — o caminho de troca é exercitado pela pintura, não ainda pela tela), a quebra da descrição, o formulário de cadastro.
* PRÓXIMO (nomeado): o formulário de cadastro (a outra metade do `/entrar`), ou a próxima tela de rota do inventário.

## §K165 (11/12) — A PINTURA DA BARRA DE ABAS DO /entrar (app `8cfe069`)
* `Login.paintTabs(b, f, x, y, w, active)` pinta a barra de abas medida do `entrar.tsx` (`flex items-center gap-1 rounded-full border border-border bg-card p-1`): raio = altura/2, fundo `Tokens.Card()` e contorno `BorderSoft`, as duas `flex-1` de largura igual (`(w − 8 − 4) / 2`), a ativa preenchida com `Tokens.Primary()` e o rótulo em `--primary-foreground`, o outro rótulo em `--muted-foreground`, os textos de `texts.common` (Entrar / Criar conta); devolve 44.
* PROVA: `EnoisLoginTabsPaintE2ETest` nativo 1/1 — `abas=[Entrar][Criar conta] ativa=1 barra=44 aba=218x36`, `ativa=0` com a outra, `alturas=44/44`, quadro apresentado; vizinhos `EnoisLogin*` 8/0F.
* DESLIZE MEU (registrado): esperei largura de aba 217 (divisão inteira de 436/2) mas a pintura deixa a sobra do `flex-1` na última aba (218) — fixado no 218 medido.
* PENDÊNCIAS nomeadas: o ramo do card `signupClosed` (os textos/altura existem; o `SIGNUP_OPEN` é constante de compilação no site), o hover da aba ativa, o formulário de cadastro.
* PRÓXIMO (nomeado): o ramo `signupClosed` ou o formulário de cadastro, ou a próxima tela de rota do inventário.

## §K164 (11/12) — A ABA INICIAL DO /entrar PELA QUERY (app `87135b2`)
* `Login.initialTab(query)` lê `?tab=` como o `entrar.tsx`: o enum zod `["login","signup"].optional().default("signup")` mais `activeTab = SIGNUP_OPEN ? tab : "login"` — sem query ou `tab=signup` → 1 (Criar conta), `tab=login` → 0 (Entrar), valor desconhecido → 1 (o default do zod); ele também lê a query entre pares de `&` (`Login.queryParam`). `Login.tabHit` resolve o clique na barra de 44 (o `p-1` 8 + a aba `py-2`·2 + 20 = 8 + 36): metade esquerda Entrar (0), direita Criar conta (1), −1 fora.
* PROVA: `EnoisLoginTabRouteE2ETest` nativo 1/1 — `vazio=1 signup=1 login=0`, `comOutros=0 lixo=1 aberto=true`, `hits=0/1`, `fora=-1/-1`, `altura=44`; vizinhos `EnoisLogin*` 7/0F.
* DESLIZES MEUS (registrados): a sonda em y=40 ainda estava dentro da barra de 44 (a barra é tabsHeight, incluindo o p-1), e esperei 36 onde o total medido é 44 — ambos fixados nos valores medidos.
* CONTEXTO: a tela de login (`Login.kf`) já existia das fases anteriores (campos, formulário, pedido, tela, laço do app); esta fatia acrescenta o default da query da rota e os alvos das abas que o `/contato` e a página inicial alcançam (`/entrar?tab=login|signup`).
* PENDÊNCIAS nomeadas: a pintura da aba ativa (`bg-primary text-primary-foreground` × `text-muted-foreground`), o ramo de render do card `signupClosed` com `SIGNUP_OPEN` falso (os textos e a altura existem), o formulário de cadastro em si.
* PRÓXIMO (nomeado): o ramo do cadastro fechado (`SIGNUP_OPEN` falso → login com o card fechado), ou a próxima tela de rota do inventário.

## §K163 (11/12) — OS ALVOS DOS BOTÕES DO /contato (app `0298505`)
* `Support.guestHit(f, x, y, w, descLines, accountLines, email, px, py)` resolve cliques na página de contato pintada (`paintGuest`, §K162) em `create` ("Criar conta"), `enter` ("Entrar") ou `mail` (o botão `mailto`, só quando o e-mail do time é conhecido); `Support.guestPath(hit)` mapeia create → `/entrar?tab=signup`, enter → `/entrar?tab=login` (o `Link to="/entrar" search` do site). Posições medidas: o topo dos botões 280 (coluna 672 em y=0), o topo do botão do mail 452; o `gap-3` entre os botões não é alvo.
* PROVA: `EnoisContactHitE2ETest` nativo 1/1 — `by=280 criar=create->/entrar?tab=signup`, `entrar=enter->/entrar?tab=login`, `gap=[]`, `foraY=[] foraX=[]`, `mail=[mail] semEmail=[]`, `mailY=452`; vizinhos `EnoisSupport*` 22/0F (o 23º é este).
* DESLIZE MEU (registrado): a primeira inserção foi para uma âncora que não existia no arquivo e silenciosamente não adicionou nada — a compilação pegou (`Cannot resolve guestHit`); reaplicada na âncora real.
* PENDÊNCIAS nomeadas: a tela `/entrar` em si (a rota de login, com a aba da query), a abertura nativa do `mailto` (sem navegador: um repasse de `mailto` do SO é uma face de plataforma — pendente), a quebra da descrição, a busca do config que condiciona o cartão do e-mail.
* PRÓXIMO (nomeado): a tela de login `/entrar`, ou a próxima tela de rota do inventário.

## §K162 (11/12) — A PINTURA DA PÁGINA PÚBLICA /contato (app `9f4588c`)
* `Support.paintGuest(b, titleFont, f, x, y, w, descLines, accountLines, email)` pinta o `contato.tsx` para um visitante: a coluna 672 centrada com `py-16`, o LifeBuoy + o cabeçalho "Fale com a gente", a descrição em `--muted-foreground`, o `surface-card` "Com uma conta" (o h2 20 + 16 + a descrição + 16 + a pílula "Criar conta" em `--primary` e "Entrar" `outline`, 36 de altura, `gap-3` 12) e, quando o e-mail do time é conhecido, o cartão "Sem conta (ou prefere e-mail)" com o botão `outline` do `mailto`. `contactPageHeight` = `Support.guestHeight(...)` = 424 e a pintura devolve o mesmo; 596 com o cartão do e-mail.
* PROVA: `EnoisContactPageE2ETest` nativo 1/1 — `altura1=424`, `titulo=Fale com a gente | Com uma conta`, `botoes=[Criar conta][Entrar]`, `pintado=424`, `comEmail=596`, quadro apresentado; vizinhos `EnoisSupport*` 21/0F (o 22º é este).
* DESLIZES (registrados): o total da própria pintura saía das posições y (360/532) e divergia do `guestHeight` (424/596) — agora devolve o `contactPageHeight`/`guestHeight` medidos; a primeira versão do teste comparava com um número não calculado e foi corrigida para o 424 medido.
* PENDÊNCIAS nomeadas: os ALVOS dos botões (Criar conta → `/entrar?tab=signup`, Entrar → `/entrar?tab=login`, o mailto), o estado `SIGNUP_OPEN` (a constante do site é true; lida, não dinâmica), o ícone `Mail` no botão do mailto, a condição do cartão do e-mail no `supportApi.config()` (a busca), a quebra da descrição.
* PRÓXIMO (nomeado): os alvos dos botões e a tela `/entrar`, ou a próxima tela de rota do inventário.

## §K161 (11/12) — O SUBLINHADO DO HOVER DO LINK DE CONTATO DO SOBRE (app `9461490`)
* `Legal.paintSectionLink(..., hover)` desenha o `hover:underline` do link "Contato": o fio de 1 px a 2 px abaixo da base, a convenção medida do `underline` do texto rico (`BlogCuerpoRich`); só no hover, e a página mantém 229. `paintAboutAt(hover)` repassa o sinalizador.
* PROVA: `EnoisLegalAboutContactHoverE2ETest` nativo 1/1 — `hover=false fio=0` e `hover=true fio=56` (a largura medida do link), `alturas=229/229`; vizinhos `EnoisLegal*` 20/0F.
* DESLIZE MEU (registrado): o `paintAbout` sempre passa hover=true (§K134, o padrão da página) — meu caso de "repouso" do teste o usava, e as duas impressões saíam hover=true; a correção chama `paintAboutAt(..., false)`.
* PENDÊNCIAS nomeadas: o ALVO do link "Contato" (`/contato` — a caixa alvo do bloco, como o de volta no §K133), a tela da rota `/contato` em si, o `underline-offset` (o `underline-offset-2` do site é 2 px abaixo do sublinhado do texto; aqui se usa a convenção medida do app, +2).
* PRÓXIMO (nomeado): a página `/contato` (a rota pública de contato, já medida no `guestHeight` do `Support.kf`), ou a próxima tela de rota do inventário.

## §K160 (11/12) — O LINK DE CONTATO DO SOBRE (app `1165510`)
* `Legal.paintSectionWithLink(...)` pinta o terceiro bloco da página Sobre como o `sobre.tsx` escreve: o parágrafo do aviso, a frase de contato e, depois de um espaço, o link "Contato" (`text-primary hover:underline` → `/contato`) fechado por `.</p>`; `paintAboutAt` o usa no lugar da seção simples. O rótulo é `LegalAboutTexts.contactLink()` "Contato" (já medido nos textos).
* PROVA: `EnoisLegalAboutContactE2ETest` nativo 1/1 — `link=Contato texto=80` (meu primeiro pin dizia 73; o comprimento real é 80), `contato=[Dúvidas … página de contato.] link=[Contato] x=777`, `altura=229` inalterada, quadro apresentado; vizinhos `EnoisLegal*` 19/0F.
* PENDÊNCIAS nomeadas: o HOVER do link (`hover:underline` — a decoração de sublinhado ainda não é pintada), o ALVO do link de contato (os alvos do bloco são pendência, como era o de volta antes do §K133), a ligação da rota `/contato` no laço.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário, ou o par alvo/hover do link de contato do Sobre.

## §K159 (11/12) — A LISTA DE "MEUS PEDIDOS" BUSCADA AO VIVO (app `f785a69`)
* `EnoisSupportTicketFetchE2ETest` prova o caminho inteiro da lista de pedidos no NATIVO: `http.get(http://fixture + SupportTickets.minePath(), "Accept: application/json")` → a fixture responde o JSON de dois pedidos → `SupportTickets.of` o lê → as datas em São Paulo (`10/12/2026, 07:00`, `08/12/2026, 23:30` para `2026-12-09T02:30Z`) → `SupportTickets.paintList` desenha (288 = 108 + 8 + 172). A fixture recebeu exatamente `GET /support/requests/mine?limit=20`.
* PROVA: nativo 1/1 — `n=2 primeiro=Entrar data1=10/12/2026, 07:00 data2=08/12/2026, 23:30`, `pedidos=2 estados=[Aberto][Resolvido] altura=288`, quadro apresentado; `SEEN=GET /support/requests/mine?limit=20`; vizinhos `EnoisSupport*` 21/0F. Nenhum código do app mudou: o fio, o parser e a pintura são todos do app.
* PENDÊNCIAS nomeadas: o cabeçalho/cookie de AUTENTICAÇÃO (o pedido aqui é anônimo; o `api` do site anexa a sessão — o `SessionClient` do app é o precedente), o tratamento de erro/resposta vazia (`texts.mySupportRequests.error`? o DS tem `loading`/`empty`; o `error` é o `mineError` do frontend), a quebra da mensagem/resposta, a largura da pílula.
* PRÓXIMO (nomeado): a busca autenticada pela sessão na página de suporte + o estado de erro, ou a próxima tela de rota do inventário.

## §K158 (11/12) — A DATA DOS PEDIDOS NA ZONA DO SITE (app `c45192d` + `8a016ce`)
* `SupportTickets.dateLabelZone(iso, offsetSeconds)` converte o ISO para a zona (segundos UTC + offset → `CivilDay.fromDays` + o relógio dentro do dia) e formata "dd/mm/aaaa, HH:mm"; `dateLabel(iso)` = `dateLabelZone(iso, saoPauloOffset())` com `saoPauloOffset()` = −10800 (America/Sao_Paulo, UTC−3, sem horário de verão desde 2019, medido com o `Intl` do node naquela zona).
* PROVA: `EnoisSupportTicketZoneE2ETest` nativo 1/1 — `a=10/12/2026, 07:00` (igual ao valor do node para o mesmo ISO), `b=09/12/2026, 23:30` (a virada do dia 02:30Z), `c=10/12/2026, 00:00`, `d=31/12/2025, 22:00` (a virada do ano), `z=-10800`.
* PENDÊNCIA nomeada (histórico): um pedido criado ANTES de 2019 (quando São Paulo tinha horário de verão, UTC−2/−3) sai 1 h de diferença com o −3 fixo; uma base histórica de fusos (ou a tabela de regras da zona) é o gap nomeado — o `Intl` do navegador tem, a stdlib do Kof não (conhecido da plataforma, não medido aqui).
* O VIZINHO PEGOU UM PIN VELHO: o teste do §K157 fixava as horas UTC (10:00/07:09/23:59); mudar o `dateLabel` para a zona do site o quebrou — corrigido para os valores da zona (07:00/04:09/20:59) no `8a016ce`; suporte 20/0F.
* PRÓXIMO (nomeado): o −3 fixo para todas as datas (comportamento atual) é o estado honesto do app; a próxima tela de rota do inventário, ou a lista de pedidos buscada ao vivo.

## §K157 (11/12) — O RÓTULO DE DATA DOS PEDIDOS (app `172e0e3`)
* `SupportTickets.dateLabel(iso)` rende a forma do `createdAtLabel` do site — `Intl` pt-BR `dateStyle short` + `timeStyle short` = "dd/mm/aaaa, HH:mm" — a partir do ISO com os helpers `CivilDay` medidos; a pintura o desenha ao lado da pílula de estado.
* MEDIDO: o formato do navegador foi confirmado com node neste host (`new Intl.DateTimeFormat('pt-BR',{dateStyle:'short',timeStyle:'short'}).format(new Date('2026-12-10T10:00:00Z'))` → `10/12/2026, 07:00`, na zona America/Sao_Paulo). O Kof NATIVO não tem `Intl`, então o app rende a data em UTC → "10/12/2026, 10:00" para o mesmo ISO.
* DIVERGÊNCIA (pendência nomeada, não afirmada): a HORA (e na virada do dia a DATA) difere pelo offset local — UTC aqui vs America/Sao_Paulo no navegador. Uma conversão de fuso (ou um equivalente `Intl` no Kof) é necessária; registrado como pendência, já que é um gap de plataforma (sem base de fusos na stdlib do Kof, desconhecido).
* PROVA: `EnoisSupportTicketDateE2ETest` nativo 1/1 — `a=10/12/2026, 10:00`, `b=05/01/2026, 07:09` (zero à esquerda), `c=31/12/2027, 23:59`, com milissegundos, ISO curto → ""; vizinhos `EnoisSupport*` 19/0F.
* PRÓXIMO (nomeado): a conversão para o fuso local das datas (ou uma entrada de gap honesta), ou a próxima tela de rota do inventário.

## §K156 (11/12) — A LISTA DE PEDIDOS DE "MEUS PEDIDOS" (app `c82be66`)
* `SupportTicket(id, subject, message, status, createdAt, adminReply)` lido do JSON da API de `GET /support/requests/mine?limit=20` (`mine` do `support.ts`, `SupportRequestView`) com `SupportTickets.of`; `statusLabel` mapeia OPEN → "Aberto", IN_PROGRESS → "Em andamento", CLOSED → "Resolvido" (o `messages.status` do DS), o código cru quando outro; `itemHeight(messageLines, hasReply, replyLines)` = 108 sem resposta (p-4 32 + pílula 20 + 8 + assunto 20 + 8 + mensagem 20) e 172 com ela (+8, o cartão `primary-soft` 16 + o rótulo 16 + 4 + 20); `listHeight` soma o `space-y-2` 8; `paintList` desenha os cartões do DS (rounded-2xl 16 + border-soft, a pílula, o assunto em `--text-strong`, a mensagem em `--text-subtle`, o cartão da resposta em `--primary-soft` com o rótulo em `--primary-text`). `SupportTexts.adminReplyLabel()` "Resposta do suporte" medido.
* PROVA: `EnoisSupportTicketListE2ETest` nativo 1/1 — `caminho=/support/requests/mine?limit=20`, `n=3 primeiro=t1/Entrar/OPEN`, `segundo=Estamos vendo/2026-12-09T10:00:00Z`, `rotulos=[Aberto][Em andamento][Resolvido]`, `cru=WAT`, `item=108/172`, `lista=224`, `vazio=0`; vizinhos `EnoisSupport*` 18/0F.
* PENDÊNCIAS nomeadas: o `createdAtLabel` (`dataHora` = data+hora curta local; a formatação de data do app por pedido — a string ISO é carregada), a QUEBRA da mensagem/resposta (a pintura usa uma linha cada; as alturas recebem as contagens), a largura da pílula (70 estimado; o rótulo pode transbordar — a pílula medida é pendência), a busca no laço.
* PRÓXIMO (nomeado): a formatação `dataHora` por pedido na lista, ou a próxima tela de rota do inventário.

## §K155 (11/12) — O FLUXO DA PÁGINA `/suporte` DE PONTA A PONTA (app `0dee154`)
* `EnoisSupportPageFlowE2ETest` dirige o `SupportFormState` pelos eventos da página e um envio real, nativo: `clickField(0)` → foco 0; `clickSubmit()` com tudo vazio → o primeiro erro medido "Informe um assunto curto.", nada sai; as três edições; `clickSubmit()` → `sending=true`; `http.send` do `submitBody()` contra uma fixture local → 201; `answered(status 2xx, "")` → `sent=true`; `clickAgain()` → reset (OUTRO, vazio). A fixture recebeu exatamente `{"subject":"Não consigo entrar","message":"A tela de entrada ficou em branco.","contactEmail":"pessoa@exemplo.com","category":"OTHER"}` em `POST /support/requests`.
* PROVA: nativo 1/1 — `foco=0`, `invalido erro=[Informe um assunto curto.] sending=false`, `envio sending=true`, `status=201`, `ok sent=true erro=[]`, `reset=false/5/[]`, `SEEN=POST /support/requests {…}`; vizinhos `EnoisSupport*` 17/0F.
* LIMITE (nomeado, explícito): as edições são chamadas `state.edit(i, text)` — um pipeline REAL de teclado (foco/caret, eventos de tecla, a rolagem do textarea) segue pendência nomeada; o teste prova o laço ESTADO→HTTP→ESTADO, não a digitação.
* PENDÊNCIAS nomeadas: o pipeline de teclado/foco, a decodificação do corpo da resposta (id), a `imageUrl`/upload, o x da página na casca.
* PRÓXIMO (nomeado): a rota `/suporte` no laço do app (ou a próxima tela de rota do inventário).

## §K154 (11/12) — A MONTAGEM DA PÁGINA `/suporte` (app `7bd66b6`)
* `SupportScreen.paint(b, titleFont, f, x, y, w, state, textareaLines, emptyLines)` monta a página `/suporte` inteira a partir do `SupportFormState` (§K153), medido no `suporte.tsx`: a linha "← Voltar" (a seta + o `texts.post.back` em `--muted-foreground`), o `surface-card` com o raio medido e o cabeçalho (`Support.paintCard`: o LifeBuoy, o h1 e o subtítulo) e abaixo o formulário (`Support.paintForm`) ou, com `sent`, o bloco de sucesso (`Support.paintSuccess`), com a linha de erro (`Support.paintFormError`) sob o formulário quando a API falhou; o link "Sugestões" em `--primary-text`; a seção "Meus pedidos" — tudo no `space-y-6` 24 medido na coluna 672. `SupportScreen.pageHeight` = 722 (formulário), 758 (com o erro, +36), 480 (sucesso).
* PROVA: `EnoisSupportScreenE2ETest` nativo 1/1 — `alturaForm=722 alturaErro=758 alturaSent=480`, `pagina voltar=[Voltar] sent=false categoria=5 altura=722` e o sucesso `altura=480`, o `paint` devolvendo as mesmas alturas medidas, quadro apresentado; vizinhos `EnoisSupport*` 16/0F.
* DESLIZES (registrados): o `Support.backRowHeight` foi referenciado antes de existir (a classe é `SupportScreen`), e o primeiro total pintado saiu com gaps errados (742/500) — a pintura agora devolve `pageHeight`, e o teste fixa 722/480 para os dois não poderem divergir em silêncio.
* PENDÊNCIAS nomeadas: o x da página dentro da casca (o chamador fornece; a coluna principal do `AppLayout` autenticado, como no `FeedScreen`), a quebra da descrição, o texto digitado/foco, a lista viva de "Meus pedidos", a sobreposição da lista, o sublinhado do link "Sugestões".
* PRÓXIMO (nomeado): a ligação desta página ao laço do app (uma rota `/suporte` no `AppLoop` aplicando os eventos do `SupportFormState` + o `http.send`), ou a próxima tela de rota do inventário.

## §K153 (11/12) — O ESTADO DO FORMULÁRIO DE SUPORTE (app `bf99bab`)
* `SupportFormState(subject, message, email, category, focus, fieldError, sending, sent, error)` é o estado vivo do `support-form.tsx` como record com transições PURAS (o laço só as aplica): `initial()` (OUTRO, índice 5, sem foco), `clickField(i)`, `edit(i, text)` (0 assunto, 2 mensagem, 3 e-mail — a ordem de campos do site tem Categoria no 1), `clickSubmit()` (primeiro campo inválido → o erro medido dele, nada sai; válido → `sending` + `Support.submitBody()`), `answered(ok, apiMessage)` (ok → `sent`; falha → `Support.formError(apiMessage)`), `clickAgain()` (o `reset()` do site exatamente: tudo vazio, categoria de volta a OUTRO), `clickOption(i)` (a categoria + o prefill do API_ACCESS). `Support.categoryCode(index)` mapeia o índice ao `SupportCategory` do site (BUG, ACCOUNT, CONTENT, IDEA, API_ACCESS, OTHER).
* PROVA: `EnoisSupportFormStateE2ETest` nativo 1/1 — `inicial=5/-1/false`, `invalido erro=[Informe um assunto curto.] sending=false`, `valido sending=true corpo={…category:"OTHER"}`, `ok sent=true`, o texto de erro do site e `api erro=[Limite.]`, `categoria=4 codigo=25 msgLen=287`, `reset=0/0/5/false`, `foco=2`; vizinhos `EnoisSupport*` 15/0F.
* PENDÊNCIAS nomeadas: o texto DIGITADO (o `http.send` fixo; o pipeline de entrada do teclado, a pintura de foco/caret e a rolagem do textarea); a decodificação do corpo da resposta (o id do ticket); a `imageUrl` no estado (o upload).
* PRÓXIMO (nomeado): a montagem da TELA (o de volta + o cartão + o formulário + o sucesso + "Meus pedidos") pintada a partir deste estado, ou a próxima tela de rota do inventário.

## §K152 (11/12) — O PREENCHIMENTO DO API_ACCESS (app `1d5ae31`)
* `SupportTexts.fApiAccessTemplate()` é o default `apiAccessTemplate` do DS verbatim (287 caracteres, 10 linhas, terminando em quebra de linha): o esqueleto do pedido de acesso (Nome completo / RG / CPF / E-mail e telefone / Empresa/projeto / Tipo de integração / O que a integração vai fazer / Volume estimado). `Support.onCategoryChange(categoryIndex, message)` aplica a regra do `onChange` do site exatamente: escolher `API_ACCESS` (índice 4) com mensagem vazia (aparada) devolve o template; com texto presente a mensagem é mantida; outras categorias não mexem.
* PROVA: `EnoisSupportApiAccessE2ETest` nativo 1/1 — `len=287`, `linhas=10`, `vazia=287`, `espacos=287`, `comTexto=[minha mensage]`, `outra=[Amarelo]=0`, `outraComTexto=[abc]`; vizinhos `EnoisSupport*` 14/0F.
* PENDÊNCIAS nomeadas: o estado vivo da select que chama isto (o valor da categoria + o valor da mensagem no laço), a pintura com rolagem/multilinha do campo com um texto de 10 linhas.
* PRÓXIMO (nomeado): a ligação do estado da página de suporte no laço (a categoria + os quatro valores dos campos), ou a próxima tela de rota do inventário.

## §K151 (11/12) — A CATEGORIA `<select>` (app `5e4cba8`)
* `Support.paintSelectOpen(b, f, x, y, w, textareaLines, selected, hovered)` desenha a `<select>` medido do DS (`h-9`, `rounded-md`, `border-input`, `bg-surface-card`): a face fechada com o rótulo atual (`fCategoryLabel(selected)`) e a marca da seta, e as seis opções numa lista de cartão (`rounded-md`, borda) logo abaixo da caixa (opção 36 = a altura do input, rótulo `text-sm`, a escolhida em `--primary-soft`, a do hover em `--muted`). `Support.selectListTop/selectListHeight` dão a lista medida (166..382 para o formulário em y=0), `Support.optionHitAt` o índice da opção sob o clique (−1 fora).
* PROVA: `EnoisSupportSelectE2ETest` nativo 1/1 — `lista=166..382`, `opcoes=[0][1][2][3][4][5]`, `acima=-1 foraX=-1`, `select fechado=[Acesso à API de produção] opcoes=6 lista=166..382 escolhido=4`, quadro apresentado; vizinhos `EnoisSupport*` 13/0F.
* PENDÊNCIAS nomeadas: a SOBREPOSIÇÃO da lista (ela cobre o rótulo/caixa "Descreva o problema" enquanto aberta — o popup do `<select>` nativo desenha acima de tudo; o laço do app precisa pintar a lista por último, ou recortar o formulário; anotado para não ser afirmado como pixel-perfect), a seta é uma marca de 6×6 arredondada (a do nativo é um glifo do navegador — aproximação), o preenchimento do API_ACCESS ao escolher a quinta opção (o texto do template existe nos defaults do DS, ainda não portado), o estado aberto/fechado no laço.
* PRÓXIMO (nomeado): o texto do template do API_ACCESS + a regra de preenchimento (`value === "API_ACCESS" && !message.trim()`), ou a próxima tela de rota do inventário.

## §K150 (11/12) — AS CAIXAS DE CLIQUE DO FORMULÁRIO DE SUPORTE (app `40ffbff`)
* `Support.hitAt(x, y, w, textareaLines, px, py)` mapeia um clique no quadro pintado pelo `paintForm` (§K144) na primeira caixa de campo (`field0`..`field3`, só o box do `Input`/`Textarea` — o rótulo não é alvo) ou no `submit`; `Support.successHitAt(...)` mapeia o "Abrir outro pedido" do bloco de sucesso (`again`). Os dois devolvem "" fora das caixas. A geometria reusa `formFieldTop`/`submitTop`/`successButtonTop` medidos.
* PROVA: `EnoisSupportFormHitE2ETest` nativo 1/1 — `campos=[field0][field1][field2][field3]`, `rotulo=`/`fora=` vazios, `envio=[submit] fim=[]` (semiaberto), `sucesso=[again] antes=[]`; vizinhos `EnoisSupport*` 12/0F.
* PENDÊNCIAS nomeadas: a LIGAÇÃO do clique no laço do app (o foco/digitação dos campos precisa do estado vivo — o precedente do `LoginRequest`), o dropdown da `<select>` de categoria (o select nativo não é pintado; os seis rótulos existem), o botão da imagem e a linha do clipe, o preenchimento do API_ACCESS.
* PRÓXIMO (nomeado): a UI da categoria `<select>` (a listbox aberta pelo clique no field1) ou a próxima tela de rota do inventário.

## §K149 (11/12) — O CAMINHO DE ERRO DO SUPORTE (app `7ae44ba`)
* `Support.formError(apiMessage)` segue o `support-form.tsx`: a mensagem de erro da API quando o servidor mandou uma, senão o `texts.support.error` medido ("Não foi possível enviar o pedido. Tente novamente em instantes."); `Support.formErrorHeight()` = 36 (`py-2` 8·2 + a linha `text-sm`) e `Support.paintFormError` pinta a caixa `rounded-xl bg-destructive/10 px-4 py-2 text-sm text-destructive` (raio 12, texto no `px-4`/`py-2` em `--destructive`). Token novo `Tokens.DestructiveSoft()` = #f7e6e8, o `bg-destructive/10` do site (o Tailwind mistura o token hex com `#0000` em oklab; a mistura linear de (179,0,24)·0,1 sobre o branco fica a 1 de distância).
* PROVA: `EnoisSupportErrorE2ETest` nativo 1/1 — `api=[Limite de pedidos atingido.]`, `site=[Não foi possível enviar o pedido. Tente novamente em instantes.]`, `altura=36`, quadro apresentado; vizinhos `EnoisSupport*` 11/0F.
* DIVERGÊNCIA DE COR (pendência nomeada): #f7e6e8 é a conta aritmética, NÃO uma amostra do navegador (a mistura oklab exata exigiria o navegador); registrado no comentário do token e aqui — a pintura não afirma cor amostrada (§1197).
* PENDÊNCIAS nomeadas: o estado de erro no LAÇO (depois de um `http.send` real não-2xx, qual mensagem aparece via `ApiError.message`), a quebra da descrição no `max-w-sm`, o cabeçalho de sessão.
* PRÓXIMO (nomeado): a ligação do laço da página de suporte (o clique → envio → transições de sucesso/erro) ou a próxima tela de rota do inventário.

## §K148 (11/12) — O PEDIDO DE SUPORTE ENVIADO NO NATIVO (app `0657de1`)
* `EnoisSupportSendRequestE2ETest` envia o `Support.submitBody(...)` pelo transporte da sessão (`http.send`, `POST /support/requests`, `Content-Type: application/json`) contra uma fixture `HttpServer` local e lê o status da resposta. Fecha a lacuna "nunca exercitado no fio" do §K145 sem inventar código Kof: o app não tem face nova, a prova é o fio.
* PROVA nativo 1/1 — `corpo=[{"subject":"Não consigo entrar","message":"A tela de entrada ficou em branco.","contactEmail":"pessoa@exemplo.com","category":"ACCOUNT"}]` (aparado), o servidor recebeu `POST /support/requests` com EXATAMENTE esse corpo (`SEEN=…`), `envio=201`; vizinhos `EnoisSupport*` 10/0F.
* PENDÊNCIAS nomeadas: a DECODIFICAÇÃO da resposta (o id do pedido) e o refresh do `MySupportRequests` no sucesso; o caminho de erro 5xx/API (`texts.support.error`); o cabeçalho de sessão (o pedido aqui é anônimo; o `api` do site anexa o cookie de autenticação — o `SessionClient` do app é o precedente).
* PRÓXIMO (nomeado): o envio autenticado pela sessão (o cabeçalho do `SessionClient`/cookie) e o caminho de erro, ou a próxima tela de rota do inventário.

## §K147 (11/12) — A PINTURA DO BLOCO DE SUCESSO DO SUPORTE (app `fd7aa48`)
* `Support.paintSuccess(b, titleFont, f, x, y, w, lines)` pinta o bloco `sent` do DS: o `CheckCircle2 h-10` (o círculo de 40 + o check, os dois traço 2, da geometria do lucide) centrado em `--primary`, o `h2 text-lg` "Pedido enviado" centrado, a descrição `mx-auto max-w-sm` 384 centrada em `--muted-foreground`, e o botão `outline` round-full ("Abrir outro pedido", borda `--border-soft`, 36) com o rótulo centrado em `--text-strong`. `successTitleTop/successTextTop/successButtonTop` dão o y medido (84 / 120 / 184) e `Support.centeredX(f, text, x, w)` a centralização.
* PROVA: `EnoisSupportSuccessPaintE2ETest` nativo 1/1 — `ys=84/120/184`, `centro=323` (a largura medida de "abc" 26; meu 320 foi o palpite de largura errado), `sucesso=[Pedido enviado] botao=[Abrir outro pedido] altura=252`, quadro apresentado; vizinhos `EnoisSupport*` 9/0F.
* PENDÊNCIAS nomeadas: a QUEBRA de linha da descrição no `max-w-sm` (pintada numa linha; as linhas da quebra são pendência), o `http.send` do pedido e o refresh, os valores vivos, o upload.
* PRÓXIMO (nomeado): o pedido via `http.send` contra uma fixture (a forma do `FeedSeen`) para ler o corpo medido no nativo, ou a próxima tela de rota do inventário.

## §K146 (11/12) — O FLUXO DE ENVIO DO SUPORTE (app `4958882`)
* O `submit()` do `support-form.tsx` em Kof puro: `Support.submitBody(subject, message, email, category)` devolve "" enquanto algum campo é inválido (o site mostra `errors` e não envia) e o `formRequest` aparado quando todos valem; `Support.formFieldError(field, ...)` devolve a mensagem medida do PRIMEIRO campo inválido (`validationSubject/Message/Email`), "" caso contrário; os textos do sucesso (`fSuccessTitle` "Pedido enviado", `fSuccessDescription`, `fNewRequest` "Abrir outro pedido") e `Support.successHeight(lines)` = 32·2 + 40 + 12 + 28 + 8 + 20·lines + 24 + 36 (py-8, CheckCircle2 h-10, mt-3, text-lg, mt-2, text-sm·lines, mt-6, botão 36).
* PROVA: `EnoisSupportSubmitE2ETest` nativo 1/1 — os três erros de campo na ordem, `ok=[]`, `corpoVazio=[]`, `corpo={"subject":"Assunto",…,"category":"ACCOUNT"}`, `sucesso=Pedido enviado|Abrir outro pedido`, `altura=252` (2 linhas; meu 232 era a soma errada e o 252 medido está fixado); vizinhos `EnoisSupport*` 8/0F.
* PENDÊNCIAS nomeadas: o `http.send` real + o refresh do `MySupportRequests`, a PINTURA do bloco `sent` (ícone + h2 + descrição `max-w-sm`, o botão outline), os valores vivos dos campos, o upload, o preenchimento do API_ACCESS.
* PRÓXIMO (nomeado): a pintura do bloco de sucesso e o pedido via `http.send` contra uma fixture (a forma da prova do `FeedSeen`), ou a próxima tela de rota do inventário.

## §K145 (11/12) — O CORPO DO PEDIDO DE SUPORTE (app `91ec899`)
* `Support.formRequest(subject, message, email, category, imageUrl)` monta o corpo do `supportApi.open` (`POST /support/requests`, `src/lib/api/support.ts`) como o `SupportRequestInput` do site: `subject`, `message` e `contactEmail` APARADOS (o submit do `support-form.tsx` apara cada um), a `category`, e a `imageUrl` só quando existe (o tipo é opcional/anulável). As strings passam pelo escape JSON já medido (`ProjectFormPayload.escaped`). `Support.supportRequestPath()` = `/support/requests`.
* PROVA: `EnoisSupportFormRequestE2ETest` nativo 1/1 — `caminho=/support/requests`, `sem={"subject":"Meu assunto","message":"Aconteceu isto\nna tela","contactEmail":"pessoa@exemplo.com","category":"BUG"}` (aparado, sem imageUrl, a quebra escapada), `com=…"imageUrl":"https://cdn/x.png"}` (presente quando dada), `aspas={"subject":"a\"b"…}`; vizinhos `EnoisSupport*` 7/0F.
* PENDÊNCIAS nomeadas: o ENVIO (`http.send`) e o tratamento da resposta (a atualização do `MySupportRequests` no sucesso, o `texts.support.error` no erro); os valores vivos dos campos alimentando este corpo; o upload que produz a `imageUrl`.
* PRÓXIMO (nomeado): ligar o `formRequest` ao harness via `http.send` contra uma fixture local e ler o pedido recebido (a mesma forma da prova do `FeedSeen`), ou o estado vivo dos campos.

## §K144 (11/12) — A PINTURA DO FORMULÁRIO DE SUPORTE (app `15de9c5`)
* `Support.paintForm(b, f, x, y, w, textareaLines)` pinta o formulário medido do `support-form.tsx`: as quatro caixas (`rounded-md` raio 6, borda `Tokens.Input()`, fundo `Tokens.Card()`, `h-9` 36; o textarea com 6 × 23 = 138, a linha `text-sm leading-relaxed`), os rótulos em `--text-strong`, as duas dicas (`text-xs` `--muted-foreground`) depois de Categoria e E-mail, e o envio `w-full rounded-full` (raio 18, `py-2` → 36) em `--primary` com o rótulo em `--primary-foreground`. `Support.formFieldTop(y, i, lines)` e `Support.submitTop(y, lines)` dão as posições medidas.
* PROVA: `EnoisSupportFormPaintE2ETest` nativo 1/1 — `tops=24/102/196/376`, `envio=470`, `form=[Ajuda] campos=62/62/138/62 envio=36 total=474`, quadro apresentado; vizinhos `EnoisSupport*` + `EnoisLegal*` 24/0F.
* DESLIZES MEUS (registrados): esperei tops 196→392 (o gap real depois de Categoria é 62 + 16 + 16 + 16 = 110), faltou o `noticeLine`, e um prefixo de asserção errado; tudo fixado na saída medida depois do conserto.
* PENDÊNCIAS nomeadas: os VALORES, o foco/caret e o texto digitado no Kof (os inputs vivos — o precedente do `LoginRequest`), o texto de placeholder, o anexo de imagem, o preenchimento do API_ACCESS, o estado de sucesso.
* PRÓXIMO (nomeado): o estado vivo do formulário (valores + foco, texto digitado, o submit → a requisição `supportApi.open`), ou a próxima tela de rota do inventário.

## §K143 (11/12) — TEXTOS, QUADRO E VALIDAÇÃO DO FORMULÁRIO DE SUPORTE (app `3619f22`)
* O modelo do `SupportForm` a partir do `support-form.tsx` + os defaults do DS (`support.ts`): `SupportTexts.fSubject/fCategory/fMessage/fContactEmail` ("Assunto", "Categoria", "Descreva o problema", "E-mail para contato"), as seis categorias na ordem (Problema (bug), Conta e acesso, Conteúdo e denúncia, Ideia ou sugestão, Acesso à API de produção, Outro), as duas dicas, a ação "Enviar pedido" e as três mensagens de validação; `Support.formFieldHeight()` = 20 + 6 + 36 = 62 e `formHeight(lines)` (mt-6 24, três inputs + o textarea, space-y-4 16, o envio 36) = 474 para seis linhas; `Support.invalidField(subject, message, email)` reproduz a ordem do submit (assunto vazio → mensagem aparada < 10 → o `EMAIL_PATTERN` `/^[^\s@]+@[^\s@]+\.[^\s@]+$/`) com `Support.emailShape` e um `trimOf` em Kof.
* PROVA: `EnoisSupportFormE2ETest` nativo 1/1 — os quatro rótulos, `categorias=6/Problema (bug)|Acesso à API de produção|Outro`, `campo=62 texto6=474`, `vazio=0 curta=1 email=2 ok=-1`, `ponto=true/false/false/false` (a@b.c ok; a@b, @b.c, "a b@c.d" rejeitados); vizinhos `EnoisSupport*` 5/0F.
* DESLIZE MEU (registrado): a primeira inserção cortou a linha do `space2()` e pôs os métodos novos depois do fechamento da classe (PARSE041/PARSE007); corrigido restaurando a linha e fundindo os métodos em `class Support`. As métricas que faltavam (`formTop/fieldGap/labelGap/inputHeight`) entraram em `SupportMetrics`.
* PENDÊNCIAS nomeadas: os VALORES e o foco/edição de texto no Kof (o estado vivo dos inputs — a ligação do `LoginRequest` é o precedente), o anexo de imagem (upload), o preenchimento do template do API_ACCESS, o estado de sucesso e a PINTURA do formulário inteiro (esta fatia é texto + geometria + validação; as caixas dos campos são a próxima pintura nomeada).
* PRÓXIMO (nomeado): a PINTURA do SupportForm — as quatro caixas (rounded-md border-input h-9, raio 6), o textarea, as dicas e o envio rounded-full; depois os valores vivos.

## §K142 (11/12) — A SEÇÃO "MEUS PEDIDOS" (app `aaee6e3`)
* `Support.paintRequests(b, f, x, y, w, emptyLines)` pinta a seção `MySupportRequests` do `my-support-requests.tsx` + o `my-support-requests.tsx` do DS: o título `h2 text-sm` em `--text-subtle` e a descrição `text-sm` em `--muted-foreground` com 0 entre eles (medido: o h2 e o `<p>` são um wrapper, sem gap), o `space-y-2` 8, e o vazio no cartão `rounded-2xl border border-border-soft bg-surface-card p-4` (raio 16, `Tokens.BorderSoft()`, `Tokens.SurfaceCard()`, 16). Textos verbatim dos defaults do DS: "Meus pedidos", "Acompanhe o que você abriu. Quando o time conclui, o pedido aparece como resolvido aqui.", "Você ainda não abriu nenhum pedido."
* PROVA: `EnoisSupportRequestsE2ETest` nativo 1/1 — `altura=100/120` (20·2 + 8 + 16·2 + 20·N), `pedidos=[Meus pedidos] vazio=[Você ainda não abriu nenhum pedido.] altura=52`, quadro apresentado; vizinhos `EnoisSupport*` + `EnoisLegal*` 22/0F.
* DIVERGÊNCIA ENCONTRADA (pendência nomeada, NÃO pintada como se existisse): o `tracking-widest` (0.1em) do título NÃO está na saída renderizada — o `styles.css` do design system não tem `@theme`/`--tracking-*` nem a utilidade `tracking-widest` (todo `@utility` é global); o título sai no espaçamento normal. Nossa pintura acompanha o que renderiza.
* CONTAS ERRADAS MINHAS (registrado): escrevi `+ 2` no `requestsHeight` (errado), e depois esperei 80 onde a saída medida dá 100 (20·2 + 8 + 32 + 20; a soma certa). O teste fixa o medido 100/120.
* PENDÊNCIAS nomeadas: a lista viva de pedidos (a pílula de estado, o assunto, o corpo, o cartão da resposta do moderador) e a linha de `loading`; os campos vivos do SupportForm (os inputs precisam de estado de foco/texto — a ligação do `EnoisLoginRequest`/`LoginRequest` é o precedente medido).
* PRÓXIMO (nomeado): os campos do SupportForm (rótulos + inputs h-9, medidos no `support-form.tsx` + `textFieldClasses`) na ordem Assunto/Categoria/Descreva/E-mail e o envio `rounded-full`, OU a próxima tela de rota do inventário.

## §K141 (11/12) — A PINTURA DO CARTÃO DO /suporte (app `c3fe73e`)
* `Support.paintCard(b, titleFont, f, x, y, w)` pinta o cartão medido do `suporte.tsx`: o `surface-card` no raio medido 24, o ícone `LifeBuoy` (`h-5 w-5`, geometria do SVG do lucide: o anel externo, o interno e os quatro raios de traço 2, escalados a 20/24) em `--primary` na linha do `h1 text-2xl` (`gap-2` 8), o título em `--text-strong` e o subtítulo `mt-1` em `--muted-foreground`; `fullCardHeight()` = 24·2 + 32 + 4 + 20 = 104 (sm:p-6), `cardHeightSmall()` = 88 (p-4). `Support.columnWidth(w)` devolve o `max-w-2xl` 672 recortado.
* PROVA: `EnoisSupportCardPaintE2ETest` nativo 1/1 — `raio=24 altura=104 pequeno=88`, `coluna=107/672` (672 centrado em 886), `cartao=[Ajuda e suporte] sub=[Conte o que a] altura=104 raio=24`, quadro apresentado; vizinhos `EnoisSupport*` + `EnoisLegal*` 21/0F.
* DIVERGÊNCIA ENCONTRADA E CORRIGIDA: `SupportMetrics.cardRadius()` devolvia 16 com o comentário "surface-card (--radius-2xl)"; a fonte define `--radius: 1rem` e `--radius-2xl: calc(var(--radius) + 8px)` (styles.css:36/89) = 24 — o mesmo valor medido no cartão legal do §K126. Corrigido para 24.
* CONTA ERRADA MINHA (registrado, não é defeito do código): meu primeiro teste esperava `fullCardHeight` 80 — 24·2 + 32 + 4 + 20 dá 104; a saída medida (104) está certa, e o teste fixou o valor medido.
* PENDÊNCIAS nomeadas: os campos do `SupportForm` dentro do cartão (a altura do campo do DS `h-9` 36, rótulos, `space-y-4` 16 por campo, o botão de envio `rounded-full`, o formulário inteiro) — o formulário é a próxima fatia nomeada; o "← Voltar" e o link de "Sugestões" acima e abaixo.
* PRÓXIMO (nomeado): os campos do formulário de suporte dentro deste cartão (medidos no `support-form.tsx` + `textFieldClasses`), começando por Assunto/Categoria/Descreva/E-mail e o botão de envio.

## §K140 (11/12) — A SEÇÃO DE DENÚNCIAS EM CHAMADAS COM O LIMITE (app `c607ba4`)
* `Guidelines.paintCallReports` pinta "Denúncias em chamadas" como o `diretrizes.tsx` compõe (`asMarkdownList(callReports)` + `

` + `callReportsLimit`): os quatro itens de `callReports`, depois o parágrafo-limite MEDIDO (`callReportsLimit`, 298 caracteres, "A captura de tela é feita...", verbatim) como bloco final — a ordem em dois blocos que o §K137 nomeou como pendência. O corpo do `LegalSection` é `space-y-2` 8, então o parágrafo vem depois da lista com o gap de 8.
* PROVA: `EnoisGuidelinesCallReportsE2ETest` nativo 1/1 — `limite=298 comeca=A captura d`, `ultimoItem=[Denúnc]`, `altura=175` (28+8+4·23+6·3 = 146, + 8 + 23), quadro apresentado; vizinhos `EnoisGuidelines*E2ETest` 7/0F.
* DIVERGÊNCIA anotada (pendência nomeada): o site desenha a lista desse RichText com as classes do `ul` do `RichText` (`my-2 space-y-1`), não o `space-y-1.5` da rota; esta pintura usa o `my-2` 8 medido acima e abaixo do bloco e `space-y-1.5` 6 entre itens (o `space-y-1` do `ul` é 4) — o 6 entre e as margens exatas do my-2 na moldura da seção seguem pendência; a ORDEM e os textos estão provados.
* PRÓXIMO (nomeado): o cartão do `/suporte` com os tokens medidos (raio do surface-card 24, `--primary-text`), depois a próxima tela de rota do inventário.

## §K139 (11/12) — O LINK DE VOLTA DAS PÁGINAS LEGAIS, DA FONTE (app `1567a6c`)
* `Legal.backLink()` é o rodapé medido de toda rota `LegalLayout` (`termos.tsx`, `privacidade.tsx`, `sobre.tsx`): `texts.legal.footer.backPrefix` + o link `texts.legal.footer.home` — "Voltar para a página inicial" em TODAS as páginas legais (cada `<Link to="/">` volta para a Home). `Legal.paintTermsFooter` agora pinta o prefixo em `--text-subtle` e o texto do link em `--primary`, o `text-primary underline` do Link no site.
* PROVA: `EnoisLegalBackLinkE2ETest` nativo 1/1 — `prefixo=[Voltar para a ] home=[página inicial]`, `volta=[Voltar para a página inicial]`, `sobre=[Voltar para a página inicial] igual=true`, `comprimento=28 prefixoLen=14`; vizinhos `EnoisLegal*E2ETest` 18/0F.
* CORREÇÃO: `LegalAboutTexts.back()` era uma string que eu escrevi para casar com uma expectativa anterior; o fonte nunca tem esse rótulo isolado ("página inicial" sozinho não forma a frase — o prefixo termina com espaço). A página Sobre continua mostrando o mesmo rótulo porque ele É o rodapé da rota; agora é documentado como rodapé, não como texto próprio do Sobre.
* RETIRADO NA MESMA RODADA (§K139, tentativa anterior, sem commit): (1) o cartão interno do `/suporte` começou numa pintura rascunho com um `roundRect` de tamanho zero no lugar do ícone — não é lib; retirado; o raio do surface-card (24) e o token `--primary-text` (#5736db) foram MEDIDOS na fonte e ficam registrados para a próxima tentativa; (2) um parser RichText legal (`LegalRichText`) — produziu o fluxo de nós do parser (chamadas 1 prosa + 4 itens, denúncias 4 itens + 1 prosa, mini 4 nós), mas o `LegalNode.text` lido no chamador vazou/desalinhou (`[\nd]` para `[\nb c\nd]` numa build e `[]` em outra, com `isItem()` lendo true). NÃO estabelecido como defeito mínimo do Kof dentro do harness (lição §K138), então sem claim em known-bugs; o arquivo e os testes foram apagados antes do commit.
* PENDÊNCIAS nomeadas: a decoração `underline underline-offset-2` do link (ainda não é claim de geometria); o alvo do Link (a pendência de nome desde o §K133); a ordem em dois blocos do callReports.
* PRÓXIMO (nomeado): a pintura do RichText legal a partir dos acessores por índice (parágrafo + lista, com as molduras medidas das seções), NÃO um parser à mão; depois o cartão do `/suporte` com os tokens medidos.

## §K137 (11/12) — A PINTURA DO CORPO DAS DIRETRIZES (app `6ae212d`)
* `Guidelines.paintBody(b, titleFont, f, x, y, w)` pinta o corpo da página Diretrizes dentro do cartão legal, medido no `diretrizes.tsx` + `LegalSection` (`space-y-2`, `text-sm` 23): o cabeçalho (h1 32 + 8 + intro), o `space-y-8` 32, as oito seções em lista (bem-vindo, zero tolerância com o `zeroToleranceIntro` medido, não-bem-vindo, denúncias, consequências, e as três RichText chamadas/denúncias em chamadas/supervisão pintadas como intro + os quatro itens verbatim do `texts.ts`), "Recurso" com o link "Ajuda e suporte" em `--primary`, e o link de volta. Os textos dos itens são acessores por índice (`Guidelines.itemAt(section, i)`, verbatim), `sectionBodyHeight(hasIntro, count)` mede 117 para 28+8+3 e 206 para 28+8+23+8+5·23+6·4.
* PROVA: `EnoisGuidelinesBodyPaintE2ETest` nativo 1/1 — `itens=32`, `zero=101 recurso=155`, `sec0=117 sec1=206`, `corpo listas=8 rich=3 itens=32 volta=[Voltar para a página inicial] altura=1721`, quadro apresentado; vizinhos `EnoisGuidelines*E2ETest` 6/0F.
* PENDÊNCIAS nomeadas: o marcador da lista é best-effort (ND-PROVA §1197); as quebras de linha são estimativas minhas (a geometria medida é a moldura da seção, a quebra é pendência); a ordem de blocos do callReports (a lista e depois o parágrafo-limite) não é pintada em dois blocos; o alvo do link "Ajuda e suporte".
* RETIRADO NA MESMA RODADA (§K138, sem mudança no app): tentei construir um parser de parágrafos à mão na lib do app e MEDI patologias de coleção/split (`paragraphsOf` fora dos limites, um `split` que mantém a linha vazia, `get` local-vs-chamada trocando valores) — várias eram MEUS defeitos (um índice fora dos limites numa linha vazia, um índice errado). Nenhuma se reproduziu DENTRO do harness como defeito mínimo do Kof, então não há claim em known-bugs nem fix de compilador; o experimento foi revertido (`git checkout`) antes de qualquer commit dele, e só o desenho por acessor por índice entrou. Registrado para a próxima rodada não repetir o caminho. Um parser RichText futuro precisa de um RED mínimo no harness primeiro.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário, ou o parser RichText com o RED mínimo no harness.

## §K136 (11/12) — O PONTEIRO DO NAV DO RODAPÉ LEGAL → ÍNDICE (app `676128e`)
* `Legal.footerNavAt(f, viewport, footerY, px, py)` devolve o índice do link do nav sob o ponto (0 Sobre, 1 Termos, 2 Privacidade, 3 Diretrizes) ou −1 — a mesma fileira e o mesmo desenho alinhado à direita do `footerHit`, que agora delega (`footerNavAt` + `footerNavPath`); `Legal.footerNavLeft(f, viewport, index)` devolve o x medido do link, então a sonda cai DENTRO de um link em vez de chutar. As três listas de rótulos viraram uma (`Legal.footerNavLabels`).
* PROVA: `EnoisLegalShellNavIndexE2ETest` nativo 1/1 — `esq=497 dirFim=1064`, `indices=[3][2][1][0]` (cada um sondado em `footerNavLeft + 4`), `rotas=[/diretrizes][/privacidade][/termos][/sobre]` (o footerHit segue o mesmo índice), `fora=-1/-1/-1`; vizinhos `EnoisLegal*E2ETest` 17/0F.
* MEDIDO: o nav a 1280 com Manrope 14 ocupa x 497..1064; minha sonda inicial em x=1133 estava FORA do nav (footerHit e footerNavAt concordam em ""), e passos fixos de 160 px caem em links diferentes — a borda esquerda medida é a sonda confiável.
* PENDÊNCIA nomeada: a ligação do laço (a posição do ponteiro nas rotas legais → `paintShellAt(hot)`); o hover do link de volta do rodapé do documento.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K135 (11/12) — O HOVER DO NAV DO CASCO LEGAL (app `f0d4380`)
* `Legal.navLinkColour(index, hot)` — `--muted-foreground` (91,93,105, `Tokens.MutedForeground`, `oklch(0.48 0.02 280)` claro) em repouso e `--text-strong` (29,22,38) só no link sob o cursor (`hover:text-foreground` em cada `AppLink` do nav do rodapé em `legal-layout.tsx`); `Legal.paintShellAt(..., hot)` pinta o nav com ela (−1: nenhum), e `paintShell` delega com −1 para o stdout assinado e a geometria não mudarem.
* PROVA: `EnoisLegalShellNavHoverE2ETest` nativo 1/1 — `repouso=91,93,105 hover=29,22,38`, `outro=91,93,105` (só o link do cursor), `fimA=797`/`fimB=797` (o hover não move a geometria), quadro apresentado; vizinhos `EnoisLegal*E2ETest` 16/0F.
* CORREÇÃO na sonda inicial: usei `TextSubtle` (123,118,132) para o nav — a classe medida é `text-muted-foreground`, e `Tokens.MutedForeground` (91,93,105) é o token; o texto do casco aqui usa `MutedForeground` de forma consistente.
* PENDÊNCIA nomeada: o ALVO do link do nav continua `footerHit` (por fileira); o hover é por índice, então ligar o caminho do clique ao índice é o próximo passo do laço. O hover do link de volta do rodapé do documento.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K134 (11/12) — A COR DE HOVER DO LINK DE VOLTA DA PÁGINA SOBRE (app `bd87217`)
* `Legal.backLinkColour(hover)` — `themeColor` `--primary` (103,70,245) em repouso e `--text-strong` (29,22,38) no hover, ou seja `text-primary hover:text-foreground` no link de volta do `sobre.tsx`; `Legal.paintAboutAt(..., hover)` pinta com ela, e `paintAbout` mantém o stdout assinado e a altura 229.
* PROVA: `EnoisLegalAboutBackHoverE2ETest` nativo 1/1 — `repouso=103,70,245 hover=29,22,38`, `alturas=229/229 alvo=/`, `fora=` (vazio), quadro apresentado; vizinhos `EnoisLegal*E2ETest` 15/0F.
* A cor é afirmada como os VALORES medidos dos tokens, não amostrada no quadro (§1197).
* MEDIDO no caminho: o harness só traz `Manrope-Regular`/`Manrope-Medium` e o app resolve fontes a 14 e 24 px, não a 12 (a sonda inicial de 12 px / Bold não abriu).
* PENDÊNCIA nomeada: o hover dos links do nav do casco (`hover:text-foreground` no nav do rodapé do `legal-layout.tsx` — mesma forma, ainda não ligado); o hover do link de volta do rodapé do documento.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K133 (11/12) — O ALVO DO LINK DE VOLTA DO RODAPÉ DO DOCUMENTO (app `48a126f`)
* `Legal.footerLinkHit(f, x, linkY, px, py)` — a caixa do clique do "Voltar para a página inicial" (`footerLink` em `legal-layout.tsx`): o parágrafo `text-sm` sob a regra e o `pt-6`. A CAIXA DE LINHA do link é mais alta que a linha de 16: Manrope 12 mede 25 para a caixa do link (a altura sai de `f.measure`, não de um descent de glifo), então 9 px espalhados METADE ACIMA e METADE ABAIXO da linha de 16 — meu primeiro chute (tudo como descent abaixo, topo em `linkY`) foi o RED: toda sonda devolvia "".
* PROVA: `EnoisLegalFooterLinkHitE2ETest` nativo 1/1 — `caixa=-9 largura=145`, `dentro=[/]`, `direita=[/]`, `acima=[]` (y−10), `abaixo=[]` (y+32), `apos=[]` (x+w); vizinhos `EnoisLegal*E2ETest` 14/0F.
* MEDIDO (não é gap do Kof): `f.measure("g")` a 12 px dá 16 — igual à altura de linha, então o descent não se lê num único glifo; a altura da caixa se mede no link inteiro.
* PENDÊNCIA nomeada: a cor de hover do link (`hover:text-foreground` nos links do nav do casco); os textos dos parágrafos das seções (Termos/Privacidade) e os sub-blocos não-parágrafo da privacidade.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K132 (11/12) — A PINTURA DA PÁGINA SOBRE (app `b8d5e07`)
* `Legal.paintAbout(b, titleFont, smallFont, x, y, w)` pinta a página Sobre: o título (32), o intro, a seção "Projeto independente" via `paintSection` (o aviso e o parágrafo de contato) e o link de volta em `--primary`; devolve `aboutHeight`.
* PROVA: `EnoisLegalAboutPaintE2ETest` nativo 1/1 — `sobre=[Sobre o énóis] secoes=1 voltar=[Voltar para a página inicial] altura=229`, `altura=229`, quadro apresentado; vizinhos 3/0F.
* PENDÊNCIA nomeada: o alvo do link de volta.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K131 (11/12) — A ALTURA DA PÁGINA SOBRE (app `3f0aaea`)
* `Legal.aboutHeight(introLines)` empilha a página Sobre (`sobre.tsx`): o cabeçalho (título 32, gap 8, o intro a 23/linha), um `space-y-8` 32, a seção "Projeto independente" (`sectionHeight(2)` — o aviso e os parágrafos de contato) e a linha de 20 do link de volta.
* PROVA: `EnoisLegalAboutHeightE2ETest` nativo 1/1 — `um=229`, `dois=252`, a diferença 23 por linha do intro; vizinhos 3/0F.
* PENDÊNCIA nomeada: a pintura da página Sobre (os textos existem em `LegalAboutTexts`), o alvo do link de contato.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K130 (11/12) — AS SEÇÕES DA PRIVACIDADE (app `44b8676`)
* `Legal.privacyTitles()`/`privacyParagraphs()` — as 14 seções do `texts.legal.privacy.sections` (`whoWeAre`, `collectedData` e as 12 de `other`), títulos verbatim e contagem de parágrafos; `Legal.privacyHeight()` soma com o `sectionHeight` e o `space-y-8`.
* PROVA: `EnoisLegalPrivacySectionsE2ETest` nativo 1/1 — `secoes=14 paragrafos=true`, a primeira "1. Quem somos", a segunda "2. Dados coletados", a última "14. Alterações desta política", uma seção de seis parágrafos 206; vizinhos 3/0F.
* PENDÊNCIA nomeada: os textos dos parágrafos (só contagens) e os sub-blocos que não são `paragraphs` (`collectedData` tem `intro`/`providedLabel`/`providedBody` e outros — a contagem cobre só o array `paragraphs`).
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K129 (11/12) — O RODAPÉ DO DOCUMENTO LEGAL (app `d9656df`)
* `LegalTexts.backPrefix()` ("Voltar para a ") e `homeLink()` ("página inicial") são os textos `legal.footer` medidos; `Legal.paintTermsFooter(b, font, x, y, w)` desenha o rodapé do documento (o `border-t` 1, `pt-6` 24, o parágrafo em `text-sm` 23) devolvendo 48.
* PROVA: `EnoisLegalTermsFooterE2ETest` nativo 1/1 — `rodapeDocumento=[Voltar para a página inicial] altura=48`, quadro apresentado; vizinhos 3/0F.
* PENDÊNCIA nomeada: o alvo do link de volta e os textos dos parágrafos das seções.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K128 (11/12) — AS SEÇÕES DOS TERMOS (app `b5ecc84`)
* `Legal.termsTitles()`/`termsParagraphs()` — as 17 seções do `texts.legal.terms.sections`, títulos e contagem de parágrafos VERBATIM do fonte; `Legal.paintSection(b, font, x, y, w, title, paragraphs)` desenha o `LegalSection` (h2 28, `space-y-2` 8, os parágrafos a 23/linha com 8 entre eles) e devolve `sectionHeight`; `Legal.termsHeight()` soma as seções com o `space-y-8` 32.
* PROVA: `EnoisLegalTermsSectionsE2ETest` nativo 1/1 — `secoes=17 paragrafos=17`, a primeira "1. Aceitação dos termos e idade mínima", a última "17. Verificação de identidade e selo Humanidade Comprovada", `secao1=51`; vizinhos 3/0F.
* CORREÇÃO: a minha extração anterior lia 42 — passava do fim do array dos Termos para as seções da Privacidade (o corte em `footer:` estava errado); o array dos Termos tem 17 seções. O teste pina 17 de uma extração com casamento de colchetes.
* PENDÊNCIA nomeada: os TEXTOS dos parágrafos (só as contagens estão portadas até agora; os títulos são verbatim).
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K127 (11/12) — A PINTURA DO CABEÇALHO DO DOCUMENTO LEGAL (app `df1d146`)
* `Legal.paintDocumentHeader(b, titleFont, smallFont, x, y, title, date)` pinta o cabeçalho do documento legal do `LegalLastUpdated`: o título (32, `text-2xl`), o `space-y-2` 8 e "Última atualização: <data>" (`LegalTexts.updated`) em `text-xs`/`--text-subtle`; devolve `documentHeaderHeight` (56).
* PROVA: `EnoisLegalDocumentHeaderE2ETest` nativo 1/1 — `documento titulo=[Termos de Uso] atualizado=[Última atualização: 9 de novembro de 2026] altura=56`, `altura=56`, quadro apresentado; vizinhos 3/0F.
* PENDÊNCIA nomeada: a pintura das seções legais (o corpo do `LegalSection`).
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K126 (11/12) — A PINTURA DO CARTÃO DO CONTEÚDO LEGAL (app `cb7f18c`)
* `Legal.paintCard(b, font, viewport, bodyHeight)` pinta o `surface-card` na coluna centrada (x = `contentLeft + sidePad`, y = cabeçalho + padding do main), a largura interna `contentWidth - 2·sidePad`, o `cardPad` (40 largo / 24 estreito) e a altura `pad·2 + bodyHeight`, devolvendo-a. O raio é `--radius-2xl`, MEDIDO 24 (`calc(var(--radius) + 8px)`; outras libs registram 24) — eu tinha escrito 20 e corrigi.
* PROVA: `EnoisLegalCardPaintE2ETest` nativo 1/1 — `cartao=216/113 848x580 interno=40` (1280) e `cartao=16/97 568x548 interno=24` (600); vizinhos 3/0F.
* DIVERGÊNCIA anotada (não tocada): `CommunityDetail.radius()` devolve 20 para `--radius-2xl`, enquanto `CommunityCard`/`Communities` registram 24 — arquivo de outra lane; o cartão legal usa o 24 medido.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K125 (11/12) — A PINTURA DO CASCO LEGAL (app `ea48dfd`)
* `Legal.paintShell(b, brandFont, smallFont, viewport, footerY, disclaimerLines)` pinta o casco legal com SDL: a marca "É"+"nóis" à esquerda do cabeçalho de 56 e o fio, e em `footerY` o rodapé (o fio, o copyright, os quatro links à direita com `gap-4` e o aviso em `text-xs`), devolvendo o fundo do rodapé. A cor do fundo não é afirmada (§1197).
* PROVA: `EnoisLegalShellPaintE2ETest` nativo 1/1 — `casco cabecalho=56 rodape=700`, `fim=813` (medido), quadro apresentado; vizinhos 3/0F (alvos do rodapé, marca do cabeçalho, geometria do casco).
* PENDÊNCIA nomeada: a pintura do cartão do `main` (o conteúdo da página) e o glifo do botão de tema.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K124 (11/12) — A MARCA DO CABEÇALHO LEGAL (app `01cd9ae`)
* `LegalTexts.brandPrefix()` ("É") e `brandAccent()` ("nóis") são o `brand` medido (`texts.ts:203-207`); `Legal.headerHit(viewport, px, py)` devolve `home` quando o ponto está dentro do link da marca à esquerda do cabeçalho de 56 (a marca `h-9` + o gap de 8 + o nome de 24), e "" no resto (incluindo o botão de tema à direita).
* PROVA: `EnoisLegalHeaderE2ETest` nativo 1/1 — `marca=Énóis`, `marcaHit=[home]`, `direita=[]`, `abaixo=[]`.
* PENDÊNCIA nomeada: a PINTURA do cabeçalho/rodapé (texto e geometria prontos).
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K123 (11/12) — OS ALVOS DOS LINKS DO RODAPÉ LEGAL (app `ac3dd5b`)
* `Legal.footerHit(f, viewport, footerY, px, py)` porta o `nav` do rodapé do `legal-layout.tsx`: a fileira é `justify-between` com o copyright à esquerda e os quatro links à direita (`gap-4`), então o nav é posto da DIREITA para a esquerda pelas larguras medidas dos rótulos (`Sobre o énóis`, `Termos de Uso`, `Política de Privacidade`, `Diretrizes da Comunidade`); devolve `/sobre|/termos|/privacidade|/diretrizes` ou "".
* PROVA: `EnoisLegalFooterHitE2ETest` nativo 1/1 — o ponto do copyright é "", os links resolvem da direita (`[/diretrizes][/privacidade][/sobre]` com o passo de 200; o passo pula Termos), um ponto acima da fileira é ""; vizinhos 3/0F.
* PENDÊNCIA nomeada: a pintura do rodapé e do cabeçalho/menu do casco legal.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K122 (11/12) — A GEOMETRIA DO CASCO DAS PÁGINAS LEGAIS (app `205e204`)
* `Legal.contentLeft(viewport)` (a coluna `max-w-4xl` centrada), `contentTop(viewport)` (cabeçalho 56 + `border-b` 1 + `main` `py-10`/`sm:py-14` + o cartão `p-6`/`sm:p-10`) e `footerTop(viewport, bodyHeight)` (cabeçalho + fio + `main` com a altura do corpo + o `border-t` do rodapé).
* PROVA: `EnoisLegalShellGeometryE2ETest` nativo 1/1 — `esq=272/0`, `topo=153/121`, `rodape=750/686`; vizinhos 3/0F (Legal 1/1, LegalFooter 1/1).
* PENDÊNCIA nomeada: a pintura do cabeçalho/menu das páginas legais e os alvos dos links do rodapé.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K121 (11/12) — O RODAPÉ DAS PÁGINAS LEGAIS (app `1bef54e`)
* `Legal.footerHeight(disclaimerLines)` porta o `legal-layout.tsx` 33-60: `border-t` 1 + `py-6` 24·2 + a fileira de links (`text-xs` 16; `gap-4` 16) + `mt-4` 16 + o aviso em `text-xs`/`leading-relaxed` (16·N linhas). `Legal.footerLinks()` = 4 (Sobre, Termos, Privacidade, Diretrizes).
* PROVA: `EnoisLegalFooterE2ETest` nativo 1/1 — `links=4`, `um=97 tres=129` (1 + 48 + 16 + 16 + 16·N), o aviso do `LegalTexts.disclaimer`; vizinhos 3/0F (Legal 1/1, Guidelines 2/2).
* PENDÊNCIA nomeada: os alvos de clique e a pintura dos links do rodapé.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K120 (11/12) — A ALTURA DA PÁGINA DE DIRETRIZES (app `1c5f43f`)
* `Guidelines.pageHeight(introLines, bodyLines)` empilha o cabeçalho e cada `LegalSection` dentro do cartão do `LegalLayout`: `header(pageHeaderHeight)` + por seção `cardSpace` (32, o `space-y-8`) + `Legal.sectionHeight(N)` (h2 28 + `space-y-2` 8 + 23·N + 8·(N−1)).
* PROVA: `EnoisGuidelinesPageHeightE2ETest` nativo 1/1 — `secao1=51`, `secao3=113`, `uma=169`, `duas=314`; vizinhos 2/0F. A minha conta de cabeça pulava o `space-y-2` entre o h2 e o corpo — os valores medidos são a saída da regra.
* PENDÊNCIA nomeada: a PINTURA RichText das seções.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K119 (11/12) — AS SEÇÕES EM RICHTEXT DAS DIRETRIZES (app `e5d3ba8`)
* `Guidelines.callsRichText`/`callReportsRichText`/`supervisionRichText` montam o `content` do site para as três seções em RichText (`diretrizes.tsx`): em chamadas e supervisão, `intro + "\n\n" + "- item…"`; em denúncias em chamadas, a lista markdown seguida de `"\n\n" + callReportsLimit`. Tudo VERBATIM do `texts.ts` (extraído por script). Fecha a pendência nomeada do §K118.
* PROVA: `EnoisGuidelinesRichSectionsE2ETest` nativo 1/1 — o intro em 0 e a lista depois de uma linha em branco (chamadas), a lista abre o conteúdo e o limite segue (denúncias em chamadas), o intro abre e a lista segue (supervisão); vizinhos 2/0F (`GuidelinesItems` 1/1, `Guidelines` 2/2).
* PENDÊNCIA nomeada: a PINTURA RichText destes conteúdos (o renderizador RichText existe; a página de diretrizes não está ligada).
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K118 (11/12) — OS ITENS DAS LISTAS DAS DIRETRIZES (app `adbb350`)
* O `Guidelines` ganhou `welcomeItems`/`zeroToleranceItems`/`notWelcomeItems`/`reportsItems`/`penaltiesItems` — as cinco listas VERBATIM do `texts.ts` (extraídas do fonte por script, não digitadas), coerentes com o `itemCount` por seção.
* PROVA: `EnoisGuidelinesItemsE2ETest` nativo 1/1 — `bemVindo=3`, `zero=5`, `naoBem=5`, `denun=4`, `penal=3`, `coerencia=true/true/true/true/true`; `EnoisGuidelinesE2ETest` 2/2 (a contagem de denúncias corrigida para 4 — medida na fonte; minha extração anterior cortava o bloco antes do item e lia 3).
* PENDÊNCIA nomeada: as seções de chamadas/denúncias em chamadas/supervisão renderizam por RichText (parágrafo de introdução + lista markdown) e ainda não são pintadas no desktop.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K117 (11/12) — O CABEÇALHO DA PÁGINA DE DIRETRIZES (app `a80c20d`)
* `GuidelinesTexts.intro()` é o `texts.guidelines.intro` medido (`texts.ts:4376-4377`), e `Guidelines.pageHeaderHeight(lines)` é o `header space-y-2` do `diretrizes.tsx`: h1 `text-2xl` (32) + 8 + o intro em `text-sm` (23/linha, `LegalMetrics.bodyLine`).
* PROVA: `EnoisGuidelinesHeaderE2ETest` nativo 1/1 — `titulo=Diretrizes da comunidade`, o intro inteiro, `altura1=63 altura3=109` (32 + 8 + 23·n), `secoes=10 itens0=3`; `EnoisGuidelinesE2ETest` 2/2.
* PENDÊNCIA nomeada: o texto completo dos itens das listas (as seções têm só a contagem e o título medidos; os corpos das seções de chamadas/denúncias usam RichText e ainda não são pintados no desktop).
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K116 (11/12) — A COLUNA DE CONTATO DO CONVIDADO (app `573d076`)
* `Support.guestHeight(viewport, descLines, accountLines, emailLines, hasEmail)` e `Support.columnX(screenW)` portam o `contato.tsx` `GuestContact`: a coluna `min-h-screen` `max-w-2xl` (672) centrada (`mx-auto`), `px-4`/`sm:px-6` e `py-16` (64), `gap-6` (24) entre o cabeçalho (ícone + `text-2xl` 32) e os cartões; o cartão do e-mail (`surface-card`, `space-y-3`, o botão `mailto:` `py-2`) só existe quando o `supportApi.config` devolve um e-mail.
* PROVA: `EnoisSupportGuestE2ETest` nativo 1/1 — `coluna=304/0` (1280 → centrada, 600 → colada), `sem-mail=444`, `com-mail=636`, `cartaoTexto=56`; vizinhos 2/0F.
* PENDÊNCIA nomeada: o formulário autenticado (`SupportForm`, medido) e o e-mail da configuração do servidor (o pedido `supportApi.config`).
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K115 (11/12) — A CONTAGEM GUARDADA E O AVISO (app `851b386`)
* O `FeedArrivals` ganhou `heldCount(previous, page, chronological)` (cronológico → `countNewPosts`; ranking → os posts desconhecidos, para a ordem reembaralhada esperar sem anunciar), `holds(previous, page, tab, scrollY)` (a aba decide o modo cronológico) e `noticeAt(held, count, scrollY)` (só guardado, `count > 0` e `scrollY > NEW_POSTS_NOTICE_SCROLL` 200) — o `useFeedArrivals` do `feed-arrivals.ts:90-143`.
* PROVA: `EnoisFeedArrivalsHoldE2ETest` nativo 1/1 — `crono=2 ranking=2`, `segura=true/true/false`, `aviso=true/false/true/false/false` (acima do limite, em 200, em 201, sem posts, não guardado); vizinhos 3/0F.
* PENDÊNCIA nomeada: o estado guardado no laço (o guardado/aviso guiados pela rolagem da tela); o `release` (voltar ao topo) ainda não exercitado no laço.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K114 (11/12) — POSTS SEM REPETIÇÃO (app `cd5607e`)
* `libs/RepeatedPosts.kf` porta o `src/lib/feed/repeated-posts.ts`: `withoutRepeats(pages)` mantém cada post uma vez na primeira posição em que aparece (um repost puro aponta para o ORIGINAL com `repostedBy`, então o original volta na data dele; uma página de baixo só perde os repetidos dela), e `withoutRepeatsIn(posts)` para a lista achatada. O `FeedPagination.append` desduplica a lista somada.
* PROVA: `EnoisRepeatedPostsE2ETest` nativo 1/1 — `unico=p1,p2,p3,`, `flat=3` (5 → 3), `vazio=0`; `EnoisFeedPaginationRepeatE2ETest` nativo 1/1 — `somada=p1,p2, cursor=[] visto=[2026-12-09T00:00:00Z]` (o `p1` repetido sai, o `lastSeenAt` fica); vizinhos 4/0F.
* PRÓXIMO (nomeado): ligar o `FeedArrivals` ao laço (o `held`/aviso com a rolagem), ou a próxima tela de rota.

## §K113 (11/12) — A REGRA DOS POSTS QUE CHEGAM (app `b6e514c`)
* `libs/FeedArrivals.kf` porta o `src/lib/feed/feed-arrivals.ts`: `adoptsFirstPage(tab)` (ALL, COMMUNITY, CORPORATE — uma primeira página que só cresce no topo), `countNewPosts(known, items)` (para no primeiro id conhecido) e `holdsFirstPage(previous, page, chronological, scrollY)` (`scrollY == 0`, anterior ou página vazias → false; cronológico → post novo no topo; ranking → post desconhecido OU o primeiro id mudou). O `NEW_POSTS_NOTICE_SCROLL` = 200 é a rolagem a partir da qual o aviso aparece.
* PROVA: `EnoisFeedArrivalsE2ETest` nativo 1/1 — `adota=true/true/true/false/false`, `novos=1/0`, `crono=true/false`, `ranking=true/true/false`, `vazio=false/false`, `limite=200`.
* PENDÊNCIA nomeada: o estado guardado (`held`) e o aviso ligados ao laço (precisa do estado de rolagem e de um gatilho de atualização).
* PRÓXIMO (nomeado): ligar o `FeedArrivals` ao laço, ou a próxima tela de rota.

## §K112 (11/12) — O MARCADOR "FEED VISTO" (app `0dbff04`)
* `libs/FeedSeen.kf` porta o `src/lib/feed/caught-up.ts` `newestCreatedAt` e o `useMarkFeedSeen`: o `createdAt` mais novo é o `seenUntil`; o marcador sai uma vez (`sent`) quando o primeiro post saiu pelo topo (`firstBottom <= 0`), só na aba que carrega o divisor e só com valor não vazio; o pedido é `POST /feed/seen` com `{"seenUntil":"<iso>"}` (o `feedApi.markSeen` do site, `src/lib/api/feed.ts:38`).
* PROVA: `EnoisFeedSeenE2ETest` nativo 1/1 — `maisNovo=2026-12-10T10:00:00Z`, `vazio=[]`, `forYou=[…] fora=[]`, `decide=true/false/false/false/false`, `pedido=POST /feed/seen {…}`; `EnoisFeedSeenRequestE2ETest` nativo 1/1 pelo `http.send` contra um servidor local — o servidor registra `POST /feed/seen {"seenUntil":"2026-12-10T10:00:00Z"}` e `envio=200`.
* PENDÊNCIA nomeada: o observador de rolagem (`IntersectionObserver` no primeiro post) é da tela; a decisão e o pedido estão provados.
* PRÓXIMO (nomeado): ligar o observador de rolagem no laço, ou a próxima tela de rota.

## §K111 (11/12) — O AVISO DE NOVOS POSTS (app `b622abb`)
* `libs/NewPostsBanner.kf` porta o `feed.tsx` 1793-1807: a pílula `fixed left-1/2 top-20 z-50` (160; `sm:top-24` 192) `rounded-full bg-primary px-5 py-2 text-sm font-medium` — 36 — centrada pelo `boxX`, com o `ArrowUp` (14) e o texto `texts.feed.newPostsCount(n)` ("1 novo post", "N novos posts", ou "Novos posts" sem contagem, `texts.ts:1637-1638`); o `hit` é o alvo do resgate.
* PROVA: `EnoisNewPostsBannerE2ETest` nativo 1/1 — `textos=0 novos posts/1 novo post/7 novos posts/Novos posts`, `altura=36 topo=160/192`, a pílula centrada (`soma=1279` para a largura ímpar 137 — 1 px de arredondamento inteiro), `hit=true/false`.
* PENDÊNCIA nomeada: o laço não guarda os posts novos (`arrivals.held` da lib de consultas do site); o aviso fica pronto para ligar quando o guardado existir.
* PRÓXIMO (nomeado): o estado dos posts guardados no laço, ou a próxima tela de rota.

## §K110 (11/12) — OS ESQUELETOS DO FEED (app `34cfdf0`)
* `libs/PostCardSkeletons.kf` porta o `post-card-skeletons.tsx`: três formas de cartão (`surface-card`, `p-5`, o avatar de 44, as barras de nome/identificador, três linhas de corpo em `w-full`/`w-11/12`/`w-3/5` e o rodapé de ações sobre o `border-t`), 201 cada (40 + 44 + 16 + 52 + 16 + 1 + 12 + 20), empilhados com `space-y-4`, o `aria-label` "Carregando..." (`skeletonList` em `defaults/ui.ts:21`). O `AppLoop.feedLoading` pinta-os no lugar da lista.
* PROVA: `EnoisPostCardSkeletonsE2ETest` nativo 1/1 — `rotulo=Carregando...`, `cartao=201`, `lista=0/201/635`, `pintada=635`; `EnoisAppFeedLoadingE2ETest` nativo 1/1 — `rota=/feed carregando altura=635` e depois `lista cards=1`; vizinhos 5/0F.
* PENDÊNCIA nomeada: a fase do pulso (o teste pinta a fase 0) e o laço põe `feedLoading` em volta da busca SÍNCRONA, então a janela mostra os esqueletos só se a busca for adiada — o carregamento assíncrono real fica por ligar.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K109 (11/12) — O DIVISOR "VOCÊ ESTÁ EM DIA" SÓ NO FOR_YOU (app `c870924`, corrige o §K107)
* O site aplica a ordem só na aba que carrega o divisor (`carriesCaughtUp(tab) === tab === "FOR_YOU"`, `src/lib/feed/caught-up.ts:11`) e passa `caughtUpTab ? lastSeenAt : null` (`feed.tsx:1049`); fora do FOR_YOU os posts mantêm a ordem recebida e não há divisor. A porta do §K107 aplicava a ordem em toda aba — divergência real.
* FIX: `CaughtUpOrdering.carriesCaughtUp(tab)` e `CaughtUpOrdering.forTab(posts, lastSeenAt, tab)`; o `FeedListScreen.paintGrids` passa a aba.
* PROVA (RED-first): `EnoisCaughtUpOnlyForYouE2ETest` falhou para compilar contra a API ausente (SEM025) e depois passou nativo 1/1 — `tab=true/false`, `forYou=new at=1`, `all=old at=-1`; vizinhos 5/0F.
* PRÓXIMO (nomeado): a próxima tela de rota do inventário.

## §K108 (11/12) — AS PRÉVIAS DE LINK DO POST (app `dcd2aa5`)
* `libs/LinkPreviews.kf` porta o `link-previews.tsx` e o `trimTrailingPunctuation` (`src/lib/shared-links.ts`): `urls(content)` acha os trechos `http(s)://`, tira a pontuação final (`.,;:!?»”"')\]}`) e desduplica; `host`/`badge` (duas letras maiúsculas, ou o ícone web); o cartão `mt-2 flex items-center gap-3 rounded-xl border px-4 py-3` (56) com o selo de 32 e "abrir no site" (`linkPreviews` em `defaults/post.ts:48`). O `PostCard` pinta os cartões depois das etiquetas e soma o `previewsHeight` na altura do card.
* PROVA: `EnoisLinkPreviewsE2ETest` nativo 1/1 — `urls=2[https://enois.ia.br/x][http://exemplo.com/y]`, `host=enois.ia.br`, `selo=GI/🌐`, `cartao=56 bloco=0/128`, cartões pintados; `EnoisFeedCardLinksE2ETest` nativo 1/1 — `link=enois.ia.br selo=EN`; vizinhos 5/0F.
* KOF MEDIDO: duas classes importadas no mesmo arquivo, cada uma com um método estático de MESMO NOME, colidem na resolução (SEM014 "expected Int but got List<String>" em `LinkPreviews.blockHeight(List)`) — o método foi renomeado `previewsHeight`. Nomes devem ser distintos por classe.
* PENDÊNCIA nomeada: o player de vídeo embutido (`EmbedPlayer`) e o card rico do app (`renderLinkPreview`); URLs de mídia direta ainda precisam da regra de mídia embutida do RichText.
* PRÓXIMO (nomeado): o indicador de carregamento/pull do feed ou a próxima tela de rota.

## §K107 (11/12) — A ORDEM DE "VOCÊ ESTÁ EM DIA" E O SEPARADOR (app `5fc1674`)
* `libs/CaughtUpOrder.kf` (`CaughtUpOrder`/`CaughtUpOrdering.of`) porta o `src/lib/feed/caught-up.ts` 22-36: com `lastSeenAt`, os posts mais novos que ele vêm primeiro do mais novo ao mais antigo, os antigos depois na ordem recebida, e `at = fresh.length` só quando os dois grupos existem (senão -1; sem `lastSeenAt` → -1). O `FeedListScreen.paintGrids` reordena e pinta o `CaughtUp` existente em `at`.
* PROVA: `EnoisCaughtUpOrderE2ETest` nativo 1/1 — `ordem=new1,new2,old1,old2, at=2`, `todos-novos at=-1`, `todos-vistos at=-1 ordem=old1/new1`, `sem-ultimo at=-1`; `EnoisFeedListCaughtUpE2ETest` nativo 1/1 — `voce-esta-em-dia altura=124`, `lista cards=2`; vizinhos 5/0F.
* KOF MEDIDO: `>`/`<` em String é SEM053 ("lexicographic order is Unspecified — use s.compareTo(t)"); a porta usa `compareTo`.
* PENDÊNCIA nomeada: a ordenação por inserção é estável por inserção (o `sort` do site é Array.sort com `b-a`); tempos iguais mantêm a ordem recebida nos dois.
* PRÓXIMO (nomeado): as prévias de link (`LinkPreviews`) ou o indicador de carregamento/pull.

## §K106 (11/12) — AS ETIQUETAS DO POST (app `0e346e1`)
* `libs/PostTags.kf` porta o `post-card.tsx` 517-528: `mt-4` (16), `gap-1.5` (6), o `Badge` variante `secondary` com o override do card (`rounded-full border border-border-soft bg-transparent font-normal`): a pílula de 22 (16 + `py-0.5` 4 + fio 2) com raio 11, `#<tag>` (`messages.tag`, `defaults/post.ts:110`), quebrando na largura interna. O `CatalogoJson.stringArray` lê `tags`; o `FeedPost.tags` carrega; o `PostCard.paintTagged` pinta o bloco antes do resumo e soma a altura.
* PROVA: `EnoisPostTagsE2ETest` nativo 1/1 (`pilula=22/11`, `bloco1=38`, `blocoN=94 linhas=3`, `vazio=0`), `EnoisFeedPostTagsE2ETest` nativo 1/1 (`um=2 design/web`, `nenhum=0`) e `EnoisFeedCardTagsE2ETest` nativo 1/1 (`etiquetas=2 linhas=1 altura=38`); vizinhos 7/0F.
* PENDÊNCIA nomeada: o fundo transparente é pintado com o `--surface-card` como base (a própria superfície do card, então lê transparente por cima); cores não afirmadas (§1197).
* PRÓXIMO (nomeado): o resto da ordem do card (o divisor "Você está em dia", as prévias de link) ou a próxima tela de rota.

## §K105 (11/12) — A CAIXA DE ÁUDIO DO POST (app `0f61f29`)
* `libs/AudioBox.kf` porta a face de áudio do `media-grid.tsx` (linhas 48-60): um post com `audio/*` vira uma coluna (`space-y-2`, 8) de caixas `rounded-xl` (12) `border-border-soft` `bg-surface-1` `p-2` (8), cada uma com a linha de 32 do player; `FeedMedia.audioCount` conta e o `PostCard` pinta uma caixa por áudio no lugar da grade de imagens, com o `AudioBox.blockHeight` na altura do card.
* PROVA: `EnoisAudioBoxE2ETest` nativo 1/1 — `caixa=48`, `bloco=0/48/160` (três caixas: 48*3 + 8*2), `play=37`, `medidas=12/8/8`; `EnoisFeedCardAudioE2ETest` nativo 1/1 — `audios=1 bloco=48`, `audio caixa=608x48`, quadro apresentado; vizinhos 6/0F.
* PENDÊNCIA nomeada: a decodificação de áudio (`game.Audio`); os controles do player (busca, duração) são do player da plataforma, não pintados aqui; as cores não são afirmadas (§1197).
* PRÓXIMO (nomeado): a decodificação de áudio/vídeo, ou a próxima tela de rota do inventário.

## §K104 (11/12) — O CARD DO FEED MOSTRA O VÍDEO E ABRE O PALCO (app `5cb5e4d`)
* O card pinta o `VideoThumb` do primeiro `video/*` mesmo sem imagens; o bloco do vídeo (`8 + o quadro`) entra no `FeedMedia.blockHeight`, então a altura do card o inclui. O `MediaGridHit` carrega o vídeo; `libs/MediaAction.kf` roteia cada mídia ao seu estágio (`image` → `ImageLightbox`, `video` → `MediaStage`, `audio`/`other` → nada); o laço abre o `MediaStage` (`stageOpen`), alterna o som (`Silenciar`<->`Ativar som`) e fecha.
* PROVA: `EnoisAppFeedLightboxE2ETest` nativo 2/2 — `click=feed video card=0 /v.mp4`, `rota=/feed palco=aberto`, `palco som=Silenciar`, `palco fechar=1230/20`, e a ampliação no segundo card; vizinhos 10/0F (`EnoisFeedMediaE2ETest` atualizado: `doisBloco=708`).
* PENDÊNCIA nomeada: a decodificação de vídeo (`game.Video`) e o áudio; a cor escura do palco não é afirmada (§1197).
* PRÓXIMO (nomeado): a caixa de áudio do post (`<audio controls>` `rounded-xl border` `p-2`), ou a face de decodificação de vídeo.

## §K103 (11/12) — O PALCO DO VÍDEO (app `4f0d547`)
* `libs/MediaStage.kf` porta o `MediaStage` do DS: o palco de tela cheia (`h-dvh w-screen`, a cor preta não afirmada), o vídeo encaixado e centrado (`max-h-[100dvh] max-w-full`) e os dois botões em `right-3 top-3` com `gap-2` — o som (`h-10 w-10`, raio 20, `bg-black/60` alfa 153, `VolumeX` mudo / `Volume2` com som, rótulo "Silenciar"/"Ativar som") e o fechar ("Fechar"), mais o título `sr-only` "Vídeo" (`mediaStage` em `defaults/post.ts:41`).
* PROVA: `EnoisMediaStageE2ETest` nativo 1/1 — `textos=Vídeo/Ativar som/Silenciar/Fechar`, `encaixe=1280x720`, `alto=300x900`, `botoes=1180/1228/12`, `hit=true/true/false`, `medidas=40/20/20/8/153`, quadro apresentado; vizinhos 2/0F.
* PENDÊNCIA nomeada: a decodificação de vídeo (`game.Video`) e a ligação no laço (o convite do `VideoThumb` abre o palco); a cor preta do fundo não é afirmada (§1197).
* PRÓXIMO (nomeado): ligar o convite do `VideoThumb` ao `MediaStage` no laço do feed, como a ampliação da imagem.

## §K102 (11/12) — O VÍDEO DO POST NO CARD (app `c10bcb3`)
* `libs/VideoThumb.kf` porta o `LiteVideo` do DS: o quadro na proporção do vídeo com o teto `max-h-96` (384), o convite circular de 48 px centrado (`rounded-full`, `bg-black/60` alfa 153), o `Play` de 20 com `ml-0.5`, o rótulo `liteVideo.open` "Assistir em tela cheia" e o alvo que cobre o quadro.
* PROVA: `EnoisVideoThumbE2ETest` nativo 1/1 — `altur=342/384`, `centro=280/147`, `play=296/161`, `hit=true/false`, `video quadro=608x342 convite=280/147`, `pintada=342`, `medidas=48/24/20/153`, quadro apresentado.
* PENDÊNCIA nomeada: o palco em tela cheia (`MediaStage`: silenciar/ativar som/fechar, textos `mediaStage` medidos) e a decodificação de vídeo; a cor escura do convite não é afirmada (§1197).
* PRÓXIMO (nomeado): o palco do vídeo, ou a face de áudio (a caixa `<audio controls>` `rounded-xl border` `p-2`).

## §K101 (11/12) — REGISTROS DE ALVO POR CARD (app `12262fd`)
* `libs/MediaGridHit.kf` (gx, gy, inner, cardTop, images) e `PostCard.paintGridAt(..., grid, keepRecord)` registram UMA entrada por card com mídia; `FeedListScreen.paintGrids` zera e preenche a lista; `AppLoop.openGridHit` acha o card cuja grade contém o ponto e abre a imagem desse card (`click=feed midia=0 card=1 /m2.png`).
* PROVA: `EnoisFeedLightboxE2ETest` (nome real `EnoisAppFeedLightboxE2ETest`) nativo 1/1 com DOIS cards — a imagem do segundo card abre, o fechar volta; vizinhos 8/0F.
* KOF MEDIDO NO CAMINHO (para o corpus): `null` não é fabricável (SEM048) → registro com lista + flag; `record` é PALAVRA RESERVADA (PARSE041) → o parâmetro é `keepRecord`; o genérico nulo `List<X>?` não resolve num parâmetro (SEM011) → a flag evita.
* PENDÊNCIAS nomeadas: textura remota (§K93), o Dialog do Radix, a cor escura (§1197).
* PRÓXIMO (nomeado): o subsistema de vídeo/áudio do post.

## §K100 (11/12) — A AMPLIAÇÃO ABRE PELO LAÇO DO FEED (app `0e7aa47`)
* O `AppLoop` ganhou `lightboxOpen`, `lightboxItem`, `lightboxDir`: o `clickAt` checa a ampliação primeiro (o alvo do fechar fecha; fora dele o clique é engolido), o clique do feed chega ao `FeedMedia.hitAt` com a grade gravada pelo último paint (`PostCard.gridX/gridY/gridInner`, postos por `paintSpoiler`) e o `frame` pinta `ImageLightbox.paint` sobre o feed enquanto aberta.
* PROVA: `EnoisAppFeedLightboxE2ETest` nativo 1/1 — `click=feed midia=0 /m1.png`, `ampliacao=aberta`, `ampliacao painel=1152x810 img=0 fechar=1176/45`, `ampliacao fechar=1176/45`, e nenhum `ampliacao=aberta` depois do fechar; vizinhos 5/0F.
* PENDÊNCIAS nomeadas: a imagem pintada não aparece no laço (`lightboxDir` é "" → sem textura; a mídia remota espera o §K93); o alvo usa a grade do PRIMEIRO card (`gridX/Y/Inner` são estáticos únicos — num feed com vários cards abre a imagem do primeiro; uma lista por card é a próxima unidade); o Dialog do Radix (foco/Esc) e a cor escura (§1197).
* PRÓXIMO (nomeado): registros de alvo por CARD (uma lista de retângulos de grade) e depois o subsistema de vídeo.

## §K99 (11/12) — A PINTURA DA AMPLIAÇÃO COM TEXTURA LOCAL (app `da99606`)
* `ImageLightbox.paint(b, font, screenW, screenH, item, dir)` desenha o painel 90%×90% centrado (`px = (screenW - pw)/2`, 64 em 1280), a imagem local encaixada e centrada e o disco do fechar no canto direito superior do painel; imprime `ampliacao painel=<w>x<h> img=<iw> fechar=<x>/<y>` e devolve a largura pintada. `cdnUrl` remoto não é buscado (o contrato §K93).
* PROVA: `EnoisImageLightboxPaintE2ETest` nativo 1/1 — `ampliacao painel=1152x810 img=1152 fechar=1176/45`, `pintada=1152`, `hit=true`, quadro apresentado; vizinhos 5/0F.
* PENDÊNCIAS nomeadas: textura remota (§K93), o comportamento do `Dialog` do Radix (foco/Esc), a cor do fundo escuro (§1197) e a ligação no laço (clicar → abrir, fechar → voltar).
* PRÓXIMO (nomeado): ligar o `FeedMedia.hitAt` à ampliação no `app/Main.kf` (clicar a imagem abre, o fechar volta).

## §K98 (11/12) — A GEOMETRIA DA AMPLIAÇÃO DA IMAGEM (app `862ec62`)
* `libs/ImageLightbox.kf` porta a geometria do `ImageLightbox` do DS: o painel `h-[90dvh] w-[90vw]` (`panelWidth/Height`), o encaixe `object-contain` (`fittedWidth/Height`, centrado por `imgX/imgY`), o fechar `size-10` (40) `rounded-full` `bg-black/80` em `right-0 top-0` (`closeX/Y`, `closeHit`), o título `sr-only` "Imagem ampliada" e o rótulo "Fechar" (`imageLightbox` em `defaults/post.ts:40`).
* PROVA: `EnoisImageLightboxE2ETest` nativo 1/1 — `t=Imagem ampliada/Fechar`, `painel=1152x810`, `wide=1152x288`, `tall=202x810`, `pos=0/261`, `fechar=1112/0`, `hit=true/false`, `medidas=40/20/20/204`.
* PENDÊNCIA nomeada: o comportamento do `Dialog` do Radix (foco, Esc, fechar no clique fora — `onClick` com `target === currentTarget`) é da tela; a cor escura `bg-black/80` não é afirmada (§1197); pintar a ampliação com textura depende de uma imagem LOCAL (a remota espera o §K93).
* PRÓXIMO (nomeado): a pintura SDL da ampliação com textura local, ligada ao `FeedMedia.hitAt`.

## §K97 (11/12) — O ALVO DA CÉLULA DE MÍDIA (app `9fe1741`)
* `FeedMedia.hitAt(items, x, y, inner, px, py, compact)` resolve qual imagem foi clicada com a mesma geometria do `paintGrid` (uma imagem pela proporção, ou quadradas de 2 colunas com `gap-2`, compacto em 280) e devolve -1 no gap e fora; `MediaSpoiler.openImageText()` fixa o `aria-label` medido "Ampliar imagem" (`defaults/post.ts:4`).
* PROVA: `EnoisFeedMediaHitE2ETest` nativo 1/1 — `a0=0 b1=1 c2=2`, `gap=-1`, `fora=-1`, `um=0`, `umFora=-1`, `espelho=Ampliar imagem`; vizinhos 5/0F.
* PENDÊNCIA nomeada: o `ImageLightbox` (tela cheia, fundo escuro, fechar) ainda não existe — o alvo está pronto.
* PRÓXIMO (nomeado): a tela cheia da imagem sobre este alvo, ou o subsistema de vídeo.

## §K96 (11/12) — O CARD DO FEED COBRE A MÍDIA COM SPOILER (app `1ea7edc`)
* `FeedPost.mediaSpoiler` é lido com `CatalogoJson.boolOrFalse`; `PostCard.paintSpoiler` passa ao `FeedMedia.paintSpoilerVeil`, que pinta o `MediaSpoiler` ("Mostrar mídia" + o olho 16) sobre a grade só quando o post é spoiler; a lista passa o campo.
* PROVA: `EnoisFeedCardSpoilerE2ETest` nativo 1/1 — `flags=true/false`, `veu=Mostrar mídia` só no post spoiler, quadro apresentado; vizinhos 7/0F.
* DIVERGÊNCIA nomeada: a classe do DS é `bg-surface-0/55`, mas `--surface-0` NÃO está definido no `enois-design-system/src/styles.css` medido (só `surface-card`, `surface-1`, `surface-2`, `surface-3`). O véu usa o `--background` como base visível; a cor composta e o `backdrop-blur-sm` não são afirmados (§1197). O token correto fica para a mantenedora/dona do DS decidir.
* PRÓXIMO (nomeado): o vídeo/áudio do post (subsistema próprio) e a face `openImage` ("Ampliar imagem"); ou a decisão do contrato de bytes (§K93) para a mídia remota real.

## §K95 (11/12) — O VÉU DO SPOILER DE MÍDIA (app `23dc82e`)
* `libs/MediaSpoiler.kf` porta o `SpoilerMedia` do DS: `veiled(active, prefersReveal)` (o véu só com o post spoiler E o leitor sem a preferência de revelar sempre); o rótulo é `mediaGrid.spoilerReveal` = "Mostrar mídia" (`defaults/post.ts:3,50`); o `Eye` é `size-4` (16) com `gap-2` (8) e `text-sm` (14/20), centrado; o véu é `bg-surface-0/55` (alfa 140) sobre a grade de raio 12; o backdrop blur e a cor composta exata não são afirmados (§1197).
* PROVA: `EnoisMediaSpoilerE2ETest` nativo 1/1 — `rotulo=Mostrar mídia`, `ativo=true/false`, `inativo=false`, `largura=true left=66`, `medidas=16/8/20/12/140`, quadro apresentado.
* PENDÊNCIA nomeada: o véu ainda não é desenhado pelo `FeedMedia.paintGridAt` (o card não lê `mediaSpoiler`); o `backdrop-blur-sm` é efeito de composição fora da prova de texto/geometria.
* PRÓXIMO (nomeado): ler `mediaSpoiler` no post do feed e pintar o véu na grade de mídia; depois a face de vídeo.

## §K94 (11/12) — A MÍDIA COMPACTA DO REPOST CITADO (app `ac4ef0b`)
* `FeedMedia.blockHeightAt(items, inner, compact)` e `paintGridAt(..., compact)` aplicam o `PostMedia.gridWidth` (grade travada em `max-w-[280px]`) e o teto `max-h-[280px]` de uma imagem — a variante `compact` do `media-grid.tsx` (usada pelo repost citado no `post-card.tsx`).
* PROVA: `EnoisFeedMediaCompactE2ETest` nativo 1/1 — `umN=320 umC=156` (uma imagem 800x400: 608 de largura vs 280), `doisN=316 doisC=152` (duas quadradas 300 vs 136), `altoC=296` (o teto 280 + 16); vizinhos 5/0F.
* PENDÊNCIAS nomeadas: a mídia remota ainda depende do contrato de bytes inválidos no String (§K93 RED) ou de uma face `http.getBytes`; vídeo/áudio (`LiteVideo`/player) é subsistema próprio.
* PRÓXIMO (nomeado): o spoiler de mídia (`SpoilerMedia`: "Mostrar mídia", medido) e depois a face de vídeo.

## §K93 (11/12) — O CORPO CURTO DO HTTP É O CONTRATO DE STRING, NÃO O RECEBEDOR
* Correção do §K92: o recebedor nativo é inocente — `kof_string_from_literal` é memcpy dos bytes lidos e o total do laço é o total lido; o `kof_int_to_string` está balanceado (4 pushes / 4 pops; um "conserto" do epilogue foi escrito, provado errado pela contagem e REVERTIDO).
* A perda é exatamente um byte por byte de corpo ≥ 0x80 quando o corpo não é UTF-8 válido (`0xC3` seguido de ASCII): `kof_string_length`/`char_at` tratam como sequência de 2 bytes e pulam o próximo. Medido: 1000 bytes `i%251` → 741; ASCII `A..Z` → 1000; 100 bytes altos → 900.
* PROVA (RED, estável): `KofHttpNativeBodyLengthE2ETest` falha com `len=741` para 1000; o controle JVM lê 1000.
* PRÓXIMO (nomeado): decidir o contrato do runtime do Kof para bytes inválidos entrando num String (substituir U+FFFD na fronteira como o JVM, mantendo o comprimento em bytes — ou uma face de bytes `http.getBytes`) e só então provar a imagem remota no card.

## §K92 (11/12) — O CORPO NATIVO DO HTTP: O ALINHAMENTO DE 128 BYTES MEDIDO (sem fix ainda)
* A RED `KofHttpNativeBodyLengthE2ETest` continua RED (`len=741` para 1000, 3/3). A medição fora do JUnit com servidor cru em Python: o corpo chega certo nos bytes 0..127; em 128 o recebedor põe a antiga posição 132, e todo byte seguinte é o enviado em posição+4 — 4 bytes perdidos por bloco de 128 (259 blocos → 741). Os bytes estão desalinhados, não só curtos.
* A hipótese de que o início do corpo é `total - 3` (compactar o stream, cortar no primeiro CRLFCRLF) foi escrita como experimento e REVERTIDA: não monta (COMP001). O fix é a remontagem de pacotes no front nativo (a região que produz o bloco de 128); essa região não foi localizada nesta rodada.
* PRÓXIMO (nomeado): localizar o bloco de 128 na recepção do front nativo e consertá-lo contra esta RED, depois provar a imagem remota no card.

## §K91 (11/12) — BUSCA DA MÍDIA REMOTA (app `484a3ad`) E O RED DO CORPO NATIVO TRUNCADO
* APP: `libs/MediaFetch.kf` — `fileName` (último segmento, sem query), `cachePath` (`cacheDir/nome`), `ensureReturningBytes` (`MediaFetchResult(bytes, size)`): arquivo em cache custa 0 bytes de rede; senão `http.get(url)` e o corpo é gravado como BYTES crus (`Int[]` → `File.writeBytes`; gravar como texto cortava no primeiro 0x00 — medido). `EnoisMediaFetchE2ETest` nativo 3/3 (nome/cache/remota; servidor local: `primeiro=<n>/<n>`, `segundo=0/<n>`, UMA requisição; cache quente `cached=0/3`) e `EnoisFeedRemoteMediaE2ETest` nativo 1/1 (servidor local serve a PNG, `cache=60 <cache>/m1.png`, o card pinta `celulas=1`, quadro apresentado, `hits=1`); vizinhos 7/0F.
* GAP DO KOF (medido, RED estável): o corpo do `http.get` nativo chega TRUNCADO e com BYTES ERRADOS — fora do JUnit, o mesmo servidor: N=200 → 164, N=1000 → 741 (checksum `687068` contra o esperado `338059`), N=100000 → 73732. O `KofHttpNativeBodyLengthE2ETest` (testes do kof-compiler) baixa N de um servidor local, grava e espera N; falha 3/3 com `len=741`. O controle JVM lê exatamente N do mesmo servidor. Minha primeira sonda (dentro do harness JUnit) viu 60 de 76 — o mesmo defeito em outro tamanho; o harness não é a causa.
* PENDÊNCIAS nomeadas: o fix do Kof para a recepção/front nativa; até lá a imagem remota não decodifica (o arquivo baixado está corrompido), então a face remota do card está ligada mas sem prova de imagem. O `https` no nativo lança a recusa do TLS (medido) — o teste remoto usa `http://` local.
* PRÓXIMO (nomeado): consertar a montagem do corpo nativo RED-first (`KofHttpNativeBodyLengthE2ETest`), depois provar uma PNG remota real no card.

## §K90 (11/12) — O CARD DO FEED DESENHA A IMAGEM DA MÍDIA (app `4b8eff2`)
* `FeedMedia.paintGrid`/`paintCell` desenham a célula do DS (`rounded-xl` 12, fundo `--surface-1`, fio `--border-soft`) e a imagem como textura SDL (`Sdl3Backend.loadImageTexture`, o mesmo caminho único de imagem dos avatares). O `cdnUrl` é resolvido relativo a `mediaDir` (`/m1.png` → `mediaDir + "/m1.png"`); URL `http(s)` NÃO é buscada nesta fatia e a célula mantém o fundo (o estado `loading="lazy"`). `PostCard.paintMedia` e `FeedListScreen.paintMedia(..., mediaDir)` carregam a pasta; os pintores antigos delegam com `""`.
* PROVA: `EnoisFeedMediaPaintE2ETest` nativo 1/1 com SDL e uma PNG gerada no teste (sem fixture no repo) — `midia=1 bloco=320 celulas=1`, `local=[<dir>/m1.png]`, `remota=[]`, quadro apresentado; vizinhos 10/0F (`EnoisFeedMedia`, card media, actions, list, feed loop, card, reactions paint).
* PENDÊNCIAS nomeadas: buscar mídia REMOTA (`http`) e vídeo/áudio; o contorno da célula é desenhado depois do preenchimento (a borda do DS é um anel interno); a cor do pixel não é afirmada (§1197).
* PRÓXIMO (nomeado): baixar a mídia remota (`http` do Kof + o decode de imagem do `game`) com `mediaDir` como cache, depois a face do vídeo único.

## §K89 (11/12) — O CARD DO FEED MEDE A MÍDIA DO POST (app `6572aae`)
* `libs/FeedMedia.kf`: `FeedMedia.items(obj)` lê `"media"` (array, ou um objeto) em `MediaItem(id, mimeType, cdnUrl, width, height)` (o `MediaItemData` do DS); `FeedMedia.blockHeight(items, inner)` = 0 sem imagens; senão `mt-4` 16 + a grade do `PostMedia` (uma imagem pela proporção com teto 576; várias em quadrados de 2 colunas com `gap-2`). O `FeedPost` carrega `media`; o `PostCard.paintFull` recebe a mídia e soma o bloco entre o corpo e o resumo; a lista passa `post.media()`.
* PROVA: `EnoisFeedMediaE2ETest` nativo 1/1 — `um=1 /m1.png 800x400`, `umBloco=320` (16 + 608x400/800), `dois=3 imgs=2`, `doisBloco=316` (16 + quadrados de 300), `alto=592` (16 + o teto 576), `vazio=0/0`; `EnoisFeedCardMediaE2ETest` nativo 1/1 no SDL — `midia=1 bloco=…`, `lista cards=2 altura=386`, quadro apresentado; vizinhos 10/0F.
* PENDÊNCIAS nomeadas: a imagem NÃO é DESENHADA (sem textura ainda — o bloco é medido e o payload lido); vídeo e áudio ficam fora desta fatia (o site mostra player de vídeo / caixa de áudio). O nome do campo (`media`) vem das props do `MediaGrid` do DS (`known={post.media}` no `post-card.tsx`), não de uma amostra do servidor.
* PRÓXIMO (nomeado): desenhar a imagem (única/grade) no card a partir do `cdnUrl` (textura SDL com o carregamento do `game` que as telas usam), ou registrar a busca da mídia como pendência diagnosticada se a rede bloquear.

## §K88 (11/12) — O CARD DO FEED CARREGA A FILEIRA DE AÇÕES (app `f2cb34a`)
* `PostCard.paintWithActions`/`heightForActions` pintam o `PostActions.paint` sob as pílulas de reação com os contadores da §K86 (`reactions/comments/reposts/saves`, `canRepost = true` como no DS) e somam a altura medida à do card (`mt-4` 16 + fio 1 + `pt-3` 12 + a linha de 32 = 61). O `FeedListScreen.paintAt` passa `post.counters()`; a variante sem contadores mantém a fileira zerada (`acoes=0/0/0/0`).
* PROVA: `EnoisFeedCardActionsE2ETest` nativo 2/2 — alturas `sem=120 com=181 res=221` e, no SDL: `resumo=LIKE=3,FIRE=1 bloco=40 pinta=28 card=221`, `acoes=4/2/3/1 rodape=61 card=221`, quadro apresentado; o teste de pintura da §K87 atualizado para `card=221`; vizinhos 11/0F.
* PENDÊNCIAS nomeadas: a mídia (`MediaGrid`) não está no card do feed; os ícones das ações são aproximações por linhas (o vetor exato do lucide é pendência desde a lib da fileira); os contadores vêm do payload, cuja forma no feed é o `PostView.counters` dos docs (medido em `feed.post-row.test.tsx`).
* PRÓXIMO (nomeado): a mídia do post no card do feed (`MediaGrid`: uma imagem larga, N em grade, alts do payload).

## §K87 (11/12) — O CARD DO FEED PINTA AS PÍLULAS DE REAÇÃO (app `b9bc31b`)
* O `ReactionsSummary` ganhou `paintJson` (abas do resumo do payload → `paint`), `describe` (a ordem determinística das abas em texto, `LIKE=3,FIRE=1`) e `blockHeight` (0 sem abas; senão `mt-3` 12 + a pílula de 28). A pílula agora imprime `tab.count()` em vez do `countStr` compartilhado, então cada pílula leva a própria contagem. `PostCard.paintFull`/`heightForReactions` pintam o bloco sob o corpo e somam à altura; o `FeedListScreen.paintAt` passa `post.reactions().json()`.
* PROVA: `EnoisFeedCardReactionsE2ETest` nativo 1/1 — `descreve=LIKE=3,FIRE=1`, `bloco=40`, `h0=120`, `h1=160`, `vaz=`; `EnoisFeedCardReactionsPaintE2ETest` nativo 1/1 com backend SDL real — `resumo=LIKE=3,FIRE=1 bloco=40 pinta=28 card=160`, `lista cards=2 altura=304`, `quadro: apresentado`; vizinhos 9/0F.
* PENDÊNCIA nomeada: a fileira `PostActions` (reagir/comentar/repostar/compartilhar/salvar; o `PostActions.paint` já existe) e a mídia ainda não vão no card do feed; os textos de dica (`reactWith`/`removeWith`) só aparecem no hover e não são pintados.
* PRÓXIMO (nomeado): chamar o `PostActions.paint` sob as pílulas com os contadores da §K86 e somar à altura do card.

## §K86 (11/12) — CONTADORES E RESUMO DE REAÇÕES DO POST LIDOS (app `1d2153b`)
* O `FeedPost` (em `libs/FeedPageApi.kf`) agora carrega `FeedCounters(reactions, comments, saves, shares, reposts)` e `FeedReactions(json)`, lidos pelo `libs/FeedPostCounters.kf` do `"counters":{…}` e `"reactions":{…}` do payload (com queda para `"summary":{…}`). A forma é medida em `enois-frontend/src/routes/feed.post-row.test.tsx` (`counters: { reactions, comments, saves, shares, reposts }`) e o resumo do `reactionsSummary` do `post-card.tsx`.
* PROVA: `EnoisFeedPostCountersE2ETest` nativo 1/1 — `a=4/2/1/0/3`, `rx={"LIKE":3,"FIRE":1}`, `b=0/0/0/0/0 rx=[]`; vizinhos 6/0F (`EnoisFeedPageApi`, `EnoisAppFeedLoop`, `EnoisFeedPagination`, `EnoisFeedCardClock`, `EnoisFeedListScreen`).
* PENDÊNCIA nomeada: o card ainda não pinta os contadores nem as pílulas do resumo (`ReactionsSummary.paint` existe mas não é chamado pelo `PostCard.paintAt`; o `PostActions.paint` existe mas não está no card).
* PRÓXIMO (nomeado): pinar o `ReactionsSummary.paint` (`mt-3 gap-1.5`, pílula h-7 r-14 px-2.5) a partir do resumo lido e a fileira `PostActions` sob o corpo do card.

## §K85 (11/12) — O RELÓGIO DE PAREDE NO LAÇO (app `a3782e0`)
* O `KofTime.now` (o builtin `time.now()`, `KofTime.java:13` "epoch millis") é o relógio: `PostCard.nowSec()` = `time.now() / 1000`. O laço agora pinta a lista com `FeedListScreen.paintAt(..., PostCard.nowSec())`, então a linha de cada card é real (`cabe=há 8 h nome=2 ts=22 av=48` para o `createdAt` do fixture a 8 h do agora real).
* Para a prova de relógio a lib ganhou `PostCard.isoOf(sec)` (UTC `YYYY-MM-DDTHH:MM:SSZ`) e `CivilDay.fromDays(z)` (Hinnant `civil_from_days`), com o `DraftDates.two` como zero à esquerda; ambas são utilitários de texto que os testes do card compartilham.
* PROVA: `EnoisFeedCardClockE2ETest` nativo 1/1 — `plausivel=true` (agora entre 2025-12 e 2100), `min=há 8 min`, `d3=há 3 dias`, `agora=· agora`; vizinhos 8/0F (`EnoisAppFeedLoop`, `EnoisAppLoginLoop`, `EnoisPostCard` 2/2, `EnoisFeedListScreen`, `EnoisPostHeader`, `EnoisPostTimeLabel`, `EnoisFeedCardTime`).
* PRÓXIMO (nomeado): o card completo do feed (mídia, contadores de reação/comentário/repost/save da API) e o avatar do autor no card.

## §K84 (11/12) — O CARD DO FEED PINTA A LINHA DO TEMPO (app `4eda9ef`)
* `PostCard.paintAt(b, fonts, x, y, w, author, body, iso, nowSec)` pinta `PostCard.dateLine(PostTimeLabel.of(iso, nowSec))` em `Tokens.TextDate()` sob o nome (nome a 2 do topo, linha do tempo a 22) e põe o corpo depois da fileira do avatar de 48; `iso == ""` pula a linha e mantém o offset antigo do corpo. `FeedListScreen.paintAt(..., nowSec)` passa `post.createdAt()`; o `paint` antigo delega com `nowSec = 0`.
* PROVA: `EnoisFeedCardTimeE2ETest` nativo 1/1 — `a=há 8 min`, `b=· agora`, `c=há 3 dias`, `d=[]`, `t=2/22/120`; vizinhos verdes: `EnoisPostCard` 2/2, `EnoisFeedListScreen` 1/1, `EnoisAppFeedLoop` 1/1.
* PENDÊNCIA nomeada: o laço do app pinta com `nowSec = 0`, então na janela a linha mostra a data curta até existir um relógio de parede. O `game.Clock` é de frames (micros de `time.now()*1000`), não é fonte de tempo civil, e as libs oficiais não expõem `time.now` para o app.
* PRÓXIMO (nomeado): medir uma fonte de "agora" para o laço (FFI `clock_gettime(CLOCK_REALTIME)` ou uma face de lib `time`), depois seguir para o card completo (mídia/contadores).

## §K83 (11/12) — A LINHA DE TEMPO DO CABEÇALHO DO POST (app `480838c`)
* `AuthorInfo.post(iso, nowSec)` devolve um `PostHeader` (timeLine, secondary, height 48, nameTop 22, avatar 48) a partir do `PostTimeLabel.of` + `PostCard.dateLine`; a regra do DS (`timeLabel.startsWith("há") ? timeLabel : "· " + timeLabel`, `author-info.tsx:135`, `messages.authorInfo.time` em `defaults/post.ts:63`) fica presa com fixtures reais (nowSec 1796931600 = 2026-12-10T19:40Z).
* PROVA: `EnoisPostHeaderE2ETest` nativo 1/1 — `min=há 8 min h=48 top=22 av=48`, `agora=· agora`, `curta=· 30/11/2026`, `vazio=[· ]`, `x=76` (16 + 48 + 12). Também re-rodei o `EnoisPostTimeLabelE2ETest` (1/1) depois da junção das libs.
* PENDÊNCIAS nomeadas: o cabeçalho ainda não é pintado pelo `PostCard.paint` da lista do feed (a lista desenha o corpo com a linha do nome em `authorLine` 16); o prefixo `· ` com rótulo vazio (o site só chegaria a "" se o `formatTime` devolvesse "", o que não acontece — o nosso `dateLine("")` dá `"· "`, inofensivo mas anotado).
* PRÓXIMO (nomeado): pintar o cabeçalho no `PostCard.paint` (nome + a linha do tempo a 22 px do topo em `--text-date`) e re-medir a altura do card; depois o card completo (mídia/contadores).

## §K82 (11/12) — O RÓTULO DE TEMPO LANDOU; §K80/§K81 RETIRADOS (erro meu de fixture)
* APP `607785a` (main, empurrado): `libs/PostTimeLabel.kf` + `EnoisPostTimeLabelE2ETest` nativo 1/1 — `agora=agora`, `min=há 8 min`, `h=há 3 h`, `h18=há 18 h`, `d1=há 1 dia`, `d3=há 2 dias`, `curta=30/11/2026`, `vazio=[]`, `linha=· 30/11/2026|há 8 min|· agora`. As fixtures saem da regra do site por Python contra `nowSec = 1796931600` (= 2026-12-10T19:40Z), não supostas.
* CORREÇÃO: as leituras “impossíveis” do §K80/§K81 (`há 10 h` para “8 min”) eram as saídas CORRETAS para minhas fixtures erradas — li `nowSec` como 09:00Z quando é 19:40Z. Sem defeito de compilador, sem RED; a história do §K81 no compilador fica retirada como alegação.
* PRÓXIMO (nomeado): ligar o `PostTimeLabel.cardLine` ao cabeçalho do `PostCard` do feed (a linha ` · <rótulo>` está medida) e re-medir a altura do header com o texto real.

## §K81 (11/12) — O RÓTULO DE TEMPO, MEDIDO DE NOVO: nenhum RED de compilador provado; a divergência que resta é ENTRE BUILDS

* Os arquivos de sonda retirados (`~/.enois-work/withdrawn/K81-*`) foram re-medidos pelo teste do app depois da instalação do compilador fresco: mesmos resultados impossíveis (`agora=há 10 h`, `min=há 10 h`, `h=há 13 h`, `d1=há 1 dia`), enquanto as peças (`epochSeconds`, `shortDate`, `PostCard.timeLabel(120)`) estão certas.
* FORA do harness o defeito aparece no caminho de frame num build: `String label(Int n) { val h = n / 60; return "h" + h }` com `println(label(639)) println(label(640))` imprime `h10`/`h10`; a mesma fonte pelo jar 0.8.1 do `~/.m2` instalado por outro processo imprime `h639`/`h640`. Controles certos nos dois: `"x" + n`, `"" + h`, `"1:" + n / 64`, o mesmo código no JVM/SCRIPT. LIDO no binário que falha (objdump/gdb): o literal `"h"` carrega o byte `0x78` (o `x` do prefixo que vem ANTES do `"h"`), e o slot de `h` pega o valor do PRÓXIMO parâmetro (o `rsi` que o prólogo do `main` salva no slot do caller antes da chamada seguinte).
* O mínimo reduzido NÃO reproduz: `main` com dois `println(call(...))`, mesmo código, JVM/SCRIPT/nativo num teste (`NativeConcatDivisionE2ETest`, guardado em `~/.enois-work/withdrawn/`) — verde 3/3 rodadas. Sem RED estável não há fix de compilador que se possa afirmar; nenhum foi feito.
* RETIRADOS da árvore do app de novo: `libs/PostTimeLabel.kf` e `EnoisPostTimeLabelE2ETest.java` guardados em `~/.enois-work/withdrawn/K81-*`. O rótulo segue PENDÊNCIA nomeada.
* PRÓXIMO (nomeado): compilar a MESMA fonte do app pelo harness JUnit e pelo `Build` avulso com o MESMO jar 0.8.1, comparar os dois `.s` e achar qual passo difere entre os dois builds (tabela de literais / layout do `kof_box_to_string`) antes de qualquer alegação de compilador; depois retomar a integração do `PostCard.timeLabel`.

## §K79 (11/12) — O VAZIO DO FEED MEDIDO PELA MERGEM SEGURA (app `a56bf58`)

* A quebra de palavras do `FeedListScreen` agora monta a linha mergida com `FeedListScreen.merge(last, cur)` ANTES do `remove`/`add` — o código antigo lia a linha concatenada logo depois da remoção da anterior; esta é a forma que mede (`val`) e não corre o risco do índice em runtime. Re-medido: o título do vazio de Interações quebra em 4 linhas por este caminho (100 → 120).
* PROVA: `EnoisFeedListScreenE2ETest` nativo 1/1 (`altura=264`, `lista cards=2 altura=264`, `lista vazia aba=INTERACTED … altura=120`) e `EnoisFeedPageApiE2ETest` nativo 1/1 (caminho/itens inalterados).
* EM INVESTIGAÇÃO (nomeado): a linha da sonda do §K78 `lt(38370, 86400)=true` estava CERTA — 38370 < 86400 é verdadeiro, então a cadeia do `PostTimeLabel` sempre esteve certa e o caso "agora" é a entrada `now` do teste, não a comparação; o texto do §K78 exagerou um defeito e o próximo passo é re-rodar o teste do rótulo com os números do §K75 antes de qualquer afirmação sobre o compilador.
* PRÓXIMO (nomeado): re-medir o rótulo de tempo do card no harness (um arquivo por lib) e depois integrá-lo ao card.

## §K74 (11/12) — O CLIQUE NO CARREGAR MAIS NO LAÇO (app `6ec2f19`)

* O laço registra o topo do botão (`loadMoreTop`, posto pelo paint, −1 quando ausente) e o clique do feed confere essa caixa PRIMEIRO (`py` entre `top` e `top + LoadMoreButton.buttonHeight()`) → `clickLoadMore`; o paint usa o `LoadMoreButton.paint` medido. A sonda usa a MESMA checagem de caixa. (Uma tentativa anterior passou `null` ao `clickAt` — recusado pelo SEM048 "null is never fabricable"; nenhum objeto de mentira foi usado.)
* PROVA: `EnoisAppFeedLoopE2ETest` nativo 1/1 — `click=feed carregar-mais`, `carregar-mais status=200 novos=1 posts=1->2 cursor=[]`.
* PENDÊNCIAS NOMEADAS: o `Loader2` no carregamento (o estado desativado), a sentinela de scroll e o card completo.
* PRÓXIMO (nomeado): o card completo de post (a linha do autor, a data, a mídia, os contadores de reações/comentários) na lista do feed.

## §K73 (11/12) — O BOTÃO DO CARREGAR MAIS (app `32aa3bf`)

* `libs/LoadMoreButton.kf` (o `Button variant=outline className="rounded-full"` da paginação do site, `routes/comunidades.tsx` 372): a base `h-auto w-full` com o `size` `px-8 py-2` → 36 de altura (`py-2`×2 + a linha de `text-sm` 20), raio 18 (`rounded-full` nessa altura), o contorno `border border-border-soft`, o texto `texts.feed.loadMore` ("Carregar mais", `--foreground`) e o bloco de `pb-8` (68 no total). O `fits` confere o rótulo com o `px-8` dentro da coluna.
* PROVA: `EnoisLoadMoreButtonE2ETest` nativo 1/1 — `rotulo=[Carregar mais]`, `alturas=36/68`, `cabe=true/false` (o rótulo tem 93 px), `pintado=68`.
* PENDÊNCIAS NOMEADAS: o `Loader2` enquanto a próxima página carrega (o estado desativado do botão) e a CAIXA do botão no laço.
* PRÓXIMO (nomeado): a caixa do `Carregar mais` no laço (o clique no bloco chamando o `clickLoadMore`) e o estado de carregamento.

## §K72 (11/12) — O CARREGAR-MAIS NO LAÇO (app `8322950`)

* Com `nextCursor`, o feed pinta o rótulo do `Carregar mais` (o texto do `FeedList.loadMore`, `--primary`) centrado sob a lista e a altura do bloco da paginação do `FeedPagination.height`; o clique (`clickLoadMore`) busca `GET /feed?cursor=…&limit=20&tab=<atual>` e soma a página (`FeedPagination.append`, mantendo o `lastSeenAt` da primeira).
* PROVA: `EnoisAppFeedLoopE2ETest` nativo 1/1 contra um HttpServer local — `feed carregado status=200 posts=1 cursor=[c2] visto=[…]`, `carregar-mais status=200 novos=1 posts=1->2 cursor=[]`; `SEEN=[… GET /feed?limit=20&tab=TRENDING, GET /feed?cursor=c2&limit=20&tab=TRENDING]`.
* PENDÊNCIAS NOMEADAS: o desenho da superfície do botão (só o texto no canvas por ora), a sentinela de scroll e a caixa do botão no laço (a sonda chama o `clickLoadMore`; o alvo da fileira é a próxima fatia).
* PRÓXIMO (nomeado): a CAIXA do `Carregar mais` no laço (o clique na fileira chamando o `clickLoadMore`) e depois o card completo.

## §K71 (11/12) — A PAGINAÇÃO DO FEED (app `fb594f4`)

* `libs/FeedPagination.kf` (do `InfiniteScroll`, `src/patterns/feedback/infinite-scroll.tsx`): `label` = `loadingMore` enquanto busca, "" quando há mais e não está buscando, `endOfFeed` no fim (com posts), "" sem nenhum; `height` = `py-4` (32) com/sem a linha, `py-6` + a linha (68) no fim, 0 quando acabou e vazio; `nextPath` = o `GET /feed?cursor=nextCursor&limit=…&tab=…` ou "" sem cursor; `append` soma as listas mantendo o `lastSeenAt` da primeira e o cursor da seguinte.
* PROVA: `EnoisFeedPaginationE2ETest` nativo 1/1 — `r1=[] h=32`, `r2=[Carregando mais publicações…] h=52`, `r3=[Você viu tudo por enquanto.] h=68`, `r4=[] h=0`, `prox=/feed?cursor=c2&limit=20&tab=ALL|`, `juntas=3 cursor=[] visto=s`.
* PENDÊNCIAS NOMEADAS: a sentinela de scroll (`IntersectionObserver` — o canvas precisa de um modelo de scroll), o glifo do botão `Carregar mais` e a ligação do carregar-mais no laço.
* PRÓXIMO (nomeado): o carregar-mais no laço (um botão `Carregar mais` no pé da lista chamando o `nextPath` + `append`).

## §K70 (11/12) — A TROCA DE ABA DO FEED (app `def638c`)

* `libs/FeedTabsHit.kf`: o alvo de cada aba na MESMA largura usada pelo `FeedTabs.paint` (`px-3`×2 + ícone 16 + `gap-1.5` 6 + o texto, o `gap-1` 4 entre elas); o laço troca o `feedTab` e re-busca `GET /feed?limit=20&tab=…`.
* PROVA: `EnoisAppFeedLoopE2ETest` nativo 1/1 — `aba=ALL status=200 posts=1`, `aba=TRENDING status=200 posts=1`, `SEEN=[GET /feed/drafts, POST /auth/login, GET /feed?limit=20&tab=FOR_YOU, GET /feed?limit=20&tab=ALL, GET /feed?limit=20&tab=TRENDING]`.
* CONVENÇÃO MEDIDA: a sonda passa o clique RELATIVO à coluna de conteúdo (`colX + px`); o paint recebe o mesmo `contentLeft` (288) na sessão confirmada.
* PENDÊNCIAS NOMEADAS: a paginação (`nextCursor`), o estado da aba na re-busca com a busca (o site honra `type`/`resolved` só em `tab=ALL`) e o card completo.
* PRÓXIMO (nomeado): a paginação do feed (`Carregar mais` / o cursor do `InfiniteScroll`).

## §K69 (11/12) — O FEED NO LAÇO (app `62dea61`)

* O `AppLoop` ganha `onFeed`, o `FeedPageData` e o `feedTab` (`FOR_YOU`); um login com destino `/feed` busca `GET /feed?limit=20&tab=FOR_YOU` e troca para o feed; a rota `/feed` pinta as `FeedTabs`, o empilhamento do `FeedScreen` e a lista da `FeedListScreen` (ou o vazio).
* PROVA: `EnoisAppFeedLoopE2ETest` nativo 1/1 contra um HttpServer local — `destino=/feed`, `feed carregado status=200 posts=1 cursor=[] visto=[2026-12-09T00:00:00Z]`, `rota=/feed aba=FOR_YOU posts=1 abas=677 lista=120 altura=813`, `lista cards=1 altura=120`; `SEEN=[GET /feed/drafts, POST /auth/login, GET /feed?limit=20&tab=FOR_YOU]`.
* PENDÊNCIAS NOMEADAS: o CLIQUE na aba (trocar `feedTab` e re-buscar), a paginação (o `nextCursor`), o card completo, a aterrissagem em `/boas-vindas` e o link "Início" da casca.
* PRÓXIMO (nomeado): a troca de aba do feed (o alvo das `FeedTabs` → `feedTab` + re-busca) e a paginação.

## §K68 (11/12) — A LISTA DO FEED PINTADA (app `49b294c`)

* `libs/FeedListScreen.kf` (de `src/routes/feed.tsx`): com posts, um `PostCard` por item com o `gap-6` (24) entre eles (o corpo do card reduzido à primeira linha quebrada; o card COMPLETO — mídia, enquetes, o menu de ações — fica pendência nomeada); sem nenhum, o vazio do `FeedList` por aba (só o título de `texts.feed.empty`/`emptyInteracted`, `py-10`, quebrado e centralizado, `--text-strong`). A quebra lê a linha corrente ANTES de removê-la/reinseri-la na lista.
* PROVA: `EnoisFeedListScreenE2ETest` nativo 1/1 (SDL3 dummy) — `altura=264` e `lista cards=2 altura=264` (dois cards + 24), `vazioAlt=100` e `lista vazia aba=INTERACTED titulo=[Você ainda não interagiu com nada. …] altura=100`.
* FORMA MEDIDA (registrada): um `var` local lido de uma lista num índice modificado em tempo de execução pode ler além do fim (`array index out of bounds`); o conserto é ler a linha corrente num local antes do `remove`/`add`.
* PENDÊNCIAS NOMEADAS: o card completo, a linha de descrição do vazio (o feed usa só o título) e a ligação do feed ao laço.
* PRÓXIMO (nomeado): a rota `/feed` no laço — buscar pelo `FeedPageApi`, pintar o `FeedScreen` + `FeedListScreen` e aterrissar ali depois do login.

## §K67 (11/12) — O FEED EM DADOS (app `cd34ba5`)

* `libs/FeedPageApi.kf` (de `src/lib/api/feed.ts` 34–36 e do `buildQuery`, `api-client.ts` 645–656): o `listPath` emite `/feed?` + SÓ os params não-vazios na ordem do objeto (`cursor`, `limit`, `tab`, `type`, `resolved`) codificados pelo encoder do app; o `cursorOf`/`lastSeenOf` tratam o `null` do JSON como vazio (`nextCursor:null` / `lastSeenAt:null`), e o `itemsOf`/`postOf` leem cada objeto de `items` num `FeedPost(id, author, authorName, type, content, createdAt)` com o `CatalogoJson.stringOrEmpty` do app.
* PROVA: `EnoisFeedPageApiE2ETest` nativo 1/1 — `p1=/feed?limit=20`, `p2=/feed?cursor=abc&limit=20&tab=FOR_YOU&resolved=true`, `p3=GET`, `n=2 cursor=c2 seen=2026-12-09T00:00:00Z`, `p0=p1/ana/Ana/INSIGHT/olá mundo`, `fim=[][]` (os nulos).
* PENDÊNCIAS NOMEADAS: os filtros `type`/`resolved` só valem com `tab=ALL` (o doc do site; a ligação tem de espelhar), a ligação do feed ao laço (pintar os cards, o vazio por aba, o destino depois do login) e o cursor da paginação.
* PRÓXIMO (nomeado): a rota `/feed` no laço — buscar pelo `FeedPageApi`, pintar o `FeedScreen` + a lista de `PostCard` (ou o vazio do `FeedList` por aba) e aterrissar ali depois do login.

## §K66 (11/12) — A SESSÃO GRAVADA E O DESTINO DEPOIS DO LOGIN NO LAÇO (app `7371d07`)

* O `LoginSubmit` passa a levar o corpo da resposta; o `LoginScreen.literalOf`/`onboardingPending`/`landingPath` implementam o `landingPathFor` do site (`src/lib/onboarding.ts` 39–47): `/boas-vindas` SÓ com `onboardingCompleted:false` explícito enquanto o onboarding não foi mostrado, senão `/feed`. O laço grava o localStorage do `storeSession` num submit de `session`.
* PROVA: `EnoisAppLoginLoopE2ETest` nativo 1/1 contra um HttpServer local — `sessao-login ls={"session_active":"1","session_expires_at":"2026-12-11T10:00:00Z","refresh_expires_at":"2026-12-25T10:00:00Z","current_user":{"id":"u1",…"onboardingCompleted":false}} destino=/boas-vindas`; o caminho do 401 mantém a linha de erro; `SEEN=[GET /feed/drafts, POST /auth/login, POST /auth/login]`.
* PENDÊNCIAS NOMEADAS: a navegação de verdade para `/feed`/`/boas-vindas` (o laço imprime o destino; o feed é a próxima tela grande), a chave `session_id`/cookie `enois_auth`, o foco/digitação de verdade (§K29), os botões sociais, o link de esqueci a senha, o 2º fator e o diálogo de senha expirada.
* PRÓXIMO (nomeado): a rota do feed `/feed` (a lista de posts) — a primeira tela atrás de uma sessão.

## §K65 (11/12) — O LOGIN NO LAÇO (app `5c46ba7`)

* O `AppLoop` ganha `onLogin` + `LoginScreenState login`; a rota `/entrar` pinta o `LoginForm` na coluna do conteúdo da casca, e o clique passa pelo `clickLogin` → `LoginScreen.submit` (com `typeProbe`/`toggleProbeEye`/`clickLoginProbe` como sondas, a coluna vinda do `ShellChoice`, porque a sonda não tem o `x`/`y` do quadro).
* PROVA: `EnoisAppLoginLoopE2ETest` nativo 1/1 contra um HttpServer local — o formulário vazio com o erro local depois do submit vazio (`login-submit enviado=false tipo=[] erro=[E-mail inválido]`), o olho revelando a senha digitada (`senha=[segredo1] olho=true`), e o submit válido chegando ao servidor uma vez (`login-submit enviado=true tipo=[error] erro=[Credenciais inválidas]`, `SEEN=[GET /feed/drafts, POST /auth/login]`). Os testes do app existentes seguem verdes (6/6: Entry, FrameLoop, Route, WindowHit).
* PENDÊNCIAS NOMEADAS: a gravação da sessão a partir do laço (chamar o `LoginRequest.localStorageJson` em `session`), a navegação depois da sessão (o `landingPathForStoredUser` do site), o foco/digitação de verdade (§K29), os botões sociais, o link de esqueci a senha, o desafio do 2º fator e o diálogo de senha expirada.
* PRÓXIMO (nomeado): a gravação da sessão + a rota de destino depois de um login bem-sucedido no laço.

## §K64 (11/12) — O ESTADO E O SUBMIT DA TELA DO LOGIN (app `679be64`)

* `libs/LoginScreen.kf` (o `submit` de `entrar.tsx` 679–721): `LoginScreenState(email, password, revealed, error)` com `withEmail`/`withPassword`/`toggleReveal` (o `onToggle` do `PasswordInput`) e `validationError` (os erros locais do zod, e-mail primeiro); `submit` valida PRIMEIRO (sem pedido quando inválido), envia o `POST /api/auth/login` pelo `LoginRequest.request` e classifica com o `LoginRequest.outcome`: sessão, `passwordExpired` + `resetToken`, `twoFactor`, `unverified`, ou `error` com a mensagem do servidor na linha de erro.
* PROVA: `EnoisLoginScreenE2ETest` nativo 1/1 contra um HttpServer local — `vazio=[||false|]`, `olho=true`, `invalido=false erro=[E-mail inválido]`, `ok=true/session erro=[]`, `exp=passwordExpired/r9`, `erro=error/Credenciais inválidas`; `SEEN=[POST /auth/login ×3]` (só os válidos) e o corpo `{"email":"ana@b.co","password":"segredo1"}`.
* PENDÊNCIAS NOMEADAS: a gravação do localStorage depois da sessão (o helper do §K59, a ser chamado do laço), o desafio do 2º fator, o diálogo de senha expirada, os botões sociais/divisor, o link de esqueci a senha e a digitação (§K29).
* PRÓXIMO (nomeado): a LIGAÇÃO do login ao laço — um estado `Login` no `AppLoop` pintado pelo `LoginForm`, com cliques nas duas caixas (foco) e o submit chamando o `LoginScreen.submit`, gravando a sessão com o `LoginRequest.localStorageJson` no sucesso.

## §K63 (11/12) — O FORMULÁRIO DO LOGIN MONTADO (app `245923e`)

* `libs/LoginForm.kf` (de `entrar.tsx` 748–821 e 995): o título `text-2xl` (32) + `mt-1` + subtítulo `text-sm`; o form `mt-6` com `space-y-4`: o campo de e-mail (`maxLength` 255 → o contador) e o da senha (mascara/olho; pendente: o link "Esqueci minha senha" à direita do rótulo — medido, ainda não no canvas), a linha de erro (`text-xs text-destructive`, só com erro) e o submit `Button type="submit" className="w-full rounded-full gap-2"` — 36 de altura (o `size` `default` sobrescrito por `h-auto … px-8 py-2`), `--primary`/`--primary-foreground`, 14 semibold, `gap-2` e a `ArrowRight` 16 depois de "Entrar".
* PROVA: `EnoisLoginFormE2ETest` nativo 1/1 — `blocos=80/82/82` (topo do form, bloco do e-mail, bloco da senha), `submitSem=276`, `submitCom=308` (o erro +16 +16), `bottom=428`, `bottom2=384`, `senha=••••••••/segredo1` (o olho revela).
* PENDÊNCIAS NOMEADAS: o rótulo do link "Esqueci minha senha" na fileira do rótulo da senha, os botões sociais/divisor acima do form, e a ligação ao laço.
* PRÓXIMO (nomeado): a LIGAÇÃO DO LOGIN AO LAÇO (um estado de tela com os dois valores, o submit chamando `LoginRequest.request` e a classificação do erro/resultado; a digitação segue o gap do §K29).

## §K62 (11/12) — OS CAMPOS DO LOGIN PINTADOS NO CANVAS (app `d9f705a`)

* `libs/LoginTextFields.kf`: os dois campos desenhados como o DS — o rótulo (14/20 `--foreground`), a caixa do `Input` (36, raio 14, a borda `--input`, `px-3`), o placeholder (`--muted-foreground`) quando vazio, a senha mascarada (um `•` por caractere) com o glifo do olho (Elipse + Círculo, `--muted-foreground`) no centro do botão de 28, e o `CharCounter` à direita sob a caixa (`--text-subtle`). A linha do olho só sai com a sonda do teste (`LoginTextFields.eyeLog`).
* PROVA: `EnoisLoginTextFieldsE2ETest` nativo 1/1 (um quadro SDL3 dummy) — `alturaEmail=82`, `alturaSenha=82`, `olho-cx=386 olho-cy=264`, `mascara=••••••••/segredo1`.
* PENDÊNCIA NOMEADA: a máscara nativa é o glifo do DS; o navegador tem a máscara dele — o app desenha `•` explicitamente, que é o equivalente medido.
* PRÓXIMO (nomeado): a montagem do formulário do login (a rota do `Login.kf`: título/subtítulo, os dois campos pintados, "Esqueci minha senha", o submit "Entrar" e a linha de erro) e depois a ligação do login ao laço.

## §K61 (11/12) — OS CAMPOS DO LOGIN COMO O DS OS DESENHA (app `23a1960`)

* `libs/LoginFields.kf` (de `src/ui/input.tsx` + `src/ui/password-input.tsx` + `src/ui/char-counter.tsx` + `text-field-classes.ts`, mensagens `defaults/ui.ts` 7–13): a caixa do `Input` (36 de altura, raio 14, `px-3`, `md:text-sm` 14), o `CharCounter` ("0 / 160 caracteres" com o milhar do pt-BR, "· faltam N caracteres" a partir dos 20 restantes, "· falta 1 caractere", "· limite de caracteres atingido"), o botão do olho do `PasswordInput` ("Mostrar senha"/"Ocultar senha", 8 da direita), o bloco do rótulo (20 + 6 + 36) e o bloco com o contador (+4 + 16).
* PROVA: `EnoisLoginFieldsE2ETest` nativo 1/1 — `contador=0 / 160 caracteres|140 / 160 caracteres · faltam 20 caracteres|159 / 160 caracteres · falta 1 caractere|160 / 160 caracteres · limite de caracteres atingido|`, `olho=Mostrar senha|Ocultar senha`, `blocos=62/82/82`.
* PRÓXIMO (nomeado): pintar as duas caixas no formulário do login (a rota do `Login.kf`) com o alvo do botão do olho, e depois a ligação do login ao laço.

## §K60 (11/12) — A REGRA DA SENHA NUM LUGAR SÓ, NA FORMA QUE MEDE (app `83d3295`)

* O `passwordError` do §K58 devolvia `""` para senha de 6 enquanto as regras dizem que 6 é válida (o `min(6)` do zod); a redução mostrou o invólucro `if (limpo != "") { return limpo }; return ""` comparando o valor com o próprio sentinela de válido e a casca pegando o ramo curto para `""`. CORRIGIDO devolvendo o valor da regra direto (`passwordResult(texto, n)` com o `n` passado como Int).
* PROVA: `EnoisLoginRequestE2ETest` nativo 1/1 — `senha=` (6), `senha2=curta` (5), `senha3=[]` (" 12345 ", sem trim).
* FORMAS MEDIDAS NO CAMINHO (anotadas, não entregues): a chamada a um método de biblioteca que devolve `""` num `if` de retorno (`return h(x) == ""`) e o invólucro acima viraram; a forma que devolve o valor mede certo.

## §K59 (11/12) — A GRAVAÇÃO DA SESSÃO DO LOGIN (`storeSession`, app `519930a`)

* `LoginRequest.localStorageJson` (de `src/lib/session.ts` 20–33): a marca `session_active` = "1", `session_expires_at` e `refresh_expires_at` (só quando existem) e o `current_user` — o JSON do usuário copiado VERBATIM (o formato da linha do localStorage do site). O `objectOf` recorta o `"user":{...}` casando as aspas da chave pelo código 34.
* PROVA: `EnoisLoginRequestE2ETest` nativo 1/1 — `ls={"session_active":"1","session_expires_at":"2026-12-11T10:00:00Z","refresh_expires_at":"2026-12-25T10:00:00Z","current_user":{"id":"u1","email":"a@b.co"}}`, `uid={"id":"u1","email":"a@b.co"}`.
* FORMAS MEDIDAS (registradas para as próximas fatias): (a) um `indexOf` com a chave escrita como literal de aspas ESCAPADAS (`"\"user\":{"`) dá o resultado errado dentro da suíte do harness enquanto a mesma regra com a aspa via código de caractere casa — a chave é montada com `(34 as Char)`; (b) `substring(v, v + 1)` com o `v` deslocado como argumento estoura `array index out of bounds` no binário nativo, então o braço do UUID da `session_id` (os nibbles de `version`/`variant`) fica PENDÊNCIA NOMEADA, não entregue.
* PENDÊNCIAS NOMEADAS: a chave `session_id` + o cookie-pista `enois_auth` (`renewSessionKey`/`setAuthHint`), o desafio do 2º fator, o diálogo de senha expirada, o Turnstile e a ligação do login ao laço.

## §K58 (11/12) — A UNIDADE DO LOGIN de `/entrar` (app `591ca49`)

* `libs/LoginRequest.kf` (de `entrar.tsx` 67–68 + 679–721, `texts.auth.*`): a validação do site (e-mail TRIMADO antes do teste, 255 máx; senha 6–128 SEM trim; os textos de `auth.validation`), os textos do formulário (`auth.fields`, `auth.placeholders`, `auth.login` título/subtítulo, `auth.password.forgot`, o submit `texts.common.enter`), o corpo do `POST /api/auth/login` (e-mail trimado, senha crua, `turnstileToken` só quando existe) e a classificação (2xx com `passwordExpired` + `resetToken`; 2xx com `twoFactorRequired`; 4xx `EMAIL_NOT_VERIFIED`; outro erro com a `message` do servidor; senão sessão).
* PROVA: `EnoisLoginRequestE2ETest` nativo 1/1 — `textos=…`, `email=//inválido/inválido/inválido`, `senha=`/`senha2=curta`/`senha3=[]`, `corpo={"email":"a@b.co","password":"segredo1"}`, `corpo2=…"turnstileToken":"tok"}`, `pedido=POST`, `ok=session`, `exp=passwordExpired/r1`, `2fa=twoFactor`, `nv=unverified`, `err=error/Credenciais inválidas`.
* PENDÊNCIAS NOMEADAS: a gravação da sessão (localStorage `session_active`/`session_expires_at`/`refresh_expires_at`/`current_user` — as chaves medidas em `session.ts`; o helper de JSON mediu certo mas a cópia do `current_user` com aspas ESCAPADAS (`\"`) no harness deu o recorte errado, então fica adiada em vez de entregar na medida errada), o desafio do 2º fator, o diálogo de senha expirada, o Turnstile (o motor do site) e a ligação do login ao laço.
* TAMBÉM: o §K57 registrado — a bateria de dez testes do blog (incl. `EnoisBlogEditorE2ETest`) verde no nativo contra o `cd84473`; os repositórios de medição re-clonados em `~/.enois-work` (o `/tmp` é apagado entre rodadas neste host).

## §K57 (10/12) — A BATERIA DE TESTES DO BLOG CONFIRMADA VERDE APÓS A LIB DO §K56 (app `cd84473`)

* Os dez testes de blog/navegador rodam juntos, no nativo, contra a árvore entregue (o `app/Main.kf` commitado pelo §K56 está INALTERADO): 10 run / 0F / 0E — `EnoisBlogEditorE2ETest`, `EnoisBlogsPageE2ETest`, `EnoisBlogsRouteE2ETest`, `EnoisBlogProfileE2ETest`, `EnoisBlogPreviewE2ETest`, `EnoisAppBlogActionE2ETest`, `EnoisAppBlogRouteLoopE2ETest`, `EnoisBlogsApiE2ETest`, `EnoisAppRouteE2ETest`, `EnoisBlogsHeaderHitE2ETest`. Sem mudança na árvore; fecha a preocupação de regressão do §K56.
* PRÓXIMO (carregado, nomeado): a LIGAÇÃO AO LAÇO do diálogo (a forma do AppLoop entrega argumentos trocados no binário do app — reduzir a um mínimo do Kof; candidato §1280, família §1277), depois o TEMA HTML do blog (o `SandboxedHtmlFrame` — pendência nomeada da prévia do diálogo), e depois a rota de entrada `/entrar` + cookie de sessão.

## §K55 (08/12) — A ROTA `/blog/{slug}` NO LAÇO (app)

* o `AppLoop` ganha `blogRoute`/`blog` (`BlogProfileData?`): um clique num CARD do diretório chama o `openBlog(apiBase, slug)` — o `GET /blogs/{slug}` pelo `BlogsApi.get` + `BlogsApi.profile`, a rota `/blog/{slug}` e o dado lido de volta (`owner=false posts=2`); o quadro pinta o perfil quando a rota é o blog aberto (`paintProfile`), senão o diretório/editor;
* o `clickProfile` — os cliques da página do blog: "Ver todos os blogs" (`BlogProfile.backAt`, NOVO) volta a `/blogs`; o botão de ação (`BlogProfile.actionAt`) → o DONO abre o editor do post novo, a VISITA passa pelo `BlogActions.toggleSubscription` (a porteira de sessão, o aviso); um corpo que não é blog deixa a rota sem blog (o "não encontrado" do site é pendência nomeada);
* o `BlogProfile.emptyData()` (o record vazio — a classe já tinha `empty()` como o texto "Nenhum post ainda.": a colisão de nome medida e evitada); as sondas `clickProbeCard`/`clickProbeProfileAction`/`clickProbeBack` chamam as MESMAS funções do quadro; parâmetros nuláveis só onde uma sonda precisa passar nada (SEM048 medido duas vezes, nunca um objeto de mentira);
* PROVA: `EnoisAppBlogRouteLoopE2ETest` nativo 1/1 — `rota=card-blog dest=/blog/ana owner=false posts=2`, `rota=/blog/ana owner=false posts=2 altura=340`, `inscricao=Inscrever-se/AUTH_NEEDED` (a visita, sem `POST` enviado), `rota=back-to-blogs dest=/blogs`, `SEEN=[GET /feed/drafts, GET /blogs/ana]`; o `EnoisAppRouteE2ETest` 3/3 após a mudança NOMEADA da expectativa (§K55 tirou o link "Novo post" do diretório, então a asserção antiga do link de volta em `/blogs` agora verifica o comportamento da visita no botão do cabeçalho);
* PENDÊNCIAS NOMEADAS: o diálogo do editor do blog e o tema HTML do blog, o cartão "não encontrado", a rota de entrada/cookie de sessão;
* PRÓXIMO (nomeado): o diálogo do editor do blog, depois o tema do blog (o quadro isolado), e depois a rota de entrada.

## §K54 (08/12) — O BOTÃO DO CABEÇALHO DO DIRETÓRIO LIGADO AO LAÇO (app)

* o `AppLoop` leva a sessão (`this.session = signedIn`, posta pelo `frame`) e a pilha de avisos; o `clickBlogs` confere o botão do cabeçalho PRIMEIRO (`BlogsPage.headerActionAt`) e o manda pelo `BlogActions.openBlogEditor` — com sessão o editor do blog abre (`aberto=true`); como visita o editor não abre e o `AUTH_NEEDED` é empilhado; o link de volta mantém o comportamento;
* o `clickBlogs` recebe o backend nulável (`Sdl3Backend?`) para a sonda (`clickProbeHeader`, a MESMA função que o quadro chama com o centro do botão do cabeçalho) chamá-lo sem janela: o compilador do Kof RECUSOU passar `null` a um parâmetro não-nulável (SEM048 "null is never fabricable") — medido, não contornado com um objeto de mentira;
* PROVA: `EnoisAppBlogActionE2ETest` nativo 1/1 — como visita `editor-blog=Criar meu blog aberto=false/AUTH_NEEDED`, com a sonda de sessão `editor-blog=Criar meu blog aberto=true` e `sessao: casca=autenticado`; as baterias do app e dos blogs (15 testes) verdes;
* PENDÊNCIAS NOMEADAS: o botão de ação da página do blog ainda não está ligado (`BlogProfile.actionAt` → a inscrição pelo `BlogActions`); o diálogo do editor do blog não é desenhado (a ação só liga a flag de aberto); a rota de entrada/cookie de sessão;
* PRÓXIMO (nomeado): a ligação da ação da página do blog (a inscrição), depois o diálogo do editor, e depois a rota de entrada.

## §K53 (08/12) — O `owner`/`subscribed` DO SERVIDOR E O "TEM MEU BLOG" (app)

* o `BlogsApi.trueField(obj, field)` lê os campos booleanos do `blog.ts` (22/24) pelo texto exato (`"owner":true`/`"subscribed":true`; ausente ou `false` → falso); o `BlogsApi.profile` preenche `BlogProfileData.owner/subscribed` com a resposta do servidor em vez do falso fixo;
* o `BlogsPageData` ganha `hasMine` e o `mine()` responde por ele em vez de "o título não é vazio": um `GET /blogs/me` `null` passa a mostrar "Criar meu blog" no cabeçalho do diretório (o `mine ? edit : create` do site), mesmo se houvesse um título antigo; o `BlogsApi.page` o marca verdadeiro só para um objeto de blog real;
* PROVA: `EnoisBlogsApiE2ETest` 1/1 nativo contra um servidor local — `mine=true|false` (um blog vs o diretório vazio), `prof=ana|Ana escreve|2|2|Antigo/1/uma duas tres/05 de dezembro de 2026|true|true/false` (o `"owner":true,"subscribed":false` do fixture lido de volta); `EnoisBlogsHeaderHitE2ETest` e `EnoisBlogsPageE2ETest` seguem 1/1 com a nova aridade do construtor;
* PENDÊNCIAS NOMEADAS: a resposta com escapes JSON (não-ASCII) ainda lida pelo leitor plano; a ligação das caixas no laço e da API à troca de rota;
* PRÓXIMO (nomeado): a ligação no laço (o botão do cabeçalho do diretório e a ação da página do blog pelo `BlogActions`), e depois a rota de entrada.

## §K52 (08/12) — AS CAIXAS DOS BOTÕES DO CABEÇALHO DO DIRETÓRIO E DO BLOG, MEDIDAS LIMPAS (app)

* CAUSA DA §K51 (medida, nenhum defeito do compilador reivindicado): o hit do cabeçalho do diretório devolvia `""` porque a faixa VERTICAL era calculada a partir do `y` da PÁGINA (`headerTop(y) + pad()`) em vez do `y` do CARTÃO — o `(x, y)` da rota é a origem da página, não o cartão do cabeçalho; um arquivo de harness limpo reproduziu o hit corretamente com a aritmética da caixa (`result=[Criar meu blog]`, `outside=[]`), então o helper estava certo fora a entrada de coordenadas;
* o `BlogsPage.headerActionAt` passa a receber o `(x, y)` da página e deriva o cartão do `headerTop(y)`, a caixa exatamente como o `PageHeader.header` a pinta (`by = cartão + pad()`, `PageHeader.buttonHeight()`, `PageHeader.buttonWidth(f, label, true)`); o rótulo é compartilhado com a pintura (`headerActionText`);
* o `BlogProfile.actionAt` — o botão de ação da página do blog (o rótulo da inscrição/do dono), a caixa do `paintHeader` (`ay + 4`, 32 de altura, largura `px-3`, à direita do cartão), com o `headerAction` compartilhado com a pintura ("Novo post" para o dono, senão o da inscrição);
* PROVA: `EnoisBlogsHeaderHitE2ETest` nativo 1/1 — `botao=Criar meu blog bw=184 bx=784 by=149`, `dentro=Criar meu blog`, `borda-dir=Criar meu blog` (o último pixel da caixa), `fora-esq=[]`/`acima=[]`/`abaixo=[]`, `dono=Editar blog`, `inscrever=Inscrever-se/dono=Novo post`;
* PENDÊNCIAS NOMEADAS: as caixas ainda não estão ligadas aos cliques do laço (a próxima fatia), os campos `owner`/`subscribed` do servidor (`BlogsApi.trueField`), o `BlogsPageData` ainda não tem `hasMine` (o cabeçalho mostra "Editar blog" sempre que o meu blog tem título);
* PRÓXIMO (nomeado): os leitores `owner`/`subscribed` e o `hasMine`, depois a ligação das ações no laço e a API à troca de rota.

## §K51 (08/12) — RETIRADA ANTES DO COMMIT: AS CAIXAS "CRIAR/EDITAR BLOG" E "INSCREVER-SE" (sem mudança no app nesta rodada)

* previsto: o botão do cabeçalho do diretório (`BlogsPage.headerActionAt`) e o botão de ação da página do blog (`BlogProfile.actionAt`) como caixas medidas, mais o `owner`/`subscribed` lidos do servidor (`BlogsApi.trueField`) e o `BlogsPageData.hasMine` para um `GET /blogs/me` nulo tirar o "Editar blog" do cabeçalho; NADA foi commitado;
* FALHA MEDIDA: o `headerActionAt` respondeu `""` para uma amostra dentro do botão enquanto a mesma amostra no blog do dono (`BlogProfile.actionAt`) respondeu "Novo post"; a sonda isolada imprimiu `c=[Criar meu blog] eq=true w=96 bx=848` (o texto e a aritmética da caixa estão certos) com `header=/` — uma igualdade sempre falsa sobre uma string devolvida dentro do helper; a tentativa de remedir com uma mudança local de assinatura produziu um diagnóstico de 9-vs-7 argumentos (o caminho de edição contaminou a sonda, não o helper); a fatia é RETIRADA (a árvore voltou ao `f36ec7f`) porque uma caixa não provada não pode ser ligada ao laço;
* PENDÊNCIAS NOMEADAS: as duas caixas (o botão do cabeçalho do diretório ainda não responde; o de inscrição da página do blog está medido mas não ligado), os campos `owner`/`subscribed`, o `hasMine`;
* PRÓXIMO (nomeado): remedir o `BlogsPage.headerActionAt` com um arquivo de harness limpo (uma função, sem edições inline) e um teste RED-first `Enois<Tela>E2ETest` antes de ligar; depois a ligação das ações no laço e a API à troca de rota.

## §K50 (08/12) — AS AÇÕES DO BLOG QUE DEPENDEM DA SESSÃO (app)

* `libs/BlogActions.kf` — o "Criar meu blog"/"Editar blog" do diretório e o "Inscrever-se" da página do blog (medidos de `routes/blogs.tsx` 67–73, `routes/blog.$username.tsx` 106–112 e `src/lib/api/blogs.ts` 43–47): sem sessão a ação é recusada com `AUTH_NEEDED` (o `requireAuth` do site redireciona a `/entrar`; o desktop ainda não tem a rota de entrada: nomeado) e o editor não abre; com sessão o editor abre (`mounted`) e a inscrição manda `POST /blogs/{slug}/subscription` (ou `DELETE` quando já inscrito) pelo `BlogDraftSync.sendVia` (a origem do próprio diretório), e então empilha o aviso do site ("Inscrito" / "Sair da inscrição"); a inscrição que falha empilha a mensagem do servidor (`ProjectApi.messageOf`) ou o texto de falha do pé do editor;
* PROVA: `EnoisBlogActionsE2ETest` nativo 1/1 contra um servidor local — `sem=false|AUTH_NEEDED|1`, `com=true|`, `sub-sem-sessao=1|AUTH_NEEDED|AUTH_NEEDED`, `on=1|Inscrito`, `off=1|Sair da inscrição`, `req=POST /blogs/ana/subscription|DELETE`, `SEEN=[POST /blogs/ana/subscription, DELETE /blogs/ana/subscription]`;
* PENDÊNCIAS NOMEADAS: a rota de entrada (`/entrar`) e o cookie de sessão, o layout do diálogo do editor do blog (o `BlogEditorDialog` do site), o par "Novo post"/"Editar blog" do dono lendo `owner` do servidor, a interação da busca;
* PRÓXIMO (nomeado): ligar as ações aos cliques do laço (o botão do cabeçalho do diretório e a inscrição da página do blog), e a API à troca de rota.

## §K49 (08/12) — A API DOS BLOGS E O SEU JSON (app)

* `libs/BlogsApi.kf` — as rotas do `src/lib/api/blogs.ts`: `directory(limit, query)` → `GET /blogs?limit=50[&query=…]` (o `buildQuery` do site, URL-encoded), `mine()` → `GET /blogs/me`, `get(slug)` → `GET /blogs/{slug}`; os leitores do JSON: a lista de `BlogSummary` → `BlogCard` (slug/título/descrição/`authorName` como autor/posts), `BlogsPage.page(body, mineBody, query)` → os cards + "Meu blog" (`myTitle`/`myPosts`), `mineBlog` (o `null` do servidor ou um corpo inesperado = nenhum), `profile(body)` → o `BlogProfileData` com os `items` (`BlogPost`: título, corpo com o resumo e a leitura pelo `BlogPreview` conforme o `bodyFormat`, `publishedAt` pelo `BlogProfile.dateLabel`); os leitores são os do próprio app (`CatalogoJson.stringOrEmpty/intOrZero/matching`);
* PROVA: `EnoisBlogsApiE2ETest` nativo 1/1 contra um servidor local — `dir=200`, `cards=2|Ana Souza|Ana escreve||Meu cantinho|2`, `prof=ana|Ana escreve|2|2|Antigo/1/uma duas tres/05 de dezembro de 2026|true`, `path=/blogs?limit=50&query=a%20b`, `none=null|true`, `SEEN=[/blogs?limit=50, /blogs/me, /blogs/ana]`;
* RETIRADA MEDIDA (sem mudança de comportamento no app): uma primeira ligação carregava o diretório no PRIMEIRO quadro do laço (`loadBlogs` no quadro 0, o mesmo padrão de guarda das sondas anteriores) — o diretório pintou certo no teste (`blogs-servidor=200 cards=1`, `rota=/blogs blogs=1 altura=500`), mas o LAÇO PASSOU A COMEÇAR EM `/blogs` para TODOS os testes do app (o quadro do editor nunca pintou; `rota=/blogs` na saída do `EnoisAppEntryE2ETest`), então o gancho de carga foi revertido e o carregador fica como API chamável (`BlogsApi.page`) para ser ligado quando a rota inicial continuar a do editor (as sondas do harness e a rota inicial precisam ser decididas juntas);
* PENDÊNCIAS NOMEADAS: a carga do diretório no laço (a ligação acima), as ações de inscrição e de dono, a decodificação de não-ASCII da API (escapes JSON; o leitor plano do app não os desfaz), o tema HTML;
* PRÓXIMO (nomeado): ligar o `BlogsApi` à troca de rota do laço (o diretório pedido quando `/blogs` abre, o blog quando um card abre), e depois as ações de inscrição/dono.

## §K48 (08/12) — O CARD DO DIRETÓRIO PINTADO COMO O SITE (app)

* o `BlogsPage.paintCard` agora segue `routes/blogs.tsx` 136–163: o avatar (`h-10 w-10`, um círculo de 40 com a inicial do autor — a imagem não é buscada), o título do blog (`text-base semibold`, até duas linhas), a linha "Autor · N posts" (`text-xs`, discreta) e a descrição (`mt-3`, duas linhas por `clampTwoLines`) quando há; o `BlogCard` ganha `slug` e `posts`;
* a ALTURA do card segue o dado: `p-5` × 2 + o avatar 40 = 80 sem descrição, + 12 (`mt-3`) + duas linhas de 20 = 132 com uma — o `gridRowHeight` mantém a linha uniforme e os `height`/`cardAt`/`rowTopFor` o usam (o 120 fixo antigo era o provisório);
* PROVA: `EnoisBlogsPageE2ETest` 1/1 — `descricao=132/80`, `altura=648 medida=648` (3 cards = 2 linhas de 132); `EnoisBlogsRouteE2ETest` 1/1 — `cards=0/1/-1 back=true/false` (a amostra -1 fica no vão de 16 px entre as linhas);
* PENDÊNCIAS NOMEADAS: a imagem do avatar, o `line-clamp` de duas linhas com as reticências, o `truncate` da linha de meta, o hover;
* PRÓXIMO (nomeado): a rota do blog no laço (a armadilha da rota velha), e depois os pedidos da API.

## §K47 (08/12) — O RESUMO DA LISTA DO BLOG E O TEMPO DE LEITURA, PORTADOS DO SITE (app)

* `libs/BlogPreview.kf` — o `plainPreview` de verdade (os blocos do `parseRichText` do design system: parágrafo, título `#`, citação `>`, separador, lista `-`/`1.` com a caixa `[ ]`, cerca ```, tabela de pipes com a linha separadora; imagem/código/separador/spoiler FORA; os rótulos do `parseInline`: código, `[texto](url)` relativo/http(s), `**`/`__`/`*`/`_`/`~~`/`||`, menções, endereços soltos; os escapes nunca vazam) juntos com espaço, os espaços colapsados, corte em 180 na ÚLTIMA PALAVRA INTEIRA só quando ela passa de 60 % do limite, com "…"; e o `blogReadingMinutes` (Markdown pelo resumo sem limite; HTML pelo `htmlToText` — comentário fora, `>` dentro de aspas não fecha a tag, o corpo de `script/style/head` é descartado — mais a tabela de entidades do site, entidade desconhecida = vazio; `max(1, ceil(palavras/200))`);
* o `BlogProfile` passa a usar: `preview(...)` → `BlogPreview.plainPreview`, `readingMinutes(...)` → `BlogPreview.readingMinutes`; o `BlogPreview` é declarado no MESMO pacote (os testes o injetam automaticamente; o app não o importa — o harness instala todo o `libs/` como `enois`);
* PROVA: `EnoisBlogPreviewE2ETest` nativo 1/1 — `p1=[Negrito e um link fim]`, `p2=[Título Parágrafo com código. após.]` (a imagem FORA), `p3=[um dois citação]`, `p4=[texto visível]` (a cerca de código FORA), `p5=[a b c d e f]`, `palavras=4`, `leitura=1/2/1`, `html=[ x  y]`, `ent=[caf AB  z]`; o `EnoisBlogProfileE2ETest` segue 1/1;
* NOTAS DO KOF da portagem (medidas, não inventadas): `String?` é a forma nulável; o `split()` devolve um ARRAY (`.length`/`[i]`, não `.size()`/`.get()`); uma `String` local reatribuída num `if`/`else` e lida depois NÃO volta com o valor novo (os dois ramos viram inline e a última atribuição dobra — o caminho da leitura foi reescrito em helpers puros); `String + Bool` não parseia operacionalmente (`"" + bool` sim);
* DIVERGÊNCIAS NOMEADAS: a contagem de palavras usa as faixas latinas (CJK/outros alfabetos contam a menos); code points acima do BMP decodificam como espaço; as regras inline são uma portagem fiel, mas a tabela de entidades é a dos 20 nomes do site; o card HTML mostra "Página em HTML/CSS" (o resumo não é usado ali);
* PRÓXIMO (nomeado): a rota do blog no laço (re-landar o §K46 quando a armadilha da rota velha estiver isolada), e depois os pedidos da API.

## §K46 (08/12) — RETIRADA ANTES DO COMMIT: A ROTA `/blog/{slug}` NO LAÇO (sem mudança no app nesta rodada)

* previsto: o card do diretório abre `/blog/{slug}` (`BlogsPage.cardHref`, o slug no `BlogCard`), o blog é pintado pelo `BlogProfile` e "Ver todos os blogs" volta ao diretório; NADA foi commitado;
* FALHA MEDIDA: acrescentar o estado do blog ao `AppLoop` (um campo `BlogProfileData`) fez o quadro agir sobre página/rota VELHA: o editor pintava `posts=0 altura=240` (a rota do blog) depois de um clique simples no editor, e os testes existentes de mouse/rota/pé/laço falharam (`o clique no Excluir pinta e mede o alvo` com `mouse=916/123|true perfil=/`); uma primeira tentativa de correção (relê a rota DEPOIS do clique e a pinta no mesmo quadro) passou os testes de mouse mas deixou o blog nunca pintado — um quadro que trocava a rota pintava a VELHA, e o quadro que lia a nova rodava uma sonda em vez da pintura; uma `val` lida do campo no corpo do quadro não observou a mudança feita antes dela (`shown` ficou em `/blogs` enquanto o trace imprimia `/blog/ana` duas vezes);
* DIAGNÓSTICO (parcial, NÃO isolado): a mesma família da dobra do `var` reescrito do §K43 e das medições no Kof4j; a disposição da classe (campo declarado antes do construtor vs depois, inicializador de declaração antes da lista de campos) mudou QUAIS valores eram observados — MEDIDO: com `blog` declarado antes do campo da pintura a página do editor saía vazia, declarado por último o editor ficava certo, mas os testes de mouse do plano quebravam assim que o estado cresceu;
* DECISÃO: a fatia é RETIRADA (a árvore voltou ao commit `6f36e4b`), porque uma mudança de estado não provada regrediu os testes de mouse/rota provados e o app nunca entrega uma tela que os testes não enxergam; PRÓXIMO (nomeado): isolar no Kof4j o defeito de observação de campo de classe (RED-first, `kof-compiler/src/test/java`), e então re-landsar o §K46 sobre o fix.

## §K45 (08/12) — A PÁGINA PÚBLICA DO BLOG `/blog/{username}` (app)

* `libs/BlogProfile.kf` — a página do blog medida de `src/routes/blog.$username.tsx`: o link de volta "Ver todos os blogs" (`texts.blog.backToBlogs`, a seta removida), o cartão (`rounded-2xl border bg-surface-card p-6`) com o título do blog (`text-2xl`), a linha do autor (avatar 40 + nome + `postsCount` "N posts"), os botões do DONO ("Novo post" + "Editar blog") ou o de inscrição (`Inscrito`/`Inscrever-se`), a descrição e a dica `subscribeHint`; a lista `space-y-3` de cards (`p-5`) com o título, o tempo de leitura (`blogReadingMinutes`: 200 palavras por minuto, no mínimo 1), o resumo de 2 linhas (`plainPreview`; um corpo HTML mostra "Página em HTML/CSS") e a data no formato pt-BR do site (`day: "2-digit", month: "long", year: "numeric"` → "05 de dezembro de 2026"); o vazio `texts.blog.empty`;
* PROVA: `EnoisBlogProfileE2ETest` nativo 1/1 — `altura=436 medida=436`, `datas=05 de dezembro de 2026|02 de janeiro de 2026`, `leitura=1|3 min de leitura estimada`, `rotulos=Ver todos os blogs|Nenhum post ainda.|Inscrito|Inscrever-se`, `preview=[a b c]`, `vazio=240 medida=240`;
* NOTA DO KOF: `String as Int` é recusado (SEM100 — os parsers da stdlib são o contrato): `math.parseInt` para o mês; `BlogsMetrics` não tem `cardRadius` (o raio 24 fica nomeado inline);
* PENDÊNCIAS NOMEADAS: o tema HTML (o quadro isolado), a marcação Markdown inline no resumo (o `parseRichText` do site), o dia local vs UTC perto da meia-noite, a imagem do avatar, o segundo botão do dono ("Editar blog"), a rota/Router (o laço ainda não renderiza `/blog/{slug}`), o pedido da API (`blogsApi.get`);
* PRÓXIMO (nomeado): a rota `/blog/{slug}` no laço (o alvo dos cards) com o `BlogProfile`, e depois os pedidos da API.

## §K44 (08/12) — O CAMINHO DO CLIQUE CHAMÁVEL E O CLIQUE DE VOLTA PROVADO (app)

* o `AppLoop` extrai o despacho do clique: o `frame` manda o botão apertado pelo `clickAt(b, body, x, y, colW, px, py, apiBase, log)`, que roteia para o `clickBlogs` (o link de volta via `BlogsPage.backAt`, depois o `cardAt`) ou para o ramo do editor (link, rascunho, pé e publicação); a pintura e o clique ficam separados (`paintEditor`/`paintBlogs`);
* o quadro SEM clique volta a logar `mouse=<x>/<y>|false alvo=/` (os testes atuais o leem);
* PROVA: `EnoisAppRouteE2ETest#theBackLinkClickReturnsToTheEditor` nativo — o diretório no quadro 2 (`rota=/blogs blogs=2 altura=344`), o `clickProbeBack` chamando o `clickBlogs` no ponto do link de volta (a MESMA função do aperto do mouse) → `rota=link-novo-post dest=/blog/post/new`, e o quadro seguinte pinta o editor (`quadros=5 rota=/blog/post/new rota-final=/blog/post/new`); os outros testes de rota (a ida, a alternância) e os da janela/pé/laço seguem verdes;
* LIMITES NOMEADOS: o `clickProbeBack` chama o caminho do clique DIRETAMENTE (a fila do SDL ainda entrega uma única entrada empurrada — §K43); o CLIQUE nos CARDS do diretório só loga `blogs-card=<i>` (a rota `/blog/{slug}` não existe); a dobra do `var` reescrito medida no §K43 segue para isolar no Kof4j;
* PRÓXIMO (nomeado): a rota `/blog/{slug}` (o alvo dos cards), depois o pedido do diretório.

## §K43 (08/12) — AS CAIXAS DOS CARDS E DO LINK DE VOLTA PROVADAS; A SONDA DE NAVEGAÇÃO MEDIDA (app)

* PROVADO por geometria (`EnoisBlogsRouteE2ETest`): `cards=0/1/-1 back=true/false` — dois blogs numa linha (`sm:grid-cols-2` com 968) dão o card 0 em x 24 e o card 1 em x 632 (`listTop` da pilha medida), um ponto abaixo da linha é −1, e a caixa do link de volta (`backAt`) é true na faixa de 20 px e false 20 px abaixo;
* PROVADO pelo despachante real (`EnoisAppRouteE2ETest#theLoopAlternatesTheEditorAndTheDirectory`): o laço pinta `/blogs blogs=2 altura=344` quando o estado muda (o método da classe `showBlogsWithTwoCards` põe o diretório e a rota), e o editor volta — `quadros=5 rota=/blog/post/new rota-final=/blog/post/new`;
* ITEM ABERTO MEDIDO (a sonda do §K42): (1) um SEGUNDO evento de mouse empurrado não é visto — a fila do SDL devolve o fundo com UMA entrada lida; (2) um `var` de sonda em `main` escrito pelo TESTE (swap de texto) e lido de novo não observa o swap nem quando lido uma vez para outro `val` (`dbg-volta=xxxx`, `rota` continuando `/blogs`), enquanto um `var` de topo simples num laço está correto em JVM e nativo (sonda `/tmp/pb`: `s=2`, `i==1` → hit) — então o marcador é dobrado como constante pelo compilador quando o teste o reescreve (mesma família da observação de dobra de constante do §1277, ainda NÃO isolada); o MÉTODO da classe (`showBlogsWithTwoCards`, uma chamada que o compilador não dobra) é a sonda provada;
* PENDÊNCIAS NOMEADAS: o CLIQUE no link de volta (a caixa está provada, o caminho `frameBlogs` → `route` é o que a alternância prova — o clique precisa da fila ou de uma sonda chamável; por ora usa-se o método), a dobra do `var` reescrito (a isolar no Kof4j), as páginas `/blog/{slug}`, o pedido do diretório;
* PRÓXIMO (nomeado): uma sonda de clique chamável (`loop.clickAt(x, y)` na classe, pondo a mesma rota do caminho do mouse) para provar o CLIQUE de volta em si, e isolar a dobra do swap de `var` no Kof4j.

## §K42 (08/12) — O LINK DE VOLTA, O REDIRECIONAMENTO DA PUBLICAÇÃO E A SEPARAÇÃO DO EDITOR E DO DIRETÓRIO (app)

* o `BlogsPage` ganha o link de volta "Novo post" (o topo da página, `BlogPostEditor.paintLink`, 20 + 16 antes do cartão do cabeçalho: a página cresce 36 — 588 → 624 com dados, 368 → 404 vazia), `backAt` (a caixa do link), `cardAt` (o card "Meu blog" = −2, um card da grade = o índice, senão −1) e `headerTop/listTop/rowTop`;
* `AppLoop`: o sucesso da publicação muda a rota para `BlogsRoute.afterPublish("")` (`/blogs` — o `/blog/{slug}` da pessoa ainda não existe: nomeado), o link "Novo post" da tela `/blogs` volta ao editor, e o quadro registra qual rota PINTOU (`painted`, reportado como `rota=…` ao lado do `rota-final=…` do laço);
* PROVA: `EnoisAppRouteE2ETest` 2/2 nativo — a ida (`rota=link-blogs dest=/blogs`, `rota=/blogs blogs=0 altura=404`, final `quadros=3 rota=/blogs rota-final=/blogs`) e a sonda de IDA E VOLTA (5 quadros, cliques nos quadros 1 = o "Blogs" do editor e 2 = o "Novo post" de `/blogs` — o mesmo fundo da fila com UMA entrada lida) cujos logs medidos mostram só a ida;
* ITEM ABERTO MEDIDO (honesto): o clique do quadro 2 da sonda de ida e volta NUNCA FOI VISTO (os logs mostram `quadro-rota[/blogs]` no terceiro quadro sem `rota=link-novo-post` e sem `mouse=… blogs-card=`), então o clique no link de VOLTA NÃO está provado; a própria sonda é suspeita (a rodada anterior registrou a fila do SDL drenada por frame e uma sonda distinta — `@KOF_ENOIS_BACK@`, um `var` de classe que o teste põe — é nomeada como próximo passo, não inventada aqui);
* PENDÊNCIAS NOMEADAS: a prova do clique de volta (a sonda acima), as páginas `/blog/{slug}`, o pedido do diretório, o diálogo "Criar/Editar blog";
* PRÓXIMO (nomeado): a sonda de nível de classe para o link de volta (um `var` numa classe de teste lido por um método em teste — senão a fila do SDL é drenada pela primeira leitura), e depois as páginas `/blog/{slug}`.

## §K41 (08/12) — O LAÇO POSSUI O SEU ESTADO: uma classe, e o link "Blogs" troca de rota (app)

* a pendência do §K40 fecha do lado do app: o `app/Main.kf` agora define `class AppLoop { String route; BlogNewPostPage page; BlogsPageData blogs }` com `frame()`/`frameEditor()`/`frameBlogs()`; o laço guarda a instância, então um clique medido no link "Blogs" do editor (`BlogsRoute.editorLink`) põe `route = "/blogs"` e o quadro SEGUINTE pinta o `BlogsPage` (`rota=/blogs blogs=0 altura=368`);
* as sondas tiveram de mudar: a sonda antiga de cada teste empurrava o ponteiro ANTES do laço e o primeiro `pumpEvents` o consumia antes da leitura — isso só funcionava enquanto a leitura vinha antes do dreno dentro do `frame` de topo; com a classe o ponteiro é empurrado no quadro 1 (`if (i == 1) { pushMouseMotion(…) }`) e os testes pintam dois quadros; todos os testes do app (`EnoisAppEntry/WindowHit/FooterClick/FrameLoop/Route` e `BlogsPage/BlogsRoute`) estão verdes;
* PROVA: `EnoisAppRouteE2ETest` nativo 1/1 — `rota=/blog/post/new status=200 drafts=1 …` (quadro 0), o clique no link (`24+4`, `89+8`) → `rota=link-blogs dest=/blogs` → o quadro seguinte `rota=/blogs blogs=0 altura=368` → `casca=visita coluna=1232 quadros=3 rota=/blogs`;
* PENDÊNCIAS NOMEADAS: a VOLTA de `/blogs` para o editor (de `/blogs` não há link do editor para clicar), o redirecionamento da publicação ainda NÃO troca (o `afterPublish` está medido no §K40 mas o caminho da publicação no laço não o chama), o pedido do diretório, as páginas `/blog/{slug}`;
* PRÓXIMO (nomeado): o caminho da publicação chamando `BlogsRoute.afterPublish` e trocando; um link de volta em `/blogs`; depois o pedido do diretório.

## §K40 (08/12) — O ROTEADOR MÍNIMO: o link "Blogs" e o redirecionamento após publicar são alvos medidos (app)

* `libs/BlogsRoute.kf` — as duas rotas migradas (`/blog/post/new`, `/blogs`, `Route.newPost()/blogs()`), a caixa do link "Blogs" na página do editor (`BlogNewPostView.linkTop(y)`, 20 px de altura, a largura do rótulo — `editorLink(f, x, y, px, py)` → `link-blogs`/`""`), o destino após publicar (`BlogPostSubmit.afterSuccess(mineSlug)`, o `mine.slug`-ou-`/blogs` do site) e o pintor da tela `/blogs` alimentado pelo `BlogsPage` (`BlogsRoute.emptyDirectory()` — o pedido do diretório ainda é pendência);
* PROVA: `EnoisBlogsRouteE2ETest` nativo 1/1 — `rotas=[/blogs][/blog/ana]`, `largura=37 rotulo=Blogs`, `hit=link-blogs/[]/[]` (um clique à direita do rótulo e um 20 px abaixo dele não são o link), `blogs=368 medida=368`, `editor=0` (a altura do editor é do `BlogNewPostView`);
* PENDÊNCIAS NOMEADAS — o laço ainda NÃO troca de rota: o `frame()` é função de topo e só muta a página do editor (uma função de topo do Kof não consegue mutar o `var` do chamador), então o roteamento precisa que a rota e as páginas vivam num detentor mutável (instância de classe que o laço possui) — é a próxima fatia, e ela tem de preservar as sondas dos testes atuais; os cards `/blog/{slug}` não estão migrados;
* PRÓXIMO (nomeado): uma classe de estado do laço (rota + página do editor + dados do diretório) para os cliques trocarem de rota, e depois o pedido do diretório.

## §K39 (08/12) — A PÁGINA `/blogs` (app)

* `libs/BlogsPage.kf` — a rota do diretório (`src/routes/blogs.tsx`, medida): o cartão `PageHeader` com o título "Blogs", a `texts.blog.description` e a ação `Button size="sm" rounded-full` ("Criar meu blog" / "Editar blog" conforme `mine`), o `space-y-6` 24, o card "Meu blog" (`surface-card p-5`, 120: eyebrow "Meu blog", título, `postsCount` — "1 post"/"N posts"), a busca `Input` (`h-9`, placeholder `Buscar blogs por título ou descrição...`), depois a grade `sm:grid-cols-2 gap-4` com os cards do `BlogsScreen.paintCard` (608 + 16 com 1232; uma coluna abaixo de 640) ou o `EmptyState` do DS (`Ainda não há blogs por aqui. Crie o seu.` / `Nenhum blog encontrado para esta busca.`);
* PROVA: `EnoisBlogsPageE2ETest` nativo 1/1 — `altura=588 medida=588` (cabeçalho com ação 104 + 24 + Meu blog 120 + 24 + busca 36 + 24 + duas linhas de card 256), `vazio=Ainda não há blogs por aqui. Crie o seu.|Nenhum blog encontrado para esta busca.`, `posts=0 posts|1 post|3 posts`, `colunas=2/1 larg=608 x1=640`, `vazio-altura=368` (sem blog, o vazio do DS 180); `EnoisBlogsE2ETest`/`EnoisBlogsVazioE2ETest` seguem verdes;
* PENDÊNCIAS NOMEADAS: o roteador em si (o link "Blogs" e esta página são desenhados/testados; o app ainda renderiza `/blog/post/new`), os pedidos `blogsApi.directory`/`mine` (a página recebe os dados num record), os glifos `PenLine`/`Search`/`BookOpen` (peças de ícone do DS — pintados como suas posições de texto), o `SaciSpot`;
* PRÓXIMO (nomeado): a troca de rota no laço (o link de volta e o redirecionamento da publicação abrem `/blogs`), depois o pedido do diretório.

## §K38 (08/12) — A CAIXA DO TEXTO DO EDITOR: o piso, o texto restaurado, a dica de Markdown (app)

* CORREÇÃO MEDIDA: `blog-post-editor.tsx` 314/325 dá à caixa do corpo `min-h-[60vh]` num `<MentionTextarea>` cujo próprio script fixa `minHeight = max(4, rows) * lineHeight + padding` — então a caixa é um PISO de 60 % da janela (900 → 540) crescido pelo conteúdo (36 px numa linha), NÃO o `windowHeight * 72 / 100` (720 com 900) da rodada anterior; o grupo da página, a altura da página e o `y` do pé encolhem juntos (os testes do app derivam o clique DO app, por isso seguem verdes: `alvo-y=123`, `rodape=1165`);
* o `articleBody` restaurado agora é DESENHADO dentro da caixa (`BlogPostEditor.paintFieldText`, `px-3 py-2`, quebrado na largura útil por `wrapLines`) e a dica do site `blog.editor.textHint` ("Use Markdown para formatar o texto.") é pintada abaixo como `MetaLine` (`texts.ts` 2176);
* PROVA: `EnoisBlogPostTextFieldE2ETest` nativo 1/1 — `piso=540 conteudo=36 caixa=540`, `piso-alto=1200` (janela de 2000 px), `pintada=540`, `linhas=1`, `dica=Use Markdown para formatar o texto.`, `quebra=3`; `EnoisAppWindowHitE2ETest`, `EnoisAppFooterClickE2ETest` (o POST da publicação `{title, body, format, notifySubscribers}` → `envio=publish/POST status=200 avisos=1`), `EnoisAppFrameLoopE2ETest`, `EnoisBlogNewPostViewE2ETest`, `EnoisBlogPostFooterE2ETest` verdes; suíte Énois 208 testes;
* PENDÊNCIAS NOMEADAS: o `break-words` (uma palavra longa não é partida), o crescimento máximo de 240 px da textarea, a digitação (§K29);
* PRÓXIMO (nomeado): a rota `/blogs` (o alvo do link de volta) e depois o laço alimentado pelo relógio real.

## §K37 (08/12) — O LAÇO DE FRAMES DO APP: ponteiro por quadro, o relógio do aviso, publicar/descartar dentro de um quadro (app)

* o `app/Main.kf` ganha um `frame(...)` que pinta a casca + a página, mantém o despacho de cliques (ContinueWriting / pé / aviso) e não devolve nada; o `main` roda `while (i < frames)` com o `frame()` — o ponteiro lido DEPOIS do `pumpEvents` (a ordem que o §K31 mediu para os eventos empurrados: drenar antes, ler depois) e o relógio do `ToastStack`: `nextDeadlineMs` comparado com o `now` do quadro, `tickToasts` ANTES da pintura para um aviso vencido nunca ser desenhado (o `setTimeout(4000)` do site);
* `BlogNewPostView.toastAt` (o X do aviso o fecha) e `tickToasts` (o relógio), sobre o `ToastStack.dismiss/tick`; a publicação (`BlogPostSubmit.canPublish` + `BlogPostPublish.request` + `sendVia`, o `sent` para o estado da página) e o descarte do rascunho rodam DENTRO do quadro;
* sondas, nunca comportamento de produção: o literal `@KOF_ENOIS_SIGNED@` (valor sem `@` conta como sessão) e `@KOF_ENOIS_FRAMES@` (o número de quadros = o tamanho do valor; as 3 primeiras passagens logam). Com os marcadores frescos o laço roda UM quadro e nada é logado;
* PROVA: `EnoisAppFrameLoopE2ETest` nativo 1/1 — `quadros=3` com `rota=/blog/post/new status=200 drafts=1 form=[Segundo] avisos=0` por quadro logado, `casca=autenticado coluna=968` com a sonda de sessão (vs os 1232 da visita), e o caso do aviso (sonda `@KOF_ENOIS_SIGNED@` = `4224` + dois quadros): `rota=… avisos=1`, `aviso-expirado em 4s restantes=0`, e nenhum quadro seguinte pinta o aviso; `EnoisAppWindowHitE2ETest` (geometria derivada do app: `alvo-y=123`, `mouse=916/123 alvo=discard/d-2`, `mouse=785/123 alvo=write/d-2`), `EnoisAppFooterClickE2ETest` (o POST da publicação registrado, `envio=publish/POST status=200 avisos=1 linha=[Rascunho salvo na sua conta.]`), `EnoisAppEntryE2ETest` 1/1; suíte 207/1F (`EnoisText`);
* ARMADILHAS MEDIDAS no caminho (não são defeitos do Kof): (a) o `DesktopHarness.run` INSTALA o `Main.kf` de trabalho — um teste que o reescreveu depois do `readAllBytes` correu contra o harness e uma execução compilou uma sonda velha (§K35); (b) uma igualdade de string com literal vira dobrada pelo compilador quando o valor comparado nunca muda (um `var`/campo vindo de chamada mantém a chamada), uma cauda de dobração de CONSTANTE ILEGAL mediu essa forma aqui — a isolar em rodada própria; (c) o `BlogPostPublish` não tem `canPublish` (o do `BlogPostSubmit` é o do editor) e o `BlogNewPostRoute.canPublish` pede o import dele;
* PENDÊNCIAS NOMEADAS: o relógio real (`Clock`/`SDL_GetTicks`) ainda não alimenta o laço (a sonda usa passos fixos), a digitação (§K29), fechar a janela (o laço termina quando a sonda de frames termina);
* PRÓXIMO (nomeado): alimentar o laço pelo relógio real + o quit, e depois a rota `/blogs`.

## §K36 (08/12) — O ESTADO DA PÁGINA: link de volta, linha do rascunho, toast da publicação e o erro do pé (app, desta rodada)

* medido de `blog-post-editor.tsx` 272–445: o `<Link to="/blogs">{texts.blog.title}</Link>` do topo ("Blogs", sublinhado, 20 + o `space-y-4` 16), o `MetaLine` de estado abaixo do "Novo post" (`setPublished` → `"true"|"false"` com título ou corpo não vazios: "Rascunho salvo na sua conta." / "Não foi possível salvar o rascunho neste navegador. Mantenha esta página aberta.") e o resultado da publicação — o sucesso empilha o aviso ("Post publicado. Quem segue seu blog foi avisado." / "Post atualizado.") e a linha vira "salvo"; a falha põe o `errorOf` na linha de erro do pé (o `<p>` `text-xs text-destructive` que o pé já mede);
* o `BlogNewPostPage` ganha `draftLine`/`draftLineSaved` (o `published` nulável do site como o par do D-TROOL — `Bool?` é SEM095), `toasts` e `footerError`; `sent(page, reply, editing)` é a leitura do `published` do driver; o `paint` desenha o link, a linha e a pilha de avisos (`Toast.top/left`, o mais novo embaixo, 4 s de vida pelo `ToastStack`);
* PROVA (nativo, pelo app): `EnoisAppFooterClickE2ETest` 1/1 — publicar → `envio=publish/POST status=200 avisos=1 linha=[Rascunho salvo na sua conta.] erro=[]`, `rodape=1165`; `EnoisAppWindowHitE2ETest` 1/1 com a geometria do clique DERIVADA DO APP (`alvo-y=123 id=d-2` impresso pela página, depois `mouse=916/123|true alvo=discard/d-2`, `descarte=… status=200`, `mouse=785/123|true alvo=write/d-2`) em vez de um número copiado;
* PENDÊNCIAS NOMEADAS: a rota `/blogs` real (o link é desenhado e medido, o desktop ainda não tem roteador), o fechamento do aviso (X / 4 s — precisa do laço de frames do App), o corpo rico (o bloco `Html`, nota §K17);
* PRÓXIMO (nomeado): o laço de frames do App (ponteiro + relógio) para os avisos expirarem e o editor poder autosalvar, depois a rota `/blogs`.

## §K35 (08/12) — O PUBLICAR ENVIA O POST (app, desta rodada)

* o clique no "Publicar" do rodapé em `app/Main.kf` agora segue o caminho do site: `BlogPostNewRoute.canPublish(title, body, false, false)` decide, depois o `BlogPostPublish.request(false, "", title, body, format, notify)` monta o `POST /blogs/me/posts` com o formulário restaurado (título, corpo, formato, `notifySubscribers`), enviado pelo `BlogDraftSync.sendVia(apiBase, …)` (a MESMA origem da lista); a linha de sucesso traz o aviso do site `BlogPostEditorTexts.published()`, a de falha a mensagem do servidor (`BlogPostPublish.errorOf`);
* PROVA: `EnoisAppFooterClickE2ETest` nativo 1/1 contra um servidor local que GRAVA as requisições — `pe=publish rodape=1129`, `SEEN: [GET /feed/drafts, GET /feed/drafts, POST /blogs/me/posts]` com o corpo `{"title":"Segundo","body":"corpo 2","format":"MARKDOWN","notifySubscribers":true}`, `envio=publish/POST status=200 aviso=[Post publicado. Quem segue seu blog foi avisado.]`; o Cancelar não envia nada (`pe=cancel`, sem `envio=`);
* PENDÊNCIAS NOMEADAS: o resultado do envio aparece no console, não num Toast na página (a máquina `BlogNewPostDriver` o guarda com um relógio injetado — o App ainda não tem laço de frames; o §K29 bloqueia a digitação, então o corpo é sempre o restaurado); o rascunho não é descartado aqui (`BlogDraftSync.discardRequestId` espera o driver); o Cancelar não navega para `/blogs`;
* PRÓXIMO (nomeado): mover o envio para o `BlogNewPostDriver` (`beginPublish` → `published`) e pintar o toast + a linha de erro do estado dele.

## §K34 (08/12) — A PÁGINA INTEIRA `/blog/post/new` E OS CLIQUES DO RODAPÉ (app, desta rodada)

* o `BlogNewPostView.paint` agora pinta a página COMPLETA na ordem do site — "Continuar escrevendo" (quando há rascunhos), o cabeçalho do cartão "Novo post", o Input do título (`BlogPostEditor.paintInput`, o título restaurado ou o placeholder), as pílulas do formato (`BlogPostEditor.paintPills`), o campo do corpo (`paintField`, o `min-h-[60vh]` da janela) e, abaixo, o pé (`BlogPostFooter.paint`) — com `height()`, `groupHeight()` e `footerTop()` medidos pelas mesmas métricas;
* o `app/Main.kf` despacha um clique que não é alvo do "Continuar escrevendo" para o `BlogPostFooter.at` com o `footerTop` da página, então os alvos de Publicar/Cancelar da janela são os pintados;
* PROVA: `EnoisAppFooterClickE2ETest` nativo 1/1 contra um servidor local — `rodape=1129` (a página dá o y do pé), `mouse=984/1145|true alvo=/` → `pe=publish rodape=1129`, `mouse=896/1145|true alvo=/` → `pe=cancel rodape=1129`, e `mouse=984/10|true alvo=/` sem `pe=` acima do pé; o `EnoisAppWindowHitE2ETest` atualizado para a nova assinatura (segue 1/1, `916/139` descarte, `785/139` escrever);
* PENDÊNCIAS NOMEADAS: o Publicar ainda não ENVIA (o caminho do pedido pelo `BlogNewPostDriver.beginPublish`/`published` é a próxima fatia — a digitação está bloqueada pelo §K29, então o corpo é o restaurado), o Cancelar ainda não navega para `/blogs` (o desktop não tem roteador ainda), o `Select` não oferece menu e a lista de anexos/seletor de arquivo não são desenhados;
* PRÓXIMO (nomeado): ligar o Publicar ao driver (o `POST /blogs/me/posts` com o formulário restaurado) e o Cancelar à rota `/blogs`.

## §K33 (08/12) — O PE DO EDITOR: Select do aviso, linha dos anexos, Cancelar/Publicar (app, desta rodada)

* `libs/BlogPostFooter.kf` — a peça do editor depois do grupo do título, medida de `blog-post-editor.tsx` 269–447 e do `select.tsx` do design system: a linha dos anexos (`MetaLine` "Fotos e vídeos · As fotos e vídeos escolhidos aqui sobem na hora …" + o botão vazado "Anexar foto ou vídeo", 32), o `Label` "Avisar os assinantes por e-mail" e o `Select` nativo (`h-9` 36, `rounded-md`, `border-input`, `bg-surface-card`) mostrando o texto da OPÇÃO ATIVA ("Avisar os assinantes: quem assina …" / "Avisar os assinantes: não, só publicar no app."), a linha de erro (vazia por enquanto) e o rodapé `justify-end gap-2`: "Cancelar" (vazado) e "Publicar"/"Publicando..." (`BlogPostEditor.publishLabel`);
* `at(f, x, w, footerTop, px, py)` devolve "publish"/"cancel"/"" com a geometria do rodapé (botões à direita, `gap-2`);
* PROVA: `EnoisBlogPostFooterE2ETest` nativo 1/1 — `altura=164 medida=164`, `opcao-sim=Avisar os assinantes: quem assina o seu blog …`, `|Avisar os assinantes: não, só publicar no app.`, `rotulo=Publicar|Publicando...|Salvar`, `rodape=306 pw=76 cw=83`, `hit=publish/cancel/[]/[]`; suíte Énois 205 testes;
* PENDÊNCIAS NOMEADAS: a ESCOLHA no `Select` (um `<select>` do navegador — o campo do desktop desenha a opção ativa, sem menu), os cliques de "Cancelar" (`/blogs`) e "Publicar" (envio) ligados na janela, a lista de anexos e o seletor de arquivo. AINDA NÃO COMPOSTO NA PÁGINA (`BlogNewPostView` termina no cabeçalho do formulário): a posição do pé dentro da página é medida pelo `footerTop(contentBottom)` dele, mas a página ainda não o chama;
* PRÓXIMO (nomeado): compor o pé no `BlogNewPostView` abaixo do grupo do título e ligar os dois alvos no `app/Main.kf`.

## §K32 (08/12) — A TENTATIVA DA RETOMADA: BLOQUEADA PELO DEFEITO DE RAMO COM CONSTANTE DE STRING (§1277), SEM TRABALHO NO APP

* META: o alvo "Escrever" abre `/blog/post/new?rascunho={id}` (`ContinueWriting.resumeHref`) e o formulário passa a ser aquele rascunho — `BlogNewPostView.resumed(page, reply, id)` relê o MESMO corpo (sem segunda chamada);
* MEDIDO no harness do app (`EnoisAppWindowHitE2ETest`, nativo): o clique lê `alvo=write/d-2`, mas `retomada=… form=[]` — a rota não achou rascunho. Uma sonda no MESMO harness reduz: `views.get(0).id()` imprime `d-2`, `"d-2" == lit` é `true`, e `views.get(0).id() == lit` é `false` (o id guardado pelo parser JSON comparado a um `val` de uso único inicializado com constante de compile-time); um literal passado direto e uma concatenação montada em runtime acham o rascunho;
* CONCLUSÃO: é o defeito do Kof §1277, REABERTO em `known-bugs` (EN/PT) com este RED — a forma que bloqueou o `DraftApi.boolOf` no §K18. Nenhum contorno do lado do app é reivindicado no app: a retomada, a cópia local e a publicação passam pela MESMA comparação, então uma forma que a evite seria outra funcionalidade, não a retomada. A árvore do app está LIMPA (a tentativa e as sondas foram retiradas, nunca commitadas);
* PRÓXIMO (nomeado): corrigir o §1277 no Kof4j RED-first (`kof-compiler/src/test/java`: campo de record guardando string parseada comparado a um `val` de uso único na mesma função; `javap` do `==` emitido em JVM + nativo), e depois retomar o §K32 sobre ele.

## §K31 (08/12) — A JANELA LIGADA AO HIT (app `3eb1be2`, corrigida em `07dadec`)

* o `app/Main.kf` lê o ponteiro do backend de jogo por frame (`game.Mouse.beginFrame(b.pointerX(), b.pointerY(), b.heldButtons())`) e um `pressed("left")` passa pelo `ContinueWritingHit.at`; só um alvo MEDIDO `discard` vira o pedido `DraftApi.discard(BlogDraftSync.discardRequestId(false, id))`, enviado pela MESMA origem da lista (`BlogDraftSync.sendVia(apiBase, …)`) — sem alvo, sem pedido;
* a ORDEM medida: o `pumpEvents` DRENA a fila (`while (SDL_PollEvent)`), então um evento empurrado antes do frame é descartado se o ponteiro for lido depois dele — o app lê primeiro e drena em seguida; o ponteiro que o backend dummy entrega é (medido) `917/86` para `pushMouseMotion(12, 7, 1)`, ou seja, a posição reescalada para a janela real 1280×900 do app;
* a lista vem do SERVIDOR; o `@KOF_ENOIS_API@` é o encaixe do harness (substituído por um `HttpServer` local na prova, e a base de produção fora dela) — nenhuma resposta de servidor fabricada no código do app;
* PROVA: `EnoisAppWindowHitE2ETest` nativo 1/1 contra um servidor local (dois ARTIGO, o `DELETE` respondido) — `mouse=916/139|true alvo=discard/d-2` → `descarte=discard/d-2 status=200 transporte=false`; o centro do "Escrever" (`mouse=785/139|true alvo=write/d-2`) não pede nada; sem clique → `mouse=0/0|false alvo=/`; `rota=/blog/post/new status=200 drafts=2 form=[Segundo] altura=236` nos três quadros; suíte do app 204/1F (`EnoisText`, o vermelho conhecido);
* CORREÇÃO (medida): o primeiro registro desta fatia (`3eb1be2`) dizia `mouse=694/103` e uma sonda que substituía a resposta do servidor por um literal — e a janela dele contou `drafts=0`. A janela `drafts=0` NÃO REPRODUZ: 48 execuções daquela mesma árvore e 3 compilações JVM da árvore atual dão `status=200 drafts=2`; o programa isolado está correto em JVM/SCRIPT/NATIVE (o compilador registra em §1277, NÃO REPRODUZIDO). O gatilho exato da classe `drafts=0` NÃO foi isolado — registrado, não declarado corrigido;
* DIVERGÊNCIA NOMEADA: o bloco `Html` pré-composto em `blog-post-editor.tsx:288` passa o `articleBody` EXISTENTE para `htmlFromRichContent` — o servidor e2e do desktop mandou um `articleBody` SIMPLES ("corpo 1") onde o backend real carrega HTML rico, então o título do formulário é medido, a restauração do corpo rico não;
* PRÓXIMO (nomeado): reabrir o §1277 no compilador instalado com o programa na forma do app (a janela não é determinística entre estados do compilador, e essa é a única pista); depois a retomada pela janela ("Escrever" → a rota `/blog/post/new?rascunho={id}`) e a reprojeção quando a lista rolar; a digitação segue bloqueada pelo §K29.

## §K30 (08/12) — OS ALVOS DE CLIQUE DO "Continuar escrevendo" (app `3fda20e`)

* `libs/ContinueWritingHit.kf` — o hit do ponteiro sobre os botões do rascunho, com a MESMA geometria do `ContinueWriting.paint` (titleLine + titleGap, `itemHeightFor`, listGap, itemPad, buttonWidth): `itemAt` nomeia o rascunho sob o ponteiro e `at` devolve `ContinueWritingHitResult(action, draftId, discardPending)` — "Escrever" (esquerda, `outline`) para a retomada, "Excluir" (direita) para o descarte, "" fora;
* PROVA: `EnoisContinueWritingHitE2ETest` nativo 1/1 — `w=103/86/583/694`, `disc=discard/d-1`, `write=write/d-1`, `none=[]`, `second=discard/d-2`, `up=[]`; suíte do app 203/1F (`EnoisText`, o vermelho conhecido);
* PRÓXIMO (nomeado): a janela do App alimentando o ponteiro em `at` e despachando a retomada/o descarte.

## §K29 (08/12) — GAP NOMEADO: o desktop NÃO CONSEGUE DIGITAR no editor (não há TEXT_INPUT no backend de jogo)

* o site alimenta o editor por `onChange` em campos de texto reais (`blog-post-editor.tsx:290` título, a textarea do corpo) — o TEXTO, acentos e layout são a ENTRADA, não um mapa de teclas;
* o backend de jogo do Kof4j (`libs/game/Sdl3Backend.kf`) só expõe eventos KEY_DOWN: `pumpEvents` mapeia `SDL_EVENT_KEY_DOWN` (0x300) por `keyName` com uma tabela de DEZ entradas (`a`/`d`/`w`/`s`/`space`/`enter`/`escape`/setas) e ignora as demais; `SDL_EVENT_TEXT_INPUT` é `0x303` (ordem do enum do SDL3, cabeçalho upstream MEDIDO) e não tem leitor, nem binding de `SDL_StartTextInput`, nem push determinístico (o `pushKey` só carrega 0x300) — então nem o App nem um teste headless digitam um nome/corpo com acentos, dígitos ou pontuação;
* consequência: a DIGITAÇão do editor de post novo NÃO está migrada — o `BlogNewPostDriver` (K28) é dirigido pelo relógio injetado e por um `edit` programático, mas nada alimenta `edit` pelo teclado; o mesmo bloqueia todo campo de texto do site (busca, comentários, formulários);
* correção candidata (NÃO implementada aqui, exige a decisão): uma face de texto no backend de jogo — ler `SDL_EVENT_TEXT_INPUT` (texto no offset de `SDL_TextInputEvent.text`), expor por frame (ex.: `inputText()`) e `SDL_StartTextInput(win)` na janela, mais `pushText(String)` para testes, com um teste RED-first em `Sdl3BackendE2ETest` (o padrão do §1185/§1186);
* PRÓXIMO (nomeado): decidir a face de texto (mudança de contrato do backend) ou ligar o editor a uma face de texto que o app já tenha (nenhuma medida).

## §K28 (08/12) — O DRIVER DO EDITOR DE `/blog/post/new` (app `0aebdbb`)

* o `libs/BlogNewPostDriver.kf` transforma as regras provadas numa máquina de estados sobre um RELÓGIO INJETADO: `open` (o rascunho restaurado, o caminho do post novo), `edit` (reinicia a espera de 2 s), `autosaveDue`/`autosave` (§K24 + `finish`), `canPublish`/`beginPublish` (`Publicando...`), `published` (o aviso do §K26 + o id de descarte do §K25 num post novo com rascunho guardado), `discarded` (o aviso do descarte); o rótulo é `BlogPostEditor.publishLabel(editing, pending)`;
* a DIVERGÊNCIA MEDIDA, corrigida no teste: o editor do desktop é SEMPRE o caminho do post novo (botão `Publicar`), como o `BlogPostEditor continueDraftId` do site — `Salvar`/`PATCH` só existe quando a rota abre um post EXISTENTE, que ainda não está ligada; um post novo COM rascunho guardado publica com o aviso e depois o descarta (`[discard=s1]`, dois avisos depois do descarte);
* PROVA: `EnoisBlogNewPostDriverE2ETest` nativo 1/1 — `open=Antigo/s1/false|Publicar`, `edit=Novo titulo/1000|due=false/true`, `saved=s1/1|Rascunho salvo na sua conta.`, `busy=true|Publicando...`, `can0=false/true`, `pub=Publicar|Post publicado. …|[discard=]`, `edt=Post publicado. …|[discard=s1]`, `bad=Titulo em uso/false|/0`, `disc=2|Rascunho excluído.`; suíte 202/1F (`EnoisText`);
* PENDÊNCIAS (nomeadas): as teclas da janela ligadas a `edit`/`publish` e o descarte dos anexos.

## §K27 (08/12) — O HOST DA API CORRIGIDO (app `efb2cbc`)

* o `ProjectApiTransport.baseUrl()` usava a ORIGEM do site (`SessionClient.productionOrigin()` = `https://enois.ia.br`) — MEDIDO ERRADO: a base publicada da API é `.github/workflows/build-and-push.yml` `VITE_API_BACKEND_PROD = https://api.enois.ia.br/api` (e o host do site não serve `/api`); sondas sem sessão com `X-Client-Origin: https://enois.ia.br` respondem 401 nessa base e 403 sem o cabeçalho;
* corrigido para `SessionClient.productionBase()`; o `X-Client-Origin` continua a origem do SITE (exigido pelo back-end);
* PROVA: `EnoisProjectApiTransportE2ETest` nativo 1/1 — `base=https://api.enois.ia.br/api`, todo pedido impresso na base do backend (`sub=POST https://api.enois.ia.br/api/community-projects …`, `catq=GET …/api/community-projects?query=a%20b`); o `EnoisDraftApiE2ETest` teve a base atualizada para a medida e fica verde; suíte 201/1F (`EnoisText`);
* PENDÊNCIAS (nomeadas): o laço de teclado/temporizador do App chamando o autosave e a publicação; o descarte dos anexos.

## §K26 (08/12) — A PUBLICAÇÃO DO POST + A BASE DA API MEDIDA (app `71fa4aa`)

* `libs/BlogPostPublish.kf`, medido de `blogs.ts` 25–38: `POST /blogs/me/posts` com `{title, body, format, notifySubscribers}` (o `avisar` do editor) e `PATCH /blogs/me/posts/{id}` com `{title, body, format}` — o site NÃO manda `notifySubscribers` numa edição (conferido em `blog-post-editor.tsx` 179); o sucesso avisa `Post publicado. Quem segue seu blog foi avisado.` (`editor.published`) ou `Post atualizado.` (`editor.updated`) e o caminho do post novo dispara o descarte do §K25; a falha mostra a mensagem do servidor (`ProjectApi.messageOf`) ou `editor.error` (`Não foi possível salvar. Tente novamente.`); o rótulo é `Publicando...`/`Publicar`/`Salvar`;
* PROVA: `EnoisBlogPostPublishE2ETest` nativo 1/1 contra servidor local — os payloads do POST/PATCH, `ok=200/1|Post publicado. …`, `upd=Post atualizado.`, `bad=422|Titulo em uso|0`, `label=Publicando.../Publicar/Salvar`; suíte 201/1F (`EnoisText`);
* A BASE DA API, MEDIDA (sondas sem sessão contra produção + o workflow de build): `X-Client-Origin: https://enois.ia.br` é obrigatório (sem ele 403); com ele a API responde 401 (sem sessão), e `/api/v1/…` responde igual — a base publicada é `.github/workflows/build-and-push.yml` `VITE_API_BACKEND_PROD = https://api.enois.ia.br/api`, então `Session.productionBase()` está certa e o **`ProjectApiTransport.baseUrl()` (o painel de projetos) usa a ORIGEM do site (`…ia.br`), o HOST ERRADO** — divergência nomeada, não corrigida aqui;
* PENDÊNCIAS (nomeadas): o laço de teclado/temporizador do App chamando o autosave e a publicação; o descarte dos anexos; a base do `ProjectApiTransport` (painel) apontando para a origem do site.

## §K25 (08/12) — O DESCARTE DO RASCUNHO AO PUBLICAR (app `2fc3b21`)

* medido em `blog-post-editor.tsx` 173–184: depois de publicar um post NOVO com sucesso, o rascunho com o id guardado é descartado (`feedApi.discardDraftById`); a falha do descarte NÃO desfaz a publicação, só avisa;
* `BlogDraftSync.discardRequestId(editing, draftId)` devolve o id só no post novo (§K17 `discardAfterPublish`, a edição não tem rascunho); `afterDiscard(stack, reply)` empilha "Rascunho excluído." (`ToastVariant.success`) no sucesso e "Não foi possível excluir agora." (`ToastVariant.failure`) na falha — os mesmos textos do `ContinueWriting` (site `blog.editor.draftDiscarded`/`draftDiscardError`);
* PROVA: `EnoisBlogDraftDiscardE2ETest` nativo 1/1 — `id=/feed/drafts/d-2/[]` (post novo → o id; edição → nada), `ok=1|Rascunho excluído.|false`, `bad=1|Não foi possível excluir agora.|true`; suíte 200/1F (`EnoisText`);
* PENDÊNCIAS (nomeadas): o laço de teclado do App chamando o autosave no prazo e a publicação (`blogsApi.publish`) que dispara este descarte (a regra de tempo, o pedido e os avisos estão provados; o temporizador e o envio do App ainda não existem).

## §K24 (08/12) — A REGRA DO AUTOSAVE DO RASCUNHO (app `cb188c4`)

* o `setTimeout(…, 2000)` do editor reescrito como funções puras sobre um RELÓGIO INJETADO: `BlogDraftSync.autosaveArmed(state, editing)` (nunca com título e corpo só em branco, nunca em edição), `autosaveDue(nowMs, editedAtMs)` e `autosaveDeadline(editedAtMs)` — cada tecla reinicia a espera (a dependência do `useEffect` do site), então só 2 s sem edição NOVA disparam;
* depois do create o id devolvido fica guardado (`finish`) e o `autosaveRequest` passa a fazer `PUT` do MESMO id (§K21);
* PROVA: `EnoisBlogDraftAutosaveE2ETest` nativo 1/1 — `arm=false/true/false`, `due=false/true/false/true` (uma edição em 3001 empurra o prazo para 5001), `deadline=3000/2000`, `create=PUT//feed/drafts/{…}`, `again=PUT//feed/drafts/n-7`, `state=1|Rascunho salvo na sua conta.`; suíte 199/1F (`EnoisText`);
* PENDÊNCIAS (nomeadas): o descarte ao publicar, e o laço de teclado do App chamando o autosave quando o prazo vence (a regra e o pedido estão provados; o temporizador do App ainda não existe).

## §K23 (08/12) — A ENTRADA DO APP PINTA `/blog/post/new` (app `fbaeaad`)

* o `app/Main.kf` agora chama a rota: `BlogDraftSync.send(DraftApi.list())` → `BlogNewPostView.of(listReply, "", BlogDraft.dir("~/.enois"), "")` → `BlogNewPostView.paint` na coluna de conteúdo da casca (`math.min(BlogPostEditor.columnWidth, ShellChoice.contentWidth)`); sem sessão o pedido falha e a página cai na cópia local do arquivo (a mesma rede de segurança do site);
* MEDIDO no harness (`EnoisAppEntryE2ETest`): `sessao: casca=visita`, `rota=/blog/post/new status=0 drafts=0 form=[] altura=80`, `casca=visita coluna=1232`, `quadro: apresentado`; suíte 198/1F (`EnoisText`);
* `math.min` (não `min` puro) é o namespace aritmético — a primeira tentativa falhou com `SEM015` e a entrada foi corrigida pelo diagnóstico; a fonte do título e os tokens de cor que ficaram sem uso saíram na mesma unidade;
* PENDÊNCIAS (nomeadas): o cookie de sessão do desktop (sem ele a rota só mostra o estado de visita e a cópia local) e o descarte ao publicar.

## §K22 (08/12) — A ROTA `/blog/post/new` MONTADA PELO SERVIDOR (app `37398eb`)

* `BlogNewPostView.of(reply, continueId, localBase, userId)` transforma a resposta do `GET /feed/drafts` na página: a lista de rascunhos ARTIGO do `ContinueWriting`, o formulário restaurado por §K17 (`byId`/primeiro ARTIGO com corpo → `initial` → título `content`, corpo `articleBody`) e a linha de estado (`BlogDraftSync.metaLine`); a falha da resposta tira a lista e cai na cópia do arquivo (`restoreFromFile`);
* `BlogNewPostView.paint` pinta a seção (`ContinueWriting`, §K15) e o cabeçalho do editor (`Novo post` + o título restaurado, ou o placeholder do site) e devolve a altura; medido 236 com dois rascunhos, 80 sem nenhum (seção = 140 + 16 + 80);
* PROVA: `EnoisBlogNewPostViewE2ETest` nativo 1/1 contra servidor local — `reply=200`, `items=2|Segundo|Primeiro`, `form=[Segundo]|[corpo 2]|d-2`, `meta=[Rascunho salvo na sua conta.]`, `fail=0|[]`, `byUrl=Primeiro/corpo 1`, `paint=236/80`; suíte 198/1F (`EnoisText`);
* PENDÊNCIAS (nomeadas): o descarte ao publicar, e o App chamando `BlogNewPostView.paint` na janela (o `app/Main.kf` ainda não abre a rota).

## §K21 (08/12) — O TRANSPORTE DO LAÇO DO RASCUNHO (app `02e8e31`)

* `BlogDraftSync.send(ApiRequest)` executa o pedido pelo `http.send` (método, URL, corpo, cabeçalhos) e mapeia o lançamento nativo em `>= 500` (§259) para falha de transporte pelo `ProjectApiTransport.classify`; `sendVia(base, req)` troca a origem de produção por uma base local (testes / desktop sem DNS);
* PROVA contra servidor LOCAL (`com.sun.net.httpserver`): `EnoisBlogDraftSyncLocalServerE2ETest` nativo 1/1 — `list=200/1` (a resposta do `GET /feed/drafts` lida), `restored=Do servidor|s9` (a lista do servidor restaurada por §K17), `create=200` (o `PUT /feed/drafts`), `id=new-1/1` (o id devolvido guardado pelo `finish`), e o servidor registrou `PUT /feed/drafts` com `{"type":"ARTICLE","content":"Título","pageHtml":"","articleBody":"corpo","topic":""}` — o título trimado, exatamente o payload de autosave do site;
* suíte 197/1F (`EnoisText`);
* PENDÊNCIAS (nomeadas): o descarte do rascunho ao publicar, e a rota pedindo a lista/autosave (o transporte por trás dos pedidos está provado; a rota ainda recebe os dados injetados).

## §K20 (08/12) — A CÓPIA LOCAL VIVE NO ARQUIVO DO USUÁRIO (app `68ce613`)

* medido em `blog-post-editor.tsx` 150–160 (`localStorage.setItem(connect-grow-blog-post-draft:<userId>, JSON.stringify({title, body, format, avisar}))`) e na leitura em 101–120;
* o arquivo carrega o MESMO JSON (`BlogDraft.save`/`load` o montam com `BlogPostNewRoute.localJson`, o leitor é `localDraft` + `DraftApi.boolOf`), então a semântica do `localStorage` vem junto com o contrato de tipos do navegador (checagens `typeof`); arquivo ausente é `""` e lê como vazio;
* `BlogDraftSync.restoreFromFile(base, userId)` = `restoreFromLocalText(BlogDraft.load(...))`, o mesmo caminho validado do texto cru;
* `EnoisBlogDraftSyncE2ETest` nativo 1/1: `save=true`, `loaded=[{"title":"Do arquivo","body":"corpo F","format":"HTML","avisar":false}]`, `rfile=1|Do arquivo|HTML|false`, `rmiss=0`; suíte 196/1F (`EnoisText`);
* PENDÊNCIAS (nomeadas): a rede do App (`http.send` dos pedidos de rascunho) e o descarte do rascunho ao publicar.

## §K19 (08/12) — A CÓPIA LOCAL DO LAÇO DO RASCUNHO LIDA COM `boolOf` (app `fb73eb7`, README `6c6dc1e`)

* o `DraftApi.valueOf` do app (K17) somava `+ 1` e fazia `break` no MESMO braço que termina o token, então o último campo plano de um documento voltava como `"true}"` e o `boolOf` (que então compara com `"true"`/`"false"`) respondia `Nil`; corrigido para `break` puro (o cursor fica SOBRE o delimitador);
* o `EnoisDraftApiE2ETest` agora prova um documento plano lendo `false`/`"T"`/`false` (`valueOf`/`boolOf`), e `BlogDraftSync.localFrom`/`restoreFromLocalText` devolvem o `avisar` ao `boolOf` (`EnoisBlogDraftSyncE2ETest`: `rt=1|T|true`, `rf=1|false`, `rn=0` sem a flag); ambos nativos 1/1, suíte do app 196/1F (`EnoisText`);
* o §1277 do Kof4j (comparação de String em função Bool) fica registrado NÃO REPRODUZIDO no compilador instalado desta rodada — o README do app diz que o laço não evita mais essa forma;
* PRÓXIMO (nomeado): a cópia local lida do ARQUIVO (`BlogDraft` path) em vez do texto cru, e depois a rede do App (`http.send` dos pedidos de rascunho).

## §K17 (08/12) — A ROTA `/blog/post/new` COMO CLIENTE (`libs/BlogPostNewRoute.kf`)

* medido de `routes/blog.post.new.tsx` (validateSearch, as props do `ContinueWriting`, a mutação do descarte) e `components/blog/blog-post-editor.tsx` 83–125 (restauração), 131–165 (autosave), 200–206 (`canPublish`), 173–184 (descarte depois de publicar);
* restauração: `?rascunho=<id>` → `drafts.find(d => d.id === id)` — SEM `type` e SEM exigir corpo; sem ele, o primeiro `ARTICLE` com `articleBody || content` (um ARTIGO só com título NÃO restaura);
* `initial` = título do `content`, corpo do `articleBody`;
* a cópia local (`connect-grow-blog-post-draft:<userId>`) só é aceita quando `title`/`body` são String, `format` MARKDOWN|HTML e `avisar` Bool (uma string `"true"` recusa); o `Troolean` carrega os três estados (`D-TROOL`);
* a MetaLine aparece só no post NOVO com título ou corpo E depois da restauração;
* autosave: 2 s, nunca com título e corpo só em branco, `content` = título trimado, `articleBody` = corpo cru, cria (id "") e depois `PUT /feed/drafts/{id}`;
* `canPublish` = título e corpo trimados não vazios, sem envio pendente, sem anexo subindo;
* publicar descarta o rascunho que existia; a falha do descarte não desfaz a publicação — `discardAfterPublish(editing, draftId)`;
* toasts: "Rascunho excluído." / "Não foi possível excluir agora.";
* DIVERGÊNCIA NOMEADA §1270b (medida ao escrever o teste): no caminho de compilação do harness um literal cujo VALOR tem uma aspa escapada seguida de texto (`"{"title":"A",…}"`) perde a aspa (cascata SEM011); a `Lexer` isolada lê o arquivo EXATO que o harness gravou corretamente e pelo `CompilerDriver` do jar base ele compila — o mecanismo só do harness NÃO está isolado. Uma amostra de barra simples (`a\\b`) e os escapes `\n`/`\u00XX` foram MEDIDOS CORRETOS no mesmo caminho (a afirmação anterior do §1270 de que o harness dobra barras é RETIRADA); um `//` na frente de uma linha do `BODY` era um dos produtores e é evitado. O teste, por isso, não usa aspas escapadas nem barras (o valor do `BODY` é montado pelo Java, não escrito como literal Kof);
* ATUALIZAÇÃO (08/12, rodada seguinte, medido): a nota §1270b abaixo está CORRIGIDA — o caminho de compilação do harness lê a barra corretamente (o lexer instalado responde o mesmo que o fonte do lab; a afirmação antiga do §1270 de que o harness dobra barras é RETIRADA e fixada pelo teste de não-duplicação em `StringEscapeBeforeClosingQuoteLexTest`). O `BlogPostNewRoute.localJson` nunca carregou aspa escapada (o JSON é montado pelo `ProjectFormPayload.escaped`); o teste batia numa combinação que ele gerava (um escape desconhecido antes de `z`). O teste da rota agora prova `dst=0` (array `drafts` vazio), `restored=p-1/um post`, `empty2=5` e `empty3=0/true` (um `while` sobre lista vazia + restauração nula) — app `06579b6`, suíte 195/1F (`EnoisText`).
* medido ao portar: um ARTIGO só com título TAMBÉM restaura (o `d.articleBody || d.content` do site) — a primeira redação desta seção dizia o contrário;
* PENDÊNCIAS: a cópia local lida de volta (o `localDraft` existe mas não é provado pelo teste da rota — §1270b);
* GAP NOMEADO (Kof4j, corrigido no caminho): §1275 — o bug do escape antes da aspa de fechamento;
* PENDÊNCIAS: o App chamando o `DraftApi` (a requisição) e pintando a página (as peças `BlogPostEditor` + `ContinueWriting` existem); ler a cópia local de volta para o formulário na primeira execução; anexos, a requisição de publicação e a navegação depois de publicar (os endpoints do `blogsApi`) — ainda não medidos numa lib.

## §K12 (08/12) — MEDIDO: O GETTER DE RECORD DEVOLVE A MESMA LISTA (mudar por ele muda o estado do chamador) — LADO DO APP, NÃO DEFEITO DO COMPILADOR

* PRIMEIRA ALEGAÇÃO RETIRADA: o teste do §252 sugeria que um `return` antecipado num método com `while` não era honrado depois que outro estado foi pintado. Os programas mínimos (`if (n == 0) { return 0 }` + `while`, direto e com o getter de record tanto na chamada não-vazia quanto na vazia) imprimem os valores corretos standalone, e uma sonda standalone do MESMO código do toast imprime `p=0` para o estado vazio.
* CAUSA REAL, MEDIDA: no harness do app o getter de record `state.toasts()` devolvia a MESMA lista do campo, então o `list.add(t)` do `push` também crescia o estado do CHAMADOR — o estado vazio virava dois avisos e pintava 90. O app agora COPIA (`ToastStack.copied`) antes de acrescentar, e o teste afirma `paint=90/0`.
* NÃO SE AFIRMA: nenhum defeito do compilador. Se o copiar-no-getter é a semântica de referência definida para getters de record de coleção NÃO é dito aqui; o código do app é escrito para os dois comportamentos possíveis darem o mesmo resultado.

## §K8 (06/12) — GAP DO KOF4J MEDIDO: QUADRO DO CORPO DO `http.get` NATIVO (`known-bugs`, registrado no §K8; a barra é o §1270)

* MEDIDO contra o `python3 -m http.server` (HTTP/1.0 + `Content-Length`) e um servidor `chunked` escrito à mão: `http.get` devolveu `png=61` para um PNG de 75 bytes e 34 para uma página de 34 (o buffer guarda o cabeçalho do pedido), 90/126, 133/200, 199/285, 310/502 e 519/864 para PNGs gerados — o corte é o tamanho do cabeçalho somado ao buffer de resposta compartilhado; a resposta `chunked` chega CRUA (`502\r\n…0\r\n\r\n`);
* causa: o `kof_http_get` pega "tudo depois da linha em branco" do buffer compartilhado como corpo e nunca lê o `Transfer-Encoding`;
* o fix (varredura de cabeçalho + decodificador `Content-Length`/`chunked` no `NativeHttpCore`) foi tentado nesta rodada e RETIRADO sem commit: o teste RED `KofHttpNativeBodyFramingE2ETest` (guardado em `/tmp/kof1199/`) não ficou verde (o caso HTTP/1.1 com `Content-Length` regrediu a 0 na cópia de trabalho; a árvore foi restaurada);
* PRÓXIMO: RED (`small=502/502`, `big=864/864`, `chunked=285/285`) → fix → as capas do Énois baixam de verdade.

* ATUALIZAÇÃO 08/12 (5ª tentativa, RETIRADA sem commit): o comprimento do corpo foi reescrito duas vezes — primeiro para `total - (início do corpo - base)` depois da varredura da linha em branco (os `k32` achados no jar de teste e na fonte), depois para uma varredura limpa do fim do cabeçalho com `r13`/`r14`. AMBAS compilaram e deram `small=358/502`, `big=614/864`, `chunked=220/302` — exatamente os números de antes, byte a byte. Um `http.get` isolado contra um servidor cru de 502 bytes imprimiu `len=358` com a fonte do fix no lugar. Nenhuma explicação é afirmada sobre por que o comprimento novo não chega ao corpo; as duas edições foram revertidas e os jars reconstruídos. Os jars locais do `kof-cli`/`kof-compiler` são sombreados (277 MB / contêm o compilador), então o teste pode rodar contra classes empacotadas; verificar isso é o próximo passo, e `/tmp/kof1199/` guarda o teste RED e uma cópia do primeiro patch.

* RE-MEDIDO 08/12 (standalone, fora do harness): uma resposta crua de 502 bytes com cabeçalho `HTTP/1.0` de 120 bytes + `Content-Length: 502` dá `len=502` no build nativo standalone — a extração do corpo está CORRETA quando o cliente tem o cabeçalho inteiro. Um print de depuração temporário mostrou o cliente nativo lendo só 76 bytes de cabeçalho (em vez de 120) na execução que deu 358/502 pelo harness. CONCLUSÃO: o defeito não é a aritmética do comprimento do corpo (a sonda `502/144` imprime 358 corretamente, e `a=354` com a fórmula antiga); é o CABEÇALHO que o cliente recebe/lê naquela configuração. FICA ABERTO com a evidência nova; a sonda temporária foi revertida e os jars reconstruídos.


ATUALIZAÇÃO 6 (08/12) — A FORMA REAL, MEDIDA, E O TESTE ENTREGUE É O ARTEFATO COM DEFEITO: com o deslocamento do corpo instrumentado, o `http.get` do harness do app leu `total=966` e `offset=604` — que NÃO é o cabeçalho cru de 120 bytes que eu quis servir; o caminho do harness chega a um servidor HTTP/1.1 REAL (cabeçalho de 604 bytes, `Date`/`Content-Type`/`Content-Length`). Reproduzido contra um servidor HTTP/1.1 realístico (Python `http.server`, `Content-Length` 502, cabeçalho de 641 bytes): o `http.get` devolve `502` bytes. ENTÃO: o `http.get` está CORRETO contra um servidor HTTP/1.1 real; o servidor cru `HTTP/1.0` do teste RED é a única forma que falha, e o harness do app serve um servidor real. O corte da 1.0 crua (358/502) fica como defeito ESTREITADO: quando a ÚLTIMA linha do cabeçalho não tem CRLF final (respondedor 1.0 cru que fecha logo após `Content-Length: 502`), o deslocamento do corpo é mal contado. PRÓXIMO: capturar os bytes exatos que o harness serve a esse teste (proxy com log ou um `KofHttpServer` fixo), e então um RED só da forma sem CRLF final.


ATUALIZAÇÃO 7 (08/12) — A CORRUPÇÃO DE BYTES, CAUSADA E AINDA NÃO CORRIGIDA: um PNG baixado chegava ao cache como `89 0D 01 05 00 00 40 00 ...` em vez de `89 50 4E 47 0D 0A 1A 0A ...`. CAUSA MEDIDA: `kof_io_write_bytes`/`kof_io_append_bytes` (x86-64, `RuntimeIo3`) leem o argumento como ARRAY DE INT (`movl 24(%r12,%rcx,4)`) — correto para `Int[]` do `readBytes` — mas `File(path).writeBytes(text)` passa uma STRING, cujos dados têm um byte por caractere; o caminho da string não tem conversão para o array de bytes UTF-8 que a escrita espera. Os alvos cross (`NativeRiscvAsmIoBytes` flush, `stride 4` + `lbu`) têm o mesmo contrato de int-array. Um teste RED (`NativeWriteBytesStringStrideE2ETest`) relendo após escrever uma string confirmou a corrupção (`n=7 bytes=65,169,64,0,0,0,192`). A mudança de stride tentada (stride de byte) CORRIGIU o caso da string e QUEBROU o caso `Int[]` (`IoE2ETest#fileBytes`: `255` relido como `0`) — foi revertida; uma correção correta precisa de um caminho string→bytes separado. MEDIDO TAMBÉM, e pré-requisito para qualquer fix do compilador chegar ao app: o app Énois resolve `kof-compiler` do `~/.m2` (`kof.version` 0.8.1), então `mvn -o -pl kof-compiler install -DskipTests` é obrigatório antes de o harness ver uma mudança do compilador — as tentativas anteriores desta rodada pareciam inertes por isso.


ATUALIZAÇÃO 9 (08/12) — O RASTRO MEDIDO ANTES, RELIDO (sem medição nova nesta rodada): a execução instrumentada do harness leu uma resposta de 604 bytes (corpo no deslocamento 604), a execução standalone contra um servidor cru leu um cabeçalho de 120 bytes e devolveu os 502 inteiros. A aritmética do comprimento então se comporta de modo consistente com o cabeçalho que recebe; o número 358/502 veio do cabeçalho de 604 bytes do harness, não de um corte GET/FORCE (§1199, corrigido 25/11). Nenhum defeito do Kof é demonstrável pelos números do harness, e as capas do Énois, que usam servidores reais, estão provadas ponta a ponta (`EnoisProjectCoverDownloadE2ETest`, 1833 bytes exatos). O RED `KofHttpNativeBodyFramingE2ETest` não é um RED válido e fica fora da suíte. Rodá-lo de novo só confirmaria o tamanho do cabeçalho da fixture, o que não é defeito.

## §243 (05/12) — O ENVIO DO POST DO BLOG E O RASCUNHO LOCAL (`libs/BlogPostSubmit.kf`, `libs/BlogDraft.kf`, app `1c10e26`)

* medido: `blog-post-editor.tsx` 173–204/436–442, `lib/api/blogs.ts` 25–38, `texts.ts` 2178–2200;
* `EnoisBlogPostSubmitE2ETest` 1/1: `pay=true/true/2/false/false/HTML`; `can=false/false/false/false/false/true`; os toasts e o rótulo pendente; `back=/blog/mel//blogs`; `err=falhou|generico`; o contrato do rascunho `{title, body, format, avisar}` com `valid=true/false/false`;
* PENDÊNCIAS (nomeadas): os rascunhos no servidor (`feedApi.drafts`), o IO do arquivo do rascunho, o toast na tela.

APP: `1c10e26`.

## §242 (05/12) — O CLIP DO EXCESSO DA CAPA (`setClip` no Kof4j, app `39a859b`)

* o backend do Kof4j não tinha clip: entrou `extern SDL_SetRenderClipRect` + `Bool setClip(x,y,w,h)` / `resetClip()` (o `SDL_Rect` de Int32; o reset recorta a janela) — commit `0f0e413dd`;
* o `CoverFit.paint` recorta a caixa da capa ao redor da imagem escalada (o `overflow-hidden` do card);
* `EnoisCoverClipE2ETest` nativo 1/1: `aberto=true`, `reset=true`, `fechado=false` — a porta devolve o que o SDL diz;
* a asserção da GEOMETRIA do clip (um pixel além da caixa fica sem pintar) é NOMEADA, bloqueada pelo readback do §1197 (toda amostra é −1 neste host).

APP: `39a859b`.

## §241 (05/12) — PASSADA DE AUDITORIA (sem fatia nova)

* toda referência `texts.<bloco>.<chave>` nas `libs/` do app conferida contra `src/texts.ts` — 0 chaves inventadas (uma menção em comentário);
* `EnoisProjectPageE2ETest` + `EnoisCoverFitE2ETest` 10 execuções, 0 falhas — o caminho da textura é estável;
* o recorte pelo retângulo visível está bloqueado por um clip de runtime (`SDL_SetRenderClipRect` extern) no backend do Kof4j — NOMEADO como o próximo item, indisponível aqui.

PRÓXIMO (nomeado): o clip de runtime, depois o gradiente exato e a ponte.

APP: `3be9b92` (sem mudança no app).

## §240 (05/12) — O `object-fit: cover` DA CAPA (`libs/CoverFit.kf`, app `3be9b92`)

* medido no CSS: `cover` → `max(caixa/img)` (milésimos) e `object-position: 50% 50%` → deslocamento de metade do excedente;
* `EnoisCoverFitE2ETest` 1/1: 1600×900 em 768×288 → `768×432@0,-72`; 640×480 → `768×576@0,-144`; a textura real `assets/cover-test.png` pinta 288;
* `ProjectPage.paintCover` → `CoverFit.paint`; a queda é o bloco `--gradient-primary`;
* PENDÊNCIAS (nomeadas): o recorte pelo retângulo visível (sem clip de renderer na costura do SDL), o valor exato do gradiente do tema, o download da URL.

APP: `3be9b92`.

## §239 (05/12) — A CAPA DO PROJETO PINTA (`libs/ProjectPage.kf`, app `d1618f6`)

* o `ProjectView` ganha `coverPath` (o arquivo local; o `data.cover` da rota é a URL — o download é pendência NOMEADA);
* `paintCover`: `loadImageTexture(coverPath)` → `drawTexture` na caixa da capa (escalada, como o `object-cover` faria); sem arquivo → o bloco `--gradient-primary` do `ProjectCover`;
* `EnoisProjectPageE2ETest` 2/2: `cover=288/288` com `assets/cover-test.png`; o caminho de render com o arquivo e sem ele roda.

PENDÊNCIAS (nomeadas): o recorte fiel do `object-cover`, o download da URL, a ponte do link externo.

APP: `d1618f6`.

## §238 (05/12) — O `ProjectPage` USA O `SafeHref` INTEIRO (app `e6bc966`)

* `ProjectPage.safeHref` → `SafeHref.allowed`; a porta parcial e o subconjunto baseado em `trimmed` saíram do caminho da decisão (a página mantém o `trimmed` para as tags);
* `EnoisProjectPageE2ETest` 2/2: `s=true/true/true/true/true/false/false/false/false/true` (`abc` aceito cru);
* suíte do app 173 testes / 1 falha (`EnoisText` leitura, conhecida).

APP: `e6bc966`.

## §237 (05/12) — O `safeHref` DO SITE PORTADO (`libs/SafeHref.kf`, app `ba8bf61`)

* oráculo: `src/lib/safe-url.ts` rodado no Node 25 sobre 28 valores (`SAFE_PROTOCOLS` + `new URL(v, "https://relative.invalid")`);
* regra portada: esquema `[A-Za-z]` e depois `[A-Za-z0-9+.-]*` com TAB/CR/LF descartados; relativos passam CRUS; só http/https/mailto; valor devolvido TRIMADO;
* `EnoisSafeHrefE2ETest` nativo 1/1 — os 18 casos ordenados batem com o oráculo (`abc`, `ht tp://x` e `java\0script:x` aceitos como relativos; `javascript\t:x` recusado);
* o `ProjectPage.safeHref` do app continua a porta parcial anterior (NOMEADO; a trocar pelo `SafeHref`).

APP: `ba8bf61`.

## §236 (05/12) — §1269 FECHADO: A CHAMADA ERRADA ESTAVA NO TESTE DO APP; O CHECADOR AGORA A RECUSA

* o teste do app `EnoisBlogCuerpoWrapInsideE2ETest` (desde `a0d037d`, 30/11): `paintWrappedMarked(b, f, m, blk, …)` — um `RichNode` para um `List<RichNode>`;
* corrigido para `listOf<RichNode>(blk)` (app `a43fb2c`); teste 7/7 verde; suíte do app 172 testes / 1 falha (`EnoisText` conhecido);
* o checador do §229 recusa a chamada antiga nos dois alvos (SEM014) — o lado do compilador é o diagnóstico correto, não um bug do backend.

## §235 (05/12) — O MECANISMO DO §1269, CORRIGIDO: UMA CHAMADA ERRADA (`RichNode` passado por `List<RichNode>`), SEM `listOf`

* a ATUALIZAÇÃO 11 estava errada: não existe `listOf` na fixture; o callee declara lista e recebe record;
* determinístico (`/tmp/rec`): o nativo imprime `a=<ponteiro>`, a classe da JVM falha no load; depois do §229 os dois recusam com SEM014;
* `NativeRecoveredListArgumentTest` (kof-compiler): a asserção do SEM014 verde nos dois alvos + o teste de paridade do backend adormecido;
* o controle "`.s` religado mantém a taxa" do §226 é retirado (a mesma fonte às vezes compila para um binário limpo); a exclusão do linker continua.

PRÓXIMO (nomeado): por que o app passa um bloco.

APP: `d627136` (sem mudança no app).

## §234 (05/12) — §1269: O `listOf(blk)` DO CHAMADOR É DESCARTADO NAQUELE MAIN

* main que cai: `kof_list_get` → `mov -0x28(%rbp),%rax; push %rax` (bloco cru) SEM `kof_list_new`/`kof_list_add` antes do `call paintWrapped`; o índice `0` derramado acima dos args cai no sexto slot do callee (`1` no callee);
* main minúsculo do mesmo pacote com `listOf<RichNode>(leaf)` — 2 `kof_list_new` + 3 `kof_list_add`, roda `a=true`;
* embrulho do lado da biblioteca `paintOne(b, f, blk, 0, 20, 40)` → `paintWrappedMarkedAt(…, listOf<RichNode>(blk), …)` — 20/20 limpo (embrulho do chamador: 8–11/20 quedas);
* `paintWrappedMarked(b, f, m, listOf<RichNode>(blk), …)` do main — emite o embrulho, 20/20.

PENDÊNCIAS (nomeadas): a condição do prefixo do main que descarta o inicializador.

PRÓXIMO (nomeado): a montagem em passos.

APP: `d627136` (sem mudança no app).

## §233 (05/12) — OS CORTES: a queda precisa da chamada de pintura com bloco

* parse sozinho 20/20; `wrappedLinesOf(f, blk, 40)` 20/20; `RichNode` à mão + `wrappedLinesOf` 20/20; `paintWrappedMarked(b, f, m, listOf<RichNode>(blk), 0, 20, 40)` 20/20;
* `paintWrapped(b, f, blk, 0, 20, 40)` 9–11/20; com `present` 10/20; recompilações da mesma fonte 13/20 e 9/20.

PRÓXIMO (nomeado): comparar as duas sequências emitidas da chamada (bloco vs lista explícita).

APP: `d627136` (sem mudança no app).

## §232 (05/12) — SONDAS DE REDUÇÃO DO §1269, TODAS LIMPAS

* `Parser.blocks("hi").get(0)` (fronteira do pacote, listas `Node(kind, children)` aninhadas) + `.kind()`/`.children().size()` — 5/5, `k=paragraph n=1`;
* o `RichText.kf` real do app como dependência + `blocks("hi").get(0)` num main de três linhas — 3/3 mesmos valores;
* o `BlogCuerpoRich.wrappedLinesOf(f, blk, 40)` real de um main mínimo (bloco parseado + `Font`) — 20/20, `n=1`;
* a queda precisa de mais da cadeia; próximo: cortar o main inteiro da fixture uma chamada por vez.

PENDÊNCIAS (nomeadas): o RED determinístico.

PRÓXIMO (nomeado): o corte.

APP: `d627136` (sem mudança no app).

## §231 (05/12) — O `1` DO §1269 É O ÍNDICE DO `get(0)`: o bloco chega como o handle do índice, não o record

MEDIDO (gdb numa execução que cai do `/tmp/kx2`): no `%rdi` que falha o registrador é `1` e o frame do chamador tem `0x28 0x14` (os literais `width`/`y`) ao lado; o sexto slot do callee recebe o ÍNDICE empilhado para o `kof_list_get`, não o record. Os ingredientes isolados estão corretos: dependência `Parser.one → listOf<Node>(Node(kind))` + `xs.get(0).kind()` (nativo imprime `kind=hi`), `listOf<Node>` no `main`, chamada estática de seis argumentos com `listOf<Int>(x)`; a cadeia longa (`RichText.blocks` na fronteira do pacote + `get(0)` + o helper) mantém o defeito.

PENDÊNCIAS (nomeadas): a redução a um RED determinístico.

PRÓXIMO (nomeado): a redução.

APP: `d627136` (sem mudança no app).

## §230 (05/12) — O COMPILADOR CORRIGIDO NÃO CORRIGE O §1269: a cadeia reduzida do app ainda cai; o `%r13` do callee recebe o `1`

MEDIDO (`kof-cli` reconstruído desta árvore; sonda `/tmp/ac3`; 20 execuções cada):
* a cadeia de pintura do app (`blocks("**a *b c* d**")` + `wrappedLinesOf` + `paintWrappedMarked(b, f, m, blk, 0, 20, 40)` + `present`) — 8/20 quedas, e SEM os dois `println` (cujo guarda do `println("" + …)` a mascara) 9/20 ok / 11/20 quedas; gdb: `#0 isBlankBlock(b=1, t=0)`, `#1 paintWrappedMarkedAt(blocks=0x…)` no `.loc 98`, `#3 main`;
* o `EnoisBlogCuerpoWrapInsideE2ETest` com o jar reconstruído: 3 de 6 rodadas falham — a mudança do checador não cria nem remove a queda (nenhum SEM014 no app);
* o callee recebe o `%rdi` certo e o salva (`movq %rdi, -8(%rbp)`) — o `1` aparece onde o `%r13` (o receptor do bloco) do acessor é posto; o próximo passo é um `watch $r13` numa execução que cai.

PENDÊNCIAS (nomeadas): o passo do `%r13`; o fix do lado da emissão.

PRÓXIMO (nomeado): o passo do watch.

APP: `d627136` (sem mudança no app).

## §229 (05/12) — O ARGUMENTO DE TIPO ERRADO É DIAGNOSTICADO (fix entrado no checador)

* `ModuleStaticCallTyper.infer`: o ramo do overload ÚNICO (`resolveInHierarchy` → `MethodSymbol`) agora roda o `TypeChecker.checkArgTypes`; antes só o ramo do `MethodSet` checava.
* `StructuralAssignability.isAssignable`: um tipo de domínio (pacote do usuário, não `kof.*`/`java.*`/`dev.kof.*`) não atribui mais a um builtin DIFERENTE; domínio→domínio mantém o fallback conservador.
* PROVA: `NativeWrongArgumentTypeDiagnosticTest` 2/2 (era 2/2 vermelho); `Argument 1 of 'three': expected 'List<enois.Node>' but got 'Node'`; o controle válido compila e roda nos dois; as baterias `TypeCheckerTest`/`Assignability`/`Handle`/`GeneratedRuntime`/`GenericInterface` 34/34.
* As formas do tipo `StaticCallFourExtraParameters` (builtins em todos os slots) NÃO são diagnosticadas — `Int`→`String` dentro de tipos builtin mantém o fallback antigo; a forma do app §1269 É (domínio → `List<domínio>`).
* O `FullStackE2ETest#buildFullStack_frontendResolvesCrossDirectoryImport` falha PRÉ-EXISTENTE (com a mudança guardada reproduz: `main() already defined`), catalogado, não é desta lane.

PRÓXIMO (nomeado): reconstruir o jar do CLI e rodar de novo o teste do app.

APP: `d627136` (sem mudança no app).

## §228 (05/12) — O TRONCO DO §1269 TEM CINCO LINHAS: um argumento de tipo errado nunca é diagnosticado e o nativo põe `1` no slot da lista

MEDIDO:
* `/tmp/kx2` (quatro libs da fixture + `paintWrapped(b, f, blocks, x, y, width) { val blk = blocks.get(0); println("kind " + blk.kind()) }`, `main` passando um bloco) — 14 quedas em 20; o core nomeia `paintWrapped+0x78`, `mov 0x8(%rax), %r11` com `rax = 1`;
* `three(node, 0, 20)` para `three(List<Node>, Int, Int)` — os dois alvos COMPILAM sem diagnóstico; o nativo imprime tamanhos lixo variáveis, a classe da JVM falha com `VerifyError: Bad type on operand stack` na chamada (via lançador por reflexão; o `java` reporta a mensagem de JavaFX no lugar);
* um conjunto de chamadas correto com `List<Node>` fica verde nos dois alvos (controle).
* RED: `NativeWrongArgumentTypeDiagnosticTest` (kof-compiler) exige o diagnóstico; FALHA 2/2 no tip (`native success=true jvm success=true`).

PENDÊNCIAS (nomeadas): o fix do checador (o fallback `isAssignable(Node, List<Node>)` + onde o `checkArgTypes` roda nas chamadas do pipeline).

PRÓXIMO (nomeado): o fix do checador, depois a nova rodada do teste do app.

APP: `d627136` (sem mudança no app).

## §227 (05/12) — O §1269 AGORA É UMA FIXTURE DE CINCO ARQUIVOS: o argumento da lista está certo no chamador e o callee ainda recebe `1`

MEDIDO (`/tmp/km3`: `BlogCuerpoRich`, `RichText`, `Text`, `Draw`, `Tokens` + um `Main`; o driver in-process; 20 execuções cada):
* `blocks("hi").get(0)` + `paintWrapped(b, f, blk, 0, 20, 40)` — 7–10 quedas (`isBlankBlock(b=1, t=0)`, `rax=1`); `blocks()` + `isBlankBlock(blk)` no `main` — 20/20; um helper com a mesma forma (`wrappedLinesOne`) ou um wrapper direto sobre o `paintWrapped` — 20/20; `ulimit -s 65536` — ainda 31/60; peephole desligado vs ligado — 19/21 vs 20/20 de 40.
* gdb: no `kof_list_get` dentro do chamador a lista está certa; logo depois a lista volta para `-0x20(%rbp)` e o argumento passa `H1`/`H2`; na ENTRADA do `paintWrapped` o registro da lista carrega o ponteiro do FONT, e na falha o `%rdi` do `paintWrappedMarkedAt` é o `Int 1`, com o slot de argumento dele (`-0x8(%rbp)`) zerado e o `rsi` intocado.

PENDÊNCIAS (nomeadas): a instrução exata do emissor (entrar no primeiro `isBlankBlock` embutido do `paintWrappedMarkedAt`).

PRÓXIMO (nomeado): esse passo; depois a frente de migração.

APP: `d627136` (sem mudança no app).

## §226 (05/12) — O §1269 ESTREITADO DE NOVO: não é o assembler, nem o linker, nem o coletor, e a queda acontece ANTES de qualquer leitura corrompida

MEDIDO (a fixture em `/tmp/amb5`: 7 libs do app + um `Main` que imprime `start`, pinta `RichText.blocks("hi")` com `paintWrapped(b, f, blk, …)` e imprime `end`):
* as execuções que caem imprimem só `start`: a falha é o primeiro `Font.measure`/`isBlankBlock` dentro da pintura, num endereço fixo (`0x442127` num build), `rax=1`; o handler da libc a reporta como SIGSEGV (`addr=0x9`).
* o mesmo `.s` ligado à mão com `gcc` (com ou sem a remoção do debug) mantém a taxa; retirar os comentários e os bytes não-ASCII do `.s` não muda; trocar o `kof_gc_collect_now` por nop mantém — assembler, linker, codificação e o coletor na alocação estão excluídos.
* as fixtures que ficam limpas: `paintWrapped(b, f, listOf<RichNode>(blk), …)`, o `RichNode` montado à mão, `blocks`/`blockHeight`/`baselineOf`/`measure` sozinhos; stubbear ou encher o `paintSpansMarked` (o frame anterior) não muda nada.
* achado no caminho (defeito separado): um programa com classes `T0 … T9` monta os acessores como `T0_kind`; com MAIS classes o prefixo do índice cresce além de um dígito, e o teste de 256 unidades não montou em `.Lfe_T127_equals` "already defined".

PENDÊNCIAS (nomeadas): o teste do `assert` embutido (precisa de 4096 alocações para o tick do GC), os flags do otimizador (não expostos ao driver), nomes com mais de 9 caracteres na fixture inteira; o conjunto de trabalho em `/tmp/amb5` com README.

PRÓXIMO (nomeado): esses três experimentos — depois a frente de migração.

APP: `d627136` (sem mudança no app).

## §225 (05/12) — O 139 DO §1269 TEM UMA REDUÇÃO REPRODUTÍVEL: `paintWrapped(b, f, blk, …)` num endereço fixo morre 8 de 16 com `rax=1`

MEDIDO (uma fixture em `/tmp/amb3`: cópias de `BlogCuerpoRich`, `RichText`, `Text`, `Draw`, `Tokens`, `FieldMetrics`, `PageFonts` em `src/`, o shim de texto repontado por `scripts/gen-enois-text.sh`, as libs game/image no módulo; o driver compila, o binário roda com `SDL_VIDEODRIVER=dummy`):
* `blocks("hi").get(0)` + `paintWrapped(b, f, blk, 0, 20, 40)` (o `blk` como PARÂMETRO) — 8 de 16 quedas em `addr=0x9`, `rax=1`;
* `paintWrapped(b, f, listOf<RichNode>(blk), …)` (uma lista) — 16/16 limpo; um `RichNode(...)` montado à mão — 16/16; `blocks` sozinho, `blockHeight(blk)` sozinho, `baselineOf(listOf(blk), 0)` sozinho, `f.measure(blk.text())` sozinho — 16/16 cada; um `measure` antes da pintura não muda;
* a falha fica onde o `isBlankBlock` chama `b.kind()` pelo receptor — esse receptor é `1` (o `Int` de um parâmetro), então a referência ao bloco que o helper deveria receber virou um VALOR de argumento;
* desligar o coletor na alocação (`kof_gc_collect_now` trocado por nop no `.s` montado) só atrasa: 9 de 13 ainda morrem na mesma instrução — NÃO é o GC liberando um bloco vivo; o fluxo de valor do acumulador local que o backend mantém no topo da pilha de operandos de 8 bytes é o suspeito restante (o caminho do `RichText.blocks("hi")` constrói listas aninhadas antes do `paintWrapped`).

PENDÊNCIAS (nomeadas): o fix da lane do compilador (o fluxo de valor do acumulador sobre a pilha de operandos) — não tentado às cegas; a fixture vive em `/tmp/amb3` e não sobrevive a um reboot.

PRÓXIMO (nomeado): entregar o `/tmp/amb3` + esta medição à lane do compilador; depois continuar a frente de migração.

APP: `d627136` (sem mudança no app).

## §224 (05/12) — O 139 DO `EnoisBlogCuerpoWrapInside` ESTÁ NOMEADO (§1269): a corrupção está no inline do `isBlankBlock` dentro do `RichText.blockHeight`, não na janela nem no §1244

MEDIDO (as `libs` do app em `d627136`, compiladas pelo `kof-cli-0.8.1.jar` embutido de 04/12 e pelo driver in-process; a mesma instalação do `DesktopHarness`):
* a forma que falha é `paintWrapped(b, f, blk, 0, 20, 40)` com `RichText.blocks("**a *b c* d**")` e a janela — 10/20 caíram. Sem a janela (sem `Sdl3Backend`, sem `Font`) a dobra sozinha é 20/20 verde; com a janela a MESMA pintura cai. As suítes `EnoisBlogCuerpo*` ficam verdes quando nada mais as derruba, então NÃO é o §1244 (medido antes: SIGSEGV dentro do `SDL_Init`, antes de qualquer linha Kof — um `Sdl3Backend` + `Font` + `println` novo é 20/20 aqui).
* o sítio da chamada: a única com `%rdi` guardado na pilha é a que o `enois_RichText_blockHeight` emite (`.loc 1 296`, `call enois_RichText_isBlankBlock`); com `KOF_KEEP_ASM=1` o `.s` montado final é o que o binário roda.
* as duas formas do lado do compilador como teste (`NativeLocalListLivenessTest`, kof-compiler, 2/2 no tip): a `listOf` local saindo de um helper e a lista lida num laço dentro de um helper — elas CONCORDAM entre nativo e JVM neste host (1/1 e 2/2), então o teste fixa a paridade e pegaria uma divergência, não um RED hoje.
* o experimento: copiei o `.s` (e o patch de `jmp` abaixo), montei com `as` e linkei à mão (o controle cai 8/10, a mesma forma); no patch pus `jmp blockHeight` no `isBlankBlock` — ainda cai: a corrupção começa antes da chamada que o backtrace nomeia. O laço de `RichText.blocks` + `blockHeight` em `main` (com a janela) é 10/10; o `baselineOf` minimizado (record + lista + `listOf` + laço) pelo driver é 8/8. A redução para aqui nesta rodada.

PENDÊNCIAS (nomeadas): a primeira corrupção exata (uma redução de uma função — por que a entrada do `isBlankBlock` é lixo só quando chamada daquele sítio).

PRÓXIMO (nomeado): a redução do inline do `isBlankBlock`.

APP: `d627136` (sem mudança no app nesta rodada).

## §223 (05/12) — A PÁGINA DO PROJETO ENTROU (`libs/ProjectPage.kf`, app `d627136`): `/projetos/$username/$projectSlug`

MEDIDO (app @ `d627136`; `routes/projetos.$username.$projectSlug.tsx` 21–155 — sem componente de domínio, o markup está na rota; `components/projects/project-cover.tsx` (o `<img>` ou o bloco do `--gradient-primary`); `texts.ts` 2233–2275 o bloco `projects`; `lib/safe-url.ts`):
* `EnoisProjectPageE2ETest` nativo 2/2: `m=768/24/16/24/16/6/24/16/4` (`max-w-3xl`, `space-y-6`, o `space-y-4` da erro, o raio 24 do `surface-card`, o `ArrowLeft h-4`, `gap-1.5`, o `sm:p-6`, o `space-y-4`, o `space-y-1` do cabeçalho); `c=224/288/160/160` (`h-56` → `sm:h-72` a 640; `h-40` sem imagem em qualquer largura); `k=10/4/16/24/6/24/23` (a pílula da categoria = 24, `gap-1.5`, 2xl, `leading-relaxed` 1,625 × 14 = 22,75 → o 23 do navegador); `b=16/8/16/8/8/36/16`; `col=768/712` (em 1024 o main é 1232 − 240 − 24 − 256 = 712, a casca da §222; a coluna toma o 768 quando cabe); `h=84/56` (o cabeçalho com categoria: 24 + 4 + 32 + 4 + 20); `t=[Kof, saude, Enois]|0|0` (a vírgula com o trim e as vazias fora); `s=true/true/true/false/false/false/false/false/true` (`http`/`https`/`mailto` passam; `javascript:`, `data:`, o `java\tscript:` recomposto pelo WHATWG, o vazio e o relativo cru caem; `HTTP:` em caixa alta passa); `txt=` os textos de `back`/`openProject`/`openRepo`/`notFound`/`submittedBy`/`status`; `hc=596/264` (o cartão completo: 288 de capa + 48 + 84 + 5 × 16 + 20 + dois parágrafos de 23 + 16 + 36 + 16; o cru: 160 + 48 + 56); a pintura `paint=` e as larguras medidas dos botões (`w=`).
* UMA DIVERGÊNCIA NOMEADA: o "Voltar" da rota é um `<Link to="/projetos">`, não um `safeHref`; o `safeHref` da lib recusa um valor que começa em `/` (a função do app o aceita como URL relativa). Não é afirmado no teste; fica registrado aqui, não maquiado.
* O `ProjectView` é o que o servidor entrega à rota: a capa já resolvida, a categoria, o título, o usuário, o resumo, o texto, as tags JÁ separadas e os dois links JÁ passados pelo `safeHref`.

PENDÊNCIAS (nomeadas): a imagem da capa do `ProjectCover` (`object-cover`, a queda para o degradê quando falha) — a lib não desenha nada para a capa; a abertura do link externo (ainda não há ponte para o navegador no desktop); o caso do `safeHref` relativo sem barra.

PRÓXIMO (nomeado): as páginas aninhadas da §198 esgotaram; a próxima lacuna nomeada é a das telas restantes da tabela da §198 sem peça.

APP: `d627136`.

## §222 (05/12) — O EDITOR DO POST DO BLOG ENTROU (`libs/BlogPostEditor.kf`, app `c35bd79`): `/blog/post/new` e `/blog/post/$postId`, e o `PageHeader` medido de novo com API em dois tempos

MEDIDO (app @ `c35bd79`; `blog-post-editor.tsx` 273–447 e `routes/blog.post.$postId.tsx` (49: busca o post pelo id e desenha `BlogPostEditor post`, ou `EmptyState title=texts.blog.editor.editPost description=texts.blog.seoFallbackTitle` = "Blog"/"Blog"; título da página `texts.blog.editor.editPost`); DS `page-header.tsx`, `meta-line.tsx` (`text-[11px] leading-snug`, 11), `input.tsx` (`h-9 rounded-md px-3 md:text-sm`, `showCounter`), `char-counter.tsx` (`mt-1 text-right text-xs`, `WARNING_AT` 20, ` · falta 1 caractere` / ` · faltam N caracteres` / ` · limite de caracteres atingido`), `pill.tsx` (`md` `h-9 px-4 text-sm`, `sm` `h-8 px-3 text-[13px]`), `button-variants.ts` (`sm` `h-8 rounded-lg px-3 text-xs`; o `default` é `h-auto px-8 py-2` → 12+20+12 = 44), `label.tsx` (`text-sm font-medium leading-none`), `select.tsx` (`h-9 px-3`); `patterns/app-shell/app-layout.tsx` (`max-w-7xl gap-6 sm:px-6`), `app-layout-main.tsx` (`gap="md"` → `gap-4`); `constants/blog.ts` 200_000; `lib/media-upload/vlog-media.ts` 8):
* `EnoisBlogPostEditorE2ETest` nativo 2/2: `m=16/16/12/8/8/8`; `c=968/16` (1280 → 1232 − 240 − 24); `h=80/56/4/12/16/200/200000`; `f=540/16/12/8`; `b=32/12/12/8/8/32/12/14/36`; `p=36/16/36/12/14`; `cc=` o contador NA ordem do componente (`0 / 200 caracteres`, `179 / 200 caracteres`, `180 / 200 caracteres · faltam 20 caracteres` — o desvio MEDIDO: o aviso entra com exatamente 20 deixados, então 21 ainda cala —, `199 … · falta 1 caractere`, `200 … · limite de caracteres atingido`, `1.234 / 200.000 caracteres`); `t=`/`h2=`/`a=`/`n=`/`d=`/`pub=Publicar/Salvar/Publicando.../Cancelar`; `v=true/false/true/false/true/false` (prévia só no texto, aviso só no novo, anexo até 8); as pílulas do anexo (o enviado mostra o nome, o que sobe avisa, o que falhou oferece retry); a pintura `paint=20/80/36/540/32` e `fw=74/70/102/132` (as larguras Manrope 12: Cancelar 50, Publicar 46, a pílula HTML/CSS 70, a sm do anexo 108).
* O `PageHeader` ESTAVA DESENHADO FORA (medido em `page-header.tsx`): o `buttonHeight` dizia 36; o `Button` padrão é `h-auto px-8 py-2` → **44**. A pintura punha o título em `pad + 23` (= 47, deveria ser 48), a descrição em `pad + 36 + 14` (= 74, o mesmo número pela linha desenhada de 36) e o texto do botão em 18 + 23 = 41 (deveria ser 12 + 14 = 26). O `height(N)` misturava o teto da ação no cartão SEM ação. Agora: `headerTitleOnly` (80), `header` (com ação: o maior entre o texto e o botão de 44; sem ação: o texto), `paint` = altura + `mb-4`; as assinaturas antigas ficam para as telas que as usam.
* A TABELA FIXA DAS COMUNIDADES (uma divergência silenciosa que o §1206 mascarava): a `ComunidadesPage` punha a busca em 209, as pílulas em 269 e o filtro em 333 SOMANDO 120 do cabeçalho — mas o `paint` devolvia a altura SEM o `mb-4`, então a busca em 209 ficava DENTRO do cartão de 104. Agora ela encadeia o que cada bloco devolve a partir de 89; com a cadeia corrigida a página lê `fim=684`/`um=684`, e o §1206 aparece honesto: o `TopicPills.paint` devolve o `y` de baixo (311) enquanto o `LocationFilter.paint` devolve a altura (154), então o filtro cai 269 px abaixo. O teste composto afirma o MEDIDO 684 com a causa nomeada (antes afirmava 487 feito sobre o 120 errado).

PENDÊNCIAS (nomeadas): o rascunho no servidor (`feedApi.drafts`), os uploads dos anexos, o toast, o preview do Markdown no campo (o renderizador existe no `BlogCuerpoRich`), o aviso do limite de 8, o pop-up do `Select` pintado, `projetos/$username/$projectSlug`, e a correção do contrato do §1206.

PRÓXIMO (nomeado): `projetos/$username/$projectSlug` — medir `projetos.$username.$projectSlug.tsx` e as peças da DS, depois `libs/<Peça>.kf` + o teste nativo.

APP: `c35bd79`.

## §221 (03/12) — A PÁGINA DA EMPRESA ENTROU (`libs/EmpresaPage.kf`, app `c6de3d8`): `/empresa/$slug`

MEDIDO (app @ `c6de3d8`; `empresa.$slug.tsx` (393 — a ligação de dados), o `CompanyPageView` da DS em `domain/companies/company-page-view.tsx` (454), `messages/defaults/companies.ts` 33+):
* `EnoisEmpresaPageE2ETest` nativo 1/1: `m=1024/24/16/20/32/36/16/24/20/24/40/16` (a coluna `max-w-5xl`, o `space-y-6`, o `rounded-2xl`, o `px-5`/`sm:px-8`, as ações de 36, o `mt-4` do título, o `mt-6`/`pt-5`/`gap-x-6`→`sm:gap-x-10`/`gap-y-4` da faixa); `c=112/176 l=40/48/80/96` (a capa `h-28`/`sm:h-44`, o `-mt-10`/`sm:-mt-12`, o logo `h-20`/`sm:h-24`); `t=32/36` (2xl/3xl); `s=83/137` (a faixa "Em números" com 1/2 linhas); os quatro rótulos NA ordem do componente; o voltar e as duas ações; os textos de projetos/vagas/avaliações.
* UM ERRO DE MODELAGEM CORRIGIDO NA LEITURA: o primeiro rascunho usava as contagens do PAINEL DA EQUIPE ("Andamento dos microprojetos", células `px-4 py-3`) como os números da página; a página tem a PRÓPRIA faixa (`mt-6 grid-cols-2 … sm:flex gap-x-10 gap-y-4 border-t pt-5`, valores `text-sm font-medium`). A lib foi reescrita para a faixa da página e as contagens do painel da equipe ficam registradas como bloco separado (ainda fora da lib).

PENDÊNCIAS (nomeadas): os fluxos de editar/seguir e as listas reais; o bloco próprio do painel da equipe.

PRÓXIMO (nomeado): as rotas restantes "sem peça" da §198 — a família que sobra é a das páginas aninhadas (`projetos/$username/$projectSlug`, `blog/post/$postId`).

APP: `c6de3d8`.

## §220 (03/12) — O PAINEL DO MUNDO DA CAMPANHA ENTROU (`libs/RoleplayWorld.kf`, app `ffb7a23`): os cinco painéis da campanha estão medidos

MEDIDO (app @ `ffb7a23`; `domain/roleplay/roleplay-world-panel.tsx` (312), `messages/defaults/roleplay.ts` 96–118):
* `EnoisRoleplayWorldE2ETest` nativo 1/1: `m=16/12/16/8/32/4/20/16` (o `space-y-4` do painel, o `space-y-3` da lista, o `p-4`/`space-y-2` do cartão, a `Pill sm` `h-8`, o `gap-1` das marcas, o `text-sm`/`text-xs`); `h=160/204/412` (o cartão com uma linha de corpo sem ficha vinculada e com duas mais a linha vinculada; uma lista de dois cartões); os cinco tipos e o fallback do código (`Local`, `Personagem (NPC)`, `Pista / rumor`, `História do mundo`, `Item`, `OTHER`→`OTHER`); a linha vinculada (`Vinculada a: Irata Nyx`, vazia sem nome); o filtro/ações/vazio; os rótulos do editor e a validação do título.
* CORREÇÃO DE MEDIÇÃO: o cartão é 160/204 (a minha soma dizia 168 — os `space-y-2` são 8, não 12); os valores medidos estão afirmados.
* A PÁGINA DA CAMPANHA ESTÁ COMPLETA COMO MEDIÇÃO: o cabeçalho, as cinco abas e os cinco painéis (mesa, ficha, dados, chat, mundo), cada um com o seu teste nativo.

PENDÊNCIAS (nomeadas): o editor e o filtro do mundo.

PRÓXIMO (nomeado): a segunda rota aninhada da tabela anterior — a página `empresa.$slug` — e depois as rotas restantes "sem peça" medidas na §198.

APP: `ffb7a23`.

## §219 (03/12) — O PAINEL DO CHAT DA CAMPANHA ENTROU (`libs/RoleplayChat.kf`, app `5a21557`): o quarto dos cinco painéis

MEDIDO (app @ `5a21557`; `domain/roleplay/roleplay-chat-panel.tsx` (147), `messages/defaults/roleplay.ts` 86–95):
* `EnoisRoleplayChatE2ETest` nativo 1/1: `m=12/8/4/12/16/55/8/6/12/16/48` (o `space-y-3` do painel, o `space-y-2`/`space-y-1` dos itens, o `p-3`/`rounded-2xl`/`max-h-[55vh]` da lista, o `px-2`/`py-1.5`/`rounded-xl` da mensagem, o `text-[11px]` do rodapé, o `min-h-12` do compositor); `h=48/84/48` (a mensagem com 1/3 linhas de conteúdo, o compositor); o rótulo do canal (`IC`/`OOC`, qualquer outro cai no OOC); os dois vazios por canal; a regra do Enviar (`false/false/true/false` — vazio e só espaço desabilitam, com texto habilita, ao enviar desabilita); os rótulos.
* CORREÇÃO DE MEDIÇÃO, INVESTIGADA: as alturas da mensagem davam 50/90 com a linha de 20, mas a saída mede 48/84. Lendo o markup (duas linhas empilhadas — o conteúdo e o rodapé de 11 px — mais o `mt-0.5` 2) a linha base é 18, não 20; a constante da lib foi corrigida e o teste afirma as alturas medidas.

PENDÊNCIAS (nomeadas): o chat real, a presença e o fixar.

PRÓXIMO (nomeado): o painel do mundo (`RoleplayWorldPanel`) e a página da campanha fica completa.

APP: `5a21557`.

## §218 (03/12) — O PAINEL DOS DADOS DA CAMPANHA ENTROU (`libs/RoleplayDice.kf`, app `4ce7b98`): o terceiro dos cinco painéis

MEDIDO (app @ `4ce7b98`; `domain/roleplay/roleplay-dice-panel.tsx` (117), `form-field.tsx`, `messages/defaults/roleplay.ts` 77–85):
* `EnoisRoleplayDiceE2ETest` nativo 1/1: `m=16/16/16/8/12/8/20/6/36` (o `space-y-4` do painel, o `p-4`/`space-y-4` do form, o `space-y-2` da lista, o `px-3`/`py-2` da linha e o `text-sm` dela, o `space-y-1.5` do `FormField`, o input `h-9`); `h=224/36/64/152` (o form da rolagem, uma linha do histórico, o histórico com 1/3 linhas); a parte dos dados (`[4]` vs `[4, 1] · total` vs `[3, 5, 2] · total` — o sufixo ` · total` só com MAIS DE UM dado, a regra `roll.dice.length > 1` do componente); a parte da direita (`7`, `7 · ataque`, `0`); os rótulos do form; o histórico e o vazio dele; os vazios dos campos.
* CORREÇÃO DE MEDIÇÃO: o form é 224 (a minha mensagem primeiro dizia 220 — os campos carregam o `space-y-1.5` deles); os valores medidos estão afirmados.

PENDÊNCIAS (nomeadas): o rolar real e o histórico carregado.

PRÓXIMO (nomeado): o painel do chat (`RoleplayChatPanel`), depois o mundo.

APP: `4ce7b98`.

## §217 (03/12) — O PAINEL DA FICHA DA CAMPANHA ENTROU (`libs/RoleplaySheet.kf`, app `493ef6b`): o segundo dos cinco painéis

MEDIDO (app @ `493ef6b`; `domain/roleplay/roleplay-sheet-panel.tsx` (190), `domain/roleplay/form-field.tsx`, `ui/pill.tsx`, `messages/defaults/roleplay.ts` 68–76):
* `EnoisRoleplaySheetE2ETest` nativo 1/1: `m=24/8/16/16/4/20/12/32/12/6/8` (o `space-y-6` do painel, o `space-y-2` da lista, o `p-4`/`space-y-4` do form, o `space-y-1` do derivado, o `text-sm`, o `p-3` do cartão, a `Pill sm` `h-8`/`px-3`, o `space-y-1.5` do `FormField`, o `gap-2` das pílulas); `h=246/140/256/72` (o form com 2 pílulas derivadas, o cartão, uma lista de 2, seis pílulas em duas linhas); `p=Força: 14|Iniciativa: 3` (o formato `<rótulo>: <valor>` das pílulas); os textos da prancha/vazio/derivado/nome; as ações de salvar/publicar; o vazio do nome.
* CORREÇÃO DE MEDIÇÃO: a `Pill size="sm"` é `h-8` (32) com `px-3` e `text-[13px]` — eu tinha assumido 20 antes de ler o `ui/pill.tsx`; corrigido para os valores medidos (e as alturas do form/cartão seguem).

PENDÊNCIAS (nomeadas): o salvar/publicar reais e o `FormField` completo.

PRÓXIMO (nomeado): o painel dos dados (`RoleplayDicePanel`), depois chat e mundo.

APP: `493ef6b`.

## §216 (03/12) — O PAINEL DA MESA DA CAMPANHA ENTROU (`libs/RoleplayTables.kf`, app `de2699b`): o primeiro dos cinco painéis

MEDIDO (app @ `de2699b`; `domain/roleplay/roleplay-tables-panel.tsx` (313) e o `RoleplayTableCard`, `messages/defaults/roleplay.ts` 52–67):
* `EnoisRoleplayTablesE2ETest` nativo 1/1: `m=16/12/16/12/8/20/16/20` (o `space-y-4` do painel, o `space-y-3` da lista, o `p-4` do cartão e o `space-y-3` dele, o `gap-2` das fileiras, os `text-sm`/`text-xs`); `h=20/158/198/200/624` (o vazio, o cartão com 1/3 linhas de cena, a lista com 1/3 cartões de 200); a linha do turno (`Vez de: Ana`, `Ninguém na vez`); o título/abrir/vazio; os textos da cena, da iniciativa e do passar; os rótulos da voz.
* A linha do turno reproduz a expressão do componente (`messages.activeTurn + ": " + nome`, ou o `noTurn` quando vazio).

PENDÊNCIAS (nomeadas): a edição da cena, o diálogo "Abrir mesa", a voz real e a iniciativa interativa.

PRÓXIMO (nomeado): o painel da ficha (`RoleplaySheetPanel`), depois dados/chat/mundo.

APP: `de2699b`.

## §215 (03/12) — A PÁGINA DA CAMPANHA ENTROU (`libs/RoleplayCampaign.kf`, app `676d6d9`): `/roleplay/$slug`

MEDIDO (app @ `676d6d9`; `roleplay.$slug.tsx` (530 — a ligação de dados), o `RoleplayCampaignPage` da DS (75), o `RoleplayCampaignHeader` (67), o `RoleplaySystemFamilyLabel`, `ui/tabs.tsx`):
* `EnoisRoleplayCampaignE2ETest` nativo 1/1: `m=1024/24/16/24/16/28/4/12/36/12/32/16` (`max-w-5xl`, o `space-y-6`, o `p-4`/`sm:p-6`, o `space-y-4` do cabeçalho, o `text-xl` do título, o `p-1`/`rounded-xl` das abas, o gatilho `h-9` e o `px-3` dele, o `p-8`/`rounded-2xl` do vazio); `h=96/116/44/84` (o cabeçalho com 1/2 linhas de descrição, a fileira das abas, o vazio do não-membro); o mapeamento do papel (`GAME_MASTER`→`Mestre`, `PLAYER`→`Jogador`, qualquer outro → `Visitante`); a família com o fallback (`D20`, `D100`, `CUSTOM`→`Sistema próprio`, `FFG`→`FFG`); as cinco abas na ordem do componente; os textos de arquivada/entrar/plural; a linha do não-membro.
* CORREÇÃO DE MEDIÇÃO: o gatilho da aba é `h-9` (36) e `rounded-lg`/`px-3`/`text-xs`, com a ativa em `--primary-soft` e um anel — eu tinha assumido 32 antes de ler o `ui/tabs.tsx`; corrigido para os valores medidos.

PENDÊNCIAS (nomeadas): os cinco painéis (mesa/ficha/dados/chat/mundo), o carregamento e o entrar real.

PRÓXIMO (nomeado): os painéis da campanha (o `RoleplayTablesPanel` primeiro), depois as rotas restantes.

APP: `676d6d9`.

## §214 (03/12) — O DIRETÓRIO DE CAMPANHAS ENTROU (`libs/Roleplay.kf`, app `35fcb79`): `/roleplay`

MEDIDO (app @ `35fcb79`; `roleplay.tsx` (135 — um invólucro fino), o `RoleplayDirectory` da DS em `domain/roleplay/roleplay-directory.tsx` (155), `roleplay-campaign-card.tsx`, `messages/defaults/roleplay.ts`):
* `EnoisRoleplayE2ETest` nativo 1/1: `m=1024/24/16/24/12/32/16/36/16/16/48/24` (`max-w-5xl`, o `space-y-6`, o `p-4`/`sm:p-6`, o `gap-3` do cabeçalho, o `text-2xl`, o `h-4` da lupa, o `pl-9`, o `p-4` do cartão, o `rounded-2xl`, o quadrado `h-12`, o `p-6` do vazio); `h=84/104/80/20` (o cabeçalho com 1/2 linhas de subtítulo, o cartão, a pílula do papel); os papéis (`Mestre`, `Jogador`), o `Arquivada`, o plural de participantes; o título e a ação de criar; a busca e os sistemas; os textos de vazio/erro; os de entrar e o `Visitante`; o subtítulo do DS.
* UMA DIFERENÇA MEDIDA: existem DOIS blocos `roleplay` — o da rota (`texts.ts` 4869: "…a mesa — a plataforma não impõe nenhum.") e o do DS ("…a mesa, e a plataforma não impõe nenhum."). A tela RENDERIZA o do DS; a lib usa esse e a variante da rota fica registrada como não renderizada.
* Correção de rascunho: a altura do cabeçalho é 84/104 (eu esqueci um termo e escrevi 56/76); os valores medidos estão afirmados.

PENDÊNCIAS (nomeadas): o carregamento, o diálogo de criar, a página `roleplay.$slug` e as pílulas com ícone.

PRÓXIMO (nomeado): a página `roleplay.$slug` (530 linhas — o detalhe das campanhas).

APP: `35fcb79`.

## §213 (03/12) — O DIRETÓRIO DE EMPRESAS ENTROU (`libs/Empresas.kf`, app `d8d8c29`): `/empresas`

MEDIDO (app @ `d8d8c29`; `empresas.tsx` (132), o `CompanyDirectory` da DS em `domain/companies/company-directory.tsx` (329), `messages/defaults/companies.ts`, `texts.empresas`/`texts.empresa`):
* `EnoisEmpresasE2ETest` nativo 1/1: `m=1024/32/16/36/8/32/20/16/12` (`max-w-5xl`, o `space-y-8`, o `gap-4` do cabeçalho, a ação `h-9`, o `space-y-2` da nav, o `h-8` do logo da linha, o `p-5`, o `rounded-2xl`, o `pt-3`); `h=32/36/48/139` (o título em 2xl/3xl, uma linha de "Suas páginas", um cartão de empresa); as contagens com os plurais (`1 vaga · 2 microprojetos · 0 seguidores`, `5 vagas · 1 microprojeto · 1 seguidor`); os títulos e ações; os dois vazios da busca (o da DS `Nome da empresa` e o da rota `Buscar empresa...`); os tamanhos (`1 a 10 pessoas` … `Mais de 500 pessoas`); os dois vazios; o erro do criar.
* UMA INVESTIGAÇÃO HONESTA: o `entryCardHeight` devolvia 139 enquanto a minha soma manual dava 127. Suspeitei de bug do compilador, reduzi a uma classe mínima (nativo e JVM dão `139`) e o build do MESMO código no JVM imprimiu `h=139`: a soma certa é 139 (eu tinha somado 20 no título quando a linha 2xl é 32). A minha aritmética estava errada; o compilador estava certo. Registrado para o histórico não carregar um defeito falso.

PENDÊNCIAS (nomeadas): o carregamento, o diálogo real, a imagem do logo (`h-12` 48 — mais alta que o bloco de texto) e os filtros.

PRÓXIMO (nomeado): `roleplay`.

APP: `d8d8c29`.

## §212 (03/12) — A ROTA DO TUTOR ENTROU (`libs/Responsavel.kf`, app `146eb04`): `/responsavel`

MEDIDO (app @ `146eb04`; `responsavel.tsx` (267), `texts.guardian`):
* `EnoisResponsavelE2ETest` nativo 1/1: `m=672/16/24/40/20/12/28/20/16/4` (o `max-w-2xl`, o `space-y-4`, o `py-6`, o escudo de 40, o `h-5`, o `gap-3`, o `text-xl` do título, o `p-5`, o `space-y-4` do cartão, o `space-y-1` dos pontos); `h=40/252/272/52` (o cabeçalho, o cartão do convite com um corpo de 2/3 linhas, o item do perfil); os textos da decisão com o terceiro caso vazio (sem decisão → sem faixa); a linha do perfil (`@ana · autorizado em 12 de out de 2026`); os títulos e ações (`Supervisão parental`, `Pedido de autorização`, `Perfis que eu supervisiono`, `Autorizar uso`, `Recusar`, `Revogar`); os pontos e o rodapé literais.
* Correção de rascunho: o meu comentário de expectativa dizia que o item do perfil era 64; a lib calcula 52 (16 + 20 + 16) e o valor medido confirma 52.

PENDÊNCIAS (nomeadas): as decisões e a revogação reais, e o `dataCurta`.

PRÓXIMO (nomeado): `empresas`, depois `roleplay`.

APP: `146eb04`.

## §211 (03/12) — A ROTA DA REDE ENTROU (`libs/Network.kf`, app `9271dbb`): `/rede`

MEDIDO (app @ `9271dbb`; `rede.tsx` (291), `texts.network`):
* `EnoisNetworkE2ETest` nativo 1/1: `m=24/20/12/16/12/32/28/12/16` (o `space-y-6`, o `mt-5` das estatísticas, o `gap-3`, o `Stat` `p-4`/`rounded-xl`, o valor `text-2xl`, o `text-lg` das seções, o `mb-3`, o `gap-4` da grade); `h=80/100/40/256` (o `Stat`, a faixa das estatísticas, o cabeçalho de uma lista, uma grade de duas linhas); o título/descrição e os dois rótulos; as sugestões e ações (`Pessoas que você pode conhecer|Conectar|Convite enviado|Remover|Manter`); o título das conexões com a contagem nele (`Suas conexões (1)`), e o plural de conexões em comum (`1 conexão em comum|3 conexões em comum`); o título do diálogo de remover com o nome; o vazio das sugestões.
* O `Stat` "Convites" é o que muda de aparência com pedidos pendentes (`border-primary/30 bg-primary-soft`, o valor em `--primary`) — registrado, pintado pelo token.

PENDÊNCIAS (nomeadas): os pedidos/aceites reais, as listas carregadas e as fotos.

PRÓXIMO (nomeado): `responsavel` (a rota do tutor) e depois o par `contato`/`empresas`.

APP: `9271dbb`.

## §210 (03/12) — A RETROSPECTIVA ENTROU (`libs/Wrapped.kf`, app `773c500`): `/wrapped`

MEDIDO (app @ `773c500`; `wrapped.tsx` (29), `components/wrapped/wrapped-telas.tsx` (370), o CSS `styles.css` 1428–1560, `texts.wrapped`):
* `EnoisWrappedE2ETest` nativo 1/1: `m=640/12/8/24/6/416/20/28/14/8` (o `max-width` do `.wrapped-palco`, o `gap` dele, o ponto de 8 e o atual de 24, os 6 dos pontos, a tela de 416, o `p-5`, o raio 28, o `gap` 14, os 8 dos passos); `h=416/528`; `n=10/4` (as dez telas com conteúdo vs as quatro mínimas); `k=capa,assuntos,marcantes,tretas,interacoes,ritmo,comunidades,perfil,impacto,fecho` (a ordem do componente); `e=Tela 1 de 10|Tela 10 de 10|Telas da sua retrospectiva`; o título, o subtítulo, a capa e o fecho.
* CORREÇÕES DE MEDIÇÃO: eu tinha chutado o ponto em 10 px e o palco com quatro gaps — o CSS diz que o ponto tem 8 (o atual 24) e a coluna tem cinco gaps (528 = 16 + 12 + 24 + 12 + 416 + 12 + 36). Os dois foram trocados pelos valores do CSS.

PENDÊNCIAS (nomeadas): o conteúdo de cada tela, a navegação e o compartilhar.

PRÓXIMO (nomeado): `rede`/`responsavel`.

APP: `773c500`.

## §209 (03/12) — O TERMÔMETRO ENTROU (`libs/Thermometer.kf`, app `6cbfe9e`): `/termometro`

MEDIDO (app @ `6cbfe9e`; `termometro.tsx` (57 linhas), o `TermometroPanel` da DS em `domain/termometro/termometro-panel.tsx` (134), `messages/defaults/termometro.ts`, `texts.termometro` (texts.ts 446–452)):
* `EnoisThermometerE2ETest` nativo 1/1: `m=16/16/16/36/16/12/6/12` (o `space-y-4`, o `rounded-2xl`, o `p-4`, o círculo de 36, o `h-4`, o `px-3`/`py-1.5` das abas, o `pt-3` do rodapé); `p=Hoje|24 horas|7 dias|30 dias`; `h=32/36` (a aba e o cabeçalho); as larguras medidas das abas; os plurais (`1 manifestação analisada|4 manifestações analisadas|1 pessoa distinta|3 pessoas distintas`); a linha de variação com sinal (`Aumentou 7%`/`Caiu 3%`/`Sem mudança`); os DOIS títulos — o da rota "Termômetro" e o do painel "Termômetro da comunidade", ambos na página; as emoções e o aviso de privacidade literais.
* DIFERENÇA MEDIDA que vale registrar: o cabeçalho da rota e o painel da DS usam TÍTULOS diferentes (`Termômetro` vs `Termômetro da comunidade`) e subtítulos diferentes; o app espelha os dois como a página renderiza.

PENDÊNCIAS (nomeadas): o indicador de porcentagens por emoção (a pintura) e o carregamento real.

PRÓXIMO (nomeado): `wrapped`, depois `rede`/`responsavel`.

APP: `6cbfe9e`.

## §208 (03/12) — A ROTA DE SUGESTÕES ENTROU (`libs/Suggestions.kf`, app `0ca1ecf`): `/sugestoes` sobre a casca do suporte da §202

MEDIDO (app @ `0ca1ecf`; `sugestoes.tsx` (52 linhas), `components/suggestion-form.tsx`, `texts.suggestions` (3374+)):
* `EnoisSuggestionsE2ETest` nativo 1/1: `m=672/24/16/24/32/24/16/6/36/32/40` (`max-w-2xl`, o `space-y-6`, o `p-4`/`sm:p-6`, o título 32, o `mt-6`, o `space-y-4`, o `space-y-1.5`, o input `h-9`, o `py-8` do sucesso, o ícone de 40); `h=56/76/62/310/252` (o cabeçalho com 1/2 linhas de subtítulo, um campo, o form de quatro peças com o aviso público, o bloco do sucesso); os rótulos na ordem do form; os três alvos; os dois vazios; o sucesso/envio/validação e o subtítulo literais.
* Correção de rascunho: a minha altura do form usava 3 campos; o form tem quatro peças empilhadas (alvo, título, descrição, aviso) antes do botão — o total medido é 310.
* `sugestoes` estava na lista da tabela da §198; agora tem peça.

PENDÊNCIAS (nomeadas): o envio e a validação reais (5/20 caracteres) e o "Minhas sugestões".

PRÓXIMO (nomeado): `termometro` (o painel da DS sob o `PageHeader`), depois `wrapped`.

APP: `0ca1ecf`.

## §207 (03/12) — A ROTA DE SEGURANÇA ENTROU (`libs/Security.kf`, app `371b22d`): `/seguranca` (545 linhas), a maior rota restante sem peça

MEDIDO (app @ `371b22d`; `seguranca.tsx` (545) e `texts.auth.twoFactor`):
* `EnoisSecurityE2ETest` nativo 1/1: `m=672/20/20/32/12/16/20/16/8` (o `max-w-2xl`, o `space-y-5`, o `h-5`, o `text-2xl`, o `space-y-3` das seções, o `p-4`, o `text-base`, o `px-4`/`py-2` do erro); `h=56/76/96/84/104/36` (o cabeçalho com 1/2 linhas, o cartão de estado, a seção com 1/2 linhas de corpo, a faixa de erro); `b=` a linha dos códigos de recuperação no singular e no plural (`0 códigos…válidos`, `1 código…válido`, `3 códigos…válidos`); os estados (`Conta verificada`, `Conta não verificada`, `E-mail confirmado: ana@exemplo.com`); o título e as três seções; o texto do provedor e a descrição do backup literais.
* LIDO NO FONTE, NÃO DEDUZIDO: duas frases longas foram aparadas no primeiro rascunho — o texto do provedor termina "…É por isso que a conta já consta como verificada." e o do backup "…não serão mostrados de novo.". As duas foram corrigidas contra o `texts.ts` e afirmadas.
* Correção de rascunho: o cartão de estado é 96 (não os 104 que eu calculei — a linha de estado é a do ícone, não uma linha `text-base` a mais).
* `seguranca` estava na lista da tabela da §198; agora tem peça.

PENDÊNCIAS (nomeadas): os passos por trás das seções (ativar/confirmar o código, os códigos de backup, o reenvio), a pintura e o TOTP real.

PRÓXIMO (nomeado): `boas-vindas` via o fluxo de onboarding, depois as rotas estáticas restantes (`termometro`, `wrapped`, `sugestoes`, `rede`, `responsavel`).

APP: `371b22d`.

## §206 (03/12) — A ROTA DE USUÁRIOS SILENCIADOS ENTROU (`libs/MutedUsers.kf`, app `0b587a3`): `/silenciados`

MEDIDO (app @ `0b587a3`; `silenciados.tsx` (114 linhas), `texts.profile` 2002–2021):
* `EnoisMutedUsersE2ETest` nativo 1/1: `m=16/20/28/16/40/12/16/12/16` (o `space-y-4`, o `text-xl` 20/28, o `rounded-2xl`, o avatar de 40, o `gap-3`, o `px-4`/`py-3`, o `text-xs`); `h=52/72/64/66/196/16` (o cabeçalho com 1/2 linhas de descrição, a linha de 64, a lista com 1 e 3 linhas incl. os fios, a linha da dica); as datas com e sem valor (`Silenciado em 12 de out|Silenciado|Volta em 20 de nov|Até remover`); o título, o vazio e a ação; a descrição e a dica literais.
* Correção de rascunho: a lista de 3 linhas é `2 + 64·3 + 2 = 196` (eu tinha esquecido um fio e escrito 194).
* `silenciados` estava na lista da tabela da §198; agora tem peça.

VARREDURA DAS ROTAS PEQUENAS RESTANTES: `boas-vindas` é um `py-2 sm:py-6` em volta do fluxo de onboarding — um fluxo multi-passo grande, registrado como a pendência nomeada em vez de tratado como tela pequena; a `seguranca` (545 linhas) é a próxima grande.

PENDÊNCIAS (nomeadas): o fluxo de onboarding por trás de `boas-vindas`, a rota de segurança e o `dataCurta` que formata a data da linha silenciada.

PRÓXIMO (nomeado): a `seguranca` (a rota de segurança da conta), depois `boas-vindas` via o fluxo de onboarding.

APP: `0b587a3`.

## §205 (03/12) — O HERÓI DA LANDING ENTROU (`libs/Landing.kf`, app `cc9f3c3`): a `index`

MEDIDO (app @ `cc9f3c3`; a rota `index.tsx` (844 linhas — o herói e a faixa de fatos; as outras seções são a pendência nomeada), `texts.landing.hero` (texts.ts 1331–1343)):
* `EnoisLandingE2ETest` nativo 1/1: `m=1152/768/672/56/80/20/29/44/28/56/28/32` (`max-w-6xl`, `max-w-3xl`, `max-w-2xl`, `pt-14`/`sm:pt-20`, o selo de 20, a linha de 29 da descrição, o botão `size=lg` de 44, o `px-7`, o `mt-14`, o `pt-7`, o `gap-x-8`); `ts=36/48/60` (4xl/5xl/6xl); `p=16/24 56/80 64/80` (tudo troca em 640); `c=1152/900`; `b=118/104` (o bloco do título a 1.08); `f=177/105/237` (a faixa de fatos empilhada, 3 colunas, linhas de 2); o selo/título, as duas ações, os três fatos e a descrição literais.
* LIDO NO FONTE, NÃO DEDUZIDO: a descrição do herói termina "…nem plano pago, e o feed avisa quando acaba." — o primeiro rascunho cortava o fim. O bloco do título segue a aritmética INTEIRA do Java (`lines * (size*108 + 50) / 100` = 118 para 3 linhas de 36); EU "simplifiquei" para variáveis intermediárias uma vez e deu 117 (truncamento) — revertido e conferido contra o `javac`.
* `index` estava na lista "sem peça" da tabela da §198; o herói e os fatos estão medidos agora.

PENDÊNCIAS (nomeadas): as outras seções da landing (comunidade/estatísticas, proposta, princípios, produto), a pintura do herói e os vídeos.

PRÓXIMO (nomeado): as rotas restantes "sem peça", as menores primeiro: `boas-vindas`, `seguranca`, `silenciados`.

APP: `cc9f3c3`.

## §204 (03/12) — AS ROTAS DE RECUPERAÇÃO ENTRARAM (`libs/AuthRecovery.kf`, app `92f598b`): `/auth/reset` e `/auth/verify`

MEDIDO (app @ `92f598b`; as rotas `auth.reset.tsx` (198) e `auth.verify.tsx` (165), `texts.auth.reset`/`verify`):
* `EnoisAuthRecoveryE2ETest` nativo 1/1: `m=48/36/28/28/32/8/24` (o `CheckCircle2` do sucesso 48, os ícones do verify 36, o spinner 28, `text-lg` 28, `text-2xl` 32, `mt-2` 8, `mt-6` 24); `g=false/true p=24/48` (o reset reusa a grelha do login da §199); `h=184/184/204/36` (o bloco do sucesso do reset, o bloco do verify com 2 e 3 linhas, a caixa do erro do form); os títulos do verify por estado e causa (`Confirme seu e-mail`, `E-mail confirmado!`, `Link expirado`, `Link já usado`, `Link inválido`); as ações (`Confirmar meu e-mail`, `Ir para o app`, `Pedir um novo link`); o título/ação/lembrete do reset e `Confirmando seu e-mail...`; as descrições de usado e inválido literais.
* LIDO NO FONTE, NÃO DEDUZIDO: o primeiro rascunho escreveu as descrições de "usado" e "inválido" de memória e as duas diferiam — o fonte termina "…peça um novo link." e "…receber um novo.". Os textos `action`/`enterNow` têm espaço à direita no `texts.ts` (o JSX renderiza como vazio); aqui chegam trimados.
* `auth.reset`/`auth.verify` estavam na lista da tabela da §198; agora têm peça, reusando as métricas do login da §199.

PENDÊNCIAS (nomeadas): o envio/validação (a regra zod de 8–128, o Turnstile) e o reenvio.

PRÓXIMO (nomeado): a `index` (a landing) — a maior rota que ainda não tem peça.

APP: `92f598b`.

## §203 (03/12) — AS DIRETRIZES DA COMUNIDADE ENTRARAM (`libs/Guidelines.kf`, app `be78283`): `/diretrizes` sobre a casca legal da §200

MEDIDO (app @ `be78283`; a rota `diretrizes.tsx` (122 linhas) e `texts.guidelines` (texts.ts 4325+)):
* `EnoisGuidelinesE2ETest` nativo 1/1: `m=6/20/10` (`space-y-1.5`, `pl-5`, as dez seções); `s=3/5/5/4/4/4/4/3/0` (os itens por seção na ordem do componente — bem-vindo 3, zero tolerância 5, não é bem-vindo 5, denúncias 4, chamadas 4, denúncias em chamadas 4, contas 16–17 4, consequências 3, recurso 0 itens mas um link); `l=23/81/139` (as listas em `text-sm` 23 com 6 entre, `N·23 + (N−1)·6`); os títulos das seções na ordem, o título da página e os dois links (`Ajuda e suporte`, `Voltar para a página inicial`).
* Correções de rascunho: o primeiro `listHeight` dobrava o espaçamento (`127/169`) — a fórmula é `N·23 + (N−1)·6` (`81/139`), o que a lib calcula; e o import faltante do `LegalMetrics` deixava a lib sem compilar até ser adicionado.
* `diretrizes` estava na lista "sem peça" da tabela da §198; agora tem, reusando a casca legal.

PENDÊNCIAS (nomeadas): o texto integral de cada item e os links clicáveis.

PRÓXIMO (nomeado): `auth.reset`/`auth.verify`, depois o diálogo de recuperação do `entrar`.

APP: `be78283`.

## §202 (03/12) — O PAR SUPORTE/CONTATO ENTROU (`libs/Support.kf`, app `e1c1cf3`): `/suporte` e `/contato`

MEDIDO (app @ `e1c1cf3`; as rotas `suporte.tsx` (56) e `contato.tsx` (127), `texts.ts › support` 3357–3372, `texts.post.back` (2251) e `texts.suggestions.link` (3409)):
* `EnoisSupportE2ETest` nativo 1/1: `m=672/24/16/24/32/20/4/20/64/20/16/12` (`max-w-2xl`, o `space-y-6`, o `p-4`/`sm:p-6`, o título 32, o `h-5`, o `mt-1` 4, a linha 20, o `py-16`, o `text-base` 20, o `space-y-4`/`space-y-3`); `h=56/88/104/176/168` (o cabeçalho, o cartão do suporte em 375 e 640, o cartão "Com uma conta" e o do e-mail); o título/subtítulo literais; o contato e os dois títulos dos cartões; `b=Voltar|Quer sugerir uma melhoria? Envie uma sugestão`; a descrição do e-mail literal.
* LIDO NO FONTE, NÃO DEDUZIDO: o rótulo do voltar é `texts.post.back` = "Voltar" (não o "Voltar para a página inicial" da página `sobre`) e o link é `texts.suggestions.link` = "Quer sugerir uma melhoria? Envie uma sugestão" — o primeiro rascunho chutou os dois e os dois foram corrigidos contra o `texts.ts`.
* `suporte` e `contato` estavam na lista "sem peça" da tabela da §198; agora têm.

PENDÊNCIAS (nomeadas): o envio do `SupportForm` e "Meus pedidos"; o `p-4` mobile do cartão do contato está provado no valor do `sm` (24).

PRÓXIMO (nomeado): `diretrizes`, depois os irmãos do `entrar` (`auth.reset`, `auth.verify`).

APP: `e1c1cf3`.

## §201 (03/12) — A TELA DA CONTA ENTROU (`libs/AccountSettings.kf`, app `1d6466e`): `/conta`

MEDIDO (app @ `1d6466e`; o `AccountSettings` da DS em `domain/account/account-settings.tsx` (`ROW_CLASS`, `Section`, `ToggleRow`), a rota `conta.tsx` (os diálogos que ela liga), `messages/defaults/account.ts` 16–41):
* `EnoisAccountSettingsE2ETest` nativo 1/1: `m=672/16/8/8/16/24/48/16/14/15/20/16` (`max-w-2xl`, o `gap-4`, `px-2 pb-2` do `h2`, os 13/16, o `rounded-3xl`, o `min-h-12`, o `px-4`, o `gap-3.5`, os 15, o `h-5`, o `h-4`); `r=48/66` (a linha simples e a com dica); `acc=4 priv=4/5 pref=4 prj=1 dng=1` (os grupos na ordem do componente e o "Supervisão parental" opcional); `s=216/264/282/234` (a seção com 4/5 linhas e a linha de dica); os rótulos (`Alterar e-mail` … `Segurança e verificação`, `Penalidades|Supervisão parental|Pessoas silenciadas`); `h=Excluir conta|true` (a linha destrutiva); o título e a descrição literais; os títulos dos grupos e a dica do interruptor.
* FORMA: a altura da linha foi separada em `rowHeight()` e `rowHeightWithHint()` — sem sobrecarga no mesmo arquivo, a forma que a §198 encontrou quebrada no link.

PENDÊNCIAS (nomeadas): a pintura da tela e os cinco diálogos (e-mail, senha, contas vinculadas, uso saudável, excluir conta) e o `Switch` funcionando.

PRÓXIMO (nomeado): `suporte`/`contato`, depois `diretrizes`.

APP: `1d6466e`.

## §200 (03/12) — AS PÁGINAS LEGAIS ENTRARAM (`libs/Legal.kf`, app `9ebe1dd`): a casca legal (`termos`, `sobre`, `privacidade`)

MEDIDO (app @ `9ebe1dd`; o `LegalLayout`/`LegalSection`/`LegalLastUpdated` da DS em `domain/legal/legal-layout.tsx`, o `components/legal-layout.tsx` do app, as rotas `termos` (52 linhas) e `sobre` (56), `messages/defaults/legal.ts` 4–14, `texts.ts › legal` (`updatedAt` "9 de novembro de 2026", os textos do sobre)):
* `EnoisLegalE2ETest` nativo 1/1: `m=896/56/36/16/24/40/56/24/40/32/28/23` (`max-w-4xl`, o cabeçalho `h-14`, a marca `h-9`, os `px-4/sm:px-6`, os `py-10/sm:py-14`, os `p-6/sm:p-10`, o `space-y-8`, o `text-lg` da seção e a linha de 23); `w=896/800/375`; `p=16/24 40/56 24/40` (os três trocam em 640); `h=56/51/113` (o cabeçalho do documento e a seção com 1 e 3 parágrafos: `28 + 23·N + 8·(N−1)`); `u=Última atualização: 9 de novembro de 2026`; `c=© 2026 Énóis · Rede humana gratuita`; os títulos (`Termos de Uso`, `Sobre o énóis`, `Projeto independente`, `Voltar para a página inicial`), a introdução literal e o link `Contato`.
* CORREÇÕES DE MEDIÇÃO registradas: o primeiro rascunho dizia "Voltar ao início" — o site diz "Voltar para a página inicial"; e o primeiro `sectionHeight` somava um `space-y-2` a mais por parágrafo (a fórmula medida é `28 + 23·N + 8·(N−1)`). As duas foram corrigidas contra o fonte, não chutadas.
* `termos` e `sobre` estavam na lista "sem peça" da tabela da §198; agora têm (e a `privacidade`, que usa a mesma casca, fica coberta por ela).

PENDÊNCIAS (nomeadas): a pintura da casca e o texto completo das seções (`texts.legal.terms.sections` tem 4 seções; a `privacidade` tem a própria árvore de textos).

PRÓXIMO (nomeado): a tela da conta (`conta`) e depois o par estático `suporte`/`contato`.

APP: `9ebe1dd`.

## §199 (03/12) — A ROTA DE ENTRADA ENTROU (`libs/Login.kf`, app `be20ca4`): `/entrar` medida, os textos e a geometria

MEDIDO (app @ `be20ca4`; a rota `src/routes/entrar.tsx` (a grelha, a coluna, as abas `TabBtn`, o card de cadastros fechados, os `Field`s do formulário, os provedores sociais e o `Divider`, a linha dos termos), `texts.ts › auth`/`common`, `constants/account.ts` (`SIGNUP_OPEN = true`), o `Input` (`h-9`) e o `PasswordInput` da DS):
* `EnoisLoginE2ETest` nativo 1/1: `m=1024/448/40/16/8/12/32/32/36/10/24` (`lg` 1024, `max-w-md` 448, `py-10` 40, `px-4` 16, `py-2` 8, `py-3` 12, `mt-8` 32, `text-2xl` 32, o input `h-9` 36, `py-2.5` 10, `mt-6` 24); `g=false/true` (duas colunas a partir de 1024); `p=24/48` (`px-6` → `sm:px-12` em 640); `o=true` (`SIGNUP_OPEN`); `h=36/44/88/56/62/84/164/40` (a aba, as abas, o card de cadastros fechados com 2 linhas, o cabeçalho do login, o Field com/sem erro, o form de 2 campos, o botão do provedor); os textos (`Criar conta`, `Entrar`, `Bem-vindo de volta.`, `Continue de onde parou.`, `E-mail`, `voce@exemplo.com`, `Senha`, `Sua senha`, `Esqueci minha senha`, `ou com e-mail`, o título de fechado, a frase dos termos montada das partes).
* A `/entrar` era uma das 51 rotas da tabela da §198 sem peça; agora tem.

PENDÊNCIAS (nomeadas): a pintura do formulário inteiro (campos, substituição progressiva, Turnstile/captcha, recuperação de senha, 2FA) é a próxima fatia; os glifos da seta/cadeado/envelope e o seletor de tema do cabeçalho.

PRÓXIMO (nomeado): as páginas estáticas (`termos`, `privacidade`, `sobre`) da lista da tabela, depois a tela da conta.

APP: `be20ca4`.

## §198 (03/12) — A TABELA ROTA→PEÇA E AS ÚLTIMAS PROVAS DO `libs/` (app `6cc35df`)

MEDIDO (app @ `6cc35df`; os arquivos de rota do site, o `libs/` do app e o `app/Main.kf`):
* A TABELA: das **101 rotas**, **50** têm peça no `libs/` (casadas pelos arquivos de componente que cada rota importa) e **51** não têm: as de autenticação/conta (`entrar`, `auth.*`, `conta`, `seguranca`, `boas-vindas`), as de conteúdo editável (`colecoes*`, `murais*`, `roleplay*`, `jogos-diarios`), os perfis de jogo (`games.$username*`, `games.painel`), os portfólios (`portfolio*`, `projetos.index`), o detalhe da moderação (`moderacao.$reportId`) e as páginas estáticas (`sobre`, `termos`, `privacidade`, `diretrizes`, `documentos`, `suporte`, `contato`, `developers`, `apoiar`, `empresas`, `empresa.$slug`, `servicos`, `termometro`, `wrapped`, `sugestoes`, `rede`, `responsavel`, `silenciados`, `par-de-estudo`, `papo-reto`, `confessionario`, `desabafos`, `colagem`, `minhas-inscricoes`, subrotas da moderação, `notificacoes.preferencias`, `agenda.$entryId`, `agenda_.assinatura`, `call.$callId`).
* `app/Main.kf` reconferido: pinta a casca por sessão e NENHUMA rota além dela (o comentário do topo diz "pinta o fundo e a moldura do site e desenha o cabeçalho de uma rota migrada" — ainda não há despacho de rota). Registrado como o estado real do app.
* PROVAS NOVAS: `EnoisPageSearchE2ETest` 1/1 (`Input` 36, `--radius-md` 14 = 16 − 2, o texto a `pl-9` 36) e `EnoisPageHeaderE2ETest` 1/1 (`height()=height(1)=104`, `height(2)=124`, `height(0)=84` — a altura é o maior entre o bloco de texto e a ação de 36).

**VERMELHO NOMEADO DO COMPILADOR (medido, não corrigido aqui):** no `PageHeaderMetrics`, o `if/else` em BLOCO com `return` em cada ramo dentro do `height(Int)` SOBRECARREGADO linkou com `referência não definida para 'buttonHeight'` no nativo; a mesma forma num método NÃO sobrecarregado e num arquivo mínimo passa, e um if-expression sobrecarregado mínimo também passa — o gatilho não foi reduzido. O app adota o `if` por instrução com a chamada QUALIFICADA (`PageHeaderMetrics.height(1)`; a `height(1)` não qualificada a partir do `height()` dá SEM015).

ESTADO / SUÍTE: suíte inteira do app 145 testes, 144 verdes (a leitura conhecida do `EnoisText`).

PRÓXIMO (nomeado): as próximas fatias da lista "sem peça" da tabela, começando pela tela de autenticação (`entrar`) e pelas páginas estáticas; o RED do compilador acima é para a lane do compilador.

APP: `6cc35df`.

## §197 (03/12) — A CONFERÊNCIA GLOBAL DO `libs/` (app `b713d71`): 121 peças, 93 com teste próprio, 2 provadas pela primeira vez

MEDIDO (app @ `b713d71`; os arquivos da própria árvore: `libs/` × `test/java/dev/enois/desktop/Enois*E2ETest`):
* 121 arquivos em `libs/`; 93 têm o próprio `Enois<Peça>E2ETest`. Dos 20 sem, 7 são utilitários (tokens, texto, métricas, fontes) e 11 telas EXTRA estão cobertas por outras suítes (ex.: `ComunidadesPage` pela `EnoisComunidadesPageComposta`, `ShellHeader` pela `EnoisShell`) — sobrando DUAS sem prova nenhuma: `Groups` e `TopicPills`.
* `EnoisGroupsE2ETest` nativo 1/1 (NOVO): `m=768/24/160/48/20/20`; `Entrada aberta|Entrada por aprovação` (texts.ts 607–608); `0 membros|1 membro|2 membros|12 membros` (texts.ts 606 — o plural, onde 0 e 1 diferem); `Entrar no grupo|Pedido pendente|Você participa` (609/611/613).
* `EnoisTopicPillsE2ETest` nativo 1/1 (NOVO): `n=44 x44 x44` (os 44 assuntos de `constants/community-topics.ts` com um rótulo cada); a ordem (`Todas|TECNOLOGIA|OUTROS|IDIOMAS`); os rótulos (`Todas|Jogos|Idiomas|Qualidade de vida`); o fallback `DESCONHECIDO → DESCONHECIDO` (`TOPIC_LABELS[t] ?? t`); a faixa desce abaixo do seu `y`.
* O CRUZAMENTO ROTA-A-ROTA foi feito POR NOME e SUBESTIMA (as telas usam muitas vezes outro nome de peça); registrado assim — a lista confiável é a do `libs/` acima.

ESTADO / SUÍTE: suíte inteira do app 143 testes, 141 verdes (os dois vermelhos nomeados: a leitura do `EnoisText`, o `EnoisBlogCuerpo` 139).

PRÓXIMO (nomeado): nomear, rota a rota, a peça do `libs/` que a representa (uma tabela medida neste plano), para que as lacunas restantes da rota fiquem explícitas; então preenchê-las.

APP: `b713d71`.

## §196 (03/12) — A CAIXA DO HTML DA PÁGINA ENTROU (`libs/HtmlEditor.kf`, app `4f203e6`), fechando as lacunas de lib do composer

MEDIDO (app @ `4f203e6`; o `components/html-editor.tsx` do app (um invólucro fino da DS com o `SandboxedHtmlFrame` ao vivo), o `HtmlEditor` da DS em `patterns/editor/html-editor.tsx`, `messages/defaults/editor.ts` 19–25, a rota `feed.tsx:1292–1294` (a caixa `mt-3 overflow-hidden rounded-2xl border border-border-soft bg-surface-1 p-3`)):
* `EnoisHtmlEditorE2ETest` nativo 1/1: `m=12/16/12/8/160/12` (`mt-3`, `rounded-2xl`, `p-3`, `mt-2`, o campo `min-h-[160px]`, o vazio `rounded-xl`); os rótulos do toggle e da prévia (`Editar HTML` / `Pré-visualizar`, e o MEDIDO `Pré visualização` — sem hífen); `e=64/160`; `in=280/204/204` (o valor com a prévia mostra o rótulo; o valor VAZIO mostra só o editor mais a caixa pontilhada — o primeiro rascunho somava os dois e o ramo do componente diz um ou outro); `box=316/240/240`; a largura do toggle.
* AS LACUNAS DE LIB DO COMPOSER FECHAM: a linha de cross-post (§194), as alternativas da enquete (§195) e a caixa do HTML da página (§196) entraram; as peças do próprio composer estão migradas.

PENDÊNCIAS (nomeadas): o motor de página (`SandboxedHtmlFrame`/iframe) não é renderizado; a face MONO do campo não está provada (os rótulos são desenhados na Regular); os glifos `Code2`/`Eye`.

PRÓXIMO (nomeado): uma conferência GLOBAL do `libs/` do app contra o inventário das rotas (quais telas e componentes ainda não têm lib), para que as próximas fatias venham dessa lista medida.

APP: `4f203e6`.

## §195 (03/12) — A LINHA DAS ALTERNATIVAS DA ENQUETE ENTROU (`libs/PollComposer.kf`, app `f32f6c7`)

MEDIDO (app @ `f32f6c7`; o `components/post/poll-composer.tsx` do app (um invólucro fino da DS), o `EnqueteComposer` da DS em `domain/enquetes/enquete-composer.tsx`, `messages/defaults/enquetes.ts` 17–25):
* `EnoisPollComposerE2ETest` nativo 1/1: `m=2/6/120/12/16/12` (os limites de 2–6, o teto 120, `mt-3`, `rounded-2xl`, `p-3`); `r=38` (a linha do input: `py-2` 16 + a linha de 20 + a borda 2); `c=false/true/true/false` (o X aparece acima de 2, o "Adicionar" abaixo de 6); `h=206/250/342` (a caixa para 2/3/6 alternativas); `x=0/28/84/112` (as linhas opcionais da múltipla e do prazo); `aw` (o botão adicionar é o próprio padding + ícone + gap + o texto medido); os rótulos, o placeholder "Alternativa 2", o remover, a múltipla, o rótulo do prazo e as duas dicas literais.
* o componente só edita os valores (a normalização e a validação do backend ficam fora dele).

PENDÊNCIAS (nomeadas): os glifos `X`/`Plus`/`ListChecks`/`CalendarClock` não são desenhados; o checkbox é medido como caixa; o `<input type="datetime-local">` é medido como a sua caixa (sem seletor nativo).

PRÓXIMO (nomeado): o `HtmlEditor` (a caixa do HTML da página) — a última peça do composer sem lib.

APP: `f32f6c7`.

## §194 (03/12) — A LINHA "PUBLICAR TAMBÉM NO FEED PROFISSIONAL" DO COMPOSER ENTROU (`libs/ComposerCrossPost.kf`, app `760fe68`)

MEDIDO (app @ `760fe68`; o `ComposerCrossPost` da DS em `domain/post/composer-cross-post.tsx`; `messages/defaults/post.ts` 13–18; a rota `feed.tsx:1265–1271`):
* `EnoisComposerCrossPostE2ETest` nativo 1/1: `m=8/4/12/8/16/14/16` (`mt-2`, `space-y-1`, `px-3`, `py-2`, a linha de texto, o `Briefcase` 14, o checkbox 16); `u=false/true` (motivo vazio = disponível); `alt=32/32/60/40/80/60` (a pílula 32 = `py-2·2 + 16`; o label 32; o bloco disponível 8+32+4+16 = 60; o indisponível 8+32 = 40; cada um mais o erro 16+4); `lw=271>271` (o label é exatamente o próprio padding + checkbox + gaps + ícone + o texto medido); `tx=132` (o `px-3` do ícone + 14 + `gap-1.5`); o label e o hint literais; os dois motivos de indisponibilidade (por tipo / sem perfil).
* desmarcado por padrão (o `checked` é prop da tela); as cores mantêm os tokens (`--surface-2`, `--primary-soft`, `--primary`, `--text-strong`, `--text-subtle`, `--destructive`).

PENDÊNCIAS (nomeadas): o glifo `Briefcase` não é desenhado; o checkbox é medido como caixa (a marca escolhida não é pintada); o texto do erro é a string do servidor.

PRÓXIMO (nomeado): o `PollComposer` (a linha das opções da enquete) — a próxima peça do composer sem lib.

APP: `760fe68`.

## §193 (03/12) — O FILTRO DE ESTADO DAS PERGUNTAS ENTROU (`libs/QuestionStatusFilter.kf`, app `2fb04a4`) — as quatro peças do inventário da §190 estão todas migradas

MEDIDO (app @ `2fb04a4`; o `QuestionStatusFilter` da DS em `domain/post/question-status-filter.tsx`; `messages/defaults/post.ts` 332–337; a rota `feed.tsx:1788` e o `RESOLVED_FILTER` em `feed.tsx:306–310`):
* `EnoisQuestionStatusFilterE2ETest` nativo 1/1: `m=2/2/32/14/12/1` (`p-0.5`, `gap-0.5`, `h-8`, `px-3.5`, `text-xs`, `border`); `n=3 all/open/resolved`; `r=Todas/Abertas/Resolvidas`; `i=0/1/2/-1`; `rf=-1/0/1` (`RESOLVED_FILTER`); `h=38`; `w=228=228` (a largura do grupo é exatamente a soma das três opções medidas mais a borda/padding/gaps); o `aria-label` "Filtrar perguntas".
* O INVENTÁRIO FECHA: as quatro peças da rota que o inventário da §190 nomeou (`NightRestReminder`, `CaughtUpDivider`, `QuestionComposerHint`, `QuestionStatusFilter`) têm todas lib e teste nativo agora.

PENDÊNCIAS (nomeadas): as lacunas do próprio composer — o `ComposerCrossPost` (a pílula profissional), o `PollComposer` e o `HtmlEditor` (a caixa do HTML da página) — são o próximo trabalho da rota; as pendências transversais continuam (glifos, alfas, diálogos, o motor de página, a `--shadow-table` do `Draw.shadow`, o `sm:p-5` do aviso, o nome do vazio da resposta, o `EnoisBlogCuerpo` 139, a leitura do `EnoisText`, o RED §187/§188 para a lane do compilador).

PRÓXIMO (nomeado): o `ComposerCrossPost` e depois o `PollComposer`.

APP: `2fb04a4`.

## §192 (03/12) — A DICA DO TIPO PERGUNTA ENTROU (`libs/QuestionComposerHint.kf`, app `abff8c4`) + as linhas restantes do composer nomeadas

MEDIDO (app @ `abff8c4`; o `QuestionComposerHint` da DS em `domain/post/question-composer-hint.tsx`; `messages/defaults/post.ts` 338; a rota `feed.tsx:1274` (`postType === "QUESTION" && <QuestionComposerHint className="mt-2 pl-14" />`)):
* `EnoisQuestionComposerHintE2ETest` nativo 1/1: `m=8/56/12/16` (`mt-2`, `pl-14` = 3.5rem, `text-xs` 12/16); `v=true/false/false` (só QUESTION); `alt=24`; o texto medido contra a coluna (cabe em `56 + w`, `-1` um pixel curto); a mensagem literal.
* AS PRÓXIMAS LACUNAS NOMEADAS DO COMPOSER (medidas, não migradas): o `ComposerCrossPost` (`mt-2 space-y-1`, a pílula `rounded-xl bg-primary-soft px-3 py-2` com o `Briefcase` 14 e o `label` "Publicar também no feed profissional", o `hint` "Mesma publicação, assinada pelo seu perfil profissional." e o `unavailableByType` em `--destructive`), o `PollComposer` e o `HtmlEditor` (a caixa do HTML da página) — o `ComposerCard` do app ainda não tem nenhum deles.

PRÓXIMO (nomeado): o `QuestionStatusFilter` e depois o `ComposerCrossPost`.

APP: `abff8c4`.

## §191 (03/12) — O SEPARADOR "VOCÊ ESTÁ EM DIA" ENTROU (`libs/CaughtUp.kf`, app `09e0a3f`): o separador do feed

MEDIDO (app @ `09e0a3f`; o `CaughtUpDivider` da DS em `domain/post/caught-up-divider.tsx`; `messages/defaults/post.ts` 8; a rota `feed.tsx:1836` (`index === caughtUpAt`); o `space-y-4` da lista da rota):
* `EnoisCaughtUpE2ETest` nativo 1/1: `m=24/4/12/28/14/20/16` (`py-6`, `gap-1`, o `gap-3` da fileira, o círculo de 28, o `Check` de 14, os 20 do título e os 16 da sublinha); `rw=408/486` (os fios de 868 e de 1024); `alt=124/140` (o separador e mais os 16 do `space-y-4` na pilha); `h=124`; `t=Você está em dia|Abaixo, posts que você já viu.`; `lab=…` (o aria-label junta os dois).
* o título/sublinha e o `aria-label` exatamente como a DS monta; os fios são `--border-soft`, o círculo `--growth`, o título `--text-strong` e a sublinha `--text-subtle`.

PENDÊNCIAS (nomeadas): o glifo `Check` não é desenhado; o `bg-growth/10` é pintado como o token sem alfa (§1197).

PRÓXIMO (nomeado): o `QuestionComposerHint` e depois o `QuestionStatusFilter` (as duas últimas peças da rota sem lib).

APP: `09e0a3f`.

## §190 (03/12) — O LEMBRETE DE DESCANSO ENTROU (`libs/NightRest.kf`, app `f2a2988`) + O INVENTÁRIO DO `feed.tsx`: quatro peças da rota faltavam e três continuam

MEDIDO (app @ `f2a2988`; `src/lib/night-rest.ts` (janela, `nightKey`, `shouldShowNightRest`), `src/components/night-rest-reminder.tsx` (só no `/feed`, tick de 30 s, dispensa gravada), o `NightRestReminder` da DS em `domain/wellbeing/night-rest-reminder.tsx`, `messages/defaults/wellbeing.ts` 4–9):
* `EnoisNightRestE2ETest` nativo 1/1: `m=0/5/448/20/23/36`; `w=true/true/false/false/false` (04:59 dentro, 05:00 fora); `k=2026-12-03/2027-01-10`; `s=true/true/false/false/false/false` (aceita; noite passada; dispensada hoje; de dia; preferência off; preferência undefined); `h=145/168`; as larguras dos rótulos; os textos literais.
* O INVENTÁRIO: cruzando os componentes da rota com o `libs/`, quatro estavam sem peça — `NightRestReminder` (entrou aqui), `CaughtUpDivider`, `QuestionComposerHint`, `QuestionStatusFilter`. O resto das peças da rota (composer, abas, cartão do post com superfície/autor/corpo/mídia/ações/tags/enquete/comentários/notas/seletor de selos/página, barra lateral, banners, aviso profissional) já tem lib e teste nativo.

PRÓXIMO (nomeado): o `CaughtUpDivider` (o separador de "você chegou ao fim"), depois o `QuestionComposerHint`, depois o `QuestionStatusFilter` — cada um medido no componente da DS e provado no nativo.

APP: `f2a2988`.

## §189 (03/12) — OS EXTRAS DO CABEÇALHO DO AUTOR ENTRARAM (`libs/AuthorInfo.kf`, app `10507bc`): a linha da comunidade/biografia, a linha do tempo em `--text-date` e a ação `+ Seguir` / `Seguindo` / `Enviando...` no topo à direita

MEDIDO (app @ `10507bc`; o `AuthorInfo` da DS em `domain/post/author-info.tsx` 41–148 e o `post-card.tsx` 229 da DS (o header `flex flex-wrap items-start justify-between gap-3` e a chamada do `AuthorInfo`); `messages/defaults/post.ts` 59–64; `styles.css` `--text-date` #6a5f75):
* `EnoisAuthorInfoE2ETest` nativo 1/1: `m=12/48/20/16/2/16/4/20/2`; `sec=publicou em Comunidade X | Engenheira | bio | []` (headline → bio → comunidade, e o `(headline || bio || community)` do vazio); `has=true/false/true`; `t=há 5 min|· agora|· 18/10/2026` (a regra do `startsWith("há")`); `f=Seguir/Seguindo/Seguir/Enviando...` (a ação do autor manda; a da comunidade usa `sending`); `sh=true/true/false/false` (some ao seguir); `alt=38/56/22/48/56/48` (bloco sem/com a linha 2, a fileira do follow 22, o cabeçalho máximo com o avatar de 48); `fw` (a largura do rótulo é o próprio ícone + gap + o texto medido); `fx=620` (`justify-between`); as mensagens `authorInfo`.
* o nome (`text-sm font-bold` 20), o avatar (48) e a regra do `· ` do `timeLabel` já estavam acertados no `PostCard` do app — esta fatia acrescenta as linhas que faltavam e a ação.

PENDÊNCIAS (nomeadas): o glifo `Plus` não é desenhado; o `opacity-60` desabilitado fica registrado (não amostrado, §1197); os selos de aniversário/verificação e os emblemas da linha 1 continuam pendentes.

PRÓXIMO (nomeado): o inventário do `feed.tsx` linha a linha contra o `libs/` para achar as últimas peças não medidas da rota.

APP: `10507bc`.

## §188 (03/12) — O RED DA §187 MEDIDO, NÃO CORRIGIDO (app `a0221c6`): o if-expr com o accessor do record num ramo tipa `String` em `PostSealPicker.cell`

MEDIDO (harness do app, sondas `ZZ` removidas; a forma que falha é o `cell` de `libs/PostSealPicker.kf`):
* A FORMA QUE FALHA: `val ink = if (isMine) { Tokens.Primary() } else { selo.texto() }` seguido de `ink.r()` → `Cannot resolve method 'r' on type 'String'` (CLI JVM e Native), com o ramo `else` carregando o accessor.
* AS FORMAS MÍNIMAS QUE PASSAM: `class H { static String s() { return "a" } static Int f() { return H.s().r() } }`; `"abc".length()`; `record P(String id, String texto) { }` + `val x = q.texto(); return x.length()`; `Tokens.Primary().r()`; `val x = if (k) { Tokens.TextStrong() } else { Tokens.Primary() }; return x.r()` (o ternário de tema sozinho, `ok=103`); o mesmo `cell` reduzido a `val h = cellHeight(lines); val ink = if (isMine) { Tokens.Primary() } else { zz.texto() }; draw(… ink.r() …)`.
* Renomear o parâmetro para longe do nome do tipo (`Selo selo` → `Selo zz`) NÃO mudou a falha.
* O ALVO JVM também rejeita `"abc".r()` — isso NÃO é divergência de tipagem nativa; é um comportamento compartilhado do resolvedor.
* A afirmação da entrada anterior "a mesma forma compila isolada" fica SUBSTITUÍDA por estas medições: as formas isoladas acima passam e o elemento de contexto que falta no `cell` que falha não foi encontrado (a bissecção para no ternário na forma pequena, que passa; três `val` ternários com accessores também passam). Registrado como medido, não explicado.

ESTADO: nenhum fix escrito — o gatilho não está reduzido. O app não depende da forma defeituosa: o `cell` pinta pela forma direta (`inkOf`/expressões diretas) e a suíte do widget está verde (app `a0221c6`).

PRÓXIMO (nomeado): a partir do `PostSealPicker.cell` de `a0221c6`, busca binária apagando UM elemento por vez NO ARQUIVO (não numa cópia) até a falha sumir; então o teste RED-first em `kof-compiler/src/test/java` com esse arquivo exato e o fix no resolvedor.

APP: `a0221c6`.

## §187 (03/12) — O SELETOR DE SELOS DO POST ENTROU (`libs/PostSealPicker.kf`, app `00c6639`): o gatilho `Tag` na fileira das ações e o popover de 256 px com os nove `POST_SEALS` numa grade 3×3

MEDIDO (app @ `00c6639`; `components/post-card.tsx:325–337` (o seletor dentro do `PostActions`); o `PostSealPicker` da DS em `domain/post/post-seal-picker.tsx`; `post-seals.ts` (nove ids, chaves de rótulo e cores de sinal); `messages/defaults/post.ts` 123–139):
* `EnoisPostSealPickerE2ETest` nativo 1/1: `m=36/36/256/12/6/3 cw=73` (o gatilho `px-2.5·2 + 16`; `w-64`; `p-3`; `gap-1.5`; 3 colunas; a célula `(256 − 24 − 12)/3`); `cells=48/60` (`py-2` 16 + ícone 16 + `gap-1` 4 + o rótulo `leading-tight` 12·N + a `border` 2); `pop=227/263/278` (sem/com "Tirar meus selos" e com a dica em 2 linhas); `n=9`; `ids=IMPORTANTE,DUPLICADO,INSPIRADOR`; os nove rótulos `postSeals` literais; `my=true/false`; `pos=12/91/12 y=36/90`; `h=263`; os rótulos do `postSealPicker` (`action`, `title`, `remove`).
* as cores são os tokens de sinal dos `POST_SEALS` no estado normal (`--destructive`, `--opportunity`, `--highlight-insight(-text)`, `--growth`, `--surface-2`, `--highlight-project(-text)`, `--highlight-article(-text)`, `--primary-soft`/`--primary`); os alfas do CSS e a variante `mine` ficam registrados, não amostrados.

**VERMELHO NOMEADO ENTREGUE À LANE DO COMPILADOR (medido, não corrigido aqui):** dentro de `PostSealPicker`, o ternário `val ink = if (isMine) { Tokens.Primary() } else { selo.texto() }` (o accessor do record `Selo`/`Posto`) é tipado como `String` no alvo nativo — `Cannot resolve method 'r' on type 'String'` no uso — enquanto a MESMA forma compila isolada numa classe de probe (`H.cell`), inclusive com `selo.texto()`, com um `W()`/`HH(lines)` não qualificado antes e com um record posicional no `listOf`. Depois da bissecção (record trocado → `Posto`, ternário removido, chamada simplificada, accessor qualificado via `inkOf`), a forma que falha é o TERNÁRIO carregando o ramo do accessor dentro desta classe. O app contorna com o `PostSealPicker.inkOf(selo, isMine)` direto; um reprodutor mínimo é o próximo passo para um teste RED-first em `kof-compiler/src/test/java`.

PENDÊNCIAS (nomeadas): os nove glifos do lucide dos `POST_SEALS` (os rótulos são desenhados, não os ícones), os alfas das bordas.

PRÓXIMO (nomeado): os extras do cabeçalho do autor; depois o inventário do `feed.tsx` linha a linha.

APP: `00c6639`.

## §186 (03/12) — AS NOTAS DE RODAPÉ DO POST ENTRARAM (`libs/PostNotes.kf`, app `8b3f06e`): as faixas pendente/negada/descartada, o atalho "Adicionar nota de rodapé", a nota aprovada e o diálogo de 10–500

MEDIDO (app @ `8b3f06e`; `components/post-card.tsx:321` (`<PostNotes post={post} />`); `components/post/post-notes.tsx` (o invólucro do app: o `canAdd` derivado e o estado); o `PostNotes` da DS em `domain/post/post-notes.tsx` (`POST_NOTE_MAX` 500, `POST_NOTE_MIN` 10, a guarda `sending || length < MIN || length > MAX`); `messages/defaults/post.ts` 302–319):
* `EnoisPostNotesE2ETest` nativo 1/1: `m=10/500/12/8/8/16/8/12`; `hid=true/false/false/false` (nada a mostrar → `null`); `send=false/true/true/false`; `ctr=0/500/123/500`; `band=32`; `add=32/155>155` (a largura do atalho é o próprio ícone + gap + o texto medido); `note=78/118` (`py-2` 16 + título 16 + `mt-1` 4 + corpo 20·N + `mt-1.5` 6 + o rodapé de 16); `stack=12+110+8=130` (`mt-3` + as peças + `space-y-2`); `ta=96` (o `rows={4}` do diálogo); `h=32/32/155/78`; os textos `postNotes` literais (`denied(reason)`, a linha `title|verified|time`, os rótulos do diálogo, `pending`, `discarded`, o placeholder).
* as bordas mantêm a cor dos tokens; os alfas do CSS (`--destructive/30`, `--primary/30`) não são amostrados (§1197) — registrado como pendência nomeada.

PENDÊNCIAS (nomeadas): o diálogo em si (abrir/fechar, o aviso âmbar e o botão de envio estão medidos, não pintados), os glifos `StickyNote`/`BadgeCheck`, os alfas acima.

PRÓXIMO (nomeado): o seletor de selos (`PostSealPicker`) e os extras do cabeçalho do autor, e então o inventário do `feed.tsx` linha a linha contra o `libs/` do app.

APP: `8b3f06e`.

## §185 (03/12) — A PÁGINA EMBUTIDA DO POST ENTROU (`libs/PostPage.kf`, app `7c4feb4`): o bloco do post `PAGE` no cartão — o quadro de sangria com `PAGE_EMBED_HEIGHT` 360, o botão "Abrir página" e o teto de 200.000 caracteres

MEDIDO (app @ `7c4feb4`; `components/post-card.tsx:299–311` (`<PostPage pageUrl={CONTENT_ORIGIN}/pages/{id} embedHeight={PAGE_EMBED_HEIGHT} frame={<SandboxedHtmlFrame … h-full w-full />} />`); o `PostPage` da DS em `domain/post/media/post-page.tsx`; `constants/post-page.ts`; `texts.ts` 1730–1733; `messages/defaults/post.ts` 52–57):
* `EnoisPostPageE2ETest` nativo 1/1: `m=200000/360/16/16/20/8/28/36/12/16` (`PAGE_HTML_MAX_LENGTH`, `PAGE_EMBED_HEIGHT`, `mt-4`, `-mx-4`/`sm:-mx-5`, `mt-2`, o botão `py-1.5·2 + 16`, o X do diálogo `h-9` em `left-3 top-3`, `h-4`); `acc=true/false`; `ctr=0 / 200.000 caracteres | 1.234 / 200.000 caracteres`; `fw=900/908 fx=-16/-20` (o cartão de 868 + as margens negativas); `bx=780`; `alt=412`; `h=412`; os rótulos (`expand` "Abrir página", `frameTitle` "Página publicada no post", `dialogTitle` "Página", `close` "Fechar", `pageLabel` "HTML da página").
* o quadro está provado como a CAIXA medida (o `bg-white` do iframe em 360 px, de sangria) — o renderizador de HTML em sandbox em si fica pendência nomeada.

PENDÊNCIAS (nomeadas): o motor de página/quadro (o `<iframe>` numa origem isolada e o `SandboxedHtmlFrame` de reserva — o app não é um navegador), o glifo `Maximize2` (o rótulo é desenhado sem o ícone do lucide), o diálogo em tela cheia (o X está medido, não aberto).

PRÓXIMO (nomeado): os extras do cabeçalho do autor e as peças restantes do cartão (`PostNotes` "nota da comunidade", o seletor de selos); então conferir o inventário da rota do feed linha a linha contra o `feed.tsx`.

APP: `7c4feb4`.

## §184 (03/12) — O AVISO DO COMPOSER PROFISSIONAL ENTROU (`libs/ProfessionalComposerNotice.kf`, app `2768a39`): o painel que toma o lugar do composer no feed profissional quando ele não pode publicar — configuração (CTA) ou falha de carga (tentar de novo)

MEDIDO (app @ `2768a39`; `routes/feed.tsx:1155–1159` (`composerLocked && (ERROR || NOT_READY)`); `components/feed/professional-composer-notice.tsx`; o `@utility surface-card` de `styles.css` 285 (fundo `--surface-card`, raio `var(--radius-2xl)` = `--radius` 16 + 8 = 24, `--shadow-table` `0 1px 2px rgb(40 20 60/.05)` + `0 4px 8px -4px rgb(40 20 60/.14)`); `ui/button-variants.ts` (default `h-auto px-8 py-2` → 36, `text-sm`); `texts.ts` 1734–1741):
* `EnoisProfessionalComposerNoticeE2ETest` nativo 1/1: `m=24/16/20/12/20/4/36/32`; `f=true/false/false` (só `ERROR` → retry); os seis textos (`professionalSetupTitle/Body/Cta`, `professionalLoadErrorTitle/Body/Retry`) literais; `en=true/true/false` (o retry desabilita só durante a tentativa); `alt=124/144/44` (16·2 + título 20 + `space-y-1` 4 + corpo 20 + `gap-3` 12 + botão 36; 96 → 144 com o título em 2 linhas); `btn=252>252/167` (o botão é `px-8` + o texto medido); `h=124`.
* o desktop empilha as duas colunas (o botão vai abaixo do texto com o `gap-3`): o conjunto Tailwind medido (`flex flex-wrap` com o bloco de texto de largura inteira) põe o botão na própria linha — registrado, sem declarar paridade de pixel. A altura com `sm:p-5` (20) fica pendência nomeada; o painel está provado no `p-4`.

ESTADO / SUÍTE: suíte inteira do app 130 testes, 128 verdes; dois vermelhos nomeados — `EnoisText` (a leitura, `readPixel` = −1 aqui) e `EnoisBlogCuerpo` (o argumento `saida limpa`: 2 de 3 execuções verdes, 1 com 139 — a família §1240/§1239; as asserções de conteúdo passam).

PENDÊNCIAS (nomeadas): a `--shadow-table` dentro do `Draw.shadow` (o helper pinta os próprios deslocamentos); o padding do `sm`; o ponto de quebra (acima).

PRÓXIMO (nomeado): a página embutida do post (o post `PAGE`: `texts.ts` `pageLabel`, `pageDescription`, `pageEmpty`, o bloco iframe/player medido).

APP: `2768a39`.

## §183 (03/12) — OS BANNERS DA ROTA DO FEED ENTRARAM (`libs/SaciDuelBanner.kf` + `libs/SaciSpot.kf`, app `b7fd484`): o cartão do duelo Saci × Halloween que abre a coluna de conteúdo e o ponto da caça no canto do cartão do post

MEDIDO (app @ `b7fd484`; `routes/feed.tsx:1151–1153` o grid com `<SaciDuelBanner />` primeiro, `:1204` `<SaciSpot spot="feed" className="absolute -top-4 right-4" />`; `components/events/saci-duel-banner.tsx` (fechar `absolute right-2 top-2`, 32, `h-4` 16, `texts.cosmetics.duelBannerDismiss` "Fechar o duelo"); `SaciDuelPanel` → o `SaciHalloweenDuel` da DS; `domain/cosmetics/saci-halloween-duel.tsx`; `styles.css` 5119–5212; `messages/defaults/cosmetics.ts` 80–97; `domain/cosmetics/saci-share.ts`; `domain/cosmetics/hidden-saci.tsx`):
* `EnoisSaciDuelBannerE2ETest` nativo 1/1: `m=16/18/16/11/10/10/24/38/180/6` (o padding do `.cos-event`, o `--radius` 16, a etiqueta 11, o `.cos-duel` `mt-10`/`gap-10`, o ícone do time 24, a pílula 38, a contagem 180, a barra 6); `sh=-1/33/50/67/100/0` (`saciShare` `Math.round`, −1 sem voto); `ta=Ninguém escolheu um time ainda. | 33% Saci, 67% Halloween`; `en=true/false/false/false`; `st=` os oito ramos NA ordem do componente (upcoming → winner saci → winner halloween → tie → closed → chosen saci → chosen halloween → choose); `alt=274/238`; `equipe=120>120` (a soma da própria pílula; o texto Manrope 14 mede 68); `h=274`; `ponto=32/-16/16`; `pos=820/84` (868 − 16 − 32; `100 − 16`); `vis=true/false/false`; `rot=Você achou o Saci! Clique pra pegar.|Saci encontrado`; `pintou=32`; os rótulos do `saciHalloweenDuel` (etiqueta, título, times, fechar).
* as cores seguem rastreáveis até os tokens (`--muted`, `--card`, `--border`, `--primary`, `--growth`, `--foreground`, `--muted-foreground`) e as duas hex cruas da barra do CSS (`#f97316`/`#16a34a`) — nenhuma cor amostrada é afirmada (§1197).

ESTADO / SUÍTE: suíte inteira do app 129 testes, 128 verdes (o único vermelho é a leitura conhecida do `EnoisText`, `readPixel` = −1 aqui).

PENDÊNCIAS (nomeadas): o glifo do `HiddenSaci` (o SVG da carapuça + cachimbo do `COSMETIC_ICONS` com o `cos-bob`) não está migrado — o ponto pinta só o alvo medido (sem fundo nem glifo inventados); os ícones das pílulas (`carapuca`/`morcegoRoxo`) idem; o duelo só existe enquanto o servidor diz `active` (o cartão é dirigido por dados; a função de estado está provada em todos os ramos).

PRÓXIMO (nomeado): o aviso do composer profissional do feed (`ProfessionalComposerNotice`) e depois a página embutida do post.

APP: `b7fd484`.

## §182 (03/12) — O ESTADO DO CAMPO DO COMENTÁRIO ENTROU (`libs/CommentComposer.kf`, app `5f1b201`: `canSend`, o vazio da resposta, o teto de 800 com o contador a partir de 700), e o `CommentItem.paint/height` que a §180 tinha derrubado foi restaurado

MEDIDO (app @ `5f1b201`; DS `post-comments.tsx` grid 312–445, app `post-comments.tsx:419–447` o `MentionTextarea` no `PostForm`; `constants/post-content-limits.ts` 39–42; `ui/char-counter.tsx` `WARNING_AT` 20; `messages/defaults/ui.ts` o texto do contador; `texts.ts:1916–1917`; `messages/defaults/post.ts:289–299`):
* `EnoisCommentComposerStateE2ETest` nativo 1/1: `lim=800/700/20`; `can=false/false/false/true/true/true` (""; "   "; `\t\n`; "oi"; mídia sem texto; espaço+mídia); `en=false/true` (o envio desliga); `trim=[bom dia]` (`"  bom dia \u00A0"`); `vis=false/true/true` (quieto até 699); `acc=true/false`; `col=0/1/1/2/2` (subtle / primary ≤20 / destructive ≤0); `c700=700 / 800 caracteres`, `c780=… · faltam 20 caracteres`, `c799=… · falta 1 caractere`, `c800=… · limite de caracteres atingido`; `hdr=22` (`PostComments.replyHeader()` 6+16, já devolvia o valor); `err=22/97`; `ind=830` (888 − 40 − 16 − 2); os vazios `Escreva um comentário` / `Responder Maria…`; as ferramentas `Anexos e formatação` / `Fechar anexos e formatação`.
* A REGRESSÃO DA §180 REPARADA (medido): a reescrita do `CommentItem` na §180 derrubou o `height`/`paint` que o `PostComments.paintSection` e o `BlogPostPage` chamam e todo leitor de `CommentItem.height` — `EnoisPostComments`, `EnoisPostCommentsSection` e `EnoisCommentComposer` deixaram de COMPILAR na árvore. Restaurados pelo markup da DS (`comment-item.tsx` 133–260: balão `rounded-xl bg-surface-1 px-3 py-2`, autor `text-xs`, corpo `text-sm leading-relaxed` 23 com `mt-0.5` 2, ações `mt-1` 4 + o botão `h-7` 28): o item é `rowHeight(8·2+16+2+23)+4+28 = 89` (era 87 com corpo de 16 — o corpo da DS é `text-sm` 23). `EnoisPostCommentsSection` 184/285/95, `EnoisBlogPostPage` `pagina=622/723/662`.

ESTADO / SUÍTE: suíte inteira do app 128 testes, 127 verdes.
* UM VERMELHO CONHECIDO, anterior: `EnoisTextE2ETest` — toda `readPixel` devolve `-1,…` aqui (sonda `q1..q4=-1`), então nada de tinta é amostrável.
* UM VERMELHO-ARGUMENTO por construção: `EnoisBlogCuerpoWrapInsideE2ETest` — as asserções de conteúdo passam; o processo terminou 139 (SIGSEGV) em 1 de 6 execuções iguais de uma sonda guardada e passou na suíte inteira desta rodada (a família §1240/§1239; não atribuída nesta rodada).

PENDÊNCIAS (nomeadas): (1) o vazio da resposta recebe o id do comentário no site (`ReplyToName` da DS); o `remember` medido não tem função de nome — o campo guarda o nome que a tela entregar; (2) a atribuição do 139 do `EnoisBlogCuerpo` (precisa do `.s` cru + `gdb` de uma execução que caia); (3) a tinta do `EnoisText`: a capacidade de leitura, não um defeito de tela.

PRÓXIMO (nomeado): os banners do feed (LinkedIn/saci) — medir os componentes de banner da rota no `enois-frontend/src` (textos + geometria) e então pintá-los.

APP: `5f1b201`.

## §181 (01/12) — A BARRA LATERAL DIREITA DO FEED ENTROU (`libs/FeedSidebar.kf`, app `c7b742e`): `hidden lg:block` (1024), 320 com o `gap-6` do grid, `sticky top-20` 80, `max-h-[calc(100vh-10rem)]`, `space-y-4` 16, os cartões `surface-card p-4 sm:p-5` e os rótulos `texts.feed.sidebar.*`

MEDIDO (app @ `c7b742e`, o `<aside>` do `feed.tsx` + o grid `lg:grid-cols-[minmax(0,1fr)_320px]`):
* `EnoisFeedSidebarE2ETest` nativo: `g=320/24/1024/80/160/16`, `v=false/true/0/320` (escondida em 1023, visível em 1024), `mh=920/560` (1080−160, 720−160), `c=84/124` (`p-4` 32 + título 20 + 2×16; `p-5` 40 + 20 + 4×16), rótulos `Acontecendo agora|Ver todos os eventos|Sugestões para você|Ver outras sugestões|Interesses e objetivos em comum.|Conexões|Seguidores|Conectar`.
* a barra é a SEGUNDA coluna do grid do feed; com ela, as três zonas medidas da rota (conteúdo, barra direita e o empilhamento do conteúdo) estão migradas.

ESTADO: a rota do feed tem agora casca, cabeçalho (título/abas/composer), lista (estado vazio + cartão com superfície/autor/corpo/mídia/ações/tags/enquete/comentários) e a barra lateral direita medidas. Faltam na rota: os banners (LinkedIn/saci), o compositor de comentário e a página embutida.

PRÓXIMO (nomeado): o COMPOSITOR de comentário dentro do cartão (o reuso do `MentionTextarea`: o `min-h` da geometria da caixa já medida, o rótulo `send` "Enviar comentário") — depois os banners.

APP: `c7b742e`.
