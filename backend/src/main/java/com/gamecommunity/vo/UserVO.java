package com.gamecommunity.vo;

import com.gamecommunity.entity.User;

import java.time.LocalDateTime;

public record UserVO(
        Long id,
        String username,
        String nickname,
        String avatar,
        String email,
        String phone,
        String bio,
        Integer gender,
        String role,
        Integer status,
        LocalDateTime createTime,
        LocalDateTime lastLoginTime) {

    public static UserVO from(User user) {
        if (user == null) {
            return null;
        }
        return new UserVO(user.getId(), user.getUsername(), user.getNickname(), user.getAvatar(),
                user.getEmail(), user.getPhone(), user.getBio(), user.getGender(), user.getRole(),
                user.getStatus(), user.getCreateTime(), user.getLastLoginTime());
    }
}
