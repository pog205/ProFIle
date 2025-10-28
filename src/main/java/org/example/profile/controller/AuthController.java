package org.example.profile.controller;

import lombok.AllArgsConstructor;
import org.example.profile.dto.request.LoginRequest;
import org.example.profile.dto.request.RegisterRequest;
import org.example.profile.dto.response.ApiResponse;
import org.example.profile.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private AuthService authService;

    @PostMapping("/signin")
    public ApiResponse<?> signin(@RequestBody LoginRequest loginRequest) {

        return authService.signin(loginRequest);
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<?>> signup(@RequestBody RegisterRequest registerRequest) {
        return ResponseEntity.ok(authService.signup(registerRequest));
    }
    
}
