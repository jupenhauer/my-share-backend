package com.myshare.service;

import com.myshare.dto.AdminUserResponse;
import com.myshare.dto.UserUpdateRequest;
import com.myshare.dto.VipRequest;
import com.myshare.entity.User;
import com.myshare.entity.enums.UserStatus;
import com.myshare.entity.enums.VipLevel;
import com.myshare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthService authService;

    public Page<AdminUserResponse> getAllUsers(Pageable pageable, String role, String vip, String status) {
        Page<User> userPage = userRepository.findAll(pageable);

        List<AdminUserResponse> filtered = userPage.getContent().stream()
                .filter(u -> role == null || role.isEmpty() || u.getRole().name().equals(role))
                .filter(u -> vip == null || vip.isEmpty() ||
                    (vip.equals("VIP") && u.getVipLevel() == VipLevel.VIP) ||
                    (vip.equals("NORMAL") && u.getVipLevel() == VipLevel.NORMAL))
                .filter(u -> status == null || status.isEmpty() || u.getStatus().name().equals(status))
                .map(this::toAdminResponse)
                .collect(Collectors.toList());

        return new PageImpl<>(filtered, pageable, userPage.getTotalElements());
    }

    public AdminUserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return toAdminResponse(user);
    }

    public AdminUserResponse updateVip(Long id, VipRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (request.getIsVip()) {
            user.setVipLevel(VipLevel.VIP);
            user.setVipExpireTime(request.getExpireTime());
        } else {
            user.setVipLevel(VipLevel.NORMAL);
            user.setVipExpireTime(null);
        }

        User saved = userRepository.save(user);
        return toAdminResponse(saved);
    }

    public AdminUserResponse updateUserStatus(Long id, UserStatus status) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        user.setStatus(status);
        User saved = userRepository.save(user);
        return toAdminResponse(saved);
    }

    public User updateCurrentUser(UserUpdateRequest request) {
        User user = authService.getCurrentUser();

        if (request.getUsername() != null && !request.getUsername().isEmpty()) {
            if (!user.getUsername().equals(request.getUsername()) &&
                userRepository.existsByUsername(request.getUsername())) {
                throw new RuntimeException("用户名已存在");
            }
            user.setUsername(request.getUsername());
        }

        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            if (!request.getEmail().equals(user.getEmail()) &&
                userRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("邮箱已被使用");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }

        if (request.getNewPassword() != null && !request.getNewPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        }

        return userRepository.save(user);
    }

    private AdminUserResponse toAdminResponse(User user) {
        AdminUserResponse response = new AdminUserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole());
        response.setVipLevel(user.getVipLevel());
        response.setVipExpireTime(user.getVipExpireTime());
        response.setStatus(user.getStatus());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }
}