package com.lunchbox_backend.app.service.impl;

import com.lunchbox_backend.app.config.JwtUtils;
import com.lunchbox_backend.app.dto.AuthResponse;
import com.lunchbox_backend.app.model.Users;
import com.lunchbox_backend.app.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private JwtDecoder firebaseJwtDecoder;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(userRepository, passwordEncoder, jwtUtils, firebaseJwtDecoder);
    }

    @Test
    void googleLoginReturnsBackendJwtAndCreatesGoogleAccount() {
        when(firebaseJwtDecoder.decode("firebase-id-token")).thenReturn(verifiedGoogleToken());
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(Users.class))).thenAnswer(invocation -> {
            Users user = invocation.getArgument(0);
            user.setId("user-id");
            return user;
        });
        when(jwtUtils.generateToken("user@example.com")).thenReturn("backend-jwt");

        AuthResponse response = authService.loginWithGoogle("firebase-id-token");

        assertEquals("backend-jwt", response.getToken());
        assertEquals("user-id", response.getId());
        assertEquals("user@example.com", response.getEmail());
        assertEquals("Google User", response.getName());
        verify(userRepository).save(any(Users.class));
    }

    @Test
    void googleLoginRejectsTokensFromAnotherProvider() {
        when(firebaseJwtDecoder.decode("firebase-id-token")).thenReturn(verifiedToken("facebook.com"));

        assertThrows(IllegalArgumentException.class, () -> authService.loginWithGoogle("firebase-id-token"));
        verify(userRepository, never()).save(any(Users.class));
    }

    private Jwt verifiedGoogleToken() {
        return verifiedToken("google.com");
    }

    private Jwt verifiedToken(String provider) {
        return Jwt.withTokenValue("firebase-id-token")
                .header("alg", "RS256")
                .subject("firebase-user-id")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .claim("email", "user@example.com")
                .claim("email_verified", true)
                .claim("name", "Google User")
                .claim("firebase", Map.of("sign_in_provider", provider))
                .build();
    }
}
