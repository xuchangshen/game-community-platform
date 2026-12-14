import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/',
    component: () => import('@/layouts/UserLayout.vue'),
    children: [
      { path: '', name: 'home', component: () => import('@/views/HomeView.vue'), meta: { title: '首页' } },
      { path: 'games', name: 'games', component: () => import('@/views/game/GameListView.vue'), meta: { title: '游戏库' } },
      { path: 'games/:id', name: 'game-detail', component: () => import('@/views/game/GameDetailView.vue'), meta: { title: '游戏详情' } },
      { path: 'news', name: 'news', component: () => import('@/views/news/NewsListView.vue'), meta: { title: '资讯' } },
      { path: 'news/:id', name: 'news-detail', component: () => import('@/views/news/NewsDetailView.vue'), meta: { title: '资讯详情' } },
      { path: 'guides', name: 'guides', component: () => import('@/views/guide/GuideListView.vue'), meta: { title: '攻略' } },
      { path: 'guides/new', name: 'guide-create', component: () => import('@/views/guide/GuideEditorView.vue'), meta: { title: '发布攻略', requiresAuth: true } },
      { path: 'guides/:id', name: 'guide-detail', component: () => import('@/views/guide/GuideDetailView.vue'), meta: { title: '攻略详情' } },
      { path: 'guides/:id/edit', name: 'guide-edit', component: () => import('@/views/guide/GuideEditorView.vue'), meta: { title: '编辑攻略', requiresAuth: true } },
      { path: 'forum', name: 'forum', component: () => import('@/views/post/PostListView.vue'), meta: { title: '玩家论坛' } },
      { path: 'forum/new', name: 'post-create', component: () => import('@/views/post/PostEditorView.vue'), meta: { title: '发布帖子', requiresAuth: true } },
      { path: 'forum/:id', name: 'post-detail', component: () => import('@/views/post/PostDetailView.vue'), meta: { title: '帖子详情' } },
      { path: 'forum/:id/edit', name: 'post-edit', component: () => import('@/views/post/PostEditorView.vue'), meta: { title: '编辑帖子', requiresAuth: true } },
      { path: 'ranking', name: 'ranking', component: () => import('@/views/RankingView.vue'), meta: { title: '热门榜单' } },
      { path: 'search', name: 'search', component: () => import('@/views/SearchView.vue'), meta: { title: '全站搜索' } },
      { path: 'profile', name: 'profile', component: () => import('@/views/ProfileView.vue'), meta: { title: '个人中心', requiresAuth: true } }
    ]
  },
  { path: '/login', name: 'login', component: () => import('@/views/auth/LoginView.vue'), meta: { title: '登录' } },
  { path: '/register', name: 'register', component: () => import('@/views/auth/RegisterView.vue'), meta: { title: '注册' } },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', name: 'admin-dashboard', component: () => import('@/views/admin/DashboardView.vue'), meta: { title: '数据概览' } },
      { path: 'users', name: 'admin-users', component: () => import('@/views/admin/UserManageView.vue'), meta: { title: '用户管理' } },
      { path: 'games', name: 'admin-games', component: () => import('@/views/admin/GameManageView.vue'), meta: { title: '游戏管理' } },
      { path: 'news', name: 'admin-news', component: () => import('@/views/admin/NewsManageView.vue'), meta: { title: '资讯管理' } },
      { path: 'audit', name: 'admin-audit', component: () => import('@/views/admin/AuditManageView.vue'), meta: { title: '内容审核' } },
      { path: 'comments', name: 'admin-comments', component: () => import('@/views/admin/CommentManageView.vue'), meta: { title: '评论管理' } },
      { path: 'config', name: 'admin-config', component: () => import('@/views/admin/ConfigManageView.vue'), meta: { title: '基础配置' } }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('@/views/NotFoundView.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  const store = useUserStore()
  if (to.meta.requiresAuth && !store.isLogin) {
    ElMessage.warning('请先登录')
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.meta.requiresAdmin && !store.isAdmin) {
    ElMessage.error('需要管理员权限')
    return { name: 'home' }
  }
  return true
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} · 星游社` : '星游社 · 游戏资讯与玩家社区'
})

export default router
