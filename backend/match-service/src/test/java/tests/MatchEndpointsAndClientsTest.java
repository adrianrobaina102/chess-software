package tests;

import com.google.gson.Gson;
import io.javalin.Javalin;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.GameCodeGenerator;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchClock;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.infrastructure.adapters.out.http.HttpGameServiceClient;
import software.ulpgc.chess.infrastructure.adapters.out.http.HttpPlayerServiceClient;
import software.ulpgc.chess.infrastructure.adapters.out.ws.MatchWebSocketNotifier;
import software.ulpgc.chess.infrastructure.service.ConsulRegistrar;
import software.ulpgc.chess.infrastructure.service.MatchEndpoints;
import software.ulpgc.chess.infrastructure.service.MatchWiring;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MatchEndpointsAndClientsTest {

    @Test
    void shouldCallGameAndPlayerHttpClientsAndGenerateCodes() {
        Javalin mock = Javalin.create()
                .post("/api/games", ctx -> ctx.status(201).result("{\"idGame\":\"g-123\"}"))
                .put("/api/players/stats", ctx -> ctx.status(200).result("{}"))
                .start(0);
        try {
            String base = "http://localhost:" + mock.port();
            Gson gson = new Gson();
            HttpClient http = HttpClient.newHttpClient();
            assertThat(new HttpGameServiceClient(http, gson, base).createGame()).isEqualTo("g-123");
            new HttpPlayerServiceClient(http, gson, base).updateStats("p1", "WIN");
            assertThat(GameCodeGenerator.generateCode()).hasSize(6);

            MatchWebSocketNotifier notifier = new MatchWebSocketNotifier(gson);
            Match m = new Match("m1", "ABC123", "g1", "p1", "p2", MatchStatus.PLAYING, new MatchClock(300_000, 300_000, Instant.now()));
            notifier.onMatchUpdated(m);
        } finally {
            mock.stop();
        }
    }

    @Test
    void shouldHandleHttpClientErrorAndInterruptCases() {
        Javalin errServer = Javalin.create()
                .post("/api/games", ctx -> ctx.status(500).result("boom"))
                .put("/api/players/stats", ctx -> {
                    String id = ctx.queryParam("id");
                    ctx.status("missing".equals(id) ? 404 : 500);
                })
                .start(0);
        try {
            String base = "http://localhost:" + errServer.port();
            Gson gson = new Gson();
            HttpClient http = HttpClient.newHttpClient();
            HttpGameServiceClient gameClient = new HttpGameServiceClient(http, gson, base);
            HttpPlayerServiceClient playerClient = new HttpPlayerServiceClient(http, gson, base);

            assertThatThrownBy(gameClient::createGame).isInstanceOf(RuntimeException.class);
            playerClient.updateStats("missing", "LOSS");
            assertThatThrownBy(() -> playerClient.updateStats("p1", "WIN")).isInstanceOf(RuntimeException.class);

            HttpGameServiceClient unreachableGame = new HttpGameServiceClient(http, gson, "http://127.0.0.1:1");
            HttpPlayerServiceClient unreachablePlayer = new HttpPlayerServiceClient(http, gson, "http://127.0.0.1:1");
            assertThatThrownBy(unreachableGame::createGame).isInstanceOf(RuntimeException.class);
            assertThatThrownBy(() -> unreachablePlayer.updateStats("p1", "DRAW")).isInstanceOf(RuntimeException.class);

            Thread.currentThread().interrupt();
            try {
                assertThatThrownBy(gameClient::createGame).isInstanceOf(RuntimeException.class);
                assertThat(Thread.interrupted()).isTrue();
            } finally {
                Thread.interrupted();
            }

            Thread.currentThread().interrupt();
            try {
                assertThatThrownBy(() -> playerClient.updateStats("p1", "WIN")).isInstanceOf(RuntimeException.class);
                assertThat(Thread.interrupted()).isTrue();
            } finally {
                Thread.interrupted();
            }
        } finally {
            errServer.stop();
        }
    }

    @Test
    void shouldServeMatchRestEndpoints() throws Exception {
        MatchWiring wiring = new MatchWiring();
        Javalin app = Javalin.create().start(0);
        try {
            new MatchEndpoints(wiring).register(app);
            String base = "http://localhost:" + app.port();
            HttpClient client = HttpClient.newHttpClient();

            var missing = client.send(HttpRequest.newBuilder(URI.create(base + "/api/matches/NOPE00")).GET().build(), HttpResponse.BodyHandlers.ofString());
            assertThat(missing.statusCode()).isEqualTo(404);

            var history = client.send(HttpRequest.newBuilder(URI.create(base + "/api/matches/history/p1")).GET().build(), HttpResponse.BodyHandlers.ofString());
            assertThat(history.statusCode()).isEqualTo(200);

            var badJoin = client.send(HttpRequest.newBuilder(URI.create(base + "/api/matches/join"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString("{\"code\":\"NOPE00\",\"playerId\":\"p2\",\"playerName\":\"B\"}")).build(), HttpResponse.BodyHandlers.ofString());
            assertThat(badJoin.statusCode()).isEqualTo(400);

            for (String path : new String[]{"/api/matches", "/api/matches/m1/tick", "/api/matches/m1/draw/offer", "/api/matches/m1/draw/respond", "/api/matches/finish"}) {
                var res = client.send(HttpRequest.newBuilder(URI.create(base + path))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString("{\"code\":\"NOPE00\",\"playerId\":\"p1\",\"winnerId\":\"p1\",\"accept\":true}")).build(), HttpResponse.BodyHandlers.ofString());
                assertThat(res.statusCode()).isGreaterThanOrEqualTo(400);
            }
        } finally {
            app.stop();
        }
    }

    @Test
    void shouldResolvePublicHostAndRegisterInConsul() {
        Javalin mockConsul = Javalin.create().put("/v1/agent/service/register", ctx -> ctx.status(200)).start(0);
        try {
            ConsulRegistrar registrar = new ConsulRegistrar("match_v1", "ms1", "0.0.0.0", 7073, "http://localhost:" + mockConsul.port());
            assertThat(registrar.publicHost()).isEqualTo("host.docker.internal");
            registrar.register();
        } finally {
            mockConsul.stop();
        }
    }
}
