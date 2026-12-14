<template>
  <div class="gc-page">
    <div class="gc-container">
      <div class="page-head">
        <div>
          <h1>游戏资讯</h1>
          <p class="gc-muted">行业动态、版本更新与赛事信息，由后台编辑发布维护</p>
        </div>
        <el-input v-model="keyword" placeholder="搜索资讯标题" :prefix-icon="Search" clearable class="head-search" @keyup.enter="search" @clear="search" />
      </div>

      <div class="filters">
        <button class="filter" :class="{ active: !categoryId }" @click="selectCategory(null)">全部</button>
        <button
          v-for="cate in categories"
          :key="cate.id"
          class="filter"
          :class="{ active: categoryId === cate.id }"
          @click="selectCategory(cate.id)"
        >
          {{ cate.name }}
        </button>
      </div>

      <div class="layout">
        <section>
          <el-skeleton v-if="loading" :rows="6" animated />
          <template v-else>
            <div v-if="!list.length" class="gc-empty">暂无符合条件的资讯</div>
            <div v-else class="list">
              <router-link v-for="item in list" :key="item.id" :to="`/news/${item.id}`" class="item gc-card gc-card--hover">
                <CoverImage :src="item.cover" :title="item.title" :height="118" :radius="10" class="item__cover" />
                <div class="item__body">
                  <div class="tags">
                    <span class="gc-chip">{{ item.categoryName || '资讯' }}</span>
                    <span v-if="item.isTop === 1" class="gc-chip gc-chip--cyan">置顶</span>
                    <span v-if="item.gameName" class="gc-chip gc-chip--gray">{{ item.gameName }}</span>
                  </div>
                  <h3>{{ item.title }}</h3>
                  <p class="gc-clamp-2 gc-muted">{{ item.summary }}</p>
                  <div class="gc-meta">
                    <span>{{ item.authorName || '星游社' }}</span>
                    <span>{{ formatDateTime(item.publishTime || item.createTime) }}</span>
                    <span>浏览 {{ item.viewCount }}</span>
                    <span>点赞 {{ item.likeCount }}</span>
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
        </section>

        <aside class="side">
          <div class="gc-panel">
            <h3>热门资讯</h3>
            <ul class="hot">
              <li v-for="(item, index) in hot" :key="item.id">
                <router-link :to="`/news/${item.id}`">
                  <span class="hot__rank" :class="{ top: index < 3 }">{{ index + 1 }}</span>
                  <span class="gc-clamp-2">{{ item.title }}</span>
                </router-link>
              </li>
            </ul>
          </div>
          <div class="gc-panel side__cta">
            <h3>发现更多</h3>
            <p class="gc-muted">想看玩家实战经验？前往攻略区浏览创作者内容。</p>
            <el-button plain @click="$router.push('/guides')">浏览攻略</el-button>
          </div>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { newsApi } from '@/api/modules'
import CoverImage from '@/components/CoverImage.vue'
import { formatDateTime } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const categories = ref([])
const list = ref([])
const hot = ref([])
const loading = ref(true)
const page = ref(1)
const size = 8
const total = ref(0)
const categoryId = ref(route.query.categoryId ? Number(route.query.categoryId) : null)
const keyword = ref(route.query.keyword || '')

async function load() {
  loading.value = true
  try {
    const result = await newsApi.list({
      categoryId: categoryId.value || undefined,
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

function selectCategory(id) {
  categoryId.value = id
  page.value = 1
  load()
}

function search() {
  page.value = 1
  load()
}

watch(
  () => route.query.categoryId,
  (value) => {
    const next = value ? Number(value) : null
    if (next !== categoryId.value) {
      categoryId.value = next
      page.value = 1
      load()
    }
  }
)

onMounted(async () => {
  const [cates, hotList] = await Promise.all([newsApi.categories(), newsApi.hot(6)])
  categories.value = cates
  hot.value = hotList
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

.head-search {
  width: 260px;
}

.filters {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 20px;
}

.filter {
  padding: 7px 16px;
  border-radius: 999px;
  border: 1px solid var(--gc-border);
  background: #121828;
  color: var(--gc-text-soft);
  font-size: 13px;
  cursor: pointer;
}

.filter.active,
.filter:hover {
  color: #fff;
  border-color: rgba(124, 92, 255, 0.6);
  background: var(--gc-primary-soft);
}

.layout {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 22px;
  align-items: start;
}

.list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.item {
  display: flex;
  gap: 18px;
  padding: 16px;
}

.item__cover {
  width: 190px;
  flex-shrink: 0;
}

.item__body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.item h3 {
  font-size: 17px;
  line-height: 1.5;
}

.item p {
  font-size: 13px;
  line-height: 1.7;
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

.hot {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.hot a {
  display: flex;
  gap: 10px;
  font-size: 13px;
  line-height: 1.6;
  color: var(--gc-text-soft);
}

.hot a:hover {
  color: #fff;
}

.hot__rank {
  width: 20px;
  height: 20px;
  border-radius: 6px;
  background: #101625;
  color: var(--gc-text-dim);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  flex-shrink: 0;
}

.hot__rank.top {
  background: var(--gc-gradient);
  color: #fff;
}

.side__cta {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.side__cta p {
  font-size: 12px;
  line-height: 1.7;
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
  .item {
    padding: 12px;
    gap: 12px;
  }
  .item__cover {
    width: 150px;
  }
}
</style>
