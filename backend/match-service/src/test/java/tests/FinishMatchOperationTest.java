package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.input.FinishMatchInput;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.architecture.ports.out.MatchStore;
import software.ulpgc.chess.architecture.operations.match.FinishMatchOperation;
import software.ulpgc.chess.architecture.operations.Output;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class FinishMatchOperationTest {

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
    @DisplayName("Debe finalizar partida con ganador, actualizar stats de ambos jugadores y pasar a FINISHED")
    void shouldFinishMatchWithWinner() {
        Map<String, Match> memory = new HashMap<>();
        memory.put("m-1", new Match("m-1", "ABC123", "g-1", "p-white", "p-black", MatchStatus.PLAYING));
        Map<String, String> outcomes = new HashMap<>();
        FinishMatchOperation operation = new FinishMatchOperation(inMemoryStore(memory), m -> {}, outcomes::put);

        Output<Match> output = operation.execute(new FinishMatchInput("m-1", "p-white"));

        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result().status()).isEqualTo(MatchStatus.FINISHED);
        assertThat(memory.get("m-1").status()).isEqualTo(MatchStatus.FINISHED);
        assertThat(outcomes).containsEntry("p-white", "WIN").containsEntry("p-black", "LOSS");
    }

    @Test
    @DisplayName("Debe finalizar partida en empate si winner es null o vacío")
    void shouldFinishMatchAsDrawWhenWinnerEmpty() {
        Map<String, Match> memory = new HashMap<>();
        memory.put("m-1", new Match("m-1", "ABC123", "g-1", "p-white", "p-black", MatchStatus.PLAYING));
        Map<String, String> outcomes = new HashMap<>();
        FinishMatchOperation operation = new FinishMatchOperation(inMemoryStore(memory), m -> {}, outcomes::put);

        Output<Match> output = operation.execute(new FinishMatchInput("m-1", ""));

        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result().status()).isEqualTo(MatchStatus.FINISHED);
        assertThat(outcomes).containsEntry("p-white", "DRAW").containsEntry("p-black", "DRAW");
    }

    @Test
    @DisplayName("Debe devolver 400 si el ganador no pertenece a la partida o idMatch es vacío")
    void shouldReturnBadRequestOnInvalidInput() {
        Map<String, Match> memory = new HashMap<>();
        memory.put("m-1", new Match("m-1", "ABC123", "g-1", "p-white", "p-black", MatchStatus.PLAYING));
        FinishMatchOperation operation = new FinishMatchOperation(inMemoryStore(memory), m -> {}, (id, o) -> {});

        assertThat(operation.execute(new FinishMatchInput("", "p-white")).status()).isEqualTo(400);
        assertThat(operation.execute(new FinishMatchInput("m-1", "intruder")).status()).isEqualTo(400);
    }

    @Test
    @DisplayName("Debe devolver 404 si no existe o 409 si ya estaba finalizada")
    void shouldReturnNotFoundOrConflict() {
        Map<String, Match> memory = new HashMap<>();
        memory.put("m-1", new Match("m-1", "ABC123", "g-1", "p-white", "p-black", MatchStatus.FINISHED));
        FinishMatchOperation operation = new FinishMatchOperation(inMemoryStore(memory), m -> {}, (id, o) -> {});

        assertThat(operation.execute(new FinishMatchInput("unknown", null)).status()).isEqualTo(404);
        assertThat(operation.execute(new FinishMatchInput("m-1", null)).status()).isEqualTo(409);
    }
}
