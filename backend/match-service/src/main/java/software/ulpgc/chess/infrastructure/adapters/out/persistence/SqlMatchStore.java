package software.ulpgc.chess.infrastructure.adapters.out.persistence;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchClock;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.architecture.ports.MatchStore;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqlMatchStore implements MatchStore {
    private final Connection connection;
    private final SqlDialect dialect;
    private final Statement statement;
    private final PreparedStatement loadByIdStatement;
    private final PreparedStatement loadByCodeStatement;
    private final PreparedStatement loadByPlayerIdStatement;
    private final PreparedStatement addMatchStatement;

    public SqlMatchStore(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.connection.setAutoCommit(false);
        this.statement = connection.createStatement();
        this.statement.execute(dialect.createMatchesTable());
        ensureDrawColumnExists();
        this.loadByIdStatement = connection.prepareStatement(dialect.findById());
        this.loadByCodeStatement = connection.prepareStatement(dialect.findByCode());
        this.addMatchStatement = connection.prepareStatement(dialect.addMatch());
        this.loadByPlayerIdStatement = connection.prepareStatement(dialect.findByPlayerId());
    }

    @Override
    public void save(Match match) {
        try {
            addMatchStatement.setString(1, match.idMatch());
            addMatchStatement.setString(2, match.code());
            addMatchStatement.setString(3, match.idGame());
            addMatchStatement.setString(4, match.whitePlayerId());
            addMatchStatement.setString(5, match.blackPlayerId());
            addMatchStatement.setString(6, String.valueOf(match.status()));
            saveClock(match.clock());
            addMatchStatement.setString(10, match.drawOfferedBy());
            addMatchStatement.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Match> findById(String idMatch) {
        try {
            loadByIdStatement.setString(1, idMatch);
            try (ResultSet resultSet = loadByIdStatement.executeQuery()) {
                return resultSet.next() ? Optional.of(toMatch(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Match> findByCode(String code) {
        try {
            loadByCodeStatement.setString(1, code);
            try (ResultSet resultSet = loadByCodeStatement.executeQuery()) {
                return resultSet.next() ? Optional.of(toMatch(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Match> findByPlayerId(String playerId) {
        try {
            loadByPlayerIdStatement.setString(1, playerId);
            loadByPlayerIdStatement.setString(2, playerId);
            List<Match> matches = new ArrayList<>();
            try (ResultSet resultSet = loadByPlayerIdStatement.executeQuery()) {
                while (resultSet.next()) {
                    matches.add(toMatch(resultSet));
                }
            }
            return matches;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void close() {
        try {
            addMatchStatement.close();
            loadByIdStatement.close();
            loadByCodeStatement.close();
            statement.close();
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void saveClock(MatchClock clock) throws SQLException {
        if (clock == null) {
            addMatchStatement.setNull(7, Types.INTEGER);
            addMatchStatement.setNull(8, Types.INTEGER);
            addMatchStatement.setNull(9, Types.VARCHAR);
            return;
        }
        addMatchStatement.setLong(7, clock.whiteRemainingMs());
        addMatchStatement.setLong(8, clock.blackRemainingMs());
        addMatchStatement.setString(9, clock.lastTurnStartedAt() != null ? clock.lastTurnStartedAt().toString() : null);
    }

    private void ensureDrawColumnExists() {
        try {
            this.statement.execute("ALTER TABLE matches ADD COLUMN drawOfferedBy TEXT");
        } catch (SQLException ignored) {
            // La columna ya existe en tablas nuevas o ya migradas
        }
    }

    private Match toMatch(ResultSet resultSet) throws SQLException {
        return new Match(
                resultSet.getString("idMatch"),
                resultSet.getString("code"),
                resultSet.getString("idGame"),
                resultSet.getString("whitePlayerId"),
                resultSet.getString("blackPlayerId"),
                MatchStatus.valueOf(resultSet.getString("status")),
                readClock(resultSet),
                resultSet.getString("drawOfferedBy")
        );
    }

    private MatchClock readClock(ResultSet rs) throws SQLException {
        long whiteMs = rs.getLong("whiteRemainingMs");
        if (rs.wasNull()) return null;
        String startedAt = rs.getString("lastTurnStartedAt");
        return new MatchClock(whiteMs, rs.getLong("blackRemainingMs"), startedAt != null ? Instant.parse(startedAt) : null);
    }
    public interface SqlDialect {
        String createMatchesTable();
        String addMatch();
        String findById();
        String findByCode();
        String findByPlayerId();
    }
}
