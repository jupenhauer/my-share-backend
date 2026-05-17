package com.myshare.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VipRequest {
    private Boolean isVip;
    private LocalDateTime expireTime;
}
