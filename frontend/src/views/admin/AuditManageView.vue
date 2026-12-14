<template>
  <div>
    <el-tabs v-model="tab" @tab-change="onTabChange">
      <el-tab-pane label="攻略审核" name="guides">
        <div class="toolbar gc-panel">
          <el-radio-group v-model="guideStatus" @change="reloadGuides">
            <el-radio-button :value="0">待审核</el-radio-button>
            <el-radio-button :value="1">已发布</el-radio-button>
            <el-radio-button :value="2">已驳回</el-radio-button>
            <el-radio-button :value="3">已下架</el-radio-button>
            <el-radio-button :value="-1">全部</el-radio-button>
          </el-radio-group>
          <el-input v-model="guideKeyword" placeholder="搜索攻略标题" :prefix-icon="Search" clearable class="kw" @keyup.enter="reloadGuides" @clear="reloadGuides" />
        </div>
        <div class="gc-panel table-wrap">
          <el-table :data="guides" v-loading="guideLoading" stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column label="标题" min-width="230">
              <template #default="{ row }">
                <router-link :to="`/guides/${row.id}`" class="link gc-clamp-1">{{ row.title }}</router-link>
                <div class="gc-meta"><span>{{ row.gameName || '综合' }}</span><span>{{ row.authorName }}</span></div>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="statusMeta(row.status).type" size="small">{{ statusMeta(row.status).label }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="提交时间" width="160">
              <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
            </el-table-column>
            <el-table-column prop="auditRemark" label="审核备注" min-width="140">
              <template #default="{ row }">{{ row.auditRemark || '-' }}</template>
            </el-table-column>
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.status === 0 || row.status === 2" link type="success" @click="openAudit('GUIDE', row)">审核</el-button>
                <el-button v-else-if="row.status === 1" link type="warning" @click="quickAudit('GUIDE', row, 'OFFLINE')">下架</el-button>
                <el-button v-else-if="row.status === 3" link type="success" @click="quickAudit('GUIDE', row, 'RESTORE')">恢复</el-button>
                <el-button link type="primary" @click="$router.push(`/guides/${row.id}`)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="gc-pagination">
            <el-pagination v-model:current-page="guidePage" :page-size="10" :total="guideTotal" layout="prev, pager, next" background @current-change="loadGuides" />
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="帖子审核" name="posts">
        <div class="toolbar gc-panel">
          <el-radio-group v-model="postStatus" @change="reloadPosts">
            <el-radio-button :value="0">待审核</el-radio-button>
            <el-radio-button :value="1">已发布</el-radio-button>
            <el-radio-button :value="2">已驳回</el-radio-button>
            <el-radio-button :value="3">已下架</el-radio-button>
            <el-radio-button :value="-1">全部</el-radio-button>
          </el-radio-group>
          <el-input v-model="postKeyword" placeholder="搜索帖子标题" :prefix-icon="Search" clearable class="kw" @keyup.enter="reloadPosts" @clear="reloadPosts" />
        </div>
        <div class="gc-panel table-wrap">
          <el-table :data="posts" v-loading="postLoading" stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column label="标题" min-width="230">
              <template #default="{ row }">
                <router-link :to="`/forum/${row.id}`" class="link gc-clamp-1">{{ row.title }}</router-link>
                <div class="gc-meta"><span>{{ row.sectionName }}</span><span>{{ row.authorName }}</span></div>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="statusMeta(row.status).type" size="small">{{ statusMeta(row.status).label }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="置顶" width="80">
              <template #default="{ row }">
                <el-switch :model-value="row.isTop === 1" :disabled="row.status !== 1" @change="(val) => toggleFlag(row, { isTop: val ? 1 : 0 })" />
              </template>
            </el-table-column>
            <el-table-column label="精华" width="80">
              <template #default="{ row }">
                <el-switch :model-value="row.isEssence === 1" :disabled="row.status !== 1" @change="(val) => toggleFlag(row, { isEssence: val ? 1 : 0 })" />
              </template>
            </el-table-column>
            <el-table-column label="提交时间" width="160">
              <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.status === 0 || row.status === 2" link type="success" @click="openAudit('POST', row)">审核</el-button>
                <el-button v-else-if="row.status === 1" link type="warning" @click="quickAudit('POST', row, 'OFFLINE')">下架</el-button>
                <el-button v-else-if="row.status === 3" link type="success" @click="quickAudit('POST', row, 'RESTORE')">恢复</el-button>
                <el-button link type="primary" @click="$router.push(`/forum/${row.id}`)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="gc-pagination">
            <el-pagination v-model:current-page="postPage" :page-size="10" :total="postTotal" layout="prev, pager, next" background @current-change="loadPosts" />
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="审核记录" name="records">
        <div class="gc-panel table-wrap">
          <el-table :data="records" v-loading="recordLoading" stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column label="类型" width="90">
              <template #default="{ row }">{{ TARGET_LABEL[row.targetType] || row.targetType }}</template>
            </el-table-column>
            <el-table-column prop="targetTitle" label="内容标题" min-width="220" />
            <el-table-column prop="adminName" label="审核人" width="120" />
            <el-table-column label="动作" width="100">
              <template #default="{ row }">
                <el-tag size="small" :type="row.action === 'APPROVE' ? 'success' : row.action === 'REJECT' ? 'danger' : 'warning'">
                  {{ actionLabel(row.action) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="160">
              <template #default="{ row }">{{ row.remark || '-' }}</template>
            </el-table-column>
            <el-table-column label="时间" width="160">
              <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
            </el-table-column>
          </el-table>
          <div class="gc-pagination">
            <el-pagination v-model:current-page="recordPage" :page-size="10" :total="recordTotal" layout="prev, pager, next" background @current-change="loadRecords" />
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="auditVisible" title="内容审核" width="480px">
      <div class="audit-target">
        <span class="gc-dim">{{ auditForm.type === 'GUIDE' ? '攻略' : '帖子' }}</span>
        <strong>{{ auditForm.title }}</strong>
      </div>
      <el-form ref="auditRef" :model="auditForm" :rules="auditRules" label-position="top">
        <el-form-item label="审核动作" prop="action">
          <el-radio-group v-model="auditForm.action">
            <el-radio value="APPROVE">通过</el-radio>
            <el-radio value="REJECT">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核备注" prop="remark">
          <el-input v-model="auditForm.remark" type="textarea" :rows="3" maxlength="200" show-word-limit placeholder="驳回时请填写原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button type="primary" :loading="auditSaving" @click="submitAudit">提交审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { adminApi } from '@/api/modules'
import { TARGET_LABEL, formatDateTime, statusMeta } from '@/utils/format'

const tab = ref('guides')

const guides = ref([])
const guidePage = ref(1)
const guideTotal = ref(0)
const guideStatus = ref(0)
const guideKeyword = ref('')
const guideLoading = ref(false)

const posts = ref([])
const postPage = ref(1)
const postTotal = ref(0)
const postStatus = ref(0)
const postKeyword = ref('')
const postLoading = ref(false)

const records = ref([])
const recordPage = ref(1)
const recordTotal = ref(0)
const recordLoading = ref(false)

const auditVisible = ref(false)
const auditSaving = ref(false)
const auditRef = ref()
const auditForm = reactive({ type: 'GUIDE', id: null, title: '', action: 'APPROVE', remark: '' })
const auditRules = {
  action: [{ required: true, message: '请选择审核动作', trigger: 'change' }],
  remark: [
    {
      validator: (rule, value, callback) => {
        if (auditForm.action === 'REJECT' && !String(value || '').trim()) {
          callback(new Error('驳回时请填写审核备注'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

function actionLabel(action) {
  return { APPROVE: '通过', REJECT: '驳回', OFFLINE: '下架', RESTORE: '恢复' }[action] || action
}

async function loadGuides() {
  guideLoading.value = true
  try {
    const result = await adminApi.guides({
      status: guideStatus.value === -1 ? undefined : guideStatus.value,
      keyword: guideKeyword.value.trim() || undefined,
      page: guidePage.value,
      size: 10
    })
    guides.value = result.records
    guideTotal.value = result.total
  } finally {
    guideLoading.value = false
  }
}

async function loadPosts() {
  postLoading.value = true
  try {
    const result = await adminApi.posts({
      status: postStatus.value === -1 ? undefined : postStatus.value,
      keyword: postKeyword.value.trim() || undefined,
      page: postPage.value,
      size: 10
    })
    posts.value = result.records
    postTotal.value = result.total
  } finally {
    postLoading.value = false
  }
}

async function loadRecords() {
  recordLoading.value = true
  try {
    const result = await adminApi.auditRecords({ page: recordPage.value, size: 10 })
    records.value = result.records
    recordTotal.value = result.total
  } finally {
    recordLoading.value = false
  }
}

function reloadGuides() {
  guidePage.value = 1
  loadGuides()
}

function reloadPosts() {
  postPage.value = 1
  loadPosts()
}

function onTabChange(name) {
  if (name === 'guides') loadGuides()
  else if (name === 'posts') loadPosts()
  else loadRecords()
}

function openAudit(type, row) {
  Object.assign(auditForm, { type, id: row.id, title: row.title, action: 'APPROVE', remark: '' })
  auditVisible.value = true
}

async function submitAudit() {
  await auditRef.value.validate()
  auditSaving.value = true
  try {
    const payload = { action: auditForm.action, remark: auditForm.remark.trim() }
    if (auditForm.type === 'GUIDE') {
      await adminApi.auditGuide(auditForm.id, payload)
    } else {
      await adminApi.auditPost(auditForm.id, payload)
    }
    ElMessage.success(auditForm.action === 'APPROVE' ? '已通过审核' : '已驳回')
    auditVisible.value = false
    if (auditForm.type === 'GUIDE') await loadGuides()
    else await loadPosts()
  } finally {
    auditSaving.value = false
  }
}

async function quickAudit(type, row, action) {
  const text = action === 'OFFLINE' ? '下架' : '恢复'
  try {
    await ElMessageBox.confirm(`确定${text}「${row.title}」吗？`, `${text}确认`, { type: 'warning' })
  } catch {
    return
  }
  const payload = { action, remark: `${text}操作` }
  if (type === 'GUIDE') {
    await adminApi.auditGuide(row.id, payload)
    await loadGuides()
  } else {
    await adminApi.auditPost(row.id, payload)
    await loadPosts()
  }
  ElMessage.success(`已${text}`)
}

async function toggleFlag(row, params) {
  await adminApi.updatePostFlags(row.id, params)
  ElMessage.success('已更新')
  await loadPosts()
}

onMounted(loadGuides)
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  margin-bottom: 14px;
  flex-wrap: wrap;
}

.kw {
  width: 220px;
  margin-left: auto;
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

.audit-target {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 12px 14px;
  background: #101625;
  border-radius: 10px;
  margin-bottom: 16px;
  font-size: 13px;
}
</style>
