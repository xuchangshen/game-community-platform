package com.gamecommunity.vo;

import java.time.LocalDateTime;

public record FavoriteItemVO(
        String targetType,
        Long targetId,
        String title,
        String summary,
        String cover,
        String authorName,
        LocalDateTime time,
        Integer likeCount,
        Integer commentCount) {
}
