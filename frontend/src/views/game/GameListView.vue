<template>
  <div class="gc-page">
    <div class="gc-container">
      <div class="page-head">
        <div>
          <h1>游戏库</h1>
          <p class="gc-muted">浏览游戏资料、评分与相关资讯攻略</p>
        </div>
        <el-input v-model="keyword" placeholder="搜索游戏名称" :prefix-icon="Search" clearable class="head-search" @keyup.enter="reload" @clear="reload" />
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

      <div class="sortbar">
        <el-radio-group v-model="sort" size="small" @change="reload">
          <el-radio-button value="hot">热度</el-radio-button>
          <el-radio-button value="rating">评分</el-radio-button>
          <el-radio-button value="new">最新</el-radio-button>
        </el-radio-group>
        <span class="gc-dim">共 {{ total }} 款游戏</span>
      </div>

      <el-skeleton v-if="loading" :rows="8" animated />
      <template v-else>
        <div v-if="!list.length" class="gc-empty">暂无符合条件的游戏</div>
        <div v-else class="grid">
          <router-link v-for="game in list" :key="game.id" :to="`/games/${game.id}`" class="card gc-card gc-card--hover">
            <CoverImage :src="game.cover" :title="game.name" aspect="3 / 4" :radius="0" />
            <div class="card__body">
              <h3 class="gc-clamp-1">{{ game.name }}</h3>
              <div class="gc-meta">
                <span>{{ game.categoryName || '综合' }}</span>
                <span v-if="game.releaseDate">{{ formatDate(game.releaseDate) }}</span>
              </div>
              <p class="gc-clamp-2 gc-dim">{{ game.description || '暂无简介' }}</p>
              <div class="card__foot">
                <span class="score">★ {{ formatScore(game.ratingAvg) }}</span>
                <span class="gc-dim">{{ game.ratingCount || 0 }} 人评分</span>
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
import { useRoute } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { gameApi } from '@/api/modules'
import CoverImage from '@/components/CoverImage.vue'
import { formatDate, formatScore } from '@/utils/format'

const route = useRoute()
const categories = ref([])
const list = ref([])
const loading = ref(true)
const page = ref(1)
const size = 12
const total = ref(0)
const sort = ref('hot')
const keyword = ref('')
const categoryId = ref(route.query.categoryId ? Number(route.query.categoryId) : null)

async function load() {
  loading.value = true
  try {
    const result = await gameApi.list({
      sort: sort.value,
      keyword: keyword.value.trim() || undefined,
      categoryId: categoryId.value || undefined,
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

function selectCategory(id) {
  categoryId.value = id
  reload()
}

onMounted(async () => {
  categories.value = await gameApi.categories()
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
  width: 240px;
}

.filters {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 14px;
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

.sortbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
  font-size: 12px;
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 18px;
}

.card__body {
  padding: 13px 15px 15px;
  display: flex;
  flex-direction: column;
  gap: 7px;
}

.card h3 {
  font-size: 15px;
}

.card p {
  font-size: 12px;
  line-height: 1.6;
  min-height: 38px;
}

.card__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  padding-top: 8px;
  border-top: 1px dashed var(--gc-border);
}

.score {
  color: #ffca62;
  font-weight: 600;
}
</style>
