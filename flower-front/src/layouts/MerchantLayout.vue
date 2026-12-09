<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 进入后台时拉一次最新资料，保证顶栏头像与昵称是最新的
onMounted(() => {
  userStore.fetchProfile().catch(() => {})
})

const menus = [
  { label: '数据看板', path: '/merchant/dashboard', icon: 'DataLine' },
  { label: '商品管理', path: '/merchant/products', icon: 'Goods' },
  { label: '订单管理', path: '/merchant/orders', icon: 'Tickets' },
  { label: '评价管理', path: '/merchant/reviews', icon: 'ChatDotRound' },
  { label: '售后处理', path: '/merchant/after-sales', icon: 'Service' },
  { label: '店铺设置', path: '/merchant/shop', icon: 'Setting' }
]

const activePath = computed(() => route.path)

async function handleLogout() {
  await ElMessageBox.confirm('确定要退出商家后台吗？', '提示', {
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
      <div class="brand" @click="router.push('/merchant/dashboard')">
        <span class="brand-logo">❀</span>
        <span class="brand-name">花间集 · 商家</span>
      </div>
      <el-menu :default-active="activePath" router class="menu">
        <el-menu-item v-for="menu in menus" :key="menu.path" :index="menu.path">
          <el-icon><component :is="menu.icon" /></el-icon>
          <span>{{ menu.label }}</span>
        </el-menu-item>
      </el-menu>
      <div class="shop-card">
        <div class="shop-name">{{ userStore.profile?.shopName || '我的店铺' }}</div>
        <div class="shop-id">商家 ID：{{ userStore.profile?.merchantId || '-' }}</div>
      </div>
    </aside>

    <section class="body">
      <header class="header">
        <div>
          <div class="title">商家中心</div>
          <div class="subtitle">管理店铺商品与订单，处理顾客评价</div>
        </div>
        <div class="header-right">
          <el-avatar :size="30" :src="userStore.profile?.avatar || undefined" class="header-avatar">
            {{ (userStore.displayName || '店').slice(0, 1) }}
          </el-avatar>
          <span class="hello">{{ userStore.displayName }}</span>
          <el-button text @click="router.push('/merchant/shop')">店铺设置</el-button>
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
  padding: 14px;
  border-radius: 12px;
  background: var(--flower-bg);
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

.hello {
  font-size: 13px;
  color: var(--flower-text-secondary);
}

.header-avatar {
  background: var(--flower-primary-light);
  color: var(--flower-primary);
  font-size: 12px;
  font-weight: 600;
}

.content {
  padding: 24px 32px 40px;
}
</style>
