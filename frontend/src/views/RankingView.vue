<template>
  <div class="gc-page">
    <div class="gc-container">
      <div class="head">
        <div>
          <h1>热门榜单</h1>
          <p class="gc-muted">综合浏览量、点赞、收藏、评论与时间衰减计算，定时刷新</p>
        </div>
      </div>

      <el-tabs v-model="tab" class="gc-panel tabs">
        <el-tab-pane label="热门游戏" name="games">
          <el-skeleton v-if="loading" :rows="6" animated />
          <ul v-else class="rank-list">
            <li v-for="(item, index) in games" :key="item.id" class="rank" :class="{ 'rank--top': index < 3 }">
              <span class="rank__no" :class="rankNoClass(index)">{{ index + 1 }}</span>
              <CoverImage :src="item.cover" :title="item.name" :height="56" :radius="8" class="rank__cover" />
              <div class="rank__body">
                <router-link :to="`/games/${item.id}`" class="rank__title">{{ item.name }}</router-link>
                <div class="gc-meta">
                  <span>{{ item.categoryName || '综合' }}</span>
                  <span>{{ item.ratingCount || 0 }} 人评分</span>
                  <span>浏览 {{ item.viewCount }}</span>
                </div>
              </div>
              <div class="rank__score">
                <strong>{{ formatScore(item.ratingAvg) }}</strong>
                <span class="gc-dim">分</span>
              </div>
            </li>
          </ul>
        </el-tab-pane>

        <el-tab-pane label="热门攻略" name="guides">
          <ul class="rank-list">
            <li v-for="(item, index) in guides" :key="item.id" class="rank" :class="{ 'rank--top': index < 3 }">
              <span class="rank__no" :class="rankNoClass(index)">{{ index + 1 }}</span>
              <div class="rank__body">
                <router-link :to="`/guides/${item.id}`" class="rank__title">{{ item.title }}</router-link>
                <div class="gc-meta">
                  <span>{{ item.gameName || '综合' }}</span>
                  <span>{{ item.authorName }}</span>
                  <span>浏览 {{ item.viewCount }}</span>
                  <span>赞 {{ item.likeCount }}</span>
                  <span>收藏 {{ item.favoriteCount }}</span>
                  <span>评论 {{ item.commentCount }}</span>
                </div>
              </div>
            </li>
          </ul>
        </el-tab-pane>

        <el-tab-pane label="热门帖子" name="posts">
          <ul class="rank-list">
            <li v-for="(item, index) in posts" :key="item.id" class="rank" :class="{ 'rank--top': index < 3 }">
              <span class="rank__no" :class="rankNoClass(index)">{{ index + 1 }}</span>
              <div class="rank__body">
                <router-link :to="`/forum/${item.id}`" class="rank__title">{{ item.title }}</router-link>
                <div class="gc-meta">
                  <span>{{ item.sectionName }}</span>
                  <span>{{ item.authorName }}</span>
                  <span>浏览 {{ item.viewCount }}</span>
                  <span>回复 {{ item.commentCount }}</span>
                </div>
              </div>
            </li>
          </ul>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { rankingApi } from '@/api/modules'
import CoverImage from '@/components/CoverImage.vue'
import { formatScore } from '@/utils/format'

const tab = ref('games')
const games = ref([])
const guides = ref([])
const posts = ref([])
const loading = ref(true)

function rankNoClass(index) {
  if (index === 0) return 'top rank-no-1'
  if (index === 1) return 'top rank-no-2'
  if (index === 2) return 'top rank-no-3'
  return ''
}

onMounted(async () => {
  try {
    const [gameList, guideList, postList] = await Promise.all([
      rankingApi.games(10),
      rankingApi.guides(10),
      rankingApi.posts(10)
    ])
    games.value = gameList
    guides.value = guideList
    posts.value = postList
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.head {
  margin-bottom: 20px;
}

.head h1 {
  font-size: 28px;
  margin-bottom: 8px;
}

.head p {
  font-size: 13px;
}

.tabs {
  padding: 8px 24px 20px;
}

.rank-list {
  display: flex;
  flex-direction: column;
}

.rank {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px 6px;
  border-bottom: 1px solid var(--gc-border);
}

.rank:last-child {
  border-bottom: none;
}

.rank__no {
  width: 28px;
  height: 28px;
  border-radius: 8px;
  background: #101625;
  color: var(--gc-text-dim);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 13px;
  flex-shrink: 0;
}

.rank__no.top {
  color: #fff;
}

.rank__no.rank-no-1 {
  background: linear-gradient(135deg, #ffd76a, #ff9a3c);
  box-shadow: 0 0 12px rgba(255, 180, 60, 0.45);
}

.rank__no.rank-no-2 {
  background: linear-gradient(135deg, #e8ecf6, #9aa5bd);
  box-shadow: 0 0 10px rgba(180, 190, 210, 0.35);
}

.rank__no.rank-no-3 {
  background: linear-gradient(135deg, #e0a878, #a86a3c);
  box-shadow: 0 0 10px rgba(200, 130, 80, 0.35);
}

/* 前三名整行加淡渐变背景，突出榜单头部 */
.rank--top {
  border-radius: 10px;
  background: linear-gradient(90deg, rgba(124, 92, 255, 0.08), transparent 70%);
}

.rank__cover {
  width: 86px;
  flex-shrink: 0;
}

.rank__body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.rank__title {
  font-size: 15px;
  font-weight: 600;
}

.rank__title:hover {
  color: #b7a6ff;
}

.rank__score strong {
  font-size: 20px;
  color: #ffca62;
}
</style>
