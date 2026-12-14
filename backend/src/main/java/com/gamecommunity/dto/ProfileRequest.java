package com.gamecommunity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record ProfileRequest(
        @Size(min = 1, max = 20, message = "昵称长度需为 1-20 个字符") String nickname,
        @Size(max = 255) String avatar,
        @Email(message = "邮箱格式不正确") String email,
        @Size(max = 20) String phone,
        @Size(max = 200, message = "个人简介最多 200 字") String bio,
        Integer gender) {
}
