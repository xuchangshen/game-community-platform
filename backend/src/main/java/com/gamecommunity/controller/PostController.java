package com.gamecommunity.controller;

import com.gamecommunity.common.PageResult;
import com.gamecommunity.common.Result;
import com.gamecommunity.dto.PostRequest;
import com.gamecommunity.entity.Post;
import com.gamecommunity.entity.PostSection;
import com.gamecommunity.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @GetMapping("/sections")
    public Result<List<PostSection>> sections() {
        return Result.ok(postService.sections());
    }

    @GetMapping("/posts")
    public Result<PageResult<Post>> list(@RequestParam(required = false) Long sectionId,
                                         @RequestParam(required = false) Long gameId,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(defaultValue = "new") String sort,
                                         @RequestParam(defaultValue = "1") long page,
                                         @RequestParam(defaultValue = "10") long size) {
        return Result.ok(postService.pagePublic(sectionId, gameId, keyword, sort, page, size));
    }

    @GetMapping("/posts/{id}")
    public Result<Post> detail(@PathVariable Long id) {
        return Result.ok(postService.detail(id));
    }

    @GetMapping("/posts/{id}/edit")
    public Result<Post> edit(@PathVariable Long id) {
        return Result.ok(postService.getForEdit(id));
    }

    @PostMapping("/posts")
    public Result<Post> create(@Valid @RequestBody PostRequest request) {
        return Result.ok(postService.create(request));
    }

    @PutMapping("/posts/{id}")
    public Result<Post> update(@PathVariable Long id, @Valid @RequestBody PostRequest request) {
        return Result.ok(postService.update(id, request));
    }

    @DeleteMapping("/posts/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        postService.delete(id);
        return Result.ok();
    }
}
