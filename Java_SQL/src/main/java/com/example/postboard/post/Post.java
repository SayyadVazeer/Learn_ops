package com.example.postboard.post;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import com.example.postboard.user.AppUser;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * A single post. Tables are created by Flyway (src/main/resources/db/migration),
 * never by Hibernate, so this class only describes the mapping.
 */
@Entity
@Table(name = "posts")
public class Post {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, uuuu", Locale.ENGLISH).withZone(ZoneId.systemDefault());

    /** Colours used for the author avatar bubble in the UI. */
    private static final String[] AVATAR_COLORS = {
            "#4f46e5", "#0ea5e9", "#0d9488", "#d97706", "#db2777", "#7c3aed"
    };

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 80)
    private String author;

    /** The account that wrote it. NULL for the sample posts seeded by Flyway. */
    @Column(name = "author_id")
    private Long authorId;

    /** When true the visible author is "Anonymous" but ownership stays intact. */
    @Column(name = "is_anonymous", nullable = false)
    private boolean anonymous;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Column(nullable = false)
    private int likes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    // --- view helpers: used from Thymeleaf as ${post.excerpt}, ${post.createdLabel}, ... ---

    public String getExcerpt() {
        String text = content == null ? "" : content.replaceAll("\\s+", " ").trim();
        if (text.length() <= 180) {
            return text;
        }
        int cut = text.lastIndexOf(' ', 180);
        return text.substring(0, cut > 40 ? cut : 180) + "…";
    }

    /** Used from Thymeleaf as ${post.isOwnedBy(currentUser)}. */
    public boolean isOwnedBy(AppUser user) {
        return user != null && user.getId() != null && user.getId().equals(authorId);
    }

    public String getInitials() {
        if (author == null || author.isBlank()) {
            return "?";
        }
        String[] parts = author.trim().split("\\s+");
        StringBuilder initials = new StringBuilder();
        for (int i = 0; i < Math.min(parts.length, 2); i++) {
            initials.append(Character.toUpperCase(parts[i].charAt(0)));
        }
        return initials.toString();
    }

    public String getAvatarColor() {
        String key = author == null ? "" : author;
        return AVATAR_COLORS[Math.floorMod(key.hashCode(), AVATAR_COLORS.length)];
    }

    public String getCreatedLabel() {
        return createdAt == null ? "" : DATE_FORMAT.format(createdAt);
    }

    public String getUpdatedLabel() {
        return updatedAt == null ? "" : DATE_FORMAT.format(updatedAt);
    }

    public boolean isEdited() {
        return createdAt != null && updatedAt != null && updatedAt.isAfter(createdAt.plusSeconds(60));
    }

    public int getReadingMinutes() {
        String text = content == null ? "" : content.trim();
        if (text.isEmpty()) {
            return 1;
        }
        int words = text.split("\\s+").length;
        return Math.max(1, Math.round(words / 200f));
    }

    // --- getters / setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public boolean isAnonymous() {
        return anonymous;
    }

    public void setAnonymous(boolean anonymous) {
        this.anonymous = anonymous;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
