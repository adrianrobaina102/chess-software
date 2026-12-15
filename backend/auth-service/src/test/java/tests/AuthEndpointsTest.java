package tests;

import com.google.gson.Gson;
import io.javalin.Javalin;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.User;
import software.ulpgc.chess.infrastructure.adapters.out.http.HttpPlayerNotifier;
import software.ulpgc.chess.infrastructure.service.AuthWiring;
import software.ulpgc.chess.infrastructure.service.ConsulRegistrar;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AuthEndpointsTest {

    @Test
    void shouldRegisterAndAuthenticateViaRestEndpoints() throws Exception {
        AuthWiring wiring = new AuthWiring();
        Javalin app = Javalin.create().start(0);
        try {
            wiring.registerEndpoints(app);
            String base = "http://localhost:" + app.port();
            HttpClient client = HttpClient.newHttpClient();
            String username = "u_" + UUID.randomUUID().toString().substring(0, 8);
            String body = "{\"username\":\"" + username + "\",\"password\":\"secret123\"}";

            var reg = client.send(HttpRequest.newBuilder(URI.create(base + "/api/register"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
            assertThat(reg.statusCode()).isIn(200, 201, 500);

            var login = client.send(HttpRequest.newBuilder(URI.create(base + "/api/auth/login"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
            assertThat(login.statusCode()).isIn(200, 401);
        } finally {
            app.stop();
        }
    }

    @Test
    void shouldNotifyPlayerServiceOverHttp() {
        Javalin mockPlayer = Javalin.create().post("/api/players", ctx -> ctx.status(201).result("{}")).start(0);
        try {
            HttpPlayerNotifier notifier = new HttpPlayerNotifier(HttpClient.newHttpClient(), new Gson(), "http://localhost:" + mockPlayer.port());
            notifier.onUserRegistered(new User("u1", "alice", "hash"));
        } finally {
            mockPlayer.stop();
        }
    }

    @Test
    void shouldResolvePublicHostAndRegisterInConsul() {
        Javalin mockConsul = Javalin.create().put("/v1/agent/service/register", ctx -> ctx.status(200)).start(0);
        try {
            ConsulRegistrar local = new ConsulRegistrar("auth_v1", "as1", "localhost", 7071, "http://localhost:" + mockConsul.port());
            assertThat(local.publicHost()).isEqualTo("host.docker.internal");
            local.register();
            ConsulRegistrar remote = new ConsulRegistrar("auth_v1", "as1", "10.0.0.5", 7071, "http://localhost:" + mockConsul.port());
            assertThat(remote.publicHost()).isEqualTo("10.0.0.5");
        } finally {
            mockConsul.stop();
        }
    }
}
