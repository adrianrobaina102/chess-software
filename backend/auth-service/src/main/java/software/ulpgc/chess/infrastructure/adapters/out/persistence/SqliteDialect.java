package software.ulpgc.chess.infrastructure.adapters.out.persistence;

import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqlUserStore;

public class SqliteDialect implements SqlUserStore.SqlDialect {
    @Override
    public String createPeopleTable() {
        return """
                CREATE TABLE IF NOT EXISTS users (
                    id TEXT PRIMARY KEY,
                    username TEXT NOT NULL UNIQUE,
                    password_hash TEXT NOT NULL
                )
                """;
    }

    @Override
    public String addPerson() {
        return "INSERT INTO users (id, username, password_hash) VALUES (?, ?, ?)";
    }

    @Override
    public String loadById() {
        return "SELECT id, username, password_hash FROM users WHERE username = ?";
    }

    @Override
    public String loadAll() {
        return "SELECT id, username, password_hash FROM users";
    }
}
