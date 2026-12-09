<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { updateProfileApi } from '@/api/auth'
import PasswordCard from '@/components/PasswordCard.vue'
import { uploadImageApi } from '@/api/upload'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const loading = ref(false)
const saving = ref(false)
const avatarUploading = ref(false)
const formRef = ref(null)
const cardRef = ref(null)

const form = reactive({ nickname: '', phone: '', avatar: '' })

const rules = {
  nickname: [
    { required: true, message: '请填写昵称', trigger: 'blur' },
    { max: 50, message: '昵称最多 50 个字符', trigger: 'blur' }
  ],
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }]
}

const initial = reactive({ nickname: '', phone: '', avatar: '' })
const dirty = computed(
  () =>
    form.nickname !== initial.nickname ||
    form.phone !== initial.phone ||
    form.avatar !== initial.avatar
)

function fillFromProfile() {
  const p = userStore.profile || {}
  form.nickname = p.nickname || ''
  form.phone = p.phone || ''
  form.avatar = p.avatar || ''
  Object.assign(initial, { nickname: form.nickname, phone: form.phone, avatar: form.avatar })
}

function pickImage(file) {
  if (!['image/jpeg', 'image/png', 'image/gif', 'image/webp'].includes(file.type)) {
    ElMessage.error('仅支持 jpg / png / gif / webp 格式')
    return false
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片不能超过 5MB')
    return false
  }
  return true
}

async function uploadAvatar(option) {
  avatarUploading.value = true
  try {
    const res = await uploadImageApi(option.file)
    form.avatar = res.data?.url || ''
    ElMessage.success('头像已上传，保存后生效')
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    avatarUploading.value = false
  }
}

async function save() {
  const inst = formRef.value
  if (!inst) return
  const valid = await inst.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    const res = await updateProfileApi({ ...form })
    ElMessage.success(res.msg || '资料已更新')
    await userStore.fetchProfile()
    fillFromProfile()
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    saving.value = false
  }
}

function reset() {
  Object.assign(form, initial)
  formRef.value?.clearValidate()
}

async function reload() {
  loading.value = true
  try {
    await userStore.fetchProfile()
    fillFromProfile()
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    loading.value = false
  }
}

onMounted(reload)
</script>

<template>
  <div v-loading="loading" class="admin-profile">
    <section class="hero">
      <el-avatar :size="64" :src="form.avatar || undefined" class="hero-avatar">
        {{ (form.nickname || '管').slice(0, 1) }}
      </el-avatar>
      <div class="hero-info">
        <div class="hero-name">
          {{ form.nickname || userStore.profile?.username || '平台管理员' }}
          <el-tag type="danger" effect="light" round size="small">平台管理员</el-tag>
        </div>
        <div class="hero-sub">
          登录账号 {{ userStore.profile?.username }}
          <span v-if="userStore.profile?.userId"> · 用户 ID {{ userStore.profile.userId }}</span>
        </div>
      </div>
      <el-button class="hero-action" @click="cardRef?.scrollIntoView({ behavior: 'smooth' })">
        编辑资料
      </el-button>
    </section>

    <div ref="cardRef" class="cards">
      <section class="card">
        <div class="card-head">
          <h3>账号资料</h3>
          <p class="muted">头像与昵称会展示在后台顶栏与操作日志中，手机号仅用于内部联系</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
          <el-form-item label="头像">
            <div class="avatar-editor">
              <el-avatar :size="64" :src="form.avatar || undefined" class="avatar-preview">
                {{ (form.nickname || '管').slice(0, 1) }}
              </el-avatar>
              <div class="avatar-actions">
                <el-upload
                  :show-file-list="false"
                  :before-upload="pickImage"
                  :http-request="uploadAvatar"
                  accept="image/jpeg,image/png,image/gif,image/webp"
                >
                  <el-button size="small" :loading="avatarUploading">上传头像</el-button>
                </el-upload>
                <el-button
                  v-if="form.avatar"
                  size="small"
                  text
                  type="danger"
                  @click="form.avatar = ''"
                >
                  恢复默认
                </el-button>
              </div>
            </div>
          </el-form-item>
          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="form.nickname" maxlength="50" show-word-limit />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" maxlength="11" placeholder="11 位手机号（可留空）" />
          </el-form-item>
          <el-form-item label="登录账号">
            <el-input :model-value="userStore.profile?.username" disabled />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="saving" :disabled="!dirty" @click="save">
              保存资料
            </el-button>
            <el-button :disabled="!dirty" @click="reset">还原</el-button>
          </el-form-item>
        </el-form>
      </section>

      <section class="card wide">
        <div class="card-head">
          <h3>修改密码</h3>
          <p class="muted">校验原密码后可更换登录密码，修改成功后需重新登录</p>
        </div>
        <PasswordCard />
      </section>

      <section class="card">
        <div class="card-head">
          <h3>账号信息</h3>
          <p class="muted">平台管理员账号由系统初始化，登录账号与角色不可自行修改</p>
        </div>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="用户 ID">{{ userStore.profile?.userId || '-' }}</el-descriptions-item>
          <el-descriptions-item label="登录账号">
            {{ userStore.profile?.username || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="角色">
            {{ userStore.profile?.roleDesc || '平台管理员' }}
          </el-descriptions-item>
          <el-descriptions-item label="头像状态">
            {{ form.avatar ? '已设置自定义头像' : '使用昵称首字占位' }}
          </el-descriptions-item>
        </el-descriptions>
        <el-alert
          class="tips"
          type="info"
          :closable="false"
          show-icon
          title="头像会同步出现在顶栏，昵称会写入操作日志的操作人显示"
        />
      </section>
    </div>
  </div>
</template>

<style scoped>
.admin-profile {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.hero {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  background: linear-gradient(120deg, #fff6f8 0%, #fff 60%, #fdf1f5 100%);
  border: 1px solid var(--flower-border);
  border-radius: 16px;
}

.hero-avatar {
  background: var(--flower-primary-light);
  color: var(--flower-primary);
  font-size: 24px;
  font-weight: 600;
  flex-shrink: 0;
}

.hero-info {
  flex: 1;
  min-width: 0;
}

.hero-name {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 700;
}

.hero-sub {
  margin-top: 6px;
  font-size: 12.5px;
  color: var(--flower-text-secondary);
}

.hero-action {
  flex-shrink: 0;
}

.cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(340px, 1fr));
  gap: 16px;
  align-items: start;
}

.card.wide {
  grid-column: 1 / -1;
}

.card {
  padding: 20px 22px 8px;
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 16px;
}

.card-head {
  margin-bottom: 16px;
}

h3 {
  margin: 0;
  font-size: 15.5px;
}

.muted {
  margin: 5px 0 0;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.avatar-editor {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar-preview {
  background: var(--flower-primary-light);
  color: var(--flower-primary);
  font-size: 24px;
  font-weight: 600;
  flex-shrink: 0;
}

.avatar-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 6px;
}

.tips {
  margin: 16px 0;
}
</style>
