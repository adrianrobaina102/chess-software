# 📐 Diagramas de Clases y Arquitectura Hexagonal — Chess Software

Este directorio contiene los diagramas de clases UML correspondientes al sistema de **Ajedrez (Chess Software)**, modelados siguiendo los principios de la **Arquitectura Hexagonal (Puertos y Adaptadores)**, Inversión de Dependencias (**Pure DI**), **Domain-Driven Design (DDD)** y principios **SOLID**.

---

## 1. Módulo `backend/game` (Núcleo de Ajedrez, Casos de Uso y Adaptadores)

Diagrama de clases integral del módulo del backend encargado del modelado puro del ajedrez, orquestación mediante casos de uso, abstracción de puertos de entrada/salida y adaptadores técnicos (HTTP Javalin, FEN, UCI y Algebraico).

![Diagrama de Clases - Modelo de Dominio](game/chess-game-model-diagram.jpg)

![Diagrama de Clases - Reglas y Bots](game/chess-game-rules-bots-diagram.jpg)

![Diagrama de Clases - Operaciones de Tablero y Puertos](game/chess-game-operations-diagram.jpg)

![Diagrama de Clases - Persistencia, Bots y WebSockets](game/chess-game-persistence-diagram.jpg)

### Puntos Clave de Diseño:

### A. Core de Dominio Inmutable (`architecture.model` y `architecture.domain`)
- **Entidades y Modelos:**
  - `Board`, `BoardBuilder` y `StandardBoardSetup`: Tablero inmutable (`Map<Square, Piece>`), construcción fluida y configuración inicial estándar desacoplada.
  - `Square`, `Move`, `Piece`, `Color`, `File`, `Rank`: Coordenadas, movimientos y enumerados tipados del tablero 8x8.
  - `State`, `CastlingRight`, `GamePosition`, `GameStatus`, `FamousGame`, `BotDifficulty`: Estado completo de partida, derechos de enroque, evaluación y catálogo.
- **Dominio (`architecture.domain`):** `PseudoLegalMoveValidator`, `PawnMoveFilter`, `ChessMoveValidator`, `CheckDetector`, `GameStatusEvaluator`, `rules/` y `bot/` (5 niveles de dificultad).

### B. Casos de Uso y Orquestación (`architecture.operations`)
- **Contrato genérico:** `Operation<I, O>` desacopla la firma de ejecución (`execute(input): O`).
- **`operations/board/`:** `GetInitialBoardOperation`, `MovePieceOperation`, `GetAvailableMovesOperation`, `GetGameStatusOperation`.
- **`operations/game/`:** `CreateGameOperation`, `GetGameOperation`, `PlayMoveOperation`, `PlayBotMoveOperation`, `GetFamousGamesOperation` y `GameEvaluator`.

### C. Puertos Segregados (ISP — `architecture.ports`)
- **Puertos de Entrada (`ports.in`):** `BoardDeserializer`, `GamePositionDeserializer`, `MoveDeserializer`, `PositionDeserializer`, `StateDeserializer`, `ChessBot`.
- **Puertos de Salida (`ports.out`):** `BoardSerializer`, `GamePositionSerializer`, `MoveSerializer`, `PositionSerializer`, `StateSerializer`, `GameStore`, `FamousGamesProvider`, `GameObservable`, `GameObserver`.

### D. Adaptadores de Infraestructura (`infrastructure.adapters`)
- **Adaptadores de Entrada (`adapters.in`):** `rest/` (9 `EndPoint`s Javalin) y `deserializers/` (`Fen*Deserializer`, `UciMoveDeserializer`, `AlgebraicPositionDeserializer`).
- **Adaptadores de Salida (`adapters.out`):** `persistence/` (`SqlGameStore`, `SqliteDialect`, `FileGameStore`, `JsonFamousGamesProvider`), `serializers/` (`Fen*Serializer`, `UciMoveSerializer`, `AlgebraicPositionSerializer`) y `ws/` (`GameWebSocketNotifier`, `GameEventPayloadSerializer`).

### E. Inversión de Dependencias (Pure DI — `infrastructure.service`)
- Ninguna clase de negocio o adaptador crea instancias acopladas de sus colaboradores.
- `GameAdapters`, `GameWiring` y `GameEndpoints` ensamblan el grafo de dependencias y rutas Javalin, dejando `Main.java` como punto de entrada mínimo.

---

## 2. Módulo `backend/player-service` (Perfiles de Jugador y Estadísticas)

```mermaid
classDiagram
    class Player {
        <<record>>
        +String idPlayer
        +String idUser
        +String nickname
        +Stats stats
        +withOutcome(MatchOutcome outcome) Player
    }

    class Stats {
        <<record>>
        +int wins
        +int draws
        +int losses
        +empty()$ Stats
        +apply(MatchOutcome outcome) Stats
    }

    class MatchOutcome {
        <<enumeration>>
        WIN
        DRAW
        LOSS
    }

    class CreatePlayerInput {
        <<record>>
        +String idUser
        +String nickname
    }

    class UpdateStatsInput {
        <<record>>
        +String idPlayer
        +MatchOutcome outcome
    }

    class PlayerStore {
        <<interface>>
        +save(Player player) void
        +findById(String idPlayer) Optional~Player~
        +findByUserId(String idUser) Optional~Player~
    }

    class Operation~I, O~ {
        <<interface>>
        +execute(I input) O
    }

    class CreatePlayerOperation {
        +execute(CreatePlayerInput input) Output~Player~
    }

    class GetPlayerOperation {
        +execute(String id) Output~Player~
    }

    class UpdatePlayerStatsOperation {
        +execute(UpdateStatsInput input) Output~Player~
    }

    class SqlPlayerStore {
        +save(Player player) void
        +findById(String idPlayer) Optional~Player~
        +findByUserId(String idUser) Optional~Player~
    }

    class CreatePlayerEndPoint
    class GetPlayerEndPoint
    class UpdatePlayerStatsEndPoint

    Player --> Stats : stats
    Player ..> MatchOutcome : withOutcome
    Stats ..> MatchOutcome : apply
    UpdateStatsInput --> MatchOutcome : outcome

    CreatePlayerOperation ..|> Operation
    GetPlayerOperation ..|> Operation
    UpdatePlayerStatsOperation ..|> Operation

    CreatePlayerOperation --> PlayerStore
    GetPlayerOperation --> PlayerStore
    UpdatePlayerStatsOperation --> PlayerStore
    SqlPlayerStore ..|> PlayerStore

    CreatePlayerEndPoint --> CreatePlayerOperation
    GetPlayerEndPoint --> GetPlayerOperation
    UpdatePlayerStatsEndPoint --> UpdatePlayerStatsOperation
```

![Diagrama de Clases - Player Service](player-service/chess-player-class-diagram.jpg)

---

## 3. Módulo `backend/auth-service` (Autenticación y Tokens HMAC)

Diagrama de clases del servicio de autenticación (`RegisterUserOperation`, `AuthenticateUserOperation`, `Sha256PasswordHasher`, `HmacTokenProvider`, `HmacSigner`, `SqlUserStore`, `SqlUserMapper` y endpoints REST):

![Diagrama de Clases - Auth Service](auth-service/chess-auth-class-diagram.jpg)

---

## 4. Módulo `backend/match-service` (Salas, Relojes, Tablas e Historial)

Diagrama de clases del servicio de salas y emparejamiento (`CreateMatchOperation`, `JoinMatchOperation`, `TickMatchClockOperation`, `OfferDrawOperation`, `RespondDrawOperation`, `FinishMatchOperation`, `MatchWebSocketNotifier`, `SqlMatchStore`, `SqlMatchMapper` y clientes HTTP hacia `game` y `player-service`):

![Diagrama de Clases - Match Service (Core y Persistencia)](match-service/chess-match-core-diagram.jpg)

![Diagrama de Clases - Match Service (Tiempo Real, Tablas y Endpoints)](match-service/chess-match-realtime-diagram.jpg)
