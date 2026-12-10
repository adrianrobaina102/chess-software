package software.ulpgc.chess.infrastructure.adapters.out.persistence;

import software.ulpgc.chess.architecture.model.User;
import software.ulpgc.chess.architecture.ports.UserStore;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqlUserStore implements UserStore {
    private final Connection connection;
    private final SqlDialect dialect;

    public SqlUserStore(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.connection.setAutoCommit(false);
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(dialect.createPeopleTable());
        }
        this.connection.commit();
    }

    @Override
    public synchronized void save(User user) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(dialect.addPerson())) {
            ps.setString(1, user.idUser());
            ps.setString(2, user.username());
            ps.setString(3, user.passwordHash());
            ps.executeUpdate();
            connection.commit();
        }
    }

    @Override
    public synchronized Optional<User> findByUsername(String username) {
        try (PreparedStatement ps = connection.prepareStatement(dialect.loadById())) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                List<User> load = load(rs);
                return load.isEmpty() ? Optional.empty() : Optional.of(load.getFirst());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private List<User> load(ResultSet resultSet) throws SQLException {
        List<User> users = new ArrayList<>();
        while (resultSet.next()) {
            users.add(readPerson(resultSet));
        }
        return users;
    }

    private User readPerson(ResultSet resultSet) throws SQLException {
        return new User(
                resultSet.getString(1),
                resultSet.getString(2),
                resultSet.getString(3)
        );
    }

    @Override
    public synchronized void close() throws Exception {
        try {
            connection.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public interface SqlDialect {
        String createPeopleTable();
        String addPerson();
        String loadAll();
        String loadById();
    }
}
