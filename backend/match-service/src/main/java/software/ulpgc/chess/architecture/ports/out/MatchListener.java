package software.ulpgc.chess.architecture.ports.out;

import software.ulpgc.chess.architecture.model.Match;

public interface MatchListener {
    void onMatchUpdated(Match match);
}
