package com.myshare.controller;

import com.myshare.dto.AuthResponse;
import com.myshare.dto.LoginRequest;
import com.myshare.dto.RegisterRequest;
import com.myshare.dto.UserResponse;
import com.myshare.entity.User;
import com.myshare.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser() {
        User user = authService.getCurrentUser();
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole().name());
        response.setVipLevel(user.getVipLevel());
        response.setVipExpireTime(user.getVipExpireTime());
        response.setStatus(user.getStatus());
        response.setCreatedAt(user.getCreatedAt());
        return ResponseEntity.ok(response);
    }
}
