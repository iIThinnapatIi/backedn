package com.example.backend1.Analysis;

public class QuickSentimentResponse {
    private String label;
    private double score;

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }

    public void setRaw(String s) {
    }
}
