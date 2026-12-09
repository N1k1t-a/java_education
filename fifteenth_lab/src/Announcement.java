import java.time.LocalDateTime;

public class Announcement {
    private final String username;
    private final LocalDateTime createdAt;
    private final String text;
    private final int id;

    public Announcement(String username, LocalDateTime createdAt, String text, int id) {
        this.username = username;
        this.createdAt = createdAt;
        this.text = text;
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getText() {
        return text;
    }

    public int getId() {
        return id;
    }

}
