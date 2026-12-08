package com.interviewai.backend.service;

import com.interviewai.backend.dto.AuthResponse;
import com.interviewai.backend.dto.LoginRequest;
import com.interviewai.backend.dto.SignupRequest;
import com.interviewai.backend.entity.User;
import com.interviewai.backend.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

// @Service marks this as a bean Spring manages and can inject
// elsewhere (like into our controller) via @Autowired/constructor
// injection. This is where the actual "business logic" lives -
// the controller's job is just to handle HTTP, not decide things.
@Service
public class AuthService {

    private final UserRepository userRepository;

    // BCryptPasswordEncoder both hashes passwords AND checks
    // them later - it has a built-in random "salt" per password,
    // so two users with the same password get different hashes.
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();


    // Constructor injection - Spring automatically provides a
    // UserRepository instance here because of @Autowired below
    // (recent Spring versions infer this even without the
    // annotation when there's only one constructor).
    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    public AuthResponse signup(SignupRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "An account with this email already exists."
            );
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());

        User user = new User(
                request.getName(),
                request.getEmail(),
                hashedPassword
        );

        User savedUser = userRepository.save(user);

        return new AuthResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                "Account created successfully."
        );

    }


    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No account found with this email."
                ));

        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash()
        );

        if (!passwordMatches) {
            throw new IllegalArgumentException("Incorrect password.");
        }

        // NOTE: this doesn't issue a real session/token yet - that
        // comes when we add Spring Security + JWT later. For now
        // a successful response just means "credentials matched."
        return new AuthResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                "Login successful."
        );

    }

}
