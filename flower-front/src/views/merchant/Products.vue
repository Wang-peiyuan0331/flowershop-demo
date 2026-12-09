<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCategoryTreeApi } from '@/api/catalog'
import {
  changeMerchantProductStatusApi,
  createMerchantProductApi,
  deleteMerchantProductApi,
  exportMerchantProductsApi,
  getMerchantProductDetailApi,
  getMerchantProductPageApi,
  updateMerchantProductApi,
  uploadImageApi
} from '@/api/merchant'
import { saveBlobResponse } from '@/utils/download'

const route = useRoute()
const router = useRouter()

const keyword = ref(route.query.keyword || '')
const statusFilter = ref(route.query.status != null && route.query.status !== '' ? Number(route.query.status) : '')
const page = ref(Number(route.query.page || 1))
const size = 10

const list = ref([])
const total = ref(0)
const loading = ref(false)
const exporting = ref(false)
const details = reactive({})
const expandedIds = ref(new Set())
const statusLoadingId = ref(null)

const categoryTree = ref([])
const categoryMap = ref({})

const statusMeta = {
  0: { text: '已下架', type: 'info' },
  1: { text: '在售', type: 'success' }
}

function shortTime(value) {
  if (!value) return ''
  return String(value).slice(5, 16)
}

function metaOf(row) {
  return statusMeta[row.status] || { text: row.status, type: 'info' }
}

function flattenCategories(nodes, map = {}) {
  for (const node of nodes) {
    map[node.id] = node.name
    if (node.children?.length) flattenCategories(node.children, map)
  }
  return map
}

function categoryName(id) {
  return categoryMap.value[id] || `分类 ${id}`
}

async function loadCategories() {
  try {
    const res = await getCategoryTreeApi()
    categoryTree.value = res.data || []
    categoryMap.value = flattenCategories(categoryTree.value)
  } catch {
    categoryTree.value = []
  }
}

async function load() {
  loading.value = true
  try {
    const res = await getMerchantProductPageApi({
      page: page.value,
      size,
      keyword: keyword.value || undefined,
      status: statusFilter.value === '' ? undefined : statusFilter.value
    })
    list.value = res.data?.records || []
    total.value = Number(res.data?.total || 0)
    list.value.forEach((row) => {
      if (expandedIds.value.has(row.id)) {
        delete details[row.id]
        loadDetail(row)
      }
    })
  } catch {
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function search() {
  const current = router.currentRoute.value.query
  const nextStatus = statusFilter.value === '' ? '' : String(statusFilter.value)
  const same =
    (current.keyword || '') === keyword.value &&
    String(current.status ?? '') === nextStatus &&
    current.page === undefined
  router.replace({
    path: '/merchant/products',
    query: {
      ...(keyword.value ? { keyword: keyword.value } : {}),
      ...(statusFilter.value === '' ? {} : { status: statusFilter.value })
    }
  })
  if (same) load()
}

function resetFilters() {
  const current = router.currentRoute.value.query
  const wasEmpty = !current.keyword && !current.status && !current.page
  keyword.value = ''
  statusFilter.value = ''
  router.replace({ path: '/merchant/products' })
  if (wasEmpty) load()
}

function changePage(value) {
  page.value = value
  expandedIds.value = new Set()
  router.replace({
    path: '/merchant/products',
    query: {
      page: value,
      ...(keyword.value ? { keyword: keyword.value } : {}),
      ...(statusFilter.value === '' ? {} : { status: statusFilter.value })
    }
  })
}

async function loadDetail(row) {
  if (details[row.id]?.data || details[row.id]?.loading) return
  details[row.id] = { loading: true, data: null }
  try {
    const res = await getMerchantProductDetailApi(row.id)
    details[row.id] = { loading: false, data: res.data }
  } catch {
    details[row.id] = { loading: false, data: null }
  }
}

function onExpand(row, expandedRows) {
  expandedIds.value = new Set(expandedRows.map((item) => item.id))
  if (expandedRows.includes(row)) loadDetail(row)
}

async function exportExcel() {
  exporting.value = true
  try {
    const response = await exportMerchantProductsApi({
      keyword: keyword.value || undefined,
      status: statusFilter.value === '' ? undefined : statusFilter.value
    })
    saveBlobResponse(response, '本店商品.xlsx')
    ElMessage.success('导出成功，已开始下载')
  } catch {
    // 提示由请求拦截器处理
  } finally {
    exporting.value = false
  }
}

async function toggleStatus(row) {
  const target = row.status === 1 ? 0 : 1
  const action = target === 1 ? '上架' : '下架'
  const confirmed = await ElMessageBox.confirm(
    `确定要${action}「${row.name}」吗？${target === 0 ? '下架后顾客将无法在商城看到该商品。' : '上架后商品会立即出现在商城。'}`,
    `${action}商品`,
    { confirmButtonText: `确认${action}`, cancelButtonText: '取消', type: 'warning' }
  ).catch(() => false)
  if (!confirmed) return
  statusLoadingId.value = row.id
  try {
    const res = await changeMerchantProductStatusApi(row.id, target)
    ElMessage.success(res.msg || `商品已${action}`)
    delete details[row.id]
    await load()
  } finally {
    statusLoadingId.value = null
  }
}

async function removeProduct(row) {
  const confirmed = await ElMessageBox.confirm(
    `删除「${row.name}」会一并删除它的全部规格，且无法恢复，确定继续吗？`,
    '删除商品',
    { confirmButtonText: '确认删除', cancelButtonText: '保留', type: 'warning' }
  ).catch(() => false)
  if (!confirmed) return
  try {
    const res = await deleteMerchantProductApi(row.id)
    ElMessage.success(res.msg || '商品已删除')
    delete details[row.id]
    await load()
  } catch {
    // 提示由请求拦截器处理
  }
}

// ============ 新增 / 编辑弹窗 ============

const dialogVisible = ref(false)
const dialogMode = ref('create')
const saving = ref(false)
const formRef = ref(null)
const uploadingMain = ref(false)

const form = reactive({
  id: null,
  categoryPath: [],
  name: '',
  mainImage: '',
  images: [],
  description: '',
  status: 1,
  skus: []
})

const rules = {
  categoryPath: [{ required: true, type: 'array', min: 1, message: '请选择商品分类', trigger: 'change' }],
  name: [
    { required: true, message: '请输入商品名称', trigger: 'blur' },
    { max: 100, message: '商品名称不能超过 100 字', trigger: 'blur' }
  ],
  mainImage: [{ required: true, message: '请上传商品主图', trigger: 'change' }]
}

const dialogTitle = computed(() => (dialogMode.value === 'create' ? '新增商品' : '编辑商品'))

function resetForm() {
  form.id = null
  form.categoryPath = []
  form.name = ''
  form.mainImage = ''
  form.images = []
  form.description = ''
  form.status = 1
  form.skus = [{ specName: '', price: 99, stock: 20 }]
}

function findCategoryPath(nodes, id, trail = []) {
  for (const node of nodes) {
    const path = [...trail, node.id]
    if (node.id === id) return path
    if (node.children?.length) {
      const found = findCategoryPath(node.children, id, path)
      if (found) return found
    }
  }
  return null
}

function openCreate() {
  dialogMode.value = 'create'
  resetForm()
  dialogVisible.value = true
}

async function openEdit(row) {
  dialogMode.value = 'edit'
  resetForm()
  dialogVisible.value = true
  try {
    const res = await getMerchantProductDetailApi(row.id)
    const data = res.data
    form.id = data.id
    form.categoryPath = findCategoryPath(categoryTree.value, data.categoryId) || [data.categoryId]
    form.name = data.name
    form.mainImage = data.mainImage
    form.images = [...(data.images || [])]
    form.description = data.description || ''
    form.status = data.status
    form.skus = (data.skus || []).map((sku) => ({
      id: sku.id,
      specName: sku.specName,
      price: Number(sku.price),
      stock: sku.stock,
      image: sku.image || ''
    }))
    if (!form.skus.length) form.skus = [{ specName: '', price: 99, stock: 20 }]
  } catch {
    dialogVisible.value = false
  }
}

function addSku() {
  form.skus.push({ specName: '', price: 99, stock: 20 })
}

function removeSku(index) {
  if (form.skus.length === 1) {
    ElMessage.warning('至少保留一个规格')
    return
  }
  form.skus.splice(index, 1)
}

async function handleMainUpload({ file }) {
  uploadingMain.value = true
  try {
    const res = await uploadImageApi(file)
    form.mainImage = res.data.url
    ElMessage.success('主图上传成功')
  } finally {
    uploadingMain.value = false
  }
}

async function handleDetailUpload({ file }) {
  try {
    const res = await uploadImageApi(file)
    form.images.push(res.data.url)
  } catch {
    // 提示由请求拦截器处理
  }
}

function removeDetailImage(index) {
  form.images.splice(index, 1)
}

function validateSkus() {
  for (let i = 0; i < form.skus.length; i++) {
    const sku = form.skus[i]
    if (!sku.specName || !sku.specName.trim()) {
      ElMessage.warning(`第 ${i + 1} 个规格：名称不能为空`)
      return false
    }
    if (!(Number(sku.price) > 0)) {
      ElMessage.warning(`第 ${i + 1} 个规格：价格必须大于 0`)
      return false
    }
    if (sku.stock == null || Number(sku.stock) < 0) {
      ElMessage.warning(`第 ${i + 1} 个规格：库存不能为负数`)
      return false
    }
  }
  return true
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  if (!validateSkus()) return

  const payload = {
    categoryId: form.categoryPath[form.categoryPath.length - 1],
    name: form.name.trim(),
    mainImage: form.mainImage,
    images: form.images.join(','),
    description: form.description,
    status: form.status,
    skus: form.skus.map((sku) => ({
      ...(sku.id ? { id: sku.id } : {}),
      specName: sku.specName.trim(),
      price: Number(sku.price),
      stock: Number(sku.stock),
      image: sku.image || null
    }))
  }
  if (dialogMode.value === 'edit') payload.id = form.id

  saving.value = true
  try {
    const res = dialogMode.value === 'create'
      ? await createMerchantProductApi(payload)
      : await updateMerchantProductApi(payload)
    ElMessage.success(res.msg || '保存成功')
    dialogVisible.value = false
    if (res.data?.id) delete details[res.data.id]
    await load()
  } catch {
    // 提示由请求拦截器处理
  } finally {
    saving.value = false
  }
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

onMounted(() => {
  loadCategories()
  load()
})
</script>

<template>
  <div class="merchant-products">
    <div class="page-head">
      <div>
        <h2>商品管理</h2>
        <p class="muted">维护本店鲜花商品（SPU + 多个规格 SKU），支持上下架与商品清单导出</p>
      </div>
      <div class="head-actions">
        <el-button :loading="loading" @click="load">刷新</el-button>
        <el-button :loading="exporting" plain @click="exportExcel">导出 Excel</el-button>
        <el-button type="primary" @click="openCreate">新增商品</el-button>
      </div>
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
      <el-select v-model="statusFilter" placeholder="全部状态" class="filter-select" @change="search">
        <el-option label="全部状态" value="" />
        <el-option label="在售" :value="1" />
        <el-option label="已下架" :value="0" />
      </el-select>
      <el-button type="primary" plain @click="search">查询</el-button>
      <el-button text @click="resetFilters">重置</el-button>
      <span class="filter-hint">共 {{ total }} 件商品</span>
    </div>

    <el-table
      v-loading="loading"
      :data="list"
      row-key="id"
      class="product-table"
      @expand-change="onExpand"
    >
      <el-table-column type="expand">
        <template #default="{ row }">
          <div class="expand-body">
            <div v-if="details[row.id]?.loading" class="expand-loading">
              <el-icon class="is-loading"><Loading /></el-icon>
              正在加载规格…
            </div>
            <template v-else-if="details[row.id]?.data">
              <div class="sku-block">
                <div class="block-title">规格与价格（{{ details[row.id].data.skus?.length || 0 }} 个）</div>
                <div class="sku-row sku-head">
                  <span>规格名称</span>
                  <span>价格</span>
                  <span>库存</span>
                </div>
                <div v-for="sku in details[row.id].data.skus" :key="sku.id" class="sku-row">
                  <span>{{ sku.specName }}</span>
                  <span class="price">¥{{ Number(sku.price).toFixed(2) }}</span>
                  <span :class="{ 'stock-low': sku.stock < 10 }">{{ sku.stock }}</span>
                </div>
              </div>
              <div class="desc-block">
                <div class="block-title">商品描述</div>
                <p class="desc-text">{{ details[row.id].data.description || '暂无描述' }}</p>
                <div class="desc-meta">
                  创建时间：{{ details[row.id].data.createTime }} · 分类：{{ details[row.id].data.categoryName || categoryName(row.categoryId) }}
                </div>
              </div>
            </template>
            <el-empty v-else description="规格加载失败，可点击刷新后重试" :image-size="60" />
          </div>
        </template>
      </el-table-column>

      <el-table-column label="商品" min-width="220">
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
              <div class="product-sub">更新 {{ shortTime(row.updateTime) }}</div>
            </div>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="状态" width="88" align="center">
        <template #default="{ row }">
          <el-tag :type="metaOf(row).type" effect="light" round size="small">{{ metaOf(row).text }}</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="164" align="center">
        <template #default="{ row }">
          <div class="row-actions">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button
              link
              :type="row.status === 1 ? 'warning' : 'success'"
              :loading="statusLoadingId === row.id"
              @click="toggleStatus(row)"
            >
              {{ row.status === 1 ? '下架' : '上架' }}
            </el-button>
            <el-button link type="danger" @click="removeProduct(row)">删除</el-button>
          </div>
        </template>
      </el-table-column>

      <template #empty>
        <el-empty
          :description="keyword || statusFilter !== '' ? '没有符合条件的商品' : '本店还没有商品，先新增一件吧'"
          :image-size="96"
        >
          <el-button type="primary" plain @click="openCreate">新增商品</el-button>
        </el-empty>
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
      提示：商品必须至少保留一个规格；下架商品仍保留数据，重新上架即可恢复销售。
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="760px"
      top="6vh"
      destroy-on-close
      class="product-dialog"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px" class="product-form">
        <el-form-item label="商品分类" prop="categoryPath">
          <el-cascader
            v-model="form.categoryPath"
            :options="categoryTree"
            :props="{ value: 'id', label: 'name', children: 'children', emitPath: true }"
            placeholder="选择末级分类"
            clearable
            class="full"
          />
        </el-form-item>

        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" maxlength="100" show-word-limit placeholder="例如：红玫瑰 11 支 · 挚爱花束" />
        </el-form-item>

        <el-form-item label="商品主图" prop="mainImage">
          <div class="upload-row">
            <el-upload
              :show-file-list="false"
              :http-request="handleMainUpload"
              accept="image/*"
            >
              <div v-if="form.mainImage" class="main-image-box">
                <img :src="form.mainImage" alt="主图" />
                <span class="re-upload">点击更换</span>
              </div>
              <div v-else class="main-image-box empty" v-loading="uploadingMain">
                <el-icon><Plus /></el-icon>
                <span>上传主图</span>
              </div>
            </el-upload>
            <span class="upload-tip">建议 1:1 正方形，JPG/PNG，单张不超过 5MB</span>
          </div>
        </el-form-item>

        <el-form-item label="详情图">
          <div class="detail-images">
            <div v-for="(img, index) in form.images" :key="img + index" class="detail-thumb">
              <img :src="img" alt="详情图" />
              <button type="button" class="thumb-remove" @click="removeDetailImage(index)">×</button>
            </div>
            <el-upload
              :show-file-list="false"
              :http-request="handleDetailUpload"
              accept="image/*"
              multiple
            >
              <div class="detail-thumb add"><el-icon><Plus /></el-icon></div>
            </el-upload>
          </div>
        </el-form-item>

        <el-form-item label="商品描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            maxlength="500"
            show-word-limit
            placeholder="花材、包装、赠送场景等说明"
          />
        </el-form-item>

        <el-form-item label="上架状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">立即上架</el-radio>
            <el-radio :value="0">暂存下架</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="商品规格">
          <div class="sku-editor">
            <div v-for="(sku, index) in form.skus" :key="sku.id || index" class="sku-edit-row">
              <el-input v-model="sku.specName" placeholder="规格名称，如 11 支 · 标准花束" class="sku-name" />
              <el-input-number
                v-model="sku.price"
                :min="0.01"
                :precision="2"
                :step="10"
                controls-position="right"
                class="sku-price"
              />
              <el-input-number
                v-model="sku.stock"
                :min="0"
                :precision="0"
                controls-position="right"
                class="sku-stock"
              />
              <el-button link type="danger" @click="removeSku(index)">删除</el-button>
            </div>
            <div class="sku-editor-foot">
              <el-button plain size="small" @click="addSku">+ 添加规格</el-button>
              <span class="sku-tip">价格单位：元；库存为该规格可售数量</span>
            </div>
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存</el-button>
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

.head-actions {
  display: flex;
  gap: 8px;
}

.filter-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 18px 0 14px;
  padding: 10px 14px;
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 12px;
}

.filter-input {
  width: 240px;
}

.filter-select {
  width: 130px;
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
  width: 52px;
  height: 52px;
  border-radius: 8px;
  flex-shrink: 0;
}

.product-main {
  min-width: 0;
}

.product-name {
  font-size: 13.5px;
  font-weight: 600;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.product-sub {
  margin-top: 4px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.time-text {
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.row-actions {
  display: flex;
  justify-content: center;
}

.expand-body {
  padding: 6px 16px 16px;
  background: var(--flower-bg);
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(0, 1fr);
  gap: 16px;
}

.expand-loading {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 12px;
  font-size: 12px;
  color: var(--flower-text-secondary);
  grid-column: span 2;
}

.expand-body > .el-empty {
  grid-column: span 2;
}

.sku-block,
.desc-block {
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

.sku-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 100px 80px;
  align-items: center;
  padding: 7px 0;
  font-size: 12.5px;
  border-bottom: 1px dashed var(--flower-border);
}

.sku-head {
  color: var(--flower-text-secondary);
  font-size: 11.5px;
  border-bottom: 1px solid var(--flower-border);
}

.sku-row:last-child {
  border-bottom: none;
}

.price {
  font-weight: 600;
  color: var(--flower-primary);
}

.stock-low {
  color: #d9822b;
}

.desc-block {
  display: flex;
  flex-direction: column;
}

.desc-text {
  margin: 10px 0 0;
  font-size: 12.5px;
  line-height: 1.8;
  color: var(--flower-text-secondary);
  flex: 1;
}

.desc-meta {
  margin-top: 10px;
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

.product-form {
  padding-right: 12px;
}

.full {
  width: 100%;
}

.upload-row {
  display: flex;
  align-items: flex-end;
  gap: 14px;
}

.main-image-box {
  position: relative;
  width: 120px;
  height: 120px;
  border-radius: 10px;
  overflow: hidden;
  border: 1px solid var(--flower-border);
  cursor: pointer;
  display: grid;
  place-items: center;
  background: var(--flower-bg);
}

.main-image-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.main-image-box.empty {
  color: var(--flower-text-secondary);
  font-size: 12px;
  gap: 4px;
  grid-auto-flow: row;
  text-align: center;
}

.re-upload {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 4px 0;
  font-size: 11px;
  text-align: center;
  color: #fff;
  background: rgba(0, 0, 0, 0.45);
}

.upload-tip {
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.detail-images {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.detail-thumb {
  position: relative;
  width: 72px;
  height: 72px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid var(--flower-border);
}

.detail-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detail-thumb.add {
  display: grid;
  place-items: center;
  color: var(--flower-text-secondary);
  background: var(--flower-bg);
  cursor: pointer;
}

.thumb-remove {
  position: absolute;
  top: 2px;
  right: 2px;
  width: 18px;
  height: 18px;
  border: none;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.45);
  color: #fff;
  font-size: 12px;
  line-height: 1;
  cursor: pointer;
}

.sku-editor {
  width: 100%;
  background: var(--flower-bg);
  border-radius: 10px;
  padding: 10px 12px;
}

.sku-edit-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 0;
}

.sku-name {
  flex: 1;
}

.sku-price {
  width: 140px;
}

.sku-stock {
  width: 120px;
}

.sku-editor-foot {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-top: 6px;
}

.sku-tip {
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

@media (max-width: 1100px) {
  .filter-bar {
    flex-wrap: wrap;
  }

  .filter-hint {
    margin-left: 0;
  }

  .expand-body {
    grid-template-columns: 1fr;
  }
}
</style>
