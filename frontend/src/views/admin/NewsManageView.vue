<template>
  <div>
    <div class="toolbar gc-panel">
      <el-input v-model="query.keyword" placeholder="搜索资讯标题" :prefix-icon="Search" clearable class="kw" @keyup.enter="reload" @clear="reload" />
      <el-select v-model="query.categoryId" placeholder="全部资讯分类" clearable class="sel" @change="reload">
        <el-option v-for="cate in categories" :key="cate.id" :label="cate.name" :value="cate.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="全部状态" clearable class="sel" @change="reload">
        <el-option label="草稿" :value="0" />
        <el-option label="已发布" :value="1" />
        <el-option label="已下架" :value="2" />
      </el-select>
      <el-button type="primary" @click="openCreate">发布资讯</el-button>
      <span class="gc-dim total">共 {{ total }} 条</span>
    </div>

    <div class="gc-panel table-wrap">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="标题" min-width="240">
          <template #default="{ row }">
            <div class="title-cell">
              <span class="gc-clamp-1">{{ row.title }}</span>
              <div class="gc-meta">
                <span>{{ row.categoryName || '-' }}</span>
                <span v-if="row.gameName">{{ row.gameName }}</span>
                <span v-if="row.isTop === 1" class="gc-chip gc-chip--cyan">置顶</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusMeta(row.status, true).type" size="small">{{ statusMeta(row.status, true).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览" width="80" />
        <el-table-column prop="likeCount" label="点赞" width="80" />
        <el-table-column label="发布时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.publishTime || row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="row.status !== 1" link type="success" @click="changeStatus(row, 1)">发布</el-button>
            <el-button v-else link type="warning" @click="changeStatus(row, 2)">下架</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="gc-pagination">
        <el-pagination v-model:current-page="query.page" :page-size="query.size" :total="total" layout="prev, pager, next" background @current-change="load" />
      </div>
    </div>

    <el-drawer v-model="drawerVisible" :title="form.id ? '编辑资讯' : '发布资讯'" size="760px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="资讯标题" prop="title">
          <el-input v-model="form.title" maxlength="120" show-word-limit />
        </el-form-item>
        <div class="row">
          <el-form-item label="资讯分类" prop="categoryId">
            <el-select v-model="form.categoryId" class="full" placeholder="请选择分类">
              <el-option v-for="cate in categories" :key="cate.id" :label="cate.name" :value="cate.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="关联游戏">
            <el-select v-model="form.gameId" class="full" placeholder="可不选" clearable filterable>
              <el-option v-for="game in games" :key="game.id" :label="game.name" :value="game.id" />
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="封面地址">
          <el-input v-model="form.cover" placeholder="图片 URL，留空使用默认封面" />
        </el-form-item>
        <el-form-item label="摘要">
          <el-input v-model="form.summary" type="textarea" :rows="2" maxlength="300" show-word-limit />
        </el-form-item>
        <el-form-item label="正文" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="12" placeholder="支持分段，使用换行分隔段落" />
        </el-form-item>
        <div class="row">
          <el-form-item label="状态">
            <el-radio-group v-model="form.status">
              <el-radio :value="0">草稿</el-radio>
              <el-radio :value="1">发布</el-radio>
              <el-radio :value="2">下架</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="置顶">
            <el-switch v-model="form.isTop" :active-value="1" :inactive-value="0" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="drawerVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { adminApi, gameApi, newsApi } from '@/api/modules'
import { formatDateTime, statusMeta } from '@/utils/format'

const categories = ref([])
const games = ref([])
const list = ref([])
const total = ref(0)
const loading = ref(false)
const saving = ref(false)
const drawerVisible = ref(false)
const formRef = ref()
const query = reactive({ keyword: '', categoryId: '', status: '', page: 1, size: 10 })

const emptyForm = () => ({
  id: null,
  title: '',
  cover: '',
  summary: '',
  content: '',
  categoryId: null,
  gameId: null,
  status: 1,
  isTop: 0
})
const form = reactive(emptyForm())

const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 2, max: 120, message: '标题长度需为 2-120 个字符', trigger: 'blur' }
  ],
  categoryId: [{ required: true, message: '请选择资讯分类', trigger: 'change' }],
  content: [{ required: true, message: '请输入正文', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const result = await adminApi.news({
      keyword: query.keyword.trim() || undefined,
      categoryId: query.categoryId || undefined,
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

function openCreate() {
  Object.assign(form, emptyForm())
  drawerVisible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    title: row.title,
    cover: row.cover || '',
    summary: row.summary || '',
    content: row.content || '',
    categoryId: row.categoryId,
    gameId: row.gameId,
    status: row.status,
    isTop: row.isTop
  })
  drawerVisible.value = true
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = {
      title: form.title.trim(),
      cover: form.cover.trim(),
      summary: form.summary.trim(),
      content: form.content.trim(),
      categoryId: form.categoryId,
      gameId: form.gameId || null,
      status: form.status,
      isTop: form.isTop
    }
    if (form.id) {
      await adminApi.updateNews(form.id, payload)
      ElMessage.success('资讯已更新')
    } else {
      await adminApi.createNews(payload)
      ElMessage.success('资讯已创建')
    }
    drawerVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function changeStatus(row, status) {
  await adminApi.updateNewsStatus(row.id, status)
  ElMessage.success(status === 1 ? '已发布' : '已下架')
  await load()
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除资讯「${row.title}」吗？`, '删除确认', { type: 'warning' })
  } catch {
    return
  }
  await adminApi.removeNews(row.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(async () => {
  const [cateList, gameResult] = await Promise.all([newsApi.categories(), gameApi.list({ page: 1, size: 100 })])
  categories.value = cateList
  games.value = gameResult.records
  await load()
})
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
  width: 220px;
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

.title-cell {
  display: flex;
  flex-direction: column;
  gap: 5px;
  font-size: 13px;
}

.row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 14px;
}

.full {
  width: 100%;
}
</style>
