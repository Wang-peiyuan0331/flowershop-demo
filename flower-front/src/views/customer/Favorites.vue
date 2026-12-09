<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  cancelFavoriteApi,
  cancelShopFavoriteApi,
  getFavoriteShopPageApi,
  getFavoriteSpuPageApi
} from '@/api/favorite'

const router = useRouter()

const activeTab = ref('spu')

const spuList = ref([])
const spuTotal = ref(0)
const spuPage = ref(1)
const spuSize = ref(8)
const spuLoading = ref(false)

const shopList = ref([])
const shopTotal = ref(0)
const shopPage = ref(1)
const shopSize = ref(6)
const shopLoading = ref(false)

async function loadSpu(target = 1) {
  spuLoading.value = true
  try {
    const res = await getFavoriteSpuPageApi({ page: target, size: spuSize.value })
    spuList.value = res.data?.records || []
    spuTotal.value = Number(res.data?.total || 0)
    spuPage.value = target
  } catch {
    spuList.value = []
    spuTotal.value = 0
  } finally {
    spuLoading.value = false
  }
}

async function loadShop(target = 1) {
  shopLoading.value = true
  try {
    const res = await getFavoriteShopPageApi({ page: target, size: shopSize.value })
    shopList.value = res.data?.records || []
    shopTotal.value = Number(res.data?.total || 0)
    shopPage.value = target
  } catch {
    shopList.value = []
    shopTotal.value = 0
  } finally {
    shopLoading.value = false
  }
}

function handleTabChange() {
  if (activeTab.value === 'spu' && !spuList.value.length) loadSpu(1)
  if (activeTab.value === 'shop' && !shopList.value.length) loadShop(1)
}

async function removeSpu(item) {
  await ElMessageBox.confirm(`确定取消收藏「${item.spuName}」吗？`, '提示', {
    confirmButtonText: '取消收藏',
    cancelButtonText: '留着',
    type: 'warning'
  }).catch(() => 'cancel')
  const res = await cancelFavoriteApi(item.spuId)
  ElMessage.success(res.msg || '已取消收藏')
  loadSpu(spuList.value.length === 1 && spuPage.value > 1 ? spuPage.value - 1 : spuPage.value)
}

async function removeShop(item) {
  await ElMessageBox.confirm(`确定取消收藏店铺「${item.shopName}」吗？`, '提示', {
    confirmButtonText: '取消收藏',
    cancelButtonText: '留着',
    type: 'warning'
  }).catch(() => 'cancel')
  const res = await cancelShopFavoriteApi(item.merchantId)
  ElMessage.success(res.msg || '已取消收藏店铺')
  loadShop(shopList.value.length === 1 && shopPage.value > 1 ? shopPage.value - 1 : shopPage.value)
}

onMounted(() => {
  loadSpu(1)
  loadShop(1)
})
</script>

<template>
  <div class="favorites-page">
    <div class="page-head">
      <h1>我的收藏</h1>
      <p class="muted">喜欢的鲜花和店铺都在这里，降价或上新随时回来看看。</p>
    </div>

    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane name="spu">
        <template #label>收藏的鲜花（{{ spuTotal }}）</template>

        <el-skeleton v-if="spuLoading" :rows="4" animated />

        <div v-else-if="spuList.length" class="spu-grid">
          <el-card
            v-for="item in spuList"
            :key="item.id"
            shadow="hover"
            class="spu-card"
            body-style="padding:0"
          >
            <div class="thumb" @click="router.push(`/product/${item.spuId}`)">
              <el-image v-if="item.mainImage" :src="item.mainImage" fit="cover" class="thumb-img">
                <template #error><div class="thumb-fallback">❀</div></template>
              </el-image>
              <div v-else class="thumb-fallback">❀</div>
              <el-tag v-if="item.spuStatus === 0" class="off-tag" size="small" type="info">已下架</el-tag>
            </div>
            <div class="spu-info">
              <div class="spu-name" @click="router.push(`/product/${item.spuId}`)">{{ item.spuName }}</div>
              <div class="spu-shop">
                <router-link v-if="item.merchantId" :to="`/shop/${item.merchantId}`">
                  {{ item.shopName || '查看店铺' }}
                </router-link>
              </div>
              <div class="spu-meta">
                <span class="price">¥{{ item.minPrice ?? '—' }}<i>起</i></span>
                <span class="muted">{{ String(item.createTime || '').slice(0, 10) }} 收藏</span>
              </div>
              <div class="spu-actions">
                <el-button size="small" type="primary" plain @click="router.push(`/product/${item.spuId}`)">
                  去看看
                </el-button>
                <el-button size="small" @click="removeSpu(item)">取消收藏</el-button>
              </div>
            </div>
          </el-card>
        </div>

        <el-empty v-else description="还没有收藏鲜花，去挑一束喜欢的吧">
          <el-button type="primary" @click="router.push('/products')">去逛逛</el-button>
        </el-empty>

        <div v-if="spuTotal > spuSize" class="pager">
          <el-pagination
            layout="prev, pager, next"
            :current-page="spuPage"
            :page-size="spuSize"
            :total="spuTotal"
            @current-change="loadSpu"
          />
        </div>
      </el-tab-pane>

      <el-tab-pane name="shop">
        <template #label>收藏的店铺（{{ shopTotal }}）</template>

        <el-skeleton v-if="shopLoading" :rows="4" animated />

        <div v-else-if="shopList.length" class="shop-grid">
          <el-card v-for="item in shopList" :key="item.id" shadow="hover" class="shop-card">
            <div class="shop-row">
              <div class="shop-logo">
                <el-image v-if="item.shopLogo" :src="item.shopLogo" fit="cover" class="shop-logo-img">
                  <template #error><div class="logo-fallback">❀</div></template>
                </el-image>
                <div v-else class="logo-fallback">❀</div>
              </div>
              <div class="shop-main">
                <div class="shop-title-row">
                  <span class="shop-name" @click="router.push(`/shop/${item.merchantId}`)">
                    {{ item.shopName }}
                  </span>
                  <el-tag v-if="item.status === 0" size="small" type="info">已停用</el-tag>
                </div>
                <p class="shop-desc">{{ item.shopDesc || '暂无店铺简介' }}</p>
                <div class="shop-meta">
                  <span>在售 {{ item.productCount ?? 0 }} 件</span>
                  <span>{{ String(item.createTime || '').slice(0, 10) }} 收藏</span>
                </div>
              </div>
            </div>
            <div class="shop-actions">
              <el-button size="small" type="primary" plain @click="router.push(`/shop/${item.merchantId}`)">
                进店逛逛
              </el-button>
              <el-button size="small" @click="removeShop(item)">取消收藏</el-button>
            </div>
          </el-card>
        </div>

        <el-empty v-else description="还没有收藏店铺，去商品详情页逛逛店铺吧" />

        <div v-if="shopTotal > shopSize" class="pager">
          <el-pagination
            layout="prev, pager, next"
            :current-page="shopPage"
            :page-size="shopSize"
            :total="shopTotal"
            @current-change="loadShop"
          />
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.page-head {
  margin-bottom: 8px;
}

h1 {
  margin: 0 0 6px;
  font-size: 22px;
  letter-spacing: 1px;
}

.spu-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.spu-card {
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid var(--flower-border);
}

.thumb {
  position: relative;
  height: 180px;
  background: #fdf1f4;
  cursor: pointer;
}

.thumb-img {
  width: 100%;
  height: 100%;
}

.thumb-fallback {
  height: 100%;
  display: grid;
  place-items: center;
  font-size: 42px;
  color: #e8a8ba;
}

.off-tag {
  position: absolute;
  top: 10px;
  left: 10px;
}

.spu-info {
  padding: 14px 16px 16px;
}

.spu-name {
  font-size: 14px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  cursor: pointer;
}

.spu-shop {
  margin-top: 4px;
  font-size: 12px;
}

.spu-shop a {
  color: var(--flower-text-secondary);
}

.spu-meta {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-top: 8px;
}

.price {
  color: var(--flower-primary);
  font-size: 17px;
  font-weight: 700;
}

.price i {
  font-style: normal;
  font-size: 11px;
  font-weight: 400;
  margin-left: 2px;
  color: var(--flower-text-secondary);
}

.spu-actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.shop-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.shop-card {
  border-radius: 16px;
  border: 1px solid var(--flower-border);
}

.shop-row {
  display: flex;
  gap: 14px;
}

.shop-logo {
  width: 60px;
  height: 60px;
  border-radius: 14px;
  overflow: hidden;
  background: #fdf1f4;
  display: grid;
  place-items: center;
  flex-shrink: 0;
}

.shop-logo-img {
  width: 100%;
  height: 100%;
}

.logo-fallback {
  font-size: 28px;
  color: #e8a8ba;
}

.shop-main {
  min-width: 0;
  flex: 1;
}

.shop-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.shop-name {
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
}

.shop-name:hover {
  color: var(--flower-primary);
}

.shop-desc {
  margin: 6px 0;
  font-size: 12.5px;
  line-height: 1.6;
  color: var(--flower-text-secondary);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.shop-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.shop-actions {
  display: flex;
  gap: 8px;
  margin-top: 14px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 22px;
}

@media (max-width: 1100px) {
  .spu-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .shop-grid {
    grid-template-columns: 1fr;
  }
}
</style>
