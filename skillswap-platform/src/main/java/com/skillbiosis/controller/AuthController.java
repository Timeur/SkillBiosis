package com.skillbiosis.controller;

import com.skillbiosis.model.Role;
import com.skillbiosis.model.User;
import com.skillbiosis.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Register endpoint — accepts form data (email, password, optional first_name/last_name).
     * URL: POST /api/auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam(required = false) String first_name,
            @RequestParam(required = false) String last_name
    ) {
        if (userRepository.findByEmail(email).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already exists");
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(Role.USER);
        user.setFirst_name(first_name);
        user.setLast_name(last_name);
        user.setActive(true);

        userRepository.save(user);

        return ResponseEntity.ok("Success");
    }

    /**
     * Returns current authenticated user info.
     * URL: GET /api/auth/me
     * If there is no authenticated user, returns 401.
     */
    @GetMapping("/me")
    public ResponseEntity<?> me(@AuthenticationPrincipal UserDetails userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "unauthorized"));
        }

        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "not_found"));
        }

        return ResponseEntity.ok(user);
    }
}
