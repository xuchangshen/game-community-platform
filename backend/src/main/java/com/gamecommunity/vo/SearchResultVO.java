package com.gamecommunity.vo;

import com.gamecommunity.entity.Game;
import com.gamecommunity.entity.Guide;
import com.gamecommunity.entity.News;
import com.gamecommunity.entity.Post;

import java.util.List;

public record SearchResultVO(
        String keyword,
        List<Game> games,
        List<News> news,
        List<Guide> guides,
        List<Post> posts) {
}
