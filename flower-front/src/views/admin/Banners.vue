<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  createAdminBannerApi,
  deleteAdminBannerApi,
  getAdminBannerListApi,
  updateAdminBannerApi
} from '@/api/admin'
import { uploadImageApi } from '@/api/upload'

const list = ref([])
const loading = ref(false)
const statusLoadingId = ref(null)
const uploading = ref(false)

const dialogVisible = ref(false)
const dialogMode = ref('create')
const saving = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  title: '',
  image: '',
  link: '',
  sort: 10,
  status: 1
})

const rules = {
  image: [{ required: true, message: '请上传轮播图片', trigger: 'change' }],
  title: [{ max: 100, message: '标题不能超过 100 字', trigger: 'blur' }]
}

const dialogTitle = computed(() => (dialogMode.value === 'create' ? '新增轮播图' : '编辑轮播图'))

async function load() {
  loading.value = true
  try {
    const res = await getAdminBannerListApi()
    list.value = res.data || []
  } catch {
    list.value = []
  } finally {
    loading.value = false
  }
}

function resetForm() {
  form.id = null
  form.title = ''
  form.image = ''
  form.link = ''
  form.sort = 10
  form.status = 1
}

function openCreate() {
  dialogMode.value = 'create'
  resetForm()
  const maxSort = list.value.reduce((max, item) => Math.max(max, Number(item.sort) || 0), 0)
  form.sort = maxSort + 10
  dialogVisible.value = true
}

function openEdit(row) {
  dialogMode.value = 'edit'
  form.id = row.id
  form.title = row.title || ''
  form.image = row.image
  form.link = row.link || ''
  form.sort = row.sort ?? 0
  form.status = row.status
  dialogVisible.value = true
}

async function handleUpload({ file }) {
  uploading.value = true
  try {
    const res = await uploadImageApi(file)
    form.image = res.data.url
    ElMessage.success('图片上传成功')
  } catch {
    // 拦截器已提示
  } finally {
    uploading.value = false
  }
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  const payload = {
    title: form.title.trim() || null,
    image: form.image,
    link: form.link.trim() || null,
    sort: Number(form.sort) || 0,
    status: form.status
  }
  if (dialogMode.value === 'edit') payload.id = form.id

  saving.value = true
  try {
    const res = dialogMode.value === 'create'
      ? await createAdminBannerApi(payload)
      : await updateAdminBannerApi(payload)
    ElMessage.success(res.msg || '保存成功')
    dialogVisible.value = false
    await load()
  } catch {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row) {
  statusLoadingId.value = row.id
  try {
    const res = await updateAdminBannerApi({
      id: row.id,
      title: row.title,
      image: row.image,
      link: row.link,
      sort: row.sort ?? 0,
      status: row.status === 1 ? 0 : 1
    })
    ElMessage.success(res.msg || '状态已更新')
  } catch {
    // 拦截器已提示
  } finally {
    statusLoadingId.value = null
    await load()
  }
}

async function remove(row) {
  const confirmed = await ElMessageBox.confirm(
    `确定删除轮播图「${row.title || '未命名'}」吗？删除后前台首页立即不再展示。`,
    '删除轮播图',
    { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' }
  ).catch(() => false)
  if (!confirmed) return
  try {
    const res = await deleteAdminBannerApi(row.id)
    ElMessage.success(res.msg || '轮播图已删除')
    await load()
  } catch {
    // 拦截器已提示
  }
}

onMounted(load)
</script>

<template>
  <div class="admin-banners">
    <div class="page-head">
      <div>
        <h2>轮播图管理</h2>
        <p class="muted">前台首页轮播，排序值越小越靠前；链接填商品 ID 可直接跳到商品详情</p>
      </div>
      <div class="head-actions">
        <el-button :loading="loading" @click="load">刷新</el-button>
        <el-button type="primary" @click="openCreate">新增轮播图</el-button>
      </div>
    </div>

    <el-alert type="info" :closable="false" show-icon class="tip">
      <template #title>
        跳转链接规则：纯数字（如 1001）视为商品 ID；以 / 开头视为站内路径；http(s) 开头按外链打开；留空则不可点击。
      </template>
    </el-alert>

    <el-table v-loading="loading" :data="list" class="banner-table">
      <el-table-column label="预览" width="150">
        <template #default="{ row }">
          <el-image :src="row.image" fit="cover" class="preview" :preview-src-list="[row.image]" preview-teleported>
            <template #error><div class="preview error">❀</div></template>
          </el-image>
        </template>
      </el-table-column>

      <el-table-column label="标题 / 链接" min-width="240">
        <template #default="{ row }">
          <div class="banner-title">{{ row.title || '（未命名）' }}</div>
          <div class="banner-link">{{ row.link || '无跳转' }}</div>
        </template>
      </el-table-column>

      <el-table-column label="排序" width="70" align="center">
        <template #default="{ row }">{{ row.sort ?? 0 }}</template>
      </el-table-column>

      <el-table-column label="状态" width="92" align="center">
        <template #default="{ row }">
          <el-switch
            :model-value="row.status === 1"
            :loading="statusLoadingId === row.id"
            inline-prompt
            active-text="启用"
            inactive-text="停用"
            @change="toggleStatus(row)"
          />
        </template>
      </el-table-column>

      <el-table-column label="操作" width="130" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>

      <template #empty>
        <el-empty description="还没有轮播图，新增一张让首页活起来" :image-size="96" />
      </template>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="86px">
        <el-form-item label="轮播图片" prop="image">
          <el-upload :show-file-list="false" :http-request="handleUpload" accept="image/*">
            <div v-if="form.image" class="upload-box filled">
              <img :src="form.image" alt="轮播图" />
              <span class="re-upload">点击更换</span>
            </div>
            <div v-else class="upload-box" v-loading="uploading">
              <el-icon><Plus /></el-icon>
              <span>上传图片</span>
            </div>
          </el-upload>
          <span class="form-tip">建议 16:9 横图，JPG/PNG，单张不超过 5MB</span>
        </el-form-item>

        <el-form-item label="轮播标题" prop="title">
          <el-input v-model="form.title" maxlength="100" show-word-limit placeholder="展示在图片左下角，如：挚爱红玫瑰 · 情人节限定" />
        </el-form-item>

        <el-form-item label="跳转链接">
          <el-input v-model="form.link" placeholder="商品 ID（1001）或 /products 或 https://..." />
        </el-form-item>

        <el-form-item label="排序值">
          <el-input-number v-model="form.sort" :min="0" :max="9999" :step="10" controls-position="right" />
          <span class="form-tip">数值越小越靠前</span>
        </el-form-item>

        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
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

.tip {
  margin: 14px 0;
}

.preview {
  width: 120px;
  height: 68px;
  border-radius: 8px;
  overflow: hidden;
  background: #fdf1f4;
}

.preview.error {
  display: grid;
  place-items: center;
  color: #e8a8ba;
  font-size: 24px;
}

.banner-title {
  font-size: 13.5px;
  font-weight: 600;
}

.banner-link {
  margin-top: 4px;
  font-size: 12px;
  color: var(--flower-text-secondary);
  word-break: break-all;
}

.upload-box {
  width: 260px;
  height: 146px;
  border: 1px dashed var(--flower-border);
  border-radius: 10px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  color: var(--flower-text-secondary);
  font-size: 12px;
  background: #fffafb;
  overflow: hidden;
  position: relative;
  cursor: pointer;
}

.upload-box.filled img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.re-upload {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 5px 0;
  text-align: center;
  font-size: 11px;
  color: #fff;
  background: rgba(85, 32, 47, 0.55);
}

.form-tip {
  margin-left: 10px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}
</style>
