[English](contracts.md) | [Português](contracts.pt_BR.md)

# Standard Library — Contrato 1.0 (superfície congelada)

**Status:** CONGELADO 01/01/2027 (MISSÃO 1.0 item A3) · **Trava:**
`StdlibContractTest` · **Fonte de verdade:** as tabelas de dispatch do
compilador publicadas por `StdCatalog` (sustentadas por `StdCatalogTest` +
`StdCatalogSignaturesTest`) e [`stdlib.pt_BR.md`](stdlib.pt_BR.md) (estados
dos módulos e gaps por alvo).

## 1. O que está congelado

O contrato 1.0 da stdlib é a **superfície pública Kof** dos namespaces
`kof.*` e a regra de que toda face ou roda no alvo, ou recusa com
**diagnóstico nomeado** (nunca fallback silencioso — R6):

- **37 namespaces / 332 membros** (`StdCatalog.namespaces()` /
  `membersOf`), cada um travado contra o `switch (name)` real do typer por
  `StdCatalogTest` (sem membro fantasma, sem case literal escondido).
- **324 assinaturas gravadas** (`StdCatalog.signaturesOf`), travadas por
  comportamento contra os dispatchers reais em `StdCatalogSignaturesTest`.
- Os **8 membros sem assinatura gravada** são nomeados com honestidade
  (`buffer.alloc/peek8/peek32/peek64/poke8/poke32/poke64`, `image.decode`):
  o comportamento é travado pelos testes do typer, e nenhuma assinatura é
  inventada (R6).
- **Digest canônico congelado** (SHA-256 do dump canônico descrito em §2):
  `5e36eae24933f0fa574f8df60651772f9997afefe312e859d95910379b19ecbd`

## 2. Dump canônico e verificação

`StdlibContractTest` monta o texto canônico assim: para cada namespace em
ordem lexicográfica crescente emite `[ns]`, depois para cada membro na
ordem declarada do typer emite `  member : sig1 | sig2` (ou `  member : -`
quando não há assinatura gravada). O SHA-256 dos bytes UTF-8 tem de bater
com o digest congelado acima; as contagens de namespace/membros/com
assinatura têm de ser 37 / 332 / 324.

Qualquer inclusão/remoção/renomeação de membro ou troca de assinatura muda
o digest e quebra o teste — a mudança tem de atualizar este documento, o
digest e o doc do módulo dono no mesmo commit (mudança quebradora exige
decisão da mantenedora: semântica congelada, D-*).

## 3. Regras de mudança na linha 1.0

1. **Só aditivo** na linha 1.0: membros/namespaces novos podem entrar com
   docs + testes; nomes e aridades existentes não são removidos nem
   alterados sem decisão da mantenedora (`DECISIONS.md`), bump de versão e
   nota de migração.
2. Todo membro ou roda no alvo ou reporta seu código de gap nomeado (ex.:
   `MEDIA001`, `WEB002`, `STR003`); degradação silenciosa é bug.
3. Os contratos de erro seguem o doc do módulo dono (`docs/stdlib/*.md`);
   exceções são valores `String` do Kof com o prefixo do código do módulo.
4. A semântica é travada pela matriz de conformidade
   (`ConformanceMatrixTest`) e pelas suítes E2E; este documento congela a
   *superfície*.

## 4. Inventário de namespaces (37 namespaces, 332 membros)

| Namespace | Membros |
|---|---|
| `Audio` | 1 |
| `Image` | 1 |
| `Mic` | 2 |
| `Video` | 1 |
| `auth` | 9 |
| `buffer` | 7 |
| `cache` | 5 |
| `config` | 8 |
| `crypto` | 13 |
| `db` | 5 |
| `encoding` | 8 |
| `gpu` | 13 |
| `http` | 12 |
| `image` | 1 |
| `json` | 2 |
| `jwt` | 3 |
| `keyExchange` | 4 |
| `keys` | 5 |
| `log` | 4 |
| `math` | 39 |
| `mq` | 7 |
| `net` | 12 |
| `observability` | 15 |
| `orm` | 12 |
| `passwords` | 3 |
| `process` | 3 |
| `random` | 8 |
| `rng` | 5 |
| `secrets` | 8 |
| `security` | 20 |
| `shell` | 5 |
| `ssh` | 3 |
| `strings` | 27 |
| `tetris` | 1 |
| `time` | 28 |
| `uuid` | 3 |
| `validation` | 29 |

Linha 1.0.0-RC. Pedidos e comentários pelo issue tracker do repositório (o
site público é só espelho).
