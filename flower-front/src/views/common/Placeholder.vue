<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const title = computed(() => route.meta?.title || '页面')
const desc = computed(() => route.meta?.desc || '该页面正在开发中')
</script>

<template>
  <div class="page-card placeholder">
    <div class="icon">❀</div>
    <h2>{{ title }}</h2>
    <p class="desc">{{ desc }}</p>
    <div class="status">下一步实现 · 当前已完成登录、注册与三角色路由隔离</div>
    <div class="actions">
      <el-button type="primary" round @click="router.push(userStore.homePath)">回到首页</el-button>
      <el-button round @click="router.back()">返回上一页</el-button>
    </div>
  </div>
</template>

<style scoped>
.placeholder {
  padding: 60px 30px;
  text-align: center;
}

.icon {
  font-size: 46px;
  color: #eab4c4;
}

h2 {
  margin: 14px 0 10px;
  font-size: 22px;
}

.desc {
  margin: 0 auto;
  max-width: 560px;
  font-size: 13.5px;
  line-height: 1.9;
  color: var(--flower-text-secondary);
}

.status {
  display: inline-block;
  margin-top: 22px;
  padding: 8px 16px;
  border-radius: 999px;
  font-size: 12px;
  color: #9c5d70;
  background: #fff5f7;
  border: 1px dashed #f0c3cf;
}

.actions {
  margin-top: 26px;
  display: flex;
  gap: 12px;
  justify-content: center;
}
</style>
