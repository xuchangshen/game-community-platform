package com.gamecommunity.controller.admin;

import com.gamecommunity.common.PageResult;
import com.gamecommunity.common.Result;
import com.gamecommunity.dto.AuditRequest;
import com.gamecommunity.entity.AuditRecord;
import com.gamecommunity.entity.Comment;
import com.gamecommunity.entity.Guide;
import com.gamecommunity.entity.Post;
import com.gamecommunity.service.AdminAuditService;
import com.gamecommunity.service.CommentService;
import com.gamecommunity.service.GuideService;
import com.gamecommunity.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminContentController {

    private final GuideService guideService;
    private final PostService postService;
    private final CommentService commentService;
    private final AdminAuditService adminAuditService;

    @GetMapping("/guides")
    public Result<PageResult<Guide>> guides(@RequestParam(required = false) Integer status,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size) {
        return Result.ok(guideService.adminPage(status, keyword, page, size));
    }

    @PutMapping("/guides/{id}/audit")
    public Result<Void> auditGuide(@PathVariable Long id, @Valid @RequestBody AuditRequest request) {
        guideService.audit(id, request);
        return Result.ok();
    }

    @GetMapping("/posts")
    public Result<PageResult<Post>> posts(@RequestParam(required = false) Integer status,
                                          @RequestParam(required = false) Long sectionId,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size) {
        return Result.ok(postService.adminPage(status, sectionId, keyword, page, size));
    }

    @PutMapping("/posts/{id}/audit")
    public Result<Void> auditPost(@PathVariable Long id, @Valid @RequestBody AuditRequest request) {
        postService.audit(id, request);
        return Result.ok();
    }

    @PutMapping("/posts/{id}/flags")
    public Result<Void> updatePostFlags(@PathVariable Long id,
                                        @RequestParam(required = false) Integer isTop,
                                        @RequestParam(required = false) Integer isEssence) {
        postService.updateFlags(id, isTop, isEssence);
        return Result.ok();
    }

    @GetMapping("/comments")
    public Result<PageResult<Comment>> comments(@RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) Integer status,
                                                @RequestParam(required = false) String targetType,
                                                @RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size) {
        return Result.ok(commentService.adminPage(keyword, status, targetType, page, size));
    }

    @PutMapping("/comments/{id}/status")
    public Result<Void> updateCommentStatus(@PathVariable Long id, @RequestParam Integer status) {
        commentService.updateStatus(id, status);
        return Result.ok();
    }

    @GetMapping("/audit-records")
    public Result<PageResult<AuditRecord>> auditRecords(@RequestParam(required = false) String targetType,
                                                         @RequestParam(defaultValue = "1") long page,
                                                         @RequestParam(defaultValue = "10") long size) {
        return Result.ok(adminAuditService.page(targetType, page, size));
    }
}
