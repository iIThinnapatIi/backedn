package com.example.backend1.Analysis;

import com.example.backend1.Pantip.PantipCommentRepository;
import com.example.backend1.Pantip.PantipPostRepository;
import com.example.backend1.Twitter.TweetRepository;
import org.springframework.stereotype.Service;

@Service
public class BatchAnalysisService {

    private final OnnxSentimentService onnx;
    private final AnalysisRepository analysisRepo;
    private final TweetRepository tweetRepo;
    private final PantipPostRepository pantipPostRepo;
    private final PantipCommentRepository pantipCommentRepo;

    public BatchAnalysisService(
            OnnxSentimentService onnx,
            AnalysisRepository analysisRepo,
            TweetRepository tweetRepo,
            PantipPostRepository pantipPostRepo,
            PantipCommentRepository pantipCommentRepo
    ) {
        this.onnx = onnx;
        this.analysisRepo = analysisRepo;
        this.tweetRepo = tweetRepo;
        this.pantipPostRepo = pantipPostRepo;
        this.pantipCommentRepo = pantipCommentRepo;
    }

    // ตอนนี้เราใช้ batch ทั้งหมดผ่าน AnalysisController (/analysis/batch/all)
    // ถ้าอนาคตอยากมี service แยกสำหรับ scheduling ค่อยมาเติม method ที่นี่ได้
}
