# Pruebas de Carga y Estrés (Locust)

Pruebas ejecutadas contra el stack completo en Docker (`http://localhost:8080`, Nginx + Consul + 4 microservicios + SQLite) mediante [`load-tests/locustfile.py`](../load-tests/locustfile.py).

---

## 1. Escenarios probados

| Carga | Peticiones (ventana) | RPS | Fallos | Mediana | p95 | Observación |
| :--- | :---: | :---: | :---: | :---: | :---: | :--- |
| **20 usuarios** (15s) | 359 | 24.76 req/s | **0.00%** (0) | 16 ms | 88 ms | Respuesta instantánea en todos los servicios |
| **100 usuarios** (20s) | 2257 | 114.19 req/s | **0.00%** (0) | 39 ms | 270 ms | Sin errores ni `SQLITE_BUSY` |
| **400 usuarios** *(antes)* | 2978 | 150.27 req/s | 7.86% (234) | 1100 ms | 6200 ms | `502 Bad Gateway` en `auth` y `game` |
| **400 usuarios** *(con WAL + keepalive)* | 3001 | 152.12 req/s | **2.70%** (81) | 1000 ms | 5800 ms | `game` y `match-service` al **0.00%** de fallos |
| **500 usuarios** *(con caché en `game`)* | 5121 | **259.48 req/s** | 27.49% (1408) | **42 ms** | 4200 ms | `auth` y `GET /matches/{code}` al **0.00%**; techo en 1 réplica de `game` |

---

## 2. Optimizaciones aplicadas tras las pruebas
1. **SQLite `WAL` + `busy_timeout=5000`** en `openConnection()` de los 4 microservicios.
2. **Nginx `keepalive 32` + `HTTP/1.1`** en [`backend/load-balancer/webservice.conf`](../backend/load-balancer/webservice.conf).
3. **Caché en memoria** del catálogo `famous-games.json` (`JsonFamousGamesProvider`) y del FEN inicial (`GetInitialBoardOperation`).

---

## 3. Cómo reproducir
```bash
docker run --rm -v "${PWD}\load-tests:/mnt/locust" locustio/locust \
  -f /mnt/locust/locustfile.py --host http://host.docker.internal:8080 \
  --headless -u 100 -r 20 -t 20s --only-summary
```
