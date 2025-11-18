package com.example.backend1.Analysis;

import jakarta.persistence.*;

@Entity
@Table(name = "social_analysis")
public class Analysis {

    @Id
    // ถ้าในตารางเป็น VARCHAR ก็ไม่ต้องใส่ @GeneratedValue
    @Column(name = "id")
    private String id;

    @Lob
    @Column(name = "text", columnDefinition = "TEXT")
    private String text;

    @Column(name = "created_at")
    private String createdAt;   // ตอนนี้ใช้ String ไปก่อน ให้ตรงกับโค้ดที่เรียก setCreatedAt(String)

    @Column(name = "platform")
    private String platform;

    @Column(name = "faculty")
    private String faculty;

    @Column(name = "sentiment")
    private String sentiment;

    @Column(name = "nsfw")
    private String nsfw;

    @Column(name = "politeness")
    private String politeness;

    @Column(name = "final_label")
    private String finalLabel;

    // -----------------------
    //  Getter / Setter ทั้งหมด
    // -----------------------

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getFaculty() {
        return faculty;
    }

    public void setFaculty(String faculty) {
        this.faculty = faculty;
    }

    public String getSentiment() {
        return sentiment;
    }

    public void setSentiment(String sentiment) {
        this.sentiment = sentiment;
    }

    public String getNsfw() {
        return nsfw;
    }

    public void setNsfw(String nsfw) {
        this.nsfw = nsfw;
    }

    public String getPoliteness() {
        return politeness;
    }

    public void setPoliteness(String politeness) {
        this.politeness = politeness;
    }

    public String getFinalLabel() {
        return finalLabel;
    }

    public void setFinalLabel(String finalLabel) {
        this.finalLabel = finalLabel;
    }
}
