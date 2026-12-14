package com.gamecommunity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BannerRequest(
        @NotBlank(message = "标题不能为空")
        @Size(max = 60, message = "标题最多 60 个字符")
        String title,
        @NotBlank(message = "图片不能为空") String image,
        String linkType,
        Long linkId,
        Integer sort,
        Integer status) {
}
