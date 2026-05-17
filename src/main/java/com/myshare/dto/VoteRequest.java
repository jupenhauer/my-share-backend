package com.myshare.dto;

import com.myshare.entity.enums.VoteType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VoteRequest {
    @NotNull(message = "投票类型不能为空")
    private VoteType voteType;
}