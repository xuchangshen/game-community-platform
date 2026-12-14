package com.gamecommunity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gamecommunity.common.Constants;
import com.gamecommunity.entity.Comment;
import com.gamecommunity.entity.Game;
import com.gamecommunity.entity.GameRating;
import com.gamecommunity.entity.Guide;
import com.gamecommunity.entity.News;
import com.gamecommunity.entity.NewsCategory;
import com.gamecommunity.entity.Post;
import com.gamecommunity.entity.PostSection;
import com.gamecommunity.entity.User;
import com.gamecommunity.entity.UserFavorite;
import com.gamecommunity.entity.UserLike;
import com.gamecommunity.mapper.GameMapper;
import com.gamecommunity.mapper.NewsCategoryMapper;
import com.gamecommunity.mapper.PostSectionMapper;
import com.gamecommunity.mapper.UserFavoriteMapper;
import com.gamecommunity.mapper.UserLikeMapper;
import com.gamecommunity.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 为列表数据补充作者、分类、游戏、点赞收藏状态等展示字段。
 */
@Component
@RequiredArgsConstructor
public class ContentAssembler {

    private final UserMapper userMapper;
    private final GameMapper gameMapper;
    private final NewsCategoryMapper newsCategoryMapper;
    private final PostSectionMapper postSectionMapper;
    private final UserLikeMapper userLikeMapper;
    private final UserFavoriteMapper userFavoriteMapper;

    public void enrichNews(List<News> list, Long userId) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Map<Long, String> categoryNames = newsCategoryNames(ids(list, News::getCategoryId));
        Map<Long, String> gameNames = gameNames(ids(list, News::getGameId));
        Map<Long, User> users = users(ids(list, News::getAuthorId));
        Set<Long> liked = likedIds(userId, Constants.TARGET_NEWS, ids(list, News::getId));
        Set<Long> favorited = favoriteIds(userId, Constants.TARGET_NEWS, ids(list, News::getId));
        for (News news : list) {
            news.setCategoryName(categoryNames.get(news.getCategoryId()));
            news.setGameName(gameNames.get(news.getGameId()));
            User author = users.get(news.getAuthorId());
            if (author != null) {
                news.setAuthorName(displayName(author));
                news.setAuthorAvatar(author.getAvatar());
            }
            news.setLiked(liked.contains(news.getId()));
            news.setFavorited(favorited.contains(news.getId()));
        }
    }

    public void enrichNews(News news, Long userId) {
        if (news != null) {
            enrichNews(List.of(news), userId);
        }
    }

    public void enrichGuides(List<Guide> list, Long userId) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Map<Long, String> gameNames = gameNames(ids(list, Guide::getGameId));
        Map<Long, User> users = users(ids(list, Guide::getAuthorId));
        Set<Long> liked = likedIds(userId, Constants.TARGET_GUIDE, ids(list, Guide::getId));
        Set<Long> favorited = favoriteIds(userId, Constants.TARGET_GUIDE, ids(list, Guide::getId));
        for (Guide guide : list) {
            guide.setGameName(gameNames.get(guide.getGameId()));
            User author = users.get(guide.getAuthorId());
            if (author != null) {
                guide.setAuthorName(displayName(author));
                guide.setAuthorAvatar(author.getAvatar());
            }
            guide.setLiked(liked.contains(guide.getId()));
            guide.setFavorited(favorited.contains(guide.getId()));
        }
    }

    public void enrichGuides(Guide guide, Long userId) {
        if (guide != null) {
            enrichGuides(List.of(guide), userId);
        }
    }

    public void enrichPosts(List<Post> list, Long userId) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Map<Long, String> gameNames = gameNames(ids(list, Post::getGameId));
        Map<Long, String> sectionNames = sectionNames(ids(list, Post::getSectionId));
        Map<Long, User> users = users(ids(list, Post::getAuthorId));
        Set<Long> liked = likedIds(userId, Constants.TARGET_POST, ids(list, Post::getId));
        Set<Long> favorited = favoriteIds(userId, Constants.TARGET_POST, ids(list, Post::getId));
        for (Post post : list) {
            post.setGameName(gameNames.get(post.getGameId()));
            post.setSectionName(sectionNames.get(post.getSectionId()));
            User author = users.get(post.getAuthorId());
            if (author != null) {
                post.setAuthorName(displayName(author));
                post.setAuthorAvatar(author.getAvatar());
            }
            post.setLiked(liked.contains(post.getId()));
            post.setFavorited(favorited.contains(post.getId()));
        }
    }

    public void enrichPosts(Post post, Long userId) {
        if (post != null) {
            enrichPosts(List.of(post), userId);
        }
    }

    public void enrichComments(List<Comment> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Set<Long> userIds = new HashSet<>();
        list.forEach(comment -> {
            if (comment.getUserId() != null) {
                userIds.add(comment.getUserId());
            }
            if (comment.getReplyUserId() != null) {
                userIds.add(comment.getReplyUserId());
            }
        });
        Map<Long, User> users = users(userIds);
        for (Comment comment : list) {
            User user = users.get(comment.getUserId());
            if (user != null) {
                comment.setUserNickname(displayName(user));
                comment.setUserAvatar(user.getAvatar());
            }
            User replyUser = users.get(comment.getReplyUserId());
            if (replyUser != null) {
                comment.setReplyUserNickname(displayName(replyUser));
            }
        }
    }

    public void enrichRatings(List<GameRating> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Map<Long, User> users = users(ids(list, GameRating::getUserId));
        for (GameRating rating : list) {
            User user = users.get(rating.getUserId());
            if (user != null) {
                rating.setUserNickname(displayName(user));
                rating.setUserAvatar(user.getAvatar());
            }
        }
    }

    private <T> Set<Long> ids(List<T> list, Function<T, Long> getter) {
        return list.stream().map(getter).filter(id -> id != null && id > 0).collect(Collectors.toSet());
    }

    private Map<Long, User> users(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return new HashMap<>();
        }
        return userMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
    }

    private Map<Long, String> gameNames(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return new HashMap<>();
        }
        return gameMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Game::getId, Game::getName));
    }

    private Map<Long, String> newsCategoryNames(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return new HashMap<>();
        }
        return newsCategoryMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(NewsCategory::getId, NewsCategory::getName));
    }

    private Map<Long, String> sectionNames(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return new HashMap<>();
        }
        return postSectionMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(PostSection::getId, PostSection::getName));
    }

    private Set<Long> likedIds(Long userId, String targetType, Collection<Long> targetIds) {
        if (userId == null || targetIds.isEmpty()) {
            return Set.of();
        }
        return userLikeMapper.selectList(new LambdaQueryWrapper<UserLike>()
                        .eq(UserLike::getUserId, userId)
                        .eq(UserLike::getTargetType, targetType)
                        .in(UserLike::getTargetId, targetIds))
                .stream().map(UserLike::getTargetId).collect(Collectors.toSet());
    }

    private Set<Long> favoriteIds(Long userId, String targetType, Collection<Long> targetIds) {
        if (userId == null || targetIds.isEmpty()) {
            return Set.of();
        }
        return userFavoriteMapper.selectList(new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getTargetType, targetType)
                        .in(UserFavorite::getTargetId, targetIds))
                .stream().map(UserFavorite::getTargetId).collect(Collectors.toSet());
    }

    public static String displayName(User user) {
        if (user == null) {
            return "未知用户";
        }
        return user.getNickname() == null || user.getNickname().isBlank()
                ? user.getUsername() : user.getNickname();
    }

    public Map<Long, User> userMap(Collection<Long> ids) {
        return new HashMap<>(users(ids));
    }
}
