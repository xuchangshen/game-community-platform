package com.gamecommunity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamecommunity.common.BusinessException;
import com.gamecommunity.common.PageResult;
import com.gamecommunity.dto.RatingRequest;
import com.gamecommunity.entity.Game;
import com.gamecommunity.entity.GameCategory;
import com.gamecommunity.entity.GameRating;
import com.gamecommunity.mapper.GameCategoryMapper;
import com.gamecommunity.mapper.GameMapper;
import com.gamecommunity.mapper.GameRatingMapper;
import com.gamecommunity.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GameService {

    private final GameMapper gameMapper;
    private final GameCategoryMapper gameCategoryMapper;
    private final GameRatingMapper gameRatingMapper;
    private final ContentAssembler contentAssembler;

    public List<GameCategory> categories() {
        List<GameCategory> categories = gameCategoryMapper.selectList(new LambdaQueryWrapper<GameCategory>()
                .eq(GameCategory::getStatus, 1)
                .orderByAsc(GameCategory::getSort)
                .orderByAsc(GameCategory::getId));
        if (categories.isEmpty()) {
            return categories;
        }
        Map<Long, Long> counts = gameMapper.selectList(new LambdaQueryWrapper<Game>()
                        .select(Game::getCategoryId)
                        .eq(Game::getStatus, 1))
                .stream()
                .filter(game -> game.getCategoryId() != null)
                .collect(Collectors.groupingBy(Game::getCategoryId, Collectors.counting()));
        categories.forEach(category -> category.setGameCount(counts.getOrDefault(category.getId(), 0L)));
        return categories;
    }

    public PageResult<Game> pagePublic(Long categoryId, String keyword, String sort, long page, long size) {
        LambdaQueryWrapper<Game> wrapper = new LambdaQueryWrapper<Game>()
                .eq(Game::getStatus, 1)
                .eq(categoryId != null, Game::getCategoryId, categoryId)
                .and(StringUtils.hasText(keyword), w -> w
                        .like(Game::getName, keyword)
                        .or().like(Game::getDeveloper, keyword)
                        .or().like(Game::getPublisher, keyword));
        if ("rating".equals(sort)) {
            wrapper.orderByDesc(Game::getRatingAvg).orderByDesc(Game::getRatingCount);
        } else if ("new".equals(sort)) {
            wrapper.orderByDesc(Game::getReleaseDate).orderByDesc(Game::getId);
        } else {
            wrapper.orderByDesc(Game::getViewCount).orderByDesc(Game::getFavoriteCount);
        }
        Page<Game> result = gameMapper.selectPage(new Page<>(page, size), wrapper);
        fillCategoryName(result.getRecords());
        return PageResult.of(result);
    }

    @Transactional
    public Game detail(Long id) {
        Game game = gameMapper.selectById(id);
        if (game == null || !Integer.valueOf(1).equals(game.getStatus())) {
            throw new BusinessException(404, "游戏不存在或已下架");
        }
        gameMapper.update(null, new LambdaUpdateWrapper<Game>()
                .eq(Game::getId, id)
                .setSql("view_count = view_count + 1"));
        game.setViewCount((game.getViewCount() == null ? 0 : game.getViewCount()) + 1);
        fillCategoryName(List.of(game));
        Long userId = SecurityUtils.currentUserOrNull() == null ? null : SecurityUtils.userId();
        if (userId != null) {
            GameRating rating = gameRatingMapper.selectOne(new LambdaQueryWrapper<GameRating>()
                    .eq(GameRating::getUserId, userId)
                    .eq(GameRating::getGameId, id));
            game.setMyScore(rating == null ? null : rating.getScore());
        }
        return game;
    }

    public PageResult<GameRating> ratings(Long gameId, long page, long size) {
        Page<GameRating> result = gameRatingMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<GameRating>()
                        .eq(GameRating::getGameId, gameId)
                        .orderByDesc(GameRating::getCreateTime));
        contentAssembler.enrichRatings(result.getRecords());
        return PageResult.of(result);
    }

    @Transactional
    public GameRating rate(Long gameId, RatingRequest request) {
        Game game = gameMapper.selectById(gameId);
        if (game == null || !Integer.valueOf(1).equals(game.getStatus())) {
            throw new BusinessException(404, "游戏不存在或已下架");
        }
        Long userId = SecurityUtils.userId();
        GameRating rating = gameRatingMapper.selectOne(new LambdaQueryWrapper<GameRating>()
                .eq(GameRating::getUserId, userId)
                .eq(GameRating::getGameId, gameId));
        if (rating == null) {
            rating = new GameRating();
            rating.setUserId(userId);
            rating.setGameId(gameId);
            rating.setScore(request.score());
            rating.setContent(request.content());
            gameRatingMapper.insert(rating);
        } else {
            rating.setScore(request.score());
            rating.setContent(request.content());
            gameRatingMapper.updateById(rating);
        }
        recalculateGameRating(gameId);
        contentAssembler.enrichRatings(List.of(rating));
        return rating;
    }

    private void recalculateGameRating(Long gameId) {
        List<GameRating> ratings = gameRatingMapper.selectList(new LambdaQueryWrapper<GameRating>()
                .eq(GameRating::getGameId, gameId));
        BigDecimal avg = BigDecimal.ZERO;
        if (!ratings.isEmpty()) {
            int total = ratings.stream().mapToInt(GameRating::getScore).sum();
            avg = BigDecimal.valueOf(total)
                    .divide(BigDecimal.valueOf(ratings.size()), 1, RoundingMode.HALF_UP);
        }
        gameMapper.update(null, new LambdaUpdateWrapper<Game>()
                .eq(Game::getId, gameId)
                .set(Game::getRatingAvg, avg)
                .set(Game::getRatingCount, ratings.size()));
    }

    public List<Game> hotGames(int limit) {
        List<Game> games = gameMapper.selectList(new LambdaQueryWrapper<Game>()
                .eq(Game::getStatus, 1)
                .orderByDesc(Game::getRatingAvg)
                .orderByDesc(Game::getViewCount)
                .orderByDesc(Game::getFavoriteCount)
                .last("limit " + limit));
        fillCategoryName(games);
        return games;
    }

    public List<Game> search(String keyword, int limit) {
        List<Game> games = gameMapper.selectList(new LambdaQueryWrapper<Game>()
                .eq(Game::getStatus, 1)
                .and(w -> w.like(Game::getName, keyword).or().like(Game::getDeveloper, keyword))
                .orderByDesc(Game::getViewCount)
                .last("limit " + limit));
        fillCategoryName(games);
        return games;
    }

    private void fillCategoryName(List<Game> games) {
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

    public Game getPublished(Long gameId) {
        Game game = gameMapper.selectById(gameId);
        if (game == null || !Integer.valueOf(1).equals(game.getStatus())) {
            throw new BusinessException(404, "游戏不存在或已下架");
        }
        return game;
    }
}
