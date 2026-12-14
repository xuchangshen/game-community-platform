package com.gamecommunity.controller;

import com.gamecommunity.common.Result;
import com.gamecommunity.service.SearchService;
import com.gamecommunity.vo.SearchResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public Result<SearchResultVO> search(@RequestParam(required = false) String keyword) {
        return Result.ok(searchService.search(keyword));
    }
}
