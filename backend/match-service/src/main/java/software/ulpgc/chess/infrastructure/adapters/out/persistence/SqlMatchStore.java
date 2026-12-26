package software.ulpgc.chess.infrastructure.adapters.out.persistence;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.ports.out.MatchStore;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqlMatchStore implements MatchStore {
    @FunctionalInterface
    private interface Binder { void bind(PreparedStatement ps) throws SQLException; }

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
        executeUpdate(dialect.addMatch(), ps -> SqlMatchMapper.bindMatch(ps, match));
    }

    @Override
    public synchronized Optional<Match> findById(String idMatch) {
        return queryList(dialect.findById(), ps -> ps.setString(1, idMatch)).stream().findFirst();
    }

    @Override
    public synchronized Optional<Match> findByCode(String code) {
        return queryList(dialect.findByCode(), ps -> ps.setString(1, code)).stream().findFirst();
    }

    @Override
    public synchronized List<Match> findByPlayerId(String playerId) {
        return queryList(dialect.findByPlayerId(), ps -> { ps.setString(1, playerId); ps.setString(2, playerId); });
    }

    @Override
    public synchronized void close() {
        try { connection.close(); } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private void executeUpdate(String sql, Binder binder) {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            binder.bind(ps);
            ps.executeUpdate();
            connection.commit();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private List<Match> queryList(String sql, Binder binder) {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                List<Match> matches = new ArrayList<>();
                while (rs.next()) matches.add(SqlMatchMapper.toMatch(rs));
                return matches;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private void ensureDrawColumnExists(Statement stmt) {
        try { stmt.execute("ALTER TABLE matches ADD COLUMN drawOfferedBy TEXT"); } catch (SQLException ignored) {}
    }

    public interface SqlDialect {
        String createMatchesTable();
        String addMatch();
        String findById();
        String findByCode();
        String findByPlayerId();
    }
}
