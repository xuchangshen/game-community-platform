package com.gamecommunity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InteractionRequest(
        @NotBlank(message = "内容类型不能为空") String targetType,
        @NotNull(message = "内容 ID 不能为空") Long targetId) {
}
