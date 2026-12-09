import { defineStore } from 'pinia'
import { getInfoApi, loginApi, logoutApi } from '@/api/auth'
import { clearAuth, getCachedProfile, getToken, setCachedProfile, setToken } from '@/utils/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken(),
    profile: getCachedProfile()
  }),

  getters: {
    isLogin: (state) => !!state.token,
    role: (state) => state.profile?.role || '',
    displayName: (state) => state.profile?.nickname || state.profile?.username || '未登录',
    /** 三种角色各自的落地页 */
    homePath: (state) => {
      switch (state.profile?.role) {
        case 'MERCHANT':
          return '/merchant/dashboard'
        case 'ADMIN':
          return '/admin/dashboard'
        default:
          return '/'
      }
    }
  },

  actions: {
    /** 登录成功：token 落本地，profile 同时缓存（刷新页面可先渲染再校验） */
    async login(form) {
      const res = await loginApi(form)
      const data = res.data || {}
      this.token = data.token
      setToken(data.token)
      this.profile = {
        userId: data.userId,
        username: data.username,
        nickname: data.nickname,
        avatar: data.avatar,
        role: data.role,
        roleDesc: data.roleDesc,
        merchantId: data.merchantId,
        shopName: data.shopName
      }
      setCachedProfile(this.profile)
      return this.profile
    },

    /** 注册（顾客 / 商家）后同样直接进入对应角色 */
    async loginWithResult(data) {
      this.token = data.token
      setToken(data.token)
      this.profile = {
        userId: data.userId,
        username: data.username,
        nickname: data.nickname,
        avatar: data.avatar,
        role: data.role,
        roleDesc: data.roleDesc,
        merchantId: data.merchantId,
        shopName: data.shopName
      }
      setCachedProfile(this.profile)
      return this.profile
    },

    /** 用后端 /auth/info 校验 token 是否仍有效，并刷新最新资料 */
    async fetchProfile() {
      const res = await getInfoApi()
      this.profile = res.data
      setCachedProfile(this.profile)
      return this.profile
    },

    async logout() {
      try {
        await logoutApi()
      } catch {
        // token 已失效时忽略
      }
      this.clear()
    },

    clear() {
      this.token = ''
      this.profile = null
      clearAuth()
    }
  }
})
