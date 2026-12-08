package guap.articlecatalog.service;

import guap.articlecatalog.model.Article;
import guap.articlecatalog.repository.ArticleRepository;
import guap.articlecatalog.service.ArticleService.CatalogPage;
import guap.articlecatalog.service.ArticleService.CatalogSort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ResourceLock(Resources.SYSTEM_PROPERTIES)
class ArticleServiceTest {
    private static final long OWNER_ID = 42L;
    private static final long ARTICLE_ID = 7L;
    private static final String PDF_NAME = "example.pdf";
    private static final String STORAGE_KEY = "server-file.pdf";
    private static final byte[] PDF_BYTES = "%PDF-1.4\n%%EOF\n".getBytes(StandardCharsets.US_ASCII);

    @Test
    void combinesAuthorAndTopicFragmentsWithExactKeywordPhrases() {
        Article match = article(1, "Первая", "Иван Иванов", "Базы данных", "Java, База данных, JDBC", 2024);
        Article otherAuthor = article(2, "Вторая", "Пётр Петров", "Базы данных", "Java, База данных", 2024);
        Article otherTopic = article(3, "Третья", "Иван Иванов", "Графика", "Java, База данных", 2024);
        Article partialKeyword = article(4, "Четвёртая", "Иван Иванов", "Базы данных", "Java SE, База данных", 2024);
        Article missingKeyword = article(5, "Пятая", "Иван Иванов", "Базы данных", "Java", 2024);
        ArticleService service = serviceFor(List.of(match, otherAuthor, otherTopic, partialKeyword, missingKeyword));

        assertEquals(List.of(match), service.searchArticles(OWNER_ID, " ИВАНОВ ", " ДАННЫХ", " база данных, JAVA, ,java "));
        assertEquals(List.of(partialKeyword), service.searchArticles(OWNER_ID, "", "", "java se"));
        assertTrue(service.searchArticles(OWNER_ID, "", "", "данных").isEmpty());
    }

    @Test
    void blankFiltersReturnOnlyTheCurrentOwnersArticles() {
        Article own = article(1, "Статья", "Автор", "Тема", "слово", 2024);
        ArticleService service = serviceFor(List.of(own));

        assertEquals(List.of(own), service.searchArticles(OWNER_ID, " ", "", ", ,"));
        assertTrue(service.searchArticles(OWNER_ID + 1, "", "", "").isEmpty());
    }

    @Test
    void supportsAllFourOrdersWithStableTies() {
        Article fourth = article(4, "Бета", "Автор", "Тема", "слово", 2024);
        Article third = article(3, "альфа", "Автор", "Тема", "слово", 2025);
        Article second = article(2, "Вектор", "Автор", "Тема", "слово", 2024);
        Article first = article(1, "Альфа", "Автор", "Тема", "слово", 2023);
        ArticleService service = serviceFor(List.of(fourth, third, second, first));

        assertEquals(List.of(first, third, fourth, second), page(service, CatalogSort.TITLE_ASC, 1).articles());
        assertEquals(List.of(second, fourth, first, third), page(service, CatalogSort.TITLE_DESC, 1).articles());
        assertEquals(List.of(first, second, fourth, third), page(service, CatalogSort.YEAR_ASC, 1).articles());
        assertEquals(List.of(third, second, fourth, first), page(service, CatalogSort.YEAR_DESC, 1).articles());
    }

    @Test
    void filtersAndSortsAllMatchesBeforeSlicingAnyPage() {
        List<Article> entries = LongStream.rangeClosed(1, 25)
                .mapToObj(index -> article(26 - index, "Заголовок " + index, "Автор",
                        index <= 22 ? "Нужная" : "Другая", "слово", 2000 + (int) (26 - index)))
                .toList();
        ArticleService service = serviceFor(entries);

        CatalogPage first = service.catalogPage(OWNER_ID, "", "нужная", "", CatalogSort.YEAR_ASC, 0);
        CatalogPage second = service.catalogPage(OWNER_ID, "", "нужная", "", CatalogSort.YEAR_ASC, 2);
        CatalogPage last = service.catalogPage(OWNER_ID, "", "нужная", "", CatalogSort.YEAR_ASC, 99);

        assertEquals(3, first.totalPages());
        assertEquals(1, first.pageNumber());
        assertEquals(2, second.pageNumber());
        assertEquals(3, last.pageNumber());
        assertEquals(LongStream.rangeClosed(4, 13).boxed().toList(), ids(first));
        assertEquals(LongStream.rangeClosed(14, 23).boxed().toList(), ids(second));
        assertEquals(List.of(24L, 25L), ids(last));
    }

    @Test
    void emptySearchResultHasOneEmptyPage() {
        ArticleService service = serviceFor(List.of());

        CatalogPage result = page(service, CatalogSort.YEAR_DESC, 25);

        assertEquals(1, result.pageNumber());
        assertEquals(1, result.totalPages());
        assertTrue(result.articles().isEmpty());
    }

    @Test
    void servesPdfOnlyForOwnerAndWhileTheFileExists(@TempDir Path home) throws IOException {
        List<Article> articles = List.of(articleWithPdf());
        ArticleService service = serviceWithHome(new StubArticles(articles), home);
        Path file = writePdf(home);

        ArticleService.PdfDownload download = service.findPdf(OWNER_ID, ARTICLE_ID).orElseThrow();

        assertEquals(PDF_NAME, download.filename());
        assertEquals(file.toAbsolutePath().normalize(), download.path());
        assertArrayEquals(PDF_BYTES, Files.readAllBytes(download.path()));
        assertTrue(service.findPdf(OWNER_ID + 1, ARTICLE_ID).isEmpty());
        Files.delete(file);
        assertTrue(service.findPdf(OWNER_ID, ARTICLE_ID).isEmpty());
    }

    @Test
    void removesWrittenPdfWhenInsertingTheArticleFails(@TempDir Path home) throws IOException {
        IllegalStateException insertFailure = new IllegalStateException("Test insert failure");
        ArticleRepository repository = new StubArticles(List.of()) {
            @Override
            public void insert(long ownerId, Article article, String pdfName, String pdfStorageKey) {
                assertEquals(OWNER_ID, ownerId);
                assertEquals(PDF_NAME, pdfName);
                assertTrue(Files.isRegularFile(pdfDirectory(home).resolve(pdfStorageKey)));
                throw insertFailure;
            }
        };
        ArticleService service = serviceWithHome(repository, home);
        Article input = new Article("Название", "Автор", "Тема", "слово", 2024);

        IllegalStateException failure = assertThrows(IllegalStateException.class,
                () -> service.createArticle(OWNER_ID, input, PDF_NAME, new ByteArrayInputStream(PDF_BYTES)));

        assertSame(insertFailure, failure);
        try (var files = Files.list(pdfDirectory(home))) {
            assertEquals(0, files.count());
        }
    }

    @Test
    void restoresTheStoredPdfWhenDeletingTheArticleFails(@TempDir Path home) throws IOException {
        IllegalStateException deleteFailure = new IllegalStateException("Test delete failure");
        Path file = writePdf(home);
        ArticleRepository repository = new StubArticles(List.of(articleWithPdf())) {
            @Override
            public boolean delete(long ownerId, long articleId) {
                assertEquals(OWNER_ID, ownerId);
                assertEquals(ARTICLE_ID, articleId);
                assertTrue(Files.notExists(file));
                throw deleteFailure;
            }
        };
        ArticleService service = serviceWithHome(repository, home);

        IllegalStateException failure = assertThrows(IllegalStateException.class,
                () -> service.deleteArticle(OWNER_ID, ARTICLE_ID));

        assertSame(deleteFailure, failure);
        assertArrayEquals(PDF_BYTES, Files.readAllBytes(file));
    }

    private static Article article(long id, String title, String authors, String topic, String keywords, int year) {
        return new Article(id, title, authors, topic, keywords, year, null, null);
    }

    private static Article articleWithPdf() {
        return new Article(ARTICLE_ID, "Название", "Автор", "Тема", "слово", 2024, PDF_NAME, STORAGE_KEY);
    }

    private static ArticleService serviceFor(List<Article> articles) {
        return new ArticleServiceImpl(new StubArticles(articles));
    }

    private static CatalogPage page(ArticleService service, CatalogSort sort, int number) {
        return service.catalogPage(OWNER_ID, "", "", "", sort, number);
    }

    private static List<Long> ids(CatalogPage page) {
        return page.articles().stream().map(Article::getId).toList();
    }

    private static ArticleService serviceWithHome(ArticleRepository repository, Path home) {
        String originalHome = System.getProperty("user.home");
        System.setProperty("user.home", home.toString());
        try {
            return new ArticleServiceImpl(repository);
        } finally {
            if (originalHome == null) {
                System.clearProperty("user.home");
            } else {
                System.setProperty("user.home", originalHome);
            }
        }
    }

    private static Path pdfDirectory(Path home) {
        return home.resolve("article-catalog-data").resolve("pdf");
    }

    private static Path writePdf(Path home) throws IOException {
        Path directory = Files.createDirectories(pdfDirectory(home));
        return Files.write(directory.resolve(STORAGE_KEY), PDF_BYTES);
    }

    private static class StubArticles implements ArticleRepository {
        private final List<Article> articles;

        private StubArticles(List<Article> articles) {
            this.articles = articles;
        }

        @Override
        public List<Article> findOwnerId(long ownerId) {
            return ownerId == OWNER_ID ? articles : List.of();
        }

        @Override
        public Optional<Article> findByIdAndOwnerId(long id, long ownerId) {
            return findOwnerId(ownerId).stream().filter(article -> article.getId() == id).findFirst();
        }

        @Override
        public void insert(long ownerId, Article article, String pdfName, String pdfStorageKey) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean update(long ownerId, long articleId, Article article) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean delete(long ownerId, long articleId) {
            throw new UnsupportedOperationException();
        }
    }
}
