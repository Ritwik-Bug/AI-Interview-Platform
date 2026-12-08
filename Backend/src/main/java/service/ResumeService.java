package com.interviewai.backend.service;

import com.interviewai.backend.dto.ResumeUploadResponse;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Service
public class ResumeService {

    private static final long MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024; // 5MB


    public ResumeUploadResponse extractText(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("No file was uploaded.");
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("File is too large. Max size is 5MB.");
        }

        String fileName = file.getOriginalFilename();

        if (fileName == null) {
            fileName = "resume";
        }

        String lowerCaseName = fileName.toLowerCase();

        String extractedText;

        try {

            if (lowerCaseName.endsWith(".pdf")) {
                extractedText = extractFromPdf(file);
            } else if (lowerCaseName.endsWith(".docx")) {
                extractedText = extractFromDocx(file);
            } else {
                throw new IllegalArgumentException(
                        "Unsupported file type. Please upload a PDF or .docx file."
                );
            }

        } catch (IOException e) {

            // Wrap the low-level IO exception in something our
            // AuthController-style @ExceptionHandler pattern can
            // turn into a clean error message for the frontend.
            throw new IllegalArgumentException(
                    "Could not read the file. It may be corrupted or password-protected."
            );

        }

        if (extractedText.isBlank()) {
            throw new IllegalArgumentException(
                    "No readable text found in this file. If it's a scanned " +
                            "image-based PDF, text extraction won't work on it."
            );
        }

        String preview = extractedText.length() > 300
                ? extractedText.substring(0, 300) + "..."
                : extractedText;

        return new ResumeUploadResponse(
                fileName,
                extractedText.length(),
                preview,
                extractedText,
                "Resume text extracted successfully."
        );

    }


    private String extractFromPdf(MultipartFile file) throws IOException {

        try (InputStream inputStream = file.getInputStream();
             PDDocument document = Loader.loadPDF(inputStream.readAllBytes())) {

            PDFTextStripper stripper = new PDFTextStripper();

            return stripper.getText(document).trim();

        }

    }


    private String extractFromDocx(MultipartFile file) throws IOException {

        try (InputStream inputStream = file.getInputStream();
             XWPFDocument document = new XWPFDocument(inputStream);
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {

            return extractor.getText().trim();

        }

    }

}