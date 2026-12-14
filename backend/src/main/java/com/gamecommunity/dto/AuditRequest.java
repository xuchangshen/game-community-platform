package com.gamecommunity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuditRequest(
        @NotBlank(message = "审核动作不能为空") String action,
        @Size(max = 255, message = "审核意见最多 255 字") String remark) {
}
