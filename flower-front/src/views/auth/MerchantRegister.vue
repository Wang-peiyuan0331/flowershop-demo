<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { registerMerchantApi } from '@/api/auth'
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
  shopName: '',
  shopDesc: ''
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
  shopName: [
    { required: true, message: '请输入店铺名称', trigger: 'blur' },
    { max: 100, message: '店铺名称过长', trigger: 'blur' }
  ],
  shopDesc: [{ max: 500, message: '店铺简介过长', trigger: 'blur' }]
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await registerMerchantApi({
      username: form.username,
      password: form.password,
      phone: form.phone || undefined,
      shopName: form.shopName,
      shopDesc: form.shopDesc || undefined
    })
    await userStore.loginWithResult(res.data)
    ElMessage.success('入驻成功，已进入商家后台')
    await router.replace('/merchant/dashboard')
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
          <h2>商家入驻</h2>
          <p class="muted">创建店铺账号，开始上架你的花艺作品</p>
        </div>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="mt-24">
        <div class="grid">
          <el-form-item label="账号" prop="username">
            <el-input v-model="form.username" size="large" placeholder="4-20 位" />
          </el-form-item>
          <el-form-item label="手机号（选填）" prop="phone">
            <el-input v-model="form.phone" size="large" maxlength="11" placeholder="11 位手机号" />
          </el-form-item>
        </div>

        <div class="grid">
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" size="large" show-password />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" size="large" show-password />
          </el-form-item>
        </div>

        <el-form-item label="店铺名称" prop="shopName">
          <el-input v-model="form.shopName" size="large" placeholder="例如：城南花店" />
        </el-form-item>

        <el-form-item label="店铺简介（选填）" prop="shopDesc">
          <el-input
            v-model="form.shopDesc"
            type="textarea"
            :rows="3"
            maxlength="500"
            show-word-limit
            placeholder="介绍一下你的花艺风格、配送范围"
          />
        </el-form-item>

        <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleSubmit">
          提交入驻
        </el-button>
      </el-form>

      <div class="links">
        <span>已有账号？<router-link to="/login">去登录</router-link></span>
        <span>我是顾客<router-link to="/register">顾客注册</router-link></span>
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
  max-width: 560px;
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

.grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 16px;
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

@media (max-width: 640px) {
  .grid {
    grid-template-columns: 1fr;
  }
}
</style>
