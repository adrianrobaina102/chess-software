package software.ulpgc.chess.infrastructure.service;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.http.staticfiles.Location;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;

public class WebService {
    private final String host;
    private final int port;
    private final Consumer<Javalin> endpointSetup;
    private final ConsulRegistrar registrar;

    public WebService(String serviceName, String id, String host, int port, String consul, Consumer<Javalin> endpointSetup) {
        this.host = host;
        this.port = port;
        this.endpointSetup = endpointSetup;
        this.registrar = new ConsulRegistrar(serviceName, id, host, port, consul);
    }

    public void start() {
        Javalin app = Javalin.create(this::init);
        app.get("/health", this::health);
        endpointSetup.accept(app);
        app.start(host, port);
        registrar.register();
    }

    private void init(JavalinConfig config) {
        config.bundledPlugins.enableCors(cors -> cors.addRule(it -> it.anyHost()));
        String frontendPath = resolveFrontendPath();
        if (Files.isDirectory(Path.of(frontendPath))) {
            config.staticFiles.add(frontendPath, Location.EXTERNAL);
        }
    }

    private String resolveFrontendPath() {
        if (Files.isDirectory(Path.of("frontend"))) return "frontend";
        if (Files.isDirectory(Path.of("../../frontend"))) return "../../frontend";
        return "frontend";
    }

    private void health(Context context) {
        context.result("OK");
    }
}
