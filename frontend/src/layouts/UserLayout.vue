<template>
  <div class="layout">
    <header class="header">
      <div class="gc-container header__inner">
        <button class="menu-btn" type="button" aria-label="打开导航菜单" @click="drawer = true">
          <el-icon><Menu /></el-icon>
        </button>

        <router-link to="/" class="logo">
          <span class="logo__mark">星</span>
          <span class="logo__text">星游社<small>GameHub</small></span>
        </router-link>

        <nav class="nav">
          <router-link v-for="item in navs" :key="item.to" :to="item.to" class="nav__item">
            {{ item.label }}
          </router-link>
        </nav>

        <div class="header__right">
          <el-input
            v-model="keyword"
            class="search"
            placeholder="搜索游戏 / 资讯 / 攻略"
            :prefix-icon="Search"
            clearable
            @keyup.enter="goSearch"
          />
          <template v-if="store.isLogin">
            <el-dropdown trigger="click" @command="onCommand">
              <div class="user">
                <span class="user__avatar">{{ initial }}</span>
                <span class="user__name">{{ store.displayName }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item v-if="store.isAdmin" command="admin">管理后台</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button text @click="$router.push('/login')">登录</el-button>
            <el-button type="primary" @click="$router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>

    <main class="main">
      <router-view />
    </main>

    <footer class="footer">
      <div class="gc-container footer__inner">
        <div>
          <strong>星游社 GameHub</strong>
          <p class="gc-dim">面向玩家的游戏资讯、攻略与交流社区 · 毕业设计演示系统</p>
        </div>
        <div class="footer__links">
          <router-link to="/news">资讯</router-link>
          <router-link to="/guides">攻略</router-link>
          <router-link to="/forum">论坛</router-link>
          <router-link to="/ranking">榜单</router-link>
        </div>
      </div>
    </footer>

    <el-drawer v-model="drawer" direction="ltr" size="280px" :with-header="false" class="nav-drawer">
      <div class="drawer__inner">
        <div class="drawer__head">
          <span class="logo__mark">星</span>
          <div>
            <strong>星游社</strong>
            <small>GameHub</small>
          </div>
        </div>

        <el-input
          v-model="keyword"
          placeholder="搜索游戏 / 资讯 / 攻略"
          :prefix-icon="Search"
          clearable
          @keyup.enter="goSearchFromDrawer"
        />

        <nav class="drawer__nav">
          <router-link
            v-for="item in navs"
            :key="item.to"
            :to="item.to"
            @click="drawer = false"
          >
            {{ item.label }}
          </router-link>
        </nav>

        <div class="drawer__actions">
          <template v-if="store.isLogin">
            <el-button plain @click="goDrawerPage('/profile')">个人中心</el-button>
            <el-button v-if="store.isAdmin" plain @click="goDrawerPage('/admin')">管理后台</el-button>
            <el-button text @click="doLogout">退出登录</el-button>
          </template>
          <template v-else>
            <el-button plain @click="goDrawerPage('/login')">登录</el-button>
            <el-button type="primary" @click="goDrawerPage('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </el-drawer>

    <XingyouAssistant />
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Menu, Search } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import XingyouAssistant from '@/components/XingyouAssistant.vue'

const store = useUserStore()
const router = useRouter()
const route = useRoute()
const keyword = ref('')
const drawer = ref(false)

const navs = [
  { label: '首页', to: '/' },
  { label: '资讯', to: '/news' },
  { label: '攻略', to: '/guides' },
  { label: '论坛', to: '/forum' },
  { label: '游戏库', to: '/games' },
  { label: '榜单', to: '/ranking' }
]

const initial = computed(() => (store.displayName || '游').slice(0, 1))

function goSearch() {
  router.push({ name: 'search', query: { keyword: keyword.value.trim() } })
}

function goSearchFromDrawer() {
  drawer.value = false
  goSearch()
}

function goDrawerPage(path) {
  drawer.value = false
  router.push(path)
}

async function doLogout() {
  drawer.value = false
  await store.logout()
  ElMessage.success('已退出登录')
  if (route.path.startsWith('/profile') || route.meta.requiresAuth) {
    router.push('/')
  }
}

async function onCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'admin') {
    router.push('/admin')
  } else if (command === 'logout') {
    await doLogout()
  }
}
</script>

<style scoped>
.layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.header {
  position: sticky;
  top: 0;
  z-index: 30;
  background: rgba(11, 14, 22, 0.86);
  backdrop-filter: blur(14px);
  border-bottom: 1px solid var(--gc-border);
}

.header__inner {
  height: 66px;
  display: flex;
  align-items: center;
  gap: 26px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.logo__mark {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  background: var(--gc-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  color: #fff;
  box-shadow: 0 6px 18px rgba(108, 77, 255, 0.4);
}

.logo__text {
  display: flex;
  flex-direction: column;
  font-size: 16px;
  font-weight: 700;
  line-height: 1.1;
  letter-spacing: 1px;
}

.logo__text small {
  font-size: 10px;
  color: var(--gc-text-dim);
  font-weight: 500;
  letter-spacing: 2px;
}

.nav {
  display: flex;
  gap: 6px;
  flex: 1;
  min-width: 0;
}

.nav__item {
  padding: 7px 14px;
  border-radius: 9px;
  font-size: 14px;
  color: var(--gc-text-soft);
  transition: all 0.2s ease;
  white-space: nowrap;
}

.nav__item:hover {
  color: #fff;
  background: rgba(124, 92, 255, 0.12);
}

.nav__item.router-link-exact-active {
  color: #fff;
  background: var(--gc-primary-soft);
  box-shadow: inset 0 0 0 1px rgba(124, 92, 255, 0.35);
}

.header__right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.search {
  width: 220px;
}

.user {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 10px 4px 4px;
  border-radius: 999px;
  border: 1px solid var(--gc-border);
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
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

.user__name {
  font-size: 13px;
  color: var(--gc-text);
  max-width: 90px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.main {
  flex: 1;
}

.footer {
  border-top: 1px solid var(--gc-border);
  background: #090c14;
  padding: 26px 0;
  font-size: 13px;
}

.footer__inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  flex-wrap: wrap;
}

.footer__inner p {
  margin-top: 6px;
}

.footer__links {
  display: flex;
  gap: 18px;
  color: var(--gc-text-soft);
}

.footer__links a:hover {
  color: var(--gc-primary);
}

.menu-btn {
  display: none;
  width: 36px;
  height: 36px;
  align-items: center;
  justify-content: center;
  flex: none;
  border: 1px solid var(--gc-border);
  border-radius: 10px;
  background: #121828;
  color: var(--gc-text);
  font-size: 18px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.menu-btn:hover {
  color: #fff;
  border-color: rgba(124, 92, 255, 0.5);
  background: rgba(124, 92, 255, 0.14);
}

@media (max-width: 1080px) {
  .search {
    width: 160px;
  }
}

@media (max-width: 900px) {
  .nav {
    display: none;
  }
  .search {
    display: none;
  }
  .menu-btn {
    display: inline-flex;
  }
  .header__inner {
    justify-content: flex-start;
    gap: 12px;
  }
  .logo {
    margin-right: auto;
  }
  .logo__text small {
    display: none;
  }
}

@media (max-width: 420px) {
  .logo__text {
    font-size: 15px;
  }
  .header__right {
    gap: 6px;
  }
}
</style>

<style>
.nav-drawer {
  background: #0f1420;
  border-right: 1px solid var(--gc-border);
}

.nav-drawer .el-drawer__body {
  padding: 0;
}

.nav-drawer .el-drawer__header {
  display: none;
}

.nav-drawer .el-drawer__close-btn {
  color: var(--gc-text-soft);
}

.nav-drawer .drawer__inner {
  display: flex;
  flex-direction: column;
  gap: 18px;
  min-height: 100%;
  padding: 22px 18px;
  box-sizing: border-box;
}

.nav-drawer .drawer__head {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 1px;
}

.nav-drawer .drawer__head small {
  display: block;
  margin-top: 2px;
  font-size: 10px;
  font-weight: 500;
  letter-spacing: 2px;
  color: var(--gc-text-dim);
}

.nav-drawer .drawer__nav {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding-top: 12px;
  border-top: 1px solid var(--gc-border);
}

.nav-drawer .drawer__nav a {
  padding: 11px 12px;
  border-radius: 10px;
  font-size: 15px;
  color: var(--gc-text-soft);
  transition: all 0.2s ease;
}

.nav-drawer .drawer__nav a:hover {
  color: #fff;
  background: rgba(124, 92, 255, 0.12);
}

.nav-drawer .drawer__nav a.router-link-exact-active {
  color: #fff;
  background: var(--gc-primary-soft);
  box-shadow: inset 0 0 0 1px rgba(124, 92, 255, 0.35);
}

.nav-drawer .drawer__actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: auto;
  padding-top: 16px;
  border-top: 1px solid var(--gc-border);
}

.nav-drawer .drawer__actions .el-button + .el-button {
  margin-left: 0;
}
</style>
