package com.gamecommunity.controller;

import com.gamecommunity.common.Result;
import com.gamecommunity.dto.InteractionRequest;
import com.gamecommunity.service.InteractionService;
import com.gamecommunity.vo.InteractionVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/interactions")
@RequiredArgsConstructor
public class InteractionController {

    private final InteractionService interactionService;

    @PostMapping("/like")
    public Result<InteractionVO> toggleLike(@Valid @RequestBody InteractionRequest request) {
        return Result.ok(interactionService.toggleLike(request.targetType(), request.targetId()));
    }

    @PostMapping("/favorite")
    public Result<InteractionVO> toggleFavorite(@Valid @RequestBody InteractionRequest request) {
        return Result.ok(interactionService.toggleFavorite(request.targetType(), request.targetId()));
    }

    @GetMapping("/status")
    public Result<Map<String, Boolean>> status(@RequestParam String targetType,
                                               @RequestParam Long targetId) {
        return Result.ok(interactionService.status(targetType, targetId));
    }
}
