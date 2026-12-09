<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  exportAdminOrdersApi,
  getAdminOrderDetailApi,
  getAdminOrderPageApi
} from '@/api/admin'
import { saveBlobResponse } from '@/utils/download'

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

const statusMeta = {
  PAY_WAIT: { text: '待支付', type: 'warning' },
  PAID: { text: '待发货', type: 'primary' },
  SHIPPED: { text: '已发货', type: 'success' },
  FINISHED: { text: '已完成', type: 'info' },
  CANCEL: { text: '已取消', type: 'info' }
}

const status = computed(() => route.query.status || '')
const orderNo = ref(route.query.orderNo || '')
const orders = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const loading = ref(false)
const exporting = ref(false)
const details = reactive({})
const expandedIds = ref(new Set())

function metaOf(order) {
  return statusMeta[order.status] || { text: order.status, type: 'info' }
}

async function load() {
  loading.value = true
  try {
    const res = await getAdminOrderPageApi({
      page: page.value,
      size,
      status: status.value || undefined,
      orderNo: orderNo.value || undefined
    })
    orders.value = res.data?.records || []
    total.value = Number(res.data?.total || 0)
    orders.value.forEach((row) => {
      if (expandedIds.value.has(row.id)) {
        delete details[row.id]
        loadDetail(row)
      }
    })
  } catch {
    orders.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function buildQuery(extra = {}) {
  return {
    ...(status.value ? { status: status.value } : {}),
    ...(orderNo.value ? { orderNo: orderNo.value } : {}),
    ...extra
  }
}

function switchTab(value) {
  const query = {}
  if (value) query.status = value
  if (orderNo.value) query.orderNo = orderNo.value
  router.replace({ path: '/admin/orders', query })
}

function search() {
  page.value = 1
  const current = route.query
  const same = (current.status || '') === status.value && (current.orderNo || '') === orderNo.value && !current.page
  const query = {}
  if (status.value) query.status = status.value
  if (orderNo.value) query.orderNo = orderNo.value
  router.replace({ path: '/admin/orders', query })
  if (same) load()
}

function clearOrderNo() {
  orderNo.value = ''
  search()
}

function changePage(value) {
  page.value = value
  expandedIds.value = new Set()
  router.replace({ path: '/admin/orders', query: buildQuery({ page: value }) })
}

async function loadDetail(row) {
  if (details[row.id]?.data || details[row.id]?.loading) return
  details[row.id] = { loading: true, data: null }
  try {
    const res = await getAdminOrderDetailApi(row.id)
    details[row.id] = { loading: false, data: res.data }
  } catch {
    details[row.id] = { loading: false, data: null }
  }
}

function onExpand(row, expandedRows) {
  expandedIds.value = new Set(expandedRows.map((item) => item.id))
  if (expandedRows.includes(row)) loadDetail(row)
}

function timeline(detail) {
  if (!detail) return []
  return [
    { label: '下单', time: detail.createTime },
    { label: '支付', time: detail.payTime },
    { label: '发货', time: detail.shipTime },
    { label: '完成', time: detail.finishTime },
    { label: '取消', time: detail.cancelTime }
  ].filter((row) => row.time)
}

async function exportExcel() {
  exporting.value = true
  try {
    const response = await exportAdminOrdersApi({
      status: status.value || undefined,
      orderNo: orderNo.value || undefined
    })
    saveBlobResponse(response, '全平台订单.xlsx')
    ElMessage.success('导出成功，已开始下载')
  } catch {
    // 提示由请求拦截器处理
  } finally {
    exporting.value = false
  }
}

function shortTime(value) {
  return value ? String(value).slice(5, 16) : '-'
}

watch(
  () => route.query,
  () => {
    orderNo.value = route.query.orderNo || ''
    page.value = Number(route.query.page || 1)
    load()
  }
)

onMounted(load)
</script>

<template>
  <div class="admin-orders">
    <div class="page-head">
      <div>
        <h2>全平台订单</h2>
        <p class="muted">订单按商家自动拆单；可查全部状态并导出 Excel，操作由顾客与商家各自完成</p>
      </div>
      <div class="head-actions">
        <el-button :loading="loading" @click="load">刷新</el-button>
        <el-button :loading="exporting" type="primary" plain @click="exportExcel">导出 Excel</el-button>
      </div>
    </div>

    <div class="filter-bar">
      <el-input
        v-model="orderNo"
        placeholder="输入完整订单号查询"
        clearable
        class="order-input"
        @keyup.enter="search"
        @clear="clearOrderNo"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" plain @click="search">查询</el-button>
      <span class="filter-hint">共 {{ total }} 单</span>
    </div>

    <div class="tabs">
      <button
        v-for="tab in statusTabs"
        :key="tab.value"
        type="button"
        class="tab-btn"
        :class="{ active: status === tab.value }"
        @click="switchTab(tab.value)"
      >
        {{ tab.label }}
      </button>
    </div>

    <el-table
      v-loading="loading"
      :data="orders"
      row-key="id"
      class="order-table"
      @expand-change="onExpand"
    >
      <el-table-column type="expand">
        <template #default="{ row }">
          <div class="expand-body">
            <div v-if="details[row.id]?.loading" class="expand-loading">
              <el-icon class="is-loading"><Loading /></el-icon>
              正在加载明细…
            </div>
            <template v-else-if="details[row.id]?.data">
              <div class="expand-block">
                <div class="block-title">商品明细（{{ details[row.id].data.items?.length || 0 }} 行）</div>
                <div
                  v-for="item in details[row.id].data.items"
                  :key="item.id || item.skuId"
                  class="item-row"
                >
                  <el-image
                    :src="item.mainImage"
                    fit="cover"
                    class="item-img"
                    :preview-src-list="item.mainImage ? [item.mainImage] : []"
                    preview-teleported
                  />
                  <div class="item-main">
                    <div class="item-name">{{ item.spuName }}</div>
                    <div class="item-sub">{{ item.shopName }} · {{ item.specName }}</div>
                  </div>
                  <div class="item-price">
                    ¥{{ Number(item.price).toFixed(2) }} × {{ item.count }}
                    <span class="subtotal">¥{{ Number(item.subtotal).toFixed(2) }}</span>
                  </div>
                </div>
              </div>

              <div class="expand-block">
                <div class="block-title">收货信息</div>
                <div class="receiver">
                  <div>{{ row.receiverName }} {{ row.receiverPhone }}</div>
                  <div class="muted">{{ row.receiverAddress }}</div>
                </div>
                <div class="block-title mt-16">订单进度</div>
                <div class="timeline">
                  <div v-for="node in timeline(details[row.id].data)" :key="node.label" class="timeline-row">
                    <span class="dot" />
                    <span class="node-label">{{ node.label }}</span>
                    <span class="node-time">{{ node.time }}</span>
                  </div>
                </div>
              </div>
            </template>
            <el-empty v-else description="明细加载失败，可点击刷新后重试" :image-size="60" />
          </div>
        </template>
      </el-table-column>

      <el-table-column label="订单 / 收货人" min-width="220">
        <template #default="{ row }">
          <div class="order-no">{{ row.orderNo }}</div>
          <div class="order-sub">{{ shortTime(row.createTime) }} · {{ row.receiverName }} {{ row.receiverPhone }}</div>
        </template>
      </el-table-column>

      <el-table-column label="金额" width="104" align="right">
        <template #default="{ row }">
          <span class="amount">¥{{ Number(row.totalAmount).toFixed(2) }}</span>
        </template>
      </el-table-column>

      <el-table-column label="状态" width="88" align="center">
        <template #default="{ row }">
          <el-tag :type="metaOf(row).type" effect="light" round size="small">{{ metaOf(row).text }}</el-tag>
        </template>
      </el-table-column>

      <template #empty>
        <el-empty :description="orderNo ? '没有匹配该订单号的订单' : '这个状态下暂时没有订单'" :image-size="96" />
      </template>
    </el-table>

    <div v-if="total > size" class="pager">
      <el-pagination
        layout="prev, pager, next"
        :current-page="page"
        :page-size="size"
        :total="total"
        background
        @current-change="changePage"
      />
    </div>

    <div class="foot-note">提示：平台端只做查询与导出，不介入订单状态流转，避免与顾客、商家操作互相覆盖。</div>
  </div>
</template>

<style scoped>
.page-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

h2 {
  margin: 0;
  font-size: 20px;
}

.muted {
  margin: 6px 0 0;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.head-actions {
  display: flex;
  gap: 8px;
}

.filter-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 16px 0 10px;
  padding: 10px 14px;
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 12px;
}

.order-input {
  width: 280px;
}

.filter-hint {
  margin-left: auto;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.tabs {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 14px;
  padding: 6px;
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 12px;
}

.tab-btn {
  border: none;
  background: transparent;
  padding: 8px 14px;
  border-radius: 8px;
  font-size: 13px;
  color: var(--flower-text-secondary);
  cursor: pointer;
}

.tab-btn:hover {
  color: var(--flower-primary);
}

.tab-btn.active {
  background: var(--flower-primary-light);
  color: var(--flower-primary);
  font-weight: 600;
}

.order-table {
  background: #fff;
  border-radius: 12px;
}

.order-no {
  font-size: 13px;
  font-weight: 600;
}

.order-sub {
  margin-top: 4px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.amount {
  font-weight: 700;
  color: var(--flower-primary);
}

.expand-body {
  padding: 6px 16px 16px;
  background: var(--flower-bg);
}

.expand-loading {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 12px;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.expand-block {
  background: #fff;
  border-radius: 10px;
  padding: 12px 14px;
  margin-bottom: 12px;
}

.expand-block:last-child {
  margin-bottom: 0;
}

.block-title {
  font-size: 12px;
  font-weight: 600;
  color: var(--flower-text-secondary);
  letter-spacing: 0.5px;
}

.item-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
  border-bottom: 1px dashed var(--flower-border);
}

.item-row:last-child {
  border-bottom: none;
}

.item-img {
  width: 44px;
  height: 44px;
  border-radius: 8px;
  flex-shrink: 0;
}

.item-main {
  flex: 1;
  min-width: 0;
}

.item-name {
  font-size: 12.5px;
}

.item-sub {
  margin-top: 3px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.item-price {
  text-align: right;
  font-size: 12px;
  white-space: nowrap;
}

.subtotal {
  display: block;
  margin-top: 2px;
  font-weight: 600;
  color: var(--flower-primary);
}

.receiver {
  margin-top: 10px;
  font-size: 12.5px;
  line-height: 1.7;
}

.mt-16 {
  margin-top: 16px;
}

.timeline {
  margin-top: 8px;
}

.timeline-row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 3px 0;
  font-size: 12px;
}

.dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--flower-primary);
}

.node-label {
  width: 32px;
}

.node-time {
  color: var(--flower-text-secondary);
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}

.foot-note {
  margin-top: 14px;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

@media (max-width: 1100px) {
  .page-head {
    flex-direction: column;
  }
}
</style>
