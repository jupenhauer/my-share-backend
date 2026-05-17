package com.myshare.dto;

import com.myshare.entity.enums.UserRole;
import com.myshare.entity.enums.UserStatus;
import com.myshare.entity.enums.VipLevel;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminUserResponse {
    private Long id;
    private String username;
    private String email;
    private String avatar;
    private UserRole role;
    private VipLevel vipLevel;
    private LocalDateTime vipExpireTime;
    private UserStatus status;
    private LocalDateTime createdAt;
}
