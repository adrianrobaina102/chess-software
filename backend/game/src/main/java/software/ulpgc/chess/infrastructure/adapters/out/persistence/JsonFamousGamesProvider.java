package software.ulpgc.chess.infrastructure.adapters.out.persistence;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import software.ulpgc.chess.architecture.model.FamousGame;
import software.ulpgc.chess.architecture.ports.out.persistence.FamousGamesProvider;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

public class JsonFamousGamesProvider implements FamousGamesProvider {
    private static final Type LIST_TYPE = new TypeToken<List<FamousGame>>() {}.getType();

    private final Gson gson;
    private final String resourcePath;

    public JsonFamousGamesProvider(Gson gson, String resourcePath) {
        this.gson = gson;
        this.resourcePath = resourcePath;
    }

    @Override
    public List<FamousGame> loadAll() {
        return Optional.ofNullable(getClass().getResourceAsStream(resourcePath))
                .map(this::parseGames)
                .orElse(List.of());
    }

    private List<FamousGame> parseGames(InputStream stream) {
        try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return Optional.ofNullable(gson.<List<FamousGame>>fromJson(reader, LIST_TYPE))
                    .map(List::copyOf)
                    .orElse(List.of());
        } catch (IOException e) {
            throw new RuntimeException("Error loading famous games from " + resourcePath, e);
        }
    }
}
