package tests.in;

import io.javalin.Javalin;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.infrastructure.service.GameAdapters;
import software.ulpgc.chess.infrastructure.service.GameEndpoints;
import software.ulpgc.chess.infrastructure.service.GameWiring;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class GameEndpointsTest {

    @Test
    void shouldServeBoardAndGameEndpointsOverHttp() throws Exception {
        GameAdapters adapters = new GameAdapters();
        GameWiring wiring = new GameWiring(adapters);
        Javalin app = Javalin.create().start(0);
        try {
            new GameEndpoints(wiring).register(app);
            String base = "http://localhost:" + app.port();
            HttpClient client = HttpClient.newHttpClient();

            var init = client.send(HttpRequest.newBuilder(URI.create(base + "/api/board/initial")).GET().build(), HttpResponse.BodyHandlers.ofString());
            assertThat(init.statusCode()).isEqualTo(200);

            String fenEnc = URLEncoder.encode(init.body(), StandardCharsets.UTF_8);
            var move = client.send(HttpRequest.newBuilder(URI.create(base + "/api/board/move?board=" + fenEnc + "&move=e2e4")).GET().build(), HttpResponse.BodyHandlers.ofString());
            assertThat(move.statusCode()).isEqualTo(200);

            var moves = client.send(HttpRequest.newBuilder(URI.create(base + "/api/board/moves?board=" + fenEnc + "&square=e2")).GET().build(), HttpResponse.BodyHandlers.ofString());
            assertThat(moves.statusCode()).isEqualTo(200);

            var status = client.send(HttpRequest.newBuilder(URI.create(base + "/api/board/status?board=" + fenEnc)).GET().build(), HttpResponse.BodyHandlers.ofString());
            assertThat(status.statusCode()).isEqualTo(200);
            assertThat(status.body()).contains("Playing");

            var famous = client.send(HttpRequest.newBuilder(URI.create(base + "/api/games/famous")).GET().build(), HttpResponse.BodyHandlers.ofString());
            assertThat(famous.statusCode()).isEqualTo(200);

            var created = client.send(HttpRequest.newBuilder(URI.create(base + "/api/games")).POST(HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
            assertThat(created.statusCode()).isEqualTo(201);
            String id = adapters.gson.fromJson(created.body(), java.util.Map.class).get("idGame").toString();

            var loaded = client.send(HttpRequest.newBuilder(URI.create(base + "/api/games?id=" + id)).GET().build(), HttpResponse.BodyHandlers.ofString());
            assertThat(loaded.statusCode()).isEqualTo(200);

            var played = client.send(HttpRequest.newBuilder(URI.create(base + "/api/games?id=" + id + "&move=e2e4")).PUT(HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
            assertThat(played.statusCode()).isEqualTo(200);

            var botMove = client.send(HttpRequest.newBuilder(URI.create(base + "/api/games/bot-move?id=" + id + "&difficulty=VERY_EASY")).POST(HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
            assertThat(botMove.statusCode()).isEqualTo(200);

            var notFound = client.send(HttpRequest.newBuilder(URI.create(base + "/api/games?id=unknown_id")).GET().build(), HttpResponse.BodyHandlers.ofString());
            assertThat(notFound.statusCode()).isEqualTo(404);
        } finally {
            app.stop();
        }
    }
}
