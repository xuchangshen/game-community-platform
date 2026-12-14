package com.gamecommunity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamecommunity.common.BusinessException;
import com.gamecommunity.common.Constants;
import com.gamecommunity.common.PageResult;
import com.gamecommunity.dto.AuditRequest;
import com.gamecommunity.dto.PostRequest;
import com.gamecommunity.entity.AuditRecord;
import com.gamecommunity.entity.Post;
import com.gamecommunity.entity.PostSection;
import com.gamecommunity.mapper.AuditRecordMapper;
import com.gamecommunity.mapper.PostMapper;
import com.gamecommunity.mapper.PostSectionMapper;
import com.gamecommunity.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostMapper postMapper;
    private final PostSectionMapper postSectionMapper;
    private final AuditRecordMapper auditRecordMapper;
    private final ContentAssembler contentAssembler;
    private final GameService gameService;

    public List<PostSection> sections() {
        List<PostSection> sections = postSectionMapper.selectList(new LambdaQueryWrapper<PostSection>()
                .eq(PostSection::getStatus, 1)
                .orderByAsc(PostSection::getSort)
                .orderByAsc(PostSection::getId));
        for (PostSection section : sections) {
            section.setPostCount(postMapper.selectCount(new LambdaQueryWrapper<Post>()
                    .eq(Post::getSectionId, section.getId())
                    .eq(Post::getStatus, Constants.CONTENT_PUBLISHED)));
        }
        return sections;
    }

    public PageResult<Post> pagePublic(Long sectionId, Long gameId, String keyword, String sort, long page, long size) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<Post>()
                .eq(Post::getStatus, Constants.CONTENT_PUBLISHED)
                .eq(sectionId != null, Post::getSectionId, sectionId)
                .eq(gameId != null, Post::getGameId, gameId)
                .and(StringUtils.hasText(keyword), w -> w
                        .like(Post::getTitle, keyword)
                        .or().like(Post::getContent, keyword));
        if ("hot".equals(sort)) {
            wrapper.orderByDesc(Post::getLikeCount).orderByDesc(Post::getViewCount);
        } else {
            wrapper.orderByDesc(Post::getIsTop).orderByDesc(Post::getCreateTime);
        }
        Page<Post> result = postMapper.selectPage(new Page<>(page, size), wrapper);
        contentAssembler.enrichPosts(result.getRecords(), currentUserIdOrNull());
        return PageResult.of(result);
    }

    @Transactional
    public Post detail(Long id) {
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new BusinessException(404, "帖子不存在");
        }
        Long userId = currentUserIdOrNull();
        boolean owner = userId != null && userId.equals(post.getAuthorId());
        boolean admin = SecurityUtils.isAdmin();
        if (!Integer.valueOf(Constants.CONTENT_PUBLISHED).equals(post.getStatus()) && !owner && !admin) {
            throw new BusinessException(404, "帖子不存在或未通过审核");
        }
        if (Integer.valueOf(Constants.CONTENT_PUBLISHED).equals(post.getStatus())) {
            postMapper.update(null, new LambdaUpdateWrapper<Post>()
                    .eq(Post::getId, id)
                    .setSql("view_count = view_count + 1"));
            post.setViewCount((post.getViewCount() == null ? 0 : post.getViewCount()) + 1);
        }
        contentAssembler.enrichPosts(post, userId);
        return post;
    }

    @Transactional
    public Post create(PostRequest request) {
        validateSection(request.sectionId());
        if (request.gameId() != null) {
            gameService.getPublished(request.gameId());
        }
        Post post = new Post();
        post.setTitle(request.title().trim());
        post.setContent(request.content());
        post.setSectionId(request.sectionId());
        post.setGameId(request.gameId());
        post.setAuthorId(SecurityUtils.userId());
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setFavoriteCount(0);
        post.setCommentCount(0);
        post.setIsTop(0);
        post.setIsEssence(0);
        post.setStatus(Constants.CONTENT_PENDING);
        post.setDeleted(0);
        postMapper.insert(post);
        return post;
    }

    @Transactional
    public Post update(Long id, PostRequest request) {
        Post post = requireOwnerOrAdmin(id);
        validateSection(request.sectionId());
        if (request.gameId() != null) {
            gameService.getPublished(request.gameId());
        }
        post.setTitle(request.title().trim());
        post.setContent(request.content());
        post.setSectionId(request.sectionId());
        post.setGameId(request.gameId());
        if (!SecurityUtils.isAdmin()) {
            post.setStatus(Constants.CONTENT_PENDING);
            post.setAuditRemark(null);
        }
        postMapper.updateById(post);
        return post;
    }

    @Transactional
    public void delete(Long id) {
        Post post = requireOwnerOrAdmin(id);
        postMapper.deleteById(post.getId());
    }

    public Post getForEdit(Long id) {
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new BusinessException(404, "帖子不存在");
        }
        if (!SecurityUtils.isAdmin() && !SecurityUtils.userId().equals(post.getAuthorId())) {
            throw new BusinessException(403, "没有操作权限");
        }
        contentAssembler.enrichPosts(post, SecurityUtils.userId());
        return post;
    }

    public PageResult<Post> myPosts(Integer status, long page, long size) {
        Page<Post> result = postMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Post>()
                        .eq(Post::getAuthorId, SecurityUtils.userId())
                        .eq(status != null, Post::getStatus, status)
                        .orderByDesc(Post::getCreateTime));
        contentAssembler.enrichPosts(result.getRecords(), SecurityUtils.userId());
        return PageResult.of(result);
    }

    public PageResult<Post> adminPage(Integer status, Long sectionId, String keyword, long page, long size) {
        Page<Post> result = postMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Post>()
                        .eq(status != null, Post::getStatus, status)
                        .eq(sectionId != null, Post::getSectionId, sectionId)
                        .like(StringUtils.hasText(keyword), Post::getTitle, keyword)
                        .orderByDesc(Post::getCreateTime));
        contentAssembler.enrichPosts(result.getRecords(), SecurityUtils.userId());
        return PageResult.of(result);
    }

    @Transactional
    public void audit(Long id, AuditRequest request) {
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new BusinessException(404, "帖子不存在");
        }
        int status = switch (request.action()) {
            case Constants.ACTION_APPROVE, Constants.ACTION_RESTORE -> Constants.CONTENT_PUBLISHED;
            case Constants.ACTION_REJECT -> Constants.CONTENT_REJECTED;
            case Constants.ACTION_OFFLINE -> Constants.CONTENT_OFFLINE;
            default -> throw new BusinessException("审核动作不正确");
        };
        if (status == Constants.CONTENT_REJECTED && !StringUtils.hasText(request.remark())) {
            throw new BusinessException("驳回时必须填写审核意见");
        }
        post.setStatus(status);
        post.setAuditRemark(request.remark());
        postMapper.updateById(post);

        AuditRecord record = new AuditRecord();
        record.setTargetType(Constants.TARGET_POST);
        record.setTargetId(id);
        record.setAdminId(SecurityUtils.userId());
        record.setAction(request.action());
        record.setRemark(request.remark());
        auditRecordMapper.insert(record);
    }

    @Transactional
    public void updateFlags(Long id, Integer isTop, Integer isEssence) {
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new BusinessException(404, "帖子不存在");
        }
        if (isTop != null) {
            post.setIsTop(isTop);
        }
        if (isEssence != null) {
            post.setIsEssence(isEssence);
        }
        postMapper.updateById(post);
    }

    public List<Post> search(String keyword, int limit) {
        List<Post> list = postMapper.selectList(new LambdaQueryWrapper<Post>()
                .eq(Post::getStatus, Constants.CONTENT_PUBLISHED)
                .and(w -> w.like(Post::getTitle, keyword).or().like(Post::getContent, keyword))
                .orderByDesc(Post::getViewCount)
                .last("limit " + limit));
        contentAssembler.enrichPosts(list, currentUserIdOrNull());
        return list;
    }

    private void validateSection(Long sectionId) {
        PostSection section = postSectionMapper.selectById(sectionId);
        if (section == null || !Integer.valueOf(1).equals(section.getStatus())) {
            throw new BusinessException("社区版块不存在或已关闭");
        }
    }

    private Post requireOwnerOrAdmin(Long id) {
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new BusinessException(404, "帖子不存在");
        }
        if (!SecurityUtils.isAdmin() && !SecurityUtils.userId().equals(post.getAuthorId())) {
            throw new BusinessException(403, "没有操作权限");
        }
        return post;
    }

    private Long currentUserIdOrNull() {
        return SecurityUtils.currentUserOrNull() == null ? null : SecurityUtils.userId();
    }
}
