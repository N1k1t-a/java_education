package guap.articlecatalog.repository;

import guap.articlecatalog.model.Article;
import guap.articlecatalog.model.User;
import org.h2.jdbcx.JdbcDataSource;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcRepositoriesTest {
    private static final long OWNER_ID = 101;
    private static final long OTHER_OWNER_ID = 202;
    private static final String PDF_NAME = "Сборник.pdf";
    private static final String PDF_STORAGE_KEY = "article-42.pdf";

    private Connection schemaConnection;
    private ArticleRepository articles;
    private UserRepository users;

    @BeforeEach
    void setUp() throws SQLException, IOException {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:repository-" + UUID.randomUUID());
        dataSource.setUser("sa");
        schemaConnection = dataSource.getConnection();
        try (InputStreamReader schema = new InputStreamReader(
                Objects.requireNonNull(getClass().getResourceAsStream("/schema.sql")),
                StandardCharsets.UTF_8)) {
            RunScript.execute(schemaConnection, schema);
        }
        articles = new JdbcArticleRepository(dataSource);
        users = new JdbcUserRepository(dataSource);
    }

    @AfterEach
    void closeDatabase() throws SQLException {
        if (schemaConnection != null) {
            schemaConnection.close();
        }
    }

    @Test
    void readsInsertedArticleOnlyForItsOwner() {
        Article expected = exampleArticle();
        Article stored = insertArticle(expected);
        articles.insert(OTHER_OWNER_ID, new Article("Чужая статья", "Автор", "Тема", "слово", 2024),
                "other.pdf", "article-43.pdf");

        assertAll(
                () -> assertEquals(1, articles.findOwnerId(OWNER_ID).size()),
                () -> assertEquals(stored.getId(), articles.findOwnerId(OWNER_ID).get(0).getId()),
                () -> assertTrue(articles.findOwnerId(303).isEmpty()),
                () -> assertTrue(articles.findByIdAndOwnerId(stored.getId(), OTHER_OWNER_ID).isEmpty())
        );

        Article reloaded = articles.findByIdAndOwnerId(stored.getId(), OWNER_ID).orElseThrow();
        assertAll(
                () -> assertTrue(reloaded.getId() > 0),
                () -> assertEquals(stored.getId(), reloaded.getId()),
                () -> assertEquals(expected.getTitle(), reloaded.getTitle()),
                () -> assertEquals(expected.getAuthors(), reloaded.getAuthors()),
                () -> assertEquals(expected.getTopic(), reloaded.getTopic()),
                () -> assertEquals(expected.getKeywords(), reloaded.getKeywords()),
                () -> assertEquals(expected.getPublicationYear(), reloaded.getPublicationYear()),
                () -> assertEquals(PDF_NAME, reloaded.getPdfName()),
                () -> assertEquals(PDF_STORAGE_KEY, reloaded.getPdfStorageKey())
        );
    }

    @Test
    void readsLegacyArticleWithoutPdf() {
        articles.insert(OWNER_ID, exampleArticle(), null, null);
        long id = articles.findOwnerId(OWNER_ID).get(0).getId();
        Article legacy = articles.findByIdAndOwnerId(id, OWNER_ID).orElseThrow();

        assertAll(
                () -> assertNull(legacy.getPdfName()),
                () -> assertNull(legacy.getPdfStorageKey())
        );
    }

    @Test
    void updatesBibliographyOnlyForOwnerAndKeepsPdfMetadata() {
        Article original = insertArticle(exampleArticle());
        Article changes = new Article("Новое название", "А. Авторов", "Новая тема", "новый ключ", 2026);
        long id = original.getId();

        assertFalse(articles.update(OTHER_OWNER_ID, id, changes));
        assertEquals(original.getTitle(), articles.findByIdAndOwnerId(id, OWNER_ID).orElseThrow().getTitle());
        assertTrue(articles.update(OWNER_ID, id, changes));
        Article edited = articles.findByIdAndOwnerId(id, OWNER_ID).orElseThrow();

        assertAll(
                () -> assertEquals(id, edited.getId()),
                () -> assertEquals(changes.getTitle(), edited.getTitle()),
                () -> assertEquals(changes.getAuthors(), edited.getAuthors()),
                () -> assertEquals(changes.getTopic(), edited.getTopic()),
                () -> assertEquals(changes.getKeywords(), edited.getKeywords()),
                () -> assertEquals(changes.getPublicationYear(), edited.getPublicationYear()),
                () -> assertEquals(PDF_NAME, edited.getPdfName()),
                () -> assertEquals(PDF_STORAGE_KEY, edited.getPdfStorageKey())
        );
    }

    @Test
    void deletesOnlyOwnersArticle() {
        long id = insertArticle(exampleArticle()).getId();

        assertFalse(articles.delete(OTHER_OWNER_ID, id));
        assertTrue(articles.findByIdAndOwnerId(id, OWNER_ID).isPresent());
        assertTrue(articles.delete(OWNER_ID, id));
        assertTrue(articles.findByIdAndOwnerId(id, OWNER_ID).isEmpty());
        assertTrue(articles.findOwnerId(OWNER_ID).isEmpty());
        assertFalse(articles.delete(OWNER_ID, id));
    }

    @Test
    void storesAndFindsUserByExactLogin() {
        String login = "О'Брайен";
        assertTrue(users.insert(login, "тестовый пароль"));
        User user = users.findByLogin(login).orElseThrow();

        assertAll(
                () -> assertTrue(user.getId() > 0),
                () -> assertEquals(login, user.getLogin()),
                () -> assertEquals("тестовый пароль", user.getPassword()),
                () -> assertTrue(users.findByLogin("Брайен").isEmpty())
        );
    }

    @Test
    void rejectsDuplicateLoginWithoutReplacingPassword() {
        assertTrue(users.insert("reader", "первый пароль"));
        assertFalse(users.insert("reader", "второй пароль"));
        assertEquals("первый пароль", users.findByLogin("reader").orElseThrow().getPassword());
    }

    @Test
    void propagatesDatabaseErrorsOtherThanDuplicateLogin() {
        assertThrows(IllegalStateException.class, () -> users.insert("reader", null));
        assertTrue(users.findByLogin("reader").isEmpty());
    }

    private Article insertArticle(Article article) {
        articles.insert(OWNER_ID, article, PDF_NAME, PDF_STORAGE_KEY);
        return articles.findOwnerId(OWNER_ID).get(0);
    }

    private Article exampleArticle() {
        return new Article("Системы", "И. Иванов", "Информатика", "Базы данных, JDBC", 2025);
    }
}
