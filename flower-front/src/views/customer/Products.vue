<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowDown, ArrowRight, Search } from '@element-plus/icons-vue'
import { getCategoryTreeApi, getProductListApi } from '@/api/catalog'

const route = useRoute()
const router = useRouter()

/** ---------- 分类树 ---------- */
const categories = ref([])
const categoryLoading = ref(false)
/** 展开的父分类 id 集合 */
const expandedParents = reactive(new Set())

function sortTree(nodes) {
  return [...nodes]
    .sort((a, b) => (a.sort ?? 0) - (b.sort ?? 0) || a.id - b.id)
    .map((node) => ({ ...node, children: sortTree(node.children || []) }))
}

async function loadCategories() {
  categoryLoading.value = true
  try {
    const res = await getCategoryTreeApi()
    categories.value = sortTree(res.data || [])
    // 进入页面时如果已选中某个子分类，把它所属的父分类也展开
    const selected = categoryId.value
    if (selected) {
      categories.value.forEach((parent) => {
        if ((parent.children || []).some((child) => child.id === selected)) {
          expandedParents.add(parent.id)
        }
      })
    }
  } catch {
    categories.value = []
  } finally {
    categoryLoading.value = false
  }
}

/** ---------- 查询条件（全部来自 route.query，刷新/后退都能还原） ---------- */
const keywordInput = ref(route.query.keyword || '')

const categoryId = computed(() => (route.query.categoryId ? Number(route.query.categoryId) : null))
const keyword = computed(() => route.query.keyword || '')
const minPrice = computed(() => (route.query.minPrice ? Number(route.query.minPrice) : null))
const maxPrice = computed(() => (route.query.maxPrice ? Number(route.query.maxPrice) : null))
const sort = computed(() => route.query.sort || '')
const page = computed(() => Number(route.query.page || 1))
const size = 12

const priceRange = reactive({
  min: route.query.minPrice ? Number(route.query.minPrice) : undefined,
  max: route.query.maxPrice ? Number(route.query.maxPrice) : undefined
})

/** 当前选中的分类名（面包屑/结果标题用） */
const selectedCategoryName = computed(() => {
  if (!categoryId.value) return ''
  for (const parent of categories.value) {
    if (parent.id === categoryId.value) return parent.name
    const child = (parent.children || []).find((item) => item.id === categoryId.value)
    if (child) return child.name
  }
  return ''
})

const hasFilter = computed(
  () => !!(keyword.value || categoryId.value || minPrice.value || maxPrice.value || sort.value)
)

/** 统一改 query：null / '' 的字段直接删掉，避免 URL 出现 ?keyword= 这种空参数 */
function goto(patch, resetPage = true) {
  const next = { ...route.query, ...patch }
  if (resetPage) next.page = 1
  Object.keys(next).forEach((key) => {
    if (next[key] === null || next[key] === undefined || next[key] === '' || next[key] === false) {
      delete next[key]
    }
  })
  router.push({ path: '/products', query: next })
}

/** ---------- 商品列表 ---------- */
const products = ref([])
const total = ref(0)
const loading = ref(false)
const loadError = ref('')

async function loadProducts() {
  loading.value = true
  loadError.value = ''
  try {
    const res = await getProductListApi({
      page: page.value,
      size,
      categoryId: categoryId.value ?? undefined,
      keyword: keyword.value || undefined,
      minPrice: minPrice.value ?? undefined,
      maxPrice: maxPrice.value ?? undefined,
      sort: sort.value || undefined
    })
    products.value = res.data?.records || []
    total.value = Number(res.data?.total || 0)
  } catch {
    products.value = []
    total.value = 0
    loadError.value = '商品加载失败，请确认后端服务已启动（默认 8080，当前联调口在 .env.development 里配置）'
  } finally {
    loading.value = false
  }
}

/** ---------- 交互 ---------- */
function toggleParent(parent) {
  if (!(parent.children || []).length) {
    goto({ categoryId: parent.id })
    return
  }
  if (expandedParents.has(parent.id)) {
    expandedParents.delete(parent.id)
  } else {
    expandedParents.add(parent.id)
    if (!(parent.children || []).some((child) => child.id === categoryId.value)) {
      ElMessage.info(`「${parent.name}」下有 ${parent.children.length} 个子分类，请选择一项`)
    }
  }
}

function selectCategory(id) {
  goto({ categoryId: id })
}

function doSearch() {
  goto({ keyword: keywordInput.value.trim() || null })
}

function applyPriceRange() {
  if (
    priceRange.min !== undefined &&
    priceRange.min !== null &&
    priceRange.max !== undefined &&
    priceRange.max !== null &&
    priceRange.min > priceRange.max
  ) {
    ElMessage.warning('最低价不能大于最高价')
    return
  }
  goto({ minPrice: priceRange.min ?? null, maxPrice: priceRange.max ?? null })
}

function setPresetPrice(min, max) {
  priceRange.min = min ?? undefined
  priceRange.max = max ?? undefined
  applyPriceRange()
}

function resetAll() {
  keywordInput.value = ''
  priceRange.min = undefined
  priceRange.max = undefined
  router.push({ path: '/products' })
}

function changePage(next) {
  goto({ page: next }, false)
}

function priceText(product) {
  return product.minPrice != null ? `¥${Number(product.minPrice).toFixed(2)}` : '¥—'
}

function openDetail(product) {
  router.push(`/product/${product.id}`)
}

/** URL 一变就重新查（含刷新、浏览器前进后退、筛选变化） */
watch(
  () => route.query,
  () => {
    if (route.name !== 'CustomerProducts') return
    keywordInput.value = route.query.keyword || ''
    priceRange.min = route.query.minPrice ? Number(route.query.minPrice) : undefined
    priceRange.max = route.query.maxPrice ? Number(route.query.maxPrice) : undefined
    loadProducts()
  },
  { immediate: true }
)

watch(categories, () => {
  const selected = categoryId.value
  if (!selected) return
  categories.value.forEach((parent) => {
    if ((parent.children || []).some((child) => child.id === selected)) expandedParents.add(parent.id)
  })
})

onMounted(loadCategories)
</script>

<template>
  <div class="products-page">
    <div class="page-head">
      <div>
        <h1>
          {{ selectedCategoryName || '全部鲜花' }}
          <span v-if="selectedCategoryName" class="sub-label">· 分类筛选</span>
        </h1>
        <p class="page-desc">
          共 {{ total }} 件在售商品<span v-if="keyword">，关键词「{{ keyword }}」</span>
        </p>
      </div>
      <div class="search-box">
        <el-input
          v-model="keywordInput"
          placeholder="搜索花名、花材或描述，如「百合」"
          clearable
          @keyup.enter="doSearch"
          @clear="goto({ keyword: null })"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" @click="doSearch">搜索</el-button>
      </div>
    </div>

    <div class="content">
      <aside class="filters">
        <div class="filter-block">
          <div class="filter-title">分类</div>
          <el-skeleton v-if="categoryLoading" :rows="3" animated />
          <template v-else>
            <div class="cat-all" :class="{ active: !categoryId }" @click="goto({ categoryId: null })">
              全部鲜花
              <span class="count">{{ total }}</span>
            </div>
            <div v-for="parent in categories" :key="parent.id" class="cat-group">
              <div
                class="cat-parent"
                :class="{ active: categoryId === parent.id || (parent.children || []).some((c) => c.id === categoryId) }"
                @click="toggleParent(parent)"
              >
                <span>{{ parent.name }}</span>
                <el-icon v-if="(parent.children || []).length" class="caret">
                  <ArrowDown v-if="expandedParents.has(parent.id)" />
                  <ArrowRight v-else />
                </el-icon>
              </div>
              <div
                v-if="(parent.children || []).length && expandedParents.has(parent.id)"
                class="cat-children"
              >
                <span
                  v-for="child in parent.children"
                  :key="child.id"
                  class="cat-chip"
                  :class="{ active: categoryId === child.id }"
                  @click.stop="selectCategory(child.id)"
                >
                  {{ child.name }}
                </span>
              </div>
            </div>
            <p v-if="!categories.length" class="tips">分类还没有配置，去平台后台添加试试</p>
          </template>
        </div>

        <div class="filter-block">
          <div class="filter-title">价格区间</div>
          <div class="price-presets">
            <span class="preset" :class="{ active: !minPrice && !maxPrice }" @click="setPresetPrice(null, null)">
              不限
            </span>
            <span class="preset" :class="{ active: minPrice === 0 && maxPrice === 150 }" @click="setPresetPrice(0, 150)">
              ¥0-150
            </span>
            <span class="preset" :class="{ active: minPrice === 150 && maxPrice === 250 }" @click="setPresetPrice(150, 250)">
              ¥150-250
            </span>
            <span class="preset" :class="{ active: minPrice === 250 && maxPrice === undefined }" @click="setPresetPrice(250, null)">
              ¥250 以上
            </span>
          </div>
          <div class="price-inputs">
            <el-input-number
              v-model="priceRange.min"
              :min="0"
              :controls="false"
              placeholder="最低"
              size="small"
            />
            <span class="dash">—</span>
            <el-input-number
              v-model="priceRange.max"
              :min="0"
              :controls="false"
              placeholder="最高"
              size="small"
            />
          </div>
          <el-button class="block-btn" size="small" @click="applyPriceRange">按价格筛选</el-button>
        </div>

        <el-button v-if="hasFilter" link type="primary" class="reset-btn" @click="resetAll">
          清空全部筛选
        </el-button>
      </aside>

      <section class="list">
        <div class="sort-bar">
          <el-radio-group
            :model-value="sort"
            size="small"
            @update:model-value="(value) => goto({ sort: value || null })"
          >
            <el-radio-button label="">综合</el-radio-button>
            <el-radio-button label="price_asc">价格从低到高</el-radio-button>
            <el-radio-button label="price_desc">价格从高到低</el-radio-button>
          </el-radio-group>
          <div v-if="hasFilter" class="active-filters">
            <el-tag v-if="keyword" closable @close="goto({ keyword: null })">关键词：{{ keyword }}</el-tag>
            <el-tag v-if="categoryId" closable @close="goto({ categoryId: null })">分类：{{ selectedCategoryName }}</el-tag>
            <el-tag v-if="minPrice || maxPrice" closable @close="goto({ minPrice: null, maxPrice: null })">
              价格：{{ minPrice ?? 0 }} - {{ maxPrice ?? '不限' }}
            </el-tag>
          </div>
        </div>

        <el-alert v-if="loadError" type="warning" :closable="false" show-icon class="mb-16">
          <template #title>{{ loadError }}</template>
          <el-button link type="primary" @click="loadProducts">重新加载</el-button>
        </el-alert>

        <el-skeleton v-if="loading" :rows="6" animated />

        <template v-else-if="products.length">
          <div class="product-grid">
            <article
              v-for="product in products"
              :key="product.id"
              class="product-card"
              @click="openDetail(product)"
            >
              <div class="thumb">
                <el-image
                  v-if="product.mainImage"
                  :src="product.mainImage"
                  fit="cover"
                  class="thumb-img"
                  lazy
                >
                  <template #error><div class="thumb-fallback">❀</div></template>
                </el-image>
                <div v-else class="thumb-fallback">❀</div>
              </div>
              <div class="info">
                <div class="name">{{ product.name }}</div>
                <div class="meta">
                  <span class="price">{{ priceText(product) }}<i>起</i></span>
                  <span class="go">查看 →</span>
                </div>
              </div>
            </article>
          </div>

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

        <el-empty v-else description="没有符合条件的鲜花，换个筛选条件试试" :image-size="110">
          <el-button type="primary" plain @click="resetAll">清空筛选</el-button>
        </el-empty>
      </section>
    </div>
  </div>
</template>

<style scoped>
.products-page {
  padding-bottom: 20px;
}

.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 18px;
}

h1 {
  margin: 0;
  font-size: 24px;
  letter-spacing: 1px;
}

.sub-label {
  font-size: 12px;
  font-weight: 400;
  color: var(--flower-text-secondary);
  letter-spacing: 0;
}

.page-desc {
  margin: 8px 0 0;
  font-size: 12.5px;
  color: var(--flower-text-secondary);
}

.search-box {
  display: flex;
  gap: 8px;
  width: 420px;
}

.search-box :deep(.el-input) {
  flex: 1;
}

.content {
  display: grid;
  grid-template-columns: 220px 1fr;
  gap: 22px;
  align-items: start;
}

.filters {
  position: sticky;
  top: 82px;
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 16px;
  padding: 16px 14px;
}

.filter-block + .filter-block {
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px dashed var(--flower-border);
}

.filter-title {
  font-size: 12px;
  letter-spacing: 2px;
  color: var(--flower-text-secondary);
  margin-bottom: 10px;
}

.cat-all {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 7px 10px;
  border-radius: 8px;
  font-size: 13px;
  cursor: pointer;
}

.cat-all:hover {
  background: #fdf3f6;
}

.cat-all.active {
  background: var(--flower-primary-light);
  color: var(--flower-primary-dark);
  font-weight: 600;
}

.cat-all .count {
  font-size: 11px;
  color: var(--flower-text-secondary);
}

.cat-group {
  margin-top: 4px;
}

.cat-parent {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 7px 10px;
  border-radius: 8px;
  font-size: 13px;
  cursor: pointer;
  color: var(--flower-text);
}

.cat-parent:hover {
  background: #fdf3f6;
}

.cat-parent.active {
  color: var(--flower-primary-dark);
  font-weight: 600;
}

.caret {
  font-size: 12px;
  color: #c99;
}

.cat-children {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  padding: 6px 4px 4px 18px;
}

.cat-chip {
  font-size: 12px;
  padding: 4px 10px;
  border-radius: 999px;
  background: #faf6f7;
  border: 1px solid transparent;
  color: var(--flower-text-secondary);
  cursor: pointer;
}

.cat-chip:hover {
  border-color: #f0c4d2;
}

.cat-chip.active {
  background: var(--flower-primary-light);
  border-color: #f0c4d2;
  color: var(--flower-primary-dark);
  font-weight: 600;
}

.tips {
  margin: 8px 0 0;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.price-presets {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.preset {
  font-size: 12px;
  padding: 4px 9px;
  border-radius: 6px;
  background: #faf6f7;
  cursor: pointer;
  color: var(--flower-text-secondary);
}

.preset.active {
  background: var(--flower-primary-light);
  color: var(--flower-primary-dark);
  font-weight: 600;
}

.price-inputs {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 10px 0 8px;
}

.price-inputs :deep(.el-input-number) {
  width: 78px;
}

.dash {
  color: var(--flower-text-secondary);
  font-size: 12px;
}

.block-btn {
  width: 100%;
}

.reset-btn {
  margin-top: 14px;
  width: 100%;
}

.list {
  min-height: 400px;
}

.sort-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 14px;
}

.active-filters {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.mb-16 {
  margin-bottom: 16px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
}

.product-card {
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.product-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 14px 30px rgba(180, 90, 115, 0.14);
}

.thumb {
  height: 230px;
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
  font-size: 46px;
  color: #e8a8ba;
}

.info {
  padding: 14px 16px 16px;
}

.name {
  font-size: 14px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.meta {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-top: 10px;
}

.price {
  color: var(--flower-primary);
  font-size: 18px;
  font-weight: 700;
}

.price i {
  font-style: normal;
  font-size: 11px;
  font-weight: 400;
  margin-left: 2px;
  color: var(--flower-text-secondary);
}

.go {
  font-size: 12px;
  color: var(--flower-primary-dark);
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 26px;
}

@media (max-width: 1100px) {
  .content {
    grid-template-columns: 190px 1fr;
  }

  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 760px) {
  .page-head {
    flex-direction: column;
    align-items: stretch;
  }

  .search-box {
    width: 100%;
  }

  .content {
    grid-template-columns: 1fr;
  }

  .filters {
    position: static;
  }
}
</style>
