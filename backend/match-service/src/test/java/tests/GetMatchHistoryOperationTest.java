package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.architecture.ports.out.MatchStore;
import software.ulpgc.chess.architecture.operations.match.GetMatchHistoryOperation;
import software.ulpgc.chess.architecture.operations.Output;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class GetMatchHistoryOperationTest {

    private MatchStore inMemoryStore(Map<String, Match> byId) {
        return new MatchStore() {
            @Override public void save(Match match) { byId.put(match.idMatch(), match); }
            @Override public Optional<Match> findById(String idMatch) { return Optional.ofNullable(byId.get(idMatch)); }
            @Override public Optional<Match> findByCode(String code) {
                return byId.values().stream().filter(m -> m.code().equals(code)).findFirst();
            }
            @Override public List<Match> findByPlayerId(String playerId) {
                return byId.values().stream()
                        .filter(m -> m.status() == MatchStatus.FINISHED)
                        .filter(m -> playerId.equals(m.whitePlayerId()) || playerId.equals(m.blackPlayerId()))
                        .toList();
            }
            @Override public void close() {}
        };
    }

    @Test
    @DisplayName("Debe devolver las partidas finalizadas del jugador")
    void shouldReturnFinishedMatchesForPlayer() {
        Map<String, Match> memory = new HashMap<>();
        memory.put("m1", new Match("m1", "AAA111", "g1", "p1", "p2", MatchStatus.FINISHED));
        memory.put("m2", new Match("m2", "BBB222", "g2", "p3", "p1", MatchStatus.FINISHED));
        memory.put("m3", new Match("m3", "CCC333", "g3", "p1", "p2", MatchStatus.PLAYING));
        GetMatchHistoryOperation operation = new GetMatchHistoryOperation(inMemoryStore(memory));

        Output<List<Match>> output = operation.execute("p1");

        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result()).hasSize(2);
    }

    @Test
    @DisplayName("Debe devolver 400 Bad Request si playerId está vacío")
    void shouldReturnBadRequestWhenPlayerIdBlank() {
        GetMatchHistoryOperation operation = new GetMatchHistoryOperation(inMemoryStore(new HashMap<>()));
        assertThat(operation.execute(" ").status()).isEqualTo(400);
    }
}
