<template>
  <div class="gc-page">
    <div class="gc-container">
      <div class="page-head">
        <div>
          <h1>玩家论坛</h1>
          <p class="gc-muted">按版块浏览玩家话题，发帖后经审核进入公开列表</p>
        </div>
        <el-button type="primary" @click="createPost">发布帖子</el-button>
      </div>

      <div class="layout">
        <section>
          <div class="sections">
            <button class="section" :class="{ active: !sectionId }" @click="selectSection(null)">全部版块</button>
            <button
              v-for="item in sections"
              :key="item.id"
              class="section"
              :class="{ active: sectionId === item.id }"
              @click="selectSection(item.id)"
            >
              {{ item.name }}
              <span class="gc-dim">{{ item.postCount || 0 }}</span>
            </button>
          </div>

          <div class="toolbar">
            <el-radio-group v-model="sort" size="small" @change="reload">
              <el-radio-button value="new">最新</el-radio-button>
              <el-radio-button value="hot">热门</el-radio-button>
            </el-radio-group>
            <el-input v-model="keyword" placeholder="搜索帖子" :prefix-icon="Search" clearable size="small" class="keyword" @keyup.enter="reload" @clear="reload" />
          </div>

          <el-skeleton v-if="loading" :rows="6" animated />
          <template v-else>
            <div v-if="!list.length" class="gc-empty">当前版块还没有帖子</div>
            <div v-else class="list gc-card">
              <router-link v-for="item in list" :key="item.id" :to="`/forum/${item.id}`" class="row">
                <div class="avatar" :style="avatarStyle(item.authorName)">
                  {{ (item.authorName || '玩').slice(0, 1) }}
                </div>
                <div class="row__body">
                  <div class="row__title">
                    <span v-if="item.isTop === 1" class="gc-chip gc-chip--cyan">置顶</span>
                    <span v-if="item.isEssence === 1" class="gc-chip">精华</span>
                    <span v-if="item.status !== 1" class="gc-chip gc-chip--gray">{{ statusMeta(item.status).label }}</span>
                    <h3 class="gc-clamp-1">{{ item.title }}</h3>
                  </div>
                  <p class="gc-clamp-2 gc-dim">{{ excerpt(item.content, 110) }}</p>
                  <div class="gc-meta">
                    <span>{{ item.authorName || '玩家' }}</span>
                    <span>{{ item.sectionName }}</span>
                    <span v-if="item.gameName">{{ item.gameName }}</span>
                    <span>{{ fromNow(item.createTime) }}</span>
                    <span>浏览 {{ item.viewCount }}</span>
                    <span>回复 {{ item.commentCount }}</span>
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
        </section>

        <aside class="side">
          <div class="gc-panel">
            <h3>版块导航</h3>
            <ul class="board-list">
              <li v-for="item in sections" :key="item.id">
                <button @click="selectSection(item.id)">
                  <span>{{ item.name }}</span>
                  <span class="gc-dim">{{ item.postCount || 0 }} 帖</span>
                </button>
                <p class="gc-dim">{{ item.description }}</p>
              </li>
            </ul>
          </div>
          <div class="gc-panel">
            <h3>社区规范</h3>
            <ul class="rules">
              <li>· 发帖与回复需遵守社区规范</li>
              <li>· 内容发布后进入管理员审核</li>
              <li>· 请勿发布广告与违规信息</li>
            </ul>
          </div>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { postApi } from '@/api/modules'
import { useUserStore } from '@/stores/user'
import { excerpt, fromNow, statusMeta } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const sections = ref([])
const list = ref([])
const loading = ref(true)
const page = ref(1)
const size = 10
const total = ref(0)
const sort = ref('new')
const sectionId = ref(route.query.sectionId ? Number(route.query.sectionId) : null)
const keyword = ref('')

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
    const result = await postApi.list({
      sort: sort.value,
      sectionId: sectionId.value || undefined,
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

function selectSection(id) {
  sectionId.value = id
  page.value = 1
  load()
}

function createPost() {
  if (!store.isLogin) {
    ElMessage.warning('请先登录')
    router.push({ name: 'login', query: { redirect: '/forum/new' } })
    return
  }
  router.push('/forum/new')
}

watch(
  () => route.query.sectionId,
  (value) => {
    const next = value ? Number(value) : null
    if (next !== sectionId.value) {
      sectionId.value = next
      reload()
    }
  }
)

onMounted(async () => {
  sections.value = await postApi.sections()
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

.layout {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 22px;
  align-items: start;
}

.sections {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 14px;
}

.section {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 7px 14px;
  border-radius: 999px;
  border: 1px solid var(--gc-border);
  background: #121828;
  color: var(--gc-text-soft);
  font-size: 13px;
  cursor: pointer;
}

.section.active,
.section:hover {
  color: #fff;
  border-color: rgba(124, 92, 255, 0.6);
  background: var(--gc-primary-soft);
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.keyword {
  width: 220px;
}

.list {
  display: flex;
  flex-direction: column;
}

.row {
  display: flex;
  gap: 14px;
  padding: 16px;
  border-bottom: 1px solid var(--gc-border);
}

.row:last-child {
  border-bottom: none;
}

.row:hover {
  background: #182034;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 600;
  flex-shrink: 0;
}

.row__body {
  flex: 1;
  min-width: 0;
}

.row__title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.row__title h3 {
  font-size: 15px;
  font-weight: 600;
}

.row p {
  font-size: 13px;
  line-height: 1.6;
  margin-bottom: 8px;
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

.board-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.board-list button {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: transparent;
  border: none;
  color: var(--gc-text-soft);
  font-size: 13px;
  padding: 0;
  cursor: pointer;
}

.board-list button:hover {
  color: #fff;
}

.board-list p {
  font-size: 11px;
  margin-top: 4px;
  line-height: 1.5;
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
