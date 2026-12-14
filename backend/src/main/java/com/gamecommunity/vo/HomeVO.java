package com.gamecommunity.vo;

import com.gamecommunity.entity.Banner;
import com.gamecommunity.entity.Game;
import com.gamecommunity.entity.GameCategory;
import com.gamecommunity.entity.Guide;
import com.gamecommunity.entity.News;
import com.gamecommunity.entity.Post;
import com.gamecommunity.entity.PostSection;

import java.util.List;

public record HomeVO(
        List<Banner> banners,
        List<GameCategory> categories,
        List<Game> hotGames,
        List<News> latestNews,
        List<Guide> hotGuides,
        List<Post> hotPosts,
        List<PostSection> sections) {
}
