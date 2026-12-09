<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  cancelOrderApi,
  confirmOrderApi,
  getOrderDetailApi,
  getOrderPageApi,
  payOrderApi
} from '@/api/order'
import { createReviewApi, getMyReviewsApi, uploadReviewImageApi } from '@/api/review'
import {
  createAfterSaleApi,
  getMyAfterSalePageApi,
  uploadAfterSaleImageApi
} from '@/api/afterSale'

const route = useRoute()
const router = useRouter()

const statusTabs = [
  { label: '全部', value: '' },
  { label: '待支付', value: 'PAY_WAIT' },
  { label: '待发货', value: 'PAID' },
  { label: '已发货', value: 'SHIPPED' },
  { label: '已完成', value: 'FINISHED' },
  { label: '已取消', value: 'CANCEL' }
]

const orders = ref([])
const total = ref(0)
const loading = ref(false)
const page = ref(1)
const size = 6
const expanded = ref(new Set())
const details = reactive({})
const actionLoading = ref(null)

const reviewedKeys = ref(new Set())
const reviewDialog = ref(false)
const reviewOrder = ref(null)
const reviewItem = ref(null)
const reviewSubmitting = ref(false)
const reviewFileList = ref([])
const reviewImages = ref([])
const reviewForm = reactive({ rating: 5, content: '', isAnonymous: 0 })

/* ================= 退款 / 售后 ================= */
const afterSaleMap = ref({})
const afterSaleDialog = ref(false)
const afterSaleOrder = ref(null)
const afterSaleSubmitting = ref(false)
const afterSaleFileList = ref([])
const afterSaleImages = ref([])
const afterSaleForm = reactive({
  type: 'REFUND_ONLY',
  reason: '',
  description: '',
  refundAmount: 0
})
const afterSaleReasons = [
  '花材不新鲜 / 品质问题',
  '商品与页面描述不符',
  '配送过程中损坏',
  '少件、漏发或错发',
  '商家未按约定时间发货',
  '其他原因'
]

const status = computed(() => route.query.status || '')

const statusMeta = {
  PAY_WAIT: { text: '待支付', type: 'warning' },
  PAID: { text: '待发货', type: 'primary' },
  SHIPPED: { text: '已发货', type: 'success' },
  FINISHED: { text: '已完成', type: 'info' },
  CANCEL: { text: '已取消', type: 'info' }
}

function metaOf(order) {
  return statusMeta[order.status] || { text: order.status, type: 'info' }
}

async function load() {
  loading.value = true
  try {
    const res = await getOrderPageApi({
      page: page.value,
      size,
      status: status.value || undefined
    })
    orders.value = res.data?.records || []
    total.value = Number(res.data?.total || 0)
    orders.value
      .filter((order) => order.status === 'FINISHED')
      .forEach((order) => prefetchFinishedDetail(order))
  } catch {
    orders.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function switchTab(value) {
  router.replace({ path: '/orders', query: value ? { status: value } : {} })
}

function changePage(value) {
  page.value = value
  load()
}

async function toggleDetail(order) {
  if (expanded.value.has(order.id)) {
    expanded.value.delete(order.id)
    return
  }
  expanded.value.add(order.id)
  if (!details[order.id]) {
    details[order.id] = { loading: true, data: null }
    try {
      const res = await getOrderDetailApi(order.id)
      details[order.id] = { loading: false, data: res.data }
    } catch {
      details[order.id] = { loading: false, data: null }
    }
  }
}

async function pay(order) {
  const confirmed = await ElMessageBox.confirm(
    `模拟支付 ¥${Number(order.totalAmount).toFixed(2)}，支付后商家才能发货。`,
    '模拟支付',
    { confirmButtonText: '确认支付', cancelButtonText: '再等等', type: 'info' }
  ).catch(() => false)
  if (!confirmed) return
  actionLoading.value = `${order.id}-pay`
  try {
    await payOrderApi(order.id)
    ElMessage.success('支付成功，订单已进入待发货')
    page.value = 1
    if (status.value === 'PAY_WAIT') router.replace({ path: '/orders', query: { status: 'PAID' } })
    else await load()
  } catch {
    // 已提示
  } finally {
    actionLoading.value = null
  }
}

async function cancel(order) {
  const confirmed = await ElMessageBox.confirm(
    '取消后订单不可恢复，已扣的库存会回滚。确定取消吗？',
    '取消订单',
    { confirmButtonText: '取消订单', cancelButtonText: '保留订单', type: 'warning' }
  ).catch(() => false)
  if (!confirmed) return
  actionLoading.value = `${order.id}-cancel`
  try {
    await cancelOrderApi(order.id)
    ElMessage.success('订单已取消，库存已回滚')
    await load()
  } catch {
    // 已提示
  } finally {
    actionLoading.value = null
  }
}

async function confirmReceive(order) {
  const confirmed = await ElMessageBox.confirm('确认已经收到花了吗？确认后订单完成。', '确认收货', {
    confirmButtonText: '已收到',
    cancelButtonText: '还没收到',
    type: 'success'
  }).catch(() => false)
  if (!confirmed) return
  actionLoading.value = `${order.id}-confirm`
  try {
    await confirmOrderApi(order.id)
    ElMessage.success('已确认收货，订单完成')
    if (status.value === 'SHIPPED') router.replace({ path: '/orders', query: { status: 'FINISHED' } })
    else await load()
  } catch {
    // 已提示
  } finally {
    actionLoading.value = null
  }
}

async function prefetchFinishedDetail(order) {
  if (details[order.id]) return
  try {
    const res = await getOrderDetailApi(order.id)
    details[order.id] = { loading: false, data: res.data }
  } catch {
    details[order.id] = { loading: false, data: null }
  }
}

async function loadReviewFlags() {
  try {
    const res = await getMyReviewsApi({ page: 1, size: 200 })
    const set = new Set()
    ;(res.data?.records || []).forEach((row) => set.add(`${row.orderId}-${row.orderItemId}`))
    reviewedKeys.value = set
  } catch {
    reviewedKeys.value = new Set()
  }
}

function isReviewed(orderId, itemId) {
  return reviewedKeys.value.has(`${orderId}-${itemId}`)
}

/** unknown 表示明细还没加载，暂时不知道是否全部评价过 */
function orderReviewState(order) {
  const detail = details[order.id]?.data
  if (!detail?.items) return { unknown: true, pending: 0, total: 0 }
  const total = detail.items.length
  const pending = detail.items.filter((item) => !isReviewed(order.id, item.id)).length
  return { unknown: false, pending, total }
}

async function openReview(order, item = null) {
  let detail = details[order.id]?.data
  if (!detail) {
    details[order.id] = { loading: true, data: null }
    expanded.value.add(order.id)
    try {
      const res = await getOrderDetailApi(order.id)
      detail = res.data
      details[order.id] = { loading: false, data: detail }
    } catch {
      details[order.id] = { loading: false, data: null }
      ElMessage.error('订单明细加载失败，稍后再试')
      return
    }
  }
  const items = detail.items || []
  const target = item || items.find((row) => !isReviewed(order.id, row.id))
  if (!target) {
    ElMessage.info('这个订单的商品都评价过啦')
    return
  }
  reviewOrder.value = order
  reviewItem.value = target
  reviewForm.rating = 5
  reviewForm.content = ''
  reviewForm.isAnonymous = 0
  reviewFileList.value = []
  reviewImages.value = []
  reviewDialog.value = true
}

async function uploadReviewImage(options) {
  try {
    const res = await uploadReviewImageApi(options.file)
    const url = res.data?.url
    if (url && !reviewImages.value.includes(url)) reviewImages.value.push(url)
    options.onSuccess(res)
  } catch (error) {
    options.onError(error)
    ElMessage.error('图片上传失败，请重试')
  }
}

function removeReviewImage(file) {
  const url = file.response?.data?.url || file.url
  reviewImages.value = reviewImages.value.filter((item) => item !== url)
}

async function submitReview() {
  if (!reviewOrder.value || !reviewItem.value) return
  if (!reviewForm.rating) {
    ElMessage.warning('请先给商品打分')
    return
  }
  reviewSubmitting.value = true
  try {
    await createReviewApi({
      orderId: reviewOrder.value.id,
      orderItemId: reviewItem.value.id,
      rating: reviewForm.rating,
      content: reviewForm.content.trim(),
      images: reviewImages.value.join(','),
      isAnonymous: reviewForm.isAnonymous ? 1 : 0
    })
    ElMessage.success('评价成功，感谢你的反馈')
    reviewDialog.value = false
    const key = `${reviewOrder.value.id}-${reviewItem.value.id}`
    reviewedKeys.value = new Set([...reviewedKeys.value, key])
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    reviewSubmitting.value = false
  }
}

/* ================= 退款 / 售后 ================= */
async function loadAfterSaleFlags() {
  try {
    const res = await getMyAfterSalePageApi({ page: 1, size: 200 })
    const map = {}
    ;(res.data?.records || []).forEach((row) => {
      if (!map[row.orderId]) map[row.orderId] = row
    })
    afterSaleMap.value = map
  } catch {
    afterSaleMap.value = {}
  }
}

function afterSaleOf(order) {
  return afterSaleMap.value[order.id] || null
}

function afterSalePending(order) {
  return afterSaleOf(order)?.status === 'PENDING'
}

function canApplyAfterSale(order) {
  return ['PAID', 'SHIPPED', 'FINISHED'].includes(order.status) && !afterSalePending(order)
}

function openAfterSale(order) {
  if (order.status === 'PAY_WAIT') {
    ElMessage.info('待支付订单请直接在订单里取消，无需申请售后')
    return
  }
  if (order.status === 'CANCEL') {
    ElMessage.info('订单已取消，无需申请售后')
    return
  }
  if (afterSalePending(order)) {
    ElMessage.info('该订单已有待处理的售后申请，可在「个人中心」查看进度')
    return
  }
  afterSaleOrder.value = order
  afterSaleForm.type = 'REFUND_ONLY'
  afterSaleForm.reason = ''
  afterSaleForm.description = ''
  afterSaleForm.refundAmount = Number(order.totalAmount)
  afterSaleFileList.value = []
  afterSaleImages.value = []
  afterSaleDialog.value = true
}

async function uploadAfterSaleImage(options) {
  try {
    const res = await uploadAfterSaleImageApi(options.file)
    const url = res.data?.url
    if (url && !afterSaleImages.value.includes(url)) afterSaleImages.value.push(url)
    options.onSuccess(res)
  } catch (error) {
    options.onError(error)
    ElMessage.error('凭证上传失败，请重试')
  }
}

function removeAfterSaleImage(file) {
  const url = file.response?.data?.url || file.url
  afterSaleImages.value = afterSaleImages.value.filter((item) => item !== url)
}

async function submitAfterSale() {
  if (!afterSaleOrder.value) return
  if (!afterSaleForm.reason) {
    ElMessage.warning('请选择申请原因')
    return
  }
  const amount = Number(afterSaleForm.refundAmount)
  if (!amount || amount <= 0) {
    ElMessage.warning('退款金额必须大于 0')
    return
  }
  if (amount > Number(afterSaleOrder.value.totalAmount)) {
    ElMessage.warning('退款金额不能超过订单金额')
    return
  }
  afterSaleSubmitting.value = true
  try {
    const res = await createAfterSaleApi({
      orderId: afterSaleOrder.value.id,
      type: afterSaleForm.type,
      reason: afterSaleForm.reason,
      description: afterSaleForm.description.trim(),
      images: afterSaleImages.value.join(','),
      refundAmount: amount
    })
    if (res.data) {
      afterSaleMap.value = { ...afterSaleMap.value, [afterSaleOrder.value.id]: res.data }
    }
    ElMessage.success(res.msg || '售后申请已提交')
    afterSaleDialog.value = false
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    afterSaleSubmitting.value = false
  }
}

function formatTime(time) {
  if (!time) return ''
  return String(time).replace('T', ' ').slice(0, 16)
}

function timeline(order) {
  const detail = details[order.id]?.data
  if (!detail) return []
  return [
    { label: '下单', time: detail.createTime },
    { label: '支付', time: detail.payTime },
    { label: '发货', time: detail.shipTime },
    { label: '完成', time: detail.finishTime },
    { label: '取消', time: detail.cancelTime }
  ].filter((row) => row.time)
}

watch(
  () => route.query.status,
  () => {
    page.value = 1
    load()
  }
)

onMounted(() => {
  load()
  loadReviewFlags()
  loadAfterSaleFlags()
})
</script>

<template>
  <div class="orders-page">
    <div class="page-head">
      <div>
        <h1>我的订单</h1>
        <p class="page-desc">下单 → 支付 → 商家发货 → 确认收货，每一步都由后端状态机校验</p>
      </div>
    </div>

    <div class="tabs">
      <span
        v-for="tab in statusTabs"
        :key="tab.value"
        class="tab"
        :class="{ active: status === tab.value }"
        @click="switchTab(tab.value)"
      >
        {{ tab.label }}
      </span>
    </div>

    <el-skeleton v-if="loading" :rows="5" animated />

    <template v-else-if="orders.length">
      <article v-for="order in orders" :key="order.id" class="order-card">
        <header class="order-head">
          <div class="order-meta">
            <span class="order-no">{{ order.orderNo }}</span>
            <span class="order-time">{{ formatTime(order.createTime) }}</span>
          </div>
          <el-tag :type="metaOf(order).type" effect="plain">{{ metaOf(order).text }}</el-tag>
        </header>

        <div class="order-body">
          <div class="order-summary">
            <div class="summary-line">
              <span class="summary-label">收货人</span>
              <span>{{ order.receiverName }} {{ order.receiverPhone }}</span>
            </div>
            <div class="summary-line">
              <span class="summary-label">收货地址</span>
              <span class="address">{{ order.receiverAddress }}</span>
            </div>
          </div>
          <div class="order-amount">
            <span class="amount-label">订单金额</span>
            <strong>¥{{ Number(order.totalAmount).toFixed(2) }}</strong>
          </div>
        </div>

        <div class="order-extend">
          <el-button link type="primary" @click="toggleDetail(order)">
            {{ expanded.has(order.id) ? '收起商品明细' : '查看商品明细' }}
          </el-button>
        </div>

        <div v-if="expanded.has(order.id)" class="order-detail">
          <el-skeleton v-if="details[order.id]?.loading" :rows="3" animated />
          <template v-else-if="details[order.id]?.data">
            <div v-for="item in details[order.id].data.items" :key="item.id" class="detail-row">
              <div class="thumb">
                <el-image v-if="item.mainImage" :src="item.mainImage" fit="cover" class="thumb-img">
                  <template #error><div class="thumb-fallback">❀</div></template>
                </el-image>
                <div v-else class="thumb-fallback">❀</div>
              </div>
              <div class="detail-info">
                <div class="detail-name">{{ item.spuName }}</div>
                <div class="detail-spec">{{ item.shopName }} · {{ item.specName }}</div>
              </div>
              <div class="detail-price">¥{{ Number(item.price).toFixed(2) }}</div>
              <div class="detail-count">× {{ item.count }}</div>
              <div class="detail-subtotal">¥{{ Number(item.subtotal).toFixed(2) }}</div>
              <div class="detail-review">
                <el-tag v-if="isReviewed(order.id, item.id)" type="info" effect="plain" round size="small">已评价</el-tag>
                <el-button v-else link type="primary" class="review-link" @click="openReview(order, item)">评价</el-button>
              </div>
            </div>

            <div v-if="timeline(order).length" class="timeline">
              <div v-for="row in timeline(order)" :key="row.label" class="timeline-item">
                <span class="timeline-label">{{ row.label }}</span>
                <span class="timeline-time">{{ formatTime(row.time) }}</span>
              </div>
            </div>
          </template>
          <p v-else class="detail-failed">明细加载失败，稍后再试</p>
        </div>

        <footer class="order-actions">
          <template v-if="order.status === 'PAY_WAIT'">
            <el-button
              size="small"
              round
              :loading="actionLoading === `${order.id}-cancel`"
              @click="cancel(order)"
            >
              取消订单
            </el-button>
            <el-button
              type="primary"
              size="small"
              round
              :loading="actionLoading === `${order.id}-pay`"
              @click="pay(order)"
            >
              模拟支付
            </el-button>
          </template>
          <template v-else-if="order.status === 'PAID'">
            <el-button v-if="canApplyAfterSale(order)" size="small" round @click="openAfterSale(order)">
              申请售后
            </el-button>
            <el-button
              v-else-if="afterSalePending(order)"
              link
              type="warning"
              @click="router.push('/profile?tab=after-sale')"
            >
              退款处理中 ›
            </el-button>
            <span class="action-hint">等待商家发货</span>
            <el-button
              size="small"
              round
              :disabled="afterSalePending(order)"
              :loading="actionLoading === `${order.id}-cancel`"
              @click="cancel(order)"
            >
              取消订单
            </el-button>
          </template>
          <template v-else-if="order.status === 'SHIPPED'">
            <el-button v-if="canApplyAfterSale(order)" size="small" round @click="openAfterSale(order)">
              申请售后
            </el-button>
            <el-button
              v-else-if="afterSalePending(order)"
              link
              type="warning"
              @click="router.push('/profile?tab=after-sale')"
            >
              退款处理中 ›
            </el-button>
            <el-button
              type="primary"
              size="small"
              round
              :loading="actionLoading === `${order.id}-confirm`"
              @click="confirmReceive(order)"
            >
              确认收货
            </el-button>
          </template>
          <template v-else-if="order.status === 'FINISHED'">
            <template v-if="orderReviewState(order).unknown || orderReviewState(order).pending">
              <el-button type="primary" size="small" round @click="openReview(order)">
                去评价{{ orderReviewState(order).pending ? `（${orderReviewState(order).pending}）` : '' }}
              </el-button>
            </template>
            <span v-else class="action-hint">商品已全部评价</span>
            <el-button v-if="canApplyAfterSale(order)" size="small" round @click="openAfterSale(order)">
              申请售后
            </el-button>
            <el-button
              v-else-if="afterSalePending(order)"
              link
              type="warning"
              @click="router.push('/profile?tab=after-sale')"
            >
              退款处理中 ›
            </el-button>
          </template>
          <template v-else>
            <span class="action-hint">订单已取消</span>
          </template>
        </footer>
      </article>

      <div class="pager">
        <el-pagination
          background
          layout="prev, pager, next, total"
          :total="total"
          :page-size="size"
          :current-page="page"
          @current-change="changePage"
        />
      </div>
    </template>

    <el-empty v-else :description="status ? '这个状态下还没有订单' : '还没有订单，去挑一束花吧'" :image-size="120">
      <el-button type="primary" round @click="router.push('/products')">去逛逛</el-button>
    </el-empty>

    <el-dialog v-model="reviewDialog" title="评价商品" width="560px" destroy-on-close>
      <div v-if="reviewItem" class="review-dialog">
        <div class="review-product">
          <el-image :src="reviewItem.mainImage" fit="cover" class="review-product-img">
            <template #error><div class="thumb-fallback">❀</div></template>
          </el-image>
          <div>
            <div class="dialog-product-name">{{ reviewItem.spuName }}</div>
            <div class="dialog-product-sub">{{ reviewItem.shopName }} · {{ reviewItem.specName }}</div>
          </div>
        </div>

        <div class="review-field">
          <span class="field-label">评分</span>
          <el-rate v-model="reviewForm.rating" show-score score-template="{value} 分" />
        </div>

        <div class="review-field column">
          <span class="field-label">评价内容</span>
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            :rows="4"
            maxlength="500"
            show-word-limit
            placeholder="花的新鲜度、包装、配送体验都可以说说～"
          />
        </div>

        <div class="review-field column">
          <span class="field-label">晒图（选填，最多 6 张）</span>
          <el-upload
            v-model:file-list="reviewFileList"
            list-type="picture-card"
            accept="image/*"
            multiple
            :limit="6"
            :http-request="uploadReviewImage"
            :on-remove="removeReviewImage"
            :on-exceed="() => ElMessage.warning('最多上传 6 张图片')"
          >
            <div class="upload-slot">
              <span class="upload-plus">＋</span>
              <span>晒图</span>
            </div>
          </el-upload>
        </div>

        <div class="review-field">
          <span class="field-label">匿名评价</span>
          <el-switch v-model="reviewForm.isAnonymous" :active-value="1" :inactive-value="0" />
          <span class="field-tip">匿名后商品详情页不展示你的昵称</span>
        </div>
      </div>

      <template #footer>
        <el-button @click="reviewDialog = false">取消</el-button>
        <el-button type="primary" :loading="reviewSubmitting" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="afterSaleDialog" title="申请退款 / 售后" width="560px" destroy-on-close>
      <div v-if="afterSaleOrder" class="after-sale-dialog">
        <div class="as-order-summary">
          <div class="as-order-main">
            <span class="as-order-no">订单 {{ afterSaleOrder.orderNo }}</span>
            <span class="as-order-count">订单金额 ¥{{ Number(afterSaleOrder.totalAmount).toFixed(2) }}</span>
          </div>
          <el-tag type="warning" effect="plain" round>{{ canApplyAfterSale(afterSaleOrder) ? '待提交' : '已有申请' }}</el-tag>
        </div>

        <div class="as-field">
          <span class="field-label">售后类型</span>
          <el-radio-group v-model="afterSaleForm.type">
            <el-radio-button label="REFUND_ONLY">仅退款</el-radio-button>
            <el-radio-button label="RETURN_REFUND">退货退款</el-radio-button>
          </el-radio-group>
        </div>
        <p class="as-field-tip">
          {{ afterSaleForm.type === 'REFUND_ONLY' ? '不需要寄回商品，适用于未收到货或商家同意直接退款。' : '需要把花材寄回商家，商家收到后处理退款。' }}
        </p>

        <div class="as-field">
          <span class="field-label">退款金额</span>
          <el-input-number
            v-model="afterSaleForm.refundAmount"
            :min="0.01"
            :max="Number(afterSaleOrder.totalAmount)"
            :precision="2"
            :step="1"
            controls-position="right"
            class="as-amount-input"
          />
          <span class="as-field-suffix">订单实付 ¥{{ Number(afterSaleOrder.totalAmount).toFixed(2) }}</span>
        </div>

        <div class="as-field">
          <span class="field-label">申请原因</span>
          <el-select v-model="afterSaleForm.reason" placeholder="请选择申请原因" class="as-reason-select">
            <el-option v-for="reason in afterSaleReasons" :key="reason" :label="reason" :value="reason" />
          </el-select>
        </div>

        <div class="as-field column">
          <span class="field-label">问题描述</span>
          <el-input
            v-model="afterSaleForm.description"
            type="textarea"
            :rows="3"
            maxlength="300"
            show-word-limit
            placeholder="花材状态、包装破损情况、与商家沟通结果等，写清楚有助于快速处理"
          />
        </div>

        <div class="as-field column">
          <span class="field-label">上传凭证（选填，最多 3 张）</span>
          <el-upload
            v-model:file-list="afterSaleFileList"
            list-type="picture-card"
            accept="image/*"
            multiple
            :limit="3"
            :http-request="uploadAfterSaleImage"
            :on-remove="removeAfterSaleImage"
            :on-exceed="() => ElMessage.warning('最多上传 3 张凭证图')"
          >
            <div class="upload-slot">
              <span class="upload-plus">＋</span>
              <span>凭证</span>
            </div>
          </el-upload>
        </div>

        <p class="as-notice">提交后商家会在 24 小时内处理；处理前可以在「个人中心 · 退款/售后」撤销申请。</p>
      </div>

      <template #footer>
        <el-button @click="afterSaleDialog = false">取消</el-button>
        <el-button type="primary" :loading="afterSaleSubmitting" @click="submitAfterSale">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.orders-page {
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

.tabs {
  display: flex;
  gap: 6px;
  padding: 4px;
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 12px;
  margin-bottom: 16px;
  overflow-x: auto;
}

.tab {
  padding: 8px 18px;
  font-size: 13px;
  border-radius: 9px;
  color: var(--flower-text-secondary);
  cursor: pointer;
  white-space: nowrap;
}

.tab:hover {
  background: #fdf6f8;
}

.tab.active {
  background: var(--flower-primary-light);
  color: var(--flower-primary-dark);
  font-weight: 600;
}

.order-card {
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 16px;
  padding: 16px 20px;
  margin-bottom: 14px;
}

.order-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 12px;
  border-bottom: 1px dashed var(--flower-border);
}

.order-meta {
  display: flex;
  align-items: baseline;
  gap: 12px;
  flex-wrap: wrap;
}

.order-no {
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.order-time {
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.order-body {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  padding: 12px 0 4px;
}

.order-summary {
  flex: 1;
  min-width: 0;
}

.summary-line {
  display: flex;
  gap: 10px;
  font-size: 12.5px;
  line-height: 1.8;
  color: #5f4a50;
}

.summary-label {
  flex: none;
  width: 56px;
  color: var(--flower-text-secondary);
}

.address {
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.order-amount {
  flex: none;
  text-align: right;
}

.amount-label {
  display: block;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.order-amount strong {
  color: var(--flower-primary);
  font-size: 20px;
}

.order-extend {
  border-top: 1px dashed #f7edf0;
  padding-top: 4px;
  margin-top: 6px;
}

.order-detail {
  background: #fffbfc;
  border: 1px solid #f9edf0;
  border-radius: 12px;
  padding: 12px 14px;
  margin-top: 8px;
}

.detail-row {
  display: grid;
  grid-template-columns: 56px 1fr 80px 60px 90px 64px;
  align-items: center;
  gap: 12px;
  padding: 8px 0;
  border-bottom: 1px solid #fbf3f5;
}

.detail-row:last-of-type {
  border-bottom: none;
}

.thumb {
  width: 56px;
  height: 56px;
  border-radius: 8px;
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
  font-size: 18px;
  color: #e8a8ba;
}

.detail-name {
  font-size: 13px;
  font-weight: 600;
}

.detail-spec {
  margin-top: 2px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.detail-price,
.detail-count {
  font-size: 12.5px;
  color: #6b565b;
}

.detail-subtotal {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--flower-primary);
  text-align: right;
}

.timeline {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 18px;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed #f3e1e7;
}

.timeline-item {
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.timeline-label {
  color: var(--flower-primary-dark);
  margin-right: 4px;
}

.detail-failed {
  margin: 0;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.detail-review {
  display: flex;
  justify-content: center;
}

.review-link {
  font-size: 12px;
}

.review-dialog {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.review-product {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  background: var(--flower-bg);
  border-radius: 10px;
}

.review-product-img {
  width: 52px;
  height: 52px;
  border-radius: 8px;
  flex-shrink: 0;
}

.dialog-product-name {
  font-size: 14px;
  font-weight: 600;
}

.dialog-product-sub {
  margin-top: 4px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.review-field {
  display: flex;
  align-items: center;
  gap: 10px;
}

.review-field.column {
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
}

.field-label {
  font-size: 12.5px;
  color: var(--flower-text-secondary);
  white-space: nowrap;
}

.field-tip {
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.upload-slot {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  color: var(--flower-text-secondary);
  font-size: 12px;
}

.upload-plus {
  font-size: 20px;
  line-height: 1;
}

.review-dialog :deep(.el-rate) {
  height: auto;
}

.review-dialog :deep(.el-textarea__inner) {
  font-size: 13px;
}

/* 售后弹窗 */
.after-sale-dialog {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.as-order-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 14px;
  border-radius: 10px;
  background: var(--flower-bg);
}

.as-order-main {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.as-order-no {
  font-size: 13px;
  font-weight: 600;
}

.as-order-count {
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.as-field {
  display: flex;
  align-items: center;
  gap: 12px;
}

.as-field.column {
  flex-direction: column;
  align-items: stretch;
  gap: 8px;
}

.as-field-tip {
  margin: -6px 0 0;
  font-size: 11.5px;
  line-height: 1.6;
  color: var(--flower-text-secondary);
}

.as-field-suffix {
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.as-amount-input {
  width: 160px;
}

.as-reason-select {
  flex: 1;
  max-width: 320px;
}

.as-notice {
  margin: 0;
  padding: 10px 12px;
  border-radius: 8px;
  background: #fff8e8;
  color: #9a6b17;
  font-size: 11.5px;
  line-height: 1.7;
}

@media (max-width: 760px) {
  .detail-review {
    justify-content: flex-start;
  }
}

.order-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 8px;
  padding-top: 10px;
  border-top: 1px dashed #f7edf0;
}

.action-hint {
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 22px;
}

@media (max-width: 760px) {
  .order-body {
    flex-direction: column;
    gap: 8px;
  }

  .order-amount {
    text-align: left;
  }

  .detail-row {
    grid-template-columns: 48px 1fr 60px 56px;
  }

  .detail-price,
  .detail-count {
    display: none;
  }
}
</style>
