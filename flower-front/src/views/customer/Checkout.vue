<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getCartListApi } from '@/api/cart'
import { getProductDetailApi } from '@/api/catalog'
import { createAddressApi, getAddressListApi } from '@/api/address'
import { createOrderApi, payOrderApi } from '@/api/order'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()

const addresses = ref([])
const addressLoading = ref(false)
const selectedAddressId = ref(null)
const items = ref([])
const loading = ref(false)
const submitting = ref(false)
const loadError = ref('')
const createdOrders = ref([])
const resultVisible = ref(false)
const payingId = ref(null)

const addressDialog = ref(false)
const addressFormRef = ref(null)
const addressForm = reactive({
  receiverName: '',
  receiverPhone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  isDefault: 1
})
const addressRules = {
  receiverName: [{ required: true, message: '请填写收货人', trigger: 'blur' }],
  receiverPhone: [
    { required: true, message: '请填写收货手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  detailAddress: [{ required: true, message: '请填写详细地址', trigger: 'blur' }]
}

const mode = computed(() => (route.query.cartIds ? 'cart' : route.query.skuId ? 'buy' : 'none'))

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

const totalCount = computed(() => items.value.reduce((sum, item) => sum + item.count, 0))
const goodsAmount = computed(() => items.value.reduce((sum, item) => sum + Number(item.price) * item.count, 0))
const selectedAddress = computed(() => addresses.value.find((item) => item.id === selectedAddressId.value) || null)

function selectedIds() {
  return String(route.query.cartIds || '')
    .split(',')
    .map((id) => Number(id))
    .filter((id) => id > 0)
}

async function loadAddresses() {
  addressLoading.value = true
  try {
    const res = await getAddressListApi()
    addresses.value = res.data || []
    if (!selectedAddressId.value) {
      const def = addresses.value.find((item) => item.isDefault === 1)
      selectedAddressId.value = (def || addresses.value[0])?.id ?? null
    }
  } catch {
    addresses.value = []
  } finally {
    addressLoading.value = false
  }
}

async function loadItems() {
  loading.value = true
  loadError.value = ''
  try {
    if (mode.value === 'cart') {
      const ids = selectedIds()
      const res = await getCartListApi()
      const all = res.data || []
      items.value = ids.map((id) => all.find((item) => item.id === id)).filter(Boolean)
      if (!items.value.length) {
        loadError.value = '选中的购物车里已经没有商品了，可能已下单或被移除'
      } else if (items.value.some((item) => item.available === false)) {
        loadError.value = '所选商品里有下架或库存不足的行，请回购物车调整'
      }
    } else if (mode.value === 'buy') {
      const res = await getProductDetailApi(route.query.spuId)
      const detail = res.data
      const sku = (detail.skus || []).find((row) => row.id === Number(route.query.skuId))
      if (!sku) {
        loadError.value = '该规格已不存在，请重新选择'
      } else {
        const count = Math.max(Number(route.query.count || 1), 1)
        items.value = [
          {
            id: 0,
            skuId: sku.id,
            spuId: detail.id,
            spuName: detail.name,
            specName: sku.specName,
            price: sku.price,
            count,
            stock: sku.stock,
            mainImage: detail.mainImage,
            merchantId: detail.merchantId,
            shopName: detail.shopName
          }
        ]
      }
    } else {
      loadError.value = '没有要结算的商品'
    }
  } catch {
    loadError.value = '结算信息加载失败，请从购物车重新进入'
  } finally {
    loading.value = false
  }
}

function addressText(address) {
  if (!address) return ''
  return [address.province, address.city, address.district, address.detailAddress]
    .filter((part) => part && String(part).trim())
    .join('')
}

function openAddressDialog() {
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

async function submitAddress() {
  const form = addressFormRef.value
  if (!form) return
  const valid = await form.validate().catch(() => false)
  if (!valid) return
  try {
    const res = await createAddressApi({ ...addressForm })
    ElMessage.success('地址已保存')
    addressDialog.value = false
    selectedAddressId.value = res.data?.id ?? null
    await loadAddresses()
  } catch {
    // 错误提示由拦截器统一处理
  }
}

async function submitOrder() {
  if (!items.value.length) return
  if (!selectedAddressId.value) {
    ElMessage.warning('请先选择收货地址')
    openAddressDialog()
    return
  }
  submitting.value = true
  try {
    const payload = { addressId: selectedAddressId.value }
    if (mode.value === 'cart') {
      payload.cartIds = selectedIds()
    } else {
      payload.items = items.value.map((item) => ({ skuId: item.skuId, count: item.count }))
    }
    const res = await createOrderApi(payload)
    createdOrders.value = res.data || []
    resultVisible.value = true
    cartStore.refresh()
  } catch {
    // 库存不足、地址失效等错误已由拦截器提示
  } finally {
    submitting.value = false
  }
}

async function payCreated(order) {
  payingId.value = order.id
  try {
    await payOrderApi(order.id)
    order.status = 'PAID'
    order.statusDesc = '待发货'
    ElMessage.success(`订单 ${order.orderNo} 支付成功`)
  } catch {
    // 已提示
  } finally {
    payingId.value = null
  }
}

function goOrders() {
  resultVisible.value = false
  router.push({ path: '/orders', query: { status: 'PAID' } })
}

function statusTagType(status) {
  return { PAY_WAIT: 'warning', PAID: 'primary', SHIPPED: 'success', FINISHED: 'info', CANCEL: 'info' }[status] || 'info'
}

function statusText(status) {
  return { PAY_WAIT: '待支付', PAID: '待发货', SHIPPED: '已发货', FINISHED: '已完成', CANCEL: '已取消' }[status] || status
}

onMounted(async () => {
  loadAddresses()
  await loadItems()
})
</script>

<template>
  <div class="checkout-page">
    <el-breadcrumb separator="/" class="crumb">
      <el-breadcrumb-item :to="{ path: '/cart' }">购物车</el-breadcrumb-item>
      <el-breadcrumb-item>确认订单</el-breadcrumb-item>
    </el-breadcrumb>

    <el-skeleton v-if="loading" :rows="7" animated />

    <template v-else>
      <el-alert v-if="loadError" type="warning" :closable="false" show-icon class="mb-16">
        <template #title>{{ loadError }}</template>
        <el-button link type="primary" @click="router.push('/cart')">回购物车</el-button>
      </el-alert>

      <template v-if="items.length">
        <section class="card address-card">
          <div class="card-head">
            <h2>收货地址</h2>
            <el-button link type="primary" :icon="Plus" @click="openAddressDialog">新增地址</el-button>
          </div>

          <el-skeleton v-if="addressLoading" :rows="2" animated />

          <div v-else-if="addresses.length" class="address-list">
            <div
              v-for="address in addresses"
              :key="address.id"
              class="address-item"
              :class="{ active: selectedAddressId === address.id }"
              @click="selectedAddressId = address.id"
            >
              <div class="address-top">
                <span class="receiver">{{ address.receiverName }}</span>
                <span class="phone">{{ address.receiverPhone }}</span>
                <el-tag v-if="address.isDefault === 1" size="small" type="danger" effect="plain">默认</el-tag>
              </div>
              <div class="address-text">{{ addressText(address) }}</div>
            </div>
          </div>

          <div v-else class="empty-address">
            <span>还没有收货地址，先添加一个再下单</span>
            <el-button type="primary" plain @click="openAddressDialog">添加地址</el-button>
          </div>
        </section>

        <section class="card goods-card">
          <div class="card-head">
            <h2>商品清单</h2>
            <span class="muted">共 {{ totalCount }} 件</span>
          </div>

          <el-alert
            v-if="groups.length > 1"
            type="info"
            :closable="false"
            show-icon
            class="mb-16"
          >
            <template #title>
              这些商品来自 {{ groups.length }} 家店铺，提交后会自动拆成 {{ groups.length }} 个订单，分别支付、分别发货。
            </template>
          </el-alert>

          <div v-for="group in groups" :key="group.merchantId" class="shop-block">
            <div class="shop-head">
              <span class="shop-name">{{ group.shopName }}</span>
              <span class="shop-meta">本单 {{ group.items.reduce((sum, item) => sum + item.count, 0) }} 件</span>
            </div>
            <div v-for="item in group.items" :key="item.skuId || item.id" class="goods-row">
              <div class="thumb">
                <el-image v-if="item.mainImage" :src="item.mainImage" fit="cover" class="thumb-img">
                  <template #error><div class="thumb-fallback">❀</div></template>
                </el-image>
                <div v-else class="thumb-fallback">❀</div>
              </div>
              <div class="goods-info">
                <div class="goods-name">{{ item.spuName }}</div>
                <div class="goods-spec">{{ item.specName }}</div>
              </div>
              <div class="goods-price">¥{{ Number(item.price).toFixed(2) }}</div>
              <div class="goods-count">× {{ item.count }}</div>
              <div class="goods-subtotal">¥{{ (Number(item.price) * item.count).toFixed(2) }}</div>
            </div>
          </div>
        </section>

        <section class="card total-card">
          <div class="total-line">
            <span>商品金额</span>
            <span>¥{{ goodsAmount.toFixed(2) }}</span>
          </div>
          <div class="total-line">
            <span>运费</span>
            <span>¥0.00 <i class="muted">同城满 99 免运费</i></span>
          </div>
          <div class="total-line highlight">
            <span>应付合计</span>
            <strong>¥{{ goodsAmount.toFixed(2) }}</strong>
          </div>
        </section>

        <div class="submit-bar">
          <div class="submit-address">
            <template v-if="selectedAddress">
              送至：{{ selectedAddress.receiverName }} {{ selectedAddress.receiverPhone }} · {{ addressText(selectedAddress) }}
            </template>
            <template v-else>请先选择收货地址</template>
          </div>
          <div class="submit-right">
            <span class="submit-total">合计 <strong>¥{{ goodsAmount.toFixed(2) }}</strong></span>
            <el-button type="primary" size="large" round :loading="submitting" @click="submitOrder">
              提交订单
            </el-button>
          </div>
        </div>
      </template>
    </template>

    <!-- 新增地址 -->
    <el-dialog v-model="addressDialog" title="新增收货地址" width="480px">
      <el-form ref="addressFormRef" :model="addressForm" :rules="addressRules" label-width="80px">
        <el-form-item label="收货人" prop="receiverName">
          <el-input v-model="addressForm.receiverName" placeholder="收花人的名字" maxlength="30" />
        </el-form-item>
        <el-form-item label="手机号" prop="receiverPhone">
          <el-input v-model="addressForm.receiverPhone" placeholder="11 位手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="省市区">
          <div class="region-row">
            <el-input v-model="addressForm.province" placeholder="省" maxlength="30" />
            <el-input v-model="addressForm.city" placeholder="市" maxlength="30" />
            <el-input v-model="addressForm.district" placeholder="区/县" maxlength="30" />
          </div>
        </el-form-item>
        <el-form-item label="详细地址" prop="detailAddress">
          <el-input
            v-model="addressForm.detailAddress"
            type="textarea"
            :rows="2"
            placeholder="街道、门牌号、楼层等"
            maxlength="150"
          />
        </el-form-item>
        <el-form-item label="默认地址">
          <el-switch v-model="addressForm.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addressDialog = false">取消</el-button>
        <el-button type="primary" @click="submitAddress">保存并使用</el-button>
      </template>
    </el-dialog>

    <!-- 下单结果 -->
    <el-dialog v-model="resultVisible" title="下单成功" width="520px" :close-on-click-modal="false">
      <el-alert
        v-if="createdOrders.length > 1"
        type="success"
        :closable="false"
        show-icon
        class="mb-16"
      >
        <template #title>
          跨店自动拆单：已按店铺生成 {{ createdOrders.length }} 个订单，请分别支付。
        </template>
      </el-alert>

      <div v-for="order in createdOrders" :key="order.id" class="created-order">
        <div class="created-top">
          <span class="order-no">{{ order.orderNo }}</span>
          <el-tag size="small" :type="statusTagType(order.status)" effect="plain">
            {{ statusText(order.status) }}
          </el-tag>
        </div>
        <div class="created-bottom">
          <span class="created-amount">¥{{ Number(order.totalAmount).toFixed(2) }}</span>
          <el-button
            v-if="order.status === 'PAY_WAIT'"
            type="primary"
            size="small"
            round
            :loading="payingId === order.id"
            @click="payCreated(order)"
          >
            模拟支付
          </el-button>
          <span v-else class="paid-text">已支付</span>
        </div>
      </div>

      <template #footer>
        <el-button @click="resultVisible = false; router.push('/products')">继续逛逛</el-button>
        <el-button type="primary" @click="goOrders">查看我的订单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.checkout-page {
  padding-bottom: 30px;
}

.crumb {
  margin-bottom: 14px;
  font-size: 12.5px;
}

.mb-16 {
  margin-bottom: 16px;
}

.card {
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 16px;
  padding: 18px 22px;
  margin-bottom: 16px;
}

.card-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 14px;
}

h2 {
  margin: 0;
  font-size: 16px;
  letter-spacing: 1px;
}

.muted {
  font-size: 12px;
  color: var(--flower-text-secondary);
  font-style: normal;
}

.address-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.address-item {
  border: 1px solid var(--flower-border);
  border-radius: 12px;
  padding: 12px 14px;
  cursor: pointer;
  transition: border-color 0.2s ease, background 0.2s ease;
}

.address-item:hover {
  border-color: #f0c4d2;
}

.address-item.active {
  border-color: var(--flower-primary);
  background: #fff7f9;
}

.address-top {
  display: flex;
  align-items: center;
  gap: 10px;
}

.receiver {
  font-size: 14px;
  font-weight: 600;
}

.phone {
  font-size: 12.5px;
  color: var(--flower-text-secondary);
}

.address-text {
  margin-top: 6px;
  font-size: 12.5px;
  line-height: 1.7;
  color: #6b565b;
}

.empty-address {
  display: flex;
  align-items: center;
  gap: 14px;
  justify-content: space-between;
  padding: 18px;
  border: 1px dashed #f0c4d2;
  border-radius: 12px;
  font-size: 13px;
  color: var(--flower-text-secondary);
  background: #fffafb;
}

.shop-block + .shop-block {
  margin-top: 14px;
  padding-top: 14px;
  border-top: 1px dashed var(--flower-border);
}

.shop-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.shop-name {
  font-size: 13px;
  font-weight: 600;
}

.shop-meta {
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.goods-row {
  display: grid;
  grid-template-columns: 64px 1fr 90px 70px 100px;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
}

.thumb {
  width: 64px;
  height: 64px;
  border-radius: 10px;
  overflow: hidden;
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
  font-size: 20px;
  color: #e8a8ba;
}

.goods-name {
  font-size: 13.5px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.goods-spec {
  margin-top: 4px;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.goods-price,
.goods-count {
  font-size: 13px;
  color: #6b565b;
}

.goods-subtotal {
  font-size: 14px;
  font-weight: 600;
  color: var(--flower-primary);
  text-align: right;
}

.total-card {
  padding: 16px 22px;
}

.total-line {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
  font-size: 13px;
  color: #6b565b;
}

.total-line.highlight {
  margin-top: 6px;
  padding-top: 12px;
  border-top: 1px dashed var(--flower-border);
  font-size: 14px;
}

.total-line.highlight strong {
  color: var(--flower-primary);
  font-size: 22px;
}

.submit-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 14px 22px;
  background: rgba(255, 255, 255, 0.97);
  border: 1px solid var(--flower-border);
  border-radius: 14px;
  box-shadow: 0 10px 28px rgba(190, 130, 150, 0.1);
}

.submit-address {
  font-size: 12.5px;
  color: var(--flower-text-secondary);
  max-width: 55%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.submit-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.submit-total strong {
  color: var(--flower-primary);
  font-size: 22px;
  margin-left: 4px;
}

.region-row {
  display: flex;
  gap: 8px;
}

.created-order {
  border: 1px solid var(--flower-border);
  border-radius: 12px;
  padding: 12px 14px;
  margin-bottom: 10px;
}

.created-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.order-no {
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.created-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
}

.created-amount {
  color: var(--flower-primary);
  font-size: 18px;
  font-weight: 700;
}

.paid-text {
  font-size: 12.5px;
  color: #7ba86d;
}

@media (max-width: 900px) {
  .address-list {
    grid-template-columns: 1fr;
  }

  .submit-bar {
    flex-direction: column;
    align-items: stretch;
  }

  .submit-address {
    max-width: 100%;
  }

  .submit-right {
    justify-content: space-between;
  }
}
</style>
