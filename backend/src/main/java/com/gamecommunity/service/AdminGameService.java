package com.gamecommunity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamecommunity.common.BusinessException;
import com.gamecommunity.common.PageResult;
import com.gamecommunity.dto.CategoryRequest;
import com.gamecommunity.dto.GameRequest;
import com.gamecommunity.entity.Game;
import com.gamecommunity.entity.GameCategory;
import com.gamecommunity.entity.GameRating;
import com.gamecommunity.entity.Guide;
import com.gamecommunity.entity.News;
import com.gamecommunity.entity.Post;
import com.gamecommunity.mapper.GameCategoryMapper;
import com.gamecommunity.mapper.GameMapper;
import com.gamecommunity.mapper.GameRatingMapper;
import com.gamecommunity.mapper.GuideMapper;
import com.gamecommunity.mapper.NewsMapper;
import com.gamecommunity.mapper.PostMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminGameService {

    private final GameMapper gameMapper;
    private final GameCategoryMapper gameCategoryMapper;
    private final NewsMapper newsMapper;
    private final GuideMapper guideMapper;
    private final PostMapper postMapper;
    private final GameRatingMapper gameRatingMapper;

    public PageResult<Game> page(String keyword, Long categoryId, Integer status, long page, long size) {
        Page<Game> result = gameMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Game>()
                        .like(StringUtils.hasText(keyword), Game::getName, keyword)
                        .eq(categoryId != null, Game::getCategoryId, categoryId)
                        .eq(status != null, Game::getStatus, status)
                        .orderByDesc(Game::getCreateTime));
        fillCategoryNames(result.getRecords());
        return PageResult.of(result);
    }

    @Transactional
    public Game create(GameRequest request) {
        requireCategory(request.categoryId());
        Game game = new Game();
        applyRequest(game, request);
        game.setRatingAvg(BigDecimal.ZERO);
        game.setRatingCount(0);
        game.setViewCount(0);
        game.setFavoriteCount(0);
        game.setDeleted(0);
        gameMapper.insert(game);
        return game;
    }

    @Transactional
    public Game update(Long id, GameRequest request) {
        Game game = gameMapper.selectById(id);
        if (game == null) {
            throw new BusinessException(404, "游戏不存在");
        }
        requireCategory(request.categoryId());
        applyRequest(game, request);
        gameMapper.updateById(game);
        return game;
    }

    @Transactional
    public void delete(Long id) {
        Game game = gameMapper.selectById(id);
        if (game == null) {
            throw new BusinessException(404, "游戏不存在");
        }
        long newsCount = newsMapper.selectCount(new LambdaQueryWrapper<News>().eq(News::getGameId, id));
        long guideCount = guideMapper.selectCount(new LambdaQueryWrapper<Guide>().eq(Guide::getGameId, id));
        long postCount = postMapper.selectCount(new LambdaQueryWrapper<Post>().eq(Post::getGameId, id));
        if (newsCount + guideCount + postCount > 0) {
            throw new BusinessException("该游戏下仍有关联的资讯、攻略或帖子，无法删除");
        }
        gameRatingMapper.delete(new LambdaQueryWrapper<GameRating>().eq(GameRating::getGameId, id));
        gameMapper.deleteById(id);
    }

    private void applyRequest(Game game, GameRequest request) {
        game.setName(request.name().trim());
        game.setCategoryId(request.categoryId());
        game.setCover(request.cover());
        game.setBanner(request.banner());
        game.setDeveloper(request.developer());
        game.setPublisher(request.publisher());
        game.setPlatform(request.platform());
        game.setReleaseDate(request.releaseDate());
        game.setDescription(request.description());
        game.setStatus(request.status() == null ? 1 : request.status());
    }

    private void requireCategory(Long categoryId) {
        GameCategory category = gameCategoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BusinessException("游戏分类不存在");
        }
    }

    private void fillCategoryNames(List<Game> games) {
        if (games == null || games.isEmpty()) {
            return;
        }
        List<Long> ids = games.stream().map(Game::getCategoryId).filter(id -> id != null).distinct().toList();
        if (ids.isEmpty()) {
            return;
        }
        Map<Long, String> names = gameCategoryMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(GameCategory::getId, GameCategory::getName));
        games.forEach(game -> game.setCategoryName(names.get(game.getCategoryId())));
    }

    public List<GameCategory> categories() {
        List<GameCategory> categories = gameCategoryMapper.selectList(new LambdaQueryWrapper<GameCategory>()
                .orderByAsc(GameCategory::getSort)
                .orderByAsc(GameCategory::getId));
        for (GameCategory category : categories) {
            category.setGameCount(gameMapper.selectCount(new LambdaQueryWrapper<Game>()
                    .eq(Game::getCategoryId, category.getId())));
        }
        return categories;
    }

    @Transactional
    public GameCategory createCategory(CategoryRequest request) {
        checkCategoryName(request.name(), null);
        GameCategory category = new GameCategory();
        applyCategory(category, request);
        category.setDeleted(0);
        gameCategoryMapper.insert(category);
        return category;
    }

    @Transactional
    public GameCategory updateCategory(Long id, CategoryRequest request) {
        GameCategory category = gameCategoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(404, "分类不存在");
        }
        checkCategoryName(request.name(), id);
        applyCategory(category, request);
        gameCategoryMapper.updateById(category);
        return category;
    }

    @Transactional
    public void deleteCategory(Long id) {
        long games = gameMapper.selectCount(new LambdaQueryWrapper<Game>().eq(Game::getCategoryId, id));
        if (games > 0) {
            throw new BusinessException("该分类下仍有游戏，无法删除");
        }
        gameCategoryMapper.deleteById(id);
    }

    private void applyCategory(GameCategory category, CategoryRequest request) {
        category.setName(request.name().trim());
        category.setIcon(request.icon());
        category.setSort(request.sort() == null ? 0 : request.sort());
        category.setStatus(request.status() == null ? 1 : request.status());
    }

    private void checkCategoryName(String name, Long excludeId) {
        long count = gameCategoryMapper.selectCount(new LambdaQueryWrapper<GameCategory>()
                .eq(GameCategory::getName, name.trim())
                .ne(excludeId != null, GameCategory::getId, excludeId));
        if (count > 0) {
            throw new BusinessException("分类名称已存在");
        }
    }
}
