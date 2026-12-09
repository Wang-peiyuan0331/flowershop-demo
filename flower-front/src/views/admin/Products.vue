<script setup>
import { onMounted, ref } from 'vue'
import { getCategoryTreeApi } from '@/api/catalog'
import { getAdminMerchantPageApi, getAdminProductPageApi } from '@/api/admin'

const keyword = ref('')
const merchantId = ref('')
const statusFilter = ref('')
const page = ref(1)
const size = 10
const total = ref(0)
const list = ref([])
const loading = ref(false)

const merchants = ref([])
const merchantMap = ref({})
const categoryMap = ref({})

const statusMeta = {
  0: { text: '已下架', type: 'info' },
  1: { text: '在售', type: 'success' }
}

function metaOf(row) {
  return statusMeta[row.status] || { text: row.status, type: 'info' }
}

function flattenCategories(nodes, map = {}) {
  for (const node of nodes || []) {
    map[node.id] = node.name
    if (node.children?.length) flattenCategories(node.children, map)
  }
  return map
}

function shopName(id) {
  return merchantMap.value[id] || (id ? `商家 ${id}` : '-')
}

function categoryName(id) {
  return categoryMap.value[id] || (id ? `分类 ${id}` : '-')
}

function shortTime(value) {
  return value ? String(value).slice(5, 16) : '-'
}

async function loadOptions() {
  try {
    const [merchantRes, categoryRes] = await Promise.all([
      getAdminMerchantPageApi({ page: 1, size: 200 }),
      getCategoryTreeApi()
    ])
    merchants.value = merchantRes.data?.records || []
    merchantMap.value = Object.fromEntries(merchants.value.map((m) => [m.id, m.shopName]))
    categoryMap.value = flattenCategories(categoryRes.data || [])
  } catch {
    merchants.value = []
  }
}

async function load() {
  loading.value = true
  try {
    const res = await getAdminProductPageApi({
      page: page.value,
      size,
      merchantId: merchantId.value === '' ? undefined : merchantId.value,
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

function search() {
  page.value = 1
  load()
}

function resetFilters() {
  keyword.value = ''
  merchantId.value = ''
  statusFilter.value = ''
  page.value = 1
  load()
}

function changePage(value) {
  page.value = value
  load()
}

onMounted(async () => {
  await loadOptions()
  await load()
})
</script>

<template>
  <div class="admin-products">
    <div class="page-head">
      <div>
        <h2>全平台商品</h2>
        <p class="muted">只读视图：按店铺、关键词、上下架状态检索全平台商品</p>
      </div>
      <el-button :loading="loading" @click="load">刷新</el-button>
    </div>

    <div class="filter-bar">
      <el-input
        v-model="keyword"
        placeholder="搜索商品名称"
        clearable
        class="filter-input"
        @keyup.enter="search"
        @clear="search"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="merchantId" placeholder="全部店铺" clearable class="filter-select" @change="search">
        <el-option v-for="m in merchants" :key="m.id" :label="m.shopName" :value="m.id" />
      </el-select>
      <el-select v-model="statusFilter" placeholder="全部状态" clearable class="filter-select-sm" @change="search">
        <el-option label="在售" :value="1" />
        <el-option label="已下架" :value="0" />
      </el-select>
      <el-button type="primary" plain @click="search">查询</el-button>
      <el-button text @click="resetFilters">重置</el-button>
      <span class="filter-hint">共 {{ total }} 件</span>
    </div>

    <el-table v-loading="loading" :data="list" row-key="id" class="product-table">
      <el-table-column label="商品" min-width="240">
        <template #default="{ row }">
          <div class="product-cell">
            <el-image
              :src="row.mainImage"
              fit="cover"
              class="product-thumb"
              :preview-src-list="row.mainImage ? [row.mainImage] : []"
              preview-teleported
            />
            <div class="product-main">
              <div class="product-name">{{ row.name }}</div>
              <div class="product-sub">分类：{{ categoryName(row.categoryId) }} · ID {{ row.id }}</div>
              <div class="product-sub">创建 {{ shortTime(row.createTime) }}</div>
            </div>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="店铺" min-width="110">
        <template #default="{ row }">
          <span class="shop-name">{{ shopName(row.merchantId) }}</span>
        </template>
      </el-table-column>

      <el-table-column label="状态" width="88" align="center">
        <template #default="{ row }">
          <el-tag :type="metaOf(row).type" effect="light" round size="small">{{ metaOf(row).text }}</el-tag>
        </template>
      </el-table-column>

      <template #empty>
        <el-empty description="没有符合条件的商品" :image-size="96" />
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

    <div class="foot-note">提示：平台不直接编辑商家商品，排查问题时请让对应商家在商家后台处理。</div>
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
  width: 150px;
}

.filter-select-sm {
  width: 112px;
}

.filter-hint {
  margin-left: auto;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.product-table {
  background: #fff;
  border-radius: 12px;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.product-thumb {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  flex-shrink: 0;
}

.product-main {
  min-width: 0;
}

.product-name {
  font-size: 13px;
  font-weight: 600;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.product-sub {
  margin-top: 3px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.shop-name {
  font-size: 12.5px;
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
