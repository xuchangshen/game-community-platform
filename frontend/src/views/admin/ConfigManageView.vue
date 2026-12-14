<template>
  <div>
    <el-tabs v-model="tab">
      <el-tab-pane label="游戏分类" name="gameCategories">
        <div class="bar">
          <el-button type="primary" @click="openCreate('game')">新增游戏分类</el-button>
        </div>
        <div class="gc-panel table-wrap">
          <el-table :data="gameCategories" v-loading="loading" stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="name" label="分类名称" min-width="140" />
            <el-table-column prop="icon" label="图标" min-width="140">
              <template #default="{ row }">{{ row.icon || '-' }}</template>
            </el-table-column>
            <el-table-column prop="gameCount" label="游戏数" width="90" />
            <el-table-column prop="sort" label="排序" width="80" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="130" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openEdit('game', row)">编辑</el-button>
                <el-button link type="danger" @click="remove('game', row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <el-tab-pane label="资讯分类" name="newsCategories">
        <div class="bar">
          <el-button type="primary" @click="openCreate('news')">新增资讯分类</el-button>
        </div>
        <div class="gc-panel table-wrap">
          <el-table :data="newsCategories" v-loading="loading" stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="name" label="分类名称" min-width="140" />
            <el-table-column prop="icon" label="图标" min-width="140">
              <template #default="{ row }">{{ row.icon || '-' }}</template>
            </el-table-column>
            <el-table-column prop="sort" label="排序" width="80" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="130" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openEdit('news', row)">编辑</el-button>
                <el-button link type="danger" @click="remove('news', row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <el-tab-pane label="社区版块" name="sections">
        <div class="bar">
          <el-button type="primary" @click="openCreate('section')">新增版块</el-button>
        </div>
        <div class="gc-panel table-wrap">
          <el-table :data="sections" v-loading="loading" stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="name" label="版块名称" min-width="140" />
            <el-table-column prop="description" label="简介" min-width="220">
              <template #default="{ row }">{{ row.description || '-' }}</template>
            </el-table-column>
            <el-table-column prop="postCount" label="帖子数" width="90" />
            <el-table-column prop="sort" label="排序" width="80" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="130" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openEdit('section', row)">编辑</el-button>
                <el-button link type="danger" @click="remove('section', row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <el-tab-pane label="轮播图" name="banners">
        <div class="bar">
          <el-button type="primary" @click="openCreate('banner')">新增轮播图</el-button>
        </div>
        <div class="gc-panel table-wrap">
          <el-table :data="banners" v-loading="loading" stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column label="图片" width="180">
              <template #default="{ row }">
                <CoverImage :src="row.image" :title="row.title" :height="54" :radius="8" />
              </template>
            </el-table-column>
            <el-table-column prop="title" label="标题" min-width="160" />
            <el-table-column label="跳转" min-width="130">
              <template #default="{ row }">{{ row.linkType || '-' }} {{ row.linkId || '' }}</template>
            </el-table-column>
            <el-table-column prop="sort" label="排序" width="80" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '展示' : '隐藏' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="130" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openEdit('banner', row)">编辑</el-button>
                <el-button link type="danger" @click="remove('banner', row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <template v-if="formType === 'banner'">
          <el-form-item label="标题" prop="title">
            <el-input v-model="form.title" maxlength="60" />
          </el-form-item>
          <el-form-item label="图片地址" prop="image">
            <el-input v-model="form.image" placeholder="/images/banners/banner-1.svg 或完整图片 URL" />
          </el-form-item>
          <div class="row">
            <el-form-item label="跳转类型">
              <el-select v-model="form.linkType" class="full" clearable placeholder="可不选">
                <el-option label="游戏" value="GAME" />
                <el-option label="资讯" value="NEWS" />
                <el-option label="攻略" value="GUIDE" />
                <el-option label="帖子" value="POST" />
              </el-select>
            </el-form-item>
            <el-form-item label="跳转目标 ID">
              <el-input-number v-model="form.linkId" :min="1" class="full" />
            </el-form-item>
          </div>
        </template>

        <template v-else>
          <el-form-item :label="formType === 'section' ? '版块名称' : '分类名称'" prop="name">
            <el-input v-model="form.name" maxlength="30" />
          </el-form-item>
          <el-form-item v-if="formType === 'section'" label="版块简介">
            <el-input v-model="form.description" type="textarea" :rows="2" maxlength="200" show-word-limit />
          </el-form-item>
          <el-form-item label="图标（选填）">
            <el-input v-model="form.icon" placeholder="图标名称或 URL" />
          </el-form-item>
        </template>

        <div class="row">
          <el-form-item label="排序">
            <el-input-number v-model="form.sort" :min="0" :max="999" class="full" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="form.status" class="full">
              <el-option label="启用" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '@/api/modules'
import CoverImage from '@/components/CoverImage.vue'

const tab = ref('gameCategories')
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formType = ref('game')
const editingId = ref(null)
const formRef = ref()

const gameCategories = ref([])
const newsCategories = ref([])
const sections = ref([])
const banners = ref([])

const form = reactive({
  name: '',
  description: '',
  icon: '',
  sort: 0,
  status: 1,
  title: '',
  image: '',
  linkType: '',
  linkId: null
})

const rules = computed(() => {
  if (formType.value === 'banner') {
    return {
      title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
      image: [{ required: true, message: '请输入图片地址', trigger: 'blur' }]
    }
  }
  return {
    name: [{ required: true, message: '请输入名称', trigger: 'blur' }]
  }
})

async function loadAll() {
  loading.value = true
  try {
    const [gameList, newsList, sectionList, bannerList] = await Promise.all([
      adminApi.gameCategories(),
      adminApi.newsCategories(),
      adminApi.sections(),
      adminApi.banners()
    ])
    gameCategories.value = gameList
    newsCategories.value = newsList
    sections.value = sectionList
    banners.value = bannerList
  } finally {
    loading.value = false
  }
}

function resetForm() {
  Object.assign(form, {
    name: '',
    description: '',
    icon: '',
    sort: 0,
    status: 1,
    title: '',
    image: '',
    linkType: '',
    linkId: null
  })
}

function typeLabel(type) {
  return { game: '游戏分类', news: '资讯分类', section: '社区版块', banner: '轮播图' }[type]
}

function openCreate(type) {
  formType.value = type
  editingId.value = null
  resetForm()
  dialogTitle.value = `新增${typeLabel(type)}`
  dialogVisible.value = true
}

function openEdit(type, row) {
  formType.value = type
  editingId.value = row.id
  resetForm()
  Object.assign(form, {
    name: row.name || '',
    description: row.description || '',
    icon: row.icon || '',
    sort: row.sort ?? 0,
    status: row.status ?? 1,
    title: row.title || '',
    image: row.image || '',
    linkType: row.linkType || '',
    linkId: row.linkId || null
  })
  dialogTitle.value = `编辑${typeLabel(type)}`
  dialogVisible.value = true
}

function buildPayload() {
  if (formType.value === 'banner') {
    return {
      title: form.title.trim(),
      image: form.image.trim(),
      linkType: form.linkType || null,
      linkId: form.linkId || null,
      sort: form.sort,
      status: form.status
    }
  }
  const payload = {
    name: form.name.trim(),
    icon: form.icon.trim(),
    sort: form.sort,
    status: form.status
  }
  if (formType.value === 'section') {
    payload.description = form.description.trim()
  }
  return payload
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = buildPayload()
    if (formType.value === 'game') {
      editingId.value ? await adminApi.updateGameCategory(editingId.value, payload) : await adminApi.createGameCategory(payload)
    } else if (formType.value === 'news') {
      editingId.value ? await adminApi.updateNewsCategory(editingId.value, payload) : await adminApi.createNewsCategory(payload)
    } else if (formType.value === 'section') {
      editingId.value ? await adminApi.updateSection(editingId.value, payload) : await adminApi.createSection(payload)
    } else {
      editingId.value ? await adminApi.updateBanner(editingId.value, payload) : await adminApi.createBanner(payload)
    }
    ElMessage.success('已保存')
    dialogVisible.value = false
    await loadAll()
  } finally {
    saving.value = false
  }
}

async function remove(type, row) {
  try {
    await ElMessageBox.confirm(`确定删除「${row.name || row.title}」吗？存在关联数据时无法删除。`, '删除确认', { type: 'warning' })
  } catch {
    return
  }
  if (type === 'game') await adminApi.removeGameCategory(row.id)
  else if (type === 'news') await adminApi.removeNewsCategory(row.id)
  else if (type === 'section') await adminApi.removeSection(row.id)
  else await adminApi.removeBanner(row.id)
  ElMessage.success('已删除')
  await loadAll()
}

onMounted(loadAll)
</script>

<style scoped>
.bar {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 12px;
}

.table-wrap {
  padding: 8px 14px 16px;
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
