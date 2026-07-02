<template>
  <div class="work-order-detail-page">
    <!-- 品牌栏 -->
    <div class="brand-bar">
      <div class="brand-left">
        <span class="brand-icon">F6</span>
        <span class="brand-name">F6智慧门店</span>
      </div>
      <a class="download-app">下载 App</a>
    </div>

    <!-- 蓝色车辆信息区 -->
    <div class="vehicle-section">
      <!-- 页面标题 -->
      <div class="section-header">
        <span class="back-btn" @click.stop="$router.push('/work-order/list')">&#8249;</span>
        <span class="section-title">工单详情</span>
      </div>

      <!-- 车牌号展示 -->
      <div class="plate-area">
        <div class="plate-label">车牌号</div>
        <div class="plate-cells">
          <div v-for="(char, idx) in plateChars" :key="idx"
               class="plate-cell"
               :class="{ 'plate-cell-new-energy': idx === 7 }">
            {{ idx === 7 ? '新能源' : char }}
          </div>
        </div>
      </div>

      <!-- 车主信息 -->
      <div class="info-row">
        <div class="info-item">
          <span class="info-label">车主姓名</span>
          <span class="info-value">{{ order.ownerName || '暂无' }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">手机号</span>
          <span class="info-value">{{ order.phone || '暂无' }}</span>
        </div>
      </div>
      <div class="info-row-single">
        <span class="info-label">VIN码</span>
        <span class="info-value-muted">{{ order.vinCode || '暂无' }}</span>
      </div>
      <div class="info-row-single">
        <span class="info-label">车型</span>
        <span class="info-value-muted">{{ order.carModel || '暂无' }}</span>
      </div>
      <div class="info-row-single mileage-row">
        <span class="info-label">公里数</span>
        <span class="info-value-muted">{{ order.mileage || '暂无' }}</span>
        <span class="km-unit">KM</span>
      </div>
    </div>

    <!-- 维保项目 -->
    <div class="maintenance-section">
      <div class="maintenance-title">维保项目</div>
      <div v-for="(item, idx) in order.items" :key="idx" class="maintenance-item">
        <div class="item-index">{{ idx + 1 }}</div>
        <div class="item-info">
          <div class="item-name">{{ item.name }}</div>
          <div class="item-price">¥ {{ item.price }}</div>
        </div>
        <div class="item-qty">x{{ item.qty }}</div>
      </div>
    </div>

    <!-- 备注 -->
    <div class="remark-section">
      <div class="remark-title">备注</div>
      <textarea
        v-model="order.remark"
        class="remark-textarea"
        placeholder="请输入备注"
        rows="3"
      />
    </div>

    <!-- 底部合计栏 -->
    <div class="bottom-bar">
      <div class="bottom-summary">
        <span class="summary-total">合计：<em>¥ {{ totalAmount }}</em></span>
        <span class="summary-divider">|</span>
        <span class="summary-status">
          工单状态：<em :class="payStatusClass">{{ payStatusLabel }}</em>
        </span>
        <span class="send-to-owner" @click="onSendToOwner">
          <van-icon name="chat-o" color="#07c160" size="16" />
          发给车主 <van-icon name="arrow" size="12" color="#666" />
        </span>
      </div>
      <div class="bottom-actions">
        <button class="btn-delete" @click="showDeleteConfirm = true">删除工单</button>
        <button class="btn-edit" @click="goEdit">修改工单</button>
        <!-- 收款状态双按钮：排除当前状态，展示另外两种，顺序固定：未收款->挂账->收款，左白右橙 -->
        <button class="btn-status-left" @click="changePayStatus(otherStatuses[0].value)">{{ otherStatuses[0].label }}</button>
        <button class="btn-status-right" @click="changePayStatus(otherStatuses[1].value)">{{ otherStatuses[1].label }}</button>
      </div>
    </div>

    <!-- 删除确认弹窗 -->
    <Teleport to="body">
      <div v-if="showDeleteConfirm" class="popup-mask" @click.self="showDeleteConfirm = false">
        <div class="popup-panel confirm-panel">
          <div class="dialog-header">
            <span class="dialog-title">提示</span>
            <span class="dialog-close" @click="showDeleteConfirm = false">×</span>
          </div>
          <div class="confirm-message">是否确定删除当前工单？</div>
          <div class="dialog-actions">
            <button class="btn-cancel" @click="showDeleteConfirm = false">取消</button>
            <button class="btn-save" @click="onDeleteConfirm">确定删除</button>
          </div>
        </div>
      </div>
    </Teleport>

  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showFailToast, showSuccessToast, showLoadingToast, closeToast } from 'vant'
import 'vant/es/toast/style'

const route = useRoute()
const router = useRouter()

const showDeleteConfirm = ref(false)

// 从路由 state 读取工单数据（由编辑页/列表页传入）
const stateOrder = (history.state?.order ?? null) as null | {
  id?: number;
  plateNo: string; ownerName: string; phone: string;
  vinCode: string; carModel: string; mileage: string;
  payStatus: string; remark: string;
  items: { name: string; price: string; qty: number }[]
}

// 如果没有 state，尝试从后端 API 加载
const order = ref({
  id:        stateOrder?.id        ?? Number(route.params.id) ?? 0,
  plateNo:   stateOrder?.plateNo   ?? '',
  ownerName: stateOrder?.ownerName ?? '',
  phone:     stateOrder?.phone     ?? '',
  vinCode:   stateOrder?.vinCode   ?? '',
  carModel:  stateOrder?.carModel  ?? '',
  mileage:   stateOrder?.mileage   ?? '',
  payStatus: stateOrder?.payStatus ?? '1',
  remark:    stateOrder?.remark    ?? '',
  items:     stateOrder ? JSON.parse(JSON.stringify(stateOrder.items)) : [] as { name: string; price: string; qty: number }[],
})

// 无 state 时从后端加载详情
onMounted(async () => {
  if (!stateOrder && order.value.id) {
    try {
      const res  = await fetch(`/api/workOrder/${order.value.id}`)
      const json = await res.json()
      if (json.code === 1 && json.data) {
        const d = json.data
        order.value = {
          id:        d.id,
          plateNo:   d.plateNumber ?? '',
          ownerName: d.ownerName   ?? '',
          phone:     d.phone       ?? '',
          vinCode:   d.vinCode     ?? '',
          carModel:  d.carModel    ?? '',
          mileage:   d.mileage     ?? '',
          payStatus: String(d.status ?? 1),
          remark:    d.remark      ?? '',
          items: (d.items ?? []).map((i: any) => ({
            name:  i.itemName,
            price: String(i.unitPrice ?? 0),
            qty:   i.quantity ?? 1,
          })),
        }
      }
    } catch (e) {
      console.error('加载工单详情失败', e)
      showFailToast('加载详情失败')
    }
  }
})

// 收款状态全量，顺序固定
const allStatuses = [
  { label: '未收款', value: '1' },
  { label: '挂账',   value: '2' },
  { label: '收款',   value: '3' },
]

// 始终展示当前不处于的两种状态
const otherStatuses = computed(() =>
  allStatuses.filter(s => s.value !== order.value.payStatus)
)

const changePayStatus = async (status: string) => {
  try {
    // 调用后端修改收款状态
    await fetch(`/api/workOrder/status?orderNo=${(order.value as any).orderNo ?? ''}&status=${status}`, { method: 'PUT' })
    order.value.payStatus = status
  } catch (e) {
    showFailToast('修改状态失败')
  }
}


// 将车牌拆分为单个字符数组，不足8位补空
const plateChars = computed(() => {
  const chars = order.value.plateNo.split('')
  while (chars.length < 8) chars.push('')
  return chars
})

const totalAmount = computed(() =>
  order.value.items.reduce((sum, item) => sum + parseFloat(item.price) * item.qty, 0).toFixed(2)
)

const payStatusLabel = computed(() => {
  const map: Record<string, string> = { '1': '未收款', '2': '挂账', '3': '已收款' }
  return map[order.value.payStatus] || '未知'
})

const payStatusClass = computed(() => ({
  'status-unpaid': order.value.payStatus === '1',
  'status-pending': order.value.payStatus === '2',
  'status-paid':   order.value.payStatus === '3',
}))

const onSendToOwner = () => {
  console.log('发给车主')
}

const goEdit = () => {
  router.push({
    name: 'WorkOrderEdit',
    params: { id: order.value.id },
    state: { order: JSON.parse(JSON.stringify(order.value)) },
  })
}

const onDeleteConfirm = async () => {
  showDeleteConfirm.value = false
  showLoadingToast({ message: '删除中...', forbidClick: true })
  try {
    const res  = await fetch(`/api/workOrder/${order.value.id}`, { method: 'DELETE' })
    const json = await res.json()
    closeToast()
    if (json.code === 1) {
      showSuccessToast('删除成功')
      setTimeout(() => router.push('/work-order/list'), 800)
    } else {
      showFailToast(json.msg || '删除失败')
    }
  } catch (e) {
    closeToast()
    showFailToast('网络错误，请重试')
  }
}
</script>

<style>
/* 删除确认弹窗（Teleport 到 body，不能 scoped） */
.popup-mask {
  position: fixed; inset: 0; z-index: 2000;
  background: rgba(0,0,0,0.5);
  display: flex; align-items: center; justify-content: center;
}
.confirm-panel {
  width: 80% !important; border-radius: 12px !important; padding-bottom: 16px;
}
.confirm-message {
  padding: 16px 16px 8px; font-size: 14px; color: #666; line-height: 1.6;
}
.popup-panel {
  width: 100%; background: #fff;
  border-radius: 16px 16px 0 0;
  padding-bottom: 34px;
  animation: slideUp 0.25s ease;
}
@keyframes slideUp {
  from { transform: translateY(100%); } to { transform: translateY(0); }
}
.dialog-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 18px 16px 14px; border-bottom: 1px solid #f0f0f0;
}
.dialog-title { font-size: 16px; font-weight: 700; color: #222; }
.dialog-close { font-size: 22px; color: #999; cursor: pointer; line-height: 1; padding: 0 4px; }
.dialog-actions { display: flex; gap: 12px; padding: 20px 16px 0; }
.btn-cancel {
  flex: 1; height: 46px; border: 1px solid #e0e0e0;
  border-radius: 8px; background: #fff; font-size: 15px; color: #333; cursor: pointer;
}
.btn-save {
  flex: 1; height: 46px; border: none;
  border-radius: 8px; background: #FF6600;
  font-size: 15px; font-weight: 600; color: #fff; cursor: pointer;
}
</style>

<style scoped>
.work-order-detail-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 130px;
}

/* 品牌栏 */
.brand-bar {
  display: flex; align-items: center; justify-content: space-between;
  padding: 10px 16px; background: #fff;
}
.brand-left { display: flex; align-items: center; gap: 6px; }
.brand-icon {
  width: 26px; height: 26px; background: #FF6600; color: #fff;
  font-size: 11px; font-weight: 900; border-radius: 5px;
  display: flex; align-items: center; justify-content: center;
}
.brand-name { font-size: 14px; font-weight: 700; color: #FF6600; }
.download-app { font-size: 13px; color: #4a90e2; }

/* 蓝色车辆信息区 */
.vehicle-section {
  background: #1976D2;
  padding: 0 16px 20px;
  color: #fff;
}
.section-header {
  display: flex; align-items: center; gap: 12px;
  padding: 14px 0 10px;
}
.back-btn {
  width: 32px; height: 32px;
  border-radius: 50%;
  background: rgba(255,255,255,0.25);
  display: flex; align-items: center; justify-content: center;
  font-size: 22px; font-weight: 700; color: #fff;
  cursor: pointer; flex-shrink: 0;
  user-select: none;
  position: relative; z-index: 10;
}
.section-title { font-size: 17px; font-weight: 600; flex: 1; text-align: center; margin-right: 32px; }

/* 车牌号 */
.plate-area { margin-bottom: 16px; }
.plate-label { font-size: 16px; font-weight: 700; margin-bottom: 10px; }
.plate-cells { display: flex; gap: 6px; }
.plate-cell {
  width: 36px; height: 38px;
  border: 1.5px solid rgba(255,255,255,0.7);
  border-radius: 6px;
  display: flex; align-items: center; justify-content: center;
  font-size: 16px; font-weight: 700; color: #fff;
}
.plate-cell-new-energy {
  border-color: #00c853;
  color: #00c853;
  font-size: 9px;
  font-weight: 400;
}

/* 车主信息行 */
.info-row {
  display: flex; justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid rgba(255,255,255,0.2);
}
.info-item { display: flex; align-items: center; gap: 10px; }
.info-label { font-size: 14px; color: rgba(255,255,255,0.8); }
.info-value { font-size: 14px; color: #fff; }
.info-row-single {
  display: flex; align-items: center; gap: 14px;
  padding: 12px 0;
  border-bottom: 1px solid rgba(255,255,255,0.15);
}
.info-value-muted { font-size: 14px; color: rgba(255,255,255,0.7); }
.mileage-row { position: relative; }
.km-unit { margin-left: auto; font-size: 13px; color: rgba(255,255,255,0.7); }

/* 维保项目 */
.maintenance-section {
  background: #fff;
  margin: 0;
  padding: 16px;
}
.maintenance-title { font-size: 16px; font-weight: 700; margin-bottom: 12px; color: #222; }
.maintenance-item {
  display: flex; align-items: center; gap: 12px;
  background: #f8f8f8; border-radius: 8px;
  padding: 14px 12px; margin-bottom: 10px;
}
.item-index {
  width: 32px; height: 32px; background: #e0e0e0; border-radius: 6px;
  display: flex; align-items: center; justify-content: center;
  font-size: 14px; color: #999; font-weight: 600; flex-shrink: 0;
}
.item-info { flex: 1; }
.item-name { font-size: 15px; font-weight: 600; color: #222; margin-bottom: 4px; }
.item-price { font-size: 14px; color: #e53935; font-weight: 600; }
.item-qty { font-size: 14px; color: #e53935; font-weight: 700; }

/* 备注 */
.remark-section { background: #fff; margin-top: 10px; padding: 16px; }
.remark-title { font-size: 15px; font-weight: 700; color: #222; margin-bottom: 8px; }
.remark-textarea {
  width: 100%; box-sizing: border-box;
  border: 1px solid #e0e0e0; border-radius: 6px;
  padding: 10px 12px; font-size: 14px; color: #333;
  resize: none; outline: none; line-height: 1.6;
  font-family: inherit;
}
.remark-textarea::placeholder { color: #bbb; }

/* 底部 */
.bottom-bar {
  position: fixed; bottom: 0; left: 0; right: 0;
  max-width: 480px; margin: 0 auto;
  background: #fff;
  box-shadow: 0 -1px 8px rgba(0,0,0,0.1);
}
.bottom-summary {
  display: flex; align-items: center; gap: 10px;
  padding: 10px 16px; border-bottom: 1px solid #f0f0f0;
  font-size: 13px; color: #666;
}
.summary-total em { color: #e53935; font-style: normal; font-weight: 700; font-size: 16px; }
.summary-divider { color: #e0e0e0; }
.status-unpaid { color: #e53935 !important; font-style: normal; font-weight: 600; }
.status-pending { color: #f57c00 !important; font-style: normal; font-weight: 600; }
.status-paid    { color: #388e3c !important; font-style: normal; font-weight: 600; }
.send-to-owner {
  margin-left: auto; display: flex; align-items: center; gap: 3px;
  font-size: 13px; color: #666; cursor: pointer;
}

.bottom-actions { display: flex; }
.btn-delete, .btn-edit {
  flex: 1; height: 48px; border: none;
  background: #fff; font-size: 15px; color: #333; cursor: pointer;
  border-right: 1px solid #f0f0f0;
}
/* 收款状态：左白按钮 */
.btn-status-left {
  flex: 1; height: 48px; border: none;
  background: #fff; font-size: 15px; color: #333; cursor: pointer;
  border-right: 1px solid #f0f0f0;
}
/* 收款状态：右橙按钮 */
.btn-status-right {
  flex: 1; height: 48px; border: none;
  background: #FF6600; font-size: 15px;
  font-weight: 600; color: #fff; cursor: pointer;
}
</style>
