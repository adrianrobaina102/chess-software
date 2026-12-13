package software.ulpgc.chess.architecture.model;

import java.util.Objects;

public record Match(
        String idMatch,
        String code,
        String idGame,
        String whitePlayerId,
        String blackPlayerId,
        MatchStatus status,
        MatchClock clock,
        String drawOfferedBy
) {
    public Match(String idMatch, String code, String idGame, String whitePlayerId, String blackPlayerId, MatchStatus status) {
        this(idMatch, code, idGame, whitePlayerId, blackPlayerId, status, null, null);
    }

    public Match(String idMatch, String code, String idGame, String whitePlayerId, String blackPlayerId, MatchStatus status, MatchClock clock) {
        this(idMatch, code, idGame, whitePlayerId, blackPlayerId, status, clock, null);
    }

    public Match withStatus(MatchStatus status) {
        return new Match(idMatch, code, idGame, whitePlayerId, blackPlayerId, status, clock, drawOfferedBy);
    }

    public Match withClock(MatchClock clock) {
        return new Match(idMatch, code, idGame, whitePlayerId, blackPlayerId, status, clock, drawOfferedBy);
    }

    public Match withDrawOfferedBy(String drawOfferedBy) {
        return new Match(idMatch, code, idGame, whitePlayerId, blackPlayerId, status, clock, drawOfferedBy);
    }

    public boolean hasPlayer(String playerId) {
        return playerId != null
                && !playerId.isBlank()
                && (Objects.equals(playerId, whitePlayerId) || Objects.equals(playerId, blackPlayerId));
    }
}
