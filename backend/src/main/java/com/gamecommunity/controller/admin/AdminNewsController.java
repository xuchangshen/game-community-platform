package com.gamecommunity.controller.admin;

import com.gamecommunity.common.PageResult;
import com.gamecommunity.common.Result;
import com.gamecommunity.dto.NewsRequest;
import com.gamecommunity.entity.News;
import com.gamecommunity.service.NewsService;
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

@RestController
@RequestMapping("/api/admin/news")
@RequiredArgsConstructor
public class AdminNewsController {

    private final NewsService newsService;

    @GetMapping
    public Result<PageResult<News>> list(@RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) Integer status,
                                         @RequestParam(required = false) Long categoryId,
                                         @RequestParam(defaultValue = "1") long page,
                                         @RequestParam(defaultValue = "10") long size) {
        return Result.ok(newsService.adminPage(keyword, status, categoryId, page, size));
    }

    @GetMapping("/{id}")
    public Result<News> detail(@PathVariable Long id) {
        return Result.ok(newsService.getForEdit(id));
    }

    @PostMapping
    public Result<News> create(@Valid @RequestBody NewsRequest request) {
        return Result.ok(newsService.create(request));
    }

    @PutMapping("/{id}")
    public Result<News> update(@PathVariable Long id, @Valid @RequestBody NewsRequest request) {
        return Result.ok(newsService.update(id, request));
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        newsService.updateStatus(id, status);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        newsService.delete(id);
        return Result.ok();
    }
}
