package software.ulpgc.chess.architecture.ports.out;

import software.ulpgc.chess.architecture.model.GamePosition;

@FunctionalInterface
public interface GameListener {
    void onGameUpdated(String idGame, GamePosition gamePosition);
}
