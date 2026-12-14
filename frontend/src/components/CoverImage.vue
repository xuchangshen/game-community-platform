<template>
  <div class="cover" :style="coverStyle">
    <img v-if="src && !failed" :src="src" :alt="title" loading="lazy" @error="failed = true" />
    <div v-else class="cover__fallback" :style="fallbackStyle">
      <span class="cover__glyph">{{ glyph }}</span>
      <span v-if="showTitle" class="cover__title gc-clamp-2">{{ title }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'

const props = defineProps({
  src: { type: String, default: '' },
  title: { type: String, default: '星游社' },
  height: { type: Number, default: 160 },
  radius: { type: Number, default: 12 },
  aspect: { type: String, default: '' },
  showTitle: { type: Boolean, default: false }
})

const coverStyle = computed(() => {
  const style = { borderRadius: `${props.radius}px` }
  if (props.aspect) {
    style.aspectRatio = props.aspect
  } else {
    style.height = `${props.height}px`
  }
  return style
})

const failed = ref(false)

watch(
  () => props.src,
  () => {
    failed.value = false
  }
)

const glyph = computed(() => (props.title || '游').replace(/\s+/g, '').slice(0, 4))

const fallbackStyle = computed(() => {
  let hash = 0
  const text = props.title || 'game'
  for (let i = 0; i < text.length; i += 1) {
    hash = (hash * 31 + text.charCodeAt(i)) % 360
  }
  const from = `hsl(${hash}, 62%, 32%)`
  const to = `hsl(${(hash + 58) % 360}, 70%, 18%)`
  return { background: `linear-gradient(135deg, ${from}, ${to})` }
})
</script>

<style scoped>
.cover {
  position: relative;
  width: 100%;
  overflow: hidden;
  background: #101625;
}

.cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.cover__fallback {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 14px;
  text-align: center;
}

.cover__glyph {
  font-size: 26px;
  font-weight: 800;
  letter-spacing: 2px;
  color: rgba(255, 255, 255, 0.88);
  text-shadow: 0 4px 18px rgba(0, 0, 0, 0.35);
}

.cover__title {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.72);
}
</style>
