<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getAdminOperationLogPageApi } from '@/api/admin'

const route = useRoute()
const router = useRouter()

const moduleOptions = ['分类管理', '用户管理', '商家管理', '轮播图管理', '公告管理', '订单管理']

const keyword = ref(route.query.keyword || '')
const moduleFilter = ref(route.query.module || '')
const resultFilter = ref(
  route.query.resultStatus != null && route.query.resultStatus !== '' ? Number(route.query.resultStatus) : ''
)
const dateRange = ref(
  route.query.startTime && route.query.endTime
    ? [route.query.startTime, route.query.endTime]
    : null
)
const page = ref(Number(route.query.page || 1))
const size = 10
const list = ref([])
const total = ref(0)
const loading = ref(false)
const detailVisible = ref(false)
const current = ref(null)

const methodMeta = {
  GET: { type: 'info' },
  POST: { type: 'success' },
  PUT: { type: 'warning' },
  DELETE: { type: 'danger' }
}

const moduleType = {
  分类管理: 'success',
  用户管理: 'primary',
  商家管理: 'warning',
  轮播图管理: 'info',
  公告管理: 'danger',
  订单管理: 'success'
}

function operatorName(row) {
  return row.operatorNickname || row.operatorName || '未知'
}

function shortUri(uri) {
  if (!uri) return '—'
  return uri.replace(/^\/api/, '')
}

function displayIp(ip) {
  if (!ip) return '—'
  if (ip === '0:0:0:0:0:0:0:1' || ip === '::1') return '127.0.0.1（本机）'
  return ip
}

function prettyParams(raw) {
  if (!raw) return '—'
  try {
    return JSON.stringify(JSON.parse(raw), null, 2)
  } catch {
    return raw
  }
}

function openDetail(row) {
  current.value = row
  detailVisible.value = true
}

async function load() {
  loading.value = true
  try {
    const res = await getAdminOperationLogPageApi({
      page: page.value,
      size,
      keyword: keyword.value || undefined,
      module: moduleFilter.value || undefined,
      resultStatus: resultFilter.value === '' ? undefined : resultFilter.value,
      startTime: dateRange.value?.[0] || undefined,
      endTime: dateRange.value?.[1] || undefined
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

function queryOf(overrides = {}) {
  return {
    ...(keyword.value ? { keyword: keyword.value } : {}),
    ...(moduleFilter.value ? { module: moduleFilter.value } : {}),
    ...(resultFilter.value === '' ? {} : { resultStatus: resultFilter.value }),
    ...(dateRange.value?.length === 2
      ? { startTime: dateRange.value[0], endTime: dateRange.value[1] }
      : {}),
    ...overrides
  }
}

function search() {
  page.value = 1
  const target = queryOf()
  const currentQuery = route.query
  const same =
    (currentQuery.keyword || '') === (target.keyword || '') &&
    (currentQuery.module || '') === (target.module || '') &&
    String(currentQuery.resultStatus ?? '') === String(target.resultStatus ?? '') &&
    (currentQuery.startTime || '') === (target.startTime || '') &&
    (currentQuery.endTime || '') === (target.endTime || '') &&
    !currentQuery.page
  router.replace({ path: '/admin/operation-logs', query: target })
  if (same) load()
}

function resetFilters() {
  keyword.value = ''
  moduleFilter.value = ''
  resultFilter.value = ''
  dateRange.value = null
  page.value = 1
  router.replace({ path: '/admin/operation-logs' })
}

function changePage(value) {
  page.value = value
  router.replace({ path: '/admin/operation-logs', query: queryOf({ page: value }) })
}

watch(
  () => route.query,
  () => {
    keyword.value = route.query.keyword || ''
    moduleFilter.value = route.query.module || ''
    resultFilter.value =
      route.query.resultStatus != null && route.query.resultStatus !== ''
        ? Number(route.query.resultStatus)
        : ''
    dateRange.value =
      route.query.startTime && route.query.endTime
        ? [route.query.startTime, route.query.endTime]
        : null
    page.value = Number(route.query.page || 1)
    load()
  }
)

onMounted(load)
</script>

<template>
  <div class="log-page">
    <div class="page-head">
      <div>
        <h2>操作日志</h2>
        <p class="muted">自动记录平台管理员的关键操作、请求参数与执行结果，便于审计和问题追溯</p>
      </div>
      <el-button :loading="loading" @click="load">刷新</el-button>
    </div>

    <div class="filter-bar">
      <el-input
        v-model="keyword"
        placeholder="搜索操作人 / 动作 / 接口"
        clearable
        class="filter-input"
        @keyup.enter="search"
        @clear="search"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>

      <el-select v-model="moduleFilter" placeholder="全部模块" clearable class="filter-select" @change="search">
        <el-option v-for="item in moduleOptions" :key="item" :label="item" :value="item" />
      </el-select>

      <el-select v-model="resultFilter" placeholder="全部结果" clearable class="filter-select-sm" @change="search">
        <el-option label="成功" :value="1" />
        <el-option label="失败" :value="0" />
      </el-select>

      <el-date-picker
        v-model="dateRange"
        type="datetimerange"
        start-placeholder="开始时间"
        end-placeholder="结束时间"
        value-format="YYYY-MM-DD HH:mm:ss"
        range-separator="至"
        class="filter-range"
        @change="search"
      />

      <el-button type="primary" plain @click="search">查询</el-button>
      <el-button text @click="resetFilters">重置</el-button>
      <span class="filter-hint">共 {{ total }} 条</span>
    </div>

    <el-table v-loading="loading" :data="list" row-key="id" class="log-table">
      <el-table-column label="操作时间" width="112">
        <template #default="{ row }">
          <div class="time-main">{{ (row.createTime || '').slice(0, 10) }}</div>
          <div class="time-sub">{{ (row.createTime || '').slice(11) }}</div>
        </template>
      </el-table-column>

      <el-table-column label="操作人" width="160">
        <template #default="{ row }">
          <div class="operator-cell">
            <el-avatar :size="30" :src="row.operatorAvatar || undefined" class="operator-avatar">
              {{ operatorName(row).slice(0, 1) }}
            </el-avatar>
            <div class="operator-meta">
              <div class="operator-main">{{ operatorName(row) }}</div>
              <div class="operator-sub">{{ row.operatorName }}</div>
            </div>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="操作" min-width="200">
        <template #default="{ row }">
          <div class="action-line">
            <el-tag :type="moduleType[row.module] || 'info'" effect="plain" size="small" round>
              {{ row.module }}
            </el-tag>
            <span class="action-name">{{ row.action }}</span>
          </div>
          <div class="request-line">
            <el-tag :type="methodMeta[row.requestMethod]?.type || 'info'" effect="light" size="small">
              {{ row.requestMethod }}
            </el-tag>
            <span class="request-uri" :title="row.requestUri">{{ shortUri(row.requestUri) }}</span>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="结果" width="82" align="center">
        <template #default="{ row }">
          <el-tag :type="row.resultStatus === 1 ? 'success' : 'danger'" effect="light" size="small" round>
            {{ row.resultStatus === 1 ? '成功' : '失败' }}
          </el-tag>
          <div class="duration">{{ row.durationMs ?? 0 }} ms</div>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="54" align="center" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" class="detail-btn" @click="openDetail(row)">详情</el-button>
        </template>
      </el-table-column>

      <template #empty>
        <el-empty description="没有符合条件的操作日志" :image-size="96" />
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
      提示：日志记录管理员关键写操作与订单导出；请求参数已做敏感字段脱敏，日志只增不改。
    </div>

    <el-dialog v-model="detailVisible" title="操作日志详情" width="720px" destroy-on-close>
      <div v-if="current" class="detail">
        <div class="detail-hero">
          <div class="detail-title">{{ current.action }}</div>
          <div class="detail-tags">
            <el-tag :type="moduleType[current.module] || 'info'" effect="plain" round size="small">
              {{ current.module }}
            </el-tag>
            <el-tag
              :type="current.resultStatus === 1 ? 'success' : 'danger'"
              effect="light"
              round
              size="small"
            >
              {{ current.resultStatus === 1 ? '执行成功' : '执行失败' }}
            </el-tag>
          </div>
        </div>

        <div class="detail-grid">
          <div class="detail-item">
            <span class="detail-label">操作人</span>
            <span class="detail-operator">
              <el-avatar :size="26" :src="current.operatorAvatar || undefined" class="operator-avatar">
                {{ operatorName(current).slice(0, 1) }}
              </el-avatar>
              {{ operatorName(current) }}（{{ current.operatorName }}）
            </span>
          </div>
          <div class="detail-item">
            <span class="detail-label">操作时间</span>
            <span>{{ current.createTime }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">请求方法</span>
            <span>{{ current.requestMethod }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">耗时</span>
            <span>{{ current.durationMs ?? 0 }} ms</span>
          </div>
          <div class="detail-item wide">
            <span class="detail-label">请求地址</span>
            <span class="mono">{{ current.requestUri }}</span>
          </div>
          <div class="detail-item wide">
            <span class="detail-label">客户端 IP</span>
            <span class="mono">{{ displayIp(current.ip) }}</span>
          </div>
          <div class="detail-item wide">
            <span class="detail-label">结果说明</span>
            <span :class="{ 'fail-text': current.resultStatus !== 1 }">{{ current.resultMessage || '—' }}</span>
          </div>
        </div>

        <div class="params-block">
          <div class="params-head">请求参数</div>
          <pre class="params-pre">{{ prettyParams(current.requestParams) }}</pre>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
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
  gap: 10px;
  margin: 16px 0 14px;
  padding: 10px 14px;
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 12px;
}

.filter-input {
  width: 200px;
}

.filter-select {
  width: 118px;
}

.filter-select-sm {
  width: 106px;
}

.filter-range {
  width: 300px !important;
  flex: 0 0 300px;
}

.filter-hint {
  margin-left: auto;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.log-table {
  background: #fff;
  border-radius: 12px;
}

.time-main {
  font-size: 12.5px;
  font-weight: 500;
}

.time-sub {
  margin-top: 2px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.operator-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.operator-meta {
  min-width: 0;
}

.operator-avatar {
  background: var(--flower-primary-light);
  color: var(--flower-primary);
  font-weight: 600;
  flex-shrink: 0;
}

.detail-operator {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.operator-main {
  font-size: 12.5px;
  font-weight: 600;
}

.operator-sub {
  margin-top: 2px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.action-line {
  display: flex;
  align-items: center;
  gap: 7px;
  min-width: 0;
}

.action-name {
  font-size: 12.5px;
  font-weight: 500;
  white-space: nowrap;
}

.request-line {
  display: flex;
  align-items: center;
  gap: 6px;
  min-width: 0;
  margin-top: 4px;
}

.request-uri {
  font-family: ui-monospace, SFMono-Regular, Consolas, monospace;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.duration {
  margin-top: 4px;
  font-size: 11px;
  color: var(--flower-text-secondary);
}

.detail-btn {
  padding: 0 !important;
  font-size: 12px;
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

.detail-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 14px;
  border-radius: 10px;
  background: var(--flower-bg);
}

.detail-title {
  font-size: 16px;
  font-weight: 700;
}

.detail-tags {
  display: flex;
  gap: 6px;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px 18px;
  margin-top: 16px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 5px;
  font-size: 13px;
}

.detail-item.wide {
  grid-column: 1 / -1;
}

.detail-label {
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.mono {
  font-family: ui-monospace, SFMono-Regular, Consolas, monospace;
  font-size: 12px;
  word-break: break-all;
}

.fail-text {
  color: var(--flower-danger, #d94f72);
}

.params-block {
  margin-top: 16px;
}

.params-head {
  margin-bottom: 8px;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.params-pre {
  max-height: 240px;
  overflow: auto;
  margin: 0;
  padding: 12px;
  border-radius: 10px;
  background: #faf7f8;
  border: 1px solid var(--flower-border);
  font-size: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>
