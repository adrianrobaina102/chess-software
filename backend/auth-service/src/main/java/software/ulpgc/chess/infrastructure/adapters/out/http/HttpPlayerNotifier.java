package software.ulpgc.chess.infrastructure.adapters.out.http;

import com.google.gson.Gson;
import software.ulpgc.chess.architecture.model.User;
import software.ulpgc.chess.architecture.ports.out.UserRegisteredListener;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

public class HttpPlayerNotifier implements UserRegisteredListener {
    private final HttpClient httpClient;
    private final Gson gson;
    private final String playerServiceUrl;

    public HttpPlayerNotifier(HttpClient httpClient, Gson gson, String playerServiceUrl) {
        this.httpClient = httpClient;
        this.gson = gson;
        this.playerServiceUrl = playerServiceUrl;
    }

    @Override
    public void onUserRegistered(User user) {
        httpClient.sendAsync(requestWith(user), HttpResponse.BodyHandlers.ofString())
                .exceptionally(ex -> {
                    System.err.println("No se pudo notificar a player-service: " + ex.getMessage());
                    return null;
                });
    }

    private HttpRequest requestWith(User user) {
        String body = gson.toJson(Map.of(
                "idUser", user.idUser(),
                "nickname", user.username()
        ));
        return HttpRequest.newBuilder(URI.create(playerServiceUrl + "/api/players"))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .build();
    }
}
