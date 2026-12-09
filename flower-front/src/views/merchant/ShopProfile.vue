<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getMerchantShopApi, updateMerchantShopApi } from '@/api/merchant'
import { updateProfileApi } from '@/api/auth'
import { uploadImageApi } from '@/api/upload'
import PasswordCard from '@/components/PasswordCard.vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const loading = ref(false)
const merchantId = ref(null)
const shopStatus = ref(1)

/* ===== 账号资料 ===== */
const accountFormRef = ref(null)
const accountSaving = ref(false)
const avatarUploading = ref(false)
const account = reactive({ nickname: '', phone: '', avatar: '' })

const accountRules = {
  nickname: [
    { required: true, message: '请填写昵称', trigger: 'blur' },
    { max: 50, message: '昵称最多 50 个字符', trigger: 'blur' }
  ],
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }]
}

/* ===== 店铺资料 ===== */
const shopFormRef = ref(null)
const shopSaving = ref(false)
const logoUploading = ref(false)
const shop = reactive({ shopName: '', shopLogo: '', shopDesc: '' })

const shopRules = {
  shopName: [
    { required: true, message: '请填写店铺名称', trigger: 'blur' },
    { max: 50, message: '店铺名称最多 50 个字符', trigger: 'blur' }
  ],
  shopDesc: [{ max: 255, message: '店铺简介最多 255 个字符', trigger: 'blur' }]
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

async function loadShop() {
  loading.value = true
  try {
    const res = await getMerchantShopApi()
    const data = res.data || {}
    merchantId.value = data.merchantId
    shopStatus.value = data.status
    account.nickname = data.nickname || ''
    account.phone = data.phone || ''
    account.avatar = data.avatar || ''
    shop.shopName = data.shopName || ''
    shop.shopLogo = data.shopLogo || ''
    shop.shopDesc = data.shopDesc || ''
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    loading.value = false
  }
}

async function uploadAvatar(option) {
  avatarUploading.value = true
  try {
    const res = await uploadImageApi(option.file)
    account.avatar = res.data?.url || ''
    ElMessage.success('头像已上传，保存后生效')
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    avatarUploading.value = false
  }
}

async function uploadLogo(option) {
  logoUploading.value = true
  try {
    const res = await uploadImageApi(option.file)
    shop.shopLogo = res.data?.url || ''
    ElMessage.success('店铺 Logo 已上传，保存后生效')
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    logoUploading.value = false
  }
}

async function saveAccount() {
  const form = accountFormRef.value
  if (!form) return
  const valid = await form.validate().catch(() => false)
  if (!valid) return
  accountSaving.value = true
  try {
    const res = await updateProfileApi({ ...account })
    ElMessage.success(res.msg || '个人资料已保存')
    await userStore.fetchProfile()
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    accountSaving.value = false
  }
}

async function saveShop() {
  const form = shopFormRef.value
  if (!form) return
  const valid = await form.validate().catch(() => false)
  if (!valid) return
  shopSaving.value = true
  try {
    const res = await updateMerchantShopApi({ ...shop })
    ElMessage.success(res.msg || '店铺资料已保存')
    await userStore.fetchProfile()
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    shopSaving.value = false
  }
}

onMounted(loadShop)
</script>

<template>
  <div v-loading="loading" class="shop-profile">
    <section class="hero">
      <el-avatar :size="64" :src="shop.shopLogo || userStore.profile?.avatar || undefined" class="hero-logo">
        {{ (shop.shopName || '店').slice(0, 1) }}
      </el-avatar>
      <div class="hero-info">
        <div class="hero-name">
          {{ shop.shopName || '我的店铺' }}
          <el-tag :type="shopStatus === 1 ? 'success' : 'info'" effect="light" round size="small">
            {{ shopStatus === 1 ? '营业中' : '已停用' }}
          </el-tag>
        </div>
        <div class="hero-sub">
          登录账号 {{ userStore.profile?.username }}
          <span v-if="merchantId"> · 商家 ID {{ merchantId }}</span>
        </div>
      </div>
    </section>

    <div class="cards">
      <section class="card">
        <div class="card-head">
          <h3>账号资料</h3>
          <p class="muted">头像与昵称会展示在商家后台，手机号用于联系</p>
        </div>

        <el-form ref="accountFormRef" :model="account" :rules="accountRules" label-width="80px">
          <el-form-item label="头像">
            <div class="avatar-editor">
              <el-avatar :size="64" :src="account.avatar || undefined" class="avatar-preview">
                {{ (account.nickname || '店').slice(0, 1) }}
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
                <el-button v-if="account.avatar" size="small" text type="danger" @click="account.avatar = ''">
                  恢复默认
                </el-button>
              </div>
            </div>
          </el-form-item>
          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="account.nickname" maxlength="50" show-word-limit />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="account.phone" maxlength="11" placeholder="11 位手机号（可留空）" />
          </el-form-item>
          <el-form-item label="登录账号">
            <el-input :model-value="userStore.profile?.username" disabled />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="accountSaving" @click="saveAccount">保存账号资料</el-button>
          </el-form-item>
        </el-form>
      </section>

      <section class="card">
        <div class="card-head">
          <h3>店铺资料</h3>
          <p class="muted">店铺名称会同步展示在顾客端商品详情页，Logo 与简介用于商家端标识</p>
        </div>

        <el-form ref="shopFormRef" :model="shop" :rules="shopRules" label-width="80px">
          <el-form-item label="店铺 Logo">
            <div class="avatar-editor">
              <el-avatar :size="64" :src="shop.shopLogo || undefined" shape="square" class="logo-preview">
                {{ (shop.shopName || '店').slice(0, 1) }}
              </el-avatar>
              <div class="avatar-actions">
                <el-upload
                  :show-file-list="false"
                  :before-upload="pickImage"
                  :http-request="uploadLogo"
                  accept="image/jpeg,image/png,image/gif,image/webp"
                >
                  <el-button size="small" :loading="logoUploading">上传 Logo</el-button>
                </el-upload>
                <el-button v-if="shop.shopLogo" size="small" text type="danger" @click="shop.shopLogo = ''">
                  清除 Logo
                </el-button>
              </div>
            </div>
          </el-form-item>
          <el-form-item label="店铺名称" prop="shopName">
            <el-input v-model="shop.shopName" maxlength="50" show-word-limit />
          </el-form-item>
          <el-form-item label="店铺简介" prop="shopDesc">
            <el-input v-model="shop.shopDesc" type="textarea" :rows="3" maxlength="255" show-word-limit />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="shopSaving" @click="saveShop">保存店铺资料</el-button>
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
    </div>
  </div>
</template>

<style scoped>
.shop-profile {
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

.hero-logo {
  background: var(--flower-primary-light);
  color: var(--flower-primary);
  font-size: 24px;
  font-weight: 600;
  flex-shrink: 0;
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

.cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(360px, 1fr));
  gap: 16px;
}

.card {
  padding: 20px 22px 8px;
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 16px;
}

.card.wide {
  grid-column: 1 / -1;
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

.avatar-preview,
.logo-preview {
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
</style>
