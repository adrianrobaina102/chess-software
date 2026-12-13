# Ciclo de Vida del Frontend — Chess Software

Este documento describe de forma simple y visual cómo el cliente web interactúa con el backend.

---

## 1. Esquema del Ciclo Web

```text
[ Usuario ] ── Clic en el navegador (http://localhost / http://localhost:7070)
    │
    ├─> Al entrar / iniciar partida:
    │   [ app.js ] ──> [ api.js (ChessApiClient) ] ── HTTP/REST ──> [ Microservicios ]
    │       │
    │       └─> Renderiza menú principal, salas o tablero 1:1 con piezas
    │
    ├─> En partida multijugador (tiempo real):
    │   [ app.js ] <══ WS /ws/games/{id} & /ws/matches/{id} ══> [ Backend ]
    │       │
    │       └─> Sincroniza jugadas, relojes, estado de sala y ofertas de tablas
    │
    └─> Al mover una pieza (ej: 'e2' a 'e4'):
        [ Clic 1: Casilla 'e2' ] ──> Resalta casilla y movimientos legales
        [ Clic 2: Casilla 'e4' ] ──> Forma la jugada UCI "e2e4"
            │
            ▼
        [ api.js ] ── PUT /api/games?id={idGame}&move=e2e4 ──> [ game (7070) ]
            │
            ▼
        [ app.js ] ──> Actualiza tablero, turno, jaque e historial de jugadas
```

---

## 2. Componentes del Cliente (`frontend/`)

* **`index.html`:** Estructura de la SPA (autenticación, menú principal, sala, tablero `1:1`, relojes, historial de jugadas, navegación `|< < > >|` y modales).
* **`style.css`:** Diseño oscuro tipo torneo (`#161512` / `#262421`) sin scroll global en partida y casillas `#ebecd0` / `#739552`.
* **`api.js` (`ChessApiClient`):** Adaptador HTTP/REST desacoplado hacia `game`, `auth-service`, `player-service` y `match-service` (autodetección de gateway Nginx vs puertos locales).
* **`app.js` (`ChessGameClient`):** Controlador de estado de UI, WebSockets, relojes, bots, historial y reproductor de partidas famosas.
