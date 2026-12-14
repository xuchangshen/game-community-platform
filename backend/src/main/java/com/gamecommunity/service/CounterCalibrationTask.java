package com.gamecommunity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.gamecommunity.entity.Comment;
import com.gamecommunity.entity.Game;
import com.gamecommunity.entity.GameRating;
import com.gamecommunity.entity.Guide;
import com.gamecommunity.entity.News;
import com.gamecommunity.entity.Post;
import com.gamecommunity.entity.UserFavorite;
import com.gamecommunity.entity.UserLike;
import com.gamecommunity.mapper.CommentMapper;
import com.gamecommunity.mapper.GameMapper;
import com.gamecommunity.mapper.GameRatingMapper;
import com.gamecommunity.mapper.GuideMapper;
import com.gamecommunity.mapper.NewsMapper;
import com.gamecommunity.mapper.PostMapper;
import com.gamecommunity.mapper.UserFavoriteMapper;
import com.gamecommunity.mapper.UserLikeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 冗余互动计数与游戏评分的定时校准，保证长期运行后的数据一致性。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CounterCalibrationTask {

    private final NewsMapper newsMapper;
    private final GuideMapper guideMapper;
    private final PostMapper postMapper;
    private final UserLikeMapper userLikeMapper;
    private final UserFavoriteMapper userFavoriteMapper;
    private final GameMapper gameMapper;
    private final GameRatingMapper gameRatingMapper;
    private final CommentMapper commentMapper;

    @Scheduled(cron = "0 30 3 * * ?")
    @Transactional
    public void calibrate() {
        List<News> newsList = newsMapper.selectList(null);
        for (News news : newsList) {
            int likes = userLikeMapper.selectCount(new LambdaQueryWrapper<UserLike>()
                    .eq(UserLike::getTargetType, "NEWS").eq(UserLike::getTargetId, news.getId())).intValue();
            int favorites = userFavoriteMapper.selectCount(new LambdaQueryWrapper<UserFavorite>()
                    .eq(UserFavorite::getTargetType, "NEWS").eq(UserFavorite::getTargetId, news.getId())).intValue();
            int comments = commentCount("NEWS", news.getId());
            newsMapper.update(null, new LambdaUpdateWrapper<News>()
                    .eq(News::getId, news.getId())
                    .set(News::getLikeCount, likes)
                    .set(News::getFavoriteCount, favorites)
                    .set(News::getCommentCount, comments));
        }
        List<Guide> guideList = guideMapper.selectList(null);
        for (Guide guide : guideList) {
            int likes = userLikeMapper.selectCount(new LambdaQueryWrapper<UserLike>()
                    .eq(UserLike::getTargetType, "GUIDE").eq(UserLike::getTargetId, guide.getId())).intValue();
            int favorites = userFavoriteMapper.selectCount(new LambdaQueryWrapper<UserFavorite>()
                    .eq(UserFavorite::getTargetType, "GUIDE").eq(UserFavorite::getTargetId, guide.getId())).intValue();
            int comments = commentCount("GUIDE", guide.getId());
            guideMapper.update(null, new LambdaUpdateWrapper<Guide>()
                    .eq(Guide::getId, guide.getId())
                    .set(Guide::getLikeCount, likes)
                    .set(Guide::getFavoriteCount, favorites)
                    .set(Guide::getCommentCount, comments));
        }
        List<Post> postList = postMapper.selectList(null);
        for (Post post : postList) {
            int likes = userLikeMapper.selectCount(new LambdaQueryWrapper<UserLike>()
                    .eq(UserLike::getTargetType, "POST").eq(UserLike::getTargetId, post.getId())).intValue();
            int favorites = userFavoriteMapper.selectCount(new LambdaQueryWrapper<UserFavorite>()
                    .eq(UserFavorite::getTargetType, "POST").eq(UserFavorite::getTargetId, post.getId())).intValue();
            int comments = commentCount("POST", post.getId());
            postMapper.update(null, new LambdaUpdateWrapper<Post>()
                    .eq(Post::getId, post.getId())
                    .set(Post::getLikeCount, likes)
                    .set(Post::getFavoriteCount, favorites)
                    .set(Post::getCommentCount, comments));
        }
        List<Game> games = gameMapper.selectList(null);
        for (Game game : games) {
            List<GameRating> ratings = gameRatingMapper.selectList(new LambdaQueryWrapper<GameRating>()
                    .eq(GameRating::getGameId, game.getId()));
            BigDecimal avg = BigDecimal.ZERO;
            if (!ratings.isEmpty()) {
                int total = ratings.stream().mapToInt(GameRating::getScore).sum();
                avg = BigDecimal.valueOf(total)
                        .divide(BigDecimal.valueOf(ratings.size()), 1, RoundingMode.HALF_UP);
            }
            gameMapper.update(null, new LambdaUpdateWrapper<Game>()
                    .eq(Game::getId, game.getId())
                    .set(Game::getRatingAvg, avg)
                    .set(Game::getRatingCount, ratings.size()));
        }
        log.info("互动计数校准完成：资讯 {} 条、攻略 {} 条、帖子 {} 条、游戏 {} 款",
                newsList.size(), guideList.size(), postList.size(), games.size());
    }

    private int commentCount(String targetType, Long targetId) {
        return commentMapper.selectCount(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getTargetType, targetType)
                .eq(Comment::getTargetId, targetId)
                .eq(Comment::getStatus, 1)).intValue();
    }
}
