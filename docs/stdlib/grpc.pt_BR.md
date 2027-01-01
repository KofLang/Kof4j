[English](grpc.md) | [Português](grpc.pt_BR.md)

# kof.grpc — gRPC em Kof puro

**Status:** disponível (unary + server streaming, cliente e servidor; alvo JVM
para o transporte, codec/frame/HPACK/ProtoGen puros em todo alvo) ·
**Introduced:** 0.6.7 · **Library:** `libs/grpc/` ·
**Interop:** provado contra o stack gRPC de referência (grpcio 1.85.1) nos
dois lados, cliente e servidor

## O que é

gRPC sem `io.grpc`, sem protobuf-java, sem toolchain de codegen `.proto`: o
protocolo wire implementado em KOF PURO sobre os sockets que o `kof.net` já entrega. Um programa Kof serve e chama gRPC do mesmo jeito que faz HTTP — parte
do ecossistema, zero dependências.

A biblioteca são sete arquivos, cada um uma camada do protocolo:

| Arquivo | Camada | O que faz |
|---|---|---|
| `Proto.kf` | wire format protobuf | varint (32/64 bits) / tag / length-delimited encode + decode; UTF-8; bytes |
| `Frame.kf` | frame de mensagem gRPC | o prefixo de 5 bytes (`compressed-flag`, tamanho big-endian) + o espaço de códigos de status |
| `Hpack.kf` | HPACK | o encoder mínimo (literal, sem Huffman, sem indexação) + o decoder literal |
| `H2.kf` | framing HTTP/2 | o preface, SETTINGS, os frames HEADERS/DATA, o header de 9 bytes |
| `Client.kf` | o cliente | `call` unary + `streamCall` (server streaming) |
| `Server.kf` | o servidor | `serve`/`serveN` h2c sobre `kof.net` (unary + server streaming) |
| `ProtoGen.kf` | gerador de stubs `.proto` | parser do subset proto3 + gerador de fonte Kof (records, encode/decode, paths e chamadas tipadas) |

## Uma chamada unária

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

## Códigos de status

O espaço de códigos do spec (o enum `Status` em `Frame.kf`): `OK`=0 até
`UNAUTHENTICATED`=16. Uma chamada responde `CallResult(status, message, payload)` —
o status é o trailer `grpc-status` do servidor; `payload` é vazio a menos que
o status seja OK. `streamCall` responde `StreamResult(status, message, payloads)`.

## Recusas (nunca um fallback silencioso)

| Código | O que recusa |
|---|---|
| `GRPC001` | um wire type protobuf não suportado no decode (e varints maiores que 64 bits) |
| `GRPC002` | uma mensagem gRPC comprimida (o compressed-flag ligado) — nenhum algoritmo de compressão aqui |
| `GRPC003` | um frame truncado (menos bytes do que o prefixo declara) |
| `GRPC004` | uma string HPACK com Huffman no decoder do cliente Kof ou representação não suportada |
| `GRPC005` | nenhum `grpc-status` dentro do orçamento de leituras (a janela de flow-control não é implementada) |
| `GRPC007` | o servidor RESETOU o stream (o código de erro HTTP/2 é nomeado) |
| `GRPC008` | a resposta não carregou o trailer `grpc-status` |
| `PROTOGEN001` | erro de sintaxe `.proto` (ou `syntax` não-proto3, ou declaração proto3 ausente) |
| `PROTOGEN002` | tipo de campo proto não suportado (`double`/`float`/`fixed*`/`sfixed*`/`sint*`) |
| `PROTOGEN003` | constructo proto não suportado (`enum`, `oneof`, `map`, `optional`, `message` aninhado, client streaming) |
| `PROTOGEN004` | tipo de mensagem desconhecido ou nome/número de campo/mensagem duplicado |
| `WEB009` | `app.grpc` em alvo não-JVM (gap de compile-time: JS/Native/cross) |

## Limites honestos

* **O transporte é JVM (+Script via o interpretador).** As faces de socket do
  `kof.net` bindam JVM e Native; o JS mantém o gap `NET001`. As faces de
  codec/frame/HPACK (`Proto.kf`, `Frame.kf`, `Hpack.kf`) em Kof puro rodam em
  todo alvo.
* **Só h2c em texto claro** (sem transporte TLS ainda). Uma chamada por
  conexão; sem multiplexação ou flow-control além da janela inicial (request
  limitado a 16 MiB, frame a 8 MiB). Mensagens sem compressão (`GRPC002`).
* **O decoder do cliente Kof** lê HPACK literal/sem Huffman mais as entradas
  da tabela estática que o peer de referência emite; uma string Huffman na
  resposta recusa com `GRPC004`. **O decoder do servidor `app.grpc` na JVM** é
  completo para o que um cliente gRPC real envia: tabela estática + dinâmica,
  literal com/sem indexação e strings Huffman RFC 7541; o encoder de resposta
  emite headers literais sem Huffman (aceitos pelo cliente de referência).
* **Subset de codegen `.proto`:** mensagens proto3 com `int32`, `int64`,
  `uint32`, `uint64`, `bool`, `string`, `bytes`, `repeated` (numérico/bool
  packed como default proto3; string/bytes/mensagem um tag cada) e campos de
  mensagem (mesmo schema, nullable no record), mais rpcs unary e
  `returns (stream Resp)`. Statements de arquivo `option`/`import`/`reserved`
  são pulados (sem efeito no wire do Kof gerado); o resto recusa por nome (ver
  `PROTOGEN00x`). Os helpers de chamada gerados usam `grpc.Client` (transporte
  JVM/Script); o codec de mensagens é Kof puro.

## Servidor (B4/#1163)

`libs/grpc/Server.kf` adiciona a face servidor em Kof puro sobre `kof.net`:
`serve(listener, handler)` (laço de accept) / `serveN(listener, handler, count)`
(testes/servidores curtos) onde `handler(path: String, message: Byte[]) -> List<Byte[]>`
devolve as mensagens de resposta — uma para unary, N para server streaming (cada
vira um frame DATA; os trailers fecham o stream com `grpc-status: 0`). Uma
String lançada responde trailers-only `grpc-status: 13` + `grpc-message`
percent-encoded. `grpc.Client.streamCall` lê todas as mensagens do stream
(`StreamResult(status, message, payloads)`); o `call` unary é inalterado.
Prova: `GrpcServerE2ETest` (JVM): unary `value+1`, server streaming duas
mensagens (`v*10`, `v*100`), rota desconhecida → status 13 + mensagem, `done`.

## `app.grpc` — gRPC no `kof.web` (B4/#1163, JVM)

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

Contrato:

* `app.grpc(service, handler)` registra um serviço gRPC h2c no **mesmo
  listener** das rotas HTTP (o handler de conexão detecta o preface HTTP/2
  antes do parser HTTP/1.1; um cliente não-gRPC não é afetado). A string de
  serviço é o nome qualificado (`"demo.Greeter"`, barra inicial opcional) ou o
  path de um método (`"/demo.Greeter/SayHello"`).
* `handler(path, message)` recebe o `:path` completo e o payload da requisição
  já desenquadrado, e devolve `List<Byte[]>` — um elemento para unary, N para
  server streaming (cada vira um frame DATA com o enquadramento gRPC; os
  HEADERS finais carregam `grpc-status: 0`).
* Serviço/método desconhecido → trailers-only `grpc-status: 12` (UNIMPLEMENTED)
  com `unimplemented: <path>`. String lançada → trailers-only `grpc-status: 13`
  (INTERNAL) com a mensagem em `grpc-message` (ASCII imprimível mantido, outros
  bytes percent-encoded).
* JVM primeiro: JS, Native e os alvos cross do Native recusam `app.grpc` em
  compile-time com `WEB009`; Android recusa com `AND002` (sem servidor embutido
  no mobile). Rotas HTTP, middleware, security e `serveDir` continuam
  funcionando no mesmo app.
* Prova: `GrpcWebAppE2ETest` 2/2 (unary no listener `app.grpc`, server
  streaming, serviço desconhecido → 12, String lançada → 13,
  `app.get("/ping")` ainda 200 na mesma porta, recusa JS/Native `WEB009`) e
  `GrpcReferenceServerInteropE2ETest` 1/1 — um cliente Python REAL grpcio
  1.85.1 (wheel extraído) chama um servidor `app.grpc` Kof: echo unary `082a`,
  server streaming `0803,0803`, método desconhecido `UNIMPLEMENTED:unimplemented:
  /probe.Other/Nope`, String lançada `INTERNAL:boom`.

## Geração de stubs `.proto` — `ProtoGen.kf` (B4/#1163)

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
`generateStubs(source) -> String`. O arquivo gerado é Kof comum com
`package <package do proto>` (ou `package generated` quando o proto não tem):

* um **record** por mensagem e `encode<Name>(m) -> Byte[]` /
  `decode<Name>(raw) -> Name` sobre o `Proto.kf` (defaults proto3 omitidos:
  0/0L/false/`""`/bytes vazios/mensagem ausente; repeated numérico/bool emitido
  packed; campos desconhecidos pulados; int32 negativo sign-estende para 10
  bytes via `readVarint64`);
* por serviço: `<svc>Service() -> String` (ex.: `"demo.Greeter"`),
  `<svc><Method>Path() -> String` (ex.: `"/demo.Greeter/SayHello"`) e um helper
  tipado `<svc><Method>Call(Transport, authority, Request) -> CallResult`
  (unary) ou `-> StreamResult` (server streaming) sobre o `grpc.Client`.

Coloque o arquivo gerado onde seu `package` resolve (para `package demo`, um
fonte `demo/Stubs.kf`) e faça `import demo.Stubs`. Prova:
`ProtoGenE2ETest` 2/2 (JVM): paridade de vetor wire (`Ack("ok", 2)` =
`0a026f6b1002`, `Item(7, "x", true, [0a 0b])` =
`0807120178180122020a0b`, round-trip de Order com repeated packed
`int32`/`bool` + repeated `string`/mensagem, campo de mensagem featured
nullable + helpers de path), as quatro recusas nomeadas, e os stubs gerados
dirigindo um servidor `app.grpc` real para unary e server streaming.

## Prova

A interop é provada contra o stack gRPC REAL nos dois lados:
`GrpcInteropE2ETest` inicia um servidor grpcio 1.85.1 de referência e o dirige
com um cliente compilado pela Kof (`status=0`, resposta decodificada); os
vetores de referência do codec vieram do `protoc` real; o bloco HPACK é a
sequência exata de bytes que o par de referência aceitou (a PRIMEIRA tentativa —
encodes HPACK independentes concatenados — foi REJEITADA pelo par com
`Missing :method header`; o encode em uma passada em `Hpack.hpackEncode` é a
correção que o bloco registra). Do lado servidor,
`GrpcReferenceServerInteropE2ETest` dirige um serviço `app.grpc` Kof com o
cliente real grpcio 1.85.1 (unary, server streaming, UNIMPLEMENTED, INTERNAL).
O wheel de referência é procurado em `$KOF_GRPC_PYTHONPATH` (default
`/tmp/grpcpy/ext`); `GrpcInteropE2ETest` procura o venv em `/tmp/grpcvenv` —
ambos pulam com motivo nomeado quando ausentes, nunca verde silencioso.
