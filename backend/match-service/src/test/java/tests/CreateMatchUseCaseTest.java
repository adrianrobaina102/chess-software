package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.CreateMatchInput;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.architecture.model.TimeControl;
import software.ulpgc.chess.architecture.ports.MatchStore;
import software.ulpgc.chess.architecture.usecases.CreateMatchUseCase;
import software.ulpgc.chess.architecture.usecases.Output;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

public class CreateMatchUseCaseTest {

    private MatchStore inMemoryStore(Map<String, Match> byId) {
        return new MatchStore() {
            @Override public void save(Match match) { byId.put(match.idMatch(), match); }
            @Override public Optional<Match> findById(String idMatch) { return Optional.ofNullable(byId.get(idMatch)); }
            @Override public Optional<Match> findByCode(String code) {
                return byId.values().stream().filter(m -> m.code().equals(code)).findFirst();
            }
            @Override public java.util.List<Match> findByPlayerId(String playerId) { return java.util.List.of(); }
            @Override public void close() {}
        };
    }

    @Test
    @DisplayName("Debe crear una sala WAITING con idGame y notificar al MatchListener")
    void shouldCreateMatchAndNotifyListener() {
        Map<String, Match> memory = new HashMap<>();
        MatchStore store = inMemoryStore(memory);
        AtomicReference<Match> notified = new AtomicReference<>();
        CreateMatchUseCase useCase = new CreateMatchUseCase(
                store,
                () -> "game-123",
                match -> {
                    store.save(match);
                    notified.set(match);
                }
        );

        Output<Match> output = useCase.execute(new CreateMatchInput("player-white", TimeControl.TEN_MINUTES));

        assertThat(output.status()).isEqualTo(201);
        assertThat(output.result().idGame()).isEqualTo("game-123");
        assertThat(output.result().whitePlayerId()).isEqualTo("player-white");
        assertThat(output.result().blackPlayerId()).isBlank();
        assertThat(output.result().status()).isEqualTo(MatchStatus.WAITING);
        assertThat(output.result().code()).isNotBlank();
        assertThat(notified.get()).isEqualTo(output.result());
    }

    @Test
    @DisplayName("Debe devolver 400 Bad Request si falta whitePlayerId")
    void shouldReturnBadRequestWhenPlayerIdMissing() {
        CreateMatchUseCase useCase = new CreateMatchUseCase(
                inMemoryStore(new HashMap<>()), () -> "g-1", match -> {}
        );

        assertThat(useCase.execute(null).status()).isEqualTo(400);
        assertThat(useCase.execute(new CreateMatchInput(" ", null)).status()).isEqualTo(400);
    }
}
