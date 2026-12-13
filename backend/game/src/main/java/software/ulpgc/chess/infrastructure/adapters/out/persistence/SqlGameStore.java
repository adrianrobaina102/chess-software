package software.ulpgc.chess.infrastructure.adapters.out.persistence;

import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.ports.in.GamePositionDeserializer;
import software.ulpgc.chess.architecture.ports.out.serializers.GamePositionSerializer;
import software.ulpgc.chess.architecture.ports.out.persistence.GameStore;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqlGameStore implements GameStore {
    private final Connection connection;
    private final SqlDialect dialect;
    private final GamePositionSerializer serializer;
    private final GamePositionDeserializer  deserializer;

    public SqlGameStore(Connection connection, SqlDialect dialect, GamePositionSerializer serializer, GamePositionDeserializer deserializer) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.connection.setAutoCommit(false);
        try (Statement statement = connection.createStatement()) {
            statement.execute(dialect.createGameTable());
            statement.execute(dialect.createGameMovesTable());
        }
        this.connection.commit();
        this.serializer = serializer;
        this.deserializer = deserializer;
    }


    @Override
    public synchronized void save(String id, GamePosition position) {
        try (PreparedStatement ps = connection.prepareStatement(dialect.addGame())) {
            ps.setString(1, id);
            ps.setString(2, serializer.serialize(position));
            ps.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException(e);
        }
    }



    @Override
    public synchronized Optional<GamePosition> load(String id) {
        try (PreparedStatement ps = connection.prepareStatement(dialect.loadGameById())) {
            ps.setString(1, id);
            try (ResultSet resultSet = ps.executeQuery()) {
                return resultSet.next() ? Optional.of(toGamePosition(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public synchronized void appendMove(String id, String uciMove) {
        try (PreparedStatement ps = connection.prepareStatement(dialect.addGameMoves())) {
            ps.setString(1, id);
            ps.setString(2, uciMove);
            ps.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized List<String> loadMoves(String id) {
        try (PreparedStatement ps = connection.prepareStatement(dialect.loadMovesById())) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                List<String> moves = new ArrayList<>();
                while (rs.next()) moves.add(rs.getString("uci"));
                return List.copyOf(moves);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private GamePosition toGamePosition(ResultSet resultSet) throws SQLException {
        return deserializer.deserialize(resultSet.getString("fen"));
    }

    @Override
    public synchronized void close()  {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    private void rollback() {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
        }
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
