package com.gamecommunity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SectionRequest(
        @NotBlank(message = "版块名称不能为空")
        @Size(max = 30, message = "版块名称最多 30 个字符")
        String name,
        @Size(max = 200) String description,
        String icon,
        Integer sort,
        Integer status) {
}
