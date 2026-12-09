import { createRouter, createWebHistory } from 'vue-router'
import { roleRoutes } from './routes'

const baseRoutes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { title: '顾客注册' }
  },
  {
    path: '/register/merchant',
    name: 'MerchantRegister',
    component: () => import('@/views/auth/MerchantRegister.vue'),
    meta: { title: '商家入驻' }
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('@/views/common/Forbidden.vue'),
    meta: { title: '无权访问' }
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/common/NotFound.vue'),
    meta: { title: '页面不存在' }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'CatchAll',
    component: () => import('@/views/common/NotFound.vue'),
    meta: { title: '页面不存在' }
  }
]

export const router = createRouter({
  history: createWebHistory(),
  routes: baseRoutes,
  scrollBehavior: () => ({ top: 0 })
})

const ROLE_PREFIX = {
  MERCHANT: '/merchant',
  ADMIN: '/admin'
}

/** 判断当前路径是否属于该角色可访问范围（顾客端是根路径，需排除 /merchant 与 /admin） */
export function isPathAllowed(path, role) {
  if (path === '/403' || path === '/404') return true
  if (role === 'CUSTOMER') {
    return !path.startsWith('/merchant') && !path.startsWith('/admin')
  }
  const prefix = ROLE_PREFIX[role]
  if (!prefix) return false
  return path === prefix || path.startsWith(`${prefix}/`)
}

let removers = []
let loadedRole = ''

/**
 * 按角色挂载路由树：切换账号（如退出后换角色登录）时先卸载旧树，避免路由串角色
 * 返回 true 表示本次发生了挂载，调用方需要重新解析一次当前 URL
 */
export function ensureRoleRoutes(role) {
  if (!role) return false
  if (loadedRole === role) return false

  removers.forEach((remove) => remove())
  removers = []

  const tree = roleRoutes[role]
  if (!tree) return false

  removers.push(router.addRoute(tree))
  loadedRole = role
  return true
}

export function resetRoleRoutes() {
  removers.forEach((remove) => remove())
  removers = []
  loadedRole = ''
}

export default router
