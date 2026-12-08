package com.interviewai.backend.dto;

import jakarta.validation.constraints.NotBlank;

// One question + the user's answer to it. Answer can be blank
// (user skipped it) - we still want to score that as a 0, not
// reject the whole request.
public class QuestionAnswerPair {

    @NotBlank(message = "Question is required")
    private String question;

    private String answer;


    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

}