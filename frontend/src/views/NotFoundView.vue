<template>
  <div class="nf">
    <div class="nf__card">
      <div class="nf__code">404</div>
      <h1>页面不存在</h1>
      <p class="nf__desc">你访问的页面可能已被删除、修改了名称，或者链接地址有误。</p>
      <p class="nf__path">当前路径：{{ route.fullPath }}</p>
      <div class="nf__actions">
        <el-button type="primary" round @click="router.push('/')">返回首页</el-button>
        <el-button plain round @click="router.push('/games')">去游戏库</el-button>
        <el-button text @click="router.back()">返回上一页</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
</script>

<style scoped>
.nf {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 24px;
  background:
    radial-gradient(900px 420px at 20% 0%, rgba(124, 92, 255, 0.22), transparent 60%),
    radial-gradient(700px 360px at 90% 20%, rgba(53, 208, 224, 0.12), transparent 55%),
    var(--gc-bg);
}

.nf__card {
  width: min(560px, 100%);
  text-align: center;
  padding: 44px 36px;
  border-radius: 20px;
  border: 1px solid var(--gc-border);
  background: rgba(21, 27, 43, 0.86);
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.45);
}

.nf__code {
  font-size: 88px;
  font-weight: 900;
  line-height: 1;
  letter-spacing: 6px;
  background: var(--gc-gradient);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.nf__card h1 {
  margin-top: 14px;
  font-size: 24px;
  font-weight: 700;
}

.nf__desc {
  margin-top: 12px;
  font-size: 14px;
  line-height: 1.8;
  color: var(--gc-text-soft);
}

.nf__path {
  margin-top: 8px;
  font-size: 12px;
  color: var(--gc-text-dim);
  word-break: break-all;
}

.nf__actions {
  margin-top: 28px;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.nf__actions :deep(.el-button + .el-button) {
  margin-left: 0;
}

@media (max-width: 520px) {
  .nf__card {
    padding: 34px 20px;
  }
  .nf__code {
    font-size: 64px;
    letter-spacing: 4px;
  }
  .nf__card h1 {
    font-size: 20px;
  }
  .nf__actions {
    flex-direction: column;
  }
  .nf__actions :deep(.el-button) {
    width: 100%;
  }
}
</style>
