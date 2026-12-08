package guap.articlecatalog.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ArticleTest {
    @Test
    void draftKeepsBibliographicFieldsWhileStorageFieldsAreUnset() {
        Article article = new Article("Название", "Автор", "Тема", "Java, JDBC", 2024);

        assertAll(
                () -> assertEquals("Название", article.getTitle()),
                () -> assertEquals("Автор", article.getAuthors()),
                () -> assertEquals("Тема", article.getTopic()),
                () -> assertEquals("Java, JDBC", article.getKeywords()),
                () -> assertEquals(2024, article.getPublicationYear()),
                () -> assertEquals(0L, article.getId()),
                () -> assertNull(article.getPdfName()),
                () -> assertNull(article.getPdfStorageKey())
        );
    }

    @Test
    void storedArticleKeepsItsIdAndBothPdfNames() {
        Article article = new Article(12L, "Название", "Автор", "Тема", "Java", 2024,
                "Статья.pdf", "article-42.pdf");

        assertAll(
                () -> assertEquals(12L, article.getId()),
                () -> assertEquals("Статья.pdf", article.getPdfName()),
                () -> assertEquals("article-42.pdf", article.getPdfStorageKey())
        );
    }
}
