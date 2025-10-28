package org.example.profile.service.impl;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.AllArgsConstructor;
import org.example.profile.dto.request.RegisterRequest;
import org.example.profile.dto.response.ApiResponse;
import org.example.profile.service.EmailService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.rmi.registry.Registry;
import java.time.Duration;
@Service
@AllArgsConstructor
public class EmailServiceImpl implements EmailService {
    private RedisTemplate<String, Object> redisTemplate;
    private TemplateEngine templateEngine;
    private JavaMailSender mailSender;

    @Override
    public ApiResponse<?> saveOtp(String email) {
        try {
            String otp = String.valueOf((int) (Math.random() * 900000) + 100000);
            System.out.println(otp);
            // ko the luu otp bang int len de la string
            ValueOperations<String, Object> ops = redisTemplate.opsForValue();
            ops.set("OTP_" + email, otp, Duration.ofMinutes(5)); // hết hạn sau 5 phút

            sendToEmail(email, otp);
            return new ApiResponse<>(200, "OPT đã gửi email thành công", null);
        } catch (Exception e) {
            return new ApiResponse<>(500, e.getMessage(), null);
        }
    }
    
    @Override
    public ApiResponse<?> checkOtp(String email, String otp) {
        ValueOperations<String, Object> ops = redisTemplate.opsForValue();
        Object otpObj = ops.get("OTP_" + email);
        String otpResdis = otpObj != null ? otpObj.toString() : null;
        if (otpResdis != null && !otpResdis.isEmpty()) {
            if (otp.equals(otpResdis)) {
                redisTemplate.delete("OTP_" + email); // Xóa OTP sau khi xác thực thành công
                ops.set("verified_email:" + email, true, Duration.ofMinutes(15)); // Thời gian hết hạn 15 phút
                return new ApiResponse<>(200, "Đã xác thực thành công", true);
            } else {
                return new ApiResponse<>(500, "Mã xác thực sai", false);
            }
        }
        return new ApiResponse<>(500, "Đã hết hạn", null);
    }



    @Override
    public ApiResponse<?> sendToEmail(String email, String otp) {
        try {
            Context context = new Context();
            context.setVariable("otp", otp);
            String html = templateEngine.process("formemail", context);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(email);
            helper.setSubject("Mã xác thực OTP của bạn");
            helper.setText(html, true);
            helper.setFrom("thep29563@gmail.com");
            mailSender.send(message);
            return new ApiResponse<>(200, "Gửi email thành công", null);
        } catch (Exception e) {
            return new ApiResponse<>(500, "Gửi email thất bại: " + e.getMessage(), null);
        }
    }

    @Override
    public ApiResponse<?> sendAccountCreatedEmail(RegisterRequest registerRequest) {

       try {
            Context context = new Context();
            context.setVariable("username", registerRequest.getUserName());
            context.setVariable("email", registerRequest.getEmail());
            context.setVariable("password", registerRequest.getPassword());
            String html = templateEngine.process("resetpassword", context);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(registerRequest.getEmail());
            helper.setSubject("Tài khoản của bạn đã được tạo.");
            helper.setText(html, true);
            helper.setFrom("thep29563@gmail.com");
            mailSender.send(message);
            return new ApiResponse<>(200, "Gửi email thành công", null);
        } catch (Exception e) {
            return new ApiResponse<>(500, "Gửi email thất bại: " + e.getMessage(), null);
        }
    }

}
