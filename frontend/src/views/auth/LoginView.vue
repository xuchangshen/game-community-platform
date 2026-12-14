<template>
  <div class="auth">
    <div class="auth__panel">
      <router-link to="/" class="brand">
        <span class="brand__mark">星</span>
        <div>
          <strong>星游社 · GameHub</strong>
          <small>游戏资讯与玩家社区平台</small>
        </div>
      </router-link>

      <div class="auth__intro">
        <h1>回到你的游戏社区</h1>
        <p>阅读最新资讯、分享攻略心得，与玩家一起讨论正在玩的游戏。</p>
        <ul>
          <li>· 资讯、攻略、论坛内容一站式浏览</li>
          <li>· 点赞、收藏、评论与评分完整互动</li>
          <li>· 创作者与管理员内容审核流程</li>
        </ul>
      </div>

      <p class="auth__tip">如需演示账号，请联系管理员获取</p>
    </div>

    <div class="auth__form">
      <div class="form-card">
        <h2>登录</h2>
        <p class="gc-muted">请输入账号信息继续</p>
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="submit">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" :prefix-icon="User" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" :prefix-icon="Lock" />
          </el-form-item>
          <el-button type="primary" class="submit" :loading="loading" @click="submit">登录</el-button>
        </el-form>
        <p class="switch">还没有账号？<router-link to="/register">立即注册</router-link></p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const store = useUserStore()
const router = useRouter()
const route = useRoute()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await store.login({ username: form.username.trim(), password: form.password })
    ElMessage.success('登录成功')
    const redirect = route.query.redirect
    if (redirect) {
      router.replace(String(redirect))
    } else {
      router.replace(store.isAdmin ? '/admin' : '/')
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
}

.auth__panel {
  padding: 46px 56px;
  background:
    radial-gradient(700px 400px at 20% 10%, rgba(124, 92, 255, 0.35), transparent 60%),
    radial-gradient(600px 340px at 90% 90%, rgba(53, 208, 224, 0.18), transparent 60%),
    #0b0e16;
  border-right: 1px solid var(--gc-border);
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 12px;
}

.brand__mark {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: var(--gc-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 800;
  font-size: 18px;
}

.brand strong {
  display: block;
  font-size: 16px;
}

.brand small {
  font-size: 11px;
  color: var(--gc-text-dim);
  letter-spacing: 1px;
}

.auth__intro h1 {
  font-size: 38px;
  line-height: 1.25;
  margin-bottom: 16px;
}

.auth__intro p {
  color: var(--gc-text-soft);
  line-height: 1.8;
  max-width: 460px;
}

.auth__intro ul {
  margin-top: 26px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  color: var(--gc-text-soft);
  font-size: 14px;
}

.auth__tip {
  font-size: 12px;
  color: var(--gc-text-dim);
}

.auth__form {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #0d111b;
}

.form-card {
  width: min(400px, 100%);
}

.form-card h2 {
  font-size: 26px;
  margin-bottom: 6px;
}

.form-card > p {
  font-size: 13px;
  margin-bottom: 24px;
}

.submit {
  width: 100%;
  height: 42px;
  margin-top: 6px;
}

.switch {
  margin-top: 18px;
  font-size: 13px;
  color: var(--gc-text-soft);
  text-align: center;
}

.switch a {
  color: #b7a6ff;
}

@media (max-width: 900px) {
  .auth {
    grid-template-columns: 1fr;
  }
  .auth__panel {
    display: none;
  }
}
</style>
