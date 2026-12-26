package software.ulpgc.chess.infrastructure.adapters.out.http;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import software.ulpgc.chess.architecture.ports.out.GameServiceClient;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class HttpGameServiceClient implements GameServiceClient {
    private final HttpClient client;
    private final Gson gson;
    private final String url;

    public HttpGameServiceClient(HttpClient client, Gson gson, String url) {
        this.client = client;
        this.gson = gson;
        this.url = url;
    }

    @Override
    public String createGame() {
        try {
            HttpResponse<String> response = client.send(requestWith(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new RuntimeException("Error creating game. Status code: " + response.statusCode());
            }
            JsonObject jsonResponse = gson.fromJson(response.body(), JsonObject.class);
            return jsonResponse.get("idGame").getAsString();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private HttpRequest requestWith() {
        return HttpRequest.newBuilder(URI.create(url + "/api/games"))
                .timeout(Duration.ofSeconds(5))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
    }
}
