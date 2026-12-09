<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getNoticeDetailApi, getNoticePageApi } from '@/api/common'

const route = useRoute()

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const loading = ref(false)

const detailVisible = ref(false)
const detail = ref(null)
const detailLoading = ref(false)

async function load(target = 1) {
  loading.value = true
  try {
    const res = await getNoticePageApi({ page: target, size })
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

async function openDetail(id) {
  detailVisible.value = true
  detailLoading.value = true
  detail.value = null
  try {
    const res = await getNoticeDetailApi(id)
    detail.value = res.data
  } catch {
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

function formatTime(time) {
  return String(time || '').replace('T', ' ').slice(0, 16)
}

/** 首页公告栏跳过来会带 ?id=，自动弹出详情 */
watch(
  () => route.query.id,
  (id) => {
    if (id) openDetail(id)
  }
)

onMounted(() => {
  load(1)
  if (route.query.id) openDetail(route.query.id)
})
</script>

<template>
  <div class="notice-page">
    <div class="page-head">
      <h1>公告资讯</h1>
      <p class="muted">配送范围、养护知识、售后规则，都在这里。</p>
    </div>

    <el-skeleton v-if="loading" :rows="5" animated />

    <div v-else-if="list.length" class="notice-list">
      <div v-for="notice in list" :key="notice.id" class="notice-item" @click="openDetail(notice.id)">
        <div class="notice-main">
          <div class="notice-title">{{ notice.title }}</div>
          <div class="notice-preview">{{ notice.content }}</div>
        </div>
        <div class="notice-time">{{ formatTime(notice.createTime) }}</div>
      </div>
    </div>

    <el-empty v-else description="暂时还没有公告" :image-size="110" />

    <div v-if="total > size" class="pager">
      <el-pagination
        layout="prev, pager, next"
        :current-page="page"
        :page-size="size"
        :total="total"
        @current-change="load"
      />
    </div>

    <el-dialog v-model="detailVisible" :title="detail?.title || '公告详情'" width="640px">
      <el-skeleton v-if="detailLoading" :rows="4" animated />
      <template v-else-if="detail">
        <div class="detail-time">{{ formatTime(detail.createTime) }}</div>
        <div class="detail-content">{{ detail.content }}</div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-head {
  margin-bottom: 16px;
}

h1 {
  margin: 0 0 6px;
  font-size: 22px;
  letter-spacing: 1px;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notice-item {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  padding: 18px 22px;
  border: 1px solid var(--flower-border);
  border-radius: 14px;
  background: #fff;
  cursor: pointer;
  transition: box-shadow 0.2s ease, transform 0.2s ease;
}

.notice-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 26px rgba(180, 90, 115, 0.1);
}

.notice-main {
  min-width: 0;
}

.notice-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--flower-primary-dark);
}

.notice-preview {
  margin-top: 6px;
  font-size: 13px;
  line-height: 1.7;
  color: var(--flower-text-secondary);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.notice-time {
  flex-shrink: 0;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.detail-time {
  font-size: 12px;
  color: var(--flower-text-secondary);
  margin-bottom: 12px;
}

.detail-content {
  font-size: 14px;
  line-height: 1.9;
  color: var(--flower-text);
  white-space: pre-wrap;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 22px;
}
</style>
