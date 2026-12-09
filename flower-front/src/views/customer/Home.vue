<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getBannerListApi, getNoticePageApi, getProductPageApi } from '@/api/common'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const banners = ref([])
const notices = ref([])
const products = ref([])
const loading = ref(false)
const loadError = ref('')

function resolveImage(url) {
  if (!url) return ''
  // 后端上传接口返回的是 /api/upload/xxx.jpg，前端与后端同域（走代理）可直接使用
  return url
}

/** 轮播图跳转：纯数字视为商品 ID，/ 开头视为站内路由，其余当外链打开 */
function openBanner(banner) {
  const link = (banner.link || '').trim()
  if (!link) return
  if (/^\d+$/.test(link)) {
    router.push(`/product/${link}`)
  } else if (link.startsWith('/')) {
    router.push(link)
  } else {
    window.open(link, '_blank')
  }
}

async function loadData() {
  loading.value = true
  loadError.value = ''
  try {
    const [bannerRes, productRes, noticeRes] = await Promise.all([
      getBannerListApi().catch(() => ({ data: [] })),
      getProductPageApi({ page: 1, size: 8 }),
      getNoticePageApi({ page: 1, size: 3 }).catch(() => ({ data: [] }))
    ])
    banners.value = bannerRes.data || []
    products.value = productRes.data?.records || []
    notices.value = noticeRes.data?.records || []
  } catch {
    loadError.value = '没能连上后端，请确认服务已启动（默认 8080，可在 .env.development 里改）'
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <div class="home">
    <section class="hero">
      <div class="hero-text">
        <p class="eyebrow">FRESH FLOWERS · 每日现扎</p>
        <h1>把今天的心情，<br />扎成一束花。</h1>
        <p class="sub">
          同城 2 小时送达，跨店下单自动拆单；<br />
          顾客、商家、平台三种角色，一套系统各司其职。
        </p>
        <div class="hero-actions">
          <el-button type="primary" size="large" round @click="$router.push('/products')">
            去挑一束花
          </el-button>
          <span class="hello">你好，{{ userStore.displayName }}</span>
        </div>
      </div>
      <div class="hero-art">
        <div class="petal p1">❀</div>
        <div class="petal p2">✿</div>
        <div class="petal p3">❁</div>
      </div>
    </section>

    <el-alert v-if="loadError" type="warning" :closable="false" show-icon class="mt-16">
      <template #title>{{ loadError }}</template>
      <el-button link type="primary" @click="loadData">重新加载</el-button>
    </el-alert>

    <section v-if="banners.length" class="banner-strip mt-24">
      <el-carousel height="260px" :interval="4500" indicator-position="outside">
        <el-carousel-item v-for="banner in banners" :key="banner.id">
          <div
            class="banner-item"
            :class="{ clickable: banner.link }"
            :style="{ backgroundImage: `url(${resolveImage(banner.image)})` }"
            @click="openBanner(banner)"
          >
            <div class="banner-mask">
              <div class="banner-title">{{ banner.title || '今日花事' }}</div>
              <div class="banner-sub">{{ banner.link ? '点击查看详情 →' : '精选花束 · 限时上新' }}</div>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </section>

    <section v-if="notices.length" class="notice-bar mt-16">
      <div class="notice-label"><span class="notice-dot"></span>公告</div>
      <div class="notice-list">
        <router-link
          v-for="notice in notices.slice(0, 2)"
          :key="notice.id"
          :to="{ path: '/notices', query: { id: notice.id } }"
          class="notice-item"
        >
          {{ notice.title }}
        </router-link>
      </div>
      <router-link to="/notices" class="notice-more">全部公告 →</router-link>
    </section>

    <section class="section mt-24">
      <div class="section-head">
        <h2>本周花选</h2>
        <router-link to="/products" class="more">查看全部 →</router-link>
      </div>

      <el-skeleton v-if="loading" :rows="4" animated />

      <div v-else-if="products.length" class="product-grid">
        <el-card
          v-for="product in products"
          :key="product.id"
          shadow="hover"
          class="product-card"
          body-style="padding:0"
          @click="$router.push(`/product/${product.id}`)"
        >
          <div class="thumb">
            <el-image v-if="product.mainImage" :src="resolveImage(product.mainImage)" fit="cover" class="thumb-img">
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

      <el-empty v-else description="还没有上架商品，去商家后台发布第一束花吧" :image-size="90" />
    </section>

    <section class="role-cards mt-24">
      <div class="role-card">
        <div class="role-title">我是顾客</div>
        <p>浏览花束、加入购物车、下单与评价。</p>
      </div>
      <div class="role-card">
        <div class="role-title">我是商家</div>
        <p>维护商品与库存、发货、回复评价、导出报表。</p>
      </div>
      <div class="role-card">
        <div class="role-title">我是平台</div>
        <p>管理分类与商家、查看全平台订单与数据看板。</p>
      </div>
    </section>
  </div>
</template>

<style scoped>
.home {
  padding-bottom: 10px;
}

.hero {
  position: relative;
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 20px;
  padding: 46px 50px;
  border-radius: 18px;
  overflow: hidden;
  background: linear-gradient(120deg, #fff5f7 0%, #fbdbe4 55%, #f4bccd 100%);
}

.eyebrow {
  margin: 0;
  font-size: 12px;
  letter-spacing: 3px;
  color: #b05a74;
}

h1 {
  margin: 14px 0 12px;
  font-size: 38px;
  line-height: 1.25;
  letter-spacing: 2px;
  color: #55202f;
}

.sub {
  margin: 0;
  font-size: 13.5px;
  line-height: 1.8;
  color: #7d4b5b;
}

.hero-actions {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-top: 26px;
}

.hello {
  font-size: 13px;
  color: #96536a;
}

.hero-art {
  position: relative;
  min-height: 220px;
}

.petal {
  position: absolute;
  color: rgba(255, 255, 255, 0.7);
  text-shadow: 0 8px 30px rgba(190, 90, 115, 0.2);
}

.p1 {
  right: 40px;
  top: -10px;
  font-size: 150px;
  transform: rotate(12deg);
}

.p2 {
  right: 130px;
  bottom: 0;
  font-size: 90px;
  color: rgba(255, 255, 255, 0.5);
}

.p3 {
  right: -20px;
  bottom: -30px;
  font-size: 120px;
  color: rgba(217, 79, 114, 0.22);
}

.banner-strip :deep(.el-carousel__container) {
  border-radius: 16px;
  overflow: hidden;
}

.banner-item {
  height: 100%;
  background-size: cover;
  background-position: center;
  background-color: #f7d9e2;
}

.banner-item.clickable {
  cursor: pointer;
}

.notice-bar {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 18px;
  border: 1px solid var(--flower-border);
  border-radius: 12px;
  background: #fffafb;
}

.notice-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 600;
  color: var(--flower-primary-dark);
  white-space: nowrap;
}

.notice-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--flower-primary);
}

.notice-list {
  display: flex;
  gap: 26px;
  flex: 1;
  overflow: hidden;
}

.notice-item {
  font-size: 13px;
  color: var(--flower-text-secondary);
  max-width: 46%;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.notice-item:hover {
  color: var(--flower-primary);
}

.notice-more {
  font-size: 12.5px;
  color: var(--flower-primary);
  white-space: nowrap;
}

.banner-mask {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  padding: 28px 32px;
  color: #fff;
  background: linear-gradient(90deg, rgba(85, 32, 47, 0.55), rgba(85, 32, 47, 0));
}

.banner-title {
  font-size: 22px;
  font-weight: 600;
  letter-spacing: 2px;
}

.banner-sub {
  margin-top: 6px;
  font-size: 13px;
  opacity: 0.9;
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

.more {
  font-size: 13px;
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

.role-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.role-card {
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 14px;
  padding: 20px 22px;
}

.role-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--flower-primary-dark);
}

.role-card p {
  margin: 8px 0 0;
  font-size: 12.5px;
  line-height: 1.7;
  color: var(--flower-text-secondary);
}

@media (max-width: 1100px) {
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 760px) {
  .hero {
    grid-template-columns: 1fr;
    padding: 30px;
  }

  .hero-art {
    display: none;
  }

  .role-cards {
    grid-template-columns: 1fr;
  }
}
</style>
