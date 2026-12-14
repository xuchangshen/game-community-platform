import { defineStore } from 'pinia'
import { authApi } from '@/api/modules'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem('gc_user') || 'null')
  } catch {
    return null
  }
}

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('gc_token') || '',
    user: readUser()
  }),
  getters: {
    isLogin: (state) => Boolean(state.token),
    isAdmin: (state) => state.user?.role === 'ADMIN',
    displayName: (state) => state.user?.nickname || state.user?.username || '游客'
  },
  actions: {
    setSession(data) {
      this.token = data.token
      this.user = data.user
      localStorage.setItem('gc_token', data.token)
      localStorage.setItem('gc_user', JSON.stringify(data.user))
    },
    setUser(user) {
      this.user = user
      localStorage.setItem('gc_user', JSON.stringify(user))
    },
    async login(form) {
      const data = await authApi.login(form)
      this.setSession(data)
      return data
    },
    async register(form) {
      const data = await authApi.register(form)
      this.setSession(data)
      return data
    },
    async fetchMe() {
      if (!this.token) return null
      const user = await authApi.me()
      this.setUser(user)
      return user
    },
    async logout() {
      try {
        await authApi.logout()
      } catch {
        // 忽略退出接口异常，前端状态仍需清理
      }
      this.token = ''
      this.user = null
      localStorage.removeItem('gc_token')
      localStorage.removeItem('gc_user')
    }
  }
})
