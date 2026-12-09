<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProductDetailApi, getProductReviewApi, getProductReviewSummaryApi } from '@/api/catalog'
import { addCartApi } from '@/api/cart'
import { addFavoriteApi, cancelFavoriteApi, checkFavoriteApi } from '@/api/favorite'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const adding = ref(false)
const favorited = ref(false)
const favoriteLoading = ref(false)

const detail = ref(null)
const summary = ref(null)
const reviews = ref([])
const reviewPage = ref(1)
const reviewTotal = ref(0)
const reviewSize = 5
const loading = ref(false)
const reviewLoading = ref(false)
const notFound = ref(false)

const selectedSkuId = ref(null)
const quantity = ref(1)

const selectedSku = computed(() => {
  if (!detail.value) return null
  return (detail.value.skus || []).find((sku) => sku.id === selectedSkuId.value) || null
})

const gallery = computed(() => {
  if (!detail.value) return []
  const list = [detail.value.mainImage, ...(detail.value.images || [])]
  return [...new Set(list.filter(Boolean))]
})

const activeImage = ref('')

const priceLabel = computed(() => {
  if (!detail.value) return ''
  const min = detail.value.minPrice
  const max = detail.value.maxPrice
  if (min == null) return '—'
  if (max == null || Number(min) === Number(max)) return `¥${Number(min).toFixed(2)}`
  return `¥${Number(min).toFixed(2)} - ¥${Number(max).toFixed(2)}`
})

const displayPrice = computed(() => {
  if (selectedSku.value) return Number(selectedSku.value.price).toFixed(2)
  if (detail.value?.minPrice != null) return Number(detail.value.minPrice).toFixed(2)
  return '—'
})

const soldOut = computed(() => !!selectedSku.value && Number(selectedSku.value.stock) <= 0)

const ratingStars = computed(() => (summary.value?.avgRating ? Number(summary.value.avgRating) : 0))

const distRows = computed(() => {
  const dist = summary.value?.ratingDist || {}
  const total = Number(summary.value?.reviewCount || 0)
  return [5, 4, 3, 2, 1].map((star) => ({
    star,
    count: Number(dist[star] ?? dist[String(star)] ?? 0),
    percent: total ? (Number(dist[star] ?? dist[String(star)] ?? 0) / total) * 100 : 0
  }))
})

const hasMoreReview = computed(() => reviews.value.length < reviewTotal.value)

async function loadDetail() {
  loading.value = true
  notFound.value = false
  detail.value = null
  summary.value = null
  reviews.value = []
  reviewTotal.value = 0
  reviewPage.value = 1
  try {
    const res = await getProductDetailApi(route.params.id)
    detail.value = res.data
    activeImage.value = res.data.mainImage || (res.data.images || [])[0] || ''
    const skus = res.data.skus || []
    const firstAvailable = skus.find((sku) => Number(sku.stock) > 0) || skus[0]
    selectedSkuId.value = firstAvailable ? firstAvailable.id : null
    quantity.value = 1
    loadFavorite(res.data.id)
    loadSummary()
    loadReviews(1, true)
  } catch {
    notFound.value = true
  } finally {
    loading.value = false
  }
}

async function loadSummary() {
  try {
    const res = await getProductReviewSummaryApi(route.params.id)
    summary.value = res.data
  } catch {
    summary.value = null
  }
}

async function loadReviews(page = 1, replace = false) {
  reviewLoading.value = true
  try {
    const res = await getProductReviewApi(route.params.id, { page, size: reviewSize })
    const records = res.data?.records || []
    reviews.value = replace ? records : [...reviews.value, ...records]
    reviewTotal.value = Number(res.data?.total || 0)
    reviewPage.value = page
  } catch {
    if (replace) reviews.value = []
  } finally {
    reviewLoading.value = false
  }
}

async function loadFavorite(spuId) {
  favorited.value = false
  try {
    const res = await checkFavoriteApi(spuId)
    favorited.value = res.data === true
  } catch {
    favorited.value = false
  }
}

async function toggleFavorite() {
  if (!detail.value) return
  favoriteLoading.value = true
  try {
    if (favorited.value) {
      const res = await cancelFavoriteApi(detail.value.id)
      favorited.value = false
      ElMessage.success(res.msg || '已取消收藏')
    } else {
      const res = await addFavoriteApi(detail.value.id)
      favorited.value = true
      ElMessage.success(res.msg || '收藏成功')
    }
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    favoriteLoading.value = false
  }
}

function pickSku(sku) {
  selectedSkuId.value = sku.id
  quantity.value = 1
}

function changeQuantity(value) {
  quantity.value = value
}

function goBackToList() {
  router.push('/products')
}

function goCategory() {
  if (detail.value?.categoryId) {
    router.push({ path: '/products', query: { categoryId: detail.value.categoryId } })
  } else {
    router.push('/products')
  }
}

/** 加购 / 立即购买 */
async function addToCart() {
  if (!selectedSku.value || soldOut.value) return
  adding.value = true
  try {
    await addCartApi({ skuId: selectedSku.value.id, count: quantity.value })
    ElMessage.success('已加入购物车')
    cartStore.refresh()
  } catch {
    // 库存/下架等错误由拦截器提示
  } finally {
    adding.value = false
  }
}

function buyNow() {
  if (!selectedSku.value || soldOut.value) return
  router.push({
    path: '/checkout',
    query: {
      spuId: detail.value.id,
      skuId: selectedSku.value.id,
      count: quantity.value
    }
  })
}

function reviewName(review) {
  return review.isAnonymous ? '匿名花友' : review.userNickname || '花友'
}

function reviewAvatar(review) {
  if (review.isAnonymous) return '匿'
  return (review.userNickname || '花').slice(0, 1)
}

function formatTime(time) {
  if (!time) return ''
  return String(time).replace('T', ' ').slice(0, 16)
}

watch(
  () => route.params.id,
  (id) => {
    if (id && route.name === 'CustomerProductDetail') loadDetail()
  },
  { immediate: true }
)
</script>

<template>
  <div class="detail-page">
    <el-skeleton v-if="loading" :rows="8" animated />

    <el-empty v-else-if="notFound" description="这个商品不存在或已下架" :image-size="130">
      <el-button type="primary" @click="goBackToList">去逛其他鲜花</el-button>
    </el-empty>

    <template v-else-if="detail">
      <el-breadcrumb separator="/" class="crumb">
        <el-breadcrumb-item :to="{ path: '/products' }">全部鲜花</el-breadcrumb-item>
        <el-breadcrumb-item v-if="detail.categoryName" :to="{ path: '/products', query: { categoryId: detail.categoryId } }">
          {{ detail.categoryName }}
        </el-breadcrumb-item>
        <el-breadcrumb-item>{{ detail.name }}</el-breadcrumb-item>
      </el-breadcrumb>

      <section class="main-card">
        <div class="gallery">
          <div class="main-image">
            <el-image :src="activeImage" fit="cover" class="main-img">
              <template #error><div class="thumb-fallback">❀</div></template>
            </el-image>
          </div>
          <div v-if="gallery.length > 1" class="thumbs">
            <div
              v-for="img in gallery"
              :key="img"
              class="thumb"
              :class="{ active: img === activeImage }"
              @click="activeImage = img"
            >
              <el-image :src="img" fit="cover" class="thumb-img">
                <template #error><div class="thumb-fallback small">❀</div></template>
              </el-image>
            </div>
          </div>
        </div>

        <div class="info">
          <div class="tags">
            <el-tag v-if="detail.categoryName" size="small" effect="plain" @click="goCategory">
              {{ detail.categoryName }}
            </el-tag>
            <el-tag size="small" type="success" effect="plain">同城 2 小时送达</el-tag>
            <el-tag size="small" effect="plain">云南直采</el-tag>
          </div>

          <div class="title-row">
            <h1>{{ detail.name }}</h1>
            <el-button
              round
              size="small"
              class="fav-btn"
              :class="{ active: favorited }"
              :loading="favoriteLoading"
              @click="toggleFavorite"
            >
              {{ favorited ? '♥ 已收藏' : '♡ 收藏' }}
            </el-button>
          </div>

          <div class="rating-row">
            <el-rate :model-value="ratingStars" disabled size="small" />
            <span class="score">{{ summary?.avgRating ?? detail.avgRating ?? 0 }}</span>
            <span class="muted">{{ summary?.reviewCount ?? detail.reviewCount ?? 0 }} 条评价</span>
            <span v-if="summary?.reviewCount" class="muted">好评率 {{ summary.goodRate }}%</span>
          </div>

          <div class="price-panel">
            <span class="currency">¥</span>
            <span class="price">{{ displayPrice }}</span>
            <span class="range">{{ priceLabel }}</span>
            <span class="stock" :class="{ empty: soldOut }">
              {{ soldOut ? '该规格暂时售罄' : `库存 ${selectedSku?.stock ?? 0} 件` }}
            </span>
          </div>

          <div class="shop-line">
            <span class="shop-label">店铺</span>
            <router-link
              v-if="detail.merchantId"
              :to="`/shop/${detail.merchantId}`"
              class="shop-name link"
            >
              {{ detail.shopName || '进入店铺' }} →
            </router-link>
            <span v-else class="shop-name">{{ detail.shopName || '花间集自营' }}</span>
          </div>

          <div class="sku-block">
            <div class="block-label">选择规格</div>
            <div class="sku-list">
              <div
                v-for="sku in detail.skus"
                :key="sku.id"
                class="sku-item"
                :class="{ active: sku.id === selectedSkuId, disabled: Number(sku.stock) <= 0 }"
                @click="Number(sku.stock) > 0 && pickSku(sku)"
              >
                <span class="sku-name">{{ sku.specName }}</span>
                <span class="sku-price">¥{{ Number(sku.price).toFixed(2) }}</span>
                <span v-if="Number(sku.stock) <= 0" class="sku-out">售罄</span>
              </div>
            </div>
          </div>

          <div class="count-block">
            <div class="block-label">购买数量</div>
            <el-input-number
              :model-value="quantity"
              :min="1"
              :max="Math.max(Number(selectedSku?.stock ?? 1), 1)"
              :disabled="soldOut"
              @update:model-value="changeQuantity"
            />
          </div>

          <div class="actions">
            <el-button size="large" round :disabled="soldOut" :loading="adding" @click="addToCart">
              加入购物车
            </el-button>
            <el-button type="primary" size="large" round :disabled="soldOut" @click="buyNow">
              立即购买
            </el-button>
          </div>
          <p class="hint">同城 2 小时送达；加入购物车后可以和其他店铺的花一起结算，系统会按店铺自动拆单。</p>
        </div>
      </section>

      <section class="desc-card">
        <div class="card-head">
          <h2>商品详情</h2>
          <span class="muted">上架于 {{ formatTime(detail.createTime) }}</span>
        </div>
        <p class="desc-text">{{ detail.description || '商家还没有填写详细介绍。' }}</p>
      </section>

      <section class="review-card">
        <div class="card-head">
          <h2>买家评价<span class="count">（{{ reviewTotal }}）</span></h2>
        </div>

        <div class="review-body">
          <aside class="summary-panel">
            <div class="summary-score">{{ summary?.avgRating ?? '0.00' }}</div>
            <el-rate :model-value="ratingStars" disabled size="small" />
            <div class="summary-meta">
              共 {{ summary?.reviewCount ?? 0 }} 条 · 好评率 {{ summary?.goodRate ?? 0 }}%
            </div>
            <div class="dist">
              <div v-for="row in distRows" :key="row.star" class="dist-row">
                <span class="dist-star">{{ row.star }} 星</span>
                <div class="bar">
                  <div class="bar-inner" :style="{ width: `${row.percent}%` }"></div>
                </div>
                <span class="dist-count">{{ row.count }}</span>
              </div>
            </div>
          </aside>

          <div class="review-list">
            <el-empty v-if="!reviews.length && !reviewLoading" description="还没有人评价，买一束做第一个吧" :image-size="90" />

            <div v-for="review in reviews" :key="review.id" class="review-item">
              <div class="avatar">{{ reviewAvatar(review) }}</div>
              <div class="review-main">
                <div class="review-head">
                  <span class="nickname">{{ reviewName(review) }}</span>
                  <el-rate :model-value="review.rating" disabled size="small" />
                  <span class="time">{{ formatTime(review.createTime) }}</span>
                </div>
                <div class="spec">{{ review.specName || '—' }}</div>
                <p class="content">{{ review.content || '这位花友没有留下文字评价。' }}</p>
                <div v-if="review.imageList?.length" class="review-images">
                  <el-image
                    v-for="img in review.imageList"
                    :key="img"
                    :src="img"
                    fit="cover"
                    class="review-img"
                    :preview-src-list="review.imageList"
                  />
                </div>
                <div v-if="review.reply" class="reply">
                  <span class="reply-label">商家回复</span>
                  <span>{{ review.reply }}</span>
                </div>
              </div>
            </div>

            <div v-if="hasMoreReview" class="more-review">
              <el-button :loading="reviewLoading" @click="loadReviews(reviewPage + 1)">查看更多评价</el-button>
            </div>
          </div>
        </div>
      </section>
    </template>
  </div>
</template>

<style scoped>
.detail-page {
  padding-bottom: 30px;
}

.crumb {
  margin-bottom: 16px;
  font-size: 12.5px;
}

.main-card {
  display: grid;
  grid-template-columns: 440px 1fr;
  gap: 28px;
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 18px;
  padding: 22px;
}

.gallery .main-image {
  height: 380px;
  border-radius: 14px;
  overflow: hidden;
  background: #fdf1f4;
}

.main-img {
  width: 100%;
  height: 100%;
}

.thumb-fallback {
  height: 100%;
  display: grid;
  place-items: center;
  font-size: 48px;
  color: #e8a8ba;
}

.thumb-fallback.small {
  font-size: 20px;
}

.thumbs {
  display: flex;
  gap: 10px;
  margin-top: 12px;
  flex-wrap: wrap;
}

.thumb {
  width: 64px;
  height: 64px;
  border-radius: 10px;
  overflow: hidden;
  border: 2px solid transparent;
  cursor: pointer;
  background: #fdf1f4;
}

.thumb.active {
  border-color: var(--flower-primary);
}

.thumb-img {
  width: 100%;
  height: 100%;
}

.info {
  padding-top: 4px;
}

.tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.tags :deep(.el-tag) {
  cursor: default;
}

h1 {
  margin: 12px 0 10px;
  font-size: 24px;
  line-height: 1.4;
  letter-spacing: 0.5px;
}

.title-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
}

.title-row h1 {
  flex: 1;
  min-width: 0;
}

.fav-btn {
  flex-shrink: 0;
  margin-top: 14px;
  color: var(--flower-primary);
  border-color: #f2c3d0;
  background: #fff7f9;
}

.fav-btn.active {
  background: var(--flower-primary);
  border-color: var(--flower-primary);
  color: #fff;
}

.rating-row {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12.5px;
}

.score {
  font-size: 15px;
  font-weight: 700;
  color: var(--flower-primary);
}

.muted {
  color: var(--flower-text-secondary);
}

.price-panel {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 8px 12px;
  margin-top: 16px;
  padding: 14px 16px;
  border-radius: 12px;
  background: linear-gradient(90deg, #fff4f7, #fffafb);
}

.currency {
  color: var(--flower-primary);
  font-size: 15px;
}

.price {
  color: var(--flower-primary);
  font-size: 30px;
  font-weight: 700;
  line-height: 1;
}

.range {
  font-size: 12px;
  color: var(--flower-text-secondary);
  white-space: nowrap;
}

.stock {
  margin-left: auto;
  font-size: 12px;
  color: #7ba86d;
  white-space: nowrap;
}

.stock.empty {
  color: var(--flower-primary);
}

.shop-line {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 14px;
  font-size: 13px;
}

.shop-label {
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.shop-name {
  font-weight: 600;
}

.shop-name.link {
  color: var(--flower-primary);
}

.shop-name.link:hover {
  text-decoration: underline;
}

.block-label {
  font-size: 12px;
  color: var(--flower-text-secondary);
  margin-bottom: 8px;
}

.sku-block {
  margin-top: 18px;
}

.sku-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.sku-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 8px 14px;
  border-radius: 10px;
  border: 1px solid var(--flower-border);
  background: #fffdfd;
  font-size: 12.5px;
  cursor: pointer;
  min-width: 120px;
}

.sku-item:hover {
  border-color: #f0c4d2;
}

.sku-item.active {
  border-color: var(--flower-primary);
  background: var(--flower-primary-light);
}

.sku-item.disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.sku-price {
  color: var(--flower-primary);
  font-size: 12px;
}

.sku-out {
  font-size: 11px;
  color: var(--flower-text-secondary);
}

.count-block {
  margin-top: 18px;
}

.actions {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}

.actions :deep(.el-button) {
  min-width: 140px;
}

.hint {
  margin: 10px 0 0;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.desc-card,
.review-card {
  margin-top: 20px;
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 18px;
  padding: 20px 22px;
}

.card-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 14px;
}

h2 {
  margin: 0;
  font-size: 17px;
  letter-spacing: 1px;
}

.count {
  font-size: 12px;
  color: var(--flower-text-secondary);
  margin-left: 4px;
}

.desc-text {
  margin: 0;
  font-size: 13.5px;
  line-height: 2;
  color: #5b4449;
  white-space: pre-wrap;
}

.review-body {
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: 26px;
}

.summary-panel {
  border-right: 1px dashed var(--flower-border);
  padding-right: 20px;
}

.summary-score {
  font-size: 36px;
  font-weight: 700;
  color: var(--flower-primary);
  line-height: 1;
}

.summary-meta {
  margin: 8px 0 14px;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.dist-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
  margin-bottom: 6px;
}

.dist-star {
  width: 30px;
}

.bar {
  flex: 1;
  height: 6px;
  border-radius: 999px;
  background: #f6e7ec;
  overflow: hidden;
}

.bar-inner {
  height: 100%;
  background: linear-gradient(90deg, #f3b6c8, #d94f72);
  border-radius: 999px;
}

.dist-count {
  width: 22px;
  text-align: right;
}

.review-list {
  min-height: 120px;
}

.review-item {
  display: flex;
  gap: 12px;
  padding: 16px 0;
  border-bottom: 1px solid #f7edf0;
}

.review-item:first-child {
  padding-top: 0;
}

.avatar {
  width: 36px;
  height: 36px;
  flex: none;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: var(--flower-primary-light);
  color: var(--flower-primary-dark);
  font-size: 14px;
  font-weight: 600;
}

.review-main {
  flex: 1;
  min-width: 0;
}

.review-head {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.nickname {
  font-size: 13px;
  font-weight: 600;
}

.time {
  margin-left: auto;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.spec {
  margin-top: 4px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.content {
  margin: 8px 0 0;
  font-size: 13.5px;
  line-height: 1.8;
  color: #4a3b3f;
}

.review-images {
  display: flex;
  gap: 8px;
  margin-top: 10px;
}

.review-img {
  width: 84px;
  height: 84px;
  border-radius: 8px;
  overflow: hidden;
}

.reply {
  margin-top: 10px;
  padding: 10px 12px;
  border-radius: 8px;
  background: #fdf6f8;
  font-size: 12.5px;
  color: #7a4f5d;
  line-height: 1.7;
}

.reply-label {
  color: var(--flower-primary-dark);
  font-weight: 600;
  margin-right: 6px;
}

.more-review {
  display: flex;
  justify-content: center;
  margin-top: 18px;
}

@media (max-width: 1100px) {
  .main-card {
    grid-template-columns: 360px 1fr;
  }

  .review-body {
    grid-template-columns: 1fr;
  }

  .summary-panel {
    border-right: none;
    border-bottom: 1px dashed var(--flower-border);
    padding-right: 0;
    padding-bottom: 16px;
  }
}

@media (max-width: 760px) {
  .main-card {
    grid-template-columns: 1fr;
  }

  .gallery .main-image {
    height: 280px;
  }
}
</style>
