<template>
  <div>
    <div class="toolbar gc-panel">
      <el-input v-model="query.keyword" placeholder="搜索游戏名称" :prefix-icon="Search" clearable class="kw" @keyup.enter="reload" @clear="reload" />
      <el-select v-model="query.categoryId" placeholder="全部分类" clearable class="sel" @change="reload">
        <el-option v-for="cate in categories" :key="cate.id" :label="cate.name" :value="cate.id" />
      </el-select>
      <el-button type="primary" @click="openCreate">新增游戏</el-button>
      <span class="gc-dim total">共 {{ total }} 款</span>
    </div>

    <div class="gc-panel table-wrap">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="游戏" min-width="200">
          <template #default="{ row }">
            <div class="game-cell">
              <CoverImage :src="row.cover" :title="row.name" :height="44" :radius="8" class="thumb" />
              <div>
                <div>{{ row.name }}</div>
                <div class="gc-dim">{{ row.categoryName || '-' }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="developer" label="开发商" min-width="130">
          <template #default="{ row }">{{ row.developer || '-' }}</template>
        </el-table-column>
        <el-table-column prop="platform" label="平台" min-width="120">
          <template #default="{ row }">{{ row.platform || '-' }}</template>
        </el-table-column>
        <el-table-column label="发售日期" width="120">
          <template #default="{ row }">{{ formatDate(row.releaseDate) }}</template>
        </el-table-column>
        <el-table-column label="评分" width="120">
          <template #default="{ row }">{{ formatScore(row.ratingAvg) }}（{{ row.ratingCount || 0 }}）</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '上架' : '下架' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="gc-pagination">
        <el-pagination v-model:current-page="query.page" :page-size="query.size" :total="total" layout="prev, pager, next" background @current-change="load" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑游戏' : '新增游戏'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="游戏名称" prop="name">
          <el-input v-model="form.name" maxlength="80" />
        </el-form-item>
        <el-form-item label="游戏分类" prop="categoryId">
          <el-select v-model="form.categoryId" class="full" placeholder="请选择分类">
            <el-option v-for="cate in categories" :key="cate.id" :label="cate.name" :value="cate.id" />
          </el-select>
        </el-form-item>
        <div class="row">
          <el-form-item label="开发商">
            <el-input v-model="form.developer" maxlength="80" />
          </el-form-item>
          <el-form-item label="发行商">
            <el-input v-model="form.publisher" maxlength="80" />
          </el-form-item>
        </div>
        <div class="row">
          <el-form-item label="平台">
            <el-input v-model="form.platform" maxlength="100" placeholder="如 PC / PS5 / Switch" />
          </el-form-item>
          <el-form-item label="发售日期">
            <el-date-picker v-model="form.releaseDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" class="full" />
          </el-form-item>
        </div>
        <el-form-item label="封面地址">
          <el-input v-model="form.cover" placeholder="图片 URL，留空使用默认封面" />
        </el-form-item>
        <el-form-item label="横版头图地址">
          <el-input v-model="form.banner" placeholder="详情页头图 URL" />
        </el-form-item>
        <el-form-item label="游戏简介">
          <el-input v-model="form.description" type="textarea" :rows="4" maxlength="2000" show-word-limit />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { adminApi, gameApi } from '@/api/modules'
import CoverImage from '@/components/CoverImage.vue'
import { formatDate, formatScore } from '@/utils/format'

const categories = ref([])
const list = ref([])
const total = ref(0)
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const formRef = ref()
const query = reactive({ keyword: '', categoryId: '', page: 1, size: 10 })

const emptyForm = () => ({
  id: null,
  name: '',
  categoryId: null,
  cover: '',
  banner: '',
  developer: '',
  publisher: '',
  platform: '',
  releaseDate: '',
  description: '',
  status: 1
})
const form = reactive(emptyForm())

const rules = {
  name: [{ required: true, message: '请输入游戏名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择游戏分类', trigger: 'change' }]
}

async function load() {
  loading.value = true
  try {
    const result = await adminApi.games({
      keyword: query.keyword.trim() || undefined,
      categoryId: query.categoryId || undefined,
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
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    name: row.name,
    categoryId: row.categoryId,
    cover: row.cover || '',
    banner: row.banner || '',
    developer: row.developer || '',
    publisher: row.publisher || '',
    platform: row.platform || '',
    releaseDate: row.releaseDate || '',
    description: row.description || '',
    status: row.status
  })
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = {
      name: form.name.trim(),
      categoryId: form.categoryId,
      cover: form.cover.trim(),
      banner: form.banner.trim(),
      developer: form.developer.trim(),
      publisher: form.publisher.trim(),
      platform: form.platform.trim(),
      releaseDate: form.releaseDate || null,
      description: form.description.trim(),
      status: form.status
    }
    if (form.id) {
      await adminApi.updateGame(form.id, payload)
      ElMessage.success('游戏已更新')
    } else {
      await adminApi.createGame(payload)
      ElMessage.success('游戏已创建')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除游戏「${row.name}」吗？存在关联内容时无法删除。`, '删除确认', { type: 'warning' })
  } catch {
    return
  }
  await adminApi.removeGame(row.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(async () => {
  categories.value = await gameApi.categories()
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

.game-cell {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
}

.game-cell .gc-dim {
  font-size: 11px;
}

.thumb {
  width: 64px;
  flex-shrink: 0;
}

.full {
  width: 100%;
}

.row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 14px;
}
</style>
