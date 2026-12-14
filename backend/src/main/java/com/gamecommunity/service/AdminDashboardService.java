package com.gamecommunity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gamecommunity.common.Constants;
import com.gamecommunity.entity.Game;
import com.gamecommunity.entity.GameCategory;
import com.gamecommunity.entity.Guide;
import com.gamecommunity.entity.News;
import com.gamecommunity.entity.Post;
import com.gamecommunity.entity.PostSection;
import com.gamecommunity.entity.User;
import com.gamecommunity.mapper.CommentMapper;
import com.gamecommunity.mapper.GameCategoryMapper;
import com.gamecommunity.mapper.GameMapper;
import com.gamecommunity.mapper.GuideMapper;
import com.gamecommunity.mapper.NewsMapper;
import com.gamecommunity.mapper.PostMapper;
import com.gamecommunity.mapper.PostSectionMapper;
import com.gamecommunity.mapper.UserMapper;
import com.gamecommunity.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final UserMapper userMapper;
    private final GameMapper gameMapper;
    private final GameCategoryMapper gameCategoryMapper;
    private final NewsMapper newsMapper;
    private final GuideMapper guideMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final PostSectionMapper postSectionMapper;

    public DashboardVO dashboard() {
        long userCount = userMapper.selectCount(null);
        long gameCount = gameMapper.selectCount(null);
        long newsCount = newsMapper.selectCount(null);
        long guideCount = guideMapper.selectCount(null);
        long postCount = postMapper.selectCount(null);
        long commentCount = commentMapper.selectCount(null);
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        long todayUsers = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .ge(User::getCreateTime, todayStart));
        long pending = guideMapper.selectCount(new LambdaQueryWrapper<Guide>()
                .eq(Guide::getStatus, Constants.CONTENT_PENDING))
                + postMapper.selectCount(new LambdaQueryWrapper<Post>()
                .eq(Post::getStatus, Constants.CONTENT_PENDING));

        LocalDate startDate = LocalDate.now().minusDays(6);
        LocalDateTime start = startDate.atStartOfDay();
        List<LocalDate> dates = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            dates.add(startDate.plusDays(i));
        }
        Map<LocalDate, Long> userCounts = countByDate(userMapper.selectList(new LambdaQueryWrapper<User>()
                .ge(User::getCreateTime, start)), User::getCreateTime);
        Map<LocalDate, Long> postCounts = countByDate(postMapper.selectList(new LambdaQueryWrapper<Post>()
                .ge(Post::getCreateTime, start)), Post::getCreateTime);
        Map<LocalDate, Long> newsCounts = countByDate(newsMapper.selectList(new LambdaQueryWrapper<News>()
                .ge(News::getCreateTime, start)), News::getCreateTime);

        List<DashboardVO.TrendPoint> userTrend = trend(dates, userCounts);
        List<DashboardVO.TrendPoint> postTrend = trend(dates, postCounts);
        List<DashboardVO.TrendPoint> newsTrend = trend(dates, newsCounts);

        List<DashboardVO.NameCount> categoryDistribution = new ArrayList<>();
        List<GameCategory> categories = gameCategoryMapper.selectList(null);
        for (GameCategory category : categories) {
            long value = gameMapper.selectCount(new LambdaQueryWrapper<Game>()
                    .eq(Game::getCategoryId, category.getId()));
            categoryDistribution.add(new DashboardVO.NameCount(category.getName(), value));
        }

        List<DashboardVO.NameCount> sectionDistribution = new ArrayList<>();
        List<PostSection> sections = postSectionMapper.selectList(null);
        for (PostSection section : sections) {
            long value = postMapper.selectCount(new LambdaQueryWrapper<Post>()
                    .eq(Post::getSectionId, section.getId()));
            sectionDistribution.add(new DashboardVO.NameCount(section.getName(), value));
        }

        return new DashboardVO(userCount, gameCount, newsCount, guideCount, postCount, commentCount,
                todayUsers, pending, userTrend, postTrend, newsTrend,
                categoryDistribution, sectionDistribution);
    }

    private <T> Map<LocalDate, Long> countByDate(List<T> list, java.util.function.Function<T, LocalDateTime> getter) {
        Map<LocalDate, Long> counts = new HashMap<>();
        for (T item : list) {
            LocalDateTime time = getter.apply(item);
            if (time != null) {
                counts.merge(time.toLocalDate(), 1L, Long::sum);
            }
        }
        return counts;
    }

    private List<DashboardVO.TrendPoint> trend(List<LocalDate> dates, Map<LocalDate, Long> counts) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        return dates.stream()
                .map(date -> new DashboardVO.TrendPoint(date.format(formatter),
                        counts.getOrDefault(date, 0L)))
                .toList();
    }
}
