package com.gamecommunity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "用户名不能为空")
        @Size(min = 3, max = 20, message = "用户名长度需为 3-20 个字符")
        @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含字母、数字和下划线")
        String username,
        @NotBlank(message = "密码不能为空")
        @Size(min = 6, max = 32, message = "密码长度需为 6-32 个字符")
        String password,
        @NotBlank(message = "昵称不能为空")
        @Size(min = 1, max = 20, message = "昵称长度需为 1-20 个字符")
        String nickname,
        @Email(message = "邮箱格式不正确") String email) {
}
