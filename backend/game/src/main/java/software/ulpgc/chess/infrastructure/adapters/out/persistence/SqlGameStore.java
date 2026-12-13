package software.ulpgc.chess.infrastructure.adapters.out.persistence;

import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.ports.in.GamePositionDeserializer;
import software.ulpgc.chess.architecture.ports.out.persistence.GameStore;
import software.ulpgc.chess.architecture.ports.out.serializers.GamePositionSerializer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqlGameStore implements GameStore {
    @FunctionalInterface
    private interface Binder { void bind(PreparedStatement ps) throws SQLException; }

    private final Connection connection;
    private final SqlDialect dialect;
    private final GamePositionSerializer serializer;
    private final GamePositionDeserializer deserializer;

    public SqlGameStore(Connection connection, SqlDialect dialect, GamePositionSerializer serializer, GamePositionDeserializer deserializer) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.serializer = serializer;
        this.deserializer = deserializer;
        this.connection.setAutoCommit(false);
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(dialect.createGameTable());
            stmt.execute(dialect.createGameMovesTable());
        }
        this.connection.commit();
    }

    @Override
    public synchronized void save(String id, GamePosition position) {
        executeUpdate(dialect.addGame(), ps -> { ps.setString(1, id); ps.setString(2, serializer.serialize(position)); });
    }

    @Override
    public synchronized Optional<GamePosition> load(String id) {
        return queryStrings(dialect.loadGameById(), id, "fen").stream().findFirst().map(deserializer::deserialize);
    }

    @Override
    public synchronized void appendMove(String id, String uciMove) {
        executeUpdate(dialect.addGameMoves(), ps -> { ps.setString(1, id); ps.setString(2, uciMove); });
    }

    @Override
    public synchronized List<String> loadMoves(String id) {
        return List.copyOf(queryStrings(dialect.loadMovesById(), id, "uci"));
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
        } catch (SQLException e) {
            try { connection.rollback(); } catch (SQLException ignored) {}
            throw new RuntimeException(e);
        }
    }

    private List<String> queryStrings(String sql, String id, String column) {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                List<String> values = new ArrayList<>();
                while (rs.next()) values.add(rs.getString(column));
                return values;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public interface SqlDialect {
        String createGameTable();
        String createGameMovesTable();
        String addGame();
        String addGameMoves();
        String loadMovesById();
        String loadGameById();
    }
}
