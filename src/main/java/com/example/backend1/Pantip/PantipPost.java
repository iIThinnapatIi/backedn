package com.example.backend1.Pantip;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "pantip_post")
@Data
@NoArgsConstructor
public class PantipPost {

    @Id
    private Long id;

    private String preview;
    private String title;
    private String url;
    private String author;

    @Column(columnDefinition = "TEXT")
    private String content;

    private String sentiment;

    @Column(name = "post_time")
    private String postTime;

    public PantipPost(String title, String link, String preview) {
    }
}
