package software.ulpgc.chess.architecture.model;

public record Match(String idMatch, String code, String idGame, String whitePlayerId, String blackPlayerId, MatchStatus status){
}
