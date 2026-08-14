<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()
</script>

<template>
  <div class="not-found">
    <div class="code">404</div>
    <p>页面走丢了~</p>
    <el-button type="primary" @click="router.push('/')">返回首页</el-button>
  </div>
</template>

<style scoped>
.not-found {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
}
.code {
  font-size: 80px;
  font-weight: 800;
  color: var(--brand);
}
.not-found p {
  color: var(--text-secondary);
  margin: 8px 0 20px;
}
</style>
