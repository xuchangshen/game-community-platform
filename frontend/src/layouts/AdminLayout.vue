<template>
  <div class="admin">
    <aside class="aside">
      <div class="brand">
        <span class="brand__mark">星</span>
        <div>
          <strong>星游社</strong>
          <small>管理后台</small>
        </div>
      </div>

      <el-menu :default-active="route.path" router class="menu">
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataLine /></el-icon><span>数据概览</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon><span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/games">
          <el-icon><Monitor /></el-icon><span>游戏管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/news">
          <el-icon><Document /></el-icon><span>资讯管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/audit">
          <el-icon><Stamp /></el-icon><span>内容审核</span>
        </el-menu-item>
        <el-menu-item index="/admin/comments">
          <el-icon><ChatDotSquare /></el-icon><span>评论管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/config">
          <el-icon><Setting /></el-icon><span>基础配置</span>
        </el-menu-item>
      </el-menu>

      <div class="aside__foot">
        <router-link to="/" class="back">← 返回前台</router-link>
      </div>
    </aside>

    <div class="body">
      <header class="topbar">
        <div>
          <h1>{{ route.meta.title }}</h1>
          <p class="gc-dim">星游社内容运营与社区治理</p>
        </div>
        <el-dropdown trigger="click" @command="onCommand">
          <div class="user">
            <span class="user__avatar">{{ initial }}</span>
            <span>{{ store.displayName }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="site">返回前台</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </header>

      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const store = useUserStore()
const route = useRoute()
const router = useRouter()

const initial = computed(() => (store.displayName || '管').slice(0, 1))

async function onCommand(command) {
  if (command === 'site') {
    router.push('/')
  } else if (command === 'logout') {
    await store.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}
</script>

<style scoped>
.admin {
  display: flex;
  min-height: 100vh;
}

.aside {
  width: 224px;
  flex-shrink: 0;
  background: #0a0d16;
  border-right: 1px solid var(--gc-border);
  display: flex;
  flex-direction: column;
  position: sticky;
  top: 0;
  height: 100vh;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px 18px;
  border-bottom: 1px solid var(--gc-border);
}

.brand__mark {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  background: var(--gc-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 800;
}

.brand strong {
  display: block;
  font-size: 15px;
}

.brand small {
  font-size: 11px;
  color: var(--gc-text-dim);
  letter-spacing: 2px;
}

.menu {
  border-right: none;
  background: transparent;
  padding: 10px;
  flex: 1;
}

.menu :deep(.el-menu-item) {
  border-radius: 9px;
  margin-bottom: 4px;
  height: 44px;
  color: var(--gc-text-soft);
}

.menu :deep(.el-menu-item.is-active) {
  background: var(--gc-primary-soft);
  color: #d6ccff;
}

.aside__foot {
  padding: 16px 18px;
  border-top: 1px solid var(--gc-border);
  font-size: 13px;
}

.back {
  color: var(--gc-text-soft);
}

.back:hover {
  color: var(--gc-primary);
}

.body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.topbar {
  height: 76px;
  padding: 0 28px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--gc-border);
  background: rgba(11, 14, 22, 0.7);
  position: sticky;
  top: 0;
  z-index: 10;
  backdrop-filter: blur(10px);
}

.topbar h1 {
  font-size: 19px;
}

.topbar p {
  font-size: 12px;
  margin-top: 4px;
}

.user {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  cursor: pointer;
  padding: 5px 12px 5px 5px;
  border: 1px solid var(--gc-border);
  border-radius: 999px;
  background: #121828;
}

.user__avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: var(--gc-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 600;
}

.content {
  padding: 24px 28px 48px;
}
</style>
