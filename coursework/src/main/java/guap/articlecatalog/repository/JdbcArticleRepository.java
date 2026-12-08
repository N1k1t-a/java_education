package guap.articlecatalog.repository;

import guap.articlecatalog.model.Article;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcArticleRepository implements ArticleRepository {
    private final DataSource dataSource;

    @Override
    public List<Article> findOwnerId(long ownerId) {
        String sql = """
                SELECT id, title, authors, topic, keywords, publication_year, pdf_name, pdf_storage_key
                FROM articles
                WHERE owner_id = ?
                """;

        List<Article> articles = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, ownerId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    articles.add(readArticle(rows));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось прочитать статьи", e);
        }
        return articles;
    }

    @Override
    public Optional<Article> findByIdAndOwnerId(long id, long ownerId) {
        String sql = """
                SELECT id, title, authors, topic, keywords, publication_year, pdf_name, pdf_storage_key
                FROM articles
                WHERE id = ? AND owner_id = ?
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.setLong(2, ownerId);
            try (ResultSet rows = statement.executeQuery()) {
                if (rows.next()) {
                    return Optional.of(readArticle(rows));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось прочитать статью", e);
        }
    }

    private Article readArticle(ResultSet rows) throws SQLException {
        return new Article(
                rows.getLong("id"),
                rows.getString("title"),
                rows.getString("authors"),
                rows.getString("topic"),
                rows.getString("keywords"),
                rows.getInt("publication_year"),
                rows.getString("pdf_name"),
                rows.getString("pdf_storage_key")
        );
    }

    public JdbcArticleRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void insert(long ownerId, Article article, String pdfName, String pdfStorageKey) {
        String sql = """
                INSERT INTO articles (owner_id, title, authors, topic, keywords, publication_year,
                                      pdf_name, pdf_storage_key)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, ownerId);
            statement.setString(2, article.getTitle());
            statement.setString(3, article.getAuthors());
            statement.setString(4, article.getTopic());
            statement.setString(5, article.getKeywords());
            statement.setInt(6, article.getPublicationYear());
            statement.setString(7, pdfName);
            statement.setString(8, pdfStorageKey);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось сохранить статью", e);
        }
    }

    @Override
    public boolean update(long ownerId, long articleId, Article article) {
        String sql = """
                UPDATE articles
                SET title = ?, authors = ?, topic = ?, keywords = ?, publication_year = ?
                WHERE id = ? AND owner_id = ?
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, article.getTitle());
            statement.setString(2, article.getAuthors());
            statement.setString(3, article.getTopic());
            statement.setString(4, article.getKeywords());
            statement.setInt(5, article.getPublicationYear());
            statement.setLong(6, articleId);
            statement.setLong(7, ownerId);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось обновить статью", e);
        }
    }

    @Override
    public boolean delete(long ownerId, long articleId) {
        String sql = "DELETE FROM articles WHERE id = ? AND owner_id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, articleId);
            statement.setLong(2, ownerId);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось удалить статью", e);
        }
    }
}
