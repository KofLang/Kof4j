[English](common-patterns.md) | [Português](common-patterns.pt_BR.md)

# Kof Common Patterns

**Version:** 0.5.0-beta (Sep 2026)

## CRUD Entity (record + primary constructor)

```kof
record User(String name, String email)
var u = User("Mel", "mel@kof.dev")
```

## Service Pattern — prefer top-level functions (0.5.0-beta)

```kof
// Kof doesn't need Service/Repository ceremony — a top-level function is idiomatic
User findUser(Int id) {
    // implementation
}
String createUser(String name, String email): String {
    return json.encode(User(name, email))
}
```

If state is needed, use a class with a `Map`:

```kof
class UserService {
    Map<Int, User> store
    constructor() { store = mapOf() }
    put(Int id, User u) { store.put(id, u) }
    get(Int id): User? { return store.get(id) } // String?/User? if absent
}
```

## Web Handler — legacy + native

```kof
// Legacy (still supported)
handle(String method, String path, String body): String {
    if (path == "/users") return "{\"users\": []}"
    return "Not found"
}

// Native (idiomatic) — JVM
var app = web.app()
app.get("/users") { return json.encode(users) }
app.get("/users/:id") { return param("id") }
app.post("/users") { var u = json.decode<User>(body()); return json.encode(u) }
return status(201, json.encode(u))   // custom status code
headerSet("X-Custom", "value")       // custom header
app.use { ... }                      // middleware
app.ws("/chat") { wsSend("echo: " + wsMessage()) }        // WebSocket
app.sse("/events") { sse.send("tick"); sse.event("ev", "dados"); sse.close() }  // SSE
app.listen(8080)
app.listenSecure(8443)               // TLS
```

Complete `web.app()` on the JVM (routes `get/post/put/delete/patch/options`, `status(201, body)`,
`headerSet`, `app.use`, WebSocket `app.ws`, SSE `app.sse` with `sse.send/event/close`,
`listenSecure` TLS) — 30/08. Native base ✅ 03/09 (TLS `WEB002`, ws `WEB004`, sse `WEB003`); JS base (`web.app`/routes/context-fns) ✅ 16/09, TLS ✅ 25/12, `app.ws` ✅ 30/12 (#1158, `KofJsWebServer`), `app.sse` ✅ handler-scoped 16/09; JS `stats()` = WEB001 compile-time.

## HTTP client (0.5.0-beta)

```kof
var html = http.get("https://example.com")
var resp = http.post(api, json.encode(body), "Content-Type: application/json")
if (http.status(url) == 200) { println(resp) }
http.timeout(30)    // ms
http.retry(3)       // retries on exception + HTTP 5xx
http.circuit(5)     // opens the circuit after N failures for 30s; circuit(0) recovers
// verbs: get/post/put/delete/patch/options
// JVM + JS (Java HttpClient interop); Native HTTP002
```

## Error Handling

```kof
try {
    var result = riskyOperation()
    println(result)
} catch (String e) {
    println("Error: " + e)
} finally {
    println("Cleanup")
}

// Absence as a value — String? (0.5.0-beta)
String? maybe = find("key")
if (maybe != null) {
    println(maybe)
} else {
    println("not found")
}
```

## Collections — higher-order (0.5.0-beta)

```kof
var nomes = users.map((u: User) -> u.name)
var adultos = users.filter((u: User) -> u.age >= 18)
var soma = nums.reduce((a: Int, b: Int) -> a + b, 0)

// No manual workaround for List.get
var x = listOf(1,2,3).get(1)   // 2
```

## Record pattern destructuring (0.5.0-beta)

```kof
record Point(Int x, Int y)
var p = Point(10, 20)
switch (p) {
    case Point(var x, var y):
        println(x + "," + y)
        break
}
```

## Array Processing

```kof
var items = new Int[5]
for (var i = 0; i < items.length; i++) {
    items[i] = i * 2
}
for (var n in items) {
    println(n)   // for-in also works for arrays
}
```

## String Processing

```kof
var s = "Hello World"
println(s.length)           // 11
println(s.charAt(0))        // H (the character)
println(s.substring(0, 5))  // "Hello"
println(s.contains("World")) // true
println(s.startsWith("Hello")) // true
println(s.endsWith("World"))   // true
var t: String? = null
if (t != null) println(t.length)
```

## Inheritance + Interface

```kof
interface Serializable {
    serialize(): String
}
class Entity implements Serializable {
    String id
    public constructor(String id) {
        this.id = id
    }
    public serialize(): String {
        return "{\"id\": \"" + id + "\"}"
    }
}
```

## KofScript global (0.5.0-beta)

```kof
var x = 5
val prefix: String = "ola"
println(prefix + " " + x)   // KofScript (.ks) → KofScriptGlobals
```

## KofC — native-only C subset

```c
int counter;
void inc() { counter = counter + 1; }
int main() { inc(); return counter; }
```
