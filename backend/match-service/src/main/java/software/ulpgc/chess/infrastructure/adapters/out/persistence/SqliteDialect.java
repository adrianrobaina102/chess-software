package software.ulpgc.chess.infrastructure.adapters.out.persistence;

import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqlMatchStore;

public class SqliteDialect implements SqlMatchStore.SqlDialect {
    private static final String CREATE_MATCHES_TABLE = """
            CREATE TABLE IF NOT EXISTS matches (
                idMatch TEXT PRIMARY KEY,
                code TEXT NOT NULL UNIQUE,
                idGame TEXT NOT NULL,
                whitePlayerId TEXT NOT NULL,
                blackPlayerId TEXT,
                status TEXT NOT NULL,
                whiteRemainingMs INTEGER,
                blackRemainingMs INTEGER,
                lastTurnStartedAt TEXT,
                drawOfferedBy TEXT
            )
            """;

    private static final String ADD_MATCH = """
            INSERT OR REPLACE INTO matches (idMatch, code, idGame, whitePlayerId, blackPlayerId, status, whiteRemainingMs, blackRemainingMs, lastTurnStartedAt, drawOfferedBy)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String FIND_BY_ID =
            "SELECT idMatch, code, idGame, whitePlayerId, blackPlayerId, status, whiteRemainingMs, blackRemainingMs, lastTurnStartedAt, drawOfferedBy FROM matches WHERE idMatch = ?";

    private static final String FIND_BY_CODE =
            "SELECT idMatch, code, idGame, whitePlayerId, blackPlayerId, status, whiteRemainingMs, blackRemainingMs, lastTurnStartedAt, drawOfferedBy FROM matches WHERE code = ?";

    private static final String FIND_BY_PLAYER_ID = """
            SELECT idMatch, code, idGame, whitePlayerId, blackPlayerId, status, whiteRemainingMs, blackRemainingMs, lastTurnStartedAt, drawOfferedBy
            FROM matches
            WHERE (whitePlayerId = ? OR blackPlayerId = ?) AND status = 'FINISHED'
            """;

    @Override
    public String createMatchesTable() {
        return CREATE_MATCHES_TABLE;
    }

    @Override
    public String addMatch() {
        return ADD_MATCH;
    }

    @Override
    public String findById() {
        return FIND_BY_ID;
    }

    @Override
    public String findByCode() {
        return FIND_BY_CODE;
    }

    @Override
    public String findByPlayerId() {
        return FIND_BY_PLAYER_ID;
    }
}
