package software.ulpgc.chess.infrastructure.service;

import com.google.gson.Gson;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

public class ConsulRegistrar {
    private final String serviceName;
    private final String id;
    private final String host;
    private final int port;
    private final String consul;

    public ConsulRegistrar(String serviceName, String id, String host, int port, String consul) {
        this.serviceName = serviceName;
        this.id = id;
        this.host = host;
        this.port = port;
        this.consul = consul;
    }

    public void register() {
        try (HttpClient client = HttpClient.newHttpClient()) {
            client.sendAsync(requestWith(json()), HttpResponse.BodyHandlers.ofString());
        }
        System.out.println("Registered: " + id + " (" + serviceName + ") as " + publicHost() + ":" + port);
    }

    public String publicHost() {
        boolean local = "localhost".equals(host) || "127.0.0.1".equals(host) || "0.0.0.0".equals(host);
        return local ? "host.docker.internal" : host;
    }

    private HttpRequest requestWith(String json) {
        return HttpRequest.newBuilder(URI.create(consul).resolve("/v1/agent/service/register"))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
    }

    private String json() {
        String address = publicHost();
        return new Gson().toJson(Map.of(
                "ID", id,
                "Name", serviceName,
                "Address", address,
                "Port", port,
                "Check", Map.of("HTTP", "http://" + address + ":" + port + "/health", "Interval", "5s", "Timeout", "2s", "DeregisterCriticalServiceAfter", "10m")
        ));
    }
}
