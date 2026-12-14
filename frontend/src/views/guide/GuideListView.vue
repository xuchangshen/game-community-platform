<template>
  <div class="gc-page">
    <div class="gc-container">
      <div class="page-head">
        <div>
          <h1>游戏攻略</h1>
          <p class="gc-muted">来自玩家的实战经验与通关思路，发布后经审核公开展示</p>
        </div>
        <el-button type="primary" @click="createGuide">发布攻略</el-button>
      </div>

      <div class="toolbar gc-panel">
        <el-radio-group v-model="sort" @change="reload">
          <el-radio-button value="new">最新发布</el-radio-button>
          <el-radio-button value="hot">热门优先</el-radio-button>
        </el-radio-group>
        <el-select v-model="gameId" placeholder="全部游戏" clearable filterable class="game-select" @change="reload">
          <el-option v-for="game in games" :key="game.id" :label="game.name" :value="game.id" />
        </el-select>
        <el-input v-model="keyword" placeholder="搜索攻略标题或内容" :prefix-icon="Search" clearable class="keyword" @keyup.enter="reload" @clear="reload" />
      </div>

      <el-skeleton v-if="loading" :rows="8" animated />
      <template v-else>
        <div v-if="!list.length" class="gc-empty">暂无符合条件的攻略</div>
        <div v-else class="grid">
          <router-link v-for="item in list" :key="item.id" :to="`/guides/${item.id}`" class="card gc-card gc-card--hover">
            <CoverImage :src="item.cover" :title="item.title" aspect="3 / 2" :radius="0" />
            <div class="card__body">
              <div class="tags">
                <span class="gc-chip">{{ item.gameName || '综合' }}</span>
                <span v-if="item.status !== 1" class="gc-chip gc-chip--gray">{{ statusMeta(item.status).label }}</span>
              </div>
              <h3 class="gc-clamp-2">{{ item.title }}</h3>
              <p class="gc-clamp-2 gc-dim">{{ item.summary || excerpt(item.content, 60) }}</p>
              <div class="card__foot">
                <span class="author">{{ item.authorName || '玩家' }}</span>
                <span class="gc-dim">{{ fromNow(item.createTime) }}</span>
              </div>
              <div class="gc-meta">
                <span>浏览 {{ item.viewCount }}</span>
                <span>赞 {{ item.likeCount }}</span>
                <span>评论 {{ item.commentCount }}</span>
              </div>
            </div>
          </router-link>
        </div>
        <div class="gc-pagination">
          <el-pagination
            v-model:current-page="page"
            :page-size="size"
            :total="total"
            layout="prev, pager, next"
            background
            @current-change="load"
          />
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { gameApi, guideApi } from '@/api/modules'
import CoverImage from '@/components/CoverImage.vue'
import { useUserStore } from '@/stores/user'
import { excerpt, fromNow, statusMeta } from '@/utils/format'

const router = useRouter()
const store = useUserStore()
const games = ref([])
const list = ref([])
const loading = ref(true)
const page = ref(1)
const size = 9
const total = ref(0)
const sort = ref('new')
const gameId = ref(null)
const keyword = ref('')

async function load() {
  loading.value = true
  try {
    const result = await guideApi.list({
      sort: sort.value,
      gameId: gameId.value || undefined,
      keyword: keyword.value.trim() || undefined,
      page: page.value,
      size
    })
    list.value = result.records
    total.value = result.total
  } finally {
    loading.value = false
  }
}

function reload() {
  page.value = 1
  load()
}

function createGuide() {
  if (!store.isLogin) {
    ElMessage.warning('请先登录')
    router.push({ name: 'login', query: { redirect: '/guides/new' } })
    return
  }
  router.push('/guides/new')
}

onMounted(async () => {
  const result = await gameApi.list({ page: 1, size: 100 })
  games.value = result.records
  await load()
})
</script>

<style scoped>
.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 22px;
}

.page-head h1 {
  font-size: 28px;
  margin-bottom: 8px;
}

.page-head p {
  font-size: 13px;
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.game-select {
  width: 180px;
}

.keyword {
  width: 240px;
  margin-left: auto;
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 18px;
}

.card__body {
  padding: 14px 16px 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.tags {
  display: flex;
  gap: 8px;
}

.card h3 {
  font-size: 15px;
  line-height: 1.55;
  min-height: 46px;
}

.card p {
  font-size: 12px;
  line-height: 1.6;
}

.card__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  padding-top: 6px;
  border-top: 1px dashed var(--gc-border);
}

.author {
  color: #b7a6ff;
}
</style>
