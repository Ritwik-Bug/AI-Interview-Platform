package com.interviewai.backend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interviewai.backend.dto.GenerateFeedbackResponse;
import com.interviewai.backend.dto.QuestionAnswerPair;
import com.interviewai.backend.dto.QuestionFeedback;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FeedbackGenerationService {

    private final GeminiApiClient geminiApiClient;
    private final ObjectMapper objectMapper;


    public FeedbackGenerationService(GeminiApiClient geminiApiClient) {
        this.geminiApiClient = geminiApiClient;
        this.objectMapper = new ObjectMapper();
    }


    public GenerateFeedbackResponse generateFeedback(List<QuestionAnswerPair> qaPairs) {

        String prompt = buildPrompt(qaPairs);

        String cleanedText = geminiApiClient.generateText(prompt);

        List<ScoredItem> scoredItems = parseScores(cleanedText, qaPairs.size());

        return buildFinalResponse(qaPairs, scoredItems);

    }


    private String buildPrompt(List<QuestionAnswerPair> qaPairs) {

        StringBuilder qaText = new StringBuilder();

        for (int i = 0; i < qaPairs.size(); i++) {

            QuestionAnswerPair pair = qaPairs.get(i);

            String answer = pair.getAnswer() == null || pair.getAnswer().isBlank()
                    ? "(no answer given)"
                    : pair.getAnswer();

            qaText.append("Q").append(i + 1).append(": ").append(pair.getQuestion())
                    .append("\nA").append(i + 1).append(": ").append(answer)
                    .append("\n\n");

        }

        return "You are an experienced technical interviewer grading a mock " +
                "interview. For EACH question/answer pair below, give a score " +
                "from 0-100 based on relevance, clarity, and depth, plus a short " +
                "one-sentence note of feedback. An unanswered question gets a " +
                "score of 0. Respond with ONLY a JSON array, one object per " +
                "question, in the same order as given, with this exact shape: " +
                "[{\"score\": 85, \"note\": \"Clear and specific example.\"}]. " +
                "No markdown, no code fences, no explanation - just the raw " +
                "JSON array with exactly " + qaPairs.size() + " items.\n\n" +
                qaText;

    }


    private List<ScoredItem> parseScores(String cleanedText, int expectedCount) {

        try {

            List<ScoredItem> items = objectMapper.readValue(
                    cleanedText,
                    new TypeReference<List<ScoredItem>>() {}
            );

            if (items.size() != expectedCount) {
                throw new IllegalStateException(
                        "AI returned " + items.size() + " scores but expected " +
                                expectedCount + "."
                );
            }

            return items;

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Could not parse feedback from the AI's response. Details: " +
                            e.getMessage()
            );

        }

    }


    private GenerateFeedbackResponse buildFinalResponse(
            List<QuestionAnswerPair> qaPairs,
            List<ScoredItem> scoredItems
    ) {

        List<QuestionFeedback> breakdown = new ArrayList<>();

        int total = 0;

        for (int i = 0; i < qaPairs.size(); i++) {

            QuestionAnswerPair pair = qaPairs.get(i);
            ScoredItem scored = scoredItems.get(i);

            int clampedScore = Math.max(0, Math.min(100, scored.score));

            total += clampedScore;

            breakdown.add(new QuestionFeedback(
                    pair.getQuestion(),
                    pair.getAnswer(),
                    clampedScore,
                    scored.note
            ));

        }

        int overallScore = qaPairs.isEmpty() ? 0 : total / qaPairs.size();

        String headline;

        if (overallScore >= 80) {
            headline = "Excellent work!";
        } else if (overallScore >= 60) {
            headline = "Good effort!";
        } else {
            headline = "Keep practicing!";
        }

        String summary = "You answered " + qaPairs.size() +
                " questions. Detailed, specific answers score best.";

        return new GenerateFeedbackResponse(overallScore, headline, summary, breakdown);

    }


    private static class ScoredItem {

        public int score;
        public String note;

    }

}