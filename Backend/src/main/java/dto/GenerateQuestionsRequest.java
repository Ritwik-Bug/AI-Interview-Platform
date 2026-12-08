package com.interviewai.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

// What the frontend sends: the resume text we already
// extracted via ResumeService, plus how many questions to
// generate (matches the pill selector on setup.html).
public class GenerateQuestionsRequest {

    @NotBlank(message = "Resume text is required")
    private String resumeText;

    @Min(value = 1, message = "Must request at least 1 question")
    @Max(value = 20, message = "Cannot request more than 20 questions")
    private int questionCount;


    public String getResumeText() {
        return resumeText;
    }

    public void setResumeText(String resumeText) {
        this.resumeText = resumeText;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(int questionCount) {
        this.questionCount = questionCount;
    }

} 