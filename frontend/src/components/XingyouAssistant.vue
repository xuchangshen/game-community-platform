<template>
  <div class="xy-assistant">
    <transition name="xy-pop">
      <section v-if="open" class="xy-panel">
        <header class="xy-header">
          <div class="xy-title">
            <span class="xy-avatar">星</span>
            <div>
              <strong>小星助手</strong>
              <small>{{ mode === 'agent' ? 'Agent 深度检索（单轮）' : conversationId ? '多轮对话中，可继续追问' : '基于星游社站内资料回答' }}</small>
            </div>
          </div>
          <div class="xy-header__actions">
            <button type="button" :disabled="loading" @click="clearChat">新对话</button>
            <button type="button" aria-label="关闭" @click="open = false">×</button>
          </div>
        </header>

        <div class="xy-mode">
          <button type="button" :class="{ active: mode === 'rag' }" :disabled="loading" @click="mode = 'rag'">
            快速问答
          </button>
          <button type="button" :class="{ active: mode === 'agent' }" :disabled="loading" @click="mode = 'agent'">
            深度检索
          </button>
        </div>

        <div ref="listRef" class="xy-messages">
          <div v-if="!messages.length" class="xy-welcome">
            <p>你好，我是小星。可以问我攻略、资讯、游戏评分和平台，我只依据星游社站内资料回答，并给出出处。连续提问时可以直接说「那它的评分呢？」。</p>
            <button v-for="q in suggestions" :key="q" type="button" class="xy-suggest" @click="ask(q)">
              {{ q }}
            </button>
          </div>

          <div v-for="(m, i) in messages" :key="i" class="xy-msg" :class="m.role">
            <div class="xy-bubble" :class="{ error: m.error }">
              {{ m.content || (m.loading ? '小星正在思考…' : '') }}
            </div>

            <div v-if="m.role === 'assistant' && !m.loading" class="xy-meta">
              <span v-if="m.latency_ms">{{ (m.latency_ms / 1000).toFixed(1) }}s</span>
              <span v-if="m.tools && m.tools.length">工具：{{ m.tools.join('、') }}</span>
              <template v-if="m.trace_id">
                <button type="button" :class="{ active: m.feedback === 'up' }" :disabled="!!m.feedback" @click="rate(m, 'up')">
                  👍 有用
                </button>
                <button type="button" :class="{ active: m.feedback === 'down' }" :disabled="!!m.feedback" @click="rate(m, 'down')">
                  👎 没用
                </button>
                <span v-if="m.feedback">已反馈</span>
              </template>
            </div>

            <div v-if="m.role === 'assistant' && m.citations && m.citations.length" class="xy-sources">
              <a
                v-for="c in m.citations"
                :key="c.doc_id"
                class="xy-source"
                href="javascript:;"
                @click.prevent="openSource(c)"
              >
                <span class="xy-source__tag">{{ typeLabel(c.source_type) }}</span>
                <span class="xy-source__title">[{{ c.index }}] {{ c.title }}</span>
              </a>
            </div>
          </div>
        </div>

        <footer class="xy-input">
          <textarea
            v-model="input"
            rows="1"
            maxlength="500"
            placeholder="问问小星：攻略、资讯或游戏资料…"
            :disabled="loading"
            @keydown.enter.exact="onEnter"
          />
          <button type="button" class="xy-send" :disabled="loading || !input.trim()" @click="ask()">
            {{ loading ? '…' : '发送' }}
          </button>
        </footer>
      </section>
    </transition>

    <button type="button" class="xy-trigger" @click="open = !open">
      {{ open ? '收起小星' : '问小星' }}
    </button>
  </div>
</template>

<script setup>
import { nextTick, ref } from 'vue'
import { useRouter } from 'vue-router'
import { agentChat, filterCitations, sendFeedback, streamChat } from '@/api/ai'

const router = useRouter()
const open = ref(false)
const mode = ref('rag')
const input = ref('')
const loading = ref(false)
const messages = ref([])
const conversationId = ref(null)
const listRef = ref(null)

function newConversationId() {
  return `web-${Date.now().toString(36)}-${Math.random().toString(36).slice(2, 10)}`
}

const suggestions = [
  '艾尔登法环新手开荒生命值点到多少？',
  '最近星露谷物语有什么新闻？',
  '黑神话悟空支持哪些平台，评分多少？'
]

const TYPE_LABELS = { game: '游戏', news: '资讯', guide: '攻略', post: '帖子' }

function typeLabel(t) {
  return TYPE_LABELS[t] || '资料'
}

function scrollToBottom() {
  nextTick(() => {
    const el = listRef.value
    if (el) el.scrollTop = el.scrollHeight
  })
}

function clearChat() {
  if (loading.value) return
  messages.value = []
  // 开新会话，避免下一轮继续沿用旧上下文
  conversationId.value = null
}

function onEnter(e) {
  if (e.isComposing) return
  e.preventDefault()
  ask()
}

function openSource(c) {
  if (!c || !c.url) return
  router.push(c.url)
  if (window.innerWidth < 640) open.value = false
}

async function ask(text) {
  const q = (text ?? input.value).trim()
  if (!q || loading.value) return

  const currentMode = mode.value
  input.value = ''

  messages.value.push({ role: 'user', content: q })
  messages.value.push({
    role: 'assistant',
    content: '',
    citations: [],
    trace: [],
    tools: [],
    trace_id: '',
    latency_ms: 0,
    feedback: null,
    loading: true,
    error: false,
    mode: currentMode,
    query: q
  })
  const msg = messages.value[messages.value.length - 1]
  loading.value = true
  scrollToBottom()

  try {
    if (currentMode === 'agent') {
      const data = await agentChat(q)
      msg.content = data.answer || ''
      msg.citations = filterCitations(msg.content, data.citations || [])
      msg.trace = data.trace || []
      msg.tools = [...new Set(msg.trace.map((t) => t.tool).filter(Boolean))]
      msg.trace_id = data.trace_id || ''
      msg.latency_ms = data.latency_ms || 0
    } else {
      let sources = []
      if (!conversationId.value) conversationId.value = newConversationId()
      await streamChat(
        q,
        {
          onSources: (list) => {
            sources = list || []
          },
          onDelta: (delta) => {
            msg.content += delta
            scrollToBottom()
          },
          onDone: (data) => {
            msg.citations = filterCitations(msg.content, sources)
            msg.trace_id = data.trace_id || ''
            msg.latency_ms = data.latency_ms || 0
          }
        },
        { conversation_id: conversationId.value }
      )
      if (!msg.content) msg.content = '小星暂时没有返回内容，请稍后再试。'
    }
  } catch (err) {
    msg.error = true
    msg.content = msg.content || `抱歉，小星暂时无法回答：${err?.message || '网络异常'}`
  } finally {
    msg.loading = false
    loading.value = false
    scrollToBottom()
  }
}

async function rate(msg, rating) {
  if (!msg.trace_id || msg.feedback) return
  msg.feedback = rating
  try {
    await sendFeedback({
      trace_id: msg.trace_id,
      rating,
      query: msg.query || '',
      answer: msg.content || ''
    })
  } catch {
    msg.feedback = null
  }
}
</script>

<style scoped>
.xy-trigger {
  position: fixed;
  right: 24px;
  bottom: 24px;
  z-index: 1900;
  height: 48px;
  padding: 0 20px;
  border: none;
  border-radius: 999px;
  background: var(--gc-gradient);
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 10px 28px rgba(77, 139, 255, 0.45);
  transition: transform 0.2s ease;
}

.xy-trigger:hover {
  transform: translateY(-2px);
}

.xy-panel {
  position: fixed;
  right: 24px;
  bottom: 84px;
  z-index: 1900;
  width: 384px;
  max-width: calc(100vw - 32px);
  height: min(600px, calc(100vh - 120px));
  display: flex;
  flex-direction: column;
  background: var(--gc-bg-soft);
  border: 1px solid var(--gc-border);
  border-radius: var(--gc-radius);
  box-shadow: var(--gc-shadow);
  overflow: hidden;
}

.xy-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 12px 14px;
  background: var(--gc-card);
  border-bottom: 1px solid var(--gc-border);
}

.xy-title {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.xy-title strong {
  display: block;
  font-size: 14px;
  color: var(--gc-text);
}

.xy-title small {
  display: block;
  margin-top: 2px;
  font-size: 11px;
  color: var(--gc-text-dim);
}

.xy-avatar {
  flex: none;
  width: 32px;
  height: 32px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  background: var(--gc-gradient);
  color: #fff;
  font-weight: 700;
}

.xy-header__actions {
  display: flex;
  gap: 6px;
}

.xy-header__actions button {
  border: 1px solid var(--gc-border);
  background: transparent;
  color: var(--gc-text-soft);
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 8px;
  cursor: pointer;
}

.xy-header__actions button:hover:not(:disabled) {
  color: #fff;
  border-color: var(--gc-primary);
}

.xy-header__actions button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.xy-mode {
  display: flex;
  gap: 6px;
  padding: 8px 12px;
  border-bottom: 1px solid var(--gc-border);
}

.xy-mode button {
  flex: 1;
  padding: 6px 0;
  border-radius: 8px;
  border: 1px solid var(--gc-border);
  background: transparent;
  color: var(--gc-text-soft);
  font-size: 12px;
  cursor: pointer;
}

.xy-mode button.active {
  background: var(--gc-primary-soft);
  border-color: var(--gc-primary);
  color: #fff;
}

.xy-mode button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.xy-messages {
  flex: 1;
  overflow-y: auto;
  padding: 14px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.xy-welcome {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 4px 2px;
}

.xy-welcome p {
  margin: 0;
  font-size: 13px;
  line-height: 1.7;
  color: var(--gc-text-soft);
}

.xy-suggest {
  text-align: left;
  padding: 9px 12px;
  border-radius: 10px;
  border: 1px solid var(--gc-border);
  background: var(--gc-card);
  color: var(--gc-text);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.xy-suggest:hover {
  border-color: var(--gc-primary);
  color: #fff;
}

.xy-msg {
  display: flex;
  flex-direction: column;
  max-width: 92%;
}

.xy-msg.user {
  align-self: flex-end;
  align-items: flex-end;
}

.xy-msg.assistant {
  align-self: flex-start;
}

.xy-bubble {
  padding: 10px 12px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.65;
  white-space: pre-wrap;
  word-break: break-word;
}

.xy-msg.user .xy-bubble {
  background: var(--gc-gradient);
  color: #fff;
  border-bottom-right-radius: 4px;
}

.xy-msg.assistant .xy-bubble {
  background: var(--gc-card);
  border: 1px solid var(--gc-border);
  color: var(--gc-text);
  border-bottom-left-radius: 4px;
}

.xy-bubble.error {
  border-color: rgba(255, 99, 99, 0.5);
  color: #ff9b9b;
}

.xy-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-top: 6px;
  font-size: 11px;
  color: var(--gc-text-dim);
}

.xy-meta button {
  border: none;
  background: none;
  padding: 0;
  color: var(--gc-text-dim);
  font-size: 11px;
  cursor: pointer;
}

.xy-meta button:hover:not(:disabled),
.xy-meta button.active {
  color: var(--gc-primary);
}

.xy-meta button:disabled {
  cursor: default;
}

.xy-sources {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-top: 8px;
  width: 100%;
}

.xy-source {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 8px;
  border-radius: 8px;
  background: rgba(124, 92, 255, 0.08);
  border: 1px solid rgba(124, 92, 255, 0.2);
  color: var(--gc-text-soft);
  font-size: 12px;
  text-decoration: none;
}

.xy-source:hover {
  color: #fff;
  border-color: var(--gc-primary);
}

.xy-source__tag {
  flex: none;
  padding: 1px 5px;
  border-radius: 4px;
  background: var(--gc-primary-soft);
  color: var(--gc-primary);
  font-size: 11px;
}

.xy-source__title {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.xy-input {
  display: flex;
  gap: 8px;
  padding: 10px 12px;
  border-top: 1px solid var(--gc-border);
  background: var(--gc-bg-soft);
}

.xy-input textarea {
  flex: 1;
  resize: none;
  min-height: 40px;
  max-height: 96px;
  padding: 9px 10px;
  border-radius: 10px;
  border: 1px solid var(--gc-border);
  background: var(--gc-card);
  color: var(--gc-text);
  font: inherit;
  font-size: 13px;
  line-height: 1.5;
  outline: none;
}

.xy-input textarea:focus {
  border-color: var(--gc-primary);
}

.xy-send {
  flex: none;
  width: 56px;
  border: none;
  border-radius: 10px;
  background: var(--gc-gradient);
  color: #fff;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
}

.xy-send:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.xy-pop-enter-active,
.xy-pop-leave-active {
  transition: all 0.18s ease;
}

.xy-pop-enter-from,
.xy-pop-leave-to {
  opacity: 0;
  transform: translateY(8px);
}

@media (max-width: 640px) {
  .xy-panel {
    right: 16px;
    bottom: 80px;
    width: calc(100vw - 32px);
    height: min(560px, calc(100vh - 110px));
  }

  .xy-trigger {
    right: 16px;
    bottom: 16px;
  }
}
</style>
