package com.example.backend1.Analysis;

import com.example.backend1.Twitter.Tweet;
import com.example.backend1.Twitter.TweetRepository;
import com.example.backend1.Pantip.PantipPost;
import com.example.backend1.Pantip.PantipPostRepository;
import com.example.backend1.Pantip.PantipComment;
import com.example.backend1.Pantip.PantipCommentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class BatchAnalysisService {

    private final SentimentClient sentimentClient;
    private final TweetRepository tweetRepository;
    private final PantipPostRepository pantipPostRepository;
    private final PantipCommentRepository pantipCommentRepository;
    private final AnalysisRepository analysisRepository;

    public BatchAnalysisService(SentimentClient sentimentClient,
                                TweetRepository tweetRepository,
                                PantipPostRepository pantipPostRepository,
                                PantipCommentRepository pantipCommentRepository,
                                AnalysisRepository analysisRepository) {
        this.sentimentClient = sentimentClient;
        this.tweetRepository = tweetRepository;
        this.pantipPostRepository = pantipPostRepository;
        this.pantipCommentRepository = pantipCommentRepository;
        this.analysisRepository = analysisRepository;
    }

    @Transactional
    public int analyzeAll() {
        int total = 0;
        total += analyzeTweets();
        total += analyzePantipPosts();
        total += analyzePantipComments();
        return total;
    }

    // ---------- Twitter ----------
    private int analyzeTweets() {
        List<Tweet> tweets = tweetRepository.findAll();
        int count = 0;

        for (Tweet t : tweets) {
            String text = t.getText();
            if (text == null || text.isBlank()) continue;

            QuickSentimentResponse quick = sentimentClient.quick(text);

            Analysis a = new Analysis();
            a.setId(UUID.randomUUID().toString());
            a.setText(text);
            a.setCreatedAt(t.getCreatedAt());   // column created_at ใน tweet
            a.setPlatform("twitter");
            a.setFaculty("ไม่ระบุ");
            a.setSentiment(quick.getLabel());
            a.setNsfw("normal");
            a.setPoliteness("polite");
            a.setFinalLabel(quick.getLabel());

            analysisRepository.save(a);
            count++;
        }

        return count;
    }

    // ---------- Pantip Post ----------
    private int analyzePantipPosts() {
        List<PantipPost> posts = pantipPostRepository.findAll();
        int count = 0;

        for (PantipPost p : posts) {
            String text = p.getContent();
            if (text == null || text.isBlank()) continue;

            QuickSentimentResponse quick = sentimentClient.quick(text);

            Analysis a = new Analysis();
            a.setId(UUID.randomUUID().toString());
            a.setText(text);
            a.setCreatedAt(p.getPostTime());   // column post_time ใน pantip_post
            a.setPlatform("pantip_post");
            a.setFaculty("ไม่ระบุ");
            a.setSentiment(quick.getLabel());
            a.setNsfw("normal");
            a.setPoliteness("polite");
            a.setFinalLabel(quick.getLabel());

            analysisRepository.save(a);
            count++;
        }

        return count;
    }

    // ---------- Pantip Comment ----------
    private int analyzePantipComments() {
        List<PantipComment> comments = pantipCommentRepository.findAll();
        int count = 0;

        for (PantipComment c : comments) {
            String text = c.getText();
            if (text == null || text.isBlank()) continue;

            QuickSentimentResponse quick = sentimentClient.quick(text);

            Analysis a = new Analysis();
            a.setId(UUID.randomUUID().toString());
            a.setText(text);
            a.setCreatedAt(c.getCommentedAt());   // column commented_at ใน pantip_comment
            a.setPlatform("pantip_comment");
            a.setFaculty("ไม่ระบุ");
            a.setSentiment(quick.getLabel());
            a.setNsfw("normal");
            a.setPoliteness("polite");
            a.setFinalLabel(quick.getLabel());

            analysisRepository.save(a);
            count++;
        }

        return count;
    }
}
