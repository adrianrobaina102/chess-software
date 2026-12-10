package software.ulpgc.chess.infrastructure.adapters.out.persistence;

import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqlPlayerStore;

public class SqliteDialect implements SqlPlayerStore.SqlDialect {
    private static final String CREATE_PLAYERS_TABLE = """
            CREATE TABLE IF NOT EXISTS players (
                id_player TEXT PRIMARY KEY,
                id_user TEXT NOT NULL UNIQUE,
                nickname TEXT NOT NULL,
                wins INTEGER NOT NULL DEFAULT 0,
                losses INTEGER NOT NULL DEFAULT 0,
                draws INTEGER NOT NULL DEFAULT 0
            )
            """;

    private static final String ADD_PLAYER = """
            INSERT INTO players (id_player, id_user, nickname, wins, losses, draws)
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT(id_player) DO UPDATE SET
                nickname = excluded.nickname,
                wins = excluded.wins,
                losses = excluded.losses,
                draws = excluded.draws
            """;
    private static final String FIND_BY_PLAYER_ID = "SELECT id_player, id_user, nickname, wins, losses, draws FROM players WHERE id_player = ?";
    private static final String FIND_BY_USER_ID = "SELECT id_player, id_user, nickname, wins, losses, draws FROM players WHERE id_user = ?";

    @Override
    public String createPlayersTable() {
        return CREATE_PLAYERS_TABLE;
    }

    @Override
    public String addPlayer() {
        return ADD_PLAYER;
    }

    @Override
    public String findByPlayerId() {
        return FIND_BY_PLAYER_ID;
    }

    @Override
    public String findByUserId() {
        return FIND_BY_USER_ID;
    }
}
