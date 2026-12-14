package com.gamecommunity.controller;

import com.gamecommunity.common.Result;
import com.gamecommunity.entity.Game;
import com.gamecommunity.entity.Guide;
import com.gamecommunity.entity.Post;
import com.gamecommunity.service.RankingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rankings")
@RequiredArgsConstructor
public class RankingController {

    private final RankingService rankingService;

    @GetMapping("/games")
    public Result<List<Game>> games(@RequestParam(defaultValue = "10") int limit) {
        return Result.ok(rankingService.hotGames(limit));
    }

    @GetMapping("/guides")
    public Result<List<Guide>> guides(@RequestParam(defaultValue = "10") int limit) {
        return Result.ok(rankingService.hotGuides(limit));
    }

    @GetMapping("/posts")
    public Result<List<Post>> posts(@RequestParam(defaultValue = "10") int limit) {
        return Result.ok(rankingService.hotPosts(limit));
    }
}
