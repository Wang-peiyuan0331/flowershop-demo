import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import { clearAuth, getToken } from '@/utils/auth'

/**
 * 统一请求实例
 * - baseURL = /api：开发环境由 Vite 代理到后端，生产由网关转发
 * - 后端约定：业务错误也是 HTTP 200，需要看 body.code（400/401/403/500）
 * - 只有 Security 过滤器会返回真实 HTTP 401/403，这里一并处理
 */
const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

let redirecting = false

/**
 * 登录态失效统一处理：清本地缓存 + 整页跳回登录页。
 * 用 location 跳转而不是 router.replace，是为了同时清掉 Pinia 里的内存态
 * （否则顶栏仍显示旧的昵称/头像）。
 * 并发请求同时 401 时只提示和跳转一次。
 */
function goLogin(msg) {
  if (redirecting) return
  redirecting = true
  clearAuth()
  // 整页跳转会丢失 toast，把原因暂存给登录页展示一次
  sessionStorage.setItem('auth_notice', msg || '登录已失效，请重新登录')
  const redirect = router.currentRoute.value.fullPath
  const target =
    redirect && redirect !== '/login'
      ? `/login?redirect=${encodeURIComponent(redirect)}`
      : '/login'
  window.location.assign(target)
}

request.interceptors.response.use(
  (response) => {
    // 文件下载（Excel 导出）直接把 Blob 交给调用方
    if (response.config.responseType === 'blob') {
      return response
    }

    const body = response.data
    if (body && typeof body.code !== 'undefined' && body.code !== 200) {
      if (body.code === 401) {
        goLogin(body.msg || '登录已失效，请重新登录')
      } else {
        ElMessage.error(body.msg || '操作失败')
      }
      return Promise.reject(body)
    }
    return body
  },
  (error) => {
    const status = error.response?.status
    if (status === 401) {
      goLogin(error.response?.data?.msg || '登录已失效，请重新登录')
    } else if (status === 403) {
      ElMessage.error(error.response?.data?.msg || '当前角色无权访问该接口')
    } else if (status === 404) {
      ElMessage.error('接口不存在，请确认后端已启动')
    } else if (status >= 500) {
      ElMessage.error('服务端异常，请稍后再试')
    } else if (error.code === 'ECONNABORTED') {
      ElMessage.error('请求超时，请检查网络')
    } else {
      ElMessage.error('无法连接后端，请确认服务已启动（默认 8080）')
    }
    return Promise.reject(error)
  }
)

export default request
