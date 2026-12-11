package software.ulpgc.chess.infrastructure.adapters.out.persistence;

import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqlGameStore;

public class SqliteDialect implements SqlGameStore.SqlDialect {

    private static final String CREATE_GAME_TABLE = """
            CREATE TABLE IF NOT EXISTS games (
                id_game TEXT PRIMARY KEY,
                fen TEXT NOT NULL
            )
            """;

    private static final String CREATE_GAME_MOVES_TABLE = """
            CREATE TABLE IF NOT EXISTS game_moves (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                id_game TEXT NOT NULL,
                uci TEXT NOT NULL,
                FOREIGN KEY (id_game) REFERENCES games(id_game) ON DELETE CASCADE
            )
            """;

    private static final String ADD_GAME = """
            INSERT INTO games (id_game, fen)
            VALUES (?, ?)
            ON CONFLICT(id_game) DO UPDATE SET fen = excluded.fen
            """;

    private static final String ADD_GAME_MOVES = """
            INSERT INTO game_moves (id_game, uci)
            VALUES (?, ?)
            """;

    private static final String LOAD_MOVES_BY_ID = """
            SELECT uci
            FROM game_moves
            WHERE id_game = ?
            ORDER BY id ASC
            """;

    private static final String LOAD_GAME_BY_ID = """
            SELECT fen
            FROM games
            WHERE id_game = ?
            """;

    @Override
    public String createGameTable() {
        return CREATE_GAME_TABLE;
    }

    @Override
    public String createGameMovesTable() {
        return CREATE_GAME_MOVES_TABLE;
    }

    @Override
    public String addGame() {
        return ADD_GAME;
    }

    @Override
    public String addGameMoves() {
        return ADD_GAME_MOVES;
    }

    @Override
    public String loadMovesById() {
        return LOAD_MOVES_BY_ID;
    }

    @Override
    public String loadGameById() {
        return LOAD_GAME_BY_ID;
    }
}
