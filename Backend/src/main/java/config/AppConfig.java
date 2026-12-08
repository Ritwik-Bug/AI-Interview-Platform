package com.interviewai.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

// RestTemplate is Spring's classic tool for making HTTP calls
// OUT to other services - here, we'll use it to call Google's
// Gemini API. Declaring it as a @Bean means Spring creates one
// shared instance we can @Autowired/inject anywhere we need it,
// instead of doing "new RestTemplate()" repeatedly.
@Configuration
public class AppConfig {
    
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

}