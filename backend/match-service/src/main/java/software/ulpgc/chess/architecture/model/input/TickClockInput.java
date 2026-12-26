package software.ulpgc.chess.architecture.model.input;

import software.ulpgc.chess.architecture.model.PlayerColor;

public record TickClockInput(String idMatch, PlayerColor activeSide) {
}
