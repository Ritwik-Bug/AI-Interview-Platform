package com.interviewai.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class GenerateFeedbackRequest {

    @NotEmpty(message = "At least one question/answer pair is required")
    @Valid
    private List<QuestionAnswerPair> qaPairs;


    public List<QuestionAnswerPair> getQaPairs() {
        return qaPairs;
    }

    public void setQaPairs(List<QuestionAnswerPair> qaPairs) {
        this.qaPairs = qaPairs;
    }

}