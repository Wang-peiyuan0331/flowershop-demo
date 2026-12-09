<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getMerchantReviewPageApi, replyMerchantReviewApi } from '@/api/merchant'

const route = useRoute()
const router = useRouter()

const tabs = [
  { label: '全部', value: '' },
  { label: '待回复', value: 0 },
  { label: '已回复', value: 1 }
]

const replyStatus = computed(() => {
  const raw = route.query.replyStatus
  if (raw === '0') return 0
  if (raw === '1') return 1
  return ''
})

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const loading = ref(false)

const replyVisible = ref(false)
const replyTarget = ref(null)
const replyText = ref('')
const replySaving = ref(false)

const quickTemplates = [
  '感谢您的认可，我们会继续用心包好每一束花～',
  '很抱歉这次没能让您满意，已安排客服与您联系，一定给您一个满意的处理。',
  '谢谢您的建议，我们会持续改进花材品质与配送体验。'
]

function nickname(review) {
  return review.userNickname || '匿名顾客'
}

function avatarChar(review) {
  return review.userNickname ? review.userNickname.slice(0, 1) : '匿'
}

function replyState(review) {
  return review.reply ? '已回复' : '待回复'
}

async function load() {
  loading.value = true
  try {
    const res = await getMerchantReviewPageApi({
      page: page.value,
      size,
      replyStatus: replyStatus.value === '' ? undefined : replyStatus.value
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

function switchTab(value) {
  router.replace({
    path: '/merchant/reviews',
    query: value === '' ? {} : { replyStatus: value }
  })
}

function changePage(value) {
  page.value = value
  load()
}

function openReply(review) {
  replyTarget.value = review
  replyText.value = ''
  replyVisible.value = true
}

function appendTemplate(text) {
  if (!replyText.value.trim()) {
    replyText.value = text
    return
  }
  if (replyText.value.includes(text)) return
  replyText.value = `${replyText.value.replace(/\s+$/, '')} ${text}`
}

async function submitReply() {
  const text = replyText.value.trim()
  if (!text) {
    ElMessage.warning('回复内容不能为空')
    return
  }
  if (text.length > 500) {
    ElMessage.warning('回复最多 500 字')
    return
  }
  replySaving.value = true
  try {
    const res = await replyMerchantReviewApi(replyTarget.value.id, text)
    ElMessage.success(res.msg || '回复成功')
    replyVisible.value = false
    await load()
  } catch {
    // 提示由请求拦截器处理
  } finally {
    replySaving.value = false
  }
}

watch(
  () => route.query.replyStatus,
  () => {
    page.value = 1
    load()
  }
)

onMounted(load)
</script>

<template>
  <div class="merchant-reviews">
    <div class="page-head">
      <div>
        <h2>评价管理</h2>
        <p class="muted">只显示本店商品的顾客评价；回复后顾客会在商品详情页看到商家的答复</p>
      </div>
      <el-button :loading="loading" @click="load">刷新</el-button>
    </div>

    <div class="filter-bar">
      <button
        v-for="tab in tabs"
        :key="tab.value"
        type="button"
        class="filter-btn"
        :class="{ active: replyStatus === tab.value }"
        @click="switchTab(tab.value)"
      >
        {{ tab.label }}
      </button>
      <span class="filter-hint">共 {{ total }} 条评价</span>
    </div>

    <div v-loading="loading" class="review-list">
      <article v-for="review in list" :key="review.id" class="review-card">
        <header class="review-head">
          <div class="reviewer">
            <div class="avatar" :class="{ anonymous: !review.userNickname }">{{ avatarChar(review) }}</div>
            <div class="reviewer-main">
              <div class="reviewer-line">
                <span class="nickname">{{ nickname(review) }}</span>
                <el-rate :model-value="review.rating" disabled size="small" class="rate" />
                <span class="rating-text">{{ review.rating }} 分</span>
                <el-tag size="small" round :type="review.reply ? 'success' : 'warning'" effect="light">
                  {{ replyState(review) }}
                </el-tag>
              </div>
              <div class="review-time">{{ review.createTime }}</div>
            </div>
          </div>

          <div class="review-product">
            <el-image
              :src="review.mainImage"
              fit="cover"
              class="product-thumb"
              :preview-src-list="review.mainImage ? [review.mainImage] : []"
              preview-teleported
            />
            <div class="product-text">
              <div class="product-name">{{ review.productName }}</div>
              <div class="product-spec">{{ review.specName }}</div>
            </div>
          </div>
        </header>

        <p class="review-content">{{ review.content || '顾客没有填写文字评价' }}</p>

        <div v-if="review.imageList?.length" class="review-images">
          <el-image
            v-for="(img, index) in review.imageList"
            :key="img + index"
            :src="img"
            fit="cover"
            class="review-img"
            :preview-src-list="review.imageList"
            :initial-index="index"
            preview-teleported
          />
        </div>

        <div v-if="review.reply" class="reply-box">
          <div class="reply-title">
            <span>商家回复</span>
            <span class="reply-time">{{ review.replyTime }}</span>
          </div>
          <p class="reply-text">{{ review.reply }}</p>
        </div>
        <div v-else class="reply-empty">
          <span>还没有回复这条评价</span>
          <el-button type="primary" size="small" round @click="openReply(review)">回复顾客</el-button>
        </div>
      </article>

      <el-empty
        v-if="!loading && !list.length"
        :description="replyStatus === '' ? '本店还没有评价' : replyStatus === 0 ? '所有评价都已回复' : '还没有已回复的评价'"
        :image-size="96"
      />
    </div>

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
      提示：回复仅记录文字内容，提交后不可撤回；匿名评价不会显示顾客昵称。
    </div>

    <el-dialog v-model="replyVisible" title="回复顾客评价" width="560px" destroy-on-close>
      <div v-if="replyTarget" class="dialog-review">
        <div class="dialog-line">
          <span class="dialog-label">顾客</span>
          <span>{{ nickname(replyTarget) }}</span>
          <el-rate :model-value="replyTarget.rating" disabled size="small" />
        </div>
        <div class="dialog-line">
          <span class="dialog-label">评价</span>
          <span class="dialog-content">{{ replyTarget.content || '（无文字内容）' }}</span>
        </div>
      </div>

      <el-input
        v-model="replyText"
        type="textarea"
        :rows="4"
        maxlength="500"
        show-word-limit
        placeholder="写下你的回复，顾客会在商品详情页看到"
      />

      <div class="templates">
        <span class="templates-label">快捷话术</span>
        <button
          v-for="template in quickTemplates"
          :key="template"
          type="button"
          class="template-btn"
          @click="appendTemplate(template)"
        >
          {{ template.length > 14 ? template.slice(0, 14) + '…' : template }}
        </button>
      </div>

      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" :loading="replySaving" @click="submitReply">提交回复</el-button>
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
  gap: 6px;
  margin: 18px 0 14px;
  padding: 6px;
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 12px;
}

.filter-btn {
  border: none;
  background: transparent;
  padding: 8px 14px;
  border-radius: 8px;
  font-size: 13px;
  color: var(--flower-text-secondary);
  cursor: pointer;
  transition: all 0.15s ease;
}

.filter-btn:hover {
  color: var(--flower-primary);
}

.filter-btn.active {
  background: var(--flower-primary-light);
  color: var(--flower-primary);
  font-weight: 600;
}

.filter-hint {
  margin-left: auto;
  padding-right: 8px;
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.review-list {
  min-height: 120px;
}

.review-card {
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 14px;
  padding: 16px 18px;
  margin-bottom: 14px;
  box-shadow: var(--flower-shadow);
}

.review-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 18px;
  flex-wrap: wrap;
}

.reviewer {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #f7c6d5, #d94f72);
  color: #fff;
  font-size: 14px;
  flex-shrink: 0;
}

.avatar.anonymous {
  background: #e8e2e2;
  color: var(--flower-text-secondary);
}

.reviewer-line {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.nickname {
  font-size: 13.5px;
  font-weight: 600;
}

.rate {
  height: 18px;
}

.rating-text {
  font-size: 12px;
  color: var(--flower-primary);
}

.review-time {
  margin-top: 4px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.review-product {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.product-thumb {
  width: 38px;
  height: 38px;
  border-radius: 8px;
  flex-shrink: 0;
}

.product-text {
  min-width: 0;
}

.product-name {
  font-size: 12.5px;
  max-width: 240px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-spec {
  margin-top: 2px;
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.review-content {
  margin: 12px 0 0;
  font-size: 13.5px;
  line-height: 1.8;
  color: var(--flower-text);
}

.review-images {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 10px;
}

.review-img {
  width: 72px;
  height: 72px;
  border-radius: 8px;
}

.reply-box {
  margin-top: 14px;
  padding: 10px 14px;
  border-radius: 10px;
  background: var(--flower-bg);
  border-left: 3px solid var(--flower-primary);
}

.reply-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  font-weight: 600;
  color: var(--flower-primary);
}

.reply-time {
  font-weight: 400;
  color: var(--flower-text-secondary);
}

.reply-text {
  margin: 6px 0 0;
  font-size: 13px;
  line-height: 1.75;
  color: var(--flower-text);
}

.reply-empty {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed var(--flower-border);
  font-size: 12px;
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

.dialog-review {
  padding: 10px 14px;
  margin-bottom: 14px;
  border-radius: 10px;
  background: var(--flower-bg);
}

.dialog-line {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 3px 0;
  font-size: 12.5px;
}

.dialog-label {
  width: 40px;
  color: var(--flower-text-secondary);
  flex-shrink: 0;
}

.dialog-content {
  flex: 1;
  line-height: 1.6;
}

.templates {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 10px;
}

.templates-label {
  font-size: 12px;
  color: var(--flower-text-secondary);
}

.template-btn {
  border: 1px solid var(--flower-border);
  background: #fff;
  color: var(--flower-text-secondary);
  font-size: 11.5px;
  padding: 4px 8px;
  border-radius: 12px;
  cursor: pointer;
}

.template-btn:hover {
  color: var(--flower-primary);
  border-color: var(--flower-primary);
}

@media (max-width: 900px) {
  .review-head {
    flex-direction: column;
    gap: 10px;
  }

  .product-name {
    max-width: 100%;
  }
}
</style>
