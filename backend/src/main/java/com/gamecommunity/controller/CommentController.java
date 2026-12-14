package com.gamecommunity.controller;

import com.gamecommunity.common.Result;
import com.gamecommunity.dto.CommentRequest;
import com.gamecommunity.entity.Comment;
import com.gamecommunity.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping
    public Result<List<Comment>> list(@RequestParam String targetType,
                                      @RequestParam Long targetId) {
        return Result.ok(commentService.list(targetType, targetId));
    }

    @PostMapping
    public Result<Comment> add(@Valid @RequestBody CommentRequest request) {
        return Result.ok(commentService.add(request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        commentService.delete(id);
        return Result.ok();
    }
}
