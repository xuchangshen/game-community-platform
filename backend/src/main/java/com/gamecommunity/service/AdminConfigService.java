package com.gamecommunity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gamecommunity.common.BusinessException;
import com.gamecommunity.dto.BannerRequest;
import com.gamecommunity.dto.CategoryRequest;
import com.gamecommunity.dto.SectionRequest;
import com.gamecommunity.entity.Banner;
import com.gamecommunity.entity.News;
import com.gamecommunity.entity.NewsCategory;
import com.gamecommunity.entity.Post;
import com.gamecommunity.entity.PostSection;
import com.gamecommunity.mapper.BannerMapper;
import com.gamecommunity.mapper.NewsCategoryMapper;
import com.gamecommunity.mapper.NewsMapper;
import com.gamecommunity.mapper.PostMapper;
import com.gamecommunity.mapper.PostSectionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminConfigService {

    private final NewsCategoryMapper newsCategoryMapper;
    private final NewsMapper newsMapper;
    private final PostSectionMapper postSectionMapper;
    private final PostMapper postMapper;
    private final BannerMapper bannerMapper;

    public List<NewsCategory> newsCategories() {
        return newsCategoryMapper.selectList(new LambdaQueryWrapper<NewsCategory>()
                .orderByAsc(NewsCategory::getSort)
                .orderByAsc(NewsCategory::getId));
    }

    @Transactional
    public NewsCategory createNewsCategory(CategoryRequest request) {
        checkNewsCategoryName(request.name(), null);
        NewsCategory category = new NewsCategory();
        applyNewsCategory(category, request);
        category.setDeleted(0);
        newsCategoryMapper.insert(category);
        return category;
    }

    @Transactional
    public NewsCategory updateNewsCategory(Long id, CategoryRequest request) {
        NewsCategory category = newsCategoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(404, "资讯分类不存在");
        }
        checkNewsCategoryName(request.name(), id);
        applyNewsCategory(category, request);
        newsCategoryMapper.updateById(category);
        return category;
    }

    @Transactional
    public void deleteNewsCategory(Long id) {
        long count = newsMapper.selectCount(new LambdaQueryWrapper<News>().eq(News::getCategoryId, id));
        if (count > 0) {
            throw new BusinessException("该分类下仍有资讯，无法删除");
        }
        newsCategoryMapper.deleteById(id);
    }

    public List<PostSection> sections() {
        List<PostSection> sections = postSectionMapper.selectList(new LambdaQueryWrapper<PostSection>()
                .orderByAsc(PostSection::getSort)
                .orderByAsc(PostSection::getId));
        for (PostSection section : sections) {
            section.setPostCount(postMapper.selectCount(new LambdaQueryWrapper<Post>()
                    .eq(Post::getSectionId, section.getId())));
        }
        return sections;
    }

    @Transactional
    public PostSection createSection(SectionRequest request) {
        checkSectionName(request.name(), null);
        PostSection section = new PostSection();
        applySection(section, request);
        section.setDeleted(0);
        postSectionMapper.insert(section);
        return section;
    }

    @Transactional
    public PostSection updateSection(Long id, SectionRequest request) {
        PostSection section = postSectionMapper.selectById(id);
        if (section == null) {
            throw new BusinessException(404, "社区版块不存在");
        }
        checkSectionName(request.name(), id);
        applySection(section, request);
        postSectionMapper.updateById(section);
        return section;
    }

    @Transactional
    public void deleteSection(Long id) {
        long count = postMapper.selectCount(new LambdaQueryWrapper<Post>().eq(Post::getSectionId, id));
        if (count > 0) {
            throw new BusinessException("该版块下仍有帖子，无法删除");
        }
        postSectionMapper.deleteById(id);
    }

    public List<Banner> banners() {
        return bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .orderByAsc(Banner::getSort)
                .orderByDesc(Banner::getId));
    }

    @Transactional
    public Banner createBanner(BannerRequest request) {
        Banner banner = new Banner();
        applyBanner(banner, request);
        banner.setDeleted(0);
        bannerMapper.insert(banner);
        return banner;
    }

    @Transactional
    public Banner updateBanner(Long id, BannerRequest request) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new BusinessException(404, "轮播图不存在");
        }
        applyBanner(banner, request);
        bannerMapper.updateById(banner);
        return banner;
    }

    @Transactional
    public void deleteBanner(Long id) {
        bannerMapper.deleteById(id);
    }

    private void applyNewsCategory(NewsCategory category, CategoryRequest request) {
        category.setName(request.name().trim());
        category.setSort(request.sort() == null ? 0 : request.sort());
        category.setStatus(request.status() == null ? 1 : request.status());
    }

    private void applySection(PostSection section, SectionRequest request) {
        section.setName(request.name().trim());
        section.setDescription(request.description());
        section.setIcon(request.icon());
        section.setSort(request.sort() == null ? 0 : request.sort());
        section.setStatus(request.status() == null ? 1 : request.status());
    }

    private void applyBanner(Banner banner, BannerRequest request) {
        banner.setTitle(request.title().trim());
        banner.setImage(request.image());
        banner.setLinkType(request.linkType());
        banner.setLinkId(request.linkId());
        banner.setSort(request.sort() == null ? 0 : request.sort());
        banner.setStatus(request.status() == null ? 1 : request.status());
    }

    private void checkNewsCategoryName(String name, Long excludeId) {
        long count = newsCategoryMapper.selectCount(new LambdaQueryWrapper<NewsCategory>()
                .eq(NewsCategory::getName, name.trim())
                .ne(excludeId != null, NewsCategory::getId, excludeId));
        if (count > 0) {
            throw new BusinessException("分类名称已存在");
        }
    }

    private void checkSectionName(String name, Long excludeId) {
        long count = postSectionMapper.selectCount(new LambdaQueryWrapper<PostSection>()
                .eq(PostSection::getName, name.trim())
                .ne(excludeId != null, PostSection::getId, excludeId));
        if (count > 0) {
            throw new BusinessException("版块名称已存在");
        }
    }
}
