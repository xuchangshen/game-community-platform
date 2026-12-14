<template>
  <div class="gc-page">
    <div class="gc-container">
      <el-skeleton v-if="loading" :rows="10" animated />
      <div v-else-if="!game" class="gc-empty">游戏不存在或已下架</div>
      <template v-else>
        <div class="hero gc-panel">
          <CoverImage :src="game.cover || game.banner" :title="game.name" aspect="3 / 4" :radius="12" class="hero__cover" />
          <div class="hero__info">
            <div class="tags">
              <span class="gc-chip">{{ game.categoryName || '综合' }}</span>
              <span v-if="game.status !== 1" class="gc-chip gc-chip--gray">已下架</span>
            </div>
            <h1>{{ game.name }}</h1>
            <p class="gc-muted desc">{{ game.description || '暂无简介' }}</p>
            <ul class="facts">
              <li><span>开发商</span><strong>{{ game.developer || '-' }}</strong></li>
              <li><span>发行商</span><strong>{{ game.publisher || '-' }}</strong></li>
              <li><span>平台</span><strong>{{ game.platform || '-' }}</strong></li>
              <li><span>发售日期</span><strong>{{ formatDate(game.releaseDate) }}</strong></li>
            </ul>
            <div class="score-row">
              <div class="score">
                <strong>{{ formatScore(game.ratingAvg) }}</strong>
                <span class="gc-dim">/ 10</span>
              </div>
              <div class="score__meta">
                <el-rate :model-value="Number(game.ratingAvg) / 2" disabled allow-half />
                <span class="gc-dim">{{ game.ratingCount || 0 }} 人评分 · 浏览 {{ game.viewCount }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="rate gc-panel">
          <div>
            <h3>为这款游戏打分</h3>
            <p class="gc-dim">评分将影响游戏榜单排序，可随时修改</p>
          </div>
          <div class="rate__form">
            <el-rate v-model="myScore" :max="10" show-score score-template="{value} 分" />
            <el-input v-model="rateContent" placeholder="写一句评价（选填）" maxlength="500" class="rate__input" />
            <el-button type="primary" :loading="rating" @click="submitRate">提交评分</el-button>
          </div>
        </div>

        <el-tabs v-model="tab" class="tabs gc-panel">
          <el-tab-pane label="相关资讯" name="news">
            <div v-if="!news.length" class="gc-empty">暂无相关资讯</div>
            <ul v-else class="rows">
              <li v-for="item in news" :key="item.id">
                <router-link :to="`/news/${item.id}`">
                  <span class="gc-clamp-1">{{ item.title }}</span>
                  <span class="gc-dim">{{ fromNow(item.publishTime || item.createTime) }}</span>
                </router-link>
              </li>
            </ul>
          </el-tab-pane>
          <el-tab-pane label="相关攻略" name="guides">
            <div v-if="!guides.length" class="gc-empty">暂无相关攻略</div>
            <ul v-else class="rows">
              <li v-for="item in guides" :key="item.id">
                <router-link :to="`/guides/${item.id}`">
                  <span class="gc-clamp-1">{{ item.title }}</span>
                  <span class="gc-dim">赞 {{ item.likeCount }} · 评论 {{ item.commentCount }}</span>
                </router-link>
              </li>
            </ul>
          </el-tab-pane>
          <el-tab-pane label="玩家帖子" name="posts">
            <div v-if="!posts.length" class="gc-empty">暂无相关帖子</div>
            <ul v-else class="rows">
              <li v-for="item in posts" :key="item.id">
                <router-link :to="`/forum/${item.id}`">
                  <span class="gc-clamp-1">{{ item.title }}</span>
                  <span class="gc-dim">{{ item.authorName }} · {{ item.commentCount }} 回复</span>
                </router-link>
              </li>
            </ul>
          </el-tab-pane>
          <el-tab-pane label="玩家评分" name="ratings">
            <div v-if="!ratings.length" class="gc-empty">还没有玩家评分</div>
            <ul v-else class="ratings">
              <li v-for="item in ratings" :key="item.id">
                <div class="avatar" :style="avatarStyle(item.userNickname)">
                  {{ (item.userNickname || '玩').slice(0, 1) }}
                </div>
                <div class="ratings__body">
                  <div class="ratings__head">
                    <span class="nickname">{{ item.userNickname || '玩家' }}</span>
                    <el-rate :model-value="item.score / 2" disabled allow-half size="small" />
                    <span class="score-text">{{ item.score }} 分</span>
                    <span class="gc-dim">{{ fromNow(item.createTime) }}</span>
                  </div>
                  <p v-if="item.content" class="ratings__text">{{ item.content }}</p>
                </div>
              </li>
            </ul>
          </el-tab-pane>
        </el-tabs>
      </template>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { gameApi, guideApi, newsApi, postApi } from '@/api/modules'
import CoverImage from '@/components/CoverImage.vue'
import { useUserStore } from '@/stores/user'
import { formatDate, formatScore, fromNow } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const game = ref(null)
const news = ref([])
const guides = ref([])
const posts = ref([])
const ratings = ref([])
const loading = ref(true)
const tab = ref('news')
const myScore = ref(0)
const rateContent = ref('')
const rating = ref(false)

function avatarStyle(name) {
  let hash = 0
  for (let i = 0; i < (name || '玩家').length; i += 1) {
    hash = (hash * 31 + name.charCodeAt(i)) % 360
  }
  return { background: `linear-gradient(135deg, hsl(${hash}, 60%, 45%), hsl(${(hash + 50) % 360}, 65%, 30%))` }
}

async function load() {
  loading.value = true
  try {
    game.value = await gameApi.detail(route.params.id)
    const [newsResult, guideResult, postResult, ratingResult] = await Promise.all([
      newsApi.list({ gameId: game.value.id, page: 1, size: 8 }),
      guideApi.list({ gameId: game.value.id, page: 1, size: 8 }),
      postApi.list({ gameId: game.value.id, page: 1, size: 8 }),
      gameApi.ratings(game.value.id, { page: 1, size: 20 })
    ])
    news.value = newsResult.records
    guides.value = guideResult.records
    posts.value = postResult.records
    ratings.value = ratingResult.records
    myScore.value = game.value.myScore || 0
  } catch {
    game.value = null
  } finally {
    loading.value = false
  }
}

async function submitRate() {
  if (!store.isLogin) {
    ElMessage.warning('请先登录')
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
  if (!myScore.value) {
    ElMessage.warning('请选择评分')
    return
  }
  rating.value = true
  try {
    await gameApi.rate(game.value.id, { score: myScore.value, content: rateContent.value.trim() })
    ElMessage.success('评分成功')
    const result = await gameApi.ratings(game.value.id, { page: 1, size: 20 })
    ratings.value = result.records
    game.value = await gameApi.detail(game.value.id)
  } finally {
    rating.value = false
  }
}

watch(() => route.params.id, load)
onMounted(load)
</script>

<style scoped>
.hero {
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: 26px;
  padding: 22px;
  margin-top: 24px;
}

.hero__cover {
  align-self: start;
}

.hero__info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.tags {
  display: flex;
  gap: 8px;
}

.hero__info h1 {
  font-size: 30px;
}

.desc {
  font-size: 13px;
  line-height: 1.8;
}

.facts {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px 18px;
  font-size: 13px;
}

.facts li {
  display: flex;
  gap: 10px;
}

.facts span {
  color: var(--gc-text-dim);
  min-width: 60px;
}

.score-row {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-top: auto;
  padding-top: 8px;
}

.score strong {
  font-size: 34px;
  color: #ffca62;
}

.score__meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 12px;
}

.rate {
  margin-top: 18px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  flex-wrap: wrap;
}

.rate h3 {
  font-size: 15px;
  margin-bottom: 6px;
}

.rate p {
  font-size: 12px;
}

.rate__form {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
}

.rate__input {
  width: 260px;
}

.tabs {
  margin-top: 18px;
  padding: 8px 20px 18px;
}

.rows {
  display: flex;
  flex-direction: column;
}

.rows li {
  border-bottom: 1px solid var(--gc-border);
}

.rows li:last-child {
  border-bottom: none;
}

.rows a {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 12px 4px;
  font-size: 13px;
  color: var(--gc-text-soft);
}

.rows a:hover {
  color: #fff;
}

.ratings {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding-top: 6px;
}

.ratings li {
  display: flex;
  gap: 12px;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 600;
  flex-shrink: 0;
}

.ratings__head {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: var(--gc-text-dim);
  flex-wrap: wrap;
}

.nickname {
  color: #c9d3ea;
  font-size: 13px;
  font-weight: 600;
}

.score-text {
  color: #ffca62;
}

.ratings__text {
  margin-top: 4px;
  font-size: 13px;
  color: #cfd6e6;
  line-height: 1.7;
}

@media (max-width: 900px) {
  .hero {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
  .hero {
    padding: 16px;
    gap: 16px;
    min-width: 0;
  }
  .hero__info h1 {
    font-size: 22px;
  }
  .facts {
    grid-template-columns: 1fr;
  }
  .rate {
    padding: 16px;
    gap: 16px;
  }
  .rate__form {
    width: 100%;
    gap: 10px;
  }
  .rate__input {
    width: 100%;
  }
  .rate__form :deep(.el-rate) {
    --el-rate-icon-size: 16px;
  }
  .rate__form :deep(.el-rate__text) {
    white-space: nowrap;
  }
  .tabs {
    padding: 4px 12px 14px;
    min-width: 0;
  }
  .tabs :deep(.el-tabs__nav-wrap) {
    padding: 0;
  }
  .tabs :deep(.el-tabs__nav-scroll) {
    overflow-x: auto;
    -webkit-overflow-scrolling: touch;
    scrollbar-width: none;
  }
  .tabs :deep(.el-tabs__nav-scroll)::-webkit-scrollbar {
    display: none;
  }
  .tabs :deep(.el-tabs__nav-prev),
  .tabs :deep(.el-tabs__nav-next) {
    display: none;
  }
  .tabs :deep(.el-tabs__item) {
    padding: 0 12px;
    font-size: 13px;
  }
  .rows a {
    gap: 10px;
  }
  .rows a span:first-child {
    min-width: 0;
  }
  .rows a .gc-dim {
    flex-shrink: 0;
    white-space: nowrap;
  }
}

@media (max-width: 360px) {
  .tabs :deep(.el-tabs__item) {
    padding: 0 5px;
    font-size: 12px;
  }
}
</style>
