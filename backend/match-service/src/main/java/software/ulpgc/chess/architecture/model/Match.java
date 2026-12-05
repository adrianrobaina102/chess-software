package software.ulpgc.chess.architecture.model;

public record Match(String idMatch, String code, String idGame, String whitePlayerId, String blackPlayerId, MatchStatus status, MatchClock clock){
    public Match(String idMatch, String code, String idGame, String whitePlayerId, String blackPlayerId, MatchStatus status) {
        this(idMatch, code, idGame, whitePlayerId, blackPlayerId, status, null);
    }
    public Match withStatus(MatchStatus status) {
        return new Match(idMatch, code, idGame, whitePlayerId, blackPlayerId, status, clock);
    }
    public Match withClock(MatchClock clock) {
        return new Match(idMatch, code, idGame, whitePlayerId, blackPlayerId, status, clock);
    }
}
