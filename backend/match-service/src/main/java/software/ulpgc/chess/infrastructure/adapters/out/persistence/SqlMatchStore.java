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

    public SqlMatchStore(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.connection.setAutoCommit(false);
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(dialect.createMatchesTable());
            ensureDrawColumnExists(stmt);
        }
        this.connection.commit();
    }

    @Override
    public synchronized void save(Match match) {
        try (PreparedStatement ps = connection.prepareStatement(dialect.addMatch())) {
            ps.setString(1, match.idMatch());
            ps.setString(2, match.code());
            ps.setString(3, match.idGame());
            ps.setString(4, match.whitePlayerId());
            ps.setString(5, match.blackPlayerId());
            ps.setString(6, String.valueOf(match.status()));
            saveClock(ps, match.clock());
            ps.setString(10, match.drawOfferedBy());
            ps.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized Optional<Match> findById(String idMatch) {
        try (PreparedStatement ps = connection.prepareStatement(dialect.findById())) {
            ps.setString(1, idMatch);
            try (ResultSet resultSet = ps.executeQuery()) {
                return resultSet.next() ? Optional.of(toMatch(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized Optional<Match> findByCode(String code) {
        try (PreparedStatement ps = connection.prepareStatement(dialect.findByCode())) {
            ps.setString(1, code);
            try (ResultSet resultSet = ps.executeQuery()) {
                return resultSet.next() ? Optional.of(toMatch(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized List<Match> findByPlayerId(String playerId) {
        try (PreparedStatement ps = connection.prepareStatement(dialect.findByPlayerId())) {
            ps.setString(1, playerId);
            ps.setString(2, playerId);
            List<Match> matches = new ArrayList<>();
            try (ResultSet resultSet = ps.executeQuery()) {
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
    public synchronized void close() {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void saveClock(PreparedStatement ps, MatchClock clock) throws SQLException {
        if (clock == null) {
            ps.setNull(7, Types.INTEGER);
            ps.setNull(8, Types.INTEGER);
            ps.setNull(9, Types.VARCHAR);
            return;
        }
        ps.setLong(7, clock.whiteRemainingMs());
        ps.setLong(8, clock.blackRemainingMs());
        ps.setString(9, clock.lastTurnStartedAt() != null ? clock.lastTurnStartedAt().toString() : null);
    }

    private void ensureDrawColumnExists(Statement stmt) {
        try {
            stmt.execute("ALTER TABLE matches ADD COLUMN drawOfferedBy TEXT");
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
