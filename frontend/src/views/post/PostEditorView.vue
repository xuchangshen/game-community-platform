<template>
  <div class="gc-page">
    <div class="gc-container narrow">
      <div class="head">
        <div>
          <h1>{{ isEdit ? '编辑帖子' : '发布帖子' }}</h1>
          <p class="gc-muted">帖子提交后进入审核队列，审核通过后展示在论坛对应版块</p>
        </div>
        <el-button @click="$router.back()">返回</el-button>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="gc-panel form">
        <el-form-item label="帖子标题" prop="title">
          <el-input v-model="form.title" maxlength="100" show-word-limit placeholder="清晰描述你想讨论的话题" />
        </el-form-item>
        <el-form-item label="发布版块" prop="sectionId">
          <el-select v-model="form.sectionId" placeholder="请选择版块" class="full">
            <el-option v-for="item in sections" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联游戏（选填）">
          <el-select v-model="form.gameId" placeholder="选择关联游戏" clearable filterable class="full">
            <el-option v-for="game in games" :key="game.id" :label="game.name" :value="game.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="正文" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="12" placeholder="支持分段，使用换行分隔段落" />
        </el-form-item>

        <el-alert
          v-if="isEdit && originalStatus !== 1"
          :title="`当前状态：${statusMeta(originalStatus).label}`"
          :description="originalRemark || '修改后需要重新审核'"
          type="warning"
          :closable="false"
          show-icon
          class="tip"
        />

        <div class="form__foot">
          <el-button @click="$router.back()">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="submit">{{ isEdit ? '保存修改' : '提交审核' }}</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { gameApi, postApi } from '@/api/modules'
import { statusMeta } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const sections = ref([])
const games = ref([])
const submitting = ref(false)
const originalStatus = ref(1)
const originalRemark = ref('')

const isEdit = computed(() => Boolean(route.params.id))

const form = reactive({
  title: '',
  sectionId: null,
  gameId: null,
  content: ''
})

const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度需为 2-100 个字符', trigger: 'blur' }
  ],
  sectionId: [{ required: true, message: '请选择发布版块', trigger: 'change' }],
  content: [{ required: true, message: '请输入正文内容', trigger: 'blur' }]
}

async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      title: form.title.trim(),
      sectionId: form.sectionId,
      gameId: form.gameId || null,
      content: form.content.trim()
    }
    if (isEdit.value) {
      await postApi.update(route.params.id, payload)
      ElMessage.success('已保存，等待管理员审核')
      router.push(`/forum/${route.params.id}`)
    } else {
      const created = await postApi.create(payload)
      ElMessage.success('已提交审核，审核通过后公开展示')
      router.push(`/forum/${created.id}`)
    }
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  const [sectionList, gameList] = await Promise.all([postApi.sections(), gameApi.list({ page: 1, size: 100 })])
  sections.value = sectionList
  games.value = gameList.records
  if (isEdit.value) {
    const detail = await postApi.editData(route.params.id)
    form.title = detail.title
    form.sectionId = detail.sectionId
    form.gameId = detail.gameId
    form.content = detail.content || ''
    originalStatus.value = detail.status
    originalRemark.value = detail.auditRemark || ''
  }
})
</script>

<style scoped>
.narrow {
  max-width: 860px;
}

.head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.head h1 {
  font-size: 26px;
  margin-bottom: 8px;
}

.head p {
  font-size: 13px;
}

.form {
  padding: 26px 28px;
}

.full {
  width: 100%;
}

.tip {
  margin: 6px 0 16px;
}

.form__foot {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 8px;
}
</style>
