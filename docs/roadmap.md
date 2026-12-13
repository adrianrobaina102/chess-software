# Roadmap del Proyecto — Chess Software (ULPGC)

Resumen del estado actual y de las tareas pendientes, ordenadas por área con su **dificultad estimada** y su **peso en la rúbrica de IS2**.

---

## ✅ Ya completado (`v5.0.0+` — `backend/game` + `frontend/`)

- Modelo de dominio inmutable (`GamePosition`, `Board`, `Square`, `Move`, `Piece`, `Color`, `File`, `Rank`, `State`, `CastlingRight`, `GameStatus`).
- Serializadores y deserializadores FEN, UCI y notación algebraica.
- Reglas de movimiento por pieza (`RookRule`, `BishopRule`, `QueenRule`, `KingRule`, `KnightRule`, `PawnRule`) con `SlidingPathGenerator` y `SingleStepPathGenerator`.
- Validación de jugadas legales con detección de jaque, jaque mate, ahogado (`PseudoLegalMoveValidator`, `CheckDetector`, `ChessMoveValidator`, `GameStatusEvaluator`), **coronación con selector (`q/r/b/n`)**, **enroque completo** (`CastlingRule` + `State.canCastle` + `GamePosition`) y **captura al paso (*en passant*)**.
- Persistencia de partidas y su historial de jugadas en SQLite (`GameStore` + `SqlGameStore` / `FileGameStore`), catálogo JSON de partidas famosas (`JsonFamousGamesProvider` + `GET /api/games/famous`) y patrón Observer (`GameObservable` + `GameWebSocketNotifier` / `MatchWebSocketNotifier`) en tiempo real.
- Modo Un Jugador contra Bot con 5 niveles de dificultad (`VERY_EASY` a `VERY_HARD`), reloj de partida en tiempo real (`TickMatchClockOperation`), **ofrecer/aceptar tablas**, **rendición**, **elección de color al crear sala** (`WHITE`/`BLACK`/`RANDOM`), modo espectador en vivo e historial clickable para reproducir partidas.
- UI oscura tipo torneo con barra superior, pestañas de login/registro, menú principal en tarjetas, lista de movimientos en 2 columnas, navegación (`|<`, `<`, `>`, `>|`), atajos de teclado y giro de tablero.
- Casos de uso organizados en `operations/board/` y `operations/game/`, y adaptadores de entrada en `adapters/in/rest/` (`EndPoint.execute(Javalin)`) y `adapters/in/deserializers/`.
- API REST completa de partidas (`POST /api/games`, `GET /api/games`, `PUT /api/games`, `GET /api/games/famous`) con manejo de errores `400`/`404`, junto a los endpoints stateless `/api/board/*`.
- Frontend SPA desacoplado (`ChessApiClient` en `api.js` + `ChessGameClient` en `app.js`): Login/Registro, Menú Principal y Tablero sin scroll global.
- Suite de **89 tests unitarios** en `backend/game` + tests en `auth-service` (**9**), `player-service` (**9**) y `match-service` (**23**).
- Microservicios implementados con SQLite (`db/sqlite/`): `game-service` (`7070`), `auth-service` (`7071`), `player-service` (`7072`) y `match-service` (`7073`, salas con código y conexión a `game-service`).
- Balanceador de cargas y descubrimiento de servicios con **Nginx + Consul** (`backend/load-balancer/`) y `WebService` en los 4 servicios.
- Diagramas `.drawio` actualizados para `game`, `auth-service`, `player-service` y `match-service`.

---

## 📋 Tareas pendientes

### 1. Reglas de ajedrez avanzadas (`backend/game`)

| Tarea | Dificultad | Qué aporta |
| :--- | :---: | :--- |
| **Selector de coronación (`q/r/b/n`)** ✅ | **Media** | Permite elegir Dama, Torre, Alfil o Caballo al coronar (backend + modal en frontend). |
| **Captura al paso (*en passant*)** ✅ | **Media-Alta** | Completa las reglas oficiales del ajedrez usando casilla *en passant* en `State`. |
| **Ofrecer / aceptar tablas y rendirse** ✅ | **Media** | Botón de tablas + modal en frontend + endpoints y persistencia en `match-service`. |

---

### 2. Arquitectura del Frontend (`frontend/`)

| Tarea | Dificultad | Qué aporta |
| :--- | :---: | :--- |
| **Desacoplar `fetch` de la UI** ✅ | **Baja** | `ChessApiClient` (`frontend/api.js`) separa toda la comunicación HTTP de `ChessGameClient` (`frontend/app.js`). |

---

### 3. Microservicios, Usuarios, Salas e Infraestructura (`Nginx` + Servicios)

| Tarea | Dificultad | Qué aporta |
| :--- | :---: | :--- |
| **Separación `RegisterService` / `AuthService` $\leftrightarrow$ BD** | **Media** | Registro de cuenta (Usuario) y autenticación; `RegisterService` notifica a `PlayerService` (línea discontinua / evento) para activar al Jugador. |
| **`PlayerService` (Jugador activo en partida)** | **Baja-Media** | Modela al jugador activo/sesión de juego separado de la cuenta persistente de usuario. |
| **`MatchService` (enfrentamientos y salas) $\leftrightarrow$ BD** | **Media** | Emparejamiento, creación/unión a salas y registro de partidas entre dos jugadores. |
| **Balanceador / Gateway con `Nginx`** | **Baja-Media** | Enruta `/game`, `/match`, `/auth`, etc. hacia los microservicios y balancea carga entre réplicas. |
| **Sincronización entre 2 clientes (WebSocket o polling)** | **Media-Alta** | Permite jugar en tiempo real desde dos navegadores distintos. |
| **Manejo y tests de casos de error (5% rúbrica)** | **Baja-Media** | Validación estricta de entrada HTTP (400/404) y tests ante sala/partida inexistente o jugada inválida. |

---

### 4. Persistencia y Trazabilidad (15% rúbrica)

| Tarea | Dificultad | Qué aporta |
| :--- | :---: | :--- |
| **Repositorio de partidas/salas (ej. SQLite)** | **Media** | Puerto `out` + adaptador de BD para guardar partidas y su historial de movimientos. |
| **Historial de movimientos en backend (`GameStore` / `GetGameOperation`)** | **Baja-Media** | Persistir la lista de jugadas (`moves` / `lastMove`) en `game-service` para que reconexiones y espectadores vean toda la partida previa. |
| **Consulta / reproductor de partidas guardadas** | **Baja-Media** | Permite revisar el histórico de partidas disputadas desde la web. |

---

### 5. Aportación propia (15% rúbrica)

| Tarea | Dificultad | Qué aporta |
| :--- | :---: | :--- |
| **Funcionalidad propia visible** *(elegir 1: reloj de ajedrez, lista de jugadas PGN/UCI, modo espectador o chat de sala)* | **Media** | Diferencia el proyecto y cubre el apartado de aportación propia justificada. |

---

### 6. Documentación y Cierre de entrega (15% capturas + README)

| Tarea | Dificultad | Qué aporta |
| :--- | :---: | :--- |
| **Actualizar diagrama UML `.jpg`** | **Baja** | Exportar desde Drive a `docs/diagrams/chess-backend-class-diagram.jpg` cuando se estabilicen los cambios. |
| **Capturas obligatorias y actualizar `README.md`** | **Baja** | Tablero funcionando, creación/unión a sala e histórico de partidas. |
| **Merge `develop` $\to$ `master` y Git Tag** | **Baja** | Publicar versión estable final según GitFlow. |

---

## 🎯 Plan de ataque: por dónde empezar y cómo afrontarlo

Regla de oro: **no abrir un frente nuevo sin dejar el anterior compilando y con tests en verde**. Este es el orden recomendado paso a paso:

### Fase 1 — Completar núcleo y cliente (`v5.0.0` ✅ / siguientes pasos)
1. **Reglas básicas, `GameStore`, API REST `/api/games` y conexión en frontend** ✅ *(completado en `v5.0.0`)*.
2. **Desacoplar `fetch` en `frontend/`** *(siguiente paso recomendado)*:
   - Extraer las llamadas HTTP de `ChessGameClient` a un adaptador/servicio propio para cumplir la arquitectura hexagonal ligera en cliente.
3. *(Opcional si da tiempo)* **Promoción de peón, enroque y *en passant*** usando `GamePosition` y `CastlingRight`.

### Fase 2 — Salas, Usuarios y 2 jugadores (`MatchService`, `PlayerService`, `Auth`) ✅
4. **`auth-service`, `player-service` y `match-service`:** implementados con SQLite, tests unitarios y conectados en el frontend.

### Fase 3 — Infraestructura y Aportación propia
5. **Balanceador / Gateway con `Nginx` + `Consul`:** configurado en `backend/load-balancer/` (falta verificar extremo a extremo con `start.sh` + `check`).
6. **Aportación propia visible (15% rúbrica):**
   - Añadir una mejora clara sobre lo ya montado (ej. historial de jugadas en pantalla, reloj de partida o WebSockets en tiempo real).

### Fase 4 — Cierre y entrega
7. **Diagrama UML y documentación:**
   - Exportar los `.jpg` finales a `docs/diagrams/`, añadir las 3 capturas obligatorias en `README.md` (tablero, salas, histórico) y documentar arquitectura y límites conocidos.
8. **GitFlow final:**
   - Merge `develop` → `master` y crear el tag de entrega final.
