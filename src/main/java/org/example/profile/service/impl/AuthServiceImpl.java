package org.example.profile.service.impl;

import lombok.AllArgsConstructor;

import java.util.List;
import java.util.Optional;

import org.apache.catalina.connector.Response;
import org.example.profile.dto.request.LoginRequest;
import org.example.profile.dto.request.RegisterRequest;
import org.example.profile.dto.response.ApiResponse;
import org.example.profile.dto.response.LoginResponse;
import org.example.profile.entity.Role;
import org.example.profile.entity.User;
import org.example.profile.repository.RoleRepository;
import org.example.profile.repository.UserRepository;
import org.example.profile.security.UserDetailsImpl;
import org.example.profile.security.jwt.JwtUtils;
import org.example.profile.service.AuthService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class AuthServiceImpl implements AuthService {
    AuthenticationManager authenticationManager;

    UserRepository userRepository;

    RoleRepository roleRepository;

    PasswordEncoder encoder;

    JwtUtils jwtUtils;

    private final PasswordEncoder passwordEncoder;

    @Override
    public ApiResponse<?> signin(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUserName(), loginRequest.getPassword()));
        System.out.println("authentication" + authentication);
        // tạo đối tượng authentication và xác thực người dùng trả về thông tin xác thực
        SecurityContextHolder.getContext().setAuthentication(authentication);
        // lưu thông tin vào phiên đăng nhập hiện tại
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        System.out.println(userDetails);
        // Lấy thông tin chi tiết người dùng từ đối tượng Authentication
        // ResponseCookie jwtCookie = jwtUtils.generateJwtCookie(userDetails);
        // System.out.println(jwtCookie);
        String jwt = jwtUtils.generateTokenFromUsername(userDetails.getUsername());
        // gen token bằng userDetail
        List<String> roles = userDetails.getAuthorities().stream().map(item -> item.getAuthority()).toList();
        // LoginResponse loginResponse = new LoginResponse(jwtCookie,userDetails);
        // Tạo một response DTO chứa thông tin user và roles
        LoginResponse loginResponse = new LoginResponse(jwt, userDetails);

        return new ApiResponse<LoginResponse>(200, "Đăng nhập thành công", loginResponse);
    }

    @Override
    public ApiResponse<?> signup(RegisterRequest registerRequest) {
        Optional<Role>role=roleRepository.findById(1);
        User user = new User();
        user.setUsername(registerRequest.getUserName());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setEmail(registerRequest.getEmail());
        user.setCreatedAt(System.currentTimeMillis());
        user.setId(null);
        user.setRole(role.get());
        user.setStatus(true);
        userRepository.save(user);
        return new ApiResponse<>(200, "Tạo tài khoản thành công", user);
    }
}
 