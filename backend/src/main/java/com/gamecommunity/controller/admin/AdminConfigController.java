package com.gamecommunity.controller.admin;

import com.gamecommunity.common.Result;
import com.gamecommunity.dto.BannerRequest;
import com.gamecommunity.dto.CategoryRequest;
import com.gamecommunity.dto.SectionRequest;
import com.gamecommunity.entity.Banner;
import com.gamecommunity.entity.GameCategory;
import com.gamecommunity.entity.NewsCategory;
import com.gamecommunity.entity.PostSection;
import com.gamecommunity.service.AdminConfigService;
import com.gamecommunity.service.AdminGameService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminConfigController {

    private final AdminGameService adminGameService;
    private final AdminConfigService adminConfigService;

    @GetMapping("/game-categories")
    public Result<List<GameCategory>> gameCategories() {
        return Result.ok(adminGameService.categories());
    }

    @PostMapping("/game-categories")
    public Result<GameCategory> createGameCategory(@Valid @RequestBody CategoryRequest request) {
        return Result.ok(adminGameService.createCategory(request));
    }

    @PutMapping("/game-categories/{id}")
    public Result<GameCategory> updateGameCategory(@PathVariable Long id,
                                                   @Valid @RequestBody CategoryRequest request) {
        return Result.ok(adminGameService.updateCategory(id, request));
    }

    @DeleteMapping("/game-categories/{id}")
    public Result<Void> deleteGameCategory(@PathVariable Long id) {
        adminGameService.deleteCategory(id);
        return Result.ok();
    }

    @GetMapping("/news-categories")
    public Result<List<NewsCategory>> newsCategories() {
        return Result.ok(adminConfigService.newsCategories());
    }

    @PostMapping("/news-categories")
    public Result<NewsCategory> createNewsCategory(@Valid @RequestBody CategoryRequest request) {
        return Result.ok(adminConfigService.createNewsCategory(request));
    }

    @PutMapping("/news-categories/{id}")
    public Result<NewsCategory> updateNewsCategory(@PathVariable Long id,
                                                   @Valid @RequestBody CategoryRequest request) {
        return Result.ok(adminConfigService.updateNewsCategory(id, request));
    }

    @DeleteMapping("/news-categories/{id}")
    public Result<Void> deleteNewsCategory(@PathVariable Long id) {
        adminConfigService.deleteNewsCategory(id);
        return Result.ok();
    }

    @GetMapping("/sections")
    public Result<List<PostSection>> sections() {
        return Result.ok(adminConfigService.sections());
    }

    @PostMapping("/sections")
    public Result<PostSection> createSection(@Valid @RequestBody SectionRequest request) {
        return Result.ok(adminConfigService.createSection(request));
    }

    @PutMapping("/sections/{id}")
    public Result<PostSection> updateSection(@PathVariable Long id,
                                             @Valid @RequestBody SectionRequest request) {
        return Result.ok(adminConfigService.updateSection(id, request));
    }

    @DeleteMapping("/sections/{id}")
    public Result<Void> deleteSection(@PathVariable Long id) {
        adminConfigService.deleteSection(id);
        return Result.ok();
    }

    @GetMapping("/banners")
    public Result<List<Banner>> banners() {
        return Result.ok(adminConfigService.banners());
    }

    @PostMapping("/banners")
    public Result<Banner> createBanner(@Valid @RequestBody BannerRequest request) {
        return Result.ok(adminConfigService.createBanner(request));
    }

    @PutMapping("/banners/{id}")
    public Result<Banner> updateBanner(@PathVariable Long id,
                                       @Valid @RequestBody BannerRequest request) {
        return Result.ok(adminConfigService.updateBanner(id, request));
    }

    @DeleteMapping("/banners/{id}")
    public Result<Void> deleteBanner(@PathVariable Long id) {
        adminConfigService.deleteBanner(id);
        return Result.ok();
    }
}
