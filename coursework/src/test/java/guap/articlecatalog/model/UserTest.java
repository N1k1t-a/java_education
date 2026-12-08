package guap.articlecatalog.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class UserTest {
    @Test
    void userKeepsValuesReadFromStorage() {
        User user = new User(7L, "тестовый-логин", "test-only");

        assertAll(
                () -> assertEquals(7L, user.getId()),
                () -> assertEquals("тестовый-логин", user.getLogin()),
                () -> assertEquals("test-only", user.getPassword())
        );
    }
}
