package software.ulpgc.chess.infrastructure.dialect;

import software.ulpgc.chess.infrastructure.adapters.SqlMatchStore;

public class SqliteDialect implements SqlMatchStore.SqlDialect {
    @Override
    public String createMatchesTable() {
        return """
                CREATE TABLE IF NOT EXISTS matches (
                    idMatch TEXT PRIMARY KEY,
                    code TEXT NOT NULL UNIQUE,
                    idGame TEXT NOT NULL,
                    whitePlayerId TEXT NOT NULL,
                    blackPlayerId TEXT,
                    status TEXT NOT NULL
                )
                """;
    }

    @Override
    public String addMatch() {
        return """
                INSERT OR REPLACE INTO matches (idMatch, code, idGame, whitePlayerId, blackPlayerId, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
    }

    @Override
    public String findById() {
        return "SELECT idMatch, code, idGame, whitePlayerId, blackPlayerId, status FROM matches WHERE idMatch = ?";
    }

    @Override
    public String findByCode() {
        return "SELECT idMatch, code, idGame, whitePlayerId, blackPlayerId, status FROM matches WHERE code = ?";
    }
}
