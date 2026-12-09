<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, ShoppingCart } from '@element-plus/icons-vue'
import { clearCartApi, getCartListApi, removeCartApi, updateCartApi } from '@/api/cart'
import { useCartStore } from '@/stores/cart'

const router = useRouter()
const cartStore = useCartStore()

const items = ref([])
const loading = ref(false)
const selectedIds = ref(new Set())
const updating = ref(new Set())

const groups = computed(() => {
  const map = new Map()
  for (const item of items.value) {
    const key = item.merchantId
    if (!map.has(key)) {
      map.set(key, { merchantId: key, shopName: item.shopName || `商家 ${key}`, items: [] })
    }
    map.get(key).items.push(item)
  }
  return [...map.values()]
})

const allItems = computed(() => items.value)
const selectableItems = computed(() => items.value.filter((item) => item.available))

const selectedItems = computed(() => items.value.filter((item) => selectedIds.value.has(item.id)))

const selectedCount = computed(() => selectedItems.value.reduce((sum, item) => sum + item.count, 0))

const selectedTotal = computed(() =>
  selectedItems.value.reduce((sum, item) => sum + Number(item.price) * item.count, 0)
)

const allSelected = computed(
  () => selectableItems.value.length > 0 && selectableItems.value.every((item) => selectedIds.value.has(item.id))
)

const indeterminate = computed(
  () => !allSelected.value && selectableItems.value.some((item) => selectedIds.value.has(item.id))
)

const totalQuantity = computed(() => items.value.reduce((sum, item) => sum + item.count, 0))

function shopSelectable(group) {
  return group.items.filter((item) => item.available)
}

function shopSelected(group) {
  const list = shopSelectable(group)
  return list.length > 0 && list.every((item) => selectedIds.value.has(item.id))
}

function shopIndeterminate(group) {
  const list = shopSelectable(group)
  return !shopSelected(group) && list.some((item) => selectedIds.value.has(item.id))
}

function toggleItem(item) {
  if (!item.available) return
  if (selectedIds.value.has(item.id)) {
    selectedIds.value.delete(item.id)
  } else {
    selectedIds.value.add(item.id)
  }
}

function toggleShop(group, checked) {
  shopSelectable(group).forEach((item) => {
    if (checked) selectedIds.value.add(item.id)
    else selectedIds.value.delete(item.id)
  })
}

function toggleAll(checked) {
  selectedIds.value.clear()
  if (checked) selectableItems.value.forEach((item) => selectedIds.value.add(item.id))
}

function unavailableReason(item) {
  if (item.spuStatus !== 1) return '商品已下架'
  if (!item.stock || item.stock < item.count) return `库存不足（剩 ${item.stock ?? 0} 件）`
  return '暂不可购买'
}

async function load() {
  loading.value = true
  try {
    const res = await getCartListApi()
    items.value = res.data || []
    const validIds = new Set(items.value.map((item) => item.id))
    for (const id of [...selectedIds.value]) {
      if (!validIds.has(id)) selectedIds.value.delete(id)
    }
    cartStore.count = items.value.reduce((sum, item) => sum + item.count, 0)
  } catch {
    items.value = []
  } finally {
    loading.value = false
  }
}

async function changeCount(item, value) {
  if (value === item.count || updating.value.has(item.id)) return
  updating.value.add(item.id)
  try {
    await updateCartApi({ id: item.id, count: value })
    item.count = value
    item.subtotal = Number(item.price) * value
    cartStore.count = items.value.reduce((sum, row) => sum + row.count, 0)
  } catch {
    // 库存不足等错误已由拦截器提示，这里重新拉一次还原真实数量
    await load()
  } finally {
    updating.value.delete(item.id)
  }
}

async function removeItem(item) {
  const confirmed = await ElMessageBox.confirm(`确定从购物车移除「${item.spuName}」吗？`, '提示', {
    confirmButtonText: '移除',
    cancelButtonText: '留下',
    type: 'warning'
  }).catch(() => false)
  if (!confirmed) return
  const res = await removeCartApi(item.id)
  selectedIds.value.delete(item.id)
  ElMessage.success(res.msg || '已移除')
  await load()
}

async function clearAll() {
  const confirmed = await ElMessageBox.confirm('确定清空购物车吗？', '提示', {
    confirmButtonText: '清空',
    cancelButtonText: '再想想',
    type: 'warning'
  }).catch(() => false)
  if (!confirmed) return
  await clearCartApi()
  selectedIds.value.clear()
  ElMessage.success('购物车已清空')
  await load()
}

function goCheckout() {
  if (!selectedItems.value.length) {
    ElMessage.warning('请先勾选要结算的商品')
    return
  }
  const ids = selectedItems.value.map((item) => item.id).join(',')
  router.push({ path: '/checkout', query: { cartIds: ids } })
}

function goDetail(item) {
  router.push(`/product/${item.spuId}`)
}

onMounted(load)
</script>

<template>
  <div class="cart-page">
    <div class="page-head">
      <div>
        <h1>购物车</h1>
        <p class="page-desc">
          共 {{ groups.length }} 家店铺 · {{ totalQuantity }} 件商品，跨店结算会自动拆成多个订单
        </p>
      </div>
      <el-button v-if="items.length" link type="primary" @click="clearAll">清空购物车</el-button>
    </div>

    <el-skeleton v-if="loading" :rows="6" animated />

    <template v-else-if="groups.length">
      <div class="shop-groups">
        <section v-for="group in groups" :key="group.merchantId" class="shop-card">
          <div class="shop-head">
            <el-checkbox
              :model-value="shopSelected(group)"
              :indeterminate="shopIndeterminate(group)"
              :disabled="!shopSelectable(group).length"
              @change="(checked) => toggleShop(group, checked)"
            >
              <span class="shop-name">{{ group.shopName }}</span>
            </el-checkbox>
            <span class="shop-meta">{{ group.items.length }} 种商品 · 同店合并发货</span>
          </div>

          <div class="cart-rows">
            <div
              v-for="item in group.items"
              :key="item.id"
              class="cart-row"
              :class="{ invalid: !item.available }"
            >
              <el-checkbox
                :model-value="selectedIds.has(item.id)"
                :disabled="!item.available"
                class="row-check"
                @change="toggleItem(item)"
              />

              <div class="thumb" @click="goDetail(item)">
                <el-image v-if="item.mainImage" :src="item.mainImage" fit="cover" class="thumb-img">
                  <template #error><div class="thumb-fallback">❀</div></template>
                </el-image>
                <div v-else class="thumb-fallback">❀</div>
              </div>

              <div class="row-info">
                <div class="row-name" @click="goDetail(item)">{{ item.spuName }}</div>
                <div class="row-spec">规格：{{ item.specName }}</div>
                <div v-if="!item.available" class="invalid-tag">{{ unavailableReason(item) }}</div>
              </div>

              <div class="row-price">¥{{ Number(item.price).toFixed(2) }}</div>

              <div class="row-count">
                <el-input-number
                  :model-value="item.count"
                  :min="1"
                  :max="Math.max(item.stock || 1, 1)"
                  size="small"
                  :disabled="!item.available || updating.has(item.id)"
                  @update:model-value="(value) => changeCount(item, value)"
                />
              </div>

              <div class="row-subtotal">¥{{ (Number(item.price) * item.count).toFixed(2) }}</div>

              <el-button link class="row-remove" @click="removeItem(item)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
        </section>
      </div>

      <div class="cart-bar">
        <el-checkbox
          :model-value="allSelected"
          :indeterminate="indeterminate"
          :disabled="!selectableItems.length"
          @change="toggleAll"
        >
          全选
        </el-checkbox>
        <div class="bar-right">
          <span class="bar-hint">已选 {{ selectedCount }} 件</span>
          <span class="bar-total">
            合计 <strong>¥{{ selectedTotal.toFixed(2) }}</strong>
          </span>
          <el-button type="primary" size="large" round :disabled="!selectedItems.length" @click="goCheckout">
            去结算
          </el-button>
        </div>
      </div>
    </template>

    <el-empty v-else description="购物车还是空的，去挑一束喜欢的花吧" :image-size="120">
      <el-button type="primary" round @click="router.push('/products')">去挑花</el-button>
    </el-empty>
  </div>
</template>

<style scoped>
.cart-page {
  padding-bottom: 30px;
}

.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 16px;
}

h1 {
  margin: 0;
  font-size: 24px;
  letter-spacing: 1px;
}

.page-desc {
  margin: 8px 0 0;
  font-size: 12.5px;
  color: var(--flower-text-secondary);
}

.shop-groups {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.shop-card {
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 16px;
  overflow: hidden;
}

.shop-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 18px;
  background: #fffafb;
  border-bottom: 1px solid #f9edf0;
}

.shop-name {
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.shop-meta {
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.cart-rows {
  display: flex;
  flex-direction: column;
}

.cart-row {
  display: grid;
  grid-template-columns: 28px 84px 1fr 90px 130px 100px 32px;
  align-items: center;
  gap: 12px;
  padding: 16px 18px;
  border-bottom: 1px solid #fbf3f5;
}

.cart-row:last-child {
  border-bottom: none;
}

.cart-row.invalid {
  background: #fbfbfb;
  opacity: 0.75;
}

.thumb {
  width: 84px;
  height: 84px;
  border-radius: 10px;
  overflow: hidden;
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
  font-size: 22px;
  color: #e8a8ba;
}

.row-info {
  min-width: 0;
}

.row-name {
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.row-name:hover {
  color: var(--flower-primary);
}

.row-spec {
  margin-top: 4px;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.invalid-tag {
  display: inline-block;
  margin-top: 6px;
  padding: 1px 8px;
  border-radius: 4px;
  background: #f4f4f5;
  color: #909399;
  font-size: 11px;
}

.row-price {
  font-size: 13px;
  color: #6b565b;
}

.row-subtotal {
  font-size: 15px;
  font-weight: 700;
  color: var(--flower-primary);
  text-align: right;
}

.row-remove {
  color: #b9a2a9;
}

.cart-bar {
  position: sticky;
  bottom: 14px;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 18px;
  padding: 14px 22px;
  background: rgba(255, 255, 255, 0.96);
  border: 1px solid var(--flower-border);
  border-radius: 14px;
  box-shadow: 0 10px 28px rgba(190, 130, 150, 0.12);
  backdrop-filter: blur(8px);
}

.bar-right {
  display: flex;
  align-items: center;
  gap: 18px;
}

.bar-hint {
  font-size: 12.5px;
  color: var(--flower-text-secondary);
}

.bar-total {
  font-size: 13px;
}

.bar-total strong {
  color: var(--flower-primary);
  font-size: 22px;
  margin-left: 4px;
}

@media (max-width: 1000px) {
  .cart-row {
    grid-template-columns: 24px 70px 1fr 70px 110px 34px;
  }

  .row-subtotal {
    display: none;
  }
}

@media (max-width: 720px) {
  .cart-row {
    grid-template-columns: 24px 64px 1fr 30px;
    row-gap: 10px;
  }

  .row-price,
  .row-count {
    grid-column: 3;
  }

  .cart-bar {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }

  .bar-right {
    justify-content: space-between;
  }
}
</style>
