<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createAdminCategoryApi,
  deleteAdminCategoryApi,
  getAdminCategoryTreeApi,
  updateAdminCategoryApi
} from '@/api/admin'

const tree = ref([])
const loading = ref(false)
const statusLoadingId = ref(null)

const dialogVisible = ref(false)
const dialogMode = ref('create')
const saving = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  parentId: 0,
  name: '',
  sort: 0,
  status: 1
})

const rules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { max: 50, message: '分类名称不能超过 50 字', trigger: 'blur' }
  ]
}

/** 父分类选择树，额外挂一个「顶级分类」根 */
const parentOptions = computed(() => [
  { id: 0, name: '顶级分类（一级）', children: tree.value }
])

const parentMap = computed(() => {
  const map = { 0: '顶级分类' }
  const walk = (nodes) => {
    for (const node of nodes || []) {
      map[node.id] = node.name
      walk(node.children)
    }
    return map
  }
  return walk(tree.value)
})

const dialogTitle = computed(() => (dialogMode.value === 'create' ? '新增分类' : '编辑分类'))

async function load() {
  loading.value = true
  try {
    const res = await getAdminCategoryTreeApi()
    tree.value = res.data || []
  } catch {
    tree.value = []
  } finally {
    loading.value = false
  }
}

function resetForm() {
  form.id = null
  form.parentId = 0
  form.name = ''
  form.sort = 0
  form.status = 1
}

function openCreate(parent) {
  dialogMode.value = 'create'
  resetForm()
  form.parentId = parent?.id || 0
  if (parent) form.sort = (parent.children?.length || 0) * 10
  dialogVisible.value = true
}

function openEdit(row) {
  dialogMode.value = 'edit'
  form.id = row.id
  form.parentId = row.parentId || 0
  form.name = row.name
  form.sort = row.sort ?? 0
  form.status = row.status
  dialogVisible.value = true
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  const payload = {
    parentId: form.parentId || 0,
    name: form.name.trim(),
    sort: Number(form.sort) || 0,
    status: form.status
  }
  if (dialogMode.value === 'edit') payload.id = form.id

  saving.value = true
  try {
    const res = dialogMode.value === 'create'
      ? await createAdminCategoryApi(payload)
      : await updateAdminCategoryApi(payload)
    ElMessage.success(res.msg || '保存成功')
    dialogVisible.value = false
    await load()
  } catch {
    // 提示由请求拦截器处理
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row) {
  const target = row.status === 1 ? 0 : 1
  statusLoadingId.value = row.id
  try {
    const res = await updateAdminCategoryApi({
      id: row.id,
      parentId: row.parentId || 0,
      name: row.name,
      sort: row.sort ?? 0,
      status: target
    })
    ElMessage.success(target === 1 ? '分类已启用' : '分类已禁用')
    await load()
  } catch {
    // 失败时靠 reload 回滚不在本地做乐观更新，这里只需重新拉取
    await load()
  } finally {
    statusLoadingId.value = null
  }
}

async function remove(row) {
  const confirmed = await ElMessageBox.confirm(
    `确定删除分类「${row.name}」吗？分类下有子分类或商品时会被拒绝。`,
    '删除分类',
    { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' }
  ).catch(() => false)
  if (!confirmed) return
  try {
    const res = await deleteAdminCategoryApi(row.id)
    ElMessage.success(res.msg || '分类删除成功')
    await load()
  } catch {
    // 提示由请求拦截器处理
  }
}

onMounted(load)
</script>

<template>
  <div class="admin-categories">
    <div class="page-head">
      <div>
        <h2>分类管理</h2>
        <p class="muted">平台统一维护两级鲜花分类，商家只能引用；禁用分类不再出现在前台导航</p>
      </div>
      <div class="head-actions">
        <el-button :loading="loading" @click="load">刷新</el-button>
        <el-button type="primary" @click="openCreate(null)">新增一级分类</el-button>
      </div>
    </div>

    <el-alert type="info" :closable="false" show-icon class="tip">
      <template #title>
        删除分类前会校验子分类与商品数量；禁用只影响前台展示，不影响已成交订单。
      </template>
    </el-alert>

    <el-table
      v-loading="loading"
      :data="tree"
      row-key="id"
      default-expand-all
      :tree-props="{ children: 'children' }"
      class="category-table"
    >
      <el-table-column label="分类 / 父级" min-width="168">
        <template #default="{ row }">
          <div class="cat-main">
            <span class="cat-name">{{ row.name }}</span>
            <span class="cat-id">#{{ row.id }}</span>
          </div>
          <div class="parent-name">父级：{{ parentMap[row.parentId] || '顶级分类' }}</div>
        </template>
      </el-table-column>

      <el-table-column label="排序" width="56" align="center">
        <template #default="{ row }">
          <span class="sort-text">{{ row.sort ?? 0 }}</span>
        </template>
      </el-table-column>

      <el-table-column label="状态" width="82" align="center">
        <template #default="{ row }">
          <el-switch
            :model-value="row.status === 1"
            :loading="statusLoadingId === row.id"
            inline-prompt
            active-text="启用"
            inactive-text="禁用"
            class="status-switch"
            @change="toggleStatus(row)"
          />
        </template>
      </el-table-column>

      <el-table-column label="操作" width="134" align="center">
        <template #default="{ row }">
          <div class="row-actions">
            <el-button link type="primary" class="act-btn" @click="openCreate(row)">加子级</el-button>
            <el-button link type="primary" class="act-btn" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" class="act-btn" @click="remove(row)">删除</el-button>
          </div>
        </template>
      </el-table-column>

      <template #empty>
        <el-empty description="还没有分类，先新增一个一级分类" :image-size="96" />
      </template>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="86px">
        <el-form-item label="父级分类">
          <el-tree-select
            v-model="form.parentId"
            :data="parentOptions"
            :props="{ value: 'id', label: 'name', children: 'children' }"
            check-strictly
            :render-after-expand="false"
            class="full"
            placeholder="选择父级分类"
          />
        </el-form-item>
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" maxlength="50" show-word-limit placeholder="例如：香槟玫瑰" />
        </el-form-item>
        <el-form-item label="排序值">
          <el-input-number v-model="form.sort" :min="0" :max="9999" :step="10" controls-position="right" />
          <span class="form-tip">数值越大越靠前</span>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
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

.tip {
  margin: 16px 0 14px;
}

.category-table {
  background: #fff;
  border-radius: 12px;
}

.cat-main {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.cat-name {
  font-size: 13.5px;
  font-weight: 600;
}

.cat-id {
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.parent-name {
  margin-top: 3px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.sort-text {
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.status-switch {
  --el-switch-on-color: var(--flower-primary);
  width: 52px;
}

.row-actions {
  display: flex;
  justify-content: center;
  gap: 2px;
}

.act-btn {
  margin-left: 0 !important;
  padding: 0 3px;
  font-size: 12px;
}

.full {
  width: 100%;
}

.form-tip {
  margin-left: 10px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

@media (max-width: 1100px) {
  .page-head {
    flex-direction: column;
  }
}
</style>
