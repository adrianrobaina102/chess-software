package tests;

import io.javalin.Javalin;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.infrastructure.service.ConsulRegistrar;
import software.ulpgc.chess.infrastructure.service.PlayerWiring;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PlayerEndpointsTest {

    @Test
    void shouldCreateQueryAndUpdatePlayerViaRestEndpoints() throws Exception {
        PlayerWiring wiring = new PlayerWiring();
        Javalin app = Javalin.create().start(0);
        try {
            wiring.registerEndpoints(app);
            String base = "http://localhost:" + app.port();
            HttpClient client = HttpClient.newHttpClient();
            String userId = "usr_" + UUID.randomUUID().toString().substring(0, 8);
            String payload = "{\"idUser\":\"" + userId + "\",\"nickname\":\"Tester\"}";

            var created = client.send(HttpRequest.newBuilder(URI.create(base + "/api/players"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload)).build(), HttpResponse.BodyHandlers.ofString());
            assertThat(created.statusCode()).isIn(200, 201);

            var fetched = client.send(HttpRequest.newBuilder(URI.create(base + "/api/players?id=" + userId))
                    .GET().build(), HttpResponse.BodyHandlers.ofString());
            assertThat(fetched.statusCode()).isEqualTo(200);
            assertThat(fetched.body()).contains("Tester");

            var updated = client.send(HttpRequest.newBuilder(URI.create(base + "/api/players/stats?id=" + userId + "&outcome=WIN"))
                    .PUT(HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
            assertThat(updated.statusCode()).isEqualTo(200);

            var missing = client.send(HttpRequest.newBuilder(URI.create(base + "/api/players?id=no_such_user"))
                    .GET().build(), HttpResponse.BodyHandlers.ofString());
            assertThat(missing.statusCode()).isEqualTo(404);
        } finally {
            app.stop();
        }
    }

    @Test
    void shouldResolvePublicHostAndRegisterInConsul() {
        Javalin mockConsul = Javalin.create().put("/v1/agent/service/register", ctx -> ctx.status(200)).start(0);
        try {
            ConsulRegistrar registrar = new ConsulRegistrar("player_v1", "ps1", "127.0.0.1", 7072, "http://localhost:" + mockConsul.port());
            assertThat(registrar.publicHost()).isEqualTo("host.docker.internal");
            registrar.register();
        } finally {
            mockConsul.stop();
        }
    }
}
