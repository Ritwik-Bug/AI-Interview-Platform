package com.interviewai.backend.dto;

public class QuestionFeedback {

    private String question;
    private String answer;
    private int score;
    private String note;

    public QuestionFeedback(String question, String answer, int score, String note) {
        this.question = question;
        this.answer = answer;
        this.score = score;
        this.note = note;
    }

    public String getQuestion() {
        return question;
    }

    public String getAnswer() {
        return answer;
    }

    public int getScore() {
        return score;
    }

    public String getNote() {
        return note;
    }

}