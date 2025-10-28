package org.example.profile.service;

import org.example.profile.dto.request.LoginRequest;
import org.example.profile.dto.request.RegisterRequest;
import org.example.profile.dto.response.ApiResponse;

public interface AuthService {
    ApiResponse<?> signin(LoginRequest loginRequest);

    ApiResponse<?> signup(RegisterRequest registerRequest);
}
