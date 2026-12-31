[English](grammar.md) | [Português](grammar.pt_BR.md)

# Gramática Formal do Kof

**Status:** Stable (a forma) · **Evidência:** `Parser.java` (1975 linhas)

## Formalismo e justificativa

O parser do Kof é **recursive descent com precedence-climbing para expressões
binárias** (ExpressionParser.parseBinary), **hand-written**, com lookahead
arbitrário sobre a lista de tokens (`check`/`checkNext`/varreduras em
`looksLike*`). **Não** é LL(1) estrito, **não** é PEG, **não** é gerado por
ferramenta (não há arquivo `.g4`/`.y`/`.ebnf`).

Por isso a gramática abaixo é apresentada em **EBNF** como *descrição
extrativa* do parser real — não como a especificação que o parser segue. Onde
o parser usa heurística de lookahead (ex.: `looksLikeLambdaParams`), a
gramática marca a construção como **ambígua resolvida por lookahead** e o
comportamento exato é **Implementation-defined**.

Convenção EBNF usada:

`text
=           definição          { x }   zero ou mais
,           concatenação       [ x ]   opcional
( x | y )   alternativa        "x"     terminal literal
(* ... *)   comentário
`

`text
Código-fonte ──Lexer──▶ Tokens ──Parser──▶ AST ──Desugar──▶ AST ──Analyze──▶ AST anotada (maps laterais)
`

A **gramática léxica** está em [lexical-structure.md](lexical-structure.md).
Aqui está a **gramática sintática** e a **AST** resultante.

---

## 1. Unidade de compilação

`ebnf
compilation-unit = [ package-declaration ] , { import-declaration } ,
                   { top-level-declaration } ;

package-declaration = "package" , qualified-identifier , [ ";" ] ;        (* `Parser.parsePackage` *)
import-declaration  = "import" , ( "*" | import-path ) , [ ";" ] ;       (* `Parser.parseImports` *)
import-path         = identifier , { "." , identifier } , [ ".*" ] ;

top-level-declaration =
      annotation-list , type-declaration
    | annotation-list , function-declaration
    | test-declaration
    | application-declaration
    | extern-declaration
    | foreign-module-declaration
    | type-declaration
    | function-declaration ;
`

**Somente** declarações de tipo, de função, blocos `test`/`application` e `extern` podem aparecer no topo. `val`/`var`
no topo → `PARSE007` (*probe*). Não há `let` (SG-001).

> **Resolução da pergunta "o parser produz diretamente a AST?":** **não.** O
> parser produz uma AST *crua*; o driver aplica **desugaring** sobre ela antes
> da análise (`CompilerDriver.java`, chamadas a `CompilerDesugar.desugarTests`/`desugarApplication`): `desugarTests` (blocos `test` →
> harness) e `desugarApplication` (blocos `application { onStart/onShutdown }`
> → funções sintetizadas que envolvem o `main`). Ver
> [../compiler-architecture.md](../architecture/compiler-architecture.md).

---

## 2. Declarações de tipo

`ebnf
type-declaration =
      class-declaration | interface-declaration | record-declaration
    | enum-declaration  | entity-declaration ;

modifiers = { "public" | "private" | "protected" | "static" | "final"
            | "abstract" | "transient" | "volatile" | "synchronized"
            | "native" | "default" | "override" } ;                 (* `TypeDeclarations.parseModifiers` *)

class-declaration = modifiers , "class" , identifier , [ type-parameters ] ,
                    [ "extends" , type-ref ] , [ implements-clause ] ,
                    ( class-body | record-header , class-body ) ;   (* `TypeDeclarations.parseClassDeclaration` *)
`

> `class X(...)` **com parênteses** é parseado como **record** (corpo via
> `parseRecordBody`, TypeDeclarations.parseRecordDeclaration) — não como classe com primary
> constructor. É o comportamento documentado em `AGENTS.md`.

`ebnf
class-body = "{" , { class-member } , "}" ;
class-member = annotation-list , modifiers , ( constructor-declaration
             | method-declaration | field-declaration | type-declaration ) ;

interface-declaration = modifiers , "interface" , identifier ,
                        [ "extends" , type-ref , { "," , type-ref } ] ,
                        "{" , { class-member } , "}" ;              (* `TypeDeclarations.parseInterfaceDeclaration` *)
`

**Interfaces não aceitam type-parameters** (`interface F<T>` → `PARSE007`,
*probe*).

`ebnf
record-declaration = modifiers , "record" , identifier , [ type-parameters ] ,
                     [ "extends" , type-ref ] , record-header ,
                     [ implements-clause ] , [ record-body ] ;      (* `TypeDeclarations.parseRecordDeclaration` *)
record-header      = "(" , [ record-component , { "," , record-component } ] , ")" ;
record-component   = annotation-list , modifiers , type-ref , identifier ,
                     [ "=" , expression ] ;                         (* `ClassMemberParser.parseField` *)
record-body        = "{" , { class-member } , "}" ;

enum-declaration = modifiers , "enum" , identifier ,
                   "{" , [ identifier , { "," , identifier } ] , "}" ;  (* `TypeDeclarations.parseEnumDeclaration` *)
`

**Enums são apenas constantes** — sem corpo, sem métodos, sem construtores, sem
campos (`enum E { A String f(){…} }` → `PARSE032`, *probe*); cláusula antes do
`{` (`enum Cor extends Tudo { A, B }`) é um único `PARSE034` (§687). Em runtime o
valor de um enum **é** o nome (`String`) — ver [classes.md](classes.md).

`ebnf
entity-declaration = modifiers , "entity" , identifier ,
                     "{" , { entity-field } , "}" ;                 (* `TypeDeclarations.parseEntityDeclaration` *)
entity-field       = identifier , ":" , type-ref , { "generated" | "unique" } ;
`

---

## 3. Funções e métodos

`ebnf
function-declaration = annotation-list , modifiers ,
                       [ type-ref ] , identifier , [ type-parameters ] ,
                       "(" , [ parameter-list ] , ")" ,
                       [ ":" , type-ref ] ,                          (* retorno sufixado *)
                       function-body ;                               (* Parser.java *)

function-body = block | "=" , expression , [ ";" ] | ";" ;          (* corpo: bloco, expressão, ou abstrato *)

method-declaration = [ type-ref ] , identifier , "(" , [ parameter-list ] , ")" ,
                     [ ":" , type-ref ] , [ throws-clause ] , function-body ;
constructor-declaration = [ "constructor" ] , "(" , [ parameter-list ] , ")" ,
                          [ throws-clause ] , block ;                (* `ClassMemberParser.parseConstructor` *)

parameter-list = parameter , { "," , parameter } ;
parameter      = annotation-list , modifiers ,
                 ( type-ref , identifier | identifier , ":" , type-ref ) ,
                 [ "=" , expression ] ;                              (* `ClassMemberParser.parseField` *)
throws-clause  = "throw" , type-ref , { "," , type-ref } ;           (* `TypeParser.parseThrows` *)
type-parameters = "<" , identifier , { "," , identifier } , ">" ;    (* `TypeParser.parseTypeParameters` *)

extern-declaration = "extern" , [ string-literal ] , identifier ,
                     [ type-parameters ] , "(" , [ parameter-list ] , ")" ,
                     [ ":" , type-ref ] , [ ";" ] ;                  (* `Parser.parseExternDeclaration` *)
(* sem corpo: o binding é por target no runtime (JVM liga qualquer assinatura
   escalar desde R3 18/09; o runner host JS tambem liga escalares (3.6.F2/F3,
   18/09). FFI001 = não-escalar JVM/native; FFI002 = não-escalar JS; browser =
   erro de runtime R7). A
   gramática ACEITA qualquer aridade; CompilerPipeline.isExternBound rejeita
   não-escalares em tempo de compilação. *)

foreign-module-declaration =
      "foreign" , "module" , identifier , "{" ,
      { module-header | extern-declaration } , "}" ;          (* `Parser.parseForeignModule` *)
module-header = ( "library" , string-literal
                | "abi" , identifier
                | "ownership" , identifier ) , [ ";" ] ;
(* Ecossistema de connectors `D-CONNECTORS` (plano §9.16 fatia A): açúcar sobre
   a via FFI EXISTENTE — desdobra em declarações `extern` normais que herdam a
   `library` do módulo (nenhum motor de ABI novo, regra 54). `library` é
   obrigatória (senão PARSE097); `ownership` é validado contra o vocabulário do
   Core `owned|borrowed|shared|opaque|immutable|mutable` (senão PARSE099).
   `foreign` e `module` são contextuais — seguem identificadores fora deste
   cabeçalho. *)
`

As **três formas de retorno** são válidas e equivalentes:

`kof
String a() { … }      // tipo antes do nome
b(): String { … }     // tipo depois dos parênteses (forma anotada)
c() { … }             // sem tipo → void (default)
`

**Não existe keyword de declaração de função** (SG-001 resolvido 06/09):
`fn`/`fun`/`func` como prefixo são rejeitados com `PARSE085`. Em **qualquer
posição de nome** (função, variável, parâmetro, método, campo, classe, record,
enum) também são rejeitados com `PARSE085` — o `ParseContext.expectId` emite o
diagnóstico canônico (#330, medido 17/09). Nunca são identificadores válidos.
Parâmetros aceitam **default values**
(`parameter = expression`), que geram overloads sintéticos por aridade no
lowering.

---

## 4. Tipos (referência sintática)

`ebnf
type-ref = "void"
         | function-type
         | primitive-type
         | qualified-name , [ generic-args ] , { "[]" } , { "?" } ;

primitive-type = "bool" | "byte" | "short" | "int" | "long"
               | "float" | "double" | "char" | "string" ;           (* `TypeParser (primitivos)` *)
qualified-name = identifier , { "." , identifier } ;
generic-args   = "<" , type-ref , { "," , type-ref } , ">" ;        (* `TypeParser (generic args)` *)
function-type  = "(" , [ type-ref , { "," , type-ref } ] , ")" , "->" , type-ref ;  (* `TypeParser.parseFunctionTypeRef` *)
`

O parser captura o tipo como **string bruta** (`parseTypeRef` devolve
`String`), não como estrutura. A resolução para `Type` acontece na análise
semântica. Sufixos `[]` (array) e `?` (nullable) são **anexados à string**
(`Int[]?` é válido). Genéricos aninhados (`Map<String, List<Int>>`) são
consumidos por contagem de profundidade com split de `>>`/`>>>`
(`splitShiftRight`).

> **`?` é sufixo de tipo, não operador de expressão.** `Int?` é nullable;
> `x?y` não é sintaxe.

---

## 5. Expressões

`ebnf
expression = switch-expression | assignment ;                       (* `ExpressionParser.parseExpression` *)

assignment = binary , [ assign-op , assignment ] ;                  (* right-assoc, `ExpressionParser.parseAssignment` *)
assign-op  = "=" | "+=" | "-=" | "*=" | "/=" | "%="
           | "&=" | "|=" | "^=" | "<<=" | ">>=" | ">>>=" ;

binary     = unary , { binary-op , unary } ;                        (* precedence climbing, `ExpressionParser.parseBinary` *)
binary-op  = "||" | "&&" | "|" | "^" | "&"
           | "==" | "!=" | "<" | "<=" | ">" | ">="
           | "instanceof" | "as"
           | "<<" | ">>" | ">>>"
           | "+" | "-" | "*" | "/" | "%"
           | "?:" ;                                                 (* elvis, right-assoc, `ExpressionElvisLowerer` *)

unary      = ( "spawn" | "await" | "!" | "-" | "++" | "--" ) , unary
           | postfix ;                                              (* `ExpressionParser.parseUnary` *)

postfix    = primary , { postfix-op } ;                             (* `ExpressionParser.parsePostfix` *)
postfix-op = "." , identifier , [ call-args | trailing-lambda ]
           | "[" , expression , "]"
           | call-args , [ trailing-lambda ]
           | "<" , generic-args , ">" , call-args , [ trailing-lambda ]   (* generic call *)
           | "++" | "--" ;

primary    = literal | "this" | "super" | identifier
           | new-expression
           | "(" , lambda-params , ")" , "->" , lambda-body         (* lambda *)
           | "(" , expression , ")"                                 (* parêntese *)
           | "if" , "(" , expression , ")" , expression , "else" , expression   (* if-expr *)
           | "{" , lambda-body , "}" ;                              (* lambda sem params *)

new-expression = "new" , type-ref , [ generic-args ] ,
                 ( "[" , expression , "]" | call-args ) ;           (* `ExpressionParser.parsePostfix` *)

lambda-params = [ lambda-param , { "," , lambda-param } ] ;
lambda-param  = identifier , [ ":" , type-ref ] ;                   (* `LambdaParser` *)
lambda-body   = block | expression , [ ";" ] ;                      (* `LambdaParser` *)
`

### 5.1 Precedência e associatividade (exata — ExpressionParser (precedence table))

Maior precedência no topo. **Todos os binários são left-associativos**
(`parseBinary(prec+1)`), exceto `?:` (right-associativo, D-ELVIS); atribuição é
**right-associativa** e fica abaixo de todo binário.

| Prec | Operadores | Assoc |
|---|---|---|
| 8 | `* / %` | left |
| 7 | `+ -` | left |
| 6 | `<< >> >>>` | left |
| 5 | `== != < <= > >= instanceof as` | left |
| 4 | `&` | left |
| 3 | `\| ^` | left |
| 2 | `&&` | left (short-circuit) |
| 1 | `\|\|` | left (short-circuit) |
| 0 | `?:` (elvis) | **right** (short-circuit no ramo null) |
| — | `= +=` … (atribuição, não é binário) | **right** |

> `instanceof` e `as` têm a **mesma** precedência (5) e são left-assoc no
> parser, mas o lowering **interrompe o encadeamento** neles (bug 13,
> `ExpressionLowerer.java:174-176`): `(x as Int) + 1` não é `x as (Int + 1)`.
> O comportamento de encadeamento puro (`a as B as C`) é **Unspecified**.

> **#1095 — `as` vs. aritmética/shift (aviso PARSE100).** Como `as` está na
> precedência 5, *abaixo* de `+ -` (7), `* / %` (8) e `<< >> >>>` (6),
> `now - h as Long * 3600000L` parseia como `((now - h) as Long) * 3600000L` — o
> cast pega a **expressão inteira** à esquerda. Quem vem de Java (cast unário) ou
> Kotlin (`as` acima da multiplicação) lê o oposto, então o parser emite um aviso
> **`PARSE100`** não-fatal quando o operando esquerdo do `as` é uma expressão não
> parentetizada com um operador mais forte, pedindo para parentetizar o operando
> pretendido: `(now - h) as Long * …` ou `now - (h as Long) * …`. A precedência em
> si é congelada; o aviso existe para que um número errado nunca seja silencioso.

### 5.2 Short-circuit

`&&` e `||` são avaliados com short-circuit em **todos os targets** — JVM/Native
por labels, JS pelos operadores nativos (SG-006 ✅ CORRIGIDO 09/09).

### 5.3 Operadores que NÃO existem (SG-002, verificado por probe)

`~` (bitwise NOT), `??` (null-coalesce), `..` (range), `in`
(membership em expressão), `=>`, `::`, `|>`, `...`. Todos produzem erro de
parse. Para membership use `setOf(…).contains(x)` (idiom da linguagem).
O operador elvis `?:` EXISTE desde D-ELVIS (#1108) — ver a tabela de
precedência acima e `ExpressionElvisLowerer`.

---

## 6. Statements

`ebnf
statement = block | return-stmt | if-stmt | while-stmt | do-while-stmt
          | for-stmt | throw-stmt | spawn-stmt | lock-stmt | assert-stmt | try-stmt
          | switch-stmt | break-stmt | continue-stmt | var-decl | expr-stmt ;

block       = "{" , { statement } , "}" ;                           (* `StatementParser.parseBlock` *)
return-stmt = "return" , [ expression ] , [ ";" ] ;                 (* `StatementParser.parseReturn` *)
if-stmt     = "if" , "(" , expression , ")" , statement , [ "else" , statement ] ;
while-stmt  = "while" , "(" , expression , ")" , statement ;
do-while    = "do" , statement , "while" , "(" , expression , ")" , [ ";" ] ;
for-stmt    = "for" , "(" , ( for-init | for-in ) , ")" , statement ;
for-in      = ( "var" | "val" ) , identifier , "in" , expression ;  (* "in" é contextual *)
for-init    = [ statement ] , [ expression ] , ";" , [ expression ] ;
throw-stmt  = "throw" , expression , [ ";" ] ;
spawn-stmt  = "spawn" , expression , [ ";" ] ;
lock-stmt   = "lock" , "(" , expression , ")" , block ;     (* "lock" é contextual: `LockParser`, G240 *)
assert-stmt = "assert" , "(" , expression , [ "," , string-literal ] , ")" , [ ";" ] ;
try-stmt    = "try" , block , { catch-clause } , [ "finally" , block ] ;
catch-clause = "catch" , "(" , type-ref , identifier , ")" , block ;
break-stmt  = "break" , [ ";" ] ;                                   (* sem label *)
continue-stmt = "continue" , [ ";" ] ;                              (* sem label *)
var-decl    = ( "var" | "val" | type-ref ) , identifier ,
              [ ":" , type-ref ] , [ "=" , expression ] , [ ";" ] ; (* `StatementParser.parseVarDecl` *)
expr-stmt   = expression , [ ";" ] ;
`

### 6.1 Switch — duas formas

`ebnf
switch-stmt = "switch" , "(" , expression , ")" , "{" , { case-stmt } ,
              [ default-stmt ] , "}" ;                              (* `StatementParser.parseSwitchStatement` *)
case-stmt   = "case" , ( pattern | expression ) , ":" , { statement } ;
default-stmt = "default" , ":" , { statement } ;

switch-expression = "switch" , "(" , expression , ")" , "{" , { case-expr } ,
                    [ default-expr ] , "}" ;                        (* `ExpressionParser.parseSwitchExpression` *)
case-expr   = "case" , ( pattern | expression ) , "->" , expression ;
default-expr = "default" , "->" , expression ;

pattern = type-name , identifier                          (* binding:  case String s *)
        | type-name , "(" , { ( "var" | "val" )? , identifier } , ")" ;  (* destructuring: case Point(var x, var y) *)
`

- **Statement** usa `:`; **expressão** usa `->`. A forma expressão exige
  `default` (ou enum exaustivo) — `SEM032`.
- **Não há fallthrough**: cada case do statement salta para o fim
  (`SwitchStmtLowerer.java:174`) — *probe*: `case 1: println("a") case 2:
  println("b")` com valor 1 imprime só `a`.
- **Não há `break` obrigatório** no statement, mas `break`/`continue` são
  válidos (e necessários em loops aninhados).
- **Não há labeled break/continue** (`L: for …` → `PARSE041`, *probe*).

---

## 7. Annotations

`ebnf
annotation-list = { annotation } ;
annotation      = "@" , ( identifier | qualified-name ) ,
                  [ "(" , annotation-value , { "," , annotation-value } , ")" ] ;
annotation-value = ( identifier , "=" )? ,
                   ( literal | array-literal | type-ref , ".class" | enum-ref ) ;
array-literal   = "{" , [ literal , { "," , literal } ] , "}" ;
`

Annotations são **metadados de interop** (emitidas no bytecode JVM como
`RuntimeVisibleAnnotations`); valores devem ser constantes em compile-time
(`ANNOT001` se não). Não são macros (não existe macro em Kof — SG-003).

---

## 8. Declarações especiais

`ebnf
test-declaration = "test" , string-literal , block ;                (* `Parser.parseTestDeclaration` *)
application-declaration = "application" , "{" ,
                          [ "onStart" , block ] , [ "onShutdown" , block ] , "}" ;  (* `Parser.parseApplicationDeclaration` *)
`

`test` e `application` são **identificadores contextuais** (reconhecidos por
`peek().value()` em Parser.parse (dispatch)), não keywords. São desugared antes da
análise (item 1).

---

## 9. AST produzida

A AST é um conjunto de **records** numa hierarquia `sealed interface`
(`AstNodes.java`). **Não há AST tipada**: os nós guardam tipos como `String`;
os tipos resolvidos vivem em `IdentityHashMap` laterais do analisador (ver
[type-system.md](type-system.md) §6).

`text
AstNode (sealed) { SourcePosition position() }
├── AnnotationNode, AnnotationPair, CompilationUnitNode
├── FunctionDeclarationNode, TestDeclarationNode, ApplicationDeclarationNode
├── TypeDeclarationNode (sealed)
│   ├── ClassDeclarationNode, EnumDeclarationNode, InterfaceDeclarationNode
│   ├── RecordDeclarationNode, RecordComponentNode
│   └── EntityDeclarationNode, EntityFieldNode
├── MemberNode (sealed): FieldDeclarationNode, MethodDeclarationNode,
│                         ConstructorDeclarationNode, FormalParameterNode
├── ExpressionNode (sealed)
│   ├── IdentifierExpr, PatternExpr, LiteralExpr
│   ├── BinaryExpr, UnaryExpr, AssignmentExpr
│   ├── MethodCallExpr, NewExpr, NewArrayExpr, ArrayAccessExpr, FieldAccessExpr
│   ├── IfExpr, SwitchExpr, SwitchExprCase, LambdaExpr, QueryDslExpr
└── StatementNode (sealed)
    ├── ExpressionStmt, ReturnStmt, BlockStmt, IfStmt, WhileStmt, DoWhileStmt
    ├── ForStmt, ForInStmt, VarDeclStmt, ThrowStmt, SpawnStmt, AssertStmt
    ├── BreakStmt, ContinueStmt, SwitchStmt, SwitchCase, TryStmt, CatchClause
`

`SourcePosition = record(file, line, column, offset, length)`
(`SourcePosition.java`). Literais carregam `LiteralKind` (`ConcreteLiteralKind`:
`INT LONG FLOAT DOUBLE STRING CHAR BOOLEAN NULL`) e valor como `String`.

**Total: 50 nós de AST** (53 records em `AstNodes.java`; 3 não implementam
`AstNode` e são auxiliares de valor: `AnnotationPair`, `AnnotationClassRef`,
`AnnotationEnumRef`). Os demais — incluindo `SwitchExprCase`, `SwitchCase`,
`CatchClause`, `RecordComponentNode`, `EntityFieldNode`, `FormalParameterNode`
— implementam `AstNode` (direta ou via `ExpressionNode`/`StatementNode`/
`MemberNode`/`TypeDeclarationNode`).
