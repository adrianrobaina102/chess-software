package software.ulpgc.chess.infrastructure.adapters.out.persistence;

import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Stats;
import software.ulpgc.chess.architecture.ports.PlayerStore;

import java.sql.*;
import java.util.Optional;

public class SqlPlayerStore  implements PlayerStore {
    private final Connection connection;
    private final SqlDialect dialect;
    private final Statement statement;
    private final PreparedStatement addPlayerStatement;
    private final PreparedStatement loadPlayerByUserIdStatement;
    private final PreparedStatement loadPlayerByPlayerIdStatement;

    public SqlPlayerStore(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.connection.setAutoCommit(false);
        this.statement = connection.createStatement();
        this.statement.execute(dialect.createPlayersTable());
        this.addPlayerStatement = connection.prepareStatement(dialect.addPlayer());
        this.loadPlayerByPlayerIdStatement = connection.prepareStatement(dialect.findByPlayerId());
        this.loadPlayerByUserIdStatement = connection.prepareStatement(dialect.findByUserId());
    }


    @Override
    public void save(Player player) {
        try {
            addPlayerStatement.setString(1, player.idPlayer());
            addPlayerStatement.setString(2, player.idUser());
            addPlayerStatement.setString(3, player.nickname());
            addPlayerStatement.setInt(4, player.stats().wins());
            addPlayerStatement.setInt(5, player.stats().losses());
            addPlayerStatement.setInt(6, player.stats().draws());
            addPlayerStatement.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Player> findById(String idPlayer) {
        return findOne(loadPlayerByPlayerIdStatement, idPlayer);
    }

    @Override
    public Optional<Player> findByUserId(String idUser) {
        return findOne(loadPlayerByUserIdStatement, idUser);
    }
    private Optional<Player> findOne(PreparedStatement statement, String id) {
        try {
            statement.setString(1, id);
            try (ResultSet rs = statement.executeQuery()) {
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
    public void close() throws Exception {
        try {
            addPlayerStatement.close();
            loadPlayerByUserIdStatement.close();
            loadPlayerByPlayerIdStatement.close();
            statement.close();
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
