package com.myshare.dto;

import com.myshare.entity.enums.LinkVisibility;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ResourceResponse {
    private Long id;
    private String title;
    private String description;
    private String categoryName;
    private Long categoryId;
    private String coverImage;
    private LinkVisibility linkVisibility;
    private Integer likeCount;
    private Integer dislikeCount;
    private Integer viewCount;
    private Integer favoriteCount;
    private LocalDateTime createdAt;
}
