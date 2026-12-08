package software.ulpgc.chess.architecture.ports.out;

import software.ulpgc.chess.architecture.model.GamePosition;

public interface GameObservable {
    void notifyObservers(String idGame, GamePosition gamePosition);
    void addObserver(String idGame, GameObserver observer);
    void removeObserver(String idGame, GameObserver observer);
}
