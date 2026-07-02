<template>
  <div class="member-card-page">

    <!-- 顶部导航 -->
    <div class="top-nav">
      <span class="back-btn" @click="router.back()">&#8249;</span>
      <span class="nav-title">查卡</span>
      <span></span>
    </div>

    <!-- 系统到期提示 -->
    <div class="expire-bar">
      <span class="expire-info">&#9432; 系统到期日：2027-06-25</span>
      <span class="renew-btn">去续约 &gt;</span>
    </div>

    <!-- 搜索框 -->
    <div class="search-wrap">
      <span class="search-icon">&#128269;</span>
      <input
        v-model="keyword"
        class="search-input"
        placeholder="输入手机号/车牌号查询"
        @input="onSearch"
      />
      <span class="scan-icon">&#9645;</span>
    </div>

    <!-- 卡类型 Tab -->
    <div class="tab-bar">
      <div
        v-for="tab in tabs"
        :key="tab.value"
        class="tab-item"
        :class="{ active: activeTab === tab.value }"
        @click="switchTab(tab.value)"
      >{{ tab.label }}</div>
    </div>

    <!-- 仅看可用 -->
    <div class="filter-row">
      <label class="only-available-label">
        <span
          class="toggle-circle"
          :class="{ 'toggle-on': onlyAvailable }"
          @click="onlyAvailable = !onlyAvailable; loadCards()"
        ></span>
        <span class="toggle-text">仅看可用</span>
      </label>
    </div>

    <!-- 卡列表 -->
    <div class="card-list">
      <div
        v-for="card in cards"
        :key="card.id"
        class="card-item"
        :class="[cardClass(card), { 'card-used': !card.available }]"
      >
        <!-- 卡头部 -->
        <div class="card-header" :class="headerClass(card)">
          <div class="card-header-left">
            <span class="card-type-badge" :class="badgeClass(card)">{{ typeLabel(card.cardType) }}</span>
            <span class="card-name">{{ card.cardName }}</span>
          </div>
          <div class="card-header-right">
            <!-- 计次卡：剩余次数 / 已用完 -->
            <template v-if="card.cardType === 1">
              <span v-if="card.available">剩余 {{ card.remainTimes }}次</span>
              <span v-else class="used-stamp">已用完</span>
            </template>
            <!-- 年卡：有效期 / 已过期 -->
            <template v-else-if="card.cardType === 2">
              <span v-if="card.available">有效期 {{ formatDate(card.expireDate) }}</span>
              <span v-else class="used-stamp">已过期</span>
            </template>
            <!-- 储值卡：余额 -->
            <template v-else>
              <span>余额 ¥{{ card.balance }}</span>
            </template>
          </div>
        </div>

        <!-- 卡详情 -->
        <div class="card-body">
          <div class="card-info-grid">
            <div class="info-row">
              <span class="info-label">手机号：</span>
              <span class="info-val">{{ card.phone }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">车主姓名：</span>
              <span class="info-val">{{ card.ownerName }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">车牌号：</span>
              <span class="info-val">{{ card.plateNumber }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">开卡日期：</span>
              <span class="info-val">{{ formatDateTime(card.createTime) }}</span>
            </div>
            <div class="info-row info-full">
              <span class="info-label">备注：</span>
              <span class="info-val">{{ card.remark || '-' }}</span>
            </div>
          </div>

          <!-- 操作按钮 -->
          <div v-if="card.available" class="card-actions">
            <!-- 储值卡：充值 + 扣卡 -->
            <template v-if="card.cardType === 3">
              <button class="btn-outline" @click="onRecharge(card)">充值</button>
              <button class="btn-primary" @click="onDeductBalance(card)">扣卡</button>
            </template>
            <!-- 计次卡 / 年卡：扣卡 -->
            <template v-else>
              <button class="btn-primary" @click="onDeduct(card)">扣卡</button>
            </template>
          </div>
          <!-- 已用完：再开一张 -->
          <div v-else class="card-actions">
            <button class="btn-outline-dark" @click="onCreateAgain(card)">再开一张</button>
          </div>
        </div>
      </div>

      <div v-if="cards.length === 0 && !loading" class="empty-tip">暂无数据</div>
      <div v-if="cards.length > 0 && !hasMore" class="bottom-tip">已经到底了</div>
    </div>

    <!-- 底部开卡按钮 -->
    <div class="bottom-bar">
      <button class="btn-open-card" @click="onOpenCard">开卡</button>
    </div>

    <!-- 计次卡扣卡弹窗 -->
    <Teleport to="body">
      <div v-if="showDeductCountDialog" class="count-popup-mask">
        <div class="count-popup-panel">
          <div class="count-dialog-header">
            <span class="count-dialog-title">扣卡</span>
            <span class="count-dialog-close" @click="showDeductCountDialog = false">×</span>
          </div>
          <div class="count-dialog-body">
            <div class="count-row">
              <span class="count-row-label">当前可用</span>
              <span class="count-row-val">{{ currentCard?.remainTimes }}次</span>
            </div>
            <div class="count-row required-row">
              <span class="count-row-label"><span class="required-star">*</span>本次扣除</span>
              <div class="count-input-wrap">
                <input v-model.number="deductTimes" type="number" min="1" class="count-num-input" />
                <span class="count-unit">次</span>
              </div>
            </div>
            <div class="count-remark-wrap">
              <input v-model="deductRemark" class="count-remark-input" placeholder="请输入备注信息" maxlength="100" />
              <span class="count-remark-len">{{ deductRemark.length }}/100</span>
            </div>
          </div>
          <div class="count-dialog-actions">
            <button class="count-btn-cancel" @click="showDeductCountDialog = false">取消</button>
            <button class="count-btn-confirm" @click="confirmDeductCount">确定</button>
          </div>
        </div>
      </div>
    </Teleport>

    <!-- 储值卡扣款输入弹窗 -->
    <Teleport to="body">
      <div v-if="showDeductDialog" class="popup-mask" @click.self="showDeductDialog = false">
        <div class="popup-panel dialog-panel">
          <div class="dialog-header">
            <span class="dialog-title">储值卡扣款</span>
            <span class="dialog-close" @click="showDeductDialog = false">×</span>
          </div>
          <div class="dialog-body">
            <label class="dialog-label">扣款金额（元）</label>
            <input v-model="deductAmount" type="number" class="dialog-input" placeholder="请输入金额" />
          </div>
          <div class="dialog-actions">
            <button class="btn-cancel" @click="showDeductDialog = false">取消</button>
            <button class="btn-save" @click="confirmDeduct">确认扣款</button>
          </div>
        </div>
      </div>
    </Teleport>

    <!-- 储值卡充值输入弹窗 -->
    <Teleport to="body">
      <div v-if="showRechargeDialog" class="popup-mask" @click.self="showRechargeDialog = false">
        <div class="popup-panel dialog-panel">
          <div class="dialog-header">
            <span class="dialog-title">储值卡充值</span>
            <span class="dialog-close" @click="showRechargeDialog = false">×</span>
          </div>
          <div class="dialog-body">
            <label class="dialog-label">充值金额（元）</label>
            <input v-model="rechargeAmount" type="number" class="dialog-input" placeholder="请输入金额" />
          </div>
          <div class="dialog-actions">
            <button class="btn-cancel" @click="showRechargeDialog = false">取消</button>
            <button class="btn-save" @click="confirmRecharge">确认充值</button>
          </div>
        </div>
      </div>
    </Teleport>

    <!-- 开卡弹窗 -->
    <Teleport to="body">
      <div v-if="showOpenCard" class="popup-mask" @click.self="showOpenCard = false">
        <div class="popup-panel open-card-panel">
          <div class="dialog-header">
            <span class="dialog-title">开卡</span>
            <span class="dialog-close" @click="showOpenCard = false">×</span>
          </div>
          <div class="form-scroll">
            <div class="form-item">
              <label class="form-label">卡类型 <span class="required">*</span></label>
              <div class="type-selector">
                <span
                  v-for="t in cardTypes"
                  :key="t.value"
                  class="type-chip"
                  :class="{ 'type-chip-active': newCard.cardType === t.value }"
                  @click="newCard.cardType = t.value"
                >{{ t.label }}</span>
              </div>
            </div>
            <div class="form-item">
              <label class="form-label">卡名称 <span class="required">*</span></label>
              <input v-model="newCard.cardName" class="form-input" placeholder="如：SUV10次洗车" />
            </div>
            <div class="form-item">
              <label class="form-label">车主姓名</label>
              <input v-model="newCard.ownerName" class="form-input" placeholder="请输入车主姓名" />
            </div>
            <div class="form-item">
              <label class="form-label">手机号</label>
              <input v-model="newCard.phone" class="form-input" placeholder="请输入手机号" />
            </div>
            <div class="form-item">
              <label class="form-label">车牌号</label>
              <input v-model="newCard.plateNumber" class="form-input" placeholder="请输入车牌号" />
            </div>
            <!-- 计次卡：总次数 -->
            <div v-if="newCard.cardType === 1" class="form-item">
              <label class="form-label">总次数 <span class="required">*</span></label>
              <input v-model.number="newCard.totalTimes" type="number" class="form-input" placeholder="如：10" />
            </div>
            <!-- 年卡：有效期 -->
            <div v-if="newCard.cardType === 2" class="form-item">
              <label class="form-label">有效期截止日 <span class="required">*</span></label>
              <input v-model="newCard.expireDate" type="date" class="form-input" />
            </div>
            <!-- 储值卡：初始余额 -->
            <div v-if="newCard.cardType === 3" class="form-item">
              <label class="form-label">初始余额（元） <span class="required">*</span></label>
              <input v-model.number="newCard.balance" type="number" class="form-input" placeholder="如：500" />
            </div>
            <div class="form-item">
              <label class="form-label">备注</label>
              <input v-model="newCard.remark" class="form-input" placeholder="选填" />
            </div>
          </div>
          <div class="dialog-actions">
            <button class="btn-cancel" @click="showOpenCard = false">取消</button>
            <button class="btn-save" :disabled="submitting" @click="submitOpenCard">{{ submitting ? '提交中...' : '确认开卡' }}</button>
          </div>
        </div>
      </div>
    </Teleport>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showSuccessToast, showFailToast, showLoadingToast, closeToast } from 'vant'
import 'vant/es/toast/style'

const router = useRouter()

// ——— 状态 ———
const keyword        = ref('')
const activeTab      = ref(0)
const onlyAvailable  = ref(false)
const loading        = ref(false)
const hasMore        = ref(false)
const cards          = ref<any[]>([])
const submitting     = ref(false)

// 弹窗相关
const showDeductDialog  = ref(false)
const showDeductCountDialog = ref(false)
const showRechargeDialog = ref(false)
const showOpenCard       = ref(false)
const deductAmount       = ref('')
const deductTimes        = ref(1)
const deductRemark       = ref('')
const rechargeAmount     = ref('')
const currentCard        = ref<any>(null)

const newCard = ref({
  cardType:   1,
  cardName:   '',
  ownerName:  '',
  phone:      '',
  plateNumber:'',
  totalTimes: null as number | null,
  expireDate: '',
  balance:    null as number | null,
  remark:     '',
})

// ——— 静态数据 ———
const tabs = [
  { label: '全部',  value: 0 },
  { label: '计次卡', value: 1 },
  { label: '年卡',  value: 2 },
  { label: '储值卡', value: 3 },
]

const cardTypes = [
  { label: '计次卡', value: 1 },
  { label: '年卡',   value: 2 },
  { label: '储值卡', value: 3 },
]

// ——— 样式辅助 ———
const cardClass = (card: any) => {
  if (!card.available) return 'card-type-used'
  const map: Record<number, string> = { 1: 'card-type-count', 2: 'card-type-year', 3: 'card-type-stored' }
  return map[card.cardType] ?? ''
}
const headerClass = (card: any) => {
  if (!card.available) return 'header-used'
  const map: Record<number, string> = { 1: 'header-count', 2: 'header-year', 3: 'header-stored' }
  return map[card.cardType] ?? ''
}
const badgeClass = (card: any) => {
  const map: Record<number, string> = { 1: 'badge-count', 2: 'badge-year', 3: 'badge-stored' }
  return map[card.cardType] ?? ''
}
const typeLabel = (type: number) => {
  const map: Record<number, string> = { 1: '次', 2: '年', 3: '储' }
  return map[type] ?? ''
}

// ——— 日期格式化 ———
const formatDate = (val: string) => val ? val.replace(/-/g, '.') : ''
const formatDateTime = (val: string) => {
  if (!val) return ''
  return val.slice(0, 10).replace(/-/g, '.')
}

// ——— 数据加载 ———
let searchTimer: any = null
const onSearch = () => {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => loadCards(), 400)
}

const switchTab = (v: number) => {
  activeTab.value = v
  loadCards()
}

const loadCards = async () => {
  loading.value = true
  try {
    const params = new URLSearchParams()
    if (keyword.value)       params.set('keyword', keyword.value)
    if (activeTab.value > 0) params.set('cardType', String(activeTab.value))
    if (onlyAvailable.value) params.set('onlyAvailable', 'true')
    params.set('page', '1')
    params.set('pageSize', '50')

    const res  = await fetch(`/api/checkCard/page?${params}`)
    const json = await res.json()
    if (json.code === 1) {
      cards.value  = json.data.records ?? []
      hasMore.value = false
    } else {
      showFailToast(json.msg || '加载失败')
    }
  } catch (e) {
    showFailToast('网络错误')
  } finally {
    loading.value = false
  }
}

onMounted(() => loadCards())

// ——— 计次卡扣卡（弹窗） ———
const onDeduct = (card: any) => {
  currentCard.value  = card
  deductTimes.value  = 1
  deductRemark.value = ''
  showDeductCountDialog.value = true
}
const confirmDeductCount = async () => {
  const t = deductTimes.value
  if (!t || t < 1) { showFailToast('请输入有效次数'); return }
  if (t > (currentCard.value?.remainTimes ?? 0)) { showFailToast('扣除次数超过剩余次数'); return }
  showDeductCountDialog.value = false
  showLoadingToast({ message: '扣卡中...', forbidClick: true })
  try {
    const res  = await fetch(
      `/api/checkCard/deduct/${currentCard.value.id}?times=${t}`,
      { method: 'PUT' }
    )
    const json = await res.json()
    closeToast()
    if (json.code === 1) { showSuccessToast('扣卡成功'); loadCards() }
    else showFailToast(json.msg || '扣卡失败')
  } catch (e) {
    closeToast()
    showFailToast('网络错误')
  }
}

// ——— 储值卡扣款 ———
const onDeductBalance = (card: any) => {
  currentCard.value  = card
  deductAmount.value = ''
  showDeductDialog.value = true
}
const confirmDeduct = async () => {
  const amt = parseFloat(deductAmount.value)
  if (!amt || amt <= 0) { showFailToast('请输入有效金额'); return }
  if (amt > (currentCard.value?.balance ?? 0)) { showFailToast('余额不足'); return }
  showDeductDialog.value = false
  showLoadingToast({ message: '扣款中...', forbidClick: true })
  try {
    const res  = await fetch(
      `/api/checkCard/deductBalance/${currentCard.value.id}?amount=${amt}`,
      { method: 'PUT' }
    )
    const json = await res.json()
    closeToast()
    if (json.code === 1) { showSuccessToast('扣款成功'); loadCards() }
    else showFailToast(json.msg || '扣款失败')
  } catch (e) {
    closeToast()
    showFailToast('网络错误')
  }
}

// ——— 储值卡充值 ———
const onRecharge = (card: any) => {
  currentCard.value    = card
  rechargeAmount.value = ''
  showRechargeDialog.value = true
}
const confirmRecharge = async () => {
  const amt = parseFloat(rechargeAmount.value)
  if (!amt || amt <= 0) { showFailToast('请输入有效金额'); return }
  showRechargeDialog.value = false
  showLoadingToast({ message: '充值中...', forbidClick: true })
  try {
    const res  = await fetch(
      `/api/checkCard/recharge/${currentCard.value.id}?amount=${amt}`,
      { method: 'PUT' }
    )
    const json = await res.json()
    closeToast()
    if (json.code === 1) { showSuccessToast('充值成功'); loadCards() }
    else showFailToast(json.msg || '充值失败')
  } catch (e) {
    closeToast()
    showFailToast('网络错误')
  }
}

// ——— 再开一张 ———
const onCreateAgain = (card: any) => {
  newCard.value = {
    cardType:    card.cardType,
    cardName:    card.cardName,
    ownerName:   card.ownerName,
    phone:       card.phone,
    plateNumber: card.plateNumber,
    totalTimes:  card.totalTimes,
    expireDate:  '',
    balance:     null,
    remark:      '',
  }
  showOpenCard.value = true
}

// ——— 开卡 ———
const onOpenCard = () => {
  newCard.value = { cardType: 1, cardName: '', ownerName: '', phone: '', plateNumber: '', totalTimes: null, expireDate: '', balance: null, remark: '' }
  showOpenCard.value = true
}
const submitOpenCard = async () => {
  if (!newCard.value.cardName) { showFailToast('请填写卡名称'); return }
  if (newCard.value.cardType === 1 && !newCard.value.totalTimes) { showFailToast('请填写总次数'); return }
  if (newCard.value.cardType === 2 && !newCard.value.expireDate) { showFailToast('请选择有效期'); return }
  if (newCard.value.cardType === 3 && !newCard.value.balance) { showFailToast('请填写初始余额'); return }

  submitting.value = true
  try {
    const body: any = { ...newCard.value }
    if (newCard.value.cardType === 3) body.balance = Number(newCard.value.balance)
    const res  = await fetch('/api/checkCard', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    })
    const json = await res.json()
    if (json.code === 1) {
      showSuccessToast('开卡成功')
      showOpenCard.value = false
      loadCards()
    } else {
      showFailToast(json.msg || '开卡失败')
    }
  } catch (e) {
    showFailToast('网络错误')
  } finally {
    submitting.value = false
  }
}
</script>

<style>
/* Teleport 弹窗 - 不能 scoped */
.popup-mask {
  position: fixed; inset: 0; z-index: 2000;
  background: rgba(0,0,0,0.5);
  display: flex; align-items: center; justify-content: center;
}
.dialog-panel {
  width: 85%;
  border-radius: 12px;
  background: #fff;
  overflow: hidden;
}
.open-card-panel {
  width: 90%;
  max-height: 85vh;
  border-radius: 12px;
  background: #fff;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.form-scroll {
  overflow-y: auto;
  flex: 1;
  padding: 0 16px;
}
.dialog-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 16px 16px 12px; border-bottom: 1px solid #f0f0f0;
}
.dialog-title { font-size: 16px; font-weight: 700; color: #222; }
.dialog-close  { font-size: 22px; color: #999; cursor: pointer; line-height: 1; padding: 0 4px; }
.dialog-body   { padding: 16px 16px 8px; }
.dialog-label  { font-size: 13px; color: #666; margin-bottom: 8px; display: block; }
.dialog-input  {
  width: 100%; height: 42px; border: 1px solid #e0e0e0;
  border-radius: 8px; padding: 0 12px; font-size: 14px;
  box-sizing: border-box;
}
.dialog-actions { display: flex; gap: 12px; padding: 16px; }
.btn-cancel {
  flex: 1; height: 44px; border: 1px solid #e0e0e0;
  border-radius: 8px; background: #fff; font-size: 15px; color: #333; cursor: pointer;
}
.btn-save {
  flex: 1; height: 44px; border: none;
  border-radius: 8px; background: #FF6600;
  font-size: 15px; font-weight: 600; color: #fff; cursor: pointer;
}
.btn-save:disabled { background: #ccc; cursor: not-allowed; }
.form-item { margin: 14px 0; }
.form-label { font-size: 13px; color: #444; margin-bottom: 6px; display: block; }
.form-label .required { color: #e74c3c; }
.form-input {
  width: 100%; height: 42px; border: 1px solid #e0e0e0;
  border-radius: 8px; padding: 0 12px; font-size: 14px; box-sizing: border-box;
}
.type-selector { display: flex; gap: 10px; flex-wrap: wrap; }
.type-chip {
  padding: 6px 18px; border: 1px solid #ddd;
  border-radius: 20px; font-size: 13px; cursor: pointer; color: #555;
}
.type-chip-active { border-color: #FF6600; background: #fff5ee; color: #FF6600; font-weight: 700; }
</style>

<style scoped>
.member-card-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 80px;
}

/* 顶部导航 */
.top-nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 48px;
  padding: 0 16px;
  background: #fff;
  position: sticky;
  top: 0;
  z-index: 100;
}
.back-btn {
  font-size: 28px;
  color: #333;
  cursor: pointer;
  line-height: 1;
  padding: 0 4px;
}
.nav-title { font-size: 16px; font-weight: 700; color: #222; }

/* 到期提示 */
.expire-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 16px;
  background: #fdf6ec;
  font-size: 12px;
  color: #a05b00;
}
.renew-btn { color: #4a90e2; font-size: 12px; cursor: pointer; }

/* 搜索 */
.search-wrap {
  display: flex;
  align-items: center;
  margin: 10px 16px;
  background: #fff;
  border-radius: 24px;
  padding: 0 14px;
  height: 40px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
}
.search-icon { color: #bbb; margin-right: 8px; font-size: 16px; }
.search-input { flex: 1; border: none; outline: none; font-size: 14px; background: transparent; }
.scan-icon { color: #bbb; font-size: 18px; cursor: pointer; }

/* Tab 切换 */
.tab-bar {
  display: flex;
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
}
.tab-item {
  flex: 1;
  text-align: center;
  padding: 12px 0;
  font-size: 14px;
  color: #666;
  cursor: pointer;
  position: relative;
}
.tab-item.active {
  color: #FF6600;
  font-weight: 700;
}
.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: 0; left: 20%; right: 20%;
  height: 2px;
  background: #FF6600;
  border-radius: 2px;
}

/* 仅看可用 */
.filter-row {
  display: flex;
  justify-content: flex-end;
  padding: 8px 16px 4px;
  background: #f5f5f5;
}
.only-available-label {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
}
.toggle-circle {
  width: 36px; height: 20px;
  border-radius: 10px;
  background: #d0d0d0;
  position: relative;
  transition: background 0.2s;
}
.toggle-circle::after {
  content: '';
  position: absolute;
  width: 16px; height: 16px;
  background: #fff;
  border-radius: 50%;
  top: 2px; left: 2px;
  transition: left 0.2s;
  box-shadow: 0 1px 3px rgba(0,0,0,0.2);
}
.toggle-circle.toggle-on {
  background: #FF6600;
}
.toggle-circle.toggle-on::after {
  left: 18px;
}
.toggle-text { font-size: 13px; color: #666; }

/* 卡片列表 */
.card-list { padding: 8px 12px; }
.card-item {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 14px;
  box-shadow: 0 1px 6px rgba(0,0,0,0.08);
}
.card-item.card-used { opacity: 0.85; }

/* 卡头部颜色 */
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  color: #fff;
  font-size: 15px;
  font-weight: 700;
  position: relative;
  overflow: hidden;
}
.header-count  { background: #3d8a4a; }
.header-year   { background: #1a9da3; }
.header-stored { background: #3a3ab5; }
.header-used   { background: #aaaaaa; }

/* 已用完印章 */
.used-stamp {
  border: 2px solid rgba(255,255,255,0.8);
  border-radius: 4px;
  padding: 2px 8px;
  font-size: 13px;
  font-weight: 700;
  opacity: 0.9;
  transform: rotate(-10deg);
  display: inline-block;
}

/* 卡类型 badge */
.card-type-badge {
  width: 22px; height: 22px;
  border-radius: 4px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 700;
  margin-right: 8px;
}
.badge-count  { background: rgba(255,255,255,0.25); color: #fff; }
.badge-year   { background: rgba(255,255,255,0.25); color: #fff; }
.badge-stored { background: rgba(255,255,255,0.25); color: #fff; }

.card-header-left { display: flex; align-items: center; }
.card-name { font-size: 15px; font-weight: 700; }

/* 卡体 */
.card-body {
  padding: 14px 16px 16px;
  position: relative;
}
.card-info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 6px 16px;
  margin-bottom: 14px;
}
.info-row { display: flex; align-items: center; gap: 2px; }
.info-full { grid-column: span 2; }
.info-label { font-size: 13px; color: #999; flex-shrink: 0; }
.info-val   { font-size: 13px; color: #333; }

/* 操作按钮 */
.card-actions {
  display: flex;
  gap: 10px;
}
.btn-primary {
  flex: 1; height: 42px;
  border: none; border-radius: 8px;
  background: #FF6600; color: #fff;
  font-size: 15px; font-weight: 600;
  cursor: pointer;
}
.btn-outline {
  flex: 1; height: 42px;
  border: 1px solid #e0e0e0; border-radius: 8px;
  background: #fff; color: #333;
  font-size: 15px; cursor: pointer;
}
.btn-outline-dark {
  flex: 1; height: 42px;
  border: 1px solid #ccc; border-radius: 8px;
  background: #fff; color: #666;
  font-size: 15px; cursor: pointer;
}

/* 底部 */
.bottom-bar {
  position: fixed;
  bottom: 0; left: 0; right: 0;
  background: #fff;
  padding: 10px 16px;
  padding-bottom: calc(10px + env(safe-area-inset-bottom));
  box-shadow: 0 -2px 8px rgba(0,0,0,0.08);
}
.btn-open-card {
  width: 100%; height: 48px;
  border: none; border-radius: 10px;
  background: #FF6600; color: #fff;
  font-size: 17px; font-weight: 700;
  cursor: pointer;
}

/* 计次卡扣卡弹窗 */
.count-popup-mask {
  position: fixed; inset: 0; z-index: 2000;
  background: rgba(0,0,0,0.5);
  display: flex; align-items: flex-end; justify-content: center;
}
.count-popup-panel {
  width: 100%; background: #fff;
  border-radius: 16px 16px 0 0;
  padding-bottom: calc(16px + env(safe-area-inset-bottom));
  animation: slideUp 0.25s ease;
}
@keyframes slideUp {
  from { transform: translateY(100%); } to { transform: translateY(0); }
}
.count-dialog-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 18px 20px 16px;
}
.count-dialog-title { font-size: 17px; font-weight: 700; color: #222; }
.count-dialog-close  { font-size: 24px; color: #999; cursor: pointer; line-height: 1; }
.count-dialog-body   { padding: 0 20px 16px; }
.count-row {
  display: flex; align-items: center;
  padding: 14px 0;
  border-bottom: 1px solid #f5f5f5;
  font-size: 15px; color: #333;
}
.count-row-label { width: 90px; color: #333; flex-shrink: 0; }
.count-row-val   { color: #333; font-size: 15px; }
.required-row    { }
.required-star   { color: #e74c3c; margin-right: 2px; }
.count-input-wrap { display: flex; align-items: center; gap: 6px; }
.count-num-input {
  width: 60px; height: 32px;
  border: none; border-bottom: 1px solid #999;
  text-align: center; font-size: 15px; color: #333;
  outline: none;
}
.count-unit { font-size: 14px; color: #666; }
.count-remark-wrap {
  position: relative;
  margin-top: 14px;
}
.count-remark-input {
  width: 100%; border: none; outline: none;
  font-size: 14px; color: #333;
  padding: 10px 0 6px;
  border-bottom: 1px solid #f0f0f0;
  box-sizing: border-box;
  background: transparent;
}
.count-remark-input::placeholder { color: #bbb; }
.count-remark-len {
  position: absolute; right: 0; bottom: 8px;
  font-size: 11px; color: #bbb;
}
.count-dialog-actions {
  display: flex; margin-top: 20px; padding: 0 20px;
  gap: 12px;
}
.count-btn-cancel {
  flex: 1; height: 46px;
  border: 1px solid #e0e0e0; border-radius: 8px;
  background: #fff; font-size: 16px; color: #333; cursor: pointer;
}
.count-btn-confirm {
  flex: 2; height: 46px;
  border: none; border-radius: 8px;
  background: #FF6600; color: #fff;
  font-size: 16px; font-weight: 700; cursor: pointer;
}

.empty-tip  { text-align: center; color: #ccc; padding: 40px 0; font-size: 14px; }
.bottom-tip { text-align: center; color: #ccc; padding: 16px 0; font-size: 12px; }
</style>
