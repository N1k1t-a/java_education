package guap.articlecatalog.controller;

import guap.articlecatalog.model.Article;
import guap.articlecatalog.service.ArticleService;
import guap.articlecatalog.service.ArticleService.CatalogPage;
import guap.articlecatalog.service.ArticleService.CatalogSort;
import guap.articlecatalog.service.ArticleService.PdfDownload;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Controller
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping("/articles")
    public String list(@SessionAttribute(name = "userId", required = false) Long userId,
                       @RequestParam(name = "author", defaultValue = "") String author,
                       @RequestParam(name = "topic", defaultValue = "") String topic,
                       @RequestParam(name = "keywords", defaultValue = "") String keywords,
                       @RequestParam(name = "sort", defaultValue = "TITLE_ASC") String sort,
                       @RequestParam(name = "page", defaultValue = "1") String page,
                       Model model) {
        if (userId == null) {
            return "redirect:/login";
        }

        CatalogSort order = parseCatalogSort(sort);
        CatalogPage catalog = articleService.catalogPage(userId, author, topic, keywords, order, parsePageNumber(page));
        model.addAttribute("articles", catalog.articles());
        model.addAttribute("searchAuthor", author);
        model.addAttribute("searchTopic", topic);
        model.addAttribute("searchKeywords", keywords);
        model.addAttribute("currentSort", order.name());
        model.addAttribute("pageNumber", catalog.pageNumber());
        model.addAttribute("totalPages", catalog.totalPages());
        return "articles";
    }

    @GetMapping("/articles/{id}")
    public String showArticle(@SessionAttribute(name = "userId", required = false) Long userId,
                              @PathVariable("id") long articleId,
                              Model model) {
        if (userId == null) {
            return "redirect:/login";
        }

        model.addAttribute("article", requireArticle(userId, articleId));
        return "article-details";
    }

    @GetMapping("/articles/{id}/delete")
    public String showDeleteConfirmation(@SessionAttribute(name = "userId", required = false) Long userId,
                                         @PathVariable("id") long articleId,
                                         Model model) {
        if (userId == null) {
            return "redirect:/login";
        }

        model.addAttribute("article", requireArticle(userId, articleId));
        return "article-delete";
    }

    @PostMapping("/articles/{id}/delete")
    public String deleteArticle(@SessionAttribute(name = "userId", required = false) Long userId,
                                @PathVariable("id") long articleId) throws IOException {
        if (userId == null) {
            return "redirect:/login";
        }

        if (!articleService.deleteArticle(userId, articleId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return "redirect:/articles";
    }

    @GetMapping("/articles/{id}/edit")
    public String showEditForm(@SessionAttribute(name = "userId", required = false) Long userId,
                               @PathVariable("id") long articleId,
                               Model model) {
        if (userId == null) {
            return "redirect:/login";
        }

        return renderEditForm(userId, articleId, model);
    }

    @PostMapping("/articles/{id}/edit")
    public String editArticle(@SessionAttribute(name = "userId", required = false) Long userId,
                              @PathVariable("id") long articleId,
                              @RequestParam("title") String title,
                              @RequestParam("authors") String authors,
                              @RequestParam("topic") String topic,
                              @RequestParam("keywords") String keywords,
                              @RequestParam("publicationYear") String publicationYear,
                              Model model) {
        if (userId == null) {
            return "redirect:/login";
        }

        try {
            Article article = new Article(title, authors, topic, keywords, parsePublicationYear(publicationYear));
            if (!articleService.updateArticle(userId, articleId, article)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("form", Map.of(
                    "title", title,
                    "authors", authors,
                    "topic", topic,
                    "keywords", keywords,
                    "publicationYear", publicationYear
            ));
            return renderEditForm(userId, articleId, model);
        }

        return "redirect:/articles/" + articleId;
    }

    @GetMapping("/articles/{id}/pdf")
    public ResponseEntity<Resource> downloadPdf(
            @SessionAttribute(name = "userId", required = false) Long userId,
            @PathVariable("id") long articleId,
            HttpServletRequest request) {
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create(request.getContextPath() + "/login"))
                    .build();
        }

        PdfDownload pdf = articleService.findPdf(userId, articleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(pdf.filename(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(new FileSystemResource(pdf.path()));
    }

    @GetMapping("/articles/new")
    public String showCreateForm(@SessionAttribute(name = "userId", required = false) Long userId) {
        if (userId == null) {
            return "redirect:/login";
        }

        return "article-form";
    }

    @PostMapping("/articles/new")
    public String createArticle(@SessionAttribute(name = "userId", required = false) Long userId,
                                @RequestParam("title") String title,
                                @RequestParam("authors") String authors,
                                @RequestParam("topic") String topic,
                                @RequestParam("keywords") String keywords,
                                @RequestParam("publicationYear") String publicationYear,
                                @RequestParam(name = "pdf", required = false) MultipartFile pdf,
                                Model model) throws IOException {
        if (userId == null) {
            return "redirect:/login";
        }
        if (pdf == null || pdf.isEmpty() || pdf.getOriginalFilename() == null) {
            model.addAttribute("error", "Прикрепите PDF-файл");
            return "article-form";
        }

        try (InputStream input = pdf.getInputStream()) {
            Article article = new Article(title, authors, topic, keywords, parsePublicationYear(publicationYear));
            articleService.createArticle(userId, article, pdf.getOriginalFilename(), input);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "article-form";
        }

        return "redirect:/articles";
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String uploadTooLarge(Model model) {
        model.addAttribute("error", "PDF-файл должен быть не больше 10 МиБ");
        return "article-form";
    }

    private Article requireArticle(long userId, long articleId) {
        return articleService.findArticle(userId, articleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private String renderEditForm(long userId, long articleId, Model model) {
        model.addAttribute("article", requireArticle(userId, articleId));
        model.addAttribute("editing", true);
        return "article-form";
    }

    private int parsePublicationYear(String publicationYear) {
        try {
            return Integer.parseInt(publicationYear);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Год публикации должен быть положительным целым числом", e);
        }
    }

    private CatalogSort parseCatalogSort(String sort) {
        try {
            return CatalogSort.valueOf(sort);
        } catch (IllegalArgumentException e) {
            return CatalogSort.TITLE_ASC;
        }
    }

    private int parsePageNumber(String page) {
        try {
            return Integer.parseInt(page);
        } catch (NumberFormatException e) {
            return 1;
        }
    }
}
