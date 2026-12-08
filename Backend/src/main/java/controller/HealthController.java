package com.interviewai.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// @RestController tells Spring: "every method here returns
// data (usually JSON), not an HTML page."
@RestController
public class HealthController {

    // @GetMapping maps HTTP GET requests at this path to this
    // method. Visit http://localhost:8080/api/health in your
    // browser once the app is running to see this respond.
    @GetMapping("/api/health")
    public String health() {
        return "OK - InterviewAI backend is running";
    }

}
