package com.gamecommunity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record GameRequest(
        @NotBlank(message = "游戏名称不能为空")
        @Size(max = 80, message = "游戏名称最多 80 个字符")
        String name,
        @NotNull(message = "请选择游戏分类") Long categoryId,
        String cover,
        String banner,
        @Size(max = 80) String developer,
        @Size(max = 80) String publisher,
        @Size(max = 100) String platform,
        LocalDate releaseDate,
        @Size(max = 2000) String description,
        Integer status) {
}
