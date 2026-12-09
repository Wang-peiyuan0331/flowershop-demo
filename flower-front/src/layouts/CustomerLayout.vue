<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const navs = [
  { label: '首页', path: '/' },
  { label: '全部鲜花', path: '/products' },
  { label: '公告', path: '/notices' },
  { label: '购物车', path: '/cart' },
  { label: '我的订单', path: '/orders' },
  { label: '我的收藏', path: '/favorites' }
]

const activePath = computed(() => route.path)

/** 商品详情页也算在「全部鲜花」这个入口下 */
function isActive(item) {
  if (item.path === '/products') {
    return route.path === '/products' || route.path.startsWith('/product/')
  }
  return activePath.value === item.path
}

async function handleLogout() {
  await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '退出',
    cancelButtonText: '再逛逛',
    type: 'warning'
  }).catch(() => 'cancel')
  await userStore.logout()
  cartStore.reset()
  router.replace('/login')
}

onMounted(() => cartStore.refresh())
</script>

<template>
  <div class="customer-layout">
    <header class="topbar">
      <div class="brand" @click="router.push('/')">
        <span class="brand-logo">❀</span>
        <div>
          <div class="brand-name">花间集</div>
          <div class="brand-slogan">一束花，一句话</div>
        </div>
      </div>

      <nav class="navs">
        <router-link
          v-for="item in navs"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          :class="{ active: isActive(item) }"
        >
          {{ item.label }}
          <span v-if="item.path === '/cart' && cartStore.count" class="cart-count">{{ cartStore.count }}</span>
        </router-link>
      </nav>

      <div class="user-area">
        <span class="hello">Hi，{{ userStore.displayName }}</span>
        <el-dropdown trigger="click">
          <span class="avatar">
            <img v-if="userStore.profile?.avatar" :src="userStore.profile.avatar" alt="头像" />
            <template v-else>{{ (userStore.displayName || '客').slice(0, 1) }}</template>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="router.push('/profile')">个人中心</el-dropdown-item>
              <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>

    <main class="main">
      <router-view />
    </main>

    <footer class="footer">花间集 · 鲜花电商演示系统 · Spring Boot 3 + Vue 3</footer>
  </div>
</template>

<style scoped>
.customer-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.topbar {
  position: sticky;
  top: 0;
  z-index: 20;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 14px 40px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--flower-border);
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.brand-logo {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #f7c6d5, #d94f72);
  color: #fff;
  font-size: 20px;
}

.brand-name {
  font-size: 19px;
  font-weight: 700;
  letter-spacing: 2px;
  color: var(--flower-primary);
}

.brand-slogan {
  font-size: 11px;
  color: var(--flower-text-secondary);
}

.navs {
  display: flex;
  gap: 28px;
  flex: 1;
  justify-content: center;
}

.nav-item {
  font-size: 14px;
  color: var(--flower-text-secondary);
  padding: 6px 2px;
  border-bottom: 2px solid transparent;
}

.nav-item.active {
  color: var(--flower-primary);
  font-weight: 600;
  border-bottom-color: var(--flower-primary);
}

.cart-count {
  display: inline-block;
  min-width: 16px;
  height: 16px;
  line-height: 16px;
  padding: 0 4px;
  margin-left: 4px;
  border-radius: 999px;
  background: var(--flower-primary);
  color: #fff;
  font-size: 10px;
  font-weight: 500;
  text-align: center;
  vertical-align: 1px;
}

.user-area {
  display: flex;
  align-items: center;
  gap: 10px;
}

.hello {
  font-size: 13px;
  color: var(--flower-text-secondary);
}

.avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: var(--flower-primary-light);
  color: var(--flower-primary-dark);
  font-weight: 600;
  cursor: pointer;
  outline: none;
  overflow: hidden;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.main {
  flex: 1;
  width: 1180px;
  max-width: calc(100% - 48px);
  margin: 0 auto;
  padding: 26px 0 40px;
}

.footer {
  text-align: center;
  padding: 22px;
  font-size: 12px;
  color: var(--flower-text-secondary);
  border-top: 1px solid var(--flower-border);
}
</style>
