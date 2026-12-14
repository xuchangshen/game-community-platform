<template>
  <div class="gc-page home">
    <div class="gc-container">
      <el-skeleton v-if="loading" :rows="8" animated />

      <template v-else>
        <section class="hero">
          <el-carousel height="328px" :interval="5200" arrow="hover" class="hero__carousel">
            <el-carousel-item v-for="banner in data.banners" :key="banner.id">
              <div class="banner" @click="openBanner(banner)">
                <img :src="banner.image" :alt="banner.title" @error="onImageError" />
                <div class="banner__mask">
                  <span class="gc-chip">编辑推荐</span>
                  <h2>{{ banner.title }}</h2>
                  <p>点击进入专题，查看最新资讯与玩家讨论</p>
                </div>
              </div>
            </el-carousel-item>
          </el-carousel>

          <aside class="hero__side">
            <div class="hero__card">
              <h3>社区动态</h3>
              <ul class="quick">
                <li v-for="section in data.sections.slice(0, 4)" :key="section.id">
                  <router-link :to="{ name: 'forum', query: { sectionId: section.id } }">
                    <span>{{ section.name }}</span>
                    <span class="gc-dim">{{ section.postCount || 0 }} 帖</span>
                  </router-link>
                </li>
              </ul>
            </div>
            <div class="hero__card hero__card--accent">
              <h3>成为创作者</h3>
              <p class="gc-muted">发布攻略与帖子，参与社区共建，审核通过后即可展示给所有玩家。</p>
              <el-button type="primary" round @click="$router.push('/guides/new')">发布攻略</el-button>
            </div>
          </aside>
        </section>

        <div class="cates">
          <router-link v-for="cate in data.categories" :key="cate.id" :to="{ name: 'games', query: { categoryId: cate.id } }" class="cate">
            <span class="cate__dot"></span>{{ cate.name }}
            <span class="gc-dim">{{ cate.gameCount || 0 }}</span>
          </router-link>
        </div>

        <div class="gc-section-head">
          <h2>热门游戏</h2>
          <router-link to="/games" class="more">全部游戏 →</router-link>
        </div>
        <div class="games">
          <router-link v-for="(game, index) in data.hotGames" :key="game.id" :to="`/games/${game.id}`" class="game gc-card gc-card--hover reveal" :style="{ transitionDelay: `${(index % 6) * 60}ms` }">
            <CoverImage :src="game.cover" :title="game.name" aspect="3 / 4" :radius="0" />
            <div class="game__body">
              <h3 class="gc-clamp-1">{{ game.name }}</h3>
              <div class="gc-meta">
                <span>{{ game.categoryName || '综合' }}</span>
                <span>★ {{ formatScore(game.ratingAvg) }}</span>
              </div>
              <p class="gc-clamp-2 gc-dim">{{ game.description || '暂无简介' }}</p>
            </div>
          </router-link>
        </div>

        <div class="columns">
          <section class="main-col">
            <div class="gc-section-head">
              <h2>最新资讯</h2>
              <router-link to="/news" class="more">更多资讯 →</router-link>
            </div>
            <div class="news-list">
              <router-link v-for="(item, index) in data.latestNews" :key="item.id" :to="`/news/${item.id}`" class="news gc-card gc-card--hover reveal" :style="{ transitionDelay: `${index * 60}ms` }">
                <div class="news__body">
                  <div class="news__tags">
                    <span class="gc-chip">{{ item.categoryName || '资讯' }}</span>
                    <span v-if="item.isTop === 1" class="gc-chip gc-chip--cyan">置顶</span>
                    <span v-if="item.gameName" class="gc-chip gc-chip--gray">{{ item.gameName }}</span>
                  </div>
                  <h3 class="gc-clamp-1">{{ item.title }}</h3>
                  <p class="gc-clamp-2 gc-muted">{{ item.summary }}</p>
                  <div class="gc-meta">
                    <span>{{ item.authorName || '星游社' }}</span>
                    <span>{{ fromNow(item.publishTime || item.createTime) }}</span>
                    <span>浏览 {{ item.viewCount }}</span>
                    <span>评论 {{ item.commentCount }}</span>
                  </div>
                </div>
                <CoverImage :src="item.cover" :title="item.title" :height="104" :radius="10" class="news__cover" />
              </router-link>
            </div>
          </section>

          <aside class="side-col">
            <div class="gc-section-head">
              <h2>热门攻略</h2>
              <router-link to="/guides" class="more">更多 →</router-link>
            </div>
            <div class="guide-list gc-panel">
              <router-link v-for="(item, index) in data.hotGuides" :key="item.id" :to="`/guides/${item.id}`" class="guide">
                <span class="guide__rank" :class="{ top: index < 3 }">{{ index + 1 }}</span>
                <div class="guide__thumb">
                  <CoverImage :src="item.cover" :title="item.title" :height="46" :radius="8" />
                </div>
                <div class="guide__body">
                  <h4 class="gc-clamp-1">{{ item.title }}</h4>
                  <div class="gc-meta">
                    <span>{{ item.gameName || '综合' }}</span>
                    <span>赞 {{ item.likeCount }}</span>
                  </div>
                </div>
              </router-link>
              <div v-if="!data.hotGuides.length" class="gc-empty">暂无攻略</div>
            </div>

            <div class="gc-section-head">
              <h2>论坛热帖</h2>
              <router-link to="/forum" class="more">更多 →</router-link>
            </div>
            <div class="hot-posts gc-panel">
              <router-link v-for="item in data.hotPosts" :key="item.id" :to="`/forum/${item.id}`" class="hot-post">
                <h4 class="gc-clamp-1">{{ item.title }}</h4>
                <div class="gc-meta">
                  <span>{{ item.sectionName || '综合讨论' }}</span>
                  <span>{{ item.authorName }}</span>
                  <span>{{ item.commentCount }} 回复</span>
                </div>
              </router-link>
              <div v-if="!data.hotPosts.length" class="gc-empty">暂无帖子</div>
            </div>
          </aside>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { onMounted, onBeforeUnmount, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { homeApi } from '@/api/modules'
import CoverImage from '@/components/CoverImage.vue'
import { formatScore, fromNow } from '@/utils/format'

const router = useRouter()
const loading = ref(true)

function onImageError(event) {
  event.target.style.display = 'none'
}
const data = reactive({
  banners: [],
  categories: [],
  hotGames: [],
  latestNews: [],
  hotGuides: [],
  hotPosts: [],
  sections: []
})

function openBanner(banner) {
  if (banner.linkType === 'GAME' && banner.linkId) {
    router.push(`/games/${banner.linkId}`)
  } else if (banner.linkType === 'NEWS' && banner.linkId) {
    router.push(`/news/${banner.linkId}`)
  } else if (banner.linkType === 'GUIDE' && banner.linkId) {
    router.push(`/guides/${banner.linkId}`)
  } else if (banner.linkType === 'POST' && banner.linkId) {
    router.push(`/forum/${banner.linkId}`)
  }
}

let revealObserver = null

function setupReveal() {
  if (typeof IntersectionObserver === 'undefined') {
    document.querySelectorAll('.reveal').forEach((el) => el.classList.add('is-visible'))
    return
  }
  revealObserver = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          entry.target.classList.add('is-visible')
          revealObserver.unobserve(entry.target)
        }
      })
    },
    { threshold: 0.12 }
  )
  // 数据加载后 .reveal 元素才渲染出来，因此在 nextTick 之后再观察
  requestAnimationFrame(() => {
    document.querySelectorAll('.reveal').forEach((el) => revealObserver.observe(el))
  })
}

onMounted(async () => {
  try {
    const result = await homeApi.get()
    Object.assign(data, result)
  } finally {
    loading.value = false
    setupReveal()
  }
})

onBeforeUnmount(() => {
  if (revealObserver) {
    revealObserver.disconnect()
    revealObserver = null
  }
})
</script>

<style scoped>
.hero {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 18px;
  padding-top: 24px;
}

.hero__carousel {
  border-radius: var(--gc-radius);
  overflow: hidden;
  border: 1px solid var(--gc-border);
}

.banner {
  position: relative;
  height: 100%;
  cursor: pointer;
  background: linear-gradient(135deg, #1a2340, #0b0f1a);
}

.banner img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.banner__mask {
  position: absolute;
  inset: 0;
  padding: 36px 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 12px;
  background: linear-gradient(90deg, rgba(8, 10, 18, 0.88) 0%, rgba(8, 10, 18, 0.45) 55%, transparent 100%);
}

.banner__mask .gc-chip {
  align-self: flex-start;
}

.banner__mask h2 {
  font-size: 30px;
  font-weight: 800;
  letter-spacing: 1px;
  max-width: 78%;
  line-height: 1.3;
  text-shadow: 0 2px 18px rgba(0, 0, 0, 0.45);
}

.banner__mask p {
  color: var(--gc-text-soft);
  font-size: 13px;
  max-width: 70%;
}

.hero__carousel :deep(.el-carousel__container) {
  height: clamp(170px, calc((100vw - 32px) / 2.2), 328px) !important;
}

.hero__side {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.hero__card {
  background: var(--gc-card);
  border: 1px solid var(--gc-border);
  border-radius: var(--gc-radius);
  padding: 18px;
}

.hero__card h3 {
  font-size: 15px;
  margin-bottom: 12px;
}

.hero__card--accent {
  background: linear-gradient(150deg, rgba(124, 92, 255, 0.25), rgba(53, 208, 224, 0.08));
  border-color: rgba(124, 92, 255, 0.35);
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
  justify-content: center;
}

.hero__card--accent p {
  font-size: 12px;
  line-height: 1.7;
}

.quick li + li {
  margin-top: 8px;
}

.quick a {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 13px;
  color: var(--gc-text-soft);
  padding: 6px 8px;
  border-radius: 8px;
}

.quick a:hover {
  background: rgba(124, 92, 255, 0.1);
  color: #fff;
}

.cates {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 20px;
}

.cate {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 7px 14px;
  border-radius: 999px;
  border: 1px solid var(--gc-border);
  background: #121828;
  font-size: 13px;
  color: var(--gc-text-soft);
}

.cate:hover {
  border-color: rgba(124, 92, 255, 0.5);
  color: #fff;
}

.cate__dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--gc-gradient);
}

.games {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(178px, 1fr));
  gap: 16px;
}

.game__body {
  padding: 12px 14px 14px;
}

/* 悬停时封面图轻微放大，增加质感 */
.game :deep(.cover img) {
  transition: transform 0.4s ease;
}

.game:hover :deep(.cover img) {
  transform: scale(1.06);
}

.game__body h3 {
  font-size: 14px;
  margin-bottom: 6px;
}

.game__body p {
  margin-top: 8px;
  font-size: 12px;
  line-height: 1.6;
  min-height: 38px;
}

.columns {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 24px;
}

.news-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.news {
  display: flex;
  gap: 16px;
  padding: 16px;
  align-items: center;
}

.news__body {
  flex: 1;
  min-width: 0;
}

.news__tags {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}

.news h3 {
  font-size: 16px;
  margin-bottom: 6px;
}

.news p {
  font-size: 13px;
  line-height: 1.6;
  margin-bottom: 10px;
}

.news__cover {
  width: 150px;
  flex-shrink: 0;
}

.guide-list,
.hot-posts {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 12px;
}

.guide {
  display: flex;
  gap: 10px;
  padding: 10px;
  border-radius: 10px;
}

.guide:hover,
.hot-post:hover {
  background: #182034;
}

.guide__rank {
  width: 22px;
  height: 22px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  color: var(--gc-text-dim);
  background: #101625;
  flex-shrink: 0;
}

.guide__rank.top {
  color: #fff;
  background: var(--gc-gradient);
}

.guide__thumb {
  width: 46px;
  flex: none;
  align-self: flex-start;
}

.guide__body {
  min-width: 0;
}

.guide__body h4 {
  font-size: 13px;
  font-weight: 500;
  margin-bottom: 4px;
}

.hot-post {
  padding: 10px;
  border-radius: 10px;
}

.hot-post h4 {
  font-size: 13px;
  font-weight: 500;
  margin-bottom: 4px;
}

@media (max-width: 1000px) {
  .hero,
  .columns {
    grid-template-columns: 1fr;
  }
  .hero__side {
    display: none;
  }
  .banner__mask {
    padding: 26px 28px;
  }
  .banner__mask h2 {
    font-size: 26px;
  }
}

@media (max-width: 600px) {
  .banner__mask {
    padding: 16px 18px;
    gap: 8px;
    background: linear-gradient(
      90deg,
      rgba(8, 10, 18, 0.92) 0%,
      rgba(8, 10, 18, 0.62) 72%,
      rgba(8, 10, 18, 0.4) 100%
    );
  }
  .banner__mask h2 {
    font-size: 20px;
    letter-spacing: 0;
    line-height: 1.35;
    max-width: 100%;
  }
  .banner__mask p {
    display: none;
  }
  .news {
    gap: 12px;
    padding: 12px;
  }
  .news__cover {
    width: 110px;
  }
  .news__tags {
    flex-wrap: wrap;
  }
  .news p {
    display: none;
  }
}
</style>
