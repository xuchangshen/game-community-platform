package com.gamecommunity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CommentRequest(
        @NotBlank(message = "内容类型不能为空") String targetType,
        @NotNull(message = "内容 ID 不能为空") Long targetId,
        @NotBlank(message = "评论内容不能为空")
        @Size(max = 1000, message = "评论最多 1000 字")
        String content,
        Long parentId,
        Long replyUserId) {
}
