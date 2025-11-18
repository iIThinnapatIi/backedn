// src/main/java/com/example/backend1/analysis/web/SentimentLabelController.java
package com.example.backend1.Analysis.wed;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/labels")
public class SentimentLabelController {

    private final JdbcTemplate jdbc;

    public SentimentLabelController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostMapping("/sentiment")
    public Map<String, Object> saveSentimentLabel(@RequestBody Map<String, Object> body) {

        Long sourceId      = ((Number) body.get("sourceId")).longValue();
        String sourceTable = (String) body.getOrDefault("sourceTable", "tweet_analysis");
        String text        = (String) body.getOrDefault("text", "");
        String origLabel   = (String) body.getOrDefault("origLabel", "");
        String newLabel    = (String) body.getOrDefault("newLabel", "");
        String user        = (String) body.getOrDefault("user", "Unknown");

        jdbc.update("""
            INSERT INTO sentiment_labels
              (source_table, source_id, text, orig_label, new_label, corrected_by)
            VALUES (?, ?, ?, ?, ?, ?)
        """, sourceTable, sourceId, text, origLabel, newLabel, user);

        return Map.of(
                "status", "ok",
                "sourceId", sourceId
        );
    }
}