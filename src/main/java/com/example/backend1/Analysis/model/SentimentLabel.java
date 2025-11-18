// src/main/java/com/example/backend1/analysis/model/SentimentLabel.java
package com.example.backend1.Analysis.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sentiment_labels")
public class SentimentLabel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // id ของทวีต / โพสต์ ต้นฉบับ
    @Column(name = "source_id")
    private String sourceId;

    @Column(name = "source_table")
    private String sourceTable;   // เช่น "tweet_analysis"

    @Column(columnDefinition = "TEXT")
    private String text;          // ข้อความโพสต์

    @Column(name = "orig_label")
    private String origLabel;     // ที่โมเดลเดิมให้มา

    @Column(name = "new_label")
    private String newLabel;      // ที่คนแก้

    @Column(name = "username")
    private String username;      // คนแก้ เช่น "Demo Admin"

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    // ===== getters / setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSourceId() { return sourceId; }
    public void setSourceId(String sourceId) { this.sourceId = sourceId; }

    public String getSourceTable() { return sourceTable; }
    public void setSourceTable(String sourceTable) { this.sourceTable = sourceTable; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getOrigLabel() { return origLabel; }
    public void setOrigLabel(String origLabel) { this.origLabel = origLabel; }

    public String getNewLabel() { return newLabel; }
    public void setNewLabel(String newLabel) { this.newLabel = newLabel; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}