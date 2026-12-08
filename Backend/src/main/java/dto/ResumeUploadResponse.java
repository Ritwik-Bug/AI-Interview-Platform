package com.interviewai.backend.dto;

// What we send back after a resume upload: confirmation info
// plus a short preview of what got extracted, so the frontend
// (and you, while testing) can sanity-check the text came out
// looking reasonable before we plug it into AI question
// generation later.
public class ResumeUploadResponse {

    private String fileName;
    private int characterCount;
    private String textPreview;
    private String extractedText;
    private String message;


    public ResumeUploadResponse(
            String fileName,
            int characterCount,
            String textPreview,
            String extractedText,
            String message
    ) {
        this.fileName = fileName;
        this.characterCount = characterCount;
        this.textPreview = textPreview;
        this.extractedText = extractedText;
        this.message = message;
    }


    public String getFileName() {
        return fileName;
    }

    public int getCharacterCount() {
        return characterCount;
    }

    public String getTextPreview() {
        return textPreview;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public String getMessage() {
        return message;
    }

}