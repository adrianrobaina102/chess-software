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
    private final Statement statement;
    private final PreparedStatement addPersonStatement;
    private final PreparedStatement loadPersonStatement;
    public SqlUserStore(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.statement = connection.createStatement();
        this.connection.setAutoCommit(false);
        this.statement.execute(dialect.createPeopleTable());
        this.connection.commit();
        this.loadPersonStatement = this.connection.prepareStatement(dialect.loadById());
        this.addPersonStatement = this.connection.prepareStatement(dialect.addPerson());
    }

    @Override
    public void save(User user) throws SQLException {
        addPersonStatement.setString(1, user.idUser());
        addPersonStatement.setString(2, user.username());
        addPersonStatement.setString(3, user.passwordHash());
        addPersonStatement.execute();
        connection.commit();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        try {
            loadPersonStatement.setString(1, username);
            try (ResultSet rs = loadPersonStatement.executeQuery()) {
                List<User> load = load(rs);
                return load.isEmpty() ? Optional.empty() : Optional.of(load.getFirst());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    private List<User> findAll() {
        try (ResultSet resultSet = statement.executeQuery(dialect.loadAll()))
        {
            return load(resultSet);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private List<User> load(ResultSet resultSet) throws SQLException {
        List<User> users = new ArrayList<>();
        while (resultSet.next())
        {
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
    public void close() throws Exception {
        try {
            addPersonStatement.close();
            loadPersonStatement.close();
            statement.close();
            connection.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public interface SqlDialect
    {
        String createPeopleTable();
        String addPerson();
        String loadAll();
        String loadById();
    }
}
