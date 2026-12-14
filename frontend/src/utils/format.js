export function formatDateTime(value) {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value).replace('T', ' ').slice(0, 16)
  const pad = (n) => String(n).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

export function formatDate(value) {
  if (!value) return '-'
  return String(value).slice(0, 10)
}

export function fromNow(value) {
  if (!value) return '-'
  const time = new Date(value).getTime()
  if (Number.isNaN(time)) return '-'
  const diff = Math.max(0, Date.now() - time)
  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour
  if (diff < minute) return '刚刚'
  if (diff < hour) return `${Math.floor(diff / minute)} 分钟前`
  if (diff < day) return `${Math.floor(diff / hour)} 小时前`
  if (diff < 30 * day) return `${Math.floor(diff / day)} 天前`
  return formatDate(value)
}

export const CONTENT_STATUS = {
  0: { label: '待审核', type: 'warning' },
  1: { label: '已发布', type: 'success' },
  2: { label: '已驳回', type: 'danger' },
  3: { label: '已下架', type: 'info' }
}

export const NEWS_STATUS = {
  0: { label: '草稿', type: 'info' },
  1: { label: '已发布', type: 'success' },
  2: { label: '已下架', type: 'warning' }
}

export const TARGET_LABEL = {
  NEWS: '资讯',
  GUIDE: '攻略',
  POST: '帖子'
}

export function statusMeta(status, isNews = false) {
  const map = isNews ? NEWS_STATUS : CONTENT_STATUS
  return map[status] || { label: '未知', type: 'info' }
}

export function paragraphs(content) {
  if (!content) return []
  return String(content)
    .split(/\r?\n+/)
    .map((item) => item.trim())
    .filter(Boolean)
}

export function excerpt(text, length = 80) {
  if (!text) return ''
  const plain = String(text).replace(/\s+/g, ' ').trim()
  return plain.length > length ? `${plain.slice(0, length)}…` : plain
}

export function formatScore(score) {
  if (score === null || score === undefined || score === '') return '暂无'
  return Number(score).toFixed(1)
}
