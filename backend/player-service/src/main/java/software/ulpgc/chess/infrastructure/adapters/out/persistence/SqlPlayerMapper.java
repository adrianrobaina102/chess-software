package software.ulpgc.chess.infrastructure.adapters.out.persistence;

import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Stats;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SqlPlayerMapper {
    public void bindPlayer(PreparedStatement ps, Player player) throws SQLException {
        ps.setString(1, player.idPlayer());
        ps.setString(2, player.idUser());
        ps.setString(3, player.nickname());
        ps.setInt(4, player.stats().wins());
        ps.setInt(5, player.stats().losses());
        ps.setInt(6, player.stats().draws());
    }

    public Player toPlayer(ResultSet rs) throws SQLException {
        Stats stats = new Stats(rs.getInt("wins"), rs.getInt("draws"), rs.getInt("losses"));
        return new Player(rs.getString("id_player"), rs.getString("id_user"), rs.getString("nickname"), stats);
    }
}
