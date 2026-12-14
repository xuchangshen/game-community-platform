<template>
  <div>
    <div class="toolbar gc-panel">
      <el-input v-model="query.keyword" placeholder="搜索评论内容" :prefix-icon="Search" clearable class="kw" @keyup.enter="reload" @clear="reload" />
      <el-select v-model="query.targetType" placeholder="全部内容类型" clearable class="sel" @change="reload">
        <el-option label="资讯" value="NEWS" />
        <el-option label="攻略" value="GUIDE" />
        <el-option label="帖子" value="POST" />
      </el-select>
      <el-select v-model="query.status" placeholder="全部状态" clearable class="sel" @change="reload">
        <el-option label="正常" :value="1" />
        <el-option label="已隐藏" :value="0" />
      </el-select>
      <el-button @click="reload">查询</el-button>
      <span class="gc-dim total">共 {{ total }} 条</span>
    </div>

    <div class="gc-panel table-wrap">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="所属内容" min-width="200">
          <template #default="{ row }">
            <router-link :to="resolveTarget(row)" class="link gc-clamp-1">{{ row.targetTitle || '相关内容' }}</router-link>
            <div class="gc-dim">{{ TARGET_LABEL[row.targetType] || row.targetType }}</div>
          </template>
        </el-table-column>
        <el-table-column label="评论人" width="120">
          <template #default="{ row }">{{ row.userNickname || '-' }}</template>
        </el-table-column>
        <el-table-column label="内容" min-width="260">
          <template #default="{ row }">
            <span class="gc-clamp-2">{{ row.content }}</span>
            <div v-if="row.replyUserNickname" class="gc-dim">回复 {{ row.replyUserNickname }}</div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '正常' : '已隐藏' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 1" link type="warning" @click="changeStatus(row, 0)">隐藏</el-button>
            <el-button v-else link type="success" @click="changeStatus(row, 1)">恢复</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="gc-pagination">
        <el-pagination v-model:current-page="query.page" :page-size="query.size" :total="total" layout="prev, pager, next" background @current-change="load" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { adminApi } from '@/api/modules'
import { TARGET_LABEL, formatDateTime } from '@/utils/format'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ keyword: '', targetType: '', status: '', page: 1, size: 10 })

function resolveTarget(row) {
  if (row.targetType === 'NEWS') return `/news/${row.targetId}`
  if (row.targetType === 'GUIDE') return `/guides/${row.targetId}`
  if (row.targetType === 'POST') return `/forum/${row.targetId}`
  return '/'
}

async function load() {
  loading.value = true
  try {
    const result = await adminApi.comments({
      keyword: query.keyword.trim() || undefined,
      targetType: query.targetType || undefined,
      status: query.status === '' ? undefined : query.status,
      page: query.page,
      size: query.size
    })
    list.value = result.records
    total.value = result.total
  } finally {
    loading.value = false
  }
}

function reload() {
  query.page = 1
  load()
}

async function changeStatus(row, status) {
  await adminApi.updateCommentStatus(row.id, status)
  ElMessage.success(status === 1 ? '评论已恢复' : '评论已隐藏')
  await load()
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  margin-bottom: 14px;
  flex-wrap: wrap;
}

.kw {
  width: 240px;
}

.sel {
  width: 150px;
}

.total {
  margin-left: auto;
  font-size: 12px;
}

.table-wrap {
  padding: 8px 14px 16px;
}

.link {
  font-size: 13px;
  color: var(--gc-text);
}

.link:hover {
  color: #b7a6ff;
}
</style>
