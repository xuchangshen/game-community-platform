package com.gamecommunity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PostRequest(
        @NotBlank(message = "标题不能为空")
        @Size(min = 2, max = 100, message = "标题长度需为 2-100 个字符")
        String title,
        @NotBlank(message = "正文不能为空") String content,
        @NotNull(message = "请选择社区版块") Long sectionId,
        Long gameId) {
}
