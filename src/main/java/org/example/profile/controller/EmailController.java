package org.example.profile.controller;

import lombok.AllArgsConstructor;
import org.example.profile.dto.response.ApiResponse;
import org.example.profile.service.EmailService;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/api/otp")
public class EmailController {
    EmailService emailService;

    @PostMapping("/send-to-email")
    public ApiResponse<?> sendToEmail(@RequestParam String email) {
        return emailService.saveOtp(email);
    }

    @PostMapping("/check-otp")
    public ApiResponse<?> checkOtp(@RequestParam String email, @RequestParam String otp) {
        return emailService.checkOtp(email, otp);
    }

}
