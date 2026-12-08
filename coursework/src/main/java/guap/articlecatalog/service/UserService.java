package guap.articlecatalog.service;

import java.util.Optional;

public interface UserService {
    Optional<Long> authenticate(String login, String password);

    RegistrationResult register(String login, String password);

    enum RegistrationResult {
        CREATED,
        INVALID_LOGIN,
        INVALID_PASSWORD,
        LOGIN_TAKEN
    }
}
