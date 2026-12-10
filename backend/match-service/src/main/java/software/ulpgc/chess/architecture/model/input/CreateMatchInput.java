package software.ulpgc.chess.architecture.model.input;

import software.ulpgc.chess.architecture.model.TimeControl;

public record CreateMatchInput(String whitePlayerId, TimeControl timeControl) {
}
