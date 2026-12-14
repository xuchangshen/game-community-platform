package com.gamecommunity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamecommunity.common.BusinessException;
import com.gamecommunity.common.Constants;
import com.gamecommunity.common.PageResult;
import com.gamecommunity.dto.NewsRequest;
import com.gamecommunity.entity.News;
import com.gamecommunity.entity.NewsCategory;
import com.gamecommunity.mapper.NewsCategoryMapper;
import com.gamecommunity.mapper.NewsMapper;
import com.gamecommunity.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NewsService {

    private final NewsMapper newsMapper;
    private final NewsCategoryMapper newsCategoryMapper;
    private final ContentAssembler contentAssembler;
    private final GameService gameService;

    public List<NewsCategory> categories() {
        return newsCategoryMapper.selectList(new LambdaQueryWrapper<NewsCategory>()
                .eq(NewsCategory::getStatus, 1)
                .orderByAsc(NewsCategory::getSort)
                .orderByAsc(NewsCategory::getId));
    }

    public PageResult<News> pagePublic(Long categoryId, Long gameId, String keyword, long page, long size) {
        Page<News> result = newsMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<News>()
                        .eq(News::getStatus, Constants.NEWS_PUBLISHED)
                        .eq(categoryId != null, News::getCategoryId, categoryId)
                        .eq(gameId != null, News::getGameId, gameId)
                        .like(StringUtils.hasText(keyword), News::getTitle, keyword)
                        .orderByDesc(News::getIsTop)
                        .orderByDesc(News::getPublishTime)
                        .orderByDesc(News::getId));
        Long userId = SecurityUtils.currentUserOrNull() == null ? null : SecurityUtils.userId();
        contentAssembler.enrichNews(result.getRecords(), userId);
        return PageResult.of(result);
    }

    @Transactional
    public News detail(Long id) {
        News news = newsMapper.selectById(id);
        if (news == null || !Integer.valueOf(Constants.NEWS_PUBLISHED).equals(news.getStatus())) {
            throw new BusinessException(404, "资讯不存在或已下架");
        }
        newsMapper.update(null, new LambdaUpdateWrapper<News>()
                .eq(News::getId, id)
                .setSql("view_count = view_count + 1"));
        news.setViewCount((news.getViewCount() == null ? 0 : news.getViewCount()) + 1);
        Long userId = SecurityUtils.currentUserOrNull() == null ? null : SecurityUtils.userId();
        contentAssembler.enrichNews(news, userId);
        return news;
    }

    public List<News> hot(int limit) {
        List<News> list = newsMapper.selectList(new LambdaQueryWrapper<News>()
                .eq(News::getStatus, Constants.NEWS_PUBLISHED)
                .orderByDesc(News::getViewCount)
                .last("limit 50"));
        list = list.stream()
                .sorted(Comparator.comparingInt(this::hotScore).reversed())
                .limit(limit)
                .toList();
        Long userId = SecurityUtils.currentUserOrNull() == null ? null : SecurityUtils.userId();
        contentAssembler.enrichNews(list, userId);
        return list;
    }

    private int hotScore(News news) {
        int score = value(news.getViewCount()) + value(news.getLikeCount()) * 3
                + value(news.getFavoriteCount()) * 4 + value(news.getCommentCount()) * 5;
        return Integer.valueOf(1).equals(news.getIsTop()) ? score + 10000 : score;
    }

    public PageResult<News> search(String keyword, int limit) {
        List<News> list = newsMapper.selectList(new LambdaQueryWrapper<News>()
                .eq(News::getStatus, Constants.NEWS_PUBLISHED)
                .like(News::getTitle, keyword)
                .orderByDesc(News::getViewCount)
                .last("limit " + limit));
        Long userId = SecurityUtils.currentUserOrNull() == null ? null : SecurityUtils.userId();
        contentAssembler.enrichNews(list, userId);
        return new PageResult<>(list, list.size(), 1, limit);
    }

    public News getForEdit(Long id) {
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new BusinessException(404, "资讯不存在");
        }
        contentAssembler.enrichNews(news, SecurityUtils.currentUserOrNull() == null ? null : SecurityUtils.userId());
        return news;
    }

    public PageResult<News> adminPage(String keyword, Integer status, Long categoryId, long page, long size) {
        Page<News> result = newsMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<News>()
                        .like(StringUtils.hasText(keyword), News::getTitle, keyword)
                        .eq(status != null, News::getStatus, status)
                        .eq(categoryId != null, News::getCategoryId, categoryId)
                        .orderByDesc(News::getIsTop)
                        .orderByDesc(News::getCreateTime));
        contentAssembler.enrichNews(result.getRecords(), SecurityUtils.userId());
        return PageResult.of(result);
    }

    @Transactional
    public News create(NewsRequest request) {
        if (request.gameId() != null) {
            gameService.getPublished(request.gameId());
        }
        News news = new News();
        applyRequest(news, request);
        news.setAuthorId(SecurityUtils.userId());
        news.setViewCount(0);
        news.setLikeCount(0);
        news.setFavoriteCount(0);
        news.setCommentCount(0);
        news.setDeleted(0);
        if (Integer.valueOf(Constants.NEWS_PUBLISHED).equals(news.getStatus())) {
            news.setPublishTime(LocalDateTime.now());
        }
        newsMapper.insert(news);
        return news;
    }

    @Transactional
    public News update(Long id, NewsRequest request) {
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new BusinessException(404, "资讯不存在");
        }
        if (request.gameId() != null) {
            gameService.getPublished(request.gameId());
        }
        boolean publish = Integer.valueOf(Constants.NEWS_PUBLISHED).equals(request.status());
        applyRequest(news, request);
        if (publish && news.getPublishTime() == null) {
            news.setPublishTime(LocalDateTime.now());
        }
        newsMapper.updateById(news);
        return news;
    }

    private void applyRequest(News news, NewsRequest request) {
        news.setTitle(request.title().trim());
        news.setCover(request.cover());
        news.setSummary(request.summary());
        news.setContent(request.content());
        news.setCategoryId(request.categoryId());
        news.setGameId(request.gameId());
        news.setStatus(request.status() == null ? Constants.NEWS_DRAFT : request.status());
        news.setIsTop(request.isTop() == null ? 0 : request.isTop());
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new BusinessException(404, "资讯不存在");
        }
        if (status == null || status < 0 || status > 2) {
            throw new BusinessException("状态参数不正确");
        }
        if (Integer.valueOf(Constants.NEWS_PUBLISHED).equals(status) && news.getPublishTime() == null) {
            news.setPublishTime(LocalDateTime.now());
        }
        news.setStatus(status);
        newsMapper.updateById(news);
    }

    @Transactional
    public void delete(Long id) {
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new BusinessException(404, "资讯不存在");
        }
        newsMapper.deleteById(id);
    }

    private int value(Integer number) {
        return number == null ? 0 : number;
    }
}
