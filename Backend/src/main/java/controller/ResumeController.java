package com.interviewai.backend.controller;

import com.interviewai.backend.dto.ResumeUploadResponse;
import com.interviewai.backend.service.ResumeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }


    // MultipartFile is Spring's way of receiving an uploaded
    // file. "resume" here must match the field name the
    // frontend sends it under (see setup.js's FormData call).
    @PostMapping("/upload")
    public ResponseEntity<ResumeUploadResponse> upload(
            @RequestParam("resume") MultipartFile resume
    ) {

        ResumeUploadResponse response = resumeService.extractText(resume);

        return ResponseEntity.ok(response);

    }

}