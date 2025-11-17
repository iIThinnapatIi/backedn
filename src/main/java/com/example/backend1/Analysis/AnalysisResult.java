package com.example.backend1.Analysis;

public class AnalysisResult {

    private String text;
    private String sentimentLabel;
    private double sentimentScore;
    private String absaRaw;

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getSentimentLabel() {
        return sentimentLabel;
    }

    public void setSentimentLabel(String sentimentLabel) {
        this.sentimentLabel = sentimentLabel;
    }

    public double getSentimentScore() {
        return sentimentScore;
    }

    public void setSentimentScore(double sentimentScore) {
        this.sentimentScore = sentimentScore;
    }

    public String getAbsaRaw() {
        return absaRaw;
    }

    public void setAbsaRaw(String absaRaw) {
        this.absaRaw = absaRaw;
    }
}
