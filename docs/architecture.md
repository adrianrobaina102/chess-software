# Arquitectura y Flujos del Sistema — Chess Software

Este documento describe de forma visual e inmediata cómo fluyen las acciones en el sistema, separando cada ciclo en su propio diagrama para que sea rápido y fácil de entender.

---

## 1. Flujo 1: Carga y Renderizado del Tablero Inicial

Muestra cómo el navegador solicita el estado inicial del ajedrez y el backend lo construye desde el dominio puro.

```text
[ Pantalla del Tablero (Navegador: http://localhost:7070) ]
       │
       ▼ (Al cargar la vista de tablero)
[ ChessApiClient.getInitialBoard() ]
       │
       ▼ (fetch GET /api/board/initial)
[ Javalin Router (GameEndpoints: puerto 7070) ]
       │
       ▼
[ GetInitialBoardEndPoint.execute() ]
       │
       ▼ (Llamada limpia sin parámetros)
[ GetInitialBoardOperation.execute() ]
       │
       ├──> [ Board.initial() + State.init() ] ──> Posición inicial (Dominio)
       │
       ▼ (Pasa GamePosition al puerto)
[ FenGamePositionSerializer.serialize(position) ] ──> "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
       │
       ▼
[ context.result(fen) ] ──────────────────> Respuesta HTTP 200 (text/plain)
       │
       ▼
[ app.js: parseFenToMatrix() ] ───────────> Genera matriz 8x8 y dibuja piezas ♔ ♕ ♖ en el DOM
```

---

## 2. Flujo 2: Ejecución de un Movimiento de Pieza

Muestra el ciclo completo desde que el usuario hace clic en dos casillas hasta que el backend valida y devuelve el nuevo estado.

```text
[ Interacción del Usuario en el Tablero ]
       │
       ├─ Clic 1: Casilla origen (ej: 'e2' con peón ♙) ──> Resalta casilla seleccionada
       └─ Clic 2: Casilla destino (ej: 'e4')          ──> Forma movimiento UCI: "e2e4"
       │
       ▼
[ ChessGameClient.makeMove("e2", "e4") ]
       │
       ▼ (fetch GET /api/board/move?board={fen}&move=e2e4)
[ Javalin Router (GameEndpoints: puerto 7070) ]
       │
       ▼
[ MovePieceEndPoint.execute() ]
       │
       ├──> Extrae queryParam("board")  (String FEN)
       ├──> Extrae queryParam("move")   (String UCI)
       │
       ▼ (Encapsula en Command inmutable)
[ MovePieceOperation.Input(board, move) ]
       │
       ▼
[ MovePieceOperation.execute(input) ] ── (Tubería de transformación limpia: process)
       │
       ├──> [ FenGamePositionDeserializer ] ──> Convierte FEN a GamePosition (Dominio)
       ├──> [ UciMoveDeserializer ]          ──> Convierte "e2e4" a Move (from: e2, to: e4)
       │
       ▼
[ MoveValidator + GamePosition.move(move) ] ──> Produce nuevo GamePosition inmutable
       │
       ▼
[ FenGamePositionSerializer.serialize(next) ] ──> Convierte a FEN completo (6 campos)
       │
       ▼
[ context.result(newFen) ] ────────────> Respuesta HTTP 200 con el nuevo FEN
       │
       ▼
[ app.js: actualiza currentFen ] ──────> Re-renderiza el tablero: el peón blanco aparece en e4
```

---

## 3. Mapa de Componentes: ¿Dónde vive cada pieza?

Para ubicar cualquier archivo en 2 segundos según la Arquitectura Hexagonal:

```text
backend/game/src/main/java/software/ulpgc/chess/
│
├── architecture/                        <-- EL CORE (Negocio puro, no sabe qué es Javalin ni HTML)
│   ├── domain/                          <-- Reglas puras (MoveValidator, CheckDetector, GameStatusEvaluator, bot/, rules/)
│   │
│   ├── operations/                      <-- Casos de Uso (Operation<I, O>, board/, game/)
│   │
│   ├── model/                           <-- Entidades inmutables: Board, BoardBuilder, StandardBoardSetup, Move, Square, State, GamePosition...
│   │
│   └── ports/                           <-- Contratos de interfaz (ISP):
│       ├── in/                          <-- Entrada: Deserializers y ChessBot
│       └── out/                         <-- Salida: Serializers, GameStore, FamousGamesProvider, GameObservable/Observer
│
├── infrastructure/                      <-- EL EXTERIOR (Traducción, persistencia y librerías)
│   ├── adapters/                        <-- Implementaciones concretas:
│   │   ├── in/                          <-- rest/ (Javalin EndPoints) y deserializers/ (FEN, UCI, Algebraic)
│   │   └── out/                         <-- persistence/ (SqlGameStore, FileGameStore, JsonFamousGamesProvider), serializers/, ws/
│   └── service/                         <-- Pure DI y arranque (GameAdapters, GameWiring, GameEndpoints, WebService, ConsulRegistrar)
│
└── Main.java                            <-- Punto de entrada mínimo
```

---

## 4. Diagrama de Clases UML del Backend

Para consultar el modelado exhaustivo de clases, atributos, métodos, relaciones y puertos, ver [docs/diagrams/README.md](diagrams/README.md).

![Diagrama de Clases - Modelo de Dominio](diagrams/game/chess-game-model-diagram.jpg)

![Diagrama de Clases - Reglas y Bots](diagrams/game/chess-game-rules-bots-diagram.jpg)

![Diagrama de Clases - Operaciones y Puertos](diagrams/game/chess-game-operations-diagram.jpg)

![Diagrama de Clases - Persistencia y WebSockets](diagrams/game/chess-game-persistence-diagram.jpg)


