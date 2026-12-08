package com.interviewai.backend.dto;

import java.util.List;

public class GenerateQuestionsResponse {

    private List<String> questions;

    public GenerateQuestionsResponse(List<String> questions) {
        this.questions = questions;
    }

    public List<String> getQuestions() {
        return questions;
    }

}