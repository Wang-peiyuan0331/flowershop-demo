import { defineStore } from 'pinia'
import { getCartCountApi } from '@/api/cart'

/** 购物车角标：只存一个总件数，进出购物车/加购后刷新 */
export const useCartStore = defineStore('cart', {
  state: () => ({
    count: 0
  }),
  actions: {
    async refresh() {
      try {
        const res = await getCartCountApi()
        this.count = Number(res.data || 0)
      } catch {
        // 未登录或接口异常时保持原值，不打扰用户
      }
    },
    reset() {
      this.count = 0
    }
  }
})
