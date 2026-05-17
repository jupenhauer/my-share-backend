package com.myshare.dto;

import lombok.Data;

@Data
public class CategoryResponse {
    private Long id;
    private String name;
    private String icon;
    private Integer sortOrder;
    private Long resourceCount;
}
