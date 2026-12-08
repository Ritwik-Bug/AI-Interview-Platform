package com.interviewai.backend.controller;

import com.interviewai.backend.dto.AuthResponse;
import com.interviewai.backend.dto.LoginRequest;
import com.interviewai.backend.dto.SignupRequest;
import com.interviewai.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }


    // Matches signup.html's form: name, email, password.
    // @Valid triggers the @NotBlank/@Email/@Size checks we put
    // on SignupRequest - if any fail, Spring returns a 400 error
    // automatically before this method body even runs.
    // (Error handling for both endpoints below now lives in
    // GlobalExceptionHandler, shared across all controllers.)
    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest request) {

        AuthResponse response = authService.signup(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }


    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);

    }

}