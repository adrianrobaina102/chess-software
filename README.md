# chess-software

Proyecto de la asignatura Ingeniería del Software 2 (ULPGC). Sistema de salas de ajedrez diseñado bajo arquitectura hexagonal, con separación entre cliente (frontend) y servidor (backend).

## 1. Objetivo de la entrega
El propósito de este proyecto es desarrollar un sistema que permita crear salas de ajedrez, conectar usuarios para disputar o reproducir partidas y registrar el historial de las mismas. El diseño prioriza el desacoplamiento entre la lógica de negocio, la interfaz de usuario, las comunicaciones de red y la persistencia de datos mediante el patrón de Puertos y Adaptadores (Arquitectura Hexagonal).

> Para una explicación gráfica paso a paso de los flujos de ejecución, consulta los diagramas en [`docs/architecture.md`](docs/architecture.md) y [`docs/frontend-cycle.md`](docs/frontend-cycle.md).

## 2. Dependencias y entorno de desarrollo
<!-- NOTA: Si añades librerías en el pom.xml (ej. SparkJava, Javalin, Jackson, Gson, SQLite...), añádelas a esta lista -->
* **JDK:** Oracle OpenJDK 27.
* **Gestor de construcción:** Apache Maven (`pom.xml` autónomo por módulo en `backend/`).
* **Dependencias actuales:**
  * `JUnit 5 (Jupiter 6.1.3)`: Para la ejecución de pruebas unitarias automatizadas (`scope: test`).
  * `AssertJ Core (3.27.7)`: Librería de aserciones fluidas para las pruebas unitarias (`scope: test`).
  * `Javalin (6.1.3)`: Framework ligero para el servidor web y la API REST HTTP.
  * `Gson`: Serialización y deserialización JSON en los endpoints REST.
  * `SLF4J Simple (2.0.12)`: Implementación de logging para registrar eventos del servidor web.
  * `SQLite JDBC (3.49.1.0)`: Persistencia relacional ligera en `game`, `auth-service`, `player-service` y `match-service`.

## 3. Compilación y ejecución

### Compilación del núcleo y ejecución de pruebas
El núcleo de la lógica del ajedrez se encuentra aislado en el módulo `backend/game`. Para compilar y ejecutar las pruebas:

```bash
# Opción 1: Desde la raíz del repositorio indicando el POM del módulo
mvn -f backend/game/pom.xml clean test

# Opción 2: Entrando al directorio del módulo
cd backend/game
mvn clean test
```

### Estructura de microservicios y puertos
Además del núcleo `backend/game` (`7070`), el sistema cuenta con `auth-service` (`7071`), `player-service` (`7072`), `match-service` (`7073`) y un balanceador **Nginx + Consul** en `backend/load-balancer/` (`docker-compose.yml` en puerto `80`).

### Ejecución del Servidor Backend y Aplicación Web
Para arrancar cada servicio en local (o levantar todo el stack con `docker compose up -d --build` desde `backend/load-balancer/`):

1. Ejecutar `software.ulpgc.chess.Main` en `game`, `auth-service`, `player-service` y `match-service`.
2. Abrir la interfaz web en `http://localhost` (vía Nginx) o servir `frontend/` en local.
3. Puntos de acceso principales de `game` (`7070`):
   * `POST /api/games` — Crea una partida nueva y devuelve `{ idGame, fen, status, kingSquare, moves }`.
   * `GET /api/games?id={idGame}` — Recupera una partida guardada con su historial `moves` (`200` o `404`).
   * `PUT /api/games?id={idGame}&move={uci}` — Aplica un movimiento válido y persiste la partida (`200`, `400` o `404`).
   * `POST /api/games/bot-move?id={idGame}&difficulty={level}` — Calcula y aplica la jugada del bot (5 niveles).
   * `GET /api/games/famous` — Devuelve el catálogo de partidas famosas desde `famous-games.json`.
   * `GET /api/board/*` (`/initial`, `/move`, `/moves`, `/status`) — Endpoints stateless sobre un FEN.

## 4. Estructura del proyecto
<!-- NOTA: Actualiza este árbol si creas nuevos paquetes (ej. application / operations, persistence, ui, network...) -->
El proyecto se organiza en dos grandes áreas: `backend/` (con módulos autónomos) y `frontend/` (para artefactos de cliente):

```text
chess-software/
├── docs/                                       # Documentación técnica, reglas y diagramas
│   ├── agent.md                                # Reglas del agente, convención de nombres y estilo
│   ├── architecture.md                         # Diagramas de flujo y arquitectura hexagonal
│   └── frontend-cycle.md                       # Diagrama de secuencia del cliente web
├── frontend/                                   # Frontend web estático servido por Javalin
│   ├── index.html                              # Estructura del tablero y controles
│   ├── style.css                               # Estilos y cuadrícula de casillas
│   └── app.js                                  # Cliente de ajedrez (interacción y fetch)
└── backend/                                    # Módulos y servicios del servidor
    └── game/                                   # Módulo del núcleo y reglas de juego
        ├── pom.xml                             # Descriptor de construcción del módulo
        └── src/
            ├── main/
            │   └── java/software/ulpgc/chess/
            │       ├── architecture/           # El Core (Puro, sin dependencias externas)
            │       │   ├── domain/             # Reglas puras y validadores (MoveValidator, CheckDetector, GameStatusEvaluator, rules/)
            │       │   ├── model/              # Entidades y objetos de valor inmutables (GamePosition, CastlingRight, GameStatus, board/)
            │       │   ├── ports/              # Interfaces de entrada (in/) y salida/persistencia (out/ incl. GameStore)
            │       │   └── operations/           # Casos de uso (board/ y game/)
            │       ├── infrastructure/         # El Exterior (Traducción, HTTP y persistencia)
            │       │   └── adapters/
            │       │       ├── in/
            │       │       │   ├── rest/       # EndPoints Javalin (/api/games y /api/board/*)
            │       │       │   └── deserializers/ # Deserializadores FEN, UCI y algebraico
            │       │       └── out/            # Serializadores FEN/UCI/algebraico y FileGameStore
            │       └── Main.java               # Composition Root / cableado y servidor
            └── test/java/tests/                # Pruebas unitarias automatizadas
                ├── in/                         # Tests de deserializadores
                ├── model/                      # Tests de Board, State y GamePosition
                ├── out/                        # Tests de serializadores y FileGameStore
                ├── process/                    # Tests de ChessMoveValidator y GameStatusEvaluator
                └── operations/                   # Tests unitarios de casos de uso (incl. mocks de GameStore)
```

## 5. Arquitectura de sistemas
<!-- NOTA: Aquí debes explicar cómo se comunican Frontend, Backend y Base de Datos. 
     - Incluye un esquema o diagrama simple.
     - Documenta el contrato de comunicación: rutas HTTP (GET/POST), mensajes WebSocket o JSON que se envían. -->
El backend expone su funcionalidad a través de una API HTTP implementada con Javalin bajo el patrón Inversión de Dependencias (Pure DI):

* **Contrato de comunicación HTTP:**
  * `GET /`: Entrega la aplicación SPA web (`index.html`, `style.css`, `app.js`).
  * `POST /api/games`: Crea una nueva partida inicial, la persiste en `FileGameStore` y responde `201` con JSON `{ idGame, fen, status }`.
  * `GET /api/games?id={idGame}`: Consulta una partida persistida y responde `200` con `{ idGame, fen, status, kingSquare }` (o `400`/`404` en JSON).
  * `PUT /api/games?id={idGame}&move={uci}`: Valida turno y legalidad del movimiento, actualiza y guarda la partida y devuelve `200` con el nuevo estado (o `400`/`404`).
  * `GET /api/board/initial`, `/api/board/move`, `/api/board/moves`, `/api/board/status`: Endpoints stateless sobre un FEN recibido por query param.

## 6. Arquitectura hexagonal del Backend

> [!NOTE]
> Para una visión visual exhaustiva de todo el diseño, consulta el **[Diagrama de Clases UML en docs/diagrams/](docs/diagrams/README.md)** con el modelado detallado de todas las clases, atributos, métodos, puertos y adaptadores.

![Diagrama de Clases UML del Backend](docs/diagrams/chess-backend-class-diagram.jpg)

### Modelo (`software.ulpgc.chess.architecture.model`)
<!-- NOTA: Si añades nuevas clases al modelo (ej. Room, User, Game, Rules...) o casos de uso, documéntalos aquí -->
Contiene las estructuras de datos inmutables y la representación lógica del ajedrez, sin dependencias hacia librerías externas ni formatos de transporte:
* `Board`: Gestiona la disposición de las piezas en el tablero mediante una estructura inmutable (`Map<Square, Piece>`). Proporciona la configuración inicial y la transición de estado al aplicar movimientos (`move()`).
* `Square`: Record que representa una casilla del tablero a partir de su columna (`File`) y fila (`Rank`).
* `Move`: Record que modela un desplazamiento entre una casilla de origen (`from`) y una de destino (`to`).
* `Piece`, `Color`, `File`, `Rank`: Enumerados que definen las piezas, bandos y límites geométricos del tablero (`a-h`, `1-8`).
* `State`: Encapsula el estado global de la partida (turnos, derechos de enroque, captura al paso y contadores).

### Casos de Uso (`software.ulpgc.chess.architecture.domain`)
Orquestan la lógica pura apoyándose en los puertos y el dominio, totalmente aislados de la web:
* `GetInitialBoardOperation`: Consulta el tablero inicial en el dominio y lo serializa a texto.
* `MovePieceOperation`: Recibe un `Input(board, move)`, deserializa ambos elementos mediante los puertos correspondientes, ejecuta `Board.move(move)` y serializa el tablero resultante mediante una tubería de métodos privados `process(...)`.

### Puertos (`software.ulpgc.chess.architecture.ports`)
<!-- NOTA: Cuando crees puertos para guardar partidas en base de datos (ej. GameRepository) o gestionar salas, añádelos a esta lista -->
Interfaces segregadas (ISP extremo) que establecen los contratos para transformar objetos del dominio a representaciones externas y viceversa:

* **Puertos de entrada (`ports.in`):**
  * `PositionDeserializer`: Deserialización de coordenadas (`Square`).
  * `BoardDeserializer`: Deserialización del tablero (`Board`).
  * `MoveDeserializer`: Deserialización de desplazamientos (`Move`).
  * `StateDeserializer`: Lectura y deserialización del estado global de partida (`State`).

* **Puertos de salida (`ports.out`):**
  * `PositionSerializer`: Serialización de coordenadas (`Square`).
  * `BoardSerializer`: Serialización de la disposición del tablero (`Board`).
  * `MoveSerializer`: Serialización de desplazamientos (`Move`).

### Adaptadores (`software.ulpgc.chess.infrastructure.adapters`)
<!-- NOTA: Cuando implementes los adaptadores web (controladores HTTP/WebSocket) o de base de datos (SQLite, memoria...), añádelos aquí -->
Implementaciones concretas de los puertos organizadas en entrada (`in`) y salida (`out`):
* **Adaptadores de entrada (`adapters.in`):**
  * Adaptadores Web Javalin: Clases que implementan `EndPoint` y traducen las peticiones Javalin (`Context`) hacia llamadas a los casos de uso (`GetInitialBoardEndPoint`, `MovePieceEndPoint`).
  * Deserializadores: `AlgebraicPositionDeserializer` (casillas), `FenBoardDeserializer`, `FenStateDeserializer` (tablero/estado FEN) y `UciMoveDeserializer` (movimientos UCI).
* **Adaptadores de salida (`adapters.out`):**
  * Serializadores: `AlgebraicPositionSerializer`, `FenBoardSerializer` y `UciMoveSerializer`.

## 7. Arquitectura hexagonal ligera del Frontend
<!-- NOTA: Documenta aquí las clases/módulos del frontend:
     - Vista / UI del tablero (adaptador de entrada).
     - Casos de uso de interacción del usuario.
     - Puerto de servicio y su adaptador de red (HTTP/WebSocket) para hablar con el backend. -->
El frontend está implementado como una aplicación web ligera (Single Page Application sin dependencias externas) alojada en la raíz `frontend/`:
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
<!-- NOTA: Antes de entregar, mete las imágenes en una carpeta (ej. /docs o /screenshots) y enlázalas aquí con ![Descripción](ruta/imagen.png).
     Obligatorio según rúbrica:
     1. Captura del tablero funcionando.
     2. Captura creando o uniéndose a una sala.
     3. Captura consultando una partida o el histórico registrado. -->
*(Espacio reservado para las capturas de pantalla obligatorias: tablero, gestión de salas y registro de partidas).*

## 11. Verificación
<!-- NOTA: 
     - Si añades más clases de test en el paquete `tests` (incluyendo pruebas con Mocks / dobles de prueba), añádelas al listado.
     - Documenta también las pruebas manuales que pide la rúbrica (conectar 2 usuarios, probar qué pasa si mandas un movimiento inválido o pides una sala que no existe). -->
El repositorio incluye pruebas unitarias automatizadas con JUnit 5 y AssertJ en todos los microservicios:
* **`backend/game` (89 tests):** `tests.in`, `tests.model`, `tests.out` (incluidos `SqlGameStoreTest`, `FileGameStoreTest` y `JsonFamousGamesProviderTest`), `tests.process` (`ChessBotTest`, `ChessMoveValidatorTest`, `GameStatusEvaluatorTest`) y `tests.operations`.
* **`backend/auth-service` (9 tests):** operaciones de registro/login, `SqlUserStore` y adaptadores JWT/hash.
* **`backend/player-service` (9 tests):** creación/consulta de jugador, actualización de estadísticas y `SqlPlayerStore`.
* **`backend/match-service` (23 tests):** creación (con elección de color), unión, reconexión, historial, reloj, ofertas de tablas y `SqlMatchStore`.

## 12. Límites conocidos
* Validación completa de las reglas oficiales del ajedrez (turnos, trayectorias, jaques, jaque mate, ahogado, enroque completo, captura al paso *en passant* y selector de coronación `q/r/b/n`).
* En modo Un Jugador contra el Bot se juega siempre sin reloj y el jugador local lleva las piezas blancas.
* La desconexión en mitad de una partida multijugador permite reconectarse con el mismo usuario a la sala activa, sin abandono automático por tiempo de inactividad (solo por reloj o pulsando **Rendirse**).
