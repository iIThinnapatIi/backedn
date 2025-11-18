package com.example.backend1.Pantip;

import jakarta.persistence.*;

@Entity
@Table(name = "pantip_comment")
public class PantipComment {

    @Id
    private Long id;     // PK

    private String author;

    @Column(name = "commented_at")
    private String commentedAt;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String text;

    @Column(name = "post_id")
    private Long postId;

    public PantipComment() {
    }

    // ---------- getters / setters ----------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getCommentedAt() {
        return commentedAt;
    }

    public void setCommentedAt(String commentedAt) {
        this.commentedAt = commentedAt;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }
}
