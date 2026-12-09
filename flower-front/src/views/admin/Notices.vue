<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createAdminNoticeApi,
  deleteAdminNoticeApi,
  getAdminNoticePageApi,
  updateAdminNoticeApi
} from '@/api/admin'

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const loading = ref(false)
const keyword = ref('')
const statusFilter = ref('')

const dialogVisible = ref(false)
const dialogMode = ref('create')
const saving = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  title: '',
  content: '',
  status: 1
})

const rules = {
  title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' },
    { max: 100, message: '标题不能超过 100 字', trigger: 'blur' }
  ],
  content: [{ required: true, message: '请输入公告正文', trigger: 'blur' }]
}

const dialogTitle = computed(() => (dialogMode.value === 'create' ? '发布公告' : '编辑公告'))

async function load(target = page.value) {
  loading.value = true
  try {
    const params = { page: target, size }
    if (keyword.value.trim()) params.keyword = keyword.value.trim()
    if (statusFilter.value !== '') params.status = statusFilter.value
    const res = await getAdminNoticePageApi(params)
    list.value = res.data?.records || []
    total.value = Number(res.data?.total || 0)
    page.value = target
  } catch {
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function resetForm() {
  form.id = null
  form.title = ''
  form.content = ''
  form.status = 1
}

function openCreate() {
  dialogMode.value = 'create'
  resetForm()
  dialogVisible.value = true
}

function openEdit(row) {
  dialogMode.value = 'edit'
  form.id = row.id
  form.title = row.title
  form.content = row.content
  form.status = row.status
  dialogVisible.value = true
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  const payload = {
    title: form.title.trim(),
    content: form.content.trim(),
    status: form.status
  }
  if (dialogMode.value === 'edit') payload.id = form.id

  saving.value = true
  try {
    const res = dialogMode.value === 'create'
      ? await createAdminNoticeApi(payload)
      : await updateAdminNoticeApi(payload)
    ElMessage.success(res.msg || '保存成功')
    dialogVisible.value = false
    await load(dialogMode.value === 'create' ? 1 : page.value)
  } catch {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row) {
  try {
    const res = await updateAdminNoticeApi({
      id: row.id,
      title: row.title,
      content: row.content,
      status: row.status === 1 ? 0 : 1
    })
    ElMessage.success(row.status === 1 ? '公告已下架' : '公告已发布')
  } catch {
    // 拦截器已提示
  } finally {
    await load()
  }
}

async function remove(row) {
  const confirmed = await ElMessageBox.confirm(
    `确定删除公告「${row.title}」吗？删除后前台公告栏将不再展示。`,
    '删除公告',
    { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' }
  ).catch(() => false)
  if (!confirmed) return
  try {
    const res = await deleteAdminNoticeApi(row.id)
    ElMessage.success(res.msg || '公告已删除')
    await load(list.value.length === 1 && page.value > 1 ? page.value - 1 : page.value)
  } catch {
    // 拦截器已提示
  }
}

function search() {
  load(1)
}

function resetSearch() {
  keyword.value = ''
  statusFilter.value = ''
  load(1)
}

function formatTime(time) {
  return String(time || '').replace('T', ' ').slice(0, 16)
}

onMounted(() => load(1))
</script>

<template>
  <div class="admin-notices">
    <div class="page-head">
      <div>
        <h2>公告管理</h2>
        <p class="muted">公告发布后前台首页公告栏与公告页同步展示，下架即隐藏</p>
      </div>
      <div class="head-actions">
        <el-button :loading="loading" @click="load()">刷新</el-button>
        <el-button type="primary" @click="openCreate">发布公告</el-button>
      </div>
    </div>

    <div class="filters">
      <el-input
        v-model="keyword"
        placeholder="搜索标题"
        clearable
        class="filter-input"
        @keyup.enter="search"
      />
      <el-select v-model="statusFilter" placeholder="全部状态" clearable class="filter-select">
        <el-option label="已发布" :value="1" />
        <el-option label="已下架" :value="0" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="resetSearch">重置</el-button>
    </div>

    <el-table v-loading="loading" :data="list">
      <el-table-column label="标题" min-width="240">
        <template #default="{ row }">
          <div class="notice-title">{{ row.title }}</div>
          <div class="notice-preview">{{ row.content }}</div>
        </template>
      </el-table-column>

      <el-table-column label="状态" width="92" align="center">
        <template #default="{ row }">
          <el-switch
            :model-value="row.status === 1"
            inline-prompt
            active-text="发布"
            inactive-text="下架"
            @change="toggleStatus(row)"
          />
        </template>
      </el-table-column>

      <el-table-column label="更新时间" width="150" align="center">
        <template #default="{ row }">{{ formatTime(row.updateTime || row.createTime) }}</template>
      </el-table-column>

      <el-table-column label="操作" width="130" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>

      <template #empty>
        <el-empty description="还没有公告，发布第一条吧" :image-size="96" />
      </template>
    </el-table>

    <div class="pager">
      <el-pagination
        layout="total, prev, pager, next"
        :current-page="page"
        :page-size="size"
        :total="total"
        @current-change="load"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="620px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="76px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="100" show-word-limit placeholder="例如：同城 2 小时达配送范围调整" />
        </el-form-item>
        <el-form-item label="正文" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="8" maxlength="2000" show-word-limit placeholder="支持换行，前台按原样展示" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">立即发布</el-radio>
            <el-radio :value="0">先存为下架</el-radio>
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
  gap: 10px;
}

.filters {
  display: flex;
  gap: 10px;
  margin: 16px 0;
}

.filter-input {
  width: 220px;
}

.filter-select {
  width: 140px;
}

.notice-title {
  font-size: 13.5px;
  font-weight: 600;
}

.notice-preview {
  margin-top: 4px;
  font-size: 12px;
  color: var(--flower-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 620px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
