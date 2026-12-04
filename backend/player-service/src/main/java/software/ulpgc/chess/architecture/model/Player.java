package software.ulpgc.chess.architecture.model;

public record Player(String idPlayer, String idUser, String nickname, Stats stats) {
    public Player withOutcome(MatchOutcome outcome) {
        return new Player(idPlayer, idUser, nickname, stats.apply(outcome));
    }
}
