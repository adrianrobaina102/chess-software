package software.ulpgc.chess.infrastructure.adapters.out.persistence;

import software.ulpgc.chess.architecture.model.User;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SqlUserMapper {
    public void bindUser(PreparedStatement ps, User user) throws SQLException {
        ps.setString(1, user.idUser());
        ps.setString(2, user.username());
        ps.setString(3, user.passwordHash());
    }

    public User toUser(ResultSet rs) throws SQLException {
        return new User(rs.getString(1), rs.getString(2), rs.getString(3));
    }
}
