package com.lunchbox_backend.app.service.impl;

import com.lunchbox_backend.app.config.JwtUtils;
import com.lunchbox_backend.app.dto.AuthResponse;
import com.lunchbox_backend.app.dto.LoginRequest;
import com.lunchbox_backend.app.dto.RegisterRequest;
import com.lunchbox_backend.app.model.Users;
import com.lunchbox_backend.app.repository.UserRepository;
import com.lunchbox_backend.app.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final JwtDecoder firebaseJwtDecoder;

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered. Please login.");
        }

        Users user = Users.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .address(request.getAddress())
                .role("CUSTOMER")
                .authProvider("LOCAL")
                .build();

        Users savedUser = userRepository.save(user);
        String token = jwtUtils.generateToken(savedUser.getEmail());

        return AuthResponse.builder()
                .token(token)
                .id(savedUser.getId())
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Users user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if ("GOOGLE".equals(user.getAuthProvider()) && user.getPassword() == null) {
            throw new RuntimeException("This account uses Google Sign-In. Please login with Google.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        String token = jwtUtils.generateToken(user.getEmail());

        return AuthResponse.builder()
                .token(token)
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    @Override
    public AuthResponse loginWithGoogle(String idToken) {
        if (idToken == null || idToken.isBlank()) {
            throw new IllegalArgumentException("Google sign-in token is required.");
        }

        final Jwt firebaseToken;
        try {
            firebaseToken = firebaseJwtDecoder.decode(idToken);
        } catch (JwtException exception) {
            throw new IllegalArgumentException("Google sign-in token is invalid or expired.", exception);
        }

        Object firebaseClaim = firebaseToken.getClaims().get("firebase");
        if (!(firebaseClaim instanceof Map<?, ?> firebaseClaims)
                || !"google.com".equals(firebaseClaims.get("sign_in_provider"))) {
            throw new IllegalArgumentException("The provided token was not issued by Google Sign-In.");
        }

        String email = firebaseToken.getClaimAsString("email");
        if (email == null || email.isBlank() || !Boolean.TRUE.equals(firebaseToken.getClaim("email_verified"))) {
            throw new IllegalArgumentException("Google Sign-In must provide a verified email address.");
        }
        email = email.trim().toLowerCase(Locale.ROOT);

        Users user = userRepository.findByEmail(email).orElse(null);
        if (user != null && !"GOOGLE".equals(user.getAuthProvider())) {
            throw new IllegalArgumentException("An account already exists for this email. Please sign in with email and password.");
        }
        if (user == null) {
            String name = firebaseToken.getClaimAsString("name");
            if (name == null || name.isBlank()) {
                name = email.substring(0, email.indexOf('@'));
            }
            user = userRepository.save(Users.builder()
                    .name(name)
                    .email(email)
                    .role("CUSTOMER")
                    .authProvider("GOOGLE")
                    .build());
        }

        String token = jwtUtils.generateToken(user.getEmail());
        return AuthResponse.builder()
                .token(token)
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}