<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  approveMerchantAfterSaleApi,
  completeMerchantAfterSaleApi,
  getMerchantAfterSalePageApi,
  rejectMerchantAfterSaleApi
} from '@/api/merchant'

const route = useRoute()
const router = useRouter()

const tabs = [
  { label: '全部', value: '' },
  { label: '待处理', value: 'PENDING' },
  { label: '已同意', value: 'APPROVED' },
  { label: '已退款', value: 'COMPLETED' },
  { label: '已驳回', value: 'REJECTED' },
  { label: '已撤销', value: 'CANCELLED' }
]

const statusFilter = computed(() => {
  const raw = route.query.status
  return typeof raw === 'string' ? raw : ''
})

const statusMeta = {
  PENDING: { text: '待处理', type: 'warning' },
  APPROVED: { text: '已同意 · 待退款', type: 'primary' },
  REJECTED: { text: '已驳回', type: 'danger' },
  CANCELLED: { text: '顾客已撤销', type: 'info' },
  COMPLETED: { text: '已退款', type: 'success' }
}

function statusOf(item) {
  return statusMeta[item.status] || { text: item.statusDesc || item.status, type: 'info' }
}

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const loading = ref(false)

const handleVisible = ref(false)
const handleMode = ref('approve')
const handleTarget = ref(null)
const handleRemark = ref('')
const handleSaving = ref(false)

const modeConfig = {
  approve: {
    title: '同意售后申请',
    hint: '同意后顾客会看到「商家已同意」，退货退款需等待花材寄回；确认后可继续点「完成退款」结束流程。',
    placeholder: '可填写同意说明，例如：已确认花材损伤，同意退回 139 元',
    confirm: '确认同意',
    type: 'primary'
  },
  reject: {
    title: '驳回售后申请',
    hint: '驳回原因会展示给顾客，请写清楚判定依据，避免顾客反复申诉。',
    placeholder: '请填写驳回原因，例如：照片未显示花材损伤，不符合退款条件',
    confirm: '确认驳回',
    type: 'danger'
  },
  complete: {
    title: '完成退款',
    hint: '确认款项已按申请金额退回顾客；完成后售后单关闭，不可再次操作。',
    placeholder: '可填写打款说明，例如：已原路退回 139 元，预计 1-3 个工作日到账',
    confirm: '确认已退款',
    type: 'success'
  }
}

const quickTemplates = computed(() => {
  if (handleMode.value === 'approve') {
    return [
      '已核实花材损伤，同意本次售后申请，退款将按流程处理。',
      '同意退货退款，请将花材按原包装寄回，收到后完成退款。'
    ]
  }
  if (handleMode.value === 'reject') {
    return [
      '照片未显示花材损伤，暂不符合退款条件，如有疑问请联系店铺客服。',
      '订单已正常签收且超过售后时效，本次申请无法通过。'
    ]
  }
  return ['退款已原路退回，请注意查收。', '已完成退款，感谢理解，期待下次为您服务。']
})

async function load() {
  loading.value = true
  try {
    const res = await getMerchantAfterSalePageApi({
      page: page.value,
      size,
      status: statusFilter.value || undefined
    })
    list.value = res.data?.records || []
    total.value = Number(res.data?.total || 0)
  } catch {
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function switchTab(value) {
  router.replace({
    path: '/merchant/after-sales',
    query: value ? { status: value } : {}
  })
}

function changePage(value) {
  page.value = value
  load()
}

function openHandle(item, mode) {
  handleTarget.value = item
  handleMode.value = mode
  handleRemark.value = ''
  handleVisible.value = true
}

function appendTemplate(text) {
  if (!handleRemark.value.trim()) {
    handleRemark.value = text
    return
  }
  if (handleRemark.value.includes(text)) return
  handleRemark.value = `${handleRemark.value.replace(/\s+$/, '')} ${text}`
}

async function submitHandle() {
  if (!handleTarget.value) return
  const remark = handleRemark.value.trim()
  if (handleMode.value === 'reject' && !remark) {
    ElMessage.warning('驳回时请填写驳回原因')
    return
  }
  if (remark.length > 500) {
    ElMessage.warning('处理备注最多 500 字')
    return
  }
  handleSaving.value = true
  try {
    let res = null
    if (handleMode.value === 'approve') {
      res = await approveMerchantAfterSaleApi(handleTarget.value.id, remark)
    } else if (handleMode.value === 'reject') {
      res = await rejectMerchantAfterSaleApi(handleTarget.value.id, remark)
    } else {
      res = await completeMerchantAfterSaleApi(handleTarget.value.id, remark)
    }
    ElMessage.success(res?.msg || '处理成功')
    handleVisible.value = false
    const nextPage = list.value.length === 1 && page.value > 1 ? page.value - 1 : page.value
    await load()
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    handleSaving.value = false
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
  <div class="merchant-after-sales">
    <div class="page-head">
      <div>
        <h2>售后处理</h2>
        <p class="muted">本店订单的退款 / 退货申请；先同意，退款打完后点「完成退款」闭环</p>
      </div>
      <el-button :loading="loading" @click="load">刷新</el-button>
    </div>

    <div class="filter-bar">
      <button
        v-for="tab in tabs"
        :key="tab.value"
        type="button"
        class="filter-btn"
        :class="{ active: statusFilter === tab.value }"
        @click="switchTab(tab.value)"
      >
        {{ tab.label }}
      </button>
      <span class="filter-hint">共 {{ total }} 条</span>
    </div>

    <div v-loading="loading" class="as-list">
      <article v-for="item in list" :key="item.id" class="as-card">
        <header class="as-head">
          <div class="as-head-main">
            <span class="as-no">{{ item.afterSaleNo }}</span>
            <span class="as-time">{{ String(item.createTime || '').replace('T', ' ').slice(0, 16) }}</span>
          </div>
          <el-tag :type="statusOf(item).type" effect="plain" round>{{ statusOf(item).text }}</el-tag>
        </header>

        <div class="as-product-line">
          <div class="as-product">{{ item.productSummary || '订单商品' }}</div>
          <strong class="as-refund">¥{{ Number(item.refundAmount).toFixed(2) }}</strong>
        </div>

        <div class="as-sub-line">
          订单 {{ item.orderNo }} · 订单金额 ¥{{ Number(item.orderAmount || 0).toFixed(2) }}
        </div>

        <div class="as-buyer">
          <span class="as-buyer-name">买家 {{ item.buyerNickname || '顾客' }}</span>
          <span>收货人 {{ item.receiverName }} {{ item.receiverPhone }}</span>
          <span class="as-address">{{ item.receiverAddress }}</span>
        </div>

        <div class="as-meta">
          <el-tag size="small" effect="plain">{{ item.typeDesc || item.type }}</el-tag>
          <span class="as-reason">{{ item.reason }}</span>
        </div>

        <p v-if="item.description" class="as-desc">{{ item.description }}</p>

        <div v-if="item.imageList?.length" class="as-images">
          <el-image
            v-for="(img, index) in item.imageList"
            :key="img + index"
            :src="img"
            fit="cover"
            class="as-img"
            :preview-src-list="item.imageList"
            :initial-index="index"
            preview-teleported
          />
        </div>

        <div v-if="item.handleRemark" class="handle-box">
          <div class="handle-title">
            <span>商家处理备注</span>
            <span class="handle-time">{{ String(item.handleTime || '').replace('T', ' ').slice(0, 16) }}</span>
          </div>
          <p class="handle-text">{{ item.handleRemark }}</p>
        </div>

        <footer class="as-footer">
          <span class="as-foot-hint">
            <template v-if="item.status === 'PENDING'">等待商家处理，同意或驳回后顾客会收到结果</template>
            <template v-else-if="item.status === 'APPROVED'">已同意，退款打完后请点「完成退款」</template>
            <template v-else-if="item.status === 'COMPLETED'">售后已完成，流程闭环</template>
            <template v-else-if="item.status === 'REJECTED'">已驳回，顾客可修改后重新申请</template>
            <template v-else>顾客已撤销，无需处理</template>
          </span>
          <div class="as-actions">
            <template v-if="item.status === 'PENDING'">
              <el-button size="small" round @click="openHandle(item, 'reject')">驳回</el-button>
              <el-button type="primary" size="small" round @click="openHandle(item, 'approve')">同意申请</el-button>
            </template>
            <el-button
              v-else-if="item.status === 'APPROVED'"
              type="success"
              size="small"
              round
              @click="openHandle(item, 'complete')"
            >
              完成退款
            </el-button>
          </div>
        </footer>
      </article>

      <el-empty
        v-if="!loading && !list.length"
        :description="statusFilter ? '这个状态下还没有售后申请' : '本店还没有售后申请'"
        :image-size="96"
      />
    </div>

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
      提示：状态机为「待处理 → 已同意 → 已退款」或「待处理 → 已驳回」；已撤销的申请无需处理。
    </div>

    <el-dialog v-model="handleVisible" :title="modeConfig[handleMode].title" width="560px" destroy-on-close>
      <div v-if="handleTarget" class="dialog-body">
        <div class="dialog-summary">
          <div class="dialog-product">{{ handleTarget.productSummary }}</div>
          <div class="dialog-line">
            售后单 {{ handleTarget.afterSaleNo }} · 申请退款
            <strong>¥{{ Number(handleTarget.refundAmount).toFixed(2) }}</strong>
          </div>
        </div>

        <p class="dialog-hint">{{ modeConfig[handleMode].hint }}</p>

        <el-input
          v-model="handleRemark"
          type="textarea"
          :rows="4"
          maxlength="500"
          show-word-limit
          :placeholder="modeConfig[handleMode].placeholder"
        />

        <div class="templates">
          <span class="templates-label">快捷话术</span>
          <button
            v-for="template in quickTemplates"
            :key="template"
            type="button"
            class="template-btn"
            @click="appendTemplate(template)"
          >
            {{ template.length > 16 ? template.slice(0, 16) + '…' : template }}
          </button>
        </div>
      </div>

      <template #footer>
        <el-button @click="handleVisible = false">取消</el-button>
        <el-button :type="modeConfig[handleMode].type" :loading="handleSaving" @click="submitHandle">
          {{ modeConfig[handleMode].confirm }}
        </el-button>
      </template>
    </el-dialog>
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

.as-list {
  min-height: 160px;
}

.as-card {
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 14px;
  padding: 16px 18px;
  margin-bottom: 14px;
  box-shadow: var(--flower-shadow);
}

.as-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 10px;
  border-bottom: 1px dashed var(--flower-border);
}

.as-head-main {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 10px;
  min-width: 0;
}

.as-no {
  font-size: 12.5px;
  font-weight: 600;
  letter-spacing: 0.3px;
}

.as-time {
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.as-product-line {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 12px;
}

.as-product {
  font-size: 14px;
  font-weight: 600;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.as-refund {
  flex-shrink: 0;
  font-size: 17px;
  color: var(--flower-primary);
}

.as-sub-line {
  margin-top: 4px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.as-buyer {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px 12px;
  margin-top: 10px;
  padding: 9px 12px;
  border-radius: 9px;
  background: var(--flower-bg);
  font-size: 12px;
}

.as-address {
  flex-basis: 100%;
  color: var(--flower-text-secondary);
  font-size: 11.5px;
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

.as-img {
  width: 64px;
  height: 64px;
  border-radius: 8px;
}

.handle-box {
  margin-top: 12px;
  padding: 10px 12px;
  border-radius: 9px;
  background: #f7fbf7;
  border: 1px solid #e3f0e4;
}

.handle-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  font-size: 11.5px;
  font-weight: 600;
  color: #4a7a52;
}

.handle-time {
  font-weight: 400;
  color: #8aa48d;
}

.handle-text {
  margin: 6px 0 0;
  font-size: 12.5px;
  line-height: 1.7;
  color: #45604a;
}

.as-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 14px;
}

.as-foot-hint {
  flex: 1;
  min-width: 180px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.as-actions {
  display: flex;
  gap: 8px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}

.foot-note {
  margin-top: 14px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.dialog-body {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.dialog-summary {
  padding: 10px 12px;
  border-radius: 9px;
  background: var(--flower-bg);
}

.dialog-product {
  font-size: 13.5px;
  font-weight: 600;
}

.dialog-line {
  margin-top: 5px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.dialog-line strong {
  color: var(--flower-primary);
  font-size: 13px;
}

.dialog-hint {
  margin: 0;
  font-size: 11.5px;
  line-height: 1.7;
  color: var(--flower-text-secondary);
}

.templates {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}

.templates-label {
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.template-btn {
  border: 1px solid var(--flower-border);
  background: #fff;
  border-radius: 999px;
  padding: 5px 10px;
  font-size: 11.5px;
  color: #7c5c65;
  cursor: pointer;
}

.template-btn:hover {
  border-color: var(--flower-primary);
  color: var(--flower-primary);
}
</style>
