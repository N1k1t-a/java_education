package guap.articlecatalog.service;

import guap.articlecatalog.model.Article;
import guap.articlecatalog.repository.ArticleRepository;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Service
public class ArticleServiceImpl implements ArticleService {
    private static final int CATALOG_PAGE_SIZE = 10;

    private final ArticleRepository repository;
    private final Path pdfDirectory = Path.of(System.getProperty("user.home"), "article-catalog-data", "pdf")
            .toAbsolutePath().normalize();

    public ArticleServiceImpl(ArticleRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Article> listArticles(long ownerId) {
        return repository.findOwnerId(ownerId);
    }

    @Override
    public List<Article> searchArticles(long ownerId, String author, String topic, String keywords) {
        String authorPart = normalize(author);
        String topicPart = normalize(topic);
        Set<String> requiredKeywords = keywordTerms(keywords);
        List<Article> articles = listArticles(ownerId);
        if (authorPart.isEmpty() && topicPart.isEmpty() && requiredKeywords.isEmpty()) {
            return articles;
        }

        List<Article> matches = new ArrayList<>();
        for (Article article : articles) {
            if (normalize(article.getAuthors()).contains(authorPart)
                    && normalize(article.getTopic()).contains(topicPart)
                    && (requiredKeywords.isEmpty() || keywordTerms(article.getKeywords()).containsAll(requiredKeywords))) {
                matches.add(article);
            }
        }
        return matches;
    }

    @Override
    public CatalogPage catalogPage(long ownerId, String author, String topic, String keywords,
                                   CatalogSort sort, int requestedPage) {
        List<Article> matches = new ArrayList<>(searchArticles(ownerId, author, topic, keywords));
        Comparator<Article> order = switch (sort) {
            case TITLE_ASC, TITLE_DESC -> {
                Collator collator = Collator.getInstance(Locale.forLanguageTag("ru"));
                collator.setStrength(Collator.SECONDARY);
                yield Comparator.comparing(Article::getTitle, collator);
            }
            case YEAR_ASC, YEAR_DESC -> Comparator.comparingInt(Article::getPublicationYear);
        };
        if (sort == CatalogSort.TITLE_DESC || sort == CatalogSort.YEAR_DESC) {
            order = order.reversed();
        }
        matches.sort(order.thenComparingLong(Article::getId));

        int totalPages = Math.max(1, (matches.size() + CATALOG_PAGE_SIZE - 1) / CATALOG_PAGE_SIZE);
        int pageNumber = Math.max(1, Math.min(requestedPage, totalPages));
        int start = (pageNumber - 1) * CATALOG_PAGE_SIZE;
        int end = Math.min(start + CATALOG_PAGE_SIZE, matches.size());
        return new CatalogPage(List.copyOf(matches.subList(start, end)), pageNumber, totalPages);
    }

    private String normalize(String value) {
        return value.strip().toLowerCase(Locale.ROOT);
    }

    private Set<String> keywordTerms(String value) {
        Set<String> terms = new HashSet<>();
        for (String part : value.split(",")) {
            String term = normalize(part);
            if (!term.isEmpty()) {
                terms.add(term);
            }
        }
        return terms;
    }

    @Override
    public Optional<Article> findArticle(long ownerId, long articleId) {
        return repository.findByIdAndOwnerId(articleId, ownerId);
    }

    @Override
    public Optional<PdfDownload> findPdf(long ownerId, long articleId) {
        Optional<Article> found = findArticle(ownerId, articleId);
        if (found.isEmpty()) {
            return Optional.empty();
        }

        Article article = found.get();
        if (article.getPdfName() == null) {
            return Optional.empty();
        }

        return findStoredPdf(article).map(file -> new PdfDownload(article.getPdfName(), file));
    }

    @Override
    public void createArticle(long ownerId, Article article, String originalFilename, InputStream pdf)
            throws IOException {
        validateArticle(article);

        String normalizedFilename = originalFilename.replace('\\', '/');
        String pdfName = normalizedFilename.substring(normalizedFilename.lastIndexOf('/') + 1);
        if (pdfName.isBlank() || pdfName.length() > 255 || pdfName.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Некорректное имя PDF-файла");
        }
        byte[] header = pdf.readNBytes(5);
        if (!"%PDF-".equals(new String(header, StandardCharsets.US_ASCII))) {
            throw new IllegalArgumentException("Выберите PDF-файл");
        }

        Files.createDirectories(pdfDirectory);
        Path storedFile = Files.createTempFile(pdfDirectory, "article-", ".pdf");

        try {
            try (OutputStream output = Files.newOutputStream(storedFile)) {
                output.write(header);
                pdf.transferTo(output);
            }
            repository.insert(ownerId, article, pdfName, storedFile.getFileName().toString());
        } catch (IOException | RuntimeException failure) {
            try {
                Files.deleteIfExists(storedFile);
            } catch (IOException cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }
    }

    @Override
    public boolean updateArticle(long ownerId, long articleId, Article article) {
        validateArticle(article);
        return repository.update(ownerId, articleId, article);
    }

    @Override
    public synchronized boolean deleteArticle(long ownerId, long articleId) throws IOException {
        Optional<Article> found = findArticle(ownerId, articleId);
        if (found.isEmpty()) {
            return false;
        }

        Optional<Path> stored = findStoredPdf(found.get());
        if (stored.isEmpty()) {
            return repository.delete(ownerId, articleId);
        }

        Path file = stored.get();
        Path stagingDirectory = Files.createDirectories(pdfDirectory.resolve(".deleting"));
        Path stagedFile = Files.move(file, stagingDirectory.resolve(file.getFileName()));
        boolean deleted;
        try {
            deleted = repository.delete(ownerId, articleId);
        } catch (RuntimeException failure) {
            try {
                Files.move(stagedFile, file);
            } catch (IOException restoreFailure) {
                failure.addSuppressed(restoreFailure);
            }
            throw failure;
        }

        if (deleted) {
            Files.deleteIfExists(stagedFile);
        } else {
            Files.move(stagedFile, file);
        }
        return deleted;
    }

    private Optional<Path> findStoredPdf(Article article) {
        if (article.getPdfStorageKey() == null) {
            return Optional.empty();
        }
        Path file = pdfDirectory.resolve(article.getPdfStorageKey()).normalize();
        if (!pdfDirectory.equals(file.getParent()) || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            return Optional.empty();
        }
        return Optional.of(file);
    }

    private void validateArticle(Article article) {
        if (article.getTitle().isBlank() || article.getAuthors().isBlank()
                || article.getTopic().isBlank() || article.getKeywords().isBlank()) {
            throw new IllegalArgumentException("Заполните все поля статьи");
        }
        if (article.getAuthors().length() > 150 || article.getKeywords().length() > 200) {
            throw new IllegalArgumentException("Авторы: до 150 символов. Ключевые слова: до 200 символов");
        }
        if (article.getPublicationYear() <= 0) {
            throw new IllegalArgumentException("Год публикации должен быть положительным целым числом");
        }
    }
}
