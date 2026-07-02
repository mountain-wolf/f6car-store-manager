<template>
  <div class="work-order-list-page">
    <!-- 顶部品牌栏 -->
    <div class="brand-bar">
      <div class="brand-left">
        <span class="brand-icon">F6</span>
        <span class="brand-name">F6智慧门店</span>
      </div>
      <a class="download-app">下载 App</a>
    </div>

    <!-- 页面标题 -->
    <div class="page-header">
      <span class="back-btn" @click.stop="goBack">&#8249;</span>
      <span class="page-title">历史工单</span>
    </div>

    <!-- 到期提示 -->
    <div class="expire-bar">
      <van-icon name="info-o" size="14" color="#b08a3e" />
      <span>系统到期日：2027-07-25</span>
      <a class="renew-link">去续约 <van-icon name="arrow" size="12" /></a>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <van-icon name="search" size="16" color="#999" />
      <input v-model="keyword" placeholder="输入车牌号/手机号/姓名/VIN搜索" class="search-input" />
      <van-icon name="scan" size="20" color="#999" />
    </div>

    <!-- 状态筛选 Tab -->
    <div class="status-tabs">
      <div
        v-for="tab in tabs"
        :key="tab.value"
        class="tab-item"
        :class="{ active: activeTab === tab.value }"
        @click="activeTab = tab.value"
      >
        {{ tab.label }}
      </div>
    </div>

    <!-- 工单列表 -->
    <div class="order-list">
      <div v-for="order in filteredOrders" :key="order.id" class="order-card" @click="goDetail(order)">
        <!-- 卡片头部 -->
        <div class="card-header">
          <div class="card-header-left">
            <span class="plate-no">{{ order.plateNo }}</span>
            <span class="pay-badge" :class="payBadgeClass(order.payStatus)">
              {{ payStatusLabel(order.payStatus) }}
            </span>
          </div>
          <span class="total-amount">¥ {{ order.totalAmount }}</span>
        </div>
        <!-- 创建时间 -->
        <div class="card-create-time">创建：{{ order.createTime }}</div>
        <!-- 服务内容 -->
        <div class="card-service">
          <span class="service-label">服务内容</span>
          <span class="service-count">共{{ order.items.length }}项</span>
        </div>
        <div class="card-service-items">{{ order.items.join(' 、') }}</div>
        <!-- 操作按钮：阻止冒泡；始终显示当前工单不处于的两种状态，顺序未收款->挂账->收款，左白右橙 -->
        <div class="card-actions" @click.stop>
          <button class="btn-status-left" @click="onChangeStatus(order, getOtherStatuses(order.payStatus)[0].value)">
            {{ getOtherStatuses(order.payStatus)[0].label }}
          </button>
          <button class="btn-status-right" @click="onChangeStatus(order, getOtherStatuses(order.payStatus)[1].value)">
            {{ getOtherStatuses(order.payStatus)[1].label }}
          </button>
        </div>
      </div>

      <div class="list-end">已全部加载</div>
    </div>

    <!-- 底部接车开单按钮 -->
    <div class="bottom-bar">
      <button class="btn-submit" @click="$router.push('/work-order/edit')">接车开单</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { showFailToast } from 'vant'
import 'vant/es/toast/style'

const router = useRouter()
const keyword = ref('')
const activeTab = ref('all')
const loading = ref(false)

const tabs = [
  { label: '全部', value: 'all' },
  { label: '未收款', value: '1' },
  { label: '挂账', value: '2' },
  { label: '已收款', value: '3' },
]

// 工单列表（从后端加载）
const orders = ref<any[]>([])

const loadOrders = async () => {
  loading.value = true
  try {
    const params = new URLSearchParams({ page: '1', pageSize: '100' })
    if (activeTab.value !== 'all') params.set('status', activeTab.value)
    if (keyword.value.trim()) params.set('keyword', keyword.value.trim())
    const res  = await fetch(`/api/workOrder/page?${params}`)
    const json = await res.json()
    if (json.code === 1 && json.data) {
      orders.value = (json.data.records ?? []).map((d: any) => ({
        id:          d.id,
        orderNo:     d.orderNo ?? '',
        plateNo:     d.plateNumber ?? '',
        payStatus:   String(d.status ?? 1),
        totalAmount: String(d.totalAmount ?? '0.00'),
        createTime:  d.createTime ?? '',
        items:       (d.items ?? []).map((i: any) => i.itemName ?? i.name ?? ''),
      }))
    }
  } catch (e) {
    console.error('加载工单列表失败', e)
    showFailToast('加载列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => loadOrders())

// 切换 Tab 或搜索时重新加载
watch([activeTab, keyword], () => loadOrders())

const filteredOrders = computed(() => {
  return orders.value.filter(o => {
    const matchTab = activeTab.value === 'all' || o.payStatus === activeTab.value
    const matchKeyword = !keyword.value || o.plateNo.includes(keyword.value)
    return matchTab && matchKeyword
  })
})

const payStatusLabel = (status: string) => {
  const map: Record<string, string> = { '1': '未收款', '2': '挂账', '3': '已收款' }
  return map[status] || '未知'
}

const payBadgeClass = (status: string) => {
  return { 'badge-unpaid': status === '1', 'badge-pending': status === '2', 'badge-paid': status === '3' }
}

// 收款状态全量，顺序固定
const allStatuses = [
  { label: '未收款', value: '1' },
  { label: '挂账',   value: '2' },
  { label: '收款',   value: '3' },
]

// 返回当前状态以外的两个状态
const getOtherStatuses = (status: string) =>
  allStatuses.filter(s => s.value !== status)

const goDetail = (order: any) => {
  router.push({
    path: `/work-order/detail/${order.id}`,
    state: { order },
  })
}

const goBack = () => {
  router.push('/home')
}

const onChangeStatus = async (order: any, status: string) => {
  try {
    await fetch(`/api/workOrder/status?orderNo=${order.orderNo ?? ''}&status=${status}`, { method: 'PUT' })
    order.payStatus = status
  } catch (e) {
    showFailToast('修改状态失败')
  }
}
</script>

<style scoped>
.work-order-list-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 80px;
}

.brand-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 16px;
  background: #fff;
}
.brand-left { display: flex; align-items: center; gap: 6px; }
.brand-icon {
  width: 26px; height: 26px; background: #FF6600; color: #fff;
  font-size: 11px; font-weight: 900; border-radius: 5px;
  display: flex; align-items: center; justify-content: center;
}
.brand-name { font-size: 14px; font-weight: 700; color: #FF6600; }
.download-app { font-size: 13px; color: #4a90e2; text-decoration: none; }

.page-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
}
.page-title { font-size: 17px; font-weight: 600; color: #333; }
.back-btn {
  width: 32px; height: 32px;
  border-radius: 50%;
  background: rgba(0,0,0,0.08);
  display: flex; align-items: center; justify-content: center;
  font-size: 22px; font-weight: 700; color: #333;
  cursor: pointer; flex-shrink: 0;
  user-select: none;
}

.expire-bar {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 16px;
  background: #fdf6e7;
  font-size: 13px;
  color: #b08a3e;
}
.renew-link { margin-left: auto; color: #4a90e2; font-size: 13px; display: flex; align-items: center; gap: 2px; }

.search-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 10px 16px;
  padding: 10px 14px;
  background: #fff;
  border-radius: 8px;
}
.search-input {
  flex: 1; border: none; outline: none;
  font-size: 14px; color: #333; background: transparent;
}
.search-input::placeholder { color: #bbb; }

.status-tabs {
  display: flex;
  background: #fff;
  padding: 0 16px;
  margin-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}
.tab-item {
  flex: 1; text-align: center; padding: 12px 0;
  font-size: 14px; color: #666;
  border-bottom: 2px solid transparent;
}
.tab-item.active {
  color: #FF6600;
  border-bottom-color: #FF6600;
  font-weight: 600;
}

.order-list { padding: 0 16px; }

.order-card {
  background: #fff;
  border-radius: 10px;
  padding: 16px;
  margin-bottom: 12px;
}
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}
.card-header-left { display: flex; align-items: center; gap: 8px; }
.plate-no { font-size: 18px; font-weight: 700; color: #222; }
.pay-badge {
  font-size: 11px; padding: 2px 6px;
  border-radius: 3px; font-weight: 600;
}
.badge-unpaid { background: #e8f0fe; color: #1a73e8; }
.badge-pending { background: #fff3e0; color: #f57c00; }
.badge-paid   { background: #e8f5e9; color: #388e3c; }
.total-amount { font-size: 18px; font-weight: 700; color: #e53935; }

.card-create-time { font-size: 12px; color: #999; margin-bottom: 10px; }

.card-service {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #666;
  margin-bottom: 4px;
}
.service-count { color: #999; }
.card-service-items { font-size: 14px; color: #333; margin-bottom: 14px; }

.card-actions { display: flex; gap: 10px; justify-content: flex-end; }
.btn-status-left {
  padding: 8px 20px; border: 1px solid #e0e0e0;
  border-radius: 6px; background: #fff;
  font-size: 14px; color: #333; cursor: pointer;
}
.btn-status-right {
  padding: 8px 20px; border: none;
  border-radius: 6px; background: #FF6600;
  font-size: 14px; color: #fff; cursor: pointer; font-weight: 600;
}

.list-end { text-align: center; color: #bbb; font-size: 13px; padding: 16px 0; }

.bottom-bar {
  position: fixed; bottom: 0; left: 0; right: 0;
  max-width: 480px; margin: 0 auto;
  padding: 12px 16px;
  background: #fff;
  box-shadow: 0 -1px 8px rgba(0,0,0,0.08);
}
.btn-submit {
  width: 100%; height: 46px; border: none;
  border-radius: 8px; background: #FF6600;
  font-size: 16px; font-weight: 600; color: #fff; cursor: pointer;
}
</style>
