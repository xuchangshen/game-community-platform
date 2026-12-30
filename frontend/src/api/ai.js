const AI_BASE = '/api/ai'

function parseBlock(block, handlers) {
  let event = 'message'
  const dataLines = []
  for (const rawLine of block.split('\n')) {
    const line = rawLine.trimEnd()
    if (line.startsWith('event:')) event = line.slice(6).trim()
    else if (line.startsWith('data:')) dataLines.push(line.slice(5).trim())
  }
  if (!dataLines.length) return
  let payload
  try {
    payload = JSON.parse(dataLines.join('\n'))
  } catch {
    return
  }
  if (event === 'sources') handlers.onSources?.(payload)
  else if (event === 'delta') handlers.onDelta?.(payload.delta || '')
  else if (event === 'done') handlers.onDone?.(payload)
  else if (event === 'error') throw new Error(payload.error || 'AI 服务出错')
}

export async function streamChat(
  query,
  handlers = {},
  { top_k = 4, game_name = null, conversation_id = null, signal } = {}
) {
  const resp = await fetch(`${AI_BASE}/api/chat/stream`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ query, game_name, top_k, conversation_id }),
    signal
  })
  if (!resp.ok || !resp.body) {
    let detail = `请求失败（${resp.status}）`
    try {
      const data = await resp.json()
      if (data?.detail) detail = data.detail
    } catch {
      // ignore
    }
    throw new Error(detail)
  }

  const reader = resp.body.getReader()
  const decoder = new TextDecoder('utf-8')
  let buffer = ''
  while (true) {
    const { value, done } = await reader.read()
    if (done) break
    buffer += decoder.decode(value, { stream: true }).replace(/\r\n/g, '\n')
    let idx
    while ((idx = buffer.indexOf('\n\n')) >= 0) {
      const block = buffer.slice(0, idx)
      buffer = buffer.slice(idx + 2)
      if (block.trim()) parseBlock(block, handlers)
    }
  }
  if (buffer.trim()) parseBlock(buffer, handlers)
}

async function postJson(path, body) {
  const resp = await fetch(`${AI_BASE}${path}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  })
  if (!resp.ok) {
    let detail = `请求失败（${resp.status}）`
    try {
      const data = await resp.json()
      if (data?.detail) detail = data.detail
    } catch {
      // ignore
    }
    throw new Error(detail)
  }
  return resp.json()
}

export function agentChat(query, { game_name = null, max_steps = 3 } = {}) {
  return postJson('/api/agent/chat', { query, game_name, max_steps })
}

export function sendFeedback(payload) {
  return postJson('/api/feedback', payload)
}

export function filterCitations(answer, citations = []) {
  const used = new Set()
  const re = /\[(\d+)\]/g
  let m
  while ((m = re.exec(answer || '')) !== null) used.add(Number(m[1]))
  if (!used.size) return []
  return citations.filter((c) => used.has(Number(c.index)))
}
