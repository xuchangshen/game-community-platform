package com.gamecommunity.controller;

import com.gamecommunity.common.PageResult;
import com.gamecommunity.common.Result;
import com.gamecommunity.entity.News;
import com.gamecommunity.entity.NewsCategory;
import com.gamecommunity.service.NewsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class NewsController {

    private final NewsService newsService;

    @GetMapping("/news-categories")
    public Result<List<NewsCategory>> categories() {
        return Result.ok(newsService.categories());
    }

    @GetMapping("/news")
    public Result<PageResult<News>> list(@RequestParam(required = false) Long categoryId,
                                         @RequestParam(required = false) Long gameId,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(defaultValue = "1") long page,
                                         @RequestParam(defaultValue = "10") long size) {
        return Result.ok(newsService.pagePublic(categoryId, gameId, keyword, page, size));
    }

    @GetMapping("/news/hot")
    public Result<List<News>> hot(@RequestParam(defaultValue = "6") int limit) {
        return Result.ok(newsService.hot(limit));
    }

    @GetMapping("/news/{id}")
    public Result<News> detail(@PathVariable Long id) {
        return Result.ok(newsService.detail(id));
    }
}
