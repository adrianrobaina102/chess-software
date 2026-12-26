# Roadmap del Proyecto — Chess Software (ULPGC)

Resumen del estado actual y de las tareas finales de cierre antes de la entrega.

---

## ✅ Ya completado

### Núcleo y Reglas (`backend/game`)
- Modelo de dominio inmutable (`GamePosition`, `Board`, `BoardBuilder`, `StandardBoardSetup`, `Square`, `Move`, `Piece`, `Color`, `File`, `Rank`, `State`, `CastlingRight`, `GameStatus`, `FamousGame`).
- Serializadores y deserializadores FEN, UCI y notación algebraica.
- Reglas de movimiento por pieza (`RookRule`, `BishopRule`, `QueenRule`, `KingRule`, `KnightRule`, `PawnRule`, `PawnMoveFilter`, `CastlingRule`).
- Validación legal completa con detección de jaque, jaque mate, ahogado (`PseudoLegalMoveValidator`, `CheckDetector`, `ChessMoveValidator`, `GameStatusEvaluator`), coronación (`q/r/b/n`), enroque completo y *en passant*.
- Modo Un Jugador contra Bot con 5 niveles (`RandomChessBot`, `CaptureFirstChessBot`, `GreedyChessBot`, `MinimaxChessBot`).
- Persistencia SQLite (`SqlGameStore` + `SqliteDialect`), almacenamiento en archivo (`FileGameStore`), catálogo JSON (`JsonFamousGamesProvider`), WebSockets (`GameWebSocketNotifier` + `GameEventPayloadSerializer`) y pruebas unitarias.

### Microservicios, Infraestructura y Calidad SOLID
- **`auth-service` (`7071`):** registro, login, `Sha256PasswordHasher`, `HmacTokenProvider` + `HmacSigner`, `SqlUserStore` + `SqlUserMapper` y tests.
- **`player-service` (`7072`):** perfiles y estadísticas (`wins`, `losses`, `draws`), `SqlPlayerStore` + `SqlPlayerMapper` y tests.
- **`match-service` (`7073`):** salas con código, elección de color, reconexión, reloj (`TickMatchClockOperation`), ofertas de tablas (`OfferDrawOperation`, `RespondDrawOperation`), historial, `MatchWebSocketNotifier`, `SqlMatchStore` + `SqlMatchMapper` y tests.
- **`load-balancer` (`80`):** Nginx + Consul (`ConsulRegistrar` y `WebService` en los 4 servicios).
- **Simetría hexagonal y SOLID:** puertos de salida en `architecture/ports/out/`, ensamblaje Pure DI en `infrastructure/service/` (`GameAdapters`, `*Wiring`, `*Endpoints`) y `Main.java` mínimos.

### Frontend (`frontend/`)
- SPA desacoplada (`api.js` + `app.js`), estética oscura tipo torneo, tablero `1:1`, relojes en tiempo real, historial navegable (`|< < > >|`), giro de tablero, modales de coronación/tablas y reproductor de partidas famosas.

---

## 📋 Pendiente únicamente para cierre de entrega

| Tarea | Qué aporta |
| :--- | :--- |
| **Capturas del sistema en `README.md`** ✅ | Tablero funcionando, creación/unión a sala e histórico/reproductor en `docs/screenshots/`. |
| **FEN completo (campos 5 y 6)** ✅ | Serializar `halfmoveClock` y `fullmoveNumber` en `FenStateSerializer` y actualizarlos en `GamePosition`. |
| **Regla de los 50 movimientos** ✅ | Evaluar `halfmoveClock >= 100` como `GameStatus.FiftyMoveDraw` en `GameStatusEvaluator`. |
| **Revisar resultados de SonarCloud / SonarQube** ✅ | Analizados resultados y corregidos 2 bugs `java:S2142` (`A/A/A`), además de añadir `AcceptanceTests`, `load-testing.md` y `quality-report.md`. |
| **Re-exportar `chess-backend-class-diagram.jpg`** ✅ | Re-exportados a `.jpg` los 4 diagramas `.drawio` (`game`, `auth-service`, `player-service`, `match-service`). |
| **Merge `develop` $\to$ `master` y Tag** | Publicar la versión estable final según GitFlow en el momento de entregar. |

---

## 🔮 Implementaciones futuras

| Tarea | Qué aporta |
| :--- | :--- |
| **Formato PGN para partidas jugadas** | Exportar/importar partidas finalizadas e historial en notación PGN estándar (además del UCI actual). |
