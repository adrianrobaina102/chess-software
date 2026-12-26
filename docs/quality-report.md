# Informe de Calidad Estática y Cobertura

Resumen de los 4 niveles de verificación del proyecto:

1. **Unitarias y de Integración (JUnit 5 + AssertJ):** dominio de ajedrez, bots, serializadores/deserializadores, operaciones, persistencia SQLite (`Sql*Test`), clientes HTTP (`Http*Test`) y endpoints REST.
2. **Aceptación / E2E ([`AcceptanceTests.java`](../backend/match-service/src/test/java/tests/AcceptanceTests.java)):** 5 escenarios de extremo a extremo contra el gateway Nginx (`:8080`, o directamente contra los puertos locales `7070-7073` si no hay gateway): registro/login, perfil de jugador, creación/unión a sala, jugadas legales/inválidas y cierre con estadísticas e historial.
3. **Rendimiento / Carga y Estrés ([`docs/load-testing.md`](load-testing.md)):** 0.00% de errores hasta 100 usuarios concurrentes (114 req/s) y hasta 259 req/s pico con 500 usuarios.
4. **Calidad Estática y Cobertura (SonarCloud + JaCoCo):** automatizado en [`.github/workflows/ci-and-release.yml`](../.github/workflows/ci-and-release.yml).

---

## Cobertura JaCoCo por microservicio (`mvn test -Pcoverage`)

| Microservicio | Líneas cubiertas | Cobertura |
| :--- | :---: | :---: |
| **`backend/game`** | `973 / 1094` | **88.9%** |
| **`backend/auth-service`** | `194 / 233` | **83.3%** |
| **`backend/player-service`** | `171 / 206` | **83.0%** |
| **`backend/match-service`** | `425 / 521` | **81.6%** |

---

## Análisis SonarCloud (`adrianrobaina102_chess-software`)
* **Vulnerabilidades:** `0` (**A**)
* **Code Smells:** `0` (**A**)
* **Bugs:** tras detectar `2` avisos `java:S2142` (*InterruptedException*) en `HttpGameServiceClient` y `HttpPlayerServiceClient`, se restauró el estado de interrupción (`Thread.currentThread().interrupt()`), quedando en **`0` bugs (`A/A/A`)**.
