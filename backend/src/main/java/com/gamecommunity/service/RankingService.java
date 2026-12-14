package com.gamecommunity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gamecommunity.common.Constants;
import com.gamecommunity.entity.Game;
import com.gamecommunity.entity.Guide;
import com.gamecommunity.entity.Post;
import com.gamecommunity.mapper.GameMapper;
import com.gamecommunity.mapper.GuideMapper;
import com.gamecommunity.mapper.PostMapper;
import com.gamecommunity.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RankingService {

    private final GameMapper gameMapper;
    private final GuideMapper guideMapper;
    private final PostMapper postMapper;
    private final ContentAssembler contentAssembler;

    public List<Game> hotGames(int limit) {
        List<Game> games = gameMapper.selectList(new LambdaQueryWrapper<Game>()
                .eq(Game::getStatus, 1));
        return games.stream()
                .sorted(Comparator.comparingDouble(this::gameScore).reversed())
                .limit(limit)
                .toList();
    }

    public List<Guide> hotGuides(int limit) {
        List<Guide> guides = guideMapper.selectList(new LambdaQueryWrapper<Guide>()
                .eq(Guide::getStatus, Constants.CONTENT_PUBLISHED)
                .orderByDesc(Guide::getCreateTime)
                .last("limit 300"));
        List<Guide> result = guides.stream()
                .sorted(Comparator.comparingDouble((Guide guide) -> contentScore(guide.getViewCount(),
                        guide.getLikeCount(), guide.getFavoriteCount(), guide.getCommentCount(),
                        guide.getCreateTime())).reversed())
                .limit(limit)
                .toList();
        contentAssembler.enrichGuides(result, currentUserIdOrNull());
        return result;
    }

    public List<Post> hotPosts(int limit) {
        List<Post> posts = postMapper.selectList(new LambdaQueryWrapper<Post>()
                .eq(Post::getStatus, Constants.CONTENT_PUBLISHED)
                .orderByDesc(Post::getCreateTime)
                .last("limit 300"));
        List<Post> result = posts.stream()
                .sorted(Comparator.comparingDouble((Post post) -> contentScore(post.getViewCount(),
                        post.getLikeCount(), post.getFavoriteCount(), post.getCommentCount(),
                        post.getCreateTime())).reversed())
                .limit(limit)
                .toList();
        contentAssembler.enrichPosts(result, currentUserIdOrNull());
        return result;
    }

    public double contentScore(Integer view, Integer like, Integer favorite, Integer comment, LocalDateTime time) {
        double base = value(view) + value(like) * 3.0 + value(favorite) * 4.0 + value(comment) * 5.0;
        long hours = 0;
        if (time != null) {
            hours = Math.max(0, Duration.between(time, LocalDateTime.now()).toHours());
        }
        return base / Math.pow(hours + 2.0, 1.2);
    }

    private double gameScore(Game game) {
        double rating = game.getRatingAvg() == null ? 0 : game.getRatingAvg().doubleValue();
        return value(game.getViewCount()) + value(game.getFavoriteCount()) * 5.0
                + rating * 200 + value(game.getRatingCount()) * 10.0;
    }

    private int value(Integer number) {
        return number == null ? 0 : number;
    }

    private Long currentUserIdOrNull() {
        return SecurityUtils.currentUserOrNull() == null ? null : SecurityUtils.userId();
    }
}
