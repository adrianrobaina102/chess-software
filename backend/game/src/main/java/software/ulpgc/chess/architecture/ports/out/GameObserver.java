package software.ulpgc.chess.architecture.ports.out;

public interface GameObserver {
    void onGameUpdate(String idGame, String jsonPayload);
}
