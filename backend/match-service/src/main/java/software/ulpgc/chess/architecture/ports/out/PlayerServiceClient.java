package software.ulpgc.chess.architecture.ports.out;

public interface PlayerServiceClient {
    void updateStats(String idPlayer, String outcome);
}
