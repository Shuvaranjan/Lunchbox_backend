package com.lunchbox_backend.app.service;

import com.lunchbox_backend.app.dto.AuthResponse;
import com.lunchbox_backend.app.dto.LoginRequest;
import com.lunchbox_backend.app.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse loginWithGoogle(String idToken);
}