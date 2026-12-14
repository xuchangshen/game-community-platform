package com.gamecommunity.controller;

import com.gamecommunity.common.PageResult;
import com.gamecommunity.common.Result;
import com.gamecommunity.dto.GuideRequest;
import com.gamecommunity.entity.Guide;
import com.gamecommunity.service.GuideService;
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
@RequestMapping("/api/guides")
@RequiredArgsConstructor
public class GuideController {

    private final GuideService guideService;

    @GetMapping
    public Result<PageResult<Guide>> list(@RequestParam(required = false) Long gameId,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(defaultValue = "new") String sort,
                                          @RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size) {
        return Result.ok(guideService.pagePublic(gameId, keyword, sort, page, size));
    }

    @GetMapping("/{id}")
    public Result<Guide> detail(@PathVariable Long id) {
        return Result.ok(guideService.detail(id));
    }

    @GetMapping("/{id}/edit")
    public Result<Guide> edit(@PathVariable Long id) {
        return Result.ok(guideService.getForEdit(id));
    }

    @PostMapping
    public Result<Guide> create(@Valid @RequestBody GuideRequest request) {
        return Result.ok(guideService.create(request));
    }

    @PutMapping("/{id}")
    public Result<Guide> update(@PathVariable Long id, @Valid @RequestBody GuideRequest request) {
        return Result.ok(guideService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        guideService.delete(id);
        return Result.ok();
    }
}
