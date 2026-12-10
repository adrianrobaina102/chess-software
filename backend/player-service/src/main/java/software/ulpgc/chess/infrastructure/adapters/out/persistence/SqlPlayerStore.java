package software.ulpgc.chess.infrastructure.adapters.out.persistence;

import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Stats;
import software.ulpgc.chess.architecture.ports.PlayerStore;

import java.sql.*;
import java.util.Optional;

public class SqlPlayerStore implements PlayerStore {
    private final Connection connection;
    private final SqlDialect dialect;

    public SqlPlayerStore(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.connection.setAutoCommit(false);
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(dialect.createPlayersTable());
        }
        this.connection.commit();
    }

    @Override
    public synchronized void save(Player player) {
        try (PreparedStatement ps = connection.prepareStatement(dialect.addPlayer())) {
            ps.setString(1, player.idPlayer());
            ps.setString(2, player.idUser());
            ps.setString(3, player.nickname());
            ps.setInt(4, player.stats().wins());
            ps.setInt(5, player.stats().losses());
            ps.setInt(6, player.stats().draws());
            ps.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized Optional<Player> findById(String idPlayer) {
        return findOne(dialect.findByPlayerId(), idPlayer);
    }

    @Override
    public synchronized Optional<Player> findByUserId(String idUser) {
        return findOne(dialect.findByUserId(), idUser);
    }

    private Optional<Player> findOne(String sql, String id) {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(toPlayer(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Player toPlayer(ResultSet rs) throws SQLException {
        return new Player(
                rs.getString("id_player"),
                rs.getString("id_user"),
                rs.getString("nickname"),
                new Stats(
                        rs.getInt("wins"),
                        rs.getInt("draws"),
                        rs.getInt("losses")
                )
        );
    }

    @Override
    public synchronized void close() throws Exception {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public interface SqlDialect {
        String createPlayersTable();
        String addPlayer();
        String findByPlayerId();
        String findByUserId();
    }
}
