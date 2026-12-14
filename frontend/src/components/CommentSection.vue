<template>
  <section class="comments gc-panel">
    <div class="comments__head">
      <h3>玩家评论 <span class="count">{{ total }}</span></h3>
    </div>

    <div v-if="store.isLogin" class="comments__editor">
      <el-input
        v-model="content"
        type="textarea"
        :rows="3"
        maxlength="1000"
        show-word-limit
        placeholder="友善发言，理性讨论"
      />
      <div class="comments__editor-foot">
        <span class="gc-dim">共 {{ content.length }} 字</span>
        <el-button type="primary" :loading="submitting" @click="submit">发表评论</el-button>
      </div>
    </div>
    <div v-else class="comments__login">
      <span class="gc-muted">登录后即可参与讨论</span>
      <el-button size="small" type="primary" plain @click="goLogin">去登录</el-button>
    </div>

    <div v-if="loading" class="gc-empty">评论加载中…</div>
    <div v-else-if="!comments.length" class="gc-empty">还没有评论，来抢沙发吧</div>
    <ul v-else class="comments__list">
      <li v-for="item in comments" :key="item.id" class="comment">
        <div class="avatar" :style="avatarStyle(item.userNickname)">{{ initial(item.userNickname) }}</div>
        <div class="comment__body">
          <div class="comment__head">
            <span class="nickname">{{ item.userNickname || '玩家' }}</span>
            <span class="gc-dim">{{ fromNow(item.createTime) }}</span>
            <span v-if="item.status === 0" class="gc-chip gc-chip--gray">已隐藏</span>
          </div>
          <p class="comment__text">{{ item.content }}</p>
          <div class="comment__actions">
            <el-button link size="small" @click="startReply(item)">回复</el-button>
            <el-button v-if="canDelete(item)" link size="small" type="danger" @click="remove(item)">删除</el-button>
          </div>

          <div v-if="replyTarget?.id === item.id" class="reply-editor">
            <el-input v-model="replyContent" type="textarea" :rows="2" maxlength="1000" placeholder="回复这条评论" />
            <div class="reply-editor__foot">
              <el-button size="small" @click="replyTarget = null">取消</el-button>
              <el-button size="small" type="primary" :loading="submitting" @click="submitReply(item)">回复</el-button>
            </div>
          </div>

          <ul v-if="item.children?.length" class="children">
            <li v-for="child in item.children" :key="child.id" class="child">
              <span class="child__user">{{ child.userNickname || '玩家' }}</span>
              <template v-if="child.replyUserNickname">
                <span class="gc-dim"> 回复 </span>
                <span class="child__user">{{ child.replyUserNickname }}</span>
              </template>
              <span class="gc-dim">：</span>
              <span class="child__text">{{ child.content }}</span>
              <div class="comment__actions">
                <span class="gc-dim">{{ fromNow(child.createTime) }}</span>
                <el-button link size="small" @click="startReply(item, child)">回复</el-button>
                <el-button v-if="canDelete(child)" link size="small" type="danger" @click="remove(child)">删除</el-button>
              </div>
            </li>
          </ul>
        </div>
      </li>
    </ul>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { commentApi } from '@/api/modules'
import { useUserStore } from '@/stores/user'
import { fromNow } from '@/utils/format'

const props = defineProps({
  targetType: { type: String, required: true },
  targetId: { type: [Number, String], required: true }
})

const emit = defineEmits(['changed'])

const store = useUserStore()
const router = useRouter()
const comments = ref([])
const loading = ref(false)
const submitting = ref(false)
const content = ref('')
const replyContent = ref('')
const replyTarget = ref(null)
const replyUser = ref(null)

const total = computed(() => {
  return comments.value.reduce((sum, item) => sum + 1 + (item.children?.length || 0), 0)
})

function initial(name) {
  return (name || '玩').slice(0, 1)
}

function avatarStyle(name) {
  let hash = 0
  for (let i = 0; i < (name || '玩家').length; i += 1) {
    hash = (hash * 31 + name.charCodeAt(i)) % 360
  }
  return { background: `linear-gradient(135deg, hsl(${hash}, 60%, 45%), hsl(${(hash + 50) % 360}, 65%, 30%))` }
}

function canDelete(comment) {
  return store.isLogin && (store.isAdmin || comment.userId === store.user?.id)
}

async function load() {
  loading.value = true
  try {
    comments.value = await commentApi.list(props.targetType, props.targetId)
  } finally {
    loading.value = false
  }
}

function goLogin() {
  router.push({ name: 'login', query: { redirect: router.currentRoute.value.fullPath } })
}

async function submit() {
  if (!content.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  submitting.value = true
  try {
    await commentApi.add({ targetType: props.targetType, targetId: Number(props.targetId), content: content.value.trim() })
    content.value = ''
    ElMessage.success('评论已发布')
    await load()
    emit('changed')
  } finally {
    submitting.value = false
  }
}

function startReply(root, child = null) {
  if (!store.isLogin) {
    goLogin()
    return
  }
  replyTarget.value = root
  replyUser.value = child
  replyContent.value = ''
}

async function submitReply(root) {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  submitting.value = true
  try {
    await commentApi.add({
      targetType: props.targetType,
      targetId: Number(props.targetId),
      content: replyContent.value.trim(),
      parentId: root.id,
      replyUserId: replyUser.value?.userId || root.userId
    })
    replyContent.value = ''
    replyTarget.value = null
    ElMessage.success('回复成功')
    await load()
    emit('changed')
  } finally {
    submitting.value = false
  }
}

async function remove(comment) {
  try {
    await ElMessageBox.confirm('确定删除这条评论吗？', '删除确认', { type: 'warning' })
  } catch {
    return
  }
  await commentApi.remove(comment.id)
  ElMessage.success('已删除')
  await load()
  emit('changed')
}

onMounted(load)
</script>

<style scoped>
.comments {
  margin-top: 24px;
}

.comments__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.comments__head h3 {
  font-size: 16px;
}

.count {
  color: var(--gc-primary);
  margin-left: 4px;
}

.comments__editor {
  margin-bottom: 22px;
}

.comments__editor-foot,
.reply-editor__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 10px;
}

.comments__login {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  margin-bottom: 20px;
  border: 1px dashed var(--gc-border);
  border-radius: 10px;
}

.comments__list {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.comment {
  display: flex;
  gap: 12px;
}

.avatar {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 15px;
  font-weight: 600;
  color: #fff;
}

.comment__body {
  flex: 1;
  min-width: 0;
}

.comment__head {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: var(--gc-text-dim);
}

.nickname {
  font-size: 13px;
  font-weight: 600;
  color: #c9d3ea;
}

.comment__text {
  margin: 6px 0 4px;
  line-height: 1.7;
  font-size: 14px;
  color: #cfd6e6;
  white-space: pre-wrap;
  word-break: break-word;
}

.comment__actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.reply-editor {
  margin: 8px 0;
}

.children {
  margin-top: 10px;
  padding: 10px 14px;
  background: #101625;
  border-radius: 10px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.child {
  font-size: 13px;
  line-height: 1.7;
  color: #cfd6e6;
}

.child__user {
  color: #a998ff;
}

.child__text {
  word-break: break-word;
}

.child .comment__actions {
  gap: 10px;
  margin-top: 2px;
}
</style>
