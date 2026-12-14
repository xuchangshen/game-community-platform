package com.gamecommunity.controller.admin;

import com.gamecommunity.common.PageResult;
import com.gamecommunity.common.Result;
import com.gamecommunity.dto.GameRequest;
import com.gamecommunity.entity.Game;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/games")
@RequiredArgsConstructor
public class AdminGameController {

    private final AdminGameService adminGameService;

    @GetMapping
    public Result<PageResult<Game>> list(@RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) Long categoryId,
                                         @RequestParam(required = false) Integer status,
                                         @RequestParam(defaultValue = "1") long page,
                                         @RequestParam(defaultValue = "10") long size) {
        return Result.ok(adminGameService.page(keyword, categoryId, status, page, size));
    }

    @PostMapping
    public Result<Game> create(@Valid @RequestBody GameRequest request) {
        return Result.ok(adminGameService.create(request));
    }

    @PutMapping("/{id}")
    public Result<Game> update(@PathVariable Long id, @Valid @RequestBody GameRequest request) {
        return Result.ok(adminGameService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        adminGameService.delete(id);
        return Result.ok();
    }
}
