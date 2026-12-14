package com.gamecommunity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record AdminUserRequest(
        @Size(min = 1, max = 20, message = "昵称长度需为 1-20 个字符") String nickname,
        @Email(message = "邮箱格式不正确") String email,
        @Size(max = 20) String phone,
        @Size(max = 200) String bio,
        String role,
        Integer status) {
}
