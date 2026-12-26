package software.ulpgc.chess.architecture.model.input;

import software.ulpgc.chess.architecture.model.MatchOutcome;

public record UpdateStatsInput(String idPlayer, MatchOutcome outcome) {
}
