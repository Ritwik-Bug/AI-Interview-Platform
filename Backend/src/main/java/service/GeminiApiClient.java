package com.interviewai.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

// Shared low-level Gemini caller, used by both
// QuestionGenerationService and FeedbackGenerationService. Both
// need "send a prompt, get cleaned text back" with the same
// retry behavior, so that logic lives here once instead of
// being duplicated in each service.
@Service
public class GeminiApiClient {

    private static final int MAX_ATTEMPTS = 3;

    // Backoff delays between retries, in milliseconds:
    // 1st retry waits 1s, 2nd waits 2s. Gives Google's servers
    // a moment to recover from a temporary overload.
    private static final long[] BACKOFF_MILLIS = { 1000, 2000 };

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;


    public GeminiApiClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.objectMapper = new ObjectMapper();
    }


    // Sends the prompt to Gemini and returns the cleaned text
    // response (markdown fences stripped), ready for the caller
    // to parse into whatever JSON shape they expect.
    public String generateText(String prompt) {

        if (apiKey == null || apiKey.isBlank() || apiKey.equals("PASTE_YOUR_KEY_HERE")) {
            throw new IllegalStateException(
                    "Gemini API key is not configured. Add it to application.properties."
            );
        }

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> requestEntity =
                new HttpEntity<>(requestBody, headers);

        String urlWithKey = apiUrl + "?key=" + apiKey;

        String rawResponse = callWithRetry(urlWithKey, requestEntity);

        return extractAndCleanText(rawResponse);

    }


    private String callWithRetry(String url, HttpEntity<Map<String, Object>> requestEntity) {

        RestClientException lastError = null;

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {

            try {

                ResponseEntity<String> response = restTemplate.postForEntity(
                        url,
                        requestEntity,
                        String.class
                );

                return response.getBody();

            } catch (HttpStatusCodeException e) {

                lastError = e;

                if (!isRetryable(e.getStatusCode()) || attempt == MAX_ATTEMPTS) {
                    throw new IllegalStateException(
                            "Gemini API request failed: " + e.getStatusCode() +
                                    ". " + describeStatus(e.getStatusCode())
                    );
                }

                sleep(BACKOFF_MILLIS[attempt - 1]);

            } catch (RestClientException e) {

                // Network-level failures (timeout, DNS, connection
                // refused) - not worth retrying, likely a local
                // config/connectivity issue rather than transient.
                throw new IllegalStateException(
                        "Gemini API request failed: " + e.getMessage()
                );

            }

        }

        // Unreachable in practice (the loop always returns or
        // throws), but keeps the compiler happy.
        throw new IllegalStateException(
                "Gemini API request failed after " + MAX_ATTEMPTS + " attempts.",
                lastError
        );

    }


    private boolean isRetryable(HttpStatusCode status) {

        // 503 = temporarily overloaded (what you just hit).
        // 429 = rate limited - also worth a short wait and retry.
        // Other 5xx = Google's own server errors, also transient.
        return status == HttpStatus.SERVICE_UNAVAILABLE
                || status == HttpStatus.TOO_MANY_REQUESTS
                || status.is5xxServerError();

    }


    private String describeStatus(HttpStatusCode status) {

        if (status == HttpStatus.SERVICE_UNAVAILABLE) {
            return "Gemini is temporarily overloaded - please try again shortly.";
        }

        if (status == HttpStatus.TOO_MANY_REQUESTS) {
            return "Rate limit exceeded - please wait a moment before trying again.";
        }

        if (status == HttpStatus.UNAUTHORIZED || status == HttpStatus.FORBIDDEN) {
            return "Check that your API key is valid.";
        }

        return "Check your API key, model name, and rate limits.";

    }


    private void sleep(long millis) {

        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

    }


    private String extractAndCleanText(String rawResponse) {

        try {

            JsonNode root = objectMapper.readTree(rawResponse);

            String generatedText = root
                    .path("candidates").get(0)
                    .path("content")
                    .path("parts").get(0)
                    .path("text")
                    .asText();

            // Gemini sometimes wraps its JSON in markdown code
            // fences even when told not to - strip those.
            return generatedText
                    .trim()
                    .replaceAll("^```json", "")
                    .replaceAll("^```", "")
                    .replaceAll("```$", "")
                    .trim();

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Could not read the AI's response. Details: " + e.getMessage()
            );

        }

    }

}