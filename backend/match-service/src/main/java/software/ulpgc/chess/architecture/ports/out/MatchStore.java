package software.ulpgc.chess.architecture.ports.out;

import software.ulpgc.chess.architecture.model.Match;

import java.util.List;
import java.util.Optional;

public interface MatchStore extends AutoCloseable {
    void save(Match match);
    Optional<Match> findById(String idMatch);
    Optional<Match> findByCode(String code);
    List<Match> findByPlayerId(String playerId);
}
