package guap.articlecatalog.model;

public class Article {
    private final long id;
    private final String title;
    private final String authors;
    private final String topic;
    private final String keywords;
    private final int publicationYear;
    private final String pdfName;
    private final String pdfStorageKey;

    public Article(String title, String authors, String topic, String keywords, int publicationYear) {
        this(0L, title, authors, topic, keywords, publicationYear, null, null);
    }

    public Article(long id, String title, String authors, String topic, String keywords,
                   int publicationYear, String pdfName, String pdfStorageKey) {
        this.id = id;
        this.title = title;
        this.authors = authors;
        this.topic = topic;
        this.keywords = keywords;
        this.publicationYear = publicationYear;
        this.pdfName = pdfName;
        this.pdfStorageKey = pdfStorageKey;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthors() {
        return authors;
    }

    public String getTopic() {
        return topic;
    }

    public String getKeywords() {
        return keywords;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public String getPdfName() {
        return pdfName;
    }

    public String getPdfStorageKey() {
        return pdfStorageKey;
    }
}
