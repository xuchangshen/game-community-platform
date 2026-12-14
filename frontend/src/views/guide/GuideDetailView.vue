<template>
  <div class="gc-page">
    <div class="gc-container">
      <el-skeleton v-if="loading" :rows="10" animated />

      <div v-else-if="!guide" class="gc-empty">
        攻略不存在或暂无权限查看
        <div style="margin-top: 16px"><el-button @click="$router.push('/guides')">返回攻略列表</el-button></div>
      </div>

      <template v-else>
        <div class="breadcrumb">
          <router-link to="/guides">攻略</router-link>
          <span>/</span>
          <span>{{ guide.gameName || '综合' }}</span>
        </div>

        <el-alert
          v-if="guide.status !== 1"
          :title="`当前状态：${statusMeta(guide.status).label}`"
          :description="guide.auditRemark || '内容尚未公开，仅作者与管理员可见'"
          :type="guide.status === 2 ? 'error' : 'warning'"
          show-icon
          :closable="false"
          class="status-alert"
        />

        <div class="layout">
          <article class="article gc-panel">
            <div class="tags">
              <span class="gc-chip">{{ guide.gameName || '综合' }}</span>
              <span v-if="guide.status === 1" class="gc-chip gc-chip--cyan">已发布</span>
              <span v-else class="gc-chip gc-chip--gray">{{ statusMeta(guide.status).label }}</span>
            </div>
            <h1>{{ guide.title }}</h1>
            <div class="gc-meta article__meta">
              <span>作者：{{ guide.authorName || '玩家' }}</span>
              <span>{{ formatDateTime(guide.createTime) }}</span>
              <span>浏览 {{ guide.viewCount }}</span>
              <span>点赞 {{ guide.likeCount }}</span>
              <span>收藏 {{ guide.favoriteCount }}</span>
            </div>

            <p v-if="guide.summary" class="article__summary">{{ guide.summary }}</p>

            <div v-if="guide.cover" class="article__cover">
              <img :src="guide.cover" :alt="guide.title" @error="onCoverError" />
            </div>

            <div class="gc-content">
              <p v-for="(paragraph, index) in paragraphs(guide.content)" :key="index">{{ paragraph }}</p>
            </div>

            <div class="actions">
              <el-button :type="liked ? 'primary' : 'default'" round :disabled="likeBusy" @click="toggleLike">
                <el-icon ref="likeIconRef" :class="{ 'gc-pop': likePop }" style="margin-right: 6px"><Pointer /></el-icon>{{ liked ? '已点赞' : '点赞' }} {{ guide.likeCount }}
              </el-button>
              <el-button :type="favorited ? 'warning' : 'default'" round :disabled="favBusy" @click="toggleFavorite">
                <el-icon ref="favIconRef" :class="{ 'gc-pop': favPop }" style="margin-right: 6px"><Star /></el-icon>{{ favorited ? '已收藏' : '收藏' }} {{ guide.favoriteCount }}
              </el-button>
              <template v-if="canManage">
                <el-button round @click="$router.push(`/guides/${guide.id}/edit`)">编辑</el-button>
                <el-button round type="danger" plain @click="remove">删除</el-button>
              </template>
            </div>

            <CommentSection v-if="guide.status === 1" target-type="GUIDE" :target-id="guide.id" @changed="refresh" />
          </article>

          <aside class="side">
            <div class="gc-panel">
              <h3>同游戏攻略</h3>
              <ul class="related">
                <li v-for="item in related" :key="item.id">
                  <router-link :to="`/guides/${item.id}`">
                    <span class="gc-clamp-2">{{ item.title }}</span>
                    <span class="gc-dim">赞 {{ item.likeCount }} · 评论 {{ item.commentCount }}</span>
                  </router-link>
                </li>
              </ul>
              <div v-if="!related.length" class="gc-empty">暂无相关攻略</div>
            </div>
            <div class="gc-panel">
              <h3>关联游戏</h3>
              <div v-if="guide.gameId" class="game-link">
                <span>{{ guide.gameName }}</span>
                <el-button size="small" plain @click="$router.push(`/games/${guide.gameId}`)">游戏专区</el-button>
              </div>
              <p v-else class="gc-dim">未关联游戏</p>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { Pointer, Star } from '@element-plus/icons-vue'
import { guideApi, interactionApi } from '@/api/modules'
import CommentSection from '@/components/CommentSection.vue'
import { useUserStore } from '@/stores/user'
import { formatDateTime, paragraphs, statusMeta } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const guide = ref(null)
const related = ref([])
const loading = ref(true)
const liked = ref(false)
const favorited = ref(false)
const likeBusy = ref(false)
const favBusy = ref(false)
const likePop = ref(false)
const favPop = ref(false)

function triggerPop(refFlag) {
  refFlag.value = false
  // 强制重排，确保连点时动画能重新触发
  requestAnimationFrame(() => {
    refFlag.value = true
    setTimeout(() => {
      refFlag.value = false
    }, 480)
  })
}

function onCoverError(event) {
  event.target.style.display = 'none'
}

const canManage = computed(() => {
  if (!store.isLogin || !guide.value) return false
  return store.isAdmin || guide.value.authorId === store.user?.id
})

async function load() {
  loading.value = true
  try {
    guide.value = await guideApi.detail(route.params.id)
    const result = await guideApi.list({ gameId: guide.value.gameId, page: 1, size: 6 })
    related.value = result.records.filter((item) => item.id !== guide.value.id).slice(0, 5)
    if (store.isLogin) {
      const status = await interactionApi.status('GUIDE', guide.value.id)
      liked.value = status.liked
      favorited.value = status.favorited
    }
  } catch {
    guide.value = null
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
    const result = await interactionApi.toggleLike({ targetType: 'GUIDE', targetId: guide.value.id })
    liked.value = result.active
    guide.value.likeCount = result.count
    triggerPop(likePop)
  } finally {
    likeBusy.value = false
  }
}

async function toggleFavorite() {
  if (!ensureLogin() || favBusy.value) return
  favBusy.value = true
  try {
    const result = await interactionApi.toggleFavorite({ targetType: 'GUIDE', targetId: guide.value.id })
    favorited.value = result.active
    guide.value.favoriteCount = result.count
    triggerPop(favPop)
  } finally {
    favBusy.value = false
  }
}

async function refresh() {
  const fresh = await guideApi.detail(guide.value.id)
  guide.value.commentCount = fresh.commentCount
}

async function remove() {
  try {
    await ElMessageBox.confirm('删除后不可恢复，确定删除这篇攻略吗？', '删除确认', { type: 'warning' })
  } catch {
    return
  }
  await guideApi.remove(guide.value.id)
  ElMessage.success('已删除')
  router.push('/guides')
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

.status-alert {
  margin-bottom: 16px;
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
  margin: 20px 0 6px;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid var(--gc-border);
}

.article__cover img {
  display: block;
  width: 100%;
  aspect-ratio: 16 / 9;
  object-fit: cover;
}

.article__summary {
  padding: 14px 16px;
  background: rgba(124, 92, 255, 0.08);
  border-left: 3px solid var(--gc-primary);
  border-radius: 8px;
  color: #c6cde0;
  font-size: 14px;
  line-height: 1.8;
  margin: 20px 0;
}

.actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  padding: 24px 0 4px;
  flex-wrap: wrap;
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
</style>
