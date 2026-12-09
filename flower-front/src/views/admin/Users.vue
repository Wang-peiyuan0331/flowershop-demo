<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { changeAdminUserStatusApi, getAdminUserPageApi } from '@/api/admin'

const route = useRoute()
const router = useRouter()

const roleMeta = {
  CUSTOMER: { text: '顾客', type: 'success' },
  MERCHANT: { text: '商家', type: 'warning' },
  ADMIN: { text: '管理员', type: 'danger' }
}

const keyword = ref(route.query.keyword || '')
const roleFilter = ref(route.query.role || '')
const statusFilter = ref(route.query.status != null && route.query.status !== '' ? Number(route.query.status) : '')
const page = ref(Number(route.query.page || 1))
const size = 10
const list = ref([])
const total = ref(0)
const loading = ref(false)
const statusLoadingId = ref(null)

function metaOf(row) {
  return roleMeta[row.role] || { text: row.role, type: 'info' }
}

function displayName(row) {
  return row.nickname || row.username
}

async function load() {
  loading.value = true
  try {
    const res = await getAdminUserPageApi({
      page: page.value,
      size,
      keyword: keyword.value || undefined,
      role: roleFilter.value || undefined,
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
    ...(roleFilter.value ? { role: roleFilter.value } : {}),
    ...(statusFilter.value === '' ? {} : { status: statusFilter.value }),
    ...overrides
  }
}

function search() {
  page.value = 1
  const current = route.query
  const same =
    (current.keyword || '') === keyword.value &&
    (current.role || '') === roleFilter.value &&
    String(current.status ?? '') === (statusFilter.value === '' ? '' : String(statusFilter.value)) &&
    !current.page
  router.replace({ path: '/admin/users', query: queryOf() })
  if (same) load()
}

function resetFilters() {
  keyword.value = ''
  roleFilter.value = ''
  statusFilter.value = ''
  page.value = 1
  router.replace({ path: '/admin/users' })
}

function changePage(value) {
  page.value = value
  router.replace({ path: '/admin/users', query: queryOf({ page: value }) })
}

async function toggleStatus(row) {
  const target = row.status === 1 ? 0 : 1
  const action = target === 1 ? '启用' : '禁用'
  const confirmed = await ElMessageBox.confirm(
    `确定要${action}账号「${displayName(row)}」吗？${target === 0 ? '禁用后该账号将无法登录。' : ''}`,
    `${action}账号`,
    { confirmButtonText: `确认${action}`, cancelButtonText: '取消', type: 'warning' }
  ).catch(() => false)
  if (!confirmed) return
  statusLoadingId.value = row.id
  try {
    const res = await changeAdminUserStatusApi(row.id, target)
    ElMessage.success(res.msg || `账号已${action}`)
    await load()
  } catch {
    // 提示由请求拦截器处理
  } finally {
    statusLoadingId.value = null
  }
}

watch(
  () => route.query,
  () => {
    keyword.value = route.query.keyword || ''
    roleFilter.value = route.query.role || ''
    statusFilter.value = route.query.status != null && route.query.status !== '' ? Number(route.query.status) : ''
    page.value = Number(route.query.page || 1)
    load()
  }
)

onMounted(load)
</script>

<template>
  <div class="admin-users">
    <div class="page-head">
      <div>
        <h2>用户管理</h2>
        <p class="muted">查看全平台顾客、商家与管理员账号；禁用后账号无法登录，管理员账号不可禁用</p>
      </div>
      <el-button :loading="loading" @click="load">刷新</el-button>
    </div>

    <div class="filter-bar">
      <el-input
        v-model="keyword"
        placeholder="搜索用户名 / 昵称"
        clearable
        class="filter-input"
        @keyup.enter="search"
        @clear="search"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="roleFilter" placeholder="全部角色" clearable class="filter-select" @change="search">
        <el-option label="顾客" value="CUSTOMER" />
        <el-option label="商家" value="MERCHANT" />
        <el-option label="管理员" value="ADMIN" />
      </el-select>
      <el-select v-model="statusFilter" placeholder="全部状态" clearable class="filter-select-sm" @change="search">
        <el-option label="正常" :value="1" />
        <el-option label="已禁用" :value="0" />
      </el-select>
      <el-button type="primary" plain @click="search">查询</el-button>
      <el-button text @click="resetFilters">重置</el-button>
      <span class="filter-hint">共 {{ total }} 人</span>
    </div>

    <el-table v-loading="loading" :data="list" row-key="id" class="user-table">
      <el-table-column label="用户" min-width="190">
        <template #default="{ row }">
          <div class="user-cell">
            <el-avatar :size="38" :src="row.avatar || undefined" class="user-avatar">
              {{ displayName(row).slice(0, 1) }}
            </el-avatar>
            <div class="user-main">
              <div class="user-name">{{ displayName(row) }}</div>
              <div class="user-sub">{{ row.username }} · {{ row.phone || '未留手机号' }}</div>
            </div>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="角色" width="92" align="center">
        <template #default="{ row }">
          <el-tag :type="metaOf(row).type" effect="light" round size="small">{{ metaOf(row).text }}</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="状态" width="84" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="plain" round size="small">
            {{ row.status === 1 ? '正常' : '已禁用' }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="96" align="center">
        <template #default="{ row }">
          <el-tooltip v-if="row.role === 'ADMIN'" content="管理员账号不可禁用" placement="top">
            <el-button link type="info" disabled>不可操作</el-button>
          </el-tooltip>
          <el-button
            v-else
            link
            :type="row.status === 1 ? 'warning' : 'success'"
            :loading="statusLoadingId === row.id"
            @click="toggleStatus(row)"
          >
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>

      <template #empty>
        <el-empty description="没有符合条件的账号" :image-size="96" />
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

    <div class="foot-note">提示：禁用只改状态，不删除历史订单与评价数据；管理员账号不可禁用。</div>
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
  width: 210px;
}

.filter-select {
  width: 124px;
}

.filter-select-sm {
  width: 112px;
}

.filter-hint {
  margin-left: auto;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.user-table {
  background: #fff;
  border-radius: 12px;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-avatar {
  flex-shrink: 0;
  background: var(--flower-primary-light);
  color: var(--flower-primary);
}

.user-main {
  min-width: 0;
}

.user-name {
  font-size: 13px;
  font-weight: 600;
}

.user-sub {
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
