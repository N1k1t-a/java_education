
package guap.articlecatalog.repository;

import guap.articlecatalog.model.User;
import java.util.Optional;

public interface UserRepository {

    Optional<User> findByLogin(String login);

    boolean insert(String login, String password);
}
