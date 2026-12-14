<template>
  <div>
    <el-skeleton v-if="loading" :rows="10" animated />
    <template v-else>
      <div class="stat-grid">
        <div v-for="item in statCards" :key="item.label" class="stat gc-panel">
          <span class="stat__label">{{ item.label }}</span>
          <strong class="stat__value">{{ item.value }}</strong>
          <span class="stat__hint">{{ item.hint }}</span>
        </div>
      </div>

      <div class="charts">
        <div class="gc-panel chart chart--wide">
          <div class="chart__head">
            <h3>近 7 日内容与用户趋势</h3>
            <span class="gc-dim">按创建时间统计</span>
          </div>
          <div ref="trendRef" class="chart__body"></div>
        </div>
        <div class="gc-panel chart">
          <div class="chart__head">
            <h3>游戏分类分布</h3>
          </div>
          <div ref="categoryRef" class="chart__body"></div>
        </div>
        <div class="gc-panel chart">
          <div class="chart__head">
            <h3>论坛版块帖子分布</h3>
          </div>
          <div ref="sectionRef" class="chart__body"></div>
        </div>
      </div>

      <div class="gc-panel quick">
        <h3>快捷入口</h3>
        <div class="quick__items">
          <router-link to="/admin/audit">待审核内容 <strong>{{ data.pendingAudits }}</strong></router-link>
          <router-link to="/admin/news">发布资讯</router-link>
          <router-link to="/admin/users">用户管理</router-link>
          <router-link to="/admin/config">轮播图与分类</router-link>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { adminApi } from '@/api/modules'

const loading = ref(true)
const data = ref({})
const trendRef = ref()
const categoryRef = ref()
const sectionRef = ref()
let trendChart = null
let categoryChart = null
let sectionChart = null

const statCards = computed(() => [
  { label: '注册用户', value: data.value.userCount ?? 0, hint: `今日新增 ${data.value.todayUsers ?? 0}` },
  { label: '游戏总数', value: data.value.gameCount ?? 0, hint: '含全部游戏资料' },
  { label: '资讯总数', value: data.value.newsCount ?? 0, hint: '含草稿与下架' },
  { label: '攻略总数', value: data.value.guideCount ?? 0, hint: '含待审核内容' },
  { label: '帖子总数', value: data.value.postCount ?? 0, hint: '论坛全部主题' },
  { label: '评论总数', value: data.value.commentCount ?? 0, hint: '资讯/攻略/帖子' },
  { label: '待审核', value: data.value.pendingAudits ?? 0, hint: '攻略与帖子' }
])

function renderTrend() {
  trendChart = echarts.init(trendRef.value)
  const dates = (data.value.userTrend || []).map((item) => item.date.slice(5))
  trendChart.setOption({
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis' },
    legend: { data: ['新增用户', '新增帖子', '新增资讯'], textStyle: { color: '#9aa5bd' }, top: 4 },
    grid: { left: 36, right: 20, top: 44, bottom: 28 },
    xAxis: { type: 'category', data: dates, axisLine: { lineStyle: { color: '#2a3348' } }, axisLabel: { color: '#8b96ad' } },
    yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#1d2436' } }, axisLabel: { color: '#8b96ad' } },
    series: [
      { name: '新增用户', type: 'line', smooth: true, data: (data.value.userTrend || []).map((i) => i.value), itemStyle: { color: '#7c5cff' }, areaStyle: { color: 'rgba(124,92,255,0.18)' } },
      { name: '新增帖子', type: 'line', smooth: true, data: (data.value.postTrend || []).map((i) => i.value), itemStyle: { color: '#35d0e0' } },
      { name: '新增资讯', type: 'line', smooth: true, data: (data.value.newsTrend || []).map((i) => i.value), itemStyle: { color: '#ffb45c' } }
    ]
  })
}

function renderPie(refEl, list, setter) {
  const chart = echarts.init(refEl)
  chart.setOption({
    backgroundColor: 'transparent',
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, textStyle: { color: '#9aa5bd' }, itemWidth: 10, itemHeight: 10 },
    series: [
      {
        type: 'pie',
        radius: ['42%', '68%'],
        center: ['50%', '44%'],
        itemStyle: { borderColor: '#151b2b', borderWidth: 2 },
        label: { color: '#cfd6e6', formatter: '{b}\n{c}' },
        data: list.map((item) => ({ name: item.name, value: item.value })),
        color: ['#7c5cff', '#35d0e0', '#ffb45c', '#ff6b8a', '#5bd6a5', '#8b96ad', '#b7a6ff', '#4d8bff']
      }
    ]
  })
  setter(chart)
}

function onResize() {
  trendChart?.resize()
  categoryChart?.resize()
  sectionChart?.resize()
}

onMounted(async () => {
  try {
    data.value = await adminApi.dashboard()
  } finally {
    loading.value = false
  }
  await nextTick()
  renderTrend()
  renderPie(categoryRef.value, data.value.gameCategoryDistribution || [], (chart) => { categoryChart = chart })
  renderPie(sectionRef.value, data.value.sectionDistribution || [], (chart) => { sectionChart = chart })
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  trendChart?.dispose()
  categoryChart?.dispose()
  sectionChart?.dispose()
})
</script>

<style scoped>
.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 14px;
}

.stat {
  padding: 16px 18px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.stat__label {
  font-size: 12px;
  color: var(--gc-text-soft);
}

.stat__value {
  font-size: 26px;
  font-weight: 700;
  background: var(--gc-gradient);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.stat__hint {
  font-size: 11px;
  color: var(--gc-text-dim);
}

.charts {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-top: 16px;
}

.chart--wide {
  grid-column: 1 / -1;
}

.chart__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.chart__head h3 {
  font-size: 14px;
}

.chart__head span {
  font-size: 11px;
}

.chart__body {
  height: 260px;
}

.quick {
  margin-top: 16px;
}

.quick h3 {
  font-size: 14px;
  margin-bottom: 14px;
}

.quick__items {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.quick__items a {
  padding: 10px 16px;
  border-radius: 10px;
  border: 1px solid var(--gc-border);
  background: #121828;
  font-size: 13px;
  color: var(--gc-text-soft);
}

.quick__items a:hover {
  color: #fff;
  border-color: rgba(124, 92, 255, 0.5);
}

.quick__items strong {
  color: #ffb45c;
  margin-left: 4px;
}

@media (max-width: 1000px) {
  .charts {
    grid-template-columns: 1fr;
  }
}
</style>
