package com.gamecommunity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gamecommunity.common.PageResult;
import com.gamecommunity.entity.Comment;
import com.gamecommunity.entity.Guide;
import com.gamecommunity.entity.Post;
import com.gamecommunity.entity.UserFavorite;
import com.gamecommunity.entity.UserLike;
import com.gamecommunity.mapper.CommentMapper;
import com.gamecommunity.mapper.GuideMapper;
import com.gamecommunity.mapper.PostMapper;
import com.gamecommunity.mapper.UserFavoriteMapper;
import com.gamecommunity.mapper.UserLikeMapper;
import com.gamecommunity.security.SecurityUtils;
import com.gamecommunity.vo.FavoriteItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserCenterService {

    private final GuideMapper guideMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final UserFavoriteMapper userFavoriteMapper;
    private final UserLikeMapper userLikeMapper;
    private final GuideService guideService;
    private final PostService postService;
    private final CommentService commentService;
    private final InteractionService interactionService;

    public Map<String, Long> stats() {
        Long userId = SecurityUtils.userId();
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("guides", guideMapper.selectCount(new LambdaQueryWrapper<Guide>()
                .eq(Guide::getAuthorId, userId)));
        stats.put("posts", postMapper.selectCount(new LambdaQueryWrapper<Post>()
                .eq(Post::getAuthorId, userId)));
        stats.put("comments", commentMapper.selectCount(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getUserId, userId)));
        stats.put("favorites", userFavoriteMapper.selectCount(new LambdaQueryWrapper<UserFavorite>()
                .eq(UserFavorite::getUserId, userId)));
        stats.put("likes", userLikeMapper.selectCount(new LambdaQueryWrapper<UserLike>()
                .eq(UserLike::getUserId, userId)));
        return stats;
    }

    public PageResult<Guide> myGuides(Integer status, long page, long size) {
        return guideService.myGuides(status, page, size);
    }

    public PageResult<Post> myPosts(Integer status, long page, long size) {
        return postService.myPosts(status, page, size);
    }

    public PageResult<Comment> myComments(long page, long size) {
        return commentService.myComments(page, size);
    }

    public PageResult<FavoriteItemVO> myFavorites(long page, long size) {
        return interactionService.myFavorites(page, size);
    }

    public PageResult<FavoriteItemVO> myLikes(long page, long size) {
        return interactionService.myLikes(page, size);
    }
}
