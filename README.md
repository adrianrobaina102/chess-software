# chess-software

Proyecto de la asignatura Ingeniería del Software 2 (ULPGC). Sistema de salas de ajedrez diseñado bajo arquitectura hexagonal y microservicios, con separación entre cliente (`frontend/`) y servidores (`backend/`).

## 1. Objetivo de la entrega
El propósito de este proyecto es desarrollar un sistema que permita autenticar usuarios, gestionar perfiles y estadísticas, crear salas de ajedrez privadas con reloj y control de color, disputar partidas multijugador en tiempo real o contra bots, y reproducir el historial de jugadas y partidas famosas. El diseño prioriza el desacoplamiento entre la lógica de negocio, la interfaz de usuario, las comunicaciones de red y la persistencia de datos mediante el patrón de Puertos y Adaptadores (Arquitectura Hexagonal).

> Para una explicación gráfica paso a paso de los flujos de ejecución, consulta los diagramas en [`docs/architecture.md`](docs/architecture.md) y [`docs/frontend-cycle.md`](docs/frontend-cycle.md).

## 2. Dependencias y entorno de desarrollo
* **JDK:** OpenJDK 27.
* **Gestor de construcción:** Apache Maven (`pom.xml` autónomo por módulo en `backend/`).
* **Dependencias actuales:**
  * `JUnit 5 (Jupiter)`: Para la ejecución de pruebas unitarias automatizadas (`scope: test`).
  * `AssertJ Core`: Librería de aserciones fluidas para las pruebas unitarias (`scope: test`).
  * `Javalin (6.1.3)`: Framework ligero para el servidor web, API REST HTTP y WebSockets.
  * `Gson`: Serialización y deserialización JSON en los endpoints REST y mensajes WebSocket.
  * `SLF4J Simple`: Implementación de logging para registrar eventos del servidor web.
  * `SQLite JDBC (3.49.1.0)`: Persistencia relacional ligera en `game`, `auth-service`, `player-service` y `match-service`.

## 3. Compilación y ejecución

### Compilación y pruebas por módulo
Cada microservicio en `backend/` es autónomo y puede compilarse y probarse de forma independiente:

```bash
mvn -f backend/game/pom.xml test
mvn -f backend/auth-service/pom.xml test
mvn -f backend/player-service/pom.xml test
mvn -f backend/match-service/pom.xml test
```

### Estructura de microservicios y puertos
* `backend/game` (`7070`): núcleo del tablero, reglas legales del ajedrez, bots, partidas persistentes y partidas famosas.
* `backend/auth-service` (`7071`): registro, login, hash de contraseñas y emisión/verificación de tokens HMAC.
* `backend/player-service` (`7072`): perfiles de jugador y estadísticas (`wins`, `losses`, `draws`).
* `backend/match-service` (`7073`): salas multijugador, unión, reconexión, reloj en tiempo real, ofertas de tablas e historial.
* `backend/load-balancer` (`80`): balanceador **Nginx + Consul** (`docker-compose.yml`).

### Ejecución del Sistema
1. Ejecutar `software.ulpgc.chess.Main` en `game`, `auth-service`, `player-service` y `match-service` (o levantar todo el stack con `docker compose up -d --build` desde `backend/load-balancer/`).
2. Abrir la interfaz web en `http://localhost` (vía Nginx) o `http://localhost:7070`.

## 4. Estructura del proyecto

```text
chess-software/
├── docs/                                       # Documentación técnica, informes y diagramas UML
│   ├── agent.md                                # Reglas y convenciones del proyecto
│   ├── architecture.md                         # Diagramas de flujo y arquitectura hexagonal
│   ├── frontend-cycle.md                       # Diagrama de secuencia del cliente web
│   ├── load-testing.md                         # Pruebas de carga y estrés con Locust
│   ├── quality-report.md                       # Informe de cobertura JaCoCo y SonarCloud
│   ├── roadmap.md                              # Estado del proyecto y tareas de cierre
│   ├── screenshots/                            # Capturas de la interfaz y flujos principales
│   └── diagrams/                               # Diagramas de clases (.jpg) de los 4 servicios
├── frontend/                                   # SPA estática sin dependencias externas
│   ├── index.html                              # Estructura principal, tableros y modales
│   ├── style.css                               # Tema oscuro de torneo y tablero 1:1
│   ├── api.js                                  # Adaptador HTTP/REST hacia los microservicios
│   └── app.js                                  # Controlador de partidas, salas, bot y reloj
└── backend/
    ├── load-balancer/                          # Nginx + Consul + docker-compose.yml
    ├── game/                                   # Microservicio de reglas, tablero, bots y partidas
    │   └── src/main/java/software/ulpgc/chess/
    │       ├── architecture/
    │       │   ├── domain/                     # MoveValidator, CheckDetector, GameStatusEvaluator, bot/, rules/
    │       │   ├── model/                      # GamePosition, FamousGame, GameStatus, board/ (Board, BoardBuilder, StandardBoardSetup...)
    │       │   ├── operations/                 # Operation, board/, game/ (incluido GameEvaluator)
    │       │   └── ports/                      # in/ y out/ (events/, persistence/, serializers/)
    │       ├── infrastructure/
    │       │   ├── adapters/in/                # rest/ (EndPoints Javalin) y deserializers/ (FEN, UCI, algebraico)
    │       │   ├── adapters/out/               # persistence/ (SqlGameStore, FileGameStore, JsonFamousGamesProvider), serializers/, ws/
    │       │   └── service/                    # WebService, ConsulRegistrar, GameAdapters, GameWiring, GameEndpoints
    │       └── Main.java                       # Punto de entrada mínimo
    ├── auth-service/                           # Microservicio de autenticación
    │   └── src/main/java/software/ulpgc/chess/
    │       ├── architecture/                   # model/, operations/, ports/out/
    │       ├── infrastructure/                 # adapters/ (in/rest, out/http, out/persistence + SqlUserMapper, out/security + HmacSigner), service/ (AuthWiring, ConsulRegistrar, WebService)
    │       └── Main.java
    ├── player-service/                         # Microservicio de jugadores y estadísticas
    │   └── src/main/java/software/ulpgc/chess/
    │       ├── architecture/                   # model/, operations/, ports/out/
    │       ├── infrastructure/                 # adapters/ (in/rest, out/persistence + SqlPlayerMapper), service/ (PlayerWiring, ConsulRegistrar, WebService)
    │       └── Main.java
    └── match-service/                          # Microservicio de salas y reloj
        └── src/main/java/software/ulpgc/chess/
            ├── architecture/                   # domain/, model/, operations/ (match/, clock/, draw/), ports/out/
            ├── infrastructure/                 # adapters/ (in/rest, out/http, out/persistence + SqlMatchMapper, out/ws), service/ (MatchWiring, MatchEndpoints, ConsulRegistrar, WebService)
            └── Main.java
```

## 5. Arquitectura de sistemas y API

Cada microservicio expone una API REST con Javalin (y WebSockets donde aplica), registrándose automáticamente en Consul mediante `ConsulRegistrar`:

* **`game` (`7070`):**
  * `GET /`: Entrega la aplicación SPA web (`frontend/`).
  * `POST /api/games`: Crea una partida inicial persistida en `SqlGameStore` (`{ idGame, fen, status }`).
  * `GET /api/games?id={idGame}`: Consulta una partida guardada con su historial de jugadas `moves` (`200` o `404`).
  * `PUT /api/games?id={idGame}&move={uci}`: Valida turno y legalidad, aplica y persiste la jugada (`200`, `400` o `404`).
  * `POST /api/games/bot-move?id={idGame}&difficulty={level}`: Calcula y aplica la jugada del bot (5 niveles).
  * `GET /api/games/famous`: Devuelve el catálogo de partidas famosas desde `famous-games.json`.
  * `GET /api/board/*` (`/initial`, `/move`, `/moves`, `/status`): Endpoints stateless sobre FEN.
  * `WS /ws/games/{id}`: Notificación en tiempo real de cambios de tablero (`GameWebSocketNotifier` + `GameEventPayloadSerializer`).
* **`auth-service` (`7071`):**
  * `POST /api/register` y `POST /api/auth/login`.
* **`player-service` (`7072`):**
  * `POST /api/players`, `GET /api/players?id={id}` y `PUT /api/players/stats?id={id}&outcome={outcome}`.
* **`match-service` (`7073`):**
  * `POST /api/matches`, `POST /api/matches/join`, `GET /api/matches/{code}`, `GET /api/matches/history/{playerId}`, `POST /api/matches/finish`, `POST /api/matches/{id}/tick`, `POST /api/matches/{id}/draw/offer`, `POST /api/matches/{id}/draw/respond`.
  * `WS /ws/matches/{id}`: Sincronización de sala, reloj y ofertas de tablas (`MatchWebSocketNotifier`).

## 6. Arquitectura hexagonal del Backend

> [!NOTE]
> Para una visión visual exhaustiva de todo el diseño, consulta los **[Diagramas de Clases UML en docs/diagrams/](docs/diagrams/README.md)** con el modelado detallado de los 4 servicios.

### Bloque 1: Núcleo de Ajedrez (`backend/game`)
Modela de forma inmutable y sin dependencias externas el tablero (`Board`, `BoardBuilder`), las coordenadas (`Square`, `File`, `Rank`), las piezas (`Piece`) y el estado completo FEN (`GamePosition`, `State`, `CastlingRight`, `GameStatus`).

![Diagrama de Clases UML - Modelo de Dominio](docs/diagrams/game/chess-game-model-diagram.jpg)

Otros diagramas de `backend/game`: [Reglas y Bots](docs/diagrams/game/chess-game-rules-bots-diagram.jpg) · [Operaciones y Puertos](docs/diagrams/game/chess-game-operations-diagram.jpg) · [Persistencia y WebSockets](docs/diagrams/game/chess-game-persistence-diagram.jpg).

### Bloque 2: Salas y Microservicios (`match-service`, `auth-service`, `player-service`)
Orquesta el ciclo de vida de las salas multijugador (`Match`, `MatchClock`), la persistencia SQLite desacoplada por puertos (`MatchStore`) y la comunicación HTTP entre microservicios (`GameServiceClient`, `PlayerServiceClient`).

![Diagrama de Clases UML - Match Service Core](docs/diagrams/match-service/chess-match-core-diagram.jpg)

Otros diagramas de microservicios: [Match Tiempo Real y Tablas](docs/diagrams/match-service/chess-match-realtime-diagram.jpg) · [Auth Service](docs/diagrams/auth-service/chess-auth-class-diagram.jpg) · [Player Service](docs/diagrams/player-service/chess-player-class-diagram.jpg).

### Modelo (`software.ulpgc.chess.architecture.model`)
Estructuras de datos inmutables y representación lógica del ajedrez sin dependencias externas:
* `Board`, `BoardBuilder` y `StandardBoardSetup`: Tablero inmutable (`Map<Square, Piece>`), construcción fluida y configuración inicial estándar desacoplada.
* `Square`, `Move`, `Piece`, `Color`, `File`, `Rank`: Casillas, desplazamientos y enumerados del tablero.
* `State`, `CastlingRight`, `GamePosition`, `GameStatus`, `FamousGame`, `BotDifficulty`: Estado completo de partida, derechos de enroque, evaluación y catálogo.

### Dominio y Casos de Uso (`architecture.domain` y `architecture.operations`)
* **Dominio (`domain`):** `PseudoLegalMoveValidator`, `PawnMoveFilter`, `ChessMoveValidator`, `CheckDetector`, `GameStatusEvaluator`, `rules/` (`PieceRule` y reglas por pieza) y `bot/` (`RandomChessBot`, `CaptureFirstChessBot`, `GreedyChessBot`, `MinimaxChessBot`).
* **Casos de Uso (`operations`):** Implementan `Operation<I, O>` desacoplados de HTTP y persistencia: `board/` (`GetInitialBoardOperation`, `MovePieceOperation`, `GetAvailableMovesOperation`, `GetGameStatusOperation`) y `game/` (`CreateGameOperation`, `GetGameOperation`, `PlayMoveOperation`, `PlayBotMoveOperation`, `GetFamousGamesOperation`, `GameEvaluator`).

### Puertos (`software.ulpgc.chess.architecture.ports`)
Interfaces segregadas (ISP) que definen los contratos entre el núcleo y el exterior:
* **Puertos de entrada (`ports.in`):** `PositionDeserializer`, `BoardDeserializer`, `MoveDeserializer`, `StateDeserializer`, `GamePositionDeserializer`, `ChessBot`.
* **Puertos de salida (`ports.out`):** `PositionSerializer`, `BoardSerializer`, `MoveSerializer`, `StateSerializer`, `GamePositionSerializer`, `GameStore`, `FamousGamesProvider`, `GameObservable`, `GameObserver`.

### Adaptadores y Ensamblaje (`software.ulpgc.chess.infrastructure`)
* **Adaptadores de entrada (`adapters.in`):** Endpoints Javalin (`rest/`, todos implementando `EndPoint`) y deserializadores FEN/UCI/algebraico (`deserializers/`).
* **Adaptadores de salida (`adapters.out`):** Persistencia SQLite (`SqlGameStore`, `SqliteDialect`) y archivo (`FileGameStore`, `JsonFamousGamesProvider`), serializadores FEN/UCI/algebraico (`serializers/`), y notificaciones WebSocket (`GameWebSocketNotifier` + `GameEventPayloadSerializer`).
* **Ensamblaje (`service`):** Pure DI mediante `GameAdapters`, `GameWiring`, `GameEndpoints`, `WebService` y `ConsulRegistrar` (y equivalentes `*Wiring` / `*Endpoints` en `auth-service`, `player-service` y `match-service`).

## 7. Arquitectura hexagonal ligera del Frontend
El frontend está implementado como una SPA ligera sin dependencias externas en `frontend/`:
* **Vista (`index.html` y `style.css`):** Interfaz oscura tipo torneo (`#161512` / `#262421`) sin scroll global en partida, tablero `1:1` (`#ebecd0` / `#739552`), panel lateral con relojes (`tabular-nums`), historial de jugadas en 2 columnas, barra de navegación (`|< < > >|` y giro de tablero), modal de coronación y modal de oferta de tablas.
* **Adaptador HTTP (`api.js` - `ChessApiClient`):** Encapsula las llamadas `fetch` hacia `game`, `auth-service`, `player-service` y `match-service` (con autodetección de gateway Nginx vs puertos locales).
* **Controlador (`app.js` - `ChessGameClient`):** Gestiona autenticación, salas privadas con elección de color, partidas contra el bot, WebSockets en tiempo real, relojes, tablas/rendición y reproductor stateless de partidas famosas e historial.

## 8. Modelo de datos y conexión de usuarios
* **Intercambio de estados y jugadas:** Notación FEN para el estado del tablero, UCI para los movimientos y JSON/WebSocket para salas y sincronización en tiempo real.
* **Persistencia SQLite (`db/sqlite/`):**
  * `auth.db`: usuarios registrados (`idUser`, `username`, `passwordHash`).
  * `player.db`: perfil de jugador (`idPlayer`, `idUser`, `nickname`) y estadísticas (`wins`, `losses`, `draws`).
  * `match.db`: salas con código único (`code`), jugadores blanco/negro, estado (`WAITING`/`PLAYING`/`FINISHED`), reloj (`MatchClock`) y oferta de tablas (`drawOfferedBy`).
  * `game.db`: estado FEN actual (`games`) e historial ordenado de jugadas UCI (`game_moves`), además del catálogo `famous-games.json`.

## 9. Aportación propia
Sobre la base multijugador se han incorporado funcionalidades propias completas y conectadas al dominio hexagonal:
* **Reloj de partida en tiempo real** (`TimeControl`, `MatchClock`, `TickMatchClockOperation`) sincronizado por WebSocket.
* **Modo Un Jugador contra Bot con 5 niveles** (desde movimientos aleatorios hasta `MinimaxChessBot` con poda alfa-beta).
* **Modo espectador en vivo, ofertas de tablas, rendición, lista de jugadas navegable (`|< < > >|`) y reproductor de historial y partidas famosas**.

## 10. Capturas del sistema

### 1. Inicio de sesión y registro
![Login y registro](docs/screenshots/auth-login.png)

### 2. Menú principal y gestión de salas
![Menú principal](docs/screenshots/main-menu.png)

### 3. Tablero funcionando contra el bot
![Tablero funcionando](docs/screenshots/board-bot.png)

### 4. Creación y espera en sala multijugador
![Sala multijugador creada](docs/screenshots/room-waiting.png)

### 5. Partida multijugador en vivo (2 jugadores)
![Partida multijugador en curso](docs/screenshots/multiplayer-playing.png)

### 6. Historial de partidas y estadísticas actualizadas
![Historial y estadísticas](docs/screenshots/match-history.png)

### 7. Reproductor de partidas famosas
![Reproductor de partidas famosas](docs/screenshots/famous-games-replay.png)

## 11. Verificación
El repositorio incluye pruebas unitarias automatizadas con JUnit 5 y AssertJ en todos los microservicios:
* **`backend/game`:** `tests.in`, `tests.model`, `tests.out` (incluidos `SqlGameStoreTest`, `FileGameStoreTest` y `JsonFamousGamesProviderTest`), `tests.process` (`ChessBotTest`, `ChessMoveValidatorTest`, `GameStatusEvaluatorTest`) y `tests.operations`.
* **`backend/auth-service`:** operaciones de registro/login, `SqlUserStore` y adaptadores HMAC/hash.
* **`backend/player-service`:** creación/consulta de jugador, actualización de estadísticas y `SqlPlayerStore`.
* **`backend/match-service`:** creación (con elección de color), unión, reconexión, historial, reloj, ofertas de tablas, `SqlMatchStore` y pruebas E2E ([`AcceptanceTests.java`](backend/match-service/src/test/java/tests/AcceptanceTests.java)) contra Nginx.

> Para ver el detalle completo de cobertura JaCoCo (>80%), análisis SonarCloud (`A/A/A`) y pruebas de carga con Locust, consulta [`docs/quality-report.md`](docs/quality-report.md) y [`docs/load-testing.md`](docs/load-testing.md).

## 12. Límites conocidos
* Las tablas automáticas cubren ahogado y la regla de los 50 movimientos (`FiftyMoveDraw`); la triple repetición o la insuficiencia de material se resuelven mediante oferta de tablas entre jugadores.
* En modo Un Jugador contra el Bot se juega siempre sin reloj y el jugador local lleva las piezas blancas.
* La desconexión en mitad de una partida multijugador permite reconectarse con el mismo usuario a la sala activa, sin abandono automático por tiempo de inactividad (solo por reloj o pulsando **Rendirse**).
