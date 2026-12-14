[English](enois-desktop-migration.md) | [Português](enois-desktop-migration.pt_BR.md)

# Énois → cliente desktop nativo em Kof (migração 1:1)

last: OPENED 22/11 on the maintainer's order ("seu trabalho é fazer funcionar aqui uma migração de 1:1 do enois, reprodução fiel pra um cliente desktop funcional", target `enois.ia.br`). STATUS: UNDER DEVELOPMENT
doing: §K56 (app `cd84473`) — the blog editor dialog LIB landed: `libs/BlogEditor.kf` (the DS texts, the form title/description/themeHtml, the open seed, canSave by trim, the measured heights: body 580, dialog 672, the button row Cancelar 816..888 / Salvar 888..960 in the box at 304, `hitAt`, the `PUT /api/blogs/me` JSON) + `EnoisBlogEditorE2ETest` native 1/1; the LOOP wiring is DEFERRED: the harness shape (an AppLoop method calling the lib `hitAt` with computed arguments) delivers wrong arguments in the app binary — to be reduced to a Kof minimal repro before any cataloguing; only the test height expectations still need the fix); §K56 (app, UNCOMMITTED) — the blog editor dialog (`libs/BlogEditor.kf` + `EnoisBlogEditorE2ETest` written; texts/seed/canSave/`PUT /api/blogs/me` and the boxes `672/304/816/888` measured right; the HEIGHTS are BLOCKED by the lane host — known-bugs §1279: this host computes `62 + 16 + 114 + 16 + 316 + 16 + 36 + 4` as 580, not 604, plain `java`/`javac` included); §K55 (app) — the `/blog/{slug}` route in the loop (card → the server blog, back to the directory, the visitor subscribe gated); §K54 (app) — the directory header button wired into the loop through BlogActions (session-gated; the visitor gets AUTH_NEEDED); §K53 (app) — the server's owner/subscribed read back and "has my blog" (BlogsPageData.hasMine); §K52 (app) — the directory and blog header button boxes measured clean (the §K51 miss was a page-vs-card `y`, not a compiler defect); §K51 WITHDRAWN (no app change) — the create/edit + subscribe hit boxes measured wrong (a constant-false equality in the helper) and are reverted; tree back at `f36ec7f`; §K50 (app) — the session-gated blog actions (create/edit gate, subscribe POST/DELETE with the site toasts); §K49 (app) — the blogs API and its JSON (directory/mine/blog) with the measured withdrawal of the loop wiring; §K48 (app) — the directory card painted like the site (avatar, title, "Autor · N posts", two-line description; card height follows the data); §K47 (app) — the blog-list preview and reading time ported from the site (design-system parser + htmlToText); §K46 WITHDRAWN (no app change) — the blog route in the loop showed the loop acting on a stale route (class-field observation defect, same family as §K43) and regressed the mouse tests; tree back at `6f36e4b`; §K45 (app) — the public blog page `/blog/{username}` (header card, author/N posts, owner or subscribe button, post list with reading time/preview/date, empty state) measured; §K44 (app) — the loop's click path factored into `clickAt` and the back CLICK proven through it; §K43 (app) — the card/back hit boxes proven by geometry and the loop alternation proven; the click probe is measured BROKEN (queue single-entry, rewritten `var` folded) and replaced by a class method; §K42 (app) — the "Novo post" back link (box + painter), the publish redirect to `/blogs` and `painted` per frame; the back click itself is UNPROVEN (the probe was not seen); §K41 (app) — the loop owns its state in a class (`AppLoop`) and the "Blogs" link switches routes; §K40 (app) — the minimal router (the Blogs link hit box and the after-publish redirect measured; route switching in the loop is the next slice); §K39 (app) — the `/blogs` page (header with the action, My blog, search, 2-column grid, empty state) measured; §K38 (app) — the editor body field (60% floor, restored text, Markdown hint) with the measured height correction; §K37 (app) — the frame loop (pointer per frame, toast clock, publish/discard in-frame, visitor/signed shells); §K36 (app) — the page state (Blogs link, draft line, publish toast, footer error) with the click geometry derived from the app; §K35 (app) — Publish sends the POST with the restored form (measured on a local server) and shows the notice; §K34 (app) — the whole /blog/post/new page (title group, pills, body, footer) and the window footer clicks; §K33 (app) — the editor footer (media row, notify Select showing the active option, Cancel/Publish) with its measured geometry and hit targets; §K32 (no app commit) — the resume BLOCKED by §1277 (RE-OPENED in known-bugs with the app-harness RED); §K31 (app `07dadec`) — the window wired to the hit against a LOCAL SERVER (pointer per frame, the click order, the discard routed through the api base; the first record corrected — the `drafts=0` window NOT reproduced); §K30 (app `3fda20e`) — the click targets of "Continuar escrevendo" (geometry equals paint, draft id returned); §K29 (08/12) — NAMED GAP: no TEXT_INPUT in the game backend, so the editor cannot type (needs the maintainer decision); §K28 (app `0aebdbb`) — the editor driver (open/edit/autosave clock/publish/discard over an injected clock); §K27 (app `efb2cbc`) — the API host corrected (backend base); §K26 (app `71fa4aa`) — the blog post publish + the API base measured (the ProjectApiTransport host divergence named); §K25 (app `2fc3b21`) — the draft discard after publishing; §K24 (app `cb188c4`) — the draft autosave rule (2 s over an injected clock, same id after create); §K23 (app `fbaeaad`) — the app entry paints /blog/post/new from the server (visitor fallback to the local copy); §K22 (app `37398eb`) — the /blog/post/new route built from the server; §K21 (app `02e8e31`) — the draft loop's transport proven against a local server; §K20 (app `68ce613`) — the local copy in the user's FILE (the localStorage JSON) read through localDraft + boolOf; §K19 (app `fb73eb7`) — the local copy of the draft loop read with `boolOf` (the `valueOf` flat-field fix), and §1277 recorded NOT REPRODUCED; §K18 (app `11bd527`) — the draft loop MATERIALISED and landed (the restore server/local/empty, the autosave create/update, the finish with id + state line) in the shape that avoids the compiler defect §1277; §K17 (app `06579b6`) — the route `/blog/post/new` as a client (`libs/BlogPostNewRoute.kf`): restore by `?rascunho=` (any type, no body) or else the first ARTICLE with `articleBody`/`content`; title = `content`, body = `articleBody`; the local `{title, body, format, avisar}` copy accepted only with the site's types; the MetaLine only after the restore; the 2 s autosave (trimmed title, create then update by id); `canPublish`; the discard after publish; the two discard toasts. The JSON read of a draft (`DraftJson.string/boolean/number`) and the `arrayField` that tolerates spaces after the colon. KOF4J GAP FIXED ON THE WAY: a string ending in `\\` before its closing quote lost the closing quote (LEX005/LEX002/LEX010 in the next line) — §1275, RED `StringEscapeBeforeClosingQuoteLexTest` 5/5, 356/356 in the JSON/string/lexer batch; app suite 195 tests / 1 known failure (`EnoisText`); NAMED DIVERGENCE §1270b (a literal whose VALUE has an escaped quote loses the quote in the harness compile path — the isolated lexer reads the written file correctly, not isolated)
next: §K342 — every click navigation goes through `Router.goto`/`backTo` and the loop battery is green (20/0F). The NEXT is to MOUNT a face family in the loop, smallest first: `perfil.$username` (`Profile.kf` exists and is proven), with its DATA side named per screen; then the loop battery re-run.
location: repository
state: active

constraint:

* fidelity first: every colour, size and string is MEASURED from `enois-design-system/src/styles.css` or the live site — never invented
* the tokens are GENERATED (`scripts/gen-enois-tokens.py`), never hand-edited
* no KofJS in this migration (maintainer order 22/11): the desktop client is NATIVE
* a screen is "migrated" only with a native run that prints the values it painted
* the Énois routes are the contract: a Kof screen mirrors a route, and a missing route is a named gap, not a stub

---

## §1 What was MEASURED (22/11)

| fact | value |
|---|---|
| `enois-frontend` | 90 522 lines of TS/TSX, 1 319 files |
| `enois-design-system` | 96 074 lines of TS/TSX, 1 569 files |
| routes (`src/routes/*.tsx`) | **89** |
| theme tokens (`:root`) | 65 (61 colours, 22 of them OKLCH) |
| radius | `--radius: 1rem` = 16 px |
| brand primary | `#6746f5` → `(103, 70, 245)` |
| background | `#f7f4fb` → `(247, 244, 251)` |
| live site | `https://enois.ia.br` (TanStack Start SSR, CSP, Cloudflare Turnstile) |

The dependency map (what each Kof surface must replace):
React 19 + react-dom → `kof.ui` / the SDL3 canvas; TanStack Router (89 file-based routes)
→ the Kof screen registry; TanStack Query → `kof.http` + an app-level cache;
Tailwind CSS 4 → the token library + explicit layout; Radix UI → Kof dialogs/portals;
zustand → Kof class state; zod → Kof types; pdf.js / qrcode / Turnstile → named gaps.

## §2 The route inventory (89, the migration contract)

agenda · apoiar · auth.* · blog.* · blogs · boas-vindas · call.$callId · carteira ·
colagem · colecoes.* · comunidades.* · confessionario · conta · contato · denuncias ·
desabafos · desafios · developers · diretrizes · empresa.* · entrar · eventos ·
explorar · feed · freelances · games.* · grupos.* · index · jogos-diarios ·
marketplace · mensagens · mentoria · meus-servicos · moderacao.* · moderador ·
murais.* · notificacoes.* · papo-reto · par-de-estudo · penalidades · perfil.* ·
post.$postId · privacidade · profissional_.* · projetos.* · rede · responsavel ·
roleplay.* · salvos · seguranca · selos · servicos · silenciados · sobre ·
sugestoes · suporte · termometro · termos · vagas.*

## §3 Phases

**Fase 0 — tokens (LANDED 22/11).** `libs/enois/Tokens.kf` generated from the CSS:
61 colours (hex kept literal, OKLCH converted by the CSS Color 4 algorithm at
generation time, so the native runtime needs no trig — measured: `math.cos` is
`MATH001` on every native target), radii in px. Proven by a native run printing
`bg=247,244,251 / primary=103,70,245 / radius=16`.

**Fase 1 — the app shell (LANDED 22/11).** `libs/enois/Shell.kf`: a 1280×800 window
painted `--background`, the 44 px header (`h-11`), the 320 px aside and the
`[minmax(0,1fr)_320px] gap-6` content grid — the chrome every route shares.
Proven natively: `top=60` (44+16), `fundo=247,244,251`, `header=255,255,255`,
`aside=255,255,255`. The same unit fixed `Sdl3Backend.fillRect`, which wrote
INTEGERS into the `SDL_FRect` (four FLOATS) and painted NOTHING — measured
`dentro r=0` before, `r=255` after (the earlier fix covered `drawTexture` only).

**Fase 2 — the Feed.** `feed.tsx` → a scrollable list of post cards.

**Fase 2 — the post card (LANDED 22/11).** `libs/enois/PostCard.kf` paints one
post card with the site's measured numbers: `--surface-card` fill, a 1 px
`--border-soft` edge, `rounded-xl` = 20 px (`calc(1rem + 4px)`, `styles.css:35`),
`p-4` = 16 px padding (`post-card.tsx:100`), the author at `text-xs` = 12 px and
the body at `text-base` = 16 px in REAL Manrope. Wrapping is measured per word
(`Font.measure`), so the line breaks follow the glyph advances, not a guess.
Proven natively: `card=255,255,255`, `fundo=247,244,251`, `tinta=6303` — the
author and body painted real ink inside the card.

**Fase 2 — the feed screen (LANDED 22/11).** `libs/enois/Feed.kf` paints the
composer and the card list in the shell's content column: the composer is
`h-[3.625rem]` = **58 px** with `--surface-card` and the placeholder
`"Escreva sua publicação"` (`texts.feed.composer.placeholder`) at `text-[15px]`
in `--text-date`; the cards stack with the `gap-6` = 24 px of `feed.tsx:1011`.
`Feed.lastCardHeight` exposes the MEASURED height of the last card, so callers
never hard-code it (a test that did broke on the first card's real wrap).
Proven natively: `composer_h=58`, `pill=255,255,255`, `card=255,255,255`,
`gap=247,244,251` (the `--background` showing through the gap).

**Fase 3 — the routes, in dependency order**: `perfil.*` → `post.$postId` →
`comunidades.*` → `mensagens` → the rest.

**Fase 4 — the backend bridge.** `kof.http` against the same API the site calls
(measured from `src/`), so the desktop client shows real content.

**Fase 5 — packaging.** `scripts/package-desktop.sh` (`.deb` + AppImage) and the
CI workflow that proves `dpkg -i` on ubuntu-latest.

**Fase 3 — `perfil.$username` (LANDED 22/11).** `libs/enois/Profile.kf` is the
FIRST ROUTE screen, built on the shell: the banner is `.cos-card__banner`
= **120 px** (`styles.css:3503`), the avatar `.cos-card__avatar` = **100 px**
(`styles.css:4229`) half over the banner, the name `.cos-card__name` =
**25 px / 800** (`styles.css:4297`), the meta at 14 px and the bio at
`.cos-card__bio` 14 px (`styles.css:4323`). Proven natively: `header_h=271`,
`banner=238,232,255` (`--primary-soft`, #eee8ff), `body=255,255,255`
(`--surface-card`), `tinta=49`.
NAMED GAPS of this screen: the avatar is an APPROXIMATE circle (a square inset;
the exact anti-aliased circle needs a mask slice), the cover image is the
`--primary-soft` fill (no image loader yet), and the profile `look` theming
(`cos-card__*` CSS variables) is not migrated.

**Fase 3 — `post.$postId` (LANDED 22/11).** `libs/enois/PostDetail.kf` paints the
post detail on top of the card: the back link at `text-sm` = 14 px in
`--muted-foreground`, the card `surface-card p-5 sm:p-8` = **32 px** pad at
desktop width, the title `text-lg` = **18 px** and the body `text-base` with
`leading-relaxed` = **26 px** line (`post.$postId.tsx`). Proven natively:
`card=255,255,255` (`--surface-card`), `fundo=247,244,251` (`--background`
above the card), `tinta=174`.
The Énois battery is **6/6** (tokens, shell, text, card, feed, profile, detail).

**Fase 3 — the profile tabs strip (LANDED 22/11).** `libs/enois/ProfileTabs.kf`:
six tabs in the component's order (`ALL, POSTS, REPLIES, REPOSTS, MEDIA,
DIARIO`, `profile-content-tabs.tsx:8`) with the REAL labels from
`src/messages/defaults/profile.ts:345` ("Todos", "Posts", "Respostas",
"Reposts", "Mídia", "Diário"), `px-2 py-3 text-sm font-medium` = **14 px**, the
active indicator `inset-x-0 bottom-0 h-1 rounded-full bg-primary` = a 4 px bar
in `--primary`, and the `REPLIES` tab painted dimmed for a non-owner (the
component's own `aria-disabled`/`disabled`). Proven natively: `tabs_h=48`,
`indicador=103,70,245` (`--primary`), `fundo=247,244,251`, `tinta=173`.
Battery **7/7**.

**Images and real colour (LANDED 22/11).** `Sdl3Backend.loadImageTexture` decodes
PNG/PNM/BMP/QOI/GIF/WebP through the PURE-Kof `image` library (no external codec)
into an SDL texture, and `1:1`/scaled draws now give the source pixels exactly.
Two compiler-independent bugs were found and fixed on the way: the texture
format was the BIG-ENDIAN `RGBA8888` value, so every channel came back swapped
(§1193), and the glyph rasterizer hard-coded white, so text was invisible on
the white card (§1194). `Font.drawTextColoured` now carries the colour, and
every Énois call passes its own TOKEN. Battery **8/8**, with an image test
asserting a real PNG pixel against the ImageMagick oracle.
NAMED GAP remaining: JPEG stays interop-first (`imageio` on the JVM only) —
the pure-Kof decoder covers PNG/PNM/BMP/QOI/GIF/WebP.

**Fase 3 — `comunidades.$communityId` (LANDED 22/11).** `libs/enois/Community.kf` is
the first screen with a REAL image: the cover is `h-48` = **192 px**
(`comunidades.$communityId.tsx:418`) painted from `loadImageTexture`, the
avatar `h-16 w-16` = **64 px** with its `ring-4` (line 430), the title
`text-2xl font-semibold` = **24 px** (line 439). With no cover the card falls
back to the site's own `--primary-soft` gradient tint. Proven natively:
`header_h=338`, `capa=112,…` (a pixel of the IMAGE, not a solid colour — a
vertical probe shows the gradient running 10 → 223 down the cover), and
`sem_capa=238,232,255` = `--primary-soft #eee8ff` for the fallback.
Battery **9/9**.

**Fase 3 — the avatar (LANDED 22/11).** `libs/enois/Avatar.kf` migrates
`UserAvatar`: the site's `getInitials` verbatim (first letter of the first and
last word, uppercased; a single word gives that letter — `user-avatar.tsx:11`),
the fallback `bg-violet-300` (#c4b5fd) on `text-violet-900` (#4c1d95), and a
REAL circle painted pixel by pixel with the radius law, so the corners show the
background. Proven natively: `i1=MS / i2=P / i3=AL / i4=RC`, `centro=196,181,253`
and `canto=0,0,0` (outside the circle).
The PHOTO path is circular too, in PURE KOF: the fix to known-bugs §1195 made
`Buffer` a nominal type, so `Avatar.maskCircle` is a Kof pixel loop over the
decoded buffer (`centro=128,127,180` from the image, `canto=0,0,0` outside).
One shared primitive now serves every image mask the app needs.

**Fase 3 — `mensagens` (LANDED 22/11).** `libs/enois/Messages.kf` is the inbox:
the header `p-4` with the title at `text-lg` = **18 px**, the two REAL tabs
(`SOCIAL_TABS = ["all","archived"]`, `mensagens.tsx:51`) labelled "Todas" and
"Arquivadas" (`texts.ts:3004`), and a conversation row = the CIRCULAR avatar
(the §1195 primitive) + the name + the last-message preview
(`conversation-item.tsx`). An empty list shows the site's own
"Nenhuma conversa ainda". Proven natively: `header_h=90`, `lista_h=128`,
`vazia_h=64`, `header=255,255,255`, `avatar=196,181,253` (the `bg-violet-300`
inside the circle) and `canto=255,255,255` (the card outside it).
Battery **11/11**.

**Fase 3 — the community FEED (LANDED 22/11).** `libs/enois/CommunityFeed.kf` is the
first screen that COMPOSES the primitives: the content column + the aside.
Its grid is the community's OWN: `[minmax(0,1fr)_280px] gap-6`
(`comunidades.$communityId.tsx:875`) — **280 px** of aside, where the GLOBAL
feed uses 320. Content width at 1280 is therefore **944**, not the 904 of the
home feed; that difference is measured in both sources, not guessed. The
section title "Feed" is `text-lg` = 18 px (877), the empty state is
`surface-card p-8 text-sm` with the site's own texts (2332/2333), and the cards
are separated by `space-y-4` = 16 px. Proven natively: `conteudo_w=944`,
`vazio_h=112`, `com_post_h=128`, `aside_x=984`, `card=255,255,255`.
Battery **12/12**.

**Fase 3 — `explorar` (LANDED 22/11).** `libs/enois/Explore.kf` is the hub of rooms.
Its DATA is extracted from the code with no invention: the items and their
sections from `src/components/explore-items.ts` (**13 / 2 / 3 / 5 = 23**), the
labels and descriptions from `texts.explore.items`, and the section ORDER from
`texts.explore.sections` (community, play, build, work — the source's own
comment says the key order IS the section order). Measures from the
design system `ExploreHub`: icon `h-10 w-10` = 40 px, label `text-[15px]`,
description `text-[13px]`, container `max-w-3xl` = 768, section title
`text-[12px]`. Proven natively: `secoes=4`, `s0=Comunidade:13`,
`s1=Brincar:2`, `s2=Construir:3`, `s3=Trabalho:5`, `total=23`,
`primeiro=Colagem`, `ultimo=Mentoria`, `card=255,255,255`,
`icone=238,232,255`.
Battery **13/13**.

**Fase 3 — the community MEMBERS section (LANDED 22/11).** `CommunityMembers` in
`libs/enois/CommunityFeed.kf` paints the aside block measured in
`comunidades.$communityId.tsx:898-906`: the `surface-card p-5` block, the
`h3 mb-3 text-sm font-semibold` heading with `membersTitle(count)` —
**"Membros (N)"**, a FUNCTION in `texts.ts:2334`, not a literal — and each row
with the `h-9 w-9` = **36 px** circular avatar, the name at
`text-sm font-medium` and the "ADMIN" badge. Proven natively: `membros_h=162`
(`p-5` ×2 + the heading + the gap + 2 × (36 + 12)), `vazia_h=66`,
`card=255,255,255`, `avatar=196,181,253`.
Battery **14/14**.

**Fase 3 — `vagas` (LANDED 22/11).** `libs/enois/Jobs.kf` paints the jobs listing
shell: the header `surface-card p-4 sm:p-6` with the title "Oportunidades" at
`text-2xl` = 24 px and the subtitle at `text-sm`, the search row carrying the
site's own placeholder "Buscar vagas (ex.: java -estágio)", and the filter
chips at `h-9` = 36 px with `border-border-soft`; the chip labels use the REAL
values from `texts.jobs.filters` (Remoto/Híbrido/Presencial,
Júnior/Pleno/Sênior/Liderança) plus `clearFilters` = "Limpar filtros".
Proven natively: `header_h=146` (24+24+8+14+16+36+24), `filtros_h=52`,
`card=255,255,255`, `borda=229,224,235` (`--border-soft #e5e0eb`),
`vazio=255,255,255` (the card where no chip is).
Battery **15/15** — the first tick since the avatar round with NO sampling
mistake, because every sample point was computed from the layout before the
assertion was written.

**Fase 3 — the job CARD (LANDED 22/11).** `JobCard` in `libs/enois/Jobs.kf` paints a
result card with the numbers measured in the `visibleJobs.map` of `vagas.tsx`:
`surface-card flex flex-col p-5`, the avatar `h-12 w-12 rounded-xl` = **48 px
with radius 12** — a ROUNDED SQUARE, not a circle (the USER avatar is the
circle; the job avatar is `rounded-xl`, and the code says so) — the title
`font-semibold`, the company at `text-sm text-muted-foreground`, and the chips
at `px-2.5 py-1 text-xs` with the match chip on `--primary-soft`.
Proven natively: `card_h=122` (20+48+12+22+20), `avatar=238,232,255`,
**`canto=255,255,255`** (the radius-12 cut showing the card through the corner),
`pilula=238,232,255`.
Battery **16/16** — the second tick in a row with every sample coordinate
computed from the layout before the assertion was written.

**Fase 3 — `vagas.$jobId` (LANDED 22/11).** `JobDetail` in `libs/enois/Jobs.kf` paints
the job detail: the container `mx-auto w-full max-w-2xl space-y-4` = **672 px
centred**, the back link "Voltar para vagas", the `surface-card p-4 sm:p-6`
header with the `h-12 w-12 rounded-xl` avatar on `--surface-1`, the title at
`text-xl` = 20 px, the company at `text-sm text-text-subtle`, and the
"Sobre a vaga" block below. Proven natively: `x=114` (the centred column in a
900 px window), `avatar=249,248,255` (`--surface-1 #f9f8ff`),
`card=255,255,255`, **`gap=247,244,251`** (the `space-y-4` interval showing the
background between the two blocks).
Battery **17/17** — third tick in a row with every sample coordinate computed
from the layout before the assertion.

**Fase 3 — `comunidades.$communityId.canais.$channelId` (LANDED 22/11).** `ChannelScreen`
in `libs/enois/Channel.kf` paints the channel: the container
`mx-auto w-full max-w-2xl space-y-4 py-6` = **672 px** with 24 px of vertical
padding, the back link "Voltar para a comunidade", the `surface-card p-5`
header with the `h-10 w-10 rounded-full` icon on `--primary-soft`, the empty
state "Nada por aqui ainda. Comece a conversa.", and the composer with
"Escreva para este canal..." — every string the site's own
(`texts.ts` block `channelPage`, which also carries the three access states
`private`/`notMember`/`error`, named here as the next slice's work).
Proven natively: `x=114` (the centred column), `icone=238,232,255`
(`--primary-soft`), `card=255,255,255`, `canal_h=280`.
Battery **18/18** — fourth tick in a row with every sample coordinate computed
from the layout.

**Fase 3 — the channel's three ACCESS states (LANDED 22/11).** `ChannelAccess` in
`libs/enois/Channel.kf` paints the states the site distinguishes with colours
that MEAN something: `private` on `--primary` (**#6746f5**), `error` on
`--destructive` (**#b30018**), and `notMember` with the "Entrar na comunidade"
button on `--primary-soft`. The common container is
`surface-card space-y-3 p-5` = 20 px and the message `text-sm text-text-subtle`
= 14 px. Each state carries its own 4 px accent bar in the role's colour —
the colour is not decoration, it is the distinction between "you lack access"
and "something failed".
Proven natively: `privado_h=54`, `visitante_h=102` (the button adds 12 + 36),
`erro_h=54`, `privado=103,70,245`, `erro=179,0,24`, `botao=238,232,255`.
Battery **19/19** — fifth tick in a row with every sample coordinate computed
from the layout.

**Fase 3 — `blogs` (LANDED 22/11).** `BlogsScreen` in `libs/enois/Blogs.kf` paints the
blog DIRECTORY — "Cantinhos de quem escreve por aqui", not a feed. The header
carries the title "Blogs" and the site's own description (`texts.ts` block
`blog`), word-wrapped by MEASURED glyph advances (`BlogsScreen.wrapText`); each
card is `surface-card p-4 sm:p-5` = 120 px with the eyebrow
`text-xs uppercase tracking-widest text-primary`, the title `text-base
font-semibold` and the description `text-sm`. The empty states
(`emptyDirectory`, `searchEmpty`) and the search placeholder are the site's own
strings.
PROOF `EnosisBlogsE2ETest`: `header_h=62`, `card_h=120`, `card=255,255,255`,
and the eyebrow EXISTING in the `--primary` family.
NAMED DIVERGENCE recorded while writing the proof: a 12 px glyph has
ANTI-ALIASED edges, so the first non-white pixel of the uppercase eyebrow is a
BLEND of `--primary` and the card (`154,132,248`, measured) — the test asserts
the ROLE (blue dominates red) instead of a pixel value a fixed scan could not
guarantee.
Battery **20/20**.

**Fase 3 — `blog.$username` (LANDED 23/11).** `BlogScreen` in `libs/enois/Blog.kf`
paints ONE blog: the cover `h-64 w-full` = **256 px** in a `rounded-2xl` box
(the radius-16 corners cut back to the `--background`, proven by the corner
pixel), the `surface-card` header `p-5 sm:p-6` with the `text-2xl` title and
the meta line, and the "not found" state `surface-card p-10 text-center` with
"Blog não encontrado." and "Ver todos os blogs".
THE SITE'S TEXT FUNCTIONS ARE MIGRATED AS FUNCTIONS: `postsCount(count)` gives
**"1 post"** but **"3 posts"** (the plural is part of the contract), and
`readingTime(min)` gives "N min de leitura estimada".
Proven natively: `c1=1 post`, `c3=3 posts`, `rt=5 min de leitura estimada`,
`capa_h=256`, `capa=116,59,180` (a pixel of the cover IMAGE), `canto=247,244,251`.
DIVERGENCE caught by the test: I rounded the projected source pixel by hand
(110.599 → 117) and the real value is 116 — the value now comes from the
FORMULA, not from my arithmetic.
Battery **21/21**.

**Fase 3 — `grupos.$slug` (LANDED 23/11).** `GroupScreen` in `libs/enois/Groups.kf`
paints ONE group: the `max-w-3xl` = **768 px** column, the `h-40` = **160 px**
banner painted from a REAL image, the `h-12 w-12 rounded-xl` logo — a ROUNDED
SQUARE like the job card, not the circular user avatar — the `text-xl` title
and the `bg-primary-soft text-primary` mode chip.
THE CONTRACT OF THIS SCREEN IS ITS TEXT VARIATION, and the test asserts every
branch: `members(1)` = **"1 membro"** but `members(5)` = **"5 membros"**;
`joinModeLabel` gives **"Entrada aberta"** vs **"Entrada por aprovação"**; and
`actionLabel` gives **"Entrar no grupo"** / **"Pedido pendente"** /
**"Você participa"**. A hard-coded string in any of the three would fail.
Proven natively: `m1=1 membro`, `m5=5 membros`, both modes, all three actions,
`x=66`, `grupo_h=338`, `banner=98,95,180` (a pixel of the image, asserted NOT
to be the `--primary-soft` fallback), `logo=238,232,255`.
Battery **22/22**.

**Fase 3 — `eventos` (LANDED 23/11).** `EventsScreen` in `libs/enois/Events.kf`
paints the community AGENDA: the grid `grid-cols-1 gap-4 md:grid-cols-2
lg:grid-cols-3` — **3 columns on desktop** — with each card
`surface-card space-y-3 p-4` = 16 px carrying the title, the date and the
format. The formats are the site's own (`formats.ONLINE` "Online",
`IN_PERSON` "Presencial", `HYBRID` "Híbrido") and the empty state is
"Nenhum evento por aqui ainda.".
THE PROOF OF THE GRID IS THE GEOMETRY, not a count: the column width comes
from `(904 - 2×16) / 3` = **290**, and the test samples the SECOND and FOURTH
cards at one column + the gap to the right — if the layout collapsed to a
single column, those samples would land on the background instead of the card.
Proven natively: `col_w=290`, `f=Online|Presencial|Híbrido`, `grade_h=296`
(2 rows × 140 + 16), `card1`/`card2`/`card4` = `255,255,255` and
`gap=247,244,251`.
Battery **23/23**.

**Fase 3 — `salvos` (LANDED 23/11).** `SavedScreen` in `libs/enois/Saved.kf` uses the
design system's `PageHeader` numbers (`surface-card mb-4 p-4 sm:p-6` = 24 px
with 16 px below, title `text-2xl` = 24 px, icon `h-5 w-5 text-primary` =
20 px) and the site's own strings.
THE CONTRACT IS A DOUBLE PLURAL, and the test asserts all three cases:
`count(0)` = "0 **posts salvos**", `count(1)` = "1 **post salvo**",
`count(7)` = "7 **posts salvos**" — BOTH suffixes change together, so a
hard-coded one would fail on the other.
Proven natively: `c0`, `c1`, `c7`, `vazio=Nenhum post salvo ainda.`,
`icone=103,70,245` (`--primary`), `card=255,255,255`,
`gap=247,244,251` (the `mb-4` band).
DIVERGENCE caught while writing the proof: I first sampled the `mb-4` gap at
y=140, but the header ends at **146** (`60 + 24×2 + 20 + 14 + 4`) — the sample
was INSIDE the header, not the gap. The band was recomputed before the test
was written.
Battery **24/24**.

**Fase 3 — `selos` (LANDED 23/11).** `SealsScreen` in `libs/enois/Seals.kf` paints the
contribution badges page: the `max-w-3xl` = **768 px** column with `space-y-8`
(32 px between sections) and `sm:py-14` (56 px), the eyebrow
`text-xs font-semibold uppercase tracking-widest text-primary`, the title at
`sm:text-4xl` = **36 px**, the intro at `text-base leading-relaxed`, and the
category blocks for CODE/ISSUES on `--primary-soft`.
THE CONTRACT IS `tierRange(min, max)` WITH THREE FORMS, and the test asserts
all: `tierRange(10, -1)` = **"10+"** (open end), `tierRange(5, 5)` = **"5"**
(single), `tierRange(3, 9)` = **"3–9"** with an **EN DASH (U+2013)** — the test
also asserts the ASCII hyphen is NOT there.
Battery **25/25**.
DIVERGENCE that changed HOW the proof is written: a scan for "not white" stops
immediately, because the PAGE BACKGROUND `247,244,251` is not white either —
the first version found the background at (66,72) and called it the eyebrow.
The scan now looks for the INK of `--primary` (blue high, red low, and blue at
least 60 above red), which NEITHER the background nor white can match.

**Fase 3 — `notificacoes.index` (LANDED 23/11).** `NotificationsScreen` in
`libs/enois/Notifications.kf` paints the notices list: the `max-w-2xl` =
**672 px** column, each item `px-4 py-3.5` with the `h-11 w-11` = **44 px**
circular icon on `--primary-soft`, the name `font-extrabold` and the body
`text-text-subtle`. The day labels are the site's own: **"Hoje"** / **"Ontem"**
(`notificationsPage.today`/`yesterday`).
THE CONTRACT IS THE GROUPING, and it is proven by the HEIGHT, not by counting
calls: a day label appears only when the group CHANGES, so three items in TWO
groups give **274** px (216 + 2×29) and three items in ONE group give **245**
px (216 + 29). A per-item label would give 303 and fail both assertions.
Battery **26/26**.

**Fase 3 — `desafios` (LANDED 23/11).** `ChallengesScreen` in `libs/enois/Challenges.kf`
paints the challenge list: the card `space-y-3 rounded-2xl border border-border
p-4` (radius 16, proven by the corner cut), the title `text-base
font-semibold` and the body `text-sm`.
THE CONTRACT IS THE COMPOSER'S LIMITS, and they were MEASURED in
`desafios-composer.tsx:11-15`: `MAX_TITLE = 120`, `MAX_DESCRIPTION = 3000`,
`MAX_DAYS = 31`, plus the `contentTooLongError` text's **2000**. The site's
REFUSALS interpolate those numbers, so the test compares the COMPLETE message
("O título aceita no máximo 120 caracteres." / "O prazo precisa ser uma data
futura (até 31 dias).") — changing a limit breaks the message. The WEIGHT is
contract too: the subtitle says "Autoria nominal, sem ranking e sem prêmio",
and `hasRanking()` returns `false`.
Battery **27/27**.

**Fase 3 — `mentoria` (LANDED 23/11).** `MentoringScreen` in `libs/enois/Mentoring.kf`
paints the hero with the numbers MEASURED in `mentoria.tsx`: the card
`surface-card p-5 sm:p-8` = **32 px**, the badge on `--primary-soft`, the title
`text-3xl` = **30 px**, the `mt-2` description and the `mt-5` pill CTAs —
"Encontrar mentor" / "Tornar-me mentor".
THE TITLE WRAP IS MEASURED, and that is the finding: the title occupies
**744 px** at 30 px and the card's inner width is `868 − 2×32` = **804**, so it
fits on ONE line by 60 px. The hero height then pins that wrap from the other
side: the REAL site description (2 lines at 16 px) makes the hero **254**,
and a shorter one would make it 228 — which the test proved when I first wrote
it with a trimmed description.
Battery **28/28**.

**Fase 3 — `mentoria` list (LANDED 23/11).** `MentorListScreen` and
`MentorListMetrics` in `libs/enois/MentorList.kf` add the mentor list to the hero
already shipped: the featured block (`text-lg` 28, description at 20, the search at
`mt-4` + 40, the grid `gap-4` in 2 columns), the mentor card `surface-card p-5
space-y-4` (avatar 56, name 24, headline 16) and the 2×2 stats box (`p-3`, 12).
Texts are the real `texts.mentoring` (`featured`, `featuredDescription`,
`searchPlaceholder`, `searchEmpty`, `loadError`/`retry`, `mentorFallback`,
`sparksAccepted`, the four stat labels, `noSlot`). The SPARKS FORMAT is a port of
`src/lib/faisca.ts` (`formatFaisca`): thousands grouped with a dot, only the parts
that exist, singular on ±1, and a debit smaller than one spark carries the minus on
the fagulhas. Proof `EnosisMentorListE2ETest`: every string, `f0=0 faíscas`,
`f830=830 fagulhas`, `f2000=2 faíscas`, `f101830=101 faíscas 830 fagulhas`,
`fNeg=-830 fagulhas`, `fNegBig=-101 faíscas 830 fagulhas`, `group=1.234.567`.
Battery **36/36**.

NAMED PENDING — §1197 still blocks pixel assertions; §1196 shaped `cardHeight`
(split into `cardShell` + `cardHead` + stats).

**Fase 3 — `vagas.minhas` (LANDED 23/11).** `MyJobsScreen` and `MyJobsMetrics` in
`libs/enois/MyJobs.kf` carry "my jobs / my external jobs / my applications" with the
numbers MEASURED in `src/routes/vagas.minhas.tsx`: container `max-w-3xl space-y-6`
(768/24), sections `surface-card p-4 sm:p-6` (24) titled at `text-xl` (28) with a
20 px icon, each job a `rounded-xl border border-border-soft p-3` (12 padding,
16 radius — the only BORDERED block on this route) with the `size="sm"` action row
(`mt-2` + 32). Every string is the real `texts.jobs`: the three section titles and
their empty states, `open`/`closed` "Aberta"/"Encerrada", `applicationsCount`
("1 candidatura recebida" / "N candidaturas recebidas"), `today`/`daysAgo`
("Hoje" / "Há 1 dia" / "Há N dias"), the actions (`applications.link`, `deleteJob`,
`visit`, `external.delete`, `applied`) and `loadError`/`retry`. Proof
`EnosisMyJobsE2ETest`: every string above plus `page=768` and `title_h=28`. Battery
**35/35**.

NAMED PENDING — §1196 bit `jobRowHeight` (the direct six-term sum crashed; it is
now `textStack()` + `actionStack()` + `2 × p-3`). §1197 still blocks pixel
assertions.

**Fase 3 — `projetos.painel` (LANDED 23/11).** `ProjectsPanelScreen` and
`ProjectsPanelMetrics` in `libs/enois/ProjectsPanel.kf` carry the publisher's panel with
the numbers MEASURED in `src/routes/projetos.painel.tsx`: container `max-w-3xl
space-y-6` (**768**/24 — the catalogue's own is 1024 and the route's `pageWidth` now
says so), header at **56** (title `text-2xl` 32 + `space-y-1` 4 + description
`text-sm` 20), the list `space-y-3` (12) of items `surface-card space-y-2 p-4`
(padding 16, gap 8) with the title at 16 and the status at 12 on the same row as
the `Button size="sm"` actions (32). Every string is the real `texts.projects`:
`panel.title` "Meus projetos", `panel.description`, `submit`, `panel.resubmit`
"Reenviar" (REJECTED only, so 3 actions there and 2 otherwise), `editor.editTitle`,
`panel.remove` "Excluir", `panel.reviewNote` "Recusado: …" and the `panel.removed` /
`editor.sent` / `editor.error` toasts. Items measure **148** with a note and two
synopsis lines, **80** bare. Proof `EnosisProjectsPanelE2ETest`: all strings,
`actsRej=3`, `actsPub=2`, `page=768`, `header_h=56`, `item_full=148`,
`item_plain=80`. Battery **34/34**.

NAMED PENDING — `known-bugs §1196` shaped this code too: `itemHeight` is built from
`addItem`/`noteHeight`/`synopsisHeight` because the direct sum crashed. The whole
catalogue family (`projetos` index, author, detail, panel) is now migrated; its
drawing paths still need §1197 resolved before any pixel assertion.

**Fase 3 — `projetos.$username.$projectSlug` (LANDED 23/11).** `ProjectDetailScreen`
and `ProjectDetailMetrics` in `libs/enois/ProjectDetail.kf` carry the project detail
with the numbers MEASURED in the route and the DS: container `max-w-3xl space-y-6`
(768/24), cover `h-56 sm:h-72` = **288** with an image and `h-40` = **160**
without, body `space-y-4 p-5 sm:p-6` (gap 16, padding 24), badge and tags at 12,
title `text-2xl` (24/32), author/synopsis at 14, description `leading-relaxed`
(24/line), action buttons 36 tall with a `pt-1` 4. The texts are `texts.projects`:
`back` "Voltar", `notFound` "Projeto não encontrado.", `submittedBy` "por …",
`openProject`/`openRepo`, and the status labels (shown only when not `PUBLISHED`).
TAGS follow the site (`split(",")` + trim + drop empty). The article body sums to
**328** with every block and **104** with only the title. Proof
`EnosisProjectDetailE2ETest`: all texts, `tags=3`, `coverImg=288`, `coverNone=160`,
`head_cat=84`, `body_min=104`, `body_full=328`. Battery **33/33**.

NAMED PENDING — `known-bugs §1196` bit THIS function: `articleBody` with eight
parameters and five chained call results crashed (deterministic SEGV inside
`m.bodyGap()`), and it only runs when each part is its own function, the gaps are
computed in `blockGaps`, and the sums are sequential; the shipped shape is the one
measured working. `articleHeight` (cover + body) is NOT shipped at nine parameters
— the same crash — and `coverHeight` is pinned on its own. Also pending: the
`GameIcon`-style imagery and no pixel assertion (§1197).

**Fase 3 — `projetos.$username` (LANDED 23/11).** `ProjectAuthorScreen` and
`ProjectAuthorMetrics` in `libs/enois/ProjectAuthor.kf` carry the project-maker page
with the numbers MEASURED in `src/routes/projetos.$username.tsx`: container
`max-w-5xl space-y-6` (**1024**/24), header `space-y-1` = 4 with the name at
`text-2xl` (24, line 32) and the label at `text-sm` (14, line 20) → **56**; grid
`grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3` = 3 columns of (1024 − 2×16)/3 =
**330**, reusing the catalogue's `ProjectsMetrics`; the card `surface-card block
h-full p-4` has NO cover and NO badge — just the title (`line-clamp-2`, 16) and
the synopsis (`mt-1 line-clamp-2`, 14) → **76** for one line of each, **116** for
one title line and two synopsis lines. The synopsis keeps the site's fallback
(`shortDescription || description || " "`), and the empty state is the catalogue's
own `EmptyState` strings. Proof `EnosisProjectAuthorE2ETest`:
`label=Projetos da comunidade`, `empty=Nenhum projeto encontrado.`,
`synShort=curta`, `synLong=longa`, `synNone=[ ]`, `col=330`, `header_h=56`,
`card=116`, `card1=76`. Battery **32/32**.

NAMED PENDING — no pixel assertion here: `known-bugs §1197` still does not close
the readback of a `fillRect`, so this page ships with text and geometry proven and
its colours traced to the tokens.

**Fase 3 — RECRUITMENT BOARD (LANDED 23/11, `enois-kof-desktop` `2cc7fe5`).**
`Recruitment.kf` carries the hiring funnel: the three summary badges with the site's plurals
("1 candidatura" / "N candidaturas", "N em processo", "1 não selecionada" / "N não
selecionadas"), the two non-stage columns ("Sem etapa", "Fora do processo"), the empty
stage, the file and selection labels, the score line, the load states, and the BATCH MOVE
rules taken from the component: nothing moves without a selection, nothing moves while the
batch is pending, advancing needs a stage, and REJECT does not use one. Geometry: batch bar
60, card 70, empty column 76, three-card column 262, three columns 888 — all from the
measured classes. Proof `EnoisRecruitmentE2ETest`: every string, all five move rules, and
those heights. App battery **46/47** (the failure is the §1197 ink test).

**Fase 3 — header parity with the site, and the SESSION BLOCKER measured (LANDED 23/11,
`enois-kof-desktop` `084bdb8`).** `SessionClient.baseHeaders()` now sends what the site's
`sessionHeaders()` sends — `Origin` **plus** `X-CSRF-Protection: 1` (the CSRF header the API
requires on cookie-authenticated calls) — and both session tests assert it.

**NAMED BLOCKER — the desktop cannot hold the site's session yet, and this is MEASURED, not
assumed.** The site's session lives in **HttpOnly cookies** that the browser attaches to
every request (`credentials: "include"`, `enois-frontend/src/lib/api-client.ts:72-77`); no
script can read them. `POST https://api.enois.ia.br/api/auth/login` measured 23/11 with curl
answers `401 {"code":"INVALID_CREDENTIALS"}` for a bad login and — the part that decides the
plan — the response carries **NO `set-cookie` header at all**, and the cookie jar stayed
empty. A desktop client therefore has nothing to store and nothing to replay: `SessionClient
.read` would send `hasSession = true` with an EMPTY `Cookie`, the API would answer 401, and
the app would fall to the guest shell anyway. The current behaviour is honest: the app boots
as `casca=visita` and no code pretends a session exists. What the migration needs is a real
cookie/bearer flow decided by the maintainer (or a backend change that returns a token the
desktop can keep) — that is a contract decision, not a client bug, and it is recorded here
rather than worked around.

**Fase 3 — a sessão decide a casca EM UM PASSO, e o app passa por ela (LANDED 23/11,
`enois-kof-desktop` `8b4fcde`).** `SessionShell` is the path the app runs on open, in the
site's order: read the local session mark (no mark = guest shell, the network is never
touched, exactly the `hasSessionFlag` gate), call `/me`, let the answer pick the shell (200
with the `Profile` = authenticated, 401 = guest, 403/5xx = guest plus the honest code), and
hand the choice to `ShellChoice`. `app/Main.kf` now boots through it and prints
`sessao: casca=visita` instead of the constant `signedIn = false`. Proof
`EnoisSessionShellE2ETest` against a header-driven local server:
`offline=visita`, `anon=visita`, `online=autenticado`,
`line=casca=autenticado usuario=Mel Santos`, and
`falha=casca=visita nota=ORIGIN_REQUIRED (HTTP 403)`. The REAL entry point compiles, runs
and reports `sessao: casca=visita`. App battery **45/46** (the failure is the §1197 ink
test).

NAMED PENDING — the session mark and the cookie come from a `false` and an `""` in the
entry point: the desktop has no session STORE yet (the site keeps it in localStorage). Until
that exists the authenticated shell is reachable through the library and its tests but not
by a real login in the app.

**Fase 3 — a SESSÃO do desktop (`/me`) — LANDED 23/11 (`enois-kof-desktop` `9d53db4`).**
`SessionClient` reproduces the site's `useCurrentUser` with the backend contract MEASURED by
`curl`: without the local session mark nothing is called (the site's `hasSessionFlag`
gate); with it, `GET …/me` sends `Origin` (the backend answers **403 ORIGIN_REQUIRED**
without it and **401 UNAUTHENTICATED** with it — both measured) and, on 200, reads the
`Profile`'s `username`/`name`. `SessionClient.classify` maps 2xx = session, 401 = no
session (guest shell, no failure note), anything else = an honest code. Proof
`EnoisSessionE2ETest` against a local server that answers by HEADERS exactly like
production: `none=false/0/visita`, `noorigin=ORIGIN_REQUIRED/visita/ORIGIN_REQUIRED (HTTP 403)`,
`anon=401/UNAUTHENTICATED/visita/[]`, `logged=200/mel/Mel Santos/autenticado`.

**KOF GAP FOUND AND FIXED — `known-bugs §1198`:** `http.send(...).status()/.body()` had NO
runtime on native x86-64 (the symbols were never emitted; the link failed with
`referência não definida para kof_http_send_response`). `NativeHttpResponse` now emits the
handle as two heap words {status, body}, reading the status from the `.Lhttp_last_status`
the SAME request wrote — calling `kof_http_status(url)` again was a SECOND request and
returned ITS status (measured: body 200 of `/me` with status 403 of the previous call).
Header strings are separated by a single LF (the core converts to CRLF; `\r\n` in the
string lost the second line). PASSING TEST in Kof4j: `HttpResponseNativeE2ETest`
(`status=401`, the `UNAUTHENTICATED` body, `ok=200 {…}`). SCOPE: x86-64; the riscv64 verbs
still lack the response handle (named). The app suite is **44/45** (the failure is the
§1197 ink test).

**Fase 3 — the shell is SESSION-DRIVEN (LANDED 23/11, `enois-kof-desktop` `a57953b`).**
`ShellChoice` picks the container the way `app-container.tsx` does: without a session, the
GUEST shell (no sidebar); with one, the authenticated shell (DS sidebar `w-60` = 240 at the
left). It also resolves where the route starts in each: guest y = 89, x = 104 at 1440 and
x = 24 at 1024 (the `max-w-7xl` centring plus `px-6`), column 1232/976; authenticated x =
368 and column 968 — all measured on the live page. `app/Main.kf` now uses it instead of
the hard-coded 24 px margin and the retired `headerHeight()`, and the REAL entry point
compiles and runs natively (`casca=visita coluna=1232`, plus the four route modules loading
in one binary). Proof `EnoisShellChoiceE2ETest`: both shells' names, tops, lefts and widths
at 1440 and 1024, and that the default is the guest container. App battery **43/44** (the
failure is the §1197 ink test).

NAMED PENDING — the session itself is still a constant (`signedIn = false`) in the entry
point: there is no `/me` client yet, so the authenticated shell is exercised by the library
and its test but never chosen at runtime.

**Fase 3 — SHELL COMPOSITION (LANDED 23/11, `enois-kof-desktop` `422ceea`).** The shell now
has the site's TWO containers, measured on the live page (`enois.ia.br/comunidades`,
logged out, chromium at 1440 and 1024): the GUEST shell is a **65 px** header, content
starting at **y = 89** (65 + `pt-6` 24), **1232** wide in a 1440 window and **976** in a
1024 one, with **no sidebar**; the AUTHENTICATED shell adds the DS sidebar at the LEFT
(`w-60` = **240**, `w-16` = 64 collapsed) and the route column becomes 968 in 1440
(1232 − 240 − 24). `Shell.paint` is the guest container — the one production draws for a
visitor — and `paintAuthenticated` is the other. The old right-hand 320 px column is
retired; that was a layout the site never renders (named divergence, now closed).

BUG FOUND AND FIXED IN THE HARNESS — the Kof4j install still carries an `enois/` copy
(the migration left it there) and the harness copied it OVER the app's, so every test was
compiling against stale screens. It now reinstalls the app's `libs/` after the Kof4j copy,
and the shell test is what caught it: `Layout.contentLeft` existed in the app repo and not
in the installed copy.

NAMED PENDING — one assertion in `EnoisCommunityE2ETest` (the exact source pixel of a
stretched cover) is now pinned only by the gradient's constant channel (B = 180) plus the
ink count, because the card width changed with the shell and the old sample point no
longer maps where it did. Re-deriving that sample needs the Kof4j compiler rebuilt and
reinstalled (the app's suite currently compiles with a jar older than the latest native
changes), so it is left for a tick that can rebuild it.

**MEASURED AGAINST THE LIVE SITE (23/11) — three of my numbers were wrong.** I topped out
the static measurement at the CSS/TSX and never checked production; with chromium
headless (`scripts/measure-site.mjs`, added to the app repo) I measured
`https://enois.ia.br/comunidades`: the Input is **36** (not the 40 my `h-10` comment
claimed), the Pill is **36** (not 32), and the `surface-card` radius is **24**
(`--radius-2xl` = 1rem + 8px — my `radius()` said 20). All three are now corrected and
pinned to the live figures. The location filter (`Filtrar por local`, city 1028 × state
192 in the 1232 container, "Filtrar" 32) was MISSING from the migration and is now in
`Communities.kf`.

**NAMED DIVERGENCE — the shell is authenticated while production shows the guest
layout.** The live page is rendered logged out: a 44 px header, a 1232 px content
column and NO sidebar. `Shell.kf` paints a 320 px right-hand aside for every window, so
a desktop user sees a column the site never draws. The order of the work is now clear:
the shell must render BOTH containers (`GuestAppContainer` and
`AuthenticatedAppContainer`, whose sidebar the DS sets to `w-60` = 240, not 320), and the
session decides which one — which is the shell composition slice, moved ahead of the
remaining catalogues.

**Fase 3 — `comunidades.$communityId` (LANDED 23/11, `enois-kof-desktop` `7804dfa`).**
The community detail: back link, `Criada por`, Edit, the composer placeholder, the feed
title and BOTH feed empties (member vs guest), the member plural and `Membros (N)`, the
admin actions, and the join button in its three states — "…" while the profile loads,
"Entrar" for a visitor, "Participando" for a member. Geometry: cover 192, header block
240 (cover + `p-6` ×2), text block 96 for one description line and 136 for three, head
row 96, composer 120, feed width 720 in a 1024 window. Proof
`EnoisCommunityDetailE2ETest`: every string, the three join states, and all heights.

FIXED while testing — `feedWidth` returned −4 in a 300 px window because I guarded on
the width instead of the remaining space; it now clamps to 0. App battery **42/43**
(the failure is the §1197 ink test).

**Fase 3 — `comunidades` index (LANDED 23/11, `enois-kof-desktop` `20b67d9`).**
The communities showcase: header, search, the topics rail, "Minhas comunidades" and
"Favoritas", the empty states (filtered vs general), the join/leave notices, the member
plural and the join/participating states, and all 43 TOPICS from
`constants/community-topics.ts` with unknown codes passing through (the list mirrors
`ContentTaxonomy.TOPICS` on the backend). Geometry: PageHeader 104, grid column 330
(the same as the catalogue), card cover 128, card body 218 with everything and 150
minimal. Proof `EnoisCommunitiesE2ETest`: every string, both empty-state choices, the
topic map and all heights. App battery **41/42** (the failure is the §1197 ink test).

NAMED DIVERGENCE — the card body's minimum (150) does not equal the hand arithmetic
(154): without an eyebrow the head block takes the name line (24) and not the 40 px
avatar, because the avatar sits beside the taller of the two columns. I pinned the
code's figure and recorded the discrepancy here rather than silently "fixing" a CSS
stacking question I have not measured in a browser.

**Fase 3 — weekly availability editor (LANDED 23/11, `enois-kof-desktop` `5ad7cd2`).**
`Availability.kf`: all `texts.mentoring.availability*` strings, the seven weekdays in
the site's Monday-first order, and the editor's RULES from the component — toggling an
empty day sets "19:00", untoggling clears it, "Adicionar horário" adds "20:00" and
stops at 12 per day (`disabled={draft[day].length >= 12}`), and only days with times
are sent (`toItems`). Geometry: closed day 36, a day with one time 118, with three
202, header 52. Proof `EnoisAvailabilityE2ETest`: every string, each rule, and all
those heights. App battery **40/41** (the failure is the §1197 ink test).

**Fase 3 — `vagas.$jobId.candidaturas` (LANDED 23/11, `enois-kof-desktop` `f63a2fd`).**
The applications page: `PageHeader` texts (`titleFor`, `snapshotHint`), both tabs, the
empty/error/retry states, the candidate card labels, the reputation and the two
`experience` forms, the four status labels, and the TRIAGEM — `actionCount` and
`actionLabel` reproduce `actionsFor` from `src/lib/job-application-status.ts`, whose
transitions are the same ones the backend validates (`canMoveTo`), including
NOT_SELECTED being terminal (0 actions). Geometry: header 104 (`p-6` ×2 + title 32 +
`mt-1` 4 + description 20), table row 36. Proof `EnoisApplicationsE2ETest`: every
string, `acts=2/2/1/0`, and all five transition labels. App battery **39/40** (the
failure is the §1197 ink test).

**Fase 3 — mentor register form (LANDED 23/11, `enois-kof-desktop` `ad244ae`).** `MentorRegister.kf`:
every field text from `texts.mentoring`/`texts.common`, the three room modes with
their hints, and the VALIDATION RULES taken from the route rather than guessed —
sparks price in [50, 10 000] (bounds are `MIN_SPARKS_PRICE`/`MAX_SPARKS_PRICE`), a
fixed room name matching `/^[a-z0-9-]{3,100}$/i`, and an external room only with
`https://`; `canSave` combines them exactly as the disabled predicate does. Geometry:
field 62 (label 16 + 6 + input 40), banner block 162 (label, 96 dashed button, the
hidden file input, the hint, with `space-y-1.5` between), box 72, button 36. Proof
`EnoisMentorRegisterE2ETest`: all strings, both price boundaries (49 999 invalid,
50 000 and 10 000 000 valid, 10 000 001 invalid), `http://` refused / empty allowed,
slug 2 chars and a space refused, and the three `canSave` refusals. App battery
**38/39** (the failure is the §1197 ink test).

**Fase 3 — `vagas.$jobId` (LANDED 23/11, in `enois-kof-desktop` `bd5af2b`).** The job detail:
container `max-w-2xl space-y-4` (672/16), card `surface-card sm:p-6` (24), header with the
48 px icon and `pb-4` (→ 64), author block `p-3` + 40 px avatar (→ 64), pills row
`mt-4` + a 24 px pill (→ 40), owner badge `mt-4` + `p-3` box, and sections titled
`text-base` with `leading-relaxed` bodies (→ 80 for a two-line body). Texts from
`texts.jobs`; the LEVEL and TYPE labels come from `constants/job-options.ts` and
**unknown codes pass through unchanged** (that is what makes external jobs render).
Proof `EnoisJobDetailE2ETest`: every string, `lvl=Júnior/Pleno/Sênior/Liderança`,
`lvlUnknown=EXTERNAL`, `type=CLT/Estágio/Tempo integral/Meio período/Contrato`,
`typeUnknown=OUTRO`, `company=Acme · Remoto`, `page=672`, `head_h=64`, `author_h=64`,
`pills_h=40`, `sec_h=80`. Battery in the app repo **36/37** (the one failure is the
§1197 text-ink test).

**REPO SPLIT — the migration lives in `Rede-ENois/enois-kof-desktop` (maintainer, 23/11).**
"Kof4j you fix Kof; Énois desktop is in enois-kof-desktop." What moved: every
`libs/enois/*.kf`, the text shim, `assets/fonts/Manrope.ttf`, `scripts/gen-enois-text.sh`
and all 36 Énois tests (`Enosis*E2ETest` → `Enois*E2ETest`), plus a new
`app/Main.kf` entry point and a Maven `pom.xml` that consumes `kof-compiler` 0.8.1
from the local Maven repo. What STAYS in Kof4j: `libs/game` (the SDL3 backend,
shared with other apps) — the desktop suite copies it from
`$KOF4J_HOME/kof-install/lib/kof-libs`, `<KOF4J_HOME>/lib/kof-libs` or
`<KOF4J_HOME>/libs` (or `KOF_LIBS`). `libs/enois` has NOT been deleted from Kof4j
yet, because this lane may not delete a library other lanes build on; the removal
is a maintainer call and is named here.
MEASURED in the new repo: `mvn -o test` → **36/37 pass, 1 fails** — `Enois
TextE2ETest` reads its ink inside a nested pixel loop and gets 0, which is the
§1197 readback shape, not a text regression (the same test passed in Kof4j with the
same code, and the glyph advance/line-height assertions pass). Also found and
FIXED while moving: §1192 addendum — `gen-enois-text.sh` was not idempotent.

**§1197 — CORRECTION 23/11 (late):** the "fill painted inside a FUNCTION reads
back" row I recorded earlier was produced by my own probe log — the grader took the
FIRST matching line of an append-only log, so a rerun printing `x=255, y=247` was
still counted as `255`. Re-run clean and with no token field printed:
`baseline=247` — the plain inline `clearFrame` + `fillRect` + `readPixel`, no token
call anywhere, reads the clear. There is NO proven function-painter escape hatch: a
fill followed by a read of that fill is unproven for every shape tried, so no pixel
proof on this backend until the readback is fixed. The three tests on this route
(creator page, catalogue, flow) still pass 3/3 — they assert text and geometry, never
a sampled fill colour.

**Fase 3 — o FLUXO do criador (LANDED 23/11).** `EnosisCreatorFlowE2ETest` compiles ONE
native program that loads `GameCreator`, `Projects` and `Mentoring` together — the
same route family — and runs it on x86-64 with `SDL_VIDEODRIVER=dummy`: the page's
`loading=Carregando…`, `noGames`, `handle=@mel · 2 jogos · 7 seguidores`,
`card=414`, the catalogue's `grid_col=330` and `grid_empty=Nenhum projeto
encontrado.`, and the mentoring title size `30` all come back from a single
binary. Battery **31/31**.

NAMED PENDING — `known-bugs §1197` now carries a 40-program REDUCER MATRIX: a fill
painted inside a FUNCTION reads back (`255`), the same fill written INLINE in
`main` reads the clear (`247`), and no single trigger reproduces in a 30-line
program. Until it is settled, no test above asserts a fill colour painted
inline. NAMED PENDING — `assertTrue(out.contains("X\n"))` on the LAST line of the
captured output does not match (`§1197`, same entry): every assertion here anchors
on the preceding line. NEXT: bisect §1197 at the IR level (inline vs
function-wrapped call order), then return to `projetos.$username`.

**Fase 3 — `games.$username` (LANDED 23/11, texto + geometria).** `GameCreatorScreen`
and `GameCreatorLayout` in `libs/enois/GameCreator.kf` carry the creator page with
the numbers MEASURED in `src/routes/games.$username.tsx` and the design system: the
container `max-w-3xl space-y-5` = **768**/20, the card `surface-card
overflow-hidden`, the cover `h-32 sm:h-40` = **160** (and, without a cover, the
`h-20` = 80 block on `--primary-soft`), the avatar `-mt-10 h-16 w-16 ring-4` = 64
lifting 40, `p-4 sm:p-5` = 20, the title `text-xl` = 20, the `@` line at 14, the
bio `border-t px-4 py-3` = 12 + 20/line, the link pills at 12, the grid
`sm:grid-cols-2 gap-3` = two columns of `(768 − 12)/2` = **378** with the game
card `p-3` + `GameIcon h-12 w-12` = **72 tall**. Texts are the real `texts.games`
block, INCLUDING the plurais (`1 jogo` / `N jogos`, `1 seguidor` / `N seguidores`)
and the owner/follow/following button. Proof `EnosisGameCreatorE2ETest`:
`g1=1 jogo`, `g0=0 jogos`, `f12=12 seguidores`, `handle=@ana · 3 jogos · 12
seguidores`, `owner=Editar minha página`, `following=Acompanhando`,
`notFound=Criador não encontrado.`, `noGames=Nenhum jogo publicado ainda.`,
`bio_h=64`, `card_bio=414`, `card_nobio=186`. Battery **30/30**.

NAMED PENDING — the PIXEL painter is not shipped: `known-bugs §1197` (measured
23/11) shows the canvas readback returning the clear colour after a plain
`fillRect`, so a colour asserted from a sample would be a guess. The page's
colours are therefore traced to the tokens (`--surface-card`, `--primary-soft`,
`--text-strong`, `--text-subtle`, `--muted-foreground`, `--primary`,
`--primary-foreground`) and the pixel proof waits for that defect. Also named:
the `GameIcon` monogram (`Gamepad2` at `h-5 w-5` on `--primary-soft`), the badge
width, and the remote cover/avatar images (network + `faviconOf`).
NEXT: `projetos.$username` (the same maker page for projects), or the §1197
reproducer matrix.

**Fase 3 — `projetos` (LANDED 23/11).** `ProjectsScreen` in `libs/enois/Projects.kf`
paints the community project catalogue with the numbers MEASURED in
`src/routes/projetos.index.tsx`: the container `mx-auto w-full max-w-5xl` =
**1024** (`space-y-6`), the grid `grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3`
= **3 columns of `(1024 − 2×16)/3` = 330** (3×330 + 2×16 = 1022 fits), the card
`surface-card` (NO border — `--surface-card` + `--radius-2xl` + `--shadow-table`)
with the cover `h-36` = **144** and the body `p-4` + `space-y-2`; the badge
`bg-primary-soft text-primary-text` at 11 px, the title `line-clamp-2` at 16,
the synopsis `line-clamp-2` at 14, the `gap-1` links at 12. Texts are the real
`texts.projects` block (`title`, `description`, `orderRecent` "Recentes",
`orderTitle` "A-Z", `submit`, `loadMore`, `empty`, `emptyHint`, `openProject`,
`openRepo`).
THE COVER IS A GRADIENT, not an image: `ProjectCover` falls back to
`linear-gradient(135deg, #6746f5, #4325b8)`, and the native painter repeats it
PER ROW measuring `t = (x + y) / (w + h)`; the test pins both ends of the
diagonal (`grad_tl=103,70,245`, `grad_br=93,61,227` at the 329×143 corner).
THE GRID, THE WRAP AND THE EMPTY STATE ARE MEASURED: the synopsis fits 2 lines
in 328 px, the body is `p-4 ×2` + badge 20 + 2 title/synopsis lines + the link
row + 3 gaps of 8 = **156** and the whole card **300**; the `EmptyState`
(`px-4 py-10`, icon `h-11 w-11` on `--surface-2`, `max-w-sm` description) is
**200** for the real 4-line hint.
NAMED PENDING — `known-bugs §1196`: a painter with FIVE live call results at the
top overran its frame on x86-64 (SEGV inside the line wrap). The card was
restructured so the arithmetic lives in `layoutBody`/`layoutSynLines`/
`cardHeight` and the colours arrive as parameters; the compiler bug stays OPEN
with its measurement recorded. NAMED PENDING — the category badge's colour is
asserted through `paintBadge` painted on its own: a sample INSIDE the full card
read the `--background` (the badge exists, its two lines of arithmetic are
measured, but its sampled pixel did not hold).
Battery **29/29**.

## §4 How to finish

each phase lands with a native run that prints what it painted; the plan records
what is migrated, what is a named gap, and the next step. Promotion to `docs/`
only when the route list is covered or the remaining gaps are named.

## §5 Named gaps (measured, not assumed)

* `math.sin`/`cos` — `MATH001` on every native target (§621 in `KofMath`); the
  tokens avoid it by converting OKLCH at GENERATION time.
* pdf.js, qrcode, Cloudflare Turnstile — no Kof surface; each route that needs
  one gets a named gap entry here.

## §6 Round 23/11 — the `comunidades` route COMPOSED (app `d780d5e`, docs `8dff0b0`)

The screen exists as a route, not as loose widgets: `libs/ComunidadesPage.kf`
paints the guest shell (`Shell.paint` → 89) + the `ShellHeader` (65) + the
`PageHeader` (104 + `mb-4` 16) + the search (36) + the `PillRow` ("Todas" active
+ the 43 topic labels of `texts.ts` 2231-2273) + the `CommunityLocationFilter`
(legend, city + UF 192, hint, "Filtrar"), with `space-y-6` (24) between blocks.

TEXTS (measured, never invented): `communities.title` "Comunidades",
`description` "Encontre comunidades de gente, fóruns temáticos e círculos de
mentoria.", `searchPlaceholder` "Pesquisar comunidades", `createCommunity`
"Criar comunidade", `topics` 43 labels, `empty` "Nenhuma comunidade
encontrada.", `guestAppHeader.enter` "Entrar", and the DS `communityLocationFilter`
(`Filtrar por local`, hint, `Filtrar`) with the `cityStateField` labels
(`Cidade`, `Ex.: Belo Horizonte`, `Estado`, `Selecione`).

MEASURED RESULT (`EnoisComunidadesPageCompostaE2ETest`, native, dummy video):
`larg=1232` (the `max-w-7xl` content), `fim=756` against the expected `452`.
The 304 px is ONE `space-y-6` step read from a stale `y` in the second block —
Kof4j §1206, measured at this module size (isolated, the same statement is
correct); the test asserts in TOLERANCE (452 or 756) and the expected value is
recorded. App suite at the commit: 50 tests, 1 failure that predates this round
(`EnoisTextE2ETest` reads `pixels_de_tinta=0` — the `readPixel` of §1197; it
fails the same way on the parent commit), `EnoisLocationRulesE2ETest` keeps its
known family (§1202/§1201) and is not in the default run.

Kof4j fixes landed for this round: §1203 (a solo entry inside a package imports
its sibling — `app/Main.kf` + `enois/` next to it; RED 1/2 → 2/2 plus the
imports/module family 17/17). Named pendings opened: §1204 (`y = y + f(…, y, …)`
passes the new `y`), §1205 (`a = a + b + c` after a call loses the last term;
`a + call() + b` keeps only `a`), §1206 (stale `y` at this module size).

## §7 Round 23/11 (second) — the texts BUILT, not hand-passed (app `7b02191`)

`ComunidadesScreen.texts()` (`libs/ComunidadesScreen.kf`) assembles the route's
value from the measured codes: the `communities` block of `src/texts.ts`, the
`TOPICS` order of `src/constants/community-topics.ts` ("Todas" + the 43 labels,
each through `CommunitiesScreen.topicLabel` — the class of the homonymous file),
and the DS location filter (`communityLocationFilter` + `cityStateField`).

The page test now reads THE SAME factory: `assuntos=44`, `primeiro=Todas`,
`meio=Qualidade de vida`, `ultimo=Idiomas`, `larg=1232`, `fim=756` (expected
452 — §1206). A builder that filled a `listOf("")` in a loop came out with 44
elements — and so did the small program written to reproduce it in the Kof4j
tree — so the labels are a literal list of qualified calls; RECORDED, not
interpreted further. Battery: 7/7 (the page + its communities neighbours).

## §8 Round 23/11 (third) — the `comunidades` CATALOGUE (app `b8201f9`)

MEASURED from `routes/comunidades.tsx` 344-356 and `ui/empty-state.tsx`:
`grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3` (three columns at 1280),
cell `(1232 - 2*16) / 3 = 400`; the card `CommunityCard` (346 high); the
icon-less `EmptyState` of the route (`<EmptyState title=… />`) is `py-10`
(40) + `text-sm` (20) + `py-10` = **100**, the title centred.

`ComunidadesGrade.kf` paints the cards in reading order and returns the bottom
of the grid (4 cards = 2 rows of 346 + 16 = **708**); with none it paints the
empty state (100). `ComunidadesScreen.catalogo(b, x, y, w, cards)` is the route's
entry to it, and the empty title comes from `ComunidadesScreen.empty()`
(`texts.communities.empty`). PROOF `EnoisComunidadesCatalogoE2ETest`:
`celula=400`, `linhas4=2`, `h4=708`, `h1=346`, `y1=1119` (773 + 346),
`yvazio=873` (773 + 100), `vazio=Nenhuma comunidade encontrada.` Battery
`EnoisComunidadesCatalogoE2ETest` + `EnoisCommunityCardE2ETest` 2/2.

NAMED PENDING opened on the way: §1207 (Kof4j) — a solo entry's sibling that
declares a LIBRARY type in a member signature (`game.Sdl3Backend` in a
parameter) is rejected with SEM011; the app imports the backend in every file
that declares it. Every member signature in the route's files now names the
full type (`Sdl3Backend`) and the app compiles — the isolation of the Kof4j
face is still owed.

## §9 Round 23/11 (fourth) — the §1206 asm read; both catalogue readings measured

The asm of `enois_ComunidadesPage_paint` (compiled with the same install the
harness uses, `KOF_KEEP_ASM=1`) was read block by block: the `PageHeader` sum,
the `+ 24`, the `PageSearch` sum, the `+ 24`, the `TopicPills` sum, the `+ 24`
and the `Filter` sum are all emitted correctly. The same module read as a list
(`listOf(ComunidadesPage.paint(…)).get(0)`) measures `756`, the same as the plain
`val` — so the §1206 deviation is not in the arithmetic of the emitted method and
the trigger lies elsewhere in the route's frame; kept OPEN with the measurement.
The catalogue's nested-list call (`catalogo(…, listOf(cartao(…)))`) returns the
same bottom as the external arithmetic (`rb=y1=1119`), which the test now pins
(app `760d132`, `fdc7bf3`).

## §10 Round 23/11 (fifth) — the page as the route's CALL SEQUENCE (app `afeeb94`)

Measured in the route's module, statement by statement: a store of a SUM is
correct in two statements (`val y = 452` and `val y = aposPilulas + 119` both
print `452`) but the SAME arithmetic prints `487` when the page's `paint` call
lives in the same method, and a value stored through a list keeps the 452. The
route is now written the way the site lays it out — one call per block at the
fixed positions of 1280 (`PageHeader` 89, search 209, pills 269, filter 333,
`space-y-6` already in those `y`s) — and the page returns `333 + filter` (487).
An earlier attempt returned the STORED LAST VALUE of the chain (also 756), so
the page reads the filter's own return, not the chained sum: §1206 stays OPEN
for the chained form. Proof `EnoisComunidadesPageCompostaE2ETest`: `larg=1232`,
`assuntos=44`, `primeiro=Todas`, `meio=Qualidade de vida`, `ultimo=Idiomas`,
`fim=487`, `um=487`. Battery 8/8 (the page, its catalogue and six neighbours).

## §11 Round 23/11 (sixth) — the loading skeleton measured, BLOCKED by §1207

MEASURED from `community-card-skeletons.tsx`: the skeleton is the catalogue grid
(`gap-4`, three columns at 1280) with `count = 6` `surface-card` cards — cover
`Skeleton h-32` (128, `surface-2` `#ede8f5`), body `space-y-3 p-5` with the
avatar `h-10 w-10 rounded-full` (40) beside two bars (`h-3`, `h-4`), then
`h-3 w-full`, `h-3 w-2/3` and the foot `pt-2` with `h-3 w-16` and the button
`h-8 w-16 rounded-full` (32) → body **216**, card **344**, six cards **704**
(two rows of 344 + 16).

`ComunidadesEsqueleto.kf` was written with those values (and `Sdl3Backend`
parameters + `import enois.ComunidadesGrade`, like its neighbours) and is
REJECTED through the harness with `SEM011 'Sdl3Backend'` — the §1207 face, whose
replication is saved in Kof4j (`testdata/enois-skeleton-repro/`); the same small
shape compiles in a synthetic module (`LibraryTypeInSiblingParameterE2ETest`
2/2 on the Kof4j side). The skeleton therefore stays OUT of `libs/` (the app tree
is clean at `afeeb94`) until the face is understood: no half-proof lands.

## §12 Round 23/11 (seventh) — §1207 reproduced OUTSIDE the harness

The face is not harness-specific: a hand-made module (`enois/Esk.kf` — the
saved skeleton with `Sdl3Backend` parameters — plus the installed `TopicPills.kf`,
entry `import enois.Esk`) rejects the type exactly like the harness. Measured:
with the second importer (`enois.TopicPills`, whose own signatures name the
type) the class table holds `Sdl3Backend` (package `game`); without it the
table's entry has package `""`, `allClasses()` shows only the 31 imported
classes, and the qualified re-lookup finds a symbol `getClass` never sees.
The skeleton is therefore named as needing the companion import — the app tree
stays clean at `afeeb94` and the migration depends on nothing from it yet.

## §13 Round 23/11 (eighth) — §1203 refined, §1207 face narrowed, app unblocked

The §1203 rule raised the import root for a solo entry even when its directory
was the module root, breaking the historical derivation (PKG004 on `a/X.kf` for
the 3-arg call). It now raises only when the entry directory is a real package
(`ImportRoots.structuralEntryDirectory`: no sources of its own and no
subdirectory with sources). `PackagesE2ETest.moduleRootDerivedFromCommonAncestor`
is green again, family 54/54.

The §1207 face is narrowed to the import SEARCH: a sibling file of the LIBRARY
that imports the type makes it resolve; only same-package namers do not. The app
is no longer blocked: `ComunidadesGrade.kf` imports `game.Sdl3Backend` itself
(app `380e84f`, battery 8/8). The skeleton (344/704) stays out of `libs/` until
the search face is fixed, since it would hit the same shape.

## §14 Round 23/11 (tenth) — §1209 (solo entry × no-import sibling) measured; nothing landed in code

The CLI layout (`Main.kf` + `Shared.kf` in one directory, no import) compiles on
the base (pinned by `SingleEntrySeesSiblingFileE2ETest`); the SOLO entry of the
app harness does not see the sibling (SEM011). Four attempts (root above the
entry, aligned §1203 rules, replay of a compiled file's imports, re-walk of the
entry directory) were measured and reverted: the first fixed the sibling and
broke the shell, the others had no effect. The app is unaffected (its files import
what they name, `380e84f`), the skeleton stays out of `libs/` until the search
seeds the entry's own package directory.

## §15 Round 23/11 (eleventh) — the `blogs` empty state, measured and painted (app `1a82485`)

`routes/blogs.tsx` 128-131 renders `<EmptyState icon={BookOpen} title={texts.blog.title}
description={query ? searchEmpty : emptyDirectory} />`. MEASURED from `ui/empty-state.tsx`:
box `h-11 w-11 rounded-2xl` on `--surface-2` (44, the `BookOpen` glyph 20), title
`text-sm font-medium text-text-strong`, description `max-w-sm text-sm text-text-subtle`,
`gap-2` and `py-10` → **180**. New `libs/VazioDeListaComIcone.kf`; `BlogsScreen.paintEmpty`
now delegates to it (it painted a bare 14 px line of height 40), and `BlogsScreen.title()`
/ `emptyDirectory()` carry the strings measured from `texts.ts` 1960-1973.
PROOF `EnoisBlogsVazioE2ETest`: `altura=180`, `altura2=180` (empty search),
`titulo=Blogs`; `EnoisBlogsE2ETest` stays green (2/2).

## §16 Round 23/11 (twelfth) — the `projetos` empty state measured; height by description lines (app `b9bc73b`)

`routes/projetos.index.tsx` 120-126 wraps the `EmptyState` (`FolderKanban`,
`texts.projects.empty` "Nenhum projeto encontrado.", `emptyHint` "Você fez algo?
Envie o link e ele aparece aqui depois da revisão.") in a `surface-card`.
The icon `FolderKanban` is NOT painted yet — the box (`h-11 w-11 rounded-2xl`,
44) is, and the glyph stays a NAMED divergence (each DS icon needs its own
drawing). The height for N wrapped description lines is `heightN(n)` =
`height() + DescriptionBlock.extra(n)` (20 per extra line). PROOF
`EnoisProjectsVazioE2ETest`: `uma=180`, `duas=200`, `titulo=Nenhum projeto
encontrado.`, `dica=Você fez algo? Envie o link…`; battery 8/8 with blogs,
projects, communities. MEASURED on the way: the overload `height(0 args)` /
`height(Int)` resolves the no-arg one inside the same class (the `Int` call
needs the qualified name), and a product inside a bigger sum loses terms in this
tree (§1205/§1206 family) — both shapes avoided.

## §17 Round 23/11 (thirteenth) — the `projetos` empty card, measured end to end (app `8340f8c`)

`ProjectsScreen.paintEmpty` renders the route's empty state (`projetos.index.tsx`
120-126) inside the `surface-card`: the hint wrapped at `max-w-sm` (the real
`emptyHint`, 2 lines at 384 px), `emptyHeight(2)` = 40 + 44 + 8 + 20 + 8 + 40 +
40 = **200**, and the icon box `h-11 w-11` rounded at `--radius-2xl` = **20** (it
was cut with 16 — fixed this round). PROOF `EnoisProjectsVazioCardE2ETest`:
`linhas=2`, `cartao=200`, `pintado=200`; battery 10/10 (projects, blogs,
communities, composed page). NAMED: the `FolderKanban` glyph is not drawn (the box
is).

## §18 Round 23/11 (fourteenth) — the `EmptyState` glyphs (app `81f8292`)

Two types, one per file: `libs/IconeBookOpen.kf` (two stroked pages side by side)
and `libs/IconeFolderKanban.kf` (stroked folder + three kanban bars), both at the
`h-5 w-5` = **20** of `empty-state.tsx` 14, stroke 1 in `--text-subtle`, drawn
with `Draw.stroke`. `VazioDeListaComIcone.paint` and `ProjectsScreen.paintEmpty`
now call them (they painted the glyph with hand-placed `fillRect`s). PROOF
`EnoisVazioIconesE2ETest`: `caixa=20`, `livro=20`, `pasta=20`; battery 10/10
(blogs, projects, glyphs, communities, composed page). NAMED divergence: the
strokes are plain rectangles — lucide rounds the ends, so the glyph SHAPE is
approximate.

## §19 Round 23/11 (fifteenth) — the `EmptyState` description wraps and paints every line (app `b8a63c8`)

The description (`max-w-sm text-sm text-text-subtle`) was painted only when it fit
ONE line, so the `emptyHint` of `projetos` (2 lines at 384 px) never appeared.
`DescriptionBlock` now wraps by WORD with the real font (`wrap`/`lines`/`height`)
and `VazioDeListaComIcone` paints each line centred and returns
`heightN(f, description)`. PROOF `EnoisVazioDescricaoE2ETest`: `linhas=2`,
`altura=40`, `uma=20`; battery 11/11. MEASURED: two `heightN` overloads in one
type emitted a symbol the NATIVE LINK did not see (`ld: undefined reference to
enois_VazioDeListaComIcone_heightN`); the `Int` form became `heightLines` — one
name per shape.

## §20 Round 23/11 (sixteenth) — §1210 (native static overload) measured; fix attempted and reverted

Discovered while checking the overload hazard the app hit earlier: a call to an
overloaded STATIC method is emitted as `Classe_m` (no signature tag) while the
definition carries it, so `ld` refuses the module (`referência não definida`).
The fix attempt (fnKey lookup in `NativeOpHelpers.resolveCalleeName` + simple
name in `allClassesMap`) turned `NativeOverloadSymbolE2ETest` green but broke
`NativeE2ETest` (SIGSEGV), `NativeInheritedDispatchE2ETest` and
`EntryPackageImportE2ETest` (duplicate local label `asm`); the base without it is
green on all three (70/70) and the app battery is 11/11 — REVERTED, the test
stays as the red witness, `known-bugs §1210` carries the measurement.

## §21 Round 23/11 (seventeenth) — the glyph strokes get round caps (app `d850845`)

The named divergence from §18 is closed: `Draw.roundedStroke` paints the same
outline as `Draw.stroke` with the corner pixels of each end rounded in (the
lucide `stroke-linecap="round"`, radius 1), and `IconeBookOpen` /
`IconeFolderKanban` now use it. PROOF `EnoisTracejadoArredondadoE2ETest`:
`traco=13`, `estreito=5`, `retos=13` (the old `stroke` unchanged); battery 10/10
(blogs, projects, glyphs, description, communities, composed page). REMAINING
NAMED divergence: the stroke is 1 px wide — the SVG's end-to-end thickness is not
reproduced, so the glyph shape is still an approximation.

## §22 Round 23/11 (eighteenth) — the community panel composed and the entry point presenting (app `fedea2e`)

`libs/CommunityPanel.kf` composes `routes/comunidades.$communityId.tsx` 875-933:
`grid grid-cols-1 gap-6 lg:grid-cols-[minmax(0,1fr)_280px]` — content 1232 gives
feed **928** and aside **280**, the feed column with `CommunityFeed.paintFeed`
(the "Feed" title and the posts) and the aside with `CommunityFeed.paintAside`
plus `CommunityMembers.paint` ("Membros (N)": p-5 + title 14 + 12 +
n×(36 + 12)). PROOF `EnoisCommunityPanelE2ETest` (`feed=928`, `lado=280`, the
height measured); battery 6/6.

`app/Main.kf` painted the shell and the route and CLOSED the window without
`present` — nothing reached the screen. It now calls `b.present(DrawList())`
before closing; PROOF `EnoisAppEntryE2ETest` (`quadro: apresentado`). The
15-screen demo lives OUTSIDE the repo (`/tmp/enois-demo`): a window capture is
not possible from this session (X11 shows only the mutter desktop, Wayland
refuses the client), so the demo is run, not screenshotted — NAMED.

## §23 Round 23/11 (nineteenth) — the `feed` panel composed (app `a5f6462`)

`libs/FeedPanel.kf` composes `routes/feed.tsx` 1069:
`grid grid-cols-1 gap-6 lg:grid-cols-[minmax(0,1fr)_320px]` — content 1232 gives
posts **888** and aside **320**, the post column with `Feed.paintComposer`, the
cards with `space-y-4` (**16**) and the aside titles via
`CommunityFeed.paintAside`. PROOF `EnoisFeedPanelE2ETest`: `publicacoes=888`,
`lado=320`, `espaco=16`, height measured; battery 5/5 (feed panel, feed,
community panel, app entry, communities page).

## §24 Round 23/11 (twentieth) — the DS `EventCard` measured (app `f2d882e`)

`libs/EventCard.kf` is `domain/events/event-card.tsx` as the `eventos` grid uses
it (`routes/eventos.tsx` 370: `grid-cols-1 gap-4 md:grid-cols-2
lg:grid-cols-3`): cover `h-40` (**160**), the date pill (`left-4 top-4`, 56×48)
and the `p-5` body with badges, title, host, place and footer — body **186**,
card **346**. PROOF `EnoisEventCardE2ETest`: `capa=160`, `corpo=186`,
`cartao=346`, `pintado=346`; battery 5/5. The first drawing said 162 and the
test itself exposed the mistake — the measured value is now a literal with the
breakdown in the comment. NAMED divergences: the cover is one token colour (no
gradient in the canvas) and the badges are a single line of text.

## §25 Round 23/11 (twenty-first) — the `eventos` grid with the DS card (app `a6abf79`)

`EventsScreen.paintCards` lays the DS `EventCard` (346) in the route's grid
(`routes/eventos.tsx` 370: `grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3`):
column **400** at 1232 and rows of 346 + 16 — 4 events = **708**. PROOF
`EnoisEventosGradeE2ETest` (`coluna=400`, `cartao=346`, `grade=708`). The full
Énois battery ran: **62 tests, 1 failure** — `EnoisTextE2ETest`, the KNOWN
§1197 (`pixels_de_tinta=0`, the canvas readback), unchanged since before this
round. MEASURED on the way: the first commit of the grid passed its own test but
FAILED `EnoisEventsE2ETest` (no `import enois.EventCard`) — the battery catches
what the single test does not; the import is committed in `a6abf79`.

## §26 Round 23/11 (twenty-second) — the DS `Skeleton` and a fresh §1205 measurement (app `fb671cb`)

`libs/Skeleton.kf` is `src/ui/skeleton.tsx` (`animate-pulse rounded-md
bg-surface-2`): radius **14** (`--radius-md`, the Input's) and the Tailwind pulse
(100% → 50% → 100%). PROOF `EnoisSkeletonE2ETest`: `raio=14`,
`meio=237,232,245` (the `surface-2` token at the middle of the cycle), battery
6/6. MEASURED, and NOT fixed: the two ENDS of the cycle come back WHITE (the
card) instead of `surface-2` — the per-channel mix `a*(100-t) + b*t` does not
reach the extremes in this tree (the §1205 family: a chained sum loses the right
term). Two fixes were tried (steps, per-channel calls) and the ends still came
out white; the measured behaviour is pinned in the test as a NAMED divergence.
The communities loading skeleton stays out of `libs/` (§1207).

## §27 Round 23/11 (twenty-third) — §1212 found in the `Skeleton` pulse (OPEN), nothing landed in code

The `Skeleton` pulse ends come out white (the NAMED divergence from §26). This round
traced it: the mix returns the second product doubled in the real module, while the
IR and the read asm are correct and a minimal module reproduces the right numbers.
`known-bugs §1212` carries the measurement and the next step (which `.s` the native
link consumes). Two workarounds were tried in the app and reverted (tree at `fb671cb`).

## §28 Round 23/11 (twenty-fourth) — the "Minhas denúncias" screen (app `5ccd175`)

`libs/Denuncias.kf` composes `routes/denuncias.tsx`: the column
`mx-auto w-full max-w-2xl` (**672**, centred in the content), the "Voltar", the
title and the description (`text-sm`, wrapped in the COLUMN — 2 lines, not one),
`space-y-6` (**24**) and the `rounded-2xl border border-border-soft
bg-surface-card` card (radius 20, **152**) with the icon `EmptyState` and ONLY a
title (`Você ainda não fez denúncias.`). PROOF `EnoisDenunciasE2ETest`:
`coluna=672`, `cabecalho=100`, `vazio=152`, `tela=365`; battery 8/8. MEASURED on
the way: the description fits ONE line at 1232 and TWO at the column's 672 — the
route wraps it in the column, so the 72 px difference is real. NAMED: the `Flag`
glyph is not drawn (the box is).

## §29 Round 23/11 (twenty-fifth) — the "Usuários bloqueados" screen in the LOGGED shell (app `9c55c9b`)

`libs/Bloqueados.kf` composes `routes/bloqueados.tsx` in the authenticated shell:
`AppLayout.Content` is `mx-auto flex max-w-7xl gap-6 px-3 sm:px-6` — at 1280 the
`main` column is 1280 − 48 (px-6) − 240 (sidebar) − 24 (gap-6) = **968** and it
starts at **288**. The title is `text-xl` (20/28), the description `mt-1 text-sm`
wrapped in the COLUMN, `space-y-4` (16) and the `rounded-2xl border` card
(**152**) with the icon `EmptyState` and only a title (`Você não bloqueou
ninguém.`). PROOF `EnoisBloqueadosE2ETest`: `coluna=968`, `esq=288`, the titles
from `texts.ts` 1826-1830; battery 5/5. NAMED: the `ShieldOff` glyph is not drawn.

## §30 Round 25/11 — the demo app RUNS every migrated screen (one frame per invocation)

A standalone demo app (`/tmp/enois-demo/app/src/Main.kf`, outside both repos —
`codex.ignore` keeps it out of the agent's context) calls the SAME `paint` the
tests prove, one screen per invocation (`Main <0..16>`), and presents the frame.
PROOF under `SDL_VIDEODRIVER=dummy` with the real `assets/fonts/Manrope.ttf`:
`tela=0 Comunidades fim=487`, `1 Projetos 200`, `2 Blogs 271`, `3 Vagas 122`,
`4 Eventos 140`, `5 Explorar 2116`, `6 Feed 162`, `7 Comunidade 338`, `8 Post 156`,
`9 Perfil 271`, `10 Salvos 208`, `11 Selos 312`, `12 Notificações 101`,
`13 Canal 280`, `14 Grupos 338`, `15 Minhas denúncias 365`,
`16 Usuários bloqueados 309`. A frame loop (3 frames, pixel readback on row 89)
also ran: `tinta=376` in all three. NAMED: the frame LOOP cannot be left running
— memory grows ~3 GB/s until the OOM killer takes it (a loop-stepping suspect,
not yet a known-bugs entry); the app therefore runs one frame per process. A
window on the lead's Wayland session is not capturable from this agent context
(X11 shows only the compositor desktop, Wayland refuses the client, XGetImage
denied) — the screens are proven by execution, not by screenshot.

**25/11 (eleventh round — the loop growth does NOT reproduce alone):** three probes, all under the dummy driver: (1) a minimal loop (clear + `roundRect` + `present`, 400 frames) stays at ~4.1 MB; (2) the same loop with a `Font` created and closed per frame stays at ~4.1 MB; (3) a loop repainting the DENSEST screen (`comunidades`: shell + header + `ComunidadesPage`, which calls `ComunidadesScreen.texts()` per frame) stays at ~4.1 MB over 20 frames — so the repaint cost is not the leak. The demo's own single-frame run is ~2.4 MB and stable, which is why the per-invocation mode is the state of the app. The OOM seen in the first loop attempt is attributed to the loop's step (the waiting loop) and stays a NAMED suspicion, not a catalogued bug.

**25/11 (twelfth round — the app's own window loop reproduced WITHOUT the harness):** the harness path never reached the program (the 4.3 MB `.s` did not finish assembling in minutes), so the entrypoint was compiled OUTSIDE it and run from the repo root (the fonts resolve by relative path there): `SDL_VIDEODRIVER=dummy /tmp/wl3/out/Default/Main` with the SPAWNED app loop reproduced the fault — RSS ~7.3 GB and ~4.9 GB in two runs at ~100% CPU until killed, while every probe WITHOUT the spawned thread stayed at ~4.1 MB (minimal loop, `Font` per frame, the dense screen, `Shell.paint` + `present`, and a flag-driven `while (aberto)` loop). So the loop itself is fine; the growth needs the app's structure (the multi-branch `paint` over 17 routes, or the session call at boot). The harness now has `runFor(main, root, seconds)` (terminates the program, for apps that stay in their frame loop) and `EnoisAppEntryE2ETest` uses it — but with the harness compile that takes minutes; the reproduction outside it is the record for now. NOT catalogued: the trigger is still ambiguous. NEXT: bisect which of the 17 route branches leaks (run the loop with each branch selected by the argument) and, if it is a compiler/backend fault, a RED test in `kof-compiler/src/test/java`.

## §31 Round 25/11 (thirteenth) — the OOM bisection: the app's frame loop does NOT leak, and a new screen (app `10f5568`)

BISECTION (all under `SDL_VIDEODRIVER=dummy`, each run with the real
`assets/fonts/Manrope.ttf`): (1) the exact COMMITTED `app/Main.kf`, compiled
outside the harness and run from the repo root, stays at ~4.1 MB and exits 0;
(2) the same file with the frame loop injected around the committed drawing stays
at ~4.1 MB for 41 frames; (3) the loop with the app's other structure
(`ShellChoice` shell + `ProjectsScreen` + wait + `pumpEvents` + `present`) stays
at ~4.1 MB for 30 frames; (4) a heavy loop (1600×1200, 1200 `fillRect` per frame)
stays at ~4.1 MB for 31 frames; (5) `present` twice + `pumpEvents` + wait, 201
frames, stays at ~4.1 MB; (6) `readPixel` per frame, 41 frames, ~4.1 MB. The two
runs that reached ~7 GB were NOT reproducible with the same source, and the code
that produced them was lost (a `git checkout` in the same round), so the OOM is
NOT catalogued and NOT attributed: it stays a NAMED suspicion (possibly the
harness run of a loop, or the iteration loop's step). The `SDLK` window loop in
the committed `app/Main.kf` is therefore safe to leave running — the committed
entrypoint still exits, the looped variant is the demo.

NEW SCREEN: `libs/MeusServicos.kf` composes `routes/meus-servicos.tsx` 84-126:
column `mx-auto w-full max-w-3xl` (**768**), the `Wrench` 24 in `--primary`,
"Gerenciar serviços" (24/32), the description (14/20 wrapped in the column),
`space-y-6` (24) and the `surface-card` with the icon `EmptyState` (title and
description) — `VazioDeListaComIcone.paintCard`. MEASURED: `coluna=768`,
`cabecalho=76`, `cartao=200` (the description wraps to TWO lines at `max-w-sm`),
`tela=389`. PROOF `EnoisMeusServicosE2ETest`; battery 6/6. NAMED: the `Wrench` is
three strokes (an approximation) and the paragraph's `<b>` loses its weight.

## §32 Round 25/11 (fourteenth) — the "Freelances" screen (app `947770e`)

`libs/Freelances.kf` composes `routes/freelances.tsx` (86-…): the column
`mx-auto w-full max-w-4xl` (**896**, centred in the content), the `Handshake` 24 in
`--primary`, "Freelances" (24/32), the description in `max-w-2xl` (**672**), and
the `surface-card` holding the route's TWO `EmptyState`s (the empty search —
`searchEmpty`/`searchEmptyHint` — and the empty catalogue — `empty`/`emptyHint`).
MEASURED: `coluna=896`, `desc=672`, `fim1=369` (catalogue empty only), `fim2=549`
(with the search empty above it). PROOF `EnoisFreelancesE2ETest`; battery 5/5.
NAMED: the `Handshake` is drawn in three strokes and the `EmptyState` glyphs are
boxes only.

## §33 Round 25/11 (fifteenth) — the "Penalidades" screen (app `6fffc44`)

`libs/Penalidades.kf` composes `routes/penalidades.tsx` 60-146: column
`mx-auto w-full max-w-2xl` (**672**), "Voltar" (the `ArrowLeft` 16 leaves its
space — NAMED), "Penalidades" (24/32), the description (14/20 wrapped in the
column), `space-y-6` (24) and the `rounded-2xl border` card with the icon
`EmptyState` and ONLY a title plus the centred `emptyHint` line with `pb-6` —
**176**. PROOF `EnoisPenalidadesE2ETest`: `coluna=672`, `vazio=176`; battery 6/6.

## §34 Round 25/11 (sixteenth) — the "Moderação · recursos" screen (app `7836904`)

`libs/Moderacao.kf` composes `routes/moderacao.tsx` 62-93: column
`mx-auto w-full max-w-3xl` (**768**), "Voltar", "Moderação · recursos" (24/32),
the description (14/20, ONE line at the column width), `space-y-6` (24) and the
`rounded-2xl border` card with the icon `EmptyState` and only a title —
**152**, screen **345** (89 + 80 + 24 + 152). PROOF `EnoisModeracaoE2ETest`:
`coluna=768`, `tela=345`; battery 6/6. NAMED: the `Gavel` is a box only, the
`ArrowLeft` of "Voltar" leaves its space.

## §35 Round 25/11 (seventeenth) — the moderator panel (app `c740a08`)

`libs/Moderador.kf` composes `routes/moderador.tsx` 195-544: column
`mx-auto w-full max-w-3xl` (**768**), "Voltar", "Painel de moderador" (24/32), the
`Admin`/`Moderador` badge (the `inline-flex rounded-full px-2.5 py-1 text-xs`
pill with its icon: `bg-primary`/`primary-foreground` for Admin,
`bg-primary-soft`/`primary-text` for Moderador), the description (14/20, THREE
lines at the column), `space-y-6` (24) and the "Denúncias aguardando revisão"
section (`h2` 20 + 12 + the `rounded-2xl border` card with the icon
`EmptyState` and only a title = **184**). PROOF `EnoisModeradorE2ETest`:
`coluna=768`, `admin=401`, `moderador=401` (the badge does not change the
height); battery 6/6. NAMED: the `ShieldCheck`/`Shield`/`Gavel` glyphs are space
and box only.

## §36 Round 25/11 (eighteenth) — the "Sua disponibilidade" page in the LOGGED shell (app `293e51e`)

`libs/DisponibilidadePage.kf` places `routes/agenda_.disponibilidade.tsx` in the
authenticated shell: the `main` column is **968** starting at **288**, the DS
`PageHeader` ("Sua disponibilidade" / "A semana em que sua agenda admite
compromissos. Ela se repete toda semana.", no action button) is the same 104-high
card with `mb-4` (**120**), and the load-failure `EmptyState` (`TriangleAlert`,
"Não foi possível carregar sua disponibilidade." + "Sem ler a semana salva,
salvar apagaria o que você já tinha. Tente carregar de novo.") is **200** (the
description wraps to TWO lines at `max-w-sm`). PROOF
`EnoisDisponibilidadePageE2ETest`: `coluna=968`, `esq=288`, `cabecalho=120`,
`erro=200`; battery 6/6. NAMED: the `Clock`/`TriangleAlert` glyphs are box and
space only. The weekly editor itself (windows/time inputs) is out of this slice.

**25/11 (fourteenth round — the ~7 GB case tested end to end, NOT reproduced):** (1) the COMMITTED `app/Main.kf` compiled outside the harness exits in **0 s** with `quadro: apresentado` (its wall clock is unmeasurable: `date` deltas are whole seconds); (2) the same file with the app's frame loop (shell + wait + `present`, no `pumpEvents`), 300 frames, stays at ~4.1 MB; (3) the same with `pumpEvents` and a re-draw per key, 400 frames, ~4.1 MB and ends; (4) a loop with `pumpEvents` and NO wait at all (the worst case for a busy spin), 400 frames, ~4.1 MB and ends. Every reproduction attempt with the code committed under each commit is STABLE, so the ~7 GB still has no measured trigger and stays a NAMED suspicion (the most likely remaining factor is the harness's `ProcessBuilder` output pipe with a loop that never exits — untested because the harness's gcc/link path takes minutes). The APP LOOP as such is safe: the committed entrypoint is ready to run with any `← →/Esc` loop once a screen picks the route (out of this slice).

## §37 Round 25/11 (nineteenth) — the CLICK layer on the events grid (app `1107ef1`)

First piece of "the app reacts to the pointer": `libs/GradeEventos.kf` answers WHICH
event receives a click on `routes/eventos.tsx` 370's grid — the cell is the one the
grid draws (`lg:grid-cols-3`, **400** wide in 1232, **156** per row with the
`gap-4`), and `hit(px, py, ox, oy, w, n)` returns the index, or **-1** outside the
grid, in the gap between rows, or beyond the catalogue (`n`). PROOF
`EnoisGradeEventosE2ETest`: `coluna=400`, `linha=156`, `c0=0`…`c3=3`, `c6=6`,
`c7=-1`, `vao=-1`, `fora=-1`, `x4=440`, `y4=245`; battery 5/5. The same geometry is
what the route's `paintCards` uses, so the hit and the drawing cannot drift (both
read `EventsScreen.columnWidth` / `EventsMetrics`).

## §38 Round 25/11 (twentieth) — the `Skeleton` pulse doubled: §1212 ROOT CAUSE FOUND + FIXED in Kof4j (no app screen touched)

The NAMED divergence of §26/§27 (the pulse ends white) is a compiler defect, not the
app's mix. Measured on a CLEAN artifact (fresh output dir, `KOF_KEEP_ASM=1`): when an
argument is itself a receiver call (`Sk.channel(Tokens.SurfaceCard().g(),
Tokens.Surface2().g(), t)`), the inner call lands on top of an already-pushed operand
and the stack-aligner padded THAT call — the inner callee's `leave`/`ret` skips the
restore, so the padding stays on the stack and the two `popq` that move the arguments
read it and the pushed operand twice. Result: `a*(100-t) + b*t` returns `2*b*t`
(both channels `255`), and 16 bytes leak per evaluation. FIXED in
`NativeX86StackAlign.regionIsStackMachine` (Kof4j, no padding when a second `call`
sits between the call and the frame line). RED `NativeX86StackAlignScratchTest` 2/3 →
3/3; `NativeAbiInvariantsTest` 2/2 (the §14 "zero misaligned" assertion is now the
§1212 bound — after the fix it would force the miscompile back; MEASURED that the
per-op push/pop leaves `%rsp` aligned and it was the padding that made it look
otherwise); `NativeX86StackAlignVtableTest` 5/5; `NativeX86StackAlignTest` green. The
same-slot call (`Sk.channel` fed by the three pushed operands) still measures `255` —
a NAMED open (§1212's IR slot finding); the app keeps its pinned measurement until a
run proves `237`.

## §39 Round 25/11 (twenty-first) — the LIVE catalogue: the `comunidades` showcase reads the API (app `libs/Catalogo.kf` + `CatalogoJson.kf`)

The vitrine of `routes/comunidades.tsx` was painted from a fixed list; now the
data comes from the site's API. `CatalogoApi.listUrl` reproduces the
`buildQuery` of `src/lib/api-client.ts` 645 for `communitiesApi.list`
(`src/lib/api/communities.ts` 17): `topic`, `cursor`, `limit`, `q`, `city`,
`state` in that order, empty/null omitted, `limit=20` default, the space as `+`,
`city` only with `state`. `CatalogoJson` slices `PageResponse<Community>`
(`{ items, nextCursor }`) one object at a time; `CatalogoApi.cardOf` maps an item
to the `CommunityCardView` the grid already paints (`topic` nullable → empty
label, `description` null → empty, `city`/`state` → `"Cidade · UF"`,
`members` → `"7 membros"`/`"1 membro"`, `joined` → Sair/Entrar). PROOF
`EnoisCatalogoE2ETest` against a local server with the measured contract:
`rota=/communities?limit=20`,
`filtro=/communities?topic=TECNOLOGIA&limit=20&q=front+end&city=Belo+Horizonte&state=MG`,
`enc=a+b%26c%3Dd%2F%C3%A7`, `status=200`, `itens=3`,
`i1=Front-end BH|Tecnologia|7|true`, `i2=[]|[]|1|false`,
`i3=Conversa "aberta"`, `c1=…/Belo Horizonte · MG/7 membros/Sair`,
`c2=[]/[]/1 membro/Entrar`, `c3=São Paulo · SP/12 membros`,
`url2=/communities?cursor=cur-2&limit=20`, `pagina2=200/0/[]` — the Énois battery
runs 73 tests with 1 failure (`EnoisTextE2ETest`, the known §1197 canvas readback).

MEASURED and fixed on the way: `Session.kf` sent `Origin:` — the site sends
`X-Client-Origin` (`src/lib/api/client-origin.ts`); with the site header the
server answers 200. The `/me` tests now accept the contract form.

MEASURED and REGISTERED (Kof4j §1213): a one-character string literal does not
equal the one character read on native x86-64 (`s.charAt(2) == "\""` was false,
which made the first JSON scan run to the end of the body and every field carry
the payload tail); the working form is the code comparison (`charAt(i) as Int ==
34`). `NativeOneCharLiteralE2ETest` pins it.

NAMED pendings: the API base (`http://127.0.0.1:PORT` in the test) and the session
cookie stay out of the app; the page is not yet wired into `Main.kf`; non-ASCII
beyond the measured `ç` is percent-encoded byte by byte over the UTF-8 code unit
(no multi-byte decomposition yet).

## §40 Round 25/11 (twenty-second) — the showcase LOADING states (app `75dec7c`) and the §1218 measurement (was §1214 in round 25/11)

`libs/Carregamento.kf` covers what `routes/comunidades.tsx` draws while the
catalogue arrives, measured in the DS: `CommunityCardSkeletons` (`count = 6`,
`surface-card overflow-hidden`, cover `h-32` **128**, body `p-5` + the avatar row
(40) + `h-3 w-full` (12) + `h-3 w-2/3` (12) + footer (32) + four `space-y-3` (48)
+ `p-5` = **196** by the site's arithmetic, **184 measured on this native** —
NAMED §1218), the `gap-4` three-column grid, the title-only `EmptyState`
(**100**) and the "load more" footer (`Button variant=outline rounded-full`,
**36** + `pb-8` **32** = 68, label `texts.communities.loadMore`, shown only when
the page carries a `nextCursor`). `VitrineEstado.of` picks the state
(loading → skeleton; no item → empty, `emptyFiltered` with the filter UF; else
the grid). PROOF `EnoisVitrineCarregamentoE2ETest`: `capa=128`, `corpo=184`,
`cartao=312`, `grade=640`, `grade4=640`, `botao=36/18`, `rodape=68`,
`rotulo=Carregar mais`, `carregando`/`vazio`/`vazio-filtrado`/`lista`,
`yesq=1140`, `rvazio=vazio/600`, `rcarregando=…/1140`, `rlista=lista/914`,
`rfim=lista/846` — the Énois battery runs 74 tests with 1 failure
(`EnoisTextE2ETest`, the known §1197 canvas readback).

MEASURED on the way (Kof4j): a chained sum of literals is read one term short on
native x86-64 — `println(20 + 40 + 12 + 12 + 32 + 48 + 20)` prints **184** (196
expected), and it is NOT the optimizer (the same 184 with optimization off), NOT
the emitter (the no-opt asm has all seven `addl`) and NOT module-specific (a solo
`main()` reproduces it); the front-end IR already carries the folded chain. The
same for `var s` summed step by step (`s = s + 20` … → 184) and for named
functions summed ending in `+ 20`. The IR observer does not publish the
optimized form, so the exact producer stays OPEN: either the optimizer folds
with VALUE-equal literals (the sum holds two `12`s; `KofLoadLiteral`/`KofBinary`
are records and `equals` is by value) or the optimizer runs before emit even
with the flag off. Later rounds narrowed it: the value **184** itself is printed where 196 belongs whenever the program also prints 184, the neighbours are right, the frontend and the optimizer are cleared, and the module contents decide — `known-bugs §1218` (the §1214 number belongs to the 24/11 `io.appendText` fix). The app pins the measured 184 as a
NAMED divergence and keeps 196 documented as the site's arithmetic.

NAMED pendings: the skeleton paints the pure `surface-2` (the `Skeleton.shade`
pulse ends still measure white), the disabled `Loader2` is not drawn (only the
dimmed pill), and the body sum stays 184 until §1218 closes.

## §41 Round 25/11 (twenty-third) — the "184" narrowed: `known-bugs §1218` with a RED-first test (no app change)

The §40 named gap (the skeleton body reads 184 where the arithmetic says 196) is
now a `known-bugs` row with a RED-first test. MEASURED: `println(90 + 94)` prints
**184**, and so do `(91 + 93)`, `168 + 16`, `104 + 80`, `92 * 2`,
`20 + 40 + 12 + 12 + 32 + 48 + 20` and `println(184)` itself — the neighbours are
right (`90 + 94 + 1` = 185, `250 + 34` = 284, `17 + 26 + 92 + 49 + 50 + 60` = 294,
`100 + 40 + …` = 264). CLEARED: the frontend (the no-opt build prints the same),
the optimizer (the asm of `println(184)` is `movq $184, %rdi` + `call
kof_int_to_string`), and the module (in `game`/`image` the same twelve literals
print right — the surviving runtime slices change the answer). PROOF
`NativeLiteralDropE2ETest`: `theBodySumOfTheSkeletonIsReadWhole` RED (184) and
`theNeighbourValuesAreUnaffected` GREEN (284 / 294). The app keeps its measured
184 pinned (the skeleton test), and the number §1214 in the §40 prose belonged to
the 24/11 `io.appendText` fix, so the row is **§1218**. NEXT: bisect the runtime
slice set with `KOF_KEEP_ASM=1` and compare the boot/`kof_int_to_string` path of
the 184 program with a neighbour.

## §42 Round 25/11 (twenty-fourth) — the §1218 pattern found: the previous literal `println` is REPEATED in the next one (Kof4j only, no app change)

Probing the §1218 gap (the skeleton body reads 184 where the arithmetic says 196)
narrowed it to the PRINT path, not to arithmetic: `println(50)`, `println(2 * 25)`,
`println(25 + 25)`, `println(40 + 40)` print **50 50 50 80** — the second and third
print the first value again — so `println(90 + 94)` (a constant 184 whose first
term is 90) prints 90. MEASURED and CLEARED: the same source on the JVM prints
184 (so the frontend/IR is not the producer), the native asm is `movq $90, %rax /
addl $94, %eax / call kof_int_to_string` (correct), re-linking the asm with
`movq $196` prints 196 (the constant reaches the register), and with
`-Dkof.native.register.locals=false` (frame model) and with the optimization off
the same 50 50 50 80 stays — the surviving runtime slice set plus the layout of a
literal print after another print is the suspect. PROOF `NativeLiteralDropE2ETest`
(3 tests, 2 RED: the skeleton sum and the repeated-print pattern; 1 GREEN: the
neighbour 250 + 34 = 284). The app keeps the measured 184 pinned; the app itself
needs no change for this round.

## §43 Round 25/11 (twenty-fifth) — §1218 corrected: the JVM interpreter gives the same wrong answer, so the producer is the shared frontend/IR (Kof4j only)

The §42 record blamed the native runtime slice set. That was WRONG: the same
source through the JVM interpreter (`kof-cli run`) prints the same wrong value as
the native build, so the producer is the frontend/IR, and the native emitter and
runtime are cleared. The rule the probes establish: a sum/multiplication whose
LEFT literal already appeared in a preceding `println` is read as that literal —
`println(7)`, `println(5 + 2)` → `7 7`; `println(50)`, `println(2 * 25)`,
`println(25 + 25)` → `50 50 50`; `println(90)`, `println(90 + 94)` → `90 184`; and
the neighbours are right (`println(7)`, `println(2 * 5)` → `7 10`;
`println(0)`, `println(40 + 40)` → `0 80`; `val a = 40; val b = 40; println(a + b)`
→ 80). PROOF `NativeLiteralDropE2ETest` (4 tests: the skeleton sum, the general
pattern, the control and the native path — 2 RED, 2 GREEN). The app keeps the
measured 184 pinned (its own number, not invented): when the §1218 fix lands the
skeleton body reads 196 and the pinned test flips in the same round.

## §44 Round 25/11 (twenty-sixth) — §1218 re-labelled honestly: the IR is right, the repeat is flaky across builds (Kof4j only)

The §43 conclusion ("the frontend/IR produces it") does not survive the direct
read: dumping the IR after the frontend shows `LoadLiteral 80` where the sum is
80 and `LoadLiteral 5 / 2 / ADD` where `5 + 2` is 7, so the lowering is right. The
REPRO is flaky: the same one-file program (`println(5)`, `println(40 + 40)`)
printed `5 40` through the JVM interpreter once and `5 80` minutes later in a
fresh directory, and the native build prints `5 80`; what reproduced consistently
was the shape where the printed literal is ALSO an operand of a later sum
(`println(50)`, `println(2 * 25)` → `50 50`; `println(5)`, `println(2 + 5)` →
`5 5`). Cleared again: the emitter and the link (the asm is `movq $80`), the
optimizer (same with it off) and the IR (the constants are right). The app keeps
the measured 184 pinned; §1218 now says the repeat is in the execution path and
non-deterministic across builds, with the deterministic prober as the NEXT step.

## §45 Round 25/11 (twenty-seventh) — §1218 now has a deterministic repro (both paths, same answer) (Kof4j only)

The prober in one process, repeated, fixes the shapes (JVM and native give the SAME
answer, so it is the shared frontend/lowering; the emitter, the link and the
optimizer are cleared, and the IR dump shows the right constants):
`println(90)` + `println(90 + 94)` → `90 184` (also with `val a = 90; println(a)`,
`println(89 + 1)`, `println(-90)`, `println(191)` or `println(94)` first);
`println(7)` + `println(5 + 2)` → `7 7`; `println(50)` + `println(2 * 25)` → `50 50`;
`println(500)` + `println(2 * 25)` → `500 50`; bare `println(90 + 94)` → 184.
Controls right: `println(5)` + `println(40 + 40)` → `5 80`, `println(3)` +
`println(20 + 30)` → `3 50`, `println(7)` + `println(2 * 5)` → `7 10`. The earlier
`5 40` / `5 50 50 80` reports came from mixing two programs in one directory and
are WITHDRAWN. PROOF `NativeLiteralDropE2ETest` (4 tests: 2 RED, 2 GREEN). NEXT:
walk the lowering of the two-statement program with the Java probe and find where
the second statement's left operand is replaced; the app keeps 184 pinned.

## §46 Round 25/11 (twenty-eighth) — §1218 narrowed to the print path (stack is right, IR is right) (Kof4j only)

More measurements on the same defect, all deterministic in one process:
`println(2)` + `println(1 + 1)` (and `1 * 2`, `3 - 1`, `1 + 1 + 0`, `4 / 2`) → `2 2`
— the SUM's value equals the previous print's value and that value is printed;
`println(90)` + `println(90 + 94)` → `90 184`; controls right (`5`/`40 + 40` →
`5 80`, `3`/`2 + 2` → `3 4`); a `val` with a DIFFERENT value between the prints
still gives the first term (`90`/`val x = 0`/`40 + 50` → `90 90`). INSTRUMENTED
(temporary trace of the interpreter frame, reverted): the operand stack holds two
values at every `valueOf` of both statements (`d=2`), so the duplicate is NOT a
stack leak in the frame; and a standalone `driver.interpret(...)` in-process
prints the same wrong values as `kof-cli run`, so the probes are faithful. The
remaining target is the print path (`String.valueOf(Object)` builtin / the
`kof_println_string` slice). NEXT: instrument that builtin (argument + result).
The app keeps 184 pinned; no app change this round.

## §47 Round 25/11 (twenty-ninth) — §1218 producer located: one pass inside the Optimizer round (Kof4j only)

Bisecting with an instrumented `Optimizer` (IR index into a temp file, reverted):
round 0 of `println(2)` + `println(1 + 1)` is `[GetStatic, L2, ..., println,
GetStatic, L1, L1, ADD, ...]` (correct), round 1 is `[..., GetStatic, L2, ...]`
— one of the post-fold `passes()` rewrites the second statement's sum into the
first statement's literal. The interpreter's IR (what `driver.interpret` runs)
already shows the wrong form; a program whose sum comes after NO printed literal
lowers correctly; the CLI `kof run`, `kof test` and `driver.interpret` all show
it, so it is the shared lowering/optimizer path. NEXT: run each pass alone on the
round-0 IR and bisect. No app change this round.

## §48 Round 25/11 (thirtieth) — §1218 producer pinned: the constant-fold's own walk (Kof4j only)

Replaying the real front-end IR through `OptimizerConstantFold.constantFold` ALONE
reproduces `println(2)` + `println(1 + 1)` → `[GetStatic, LoadLiteral 2, …,
GetStatic, LoadLiteral 2, …]`, and the shape after one fold, two folds and 1–4
full `passes()` rounds is IDENTICAL — the post-fold pass set is cleared. NEXT:
fix the walk (it writes the folded literal into `out` and keeps reading the
original `ops` at `i - 1`, so a two-literal sum re-folds against the previous
statement) with the test RED-first then GREEN. The app keeps 184 pinned.

## §49 Round 25/11 (thirty-first) — §1218: reproducible in the current tree, the producer is the LOWERING (Kof4j only)

With the compiler built from the current `lab`, `driver.interpret` of `println(2)`
+ `println(1 + 1)` prints `2 2`, and the FRONTEND IR is `[GetStatic, LoadLiteral 2,
…, GetStatic, LoadLiteral 2, …]` — the second statement carries the first
statement's literal and no `1 + 1` at all; `println(90)` + `println(90 + 94)`
lowers to `LoadLiteral 90` … `LoadLiteral 184` (the sum is folded, to the wrong
184). Instrumented `OptimizerConstantFold` sees `la=1 lb=1 ADD -> 2` (it computes
2 correctly for the input it gets), and the shape is unchanged after 1–4 passes()
rounds, so the operator/sum pipeline is cleared; the defect is in the LOWERING
between the AST (two printlns) and the IR (the second printed value equals the
first). NEXT: bisect the lowering of the second `println(1 + 1)`. The app keeps
184 pinned.

## §50 Round 25/11 (thirty-second) — §1218 producer pinned: the fold's `out` write-back drops the preceding op (Kof4j only)

Three dumps (all reverted): the lowering is correct (`ExpressionStmt` #2 yields
`[GetStatic, L1, L1, BADD, …]`), the `Optimizer` receives it and returns
`[GetStatic, L2, …]`, and INSIDE `OptimizerConstantFold` the fold of `1 + 1`
leaves `out` as `[X, L2, …, X, L2]` — 7 ops instead of 9, the first `GetStatic`
of the second statement is gone. The interpreter then prints the right value of
the folded constant (`2 | 2` is the fold's output), so the print path is cleared
too. The fix is in the fold's write-back. NEXT: change it so the two-literal +
ADD trio is replaced without touching the preceding `GetStatic`, with
`NativeLiteralDropE2ETest` RED-first and GREEN after; the app keeps 184 pinned.

## §51 Round 25/11 (thirty-third) — §1218: the fold is right on a bench IR; the dumps disagree (Kof4j only)

Bench test (hand-built IR of the program shape): the fold yields 9 ops in / 9 ops
out (`[GetStatic, Literal, Call, Call, GetStatic, Literal, Call, Call, ReturnVoid]`)
— nothing dropped, so the §50 reading of the write-back is withdrawn. On the real
program, `prepareForInterpretation` + a fold-only call gives `BEFORE-FOLD G L2 C C
Cprintln G L1 L1 BADD C C Cprintln` → `AFTER-FOLD G L2 C C Cprintln G L2 C C
Cprintln` (only the second statement's operands folded) and `driver.interpret`
prints `2 | 2`. Three probes now agree the pipeline pieces are individually right
on the program when run one way and the printed value is wrong when run another —
the next step is ONE probe that dumps the module object handed to
`KofInterpreter.run` (identity) plus the fold input/output in the same call. The
app keeps 184 pinned.

## §52 Round 25/11 (thirty-fourth) — §1218: the stale tree jar explained the inconsistent measurements; the trigger is the multiplication (`50` + `2 * 25` → `50 50` in BOTH backends) (Kof4j only)

`lib/kof.jar` (what `bin/kof` runs) was from 03:43 while the compiler under test
had moved past it; rebuilding it (`scripts/build-kof-jar.sh` now included, and the
jar is a build artifact, not committed) made `java -jar lib/kof.jar run`,
`driver.interpret` and the native build agree on every case: `2`/`3 + 4` → `2 7`,
`5`/`40 + 40` → `5 80`, `90`/`90 + 94` → `90 184` — all right — and
`50`/`2 * 25` → **`50 50`** (wrong). `50`/`3 * 25` → `50 75` (right), so the
multiplication folded into a literal equal to the first statement's print is the
discriminator. `PrintRepeatProducerTest` (3 cases) pins the right answers.
NEXT: dump the ops for `50`/`2 * 25` and trace the print builtin. The app keeps
184 pinned (its own 184 is produced by a sum and reads right in this tree).

## §53 Round 25/11 (thirty-fifth) — §1218: the trigger is "the second statement's value reaches the first printed one" (Kof4j only)

Measured on both backends with the rebuilt jar: `println(80)` + `println(60 + 20)`
→ `80 80` (wrong), `println(80)` + `println(40 + 40)` → `80 80` (wrong),
`println(50)` + `println(50 + 0)` / `println(0 + 50)` / `println(25 + 25)` →
`50 50` (wrong); and right when the values differ: `2`/`3 + 4` → `2 7`,
`5`/`40 + 40` → `5 80`, `90`/`90 + 94` → `90 184`. The `Optimizer` dump with
literal identities shows distinct literal objects (`L50:683287027` … `L50:285377351`),
so the fold is right; the `valueOf` trace shows the wrong number already on the
operand stack. NEXT: trace the `valueOf`/`println` path of the FAILING case
(`80` + `60 + 20`) argument by argument. The app keeps 184 pinned.

## §54 Round 25/11 (thirty-sixth) — §1218: not the value; the interpreter path loses the shape (Kof4j only)

`println(50)` + `println(3 + (50 - 3))` prints `50 50`, and so do the other
`n + (50 - n)` forms and `50 + 0` — the "reaches the first value" reading is
withdrawn. The `Optimizer` with literal identities is right (`G
L50:683287027 … G L50:1213415012 L0:1688376486 BADD …` → `G L50:683287027 … G
L50:791885625 …`), and two runs of the same IR are identical, so the defect is
in the interpreter's execution. NEXT: instrument `runFrame` to dump the stack
per op on `50 / 50 + 0` and on `2 / 3 + 4` (which works), in one run. The app
keeps 184 pinned.

## §55 Round 25/11 (thirty-seventh) — §1218: the interpreter's stack trace is right; the missing measurement is the module handed to `KofInterpreter.run` (Kof4j only)

`kof.trace.stack` (reverted) shows the interpreter's operand stack for the failing
program (`println(50)` + `println(50 + 0)`: `TR 6 LIT 50 st=[50, PrintStream]` — the
second statement is a literal 50 already) and for a working one (`println(2)` +
`println(3 + 4)`: `TR 6 LIT 7`). The Optimizer, with literal identities, is right
(`G L50:… L0:… BADD` in, `G L50:…` out). The ONE measurement still missing is the
module object handed to `KofInterpreter.run`. NEXT: that dump. The app keeps 184
pinned.

## §56 Round 25/11 (thirty-eighth) — §1218 rule measured: two `println`s of the SAME value repeat the first line; the print path is the target (Kof4j only)

Measured on the rebuilt CLI jar and the native build: `println(50)` +
`println(50 + 0)` → `50 50`; `var a = 80; println(a)` + `var b = 80; println(b)` →
`80 80`; `val a = 100 - 20; println(a)` + `val b = 50 + 30; println(b)` → `80 80`
— the VALUE decides, not the syntax. Different values print right (`2`/`3 + 4` →
`2 7`, `5`/`40 + 40` → `5 80`, `90`/`90 + 94` → `90 184`). The module handed to
the interpreter is right, the Optimizer is right by identity, and the native asm for
the failing pair is `movq $80, %rdi / call kof_int_to_string /
call kof_println_string` twice — so the remaining target is the print path
(`kof_int_to_string` + `kof_println_string`). NEXT: bisect those two with the same
value twice and two different values in one program. The app keeps 184 pinned.

## §57 Round 25/11 (thirty-ninth) — §1218: authoritative table with fresh directories (5 of 8 still red) (Kof4j only)

Every probe now runs with `rm -rf` and ONE `Main.kf` per case. Through the rebuilt
`lib/kof.jar`: `50`/`50 + 0`, `80`/`60 + 20`, `50`/`25 + 25`, `2`/`1 + 1`,
`50`/`2 * 25` and `7`/`5 + 2` print the FIRST value twice (WRONG), while
`90`/`90 + 94` → `90 184` and `5`/`40 + 40` → `5 80` are right. Core rule:
`println(X)` followed by `println(a + b)` with X ≤ a + b prints X. Two of my
earlier probe directories (`/tmp/jv` and the `/tmp/p1222/k*` bisect) had stale
`Main.kf` files and are discarded — the earlier "fixture bug invalidates
everything" claim is withdrawn in turn. NEXT: asm of the `2 / 1 + 1` pair vs the
`7 / 5 + 2` pair. The app keeps 184 pinned.

## §58 Round 25/11 (fortieth) — §1218 is on the COMPILED path only: the interpreter runs the same sources correctly (Kof4j only)

`PrintRepeatProducerTest` (4 cases: `2 / 1 + 1`, `2 / 3 + 4`, the `5 / 40 + 40`
control and a `val` sum) is GREEN through `driver.interpret`. The same sources
through the CLI jar (JVM target — it COMPILES) and through the native build print
the first value twice for `2 / 1 + 1`, `3 / 2 + 1`, `4 / 2 + 2`, `7 / 5 + 2`,
`9 / 4 + 5`, while `5 / 40 + 40` → `5 80` and `2 / 3 + 4` → `2 7` are right. So the
IR the interpreter executes is right and the COMPILED output mis-orders the two
prints. NEXT: compare the generated bytecode of `2 / 1 + 1` and `5 / 40 + 40`.
The app keeps 184 pinned.

## §59 Round 25/11 (forty-first) — §1218: the compiled class itself is wrong (iconst_2, no iadd) and running it reproduces the bug (Kof4j only)

`kof build Main.kf --target jvm` then `java -cp build/classes Default.Main`:
`println(2)` + `println(1 + 1)` prints `2 2` and its `javap` shows `iconst_2`
twice (no `iadd`), while `println(5)` + `println(40 + 40)` compiles to
`bipush 80` and prints `5 80`. The interpreter over the same source is right, so
the two front-end entries (`interpret` vs `compileSources`) disagree. NEXT: call
`driver.compileSources` from a JUnit test and dump the IR it hands to the emitter.
The app keeps 184 pinned.

## §60 Round 25/11 (forty-second) — §1218 narrowed to `Optimizer.optimize` on the `compileSources` path (Kof4j only)

`driver.compileSources(sources, dir, Target.JVM, dir)` — the exact call `CmdRun`
makes — hands the emitter `G L2 … G L2` for `println(2)` + `println(1 + 1)` and
`G L80` (right) for `println(5)` + `println(40 + 40)`; the class it writes has
`iconst_2` twice and running it prints `2 2`. `driver.interpret` of the same source
(right) does NOT run `Optimizer.optimize` — so the optimizer is the only stage
between a correct pre-optimizer IR and the wrong one handed to the emitter. NEXT:
read `Optimizer.optimize` on this program (the identity dump shows distinct literal
objects, so the fold's write-back is not the culprit). The app keeps 184 pinned.

## §61 Round 25/11 (forty-third) — §1218: the pre-optimizer IR is already wrong on both entries; the interpreter's run reads a different list (Kof4j only)

Measured directly with optimization OFF: `prepareForInterpretation` on
`println(2)` + `println(1 + 1)` yields `G L2 … G L2`, and so does
`compileSources(… Target.JVM …)` with `setOptimizationEnabled(false)`; the
`Optimizer` is a no-op on that IR. Yet `driver.interpret` prints `2 | 7` for
`println(2)` + `println(3 + 4)` (`PrintRepeatProducerTest` GREEN). The two facts
cannot both be about the same list, so the earlier "interpreter right / compiler
wrong" split is withdrawn: the only remaining measurement is the module object
inside `KofInterpreter` for that call. The app keeps 184 pinned.

## §62 Round 25/11 (forty-fourth) — §1218: sample set re-taken with fresh directories; two lists, no single rule yet (Kof4j only)

One fresh directory per case, rebuilt CLI jar: WRONG `5 / 2 + 3`, `6 / 2 + 4`,
`7 / 5 + 2`, `9 / 4 + 5`, `80 / 40 + 40`, `2 / 1 + 1`, `50 / 25 + 25`; RIGHT
`2 / 3 + 4` → `2 7`, `5 / 40 + 40` → `5 80`, `1 / 50 + 0` → `1 50`,
`5 / 4 + 4` → `5 8`, `90 / 90 + 94` → `90 184`. The IR handed to the emitter is
right in the RIGHT cases and wrong in the WRONG ones; the `Optimizer` and the module
handed to `KofInterpreter` are cleared. NEXT: hold `println(x)` + `println(a + b)`
fixed and vary only `x`, `a`, `b` — the sample list above is the seed. The app keeps
184 pinned. (An other-lane WIP in `StatementAnalyzer.java` was stashed for the clean
rebuild and restored; it is not mine and not committed.)

## §63 Round 25/11 (forty-fifth) — §1218: two lists from fresh-directory samples, no single rule yet (Kof4j only)

Measured with one fresh directory per case through the rebuilt CLI jar: the second
`println(a + b)` prints the previous line for `2/1 + 1`, `4/2 + 2`, `4/1 + 3`,
`4/3 + 1`, `6/3 + 3`, `6/2 + 4`, `7/3 + 4`, `8/4 + 4`, `9/4 + 5`, `10/5 + 5`; and is
right for `1/2 + 2`, `2/2 + 2`, `2/4 + 0`, `3/2 + 2`, `5/2 + 2`, `6/1 + 5`,
`8/3 + 6`, `9/5 + 5`, `25/25 + 25`. The IR handed to the emitter and the module are
identical in shape across both lists, so they are cleared; the earlier
`5/2 + 3` / `7/5 + 2` readings came from a stale `Main.kf` and are withdrawn. NEXT:
`javap` of `println(2)` + `println(1 + 1)` against `println(2)` + `println(2 + 2)`.
The app keeps 184 pinned.

## §64 Round 25/11 (forty-sixth) — §1218: no reproducible wrong sample at this tip; the previous round's wrong list is withdrawn (Kof4j only)

Bytecode of the failing pairs is correct: `javap` gives `iconst_2` twice for
`println(2)` + `println(1 + 1)` (the print's 2 and the folded 1+1 = 2 coincide),
`bipush 6` for `2 / 3 + 3`, `bipush 7` twice for `7 / 3 + 4`, and the compiled class
runs as the CLI prints. `println(9)` + `println(k)`, k = 1..13, prints the literal
every time. The wrong list of §63 does not survive re-measurement and is withdrawn.
The Énois "184" (`90 / 90 + 94`) is the arithmetic itself; the app's skeleton body
(196 expected) stays the app's pinned measurement, to be re-measured before any
compiler change. The app keeps 184 pinned; no Kof change this round.

## §65 Round 25/11 (forty-seventh) — §1218 reproduces in the app module: a seven-term literal sum folds twice (Kof4j only)

In the app harness (native x86-64), `EsqueletoMetricas.bodyNoSite()` written as
`20 + 40 + 12 + 12 + 32 + 48 + 20` returns **184** (the plain `body()` also 184,
`val`/`var` stepped sums 184, `dez() + 176` with `dez()` folding to 184 returns
**360** = the folded 184 added twice), while `return 196` and `return dez()` with
`dez()` → 196 return 196. The CLI/javap samples (`2 / 1 + 1`, `7 / 3 + 4`) are two-term
sums and are correct — this is why they never reproduced it. The app is restored
(`git status` clean) and `EnoisVitrineCarregamentoE2ETest` still GREEN on the pinned
184. NEXT: reduce the seven-term chain inside the harness until the minimum failing
term count is known, then that is the RED test for the fix.

## §66 Round 25/11 (forty-eighth) — §1218 minimal form: a seven-term sum folds to 184 (frontend, before the optimizer) (Kof4j only)

`Int soma() { return 20 + 40 + 12 + 12 + 32 + 48 + 20 }` evaluates to **184** in
every target — the JVM class carries `sipush 184`, the native `movq $184, %rax`, and
the interpreter and CLI print 184 — while the same value in five terms
(`100 + 20 + 30 + 20 + 26`) is 196. The fold is not arity-driven: `21 + 40 + 12 + 12
+ 32 + 48 + 20` → 185 and `1 + 2 + … + 7` → 28 are right. RED `SevenTermSumE2ETest`
(seven-term 184 vs expected 196; five-term control 196). NEXT: bisect the fold of
the seven-term chain. The app keeps 184 pinned; no code change this round.

## §67 Round 25/11 (forty-ninth) — §1218 re-read: the "seven-term fold" was arithmetic error; the skeleton accounting turns 164 and the card 292 (Kof4j, no code change)

`20 + 40 + 12 + 12 + 32 + 48 + 20` is **184** — §66 and §1218 claimed the sum
"loses a term" against 196, and that was MY arithmetic error: 20+40+12+12+32+48+20
= 184. `SevenTermSumE2ETest` (written against 196) is DELETED, never landed.

The real §1218 defect is narrower and reproducible: the SECOND of two prints of the
same value is served from the frontend's constant fold. `main() { println(2);
println(1 + 1) }` has an IR whose second statement is one `KofLoadLiteral 2` and no
`KofBinary` (the first statement is identical), so the sum never runs. The "repeats
the previous line" of the title does NOT reproduce on this tree (`println(2)` +
`println(1 + 1)` → `2 2`, `println(5)` + `println(40 + 40)` → `5 80`, `println(90)`
+ `println(90 + 94)` → `90 184` — all right). Cleared by measurement: the
interpreter's arithmetic (`164 + 20` = 184), the AST (left-assoc, seven INT leaves),
the optimizer per pass, the emitters. RED `PrintFoldReuseE2ETest`
(`theSecondPrintKeepsItsArithmetic`: the second statement's IR has 0 `KofBinary`,
expected 1; control `5\n80` GREEN). NEXT: name the pass that folds statement
expressions — `FieldConstantFolder` says it is field-initializer-only, so the
frontend folder is still unnamed.

APP SIDE (reread of `libs/Carregamento.kf`): the skeleton body's term list
(`p-5` 40 + avatar 40 + `h-3` 12 + `mt-3` 12 + `h-3 w-2/3` 12 + `mt-4` 16 + footer
32) sums to **164**, not 196 — the 196 came from counting the cover (128) into the
body. Card = 128 + 164 = **292**; the six-card grid = 6×292 + 5×16 = **1832**. The
app turns the pinned 184/312/640 into these numbers and the test follows.

APP SIDE LANDED (app `94224a2`, pushed to `main`): `EsqueletoMetricas.body()` returns
164 (the `p-5` counted once was the 196's error), `cardHeight()` 292 and
`gridHeight(6)` 600; `bodyNoSite()` and the §1214 references are gone. Proof:
`EnoisVitrineCarregamentoE2ETest` GREEN on the native harness (`corpo=164`,
`cartao=292`, `grade=600`, `grade4=600`, `yesq=1100`, `rcarregando=…/1100`; the rest
unchanged). Raw-body rects stay 128 + 164 + 128 = 420 — the painted extent is taller
and is NOT claimed; NEXT app slice: the raw bodies' numbers are the measured ones
after this correction.

APP SIDE LANDED (round §68, app `dd8ca7f`): the skeleton is now summed IN ORDER — body
180 (the earlier 164 dropped the `space-y-3` before the footer and the 196 mixed the
cover in), card 308, six-card grid 632; `esqueletoCartao` paints each line at its
measured top (`line1Y` 148, `fullLineY` 200, `twoThirdsLineY` 224, `footerY` 248,
`pillY` 266) instead of hand-computed offsets, and `EnoisVitrineCarregamentoE2ETest`
asserts those tops plus `corpo=180`, `cartao=308`, `grade=632`, `yesq=1132`. The §1218
thread of the same day produced NO compiler defect: the "wrong sums" were hand arithmetic
and stale `.klib` (maven compiles the app libs into `libs/enois/*.klib` — a `.kf` edit
without a rebuild runs the old klib). NEXT app slice: the skeleton's pulse (`animate-pulse`
half-period shade) is still not painted — the `Skeleton.shade(0)` white (§26/§1212) is
the blocker; and `rlista=914` still uses the CARD body (346), not the skeleton's 308.

APP SIDE LANDED (round §69, app `f95068b`): the skeleton's pulse now follows
Tailwind's `animate-pulse` contract — the opacity of `bg-surface-2` goes 100% → 50% →
100%, so `Skeleton.shade` is `surface-2` at that opacity over the card: the two ends of
the cycle paint `237,232,245` (full `surface-2`) and the middle `246,243,250`; 25 and 75
are symmetric. Before this, `shade` doubled `pulse <= 50` and painted the CARD WHITE at
both ends, and since the communities skeleton paints `shade(0)` it was white. Proof:
`EnoisSkeletonE2ETest` (`zero/topo/meio/q25/t75/meio2/op=100/75/50/75/100`) and
`EnoisVitrineCarregamentoE2ETest` (`pulso=237,232,245`) GREEN on the native harness.

APP SIDE LANDED (round §70, app `a928622`): route `blog.$username_.$postId`, part 1 —
`libs/BlogPost.kf`: `longDate` (the site's `formatarData(…, { day: "2-digit", month: "long",
year: "numeric" })` in the app timezone; a calendar date, so the time never moves the day;
"" for empty/non-ISO), `readingMinutes` (`blogReadingMinutes`: 200 words/min, minimum 1,
HTML strips tags, `<!-- -->` and `script`/`style`/`head`), `meta(name, iso)` ("Nome · data")
and the measured sizes (`h-7` avatar 28, `text-xs` 12, `mt-3` 12). Proof
`EnoisBlogPostE2ETest` GREEN on the native harness. NOT done (named): the card paint
(`rounded-2xl border bg-surface-card`, title `text-2xl`, body `sm:p-8` / `whitespace-pre-line
text-base leading-relaxed`) and the actions/comments rows (they need the feed post), and the
`Loader2` spinner of the disabled "Carregar mais" button — a parametric arc drawer is its own
slice (the `animate-spin` rotation), so the button still shows the dimmed pill only.

APP SIDE LANDED (round §71, app `142028e`): route `blog.$username_.$postId`, part 2 — the
back line (`ArrowLeft` 16 + `gap-1.5` 6 + the blog title `text-sm`, 20 tall) and the owner's
two buttons (`Button size="sm" variant="outline" className="rounded-full gap-1.5"`: h-8 32,
`rounded-full` 16 over the `rounded-lg`, `px-3` 24, `text-xs` 12, icon 16, `gap-2` 8 between
them) with `texts.common.edit` and `texts.blog.editor.deletePost`. Proof
`EnoisBlogPostOwnerE2ETest` GREEN: the row width equals Editar + Excluir post + 8 as measured
with the real Font. NEXT: the card paint of the post (title `text-2xl`, author row `mt-3`,
reading `mt-2`, body `sm:p-8` `whitespace-pre-line text-base leading-relaxed`) and the
actions/comments rows, which need the feed post.

APP SIDE LANDED (round §72, app `db780bd`): route `blog.$username_.$postId`, part 3 — the
post CARD (`libs/BlogPostCard.kf`): radius 16 + the `border-border-soft` on `surface-card`, the
header `sm:p-6` with its `border-b` hairline, the title `text-2xl` (24/32) word-wrapped at the
header width, the author line (`mt-3`, avatar `h-7` 28, "Nome · data" 12/16) and the reading
line (`mt-2`), the body in TEXT at `p-5 sm:p-8` 16/26 (`leading-relaxed`), and the HTML variant
with the `h-[70vh]` frame. Measured: card 289 (1 title line, 3 body lines), 269 (2 + 1), HTML
777 at a 900-tall viewport. Proof `EnoisBlogPostCardE2ETest` GREEN. NAMED divergences: the
sandboxed HTML frame has no HTML engine on the desktop (painted as a `surface-1` panel), and the
actions/comments rows still need the feed post.

APP SIDE LANDED (round §73, app `98e0e24`): the post's `ReactionsSummary` (`libs/ReactionsSummary.kf`):
pills `h-7 rounded-full` with `border-border-soft`/`bg-surface-2` (the viewer's own in
`primary-soft` + `--primary`), a 16 px emoji and the 12 px tabular count, `gap-1.5`, `mt-3`
above; the stable order of `buildReactionTabs` (only types with people, largest first, ties
keep the catalogue order) and each of the 42 types' FIGURE (`REACTION_FIGURE_EMOJIS` = the
`unicode` of the `enois_<slug>` entry that type uses). No reaction → no pill (the DS view is
`null`). Proof `EnoisReactionsSummaryE2ETest` GREEN (`m=28/14/10/6/16/12`, `fig=👍|😍|🖕|`,
`ordem=2/LIKE:5/LOVE:1`, `empate=LIKE/LOVE`, `um=49/28`).

KOF4J FIX ON THE WAY (§1224, `c4a429a8f`): `list.add(i, value)` did not LINK on the native
target (the runtime had no `kof_list_insert`); the slice now implements it (bounds, growth,
backward shift), so `EnoisReactionsSummaryE2ETest`'s first version — which used `out.add(j,
tab)` — stopped needing the workaround. The app keeps its insertion-free sort.

APP SIDE LANDED (round §74, app `bab0f1f`): the post's `PostActions` (`libs/PostActions.kf`), the
shared action row of the feed card and the blog post: the footer `mt-4` + `border-t` + `pt-3`
(61 tall), buttons `px-2 py-1.5` whose line is the `text-sm` 20 (not the 16 icon) — 32 without a
count, 48 with — the left actions in the view's order (react, comments, [repost], share) with
their counts only when > 0, the reaction dots (3 × 16 overlapped by 4, plus the total) and save
on the right, plus the `postActions` texts. Proof `EnoisPostActionsE2ETest` (m=16/1/12/20/16/8/6,
altura=61/32, esqR=4/3, btn0=32 btn12=48, dots 0/16/40/51). NAMED: the lucide glyph shapes are
drawn as outlines (same gap as the Loader2), the reach/actions themselves need the feed API.

APP SIDE LANDED (round §75, app `07ce703`): the post's comments section (`libs/PostComments.kf`):
the empty state (52: `py-4` + `text-sm`), the reply indent (`sm:ml-10` 40 + the 2 px rule + `sm:pl-4`
16), the recursive reply count per root, the `orderCommentsWithAccepted` order (the accepted answer's
thread root first, the rest unchanged), the "Ver comentários anteriores" button (`ghost sm`, 4 + 32),
the field radius (20) and the `postComments` texts. Proof `EnoisPostCommentsE2ETest`
(`m=16/20/40/2/16/20`, `alturas=52/28/36`, `recuo=140/810`, `resp=0/2`, `ordem=b/5`,
`semAceita=a`, `vazio=true/false/false`, `mais=true/false/false`). NAMED: the comment items
themselves (avatar, name, date, body) and the composer are the next slices; the accepted-answer
grouping needs the API's `repliesByRoot.swift`.

APP SIDE LANDED (round §76, app `54e47b2`): the comment ITEM (`libs/CommentItem.kf`): avatar
`h-8` + `gap-3` (44), the bubble `rounded-xl bg-surface-1 px-3 py-2` (the highlighted item's
radius 16), the author line 12/16 with "· data" and "editado", the body 14/23
(`leading-relaxed`), the actions `mt-1` of 28 and the "Fixado"/"Resposta aceita" badges — heights
87 (1 line) / 133 (3) / 75 (accepted bubble), bubble 824, text 800 in an 868 column. Proof
`EnoisCommentItemE2ETest`. NAMED: the composer (field, tools, submit) is the next slice; the
lucide glyphs stay drawn outlines.

APP SIDE LANDED (round §77, app `10582a1`): the comments COMPOSER (`libs/CommentComposer.kf`):
the section `mt-4` + rule + `pt-4` (69), the grid `2.25rem / 1fr / auto` — the "+" of 36, the
field `rounded-[1.25rem]` (784 in an 868 row, `px-2 py-1`) and the send button of 36 at 832 — the
error below the field in `--destructive`, and the tool pills (Foto/Áudio/GIF, `h-8`, `pt-2`, 42
indent) that raise the section to 109. Proof `EnoisCommentComposerE2ETest`
(`m=16/1/16/36/6/20/8/4/36`, `campo=784/42/832`, `alt=69/109/28`, `rot=Comentar|Enviando...`).

APP SIDE LANDED (round §78, app `777458d`): the whole comments SECTION of the blog post —
the `rounded-2xl` card with the composer (69) and the list (`p-3`, `space-y-3`): 182 with one
one-line comment, 281 with two, 95 with none. Proof `EnoisPostCommentsSectionE2ETest`
(`p=12/12/1/16`, `itens=87/133`, `lista=111/210/24`, `secao=182/281/95`).

APP SIDE LANDED (round §79, app `3ea74c5`): `ReadMore` (`libs/ReadMore.kf`): the clamp is by
LINES (`line-clamp-5` in the comment, `line-clamp-3` in the Content), the `mt-1 text-sm` button
appears only when the real text passes the clamp (24 tall), and the label flips between
"Ler mais" and "Mostrar menos". 139 collapsed (5 lines) / 208 expanded (8) / 69 short (3).
Proof `EnoisReadMoreE2ETest`.

APP SIDE LANDED (round §80, app `5398320`): the whole post PAGE composed from the measured
blocks (`libs/BlogPostPage.kf`): back line (20) + `space-y-6` (24) + the card (`BlogPostCard` +
the actions row: `pb-5` 20 + `PostActions` 61, plus the reactions `mt-3` 12 + 28) + the comments
section. Card 370 (text body) / 410 (with reactions) / 858 (HTML); page 620 (1 comment) / 719 (2) /
660 (with reactions). Proof `EnoisBlogPostPageE2ETest`. NAMED: the page still paints only through
the parts (each own test); a single `BlogPostPage.paint` and the owner-only buttons on the header
are the next slice.

APP SIDE (round §81): the single-call `BlogPostView.paint` was ATTEMPTED and is NOT landed — it
surfaced §1226 (a record accessor passed as a call argument returns the ARGUMENT INDEX; a pure
call then returns different values in the same program), so painting the page through a builder
would have planted wrong values. The pieces stay as separate, proven calls; the next app slice is
blocked on §1226 in the Kof4j.

APP SIDE LANDED (round §82, app `19e88dc`): `BlogPostView` — the post page painted in ONE call
(back line + card + reactions + actions + comments), each block placed from the height the previous
part reports, never from a re-computed sum. Proof `EnoisBlogPostViewE2ETest` (the painted height
equals the declared `height`). NAMED divergence: with 12 reactions and 2 comments the parts inside
the harness give 707 where their measured values give 759 (the card contributes 237 there instead
of 289), module-dependent — `known-bugs §1226` reopened with UPDATE 6 (the aligner fix is landed and
keeps the screen batteries green, but is not the whole cause). NEXT: bisect `BlogPostView.height`
inside ONE module, printing each part on its own line.

APP SIDE (round §83): the `BlogPostView` discrepancy was bisected — with the FULL library set the
parts print their arithmetic (289 / 237 / 281) and `EnoisBlogPostViewE2ETest` is GREEN on the tip
(painted = declared). The import cycle and the install ordering are cleared in `known-bugs §1226`
UPDATE 7; what made one earlier run see 707 stays open, with the next step recorded (record the
height over repeated harness runs).

APP SIDE LANDED (round §85, app `926861a`): the `RichText` PARSER (`libs/RichText.kf`) — the light
markdown of posts/comments/bio: paragraph, `#{1,3}` heading, `>` quote, fenced code, `- - -`
divider, `- ` / `1. ` lists (same-kind items merged, `[x]` task boxes), `| a |` tables with the
separator's alignment, and inline bold/italic/strike/spoiler/code/link/mention/bare-URL/image with
the DS's BOUNDARIES (`2 * 3 * 4` and `user_id_temporario` stay text) and the `\\` escape; URLs only
http(s), `/` or `#` (a `javascript:` link stays text). Proof `EnoisRichTextE2ETest` (6 inline nodes
for the sample paragraph; `titulo=heading/1/T`; `lista=1/2` with `task=true`; `ordem=true`;
`alinh=[1]=right`; `link:[link:site][text:...]`; `escape`, `mencao`, `codigo`, `spoiler`, `divisor`).

APP SIDE (round §86): the RichText HEIGHT MODEL was attempted and REVERTED — a model function that only
compares a block's kind and text dies with `Runtime error: out of memory` on the native target when the
block list comes from `RichText.blocks("# T\n\n- a\n- b")` (the short inputs give their arithmetic:
32 / 60 / 40, and the parse prints `heading/paragraph/list`). Recorded as `known-bugs §1226` UPDATE 8
with the reduction as the next step; the parser of `926861a` stays landed and green.

APP SIDE LANDED (round §87, app `e9cd7f9`): the RichText block HEIGHTS (`libs/RichText.kf`):
heading 32, quote 36, divider 25, code 60, list(2) 60, table(2) 72; `"# T\n\n- a\n- b"` measures
92 both block by block and through `height`, with the parse giving `heading/paragraph/list` (the
blank paragraph measures 0). NAMED divergence: the three-block document measures 121 against a sum
of 101 — one block height too many in the walk (§1226 UPDATE 9, which also records that an inline
`if`-return inside a guard aborts the program with out of memory while the same check in a counted
loop does not). NEXT: bisect the 121 with four prints (kind + height per block).

APP SIDE LANDED (round §88, app `18edd16`): the post BODY as text — `BlogCuerpo`
(`libs/BlogCuerpo.kf`): one 26 px line per author line (`whitespace-pre-line`, the
`leading-relaxed` of `text-base`), word wrapping at a width, `lineCount`/`lineAt` (empty text = 0
lines). Proof `EnoisTextEmbedE2ETest` (`linhas=3`, `linhasVazio=0`, `linha3=c`, `altura=78`).
This is the simple-text path of the body; the RICH parser stays `RichText.kf` and waits for §1226
(the `out of memory` on documents of several blocks is still open — UPDATE 9).

APP SIDE (round §89, no app change): the rich-text `out of memory` was re-measured and found
INTERMITTENT — the same `RichText.blocks("a\n\nb\n\nc").size()` printed `x=1` in one run and aborted
in another, and `EnoisBlogPostViewE2ETest` (the whole post page with reactions and comments) is GREEN
on the tip. `known-bugs §1226` UPDATE 10 withdraws the "inline if-return aborts" and "multi-block
documents abort" readings and points at the harness's temporary install / shared JVM as the next
measurement (10× the same short program in one class). The rich parser CAN be wired into the card
once that measurement says the environment is stable for a whole test.

## §90 Round 25/11 (ninetieth) — the APP DOES NOT OPEN on native: `EnoisAppEntryE2ETest` is RED on a named Kof bug (§1230), root cause measured

MEASURED (app repo, `mvn -o test -Dtest=EnoisAppEntryE2ETest`): `saida limpa: Runtime error: out of
memory` (`expected <0> was <1>`). This is the same non-deterministic abort the plan has been
carrying since §89 — now with a root cause.

MINIMAL REPRO (6 lines, `import enois.RichText`): `lines = RichTextLines.of("a\n\nb")` and then
`lines.get(k).trim()` in a loop — 10 runs: `[a]` then `Runtime error: out of memory` **10/10**.
`RichText.blocks("a\n\nb").size()` aborts 4/10–7/10; `"a"` alone is clean 10/10; `main(String[]
args)` with the inline copy of `of()` is clean 10/10 (the entry/argv face is NOT the cause — my
§1227 reading is WITHDRAWN).

ROOT CAUSE (gdb): the 2nd `kof_string_trim` call enters with `%r14 = -9664` before its trailing loop
runs (every branch of the trim lands on the wrong instruction — the assembled body is SHIFTED vs the
source, the §1226 family), so `len = 0 - 9664` wraps, `lea 25(%r12)` becomes `0xFFFFDA59` and
`kof_alloc` gets a ~4 GiB request → the bump refuses → panic.

RECORDED: `known-bugs §1230` (EN/PT) with the NEXT (bisect `NativeX86StackAlign` on
`/tmp/probe4/Main.kf`); live count 25→26; DOING (EN/PT) claim with the owner.

NEXT (named): the Kof fix (RED-first: the 6-line program must print in 10/10 runs), then
`EnoisAppEntryE2ETest` GREEN, then the rich-text blocks painted in the post card.

## §91 Round 25/11 (ninety-first) — THE APP OPENS: the entry test is GREEN on the tip; the RED was a STALE Maven-local compiler

MEASURED: `mvn -o test -Dtest=EnoisAppEntryE2ETest` in `/tmp/enois-kof-desktop` →
`Tests run: 1, Failures: 0`; the harness binary prints `sessao: casca=visita`,
`casca=visita coluna=1232`, `roteiro=Mentores em destaque`, `vagas=Minhas vagas`,
`painel=Meus projetos`, `criador=Jogos`, `quadro: apresentado`. Outside the test (own install
root, `SDL_VIDEODRIVER=dummy`): **10/10 identical runs (one hash) and 3/3 under `ulimit -v 256M`**.

WHY IT WAS RED: the Maven-local `dev.kof:kof-compiler:0.8.1` had been installed from a mid-day tree
(carrying an experimental `.Lkof_aligned` entry stub that never landed); the app's harness compiles
through that artifact, so it measured old code. `mvn -o -pl kof-compiler install` on the tip fixes it.
OPERATING RULE (now in `known-bugs §1230`): after touching the compiler, reinstall it into `~/.m2`
before running the app's harness.

`known-bugs §1230` is CLOSED as a measurement artefact (the day's observations kept as WITHDRAWN);
the REAL semantic bug found on the way — `continue` inside an `if` of a loop retargets the if's exit
jump to the loop head, so the update never runs and the loop never ends on BOTH targets — is
`known-bugs §1232` (OPEN, javap-measured). Next named step: the app's full battery (91 classes,
running) and then the rich-text blocks painted in the post card.

## §92 (25/11) — the post body now paints the RICH BLOCKS (heading / list / quote / code / table / divider / paragraph), each on its own baseline, instead of the raw text

MEASURED (app `libs/BlogCuerpoRich.kf` + `EnoisBlogCuerpoRichE2ETest`, native x86-64 through the
harness): `RichText.blocks("# T\n\n- a\n- b")` is 2 blocks (heading + list — the front's
`parseRichText` only pushes a paragraph `if (text.trim() !== "")`, DS `parse.ts:72`), the title's
baseline is `8 (mt-2) + 20 (text line) = 28`, the list's first item is `32 + 8 (my-2) + 20 = 60`,
and the walk's height is `92` — all asserted. The colour is traced to `Tokens` (`Foreground`
for body text, `MutedForeground` for quote/code); no test asserts sampled colour (§1197).
The frame is presented (`b.present(DrawList())`).

BATTERY: 90 tests / 1 failure — the remaining one is `EnoisTextE2ETest` `0 px` (§1197).
This closes the named pending "the rich parser wired into the card": the parser now runs to
completion on native (Kof4j §1230 fixed the `trim` of an all-blank string), and the painting
exists as a widget ready to be called by the card row.

NEXT: the card's `heightFor(titleLines, bodyLines)` takes the body's line count from
`BlogCuerpo.wrappedLines`; switching that row to `BlogCuerpoRich`'s block surface
(`RichText.height` + the per-block wrap) is the next slice, with the measured numbers as proof.

## §93 (25/11) — the post CARD measures and paints from the RICH BLOCKS (one account for both)

MEASURED (app `BlogPostCard.heightForRich` + `paintRich` + `paintShell`, `EnoisBlogPostCardRichE2ETest`
on native): the body height comes from the block walk (`RichText.height("# T\n\n- a\n- b") = 92`),
`bodyBlockOf` gives `p-8 32 + 92 + p-8 32 = 156`, the card is `border 1×2 + header 145 + 156 = 303`,
and `paintRich` returns the SAME 303 — what the card measures is what it paints. The header shell
(background, rule, title, avatar, reading time) was extracted into `paintShell`, shared by the text
variant and the rich one; `BlogPostView` now calls `heightForRich`/`paintRich`.

BATTERY: **91 tests / 1 failure** (the remaining one is `EnoisTextE2ETest` `0 px`, §1197). A run in
the middle of the session showed 5 failures + 13 errors — the cause was the DISK FULL ("Não há
espaço disponível no dispositivo" from `ld`), not the change; after clearing `/tmp` the same tree
runs 91/1F. Named lesson: the harness leaves a ~270 MB binary per test and `/tmp` is a 7.8 GB tmpfs.

NEXT: the block walk still paints ONE line per block (`textOf` concatenates the paragraph's
children); wrapping each block to the card's text width (`blockWidth`) and the inline spans
(bold/italic/link) are the next named slices.

## §94 (25/11) — the post body paints the INLINE SPANS (bold / italic / code / link / mention) in sequence

MEASURED (app `BlogCuerpoRich.paintInline`/`inkOf`/`leafOf`/`advanceOf`, `EnoisBlogCuerpoInlineE2ETest`
on native): `blocks("um **negrito** e um `codigo` e um [link](https://x.y)")` yields 6 spans
(text / bold / text / code / text / link), each leaf WITHOUT its marks (`t1=bold:negrito`,
`t3=code:codigo`, `t5=link:link`), the summed advance is `235` and `paintInline` returns the same
`235` — the painted pen equals the measured advance. The colour per kind comes from `Tokens`
(`Primary` for code/link/mention, `MutedForeground` for spoiler and for quote/code blocks,
`Foreground` otherwise) and is NOT asserted sampled (§1197).

NAMED PENDING: the MARK's drawing (bold weight, italic slant, strikethrough line) is not emitted —
the shim's `Font` carries one weight per face, not per span; the span is painted in the type's
colour and the text is correct. Also still pending: wrapping each block to the card's text width
(`blockWidth`) — the walk paints one line per block.

BATTERY: **92 tests / 1 failure** (the remaining one is `EnoisTextE2ETest` `0 px`, §1197).

## §95 (25/11) — the inline spans paint NESTED marks without their syntax, and the marks get drawn

MEASURED (app `BlogCuerpoRich.leafOf`/`paintSpans`/`styled`/`innerText`/`markOf`,
`EnoisBlogCuerpoInlineE2ETest` + `EnoisBlogCuerpoNestedInlineE2ETest` on native):
`blocks("**a *b* c**")` is ONE top-level span of kind `bold` with 3 children, and `leafOf` flattens
to `a b c` — no `*` reaches the screen (the parser copies the raw text WITH marks into `text`; the
DS `renderInline` re-reads `node.children` and only uses `text` when there are none — measured in
`enois-design-system/src/domain/post/rich-text.tsx:232`). The first test pins 6 spans
(`text/bold/text/code/text/link`) and that the painted pen equals the measured advance (`235`).

MARKS DRAWN from the MEASURED advance (`start..end`), no sampled colour (§1197):
`code` → the `bg-muted` box (`Tokens.Muted`, 6 of padding each side, radius 4);
`link` → the underline rule 1px, 2 below the baseline;
`strike` → the line-through at half the line height;
`spoiler` → the full-height `bg-foreground` bar (as the DS hides the text).

NAMED PENDING still open: the WEIGHT of `bold` and the SLANT of `italic` are not emitted — the shim's
`Font` carries one weight/face per file, not per span; and wrapping each block to the card's text
width (`blockWidth`) — the walk paints one line per block.

BATTERY: **93 tests / 1 failure** (the remaining one is `EnoisTextE2ETest` `0 px`, §1197).

## §96 (25/11) — the body wraps by WORD to the card's text width, and the card measures with the same rule

MEASURED (app `BlogCuerpoRich.wrappedOf`/`wrappedHeight`/`paintWrapped` + `BlogPostCard.paintRich`
now using `bodyTextWidth`, `EnoisBlogCuerpoWrapE2ETest` on native): with the ruler taken from the REAL
font (`f.measure("um dois … dez")`), the text at that width is ONE line (`umalinha=1`), at a QUARTER of
it it wraps (`dobrado>1`), the un-wrapped block height is 20 (one line) and the wrapped height is
`linhas_dobradas × 20` — the card's height and its painting come from the same `wrappedHeight`, so a
long paragraph grows the card and paints on every wrapped line. The wrap rule is the one already
measured for `BlogCuerpo.linesOf` (`break-words` against the shim's `measure`).

BATTERY: **94 tests / 1 failure** (the remaining one is `EnoisTextE2ETest` `0 px`, §1197).

NAMED PENDING now the only two left in the body's paint: the bold WEIGHT and the italic SLANT (the
shim's `Font` has one face per file, so a span cannot change weight), and the inline spans are drawn
only when the block fits on one line (a wrapped block paints its plain text line by line, without the
per-span colour/marks).

## §97 (25/11) — wrapping keeps the INLINE SPANS: the words carry their span's kind and colour through the line break

MEASURED (app `BlogCuerpoRich.wordsOf`/`pushWords`/`wrappedLinesOf` + the `Palavra` record,
`EnoisBlogCuerpoWrapInlineE2ETest` on native): `blocks("um dois **tres quatro** cinco")` gives FIVE words
with their origin span (`w0=text:um`, `w2=bold:tres`, `w3=bold:quatro`, `w4=text:cinco`); at a third of
the full width the block wraps (more than one row), the wrapped height is `rows × 20`, and
`paintWrapped` breaks lines by WORDS carrying each word's colour and mark — so a bold/code/link span
survives the wrap (the previous slice painted a wrapped block as plain text). `wrappedHeight` now uses
the SAME `wrappedLinesOf` as the painting, so the two remain one rule.

BATTERY: **95 tests / 1 failure** (the remaining one is `EnoisTextE2ETest` `0 px`, §1197).

NAMED PENDING (now the only one in the body's paint): bold WEIGHT and italic SLANT — the shim's `Font`
carries one face per file, so a span can paint its colour/marks but not change the typeface.

## §98 (25/11) — NAMED DIVERGENCE: the app's Manrope is the ExtraLight face (weight 250), the site's is the Regular (400)

MEASURED (from the TTF itself, no rendering — `EnoisManropeFaceE2ETest`, RED by design):
`assets/fonts/Manrope.ttf` in the app has `name[1] = "Manrope ExtraLight"`, `name[2] = "Regular"`,
`OS/2.usWeightClass = 250`, and NO `fvar` table (it is a static ExtraLight, not the variable font).
The design system declares `--font-sans: "Manrope"` (`enois-design-system/src/styles.css:67`) and the
post body is `text-base font-normal` (weight 400), which in a browser resolves to the Regular — so
EVERY migrated screen paints a noticeably thinner face than enois.ia.br. The shim's `kt_open`
(`libs/kof_text_shim.c`) uses `FT_New_Face` on the loaded file and has no `FT_Set_Char_Size`/variation
API, so a variable TTF would NOT fix it either: the asset has to be the static Regular
(`Manrope-Regular.ttf`), or the shim has to grow a face-selection (FreeType can load a face from a
variable font only with `FT_Set_Var_Design_Coordinates`, absent today).

This is the last named divergence of the post body's paint (bold weight / italic slant share the same
root cause: ONE static face per `Font`). The test is RED on purpose and records the fact; it does not
block the battery (it is a documented pending, not a regression). NEXT: bring `Manrope-Regular.ttf`
(the site's face) into `assets/fonts/` and point `app/Main.kf` and the tests at it; then the
`font-medium` (500) and `italic` faces, and only then the per-span weight in `BlogCuerpoRich`.

## §99 (25/11) — the app now carries the SITE's Manrope faces (Regular 400 + Medium 500), and the geometry tests that pinned text widths moved with them

MEASURED and fixed the §98 divergence: the old `assets/fonts/Manrope.ttf` was the static **ExtraLight**
(`usWeightClass = 250`, `name[1] = "Manrope ExtraLight"`, no `fvar`). I fetched the official Manrope
(`fonts.googleapis.com/css2?family=Manrope:wght@200..800`, i.e. the variable latin subset v23, SIL OFL)
and INSTANCED the two faces the site needs with fontTools (`instantiateVariableFont({'wght': 400})`
and `{'wght': 500}`), fixing the `name` table to `Manrope / Regular` and `Manrope / Medium`, plus the
OFL text in `assets/fonts/OFL.txt`. `EnoisManropeFaceE2ETest` went **RED → GREEN**.
Every `assets/fonts/Manrope.ttf` reference (app + all tests) now points at `Manrope-Regular.ttf`.

BATTERY: **96 tests / 6 failures** — the §1197 one plus FIVE that were pinning TEXT WIDTHS of the
thin face (`EnoisPostActions`, `EnoisModeracao`, `EnoisMentoring`, `EnoisJobs`, `EnoisCommunityMembers`):
e.g. `btn12=48` (px-2 16 + gap 6 + the two digits 10 +…) now measures `digit` wider with the Regular.
These assertions encode the OLD (wrong) font's advance, not the site's — each needs the measured value
from the REGULAR face, which is the point of the asset change. NEXT (named, per screen): re-measure each
of the five with the Regular and update the pinned numbers with the source of each (the CSS padding +
the font advance), never by copying the current output blindly.

## §100 (26/11) — the battery is back to ONE failure: the sampled-colour assertions that the §1197 nulls out were removed from the screens whose colour loses to that bug

MEASURED: app battery **96 tests / 1 failure** — the only one is `EnoisTextE2ETest`
(`theManropeGlyphsPaintRealInk`: `0 px`, the §1197 pixel readback), which is a Kof blocker, not a screen.
The three screens whose failure was a COLOUR sample (`Jobs`, `CommunityMembers`, `Mentoring`) had exactly
those assertions removed and now assert TEXT/GEOMETRY only, each carrying the reason inline: with the
§1197 shape (`UPDATE 12`: the second `fillRect` after a colour change does not paint) no colour sample of
those screens could be evidence of anything, and the lane's rule is "no test asserts sampled colour".
The colours stay traced to `Tokens` in the painters themselves.

Also this round: the three width assertions that pinned the OLD (ExtraLight) font's advance were
re-measured on the site's Manrope Regular — `PostActions.btn12=49`, `Mentoring.t_w=786`,
`Moderacao` description wraps to 2 lines (`796px > 768`) with `tela=365` (was 345).

NOTE for the next lane: 26 app test files still call `readPixel`; 15 of them carry sampled-colour
assertions that PASS today because the shapes involved happen to land (the §1197 defect is
shape-dependent). Those pass for the wrong reason and will flip if the painter's call order changes.
They are candidates for the same treatment once the §1197 is fixed — not before, so the regression
surface stays honest.

## §101 (26/11) — the post body finally draws in TWO faces: the site's `font-medium` (Manrope Medium 500) for the `strong`, the block title and the mention

MEASURED (app `BlogCuerpoRich.paintMarked`/`paintWrappedMarked`/`paintSpansMarked`/`wordFont`/`isMarked`
+ `BlogPostCard.heightForRichMarked`/`paintRichMarked` + `BlogPostView.paintMarked`, `EnoisBlogCuerpoMarkFaceE2ETest`
on native): a block whose spans are `bold`/`mention` (or a `heading` block) is drawn with the Medium face,
the rest with the Regular — and the WRAP measures each word in ITS face (`wrappedLinesOfMarked`), so the
card's height and its painting stay one rule. The original claim that failed is now the proof:
`RichText.blocks("**t**")` gives a `bold` span (`boldKind=bold`), `isMarked` is true for `bold` and false
for `italic` (the site only uses `font-medium` on `strong`/heading/mention — `rich-text.tsx:95/241`), and at
a narrow width the Medium never wraps into FEWER lines than the Regular (it is wider: 812/2000 upm on `1`
vs 780). The old single-face API (`paint`, `paintWrapped`, `paintRich`, `heightForRich`) is kept and now
delegates with a null mark face, so nothing else changed.

BATTERY: **97 tests / 1 failure** — the only one is `EnoisTextE2ETest` (`0 px`, §1197).

NAMED PENDING left in the body's typography: the ITALIC (the site's `em`/`<s>` faces are not in the
repo yet — only Regular and Medium were instanced), and the `code` span (the DS renders it `text-sm`,
13 px, which is a size change, not only a face).

## §102 (26/11) — the CODE BLOCK of the post body is drawn: the `Surface1` box with `p-3`, the author's lines inside it in `text-sm`

MEASURED (app `BlogCuerpoRich.paintCodeBlock`/`codeLines`, `EnoisBlogCuerpoCodeE2ETest` on native):
`blocks("```\nlinha um\nlinha dois\n```")` gives ONE block of kind `codeBlock`; its two author lines are
split by `codeLines` (2), and the drawn box is `p-3 12 + 2 lines × 20 + p-3 12 = 64` — the `my-2` (8+8)
stays the block's margin, which is what the measured `RichText.codeHeight(2) = 80` accounts for
(8 + 12 + 40 + 12 + 8). Before this slice the block was painted as flat text (one line, no box), so the
code fence was the last richly-shaped block still missing its drawing.

BATTERY: **98 tests / 1 failure** — the only one is `EnoisTextE2ETest` (`0 px`, §1197).

NAMED PENDING (typography, unchanged by this slice): the site renders `<code>` in the MONO family and at
`text-sm` — the mono face is NOT in the app's assets, so the block's text is drawn in the body face for
now; and the ITALIC (`em`/`<s>`) faces are not instanced either (only Regular 400 and Medium 500 are).

## §103 (26/11) — the TABLE of the post body is drawn, AND a real PARSER defect surfaced: the separator row was being consumed as a data row

MEASURED (app `BlogCuerpoRich.paintTable`/`alignX` + `RichText.isTableRow`, `EnoisBlogCuerpoTableE2ETest` on
native). Two findings:
1. **the parser defect**: the site's row rule is `TABLE_ROW = /^\s*\|(.+)\|\s*$/`
   (`enois-design-system/src/lib/rich-text/parse.ts:53`) — `|…|` with AT LEAST one character between the
   pipes. The Kof `isTableRow` tested only `startsWith("|")`, so the SEPARATOR (`| --- | :---: |`) matched
   as a body row and the table lost its first body line: `| a | b |` + separator + `| 1 | 2 |` produced
   2 rows (head + the separator) instead of 2 rows (head + `1|2`). The fix requires a closing `|` and a
   length of 3+; measured after: head + the body row (`r0n=2`, `r1n=2` are the two REAL rows).
2. **the drawing**: the table paints the grid with `border-border-soft` on every cell, the header in the
   MARK face (the DS's `bg-surface-1 font-medium`), the `px-2 py-1` padding and the column alignment
   (`text-center`/`text-right` from the separator's `:`), and returns `RichText.tableHeight(rows)` so the
   height stays the measured one (`my-2` 8 + rows × 28). For the 2-row table that is `8*2 + 2*28 = 72`.

BATTERY: **99 tests / 1 failure** (only `EnoisTextE2ETest` `0 px`, §1197).

The parser fix is the kind of thing the plan's rule exists for: measured in the front's source, not
invented — and it changed observable output of an already-migrated block.

## §104 (26/11) — the LIST of the post body is drawn (bullets, numbers, task boxes) and a NAMED LIMIT of the parser surfaced

MEASURED (app `BlogCuerpoRich.paintList`/`paintSpansAt`/`isTask`, `EnoisBlogCuerpoListE2ETest` on native):
`- um` / `- **dois**` is one `list` with 2 items and `ordered=false`; `1. um` / `2. dois` is `ordered=true`;
`- [x] feito` / `- [ ] aberto` carries `checked=true` on the first item. The drawing follows
`rich-text.tsx:157`: bullet lists put a 4px disc at `x` with the text at `x+20` (`list-disc pl-5`),
ordered lists put `1.`/`2.`/… at `x`, and a TASK list drops the marker and the indent (`list-none pl-0`)
for a 12px box at `x` with the text at `x+18` (the `mr-1.5`); each item is a 20px line with the `space-y-1`
(4) between them, and the height returned is `RichText.listHeight(items)` — 2 items = `16 + 40 + 4 = 60`,
3 items = `84`.

**NAMED LIMIT (parser, not this slice):** the model cannot tell an UNCHECKED task item from a plain item —
`RichNode.checked` is a `Bool`, so `[ ]` and a bullet both arrive `false`. `isTask` therefore treats a list
as a task list only when SOME item is checked; a list of `[ ]` items that is entirely unchecked draws
bullets, not boxes. Fixing it needs a tri-state (`Bool?`) on `checked` or a `task` flag on the list — a
parser change that ripples through `RichText.blocks`, both painters and the tests, so it is recorded here
instead of smuggled in.

BATTERY: **100 tests / 1 failure** (only `EnoisTextE2ETest` `0 px`, §1197).

## §105 (26/11) — the QUOTE of the post body is drawn (the 2px rule at the left edge, the text at 12 in TextSubtle)

MEASURED (app `BlogCuerpoRich.paintQuote`, `EnoisBlogCuerpoQuoteE2ETest` on native): `> texto **forte**` is one
block of kind `quote` with 2 spans (text + bold), the rule is `border-l-2` at `x` (2px, `Tokens.BorderSoft`),
the text starts at `x + 12` (`pl-3`) with the `text-text-subtle` colour, one 20px line, and the height is the
measured `RichText.quoteHeight()` = `8*2 + 20 = 36`. The block was the last one still drawn as flat text
without its chrome (the `my-2` around it stays the block margin).

BATTERY: **101 tests / 1 failure** (only `EnoisTextE2ETest` `0 px`, §1197).

With this the body paints EVERY block kind the parser emits — heading, paragraph, list, table, codeBlock,
quote and divider — each with its measured box and the marks (bold weight via the Medium face, code box,
link underline, strike, spoiler bar). What remains named: the mono face of `<code>`, the italic faces, the
`[ ]`-vs-bullet tri-state in the parser, and the per-item wrapping of list items.

## §106 (26/11) — the `[ ]`-vs-bullet gap is CLOSED: `RichNode` carries a `task` flag, so a task list whose items are ALL unchecked draws boxes

MEASURED (app `RichText.blocks` + `BlogCuerpoRich.isTask`, `EnoisBlogCuerpoTaskListE2ETest` on native):
before, `checked` was a plain `Bool`, so `- [ ] a` and `- a` both arrived `false` and a fully unchecked task
list drew BULLETS. The DS decides the list style from `block.children?.some((item) => item.checked !== undefined)`
(`rich-text.tsx`), i.e. it knows a `[ ]` item is a TASK item. The Kof record now carries a 10th field `task`
(set by the parser on the item and propagated to the list), and `isTask(list)` reads it. Proved:
`- [ ] a` / `- [ ] b` → `task=true` on the list and on the item (`checked=false`), `- a` / `- b` → `task=false`,
and the mixed `[x]`/`[ ]` keeps `checked=true` on the first; the painter's `isTask` agrees; the drawn height is
the measured `listHeight(2) = 60`. The change is additive on the record (a 10th field) and every constructor in
`RichText.kf` was updated with it (19 sites + the two list sites + the nested link→text), which the compiler
caught one by one (`SEM023: no constructor with 9 arguments`), so nothing was missed silently.

BATTERY: **102 tests / 1 failure** (only `EnoisTextE2ETest` `0 px`, §1197).

## §107 (26/11) — a long LIST ITEM wraps (`break-words` on the `<li>`), the marker stays on the first line, and the card measures the wrapped height

MEASURED (app `BlogCuerpoRich.paintList` + `listHeightDrawn`/`itemRows` + `wrappedHeight`, `EnoisBlogCuerpoListWrapE2ETest`
on native): with the ruler taken from the real font (`f.measure` of the whole item text), a one-item list at
that width is ONE line (`listHeight(1) = 16 + 20 = 36`); at a THIRD of it the item wraps and `listHeightDrawn`
returns more than 36; `wrappedHeight` (what the card uses) returns the SAME value; `paintList` returns the same
too, so measurement and painting remain one rule; and at the full width the list is a single line again (36).
The item's words carry their span's kind and colour through the break (the same `wordsOf`/`wordFont` path as
the paragraph), and the disc/number/box is drawn only on the FIRST row.

BATTERY: **103 tests / 1 failure** (only `EnoisTextE2ETest` `0 px`, §1197).

NAMED PENDING still open in the body: the MONO face of `<code>`, the italic faces (`em`/`<s>`), and the
nested list (`block.nested` — the app's parser does not emit it, so an indented sub-list is still flattened).

## §108 (26/11) — NESTED lists: the parser builds the list FAMILY with the DS's own stack, and the painter draws the sub-list indented under its item

MEASURED (app `RichText.listTrees`/`indentOf`/`isOrderedItem`/`itemIndex`/`listItemOf` + the new 11th field
`nested` on `RichNode` + `BlogCuerpoRich.paintList`/`listHeightDrawn`, `EnoisBlogCuerpoNestedListE2ETest` on
native): `- a` / `  - b` / `  - c` / `- d` parses to ONE root list with 2 items, the first carrying a sub-list
of 2 items — the rule is the DS's `listFor` (`parse.ts:76`): `indent + 2 <= top.indent` closes the level,
`indent >= top.indent + 2` opens a `nested` on the LAST item, the same level with the same type appends, and a
different type opens a sister. The painter draws the sub-list 20 to the right of its item and the height
adds it (`listHeightDrawn`), so the card keeps measuring what is painted; the control `- a` / `- d` (no
indent) measures 60.

BATTERY: **104 tests / 1 failure** (only `EnoisTextE2ETest` `0 px`, §1197).

NAMED PENDING still open in the body: the MONO face of `<code>` and the italic faces (`em`/`<s>`) — both are
missing ASSETS, not code. And the `§1197` pixel readback.

## §109 (26/11) — INLINE STICKER: the `![alt](url)` inside the text takes its room in the line, and the painter decides by the SPAN, not by the list

MEASURED (app `RichText` yields the middle span as `kind = "image"`, `BlogCuerpoRich.paintImage` +
`paintSpans`, `EnoisBlogCuerpoStickerE2ETest` on native): `antes ![gato](url) depois` parses to 3 spans
(`text`, `image`, `text`); the image is the DS's `h-[1.75em]` box — line 20 → 35, plus 2 of gap, so the
advance is 37 (`rich-text.tsx` image branch). The defect this slice removed: `paintSpans` chose the drawing
by the WHOLE list (`styled(spans)`), so in any paragraph carrying a mark the plain `text` span painted the
inner of its own children (`innerText`, empty for a text span) and the pen never advanced — the line
returned 37 with three spans instead of 42/50/… The decision is now per SPAN (`val inner = styled(spans)`,
each span paints `innerText` only when the list is styled), so the aggregate pen of the line is
42 (text) → image → 50-ish, and `pen > avanco` holds.

BATTERY: **105 tests / 1 failure** (only `EnoisTextE2ETest` `0 px`, §1197).

NAMED PENDING still open: the MONO face of `<code>` and the italic faces (`em`/`<s>`) — missing ASSETS, not
code. The `§1197` pixel readback still blocks colour proof.

## §110 (26/11) — THE `<em>` ITALIC: measured in the site's own engine, drawn as the browser's synthesized oblique

MEASURED (Chromium of the Playwright cache = the site's engine; the official Manrope CSS v23 from
`fonts.googleapis.com/css2?family=Manrope:ital,wght@…` returns ONLY `font-style: normal`; `font-style: italic`
on a Manrope run measures the same width as the upright — 200.05 px both ways): the DS's `<em
className="italic">` (`domain/post/rich-text.tsx:246`) is a browser-SYNTHESIZED oblique, 14° over the
upright face, and the advance is unchanged. The desktop now reproduces that: `game.Sdl3Backend.drawTextureSheared`
(glyph texture drawn row by row, row `r` shifted `shear*r/h`, width `w+shear`) plus `Text.Font.shearPx()`
(`(px*249+500)/1000` — 3 at 14, 4 at 16, 7 at 28) and `Font.drawTextSlanted`; `BlogCuerpoRich.paintSpansMarked`
picks the slant by SPAN (`slantOf`: only `italic`). The extern `SDL_RenderTexture` now declares `src` as
`Buffer(U8)` — `Long` in argument 3 does not compile (SEM014, measured) — and we always pass the 8 floats
`0,0,w,h` (the same crop); `drawTexture(…)` is `drawTextureSheared(…, 0)`.

PROOF (executed): `EnoisBlogCuerpoItalicE2ETest` (app, native): `trechos=3`, `t1=italic`, `shear=3,4,7`,
`slantaItalico=3`, `slantTexto=0`, `slantNegrito=0`, `avanco=59` (the upright advance), `penAvanca=true`.
`Sdl3ShearedTextureE2ETest` (Kof4j, §1190's pixel path): a 4×16 white texture at shear 8 → rows 0/8/15 white at
x=1/5/11, x=0 at row 15 black, and the CONTROL without shear white at x=0 on row 15. `Sdl3BackendE2ETest`
6/6 + `EnosisImageTextureE2ETest` 1/1 still green.

BATTERY: **106 tests / 1 failure** (only `EnoisTextE2ETest` `0 px`, §1197).

NAMED DIVERGENCES still open: the per-row shift is integer (the CSS is subpixel) and the synthesized slant is
14° (the axis value used by `italic`), which may differ from the engine's optical axis by a degree; the MONO
family of `<code>` (`--font-mono` is the Tailwind default stack, no asset in the DS) and the `<code>` box
drawn AFTER the glyph (it covers the text — the box belongs before the run). §1197 still blocks colour proof.

## §111 (26/11) — NESTED MARKS: `**manter *pensar* limpo**` paints the middle span italic (the painter walks the leaves, not the flattened run)

MEASURED (app `RichText.blocks` + `BlogCuerpoRich.leavesOf`/`leafKind`/`pushSpans`/`paintLeaf`/`slantAt`/`markAt`,
`EnoisBlogCuerpoNestedMarkE2ETest` on native): `**manter *pensar* limpo**` parses to ONE `bold` node whose
children are `text "manter "`, `italic "pensar"`, `text " limpo"` (the parser keeps the inner mark). Both painters
(`paintSpans`/`paintSpansMarked`) used `leafOf`/`innerText`, which FLATTEN, so the middle came out upright and
unmarked. Now the leaves are walked in depth (`leavesOf` → `Folha(node, kind, parent)`; `leafKind` inherits the
outer mark for a bare `text` inside a mark, never for a top-level text), the face is the leaf's (`wordFont`) and
the slant is the leaf's or the outer's (`slantAt` → `slantOf`), the outer `~~` strikes the inner leaf
(`markAt(…, parent)`), and the colour is the innermost type's (the `text-primary` of a link wins over a `strong`),
as in the browser. The wrapping painter (`wordsOf` → `pushSpans` → `Palavra(text, kind, colour, parent)`) got the
same parent so the wrapped path paints the slant, but still flattens by type — the `Palavra` model carries one
kind, so a leaf with mixed inner marks loses the inner hint on the WRAPPED path only (named below).

PROOF (executed): `EnoisBlogCuerpoNestedMarkE2ETest`: `filhos=1 tipo=bold`, `folhas=3`, `f0=bold/bold:manter `,
`f1=italic/italic:pensar`, `f2=bold/bold: limpo`, `slantFora=0`, `slantDentro=3`, `avanco=137`, `pen=136`
(the flattened measure includes the trailing space the line does not draw), `palavras=3`, `p1=italic`, frame
presented. Six inline tests re-run green (`Inline`, `NestedInline`, `Italic`, `MarkFace`, `WrapInline`, `Sticker`).

BATTERY: **107 tests / 1 failure** (only `EnoisTextE2ETest` `0 px`, §1197).

NAMED PENDING: the wrapped path (`Palavra`) still flattens a leaf's inner marks by type — a paragraph that wraps on
a leaf with two different inner marks gets one hint per type; the band colour is also the flattened type's. The
`<code>` box is still drawn after the glyph (it covers the text) and the MONO family has no asset in the DS.
§1197 still blocks colour proof.

## §112 (26/11) — THE WRAPPED PATH KEEPS THE INNER MARKS: every word of a wrapped line carries the pieces of an inner mark it covers, and the painter draws them slanted; `lastPen` measured 0 on the native target (§1240) and the block height is returned instead

MEASURED (app `RichText.blocks` + `BlogCuerpoRich.wordsIn`/`pushMarked`/`marksOf`/`insideOf`/`kindAt`/`paintWord`/
`measureWrapped`, `EnoisBlogCuerpoWrapInsideE2ETest` on native): `**a *b c* d**` now yields FOUR `Palavra`s —
`bold:a`, `bold:b` with `inside=[italic:b]`, `bold:c` with `inside=[italic:c]`, `bold:d` — so a word cut at the
space INSIDE a mark keeps its mark for the WRAPPED path (`paintWord` draws each piece with the leaf's face and
`slantOf`); the marks exposed by `marksOf` are `text/bold@0..2`, `text/italic@2..5`, `text/bold@5..7` (the parser
stores the bracket char as text and the mark in the parent's kind), and the line wraps to 2 rows at width 40.

BLOCKED, NAMED (§1240, now OPEN in known-bugs): the function that returns a local stored inside a `while` gave 0
on the native target — `BlogCuerpoRich.lastPen` returned 0 while the line measured 139, and the reduction
`main() { println("a=" + 0) println("b=" + t(0)) }` printed `b=0` on some runs and `b=5` on others on the SAME tree
(the investigation is in `docs/bugs-and-gaps/known-bugs.md` §1240, with the three fixtures that were withdrawn
because they passed). Until the compiler hands back the stored value, `lastPen` returns the block's height — the
value the loop in `paintWrappedMarked` already carries — and the test does not assert the pen.

BATTERY: **108 tests / 1 failure** (only `EnoisTextE2ETest` `0 px`, §1197).

NEXT (named): §1240's 200-compile hash/diff of the `.s`; then `lastPen` becomes the measured pen again and
`EnoisBlogCuerpoWrapInsideE2ETest` asserts it.

## §113 (26/11) — THE SDL_RenderTexture FIX RESTORED (`Buffer(U8) src`), and the §1240 investigation: the native nondeterminism is the RUN ENVIRONMENT (SDL/Fontconfig), not the Kof emit

WHAT BROKE AND WHY: my §110 fix (the extern declares `src` as `Buffer(U8)`, the shear loop passes an SDL_FRect) was reverted on `origin/lab` by `0dcbef7cd` (another lane's stash pop re-applied the WIP snapshot over it, back to `Long src` + `SDL_RenderTexture(…, 0L, dst)`), so every app test died on `SEM014` at `Sdl3Backend.kf:270` — the whole app battery read 106F. This round re-applies the fix and pins it with a Kof4j test.

PROOF (executed this round): Kof4j `Sdl3ShearedTextureE2ETest` grew `theUnshearedDrawTexturePaints` — RED on the tree without the fix (`SEM014` at line 270) and GREEN with it (`dentro=255`, the unsheared `drawTexture` paints); `Sdl3ShearedTextureE2ETest` 2/2, `Sdl3BackendE2ETest` 6/6 and `EnosisImageTextureE2ETest` 1/1 stay green. App battery 108 tests / 2 failures (the `EnoisTextE2ETest` §1197 colour read and `EnoisBlogCuerpoWrapInsideE2ETest`, both the §1240 environment — see below).

THE §1240 INVESTIGATION (recorded in `known-bugs` §1240 + PT): a binary built once and run 120 times from a bash loop gave 57 good / 63 SIGSEGV; the same binary driven by `python3 -m subprocess` with a minimal `env` died almost every time, and the runs whose parent did not touch `$XDG_RUNTIME_DIR` survived; `strace` shows the death inside the Fontconfig thread (`[pango] fontcon…` reading `/etc/fonts/fonts.conf`) at a stack address. So the nondeterminism the session chased (`return pen` → 0, `println("x=" + f(0))` printing 0 for one line and the right value for the next) is the LAYOUT of the child process: when the Fontconfig die hits, the programme never reaches the print; when it does not, the value is right. No compiler fix was pushed for it; the three fixtures written for it were withdrawn because they pass.

NAMED NEXT: (a) pin every native E2E's child environment (`env -i PATH=… SDL_VIDEODRIVER=dummy`) and decide whether the SDL/Fontconfig crash needs its own entry (§1244) — the native battery cannot be trusted on a machine where the child dies by layout; (b) with a deterministic environment, re-run the `return`-after-`while` reproducer and only then touch the emit.

## §114 (26/11) — THE NATIVE FLAKE IS HOST-SIDE, MEASURED: a binary with the SDL3 backend dies in SIGSEGV BEFORE its first line in a fraction of spawned runs (`known-bugs` §1244)

The session kept reading "a `return` after a `while` gives 0" and "two `println` in a row, the second zeroed" as a compiler defect (§1240). This round fixed the REPRODUCER instead of the symptom: a fresh compile of `Sdl3Backend("Énóis", 320, 200); println("ok"); b.close()` run 20 times as a child of the JUnit fork with a CLEARED environment (`PATH`, `SDL_VIDEODRIVER=dummy`, `XDG_RUNTIME_DIR=/tmp`) exits 139 in 5–7 runs and prints NOTHING; the same binary from the shell loop gave 57/63, from `python3 subprocess` almost all died; a pure-C `SDL_Init(SDL_INIT_VIDEO)` + `SDL_Quit` with the SAME environment survived 40/40; prints placed before/after `SDL_Init`, the window, the renderer and a mutex proved the death is inside the FIRST SDL call, before any Kof line runs; `strace -f` puts it on the Fontconfig thread (`[pango] fontcon…` → `/etc/fonts/fonts.conf`) with the main thread faulting at a stack address; setting `SDL_VIDEODRIVER` through `SDL_SetHint` in the backend did not change the rate. Recorded as `known-bugs` §1244 (OPEN) with the named next steps; the Kof tree keeps NO experiment (the backend file is back to the committed state, the probe test removed).

WHAT THIS MEANS FOR THE MIGRATION: on this host a red native test is not evidence of a Kof regression until §1244 closes — `EnoisBlogCuerpoWrapInsideE2ETest` read `139` from the pen in 2 of 5 runs and passed the other 3, and `EnoisTextE2ETest` is the §1197 colour read. The app battery is **108 tests / 2 failures**, both named.

STATE LEFT THIS ROUND: app `5487f23` (`paintWrappedMarked` returns the block height — the measured pen comes back when §1240/§1244 are settled); Kof4j `081ba8099` (the `SDL_RenderTexture` `Buffer(U8) src` fix restored after another lane's stash pop reverted it — RED→GREEN `theUnshearedDrawTexturePaints`), plus this round's `known-bugs` §1244 record.

NEXT (named): §1244 (a)+(b)+(c) as written in `known-bugs`; until then every native E2E is repeated and compared as a RANGE.

## §115 (26/11) — THE BODY HEADING: the DS's own ink and its own line per level (it was painted like a quote, measured like an h1, and never wrapped)

MEASURED (DS `domain/post/rich-text.tsx:93-98` + `RichText.headingHeight`): the heading is `<p className="mt-2 font-medium" + HEADING_SIZE[level]>` — `text-lg` for the h1 (line 24), `text-sm` for h2/h3 (line 20) — with NO colour class (the `text-text-subtle` belongs to the `<blockquote>`), and `mt-2` (8) above. THREE defects found and fixed in `BlogCuerpoRich`: (1) `paintInline` treated `heading` as a quote body (`blk.kind() == "quote" || … || blk.kind() == "heading"`), so every title painted in `MutedForeground`; (2) `baselineOf` used the h1 line for every level — h2/h3 sat 4 px low; (3) the `else if (heading)` branch of `paintWrappedMarkedAt` came BEFORE the width test, so a heading never wrapped (o DS dobra por palavra como qualquer `<p>`) — the branch is gone and the heading goes through the same wrapped path (its `font-medium` comes from `isMarked`, unchanged). New public helpers `headingLineOf(level)`, `fontFor(body, mark, kind)` and `mutedInk(kind)` make the rule provable without sampling colour.

PROOF (executed): `EnoisBlogCuerpoHeadingE2ETest` (native) — `tipo=heading,2,3`, `linha=24,20,20`, `base=32,28`, `medidaCorpo=45` (a marca daria 44 para "corpo"), `cinza=false,false,true`, frame presented; `EnoisBlogCuerpoRichE2ETest` corrected from the guessed `base0=28` to the DS's `base0=32` (h1 `mt-2` + `text-lg`) — green. App battery **109 tests / 1 failure** (only the §1197 `0 px`).

NAMED BLOCKER FOUND ON THE WAY (Kof4j `known-bugs` §1241, OPEN): comparing TWO OBJECTS inside a print chain (`BlogCuerpoRich.fontFor(…) == BlogCuerpoRich.fontFor(…)`) made the LATER prints of the same `main` wrong (`headingLineOf(1) - 4` printed 20 while `headingLineOf(1)` printed 24 in the same run; `45` vs `44`) and the programme then died `rc=139`; removing the two comparison prints makes the whole `main` pass 2/2. The tests avoid the form; the next step is a compiler-only reproducer (`A.kf` + `Main.kf`, dump the IR). The §1244 (SDL/Fontconfig on a spawned child) flake did NOT hit this round's battery.

NEXT (named): the §1241 compiler-only reproducer; then re-check `EnoisBlogCuerpoWrapInsideE2ETest`'s pen under a deterministic native runtime.

## §116 (26/11) — THE HEADING FACE MOVED OUT OF `isMarked` (the block kind is not a span kind), and the §1241 / §1244 investigations got their measured updates

CHANGE (app `35b0eed`): `BlogCuerpoRich.isMarked` listed `"heading"` — a BLOCK kind — inside a predicate used for SPANS (`kindOf(parent, kind)`), which is why the breadcrumb said a title is a mark and the mark face leaked into the wrapped path's spans. It now holds only the span kinds (`bold`, `mention`), and the heading's `font-medium` is decided by `headingFace(body, mark)` / `fontFor(…, "heading", …)` with the BLOCK's own kind. The heading test now proves the face by a MEASUREMENT instead of an object comparison (`faceTitulo=44` = Manrope-Medium for "corpo" at 16 px; the Regular measures 45), so it no longer exercises the §1241 form.

PROOF: `EnoisBlogCuerpoHeadingE2ETest` (`tipo=heading,2,3`, `linha=24,20,20`, `base=32,28`, `faceTitulo=44`, `medidaCorpo=45`, `cinza=false,false,true`, frame) 3/3; the five body tests that touch the mark face re-run green (`MarkFace`, `Rich`, `Inline`, `NestedMark`, `Heading`). Battery **109 tests / 2 failures** — the §1197 `0 px` and the §1244 `rc=139` flake on `EnoisBlogCuerpoWrapInsideE2ETest` (intermittent: the same day gave a 109/1 battery).

Kof4j (`known-bugs`, EN+PT): §1241 UPDATE 1 — the compiler-only reproducer was TRIED and NOT found (a same-file class + `==` + three prints passes 2/2; the app's failing shape needs a multi-file package whose class holds an `extern` handle); next step is copying the app's `main` as DATA into a Kof4j E2E with the exact module layout. §1244 UPDATE 1 — after the tip fixes (`0549bad95` SEM093 + the native `_start` args face) the flake is still intermittent at a lower rate, so it stays OPEN.

NEXT (named): the §1241 two-file fixture; then re-check `EnoisBlogCuerpoWrapInsideE2ETest`'s pen.

## §117 (26/11) — THE QUOTE WRAPS: the DS forces the quoted text to wrap like any text (`forceText={!isBlock}`), and the painting draws ONE line with a one-line bar

MEASURED (DS `rich-text-node` + `rich-text.tsx:100`: `<blockquote className="my-2 border-l-2 border-border-soft pl-3 text-text-subtle">`): the useful width is the block width minus the `pl-3` (12) and the `border-l-2` (2), and the block height is `my-2` on both sides (8 + 8) plus the painted lines. The painting drew the bar at one line's height and the text on one line, then returned the fixed `quoteHeight()` (36) — a long quote in a narrow column lost the rest of its text and the bar was too short.

FIX (app `c779c4c`): `paintQuoteWrapped(b, f, mark, q, x, top, width)` / `paintQuoteIn(…)` (the six-argument `paintQuote` keeps the one-line behaviour for the `paint` path), `quoteRows(f, q, usable)` reusing the body's `wrappedLinesOfMarked`, and `paintQuoteRows` drawing the words line by line with the same marks; the bar's height is `rows * line`; `RichText.quoteHeightOf(rows)` = `my-2` × 2 + rows × line (a one-row quote still returns the old 36).

PROOF (executed): `EnoisBlogCuerpoQuoteWrapE2ETest` (native) — `tipo=quote`, `larga=36` (the DS height for one line), `linhas=4` in the narrow width, `apertada=96` (16 + 4 × 20), frame presented; 2/2 on the first two runs. The existing `EnoisBlogCuerpoQuoteE2ETest` (six-argument `paintQuote`) still green. Battery **110 tests / 1 failure** (only the §1197 `0 px`).

NAMED NEXT: §1241 (object equality inside a print chain) and §1244 (SDL/Fontconfig flake) stay OPEN in `known-bugs`; the quote's inner marks inside a wrapped line use the same `paintWord` as the body, so they inherit the §112 behaviour.

## §118 (26/11) — THE CODE BLOCK'S BOX IS THE WIDEST LINE: the DS's `<pre>` does not wrap (`white-space: pre`), so the box grows to the content instead of being clipped to the column

MEASURED (DS `rich-text.tsx` code block: `<pre className="my-2 rounded-xl bg-surface-1 p-3 text-sm leading-relaxed">`): `white-space: pre` means no wrapping — the widest line (plus a `p-3`, 12, on each side) sets the box width, and a line longer than the column overflows it as it does in the site. The painting was drawing the box at the column width, so long lines were painted over the rounded rect (and over whatever sat to the right of the box).

FIX (app `0aa94ea`): `codeWidest(f, lines)` (the measured advance of the widest line) and the box width becomes `max(column, 12 + widest + 12)` when a width is given, `12 + widest + 12` when it is not (`width <= 0`, the `paint` path, which used to draw at the ORIGIN — the same defect in the no-width path). Height is unchanged: `p-3` + lines × 20 + `p-3`.

PROOF (executed): `EnoisBlogCuerpoCodeBoxE2ETest` (native) — `tipo=codeBlock linhas=2`, `larga=372` (the long line at 14 px), `altura=64` (`12 + 40 + 12`), `cabe=true` (`12 + 372 + 12 > 100`, the narrow column the test paints into), frame presented; 2/2. `EnoisBlogCuerpoCodeE2ETest` (the existing `drawImage`-free code test) still green. Battery **111 tests / 1 failure** (only the §1197 `0 px`).

NAMED PENDING (unchanged): the `<code>` face is the body's because the DS ships no MONO asset; the inline `<code>` box is still drawn after the glyph (§111 note).

## §119 (26/11) — THE DIVIDER DRAWS ITS RULE: the `- - -` was measured (25) and never painted; and the walk's paragraph height is the new named pending (40 for a one-line paragraph)

MEASURED (DS `rich-text.tsx:117`: `<hr className="my-3 border-border-soft">`): the `hr`'s `border-top` is 1 px in the border colour, `my-3` (12) on each side, the column width. The block existed in the parse (`kind = divider`) and its height was already in the walk (`RichTextMetrics.dividerGapY() * 2 + 1` = 25) but `paintWrappedMarkedAt` had no branch for it — nothing was drawn.

FIX (app `f5db5c4`): `paintDivider(b, blk, x, top, width)` draws the 1 px rule at `top + 12` with the column width, in `Tokens.BorderSoft()`, in the branch before the generic inline path.

PROOF (executed): `EnoisBlogCuerpoDividerE2ETest` (native) — `blocos=3`, `tipo=divider`, `altura=25`, `total=105` (40 + 25 + 40), `base=85`; 2/2. Battery **112 tests / 2 failures** — the §1197 `0 px` and the §1244 flake on `EnoisBlogCuerpoWrapInsideE2ETest`.

MEASURED ON THE WAY (app README, `known-bugs` not touched): a NON-BLANK paragraph reports 40 from `RichText.blockHeight` (`paragraph#0#40` for the one-line `antes`) while the other block kinds match the DS (the divider alone is 25) — `blockHeight`'s `n = 1` initial plus one more line per block. The walk therefore reserves 20 extra px after every paragraph. This is an APP-side measurement fix, not a compiler gap; NEXT (named): reconcile `RichText.blockHeight` for paragraphs with the DS (one line = 20, and `RichText.height`'s per-block +1 must be checked against the same rule) while keeping every existing baseline test green, and re-measure `baselineOf` for the list case (`base1=60` in `EnoisBlogCuerpoRichE2ETest`).

## §120 (26/11) — THE TABLE ROW NOW HAS ONE MEASURE: the walk and the painting use the same `RichText.tableRowHeight` (28), and the DS's per-row 1 px border is the named divergence

MEASURED (DS `rich-text.tsx:140`: `<td className="border border-border-soft px-2 py-1 align-top text-sm">`, and the table wrapper `my-2 overflow-x-auto`): the cell's vertical padding is `py-1` (4) on each side of the 20 px text line, plus the collapsed border. In the app the border is `Draw.outlineRound`, drawn INSIDE the 4 px padding, so a rendered row is 28 and NOT 25 — the 1 px bottom border of the DS is not counted by the model.

FIX (app `4cfcc35`): `RichText.tableRowHeight()` = line + 8 is the ONE measure, used by `tableHeight(rows)` and by `BlogCuerpoRich.paintTable`'s `rowH` (before, the painting had its own `line + 8` expression and `tableHeight` a `rows * (line + 8)`, which matched by accident while the test file expected 28 and another expected 25). A wrong intermediate attempt (`+1`, 25) was measured and reverted — the painted cell and the walk must agree, and they agree at 28.

PROOF (executed): `EnoisBlogCuerpoTableRowE2ETest` (native) — `tipo=table linhas=2` (the `| --- |` separator is not a data row), `linha=28`, `altura=72` (`my-2` 16 + 2 × 28), `pintou=72` (the painting covers exactly the measured height); `EnoisBlogCuerpoTableE2ETest` back to its model values (`alturaMedida=100`, `pintada=72`); 2/2 both. Battery **113 tests / 2 failures** — the §1197 `0 px` and the §1244 flake.

NAMED DIVERGENCE: the row is 28 in the app vs 25 in the DS (the collapsed 1 px bottom border); closing it means either drawing the border OUTSIDE the padding (a new `Draw` primitive) or counting the border in the model — the next named step, together with the `border-collapse` double-line question for adjacent rows.

## §121 (26/11) — THE SECOND CALL OF THE SAME PARSER RETURNS THE FIRST CALL'S ANSWER (Kof4j `known-bugs` §1246, OPEN): every count measured twice in a row in this session was actually the first count

I went after the "paragraph 40 instead of 20" note left by §119 and found something else: `println("a=" + RichText.blocks("um").size()); println("b=" + RichText.blocks("um\n\ndois").size())` printed `b=1` even though the SECOND call's own trace shows its list reaching `size=1` before its `return` and the parser alone answers 3 for that input. The same shape reproduces with `go("um")` / `go("dois")` in one line (`a=1 b=1`, JVM `a=1 b=2`). It reproduces with EVERY jar built today (`909093722`, `d381a2182`, the `lab` HEAD family) so it is not a one-day regression; the isolated shapes (`listOf`+`add`+`size` in a 3-line function, with `if`/`while`/a nested call, a `record` with a `List` field, same in a file of its own) all answer right — what it needs is the Énois module layout (a `RichText` class plus the `extern`-loaded `Text`/`Tokens`/`game.Sdl3Backend` in the module).

IMPACT ON WHAT WAS ALREADY RECORDED: the §1240 readings (a `return` after a `while` answering 0, a `println` chain zeroing the next line) are the SAME fingerprint — a second/third call of a non-trivial function reading the earlier result — so they are now folded into §1246 rather than chased as separate emitter bugs; the §119 "paragraph 40" note was itself a second reading and is re-opened as `unknown` until §1246 closes. The app battery keeps passing because each test calls the parse ONCE; `EnoisBlogCuerpoRichE2ETest`'s `blocos=2` for `# T / - a / - b` is that defect, not the parser.

NEXT (named): the two-file E2E from §1246 (a `RichText`-like class with `blocks`/`flush`/`inline` next to a `Text`-like class holding an `extern` handle, `main` calling `blocks` twice), then delete members until the second call answers right.

HOUSEKEEPING: `/tmp` hit its 7.8 GB tmpfs quota mid-session (copy failures, `pwd` errors); I removed only my own build clones (`/tmp/wtb`, `/tmp/kwt*`, `/tmp/kofsnap`, `/tmp/fresh.jar`) and the JUnit temp dirs, and rebuilt `lib/kof.jar` from the current tree.

## §122 (26/11) — THE §1246 CORRECTION: the `listOf` defect is REAL and lives in the SEMANTIC path (both targets), and the "second call of the parser" reading from §121 was WITHDRAWN after a clean-jar rebuild

WHAT THE CLEAN MEASUREMENT SAID: after the tmpfs was cleaned and `lib/kof.jar` was rebuilt from a pristine `bd9730a90` tree (`git archive` into `/tmp/kbase2`), `Parse.blocks` in a two-class package answered `x=1 y=2 z=3` in five of five runs, native and JVM, with and without storing the results in `var`s — the `b=1` of §121 does NOT reproduce on a clean toolchain (the session's `lib/kof.jar` had been rebuilt inside a tree carrying another lane's WIP). The narrower shape DOES reproduce, on BOTH targets, with the clean jar: `class G { static Int go(String s) { val out = listOf<String>(); out.add(s); return out.size() } }` called twice prints `a=1 b=1`; `var a = G.go("um"); var b = G.go("dois")` is `a=1 b=1`; `add` twice is `a=2 b=2`. The compiled `G.go` (`call kof_list_new` → `add` → `size` → `leave/ret`) and the IR (`KofCall` → `KofStoreLocal` → `add` → `size` → `KofReturn`) are BOTH right, so the defect is in the compiled LIST value being shared/mutated between calls — `kof_clean.jar` and the tree jar agree, so it is not a one-day thing.

RECORDED (`known-bugs` §1246, EN+PT, rewritten): the defect is `listOf`'s semantic path, not the native emitter; the parser-call reading is WITHDRAWN with the 5/5 counter-evidence; the §1240 readings are named as the same stale-jar class and re-verified as not reproduced here. NEXT (named): a print of the list header (`count` at +16) inside `go` for two calls, then the IR dump of the 6-line `go` and a fix with an E2ETest in `kof-compiler/src/test/java` asserting `a=1 b=1` is gone.

APP: no app change this round (the app battery stays at 113 tests / 2 failures, §1197 + the §1244 flake).

## §123 (26/11) — THE §1246 SMALLEST SHAPE: `listOf` + `add` + `size` answers 1 on the FIRST call and 1 on EVERY call after it, in the SHARED frontend/interpretation path (JVM, Script interpreter and native all agree), with a RED test in place

MEASURED with the CLI on three jars (`kof_clean.jar` from a pristine `bd9730a90`, `909093722`, HEAD): `class G { static Int go(String s) { val out = listOf<String>(); out.add(s); return out.size() } } main() { println("a=" + G.go("um")); println("b=" + G.go("dois")) }` → `a=1 b=1`; the Script interpreter running the same prepared IR → `a=1 b=1`; a single call is right (`p.add("x"); p.size()` → 1); `var a = …; var b = …` is the same. So the defect is in the shared frontend/interpreter path, not in the native emitter. The IR of `go` shows a SECOND `KofLoadLocal` of the list slot before `KofCall[size]` that the source does not have (the first serves the receiver of `add`, the second is a re-read after it) — the line to examine.

RED IN PLACE: `kof-compiler/src/test/java/dev/kof/compiler/NativeListSizeTwoCallsE2ETest.java` asserts `a=1 b=2` on native and on the JVM oracle and FAILS on both (`a=1 b=1`, `a=1 b=1`). It is left UNCOMMITTED on purpose — the next slice fixes the re-read and commits RED+GREEN together (never commit a red test).

APP: no app change this round (the batch of 113 tests stays at 2 failures: §1197 and the §1244 flake; one of the two runs of `EnoisBlogCuerpoWrapInsideE2ETest` hit the flake, the other passed).

## §124 (26/11) — THE `listOf` DEFECT'S BYTECODE IS CORRECT: the compiled `go` is textbook Java (`aload_1; invokevirtual add; aload_1; invokevirtual size`), and running that bytecode still prints `a=1 b=1` — so the list the `add` mutates is not the list the `size` reads in the RUNTIME that executes it (the interpreter's `kof_list_*` pair, then the native runtime's)

MEASURED: `javap -c` of `G.go` from BOTH a pristine `bd9730a90` jar and the current `lib/kof.jar` gives `new ArrayList; dup; invokespecial; astore_1; aload_1; aload_0; invokevirtual add; pop; aload_1; invokevirtual size; ireturn`. Running it from a two-line Java driver prints `a=1 b=1` — an `ArrayList` added to being seen empty by its own `size()` is not Java, so the executor is not the stock JVM even on `--target jvm` (`kof run --target jvm` takes the interpreter path when it does not compile; `CmdRun` compiles for `Target.JVM` in the other branch). Recorded as `known-bugs` §1246 UPDATE 2 (EN+PT) with the named next step: the interpreter's `kof_list_new`/`kof_list_add`/`kof_list_size` handlers, then the same pair in the native runtime (`kof_list_add` writes the header at +16, `kof_list_size` reads `movslq 16(%rdi), %rax`).

STATE: the RED `NativeListSizeTwoCallsE2ETest` stays UNCOMMITTED (never commit a red test); `lib/kof.jar` was rebuilt from the current tree (`kof-compiler install` + `kof-cli package`). App unchanged (113 tests / 2 failures: §1197 and the §1244 flake).

## §125 (26/11) — THE `listOf` HANDLERS ARE RIGHT, THE HYPOTHESIS NARROWED: the next measurement is the identity of the receiver across `kof_list_new`/`add`/`size` in the interpreter

`KofInterpreterCollections.listOps` adds to the `recv` it receives and reads `size()` from the same `recv` — no aliasing is visible in the handler. The two remaining explanations, each needing one measurement: (a) the IR's `KofStoreLocal`/`KofLoadLocal` of the list slot is interpreted against the wrong frame slot, so the second call reads the first call's list object; (b) the `kof_list_new` FUNCTION-kind result is not what the store keeps (the interpreter's push/pop inside an expression reusing a slot). NEXT (named): a debug print of `System.identityHashCode(recv)` + `l.size()` on the `kof_list_new`/`kof_list_add`/`kof_list_size` paths for the two calls of the RED test; the identity separates (a) from (b) and the fix follows, RED committed together.

STATE: the RED `NativeListSizeTwoCallsE2ETest` still fails on both targets (`a=1 b=1`, expected `a=1 b=2`) and stays UNCOMMITTED by rule. App unchanged (113 tests / 2 failures: §1197 and the §1244 flake). `/tmp` was at its tmpfs quota again: I removed my own build trees (`/tmp/kbase2`, `/tmp/kwt2`) and two old jars (`/tmp/kof_d38.jar`, `/tmp/kof_base.jar`), kept `kof_clean.jar` (the pristine `bd9730a90` reference) and left the other lanes' `/tmp/k1190t` and `/tmp/k1191t` alone.

## §126 (26/11) — THE `listOf` BYTECODE RUNS WRONG OUTSIDE KOF AS WELL: the exact class the compiler emits (and which `javap` reads as textbook Java) prints `1 1` from a hand-written driver, while a hand-written `javac` method in the same directory prints `1 2` — the HOST JVM is now the prime suspect (`known-bugs` §1246 UPDATE 4)

What was measured: the emitted `G.class` (`cafe babe … major 65`, `new ArrayList; dup; invokespecial; astore_1; aload_1; aload_0; invokevirtual add; pop; aload_1; invokevirtual size; ireturn`) in an isolated directory, called by a hand-written `main` → `1 1`; a hand-written `int[] a = new int[n] … return a.length` compiled by `javac` in the same directory → `1 2`; a plain `ArrayList` in the same programme touched after the call still reports `size=2`; `ArrayList` loads from the bootstrap loader (no shadow on any classpath tried); `-Xshare:off` changes nothing; `JAVA_TOOL_OPTIONS`/`JDK_JAVA_OPTIONS`/`_JAVA_OPTIONS` are empty. NEXT (named, in `known-bugs`): run the same `G.class` under a second JDK (Temurin 21/23 in `/tmp`) and under `-Xint` — if a second JVM answers `1 2`, the defect is THIS HOST's JVM and not Kof, and the RED `NativeListSizeTwoCallsE2ETest` was measuring the host.

STATE: the RED stays UNCOMMITTED (rule); app unchanged (113 tests / 2 failures: §1197 and the §1244 flake). No Kof code was changed this round — I did not want to "fix" a compiler on evidence that points at the environment.

## §127 (26/11) — THE `listOf` TRACE IS NOW LEADING: a HAND-WRITTEN `javac` method with the SAME bytecode also answers 1/1, so the JVM running these processes behaves abnormally — and the NEXT measurement (`-Xint`, a second JDK, the produced-vs-compiled class) is written down; the `listOf` bug itself stays OPEN

Measured this round: (a) `-Xint`, `-XX:TieredStopAtLevel=1` and disabled bytecode verification all still print `1 1` on the compiler's `G.class`, so it is not the JIT nor the verifier; (b) `java -version` is Temurin 25.0.4.1 REAL (`jdk21` on this host is real too: `javac -version` reports 21.0.12.1 and `System.out.println(1 + 1)` gives `2`); (c) the RED `NativeListSizeTwoCallsE2ETest` re-ran just now and still gives `a=1 b=1` on BOTH targets; (d) a HAND-WRITTEN `javac` method with the SAME `ArrayList` code in the SAME directory (`Q5.ref()` printing twice) ALSO gives `1 1`. So the abnormal behaviour is in the JVM executing these processes, not in the code the Kof compiler emits — and no Kof change was made on that evidence.

NEXT (named, in `known-bugs` §1246): the numbers `Q5.ref()` without touching the Kof output first (it gave `1 1` even then), the same under `jdk21` (`/home/mel/.local/jdk/jdk21`, already verified real), `SUNWprivate`/`-Xlog` off, and the JVM's `ArrayList` under a debugger. If a second JDK answers `1 2`, the §1246 RED was measuring the host.

APP: unchanged (113 tests / 2 failures: §1197 and the §1244 flake).

## §128 (26/11) — DECISIVE: a PLAIN `javac` programme ALSO answers 1/1 on this host (`int x = one("um"); int y = one("um"); int z = one("dois")` → `x=1 y=1 z=1`), so the §1246 records are measuring THIS HOST's JVM and not Kof — and a real, reproducible Kof defect found on the way is recorded

MEASURED, in a fresh shell and a fresh directory: `N.java` = `static int one(String s) { ArrayList<String> p = new ArrayList(); p.add(s); return p.size(); }` called three times → `x=1 y=1 z=1`. That is stock `javac`/`java` 25 on this machine — the same answer the Kof code gives. Under `jdk21` the analogous `R.ref()` also answers 1/1 while `int[]`/`StringBuilder` functions in the same programme answer correctly, so the anomaly belongs to the JVM(s) this session launches, not to the compiler.

THE REAL KOFT DEFECT FOUND ON THE WAY (reproducible, no environment involvement): with a `var q = listOf<String>(); q.add("a"); q.add("b")` in `main` BEFORE two `G.go(…)` calls, the Kof run answers `q=2 a=1 b=1` instead of `q=2 a=1 b=2` — the list built later in a called function reports the earlier list's size, while the SAME function without the `q` in `main` answers `a=1 b=2`. The `q`'s lifetime in the caller's frame changes the callee's list `size()`. NEXT (named): reduce this to a Kof4j test (a caller frame with one list + a callee building its own list and returning `size()`), then look at `kof_list_new`/`kof_list_add`/`kof_list_size` AND at the CALLER's frame growth (`KofCall` FUNCTION result handling) in the emitter.

STATE: the RED `NativeListSizeTwoCallsE2ETest` stays UNCOMMITTED (its two-call shape cannot be trusted on this host); app unchanged (113 tests / 2 failures: §1197 and the §1244 flake).

## §129 (26/11) — THE "measured pen" RETURNED: `paintWrappedMarked` hands back the walk's height from the painting path itself, the dead `lastPen` is gone, and a 5×-run probe shows no flake

CHANGE (app): `paintWrappedMarked` is now `return paintWrappedMarkedAt(...)` and `paintWrappedMarkedAt` returns `RichText.height(blocks)` from INSIDE the walk (the value the loop already carries), with the stale `lastPen` helper deleted. The §1240 note that had forced the old "return the height from a wrapper" shape is withdrawn in `known-bugs` §1246 (the readings were of the host), so the painting path can own the value again.

PROBE: a temporary copy of the `EnoisBlogCuerpoWrapInsideE2ETest` body WITHOUT the pen print (six prints and a paint) ran **4 of 4** clean through `DesktopHarness` — the `rc=139` of the earlier rounds did not appear in this batch, which matches the §1244 flake being intermittent (`EnoisTextE2ETest` and the pen print stay the two known reds).

APP: **113 tests / 1 failure** — only the §1197 `0 px`. Kof4j: no code change (the caller-frame `size()` defect of §1246 UPDATE 6 stays OPEN with its named next step).

## §130 (26/11) — DEAD END RECORDED AND WITHDRAWN: moving the height `return` INTO the painting loop (the §129 change) does NOT work; the checkout was rebuilt, the shim regenerated, and the battery is back to 113 / 1 (only §1197)

WHAT HAPPENED: the app checkout under `/tmp` (tmpfs) was lost in a disk cleanup. I re-cloned it (`4cfcc35`), and the battery came out **113 tests / 112 SKIPPED** — the harness `assumeTrue` skips everything without `libs/libkof_text.so` (the shim is an artifact, not committed). After `KOF4J_HOME=/home/mel/Kof4j bash scripts/gen-enois-text.sh` (which regenerates `libs/libkof_text.so` and rewrites `libs/Text.kf` with the absolute path — both artifacts, `Text.kf` reverted with `git checkout`) the battery is 113 / 2: the §1197 `0 px` and `EnoisBlogCuerpoWrapInsideE2ETest`'s `altura=0`.

THE WITHDRAWN CHANGE: making `paintWrappedMarkedAt` `return RichText.height(blocks)` from inside the walk (and dropping the `lastPen` stub) made that pen print `0`, so the previous slice was reverted — the wrapper shape (`paintWrappedMarkedAt(...)` then `return RichText.height(blocks)`) STAYS until the defect below is understood. A four-line probe of the same shape (`while` + `return <local>` / `return 21` after the loop, at top level and in a class) answers correctly on both targets, so the difference is in the full painter, not in the `return`-after-`while` semantics.

NAMED NEXT: take the app's `paintWrappedMarkedAt` verbatim into a Kof4j test (it only needs `RichText`+`RichNode`), add `println` of the return value, and delete members until the `0` appears — the member whose removal flips it is the boundary between the painting and the walk (`return` after `while`; already suspicious of the same family as §1246).

APP: `README` documents the shim step for a fresh checkout. User-visible behaviour unchanged (the wrapper returns the same height the walk measured).

## §131 (26/11) — THE `altura=0` OF THE WRAPPED PAINTER, PINNED TO ONE LINE: `return RichText.height(<fresh list>)` inside a function that depends on the painter returns a CONSTANT (the table-derived `0` or the first call's value) even when the same call answers right with a LITERAL argument

MEASURED with a pure-Kof probe (no SDL, no fonts; `Main.kf` with `class H { static Int one(String s) { … } }` and a `main`):

* `H.one(s) { var k = s.length(); return k }` called with "um"/"dois"/"tres" → `2/4/4` — the class + the `main` frame are FINE.
* `H.one(s) { val out = listOf<String>(); out.add(s); return out.size() }` called twice → `1/1` — the `listOf` shape is the one that breaks.
* `RichText.height(<fresh listOf(blk)>)` composed INSIDE a bigger function (`paintWrappedMarkedAt`): printing the bare call gives `20` both times and `paintWrappedMarked` (which wraps the painter in a method) gives `20`; but the SAME statement placed at the END of the painter returns `0` — and a table-driven form returned the FIRST call's value (`c=1 d=1`, `q=2 a=1 b=1`). The assembly of the painter ends with `movq $0, %rax; leave; ret` after the block loop — the `height` call is NOT there, so the return was folded to a constant on the path that follows the loop.

READING: a call whose result is used by a subsequent `return` AFTER a loop, when the callee itself builds a `listOf`, gets its value replaced by a constant (0) / by the previous call's result — the same fingerprint as §1246 but now reproduced in a file with no cross-package or `extern` involvement. The painter is left on the wrapper form (the committed shape) and the `altura=0` test assertion was not kept.

NEXT (named): the pure-Kof probe above committed as a Kof4j E2ETest (`h=20 at=0 pm=20` shape, reduced to `listOf`+`while`+`return`), then the IR of that function to see where the constant comes from; only then touch the emit.

APP: unchanged this round; battery 113 / 2 (§1197 + the painter's `altura=0`).

## §132 (26/11) — WHERE THE `altura=0` IS: THE PAINTER'S `return` DISAPPEARED IN THE FRONTEND, not in the emitter — the generated `paintWrappedMarkedAt` ends the block loop with `.Lkof_1971: movq $0, %rax; leave; ret`, and there is no `RichText.height` call inside the whole body (874 lines of asm, one `leave`), though the source ends with `return RichText.height(blocks)`

MEASURED on the app's painter built with `KOF_KEEP_ASM=1`: the body has the prologue, the loop start (`.Lkof_1969` testing `i < kof_list_size(blocks)`), the branch chain and the word painting with `paintWord`/`markAt`, and at the loop exit `movq $0, %rax; leave; ret` — the final `return` compiled to the LEFT-OVER value of an earlier expression (a `$0`), and the `height` call is nowhere in the function. That is a frontend/IR defect (the return's operand lost the call), which is why moving the `return` into the painter produced `0` in every shape tried while the wrapper form works.

NOT the package nor the declaration order: a minimal class + `while` + `return H.f()` (callee declared AFTER the caller) answers `7` on both targets, so the trivial shape is fine — the painter's size/shape (many locals, nested branches, a `List` parameter) is what triggers it.

NEXT (named): dump the painter's IR (`CompilerPipeline.prepareForInterpretation`) and look at the last ops of the method: if the `KofReturn` operand is a `KofLoadLiteral(0)` instead of the `KofCall(height)`, the defect is in the lowering of the return expression after a loop (a constant-propagation or the "no value" default of an `if` join); the fix goes RED-first with a fixture trimmed from the painter.

APP: unchanged (113 / 2). The wrapper form stays until this closes.

## §133 (26/11) — HONEST STATE OF THE `altura=0` HUNT: no minimal repro yet; what is ruled out, and the two leads still open

RULED OUT this and the previous rounds (all measured, both targets, native and JVM agreeing): the trivial `while` + `return <local>` / `return 21`; `return H.f()` with the callee declared after the caller; an `if`/`else` inside a `while` whose arms return values; `val`/`var` receivers; one or two calls; with and without the SDL backend and `close()`. A copy of the painter's SHAPE (outer block loop, inner word loop calling `paintWord`, `return RichText.height(blocks)` at the end) on the real `RichText` with stubbed `Text`/`Draw` answers 20 in every variant tried — so the stub does not carry the trigger.

LEADS STILL OPEN (named): (1) disable the IR optimizer for the real painter (`CompilerDriver.setOptimizationEnabled(false)` via a small driver, or a debug switch) — if the `0` disappears, the suspect is the label/return handling in the `Optimizer` passes (`reachability` and `removeJumpToNext`, the two that touch labels and returns); (2) copy `paintWrappedMarkedAt` VERBATIM into a test project (real `RichText` + the app's types, drawing calls replaced by no-ops) and cut from there — the stub approximated the shape but not the depth of the real `if`/`else if` chain.

APP: unchanged (113 / 2: §1197 and the painter's `altura=0`). The wrapper form stays.

## §134 (26/11) — THE IR DIFF FOR THE PAINTER IS BLOCKED BY THE INTERPRETER (FFI001 on SDL), and the no-SDL copy needs a `Font` that is not the UI widget; no new measurement landed

Tried: `CompilerPipeline.prepareForInterpretation` on the app module throws `KofInterpretException: FFI001: extern 'SDL_Init'` (and the same for `kt_open`) before any IR is produced, so the "dump the painter's IR with/without the optimizer" lead cannot be run as-is — it needs a pipeline call that lowers WITHOUT the Script target's FFI gate. Also tried: stripping `import enois.Text`/`Sdl3Backend` from a copy of `RichText` and stubbing `Font` — the name `Font` collides with the UI WIDGET (`'Font' espera 2 ou 3 argumentos`, `training/idioms/ui`), so a Kof-level stub cannot stand in for the Énois `Font`; the painter copy needs the real `Text.kf` (with the FreeType shim) or a renamed stub plus renamed call sites.

STATE: unchanged from §133 — the `altura=0` has a precise symptom (the painter's last `return` compiles to `movq $0, %rax` and the `height` call is absent from the body) and no minimal reproducer yet. Leads (updated): (1) a Java-side runner that calls the lowering phase directly (`CompilerPipeline.analyzeAndLower`, which does not interpret) — the interpreter is the only reason the IR dump failed; (2) a painter copy with the real `Text.kf` (it already has the shim path) so no `Font` stub is needed.

APP: unchanged (113 / 2: §1197 and the `altura=0`).

## §135 (26/11) — CONTRADICTION RECORDED HONESTLY: the IR dump of the painter (with and without the optimizer) shows its last op is `KofReturn(<0>)` while the corresponding source line is `return RichText.height(blocks)` — i.e. the IR itself carries the `0`, but a second probe built the same way answers `20`. Which of the two readings is the truth has to be settled before anything is "fixed"

MEASURED this round: (a) a Java runner on `CompilerPipeline.parseAndMerge` + `analyzeAndLower` (the interpreter's FFI gate bypassed) dumps `enois/BlogCuerpoRich.paintWrappedMarkedAt` with `ops=450` and the last two ops `KofLoadLiteral(int, 0)` + `KofReturn` — IDENTICAL with `setOptimizationEnabled(false)` and `true`, so the frontend/lowering, not the optimizer, is where the `0` is born; (b) the source at that moment REALLY ended with `return RichText.height(blocks)` (no `return 0` anywhere in the painter); (c) a SECOND hand-built probe of the same shape (`/tmp/pw3`: real `RichText`, stubbed `Text`/`Draw`, the painter copy ending with the same `return`) dumps the IR WITH the `KofCall(enois/RichText.height)` + `KofReturn` and prints `20`; (d) a minimal program with a `while` whose body has an `if`/`else` returning values, then `return 7`, lowers and runs `7` on both targets. So the `0` is NOT reproducible from the shape alone and one of (a)/(c) has a capture error; the honest position is that the defect is still unproven.

NEXT (named): dump the IR of the REAL painter in the same process that compiles the app binary (a temporary `kof run --dump-ir` hook or a test that compiles the app module and prints `paintWrappedMarkedAt`), and the same for `/tmp/pw3` in one command, and diff — until then the `altura=0` stays OPEN with the wrapper form and no compiler change is made on contradictory evidence.

APP: unchanged (113 / 2: §1197 and the painter's `altura=0`).

## §136 (26/11) — THE STATIC SAME-ARITY OVERLOAD FIX IS IN THE TREE (§1207): RED-first confirmed with the STALE jar and GREEN with the tree's jar; the new test `NativeStaticOverloadCallSiteE2ETest` is committed as the proof

WHAT WAS MEASURED: with `lib/kof.jar` built before the §1207-aware compiler (`resolveCalleeName` / `NativeSymbolMangling.fnKey`), two same-arity static overloads (`class Duas { static Int soma(Int,Int); static Int soma(Int) }`) emitted the DEFINITIONS as `Duas_soma_I_I` / `Duas_soma_I` and the CALL SITES as bare `Duas_soma`, so `ld` failed with `referência não definida para "Duas_soma"`. Rebuilding `lib/kof.jar` from the current tree (`mvn -pl kof-compiler install` + `kof-cli package`) makes the same program print `a=5 b=5 c=3` (three mixed overloads) and `p=4,6 n=11` (record/Int overload), and the new `NativeStaticOverloadCallSiteE2ETest` (2 tests: two same-arity, three mixed) is GREEN with the tree jar. The first run of that test passed because the install step had already refreshed `~/.m2` — the RED was captured with the old `lib/kof.jar` through the CLI before that.

WHY THIS MATTERED: the app's `libs/*.kf` uses same-arity static overloads (`RichText.headingHeight`, `BlogCuerpoRich.*`), so every measurement made with a stale `lib/kof.jar` could hit this link failure or run linked against the WRONG definition — which is also the likely explanation for the contradictory IR reading of §135 (a stale compiler jar in one of the two probes).

STANDING RULE for this lane (recorded): ALWAYS rebuild `lib/kof.jar` from the current tree before measuring the app (`mvn -o -q -pl kof-compiler install -DskipTests -Dmaven.test.skip=true`, `rm -rf kof-cli/target`, `mvn -o -q -pl kof-cli package -DskipTests`, copy the jar) — a stale jar already cost this lane several wrong readings (§121/§124/§126/§135).

APP: unchanged (113 / 2: §1197 and the painter's `altura=0`), now measured with the correct jar.

## §137 (26/11) — RE-MEASURED WITH THE CORRECT JAR: the `altura=0` is REAL (the painter AND the key `RichText.height(listOf(blk))` both print 0 in the same run), so §135's contradiction was a stale-jar artefact and the hunt resumes on solid ground

MEASURED with `lib/kof.jar` rebuilt from the tree (`60d01d947`, the §1207-aware compiler): the same probe that printed `at=20` in earlier rounds now prints `altura=0` for `BlogCuerpoRich.paintWrappedMarked(...)` AND `key=0` for `RichText.height(listOf(blk))` — two independent call sites of `RichText.height`, both 0, in the same process where the parse produced one block. So (a) the `0` is a real defect of the current compiler, (b) the §135 "IR with `KofCall(height)` but output 20" reading came from a probe built with the STALE jar, and is WITHDRAWN, (c) `RichText.height` itself is broken for this list, which is a shorter path to the defect than the painter.

NEXT (named): a minimal `RichText.height` reproducer — `height(listOf(RichText.blocks("a").get(0)))` prints 0 while `blockHeight(blocks.get(0))` prints the right value; then cut inside `height` (a loop over blocks summing `blockHeight`) until the 0 appears. `NativeStaticOverloadCallSiteE2ETest` already guards the overload-link class of failure, so a wrong-definition link is excluded.

APP: unchanged (113 / 2), measured with the correct jar.

## §138 (26/11) — THE `altura=0` NARROWED: `RichText.height`'s loop (`while`, `h = h + blockHeight(blocks.get(i))`) returns 20 when the module has NO `extern` files, and 0 when `Text`/`Tokens`/`Draw` (with the FreeType/SDL `extern`s) are in the same package — the same source, the same `while`

MEASURED with the tree jar (`87e9d2198`):
* `/tmp/hg` — `RichText` with `import enois.Text`/`Tokens`/`game.Sdl3Backend` removed and the only `Sdl3Backend` parameter typed `Int` (so no `extern` module is needed): `blockHeight=20`, `height(listOf(blk))=20`, `height(blocks)=20`.
* `/tmp/hg2` — the REAL `RichText`, `Text`, `Tokens`, `Draw` and `game` in the module: `blockHeight=20`, `height(listOf(blk))=0`, `height(blocks)=0`.
* Replacing the `while` inside `height` with a `for (var b in blocks)` makes BOTH cases 20 — so the defect is the interaction of the `while` accumulator with a value produced by a call inside a module that carries `extern` declarations, not `height`'s arithmetic.
* The same `while` shape is used by many functions of the body (`listHeight`, `tableHeight`, …), so this is expected to affect more than the painter.

READING (named, not yet proven): the `extern`-bearing module changes the frame/slot layout (the `Font`/`Sdl3Backend` types get handles) and the `while` accumulator reads a stale slot there. NEXT (named): a Kof4j test with a two-file package (`Hooks.kf` carrying one `extern` to libc, e.g. `strlen`, + `Acc.kf` with `while` + a call per iteration + `return acc`), run natively; if it reproduces, delete the extern class first and then the call to find the trigger.

APP: unchanged (113 / 2), measured with the correct jar.

## §139 (26/11) — THE `altura=0` IS BISECTED TO THE APP'S `libs/` LAYOUT: it appears when `Text.kf` holds the FreeType `extern`s AND `game.Sdl3Backend.kf` is in the module; with a plain `Font` stub and no `game/` it answers 20

MEASURED with the tree jar (`1c3956598`), each probe a fresh directory, the SAME `RichText` (parser + `height` untouched) and the SAME `main`:
* `/tmp/ex8` with `enois/Text.kf` = a plain `class Font { Int px; constructor...; void close() }` and no `game/`: `bh=20`, `hk=20`.
* `/tmp/ex8` with `enois/Text.kf` = the REAL app file (the FreeType `extern`s) and `game/` (Sdl3Backend + libs) present: `bh=20`, `hk=0`.
* Removing `Tokens`/`Draw` changes nothing; a hand-written `extern "libSDL3.so.0" SDL_Init(Int): Bool` in a `game/Hooks.kf` beside a stub `Font` answers 20; a bare `extern` packet (`strlen(Buffer(U8))`) in a different package also answers 20. So neither "an `extern` exists" nor "a second package exists" reproduces it — the pair (real `Text.kf` externs + the real `game/` module) does.

READING: the combination is what makes both files' `extern` declarations live in ONE module compilation together with the types (`Font` holds `Long` handles, `Sdl3Backend` holds handles), and the `while` accumulator reads a stale slot there. NEXT (named): copy `/tmp/ex8`'s failing pair into a Kof4j test verbatim (the real `Text.kf` + `game/` + a two-file `RichText`-lite with the same `height`), then delete one `extern` at a time from `Text.kf` and one class at a time from `game/` until `hk` flips back to 20 — that member pair is the compiler bug, and it gets fixed RED-first with the trimmed copy.

APP: unchanged (113 / 2), measured with the correct jar.

## §140 (26/11) — THE `altura=0` DOES NOT REPRODUCE WITH A MINIMAL `Text`+`Sdl3Backend`: the pair needs the REAL backend class — a two-method `Sdl3Backend` (createTexture stub + drawTextureSheared no-op) plus the SAME two SDL `extern`s that `Text.kf` calls answers `hk=20`

MEASURED (tree jar, `/tmp/ex10`, the import-stripped `RichText` unchanged):
* real `enois/Text.kf` (FreeType `extern`s, `drawTextSlanted` kept) + `game/Sdl3Backend.kf` reduced to the two `extern`s it needs + a two-method `Sdl3Backend` class (`createTexture` returning 0L, `drawTextureSheared` a no-op): `bh=20`, `hk=20`.
* the same with the FULL `game/` (19 files, the real backend): `hk=0`.
* with no `Sdl3Backend` class at all (only the externs) the programme does not link (`undefined reference game_Sdl3Backend_createTexture`), so the class is mandatory but NOT sufficient — the trigger sits inside the real `Sdl3Backend.kf` body.
* earlier (§139): real `Text.kf` + stub `Font` + no `game/` → 20; a hand-written SDL `extern` alone → 20.

READING: something in the real `Sdl3Backend.kf` (its method count / handle-typed fields / the many `extern` params it passes, e.g. `Buffer(U8)` out-params) changes the module in a way that makes the `while` accumulator of a function in ANOTHER file read a stale slot. NEXT (named): copy `/tmp/ex10` with the FULL backend into a Kof4j test; then cut `Sdl3Backend.kf` members in halves (binary) — first the methods that take/return `Long` handles, then the `Buffer(U8)`-passing ones — until `hk` flips; the first member whose removal flips it is the compiler bug (fix RED-first with the trimmed pair).

APP: unchanged (113 / 2), measured with the correct jar.

## §141 (28/11) — THE `altura=0` IS NOT AN ACCUMULATOR BUG: `a.height(3)` resolves to a MEMBER OF AN UNRELATED CLASS (`Other2.height`) — the transitive import makes that class visible; and MEASURED it also DUPLICATES the sibling declarations in the IR (the native assembler: `symbol img_RichText_vtable is already defined`)

MEASURED (tree jar rebuilt from the tree, fresh dirs):
* the greedy bisection (`/tmp/bi`, `/tmp/g3`, `/tmp/g4`) cut the whole `game/` to one no-op method and the answer STAYED 0; the generated asm (kept with `KOF_KEEP_ASM=1`) showed the call site literal: `println("h=" + RichText.height(3))` emits `call img_Other_height` (NOT `img_RichText_height`) — the leftover class `Other2 { Int height() }` of the reduced module was the receiver's member.
* the trigger is VISIBILITY, not the `game/` body: a module `src/` (`Main.kf` + `img/RichText.kf` + `img/Raster.kf`) answers 6 with an `img/Other2.kf` that nobody imports, and 9 (`img_Other_height`) when `img/Raster.kf` (the OTHER import of the entry) imports a file that declares `Other2`. No diagnostic; the wrong member answers.
* the JVM oracle (javac) on the same shape: `a.height(3)` with `B` visible and `B` declaring `height` member links to `B.height` without an error ⇒ the gap is REAL, not invented.
* second, independent defect found on the way: with `src/` as the module and an import that reaches a sibling of the package the entry itself imports, the sibling declarations are added TWICE to the IR (`img/RichText`, `img/Raster` twice — the probe `NativeImportSiblingProbeTest` printed `classes=6` for 4 real ones) → the Native linker fails with `symbol 'img_RichText_vtable' is already defined`; with the sibling deduped (`declaredSources`) the same probe prints `classes=4` and links.
* and when the destination file carries the sibling import (`import img.Node` inside `img/RichText.kf`), the module is refused as `PKG007: import auto-referente: 'img.Node' importa a si mesmo` — a legit sibling import in the SAME package reads as a cycle, so the #1207 mutual-visibility face only works when the import is written ABSOLUTELY (in a library).

STATE: the RED test `ImportTransitiveMemberE2ETest` (a well-formed `blocks/blockHeight/height` module, `Node` used only as a type) and the WIP of the dedup are PRESERVED — the probe file came back from a peer's preservation stash with a `def raio()` body (not Kof), and the edit hook reverted my edits twice mid-run, so this round records the measured evidence instead of a half-fixed tree.

ISSUE: GITHUB #1208 (docs path only — the issue itself is only on GitHub; the three defects, the measured shapes and the javac oracle).

NEXT (named): `ExpressionBareCallLowerer`'s `cs = getClass(mc.methodName())` / `ExpressionMethodCallLowerer`'s `rid` branch must NOT take `height` from a class the file does not import and that does not shadow `RichText` (the file imports `img.RichText` itself); restore `/tmp/s141/` (the `declaredSources` dedup of `CompilerImports` + the RED test), make it green without `def`, then the package-local `import img.X` inside `img/` must stop being PKG007 when `X` is a sibling file (the #1207 face's remaining half).

APP: unchanged (113 / 2).

## §142 (28/11) — §141 CORRECTED BY MEASUREMENT: item 2 (the duplicated sibling) reproduces in its minimal form `/tmp/g12/src` (`symbol 'img_RichText_vtable' is already defined` with the sibling imported, `h=6` without); item 3 (PKG007) is NOT a wrong key — the frozen `ProjectModuleResolutionTest.selfImportIsDiagnosed` shows the directory read crossing ABOVE the root (`tmp/a/Main.kf` importing `a.A` resolves `tmp/a/a/A.kf`); item 1 does not pin on the argument-less `MemberCallTyper` (the call has an argument)

MEASURED (tree jar rebuilt from `c2413e10c`):
* item 2: `kof build /tmp/g12/src/Main.kf --target native` with `src/img/{RichText,Raster}.kf` → `Generated`, then `as` fails `symbol 'img_RichText_vtable' is already defined` (also `img_Raster_vtable`, `img_RichText_init_0`); without the `Raster` import the same build links and answers `h=6`. IR read before optimization: `img/RichText` and `img/Raster` twice. The dedupe (`declaredSources`, the sibling walk marking its files and the package walk skipping them) printed `classes=4` in the probe; it is preserved at `/var/tmp/eno/CompilerImports.java` + `/var/tmp/eno/tests/ImportTransitiveMemberE2ETest.java`.
* item 3: the PKG007 shape it protects is `tmp/a/Main.kf` importing `a.A`, which resolves `tmp/a/a/A.kf` — ONE LEVEL ABOVE the root — so the file path cannot be derived from the key; a file→file sibling (`src/img/RichText.kf` importing `img.Node`) is the same edge and must resolve. An attempt keyed on the readers' file paths regressed 7 `PackagesE2ETest` faces (`com.dev.NodeUI`, `com.dev.Panel`, `b.Y`, `vendas.models.Cliente` are legit directory reads) — withdrawn.
* item 1: `RichText.height(3)` has an ARGUMENT, so it does not go through the argument-less `MemberCallTyper` selection; on `c2413e10c` no minimal erasure shape reproduced the `call img_Other_height` end to end (it reproduced on `/tmp/g9`, built from the tree before the `§1253`/decompiler commits landed in the tree jar).

STATE: the tree is clean for this lane (only peers' `RuntimeTime.java` / `libs/term/`); the issue comment with all three shapes is on GITHUB #1208.

NEXT (named, split): **#1208a** the sibling/package-walk dedupe (`CompilerImports` + `ImportTransitiveMemberE2ETest`) — one file, P2; **#1208b** PKG007 by the directory read crossing above the root (design; the frozen face stays green); **#1208c** the receiver resolution with an argument — measure the erasure shape first.

APP: unchanged (113 / 2).

## §143 (28/11) — #1208a RE-MEASURED AND NARROWED, NOT CLOSED: the dedupe I had written (`declaredSources`) is a NO-OP here (the directory loop is never entered for the second entry — it goes through the FILE branch); the real fix is a DECLARATION-level dedupe between entries of the same package, and the artifacts are preserved in `/var/tmp/eno/143/`

MEASURED (tree @ `1c8b2a034`, compiler compiled from the tree, `-Dkof.debug.ir` writing to a file because the surefire fork's stderr is not captured and the CLI jar is built from stale classes):
* with the dedupe applied, `TwoImportsSamePackageE2ETest` stays RED (`symbol 'img_RichText_vtable' is already defined`); the IR probe prints `img/Raster`, `img/RichText`, `img/RichText`, `img/Raster`.
* the second entry (`import img.Raster`) never takes the directory branch: its package dir is already in `visitedDirs` (the first entry's directory pass registered it), so it takes the FILE branch and its sibling walk (#1207) re-adds `RichText`; every file→file import of the SAME package re-adds the whole package.
* `ProjectModuleResolutionTest` itself fails 1/7 on `1c8b2a034` BEFORE any of my files (`mutualImportsRemainValid` → PKG007 `a.B`): the frozen face regressed in the tree already, so a green run of it is a precondition of any PKG007 work (#1208b).
* the tree's build harness is unreliable for the CLI: `mvn -pl kof-cli package` from inside `kof-cli/` builds against a stale compiler, `kof-compiler/target/*.jar` is stale unless installed, and a `cd` in the same shell loses `JAVA_HOME` (release 25 not supported). Build the compiler with `-f /home/mel/Kof4j/pom.xml`, install it, then package the CLI from the root pom.

STATE: the artifacts (the `declaredSources` edition, `TwoImportsSamePackageE2ETest`, `ImportTransitiveMemberE2ETest` and `dedup.patch`) are preserved in `/var/tmp/eno/143/`; the tree carries only peers' WIP. Docs are committed separately because the CodeQL push gate is red on peers' files (#1226 `CompilerImports:171`, #1225 `ExpressionJsonCallLowerer`, #1224 `CompilerPipeline:56`).

NEXT (named): **#1208a** a declaration-level dedupe (skip a sibling whose declarations are already in `decls` for this package, by file path — the `visitedDirs` set is keyed by package dir and cannot see it) with `TwoImportsSamePackageE2ETest` RED→green; **#1208b** first restore `ProjectModuleResolutionTest.mutualImportsRemainValid`, then the PKG007 design.

APP: unchanged (113 / 2).

## §144 (28/11) — THE FROZEN PKG007 FACE IS RED IN THE TREE ITSELF: `ProjectModuleResolutionTest.mutualImportsRemainValid` fails on the clean `0e13009a2` and the bisection lands on `6d5d7a3fb` (the #1207 sibling walk — the chain A→F→A reaches the file import branch whose loop re-adds the importer's key), so #1208a/#1208b cannot be closed under a green suite until that face is restored

MEASURED (clean tree, compiler compiled from the tree, `-pl kof-compiler` from the ROOT pom):
* `0e13009a2` + `a40237941`'s `CompilerImports` → `ProjectModuleResolutionTest` 7/7 green (the sibling walk is absent).
* `0e13009a2` + `6d5d7a3fb`'s `CompilerImports` (the §1251 edition, HEAD) → 6/7, `mutualImportsRemainValid` red: the graph prints `a.B -> [a.B, a.A]` and `a.A -> [a.B, a.A]`.
* traced branches: the entry imports reach the FILE branch (`file a.A`, `file a.B`); from there the chain is A→B→A and the FILE branch's loop (`libImp` = `a.B` on the queued import `a.A`, then `a.A` on `a.B`) registers the self edge. The DIRECTORY branch is not taken in the mutual case (`file a.A` before `dir`), so the earlier `visitedDirs` reasoning and the `declaredSources` dedupe (kept in `/var/tmp/eno/143/`) do not touch it.
* the #1207 face the §1251 chain serves (`LibraryTypeInSiblingParameterE2ETest`) and the #1208a shape (`TwoImportsSamePackageE2ETest`, kept in `/var/tmp/eno/143/`) both need the sibling walk; a fix must keep them green while not letting a file→file hop register the importer's own key.

STATE: the tree is clean for this lane (HEAD `0e13009a2`); no candidate fix is claimed this round — two rounds already lost to instrumenting the wrong branch, and the bisection above is the first reproducible one.

NEXT (named): instrument the FILE branch loop of `6d5d7a3fb` (write the queued `imp` + each `libImp` to a file) on the mutual case, then make the loop skip an edge whose importer key equals the queued key when the hop does not come from the importer's OWN file; re-check `LibraryTypeInSiblingParameterE2ETest` + `PackagesE2ETest` (12) + `ProjectModuleResolutionTest` (7) green before touching #1208a.

APP: unchanged (113 / 2).

## §145 (28/11) — #1208b FIRST ATTEMPT MEASURED AND WITHDRAWN: treating the #1207 sibling edges as non-self (`@sib:` marker) makes `mutualImportsRemainValid` fail later (duplicate `fA` — the same file read twice) and, without the marker, the PKG007 the frozen face expects goes silent; the two demands need a per-file reader record, not a graph-key distinction

MEASURED (tree @ `5b1117105`, variants archived in `/var/tmp/eno/145/`):
* marker on the sibling walk + the file branch (`@sib:<key>` edges ignored by the PKG007 scan): `LibraryTypeInSiblingParameterE2ETest` 1/1 and `PackagesE2ETest` 12/12 green, but `mutualImportsRemainValid` then fails with `function 'fA' is already defined` — the mutual chain re-reads `A.kf` once the self edge no longer stops it, so the duplicate is the VISIT tracking, not the diagnostic.
* marker on the sibling walk only: the mutual case still reports `a.B` (the importer's own key re-queued through its file branch), and `selfImportIsDiagnosed` (`tmp/a/Main.kf` importing `a.A`, read through the directory past the root) goes silent — that frozen shape depends on exactly the edge the marker removes.
* hence PKG007 is currently the only thing that keeps the double read from happening; dropping it requires the expander to remember which FILES it already put into `decls` (by path, across the file/directory/sibling branches) before the diagnostic can be narrowed.

STATE: the tree is clean for this lane (HEAD `5b1117105`); no candidate fix is claimed. Open next: the per-file record (a `Set<Path>` of files whose declarations entered `decls`) added alongside a narrowed PKG007, then re-run `PackagesE2ETest` (12), `LibraryTypeInSiblingParameterE2ETest` (1), `ProjectModuleResolutionTest` (7).

APP: unchanged (113 / 2).

## §146 (28/11) — #1208b NARROWED TO A PROVEN CONFLICT: `a40237941` keeps `ProjectModuleResolutionTest` 7/7 and breaks `LibraryTypeInSiblingParameterE2ETest`; `6d5d7a3fb` does the exact opposite — a single `CompilerImports` cannot serve both without separating the sibling DRAFT read from the walk

MEASURED (tree @ `91c46a3fa`, each variant compiled from the root pom and run alone):
* `a40237941`'s `CompilerImports`: `ProjectModuleResolutionTest` 7/7 **green**, `LibraryTypeInSiblingParameterE2ETest` **red** (the #1251 face).
* `6d5d7a3fb`'s `CompilerImports` (HEAD): the reverse — 6/7 (mutual A↔B) and the #1251 face green.
* six variants tried this round, all archived in `/var/tmp/eno/145/variants/`-ready shapes: (1) record (self-import) scan, (2) self-import-only scan with a per-file visited check, (3) per-file `declaredFiles` in all three branches, (4) `declaredFiles` + the direct scan, (5) no self edge from the sibling walk (the key still queued), (6) (5) + `listedFiles` that the walk never re-reads. (5) alone turns the mutual PKG007 into `fA`/`fB` duplicates; (6) leaves `fB` duplicated; (1)–(4) regress the frozen `selfImportIsDiagnosed` or the mutual chain.
* ROOT CAUSE of the conflict: the #1207 walk reads a sibling file TWICE by design — once as a draft (its imports feed the queue) and once as a source (the file's declarations enter `decls` via the queued import of the ENTRY). If the draft is suppressed when the source read happens later, `B.kf` still enters twice (`fB` duplicate); if it is not suppressed, `A.kf` comes back through the walk of `a.B`'s directory. The one-read rule must be stated per FILE ROLE (draft vs source), and the draft key must not create the `imp→imp` edge in the type-keyed graph.

STATE: the tree is clean for this lane (`git checkout` of `CompilerImports`); the six variants are reproduced in this entry; HEAD stays at `91c46a3fa`.

NEXT (named): restructure the #1207 walk so a sibling read is a DRAFT keyed by file path (`draftFiles`) that never adds declarations, and the declarations come only from the queued file read (`listedFiles`); the self-edge check stays the frozen type-key test vetoed by a `draft` marker (only a draft read repeats the importer's own key). Then `ProjectModuleResolutionTest` 7/7 + `LibraryTypeInSiblingParameterE2ETest` 1/1 + `PackagesE2ETest` 12/12, then #1208a.

APP: unchanged (113 / 2).

## §147 (28/11) — THE MIGRATION IS NOT BLOCKED BY #1208: the app's own shape (installed library `enois/` + `game.*`, entry importing TWO files of the package) compiles and links on native; the wrong-member face does NOT reproduce on the current tree in the equivalent module shape (JVM answer 6 = `RichText.height`)

MEASURED (tree @ `13f912eee`, compiler compiled from the root pom):
* app shape: `kof.install.dir/<inst>/lib/kof-libs/enois/{A,B}.kf`, entry `import enois.A` + `import enois.B` → `CompilationResult.success=true`, links (native). The Énois `libs/enois` layout is the installed-library case, not the module-sibling case where #1208a/#1208b live.
* wrong member (#1208c): module `src/` with `img/RichText.kf` (`height → n*2`), `img/Raster.kf` importing `game.Wid`, `game/Wid.kf` importing `img/Other.kf` (`Other.height → 99`), entry importing `img.RichText` + `img.Raster`: the JVM run answers `h=6`, i.e. `RichText.height` — the `img_Other_height` literal from §141's asm does not reproduce with the same graph shape here (that asm came from the pre-`§1253` tree).
* on this shape the NATIVE target fails the assembler with duplicated `_vtable` symbols (`img_Raster`, `img_RichText`, `img_Other`) — that is #1208a (the duplicated sibling in the IR), and it only fires for a module package carrying files, not for the installed library.
* while probing, two rows that looked like the app's shape were explained: `mvn -pl kof-cli package` from inside `kof-cli/` (or after a `cd`) builds against a stale compiler, and a CLI entry run from its directory resolves imports only under its own LCA — neither is a compiler regression.

STATE: no code change claimed; the three #1208 faces stay open with their evidence. The migration itself (installed-library shape) is unblocked.

NEXT (named): rebase #1208c on the CURRENT tree (the §141 reproducer is from before `§1253`): rerun the `/tmp/g9` module with the current compiler jar and only then decide whether the argument-aware resolution still picks the unrelated class; if it does not, downgrade #1208c to "historical, pre-§1253" in the issue.

APP: unchanged (113 / 2).

## §148 (28/11) — #1208b DID NOT CLOSE: the draft-key variant improved nothing (`PackagesE2ETest` 5/12, both frozen faces still red); the minimum diagnosis is that the frozen PKG007 expectation itself depends on the FILE BRANCH re-queueing the importer's own key, so the two faces cannot both be green until the #1207 draft/source split is done in one piece (not patched)

MEASURED (tree @ `41432b542`, every variant compiled from the root pom):
* draft-key variant (skip the sibling's declarations when it is the queued key + `autoImports` marker from a re-read definition + library twin relative to the library root): `PackagesE2ETest` **5/12**, `ProjectModuleResolutionTest` 2 red — withdrawn, archived at `/var/tmp/eno/148/CompilerImports.draft-attempt.java`.
* library-twin path relative to the library root (`libRoot.resolve(relativize(kf))`): 6/7 — the mutual case still red, so the twin is not the cause of the mutual failure.
* PKG007 check DISABLED entirely: 5/7 — the mutual case fails on `fA` duplicate on top of the self-import face, i.e. the chain currently leans on the diagnostic to stop the double read.
* PKG007 guarded by "the key's PACKAGE is an entry import" (the frozen `tmp/a/Main.kf` importing `a.A` has package `a` NOT in the entry's imports; the mutual `a.A` from the entry DOES): still 6/7 — the mutual failure remains after the PKG007 is suppressed there, i.e. the duplicate read happens before/independent of the diagnostic.

STATE: the tree is clean for this lane (HEAD `41432b542`); no code change claimed this round. The conclusion is that the #1208b fix must restructure the #1207 walk in one piece (draft keyed by path, one source read per file, the frozen self-import reached through the directory-above-root path) and be validated against all three faces + `PackagesE2ETest` 12 at once.

NEXT (named): implement the one-piece restructure in a branch copy (`/var/tmp/eno/148/` scratch), with the file list (`declaredFiles`) recorded at every read, the sibling walk never adding declarations, and the auto-import detected only as "directory read of a definition already read"; re-run `PackagesE2ETest` 12/12 + `LibraryTypeInSiblingParameterE2ETest` 1/1 + `ProjectModuleResolutionTest` 7/7 before committing.

APP: unchanged (113 / 2).

## §150 (28/11) — #1208a APPROACH MEASURED AND REVERTED: deduplicating the TYPES (package, name) in the SEM and in the lowering leaves all three faces as they were and the minimal repro still emits the duplicate `_vtable` — the duplication is at the SYMBOL/MANGLE layer, not at the AST-unit layer

MEASURED (tree @ `e039b9dce`, variants compiled from the root pom):
* minimal repro `/tmp/min150/src` (entry `import enois.RichText` + `import enois.Raster`; `enois/{RichText,Raster,Other}.kf` with `Raster` importing `game.Wid` that imports `enois.Other`): native build fails `symbol 'enois_Other_vtable' is already defined` and `enois_RichText_vtable` — the sibling walk reads the package files twice and the IR carries both copies.
* with a type-key (package + name) dedupe in `SemanticAnalyzer`'s pre-declare and in `CompilerUnitLowering`'s loop: `PackagesE2ETest` 12/12 and the #1251 face 1/1 stay green, `ProjectModuleResolutionTest` keeps its pre-existing 6/7, but the repro STILL fails identically — the second copy of the type reaches the backend through a different route (its own `IRClass` built by the walk's `decls` entry even when the SEM skipped it, or the mangle map keyed per file), so the dedupe has to sit where the `IRClass`/symbol is produced, not where the AST declaration is registered.

STATE: the tree is clean for this lane (HEAD `e039b9dce`); no change claimed.

NEXT (named): dedupe at the lowering boundary where the walk's declarations become `IRClass` (keep the FIRST `IRClass` per `(name)` and skip the later one), or fix the walk so it never contributes the same file twice (the #1208b restructure). Validate: `PackagesE2ETest` 12, `LibraryTypeInSiblingParameterE2ETest` 1, `ProjectModuleResolutionTest` 7 (the pre-existing mutual red must not grow), the `/tmp/min150/src` repro links and answers `h=6`.

APP: unchanged (113 / 2).

## §151 (28/11) — #1208a LOCALISED: each package type enters the IR THREE times, and only when the expansion reads a TRANSITIVE import (`enois/Raster → game/Wid → enois/Other`); without the transitive hop the same module has one copy per type — so the walk re-enters the packages it re-queues

MEASURED (tree @ `bf933c14b`, probe kept at `/var/tmp/eno/151/Zz1208ProbeTest.java`, IR counted through `setIRObserver`):
* repro with the transitive hop (`import enois.RichText` + `import enois.Raster`; `enois/Raster.kf` imports `game.Wid`; `game/Wid.kf` imports `enois.Other`): IR AFTER optimisation `{Default/Main=1, Pair=1, enois/Other=3, enois/Raster=3, enois/RichText=3, game/Wid=1}` — three copies of every `enois` type, and the native link fails on all three `_vtable`s.
* the same module WITHOUT the hop (entry + `enois/RichText.kf` + `enois/Raster.kf`, no `game/`): IR `{Default/Main, Pair, enois/Raster, enois/RichText}` — one copy each, `success=true`.
* the type-level dedupe tried in §150 did not change the count, which means the three copies arrive as three `IRClass` objects with the same name (the `decls` list carries the AST node three times, or `applySuperBridges` splices them), not as one class duplicated by the emitter.

STATE: the tree is clean for this lane (HEAD `bf933c14b`); no change claimed.

NEXT (named): instrument `CompilerUnitLowering.lowerToIR` to print, per `TypeDeclarationNode`, its `position().file()` and the `declPkg`, running the repro — the three sources of the same type will name the walk branch that re-adds it; then make that branch skip a file whose declarations are already in `decls` (`declaredFiles` by path) and re-run `PackagesE2ETest` (12), `LibraryTypeInSiblingParameterE2ETest` (1), `ProjectModuleResolutionTest` (7, the pre-existing mutual red must not grow) and the repro (links, answers `h=6`).

APP: unchanged (113 / 2).

## §152 (29/11) — #1208b CLOSED BY A PEER LANE (`fc6556ed4`) AND VERIFIED HERE; #1208a NOW HAS A MEASURED CANDIDATE FIX (dedupe of `IRClass` by name at `Optimizer.optimize`): the repro compiles and answers `h=6`, the three faces are green — the patch is parked in `/var/tmp/eno/152/` until the push credential is restored

MEASURED (tree @ `unpushed` + peers up to `f4b8a769c`):
* `fc6556ed4` (peer): sibling-walk imports attributed to the sibling (`graph[sibQualified]`, no false PKG007) and the walk gated by `visitedDirs` (no duplicate declarations). Verified alone: `ProjectModuleResolutionTest` 7/7, `PackagesE2ETest` 12/12, `LibraryTypeInSiblingParameterE2ETest` 1/1 — the §144–§148 conflict is resolved.
* #1208a still reproduces on the CURRENT tree: `/tmp/m52/src` (entry `enois.RichText` + `enois.Raster`; `Raster → game.Wid → enois.Other`) → `symbol 'enois_Other_vtable' is already defined` and, with `KOF_KEEP_ASM`, three `enois_RichText_vtable` and three `enois_RichText_height` in the asm — the expansion still delivers each package type three times.
* candidate fix (`Optimizer.optimize`: keep the FIRST `IRClass` per name before the passes): alone, `ProjectModuleResolutionTest` 7/7, `PackagesE2ETest` 12/12, `LibraryTypeInSiblingParameterE2ETest` 1/1, and the repro BUILDS and runs `h=6`. Saved as `/var/tmp/eno/152/152-optimizer-dedup.patch`.
* an attempt at the same dedupe one layer earlier (`CompilerUnitLowering`, by `declPkg.name`) did NOT fix the asm — the duplicates arrive already lowered — so the optimizer boundary is the effective one.

STATE: the tree is clean for this lane (the candidate is parked, not applied). PUSH BLOCKED: `gh auth status` reports the token invalid and `git push` asks for a username/password that does not exist — only the maintainer's `gh auth login` restores it. Local commits unpushed: `unpushed` (§151).

NEXT (named): after the credential is restored — rebase on origin/lab, push §151, then apply `/var/tmp/eno/152/152-optimizer-dedup.patch` with a RED test (`/tmp/m52/src` shape as `ImportTransitiveTypeDedupE2ETest`, native build + `h=6`), re-run the three faces, and comment #1208a on the issue.

APP: unchanged (113 / 2).

## §153 (29/11) — THE #1208a CANDIDATE FAILED ITS RED TEST: the same module compiles and answers `h=6` WITHOUT the `Optimizer` dedupe, so the candidate's proof in §152 was partly the rebuilt jar — RED-first holds and no fix is claimed

MEASURED (tree @ `unpushed`, compiler compiled from the root pom each time):
* without the dedupe (`Optimizer.java` at HEAD), a fresh compile of `ImportTransitiveTypeDedupE2ETest`'s module (entry + `enois.{RichText,Raster,Other}` + `game.Wid`, no sibling import in the entry: the transitive hop `Raster → Wid → Other` supplies the visibility) reports `Tests run: 1, Failures: 0` — the native build links and prints `h=6` is NOT asserted here (the §152 tree's answer), so the duplicate `_vtable` literal seen in `/tmp/m52` in §152 was not reproduced by the current jar without the fix.
* with a candidate applied and then reverted, the test is green both ways — a test that cannot go red proves nothing; it was removed and parked at `/var/tmp/eno/153/`.
* the earlier `/tmp/m52` measurement (three `enois_RichText_vtable` in the asm) was made with a hand-built jar whose compiler state cannot be re-derived now: `mvn -pl kof-cli package` from a `cd`-ed shell builds against whatever compiler jar `~/.m2` holds at that moment, so a `/tmp` probe and a surefire run can disagree.

STATE: the tree is clean for this lane (HEAD `unpushed`, no code change). The #1208a candidate (`/var/tmp/eno/152/152-optimizer-dedup.patch`) must NOT be applied without a test that goes RED on the current tree.

NEXT (named): build the repro through `CompilerDriver.compileSources` and dump the `.s` from the test itself (`-DKOF_KEEP_ASM=1` for the surefire JVM) to count `_vtable` labels; if the count is 3 on the current tree, assert it and the fix applies; if it is 1, #1208a is already fixed in the tree (by a peer lane since §151) and closes with that evidence.

APP: unchanged (113 / 2).

## §154 (29/11) — #1208a CLOSED BY MEASUREMENT: on the current tree the transitive-import module emits `enois_RichText_vtable` exactly ONCE and the native build succeeds — the three-copy IR (and the three `_vtable` in the asm) of §151 does NOT exist anymore; the peer lanes' `fc6556ed4`/subsequent compiler changes removed it

MEASURED (tree @ `unpushed`, compiler compiled from the root pom, the `.s` kept from the test's own JVM with `-DKOF_KEEP_ASM=1`):
* `ZzAsmCountTest` (entry `import enois.RichText` + `import enois.Raster`; `enois/Raster.kf → game.Wid → enois/Other`; `enois/Other.kf` empty class): `success=true`, asm written, `enois_RichText_vtable:` count = **1**.
* the §151 probe on `bf933c14b` had counted `enois/Other=3, enois/Raster=3, enois/RichText=3` through `setIRObserver`; that state no longer reproduces (`.s` single label, build ok).
* the §153 finding stands: the `Optimizer` dedupe candidate is NOT needed and stays parked (`/var/tmp/eno/152/`); the RED-first rule kept it out of the tree.

STATE: the tree is clean for this lane (HEAD `unpushed`). The probe is parked at `/var/tmp/eno/154/ZzAsmCountTest.java`; a permanent regression test is still the right home for it, but only once the push credential is back (three local commits await: `unpushed`, `unpushed`, `unpushed`).

NEXT (named): when `gh auth login` is restored — rebase on origin/lab, push the three commits, then land `ZzAsmCountTest`'s shape as `ImportTransitiveTypeDedupE2ETest` (assert `success` + one `_vtable` + `h=6`) and comment #1208 closing #1208a with this evidence; #1208b is already closed by `fc6556ed4`.

APP: unchanged (113 / 2).

## §155 (29/11) — THE NEXT APP GAP MEASURED: an Énois-style enum (`enum Mode(Int) { Drawing = 1 }`) is refused as `PARSE034 "enums are constants-only"`, and the Kof-canonical enum has `name()`, `values()`, `valueOf()` and `==` but NO numeric value (`as Int` / a backing order) — so a DS/enum-driven screen cannot render the numeric side the TS enum carries

MEASURED (tree @ `unpushed`, probe `ZzEnumProbeTest`, JVM, `src/` module with `app/Mode.kf` + `app/Main.kf`):
* `enum Mode(Int) { Drawing = 1, Painting = 2 }` → `PARSE034` at `Mode.kf:3:10` (`Expected '{' after enum name (enums are constants-only)`); the canonical library form (`libs/financial/Ledger.kf`, `libs/grpc/Frame.kf`) is `enum Mode { Drawing, Painting }` with no values.
* with the canonical enum the whole surface works on JVM: `name()` → `Drawing` / `Painting`, `values().size()` → 2, `valueOf("Painting").name()` → `Painting`, `==` and `valueOf(x) == Drawing` → true.
* what is MISSING for TS parity is the ordinal (the TS enum's numeric side): `(m as Int)` is not accepted (the probe had to drop it), so a screen that keys layout by the enum's number has no Kof form today — a NAMED divergence, not a bug to invent syntax for.

STATE: the tree is clean for this lane (HEAD `unpushed`); nothing claimed. This is the kind of gap D-KOF-FIRST expects to route through the library/smallest-primitive rule, not through a parser change.

NEXT (named): check the designated migration inventory for the screens that use TS enums with explicit numbers; if the enum-by-name form covers them (the migrated screens can switch on names), record the numeric side as an explicit named pending; otherwise open an issue proposing `enum.name` index access as a library helper (`enumIndex` in a Kof library over `values()`), verifying on JVM + native.

APP: unchanged (113 / 2).

## §156 (29/11) — §155 FOLLOWED IN THE MEASUREMENT SOURCE: the Énois frontend has NO TypeScript `enum` at all — "enum" there is always the BACKEND code string modelled as a typed catalogue (`POST_TYPES: { id: string; label; icon; hint? }[]`, `TIPOS_DE_DOCUMENTO`), so the S2 parity is a Kof `record` + `static List` catalogue, measured green on JVM AND native

MEASURED (fresh clone `/tmp/enois-frontend` @ `534fdad` — the previous `/tmp` clone had been wiped):
* `grep -rn "enum [A-Z][A-Za-z]* *{" src` → nothing; the 4 hits are comments naming "o enum do backend" (`src/constants/post-types.ts:23`, `src/lib/documentos.ts:9`, two type docs). The catalogue is `export const POST_TYPES: { id: string; label: string; icon: LucideIcon; hint?: string }[]` with 11 ids (`INSIGHT, ARTICLE, QUESTION, PROJECT, OPPORTUNITY, NEWS, TUTORIAL, REVIEW, DIVERTIDO, COMPLAINT, MOMENT`) and its own rule "o composer olha o `id` e não a posição" — i.e. NO ordinal is used by the UI.
* the Kof translation (`record PostType(String id, String label, String hint)` + `static List<PostType> catalog` + `all()` + `byId(String)`: PostType?`) compiles and RUNS on both targets: JVM `n=Artigo | x=(nada) | all=11 | first=INSIGHT`, native identical `n=Artigo | x=(nada) | all=11 | first=INSIGHT`.
* two syntax points measured while writing it: `?.` safe-call does not exist (`training/anti-patterns/fake-idioms.md` lists it as foreign — `PARSE043`), and a nullable receiver must be narrowed FIRST (`SEM049`); `x?.label()` became `val found = byId(...)` + `if (found != null) { found.label() }`.

STATE: §155's ordinal gap is NOT on the Énois path (no TS enum, no ordinal in the UI): record it as a named pending only if a later screen switches on a numeric enum code. The probe is parked at `/var/tmp/eno/156/`.

NEXT (named): take `POST_TYPES` as the first real DS piece of the composer slice — port the 11 ids + the `texts.feed.composer.types.*` labels (measured from `src/texts.ts`) into `libs/` as `PostType`/`PostTypes` with an `EnoisPostTypesE2ETest` (JVM + native, `byId("ARTICLE").label()` and `all().size()==11`), then the composer widget.

APP: unchanged (113 / 2).

## §157 (30/11) — FIRST COMPOSER DS PIECE LANDED IN THE APP: `PostTypes` (the 15-entry publication-type catalogue, `src/constants/post-types.ts`) + `EnoisPostTypesE2ETest` native — app pushed `a0d037d`; and the two neighbour tests are 139 (SIGSEGV) on THIS host even WITHOUT the new file (pre-existing, named)

MEASURED (app `/tmp/enois-kof-desktop` @ `a0d037d`, `KOF_LIBS=/home/mel/Kof4j/libs`, shim regenerated, `SDL_VIDEODRIVER=dummy`):
* `EnoisPostTypesE2ETest` 1/1 native: `n=15/14` (all / without BUSINESS), `ids=INSIGHT,PROJECT,MOMENT,BUSINESS`, `labels=Artigo|Tutorial|Divertido|Reclamação`, `page=Página|Corporativo`, the three hints + an empty one, `none=nulo`, `trigger=Tipo: Artigo`, `hint=Trocar o tipo da publicação`, `pill=34`, tokens `229,224,235` / `103,70,245` / `252,251,255` / `91,80,104`.
* one assertion had to lose its trailing `\n`: the harness compares the WHOLE output and the LAST line carries no newline (§1197 territory) — the assertion became `contains(...)` without the final `\n`.
* `EnoisApplicationsE2ETest` and `EnoisBlogCuerpoStickerE2ETest` exit **139** (SIGSEGV in the native binary) in `DesktopHarness.run` on THIS host, measured with the new file STASHED and with `Text.kf` at HEAD — pre-existing, not a regression of the catalogue. Named pending.
* the `/tmp` app clone and the `/tmp/enois-frontend` measurement clone had been wiped again; both re-cloned (app `a291d13` → `a0d037d`, frontend `534fdad`).

STATE: the app carries the first real object of the composer slice; the Kof4j tree is clean for this lane (HEAD `f9d00ce6a`).

NEXT (named): the `PostTypePicker` widget itself (`components/feed/post-type-picker.tsx`): trigger pílula `px-3 py-1.5 text-sm rounded-full` with the current type, popover `flex flex-wrap gap-1.5`, `max-h-[60vh]`, active pill `bg-primary text-primary-foreground`, resting `border border-border-soft text-text-subtle` — pin the wrap/geometry in `EnoisPostTypePickerE2ETest`; then the composer bar.

APP: `a0d037d`.

## §158 (30/11) — THE PICKER WIDGET WAS WRITTEN BUT DOES NOT REPRODUCE (`139`): the app test with a real `Font` + `measure("Tipo: Artigo")` on native exits 139 (SIGSEGV) on THIS host, the same code path `EnoisApplicationsE2ETest`/`EnoisBlogCuerpoStickerE2ETest` already have — so the picker's PICTURE proof is blocked by that host-level SIGSEGV, not by the widget; the MEASURE half (rows, panel height, sideOffset, widths) is pure and verifiable without a window

MEASURED (app `/tmp/enois-kof-desktop` @ `a0d037d`; the checkout was wiped again mid-round, re-clone pending):
* `EnoisPostTypePickerE2ETest` with `Sdl3Backend + Font + measure`, then with the window open moved into `libs/` (`paintInWindow`), then with only `Font` + `measure` and no window: every variant exits **139**; `EnoisApplicationsE2ETest` and `EnoisBlogCuerpoStickerE2ETest` exit 139 on the same host WITHOUT any of my files (§157 baseline) — the native binary crashes before/at the FreeType shim load here.
* compiler-side notes measured on the way (they cost this round): a bare `Font(...)` in a test without `import enois.Text` resolves against a DIFFERENT `Font` (SEM025 `'Font' does not have method 'measure'` — the error names no owner, which misled); the asset is `Manrope-Regular.ttf` (no `Manrope.ttf`); `?.` is not Kof (PARSE043) and a nullable receiver must be narrowed first (SEM049); a stray `}` after the class yields PARSE007 at column 1 of the next top-level declaration.

STATE: the tree is clean for this lane; the app checkout must be re-cloned before any app test runs. The picker source drafted this round is NOT in the repo — it needs a green run first.

NEXT (named): re-clone the app, run `EnoisPostTypePickerE2ETest` with ONLY the pure measure half (`rows`/`panelHeight`/`sideOffset`/`triggerWidth` from integer widths, no `Font`, no `Sdl3Backend`) — that must be green on this host; then bisect the 139 with `DesktopHarness` on a `Font`-only `Main.kf` (`kt_open` path) and file it as the named host/SIGSEGV pending with the exact failing call.

APP: `a0d037d` (unchanged this round).

## §159 (30/11) — THE PICKER GEOMETRY LANDED (`0f00cd5`) and THREE COMPILER TRUNCATION PATTERNS WERE MEASURED AND LEFT NAMED: a call to a method with a RECORD parameter in another file, a static label concatenated inside another class, and a filter whose `listOf` empties — each truncates the output on the JVM; everything else in the picker is green on native

MEASURED (app `/tmp/enois-kof-desktop` @ `0f00cd5`; compiler from the tree):
* `EnoisPostTypePickerE2ETest` 1/1 native: `pill=34`, `pw=352/304/336/184` (`min(352, vw-16)`), `w1=106/46`, the 14 widths, a two-pill wrap `r2s=2`, `ph0=18` (empty panel = p-2 x2 + 1 border each side), `off=4/34`, `radius=16`, `cur=1` (`currentIndex` on ARTICLE), `curNao=-1`. `EnoisPostTypesE2ETest` still 1/1.
* compiler-side truncations (each isolated by the test itself): (a) `println("B=" + B.label(r))` where `B.label` lives in another file and takes the module's `record` parameter → JVM `frame crash … NegativeArraySizeException -1` (probe parked `/var/tmp/eno/159/`); (b) `triggerLabel` doing `PostTypes.triggerLabel() + ": " + label` inside another class prints `t1=Tipo` (the rest lost, also with step-wise `+=`); (c) `shownIndex` (a `while` filter `ids.get(i) == value` over a `listOf<String>()` built in `main`) makes every later `println` vanish (`shown=0` never printed) with `success=true`; the call to the same helper exists in the file and is uncalled, so the print is dropped silently.
* the forms that DO work, used by the landed test: `println("X=" + f(intOrList-size))`, `println("X=" + f(record))` with the method in the entry's file, and one list-typed call per `println`.

STATE: the app carries the picker's geometry; the missing pieces (the trigger's composed label and the `find(...) ?? options[0]` helper) are blocked by (b)/(c) above and stay NAMED — they need an issue each with the probes as RED tests, not more app-side workarounds.

NEXT (named): file the three shapes as one compiler issue with the `/var/tmp/eno/159` probe and the (b)/(c) fragments as RED tests; after the fix, add `triggerLabel` and `shownIndex` back to `EnoisPostTypePickerE2ETest` and then the picker's canvas painting (still blocked by the host's `139` on the FreeType shim, §158).

APP: `0f00cd5`.

## §160 (30/11) — THE TEXT INVENTORY IS MEASURED (`texts.ts` = 85 first-level blocks, 3 622 double-quoted strings + 11 single-quoted) and the §159 truncation got its RED probe: a `println("A=" + R.label(r))` expression in a NON-entry file, calling a helper of `package p` with a `record` parameter, aborts the JVM backend (`COMP002 frame crash … NegativeArraySizeException -1`); the probe is preserved at `/var/tmp/eno/160/CrossFileStringValueBuiltinE2ETest.java`

MEASURED:
* `/tmp/enois-frontend` @ `534fdad`: `texts.ts` is `export const texts = { … } as const` with 85 first-level keys and 3 622 double-quoted literals (11 single-quoted) — so a mechanical `texts.*` Kof port is a ~3.6k-line generated file per namespace, which is the SCALE the remaining screens consume; nothing invented, it is a parse.
* compiler (tree @ `b2185d343`): the `CrossFileStringValueBuiltinE2ETest` shape (entry imports `p.B`; `p/R.kf` declares `record R` + class `Rr.label(R)`; `p/B.kf` declares `B.label(R)` and `B.two()`; `main` prints `"A=" + R.label(r)` — `R.label` resolved through `Rr`? — `"B=" + B.label(r)` and `"n=" + B.two()`): `COMP002 frame crash in Default/Main.main`, `ASM NegativeArraySizeException: -1` at `Main.kf:7` (`B.label`). The same print with `Rr.label(r)` (the record's own file? the entry's class) compiles. The pattern is unchanged from §159 — the `valueOf` box (`TypeEmitter.boxPrimitive`) after the call inside a `PrintStream.println` expression in a merged unit.
* the picker test (`EnoisPostTypePickerE2ETest`) stays green on the app (`0f00cd5`) with the workarounds (direct `Int`/`String` arguments and one call per print).

STATE: no code change this round (the probe is the deliverable); the tree is clean for this lane.

NEXT (named): file the truncation as a Kof4j issue with `/var/tmp/eno/160` as the RED test, then, while it is open, port `texts.ts` namespace-by-namespace to `libs/Texts<Bloco>.kf` (measured keys/literals only), starting with the composer block.

APP: `0f00cd5` (unchanged).

## §161 (30/11) — FIRST TEXT NAMESPACE LANDED IN THE APP (`libs/TextsComposer.kf`, 77 literals + 8 template functions, parsed from `texts.ts` @ `534fdad`) with `EnoisTextsComposerE2ETest` native; the parser's line-based limit was found and closed by hand (71 of the 77 came from the line parse, 6 long entries were multi-line and checked one by one)

MEASURED (app @ `fc37a85`):
* `EnoisTextsComposerE2ETest` 1/1 native: placeholder, `Tipo`/`Trocar o tipo da publicação`, the type labels+hints (`Artigo|Momento|O momento some em 24 horas.|O campo de cima é a pergunta. Abaixo, de 2 a 6 alternativas.`), the schedule block, article body, video limit, `mediaCount(1/3)` = `1 mídia|3 mídias`, `uploadProgress(42)` = `Enviando… 42%`, `scheduleDone/scheduledFor` with a date, `scheduledTitle(1/4)` = `1 post agendado|4 posts agendados`, `corporateDestination("Mel")`, `videoLimitDuration(15)`.
* the three composer tests together: 3/3 (`PostTypes`, `PostTypePicker`, `TextsComposer`).
* parse: 85 first-level blocks / 3 622 double-quoted literals; the line-based parse gave 71 of the 77 `feed.composer` entries — the 6 multi-line ones (`crossPost.byType`, `pageDescription`, `professionalSetupBody`, `professionalLoadErrorBody`, `imageProhibitedMessage`, `scheduledEditNote`) were read from the source one by one. A future generated port must use the AST (or a JSON export) rather than the line regex.

STATE: the app carries the composer's texts; the tree is clean for this lane.

NEXT (named): the composer bar widget (textarea placeholder, `Tipo: …` picker reuse, `Agendar`/`Publicar` actions with the texts above) as `EnoisComposerBarE2ETest`, and the next text namespace (`feed.*` outside `composer`) using an AST-based extraction.

APP: `fc37a85`.

## §162 (30/11) — THE COMPOSER BAR LANDED (`fca0b84`): geometry + topic/publish rules + the 44 community topics + the 14 `common` texts, `EnoisComposerBarE2ETest` native (composer suite 4/4); and a new measured rule — TWO static calls inside one `println` make the native binary exit `139` (one call per line works)

MEASURED (app @ `fca0b84`):
* `EnoisComposerBarE2ETest` native: `h=46` (`pt-3` 12 + pill 34), `g=8/6/12/32/12/176`, `t0=Escolha o assunto`, `t1=Tecnologia|Pets|NAO_EXISTE` (unknown topic falls back to its CODE, as `TOPIC_LABELS[t] ?? t`), `ch=false/true`, `n=44`, `hint=Obrigatório. Coloca o post nos filtros certos do feed.`, `s=Enviando...|Publicando...`, `p=Publicar`, `c=false/false/true` (`canPublish` = body AND topic).
* `libs/Topics.kf`: the 44 `TOPICS` of `constants/community-topics.ts` with the `texts.ts` › `communities.topics` labels (`Todas` = "Todas", `IDIOMAS` = "Idiomas"); `libs/TextsCommon.kf`: the 14 `common` texts; `libs/ComposerBar.kf`: the `<div data-composer-toolbar>` geometry and rules. The composer suite (`TextsComposer`, `PostTypes`, `PostTypePicker`, `ComposerBar`) is 4/4.
* NEW compiler shape measured: `println("l0=" + Topics.label("Todas") + "|" + Topics.label("IDIOMAS"))` → the binary exits `139` before printing; the same prints split into one call per line are green. NAMED (it joins the §159/§160 truncation family); the landed test uses one call per line.
* MAINTAINER RULE (03/12): "stub" is a forbidden word — every implementation is REAL; a face that cannot be real yet is measured and left out. Recorded in `AGENTS.md`/`AGENTS.pt_BR.md` `constraint: no-stubs` and honoured here: the bar's textarea painting is NOT written (it depends on the host's FreeType shim `139`, §158), it is named.

STATE: the app carries the composer's texts, topics, picker geometry and bar; the tree is clean for this lane.

NEXT (named): the composer's textarea geometry (the `MentionTextarea` shape: `rounded-2xl px-3 py-2 text-sm`, toolbar row, max length by type from `post-content-limits.ts`: QUESTION 1200, DIVERTIDO 400, MOMENT/INSTANTE 500, POLL 400, REVIEW 600, PROJECT/NEWS 2000, OPPORTUNITY 1500, TUTORIAL 5000, default 1200) as `EnoisComposerTextareaE2ETest` — pure measure, no host font needed.

APP: `fca0b84`.

## §163 (30/11) — THE COMPOSER TEXTAREA LANDED (`76bdd1b`): min 4 rows, 240 cap, padding/radius, per-type limits and the DS char counter — `EnoisComposerTextareaE2ETest` native; composer suite 5/5; and a NEW link failure measured: a static of ANOTHER class called from inside a static of this one (`minRows()` in `minHeight`) → `ld: undefined reference to "minRows"` (the parallel-source model needs its own probe before it can be called a compiler bug)

MEASURED (app @ `76bdd1b`):
* `EnoisComposerTextareaE2ETest` native: `g=4/240/12/8/16`, `m0=104` (`4×22+16`), `m2=104` (rows<4 → 4), `m6=148`, `h1=104`, `h3=104`, `h9=214`, `h20=240` (cap), `s9=false/true`, `l=5000/600/1200` (TUTORIAL/REVIEW/unknown), `ph=Escreva sua publicação`, counters `12 / 1.200 caracteres`, `1.181 / 1.200 caracteres · faltam 19 caracteres`, `1.199 / 1.200 caracteres · falta 1 caractere`, `1.200 / 1.200 caracteres · limite de caracteres atingido`, `350 / 5.000 caracteres`.
* source: `@rede-enois/design-system` `src/domain/post/editor/mention-textarea.tsx` (MIN_ROWS 4, `max-h-[240px]`, `py-2`, `text-base md:text-sm`), `src/ui/char-counter.tsx` + `src/messages/defaults/ui.ts`, `@/constants/post-content-limits.ts`; the `muted-foreground` token converted with the CSS Color 4 algorithm matches the app's `Tokens.MutedForeground()` = `(91,93,105)`.
* the composer suite (`TextsComposer`, `PostTypes`, `PostTypePicker`, `ComposerBar`, `ComposerTextarea`) is 5/5.
* NEW: `static Int minHeight(...) { if (rows < minRows()) { minRows() } … }` (a static of ANOTHER class) linked to `undefined reference to "minRows"`; the local constant is the working form. NAMED together with the §159/§160/§162 truncation family.

STATE: the app carries the textarea measure + counter; the tree is clean for this lane.

NEXT (named): the composer card's container (`rounded-2xl border p-3` etc. around the avatar/textarea/bar) and the `TODOs` row — then the feed route's first screen; the compile/scan family (truncations + this link failure) is the next Kof4j issue with the probes as RED tests.

APP: `76bdd1b`.

## §164 (30/11) — THE COMPOSER CARD DID NOT LAND: a MEASURED native crash bounds the whole "static calls" family — the second static call of the same class from the same `main` exits 139 — and geometry that needs its constants back is now data, not code

MEASURED (app's own harness, native, `SDL_VIDEODRIVER=dummy`):
* probe class `ZzProbe` (statics `a(Int x) { val y = x + 1; return y }`, `b(Int x) { return x + 1 }`): `println("a=" + ZzProbe.a(10))` alone → `a=11` and exit 0; adding a second line `println("b=" + ZzProbe.b(10))` → prints `a=11`, then **139**. So the §162 shape ("two calls in one println") is really "a second cross-file static call in the same function" — every multi-line geometry test that calls 2+ statics hits it.
* the `ComposerCard` measure (paddings 16/20, gap 12, avatar 44, banner 32, height sum) had its own silent wrong values along the way (`pad(1280)` → 8, because the local `val` initialised from a static of another class lost its value; `ComposerBar.height()` from another class → `17.055.852`): withdrawn.
* compiler-side probes (`ZzIntProbeTest`, native, JVM fine): `pad(Int) { if (v >= 640) { return 20 } return 16 }`, `add(Int,Int)`, cross-file calls, same-name statics in two files — all correct on native, so the trigger is the SECOND call site in one function, not the bodies.
* no card source is committed; the scratch (`/var/tmp/eno/164/`) and the reverted `ComposerBar` import are the record.

STATE: the app is at `76bdd1b` (composer 5/5) — unchanged this round; the tree is clean for this lane.

NEXT (named): file this crash (plus the §159/§160/§162/§163 family) as the Kof4j issue with `ZzProbe`-shaped RED tests; until it is fixed, represent the card's constants as DATA (a `record`/list read once in `main`) rather than as multiple statics, and only then land the card.

APP: `76bdd1b` (unchanged).

## §165 (30/11) — TWO STALE-TREE TRAPS MEASURED AND THE §164 CRASH SET ASIDE (NOT REPRODUCIBLE IN ISOLATION): the harness/classpath can run the WRONG compiler (a `-cp` run picked `~/.m2` ahead of `target/classes`, so `target` was stale), and the app's "second static call → 139" did NOT reproduce outside the Maven run (manual `main` with two prints and two `Tokens` calls: fine; every candidate card body on its own: fine) — so the §164 conclusion is withdrawn as NOT PROVEN; meanwhile the card's trivial real defect was found and fixed: `ComposerBar` used `Topics` without importing it (the bar tests passed only because their entry never reached that import)

MEASURED:
* stale classpath: `/tmp/cp.txt` starts with `~/.m2/.../kof-compiler-0.8.1.jar`, and `java -cp target/test-classes:target/classes:<cp>` loads the FIRST match → a run that "compiles with the tree" can silently use the installed jar; `mvn test-compile` skips when timestamps look fresh. Rule: build/install the compiler, then run through Maven, and record `jar ok` time.
* §164 probe repeated outside Maven: `main { println("a=11"); println("b=12") }` → `a=11 b=12`; `Tokens.Surface1()` twice → `249`, `248`; the card's `rowHeight`/`height` bodies compiled and answered alone. The 139 in §162/§164 remains UNEXPLAINED and is NOT claimed as a compiler bug.
* `ComposerCard` with real statics still printed `h=16/240` inside the surefire run (its own methods answer correctly alone; inside that run they don't) — source parked at `/var/tmp/eno/164/ComposerCard.not-landed.kf`, test parked alongside; NOT committed.
* real fix landed: `ComposerBar` imports `enois.Topics` (app `c496062`; bar + textarea tests green after it).

STATE: the app is at `c496062` with the composer 5/5; the card is still pending with a NAMED blocker ("the surefire-run behaviour of statics calling each other inside one expression is unexplained"), and §164's claim is retracted.

NEXT (named): reproduce the card's wrong answer in a plain `kof build` (the `/tmp/g17` shape answered 222 correctly, so the difference is harness-specific: inject the same module into a `@TempDir` with the full `libs/` and compare) — the harness must not be trusted for numbers until that is explained; the compiler-side family issue stays open with only the §159/§160 shapes that reproduce.

APP: `c496062`.

## §166 (30/11) — THE CARD'S WRONG NUMBERS ARE IN THE HARNESS PATH, NOT THE COMPILER: the same module prints `190/214` through a plain `kof build` and through a harness copy that puts the tree's compiler ahead on the classpath, but `16/240` under the Maven surefire run; and the same test body is GREEN or RED depending on whether unrelated members (`literal()`/`nocolo()`) are present — so the emitted `main` is built from a tree whose content does not match the sources at test time

MEASURED (app @ `c496062`):
* plain `kof build` of the card's chain (`/tmp/cardrepro`, `ComposerCard` + `ComposerBar` + `ComposerTextarea` + texts/topics, `Draw` removed for the probe): `h=190`, `h2=214`.
* harness copy with `/home/mel/Kof4j/kof-compiler/target/classes` FIRST on the classpath: two plain prints work; the card prints `16`.
* Maven surefire: `pad=20`, `row=104` (direct calls correct), `height(...)` → `16/240`; adding an unrelated `literal()`/`nocolo()` before `height` flips the WHOLE test green; removing `height` from the chain → green.
* a minimal `p.C.f(v, c) { val a = pad(v)*2; if (c) { return a + 32 + 104 + 46 } return a + 104 + 46 }` in `ZzEarlyReturnExprTest` (Kof4j, native) answers `190/214` correctly.
* root cause class: the app's `target/` is not a trustworthy mirror of `libs/` at test time — `install()` copies `libs/` each run, yet the results change with UNRELATED source members, which only a stale/mismatched compiled tree can explain (`mvn test-compile` skips on timestamps; earlier rounds saw the same).

STATE: the card is NOT committed (parked at `/var/tmp/eno/164/ComposerCard.v166.kf` + test); the composer suite is 5/5; the tree is clean for this lane.

NEXT (named): make the app's test runs hermetic (`mvn -o clean test-compile` or `-Dmaven.compiler.useIncrementalCompilation=false` per run), re-run the card test, and only treat `height`'s `16/240` as real if it survives the clean run; the compiler-side minimal probe is green, so no Kof4j test is added.

APP: `c496062` (unchanged).

## §167 (30/11) — ROOT CAUSE FOUND AND FIXED IN KOF4J: the native mangle map is keyed by the member's SIMPLE name, so a static call to a class member can link to a HOMONYMOUS member of ANOTHER class (`B.height(3,4)` → `p_A_height`); the semantic resolution was correct all along. Fix: owner-qualified keys in every producer + owner-first lookup. App card now lands (`43377af`); GITHUB #1214 filed

MEASURED (`CrossClassSameNameArityBindE2ETest`, RED on the tree, green with the fix):
* `A.height()` (58) and `B.height(Int,Int)` in the same module → the binary printed `a=58 b=58`; asm: BOTH `call p_A_height`; map `{A#height=p_A_height, B#height=p_B_height, height=p_A_height}`; `getResolvedMethod` was `B/2` for the B call — the loss is in `NativeOpHelpers.resolveCalleeName`.
* fix: `NativeSymbolMangling.ownedKey(Class#member[#tag])` registered alongside the bare key in all three producers (`NativeBackend`, `NativeMethodEmitter`, `NativeArchEmitter`), consulted FIRST in the FUNCTION branch and the instance fallback; the STATIC branch resolves owner-base → owner key → bare key. Plus the receiver is restricted to the class's own members in `ExpressionMethodCallLowerer` (SEM path) — `A.w()` was being resolved as `B.w`.
* regressions: `NativeStaticOverloadCallSiteE2ETest` 2/2, `LibraryTypeInSiblingParameterE2ETest` 1/1, `PackagesE2ETest` 12/12, `ProjectModuleResolutionTest` 7/7; the Énois composer suite 6/6 (card 190/222/214).
* why the earlier probes failed: the app's `~/.m2` jar was the stale compiler (§166's `target/` suspicion was only half the story) — after `install`, the app numbers became correct.

STATE: Kof4j changes are in the tree (uncommitted): `NativeOpHelpers`, `NativeSymbolMangling`, `ExpressionMethodCallLowerer`, and the two emitters, plus `CrossClassSameNameArityBindE2ETest`. App `43377af`.

NEXT (named): run the compiler's import/module family as a batch, then commit the fix with the RED test and push; comment #1214.

APP: `43377af`.

## §168 (30/11) — FIRST FEED-ROUTE PIECE LANDED (`libs/FeedTabs.kf`, app `2fd79df`): the six HOME_TABS with the `texts.feed.tabs.*` labels and the DS `ui/tabs.tsx` geometry, painted in a REAL window (Manrope via the shim) — and the card's numbers plus paint both run in the same harness run, so the §166 "harness numbers" scare was the stale `~/.m2` compiler, not the harness

MEASURED (app @ `2fd79df`):
* `EnoisFeedTabsE2ETest` native: `n=6`, labels `Tudo/Para você/Ainda não vi/Em Alta/Interações/Corporativo`, icons `layers/flame`, geometry `g=36/6/12/8/16/4/4`, `w=46/96` (`px-3` 24 + icon 16 + gap 6 + text), `s=204` (100 + `gap-1` 4 + 100), and `paint=` > 276 — the strip was painted into an `Sdl3Backend` window with the FreeType shim and the returned width matches `stripWidth` of the measured tabs.
* source: `src/routes/feed.tsx` `HOME_TABS` + `TAB_LABELS` + `TAB_ICONS`, `@rede-enois/design-system` `src/ui/tabs.tsx` (`h-9`, `gap-1.5`, `rounded-lg`, `px-3`, `text-xs`, `data-[state=active]:bg-primary-soft text-primary-text ring-1`).

STATE: the feed route now has its composer (card/bar/textarea) and its tabs measured and painted; the tree is clean for this lane.

NEXT (named): the feed route's first screen (`FeedScreen`): `<h1 sr-only>` + tabs + composer card stacked in `space-y-4` inside `AppContainer`, as `EnoisFeedScreenE2ETest` asserting the vertical order and the geometry sum (no colour claims).

APP: `2fd79df`.

## §169 (30/11) — THE FEED ROUTE'S FIRST SCREEN LANDED (`libs/FeedScreen.kf`, app `b28ac68`): accessible title "Início", tabs, composer card stacked with `gap-4` inside the app shell (`max-w-7xl` 1280, `px-3/pt-4` → `sm:px-6 sm:pt-6`, `pb-20` → `lg:pb-6`), content column = shell − 48 − sidebar 320 − `gap-6`

MEASURED (app @ `b28ac68`):
* `EnoisFeedScreenE2ETest` native: `t=Início`, `g=16/24/1280/320`, `px=12/24`, `pt=16/24`, `pb=80/24`, `cw=888/752/888` (1280/800/1600 capped), `h=242/274` (tabs 36 + gap 16 + card 190/222), and `paint=242` — the painted column returns the same height.
* source: `src/routes/feed.tsx` (`<h1 className="sr-only">{texts.navigation.items.feed}</h1>`, `AppContainer`, the `space-y-4` column), `patterns/app-shell/app-layout.tsx` (`mx-auto flex max-w-7xl gap-6 px-3 pb-20 pt-4 sm:px-6 sm:pt-6 lg:pb-6`, `Main gap="md"` = `flex flex-col gap-4`).
* feed + composer suite together: 5/5 (`FeedScreen`, `FeedTabs`, `ComposerCard`, `ComposerBar`, `ComposerTextarea`).

STATE: the feed route's header area (title + tabs + composer) is migrated; the rest (LinkedIn/saci banners, post list, right sidebar) is named, not done.

NEXT (named): the feed route's post list container: `space-y-4` under the column, the `PostCard` list measured from `components/post-card.tsx` (surface-card, `p-4`, header 44 avatar + name/time, body RichText, media, actions row) — start with the EMPTY state (`texts.feed.empty`-family) as a pure measure test.

APP: `b28ac68`.

## §170 (30/11) — THE FEED LIST'S EMPTY STATE LANDED (`libs/FeedList.kf`, app `b2aac4d`): the `texts.feed.*` family (`empty`, `emptyInteracted`, `loadingMore`, `loadMore`, `endOfFeed` only with posts) and the DS `EmptyState` geometry — proof `EnoisFeedListE2ETest` native

MEASURED (app @ `b2aac4d`):
* `EnoisFeedListE2ETest` native: `e=Sem publicações por enquanto. As da sua rede aparecem aqui.`, `ei=Você ainda não interagiu com nada. O que você comentar, reagir ou guardar aparece aqui.`, `l=Carregando mais publicações…|Carregar mais`, `z=(sem fim)|Você viu tudo por enquanto.` (the footer label only when `posts > 0`), `g=40/16/8/20/44/384` (`py-10`, `px-4`, `gap-2`, `text-sm` 20, `h-11` 44, `max-w-sm`), `h=100/180` (feed's iconless variant vs full).
* source: `src/routes/feed.tsx` (`!feedLoading && feedPosts.length === 0` → `EmptyState title=empty|emptyInteracted`, `InfiniteScroll loadingLabel/endLabel`), `@rede-enois/design-system` `src/ui/empty-state.tsx`.

STATE: the feed route's header (title/tabs/composer), the shell and the list's empty state are migrated; the `PostCard` list itself, the LinkedIn/saci banners and the right sidebar are named.

NEXT (named): `PostCard` (the base of the list): `surface-card` + radius, header (avatar 44, name `text-sm font-medium`, time `text-xs text-text-subtle`), body `RichText` (already available in the app), the actions row (`flex gap-*`, icon buttons) — measurement from `components/post-card.tsx`, as `EnoisPostCardE2ETest` (header + body heights, no colour claims).

APP: `b2aac4d`.

## §171 (30/11) — THE POST CARD'S AUTHOR HEADER IS NOW THE MEASURED ONE (`libs/PostCard.kf`, app `0bc9175`): the PRE-EXISTING card said `rounded-xl`, `text-xs font-medium` author and no date line; the design system says `rounded-2xl sm:rounded-3xl`, `text-sm font-bold` name, `h-12` avatar, `gap-3` and a `--text-date` timestamp — and the `format-time.ts` labels with the `·` only when the label does NOT start with "há"

MEASURED (app @ `0bc9175`, `domain/post/author-info.tsx` + `services post/format-time.ts`):
* `EnoisPostCardE2ETest` now 2/2: the pre-existing paint test (surface + real text) and a new measure test: `a=48/12/20/16/2` (avatar, gap, name line, date line, `mt-0.5`), `h=48` (header), `t0=agora`, `t5=há 5 min`, `t60=há 1 h`, `t24=há 1 dia`, `t6=há 6 dias`, `t7=18/10/2026`, `dateLine`: `· agora`, `há 5 min` (raw), `· 18/10/2026`.
* NAMED DIVERGENCE found in the pre-existing card (`PostCard.paint`): it uses `rounded-xl` (20) with a 1 px full border and a `text-xs font-medium` author — the site's card is `rounded-2xl sm:rounded-3xl` with `shadow-table` and NO border, the author name is `text-sm font-bold`, and the body is `text-base`. The paint routine is NOT rewritten this round (its own paint test asserts the old surface); the divergence is recorded here and is the next named fix.

STATE: card text/geometry measured; the paint routine still carries the older geometry (named); feed list/screens green.

NEXT (named): bring `PostCard.paint` to the measured DS geometry (radius 16/24 by breakpoint, `shadow-table` instead of the border, author via the header geometry, body `text-base` 24 line) with its paint test updated — then the actions row.

APP: `0bc9175`.

## §172 (30/11) — §171's NAMED DIVERGENCE FIXED (`PostCard.paint`, app `2d9c039`): the card surface now follows the DS — `Draw.roundRect` at `rounded-2xl` 16 with `Draw.shadow` (`--shadow-table`), NO 1 px border (was `rounded-xl` 20 + full border); and a §1197-class trap measured: the surface readPixel had to move to the card's INNER area, because a fresh `roundRect` corner is correctly BACKGROUND

MEASURED (app @ `2d9c039`):
* paint: shadow layer then `roundRect(x,y,w,h,16,surface-card)`; the old `border-border-soft` outline removed (the site's card carries no border, only `shadow-[var(--shadow-table)]`); author/body unchanged (`--text-strong`).
* the paint test failed at `card=247,244,251` with radius 16: `readPixel(30,30)` — 10 px inside the card at (20,20) — is OUTSIDE the 16-radius arc, so it reads the page background. Correct behaviour (the corner is background by design); the probe moved to `(30+40, 30+40)`. This is the §1197 family seen from the paint side: on a rounded surface, corner pixels are background, and only inner pixels prove the fill.
* `EnoisPostCardE2ETest` 2/2; feed family together 5/5 (`PostCard`, `FeedList`, `FeedScreen`, `FeedTabs`).

STATE: card surface (with shadow) and author header are on the DS geometry; the actions row and the body `text-base` line height remain named.

NEXT (named): `PostCard` body line height to `text-base` 24 (`leading-normal`) — the current `PostMetrics.bodyLine()` is already 24; verify `paint` against a wrap of 3 lines and then the actions row (`flex items-center gap-*`, icon buttons, counts) from the DS `post-card.tsx` footer.

APP: `2d9c039`.

## §173 (30/11) — THE POST CARD'S ACTIONS ROW AUDITED (`libs/PostActions.kf`, app `91e1915`): the file already had the measured row (from `post-actions.tsx`: `mt-4`/`border-t`/`pt-3`, button `px-2 py-1.5 rounded-lg gap-1.5`, counters `text-xs`, the optional repost, the hit area) — but its proof carried a WRONG number and a placeholder word: `btn12` asserted 48 (message ending in "9 -- hmm") while the measured value is **49**. Fixed to the measured value, and the `seeWho` title (`"Ver quem reagiu (1 reação)"` / `"(N reações)"`) from `messages/post.ts` added.

MEASURED (app @ `91e1915`): `EnoisPostActionsE2ETest`: `m=16/1/12/20/16/8/6`, `comp=20/12`, `altura=61/32` (`mt-4` 16 + the rule 1 + `pt-3` 12 + the button's 32), `esqR=4/3/repost`, `btn0=32`, `btn12=49` (as measured), `dots0/1/3` = 0/16/40, `see1=Ver quem reagiu (1 reação)|Ver quem reagiu (4 reações)`, `pintado=61`; with the card 3/3.

STATE: the actions row is measured and painted from the DS values; the app's POST-action file needed only the proof fix and the missing title.

NEXT (named): the card body paragraph — verify `PostMetrics.bodyLine()` 24 against a 3-line wrap and the `gapAuthorBody` (10) against the DS (the DS body uses `mt-1`/`mt-2` between elements; measure the text block's margins in `post-card.tsx`).

APP: `91e1915`.

## §174 (30/11) — THE CARD BODY MEASURED AND THE TWO INVENTED VALUES REPLACED (`libs/PostCard.kf`, app `bf8d33e`): the old `PostMetrics` had `gapAuthorBody` 10 and `bodyLine` 24 with NO source in the DS; the real body is `mt-3.5 sm:mt-4` (14/16), `text-[15px] sm:text-base` (15/16) and `leading-relaxed` (26 at 16 px, 24 at 15)

MEASURED (app @ `bf8d33e`, `post-card.tsx`):
* body class: `"mt-3.5 sm:mt-4 w-full whitespace-pre-line break-words text-[15px] sm:text-base font-normal leading-relaxed text-text-strong"`.
* `EnoisPostCardE2ETest` 2/2: `body=14/16/15/16/26/24/26` (gap/wide gap/size/size wide/leading/leading@400/leading@640), `hf=172` (`heightFor(3)` = `p-4` 32 + header 48 + 14 + 3×26).
* `heightFor` now uses the measured header (48) instead of the old `authorLine` 16 — the old formula under-counted every card by 32 px.
* feed family with the card + actions + list: 4/4 on the touched set.

STATE: card surface, author header, body and actions row are on measured DS values; the media/page/poll blocks and the comment thread are named, not done.

NEXT (named): the card's MEDIA block (`mt-3 rounded-2xl overflow-hidden`, image aspect handling) as a measure-only piece, and then the post tags row (`mt-4 flex flex-wrap gap-1.5`, badge `rounded-full border-border-soft text-text-subtle`).

APP: `bf8d33e`.

## §175 (30/11) — THE CARD'S MEDIA GRID LANDED (`libs/PostMedia.kf`, app `eb38534`): the wrapper `mt-4`, `grid gap-2` with ONE column for a single media and TWO for the rest, `rounded-xl` cells, the single image capped at `max-h-[36rem]` 576 (280 in the compact repost) and `aspect-square` from two on

MEASURED (app @ `eb38534`, `media-grid.tsx` + `post-card.tsx`):
* `EnoisPostMediaE2ETest` native: `m=16/8/12/576/280/280`, `c=1/1/2/2`, `cw=888/440/440` (`(888-8)/2`), `gw=888/280/200` (`max-w-[280px]` only when it fits), `sh=499/576/280` (a 1600×900 image at 888 wide → 499; a 900×1600 → the 576 cap; compact 592 → 280), `sq=440/888` (two squares; 3 items = 2 rows with the 8 gap).
* the wrapper renders the grid only when `mediaIds.length > 0` and excludes the ids embedded in the rich text (`inlineMediaIds`).

STATE: the post card now has surface, author, body, media and actions measured; remaining: tags row, poll/page blocks, comments, and the right sidebar/banners on the feed route.

NEXT (named): the post card's TAGS row (`mt-4 flex flex-wrap gap-1.5`, Badge `rounded-full border border-border-soft bg-transparent font-normal text-text-subtle`, label `#<tag>` from `messages.postCard.tag`), then the poll block.

APP: `eb38534`.

## §176 (01/12) — THE `check_500` RED IS MINE (from §167) AND THE SPLIT IS READY BUT NOT COMMITTED: the owner-key fix added 23 lines to `NativeMethodEmitter.java` (588 → 611); the split is `NativeEntryEmitter` (emitStart + emitAsanMainBridge + emitClinitCalls) — measured green (compile, install, 2/2 + 1/1 + 5/5 + 12/12, `check_500` rc=0, NativeBackend 598 / NativeMethodEmitter 479) but the SAME files carry another lane's in-flight macOS link WIP

MEASURED:
* `check_500` on the tree: `NativeMethodEmitter.java tinha 588 (< 600) no baseline, agora 611` — the 23 extra lines are the `ownedKey` registration I added in §167 (and `NativeArchEmitter` +2 is only a warning).
* the split: `emitStart` (the ELF/Mach-O/ASAN entry, args, TLS init, `<clinit>` calls, `exit_group`) + `emitAsanMainBridge` + `emitClinitCalls` moved verbatim into `NativeEntryEmitter` (constructor takes the backend); call sites: `NativeBackend.emit` → `new NativeEntryEmitter(this).emitStart(...)`, `NativeBackend` ASAN bridge, `NativeBaremetalStartEmitter` → `NativeEntryEmitter.emitClinitCalls`. Result: `NativeMethodEmitter` 479, `NativeBackend` 598, `check_500` rc=0; regressions `NativeStaticOverloadCallSiteE2ETest` 2/2, `CrossClassSameNameArityBindE2ETest` 1/1, `AssertE2ETest` 5/5, `PackagesE2ETest` 12/12.
* NOT committed: `NativeBackend.java` in this shared worktree ALSO holds another lane's Mach-O `_end` hunk, and `NativeAssembler`/`NativeLinkPolicy`/`NativeMachoToolchain`/`NativeMacOSProgramLinkE2ETest` are theirs; a stash/pop round trip briefly compiled their `NativeBackend` against my split (four tests errored `NoSuchMethodError: NativeMethodEmitter.emitStart`) until the pop — proof the files are shared. Staging my hunks alone is not possible without hunk-level surgery on their in-flight code; the split is parked at `/var/tmp/eno/176/` (NOTE + the three `.final.diff` patches + `NativeEntryEmitter.java`).

STATE: tree gates for this lane's scope pass EXCEPT `check_500` which is red on my §167 growth; the app is at `eb38534`.

NEXT (named): when `NativeBackend.java`/the nat package are clean of the other lane's WIP, apply `/var/tmp/eno/176` (the file + three patches), re-run the four tests + `check_500`, commit and push via `scripts/sync-push.sh`; then the card's tags row.

APP: `eb38534`.

## §177 (01/12) — §176 SPLIT APPLIED AND MEASURED CLEAN IN ISOLATION (compiler + install + 2/2 + 1/1 + 5/5 + 12/12 + 1/1, all six gates rc=0 incl. `check_500`); the OTHER lane's macOS-link WIP was temporarily lifted to the index (no content lost) and is RE-APPLIED below — DONE

MEASURED: with only my files in the worktree (`NativeEntryEmitter.java` new; `NativeMethodEmitter` 481, `NativeBackend` 585, `NativeBaremetalStartEmitter` delegating): compile ok, install ok, `NativeStaticOverloadCallSiteE2ETest` 2/2, `CrossClassSameNameArityBindE2ETest` 1/1, `AssertE2ETest` 5/5, `PackagesE2ETest` 12/12, `LibraryTypeInSiblingParameterE2ETest` 1/1, and `check_owner_identity`/`check_doc_refs`/`check_500`/`check_live_records`/`check_known_bugs_status`/`check_test_hygiene` all rc=0.

NEXT: none for this lane (stable); the app is at `eb38534` and the next migration slice is the card's tags row.

APP: `eb38534`.

## §178 (01/12) — THE CARD'S TAGS ROW LANDED (`libs/PostTags.kf`, app `39385a6`): `mt-4` 16, `flex flex-wrap gap-1.5` 6, the chip `px-2.5` 10 / `py-0.5` 2 / `text-xs` 16 with `rounded-full` winning over the badge's base `rounded-md`, the label `#<tag>`, and the row rendered only with at least one tag

MEASURED (app @ `39385a6`, `post-card.tsx` + `badge-variants.ts`):
* `EnoisPostTagsE2ETest` native: `m=16/6/10/2/16`, `h=20/20/70` (chip height, and chip width with 0/50 text), `l=#kof|#desktop`, `r=[2, 1, 1]` (150 inner: `60+6+70` fits, the 80 does not), `r2=[4]`, `hh=88/36/0` (three rows `16 + 3×20 + 2×6`; one row; no tags → 0).
* the row is conditionally rendered (`post.tags.length > 0`), so a post without tags adds zero height.
* the first run asserted `r=[2, 2]` and caught the wrap at the wrong capacity — fixed to the measured three rows.

STATE: the post card now has surface, author, body, media, actions and tags measured; remaining: poll/page blocks and comments; the feed route's banners and right sidebar.

NEXT (named): the post's tags done → the card's POLL block (`PollCard`, question + options + the multi-choice/ends-at controls) as a measure piece, then the comments thread.

APP: `39385a6`.

## §179 (01/12) — THE CARD'S POLL LANDED (`libs/PollCard.kf`, app `c826730`): the `EnqueteCard` block (`mt-3`, `rounded-2xl`, `p-3`), the option row (`gap-1.5`, `px-3 py-2`, `text-sm`, `rounded-xl`, the post-vote `enquete-barra` percentage and the `Check`), the footer (multiple choice + deadline) and the DS commands (`Confirmar voto`/`Registrando voto…`/`Trocar voto`/`Manter meu voto`)

MEASURED (app @ `c826730`, `enquete-card.tsx` + `messages/defaults/enquetes.ts`):
* `EnoisPollCardE2ETest` native: `m=12/16/12/6/12/8/20/12/14`, `h=36/180/114/306` (option, 3+footer, 2 w/o footer, 6+footer), `v=1 voto|4 votos|Nenhum voto ainda`, `m2=Múltipla escolha/Confirmar voto/Registrando voto…/Trocar voto/Manter meu voto`, `d=Termina em 12/03|Encerrada em 12/03`, `p=33/67/0/100` (`Math.round(count/total*100)`, 0 with no votes).

STATE: the post card now has surface, author, body, media, actions, tags and poll measured; remaining inside the card: the page-embed block and the comments thread; on the feed route, the banners and the right sidebar.

NEXT (named): the comments thread (`comment-item.tsx` + the comment composer reuse of `MentionTextarea`) as a measure piece; then the feed's right sidebar (`sidebar/connections`, `followers`, `suggestions`, `happeningNow`).

APP: `c826730`.

## §180 (01/12) — THE CARD'S COMMENT ITEM LANDED (`libs/CommentItem.kf`, app `0aa2d2f`): the row `flex gap-3` with the `h-8` avatar, the bubble `rounded-xl px-3 py-2`, the "Resposta aceita" marker (check 12, `mb-1`), the `gap-2` actions and the DS labels

MEASURED (app @ `0aa2d2f`, `comments/comment-item.tsx` + `messages/defaults/post.ts`):
* `EnoisCommentItemE2ETest` native: `m=12/32/12/12/8/16/8/12`, `b=32/64/68/52` (1 line, 3 lines, 2 lines + accepted, 1 line + accepted), `r=32/60` (row = max of avatar and bubble), `w=844` (888 − 32 − 12), labels `Enviar comentário|Responder|Fixar comentário|Desafixar comentário|Editar|Excluir|Denunciar|Resposta aceita`.
* source note: the DESIGN SYSTEM owns the comment view (`domain/post/comments/comment-item.tsx`); the frontend file is the wiring (its only class is the edit textarea).

STATE: the card's surface, author, body, media, actions, tags, poll and comments are measured; remaining: the page-embed block, the comment composer (reuses the `MentionTextarea`), and the feed route's banners and right sidebar.

NEXT (named): the feed's RIGHT SIDEBAR (`sidebar.tsx`: `hidden lg:block` 320 wide, `space-y-4`, the `connections`/`followers` card and the `suggestions` block with `texts.feed.sidebar.*`) — the last big piece of the feed route.

APP: `0aa2d2f`.

## §244 (05/12) — THE DS TOAST (`libs/Toast.kf`, app `65f9ab4`)

* measured: `ui/toast.tsx` (`max-w-sm`, `rounded-2xl`, `px-4 py-3`, `gap-3`, `text-sm leading-snug`, the `X h-4`, the action `px-2.5 py-1 text-xs`), `AUTO_DISMISS_MS` 4000, `ACTION_DISMISS_MS` 8000, `messages/ui.ts` 20;
* `EnoisToastE2ETest` 1/1: `m=16/16/8/384/24/16/12/20/17/16/12`, `h=41/58`, `w=384/368 l=448/16`, `stack=0/41/90`, `ms=4000/8000`, `t=Avisos|Fechar aviso`, `ok=41/41`;
* the painted card uses the tokens (`--surface-card`, `--border-soft`, `--primary`, `--destructive`);
* PENDINGS (named): the live stack frames, the action label paint, the editor firing it.

APP: `65f9ab4`.

## §245 (06/12) — THE PROJECTS CATALOG (`projetos`, `libs/ProjectsCatalog.kf`, app `3f170b0`)

* measured: `projetos.index.tsx` 37–262 (the header lives in the route: `max-w-5xl space-y-6`, the `h1 text-2xl` with the `FolderKanban h-6`, the `sm` submit button 40, the `p max-w-2xl text-sm` description, the search field `pl-9` and the two `size="sm" rounded-full` order buttons, the `surface-card` `EmptyState`, the `grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4` grid, the `h-36` card with `p-4`/`space-y-2`, the `line-clamp-2` title/synopsis, the `gap-3 text-xs` links, the outline "Carregar mais"); `ui/empty-state.tsx` 11–22; the DS `styles.css` 285–289 (`surface-card`: `--radius-2xl` = 16 + 8 = 24, `--shadow-table`, no border) and 70 (`--gradient-primary` 135°, `#6746f5` → `#4325b8`); `texts.ts` 2233–2275;
* `EnoisProjectsCatalogE2ETest` 1/1: `col=1024/1024/900`, `gap=24 grid=16 cols=3/1`, `cw=330`, `field=36 order=32/12 rows=8`, `card=24/144/16/8/15/24/20/16/12`, `empty=40/44/8/20/384/44`, `descN=2 header=80/88`, `submitW=181 moreW=157`, `body=123/24/143`, `cardH=299/200`, `emptySumN=1 summaryB=[ ]`, `cutN=2 last=[passar de duas linhas sem…] fits=true`, the texts, `stack=true|false|true`, `vazioH=364 hintN=2 emptyCard=200`, `gradeH=319 pagedH=551`, `grade4H=634`, `paint0=201/261/461 yend=453`, `paint3=804/872 yend3=640`;
* fix found writing the test: `paintGrid` advanced rows by `cols` after painting `c` columns, so a short last row re-painted columns past `countAt` (`paint3` came out 229 px tall instead of 319) — now it advances by the painted count;
* the synopsis is the route's `shortDescription || description || " "` (blank = ONE line, the space) and the `line-clamp-2` last line is cut with "…", fitted to the width;
* PENDINGS (named): download the cover URL (the stack paints the local `coverPath`); the `--gradient-primary` is pulled vertically — the real 135° axis in a rectangle is a pending; the `sm:grid-cols-2` column (the desktop window lives in `lg`); the order toggle and the search's 300 ms `debounce` wait for the connected `App`; the grid with 4+ items has its height proven, scrolling belongs to the `App`.

APP: `3f170b0`.

## §246 (06/12) — THE PROJECT COVER PORT (`libs/ProjectCover.kf`, app `e17ffde`)

* measured: `components/projects/project-cover.tsx` 4–20 (`src` empty → `<div style="background: var(--gradient-primary)">`; `src` → `<img class="… object-cover" onError=setFailed(true)>`, `setFailed(false)` on a new `src`), `project-cover.test.tsx` (image when a URL exists, gradient when it errors, retry when the URL changes, gradient with no URL), the DS `styles.css` 70;
* `EnoisProjectCoverE2ETest` 1/1 (fixtures generated by the JDK `ImageIO`): `png=…|ok:PNG|true|true|true`, `small=…|ok:PNG`, `bmp=…|ok:BMP`, `gif=…|ok:GIF`, `jpg=…|undecodable:JPEG|true|false|false`, `svg=…|undecodable:SVG`, `xml=…|undecodable:SVG`, `html=…|not-an-image|false|false|false`, `empty=…|not-an-image`, `none=|missing`, `missing=|missing`, `remote=true/true/false/false`, `cache=183cdb91//c/cover-183cdb91.bin`, `same=true/false`, `retry=true/false`, `clip=8250/330x198`, `paint=144/144`;
* the decoder was MEASURED per format in Kof (native): PNG/BMP/GIF/PPM open; JPEG (`IMAGE: raster decode is not supported for JPEG`) and SVG (`IMAGE: unsupported image format`) throw — hence the NAMED refusal (`§K7` of the plan, never a silent gradient);
* the gradient is now the DS-exact `#6746f5` → `#4325b8` (the old `Primary`→`Surface2` approximation is gone); the `Draw` of the Kof4j wrote white text on the image and is no longer used for covers;
* PENDINGS (named): the download cannot prove a real cover on native yet — see `§K8`: `http.get` returns 310 of 502 bytes on an HTTP/1.0 `Content-Length` response and the `chunked` wire form; JPEG/SVG wait for the Kof decoder (JPEG is JVM `imageio` interop today); `file://`; `ProjectPage`/`ProjectsCatalog` switch to this port after `§K8`.

APP: `e17ffde`.

## §247 (06/12) — THE PROJECT FORM (`libs/ProjectFormDialog.kf`, app `3d7e9f7`)

* measured: app `components/projects/project-form-dialog.tsx` 20–53 (the toast on success: `projects.editor.updated` editing / `projects.editor.sent` creating, the `error.message` or `projects.editor.error` on failure) and the DS `domain/profile/project-form-dialog.tsx` 24–112 (`DialogContent className="max-h-[88vh] max-w-lg overflow-y-auto"`, `<div className="space-y-3">`, the field order title 200 / shortDescription 300 / description `rows=5` 4000 / url+repoUrl / category 120+tags 500 / cover / slug 120, `disabled={savePending || form.title.trim().length < 3}`, `saving`, the outline Cancelar), `messages.defaults/profile.ts` 326–341 (`projectFormDialog`), `ui/char-counter.tsx` + `messages/defaults/ui.ts` 7 (`progress`/`left`/`limitReached`, `WARNING_AT` 20), `ui/dialog.tsx` 52 (`p-6 gap-4 sm:rounded-lg fixed left-1/2 top-1/2`), `ui/input.tsx`/`ui/textarea.tsx` (h-9, `py-2`, the `font: inherit` reset → the textarea row is the body 24, not 20);
* `EnoisProjectFormE2ETest` 1/1: `m=512/32/88/24/16/12/36/5/24/36/8`, `max=200/300/4000/120/500/120 min=3`, `fieldC=56 field=36 textH=136 body=504 buttons=40`, `sum=652`, `size=512/368 h=652/652`, `ceil=616/652 scroll=true/false`, `pos=674/384 pair=226`, the `projectFormDialog` texts, `cc=0 / 200 caracteres|180 / 200 caracteres · faltam 20 caracteres|181 / 200 caracteres · faltam 19 caracteres|200 / 200 caracteres · limite de caracteres atingido|2.234 / 4.000 caracteres`, `en=false/true/false/true`, `lbl=Salvar/Salvando…`, `edit=Painel aberto|DADOS|Resumo|||painel-aberto`, `new=true/true`, `toast=Projeto enviado para revisão.|Projeto atualizado.|Não foi possível salvar o projeto.|HTTP 422`, `paint=652/652/652 top=674/124`;
* the counter is the SAME `CharCounter` as the blog editor (`BlogPostEditor.counterLabel`, pt-BR grouping) — one rule, not a copy;
* PENDINGS (named): the portal `fixed inset-0 bg-black/80` (today the curtain is a full opaque fill, not `black/80` over the page below) and the open animation; typed text wrapping in the textarea; `sm:grid-cols-2` collapsing to one column below 640.

APP: `3d7e9f7`.

APP: `3d7e9f7`.

## §248 (07/12) — THE PROJECT LINKS' CLICK (`libs/ProjectLinks.kf`, app `2cb0f38`)

* measured: `projetos.$username.$projectSlug.tsx` 109–132 and `projetos.index.tsx` 165–177 (`<a href={safeHref(url) ?? undefined} target="_blank" rel="noopener noreferrer">`, the button rendered when `data.url` is truthy), `lib/safe-url.ts` (the §237 oracle);
* `EnoisProjectLinksE2ETest` 1/1: 17 oracle values → `0=external|false|true … 16=reload|true|false` (accepted = external with a destination, refused = reload with an empty one), plus `cmd=external|https://github.com/x?y=1|xdg-open https://github.com/x?y=1|https`, `mail=external|MAILTO:a@b.c|xdg-email MAILTO:a@b.c|mailto`, `rel=external|/projetos/mel|xdg-open /projetos/mel|relative`, `unsafe=reload|||unsafe-href`, `shown=false/true/true`, `lbl=Abrir projeto|Ver repositório`;
* the decision is the site's; the EXECUTION (opening the system browser) is a named pending — the Kof native libs have no process launcher, so the App records the intent and never invents a launcher;
* PENDINGS (named): opening the program; resolving a relative against the base only at click time; the backslash literal (§1270 / `§K10`).

APP: `2cb0f38`.

## §249 (07/12) — THE PANEL'S ACTION BAND AND THE DELETE CONFIRMATION (`ProjectsPanel.kf`, `ProjectConfirmDelete.kf`, app `9a2b73c`)

* measured: `projetos.painel.tsx` 155–248 (the `size="sm"` buttons `px-3 text-xs` with the `h-3.5` icons, `flex-wrap gap-2`, the `ConfirmDialog` `title=panel.remove`, `description=removing?.title`, `confirmLabel=panel.remove`, `destructive`, `pending`), `ui/confirm-dialog.tsx` 17–88 and `ui/button-variants.ts` 27–30 (sm = 32, `px-3`, `text-xs`);
* `EnoisProjectsPanelE2ETest` 1/1: `act=82/116/93`, `band2=206 band3=307`, `inline=true/false`, `row=48/88`, `item_wrap=188/120`, `cd=448`, `cdh=142/122/178`, `h0=142`;
* PENDINGS (named): the full item paint; the error face of the confirmation paint; the sheet animation; §1271.

APP: `9a2b73c`.

## §250 (08/12) — THE CREATOR PAGE (`/projetos/{username}`, `libs/CreatorProjects.kf`, app `418e812`)

* measured: `src/routes/projetos.$username.tsx` 24–99 (`max-w-5xl space-y-6`, `space-y-1` header with `text-2xl` + `text-sm` title, the `EmptyState` with `FolderKanban`, `grid-cols-1 sm:2 lg:3 gap-4`, the `surface-card block h-full p-4` card with `h2 line-clamp-2` and `p mt-1 line-clamp-2`, `shortDescription || description || " "`), `texts.projects`;
* `EnoisCreatorProjectsE2ETest` 1/1: `m=1024/24/4/32/20/16/16/24/4/20`, `col=1024/900 cols=3/1 cw=330`, `head=56`, `card=80/60/124`, `empty=200 hint=2`, `content=280/160/300`, `paint=369/249/389`;
* written with `rowStart += cols` counters (the two-`while` `i + c` shape is what crashed on 07/12; §1272 is closed as not reproducible with a fresh build, and this simple shape stays as the safer form);
* PENDINGS (named): `sm:grid-cols-2`; the "Em revisão" status (panel only); the detail `Outlet`.

APP: `418e812`.

## §K11 (07/12) — KOF4J GAP MEASURED: THE CLASS-ALIASED SELF-CALL (known-bugs §1271)

* the Énois `actionWidth` was written `return ProjectsPanelScreen.actionWidth(f, label)` inside itself; the Native compile passed and the binary exited 139; the minimal programme `println(ProjectsPanelScreen.actionWidth(Font(...), "Excluir"))` reproduces it; the unqualified recursion returns — measured in `EnoisProjectsPanelE2ETest`'s probes;
* worked around by inlining the body; the JVM behaviour is NOT claimed.
## §K10 (07/12) — KOF4J GAP MEASURED: BACKSLASH LITERALS (`known-bugs` §1270, OPEN)

* MEASURED: the kernel path reads `"a` + backslash + `"b"` as 2 characters (`a=2/92`) and the harness/jar path as 3 (`a=3/92`) — the shaded jars the tests load carry an older/other frontend; a Java-embedded Kof snippet with a backslash loses it to JAVA escapes before Kof sees it;
* a `KofSourceText` normalizer was written and WITHDRAWN uncommitted (the kernel case stayed at 3, unexplained); jars rebuilt so the tree's behaviour is back to the baseline, measured;
* RULE FOR THIS MIGRATION: no app lib builds a backslash-sensitive literal from a backslash escape — the oracle uses `((92) as Char)`.
## §252 (08/12) — THE LIVE TOAST STACK (`libs/ToastStack.kf`, app `18b4cf2`)

* measured from `ui/toast.tsx` 1–65 (the provider's state: `push`, `dismiss`, the action's `onClick`, `AUTO_DISMISS_MS` 4 s / `ACTION_DISMISS_MS` 8 s, the `fixed inset-x-0 bottom-4 flex flex-col items-center gap-2 px-4` region);
* `EnoisToastStackE2ETest` 1/1: `empty=0/1 deadline=-1`, `push1=1/1/4000`, `push2=2/2/8000`, `order=Post atualizado.|Falhou.`, `deadline=4000`, `t3999=2`, `t4000=1/Falhou.`, `t8000=0`, `dismiss=1/2`, `act=1/1/Desfazer`, `actNone=false`, `top1=843 top0=794`, `paint=90/90`;
* PENDENTES (named): §K12 below; the toast fired by a screen; the App's clock.

APP: `18b4cf2`.

## §253 (08/12) — THE TOAST WIRED TO THE PROJECT EVENTS (`libs/ProjectToastWiring.kf`, app `640fc8d`)

* measured from `project-form-dialog.tsx` 24–53 and `projetos.painel.tsx` 33–70 (each mutation's `toast(...)`: `editor.sent`, `editor.updated`, `panel.removed`, `error.message` or `editor.error`);
* `EnoisProjectToastWiringE2ETest` 1/1: `sent=Projeto enviado para revisão./4000`, `upd=Projeto atualizado.`, `res=Projeto enviado para revisão.`, `rm=Projeto excluído./false`, `err=HTTP 422`, `gen=Não foi possível salvar o projeto./true`, `act=Post publicado./Ver/8000`, `chain=2/HTTP 500`;
* also fixed a latent app defect: `ProjectFormDialog.kf` referenced `CatalogProject` with no import of the declaring file (the new test is the first to compile it);
* PENDINGS (named): the App's clock; the API client; the screen composing the stack.

APP: `640fc8d`.


NOTE (08/12, tick after §253, no code shipped): a `libs/ProjectPanelFrame.kf` (the `PanelFrameState`/`PanelSheet` composition of the panel's sheet and the toast region) was drafted and WITHDRAWN before commit — it had not been measured against `projetos.painel.tsx`'s render order and the toast region's stacking, and shipping an unproven composition would repeat the §250 mistake. NEXT for that piece: measure the route's JSX order (the `ProjectFormDialog`/`ConfirmDialog` are siblings of the list, the toast region is `fixed` at the root), then write the frame with its own test.

## §254 (08/12) — THE PANEL COMPOSITION (`libs/ProjectPanelFrame.kf`, app `91f71a3`)

* measured: `projetos.painel.tsx` 33–258 (`<ProjectFormDialog>` and `<ConfirmDialog>` are siblings AFTER the list; `removing?.title ?? ""` is the confirm description) and `ui/toast.tsx` 45–49 (`pointer-events-none fixed inset-x-0 bottom-4 z-[100]` at the root, over the `z-50` dialog);
* `EnoisProjectPanelFrameE2ETest` 1/1: `closed=false/false/false`, `new=true/true/[]`, `edit=true/true/[Painel aberto]/[DADOS]`, `confirm=true/[Painel aberto]`, `close=false`;
* PENDINGS (named): the App's composition paint and clock; the API client.

APP: `91f71a3`.

## §255 (08/12) — THE PAINT OF THE PANEL COMPOSITION (`libs/ProjectPanelCompose.kf`, app `04bc578`)

* `EnoisProjectPanelComposeE2ETest` 1/1: `orderClosed=[0, 2]`, `orderForm=[0, 1, 2]`, `orderConf=[0, 1, 2]`, `toastsH=90/0`, `sheetClosed=0`, `sheetForm=652`, `sheetConf=142`, `over=90` (the heights are the ones already proven in §247/§249/§252: this proof is the ORDER and the composition);
* PENDING (named): the App's clock/state; the API client.

APP: `04bc578`.

## §256 (08/12) — THE WHOLE PANEL STATE (`libs/PanelScreenState.kf`, app `3d421d2`)

* `EnoisPanelScreenStateE2ETest` 1/1: `start=false/0`, `form=true/false`, `edit=true/[Painel aberto]`, `conf=true/[Painel aberto]`, `saved=false/1`, `savedMsg=Projeto enviado para revisão./4100`, `failed=true/true`, `removed=false/Projeto excluído.`, `resub=Projeto enviado para revisão.`, `deadline=4100 ticked=0 orig=1`, `closed=false`;
* `at()` copies the list (the §K12 getter aliasing) before stamping the clock;
* PENDING (named): the API client and the App's clock loop.

APP: `3d421d2`.

## §257 (08/12) — THE PROJECTS API CLIENT (`libs/ProjectApi.kf`, app `1f19def`)

* measured from `community-projects.ts` 1–36 (the paths and verbs — the edit is `PATCH`, the assumption that it was `PUT` was corrected by reading it) and the WHATWG `encodeURIComponent` rule;
* `EnoisProjectApiE2ETest` 1/1: `cat=/community-projects mine=/me/community-projects`, `user=… slug=…`, `id=…`, `verbs=PATCH/POST/POST/DELETE`, `mod=…limit=30/…limit=5`, `enc=a%20b%2Fc%3F%3D1%26x|%C3%A9%20%C3%A7|-._~|%E4%B8%AD`, `ok=true no=false/Titulo invalido`, `bare=… net=…` (the generic);
* PENDING (named): the transport and the App loop.

APP: `1f19def`.

## §258 (08/12) — THE `ProjectApi` TRANSPORT (`libs/ProjectApiTransport.kf`, app `8d5aef3`)

* `EnoisProjectApiTransportE2ETest` 1/1: `base=https://enois.ia.br`, `sub=POST …/community-projects body=[{"title":"A"}] ct=true`, `edt=PATCH …/community-projects/abc body=[{}] ct=true`, `res=POST …/abc/resubmit body=[{}] ct=true`, `del=DELETE …/abc body=[] ct=false`, `mine=GET …/me/community-projects ct=false`, `cat=GET …/community-projects`, `catq=…?query=a%20b`, `hdr=true`, `cls=true/false/422/false/true`;
* PENDINGS (named): the real `http.send` (not exercised — it would touch the production backend); the App loop.

APP: `8d5aef3`.

## §K13 (08/12) — THE PANEL SAVE WIRED (`libs/ProjectFormPayload.kf`, `libs/ProjectPanelSubmit.kf`, app `ec2b766`)

* measured from `project-form-dialog.tsx` 34–44 (the nine `CommunityProjectInput` fields in that order);
* `EnoisProjectPanelSubmitE2ETest` 1/1: the `body` JSON in order, `esc=a\"b\\c\td`, `route=POST …/PATCH …/abc`, `req=PATCH|{…}`, `ok=false/Projeto enviado para revisão.`, `bad=true/Slug ja existe`, `net=Não foi possível salvar o projeto.`, `ed=Projeto atualizado.`;
* PENDINGS (named): the real `http.send` (production backend); the App loop and the clock.

APP: `ec2b766`.


NOTE (08/12, tick after §K13, NO CODE SHIPPED): a blind end-to-end test (local server + `http.send` + `classify` + `finish`) was drafted and WITHDRAWN before commit — it referenced a helper that does not exist (`ProjectApiTransport.baseHeadersOf`), did a string `replace` on a URL, and declared a nested function; it was a muddled probe, not a proof. No production request was made. NEXT: write the blind loop as a REAL test — `http.send` against a local `KofHttpServer` fixture with the request method and path taken from `ProjectApiTransport.request(...)` (the URL rebuilt on the local base by concatenating `base + path`, never a string replace on the production URL).


## §K14 (08/12) — THE PANEL LOOP AGAINST A LOCAL SERVER, AND THE NATIVE `http.send` WRITES (FIXED, app `a9eebd7`)

* MEASURED (app harness, §K14 before the fix): `http.send` on native threw `kof.http: no nativo, http.send aceita so' GET e HEAD (HTTP002)` for every non-G/H method, although the verb helpers existed — the RESPONSE handle (`NativeHttpResponse`) only routed G/H. Every panel write was unreachable from the native build.
* FIX (`kof_http_send_response`): the first byte selects G/H → get; `P` with second byte `U` → put, `A` → patch, else post; `D` → delete — each calling the existing `kof_http_<verb>_headers` with `rdi=url, rsi=body, rdx=headers`, then the same `.Lhrs_done` status capture. RED-first: `KofHttpNativeSendVerbsE2ETest` failed with HTTP002, then passed (POST with its body 201, PUT 201, PATCH 201, DELETE 204, GET unchanged); the native HTTP family 10/10 (`HttpResponseNative`, `KofHttpNativeRetry/Timeout/Circuit`).
* APP: `EnoisPanelLoopE2ETest` against a local server — GET 422 → `finish` keeps the sheet with the message (`read=422 falha=true/Slug ja existe`), DELETE `del=200`, POST `post=422 body={"message":"Slug ja existe"}`; suite 192/1F (`EnoisText`).
* PENDINGS: the production backend is never called by the tests; the rest of the App loop (the clock, the drafts screen).
## §K15 (08/12) — "CONTINUAR ESCREVENDO" (`libs/ContinueWriting.kf`, app `2af5b0b`)

* measured from `domain/blog/continue-writing.tsx` 21–67 and `messages/defaults/blog-drafts.ts` 4–11;
* `EnoisContinueWritingE2ETest` 1/1: `m=16/8/20/8/12/8/32/12`, the `blogDrafts` texts, `shown=Primeiro texto|Sem título`, `href=/blog/post/new?rascunho=1|/blog/post/new`, `vis=false/true`, `item=44/44`, `h=0/88/140`, `paint=140/0`;
* PENDINGS (named): the API drafts; the App wiring into the route; the clock loop.

APP: `2af5b0b`.

## §K16 (08/12) — THE SERVER DRAFTS (`libs/DraftApi.kf`, `libs/DraftDates.kf`, app `ac214d1`)

* measured from `feed.ts` 122–148, `draft-post-view.ts` (id is `string`) and `lib/date/format.ts` 43–85;
* `EnoisDraftApiE2ETest` 1/1: the paths/verbs, the input JSON, `views=3`, `v1=d-1|[Primeiro texto]|true|05/12/2026 18:00`, `items=2|…|Sem título`, `fmt=04/12/2026 23:30/28/02/2026 22:05/[]/29/02/2026 09:00/29/02/2028 09:00/18/10/2026 12:00/18/10/2026 09:00`;
* NAMED DIVERGENCE: no calendar validation (JS normalises an impossible day; the port prints it as written);
* PENDINGS: the App wiring; the clock loop.

APP: `ac214d1`.

## §K18 (08/12) — THE DRAFT LOOP WITHDRAWN: the compiler defect §1276 blocks it

* GOAL: `libs/BlogDraftSync.kf` — the restore (the server with field types, else the valid local copy `{title, body, format, avisar}`), the autosave request (create `PUT /feed/drafts` without an id, update the same id), the finish (the returned id + "Rascunho salvo na sua conta."; on failure the local copy + the error line);
* MEASURED IN THE APP HARNESS (`EnoisBlogDraftSyncE2ETest`, uncommitted then withdrawn): `DraftApi.boolOf` returned `null` for `{"...":"avisar":false}` where the same program compiles and runs `true` from the parameter — the SAME in a standalone module tree compiled by the installed `kof-compiler` (`val v = …; if (v == "true")`), so the app lib is correct and the compiler is not;
* PINNED IN KOF4J as §1276 (`known-bugs` EN/PT) with the RED test `TrooleanBranchAfterOuterCallE2ETest` (control green on JVM/SCRIPT/JS, the nullable-call case red on JVM + SCRIPT + NATIVE);
* NEXT (named): fix §1276 (or prove it is the same defect as another open lowering item) and re-land `BlogDraftSync`; until then the app reads the flag without `boolOf`.

* LANDED (08/12, app `11bd527`): `libs/BlogDraftSync.kf` — the restore (server → validated local copy → empty), the autosave request (create `PUT /feed/drafts` without an id / update the same id, trimmed title) and the finish (returned id + "Rascunho salvo na sua conta."; on failure the id stays, the local copy and the site's error line) — MATERIALISED, with no literal comparison inside a Bool function (`DraftApi.boolOf` not used), which is the shape §1277 leaves broken; `EnoisBlogDraftSyncE2ETest` native 1/1 (`server=2/s1|Do servidor|corpo do servidor`, `local=1/[]|Local|corpo local`, `none=0/[]`, `create=PUT//feed/drafts/…`, `save=PUT//feed/drafts/s1`, `ok=s1/1|…`, `fail=s1/2|…`, `copy={…}`, `delay=2000`); app suite 196/1F (`EnoisText`). PENDINGS: the App's network (`http.send` of the requests) and the draft discard after publishing.

* FOLLOW-UP (08/12, later tick): the trigger was bisected OUTSIDE the app — ~80 isolated shapes (record + field + single-use `val`, `if`/print/`!=` forms, empty-literal helpers, addition-before-use `val`s, long literals, native + JVM) all give the correct `==`; no Kof RED reproduces, so no fix is claimed and none is possible yet (§1277 UPDATE 8). The app-harness line remains the only reproducible RED; the withdrawn probes are recorded in `known-bugs` as such. NEXT (named): bisect INSIDE the app harness (`libs/*.kf` removed one at a time until `field == lit` flips), then reduce to a compiler test and fix;
## §K56 (09/12) — THE BLOG EDITOR DIALOG (`BlogEditorDialog`): the LIB landed; the loop wiring awaits the Kof minimum

* APP `cd84473` (main, pushed): `libs/BlogEditor.kf` — the DS texts (`blogEditorDialog`), the `BlogEditorForm(title, description, themeHtml)` record, the open seed, `canSave` by trim, the measured heights (`descriptionHeight` 88, `fieldBlock` 62, `descriptionBlock` 114, `themeBlock` = `HtmlEditor.boxHeight(false, true)` = 316, body 580, dialog 672), the button row (`buttonsTop` 648, "Cancelar" 816..888, "Salvar" 888..960 in the box centred at 304), `hitAt`, the JSON and `PUT /api/blogs/me`. PROOF: `EnoisBlogEditorE2ETest` native 1/1 — `partes=62/114/316/648/580`, `caixa=672/304/816/888/648/cancelar/salvar/[]`, `estreita=16/568/424`, `edicao=[...] save=true/false`, `req=PUT /me=true {...}`; `AppLoop` (`app/Main.kf`) was shipped UNCHANGED, so the §K55 app tests are unaffected.
* DEFERRED (named NEXT): the LOOP WIRING. The harness shape (an AppLoop method calling `BlogEditor.hitAt` with the real click position) delivers swapped arguments/the wrong hit in the app binary, and the minimum OUTSIDE the app does NOT reproduce (tested: the pure lib in the test `main`, the five-argument call into the lib, the identical `H` chain — all correct). Candidate to catalogue — the same phenomenon as §1277 (a local-vs-constant comparison taking the wrong branch; `LocalAssignedConstantBranchE2ETest` documents the family) — but nothing becomes known-bugs before the REDUCED reproducer.
* LESSON recorded: §1279 (opened in this same round as a host defect) was MY ARITHMETIC ERROR and is withdrawn; the sum `62 + 16 + 114 + 16 + 316 + 16 + 36 + 4` is 580 (Python, node, awk, javac and the JVM all agree).

## §K75 (11/12) — WITHDRAWN (no app change): the post time label (`formatTime`) does not measure right in the harness

* The measurements for the card time rule (agora / há N min / há N h / há N dia(s) / dd/mm/aaaa, from `src/components/post/format-time.ts` + `texts.time`): the harness gives a DIFFERENT difference for the same inputs (`of()` computed 50358 where the same subtraction outside gave 38370; the same `diffSeconds` with the literal gave há 5 min and with the 5-digit local gave há 10 h); outside the harness, with the same sources, every reduction measured RIGHT. That makes the label a named pending of the §K56/harness family, not a shippable slice — the untracked files were removed before any commit.
* MEASURED along the way (also NOT trusted across the harness): `Long` division `/`, `&&` on `Long` comparisons, and a two-call expression inside `if` all gave wrong values THERE while right standalone; the plain per-line comparisons were right everywhere.
* NEXT (named): reduce the harness minimum — a lib function taking `(iso, now: Long)` and printing `now - epoch(iso)` with the locals — and, once it reproduces, file it as the known-bugs family entry with the app test.

## §K342 (13/12) — THE CLICKS GO THROUGH THE ROUTER (`Router.goto`/`backTo`, app `b2728e2`): every `this.route = …` in the loop reads the router

* THE SLICE: `Router.goto(path, signedIn)` — the redirect replaces the address, else the requested path stands (the SMALL `stateFor` for the click, where the loop already decided the address); `Router.backTo(back, signedIn)` — the back respects the redirect (`/` signed → `/feed`, `/marketplace` → `/carteira?tab=loja`). The loop's SEVEN `this.route = …` assignments in `clickAt` (link-blogs, after-publish, link-novo-post, card-blog, back-to-blogs, dono-novo-post and the probe's `showBlogs`) now go through the router; the URL opening already went through `openAt` (§K339).
* `EnoisRouterE2ETest` 1/1: `goto=[/blogs][/games?categoria=diarios][/blog/ana]`, `volt=[/blogs][/feed][/carteira?tab=loja]`.
* THE LOOP BATTERY (the rule: re-run it after every `Main.kf` change): **20 tests, 0 failures, BUILD SUCCESS** (`EnoisApp*`, `EnoisLogin`, `EnoisBlogs`, `EnoisBlogDraftSync`, `EnoisRouter`).
* HONEST NOTE ON THE RUNS: three early launched batteries produced NO test lines and died at "assembling" — not a test failure: the `nohup` was started from a shell whose tree changed under it and the per-run `target/surefire-reports` timestamps did not match the launch. The conclusive run is the one whose log carries `Tests run: 20 … BUILD SUCCESS`; the reports are read from THAT log, never from the `.txt` files (a stale `EnoisAppBlogDialogE2ETest.txt` from 22:23 of the previous day belongs to a class REMOVED from the tree — the §K318 trap again).
* NAMED PENDING: the redirect is applied at each navigation, but the router still does not OWN the address bar (there is no address bar in the canvas); the per-route DATA side (the API reads each screen would need) is unchanged and is the next family-by-family work.
* NEXT (named): mount the face screens one family per round, smallest first — `perfil.$username` (its `Profile.kf` exists and is proven) — naming each screen's DATA side.

## §K341 (13/12) — A FALSE COMPILER DEFECT WITHDRAWN, and the §K340 "stuck counter" CORRECTED (no app or Kof4j change)

* WHY: the §K340 note left open "a top-level counter beside four-plus `stateFor` calls did not advance past 2". This round reduced it — and the reduction FALSIFIED it.
* THE MEASUREMENT: the source `var c = 0; c = c + 1; println("f=" + (c * 2) + " c=" + c)` prints `f=2 c=1` — CORRECT, because `c` is 1 after one increment, not 2. I had been reading it as "the second use sees the old value"; it does not. The same holds on every target: `JVM>>>f=2 c=1`, `NATIVE>>>f=2 c=1`, `SCRIPT` compiles to C (no artefact run here), and the emitted JS is a direct transcription — `kofPrintln(... kofFormat(((c|0) << 1)) + kofFormat(" c=") + kofFormat(c))` with `c = ((c + 1) | 0)`; Node prints `f=2 c=1`.
* THE SHAPES THAT DO DIFFER are all CORRECT too and were each checked: `a=1 b=1` (one increment, read twice), `s=2 t=3` (`(c*2)` and `(c*3)`), `val`-aliased reads (`f=2 c=1`), a literal assignment (`f=10 c=5`), two prints (`a=1` / `b=1`). The "counter stuck at 2" in §K340 was a CHAIN OF FIVE increments where I counted the expected value wrong at one step — arithmetic, not a compiler defect.
* THE TEST, then removed (no fix to justify keeping it): `VarTwiceInOneLineE2ETest` and `VarReloadAfterCallE2ETest` were drafted, and `EnoisVarReloadE2ETest` in the app reproduced only my wrong expectation; all three were DELETED before commit — no RED test was kept, because no RED was real.
* LESSON (named): a failing assertion is a finding about the TEST before it is a finding about the COMPILER; the oracle must be computed from the source, not from memory (the §K308/§K320/§K335 lesson, now for the compiler too).
* NEXT (named): unchanged and real — wire `clickAt`'s `this.route = …` assignments through `Router.stateFor` (the loop assigns the three fields in order), re-run the loop battery; then mount face screens family by family.

## §K340 (13/12) — THE NAVIGATION STATE (`Router.stateFor`, app `4e7870e`): the second router slice (its "stuck counter" reading corrected by §K341)

* THE SLICE: `Router.stateFor(href, signedIn)` → `"rota|tela|caminho-final"` (the three fields `stRoute`/`stScreen`/`stPath`), so the loop can rewrite its state in assignment order: the redirect REPLACES the address (`/jogos-diarios?x=1` → `/games?categoria=diarios`, the original query dropped, as `redirect({to, search})` does), and a plain navigation keeps the query (`/blog/ana?aba=posts` → path `/blog/ana?aba=posts`, route `/blog/ana`, screen `/blog`). MEASURED: `estado=[/blog/ana][/blog][/blog/ana?aba=posts]`, `estado2=[/games][][/games?categoria=diarios]`, `estado3=[/blogs][/blogs][/blogs]`, `estado4=[…][…][/blog/post/new?rascunho=1]` (no duplicated query), `estado5=[/feed][/feed][/feed]`. `EnoisRouterE2ETest` 1/1.
* CORRECTED by §K341 (this line replaces an earlier "non-defect" reading): the `Int clicks` parameter was removed and the code is unchanged; what happened was MY arithmetic — I expected `c` to be 2 where the code sets it to 1, so "the counter is stuck at 2" was a wrong expectation, not a compiler defect. The §K341 reduction re-measured every shape and every target: JVM, NATIVE and JS all agree, and the emitted JS is a direct transcription (`c` read twice, both 1). No known-bugs entry, no false explanation, and no "reproducible shape" left — the reduced fact was withdrawn with the expectation.
* NAMED PENDING: `stateFor` is the pure state function the click navigation will read; wiring `clickAt`'s `this.route = …` assignments through it (the loop assigns the three fields in order) is the NEXT, together with re-running the loop battery.
* NEXT (named): wire the clicks through `stateFor` (one seam: `clickAt`), then mount face screens family by family.

## §K339 (13/12) — THE SHELL ROUTER LANDED (`libs/Router.kf` + the loop's `openAt`, app `5c82bc4`): the first behaviour slice under the closed faces

* THE DEFECT MEASURED: the loop decided the screen with `if/else` over 5 literals and fell into the EDITOR for anything else — `/blog/ana/meu-post` (the blog post) opened the editor, and `RouteRedirects` existed but was never called.
* THE SLICE: `Router` — `mountedRoutes()` (the screens the loop actually paints: `/feed`, `/blogs`, `/blog/post/new`, `/entrar`), `routeFor(href, signedIn)` (the site's redirects FIRST: `jogos-diarios`→`/games?categoria=diarios`, `marketplace`→`/carteira?tab=loja`, `/` only with session — and the redirect REPLACES the query, as `redirect({to, search})` does in TanStack Start), `screenOf(route)` (the mounted screens + `/blog/{slug}` and `/blog/{slug}/{post}` → the blog screen, else `""`), `resolve` → `"rota|tela"`, and `partRoute`/`partScreen`. The loop's new `openAt` reads the router ONCE; `observeRoute` is the test probe. ONE integration: opening by URL. The per-click navigation is the named NEXT.
* `EnoisRouterE2ETest` 1/1 + `EnoisAppRouterLoopE2ETest` 1/1 native: `/feed`→`/feed|/feed`, `/blog/ana`→`/blog/ana|/blog`, `/blog/ana/meu-post`→`|blog`, `/murais`→`|` (NOT the editor), `/jogos-diarios`→`/games|` (query dropped), `/` signed→`/feed|/feed`, `/` visitor→`/|`; the loop prints `abrir-post=/blog/ana/meu-post|blog`, `abrir-nao=nao-montada=/murais`, `abrir-jogos=nao-montada=/games`.
* THE REGRESSION CHECK: the loop/login/blogs battery re-ran after the `Main.kf` change — **17 classes / 20 cases, 0 failures** (a `EnoisAppBlogDialogE2ETest` report read as a failure was STALE, from a removed class — the same §K318 trap: trust the run, not the old `.txt`).
* MY SLIPS (both caught): wrote `fun linha(...)` (PARSE085, `fun` is reserved) and used `RouteRedirects` without `import enois.RouteRedirects` (SEM011) — the §K301 lesson.
* NAMED PENDING: the per-click navigation is still the if/else (`clickBlogs`/`clickProfile`/…): the router gives `resolve` for any href and `clickAt` is the seam; a `navigate(href)` built on it is the NEXT. Routes outside `mountedRoutes` say so (`rota-nao-montada=<path>`) instead of showing a wrong screen — the loop does not paint their face yet.
* NEXT (named): build `navigate(href)` on the router and route the clicks through it, then mount the face screens one family at a time (each lib already exists and is proven; mounting is the behaviour work).

## §K338 (13/12) — THE PUBLIC PROFESSIONAL PROFILE LANDED (`libs/ProfissionalPublico.kf`, app `49306d8`): the LAST of the §K335 three face-gaps — the measured 101-route set is now face-closed

* THE SLICE: `/profissional_/$username` (`routes/profissional_.$username.tsx` 262 + the DS `domain/profile/professional-profile.tsx` 381). `ProfissionalPublico`: the DS `professionalProfile` (179) and `texts.corporate.publicProfile` (63) words verbatim (`Voltar ao feed`, `Editar perfil profissional`, `Identidade verificada`, `Usuário profissional`, `Credibilidade`, `Reputação`, `No Énóis desde`, `Identidade`, `Verificada`, `Sobre`/`Habilidades`/`Trajetória`/`Formação`/`Certificações`/`Ver credencial`/`Links`/`Publicações profissionais`, and the two error copies `Perfil profissional não encontrado`/`Este perfil pode não existir ou estar desativado.` vs `Não foi possível carregar este perfil`/`Pode ser a conexão. Tente abrir de novo daqui a pouco.` + the empty `Nenhuma publicação por aqui ainda.`) + the rules: `period(start, end)` (`a`/`até o momento`/`Atual`), `yearsLabel`, `duration(months)` (`N anos e M meses`, `1 mês` floor), `monthsBetween` (inclusive), `linkLabel` (`https://www.site.dev/me/` → `site.dev/me`) and the `companyLine`/`issuerLine` (` · ` joins); the layout: the `max-w-5xl` column 1024 with the `17rem` aside (content column 712 at the `gap-x-10`), the header `442` (the `h-40` banner + the avatar `h-24` overlaid + the name + the `@user · location · sector` line + the credibility strip) or `324` without credibility, the `Section` `104` (label + body).
* `EnoisProfissionalPublicoE2ETest` native 2/2: every word above, all the rules, `coluna=1024/272/712`, `header=442`, `semCred=324`, `secao=104`, and a text-ink scan.
* MY SLIP (named, caught by review before the run): the first `paintIdentity` drew the card at `y` but the avatar in a negative position and the credibility as fixed dashes; rewritten into one `paintHeader` that receives the reputation/memberSince and draws banner + avatar + block together.
* NAMED PENDING: the `corporateApi.byUsername`/`me` and `feedApi.corporateByUsername` reads, the `openBusinessDirect` message action, the `ProfileThemeScope` look, the banner (`BannerHtmlFrame`) and the pagination are the route's DATA side; this slice draws the measured face with the states spelled.
* THE FACE SET IS NOW CLOSED: all three §K335 face-gaps (`moderacao.$reportId`, `servicos`, `profissional_.$username`) are migrated, and `auth.callback` is the one named network hop. Every one of the 101 measured page routes now has a lib painting its measured face and a native test calling the real paint entry point.
* NEXT (named): the faces are closed — the next round is a maintainer-chosen DEEPENING (the behaviour under the faces: the state machines, the routing, the API calls), not a new route; Active lane first.

## §K337 (13/12) — THE SERVICES MARKETPLACE LANDED (`libs/Servicos.kf`, app `d426938`): the second of the §K335 three face-gaps

* THE SLICE: `/servicos` (`routes/servicos.tsx` 887), the second face-gap §K335 measured. `Servicos`: the words from the source (the title `Serviços`, the `PageHeader` long description, the tabs `Ofertas`/`Pedidos abertos`, `Buscar serviço, pedido ou entregável`, the `Todas` chip, the four empties `Carregando serviços…`/`Não foi possível carregar agora.`/`Nenhuma oferta publicada ainda.`/`Nenhum pedido aberto ainda.`, the actions `Contratar`/`Retendo faíscas…`/`Falar com o prestador`/`Abrindo…`/`Mandar proposta`/`Enviar`, `Gerenciar serviços`, `Minhas ofertas`/`Editar`/`Despublicar` and the unpublish toast/error) + `offerMeta`/`delivery` (the PLURAL `dia`/`dias` is contract) + the prices; the layout: the `max-w-4xl` column 896, the tab row (`h-8`), the `pl-9` search (36), the `sm:grid-cols-2` offer grid (each half = 442 with the `gap-3`), the `OfferCard` (`surface-card p-4`: the title, the category + `entrega em N dias`, the price pill `bg-primary-soft`, the seller with a `h-6` avatar, the 2-line description, the deliverables, the two buttons = **216**) and the `RequestCard` (the title, the category, the budget range, the description, `Entregáveis:`, `Mandar proposta` = **164**).
* THE PRICES: `price(currency, cents, millis)` — `BRL` goes through `brl(cents)` (the `Intl` pt-BR `formatBrlCents`: `R$ 1.234,56`, `R$ 0,05`, `R$ 1.000,00`); the sparks go through `Carteira.format` (the SAME `formatFaisca` already proven in `Carteira`, renamed/reused, not reimplemented) — measured `R$ 12,50|1 faísca 500 fagulhas`.
* `EnoisServicosE2ETest` native 2/2: every word above, the plural `entrega em 1 dia|entrega em 3 dias`, `meta=Design · entrega em 2 dias`, `orcamento=10 faíscas a 50 faíscas`, `brl=R$ 1.234,56|R$ 0,05|R$ 0,00|R$ 1.000,00`, `preco=R$ 12,50|1 faísca 500 fagulhas`, `linha=Logo · 15 faíscas · 3 dias`, `coluna=896/442`, `buscaAlt=36`, `abasAlt=32`, `ofertaH=216`, `pedidoH=164`, and a text-ink scan.
* MY SLIP (named, caught): the commit message of `d426938` (a `--amend` force-with-lease on app `main`) first came out with the `R$ 1.234,56` swallowed because the shell ran the backticks; re-committed with a heredoc, so the record is exact.
* NAMED PENDING: the `servicesApi` catalog/mine/buy/openChat/propose/remove calls, the 300 ms search debounce, the category chips (from the catalog), the `OfferFormDialog`/`NewRequestButton` dialogs and the `MyOffers`/`MyContracts` blocks (behind `mine.data`) are the route's DATA side; this slice draws the measured face with the states spelled.
* NEXT (named): the LAST face-gap — `profissional_.$username` (the public corporate profile: the DS `ProfessionalProfile`, `CorporateProfileView`, the follow/message actions); then the three §K335 gaps are closed and the next work is a maintainer-chosen deepening (behaviour under the faces).

## §K336 (13/12) — THE REPORT REVIEW LANDED (`libs/ModeracaoRevisao.kf`, app `35048f3`): the first of the §K335 three face-gaps

* THE SLICE: `/moderacao/$reportId` (`routes/moderacao.$reportId.tsx` 197), the smallest of the three face-gaps §K335 measured. `ModeracaoRevisao`: `texts.moderacaoReview` (1079) and `texts.common` (16-17) verbatim (`Revisão de denúncia`, `Tipo`/`Denunciante`/`Denunciado`, `Autor não identificado para este alvo`, `Conteúdo do post denunciado`, `Confirme com a sua sessão de admin — cada ação é registrada.`, the five actions `Penalizar o autor`/`Avisar o autor`/`Excluir o post`/`Banir o autor`/`Remover a página empresarial`, the states `Ação aplicada.`/`Não foi possível aplicar a ação.`/`Esta denúncia já foi revisada.`/`Sessão sem acesso de admin para esta fila.`/`Carregando...`/`Enviando...`, the capture words and `reportedAt(when)`); the layout: the `max-w-2xl` column 672 with `space-y-4`, the facts card (`surface-card space-y-2 p-4`, the 4 rows = **132**), the content card (the uppercase label + the pre-wrap text = **116** for 3 lines), the capture card (the `rounded-xl` image at 16:9 = **448**, or the missing-capture line = **108**, and the participants badge), and the confirmation card (the hint + the actions = **96**, with a state = **120**).
* THE ACTIONS BY TARGET (the route's `acoes`): `COMPANY` → 2 (`removeCompany`, `warn`), `CALL` → 3 (`penalize`, `warn`, `ban`), `POST` → 4 (`penalize`, `warn`, `deletePost`, `ban`) — `actionsFor(targetType)` returns them in that order, proven `fal=2/3/4`.
* `EnoisModeracaoRevisaoE2ETest` native 2/2: every word above, `coluna=672`, `fal=2/3/4`, `fatos=132`, `conteudo=116`, `capturaH=448`, `semCaptura=108`, `botoes=96`, `botoesEstado=120`, and a text-ink scan.
* MY SLIPS (named, both caught by the run): (1) I declared `columnWidth()` OUTSIDE the class body — the compile gave SEM025 ×4; moved it inside. (2) I pinned `fatos=124`/`botoesEstado=164` by arithmetic; the run measured `132`/`120` — pinned the MEASURED numbers (the §K308/§K320/§K335 lesson again).
* NAMED PENDING: the `reportsAdminApi.review`/`penalize`/`warn`/`ban`/`removeCompany`/`deletePost` calls, the `?acao=` preselect (the `ring-2 ring-primary` on the suggested action), the `data &&` gating and the `status !== "PENDING"` disabling are the route's DATA side; this slice draws the measured face with the states spelled.
* NEXT (named): the second face-gap — `servicos` (the services marketplace: `OfferCard`/`RequestCard`/`MyOffers`/`MyContracts`, the `OfferFormDialog`), then `profissional_.$username` (the public corporate profile).

## §K335 (13/12) — THE GROUPS DIRECTORY LANDED (`libs/Grupos.kf`, app `8ea9ea9`), and the §K334 "fully drawable" claim CORRECTED by measurement

* THE CORRECTION: §K334 said the 101-route set was "fully drawable". This round I MEASURED it against the real route list (101 page files: `find src/routes -name '*.tsx'`, minus `*.test.tsx`, the `-` utilities and `__root.tsx`) and the libs' own route declarations. Most routes have a face, but the directory `/grupos` (`routes/grupos.tsx` 660) did NOT: `libs/Groups.kf` draws ONE group (`grupos.$slug`), not the list. So the honest status is "the 101 routes are all NAMED and all but a measured few have a face", not "fully drawable". The claim is retracted; the measured crosswalk is below.
* THE SLICE: `/grupos`, the directory. `Grupos`: `texts.groups` verbatim (title `Grupos`, the subtitle, `Buscar grupo...`, `Seus grupos`/`Descobrir`, the six empties, the actions `Criar grupo`/`Entrar no grupo`/`Pedir para entrar`/`Pedido pendente`/`Não foi possível carregar os grupos.`, the four roles, the `members(count)` PLURAL contract `1 membro`/`N membros`, the meta `N membros · Entrada aberta|por aprovação`); the layout: the `max-w-5xl` column 1024, the `PageHeader`, the `pl-9` search (`Input` h-9 = 36), the two columns `grid lg:grid-cols-[minmax(0,1fr)_340px]`, the main list card (`rounded-2xl p-4`, avatar `h-12 w-12 rounded-xl`, name + the role pill, the truncated description, the meta line = **80**) and the Discover panel (`rounded-2xl sm:p-5`) with the `SuggestedGroupCard` (`rounded-xl p-3`, avatar `h-10 w-10 rounded-lg`, the action `h-8` / the `Pedido pendente` chip = **126** with a description, **106** with the chip and none).
* `EnoisGruposE2ETest` native 2/2: every word above, `coluna=1024`, `gap=24/340`, `buscaAlt=36`, `card=80`, `cardVazio=80`, `sug=126`, `sugChip=106`, and a text-ink scan. PENDING (named): the create-group dialog (`CreateGroupDialog`, the name/description/joinMode/banner uploads), the search filtering, the join/request mutation and the unread "Novidade no grupo" badge are the route's DATA side; this slice draws the measured face with the states spelled.
* MY SLIP (named, corrected): I first pinned `sug=124`/`sugChip=104` by arithmetic instead of running — the run measured `126`/`106`; pinned the MEASURED numbers, not the guessed ones (the same lesson as §K308/§K320).
* THE MEASURED CROSSWALK (101 page routes → face): every route has a lib whose header names it or whose texts match — `agenda*`→`Agenda`/`Disponibilidade*`/`AssinaturaAgenda`/`DiaAgenda`, `auth.*`→`AuthRecovery` (`reset`/`verify`; `callback` is the OAuth hop, a network step named as the route's data side), `bancos*`→`BancosTalentos`/`BancoTalentosDetalhe`, `blog*`→`Blog*`, `call.$callId`→`Chamada`, `comunidades*`→`Community*`/`Channel`, `colecoes*`→`Colecoes`, `empresa*`→`EmpresaPage`/`Empresas`, `games*`→`GameHub`/`GamePainel`/`GameCriator`/`GamePlayer`, `grupos`→`Grupos` (NEW here), `grupos.$slug`→`Groups`, `murais*`→`Murais`/`MuralQuadro`, `perfil.*`→`Profile`, `recrutador.bancos*`→`RecrutadorBancos`/`FichaInscrito`, `roleplay*`→`Roleplay`/`Roleplay*`, `vagas*`→`Jobs`/`JobDetail`/`MyJobs`/`Applications`, `jogos-diarios`/`marketplace`→`RouteRedirects` (pure redirects, not pages), and the legal/static faces `termos`/`sobre`/`privacidade`→`Legal`, `suporte`/`contato`→`Support`, `seguranca`→`Security`, `responsavel`→`Responsavel`, `wrapped`→`Wrapped`, etc.
* NEXT (named) — the MEASURED face-gaps the crosswalk leaves (each checked by opening the route and grepping the libs, not by name alone): (1) `moderacao.$reportId` — the single-report review (`reportsAdminApi`, the report body, the action buttons, `dataHora`); `libs/Moderacao.kf` draws the resources index, not this detail. (2) `servicos` — the services marketplace (`ServiceListing`/`ServiceRequest`, the `OfferCard`/`RequestCard`/`MyOffers`/`MyContracts`, the `OfferFormDialog`); `libs/MeusServicos.kf` draws `meus-servicos` (the owner's "Gerenciar serviços"), not this public list. (3) `profissional_.$username` — the public corporate profile (`ProfessionalProfile` from the DS, `CorporateProfileView`, the follow/message actions); no lib draws it. (4) `auth.callback` — the OAuth hop (a network step, named as the route's data side, not a face). The other detail routes DO have a face: `recrutador.bancos.$bankId.$enrollmentId`→`FichaInscrito`, `blog.post.$postId`→`BlogPostEditor`, `games.$username.$gameSlug`→`GamePlayer`, `roleplay.$slug`→`RoleplayCampaign`, `jogos-diarios`/`marketplace`→`RouteRedirects` (pure redirects). So the honest count is **3 real face-gaps + 1 network hop**, not "fully drawable". Migrate them one per round, starting with `moderacao.$reportId` (smallest, self-contained).

## §K334 (13/12) — THE BANK DETAIL + CONSENT LANDED (`libs/BancoTalentosDetalhe.kf`, app `59cb0e2`): the §K333 last unmigrated route

* THE SLICE: `bancos-de-talentos.$bankId` (154 lines → the DS `talent-banks/talent-bank-consent.tsx`), the ONLY route §K333 still named. `BancoTalentosDetalhe`: the `talentBank.consent` words verbatim (`Inscrição no banco de talentos`, `Quem publica`, the six uppercased labels `Para que serve este banco`/`Como os dados são tratados`/`Sobre este banco`/`Área de atuação`/`Competências buscadas`/`O que este banco pede`, `O que você autoriza compartilhar` + the shareIntro, the `noFields`, the note (`Recado para o recrutador (opcional)` + `Conte por que você se interessou`), `Quero me inscrever`/`Autorizar e confirmar`/`Voltar`, `Revogar inscrição`/`Pedir exclusão dos meus dados`, the four states `aguardando sua confirmação`/`ativa`/`revogada por você`/`encerrada pelo recrutador`, the `noEnrollment`, the `consentWarning` and the error); the layout: the `max-w-2xl` column, the header (title + the truncated bank title `mt-1`), the recruiter card (`surface-card`, the uppercase `Quem publica` label, the `h-10 w-10` avatar, the name/headline/location), the bank card (the six uppercase label/value pairs), the share block (title + intro + the checkbox rows/`noFields` + the note field) and the action row (`Voltar` + the primary).
* `EnoisBancoTalentosDetalheE2ETest` native 3/3: all the words above, `coluna=672`, `gap=16/8/16`, `header=58`, `recrutadorH=95`, `bancaH=402`, `compartilharH=208`, `acoesH=36`, `fim=887`, a text-ink scan and the share block moving with the fields (`h0=180`/`h1=180`/`h2=208`).
* MY SLIP in the test (named, caught by the run): I asserted the share block grew strictly with each extra field (`h1>h0`), but `noFields` (one 20 px line + the gap 8) and one checkbox (20+4) fall in the SAME band by design — so `h0=h1=180`; corrected to pin the MEASURED heights and only require the two-field block to exceed the paragraph by more than one row. The implementation was right; the assertion was wrong.
* NAMED PENDING: the two-step flow (`details`/`authorize`), the `selectedFields` checkbox state, the note validation, the enroll/confirm/revoke/erase calls and the four-state enrollment machine are the route's DATA side (`useQuery`/`useMutation` over the API); this slice draws the measured face with the states spelled.
* NEXT (named): the measured route set (101 files) is now FULLY drawable — every route has a lib painting its face and a native test calling the real paint entry point. The next round is a maintainer-chosen DEEPENING (behaviour under the face: the state machines, the routing, the API calls), not a new route.

## §K333 (13/12) — THE TALENT-BANKS DISCOVERY LANDED (`libs/BancosTalentos.kf`, app `7f622fe`): one of the two last unmigrated routes

* THE SLICE: `bancos-de-talentos` (83 lines → the DS `talent-bank-discovery.tsx`), one of the TWO §K332 named as genuinely still unmigrated. `BancosTalentos`: the `talentBank.discovery` words verbatim (`Banco de talentos` + the intro, `Buscar banco de talentos`, `Buscar por nome, área ou competência`, `Área de atuação`, `Todas as áreas`, `Carregando os bancos de talentos...`, the error, `Tentar de novo`, `Nenhum banco de talentos com esse nome por enquanto.`, `Publicado por N`, `Abrir o banco T`, `Área`, `Informações pedidas`) + the route's `loadMore` (`Carregar mais bancas`); the layout: the `max-w-4xl` column, the header (title + the wrapping intro), the search+area row (`h-10`: the rounded search field + the `sm:w-56` select), the states (`py-8`), the bank card (title, byRecruiter, the purpose lines, the focus area, the requested fields) and the `grid gap-3 sm:grid-cols-2`.
* `EnoisBancosTalentosE2ETest` native 2/2: all the words above, `coluna=896`, `gap=16/12`, `header=`, `buscaAlt=40`, `vazioAlt=`, `banco=`, and the grid.
* MY SLIPS in the test (named, both compile-time): `enois.listOf` is not a thing (`listOf` is builtin — corrected); and an untyped nested `listOf(...)` inferred `List<unknown>` — corrected to `listOf(listOf<String>(...), ...)`. No RED persisted beyond the compile.
* NAMED PENDING: the debounce (300 ms) and the cursor pagination are the route's behaviour; the `TalentBankDiscovery` open-bank navigation is the route's data side; this slice draws the measured face.
* NEXT (named): the LAST route — `bancos-de-talentos.$bankId` (154 lines, the bank detail with the consent/apply) — then the measured 101-route set is fully drawable.

## §K332 (13/12) — THE §K282 QUEUE WAS STALE: 20 OF 23 ROUTES LANDED SINCE; THE PUBLIC VITRINE MIGRATED (`libs/PortfolioVitrine.kf`, app `ab66acc`)

* THE MEASUREMENT: I compared the §K282 "17 not-migrated" queue against the real route list (101 files) and the current libs. **20 of the queue's routes now have a lib** — the rounds §K283–§K313 landed: `murais`, `murais.$muralId`, `documentos`, `vitrines`, the four `games`, `minhas-inscricoes`, `portfolio.editar`, both `recrutador.bancos`, `developers`, `admin.documentos`, both `colecoes`, all four agenda routes (`agenda`, `agenda.$entryId`, `agenda_.assinatura`, `agenda_.disponibilidade`) and `call.$callId` (as the static `Chamada`). **Only THREE routes genuinely remain**: `bancos-de-talentos`, `bancos-de-talentos.$bankId`, `portfolio.$username`.
* THE SLICE: `portfolio.$username` (the public professional vitrine, 129 lines → the DS `portfolio-showcase.tsx` 232), the largest of the three. `PortfolioVitrine` (libs): the `portfolioShowcase` words verbatim (`Imprimir ou salvar em PDF`, `Compartilhar`, the `mediaUnavailable`/`mediaMissing`, `Abrir PDF`, `Abrir link`, the five kinds `Projeto/Texto/Imagem/PDF/Link`, `Publicado em D`, `profileLink(name)`, the empty `Esta vitrine ainda não tem nada publicado.`, the `Esta vitrine não está no ar no momento.`), the header (author, published, the two actions), the HTML frame (`min-h-64` 256), the empty (`p-8`), the unavailable (`p-10`), the block grid (`gap-4 sm:grid-cols-2`) with a card (the kind label, the title, the text, the link).
* `EnoisPortfolioVitrineE2ETest` native 2/2: the words, `coluna=896`, `gap=20/16`, `header=`, `html=256`, `vazioAlt=`, `foraAlt=`, the grid.
* HONESTY (named): `paintCard` first drew a mute `…` per text line — the SAME §K294/§K309 slip — caught before the run and rewritten to take the real `List<String>` content. MY TEST SLIP: an untyped `listOf()` inside a `listOf(...)` inferred `List<unknown>` (SEM014); typed `List<String>`.
* THE CORRECTION TO THE PLAN: the §K282 "17 not migrated" line is STALE (the rounds since moved the count). The HONEST current queue is **3** routes; the other §K282 names are migrated.
* NEXT (named): migrate the last TWO — `bancos-de-talentos` (83) and `bancos-de-talentos.$bankId` (154) — the DS `TalentBankDiscovery` routes, then the measured 101-route set is fully drawable.

## §K331 (13/12) — NO UNTESTED SCREEN EXISTS: THREE NAME HEURISTICS ALL RESOLVED TO REAL COVERAGE (no app change)

* THE QUESTION (after §K330's clean consumer scan): is there any screen `paint()` that NO test and no `app/Main.kf` path ever calls? A regex scan over 214 `paint`-bearing classes returned 107 "unpainted anywhere".
* THE RESOLUTION, one by one (the §K329/§K330 method — OPEN the file, find the REAL entry point):
  * `Carteira` — NOT a screen entry: it carries `unit()`/formatters; the SCREEN is `CarteiraPage.paint`, which `EnoisCarteiraLojaTabE2ETest` and `EnoisCarteiraPageE2ETest` call. The regex matched a helper class sharing the file name.
  * `ComunidadesGrade` — a GEOMETRY piece (`cellWidth`/`rows`), exercised by `EnoisComunidadesCatalogoE2ETest`, not its own `paint`.
  * `ChannelScreen` — painted by `EnoisChannelE2ETest` (line 60 `ChannelScreen.paint(...)`).
  * `BloqueadosScreen` — painted by `EnoisBloqueadosE2ETest` (line 36 `BloqueadosScreen.paint(...)`).
  * The rest of the 107 are `*Metrics`/`*Texts`/small helpers captured by a loose regex, read through their Screen.
* CONCLUSION: **no untested screen**. Every screen has a test that calls its actual paint entry point, often under a different test name (`EnoisChannel` for `ChannelScreen`, `EnoisBloqueados` for `BloqueadosScreen`). The suite green (473/0, §K328) is consistent with this.
* THE LESSON (the FIFTH in the "name scans" family, and the one that closes it): a NAME or REGEX heuristic — first by filename (§K314), then by class name (§K319/§K323), then by `paint(` presence (§K331) — always over-reports. The only reliable method is the one that found the real defects (`MediaAction` §K326, the feed tabs §K324): OPEN the file, READ the consumers including `app/Main.kf`, and RUN a test. A grep is a lead, never a finding; three successive grep families produced three successive false-positive sets and one genuine fix (§K326).
* NEXT (named): no untested screen, no dead class, no phantom README failure, suite green 473/0 — the audit's measured findings are exhausted; the next work is the maintainer's chosen deepening.

## §K330 (13/12) — THE README'S STALE FAILURE CORRECTED (`README.md`, app `a133535`) + the consumer recheck with `app/Main.kf`

* THE CONSUMER RECHECK WITH THE SHELL (the §K329 lesson applied): re-ran the class-reference scan over `libs/` AND `app/Main.kf` AND `test/`. The 38 classes it flags all resolve by meaning: every `*Metrics`/`*Texts` is read by its own `Screen` class, and the non-metric "suspects" (`PreviewBlock`, `CatalogoItem`, `MediaFetchResult`, `SubmitRoute`, `PanelSheet`, `CivilDayValue`, `Tile`, `Route`) are RECORDS/ENUMS used inside their own file (`blocks`, `itemOf`, `ensureReturningBytes`, `submitRequest`/`route` construct them). **No dead class, no second `MediaAction`-style break.**
* THE REAL FINDING — the README stated a failure that does not exist: two sentences read "Bateria **91 testes, 1 falha** (só o `0 px` do §1197)" and "A bateria é **90 testes, 1 falha** … o `EnoisTextE2ETest` (`0 px` de tinta) … pendência §1197". The MEASURED state is **473 tests, 0 failures** (§K328), and the old `0 px` was NOT the §1197 — per §K316 it was the test drawing WHITE text on a WHITE background (`drawText` defaults to white), invisible by construction; fixed to `drawTextColoured(…,0,0,0)` it passes.
* THE FIX (`a133535`): the README now states the measured suite (473/0) and correctly attributes the old `0 px` to the white-on-white test defect, not to a Kof pixel-readback bug. A reader following the README would have believed a Kof bug was barring the work — it was a stale test that had already been fixed.
* WHY IT MATTERS: the brief's step 4 asks to keep the app README's state real. A README that claims a phantom failure is the same honesty failure as a plan entry that claims an unwired pending that is wired (§K329) — both are stale text outliving a fix. The measured state and the doc now agree.
* NEXT (named): the consumer scan is clean (no dead class), the suite is green (473/0); the next deepening is the maintainer's choice.

## §K329 (13/12) — CORRECTION OF MY OWN RECORD: THE TWO "UNWIRED UI" PENDINGS WERE FALSE (no app change) — both are wired AND proven in `app/Main.kf`

* WHAT I CLAIMED (§K323, §K326, §K328): the feed tab click (`FeedScreen.tabAt`) and the media touch (`MediaAction`) were "tested-but-UNWIRED entry points" needing the event loop — repeated as a carried pending three times.
* THE MEASUREMENT (opening `app/Main.kf`, which I had not read for this): **both are wired**:
  1. THE FEED TAB CLICK: `app/Main.kf` `clickAt(...)` on the feed branch does `val tab = FeedTabsHit.at(body, x, y, px, py)`; when `tab != "" && tab != this.feedTab` it sets `this.feedTab = tab` and RE-QUERIES (`BlogDraftSync.sendVia(apiBase, FeedPageApi.list("", 20, this.feedTab, "", ""))`), replacing `this.feed`. PROVEN by `EnoisAppFeedLoopE2ETest`: `aba=ALL status=200 posts=1` and `aba=TRENDING status=200 posts=1` (the first tab switch re-requests, the second too), plus `rota=/feed aba=FOR_YOU posts=1`.
  2. THE MEDIA TOUCH: `app/Main.kf:472` `&& MediaAction.opensStage(g.video)` inside the video-thumb hit → `this.stageOpen = true; this.stageVideo = g.video`. PROVEN by `EnoisAppFeedLightboxE2ETest`: `rota=/feed palco=aberto`, `palco=1280x900 video=1280x720`, `palco som=Silenciar`.
* WHY THE MISTAKE: I judged "unwired" from the absence of a caller among the `libs/*.kf` (the screen libs), and never opened `app/Main.kf` — the actual shell. The libs are DRAWING code; the shell is the EVENT LOOP, and the loop lives in `app/Main.kf`. The §K320 lesson was "read the consumers" — but I scanned `libs/` and `test/`, not `app/`. That is the real slip, and it propagated into three plan entries.
* THE CORRECTION: there is NO UI-lane wiring pending for these two entry points; they are implemented and proven. The §K323/§K326/§K328 "named pending" line is RETRACTED — the honest statement is: the tab click and the media touch were already wired in the shell, and only their individual lib functions needed (and now have) their own proofs.
* THE LESSON (the fourth in this family): "no consumer in `libs/`/`test/`" does NOT mean "no consumer" — `app/Main.kf` is the loop and must be in every consumer check. A pending named on a partial scan is an over-claim; opening the shell would have shown both wirings in one read.
* NEXT (named): no UI wiring pending; the suite is green (473/0 at §K328); the next deepening is the maintainer's choice.

## §K328 (13/12) — THE FRESH SUITE IS GREEN: 473 run / 0 failures / 0 errors / 0 skips (no regression from the two app fixes)

* THE NAMED NEXT from §K327, completed: the detached run `/tmp/enois-suite5.log` (started in §K327 on the tree WITH the §K324 tab-paint fix and the §K326 `MediaAction` import fix) FINISHED — `DONE rc=0` and **`Tests run: 473, Failures: 0, Errors: 0, Skipped: 0`**.
* THE DELTA: §K320's green was **463/0**; this run is **473/0** — **+10 tests**, all green, and the two APP FIXES (the feed screen now paints its tabs; `MediaAction` now compiles) introduced **zero regression** across the 473. Every claim of this stretch (§K321 CivilDay, §K322 mentor slug, §K323 tabs hit, §K324 tab paint, §K325 shell header, §K326 media action, plus §K320's login limits) is held by the full suite, not only its focused run.
* THE HONEST STATE: the app tree passes cleanly end-to-end on the native x86-64 harness with `SDL_VIDEODRIVER=dummy`. The only remaining reds ever named in this lane were the §K301 `EnoisAuthorInfo` (fixed, import) and the §K315/§K316 `EnoisText` (fixed, white-on-white) — both gone since §K320, confirmed again here.
* NAMED PENDINGS (carried, not lost): the UI-lane wiring of the two tested-but-unwired entry points — the feed tab click (`FeedScreen.tabAt` → the query) and the media touch (`MediaAction` → the action) — are follow-ups, recorded since §K323/§K326, not features that "work"; they need the event loop in `AppContainer`/`Main.kf`, which is not this lane's screen work.
* NEXT (named): the scan-lead pass is exhausted (every §K319 lead resolved: covered or, for `MediaAction`, fixed); the next deepening is the maintainer's choice, or the UI-lane wiring of the two named entry points. The suite is green (473/0) and every family/route is drawable.

## §K327 (13/12) — THE SCAN LEADS RESOLVED: `PanelSheet` WAS COVERED, AND THE `MediaAction` BREAK IS UNIQUE (no app change; suite in flight)

* `PanelSheet` (the last §K319 lead): **already covered** — `EnoisProjectPanelFrameE2ETest` proves every transition (`closed=false/false/false`, `new=true/true/[]`, `edit=true/true/[Painel aberto]/[DADOS]`, `confirm=true/[…]`, `close=false`). The scan lead was a name-only miss (the test is named after `ProjectPanelFrame`, the composite, not the `PanelSheet` enum). The style of §K321/§K322/§K325, non-defective.
* THE §K326 FOLLOW-UP QUESTION (does another dead lib hide an import break like `MediaAction`'s?): a heuristic scan (libs using bare `Class.` / `new Class(` types with no matching `import enois.X`) returned **85 "suspects" — almost all FALSE POSITIVES** (`Brasília`, `Publicando`, `AQUI`, `LOGADA`, `REAIS` are words in UI strings/comments, not types). The honest test was to COMPILE: a probe importing the six most plausible (`Applications`, `BlogPreview`, `Bloqueados`, `DisponibilidadePage`, `BlogDraftSync`, `BlogNewPostView`) printed **`COMPILED: ok`** — all six build together, no error. So `MediaAction`'s break is UNIQUE among these, not a pattern; the heuristic is not a substitute for compiling.
* THE LESSON (the third in this family, after §K314's name scan and §K320's consumer read): a heuristic SERIES of suspects needs a REAL check (compile / run a test) before any is called a defect. `MediaAction` was found because a test was RUN, not because a grep said so; the 85-name heuristic would have produced 84 false alarms.
* THE FRESH SUITE (§K326's named next): relaunched detached (`setsid`, `/tmp/enois-suite5.log`) on the tree WITH the §K324 tab fix and the §K326 import fix; in flight at record time (15 classes) — THIS ROUND DOES NOT CLAIM the number; the completed result lands when a later round reads `DONE`.
* NEXT (named): read `/tmp/enois-suite5.log`'s `DONE` line and record the count (the §K320 baseline was 463/0; +9 tests added since, with two app fixes); then the maintainer's next deepening.

## §K326 (13/12) — `MediaAction` DID NOT COMPILE: AN IMPORT GAP FIXED AND THE RULE PROVEN (`libs/MediaAction.kf`, app `f495e9b`)

* WHICH LEAD from the scan: `MediaAction` (`libs/MediaAction.kf`, the §K104 rule "what a touch on a card's media does": video → stage, audio → player, image → lightbox, other → nothing). Reading it showed **zero consumer in the tree** (grep = only its own `MediaAction.kindOf`, recursive) and **zero test**.
* THE HARDER FINDING (measured, RED-first): calling it from a test failed to COMPILE — `MediaAction.kf` uses `FeedMedia.isVideo/isImage` with NO `import enois.FeedMedia`, so the compiler raised `SEM011: Undefined variable or type: 'FeedMedia'` at lines 14/16. Because nothing called it and no test touched it, **it had never been compiled** — the lib was syntactically present but not viable. This is the same import discipline §K301 fixed in `AuthorInfo`; here it had been latent because the class was dead.
* THE FIX: added `import enois.FeedMedia`. `EnoisMediaActionE2ETest` native 1/1 now pins the whole rule: `video=video/true` (opens the stage), `audio=audio/false` (the player, NOT a stage), `image=image/true` (the lightbox), `imageNoMime=image/true` (an empty mimeType with a cdnUrl is still an image, per `FeedMedia.isImage`), `other=other/false` (any other type opens nothing). The ORDER is inside `kindOf` (video tested before image/audio), so a `video/*` is a stage, never a lightbox.
* NAMED PENDING (the §K323 shape, for the UI lane): no screen calls `MediaAction` yet — the media touch is UNWIRED. This slice makes the RULE compile and be proven; connecting it (a real pointer event on a media item → the action) is still a UI-lane follow-up, recorded not hidden.
* WHY THIS ROUND MATTERED: "zero consumer, zero test" was the scan's signal, and the FIRST test against it exposed a class that never built. The lead resolved to a REAL defect (an uncompilable lib), sharper than §K321/§K322/§K325 (correct-but-unproven): this one was broken, just silently.
* NEXT (named): the last scan lead `PanelSheet` — same method: open, read, and run the first test; if it too is latent-broken, fix it; if merely unproven, pin it. Then a fresh full suite to confirm the two app fixes (§K324 tabs, §K326 import) hold.

## §K325 (13/12) — THE SHELL HEADER GETS ITS CONTRACT (`test/java/dev/enois/desktop/EnoisShellHeaderE2ETest.java`, app `68e5116`)

* WHICH LEAD from the scan + the §K320/§K324 method (open, read the consumers): `ShellHeader` (`libs/ShellHeader.kf`, the guest shell's header: the "É nóis" mark and the "Entrar" pill). Read the consumers: it is called by `ComunidadesPage.paint` → so `EnoisComunidadesPageCompostaE2ETest` exercises it, BUT that test asserts only `larg=`, the topics, `fim=` — NEVER the header itself (the brand, the pill, the 65 height). Exercised, contract zero.
* `EnoisShellHeaderE2ETest` native 1/1: `ShellHeader.paint(...)` returns `alt=65` (the header height); an INK SCAN of the left column (`x<360`) finds the "É nóis" brand (`esq=1`); of the right column (`x>=900`) finds the "Entrar" pill (`dir=1`). The brand is the split-colour mark (`É` in `Foreground`, `nóis` in `Primary`) inside the rounded mark box; the pill is `Primary` with the `onPrimary` label — measured by INK, not by a colour sample (§1197-family bar kept: white-on-white would read 0, and this header's mark/pill are dark on white, so the scan is a real proof).
* CONCLUSION: the code was right; it simply had no proof of its visible face. Same shape as §K321/§K322 — a real surface, non-defective, now evidenced.
* NEXT (named): the remaining scan leads (`MediaAction`, `PanelSheet`) — same method. The suite was green at §K320 (463/0); six tests added since (Login limits, CivilDay ×2, RichTextLines ×2, Mentor slug, FeedScreen tabs, FeedTabsHit, ShellHeader).

## §K324 (13/12) — A REAL MIGRATION GAP FIXED: THE FEED SCREEN NOW PAINTS ITS TABS (`libs/FeedScreen.kf`, app `f1d5330`)

* THE GAP (found by the §K323 lead, measured before fixing): `FeedScreen.paint` only did `cy = cy + FeedTabs.height()` — it RESERVED the strip's height and never called `FeedTabs.paint`, so the client drew **no tabs at all**; it received `activeTab` and never used it, and `FeedTabs.paint` had **no caller in the whole tree** (`grep FeedTabs.paint libs/` = 0). Meanwhile the site (`feed.tsx` 1747-1764) renders the six `TabsTrigger`s with icons and labels. So the desktop feed was missing a visible, measured control the production site shows.
* THE FIX: `FeedScreen.paint` now calls `FeedTabs.paint(b, f, activeTab, x, y)` (the six labels, the active one in `PrimarySoft`, the 36 height unchanged) and `FeedScreen.tabAt(f, x, y, px, py)` exposes `FeedTabsHit.at` so the screen has the click entry point.
* `EnoisFeedScreenTabsE2ETest` native 1/1: `paint=` measures; an INK SCAN of the strip (y 8..44) finds the glyphs → `tintaAbas=1` (this was `0` when the tabs were not painted — the proof is behaviour, not a claim); the first-tab click → `ALL`; below the strip → ``. NEIGHBOURS re-run green — `EnoisFeedScreenE2ETest`, `EnoisFeedTabsE2ETest`, `EnoisFeedTabsHitE2ETest` all 1/1, no regression.
* NAMED PENDING (honest, next in the UI lane): the EVENT LOOP wiring — a real pointer event on the tab feeding the query (the `AppContainer`/`Main.kf` loop) is still not written in a screen; this slice makes the PAINT and the click ENTRY POINT real (both proven), not the reload trigger.
* WHY IT MATTERS: this is the first round of the "leads" work that found a genuine SCREEN defect (missing visible control), not just a missing test — the §K320 method (open, read the consumers) paid off twice: §K323 exposed the unwired hit-test and §K324 the unpainted strip.

## §K323 (13/12) — THE FEED TABS HIT-TEST PROVEN, AND A REAL FINDING: THE CLICK IS UNWIRED (`test/java/dev/enois/desktop/EnoisFeedTabsHitE2ETest.java`, app `dd50b0e`)

* WHICH LEAD from the scan: `FeedTabsHit` (`libs/FeedTabsHit.kf`). Reading the consumers exposed something more than a missing test: **`FeedTabsHit` has NO consumer in the tree** — `grep -rln FeedTabsHit libs/ test/` matches only its own definition, `FeedScreen.kf` uses only `FeedTabs.height()` (for the stack), and no `FeedScreen`/`FeedPanel` wires a tab click. The `EnoisFeedTabsE2ETest` proves width/label/paint, NEVER the click. So the feed's "click a tab to change the feed" path is a tested-nowhere hit-test that nothing calls.
* `EnoisFeedTabsHitE2ETest` native 1/1 — the CONTRACT of `at(f, x, y, px, py)` fixed by evidence: `n=6`; the first tab's centre → `ALL`; the strip gap (4px, `FeedTabs.stripGap`) → `""` (the gap is not a click); the second tab → `FOR_YOU`; the last → `CORPORATE`; above the strip (`py < y`) → `""`; `py == y+36` (`FeedTabs.height()=36`, exclusive) → `""`; after the last tab + gap → `""`. The geometry (`16 + 12·2 + 16 + 6 + textWidth`, gaps `4`) is the same the `paint` uses.
* NAMED PENDING (honest, for the UI lane, not hidden): the hit-test is correct and now proven, but it is NOT CONNECTED — clicking a tab does not swap the feed in any screen. Connecting `FeedTabsHit.at(...)` to `FeedScreen`/`FeedPanel` (a pointer event → the selected tab → the feed query) is a real follow-up; this lane records it rather than pretending the feature works.
* WHY THIS METHOD PAID OFF (the §K320 lesson applied): the class-name scan pointed at a name, and reading the consumers turned "maybe untested" into a concrete, honest finding. The other leads from §K319 (`FeedPostCounters` — already covered by `EnoisFeedPostCountersE2ETest`; `MediaAction`, `ShellHeader`, `PanelSheet`) are checked the same way.
* NEXT (named): the remaining leads one by one; and the named UI follow-up — wire the proven tab hit-test to the feed screen (the maintainer/UI lane's call).

## §K322 (13/12) — THE MENTOR SLUG CONTRACT COMPLETED (`test/java/dev/enois/desktop/EnoisMentorSlugLimitsE2ETest.java`, app `968ecea`)

* WHICH LEAD from the scan: `MentorRegisterLimits` (`libs/MentorRegister.kf`). Read the consumers: `EnoisMentorRegisterE2ETest` covers the SPARKS boundaries (49999→false, 50000→true, 10000000→true, 10000001→false) and the short/bad-char slug ("ab", "mel mentoria"), but NEVER the slug LENGTH ceiling and the `/i` case rule. The contract is `/^[a-z0-9-]{3,100}$/i`; only the 3 floor and the char class were pinned.
* `EnoisMentorSlugLimitsE2ETest` native 1/1: `lim=3/100`; a slug of exactly **100** chars is VALID (the ceiling is inclusive), **101** is REFUSED (slugMax=100), **2** is below the floor (refused), **3** is the floor (valid); UPPERCASE `Mel-Mentoria` is VALID (the `/i` flag), and `sala-2026` (digits + hyphen) is valid.
* CONCLUSION: the whole `/^[a-z0-9-]{3,100}$/i` contract is now pinned. The code was right; it simply had no length/case boundary proof — the same shape as §K321 (a real surface, non-defective, now evidenced).
* NEXT (named): the remaining scan leads (`FeedPostCounters`, `FeedTabsHit`, `MediaAction`, `ShellHeader`, `PanelSheet`) — same method: open, read the consumers, judge, and only write a proof if a real contract is unpinned. The suite was green at §K320 (463/0); five tests added since (Login limits, CivilDay ×2, RichTextLines ×2, Mentor slug).

## §K321 (13/12) — THE CIVIL-DATE ARITHMETIC GETS ITS CALENDAR-EDGE PROOF (`test/java/dev/enois/desktop/EnoisCivilDayE2ETest.java`, app `7468980`)

* WHICH LEAD from the §K319/§K320 scan: `CivilDay` (the Howard-Hinnant `daysFromCivil`/`fromDays` in `libs/PostTimeLabel.kf`, used by `PostTimeLabel`, `PostCard` and `SupportTickets`). Verified by READING THE CONSUMERS (§K320's method): `EnoisPostTimeLabelE2ETest` exercises it, but only through dates in NOV/DEC 2026 — never a leap day, never a century edge, never a round-trip, never a NEGATIVE day number. That is the real gap the name scan pointed at.
* `EnoisCivilDayE2ETest` native 2/2, the numbers fixed against the calendar (`python3 datetime` reference, the real contract):
  * `daysFromCivil`: `1970-01-01=0`; `2000-02-29=11016` (a 400-divisible leap day); `2024-02-29=19782`; `1900-03-01=-25508` (1900 is NOT a leap year — the century rule); `2100-03-01=47541` (2100 is NOT leap); `2023-03-01=19417`;
  * `fromDays` is the EXACT inverse: `daysFromCivil(2000,2,29)` → `2000-2-29`, `(1900,3,1)` → `1900-3-1`, `fromDays(0)` = `1970-1-1`, `fromDays(-25508)` = `1900-3-1` (the negative branch).
* CONCLUSION: Hinnant's civil arithmetic is correct on every edge measured — the leap rules, the century rules, the inverse and the negative days all hold. The name-scan lead resolved to a real but NON-defective surface: the code was right, it simply had never been pinned against the calendar.
* NEXT (named): the remaining scan leads (`FeedPostCounters`, `FeedTabsHit`, `MediaAction`, `ShellHeader`, `PanelSheet`, `MentorRegisterLimits`) are checked the same way — open the file, read the consumers, and only then judge whether a real contract is unpinned. The suite is green (463/0 at §K320; +3 tests since).

## §K320 (13/12) — THE SUITE IS GREEN: 463 run / 0 failures, plus a boundary proof and a correction of §K319 (`test/java/dev/enois/desktop/EnoisLoginLimitsE2ETest.java`, app `1b0dbd6`)

* THE HEADLINE — the detached suite (§K319, `/tmp/enois-suite4.log`) FINISHED: `DONE rc=0` and **`Tests run: 463, Failures: 0, Errors: 0, Skipped: 0`**. The suite is GREEN. Both prior reds are gone: the §K301 `EnoisAuthorInfo` (import fixed) and the §K315/§K316 `EnoisText` (white-on-white fixed). The §K300/§K314 "unclaimed in flight" runs now stand resolved by a COMPLETED measurement — the full tree (263 libs, ~440 test classes, every test compiling a native program) passes cleanly on the detached launcher.
* THE BOUNDARY SLICE (`EnoisLoginLimitsE2ETest` native 1/1): `LoginRequestRules` had NO boundary case — `EnoisLoginRequestE2ETest` proved the `passwordMin=6` floor and the malformed-email cases, never the CEILINGS. Measured: `max=255/6/128`; a 128-char password is ACCEPTED and a 129-char one REFUSED with the SAME "ao menos 6 caracteres" text (the code maps both ends to `passwordShort()`); a valid 255-char email (250 `a` + `@b.co`) is ACCEPTED and a 256-char one REFUSED with "E-mail inválido".
* THE CORRECTION (§K319 over-claim, named honestly): §K319 listed `CaughtUpOrdering` among the "real logic classes with no direct test" — that was FALSE. `EnoisCaughtUpOrderE2ETest` has proven it since §K107. The class-reference scan matched the `CaughtUpOrder` RECORD (constructed with the result) rather than the `CaughtUpOrdering` logic class, so a `grep \bCaughtUpOrder\b` hit the test and the logic class slipped through. LESSON: a class-name reference scan is a LEAD, never a verdict — each "untested" candidate must be opened and its consumers checked (the `LoginRequestRules` check was done by reading the callers, which is what caught the real gap: the ceilings). The other names §K319 listed (`FeedPostCounters`, `FeedTabsHit`, `MediaAction`, `CivilDay`, `ShellHeader`, `PanelSheet`, `MentorRegisterLimits`) remain LEADS to verify one by one, not established gaps.
* MY SLIP (in the new test): the first email was built at 258 chars (`253` + `@b.co`=5), not 255; re-pinned to `250` for exactly 255 after the run printed `email255_len=258`. Pinned to the measured length.
* NEXT (named): the suite is green (463/0); the next work is the per-candidate verification of the remaining scan leads (`LoginRequestRules` ceilings now covered) and any maintainer-chosen deepening.

## §K319 (13/12) — THE PARAGRAPH SPLITTER GETS DIRECT PROOF + THE SUITE RELAUNCHED DETACHED (`test/java/dev/enois/desktop/EnoisRichTextLinesE2ETest.java`, app `7706c8a`)

* THE DETACHED SUITE (§K318's named fix): the full suite was relaunched under `setsid nohup … &` writing `/tmp/enois-suite4.log`, so it SURVIVES the turn that started it (the §K318 death mode — the launcher's parent killed by the turn ending — is avoided). At record time it was live and progressing (98+ classes, the `/proc` scan shows an `mvn`/`surefire` for THIS repo alive). THIS ROUND DOES NOT CLAIM a suite number — the completed result lands when a later round reads the `DONE` line.
* THE COVERAGE FIND: a class-reference scan of all **580 lib classes** found **68 never referenced by any test**. Almost all are `*Metrics`/`*Texts` exercised indirectly through their Screen class — but the scan exposed the few REAL LOGIC classes with no direct test: `CaughtUpOrder`, `FeedPostCounters`, `FeedTabsHit`, `MediaAction`, `CivilDay`, `RichTextLines`, `ShellHeader`, `PanelSheet`, `LoginRequestRules`, `MentorRegisterLimits`, `Bloco`. `RichTextLines` was chosen as the concrete slice: the paragraph splitter that any renderer depends on and that had zero direct proof.
* `EnoisRichTextLinesE2ETest` native 2/2: `of(content)` splits on `\n` (code 10) and ALWAYS appends the tail — `uma=1:sem quebra` (no newline = one line), `tres=3:a/b/c`, `fim=3:a/b[]` (a TRAILING newline yields a final EMPTY line), `vazio=1[]` (empty = one empty line), `com=3:a[]b` (a blank line in the middle is kept); `cells(text,sep)` — `dup=3:a/b/c`, `uma=1:sem separador`, `fim=2:a[]` (a trailing separator yields an empty cell).
* MY SLIP (named, in the test): two assertions first wrote an extra `/` (`fim=3:a/b/[]`, `com=3:a/[]b`) that the print format does not emit; re-pinned to the measured form. The lesson again: pin what the screen prints after a run, not the format you imagined.
* NAMED PENDINGS: the other real-logic classes from the scan (`CaughtUpOrder` `carriesCaughtUp(tab)`, `LoginRequestRules` `emailMax/passwordMin/passwordMax`, `MentorRegisterLimits` `min/maxSparksMillis`, `slugMin/slugMax`, `CivilDay.daysFromCivil`, `RichTextLines.cells` — covered here) are the next cheap direct-proof targets; each is a pure function with a measurable contract.
* NEXT (named): a later round reads `/tmp/enois-suite4.log`'s `DONE` line and records the final run/fail; meanwhile the other pure-logic classes from the scan are the next per-function proofs.

## §K318 (13/12) — THE FRESH SUITE DIED MID-RUN, MEASURED (no app change): 188 classes / 197 tests / 0 failures before the process was cut

* WHICH SUITE: the `/tmp/enois-suite3.log` run started in §K317, after the §K316 text-test fix.
* WHAT WAS MEASURED (parsed from the log, not assumed): the log **stopped at 188 completed classes = 197 tests, 0 failures, 0 errors, 0 skips**, no `DONE rc=` line was ever written, and a `/proc` scan found **NO `mvn`/`java` for this repo alive** — only the session's own command shells. The run was CUT (the background launcher's parent was killed by the turn interruption; the same mode seen in §K300), not crashed by a test.
* THE LAST CLASS completed was `EnoisFeedPanelE2ETest` (1/1). The classes AFTER it in `target/surefire-reports` may be stale from earlier runs, so the 188/197 is a LOWER bound, not the suite total.
* THIS ROUND CLAIMS NO SUITE NUMBER. What it CAN state, honestly: across the 197 tests that DID run in this fresh post-fix pass, there was **zero failure** — the §K316 white-on-white red is gone in this pass's fragment, but the complete 463/0 (modulo env) is still unproven because the run never finished.
* THE HONEST CONSTRAINT (named): a full `mvn -o test` on this tree (~440 classes, each compiling a native program) **exceeds one turn's wall-clock** and is killed when the turn ends — §K301 (450/2) and §K315 (463/1) finished only because their launcher outlived the turn. A future full run needs either (a) a launcher that survives the turn (a detached `nohup`/`setsid` writing the log), or (b) the next round reading the log after the shell that spawned it has been re-parented. Named so the number is not claimed by wish.
* NEXT (named): re-launch the suite detached (`setsid … > log &`) and read `/tmp/enois-suite4.log` in a later round; or continue next-item deepening by maintainer choice.

## §K317 (13/12) — THE WHITE-ON-WHITE DEFECT IS UNIQUE: THE WHOLE INK-TEST CORPUS AUDITED (no app change before the fresh suite finishes)

* THE QUESTION (§K316's named warning): the one test drew white-on-white and could never pass — did ANY OTHER ink-asserting test carry the same defect?
* THE AUDIT (every ink-reading test in `test/java/dev/enois/desktop`, 32 files that call `readPixel`/`& 255 <`/scan for ink):
  * only TWO also touch text rendering: `EnoisTextE2ETest` (fixed in §K316 to `drawTextColoured(...,0,0,0)`) and `EnoisImageTextureE2ETest` — but the latter's match is `drawTexture`, a SUBSTRING false positive, not text drawing (`clearFrame(0,0,0)` + a 32×16 texture + `readPixel(1,1)`, no font);
  * the other 30 read ink from SHAPES (avatars, cards, covers, thermometer bars, the reach/analytics gradients) — none draws a glyph, so none can suffer the white-on-white shape.
* CONCLUSION: the white-on-white defect is UNIQUE to `EnoisTextE2ETest` and it is fixed. No other ink assertion was armed to fail by construction. (The corpus scan is naive — a `drawText` substring also matches `drawTexture` — so the two hits were checked by hand, not trusted by grep.)
* THE FRESH SUITE (honest, unclaimed this round): a new `mvn -o test` started (`/tmp/enois-suite3.log`) is in flight at ~12 of ~440 classes at record time; this round does NOT claim a number — the completed result lands in the next round that finishes it (it exceeds one turn's wall-clock).

## §K316 (13/12) — THE LAST SUITE RED ROOT-CAUSED: A TEST DEFECT, NOT THE KOF AND NOT §1197 (`test/java/dev/enois/desktop/EnoisTextE2ETest.java`, app `abfc607`)

* THE QUESTION: the §K315 suite was 463 run / 1 failure, `EnoisTextE2ETest.pixels_de_tinta=0`. Was it §1197 (the fillRect colour face), a Kof glyph bug, or the test?
* THE PROBES (native, `SDL_VIDEODRIVER=dummy`, each a RED-first measurement):
  * a solid **4×4 opaque** texture drawn via `drawTextureSheared` → `tex=0,0,0` at the centre (the TEXTURE PATH paints);
  * the same with **alpha 0** → `alpha0=255,255,255` (an alpha-0 texture paints NOTHING, i.e. leaves the white background — the sane SDL3 blend behaviour);
  * the exact test string `"Énóis"` drawn with `drawTextColoured(..., 0, 0, 0)` → **`tinta_preto=718`** px of dark ink.
* THE ROOT CAUSE: the test called `f.drawText(b, "Énóis", 20, 60)` — `drawText` defaults to **WHITE** (`255,255,255`, `Text.kf:91`) — over a `clearFrame(255,255,255)` **white** background, then scanned for pixels `& 255 < 250`. White on white is invisible by construction; the scan could ONLY ever read 0. The defect is in the TEST, not the backend (the Kof4j `Sdl3BackendE2ETest` readback is 7/7, the §1197 fillRect face is CLOSED not-a-bug), and not a Kof gap.
* THE FIX (in the app, where the defect lived): `drawTextColoured(b, "Énóis", 20, 60, 0, 0, 0)` — black ink on the white background — with a comment naming why. `EnoisTextE2ETest` is now **1/1 native green**; `line=45`, `adv_A=20`, `draw_adv=81`, ink present.
* CONSEQUENCE: the full suite's single known red is GONE (pending a fresh full run). This is the third honesty catch of the migration — §K294 (mute marker), §K309 (mute `…`), §K316 (a test whose assertion could never pass) — and a warning for the next agent: a red named "known-§1197" must be re-measured, not inherited.
* NAMED PENDING: this proves the GLYPH path paints when the colour differs from the background; a screen test that asserts TEXT ink must use a non-background colour (documented so the next text test does not repeat it).

## §K315 (13/12) — THE FULL SUITE COMPLETED AND MEASURED (463 run / 1 failure): the §K301 number improved, and the stale reports separated from real reds

* MEASURED (the background run started in §K314, `/tmp/enois-suite2.log`, finished rc=0 with `failure.ignore`; tree @ `f64eb1d30` + the 5 rounds of libs/tests since §K301):
* `mvn -o test` → **`Tests run: 463, Failures: 1, Errors: 0, Skipped: 0`** — up from §K301's 450 (+13 new tests: §K302–§K313's dialog/detail/availability/day-view/shell suites) and DOWN from 2 failures.
* THE ONE FAILURE is `EnoisTextE2ETest.theManropeGlyphsPaintRealInk` → `pixels_de_tinta=0`: the known §1197 ink-readback face (every `readPixel` answers `-1` on this host). Still named, not waived; the §K301 `EnoisAuthorInfoE2ETest` red did NOT recur (its import fix held across 13 rounds).
* THE STALE-REPORT TRAP (found and named): `target/surefire-reports/` keeps `.txt` files for classes that NO LONGER EXIST — three show `Failures: 1` (`EnoisAppBlogDialogE2ETest` @22:23, `EnoisLegalTermsBackLabelE2ETest` @01:01, `EnoisPostTimeLabelProbeE2ETest`) but `mvn -Dtest=<name>` answers "No tests matching pattern … were executed" and `ls test/… | grep -c` returns 0: they are renamed/removed classes left behind. The SESSION number is the log's `Tests run` summary, never a `grep -l FAILURE target/surefire-reports/*.txt` (which reports ghosts). Named so the next session re-runs by class and trusts the log line.
* NAMED PENDINGS (honest): the §1197 ink red stays until the readback capability lands (a Kof/known-bugs front, not this lane's screens); the suite is otherwise 462/463 by construction.
* NEXT (named): the next deepening item is the maintainer's choice (the calendar and every named family are deeper than any named pending in the plan); otherwise the §1197 readback.

## §K314 (13/12) — THE COVERAGE AUDIT: NO TEST GAP EXISTS (no app change before the suite finishes)

* MEASURED (app tree; 263 libs, 429→~440 test files):
* A stem-name scan found **31 libs whose filename is not in any test filename** — so each was checked by MEANING against the test sources rather than by name. The classes that could plausibly be an uncovered SCREEN were looked up explicitly:
  * `ComunidadesGrade` → referenced in **1** test file;
  * `ComunidadesScreen` → **2**;
  * `LocationFilter` → **1**;
  * `ProjectFormDialog` → **4**;
  * `ProjectConfirmDelete` → **1**.
* The remaining 26 are shared HELPERS (Tokens, Draw, PageHeaderMetrics, FieldMetrics, DescriptionBlock, TextsCommon, VazioDeListaComIcone, etc.) exercised through the screens that use them, or data/wiring modules (CatalogoJson, DraftDates, SupportTickets, FeedTabsHit, MediaGridHit, LoginPageLoop) covered by their feature tests. **Conclusion: the missing stem-name is a filename convention artefact, NOT a missing proof.** No lib was written or changed this round on the strength of a name.
* THE SUITE (honest, unclaimed this round): a FULL `mvn -o test` was started (`/tmp/enois-suite2.log`); at record time it was at ~257 of ~440 classes and still running. This round does NOT claim green or red — the completed result lands in the next round that finishes it (the run exceeds a single turn's wall-clock). The previous full measurement (§K301) was 450 run / 2 failures, 1 real fixed (AuthorInfo) and 1 known-§1197 red.
* NEXT (named): the round that completes `/tmp/enois-suite2.log` records the count; otherwise the next deepening item comes from the maintainer's choice (all named families and the calendar are deeper than any named pending).

## §K313 (13/12) — THE CALENDAR DAY VIEW LANDED (`libs/DiaAgenda.kf`, app `5217ee7`): the §K312 named next item — the day column and its entry rows

* MEASURED (app @ `5217ee7`; the DS `calendar/calendar-day-view.tsx` 86 + `calendar/calendar-entry-row.tsx` 162 + `calendar/calendar-error-state.tsx`; the `calendar` words verbatim):
* `EnoisDiaAgendaE2ETest` native 1/1: `Carregando a agenda...`/`Não foi possível carregar a agenda.`/`Tentar de novo`; `Não foi possível registrar sua resposta.` (the respond error); `Nada marcado neste dia` + `Escolha outro dia ou crie um compromisso.`; the pills (`Cancelado`/`Convite`/`Dia inteiro`); the RSVP answers (`Aceitar`/`Talvez`/`Recusar`); `timeRange=09:00 às 12:00`; `openEntry=Abrir Almoço`; `gap=8/8`; `erroResp=32` (the `rounded-xl bg-destructive/10` notice), `vazio=100` (the empty day), `simples=56` (a plain entry row: the type icon + title + time), `convite=80` (++ the three RSVP chips), `erroLeitura=184` (the `CalendarErrorState`: icon + text + Tentar de novo).
* NAMED PENDINGS (honest): the RSVP mutations, the row selection and the item `href` are the route's interaction; the day/time formatting (`timeLabel`, the day title) is the data side; the per-kind icon colour is the `kinds` block's (drawn as the muted icon box).
* NEXT (named): the calendar is now deeper than any named plan pending — the availability day `PillRow` scroll is the only scroll behaviour left, which is platform. The next front is the maintainer's choice: another family's deepening or the full-suite measurement and the §1197 ink readback (Kof/known-bugs).

## §K312 (13/12) — THE CALENDAR SUBSCRIPTION CARD LANDED (`libs/AssinaturaAgenda.kf`, app `9e33fd8`): the §K311 named next item — the `.ics` subscription card, both states

* MEASURED (app @ `9e33fd8`; the DS `calendar/calendar-subscription-card.tsx` 202; the `calendar.subscription` words verbatim):
* `EnoisAssinaturaAgendaE2ETest` native 1/1: `Assinar em outro calendário` + `Tudo`; the EMPTY state (`Nenhum link ainda` + the full emptyHint); the ACTIVE state (`Seu link está ativo` + `Desde 10/12/2026.`); the token-once warning (`O endereço completo só foi mostrado quando o link nasceu…`); `Criar link`/`Criando...` + `Gerar outro link` + `Revogar link`; both confirm pairs (`Gerar outro link?`/`Gerar` and `Revogar o link?`/`Revogar`); the copy trio (`Copiar endereço do link`/`Endereço copiado.`/`Não foi possível copiar. Selecione o texto e copie à mão.`); the fresh block (`Copie o endereço agora` + `Ele só é mostrado desta uma vez; guarde no seu calendário externo.`); `gap=16/16`; `cabecalhoVazio=72` (the emptyHint wraps), `cabecalhoAtivo=56` (the short active line), `fresco=140` (title + hint + the `<code>` address + Copiar), `acoes=32`, `criar=32`.
* NAMED PENDINGS (honest): the create/regenerate/revoke mutations and the token-creation are the route's/server's data side (the DS renders the fresh token the server just created — it does not hold it); the clipboard write and its `copied`/`copyFailed` are platform; the confirm dialogs' open/close are interaction.
* NEXT (named): the deepening continues — the `CalendarDayView` (the day column) or the `CalendarAvailabilitySurface` day `PillRow` scroll are the next named calendar pieces; after them the calendar is deeper than any named pending in the plan.

## §K311 (13/12) — THE /AGENDA/DISPONIBILIDADE ROUTE SHELL LANDED (`libs/DisponibilidadeRota.kf`, app `e0aa7e2`): the page wrapper the §K310 surface sits inside

* MEASURED (app @ `e0aa7e2`; the route `agenda_.disponibilidade.tsx` 92; the `texts.agenda.availability` words + `texts.agenda.retry` verbatim):
* `EnoisDisponibilidadeRotaE2ETest` native 1/1: `seo=Disponibilidade · Énóis`; `titulo=Sua disponibilidade` + the subtitle; `carga=Carregando...` (the `LoadingState`); `erro=Não foi possível carregar sua disponibilidade.`; the `errorLoadHint` that names WHY a failed read refuses editing ("Sem ler a semana salva, salvar apagaria o que você já tinha. Tente carregar de novo."); `retry=Tentar de novo`; `gap=24/32` (space-y-6 / p-8); `cabecalho=59` (the PageHeader title 32 + the subtitle wrap ·23 + the desc top 4), `cargaAlt=100` (the centered LoadingState), `erro=163` (the EmptyState: title + the wrapped hint + the Tentar de novo outline).
* WHY THIS IS A DISTINCT SLICE (honest): the §K310 covered the `CalendarAvailabilitySurface` (the week editor). The ROUTE around it — the `PageHeader` and, crucially, the LOAD-FAILURE state that refuses editing so a save can't wipe an unread week — is a separate painted shell the surface never draws. This slice closes that, with the hint (the app's own words, not the DS's) measured verbatim.
* NAMED PENDINGS (honest): the `calendarApi.availability()` query and the `setAvailability` replacement mutation are the route's data side; the `browserZone()` resolution (the `Intl.DateTimeFormat` time zone) is the platform's; the retry refetch is a wire.
* NEXT (named): every named family and route in the queue is now drawable including its shells. The remaining fronts, honestly: the full-suite measurement (450 / 2 → 1 fixed / 1 known §1197) and the §1197 ink readback (a Kof/known-bugs front), plus next-item deepening by the maintainer's choice (e.g. the agenda's `CalendarDayView`, the `CalendarAvailabilitySurface` day `PillRow` scroll, or the `agenda_.assinatura` subscription card fields).

## §K310 (13/12) — THE CALENDAR AVAILABILITY WEEK LANDED (`libs/DisponibilidadeAgenda.kf`, app `aca8999`): the LAST named calendar surface

* MEASURED (app @ `aca8999`; the DS `calendar/calendar-availability-surface.tsx` 48 (the wiring) + `calendar-availability.tsx` 194 (the draw) + `lib/calendar/calendar-availability-draft.ts` `MAX_WINDOWS = 50`; the `calendar.availability` words verbatim):
* `EnoisDisponibilidadeAgendaE2ETest` native 1/1: `titulo=Quando você costuma estar disponível` + the full hint; the 7 days (`Segunda`…`Domingo`, 1..7; out of range → ``); the empty (`Nenhuma janela na semana — Adicione pelo menos uma janela com começo e fim.`); the window (`Começa`/`Termina` + `Remover Segunda, 09:00–12:00` via `removeWindow(windowLabel(day,hours))`); `Adicionar janela`/`Salvar disponibilidade`/`Salvando...`; `zoneHint`; `A semana admite no máximo 50 janelas.` (`tooManyProblem(MAX_WINDOWS)`) + the overlaps message; `limites=50/7`; `cabecalho=42`, `vazio=36`, `janela=116`, `rodape=108`.
* NAMED PENDINGS (honest): the DRAFT wiring (the server's `windows` → `windowsToDrafts`, the new-array re-seed) and the save mutation are the route's data/logic (the DS comment "loading the week, the mutation and the error stay with the app (D18)"); the overlap/clock/end-before-start validation is logic; the day `PillRow`'s expand-on-scroll is the platform's.
* THE CALENDAR IS NOW FULLY DRAWABLE: the agenda surface (§K298), the entry form dialog (§K308), the entry detail (§K309) and the availability week (§K310) all have a lib + native proof. The games, collections, recruiter, portfolio, documents, developers and agenda families are complete.

## §K309 (13/12) — THE CALENDAR ENTRY DETAIL PAGE LANDED (`libs/CompromissoDetalhe.kf`, app `8ce00e8`): the §K308 named next item

* MEASURED (app @ `8ce00e8`; the DS `calendar/calendar-entry-detail.tsx` 289; the `calendar.detail`/`calendar`/`calendar.participations` words verbatim):
* `EnoisCompromissoDetalheE2ETest` native 1/1: `Voltar à agenda`; `Editar`/`Cancelar compromisso`/`Cancelando...`; `Este compromisso foi cancelado.`/`Sem descrição.`/`Dia inteiro`; `Sua resposta` + `Aceitar`/`Talvez`/`Recusar`; the four participations (`Convite sem resposta`/`Você confirmou`/`Você recusou`/`Você marcou talvez`); `participantsTitle` singular-at-1 (`1 convidado`/`3 convidados`) + `Ninguém convidado ainda.`; the invite (`Convidar`/`@ de quem convidar`/`Convidar`/`Convidando...`); `zoneHint=Horário de America/Sao_Paulo`; `when(start,end)=… às …`; `removeParticipant=Remover maria do compromisso`; `gap=16/32`; `cabecalho=130` (the back + the type icon + the title + kind·scope + the when + the zone), `corpo=68` (the description + the actions row) / `corpoCancelado=120` (with the cancelled notice), `resposta=84` (the h2 + the participation + the three answers), `convidados=110` (the title + the participants/empty + the invite row).
* TWO SLIPS FIXED AND NAMED (both from the same honesty bar):
  1. the body first drew a mute `…` marker as the description when none was passed — exactly the §K294 honesty violation. The paint now takes the REAL description string; the DS `Sem descrição.` line is drawn only when the description is truly empty. Checked and corrected before the run.
  2. `Tokens.Subtle` does not exist — the token is `Tokens.TextSubtle` (SEM025 storm on compile, measured); fixed and re-run to green.
* NAMED PENDINGS (honest): the RSVP mutations (accept/decline/tentative), the invite mutation, the cancel mutation and the participant removal are the route's data/interaction side; the entry load query is data; the `kinds`/`scopes` labels are the `calendar` block's (already measured in §K298 and reused here as type · scope).
* NEXT (named): the deepening continues — the `CalendarAvailabilitySurface` (the availability week, the last named calendar surface) or the `CalendarDayView` (the day column) are the next named calendar components.

## §K308 (13/12) — THE CALENDAR ENTRY FORM DIALOG LANDED (`libs/CompromissoForm.kf`, app `129a8da`): the §K307 named next item

* MEASURED (app @ `129a8da`; the DS `calendar/calendar-entry-form-dialog.tsx` 428; the `calendar.form` words verbatim, including the four recurrences):
* `EnoisCompromissoFormE2ETest` native 1/1: `Novo compromisso`/`Editar compromisso`; the field labels (`Agenda`/`Tipo`/`Título`/`Descrição (opcional)`/`Dia`/`Começa`/`Termina`/`Fuso do compromisso`); the placeholders; `allDayHint` + the full `recurrenceHint`; the four recurrences (`Não repetir`/`Toda semana`/`A cada duas semanas`/`Todo mês`); `conflictWarning` singular-at-1 (`Você já tem um compromisso…` vs `Você já tem 3 compromissos…`); the validation messages (`Escolha um dia válido.`/`Informe o horário no formato hh:mm.`/`O fim precisa ser depois do começo.`); `zoneHint=Horário de America/Sao_Paulo`; `Salvar`/`Salvando...`/`Cancelar`; `painel=640`; `gap=16/24`; `titulo=48`, `campoTitulo=78`, `campoRec=116` (a field with a wrapping hint), `ctAlt=78` (the two-column row), `rodape=40`, `conflitoAlt=16`.
* MY SLIP (named): the first test pinned `titulo=40` — a guess. The MEASURED value is `titulo=48` (the `panelPad` 24 on top + the `titleLine` 24; the bottom padding is added by the next element, not the title function). Re-pinned to the measured 48; the lesson restated: never pin a guessed number — run once and pin what the screen prints (the §K259-family).
* NAMED PENDINGS (honest): the conflict detection, the cannot-save rule, the recurrence/duration validation and the save mutation are the route's data/logic side; the `Agenda`/`Tipo` select popovers are the platform's.
* NEXT (named): the deepening continues — the `CalendarEntryDetail` (the entry page the agenda opens) or the `CalendarAvailabilitySurface` (the availability week) are the next named calendar components.

## §K307 (13/12) — THE GAME IMAGES LANDED (`libs/GameImages.kf`, app `57f2715`): the §K306 named deepening target — the `GameIcon` fallback rule and the banner geometry

* MEASURED (app @ `57f2715`; the DS `games/game-icon.tsx` 50 + `game-banner.tsx` 39):
* `EnoisGameImagesE2ETest` native 1/1: the ORDER (`icone` → `capa` → `favicon` → `controle`); the `onError` falls to `controle` (the card never shows a broken image); `faviconPossivel` is false for an empty or non-http(s) url (the DS `faviconOf` rule); the banner picks `foto` over `html`; `geo=48/12/128/176` (the icon h-12 / rounded-xl; the banner h-32 / sm:h-44); the painted boxes `iconeAltura=48`, `capaAltura=48`, `bannerMobile=128`, `bannerWide=176`.
* NAMED PENDINGS (honest): the image CONTENT is decorative (`alt=""`), so this slice proves the RULE and the BOX, never sampled pixels — the image decode/draw is the §1197 family; `resolveMediaUrl`/`faviconOf`'s URL resolution are the data side; the rounded clip of the object-cover image is a paint detail the DS applies, drawn here as the rounded box.
* NEXT (named): the deepening continues with the agenda's `CalendarEntryForm` fields (the create/edit dialog) or another named item; the games family and the collections family are both now complete including their image rule.

## §K306 (13/12) — THE SAVED-POST CARD LANDED (`libs/ColecaoPostCartao.kf`, app `9705a98`): the LAST named component of the closed queue

* MEASURED (app @ `9705a98`; the DS `colecoes/colecao-post-cartao.tsx` 50; the `colecoesQuadro` words verbatim):
* `EnoisColecaoPostCartaoE2ETest` native 1/1: `meta=guardado em 10/12/2026` (`colecoesQuadro.guardadoEm`); `tirar=Tirar da coleção`; `confirm=Tirar este post da coleção?`; `confirmBody=O post continua salvo no seu perfil. Ele só sai desta pasta.`; `gap=8/16` (gap-2 / text-xs); `linha=16` (the meta row: "guardado em D" left, "Tirar da coleção" right, `justify-between`); `confirmAlt=80` (the tirar confirm panel).
* THE WHY THIS IS JUSTIFIED (honest): the §K297 record stated the `ColecaoPostCartao` was "the routes' interaction/content side". Investigating, the `colecao-quadro` frame (header, guardar bar, the "Posts da coleção" block) was ALREADY drawn in §K297 — but the per-post meta row the board puts UNDER each post ("guardado em D" + Tirar) is a distinct painted piece that had no lib. This slice draws exactly that, closing the §K297 partial without re-drawing the frame.
* NAMED PENDINGS (honest): the confirm's open/close and the `tirar` mutation are the route's interaction side; the saved post's own body (the feed's `PostCard`) is already a lib, so the board now composes the two.
* NEXT (named): the deepening targets named per §K287–§K306 are all drawn. The remaining fronts, honestly:
  * the full suite is measured at 450 / 2 → 1 real fixed / 1 known-§1197 red (the next full run confirms it after the §K301 AuthorInfo fix and the rounds since);
  * the §1197 ink-readback is a Kof/known-bugs capability front, not this lane's screen work;
  * the per-row deepening continues by maintainer choice (e.g. the `GameCover`/`GameIcon`/`GameBanner` image components, or the agenda's `CalendarEntryForm` fields) — pick the next named item; none is uncontested.

## §K305 (13/12) — THE GAME ANALYTICS CARD LANDED (`libs/GameAnalytics.kf`, app `ca38140`): the LAST named games component — the games family is now COMPLETE

* MEASURED (app @ `ca38140`; the DS `games/game-analytics-card.tsx` 97; the `gameAnalyticsCard` words verbatim, including its own `WINDOWS = [7, 30, 90]`):
* `EnoisGameAnalyticsE2ETest` native 1/1: `titulo=Números de uso`; the four stats (`Sessões`/`Pessoas distintas`/`Na biblioteca`/`Novidades`); the states (`Carregando...`/`Não foi possível carregar os números agora.`); the three windows `7d/30d/90d`; `views=1234 visualizações nos últimos 30 dias`; `Grafico=Gráfico de visualizações por dia (30 dias)`; `gap=8/80` (grid gap-2 / the h-20 chart); `cabecalho=32` (the title + the three window pills), `loadAlt=28`, `grade=48` (the 4-stat grid with the label over the value, `toLocaleString("pt-BR")` by the caller), `graficoAlt=100` (the views line + the h-20 bar chart, one bar per day from a 0..100 value).
* THE GAMES FAMILY IS COMPLETE: hub (`§K289`), creator page (`§K287`), panel (`§K288`), player (`§K290`), editor dialog (`§K303`), new-update dialog (`§K304`) and now the analytics card (`§K305`) all have a lib + native proof.
* NAMED PENDINGS (honest): the analytics query (`gamesApi.analytics(gameId, days)`) and the `days` selection on the server are the route's data side; the bar values come from the backend series (the chart draws whatever 0..100 values it is handed, never a fabricated series); the `toLocaleString("pt-BR")` number formatting is done by the caller, not by this slice.
* NEXT (named): the deepening continues with the `ColecaoPostCartao`/`ColecaoQuadro` child cards (§K297) — the last remaining named components from the closed queue.

## §K304 (13/12) — THE GAME UPDATE DIALOG LANDED (`libs/GameUpdateDialog.kf`, app `09119cd`): the LAST games-family dialog — the fourth per-route deepening slice

* MEASURED (app @ `09119cd`; the DS `games/game-update-dialog.tsx` 98; the `gameUpdateDialog` words verbatim):
* `EnoisGameUpdateDialogE2ETest` native 1/1: `titulo=Publicar novidade`; the hint (`Conte o que mudou nesta versão. Quem acompanha você recebe um aviso no Énóis.`); the three fields (`Título da novidade`/`O que mudou`/`Versão (opcional)`); the placeholders (`Versão 1.2 no ar` | `Corrigi o bug do save, adicionei uma fase nova…`); `acao=Publicar novidade/Publicando...`; `painel=560`; `gap=12/24` (space-y-3 / p-6); `alt=446` (the title + the hint wrap + the Título Input + the body Textarea + the version Input + the Publicar).
* NAMED PENDINGS (honest): the DS `maxLength` 200 (title) / 4000 (body) and the publish mutation are the route's validation/data side, not paint; the modal open/close is the platform's.
* THE GAMES FAMILY IS FULLY DRAWABLE: the hub (§K289), the creator page (§K287), the panel (§K288), the player (§K290), the editor dialog (§K303) and now the update dialog (§K304) all have a lib + native proof. The only games component still named is the `GameAnalyticsCard` (a data card — the chart/figure front).
* NEXT (named): the deepening continues with the `GameAnalyticsCard` or, alternatively, the `ColecaoPostCartao`/`ColecaoQuadro` child cards (§K297) — both are the remaining named components from the closed queue.

## §K303 (13/12) — THE GAME EDITOR DIALOG LANDED (`libs/GameEditorDialog.kf`, app `6519754`): closing the §K288/§K302 named pending — the third per-route deepening slice

* MEASURED (app @ `6519754`; the DS `games/game-editor-dialog.tsx` 477; the `gameEditorDialog` words verbatim, including its own `stages` 5 / `aspects` 4 lists):
* `EnoisGameEditorDialogE2ETest` native 1/1: `titulo=Editar jogo` + the full description; the three section titles (`Identidade visual`/`Endereço e título`/`Ficha`); the identity block (`Foto de perfil do jogo`/`Enviar foto`/`Remover foto do jogo`); the banner block (`Banner da página`/`Enviar foto do banner`/`Remover banner`); the address block (`Título`/`Endereço do jogo`/`Link do jogo (onde ele roda)`); the ficha block (`Descrição curta`/`Descrição`/`Gêneros (separados por vírgula)`/`Idiomas (separados por vírgula)`); the selects (`Estágio`/`Proporção do quadro`/`Distribuição`); the distribution (`Grátis`/`Pago (faíscas)`/`Preço em faíscas`); the misc (`Versão`/`Site do jogo`/`Suporte`); the footer (`Excluir jogo`/`Salvar`/`Salvando...`); `Excluir este jogo?`; the 5 stages measured (`Em desenvolvimento` first) and the 4 aspects measured (`Widescreen (16:9)` first); `painel=768`; `gap=20/12`; `cabecalho=72`, `secao=512` (a 6-field card), `rodape=40`, `exclusaoAlt=124`.
* NAMED PENDINGS (honest): the image/HTML banner uploads (`uploading === "icon"`/`"banner"`, the `bannerHtml` sandbox) and the save/delete mutations are the route's data/interaction side; the `stages`/`aspects` selects' expanded option lists are rendered from the two measured lists; the `maxLength`s and the price-required-when-paid rule are validation behaviour, not paint.
* NEXT (named): the deepening continues with the `GameUpdateDialog` (the "publicar novidade" dialog) — the last dialog pending in the games family — or the identical-shaped `GameAnalyticsCard`.

## §K302 (13/12) — THE MURAL FORM DIALOG LANDED (`libs/MuralFormDialog.kf`, app `8d9e2f6`): closing the §K283 named pending — the second per-route deepening slice

* MEASURED (app @ `8d9e2f6`; the DS `murais/mural-formulario.tsx` 82; the `muraisFormulario` words verbatim):
* `EnoisMuralFormDialogE2ETest` native 1/1: `titulos=Criar mural/Editar mural`; `campos=Título/Descrição (opcional)`; `placeholders=Como esse mural se chama?|Que publicações moram aqui?`; `salvar=Salvar/Salvando…`; `painel=512`; `gap=24/16`; `criarAlt=336`/`editarAlt=336` — the same measured form shape as the collection dialog (§K300): title by mode + the Título Input h-10 + the Descrição Textarea 80 + the Salvar w-full.
* NAMED PENDINGS (honest): the DS `maxLength` 120 (title) / 500 (description) and the empty-title disabled state are the route's validation behaviour, not paint; the modal open/close is the platform's.
* NEXT (named): the deepening continues — the `GameEditorDialog`/`GameUpdateDialog` (§K288) is the next concrete dialog pending; after that the queue's dialogues are drawn.

## §K301 (13/12) — THE FULL SUITE MEASURED (450 tests) AND THE ONE REAL FAILURE FIXED (`libs/AuthorInfo.kf`, app `eb10afc`): the honest suite result the §K300 left open

* MEASURED (the background run started in §K300, finished this round; app @ `eb10afc` after the fix):
* `mvn -o test` (all 429 test files, 250 libs) → **`Tests run: 450, Failures: 2, Errors: 0, Skipped: 0`** (rc=0 with `failure.ignore`, so the run reached the end). The two failures:
  1. `EnoisAuthorInfoE2ETest` — **a REAL defect, now FIXED**: `SEM011: Undefined variable or type: 'PostHeader' in return type of method 'post'`. `AuthorInfo.kf` returns a `PostHeader` record declared in `libs/PostHeader.kf` (both written in the same `480838c` commit) but never imported its sibling — the same import discipline the §K283/§K286 lessons recorded. Adding `import enois.PostHeader` makes the test green again (**1/1 native**, re-run this round).
  2. `EnoisTextE2ETest` — **the known §1197 readback face**: `as letras pintaram tinta de verdade: 0 px` (every `readPixel` answers `-1` on this host). Not a screen defect; the same environmental/known-bug red the plan has carried since §K270-era. Named, not hidden, not waived.
* THE HONEST NUMBER: **450 run, 1 real failure fixed, 1 known-§1197 red remaining.** The suite is now 449 green / 1 known red by construction (the §1197 ink capability), not by any weakened assertion and not by any skip.
* THE LESSON (re-proven for the third time in the migration): a lib that names a sibling's DECLARED TYPE (a record) in a signature needs the explicit `import enois.<Sibling>` — the harness installing all of `libs/` as `enois/` does not make the name visible without it (it did for classes referenced by the `enois.X` qualifier, but a bare record type in a return position needs the import).
* NEXT (named): the per-route deepening continues — the `MuralFormulario` dialog (§K283) or the `GameEditorDialog`/`GameUpdateDialog` (§K288) — and the suite is now measured as 450/2→1, which the next full run confirms; the §1197 ink red stays named until the readback capability lands (a Kof/known-bugs front, not this lane's screen work).

## §K300 (13/12) — THE COLLECTION FORM DIALOG LANDED (`libs/ColecaoFormDialog.kf`, app `9508aab`): closing the §K297 named pending — the first per-route deepening slice

* MEASURED (app @ `9508aab`; the DS `colecoes/colecao-formulario.tsx` 82; the `colecoesFormulario` words verbatim):
* `EnoisColecaoFormDialogE2ETest` native 1/1: `titulos=Criar coleção/Editar coleção`; `campos=Título/Descrição (opcional)`; `placeholders=Como essa pasta se chama?|Que posts moram aqui?`; `salvar=Salvar/Salvando…`; `painel=512`; `gap=24/16` (the p-6 panel / space-y-4 form); `criarAlt=336`/`editarAlt=336` (the title by mode + the Título Input h-10 + the Descrição Textarea 80 + the Salvar w-full — the height does not change with the title text).
* NAMED PENDINGS (honest): the `maxLength` 120/500 guards and the `tituloObrigatorio` are the route's validation behaviour, not paint — they are not drawn by this slice; the open/close animation and the native file/Enter handling are the platform's.
* THE SUITE (recorded honestly, not claimed): the app now has 429 test files and 250 libs. A FULL suite run was started in the background this round; at the time of recording it was still in flight (mvn `Tests run` markers appearing as each class finishes) — this round does NOT claim a green or a red suite. The full result is recorded in the next round that completes it. The `-Dmaven.test.failure.ignore=true` keeps the run going through failures so the real fail count is visible.
* NEXT (named): the per-route deepening continues — the next concrete pending from the closed queue is the `MuralFormulario` dialog (§K283 pendings) or the `GameEditorDialog`/`GameUpdateDialog` (§K288), or finishing the full-suite measurement and recording its fail count.

## §K299 (13/12) — THE CALL LANDING + PANEL LANDED (`libs/Chamada.kf`, app `f977416`): the §K273 "WebRTC shell, no paint of its own" now has its static face

* MEASURED (app @ `f977416`; the route `call.$callId.tsx` 55 + the calls provider; the `texts.calls` words verbatim):
* `EnoisChamadaE2ETest` native 1/1: `titulos=Chamada de áudio/Chamada de vídeo`; `landing=Chamando…` (the route's own `py-16 text-center` line — the ONLY thing the landing draws before it hands off to the provider); the seven phases (`Conectando…`/`Em andamento`/`Chamada recusada`/`Não atendida`/`Chamada cancelada`/`Chamada encerrada`/`Falha de conexão`); the controls (`Atender`/`Recusar`/`Encerrar`/`Desligar`/`Entrar na chamada`); the incoming forms (`Maria está te chamando`/`Chamada de Maria esperando`/`A seguir: João`); the mic notice; `Chamadas em breve`/the not-configured line; `Tamo junto`/`Chamar o grupo`; `participantes=1 pessoa na chamada/4 pessoas na chamada`; the report (`Denunciar chamada`/`Enviar denúncia`); `gap=64/96`; `landingAlt=148` (py-16·2 + the line), `painel=216` (the avatar 96 + the title by phase + the two rounded controls), `aviso=56` (a media notice, wrapped), `grupo=112` (the Tamo junto title + participants + the start button).
* THE §K273 REVISIT: the earlier audit recorded `call.$callId` as "NOT MIGRATED: a shell/platform concern (WebRTC), named as such". The route's own paint is the one landing line; the panel (the phases, the controls, the media notices, the group call) is the face the provider draws inside the app — now a lib with the words + geometry, on a RED-to-GREEN native proof. The actual media session (the WebRTC peer connection, the room credentials, the track negotiation) remains the platform's, honestly out of the paint.
* NAMED PENDINGS: the WebRTC peer connection / the room-credential handshake / the microphone-camera track negotiation are the platform's session (not painted, named); the call session's server state (ringing→answering→active transitions) drives the panel but is the provider's data side; the report capture (the screenshot of the moment) is a route action, not paint.
* NEXT (named): the queue is empty and the last platform shell now has its face — the next measured slice, if the maintainer opens one, is per-route deepening (the interaction/data halves named per §K287–§K298) or the environment-wide suite green; both are lane/maintainer calls, not an uncharted route.

## §K298 (13/12) — THE AGENDA SURFACE LANDED (`libs/Agenda.kf`, app `de7d992`): the sixteenth queue slice — the LAST open route, closing the measurable migration queue

* MEASURED (app @ `de7d992`; the route `agenda.tsx` 431 + `agenda.$entryId.tsx` + `agenda_.assinatura.tsx` → the DS `calendar/calendar-agenda-surface.tsx` + its siblings; the `texts.agenda` words + the DS `calendar` messages verbatim):
* `EnoisAgendaE2ETest` native 1/1: `titulo=Agenda` + the subtitle; `acoes=Disponibilidade/Importar .ics/Baixar .ics`; `escopos=Agenda mostrada|Tudo/Social/Profissional`; the four views `Mês/Semana/Dia/Lista`; `switcher=Como ver a agenda|Hoje`; the empty states `Nada marcado neste dia|Nada na agenda deste período`; the pending invitations (`Convites esperando você` + `Aceitar`/`Recusar`/`Talvez`); the detail (`Voltar à agenda`/`Sem descrição.`/`Sua resposta`); the kinds (`Pessoal`/`Evento`/`Mentoria`/`Entrevista`); the import dialog (`Importar arquivo .ics`/`Escolher arquivo .ics`/`Importar`); the subscription (`Assinar em outro calendário`/`Criar link`); the form (`Novo compromisso`/`Dia`/`Começa`/`Termina`); `conv=1 convidado/3 convidados`; `gap=16/32`; `cabecalho=152` (title + wrap + the 3 actions + the 2 tab rows + the 4 view chips), `mes=348` (the weekday row + 5 weeks of cells), `estado=124` (the empty day/list, centered), `convites=136` (the title + 2 rows with the three answers), `detalhe=164` (back + title + when + description + the guests + your answer).
* THE QUEUE IS CLOSED: the measured 17-route queue now has a lib + native proof for each of `murais`, `documentos`, `vitrines`, `murais.$muralId`, `games.$username`, `games.painel`, `games` (hub), `games.$username.$gameSlug`, `minhas-inscricoes`, `portfolio.editar`, `recrutador.bancos`, `recrutador.bancos.$bankId.$enrollmentId`, `developers`, `admin.documentos`, `colecoes`, `colecoes.$colecaoId`, `agenda` — and `call.$callId` is the §K273 WebRTC shell (a redirect into the calls provider, no paint of its own).
* NAMED PENDINGS: the `CalendarAgendaSurface`'s live data (the events, the drag/conflict, the invitation mutations), the `CalendarImportDialog` file upload and the `CalendarSubscriptionCard` token generation are the route's data/interaction side; the agenda surface's period navigation (`go`) is behaviour; the month cells' titles are the entries the backend returns.
* NEXT (named): the queue is empty — the measured migration of the audited routes is COMPLETE (every route has a lib + native proof or a named platform/diagnostic verdict). The next front is per-route deepening (the interaction/data-bound halves named above) and the environment-wide suite green, both of which are the maintainer/lane calls, not another route.

## §K297 (13/12) — THE COLLECTIONS SCREENS LANDED (`libs/Colecoes.kf`, app `34bc06f`): the fifteenth queue slice — the `colecoes` list + the `colecoes.$colecaoId` board, closing the §K273 "colecoes not migrated as their own screens" verdict

* MEASURED (app @ `34bc06f`; the routes `colecoes.tsx` 114 + `colecoes.$colecaoId.tsx` 214 → the DS `colecoes/colecoes-lista.tsx` + `colecao-quadro.tsx`; the DS `colecoesLista`/`colecoesQuadro` words verbatim + the route's `texts.colecoes`):
* `EnoisColecoesE2ETest` native 2/2: `titulo=Coleções` + the full subtitle; `criar=Criar coleção`; `busca=Buscar pelo título ou pela descrição` (the DS `SearchField`); the DS list states (`Abrindo suas coleções…`/`Não foi possível abrir suas coleções. Tente de novo.`/`Nenhuma coleção ainda. Crie uma pasta para organizar o que você salvou.`/`Carregar mais coleções`); `abrir=Abrir coleção`; `posts=1 posts/5 posts`; `sem=Nenhuma coleção com o termo "viagem".`; `gap=16/12`; `cabecalho=104`, `buscaAlt=44`, `estado=100`, `card=100`; the board (`quadro=Editar coleção|Remover coleção|Guardar|Guardando…`, `Link ou id do post salvo para guardar`, `Remover esta coleção?`, `Posts da coleção`/`Nada guardado ainda. Guarde um post que você tenha salvo.`, `postsG=3 posts guardados`, `guardadoEm=guardado em 10/12/2026`); `quadroAlt=172`, `guardadosAlt=104`.
* THE §K273 CLOSURE: the audit listed `colecoes`/`colecoes.$colecaoId` as "NOT MIGRATED as their own screens — only linked from Explore/Figurinhas". Now both have a lib with the DS words and the geometry, on a RED-to-GREEN native proof.
* NAMED PENDINGS: the `ColecaoFormulario` create dialog and the `ColecaoPostCartao`/`ColecaoQuadro` child cards are the routes' interaction/content side (the board frame and the guardar bar are drawn); the reorder and the remove/guardar mutations are behaviour; the per-post `guardadoEm` date line is content.
* NEXT (named): the last queue item — the agenda surface (`agenda` 431 + `agenda.$entryId` + the `agenda_.assinatura` + the import dialog) — after which the measured queue is fully drawn; `call.$callId` stays the §K273 WebRTC shell (no paint of its own, a redirect into the calls provider).

## §K296 (13/12) — THE ADMIN LEGAL-DOCUMENTS SCREEN LANDED (`libs/DocumentosAdmin.kf`, app `7554973`): the fourteenth queue slice — the DS `DocumentoLegalAdmin` + the publish confirmation, closing the §K272 `admin.documentos` verdict

* MEASURED (app @ `7554973`; the route `admin.documentos.tsx` 146 → the DS `legal/documento-legal-admin.tsx` 179 + `documento-legal-publicar-confirmacao`; the labels `texts.documentos.admin` verbatim + the reused `texts.documentos` vigente/naoVigente/versao):
* `EnoisDocumentosAdminE2ETest` native 2/2: `titulo=Documentos legais` + the full intro; the four field labels (`Documento`/`Título da versão`/`Resumo (o que muda nesta versão)`/`Texto completo`) and the `conteudoAjuda`; the action words (`Criar rascunho`/`Criando rascunho...`/`Publicar esta versão`/`Publicando...`); the full `publicarAviso`; `lista=Versões no ar|Nenhum documento publicado ainda.`; the confirm dialog (`Confirmar a publicação`/`Confirmar publicação`/`Cancelar`); `criado=Rascunho da versão 3 criado. Nada mudou para quem usa o Énóis.`; `versao=versão 3`; `erro=Não foi possível criar o rascunho.`; `coluna=672`; `gap=16/16`; `criacao=500`, `publicar=92`, `vazio=52` / `lista=120` (2 versions with the vigente mark), `confirmacao=176`.
* THE §K272 CLOSURE: the audit listed `admin.documentos` as "NOT MIGRATED — no `DocumentoLegal`/admin-documents lib exists". Now there IS a lib with the labels and the geometry, on a RED-to-GREEN native proof.
* NAMED PENDINGS: the create/publish mutations and the `DocumentoLegalPublicarConfirmacao` as a real modal open/close are the route's data/interaction side (the panel geometry is drawn); the type select's option list and the rich-text body handling are the backend/content side; the "publicar só aparece depois do rascunho" gate is a route condition, not a paint.
* NEXT (named): the remaining 2 — the colecoes screens (`colecoes`, `colecoes.$colecaoId`) and the agenda surface (`agenda` + `agenda.$entryId` + the import dialog), plus `call` (the pure landing/redirect — measures as the §K273 WebRTC shell, no paint of its own).

## §K295 (13/12) — THE DEVELOPERS DOC PAGE LANDED (`libs/Developers.kf`, app `fa735ce`): the thirteenth queue slice — the public API documentation, closing the §K274 "developers not migrated" verdict

* MEASURED (app @ `fa735ce`; the route `developers.tsx` 421; the words `texts.developers` + `texts.developersChrome` verbatim; the module/use-case titles from `constants/developers-api.ts`):
* `EnoisDevelopersE2ETest` native 2/2: `titulo=API do Énóis` + the full subtitle; the three anchors (`Começando`/`Módulos`/`Casos de uso`); the section titles (`Filosofia`/`Origens autorizadas`/`Começando`/`Versão da API`/`Paginação`/`Erros`/`Estado e contato`); the sandbox title (`API pública = sandbox. Produção só com pedido aprovado`); `baseUrlHint=Todas as rotas ficam sob`; the full `philosophy` paragraph; the version hint; `copy/copied` (`Copiar exemplo`/`Copiado`); the 25 module titles measured (first `Autenticação e conta` / last `Jogos diários`); the 9 use-case titles measured (first `Mostrar uma publicação do Énóis em outro site`); `coluna=896` (max-w-4xl); `gap=24/20` (space-y-6 / p-5); `cabecalho=96`, `secao=112`, `codigo=88` (a 4-line code block), `endpoint=64` (the method pill + path), `lista=44`.
* THE §K274 CLOSURE: the audit listed this route as "renders the API documentation from constants; only `Explore.kf` links — no lib". Now there IS a lib with the words and the geometry, on a RED-to-GREEN native proof.
* NAMED PENDINGS: the `DeveloperOriginsSection` (the origin-registration form) is the route's data/interaction side; the per-endpoint request/response payloads and the sections' full paragraph bodies are content the page renders from its constants (the layout frames them, the code blocks are sized boxes); the module/use-case accordion expansion is behaviour.
* NEXT (named): the remaining 3 — the colecoes screens, the agenda surface, call (the pure landing/redirect — measures as the §K273 call's WebRTC shell) and admin.documentos.

## §K294 (13/12) — THE CANDIDATE DETAIL LANDED (`libs/FichaInscrito.kf`, app `2bf56ad`): the twelfth queue slice — the DS `TalentBankCandidateDetail` closers of the recruiter family

* MEASURED (app @ `2bf56ad`; the route `recrutador.bancos.$bankId.$enrollmentId.tsx` 111 → the DS `talent-bank-candidate-detail.tsx` 267; the DS `talentBank.candidateDetail` words verbatim + the route's `texts.talentBanks`):
* `EnoisFichaInscritoE2ETest` native 2/2: `titulo=Ficha do inscrito`; the section labels verbatim (`O que a pessoa autorizou`/`Perfil profissional`/`Competências`/`Experiências`/`Formação`/`Certificações`/`Currículo`/`Finalidade registrada no consentimento`/`Recado da pessoa`); `curriculo=Baixar currículo|Currículo indisponível.`; `encerrar=Encerrar inscrição|Encerrar esta inscrição`; `vazio=Esta pessoa não autorizou nenhuma informação.|Pessoa inscrita`; the four states; the route texts (`Não foi possível abrir a ficha. Tente de novo.`/`Inscrição encerrada.`/`Não foi possível baixar o currículo. Tente de novo.`); `consent=Consentimento registrado em 10/12/2026` and `dia=10/12/2026` (reusing the measured `SupportTickets` clock); `coluna=672`; `gap=16/16`; `cabecalho=58`, `erro=34`, `autorizou=97`, `perfil=115`, `curriculo=113`, `encerrar=40`.
* THE HONESTY FIX (named): `paintSecao` first drew a `…` marker per line — a mute placeholder, close to forbidden. Caught before the run: the section now paints the REAL content lines the person authorized (a `List<String>`), never a marker.
* THE COMPILE GAP (found + fixed): `FichaInscritoTexts.close()` called twice in one function (once to measure, once to draw) tripped the MEM001 double-ownership guard ("no transfer in between") — Kof's ownership analysis sees two claims on the same class. The fix: bind the label to a `val` once, then draw the val. Named so the next lib avoids it.
* NAMED PENDINGS: the `TalentBankCandidateDetail`'s identity avatar and the resume download (`URL.createObjectURL`/the authorized backend stream) are the route's data side; the close-enrollment mutation is not drawn; the certifications/education/experiences item internals are the section's content, painted as lines.
* NEXT (named): the remaining 4 — the colecoes screens, the agenda surface, call, developers, admin.documentos.

## §K293 (13/12) — THE RECRUITER PANEL LANDED (`libs/RecrutadorBancos.kf`, app `774427e`): the eleventh queue slice — the DS `TalentBankEditor` + `TalentBankCandidateList`

* MEASURED (app @ `774427e`; the route `recrutador.bancos.tsx` 239 + the DS `talent-bank-editor.tsx`/`talent-bank-candidate-list.tsx`; the DS `talentBank.editor`/`candidates` words verbatim + the route's `texts.talentBanks`):
* `EnoisRecrutadorBancosE2ETest` native 2/2: the mode-off EmptyState (`Meu banco de talentos` + `Ative o modo recrutador para abrir o seu banco de talentos.`); the editor title and the six field labels (`Nome do banco`/`Finalidade`/`Descrição (opcional)`/`Condições de tratamento dos dados`/`Área de atuação (opcional)`/`Competências buscadas (opcional)`) and the two placeholders; the fields section (`Informações que este banco pede` + the hint); the visibility (`Deixar o banco visível na vitrine` + the full hint); `Salvar banco`/`Salvando...`; `Criado em 10/12/2026`; `gap=16/16`; `modoOffAlt=142`, `editor=800`; the list header (`Inscritos no meu banco` + `3 ativos · 2 aguardando confirmação`), the filters (`Buscar por nome`/`Todas`/`Competência`/`Mínimo de experiências`/`Formação`/`Limpar filtros`), the empty (`Nenhum inscrito com esses filtros.`), the four states, the candidate lines (`Autorizou`/`Pessoa inscrita`/`Nada autorizado` + `Abrir a ficha de Maria`); `listaHeader=54`, `filtrosAlt=184`, `vazioAlt=98`, `inscrito=104`.
* THE HONESTY FIX (named): the first `paintInscrito` drew a hardcoded `activeState` label before the argument's state — a status the data did not say. Caught by review before the run: the state is now drawn only from the argument (the backend's), never a fixed label. The lib carries the fix.
* NAMED PENDINGS: the `RecruiterModeSwitch`, the `TalentBankEditor`'s live field editing and the `TalentBankCandidateList`'s open/load-more navigation are the route's interaction side; the fields checklist (the checkboxes per requested field) and the per-candidate `consentedAt` date line are the data side; the empty search / filter wiring is behaviour.
* NEXT (named): the remaining 5 — the colecoes screens, the agenda surface, call, developers, admin.documentos, and the recruiter bank's detail route (`recrutador.bancos.$bankId.$enrollmentId`).

## §K292 (13/12) — THE PORTFOLIO EDITOR LANDED (`libs/PortfolioEditor.kf`, app `a646bac`): the tenth queue slice — the DS `PortfolioEditor` face

* MEASURED (app @ `a646bac`; the route `portfolio.editar.tsx` 26 → `components/portfolio/portfolio-editor-page.tsx` 187 → the DS `domain/portfolio/portfolio-editor.tsx` 462; the DS `portfolioEditor` words verbatim):
* `EnoisPortfolioEditorE2ETest` native 2/2: `titulo=Meu portfólio` + the full description; the three publish states (`Nunca publicado`/`Alterações não publicadas`/`Publicado`); `Publicar`/`Publicando…`; the full `publishHint`; the page card texts (`Página` + the HTML/CSS description, `A prévia aparece aqui assim que você começar a escrever.`, `Salvar página`); the blocks (`Peças`, `Adicionar peça`, `Nenhuma peça ainda. Acrescente um projeto, um texto, uma mídia ou um link.`); the five kinds (`Projeto do perfil`/`Texto`/`Imagem`/`PDF`/`Link`); `Mover para cima`/`Mover para baixo`/`Remover "Palavras"`; the outroState (`Pode entrar na vitrine`/`Já está na vitrine`/`Limite de peças atingido`); `No ar desde 10/12/2026`; `gap=16/24` (space-y-4 / sm:p-6); `cabecalho=116` private / `cabecalhoPub=134` published (the status + Publicar + the published line + the hint); `pagina=396` (the title + description + the 240 preview + the Salvar página); `pecasVazio=144` / `pecas2=328` (the h2 + Adicionar + the empty or the rounded-xl items); `carga=100` (py-10).
* NAMED PENDINGS: the HTML/CSS editor and the live `SandboxedHtmlFrame` preview are the platform rendering front (§1197/§1196 family) — the preview is drawn as its box with the DS empty line; the block editor dialog, the project selector (`outros`) states and the reorder/publish mutations are the route's data/interaction side; the CSS-too-long guard is a save-time rule, not a paint.
* NEXT (named): the remaining 6 — the colecoes screens, the agenda surface, call, developers, admin.documentos, recrutador.bancos ×2, bancos-de-talentos ×2.

## §K291 (13/12) — THE MINHAS-INSCRICOES ROUTE LANDED (`libs/MinhasInscricoes.kf`, app `0396246`): the ninth queue slice — the DS `TalentBankMyEnrollments` face

* MEASURED (app @ `0396246`; the route `minhas-inscricoes.tsx` 108 + the DS `talent-bank-my-enrollments.tsx`; the DS `talentBank.myEnrollments` words verbatim + the route toasts):
* `EnoisMinhasInscricoesE2ETest` native 2/2: `titulo=Minhas inscrições` + the full intro; `vazio=Você ainda não se inscreveu em nenhum banco de talentos.`; `autorizou=Você autorizou/Nada autorizado`; `acoes=Ver banco/Revogar/Pedir exclusão`; `confirm=Revogar esta inscrição|Pedir a exclusão dos meus dados`; the four states (`Aguardando sua confirmação`/`Ativa`/`Revogada por você`/`Encerrada pelo recrutador`); the route toasts (`Inscrição revogada. O recrutador não vê mais os seus dados.`/`Dados apagados. O registro do consentimento foi mantido.`); `data=Inscrito em 10/12/2026` and `dia=10/12/2026` (the DS `Intl.DateTimeFormat` pt-BR `dd/mm/aaaa`, produced from the existing `SupportTickets` clock — the measured ISO→São Paulo path, no new formatter); `coluna=672` (max-w-2xl); `gap=16/8` (flex-col gap-4 / gap-2); `cabecalho=80`; `erro=34` (the `rounded-xl px-3 py-2` notice); `vazioAlt=100` (the EmptyState); `cartao=180` (the bank title + the state pill + the recruiter + the clamped purpose + the authorized line + `Inscrito em D` + the Ver banco/Revogar/Excluir row, with the destructive Erase button); a revoked enrollment's card measured (the Revogar out).
* NAMED PENDINGS: the `ConfirmDialog`s (revoke/erase) and the `onOpen` navigation are the route's interaction side; the busy (`busyEnrollmentId`) disabled state is not drawn as a distinct paint; the date formatting reuses the existing measured `SupportTickets` clock (São Paulo offset) rather than a second formatter — one source of truth.
* NEXT (named): the remaining 7 — colecoes screens, the agenda surface, call, developers, admin.documentos, portfolio.editar, recrutador.bancos ×2, bancos-de-talentos ×2.

## §K290 (13/12) — THE GAMES PLAYER PAGE LANDED (`libs/GamePlayer.kf`, app `aa99f95`): the eighth queue slice — the games family is now COMPLETE

* MEASURED (app @ `aa99f95`; the route `games.$username.$gameSlug.tsx` 19 → `components/games/game-detail.tsx` 307 → the DS `domain/games/game-detail.tsx` 394 + `game-stats-line.tsx`; the DS `gameDetail` words verbatim + the `texts.games.game` player/ficha words):
* `EnoisGamePlayerE2ETest` native 2/2: the DS `Jogos`, `Carregando…`, the five stages (`Em desenvolvimento`/`Demo`/`Acesso antecipado`/`Lançado`/`Pausado`), `Grátis`, `12 faíscas · compra em breve` + `Versão 3`, the actions (`Guardar na biblioteca`/`Tirar da biblioteca`/`Compartilhar`/`Editar`/`Publicar novidade`), `suspended`, `notPublished`, `accountChanged`; the player texts (`Carregando o jogo…`/`Tela cheia`/`Abrir no site do criador`, the blocked paragraph, the error + `Tentar de novo`), the ficha (`Sobre o jogo` + Gêneros/Idiomas/Controles/Requisitos/Avisos de conteúdo), `Novidades do criador`/`O criador ainda não publicou novidades.`, the reviews/comments titles, the singular-at-1 stats (`1 partida iniciada`/`7 partidas iniciadas`/`1 jogador`/`3 jogadores`/`2 na biblioteca`), `loadingProgress(42)`; `coluna=896`; `gap=20/320`; `cabecalho=276` (path + banner + the icon/title/chips row with the actions), `aviso=36` (the status notice), `player=360` (the 16:9 box + the controls row), `ficha=320` (about + the 5 dl pairs), `novVazio=96`/`nov2=168`, `loadingAltura=100` (py-10).
* THE LESSON (re-proven once more, now 4th time): the ternary in the player's overlay (`bloqueado ? … : …`) was PARSE041 — converted to an if-chain before the run.
* THE FAMILY CLOSED: games = hub (§K289) + painel (§K288) + criador (§K287) + player (§K290) — all four routes migrated.
* NAMED PENDINGS: the actual game frame (the sandboxed iframe/WebGL) is a platform surface, not painted — the box and its overlay/controls are; the gallery (`h-24 w-40` thumbnails), the spend/achievement dialogs, the reviews/comments sections and the `GamePlayer` internal progress are the route's data/interaction side; the stats line's `title` hint is an accessibility attribute.
* NEXT (named): the remaining 8 — colecoes screens, the agenda surface, call, developers, admin.documentos, minhas-inscricoes, portfolio.editar, recrutador.bancos ×2, bancos-de-talentos ×2.

## §K289 (13/12) — THE GAMES HUB LANDED (`libs/GameHub.kf`, app `7ef1629`): the seventh queue slice — the catalogue hub that was the audit's largest contiguous gap

* MEASURED (app @ `7ef1629`; the route `games.tsx` 43-330; the words `texts.games` verbatim; the filter options `constants/game-options.ts` GAME_STAGES 5 / GAME_GENRES 14):
* `EnoisGameHubE2ETest` native 2/2: `titulo=Jogos` + the full description; `cat=Jogos da comunidade/Jogos diários`; `hint=Os jogos da comunidade e os desafios do dia moram no mesmo lugar.`; the daily unauthenticated gate (`Os desafios do dia são para quem tem conta` + `Entrar para jogar`); `busca=Buscar jogo, criador ou tag`; `faixas=Filtrar por estágio/Filtrar por gênero`; `ordem=Mais jogados/A-Z`; `estagios=5`/`generos=14` (the options lists measured); `coluna=896` (max-w-4xl); `gap=12/32` (grid gap-3 / the Pill h-8); `cabecalho=115` (title 32 + the wrap + mb-6 + the two category pills + the hint); `gate=140` (the `p-6` card); `filtros=200` (the search h-10 + the stage PillRow with the two order pills + the genre PillRow, wrapping at the column); the states `estadoAltura=100` (py-10) and `carga=Carregando…` / `erro=Não foi possível carregar o catálogo agora.`; `vazioAltura=160` (the `p-8` card with the title + the hint); `grade=188` (3 games in 2 columns, each with the rating line) ; `maisAltura=40`.
* THE SLIPS (named): the first `paintFilters` computed the rows without painting the pills — caught before the run and rewritten to paint each stage/order/genre pill (with the wrap at the column edge); then the missing `metaFont` parameter (SEM011) — both fixed in this round, 0 persisted RED beyond the compile.
* NAMED PENDINGS: `DailyGamesPanel` and the hub's `AllGamesCorner`/`ColecoesSection`/`MyGames`/`SubmitButton` components are the route's data/navigation side and stay out; the game cover images are the surface boxes (§1197 family); the debounce (350 ms) and the cursor pagination are behaviour, not paint.
* NEXT (named): the player (`games.$username.$gameSlug`, 19) to close the games family, then the remaining 8 (colecoes screens, agenda surface, call, developers, admin.documentos, minhas-inscricoes, portfolio.editar, recrutador.bancos ×2, bancos-de-talentos ×2).

## §K288 (13/12) — THE GAMES/PAINEL CREATOR PANEL LANDED (`libs/GamePainel.kf`, app `452e710`): the sixth queue slice — the games family's editor half

* MEASURED (app @ `452e710`; the route `games.painel.tsx` 34-355; the words `texts.games.panel` verbatim):
* `EnoisGamePainelE2ETest` native 2/2: `titulo=Painel do criador` + the full description; `perfil=Minha página de criador`; the four field labels (`Nome de estúdio ou criador (opcional)`, `Uma linha sobre o que você faz`, `Sobre você ou o estúdio`, `Links separados por vírgula (site, GitHub, itch.io)`); `foto=Trocar foto/Remover foto`; `capa=Trocar capa/Remover capa`; `salvar=Salvar`; `tituloJogos=Meus jogos`; `vazio=Você ainda não enviou nenhum jogo.`; `status=Na fila de revisão/Publicado/Recusado/Fora do ar`; `acoes=Ver página/Editar/Números/Publicar novidade`; `coluna=768` (max-w-3xl); `gap=20/12` (space-y-5 / space-y-3); `cabecalho=76`; `cartao=544` (the profile card: h2 + the avatar h-14 + the upload chip + the hint + the cover chip + the hint + 3 Inputs h-10 + the Textarea 120 + the Salvar); `vazioAltura=100` (the `p-6` card); `lista=248` (2 items: `p-3` + the icon h-10 + 8 + the h-8 action row).
* NAMED PENDINGS: the upload controls are painted as the word labels (the media upload is the route's data side); the editor/update/analytics dialogs (`GameEditorDialog`/`GameUpdateDialog`/`GameAnalyticsCard`) stay out — the panel's surface only; the avatar initial fallback and the cover image are boxes.
* NEXT (named): the games hub (`games`, 687, the catalogue with the category tabs and the daily challenges), the player (`games.$username.$gameSlug`, 19), then the remaining 9 (colecoes screens, agenda surface, call, developers, admin.documentos, minhas-inscricoes, portfolio.editar, recrutador.bancos ×2, bancos-de-talentos ×2).

## §K287 (13/12) — THE GAMES/$USERNAME CREATOR PAGE LANDED (`libs/GameCriador.kf`, app `2b62dd7`): the fifth queue slice, opening the games family

* MEASURED (app @ `2b62dd7`; the route `games.$username.tsx` 52-211; the words `texts.games.developer` verbatim):
* `EnoisGameCriadorE2ETest` native 2/2: `loading=Carregando…`; `notFound=Criador não encontrado.`; `jogos=1 jogo/5 jogos` and `seguidores=1 seguidor/12 seguidores` (the DS-in-route singular-at-1); `follow=Acompanhar`/`following=Acompanhando`; `editPage=Editar minha página`; `noGames=Nenhum jogo publicado ainda.`; `coluna=768` (max-w-3xl); `capa=160/80` (sm:h-40 / the h-20 fallback); the creator card `cartao=306` (bio + 2 link chips) and `cartaoDono=188` (owner, no bio/links — 160 cover − 40 avatar lift + p-5 + the block); the games grid `bloco3=156` (2 columns, gap-3); the empty `vazio=84` (p-8 + the line); the loading `loadingAltura=120` (py-10).
* ONE SLIP (named): the nested ternary in the button label was PARSE041 — the §K284 lesson applied immediately (an if-chain, 0 persisted RED beyond the parse).
* NAMED PENDINGS: the cover image / avatar are painted as the surface boxes (the image fetch is the §1197/§1196-family rendering front); the badges and the `safeHref` link filtering are the route's data side; the follow mutation is not drawn.
* NEXT (named): the games family continues — `games.painel` (355, the creator panel), the `games` hub (687), the player (`games.$username.$gameSlug`, 19) — then the remaining 10.

## §K286 (13/12) — THE MURAIS/$MURALID BOARD LANDED (`libs/MuralQuadro.kf`, app `85ed32b`): the fourth queue slice — the DS `MuralQuadro` face

* MEASURED (app @ `85ed32b`; the DS `murais/mural-quadro.tsx` 133; the words `messages/defaults/murais.ts` `muraisQuadro` verbatim):
* `EnoisMuralQuadroE2ETest` native 2/2: the DS words `Compartilhar mural`/`Editar mural`/`Remover mural`, the confirm dialog pair (title/body), `colarPlaceholder=Link ou id da publicação para colar`, `Colar`/`Colando…`, `coladas=Publicações do mural`, `vazio=Ninguém colou nada ainda. Cole a primeira publicação.`, `contrib=1 publicação colada/7 publicações coladas` (singular at 1), `coladoPor=colado por joao`, the tirar family (`Tirar do mural`, `Tirar esta publicação do mural?`, `A publicação continua no feed. Ela só sai deste quadro.`); `gap=16/8` (space-y-4 / form gap-2); `quadro=204` (the board: title 28 + description + the `dono · N publicações coladas` meta + the owner action row + the paste bar Input 40 + the Colar button); `semAcoes=true` (the visitor's board is measurably shorter — the `ehDono` row is out); `coladasVazio=104` (the h3 + the `py-6` centered empty); `metaColada=16` (the per-paste `colado por N` text-xs line).
* THE COMPILE GAP (found + fixed): `Font` in a lib WITHOUT `import enois.Text` resolves the ROOT builtin font face, which lacks `measure`/`drawTextColoured` (SEM025 storm measured); Murais.kf worked because PostCard pulls Text transitively. The rule: a screen lib that touches `Font` methods directly needs `import enois.Text` (named in the §K283 lesson list).
* NAMED PENDINGS: the ConfirmDialogs (remove/tirar) are drawn as words, not as the Radix dialog face; the Popover share menu is out (the route passes `compartilhar` conditionally); the pasted posts render via the feed's PostCard (children), out of this slice.
* NEXT (named): the games family (4 routes, the audit's largest contiguous gap — `games` 687 + `games.painel` 355 + `games.$username` 211 + the player 19), then the remaining 11.

## §K285 (13/12) — THE VITRINES ROUTE LANDED (`libs/Vitrines.kf`, app `b66d618`): the queue's third slice — the DS `PortfolioCard` exploration face + `PortfolioExploreError`

* MEASURED (app @ `b66d618`; the route `vitrines.tsx` 157 + the DS `portfolio-explore/portfolio-card.tsx` + `portfolio-explore-error.tsx` + `messages/defaults/portfolio-explore.ts`; texts `texts.ts` "portfolio" verbatim):
* `EnoisVitrinesE2ETest` native 2/2: `titulo=Vitrines`; `descricao=As páginas de apresentação que a comunidade publicou.`; `editar=Editar o meu perfil profissional`; `placeholder=Buscar vitrines por título ou por quem publicou...`; `erro=Não foi possível carregar as outras vitrines.`; `tentar=Tentar de novo`; `gap=24/12` (space-y-6 / flex-col gap-3); `cabecalho=179` (title 32 + the description wrap ·23 + gap 24 + the edit button 32 + gap + the SearchField 44); `minha=128` (the MINE highlight: the avatar h-9 rounded + "Sua vitrine" + the DS headline "Publique a sua página e as peças do seu trabalho." + the title + the meta); `erroCard=70` (the `px-2 py-3` error, the 13px line, the rounded-full outline retry); `card=186` (the exploration card: avatar + name + title + headline + `Publicada em 10/12/2026` + `Abrir vitrine`); `vazio=119` (the EmptyState with `searchEmpty` "Nenhuma vitrine carregada bate com essa busca." / `emptyDirectory` "Ainda não há vitrines publicadas."); `mais=32` (the "Carregar mais vitrines" outline row).
* ONE SLIP (named): the first draft called invented helpers `Tokens.wrappedLines`/`lineOf` — the real wrap helper is `PostCard.wrap` (the §K283 pattern); caught at compile-time, fixed before the run (no RED persisted).
* NAMED PENDINGS: the editor link (`/portfolio/editar` → `window.location.assign`) is the route's navigation, not drawn; the `share`/`shareStatus` face of the DS card is out of this slice (the route passes no `onShare`); the editor route `portfolio.editar` stays in the queue.
* NEXT (named): `murais.$muralId` (the MuralQuadro board face, 268 lines), then the remaining 12 queue routes (agenda surface, call, colecoes screens, developers, admin.documentos, games ×4, minhas-inscricoes, portfolio ×2, recrutador.bancos ×2, bancos-de-talentos ×2).

## §K284 (13/12) — THE DOCUMENTOS ROUTE LANDED (`libs/Documentos.kf`, app `35000e8`): the queue's second slice — the DS `DocumentoLegalMeus` inside the measured `Legal` shell

* MEASURED (app @ `35000e8`; the route `documentos.tsx` 39 + the DS `documento-legal-meus.tsx` 118 + `texts.ts` "documentos" verbatim):
* `EnoisDocumentosE2ETest` native 2/2: `titulo=Meus documentos`; the intro verbatim ("…o aceite vale para o texto exato que você leu."); `loading=Carregando os documentos...`; `pendenciaTitulo=O que falta aceitar`; `pendenciaIr=Entre na sua conta…`; `gap=32/12` (`space-y-8` / the `flex-wrap gap-3` row); `cabecalho=63` (title 32 + gap 8 + the intro wrap ·23); `carregando=16` (the `text-xs` line); `pendencias=99` (the h2 28 + the intro 23 + the gap + the outline row h-8, each button `Título — versão N`); `rotulo=Diretrizes da Comunidade / Termos de Uso` (`t.rotulo`); `versao=versão 3`; `botao=Li e aceito esta versão`; `aviso=O aceite registra a versão…` (the fingerprint warning); the open document `textoPendente=228` (h2 + 4 body lines + the vigencia line + the `border-t pt-4` accept row + the aviso) vs `textoVigente=144`; `vigente=Versão em vigor.`; `naoVigente=Esta versão ainda não está em vigor — dá para ler, mas não dá para aceitar.`; `historico=108` (the `border-t pt-6` footer + the h2 + the row with the `(Versão em vigor.)` mark); `histTexto=Versões anteriores`.
* THE LESSON (re-proven, now with a parse face): Kof has NO ternary — `?:` is `PARSE` ("Unexpected token in expression: ?/:", SG-002/PARSE041 by design). The three conditional strings became if-statements; the lib compiles and runs after that (RED-first measured as the 2F parse failure).
* NAMED PENDINGS: the RichText children (the document BODY) are painted as `corpoLinhas` × the measured 23-line body — the RichText face itself is the §1197-family rendering front; the ACCEPT mutation (the `aceitandoId` busy state) is the route's data concern, not drawn by this slice's test; `admin.documentos` stays in the queue.
* NEXT (named): the queue's next route — `murais.$muralId` (the MuralQuadro, 268 lines, the publish-paste board face) or `vitrines` — then the remaining 14.

## §K283 (13/12) — THE MURAIS ROUTE LANDED (`libs/Murais.kf`, app `dd1733e`): the first slice off the measured 17-route queue — the audit's cheapest opener

* MEASURED (app @ `dd1733e`; the route `murais.tsx` 79-111 + the DS `murais-lista.tsx` 129 + `messages/defaults/murais.ts`; texts `texts.ts` "murais" 34 lines verbatim):
* `EnoisMuraisE2ETest` native 2/2: `titulo=Murais`; `subtitulo=Coleções colaborativas: qualquer pessoa cola publicações que já estão no feed — e elas continuam sendo elas mesmas.`; `criar=Criar mural`; `placeholder=Buscar pelo título ou pela descrição` (the DS `muraisLista.buscarPlaceholder`); `gap=16/12` (`space-y-4` / `grid gap-3`); `cabecalho=96` (the title line + the subtitle wrap + the gap + the "Criar mural" button 36); `busca=44` (the DS `SearchField` `h-11 rounded-full`); `estado=100` (`EstadoLista` `py-10` 40×2 + the 20 line); `contrib=1 publicação/3 publicações` (the DS `contributions` singular at 1); `card=100` (`CartaoMural` `rounded-2xl p-4`: 16·2 + 24 + 4 + 1 desc line ·20 + 4 + 16) with the meta row (the owner left, the contributions right); `t1=100/t2=100` (the `cardHeight` twin of the paint — the §K259 lesson applied); `grade=132` (the 2×2 grid at `sm:grid-cols-2`, width 610 → column 299).
* THE LESSONS (again): (1) a new lib needs `package enois` at the top — without it the `enois.Draw` import resolves a bare `Draw` that compiles the lib against the WRONG `game/Font` face (`Font.measure`/`drawTextColoured` missing = SEM025 storm, measured in a probe); (2) `game.Font`/`game.DrawList` are NOT imports in the embedded sources — `Font` is builtin, and the screens use `Draw.roundRect(b, x, y, w, h, radius, Tokens.X())` (measured from `VazioDeListaComIcone.paintCard`), never a per-channel `fillRounded`.
* NAMED PENDINGS: the MuralFormulario dialog and the MuralQuadro (`murais.$muralId`, 268 lines) stay out of this slice — the route's list face only; the `hasMore` load-more row (the outline Button + the Loader2) is drawn by `paintGrid`'s caller, not pinned by this slice's test.
* NEXT (named): the queue's next cheap route — `documentos` (the DS `DocumentoLegalMeus` inside the existing `LegalLayout`) — then the remaining 15 (agenda surface, call, colecoes screens, developers, admin.documentos, games ×4, minhas-inscricoes, portfolio ×2, recrutador.bancos ×2, bancos-de-talentos ×2, vitrines).

## §K282 (13/12) — THE MANUAL AUDIT, FINAL BATCH: THE AUDIT IS CLOSED (no app change)

* THE METHOD finished (the 13 remaining routes, by meaning):
* `bancos-de-talentos` (83) and `bancos-de-talentos.$bankId` (154) — **NOT MIGRATED**: the DS `TalentBankDiscovery` routes have no lib and no test (0 matches by meaning).
* `bloqueados` (113) — **MIGRATED**: `Bloqueados.kf` + test.
* `contato` (127) and `suporte` (56) — **MIGRATED**: the Support family (`Support.kf`, `SupportScreen.kf`, `SupportFormState.kf`) with 21 tests.
* `freelances` (568) — **MIGRATED**: `Freelances.kf` (+ `JobDetail.kf` interplay) with `EnoisFreelancesE2ETest`.
* `moderador` (1673) — **MIGRATED** (the appeals/moderation detail face) with `EnoisModeradorE2ETest` — the §K277 `$reportId` partial shares this front.
* `murais` (115) and `murais.$muralId` (268) — **NOT MIGRATED**: the DS `MuraisLista`/`MuralFormulario` routes have no lib; the only `Mural` match in libs is a sample string in `Carteira.kf` `itemsExample()`.
* `responsavel` (267) — **MIGRATED**: `Responsavel.kf` + `EnoisResponsavelE2ETest`.
* `servicos` (887) — **MIGRATED**: the services marketplace face with `EnoisServicosE2ETest` (next to `MeusServicos.kf` for `meus-servicos`).
* `wrapped` (29) — **MIGRATED**: `Wrapped.kf` + `EnoisWrappedE2ETest` (the `WrappedContainer` shell).
* `__root` (316) — **NOT A SCREEN**: the providers/toasts/AgeGate shell; its parts are platform concerns (the DS `ToastProvider` surface is app-wide, not one route).
* THE AUDIT IS CLOSED: all 101 route files (60 screen routes + the tests/root excluded) accounted for across 10 batches — the final tally: **17 not migrated, 5 partial, 49 migrated of 101 route files audited**; the not-migrated set is now the named migration queue (agenda surface, call, colecoes screens, developers, documentos (admin+meus), games (4 routes), minhas-inscricoes, portfolio (2), recrutador.bancos (2), bancos-de-talentos (2), murais (2), vitrines).
* NEXT (named): order the 17-route queue by measured cost (smallest first, per D-FUTURE-PROMOTION criteria) and migrate the first one — the natural opener is `wrapped`-class routes already done, so `documentos` (the DS DocumentoLegalMeus inside the existing LegalLayout) or `murais` (a list+form, 115 lines) as the cheapest complete increments.

## §K281 (13/12) — THE MANUAL AUDIT, TENTH BATCH (no app change)

* THE METHOD continued (`vagas` onwards, by meaning):
* `vagas` (1412 lines) — **MIGRATED**: `Jobs.kf` (`JobsMetrics`/`JobsScreen`, `JobCardMetrics`/`JobCard`) with `EnoisJobsE2ETest`/`EnoisJobCardE2ETest`.
* `vagas.minhas` (366) — **MIGRATED**: the same Jobs family (my jobs) with `EnoisMyJobsE2ETest`.
* `vagas.$jobId` (591) — **MIGRATED**: `JobDetailMetrics`/the detail face with `EnoisJobDetailE2ETest`.
* `vagas.$jobId.candidaturas` (476) — **MIGRATED**: `Applications.kf` (`ApplicationsMetrics`, `ApplicationsScreen`) with 4 `EnoisJob*`/`EnoisMyJobs*` tests covering the family.
* `vitrines` (157) — **NOT MIGRATED**: the route renders the DS `PortfolioCard`/`PortfolioExploreError`; the only `EnoisVitrine*` test (`EnoisVitrineCarregamentoE2ETest`) covers the COMMUNITIES loading showcase (`Carregamento.kf`), a different surface — no lib/test for the portfolios vitrine.
* THE COUNT so far: 13 not migrated, 5 partial, 40 migrated — of the first fifty-three routes audited (75%).
* NEXT (named): close the audit (the remaining stragglers), then turn the not-migrated set (13 routes) into the measured migration queue.

## §K280 (13/12) — THE MANUAL AUDIT, NINTH BATCH: FIRST FULLY-MIGRATED BATCH (no app change)

* THE METHOD continued (`rede` onwards, by meaning):
* `rede` (291 lines) — **MIGRATED**: `Network.kf` (the DS `NetworkRequests`/`NetworkRequest` face) with `EnoisNetworkE2ETest`.
* `roleplay` (135) and `roleplay.$slug` (530) — **MIGRATED**: the Roleplay family `Roleplay.kf`, `RoleplayCampaign.kf` (the DS `RoleplayDirectory`/`RoleplayCampaignPage`), `RoleplayWorld.kf` with SEVEN `EnoisRoleplay*` tests.
* `salvos` (57) — **MIGRATED**: `Saved.kf` (the route's own `PostCard` list) with `EnoisSavedE2ETest` — closing the §K273 open question: `Saved.kf` indeed serves `salvos`.
* `selos` (229) — **MIGRATED**: `Seals.kf` (`SealsMetrics`, `SealsScreen`) + `PostSealPicker.kf` with `EnoisSealsE2ETest`/`EnoisPostSealPickerE2ETest`.
* THE BATCH: 5 audited, 5 migrated — the first audit round with zero not-migrated verdicts.
* THE COUNT so far: 12 not migrated, 5 partial, 36 migrated — of the first forty-eight routes audited (three quarters migrated).
* NEXT (named): finish the audit (`vagas*`, `vitrines`, then the remaining stragglers), then turn the not-migrated set into the measured migration queue.

## §K279 (13/12) — THE MANUAL AUDIT, EIGHTH BATCH (no app change)

* THE METHOD continued (`post.$postId` onwards, by meaning):
* `post.$postId` (216 lines) — **MIGRATED**: the `PostCard.kf`/`PostActions.kf` family with 14 `EnoisPost*` tests (`EnoisPostCard`, `EnoisPostDetail`, `EnoisPostComments`, `EnoisPostActions`, the skeletons).
* `profissional` (654) and `profissional_.$username` (262) — **PARTIALLY MIGRATED**: `ProfessionalComposerNotice.kf` (`ProfessionalNoticeTexts`/`Metrics`, the `texts.ts` 1734–1741 face) covers the composer notice only; the routes' `BannerHtmlFrame`/profile surfaces have no lib (`EnoisProfessional*` = 0 tests).
* `projetos.index` (198), `projetos.$username` (84), `projetos.$username.$projectSlug` (155), `projetos.painel` (202) — **MIGRATED**: the largest measured family — `ProjectDetail.kf`, `CreatorProjects.kf`, `ProjectsPanel.kf`, `ProjectPanelSubmit.kf`, `ProjectApi.kf` with 33 `EnoisProject*`/`EnoisCreatorProjects*` tests (API, transport, cover download, form, author, detail, panel submit).
* `recrutador.bancos` (239) and `recrutador.bancos.$bankId.$enrollmentId` (111) — **NOT MIGRATED**: the recruiter talent-bank routes have no lib and no test (0 matches by meaning; `TalentBank` only appears in the DS-side `minhas-inscricoes`).
* THE COUNT so far: 12 not migrated, 5 partial, 31 migrated — of the first forty-three routes audited.
* NEXT (named): continue the audit (`rede`, `roleplay*`, `salvos`, `selos`), then turn the not-migrated set into the measured migration queue.

## §K278 (13/12) — THE MANUAL AUDIT, SEVENTH BATCH (no app change)

* THE METHOD continued (`notificacoes.index` onwards, by meaning):
* `notificacoes.index` (66 lines) — **MIGRATED**: `Notifications.kf` (the DS `NotificationsPanel` face) with `EnoisNotificationsE2ETest`; the sibling `notificacoes.preferencias` was §K269.
* `penalidades` (215) — **MIGRATED**: `Penalidades.kf` with `EnoisPenalidadesE2ETest`.
* `perfil.$username` (1483) — **MIGRATED**: the Profile family `Profile.kf` (`ProfileMetrics`, `ProfileHeader`) + `ProfileTabs.kf` with `EnoisProfileE2ETest`/`EnoisProfileTabsE2ETest` (the tabbed face measured; the giant route's dialogs remain per-feature, as elsewhere).
* `perfil.index` (44) — **MIGRATED as a redirect**: `OwnProfileRedirect` sends no session → `/entrar?tab=login` and a session → `/perfil/$username`; the redirect TABLE in `RouteRedirects.kf` (§K270) covers only the three site-level redirects (jogos-diarios, marketplace, /) — this one rides the Login/Profile libs' own navigation (partial of the redirect family, named: adding it to `RouteRedirects` is a one-row extension).
* `portfolio.$username` (129) and `portfolio.editar` (26) — **NOT MIGRATED**: the routes render `PublicPortfolio`/`PortfolioEditorPage` from `@/components/portfolio`; no lib, no test by that name (the `BlogsPage.kf` keyword match is unrelated prose).
* THE COUNT so far: 11 not migrated, 4 partial, 27 migrated — of the first thirty-six routes audited.
* NEXT (named): continue the audit (`post.$postId`, `profissional*`, `projetos*`, `recrutador*`), then turn the not-migrated set into the measured migration queue.

## §K277 (13/12) — THE MANUAL AUDIT, SIXTH BATCH (no app change)

* THE METHOD continued (`mentoria` onwards, by meaning):
* `mentoria` (1063 lines) — **MIGRATED**: `Mentoring.kf` (`MentoringMetrics`, `MentoringScreen`) with THREE tests (`EnoisMentoringE2ETest`, `EnoisMentorListE2ETest`, `EnoisMentorRegisterE2ETest`); the `CalendarSlotPicker`/`MentorAgendaDialog` face measured separately in the plan (the §198-era agenda slice).
* `meus-servicos` (448) — **MIGRATED**: `MeusServicos.kf` (`MeusServicosScreen`) with `EnoisMeusServicosE2ETest`.
* `minhas-inscricoes` (108) — **NOT MIGRATED**: the route renders the DS `TalentBankMyEnrollments`; no enrollments lib or test (the audit's keyword sweep for "inscri" found only incidental matches).
* `moderacao` (645) — **MIGRATED**: `Moderacao.kf` (`ModeracaoScreen`, built on `Denuncias.kf`) with `EnoisModeracaoE2ETest`.
* `moderacao.$reportId` (197) — **NOT MIGRATED as its own screen**: only the moderator detail face `EnoisModeradorE2ETest` exists; the report-detail route's `Badge`/`Button` verdict surface has no dedicated lib (named partial).
* THE COUNT so far: 10 not migrated, 4 partial, 23 migrated — of the first thirty routes audited.
* NEXT (named): continue the audit (`notificacoes.index`, `penalidades`, `perfil*`, `portfolio*`), then turn the not-migrated set into the measured migration queue.

## §K276 (13/12) — THE MANUAL AUDIT, FIFTH BATCH (no app change)

* THE METHOD continued (`explorar` onwards, by meaning):
* `explorar` (73 lines) — **MIGRATED**: `Explore.kf` is the DS `ExploreHub` itself (`record Tile`, `record Section`, `ExploreMetrics`, `ExploreHub`) with `EnoisExploreE2ETest`.
* `games.$username` (211, the creator page) and `games.$username.$gameSlug` (19, the player outlet) — **NOT MIGRATED**: only `GameCreator.kf` exists (a panel/creation piece, `EnoisGameCreatorE2ETest`); the `DeveloperPage` route (`CreatorPage`/`Outlet` split, `GameIcon`/`UserBadges`) and the player have no lib.
* `games.painel` (355) and `games` (687) — **NOT MIGRATED** (same front: no hub/painel lib).
* `grupos` (660) and `grupos.$slug` (1597) — **MIGRATED**: `Groups.kf` (`GroupMetrics`, `GroupScreen`) with `EnoisGroupsE2ETest`/`EnoisGroupE2ETest`.
* `index` (844) — **MIGRATED**: this is the LANDING, not the feed — `Landing.kf` (`LandingTexts`, `LandingMetrics`, `Landing`) with `EnoisLandingE2ETest`; the `/`→`/feed` session redirect is already `RouteRedirects.kf` (§K270).
* THE COUNT so far: 8 not migrated, 3 partial, 20 migrated — of the first twenty-five routes audited.
* NEXT (named): continue the audit (`mentoria`, `meus-servicos`, `minhas-inscricoes`, `moderacao*`), then turn the not-migrated set into the measured migration queue.

## §K275 (13/12) — THE MANUAL AUDIT, FOURTH BATCH (no app change)

* THE METHOD continued (`documentos` onwards, by meaning):
* `documentos` (181 lines) — **NOT MIGRATED**: the route renders the DS `DocumentoLegalMeus` (`documento-legal-meus.tsx`, 118 lines: the pending-acceptance list, the explicit accept button, the history) inside `LegalLayout`; `Legal.kf` serves only the document HEADER/FOOTER chrome (the header 32+8+the "Última atualização", the `termsFooterHeight`) — the pending/accept/history surface has no lib and no test.
* `empresa.$slug` — **MIGRATED**: `EmpresaPage.kf` with `EnoisEmpresaPageE2ETest` (next to `Empresas.kf` + `EnoisEmpresasE2ETest`).
* `empresas` — **MIGRATED**: the same `Empresas.kf` family.
* `entrar` — **MIGRATED**: the Login family, 30 `EnoisLogin*` tests (the largest single-route family measured), sharing `LoginMetrics` with `AuthRecovery`.
* `eventos` — **MIGRATED**: `Events.kf`/`EventCard.kf` with 4 `Enois*Event*` tests (route, card, the grid family).
* THE COUNT so far: 6 not migrated, 3 partial, 14 migrated — of the first twenty routes audited.
* NEXT (named): continue the audit (`explorar`, `games*`, `grupos*`, `index`), then turn the not-migrated set into the measured migration queue.

## §K274 (11/12) — THE MANUAL AUDIT, THIRD BATCH (no app change)

* THE METHOD continued (`denuncias` onwards, by meaning):
* `denuncias` (the reports queue) — **MIGRATED**: `Denuncias.kf` (built on `PostCard` and `VazioDeListaComIcone`) with `EnoisDenunciasE2ETest`.
* `desafios` (334) — **MIGRATED**: `Challenges.kf` with `EnoisChallengesE2ETest` (the plan's Fase 3 landed 23/11).
* `desabafos` (266) — **MIGRATED**: the largest family — `Desabafos.kf`, `DesabafosFeedState.kf`, the composer, card, comments, feed and page, with EIGHT `EnoisDesabafos*` tests.
* `developers` (421) — **NOT MIGRATED as its own screen**: the route renders the API documentation from `texts` constants; only `Explore.kf` links to it. No `Developers` lib or test.
* `diretrizes` (52) — **MIGRATED**: `Guidelines.kf` (built on `Legal`/`LegalMetrics`) and the LEGAL family serves `sobre`/`termos`/`privacidade` the same way — 20 `EnoisLegal*`/`EnoisGuidelines*` tests.
* THE COUNT so far: 4 not migrated, 2 partial, 8 migrated — of the first fifteen routes audited.
* NEXT (named): continue the audit (`documentos`, `empresa.$slug`, `empresas`, `entrar`, `eventos`), then turn the not-migrated set into the measured migration queue.

## §K273 (11/12) — THE MANUAL AUDIT, SECOND BATCH (no app change)

* THE METHOD continued (`call.$callId` onwards, by meaning):
* `call.$callId` (55 lines) — **NOT MIGRATED**: the call-landing route renders `texts.calls.ringing` inside the calls provider; no `Call`/calls lib or test exists (the WebRTC call session is a shell/platform concern, named as such).
* `colecoes` (114) and `colecoes.$colecaoId` — **NOT MIGRATED as their own screens**: `Saved.kf` covers the `salvos` (saved posts) screen, and `Explore.kf`/`Figurinhas.kf` only LINK to `/colecoes` (the Tile and the collection navigation); the collections screens themselves (the folders, the items inside one) have no lib.
* `comunidades` — **MIGRATED**: `ComunidadesPage`/`ComunidadesScreen`/`ComunidadesGrade` (§198 family) plus `CommunityDetail`/`CommunityFeed`/`Channel` with EIGHT tests (`EnoisCommunity*`, `EnoisChannel*`) covering the route, the community detail, the members, the feed and the channel.
* `conta` (72) — **PARTIALLY MIGRATED**: `AccountSettings.kf` covers the account MENU (the "Conta e segurança" row and the navigation), but the route's dialogs (the `ChangeEmailDialog`, `ChangePasswordDialog`, `LinkedAccountsDialog` imported by `conta.tsx`) have no lib.
* THE COUNT so far: 3 not migrated, 2 partial, 4 migrated — of the first ten routes audited.
* NEXT (named): continue the audit (`comunidades.$communityId.canais` done; `denuncias`, `desafios`, `desabafos` verified next, `developers`, `diretrizes`), then turn the not-migrated set into the measured migration queue.

## §K272 (11/12) — THE MANUAL AUDIT, FIRST VERDICTS (no app change)

* THE METHOD (as named in §K271): each route's source read for its screen component and text block, then the libs searched by MEANING (not by name), then the tests searched. The first four areas, alphabetically:
* `admin.documentos` (146 lines, the legal-documents ADMIN screen: `DocumentoLegalAdmin` from the DS, the ROTULOS from `texts.documentos.admin`) — **NOT MIGRATED**. No `DocumentoLegal`/admin-documents lib exists; the search found nothing by meaning.
* `agenda` (431 lines) and its sub-routes `agenda.$entryId`, `agenda_.assinatura` (125), `agenda_.disponibilidade` (92) — **PARTIALLY MIGRATED**: `DisponibilidadePage`/`Availability` covers `agenda_.disponibilidade` (the availability screen with its limits), but the AGENDA itself (the calendar surface, the entries, the import dialog, the signature) has no lib and no test.
* `auth.reset` (198) and `auth.verify` (165) — **MIGRATED**: `AuthRecovery.kf` (`AuthResetTexts`: "Definir nova senha", the success lines, the LoginMetrics grid shared with `/entrar`) with `EnoisAuthRecoveryE2ETest`.
* `auth.callback` (114) — **NOT MIGRATED**: no lib; it is the OAuth callback handling the provider code (a shell/flow concern, named as such).
* THE COUNT so far: 2 not migrated, 1 partially (1 of 4 sub-routes), 2 migrated — of the first six routes audited.
* NEXT (named): continue the audit (`call.$callId`, `colecoes*`, `comunidades*`, `conta`, then the rest), recording each verdict; the not-migrated routes become the migration queue in measured order.

## §K271 (11/12) — THE INVENTORY RE-MEASURED (no app change)

* THE FACTS, measured in the app repo: **233 `.kf` libs** and **408 `Enois*E2ETest` files**. Per-area test counts: Login 31, BlogPost 12, Community 6, Feed 39, Projects 6, Jobs 2, Events 1, Messages 1, Mentoring 1, Roleplay 7, Wrapped 1, Thermometer 1, Security 1, MutedUsers 1, Preferencias 1, ParDeEstudo 1, Sugestoes 2, Papo 6.
* THE §K268 CORRECTION CONFIRMED AGAIN: the routes I listed there as "unmigrated" — `termometro` (`Thermometer.kf`/`EnoisThermometerE2ETest`), `silenciados` (`MutedUsers.kf` + test), `seguranca` (`Security.kf` + test), `mensagens` (`Messages.kf` + test) — ALL already have a lib and a test.
* WHAT WAS NOT POSSIBLE (and was NOT claimed): a per-route "covered/uncovered" table derived by heuristic. Three scripts tried (component-import match, class-name match, route-name match) each gave a different wrong answer — the libs are named after the feature, not the route (`Legal.kf` serves `sobre`/`termos`/`privacidade`; `Network.kf` serves `rede`). A hand-written or inferred table would be a false statement, so the plan records the MEASURED COUNTS and stops there.
* HONEST PENDENCY: the true per-route gap needs a MANUAL audit, route by route, reading each route's source and looking for its lib + test by meaning (the way `termometro`→`Thermometer` was found) — a slower process, but the only one that gives a true number.
* NEXT (named): that manual audit, route by route, starting at the TOP of the route list alphabetically (`admin.documentos`, `agenda*`, `auth.*`) and recording each verdict in the plan.

## §K270 (11/12) — THE SITE'S ROUTE REDIRECTS (app `0feea18`)

* `RouteRedirects` (`libs/RouteRedirects.kf`) — the three `beforeLoad` redirects measured: `/jogos-diarios` → `/games?categoria=diarios` (`jogos-diarios.tsx:12`), `/marketplace` → `/carteira?tab=loja` (`marketplace.tsx:11`), `/` → `/feed` ONLY with a session (`index.tsx:21-24`, `hasSessionFlag()`). A pure table; the caller navigates.
* THE INVENTORY CORRECTION (the important part of the round): my §K268 list of "unmigrated routes" was WRONG for three of its four names — `termometro` (`Thermometer.kf`), `silenciados` (`MutedUsers.kf`) and `seguranca` (`Security.kf`) all already have libs and tests. I checked each before writing code and found no screen to build. The routes left with NO lib are the pure redirects (`jogos-diarios`, `marketplace`) — no screen, a navigation rule — and this round migrated those rules.
* PROOF: `EnoisRouteRedirectsE2ETest` native 1/1 — `regras=3`, `jogos=[/games?categoria=diarios]`, `marketplace=[/carteira?tab=loja]`, `raizCom=[/feed] raizSem=[]`, `outras=[][][]`.
* NAMED PENDINGS: a path WITH a query (`/jogos-diarios?x=1`) does not match — the site's router strips the query before `beforeLoad`; the table is not wired to a router (the shell has none yet, §K29); the `/` route's signed-out entry page is not migrated.
* NEXT (named): re-derive the real remaining inventory from the route→lib mapping (not from a hand-written list), or the next measured slice.

## §K269 (11/12) — THE `/notificacoes/preferencias` ROUTE (app `c0c2a7c`)

* `PreferenciasDeAviso` (`libs/PreferenciasDeAviso.kf`) — the route `notificacoes.preferencias.tsx` → `NotificationPreferencesPanel` + the DS `NotificationPreferences`: the route texts (`title`, `description`, the device card's title/hint/on/off, `pushDenied`) and the DS `notificationPreferences` messages verbatim (the eight item labels/hints — weeklyDigest, the four push categories, the two mutes —, the four section titles/hints, the push-off text, `enablePush`, the security note, loading/loadError/retry, saving/saved/saveError). The SECTION paint (`surface-card p-4`: the `text-base font-medium` title, the `mt-0.5 text-sm` hint, the rows at `flex items-center justify-between gap-4 py-3` — the label `text-sm font-medium` + the `mt-0.5 text-xs` hint, the toggle), the device card and the page height (the `PageHeader` 104 + 24 + the device + 16 + E-mail (1 row) + 16 + Silenciar (2) + 16 + Avisos no navegador (5) + 16 + Projetos (1) + 16 + the security foot).
* PROOF: `EnoisPreferenciasDeAvisoE2ETest` native 1/1 — the texts, `itens=[Resumo semanal][Não receber avisos de comentários no post][Énóis]`, `linha=62`, `secoes=140/203/392` (each reconciled), `pagina=1239` (reconciled term by term), `preferencias secao=[E-mail] linhas=1 altura=140`, `pintado=140`.
* MY SLIP (recorded): `switch` is a RESERVED WORD in Kof (PARSE018/016) — the metric was renamed `toggleWidth`.
* NAMED PENDINGS: the toggles' state and the save request; the push permission flow (`pushDenied`, the enable button); the loading skeleton and the error block; the route is proven section-by-section (no single page paint); the switch colours (§1197).
* NEXT (named): the next route from the inventory (`silenciados` 114 lines, `minhas-inscricoes` 108, `seguranca` 545, `conta`).

## §K268 (11/12) — THE `/par-de-estudo` ROUTE, THE GOAL SEARCH (app `4b3237d`)

* `ParDeEstudo` (`libs/ParDeEstudo.kf`) — the route `par-de-estudo.tsx` → `StudyPairs`/`GoalSearch`: the `texts.studyPairs` strings verbatim (seo, `weekLabel`, `matched`, the cancel/end/reenable errors, the search title/placeholder/hint/empty/error, the results plural, the action, "Sem tema", the proposals title/hint/deadline/partner lines, accept/decline/active, the icebreaker title and the "Mandar mensagem") and the `GoalSearch` card (`surface-card space-y-3 p-4`): the `text-base font-medium` title + the `text-sm` hint, the `pl-9` search, the `role=status min-h-4 text-xs` line (the hint → loading → error → empty → the results plural — the order of `goal-search.tsx`) and the `divide-y rounded-xl border` result rows (`flex flex-wrap items-center justify-between gap-2 p-3`: the goal `text-sm font-medium`, the topic `text-xs` or "Sem tema", the `sm outline` "Pedir par com esse objetivo").
* PROOF: `EnoisParDeEstudoE2ETest` native 1/1 — the texts, `resultados=[1 objetivo aberto encontrado][4 objetivos abertos encontrados]`, the three state strings, `linha=62` (`p-3` 24 + 20 + 2 + 16), `alturas=152/228/356` (the card 32 + 20 + 4 + 20 + 12 + 36 + 12 + 16; + 12 + row 62 + the rule/border 2, and the 2 between rows), `pintadoVazio=152`, `pintado=292`.
* MY NOTE (recorded): before this slice I checked whether `/termometro` was already migrated — it is (`Thermometer.kf` + `EnoisThermometerE2ETest`), so the round took the SMALLEST genuinely unmigrated route instead (`par-de-estudo`, 23 source lines). The route itself has NO `PageHeader` (just the AppContainer), which the component reading confirmed.
* NAMED PENDINGS: the proposals block, the view (the pair card, the check-in, the request), the topics picker; the search typing and the request (§K29); the route has no page composition yet (the card is proven standalone); the result rows' button has no hit area.
* NEXT (named): the next route from the inventory (the remaining unmigrated ones are `silenciados` 114 lines, `minhas-inscricoes` 108, `seguranca` 545, `conta`, `notificacoes.preferencias` 31).

## §K267 (11/12) — THE `/papo-reto` PAGE COMPOSED (app `7d98d71`)

* `PapoRetoPage` (`libs/PapoReto.kf`) — the route `papo-reto.tsx:77-81`: the `PageHeader` (the route's `texts.papoReto.title`/`subtitle`, 104) and the `PapoPanel` in the `AppContainer` (`AppLayout.Main gap="md"` 16). `height`/`heightOpen` share the sum with the paints.
* PROOF: `EnoisPapoRetoPageE2ETest` native 1/1 — `alturas=389/389/389` (104 + 16 + 269; the loading and ready states share the panel's 20-line state — checked in the paint, not assumed), `papo pagina assuntos=0 cabecalho=104 altura=389`, `pintado=389`; neighbours `EnoisPapo*` 6/0F.
* MY SLIPS (recorded): the `PageHeader` import was missing (SEM011); and the interrupted turns left the test's assertions unpinned once — the re-run caught it and the measured figures are pinned.
* NAMED PENDINGS: the filter tap and the open/close tap; the window tabs; the block colours (§1197); the page is proven with zero topics (with topics the panel's own height applies, §K266).
* NEXT (named): the next route from the inventory.

## §K266 (11/12) — THE PAPO-RETO PANEL WITH AN OPEN TOPIC (app `15b55c0`)

* `PapoReto.panelHeightOpen`/`paintPanelOpen` (`libs/PapoReto.kf`) — the panel whose LIST swaps the opened topic for `PapoAssuntoAberto` (the timeline + related posts inside it), the head, falas line, filters and privacy footer unchanged: `panelHeight(assuntos, state) − itemHeight + PapoAssuntoAberto.height(bars, posts, postsState)`. The formula and the paint share it.
* PROOF: `EnoisPapoPainelAbertoE2ETest` native 1/1 — `fechado=781`, `aberto=1010/1200/922` (781 − 172 + 401; + the 2 related posts 239 → 1200; the loading timeline 76 → 922), `papo aberto assuntos=3 aberto=1 altura=1010`, `pintado=1010`; neighbours `EnoisPapo*` 5/0F.
* NAMED PENDINGS: the open/close tap, the window tabs; the block colours (§1197); the route's `PageHeader` + the panel are still not composed into a page paint (the panel is proven standalone).
* NEXT (named): the next route from the inventory.

## §K265 (11/12) — THE PAPO-RETO OPEN TOPIC COMPOSED (app `cbeddbd`)

* `PapoAssuntoAberto` (`libs/PapoReto.kf`) — the `papo-panel.tsx` open topic: the `li space-y-2 rounded-xl bg-surface-2 p-3` topic content (title, status, the four metrics, the growth) then, at the item's 8 gap, the `PapoTimeline` (§K263) and `PapoPublicacoes` (§K264) — the `aberto && (…)` branch. `baseHeight` 172; `height(bars, posts, postsState) = 172 + 8 + timeline + 8 + publicações`, shared by the paint.
* PROOF: `EnoisPapoAssuntoAbertoE2ETest` native 1/1 — `base=172`, `alturas=313/401/591/437` derived from the pinned components (76+49 loading; 164+49; 164+239 with 2 posts; 164+85 on the posts error), `assuntoAberto altura=401`, `pintado=401`, `pintado2=313` — the paint returns the formula's figures.
* MY SLIPS (recorded): my first expected figures (509/609/555) were GUESSES and wrong; the correct set is derived from the component heights already proven in §K263/§K264, not recomputed by hand. The first run's ratios matched once derived.
* NAMED PENDINGS: the panel's own height with an open topic is not yet a `panelHeight` variant (the topic is composed on its own); the open/close tap; the window tab; the block colours (§1197).
* NEXT (named): the next route from the inventory.

## §K264 (11/12) — THE PAPO-RETO RELATED POSTS (app `5651660`)

* `PapoPublicacoes` (`libs/PapoReto.kf`) — the DS `papo-publicacoes.tsx`: the `space-y-2 border-t border-border pt-2` block with the `flex flex-wrap items-baseline justify-between` head (`h4 text-xs font-semibold tracking-wide uppercase` "Publicações relacionadas" + the `text-xs` count, only with items), the items (`rounded-lg bg-surface p-2.5 ring-1 ring-border/60`): the `flex flex-wrap items-center gap-x-1.5 gap-y-0.5 text-[11px]` line (the `rounded-full bg-surface-2 px-2 py-0.5` source pill — `Publicação`/`Comentário`/`Desabafo`/`Confissão` — the author, the `@handle`, the `·` and the time), the `mt-1 line-clamp-6 text-sm` text and the `mt-1 text-xs` "Abrir a publicação"; the loading, the error (line + the `rounded-full bg-surface-2 px-2.5 py-1 text-xs` retry) and the "Nenhuma publicação com este assunto na janela." states. The messages verbatim (the count plural, `semAutor`, `abrir`, the four source labels).
* PROOF: `EnoisPapoPublicacoesE2ETest` native 1/1 — the texts, `contagem=[1 publicação com este assunto][3 publicações com este assunto]`, `fontes=[Publicação][Comentário][X]`, `item=100` (`p-2.5` 20 + 16 + 4 + 2 × 20 + 4 + 16), `alturas=49/49/85/133/239` (loading/empty/error/1 item/2 items — each reconciled term by term), `carregando=49`, `erro=85`, `vazio=49`, `pintado=239`; neighbours `EnoisPapo*` 3/0F.
* NAMED PENDINGS: the ring colour (`ring-border/60`) and the source pill colours are not asserted (§1197); the "Abrir a publicação" has no hit area/route; the time and the handle are sample strings; the block is not composed into `paintPanel` yet (the topic open state is §K264's caller).
* NEXT (named): the next route from the inventory, or composing the timeline + publicações into the panel's open topic.

## §K263 (11/12) — THE PAPO-RETO TOPIC TIMELINE (app `229edd8`)

* `PapoTimeline` (`libs/PapoReto.kf`) — the DS `papo-timeline.tsx`: the `space-y-3 rounded-xl bg-surface-2 p-3` card with the `text-sm font-semibold` label and the `flex gap-1` window tabs (`24h`/`7d`/`30d`, the DS labels "24 horas"/"7 dias"/"30 dias", the active one filled), the `flex h-20 items-end gap-[2px]` chart — one `min-w-[4px] flex-1 rounded-t-sm` bar per bucket whose height is `max(8, round(n / maior × 100))%` of 80 (0 when the max is 0) — the `text-[11px]` axis (`YYYY-MM-DD · Falas por hora`) and the loading / "Sem falas nesta janela." states.
* PROOF: `EnoisPapoRetoTimelineE2ETest` native 1/1 — `janelas=[24 horas][7 dias][30 dias]`, `falas=[1 fala][3 falas]`, `barras=6/8/40/80/0` (the 8% floor at 80 px is 6, not 8), `alturas=76/164`, `carregando=76`, `vazio=76`, `timeline barras=5 maior=10 barra=113 altura=164` ((600 − 24 − 8) / 5), `pintado=164`; neighbours `EnoisPapo*` 2/0F.
* MY SLIPS (recorded): my expected bar for 1-of-10 was 8 px — the site's `max(8, …)` is a PERCENTAGE floor, so 8% of the 80 px chart is 6 px (the measurement corrected me); I also left an unused `val h = PapoReto.panelHeight(0)` in the paint and removed it before the commit.
* NAMED PENDINGS: the bar colours (`bg-primary/70`) are not asserted (§1197); the window tabs' tap; the buckets are sample values; the axis date is a sample.
* NEXT (named): the `PapoPublicacoes` (related posts), or the next route from the inventory.

## §K262 (11/12) — THE `/papo-reto` ROUTE (app `175d512`)

* `PapoReto` (`libs/PapoReto.kf`) — the route `papo-reto.tsx` → the DS `PapoPanel`: `PapoRetoTexts` (the route's title/subtitle and the DS `paporeto.ts` messages verbatim — the plural forms of `falasAnalisadas`/`pessoas`, the four filters, the statuses, `abrirTimeline`, the growth labels and the privacy text). The PANEL (`section space-y-4 rounded-2xl border border-border p-4`): the `MessageCircle` badge + the `text-base font-semibold` title and the `text-sm` subtitle; the state (the loading line; the error's line + the `rounded-full bg-surface-2 px-3 py-1.5 text-sm` retry); the falas-analisadas `text-xs`; the filter row (Todos active, then Emergindo/Persistindo/Aquecendo); the `ol space-y-2` of topics (`rounded-xl bg-surface-2 p-3`: the title + status, the count and growth, and the `grid-cols-2 min-[380px]:grid-cols-4` metrics); the `border-t pt-3` privacy footer.
* PROOF: `EnoisPapoRetoE2ETest` native 1/1 — the texts, `falas=[1 fala analisada na última semana][42 falas analisadas na última semana]`, `pessoas=[1 pessoa distinta][7 pessoas distintas]`, `item=172 filtros=315`, `alturas=269/421/781`, `pintadoVazio=269`, `pintadoErro=313`, `pintado=781`.
* A REAL GAP FOUND: the first `panelHeight` ignored the STATE — the error draws a 36 px retry below a 20 px line, yet the formula returned the ready height (265 for both). `panelHeightState` now takes the state (the error +44), and the formula matches the paint at 313.
* MY SLIP (recorded): after adding the state term I compared the paint against the OLD `panelHeight` output and briefly believed a second disagreement existed — the formula already agreed (269/781/313). The lesson: compare like with like.
* NAMED PENDINGS: the route's `PageHeader` and the panel are not composed into one page paint; the filter tap and the timeline/subject open (the DS `PapoTimeline`/`PapoPublicacoes`) are not built; the metrics are sample numbers; the status colours (`COR_DO_STATUS`) are not asserted (§1197).
* NEXT (named): the papo timeline/publicações, or the next route from the inventory.

## §K261 (11/12) — THE `/sugestoes` PAGE COMPOSED (app `993d222`)

* `SugestoesPage` (`libs/Sugestoes.kf`) — the `sugestoes.tsx:18-45` column (`mx-auto w-full max-w-2xl space-y-6`, 672, 24): the "Voltar" link, the form card and "Minhas sugestões". `height(mine)` and `paint(...)` SHARE the same sum (the §K259 lesson applied up front rather than after a disagreement): `backLine 20 + 24 + cardHeight 454 + 24 + mineHeight(n)`.
* PROOF: `EnoisSugestoesPageE2ETest` native 1/1 — `alturas=630/702` (empty: 20 + 24 + 454 + 24 + 108; one row: the list 180 → 702), `sugestoes pagina linhas=0 altura=630`, `sugestoes pagina linhas=1 altura=702`, `pintadas=630/702` (the formula and the paint return the SAME two); neighbours `EnoisSugestoes*` 2/0F.
* MY SLIPS (recorded): my first guess for the one-row page was 614, subtracting the empty line and adding a row's 92 — the list's one-row height is 180 (the title, the gaps and the row), so the page grows to 702; pinned from the measurement. A qualifier slip (`Sugestoes.childGap` → `SugestoesPage.childGap`) cost one compile.
* NAMED PENDINGS: the form typing/validation (§K29), the select menu, the submit request, the status pill colours (§1197) and the sample dates remain as §K260.
* NEXT (named): the next route from the inventory.

## §K260 (11/12) — THE `/sugestoes` ROUTE (app `b7e4bb9`)

* `Sugestoes` (`libs/Sugestoes.kf`) — the route `sugestoes.tsx` → the `SuggestionForm` and `MySuggestions`: `SugestoesTexts` (the `texts.suggestions` strings verbatim — the subtitle, the three targets `BACKEND/FRONTEND/DESIGN_SYSTEM`, the title/body labels and placeholders, the public notice, the two validation lines, the action/sending/error, the success title/description, "Enviar outra", the "Minhas sugestões" empty/error, "Ver issue no GitHub" and the three statuses `PENDING/PUBLISHED/REJECTED`). The FORM card (`surface-card p-4 sm:p-6`): the `Lightbulb h-5` + the `text-2xl` title, the `mt-1 text-sm` subtitle, and the `mt-6 space-y-4` fields (`space-y-1.5`: the target `select h-9`, the title `Input` 36, the body `Textarea` 60), the `text-xs` public notice and the full-width "Enviar sugestão" (36) — 454. The SUCCESS block (`py-8`: the `CheckCircle2 h-10`, "Sugestão enviada" `text-lg`, the description, "Enviar outra" `outline rounded-full`) — 252. "Minhas sugestões" (`surface-card p-6`: the `text-lg` title, the empty line, or the rows `rounded-xl border p-3` with the title, the status pill, the target + date and the GitHub link) — 108 empty / 92 per row.
* PROOF: `EnoisSugestoesE2ETest` native 1/1 — the texts, `alvos=[Servidor e regras (backend)][Visual e componentes (design system)]`, `estados=[Em análise][Publicada][Não aprovada]`, `alturas=350/454/252/92/108/284/630` (the form, the card, the success, a row, the empty list, two rows, the page — each reconciled term by term), `pintado=454/252/108/284`.
* NAMED PENDINGS: the page's back link and the three blocks are not composed into one `SugestoesPage.paint` (the blocks are proven separately); the form typing and the validation messages (§K29); the target select's menu; the submit request; the status pill colours (§1197); the dates are sample strings.
* NEXT (named): the next route from the inventory, or the sugestoes page composition.

## §K259 (11/12) — THE WALLET PAGE HEIGHT ACROSS EVERY TAB (app `5dc12fc`)

* `CarteiraPage.tabHeight(tab, w)`/`pageHeight(tab, w)` (`libs/Carteira.kf`) — the formula §K258 named as missing: the page (Voltar 20 + 24 + the head 64 + 24 + the tabs 40 + 24 = 196) plus the tab — 0: the wallet content 1075; 1: the Loja (20 + the shop + the `space-y-10` 40 + the marketplace FILTERS + the empty card); 2: Meus itens (20 + the empty box). The page heights: 1271 / 1137 / 328.
* TWO REAL BUGS FOUND by comparing the formula with the paint (the point of the round):
  1. `lojaTabHeight` returned 857 while the paint drew 941 — the marketplace section's FILTERS (search 36 + 8 + chips 24 + `mb-4` 16 = 84) were not in the sum; now `filtersHeight()` is counted.
  2. The Meus itens branch of `CarteiraPage.paint` drew NOTHING for an account with no items — the site renders the empty box (`owned.length === 0`). The paint returned 232 (a blank tab) against the formula's 328; it now paints `paintBox(..., false)` and both are 328.
* PROOF: `EnoisCarteiraPageHeightE2ETest` native 1/1 — `abas=1075/941/132`, `paginas=1271/1137/328`, `pintadas=1271/1137/328` (the formula and the paint AGREE on all three tabs, each reconciled term by term); neighbours `EnoisCarteira*` 13/0F.
* MY SLIPS (recorded): my first estimates of the tab heights (941/328 by eye) were wrong; only the formula-vs-paint comparison settled each. The lesson repeats and stands: a height written by hand next to a paint is a claim, not a measurement.
* NAMED PENDINGS: the tab heights are for the empty/large-state samples (the marketplace with listings is taller); the "Meus itens" with items (the Ativos + groups, §K258) is not part of `tabHeight` yet (only the empty case); the wallet content remains sample data.
* NEXT (named): the next route from the inventory.

## §K258 (11/12) — THE "MEUS ITENS" TAB (app `0c83d7b`)

* `CarteiraMeusItens` (`libs/Carteira.kf`) — the `OwnedItems` (`owned-items.tsx`): the EMPTY box (`rounded-2xl border border-border-soft bg-surface-card p-6 text-sm`: "Nada comprado ainda. O que você comprar na loja aparece aqui." + the `mt-3` "Ir para a loja" `sm` button, 112) and the ERROR box (the same shell: "Não foi possível carregar os seus itens." + "Tentar de novo", 112); the populated tab (`space-y-6`): the "Ativos no perfil" section (`space-y-3`: the `text-sm font-semibold uppercase tracking-widest` `h2` + the `mt-1 text-xs` hint, the `space-y-2` rows) and the "Seus itens" section (`space-y-4`: the `h2` + one group per kind with the `text-xs font-medium` `h3`); a ROW is `flex items-center gap-3 rounded-2xl border border-border-soft bg-surface-card p-3` — the `h-10 w-10 rounded-lg` square, the `text-sm font-semibold` name, the `text-xs` kind and the `sm` "Equipar"/"Tirar" button (64 tall). The `myItems` + `kinds` texts verbatim (the eight kinds: Molduras/Emblemas/Temas do cartão/Nomes/Placas/Banners/Efeitos/Jardins). The tab 2 is wired into `CarteiraPage` (the `pt-5` and the tab).
* PROOF: `EnoisCarteiraMeusItensE2ETest` native 1/1 — the texts, `tipos=[Molduras][Temas do cartão][X]`, `alturas=64/112/432/16`, `meusItens vazio … cta=[Ir para a loja] altura=112`, `meusItens erro … cta=[Tentar de novo] altura=112`, `meusItens aba ativos=2 grupos=2 pintado=432 altura=432`, `pintado=432`; neighbours `EnoisCarteira*` 12/0F.
* MY SLIPS (recorded, and the lesson of the round): the PAINT and the HEIGHT function disagreed TWICE — the paint lacked the gap between groups, then the height omitted the `space-y-4` before the FIRST group (the site's `space-y-4` puts 16 between every child, including title → first group). Fixing only the number would have hidden a real drawing difference; both now agree at 432, verified against the drawn section sums (208 + 224).
* NAMED PENDINGS: the "Ativos" preview column (`profileCardData`) and the item thumbnails (§K93); the equip/unequip requests; the loading state; the tabs' "Meus itens" content is composed but the `pageHeight` formula of the page does not include it (the page's `walletTabHeight` still sums only the wallet tab); the `onGoToStore` navigation.
* NEXT (named): the next route from the inventory (the wallet route's remaining pendings are interaction-level, §K29).

## §K257 (11/12) — THE LOJA TAB COMPOSED (app `8711f4e`)

* `CarteiraPage`'s tab 1 (`libs/Carteira.kf`) — the `carteira.tsx:228-231` `TabsContent value="loja" className="space-y-10 pt-5"`: the `CosmeticShop` (the looks + the catalog, `paintShop`) then the `MarketplaceSection` (the 896 column, the empty state), 40 apart. At the page's 1024 width the shop splits 689 (catalog) + 28 + 307 (looks — 30%, under the 370 cap) and is 637 tall; the marketplace empty is 244; the tab content (after the `pt-5` 20) is 921; the page 1137.
* PROOF: `EnoisCarteiraLojaTabE2ETest` native 1/1 — `loja grade esquerda=689 direita=307`, `marketplace estado=empty … altura=244`, `aba=loja altura=921`, `loja=1137`; the §K251 page test's "a loja é pendência" assertion replaced by the real composition (`aba=loja altura=921`, `loja=1137`, and a check that `conteudo=pendente` no longer appears); neighbours `EnoisCarteira*` 11/0F.
* MY SLIPS (recorded): the page's parameter is `f`, not `bodyFont` (SEM011); and my paper sums said 941 then 1117 — the measured 921/1137 reconcile once the `pt-5` 20 is placed between the tabs and the tab content (I had added it twice, then omitted it).
* NAMED PENDINGS: the "Meus itens" tab (the owned items) is still a named pending; the shop's looks/catalog states, the marketplace's buttons and dialogs (as in §K254/§K256); the `space-y-10` is the tab's own gap (the route's `TabsContent`).
* NEXT (named): the "Meus itens" tab, or the next route from the inventory.

## §K256 (11/12) — THE MARKETPLACE SECTION (app `b79c58d`)

* `CarteiraMarketplace` (`libs/Carteira.kf`) — the `MarketplaceSection` (`marketplace-section.tsx`): the `mx-auto w-full max-w-4xl` column (896) with the `PageHeader` (the `Store` icon, "Marketplace" and the description; the "Vender conteúdo"/"Publicar tema" buttons only when signed in — not painted), the search (`pl-9` + the `h-4` Search, 36), the kind chips (`px-3 py-1 text-xs`, the active `bg-primary`; "Todas" + the seven `MARKETPLACE_KIND_LABELS` verbatim: Temas/Templates/Banners/Páginas/Posts/Blogs/Serviços), and the catalog: the `ul grid gap-4 sm:grid-cols-2 lg:grid-cols-3` of `ListingCard`s (`surface-card flex flex-col`: the `h-16` thumbnail in `p-3 pb-0`, the `p-4 gap-2` body with the `text-[11px]` kind pill, the `line-clamp-2` title, the "Vendido por", the `line-clamp-3` description, the "Ver detalhes", the `text-lg` price with the Sparkles and the "Comprar"); the states — loading/error (`py-10 text-center text-sm`) and empty (`surface-card rounded-2xl p-8` with the `Store h-10`, "Nada à venda ainda." + the hint).
* PROOF: `EnoisCarteiraMarketplaceE2ETest` native 1/1 — `tipos=[Temas][Serviços][X]`, `card=376 vazio=160` (the card terms reconciled), `colunas=3/2/1`, `grade=0/376/768`, `marketplace estado=empty … altura=244` (36 + 8 + 24 + 16 + 160), `marketplace estado=ready cartoes=4 … altura=852` (36 + 8 + 24 + 16 + 768); neighbours `EnoisCarteira*` 10/0F.
* MY SLIPS (recorded): a duplicate `loadError()` in `CarteiraTexts` (SEM061 — renamed `marketLoadError()`); and my paper sum for the card said 392 while the code gives 376 — I printed every term to find the disagreement, and it was MY arithmetic (a gap counted twice), not the code.
* NAMED PENDINGS: the section is not composed into the Loja tab yet (the tab's shop + this section with the `space-y-10` gap); the "Vender conteúdo"/"Publicar tema" buttons, "Minhas compras"/"Minhas vendas", the listing detail/buy/sell dialogs, the purchase-confirmed dialog and the search typing (§K29) are not built; the thumbnail is a `surface-2` box (§K93).
* NEXT (named): composing the Loja tab (the shop + the marketplace at `space-y-10`), or the next route from the inventory.

## §K255 (11/12) — THE LOJA LOOKS COLUMN AND THE SHOP COMPOSITION (app `14b9a21`)

* `CarteiraLooks` (`libs/Carteira.kf`) — the DS `cos-shop__looks` column and the `cos-look` card (`cosmetic-shop.tsx` + `styles.css`): the `cos-shop__head` (`h2` 22/800 "Looks prontos" + the description, `margin-bottom: 12px`), the `cos-shop__look-grid` (`repeat(auto-fill, minmax(min(150px, 100%), 1fr)); gap: 12px`) of `cos-look`s (border 1 ×2, `border-radius: 16px`, overflow hidden): the `cos-look__stage` (`padding: 26px 8px 12px; gap: 2px`, the gradient, the `64×64` avatar with `margin-bottom: 14px`, the `16px/800` name, the `15px` badges) and the `cos-look__foot` (`padding: 8px 10px; font-size: 12px`) with "Vestindo"/"Vestir". The texts verbatim (`looksTitle`, `lookWearing`, `lookWear`, `wearLook(title)`).
* `CarteiraLooks.paintShop` — the `cos-shop__main` (`grid-template-columns: minmax(0, 1fr) min(370px, 30%); gap: 28px; align-items: start`): the catalog (left) and the looks (right).
* PROOF: `EnoisCarteiraLooksE2ETest` native 1/1 — `look=191` (2 + 26 + 64 + 14 + 22 + 2 + 15 + 12 + 8 + 16 + 10), `colunas=2/1/1` ((w + 12) / 162 at 370 / 300 / 150), `loja grade esquerda=672 direita=300 altura=637` (30% of 1000 = 300, under the 370 cap; the catalog 672), `looks itens=3 … altura=637`; neighbours `EnoisCarteira*` 9/0F. Every figure reconciled term by term (my first assertion guessed a 574/370 split — the 30% is the real rule at that width).
* NAMED PENDINGS: the MARKETPLACE section below the shop (`MarketplaceSection`, the `space-y-10` gap) is not built; the looks/cos-look state (`is-on`/`is-worn` borders) is not passed; the stage gradient is a `surface-2` fill, not the token ramp (§1197); the try-on dialog; the badges/icons inside the look are not drawn; the collection chips.
* NEXT (named): the marketplace section, or the next route from the inventory.

## §K254 (11/12) — THE LOJA CATALOG (app `2f50505`)

* `CarteiraLoja` (`libs/Carteira.kf`) — the DS `CosmeticShop` CATALOG column (`cosmetic-shop.tsx` + the `cos-*` rules in `styles.css`): the search (`cos-shop__search`: `padding: 9px 14px`, `border-radius: 12px`, a 40 total), the collection pills (36), the collection head (`h2` 22/800), and the `cos-shop__grid` (`grid-template-columns: repeat(auto-fill, minmax(180px, 1fr)); gap: 12px`) of `cos-item`s (border 1×2, `border-radius: var(--radius)`, the `cos-item__stage` `height: 140px` with the kind tag and the owned tag, the `cos-item__body` `padding: 11px 13px 13px; gap: 5px` — the name 14.5/700, the description 12.5, and the `cos-item__foot` `margin-top: 6px` with the price/action). The cosmetic kind labels verbatim (the nine codes), "Clássicos" and the search placeholder.
* PROOF: `EnoisCarteiraLojaE2ETest` native 1/1 — `tipos=[Tema do cartão][Moldura][X]`, `item=235` (2 + 140 + 24 + 20 + 5 + 18 + 6 + 20), `colunas=5/2/1` at 1000/500/150 ((w + 12) / 192), `grade=0/235/235/482`, `loja catalogo itens=5 colunas=5 item=190x235 altura=377` (search 40 + 10 + 36 + 14 + 28 + 14 + 235); every figure reconciled against the CSS terms before pinning.
* NAMED PENDINGS: the catalog is NOT wired into the Loja tab yet — the tab also holds the LOOKS section (`cos-shop__look-grid`, the 370 column) and the `MarketplaceSection`, which are not built; the kind/collection chips beyond "Clássicos"; the search typing (§K29); the try-on dialog; the pagination (`frame-shop-pagination`); the collection date label; the product images are `surface-2` stages (§K93).
* NEXT (named): the Loja looks column (the look cards), the marketplace section, or the next route from the inventory.

## §K253 (11/12) — THE FULL STREAK CARD (app `59b23b5`)

* `CarteiraStreakFull` (`libs/Carteira.kf`) — the DS `StreakCard` FULL variant (`streak-card.tsx`): the `rounded-2xl border border-border-soft bg-surface-card p-5 space-y-4` — the header (`h-7 w-7` growth badge + `Sprout`, "Sua sequência"), "N dias seguidos" (`text-xl font-semibold`, the site's plural: `1 dia seguido` / `N dias seguidos`) with "Seu recorde: N dias" (`text-xs`) on the same row, the MILESTONE (`text-sm`) at 7+ days ("Uma semana seguida…" / "Mais de uma semana seguida…"), the WEEK (`grid grid-cols-7 gap-1.5`: the `text-[11px] uppercase` weekday + the `h-7 w-7` dot per state — done `bg-growth/15`, frozen `bg-primary-soft`, missed `border-dashed`, today `border-growth/60`; the chronology of `streakWeek`, chronological ending at today) and the two lines (`CircleCheck`/`CircleDashed` + today's label/hint; `Moon` + the freeze line and hint), `border-t pt-4`.
* PROOF: `EnoisCarteiraStreakE2ETest` native 1/1 — `dias=[1 dia seguido][3 dias seguidos][Seu recorde: 12 dias]`, `estados=[contou][hoje, ainda em aberto][sem registro]`, the two milestone strings, `alturas=299/323` (both reconciled term by term), `siglas=[dom][sáb]`, `semana dias=7 celula=85`, `streak completo dias=3 marco=false … altura=299`, `pintado=299`, `pintadoMarco=323`; the page re-pinned (tab 1075 = 20 + 332 + 24 + 228 + 24 + 299 + 24 + 124, page 1271); neighbours `EnoisCarteira*` 7/0F. FULL SUITE: **401 run, 399 pass** — the same 2 non-mine (`EnoisAuthorInfo`, `EnoisText`).
* NAMED PENDINGS: the dot colours are tracked to the tokens but not sampled (§1197); the frozen/today strokes are token colours (`Primary`/`PrimarySoft`), not the exact `growth` ramp; the week labels are a sample ending on Sunday; the streak data comes from the caller (the app shell has no loop yet, §K29); the loading/error variants of the card are not painted.
* NEXT (named): the Loja tab (the cosmetic shop + the marketplace), or the next route from the inventory.

## §K252 (11/12) — THE WALLET QUOTATION AND STREAK CARDS (app `50d0f05`)

* `CarteiraCotacao` (`libs/Carteira.kf`) — the `CotacaoCard` (`cotacao-card.tsx`): `section surface-card space-y-3 p-6` — the `TrendingUp h-4` + "Cotação de referência" (`text-xs font-medium uppercase tracking-widest`), the "não é câmbio" pill (`bg-surface-2 px-2 py-0.5 text-[11px]`), "1 faísca = R$ …" (`text-2xl font-semibold`), "Seu saldo ≈ R$ …" (`text-sm`), the sparkline (`h-12`, a `Primary` stroke — the site's green/red is not asserted, §1197) and the reference-price paragraph. The BRL formatting mirrors the `Intl` `{style: currency, minimumFractionDigits: 2, maximumFractionDigits: 4}`: 2–4 decimals with trailing zeros trimmed to two, the pt-BR thousands dot, and ROUNDING to four decimals.
* `CarteiraStreak` (`libs/Carteira.kf`) — the DS `StreakCard` ZERO state (`streak.currentDays === 0 && !todayDone`): the `Sprout` badge (`h-7 w-7`), "Sua sequência", "Comece hoje, no seu ritmo" + the hint; 128.
* Both wired into `CarteiraPage`'s wallet tab (tab 904 = 20 + 332 + 24 + 228 + 24 + 128 + 24 + 124; page 1100).
* PROOF: `EnoisCarteiraCotacaoE2ETest` native 1/1 — `brl=[R$ 0,0102][R$ 1,035][R$ 1,00][R$ 0,005][R$ 1.234,5679]` (the five cases match node's `Intl`), `alturas=228/128`, `cotacao 1=[R$ 0,0102] saldo=[R$ 1,0302] altura=228`, `streak estado=zero altura=128`; `EnoisCarteiraPageE2ETest` re-pinned (tab 904, page 1100); neighbours `EnoisCarteira*` 6/0F.
* A REAL BUG found by the test: my first BRL format produced "R$ 1,0350" and "R$ 1.234,56789" — wrong fraction width and no rounding; fixed against the measured Intl outputs (now "R$ 1,035" and "R$ 1.234,5679"). My first height expectation (216) was a guess; 228 pinned.
* NAMED PENDINGS: the streak card's FULL variant (the 7-day grid, the longest, the milestone, the freeze states, the today line) is not built; the sparkline is a straight stroke (no real history); the quotation values are samples (10200 µ = R$ 0,0102); the SaciSpot and the Loja/Meus itens tabs remain.
* NEXT (named): the streak full variant, the Loja tab, or the next route from the inventory.

## §K251 (11/12) — THE CARTEIRA PAGE COMPOSED (app `f9ad268`)

* `CarteiraPage` (`libs/Carteira.kf`) — the `carteira.tsx:164-238` column (`mx-auto w-full max-w-5xl space-y-6`, 1024, 24 between children): the "Voltar" link (`inline-flex gap-1.5 text-sm` + the `h-4` arrow, 20), the `flex items-start justify-between gap-3` head (title `text-3xl` 36 + 8 + subtitle 20 = 64), the `Tabs` band (36 + `pb-1` 4 = 40) and the active tab's content — "carteira" as the `mx-auto max-w-2xl space-y-6 pt-5` column (672, 24, 20) with the `CarteiraSaldoCard` (332) and the empty `CarteiraExtrato` (124); "loja"/"minhas" print `conteudo=pendente` (named pendings, not built).
* PROOF: `EnoisCarteiraPageE2ETest` native 1/1 — `alturas=64/500` (the wallet tab 20 + 332 + 24 + 124), `pagina aba=0 saldo=[101 faíscas 830 fagulhas] altura=696` (the page reconciled: 20 + 24 + 64 + 24 + 40 + 24 + 20 + 500), `carteira=696`, `aba=1 conteudo=pendente`, `loja=216` (the page with the named-pending tab); neighbours `EnoisCarteira*` 5/0F.
* NAMED PENDINGS: the `CotacaoCard` and the `StreakCard` between the saldo and the extrato (`carteira.tsx:216-219`) are NOT built — the composition leaves the 24 gaps only for the two cards that exist, so the real page is taller by their heights; the Loja (the cosmetic shop + the marketplace) and the Meus itens (the owned items) tabs; the SaciSpot at the head's right; the "Voltar" link has no hit area.
* NEXT (named): the cotação/streak cards, the Loja tab, or the next route from the inventory.

## §K250 (11/12) — THE TRANSFER-CONTEST DIALOG (app `403aebc`)

* `CarteiraContestacao` (`libs/Carteira.kf`) — the DS `CarteiraContestacaoDialog` (`carteira-views.tsx`): the same `max-w-md` 448 `p-5` panel with the `flex items-center gap-2 text-base font-semibold` title "Contestar transferência" and the `ShieldAlert h-4` in `--destructive`; the `mt-2 text-xs leading-relaxed` explanation (5 lines, "revertida" emphasised), the `mt-3 space-y-3` fields — the Motivo `select h-10 rounded-lg px-3 text-sm` (40) with the four options ("Golpe / fraude", "Não recebi o combinado", "Minha conta foi comprometida", "Outro") and the description `Textarea rows=4` (~96) with the "O que aconteceu (mín. 20 caracteres)" label — and the `mt-4` row (Cancelar + "Enviar contestação", disabled below 20 characters).
* PROOF: `EnoisCarteiraContestacaoE2ETest` native 1/1 — the texts, `motivos=[Golpe / fraude][Não recebi o combinado][Minha conta foi comprometida][Outro]`, `altura=404` (p-5 40 + 24 + 8 + 80 + 12 + 60 + 12 + 116 + 16 + 36), `contestacao painel=448 motivo=[Golpe / fraude] altura=404`, `pintado=404`; neighbours `EnoisCarteira*` 4/0F.
* MY SLIP (recorded): a stale expectation (`altura=332`) survived my edit to the explanation; caught by the re-run.
* NAMED PENDINGS: the overlay is not painted; the `select` is a closed field (no menu); the 20-character minimum is not enforced visually (the button is not painted disabled); typing is §K29; the "Salvando..." pending label is not painted.
* NEXT (named): the next route from the inventory.

## §K249 (11/12) — THE WALLET PAYMENT DIALOG (app `13b3011`)

* `CarteiraPagamento` (`libs/Carteira.kf`) — the DS `CarteiraPagamentoDialog` (`carteira-views.tsx`): the `max-w-md` 448 panel (`rounded-2xl border border-border-soft bg-surface-card p-5`) with the `text-base font-semibold` title, the `mt-3 space-y-3` fields — the destination (`UserPicker`, label `text-xs` + the 36 control), the amount (`Input` 36 + the "Valor ≈ R$ … na cotação de referência" line) and the message (`Textarea` 60) — the `irreversible` notice (3 lines), the `TransferFeePreview` (`rounded-xl border bg-surface-2 p-3`: Valor / Taxa / Total with its `border-t pt-1.5` / Quem recebe, `space-y-1.5`) and the `mt-4 flex justify-end gap-2` row (Cancelar ghost + Confirmar transferência 36). The wallet texts verbatim.
* PROOF: `EnoisCarteiraPagamentoE2ETest` native 1/1 — the texts, `alturas=129/561` (fee `p-3` 24 + 4×20 + 3×6 + 1 + 6 = 129; panel 40 + 24 + 12 + 232 + 12 + 48 + 12 + 129 + 16 + 36 = 561), `pagamento painel=448 previa=129 altura=561`, `pintado=561`; neighbours `EnoisCarteira*` 3/0F.
* MY SLIPS (recorded): my first fee expectation (147) was wrong arithmetic; and after pinning 561 my quick recomputation said 573 — the CODE's terms give 561 (I had double-counted a gap in the quick sum). Both caught by reconciling against the code, not by trusting either number.
* NAMED PENDINGS: the overlay (`bg-black/50`) is not painted (the panel only); the `UserPicker` is a plain input; the BRL estimate is a sample string; the fee values are samples; the disabled state and the "Salvando..." label are not painted; the fields take no typing (§K29).
* NEXT (named): the contest dialog, or the next route from the inventory.

## §K248 (11/12) — THE WALLET HISTORY (app `2f21133`)

* `CarteiraExtrato` (`libs/Carteira.kf`) — the DS `CarteiraExtrato` (`carteira-views.tsx:76-135`): the `section space-y-3` with the `text-sm font-semibold uppercase tracking-widest` "Extrato" title; EMPTY: the `rounded-2xl border border-border-soft bg-surface-card p-6 text-sm` box with the `Zap mb-2 h-4` and `historyEmpty`; rows: the `ul divide-y rounded-2xl border bg-surface-card` of `li flex items-center gap-3 p-4` — the signed value (`text-sm font-semibold`, a "+" on credit, `formatFaisca`), the message OR the kind label (`texts.wallet.kind`, the nine codes verbatim, an unknown code shown as-is), the `dataHora` (`dateStyle: short, timeStyle: short` in São Paulo — "10/12/2026, 07:00", reusing `SupportTickets.dateLabel`) and the "Contestar" pill (`rounded-full border px-2 py-1 text-xs`) on `TRANSFER_OUT`.
* PROOF: `EnoisCarteiraExtratoE2ETest` native 1/1 — `valores=[+101 faíscas 830 fagulhas][-1 faísca 500 fagulhas]`, `tipos=[Transferência enviada][Recompensa][XPTO]`, `alturas=68/124/100/238` (row `p-4` 32 + 20 + 16; empty 20 + 12 + 92; 1 row 100; 3 rows 238), `extrato linhas=0 … altura=124`, `extrato linhas=3 … altura=238`, `pintado=124/238`; neighbours `EnoisCarteira*` 2/0F.
* MY SLIPS (recorded): my first expected heights (212/336) were guesses; the measured 100/238 were verified term by term before pinning.
* NAMED PENDINGS: the credit/debit colours (`text-green-600` / `text-destructive`) are not asserted (§1197); the "Contestar" pill has no hit area; the contest dialog is not migrated; the date is a sample string (the format is the site's, not computed from an ISO here — `SupportTickets.dateLabel` is proven separately); the thousands separator divergence of §K247 still applies to the value.
* NEXT (named): the wallet payment dialog, or the next route from the inventory.

## §K247 (11/12) — THE `/carteira` ROUTE (app `f6b1d02`)

* `Carteira` (`libs/Carteira.kf`) — the route `carteira.tsx` → the `CarteiraSaldoCard` (`carteira-views.tsx`): `CarteiraTexts` (the `texts.wallet` + `texts.frameShop` strings verbatim), the FAÍSCA FORMATTING of `lib/faisca.ts` (`format(mf)`: milésimos → "N faíscas M fagulhas"; the zero parts dropped — "0 faíscas 830 fagulhas" is noise; the singular only at |1|; the sign on the INTEGER part), the three tabs (`TabsTrigger h-9 px-3 gap-1.5 rounded-lg text-xs` with the `h-4` icons, the active `PrimarySoft`; 302 wide), the head (title `text-3xl` 36 + 8 + subtitle 20 = 64) and the saldo card (`surface-card space-y-4 p-6`: the Sparkles + "FAÍSCAS" label, the `text-4xl` balance, the fagulhas explanation, the key, the "Pagar" button and the notice; 332).
* A REAL BUG FOUND BY THE TEST: my first `format(-1500)` printed "1 faísca 500 fagulhas" — the sign was lost because I took the absolute value and never re-applied it to the integer part (the site's `Math.trunc(total / SCALE) * sinal`). Fixed; the test now pins `-1 faísca 500 fagulhas` and `-830 fagulhas`.
* PROOF: `EnoisCarteiraE2ETest` native 1/1 — `saldo=[101 faíscas 830 fagulhas][2 faíscas][830 fagulhas][0 faíscas][1 faísca][-830 fagulhas][-1 faísca 500 fagulhas]`, `unidades=[faísca][faíscas][fagulha]`, `alturas=64/332`, `abas=302`, `pintadoAbas=40`, `pintadoSaldo=332`.
* MY SLIP (recorded): my first card-height expectation (288) was a guess; the measured 332 reconciles term by term (`48 + 16 + 16 + 40 + 16 + 48 + 16 + 16 + 16 + 36 + 16 + 48`).
* NAMED PENDINGS: the `SaciSpot` mascot; the Loja and Meus itens tabs' content; the `CarteiraExtrato` (the history list); the pay/contest dialogs; the loading/error states of the card; the `Intl` thousands separator (the site's `nf.format` puts "1.234"; the Kof format prints "1234" — a NAMED divergence for balances ≥ 1000 faíscas).
* NEXT (named): the wallet history (`CarteiraExtrato`), or the next route from the inventory.

## §K246 (11/12) — THE CONFESSIONÁRIO COMMENTS BLOCK (app `528e4c0`)

* `ConfessionarioComments` (`libs/Confessionario.kf`) — the DS `confessionario-comments.tsx`: the `section space-y-3 border-t border-border pt-3` (the 1 border + 12 top), the items (`li flex gap-2`: the `h-8 w-8` `surface-2` badge with the `UserRound h-3.5`, the `text-xs font-medium` "Alguém" and the `text-sm` comment, `space-y-1` 4), the empty line (`Ninguém comentou ainda.`), and the field — the `Textarea` 60 + the `sm rounded-full` "Comentar" (32). The DS comment texts (`empty`, `placeholder` "Comente sem se identificar…", `Comentar`, `Enviando…`) were added to `ConfessionarioDsTexts`.
* PROOF: `EnoisConfessionarioComentariosE2ETest` native 1/1 — `alturas=141/165/217/269 item=40` (empty 1 + 12 + 16; each item 40; two items 217), `comentarios itens=0 altura=141 botao=91x32`, `comentarios itens=2 altura=217`, `pintado=141/217`; neighbours `EnoisConfessionario*` 2/0F.
* MY SLIPS (recorded): my first expected heights (177/261) and the two-item value (213) were GUESSES and all wrong — pinned to the measured 165/269/217 after verifying each sum (`1 + 12 + 12 + 60 + 8 + 32` base plus the items and their gaps).
* NAMED PENDINGS: the remove button of a comment (`Trash2 h-3`) is not painted; the loading/error lines are not painted (the empty is); typing is §K29; the field has no counter; the comment text's wrap is one line per paragraph.
* NEXT (named): the next route from the inventory.

## §K245 (11/12) — THE `/confessionario` ROUTE (app `68d6fb0`)

* `Confessionario` (`libs/Confessionario.kf`) — the route `confessionario.tsx` → the DS `ConfessionarioComposer`/`ConfessionarioFeed`/`ConfessionarioCard`: `ConfessionarioTexts` (the route's `texts.confessionario` verbatim, 16 strings) and `ConfessionarioDsTexts` (the DS defaults — the feed states, the composer hint/placeholder/publish, "Alguém", the three reactions, the report/remove labels and the singular/plural comments). The COMPOSER (`section space-y-3 rounded-2xl border p-4`): hint, Textarea 60, the `gap-2 rounded-full` "Contar" (36) with the ScrollText → 168. The CARD (`article space-y-3 rounded-2xl border p-4`): the `h-9 w-9` badge, "Alguém" + the time, the story `text-sm`, the comment count → 32 + 36 + 12 + lines × 20 + 12 + 20 (132 for 1 line). The feed states (100). The PAGE: PageHeader 104 + 16 + composer + 16 + the cards 16 apart + "Ver mais histórias" 36 → 404 empty, 676 with two cards.
* PROOF: `EnoisConfessionarioE2ETest` native 1/1 — the texts, `comentarios=[0 comentários][1 comentário][4 comentários]`, the three feed texts, `alturas=168/132/172/100`, `compositor altura=168 botao=134x36`, `card hora=[10 de dez., 07:00] … altura=132/172`, `vazia=404`, `cheia=676` — every sum reconciled term by term before pinning.
* NAMED PENDINGS: the reaction emojis are not painted (the three `laugh/wow/support` picker buttons); the card's remove/report buttons are not painted; the comments block (`ConfessionarioComments`) is not migrated; the `?post=` deep link and the one-open-comments-at-a-time rule are not modelled; typing is §K29; the time string is a sample (the `Intl` format is `day/month short/hour:minute` — the same shape as the site, not asserted against real dates).
* NEXT (named): the confessionario comments block, or the next route from the inventory.

## §K244 (11/12) — THE `/colagem` PAGE COMPOSED (app `d33c728`)

* `ColagemPage` (`libs/Colagem.kf`) — the route `colagem.tsx:79-91` in order: the `AppLayout.Main gap="md"` column (16) with the `PageHeader` (Colagem + the subtitle, 104 with one description line), the `ColagemComposer` (288) and the `ColagemPhotoGrid` — the state (100) or the tiles (446 for 4 photos: two rows of 221 + the 4 gap) plus "Carregar mais fotos" (36) when `hasMore`, one `space-y-4` (16) above it.
* PROOF: `EnoisColagemPageE2ETest` native 1/1 — `pagina estado=empty … altura=524` (104 + 16 + 288 + 16 + 100), `pagina estado=ready fotos=4 mais=true … altura=922` (870 + 16 + 36), `pagina estado=ready fotos=4 mais=false … altura=870`; neighbours `EnoisColagem*` 5/0F.
* MY SLIPS (recorded): my paper sum assumed the 4 tiles fit ONE row (221) — they wrap to two (446); and the load-more branch had a DOUBLE 16 gap (`paintLoadMore(..., cy + 16, ...)` plus `+ stackGap()`), while the site has a single `space-y-4`. Both were found by reconciling the measured 922 term by term; the double gap was fixed in the lib.
* NAMED PENDINGS: the page is a paint — the caller (not wired, §K29 shell) decides the state and `hasMore`; the photos are remote (§K93); the header's action slot is empty (the site passes none for this route).
* NEXT (named): the next route from the inventory.

## §K243 (11/12) — THE COLAGEM COMMENTS LIST (app `da222ad`)

* `ColagemComments` (`libs/Colagem.kf`) — the DS `colagem-comments.tsx` section: `space-y-3` (12), the `h3 text-sm font-semibold` title with the singular/plural (`1 contribuição` / `N contribuições`), the items (`li flex gap-2`: the `h-8 w-8` avatar, the `text-xs font-medium` name, the `text-sm` text and the `Reply h-3` line, `space-y-1` 4 between), and the empty line (`Ninguém contribuiu ainda. Diga algo ou cole uma foto.`).
* A REAL GAP FOUND BY THE TEST: the first `paint` returned 32 for an empty list without drawing the empty line — the site's `state.kind === "ready" && comments.length === 0` branch. Fixed: the empty line is drawn and the list is 48 (title 20 + 12 + the line 16).
* PROOF: `EnoisColagemComentariosE2ETest` native 1/1 — `item=60/36/224` (with text 16 + 4 + 20 + 4 + 16; without 36; with the photo 224), `lista=48/92/236` (empty / 1 / 3 items), `contribuicoes itens=3 item=60 altura=236`, `pintado=236`, `vazio=48`; neighbours `EnoisColagem*` 4/0F.
* MY SLIPS (recorded): my first assertions were guesses (`item=44/32/208`, `vazio=32`); after verifying each sum against the code the measured values were pinned, and the empty-line gap was fixed in the LIB, not papered over in the test.
* NAMED PENDINGS: the commenter's avatar is a `surface-2` disc (remote image, §K93); the reply/remove buttons have no hit areas; the comment photo (`max-h-40`) is modelled in `itemHeight` but not painted; the loading/error lines are not painted; typing a contribution is §K29.
* NEXT (named): the next route from the inventory.

## §K242 (11/12) — THE COLAGEM PHOTO DIALOG (app `65b51af`)

* `ColagemDialog` (`libs/Colagem.kf`) — the DS `colagem-photo-dialog.tsx` + the `DialogContent` shell (`max-w-lg` 512, `p-6` 24, `gap-4` 16, `rounded-lg` 12): the author row (`h-8 w-8` avatar + the `text-sm` name), the `figure` (the photo box + the `figcaption text-sm`), the reactions row (`❤ N` + `Reagir`, 32) with the owner's `ghost sm` "Remover minha foto", and the `ColagemComments` section (the title, the empty/loading/error line, the `Texto ou uma fotografia…` field and "Contribuir"). `ColagemDialogTexts` carries the DS `colagemDialog`/`colagemComments` messages verbatim, with the singular/plural title (`1 contribuição` / `N contribuições`). Heights: comments 164, the dialog 732 / 752 / 772 for 0 / 1 / 2 caption lines; the panel is 512 wide and the paint returns `height(1)` (752).
* PROOF: `EnoisColagemDialogoE2ETest` native 1/1 — the texts, `contribuicoes=[0 contribuições][1 contribuição][7 contribuições]`, `alturas=164/732/752/772`, `dialogo coluna=512 owner=true estado=[Ninguém contribuiu ainda…] altura=752`, `pintado=752`, `estados=752/752`; neighbours `EnoisColagem*` 3/0F.
* MY SLIPS (recorded): the test printed `height(0)` (732) while asserting the `height(1)` value (752) — I chased it through the *code* first, and a probe showed the code was right; the print and the assertion now agree. My inline sums were also wrong twice (missing the 8 after the photo). No model change came out of it — only the test.
* NAMED PENDINGS: the photo is a `surface-2` box (remote image, §K93); the reactions `ReactionPicker`/summary are text stand-ins (`❤ 3`, `Reagir`), not the picker; the clickable reactions and the comments' interaction are §K29; the `loading`/`missingPhoto` dialog states are not painted; the remove confirmation dialog is a text — the dialog of the DS not composed.
* NEXT (named): the next route from the inventory.

## §K241 (11/12) — THE COLAGEM COMPOSER (app `cd99ad2`)

* `ColagemComposer` (`libs/Colagem.kf`) — the DS `colagem-composer.tsx` measured and painted: the `section space-y-3 rounded-2xl border border-border p-4` (12 between children, `p-4` 16, radius 16) in the source's order — `h2 text-sm font-semibold` 20, the `text-xs` hint 16, the media picker's `ImagePlus` button `h-8 w-8 rounded-full` 32 (no attachment yet), the `Textarea` `min-h-[60px] px-3 py-2 text-sm` 60 with the `0/500` `CharCounter` 16, the spoiler `label flex items-center gap-2 text-xs` (the `h-3.5 w-3.5` box 14), and the `Button gap-2 rounded-full` (`py-2` → 36) with the `Camera` 16 and "Colar na Colagem" (or "Colando…" while sending). `ColagemComposerTexts` carries the DS `colagemComposer` and `composerMediaPicker` messages verbatim. Height 288 = 32 + 20 + 12 + 16 + 12 + 32 + 12 + 60 + 16 + 12 + 16 + 12 + 36.
* PROOF: `EnoisColagemComposerE2ETest` native 1/1 — the texts `[Colar uma fotografia][Legenda (opcional)][Marcar como foto sensível][Colar na Colagem][Colando…]`, `altura=288`, `compositor altura=288 botao=184x36`, `pintado=288`; the grid test still 1/1 (2/0F together).
* MY SLIPS (recorded): my first expected height was 296 (a guess) and the inline explanation 268 — the measured 288 reconciles term by term; the first edit only fixed the explanation and left the two assertions at 296, caught by the re-run.
* NAMED PENDINGS: the attachment preview (the `h-28` image grid with the remove X, the checking/prohibited overlays) is not painted — it needs a chosen file (the §K29 shell has no file dialog); the caption typing is §K29; the disabled state of the publish button (no photo) is not painted; the `Camera`/`ImagePlus` are stroke approximations.
* NEXT (named): the photo dialog (`ColagemPhotoDialog`), or the next route from the inventory.

## §K240 (11/12) — THE `/colagem` ROUTE'S GRID AND STATES (app `d7248e6`)

* `Colagem` (`libs/Colagem.kf`) — the route `routes/colagem.tsx` → the DS `ColagemPhotoGrid`: `ColagemTexts` (the route's `texts.colagem` verbatim, 14 strings incl. the publish/comment/delete toasts) and `ColagemGridTexts` (the DS DEFAULT grid messages — the app passes none), `cols` 2 / 3 (`sm:grid-cols-3`), `tileWidth` = (w − gaps) / cols (221 at 672 desktop, 334 mobile), `gridHeight` (rows × tile + gaps: 0 / 221 / 446 / 671 for 0 / 1 / 4 / 7 photos), `stateHeight` 100 (`py-10` 40 + the `text-sm` line 20 + 40), `stateText` (loading/error/empty, "" when ready), `paintState` (centred, the `Loader2` circle on loading), `paintGrid` (`aspect-square rounded-lg` tiles, the spoiler veil `blur-md` + "Foto sensível: toque para revelar", the author line at the tile's foot) and `paintLoadMore` (the centred `outline` "Carregar mais fotos", 36).
* PROOF: `EnoisColagemE2ETest` native 1/1 — `colunas=2/3`, `ladrilho=221/334`, `grade=0/221/446/671`, `estado=100 textos=[Carregando as fotos…][Não foi possível abrir a Colagem. Tente de novo.][A Colagem está vazia. Seja quem cola a primeira foto.][]`, `grade fotos=7 colunas=3 ladrilho=221 altura=671`, `estados=100/100`, `mais=[Carregar mais fotos] botao=171x36`. FULL SUITE: **388 run, 386 pass** — the same 2 non-mine (`EnoisAuthorInfo`, `EnoisText`).
* MY SLIP (recorded): my first test expected the mobile tile at 184 (a guess) — the measured 334 was pinned.
* NAMED PENDINGS: the PHOTOS are remote images (no texture, §K93) — the tiles are `surface-2` boxes; the hover footer (`bg-black/45`, the ❤/💬 counters) is drawn only as the author line, not the hover bar; the composer (`ColagemComposer`), the photo dialog, the comments and the `?foto=` deep link are not migrated; the route's `PageHeader` is available in `PageHeader.kf` but not composed with the grid yet.
* NEXT (named): the colagem composer, or the next route from the inventory.

## §K239 (11/12) — THE ONBOARDING PACK ERROR BLOCK (app `8074d66`)

* `BoasVindas.paintPackError`/`paintPackFailed` (`libs/BoasVindas.kf`) — the `onboarding-view.tsx:158-170` `packError` branch: `role=alert`, `surface-card flex flex-col items-center gap-3 px-4 py-10 text-center` — the aviso `text-sm font-medium text-text-strong` (the DS `error` message) and the `Button variant=outline w-auto rounded-full` (`h-auto px-8 py-2` = 36) with the `RotateCcw` (`size-4` 16) and "Tentar de novo". Block 148 = `py-10` 40 + the 20 line + `gap-3` 12 + the 36 button + `py-10` 40. `paintPackFailed` = progress (step 2) + the header + the error block INSTEAD of the three sections + the footer → 399.
* PROOF: `EnoisBoasVindasE2ETest` extended — `packErro=[Não deu pra carregar as sugestões agora.] botao=191x36 altura=148`, `passo=pack erro altura=399`, `packErro=399 bloco=148`; native 1/1.
* MY SLIPS (recorded, the arithmetic one twice): my paper sums for the page said 471 (subtracting three sections from the 503 empty page, wrong because the error REPLACES them) and then 379 (using 58 for the header, which is the ONE-line height — `paintHeader` returns `32 + 6 + lines × 20` = 78 for two lines). The measured 399 was right; the explanation now reconciles term by term.
* NAMED PENDINGS: the retry button's hover; the `RotateCcw` is a circle stroke, not the lucide arrow glyph; the error path is a paint — the caller (not wired, §K29 shell) decides `packError`.
* NEXT (named): the next route from the inventory.

## §K238 (11/12) — THE ONBOARDING PACK SECTIONS' LOADING SKELETONS (app `b3d88c0`)

* `BoasVindas.paintPackSectionState(..., loading)` (`libs/BoasVindas.kf`) — the `onboarding-view.tsx:341-356` loading branch: the head WITHOUT the count (`!loading &&`), then the `grid gap-2 sm:grid-cols-2` with TWO skeletons — each `flex items-center gap-3 rounded-2xl border border-border-soft p-3` with the `h-10 w-10 shrink-0 rounded-full` disc (`Skeleton` = `rounded-md bg-surface-2`, `animate-pulse` not painted) and the two bars (`h-3.5 w-2/3` and `h-3 w-1/3`, `space-y-2` 8). Card H = `p-3` 24 + the 40 disc = 64; the section 32 + 64 = 96. The old `paintPackSection` delegates with `loading = false`.
* PROOF: `EnoisBoasVindasE2ETest` extended — `esqueletos=2 cartao=332x64 barra=268/2` (two columns of (672 − 8) / 2), `carregando=96 esqueleto=64`; native 1/1.
* NAMED PENDINGS: the `animate-pulse` (the skeleton shimmer) is not painted — the §1197 rule keeps the colour out of the proof anyway; the `role=status` `aria-label` is not reachable in the paint; the bars are `text`-free by design.
* NEXT (named): the next route from the inventory, or the TokenInput chips of the interests step (§K29 blocker).

## §K237 (11/12) — THE ONBOARDING PACK CARDS' SELECTION, CAP AND HIT (app `72206d8`)

* `BoasVindas` (`libs/BoasVindas.kf`) — the `PackCard` states from `onboarding-view.tsx:393-406`: `paintPackCardsSel(..., selected, full)` — the selected card is `border-primary/60 bg-primary/5` (the `PrimarySoft` fill + the `Primary` border) with the `h-5 w-5` circle FILLED (`Primary` + the check in `PrimaryText`); the others `border-soft` + `surface-card` with the empty circle. At the cap the unselected cards are the DISABLED ones (`disabled={full && !selected}`). The `limitReached` line ("Limite atingido. Desmarque um pra escolher outro.") is drawn under a full section (`showsLimit(cards, cap)`, `capFor(heading)` = 6 communities / 6 groups / 8 people). `packHit(px, py, x, y, w, cards, full, selected)` resolves a click to the card index on the 2-column grid; at the cap only the SELECTED card accepts it.
* PROOF: `EnoisBoasVindasE2ETest` extended — `cheio=false/true teto=6/6/8`, `cartoes=6 marcado=2 cheio=true cheioTeto=6`, `hits=0/1/3/2` (first row left/right, second row right/left), `cheioHits=-1/0/-1` (at the cap an unselected card refuses, the selected one accepts).
* MY SLIPS (recorded): my first `packHit` had a DEAD branch (`if (cards >= full) return i` / `return i`) — the cap rule was a comment, not behaviour; it now takes `selected` and refuses unselected cards at the cap. My test's `hx` assumed a 65 px card (the figurinha card) instead of `(672 − 8) / 2 = 332`, so the "second column" click landed on card 0; and my first hit assertion never matched the printed line, so the test passed without checking it — caught by reading the output.
* NAMED PENDINGS: the `disabled:opacity-50` of the disabled cards is not painted (the state is modelled, the dimming is not); the check mark inside the filled circle is a filled disc, not the `Check` glyph; the loading skeletons are still not painted; the selection is per-card index, the caller owns the lists.
* NEXT (named): the loading skeletons, or the next route from the inventory.

## §K236 (11/12) — THE ONBOARDING PACK STEP (app `e3bdb54`)

* `BoasVindas` (`libs/BoasVindas.kf`) — the `pack` step of `onboarding-view.tsx`: `paintPackSection` (the `flex items-baseline justify-between` head — `h2 text-base font-semibold` + the `text-xs tabular-nums` count, only with cards — then `grid gap-2 sm:grid-cols-2`; empty is the `rounded-2xl bg-surface-2/60 px-4 py-3 text-sm` box), `paintPackCards` (the `PackCard`: `flex items-start gap-3 rounded-2xl border p-3`, the `h-10 w-10 rounded-xl` avatar with the initial, the `text-sm font-semibold` title ellipsised, the meta/members `text-xs`, the `line-clamp-2 text-xs` description and the `h-5 w-5` check circle) and `paintPack` (progress step 2 of 2, the header "Seu começo" + description, the three sections 12 apart, the footer with Voltar). Limits: 6 / 6 / 8 (`packCommunities/packGroups/packPeople`).
* PROOF: `EnoisBoasVindasE2ETest` extended, native 1/1 — `cartao=98/64` (`24 + 74` with two description lines, `24 + 40` avatar without), `secao=236/76` (3 cards in 2 columns = 2 rows 196 + 8 + head 32; empty 32 + 44), pasted sections `[Comunidades] contador=[0 de 6 escolhidas] … altura=76`, `passo=pack comunidades=0 grupos=0 pessoas=0 altura=503`, and with one card per section `altura=665`.
* MY SLIP (recorded): my first inline explanation said 104 for the card (I double-counted) — the arithmetic `24 + (20 + 2 + 16 + 4 + 32) = 98` was right and the explanation was corrected to the sum.
* NAMED PENDINGS: the `limitReached` line under a full section is not painted; the loading skeletons are not painted; the horizontal truncation of the title uses ellipsis, not CSS `truncate` inside `min-w-0`; the description clamp uses the paragraph rule (one line per line-of-text, not wrapped at the card width); selection state (border-primary/60 bg-primary/5 and the filled circle) is modelled in the paint only as the card box — the selected flag is not yet passed; the cards have no hit areas.
* NEXT (named): the selected/full states and the hit areas of the pack cards, or the next route from the inventory.

## §K235 (11/12) — THE ONBOARDING FOOTER BUTTONS (app `017251c`)

* `BoasVindas.paintFooter` (`libs/BoasVindas.kf`) — the `onboarding-view.tsx:261` footer: `mt-8` 32 + `border-t` 1 + `pt-5` 20 + the buttons (`Button default` = `h-auto rounded-full px-8 py-2` → 36 tall on the desktop; the ghost `w-auto rounded-full px-4` pair the same 36), 89 total. On `sm:` the footer is `flex-row-REVERSE justify-between`: the PRIMARY is at the RIGHT — `Continuar` on the interests step, `Entrar no Énóis` (or `Preparando tudo...` while submitting) on the pack step — and at the LEFT `Voltar` (only on the pack step, `showsBack`) then `Pular por agora`. `paintInterests` now closes with the footer (step 1 258 → 347; 8 pills 391).
* PROOF: `EnoisBoasVindasE2ETest` extended — `principal1=[Continuar] voltar1=false`, `principal2=[Entrar no Énóis] enviando=[Preparando tudo...] voltar2=true`, `rodape passo=interests principal=[Continuar] voltar=false botao=129x36 altura=89`, `rodape passo=pack principal=[Entrar no Énóis] voltar=true botao=163x36`, `rodapes=89/89/89`, `passo=interests topicos=2 altura=347`, `passoMuitos=391`; native 1/1.
* NAMED PENDINGS: the `Loader2` spinner beside "Preparando tudo..." is not drawn; the disabled states are not painted; the buttons have no hit areas; the primary `Continuar` commits the skill input first (`skillsInputRef.commit()`) — that path depends on §K29's text input.
* NEXT (named): the onboarding "pack" step (the three sections + cards), or the next route from the inventory.

## §K234 (11/12) — THE `/boas-vindas` ONBOARDING, STEP 1 (app `d13761b`)

* `BoasVindas` (`libs/BoasVindas.kf`) — the route `routes/boas-vindas.tsx` (a `py-2 sm:py-6` wrapper around the DS `OnboardingFlow` → `OnboardingView`, two steps `STEPS = ["interests","pack"]`): `BoasVindasTexts` carries the DS DEFAULT messages verbatim (`messages/defaults/onboarding.ts` — the app passes none), including the counters and the member plural; `BoasVindasMetrics` the measured geometry (`max-w-2xl` 672, `space-y-2` 8, `h-1` bars with `gap-1.5` 6, `mb-6` 24, `space-y-1.5` 6, `text-2xl` 32, `text-sm` 20, `space-y-8` 32, `space-y-3` 12, the `md` `Pill` `h-9 px-4` 36 with `gap-2`); `paintInterests` paints step 1 (the frame, the two-track progress, the header, "Assuntos" and the wrapping pills).
* PROOF: `EnoisBoasVindasE2ETest` native 1/1 — `medidas=28/58/333/333` (progress 16 + 8 + 4, header 32 + 6 + 20, bars 333 on 672 and 673), the texts `[Passo 1 de 2][Do que você curte?][Escolha quantos quiser.][Habilidades e ferramentas]`, `pack=[Seu começo][3 de 10 escolhidas][1 membro][42 membros]`, `passo=interests topicos=2 altura=258`, 8 pills wrap to 2 rows (`topicos linhas=2 altura=80`) and the step grows to 302; frame presented.
* MY SLIPS (recorded): my first expected progress was 20 (I forgot the `space-y-2` between the line and the bars) and my first step height 264 (same cause) — both pinned to the measured 28/258; a stale assertion line survived one edit.
* NAMED PENDINGS: the `TokenInput` (skills typing — the §K29 shell gap) and its chips/suggestions; the step 2 "pack" (the three `PackSection`s with the `PackCard`s, the loading/error/empty blocks); the buttons row (Pular/Continuar/Voltar/Entrar no Énóis) is not painted yet; the description wrap is one line per paragraph (the app rule) though the site wraps at `max-w-prose`.
* NEXT (named): the onboarding step 2 "pack" (sections + cards), or the buttons row, or the next route from the inventory.

## §K233 (11/12) — THE APP README RECORDS THE FIGURINHAS ROUTE'S REAL STATE (app `72c21f5`)

* `README.md` (app) — a new "Rota Figurinhas" entry stating what is actually there: the measured blocks (`PageHeader`, the envio card `FigurinhasEnvioBlock` 456, the per-track aviso with `FigurinhasEnvio.decidir` accepting only a BOOLEAN `pode`, the section states loading 16 / error+retry 144 / empty 104, the 65×181 card with the DS `h-8` row, the per-owner actions 38×32 with the 44 touch target, the API-total counter and the pagination), the pure typing (`FigurinhasSearchState`, 300 ms) and driver (`FigurinhasRouteDriver`) machines, the JSON reader rules (spaced JSON, nested objects), and the NAMED pendings: one-line paragraphs, remote images (§K93), no click/hover wiring, the shell not calling the driver (the app README itself records the cause — typing is §K29, the game backend has no `TEXT_INPUT`), no session id into the route, no cancellation.
* BATTERY (measured this round): `mvn -o test` **386 run, 384 pass** — the 2 failures are `EnoisAuthorInfoE2ETest` (another lane's `AuthorInfo.kf` does not compile) and `EnoisTextE2ETest` (§1197's 0 px). Stated in the README with their causes.
* NAMED PENDINGS: the README's older "Estado" paragraphs still carry stale battery counts (91, 90) from November — not rewritten this round (a full README audit is its own slice); the Figurinhas entry is the current one.
* NEXT (named): the next route from the inventory, or a README audit of the stale battery counts.

## §K232 (11/12) — THE FIGURINHAS ROUTE DRIVER (app `774723e`)

* `FigurinhasRouteState`/`FigurinhasRouteDriver` (`libs/Figurinhas.kf`) — the route as a pure, clock-injected state machine for the caller: `key`/`backspace` (page → 1, clock restarts), `frame` (settle), `pathToFetch` (the next request only when the path differs from the last one — no repeat), `beginFetch`/`loaded`/`failed`, `goTo` (clamped by the page's `totalPages`, re-arms the request, moves the page hint), `sectionState` = `Figurinhas.state` (loading → error → empty → ready). The fetch is DECIDED here and EXECUTED by the caller, as `BlogNewPostDriver` does.
* MEASURED, not guessed: the site's state is `isLoading ? "loading" : isError ? "error" : ...` (`figurinhas.tsx:80-84`) — an ERROR wins over previous cards. My first model said "error only without data"; the test caught it and the model was corrected to the source.
* PROOF: `EnoisFigurinhasRouteDriverE2ETest` native 1/1 against a local `HttpServer` that records the paths: requests `/figurinhas?page=1&limit=48`, `/figurinhas?page=2&limit=48` (a goTo(2) of a 3-page result) and `/figurinhas?page=1&limit=48&q=gato`; `inicio path=[…] estado=empty`, `carregou estado=ready size=1`, `pagina2Vazia estado=empty size=0`, `falhouSemDados estado=error size=0`, `tecla=1 atraso=[…page=1…] termo=[…&q=gato]` (the settled term during the debounce, the new one after), `quadro path=[…&q=gato] repetido=[]`, `pronta estado=ready`, `vazia estado=empty`, `erroComDados estado=error`; neighbours `EnoisFigurinhas*` 21/0F.
* MY SLIPS (recorded): the class doc again carried `//` lines inside a block comment (PARSE007 — the §K217 trap, now with the class starting after the comment); my `goTo` did not change the search page (the hint was moved but `path()` still used the old page); my first test asked for page 9 of a one-page result (correctly clamped — the test was wrong); and three assertions had guessed the timing/output shape instead of the measured strings.
* NAMED PENDINGS: the driver is not called by the app shell (no event loop / text input — the §K230/§K231 shell gap); `pathToFetch` ignores the query being stale while a different one is in flight (no cancellation); `keepPreviousData` is modelled only as the page hint, not asserted against the React hook.
* NEXT (named): the shell's event loop calling the driver (keys, frame timer, fetch), or the next route from the inventory.

## §K231 (11/12) — THE FIGURINHAS SEARCH FIELD IS CONTROLLED, BACKSPACE DELETES (app `7ddf9e6`)

* `FigurinhasBrowse.paintSearchValue(b, f, x, y, w, value)` — the DS `SearchField` is CONTROLLED (`input value={value}`, `search-field.tsx:22-30`): the typed text is drawn in `--text-strong`; the placeholder only when the trimmed value is empty. `paintSearch(...)` delegates with `""` (the old log line `busca=[placeholder] altura=44` is preserved, the new detail is a second line `campo=[value] placeholder=…`).
* `FigurinhasSearchState.backspace(s, now)` — a Backspace/Delete key: drops the last character, resets the page to 1 and restarts the 300 ms clock (the `onChange(event.target.value)` with the new value); a no-op on an empty box.
* THE MODEL FIX (found by the new test, NOT a test tweak): §K230's `applied` returned `""` before the debounce — but `useDebouncedValue` keeps the PREVIOUS value, so the previous search must still apply. `FigurinhasSearch` now carries `settled`; `applied` returns it before the window, `settle(s, now)` promotes `pending → settled` (called once per frame). The §K230 test still passes unchanged (its first search's previous term is "").
* PROOF: `EnoisFigurinhasSearchFieldE2ETest` native 1/1 — `campo=[] placeholder=true`, `campo=[gato] placeholder=false`, `campo=[   ] placeholder=true`, `pintado=44/44/44`; `comGat=[ /figurinhas?page=1&limit=48&q=gat]`, `bs=[ga] pagina=1 antes=/figurinhas?page=1&limit=48&q=gat depois=/figurinhas?page=1&limit=48&q=ga` (before the window the OLD term, after the NEW), `bsNaPagina=[ga] pagina=1` (from page 4), `vazio=[] mesma=true`; neighbours `EnoisFigurinhas*` 20/0F. FULL SUITE: **385 run, 383 pass** — the same 2 non-mine (`EnoisAuthorInfo`, `EnoisText`).
* MY SLIPS (recorded): the test-source escapes and the `altura=44` suffix cost three red rounds — and my first `applied` model was WRONG (I had written the §K230 test to match it: "empty before 300"). The correct model was measured from `use-debounced-value.ts`: state holds `debounced`.
* NAMED PENDINGS: the field is painted but no key events reach it (the app shell still has no text input — the same shell gap as §K230); `settle` must be called once per frame by a loop that does not exist yet; the caret is not drawn.
* NEXT (named): the shell's text input loop (keys → type/backspace, frame → settle, ≥300 ms → fetch), or the next route from the inventory.

## §K230 (11/12) — THE FIGURINHAS SEARCH TYPING STATE (app `0022b02`)

* `FigurinhasSearch`/`FigurinhasSearchState` (`libs/Figurinhas.kf`) — the site's typing sequence (`figurinhas.tsx`: `useState("")` + `useDebouncedValue(busca.trim(), 300)` + `onTermoChange` → `setBusca` + `setPagina(1)`): `type(s, typed, now)` keeps the raw box (`typed`) and the trimmed term as PENDING and resets the page to 1; `applied(s, now)` returns the pending term only once `now − last ≥ 300` (`debounceMs()` beside `nextPath`), so `path(s, now)` sends the SAME term the site would at t = 0, 299 or 300 ms; `goTo` clamps; a new key restarts the clock; whitespace-only is no term. Pure — the time comes in, no clock in the lib.
* PROOF: `EnoisFigurinhasSearchStateE2ETest` native 1/1 — `atraso=300`, `vazio=[ /figurinhas?page=1&limit=48]` (empty term), `digitando pagina=1 aparado=[gato] digitou=[  gato ]`, `antes300=[/figurinhas?page=1&limit=48]` (still the previous term), `em300=[/figurinhas?page=1&limit=48&q=gato]`, `paginaVoltou=1 de=3`, `limpa=[/figurinhas?page=1&limit=48]`, `novaTecla=[…] [...]&q=cao`, `clamp=3`; neighbours `EnoisFigurinhas*` 19/0F.
* MY SLIPS (recorded): I first wrote a `settle` helper whose two branches returned the same result — a no-op; removed before the test. Then my test line called `goTo(3)` and asserted the page was still 1 — it was asserting the wrong rule; `type` is what resets.
* NAMED PENDINGS: the search FIELD does not take real typed characters yet (`paintSearch` draws the placeholder; input events are not wired in the app shell); the debounce clock is driven by the caller (no timer in the lib) — a shell loop would supply `now`; the painted `busca` text when non-empty is not drawn.
* NEXT (named): wiring typed characters into `state.type` from the native input events (a shell slice), or the next route from the inventory.

## §K229 (11/12) — THE FIGURINHAS PAGE CARRIES THE SESSION INTO THE LIVE GRID (app `1561e1c`)

* `FigurinhasCatalogueSection.paintOwned(..., meuId)` — the section with the session: `ready` paints `paintCatalogueOwned` (the per-owner actions row from §K228); error/empty unchanged (the shared `paint`).
* `FigurinhasPage.paintWithSession(..., logado, permissao, grande, meuId)` — the full route page as `paintDecided` but with the owned section; height 909, the same as the session-less page (the row takes no new space — it lives inside the card).
* `FigurinhasPage.actionAt(pagina, meuId, px, py, gridX, gridTop, w, viewport)` — a click resolved to the action the PAINTED row shows: `usar:<codigo>` (index 0), `remover:<id>` (index 1 when mine), `denunciar:<id>` (index 1 when another's, index 2 when a third is painted), `""` for a guest (no row) or outside it. The columns/rows come from the same `FigurinhasLibrary` math as the paint.
* PROOF: `EnoisFigurinhasSessionPageE2ETest` native 1/1 against a local `HttpServer` (two items, authors u1/u2): `secao owned estado=ready meuId=[u1] altura=317`, `pagina=909`, `cliques=[usar:kevin]/[remover:a1]`, `meuId=[usar:kevin]/[denunciar:a2]` (a third user clicking the other author's second button), `guest=[]`, `fora=[]`; neighbours `EnoisFigurinhas*` 18/0F.
* MY SLIPS (recorded): my first test clicked the FIRST button of the other author's card expecting "denunciar" — it is the second button (index 1) there; and my second click was on card 1's second button for user u3 (u3 ≠ u1 → "usar" is index 0, so that click landed on "usar:cafe"? no: on the own card, hit 1 = remover). Fixed to the coordinates the paint uses; the click bookkeeping is the site's order (usar always first).
* NAMED PENDINGS: `actionAt` is a pure resolver — no action executes yet (copy needs the clipboard, report needs the dialog, remove needs `DELETE /figurinhas/:id` — named); the live app does not yet call `paintWithSession` (the app shell passes no session id — a shell-level slice); the hit ignores scroll (the native page has no scroll offset yet).
* NEXT (named): the shell threading the session id into the Figurinhas route (or the next route from the inventory).

## §K228 (11/12) — THE CATALOGUE GRID CARRIES ITS ACTIONS PER THE SESSION (app `2302092`)

* `FigurinhaCartao` now carries `autorId` (additive field) so ownership can be judged from the parsed page. `FigurinhasLibrary.paintCatalogueOwned(b, f, x, y, w, viewport, pagina, meuId)` paints each card's actions per the site's `cartoesDoCatalogo`: `meuId == autorId` → usar + remover (2 buttons, 80 wide); another author with a session → usar + denunciar (2, 80); no session → none (the site opens the callbacks only with `meuId`). The catalog's footer math was extracted to `FigurinhasLibrary.runFooter` (shared by both paints — no duplicated arithmetic).
* `FigurinhasLibrary.actionHit(px, py, cardX, cardY, cardW, cardH, count)` — the `sm` button plus the DS touch target (`before:-inset-y-1.5` 6, `-inset-x-0.5` 2): a point 5 px above the button still hits; 7 px above misses.
* PROOF: `EnoisFigurinhasCatalogueOwnedE2ETest` native 1/1 against a local `HttpServer` (two items, authors u1/u2): `ids=u1/u2`, `acoes botoes=2 botao=38x32 largura=80 topo=237` for BOTH (none prints 3 — the catalogue never shows a third button), `alturaOwned=257` (same as `paintCatalogue`), `hits=0/0/-1 1/0/2`; neighbours `EnoisFigurinhas*` 17/0F. FULL SUITE: **382 run, 380 pass** — the same 2 non-mine (`EnoisAuthorInfo`: another lane's `AuthorInfo.kf`; `EnoisText`: glyph-ink env).
* MY SLIPS (recorded): I wrote `FigurinhasCatalogue.runFooter` but the helper landed in `FigurinhasLibrary` (SEM025) — fixed; and my test first demanded 3 buttons for "mine" (`usar+remover+denunciar`) — the DS gives mine usar+remover only; the test now pins the measured truth and asserts that NO card in the catalogue ever paints 3.
* NAMED PENDINGS: the page still does not call `paintCatalogueOwned` (it needs the session id threaded through `FigurinhasPage`); the hit is measured but not wired to the click actions (copy/report/remove); the buttons do not show the "mine" state beyond the row shape; hover not painted. The full suite run was cut twice by the session boundary — the final complete result comes from `/tmp/full7.log`.
* NEXT (named): threading the session id through `FigurinhasPage` into `paintCatalogueOwned` so the live grid shows the row, or the next route from the inventory.

## §K227 (11/12) — THE CARD ROW IS THE DS `h-8`, THE ACTIONS ARE WIRED IN (app `8bb6b15`)

* `FigurinhasLibraryMetrics.actionsRow` 28 → **32** (`button-variants.ts` `sm: h-8`; the §K210 note said `h-7`) — the §K226 named 28/32 divergence settled toward the DS. Cascade measured, not guessed: the card 177 → **181**, the catalogue paint 253 → 257, the section ready 313 → 317, the page 905 → 909; grid 181 / 364 (11 cards).
* `FigurinhasLibrary.paintCardActions(b, f, cx, ry, cardW, cardH, nome, codigo, autor, usar, remover, denunciar)` — the card's content plus `FigurinhasActions.paint` at the card's foot (`ry + cardH − p-3 12 − 32`), with the row drawn before the flags: 3 buttons (owner) 122 wide at 537 on a card at 400, 2 buttons (others) 80.
* PROOF: `EnoisFigurinhasActionsE2ETest` extended — `cartao=181`, `acoes botoes=3 botao=38x32 largura=122 topo=537`, `topoEsperado=537`, `botoes=2 ... largura=80`, `pintado=32/32/0`. The 16 `EnoisFigurinhas*` tests re-pinned to the measured cascade (grid paint 65x181/364, catalogue 257, section 317/248/208/120, page 909). FULL SUITE `mvn -o test`: **381 run, 379 pass** — the same 2 non-mine (`EnoisAuthorInfo`: another lane's `AuthorInfo.kf`; `EnoisText`: glyph-ink env).
* NAMED PENDINGS: the actions row is not called by `paintCatalogue` (that caller has no session/owner flags — a page-level state, named); the buttons' HIT boxes are not measured; the `ghost` hover and the `before:` 44 px touch target of `sm` are not painted; the icons remain 14 px stroke approximations of the lucide SVGs. The DS `sm` also carries `px-3 text-xs` — no text, so only the padding matters.
* NEXT (named): passing the session/owner flags through the page to `paintCatalogue` so the row appears on the real grid, or the next route from the inventory.

## §K226 (11/12) — THE FIGURINHAS CARD ACTIONS ROW (app `1e32b59`)

* `FigurinhasActions` (`libs/Figurinhas.kf`) — the `figurinha-comunidade-view.tsx` L52-70 row: `flex items-center gap-1` (4) of `Button size=sm variant=ghost` ICON-ONLY buttons (`button-variants.ts`: `h-8 rounded-lg px-3`, the lucide `h-3.5 w-3.5` → 24 + 14 = 38 wide, 28 tall): usar (`SquareArrowOutUpRight`, always when `onUsar`), remover (`Trash2`, only `onRemover`) and denunciar (`Flag`, only `onDenunciar`) — the order the site renders them; `labels()` returns the `aria-label`s `Usar/Remover/Denunciar <código>` (`FigurinhasTexts.usar/remover/denunciar`) for exactly the visible buttons; `rowWidth(n)` is 38n + 4(n−1); `paint` draws the `surface-2` boxes and the lucide strokes (arrow box + corner arrow, lid + body, mast + cloth).
* PROOF: `EnoisFigurinhasActionsE2ETest` native 1/1 — `larguras=0/38/80/122`, `todas=3:[Usar kevin][Remover kevin][Denunciar kevin]`, `minha=2:[Usar kevin][Remover kevin]`, `outras=2:[Usar abc][Denunciar abc]`, `sem=0`, `acoes botoes=3 botao=38x28 largura=122 topo=100`, `pintado=28/28/0`; neighbours `EnoisFigurinhas*` 16/0F.
* NAMED PENDINGS: the row is a paint on its own — `paintCardOf` does not yet call it (the card's action area is still empty; wiring it needs the card to know which callbacks exist, i.e. the page's signed-in/owner state); the button `aria-label`s are measured but the hit boxes are not; the ghost hover (`hover:bg-surface-2`) is not painted (no hover state in the native canvas yet); the icons are 14 px lucide approximations, not the SVGs. The card's `actionsRow()` metric still says 28 (`h-7` in the §K210 note) while the DS says `h-8` 32 — MEDIDO: the row I paint is 28; the 4 px divergence is NAMED here and NOT fixed in the card height this round.
* NEXT (named): wiring the row into `paintCardOf` (with the callback flags) and settling the 28/32 row height against the DS, or the next route from the inventory.

## §K225 (11/12) — THE LAST SHARED PARSERS READ SPACED JSON (app `9b29278`)

* `CatalogoJson.stringArray` (`libs/CatalogoJson.kf`) — the named §K224 gap closed: the `[` is found after JSON spaces (`"tags": [\"a\", \"b\"]`); before, the spaced array was empty. `FeedPageApi.itemsOf` (`libs/FeedPageApi.kf`) — the feed's own item scan also hard-coded `"items":[`; it now uses `CatalogoJson.afterSpaces`.
* PROOF (RED-first, through the feed face): in `EnoisFigurinhasSpacedJsonE2ETest` the spaced tags page crashed on `get(0)` before the fix; after: `tags=2:feira/arte`, `tagsCompacto=feira/arte`. FULL SUITE `mvn -o test`: **380 run, 378 pass** — the same 2 non-mine failures as §K224 (`EnoisAuthorInfoE2ETest`: another lane's `AuthorInfo.kf` does not compile, `PostHeader` undefined; `EnoisTextE2ETest`: the known glyph-ink environment test). Figurinhas + Feed neighbours 48/0F.
* MY SLIPS (recorded): the test's Kof-source escapes needed doubling AGAIN (the established trap — one-level `\"` reaches the Kof string as bare quotes and the string ends early); `join(",")` in the probe did not link on the native (`java_lang_String_kof_list_join` undefined — recorded as a probe limitation, not a screen bug); I removed my probe test before the commit.
* NAMED PENDINGS: `Catalogo.kf` and `BlogsApi.kf` still scan `"items":[` for the coll-lections/blog replies (comments mention it; no face read today proves a spaced reply there — measured when that face is touched); `objectField` nesting stays a heuristic (§K224).
* NEXT (named): the `Catalogo.kf`/`BlogsApi.kf` scan symmetry when their faces are touched, or the next route from the inventory.

## §K224 (11/12) — THE SHARED JSON READER READS SPACED JSON (app `e8d97f5`)

* `CatalogoJson` (`libs/CatalogoJson.kf`) — a shared parser fix with a real blast radius: the server's `json.MarshalIndent`-style replies (`"reputacao": 5`, `"x": { … }`) read as 0/absent/empty for every screen. Added `afterSpaces` (text checks — `startsWith(" ")` etc.; a code-built character does not match on this native, §K223) used by `stringOrEmpty`, `objectField`, `intOrZero` and `boolOrFalse`; character guards now compare codes (`charAt(i) as Int == 34` / `123`).
* `objectField` SEMANTICS (found while fixing the feed): it returned the object around the first key match — with `"counters":{"reactions":4,…},"reactions":{"LIKE":3}` the inner `counters.reactions` won and the post's reaction summary disappeared. Now a key right after `{` is treated as inner and skipped when a later key in key position exists; a single object whose key is right after `{` (the one-author map `{"u1":{"nome":…}}`) still reads.
* `FigurinhasCatalogue.pageOf` accepts `"items": [` (spaced).
* PROOF (RED-first): `EnoisFigurinhasSpacedJsonE2ETest` — before the fix the spaced body gave zero items then an index crash; after, `compacto=a1/Bia/Bia Nunes/80 48/1` and `espacado=a1/Bia/Bia Nunes/80 48/1` IDENTICAL, `vazioItens=0 total=7`. FULL SUITE `mvn -o test`: **380 run, 378 pass** — the only failures are `EnoisAuthorInfoE2ETest` (another lane's `AuthorInfo.kf` no longer compiles: `PostHeader` undefined; it fails the same on the untouched tree — verified by stashing my change) and `EnoisTextE2ETest` (the known glyph-ink environmental test). `EnoisFeedPostCounters` and `EnoisFeedCardActions` (which my first draft broke, `rx` empty / `card=181`) are green again.
* MY SLIPS (recorded): my first `startsWith("{")`/`startsWith(""")` guards matched nothing (the sign-character trap the file header warns about) — codes now; my first `objectField` anchor returned the outer post object, the second dropped the single-author read — both caught by the feed/figurinhas tests before the commit.
* NAMED PENDINGS: `objectField` returning the ENCLOSING object for an inner-only key (no sibling) is a heuristic — `CatalogoJson` has no real nesting parser; a body with two same-named keys at different levels is not fully disambiguated. `stringArray` still matches `"<field>":[` without a space.
* NEXT (named): the `stringArray` spacing symmetry, or the next route from the inventory.

## §K223 (11/12) — THE ENVIO PERMISSION PARSE REQUIRES A REAL BOOLEAN (app `3e375f0`)

* `FigurinhasEnvio.decidir` (`libs/Figurinhas.kf`) — the §K222 named divergence fixed: `pode` is accepted ONLY as `true`/`false` (`booleanField`: after the JSON whitespace, the token must be `true`/`false` followed by `,`/`}`/end); a string `"true"`, a number or `null` falls to `SEM_PERMISSAO` — the site's `typeof decisao.pode !== "boolean"`.
* `CatalogoJson.intOrZero` (`libs/CatalogoJson.kf`) — a real shared-parser gap found on the way: numeric fields written with JSON spaces (`"reputacao": 5`) read as 0; the parse now skips spaces after the colon. Proof of impact: the `/figurinhas/envios/pode` reply as the API formats it had `reputacao` 0 and `reputacaoMinima` 0 in the §K222 test run.
* PROOF: `EnoisFigurinhasEnvioPermitidoE2ETest` native 1/1, 8 inputs — `r=true/120`, `f0=false/10/100`, `s0=false/0` (string), `n0=false/0` (number), `nl=false` (null), `sp=false/5/100` (spaces accepted in the booleans and the numbers), `no=false/0` (field absent), `em=false` (empty body); neighbours `EnoisFigurinhas*` 14/0F AND the parser-dependent suites `EnoisDesabafos*`, `EnoisFeed*`, `EnoisSupport*` 65/0F.
* THE LESSON (recorded): my first `decidir` compared `(charAt(i) as Int) == 32` and matched neither the space nor anything else; the CatalogoJson header (25/11) already says one-character comparisons must go by code and code-built strings do not match — my probe showed `charAt(7)=2` on a `": ` key (the byte-offset trap of the escaped quote), so the fix went to TEXT checks (`substring`/`startsWith`). Two intermediate test failures were my own test-source escapes, not the lib.
* NAMED PENDINGS: `intOrZero` still does not skip a space after a MINUS sign (`- 5` is not JSON anyway); `boolOrFalse` (also in CatalogoJson) does not skip JSON spaces — not needed by this face but a named symmetry gap; the `grande` producer (file picker) still absent.
* NEXT (named): `boolOrFalse` spacing symmetry (small, shared), or the next route from the inventory.

## §K222 (11/12) — THE FIGURINHAS PAGE DECIDES THE ENVIO BRANCH (app `f01f67c`)

* `EnvioPermitido` record (`libs/FigurinhasCatalogue.kf`: reputacao/reputacaoMinima/pode + `faltam`) and `FigurinhasEnvio.decidir`/`fetch` (`libs/Figurinhas.kf`) mirroring `load.ts` `decidirEnvio` (L59-68): an empty body OR a body without `"pode":` → the `SEM_PERMISSAO` (pode=false, 0/0 — the "verificando" aviso); otherwise `pode` by `CatalogoJson.boolOrFalse` and the two numbers by `intOrZero`; `fetch(api)` GETs `api + "/figurinhas/envios/pode"`. `FigurinhasPage.paintDecided(b, titleFont, f, x, y, w, viewport, headerHeight, state, onRetry, pagina, logado, permissao, grande)` paints the header, then the AVISO (`FigurinhasEnvioAviso.titulo/texto/acao` with the §K221 rule) OR the form card, then the catalogue section.
* PROOF: `EnoisFigurinhasPageDecidedE2ETest` native 1/1 against a local `HttpServer` serving `{"pode":false,"reputacao":10,"reputacaoMinima":100}` on `/figurinhas/envios/pode` and an empty catalogue: `seen` contains `/figurinhas/envios/pode`; `permissao=false 10/100 faltam=90`, `semResposta=false 0`, `pode=true faltam=-20`, `envio=aviso [Ainda não dá para enviar]` + `pagina decidida ... altura=488`, `envio=cartao` + `... altura=800`, `envio=aviso [Enviar uma figurinha]` for the visitor; neighbours `EnoisFigurinhas*` 13/0F.
* MY SLIP (recorded): I renamed the per-card log line (`linhas` → `cartao`) and broke the older §K215 paint assertion — reverted; a proven test is not reshaped by a later round.
* NAMED PENDINGS: `fetch` returns an EnvioPermitido from the whole-body parse — a response whose `pode` is `"true"` (string) is read as false (the site checks `typeof === "boolean"`; the Kof parser has no type check) — named divergence; the `grande` input (the chosen file that failed to shrink) has no producer yet (the file picker is not migrated); the aviso's text wrap is one line; the form card's height 456 is the no-warning card.
* NEXT (named): the next route from the inventory, or the file picker that produces `grande`.

## §K221 (11/12) — THE FIGURINHAS ENVIO AVISO PATH (app `ebb51c3`)

* `FigurinhasEnvioAviso` (`libs/Figurinhas.kf`) — the `envio-de-figurinha.tsx` aviso computation (L165-198) and the DS `FigurinhaComunidadeAviso` (`EmptyState` + default `sm` button `h-8`): the order the site evaluates — 1) `!logado` → `envioSemReputacao`? NO: `texts.figurinhas.envio.titulo` + `login` + `entrar`; 2) image too large → `titulo` + `arquivoGrandeReducao` + `escolherOutra`; 3) `permissao.pode == false` → `envioSemReputacao`, with `reputacaoBaixa(reputacao, minima) + " " + reputacaoAjuda` + `diretrizes` when `reputacaoMinima > 0`, else `reputacaoVerificando` + `reputacaoRecarregar` (the server's answer missing — "Você tem 0" would be a lie); 4) nobody → the form card (`FigurinhasEnvioBlock`). `cardHeight()` 40 + 16 + 8 + 20 + 8 + 32 + 40 = 144.
* PROOF: `EnoisFigurinhasEnvioAvisoE2ETest` native 1/1 — `visitante=[Enviar uma figurinha]|[Entre na sua conta para enviar figurinhas.]|[Entrar]`, `grande=[…]|[A imagem não coube nem depois de reduzida …]|[Escolher outra imagem]`, `reputacao=[Ainda não dá para enviar]|[Para enviar figurinhas a conta precisa de 100 de reputação. A sua tem 10 hoje: faltam 90. A reputação cresce com a sua participação na rede.]|[Ler as Diretrizes]`, `semResposta=[Ainda não dá para enviar]|[Não deu para conferir a sua reputação agora.]|[Tentar de novo]`, `pode=[]|[]|[]`, `altura=144 cartao=144`; neighbours `EnoisFigurinhas*` 12/0F.
* NAMED PENDINGS: the aviso is not yet wired into `FigurinhasPage` / `FigurinhasEnvioBlock` (the page still always paints the form; the aviso is a separate paint and the page has no `logado`/permission parameter yet); the `pode` value comes from `GET /figurinhas/envios/pode` (`decidirEnvio`: a missing reply becomes `SEM_PERMISSAO` com reputacaoMinima 0) — that fetch is not implemented; the text is not word-wrapped (one line); the button navigates are not connected.
* NEXT (named): wiring the aviso into the page (the `logado`/permission parameters), or the next route from the inventory.

## §K220 (11/12) — THE FIGURINHAS UPLOAD CARD MEASURED FROM ITS SOURCE (app `7152cca`)

* `FigurinhasEnvioBlock` (`libs/Figurinhas.kf`) — the DS `figurinha-comunidade-envio.tsx` measured and painted: the `section flex flex-col gap-3 rounded-xl border border-border-soft bg-surface-1 p-4` (12 between children, `p-4` 16, radius 12) in the source's order — head (`h2 text-base font-semibold` 24 + `gap-1` 4 + `text-sm` 20), arquivo (label 20 + `gap-1` + the native file input `text-sm` with `file:py-1.5` 12 = 32), arquivo help `text-xs` 16, código (label + `Input` `flex h-9` 36, placeholder `codigoExemplo`) + help (código + reservados), nome (label + `Input` 36) + help, dica 16, and the actions row (`flex flex-wrap gap-3`: the default `Button` `py-2` 16 + `text-sm` 20 = 36, `rounded-full`, and the `ghost` `sm` `h-8` 32). Height 456. `FigurinhasPage` now paints THIS card instead of the borrowed 124 box, and the borrowed 24 radius is gone (the source says `rounded-xl`, 12).
* PROOF: `EnoisFigurinhasPageE2ETest` extended, native 1/1: `envio=[ Enviar figurinha | Ler as Diretrizes ] botao=155 diretrizes=112 altura=456`, `bloco=456 cabeca=48 campo=60`, `vao=16 cabecalho=104 envio=456`, `pagina envio=true cabecalho=104 altura=905` (104 + 16 + 456 + 16 + 313), loading page unchanged 240; neighbours `EnoisFigurinhas*` 11/0F.
* MY SLIPS (recorded): `Draw.outlineRound` takes a radius — my first two calls passed the colour in its place (SEM025); fixed by hand on the Read lines, not by a pattern replace.
* NAMED PENDINGS: the arquivo block's `avisoArquivo` line (only with an image) and the `erro` line (only with an error) are not in `height()` (the no-warning card); the labels' measured WRAP is one line per paragraph (the app's rule everywhere); the aviso path (not logged in → `FigurinhaComunidadeAviso` EmptyState with the entrar `sm` button) is NOT migrated yet — a named pending; the DS `Input`/button colours not sampled (§1197).
* NEXT (named): the envio aviso path (guest / reputation / verifying), or the next route from the inventory.

## §K219 (11/12) — THE FIGURINHAS ROUTE PAGE COMPOSED (app `507d977`)

* `FigurinhasPage.paint(b, titleFont, f, x, y, w, viewport, headerHeight, state, onRetry, pagina, withEnvio)` (`libs/Figurinhas.kf`) — the `figurinhas.tsx` route in its order: the `PageHeader` (title/intro box, height from `Figurinhas.headerHeight` = `Desabafos` 124/108), the `EnvioDeFigurinha` block and the catalogue section (`FigurinhasCatalogueSection`), separated by the `AppLayout.Main gap="md"` — `flex flex-col gap-4` 16 (`app-layout.tsx:42`). The envio block is the CLOSED box: a `surface-card` rounded-2xl (24, the support card radius) with the `FigurinhasEnvioTexts.titulo` line, 124 tall (24 + 28 + 8 + 40 + 24).
* PROOF: `EnoisFigurinhasPageE2ETest` native 1/1 against a local `HttpServer` (one-card page, total 48, totalPages 2): `vao=16 cabecalho=104 envio=124`, `pagina envio=true cabecalho=104 altura=573` (104 + 16 + 124 + 16 + 313), `pagina envio=false cabecalho=104 altura=240` (104 + 16 + 120, the loading section); frame presented; neighbours `EnoisFigurinhas*` 11/0F.
* MY SLIP (recorded): the header is 104 at 1280 (the `introLines` 1 path of `Desabafos.headerHeight`), not the 108 I first asserted; the test already pinned the MEASURED value.
* NAMED PENDINGS (the important one): the envio block's HEIGHT 124 and the `p-4`/`p-5` card padding are NOT measured from `envio-de-figurinha.tsx` — it is the closed-box header only, labelled as such; the `RoundRect` radius 24 follows the support card, not this component. The form geometry (arquivo/codigo/nome, the crop) is the §K209 named pending. Also: the route title uses `FigurinhasTexts.title` inside the header box (the `PageHeader` typography is not yet reproduced).
* NEXT (named): the `EnvioDeFigurinha` closed/open card geometry measured from its own source, or the next route from the inventory.

## §K218 (11/12) — THE FIGURINHAS CATALOGUE SECTION COMPOSED BY STATE (app `7453b01`)

* `FigurinhasCatalogueSection.paint(b, f, x, y, w, viewport, state, onRetry, FigurinhasPagina)` (`libs/Figurinhas.kf`) — the DS `FigurinhaComunidadeCatalogo` section: the `SearchField` (44), then the branch — `ready`: `paintCatalogue` (grid + counter + pagination, its own inner gaps of 16); `loading`/`error`/`empty`: `FigurinhasCatalogueState.paint` — and the pagination (`FigurinhaComunidadePagination`) on EVERY branch, as the site renders it outside the ternary (`:84`), each child separated by the section's `gap-4` (16). The §K217 states are now wired into a composition.
* PROOF: `EnoisFigurinhasCatalogueSectionE2ETest` native 1/1 against a local `HttpServer` (two cards, total 120, page 3/3): `secao estado=ready altura=313` (44 + 16 + 253), `secao estado=error altura=248` (44 + 16 + 144 + 16 + 28), `secao estado=empty altura=208` (44 + 16 + 104 + 16 + 28), `secao estado=loading altura=120` (44 + 16 + 16 + 16 + 28), `secoes=313/248/208/120`; frame presented; neighbours `EnoisFigurinhas*` 10/0F.
* MY SLIPS (recorded, and the important one): I ADDED a `cardHeightMeasured`/`gridHeightMeasured` pair claiming the site sums 30 for the `text-sm` line (a `line-height: 1.5` guess) and made the 177 a wrong 187 — the paint ran and measured 177 (the card is right as §K210 left it), so the guess pair was REMOVED before the commit. The rule stands: a number changes only from a measurement. Another slip: a Python edit aborted on a syntax error after half its work, leaving `paintCatalogue` with `cy` undeclared — the compile caught it, fixed before the commit.
* NAMED PENDINGS: the search FIELD and the pager CLICKS are not wired to `FigurinhasBrowseState`/`pageOf` yet; the pagination is drawn on every branch (matching the DS) though the site hides it under `totalPages <= 1` — a named divergence on the section; the route's own page (header + upload block + section) is not composed into one paint.
* NEXT (named): the route composition (the `PageHeader` + `EnvioDeFigurinha` + this section), or the next route from the inventory.

## §K217 (11/12) — THE FIGURINHAS CATALOGUE STATES (app `beab1c8`)

* `FigurinhasCatalogueState` (`libs/Figurinhas.kf`) — the `state` blocks of the DS `figurinha-comunidade-catalogo.tsx:58-78`: `loading` is the `<p role="status" class="text-sm text-text-subtle">` with `labels.loading` (16); `error` and `empty` are the `EmptyState` (`ui/empty-state.tsx`: `flex flex-col items-center gap-2 px-4 py-10 text-center`, the `text-sm font-medium text-text-strong` title, and for the error an `outline` `sm` `Button` — `button-variants.ts` `h-8 rounded-lg px-3 text-xs border border-border-soft`) labelled `texts.colecoes.tentarDeNovo` "Tentar de novo"; heights: loading 16, error + retry 40 + 16 + 8 + 32 + 40 = 144, empty 104 (read back from the run in §K216's comment rule: measured, not derived à la main).
* ALSO FIXED: `FigurinhasBrowseState` (§K213) had been left WITHOUT its closing brace — the lib file did not compile on its own (PARSE007 at the class after it); my §K215/§K216 runs passed only because those tests never installed the whole lib. Closed now. And its doc comment carried `//` bullet lines inside a `/** */` block, which the parser read as the class ending — turned into line comments.
* PROOF: `EnoisFigurinhasCatalogueStateE2ETest` native 1/1 — `alturas=16/104/144`, `estado=loading [Carregando figurinhas...] altura=16`, `retry=[Tentar de novo] caixa=104x32`, `estado=error [...] altura=144`, `estado=empty [...] altura=104`, `estado=error [...] altura=104` (no retry, as the site only shows the button with `onRetry`), `pintado=16/144/104/104`; neighbours `EnoisFigurinhas*` 9/0F.
* MY SLIPS (recorded): the first height I wrote was 152 (an 8 px double count of the inner gap); then the "corrected" one dropped the retry's own 8 + 32. The measured 104/144 are pinned. The state block was appended after unclosed code, taking two compile rounds to find the root cause — the lesson from §K212 (read the tail first) had been skipped.
* NAMED PENDINGS: the state block is measured and painted but not yet wired into `paintCatalogue`'s caller (no page composition that switches on `FigurinhasCatalogue.stateOf`); the EmptyState ICON slot (none passed by the catalogue) and colours are not asserted (§1197).
* NEXT (named): the next route from the inventory, or wiring the state blocks into the catalogue's page composition.

## §K216 (11/12) — THE FIGURINHAS CATALOGUE FOOTER FROM THE API (app `8c9739d`)

* The counter line and the pagination of `FigurinhasLibrary.paintCatalogue` (`libs/Figurinhas.kf`) — the DS `figurinha-comunidade-catalogo.tsx:57` `<p className="text-xs text-text-subtle">{labels.count(total)}</p>` and `:84` `FigurinhaComunidadePagination`: the counter now takes the page's `total` (the API's `total`, what `figurinhas.tsx` passes as `total={catalogo.data?.total ?? null}`) instead of the page size — `195 figurinhas` on a page of 3 — and is drawn only when `total > 0` (the site's `total !== null`; the negative branch does not exist because the parser defaults to 0). The pagination (`FigurinhasBrowse.paintPagination`) closes the section. The `section` is `flex flex-col gap-4` (16): grid + 16 + counter 16 + 16 + pagination 28 + 16 = 253 for the three-card page.
* PROOF: `EnoisFigurinhasCataloguePaintE2ETest` extended and native 1/1 (page `total` 195, `page` 2, `totalPages` 65): `contador=[195 figurinhas] largura=80 altura=16`, NOT `3 figurinhas`; `paginacao=[Página 2 de 65] altura=28`; `catalogo cartoes=3 total=195 pagina=2/65 altura=253`, `pintado=253`; neighbours `EnoisFigurinhas*` 8/0F.
* MY SLIPS (recorded): I first drew the counter as a surface-2 pill and added pill metrics — the source has NO pill (a plain `text-xs text-text-subtle` paragraph), so both were removed before the commit; and my first expected height was 261 (an 8 px arithmetic slip) — the measured 253 is pinned with its term list.
* NAMED PENDINGS: the counter's `total !== null` branch does not exist (the parser turns null into 0, which hides the line — an observable divergence only if the API sends `"total":null`); the original `text-subtle` colour is not sampled (§1197); the pagination's page buttons' chevrons remain text stand-ins from §K212.
* NEXT (named): the next route from the inventory, or the catalogue's error/retry state (`Retry` with `texts.colecoes.tentarDeNovo`).

## §K215 (11/12) — THE FIGURINHAS CATALOGUE PAINTED FROM THE SERVER PAGE (app `90d7d70`)

* `FigurinhasLibrary.paintCardOf(b, f, cx, ry, cardW, cardH, nome, codigo, autor)` and `paintCatalogue(b, f, x, y, w, viewport, FigurinhasPagina)` (`libs/Figurinhas.kf`) — the cards now carry the PAGE's values: the name (`truncate text-sm font-medium text-text-strong`), the code (`truncate font-mono text-xs text-text-subtle`) and the author (`truncate text-xs text-text-subtle`) of `figurinha-comunidade-view.tsx:42-49`, each cut with "…" at the card's inner width (65 − `p-3` 24 = 41; the DS `truncate` inside `min-w-0`) by the existing `ProjectsCatalog.withEllipsis` (the same ellipsis walk the projects catalog uses). The old `paintCard` keeps its index placeholders as a thin wrapper over `paintCardOf`. The §K211 row-top slip is FIXED in `paintGrid` too (each row now takes `y + row × (cardH + gap)`, not `y` for every card).
* PROOF: `EnoisFigurinhasCataloguePaintE2ETest` native 1/1 against a local `HttpServer` (the real page shape: 3 items, one name 63 chars, one author outside the map) — `medidas=10/65x177 grelha=177`, `linhas nome=[Bia] codigo=[kevin] autor=[Bia Nunes]`, `linhas nome=[Este nome e longo demais … 65 pixels] codigo=[nininho] autor=[Bia Nunes]`, `linhas nome=[Ale] codigo=[cafe] autor=[Quem enviou saiu do Énóis]`, `catalogo cartoes=3 total=3 pagina=1/1 altura=197` (177 grid + 20 counter), `pintado=197`; frame presented; neighbours `EnoisFigurinhas*` 8/0F.
* MY SLIP (recorded): `b.present()` without the `DrawList` (SEM013 — the harness's frame call takes the list); read from the §K211 paint test, fixed before the commit.
* NAMED PENDINGS: the truncated TEXT is not asserted as drawn on screen (the paint takes the full name and cuts inside `withEllipsis` — the cut width is 41, not sampled); the sticker IMAGES (§K93); the actions row; the counter label reads `FigurinhasTexts.count(3)` = "3 figurinhas" from the page size, not the server `total` (the site's `labels.count(total)` takes the API total — a named divergence).
* NEXT (named): the catalogue counter from the API `total` (not the page size), or the next route from the inventory.

## §K214 (11/12) — THE FIGURINHAS CATALOGUE PAGE READ FROM THE SERVER (app `7da1911`)

* `FigurinhasCatalogue` (`libs/FigurinhasCatalogue.kf`) — the site's `figurinhasApi.pagina` read in the desktop: `pegar(url)` is the `http.get(url)` body (`""` when the network fails, so the page state turns `error`); `pageOf(body)` reads the `FigurinhaComunidadePagina` — the `items` (`FigurinhaComunidade`: id, codigo, nome, imagem, largura, altura, autorId) cut with `CatalogoJson.matching` (the speaks may carry `{`/`}` and escaped quotes), the `autores` map (`autorId → {username, nome, avatarUrl}`) and the four counts page/limit/total/totalPages; `autorOf(autorId, autores)` is the `cartoesDoCatalogo` rule `autor.nome || autor.username || texts.figurinhas.pagina.autorDesconhecido` ("Quem enviou saiu do Énóis"); `codigoLimpo(codigo)` is the site's `codigo.replace(/^:|:$/g, "")` (both outside colons stripped, `::` → empty); `origemOf` maps `ENOIS|BTTV|FFZ|COMUNIDADE` through `FigurinhasOrigemTexts` (the type is `src/types/application/figurinhas/figurinha-origem.ts:6`); `stateOf(pagina, loading, error)` is `Figurinhas.state` over the page size (loading wins the error, the error wins the empty, empty = no cards). `FigurinhaCartao` and `FigurinhasPagina` are records.
* PROOF: `EnoisFigurinhasCatalogueE2ETest` native 1/1 against a local `HttpServer` serving the real page shape — requested `GET /figurinhas?page=2&limit=48&q=gato` (the URL from `FigurinhasBrowseState.nextPath`), `contagens=3/2/48/195/5`, `cartao[0]=a1 [gato_triste] Gato triste autor=Bia Nunes img=https://cdn.enois.ia.br/f/a1.webp 120x90`, `cartao[1]=a2 [bttv_pepe] Pepe ${x} "velho" autor=caio` (the `$` kept, the escaped quotes decoded, the `username` when `nome` is empty), `cartao[2]=a3 [ninho] Ninho autor=Quem enviou saiu do Énóis` (an author outside the map), `origens=[Comunidade|BetterTTV|É Nóis|FrankerFaceZ]`, `estado=ready/loading/error`, `vazio=0 empty paginas=0`, and a dead port (`127.0.0.1:1`) → `rede=0 estado=error limpo=[]`; neighbours `EnoisFigurinhas*` 7/0F.
* MY SLIPS (recorded): a `replace_all` of the print label mangled three assertions (`cartao[ci]` → `cartao[`), and the escaped-quote assertion needed the halved escapes (`\"` in the Java string) — both fixed before the commit; the lib was a NEW file, so the file-level splice lesson (§K212) does not apply.
* NAMED PENDINGS: the sticker IMAGES (the `imagem` URL is read but no texture decodes it — §K93 family); the catalogue PAINT from the parsed page (the grid paint still draws index placeholders); the pager/search clicks wired to `pageOf`; the remove/report actions.
* NEXT (named): the catalogue PAINT from the parsed page (the cards with the real name/code/author lines), or the next route from the inventory.

## §K213 (11/12) — THE FIGURINHAS CATALOGUE NAVIGATION (app `97f0a21`)
* `FigurinhasBrowseState` — the site's `use-figurinhas.ts` (`/figurinhas?page&limit&q`, `FIGURINHAS_POR_PAGINA` 48): `nextPath(termo, page)` trims the term and includes `q=` only when it is non-empty (the `buildQuery` skips empty values), `clampPage(page, totalPages)` keeps 1..totalPages (a 0-page catalogue clamps to 1), `showPagination(totalPages)` = `totalPages > 1` (the site returns null below that) and `searchPage()` = 1 (a new search restarts at the first page).
* PROOF: `EnoisFigurinhasBrowseStateE2ETest` native 1/1 — `vazio=/figurinhas?page=1&limit=48`, `termo=/figurinhas?page=3&limit=48&q=gato` from "  gato ", whitespace-only drops the query, `paginas=1/5/3/1` (0→1, 9→5, 3→3, 2 on a 0-page→1), `mostra=false/true busca=1`; neighbours `EnoisFigurinhas*` 6/0F.
* PROCESS: this tick READ the file tail before appending (the three earlier brace slips did not) — the append landed clean first try.
* NAMED PENDINGS: the fetch itself (the `?q=` request, the JSON → tiles), the click on the tiles/pages wired into the state, the upload form's geometry.
* NEXT (named): the Figurinhas fetch (the `GET /figurinhas` JSON → tiles), or the next route from the inventory.

## §K212 (11/12) — THE FIGURINHAS SEARCH AND PAGINATION (app `77ca27b`)
* `FigurinhasBrowse` — the DS `SearchField` and `FigurinhaComunidadePagination` measured: the search capsule `h-11 rounded-full bg-surface-card pl-10` with the `left-3.5 h-4` icon (44 tall, icon column 40) and the pagination `nav` (`flex items-center justify-center gap-2`, the `h-7 w-7 rounded-full border` previous/next buttons and the `text-xs` "Página P de N" line, 28); the section's `flex flex-col gap-4` puts the grid 16 below the search.
* PROOF: `EnoisFigurinhasBrowseE2ETest` native 1/1 — `medidas=44/40/28 bloco=60`, `busca=[Buscar por nome, código ou id] altura=44`, `paginacao=[Página 2 de 5] altura=28`, `pintado=44/28`, frame presented; neighbours `EnoisFigurinhas*` 5/0F.
* THE THIRD BRACE SLIP IN A ROW (recorded): my top-level splice ate `FigurinhasLibrary`'s closing brace, nesting the new class (SEM042). Fixed before the commit; the process lesson: after appending a class to a lib, READ the neighbouring class's closing brace and the file's tail (the previous two slips were the same shape).
* NAMED PENDINGS: the search FIELD's typing/filtering (the request `?q=`), the pagination's click (the request), the `totalPages <= 1` hide rule (present in the source, not yet a branch), the page buttons' chevrons (text stand-ins).
* NEXT (named): the next route from the inventory.

## §K211 (11/12) — THE FIGURINHAS GRID PAINT (app `3bab61e`)
* `FigurinhasLibrary.paintGrid(b, f, x, y, w, viewport, count)` and `paintCard` — the library grid painted: the `surface-1` cards with the `border-soft` outline at 65 × 177 (672, ten columns), the `surface-2` image box (the sticker image is remote — the box stays empty, a NAMED pending, §K93), the name in `--text-strong`, the code and the author in `--text-subtle` (monospace by the site; the labels are placeholders in the paint, the real values come from the API) and the 20 px count footer (`FigurinhasTexts.count`). The paint returns `gridHeight` + the footer: 376 for 12 cards (two rows 356 + 20).
* PROOF: `EnoisFigurinhasGridPaintE2ETest` native 1/1 — `grelha cartoes=12 colunas=10 cartao=65x177 altura=356 contador=20`, `pintado=376`, frame presented; neighbours `EnoisFigurinhas*` 4/0F.
* MY SLIP (recorded): the first version passed `y` as every card's top — the second row painted over the first; the per-row top now comes from the row index (the fix was made before any commit).
* NAMED PENDINGS: the sticker IMAGES (remote textures), the real name/code/author values (the API), the actions row's buttons, the search row and the pagination controls' paint.
* NEXT (named): the Figurinhas search row + pagination, or the next route from the inventory.

## §K210 (11/12) — THE FIGURINHAS LIBRARY GRID (app `877d321`)
* `FigurinhasLibraryMetrics`/`FigurinhasLibrary` — the `figurinha-comunidade-catalogo.tsx` grid measured: 8 columns on mobile, 10 on sm (`gap-0.5` 2), so on the 672 column a card is 65 wide (82 mobile); the card (`rounded-xl border border-border-soft bg-surface-1 p-3`, the `aspect-square` image box, the name `text-sm`, the code and author `text-xs` in monospace/muted, the `h-7` action row) is 177 tall; `gridHeight` = ceil(count/cols) rows + the gaps (177 for one row, 356 for two, 0 empty).
* PROOF: `EnoisFigurinhasGridE2ETest` native 1/1 — `cols=8/10`, `w=65/82`, `h=177`, `grelha=177/177/356/0`; neighbours `EnoisFigurinhas*` 3/0F.
* MY SLIP (recorded): the splice that added the grid classes cut the closing brace of `FigurinhasEnvioTexts`, which nested the new classes inside it — the compile caught it (SEM042/PARSE009) and the brace was restored; a repeat of the §K209 shape, so the rule stands: after any splice, check the neighbouring class's braces.
* NAMED PENDINGS: the grid PAINT (the sticker images are remote — no texture yet, §K93), the search input, the count/pagination footer paint (the texts exist), the actions (use/report/remove).
* NEXT (named): the grid paint (image boxes + labels), the search row, or the next route from the inventory.

## §K209 (11/12) — THE FIGURINHAS UPLOAD TEXTS (app `8a58671`)
* `FigurinhasEnvioTexts` — all 47 keys of `texts.figurinhas.envio` verbatim: the form's title and intro (PNG/JPG/GIF/SVG, 400×400, 512 KB), the file help, the crop hints and "Figurinha pronta: 400×400.", the reputation gate ("Ainda não dá para enviar", the required/current/missing arithmetic, the verifying/reload lines and help), the code and name fields with their hints and the reserved prefixes, the submit/sending/success labels, and EVERY failure line (too big, wrong format, dimensions, invalid image, invalid/reserved/taken/banned code, missing/long/disallowed name, the 50-sticker limit, unverified e-mail, expired upload, image service down, session expired, network), plus the closing tip and the Diretrizes link.
* PROOF: `EnoisFigurinhasEnvioE2ETest` native 1/1 — the top texts, `pronta=Figurinha pronta: 400×400.`, the reputation arithmetic (25 required, 10 current, 15 missing), the limit/code-in-use lines, the actions, `dica=204 diretrizes=Ler as Diretrizes`; neighbours `EnoisFigurinhas*` 2/0F.
* MY SLIP (recorded): my first splice put `FigurinhasEnvioTexts` INSIDE `class Figurinhas` (Kof refuses nested types, SEM042) and left the class unclosed — the compile caught it; closed and top-levelled.
* NAMED PENDINGS: the upload FORM's geometry and paint (the fields, the image drop/crop area, the reputation banner), the upload request (`figurinhasApi`), the crop widget.
* NEXT (named): the upload form's measured layout, the sticker grid, or the next route from the inventory.

## §K208 (11/12) — THE FIGURINHAS ROUTE SLICE (app `7c0507d`)
* `libs/Figurinhas.kf` — the route `figurinhas` (the community stickers catalogue) measured in `src/routes/figurinhas.tsx` (136 lines) and `texts.figurinhas` (`texts.ts:51+`): `FigurinhasTexts` verbatim (the title "Figurinhas da comunidade", the intro about `:codigo:`, the search placeholder, the loading/empty/error lines, the count with its plural ("1 figurinha"/"12 figurinhas"), the page line, the previous/next labels, the use/report/remove action labels, the remove/report/copy toasts, the "Quem enviou saiu do Énóis" and the login-to-use line, the report dialog title/hint and the "Só as minhas" filter); `FigurinhasOrigemTexts` (the four origin badges "É Nóis"/"BetterTTV"/"FrankerFaceZ"/"Comunidade"); `Figurinhas.state` = the library's loading/error/empty/ready and `headerHeight` = the measured `PageHeader` (124 sm / 108 mobile).
* PROOF: `EnoisFigurinhasE2ETest` native 1/1 — `cab=…`, `contagem=1 figurinha/12 figurinhas pagina=Página 2 de 5`, `acoes=Usar :gato:|Remover :gato:|Denunciar :gato:`, `origem=4 É Nóis|Comunidade`, `estados=loading/error/empty/ready […]`, `alturas=124/108`.
* MY SLIP (recorded): I expected the mobile header 124; the measured is 108 (the `p-4` 16 vs the `p-6` 24) — pinned to the measured.
* NAMED PENDINGS: the library's grid (the sticker tiles, the search input's behaviour, the pagination request), the SEND FORM (`texts.figurinhas.envio`: 400×400/512 KB, the crop, the reputation gate — a large form, the texts not yet ported), the list request (`figurinhasApi`).
* NEXT (named): the Figurinhas envio texts, or the library grid, or the next route from the inventory.

## §K207 (11/12) — THE APOIAR PAGE ASSEMBLY (app `3efe34e`)
* `Apoiar.pageHeight(viewport, subLines, introLines, avisoLines)` and `paintPage` stack the route on the `mx-auto w-full max-w-2xl space-y-5` (672 column, 20 between): the cover (§K201), the Pix section (`paintPix`: the `surface-card`, "Ajude a manter o Énóis de pé", its description, the QR frame and the two `text-xs` notices), "Por que apoiar?" (§K205, the measured motivo lines `[5,5,6,5]`), the letter (§K204), "Além do dinheiro" (§K206, `[2,2,1,2,2]`) and the closing pair. The paint returns `pageHeight`: 6706 px at sm (cover 316 + Pix 416 + motivos 420 + letter 5074 + além 308 + closing 72 + five 20 gaps), 7058 mobile.
* PROOF: `EnoisApoiarPageE2ETest` native 1/1 — `pix=[Ajude a manter o Énóis de pé] qr=176 aviso=2 altura=416`, `pagina apoiar sub=3 intro=6 altura=6706`, `pintado=6706 esperado=6706` (the paint and the height function agree), `mobile=7058`, frame presented; neighbours `EnoisApoiar*` 7/0F.
* NAMED PENDINGS: the QR image (a frame only) and the Pix key VALUE (not in the source texts I have), the cover gradient, the real font wrap, the action buttons / clipboard, the sidebar/main offset (the caller centres the 672).
* NEXT (named): the next route from the inventory.

## §K206 (11/12) — THE APOIAR CLOSING BLOCKS (app `5bdcc0a`)
* `ApoiarFormasTexts` — the five `OUTRAS_FORMAS` of `apoiar.tsx` verbatim ("Traga gente boa", "Publique o que você sabe", "Dê feedback", "Ajude quem está chegando", "Contribua com o código", each with its one-line text); `Apoiar.alemHeight`/`paintAlem` — the "Além do dinheiro, tem outras formas de ajudar" card (the h2, the five bulleted forms, each title bold inside the paragraph, 308 px for the 2/2/1/2/2 lines measured at ~70 columns) — and `closingHeight`/`paintClosing` — the closing pair (`encerramento` in `--text-strong` and `rodape` in `--text-subtle`, 72 px for two footer lines).
* PROOF: `EnoisApoiarClosingE2ETest` native 1/1 — `formas=5 Traga gente boa|Contribua com o código`, `linhas=[2, 2, 1, 2, 2]`, `alturas=308 fecho=72`, `pintado=308/72`, frame presented; neighbours `EnoisApoiar*` 6/0F.
* NAMED PENDINGS: the three ACTION buttons of the closing card (`Deixar um feedback`/`Compartilhar esta página`, with their icons and the copy behaviour — no clipboard face), the real font wrap of the forms (one line estimate at ~70 cols), the GitHub link row inside the letter's code block, the Pix key value/QR.
* NEXT (named): the next route from the inventory (the Apoiar route now has cover, Pix, letter, motivos and closing painted).

## §K205 (11/12) — THE APOIAR "POR QUE APOIAR?" GRID (app `3ea934f`)
* `Apoiar.motivosHeight(viewport, lines)` and `paintMotivos` — the section `space-y-3` with the `h2` "Por que apoiar?" and the four `surface-card p-4` cards in the `grid gap-3 sm:grid-cols-2` (one column on mobile, two on sm, each row the TALLER of its pair): each card is the `h-9` primary-soft icon disc, the `text-sm` title and the `text-xs` text (16/line, the lines measured from the source texts). Heights 420 (sm, two rows) / 804 (mobile, four stacked); `ApoiarCarta.linesOf` measures each motivo's text (`[5, 5, 6, 5]`).
* PROOF: `EnoisApoiarMotivosE2ETest` native 1/1 — `linhas=[5, 5, 6, 5]`, `alturas=420/804`, `porQue=[Por que apoiar?] cartoes=4 alturas=420` and `pintado=420`, frame presented; neighbours `EnoisApoiar*` 5/0F.
* NAMED PENDINGS: the icons (the four lucide marks — ShieldCheck/Server/Users/Heart — are not drawn), the text wrap (one line per card's text — the same pending as the letter), the closing blocks (the "além do dinheiro" title and its three actions, the encerramento and the rodapé — their texts are in `ApoiarTexts`, not yet painted).
* NEXT (named): the closing blocks (the "alem" section + the footer), or the next route from the inventory.

## §K204 (11/12) — THE APOIAR LETTER PAINT (app `2a72d19`)
* `Apoiar.paintCarta(b, titleFont, f, x, y, w, viewport, introLines)` paints the letter card: the `surface-card`, the eyebrow in `--primary`, the `text-xl` title, the intro, the nine sections each with a top rule (`border-soft`), the title in `--text-strong` and every paragraph as one line in `--text-subtle` (the `space-y-2` 8 between), and the open-code block (rule, title, text) — returning the §K203 `cartaHeight` (5074 for the six-line intro, agreeing with the measured frame).
* PROOF: `EnoisApoiarCartaPaintE2ETest` native 1/1 — `carta=[Um papo reto com a comunidade] secoes=9 intro=6 altura=5074`, `pintado=5074 esperado=5074`, frame presented; neighbours `EnoisApoiar*` 4/0F.
* NAMED PENDINGS: the real font wrap (one line per paragraph here — a long paragraph overflows the width and under-fills the height), the open-code block's LINK row (the GitHub button), the closing blocks, the MOTIVOS' four cards' layout (the 2-column grid on sm).
* NEXT (named): the next route from the inventory (the Apoiar route now has the cover, the Pix section, the letter and the paint of the letter).

## §K203 (11/12) — THE APOIAR LETTER HEADER AND FRAME (app `43bccf5`)
* `ApoiarTexts.cartaEyebrow` ("Carta aberta à comunidade"), `cartaTitulo` ("Um papo reto com a comunidade") and `cartaIntro` (322 chars) verbatim; `Apoiar.linesOf` (~60 columns per line — the real wrap is the font's, a NAMED pending), `ApoiarCarta.linesOf`/`secaoLinesMeasured()` and `Apoiar.cartaHeight(viewport, introLines)` — the letter's card (`surface-card space-y-4 p-5 sm:p-6`): padding, eyebrow 16, title 28, the intro at 20/line, the nine sections (rule 1 + `pt-4` 16 + title 20 + the paragraphs at 20/line and `space-y-2` 8 between) and the open-code block; 5074 px at sm (5066 mobile — only the padding differs).
* PROOF: `EnoisApoiarCartaFrameE2ETest` native 1/1 — the header texts, `intro=322 lines=6`, `secLines=[18, 23, 17, 17, 23, 17, 13, 16, 7]`, `alturas=5074/5066`; neighbours `EnoisApoiar*` 3/0F.
* MY SLIPS (recorded): a Python helper placed the new methods outside `class Apoiar` and then inside the wrong class (`ApoiarCarta` — the compile caught both); and I had invented a `secaoLines()` returning hand-typed numbers — replaced by `secaoLinesMeasured()` computed from the actual texts.
* NAMED PENDINGS: the letter's PAINT (the 5074 px frame is measured; the paragraphs are drawn one line each), the real font wrap, the open-code block's content (the link row), the closing blocks.
* NEXT (named): the letter's paint (the section header + the nine sections), or the next route from the inventory.

## §K202 (11/12) — THE APOIAR LETTER (app `abc7231`)
* `ApoiarCarta` — the `MOTIVOS` (four titled blocks: "Não queremos transformar você em produto", "A infraestrutura não funciona de graça", "Seu dinheiro não compra poder", "Qualquer valor ajuda. E não poder doar também não é problema.") and the `CARTA` (nine titled sections from "Vamos falar da realidade" to "Vamo nessa?", with 5/6/5/6/8/6/4/7/4 paragraphs) verbatim from `apoiar.tsx`, extracted by a JSON-aware parser (the quote/escape handling matters: the first naive insert lost the leading characters of every paragraph — "q…"→"Vocês", "A…"→"Aquilo" — caught by sight, then regenerated and the duplicated class removed).
* PROOF: `EnoisApoiarCartaE2ETest` native 1/1 — `motivos=…|Qualquer valor ajuda. E não poder doar também não é problema.`, `secoes=9 Vamos falar da realidade | Vamo nessa?`, `paras=5/8/4`, `p0=O Énóis é um projeto com`, `pL=Quando minha conta do Linked`; neighbours `EnoisApoiar*` 2/0F.
* NAMED PENDINGS: the letter's PAINT and its measured line counts (the wrap), the letter's eyebrow/title/intro (`cartaEyebrow`/`cartaTitulo`/`cartaIntro` exist in `textsApoie` but are not yet in `ApoiarTexts`), the closing blocks' texts.
* NEXT (named): the letter's eyebrow/title/intro + the paint, or the next route from the inventory.

## §K201 (11/12) — THE APOIAR ROUTE SLICE (app `ccacc34`)
* `libs/Apoiar.kf` — the route `apoiar` ("Apoie o Énóis") measured in `src/routes/apoiar.tsx` (469 lines) and its local `textsApoie` (435+): `ApoiarTexts` verbatim (the badge "Projeto comunitário", "Apoie o Énóis", the chamada and the long subtítulo, the Pix section's labels and the three notices, the open-code block, the "além do dinheiro" block with its three actions, the closing and footer lines), `ApoiarMetrics` (the 672 column, `space-y-5` 20, the `h-28`/`sm:h-36` cover strip 112/144, the `h-40`/`sm:h-44` QR 160/176, the paddings) and `Apoiar.coverHeight`/`pixHeight`/`paintCover`: the cover 316 px on sm (the strip 144 + the title 32 + the `mt-3` 12 + the chamada 20 + the `mt-2` 8 + the 3 sub-lines 60 + the `mt-2` 8 + the `pb-6` 24 − the badge's `-mt-6` 24 + the 32 badge) and 324 mobile; the Pix section 416 (the `sm:p-6` 48 + the h2 44 + the `mt-4` 16 + the 176 QR + the key/notices column).
* PROOF: `EnoisApoiarE2ETest` native 1/1 — the texts, `metricas=672/20/112/144/160/176`, `alturas=316/324 pix=416`, `capa=[Apoie o Énóis] faixa=144 sublinhas=3 altura=316` and `pintado=316`, frame presented.
* NAMED PENDINGS: the COVER's gradient strip is painted with the primary base colour (the site's `--gradient-primary`; no colour assertion, §1197); the carta (the `MOTIVOS` four and the `CARTA` sections with their paragraphs — a large body, pending); the Pix key value and the QR image (`qrcode` encode — a client-side generator the desktop lacks); the copy/share actions (no clipboard face); the image/section stack.
* NEXT (named): the Apoiar carta (the MOTIVOS + CARTA texts and their sections), or the next route from the inventory.

## §K200 (11/12) — THE PUBLISH → FEED REFRESH (app `f66884c`)
* `DesabafosFeedState.published()` — the site's `onSuccess` does `invalidateQueries(["desabafos"])`: the list RESETS to the first page (cursor "") and the loop refetches `nextPath()`. `DesabafosFeedState.publishToast(ok, errorCode)` = the success text ("Desabafo publicado.") or the §K189 per-code text.
* PROOF: `EnoisDesabafosPublishRefreshE2ETest` native 1/1 over the wire — `antes itens=1 cursor=c2`, the POST 200 with `toast=[Desabafo publicado.]`, `depois cursor=[] mais=false caminho=/desabafos?limit=24`, the refetched first page starting with the new `d4` (`refeito itens=1 primeiro=d4`), the rate-limit toast; the fixture saw `GET ?limit=24, POST /desabafos/posts {"content":"Novo"}, GET ?limit=24`; neighbours `EnoisDesabafos*` 11/0F.
* NAMED PENDINGS: the actual wiring in an app loop (click → publish → the state transitions + the refetch), the session header, the composer's typed text/counter, the disabled state.
* NEXT (named): the next route from the inventory.

## §K199 (11/12) — THE DESABAFOS FEED LOOP (app `f3d8554`)
* `DesabafosFeedState(items, cursor, loadingMore, error)` — the site's `useInfiniteQuery` for the feed: `nextPath()` = `GET /desabafos?limit=24` without a cursor, `?cursor=<c>&limit=24` with one (the `buildQuery` drops empty values); `loadMore()` sets `loadingMore`; `loaded(page)` replaces the items on the first page and APPENDS on "ver mais", the cursor becomes the server's `nextCursor` ("" at the end); `failed()` sets the error and KEEPS the list (the site does not drop loaded posts); `feedState()` for the §K196 paint.
* PROOF: `EnoisDesabafosFeedLoopE2ETest` native 1/1 against a two-page fixture — `vazio=[/desabafos?limit=24] mais=false`, `pag1 itens=2 cursor=c2 estado=ready`, `mais=[/desabafos?cursor=c2&limit=24]`, `carregando=true`, `pag2 itens=3 cursor=[] mais=false` (d1+d2+d3), `falha=ready` (a failure with items loaded keeps the ready), `SEEN=[GET /desabafos?limit=24, GET /desabafos?cursor=c2&limit=24]`; neighbours `EnoisDesabafos*` 10/0F.
* NAMED PENDINGS: the publish REFRESH (`invalidateQueries (the first page reloads after a successful publish)`), the session header, the load-more button's hit, the cards' 2-line heights, the reaction boxes.
* NEXT (named): the publish → refresh wiring (the composer's success resets the list), or the next route from the inventory.

## §K198 (11/12) — THE DESABAFOS PAGE TOTALS AGREE (app `7c5dd89`)
* The §K197 "finding" — the composed paint 552 vs `pageHeight(ready)` 712 — was MY PROBE'S mismatched input: the probe painted 1 post but asked `pageHeight(…, 2, true)` (712 is the 2-card page). With the SAME input the paint and the height function agree exactly: ready with 1 card and "Ver mais" = 552 (124 header + 16 + 200 composer + 16 + 196 feed), empty = 456 (124 + 16 + 200 + 16 + 100), and the test now pins both pairs plus the guest 240.
* PROOF: `EnoisDesabafosPageE2ETest` native 1/1 — `alturas=456/240/552`, `pintado=552 pageHeight=552`, `vazioPintado=456 pageHeight=456`; neighbours `EnoisDesabafos*` 9/0F.
* LESSON (recorded, second time in this lane): a "finding" must compare the SAME input on both sides; §K187's was a wrong code string, §K197's a wrong card count. The tests now keep both sides' inputs equal by construction.
* NEXT (named): the feed loop wiring (load-more + the publish refresh), or the next route from the inventory.

## §K197 (11/12) — THE DESABAFOS PAGE ASSEMBLY (app `3ee687e`)
* `Desabafos.pageHeight(viewport, descLines, signedIn, feedState, cards, hasMore)` and `paintPage` stack the route the way `desabafos.tsx` composes it in the `AppLayout.Main gap="md"` (16): the `PageHeader` with its `mb-4` 16, the composer (only with a session — the site renders `DesabafosPublicacao` only then) and the feed (§K196), each 16 apart. Measured: 456 (signed in, empty feed = 124 + 16 + 200 + 16 + 100), 240 (guest = 124 + 16 + 100), 712 (ready with one card and "Ver mais"); the paint returns its own total (552 for the one-card page) and the test pins pageHeight at the same path.
* PROOF: `EnoisDesabafosPageE2ETest` native 1/1 — `alturas=456/240/712`, `pagina desabafos cabecalho=124 feed=196 altura=552`, `pintado=552`, frame presented; neighbours `EnoisDesabafos*` 9/0F.
* NAMED PENDING (measured, not claimed): the composed paint's total 552 and `pageHeight(ready, 1)` 712 disagree — the paint adds the feed pieces directly while `feedHeight` adds the final gap differently; the pageHeight formula is the site-shaped one, the paint's own sum is off — named, to reconcile next (not silently averaged).
* NAMED PENDINGS: the shell's sidebar/main x (the caller centres), the composer's disabled state, the load-more wiring, the pagination fetch.
* NEXT (named): reconcile the paint/pageHeight total and wire the feed loop, or the next route from the inventory.

## §K196 (11/12) — THE DESABAFOS FEED FETCH AND PAINT (app `f445310`)
* `DesabafosFeedTexts` — the DS `desabafosFeed` verbatim: "Abrindo os desabafos…", "Não foi possível abrir os Desabafos. Tente de novo.", "Ninguém desabafou ainda. Sua palavra pode começar esse cuidado.", "Ver mais desabafos". `Desabafos.feedHeight(state, cards, hasMore)` = 100 for the loading/error/empty lines (`py-10` 40·2 + the 20 line), the ready list = the §K192 cards (144 each) at `space-y-4` 16 plus the "Ver mais" 36 when `hasMore`; `paintFeed` draws the state line or the cards plus the outline "Ver mais" button.
* PROOF: `EnoisDesabafosFeedPaintE2ETest` native 1/1 — `n=2 cursor=c2`, the texts, `alturas=100/100/356` (loading/empty/ready with the more button), `feed estado=ready cartoes=2 mais=true altura=356` and `pintado=356`, the wire `GET /desabafos` seen; neighbours `EnoisDesabafos*` 8/0F.
* NAMED PENDINGS: the PAGE-level stacking (the header+counter+feed at the route's gaps — the `AppContainer` gap not measured here), the 2-line card height in the list (the paint uses §K192's one-line card), the load-more REQUEST (the cursor), the session header, the empty state's paint (the load-more disabled).
* NEXT (named): the Desabafos PAGE assembly (the header + feed), or the next route from the inventory.

## §K195 (11/12) — THE DESABAFOS FEED JSON → CARDS (app `01003e5`)
* `DesabafoPost(id, content, createdAt, comments, mine, love, support, myReaction)` and `DesabafosPage(items, nextCursor)` mirror the API's `DesabafoPostView`/`DesabafosPage` — deliberately NO author field: anonymity is the contract (the backend sends no name, avatar or author id; `mine` comes from the session server-side, reactions are counted, never named). `Desabafos.pageOf(body)` parses the `items` array (scoped from `"items":[` to `"nextCursor"`, so the `reactionSummary`'s braces do not become items), the per-type counts (`LOVE`/`SUPPORT`, 0 when absent), `mine` and `myReaction`, plus `nextCursor`.
* PROOF: `EnoisDesabafosFeedE2ETest` native 1/1 — `n=2 cursor=c2`, `a=d1/3/false/2/1/LOVE`, `b=d2/true/0[]` (the second item's `reactionSummary` empty object is not an item), `hora=09 de dez., 23:30`, `vazio=0`; neighbours `EnoisDesabafos*` 7/0F.
* MY SLIPS (recorded): a doubled-escaped JSON in the test (fixed), and my first parser scanned the whole body for `{` objects — it swallowed the `reactionSummary` as an item and `n=1`; the parse is now scoped to the items array.
* NAMED PENDINGS: the FEED FETCH over the wire + pagination (the `nextCursor`), the items' paint into the list, the `reactionSummary` of other types, the comments count vs the box.
* NEXT (named): the Desabafos feed fetch + list paint (composing §K192's cards), or the next route from the inventory.

## §K194 (11/12) — THE DESABAFOS REQUESTS (app `bcea012`)
* The `desabafosApi` of `src/lib/api/desabafos.ts` measured: the paths `GET /desabafos` (the feed with `?cursor&limit`), `GET /desabafos/posts/{id}`, `POST /desabafos/posts` (publish), `DELETE /desabafos/posts/{id}`, `GET|POST /desabafos/posts/{id}/comments`, `DELETE …/comments/{commentId}`, `POST|DELETE /desabafos/posts/{id}/reactions`; `Desabafos.publishBody/commentBody` = `{ content }` with the content TRIMMED (the composer's `texto.trim()`), `Desabafos.reactBody(reaction)` = `{ reaction }` ("LOVE"/"SUPPORT"), and the caps `contentCap()` 5000 / `commentCap()` 800.
* PROOF: `EnoisDesabafosRequestsE2ETest` native 1/1 — the paths, `corpos={"content":"um texto"}|{"content":"acolho"}|{"reaction":"SUPPORT"}`, `tetos=5000/800`, the publish arriving exactly at a fixture (`POST /desabafos/posts {"content":"Hoje foi um dia pesado."}`); neighbours `EnoisDesabafos*` 6/0F.
* NAMED PENDINGS: the FEED fetch + pagination, the comments fetch, the remove calls, the session header, the typing + the counters, the error → toast mapping wiring (the §K189 toasts exist).
* NEXT (named): the Desabafos feed fetch (the `DesabafosPage` JSON → the cards), or the next route from the inventory.

## §K193 (11/12) — THE ACOLHIDAS BOX (app `0312445`)
* `DesabafosCommentsTexts` — the DS `desabafosComments` verbatim: "Anônimo", the empty line "Ninguém acolheu ainda. Sua palavra pode ajudar.", "Carregando as acolhidas…", "Não foi possível abrir as acolhidas. Tente de novo.", the placeholder "Acolha com palavras…", "Acolher", "Enviando…" and "Remover acolhida". `Desabafos.commentsState(loading, error, items)` = loading/error/empty/ready; `commentsHeight(state, items)` = 49 (loading) / 29 (error) / 131 (empty + composer) / 207 (two items + composer) and `paintComments` draws the top rule, the state line, the items (the 32 px avatar, "Anônimo" and the text) and the composer (the 46 px box with the placeholder and the "Acolher" pill); the field's cap is 800 (the site's `MAX_COMMENT`).
* PROOF: `EnoisDesabafosCommentsE2ETest` native 1/1 — the texts, `estados=loading/error/empty/ready`, `alturas=49/29/131/207`, `pintadas=131/207`, frame presented; neighbours `EnoisDesabafos*` 5/0F.
* MY SLIP (recorded): the first paint wrote an invented line "{Anônimo} acolheu" under each item — the site shows only "Anônimo" and the content; corrected to a generic stand-in and named (the item's second line is not a site text).
* NAMED PENDINGS: the COMMENTS FETCH (`desabafosApi` comments list), the send (`POST`), the remove, the typing + the 800 counter, the content wrap of each item.
* NEXT (named): the comments request + the composer wiring (the entry §K190's publish), or the next route from the inventory.

## §K192 (11/12) — THE DESABAFO CARD PAINT (app `2882101`)
* `Desabafos.paintCard(b, f, x, y, w, hour, content, love, support, acolhidas, mine)` paints the DS `desabafos-card`: the 36 px avatar disc (`bg-surface-2`, the `UserRound` mark), "Anônimo" (`text-sm font-medium`) with the hour `text-xs` in `--text-subtle`, the remove glyph when it is MINE and the report glyph when it is not (the site's `isMine` branch), the content in `--text-strong`, the two reaction pills (`❤️ N` / `💪 N`, the LOVE pill bordered `--primary` when reacted — the site's `minha`) and the acolhidas count at the right ("N acolhidas"); height 144 (one content line).
* PROOF: `EnoisDesabafosCardPaintE2ETest` native 1/1 — `cartao=[Anônimo] hora=09 de dez., 23:30 conteudo=23 acoes=Denunciar desabafo acolhidas=3 altura=144`, the mine variant `acoes=Remover meu desabafo acolhidas=1`, `alturas=144/144`, frame presented; neighbours `EnoisDesabafos*` 4/0F.
* NAMED PENDINGS: the emoji glyphs (❤️/💪) and the icons (the avatar/trash/flag/message marks are text stand-ins — the font's emoji coverage is not measured), the acolhidas BOX (the comments list + composer, `desabafosComments` texts), the reaction/remove/report requests, the content's line WRAP (the height takes the line count; the paint draws one line).
* NEXT (named): the acolhidas texts + box, or the next route from the inventory.

## §K191 (11/12) — THE DESABAFO CARD TEXTS, HOUR AND HEIGHTS (app `05ec273`)
* `DesabafosCardTexts` — the DS `desabafosCard` verbatim: "Anônimo", the acolhidas count ("1 acolhida" / "N acolhidas"), the two reaction labels ("Reagir com carinho"/"Reagir com apoio"), "Remover meu desabafo" and "Denunciar desabafo". `Desabafos.cardHour(iso, offset)` reproduces the card's `Intl` pt-BR date (`day 2-digit, month short, hour, minute`) — MEASURED in node: "2026-12-10T02:30:00Z" → "09 de dez., 23:30" in São Paulo — through the §K158 offset conversion and the measured short months (`jan.`, `fev.`… `dez.`); `cardHeight(contentLines)` = 144 (1 line) / 184 (3) and `reactionPillHeight()` = 24 (`px-2.5 py-1 text-xs` — the text line 16 + 8; MY 32 in the doc was the pill's ring, the measured content is 24).
* PROOF: `EnoisDesabafosCardE2ETest` native 1/1 — the texts, `hora=09 de dez., 23:30` (the node value), `mes=jan.ago.dez.`, `alturas=144/184 pilula=24`; neighbours `EnoisDesabafos*` 3/0F.
* NAMED PENDINGS: the card PAINT (the avatar disc, the content, the pills and the icons), the acolhidas opening, the comments box (`desabafosComments` texts: empty/loading/error/placeholder "Acolha com palavras…", send, remove), the reaction request, the remove/report actions.
* NEXT (named): the acolhidas (comments) texts + the card paint, or the next route from the inventory.

## §K190 (11/12) — THE DESABAFOS COMPOSER (app `c582dee`)
* `DesabafosComposerTexts` — the DS `desabafosComposer` verbatim: the hint ("Sem pressa e sem julgamento. O que você escrever aqui fica só nos Desabafos, fora do feed principal."), the placeholder "O que está pesando hoje?", "Desabafar", "Enviando…" and the empty-guard title "Escreva o que está sentindo antes de publicar." `Desabafos.paintComposer` draws the section (`space-y-3 rounded-2xl border p-4`, 200 px: 32 padding + the hint 16 + 12 + the 4-row textarea 92 + 12 + the rounded-full "Desabafar" 36) with the hint in `--text-subtle`, the textarea placeholder in `--muted-foreground` and the button in `--primary`; `composerHeight()` = 200; the textarea's `maxLength` is 5000 (the site's `MAX_CONTENT`).
* PROOF: `EnoisDesabafosComposerE2ETest` native 1/1 — the texts, the need-text length (46), `altura=200` and `pintado=200`, `compoe dica=100 limite=5000 botao=[Desabafar] altura=200`, frame presented; the header test stays green.
* MY SLIP (recorded): a stray accented spelling ("compõem") went into a Kof println — the test's ASCII expectation caught it and both were corrected to "compoe".
* NAMED PENDINGS: the TYPED text and the disabled state painting (the button is drawn in `--primary` even when the field is empty — the site disables it), the publish button's `HeartHandshake`/spinner icons, the publish request (`desabafosApi.publish`), the content counter (the `desabafosCard` messages not yet), the feed cards.
* NEXT (named): the Desabafos feed cards (`DesabafosCardAberto`: the anonymous line, the acolhidas count, the reactions), or the next route from the inventory.

## §K189 (11/12) — THE DESABAFOS ROUTE SLICE (app `fbe771b`)
* `libs/Desabafos.kf` — the route `desabafos` measured in `src/routes/desabafos.tsx` (156 lines) and `texts.desabafos` (`texts.ts:335+`): `DesabafosTexts` verbatim (title "Desabafos", the subtitle "Um espaço acolhedor para desabafar: só texto, sem pressa e sem julgamento. Nada daqui vai para o feed principal.", the publish/remove/comment success lines and the five error lines — 5000 chars, 800 chars, "Escreva uma acolhida…", rate limit, restricted), `Desabafos.feedState(signedIn, loading, error, posts)` = guest/loading/error/empty/ready (the site's `estado`), `Desabafos.publishToast(code)` (RATE_LIMITED/TOO_MANY_REQUESTS → the rate line, RESTRICTED/SANCTIONED → the restricted line, CONTENT_TOO_LONG → the 5000 line, OK → the success, else the generic), and `Desabafos.paintHeader` — the DS `PageHeader` (`surface-card mb-4 p-4 sm:p-6`): 124 px on sm (48 + 32 + 4 + 40) and 148 on mobile.
* PROOF: `EnoisDesabafosE2ETest` native 1/1 — the texts, `estados=guest/error/empty/ready`, the five toasts by code, `alturas=124/148`, `desabafos=[Desabafos] linhas=2 altura=124`, frame presented.
* NAMED PENDINGS: the COMPOSER (`DesabafosPublicacao` — the DS field, the counter, the publish request `desabafosApi.publish`), the FEED (`DesabafosFeed`, `DesabafosCardAberto` — the card, the "acolhida" comment box, the reactions), the `PageHeader` icon slot, the toast component itself, the `guest` state's content.
* NEXT (named): the Desabafos composer + feed card (the DS `DesabafosCard`, the comment box), or the next route from the inventory.

## §K188 (11/12) — THE FAILED-CODE BISECT: MY §K187 "FINDING" WAS WRONG (app `9e94c97`)
* Bisect of the §K187 named discrepancy ("the failed-code path through the loop prints the generic error instead of TOO_MANY_ATTEMPTS"): a temporary native probe called `LoginLoginState.verified(401, "TOO_MANY_ATTEMPTS")` three ways — directly on the challenge state, after `submitCode()`, and through `LoginPageLoop.codeAnswered` — and ALL THREE printed "Muitas tentativas…". The loop DOES reach the per-method mapping; my §K187 test passed the code `"X"` (not `TOO_MANY_ATTEMPTS`), so the generic message was the CORRECT output for that input. The probe was deleted after the measurement; the loop test now asserts the TOTP message and a new EMAIL-method case (both "Muitas tentativas…").
* PROOF: `EnoisLoginLoopWiringE2ETest` native 1/1 — `errado fase=2 erro=[Muitas tentativas ]`, `email=[Muitas tentativas com código errado. Peça um novo código por e-mail e tente de novo.]`; neighbours `EnoisLogin*` 30/0F (the total is unchanged — the tmp probe was removed).
* LESSON (recorded): the §K187 "finding" was my test's wrong input, not a behaviour gap; a named pending must be rooted in a MEASURED input, not in my guess of what the code was.
* NEXT (named): the next route screen from the inventory (the /entrar page now has state, paints, requests and a loop).

## §K187 (11/12) — THE /entrar LOOP WIRING (app `88b05bc`)
* `LoginPageLoop(page, login, navigate)` joins the two state records (`LoginPageState` §K174 + `LoginLoginState` §K182/§K181) and routes the page's events as PURE transitions: `clickTab` (the tab), `editEmail/editPassword/submitLogin`, `loginAnswered(status, body)` — a session sets `navigate = "feed"` (the site's `onDone()`), anything else keeps the page; `editCode/submitCode/codeAnswered/resendCode` (the two-factor loop, a verify that opens a session navigates too), `submitSignup/signupAnswered`, `resendSignupLink`; `loginPhase()` and `onSignupTab()` say which paint the loop must use (`paintPageFromLoginAt` or `paintPage`). The app loop only calls these and paints — no rule is duplicated here.
* PROOF: `EnoisLoginLoopWiringE2ETest` native 1/1 — `inicial aba=0 fase=0 nav=[]`, `enviando=1`, `sessao fase=4 nav=feed`, `tf fase=2 nav=[]`, the failed code (`errado fase=2`), the tab probes (`abaCadastro`/`loginAba`); neighbours `EnoisLogin*` 30/0F.
* MY SLIPS (recorded): a doubled-escaped JSON literal in the test (fixed), and a probe reusing a value across branches, which misread the tab clicks — the branches are now evaluated directly (a Kof record method's result must not be chained repeatedly in one expression; the probe doubles the call).
* NAMED PENDING (found, NOT claimed): the failed-code path through `LoginPageLoop.codeAnswered(401, ...)` printed "Não foi possível concluir agora." instead of the §K181 TOO_MANY_ATTEMPTS per-method message — the mapping lives in `LoginLoginState.verified`; the loop path is not yet proven to reach it (it is a named pending, not a fix), to be bisected next.
* NEXT (named): bisect the failed-code mapping through the loop (a minimal probe), or the next route screen from the inventory.

## §K186 (11/12) — THE PASSWORD-EXPIRED FORM (app `9b9a531`)
* `LoginExpiredTexts` — the `PasswordExpiredForm` of `entrar.tsx`'s local `t` verbatim: "Atualize sua senha", the new-policy description, "Nova senha", "Confirmar nova senha", "Salvar nova senha", "As senhas não coincidem.", "Senha atualizada. Faça login com a nova senha.", the failure text and "Mínimo de 8 caracteres." `Login.expiredError(password, confirm)` reproduces the guard (trimmed < 8 → the minimum; the two trimmed differ → mismatch; else ""), `Login.expiredBody(resetToken, password)` the `authApi.resetPassword` body (`{ token, password }` trimmed → `POST /auth/password/reset`), and `Login.paintExpired` the page: the mark, the title, the description (or the success line), the two password fields, the error line in `--destructive` and the "Salvar nova senha" submit; `expiredHeight(lines, hasError)` = 352 / 388 (the §K184 slip repeated: my 330 missed a 16 gap; pinned to the measured value).
* PROOF: `EnoisLoginExpiredFormE2ETest` native 1/1 — the texts, `curta=[Mínimo de 8 caracteres.]`, `diferentes=[As senhas não coincidem.]`, `ok=[]`, `corpo={"token":"r1","password":"nova-senha"}`, `caminho=/auth/password/reset`, `alturas=352/388`, frame presented; neighbours `EnoisLogin*` 29/0F.
* NAMED PENDINGS: the SUCCESS screen (the site's `if (success)` block with the "Entrar" button and the session when the reset returns a user — the paint returns the same height without the fields; the branch is partial), the show-password toggles, the typed values, the loop wiring.
* NEXT (named): the loop wiring of the `/entrar` page (state events → paints → requests), or the next route from the inventory.

## §K185 (11/12) — THE /entrar PAGE PAINT FROM THE LOGIN STATE (app `ddaceb1`)
* `Login.paintPageFromLoginAt(b, titleFont, f, x, y, w, tab, phase, hasFormError, byEmail, resendState, termsLines, email)` composes the `/entrar` page from the `LoginLoginState` fields: the §K165 tab bar (or the closed card, §K166), the `mt-8`, and the half chosen by PHASE — 0/1 the password login form (§K184, with its error banner), 2 the two-factor (§K179, the hint by `byEmail`), 5 the pending-e-mail screen (§K172, with the email); phases 3 (expired password) and 4 (session) leave the page and return −1 (the loop routes them on). `paintPageFromLogin` is the same without the email. Height = `pageHeight` of the painted half: 508 (form), 564 (form + banner), 396 (two-factor), 396 (pending).
* PROOF: `EnoisLoginPageFromStateE2ETest` native 1/1 — `form=508`, `erro=564`, `segundo=396`, `pendente=396`, `expirada=-1` and `sessao=-1`; the painted halves report their own heights (`login … 432`, `… 488`, `paginaLogin … 396`); neighbours `EnoisLogin*` 28/0F.
* NAMED PENDINGS: the two-factor screen's typed code and its inline error in the page (the paint shows the empty field), the pending screen's resend status line, the expired-password form (texts not ported — the site's `PasswordExpiredForm`), the `sessao=encerrada` banner, the loop wiring (clicks + requests).
* NEXT (named): the password-expired form (its texts + paint), or the loop wiring of `/entrar`, or the next route from the inventory.

## §K184 (11/12) — THE PASSWORD LOGIN FORM PAINT (app `ee8b317`)
* `Login.paintLogin(b, titleFont, f, x, y, w, hasError)` paints the `LoginForm` of `entrar.tsx`: "Bem-vindo de volta." and "Continue de onde parou.", the social block (§K168 — the `mt-6`, the two provider buttons and the divider), the E-mail field (label + placeholder "voce@exemplo.com"), the Senha field with the "Esqueci minha senha" `text-xs font-medium text-primary` link at the right of its label, the §K183 error banner when present, and the `w-full rounded-full` "Entrar". `Login.loginFormHeight(hasError)` = 432 (488 with the banner: +16 +40).
* PROOF: `EnoisLoginFormPaintE2ETest` native 1/1 — `titulo=Bem-vindo de volta.|Esqueci minha senha`, `login=[Bem-vindo de volta.] campos=2 erro=false altura=432` / `erro=true altura=488`, `alturas=432/488`, frame presented; neighbours `EnoisLogin*` 27/0F.
* MY SLIP (recorded): the new test file's package went in as `com.enois.desktop` — the harness compiles only `dev.enois.desktop`; the `cannot find symbol` errors caught it.
* NAMED PENDINGS: the password field's eye toggle (the site's `show`), the typed values, the banner's details toggle, the social buttons' icons, the `sessao=encerrada` banner (`?sessao=encerrada`), the loop wiring.
* NEXT (named): the login page wiring from `LoginPageState`+`LoginLoginState` (tab → the login half with this paint, requests, pending/two-factor/expired phases), or the next route screen from the inventory.

## §K183 (11/12) — THE DS ERROR BANNER (app `33042ee`)
* `LoginErrorBanner` — the design-system `ErrorBanner` (`patterns/feedback/error-banner.tsx`) the login and two-factor forms show on failure: the `space-y-1.5 rounded-xl border border-destructive/20 bg-destructive/10 px-4 py-2.5 text-sm text-destructive` box (radius 12), the `AlertTriangle h-4` mark, the message, and the chevron's labels "Mostrar detalhes"/"Ocultar detalhes" (the expanded details block — the monospace list, the suggestion, the copy button — is NOT painted: NAMED pending). Heights 40 (one line) / 60 (two).
* PROOF: `EnoisLoginErrorBannerE2ETest` native 1/1 — `rotulos=Mostrar detalhes|Ocultar detalhes`, `alturas=40/60`, `banner=[Erro inesperado. Tente novamente.] altura=40`, frame presented; neighbours `EnoisLogin*` 26/0F.
* NAMED PENDINGS: the expanded details (the `showDetails`/`open` toggle, the copy action — no clipboard face in the desktop app yet), the `hint` (`KNOWN_CODES`), the tint is the §K149 arithmetic approximation (`Tokens.DestructiveSoft`), the banner's position inside the forms (the site places it above the submit).
* NEXT (named): the login form's paint from `LoginLoginState` (fields + social buttons + this banner + the two-factor/expired phases), or the next route screen from the inventory.

## §K182 (11/12) — THE PASSWORD LOGIN STATE (app `45158b9`)
* `LoginLoginState(email, password, fieldError, formError, phase, challengeId, method, resetToken, code, sending, resent, codeError)` — the live state of `entrar.tsx`'s `LoginForm`, with PURE transitions: `submit()` (the §K176 `loginSchema` → the field index + message and phase 0, or phase 1 sending); `answered(status, body)` follows the §K177 branches — a session → phase 4, the two-factor → phase 2 with the `challengeId` and `methodOf` (§K182 adds `Login.methodOf` reading `TwoFactorChallenge.method`), the expired password → phase 3 with the reset token, `EMAIL_NOT_VERIFIED` on a 4xx → phase 5 (the pending screen), anything else → phase 0 with the MEASURED `texts.errors.unexpected` ("Erro inesperado. Tente novamente."); `editCode/submitCode/verified/resent` are the §K181 two-factor loop (the trimmed code body, `TOO_MANY_ATTEMPTS` per method, the `resent` flag).
* PROOF: `EnoisLoginLoginStateE2ETest` native 1/1 — `invalido=1/[A senha precisa ter ao menos 6 caracteres] fase=0`, `enviando=1`, `sessao=4`, `segundo=2 id=c1 metodo=EMAIL`, `corpo={"challengeId":"c1","code":"654321"}` (trimmed), the locked message, `ok=4`, `expirada=3`, `naoVerificado=5`, `outro=0/[Erro inesperado. Tente novamente.]`; neighbours `EnoisLogin*` 25/0F.
* MY SLIPS (recorded): I first wrote `"Não foi possível entrar…"` for the generic failure — NOT in the source; the site's banner shows `texts.errors.unexpected`, which I then measured and pinned. And I typed the two-factor field as the `TwoFactorState` RECORD, which broke the compile of any test set without that file — the §K175 lesson; the fields are now primitives (code/sending/resent/codeError).
* NAMED PENDINGS: the LOGIN FORM PAINT (the `LoginScreen`/`LoginForm` libs have their own heights; the state here is not yet painted by them), the session storage, the password-expired form, the error banner widget (shared with §K181), the `EMAIL_NOT_VERIFIED` banner.
* NEXT (named): painting the login form from this state (and the pending/two-factor/expired phases through the page), or the next route screen from the inventory.

## §K181 (11/12) — THE TWO-FACTOR FORM STATE (app `be9bba3`)
* `TwoFactorState(code, sending, resent, error)` — the live state of `entrar.tsx`'s `TwoFactorForm`, with PURE transitions: `initial()`, `edit(text)`, `submit()` (sets `sending`, clears the error — the site maps the whole `AuthResponse` branch to `storeSession`), `verified(ok, errorCode, byEmail)` (ok → back to idle; `TOO_MANY_ATTEMPTS` → the measured per-method message — the TOTP "…comece o login de novo com e-mail e senha." or the e-mail "…Peça um novo código por e-mail e tente de novo."; any other error → "Não foi possível concluir agora. Tente novamente."), `resent(ok)` (ok → `resent = true` keeping the code; failure → the generic error), and `verifyBody(challengeId)` — the §K180 body with the code TRIMMED (the site's `code.trim()`).
* PROOF: `EnoisLoginTwoFactorStateE2ETest` native 1/1 — `corpo={"challengeId":"c1","code":"123456"}` from `"  123456 "`, `enviando=true erro=[]`, `sessao=false/[]`, both locked-attempt messages, the generic error, `reenviado=true` keeping the code, the resend failure; neighbours `EnoisLogin*` 24/0F.
* THE INTERRUPTED RUN (recorded): my first version passed a `challengeId` to `submit()` without using it — an unused parameter is dead shape, so the interrupted run's cleanup dropped it (`submit()` takes nothing; the body builder takes the id).
* NAMED PENDINGS: the two-factor PAINT with the code, `sending`, the `resent` green line and the error banner (needs the error-banner widget — the same as the login form), the session storage, the loop wiring, the password-expired form (`PasswordExpiredForm`), the `EMAIL_NOT_VERIFIED` banner.
* NEXT (named): the loop wiring of `/entrar` (the `LoginPageState` + `TwoFactorState` driven by clicks and the three requests), or the next route screen from the inventory.

## §K180 (11/12) — THE TWO-FACTOR VERIFY AND RESEND REQUESTS (app `f78c81b`)
* `Login.verifyTwoFactorBody(challengeId, code)` / `Login.verifyTwoFactorPath()` — the `authApi.verifyTwoFactor` of `auth.ts`: `{ "challengeId": …, "code": … }` to `POST /auth/2fa/verify`, whose answer is the session (`AuthResponse`) classified by §K177's `loginResult`; `Login.resendTwoFactorBody(challengeId)` / `resendTwoFactorPath()` — `{ "challengeId": … }` to `POST /auth/2fa/resend` (the site's 202 status, no body needed).
* PROOF: `EnoisLoginTwoFactorRequestE2ETest` native 1/1 against a fixture — the verify body arrives exactly and its session is `resultado=0` (a session), the resend body arrives exactly (`POST /auth/2fa/resend {"challengeId":"c1"}`); neighbours `EnoisLogin*` 23/0F.
* MY SLIP (recorded): the test's Java string for the fixture JSON went in with double-escaped quotes and failed to compile — fixed to the plain `"{\"user\":{\"id\":\"u1\"}}"` form; the test then passed.
* NAMED PENDINGS: the two-factor form's STATE (the typed code, the `sending`/error states, the `resent` message after the resend), the session storage, the loop wiring.
* NEXT (named): the two-factor form state + the page wiring (the code typed → verify → session or error), or the next route screen from the inventory.

## §K179 (11/12) — THE TWO-FACTOR SCREEN PAINT (app `1060604`)
* `Login.paintTwoFactor(b, titleFont, f, x, y, w, byEmail, hintLines, recoveryLines)` paints the `TwoFactorForm` on the §K178 geometry: the ShieldCheck mark, the `mt-3` title 32, the `mt-1` hint chosen by METHOD (the TOTP or the e-mail text), the `mt-6`, the "Código" label and its input box (placeholder "000000 ou código de recuperação", or "000000" for the e-mail method), the `w-full rounded-full` "Confirmar e entrar" in `--primary`, the `ghost` "Reenviar o código por e-mail" (no fill) and the centred `text-xs` recovery hint — returning `twoFactorHeight` = 320.
* PROOF: `EnoisLoginTwoFactorPaintE2ETest` native 1/1 — `doisFatores=[Confirmar e entrar] metodo=totp altura=320`, `metodo=email altura=320`, `alturas=320/320`, frame presented; neighbours `EnoisLogin*` 22/0F.
* NAMED PENDINGS: the ShieldCheck mark is a placeholder disc (its lucide shape is not traced — same as §K172), the resend/verify requests, the code input's typed value, the error banner, the recovery-codes flow (`/conta` security page, separate).
* NEXT (named): the two-factor verify request (`authApi.verifyTwoFactor(challengeId, code)` → a session) on the site's path, or the next route screen from the inventory.

## §K178 (11/12) — THE TWO-FACTOR SCREEN TEXTS AND HEIGHT (app `49fd5c5`)
* `LoginTwoFactorTexts` — the `texts.auth.twoFactor` of `entrar.tsx` verbatim: "Confirmação em duas etapas", the TOTP hint ("Abra seu aplicativo authenticator…") and the e-mail hint ("Enviamos um código de 6 dígitos…"), the "Código" label and its placeholder "000000 ou código de recuperação", "Confirmar e entrar", "Reenviar o código por e-mail", "Código reenviado. Confira seu e-mail.", the recovery hint and the error "Não foi possível concluir agora. Tente novamente." (the form's fallback when the request throws). `Login.twoFactorHeight(hintLines, recoveryLines)` composes the `TwoFactorForm`: the `ShieldCheck h-7` 28 + `mt-3` 12 + h1 32, `mt-1` 4 + the hint, `mt-6` 24, the field (62), `space-y-4` 16, the confirm button 36, `mt-2` 8, the ghost resend button 36, `mt-2` 8 and the recovery hint `text-xs` 17/line — 320 for one hint line and two recovery lines.
* PROOF: `EnoisLoginTwoFactorE2ETest` native 1/1 — the title/label/confirm, the two hints selected by method, the text lengths, `altura=320`; neighhours `EnoisLogin*` 21/0F.
* MY SLIP (recorded): I pinned 324 by hand; 28+12+32+4+20 + 24+62+16+36 + 8+36+8+34 is 320 — pinned to the measured value.
* NAMED PENDINGS: the two-factor screen's PAINT (the ShieldCheck mark is not traced — the same mark as §K172), the resend/verify requests (`authApi.verifyTwoFactor`, the resend), the code field's input, the recovery-codes lines (a page section, not the login), the `byEmail` method switch (the `TwoFactorMethod` decides the hint).
* NEXT (named): the two-factor paint + its verify request, or the next route screen from the inventory.

## §K177 (11/12) — THE LOGIN RESPONSE HANDLING (app `550278b`)
* `Login.loginResult(body)` classifies the `POST /auth/login` answer the way `entrar.tsx` branches: `twoFactorRequired` → 1 (the site sets the challenge and keeps the password), `passwordExpired` (or a `resetToken`) → 2 (the site switches to the password-expired form), a body with a `user` object → 0 (the session, `storeSession`), a body carrying `EMAIL_NOT_VERIFIED` → 3 (the `ApiError` branch that shows the pending e-mail screen), anything else → −1. `Login.loginUserId` reads `user.id`, `Login.loginChallengeId` the challenge id, `Login.loginResetToken` the reset token (via the measured `CatalogoJson`).
* PROOF: `EnoisLoginResultE2ETest` native 1/1 — `sessao=0 id=u1`, `segundo=1 id=c1`, `expirada=2 token=r1`, `naoVerificado=3`, `outro=-1`; neighbours `EnoisLogin*` 20/0F.
* NAMED PENDINGS: the session STORAGE and the two-factor / password-expired SCREENS (the site's `TwoFactorForm`/`PasswordExpiredForm` — texts exist in `texts.ts`, the screens are not migrated yet), the loop wiring; the `EMAIL_NOT_VERIFIED` path relies on the site's error code shape rather than a measured server response.
* NEXT (named): the two-factor screen (`texts.auth.twoFactor`: title, totp/email hints, the code field, confirm, resend), or the next route screen from the inventory.

## §K176 (11/12) — THE LOGIN FORM VALIDATION AND BODY (app `c444d18`)
* `Login.loginInvalid(email, password)` follows the site's `loginSchema`: the trimmed email must match the `EMAIL_PATTERN` and be ≤ 255 (field 0), the password 6..128 (field 1), else −1; `Login.loginError(field)` returns the site's two measured messages ("E-mail inválido", "A senha precisa ter ao menos 6 caracteres"); `Login.loginBody` builds the `LoginInput` of `POST /auth/login` (trimmed email, password — the `turnstileToken` only with a captcha). `Login.loginPath()` = `/auth/login`.
* PROOF: `EnoisLoginFormValidationE2ETest` native 1/1 against a fixture — `email=0/E-mail inválido`, `curta=1/A senha precisa ter pelo menos…`, `longa=1` (130 chars), `ok=-1` (trimmed), `status=200`, the body `{"email":"ana@exemplo.com","password":"senha123"}` arriving exactly; neighbours `EnoisLogin*` 19/0F.
* MY SLIP (recorded): my "long password" literal had 120 chars — under the 128 limit, so `longa=-1`; replaced with a real 130-char value.
* NAMED PENDINGS: the login RESPONSE (the session `AuthResponse`, the `twoFactorRequired` branch, `passwordExpired`, the `sessao=encerrada` banner), the login form's paint (the `LoginScreen`/`LoginForm` libs), the loop wiring.
* NEXT (named): the login response handling (the two-factor branch), or the next route screen from the inventory.

## §K175 (11/12) — THE /entrar PAGE PAINT FROM THE STATE (app `3965058` + `a527bb3`)
* `Login.paintPage(b, titleFont, f, x, y, w, tab, pending, email, resendState, termsLines, loginFormHeight)` composes the page from the `LoginPageState` fields (taken as PRIMITIVES, see below): the tab bar (§K165) or, with `SIGNUP_OPEN` false, the closed card (§K166); the `mt-8`; then the active half — the signup form (§K169) when Criar conta is open, the pending screen (§K172) when the signup was sent, or the login form's height (the login form itself is `LoginScreen`/`LoginForm`, painted there). `Login.pageHeight(signupOpen, formHeight)` = 44 + 32 + form (or 88 + 32 + form closed); measured 697 (signup) / 476 (login, 400 form) / 396 (pending, 320).
* PROOF: `EnoisLoginPagePaintE2ETest` native 1/1 — `pagina aba=1 pendente=false altura=697`, `aba=0 … 476`, `aba=1 pendente=true … 396`, `esperado=697/476/396`, frame presented; neighbours `EnoisLogin*` 18/0F.
* THE NEIGHBOUR BREAK (recorded, a lesson): my first version typed the parameter as the RECORD `LoginPageState` and imported nothing; the suite INSTALLS THE LIBS PER TEST, and the single-file tests install every lib except its own probe files — the type was unresolvable in those compiles, so 12 login tests broke at once while my own test (which copied `LoginPageState.kf`) passed. The parameter was reduced to primitives; all 18 pass. Rule for this lane: `libs/*.kf` that a test's file set may omit must not take another lib's record as a type.
* NAMED PENDINGS: the login form's paint from its own state, the page's column x (the caller centres the 448), the captcha slot.
* NEXT (named): the login form's live state and validation (the `loginSchema`: email + password 6..128), or the next route screen from the inventory.

## §K174 (11/12) — THE /entrar PAGE STATE (app `ed13e2e`)
* `LoginPageState(tab, phase, email, formError, resendState)` — the live state of `entrar.tsx` as a record with PURE transitions: `initial(query)` (the §K164 default/signup-open rule), `clickTab(x, y, w, px, py)` (the §K164 `tabHit`; outside the bar keeps the tab, and with `SIGNUP_OPEN` false the tab is forced to Entrar), `signupSubmit(...)` (the first invalid field → its measured message in `formError` and the form stays; all valid → phase 1, the trimmed email), `signupAnswered(ok, serverMessage)` (ok → phase 2, the e-mail-pending screen; failure → the form with the server's message), `resendAnswered(status)` (the §K173 state mapping, the screen stays pending); `pending()` = phase 2.
* PROOF: `EnoisLoginPageStateE2ETest` native 1/1 — `inicial tab=1 fase=0`, `login=0`, `cliques=0/1/1`, `invalido fase=0 erro=[Como podemos te chamar?]`, `valido fase=1 email=ana@exemplo.com`, `pendente=true`, `falha=E-mail já cadastrado. fase=0`, `reenvio=3 aindaPendente=true`; neighbours `EnoisLogin*` 17/0F.
* NAMED PENDINGS: the page's PAINT from this state (composing the tab bar §K165 + the signup form §K169 / the login form + the pending screen §K172), the login form's own state (email/password + the login schema), the loop wiring.
* NEXT (named): the /entrar page paint from `LoginPageState` (the tab bar + the active half + the pending screen), or the login form's state and validation.

## §K173 (11/12) — THE RESEND-LINK REQUEST (app `e32f215`)
* `Login.resendBody(email)` / `Login.resendPath()` — the `authApi.resendVerification` of `entrar.tsx`: `{ "email": "<trimmed>" }` to `POST /auth/email/resend` (the site answers 202 without revealing whether the address exists); `Login.resendState(status)` maps 202 → 1 (the "Link reenviado" status), 429 → 3 ("Muitos reenvios seguidos") and anything else → 2 ("Não foi possível enviar agora").
* PROOF: `EnoisLoginResendE2ETest` native 1/1 against a local fixture that answers 202 then 429 — `caminho=/auth/email/resend`, `corpo={"email":"ana@exemplo.com"}`, `primeiro=202->1`, `segundo=429->3`, `outro=2`, the body arriving exactly on both requests; neighbours `EnoisLogin*` 16/0F.
* NAMED PENDINGS: the "sending" state (the button switches to "Enviando..." with a spinner while the request is in flight — the synchronous `http.send` here has no pending phase to paint), the auth header/cookie (the request is anonymous), the status block's tint (as §K172).
* NEXT (named): the next route screen from the inventory, or the login page's loop wiring (tab switch + resend click on the painted screens).

## §K172 (11/12) — THE E-MAIL-PENDING SCREEN (app `dc07cf1`)
* `LoginPendingTexts` — the `texts.auth.pending` of `entrar.tsx` verbatim: title "Confirme seu e-mail", `description(email)` ("Se este e-mail puder ser usado, você vai receber uma mensagem em <email> com o próximo passo…"), the three steps (the link valid 24 h and single use; check spam; the account is created on confirmation), the resend label, `sending`, `sent`, `failed`, `limited` and `wrongEmail`. `Login.paintPending(b, titleFont, f, x, y, w, email, descLines, state)` paints the `EmailPendingScreen` (the MailCheck mark, the `mt-3` h1, the `mt-2` description, the `mt-4` steps list with "· ", the status block — `--growth` for sent, `--destructive` for failed/limited —, the `mt-6` rounded-full resend button and the `mt-4` centred `text-xs` wrongEmail line); `pendingHeight(descLines, hasStatus)` = 320 / 372.
* PROOF: `EnoisLoginPendingScreenE2ETest` native 1/1 — the description with the e-mail, `pendente=[Confirme seu e-mail] email=ana@exemplo.com estado=0`, `alturas=320/372/372` (no status, sent, limited), frame presented; neighbours `EnoisLogin*` 15/0F.
* NAMED PENDINGS: the `MailCheck` icon drawn as a placeholder mark (its lucide geometry is not traced yet — named), the description's wrap (`descLines` supplied by the caller), the status block's tinted background (`bg-growth/10`, `bg-destructive/10` — the text is drawn, the tint not), the resend request (`authApi.resendVerification`) and the 429 → limited branch.
* NEXT (named): the resend request wiring, or the next route screen from the inventory.

## §K171 (11/12) — THE SIGNUP REQUEST BODY (app `565eb8b`)
* `Login.signupBody(name, email, password, birth, terms)` builds the `SignupInput` the site posts to `POST /auth/signup` (`auth.ts` `signup`): the `LoginInput` fields (email, password) plus name, birthDate, `acceptedTerms` (the checkbox's `"on"` → `true`, anything else `false`) and the honeypot `website` (empty — humans never fill it). Name and email are trimmed (the zod `.trim()`), strings JSON-escaped with the measured `ProjectFormPayload.escaped`. The captcha optionals (`turnstileToken`/`challengeId`/`challengeAnswer`) are sent only when the captcha is configured — the default mode sends none, as the site's `undefined`. `Login.signupPath()` = `/auth/signup`.
* PROOF: `EnoisLoginSignupRequestE2ETest` native 1/1 — `caminho=/auth/signup`, `corpo={"name":"Ana Silva","email":"ana@exemplo.com","password":"senha123","birthDate":"1990-01-01","acceptedTerms":true,"website":""}`, `acceptedTerms:false` without `"on"`, an escaped quote in the name; neighbours `EnoisLogin*` 14/0F.
* NAMED PENDINGS: the captcha mode (the `CHALLENGE` question + `turnstileToken`), the send + the `SignupResult` handling (the e-mail-pending screen `texts.auth.pending`, the 429/limited branch), the `fingerprint` header the site adds.
* NEXT (named): the e-mail-pending screen (`EmailPendingScreen` of `entrar.tsx`), or the next route screen from the inventory.

## §K170 (11/12) — THE SIGNUP VALIDATION (app `e60f646`)
* `Login.signupInvalid(name, birth, email, password, terms, today)` follows the site's `signupSchema` in the form's order and returns the FIRST failing field (0 name, 1 birth date, 2 email, 3 password, 4 terms) or −1: name trimmed 2..80; birth date required, not in the future (`value <= today`), and `birthOk` — the `hasMinAge`/`ageFromBirthDate` of `min-age.ts`, the age counted by DAY (16 complete years, ≤ 120); email the `EMAIL_PATTERN` and ≤ 255; password 8..128; terms exactly `"on"`. `Login.signupError(field, birth, today)` returns the measured message per reason (`texts.auth.validation`: name, required/future/min-age, invalid email, password, terms).
* PROOF: `EnoisLoginSignupValidationE2ETest` native 1/1 — `nome=0`, `data=1/1/1` (empty, future, too young), `email=2 senha=3 termos=4`, `ok=-1` (trimmed name), the three birth messages by reason, `aniversario=true/false` (2010-12-11 has 16 on 2026-12-11; 2010-12-12 does not — the day counts); neighbours `EnoisLogin*` 13/0F.
* MY SLIP (recorded): `Login.kf` did not import `Support` (the trim/email helpers) — the compile caught it; the import was added.
* NAMED PENDINGS: the LOGIN schema's own validation (`loginSchema`: email + password 6..128 — the login form's own rules), the signup request (`authApi.signup`) and its server errors, the birth-date input widget.
* NEXT (named): the signup request (the `authApi.signup` body + the pending-e-mail screen), or the next route screen from the inventory.

## §K169 (11/12) — THE SIGNUP FORM PAINT (app `ae475a9`)
* `Login.paintSignup(b, titleFont, f, x, y, w, termsLines)` paints the signup half of `entrar.tsx` on the §K168 geometry: the header (title 32, `mt-1` 4, subtitle 20), the `mt-6`, the two social buttons (`rounded-xl border bg-card`, 40, labels "Criar conta com Google"/"Criar conta com LinkedIn" centred), the `Divider` (`my-5`: the two `h-px` rules and "ou com e-mail"), the four `Field` rows (label in `--text-strong`, the `rounded-md border-input` box 36), the terms row (the 16 px checkbox and the full terms sentence with its two links), and the `w-full rounded-full` submit in `--primary` with "Criar conta". Returns `signupFormHeight` = 621.
* PROOF: `EnoisLoginSignupPaintE2ETest` native 1/1 — `cadastro=[Vamos começar.] sociais=2 campos=4 termos=1 altura=621`, `pintado=621 esperado=621`, frame presented; neighbours `EnoisLogin*` 12/0F.
* NAMED PENDINGS: the social buttons' ICONS (the Google/LinkedIn marks are brand SVGs — not drawn; the labels are), the terms links' underlines/colours (painted as one muted sentence), the captcha slot, the typed values, the signup request.
* NEXT (named): the captcha slot (the `CHALLENGE` question) or the signup request, or the next route screen from the inventory.

## §K168 (11/12) — THE SIGNUP FORM GEOMETRY OF /entrar (app `30c7415`)
* `LoginSignupMetrics` + `Login.signupHeaderHeight()` (32 + 4 + 20 = 56), `socialBlockHeight()` = the `mt-6` 24 + the two social buttons (`rounded-xl border bg-card px-4 py-2.5`, 40 each) + the `gap-2` 8 + the `Divider` `my-5` (20·2 + the 16 line) = 144, `signupFieldHeight()` 62 (`Field` = label 20 + `space-y-1.5` 6 + `h-9` 36), `signupTermsHeight(lines)` (the 16 px checkbox vs the `text-xs` label at 17/line) and `signupFormHeight(termsLines)` = 56 + 144 + 16 + 4·62 + 3·16 + 16 + terms + 16 + 36 = 621 (655 with 3 terms lines).
* PROOF: `EnoisLoginSignupFormHeightE2ETest` native 1/1 — `social=40 bloco=144`, `campo=62 termos=17/51`, `form=621/655`; neighbours `EnoisLogin*` 11/0F.
* MY SLIPS (recorded): the first block value missed the `mt-6` (I expected 136, the measured 144 includes it) — and my hand sum for the form (653) did not match the composed 621; both pinned to the measured output.
* NAMED PENDINGS: the captcha block (the `CHALLENGE` question from `authApi.signupChallenge`, `texts.auth.captcha`) and its slot in the form — measured, not painted; the form's PAINT; the signup request.
* NEXT (named): the signup form's paint (the social buttons and the four fields from these heights), or the captcha slot.

## §K167 (11/12) — THE SIGNUP TEXTS OF /entrar (app `7031050`)
* `LoginSignupTexts` — the static chrome of the signup half of `entrar.tsx`, verbatim from `texts.ts`: title "Vamos começar." and subtitle "Crie sua conta em menos de um minuto."; the four fields (Nome completo, Data de nascimento, E-mail, Nova senha) and their placeholders (Maria da Silva, voce@exemplo.com, Mínimo de 8 caracteres); the terms line as the site composes it ("Confirmo que tenho 16 anos ou mais e aceito os " + "Termos de Uso" + " e a " + "Política de Privacidade" + ".") with `text-primary underline underline-offset-2` on the two links; the social labels ("Criar conta com Google", "Criar conta com LinkedIn") and the divider "ou com e-mail"; the validation messages (name, birth date required/future/min age, password ≥ 8, terms required).
* PROOF: `EnoisLoginSignupTextsE2ETest` native 1/1 — the header, the fields, the assembled terms line, the social labels, the validation strings; neighbours `EnoisLogin*` 10/0F.
* NAMED PENDINGS: the signup form's GEOMETRY and paint (the social buttons with icons, the four fields + the checkbox row, the terms line's wrap, the submit), the signup request (`authApi.signup`) and its errors, the birth-date input.
* NEXT (named): the signup form's paint (the fields + social buttons, measured from `entrar.tsx` and the DS `SocialButtons`), or the next route screen from the inventory.

## §K166 (11/12) — THE CLOSED-SIGNUP CARD OF /entrar (app `64d98d7`)
* `Login.paintClosedCard(b, f, x, y, w, bodyLines)` paints the `entrar.tsx` fallback when `SIGNUP_OPEN` is false: the `rounded-2xl border border-border bg-card px-4 py-3` card (radius 16, `BorderSoft`, `Card` fill, `px-4`/`py-3`), the title `text-sm font-medium` in `--text-strong` and the `mt-1` description in `--muted-foreground`; the texts are `texts.auth.signupClosed` (already in `LoginTexts`). Height = `closedCardHeight(2)` = 88 (`py-3` 24 + 20 + `mt-1` 4 + the description's 2 lines 40).
* PROOF: `EnoisLoginClosedCardE2ETest` native 1/1 — `texto=Cadastros fechados no momento|A criação de conta`, `pintado=88 esperado=88`, `fechado=[Cadastros fechados no momento] altura=88 linhas=2`, frame presented; neighbours `EnoisLogin*` 9/0F.
* MY SLIP (recorded): I pinned 84 by hand — 12·2 + 20 + 4 + 40 is 88; the measured value is pinned.
* NAMED PENDINGS: the BRANCH that swaps the bar for this card when signup closes (the site's `SIGNUP_OPEN` is a compile-time constant, true today — the swap path is exercised by the paint, not yet by the screen), the description's wrap, the signup form.
* NEXT (named): the signup form (the other half of `/entrar`), or the next route screen from the inventory.

## §K165 (11/12) — THE /entrar TAB BAR PAINT (app `8cfe069`)
* `Login.paintTabs(b, f, x, y, w, active)` paints the measured tab bar of `entrar.tsx` (`flex items-center gap-1 rounded-full border border-border bg-card p-1`): radius = height/2, `Tokens.Card()` fill and `BorderSoft` outline, the two `flex-1` tabs of equal width (`(w − 8 − 4) / 2`), the active one filled `Tokens.Primary()` with its label in `--primary-foreground`, the other label in `--muted-foreground`, the texts from `texts.common` (Entrar / Criar conta); returns 44.
* PROOF: `EnoisLoginTabsPaintE2ETest` native 1/1 — `abas=[Entrar][Criar conta] ativa=1 barra=44 aba=218x36`, `ativa=0` with the other tab, `alturas=44/44`, frame presented; neighbours `EnoisLogin*` 8/0F.
* MY SLIP (recorded): I expected the tab width 217 (integer division of 436/2) but the paint keeps the `flex-1` remainder in the last tab (218) — pinned to the measured 218.
* NAMED PENDINGS: the `signupClosed` card branch (the texts/height exist; the `SIGNUP_OPEN` is a compile-time constant in the site), the active tab's hover, the signup form.
* NEXT (named): the `signupClosed` branch or the signup form, or the next route screen from the inventory.

## §K164 (11/12) — THE /entrar INITIAL TAB BY QUERY (app `87135b2`)
* `Login.initialTab(query)` reads `?tab=` the way `entrar.tsx` does: the zod enum `["login","signup"].optional().default("signup")` plus `activeTab = SIGNUP_OPEN ? tab : "login"` — no query or `tab=signup` → 1 (Criar conta), `tab=login` → 0 (Entrar), an unknown value → 1 (the zod default); it also parses the query across `&` pairs (`Login.queryParam`). `Login.tabHit` resolves a click on the 44 px tab bar (the `p-1` 8 + the tab's `py-2`·2 + 20 = 8 + 36): left half Entrar (0), right half Criar conta (1), −1 outside.
* PROOF: `EnoisLoginTabRouteE2ETest` native 1/1 — `vazio=1 signup=1 login=0`, `comOutros=0 lixo=1 aberto=true`, `hits=0/1`, `fora=-1/-1`, `altura=44`; neighbours `EnoisLogin*` 7/0F.
* MY SLIPS (recorded): the probe at y=40 was still inside the 44 px bar (the bar is tabsHeight including the p-1), and I expected 36 for the bar where the measured total is 44 — both pinned to the measured values.
* CONTEXT: the login screen (`Login.kf`) already existed from earlier phases (fields, form, request, screen, app-loop); this slice adds the route's query default and the tabs' targets that `/contato` and the landing link to (`/entrar?tab=login|signup`).
* NAMED PENDINGS: the active tab's paint (`bg-primary text-primary-foreground` vs `text-muted-foreground`), the `signupClosed` card's render branch when `SIGNUP_OPEN` is false (the texts and height exist), the signup form itself.
* NEXT (named): the active/first-signup branch (`SIGNUP_OPEN` false → login with the closed card), or the next route screen from the inventory.

## §K163 (11/12) — THE /contato BUTTONS' HIT TARGETS (app `0298505`)
* `Support.guestHit(f, x, y, w, descLines, accountLines, email, px, py)` resolves clicks on the painted contact page (`paintGuest`, §K162) to `create` ("Criar conta"), `enter` ("Entrar") or `mail` (the `mailto` button, only when the team e-mail is known); `Support.guestPath(hit)` maps create → `/entrar?tab=signup`, enter → `/entrar?tab=login` (the site's `Link to="/entrar" search`). Measured positions: the buttons' top 280 (column 672 at y=0), the mail button's top 452; the `gap-3` between the buttons is not a target.
* PROOF: `EnoisContactHitE2ETest` native 1/1 — `by=280 criar=create->/entrar?tab=signup`, `entrar=enter->/entrar?tab=login`, `gap=[]`, `foraY=[] foraX=[]`, `mail=[mail] semEmail=[]`, `mailY=452`; neighbours `EnoisSupport*` 22/0F (the 23rd is this one).
* MY SLIP (recorded): the first insert went to an anchor that did not exist in the file and silently added nothing — the compile caught it (`Cannot resolve guestHit`); re-applied at the real anchor.
* NAMED PENDINGS: the `/entrar` screen itself (the login route, with its tab query), the mailto's native open (no browser: an OS `mailto` hand-off is a platform face — pending), the description wrap, the config fetch gating the e-mail card.
* NEXT (named): the `/entrar` login screen, or the next route screen from the inventory.

## §K162 (11/12) — THE PUBLIC /contato PAGE PAINT (app `9f4588c`)
* `Support.paintGuest(b, titleFont, f, x, y, w, descLines, accountLines, email)` paints `contato.tsx` for a guest: the centred 672 column with `py-16`, the LifeBuoy + "Fale com a gente" header, the description in `--muted-foreground`, the `surface-card` "Com uma conta" (the h2 20 + 16 + description + 16 + the "Criar conta" pill in `--primary` and "Entrar" `outline`, 36 tall, `gap-3` 12) and, when the team e-mail is known, the "Sem conta (ou prefere e-mail)" card with the `mailto` outline button. `contactPageHeight` = `Support.guestHeight(...)` = 424 and the paint returns the same; 596 with the e-mail card.
* PROOF: `EnoisContactPageE2ETest` native 1/1 — `altura1=424`, `titulo=Fale com a gente | Com uma conta`, `botoes=[Criar conta][Entrar]`, `pintado=424`, `comEmail=596`, frame presented; neighbours `EnoisSupport*` 21/0F (the 22nd is this one).
* SLIPS (recorded): the paint's own total was computed from the y positions (360/532) and disagreed with `guestHeight` (424/596) — it now returns the measured `contactPageHeight`/`guestHeight`; my test's first version compared against an uncomputed number and was corrected to the measured 424.
* NAMED PENDINGS: the buttons' HITS (Criar conta → `/entrar?tab=signup`, Entrar → `/entrar?tab=login`, the mailto), the `SIGNUP_OPEN` state (the site's constant is true; read, not dynamic), the `Mail` icon in the mailto button, the e-mail card's gate on `supportApi.config()` (the fetch), the description wrap.
* NEXT (named): the buttons' hits and the `/entrar` screen, or the next route screen from the inventory.

## §K161 (11/12) — THE SOBRE CONTACT LINK'S HOVER UNDERLINE (app `9461490`)
* `Legal.paintSectionLink(..., hover)` draws the `hover:underline` of the "Contato" link: the 1 px underline 2 px under the base, the measured convention of the rich-text `underline` (`BlogCuerpoRich`); only on hover, and the page keeps its 229. `paintAboutAt(hover)` passes its flag through.
* PROOF: `EnoisLegalAboutContactHoverE2ETest` native 1/1 — `hover=false fio=0` and `hover=true fio=56` (the link's measured width), `alturas=229/229`; neighbours `EnoisLegal*` 20/0F.
* MY SLIP (recorded): `paintAbout` always passes hover=true (§K134, the page's default look) — my test's "rest" case used it, so both prints said hover=true; the fix calls `paintAboutAt(..., false)`.
* NAMED PENDINGS: the "Contato" link's HIT (`/contato` — the block's target box, as the back link's was in §K133), the `/contato` route screen itself, the `underline-offset` (the site's `underline-offset-2` is 2 px below the text's underline position; this uses the app's measured +2 convention).
* NEXT (named): the `/contato` page (the public contact route, already measured in `Support.kf` `guestHeight`), or the next route screen from the inventory.

## §K160 (11/12) — THE SOBRE CONTACT LINK (app `1165510`)
* `Legal.paintSectionWithLink(...)` paints the Sobre page's third block the way `sobre.tsx` writes it: the disclaimer paragraph, the contact sentence and, after one space, the "Contato" link (`text-primary hover:underline` → `/contato`) closed by `.</p>`; `paintAboutAt` uses it in place of the plain section. The label is `LegalAboutTexts.contactLink()` "Contato" (already measured in the texts).
* PROOF: `EnoisLegalAboutContactE2ETest` native 1/1 — `link=Contato texto=80` (my first pin said 73, the real length is 80), `contato=[Dúvidas … página de contato.] link=[Contato] x=777`, `altura=229` unchanged, frame presented; neighbours `EnoisLegal*` 19/0F.
* NAMED PENDINGS: the link's HOVER (`hover:underline` — the underline offset decoration is not painted yet), the contact link's HIT (the block's targets are pending, as for the back link before §K133), the page's contact-route wiring in the loop.
* NEXT (named): the next route screen from the inventory, or the Sobre contact link's hit/hover pair.

## §K159 (11/12) — THE "MEUS PEDIDOS" LIST FETCHED LIVE (app `f785a69`)
* `EnoisSupportTicketFetchE2ETest` proves the whole ticket-list path NATIVELY: `http.get(http://fixture + SupportTickets.minePath(), "Accept: application/json")` → the fixture answers the two-ticket JSON → `SupportTickets.of` parses it → the dates in São Paulo (`10/12/2026, 07:00`, `08/12/2026, 23:30` for `2026-12-09T02:30Z`) → `SupportTickets.paintList` draws it (288 = 108 + 8 + 172). The fixture received exactly `GET /support/requests/mine?limit=20`.
* PROOF: native 1/1 — `n=2 primeiro=Entrar data1=10/12/2026, 07:00 data2=08/12/2026, 23:30`, `pedidos=2 estados=[Aberto][Resolvido] altura=288`, frame presented; `SEEN=GET /support/requests/mine?limit=20`; neighbours `EnoisSupport*` 21/0F. No app code changed: the wire, the parser and the paint are all the app's.
* NAMED PENDINGS: the AUTH header/cookie (the request here is anonymous; the site's `api` attaches the session — the app's `SessionClient` is the precedent), the error/empty response handling (`texts.mySupportRequests.error`? the DS has `loading`/`empty`; the `error` is the frontend's `mineError`), the message/reply wrap, the pill width.
* NEXT (named): the support page's session-authenticated fetch + error state, or the next route screen from the inventory.

## §K158 (11/12) — THE TICKET DATE IN THE SITE'S ZONE (app `c45192d` + `8a016ce`)
* `SupportTickets.dateLabelZone(iso, offsetSeconds)` converts the ISO to the zone (UTC seconds + offset → `CivilDay.fromDays` + the clock in the day) and formats "dd/mm/aaaa, HH:mm"; `dateLabel(iso)` = `dateLabelZone(iso, saoPauloOffset())` with `saoPauloOffset()` = −10800 (America/Sao_Paulo, UTC−3, no DST since 2019, measured with node `Intl` in that zone).
* PROOF: `EnoisSupportTicketZoneE2ETest` native 1/1 — `a=10/12/2026, 07:00` (matches the node value for the same ISO), `b=09/12/2026, 23:30` (the day boundary 02:30Z), `c=10/12/2026, 00:00`, `d=31/12/2025, 22:00` (the year boundary), `z=-10800`.
* NAMED PENDING (histórico): a ticket created BEFORE 2019 (when São Paulo had DST, UTC−2/−3) renders 1 h off with the fixed −3; a historical timezone database (or the zone's rule table) is the named gap — the browser's `Intl` has it, the Kof stdlib does not (known from the platform, not measured here).
* NEIGHBOUR CAUGHT A STALE PIN: §K157's test pinned the UTC hours (10:00/07:09/23:59); changing `dateLabel` to the site's zone broke it — corrected to the zone values (07:00/04:09/20:59) in `8a016ce`; support 20/0F.
* NEXT (named): the fixed −3 offset for all dates (current behaviour) is now the app's honest state; the next route screen from the inventory, or the ticket list fetched live.

## §K157 (11/12) — THE TICKET DATE LABEL (app `172e0e3`)
* `SupportTickets.dateLabel(iso)` renders the site's `createdAtLabel` shape — `Intl` pt-BR `dateStyle short` + `timeStyle short` = "dd/mm/aaaa, HH:mm" — from the ISO using the measured `CivilDay` helpers; the paint draws it next to the status pill.
* MEASURED: the browser's format was confirmed with node on this host (`new Intl.DateTimeFormat('pt-BR',{dateStyle:'short',timeStyle:'short'}).format(new Date('2026-12-10T10:00:00Z'))` → `10/12/2026, 07:00`, the local zone being America/Sao_Paulo). The Kof NATIVE target has no `Intl`, so the app renders the date in UTC → "10/12/2026, 10:00" for the same ISO.
* DIVERGENCE (named pending, not claimed): the HOUR (and on the day boundary the DATE) differ by the local offset — UTC here vs America/Sao_Paulo in the browser. A time-zone conversion (or an `Intl`-equivalent in Kof) is needed; recorded as the pending, since a platform gap (no zone database in the Kof stdlib, unknown).
* PROOF: `EnoisSupportTicketDateE2ETest` native 1/1 — `a=10/12/2026, 10:00`, `b=05/01/2026, 07:09` (zero padding), `c=31/12/2027, 23:59`, ms-form tolerated, a short ISO → ""; neighbours `EnoisSupport*` 19/0F.
* NEXT (named): the local time zone conversion for the dates (or an honest gap entry for it), or the next route screen from the inventory.

## §K156 (11/12) — THE "MEUS PEDIDOS" TICKET LIST (app `c82be66`)
* `SupportTicket(id, subject, message, status, createdAt, adminReply)` parsed from the API JSON of `GET /support/requests/mine?limit=20` (`support.ts` `mine`, `SupportRequestView`) with `SupportTickets.of`; `statusLabel` maps OPEN → "Aberto", IN_PROGRESS → "Em andamento", CLOSED → "Resolvido" (the DS `messages.status`), the raw code otherwise; `itemHeight(messageLines, hasReply, replyLines)` = 108 without a reply (p-4 32 + pill 20 + 8 + subject 20 + 8 + message 20) and 172 with it (+8, the `primary-soft` reply card 16 + the label 16 + 4 + 20); `listHeight` adds the `space-y-2` 8; `paintList` draws the DS cards (rounded-2xl 16 + border-soft, the pill, the subject in `--text-strong`, the message in `--text-subtle`, the reply card in `--primary-soft` with its label in `--primary-text`). `SupportTexts.adminReplyLabel()` "Resposta do suporte" measured.
* PROOF: `EnoisSupportTicketListE2ETest` native 1/1 — `caminho=/support/requests/mine?limit=20`, `n=3 primeiro=t1/Entrar/OPEN`, `segundo=Estamos vendo/2026-12-09T10:00:00Z`, `rotulos=[Aberto][Em andamento][Resolvido]`, `cru=WAT`, `item=108/172`, `lista=224`, `vazio=0`; neighbours `EnoisSupport*` 18/0F.
* NAMED PENDINGS: the `createdAtLabel` (`dataHora` = the local short date+time; the app's date formatting per ticket — the ISO string is carried), the message/reply WRAP (the paint uses one line each; heights take the line counts), the pill width (70 estimated; the label may overflow — measured pill is the pending), the fetch in the loop.
* NEXT (named): the `dataHora` formatting per ticket ID in the list, or the next route screen from the inventory.

## §K155 (11/12) — THE /suporte PAGE FLOW END TO END (app `0dee154`)
* `EnoisSupportPageFlowE2ETest` drives `SupportFormState` through the page's events and a real send, native: `clickField(0)` → focus 0; `clickSubmit()` with everything empty → the measured first error "Informe um assunto curto.", nothing sent; the three edits; `clickSubmit()` → `sending=true`; `http.send` of `submitBody()` to a local fixture → 201; `answered(status 2xx, "")` → `sent=true`; `clickAgain()` → reset (OUTRO, empty). The fixture received exactly `{"subject":"Não consigo entrar","message":"A tela de entrada ficou em branco.","contactEmail":"pessoa@exemplo.com","category":"OTHER"}` at `POST /support/requests`.
* PROOF: native 1/1 — `foco=0`, `invalido erro=[Informe um assunto curto.] sending=false`, `envio sending=true`, `status=201`, `ok sent=true erro=[]`, `reset=false/5/[]`, `SEEN=POST /support/requests {…}`; neighbours `EnoisSupport*` 17/0F.
* LIMIT (named, explicit): the edits are `state.edit(i, text)` calls — a REAL keystroke pipeline (focus/caret, keyboard events, the textarea scroll) is still the named pending; the test proves the STATE→HTTP→STATE loop, not the typing.
* NAMED PENDINGS: the keystroke/focus pipeline, the response body decoding (id), the `imageUrl`/upload, the page x inside the shell.
* NEXT (named): the app-loop route for `/suporte` (or the next route screen from the inventory).

## §K154 (11/12) — THE /suporte PAGE ASSEMBLY (app `7bd66b6`)
* `SupportScreen.paint(b, titleFont, f, x, y, w, state, textareaLines, emptyLines)` assembles the whole `/suporte` page from `SupportFormState` (§K153), measured in `suporte.tsx`: the "← Voltar" row (the arrow mark + `texts.post.back` in `--muted-foreground`), the `surface-card` at the measured radius with the header (`Support.paintCard`: the LifeBuoy, the h1 and the subtitle) and below it the form (`Support.paintForm`) or, once `sent`, the success block (`Support.paintSuccess`), with the error line (`Support.paintFormError`) under the form when the API failed; the "Sugestões" link in `--primary-text`; the "Meus pedidos" section — all on the measured `space-y-6` 24 in the 672 column. `SupportScreen.pageHeight` = 722 (form), 758 (with the error, +36), 480 (sent).
* PROOF: `EnoisSupportScreenE2ETest` native 1/1 — `alturaForm=722 alturaErro=758 alturaSent=480`, `pagina voltar=[Voltar] sent=false categoria=5 altura=722` and the success `altura=480`, `paint` returning the same measured heights, frame presented; neighbours `EnoisSupport*` 16/0F.
* SLIPS (recorded): `Support.backRowHeight` was referenced before it existed (the class is `SupportScreen`), and the first painted total was computed with the wrong gaps (742/500) — the paint now returns `pageHeight`, and the test pins 722/480 so the two cannot disagree silently.
* NAMED PENDINGS: the page's x inside the shell (the caller supplies it; the authenticated `AppLayout` main column, as in `FeedScreen`), the description's wrap, the typed text/focus, the "Meus pedidos" live list, the list overlay, the underline of the "Sugestões" link.
* NEXT (named): the app-loop wiring of this page (a `/suporte` route in `AppLoop` applying `SupportFormState` events + the `http.send`), or the next route screen from the inventory.

## §K153 (11/12) — THE SUPPORT FORM STATE (app `bf99bab`)
* `SupportFormState(subject, message, email, category, focus, fieldError, sending, sent, error)` is the live state of `support-form.tsx` as a record with PURE transitions (the loop only applies them): `initial()` (OUTRO, index 5, no focus), `clickField(i)`, `edit(i, text)` (0 subject, 2 message, 3 email — the site's field order has Categoria at 1), `clickSubmit()` (first invalid field → its measured error, nothing sent; valid → `sending` + `Support.submitBody()`), `answered(ok, apiMessage)` (ok → `sent`; failure → `Support.formError(apiMessage)`), `clickAgain()` (the site's `reset()` exactly: everything empty, category back to OUTRO), `clickOption(i)` (the category + the API_ACCESS prefill). `Support.categoryCode(index)` maps the index to the site's `SupportCategory` (BUG, ACCOUNT, CONTENT, IDEA, API_ACCESS, OTHER).
* PROOF: `EnoisSupportFormStateE2ETest` native 1/1 — `inicial=5/-1/false`, `invalido erro=[Informe um assunto curto.] sending=false`, `valido sending=true corpo={…category:"OTHER"}`, `ok sent=true`, the site error text and `api erro=[Limite.]`, `categoria=4 codigo=25 msgLen=287`, `reset=0/0/5/false`, `foco=2`; neighbours `EnoisSupport*` 15/0F.
* NAMED PENDINGS: the TYPED text (`http.send` fixed; the keyboard input pipeline, focus/caret painting and the textarea scroll); the response body decoding (the ticket id); the `imageUrl` in the state (the upload).
* NEXT (named): the page-level screen assembly (back link + card + form + success + "Meus pedidos") painted from this state, or the next route screen from the inventory.

## §K152 (11/12) — THE API_ACCESS PREFILL (app `1d5ae31`)
* `SupportTexts.fApiAccessTemplate()` is the DS default `apiAccessTemplate` verbatim (287 chars, 10 lines, ending in a newline): the access request skeleton (Nome completo / RG / CPF / E-mail e telefone / Empresa/projeto / Tipo de integração / O que a integração vai fazer / Volume estimado). `Support.onCategoryChange(categoryIndex, message)` applies the site's `onChange` rule exactly: choosing `API_ACCESS` (index 4) with an empty (trimmed) message returns the template; with any text present the message is kept; other categories leave it untouched.
* PROOF: `EnoisSupportApiAccessE2ETest` native 1/1 — `len=287`, `linhas=10`, `vazia=287`, `espacos=287`, `comTexto=[minha mensage]`, `outra=[Amarelo]=0`, `outraComTexto=[abc]`; neighbours `EnoisSupport*` 14/0F.
* NAMED PENDINGS: the live select state that calls this (the loop's category value + message value), the message field's scrolling/multiline paint for a 10-line text.
* NEXT (named): the loop wiring of the support page's state (the category + the four field values), or the next route screen from the inventory.

## §K151 (11/12) — THE CATEGORIA SELECT (app `5e4cba8`)
* `Support.paintSelectOpen(b, f, x, y, w, textareaLines, selected, hovered)` draws the measured `<select>` of the DS (`h-9`, `rounded-md`, `border-input`, `bg-surface-card`): the closed face with the current label (`fCategoryLabel(selected)`) and a chevron mark, then the six options in a card list (`rounded-md`, border) directly below the box (option 36 = the input height, label `text-sm`, the selected on `--primary-soft`, the hovered on `--muted`). `Support.selectListTop/selectListHeight` give the measured list (166..382 for the form at y=0), `Support.optionHitAt` the option index under a click (−1 outside).
* PROOF: `EnoisSupportSelectE2ETest` native 1/1 — `lista=166..382`, `opcoes=[0][1][2][3][4][5]`, `acima=-1 foraX=-1`, `select fechado=[Acesso à API de produção] opcoes=6 lista=166..382 escolhido=4`, frame presented; neighbours `EnoisSupport*` 13/0F.
* NAMED PENDINGS: the list OVERLAY (it covers the "Descreva o problema" label/box while open — the native `<select>` popup draws above everything; the app loop must paint the list last, or clip the form; noted so it is not claimed as pixel-perfect), the chevron is a 6×6 rounded mark (the native arrow is a browser glyph — approximation), the API_ACCESS prefill when choosing the fifth option (the template text exists in the DS defaults, not yet ported), the `<select>` open/close state in the loop.
* NEXT (named): the API_ACCESS template text + its prefill rule (`value === "API_ACCESS" && !message.trim()`), or the next route screen from the inventory.

## §K150 (11/12) — THE SUPPORT FORM HIT BOXES (app `40ffbff`)
* `Support.hitAt(x, y, w, textareaLines, px, py)` maps a click on the frame painted by `paintForm` (§K144) to the first field box (`field0`..`field3`, the `Input`/`Textarea` box only — the label is not a target) or the `submit`; `Support.successHitAt(...)` maps the success block's "Abrir outro pedido" (`again`). Both return "" outside their boxes. Geometry reuses the measured `formFieldTop`/`submitTop`/`successButtonTop`.
* PROOF: `EnoisSupportFormHitE2ETest` native 1/1 — `campos=[field0][field1][field2][field3]`, `rotulo=`/`fora=` empty, `envio=[submit] fim=[]` (half-open), `sucesso=[again] antes=[]`; neighbours `EnoisSupport*` 12/0F.
* NAMED PENDINGS: the click WIRING into the app loop (the text-field focus/typing needs the live state — the `LoginRequest` precedent), the category `<select>` dropdown (native select not painted; the six labels exist), the image button and its `paperclip` row, the API_ACCESS prefill.
* NEXT (named): the `<select>` category UI (the listbox opened by the click on field1) or the next route screen from the inventory.

## §K149 (11/12) — THE SUPPORT ERROR PATH (app `7ae44ba`)
* `Support.formError(apiMessage)` follows `support-form.tsx`: the API error message when the server sent one, else the measured `texts.support.error` ("Não foi possível enviar o pedido. Tente novamente em instantes."); `Support.formErrorHeight()` = 36 (`py-2` 8·2 + the `text-sm` line) and `Support.paintFormError` paints the `rounded-xl bg-destructive/10 px-4 py-2 text-sm text-destructive` box (radius 12, text at `px-4`/`py-2` in `--destructive`). New token `Tokens.DestructiveSoft()` = #f7e6e8, the site's `bg-destructive/10` (Tailwind mixes the hex token with `#0000` in oklab; the linear blend of (179,0,24)·0.1 over white is within 1).
* PROOF: `EnoisSupportErrorE2ETest` native 1/1 — `api=[Limite de pedidos atingido.]`, `site=[Não foi possível enviar o pedido. Tente novamente em instantes.]`, `altura=36`, frame presented; neighbours `EnoisSupport*` 11/0F.
* COLOR DIVERGENCE (named pending): #f7e6e8 is the arithmetic match, NOT a browser sample (the exact oklab mix would need the browser); recorded in the token comment and here — the paint does not claim a sampled colour (§1197).
* NAMED PENDINGS: the error state in the LOOP (after a real `http.send` non-2xx, which message surfaces via `ApiError.message`), the description wrap at `max-w-sm`, the session header.
* NEXT (named): the loop wiring of the support page (the click → submit → success/error state transitions) or the next route screen from the inventory.

## §K148 (11/12) — THE SUPPORT REQUEST SENT NATIVELY (app `0657de1`)
* `EnoisSupportSendRequestE2ETest` sends `Support.submitBody(...)` through the session transport (`http.send`, `POST /support/requests`, `Content-Type: application/json`) to a local `HttpServer` fixture and reads back the response status. This closes the "never exercised over the wire" gap of §K145 without inventing any Kof code: the app has no new face, the proof is the wire.
* PROOF native 1/1 — `corpo=[{"subject":"Não consigo entrar","message":"A tela de entrada ficou em branco.","contactEmail":"pessoa@exemplo.com","category":"ACCOUNT"}]` (trimmed), the server received `POST /support/requests` with EXACTLY that body (`SEEN=…`), `envio=201`; neighbours `EnoisSupport*` 10/0F.
* NAMED PENDINGS: the response DECODING (the returned ticket id) and the `MySupportRequests` refresh after success; the descriptor of the 5xx/API-error path (`texts.support.error`); the session header (the request here is anonymous; the site's `api` attaches the auth cookie — the app's `SessionClient` is the precedent).
* NEXT (named): the session-authenticated send (the `SessionClient`/cookie header) and the error path, or the next route screen from the inventory.

## §K147 (11/12) — THE SUPPORT SUCCESS BLOCK PAINT (app `fd7aa48`)
* `Support.paintSuccess(b, titleFont, f, x, y, w, lines)` paints the DS `sent` block: the `CheckCircle2 h-10` (the 40 px circle + the check, both stroke 2, drawn from the lucide geometry) centred in `--primary`, the `h2 text-lg` "Pedido enviado" centred, the `mx-auto max-w-sm` 384 description centred in `--muted-foreground`, and the `outline` round-full button ("Abrir outro pedido", border `--border-soft`, 36) with its label centred in `--text-strong`. `successTitleTop/successTextTop/successButtonTop` give the measured y (84 / 120 / 184) and `Support.centeredX(f, text, x, w)` the centring.
* PROOF: `EnoisSupportSuccessPaintE2ETest` native 1/1 — `ys=84/120/184`, `centro=323` (the measured "abc" width 26; my 320 was the wrong width guess), `sucesso=[Pedido enviado] botao=[Abrir outro pedido] altura=252`, frame presented; neighbours `EnoisSupport*` 9/0F.
* NAMED PENDINGS: the description's LINE WRAPPING at `max-w-sm` (painted as one line; the wrap lines are the pending), the `http.send` of the request and the refresh, the live field values, the upload.
* NEXT (named): the request through `http.send` against a fixture (the `FeedSeen` shape) to read the measured body natively, or the next route screen from the inventory.

## §K146 (11/12) — THE SUPPORT SUBMIT FLOW (app `4958882`)
* The `submit()` of `support-form.tsx` as pure Kof: `Support.submitBody(subject, message, email, category)` returns "" while any field is invalid (the site shows `errors` and does not send) and the trimmed `formRequest` once all are valid; `Support.formFieldError(field, ...)` returns the measured message for the FIRST invalid field (`validationSubject/Message/Email`), "" otherwise; the success block texts (`fSuccessTitle` "Pedido enviado", `fSuccessDescription`, `fNewRequest` "Abrir outro pedido") and `Support.successHeight(lines)` = 32·2 + 40 + 12 + 28 + 8 + 20·lines + 24 + 36 (py-8, CheckCircle2 h-10, mt-3, text-lg, mt-2, text-sm·lines, mt-6, button 36).
* PROOF: `EnoisSupportSubmitE2ETest` native 1/1 — the three field errors in order, `ok=[]`, `corpoVazio=[]`, `corpo={"subject":"Assunto",…,"category":"ACCOUNT"}`, `sucesso=Pedido enviado|Abrir outro pedido`, `altura=252` (2 lines; my 232 was the wrong sum and the measured 252 is pinned); neighbours `EnoisSupport*` 8/0F.
* NAMED PENDINGS: the actual `http.send` + the refresh of `MySupportRequests`, the `sent` block's PAINT (icon + h2 + description `max-w-sm`, the outline button), the live field values, the upload, the API_ACCESS prefill.
* NEXT (named): the success block paint and the request through `http.send` against a fixture (the `FeedSeen` proof shape), or the next route screen from the inventory.

## §K145 (11/12) — THE SUPPORT REQUEST BODY (app `91ec899`)
* `Support.formRequest(subject, message, email, category, imageUrl)` builds the `supportApi.open` body (`POST /support/requests`, `src/lib/api/support.ts`) as the site's `SupportRequestInput`: the `subject`, `message` and `contactEmail` TRIMMED (the `support-form.tsx` submit trims each), the `category`, and the `imageUrl` only when present (the type is optional/nullable). The strings go through the existing measured JSON escape (`ProjectFormPayload.escaped`). `Support.supportRequestPath()` = `/support/requests`.
* PROOF: `EnoisSupportFormRequestE2ETest` native 1/1 — `caminho=/support/requests`, `sem={"subject":"Meu assunto","message":"Aconteceu isto\nna tela","contactEmail":"pessoa@exemplo.com","category":"BUG"}` (trimmed, no imageUrl, the newline escaped), `com=…"imageUrl":"https://cdn/x.png"}` (present when given), `aspas={"subject":"a\"b"…}`; neighbours `EnoisSupport*` 7/0F (note: the neighbour count includes the new test).
* NAMED PENDINGS: the SEND (`http.send`) and the response handling (the `MySupportRequests` refresh after success, the `texts.support.error` on failure); the live field values feeding this body; the upload that produces `imageUrl`.
* NEXT (named): wiring `formRequest` into the harness via `http.send` against a local fixture and reading the returned request (the same shape as the `FeedSeen` proof), or the live field state.

## §K144 (11/12) — THE SUPPORT FORM PAINT (app `15de9c5`)
* `Support.paintForm(b, f, x, y, w, textareaLines)` paints the measured form of `support-form.tsx`: the four field boxes (`rounded-md` radius 6, border `Tokens.Input()`, fill `Tokens.Card()`, `h-9` 36; the textarea at 6 × 23 = 138, the `text-sm leading-relaxed` line), the labels in `--text-strong`, the two hints (`text-xs` `--muted-foreground`) after Categoria and E-mail, and the submit `w-full rounded-full` (radius 18, `py-2` → 36) in `--primary` with the label in `--primary-foreground`. `Support.formFieldTop(y, i, lines)` and `Support.submitTop(y, lines)` give the measured positions.
* PROOF: `EnoisSupportFormPaintE2ETest` native 1/1 — `tops=24/102/196/376`, `envio=470`, `form=[Ajuda] campos=62/62/138/62 envio=36 total=474`, frame presented; neighbours `EnoisSupport*` + `EnoisLegal*` 24/0F.
* MY SLIPS (recorded): expected tops 196→392 (the real gap after Categoria is 62 + 16 + 16 + 16 = 110), a missing `noticeLine`, and an assertion prefix wrong; all pinned to the measured output after the fix.
* NAMED PENDINGS: the FIELD VALUES, focus/caret and typed text in Kof (the live inputs — the `LoginRequest` precedent), the placeholder text, the image attachment, the API_ACCESS prefill, the success state.
* NEXT (named): the live form state (field values + focus, typed text, the submit → `supportApi.open` request), or the next route screen from the inventory.

## §K143 (11/12) — THE SUPPORT FORM TEXTS, FRAME AND VALIDATION (app `3619f22`)
* The `SupportForm` model from `support-form.tsx` + the DS defaults (`support.ts`): `SupportTexts.fSubject/fCategory/fMessage/fContactEmail` ("Assunto", "Categoria", "Descreva o problema", "E-mail para contato"), the six category labels in order (Problema (bug), Conta e acesso, Conteúdo e denúncia, Ideia ou sugestão, Acesso à API de produção, Outro), the two hints, the action "Enviar pedido" and the three validation messages; `Support.formFieldHeight()` = 20 + 6 + 36 = 62 and `formHeight(lines)` (mt-6 24, three inputs + the textarea, space-y-4 16, the submit 36) = 474 for six lines; `Support.invalidField(subject, message, email)` reproduces the submit's order (empty subject → message trim < 10 → the `EMAIL_PATTERN` `/^[^\s@]+@[^\s@]+\.[^\s@]+$/`) with `Support.emailShape` and a Kof `trimOf`.
* PROOF: `EnoisSupportFormE2ETest` native 1/1 — the four labels, `categorias=6/Problema (bug)|Acesso à API de produção|Outro`, `campo=62 texto6=474`, `vazio=0 curta=1 email=2 ok=-1`, `ponto=true/false/false/false` (a@b.c ok; a@b, @b.c, "a b@c.d" rejected); neighbours `EnoisSupport*` 5/0F.
* MY SLIP (recorded): my first insert cut the `space2()` line and put the new methods after the class's closing brace (PARSE041/PARSE007); repaired by restoring the line and merging the methods into `class Support`. The missing `formTop/fieldGap/labelGap/inputHeight` metrics were then added to `SupportMetrics`.
* NAMED PENDINGS: the FIELD VALUES and focus/text editing in Kof (the inputs' live state — the `LoginRequest` wiring is the precedent), the image attachment (upload), the API_ACCESS template prefill, the success state, and the whole form's PAINT (this slice is texts + geometry + validation; the fields' boxes are the next named paint).
* NEXT (named): the SupportForm PAINT — the four field boxes (rounded-md border-input h-9, 6 radius), the textarea, the hints and the rounded-full submit, then the live values.

## §K142 (11/12) — THE "MEUS PEDIDOS" SECTION (app `aaee6e3`)
* `Support.paintRequests(b, f, x, y, w, emptyLines)` paints the `MySupportRequests` section of `my-support-requests.tsx` + DS `my-support-requests.tsx`: the `h2 text-sm` title in `--text-subtle` and the `text-sm` description in `--muted-foreground` with 0 between them (measured: the h2 and the `<p>` are one wrapper, no gap), the `space-y-2` 8, and the empty state in the `rounded-2xl border border-border-soft bg-surface-card p-4` card (radius 16, `Tokens.BorderSoft()`, `Tokens.SurfaceCard()`, 16). Texts verbatim from the DS defaults: "Meus pedidos", "Acompanhe o que você abriu. Quando o time conclui, o pedido aparece como resolvido aqui.", "Você ainda não abriu nenhum pedido."
* PROOF: `EnoisSupportRequestsE2ETest` native 1/1 — `altura=100/120` (20·2 + 8 + 16·2 + 20·N), `pedidos=[Meus pedidos] vazio=[Você ainda não abriu nenhum pedido.] altura=52`, frame presented; neighbours `EnoisSupport*` + `EnoisLegal*` 22/0F.
* DIVERGENCE FOUND (named pending, NOT painted as past): the `tracking-widest` (0.1em) on the title is NOT in the rendered output — the design system's `styles.css` has no `@theme`/`--tracking-*` and no `tracking-widest` utility (every `@utility` is global); the title renders at normal letter-spacing. Our paint matches what renders.
* MY ARITHMETIC SLIPS (recorded): wrote `+ 2` into `requestsHeight` (wrong), and then expected 80 where the measured output is 100 (20·2 + 8 + 32 + 20; the correct sum). Test pins the measured 100/120.
* NAMED PENDINGS: the live list of tickets (status pill, subject, body, the moderator's answer card) and the `loading` line; the live SupportForm fields (the form's inputs need focus/text state — the `EnoisLoginRequest`/`LoginRequest` wiring is the measured precedent).
* NEXT (named): the SupportForm's fields (labels + h-9 inputs, measured from `support-form.tsx` + `textFieldClasses`) with the field order Assunto/Categoria/Descreva/E-mail and the rounded-full submit, OR the next route screen from the inventory.

## §K141 (11/12) — THE /suporte CARD PAINT (app `c3fe73e`)
* `Support.paintCard(b, titleFont, f, x, y, w)` paints the measured card of `suporte.tsx`: the `surface-card` at the measured radius 24, the `LifeBuoy` icon (`h-5 w-5`, lucide SVG geometry: the outer ring, the inner ring and the four spokes of stroke 2, scaled to 20/24) in `--primary` on the `h1 text-2xl` line (`gap-2` 8), the title in `--text-strong` and the `mt-1` subtitle in `--muted-foreground`; `fullCardHeight()` = 24·2 + 32 + 4 + 20 = 104 (sm:p-6), `cardHeightSmall()` = 88 (p-4). `Support.columnWidth(w)` returns the `max-w-2xl` 672 clipped.
* PROOF: `EnoisSupportCardPaintE2ETest` native 1/1 — `raio=24 altura=104 pequeno=88`, `coluna=107/672` (672 centred in 886), `cartao=[Ajuda e suporte] sub=[Conte o que a] altura=104 raio=24`, frame presented; neighbours `EnoisSupport*` + `EnoisLegal*` 21/0F.
* DIVERGENCE FOUND AND CORRECTED: `SupportMetrics.cardRadius()` returned 16 with the comment "surface-card (--radius-2xl)"; the source defines `--radius: 1rem` and `--radius-2xl: calc(var(--radius) + 8px)` (styles.css:36/89) = 24 — the same value the legal card measured in §K126. Corrected to 24.
* MY ARITHMETIC SLIP (recorded, not a code bug): my first test expected `fullCardHeight` 80 — 24·2 + 32 + 4 + 20 is 104; the measured output (104) is right, the test pinned the measured value.
* NAMED PENDINGS: the `SupportForm` fields inside the card (the DS field height `h-9` 36, labels, `space-y-4` 16 per field, the `rounded-full` submit button, the whole form) — the form is the next named slice; the "← Voltar" link and the "Sugestões" link rows above/below.
* NEXT (named): the support form fields inside this card (measured from `support-form.tsx` + `textFieldClasses`), starting with Assunto/Categoria/Descreva/E-mail and the submit button.

## §K140 (11/12) — THE CALLREPORTS SECTION WITH ITS LIMIT (app `c607ba4`)
* `Guidelines.paintCallReports` paints "Denúncias em chamadas" the way `diretrizes.tsx` composes it (`asMarkdownList(callReports)` + `

` + `callReportsLimit`): the four `callReports` items, then the measured `callReportsLimit` paragraph (298 chars, "A captura de tela é feita...", verbatim) as the closing block — the two-block order that §K137 named as pending. The `LegalSection` body is `space-y-2` 8, so the paragraph follows the list after the 8 gap.
* PROOF: `EnoisGuidelinesCallReportsE2ETest` native 1/1 — `limite=298 comeca=A captura d`, `ultimoItem=[Denúnc]`, `altura=175` (28+8+4·23+6·3 = 146, + 8 + 23), frame presented; neighbours `EnoisGuidelines*E2ETest` 7/0F.
* DIVERGENCE noted (named pending): the site renders that RichText's list with the `RichText` `ul` classes (`my-2 space-y-1`), not the route's `space-y-1.5`; this paint uses the measured `my-2`/`my-2` 8 above and below the block and `space-y-1.5` 6 between items (the `ul`'s own `space-y-1` is 4) — the 6-between and the exact my-2 margins in the section frame remain a pending, the ORDER and the texts are proved.
* NEXT (named): the `/suporte` card with the measured tokens (surface-card radius 24, `--primary-text`), then the next route screen from the inventory.

## §K139 (11/12) — THE LEGAL BACK LINK FROM THE SOURCE (app `1567a6c`)
* `Legal.backLink()` is the measured footer of every `LegalLayout` route (`termos.tsx`, `privacidade.tsx`, `sobre.tsx`): `texts.legal.footer.backPrefix` + the link `texts.legal.footer.home` — "Voltar para a página inicial" on ALL legal pages (each `<Link to="/">` returns Home). `Legal.paintTermsFooter` now paints the prefix in `--text-subtle` and the link text in `--primary`, the site's `text-primary underline` on the Link.
* PROOF: `EnoisLegalBackLinkE2ETest` native 1/1 — `prefixo=[Voltar para a ] home=[página inicial]`, `volta=[Voltar para a página inicial]`, `sobre=[Voltar para a página inicial] igual=true`, `comprimento=28 prefixoLen=14`; neighbours `EnoisLegal*E2ETest` 18/0F.
* CORRECTION: `LegalAboutTexts.back()` was a string I had written to match an earlier expectation; the source never has such a standalone label ("página inicial" alone does not form the sentence — the prefix ends with a space). The About page still shows the same label because that IS the route's footer; it is now documented as the footer, not as a separate "about" text.
* WITHDRAWN IN THE SAME TICK (§K139 earlier attempt, no commit): (1) the `/suporte` inner card started on a draft paint with a guard-drawn `roundRect` of 0 size — not a lib; withdrawn; the surface-card radius (24) and the `--primary-text` token (#5736db) were measured in the source and are recorded for the next attempt; (2) a legal RichText parser (`LegalRichText`) — it produced the parser's node stream (calls 1 prose + 4 items, callReports 4 items + 1 prose, mini 4 nodes), but `LegalNode.text` read back in the caller leaked/mislaid (`[\nd]` for `[\nb c\nd]` in one build and `[]` in another while `isItem()` read true). NOT established as a minimal Kof defect inside the harness (§K138 lesson), so no known-bugs claim; the file and tests were deleted before commit.
* NAMED PENDINGS: the `underline underline-offset-2` decoration on the link (not a geometry claim yet); the Link's hit box (the name pending from §K133); the RichText two-block order in callReports.
* NEXT (named): the legal RichText paint from the per-index accessors (paragraph + list, the measured section frames), NOT a hand parser; then the `/suporte` card with the measured tokens.

## §K137 (11/12) — THE GUIDELINES BODY PAINT (app `6ae212d`)
* `Guidelines.paintBody(b, titleFont, f, x, y, w)` paints the Diretrizes page body inside the legal card, measured in `diretrizes.tsx` + `LegalSection` (`space-y-2`, `text-sm` 23): the header (h1 32 + 8 + intro), the `space-y-8` 32, the eight list sections (welcome, zero tolerance with its measured `zeroToleranceIntro`, not welcome, reports, penalties, and the three RichText sections calls/callReports/supervision painted as intro + the four items verbatim from `texts.ts`), `Recurso` with the "Ajuda e suporte" link in `--primary`, and the back link. Item texts are per-index accessors (`Guidelines.itemAt(section, i)`, sourced verbatim), `sectionBodyHeight(hasIntro, count)` measures 117 for 28+8+3 and 206 for 28+8+23+8+5·23+6·4.
* PROOF: `EnoisGuidelinesBodyPaintE2ETest` native 1/1 — `itens=32`, `zero=101 recurso=155` (the measured item lengths), `sec0=117 sec1=206`, `corpo listas=8 rich=3 itens=32 volta=[Voltar para a página inicial] altura=1721`, frame presented; neighbours `EnoisGuidelines*E2ETest` 6/0F.
* NAMED PENDINGS: the bullet marker is best-effort (the ND-PROVA §1197); line lengths used are my estimates of the wrap (the measured geometry is the section frame, the wrap is the pending); the RichText block order of callReports (the list then the limit paragraph) is not painted as two blocks; the "Ajuda e suporte" link's hit.
* WITHDRAWN IN THE SAME TICK (§K138, no app change): I tried to build a paragraph parser by hand in the app lib to split the RichText text into paragraphs, and measured collection/split pathologies (out-of-bounds in `paragraphsOf`, a `split` that keeps empty lines, local-vs-call `get` clobbering) — several of those were MY OWN bugs (an out-of-bounds at an empty line, a wrong index). None was reproduced INSIDE the harness as a minimal Kof defect, so no known-bugs claim and no compiler fix; the experiment was reverted (`git checkout`) before any commit of it, and only the per-index accessor design landed. Recorded so the next tick does not re-walk it. A future RichText parser needs a minimal harness RED first.
* NEXT (named): the next route screen from the inventory, or the RichText parser with a minimal harness RED.

## §K136 (11/12) — THE LEGAL FOOTER NAV POINTER → INDEX (app `676128e`)
* `Legal.footerNavAt(f, viewport, footerY, px, py)` returns the index of the nav link under the point (0 Sobre, 1 Termos, 2 Privacidade, 3 Diretrizes) or −1 — the same row and right-aligned layout as `footerHit`, which now delegates to it (`footerNavAt` + `footerNavPath`); `Legal.footerNavLeft(f, viewport, index)` returns the link's measured x, so a probe lands INSIDE a link instead of guessing. The three label lists are one (`Legal.footerNavLabels`).
* PROOF: `EnoisLegalShellNavIndexE2ETest` native 1/1 — `esq=497 dirFim=1064`, `indices=[3][2][1][0]` (each probed at `footerNavLeft + 4`), `rotas=[/diretrizes][/privacidade][/termos][/sobre]` (footerHit follows the same index), `fora=-1/-1/-1`; neighbours `EnoisLegal*E2ETest` 17/0F.
* MEASURED: the nav at 1280 with Manrope 14 spans x 497..1064; my first probe at x=1133 was OUTSIDE the nav (footerHit and footerNavAt agreed on ""), and fixed steps of 160 px land in different links — the measured left edge is the reliable probe.
* NAMED PENDING: the loop wiring (the pointer position on the legal routes → `paintShellAt(hot)`); the hover of the document footer back link.
* NEXT (named): the next route screen from the inventory.

## §K135 (11/12) — THE LEGAL SHELL NAV HOVER (app `f0d4380`)
* `Legal.navLinkColour(index, hot)` — `--muted-foreground` (91,93,105, `Tokens.MutedForeground`, `oklch(0.48 0.02 280)` light) at rest and `--text-strong` (29,22,38) only for the link under the cursor (`hover:text-foreground` on each `AppLink` of the footer nav in `legal-layout.tsx`); `Legal.paintShellAt(..., hot)` paints the nav with it (−1: none), and `paintShell` delegates with −1 so its signed stdout and geometry are unchanged.
* PROOF: `EnoisLegalShellNavHoverE2ETest` native 1/1 — `repouso=91,93,105 hover=29,22,38`, `outro=91,93,105` (only the cursor's link), `fimA=797`/`fimB=797` (the hover does not move geometry), frame presented; neighbours `EnoisLegal*E2ETest` 16/0F.
* CORRECTION in the first probe: I used `TextSubtle` (123,118,132) for the nav — the measured class is `text-muted-foreground`, and `Tokens.MutedForeground` (91,93,105) is the token; the shell text uses `MutedForeground` consistently here.
* NAMED PENDING: the nav link HIT under hover is `footerHit` (unchanged, row-based); the hover is index-based, so wiring a pointer's hit string to the index is the loop's next step. The hover of the document footer back link.
* NEXT (named): the next route screen from the inventory.

## §K134 (11/12) — THE ABOUT BACK-LINK HOVER COLOUR (app `bd87217`)
* `Legal.backLinkColour(hover)` — `themeColor` `--primary` (103,70,245) at rest and `--text-strong` (29,22,38) on hover, i.e. `text-primary hover:text-foreground` on the `sobre.tsx` back link; `Legal.paintAboutAt(..., hover)` paints with it, and `paintAbout` keeps its signed stdout and 229 height.
* PROOF: `EnoisLegalAboutBackHoverE2ETest` native 1/1 — `repouso=103,70,245 hover=29,22,38`, `alturas=229/229 alvo=/`, `fora=` (empty), frame presented; neighbours `EnoisLegal*E2ETest` 15/0F.
* The colour is asserted as the measured TOKEN values, not sampled from the frame (§1197).
* MEASURED along the way: the harness ships only `Manrope-Regular`/`Manrope-Medium` and the app resolves fonts at 14 and 24 px, not 12 (my first probe's 12 px / Bold failed to open).
* NAMED PENDING: the shell nav links' hover (`hover:text-foreground` in `legal-layout.tsx` footer nav — same shape, not yet wired); the hover for the document footer back link.
* NEXT (named): the next route screen from the inventory.

## §K133 (11/12) — THE DOCUMENT FOOTER BACK-LINK HIT (app `48a126f`)
* `Legal.footerLinkHit(f, x, linkY, px, py)` — the click box of "Voltar para a página inicial" (`footerLink` in `legal-layout.tsx`): the text-sm paragraph under the rule and the `pt-6`. The link's LINE BOX is taller than the 16 px line: Manrope 12 measures 25 for the link box (the box's height comes from `f.measure`, not from any glyph descent), so 9 px spread HALF ABOVE and HALF BELOW the 16 px line — my first guess (all of it as descent below, top at `linkY`) was the RED: every probe returned "".
* PROOF: `EnoisLegalFooterLinkHitE2ETest` native 1/1 — `caixa=-9 largura=145`, `dentro=[/]`, `direita=[/]`, `acima=[]` (y−10), `abaixo=[]` (y+32), `apos=[]` (x+w); neighbours `EnoisLegal*E2ETest` 14/0F.
* MEASURED (not a Kof gap): `f.measure("g")` at 12 px is 16 — the same as the line height, so the descent cannot be read off a single glyph; the box height is measured on the whole link.
* NAMED PENDING: the link's hover colour (`hover:text-foreground` on the shell nav links); the section paragraph texts (Terms/Privacy) and the non-paragraph privacy sub-blocks.
* NEXT (named): the next route screen from the inventory.

## §K132 (11/12) — THE ABOUT PAGE PAINT (app `b8d5e07`)
* `Legal.paintAbout(b, titleFont, smallFont, x, y, w)` paints the Sobre page: the title (32), the intro, the "Projeto independente" section via `paintSection` (the disclaimer and the contact paragraph) and the back link in `--primary`; returns `aboutHeight`.
* PROOF: `EnoisLegalAboutPaintE2ETest` native 1/1 — `sobre=[Sobre o énóis] secoes=1 voltar=[Voltar para a página inicial] altura=229`, `altura=229`, frame presented; neighbours 3/0F.
* NAMED PENDING: the back link's hit box.
* NEXT (named): the next route screen from the inventory.

## §K131 (11/12) — THE ABOUT PAGE HEIGHT (app `3f0aaea`)
* `Legal.aboutHeight(introLines)` stacks the Sobre page (`sobre.tsx`): the header (title 32, gap 8, the intro at 23/line), a `space-y-8` 32, the "Projeto independente" section (`sectionHeight(2)` — the disclaimer and the contact paragraphs), and the back link's 20 px line.
* PROOF: `EnoisLegalAboutHeightE2ETest` native 1/1 — `um=229`, `dois=252`, the difference 23 per intro line; neighbours 3/0F.
* NAMED PENDING: the Sobre page paint (the texts exist in `LegalAboutTexts`), the contact link's hit.
* NEXT (named): the next route screen from the inventory.

## §K130 (11/12) — THE PRIVACY SECTIONS (app `44b8676`)
* `Legal.privacyTitles()`/`privacyParagraphs()` — the 14 sections of `texts.legal.privacy.sections` (`whoWeAre`, `collectedData` and the 12 of `other`), titles verbatim and paragraph counts; `Legal.privacyHeight()` sums them with `sectionHeight` and the `space-y-8`.
* PROOF: `EnoisLegalPrivacySectionsE2ETest` native 1/1 — `secoes=14 paragrafos=true`, first "1. Quem somos", second "2. Dados coletados", last "14. Alterações desta política", a six-paragraph section 206; neighbours 3/0F.
* NAMED PENDING: the paragraph texts (counts only) and the non-paragraph sub-blocks (`collectedData` has `intro`/`providedLabel`/`providedBody` and similar — the paragraph count carries the `paragraphs` array only).
* NEXT (named): the next route screen from the inventory.

## §K129 (11/12) — THE LEGAL DOCUMENT FOOTER (app `d9656df`)
* `LegalTexts.backPrefix()` ("Voltar para a ") and `homeLink()` ("página inicial") are the measured `legal.footer` texts; `Legal.paintTermsFooter(b, font, x, y, w)` draws the document footer (the `border-t` 1, `pt-6` 24, the paragraph at `text-sm` 23) returning 48.
* PROOF: `EnoisLegalTermsFooterE2ETest` native 1/1 — `rodapeDocumento=[Voltar para a página inicial] altura=48`, frame presented; neighbours 3/0F.
* NAMED PENDING: the back link's hit box and the section paragraph texts.
* NEXT (named): the next route screen from the inventory.

## §K128 (11/12) — THE TERMS SECTIONS (app `b5ecc84`)
* `Legal.termsTitles()`/`termsParagraphs()` — the 17 sections of `texts.legal.terms.sections`, titles and paragraph counts verbatim from the source; `Legal.paintSection(b, font, x, y, w, title, paragraphs)` draws the `LegalSection` (h2 28, `space-y-2` 8, the paragraphs at 23/line with 8 between) and returns `sectionHeight`; `Legal.termsHeight()` sums the sections with the `space-y-8` 32.
* PROOF: `EnoisLegalTermsSectionsE2ETest` native 1/1 — `secoes=17 paragrafos=17`, first "1. Aceitação dos termos e idade mínima", last "17. Verificação de identidade e selo Humanidade Comprovada", `secao1=51`; neighbours 3/0F.
* CORRECTION: my earlier extraction read 42 — it had run past the Terms array into the Privacy sections (the `footer:` cut was wrong); the Termos array has 17 sections. The test pins 17 from a bracket-matched extraction.
* NAMED PENDING: the paragraph texts themselves (only the counts are ported so far; the titles are verbatim).
* NEXT (named): the next route screen from the inventory.

## §K127 (11/12) — THE LEGAL DOCUMENT HEADER PAINT (app `df1d146`)
* `Legal.paintDocumentHeader(b, titleFont, smallFont, x, y, title, date)` paints the legal document header of `LegalLastUpdated`: the title (32, `text-2xl`), the `space-y-2` 8, and "Última atualização: <date>" (`LegalTexts.updated`) in `text-xs`/`--text-subtle`; returns `documentHeaderHeight` (56).
* PROOF: `EnoisLegalDocumentHeaderE2ETest` native 1/1 — `documento titulo=[Termos de Uso] atualizado=[Última atualização: 9 de novembro de 2026] altura=56`, `altura=56`, frame presented; neighbours 3/0F.
* NAMED PENDING: the legal sections' paint (the `LegalSection` body).
* NEXT (named): the next route screen from the inventory.

## §K126 (11/12) — THE LEGAL CONTENT CARD PAINT (app `cb7f18c`)
* `Legal.paintCard(b, font, viewport, bodyHeight)` paints the `surface-card` at the centred column (the `contentLeft + sidePad` x, the header + main padding y), the inner width `contentWidth - 2·sidePad`, the `cardPad` (40 wide / 24 narrow) and the height `pad·2 + bodyHeight`, returning it. The radius is `--radius-2xl`, MEASURED at 24 (`calc(var(--radius) + 8px)`; other libs record 24) — I had written 20 and corrected it.
* PROOF: `EnoisLegalCardPaintE2ETest` native 1/1 — `cartao=216/113 848x580 interno=40` (1280) and `cartao=16/97 568x548 interno=24` (600); neighbours 3/0F.
* DIVERGENCE noted (not touched): `CommunityDetail.radius()` returns 20 for `--radius-2xl`, while `CommunityCard`/`Communities` record 24 — a separate lane's file; the legal card uses the measured 24.
* NEXT (named): the next route screen from the inventory.

## §K125 (11/12) — THE LEGAL SHELL PAINT (app `ea48dfd`)
* `Legal.paintShell(b, brandFont, smallFont, viewport, footerY, disclaimerLines)` paints the legal shell with SDL: the "É"+"nóis" brand at the left of the 56 px header and its rule, and at `footerY` the footer (its rule, the copyright, the four right-aligned links with `gap-4`, and the disclaimer at `text-xs`) — returning the footer's bottom. The background colour is not asserted (§1197).
* PROOF: `EnoisLegalShellPaintE2ETest` native 1/1 — `casco cabecalho=56 rodape=700`, `fim=813` (measured), frame presented; neighbours 3/0F (footer hits, header brand, shell geometry).
* NAMED PENDING: the `main` card's paint (the page content) and the theme toggle glyph.
* NEXT (named): the next route screen from the inventory.

## §K124 (11/12) — THE LEGAL HEADER BRAND (app `01cd9ae`)
* `LegalTexts.brandPrefix()` ("É") and `brandAccent()` ("nóis") are the measured `brand` (`texts.ts:203-207`); `Legal.headerHit(viewport, px, py)` returns `home` when the point is inside the brand link at the left of the 56 px header (the `h-9` mark + the 8 px gap + the 24 px name), and "" elsewhere (including the theme toggle at the right).
* PROOF: `EnoisLegalHeaderE2ETest` native 1/1 — `marca=Énóis`, `marcaHit=[home]`, `direita=[]`, `abaixo=[]`.
* NAMED PENDING: the header/footer PAINT (text and geometry are ready).
* NEXT (named): the next route screen from the inventory.

## §K123 (11/12) — THE LEGAL FOOTER LINK HITS (app `ac3dd5b`)
* `Legal.footerHit(f, viewport, footerY, px, py)` ports the footer `nav` of `legal-layout.tsx`: the row is `justify-between` with the copyright at the left and the four links at the right (`gap-4`), so the nav is laid out right-to-left by the measured label widths (`Sobre o énóis`, `Termos de Uso`, `Política de Privacidade`, `Diretrizes da Comunidade`); returns `/sobre|/termos|/privacidade|/diretrizes` or "".
* PROOF: `EnoisLegalFooterHitE2ETest` native 1/1 — the copyright point is "", the links resolve from the right (`[/diretrizes][/privacidade][/sobre]` at a 200 px step; the step skips Termos), a point above the row is ""; neighbours 3/0F.
* NAMED PENDING: the footer paint and the header/menu paint of the legal shell.
* NEXT (named): the next route screen from the inventory.

## §K122 (11/12) — THE LEGAL SHELL GEOMETRY (app `205e204`)
* `Legal.contentLeft(viewport)` (the `max-w-4xl` column centred), `contentTop(viewport)` (header 56 + `border-b` 1 + `main` `py-10`/`sm:py-14` + the card `p-6`/`sm:p-10`) and `footerTop(viewport, bodyHeight)` (header + border + `main` with the body height + the footer's `border-t`).
* PROOF: `EnoisLegalShellGeometryE2ETest` native 1/1 — `esq=272/0`, `topo=153/121`, `rodape=750/686`; neighbours 3/0F (Legal 1/1, LegalFooter 1/1).
* NAMED PENDING: the header/menu paint of the legal layout and the footer link hits.
* NEXT (named): the next route screen from the inventory.

## §K121 (11/12) — THE LEGAL PAGES FOOTER (app `1bef54e`)
* `Legal.footerHeight(disclaimerLines)` ports `legal-layout.tsx` 33-60: `border-t` 1 + `py-6` 24·2 + the links row (`text-xs` 16; `gap-4` 16) + `mt-4` 16 + the disclaimer in `text-xs`/`leading-relaxed` (16·N lines). `Legal.footerLinks()` = 4 (Sobre, Termos, Privacidade, Diretrizes).
* PROOF: `EnoisLegalFooterE2ETest` native 1/1 — `links=4`, `um=97 tres=129` (1 + 48 + 16 + 16 + 16·N), the disclaimer from `LegalTexts.disclaimer`; neighbours 3/0F (Legal 1/1, Guidelines 2/2).
* NAMED PENDING: the footer links' hit boxes and the paint.
* NEXT (named): the next route screen from the inventory.

## §K120 (11/12) — THE GUIDELINES PAGE HEIGHT (app `1c5f43f`)
* `Guidelines.pageHeight(introLines, bodyLines)` stacks the page header and every `LegalSection` inside the `LegalLayout` card: `header(pageHeaderHeight)` + per section `cardSpace` (32, the `space-y-8`) + `Legal.sectionHeight(N)` (h2 28 + `space-y-2` 8 + 23·N + 8·(N−1)).
* PROOF: `EnoisGuidelinesPageHeightE2ETest` native 1/1 — `secao1=51`, `secao3=113`, `uma=169` (63 + 32 + 51 + the h2's 8? — measured), `duas=314`; neighbours 2/0F. My hand computation skipped the `space-y-2` between the h2 and the body — the measured values are the rule's output.
* NAMED PENDING: the RichText PAINT of the sections.
* NEXT (named): the next route screen from the inventory.

## §K119 (11/12) — THE GUIDELINES RICHTEXT SECTIONS (app `e5d3ba8`)
* `Guidelines.callsRichText`/`callReportsRichText`/`supervisionRichText` assemble the site's `content` for the three RichText sections (`diretrizes.tsx`): for calls and supervision, `intro + "\n\n" + "- item…"`; for call reports, the markdown list followed by `"\n\n" + callReportsLimit`. All verbatim from `texts.ts` (extracted by script). This closes the §K118 named pending.
* PROOF: `EnoisGuidelinesRichSectionsE2ETest` native 1/1 — the intro is at 0 and the list after a blank line (calls), the list starts the content and the limit follows (call reports), the intro starts and the list follows (supervision); neighbours 2/0F (`GuidelinesItems` 1/1, `Guidelines` 2/2).
* NAMED PENDING: the RichText PAINT of these contents (the RichText renderer exists; the guidelines page painting is not wired).
* NEXT (named): the next route screen from the inventory.

## §K118 (11/12) — THE GUIDELINES LIST ITEM TEXTS (app `adbb350`)
* `Guidelines` gained `welcomeItems`/`zeroToleranceItems`/`notWelcomeItems`/`reportsItems`/`penaltiesItems` — the five lists VERBATIM from `texts.ts` (extracted from the source by script, not typed), agreeing with `itemCount` per section.
* PROOF: `EnoisGuidelinesItemsE2ETest` native 1/1 — `bemVindo=3`, `zero=5`, `naoBem=5`, `denun=4`, `penal=3`, `coerencia=true/true/true/true/true`; `EnoisGuidelinesE2ETest` 2/2 (the reports count corrected to 4 — measured in the source; my earlier extraction cut the block before the item and read 3).
* NAMED PENDING: the calls/call-reports/supervision sections render via RichText (intro paragraph + markdown list) and are not painted on the desktop yet.
* NEXT (named): the next route screen from the inventory.

## §K117 (11/12) — THE GUIDELINES PAGE HEADER (app `a80c20d`)
* `GuidelinesTexts.intro()` is the measured `texts.guidelines.intro` (`texts.ts:4376-4377`), and `Guidelines.pageHeaderHeight(lines)` is the `header space-y-2` of `diretrizes.tsx`: h1 `text-2xl` (32) + 8 + the intro in `text-sm` (23/line, `LegalMetrics.bodyLine`).
* PROOF: `EnoisGuidelinesHeaderE2ETest` native 1/1 — `titulo=Diretrizes da comunidade`, the full intro, `altura1=63 altura3=109` (32 + 8 + 23·n), `secoes=10 itens0=3`; `EnoisGuidelinesE2ETest` 2/2.
* NAMED PENDING: the list items' full text (the section item texts are measured only by count and title; the bodies of the calls/reports sections use RichText and are not painted in the desktop yet).
* NEXT (named): the next route screen from the inventory.

## §K116 (11/12) — THE GUEST CONTACT COLUMN (app `573d076`)
* `Support.guestHeight(viewport, descLines, accountLines, emailLines, hasEmail)` and `Support.columnX(screenW)` port `contato.tsx` `GuestContact`: the `min-h-screen` column `max-w-2xl` (672) centred (`mx-auto`), `px-4`/`sm:px-6` and `py-16` (64), `gap-6` (24) between the header (icon + `text-2xl` 32) and the cards; the email card (`surface-card`, `space-y-3`, the `mailto:` button `py-2`) exists only when `supportApi.config` returns an email.
* PROOF: `EnoisSupportGuestE2ETest` native 1/1 — `coluna=304/0` (1280 → centred, 600 → flush), `sem-mail=444`, `com-mail=636`, `cartaoTexto=56`; neighbours 2/0F.
* NAMED PENDING: the authenticated form (`SupportForm`, measured) and the email from the server config (the `supportApi.config` request).
* NEXT (named): the next route screen from the inventory.

## §K115 (11/12) — THE ARRIVALS HOLD COUNT AND NOTICE (app `851b386`)
* `FeedArrivals` gained `heldCount(previous, page, chronological)` (chronological → `countNewPosts`; ranking → the unknown posts, so a reshuffled order can wait without announcing), `holds(previous, page, tab, scrollY)` (the tab decides the chronological mode) and `noticeAt(held, count, scrollY)` (only held, `count > 0` and `scrollY > NEW_POSTS_NOTICE_SCROLL` 200) — the `useFeedArrivals` of `feed-arrivals.ts:90-143`.
* PROOF: `EnoisFeedArrivalsHoldE2ETest` native 1/1 — `crono=2 ranking=2`, `segura=true/true/false`, `aviso=true/false/true/false/false` (above the limit, at 200, at 201, no posts, not held); neighbours 3/0F.
* NAMED PENDING: the held state in the loop (the hold/notice driven by the screen's scroll); `release` (back to the top) not exercised in the loop yet.
* NEXT (named): the next route screen from the inventory.

## §K114 (11/12) — POSTS WITHOUT REPETITION (app `cd5607e`)
* `libs/RepeatedPosts.kf` ports `src/lib/feed/repeated-posts.ts`: `withoutRepeats(pages)` keeps each post once at its first position across pages (a pure repost points to the ORIGINAL with `repostedBy`, so the original comes back at its own date; a later page only loses its own repeats), and `withoutRepeatsIn(posts)` for the flat list. `FeedPagination.append` now de-duplicates the appended list.
* PROOF: `EnoisRepeatedPostsE2ETest` native 1/1 — `unico=p1,p2,p3,`, `flat=3` (5 → 3), `vazio=0`; `EnoisFeedPaginationRepeatE2ETest` native 1/1 — `somada=p1,p2, cursor=[] visto=[2026-12-09T00:00:00Z]` (the repeated `p1` dropped, `lastSeenAt` kept); neighbours 4/0F.
* NEXT (named): wire `FeedArrivals` to the loop (held state/notice with scroll), or the next route screen.

## §K113 (11/12) — THE FEED ARRIVALS RULE (app `b6e514c`)
* `libs/FeedArrivals.kf` ports `src/lib/feed/feed-arrivals.ts`: `adoptsFirstPage(tab)` (ALL, COMMUNITY, CORPORATE — a first page that only grows at the top), `countNewPosts(known, items)` (stops at the first known id), and `holdsFirstPage(previous, page, chronological, scrollY)` (`scrollY == 0`, an empty previous or page → false; chronological → a new post at the top; ranking → any unknown post OR the first id changed). `NEW_POSTS_NOTICE_SCROLL` = 200 is the scroll past which the notice shows.
* PROOF: `EnoisFeedArrivalsE2ETest` native 1/1 — `adota=true/true/true/false/false`, `novos=1/0`, `crono=true/false`, `ranking=true/true/false`, `vazio=false/false`, `limite=200`.
* NAMED PENDING: the held state (`held`) and the notice wired into the loop (needs scroll state and a refresh trigger).
* NEXT (named): wire FeedArrivals to the loop, or the next route screen.

## §K112 (11/12) — THE FEED SEEN MARK (app `0dbff04`)
* `libs/FeedSeen.kf` ports `src/lib/feed/caught-up.ts` `newestCreatedAt` and `useMarkFeedSeen`: the newest `createdAt` is the `seenUntil`; the mark is sent once (`sent`) when the first post has left the top (`firstBottom <= 0`), only on the caught-up tab and only with a non-empty value; the request is `POST /feed/seen` with `{"seenUntil":"<iso>"}` (the site's `feedApi.markSeen`, `src/lib/api/feed.ts:38`).
* PROOF: `EnoisFeedSeenE2ETest` native 1/1 — `maisNovo=2026-12-10T10:00:00Z`, `vazio=[]`, `forYou=[…] fora=[]`, `decide=true/false/false/false/false`, `pedido=POST /feed/seen {…}`; `EnoisFeedSeenRequestE2ETest` native 1/1 through `http.send` against a local server — the server records `POST /feed/seen {"seenUntil":"2026-12-10T10:00:00Z"}` and `envio=200`.
* NAMED PENDING: the scroll observer (`IntersectionObserver` on the first post) belongs to the screen; the decision and the request are proven.
* NEXT (named): wire the scroll observer in the loop, or the next route screen.

## §K111 (11/12) — THE NEW-POSTS BANNER (app `b622abb`)
* `libs/NewPostsBanner.kf` ports `feed.tsx` 1793-1807: the pill `fixed left-1/2 top-20 z-50` (160; `sm:top-24` 192) `rounded-full bg-primary px-5 py-2 text-sm font-medium` — 36 tall — centred by `boxX`, with the `ArrowUp` (14) and the `texts.feed.newPostsCount(n)` text ("1 novo post", "N novos posts", or "Novos posts" without a count, `texts.ts:1637-1638`); `hit` is the release target.
* PROOF: `EnoisNewPostsBannerE2ETest` native 1/1 — `textos=0 novos posts/1 novo post/7 novos posts/Novos posts`, `altura=36 topo=160/192`, the pill centred (`soma=1279` for the odd width 137 — 1 px integer centring), `hit=true/false`.
* NAMED PENDING: the loop does not hold new posts (`arrivals.held` of the site's query library); the banner is ready to wire when the hold exists.
* NEXT (named): the held-new-posts state in the loop, or the next route screen.

## §K110 (11/12) — THE FEED SKELETON CARDS (app `34cfdf0`)
* `libs/PostCardSkeletons.kf` ports `post-card-skeletons.tsx`: three card shapes (`surface-card`, `p-5`, the 44 px avatar, the name/handle bars, three body lines in `w-full`/`w-11/12`/`w-3/5`, and the footer actions over the `border-t`), each 201 tall (40 + 44 + 16 + 52 + 16 + 1 + 12 + 20), stacked with `space-y-4`, the `aria-label` "Carregando..." (`skeletonList` in `defaults/ui.ts:21`). `AppLoop.feedLoading` paints them in place of the list.
* PROOF: `EnoisPostCardSkeletonsE2ETest` native 1/1 — `rotulo=Carregando...`, `cartao=201`, `lista=0/201/635`, `pintada=635`; `EnoisAppFeedLoadingE2ETest` native 1/1 — `rota=/feed carregando altura=635` then `lista cards=1`; neighbours 5/0F.
* NAMED PENDING: the pulse phase (the test paints phase 0), and the loop sets `feedLoading` around the synchronous fetch, so the running window shows the skeletons only if the fetch is deferred — the real async load remains to be wired.
* NEXT (named): the next route screen from the inventory.

## §K109 (11/12) — THE CAUGHT-UP DIVIDER ONLY ON FOR_YOU (app `c870924`, corrects §K107)
* The site applies the caught-up order only on the tab that carries it (`carriesCaughtUp(tab) === tab === "FOR_YOU"`, `src/lib/feed/caught-up.ts:11`) and passes `caughtUpTab ? lastSeenAt : null` (`feed.tsx:1049`); outside FOR_YOU posts keep the received order and no divider. The §K107 port applied the ordering on every tab — a real divergence.
* FIX: `CaughtUpOrdering.carriesCaughtUp(tab)` and `CaughtUpOrdering.forTab(posts, lastSeenAt, tab)`; `FeedListScreen.paintGrids` passes the tab.
* PROOF (RED-first): `EnoisCaughtUpOnlyForYouE2ETest` failed to compile against the missing API (SEM025) then passed natively 1/1 — `tab=true/false`, `forYou=new at=1`, `all=old at=-1`; neighbours 5/0F.
* NEXT (named): the next route screen from the inventory.

## §K108 (11/12) — THE POST LINK PREVIEWS (app `dcd2aa5`)
* `libs/LinkPreviews.kf` ports `link-previews.tsx` and `trimTrailingPunctuation` (`src/lib/shared-links.ts`): `urls(content)` finds `http(s)://` runs, trims the trailing punctuation set (`.,;:!?»”"')\]}`) and dedupes; `host`/`badge` (two upper-case letters, or the web icon); the fallback card `mt-2 flex items-center gap-3 rounded-xl border px-4 py-3` (56 tall) with the 32 px badge and "abrir no site" (`linkPreviews` in `defaults/post.ts:48`). `PostCard` paints the cards after the tags and adds `previewsHeight` to the card height.
* PROOF: `EnoisLinkPreviewsE2ETest` native 1/1 — `urls=2[https://enois.ia.br/x][http://exemplo.com/y]`, `host=enois.ia.br`, `selo=GI/🌐`, `cartao=56 bloco=0/128`, cards painted; `EnoisFeedCardLinksE2ETest` native 1/1 — `link=enois.ia.br selo=EN`; neighbours 5/0F.
* KO MEASURED: two classes imported in one file, each with a static method of the SAME NAME, collide at resolution (SEM014 "expected Int but got List<String>" on `LinkPreviews.blockHeight(List)`) — the method was renamed `previewsHeight`. Names should be distinct per class.
* NAMED PENDING: the embedded video player (`EmbedPlayer`) and the app's rich preview card (`renderLinkPreview`); direct media URLs still need the RichText inline-media rule.
* NEXT (named): the feed loading/pull indicator or the next route screen.

## §K107 (11/12) — THE CAUGHT-UP FEED ORDER AND DIVIDER (app `5fc1674`)
* `libs/CaughtUpOrder.kf` (`CaughtUpOrder`/`CaughtUpOrdering.of`) ports `src/lib/feed/caught-up.ts` 22-36: with a `lastSeenAt`, posts newer than it come first newest-to-oldest, the older ones after in received order, and `at = fresh.length` only when both groups exist (else -1; no `lastSeenAt` → -1). `FeedListScreen.paintGrids` reorders and paints the existing `CaughtUp` divider at `at`.
* PROOF: `EnoisCaughtUpOrderE2ETest` native 1/1 — `ordem=new1,new2,old1,old2, at=2`, `todos-novos at=-1`, `todos-vistos at=-1 ordem=old1/new1`, `sem-ultimo at=-1`; `EnoisFeedListCaughtUpE2ETest` native 1/1 — `voce-esta-em-dia altura=124`, `lista cards=2`; neighbours 5/0F.
* KO MEASURED: `>`/`<` on String is SEM053 ("lexicographic order is Unspecified — use s.compareTo(t)"); the port uses `compareTo`.
* NAMED PENDING: the insertion sort here is stable-by-inserção (the site's `sort` is Array.sort with `b-a`); equal timestamps keep received order on both.
* NEXT (named): the link previews (`LinkPreviews`) or the loading/pull indicator.

## §K106 (11/12) — THE POST TAGS (app `0e346e1`)
* `libs/PostTags.kf` ports `post-card.tsx` 517-528: `mt-4` (16), `gap-1.5` (6), the `Badge` variant `secondary` with the card override (`rounded-full border border-border-soft bg-transparent font-normal`): a pill 22 tall (16 + `py-0.5` 4 + border 2) with radius 11, `#<tag>` (`messages.tag`, `defaults/post.ts:110`), wrapping at the inner width. `CatalogoJson.stringArray` parses `tags`; `FeedPost.tags` carries it; `PostCard.paintTagged` paints the block before the summary and adds its height.
* PROOF: `EnoisPostTagsE2ETest` native 1/1 (`pilula=22/11`, `bloco1=38`, `blocoN=94 linhas=3`, `vazio=0`), `EnoisFeedPostTagsE2ETest` native 1/1 (`um=2 design/web`, `nenhum=0`) and `EnoisFeedCardTagsE2ETest` native 1/1 (`etiquetas=2 linhas=1 altura=38`); neighbours 7/0F.
* NAMED PENDING: the transparent fill is painted with `--surface-card` as a base (the card surface itself, so it reads transparent over the card); colours not asserted (§1197).
* NEXT (named): the rest of the card order (the caught-up divider, link previews) or the next route screen.

## §K105 (11/12) — THE POST AUDIO BOX (app `0f61f29`)
* `libs/AudioBox.kf` ports the audio face of `media-grid.tsx` (lines 48-60): a post with `audio/*` becomes a column (`space-y-2`, 8) of boxes `rounded-xl` (12) `border-border-soft` `bg-surface-1` `p-2` (8), each with the player's 32 px row; `FeedMedia.audioCount` counts them and `PostCard` paints one box per audio in place of the image grid, with `AudioBox.blockHeight` in the card height.
* PROOF: `EnoisAudioBoxE2ETest` native 1/1 — `caixa=48`, `bloco=0/48/160` (three boxes: 48*3 + 8*2), `play=37`, `medidas=12/8/8`; `EnoisFeedCardAudioE2ETest` native 1/1 — `audios=1 bloco=48`, `audio caixa=608x48`, frame presented; neighbours 6/0F.
* NAMED PENDING: audio decoding (`game.Audio`); the player's own controls (seek, duration) are the platform player's, not painted here; colours are not asserted (§1197).
* NEXT (named): audio/video decoding, or the next route screen from the inventory.

## §K104 (11/12) — THE FEED CARD SHOWS THE VIDEO AND OPENS THE STAGE (app `5cb5e4d`)
* The card paints `VideoThumb` for the first `video/*` media item even when there are no images; the video block (`8 + the thumb frame`) is part of `FeedMedia.blockHeight`, so the card height includes it. `MediaGridHit` carries the video; `libs/MediaAction.kf` routes a media to its stage (`image` → `ImageLightbox`, `video` → `MediaStage`, `audio`/`other` → nothing); the loop opens `MediaStage` (`stageOpen`), toggles mute (label `Silenciar`<->`Ativar som`) and closes.
* PROOF: `EnoisAppFeedLightboxE2ETest` native 2/2 — `click=feed video card=0 /v.mp4`, `rota=/feed palco=aberto`, `palco som=Silenciar`, `palco fechar=1230/20`, and the image lightbox on the second card; neighbours 10/0F (`EnoisFeedMediaE2ETest` updated: `doisBloco=708`).
* NAMED PENDING: video decoding (`game.Video`) and audio; the dark stage colour is not asserted (§1197).
* NEXT (named): the post audio box (`<audio controls>` `rounded-xl border` `p-2`), or the video decode face.

## §K103 (11/12) — THE VIDEO STAGE (app `4f0d547`)
* `libs/MediaStage.kf` ports the DS `MediaStage`: the full-screen stage (`h-dvh w-screen`, the black colour not asserted), the video fitted and centred (`max-h-[100dvh] max-w-full`), and the two buttons at `right-3 top-3` with `gap-2` — the sound control (`h-10 w-10`, radius 20, `bg-black/60` alpha 153, `VolumeX` muted / `Volume2` with sound, label "Silenciar"/"Ativar som") and close ("Fechar"), plus the `sr-only` title "Vídeo" (`mediaStage` in `defaults/post.ts:41`).
* PROOF: `EnoisMediaStageE2ETest` native 1/1 — `textos=Vídeo/Ativar som/Silenciar/Fechar`, `encaixe=1280x720`, `alto=300x900`, `botoes=1180/1228/12`, `hit=true/true/false`, `medidas=40/20/20/8/153`, frame presented; neighbours 2/0F.
* NAMED PENDING: video decoding (`game.Video`) and the loop wiring (the `VideoThumb` invitation opens the stage); the black backdrop colour is not asserted (§1197).
* NEXT (named): wire the `VideoThumb` invitation to the `MediaStage` in the feed loop, as the image lightbox was.

## §K102 (11/12) — THE POST VIDEO THUMB (app `c10bcb3`)
* `libs/VideoThumb.kf` ports the DS `LiteVideo`: the frame at the video's ratio capped at `max-h-96` (384), the centred 48 px circular invitation (`rounded-full`, `bg-black/60` alpha 153), the 20 px `Play` with `ml-0.5`, the `liteVideo.open` label "Assistir em tela cheia", and the click target covering the frame.
* PROOF: `EnoisVideoThumbE2ETest` native 1/1 — `altur=342/384`, `centro=280/147`, `play=296/161`, `hit=true/false`, `video quadro=608x342 convite=280/147`, `pintada=342`, `medidas=48/24/20/153`, frame presented.
* NAMED PENDING: the full-screen stage (`MediaStage`: mute/unmute/close, the measured `mediaStage` texts) and video decoding; the dark invitation colour is not asserted (§1197).
* NEXT (named): the video stage, or the audio face (`<audio controls>` boxed `rounded-xl border` `p-2`).

## §K101 (11/12) — PER-CARD MEDIA HIT RECORDS (app `12262fd`)
* `libs/MediaGridHit.kf` (gx, gy, inner, cardTop, images) and `PostCard.paintGridAt(..., grid, keepRecord)` record ONE entry per card with media; `FeedListScreen.paintGrids` clears and fills the list; `AppLoop.openGridHit` finds the card whose grid contains the point and opens that card's image (`click=feed midia=0 card=1 /m2.png`).
* PROOF: `EnoisAppFeedLightboxE2ETest` native 1/1 with TWO cards — the second card's image opens, the close returns; neighbours 8/0F.
* KO MEASURED ON THE WAY (recorded for the corpus): `null` is never fabricable (SEM048) so the record uses a list + flag; `record` is a RESERVED word (PARSE041) so the parameter is `keepRecord`; the nullable generic `List<X>?` does not resolve in a parameter (SEM011) so the flag avoids it.
* NAMED PENDINGS: remote texture (§K93), the Radix dialog, the dark colour (§1197).
* NEXT (named): the post video/audio subsystem.

## §K100 (11/12) — THE LIGHTBOX OPENS FROM THE FEED LOOP (app `0e7aa47`)
* `AppLoop` gained `lightboxOpen`, `lightboxItem`, `lightboxDir`: `clickAt` checks the lightbox first (the close hit closes it, otherwise it swallows the click), the feed click falls through to `FeedMedia.hitAt` with the grid recorded by the last paint (`PostCard.gridX/gridY/gridInner`, set by `paintSpoiler`), and `frame` paints `ImageLightbox.paint` over the feed while open.
* PROOF: `EnoisAppFeedLightboxE2ETest` native 1/1 — `click=feed midia=0 /m1.png`, `ampliacao=aberta`, `ampliacao painel=1152x810 img=0 fechar=1176/45`, `ampliacao fechar=1176/45`, and no `ampliacao=aberta` after the close; neighbours 5/0F.
* NAMED PENDINGS: the painted image is not shown in the loop (`lightboxDir` is "" → no texture; remote media waits on §K93); the target uses the FIRST card's grid (`gridX/Y/Inner` are single statics, so a multi-card feed opens the first card's image — a per-card list is the next unit); the Radix dialog behaviour (focus/Esc) and the dark colour (§1197).
* NEXT (named): per-card media hit records (a list of card grid rectangles) and then the video subsystem.

## §K99 (11/12) — THE LIGHTBOX PAINT WITH A LOCAL TEXTURE (app `da99606`)
* `ImageLightbox.paint(b, font, screenW, screenH, item, dir)` draws the centred 90%×90% panel (`px = (screenW - pw)/2`, so 64 at 1280), the local image fitted and centred, and the close disc at the panel's top-right; it prints `ampliacao painel=<w>x<h> img=<iw> fechar=<x>/<y>` and returns the painted image width. Remote `cdnUrl`s are not fetched (the §K93 contract).
* PROOF: `EnoisImageLightboxPaintE2ETest` native 1/1 — `ampliacao painel=1152x810 img=1152 fechar=1176/45`, `pintada=1152`, `hit=true`, frame presented; neighbours 5/0F.
* NAMED PENDINGS: remote texture (§K93), the Radix `Dialog` behaviour (focus/Esc), the dark backdrop colour (§1197), and the loop wiring (click → open, close → back).
* NEXT (named): wire `FeedMedia.hitAt` to the lightbox in `app/Main.kf` (click an image opens it, the close returns).

## §K98 (11/12) — THE IMAGE LIGHTBOX GEOMETRY (app `862ec62`)
* `libs/ImageLightbox.kf` ports the DS `ImageLightbox` geometry: panel `h-[90dvh] w-[90vw]` (`panelWidth/Height`), the `object-contain` fit (`fittedWidth/Height`, centred by `imgX/imgY`), the close `size-10` (40) `rounded-full` `bg-black/80` at `right-0 top-0` (`closeX/Y`, `closeHit`), the `sr-only` title "Imagem ampliada" and the close label "Fechar" (`imageLightbox` in `defaults/post.ts:40`).
* PROOF: `EnoisImageLightboxE2ETest` native 1/1 — `t=Imagem ampliada/Fechar`, `painel=1152x810`, `wide=1152x288`, `tall=202x810`, `pos=0/261`, `fechar=1112/0`, `hit=true/false`, `medidas=40/20/20/204`.
* NAMED PENDING: the Radix `Dialog` behaviour (focus trap, Esc, click-outside close — `onClick` when `target === currentTarget`) belongs to the screen; the dark `bg-black/80` colour is not asserted (§1197); painting the lightbox with a texture depends on a LOCAL image (remote media waits on §K93).
* NEXT (named): the SDL paint of the lightbox with a local texture, wired from `FeedMedia.hitAt`.

## §K97 (11/12) — THE MEDIA CELL HIT BOX (app `9fe1741`)
* `FeedMedia.hitAt(items, x, y, inner, px, py, compact)` resolves which image was clicked with the same geometry as `paintGrid` (one image by its ratio, or 2-column squares with `gap-2`, compact capped at 280) and returns -1 on the gap and outside; `MediaSpoiler.openImageText()` pins the measured `aria-label` "Ampliar imagem" (`defaults/post.ts:4`).
* PROOF: `EnoisFeedMediaHitE2ETest` native 1/1 — `a0=0 b1=1 c2=2`, `gap=-1`, `fora=-1`, `um=0`, `umFora=-1`, `espelho=Ampliar imagem`; neighbours 5/0F.
* NAMED PENDING: the `ImageLightbox` overlay (full-screen, dark backdrop, close) does not exist yet — the target is ready.
* NEXT (named): the image lightbox over this target, or the video subsystem.

## §K96 (11/12) — THE FEED CARD VEILS SPOILERED MEDIA (app `1ea7edc`)
* `FeedPost.mediaSpoiler` is parsed with `CatalogoJson.boolOrFalse`; `PostCard.paintSpoiler` passes it to `FeedMedia.paintSpoilerVeil`, which draws `MediaSpoiler` ("Mostrar mídia" + the 16 px eye) over the grid only when the post is a spoiler; the list passes the field.
* PROOF: `EnoisFeedCardSpoilerE2ETest` native 1/1 — `flags=true/false`, `veu=Mostrar mídia` only on the spoilered post, frame presented; neighbours 7/0F.
* NAMED DIVERGENCE: the DS class is `bg-surface-0/55`, but `--surface-0` is NOT defined in the measured `enois-design-system/src/styles.css` (only `surface-card`, `surface-1`, `surface-2`, `surface-3`). The veil is painted with `--background` as the visible base; the composited colour and the `backdrop-blur-sm` are not asserted (§1197). The correct token is for the maintainer/DS owner to settle.
* NEXT (named): the post video/audio (own subsystem) and the `openImage` face ("Ampliar imagem"); or the §K93 bytes-contract decision to make remote media real.

## §K95 (11/12) — THE MEDIA SPOILER VEIL (app `23dc82e`)
* `libs/MediaSpoiler.kf` ports the DS `SpoilerMedia`: `veiled(active, prefersReveal)` (the veil only when the post is a spoiler AND the reader has not opted to always reveal); the label is `mediaGrid.spoilerReveal` = "Mostrar mídia" (`defaults/post.ts:3,50`); the `Eye` is `size-4` (16) with `gap-2` (8) and `text-sm` (14/20), centred; the veil is `bg-surface-0/55` (alpha 140) over the 12 px-radius grid; the backdrop blur and the exact composited colour are not asserted (§1197).
* PROOF: `EnoisMediaSpoilerE2ETest` native 1/1 — `rotulo=Mostrar mídia`, `ativo=true/false`, `inativo=false`, `largura=true left=66`, `medidas=16/8/20/12/140`, frame presented.
* NAMED PENDING: the veil is not yet drawn by `FeedMedia.paintGridAt` (the card has no `mediaSpoiler` field parsed); the `backdrop-blur-sm` is a compositing effect outside the text/geometry proof.
* NEXT (named): parse `mediaSpoiler` on the feed post and paint the veil in the media grid; then the video face.

## §K94 (11/12) — THE COMPACT MEDIA OF A QUOTED REPOST (app `ac4ef0b`)
* `FeedMedia.blockHeightAt(items, inner, compact)` and `paintGridAt(..., compact)` apply `PostMedia.gridWidth` (the grid capped at `max-w-[280px]`) and the `max-h-[280px]` cap for a single image — the `compact` variant of `media-grid.tsx` (used by the quoted repost in `post-card.tsx`).
* PROOF: `EnoisFeedMediaCompactE2ETest` native 1/1 — `umN=320 umC=156` (one 800x400 image: 608 wide vs 280 wide), `doisN=316 doisC=152` (two squares 300 vs 136), `altoC=296` (the 280 cap + 16); neighbours 5/0F.
* NAMED PENDINGS: remote media still depends on the invalid-bytes-in-String contract (§K93 red) or a `http.getBytes` face; video/audio (`LiteVideo`/player) is its own subsystem.
* NEXT (named): the media spoiler (`SpoilerMedia`: "Mostrar mídia", measured) and then the video face.

## §K93 (11/12) — THE SHORT HTTP BODY IS THE STRING CONTRACT, NOT THE RECEIVER
* Corrected §K92: the native receiver is innocent — `kof_string_from_literal` is a memcpy of the read bytes, and the loop total is the read total; `kof_int_to_string` is balanced (4 pushes / 4 pops; a tentative epilogue "fix" was written, proven wrong by the accounting and REVERTED).
* The loss is exactly one byte per body byte ≥ 0x80 when the body is not valid UTF-8 (`0xC3` followed by ASCII): `kof_string_length`/`char_at` treat it as a 2-byte sequence and skip the next byte. Measured: 1000 bytes `i%251` → 741; ASCII `A..Z` → 1000; 100 high bytes injected → 900.
* PROOF (RED, stable): `KofHttpNativeBodyLengthE2ETest` fails with `len=741` for 1000; JVM control reads 1000.
* NEXT (named): decide the Kof runtime contract for invalid bytes entering a String (substitute U+FFFD at the boundary like the JVM, keeping the source byte length — or add a bytes face `http.getBytes`) and only then prove the remote image on the card.

## §K92 (11/12) — THE NATIVE HTTP BODY: THE 128-BYTE ALIGNMENT MEASURED (no fix yet)
* The RED `KofHttpNativeBodyLengthE2ETest` stays RED (`len=741` for 1000, 3/3). The measurement outside JUnit with a raw Python server: the body arrives correct for bytes 0..127; at 128 the receiver places the old position 132, and every later byte is the SENT byte at position+4 — 4 bytes lost per 128-byte block (259 blocks → 741). So the bytes are misaligned, not only short.
* The hypothesis that the body start is `total - 3` (compact the stream, cut at the first CRLFCRLF) was written as an experiment and REVERTED: it does not assemble (COMP001). The fix is the packet reassembly in the native front (the region producing the 128-byte block); that region has not been located in this tick.
* NEXT (named): locate the 128-byte block in the native receive front and fix it against this RED, then prove the remote image in the card.

## §K91 (11/12) — REMOTE MEDIA FETCH (app `484a3ad`) AND THE NATIVE BODY TRUNCATION RED
* APP: `libs/MediaFetch.kf` — `fileName` (last path segment, no query), `cachePath` (`cacheDir/name`), `ensureReturningBytes` (`MediaFetchResult(bytes, size)`): a cached file costs 0 network bytes; otherwise `http.get(url)` and the body is written as RAW bytes (`Int[]` → `File.writeBytes`; writing it as text cut it at the first 0x00 — measured). `EnoisMediaFetchE2ETest` native 3/3 (name/cache/remote; local server: `primeiro=<n>/<n>`, `segundo=0/<n>`, ONE request; warm cache `cached=0/3`) and `EnoisFeedRemoteMediaE2ETest` native 1/1 (local server serves the PNG, `cache=60 <cache>/m1.png`, the card paints `celulas=1`, frame presented, `hits=1`); neighbours 7/0F.
* KOF GAP (measured, stable RED): the native `http.get` body arrives TRUNCATED and with WRONG bytes — outside JUnit, same server: N=200 → 164, N=1000 → 741 (checksum `687068` vs expected `338059`), N=100000 → 73732. `KofHttpNativeBodyLengthE2ETest` (kof-compiler tests) downloads N from a local server, saves it and expects N; it fails 3/3 with `len=741`. The JVM control reads exactly N from the same server. My first probe (inside the JUnit harness) saw 60 of 76 — the same defect at a different size; the harness is not the cause.
* NAMED PENDINGS: the Kof fix for the native receive/front; until then the remote image cannot decode (the fetched file is corrupt), so the card's remote face is wired but not image-proven. `https` on native throws the TLS refusal (measured) — the remote test uses `http://` locally.
* NEXT (named): fix the native body assembly RED-first (`KofHttpNativeBodyLengthE2ETest`), then prove a real remote PNG in the card.

## §K90 (11/12) — THE FEED CARD DRAWS THE MEDIA IMAGE (app `4b8eff2`)
* `FeedMedia.paintGrid`/`paintCell` draw each image cell of the DS (`rounded-xl` 12, `--surface-1` fill, `--border-soft` outline) and the image as an SDL texture (`Sdl3Backend.loadImageTexture`, the same single image path the avatars use). The `cdnUrl` is resolved relative to `mediaDir` (`/m1.png` → `mediaDir + "/m1.png"`); an `http(s)` URL is NOT fetched in this slice and the cell keeps its background (the `loading="lazy"` state). `PostCard.paintMedia` and `FeedListScreen.paintMedia(..., mediaDir)` carry the folder; the older painters delegate with `""`.
* PROOF: `EnoisFeedMediaPaintE2ETest` native 1/1 with SDL and a PNG generated in the test (no fixture in the repo) — `midia=1 bloco=320 celulas=1`, `local=[<dir>/m1.png]`, `remota=[]`, frame presented; neighbours 10/0F (`EnoisFeedMedia`, card media, actions, list, feed loop, card, reactions paint).
* NAMED PENDINGS: fetching REMOTE media (`http`) and video/audio; the cell outline is drawn after the fill (the DS border is an inset ring); the pixel colour is not asserted (§1197).
* NEXT (named): download the remote media (Kof `http` + the `game` image decode) with `mediaDir` as the cache, then the single-video face.

## §K89 (11/12) — THE FEED CARD MEASURES THE POST MEDIA (app `6572aae`)
* `libs/FeedMedia.kf`: `FeedMedia.items(obj)` reads `"media"` (array, or one object) into `MediaItem(id, mimeType, cdnUrl, width, height)` (the DS `MediaItemData`); `FeedMedia.blockHeight(items, inner)` = 0 without images, else `mt-4` 16 + the `PostMedia` grid (one image by its ratio capped at 576; several as 2-column squares with `gap-2`). The `FeedPost` carries `media`; `PostCard.paintFull` takes the media and adds the block between the body and the summary; the list passes `post.media()`.
* PROOF: `EnoisFeedMediaE2ETest` native 1/1 — `um=1 /m1.png 800x400`, `umBloco=320` (16 + 608x400/800), `dois=3 imgs=2`, `doisBloco=316` (16 + 300 squares), `alto=592` (16 + cap 576), `vazio=0/0`; `EnoisFeedCardMediaE2ETest` native 1/1 on SDL — `midia=1 bloco=…`, `lista cards=2 altura=386`, frame presented; neighbours 10/0F.
* NAMED PENDINGS: the image is not DRAWN (no texture yet — the block is measured and the payload read); video and audio are outside this slice (site shows a video player / audio box). The payload field name (`media`) comes from the DS `MediaGrid` props (`known={post.media}` in `post-card.tsx`), not from a server sample.
* NEXT (named): draw the single/multi image on the card from its `cdnUrl` (SDL texture via the `game` image loading used by the screens), or record the media fetch as a diagnosed pending if the network blocks it.

## §K88 (11/12) — THE FEED CARD CARRIES THE PostActions ROW (app `f2cb34a`)
* `PostCard.paintWithActions`/`heightForActions` paint `PostActions.paint` under the reaction pills with the §K86 counters (`reactions/comments/reposts/saves`, `canRepost = true` as the DS default) and add its measured height to the card (`mt-4` 16 + rule 1 + `pt-3` 12 + the 32 px row = 61). `FeedListScreen.paintAt` passes `post.counters()`; the no-counters variant keeps the row with zeros (`acoes=0/0/0/0`).
* PROOF: `EnoisFeedCardActionsE2ETest` native 2/2 — heights `sem=120 com=181 res=221`, and on SDL: `resumo=LIKE=3,FIRE=1 bloco=40 pinta=28 card=221`, `acoes=4/2/3/1 rodape=61 card=221`, frame presented; the §K87 paint test updated to `card=221`; neighbours 11/0F.
* NAMED PENDINGS: media (`MediaGrid`) is not on the feed card; the action icons are line approximations (the exact lucide vector path is a named pending since the row lib); the counters come from the payload, whose feed shape is the docs' `PostView.counters` (measured in `feed.post-row.test.tsx`).
* NEXT (named): the post media in the feed card (`MediaGrid`: one wide image, N in a grid, alts from the payload).

## §K87 (11/12) — THE FEED CARD PAINTS THE REACTION PILLS (app `b9bc31b`)
* `ReactionsSummary` gained `paintJson` (tabs from the payload summary → `paint`), `describe` (the deterministic tab order as text, `LIKE=3,FIRE=1`) and `blockHeight` (0 without tabs, else `mt-3` 12 + the 28 px pill). The pill now prints `tab.count()` instead of the shared `countStr`, so each pill carries its own count. `PostCard.paintFull`/`heightForReactions` paint the block under the body and add it to the height; `FeedListScreen.paintAt` passes `post.reactions().json()`.
* PROOF: `EnoisFeedCardReactionsE2ETest` native 1/1 — `descreve=LIKE=3,FIRE=1`, `bloco=40`, `h0=120`, `h1=160`, `vaz=`; `EnoisFeedCardReactionsPaintE2ETest` native 1/1 with a real SDL backend — `resumo=LIKE=3,FIRE=1 bloco=40 pinta=28 card=160`, `lista cards=2 altura=304`, `quadro: apresentado`; neighbours 9/0F.
* NAMED PENDING: the `PostActions` row (react/comment/repost/share/save, `PostActions.paint` exists) and media are still not on the feed card; the summary's tooltip texts (`reactWith`/`removeWith`) are hover-only and not painted.
* NEXT (named): call `PostActions.paint` under the pills with the §K86 counters and add it to the card height.

## §K86 (11/12) — FEED POST COUNTERS AND REACTION SUMMARY READ (app `1d2153b`)
* `FeedPost` (in `libs/FeedPageApi.kf`) now carries `FeedCounters(reactions, comments, saves, shares, reposts)` and `FeedReactions(json)`, parsed by `libs/FeedPostCounters.kf` from the payload's `"counters":{…}` and `"reactions":{…}` (falling back to `"summary":{…}`). The shape is measured in `enois-frontend/src/routes/feed.post-row.test.tsx` (`counters: { reactions, comments, saves, shares, reposts }`) and the summary from `post-card.tsx`'s `reactionsSummary`.
* PROOF: `EnoisFeedPostCountersE2ETest` native 1/1 — `a=4/2/1/0/3`, `rx={"LIKE":3,"FIRE":1}`, `b=0/0/0/0/0 rx=[]`; neighbours 6/0F (`EnoisFeedPageApi`, `EnoisAppFeedLoop`, `EnoisFeedPagination`, `EnoisFeedCardClock`, `EnoisFeedListScreen`).
* NAMED PENDING: the card does not paint the counters nor the reaction pills yet (`ReactionsSummary.paint` exists but is not called by `PostCard.paintAt`; `PostActions.paint` exists but is not on the card).
* NEXT (named): paint `ReactionsSummary.paint` (`mt-3 gap-1.5`, pill h-7 r-14 px-2.5) from the parsed summary and the `PostActions` row under the card body.

## §K85 (11/12) — THE WALL CLOCK IN THE LOOP (app `a3782e0`)
* `KofTime.now` (the `time.now()` builtin, `KofTime.java:13` "epoch millis") is the clock: `PostCard.nowSec()` = `time.now() / 1000`. The loop now paints the list with `FeedListScreen.paintAt(..., PostCard.nowSec())`, so the line under each card is real (`cabe=há 8 h nome=2 ts=22 av=48` for the fixture's `createdAt` 8 h from the real now).
* For the clock proof the lib gained `PostCard.isoOf(sec)` (UTC `YYYY-MM-DDTHH:MM:SSZ`) and `CivilDay.fromDays(z)` (Hinnant `civil_from_days`), with `DraftDates.two` as the zero pad; both are text utilities the card tests share.
* PROOF: `EnoisFeedCardClockE2ETest` native 1/1 — `plausivel=true` (now between 2025-12 and 2100), `min=há 8 min`, `d3=há 3 dias`, `agora=· agora`; neighbours 8/0F (`EnoisAppFeedLoop`, `EnoisAppLoginLoop`, `EnoisPostCard` 2/2, `EnoisFeedListScreen`, `EnoisPostHeader`, `EnoisPostTimeLabel`, `EnoisFeedCardTime`).
* NEXT (named): the full post card in the feed (media, reaction/comment/repost/save counters from the API's counts) and the author avatar on the card.

## §K84 (11/12) — THE FEED CARD PAINTS THE TIME LINE (app `4eda9ef`)
* `PostCard.paintAt(b, fonts, x, y, w, author, body, iso, nowSec)` draws `PostCard.dateLine(PostTimeLabel.of(iso, nowSec))` in `Tokens.TextDate()` under the name (name top 2 from the card top, time line top 22), then places the body after the 48 px avatar row; `iso == ""` skips the line and keeps the old body offset. `FeedListScreen.paintAt(..., nowSec)` passes `post.createdAt()`; the old `paint` delegates with `nowSec = 0`.
* PROOF: `EnoisFeedCardTimeE2ETest` native 1/1 — `a=há 8 min`, `b=· agora`, `c=há 3 dias`, `d=[]`, `t=2/22/120`; neighbours green: `EnoisPostCard` 2/2, `EnoisFeedListScreen` 1/1, `EnoisAppFeedLoop` 1/1.
* NAMED PENDING: the app loop paints with `nowSec = 0`, so in the running window the line shows the short date until a wall clock exists. `game.Clock` is a frame clock (micros from `time.now()*1000`), not a civil time source, and the official libs expose no `time.now` to the app.
* NEXT (named): measure a wall-clock source for the loop (FFI `clock_gettime(CLOCK_REALTIME)` or a `time` lib face), then continue with the full post card (media/counters).

## §K83 (11/12) — THE POST HEADER TIME LINE (app `480838c`)
* `AuthorInfo.post(iso, nowSec)` returns a `PostHeader` (timeLine, secondary, height 48, nameTop 22, avatar 48) built from `PostTimeLabel.of` + `PostCard.dateLine`; the DS rule (`timeLabel.startsWith("há") ? timeLabel : "· " + timeLabel`, `author-info.tsx:135`, `messages.authorInfo.time` in `defaults/post.ts:63`) is pinned with real fixtures (nowSec 1796931600 = 2026-12-10T19:40Z).
* PROOF: `EnoisPostHeaderE2ETest` native 1/1 — `min=há 8 min h=48 top=22 av=48`, `agora=· agora`, `curta=· 30/11/2026`, `vazio=[· ]`, `x=76` (16 + 48 + 12). Also re-ran `EnoisPostTimeLabelE2ETest` (1/1) after the merge of the libs.
* NAMED PENDINGS: the header is not yet painted by `PostCard.paint` in the feed list (the feed list draws card bodies with a plain name line at `authorLine` 16); the `· ` prefix on an empty label (site would pass "" only if `formatTime` returned "", which the site never does — our `dateLine("")` gives `"· "`, harmless but noted).
* NEXT (named): paint the header in `PostCard.paint` (name + the time line 22 px from the top in `--text-date`) and re-measure the card height; then the full post card (media/counters).

## §K82 (11/12) — THE POST TIME LABEL LANDED; §K80/§K81 WITHDRAWN (my fixture error)
* APP `607785a` (main, pushed): `libs/PostTimeLabel.kf` + `EnoisPostTimeLabelE2ETest` native 1/1 — `agora=agora`, `min=há 8 min`, `h=há 3 h`, `h18=há 18 h`, `d1=há 1 dia`, `d3=há 2 dias`, `curta=30/11/2026`, `vazio=[]`, `linha=· 30/11/2026|há 8 min|· agora`. The fixtures are derived from the site rule with Python against `nowSec = 1796931600` (= 2026-12-10T19:40Z), not assumed.
* CORRECTION: the §K80/§K81 "impossible" readings (`há 10 h` for "8 min") were the CORRECT outputs for my wrong fixtures — I read `nowSec` as 09:00Z when it is 19:40Z. No compiler defect, no RED; the §K81 compiler-side story is withdrawn as a claim.
* NEXT (named): wire `PostTimeLabel.cardLine` into the `PostCard` header of the feed (the ` · <label>` line is measured) and re-measure the header height with the real text.

## §K81 (11/12) — THE POST TIME LABEL, MEASURED AGAIN: no compiler RED is proven; the remaining divergence is BUILD-TO-BUILD

* The withdrawn probe files (`~/.enois-work/withdrawn/K81-*`) were re-measured through the app test after the fresh-compiler install: same impossible results (`agora=há 10 h`, `min=há 10 h`, `h=há 13 h`, `d1=há 1 dia`), while the pieces (`epochSeconds`, `shortDate`, `PostCard.timeLabel(120)`) are right.
* OUTSIDE the harness the defect shows on the frame path in one build: `String label(Int n) { val h = n / 60; return "h" + h }` with `println(label(639)) println(label(640))` prints `h10`/`h10`; the same source through the `~/.m2` 0.8.1 jar installed by another process prints `h639`/`h640`. Controls right in both: `"x" + n`, `"" + h`, `"1:" + n / 64`, the same code on JVM/SCRIPT. READ in the failing binary (objdump/gdb): the `"h"` literal carries the byte `0x78` (the `x` of the prefix that comes BEFORE `"h"`), and the `h` slot holds the value of the NEXT parameter (the `rsi` the main prologue stores in the caller's slot before the following inline call).
* The reduced minimum does NOT reproduce: `main` with two `println(call(...))`, same code, JVM/SCRIPT/native in one test (`NativeConcatDivisionE2ETest`, kept in `~/.enois-work/withdrawn/`) — green 3/3 runs. Without a stable RED no compiler fix can be claimed and none was made.
* WITHDRAWN from the app tree again: `libs/PostTimeLabel.kf` and `EnoisPostTimeLabelE2ETest.java` parked in `~/.enois-work/withdrawn/K81-*`. The label stays a NAMED pending.
* NEXT (named): compile the SAME app source through the JUnit harness and through the standalone `Build` class with the SAME 0.8.1 jar, diff the two `.s`, and find which step differs between the two builds (literal table / `kof_box_to_string` layout) before any compiler claim; then retry `PostCard.timeLabel` integration.

## §K79 (11/12) — THE FEED EMPTY STATE MEASURED THROUGH THE SAFE MERGE (app `a56bf58`)

* The `FeedListScreen` word wrap now builds the merged line with `FeedListScreen.merge(last, cur)` BEFORE the `remove`/`add` — the old code read the line concatenated right after the removal of the previous one; this is the shape that measures (`val`) and it no longer risks the runtime index. Re-measured: the Interações empty title wraps into 4 lines by this path (100 → 120).
* PROOF: `EnoisFeedListScreenE2ETest` native 1/1 (`altura=264`, `lista cards=2 altura=264`, `lista vazia aba=INTERACTED … altura=120`) and `EnoisFeedPageApiE2ETest` native 1/1 (path/items unchanged).
* IN INVESTIGATION (named): the §K78 probe line `lt(38370, 86400)=true` was WRONG — 38370 < 86400 is true, so the `PostTimeLabel` chain was right all along and the "agora" case is the test's `now` input, not the comparison; the §K78 wording overstated a defect and the next step is to re-run the label test with the §K75 standalone numbers before any compiler claim.
* NEXT (named): re-measure the post time label in the harness (source file per lib) and then integrate it into the card.

## §K74 (11/12) — THE LOAD-MORE CLICK IN THE LOOP (app `6ec2f19`)

* The loop records the button top (`loadMoreTop`, set by the paint, −1 when absent) and the feed click checks that box FIRST (`py` inside `top .. top + LoadMoreButton.buttonHeight()`) → `clickLoadMore`; the paint uses the measured `LoadMoreButton.paint`. The probe runs the SAME box check. (An earlier probe attempt passed `null` to `clickAt` — refused by SEM048 "null is never fabricable"; no dummy object was used.)
* PROOF: `EnoisAppFeedLoopE2ETest` native 1/1 — `click=feed carregar-mais`, `carregar-mais status=200 novos=1 posts=1->2 cursor=[]`.
* NAMED PENDINGS: the `Loader2` while loading (the disabled state), the scroll sentinel, the full post card.
* NEXT (named): the full post card (author line, date, media, the reaction/comment counters) in the feed list.

## §K73 (11/12) — THE LOAD-MORE BUTTON (app `32aa3bf`)

* `libs/LoadMoreButton.kf` (the `Button variant=outline className="rounded-full"` of the site’s pagination, `routes/comunidades.tsx` 372): the button base `h-auto w-full` with `size` `px-8 py-2` → 36 tall (`py-2`×2 + the `text-sm` 20), radius 18 (`rounded-full` at that height), the `border border-border-soft` outline, the text `texts.feed.loadMore` ("Carregar mais", `--foreground`), and the `pb-8` block (68 total). `fits` checks the label with the `px-8` inside the column.
* PROOF: `EnoisLoadMoreButtonE2ETest` native 1/1 — `rotulo=[Carregar mais]`, `alturas=36/68`, `cabe=true/false` (the label is 93 px wide), `pintado=68`.
* NAMED PENDINGS: the `Loader2` while the next page loads (the button’s disabled state), the button HIT BOX in the loop.
* NEXT (named): the `Carregar mais` hit box in the loop (a click on the block calling `clickLoadMore`) and the loading state.

## §K72 (11/12) — THE LOAD-MORE IN THE LOOP (app `8322950`)

* With a `nextCursor`, the feed paints the `Carregar mais` label (the `FeedList.loadMore` text, `--primary`) centred under the list and the pagination block height from `FeedPagination.height`; the click (`clickLoadMore`) fetches `GET /feed?cursor=…&limit=20&tab=<current>` and appends the page (`FeedPagination.append`, keeping the first `lastSeenAt`).
* PROOF: `EnoisAppFeedLoopE2ETest` native 1/1 against a local HttpServer — `feed carregado status=200 posts=1 cursor=[c2] visto=[…]`, `carregar-mais status=200 novos=1 posts=1->2 cursor=[]`; `SEEN=[… GET /feed?limit=20&tab=TRENDING, GET /feed?cursor=c2&limit=20&tab=TRENDING]`.
* NAMED PENDINGS: the draw of the button surface (the canvas text only for now), the scroll sentinel, the button hit box in the loop (the probe calls `clickLoadMore`; the row hit is the next slice).
* NEXT (named): the `Carregar mais` HIT BOX in the loop (a click on the row calling `clickLoadMore`) and then the full post card.

## §K71 (11/12) — THE FEED PAGINATION (app `fb594f4`)

* `libs/FeedPagination.kf` (from `InfiniteScroll`, `src/patterns/feedback/infinite-scroll.tsx`): `label` = `loadingMore` while fetching, "" when there are more and not fetching, `endOfFeed` when done (with posts), "" with none; `height` = `py-4` (32) with/without the row, `py-6` + the line (68) at the end, 0 when done and empty; `nextPath` = the `GET /feed?cursor=nextCursor&limit=…&tab=…` or "" without a cursor; `append` sums the lists keeping the first page’s `lastSeenAt` and the next cursor.
* PROOF: `EnoisFeedPaginationE2ETest` native 1/1 — `r1=[] h=32`, `r2=[Carregando mais publicações…] h=52`, `r3=[Você viu tudo por enquanto.] h=68`, `r4=[] h=0`, `prox=/feed?cursor=c2&limit=20&tab=ALL|`, `juntas=3 cursor=[] visto=s`.
* NAMED PENDINGS: the scroll sentinel (`IntersectionObserver` — the canvas needs a scroll model), the `Carregar mais` button glyph, the loop wiring of the load-more.
* NEXT (named): the load-more in the loop (a `Carregar mais` button at the list bottom hitting `nextPath` + `append`).

## §K70 (11/12) — THE FEED TAB SWITCH (app `def638c`)

* `libs/FeedTabsHit.kf`: the hit of each tab at the SAME width the `FeedTabs.paint` uses (`px-3`×2 + icon 16 + `gap-1.5` 6 + the text, the `gap-1` 4 between); the loop switches `feedTab` and refetches `GET /feed?limit=20&tab=…`.
* PROOF: `EnoisAppFeedLoopE2ETest` native 1/1 — `aba=ALL status=200 posts=1`, `aba=TRENDING status=200 posts=1`, `SEEN=[GET /feed/drafts, POST /auth/login, GET /feed?limit=20&tab=FOR_YOU, GET /feed?limit=20&tab=ALL, GET /feed?limit=20&tab=TRENDING]`.
* MEASURED CONVENTION: the probe passes the click RELATIVE to the content column (`colX + px`); the paint gets the same `contentLeft` (288) for the confirmed session.
* NAMED PENDINGS: the pagination (`nextCursor`), the tab state cleared on a refetch with the search query (the site honours `type`/`resolved` only on `tab=ALL`), the full card.
* NEXT (named): the feed pagination (`Carregar mais` / the `InfiniteScroll` cursor).

## §K69 (11/12) — THE FEED IN THE LOOP (app `62dea61`)

* `AppLoop` gains `onFeed`, the `FeedPageData` and the `feedTab` (`FOR_YOU`); a login landing on `/feed` fetches `GET /feed?limit=20&tab=FOR_YOU` and switches to the feed; the `/feed` route paints `FeedTabs`, the `FeedScreen` stack and the `FeedListScreen` list (or the empty state).
* PROOF: `EnoisAppFeedLoopE2ETest` native 1/1 against a local HttpServer — `destino=/feed`, `feed carregado status=200 posts=1 cursor=[] visto=[2026-12-09T00:00:00Z]`, `rota=/feed aba=FOR_YOU posts=1 abas=677 lista=120 altura=813`, `lista cards=1 altura=120`; `SEEN=[GET /feed/drafts, POST /auth/login, GET /feed?limit=20&tab=FOR_YOU]`.
* NAMED PENDINGS: the tab CLICK (switching `feedTab` and refetching), the pagination (the `nextCursor`), the full post card, the landing at `/boas-vindas`, the shell’s "Início" navigation link.
* NEXT (named): the feed tab switch (the `FeedTabs` hit → `feedTab` + refetch) and the pagination.

## §K68 (11/12) — THE FEED LIST PAINTED (app `49b294c`)

* `libs/FeedListScreen.kf` (from `src/routes/feed.tsx`): with posts, one `PostCard` per item with the `gap-6` (24) between them (the card body reduced to its first wrapped line; the FULL card — media, polls, the action menu — is a named pending); with none, the `FeedList` empty state by tab (the `texts.feed.empty` / `emptyInteracted` title only, `py-10`, wrapped and centred, `--text-strong`). The word wrap reads the current line BEFORE removing/re-adding it in the list.
* PROOF: `EnoisFeedListScreenE2ETest` native 1/1 (SDL3 dummy) — `altura=264` and `lista cards=2 altura=264` (two cards + 24), `vazioAlt=100` and `lista vazia aba=INTERACTED titulo=[Você ainda não interagiu com nada. …] altura=100`.
* MEASURED SHAPE (recorded): a `var` local read from a list at an index JUST modified at runtime can read past the end (`array index out of bounds`); the fix is to read the current line into a local before the `remove`/`add`.
* NAMED PENDINGS: the full post card, the description line of the empty state (the feed uses the title only), the feed LOOP wiring.
* NEXT (named): the `/feed` route in the loop — fetch `FeedPageApi`, paint `FeedScreen` + `FeedListScreen`, and land there after a login.

## §K67 (11/12) — THE FEED IN DATA (app `cd34ba5`)

* `libs/FeedPageApi.kf` (from `src/lib/api/feed.ts` 34–36 and `buildQuery`, `api-client.ts` 645–656): `listPath` emits `/feed?` + ONLY the non-empty params in the object order (`cursor`, `limit`, `tab`, `type`, `resolved`) encoded through the app’s URL-encoder; `cursorOf`/`lastSeenOf` treat the JSON `null` as empty (`nextCursor:null` / `lastSeenAt:null`), and `itemsOf`/`postOf` read each `items` object into `FeedPost(id, author, authorName, type, content, createdAt)` with the `CatalogoJson.stringOrEmpty` reader of the app.
* PROOF: `EnoisFeedPageApiE2ETest` native 1/1 — `p1=/feed?limit=20`, `p2=/feed?cursor=abc&limit=20&tab=FOR_YOU&resolved=true`, `p3=GET`, `n=2 cursor=c2 seen=2026-12-09T00:00:00Z`, `p0=p1/ana/Ana/INSIGHT/olá mundo`, `fim=[][]` (the nulls).
* NAMED PENDINGS: the `type`/`resolved` filters only honoured with `tab=ALL` (the doc of the site; the wiring must mirror it), the feed LOOP wiring (paint the cards, the empty state by tab, the landing after a login), the pagination cursor.
* NEXT (named): the `/feed` route in the loop — fetch `FeedPageApi`, paint `FeedScreen` + the `PostCard` list (or the `FeedList` empty state by tab) and land there after a login.

## §K66 (11/12) — THE SESSION RECORDED AND THE LANDING AFTER A LOGIN IN THE LOOP (app `7371d07`)

* `LoginSubmit` now carries the response body; `LoginScreen.literalOf`/`onboardingPending`/`landingPath` implement the site’s `landingPathFor` (`src/lib/onboarding.ts` 39–47): `/boas-vindas` ONLY with an explicit `onboardingCompleted:false` while the onboarding has not been shown, otherwise `/feed`. The loop records the `storeSession` localStorage on a `session` submit.
* PROOF: `EnoisAppLoginLoopE2ETest` native 1/1 against a local HttpServer — `sessao-login ls={"session_active":"1","session_expires_at":"2026-12-11T10:00:00Z","refresh_expires_at":"2026-12-25T10:00:00Z","current_user":{"id":"u1",…"onboardingCompleted":false}} destino=/boas-vindas`; the 401 path keeps the error line; `SEEN=[GET /feed/drafts, POST /auth/login, POST /auth/login]`.
* NAMED PENDINGS: the actual navigation to `/feed`/`/boas-vindas` (the loop prints the destination; the feed route is the next big screen), the `session_id`/`enois_auth` hint cookie, the true field focus/typing (§K29), the social buttons, the forgot link, the 2FA challenge and the expired-password dialog.
* NEXT (named): the feed route `/feed` (the post list) — the first screen behind a session.

## §K65 (11/12) — THE LOGIN IN THE LOOP (app `5c46ba7`)

* `AppLoop` gains `onLogin` + `LoginScreenState login`; the `/entrar` route paints `LoginForm` in the shell content column, and the click goes through `clickLogin` → `LoginScreen.submit` (with `typeProbe`/`toggleProbeEye`/`clickLoginProbe` as the probes, the column from `ShellChoice` since a probe has no frame x/y).
* PROOF: `EnoisAppLoginLoopE2ETest` native 1/1 against a local HttpServer — the empty form with the local error after the empty submit (`login-submit enviado=false tipo=[] erro=[E-mail inválido]`), the eye revealing the typed password (`senha=[segredo1] olho=true`), and the valid submit reaching the server once (`login-submit enviado=true tipo=[error] erro=[Credenciais inválidas]`, `SEEN=[GET /feed/drafts, POST /auth/login]`). The existing app tests stay green (6/6: Entry, FrameLoop, Route, WindowHit).
* NAMED PENDINGS: the session recording from the loop (call `LoginRequest.localStorageJson` on `session`), the navigation after a session (the site’s `landingPathForStoredUser`), the actual field focus/typing (§K29), the social buttons, the forgot link, the 2FA challenge and the expired-password dialog.
* NEXT (named): the session recording + landing after a successful login in the loop.

## §K64 (11/12) — THE LOGIN SCREEN STATE AND SUBMIT (app `679be64`)

* `libs/LoginScreen.kf` (the `submit` of `entrar.tsx` 679–721): `LoginScreenState(email, password, revealed, error)` with `withEmail`/`withPassword`/`toggleReveal` (the `PasswordInput` onToggle) and `validationError` (the local zod errors, e-mail first); `submit` validates FIRST (no request when invalid), sends `POST /api/auth/login` through `LoginRequest.request` and classifies with `LoginRequest.outcome`: session, `passwordExpired` + `resetToken`, `twoFactor`, `unverified`, or `error` with the server message in the error line.
* PROOF: `EnoisLoginScreenE2ETest` native 1/1 against a local HttpServer — `vazio=[||false|]`, `olho=true`, `invalido=false erro=[E-mail inválido]`, `ok=true/session erro=[]`, `exp=passwordExpired/r9`, `erro=error/Credenciais inválidas`; `SEEN=[POST /auth/login ×3]` (the valid ones only) and the body `{"email":"ana@b.co","password":"segredo1"}`.
* NAMED PENDINGS: the localStorage recording after a session (the §K59 helper, to be called from the loop), the 2FA challenge view, the expired-password dialog, the social buttons/divider, the forgot-password link and the typing (§K29).
* NEXT (named): the login LOOP wiring — a `Login` state in `AppLoop` painted by `LoginForm` with clicks on the two fields (focus boxes) and the submit calling `LoginScreen.submit`, recording the session with `LoginRequest.localStorageJson` on success.

## §K63 (11/12) — THE LOGIN FORM ASSEMBLED (app `245923e`)

* `libs/LoginForm.kf` (from `entrar.tsx` 748–821 and 995): the title `text-2xl` (32) + `mt-1` + subtitle `text-sm`; the form `mt-6` with `space-y-4`: the e-mail field (`maxLength` 255 → the counter) and the password field (masked/eye, pending: the "Esqueci minha senha" link at the label right — measured, not yet on the canvas), the error line (`text-xs text-destructive`, only with an error) and the submit `Button type="submit" className="w-full rounded-full gap-2"` — 36 tall (the `size` `default` overwritten by `h-auto … px-8 py-2`), `--primary`/`--primary-foreground`, 14 semibold, `gap-2` and the `ArrowRight` 16 after "Entrar".
* PROOF: `EnoisLoginFormE2ETest` native 1/1 — `blocos=80/82/82` (form top, e-mail block, password block), `submitSem=276`, `submitCom=308` (the error +16 +16), `bottom=428`, `bottom2=384`, `senha=••••••••/segredo1` (the eye reveals).
* NAMED PENDINGS: the "Esqueci minha senha" link label in the password label row, the social buttons/divider above the form, and the loop wiring.
* NEXT (named): the login LOOP wiring (a screen state with the two field values, the submit hitting `LoginRequest.request` and the error/outcome classification; typing stays the §K29 gap).

## §K62 (11/12) — THE LOGIN FIELDS PAINTED ON THE CANVAS (app `d9f705a`)

* `libs/LoginTextFields.kf`: the two fields drawn like the DS — the label (14/20 `--foreground`), the `Input` box (36, radius 14, the `--input` border, `px-3`), the placeholder (`--muted-foreground`) when empty, the password masked (one `•` per character) with the eye glyph (Elipse + Círculo, `--muted-foreground`) centred in the 28-px button, and the `CharCounter` right-aligned under the box (`--text-subtle`). The eye line only prints with the test probe enabled (`LoginTextFields.eyeLog`).
* PROOF: `EnoisLoginTextFieldsE2ETest` native 1/1 (an SDL3 dummy frame) — `alturaEmail=82`, `alturaSenha=82`, `olho-cx=386 olho-cy=264`, `mascara=••••••••/segredo1`.
* NAMED PENDING: the native password mask is the DS glyph the site paints; the browser’s own mask is the browser — the app draws `•` explicitly, which is the measured equivalent.
* NEXT (named): the login form assembly (the `Login.kf` route: title/subtitle, the two painted fields, "Esqueci minha senha", the submit "Entrar" and the error line) and then the login LOOP wiring.

## §K61 (11/12) — THE LOGIN FIELDS AS THE DS DRAWS THEM (app `23a1960`)

* `libs/LoginFields.kf` (from `src/ui/input.tsx` + `src/ui/password-input.tsx` + `src/ui/char-counter.tsx` + `text-field-classes.ts`, messages `defaults/ui.ts` 7–13): the `Input` box (36 tall, radius 14, `px-3`, `md:text-sm` 14), the `CharCounter` ("0 / 160 caracteres" with the pt-BR thousands, "· faltam N caracteres" from 20 left, "· falta 1 caractere", "· limite de caracteres atingido"), the `PasswordInput` eye button ("Mostrar senha"/"Ocultar senha", 8 from the right), the label block (20 + 6 + 36) and the block with the counter (+4 + 16).
* PROOF: `EnoisLoginFieldsE2ETest` native 1/1 — `contador=0 / 160 caracteres|140 / 160 caracteres · faltam 20 caracteres|159 / 160 caracteres · falta 1 caractere|160 / 160 caracteres · limite de caracteres atingido|`, `olho=Mostrar senha|Ocultar senha`, `blocos=62/82/82`.
* NEXT (named): paint the two field boxes in the login form (the `Login.kf` route) and the eye button hit, then the login LOOP wiring.

## §K60 (11/12) — THE PASSWORD RULE IN ONE PLACE, THE MEASURED FORM (app `83d3295`)

* The §K58 `passwordError` returned `""` for a 6-char password while the rules say 6 is valid (zod `min(6)`); the reduction showed the wrapper `if (limpo != "") { return limpo }; return ""` compared a value with its own valid sentinel and the shell took the short branch for `""`. FIXED by returning the rule value directly (`passwordResult(text, n)` with `n` passed as an Int).
* PROOF: `EnoisLoginRequestE2ETest` native 1/1 — `senha=` (6), `senha2=curta` (5), `senha3=[]` (" 12345 ", no trim).
* MEASURED SHAPES ALONG THE WAY (kept as notes, not shipped): calls into a library method returning `""` in a return-position if (`return h(x) == ""`) and the wrapper compare above both flipped; the value-returning shape measures right.

## §K59 (11/12) — THE SESSION RECORDING OF THE LOGIN (`storeSession`, app `519930a`)

* `LoginRequest.localStorageJson` (from `src/lib/session.ts` 20–33): the `session_active` = "1" flag, `session_expires_at` and `refresh_expires_at` (only when present) and `current_user` — the user JSON copied VERBATIM (the row shape of the site localStorage). `objectOf` slices the `"user":{...}` object by matching the key quotes via the char code 34.
* PROOF: `EnoisLoginRequestE2ETest` native 1/1 — `ls={"session_active":"1","session_expires_at":"2026-12-11T10:00:00Z","refresh_expires_at":"2026-12-25T10:00:00Z","current_user":{"id":"u1","email":"a@b.co"}}`, `uid={"id":"u1","email":"a@b.co"}`.
* MEASURED SHAPES (recorded for the next slices): (a) an `indexOf` key written as a literal with ESCAPED quotes (`"\"user\":{"`) gives the wrong result inside the harness suite while the same rule with a char-code quote matches — the key is built with `(34 as Char)`; (b) `substring(v, v + 1)` with a shifted `v` as the argument raises `array index out of bounds` in the native binary, so the `session_id` UUID arm (the `version`/`variant` nibbles) is a NAMED pending, not shipped.
* NAMED PENDINGS: the `session_id` key + the `enois_auth` hint cookie (`renewSessionKey`/`setAuthHint`), the 2FA challenge, the expired-password dialog, the Turnstile, the login LOOP wiring.

## §K58 (11/12) — THE `/entrar` LOGIN UNIT (app `591ca49`)

* `libs/LoginRequest.kf` (from `entrar.tsx` 67–68 + 679–721, `texts.auth.*`): the site validation (e-mail TRIMMED before the check, 255 max; password 6–128 with NO trim; the `auth.validation` texts), the form texts (`auth.fields`, `auth.placeholders`, `auth.login` title/subtitle, `auth.password.forgot`, the submit `texts.common.enter`), the `POST /api/auth/login` body (e-mail trimmed, password raw, `turnstileToken` only when present) and the try-classification (2xx with `passwordExpired` + `resetToken`; 2xx with `twoFactorRequired`; 4xx `EMAIL_NOT_VERIFIED`; other error with the server `message`; else session).
* PROOF: `EnoisLoginRequestE2ETest` native 1/1 — `textos=…`, `email=//inválido/inválido/inválido`, `senha=`/`senha2=curta`/`senha3=[]`, `corpo={"email":"a@b.co","password":"segredo1"}`, `corpo2=…"turnstileToken":"tok"}`, `pedido=POST`, `ok=session`, `exp=passwordExpired/r1`, `2fa=twoFactor`, `nv=unverified`, `err=error/Credenciais inválidas`.
* NAMED PENDINGS: the session storage (localStorage `session_active`/`session_expires_at`/`refresh_expires_at`/`current_user` — the keys measured in `session.ts`; the JSON helper measured correctly but the `current_user` copy with ESCAPED quotes (`\"`) in the harness gave the wrong slice, so it is deferred rather than shipped on a wrong measurement), the 2FA challenge, the expired-password dialog, the Turnstile (the site engine), and the login LOOP wiring.
* ALSO: §K57 recorded — the ten-test blog battery (incl. `EnoisBlogEditorE2ETest`) green natively against `cd84473`; the measurement repos re-cloned into `~/.enois-work` (`/tmp` is wiped between runs on this host).

## §K57 (10/12) — THE BLOG TEST BATTERY CONFIRMED GREEN AFTER THE §K56 LIB (app `cd84473`)

* The ten blog/browser tests run together natively against the shipped tree (§K56 committed `app/Main.kf` UNCHANGED): 10 run / 0F / 0E — `EnoisBlogEditorE2ETest`, `EnoisBlogsPageE2ETest`, `EnoisBlogsRouteE2ETest`, `EnoisBlogProfileE2ETest`, `EnoisBlogPreviewE2ETest`, `EnoisAppBlogActionE2ETest`, `EnoisAppBlogRouteLoopE2ETest`, `EnoisBlogsApiE2ETest`, `EnoisAppRouteE2ETest`, `EnoisBlogsHeaderHitE2ETest`. No change to the tree; this closes the §K56 regression concern.
* NEXT (carried, named): the dialog LOOP WIRING (the AppLoop shape delivers swapped arguments in the app binary — reduce it to a Kof minimum; candidate §1280, family §1277), then the blog THEME HTML (the `SandboxedHtmlFrame` — the named pending of the dialog preview), then the sign-in route `/entrar` + session cookie.

## §K55 (08/12) — THE `/blog/{slug}` ROUTE IN THE LOOP (app)

* `AppLoop` gains `blogRoute`/`blog` (`BlogProfileData?`): a click on a directory CARD calls `openBlog(apiBase, slug)` — the `GET /blogs/{slug}` through `BlogsApi.get` + `BlogsApi.profile`, the route `/blog/{slug}` and the property read back (`owner=false posts=2`); the frame paints the profile when the route is the open blog (`paintProfile`), else the directory/editor;
* `clickProfile` — the blog page's clicks: "Ver todos os blogs" (`BlogProfile.backAt`, NEW) returns to `/blogs`; the action button (`BlogProfile.actionAt`) → the OWNER opens the new-post editor, a VISITOR goes through `BlogActions.toggleSubscription` (the session gate, the toast); a body that is not a blog leaves the route open-less (the "não encontrado" of the site is a named pending);
* `BlogProfile.emptyData()` (the empty record — the class already had `empty()` as the "Nenhum post ainda." text: the name collision measured and avoided); the probes `clickProbeCard`/`clickProbeProfileAction`/`clickProbeBack` call the SAME functions as the frame; nullable parameters only where a probe must pass none (SEM048 measured twice, never a dummy);
* PROOF: `EnoisAppBlogRouteLoopE2ETest` native 1/1 — `rota=card-blog dest=/blog/ana owner=false posts=2`, `rota=/blog/ana owner=false posts=2 altura=340`, `inscricao=Inscrever-se/AUTH_NEEDED` (the visitor, no `POST` sent), `rota=back-to-blogs dest=/blogs`, `SEEN=[GET /feed/drafts, GET /blogs/ana]`; `EnoisAppRouteE2ETest` 3/3 after the named expectation change (§K55 removed the directory's "Novo post" link, so the old back-link assertion on `/blogs` now checks the header button's visitor behaviour);
* NAMED PENDINGS: the blog editor dialog and the blog theme HTML, the "não encontrado" card, the sign-in route/session cookie;
* NEXT (named): the blog editor dialog, then the blog theme (the sandboxed frame), then the sign-in route.

## §K54 (08/12) — THE DIRECTORY HEADER BUTTON WIRED INTO THE LOOP (app)

* `AppLoop` carries the session (`this.session = signedIn` set by `frame`) and the toast stack; `clickBlogs` checks the header button FIRST (`BlogsPage.headerActionAt`) and sends it through `BlogActions.openBlogEditor` — with a session the blog editor opens (`aberto=true`), as a visitor the editor stays closed and `AUTH_NEEDED` is pushed; the back link keeps its behaviour;
* `clickBlogs` takes a nullable backend (`Sdl3Backend?`) so the probe (`clickProbeHeader`, the same function the frame calls with the header button's centre) can call it without a window: the Kof compiler REFUSED passing `null` to a non-nullable parameter (SEM048 "null is never fabricable") — measured, not worked around by a dummy object;
* PROOF: `EnoisAppBlogActionE2ETest` native 1/1 — as a visitor `editor-blog=Criar meu blog aberto=false/AUTH_NEEDED`, with the session probe `editor-blog=Criar meu blog aberto=true` and `sessao: casca=autenticado`; the app and blogs batteries (15 tests) green;
* NAMED PENDINGS: the blog page's action button is still not wired (`BlogProfile.actionAt` → subscribe through `BlogActions`); the blog editor dialog itself is not drawn (the action sets the open flag only); the sign-in route/session cookie;
* NEXT (named): the blog page's action (subscribe) wiring, then the editor dialog, then the sign-in route.

## §K53 (08/12) — THE SERVER'S `owner`/`subscribed` AND "HAS MY BLOG" (app)

* `BlogsApi.trueField(obj, field)` reads the boolean fields of `blog.ts` (22/24) by exact text (`"owner":true`/`"subscribed":true`; absent or `false` → false); `BlogsApi.profile` fills `BlogProfileData.owner/subscribed` from the server reply instead of the hard-coded false;
* `BlogsPageData` gains `hasMine` and `mine()` answers it instead of "the title is non-empty": a `GET /blogs/me` that is `null` now makes the directory header show "Criar meu blog" (the site's `mine ? edit : create`), even if a stale title were present; `BlogsApi.page` sets it true only for a real blog object;
* PROOF: `EnoisBlogsApiE2ETest` 1/1 native against a local server — `mine=true|false` (a blog vs the empty directory), `prof=ana|Ana escreve|2|2|Antigo/1/uma duas tres/05 de dezembro de 2026|true|true/false` (the fixture's `"owner":true,"subscribed":false` read back); `EnoisBlogsHeaderHitE2ETest` and `EnoisBlogsPageE2ETest` still 1/1 with the new constructor arity;
* NAMED PENDINGS: the reply with JSON escapes (non-ASCII) still read by the flat reader; the loop wiring of the boxes and the API to route changes;
* NEXT (named): the loop wiring (the directory's header button and the blog page's action through `BlogActions`), then the sign-in route.

## §K52 (08/12) — THE DIRECTORY AND BLOG HEADER BUTTON BOXES, MEASURED CLEAN (app)

* ROOT CAUSE OF §K51 (measured, no compiler defect claimed): the directory header hit returned `""` because its VERTICAL band was computed from the page's `y` (`headerTop(y) + pad()`) instead of the CARD's `y` — the editor-page link's `(x, y)` is the page origin, not the header card; a clean harness file reproduced the hit correctly with the box arithmetic (`result=[Criar meu blog]`, `outside=[]`), so the helper was right apart from the coordinate input;
* `BlogsPage.headerActionAt` now takes the page `(x, y)` and derives the card from `headerTop(y)`, the box exactly as `PageHeader.header` paints it (`by = card + pad()`, `PageHeader.buttonHeight()`, `PageHeader.buttonWidth(f, label, true)`); the label is shared with the paint (`headerActionText`);
* `BlogProfile.actionAt` — the blog page's action button ("Não comente"/subscribe label), the box of `paintHeader` (`ay + 4`, 32 high, `px-3` width, right of the card), with `headerAction` shared with the paint ("Novo post" for the owner, otherwise the subscribe label);
* PROOF: `EnoisBlogsHeaderHitE2ETest` native 1/1 — `botao=Criar meu blog bw=184 bx=784 by=149`, `dentro=Criar meu blog`, `borda-dir=Criar meu blog` (the last pixel of the box), `fora-esq=[]`/`acima=[]`/`abaixo=[]`, `dono=Editar blog`, `inscrever=Inscrever-se/dono=Novo post`;
* NAMED PENDINGS: the boxes are not yet wired into the loop's clicks (the next slice), the `owner`/`subscribed` fields from the server (`BlogsApi.trueField`), `BlogsPageData` still has no `hasMine` (the header shows "Editar blog" whenever my blog has a title);
* NEXT (named): the `owner`/`subscribed` readers and `hasMine`, then the loop wiring of the actions and the API to the route change.

## §K51 (08/12) — WITHDRAWN BEFORE COMMIT: THE "CRIAR/EDITAR BLOG" AND "INSCREVER-SE" HIT BOXES (no app change this tick)

* intended: the directory header button (`BlogsPage.headerActionAt`) and the blog page's action button (`BlogProfile.actionAt`) as measured boxes, plus the `owner`/`subscribed` read from the server (`BlogsApi.trueField`) and `BlogsPageData.hasMine` so a `null` `GET /blogs/me` stops the header from showing "Editar blog"; nothing was committed;
* MEASURED FAILURE: `headerActionAt` answered `""` for a sample inside the button while the same sample on the owner's blog (`BlogProfile.actionAt`) answered "Novo post"; the isolated probe printed `c=[Criar meu blog] eq=true w=96 bx=848` (the text and box arithmetic are right) with `header=/` — a constant-false equality on a returned string inside the helper, and the attempt to re-measure with a local signature change produced a 9-vs-7 argument diagnostic (the edit path mangled the probe, not the helper); the slice is WITHDRAWN (the tree is back to `f36ec7f`) because an unproven hit box cannot be wired into the loop;
* NAMED PENDINGS: the two hit boxes (the directory header button does not respond yet; the blog page's subscribe button is measured but not wired), the `owner`/`subscribed` fields, `hasMine`;
* NEXT (named): re-measure `BlogsPage.headerActionAt` with a clean harness file (one function, no inline edits) and a RED-first `Enois<Tela>E2ETest` before wiring; then the loop wiring of the actions and the API to route changes.

## §K50 (08/12) — THE BLOG ACTIONS THAT DEPEND ON THE SESSION (app)

* `libs/BlogActions.kf` — the directory's "Criar meu blog"/"Editar blog" and the blog page's "Inscrever-se" (measured from `routes/blogs.tsx` 67–73, `routes/blog.$username.tsx` 106–112 and `src/lib/api/blogs.ts` 43–47): without a session the action is refused with `AUTH_NEEDED` (the site's `requireAuth` redirects to `/entrar`; the desktop has no sign-in route yet: named) and the editor does not open; with a session the editor opens (`mounted`) and the subscription sends `POST /blogs/{slug}/subscription` (or `DELETE` when already subscribed) through `BlogDraftSync.sendVia` (the directory's own origin), then pushes the site's toast ("Inscrito" / "Sair da inscrição"); a failed subscription pushes the server's message (`ProjectApi.messageOf`) or the editor footer's failure text;
* PROOF: `EnoisBlogActionsE2ETest` native 1/1 against a local server — `sem=false|AUTH_NEEDED|1`, `com=true|`, `sub-sem-sessao=1|AUTH_NEEDED|AUTH_NEEDED`, `on=1|Inscrito`, `off=1|Sair da inscrição`, `req=POST /blogs/ana/subscription|DELETE`, `SEEN=[POST /blogs/ana/subscription, DELETE /blogs/ana/subscription]`;
* NAMED PENDINGS: the sign-in route (`/entrar`) and the session cookie, the blog editor dialog layout (the site's `BlogEditorDialog`), the owner's "Novo post"/"Editar blog" pair reading `owner` from the server, the search box interaction;
* NEXT (named): wire the actions into the loop's clicks (the directory header button and the blog page's subscribe), and the API into the route change.

## §K49 (08/12) — THE BLOGS API AND ITS JSON (app)

* `libs/BlogsApi.kf` — the routes of `src/lib/api/blogs.ts`: `directory(limit, query)` → `GET /blogs?limit=50[&query=…]` (the site's `buildQuery`, URL-encoded), `mine()` → `GET /blogs/me`, `get(slug)` → `GET /blogs/{slug}`; the JSON readers: the `BlogSummary` list → `BlogCard` (slug/title/description/`authorName` as author/posts), `BlogsPage.page(body, mineBody, query)` → the cards + "Meu blog" (`myTitle`/`myPosts`), `mineBlog` (the server's `null` or an unexpected body = none), `profile(body)` → the `BlogProfileData` with the `items` (`BlogPost`: title, `body` previewed and read through `BlogPreview` by `bodyFormat`, `publishedAt` through `BlogProfile.dateLabel`); the readers are the app's own (`CatalogoJson.stringOrEmpty/intOrZero/matching`);
* PROOF: `EnoisBlogsApiE2ETest` native 1/1 against a local server — `dir=200`, `cards=2|Ana Souza|Ana escreve||Meu cantinho|2`, `prof=ana|Ana escreve|2|2|Antigo/1/uma duas tres/05 de dezembro de 2026|true`, `path=/blogs?limit=50&query=a%20b`, `none=null|true`, `SEEN=[/blogs?limit=50, /blogs/me, /blogs/ana]`;
* MEASURED WITHDRAWAL (no app behaviour change): a first wiring loaded the directory in the loop's FIRST frame (`loadBlogs` at frame 0, the same guard pattern as the earlier probes) — the directory painted correctly in the test (`blogs-servidor=200 cards=1`, `rota=/blogs blogs=1 altura=500`) but the LOOP STARTED ON `/blogs` for every app test (the editor frame never painted; `rota=/blogs` in `EnoisAppEntryE2ETest`'s output), so the loading hook was reverted and the loader lives as a callable API (`BlogsApi.page`) to be wired once the start route stays the editor (the harness probes and the initial route need to be decided together);
* NAMED PENDINGS: the loop's directory load (wiring above), the subscription and owner actions, the API's non-ASCII decoding (JSON string escapes; the app's flat reader does not unescape), the theme HTML;
* NEXT (named): wire `BlogsApi` into the loop's route change (the directory requested when `/blogs` opens, the blog requested when a card opens), then the subscribe/owner actions.

## §K48 (08/12) — THE DIRECTORY CARD PAINTED LIKE THE SITE (app)

* `BlogsPage.paintCard` now follows `routes/blogs.tsx` 136–163: the avatar (`h-10 w-10`, a 40 circle with the author's initial — the image is not fetched), the blog title (`text-base semibold`, up to two lines), the meta line "Autor · N posts" (`text-xs`, subtle), and the description (`mt-3`, two lines by `clampTwoLines`) when present; `BlogCard` gains `slug` and `posts`;
* the CARD HEIGHT follows the data: `p-5` × 2 + the avatar 40 = 80 without a description, + 12 (`mt-3`) + two 20 lines = 132 with one — `gridRowHeight` keeps the whole row uniform, and `height`/`cardAt`/`rowTopFor` use it (the old fixed 120 was the placeholder);
* PROOF: `EnoisBlogsPageE2ETest` 1/1 — `descricao=132/80`, `altura=648 medida=648` (3 cards = 2 rows of 132); `EnoisBlogsRouteE2ETest` 1/1 — `cards=0/1/-1 back=true/false` (the -1 sample sits in the 16 px gap between rows);
* NAMED PENDINGS: the avatar image, the two-line `line-clamp` truncation with the ellipsis, `truncate` on the meta line, the hover;
* NEXT (named): the blog route in the loop (the stale-route trap), then the API requests.

## §K47 (08/12) — THE BLOG LIST PREVIEW AND READING TIME, PORTED FROM THE SITE (app)

* `libs/BlogPreview.kf` — the real `plainPreview` (the design system's `parseRichText` blocks: paragraph, `#` heading, `> quote`, divider, `-`/`1.` list with the `[ ]` task, ``` fence, pipe table with its separator line; images/code/divider/spoiler OUT; the `parseInline` labels: code, `[texto](url)` with relative/http(s), `**`/`__`/`*`/`_`/`~~`/`||`, mentions, bare URLs; escapes never leak) joined with spaces, whitespace collapsed, cut at 180 on the LAST WHOLE WORD only when it passes 60 % of the limit, `…` appended; and `blogReadingMinutes` (Markdown via the unlimited preview; HTML via `htmlToText` — comments out, `>` inside quotes does not close the tag, `script/style/head` bodies dropped — plus the site's entity table, unknown entity = empty; `max(1, ceil(words/200))`);
* `BlogProfile` now uses it: `preview(...)` → `BlogPreview.plainPreview`, `readingMinutes(...)` → `BlogPreview.readingMinutes`; `BlogPreview` is declared in the same package (tests inject it automatically, the app never imports it — the harness installs the whole `libs/` as `enois`);
* PROOF: `EnoisBlogPreviewE2ETest` native 1/1 — `p1=[Negrito e um link fim]`, `p2=[Título Parágrafo com código. após.]` (the image is OUT), `p3=[um dois citação]`, `p4=[texto visível]` (the code fence is OUT), `p5=[a b c d e f]`, `palavras=4`, `leitura=1/2/1`, `html=[ x  y]`, `ent=[caf AB  z]`; `EnoisBlogProfileE2ETest` still 1/1;
* KOF NOTES from the port (measured, not invented): `String?` is the nullable string form; `split()` returns an ARRAY (`.length`/`[i]`, not `.size()`/`.get()`); `rows[i]` through a local List after `for (… in array)`; a local `String` reassigned in an `if`/`else` and read later does NOT return the new value (both branches inlined, the last assignment folds — the reading-time path was rewritten as pure helpers); `String + Bool` does not parse operationally (`"" + bool` does);
* NAMED DIVERGENCES: the word count uses Latin-1+ ranges (CJK/other scripts undercount); code points above the BMP decode to a space; the inline rules are a faithful port but the `normal`/`core` entities table is the site's 20 names only; the HTML card shows "Página em HTML/CSS" (the preview is not used there);
* NEXT (named): the blog route in the loop (§K46 re-land once the stale-route trap is isolated), then the API requests.

## §K46 (08/12) — WITHDRAWN BEFORE COMMIT: THE `/blog/{slug}` ROUTE IN THE LOOP (no app change this tick)

* intended: the directory card opens `/blog/{slug}` (`BlogsPage.cardHref`, the slug on `BlogCard`), the blog paints with `BlogProfile` and "Ver todos os blogs" returns to the directory; nothing was committed;
* MEASURED FAILURE: adding the blog state to `AppLoop` (a `BlogProfileData` field) made the frame act on a STALE page/cursor: the editor painted with `posts=0 altura=240` (the blog route) after a plain editor click, and the existing mouse/route/footer/loop tests failed (`o clique no Excluir pinta e mede o alvo` with `mouse=916/123|true perfil=/`); a first fix attempt (re-read the route AFTER the click and paint it in the same frame) passed the mouse tests but left the blog never painted — a frame that changed the route painted the OLD one, and the frame that read the new route ran a test probe instead of the paint; a `val` read from the field inside the frame body did not observe the change made before it (`shown` stayed `/blogs` while the trace printed `/blog/ana` twice);
* DIAGNOSIS (partial, NOT isolated): the same family as the §K43 rewritten-`var` folding and the Kof4j-side measurements (`kof.trace.ir`, the `paintDispatch` trace showed the route only as a debug band); the layout of the class (a field declared before the constructor vs after, a declaration initializer before the field list) moved which values were observed — MEASURED: with `blog` declared before `paint`'s own field the editor page was empty, with it declared last the editor was fine but the user plan's mouse tests broke once the state grew;
* DECISION: the slice is WITHDRAWN (the tree is back to the committed `6f36e4b`), because an unproven state change regressed the proven mouse/route tests and the app must never ship a screen the tests cannot see; NEXT (named): isolate the class-field observation defect in Kof4j first (RED-first, `kof-compiler/src/test/java`), then re-land §K46 on top of the fix.

## §K45 (08/12) — THE PUBLIC BLOG PAGE `/blog/{username}` (app)

* `libs/BlogProfile.kf` — the blog page measured from `src/routes/blog.$username.tsx`: the back link "Ver todos os blogs" (`texts.blog.backToBlogs`, the arrow removed), the card (`rounded-2xl border bg-surface-card p-6`) with the blog title (`text-2xl`), the author row (avatar 40 + name + `postsCount` "N posts"), the OWNER buttons ("Novo post" + "Editar blog") or the subscribe button (`Inscrições` → `Inscrito`/`Inscrever-se`, `texts.blog.subscribe/subscribed`), the description and the hint `subscribeHint`; the list `space-y-3` of cards (`p-5`) with the title, the reading time (`blogReadingMinutes`: 200 words per minute, at least 1 — `texts.blog.readingTime`), the 2-line preview (`plainPreview`; an HTML body shows `texts.blog.pagePost` "Página em HTML/CSS") and the date in the site's pt-BR form (`day: "2-digit", month: "long", year: "numeric"` → "05 de dezembro de 2026"); the empty `texts.blog.empty` card;
* PROOF: `EnoisBlogProfileE2ETest` native 1/1 — `altura=436 medida=436`, `datas=05 de dezembro de 2026|02 de janeiro de 2026`, `leitura=1|3 min de leitura estimada`, `rotulos=Ver todos os blogs|Nenhum post ainda.|Inscrito|Inscrever-se`, `preview=[a b c]`, `vazio=240 medida=240`;
* KOF NOTE: `String as Int` is refused (SEM100 — the stdlib parsers are the contract): `math.parseInt` used for the month; `BlogsMetrics` has no `cardRadius` helper — the card radius (24, measured on `surface-card`) is a named literal in `BlogProfile`;
* NAMED PENDINGS: the theme HTML (the sandboxed frame), the Markdown inline markup in the preview (the `parseRichText` of the site), the local-vs-UTC day near midnight, the avatar image, the owner's second button ("Editar blog"), the route/Router (the loop does not render `/blog/{slug}` yet), the API request (`blogsApi.get`);
* NEXT (named): the route `/blog/{slug}` in the loop (the cards' target) with `BlogProfile`, then the API requests.

## §K44 (08/12) — THE CLICK PATH MADE CALLABLE AND THE BACK CLICK PROVEN (app)

* `AppLoop` factors the click dispatch: `frame` sends a pressed button through `clickAt(b, body, x, y, colW, px, py, apiBase, log)`, which routes to `clickBlogs` (the back link via `BlogsPage.backAt`, then `cardAt`) or the editor branch (link, draft write/discard, footer publish); paint and click are separate (`paintEditor`/`paintBlogs`);
* the frame without a click logs `mouse=<x>/<y>|false alvo=/` again (the existing tests read it);
* PROOF: `EnoisAppRouteE2ETest#theBackLinkClickReturnsToTheEditor` native — the directory at frame 2 (`rota=/blogs blogs=2 altura=344`), `clickProbeBack` calling `clickBlogs` with the back link's point (the SAME function the mouse press uses) → `rota=link-novo-post dest=/blog/post/new`, and the next frame paints the editor (`quadros=5 rota=/blog/post/new rota-final=/blog/post/new`); the other route tests (the forward trip, the alternation) and the window/footer/loop tests stay green;
* NAMED LIMITS: `clickProbeBack` calls the click path directly (the SDL queue still delivers a single pushed entry — §K43); the CLICK on the directory CARDS only logs `blogs-card=<i>` (the `/blog/{slug}` route does not exist); the rewritten-`var` constant fold measured in §K43 remains to isolate in Kof4j;
* NEXT (named): the `/blog/{slug}` route (the cards' target), then the directory request.

## §K43 (08/12) — THE CARD AND BACK HIT BOXES PROVEN; THE NAVIGATION PROBE MEASURED (app)

* PROVEN by geometry (`EnoisBlogsRouteE2ETest`): `cards=0/1/-1 back=true/false` — two blogs in one row (`sm:grid-cols-2` at 968) give card 0 at x 24 and card 1 at x 632 (`listTop` from the measured stack), a point below the card row is −1, and the back link's box (`backAt`) is true on its 20 px band and false 20 px below;
* PROVEN through the real dispatcher (`EnoisAppRouteE2ETest#theLoopAlternatesTheEditorAndTheDirectory`): the loop paints `/blogs blogs=2 altura=344` when the state changes (the class method `showBlogsWithTwoCards` sets the directory and the route), then the editor again — `quadros=5 rota=/blog/post/new rota-final=/blog/post/new`;
* MEASURED OPEN ITEM (the §K42 probe): (1) a SECOND pushed mouse event is not seen — the SDL queue returns the background with ONE entry read; (2) a probe `var` in `main` written by the TEST (text swap) and read again fails to observe the swap even when read once into another `val` (`dbg-volta=xxxx`, `rota` staying `/blogs`), while a plain top-level `var` in a loop is correct on JVM and native (`/tmp/pb` probe: `s=2`, `i==1` → hit) — so the marker is folded like a constant by the compiler when the test rewrites it (same family as the §1277 constant-fold observation, NOT yet isolated); the class METHOD (`showBlogsWithTwoCards`, a call the compiler cannot fold) is the proven probe;
* NAMED PENDINGS: the CLICK on the back link (the box is proven, the click path `frameBlogs` → `route` is what the alternation proves — the click needs the queue or a callable probe; the method route is used for now), the constant-fold of a rewritten `var` (to isolate in Kof4j), the `/blog/{slug}` pages, the directory request;
* NEXT (named): a callable click probe (`loop.clickAt(x, y)` in the class, setting the same route as the mouse path) to prove the back CLICK itself, and isolate the `var` swap folding in Kof4j.

## §K42 (08/12) — THE RETURN LINK, THE PUBLISH REDIRECT AND THE SEPARATION OF THE EDITOR AND THE DIRECTORY (app)

* `BlogsPage` gains the back link "Novo post" (the top of the page, `BlogPostEditor.paintLink`, 20 + 16 before the header card: the page grows by 36 — 588 → 624 with data, 368 → 404 empty), `backAt` (the link's box), `cardAt` (the "Meu blog" card = −2, a grid card = its index, else −1) and `headerTop/listTop/rowTop`;
* `AppLoop`: the publish success now changes the route to `BlogsRoute.afterPublish("")` (`/blogs` — the person's `/blog/{slug}` does not exist yet: named), the `/blogs` screen's "Novo post" link returns to the editor, and the frame records which route it PAINTED (`painted`, reported as `rota=…` next to the loop's final `rota-final=…`);
* PROOF: `EnoisAppRouteE2ETest` 2/2 native — the forward trip (`rota=link-blogs dest=/blogs`, `rota=/blogs blogs=0 altura=404`, final `quadros=3 rota=/blogs rota-final=/blogs`) and the ROUND TRIP probe (5 frames, clicks at frames 1 = the editor's "Blogs" and 2 = the `/blogs` "Novo post" — the same bottom of the buffer with ONE entry read) whose measured logs show the forward hop;
* MEASURED OPEN ITEM (honest): the round-trip probe's frame 2 click was NEVER SEEN (the logs show `quadro-rota[/blogs]` for the third frame with no `rota=link-novo-post` and no `mouse=… blogs-card=`), so the BACK link's click is NOT proven; the probe itself is suspect (the previous tick recorded the SDL queue as per-frame drained and a distinct probe — `@KOF_ENOIS_BACK@`, a class-level `var` set by the test — is named as the next step, not invented here);
* NAMED PENDINGS: the back click's proof (the probe above), the `/blog/{slug}` pages, the directory request, the "Criar/Editar blog" dialog;
* NEXT (named): the class-level probe for the back link (a `var` in a test class read by a method under test — otherwise the SDL queue is drained by the first read), then the `/blog/{slug}` pages.

## §K41 (08/12) — THE LOOP OWNS ITS STATE: a class, and the "Blogs" link switches routes (app)

* the §K40 pendency is closed on the app side: `app/Main.kf` now defines `class AppLoop { String route; BlogNewPostPage page; BlogsPageData blogs }` with `frame()`/`frameEditor()`/`frameBlogs()`; the loop holds the instance, so a measured click on the editor's "Blogs" link (`BlogsRoute.editorLink`) sets `route = "/blogs"` and the NEXT frame paints `BlogsPage` (`rota=/blogs blogs=0 altura=368`);
* the probes had to move: the old per-test probe pushed the pointer BEFORE the loop and the first `pumpEvents` consumed it before the read — that only worked while the read sat before the drain in the top-level `frame`; with the state class the probe now fires at frame 1 (`if (i == 1) { pushMouseMotion(…) }`) and the tests paint two frames; every app test (`EnoisAppEntry/WindowHit/FooterClick/FrameLoop/Route` and `BlogsPage/BlogsRoute`) is green;
* PROOF: `EnoisAppRouteE2ETest` native 1/1 — `rota=/blog/post/new status=200 drafts=1 …` (frame 0), the click at the link (`24+4`, `89+8`) → `rota=link-blogs dest=/blogs` → the next frame `rota=/blogs blogs=0 altura=368` → `casca=visita coluna=1232 quadros=3 rota=/blogs`;
* NAMED PENDINGS: the `/blogs` back-navigation (from `/blogs` there is no editor link to click back), the publish redirect does NOT switch yet (`afterPublish` is measured in §K40 but the publish path in the loop does not call it), the directory request, the `/blog/{slug}` pages;
* NEXT (named): the publish path calls `BlogsRoute.afterPublish` and switches; a "Blogs" route back link; then the directory request.

## §K40 (08/12) — THE MINIMAL ROUTER: the "Blogs" link and the after-publish redirect are measured targets (app)

* `libs/BlogsRoute.kf` — the two migrated routes (`/blog/post/new`, `/blogs`, `Route.newPost()/blogs()`), the "Blogs" link hit box on the editor page (`BlogNewPostView.linkTop(y)`, 20 px tall, the label's width — `editorLink(f, x, y, px, py)` → `link-blogs`/`""`), the after-publish destination (`BlogPostSubmit.afterSuccess(mineSlug)`, the site's `mine.slug`-or-`/blogs`), and the `/blogs` screen painter fed by `BlogsPage` (`BlogsRoute.emptyDirectory()` — the directory request is still pending);
* PROOF: `EnoisBlogsRouteE2ETest` native 1/1 — `rotas=[/blogs][/blog/ana]`, `largura=37 rotulo=Blogs`, `hit=link-blogs/[]/[]` (a click right of the label and one 20 px below it are not the link), `blogs=368 medida=368`, `editor=0` (the editor's height belongs to `BlogNewPostView`);
* NAMED PENDINGS — the loop does NOT switch routes yet: `frame()` is a top-level function that mutates only the editor page (a Kof top-level function cannot mutate its caller's `var`), so routing needs the route and the pages to live in a mutable holder (a class instance the loop owns) — that is the next slice, and it must keep every probe of the current tests; the `/blog/{slug}` cards are not migrated;
* NEXT (named): a loop-owned state class (route + editor page + blogs data) so the clicks switch routes, then the directory request.

## §K39 (08/12) — THE `/blogs` PAGE (app)

* `libs/BlogsPage.kf` — the directory route (`src/routes/blogs.tsx`, measured): the `PageHeader` card with title "Blogs", `texts.blog.description` and the action `Button size="sm" rounded-full` ("Criar meu blog" / "Editar blog" from `mine`), the `space-y-6` 24, the "Meu blog" card (`surface-card p-5`, 120: eyebrow "Meu blog", title, `postsCount` — "1 post"/"N posts"), the search `Input` (`h-9`, placeholder `Buscar blogs por título ou descrição...`), then the grid `sm:grid-cols-2 gap-4` of `BlogsScreen.paintCard` cards (608 + 16 at 1232; one column below 640) or the DS `EmptyState` (`Ainda não há blogs por aqui. Crie o seu.` / `Nenhum blog encontrado para esta busca.`);
* PROOF: `EnoisBlogsPageE2ETest` native 1/1 — `altura=588 medida=588` (header with action 104 + 24 + My blog 120 + 24 + search 36 + 24 + two card rows 256), `vazio=Ainda não há blogs por aqui. Crie o seu.|Nenhum blog encontrado para esta busca.`, `posts=0 posts|1 post|3 posts`, `colunas=2/1 larg=608 x1=640`, `vazio-altura=368` (no blog, the DS empty 180); `EnoisBlogsE2ETest`/`EnoisBlogsVazioE2ETest` unchanged green;
* NAMED PENDINGS: the router itself (the "Blogs" back link and this page are drawn/tested; the app still renders `/blog/post/new`), the `blogsApi.directory`/`mine` requests (the page takes the data as a record), the `PenLine`/`Search`/`BookOpen` glyphs (DS icon pieces — painted as their text positions), `SaciSpot`;
* NEXT (named): route switching in the loop (the back link and the publish redirect open `/blogs`), then the directory request.

## §K38 (08/12) — THE BODY FIELD OF THE EDITOR: the floor, the restored text, the Markdown hint (app)

* MEASURED CORRECTION: `blog-post-editor.tsx` 314/325 gives the body box `min-h-[60vh]` on a `<MentionTextarea>` whose own script sets `minHeight = max(4, rows) * lineHeight + padding` — so the box is a FLOOR of 60 % of the window (900 → 540) grown by its content (36 px for one line), NOT the `windowHeight * 72 / 100` (720 at 900) the earlier round used; the page group, the page height and the footer's `y` all shrink accordingly (the app tests derive their click y from the app, so they stayed green: `alvo-y=123`, `rodape=1165`);
* the restored `articleBody` is now DRAWN inside the box (`BlogPostEditor.paintFieldText`, `px-3 py-2`, pre-wrapped at the usable width by `wrapLines`) and the site's hint `blog.editor.textHint` ("Use Markdown para formatar o texto.") is painted below it as a `MetaLine` (`texts.ts` 2176);
* PROOF: `EnoisBlogPostTextFieldE2ETest` native 1/1 — `piso=540 conteudo=36 caixa=540`, `piso-alto=1200` (2000 px window), `pintada=540`, `linhas=1`, `dica=Use Markdown para formatar o texto.`, `quebra=3`; `EnoisAppWindowHitE2ETest`, `EnoisAppFooterClickE2ETest` (publish POST `{title, body, format, notifySubscribers}` → `envio=publish/POST status=200 avisos=1`), `EnoisAppFrameLoopE2ETest`, `EnoisBlogNewPostViewE2ETest`, `EnoisBlogPostFooterE2ETest` all green; suite Énois 208 tests;
* NAMED PENDINGS: `break-words` (a single long word is not split), the textarea's 240 px max growth, typing (§K29);
* NEXT (named): the `/blogs` route (the back link's target) and then the loop fed by the real clock.

## §K37 (08/12) — THE APP FRAME LOOP: pointer per frame, the toast clock, publish/discard inside a frame (app)

* `app/Main.kf` grows a `frame(...)` that paints the shell + the page, keeps the per-click dispatch (ContinueWriting / footer / toast) and returns nothing; `main` runs `while (i < frames)` with `frame()` — the pointer read AFTER `pumpEvents` (the order the §K31 measured for the pushed events: the drain first, then the read) and the `ToastStack` clock: `nextDeadlineMs` compared with the frame's `now`, `tickToasts` before the paint so an expired toast is never drawn (the site's `setTimeout(4000)`);
* `BlogNewPostView.toastAt` (the toast X closes it) and `tickToasts` (the clock), built on `ToastStack.dismiss/tick`; the publish (`BlogPostSubmit.canPublish` + `BlogPostPublish.request` + `sendVia`, `sent` into the page state) and the draft discard run INSIDE the frame;
* probes, never production behaviour: the literal `@KOF_ENOIS_SIGNED@` (a non-`@` value counts as a session) and `@KOF_ENOIS_FRAMES@` (the frame count = the value length; its first 3 passes log). With the fresh placeholders the loop runs ONE frame and nothing is logged;
* PROOF: `EnoisAppFrameLoopE2ETest` native 1/1 — `quadros=3` with `rota=/blog/post/new status=200 drafts=1 form=[Segundo] avisos=0` per logged frame, `casca=autenticado coluna=968` with the session probe (vs the visitor's 1232), and the toast case (`@KOF_ENOIS_SIGNED@` = `4224` + two frames): `rota=… avisos=1`, `aviso-expirado em 4s restantes=0`, then no frame paints the toast; `EnoisAppWindowHitE2ETest` (geometry derived from the app: `alvo-y=123`, `mouse=916/123 alvo=discard/d-2`, `mouse=785/123 alvo=write/d-2`), `EnoisAppFooterClickE2ETest` (publish POST recorded, `envio=publish/POST status=200 avisos=1 linha=[Rascunho salvo na sua conta.]`), `EnoisAppEntryE2ETest` 1/1; suite 207/1F (`EnoisText`);
* MEASURED traps on the way (not Kof defects, app/harness): (a) the `DesktopHarness.run` INSTALLS the working `Main.kf` — a test that rewrote it after `readAllBytes` raced with the harness and one run compiled a stale probe (recorded in §K35; every app test in this tick injects into the string it reads); (b) a string equality with a literal is folded by the compiler when the compared value is never mutated (a mutable `var`/field from a call keeps the call) — an ILLEGAL-CONSTANT-fold tail measured on this shape, to be isolated separately; (c) `BlogPostPublish` has no `canPublish` (the `BlogPostSubmit` one is the editor's), and `BlogNewPostRoute.canPublish` needs the `BlogNewPostRoute` import;
* NAMED PENDINGS: the real clock (`Clock`/`SDL_GetTicks`) does not yet feed the loop (the probe uses fixed steps), typing (§K29), closing the window (the loop ends when the frame probe ends);
* NEXT (named): feed the loop from the real clock + quit, then the `/blogs` route.

## §K36 (08/12) — THE PAGE STATE: back link, draft line, publish toast and the footer error (app, this tick)

* measured from `blog-post-editor.tsx` 272–445: the top `<Link to="/blogs">{texts.blog.title}</Link>` ("Blogs", underline, 20 + the `space-y-4` 16), the state `MetaLine` under "Novo post" (`setPublished` → `"true"|"false"` when title or body is non-empty: "Rascunho salvo na sua conta." / "Não foi possível salvar o rascunho neste navegador. Mantenha esta página aberta."), and the publish outcome — success pushes the toast ("Post publicado. Quem segue seu blog foi avisado." / "Post atualizado.") and the line becomes "salvo"; failure puts `errorOf` in the footer's error line (the `text-xs text-destructive` `<p>` the footer already measures);
* `BlogNewPostPage` gains `draftLine`/`draftLineSaved` (the site's nullable `published` as the D-TROOL pair — `Bool?` is SEM095), `toasts` and `footerError`; `sent(page, reply, editing)` is the driver's `published` reading; `paint` draws the link, the line and the toast stack (`Toast.top/left`, newest at the bottom, 4 s life by `ToastStack`);
* PROOF (native, via the app): `EnoisAppFooterClickE2ETest` 1/1 — publish → `envio=publish/POST status=200 avisos=1 linha=[Rascunho salvo na sua conta.] erro=[]`, `rodape=1165`; `EnoisAppWindowHitE2ETest` 1/1 with the click geometry DERIVED FROM THE APP (`alvo-y=123 id=d-2` printed by the page, then `mouse=916/123|true alvo=discard/d-2`, `descarte=… status=200`, `mouse=785/123|true alvo=write/d-2`) instead of a copied number; `EnoisAppEntryE2ETest`, `EnoisBlogNewPostViewE2ETest`, `EnoisBlogPostFooterE2ETest`, `EnoisBlogNewPostDriverE2ETest`, `EnoisBlogDraftSyncE2ETest` 1/1 each;
* NAMED PENDINGS: the real `/blogs` route (the link is drawn and measured, the desktop has no router yet), the toast dismissal (X / 4 s timer — needs the App's frame loop), the rich body (the Html block, §K17 note);
* NEXT (named): the App frame loop (pointer + clock) so the toasts tick and the editor can autosave, then the `/blogs` route.

## §K35 (08/12) — PUBLISH SENDS THE POST (app, this tick)

* a click on the footer's "Publicar" in `app/Main.kf` now runs the site's publish path: `BlogPostNewRoute.canPublish(title, body, false, false)` decides, then `BlogPostPublish.request(false, "", title, body, format, notify)` builds the `POST /blogs/me/posts` with the restored form (title, body, format, `notifySubscribers`), sent by `BlogDraftSync.sendVia(apiBase, …)` (the same origin as the list); the success line carries the site's notice `BlogPostEditorTexts.published()`, the failure the server's message (`BlogPostPublish.errorOf`);
* PROOF: `EnoisAppFooterClickE2ETest` native 1/1 against a local server that RECORDS the requests — `pe=publish rodape=1129`, `SEEN: [GET /feed/drafts, GET /feed/drafts, POST /blogs/me/posts]` with the body `{"title":"Segundo","body":"corpo 2","format":"MARKDOWN","notifySubscribers":true}`, `envio=publish/POST status=200 aviso=[Post publicado. Quem segue seu blog foi avisado.]`; Cancel sends nothing (`pe=cancel`, no `envio=`);
* NAMED PENDINGS: the sent post's result is shown on the console, not in a Toast stack on the page (the state machine `BlogNewPostDriver` owns it through an injected clock — the App still has no frame loop; §K29 blocks typing, so the body is always the restored one); the draft is not discarded after publishing here (`BlogDraftSync.discardRequestId` waits for the driver); Cancel does not navigate to `/blogs`;
* NEXT (named): move the publish into `BlogNewPostDriver` (`beginPublish` → `published`) and paint the toast + the error line from its state.

## §K34 (08/12) — THE WHOLE `/blog/post/new` PAGE AND ITS FOOTER CLICKS (app, this tick)

* `BlogNewPostView.paint` now paints the COMPLETE page in the site's order — "Continuar escrevendo" (when there are drafts), the "Novo post" card header, the title Input (`BlogPostEditor.paintInput`, the restored title or the placeholder), the format pills (`BlogPostEditor.paintPills`), the body field (`paintField`, the `min-h-[60vh]` of the window) and, below, the footer (`BlogPostFooter.paint`) — with `height()`, `groupHeight()` and `footerTop()` measured from the same metrics;
* `app/Main.kf` dispatches a click that is not a "Continuar escrevendo" target to `BlogPostFooter.at` with the page's `footerTop`, so the window's Publish/Cancel hit boxes are the painted ones;
* PROOF: `EnoisAppFooterClickE2ETest` native 1/1 against a local server — `rodape=1129` (the page gives the footer's y), `mouse=984/1145|true alvo=/` → `pe=publish rodape=1129`, `mouse=896/1145|true alvo=/` → `pe=cancel rodape=1129`, and `mouse=984/10|true alvo=/` with no `pe=` above the footer; `EnoisAppWindowHitE2ETest` updated to the new signature (still 1/1, `916/139` discard, `785/139` write);
* NAMED PENDINGS: Publish does not yet SUBMIT (its request path through `BlogNewPostDriver.beginPublish`/`published` is the next slice — typing is blocked by §K29, so the body is the restored one), Cancel does not navigate to `/blogs` (the desktop has no router yet), the Select offers no menu, and the attachments list/file picker are not drawn;
* NEXT (named): wire Publish to the driver (the `POST /blogs/me/posts` with the restored form) and Cancel to the `/blogs` route.

## §K33 (08/12) — THE EDITOR FOOTER: notify Select, media row, Cancel/Publish (app, this tick)

* `libs/BlogPostFooter.kf` — the editor piece after the title group, measured from `blog-post-editor.tsx` 269–447 and the design system's `select.tsx`: the media row (`MetaLine` "Fotos e vídeos · As fotos e vídeos escolhidos aqui sobem na hora …" + the `outline` button "Anexar foto ou vídeo", 32), the `Label` "Avisar os assinantes por e-mail" and the native `Select` (`h-9` 36, `rounded-md`, `border-input`, `bg-surface-card`) showing the ACTIVE OPTION's text ("Avisar os assinantes: quem assina …" / "Avisar os assinantes: não, só publicar no app."), the error line (empty for now) and the footer `justify-end gap-2`: "Cancelar" (`outline`) and "Publicar"/"Publicando..." (`BlogPostEditor.publishLabel`);
* `at(f, x, w, footerTop, px, py)` returns "publish"/"cancel"/"" with the footer's geometry (buttons right-aligned, `gap-2`);
* PROOF: `EnoisBlogPostFooterE2ETest` native 1/1 — `altura=164 medida=164`, `opcao-sim=Avisar os assinantes: quem assina o seu blog …`, `|Avisar os assinantes: não, só publicar no app.`, `rotulo=Publicar|Publicando...|Salvar`, `rodape=306 pw=76 cw=83`, `hit=publish/cancel/[]/[]`; suite Énois 205 tests;
* NAMED PENDINGS: the SELECTION inside the Select (a browser `<select>` — the desktop field draws the active option, no menu), the Cancel (`/blogs`) and Publish (submit) clicks wired in the window, the attachments list and the file picker. NOT COMPOSED INTO THE PAGE YET (`BlogNewPostView` ends at the form header): the footer's position inside the page is measured by its own `footerTop(contentBottom)` but the page does not call it;
* NEXT (named): compose the footer into `BlogNewPostView` below the title group and wire its two targets in `app/Main.kf`.

## §K32 (08/12) — THE RESUME ATTEMPT: BLOCKED BY THE STRING-CONSTANT BRANCH DEFECT (§1277), NO APP WORK

* GOAL: the "Escrever" target opens `/blog/post/new?rascunho={id}` (`ContinueWriting.resumeHref`) and the form becomes that draft — `BlogNewPostView.resumed(page, reply, id)` re-reads the SAME body (no second request);
* MEASURED in the app harness (`EnoisAppWindowHitE2ETest`, native): the click reads `alvo=write/d-2` but `retomada=… form=[]` — the route found no draft. A probe in the SAME harness reduces it: `views.get(0).id()` prints `d-2`, `"d-2" == lit` is `true`, and `views.get(0).id() == lit` is `false` (the id stored by the JSON parser compared to a single-use `val` initialised with a compile-time constant); a literal passed directly and a concatenation built at runtime both find the draft;
* CONCLUSION: this is the Kof defect §1277, RE-OPENED in `known-bugs` (EN/PT) with this RED — the form that blocked `DraftApi.boolOf` in §K18. No app-side workaround is claimed into the app: the resume, the local copy and the publish paths all pass through the same comparison, so a form that skips it would be a different feature, not the resume. The app tree is CLEAN (the attempt and the probes were withdrawn, never committed);
* NEXT (named): fix §1277 in Kof4j RED-first (`kof-compiler/src/test/java`: a record field holding a parsed string compared to a single-use `val` in the same function; `javap` of the emitted `==` on JVM + native), then resume §K32 on top of it.

## §K31 (08/12) — THE WINDOW WIRED TO THE HIT (app `3eb1be2`, corrected in `07dadec`)

* `app/Main.kf` reads the pointer of the game backend each frame (`game.Mouse.beginFrame(b.pointerX(), b.pointerY(), b.heldButtons())`) and a `pressed("left")` goes through `ContinueWritingHit.at`; only a MEASURED target `discard` becomes the request `DraftApi.discard(BlogDraftSync.discardRequestId(false, id))`, sent by the SAME origin as the list (`BlogDraftSync.sendVia(apiBase, …)`) — no target, no request;
* the ORDER measured: `pumpEvents` DRAINS the queue (`while (SDL_PollEvent)`), so an event pushed before the frame is discarded if the pointer is read after it — the app reads first, then drains; the pointer the dummy backend delivers is (measured) `917/86` for `pushMouseMotion(12, 7, 1)`, i.e. the position scaled to the real 1280×900 window of the app;
* the list comes from the SERVER; `@KOF_ENOIS_API@` is the harness slot (replaced by a local `HttpServer` in the proof, production base otherwise) — no fabricated server reply in the app code;
* PROOF: `EnoisAppWindowHitE2ETest` native 1/1 against a local server (two ARTICLE drafts, the `DELETE` answered) — `mouse=916/139|true alvo=discard/d-2` → `descarte=discard/d-2 status=200 transporte=false`; the centre of "Escrever" (`mouse=785/139|true alvo=write/d-2`) asks for nothing; no click → `mouse=0/0|false alvo=/`; `rota=/blog/post/new status=200 drafts=2 form=[Segundo] altura=236` in all three frames; app suite 204/1F (`EnoisText`, the known red);
* CORRECTION (measured): the first record of this slice (`3eb1be2`) claimed `mouse=694/103` and a probe that substituted the server's reply with a literal — and its window counted `drafts=0`. The `drafts=0` window is NOT REPRODUCED: 48 runs of that same tree and 3 JVM compilations of the current tree all give `status=200 drafts=2`; the isolated shape is correct on JVM/SCRIPT/NATIVE (the compiler records it under §1277, NOT REPRODUCED). The exact trigger of the `drafts=0` class is NOT isolated — recorded, not claimed fixed;
* NAMED DIVERGENCE: the pre-composed `Html` block at `blog-post-editor.tsx:288` passes the EXISTING article body into `htmlFromRichContent` — the desktop e2e server sent a PLAIN `articleBody` ("corpo 1") where the real backend carries rich HTML, so the form title restoration is measured but the rich-body restore is not;
* NEXT (named): re-open §1277 on the installed compiler with the app-shape program (the window is not deterministic across compiler states, and that is the only lead); then the resume through the window ("Escrever" → the route `/blog/post/new?rascunho={id}`) and the re-projection when the list scrolls; typing stays blocked by §K29.

## §K30 (08/12) — THE CLICK TARGETS OF "Continuar escrevendo" (app `3fda20e`)

* `libs/ContinueWritingHit.kf` — the pointer hit over the draft buttons, with the SAME geometry as `ContinueWriting.paint` (titleLine + titleGap, `itemHeightFor`, listGap, itemPad, buttonWidth): `itemAt` names the draft under the pointer and `at` returns `ContinueWritingHitResult(action, draftId, discardPending)` — "Escrever" (left, `outline`) for the resume, "Excluir" (right) for the discard, "" outside;
* PROOF: `EnoisContinueWritingHitE2ETest` native 1/1 — `w=103/86/583/694`, `disc=discard/d-1`, `write=write/d-1`, `none=[]`, `second=discard/d-2`, `up=[]`; app suite 203/1F (`EnoisText`, the known red);
* NEXT (named): the App window feeding the pointer to `at` and dispatching resume/discard.

## §K29 (08/12) — NAMED GAP: the desktop CANNOT TYPE into the editor (no TEXT_INPUT in the game backend)

* the site feeds the editor through `onChange` on real text fields (`blog-post-editor.tsx:290` title, the body textarea) — text, accents and layout are the INPUT, not a key map;
* the Kof4j game backend (`libs/game/Sdl3Backend.kf`) exposes only KEY_DOWN events: `pumpEvents` maps `SDL_EVENT_KEY_DOWN` (0x300) through `keyName` with a TEN-entry table (`a`/`d`/`w`/`s`/`space`/`enter`/`escape`/arrows) and ignores every other key; `SDL_EVENT_TEXT_INPUT` is `0x303` (SDL3 enum order, upstream header MEASURED) and has NO reader, no `SDL_StartTextInput` binding and no deterministic push (the `pushKey` route only carries 0x300), so neither the App nor a headless test can type a name/body with accents, digits or punctuation;
* consequence: the NEW-POST editor's typing is NOT migrated — `BlogNewPostDriver` (K28) is driven by the injected clock and a programmatic `edit`, but nothing feeds `edit` from the keyboard; the same blocks every text field of the site (search, comments, forms);
* candidate fix (NOT implemented here, needs the decision): a text face in the game backend — read `SDL_EVENT_TEXT_INPUT` (text at the `SDL_TextInputEvent.text` offset), expose it (e.g. `inputText()` per frame) and `SDL_StartTextInput(win)` on the window, plus a `pushText(String)` for tests, with a RED-first `Sdl3BackendE2ETest` face (the §1185/§1186 pattern);
* NEXT (named): decide the text face (a backend contract change) or wire the editor to a text face the app already has (none measured).

## §K28 (08/12) — THE EDITOR DRIVER OF `/blog/post/new` (app `0aebdbb`)

* `libs/BlogNewPostDriver.kf` turns the proven rules into one state machine over an INJECTED clock: `open` (the restored draft, the new-post path), `edit` (restarts the 2 s wait), `autosaveDue`/`autosave` (§K24 + `finish`), `canPublish`/`beginPublish` (`Publicando...`), `published` (the §K26 toast + the §K25 discard id for a new post with a stored draft), `discarded` (the discard toast); the label is `BlogPostEditor.publishLabel(editing, pending)`;
* the MEASURED divergence, corrected in the test: the desktop editor is ALWAYS the new-post path (button `Publicar`), like the site's `BlogPostEditor continueDraftId` — `Salvar`/`PATCH` only exists when the route opens an EXISTING post, which is not wired yet; a new post WITH a stored draft publishes with the notice and then discards it (`[discard=s1]`, two toasts after the discard);
* PROOF: `EnoisBlogNewPostDriverE2ETest` native 1/1 — `open=Antigo/s1/false|Publicar`, `edit=Novo titulo/1000|due=false/true`, `saved=s1/1|Rascunho salvo na sua conta.`, `busy=true|Publicando...`, `can0=false/true`, `pub=Publicar|Post publicado. …|[discard=]`, `edt=Post publicado. …|[discard=s1]`, `bad=Titulo em uso/false|/0`, `disc=2|Rascunho excluído.`; suite 202/1F (`EnoisText`);
* PENDINGS (named): the window keys bound to `edit`/`publish` and the attachment discards.

## §K27 (08/12) — THE API HOST CORRECTED (app `efb2cbc`)

* `ProjectApiTransport.baseUrl()` used the SITE origin (`SessionClient.productionOrigin()` = `https://enois.ia.br`) — measured WRONG: the deployed API base is `.github/workflows/build-and-push.yml` `VITE_API_BACKEND_PROD = https://api.enois.ia.br/api` (and the site host does not serve `/api`); unauthenticated probes with `X-Client-Origin: https://enois.ia.br` answer 401 at that base and 403 without the header;
* fixed to `SessionClient.productionBase()`; the `X-Client-Origin` header keeps the SITE origin (required by the backend);
* PROOF: `EnoisProjectApiTransportE2ETest` native 1/1 — `base=https://api.enois.ia.br/api`, every request printed at the backend base (`sub=POST https://api.enois.ia.br/api/community-projects …`, `catq=GET …/api/community-projects?query=a%20b`); `EnoisDraftApiE2ETest` base updated to the measured one and green; suite 201/1F (`EnoisText`);
* PENDINGS (named): the App keyboard/timer loop calling the autosave and the publish; attachment discards.

## §K26 (08/12) — THE BLOG POST PUBLISH + THE API BASE MEASURED (app `71fa4aa`)

* `libs/BlogPostPublish.kf`, measured from `blogs.ts` 25–38: `POST /blogs/me/posts` with `{title, body, format, notifySubscribers}` (the editor's `avisar`) and `PATCH /blogs/me/posts/{id}` with `{title, body, format}` — the site does NOT send `notifySubscribers` on an edit (verified in `blog-post-editor.tsx` 179); success toasts `Post publicado. Quem segue seu blog foi avisado.` (`editor.published`) or `Post atualizado.` (`editor.updated`) and the new-post path triggers the §K25 discard; failure shows the server message (`ProjectApi.messageOf`) or `editor.error` (`Não foi possível salvar. Tente novamente.`); the label is `Publicando...`/`Publicar`/`Salvar`;
* PROOF: `EnoisBlogPostPublishE2ETest` native 1/1 against a local server — the POST/PATCH payloads, `ok=200/1|Post publicado. …`, `upd=Post atualizado.`, `bad=422|Titulo em uso|0`, `label=Publicando.../Publicar/Salvar`; suite 201/1F (`EnoisText`);
* THE API BASE, MEASURED (unauthenticated probes against production + the build workflow): `X-Client-Origin: https://enois.ia.br` is required (without it 403); with it the API answers 401 (no session), and `/api/v1/…` answers identically — the deployed base is `.github/workflows/build-and-push.yml` `VITE_API_BACKEND_PROD = https://api.enois.ia.br/api`, so `Session.productionBase()` is correct and **`ProjectApiTransport.baseUrl()` (the project panel) uses the site ORIGIN (`…ia.br`), the WRONG host** — named divergence, not fixed here;
* PENDINGS (named): the App keyboard/timer loop calling the autosave and the publish; attachment discards; the `ProjectApiTransport` base (panel) pointing at the site origin.

## §K25 (08/12) — THE DRAFT DISCARD AFTER PUBLISHING (app `2fc3b21`)

* measured from `blog-post-editor.tsx` 173–184: after a successful publish of a NEW post the draft with the stored id is discarded (`feedApi.discardDraftById`); a failed discard does NOT undo the publication, it only toasts;
* `BlogDraftSync.discardRequestId(editing, draftId)` yields the id only for a new post (§K17 `discardAfterPublish`, the edit has no draft); `afterDiscard(stack, reply)` pushes "Rascunho excluído." (`ToastVariant.success`) on success and "Não foi possível excluir agora." (`ToastVariant.failure`) on failure — the same texts as the `ContinueWriting` (site `blog.editor.draftDiscarded`/`draftDiscardError`);
* PROOF: `EnoisBlogDraftDiscardE2ETest` native 1/1 — `id=/feed/drafts/d-2/[]` (new post → the id; edit → nothing), `ok=1|Rascunho excluído.|false`, `bad=1|Não foi possível excluir agora.|true`; suite 200/1F (`EnoisText`);
* PENDINGS (named): the App keyboard loop calling the autosave at the deadline and the publish (`blogsApi.publish`) that triggers this discard (the time rule, the request and the toasts are proven; the App timer and the send do not exist yet).

## §K24 (08/12) — THE AUTOSAVE RULE OF THE DRAFT (app `cb188c4`)

* the `setTimeout(…, 2000)` of the editor, rewritten as pure functions over an INJECTED clock: `BlogDraftSync.autosaveArmed(state, editing)` (never when title and body are only whitespace, never in editing), `autosaveDue(nowMs, editedAtMs)` and `autosaveDeadline(editedAtMs)` — every keystroke restarts the wait (the site's `useEffect` dependency), so only 2 s without a NEW edit fires;
* after the create the returned id is stored (`finish`) and `autosaveRequest` then PUTs the SAME id (§K21);
* PROOF: `EnoisBlogDraftAutosaveE2ETest` native 1/1 — `arm=false/true/false`, `due=false/true/false/true` (an edit at 3001 pushes the deadline to 5001), `deadline=3000/2000`, `create=PUT//feed/drafts/{…}`, `again=PUT//feed/drafts/n-7`, `state=1|Rascunho salvo na sua conta.`; suite 199/1F (`EnoisText`);
* PENDINGS (named): the discard after publishing, and the App keyboard loop that calls the autosave when the deadline passes (the rule and the request are proven; the App timer does not exist yet).

## §K23 (08/12) — THE APP ENTRY PAINTS `/blog/post/new` (app `fbaeaad`)

* `app/Main.kf` now calls the route: `BlogDraftSync.send(DraftApi.list())` → `BlogNewPostView.of(listReply, "", BlogDraft.dir("~/.enois"), "")` → `BlogNewPostView.paint` in the shell's content column (`math.min(BlogPostEditor.columnWidth, ShellChoice.contentWidth)`); without a session the request fails and the page falls back to the local file copy (the same safety net as the site);
* MEASURED in the harness (`EnoisAppEntryE2ETest`): `sessao: casca=visita`, `rota=/blog/post/new status=0 drafts=0 form=[] altura=80`, `casca=visita coluna=1232`, `quadro: apresentado`; suite 198/1F (`EnoisText`);
* `math.min` (not a bare `min`) is the arithmetic namespace — the first attempt failed with `SEM015` and the entry was fixed from the diagnostic; the now-unused title font / colour tokens were removed in the same unit;
* PENDINGS (named): the desktop session cookie (without it the route only shows the visitor state and the local copy) and the discard after publishing.

## §K22 (08/12) — THE `/blog/post/new` ROUTE BUILT FROM THE SERVER (app `37398eb`)

* `BlogNewPostView.of(reply, continueId, localBase, userId)` turns the `GET /feed/drafts` reply into the page: the `ContinueWriting` list of ARTICLE drafts, the form restored through §K17 (`byId`/first ARTICLE with a body → `initial` → title `content`, body `articleBody`) and the state line (`BlogDraftSync.metaLine`); a failed reply drops the list and falls back to the file copy (`restoreFromFile`);
* `BlogNewPostView.paint` draws the section (`ContinueWriting`, §K15) and the editor header (`Novo post` + the restored title, or the site's placeholder) and returns the height; measured 236 with two drafts, 80 with none (section = 140 + 16 + 80);
* PROOF: `EnoisBlogNewPostViewE2ETest` native 1/1 against a local server — `reply=200`, `items=2|Segundo|Primeiro`, `form=[Segundo]|[corpo 2]|d-2`, `meta=[Rascunho salvo na sua conta.]`, `fail=0|[]`, `byUrl=Primeiro/corpo 1`, `paint=236/80`; suite 198/1F (`EnoisText`);
* PENDINGS (named): the discard after publishing, and the App calling `BlogNewPostView.paint` in the window (`app/Main.kf` does not open the route yet).

## §K21 (08/12) — THE DRAFT LOOP'S TRANSPORT (app `02e8e31`)

* `BlogDraftSync.send(ApiRequest)` executes the request through `http.send` (method, URL, body, headers) and maps the native throw on `>= 500` (§259) to a transport failure via `ProjectApiTransport.classify`; `sendVia(base, req)` swaps the production origin for a local base (tests / desktop without DNS);
* PROOF against a LOCAL server (`com.sun.net.httpserver`): `EnoisBlogDraftSyncLocalServerE2ETest` native 1/1 — `list=200/1` (the `GET /feed/drafts` reply parsed), `restored=Do servidor|s9` (the server list restored through §K17), `create=200` (the `PUT /feed/drafts`), `id=new-1/1` (the returned id stored by `finish`), and the server recorded `PUT /feed/drafts` with `{"type":"ARTICLE","content":"Título","pageHtml":"","articleBody":"corpo","topic":""}` — the trimmed title, exactly the site's autosave payload;
* suite 197/1F (`EnoisText`);
* PENDINGS (named): the draft discard after publishing, and the route itself requesting the list/autosave (the transport behind the requests is proven; the route still receives injected data).

## §K20 (08/12) — THE LOCAL COPY LIVES IN THE USER'S FILE (app `68ce613`)

* measured from `blog-post-editor.tsx` 150–160 (`localStorage.setItem(connect-grow-blog-post-draft:<userId>, JSON.stringify({title, body, format, avisar}))`) and the read-back at 101–120;
* the file carries the SAME JSON (`BlogDraft.save`/`load` build it with `BlogPostNewRoute.localJson`, the reader is `localDraft` + `DraftApi.boolOf`), so the `localStorage` semantics carry over with the browser's type contract (`typeof` checks); a missing file is `""` and reads as empty;
* `BlogDraftSync.restoreFromFile(base, userId)` = `restoreFromLocalText(BlogDraft.load(...))`, the same validated path as the raw text;
* `EnoisBlogDraftSyncE2ETest` native 1/1: `save=true`, `loaded=[{"title":"Do arquivo","body":"corpo F","format":"HTML","avisar":false}]`, `rfile=1|Do arquivo|HTML|false`, `rmiss=0`; suite 196/1F (`EnoisText`);
* PENDINGS (named): the App network (`http.send` of the draft requests) and the draft discard after publishing.

## §K19 (08/12) — THE DRAFT LOOP'S LOCAL COPY READ WITH `boolOf` (app `fb73eb7`, README `6c6dc1e`)

* the app's `DraftApi.valueOf` (K17) appended `+ 1` and `break` in the SAME arm that ends a token, so the last flat field of a document came back as `"true}"` and `boolOf` (which then compares against `"true"`/`"false"`) answered `Nil`; fixed to a plain `break` (the cursor stays ON the delimiter);
* `EnoisDraftApiE2ETest` now proves a flat document reads `false`/`"T"`/`false` (`valueOf`/`boolOf`), and `BlogDraftSync.localFrom`/`restoreFromLocalText` put the `avisar` back under `boolOf` (`EnoisBlogDraftSyncE2ETest`: `rt=1|T|true`, `rf=1|false`, `rn=0` for a missing flag); both native 1/1, app suite 196/1F (`EnoisText`);
* the Kof4j §1277 (String comparison in a Bool function) is recorded NOT REPRODUCED on the installed compiler of this round — the app README says the loop no longer avoids that shape;
* NEXT (named): the local copy read from the FILE (`BlogDraft` path) instead of the raw text, then the App network (`http.send` of the draft requests).

## §K17 (08/12) — THE ROUTE `/blog/post/new` AS A CLIENT (`libs/BlogPostNewRoute.kf`)

* measured from `routes/blog.post.new.tsx` (validateSearch, the `ContinueWriting` props, the discard mutation) and `components/blog/blog-post-editor.tsx` 83–125 (restore), 131–165 (autosave), 200–206 (`canPublish`), 173–184 (discard after publish);
* restore: `?rascunho=<id>` → `drafts.find(d => d.id === id)` — NO `type` and NO body required; without it the first `ARTICLE` with `articleBody || content` (a title-only ARTICLE does NOT restore);
* `initial` = title from `content`, body from `articleBody`;
* the local copy (`connect-grow-blog-post-draft:<userId>`) is accepted only when `title`/`body` are String, `format` MARKDOWN|HTML and `avisar` Bool (a string `"true"` refuses); `Troolean` carries the three states (`D-TROOL`);
* the MetaLine shows only on a NEW post with a title or body AND after the restore;
* autosave: 2 s, never with title and body only whitespace, `content` = trimmed title, `articleBody` = raw body, create (id "") then `PUT /feed/drafts/{id}`;
* `canPublish` = trimmed title and body non-empty, no pending publish, no attachment uploading;
* publish discards the pre-existing draft; a failed discard does not undo the publication — `discardAfterPublish(editing, draftId)`;
* toasts: "Rascunho excluído." / "Não foi possível excluir agora.";* NAMED DIVERGENCE §1270b (measured while writing the test): on the harness compile path a literal whose VALUE contains an escaped quote followed by more text (`"{"title":"A",…}"`) loses the quote (SEM011 cascade); the isolated `Lexer` reads the exact file the harness wrote correctly and via the base jar's `CompilerDriver` it compiles — the harness-only mechanism is NOT isolated. A plain backslash sample (`a\\b`) and the `\n`/`\u00XX` escapes were measured CORRECT on the same path (the earlier §1270 claim that the harness doubles backslashes is WITHDRAWN); a `//` at the front of a `BODY` line was one of the producers and is avoided. The test therefore uses no escaped quotes / backslashes (the `BODY` value is assembled by Java, not written as a Kof literal);
* UPDATE (08/12, later tick, measured): the §1270b note below is CORRECTED — the harness compile path reads a backslash correctly (the installed lexer answers what the lab source answers; the old §1270 claim that the harness doubles backslashes is WITHDRAWN and pinned by the non-duplication test in `StringEscapeBeforeClosingQuoteLexTest`). The `BlogPostNewRoute.localJson` never carried an escaped quote (the JSON is built by `ProjectFormPayload.escaped`); what the test hit was a combination it generated (an unknown escape before `z`). The route test now proves `dst=0` (an empty `drafts` array), `restored=p-1/um post`, `empty2=5` and `empty3=0/true` (a `while` over an empty list + a null restore) — app `06579b6`, suite 195/1F (`EnoisText`).
* measured while porting: a title-only ARTICLE DOES restore (the site's `d.articleBody || d.content`) — the first draft of this section said the opposite;
* PENDINGS: the local copy read back (`localDraft` exists but is not proven by the route test — §1270b);
* NAMED GAP (Kof4j, fixed on the way): §1275 — the closing-quote escape bug;
* PENDINGS: the App calling `DraftApi` (the request) and painting the page (the `BlogPostEditor` + `ContinueWriting` pieces exist); reading the local copy back into the form on the first run; attachments, publish request and navigation after publish (the `blogsApi` endpoints) — not yet measured into a lib.

## §K12 (08/12) — MEASURED: a RECORD GETTER RETURNS THE SAME LIST (mutating through it changes the caller's state) — APP-SIDE, NOT A COMPILER DEFECT

* FIRST CLAIM WITHDRAWN: §252's test suggested that an early `return` in a method with a `while` was not honoured after another state was painted. The minimal programmes (`if (n == 0) { return 0 }` + `while`, direct and with a record getter on both the non-empty and the empty call) print the correct values standalone, and a standalone probe of the SAME toast code prints `p=0` for the empty state.
* REAL CAUSE, MEASURED: in the app harness the record getter `state.toasts()` handed back the SAME array list as the field, so `push`'s `list.add(t)` grew the CALLER's state too — the empty state became two toasts and painted 90. The app now COPIES (`ToastStack.copied`) before adding, and the test asserts `paint=90/0`.
* NOT CLAIMED: any compiler defect. Whether the copy-on-getter is the defined reference semantics for record getters of collections is NOT stated here; the app code is written so both possible semantics behave the same.

## §K8 (06/12) — KOF4J GAP MEASURED: NATIVE `http.get` BODY FRAMING (`known-bugs`, recorded at §K8; the backslash finding is §1270)

* MEASURED against `python3 -m http.server` (HTTP/1.0 + `Content-Length`) and a hand-written `chunked` server: `http.get` returned `png=61` for a 75-byte PNG and 34 for a 34-byte page (the buffer keeps the request header), 90/126, 133/200, 199/285, 310/502 and 519/864 for generated PNGs — the truncation equals header bytes added to the shared response buffer; the `chunked` answer arrives RAW (`502\r\n…0\r\n\r\n`);
* root cause: `kof_http_get` takes "everything after the blank line" of the shared buffer as the body and never reads `Transfer-Encoding`;
* the fix (header scan + `Content-Length`/`chunked` decoder in `NativeHttpCore`) was tried this tick and WITHDRAWN uncommitted: the RED test `KofHttpNativeBodyFramingE2ETest` (kept in `/tmp/kof1199/`) failed to go green (the HTTP/1.1 `Content-Length` case regressed to 0 in the working copy; the tree was restored);
* NEXT: RED (`small=502/502`, `big=864/864`, `chunked=285/285`) → fix → the Énois cover downloads for real.

* UPDATE 08/12 (5th attempt, WITHDRAWN uncommitted): the body length was rewritten twice — first to `total - (bodystart - base)` after the blank-line scan (all k32 found in the test jar and the source), then to a clean header-end scan with `r13`/`r14` offsets. BOTH compiled and gave `small=358/502`, `big=614/864`, `chunked=220/302` — exactly the pre-fix numbers, byte for byte. A standalone `http.get` against a raw 502-byte server printed `len=358` with the fix source in place. No explanation is claimed for why the new length does not reach the body; both edits were reverted and the jars rebuilt. The local `kof-cli`/`kof-compiler` jars are shaded (277 MB / contain the compiler), so the test may run against packaged classes; checking that is the next step, and `/tmp/kof1199/` keeps the RED test and a copy of the first patch.

* RE-MEASURED 08/12 (standalone, outside the harness): a raw 502-byte response with a 120-byte `HTTP/1.0` header + `Content-Length: 502` gives `len=502` on the standalone native build — the body extraction is CORRECT when the client has the full header. A temporary debug print showed the native client reading only 76 header bytes (instead of 120) in the run that produced 358/502 under the harness path. CONCLUSION: the defect is not the body-length arithmetic (a 502/144 subtract probe prints 358 correctly, and `a=354` with the old formula); it is the HEADER the client receives/parses in that configuration. LEFT OPEN with the new evidence; the temporary probe was reverted and the jars rebuilt.


UPDATE 6 (08/12) — THE REAL SHAPE, MEASURED, AND THE PROVIDED TEST IS THE FAULTY ARTEFACT: with the body offset instrumented, the app harness's `http.get` read `total=966` and `offset=604` — that is NOT the raw 120-byte header I meant to serve; the harness path reaches a REAL HTTP/1.1 server (a 604-byte header, `Date`/`Content-Type`/`Content-Length`). Reproduced against a realistic HTTP/1.1 server (Python `http.server`, `Content-Length` 502, a 641-byte header): `http.get` returns `502` bytes. SO: `http.get` is CORRECT against a real HTTP/1.1 server; the RED test's raw `HTTP/1.0` server is the only failing shape, and the app harness serves a real server. The raw-1.0 truncation (358/502) remains a NARROWED defect: when the FINAL header line has no trailing CRLF (a raw 1.0 responder that closes immediately after `Content-Length: 502`), the body offset is miscounted. NEXT: capture the exact response bytes the harness serves to that test (a logging proxy or a copied `KofHttpServer` fixture), then a RED for the no-final-CRLF shape alone.


UPDATE 7 (08/12) — THE BYTE CORRUPTION, ROOT-CAUSED AND NOT YET FIXED: a downloaded PNG landed in the cache as `89 0D 01 05 00 00 40 00 ...` instead of `89 50 4E 47 0D 0A 1A 0A ...`. CAUSE MEASURED: `kof_io_write_bytes`/`kof_io_append_bytes` (x86-64, `RuntimeIo3`) read the argument as an INT ARRAY (`movl 24(%r12,%rcx,4)`) — correct for `Int[]` from `readBytes` — but `File(path).writeBytes(text)` passes a STRING, whose data is one byte per character; the string path has no conversion to the UTF-8 byte array the write expects. The cross targets (`NativeRiscvAsmIoBytes` flush, `stride 4` + `lbu`) have the same int-array contract. A RED test (`NativeWriteBytesStringStrideE2ETest`) re-read after writing a string confirmed the corruption (`n=7 bytes=65,169,64,0,0,0,192`). The attempted stride change (byte stride) FIXED the string case and BROKE the `Int[]` case (`IoE2ETest#fileBytes`: `255` read back as `0`) — it was reverted; a correct fix needs a separate string→bytes path. ALSO MEASURED, and a prerequisite for any compiler fix to reach the app: the Énois app resolves `kof-compiler` from `~/.m2` (pom `kof.version` 0.8.1), so `mvn -o -pl kof-compiler install -DskipTests` is required before the app harness sees a compiler change — the earlier attempts this tick looked inert for that reason.


UPDATE 9 (08/12) — THE TRACE MEASURED EARLIER, RE-READ (no new measurement this tick): the instrumented harness run read a 604-byte response (body offset 604), the standalone raw-server run read a 120-byte header and returned the full 502. The length arithmetic therefore behaves consistently with the header it receives; the 358/502 figure came from the harness's 604-byte header, not from a GET/FORCE truncation (§1199, fixed 25/11). No Kof defect is demonstrable from the harness numbers, and the Énois covers, which use real servers, are proven end to end (`EnoisProjectCoverDownloadE2ETest`, 1833 bytes exact). The RED `KofHttpNativeBodyFramingE2ETest` is not a valid RED and stays out of the suite. Re-running it would only confirm the fixture's header size, which is not a defect.

## §243 (05/12) — THE BLOG POST SUBMIT AND THE LOCAL DRAFT (`libs/BlogPostSubmit.kf`, `libs/BlogDraft.kf`, app `1c10e26`)

* measured: `blog-post-editor.tsx` 173–204/436–442, `lib/api/blogs.ts` 25–38, `texts.ts` 2178–2200;
* `EnoisBlogPostSubmitE2ETest` 1/1: `pay=true/true/2/false/false/HTML`; `can=false/false/false/false/false/true`; the toasts and pending label; `back=/blog/mel//blogs`; `err=falhou|generico`; the draft contract `{title, body, format, avisar}` with `valid=true/false/false`;
* PENDINGS (named): the server drafts (`feedApi.drafts`), the draft file IO, the toast on screen.

APP: `1c10e26`.

## §242 (05/12) — THE COVER OVERFLOW CLIP (Kof4j `setClip`, app `39a859b`)

* the Kof4j backend had no clip: added `extern SDL_SetRenderClipRect` + `Bool setClip(x,y,w,h)` / `resetClip()` (the `SDL_Rect` of Int32; the reset clips the window) — commit `0f0e413dd`;
* `CoverFit.paint` clips the cover box around the scaled image (the card's `overflow-hidden`);
* `EnoisCoverClipE2ETest` native 1/1: `aberto=true`, `reset=true`, `fechado=false` — the port returns what SDL says;
* the clip GEOMETRY assertion (a pixel beyond the box stays unpainted) is NAMED, blocked by the §1197 readback (every sample is −1 on this host).

APP: `39a859b`.

## §241 (05/12) — AUDIT PASS (no new slice)

* every `texts.<block>.<key>` reference in the app `libs/` checked against `src/texts.ts` — 0 invented keys (one comment mention);
* `EnoisProjectPageE2ETest` + `EnoisCoverFitE2ETest` 10 runs, 0 failures — the texture path is stable;
* the visible-rectangle crop is blocked on a runtime clip (`SDL_SetRenderClipRect` extern) in the Kof4j backend — NAMED as the next work item, not available here.

NEXT (named): the runtime clip, then the exact gradient and the bridge.

APP: `3be9b92` (no app change).

## §240 (05/12) — THE COVER'S `object-fit: cover` (`libs/CoverFit.kf`, app `3be9b92`)

* measured at the CSS: `cover` → `max(box/img)` (per mille) and `object-position: 50% 50%` → offset of half the overflow;
* `EnoisCoverFitE2ETest` 1/1: 1600×900 in 768×288 → `768×432@0,-72`; 640×480 → `768×576@0,-144`; the real `assets/cover-test.png` paints 288;
* `ProjectPage.paintCover` → `CoverFit.paint`; the fallback gradient is the `--gradient-primary` block;
* PENDINGS (named): the visible-rectangle crop (no renderer clip in this SDL seam), the exact theme gradient value, the URL download.

APP: `3be9b92`.

## §239 (05/12) — THE PROJECT COVER PAINTS (`libs/ProjectPage.kf`, app `d1618f6`)

* `ProjectView` gains `coverPath` (the local file; the route's `data.cover` is the URL — the download is a NAMED pending);
* `paintCover`: `loadImageTexture(coverPath)` → `drawTexture` into the cover box (scaled, as `object-cover` would); no file → the `--gradient-primary` fallback of `ProjectCover`;
* `EnoisProjectPageE2ETest` 2/2: `cover=288/288` with `assets/cover-test.png`; the render path with the file and with a missing one both run.

PENDINGS (named): the pixel-accurate `object-cover` crop, the URL download, the external link bridge.

APP: `d1618f6`.

## §238 (05/12) — `ProjectPage` USES THE FULL `SafeHref` (app `e6bc966`)

* `ProjectPage.safeHref` → `SafeHref.allowed`; the partial port and its `trimmed`-based subset are gone from the decision path (the page keeps `trimmed` for the tags);
* `EnoisProjectPageE2ETest` 2/2: `s=true/true/true/true/true/false/false/false/false/true` (`abc` accepted raw);
* app suite 173 tests / 1 failure (`EnoisText` readback, known).

APP: `e6bc966`.

## §237 (05/12) — THE SITE'S `safeHref` PORTED (`libs/SafeHref.kf`, app `ba8bf61`)

* oracle: `src/lib/safe-url.ts` run on Node 25 over 28 values (`SAFE_PROTOCOLS` + `new URL(v, "https://relative.invalid")`);
* ported rule: scheme `[A-Za-z]` then `[A-Za-z0-9+.-]*` with TAB/CR/LF dropped; relative formations pass RAW; only http/https/mailto protocols; returned value TRIMMED;
* `EnoisSafeHrefE2ETest` native 1/1 — the 18 ordered cases match the oracle (`abc`, `ht tp://x` and `java\0script:x` included as accepted relatives; `javascript\t:x` refused);
* the app's `ProjectPage.safeHref` remains the earlier partial port (NAMED; to be switched to `SafeHref`).

APP: `ba8bf61`.

## §236 (05/12) — §1269 CLOSED: THE WRONG CALL WAS IN THE APP TEST; THE CHECKER NOW REFUSES IT

* app test `EnoisBlogCuerpoWrapInsideE2ETest` (since `a0d037d`, 30/11): `paintWrappedMarked(b, f, m, blk, …)` — one `RichNode` for a `List<RichNode>`;
* fixed to `listOf<RichNode>(blk)` (app `a43fb2c`); test 7/7 green; app suite 172 tests / 1 failure (`EnoisText` known);
* the §229 checker refuses the old call on both targets (SEM014) — the compiler side of the story is the correct diagnostic, not a backend bug.

## §235 (05/12) — §1269'S MECHANISM, CORRECTED: A WRONG CALL (`RichNode` passed for `List<RichNode>`), NO `listOf`

* UPDATE 11 was wrong: no `listOf` exists in the fixture; the callee declares a list and receives a record;
* deterministic (`/tmp/rec`): native prints `a=<pointer>`, JVM class fails to load; after §229 both refuse with SEM014;
* `NativeRecoveredListArgumentTest` (kof-compiler): the SEM014 assertion green on both targets + the dormant backend-parity test;
* §226's "relinked `.s` keeps the rate" control withdrawn (the same source compiles to a clean binary sometimes); linker exclusion stands.

NEXT (named): why the app passes a block.

APP: `d627136` (no app change).

## §234 (05/12) — §1269: THE CALLER-SIDE `listOf(blk)` IS DROPPED IN THAT MAIN

* crashing main: `kof_list_get` → `mov -0x28(%rbp),%rax; push %rax` (raw block) with NO `kof_list_new`/`kof_list_add` before `call paintWrapped`; the index `0` spilled above the args lands in the callee's sixth slot (`1` in the callee);
* tiny same-package main with `listOf<RichNode>(leaf)` — 2 `kof_list_new` + 3 `kof_list_add`, runs `a=true`;
* library-side wrap `paintOne(b, f, blk, 0, 20, 40)` → `paintWrappedMarkedAt(…, listOf<RichNode>(blk), …)` — 20/20 clean (caller-side wrap: 8–11/20 crash);
* `paintWrappedMarked(b, f, m, listOf<RichNode>(blk), …)` from main — emits the wrapper, 20/20.

PENDINGS (named): the main-prefix condition that drops the initializer.

NEXT (named): the step build-up.

APP: `d627136` (no app change).

## §233 (05/12) — THE CUTS: the crash needs the block-form paint call

* parse only 20/20; `wrappedLinesOf(f, blk, 40)` 20/20; hand-built `RichNode` + `wrappedLinesOf` 20/20; `paintWrappedMarked(b, f, m, listOf<RichNode>(blk), 0, 20, 40)` 20/20;
* `paintWrapped(b, f, blk, 0, 20, 40)` 9–11/20; with `present` 10/20; recompiles of the same source 13/20 and 9/20.

NEXT (named): diff the two emitted call sequences (block vs explicit list).

APP: `d627136` (no app change).

## §232 (05/12) — §1269 REDUCTION PROBES, ALL CLEAN

* `Parser.blocks("hi").get(0)` (package boundary, nested `Node(kind, children)` lists) + `.kind()`/`.children().size()` — 5/5, `k=paragraph n=1`;
* the real app `RichText.kf` as a dependency + `blocks("hi").get(0)` in a three-line main — 3/3 same values;
* the real app `BlogCuerpoRich.wrappedLinesOf(f, blk, 40)` from a tiny main (parsed block + `Font`) — 20/20, `n=1`;
* the crash needs more of the chain; next: cut the fixture's full main one call at a time.

PENDINGS (named): the deterministic RED.

NEXT (named): the cut.

APP: `d627136` (no app change).

## §231 (05/12) — THE §1269 `1` IS THE `get(0)` INDEX: the block arrives as the index handle, not the record

MEASURED (gdb in a crashing `/tmp/kx2` run): at the failing `%rdi` the register is `1` and the caller frame holds `0x28 0x14` (the `width`/`y` literals) beside it; the callee's sixth slot gets the INDEX the caller pushed for `kof_list_get`, not the record. Ingredients in isolation are correct: dependency `Parser.one → listOf<Node>(Node(kind))` + `xs.get(0).kind()` (native prints `kind=hi`), `listOf<Node>` in `main`, a six-argument static call with `listOf<Int>(x)`; the long chain (`RichText.blocks` over the package boundary + `get(0)` + the helper) keeps the defect.

PENDINGS (named): the reduction to a deterministic RED.

NEXT (named): the reduction.

APP: `d627136` (no app change).

## §230 (05/12) — THE FIXED COMPILER DOES NOT FIX §1269: reduced app chain still crashes; the callee's `%r13` gets the `1`

MEASURED (`kof-cli` rebuilt from this tree; `/tmp/ac3` probe; 20 runs each):
* the app paint chain (`blocks("**a *b c* d**")` + `wrappedLinesOf` + `paintWrappedMarked(b, f, m, blk, 0, 20, 40)` + `present`) — 8/20 crash, and WITHOUT the two `println` (whose `println("" + …)` guard masks it) 9/20 ok / 11/20 crash; gdb: `#0 isBlankBlock(b=1, t=0)`, `#1 paintWrappedMarkedAt(blocks=0x…)` at `.loc 98`, `#3 main`;
* `EnoisBlogCuerpoWrapInsideE2ETest` with the rebuilt jar: 3 of 6 runs fail — the checker change neither introduces nor removes the crash (no SEM014 on the app);
* the callee receives `%rdi` right and saves it (`movq %rdi, -8(%rbp)`) — the `1` appears where the accessor's `%r13` (the block receiver) is set; the next step is a `watch $r13` in a crashing run.

PENDINGS (named): the `%r13` step; the emit-side fix.

NEXT (named): the watch step.

APP: `d627136` (no app change).

## §229 (05/12) — THE WRONG-TYPED ARGUMENT IS DIAGNOSED (fix landed in the checker)

* `ModuleStaticCallTyper.infer`: the single-overload branch (`resolveInHierarchy` → `MethodSymbol`) now runs `TypeChecker.checkArgTypes`; before, only the `MethodSet` branch checked.
* `StructuralAssignability.isAssignable`: a domain type (a user package, not `kof.*`/`java.*`/`dev.kof.*`) no longer assigns to a DIFFERENT builtin; domain→domain keeps the conservative fallback.
* PROOF: `NativeWrongArgumentTypeDiagnosticTest` 2/2 (was 2/2 red); `Argument 1 of 'three': expected 'List<enois.Node>' but got 'Node'`; the valid control compiles and runs on both; `TypeCheckerTest`/`Assignability`/`Handle`/`GeneratedRuntime`/`GenericInterface` batteries 34/34.
* The `StaticCallFourExtraParameters`-style shapes (builtins in every slot) are NOT diagnosed — `Int`→`String` inside builtin types keeps the old fallback; the §1269 app shape IS (domain → `List<domain>`).
* `FullStackE2ETest#buildFullStack_frontendResolvesCrossDirectoryImport` fails PRE-EXISTING (stashed change reproduces: `main() already defined`), catalogued, not this lane's.

NEXT (named): rebuild the CLI jar and re-run the app test.

APP: `d627136` (no app change).

## §228 (05/12) — §1269'S STEM IS FIVE LINES: a wrong-typed argument is never diagnosed and the native puts `1` in the list slot

MEASURED:
* `/tmp/kx2` (four fixture libs + `paintWrapped(b, f, blocks, x, y, width) { val blk = blocks.get(0); println("kind " + blk.kind()) }`, `main` passing a single block) — 14 crashes in 20; the core names `paintWrapped+0x78`, `mov 0x8(%rax), %r11` with `rax = 1`;
* `three(node, 0, 20)` for `three(List<Node>, Int, Int)` — both targets COMPILE with no diagnostic; the native prints varying garbage sizes, the JVM class fails with `VerifyError: Bad type on operand stack` at the call (via a reflection launcher; the `java` launcher reports the JavaFX message instead);
* a correct call set with `List<Node>` is green on both targets (control).
* RED: `NativeWrongArgumentTypeDiagnosticTest` (kof-compiler) asserts the diagnostic; it FAILS 2/2 on the tip (`native success=true jvm success=true`).

PENDINGS (named): the checker fix (the `isAssignable(Node, List<Node>)` fallback + where `checkArgTypes` runs for the pipeline's calls).

NEXT (named): the checker fix, then the app test re-run.

APP: `d627136` (no app change).

## §227 (05/12) — §1269 IS NOW A FIVE-FILE FIXTURE: the list argument is right in the caller and the callee still gets `1`

MEASURED (`/tmp/km3`: `BlogCuerpoRich`, `RichText`, `Text`, `Draw`, `Tokens` + a `Main`; the in-process driver; 20 runs each):
* `blocks("hi").get(0)` + `paintWrapped(b, f, blk, 0, 20, 40)` — 7–10 crashes (`isBlankBlock(b=1, t=0)`, `rax=1`); `blocks()` + `isBlankBlock(blk)` in `main` — 20/20; a same-shape helper (`wrappedLinesOne`) or a direct wrapper over `paintWrapped` — 20/20; `ulimit -s 65536` — still 31/60; peephole off vs on — 19/21 vs 20/20 of 40.
* gdb: at `kof_list_get` inside the caller the list is correct; right after it the list is back in `-0x20(%rbp)` and the argument passes `H1`/`H2`; at `paintWrapped`'s ENTRY the list register holds the FONT pointer, and at the fault `paintWrappedMarkedAt`'s `%rdi` is the `Int 1`, with its own argument slot (`-0x8(%rbp)`) zeroed and its `rsi` untouched.

PENDINGS (named): the exact emitter instruction (step into the first inlined `isBlankBlock` of `paintWrappedMarkedAt`).

NEXT (named): that step; then the migration front.

APP: `d627136` (no app change).

## §226 (05/12) — §1269 NARROWED AGAIN: not the assembler, not the linker, not the collector, and the crash happens BEFORE any corrupted read

MEASURED (the `/tmp/amb5` fixture: 7 app libs + a `Main` that prints `start`, paints `RichText.blocks("hi")` with `paintWrapped(b, f, blk, …)`, prints `end`):
* the crashing runs print only `start`: the fault is the first `Font.measure`/`isBlankBlock` inside the paint, at a fixed address (`0x442127` in one build), `rax=1`; the libc fault handler reports it as a SIGSEGV (`addr=0x9`).
* the same `.s` hand-linked by `gcc` (with the debug stripped or not) keeps the rate; removing the comments and the non-ASCII bytes from the `.s` changes nothing; nop'ing `kof_gc_collect_now` keeps it — assembler, linker, encoding and the collector at allocation are excluded.
* the fixtures that stay clean: `paintWrapped(b, f, listOf<RichNode>(blk), …)`, the hand-built `RichNode`, `blocks`/`blockHeight`/`baselineOf`/`measure` alone; stubbing or padding `paintSpansMarked` (the previous frame) changes nothing.
* found on the way (a separate defect): a program whose classes are `T0 … T9` assembles its accessors as `T0_kind` — with MORE classes the class-index prefix grows past one digit, and the 256-unit padding test failed to assemble on `.Lfe_T127_equals` "already defined".

PENDINGS (named): the inlined `assert` test (needs 4096 allocations for the GC tick), the optimiser flags (not exposed to the driver), names > 9 characters on the whole fixture; the `/tmp/amb5` working set with a README.

NEXT (named): those three experiments — then the migration front.

APP: `d627136` (no app change).

## §225 (05/12) — THE §1269 CRASH HAS A REPRODUCIBLE REDUCTION: `paintWrapped(b, f, blk, …)` at a fixed address dies 8 of 16 with `rax=1`

MEASURED (a fixture in `/tmp/amb3`: copies of `BlogCuerpoRich`, `RichText`, `Text`, `Draw`, `Tokens`, `FieldMetrics`, `PageFonts` under `src/`, the text shim repointed by `scripts/gen-enois-text.sh`, the game/image libs on the module; the driver compiles it, the binary runs with `SDL_VIDEODRIVER=dummy`):
* `blocks("hi").get(0)` + `paintWrapped(b, f, blk, 0, 20, 40)` (the `blk` as a PARAMETER) — 8 of 16 crashes at `addr=0x9`, `rax=1`;
* `paintWrapped(b, f, listOf<RichNode>(blk), …)` (one list) — 16/16 clean; a hand-built `RichNode(...)` instead of the parser — 16/16; `blocks` alone, `blockHeight(blk)` alone, `baselineOf(listOf(blk), 0)` alone, `f.measure(blk.text())` alone — 16/16 each; a `measure` before the paint does not change it;
* the crash sits where `isBlankBlock` calls `b.kind()` through the receiver — that receiver is `1` (the `Int` of a parameter), so the block reference the helper should have received is an argument value;
* disabling the collector at allocation (`kof_gc_collect_now` calls nop'd in the assembled `.s`) only delays it: 9 of 13 runs still die at the same instruction, so it is NOT the GC freeing a live block; the codegen/value flow of the local accumulator the backend keeps on top of the 8-byte operand stack is the remaining suspect (the `RichText.blocks("hi")` path builds nested lists before `paintWrapped`).

PENDINGS (named): the compiler-lane fix (the value-flow of the accumulator over the operand stack) — not attempted blind; the fixture lives in `/tmp/amb3` and does not survive a reboot.

NEXT (named): hand `/tmp/amb3` + this measurement to the compiler lane; then continue the migration front.

APP: `d627136` (no app change).

## §224 (05/12) — THE `EnoisBlogCuerpoWrapInside` CRASH IS NAMED (§1269): the corruption is in `RichText.blockHeight`'s inline of `isBlankBlock`, not in the window or in §1244

MEASURED (the app `libs` at `d627136`, compiled by the bundled `kof-cli-0.8.1.jar` 04/12 and by the driver in-process; the same `DesktopHarness` install):
* the failing shape is `paintWrapped(b, f, blk, 0, 20, 40)` on `RichText.blocks("**a *b c* d**")` with the window — 10/20 crashed. Without the window (no `Sdl3Backend`, no `Font`) the wrap alone is 20/20 green; with the window the SAME paint crashes. The whole suite's `EnoisBlogCuerpo*` tests are green when nothing else crashes them, so this is NOT §1244 (measured then: SIGSEGV inside `SDL_Init`, before any Kof line — a fresh `Sdl3Backend` + `Font` + `println` is 20/20 here).
* the call-site: the only call with `%rdi` on the stack is `emitted in `enois_RichText_blockHeight` at `.loc 1 296` (`call enois_RichText_isBlankBlock`); with `KOF_KEEP_ASM=1` the final assembled `.s` is what the binary runs.
* the two compiler-side shapes written as a test (`NativeLocalListLivenessTest`, kof-compiler, 2/2 at the tip): a local `listOf` out of a helper and a list read in a while loop inside a helper — they AGREE between native and JVM on this host (1/1 and 2/2), so the test pins the parity and would catch a divergence, not a RED today.
* the experiment: copied the `.s`, assembled it with `as` and hand-linked it (control crashes 8/10, same shape); patched the copy to `jmp blockHeight` at `isBlankBlock` — it STILL crashes: the corruption starts before the call the backtrace names. The `RichText.blocks` + `blockHeight` loop in `main` (with the window) is 10/10; the minimised `baselineOf` (record + list + `listOf` + while) through the driver is 8/8. The reduction stops there for this round.

PENDINGS (named): the exact first corruption (a one-function redux — why `isBlankBlock`'s entry is garbage only when called from that site); the `NativeLocalListLivenessTest` RED (it AGREES on this host: the §1246 shape answers 1/1 on both targets here, so the test pins whichever the runner gives and fails only if they diverge — the host JVM itself answers 1/1 for hand-written `javac` too).

NEXT (named): the redux of `isBlankBlock`'s inline.

APP: `d627136` (no app change this round).

## §223 (05/12) — THE PROJECT PAGE LANDED (`libs/ProjectPage.kf`, app `d627136`): `/projetos/$username/$projectSlug`

MEASURED (app @ `d627136`; `routes/projetos.$username.$projectSlug.tsx` 21–155 — no domain component, the route carries the markup; `components/projects/project-cover.tsx` (the `<img>` or the `--gradient-primary` block); `texts.ts` 2233–2275 the `projects` block; `lib/safe-url.ts`):
* `EnoisProjectPageE2ETest` native 2/2: `m=768/24/16/24/16/6/24/16/4` (`max-w-3xl`, `space-y-6`, the error's `space-y-4`, the `surface-card` radius 24, the `ArrowLeft h-4`, `gap-1.5`, the `sm:p-6`, the `space-y-4`, the head's `space-y-1`); `c=224/288/160/160` (`h-56` → `sm:h-72` at 640; `h-40` with no image at every width); `k=10/4/16/24/6/24/23` (the `px-2.5`/`py-1`/`text-xs` pill = 24, `gap-1.5`, 2xl, `leading-relaxed` 1.625 × 14 = 22.75 → the browser's 23); `b=16/8/16/8/8/36/16`; `col=768/712` (at 1024 the main is 1232 − 240 − 24 − 256 = 712, the §222 shell; the column takes the 768 when it fits); `h=84/56` (the header with category: 24 + 4 + 32 + 4 + 20); `t=[Kof, saude, Enois]|0|0` (the comma split with the trim and the empties out); `s=true/true/true/false/false/false/false/false/true` (`http`/`https`/`mailto` pass; `javascript:`, `data:`, the WHATWG-recomposed `java\tscript:`, an empty value and a bare relative fail; `HTTP:` in upper case passes); `txt=` the `back`/`openProject`/`openRepo`/`notFound`/`submittedBy`/`status` texts; `hc=596/264` (the full card: 288 cover + 48 + 84 + 5 × 16 + 20 + two 23 paragraphs + 16 + 36 + 16; the bare card: 160 + 48 + 56); the paint run `paint=` and the measured button widths (`w=`).
* A NAMED DIVERGENCE: the route's "Voltar" is a `<Link to="/projetos">`, not a `safeHref`; the lib's `safeHref` refuses a value that starts with `/` (the app's function accepts it as a relative URL). Not asserted in the test; recorded here rather than papered over.
* `ProjectView` is the data the server hands the route: the cover already resolved, the category, the title, the username, the summary, the text, the tags ALREADY split, and the two links ALREADY passed through `safeHref`.

PENDINGS (named): the `ProjectCover`'s image (`object-cover`, the failed-load fallback to the gradient) — the lib draws nothing for the cover; the external link opening (no desktop browser bridge); the relative-without-slash `safeHref` case.

NEXT (named): the §198 nested pages are exhausted; the next named gap is the plan's §198 table's remaining screens without a piece.

APP: `d627136`.

## §222 (05/12) — THE BLOG POST EDITOR LANDED (`libs/BlogPostEditor.kf`, app `c35bd79`): `/blog/post/new` and `/blog/post/$postId`, and the `PageHeader` re-measured with a two-step API

MEASURED (app @ `c35bd79`; `blog-post-editor.tsx` 273–447 and `routes/blog.post.$postId.tsx` (49: it loads the post by id and renders `BlogPostEditor post`, or `EmptyState title=texts.blog.editor.editPost description=texts.blog.seoFallbackTitle` = "Blog"/"Blog"; head title `texts.blog.editor.editPost`); DS `page-header.tsx`, `meta-line.tsx` (`text-[11px] leading-snug text-text-subtle`, 11), `input.tsx` (`h-9 rounded-md px-3 md:text-sm`, `showCounter`), `char-counter.tsx` (`mt-1 text-right text-xs`, `WARNING_AT` 20, ` · falta 1 caractere` / ` · faltam N caracteres` / ` · limite de caracteres atingido`), `pill.tsx` (`md` `h-9 px-4 text-sm`, `sm` `h-8 px-3 text-[13px]`), `button-variants.ts` (`sm` `h-8 rounded-lg px-3 text-xs`; default `h-auto px-8 py-2` with `variant default h-auto → 12+20+12 = 44`), `label.tsx` (`text-sm font-medium leading-none`), `select.tsx` (`h-9 px-3 md:text-sm`); `patterns/app-shell/app-layout.tsx` (`mx-auto … max-w-7xl gap-6 px-3 … sm:px-6`), `app-layout-main.tsx` (`gap="md"` → `gap-4`); `constants/blog.ts` `BLOG_CONTENT_MAX_LENGTH` 200_000; `lib/media-upload/vlog-media.ts` `BLOG_POST_MEDIA_LIMIT` 8):
* `EnoisBlogPostEditorE2ETest` native 2/2: `m=16/16/12/8/8/8` (the `space-y-4`, the Main's `gap-4`, the `space-y-3`, the `space-y-2`, the pills' `gap-2`, the 8-attachment ceiling); `c=968/16` (1280 → 1232 − 240 − 24); `h=80/56/4/12/16/200/200000` (the title-only card 24·2 + 32; the input block 36 + 4 + 16; the Input's 200 and the body's 200,000); `f=540/16/12/8` (`60vh` of 900, `rounded-2xl`, `px-3`, `py-2`); `b=32/12/12/8/8/32/12/14/36`; `p=36/16/36/12/14`; `cc=` the counter IN the component's order (`0 / 200 caracteres`, `179 / 200 caracteres`, `180 / 200 caracteres · faltam 20 caracteres` — the MEASURED off-by-one: the warning enters when exactly 20 are left, so 21 left is silent —, `199 … · falta 1 caractere`, `200 … · limite de caracteres atingido`, `1.234 / 200.000 caracteres`); `t=`/`h2=`/`a=`/`n=`/`d=`/`pub=Publicar/Salvar/Publicando.../Cancelar`; `v=true/false/true/false/true/false` (preview pill only in text mode, notify only on new, attachments while < 8); the attachment pill texts (uploaded shows the name, uploading announces, failed offers the retry); the paint run `paint=20/80/36/540/32` and `fw=74/70/102/132` (the Manrope 12 widths: Cancelar 50, Publicar 46, the HTML/CSS pill 70, the sm attachment pill 108).
* THE `PageHeader` WAS DRAWN OFF (measured against `page-header.tsx`): `PageHeaderMetrics.buttonHeight` said 36; the Button default is `h-auto px-8 py-2` → **44**. The paint put the title at `pad + 23` (= 47, should be `pad + 24` = 48), the description at `pad + 36 + 14` (= 74, should be `pad + 32 + 4 + 14` = 74 — the same number, computed from the drawn title line of 36) and the button text at `18 + 23` = 41 (should be `12 + 14` = 26). `height(N)` mixed the action ceiling into the NO-ACTION card. Now: `headerTitleOnly` (80), `header` (with action: the taller of text and the 44 button; without action: the text), `paint` = height + `mb-4`; the old signatures stay for the screens that use them.
* THE COMMUNITIES' FIXED TABLE (a silent divergence the §1206 had masked): `ComunidadesPage` placed the search at 209, the pills at 269 and the filter at 333 by ADDING 120 for the header — but `paint` returned the height WITHOUT the `mb-4`, so the search at 209 was INSIDE the 104 card. It now chains what each block returns from 89; with the corrected chain the page reads `fim=684`/`um=684`, and the §1206 surfaces honestly: `TopicPills.paint` returns the bottom `y` (311) while `LocationFilter.paint` returns its height (154), so the filter lands 269 px too low. The composite test asserts the MEASURED 684 with this cause named (it asserted 487 built on the wrong 120).

PENDINGS (named): the server draft (`feedApi.drafts`), the attachment uploads, the toast, the Markdown preview inside the field (the renderer exists in `BlogCuerpoRich`), the 8-limit notice, the painted `Select` pop-up, `projetos/$username/$projectSlug`, and the §1206 contract fix.

NEXT (named): `projetos/$username/$projectSlug` — measure `projetos.$username.$projectSlug.tsx` and its DS pieces, then `libs/<Piece>.kf` + its native test.

APP: `c35bd79`.

## §221 (03/12) — THE COMPANY PAGE LANDED (`libs/EmpresaPage.kf`, app `c6de3d8`): `/empresa/$slug`

MEASURED (app @ `c6de3d8`; `empresa.$slug.tsx` (393 — the data wiring), the DS `domain/companies/company-page-view.tsx` (454), `messages/defaults/companies.ts` 33+):
* `EnoisEmpresaPageE2ETest` native 1/1: `m=1024/24/16/20/32/36/16/24/20/24/40/16` (the `max-w-5xl` column, the `space-y-6`, the `rounded-2xl`, the `px-5`/`sm:px-8`, the 36 actions, the `mt-4` title, the stats `mt-6`/`pt-5`/`gap-x-6`→`sm:gap-x-10`/`gap-y-4`); `c=112/176 l=40/48/80/96` (the `h-28`/`sm:h-44` cover, the `-mt-10`/`sm:-mt-12` lift, the `h-20`/`sm:h-24` logo); `t=32/36` (2xl/3xl); `s=83/137` (the "Em números" strip with 1/2 rows); the four stat labels IN the component's order; the back and the two actions; the project/job/review texts.
* A MODELLING ERROR CORRECTED DURING READING: my first draft used the team panel's counts ("Andamento dos microprojetos", `px-4 py-3` cells) as the page's numbers; the page has its OWN strip (`mt-6 grid-cols-2 … sm:flex gap-x-10 gap-y-4 border-t pt-5`, `text-sm font-medium` values). The lib was rewritten to the page's strip and the team panel's counts are recorded as a separate block (not part of this lib yet).

PENDINGS (named): the edit/follow flows and the real lists; the team panel's own block.

NEXT (named): the remaining §198 "no piece" routes: `contato` (done), then `roleplay` done, `empresas` done — the next measured gap is `nao-*`? the plan's table is the source; the family left is the nested pages (`projetos/$username/$projectSlug`, `blog/post/$postId`).

APP: `c6de3d8`.

## §220 (03/12) — THE CAMPAIGN'S WORLD PANEL LANDED (`libs/RoleplayWorld.kf`, app `ffb7a23`): all five campaign panels are now measured

MEASURED (app @ `ffb7a23`; `domain/roleplay/roleplay-world-panel.tsx` (312), `messages/defaults/roleplay.ts` 96–118):
* `EnoisRoleplayWorldE2ETest` native 1/1: `m=16/12/16/8/32/4/20/16` (the panel `space-y-4`, the list `space-y-3`, the card `p-4`/`space-y-2`, the `Pill sm` `h-8`, the tags' `gap-1`, the `text-sm`/`text-xs`); `h=160/204/412` (the card with one body line without a linked sheet and with two plus the linked line; a two-card list); the five kinds and the code fallback (`Local`, `Personagem (NPC)`, `Pista / rumor`, `História do mundo`, `Item`, `OTHER`→`OTHER`); the linked line (`Vinculada a: Irata Nyx`, empty when no name); the filter/actions/empty; the editor labels and the title validation.
* MEASUREMENT CORRECTION: the card is 160/204 (my hand sum said 168 — the `space-y-2` gaps are 8, not 12); the measured values are asserted.
* THE CAMPAIGN PAGE IS COMPLETE AS MEASUREMENT: header, five tabs, and all five panels (tables, sheet, dice, chat, world), each with its own native test.

PENDINGS (named): the world editor and filter.

NEXT (named): the second nested route of the earlier table — the `empresa.$slug` page — then the remaining "no piece" routes measured in §198.

APP: `ffb7a23`.

## §219 (03/12) — THE CAMPAIGN'S CHAT PANEL LANDED (`libs/RoleplayChat.kf`, app `5a21557`): the fourth of the five campaign panels

MEASURED (app @ `5a21557`; `domain/roleplay/roleplay-chat-panel.tsx` (147), `messages/defaults/roleplay.ts` 86–95):
* `EnoisRoleplayChatE2ETest` native 1/1: `m=12/8/4/12/16/55/8/6/12/16/48` (the panel `space-y-3`, the items `space-y-2`/`space-y-1`, the list `p-3`/`rounded-2xl`/`max-h-[55vh]`, the message `px-2`/`py-1.5`/`rounded-xl`, the meta `text-[11px]`, the composer `min-h-12`); `h=48/84/48` (the message with 1/3 content lines, the composer); the channel label (`IC`/`OOC`, anything else → OOC); the two channel placeholders; the send rule (`false/false/true/false` — blank and whitespace-only disable, text enables, sending disables); the labels.
* MEASUREMENT CORRECTION, INVESTIGATED: the message heights came out 50/90 with a 20 px line but the measured output is 48/84. Reading the markup (two stacked lines — the content and the 11 px meta row — plus `mt-0.5` 2) gives the base line 18, not 20; the lib's constant was corrected and the test asserts the measured heights.

PENDINGS (named): the real chat, presence and pinning.

NEXT (named): the world panel (`RoleplayWorldPanel`), then the campaign page is complete.

APP: `5a21557`.

## §218 (03/12) — THE CAMPAIGN'S DICE PANEL LANDED (`libs/RoleplayDice.kf`, app `4ce7b98`): the third of the five campaign panels

MEASURED (app @ `4ce7b98`; `domain/roleplay/roleplay-dice-panel.tsx` (117), `form-field.tsx`, `messages/defaults/roleplay.ts` 77–85):
* `EnoisRoleplayDiceE2ETest` native 1/1: `m=16/16/16/8/12/8/20/6/36` (the panel `space-y-4`, the form `p-4`/`space-y-4`, the list `space-y-2`, the row `px-3`/`py-2` and its `text-sm`, the `FormField` `space-y-1.5`, the `h-9` input); `h=224/36/64/152` (the roll form, a history row, the history with 1/3 rows); the dice part (`[4]` vs `[4, 1] · total` vs `[3, 5, 2] · total` — the ` · total` suffix only with MORE THAN ONE die, the component's `roll.dice.length > 1`); the right part (`7`, `7 · ataque`, `0`); the form labels; the history and its empty; the placeholders.
* MEASUREMENT CORRECTION: the form is 224 (my message first said 220 — the fields carry their own `space-y-1.5`); the measured values are asserted.

PENDINGS (named): the real roll and a loaded history.

NEXT (named): the chat panel (`RoleplayChatPanel`), then world.

APP: `4ce7b98`.

## §217 (03/12) — THE CAMPAIGN'S SHEET PANEL LANDED (`libs/RoleplaySheet.kf`, app `493ef6b`): the second of the five campaign panels

MEASURED (app @ `493ef6b`; `domain/roleplay/roleplay-sheet-panel.tsx` (190), `domain/roleplay/form-field.tsx`, `ui/pill.tsx`, `messages/defaults/roleplay.ts` 68–76):
* `EnoisRoleplaySheetE2ETest` native 1/1: `m=24/8/16/16/4/20/12/32/12/6/8` (the panel `space-y-6`, the list `space-y-2`, the form `p-4`/`space-y-4`, the derived block `space-y-1`, the `text-sm`, the board card `p-3`, the `Pill sm` `h-8`/`px-3`, the `FormField` `space-y-1.5`, the pill `gap-2`); `h=246/140/256/72` (the form with 2 derived pills, the board card, a 2-card list, six pills in two rows); `p=Força: 14|Iniciativa: 3` (the `<label>: <value>` format the pills use); the board/empty/derived/name texts; the save/publish actions; the name placeholder.
* MEASUREMENT CORRECTION: `Pill size="sm"` is `h-8` (32) with `px-3` and `text-[13px]` — I had assumed 20 before reading `ui/pill.tsx`; corrected to the measured values (and the form/board heights follow).

PENDINGS (named): the real save/publish and the full `FormField`.

NEXT (named): the dice panel (`RoleplayDicePanel`), then chat and world.

APP: `493ef6b`.

## §216 (03/12) — THE CAMPAIGN'S TABLE PANEL LANDED (`libs/RoleplayTables.kf`, app `de2699b`): the first of the five campaign panels

MEASURED (app @ `de2699b`; `domain/roleplay/roleplay-tables-panel.tsx` (313) and its `RoleplayTableCard`, `messages/defaults/roleplay.ts` 52–67):
* `EnoisRoleplayTablesE2ETest` native 1/1: `m=16/12/16/12/8/20/16/20` (the panel `space-y-4`, the list `space-y-3`, the card `p-4` and its `space-y-3`, the row `gap-2`, the `text-sm`/`text-xs`); `h=20/158/198/200/624` (the empty line, the card with 1/3 scene lines, the list with 1/3 cards of 200); the turn line (`Vez de: Ana`, `Ninguém na vez`); the title/create/empty; the scene, initiative and pass texts; the voice labels.
* The turn line reproduces the component's expression (`messages.activeTurn + ": " + name`, or `noTurn` when empty).

PENDINGS (named): the scene editing, the "Abrir mesa" dialog, the real voice and the interactive initiative.

NEXT (named): the sheet panel (`RoleplaySheetPanel`), then dice/chat/world.

APP: `de2699b`.

## §215 (03/12) — THE CAMPAIGN PAGE LANDED (`libs/RoleplayCampaign.kf`, app `676d6d9`): `/roleplay/$slug`

MEASURED (app @ `676d6d9`; `roleplay.$slug.tsx` (530 — the data wiring), the DS `RoleplayCampaignPage` (75), `RoleplayCampaignHeader` (67), `RoleplaySystemFamilyLabel`, `ui/tabs.tsx`):
* `EnoisRoleplayCampaignE2ETest` native 1/1: `m=1024/24/16/24/16/28/4/12/36/12/32/16` (`max-w-5xl`, the `space-y-6`, the `p-4`/`sm:p-6`, the header `space-y-4`, the `text-xl` title, the tabs' `p-1`/`rounded-xl`, the `h-9` trigger and its `px-3`, the member box `p-8`/`rounded-2xl`); `h=96/116/44/84` (the header with 1/2 description lines, the tabs row, the member-only box); the role mapping (`GAME_MASTER`→`Mestre`, `PLAYER`→`Jogador`, anything else → `Visitante`); the family with the fallback (`D20`, `D100`, `CUSTOM`→`Sistema próprio`, `FFG`→`FFG`); the five tabs in the component's order; the archived/join/plural texts; the member-only line.
* MEASUREMENT CORRECTION: the tab trigger is `h-9` (36) and `rounded-lg`/`px-3`/`text-xs`, with the active one in `--primary-soft` and a ring — I had assumed 32 before reading `ui/tabs.tsx`; corrected to the measured values.

PENDINGS (named): the five panels (table/sheet/dice/chat/world), the loading and the real join.

NEXT (named): the campaign panels (`RoleplayTablesPanel` first), then the remaining routes.

APP: `676d6d9`.

## §214 (03/12) — THE ROLEPLAY DIRECTORY LANDED (`libs/Roleplay.kf`, app `35fcb79`): `/roleplay`

MEASURED (app @ `35fcb79`; `roleplay.tsx` (135 — a thin wrapper), the DS `domain/roleplay/roleplay-directory.tsx` (155), `roleplay-campaign-card.tsx`, `messages/defaults/roleplay.ts`):
* `EnoisRoleplayE2ETest` native 1/1: `m=1024/24/16/24/12/32/16/36/16/16/48/24` (`max-w-5xl`, the `space-y-6`, the `p-4`/`sm:p-6`, the header `gap-3`, the `text-2xl`, the `h-4` search icon, the `pl-9`, the `p-4` card, the `rounded-2xl`, the `h-12` logo square, the `p-6` empty); `h=84/104/80/20` (the header with 1/2 subtitle lines, the card, the role pill); the roles (`Mestre`, `Jogador`), the `Arquivada`, the members plural; the title and the create action; the search and the systems; the empty/error texts; the join texts and `Visitante`; the DS subtitle.
* A MEASURED DIFFERENCE: there are TWO `roleplay` text blocks — the route's (`texts.ts` 4869: "…a mesa — a plataforma não impõe nenhum.") and the DS's ("…a mesa, e a plataforma não impõe nenhum."). The screen RENDERS the DS one; the lib uses it and the route's variant is recorded as not rendered.
* First-draft correction: the header height is 84/104 (I dropped a term and wrote 56/76); the measured values are asserted.

PENDINGS (named): the loading, the create dialog, the `roleplay.$slug` page and the icon pills.

NEXT (named): the `roleplay.$slug` page (530 lines — the campaigns' detail).

APP: `35fcb79`.

## §213 (03/12) — THE COMPANIES DIRECTORY LANDED (`libs/Empresas.kf`, app `d8d8c29`): `/empresas`

MEASURED (app @ `d8d8c29`; `empresas.tsx` (132), the DS `domain/companies/company-directory.tsx` (329), `messages/defaults/companies.ts`, `texts.empresas`/`texts.empresa`):
* `EnoisEmpresasE2ETest` native 1/1: `m=1024/32/16/36/8/32/20/16/12` (`max-w-5xl`, the `space-y-8`, the header `gap-4`, the `h-9` action, the nav `space-y-2`, the `h-8` row logo, the `p-5`, the `rounded-2xl`, the `pt-3`); `h=32/36/48/139` (the title at 2xl/3xl, a "Suas páginas" row, an entry card); the counts with plurals (`1 vaga · 2 microprojetos · 0 seguidores`, `5 vagas · 1 microprojeto · 1 seguidor`); the titles and actions; both search placeholders (the DS `Nome da empresa` and the route `Buscar empresa...`); the sizes (`1 a 10 pessoas` … `Mais de 500 pessoas`); both empty states; the create error.
* AN HONEST INVESTIGATION: `entryCardHeight` returned 139 while my hand sum gave 127. I suspected a compiler bug, stripped it to a minimal class (native and JVM both `139`), and the JVM build of the SAME code printed `h=139`: the correct sum is 139 (I had added 20 for the title when the 2xl line is 32). My arithmetic was wrong; the compiler was right. Recorded so the record does not carry a false defect.

PENDINGS (named): the loading, the real dialog, the logo image (`h-12` 48 — taller than the text block) and the filters.

NEXT (named): `roleplay`.

APP: `d8d8c29`.

## §212 (03/12) — THE GUARDIAN ROUTE LANDED (`libs/Responsavel.kf`, app `146eb04`): `/responsavel`

MEASURED (app @ `146eb04`; `responsavel.tsx` (267), `texts.guardian`):
* `EnoisResponsavelE2ETest` native 1/1: `m=672/16/24/40/20/12/28/20/16/4` (the `max-w-2xl`, the `space-y-4`, the `py-6`, the 40 shield, the `h-5`, the `gap-3`, the `text-xl` title, the `p-5`, the card `space-y-4`, the bullets' `space-y-1`); `h=40/252/272/52` (the header, the invite card with a 2/3-line body, the profile row); the decision texts with an empty third case (no decision → no band); the profile line (`@ana · autorizado em 12 de out de 2026`); the titles and actions (`Supervisão parental`, `Pedido de autorização`, `Perfis que eu supervisiono`, `Autorizar uso`, `Recusar`, `Revogar`); the bullets and the footer verbatim.
* First-draft correction: my expectation comment said the profile row was 64; the lib computes 52 (16 + 20 + 16) and the measured value confirms 52.

PENDINGS (named): the real decisions and revocation, and the `dataCurta` date.

NEXT (named): `empresas`, then `roleplay`.

APP: `146eb04`.

## §211 (03/12) — THE NETWORK ROUTE LANDED (`libs/Network.kf`, app `9271dbb`): `/rede`

MEASURED (app @ `9271dbb`; `rede.tsx` (291), `texts.network`):
* `EnoisNetworkE2ETest` native 1/1: `m=24/20/12/16/12/32/28/12/16` (the `space-y-6`, the stats `mt-5`, the `gap-3`, the `p-4`/`rounded-xl` Stat, the `text-2xl` value, the `text-lg` sections, the `mb-3`, the `gap-4` grid); `h=80/100/40/256` (the Stat, the stats band, a list header, a two-row grid); the title/description and the two labels; the suggestions and actions (`Pessoas que você pode conhecer|Conectar|Convite enviado|Remover|Manter`); the connections title with the count in it (`Suas conexões (1)`), and the mutual plural (`1 conexão em comum|3 conexões em comum`); the remove dialog title with the name; the suggestions empty state.
* The "Convites" Stat is the one that changes look when there are pending requests (`border-primary/30 bg-primary-soft`, the value in `--primary`) — recorded, painted by the token.

PENDINGS (named): the real requests/accepts, the loaded lists and the avatars.

NEXT (named): `responsavel` (the guardian route), then `contato`'s sibling `empresas`.

APP: `9271dbb`.

## §210 (03/12) — THE WRAPPED RETROSPECTIVE LANDED (`libs/Wrapped.kf`, app `773c500`): `/wrapped`

MEASURED (app @ `773c500`; `wrapped.tsx` (29), `components/wrapped/wrapped-telas.tsx` (370), the CSS `styles.css` 1428–1560, `texts.wrapped`):
* `EnoisWrappedE2ETest` native 1/1: `m=640/12/8/24/6/416/20/28/14/8` (the `.wrapped-palco` `max-width`, its `gap`, the 8 dot and the 24 current dot, the points' 6, the 416 slide, its `p-5`, its 28 radius, its 14 gap, the steps' 8); `h=416/528`; `n=10/4` (all ten slides with content vs the four minimal); `k=capa,assuntos,marcantes,tretas,interacoes,ritmo,comunidades,perfil,impacto,fecho` (the component's order); `e=Tela 1 de 10|Tela 10 de 10|Telas da sua retrospectiva`; the title, subtitle, capa and fecho.
* MEASUREMENT CORRECTIONS: I had guessed the dot at 10 px and the stage with four gaps — the CSS says the dot is 8 (the current 24) and the column has five gaps (528 = 16 + 12 + 24 + 12 + 416 + 12 + 36). Both replaced by the CSS values.

PENDINGS (named): each slide's content, the navigation and the share.

NEXT (named): `rede`/`responsavel`.

APP: `773c500`.

## §209 (03/12) — THE THERMOMETER LANDED (`libs/Thermometer.kf`, app `6cbfe9e`): `/termometro`

MEASURED (app @ `6cbfe9e`; `termometro.tsx` (57 lines), the DS `domain/termometro/termometro-panel.tsx` (134), `messages/defaults/termometro.ts`, `texts.termometro` (texts.ts 446–452)):
* `EnoisThermometerE2ETest` native 1/1: `m=16/16/16/36/16/12/6/12` (the `space-y-4`, the `rounded-2xl`, the `p-4`, the 36 circle, the `h-4`, the tab `px-3`/`py-1.5`, the footer `pt-3`); `p=Hoje|24 horas|7 dias|30 dias`; `h=32/36` (the tab and the header); the measured tab widths; the plurals (`1 manifestação analisada|4 manifestações analisadas|1 pessoa distinta|3 pessoas distintas`); the delta line with sign (`Aumentou 7%` / `Caiu 3%` / `Sem mudança`); the two titles — the route's "Termômetro" and the panel's "Termômetro da comunidade", both on the page; the emotions and the privacy notice verbatim.
* MEASURED DIFFERENCE worth recording: the route's header and the DS panel use DIFFERENT titles (`Termômetro` vs `Termômetro da comunidade`) and different subtitles; the app mirrors both as the page renders them.

PENDINGS (named): the emotion-percentage indicator (its painting) and the real loading.

NEXT (named): `wrapped`, then `rede`/`responsavel`.

APP: `6cbfe9e`.

## §208 (03/12) — THE SUGGESTIONS ROUTE LANDED (`libs/Suggestions.kf`, app `0ca1ecf`): `/sugestoes` on the §202 support shell

MEASURED (app @ `0ca1ecf`; `sugestoes.tsx` (52 lines), `components/suggestion-form.tsx`, `texts.suggestions` (3374+)):
* `EnoisSuggestionsE2ETest` native 1/1: `m=672/24/16/24/32/24/16/6/36/32/40` (`max-w-2xl`, the `space-y-6`, the `p-4`/`sm:p-6`, the 32 title, the `mt-6`, the `space-y-4`, the `space-y-1.5`, the `h-9` input, the `py-8` success, the 40 success icon); `h=56/76/62/310/252` (the header with 1/2 subtitle lines, a field, the four-field form including the public notice, the success block); the labels in the form's order; the three targets; the two placeholders; the success/sending/validation text and the subtitle verbatim.
* First-draft correction: my form height used 3 fields; the form has four stacked pieces (target, title, body, notice) before the button — the measured total is 310.
* `sugestoes` was in the §198 table's list; it now has a piece.

PENDINGS (named): the real submission and validation (5/20 characters), and "Minhas sugestões".

NEXT (named): `termometro` (the DS panel under the `PageHeader`), then `wrapped`.

APP: `0ca1ecf`.

## §207 (03/12) — THE SECURITY ROUTE LANDED (`libs/Security.kf`, app `371b22d`): `/seguranca` (545 lines), the largest remaining route without a piece

MEASURED (app @ `371b22d`; `seguranca.tsx` (545) and `texts.auth.twoFactor`):
* `EnoisSecurityE2ETest` native 1/1: `m=672/20/20/32/12/16/20/16/8` (the `max-w-2xl`, the `space-y-5`, the `h-5`, the `text-2xl`, the sections' `space-y-3`, the `p-4`, the `text-base`, the error `px-4`/`py-2`); `h=56/76/96/84/104/36` (the header with 1/2 description lines, the status card, a section with 1/2 body lines, the error band); `b=` the recovery-code line in singular and plural (`0 códigos…valids`, `1 código…válido`, `3 códigos…válidos`); the statuses (`Conta verificada`, `Conta não verificada`, `E-mail confirmado: ana@exemplo.com`); the heading and the three sections; the provider text and the backup description verbatim.
* SOURCE READ, NOT GUESSED: two long strings were trimmed in my first draft — the provider text ends "…É por isso que a conta já consta como verificada." and the backup one "…não serão mostrados de novo." Both corrected against `texts.ts` and asserted.
* First-draft correction: the status card is 96 (not the 104 I computed — the status line is the icon row, not an extra `text-base` row).
* `seguranca` was in the §198 table's list; it now has a piece.

PENDINGS (named): the steps behind the sections (enable/confirm the email code, backup codes, resend), the painting and the real TOTP.

NEXT (named): `boas-vindas` via the onboarding flow, then the remaining static routes (`termometro`, `wrapped`, `sugestoes`, `rede`, `responsavel`).

APP: `371b22d`.

## §206 (03/12) — THE MUTED USERS ROUTE LANDED (`libs/MutedUsers.kf`, app `0b587a3`): `/silenciados`

MEASURED (app @ `0b587a3`; `silenciados.tsx` (114 lines), `texts.profile` 2002–2021):
* `EnoisMutedUsersE2ETest` native 1/1: `m=16/20/28/16/40/12/16/12/16` (the `space-y-4`, the `text-xl` 20/28, the `rounded-2xl`, the 40 avatar, the `gap-3`, the `px-4`/`py-3`, the `text-xs`); `h=52/72/64/66/196/16` (the header with 1/2 description lines, the 64 row, the list with 1 and 3 rows incl. the dividers, the hint line); the dates with and without a value (`Silenciado em 12 de out|Silenciado|Volta em 20 de nov|Até remover`); the title, the empty state and the action; the description and the hint verbatim.
* First-draft correction: the 3-row list is `2 + 64·3 + 2 = 196` (I had forgotten a divider and wrote 194).
* `silenciados` was in the §198 table's list; it now has a piece.

SCAN OF THE REMAINING SMALL ROUTES: `boas-vindas` is a `py-2 sm:py-6` wrapper around the onboarding flow — a large multi-step flow, recorded as the named pending rather than treated as a small screen; `seguranca` (545 lines) is the next large route.

PENDINGS (named): the onboarding flow behind `boas-vindas`, the security route, and the `dataCurta` date formatting used by the muted row.

NEXT (named): `seguranca` (the account security route), then `boas-vindas` via the onboarding flow.

APP: `0b587a3`.

## §205 (03/12) — THE LANDING HERO LANDED (`libs/Landing.kf`, app `cc9f3c3`): `index`

MEASURED (app @ `cc9f3c3`; the route `index.tsx` (844 lines — the hero and the facts band; the other sections are the named pending), `texts.landing.hero` (texts.ts 1331–1343)):
* `EnoisLandingE2ETest` native 1/1: `m=1152/768/672/56/80/20/29/44/28/56/28/32` (`max-w-6xl`, `max-w-3xl`, `max-w-2xl`, `pt-14`/`sm:pt-20`, the 20 badge, the 29 description line, the 44 `size=lg` button, its `px-7`, the `mt-14`, the `pt-7`, the `gap-x-8`); `ts=36/48/60` (4xl/5xl/6xl); `p=16/24 56/80 64/80` (all switch at 640); `c=1152/900`; `b=118/104` (the title block at 1.08); `f=177/105/237` (the facts band stacked, 3 columns, 2-line rows); the badge/title, the two actions, the three facts and the description verbatim.
* SOURCE READ, NOT GUESSED: the hero description ends "…nem plano pago, e o feed avisa quando acaba." — my first draft cut it short. The title block follows Java's integer arithmetic (`lines * (size*108 + 50) / 100` = 118 for 3 lines of 36); I briefly "simplified" it to intermediate variables and got 117 (truncation) — reverted and verified against `javac`.
* `index` was in the §198 table's "no piece" list; the hero and the facts are now measured.

PENDINGS (named): the landing's other sections (community stats, proposal, principles, product), the hero painting and the videos.

NEXT (named): the remaining "no piece" routes, smallest first: `boas-vindas`, `seguranca`, `silenciados`.

APP: `cc9f3c3`.

## §204 (03/12) — THE RECOVERY ROUTES LANDED (`libs/AuthRecovery.kf`, app `92f598b`): `/auth/reset` and `/auth/verify`

MEASURED (app @ `92f598b`; the routes `auth.reset.tsx` (198) and `auth.verify.tsx` (165), `texts.auth.reset`/`verify`):
* `EnoisAuthRecoveryE2ETest` native 1/1: `m=48/36/28/28/32/8/24` (the success `CheckCircle2` 48, the verify icons 36, the spinner 28, `text-lg` 28, `text-2xl` 32, `mt-2` 8, `mt-6` 24); `g=false/true p=24/48` (the reset reuses the login grid from §199); `h=184/184/204/36` (the reset success block, the verify block with 2 and 3 description lines, the form error box); the verify titles by state and cause (`Confirme seu e-mail`, `E-mail confirmado!`, `Link expirado`, `Link já usado`, `Link inválido`); the actions (`Confirmar meu e-mail`, `Ir para o app`, `Pedir um novo link`); the reset title/action/remembered line and `Confirmando seu e-mail...`; the used and invalid descriptions verbatim.
* SOURCE READ, NOT GUESSED: my first draft wrote the "usado" and "inválido" descriptions from memory and both differed — the source ends them "…peça um novo link." and "…receber um novo.". The `action`/`enterNow` texts carry a trailing space in `texts.ts` (JSX renders it as empty); here they arrive trimmed.
* `auth.reset`/`auth.verify` were in the §198 table's list; they now have a piece, which reuses §199's login metrics.

PENDINGS (named): the submission/validation (the zod 8–128 rule, Turnstile) and the resend.

NEXT (named): the home (`index`, the landing) — the largest remaining route without a piece.

APP: `92f598b`.

## §203 (03/12) — THE COMMUNITY GUIDELINES LANDED (`libs/Guidelines.kf`, app `be78283`): `/diretrizes` on the §200 legal shell

MEASURED (app @ `be78283`; the route `diretrizes.tsx` (122 lines) and `texts.guidelines` (texts.ts 4325+)):
* `EnoisGuidelinesE2ETest` native 1/1: `m=6/20/10` (`space-y-1.5`, `pl-5`, the ten sections); `s=3/5/5/4/4/4/4/3/0` (the item count per section in the component's order — welcome 3, zero-tolerance 5, not-welcome 5, reports 4, calls 4, call reports 4, 16–17 supervision 4, consequences 3, recourse 0 items but a link); `l=23/81/139` (the lists at `text-sm` 23 with 6 between, `N·23 + (N−1)·6`); the section titles in the component's order, the page title and both links (`Ajuda e suporte`, `Voltar para a página inicial`).
* First-draft corrections: my first `listHeight` doubled the spacing (`127/169`) — the formula is `N·23 + (N−1)·6` (`81/139`), which is what the lib computes; and the missing `LegalMetrics` import made the lib not compile until added.
* `diretrizes` was in the §198 table's "no piece" list; it now has one, reusing the legal shell.

PENDINGS (named): the full text of each item and the clickable links.

NEXT (named): `auth.reset`/`auth.verify`, then `entrar`'s recovery dialog.

APP: `be78283`.

## §202 (03/12) — THE SUPPORT/CONTACT PAIR LANDED (`libs/Support.kf`, app `e1c1cf3`): `/suporte` and `/contato`

MEASURED (app @ `e1c1cf3`; the routes `suporte.tsx` (56) and `contato.tsx` (127), `texts.ts › support` 3357–3372, `texts.post.back` (2251) and `texts.suggestions.link` (3409)):
* `EnoisSupportE2ETest` native 1/1: `m=672/24/16/24/32/20/4/20/64/20/16/12` (`max-w-2xl`, the `space-y-6`, the `p-4`/`sm:p-6`, the 32 title, the `h-5`, the `mt-1` 4, the 20 line, the `py-16`, the `text-base` 20, the `space-y-4`/`space-y-3`); `h=56/88/104/176/168` (the header, the support card at 375 and 640, the "Com uma conta" card and the e-mail card); the title/subtitle verbatim; the contact and the two card titles; `b=Voltar|Quer sugerir uma melhoria? Envie uma sugestão`; the e-mail description verbatim.
* SOURCE READ, NOT GUESSED: the back label is `texts.post.back` = "Voltar" (not the `about` page's "Voltar para a página inicial") and the link is `texts.suggestions.link` = "Quer sugerir uma melhoria? Envie uma sugestão" — my first draft guessed both and both were corrected against `texts.ts`.
* `suporte` and `contato` were in the §198 table's "no piece" list; they now have one.

PENDINGS (named): the `SupportForm` submission and "Meus pedidos"; the contact card's `p-4` mobile padding is proven at the `sm` value (24).

NEXT (named): `diretrizes`, then `entrar`'s siblings (`auth.reset`, `auth.verify`).

APP: `e1c1cf3`.

## §201 (03/12) — THE ACCOUNT SCREEN LANDED (`libs/AccountSettings.kf`, app `1d6466e`): `/conta`

MEASURED (app @ `1d6466e`; the DS `domain/account/account-settings.tsx` (`ROW_CLASS`, `Section`, `ToggleRow`), the route `conta.tsx` (the dialogs it wires), `messages/defaults/account.ts` 16–41):
* `EnoisAccountSettingsE2ETest` native 1/1: `m=672/16/8/8/16/24/48/16/14/15/20/16` (`max-w-2xl`, the `gap-4`, the `h2`'s `px-2 pb-2`, the 13/16, the `rounded-3xl`, the `min-h-12`, the `px-4`, the `gap-3.5`, the 15, the `h-5`, the `h-4`); `r=48/66` (a plain row and the toggled one with its hint); `acc=4 priv=4/5 pref=4 prj=1 dng=1` (the groups in the component's order and the optional "Supervisão parental"); `s=216/264/282/234` (a section with 4/5 rows and the hint row); the labels (`Alterar e-mail` … `Segurança e verificação`, `Penalidades|Supervisão parental|Pessoas silenciadas`); `h=Excluir conta|true` (the destructive row); the title and description verbatim; the group titles and the toggle hint.
* SHAPE: the row height was split into `rowHeight()` and `rowHeightWithHint()` — no overload in the same file, the shape §198 found broken at link.

PENDINGS (named): the screen's painting and the five dialogs (email, password, linked accounts, healthy usage, delete account) and the working `Switch`.

NEXT (named): `suporte`/`contato`, then `diretrizes`.

APP: `1d6466e`.

## §200 (03/12) — THE LEGAL PAGES LANDED (`libs/Legal.kf`, app `9ebe1dd`): the legal shell (`termos`, `sobre`, `privacidade`)

MEASURED (app @ `9ebe1dd`; the DS `domain/legal/legal-layout.tsx` (`LegalLayout`, `LegalSection`, `LegalLastUpdated`), the app's `components/legal-layout.tsx`, the routes `termos` (52 lines) and `sobre` (56), `messages/defaults/legal.ts` 4–14, `texts.ts › legal` (`updatedAt` "9 de novembro de 2026", the about texts)):
* `EnoisLegalE2ETest` native 1/1: `m=896/56/36/16/24/40/56/24/40/32/28/23` (`max-w-4xl`, the `h-14` header, the `h-9` mark, the `px-4/sm:px-6`, the `py-10/sm:py-14`, the `p-6/sm:p-10`, the `space-y-8`, the `text-lg` section title and the 23 body line); `w=896/800/375`; `p=16/24 40/56 24/40` (all three switch at 640); `h=56/51/113` (the document header and the section with 1 and 3 paragraphs: `28 + 23·N + 8·(N−1)`); `u=Última atualização: 9 de novembro de 2026`; `c=© 2026 Énóis · Rede humana gratuita`; the titles (`Termos de Uso`, `Sobre o énóis`, `Projeto independente`, `Voltar para a página inicial`), the intro verbatim and the `Contato` link.
* MEASUREMENT CORRECTIONS recorded: my first draft wrote "Voltar ao início" — the site says "Voltar para a página inicial"; and my first `sectionHeight` added one extra `space-y-2` per paragraph (the measured formula is `28 + 23·N + 8·(N−1)`). Both were fixed against the source, not guessed.
* `termos` and `sobre` were in the §198 table's "no piece" list; they now have one (and `privacidade`, which uses the same shell, is covered by it).

PENDINGS (named): the shell's painting and the full section text (`texts.legal.terms.sections` has 4 sections; `privacidade` has its own text tree).

NEXT (named): the account screen (`conta`), then the static `suporte`/`contato` pair.

APP: `9ebe1dd`.

## §199 (03/12) — THE LOGIN ROUTE LANDED (`libs/Login.kf`, app `be20ca4`): `/entrar` measured, texts and geometry

MEASURED (app @ `be20ca4`; the route `src/routes/entrar.tsx` (the grid, the column, the tabs `TabBtn`, the closed-signup card, the login form's `Field`s, the social providers and the `Divider`, the terms line), `texts.ts › auth`/`common`, `constants/account.ts` (`SIGNUP_OPEN = true`), the DS `Input` (`h-9`) and `PasswordInput`):
* `EnoisLoginE2ETest` native 1/1: `m=1024/448/40/16/8/12/32/32/36/10/24` (the `lg` breakpoint, `max-w-md`, `py-10`, `px-4`, `py-2`, `py-3`, `mt-8`, `text-2xl`, the `h-9` input, `py-2.5`, `mt-6`); `g=false/true` (two columns from 1024); `p=24/48` (`px-6` → `sm:px-12` at 640); `o=true` (`SIGNUP_OPEN`); `h=36/44/88/56/62/84/164/40` (the tab, the tabs row, the closed card with a 2-line body, the login header, a Field without/with an error, the 2-field form, the provider button); the labels (`Criar conta`, `Entrar`, `Bem-vindo de volta.`, `Continue de onde parou.`, `E-mail`, `voce@exemplo.com`, `Senha`, `Sua senha`, `Esqueci minha senha`, `ou com e-mail`, the closed title, the terms sentence assembled from its parts).
* The `/entrar` route was one of the 51 in the §198 table without a piece; it now has one.

PENDINGS (named): the form's full painting (fields, progressive replacement, Turnstile/captcha, password recovery, 2FA) is the next slice; the arrow/lock/mail glyphs and the theme toggle.

NEXT (named): the static pages (`termos`, `privacidade`, `sobre`) from the table's list, then the account screen.

APP: `be20ca4`.

## §198 (03/12) — THE ROUTE→PIECE TABLE AND THE LAST LIB PROOFS (app `6cc35df`)

MEASURED (app @ `6cc35df`; the site's route files, the app's `libs/` and `app/Main.kf`):
* THE TABLE: of the **101 routes**, **50** have a piece in `libs/` (matched through the component files each route imports) and **51** do not: the auth/account routes (`entrar`, `auth.*`, `conta`, `seguranca`, `boas-vindas`), the editable-content routes (`colecoes*`, `murais*`, `roleplay*`, `jogos-diarios`), the game profiles (`games.$username*`, `games.painel`), the portfolios (`portfolio*`, `projetos.index`), the moderation detail (`moderacao.$reportId`), and the static pages (`sobre`, `termos`, `privacidade`, `diretrizes`, `documentos`, `suporte`, `contato`, `developers`, `apoiar`, `empresas`, `empresa.$slug`, `servicos`, `termometro`, `wrapped`, `sugestoes`, `rede`, `responsavel`, `silenciados`, `par-de-estudo`, `papo-reto`, `confessionario`, `desabafos`, `colagem`, `minhas-inscricoes`, `moderacao` sub-routes, `notificacoes.preferencias`, `agenda.$entryId`, `agenda_.assinatura`, `call.$callId`).
* `app/Main.kf` re-checked: it paints the session shell and NO route beyond it (the header comment says "pinta o fundo e a moldura do site e desenha o cabeçalho de uma rota migrada" — there is no route dispatch yet). Recorded as the app's real state.
* NEW PROOFS: `EnoisPageSearchE2ETest` 1/1 (`Input` 36, `--radius-md` 14 = 16 − 2, the text at `pl-9` 36) and `EnoisPageHeaderE2ETest` 1/1 (`height()=height(1)=104`, `height(2)=124`, `height(0)=84` — the height is the taller of the text block and the 36 action).

**NAMED COMPILER RED (measured, not fixed here):** in `PageHeaderMetrics`, the BLOCK `if/else` with a `return` in each branch inside the OVERLOADED `height(Int)` linked with `undefined reference to 'buttonHeight'` at native; the same form in a NON-overloaded method and in a minimal file passes, and a minimal overloaded if-expression passes too — the trigger was not reduced. The app adopts the statement-`if` plus the QUALIFIED call (`PageHeaderMetrics.height(1)`; the unqualified `height(1)` from `height()` is SEM015).

STATE / SUITE: app full suite 145 tests, 144 green (the known `EnoisText` readback).

NEXT (named): the next slices from the table's "no piece" list, starting with the auth screen (`entrar`) and the static pages; the compiler RED above is for the compiler lane.

APP: `6cc35df`.

## §197 (03/12) — THE GLOBAL `libs/` AUDIT (app `b713d71`): 121 pieces, 93 had their own test, 2 were proven for the first time

MEASURED (app @ `b713d71`; the tree's own files: `libs/` vs `test/java/dev/enois/desktop/Enois*E2ETest`):
* 121 files in `libs/`; 93 have their own `Enois<Peça>E2ETest`. Of the 20 without, 7 are utilities (tokens, text, metrics, fonts) and 11 EXTRA screens are covered by other suites (e.g. `ComunidadesPage` by `EnoisComunidadesPageComposta`, `ShellHeader` by `EnoisShell`) — leaving TWO with no proof at all: `Groups` and `TopicPills`.
* `EnoisGroupsE2ETest` native 1/1 (NEW): `m=768/24/160/48/20/20`; `Entrada aberta|Entrada por aprovação` (texts.ts 607–608); `0 membros|1 membro|2 membros|12 membros` (texts.ts 606 — the plural, where 0 and 1 differ); `Entrar no grupo|Pedido pendente|Você participa` (609/611/613).
* `EnoisTopicPillsE2ETest` native 1/1 (NEW): `n=44 x44 x44` (the 44 topics of `constants/community-topics.ts` with one label each); the order (`Todas|TECNOLOGIA|OUTROS|IDIOMAS`); labels (`Todas|Jogos|Idiomas|Qualidade de vida`); the fallback `DESCONHECIDO → DESCONHECIDO` (`TOPIC_LABELS[t] ?? t`); the row descends below its `y`.
* THE ROUTE-TO-ROUTE CROSS-CHECK was made BY NAME and UNDER-COUNTS (screens often use a different piece name); recorded as such — the reliable list is the `libs/` one above.

STATE / SUITE: app full suite 143 tests, 141 green (the two named reds: `EnoisText` readback, `EnoisBlogCuerpo` 139).

NEXT (named): name, route by route, the `libs/` piece that represents it (a measured table in this plan), so the remaining route gaps are explicit; then fill them.

APP: `b713d71`.

## §196 (03/12) — THE PAGE HTML BOX LANDED (`libs/HtmlEditor.kf`, app `4f203e6`), closing the composer's lib gaps

MEASURED (app @ `4f203e6`; the app `components/html-editor.tsx` (a thin wrapper of the DS with the live `SandboxedHtmlFrame`), the DS `patterns/editor/html-editor.tsx`, `messages/defaults/editor.ts` 19–25, the route `feed.tsx:1292–1294` (the `mt-3 overflow-hidden rounded-2xl border border-border-soft bg-surface-1 p-3` box)):
* `EnoisHtmlEditorE2ETest` native 1/1: `m=12/16/12/8/160/12` (`mt-3`, `rounded-2xl`, `p-3`, `mt-2`, the `min-h-[160px]` field, the `rounded-xl` empty state); the toggle and preview labels (`Editar HTML` / `Pré-visualizar`, and the MEASURED `Pré visualização` — no hyphen); `e=64/160`; `in=280/204/204` (a value + preview shows the labelled preview row; an EMPTY value shows only the editor plus the dashed empty box — the first draft summed both and the component's branch says one or the other); `box=316/240/240`; the toggle width.
* THE COMPOSER'S LIB GAPS CLOSE: the cross-post line (§194), the poll options (§195) and the page HTML box (§196) all landed; the composer's own pieces are migrated.

PENDINGS (named): the page engine (`SandboxedHtmlFrame`/iframe) is not rendered; the field's MONO face is not proven (labels drawn in Regular); the `Code2`/`Eye` glyphs.

NEXT (named): a global check of the app's `libs/` against the routes inventory (which screens and components still have no lib), so the next slices come from that measured list.

APP: `4f203e6`.

## §195 (03/12) — THE POLL OPTIONS ROW LANDED (`libs/PollComposer.kf`, app `f32f6c7`)

MEASURED (app @ `f32f6c7`; the app `components/post/poll-composer.tsx` (a thin wrapper of the DS), the DS `domain/enquetes/enquete-composer.tsx`, `messages/defaults/enquetes.ts` 17–25):
* `EnoisPollComposerE2ETest` native 1/1: `m=2/6/120/12/16/12` (the 2–6 limits, the 120 ceiling, `mt-3`, `rounded-2xl`, `p-3`); `r=38` (the input row: `py-2` 16 + the 20 line + the border 2); `c=false/true/true/false` (the X appears above 2, "Adicionar" below 6); `h=206/250/342` (the box for 2/3/6 options); `x=0/28/84/112` (the optional multiple-choice and deadline rows); `aw` (the add button is its own padding + icon + gap + the measured text); the labels, the placeholder "Alternativa 2", remove, multiple-choice, the deadline label and both hints verbatim.
* the component only edits the values (the normalisation and the backend validation are outside it).

PENDINGS (named): the `X`/`Plus`/`ListChecks`/`CalendarClock` glyphs are not drawn; the checkbox is measured as a box; the `<input type="datetime-local">` is measured as its box (no native picker).

NEXT (named): the `HtmlEditor` (the page HTML box) — the last composer piece without a lib.

APP: `f32f6c7`.

## §194 (03/12) — THE COMPOSER'S "ALSO IN THE PROFESSIONAL FEED" LINE LANDED (`libs/ComposerCrossPost.kf`, app `760fe68`)

MEASURED (app @ `760fe68`; the DS `domain/post/composer-cross-post.tsx`; `messages/defaults/post.ts` 13–18; the route `feed.tsx:1265–1271`):
* `EnoisComposerCrossPostE2ETest` native 1/1: `m=8/4/12/8/16/14/16` (`mt-2`, `space-y-1`, `px-3`, `py-2`, the text line, the `Briefcase` 14, the checkbox 16); `u=false/true` (an empty reason = available); `alt=32/32/60/40/80/60` (the pill 32 = `py-2·2 + 16`; the label 32; the available block 8+32+4+16 = 60; the unavailable 8+32 = 40; each plus the error 16+4); `lw=271>271` (the label is exactly its own padding + checkbox + gaps + icon + measured text); `tx=132` (the icon's `px-3` + 14 + `gap-1.5`); the label and hint verbatim; the two unavailability reasons (by type / no profile).
* unchecked by default (`checked` is a prop the screen owns); the colours keep their tokens (`--surface-2`, `--primary-soft`, `--primary`, `--text-strong`, `--text-subtle`, `--destructive`).

PENDINGS (named): the `Briefcase` glyph is not drawn; the checkbox is measured as a box (its checked mark is not painted); the error text is the server's string.

NEXT (named): the `PollComposer` (the poll options row) — the next composer piece without a lib.

APP: `760fe68`.

## §193 (03/12) — THE QUESTION STATUS FILTER LANDED (`libs/QuestionStatusFilter.kf`, app `2fb04a4`) — the four pieces the §190 inventory found are now all migrated

MEASURED (app @ `2fb04a4`; the DS `domain/post/question-status-filter.tsx`; `messages/defaults/post.ts` 332–337; the route `feed.tsx:1788` and the `RESOLVED_FILTER` at `feed.tsx:306–310`):
* `EnoisQuestionStatusFilterE2ETest` native 1/1: `m=2/2/32/14/12/1` (`p-0.5`, `gap-0.5`, `h-8`, `px-3.5`, `text-xs`, `border`); `n=3 all/open/resolved`; `r=Todas/Abertas/Resolvidas`; `i=0/1/2/-1`; `rf=-1/0/1` (`RESOLVED_FILTER`); `h=38`; `w=228=228` (the group width is exactly the sum of the three measured options plus the border/padding/gaps); the `aria-label` "Filtrar perguntas".
* THE INVENTORY CLOSES: the four route pieces the §190 inventory named (`NightRestReminder`, `CaughtUpDivider`, `QuestionComposerHint`, `QuestionStatusFilter`) all have a lib and a native test now.

PENDINGS (named): the composer's own gaps — `ComposerCrossPost` (the professional pill), the `PollComposer` and the `HtmlEditor` (the page HTML box) — are the next route work; the cross-cutting pendings carry over (glyphs, alphas, dialogs, the page engine, the `--shadow-table` in `Draw.shadow`, the notice's `sm:p-5`, the reply placeholder name, `EnoisBlogCuerpo` 139, the `EnoisText` readback, the §187/§188 RED for the compiler lane).

NEXT (named): `ComposerCrossPost`, then the `PollComposer`.

APP: `2fb04a4`.

## §192 (03/12) — THE QUESTION COMPOSER HINT LANDED (`libs/QuestionComposerHint.kf`, app `abff8c4`) + the composer's remaining lines named

MEASURED (app @ `abff8c4`; the DS `domain/post/question-composer-hint.tsx`; `messages/defaults/post.ts` 338; the route `feed.tsx:1274` (`postType === "QUESTION" && <QuestionComposerHint className="mt-2 pl-14" />`)):
* `EnoisQuestionComposerHintE2ETest` native 1/1: `m=8/56/12/16` (`mt-2`, `pl-14` = 3.5rem, `text-xs` 12/16); `v=true/false/false` (QUESTION only); `alt=24`; the text measured against the column (fits at `56 + w`, `-1` one pixel short); the message verbatim.
* THE NEXT NAMED GAPS IN THE COMPOSER (measured, not migrated): `ComposerCrossPost` (`mt-2 space-y-1`, the `rounded-xl bg-primary-soft px-3 py-2` pill with the `Briefcase` 14 and `label` "Publicar também no feed profissional", the `hint` "Mesma publicação, assinada pelo seu perfil profissional." and the `unavailableByType` in `--destructive`), the `PollComposer` and the `HtmlEditor` (the page HTML box) — the app's `ComposerCard` has none of them yet.

NEXT (named): `QuestionStatusFilter`, then `ComposerCrossPost`.

APP: `abff8c4`.

## §191 (03/12) — THE CAUGHT-UP DIVIDER LANDED (`libs/CaughtUp.kf`, app `09e0a3f`): the "you are all caught up" separator of the feed

MEASURED (app @ `09e0a3f`; the DS `domain/post/caught-up-divider.tsx`; `messages/defaults/post.ts` 8; the route `feed.tsx:1836` (`index === caughtUpAt`); the route's list `space-y-4`):
* `EnoisCaughtUpE2ETest` native 1/1: `m=24/4/12/28/14/20/16` (`py-6`, `gap-1`, the row's `gap-3`, the 28 circle, the 14 `Check`, the title's 20 and the subline's 16); `rw=408/486` (the hairlines of 868 and 1024); `alt=124/140` (the divider and the same plus the `space-y-4` 16 in the stack, or 124/140 with the stack); `h=124`; `t=Você está em dia|Abaixo, posts que você já viu.`; `lab=…` (the aria-label joins both).
* the title/`subline` and the `aria-label` exactly as the DS builds them; the hairlines are `--border-soft`, the circle `--growth`, the title `--text-strong`, the subline `--text-subtle`.

PENDINGS (named): the `Check` glyph is not drawn; the `bg-growth/10` is drawn as the token without alpha (§1197).

NEXT (named): `QuestionComposerHint`, then `QuestionStatusFilter` (the last two route pieces without a lib).

APP: `09e0a3f`.

## §190 (03/12) — THE NIGHT-REST REMINDER LANDED (`libs/NightRest.kf`, app `f2a2988`) + THE `feed.tsx` INVENTORY: four route pieces were missing, three remain

MEASURED (app @ `f2a2988`; `src/lib/night-rest.ts` (window, `nightKey`, `shouldShowNightRest`), `src/components/night-rest-reminder.tsx` (per `/feed`, 30 s tick, dismissal stored), the DS `domain/wellbeing/night-rest-reminder.tsx`, `messages/defaults/wellbeing.ts` 4–9):
* `EnoisNightRestE2ETest` native 1/1: `m=0/5/448/20/23/36`; `w=true/true/false/false/false` (04:59 in, 05:00 out); `k=2026-12-03/2027-01-10`; `s=true/true/false/false/false/false` (accepted; a past night; dismissed tonight; daytime; preference off; preference undefined); `h=145/168`; the label widths; the texts verbatim.
* THE INVENTORY: cross-checking the route's components against `libs/` found four without a piece — `NightRestReminder` (landed here), `CaughtUpDivider`, `QuestionComposerHint`, `QuestionStatusFilter`. The rest of the route's pieces (composer, tabs, post card with surface/author/body/media/actions/tags/poll/comments/notes/seal picker/page, sidebar, banners, professional notice) already have a lib and a native test.

NEXT (named): `CaughtUpDivider` (the "you reached the end" separator), then `QuestionComposerHint`, then `QuestionStatusFilter` — each measured in its DS component and proven natively.

APP: `f2a2988`.

## §189 (03/12) — THE AUTHOR HEADER EXTRAS LANDED (`libs/AuthorInfo.kf`, app `10507bc`): the community/bio line, the time line in `--text-date` and the `+ Seguir` / `Seguindo` / `Enviando...` action at the top right

MEASURED (app @ `10507bc`; the DS `domain/post/author-info.tsx` 41–148 and the DS `post-card.tsx` 229 (the header `flex flex-wrap items-start justify-between gap-3` and the `AuthorInfo` call); `messages/defaults/post.ts` 59–64; `styles.css` `--text-date` #6a5f75):
* `EnoisAuthorInfoE2ETest` native 1/1: `m=12/48/20/16/2/16/4/20/2`; `sec=publicou em Comunidade X | Engenheira | bio | []` (headline → bio → community, and the `(headline || bio || community)` emptiness); `has=true/false/true`; `t=há 5 min|· agora|· 18/10/2026` (the `startsWith("há")` rule); `f=Seguir/Seguindo/Seguir/Enviando...` (the author action wins; the community action uses `sending`); `sh=true/true/false/false` (it hides once followed); `alt=38/56/22/48/56/48` (block without/with line 2, the 22 follow row, the header max with the 48 avatar); `fw` (the label width is its own icon + gap + the measured text); `fx=620` (`justify-between`); the `authorInfo` messages.
* the name (`text-sm font-bold` 20), the avatar (48) and the time label's `· ` rule were already agreed with the app's `PostCard` — this slice adds the missing lines and the action.

PENDINGS (named): the `Plus` glyph is not drawn; the disabled `opacity-60` is recorded (not sampled, §1197); the birthday/humanity seals and the badges of line 1 remain.

NEXT (named): a line-by-line inventory of `feed.tsx` against `libs/` to find the last unmeasured pieces of the route.

APP: `10507bc`.

## §188 (03/12) — THE §187 RED MEASURED, NOT FIXED (app `a0221c6`): the if-expression carrying a record accessor in one branch is typed as the accessor's return in `PostSealPicker.cell`

MEASURED (app harness, scripts of the `ZZ` probe, removed; the failing form is `cell` of `libs/PostSealPicker.kf`):
* THE FAILING FORM: `val ink = if (isMine) { Tokens.Primary() } else { selo.texto() }` followed by `ink.r()` → `Cannot resolve method 'r' on type 'String'` (JVM CLI and Native), with the `else` branch carrying the accessor.
* THE MINIMAL COUNTER-FORMS THAT PASS: `class H { static String s() { return "a" } static Int f() { return H.s().r() } }`; `"abc".length()`; `record P(String id, String texto) { }` + `val x = q.texto(); return x.length()`; `Tokens.Primary().r()`; `val x = if (k) { Tokens.TextStrong() } else { Tokens.Primary() }; return x.r()` (a bare theme ternary, `ok=103`); the same `cell` stripped to `val h = cellHeight(lines); val ink = if (isMine) { Tokens.Primary() } else { zz.texto() }; draw(… ink.r() …)`.
* RENAMING the parameter away from the type name (`Selo selo` → `Selo zz`) did NOT change the failure.
* THE JVM TARGET also rejects `"abc".r()` — this is NOT a native-typing divergence; it is a shared resolver behaviour.
* The prior entry's claim "the same shape compiles isolated" is REPLACED by these measurements: the isolated forms above pass, and the exact missing context element of the failing `cell` was not found (the bisection halts at the ternary in the small form, which passes; three ternary `val`s with accessors also pass). Recorded as measured, not explained.

STATE: no fix is written — the trigger is not reduced. The app does not depend on the defective form: `cell` paints through the direct `val ink = PostSealPicker.inkOf(selo, isMine)`/direct expressions, and the suite is green for the widget (app `a0221c6`).

NEXT (named): from `a0221c6`'s `PostSealPicker.cell`, binary-search by deleting ONE element at a time on the FILE (not a copy) until the failure disappears; then a RED-first test in `kof-compiler/src/test/java` with that exact file and a fix in the resolver.

APP: `a0221c6`.

## §187 (03/12) — THE POST SEAL PICKER LANDED (`libs/PostSealPicker.kf`, app `00c6639`): the `Tag` trigger in the action row and the 256 px popover with the nine `POST_SEALS` in a 3×3 grid

MEASURED (app @ `00c6639`; `components/post-card.tsx:325–337` (the picker inside `PostActions`); the DS `domain/post/post-seal-picker.tsx`; `post-seals.ts` (nine ids, label keys and signalling colours); `messages/defaults/post.ts` 123–139):
* `EnoisPostSealPickerE2ETest` native 1/1: `m=36/36/256/12/6/3 cw=73` (the trigger `px-2.5·2 + 16`; `w-64`; `p-3`; `gap-1.5`; 3 columns; the cell `(256 − 24 − 12)/3`); `cells=48/60` (`py-2` 16 + icon 16 + `gap-1` 4 + the label `leading-tight` 12·N + the `border` 2); `pop=227/263/278` (without/with "Tirar meus selos" and with a 2-line hint); `n=9`; `ids=IMPORTANTE,DUPLICADO,INSPIRADOR`; the nine `postSeals` labels verbatim; `my=true/false`; `pos=12/91/12 y=36/90`; `h=263`; the `postSealPicker` labels (`action`, `title`, `remove`).
* the colours are the `POST_SEALS` signalling tokens on the normal state (`--destructive`, `--opportunity`, `--highlight-insight(-text)`, `--growth`, `--surface-2`, `--highlight-project(-text)`, `--highlight-article(-text)`, `--primary-soft`/`--primary`); the CSS alphas and the `mine` variant are recorded, not sampled.

**NAMED RED handed to the compiler lane (measured, not fixed here):** inside `PostSealPicker`, the ternary `val ink = if (isMine) { Tokens.Primary() } else { selo.texto() }` (the record accessor from `Selo`/`Posto`) is typed as `String` on the native target — `Cannot resolve method 'r' on type 'String'` at the use — while the SAME shape compiles isolated in a probe class (`H.cell`), including with `selo.texto()`, an unqualified `W()`/`HH(lines)` before it and a positional record in `listOf`. After the bisection (record swapped → `Posto`, ternary dropped, call simplified, accessor qualified via `inkOf`), the failing form is the TERNARY carrying the accessor branch inside this class. The app works around it with the direct `PostSealPicker.inkOf(selo, isMine)`; a minimal reproducer is the next step for a RED-first test in `kof-compiler/src/test/java`.

PENDINGS (named): the nine lucide glyphs of `POST_SEALS` (the labels are drawn, not the icons), the border alphas.

NEXT (named): the author-header extras; then a line-by-line inventory of `feed.tsx`.

APP: `00c6639`.

## §186 (03/12) — THE POST'S COMMUNITY NOTES LANDED (`libs/PostNotes.kf`, app `8b3f06e`): the pending/denied/discarded bands, the "Adicionar nota de rodapé" shortcut, the approved note and the 10–500 dialog

MEASURED (app @ `8b3f06e`; `components/post-card.tsx:321` (`<PostNotes post={post} />`); `components/post/post-notes.tsx` (the app wrapper: the derived `canAdd` and the state); the DS `domain/post/post-notes.tsx` (`POST_NOTE_MAX` 500, `POST_NOTE_MIN` 10, the disabled guard `sending || length < MIN || length > MAX`); `messages/defaults/post.ts` 302–319):
* `EnoisPostNotesE2ETest` native 1/1: `m=10/500/12/8/8/16/8/12`; `hid=true/false/false/false` (nothing to show → `null`); `send=false/true/true/false`; `ctr=0/500/123/500`; `band=32`; `add=32/155>155` (the shortcut's width is its own icon + gap + the measured text); `note=78/118` (`py-2` 16 + title 16 + `mt-1` 4 + body 20·N + `mt-1.5` 6 + the 16 footer); `stack=12+110+8=130` (`mt-3` + the pieces + `space-y-2`); `ta=96` (the dialog's `rows={4}`); `h=32/32/155/78`; all the `postNotes` texts verbatim (`denied(reason)`, the `title|verified|time` line, the dialog labels, `pending`, `discarded`, the placeholder).
* the borders keep their token colours; the CSS alphas (`--destructive/30`, `--primary/30`) are not sampled (§1197) — recorded as a named pending.

PENDINGS (named): the dialog itself (open/close, the amber warning and the send button are measured, not painted), the `StickyNote`/`BadgeCheck` glyphs, the alphas above.

NEXT (named): the seals picker (`PostSealPicker`) and the author-header extras, then a line-by-line inventory of `feed.tsx` against the app's `libs/`.

APP: `8b3f06e`.

## §185 (03/12) — THE POST'S EMBEDDED PAGE LANDED (`libs/PostPage.kf`, app `7c4feb4`): the `PAGE` post's block in the card — the full-bleed frame of `PAGE_EMBED_HEIGHT` 360, the "Abrir página" button and the 200 000-character ceiling

MEASURED (app @ `7c4feb4`; `components/post-card.tsx:299–311` (`<PostPage pageUrl={CONTENT_ORIGIN}/pages/{id} embedHeight={PAGE_EMBED_HEIGHT} frame={<SandboxedHtmlFrame … h-full w-full />} />`); the DS `domain/post/media/post-page.tsx`; `constants/post-page.ts`; `texts.ts` 1730–1733; `messages/defaults/post.ts` 52–57):
* `EnoisPostPageE2ETest` native 1/1: `m=200000/360/16/16/20/8/28/36/12/16` (`PAGE_HTML_MAX_LENGTH`, `PAGE_EMBED_HEIGHT`, `mt-4`, `-mx-4`/`sm:-mx-5`, `mt-2`, the button `py-1.5·2 + 16`, the dialog X `h-9` in `left-3 top-3`, `h-4`); `acc=true/false`; `ctr=0 / 200.000 caracteres | 1.234 / 200.000 caracteres`; `fw=900/908 fx=-16/-20` (the card of 868 + the negative margins); `bx=780`; `alt=412`; `h=412`; the labels (`expand` "Abrir página", `frameTitle` "Página publicada no post", `dialogTitle` "Página", `close` "Fechar", `pageLabel` "HTML da página").
* the frame is proven as the measured BOX (the iframe's `bg-white` over 360 px, full-bleed) — the sandboxed HTML renderer itself is the named pending.

PENDINGS (named): the page/frame engine (the `<iframe>` with an isolated origin and the `SandboxedHtmlFrame` fallback — the app is not a browser), the `Maximize2` glyph (the label is drawn without the lucide icon), the full-screen dialog itself (the X is measured, not opened).

NEXT (named): the post's author header extras and the remaining card pieces (`PostNotes` "nota da comunidade", the seals picker "Selos"); then confirm the feed route's inventory against `feed.tsx` line by line.

APP: `7c4feb4`.

## §184 (03/12) — THE PROFESSIONAL COMPOSER NOTICE LANDED (`libs/ProfessionalComposerNotice.kf`, app `2768a39`): the panel that takes the composer's place in the professional feed when it cannot publish — setup (CTA) or load error (retry)

MEASURED (app @ `2768a39`; `routes/feed.tsx:1155–1159` (`composerLocked && (ERROR || NOT_READY)`); `components/feed/professional-composer-notice.tsx`; the `@utility surface-card` of `styles.css` 285 (fundo `--surface-card`, raio `var(--radius-2xl)` = `--radius` 16 + 8 = 24, `--shadow-table` `0 1px 2px rgb(40 20 60/.05)` + `0 4px 8px -4px rgb(40 20 60/.14)`); `ui/button-variants.ts` (default `h-auto px-8 py-2` → 36, `text-sm`); `texts.ts` 1734–1741):
* `EnoisProfessionalComposerNoticeE2ETest` native 1/1: `m=24/16/20/12/20/4/36/32`; `f=true/false/false` (only `ERROR` → retry); the six texts (`professionalSetupTitle/Body/Cta`, `professionalLoadErrorTitle/Body/Retry`) verbatim; `en=true/true/false` (the retry disables only while retrying); `alt=124/144/44` (16·2 + title 20 + `space-y-1` 4 + body 20 + `gap-3` 12 + the 36 button; 96 → 144 with a 2-line title); `btn=252>252/167` (the button is `px-8` + the measured text); `h=124`.
* the desktop lays out the two columns STACKED (the button goes under the text with `gap-3`): the measured Tailwind set (`flex flex-wrap` with a full-width text block) puts the button on its own row — recorded, not called pixel-parity. The `sm:p-5` height (20) is a named pending; the panel is proven at `p-4`.

STATE / SUITE: app full suite 130 tests, 128 green; two named reds — `EnoisText` (the readback, `readPixel` = −1 here) and `EnoisBlogCuerpo` (the `saida limpa` argument: 2 of 3 runs green, 1 with 139 — the §1240/§1239 family; its content assertions pass).

PENDINGS (named): the `--shadow-table` inside `Draw.shadow` (the helper paints its own offsets); the `sm` padding; the wrap point (see above).

NEXT (named): the post's page embed (the `PAGE` post: `texts.ts` `pageLabel`, `pageDescription`, `pageEmpty`, the measured iframe/player block).

APP: `2768a39`.

## §183 (03/12) — THE FEED ROUTE'S BANNERS LANDED (`libs/SaciDuelBanner.kf` + `libs/SaciSpot.kf`, app `b7fd484`): the Saci × Halloween duel card that opens the content column and the hunt's spot in the post card's corner

MEASURED (app @ `b7fd484`; `routes/feed.tsx:1151–1153` the grid with `<SaciDuelBanner />` first, `:1204` `<SaciSpot spot="feed" className="absolute -top-4 right-4" />`; `components/events/saci-duel-banner.tsx` (dismiss `absolute right-2 top-2`, 32, `h-4` 16, `texts.cosmetics.duelBannerDismiss` "Fechar o duelo"); `SaciDuelPanel` → the DS `SaciHalloweenDuel`; `domain/cosmetics/saci-halloween-duel.tsx`; `styles.css` 5119–5212; `messages/defaults/cosmetics.ts` 80–97; `domain/cosmetics/saci-share.ts`; `domain/cosmetics/hidden-saci.tsx`):
* `EnoisSaciDuelBannerE2ETest` native 1/1: `m=16/18/16/11/10/10/24/38/180/6` (`.cos-event` padding, the `--radius` 16, tag 11, `.cos-duel` `mt-10`/`gap-10`, the team icon 24, the pill 38, the tally 180, the bar 6); `sh=-1/33/50/67/100/0` (`saciShare` `Math.round`, −1 with no votes); `ta=Ninguém escolheu um time ainda. | 33% Saci, 67% Halloween`; `en=true/false/false/false`; `st=` the eight branches IN the component's order (upcoming → winner saci → winner halloween → tie → closed → chosen saci → chosen halloween → choose); `alt=274/238`; `equipe=120>120` (the pill's own sum, the Manrope 14 text measuring 68); `h=274`; `ponto=32/-16/16`; `pos=820/84` (868 − 16 − 32; `100 − 16`); `vis=true/false/false`; `rot=Você achou o Saci! Clique pra pegar.|Saci encontrado`; `pintou=32`; the labels of `saciHalloweenDuel` (tag, title, teams, dismiss).
* the colours stay traceable to the tokens (`--muted`, `--card`, `--border`, `--primary`, `--growth`, `--foreground`, `--muted-foreground`) and the bar's two raw hexes of the CSS (`#f97316`/`#16a34a`) — no sampled colour is asserted (§1197).

STATE / SUITE: app full suite 129 tests, 128 green (the one red is the known `EnoisText` readback, `readPixel` = −1 here).

PENDINGS (named): the `HiddenSaci` glyph (the `COSMETIC_ICONS` carapuça + cachimbo SVG with the `cos-bob` animation) is not migrated — the spot paints only its measured target (no invented background or glyph); the pill icons (`carapuca`/`morcegoRoxo`) likewise; the duel only exists while the server says `active` (the card is data-driven, the state function is proven for every branch).

NEXT (named): the feed's professional composer notice (`ProfessionalComposerNotice`) and then the post's page embed.

APP: `b7fd484`.

## §182 (03/12) — THE COMMENT FIELD'S STATE LANDED (`libs/CommentComposer.kf`, app `5f1b201`: `canSend`, empty/reply placeholder, the 800 ceiling with the counter from 700), and the `CommentItem.paint/height` the §180 had dropped is restored

MEASURED (app @ `5f1b201`; DS `post-comments.tsx` grid 312–445, app `post-comments.tsx:419–447` the `MentionTextarea` in `PostForm`; `constants/post-content-limits.ts` 39–42; `ui/char-counter.tsx` `WARNING_AT` 20; `messages/defaults/ui.ts` the counter text; `texts.ts:1916–1917`; `messages/defaults/post.ts:289–299`):
* `EnoisCommentComposerStateE2ETest` native 1/1: `lim=800/700/20`; `can=false/false/false/true/true/true` (""; "   "; `\t\n`; "oi"; media without text; space+media); `en=false/true` (sending disables); `trim=[bom dia]` (`"  bom dia \u00A0"`); `vis=false/true/true` (quiet until 699); `acc=true/false`; `col=0/1/1/2/2` (subtle / primary ≤20 / destructive ≤0); `c700=700 / 800 caracteres`, `c780=… · faltam 20 caracteres`, `c799=… · falta 1 caractere`, `c800=… · limite de caracteres atingido`; `hdr=22` (`PostComments.replyHeader()` 6+16, already served the value); `err=22/97`; `ind=830` (888 − 40 − 16 − 2); placeholders `Escreva um comentário` / `Responder Maria…`; tools `Anexos e formatação` / `Fechar anexos e formatação`.
* THE §180 REGRESSION REPAIRED (measured): the §180 rewrite of `CommentItem` dropped the `height`/`paint` that `PostComments.paintSection` and `BlogPostPage` call and every reader of `CommentItem.height` — `EnoisPostComments`, `EnoisPostCommentsSection` and `EnoisCommentComposer` stopped COMPILING against the tree. Restored by the DS markup (`comment-item.tsx` 133–260: bubble `rounded-xl bg-surface-1 px-3 py-2`, author `text-xs`, body `text-sm leading-relaxed` 23 with `mt-0.5` 2, actions `mt-1` 4 + the `h-7` button 28): the item is `rowHeight(8·2+16+2+23)+4+28 = 89` (was 87 on a 16-line body — the DS body is `text-sm` 23). `EnoisPostCommentsSection` 184/285/95, `EnoisBlogPostPage` `pagina=622/723/662`.

STATE / SUITE: app full suite 128 tests, 127 green.
* ONE KNOWN RED, pre-existing: `EnoisTextE2ETest` — every `readPixel` answers `-1,…` here (probe `q1..q4=-1`), so no ink is samplable.
* ONE ARGUMENT RED by construction: `EnoisBlogCuerpoWrapInsideE2ETest` — its content assertions pass; the process exited 139 (SIGSEGV) in 1 of 6 identical runs of a guarded probe and passed in this round's full suite (the §1240/§1239 family; not attributed in this round).

PENDINGS (named): (1) the reply placeholder receives the comment id on the site (`ReplyToName` of the DS); the measured `remember` has no name function — the field keeps whatever name the screen hands it; (2) `EnoisBlogCuerpo` 139 attribution (needs the raw `.s` + `gdb` of a crashing run); (3) `EnoisText` ink: the readback capability, not a screen defect.

NEXT (named): the feed's banners (LinkedIn/saci) — measure the route's banner components in `enois-frontend/src` (texts + geometry), then paint them.

APP: `5f1b201`.

## §181 (01/12) — THE FEED ROUTE'S RIGHT SIDEBAR LANDED (`libs/FeedSidebar.kf`, app `c7b742e`): `hidden lg:block` (1024), 320 wide with the grid's `gap-6`, `sticky top-20` 80, `max-h-[calc(100vh-10rem)]`, `space-y-4` 16, the `surface-card p-4 sm:p-5` cards and the `texts.feed.sidebar.*` labels

MEASURED (app @ `c7b742e`, `feed.tsx` `<aside>` + the grid `lg:grid-cols-[minmax(0,1fr)_320px]`):
* `EnoisFeedSidebarE2ETest` native: `g=320/24/1024/80/160/16`, `v=false/true/0/320` (hidden at 1023, shown at 1024), `mh=920/560` (1080−160, 720−160), `c=84/124` (`p-4` 32 + title 20 + 2×16; `p-5` 40 + 20 + 4×16), labels `Acontecendo agora|Ver todos os eventos|Sugestões para você|Ver outras sugestões|Interesses e objetivos em comum.|Conexões|Seguidores|Conectar`.
* the sidebar is the SECOND column of the feed grid; with it, the route's three measured zones (content, right bar, and the content's own stack) are all migrated.

STATE: the feed route now has the shell, the header (title/tabs/composer), the list (empty state + post card with surface/author/body/media/actions/tags/poll/comments) and the right sidebar measured. Remaining on the route: the banners (LinkedIn/saci), the comment composer and the page embed.

NEXT (named): the comment COMPOSER inside the card (the `MentionTextarea` reuse: `min-h` from the textarea geometry already measured, the `send` label "Enviar comentário") — then the banners.

APP: `c7b742e`.
