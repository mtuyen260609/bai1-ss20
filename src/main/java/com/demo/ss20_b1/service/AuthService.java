package com.demo.ss20_b1.service;

import com.demo.ss20_b1.model.dto.request.LoginRequest;
import com.demo.ss20_b1.model.dto.request.RefreshTokenRequest;
import com.demo.ss20_b1.model.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse login(LoginRequest request);

    AuthResponse refresh(RefreshTokenRequest request);

    void logout();
}
