<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { changePasswordApi } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const saving = ref(false)
const form = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const rules = {
  oldPassword: [{ required: true, message: '请填写原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请填写新密码', trigger: 'blur' },
    { min: 6, max: 32, message: '新密码长度需在 6-32 位之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.newPassword) {
          callback(new Error('两次输入的新密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const disabled = computed(() => !form.oldPassword || !form.newPassword || !form.confirmPassword)

async function submit() {
  const inst = formRef.value
  if (!inst) return
  const valid = await inst.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    const res = await changePasswordApi({
      oldPassword: form.oldPassword,
      newPassword: form.newPassword
    })
    ElMessage.success(res.msg || '密码已修改，请重新登录')
    formRef.value?.resetFields()
    // 密码已变更，旧 token 已被后端令牌版本淘汰，这里只清本地登录态
    userStore.clear()
    router.replace('/login')
  } catch {
    // 错误提示由请求拦截器统一处理
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <el-form ref="formRef" :model="form" :rules="rules" label-width="104px" class="password-form">
    <el-form-item label="原密码" prop="oldPassword">
      <el-input
        v-model="form.oldPassword"
        type="password"
        show-password
        autocomplete="current-password"
        placeholder="请输入当前登录密码"
      />
    </el-form-item>
    <el-form-item label="新密码" prop="newPassword">
      <el-input
        v-model="form.newPassword"
        type="password"
        show-password
        autocomplete="new-password"
        maxlength="32"
        placeholder="6-32 位，建议字母 + 数字"
      />
    </el-form-item>
    <el-form-item label="确认新密码" prop="confirmPassword">
      <el-input
        v-model="form.confirmPassword"
        type="password"
        show-password
        autocomplete="new-password"
        maxlength="32"
        placeholder="再次输入新密码"
        @keyup.enter="submit"
      />
    </el-form-item>
    <el-form-item>
      <el-button type="primary" :loading="saving" :disabled="disabled" @click="submit">
        修改密码
      </el-button>
      <span class="password-tip">修改成功后会自动退出，需用新密码重新登录</span>
    </el-form-item>
  </el-form>
</template>

<style scoped>
.password-form {
  max-width: 520px;
}

.password-tip {
  width: 100%;
  margin-top: 2px;
  font-size: 12px;
  color: var(--flower-text-secondary);
  line-height: 1.5;
}
</style>
