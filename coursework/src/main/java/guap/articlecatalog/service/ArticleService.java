package guap.articlecatalog.service;

import guap.articlecatalog.model.Article;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public interface ArticleService {
    List<Article> listArticles(long ownerId);

    List<Article> searchArticles(long ownerId, String author, String topic, String keywords);

    CatalogPage catalogPage(long ownerId, String author, String topic, String keywords,
                            CatalogSort sort, int requestedPage);

    Optional<Article> findArticle(long ownerId, long articleId);

    Optional<PdfDownload> findPdf(long ownerId, long articleId);

    void createArticle(long ownerId, Article article, String originalFilename, InputStream pdf) throws IOException;

    boolean updateArticle(long ownerId, long articleId, Article article);

    boolean deleteArticle(long ownerId, long articleId) throws IOException;

    enum CatalogSort {
        TITLE_ASC,
        TITLE_DESC,
        YEAR_ASC,
        YEAR_DESC
    }

    record CatalogPage(List<Article> articles, int pageNumber, int totalPages) {
    }

    record PdfDownload(String filename, Path path) {
    }
}
