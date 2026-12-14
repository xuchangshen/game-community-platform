package com.gamecommunity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamecommunity.common.BusinessException;
import com.gamecommunity.common.Constants;
import com.gamecommunity.common.PageResult;
import com.gamecommunity.dto.AuditRequest;
import com.gamecommunity.dto.GuideRequest;
import com.gamecommunity.entity.AuditRecord;
import com.gamecommunity.entity.Guide;
import com.gamecommunity.mapper.AuditRecordMapper;
import com.gamecommunity.mapper.GuideMapper;
import com.gamecommunity.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GuideService {

    private final GuideMapper guideMapper;
    private final AuditRecordMapper auditRecordMapper;
    private final ContentAssembler contentAssembler;
    private final GameService gameService;

    public PageResult<Guide> pagePublic(Long gameId, String keyword, String sort, long page, long size) {
        LambdaQueryWrapper<Guide> wrapper = new LambdaQueryWrapper<Guide>()
                .eq(Guide::getStatus, Constants.CONTENT_PUBLISHED)
                .eq(gameId != null, Guide::getGameId, gameId)
                .and(StringUtils.hasText(keyword), w -> w
                        .like(Guide::getTitle, keyword)
                        .or().like(Guide::getSummary, keyword));
        if ("hot".equals(sort)) {
            wrapper.orderByDesc(Guide::getLikeCount).orderByDesc(Guide::getViewCount);
        } else {
            wrapper.orderByDesc(Guide::getCreateTime);
        }
        Page<Guide> result = guideMapper.selectPage(new Page<>(page, size), wrapper);
        contentAssembler.enrichGuides(result.getRecords(), currentUserIdOrNull());
        return PageResult.of(result);
    }

    @Transactional
    public Guide detail(Long id) {
        Guide guide = guideMapper.selectById(id);
        if (guide == null) {
            throw new BusinessException(404, "攻略不存在");
        }
        Long userId = currentUserIdOrNull();
        boolean owner = userId != null && userId.equals(guide.getAuthorId());
        boolean admin = SecurityUtils.isAdmin();
        if (!Integer.valueOf(Constants.CONTENT_PUBLISHED).equals(guide.getStatus()) && !owner && !admin) {
            throw new BusinessException(404, "攻略不存在或未通过审核");
        }
        if (Integer.valueOf(Constants.CONTENT_PUBLISHED).equals(guide.getStatus())) {
            guideMapper.update(null, new LambdaUpdateWrapper<Guide>()
                    .eq(Guide::getId, id)
                    .setSql("view_count = view_count + 1"));
            guide.setViewCount((guide.getViewCount() == null ? 0 : guide.getViewCount()) + 1);
        }
        contentAssembler.enrichGuides(guide, userId);
        return guide;
    }

    @Transactional
    public Guide create(GuideRequest request) {
        gameService.getPublished(request.gameId());
        Guide guide = new Guide();
        guide.setTitle(request.title().trim());
        guide.setCover(request.cover());
        guide.setSummary(request.summary());
        guide.setContent(request.content());
        guide.setGameId(request.gameId());
        guide.setAuthorId(SecurityUtils.userId());
        guide.setViewCount(0);
        guide.setLikeCount(0);
        guide.setFavoriteCount(0);
        guide.setCommentCount(0);
        guide.setStatus(Constants.CONTENT_PENDING);
        guide.setDeleted(0);
        guideMapper.insert(guide);
        return guide;
    }

    @Transactional
    public Guide update(Long id, GuideRequest request) {
        Guide guide = requireOwnerOrAdmin(id);
        gameService.getPublished(request.gameId());
        guide.setTitle(request.title().trim());
        guide.setCover(request.cover());
        guide.setSummary(request.summary());
        guide.setContent(request.content());
        guide.setGameId(request.gameId());
        if (!SecurityUtils.isAdmin()) {
            guide.setStatus(Constants.CONTENT_PENDING);
            guide.setAuditRemark(null);
        }
        guideMapper.updateById(guide);
        return guide;
    }

    @Transactional
    public void delete(Long id) {
        Guide guide = requireOwnerOrAdmin(id);
        guideMapper.deleteById(guide.getId());
    }

    public Guide getForEdit(Long id) {
        Guide guide = guideMapper.selectById(id);
        if (guide == null) {
            throw new BusinessException(404, "攻略不存在");
        }
        if (!SecurityUtils.isAdmin() && !SecurityUtils.userId().equals(guide.getAuthorId())) {
            throw new BusinessException(403, "没有操作权限");
        }
        contentAssembler.enrichGuides(guide, SecurityUtils.userId());
        return guide;
    }

    public PageResult<Guide> myGuides(Integer status, long page, long size) {
        Page<Guide> result = guideMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Guide>()
                        .eq(Guide::getAuthorId, SecurityUtils.userId())
                        .eq(status != null, Guide::getStatus, status)
                        .orderByDesc(Guide::getCreateTime));
        contentAssembler.enrichGuides(result.getRecords(), SecurityUtils.userId());
        return PageResult.of(result);
    }

    public PageResult<Guide> adminPage(Integer status, String keyword, long page, long size) {
        Page<Guide> result = guideMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Guide>()
                        .eq(status != null, Guide::getStatus, status)
                        .like(StringUtils.hasText(keyword), Guide::getTitle, keyword)
                        .orderByDesc(Guide::getCreateTime));
        contentAssembler.enrichGuides(result.getRecords(), SecurityUtils.userId());
        return PageResult.of(result);
    }

    @Transactional
    public void audit(Long id, AuditRequest request) {
        Guide guide = guideMapper.selectById(id);
        if (guide == null) {
            throw new BusinessException(404, "攻略不存在");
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
        guide.setStatus(status);
        guide.setAuditRemark(request.remark());
        guideMapper.updateById(guide);

        AuditRecord record = new AuditRecord();
        record.setTargetType(Constants.TARGET_GUIDE);
        record.setTargetId(id);
        record.setAdminId(SecurityUtils.userId());
        record.setAction(request.action());
        record.setRemark(request.remark());
        auditRecordMapper.insert(record);
    }

    public List<Guide> search(String keyword, int limit) {
        List<Guide> list = guideMapper.selectList(new LambdaQueryWrapper<Guide>()
                .eq(Guide::getStatus, Constants.CONTENT_PUBLISHED)
                .and(w -> w.like(Guide::getTitle, keyword).or().like(Guide::getSummary, keyword))
                .orderByDesc(Guide::getViewCount)
                .last("limit " + limit));
        contentAssembler.enrichGuides(list, currentUserIdOrNull());
        return list;
    }

    private Guide requireOwnerOrAdmin(Long id) {
        Guide guide = guideMapper.selectById(id);
        if (guide == null) {
            throw new BusinessException(404, "攻略不存在");
        }
        if (!SecurityUtils.isAdmin() && !SecurityUtils.userId().equals(guide.getAuthorId())) {
            throw new BusinessException(403, "没有操作权限");
        }
        return guide;
    }

    private Long currentUserIdOrNull() {
        return SecurityUtils.currentUserOrNull() == null ? null : SecurityUtils.userId();
    }
}
