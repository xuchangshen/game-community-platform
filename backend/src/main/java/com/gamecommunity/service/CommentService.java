package com.gamecommunity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamecommunity.common.BusinessException;
import com.gamecommunity.common.Constants;
import com.gamecommunity.common.PageResult;
import com.gamecommunity.dto.CommentRequest;
import com.gamecommunity.entity.Comment;
import com.gamecommunity.entity.Guide;
import com.gamecommunity.entity.News;
import com.gamecommunity.entity.Post;
import com.gamecommunity.mapper.CommentMapper;
import com.gamecommunity.mapper.GuideMapper;
import com.gamecommunity.mapper.NewsMapper;
import com.gamecommunity.mapper.PostMapper;
import com.gamecommunity.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentMapper commentMapper;
    private final NewsMapper newsMapper;
    private final GuideMapper guideMapper;
    private final PostMapper postMapper;
    private final ContentAssembler contentAssembler;

    public List<Comment> list(String targetType, Long targetId) {
        String type = normalizeType(targetType);
        targetTitle(type, targetId, false);
        List<Comment> all = commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getTargetType, type)
                .eq(Comment::getTargetId, targetId)
                .eq(Comment::getStatus, 1)
                .orderByAsc(Comment::getCreateTime)
                .last("limit 500"));
        contentAssembler.enrichComments(all);
        Map<Long, Comment> roots = new LinkedHashMap<>();
        List<Comment> children = new ArrayList<>();
        for (Comment comment : all) {
            if (comment.getParentId() == null || comment.getParentId() == 0) {
                comment.setChildren(new ArrayList<>());
                roots.put(comment.getId(), comment);
            } else {
                children.add(comment);
            }
        }
        for (Comment child : children) {
            Comment root = roots.get(child.getParentId());
            if (root != null) {
                root.getChildren().add(child);
            } else {
                child.setChildren(new ArrayList<>());
                roots.put(child.getId(), child);
            }
        }
        return new ArrayList<>(roots.values());
    }

    @Transactional
    public Comment add(CommentRequest request) {
        String type = normalizeType(request.targetType());
        targetTitle(type, request.targetId(), true);
        String content = request.content().trim();
        if (content.isEmpty()) {
            throw new BusinessException("评论内容不能为空");
        }
        Long parentId = request.parentId() == null ? 0L : request.parentId();
        Long replyUserId = null;
        if (parentId > 0) {
            Comment parent = commentMapper.selectById(parentId);
            if (parent == null || !type.equals(parent.getTargetType())
                    || !request.targetId().equals(parent.getTargetId())) {
                throw new BusinessException("回复的评论不存在");
            }
            if (parent.getParentId() != null && parent.getParentId() > 0) {
                parentId = parent.getParentId();
            }
            replyUserId = parent.getUserId();
        }
        Comment comment = new Comment();
        comment.setTargetType(type);
        comment.setTargetId(request.targetId());
        comment.setUserId(SecurityUtils.userId());
        comment.setParentId(parentId);
        comment.setReplyUserId(replyUserId);
        comment.setContent(content);
        comment.setLikeCount(0);
        comment.setStatus(1);
        comment.setDeleted(0);
        commentMapper.insert(comment);
        changeCommentCount(type, request.targetId(), 1);
        contentAssembler.enrichComments(List.of(comment));
        return comment;
    }

    @Transactional
    public void delete(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(404, "评论不存在");
        }
        if (!SecurityUtils.isAdmin() && !SecurityUtils.userId().equals(comment.getUserId())) {
            throw new BusinessException(403, "没有操作权限");
        }
        int removed = 0;
        if (Integer.valueOf(1).equals(comment.getStatus())) {
            removed++;
        }
        if (comment.getParentId() == null || comment.getParentId() == 0) {
            List<Comment> children = commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                    .eq(Comment::getParentId, id));
            for (Comment child : children) {
                if (Integer.valueOf(1).equals(child.getStatus())) {
                    removed++;
                }
                commentMapper.deleteById(child.getId());
            }
        }
        commentMapper.deleteById(id);
        if (removed > 0) {
            changeCommentCount(comment.getTargetType(), comment.getTargetId(), -removed);
        }
    }

    public PageResult<Comment> myComments(long page, long size) {
        Page<Comment> result = commentMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getUserId, SecurityUtils.userId())
                        .orderByDesc(Comment::getCreateTime));
        enrichTargetTitles(result.getRecords());
        contentAssembler.enrichComments(result.getRecords());
        return PageResult.of(result);
    }

    public PageResult<Comment> adminPage(String keyword, Integer status, String targetType, long page, long size) {
        Page<Comment> result = commentMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Comment>()
                        .like(StringUtils.hasText(keyword), Comment::getContent, keyword)
                        .eq(status != null, Comment::getStatus, status)
                        .eq(StringUtils.hasText(targetType), Comment::getTargetType,
                                StringUtils.hasText(targetType) ? normalizeType(targetType) : null)
                        .orderByDesc(Comment::getCreateTime));
        enrichTargetTitles(result.getRecords());
        contentAssembler.enrichComments(result.getRecords());
        return PageResult.of(result);
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(404, "评论不存在");
        }
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态参数不正确");
        }
        if (status.equals(comment.getStatus())) {
            return;
        }
        int delta = Integer.valueOf(1).equals(status) ? 1 : -1;
        comment.setStatus(status);
        commentMapper.updateById(comment);
        if (comment.getParentId() == null || comment.getParentId() == 0) {
            List<Comment> children = commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                    .eq(Comment::getParentId, id));
            for (Comment child : children) {
                if (!status.equals(child.getStatus())) {
                    child.setStatus(status);
                    commentMapper.updateById(child);
                    delta += Integer.valueOf(1).equals(status) ? 1 : -1;
                }
            }
        }
        changeCommentCount(comment.getTargetType(), comment.getTargetId(), delta);
    }

    private void enrichTargetTitles(List<Comment> comments) {
        if (comments == null || comments.isEmpty()) {
            return;
        }
        List<Long> newsIds = comments.stream().filter(c -> Constants.TARGET_NEWS.equals(c.getTargetType()))
                .map(Comment::getTargetId).distinct().toList();
        List<Long> guideIds = comments.stream().filter(c -> Constants.TARGET_GUIDE.equals(c.getTargetType()))
                .map(Comment::getTargetId).distinct().toList();
        List<Long> postIds = comments.stream().filter(c -> Constants.TARGET_POST.equals(c.getTargetType()))
                .map(Comment::getTargetId).distinct().toList();
        Map<Long, String> newsTitles = newsIds.isEmpty() ? Map.of() : newsMapper.selectBatchIds(newsIds).stream()
                .collect(Collectors.toMap(News::getId, News::getTitle));
        Map<Long, String> guideTitles = guideIds.isEmpty() ? Map.of() : guideMapper.selectBatchIds(guideIds).stream()
                .collect(Collectors.toMap(Guide::getId, Guide::getTitle));
        Map<Long, String> postTitles = postIds.isEmpty() ? Map.of() : postMapper.selectBatchIds(postIds).stream()
                .collect(Collectors.toMap(Post::getId, Post::getTitle));
        for (Comment comment : comments) {
            comment.setTargetTitle(switch (comment.getTargetType()) {
                case Constants.TARGET_NEWS -> newsTitles.get(comment.getTargetId());
                case Constants.TARGET_GUIDE -> guideTitles.get(comment.getTargetId());
                case Constants.TARGET_POST -> postTitles.get(comment.getTargetId());
                default -> null;
            });
        }
    }

    private String targetTitle(String type, Long targetId, boolean requirePublished) {
        String title;
        Integer status;
        switch (type) {
            case Constants.TARGET_NEWS -> {
                News news = newsMapper.selectById(targetId);
                if (news == null) {
                    throw new BusinessException(404, "资讯不存在");
                }
                title = news.getTitle();
                status = news.getStatus();
                requirePublished = requirePublished && status != null
                        && status.equals(Constants.NEWS_PUBLISHED);
            }
            case Constants.TARGET_GUIDE -> {
                Guide guide = guideMapper.selectById(targetId);
                if (guide == null) {
                    throw new BusinessException(404, "攻略不存在");
                }
                title = guide.getTitle();
                status = guide.getStatus();
            }
            case Constants.TARGET_POST -> {
                Post post = postMapper.selectById(targetId);
                if (post == null) {
                    throw new BusinessException(404, "帖子不存在");
                }
                title = post.getTitle();
                status = post.getStatus();
            }
            default -> throw new BusinessException("内容类型不正确");
        }
        if (requirePublished) {
            if (Constants.TARGET_NEWS.equals(type)) {
                if (!Integer.valueOf(Constants.NEWS_PUBLISHED).equals(status)) {
                    throw new BusinessException(404, "内容不存在或已下架");
                }
            } else if (!Integer.valueOf(Constants.CONTENT_PUBLISHED).equals(status)) {
                throw new BusinessException(404, "内容不存在或未通过审核");
            }
        }
        return title;
    }

    private void changeCommentCount(String type, Long targetId, int delta) {
        if (delta == 0) {
            return;
        }
        String sql = "comment_count = GREATEST(comment_count + (" + delta + "), 0)";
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
}
