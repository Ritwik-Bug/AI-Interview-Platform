package com.interviewai.backend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionGenerationService {

    private final GeminiApiClient geminiApiClient;
    private final ObjectMapper objectMapper;


    public QuestionGenerationService(GeminiApiClient geminiApiClient) {
        this.geminiApiClient = geminiApiClient;
        this.objectMapper = new ObjectMapper();
    }


    public List<String> generateQuestions(String resumeText, int questionCount) {

        String prompt = buildPrompt(resumeText, questionCount);

        // GeminiApiClient handles the HTTP call, retries on
        // temporary errors (503/429), and returns cleaned text -
        // we just need to parse OUR expected shape out of it.
        String cleanedText = geminiApiClient.generateText(prompt);

        return parseQuestions(cleanedText);

    }


    private String buildPrompt(String resumeText, int questionCount) {

        return "You are an experienced technical interviewer. Based on the " +
                "resume text below, generate exactly " + questionCount +
                " interview questions tailored to this person's actual skills, " +
                "projects, and experience. Mix in some behavioral questions too. " +
                "Respond with ONLY a JSON array of strings - no markdown, no code " +
                "fences, no explanation, just the raw JSON array. Example format: " +
                "[\"Question one?\", \"Question two?\"]\n\n" +
                "Resume:\n" + resumeText;

    }


    private List<String> parseQuestions(String cleanedText) {

        try {

            List<String> questions = objectMapper.readValue(
                    cleanedText,
                    new TypeReference<List<String>>() {}
            );

            if (questions.isEmpty()) {
                throw new IllegalStateException("AI returned no questions.");
            }

            return questions;

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Could not parse questions from the AI's response. Details: " +
                            e.getMessage()
            );

        }

    }

}