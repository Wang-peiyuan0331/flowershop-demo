<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  exportMerchantOrdersApi,
  getMerchantOrderDetailApi,
  getMerchantOrderPageApi,
  shipMerchantOrderApi
} from '@/api/merchant'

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
const orders = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const loading = ref(false)
const exporting = ref(false)
const shippingId = ref(null)
const details = reactive({})
const expandedIds = ref(new Set())

function metaOf(order) {
  return statusMeta[order.status] || { text: order.status, type: 'info' }
}

async function load() {
  loading.value = true
  try {
    const res = await getMerchantOrderPageApi({
      page: page.value,
      size,
      status: status.value || undefined
    })
    orders.value = res.data?.records || []
    total.value = Number(res.data?.total || 0)
    // 刷新后仍展开的行要重新拉明细，否则会显示“加载失败”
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

function switchTab(value) {
  router.replace({ path: '/merchant/orders', query: value ? { status: value } : {} })
}

function changePage(value) {
  page.value = value
  expandedIds.value = new Set()
  load()
}

async function loadDetail(row) {
  if (details[row.id]?.data || details[row.id]?.loading) return
  details[row.id] = { loading: true, data: null }
  try {
    const res = await getMerchantOrderDetailApi(row.id)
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

async function ship(row) {
  const confirmed = await ElMessageBox.confirm(
    `确认已把订单 ${row.orderNo} 的花束交给配送？发货后顾客才能确认收货。`,
    '确认发货',
    { confirmButtonText: '确认发货', cancelButtonText: '再看看', type: 'warning' }
  ).catch(() => false)
  if (!confirmed) return
  shippingId.value = row.id
  try {
    const res = await shipMerchantOrderApi(row.id)
    ElMessage.success(res.msg || '已发货')
    delete details[row.id]
    await load()
  } finally {
    shippingId.value = null
  }
}

function pickFileName(disposition) {
  if (!disposition) return ''
  const star = /filename\*=UTF-8''([^;]+)/i.exec(disposition)
  if (star?.[1]) {
    try {
      return decodeURIComponent(star[1])
    } catch {
      return star[1]
    }
  }
  const plain = /filename="?([^";]+)"?/i.exec(disposition)
  return plain?.[1] || ''
}

async function exportExcel() {
  exporting.value = true
  try {
    const response = await exportMerchantOrdersApi(status.value || undefined)
    const blob = new Blob([response.data], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const name =
      pickFileName(response.headers?.['content-disposition']) ||
      `本店订单-${status.value || '全部'}.xlsx`
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = name
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功，已开始下载')
  } catch {
    // 错误提示由请求拦截器统一处理
  } finally {
    exporting.value = false
  }
}

watch(
  () => route.query.status,
  () => {
    page.value = 1
    load()
  }
)

onMounted(load)
</script>

<template>
  <div class="merchant-orders">
    <div class="page-head">
      <div>
        <h2>订单管理</h2>
        <p class="muted">只显示包含本店商品的订单；发货后顾客确认收货，订单才会完成</p>
      </div>
      <div class="head-actions">
        <el-button :loading="loading" @click="load">刷新</el-button>
        <el-button :loading="exporting" type="primary" plain @click="exportExcel">
          导出 Excel
        </el-button>
      </div>
    </div>

    <div class="filter-bar">
      <button
        v-for="tab in statusTabs"
        :key="tab.value"
        type="button"
        class="filter-btn"
        :class="{ active: status === tab.value }"
        @click="switchTab(tab.value)"
      >
        {{ tab.label }}
      </button>
      <span class="filter-hint">共 {{ total }} 单</span>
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
              <div class="expand-grid">
                <div class="expand-block">
                  <div class="block-title">本店商品（{{ details[row.id].data.items?.length || 0 }} 行）</div>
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
                      <div class="item-spec">{{ item.specName }}</div>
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
              </div>
            </template>
            <el-empty v-else description="明细加载失败，可点击刷新后重试" :image-size="60" />
          </div>
        </template>
      </el-table-column>

      <el-table-column label="订单 / 收货人" min-width="196">
        <template #default="{ row }">
          <div class="order-no">{{ row.orderNo }}</div>
          <div class="order-time">{{ row.createTime }}</div>
          <div class="order-receiver">{{ row.receiverName }} {{ row.receiverPhone }}</div>
        </template>
      </el-table-column>

      <el-table-column label="金额" width="96" align="right">
        <template #default="{ row }">
          <span class="amount">¥{{ Number(row.totalAmount).toFixed(2) }}</span>
        </template>
      </el-table-column>

      <el-table-column label="状态" width="84" align="center">
        <template #default="{ row }">
          <el-tag :type="metaOf(row).type" effect="light" round size="small">{{ metaOf(row).text }}</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="92" align="center">
        <template #default="{ row }">
          <el-button
            v-if="row.status === 'PAID'"
            type="primary"
            size="small"
            round
            :loading="shippingId === row.id"
            @click="ship(row)"
          >
            发货
          </el-button>
          <span v-else class="op-hint">
            {{ row.status === 'PAY_WAIT' ? '待支付' : row.status === 'SHIPPED' ? '运输中' : '已结束' }}
          </span>
        </template>
      </el-table-column>

      <template #empty>
        <el-empty
          :description="status ? '这个状态下暂时没有订单' : '本店还没有订单'"
          :image-size="96"
        />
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

    <div class="foot-note">
      提示：状态机只允许「待发货 → 已发货」；已取消或待支付的订单不能发货，接口会直接拒绝。
    </div>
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
  flex-wrap: wrap;
  gap: 6px;
  margin: 18px 0 14px;
  padding: 6px;
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 12px;
}

.filter-btn {
  border: none;
  background: transparent;
  padding: 8px 14px;
  border-radius: 8px;
  font-size: 13px;
  color: var(--flower-text-secondary);
  cursor: pointer;
  transition: all 0.15s ease;
}

.filter-btn:hover {
  color: var(--flower-primary);
}

.filter-btn.active {
  background: var(--flower-primary-light);
  color: var(--flower-primary);
  font-weight: 600;
}

.filter-hint {
  margin-left: auto;
  padding-right: 8px;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.order-table {
  background: #fff;
  border-radius: 12px;
}

.order-no {
  font-weight: 600;
  font-size: 13px;
}

.order-time {
  margin-top: 4px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.address {
  max-width: 230px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.order-receiver {
  margin-top: 4px;
  font-size: 12px;
  color: var(--flower-text);
}

.amount {
  font-weight: 700;
  color: var(--flower-primary);
}

.op-hint {
  font-size: 12px;
  color: var(--flower-text-secondary);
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

.expand-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.3fr) minmax(0, 1fr);
  gap: 16px;
}

.expand-block {
  background: #fff;
  border-radius: 10px;
  padding: 12px 14px;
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
  width: 46px;
  height: 46px;
  border-radius: 8px;
  flex-shrink: 0;
}

.item-main {
  flex: 1;
  min-width: 0;
}

.item-name {
  font-size: 13px;
}

.item-spec {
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
  font-size: 13px;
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
  color: var(--flower-text);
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

@media (max-width: 1000px) {
  .expand-grid {
    grid-template-columns: 1fr;
  }
}
</style>
