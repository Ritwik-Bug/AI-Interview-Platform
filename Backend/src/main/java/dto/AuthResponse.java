package com.interviewai.backend.dto;

// What we send BACK to the frontend after signup/login.
// Deliberately does NOT include passwordHash - this is exactly
// why we use a separate DTO instead of returning the User
// entity directly from the controller.
public class AuthResponse {

    private Long id;
    private String name;
    private String email;
    private String message;


    public AuthResponse(Long id, String name, String email, String message) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.message = message;
    }


    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getMessage() {
        return message;
    }

}
