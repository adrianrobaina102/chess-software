package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.architecture.ports.out.MatchStore;
import software.ulpgc.chess.architecture.operations.match.GetMatchOperation;
import software.ulpgc.chess.architecture.operations.Output;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class GetMatchOperationTest {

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
    @DisplayName("Debe encontrar la sala por idMatch o por code")
    void shouldFindMatchByIdOrCode() {
        Map<String, Match> memory = new HashMap<>();
        Match match = new Match("m-1", "ABC123", "g-1", "p-white", null, MatchStatus.WAITING);
        memory.put("m-1", match);
        GetMatchOperation operation = new GetMatchOperation(inMemoryStore(memory));

        Output<Match> byId = operation.execute("m-1");
        Output<Match> byCode = operation.execute("ABC123");

        assertThat(byId.status()).isEqualTo(200);
        assertThat(byId.result()).isEqualTo(match);
        assertThat(byCode.status()).isEqualTo(200);
        assertThat(byCode.result()).isEqualTo(match);
    }

    @Test
    @DisplayName("Debe devolver 400 si el parámetro viene vacío y 404 si no existe")
    void shouldReturnBadRequestOrNotFound() {
        GetMatchOperation operation = new GetMatchOperation(inMemoryStore(new HashMap<>()));

        assertThat(operation.execute("").status()).isEqualTo(400);
        assertThat(operation.execute("missing").status()).isEqualTo(404);
    }
}
