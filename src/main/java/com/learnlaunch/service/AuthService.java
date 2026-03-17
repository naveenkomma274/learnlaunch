package com.learnlaunch.service;

import com.learnlaunch.dto.auth.AuthResponse;
import com.learnlaunch.dto.auth.LoginRequest;
import com.learnlaunch.dto.auth.RegisterRequest;
import com.learnlaunch.entity.User;
import com.learnlaunch.repository.UserRepository;
import com.learnlaunch.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * AuthService — handles user registration and login.
 *
 * Register flow:
 *   1. Check email is not already taken
 *   2. BCrypt-hash the password
 *   3. Save User to DB
 *   4. Generate JWT and return AuthResponse
 *
 * Login flow:
 *   1. Authenticate via Spring's AuthenticationManager (validates password)
 *   2. Load UserDetails from DB
 *   3. Generate JWT and return AuthResponse
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository              userRepository;
    private final PasswordEncoder             passwordEncoder;
    private final JwtUtil                     jwtUtil;
    private final AuthenticationManager       authenticationManager;
    private final CustomUserDetailsService    customUserDetailsService;

    // ── Register ─────────────────────────────────────────────────────────────

    public AuthResponse register(RegisterRequest request) {

        // 1. Reject duplicate emails
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new com.learnlaunch.exception.DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        // 2. Build and persist the User entity
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))  // BCrypt hash
                .role(request.getRole())
                .enabled(true)
                .build();

        User savedUser = userRepository.save(user);

        // 3. Generate JWT for the newly registered user
        UserDetails userDetails =
                customUserDetailsService.loadUserByUsername(savedUser.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        // 4. Return token + user summary
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(savedUser.getId())
                .fullName(savedUser.getFullName())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .build();
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    public AuthResponse login(LoginRequest request) {

        // 1. Authenticate — throws BadCredentialsException if wrong password
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // 2. Load user from DB (authentication passed, so user exists)
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 3. Generate JWT
        UserDetails userDetails =
                customUserDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        // 4. Return token + user summary
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}