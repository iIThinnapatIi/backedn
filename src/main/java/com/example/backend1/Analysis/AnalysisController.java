package com.example.backend1.Analysis;

import com.example.backend1.Pantip.PantipComment;
import com.example.backend1.Pantip.PantipCommentRepository;
import com.example.backend1.Pantip.PantipPost;
import com.example.backend1.Pantip.PantipPostRepository;
import com.example.backend1.Twitter.Tweet;
import com.example.backend1.Twitter.TweetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/analysis")
@CrossOrigin(origins = "*")
public class AnalysisController {

    private static final Logger log = LoggerFactory.getLogger(AnalysisController.class);

    private final SentimentClient sentimentClient;
    private final AnalysisRepository analysisRepo;
    private final TweetRepository tweetRepo;
    private final PantipPostRepository pantipPostRepo;
    private final PantipCommentRepository pantipCommentRepo;

    public AnalysisController(
            SentimentClient sentimentClient,
            AnalysisRepository analysisRepo,
            TweetRepository tweetRepo,
            PantipPostRepository pantipPostRepo,
            PantipCommentRepository pantipCommentRepo
    ) {
        this.sentimentClient = sentimentClient;
        this.analysisRepo = analysisRepo;
        this.tweetRepo = tweetRepo;
        this.pantipPostRepo = pantipPostRepo;
        this.pantipCommentRepo = pantipCommentRepo;
    }

    // --- test ping ---
    @GetMapping("/ping")
    public String ping() {
        return "OK";
    }

    // --- test echo body ---
    @PostMapping("/echo")
    public Map<String, Object> echo(@RequestBody Map<String, Object> body) {
        return body;
    }

    // --- วิเคราะห์ข้อความเดียว (ใช้ตอนหน้าเว็บยิงทีละโพสต์) ---
    @PostMapping("/text")
    public AnalysisResult analyze(@RequestBody TextRequest request) {

        log.info("Analyze text = {}", request.getText());

        AnalysisResult result = new AnalysisResult();
        result.setText(request.getText());

        // 1) โมเดล sentiment แบบเร็ว
        QuickSentimentResponse quick = sentimentClient.quick(request.getText());
        log.info("Quick result label={}, score={}", quick.getLabel(), quick.getScore());

        result.setSentimentLabel(quick.getLabel());
        result.setSentimentScore(quick.getScore());

        // 2) โมเดล ABSA
        AbsaResponse absa = sentimentClient.absa(request.getText());
        log.info("ABSA raw = {}", absa.getRaw());
        result.setAbsaRaw(absa.getRaw());

        return result;
    }

    // ===========================
    //        BATCH MODE
    // ===========================

    /**
     * ดึงข้อมูลจาก tweet, pantip_post, pantip_comment
     * ยิงไปหา Python (Sentiment API) แล้วเซฟลง social_analysis
     */
    @PostMapping("/batch/all")
    @Transactional
    public Map<String, Object> batchAll() {

        int fromTweets = analyzeTweets();
        int fromPantipPosts = analyzePantipPosts();
        int fromPantipComments = analyzePantipComments();

        Map<String, Object> summary = new HashMap<>();
        summary.put("tweets_inserted", fromTweets);
        summary.put("pantip_posts_inserted", fromPantipPosts);
        summary.put("pantip_comments_inserted", fromPantipComments);

        log.info("Batch summary = {}", summary);
        return summary;
    }

    // ---------- helper: tweet ----------
    private int analyzeTweets() {
        List<Tweet> tweets = tweetRepo.findAll();
        int inserted = 0;

        for (Tweet t : tweets) {
            String id = String.valueOf(t.getId());

            // กันซ้ำ: ถ้าเคยวิเคราะห์แล้ว ข้าม
            if (analysisRepo.existsById(id)) {
                continue;
            }

            String text = t.getText();
            if (text == null || text.isBlank()) {
                continue;
            }

            QuickSentimentResponse quick = sentimentClient.quick(text);
            AbsaResponse absa = sentimentClient.absa(text);

            Analysis row = new Analysis();
            row.setId(id);
            row.setText(text);

            try {
                // ถ้า field createdAt เป็น LocalDateTime
                row.setCreatedAt(t.getCreatedAt().toString());
            } catch (Exception ex) {
                row.setCreatedAt(null);
            }

            row.setPlatform("twitter");
            row.setFaculty("ไม่ระบุ");
            row.setSentiment(quick.getLabel());
            row.setNsfw("normal");
            row.setPoliteness("polite");
            row.setFinalLabel(quick.getLabel());

            analysisRepo.save(row);
            inserted++;
        }

        log.info("analyzeTweets() inserted {}", inserted);
        return inserted;
    }

    // ---------- helper: Pantip Post ----------
    private int analyzePantipPosts() {
        List<PantipPost> posts = pantipPostRepo.findAll();
        int inserted = 0;

        for (PantipPost p : posts) {
            String id = String.valueOf(p.getId());

            if (analysisRepo.existsById(id)) {
                continue;
            }

            // ใช้ content เป็นตัววิเคราะห์
            String text = p.getContent();
            if (text == null || text.isBlank()) {
                continue;
            }

            QuickSentimentResponse quick = sentimentClient.quick(text);
            AbsaResponse absa = sentimentClient.absa(text);

            Analysis row = new Analysis();
            row.setId(id);
            row.setText(text);

            try {
                row.setCreatedAt(p.getPostTime().toString());
            } catch (Exception ex) {
                row.setCreatedAt(null);
            }

            row.setPlatform("pantip_post");
            row.setFaculty("ไม่ระบุ");
            row.setSentiment(quick.getLabel());
            row.setNsfw("normal");
            row.setPoliteness("polite");
            row.setFinalLabel(quick.getLabel());

            analysisRepo.save(row);
            inserted++;
        }

        log.info("analyzePantipPosts() inserted {}", inserted);
        return inserted;
    }

    // ---------- helper: Pantip Comment ----------
    private int analyzePantipComments() {
        List<PantipComment> comments = pantipCommentRepo.findAll();
        int inserted = 0;

        for (PantipComment c : comments) {
            // prefix กัน id ชนกับ post
            String id = "cmt-" + c.getId();

            if (analysisRepo.existsById(id)) {
                continue;
            }

            String text = c.getText();
            if (text == null || text.isBlank()) {
                continue;
            }

            QuickSentimentResponse quick = sentimentClient.quick(text);
            AbsaResponse absa = sentimentClient.absa(text);

            Analysis row = new Analysis();
            row.setId(id);
            row.setText(text);

            try {
                row.setCreatedAt(c.getCommentedAt().toString());
            } catch (Exception ex) {
                row.setCreatedAt(null);
            }

            row.setPlatform("pantip_comment");
            row.setFaculty("ไม่ระบุ");
            row.setSentiment(quick.getLabel());
            row.setNsfw("normal");
            row.setPoliteness("polite");
            row.setFinalLabel(quick.getLabel());

            analysisRepo.save(row);
            inserted++;
        }

        log.info("analyzePantipComments() inserted {}", inserted);
        return inserted;
    }

}
