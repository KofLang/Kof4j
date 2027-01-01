[English](webui.md) | [Português](webui.pt_BR.md)

# kof.webui — the declarative SSR frontend library

**Status:** available · **Introduced:** 0.6.7 · **Library:** `libs/webui/` ·
**Targets:** JVM, Script, JS, Native (pure Kof)

## What it is

The full web platform's frontend half (B3/#1163): a component tree in pure Kof
(`Node`/`Attr`) rendered to escaped HTML server-side. No new syntax and no new
core primitive — routes stay in `kof.web` (`app.get("/") { return renderPage(...) }`)
and the library composes the HTML the handler returns.

| Layer | Faces |
|---|---|
| Component tree | `Attr(name, value)`, `Node(tag, attrs, children, text)`, `attr`, `text`, `el`, `elText`, `elAttrs` |
| Elements | `div`, `divText`, `section`, `mainEl`, `header`, `footer`, `nav`, `p`, `h1`, `h2`, `h3`, `span`, `li`, `ul`, `img`, `a`, `button` |
| Routing | `link(path, label)`, `navLinks(paths, labels)` — anchors over `kof.ui`'s Router or plain server navigation |
| Forms | `form`, `input`, `field`, `textArea`, `selectField`, `button`; `urlEncode`, `formEncode` |
| Rendering | `escape` (`&` `<` `>` `"` `'`), `isVoid`, `renderAttrs`, `render(Node)`, `renderPage(title, body)`, `renderPageWithStyle(title, css, body)` |

## Example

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

`urlEncode` is `application/x-www-form-urlencoded` (unreserved `[A-Za-z0-9-_.~]`
stay, space becomes `+`, every other UTF-8 byte `%XX`) written in pure Kof with
`substring`/`charAt` so it runs on JS and Native too (no `String.getBytes()`).
`renderPage` emits a complete HTML document (doctype, utf-8 + viewport meta,
escaped title, rendered body); the route sets `Content-Type: text/html; charset=utf-8`.

## Honest scope

* **Server-side rendering (static HTML) with progressive forms and links.**
  Client-side reactivity stays in `kof.ui` (`Router`/`AppState`) — the SSR
  library carries no client runtime and no hydration.
* Text and attribute values are ALWAYS escaped; `renderPageWithStyle` emits the
  CSS verbatim (pass a trusted literal) while the title and body are escaped.
* Void elements (`img`, `input`, `br`, …) render without closing tags.

## Proof

`WebUiE2ETest` (5/5): the same probe renders byte-identically on JVM, Script,
JS and Native x86 (escaped heading `Olá <mundo> & "aspas"`, nav links, form with
`field`/`textArea`/`selectField`/`button`, `ul`, `img`, full `renderPage` with
escaped title, `formEncode` → `q=x%26y&a+b=1`), and the SSR HTTP route serves
the rendered document over `kof.web` on JVM (HTTP 200, `Content-Type:
text/html; charset=utf-8`, `<!DOCTYPE html>`, escaped title/h1, form markup).
