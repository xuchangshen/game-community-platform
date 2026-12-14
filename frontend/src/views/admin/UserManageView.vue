<template>
  <div>
    <div class="toolbar gc-panel">
      <el-input v-model="query.keyword" placeholder="搜索用户名 / 昵称 / 邮箱" :prefix-icon="Search" clearable class="kw" @keyup.enter="reload" @clear="reload" />
      <el-select v-model="query.role" placeholder="全部角色" clearable class="sel" @change="reload">
        <el-option label="管理员" value="ADMIN" />
        <el-option label="普通用户" value="USER" />
      </el-select>
      <el-select v-model="query.status" placeholder="全部状态" clearable class="sel" @change="reload">
        <el-option label="正常" :value="1" />
        <el-option label="禁用" :value="0" />
      </el-select>
      <el-button @click="reload">查询</el-button>
      <span class="gc-dim total">共 {{ total }} 位用户</span>
    </div>

    <div class="gc-panel table-wrap">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="用户" min-width="180">
          <template #default="{ row }">
            <div class="user-cell">
              <span class="user-avatar">{{ (row.nickname || row.username || '?').slice(0, 1) }}</span>
              <div>
                <div>{{ row.nickname || row.username }}</div>
                <div class="gc-dim">{{ row.username }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="170">
          <template #default="{ row }">{{ row.email || '-' }}</template>
        </el-table-column>
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" size="small">{{ row.role === 'ADMIN' ? '管理员' : '用户' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1"
              :disabled="row.id === store.user?.id"
              @change="(val) => toggleStatus(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="最近登录" width="160">
          <template #default="{ row }">{{ formatDateTime(row.lastLoginTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="gc-pagination">
        <el-pagination v-model:current-page="query.page" :page-size="query.size" :total="total" layout="prev, pager, next" background @current-change="load" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" title="编辑用户" width="480px">
      <el-form ref="formRef" :model="form" label-position="top">
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" maxlength="20" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" maxlength="20" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" class="full" :disabled="form.id === store.user?.id">
            <el-option label="普通用户" value="USER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status" :disabled="form.id === store.user?.id">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="个人简介">
          <el-input v-model="form.bio" type="textarea" :rows="3" maxlength="200" show-word-limit />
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
import { adminApi } from '@/api/modules'
import { useUserStore } from '@/stores/user'
import { formatDateTime } from '@/utils/format'

const store = useUserStore()
const list = ref([])
const total = ref(0)
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const formRef = ref()
const query = reactive({ keyword: '', role: '', status: '', page: 1, size: 10 })
const form = reactive({ id: null, nickname: '', email: '', phone: '', bio: '', role: 'USER', status: 1 })

async function load() {
  loading.value = true
  try {
    const result = await adminApi.users({
      keyword: query.keyword.trim() || undefined,
      role: query.role || undefined,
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

async function toggleStatus(row, val) {
  const next = val ? 1 : 0
  try {
    await ElMessageBox.confirm(`确定将用户「${row.nickname || row.username}」${val ? '启用' : '禁用'}吗？`, '状态变更', { type: 'warning' })
  } catch {
    return
  }
  await adminApi.updateUserStatus(row.id, next)
  ElMessage.success('状态已更新')
  await load()
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    nickname: row.nickname || '',
    email: row.email || '',
    phone: row.phone || '',
    bio: row.bio || '',
    role: row.role,
    status: row.status
  })
  dialogVisible.value = true
}

async function save() {
  saving.value = true
  try {
    await adminApi.updateUser(form.id, {
      nickname: form.nickname.trim(),
      email: form.email.trim(),
      phone: form.phone.trim(),
      bio: form.bio.trim(),
      role: form.role,
      status: form.status
    })
    ElMessage.success('用户信息已保存')
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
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
  width: 140px;
}

.total {
  margin-left: auto;
  font-size: 12px;
}

.table-wrap {
  padding: 8px 14px 16px;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
}

.user-cell .gc-dim {
  font-size: 11px;
}

.user-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: var(--gc-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 12px;
}

.full {
  width: 100%;
}
</style>
