[English](grpc.md) | [Português](grpc.pt_BR.md)

# kof.grpc — gRPC in pure Kof

**Status:** available (unary + server streaming, client and server; JVM target
for the transport, codec/frame/HPACK/ProtoGen pure on every target) ·
**Introduced:** 0.6.7 · **Library:** `libs/grpc/` ·
**Interop:** proven against the reference gRPC stack (grpcio 1.85.1) on both
the client side and the server side

## What it is

gRPC without `io.grpc`, without protobuf-java, without a `.proto` codegen
toolchain: the wire protocol implemented in PURE KOF over the sockets
`kof.net` already ships. A Kof program can serve and call gRPC the same way it
does HTTP — part of the ecosystem, zero dependencies.

The library is seven files, each one protocol layer:

| File | Layer | What it does |
|---|---|---|
| `Proto.kf` | protobuf wire format | varint (32/64-bit) / tag / length-delimited encode + decode; UTF-8; bytes |
| `Frame.kf` | gRPC message frame | the 5-byte prefix (`compressed-flag`, big-endian length) + the status code space |
| `Hpack.kf` | HPACK | the minimal encoder (literal, no Huffman, no indexing) + the literal decoder |
| `H2.kf` | HTTP/2 framing | the preface, SETTINGS, HEADERS/DATA frames, the 9-byte header |
| `Client.kf` | the client | unary `call` + `streamCall` (server streaming) |
| `Server.kf` | the server | h2c `serve`/`serveN` over `kof.net` (unary + server streaming) |
| `ProtoGen.kf` | `.proto` stub generator | proto3 subset parser + Kof source generator (records, encode/decode, service paths and typed calls) |

## A unary call

```kof
import grpc.Client
import grpc.Proto

main() {
    var conn = net.connect("127.0.0.1", 50051)
    var t = Transport(conn)
    var sent = probeMessage(41)                 // your protobuf message (Proto.kf builders)
    var res = call(t, "127.0.0.1:50051", "/mypkg.MyService/MyMethod", sent)
    if (res.status == 0) {
        println("answered " + probeValue(res.payload))
    } else {
        println("grpc error " + res.status + ": " + res.message)
    }
    conn.close()
}
```

## Status codes

The spec's code space (`Status` enum in `Frame.kf`): `OK`=0 through
`UNAUTHENTICATED`=16. A call answers `CallResult(status, message, payload)` —
the status is the server's `grpc-status` trailer; `payload` is empty unless
the status is OK. `streamCall` answers `StreamResult(status, message, payloads)`.

## Refusals (never a silent fallback)

| Code | What it refuses |
|---|---|
| `GRPC001` | an unsupported protobuf wire type in decode (and varints longer than 64 bits) |
| `GRPC002` | a compressed gRPC message (the compressed-flag set) — no compression algorithm here |
| `GRPC003` | a truncated frame (fewer bytes than the prefix declares) |
| `GRPC004` | an HPACK Huffman-coded string on the Kof client decoder or an unsupported representation |
| `GRPC005` | no `grpc-status` within the read budget (flow-control window not implemented) |
| `GRPC007` | the server RESET the stream (the HTTP/2 error code is named) |
| `GRPC008` | the response carried no `grpc-status` trailer |
| `PROTOGEN001` | `.proto` syntax error (or a non-proto3 `syntax`, or a missing proto3 declaration) |
| `PROTOGEN002` | unsupported proto field type (`double`/`float`/`fixed*`/`sfixed*`/`sint*`) |
| `PROTOGEN003` | unsupported proto construct (`enum`, `oneof`, `map`, `optional`, nested `message`, client streaming) |
| `PROTOGEN004` | unknown message type or duplicate message/field name/number |
| `WEB009` | `app.grpc` on a non-JVM target (compile-time gap: JS/Native/cross) |

## Honest limits

* **Transport is JVM (+Script via the interpreter).** `kof.net`'s socket faces
  bind JVM and Native; JS keeps its `NET001` gap. The codec/frame/HPACK faces
  (`Proto.kf`, `Frame.kf`, `Hpack.kf`) in pure Kof are usable on every target.
* **Plaintext h2c only** (no TLS transport yet). One call per connection; no
  multiplexing or flow control beyond the initial window (request capped at
  16 MiB, frame at 8 MiB). Messages are uncompressed (`GRPC002`).
* **Kof client decoder** reads literal/no-Huffman HPACK plus the static-table
  entries the reference replying peer emits; a Huffman-coded response string
  refuses with `GRPC004`. **The JVM `app.grpc` server decoder** is complete for
  what a real gRPC client sends: static + dynamic table, literal with/without
  indexing, and RFC 7541 Huffman strings; its response encoder emits literal
  no-Huffman headers (accepted by the reference client).
* **`.proto` codegen subset:** proto3 messages with `int32`, `int64`, `uint32`,
  `uint64`, `bool`, `string`, `bytes`, `repeated` (numeric/bool packed per
  proto3 default, strings/bytes/message one tag each) and message fields
  (same schema, nullable on the record), plus unary and `returns (stream Resp)`
  rpcs. File-level `option`/`import`/`reserved` statements are skipped (no
  wire effect for the generated Kof); everything else refuses by name (see
  `PROTOGEN00x`). Generated client call helpers use `grpc.Client` (JVM/Script
  transport); the message codec itself is pure Kof.

## Server (B4/#1163)

`libs/grpc/Server.kf` adds the server face in pure Kof over `kof.net`:
`serve(listener, handler)` (accept loop) / `serveN(listener, handler, count)`
(tests/short-lived) where `handler(path: String, message: Byte[]) -> List<Byte[]>`
returns the response messages — one for unary, N for server streaming (each
becomes a DATA frame; trailers close the stream with `grpc-status: 0`). A
thrown String answers trailers-only `grpc-status: 13` + percent-encoded
`grpc-message`. `grpc.Client.streamCall` reads all streamed messages
(`StreamResult(status, message, payloads)`); the unary `call` is unchanged.
Proof: `GrpcServerE2ETest` (JVM): unary `value+1`, server streaming two
messages (`v*10`, `v*100`), unknown path → status 13 + message, `done`.

## `app.grpc` — gRPC on `kof.web` (B4/#1163, JVM)

```kof
import grpc.Proto

main() {
    var app = web.app()
    app.get("/health") { return "ok" }
    app.grpc("demo.Greeter", (path: String, msg: Byte[]) -> {
        if (path == "/demo.Greeter/SayHello") {
            var req = decodeHelloRequest(msg)
            return listOf(encodeHelloReply(HelloReply("hi " + req.name, 1)))
        }
        throw "unhandled " + path
    })
    app.listen(50051)
}
```

Contract:

* `app.grpc(service, handler)` registers an h2c gRPC service on the **same
  listener** as the HTTP routes (the connection handler detects the HTTP/2
  preface before the HTTP/1.1 parser; a non-gRPC client is untouched). The
  service string is the fully-qualified service (`"demo.Greeter"`, leading
  slash optional) or a single method path (`"/demo.Greeter/SayHello"`).
* `handler(path, message)` receives the full `:path` and the unframed request
  payload, and returns `List<Byte[]>` — one element for unary, N for server
  streaming (each becomes a gRPC-framed DATA frame; the trailing HEADERS carry
  `grpc-status: 0`).
* Unknown service/method → trailers-only `grpc-status: 12` (UNIMPLEMENTED) with
  `unimplemented: <path>`. A thrown String → trailers-only `grpc-status: 13`
  (INTERNAL) with the message as `grpc-message` (printable ASCII kept, other
  bytes percent-encoded).
* JVM first: JS, Native and the Native cross targets refuse `app.grpc` at
  compile time with `WEB009`; Android refuses with `AND002` (no embedded
  server on mobile). Plain HTTP routes, middleware, security and `serveDir`
  keep working on the same app.
* Proof: `GrpcWebAppE2ETest` 2/2 (unary on the `app.grpc` listener, server
  streaming, unknown service → 12, thrown String → 13, `app.get("/ping")`
  still 200 on the same port, JS/Native refusal `WEB009`) and
  `GrpcReferenceServerInteropE2ETest` 1/1 — a REAL grpcio 1.85.1 Python client
  (extracted wheel) calls a Kof `app.grpc` server: unary echo `082a`, server
  streaming `0803,0803`, unknown method `UNIMPLEMENTED:unimplemented:
  /probe.Other/Nope`, thrown String `INTERNAL:boom`.

## `.proto` stub generation — `ProtoGen.kf` (B4/#1163)

```kof
import grpc.ProtoGen

main() {
    var proto = "syntax = \"proto3\";\npackage demo;\n"
        + "message HelloRequest { string name = 1; }\n"
        + "message HelloReply { string message = 1; int32 count = 2; }\n"
        + "service Greeter {\n"
        + "  rpc SayHello (HelloRequest) returns (HelloReply);\n"
        + "  rpc Feed (HelloRequest) returns (stream HelloReply);\n"
        + "}\n"
    println(generateStubs(proto))
}
```

`parseProto(source) -> ProtoSchema`, `generateKof(schema) -> String`,
`generateStubs(source) -> String`. The generated file is ordinary Kof with
`package <proto package>` (or `package generated` when the proto has none):

* one **record** per message and `encode<Name>(m) -> Byte[]` /
  `decode<Name>(raw) -> Name` over `Proto.kf` (proto3 defaults omitted:
  0/0L/false/`""`/empty bytes/absent message; repeated numeric/bool emitted
  packed; unknown fields skipped; negative int32 sign-extends to 10 bytes via
  `readVarint64`);
* per service: `<svc>Service() -> String` (e.g. `"demo.Greeter"`),
  `<svc><Method>Path() -> String` (e.g. `"/demo.Greeter/SayHello"`), and a
  typed call helper `<svc><Method>Call(Transport, authority, Request) ->
  CallResult` (unary) or `-> StreamResult` (server streaming) over
  `grpc.Client`.

Place the generated file where its `package` resolves (for `package demo`, a
`demo/Stubs.kf` source file) and `import demo.Stubs`. Proof:
`ProtoGenE2ETest` 2/2 (JVM): wire-vector parity (`Ack("ok", 2)` =
`0a026f6b1002`, `Item(7, "x", true, [0a 0b])` =
`0807120178180122020a0b`, Order round-trip with packed repeated
`int32`/`bool` + repeated `string`/message, nullable featured message + path
helpers), the four named refusals, and generated stubs driving a real
`app.grpc` server for unary and server streaming.

## Proof

The interop is proven against the REAL gRPC stack on both sides:
`GrpcInteropE2ETest` starts a reference grpcio 1.85.1 server and drives it
with a Kof-compiled client (`status=0`, answer decoded); the codec's reference
vectors came from the real `protoc`; the HPACK block is the exact byte
sequence the reference peer accepted (the FIRST attempt — independent HPACK
encodes concatenated — was REJECTED by the peer with
`Missing :method header`; the single-pass encode in `Hpack.hpackEncode` is the
fix that block records). On the server side,
`GrpcReferenceServerInteropE2ETest` drives a Kof `app.grpc` service with the
real grpcio 1.85.1 client (unary, server streaming, UNIMPLEMENTED, INTERNAL).
The reference wheel is looked up at `$KOF_GRPC_PYTHONPATH` (default
`/tmp/grpcpy/ext`); `GrpcInteropE2ETest` looks for its venv at
`/tmp/grpcvenv` — both skip with a named reason when absent, never silently
green.
