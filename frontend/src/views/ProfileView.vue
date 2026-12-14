<template>
  <div class="gc-page">
    <div class="gc-container">
      <div class="layout">
        <aside class="user-card gc-panel">
          <div class="user-card__avatar" :style="avatarStyle">{{ initial }}</div>
          <h2>{{ profile.nickname || profile.username }}</h2>
          <div class="tags">
            <span class="gc-chip">{{ profile.role === 'ADMIN' ? '管理员' : '普通玩家' }}</span>
            <span class="gc-chip gc-chip--gray">{{ profile.gender === 1 ? '男' : profile.gender === 2 ? '女' : '未设置' }}</span>
          </div>
          <p class="bio">{{ profile.bio || '这个人很神秘，还没有填写简介' }}</p>
          <ul class="info">
            <li><span>账号</span><strong>{{ profile.username }}</strong></li>
            <li><span>邮箱</span><strong>{{ profile.email || '-' }}</strong></li>
            <li><span>手机</span><strong>{{ profile.phone || '-' }}</strong></li>
            <li><span>注册时间</span><strong>{{ formatDate(profile.createTime) }}</strong></li>
          </ul>
          <div class="stats">
            <div v-for="item in statItems" :key="item.key">
              <strong>{{ stats[item.key] ?? 0 }}</strong>
              <span>{{ item.label }}</span>
            </div>
          </div>
          <div class="user-card__actions">
            <el-button size="small" @click="openPassword">修改密码</el-button>
            <el-button v-if="store.isAdmin" size="small" type="primary" plain @click="$router.push('/admin')">管理后台</el-button>
          </div>
        </aside>

        <section class="main gc-panel">
          <el-tabs v-model="tab" @tab-change="onTabChange">
            <el-tab-pane label="资料编辑" name="profile">
              <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="profile-form">
                <el-form-item label="昵称" prop="nickname">
                  <el-input v-model="form.nickname" maxlength="20" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="form.email" placeholder="用于展示联系方式" />
                </el-form-item>
                <el-form-item label="手机号">
                  <el-input v-model="form.phone" maxlength="20" />
                </el-form-item>
                <el-form-item label="性别">
                  <el-radio-group v-model="form.gender">
                    <el-radio :value="1">男</el-radio>
                    <el-radio :value="2">女</el-radio>
                    <el-radio :value="0">保密</el-radio>
                  </el-radio-group>
                </el-form-item>
                <el-form-item label="头像地址（选填）">
                  <el-input v-model="form.avatar" placeholder="图片 URL" />
                </el-form-item>
                <el-form-item label="个人简介">
                  <el-input v-model="form.bio" type="textarea" :rows="3" maxlength="200" show-word-limit />
                </el-form-item>
                <el-button type="primary" :loading="saving" @click="saveProfile">保存资料</el-button>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="我的攻略" name="guides">
              <div v-if="!list.length && !loading" class="gc-empty">还没有发布过攻略</div>
              <div v-else class="items">
                <div v-for="item in list" :key="item.id" class="item">
                  <div class="item__body">
                    <router-link :to="`/guides/${item.id}`" class="item__title gc-clamp-1">{{ item.title }}</router-link>
                    <div class="gc-meta">
                      <span class="gc-chip" :class="{ 'gc-chip--gray': item.status !== 1 }">{{ statusMeta(item.status).label }}</span>
                      <span>{{ item.gameName || '综合' }}</span>
                      <span>{{ formatDateTime(item.createTime) }}</span>
                      <span>浏览 {{ item.viewCount }}</span>
                      <span>赞 {{ item.likeCount }}</span>
                    </div>
                  </div>
                  <el-button size="small" plain @click="$router.push(`/guides/${item.id}/edit`)">编辑</el-button>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="我的帖子" name="posts">
              <div v-if="!list.length && !loading" class="gc-empty">还没有发布过帖子</div>
              <div v-else class="items">
                <div v-for="item in list" :key="item.id" class="item">
                  <div class="item__body">
                    <router-link :to="`/forum/${item.id}`" class="item__title gc-clamp-1">{{ item.title }}</router-link>
                    <div class="gc-meta">
                      <span class="gc-chip" :class="{ 'gc-chip--gray': item.status !== 1 }">{{ statusMeta(item.status).label }}</span>
                      <span>{{ item.sectionName }}</span>
                      <span>{{ formatDateTime(item.createTime) }}</span>
                      <span>浏览 {{ item.viewCount }}</span>
                      <span>回复 {{ item.commentCount }}</span>
                    </div>
                  </div>
                  <el-button size="small" plain @click="$router.push(`/forum/${item.id}/edit`)">编辑</el-button>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="我的评论" name="comments">
              <div v-if="!list.length && !loading" class="gc-empty">还没有发表过评论</div>
              <div v-else class="items">
                <div v-for="item in list" :key="item.id" class="item">
                  <div class="item__body">
                    <router-link :to="resolveTarget(item)" class="item__title gc-clamp-1">{{ item.targetTitle || '相关内容' }}</router-link>
                    <p class="comment-text gc-clamp-2">{{ item.content }}</p>
                    <div class="gc-meta">
                      <span>{{ TARGET_LABEL[item.targetType] || '内容' }}</span>
                      <span>{{ formatDateTime(item.createTime) }}</span>
                      <span v-if="item.status === 0" class="gc-chip gc-chip--gray">已隐藏</span>
                    </div>
                  </div>
                  <el-button size="small" type="danger" plain @click="removeComment(item)">删除</el-button>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="我的收藏" name="favorites">
              <div v-if="!list.length && !loading" class="gc-empty">还没有收藏内容</div>
              <div v-else class="items">
                <div v-for="item in list" :key="`${item.targetType}-${item.targetId}`" class="item">
                  <CoverImage :src="item.cover" :title="item.title" :height="64" :radius="8" class="item__cover" />
                  <div class="item__body">
                    <router-link :to="resolveTarget(item)" class="item__title gc-clamp-1">{{ item.title }}</router-link>
                    <div class="gc-meta">
                      <span class="gc-chip">{{ TARGET_LABEL[item.targetType] || '内容' }}</span>
                      <span>{{ item.authorName || '玩家' }}</span>
                      <span>{{ formatDateTime(item.time) }}</span>
                      <span>赞 {{ item.likeCount }}</span>
                      <span>评论 {{ item.commentCount }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="我的点赞" name="likes">
              <div v-if="!list.length && !loading" class="gc-empty">还没有点赞内容</div>
              <div v-else class="items">
                <div v-for="item in list" :key="`${item.targetType}-${item.targetId}`" class="item">
                  <CoverImage :src="item.cover" :title="item.title" :height="64" :radius="8" class="item__cover" />
                  <div class="item__body">
                    <router-link :to="resolveTarget(item)" class="item__title gc-clamp-1">{{ item.title }}</router-link>
                    <div class="gc-meta">
                      <span class="gc-chip">{{ TARGET_LABEL[item.targetType] || '内容' }}</span>
                      <span>{{ item.authorName || '玩家' }}</span>
                      <span>{{ formatDateTime(item.time) }}</span>
                      <span>评论 {{ item.commentCount }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>

          <div v-if="tab !== 'profile'" class="gc-pagination">
            <el-pagination
              v-model:current-page="page"
              :page-size="size"
              :total="total"
              layout="prev, pager, next"
              background
              @current-change="loadTab"
            />
          </div>
        </section>
      </div>
    </div>

    <el-dialog v-model="passwordVisible" title="修改密码" width="420px">
      <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-position="top">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirm">
          <el-input v-model="pwdForm.confirm" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordVisible = false">取消</el-button>
        <el-button type="primary" :loading="pwdSaving" @click="savePassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { commentApi, userApi } from '@/api/modules'
import CoverImage from '@/components/CoverImage.vue'
import { useUserStore } from '@/stores/user'
import { TARGET_LABEL, formatDate, formatDateTime, statusMeta } from '@/utils/format'

const store = useUserStore()
const router = useRouter()
const profile = ref({})
const stats = ref({})
const tab = ref('profile')
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const loading = ref(false)
const saving = ref(false)
const formRef = ref()
const form = reactive({ nickname: '', email: '', phone: '', avatar: '', bio: '', gender: 0 })

const pwdRef = ref()
const passwordVisible = ref(false)
const pwdSaving = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirm: '' })

const statItems = [
  { key: 'guides', label: '攻略' },
  { key: 'posts', label: '帖子' },
  { key: 'comments', label: '评论' },
  { key: 'favorites', label: '收藏' },
  { key: 'likes', label: '点赞' }
]

const rules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { max: 20, message: '昵称最多 20 个字符', trigger: 'blur' }
  ],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度需为 6-32 位', trigger: 'blur' }
  ],
  confirm: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== pwdForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const initial = computed(() => (profile.value.nickname || profile.value.username || '游').slice(0, 1))

const avatarStyle = computed(() => {
  const name = profile.value.nickname || '玩家'
  let hash = 0
  for (let i = 0; i < name.length; i += 1) {
    hash = (hash * 31 + name.charCodeAt(i)) % 360
  }
  if (profile.value.avatar) {
    return { backgroundImage: `url(${profile.value.avatar})`, backgroundSize: 'cover', backgroundPosition: 'center' }
  }
  return { background: `linear-gradient(135deg, hsl(${hash}, 60%, 45%), hsl(${(hash + 50) % 360}, 65%, 30%))` }
})

function resolveTarget(item) {
  const type = item.targetType
  const id = item.targetId
  if (type === 'NEWS') return `/news/${id}`
  if (type === 'GUIDE') return `/guides/${id}`
  if (type === 'POST') return `/forum/${id}`
  return '/'
}

async function loadProfile() {
  profile.value = await userApi.profile()
  form.nickname = profile.value.nickname || ''
  form.email = profile.value.email || ''
  form.phone = profile.value.phone || ''
  form.avatar = profile.value.avatar || ''
  form.bio = profile.value.bio || ''
  form.gender = profile.value.gender ?? 0
  stats.value = await userApi.stats()
}

async function saveProfile() {
  await formRef.value.validate()
  saving.value = true
  try {
    const updated = await userApi.updateProfile({
      nickname: form.nickname.trim(),
      email: form.email.trim(),
      phone: form.phone.trim(),
      avatar: form.avatar.trim(),
      bio: form.bio.trim(),
      gender: form.gender
    })
    profile.value = updated
    store.setUser(updated)
    ElMessage.success('资料已更新')
  } finally {
    saving.value = false
  }
}

async function loadTab() {
  loading.value = true
  try {
    const params = { page: page.value, size }
    let result
    if (tab.value === 'guides') result = await userApi.guides(params)
    else if (tab.value === 'posts') result = await userApi.posts(params)
    else if (tab.value === 'comments') result = await userApi.comments(params)
    else if (tab.value === 'favorites') result = await userApi.favorites(params)
    else if (tab.value === 'likes') result = await userApi.likes(params)
    else return
    list.value = result.records
    total.value = result.total
  } finally {
    loading.value = false
  }
}

function onTabChange(name) {
  list.value = []
  total.value = 0
  page.value = 1
  if (name !== 'profile') loadTab()
}

async function removeComment(item) {
  try {
    await ElMessageBox.confirm('确定删除这条评论吗？', '删除确认', { type: 'warning' })
  } catch {
    return
  }
  await commentApi.remove(item.id)
  ElMessage.success('已删除')
  await Promise.all([loadTab(), loadProfile()])
}

function openPassword() {
  pwdForm.oldPassword = ''
  pwdForm.newPassword = ''
  pwdForm.confirm = ''
  passwordVisible.value = true
}

async function savePassword() {
  await pwdRef.value.validate()
  pwdSaving.value = true
  try {
    await userApi.changePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    ElMessage.success('密码修改成功，请重新登录')
    passwordVisible.value = false
    await store.logout()
    router.push('/login')
  } finally {
    pwdSaving.value = false
  }
}

onMounted(loadProfile)
</script>

<style scoped>
.layout {
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 22px;
  align-items: start;
}

.user-card {
  padding: 24px 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  position: sticky;
  top: 86px;
}

.user-card__avatar {
  width: 76px;
  height: 76px;
  border-radius: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30px;
  font-weight: 700;
  color: #fff;
}

.user-card h2 {
  font-size: 19px;
}

.tags {
  display: flex;
  gap: 8px;
}

.bio {
  font-size: 12px;
  color: var(--gc-text-soft);
  text-align: center;
  line-height: 1.7;
}

.info {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 8px;
  font-size: 12px;
  padding: 14px 0;
  border-top: 1px solid var(--gc-border);
  border-bottom: 1px solid var(--gc-border);
}

.info li {
  display: flex;
  justify-content: space-between;
  gap: 10px;
}

.info span {
  color: var(--gc-text-dim);
}

.info strong {
  font-weight: 500;
  color: var(--gc-text-soft);
  word-break: break-all;
  text-align: right;
}

.stats {
  width: 100%;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px 6px;
  text-align: center;
}

.stats strong {
  display: block;
  font-size: 17px;
  color: #b7a6ff;
}

.stats span {
  font-size: 11px;
  color: var(--gc-text-dim);
}

.user-card__actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: center;
}

.main {
  padding: 10px 24px 22px;
  min-height: 520px;
}

.profile-form {
  max-width: 460px;
  padding-top: 8px;
}

.items {
  display: flex;
  flex-direction: column;
}

.item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 2px;
  border-bottom: 1px solid var(--gc-border);
}

.item:last-child {
  border-bottom: none;
}

.item__cover {
  width: 96px;
  flex-shrink: 0;
}

.item__body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.item__title {
  font-size: 14px;
  font-weight: 500;
}

.item__title:hover {
  color: #b7a6ff;
}

.comment-text {
  font-size: 12px;
  color: var(--gc-text-soft);
  line-height: 1.6;
}

@media (max-width: 920px) {
  .layout {
    grid-template-columns: 1fr;
  }
  .user-card {
    position: static;
  }
}
</style>
