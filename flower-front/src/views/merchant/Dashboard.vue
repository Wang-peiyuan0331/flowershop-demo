<script setup>
import { computed, onMounted, ref } from 'vue'
import { getMerchantDashboardApi } from '@/api/common'

const data = ref(null)
const loading = ref(false)
const error = ref('')

const cards = computed(() => [
  { label: '商品总数', value: data.value?.productCount ?? 0, hint: `在售 ${data.value?.onSaleProductCount ?? 0} 件`, icon: 'Goods' },
  { label: '订单总数', value: data.value?.orderCount ?? 0, hint: '含全部状态', icon: 'Tickets' },
  { label: '待发货', value: data.value?.pendingShipCount ?? 0, hint: '尽快处理', icon: 'Van' },
  { label: '销售额', value: `¥${Number(data.value?.totalSales ?? 0).toFixed(2)}`, hint: '已支付及之后状态', icon: 'Money' }
])

async function load() {
  loading.value = true
  error.value = ''
  try {
    const res = await getMerchantDashboardApi()
    data.value = res.data
  } catch {
    error.value = '看板加载失败，请确认已使用商家账号登录且后端正常运行'
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="dashboard">
    <el-alert v-if="error" type="warning" :closable="false" show-icon class="mb-16">
      <template #title>{{ error }}</template>
      <el-button link type="primary" @click="load">重试</el-button>
    </el-alert>

    <div class="welcome">
      <div>
        <h2>{{ data?.shopName || '我的店铺' }}</h2>
        <p class="muted">这里的数据按商家 ID 自动隔离，只能看到本店经营情况</p>
      </div>
      <el-button :loading="loading" @click="load">刷新数据</el-button>
    </div>

    <el-row :gutter="16" class="mt-24">
      <el-col v-for="card in cards" :key="card.label" :xs="24" :sm="12" :lg="6">
        <div class="stat-card">
          <div class="stat-top">
            <span class="stat-label">{{ card.label }}</span>
            <el-icon class="stat-icon"><component :is="card.icon" /></el-icon>
          </div>
          <div class="stat-value">{{ card.value }}</div>
          <div class="stat-hint">{{ card.hint }}</div>
        </div>
      </el-col>
    </el-row>

    <div class="page-card mt-24">
      <div class="block-head">
        <h3>本店经营提示</h3>
        <span class="muted">数据来自 /merchant/dashboard</span>
      </div>
      <ul class="tips">
        <li>待发货数量大于 0 时，请及时在「订单管理」中发货，顾客确认收货后才能评价。</li>
        <li>商品库存扣减在数据库层做了条件更新，超卖请求会直接失败并回滚整单。</li>
        <li>订单列表与商品清单都支持导出 Excel，方便对账。</li>
      </ul>
    </div>
  </div>
</template>

<style scoped>
.mb-16 {
  margin-bottom: 16px;
}

.welcome {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

h2 {
  margin: 0;
  font-size: 20px;
}

.welcome p {
  margin: 6px 0 0;
  font-size: 12px;
}

.stat-card {
  background: #fff;
  border: 1px solid var(--flower-border);
  border-radius: 14px;
  padding: 18px 20px;
  height: 138px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  box-shadow: var(--flower-shadow);
}

.stat-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-label {
  font-size: 13px;
  color: var(--flower-text-secondary);
}

.stat-icon {
  color: var(--flower-primary);
  background: var(--flower-primary-light);
  border-radius: 10px;
  padding: 6px;
}

.stat-value {
  font-size: 26px;
  font-weight: 700;
  color: var(--flower-text);
}

.stat-hint {
  font-size: 11.5px;
  color: var(--flower-text-secondary);
}

.block-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
}

h3 {
  margin: 0;
  font-size: 16px;
}

.block-head span {
  font-size: 12px;
}

.tips {
  margin: 14px 0 0;
  padding-left: 18px;
  font-size: 13px;
  line-height: 2;
  color: var(--flower-text-secondary);
}
</style>
