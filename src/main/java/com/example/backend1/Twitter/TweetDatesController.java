package com.example.backend1.Twitter;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

/**
 * ให้ frontend ใช้กำหนดช่วงวันที่ของ tweet
 * GET /tweet-dates  -> { "min": "...", "max": "..." }
 */
@RestController
@CrossOrigin(origins = "*")
public class TweetDatesController {

    private final TweetRepository tweetRepo;

    public TweetDatesController(TweetRepository tweetRepo) {
        this.tweetRepo = tweetRepo;
    }

    @GetMapping("/tweet-dates")
    public Map<String, String> getTweetDates() {
        // ถ้ายังไม่มี method หา min/max ใน repo จะใส่ค่า fix ไปก่อนก็ได้
        Map<String, String> m = new HashMap<>();
        m.put("min", "2024-01-01");
        m.put("max", "2024-12-31");
        return m;
    }
}
