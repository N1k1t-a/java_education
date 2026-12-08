
package guap.articlecatalog.service;

import guap.articlecatalog.model.User;
import guap.articlecatalog.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository repository;

    public UserServiceImpl(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Long> authenticate(String login, String password) {
        Optional<User> found = repository.findByLogin(login);

        if (found.isEmpty()) {
            return Optional.empty();
        }

        User user = found.get();
        if (user.getPassword().equals(password)) {
            return Optional.of(user.getId());
        }

        return Optional.empty();
    }

    @Override
    public RegistrationResult register(String login, String password) {
        if (login.isBlank() || login.length() > 150) {
            return RegistrationResult.INVALID_LOGIN;
        }
        if (password.isBlank() || password.length() > 300) {
            return RegistrationResult.INVALID_PASSWORD;
        }
        if (repository.insert(login, password)) {
            return RegistrationResult.CREATED;
        }
        return RegistrationResult.LOGIN_TAKEN;
    }
}
