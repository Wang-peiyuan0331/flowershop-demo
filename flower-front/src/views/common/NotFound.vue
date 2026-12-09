<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <div class="status-page">
    <div class="code">404</div>
    <h2>这束花好像被风吹走了</h2>
    <p>页面不存在，或者对应路由还没有按当前角色挂载。</p>
    <el-button type="primary" round @click="router.replace('/')">回到首页</el-button>
  </div>
</template>

<style scoped>
.status-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14px;
  padding: 30px;
  text-align: center;
  background: var(--flower-bg);
}

.code {
  font-size: 90px;
  font-weight: 800;
  color: #f1bccb;
  letter-spacing: 6px;
}

h2 {
  margin: 0;
  font-size: 22px;
}

p {
  margin: 0;
  font-size: 13px;
  color: var(--flower-text-secondary);
}
</style>
