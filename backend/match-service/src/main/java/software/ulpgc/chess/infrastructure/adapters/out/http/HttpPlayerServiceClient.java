package software.ulpgc.chess.infrastructure.adapters.out.http;

import com.google.gson.Gson;
import software.ulpgc.chess.architecture.ports.out.PlayerServiceClient;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class HttpPlayerServiceClient implements PlayerServiceClient {
    private final HttpClient client;
    private final Gson gson;
    private final String url;

    public HttpPlayerServiceClient(HttpClient client, Gson gson, String url) {
        this.client = client;
        this.gson = gson;
        this.url = url;
    }

    @Override
    public void updateStats(String idPlayer, String outcome) {
        try {
            HttpResponse<String> response = client.send(requestWith(idPlayer, outcome), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 404) {
                System.err.println("Aviso: jugador no encontrado en player-service al actualizar stats: " + idPlayer);
                return;
            }
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new RuntimeException("Error updating player stats. Status code: " + response.statusCode());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private HttpRequest requestWith(String idPlayer, String outcome) {
        String encodedId = URLEncoder.encode(idPlayer, StandardCharsets.UTF_8);
        String encodedOutcome = URLEncoder.encode(outcome.toUpperCase(), StandardCharsets.UTF_8);
        return HttpRequest.newBuilder(URI.create(url + "/api/players/stats?id=" + encodedId + "&outcome=" + encodedOutcome))
                .timeout(Duration.ofSeconds(5))
                .PUT(HttpRequest.BodyPublishers.noBody())
                .build();
    }
}
