[English](webui.md) | [Português](webui.pt_BR.md)

# kof.webui — a biblioteca frontend declarativa com SSR

**Status:** disponível · **Introduced:** 0.6.7 · **Library:** `libs/webui/` ·
**Alvos:** JVM, Script, JS, Native (Kof puro)

## O que é

A metade frontend da plataforma web completa (B3/#1163): uma árvore de
componentes em Kof puro (`Node`/`Attr`) renderizada para HTML escapado no
servidor. Sem sintaxe nova e sem primitiva nova no core — as rotas ficam no
`kof.web` (`app.get("/") { return renderPage(...) }`) e a biblioteca compõe o
HTML que o handler devolve.

| Camada | Faces |
|---|---|
| Árvore de componentes | `Attr(name, value)`, `Node(tag, attrs, children, text)`, `attr`, `text`, `el`, `elText`, `elAttrs` |
| Elementos | `div`, `divText`, `section`, `mainEl`, `header`, `footer`, `nav`, `p`, `h1`, `h2`, `h3`, `span`, `li`, `ul`, `img`, `a`, `button` |
| Roteamento | `link(path, label)`, `navLinks(paths, labels)` — âncoras sobre o Router do `kof.ui` ou navegação simples de servidor |
| Formulários | `form`, `input`, `field`, `textArea`, `selectField`, `button`; `urlEncode`, `formEncode` |
| Renderização | `escape` (`&` `<` `>` `"` `'`), `isVoid`, `renderAttrs`, `render(Node)`, `renderPage(title, body)`, `renderPageWithStyle(title, css, body)` |

## Exemplo

```kof
import webui.WebUi

main() {
    var app = web.app()
    app.get("/") {
        headerSet("Content-Type", "text/html; charset=utf-8")
        var body = mainEl(listOf(
            h1("Loja <Kof>"),
            navLinks(listOf("/", "/sobre"), listOf("Início", "Sobre")),
            form("/enviar", "post", listOf(
                field("Nome", "nome", "text", ""),
                button("Enviar")
            ))
        ))
        return renderPage("Loja <Kof>", body)
    }
    app.listen(8080)
}
```

`urlEncode` é `application/x-www-form-urlencoded` (livres `[A-Za-z0-9-_.~]`
ficam, espaço vira `+`, todo outro byte UTF-8 vira `%XX`) escrito em Kof puro
com `substring`/`charAt` para rodar também no JS e no Native (sem
`String.getBytes()`). `renderPage` emite um documento HTML completo (doctype,
meta utf-8 + viewport, título escapado, corpo renderizado); a rota define
`Content-Type: text/html; charset=utf-8`.

## Escopo honesto

* **Renderização no servidor (HTML estático) com formulários e links
  progressivos.** A reatividade no cliente segue no `kof.ui`
  (`Router`/`AppState`) — a biblioteca SSR não carrega runtime de cliente nem
  hidratação.
* Texto e valores de atributo são SEMPRE escapados; `renderPageWithStyle` emite
  o CSS literalmente (passe um literal confiável) enquanto título e corpo são
  escapados.
* Elementos vazios (`img`, `input`, `br`, …) renderizam sem tag de fechamento.

## Prova

`WebUiE2ETest` (5/5): a mesma sonda renderiza byte-idêntico em JVM, Script, JS
e Native x86 (título escapado `Olá <mundo> & "aspas"`, links de nav, formulário
com `field`/`textArea`/`selectField`/`button`, `ul`, `img`, `renderPage` com
título escapado, `formEncode` → `q=x%26y&a+b=1`), e a rota HTTP SSR serve o
documento renderizado pelo `kof.web` na JVM (HTTP 200, `Content-Type:
text/html; charset=utf-8`, `<!DOCTYPE html>`, título/h1 escapados, markup do
formulário).
