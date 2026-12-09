<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getShopDetailApi, getProductPageApi } from '@/api/common'
import { addShopFavoriteApi, cancelShopFavoriteApi, checkShopFavoriteApi } from '@/api/favorite'

const route = useRoute()
const router = useRouter()

const shop = ref(null)
const products = ref([])
const total = ref(0)
const page = ref(1)
const size = 12
const loading = ref(false)
const productLoading = ref(false)
const notFound = ref(false)

const favorited = ref(false)
const favoriteLoading = ref(false)

const merchantId = computed(() => Number(route.params.merchantId))

async function loadShop() {
  loading.value = true
  notFound.value = false
  shop.value = null
  try {
    const res = await getShopDetailApi(merchantId.value)
    shop.value = res.data
    loadFavorite()
  } catch {
    notFound.value = true
  } finally {
    loading.value = false
  }
}

async function loadProducts(target = 1) {
  productLoading.value = true
  try {
    const res = await getProductPageApi({ page: target, size, merchantId: merchantId.value })
    products.value = res.data?.records || []
    total.value = Number(res.data?.total || 0)
    page.value = target
  } catch {
    products.value = []
    total.value = 0
  } finally {
    productLoading.value = false
  }
}

async function loadFavorite() {
  favorited.value = false
  try {
    const res = await checkShopFavoriteApi(merchantId.value)
    favorited.value = res.data === true
  } catch {
    favorited.value = false
  }
}

async function toggleFavorite() {
  favoriteLoading.value = true
  try {
    if (favorited.value) {
      const res = await cancelShopFavoriteApi(merchantId.value)
      favorited.value = false
      ElMessage.success(res.msg || '已取消收藏店铺')
    } else {
      const res = await addShopFavoriteApi(merchantId.value)
      favorited.value = true
      ElMessage.success(res.msg || '已收藏店铺')
    }
  } catch {
    // 拦截器已提示
  } finally {
    favoriteLoading.value = false
  }
}

function goProduct(id) {
  router.push(`/product/${id}`)
}

watch(
  merchantId,
  (id) => {
    if (!id) return
    loadShop()
    loadProducts(1)
  },
  { immediate: true }
)
</script>

<template>
  <div class="shop-page">
    <el-skeleton v-if="loading" :rows="5" animated />

    <el-empty v-else-if="notFound" description="店铺不存在或已关闭" :image-size="130">
      <el-button type="primary" @click="router.push('/products')">去逛其他鲜花</el-button>
    </el-empty>

    <template v-else-if="shop">
      <section class="shop-head">
        <div class="logo">
          <el-image v-if="shop.shopLogo" :src="shop.shopLogo" fit="cover" class="logo-img">
            <template #error><div class="logo-fallback">❀</div></template>
          </el-image>
          <div v-else class="logo-fallback">❀</div>
        </div>

        <div class="shop-info">
          <div class="shop-title-row">
            <h1>{{ shop.shopName }}</h1>
            <el-tag v-if="shop.status === 1" size="small" type="success" effect="plain">营业中</el-tag>
            <el-tag v-else size="small" type="info" effect="plain">已停用</el-tag>
          </div>
          <p class="shop-desc">{{ shop.shopDesc || '这家店还没有填写简介～' }}</p>
          <div class="shop-meta">
            <span>在售商品 <b>{{ shop.onSaleCount ?? 0 }}</b></span>
            <span>全部商品 <b>{{ shop.totalCount ?? 0 }}</b></span>
            <span>入驻时间 {{ String(shop.createTime || '').slice(0, 10) }}</span>
          </div>
        </div>

        <div class="shop-actions">
          <el-button
            round
            :type="favorited ? 'default' : 'primary'"
            :loading="favoriteLoading"
            @click="toggleFavorite"
          >
            {{ favorited ? '♥ 已收藏店铺' : '♡ 收藏店铺' }}
          </el-button>
        </div>
      </section>

      <section class="section mt-24">
        <div class="section-head">
          <h2>店内鲜花</h2>
          <span class="muted">共 {{ total }} 件</span>
        </div>

        <el-skeleton v-if="productLoading" :rows="4" animated />

        <div v-else-if="products.length" class="product-grid">
          <el-card
            v-for="product in products"
            :key="product.id"
            shadow="hover"
            class="product-card"
            body-style="padding:0"
            @click="goProduct(product.id)"
          >
            <div class="thumb">
              <el-image v-if="product.mainImage" :src="product.mainImage" fit="cover" class="thumb-img">
                <template #error><div class="thumb-fallback">❀</div></template>
              </el-image>
              <div v-else class="thumb-fallback">❀</div>
            </div>
            <div class="product-info">
              <div class="product-name">{{ product.name }}</div>
              <div class="product-meta">
                <span class="price">¥{{ product.minPrice ?? '—' }}<i>起</i></span>
                <span class="muted">已上架</span>
              </div>
            </div>
          </el-card>
        </div>

        <el-empty v-else description="这家店还没有上架鲜花" :image-size="90" />
      </section>
    </template>
  </div>
</template>

<style scoped>
.shop-head {
  display: flex;
  align-items: center;
  gap: 22px;
  padding: 26px 30px;
  border-radius: 18px;
  background: linear-gradient(120deg, #fff5f7 0%, #fbdbe4 100%);
  border: 1px solid var(--flower-border);
}

.logo {
  width: 86px;
  height: 86px;
  border-radius: 18px;
  overflow: hidden;
  background: #fff;
  display: grid;
  place-items: center;
  flex-shrink: 0;
  box-shadow: 0 6px 18px rgba(190, 90, 115, 0.14);
}

.logo-img {
  width: 100%;
  height: 100%;
}

.logo-fallback {
  font-size: 40px;
  color: #e8a8ba;
}

.shop-info {
  flex: 1;
  min-width: 0;
}

.shop-title-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

h1 {
  margin: 0;
  font-size: 24px;
  letter-spacing: 1px;
  color: #55202f;
}

.shop-desc {
  margin: 8px 0 10px;
  font-size: 13px;
  line-height: 1.7;
  color: #7d4b5b;
}

.shop-meta {
  display: flex;
  gap: 20px;
  font-size: 12.5px;
  color: var(--flower-text-secondary);
}

.shop-meta b {
  color: var(--flower-primary);
  font-size: 14px;
}

.shop-actions {
  flex-shrink: 0;
}

.section-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 16px;
}

h2 {
  margin: 0;
  font-size: 20px;
  letter-spacing: 1px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.product-card {
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid var(--flower-border);
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.product-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 14px 30px rgba(180, 90, 115, 0.14);
}

.thumb {
  height: 190px;
  background: #fdf1f4;
}

.thumb-img {
  width: 100%;
  height: 100%;
}

.thumb-fallback {
  height: 100%;
  display: grid;
  place-items: center;
  font-size: 46px;
  color: #e8a8ba;
}

.product-info {
  padding: 14px 16px 16px;
}

.product-name {
  font-size: 14px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-meta {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-top: 10px;
}

.price {
  color: var(--flower-primary);
  font-size: 18px;
  font-weight: 700;
}

.price i {
  font-style: normal;
  font-size: 11px;
  font-weight: 400;
  margin-left: 2px;
  color: var(--flower-text-secondary);
}

@media (max-width: 1100px) {
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .shop-head {
    flex-wrap: wrap;
  }
}
</style>
