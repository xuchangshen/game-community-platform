import http from './http'

export const authApi = {
  login: (data) => http.post('/auth/login', data),
  register: (data) => http.post('/auth/register', data),
  me: () => http.get('/auth/me'),
  logout: () => http.post('/auth/logout')
}

export const homeApi = {
  get: () => http.get('/home')
}

export const gameApi = {
  categories: () => http.get('/game-categories'),
  list: (params) => http.get('/games', { params }),
  detail: (id) => http.get(`/games/${id}`),
  ratings: (id, params) => http.get(`/games/${id}/ratings`, { params }),
  rate: (id, data) => http.post(`/games/${id}/ratings`, data)
}

export const newsApi = {
  categories: () => http.get('/news-categories'),
  list: (params) => http.get('/news', { params }),
  hot: (limit = 6) => http.get('/news/hot', { params: { limit } }),
  detail: (id) => http.get(`/news/${id}`)
}

export const guideApi = {
  list: (params) => http.get('/guides', { params }),
  detail: (id) => http.get(`/guides/${id}`),
  editData: (id) => http.get(`/guides/${id}/edit`),
  create: (data) => http.post('/guides', data),
  update: (id, data) => http.put(`/guides/${id}`, data),
  remove: (id) => http.delete(`/guides/${id}`)
}

export const postApi = {
  sections: () => http.get('/sections'),
  list: (params) => http.get('/posts', { params }),
  detail: (id) => http.get(`/posts/${id}`),
  editData: (id) => http.get(`/posts/${id}/edit`),
  create: (data) => http.post('/posts', data),
  update: (id, data) => http.put(`/posts/${id}`, data),
  remove: (id) => http.delete(`/posts/${id}`)
}

export const commentApi = {
  list: (targetType, targetId) => http.get('/comments', { params: { targetType, targetId } }),
  add: (data) => http.post('/comments', data),
  remove: (id) => http.delete(`/comments/${id}`)
}

export const interactionApi = {
  toggleLike: (data) => http.post('/interactions/like', data),
  toggleFavorite: (data) => http.post('/interactions/favorite', data),
  status: (targetType, targetId) => http.get('/interactions/status', { params: { targetType, targetId } })
}

export const rankingApi = {
  games: (limit = 10) => http.get('/rankings/games', { params: { limit } }),
  guides: (limit = 10) => http.get('/rankings/guides', { params: { limit } }),
  posts: (limit = 10) => http.get('/rankings/posts', { params: { limit } })
}

export const searchApi = {
  search: (keyword) => http.get('/search', { params: { keyword } })
}

export const userApi = {
  profile: () => http.get('/user/profile'),
  updateProfile: (data) => http.put('/user/profile', data),
  changePassword: (data) => http.put('/user/password', data),
  stats: () => http.get('/user/stats'),
  guides: (params) => http.get('/user/guides', { params }),
  posts: (params) => http.get('/user/posts', { params }),
  comments: (params) => http.get('/user/comments', { params }),
  favorites: (params) => http.get('/user/favorites', { params }),
  likes: (params) => http.get('/user/likes', { params })
}

export const adminApi = {
  dashboard: () => http.get('/admin/dashboard'),
  users: (params) => http.get('/admin/users', { params }),
  updateUser: (id, data) => http.put(`/admin/users/${id}`, data),
  updateUserStatus: (id, status) => http.put(`/admin/users/${id}/status`, { status }),

  games: (params) => http.get('/admin/games', { params }),
  createGame: (data) => http.post('/admin/games', data),
  updateGame: (id, data) => http.put(`/admin/games/${id}`, data),
  removeGame: (id) => http.delete(`/admin/games/${id}`),

  news: (params) => http.get('/admin/news', { params }),
  newsDetail: (id) => http.get(`/admin/news/${id}`),
  createNews: (data) => http.post('/admin/news', data),
  updateNews: (id, data) => http.put(`/admin/news/${id}`, data),
  updateNewsStatus: (id, status) => http.put(`/admin/news/${id}/status`, null, { params: { status } }),
  removeNews: (id) => http.delete(`/admin/news/${id}`),

  guides: (params) => http.get('/admin/guides', { params }),
  auditGuide: (id, data) => http.put(`/admin/guides/${id}/audit`, data),
  posts: (params) => http.get('/admin/posts', { params }),
  auditPost: (id, data) => http.put(`/admin/posts/${id}/audit`, data),
  updatePostFlags: (id, params) => http.put(`/admin/posts/${id}/flags`, null, { params }),
  comments: (params) => http.get('/admin/comments', { params }),
  updateCommentStatus: (id, status) => http.put(`/admin/comments/${id}/status`, null, { params: { status } }),
  auditRecords: (params) => http.get('/admin/audit-records', { params }),

  gameCategories: () => http.get('/admin/game-categories'),
  createGameCategory: (data) => http.post('/admin/game-categories', data),
  updateGameCategory: (id, data) => http.put(`/admin/game-categories/${id}`, data),
  removeGameCategory: (id) => http.delete(`/admin/game-categories/${id}`),

  newsCategories: () => http.get('/admin/news-categories'),
  createNewsCategory: (data) => http.post('/admin/news-categories', data),
  updateNewsCategory: (id, data) => http.put(`/admin/news-categories/${id}`, data),
  removeNewsCategory: (id) => http.delete(`/admin/news-categories/${id}`),

  sections: () => http.get('/admin/sections'),
  createSection: (data) => http.post('/admin/sections', data),
  updateSection: (id, data) => http.put(`/admin/sections/${id}`, data),
  removeSection: (id) => http.delete(`/admin/sections/${id}`),

  banners: () => http.get('/admin/banners'),
  createBanner: (data) => http.post('/admin/banners', data),
  updateBanner: (id, data) => http.put(`/admin/banners/${id}`, data),
  removeBanner: (id) => http.delete(`/admin/banners/${id}`)
}
