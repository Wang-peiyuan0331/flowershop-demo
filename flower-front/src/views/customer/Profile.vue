<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createAddressApi,
  deleteAddressApi,
  getAddressListApi,
  setDefaultAddressApi,
  updateAddressApi
} from '@/api/address'
import { deleteMyReviewApi, getMyReviewsApi } from '@/api/review'
import { cancelFavoriteApi, getFavoritePageApi } from '@/api/favorite'
import { cancelAfterSaleApi, getMyAfterSalePageApi } from '@/api/afterSale'
import { updateProfileApi } from '@/api/auth'
import { uploadImageApi } from '@/api/upload'
import PasswordCard from '@/components/PasswordCard.vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeTab = ref('address')

/* ================= 个人资料 ================= */
const profileFormRef = ref(null)
const savingProfile = ref(false)
const uploadingAvatar = ref(false)
const profileForm = reactive({
  nickname: '',
  phone: '',
  avatar: ''
})

const profileRules = {
  nickname: [
    { required: true, message: '请填写昵称', trigger: 'blur' },
    { max: 50, message: '昵称最多 50 个字符', trigger: 'blur' }
  ],
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }]
}

function initProfileForm() {
  profileForm.nickname = userStore.profile?.nickname || ''
  profileForm.phone = userStore.profile?.phone || ''
  profileForm.avatar = userStore.profile?.avatar || ''
}

function openProfileEditor() {
  switchTab('profile')
}

function beforeAvatarUpload(file) {
  if (!['image/jpeg', 'image/png', 'image/gif', 'image/webp'].includes(file.type)) {
    ElMessage.error('头像仅支持 jpg / png / gif / webp 格式')
    return false
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('头像不能超过 5MB')
    return false
  }
  return true
}

async function handleAvatarUpload(option) {
  uploadingAvatar.value = true
  try {
    const res = await uploadImageApi(option.file)
    profileForm.avatar = res.data?.url || ''
    ElMessage.success('头像已上传，点击保存后生效')
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    uploadingAvatar.value = false
  }
}

function clearAvatar() {
  profileForm.avatar = ''
}

async function submitProfile() {
  const form = profileFormRef.value
  if (!form) return
  const valid = await form.validate().catch(() => false)
  if (!valid) return
  savingProfile.value = true
  try {
    const res = await updateProfileApi({ ...profileForm })
    ElMessage.success(res.msg || '资料已更新')
    await userStore.fetchProfile()
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    savingProfile.value = false
  }
}

/* ================= 地址簿 ================= */
const addresses = ref([])
const addressLoading = ref(false)
const addressDialog = ref(false)
const addressFormRef = ref(null)
const savingAddress = ref(false)
const defaultingId = ref(null)
const deletingAddressId = ref(null)
const editingId = ref(null)

const addressForm = reactive({
  receiverName: '',
  receiverPhone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  isDefault: 0
})

const addressRules = {
  receiverName: [
    { required: true, message: '请填写收货人', trigger: 'blur' },
    { max: 30, message: '收货人姓名过长', trigger: 'blur' }
  ],
  receiverPhone: [
    { required: true, message: '请填写收货手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  detailAddress: [
    { required: true, message: '请填写详细地址', trigger: 'blur' },
    { max: 150, message: '详细地址过长（最多 150 字）', trigger: 'blur' }
  ]
}

const addressDialogTitle = computed(() => (editingId.value ? '编辑收货地址' : '新增收货地址'))
const addressCount = computed(() => addresses.value.length)

function fullAddress(item) {
  return [item.province, item.city, item.district, item.detailAddress].filter(Boolean).join(' ')
}

async function loadAddresses() {
  addressLoading.value = true
  try {
    const res = await getAddressListApi()
    addresses.value = res.data || []
  } catch {
    addresses.value = []
  } finally {
    addressLoading.value = false
  }
}

function openCreateAddress() {
  editingId.value = null
  Object.assign(addressForm, {
    receiverName: '',
    receiverPhone: '',
    province: '',
    city: '',
    district: '',
    detailAddress: '',
    isDefault: addresses.value.length === 0 ? 1 : 0
  })
  addressDialog.value = true
}

function openEditAddress(item) {
  editingId.value = item.id
  Object.assign(addressForm, {
    receiverName: item.receiverName || '',
    receiverPhone: item.receiverPhone || '',
    province: item.province || '',
    city: item.city || '',
    district: item.district || '',
    detailAddress: item.detailAddress || '',
    isDefault: item.isDefault === 1 ? 1 : 0
  })
  addressDialog.value = true
}

async function submitAddress() {
  const form = addressFormRef.value
  if (!form) return
  const valid = await form.validate().catch(() => false)
  if (!valid) return
  savingAddress.value = true
  try {
    const payload = { ...addressForm }
    if (editingId.value) {
      payload.id = editingId.value
      const res = await updateAddressApi(payload)
      ElMessage.success(res.msg || '地址修改成功')
    } else {
      const res = await createAddressApi(payload)
      ElMessage.success(res.msg || '地址新增成功')
    }
    addressDialog.value = false
    await loadAddresses()
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    savingAddress.value = false
  }
}

async function handleSetDefault(item) {
  if (item.isDefault === 1) return
  defaultingId.value = item.id
  try {
    const res = await setDefaultAddressApi(item.id)
    ElMessage.success(res.msg || '已设为默认地址')
    await loadAddresses()
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    defaultingId.value = null
  }
}

async function handleDeleteAddress(item) {
  const extra = item.isDefault === 1 ? '删除后会自动把最近修改的一条地址设为默认。' : ''
  const confirmed = await ElMessageBox.confirm(
    `确定删除「${item.receiverName} · ${item.receiverPhone}」这条地址吗？${extra}`,
    '删除地址',
    { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' }
  ).catch(() => false)
  if (!confirmed) return
  deletingAddressId.value = item.id
  try {
    const res = await deleteAddressApi(item.id)
    ElMessage.success(res.msg || '地址已删除')
    await loadAddresses()
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    deletingAddressId.value = null
  }
}

/* ================= 我的评价 ================= */
const reviews = ref([])
const reviewLoading = ref(false)
const reviewPage = ref(1)
const reviewSize = 6
const reviewTotal = ref(0)
const deletingReviewId = ref(null)
const reviewLoaded = ref(false)

async function loadReviews(page = reviewPage.value) {
  reviewLoading.value = true
  try {
    const res = await getMyReviewsApi({ page, size: reviewSize })
    reviews.value = res.data?.records || []
    reviewTotal.value = Number(res.data?.total || 0)
    reviewPage.value = page
    reviewLoaded.value = true
  } catch {
    reviews.value = []
    reviewTotal.value = 0
  } finally {
    reviewLoading.value = false
  }
}

function switchTab(tab) {
  activeTab.value = tab
  if (tab === 'profile') initProfileForm()
  if (tab === 'review' && !reviewLoaded.value) loadReviews(1)
  if (tab === 'favorite' && !favoriteLoaded.value) loadFavorites(1)
  if (tab === 'after-sale' && !afterSaleLoaded.value) loadAfterSales(1)
}

async function handleDeleteReview(item) {
  const confirmed = await ElMessageBox.confirm(
    '删除后这条评价不会再展示在商品详情页，且无法恢复。确定删除吗？',
    '删除评价',
    { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' }
  ).catch(() => false)
  if (!confirmed) return
  deletingReviewId.value = item.id
  try {
    const res = await deleteMyReviewApi(item.id)
    ElMessage.success(res.msg || '评价已删除')
    const nextPage = reviews.value.length === 1 && reviewPage.value > 1 ? reviewPage.value - 1 : reviewPage.value
    await loadReviews(nextPage)
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    deletingReviewId.value = null
  }
}

function shortTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : ''
}

/* ================= 我的收藏 ================= */
const favorites = ref([])
const favoriteLoading = ref(false)
const favoritePage = ref(1)
const favoriteSize = 8
const favoriteTotal = ref(0)
const favoriteLoaded = ref(false)
const cancelingId = ref(null)

async function loadFavorites(page = favoritePage.value) {
  favoriteLoading.value = true
  try {
    const res = await getFavoritePageApi({ page, size: favoriteSize })
    favorites.value = res.data?.records || []
    favoriteTotal.value = Number(res.data?.total || 0)
    favoritePage.value = page
    favoriteLoaded.value = true
  } catch {
    favorites.value = []
    favoriteTotal.value = 0
  } finally {
    favoriteLoading.value = false
  }
}

async function handleCancelFavorite(item) {
  const confirmed = await ElMessageBox.confirm(
    `确定取消收藏「${item.spuName}」吗？取消后可以重新收藏。`,
    '取消收藏',
    { confirmButtonText: '取消收藏', cancelButtonText: '留着', type: 'warning' }
  ).catch(() => false)
  if (!confirmed) return
  cancelingId.value = item.id
  try {
    const res = await cancelFavoriteApi(item.spuId)
    ElMessage.success(res.msg || '已取消收藏')
    const nextPage = favorites.value.length === 1 && favoritePage.value > 1 ? favoritePage.value - 1 : favoritePage.value
    await loadFavorites(nextPage)
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    cancelingId.value = null
  }
}

function openProduct(item) {
  if (item.spuStatus !== 1) {
    ElMessage.info('这件商品已下架，暂时不能购买')
    return
  }
  router.push(`/product/${item.spuId}`)
}

/* ================= 退款 / 售后 ================= */
const afterSales = ref([])
const afterSaleLoading = ref(false)
const afterSalePage = ref(1)
const afterSaleSize = 5
const afterSaleTotal = ref(0)
const afterSaleLoaded = ref(false)
const cancelingAfterSaleId = ref(null)

const afterSaleStatusMeta = {
  PENDING: { text: '待商家处理', type: 'warning' },
  APPROVED: { text: '商家已同意', type: 'success' },
  REJECTED: { text: '商家已驳回', type: 'danger' },
  CANCELLED: { text: '已撤销', type: 'info' },
  COMPLETED: { text: '已退款', type: 'success' }
}

function afterSaleStatus(item) {
  return afterSaleStatusMeta[item.status] || { text: item.statusDesc || item.status, type: 'info' }
}

async function loadAfterSales(page = afterSalePage.value) {
  afterSaleLoading.value = true
  try {
    const res = await getMyAfterSalePageApi({ page, size: afterSaleSize })
    afterSales.value = res.data?.records || []
    afterSaleTotal.value = Number(res.data?.total || 0)
    afterSalePage.value = page
    afterSaleLoaded.value = true
  } catch {
    afterSales.value = []
    afterSaleTotal.value = 0
  } finally {
    afterSaleLoading.value = false
  }
}

async function handleCancelAfterSale(item) {
  const confirmed = await ElMessageBox.confirm(
    `确定撤销售后申请「${item.afterSaleNo}」吗？撤销后可以重新申请。`,
    '撤销售后申请',
    { confirmButtonText: '确认撤销', cancelButtonText: '再等等', type: 'warning' }
  ).catch(() => false)
  if (!confirmed) return
  cancelingAfterSaleId.value = item.id
  try {
    const res = await cancelAfterSaleApi(item.id)
    ElMessage.success(res.msg || '已撤销售后申请')
    const nextPage = afterSales.value.length === 1 && afterSalePage.value > 1
      ? afterSalePage.value - 1
      : afterSalePage.value
    await loadAfterSales(nextPage)
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    cancelingAfterSaleId.value = null
  }
}

onMounted(async () => {
  initProfileForm()
  try {
    // 登录接口不带手机号，进个人中心时拉一次完整资料
    await userStore.fetchProfile()
    initProfileForm()
  } catch {
    // 登录态失效由拦截器处理
  }
  loadAddresses()
  loadReviews(1)
  loadFavorites(1)
  loadAfterSales(1)
  if (route.query.tab === 'after-sale') {
    switchTab('after-sale')
  }
})
</script>

<template>
  <div class="profile-page">
    <section class="profile-hero">
      <div class="hero-main">
        <button type="button" class="avatar-trigger" title="更换头像" @click="openProfileEditor">
          <el-avatar :size="56" :src="userStore.profile?.avatar || undefined" class="hero-avatar">
            {{ (userStore.displayName || '客').slice(0, 1) }}
          </el-avatar>
          <span class="avatar-mask">换头像</span>
        </button>
        <div class="hero-info">
          <div class="hero-name">
            {{ userStore.displayName }}
            <el-tag type="success" effect="light" round size="small">顾客</el-tag>
          </div>
          <div class="hero-sub">
            账号 {{ userStore.profile?.username }}
            <span v-if="userStore.profile?.phone"> · {{ userStore.profile.phone }}</span>
          </div>
        </div>
        <el-button plain size="small" class="hero-edit" @click="openProfileEditor">编辑资料</el-button>
      </div>
      <div class="hero-side">
        <div class="hero-stats">
          <div class="stat">
            <div class="stat-value">{{ addressCount }}</div>
            <div class="stat-label">收货地址</div>
          </div>
          <div class="stat">
            <div class="stat-value">{{ reviewTotal }}</div>
            <div class="stat-label">我的评价</div>
          </div>
          <div class="stat">
            <div class="stat-value">{{ favoriteTotal }}</div>
            <div class="stat-label">我的收藏</div>
          </div>
          <div class="stat">
            <div class="stat-value">{{ afterSaleTotal }}</div>
            <div class="stat-label">退款/售后</div>
          </div>
        </div>
      </div>
    </section>

    <div class="seg-tabs">
      <button type="button" class="seg-btn" :class="{ active: activeTab === 'profile' }" @click="switchTab('profile')">
        个人资料
      </button>
      <button type="button" class="seg-btn" :class="{ active: activeTab === 'address' }" @click="switchTab('address')">
        收货地址簿
        <span class="seg-count">{{ addressCount }}</span>
      </button>
      <button type="button" class="seg-btn" :class="{ active: activeTab === 'review' }" @click="switchTab('review')">
        我的评价
        <span class="seg-count">{{ reviewTotal }}</span>
      </button>
      <button type="button" class="seg-btn" :class="{ active: activeTab === 'favorite' }" @click="switchTab('favorite')">
        我的收藏
        <span class="seg-count">{{ favoriteTotal }}</span>
      </button>
      <button type="button" class="seg-btn" :class="{ active: activeTab === 'after-sale' }" @click="switchTab('after-sale')">
        退款/售后
        <span class="seg-count">{{ afterSaleTotal }}</span>
      </button>
    </div>

    <!-- 个人资料 -->
    <section v-if="activeTab === 'profile'" class="panel">
      <div class="panel-head">
        <div>
          <h3>个人资料</h3>
          <p class="muted">头像和昵称会展示在顶栏与评价中；手机号可用于订单联系</p>
        </div>
      </div>

      <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-width="86px" class="profile-form">
        <el-form-item label="头像">
          <div class="avatar-editor">
            <el-avatar :size="76" :src="profileForm.avatar || undefined" class="avatar-preview">
              {{ (profileForm.nickname || '客').slice(0, 1) }}
            </el-avatar>
            <div class="avatar-actions">
              <el-upload
                :show-file-list="false"
                :before-upload="beforeAvatarUpload"
                :http-request="handleAvatarUpload"
                accept="image/jpeg,image/png,image/gif,image/webp"
              >
                <el-button size="small" :loading="uploadingAvatar">上传图片</el-button>
              </el-upload>
              <el-button v-if="profileForm.avatar" size="small" text type="danger" @click="clearAvatar">
                恢复默认头像
              </el-button>
              <div class="avatar-tip">支持 jpg / png / gif / webp，不超过 5MB</div>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="profileForm.nickname" maxlength="50" show-word-limit placeholder="例如：花小满" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="profileForm.phone" maxlength="11" placeholder="11 位手机号（可留空）" />
        </el-form-item>
        <el-form-item label="登录账号">
          <el-input :model-value="userStore.profile?.username" disabled />
          <span class="form-tip">登录账号与角色不可修改</span>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="savingProfile" @click="submitProfile">保存资料</el-button>
          <el-button @click="openProfileEditor">还原</el-button>
        </el-form-item>
      </el-form>
    </section>

    <!-- 修改密码（个人资料页签内） -->
    <section v-if="activeTab === 'profile'" class="panel">
      <div class="panel-head">
        <div>
          <h3>修改密码</h3>
          <p class="muted">校验原密码后可更换登录密码，修改成功后会自动退出，请用新密码重新登录</p>
        </div>
      </div>
      <PasswordCard />
    </section>

    <!-- 地址簿 -->
    <section v-else-if="activeTab === 'address'" class="panel">
      <div class="panel-head">
        <div>
          <h3>收货地址</h3>
          <p class="muted">最多保存 20 条，结算时默认选中「默认地址」</p>
        </div>
        <div class="head-actions">
          <el-button :loading="addressLoading" @click="loadAddresses">刷新</el-button>
          <el-button type="primary" :disabled="addressCount >= 20" @click="openCreateAddress">新增地址</el-button>
        </div>
      </div>

      <div v-loading="addressLoading" class="address-grid">
        <article v-for="item in addresses" :key="item.id" class="address-card" :class="{ 'is-default': item.isDefault === 1 }">
          <div class="card-top">
            <div class="receiver">
              <span class="receiver-name">{{ item.receiverName }}</span>
              <span class="receiver-phone">{{ item.receiverPhone }}</span>
            </div>
            <el-tag v-if="item.isDefault === 1" type="danger" effect="light" round size="small">默认</el-tag>
          </div>
          <div class="address-text">{{ fullAddress(item) }}</div>
          <div class="card-actions">
            <el-button
              v-if="item.isDefault !== 1"
              link
              type="primary"
              :loading="defaultingId === item.id"
              @click="handleSetDefault(item)"
            >
              设为默认
            </el-button>
            <span v-else class="default-hint">结算默认使用</span>
            <div class="spacer" />
            <el-button link type="primary" @click="openEditAddress(item)">编辑</el-button>
            <el-button
              link
              type="danger"
              :loading="deletingAddressId === item.id"
              @click="handleDeleteAddress(item)"
            >
              删除
            </el-button>
          </div>
        </article>

        <div v-if="!addressLoading && !addresses.length" class="address-empty">
          <el-empty description="还没有收货地址，先添加一条常用地址" :image-size="96">
            <el-button type="primary" @click="openCreateAddress">新增地址</el-button>
          </el-empty>
        </div>
      </div>

      <p class="panel-foot">提示：地址只属于当前账号，其他顾客即使知道 id 也无法读取或修改。</p>
    </section>

    <!-- 我的评价 -->
    <section v-else-if="activeTab === 'review'" class="panel">
      <div class="panel-head">
        <div>
          <h3>我的评价</h3>
          <p class="muted">订单完成后在「我的订单」里评价；这里可以查看商家回复或删除自己的评价</p>
        </div>
        <div class="head-actions">
          <el-button :loading="reviewLoading" @click="loadReviews(reviewPage)">刷新</el-button>
          <el-button plain @click="router.push('/orders')">去我的订单</el-button>
        </div>
      </div>

      <div v-loading="reviewLoading" class="review-list">
        <article v-for="item in reviews" :key="item.id" class="review-card">
          <div class="review-product">
            <el-image
              :src="item.mainImage"
              fit="cover"
              class="review-img"
              :preview-src-list="item.mainImage ? [item.mainImage] : []"
              preview-teleported
            />
            <div class="product-main">
              <div class="product-name">{{ item.productName }}</div>
              <div class="product-spec">{{ item.specName }}</div>
            </div>
            <el-button
              link
              type="danger"
              class="review-delete"
              :loading="deletingReviewId === item.id"
              @click="handleDeleteReview(item)"
            >
              删除
            </el-button>
          </div>

          <div class="review-meta">
            <el-rate :model-value="item.rating" disabled size="small" />
            <span class="rating-text">{{ item.rating }} 分</span>
            <el-tag v-if="item.isAnonymous === 1" type="info" effect="plain" round size="small">匿名</el-tag>
            <span class="review-time">{{ shortTime(item.createTime) }}</span>
          </div>

          <p class="review-content">{{ item.content }}</p>

          <div v-if="item.imageList?.length" class="review-images">
            <el-image
              v-for="(img, index) in item.imageList"
              :key="img + index"
              :src="img"
              fit="cover"
              class="review-image"
              :preview-src-list="item.imageList"
              :initial-index="index"
              preview-teleported
            />
          </div>

          <div v-if="item.reply" class="reply-box">
            <div class="reply-title">
              商家回复
              <span v-if="item.replyTime" class="reply-time">{{ shortTime(item.replyTime) }}</span>
            </div>
            <p class="reply-content">{{ item.reply }}</p>
          </div>
        </article>

        <div v-if="!reviewLoading && !reviews.length" class="review-empty">
          <el-empty description="还没有评价，完成订单后就能给花束打分啦" :image-size="96">
            <el-button type="primary" plain @click="router.push('/orders')">去我的订单</el-button>
          </el-empty>
        </div>
      </div>

      <div v-if="reviewTotal > reviewSize" class="pager">
        <el-pagination
          layout="prev, pager, next"
          :current-page="reviewPage"
          :page-size="reviewSize"
          :total="reviewTotal"
          background
          @current-change="loadReviews"
        />
      </div>
    </section>

    <!-- 我的收藏 -->
    <section v-else-if="activeTab === 'favorite'" class="panel">
      <div class="panel-head">
        <div>
          <h3>我的收藏</h3>
          <p class="muted">在商品详情页点「收藏」即可加入；下架商品仍保留收藏记录</p>
        </div>
        <div class="head-actions">
          <el-button :loading="favoriteLoading" @click="loadFavorites(favoritePage)">刷新</el-button>
          <el-button plain @click="router.push('/products')">去逛逛</el-button>
        </div>
      </div>

      <div v-loading="favoriteLoading" class="favorite-grid">
        <article v-for="item in favorites" :key="item.id" class="favorite-card">
          <div class="favorite-cover" @click="openProduct(item)">
            <el-image :src="item.mainImage" fit="cover" class="favorite-img">
              <template #error><div class="favorite-fallback">❀</div></template>
            </el-image>
            <el-tag v-if="item.spuStatus !== 1" type="info" effect="dark" class="off-tag">已下架</el-tag>
          </div>
          <div class="favorite-body">
            <div class="favorite-name" :title="item.spuName" @click="openProduct(item)">{{ item.spuName }}</div>
            <div class="favorite-sub">{{ item.shopName || '花间集自营' }}</div>
            <div class="favorite-foot">
              <span class="favorite-price">¥{{ Number(item.minPrice ?? 0).toFixed(2) }}</span>
              <div class="favorite-actions">
                <el-button link type="primary" :disabled="item.spuStatus !== 1" @click="openProduct(item)">去看看</el-button>
                <el-button
                  link
                  type="danger"
                  :loading="cancelingId === item.id"
                  @click="handleCancelFavorite(item)"
                >
                  取消
                </el-button>
              </div>
            </div>
          </div>
        </article>

        <div v-if="!favoriteLoading && !favorites.length" class="favorite-empty">
          <el-empty description="还没有收藏的花，看到喜欢的点个收藏吧" :image-size="96">
            <el-button type="primary" plain @click="router.push('/products')">去挑一束</el-button>
          </el-empty>
        </div>
      </div>

      <div v-if="favoriteTotal > favoriteSize" class="pager">
        <el-pagination
          layout="prev, pager, next"
          :current-page="favoritePage"
          :page-size="favoriteSize"
          :total="favoriteTotal"
          background
          @current-change="loadFavorites"
        />
      </div>

      <p class="panel-foot">提示：收藏按 SPU 维度记录，同一商品重复收藏不会产生多条记录。</p>
    </section>

    <!-- 退款 / 售后 -->
    <section v-else class="panel">
      <div class="panel-head">
        <div>
          <h3>退款 / 售后</h3>
          <p class="muted">已支付、已发货或已完成的订单可以申请；待商家处理的申请可撤销</p>
        </div>
        <div class="head-actions">
          <el-button :loading="afterSaleLoading" @click="loadAfterSales(afterSalePage)">刷新</el-button>
          <el-button plain @click="router.push('/orders')">去我的订单</el-button>
        </div>
      </div>

      <div v-loading="afterSaleLoading" class="after-sale-list">
        <article v-for="item in afterSales" :key="item.id" class="after-sale-card">
          <header class="as-head">
            <div class="as-no">
              <span class="as-code">{{ item.afterSaleNo }}</span>
              <span class="as-time">{{ shortTime(item.createTime) }}</span>
            </div>
            <el-tag :type="afterSaleStatus(item).type" effect="plain" round>
              {{ afterSaleStatus(item).text }}
            </el-tag>
          </header>

          <div class="as-body">
            <div class="as-main">
              <div class="as-products">{{ item.productSummary || '订单商品' }}</div>
              <div class="as-sub">{{ item.shopName || '花间集' }} · 订单 {{ item.orderNo }}</div>
            </div>
            <div class="as-amount">
              <span>申请退款</span>
              <strong>¥{{ Number(item.refundAmount).toFixed(2) }}</strong>
            </div>
          </div>

          <div class="as-meta">
            <el-tag size="small" effect="plain">{{ item.typeDesc || item.type }}</el-tag>
            <span class="as-reason">{{ item.reason }}</span>
          </div>

          <p v-if="item.description" class="as-desc">{{ item.description }}</p>

          <div v-if="item.imageList?.length" class="as-images">
            <el-image
              v-for="(img, idx) in item.imageList"
              :key="idx"
              :src="img"
              fit="cover"
              :preview-src-list="item.imageList"
              :initial-index="idx"
              preview-teleported
              class="as-image"
            />
          </div>

          <footer class="as-footer">
            <span class="as-foot-hint">
              {{ item.status === 'PENDING' ? '商家一般会在 24 小时内处理' : (item.handleRemark || '') }}
            </span>
            <el-button
              v-if="item.status === 'PENDING'"
              link
              type="danger"
              :loading="cancelingAfterSaleId === item.id"
              @click="handleCancelAfterSale(item)"
            >
              撤销售后
            </el-button>
          </footer>
        </article>

        <div v-if="!afterSaleLoading && !afterSales.length" class="after-sale-empty">
          <el-empty description="还没有售后申请；订单遇到问题时可在「我的订单」里发起" :image-size="96">
            <el-button type="primary" plain @click="router.push('/orders')">去我的订单</el-button>
          </el-empty>
        </div>
      </div>

      <div v-if="afterSaleTotal > afterSaleSize" class="pager">
        <el-pagination
          layout="prev, pager, next"
          :current-page="afterSalePage"
          :page-size="afterSaleSize"
          :total="afterSaleTotal"
          background
          @current-change="loadAfterSales"
        />
      </div>

      <p class="panel-foot">提示：同一订单同一时刻只能有一条待处理申请；撤销后可重新申请。</p>
    </section>

    <el-dialog v-model="addressDialog" :title="addressDialogTitle" width="540px" destroy-on-close>
      <el-form ref="addressFormRef" :model="addressForm" :rules="addressRules" label-width="86px">
        <el-form-item label="收货人" prop="receiverName">
          <el-input v-model="addressForm.receiverName" maxlength="30" placeholder="例如：花小满" />
        </el-form-item>
        <el-form-item label="手机号" prop="receiverPhone">
          <el-input v-model="addressForm.receiverPhone" maxlength="11" placeholder="11 位手机号" />
        </el-form-item>
        <el-form-item label="省 / 市 / 区">
          <div class="region-row">
            <el-input v-model="addressForm.province" maxlength="30" placeholder="省" />
            <el-input v-model="addressForm.city" maxlength="30" placeholder="市" />
            <el-input v-model="addressForm.district" maxlength="30" placeholder="区/县" />
          </div>
        </el-form-item>
        <el-form-item label="详细地址" prop="detailAddress">
          <el-input
            v-model="addressForm.detailAddress"
            type="textarea"
            :rows="2"
            maxlength="150"
            show-word-limit
            placeholder="街道、门牌号、楼栋房间号"
          />
        </el-form-item>
        <el-form-item label="默认地址">
          <el-switch v-model="addressForm.isDefault" :active-value="1" :inactive-value="0" />
          <span class="form-tip">同一账号只会保留一个默认地址</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addressDialog = false">取消</el-button>
        <el-button type="primary" :loading="savingAddress" @click="submitAddress">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.profile-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.profile-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 22px 26px;
  background: linear-gradient(120deg, #fff6f8 0%, #fff 55%, #fdf1f5 100%);
  border: 1px solid var(--flower-border);
  border-radius: 16px;
}

.hero-main {
  display: flex;
  align-items: center;
  gap: 14px;
}

.avatar-trigger {
  position: relative;
  padding: 0;
  border: none;
  background: transparent;
  cursor: pointer;
  border-radius: 50%;
  flex-shrink: 0;
  line-height: 0;
}

.avatar-mask {
  position: absolute;
  inset: 0;
  display: grid;
  place-items: center;
  border-radius: 50%;
  background: rgba(58, 36, 44, 0.55);
  color: #fff;
  font-size: 12px;
  line-height: 1;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.avatar-trigger:hover .avatar-mask {
  opacity: 1;
}

.hero-side {
  display: flex;
  align-items: center;
  gap: 20px;
}

.hero-edit {
  flex-shrink: 0;
}

.avatar-editor {
  display: flex;
  align-items: center;
  gap: 16px;
}

.profile-form {
  max-width: 520px;
}

.avatar-preview {
  background: var(--flower-primary-light);
  color: var(--flower-primary);
  font-size: 26px;
  font-weight: 600;
  flex-shrink: 0;
}

.avatar-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 6px;
}

.avatar-tip {
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.hero-avatar {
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
  font-size: 19px;
  font-weight: 700;
}

.hero-sub {
  margin-top: 6px;
  font-size: 12.5px;
  color: var(--flower-text-secondary);
}

.hero-stats {
  display: flex;
  gap: 28px;
}

.stat {
  text-align: center;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: var(--flower-primary);
}

.stat-label {
  margin-top: 2px;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.seg-tabs {
  display: inline-flex;
  align-self: flex-start;
  gap: 6px;
  padding: 5px;
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 12px;
}

.seg-btn {
  border: none;
  background: transparent;
  padding: 9px 18px;
  border-radius: 9px;
  font-size: 13.5px;
  color: var(--flower-text-secondary);
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
}

.seg-btn:hover {
  color: var(--flower-primary);
}

.seg-btn.active {
  background: var(--flower-primary-light);
  color: var(--flower-primary);
  font-weight: 600;
}

.seg-count {
  min-width: 18px;
  padding: 0 5px;
  height: 18px;
  line-height: 18px;
  border-radius: 999px;
  background: #fff;
  font-size: 11px;
  text-align: center;
}

.panel {
  padding: 18px 22px 20px;
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 16px;
}

.panel-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

h3 {
  margin: 0;
  font-size: 16px;
}

.muted {
  margin: 5px 0 0;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.head-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.address-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(290px, 1fr));
  gap: 12px;
  min-height: 120px;
}

.address-card {
  display: flex;
  flex-direction: column;
  padding: 14px 16px;
  border: 1px solid var(--flower-border);
  border-radius: 12px;
  background: #fffdfd;
}

.address-card.is-default {
  border-color: #f3b7c6;
  background: linear-gradient(180deg, #fff8fa, #fff);
}

.card-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.receiver-name {
  font-size: 14px;
  font-weight: 600;
}

.receiver-phone {
  margin-left: 8px;
  font-size: 12.5px;
  color: var(--flower-text-secondary);
}

.address-text {
  margin-top: 8px;
  min-height: 38px;
  font-size: 12.5px;
  line-height: 1.6;
  color: #5b4650;
}

.card-actions {
  display: flex;
  align-items: center;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px dashed var(--flower-border);
  font-size: 12px;
}

.card-actions :deep(.el-button) {
  margin-left: 0;
  font-size: 12px;
}

.spacer {
  flex: 1;
}

.default-hint {
  font-size: 11.5px;
  color: var(--flower-primary);
}

.address-empty {
  grid-column: 1 / -1;
  display: flex;
  justify-content: center;
}

.panel-foot {
  margin: 14px 0 0;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.review-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 120px;
}

.review-card {
  padding: 14px 16px;
  border: 1px solid var(--flower-border);
  border-radius: 12px;
}

.review-product {
  display: flex;
  align-items: center;
  gap: 10px;
}

.review-img {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  flex-shrink: 0;
}

.product-main {
  flex: 1;
  min-width: 0;
}

.product-name {
  font-size: 13.5px;
  font-weight: 600;
}

.product-spec {
  margin-top: 3px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.review-delete {
  font-size: 12px;
}

.review-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 10px;
  flex-wrap: wrap;
}

.rating-text {
  font-size: 12px;
  color: var(--flower-primary);
  font-weight: 600;
}

.review-time {
  margin-left: auto;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.review-content {
  margin: 8px 0 0;
  font-size: 13px;
  line-height: 1.75;
  color: #4b3941;
  word-break: break-word;
}

.review-images {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 10px;
}

.review-image {
  width: 64px;
  height: 64px;
  border-radius: 8px;
}

.reply-box {
  margin-top: 12px;
  padding: 10px 12px;
  background: var(--flower-bg);
  border-radius: 10px;
}

.reply-title {
  font-size: 12px;
  font-weight: 600;
  color: var(--flower-primary);
}

.reply-time {
  margin-left: 8px;
  font-weight: 400;
  color: var(--flower-text-secondary);
}

.reply-content {
  margin: 5px 0 0;
  font-size: 12.5px;
  line-height: 1.7;
  color: #5b4650;
}

.review-empty {
  display: flex;
  justify-content: center;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}

.favorite-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 14px;
  min-height: 120px;
}

.favorite-card {
  border: 1px solid var(--flower-border);
  border-radius: 12px;
  overflow: hidden;
  background: #fff;
  transition: box-shadow 0.2s ease, transform 0.2s ease;
}

.favorite-card:hover {
  box-shadow: 0 8px 24px rgba(217, 79, 114, 0.1);
  transform: translateY(-2px);
}

.favorite-cover {
  position: relative;
  height: 150px;
  cursor: pointer;
  background: #fdf1f4;
}

.favorite-img {
  width: 100%;
  height: 100%;
}

.favorite-fallback {
  height: 100%;
  display: grid;
  place-items: center;
  font-size: 26px;
  color: #e8a8ba;
}

.off-tag {
  position: absolute;
  top: 8px;
  left: 8px;
}

.favorite-body {
  padding: 10px 12px 12px;
}

.favorite-name {
  font-size: 13px;
  font-weight: 600;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  cursor: pointer;
}

.favorite-sub {
  margin-top: 4px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.favorite-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 10px;
}

.favorite-price {
  font-size: 15px;
  font-weight: 700;
  color: var(--flower-primary);
}

.favorite-actions :deep(.el-button) {
  margin-left: 0;
  font-size: 12px;
}

.favorite-actions {
  display: flex;
  gap: 6px;
}

.favorite-empty {
  grid-column: 1 / -1;
  display: flex;
  justify-content: center;
}

.after-sale-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 120px;
}

.after-sale-card {
  border: 1px solid var(--flower-border);
  border-radius: 12px;
  padding: 14px 16px;
  background: #fff;
}

.as-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 10px;
  border-bottom: 1px dashed var(--flower-border);
}

.as-no {
  display: flex;
  align-items: baseline;
  gap: 10px;
  min-width: 0;
}

.as-code {
  font-size: 12.5px;
  font-weight: 600;
  letter-spacing: 0.3px;
}

.as-time {
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.as-body {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  margin-top: 12px;
}

.as-main {
  min-width: 0;
}

.as-products {
  font-size: 13.5px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.as-sub {
  margin-top: 4px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.as-amount {
  flex-shrink: 0;
  display: flex;
  align-items: baseline;
  gap: 6px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.as-amount strong {
  font-size: 16px;
  color: var(--flower-primary);
}

.as-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 10px;
  font-size: 12px;
}

.as-reason {
  color: #8a5a68;
}

.as-desc {
  margin: 10px 0 0;
  font-size: 12.5px;
  line-height: 1.7;
  color: #5c4a50;
}

.as-images {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 10px;
}

.as-image {
  width: 64px;
  height: 64px;
  border-radius: 8px;
}

.as-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: 12px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.as-foot-hint {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.after-sale-empty {
  display: flex;
  justify-content: center;
}

.region-row {
  display: flex;
  gap: 8px;
  width: 100%;
}

.form-tip {
  margin-left: 10px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

@media (max-width: 860px) {
  .profile-hero {
    flex-direction: column;
    align-items: flex-start;
  }

  .panel-head {
    flex-direction: column;
  }

  .address-grid {
    grid-template-columns: 1fr;
  }
}
</style>
