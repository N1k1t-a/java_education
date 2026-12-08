package guap.articlecatalog.service;

import guap.articlecatalog.model.User;
import guap.articlecatalog.repository.UserRepository;
import guap.articlecatalog.service.UserService.RegistrationResult;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserServiceTest {
    private final InMemoryUsers repository = new InMemoryUsers();
    private final UserService service = new UserServiceImpl(repository);

    @Test
    void authenticatesOnlyWhenLoginAndPasswordMatch() {
        repository.insert("никита", "тест-пароль");

        assertEquals(Optional.of(1L), service.authenticate("никита", "тест-пароль"));
        assertEquals(Optional.empty(), service.authenticate("никита", "другой-пароль"));
        assertEquals(Optional.empty(), service.authenticate("другой-логин", "тест-пароль"));
    }

    @Test
    void registersNewUserWithoutReplacingPasswordOnDuplicateLogin() {
        assertEquals(RegistrationResult.CREATED, service.register("demo", "first-password"));
        assertEquals(RegistrationResult.LOGIN_TAKEN, service.register("demo", "second-password"));
        assertEquals(Optional.of(1L), service.authenticate("demo", "first-password"));
        assertEquals(Optional.empty(), service.authenticate("demo", "second-password"));
    }

    @Test
    void rejectsBlankOrOverlongCredentialsBeforeInserting() {
        assertEquals(RegistrationResult.INVALID_LOGIN, service.register("  ", "valid"));
        assertEquals(RegistrationResult.INVALID_LOGIN, service.register("a".repeat(151), "valid"));
        assertEquals(RegistrationResult.INVALID_PASSWORD, service.register("valid", "  "));
        assertEquals(RegistrationResult.INVALID_PASSWORD, service.register("valid", "a".repeat(301)));
        assertEquals(0, repository.users.size());
    }

    @Test
    void acceptsCredentialsAtTheirLengthLimits() {
        String login = "a".repeat(150);
        String password = "b".repeat(300);

        assertEquals(RegistrationResult.CREATED, service.register(login, password));
        assertEquals(Optional.of(1L), service.authenticate(login, password));
    }

    private static class InMemoryUsers implements UserRepository {
        private final Map<String, User> users = new HashMap<>();

        @Override
        public Optional<User> findByLogin(String login) {
            return Optional.ofNullable(users.get(login));
        }

        @Override
        public boolean insert(String login, String password) {
            return users.putIfAbsent(login, new User(users.size() + 1L, login, password)) == null;
        }
    }
}
