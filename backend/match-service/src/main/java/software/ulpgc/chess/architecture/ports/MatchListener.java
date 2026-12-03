package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Match;

public interface MatchListener {
    void onMatchUpdated(Match match);
}
