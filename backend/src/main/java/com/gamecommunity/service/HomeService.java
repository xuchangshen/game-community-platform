package com.gamecommunity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gamecommunity.entity.Banner;
import com.gamecommunity.mapper.BannerMapper;
import com.gamecommunity.vo.HomeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HomeService {

    private final BannerMapper bannerMapper;
    private final GameService gameService;
    private final NewsService newsService;
    private final PostService postService;
    private final RankingService rankingService;

    public HomeVO home() {
        List<Banner> banners = bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .eq(Banner::getStatus, 1)
                .orderByAsc(Banner::getSort)
                .orderByDesc(Banner::getId)
                .last("limit 5"));
        return new HomeVO(
                banners,
                gameService.categories(),
                rankingService.hotGames(6),
                newsService.pagePublic(null, null, null, 1, 6).records(),
                rankingService.hotGuides(4),
                rankingService.hotPosts(6),
                postService.sections());
    }
}
