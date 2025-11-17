package com.example.backend1.Pantip;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "pantip_comment")      // ชื่อตารางใน MySQL
@Data
@NoArgsConstructor
public class PantipComment {

    @Id
    private Long id;                 // PK

    private String author;

    @Column(name = "commented_at")
    private String commentedAt;

    @Column(columnDefinition = "TEXT")
    private String text;

    @Column(name = "post_id")
    private Long postId;
}
