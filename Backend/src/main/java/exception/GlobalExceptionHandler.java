package com.interviewai.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.Map;

// @RestControllerAdvice applies these @ExceptionHandler methods
// to EVERY controller in the app, not just one - this replaces
// having to copy-paste the same error handling into
// AuthController, ResumeController, and every future one.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Business-rule errors we throw ourselves on purpose, e.g.
    // "email already exists", "incorrect password", "unsupported
    // file type" - anywhere in any service.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException ex) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));

    }


    // Configuration/external-service errors, e.g. a missing or
    // invalid Gemini API key, or the AI's response couldn't be
    // parsed. These aren't the user's fault, so 502 (Bad Gateway)
    // is more accurate than 400.
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleServiceError(IllegalStateException ex) {

        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(Map.of("error", ex.getMessage()));

    }


    // @Valid failures (blank name, bad email format, short
    // password) on any DTO in any controller.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationError(
            MethodArgumentNotValidException ex
    ) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse("Invalid request.");

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", message));

    }


    // Spring's own limit (separate from our own 5MB check in
    // ResumeService) - catches it if someone bypasses the
    // frontend and sends a huge file directly.
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> handleFileTooLarge(
            MaxUploadSizeExceededException ex
    ) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "File is too large."));

    }


    // SAFETY NET: catches anything we didn't anticipate above, so
    // the frontend always gets clean JSON instead of a blank
    // Spring "Internal Server Error" page with no useful message.
    // This is deliberately generic - real details go to the
    // server console log (e.printStackTrace equivalent via
    // Spring's own logging), not to the client, since raw
    // exception messages can leak internal details.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUnexpectedError(Exception ex) {

        ex.printStackTrace();

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "error",
                        "Something went wrong on our end. Please try again."
                ));

    }

}