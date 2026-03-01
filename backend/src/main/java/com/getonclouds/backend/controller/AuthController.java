package com.getonclouds.backend.controller;

import com.getonclouds.backend.dto.ApiResponse;
import com.getonclouds.backend.dto.AuthResponse;
import com.getonclouds.backend.dto.LoginRequest;
import com.getonclouds.backend.dto.RegisterRequest;
import com.getonclouds.backend.entity.Role;
import com.getonclouds.backend.entity.User;
import com.getonclouds.backend.repository.UserRepository;
import com.getonclouds.backend.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder; // ← injected bean, NOT new BCryptPasswordEncoder()

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email already exists");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword())) // ← use the bean
                .role(Role.ROLE_USER)
                .storageLimit(5L * 1024 * 1024 * 1024)
                .storageUsed(0L)
                .build();

        userRepository.save(user);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        LocalDateTime.now(),
                        200,
                        "User registered successfully",
                        null
                )
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            String token = jwtUtil.generateToken(request.getEmail());

            return ResponseEntity.ok(
                    new ApiResponse<>(
                            LocalDateTime.now(),
                            200,
                            "Login successful",
                            new AuthResponse(token)
                    )
            );
        } catch (AuthenticationException e) {
            return ResponseEntity.badRequest().body("Invalid Credentials");
        }
    }
}