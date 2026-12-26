package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchClock;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.architecture.model.PlayerColor;
import software.ulpgc.chess.architecture.model.input.TickClockInput;
import software.ulpgc.chess.architecture.operations.Output;
import software.ulpgc.chess.architecture.operations.clock.TickMatchClockOperation;
import software.ulpgc.chess.architecture.ports.out.MatchStore;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

public class TickMatchClockOperationTest {

    private MatchStore inMemoryStore(Map<String, Match> byId) {
        return new MatchStore() {
            @Override public void save(Match match) { byId.put(match.idMatch(), match); }
            @Override public Optional<Match> findById(String idMatch) { return Optional.ofNullable(byId.get(idMatch)); }
            @Override public Optional<Match> findByCode(String code) {
                return byId.values().stream().filter(m -> m.code().equals(code)).findFirst();
            }
            @Override public List<Match> findByPlayerId(String playerId) { return List.of(); }
            @Override public void close() {}
        };
    }

    @Test
    @DisplayName("Debe descontar tiempo al jugador activo y notificar al listener")
    void shouldTickActiveSideAndNotify() {
        Map<String, Match> memory = new HashMap<>();
        MatchClock initialClock = new MatchClock(300_000L, 300_000L, Instant.now().minusSeconds(5));
        memory.put("m-1", new Match("m-1", "ABC123", "g-1", "p-w", "p-b", MatchStatus.PLAYING, initialClock));
        AtomicReference<Match> notified = new AtomicReference<>();
        TickMatchClockOperation operation = new TickMatchClockOperation(inMemoryStore(memory), notified::set);

        Output<Match> output = operation.execute(new TickClockInput("m-1", PlayerColor.WHITE));

        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result().clock().whiteRemainingMs()).isLessThan(300_000L);
        assertThat(output.result().clock().blackRemainingMs()).isEqualTo(300_000L);
        assertThat(notified.get()).isEqualTo(output.result());
    }

    @Test
    @DisplayName("Debe devolver 400, 404 y 409 ante entradas inválidas o sala no activa")
    void shouldReturnErrorStatusesWhenInvalid() {
        Map<String, Match> memory = new HashMap<>();
        memory.put("m-wait", new Match("m-wait", "AAA111", "g-1", "p-w", "", MatchStatus.WAITING));
        TickMatchClockOperation operation = new TickMatchClockOperation(inMemoryStore(memory), m -> {});

        assertThat(operation.execute(null).status()).isEqualTo(400);
        assertThat(operation.execute(new TickClockInput(" ", PlayerColor.WHITE)).status()).isEqualTo(400);
        assertThat(operation.execute(new TickClockInput("unknown", PlayerColor.WHITE)).status()).isEqualTo(404);
        assertThat(operation.execute(new TickClockInput("m-wait", PlayerColor.WHITE)).status()).isEqualTo(409);
    }
}
