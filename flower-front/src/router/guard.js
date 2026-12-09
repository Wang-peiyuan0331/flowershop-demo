import { useUserStore } from '@/stores/user'
import { ensureRoleRoutes, isPathAllowed, router } from './index'

const AUTH_PAGES = ['/login', '/register', '/register/merchant']
const PUBLIC_PAGES = [...AUTH_PAGES, '/403', '/404']

router.beforeEach(async (to) => {
  const userStore = useUserStore()

  // 1) 未登录：白名单直接放行，其余跳登录并记录来源
  if (!userStore.token) {
    if (PUBLIC_PAGES.includes(to.path)) return true
    return {
      path: '/login',
      query: to.fullPath && to.fullPath !== '/' ? { redirect: to.fullPath } : {}
    }
  }

  // 2) 已登录但没有用户信息（刷新页面 / 本地缓存被清）：用 /auth/info 校验 token
  if (!userStore.profile) {
    try {
      await userStore.fetchProfile()
    } catch {
      userStore.clear()
      return { path: '/login' }
    }
  }

  // 3) 已登录再访问登录/注册页，送回各自首页
  if (AUTH_PAGES.includes(to.path)) {
    return userStore.homePath
  }

  // 4) 角色越界：顾客访问商家/平台后台等，直接 403
  if (!isPathAllowed(to.path, userStore.role)) {
    return { path: '/403' }
  }

  // 5) 首次进入按角色动态挂载路由树，挂载后重新解析一次当前地址
  if (ensureRoleRoutes(userStore.role)) {
    return { path: to.path, query: to.query, hash: to.hash, replace: true }
  }

  return true
})

router.afterEach((to) => {
  document.title = to.meta?.title ? `${to.meta.title} · 花间集` : '花间集 · 鲜花商城'
})
