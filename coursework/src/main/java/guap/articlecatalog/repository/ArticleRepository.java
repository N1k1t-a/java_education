package guap.articlecatalog.repository;

import guap.articlecatalog.model.Article;
import java.util.List;
import java.util.Optional;

public interface ArticleRepository {
    List<Article> findOwnerId(long ownerId);

    Optional<Article> findByIdAndOwnerId(long id, long ownerId);

    void insert(long ownerId, Article article, String pdfName, String pdfStorageKey);

    boolean update(long ownerId, long articleId, Article article);

    boolean delete(long ownerId, long articleId);
}
