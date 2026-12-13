package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.input.JoinMatchInput;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.architecture.ports.out.MatchStore;
import software.ulpgc.chess.architecture.operations.match.JoinMatchOperation;
import software.ulpgc.chess.architecture.operations.Output;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class JoinMatchOperationTest {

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
    @DisplayName("Debe unir al jugador negro, pasar a PLAYING y notificar")
    void shouldJoinWaitingMatch() {
        Map<String, Match> memory = new HashMap<>();
        memory.put("m-1", new Match("m-1", "ABC123", "g-1", "p-white", null, MatchStatus.WAITING));
        MatchStore store = inMemoryStore(memory);
        JoinMatchOperation operation = new JoinMatchOperation(store, store::save);

        Output<Match> output = operation.execute(new JoinMatchInput("ABC123", "p-black"));

        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result().blackPlayerId()).isEqualTo("p-black");
        assertThat(output.result().status()).isEqualTo(MatchStatus.PLAYING);
    }

    @Test
    @DisplayName("Debe permitir reconectar al jugador que ya pertenece a la partida en PLAYING")
    void shouldAllowParticipantToReconnect() {
        Map<String, Match> memory = new HashMap<>();
        memory.put("m-1", new Match("m-1", "ABC123", "g-1", "p-white", "p-black", MatchStatus.PLAYING));
        MatchStore store = inMemoryStore(memory);
        JoinMatchOperation operation = new JoinMatchOperation(store, m -> {});

        Output<Match> reconnectBlack = operation.execute(new JoinMatchInput("ABC123", "p-black"));
        Output<Match> intruder = operation.execute(new JoinMatchInput("ABC123", "intruder"));

        assertThat(reconnectBlack.status()).isEqualTo(200);
        assertThat(intruder.status()).isEqualTo(409);
    }

    @Test
    @DisplayName("Debe devolver 400, 404 o 409 en casos de error al unirse")
    void shouldHandleJoinErrors() {
        Map<String, Match> memory = new HashMap<>();
        memory.put("m-1", new Match("m-1", "FULL01", "g-1", "p-white", "p-black", MatchStatus.PLAYING));
        MatchStore store = inMemoryStore(memory);
        JoinMatchOperation operation = new JoinMatchOperation(store, store::save);

        assertThat(operation.execute(null).status()).isEqualTo(400);
        assertThat(operation.execute(new JoinMatchInput("NOPE", "p-2")).status()).isEqualTo(404);
        assertThat(operation.execute(new JoinMatchInput("FULL01", "p-3")).status()).isEqualTo(409);
    }

    @Test
    @DisplayName("Debe asignar blancas al rival si el creador eligió negras e impedir unirse a sí mismo")
    void shouldAssignWhiteWhenHostChoseBlack() {
        Map<String, Match> memory = new HashMap<>();
        memory.put("m-2", new Match("m-2", "BLK123", "g-2", "", "host-black", MatchStatus.WAITING));
        MatchStore store = inMemoryStore(memory);
        JoinMatchOperation operation = new JoinMatchOperation(store, m -> {});

        assertThat(operation.execute(new JoinMatchInput("BLK123", "host-black")).status()).isEqualTo(409);

        Output<Match> joined = operation.execute(new JoinMatchInput("BLK123", "guest-white"));
        assertThat(joined.status()).isEqualTo(200);
        assertThat(joined.result().whitePlayerId()).isEqualTo("guest-white");
        assertThat(joined.result().blackPlayerId()).isEqualTo("host-black");
        assertThat(joined.result().status()).isEqualTo(MatchStatus.PLAYING);
    }
}
