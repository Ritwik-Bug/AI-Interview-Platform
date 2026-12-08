package com.interviewai.backend.dto;

import java.util.List;

public class GenerateFeedbackResponse {

    private int overallScore;
    private String headline;
    private String summary;
    private List<QuestionFeedback> breakdown;

    public GenerateFeedbackResponse(
            int overallScore,
            String headline,
            String summary,
            List<QuestionFeedback> breakdown
    ) {
        this.overallScore = overallScore;
        this.headline = headline;
        this.summary = summary;
        this.breakdown = breakdown;
    }

    public int getOverallScore() {
        return overallScore;
    }

    public String getHeadline() {
        return headline;
    }

    public String getSummary() {
        return summary;
    }

    public List<QuestionFeedback> getBreakdown() {
        return breakdown;
    }

}