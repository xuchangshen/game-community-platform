<template>
  <div class="gc-page">
    <div class="gc-container">
      <el-skeleton v-if="loading" :rows="10" animated />

      <div v-else-if="!article" class="gc-empty">
        资讯不存在或已下架
        <div style="margin-top: 16px"><el-button @click="$router.push('/news')">返回资讯列表</el-button></div>
      </div>

      <template v-else>
        <div class="breadcrumb">
          <router-link to="/news">资讯</router-link>
          <span>/</span>
          <span>{{ article.categoryName || '综合' }}</span>
        </div>

        <div class="layout">
          <article class="article gc-panel">
            <div class="tags">
              <span class="gc-chip">{{ article.categoryName || '资讯' }}</span>
              <span v-if="article.isTop === 1" class="gc-chip gc-chip--cyan">置顶</span>
              <span v-if="article.gameName" class="gc-chip gc-chip--gray">{{ article.gameName }}</span>
            </div>
            <h1>{{ article.title }}</h1>
            <div class="gc-meta article__meta">
              <span>作者：{{ article.authorName || '星游社' }}</span>
              <span>{{ formatDateTime(article.publishTime || article.createTime) }}</span>
              <span>浏览 {{ article.viewCount }}</span>
              <span>点赞 {{ article.likeCount }}</span>
              <span>收藏 {{ article.favoriteCount }}</span>
            </div>

            <CoverImage :src="article.cover" :title="article.title" :height="260" :radius="12" class="article__cover" />

            <p class="article__summary">{{ article.summary }}</p>

            <div class="gc-content">
              <p v-for="(paragraph, index) in paragraphs(article.content)" :key="index">{{ paragraph }}</p>
            </div>

            <div class="actions">
              <el-button :type="liked ? 'primary' : 'default'" round :disabled="likeBusy" @click="toggleLike">
                <el-icon style="margin-right: 6px"><Pointer /></el-icon>{{ liked ? '已点赞' : '点赞' }} {{ likeCount }}
              </el-button>
              <el-button :type="favorited ? 'warning' : 'default'" round :disabled="favBusy" @click="toggleFavorite">
                <el-icon style="margin-right: 6px"><Star /></el-icon>{{ favorited ? '已收藏' : '收藏' }} {{ favoriteCount }}
              </el-button>
            </div>

            <CommentSection target-type="NEWS" :target-id="article.id" @changed="refreshCounts" />
          </article>

          <aside class="side">
            <div class="gc-panel">
              <h3>同类推荐</h3>
              <ul class="related">
                <li v-for="item in related" :key="item.id">
                  <router-link :to="`/news/${item.id}`">
                    <span class="gc-clamp-2">{{ item.title }}</span>
                    <span class="gc-dim">{{ fromNow(item.publishTime || item.createTime) }}</span>
                  </router-link>
                </li>
              </ul>
              <div v-if="!related.length" class="gc-empty">暂无推荐</div>
            </div>
            <div class="gc-panel">
              <h3>相关游戏</h3>
              <div v-if="article.gameId" class="game-link">
                <span>{{ article.gameName }}</span>
                <el-button size="small" plain @click="$router.push(`/games/${article.gameId}`)">进入游戏专区</el-button>
              </div>
              <p v-else class="gc-dim">该资讯未关联具体游戏</p>
            </div>
          </aside>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Pointer, Star } from '@element-plus/icons-vue'
import { newsApi, interactionApi } from '@/api/modules'
import CommentSection from '@/components/CommentSection.vue'
import CoverImage from '@/components/CoverImage.vue'
import { useUserStore } from '@/stores/user'
import { formatDateTime, fromNow, paragraphs } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const article = ref(null)
const related = ref([])
const loading = ref(true)
const liked = ref(false)
const favorited = ref(false)
const likeBusy = ref(false)
const favBusy = ref(false)

const likeCount = computed(() => article.value?.likeCount ?? 0)
const favoriteCount = computed(() => article.value?.favoriteCount ?? 0)

async function load() {
  loading.value = true
  try {
    article.value = await newsApi.detail(route.params.id)
    const result = await newsApi.list({ categoryId: article.value.categoryId, page: 1, size: 6 })
    related.value = result.records.filter((item) => item.id !== article.value.id).slice(0, 5)
    if (store.isLogin) {
      const status = await interactionApi.status('NEWS', article.value.id)
      liked.value = status.liked
      favorited.value = status.favorited
    }
  } catch {
    article.value = null
  } finally {
    loading.value = false
  }
}

function ensureLogin() {
  if (!store.isLogin) {
    ElMessage.warning('请先登录')
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return false
  }
  return true
}

async function toggleLike() {
  if (!ensureLogin() || likeBusy.value) return
  likeBusy.value = true
  try {
    const result = await interactionApi.toggleLike({ targetType: 'NEWS', targetId: article.value.id })
    liked.value = result.active
    article.value.likeCount = result.count
  } finally {
    likeBusy.value = false
  }
}

async function toggleFavorite() {
  if (!ensureLogin() || favBusy.value) return
  favBusy.value = true
  try {
    const result = await interactionApi.toggleFavorite({ targetType: 'NEWS', targetId: article.value.id })
    favorited.value = result.active
    article.value.favoriteCount = result.count
  } finally {
    favBusy.value = false
  }
}

async function refreshCounts() {
  const fresh = await newsApi.detail(article.value.id)
  article.value.commentCount = fresh.commentCount
}

watch(() => route.params.id, load)
onMounted(load)
</script>

<style scoped>
.breadcrumb {
  display: flex;
  gap: 8px;
  font-size: 13px;
  color: var(--gc-text-dim);
  margin-bottom: 16px;
}

.breadcrumb a:hover {
  color: var(--gc-primary);
}

.layout {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 22px;
  align-items: start;
}

.article {
  padding: 30px 34px;
}

.tags {
  display: flex;
  gap: 8px;
  margin-bottom: 14px;
}

.article h1 {
  font-size: 30px;
  line-height: 1.4;
  margin-bottom: 14px;
}

.article__meta {
  padding-bottom: 18px;
  border-bottom: 1px solid var(--gc-border);
}

.article__cover {
  margin: 20px 0;
}

.article__summary {
  padding: 14px 16px;
  background: rgba(124, 92, 255, 0.08);
  border-left: 3px solid var(--gc-primary);
  border-radius: 8px;
  color: #c6cde0;
  font-size: 14px;
  line-height: 1.8;
  margin-bottom: 20px;
}

.actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  padding: 24px 0 4px;
}

.side {
  display: flex;
  flex-direction: column;
  gap: 16px;
  position: sticky;
  top: 86px;
}

.side h3 {
  font-size: 15px;
  margin-bottom: 12px;
}

.related {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.related a {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 13px;
  line-height: 1.6;
  color: var(--gc-text-soft);
}

.related a:hover {
  color: #fff;
}

.game-link {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  font-size: 13px;
}

@media (max-width: 960px) {
  .layout {
    grid-template-columns: 1fr;
  }
  .side {
    position: static;
  }
}

@media (max-width: 600px) {
  .layout,
  .article {
    min-width: 0;
  }
  .article {
    padding: 20px 18px;
  }
  .article h1 {
    font-size: 22px;
  }
  .article__meta {
    gap: 8px 12px;
  }
  .actions {
    flex-wrap: wrap;
    gap: 8px;
    padding: 20px 0 4px;
  }
  .actions :deep(.el-button) {
    margin-left: 0;
  }
}
</style>
