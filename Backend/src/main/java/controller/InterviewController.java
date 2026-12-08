package com.interviewai.backend.controller;

import com.interviewai.backend.dto.GenerateFeedbackRequest;
import com.interviewai.backend.dto.GenerateFeedbackResponse;
import com.interviewai.backend.dto.GenerateQuestionsRequest;
import com.interviewai.backend.dto.GenerateQuestionsResponse;
import com.interviewai.backend.service.FeedbackGenerationService;
import com.interviewai.backend.service.QuestionGenerationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/interview")
public class InterviewController {

    private final QuestionGenerationService questionGenerationService;
    private final FeedbackGenerationService feedbackGenerationService;

    public InterviewController(
            QuestionGenerationService questionGenerationService,
            FeedbackGenerationService feedbackGenerationService
    ) {
        this.questionGenerationService = questionGenerationService;
        this.feedbackGenerationService = feedbackGenerationService;
    }


    @PostMapping("/generate-questions")
    public ResponseEntity<GenerateQuestionsResponse> generateQuestions(
            @Valid @RequestBody GenerateQuestionsRequest request
    ) {

        List<String> questions = questionGenerationService.generateQuestions(
                request.getResumeText(),
                request.getQuestionCount()
        );

        return ResponseEntity.ok(new GenerateQuestionsResponse(questions));

    }


    @PostMapping("/generate-feedback")
    public ResponseEntity<GenerateFeedbackResponse> generateFeedback(
            @Valid @RequestBody GenerateFeedbackRequest request
    ) {

        GenerateFeedbackResponse response =
                feedbackGenerationService.generateFeedback(request.getQaPairs());

        return ResponseEntity.ok(response);

    }

}