package com.example.backend1.Analysis;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class SentimentClient {

    private static final Logger log = LoggerFactory.getLogger(SentimentClient.class);

    private final WebClient webClient;

    public SentimentClient() {
        this.webClient = WebClient.builder()
                .baseUrl("http://127.0.0.1:8000")   // ชี้ไปหา FastAPI
                .build();
    }

    public QuickSentimentResponse quick(String text) {
        try {
            return webClient.post()
                    .uri("/sentiment/quick")
                    .bodyValue(new TextRequest(text))
                    .retrieve()
                    .bodyToMono(QuickSentimentResponse.class)
                    .block();
        } catch (Exception ex) {
            log.error("Error calling /sentiment/quick", ex);
            QuickSentimentResponse fallback = new QuickSentimentResponse();
            fallback.setLabel("error");
            fallback.setScore(0.0);
            fallback.setRaw("error: " + ex.getClass().getSimpleName());
            return fallback;
        }
    }

    public AbsaResponse absa(String text) {
        try {
            return webClient.post()
                    .uri("/sentiment/absa")
                    .bodyValue(new TextRequest(text))
                    .retrieve()
                    .bodyToMono(AbsaResponse.class)
                    .block();
        } catch (Exception ex) {
            log.error("Error calling /sentiment/absa", ex);
            AbsaResponse fallback = new AbsaResponse();
            fallback.setRaw("error: " + ex.getClass().getSimpleName());
            return fallback;
        }
    }
}
