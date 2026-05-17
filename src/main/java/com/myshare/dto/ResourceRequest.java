package com.myshare.dto;

import com.myshare.entity.enums.LinkVisibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ResourceRequest {
    @NotBlank(message = "标题不能为空")
    private String title;

    private String description;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    private String coverImage;

    @NotBlank(message = "网盘链接不能为空")
    private String link;

    private String linkCode;

    @NotNull(message = "链接可见性不能为空")
    private LinkVisibility linkVisibility;
}
