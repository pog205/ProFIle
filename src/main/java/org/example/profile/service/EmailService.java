package org.example.profile.service;

import jakarta.mail.MessagingException;

import java.rmi.registry.Registry;

import org.example.profile.dto.request.RegisterRequest;
import org.example.profile.dto.response.ApiResponse;

public interface EmailService {
    ApiResponse<?> saveOtp(String email);

    ApiResponse<?> checkOtp(String email, String otp);

    ApiResponse<?> sendToEmail(String email, String otp) throws MessagingException;

    ApiResponse<?> sendAccountCreatedEmail(RegisterRequest registerRequest);
}
