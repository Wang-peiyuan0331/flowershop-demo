<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { registerCustomerApi } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  phone: '',
  nickname: ''
})

const validateConfirm = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 4, max: 20, message: '账号长度需在 4-20 位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度需在 6-20 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  nickname: [{ max: 50, message: '昵称过长', trigger: 'blur' }]
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await registerCustomerApi({
      username: form.username,
      password: form.password,
      phone: form.phone || undefined,
      nickname: form.nickname || undefined
    })
    await userStore.loginWithResult(res.data)
    ElMessage.success('注册成功，已自动登录')
    await router.replace('/')
  } catch {
    // 错误信息已由拦截器提示
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="register-page">
    <div class="register-card">
      <div class="head">
        <div class="logo">❀</div>
        <div>
          <h2>顾客注册</h2>
          <p class="muted">注册后即可选购鲜花、管理地址与订单</p>
        </div>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="mt-24">
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" size="large" placeholder="4-20 位字母或数字" />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" size="large" show-password placeholder="6-20 位" />
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" size="large" show-password placeholder="再次输入密码" />
        </el-form-item>

        <el-form-item label="手机号（选填）" prop="phone">
          <el-input v-model="form.phone" size="large" placeholder="用于接收订单通知" maxlength="11" />
        </el-form-item>

        <el-form-item label="昵称（选填）" prop="nickname">
          <el-input v-model="form.nickname" size="large" placeholder="不填则默认使用账号" />
        </el-form-item>

        <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleSubmit">
          注册并登录
        </el-button>
      </el-form>

      <div class="links">
        <span>已有账号？<router-link to="/login">去登录</router-link></span>
        <span>想开店？<router-link to="/register/merchant">商家入驻</router-link></span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.register-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 40px 20px;
  background: linear-gradient(160deg, #fff7f9 0%, #fbe3ea 55%, #f7d3df 100%);
}

.register-card {
  width: 100%;
  max-width: 470px;
  background: #fff;
  border-radius: 18px;
  box-shadow: var(--flower-shadow);
  padding: 34px 36px;
}

.head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo {
  width: 46px;
  height: 46px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #f7c6d5, #d94f72);
  color: #fff;
  font-size: 20px;
}

h2 {
  margin: 0;
  font-size: 22px;
}

.muted {
  margin: 6px 0 0;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.submit-btn {
  width: 100%;
  height: 44px;
  margin-top: 6px;
}

.links {
  display: flex;
  justify-content: space-between;
  margin-top: 16px;
  font-size: 13px;
  color: var(--flower-text-secondary);
}
</style>
