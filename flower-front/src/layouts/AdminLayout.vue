<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const menus = [
  { label: '数据看板', path: '/admin/dashboard', icon: 'DataLine' },
  { label: '分类管理', path: '/admin/categories', icon: 'Grid' },
  { label: '商品管理', path: '/admin/products', icon: 'Goods' },
  { label: '轮播图管理', path: '/admin/banners', icon: 'Picture' },
  { label: '公告管理', path: '/admin/notices', icon: 'Bell' },
  { label: '订单管理', path: '/admin/orders', icon: 'Tickets' },
  { label: '用户管理', path: '/admin/users', icon: 'User' },
  { label: '商家管理', path: '/admin/merchants', icon: 'Shop' },
  { label: '操作日志', path: '/admin/operation-logs', icon: 'Document' },
  { label: '个人资料', path: '/admin/profile', icon: 'Avatar' }
]

const activePath = computed(() => route.path)

async function handleLogout() {
  await ElMessageBox.confirm('确定要退出平台后台吗？', '提示', {
    confirmButtonText: '退出',
    cancelButtonText: '取消',
    type: 'warning'
  }).catch(() => 'cancel')
  await userStore.logout()
  router.replace('/login')
}
</script>

<template>
  <div class="admin-shell">
    <aside class="aside">
      <div class="brand" @click="router.push('/admin/dashboard')">
        <span class="brand-logo">❀</span>
        <span class="brand-name">花间集 · 平台</span>
      </div>
      <el-menu :default-active="activePath" router class="menu">
        <el-menu-item v-for="menu in menus" :key="menu.path" :index="menu.path">
          <el-icon><component :is="menu.icon" /></el-icon>
          <span>{{ menu.label }}</span>
        </el-menu-item>
      </el-menu>
      <div class="shop-card" @click="router.push('/admin/profile')">
        <el-avatar :size="28" :src="userStore.profile?.avatar || undefined" class="shop-avatar">
          {{ (userStore.profile?.nickname || '管').slice(0, 1) }}
        </el-avatar>
        <div class="shop-meta">
          <div class="shop-name">{{ userStore.displayName }}</div>
          <div class="shop-id">点击编辑个人资料</div>
        </div>
      </div>
    </aside>

    <section class="body">
      <header class="header">
        <div>
          <div class="title">平台管理中心</div>
          <div class="subtitle">分类、商品、订单、用户与操作审计的全局管理</div>
        </div>
        <div class="header-right">
          <el-avatar
            :size="34"
            :src="userStore.profile?.avatar || undefined"
            class="header-avatar"
            @click="router.push('/admin/profile')"
          >
            {{ (userStore.profile?.nickname || '管').slice(0, 1) }}
          </el-avatar>
          <span class="hello">{{ userStore.profile?.username }}</span>
          <el-button text @click="router.push('/admin/profile')">个人资料</el-button>
          <el-button text @click="handleLogout">退出登录</el-button>
        </div>
      </header>
      <div class="content">
        <router-view />
      </div>
    </section>
  </div>
</template>

<style scoped>
.admin-shell {
  min-height: 100vh;
  display: flex;
}

.aside {
  width: 232px;
  flex-shrink: 0;
  background: #fff;
  border-right: 1px solid var(--flower-border);
  display: flex;
  flex-direction: column;
}

.brand {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 22px 20px 16px;
  cursor: pointer;
}

.brand-logo {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #f7c6d5, #d94f72);
  color: #fff;
}

.brand-name {
  font-weight: 700;
  letter-spacing: 1px;
  color: var(--flower-primary);
}

.menu {
  border-right: none;
  flex: 1;
}

.shop-card {
  margin: 14px;
  padding: 12px 14px;
  border-radius: 12px;
  background: var(--flower-bg);
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: background 0.2s;
}

.shop-card:hover {
  background: var(--flower-primary-light);
}

.shop-avatar {
  background: var(--flower-primary-light);
  color: var(--flower-primary);
  font-weight: 600;
  flex-shrink: 0;
}

.shop-meta {
  min-width: 0;
}

.shop-name {
  font-size: 14px;
  font-weight: 600;
}

.shop-id {
  margin-top: 6px;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.body {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 32px;
  background: #fff;
  border-bottom: 1px solid var(--flower-border);
}

.title {
  font-size: 18px;
  font-weight: 600;
}

.subtitle {
  font-size: 12px;
  color: var(--flower-text-secondary);
  margin-top: 4px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-avatar {
  background: var(--flower-primary-light);
  color: var(--flower-primary);
  font-weight: 600;
  cursor: pointer;
  border: 2px solid #fff;
  box-shadow: 0 0 0 1px var(--flower-border);
}

.hello {
  font-size: 13px;
  color: var(--flower-text-secondary);
}

.content {
  padding: 24px 32px 40px;
}
</style>
