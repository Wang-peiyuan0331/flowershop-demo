import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'node:path'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  // 后端地址：默认 8080（IDEA 常规启动），可用 .env.development.local 或环境变量覆盖
  const target = process.env.VITE_PROXY_TARGET || env.VITE_PROXY_TARGET || 'http://localhost:8080'

  return {
    plugins: [vue()],
    resolve: {
      alias: {
        '@': path.resolve(__dirname, 'src')
      }
    },
    server: {
      port: 5173,
      open: false,
      proxy: {
        // 后端 context-path 就是 /api，所以这里不做 rewrite
        '/api': {
          target,
          changeOrigin: true,
          configure: (proxy) => {
            // 浏览器同源访问代理，但代理会原样转发 Origin，后端 CORS 会因来源不在白名单拒绝；
            // 这里去掉 Origin，让请求在开发环境等价于服务端直连
            proxy.on('proxyReq', (proxyReq) => proxyReq.removeHeader('origin'))
          }
        }
      }
    }
  }
})
