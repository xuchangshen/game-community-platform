package com.gamecommunity.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RatingRequest(
        @NotNull(message = "评分不能为空")
        @Min(value = 1, message = "评分最低 1 分")
        @Max(value = 10, message = "评分最高 10 分")
        Integer score,
        @Size(max = 500, message = "评价最多 500 字") String content) {
}
