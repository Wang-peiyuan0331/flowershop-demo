<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 被后端踢下线时，拦截器会把原因暂存到 sessionStorage，登录页取出来提示一次
onMounted(() => {
  const notice = sessionStorage.getItem('auth_notice')
  if (notice) {
    sessionStorage.removeItem('auth_notice')
    ElMessage.warning(notice)
  }
})

const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const roleLabels = {
  CUSTOMER: '顾客',
  MERCHANT: '商家',
  ADMIN: '平台管理员'
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const profile = await userStore.login({ ...form })
    ElMessage.success(`欢迎回来，${roleLabels[profile.role] || ''} ${profile.nickname || profile.username}`)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
    await router.replace(redirect || userStore.homePath)
  } catch (error) {
    // 错误提示已在 axios 拦截器统一处理，这里只兜住 promise
  } finally {
    loading.value = false
  }
}

function fillDemo() {
  form.username = 'admin'
  form.password = 'Admin@123456'
}
</script>

<template>
  <div class="auth-page">
    <section class="brand-panel">
      <div class="brand-inner">
        <div class="logo">❀</div>
        <h1>花间集</h1>
        <p class="slogan">一束花，一句话，把心意送到门口。</p>

        <ul class="features">
          <li><span>01</span>顾客 / 商家 / 平台三种角色，JWT 路由与接口双重隔离</li>
          <li><span>02</span>跨店自动拆单，订单状态机保证流转合法</li>
          <li><span>03</span>商品 SPU/SKU、评价、地址簿、Excel 报表一应俱全</li>
        </ul>

        <div class="tech-tags">
          <span>Spring Boot 3</span>
          <span>Vue 3</span>
          <span>MySQL 8</span>
          <span>JWT</span>
        </div>
      </div>
    </section>

    <section class="form-panel">
      <div class="form-card">
        <h2>登录</h2>
        <p class="muted">三种角色共用同一个入口，登录后自动进入对应工作台</p>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="mt-24" @submit.prevent>
          <el-form-item label="账号" prop="username">
            <el-input v-model="form.username" size="large" placeholder="请输入账号" clearable @keyup.enter="handleSubmit">
              <template #prefix><el-icon><User /></el-icon></template>
            </el-input>
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              size="large"
              placeholder="请输入密码"
              show-password
              @keyup.enter="handleSubmit"
            >
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>

          <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleSubmit">
            登录
          </el-button>
        </el-form>

        <div class="links">
          <span>还没有账号？<router-link to="/register">顾客注册</router-link></span>
          <span>想开店？<router-link to="/register/merchant">商家入驻</router-link></span>
        </div>

        <div class="demo-tip">
          <div class="demo-title">演示账号</div>
          <div class="demo-row">
            <span>平台管理员：admin / Admin@123456</span>
            <el-button link type="primary" @click="fillDemo">一键填入</el-button>
          </div>
          <div class="demo-note">顾客与商家可直接注册，注册成功即自动登录。</div>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.05fr 1fr;
  background: #fff;
}

.brand-panel {
  position: relative;
  display: flex;
  align-items: center;
  padding: 56px 64px;
  background: radial-gradient(circle at 18% 12%, #ffe9ef 0, #fbd3de 36%, #e8759a 100%);
  color: #56202f;
  overflow: hidden;
}

.brand-panel::after {
  content: '❀';
  position: absolute;
  right: -20px;
  bottom: -60px;
  font-size: 260px;
  color: rgba(255, 255, 255, 0.18);
  transform: rotate(-12deg);
}

.brand-inner {
  position: relative;
  z-index: 2;
  max-width: 460px;
}

.logo {
  width: 58px;
  height: 58px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: rgba(255, 255, 255, 0.85);
  color: #d94f72;
  font-size: 28px;
  box-shadow: 0 10px 24px rgba(184, 58, 91, 0.18);
}

h1 {
  margin: 22px 0 8px;
  font-size: 40px;
  letter-spacing: 6px;
  font-weight: 700;
  color: #fff;
  text-shadow: 0 4px 18px rgba(150, 40, 70, 0.25);
}

.slogan {
  font-size: 15px;
  color: rgba(86, 32, 47, 0.78);
}

.features {
  margin: 38px 0 0;
  padding: 0;
  list-style: none;
  display: grid;
  gap: 16px;
}

.features li {
  display: flex;
  gap: 12px;
  font-size: 13.5px;
  line-height: 1.7;
  color: rgba(86, 32, 47, 0.86);
}

.features span {
  font-weight: 700;
  color: #fff;
  font-size: 12px;
  background: rgba(184, 58, 91, 0.35);
  border-radius: 8px;
  padding: 2px 8px;
  height: 22px;
  flex-shrink: 0;
}

.tech-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 34px;
}

.tech-tags span {
  font-size: 12px;
  padding: 5px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.55);
  color: #7a2c42;
}

.form-panel {
  display: grid;
  place-items: center;
  padding: 40px;
  background: var(--flower-bg);
}

.form-card {
  width: 100%;
  max-width: 420px;
  background: #fff;
  border-radius: 18px;
  box-shadow: var(--flower-shadow);
  padding: 36px 38px;
}

h2 {
  margin: 0;
  font-size: 24px;
}

.muted {
  margin: 8px 0 0;
  font-size: 13px;
  line-height: 1.6;
}

.submit-btn {
  width: 100%;
  margin-top: 6px;
  height: 44px;
  font-size: 15px;
  letter-spacing: 2px;
}

.links {
  display: flex;
  justify-content: space-between;
  margin-top: 18px;
  font-size: 13px;
  color: var(--flower-text-secondary);
}

.demo-tip {
  margin-top: 26px;
  padding: 14px 16px;
  border-radius: 12px;
  background: #fff7f9;
  border: 1px dashed #f2c6d3;
  font-size: 12px;
}

.demo-title {
  font-weight: 600;
  color: var(--flower-primary-dark);
  margin-bottom: 6px;
}

.demo-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.demo-note {
  margin-top: 8px;
  color: var(--flower-text-secondary);
}

@media (max-width: 980px) {
  .auth-page {
    grid-template-columns: 1fr;
  }

  .brand-panel {
    display: none;
  }
}
</style>
