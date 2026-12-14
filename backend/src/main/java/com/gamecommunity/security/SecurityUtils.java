package com.gamecommunity.security;

import com.gamecommunity.common.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static LoginUser currentUserOrNull() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            return loginUser;
        }
        return null;
    }

    public static LoginUser currentUser() {
        LoginUser loginUser = currentUserOrNull();
        if (loginUser == null) {
            throw new BusinessException(401, "请先登录");
        }
        return loginUser;
    }

    public static Long userId() {
        return currentUser().id();
    }

    public static boolean isAdmin() {
        LoginUser loginUser = currentUserOrNull();
        return loginUser != null && "ADMIN".equals(loginUser.role());
    }
}
