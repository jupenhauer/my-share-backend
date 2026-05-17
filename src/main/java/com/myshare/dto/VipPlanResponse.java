package com.myshare.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class VipPlanResponse {
    private Long id;
    private String name;
    private String description;
    private Integer durationDays;
    private BigDecimal price;
    private Integer sortOrder;
}