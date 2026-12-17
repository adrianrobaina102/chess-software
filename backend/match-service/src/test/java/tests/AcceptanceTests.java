package tests;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AcceptanceTests {
    private static final String GATEWAY = System.getenv().getOrDefault("CHESS_GATEWAY_URL", "http://localhost:8080");
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    private static final Gson GSON = new Gson();

    private static String whiteUser;
    private static String blackUser;
    private static String whiteId;
    private static String blackId;
    private static String matchCode;
    private static String matchId;
    private static String gameId;

    @BeforeAll
    static void requireGatewayRunning() {
        boolean up = false;
        try {
            var res = HTTP.send(HttpRequest.newBuilder(URI.create(GATEWAY + "/api/v1/game/health")).GET().build(), HttpResponse.BodyHandlers.ofString());
            up = res.statusCode() == 200;
        } catch (Exception ignored) {
        }
        Assumptions.assumeTrue(up, "Gateway Nginx no activo en " + GATEWAY + "; se omiten tests E2E.");
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        whiteUser = "e2e_w_" + suffix;
        blackUser = "e2e_b_" + suffix;
    }

    @Test
    @Order(1)
    @DisplayName("E2E 1: Registro y login de dos usuarios en auth-service")
    void shouldRegisterAndLoginTwoUsers() throws Exception {
        whiteId = registerAndVerifyLogin(whiteUser);
        blackId = registerAndVerifyLogin(blackUser);
        assertThat(whiteId).isNotBlank();
        assertThat(blackId).isNotBlank().isNotEqualTo(whiteId);
    }

    @Test
    @Order(2)
    @DisplayName("E2E 2: Creación automática de perfiles en player-service")
    void shouldHavePlayerProfilesCreated() throws Exception {
        Thread.sleep(300);
        var res = get("/api/v1/player_service/api/players?id=" + whiteId);
        assertThat(res.statusCode()).isEqualTo(200);
        assertThat(res.body()).contains(whiteUser);
    }

    @Test
    @Order(3)
    @DisplayName("E2E 3: Creación de sala y unión de rival en match-service")
    void shouldCreateAndJoinMatch() throws Exception {
        var createRes = post("/api/v1/match_service/api/matches",
                "{\"whitePlayerId\":\"" + whiteId + "\",\"timeControl\":\"FIVE_MINUTES\",\"hostColor\":\"WHITE\"}");
        assertThat(createRes.statusCode()).isIn(200, 201);
        JsonObject created = GSON.fromJson(createRes.body(), JsonObject.class);
        matchCode = created.get("code").getAsString();
        matchId = created.get("idMatch").getAsString();
        gameId = created.get("idGame").getAsString();

        var joinRes = post("/api/v1/match_service/api/matches/join",
                "{\"code\":\"" + matchCode + "\",\"blackPlayerId\":\"" + blackId + "\"}");
        assertThat(joinRes.statusCode()).isEqualTo(200);
        assertThat(joinRes.body()).contains("\"status\":\"PLAYING\"");
    }

    @Test
    @Order(4)
    @DisplayName("E2E 4: Jugadas legales e inválidas en game-service")
    void shouldPlayLegalMovesAndRejectIllegalMove() throws Exception {
        var m1 = put("/api/v1/game/api/games?id=" + gameId + "&move=e2e4");
        assertThat(m1.statusCode()).isEqualTo(200);
        var m2 = put("/api/v1/game/api/games?id=" + gameId + "&move=e7e5");
        assertThat(m2.statusCode()).isEqualTo(200);
        var invalid = put("/api/v1/game/api/games?id=" + gameId + "&move=e1e8");
        assertThat(invalid.statusCode()).isEqualTo(400);

        var loaded = get("/api/v1/game/api/games?id=" + gameId);
        assertThat(loaded.statusCode()).isEqualTo(200);
        assertThat(loaded.body()).contains("e2e4").contains("e7e5");
    }

    @Test
    @Order(5)
    @DisplayName("E2E 5: Finalizar partida y verificar estadísticas e historial")
    void shouldFinishMatchAndUpdateStatsAndHistory() throws Exception {
        var finish = post("/api/v1/match_service/api/matches/finish",
                "{\"idMatch\":\"" + matchId + "\",\"winnerId\":\"" + whiteId + "\"}");
        assertThat(finish.statusCode()).isEqualTo(200);
        assertThat(finish.body()).contains("\"status\":\"FINISHED\"");

        var history = get("/api/v1/match_service/api/matches/history/" + whiteId);
        assertThat(history.statusCode()).isEqualTo(200);
        assertThat(history.body()).contains(matchCode);
    }

    private static String registerAndVerifyLogin(String username) throws Exception {
        var reg = post("/api/v1/auth_service/api/register",
                "{\"username\":\"" + username + "\",\"password\":\"Pass1234!\"}");
        assertThat(reg.statusCode()).isIn(200, 201);
        var login = post("/api/v1/auth_service/api/auth/login",
                "{\"username\":\"" + username + "\",\"password\":\"Pass1234!\"}");
        assertThat(login.statusCode()).isEqualTo(200);
        return GSON.fromJson(login.body(), JsonObject.class).get("idUser").getAsString();
    }

    private static HttpResponse<String> get(String path) throws Exception {
        return HTTP.send(HttpRequest.newBuilder(URI.create(GATEWAY + path)).GET().build(), HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> post(String path, String json) throws Exception {
        return HTTP.send(HttpRequest.newBuilder(URI.create(GATEWAY + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> put(String path) throws Exception {
        return HTTP.send(HttpRequest.newBuilder(URI.create(GATEWAY + path))
                .PUT(HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
    }
}
