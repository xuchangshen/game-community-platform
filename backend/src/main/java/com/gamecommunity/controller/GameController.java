package com.gamecommunity.controller;

import com.gamecommunity.common.PageResult;
import com.gamecommunity.common.Result;
import com.gamecommunity.dto.RatingRequest;
import com.gamecommunity.entity.Game;
import com.gamecommunity.entity.GameCategory;
import com.gamecommunity.entity.GameRating;
import com.gamecommunity.service.GameService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;

    @GetMapping("/game-categories")
    public Result<List<GameCategory>> categories() {
        return Result.ok(gameService.categories());
    }

    @GetMapping("/games")
    public Result<PageResult<Game>> list(@RequestParam(required = false) Long categoryId,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(defaultValue = "hot") String sort,
                                         @RequestParam(defaultValue = "1") long page,
                                         @RequestParam(defaultValue = "12") long size) {
        return Result.ok(gameService.pagePublic(categoryId, keyword, sort, page, size));
    }

    @GetMapping("/games/{id}")
    public Result<Game> detail(@PathVariable Long id) {
        return Result.ok(gameService.detail(id));
    }

    @GetMapping("/games/{id}/ratings")
    public Result<PageResult<GameRating>> ratings(@PathVariable Long id,
                                                  @RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size) {
        return Result.ok(gameService.ratings(id, page, size));
    }

    @PostMapping("/games/{id}/ratings")
    public Result<GameRating> rate(@PathVariable Long id, @Valid @RequestBody RatingRequest request) {
        return Result.ok(gameService.rate(id, request));
    }
}
