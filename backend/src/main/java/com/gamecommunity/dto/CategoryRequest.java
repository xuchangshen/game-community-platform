package com.gamecommunity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "名称不能为空")
        @Size(max = 30, message = "名称最多 30 个字符")
        String name,
        String icon,
        Integer sort,
        Integer status) {
}
