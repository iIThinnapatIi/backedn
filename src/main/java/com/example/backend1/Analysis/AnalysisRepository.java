package com.example.backend1.Analysis;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Map;

public interface AnalysisRepository extends JpaRepository<Analysis, String> {

    // ---------- สรุปจำนวนตาม sentiment (positive / neutral / negative) ----------
    long countBySentiment(String sentiment);

    // ---------- นับจำนวนตาม faculty (ใช้ทำกราฟ Top Faculties) ----------
    @Query(
            value = """
                SELECT 
                    faculty AS faculty,
                    COUNT(*) AS cnt
                FROM social_analysis
                GROUP BY faculty
                """,
            nativeQuery = true
    )
    List<Map<String, Object>> countGroupByFaculty();

    // ---------- นับจำนวนตามวันที่ (ใช้ทำกราฟ Mentions Trend) ----------
    @Query(
            value = """
                SELECT 
                    DATE(created_at) AS date,
                    COUNT(*) AS cnt
                FROM social_analysis
                GROUP BY DATE(created_at)
                ORDER BY DATE(created_at)
                """,
            nativeQuery = true
    )
    List<Map<String, Object>> countGroupByDate();

    // ---------- Top 5 ของแต่ละ sentiment (ใช้ใน Top 5 Positive / Negative) ----------
    // จะคืนมา 5 แถวล่าสุด ตาม createdAt จากตาราง social_analysis
    List<Analysis> findTop5BySentimentOrderByCreatedAtDesc(String sentiment);
}
