package software.ulpgc.chess.architecture.ports.out.events;

public interface GameObserver {
    void onGameUpdate(String idGame, String jsonPayload);
}
