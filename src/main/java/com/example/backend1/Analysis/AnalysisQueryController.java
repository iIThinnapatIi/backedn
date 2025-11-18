package com.example.backend1.Analysis;

import com.example.backend1.Twitter.Tweet;
import com.example.backend1.Twitter.TweetRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AnalysisQueryController {

    private final AnalysisRepository analysisRepo;
    private final TweetRepository tweetRepo;

    public AnalysisQueryController(
            AnalysisRepository analysisRepo,
            TweetRepository tweetRepo
    ) {
        this.analysisRepo = analysisRepo;
        this.tweetRepo = tweetRepo;
    }

    /**
     * ===========================
     *  GET /api/analysis
     *  ดึงรายการ analysis ทั้งหมด (ให้หน้า Dashboard / Mentions ใช้)
     *  รองรับ query พื้นฐาน: q, faculty, sentiment
     * ===========================
     */
    @GetMapping("/analysis")
    public List<Analysis> list(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "faculty", required = false) String faculty,
            @RequestParam(name = "sentiment", required = false) String sentiment
    ) {
        List<Analysis> all = analysisRepo.findAll();

        return all.stream()
                .filter(a -> {
                    if (q == null || q.isBlank()) return true;
                    String text = Optional.ofNullable(a.getText()).orElse("");
                    return text.contains(q);
                })
                .filter(a -> {
                    if (faculty == null || faculty.isBlank() || "ทั้งหมด".equals(faculty)) return true;
                    return faculty.equalsIgnoreCase(
                            Optional.ofNullable(a.getFaculty()).orElse("")
                    );
                })
                .filter(a -> {
                    if (sentiment == null || sentiment.isBlank() || "ทั้งหมด".equals(sentiment)) return true;
                    return sentiment.equalsIgnoreCase(
                            Optional.ofNullable(a.getSentiment()).orElse("")
                    );
                })
                .collect(Collectors.toList());
    }

    /**
     * ===========================
     *  GET /api/tweet-dates
     *  ให้ min/max date ของ tweet (ใช้วาดกราฟ trend)
     * ===========================
     */
    @GetMapping("/tweet-dates")
    public Map<String, String> tweetDates() {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd[ HH:mm:ss]");

        List<Analysis> tweets = analysisRepo.findAll().stream()
                .filter(a -> "twitter".equalsIgnoreCase(a.getPlatform()))
                .collect(Collectors.toList());

        LocalDate min = null;
        LocalDate max = null;

        for (Analysis a : tweets) {
            String created = a.getCreatedAt();
            if (created == null || created.isBlank()) continue;

            try {
                // ตัดเอาเฉพาะ yyyy-MM-dd พอ
                String datePart = created.substring(0, 10);
                LocalDate d = LocalDate.parse(datePart, DateTimeFormatter.ofPattern("yyyy-MM-dd"));

                if (min == null || d.isBefore(min)) min = d;
                if (max == null || d.isAfter(max)) max = d;
            } catch (Exception ignore) {
                // ถ้า parse ไม่ได้ก็ข้าม
            }
        }

        Map<String, String> m = new HashMap<>();
        m.put("minDate", min != null ? min.toString() : null);
        m.put("maxDate", max != null ? max.toString() : null);
        return m;
    }
}
