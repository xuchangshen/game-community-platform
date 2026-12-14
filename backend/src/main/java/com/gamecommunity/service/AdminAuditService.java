package com.gamecommunity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamecommunity.common.Constants;
import com.gamecommunity.common.PageResult;
import com.gamecommunity.entity.AuditRecord;
import com.gamecommunity.entity.Guide;
import com.gamecommunity.entity.News;
import com.gamecommunity.entity.Post;
import com.gamecommunity.entity.User;
import com.gamecommunity.mapper.AuditRecordMapper;
import com.gamecommunity.mapper.GuideMapper;
import com.gamecommunity.mapper.NewsMapper;
import com.gamecommunity.mapper.PostMapper;
import com.gamecommunity.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminAuditService {

    private final AuditRecordMapper auditRecordMapper;
    private final UserMapper userMapper;
    private final NewsMapper newsMapper;
    private final GuideMapper guideMapper;
    private final PostMapper postMapper;

    public PageResult<AuditRecord> page(String targetType, long page, long size) {
        Page<AuditRecord> result = auditRecordMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<AuditRecord>()
                        .eq(StringUtils.hasText(targetType), AuditRecord::getTargetType, targetType)
                        .orderByDesc(AuditRecord::getCreateTime));
        List<AuditRecord> records = result.getRecords();
        if (!records.isEmpty()) {
            List<Long> adminIds = records.stream().map(AuditRecord::getAdminId).distinct().toList();
            Map<Long, User> admins = userMapper.selectBatchIds(adminIds).stream()
                    .collect(Collectors.toMap(User::getId, user -> user));
            List<Long> newsIds = records.stream().filter(r -> Constants.TARGET_NEWS.equals(r.getTargetType()))
                    .map(AuditRecord::getTargetId).distinct().toList();
            List<Long> guideIds = records.stream().filter(r -> Constants.TARGET_GUIDE.equals(r.getTargetType()))
                    .map(AuditRecord::getTargetId).distinct().toList();
            List<Long> postIds = records.stream().filter(r -> Constants.TARGET_POST.equals(r.getTargetType()))
                    .map(AuditRecord::getTargetId).distinct().toList();
            Map<Long, String> newsTitles = newsIds.isEmpty() ? Map.of() : newsMapper.selectBatchIds(newsIds).stream()
                    .collect(Collectors.toMap(News::getId, News::getTitle));
            Map<Long, String> guideTitles = guideIds.isEmpty() ? Map.of() : guideMapper.selectBatchIds(guideIds).stream()
                    .collect(Collectors.toMap(Guide::getId, Guide::getTitle));
            Map<Long, String> postTitles = postIds.isEmpty() ? Map.of() : postMapper.selectBatchIds(postIds).stream()
                    .collect(Collectors.toMap(Post::getId, Post::getTitle));
            for (AuditRecord record : records) {
                User admin = admins.get(record.getAdminId());
                record.setAdminName(admin == null ? "管理员" : ContentAssembler.displayName(admin));
                record.setTargetTitle(switch (record.getTargetType()) {
                    case Constants.TARGET_NEWS -> newsTitles.get(record.getTargetId());
                    case Constants.TARGET_GUIDE -> guideTitles.get(record.getTargetId());
                    case Constants.TARGET_POST -> postTitles.get(record.getTargetId());
                    default -> null;
                });
            }
        }
        return PageResult.of(result);
    }
}
