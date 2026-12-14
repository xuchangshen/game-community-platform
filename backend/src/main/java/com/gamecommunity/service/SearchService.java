package com.gamecommunity.service;

import com.gamecommunity.vo.SearchResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final GameService gameService;
    private final NewsService newsService;
    private final GuideService guideService;
    private final PostService postService;

    public SearchResultVO search(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return new SearchResultVO("", List.of(), List.of(), List.of(), List.of());
        }
        String trimmed = keyword.trim();
        return new SearchResultVO(
                trimmed,
                gameService.search(trimmed, 8),
                newsService.search(trimmed, 8).records(),
                guideService.search(trimmed, 8),
                postService.search(trimmed, 8));
    }
}
