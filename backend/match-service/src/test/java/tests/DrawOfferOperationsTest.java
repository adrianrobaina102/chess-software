package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchClock;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.architecture.model.PlayerColor;
import software.ulpgc.chess.architecture.model.input.OfferDrawInput;
import software.ulpgc.chess.architecture.model.input.RespondDrawInput;
import software.ulpgc.chess.architecture.model.input.TickClockInput;
import software.ulpgc.chess.architecture.operations.Output;
import software.ulpgc.chess.architecture.operations.clock.TickMatchClockOperation;
import software.ulpgc.chess.architecture.operations.draw.OfferDrawOperation;
import software.ulpgc.chess.architecture.operations.draw.RespondDrawOperation;
import software.ulpgc.chess.architecture.operations.match.FinishMatchOperation;
import software.ulpgc.chess.architecture.ports.out.MatchStore;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

public class DrawOfferOperationsTest {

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
    @DisplayName("Ofrecer tablas en sala PLAYING guarda drawOfferedBy y notifica")
    void shouldOfferDrawAndNotify() {
        Map<String, Match> memory = new HashMap<>();
        memory.put("m-1", new Match("m-1", "ABC123", "g-1", "p-w", "p-b", MatchStatus.PLAYING));
        AtomicReference<Match> notified = new AtomicReference<>();
        OfferDrawOperation op = new OfferDrawOperation(inMemoryStore(memory), notified::set);

        Output<Match> output = op.execute(new OfferDrawInput("m-1", "p-w"));

        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result().drawOfferedBy()).isEqualTo("p-w");
        assertThat(notified.get()).isEqualTo(output.result());
    }

    @Test
    @DisplayName("Aceptar tablas finaliza la partida en tablas y registra DRAW en ambos jugadores")
    void shouldAcceptDrawAndFinishMatch() {
        Map<String, Match> memory = new HashMap<>();
        memory.put("m-1", new Match("m-1", "ABC123", "g-1", "p-w", "p-b", MatchStatus.PLAYING, null, "p-w"));
        MatchStore store = inMemoryStore(memory);
        List<String> statsUpdates = new ArrayList<>();
        FinishMatchOperation finishOp = new FinishMatchOperation(store, m -> {}, (id, res) -> statsUpdates.add(id + ":" + res));
        RespondDrawOperation respondOp = new RespondDrawOperation(store, m -> {}, finishOp);

        Output<Match> output = respondOp.execute(new RespondDrawInput("m-1", "p-b", true));

        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result().status()).isEqualTo(MatchStatus.FINISHED);
        assertThat(output.result().drawOfferedBy()).isNull();
        assertThat(statsUpdates).containsExactlyInAnyOrder("p-w:DRAW", "p-b:DRAW");
    }

    @Test
    @DisplayName("Rechazar tablas limpia drawOfferedBy y mantiene la partida PLAYING")
    void shouldRejectDrawAndKeepPlaying() {
        Map<String, Match> memory = new HashMap<>();
        memory.put("m-1", new Match("m-1", "ABC123", "g-1", "p-w", "p-b", MatchStatus.PLAYING, null, "p-w"));
        MatchStore store = inMemoryStore(memory);
        FinishMatchOperation finishOp = new FinishMatchOperation(store, m -> {}, (id, res) -> {});
        RespondDrawOperation respondOp = new RespondDrawOperation(store, m -> {}, finishOp);

        Output<Match> output = respondOp.execute(new RespondDrawInput("m-1", "p-b", false));

        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result().status()).isEqualTo(MatchStatus.PLAYING);
        assertThat(output.result().drawOfferedBy()).isNull();
    }

    @Test
    @DisplayName("No se puede responder a la propia oferta de tablas")
    void shouldRejectSelfResponse() {
        Map<String, Match> memory = new HashMap<>();
        memory.put("m-1", new Match("m-1", "ABC123", "g-1", "p-w", "p-b", MatchStatus.PLAYING, null, "p-w"));
        MatchStore store = inMemoryStore(memory);
        FinishMatchOperation finishOp = new FinishMatchOperation(store, m -> {}, (id, res) -> {});
        RespondDrawOperation respondOp = new RespondDrawOperation(store, m -> {}, finishOp);

        Output<Match> output = respondOp.execute(new RespondDrawInput("m-1", "p-w", true));

        assertThat(output.status()).isEqualTo(409);
    }

    @Test
    @DisplayName("Mover pieza (TickMatchClockOperation) caduca automáticamente la oferta de tablas")
    void shouldClearDrawOfferWhenClockTicks() {
        Map<String, Match> memory = new HashMap<>();
        MatchClock clock = new MatchClock(300_000L, 300_000L, Instant.now().minusSeconds(2));
        memory.put("m-1", new Match("m-1", "ABC123", "g-1", "p-w", "p-b", MatchStatus.PLAYING, clock, "p-w"));
        TickMatchClockOperation tickOp = new TickMatchClockOperation(inMemoryStore(memory), m -> {});

        Output<Match> output = tickOp.execute(new TickClockInput("m-1", PlayerColor.BLACK));

        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result().drawOfferedBy()).isNull();
    }
}
