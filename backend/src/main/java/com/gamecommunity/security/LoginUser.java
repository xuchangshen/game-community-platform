package com.gamecommunity.security;

import java.io.Serializable;

/**
 * 登录态用户信息（不包含密码）。
 */
public record LoginUser(Long id, String username, String role) implements Serializable {
}
