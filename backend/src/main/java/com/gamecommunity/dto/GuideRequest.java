package com.gamecommunity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GuideRequest(
        @NotBlank(message = "标题不能为空")
        @Size(min = 2, max = 100, message = "标题长度需为 2-100 个字符")
        String title,
        String cover,
        @Size(max = 300, message = "摘要最多 300 字") String summary,
        @NotBlank(message = "正文不能为空") String content,
        @NotNull(message = "请选择关联游戏") Long gameId) {
}
