<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { changeAdminMerchantStatusApi, getAdminMerchantPageApi } from '@/api/admin'

const route = useRoute()
const router = useRouter()

const keyword = ref(route.query.keyword || '')
const statusFilter = ref(route.query.status != null && route.query.status !== '' ? Number(route.query.status) : '')
const page = ref(Number(route.query.page || 1))
const size = 10
const list = ref([])
const total = ref(0)
const loading = ref(false)
const statusLoadingId = ref(null)

async function load() {
  loading.value = true
  try {
    const res = await getAdminMerchantPageApi({
      page: page.value,
      size,
      keyword: keyword.value || undefined,
      status: statusFilter.value === '' ? undefined : statusFilter.value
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
    ...(statusFilter.value === '' ? {} : { status: statusFilter.value }),
    ...overrides
  }
}

function search() {
  page.value = 1
  const current = route.query
  const same =
    (current.keyword || '') === keyword.value &&
    String(current.status ?? '') === (statusFilter.value === '' ? '' : String(statusFilter.value)) &&
    !current.page
  router.replace({ path: '/admin/merchants', query: queryOf() })
  if (same) load()
}

function resetFilters() {
  keyword.value = ''
  statusFilter.value = ''
  page.value = 1
  router.replace({ path: '/admin/merchants' })
}

function changePage(value) {
  page.value = value
  router.replace({ path: '/admin/merchants', query: queryOf({ page: value }) })
}

async function toggleStatus(row) {
  const target = row.status === 1 ? 0 : 1
  const action = target === 1 ? '启用' : '停用'
  const confirmed = await ElMessageBox.confirm(
    `确定要${action}店铺「${row.shopName}」吗？${target === 0 ? '停用后该商家账号无法登录，已上架商品仍会展示。' : '启用后商家可正常登录后台。'}`,
    `${action}店铺`,
    { confirmButtonText: `确认${action}`, cancelButtonText: '取消', type: 'warning' }
  ).catch(() => false)
  if (!confirmed) return
  statusLoadingId.value = row.id
  try {
    const res = await changeAdminMerchantStatusApi(row.id, target)
    ElMessage.success(res.msg || `店铺已${action}`)
    await load()
  } catch {
    // 提示由请求拦截器处理
  } finally {
    statusLoadingId.value = null
  }
}

function shortTime(value) {
  return value ? String(value).slice(0, 10) : '-'
}

watch(
  () => route.query,
  () => {
    keyword.value = route.query.keyword || ''
    statusFilter.value = route.query.status != null && route.query.status !== '' ? Number(route.query.status) : ''
    page.value = Number(route.query.page || 1)
    load()
  }
)

onMounted(load)
</script>

<template>
  <div class="admin-merchants">
    <div class="page-head">
      <div>
        <h2>商家管理</h2>
        <p class="muted">查看入驻店铺与对应账号；停用店铺后商家不能登录，重新启用即可恢复</p>
      </div>
      <el-button :loading="loading" @click="load">刷新</el-button>
    </div>

    <div class="filter-bar">
      <el-input
        v-model="keyword"
        placeholder="搜索店铺名 / 账号 / 电话"
        clearable
        class="filter-input"
        @keyup.enter="search"
        @clear="search"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="statusFilter" placeholder="全部状态" clearable class="filter-select-sm" @change="search">
        <el-option label="营业中" :value="1" />
        <el-option label="已停用" :value="0" />
      </el-select>
      <el-button type="primary" plain @click="search">查询</el-button>
      <el-button text @click="resetFilters">重置</el-button>
      <span class="filter-hint">共 {{ total }} 家</span>
    </div>

    <el-table v-loading="loading" :data="list" row-key="id" class="merchant-table">
      <el-table-column label="店铺" min-width="188">
        <template #default="{ row }">
          <div class="shop-cell">
            <el-avatar :size="38" :src="row.shopLogo || undefined" class="shop-logo">
              {{ row.shopName.slice(0, 1) }}
            </el-avatar>
            <div class="shop-main">
              <div class="shop-name">{{ row.shopName }}</div>
              <div class="shop-sub">ID {{ row.id }} · {{ shortTime(row.createTime) }} 入驻</div>
            </div>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="账号 / 电话" min-width="126">
        <template #default="{ row }">
          <div class="account">{{ row.username }}</div>
          <div class="phone">{{ row.phone || '未留电话' }}</div>
        </template>
      </el-table-column>

      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="plain" round size="small">
            {{ row.status === 1 ? '营业中' : '已停用' }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="92" align="center">
        <template #default="{ row }">
          <el-button
            link
            :type="row.status === 1 ? 'warning' : 'success'"
            :loading="statusLoadingId === row.id"
            @click="toggleStatus(row)"
          >
            {{ row.status === 1 ? '停用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>

      <template #empty>
        <el-empty description="没有符合条件的店铺" :image-size="96" />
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

    <div class="foot-note">提示：停用店铺不会下架商品；若需停止售卖，请让商家在商家后台把商品下架。</div>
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
  width: 240px;
}

.filter-select-sm {
  width: 118px;
}

.filter-hint {
  margin-left: auto;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.merchant-table {
  background: #fff;
  border-radius: 12px;
}

.shop-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.shop-logo {
  flex-shrink: 0;
  background: var(--flower-primary-light);
  color: var(--flower-primary);
}

.shop-main {
  min-width: 0;
}

.shop-name {
  font-size: 13px;
  font-weight: 600;
}

.shop-sub {
  margin-top: 3px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.account {
  font-size: 12.5px;
}

.phone {
  margin-top: 3px;
  font-size: 11.5px;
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
</style>
