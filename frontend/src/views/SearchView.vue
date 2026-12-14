<template>
  <div class="gc-page">
    <div class="gc-container">
      <div class="head">
        <h1>全站搜索</h1>
        <div class="searchbar">
          <el-input v-model="keyword" size="large" placeholder="输入游戏、资讯、攻略或帖子关键词" :prefix-icon="Search" clearable @keyup.enter="doSearch" />
          <el-button type="primary" size="large" @click="doSearch">搜索</el-button>
        </div>
        <p v-if="searched" class="gc-muted">
          关键词「{{ currentKeyword }}」共找到
          {{ counts }} 条结果
        </p>
      </div>

      <el-skeleton v-if="loading" :rows="8" animated />
      <template v-else-if="searched">
        <div v-if="!counts" class="gc-empty">没有找到相关内容，换个关键词试试</div>

        <template v-else>
          <section v-if="result.games?.length">
            <div class="gc-section-head">
              <h2>游戏（{{ result.games.length }}）</h2>
              <router-link to="/games" class="more">游戏库 →</router-link>
            </div>
            <div class="game-grid">
              <router-link v-for="item in result.games" :key="item.id" :to="`/games/${item.id}`" class="game gc-card gc-card--hover">
                <CoverImage :src="item.cover" :title="item.name" :height="110" :radius="0" />
                <div class="game__body">
                  <h3 class="gc-clamp-1">{{ item.name }}</h3>
                  <span class="gc-dim">{{ item.categoryName || '综合' }} · ★ {{ formatScore(item.ratingAvg) }}</span>
                </div>
              </router-link>
            </div>
          </section>

          <section v-if="result.news?.length">
            <div class="gc-section-head"><h2>资讯（{{ result.news.length }}）</h2></div>
            <ul class="rows gc-panel">
              <li v-for="item in result.news" :key="item.id">
                <router-link :to="`/news/${item.id}`">
                  <span class="gc-clamp-1">{{ item.title }}</span>
                  <span class="gc-dim">{{ formatDate(item.publishTime || item.createTime) }}</span>
                </router-link>
              </li>
            </ul>
          </section>

          <section v-if="result.guides?.length">
            <div class="gc-section-head"><h2>攻略（{{ result.guides.length }}）</h2></div>
            <ul class="rows gc-panel">
              <li v-for="item in result.guides" :key="item.id">
                <router-link :to="`/guides/${item.id}`">
                  <span class="gc-clamp-1">{{ item.title }}</span>
                  <span class="gc-dim">{{ item.gameName || '综合' }} · 赞 {{ item.likeCount }}</span>
                </router-link>
              </li>
            </ul>
          </section>

          <section v-if="result.posts?.length">
            <div class="gc-section-head"><h2>帖子（{{ result.posts.length }}）</h2></div>
            <ul class="rows gc-panel">
              <li v-for="item in result.posts" :key="item.id">
                <router-link :to="`/forum/${item.id}`">
                  <span class="gc-clamp-1">{{ item.title }}</span>
                  <span class="gc-dim">{{ item.sectionName }} · {{ item.commentCount }} 回复</span>
                </router-link>
              </li>
            </ul>
          </section>
        </template>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { searchApi } from '@/api/modules'
import CoverImage from '@/components/CoverImage.vue'
import { formatDate, formatScore } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const keyword = ref(String(route.query.keyword || ''))
const currentKeyword = ref('')
const result = reactive({ games: [], news: [], guides: [], posts: [] })
const loading = ref(false)
const searched = ref(false)

const counts = computed(() => {
  return (result.games?.length || 0) + (result.news?.length || 0) + (result.guides?.length || 0) + (result.posts?.length || 0)
})

async function run() {
  const word = String(route.query.keyword || '').trim()
  currentKeyword.value = word
  if (!word) {
    searched.value = false
    return
  }
  loading.value = true
  try {
    const data = await searchApi.search(word)
    result.games = data.games || []
    result.news = data.news || []
    result.guides = data.guides || []
    result.posts = data.posts || []
    searched.value = true
  } finally {
    loading.value = false
  }
}

function doSearch() {
  const word = keyword.value.trim()
  if (!word) return
  router.push({ name: 'search', query: { keyword: word } })
}

watch(() => route.query.keyword, (value) => {
  keyword.value = String(value || '')
  run()
})

onMounted(run)
</script>

<style scoped>
.head {
  margin-bottom: 24px;
}

.head h1 {
  font-size: 28px;
  margin-bottom: 16px;
}

.searchbar {
  display: flex;
  gap: 12px;
  max-width: 680px;
}

.head p {
  margin-top: 12px;
  font-size: 13px;
}

.game-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 16px;
}

.game__body {
  padding: 10px 14px 14px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.game__body h3 {
  font-size: 14px;
}

.game__body span {
  font-size: 12px;
}

.rows {
  display: flex;
  flex-direction: column;
  padding: 4px 18px;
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
  padding: 12px 0;
  font-size: 13px;
  color: var(--gc-text-soft);
}

.rows a:hover {
  color: #fff;
}
</style>
