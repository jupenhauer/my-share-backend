package com.myshare.dto;

import com.myshare.entity.enums.LinkVisibility;
import com.myshare.entity.enums.ResourceStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ResourceDetailResponse {
    private Long id;
    private String title;
    private String description;
    private String categoryName;
    private Long categoryId;
    private String coverImage;
    private LinkVisibility linkVisibility;
    private String link;
    private String linkCode;
    private Boolean linkVisible;
    private Integer likeCount;
    private Integer dislikeCount;
    private Integer viewCount;
    private Integer downloadCount;
    private Integer favoriteCount;
    private ResourceStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean isFavorited;
    private String userVoteType;
}
