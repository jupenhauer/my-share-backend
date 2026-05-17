package com.myshare.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class VipStatusResponse {
    private Boolean vip;
    private String vipLevel;
    private LocalDateTime vipExpireTime;
    private Long daysRemaining;
}