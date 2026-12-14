<template>
  <div class="gc-page">
    <div class="gc-container">
      <el-skeleton v-if="loading" :rows="10" animated />

      <div v-else-if="!post" class="gc-empty">
        帖子不存在或暂无权限查看
        <div style="margin-top: 16px"><el-button @click="$router.push('/forum')">返回论坛</el-button></div>
      </div>

      <template v-else>
        <div class="breadcrumb">
          <router-link to="/forum">论坛</router-link>
          <span>/</span>
          <router-link :to="{ name: 'forum', query: { sectionId: post.sectionId } }">{{ post.sectionName }}</router-link>
        </div>

        <el-alert
          v-if="post.status !== 1"
          :title="`当前状态：${statusMeta(post.status).label}`"
          :description="post.auditRemark || '内容尚未公开，仅作者与管理员可见'"
          :type="post.status === 2 ? 'error' : 'warning'"
          show-icon
          :closable="false"
          class="status-alert"
        />

        <div class="layout">
          <article class="article gc-panel">
            <div class="tags">
              <span v-if="post.isTop === 1" class="gc-chip gc-chip--cyan">置顶</span>
              <span v-if="post.isEssence === 1" class="gc-chip">精华</span>
              <span class="gc-chip gc-chip--gray">{{ post.sectionName }}</span>
              <span v-if="post.gameName" class="gc-chip gc-chip--gray">{{ post.gameName }}</span>
            </div>
            <h1>{{ post.title }}</h1>
            <div class="gc-meta article__meta">
              <span>楼主：{{ post.authorName || '玩家' }}</span>
              <span>{{ formatDateTime(post.createTime) }}</span>
              <span>浏览 {{ post.viewCount }}</span>
              <span>回复 {{ post.commentCount }}</span>
            </div>

            <div class="gc-content">
              <p v-for="(paragraph, index) in paragraphs(post.content)" :key="index">{{ paragraph }}</p>
            </div>

            <div class="actions">
              <el-button :type="liked ? 'primary' : 'default'" round :disabled="likeBusy" @click="toggleLike">
                <el-icon style="margin-right: 6px"><Pointer /></el-icon>{{ liked ? '已点赞' : '点赞' }} {{ post.likeCount }}
              </el-button>
              <el-button :type="favorited ? 'warning' : 'default'" round :disabled="favBusy" @click="toggleFavorite">
                <el-icon style="margin-right: 6px"><Star /></el-icon>{{ favorited ? '已收藏' : '收藏' }} {{ post.favoriteCount }}
              </el-button>
              <template v-if="canManage">
                <el-button round @click="$router.push(`/forum/${post.id}/edit`)">编辑</el-button>
                <el-button round type="danger" plain @click="remove">删除</el-button>
              </template>
            </div>

            <CommentSection v-if="post.status === 1" target-type="POST" :target-id="post.id" @changed="refresh" />
          </article>

          <aside class="side">
            <div class="gc-panel">
              <h3>同版块热帖</h3>
              <ul class="related">
                <li v-for="item in related" :key="item.id">
                  <router-link :to="`/forum/${item.id}`">
                    <span class="gc-clamp-2">{{ item.title }}</span>
                    <span class="gc-dim">{{ item.authorName }} · {{ item.commentCount }} 回复</span>
                  </router-link>
                </li>
              </ul>
              <div v-if="!related.length" class="gc-empty">暂无相关帖子</div>
            </div>
            <div class="gc-panel">
              <h3>发帖提示</h3>
              <ul class="rules">
                <li>· 标题清晰描述话题内容</li>
                <li>· 选择合适的版块与关联游戏</li>
                <li>· 发布后需要管理员审核</li>
              </ul>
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
import { interactionApi, postApi } from '@/api/modules'
import CommentSection from '@/components/CommentSection.vue'
import { useUserStore } from '@/stores/user'
import { formatDateTime, paragraphs, statusMeta } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const post = ref(null)
const related = ref([])
const loading = ref(true)
const liked = ref(false)
const favorited = ref(false)
const likeBusy = ref(false)
const favBusy = ref(false)

const canManage = computed(() => {
  if (!store.isLogin || !post.value) return false
  return store.isAdmin || post.value.authorId === store.user?.id
})

async function load() {
  loading.value = true
  try {
    post.value = await postApi.detail(route.params.id)
    const result = await postApi.list({ sectionId: post.value.sectionId, page: 1, size: 6 })
    related.value = result.records.filter((item) => item.id !== post.value.id).slice(0, 5)
    if (store.isLogin) {
      const status = await interactionApi.status('POST', post.value.id)
      liked.value = status.liked
      favorited.value = status.favorited
    }
  } catch {
    post.value = null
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
    const result = await interactionApi.toggleLike({ targetType: 'POST', targetId: post.value.id })
    liked.value = result.active
    post.value.likeCount = result.count
  } finally {
    likeBusy.value = false
  }
}

async function toggleFavorite() {
  if (!ensureLogin() || favBusy.value) return
  favBusy.value = true
  try {
    const result = await interactionApi.toggleFavorite({ targetType: 'POST', targetId: post.value.id })
    favorited.value = result.active
    post.value.favoriteCount = result.count
  } finally {
    favBusy.value = false
  }
}

async function refresh() {
  const fresh = await postApi.detail(post.value.id)
  post.value.commentCount = fresh.commentCount
}

async function remove() {
  try {
    await ElMessageBox.confirm('删除后不可恢复，确定删除这个帖子吗？', '删除确认', { type: 'warning' })
  } catch {
    return
  }
  await postApi.remove(post.value.id)
  ElMessage.success('已删除')
  router.push('/forum')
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
  font-size: 28px;
  line-height: 1.4;
  margin-bottom: 14px;
}

.article__meta {
  padding-bottom: 18px;
  border-bottom: 1px solid var(--gc-border);
  margin-bottom: 20px;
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

.rules {
  display: flex;
  flex-direction: column;
  gap: 8px;
  font-size: 12px;
  color: var(--gc-text-dim);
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
