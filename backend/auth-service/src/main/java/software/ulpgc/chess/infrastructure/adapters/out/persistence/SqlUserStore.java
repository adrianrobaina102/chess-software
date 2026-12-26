package software.ulpgc.chess.infrastructure.adapters.out.persistence;

import software.ulpgc.chess.architecture.model.User;
import software.ulpgc.chess.architecture.ports.out.UserStore;

import java.sql.*;
import java.util.Optional;

public class SqlUserStore implements UserStore {
    private final Connection connection;
    private final SqlDialect dialect;
    private final SqlUserMapper mapper = new SqlUserMapper();

    public SqlUserStore(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.connection.setAutoCommit(false);
        try (Statement stmt = connection.createStatement()) { stmt.execute(dialect.createPeopleTable()); }
        this.connection.commit();
    }

    @Override
    public synchronized void save(User user) {
        try (PreparedStatement ps = connection.prepareStatement(dialect.addPerson())) {
            mapper.bindUser(ps, user);
            ps.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized Optional<User> findByUsername(String username) {
        try (PreparedStatement ps = connection.prepareStatement(dialect.loadById())) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper.toUser(rs)) : Optional.empty();
            }
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    @Override
    public synchronized void close() throws Exception {
        try { connection.close(); } catch (Exception e) { throw new RuntimeException(e); }
    }

    public interface SqlDialect {
        String createPeopleTable();
        String addPerson();
        String loadById();
    }
}
