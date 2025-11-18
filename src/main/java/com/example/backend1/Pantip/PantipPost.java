package com.example.backend1.Pantip;

import jakarta.persistence.*;

@Entity
@Table(name = "pantip_post")
public class PantipPost {

    @Id
    private Long id;

    private String preview;
    private String title;
    private String url;
    private String author;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String content;

    private String sentiment;

    @Column(name = "post_time")
    private String postTime;

    public PantipPost() {
    }

    public PantipPost(String title, String link, String preview) {
        this.title = title;
        this.url = link;
        this.preview = preview;
    }

    // ---------- getters / setters ----------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPreview() {
        return preview;
    }

    public void setPreview(String preview) {
        this.preview = preview;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSentiment() {
        return sentiment;
    }

    public void setSentiment(String sentiment) {
        this.sentiment = sentiment;
    }

    public String getPostTime() {
        return postTime;
    }

    public void setPostTime(String postTime) {
        this.postTime = postTime;
    }
}
