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
        <h1>加入玩家社区</h1>
        <p>注册后可以发布攻略与帖子、参与评论互动，收藏喜欢的游戏内容。</p>
        <ul>
          <li>· 创建属于自己的玩家主页</li>
          <li>· 攻略与帖子经审核后公开展示</li>
          <li>· 为游戏打分并留下评价</li>
        </ul>
      </div>

      <p class="auth__tip">注册即表示同意社区规范，请友善交流</p>
    </div>

    <div class="auth__form">
      <div class="form-card">
        <h2>注册账号</h2>
        <p class="gc-muted">填写以下信息完成注册</p>
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="submit">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" placeholder="3-20 位字母、数字或下划线" :prefix-icon="User" />
          </el-form-item>
          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="form.nickname" placeholder="社区中展示的名字" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" placeholder="选填，用于展示联系方式" :prefix-icon="Message" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" show-password placeholder="6-32 位密码" :prefix-icon="Lock" />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirm">
            <el-input v-model="form.confirm" type="password" show-password placeholder="再次输入密码" :prefix-icon="Lock" />
          </el-form-item>
          <el-button type="primary" class="submit" :loading="loading" @click="submit">注册并登录</el-button>
        </el-form>
        <p class="switch">已有账号？<router-link to="/login">返回登录</router-link></p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, Message, User } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const store = useUserStore()
const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', nickname: '', email: '', password: '', confirm: '' })

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度需为 3-20 个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { max: 20, message: '昵称最多 20 个字符', trigger: 'blur' }
  ],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度需为 6-32 位', trigger: 'blur' }
  ],
  confirm: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await store.register({
      username: form.username.trim(),
      nickname: form.nickname.trim(),
      email: form.email.trim(),
      password: form.password
    })
    ElMessage.success('注册成功，欢迎加入星游社')
    router.replace('/')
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
  overflow-y: auto;
}

.form-card {
  width: min(420px, 100%);
  padding: 12px 0;
}

.form-card h2 {
  font-size: 26px;
  margin-bottom: 6px;
}

.form-card > p {
  font-size: 13px;
  margin-bottom: 20px;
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
