package com.gamecommunity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamecommunity.common.BusinessException;
import com.gamecommunity.common.Constants;
import com.gamecommunity.common.PageResult;
import com.gamecommunity.entity.Guide;
import com.gamecommunity.entity.News;
import com.gamecommunity.entity.Post;
import com.gamecommunity.entity.User;
import com.gamecommunity.entity.UserFavorite;
import com.gamecommunity.entity.UserLike;
import com.gamecommunity.mapper.GuideMapper;
import com.gamecommunity.mapper.NewsMapper;
import com.gamecommunity.mapper.PostMapper;
import com.gamecommunity.mapper.UserFavoriteMapper;
import com.gamecommunity.mapper.UserLikeMapper;
import com.gamecommunity.mapper.UserMapper;
import com.gamecommunity.security.SecurityUtils;
import com.gamecommunity.vo.FavoriteItemVO;
import com.gamecommunity.vo.InteractionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InteractionService {

    private final UserLikeMapper userLikeMapper;
    private final UserFavoriteMapper userFavoriteMapper;
    private final NewsMapper newsMapper;
    private final GuideMapper guideMapper;
    private final PostMapper postMapper;
    private final UserMapper userMapper;

    @Transactional
    public InteractionVO toggleLike(String targetType, Long targetId) {
        String type = normalizeType(targetType);
        Target target = requirePublished(type, targetId);
        Long userId = SecurityUtils.userId();
        UserLike existing = userLikeMapper.selectOne(new LambdaQueryWrapper<UserLike>()
                .eq(UserLike::getUserId, userId)
                .eq(UserLike::getTargetType, type)
                .eq(UserLike::getTargetId, targetId));
        boolean active;
        int delta;
        if (existing != null) {
            userLikeMapper.deleteById(existing.getId());
            active = false;
            delta = -1;
        } else {
            UserLike like = new UserLike();
            like.setUserId(userId);
            like.setTargetType(type);
            like.setTargetId(targetId);
            userLikeMapper.insert(like);
            active = true;
            delta = 1;
        }
        updateCount(type, targetId, "like_count", delta);
        return new InteractionVO(active, Math.max(0, target.likeCount() + delta));
    }

    @Transactional
    public InteractionVO toggleFavorite(String targetType, Long targetId) {
        String type = normalizeType(targetType);
        Target target = requirePublished(type, targetId);
        Long userId = SecurityUtils.userId();
        UserFavorite existing = userFavoriteMapper.selectOne(new LambdaQueryWrapper<UserFavorite>()
                .eq(UserFavorite::getUserId, userId)
                .eq(UserFavorite::getTargetType, type)
                .eq(UserFavorite::getTargetId, targetId));
        boolean active;
        int delta;
        if (existing != null) {
            userFavoriteMapper.deleteById(existing.getId());
            active = false;
            delta = -1;
        } else {
            UserFavorite favorite = new UserFavorite();
            favorite.setUserId(userId);
            favorite.setTargetType(type);
            favorite.setTargetId(targetId);
            userFavoriteMapper.insert(favorite);
            active = true;
            delta = 1;
        }
        updateCount(type, targetId, "favorite_count", delta);
        return new InteractionVO(active, Math.max(0, target.favoriteCount() + delta));
    }

    public Map<String, Boolean> status(String targetType, Long targetId) {
        String type = normalizeType(targetType);
        Long userId = SecurityUtils.currentUserOrNull() == null ? null : SecurityUtils.userId();
        Map<String, Boolean> result = new LinkedHashMap<>();
        if (userId == null) {
            result.put("liked", false);
            result.put("favorited", false);
            return result;
        }
        result.put("liked", userLikeMapper.selectCount(new LambdaQueryWrapper<UserLike>()
                .eq(UserLike::getUserId, userId)
                .eq(UserLike::getTargetType, type)
                .eq(UserLike::getTargetId, targetId)) > 0);
        result.put("favorited", userFavoriteMapper.selectCount(new LambdaQueryWrapper<UserFavorite>()
                .eq(UserFavorite::getUserId, userId)
                .eq(UserFavorite::getTargetType, type)
                .eq(UserFavorite::getTargetId, targetId)) > 0);
        return result;
    }

    public PageResult<FavoriteItemVO> myFavorites(long page, long size) {
        Page<UserFavorite> result = userFavoriteMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, SecurityUtils.userId())
                        .orderByDesc(UserFavorite::getCreateTime));
        return toItems(result, favorite -> favorite.getTargetType(), favorite -> favorite.getTargetId(),
                favorite -> favorite.getCreateTime());
    }

    public PageResult<FavoriteItemVO> myLikes(long page, long size) {
        Page<UserLike> result = userLikeMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<UserLike>()
                        .eq(UserLike::getUserId, SecurityUtils.userId())
                        .orderByDesc(UserLike::getCreateTime));
        return toItems(result, like -> like.getTargetType(), like -> like.getTargetId(),
                like -> like.getCreateTime());
    }

    private <T> PageResult<FavoriteItemVO> toItems(Page<T> page, Function<T, String> typeGetter,
                                                   Function<T, Long> idGetter,
                                                   Function<T, java.time.LocalDateTime> timeGetter) {
        List<T> records = page.getRecords();
        List<Long> newsIds = records.stream().filter(r -> Constants.TARGET_NEWS.equals(typeGetter.apply(r)))
                .map(idGetter).distinct().toList();
        List<Long> guideIds = records.stream().filter(r -> Constants.TARGET_GUIDE.equals(typeGetter.apply(r)))
                .map(idGetter).distinct().toList();
        List<Long> postIds = records.stream().filter(r -> Constants.TARGET_POST.equals(typeGetter.apply(r)))
                .map(idGetter).distinct().toList();
        Map<Long, News> newsMap = newsIds.isEmpty() ? Map.of()
                : newsMapper.selectBatchIds(newsIds).stream().collect(Collectors.toMap(News::getId, Function.identity()));
        Map<Long, Guide> guideMap = guideIds.isEmpty() ? Map.of()
                : guideMapper.selectBatchIds(guideIds).stream().collect(Collectors.toMap(Guide::getId, Function.identity()));
        Map<Long, Post> postMap = postIds.isEmpty() ? Map.of()
                : postMapper.selectBatchIds(postIds).stream().collect(Collectors.toMap(Post::getId, Function.identity()));

        List<Long> authorIds = new ArrayList<>();
        newsMap.values().forEach(news -> authorIds.add(news.getAuthorId()));
        guideMap.values().forEach(guide -> authorIds.add(guide.getAuthorId()));
        postMap.values().forEach(post -> authorIds.add(post.getAuthorId()));
        Map<Long, User> users = authorIds.isEmpty() ? Map.of()
                : userMapper.selectBatchIds(authorIds.stream().distinct().toList()).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        List<FavoriteItemVO> items = new ArrayList<>();
        for (T record : records) {
            String type = typeGetter.apply(record);
            Long id = idGetter.apply(record);
            FavoriteItemVO item = switch (type) {
                case Constants.TARGET_NEWS -> {
                    News news = newsMap.get(id);
                    yield news == null ? null : new FavoriteItemVO(type, id, news.getTitle(), news.getSummary(),
                            news.getCover(), displayName(users.get(news.getAuthorId())), timeGetter.apply(record),
                            news.getLikeCount(), news.getCommentCount());
                }
                case Constants.TARGET_GUIDE -> {
                    Guide guide = guideMap.get(id);
                    yield guide == null ? null : new FavoriteItemVO(type, id, guide.getTitle(), guide.getSummary(),
                            guide.getCover(), displayName(users.get(guide.getAuthorId())), timeGetter.apply(record),
                            guide.getLikeCount(), guide.getCommentCount());
                }
                case Constants.TARGET_POST -> {
                    Post post = postMap.get(id);
                    yield post == null ? null : new FavoriteItemVO(type, id, post.getTitle(),
                            truncate(post.getContent()), null, displayName(users.get(post.getAuthorId())),
                            timeGetter.apply(record), post.getLikeCount(), post.getCommentCount());
                }
                default -> null;
            };
            if (item != null) {
                items.add(item);
            }
        }
        return new PageResult<>(items, page.getTotal(), page.getCurrent(), page.getSize());
    }

    private Target requirePublished(String type, Long targetId) {
        return switch (type) {
            case Constants.TARGET_NEWS -> {
                News news = newsMapper.selectById(targetId);
                if (news == null || !Integer.valueOf(Constants.NEWS_PUBLISHED).equals(news.getStatus())) {
                    throw new BusinessException(404, "资讯不存在或已下架");
                }
                yield new Target(news.getLikeCount() == null ? 0 : news.getLikeCount(),
                        news.getFavoriteCount() == null ? 0 : news.getFavoriteCount());
            }
            case Constants.TARGET_GUIDE -> {
                Guide guide = guideMapper.selectById(targetId);
                if (guide == null || !Integer.valueOf(Constants.CONTENT_PUBLISHED).equals(guide.getStatus())) {
                    throw new BusinessException(404, "攻略不存在或未通过审核");
                }
                yield new Target(guide.getLikeCount() == null ? 0 : guide.getLikeCount(),
                        guide.getFavoriteCount() == null ? 0 : guide.getFavoriteCount());
            }
            case Constants.TARGET_POST -> {
                Post post = postMapper.selectById(targetId);
                if (post == null || !Integer.valueOf(Constants.CONTENT_PUBLISHED).equals(post.getStatus())) {
                    throw new BusinessException(404, "帖子不存在或未通过审核");
                }
                yield new Target(post.getLikeCount() == null ? 0 : post.getLikeCount(),
                        post.getFavoriteCount() == null ? 0 : post.getFavoriteCount());
            }
            default -> throw new BusinessException("内容类型不正确");
        };
    }

    private void updateCount(String type, Long targetId, String column, int delta) {
        String sql = column + " = GREATEST(" + column + " + (" + delta + "), 0)";
        switch (type) {
            case Constants.TARGET_NEWS -> newsMapper.update(null, new LambdaUpdateWrapper<News>()
                    .eq(News::getId, targetId).setSql(sql));
            case Constants.TARGET_GUIDE -> guideMapper.update(null, new LambdaUpdateWrapper<Guide>()
                    .eq(Guide::getId, targetId).setSql(sql));
            case Constants.TARGET_POST -> postMapper.update(null, new LambdaUpdateWrapper<Post>()
                    .eq(Post::getId, targetId).setSql(sql));
            default -> {
            }
        }
    }

    private String normalizeType(String type) {
        if (type == null) {
            throw new BusinessException("内容类型不能为空");
        }
        String normalized = type.trim().toUpperCase();
        if (!List.of(Constants.TARGET_NEWS, Constants.TARGET_GUIDE, Constants.TARGET_POST).contains(normalized)) {
            throw new BusinessException("内容类型不正确");
        }
        return normalized;
    }

    private String displayName(User user) {
        if (user == null) {
            return "未知用户";
        }
        return user.getNickname() == null || user.getNickname().isBlank()
                ? user.getUsername() : user.getNickname();
    }

    private String truncate(String content) {
        if (content == null) {
            return "";
        }
        String plain = content.replaceAll("\\s+", " ").trim();
        return plain.length() > 90 ? plain.substring(0, 90) + "..." : plain;
    }

    private record Target(int likeCount, int favoriteCount) {
    }
}
