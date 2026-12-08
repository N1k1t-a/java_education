package guap.articlecatalog.repository;

import guap.articlecatalog.model.User;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Repository
public class JdbcUserRepository implements UserRepository {
    private static final String UNIQUE_VIOLATION = "23505";
    private final DataSource dataSource;

    public JdbcUserRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<User> findByLogin(String login) {
        String sql = "select id, login, password from users where login = ?";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, login);
            try (ResultSet rows = statement.executeQuery()) {
                if (rows.next()) {
                    User user = new User(rows.getLong("id"), rows.getString("login"), rows.getString("password"));

                    return Optional.of(user);
                }

                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось найти пользователя по логину", e);
        }
    }

    @Override
    public boolean insert(String login, String password) {
        String sql = "insert into users (login, password) values (?, ?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, login);
            statement.setString(2, password);
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (UNIQUE_VIOLATION.equals(e.getSQLState())) {
                return false;
            }
            throw new IllegalStateException("Не удалось зарегистрировать пользователя", e);
        }
    }
}
