package com.interviewai.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// Without this, your browser will BLOCK every request your
// frontend JS makes to this backend, since they're considered
// different "origins" (different port/protocol). This tells
// Spring Boot to allow requests from your frontend dev server.
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {

        registry.addMapping("/api/**")
                // Add whatever origin your frontend actually
                // runs on. If you open index.html directly as
                // a file, or use VS Code's Live Server, adjust
                // this to match (Live Server defaults to 5500).
                .allowedOrigins(
                        "http://localhost:5500",
                        "http://127.0.0.1:5500"
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowedHeaders("*");

    }

}
