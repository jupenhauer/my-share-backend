package com.myshare.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CommentResponse {
    private Long id;
    private String username;
    private String userAvatar;
    private String content;
    private LocalDateTime createdAt;
}