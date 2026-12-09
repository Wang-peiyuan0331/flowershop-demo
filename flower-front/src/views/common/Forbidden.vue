<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

function goHome() {
  router.replace(userStore.isLogin ? userStore.homePath : '/login')
}
</script>

<template>
  <div class="status-page">
    <div class="code">403</div>
    <h2>这个区域不属于你的角色</h2>
    <p>顾客只能访问商城前台，商家进入商家后台，平台管理员进入管理中心。<br />接口层同样做了角色校验，越权请求会被后端拒绝。</p>
    <el-button type="primary" round @click="goHome">回到我的首页</el-button>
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
  line-height: 1.9;
  color: var(--flower-text-secondary);
}
</style>
