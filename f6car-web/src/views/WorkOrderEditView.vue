<template>
  <div class="work-order-edit-page">
    <!-- 品牌栏 -->
    <div class="brand-bar">
      <div class="brand-left">
        <span class="brand-icon">F6</span>
        <span class="brand-name">F6智慧门店</span>
      </div>
      <a class="download-app">下载 App</a>
    </div>

    <!-- 蓝色车辆信息编辑区 -->
    <div class="vehicle-section">
      <div class="section-header">
        <span class="back-btn" @click.stop="onBack">&#8249;</span>
        <span class="section-title">{{ stateOrder ? '修改工单' : '接车开单' }}</span>
      </div>

      <!-- 车牌号 -->
      <div class="plate-area">
        <div class="plate-row-header">
          <span class="plate-label">车牌号</span>
          <button class="scan-plate-btn">
            <van-icon name="scan" size="14" color="#fff" />
            扫车牌
          </button>
        </div>
        <!-- 普通输入模式：点击自定义后显示 -->
        <template v-if="plateInputMode === 'text'">
          <input
            v-model="form.plateNo"
            class="plate-text-input"
            placeholder="请输入车牌"
            autofocus
          />
        </template>
        <!-- 小格子模式 -->
        <template v-else>
          <div class="plate-cells">
            <div
              v-for="(char, idx) in plateChars"
              :key="idx"
              class="plate-cell"
              :class="{
                'plate-cell-new-energy': idx === 7,
                'plate-cell-active': idx !== 7 && plateKeyboardVisible && activePlateIdx === idx
              }"
              @click="idx !== 7 ? openPlateKeyboard(idx) : undefined"
            >{{ idx === 7 ? '新能源' : char }}</div>
          </div>
        </template>
      </div>

      <!-- 车主信息 -->
      <div class="info-row">
        <div class="info-item">
          <span class="info-label">车主姓名</span>
          <input v-model="form.ownerName" class="info-input" placeholder="请输入" />
        </div>
        <div class="info-item">
          <span class="info-label">手机号</span>
          <input v-model="form.phone" class="info-input" placeholder="请输入" type="tel" />
        </div>
      </div>
      <div class="info-row-single">
        <span class="info-label">VIN码</span>
        <input v-model="form.vinCode" class="info-input" placeholder="请扫VIN码或填写" />
        <van-icon name="scan" size="18" color="rgba(255,255,255,0.7)" />
      </div>
      <div class="info-row-single">
        <span class="info-label">车型</span>
        <input v-model="form.carModel" class="info-input" placeholder="填写或扫VIN码后自动匹配车型" />
      </div>
      <div class="info-row-single">
        <span class="info-label">公里数</span>
        <input v-model="form.mileage" class="info-input" type="number" placeholder="请输入" />
        <span class="km-unit">KM</span>
      </div>
    </div>

    <!-- 维保项目编辑区 -->
    <div class="maintenance-section">
      <div class="maintenance-header">
        <span class="maintenance-title">维保项目</span>
        <span class="maintenance-hint">最多可添加50项</span>
      </div>

      <!-- 常用项目推荐 Tag -->
      <div class="recommend-header">
        <span class="recommend-label">常用项目推荐</span>
        <a class="custom-link" @click="$router.push('/work-order/custom-items')">自定义</a>
      </div>
      <div class="recommend-tags">
        <div
          v-for="tag in recommendItems"
          :key="tag.name"
          class="recommend-tag"
          :class="{ selected: tag.selected }"
          @click="toggleTag(tag)"
        >
          <span>{{ tag.name }}</span>
          <van-icon v-if="tag.selected" name="cross" size="10" color="#FF6600" class="tag-close" />
        </div>
      </div>

      <!-- 已选维保项目列表 -->
      <div v-for="(item, idx) in form.items" :key="idx" class="maintenance-item">
        <div class="item-index">{{ (idx as number) + 1 }}</div>
        <div class="item-info">
          <div class="item-name-row">
            <span class="item-name">{{ item.name }}</span>
            <div class="item-ops">
              <a class="op-link" @click="removeItem(idx as number)">删除</a>
            </div>
          </div>
          <div class="item-price-row">
            <span class="item-price">¥ {{ item.price }}</span>
            <div class="qty-control">
              <button class="qty-btn" @click="changeQty(idx as number, -1)">-</button>
              <span class="qty-value">{{ item.qty }}</span>
              <button class="qty-btn" @click="changeQty(idx as number, 1)">+</button>
            </div>
          </div>
        </div>
      </div>

      <!-- 添加项目 -->
      <div class="add-item-btn" @click="onAddItem">
        <van-icon name="plus" size="14" color="#4a90e2" />
        <span>添加项目</span>
      </div>
    </div>

    <!-- 备注 -->
    <div class="remark-section">
      <div class="remark-title">备注</div>
      <textarea
        v-model="form.remark"
        class="remark-textarea"
        placeholder="请输入备注"
        rows="3"
      />
      <!-- 图片上传占位 -->
      <div class="upload-area">
        <van-icon name="plus" size="24" color="#ccc" />
      </div>
    </div>

    <!-- 底部合计与确认 -->
    <div class="bottom-bar">
      <div class="bottom-summary">
        <span>合计：<em>¥ {{ totalAmount }}</em></span>
        <span class="summary-status">工单状态：<em class="status-unpaid">{{ payStatusLabel }}</em></span>
      </div>
      <button class="btn-submit" :disabled="submitting" @click="onSubmit">{{ submitting ? '提交中...' : (stateOrder ? '确认修改' : '确认开单') }}</button>
    </div>

  </div>

  <!-- 返回确认弹窗 -->
  <Teleport to="body">
    <div v-if="showBackConfirm" class="popup-mask" @click.self="showBackConfirm = false">
      <div class="popup-panel confirm-panel">
        <div class="dialog-header">
          <span class="dialog-title">提示</span>
          <span class="dialog-close" @click="showBackConfirm = false">×</span>
        </div>
        <div class="confirm-message">确定返回后，页面修改内容将不会保存</div>
        <div class="dialog-actions">
          <button class="btn-cancel" @click="showBackConfirm = false">取消</button>
          <button class="btn-save" @click="confirmBack">确定返回</button>
        </div>
      </div>
    </div>
  </Teleport>

  <!-- 添加项目弹窗（Teleport 到 body，避免被父容器裁剪） -->
  <Teleport to="body">
    <div v-if="showItemDialog" class="popup-mask" @click.self="showItemDialog = false">
      <div class="popup-panel">
        <div class="dialog-header">
          <span class="dialog-title">编辑项目</span>
          <span class="dialog-close" @click="showItemDialog = false">×</span>
        </div>
        <div class="dialog-field">
          <label class="field-label">项目名称</label>
          <input v-model="itemForm.name" class="field-input" placeholder="请输入" />
        </div>
        <div class="dialog-field">
          <label class="field-label">项目价格</label>
          <input v-model="itemForm.price" class="field-input" type="number" placeholder="请输入" />
        </div>
        <div class="dialog-actions">
          <button class="btn-cancel" @click="showItemDialog = false">取消</button>
          <button
            class="btn-save"
            :class="{ disabled: !itemForm.name.trim() || !itemForm.price }"
            @click="confirmItemDialog"
          >保存</button>
        </div>
      </div>
    </div>
  </Teleport>

  <!-- 车牌省份键盘（Teleport 到 body） -->
  <Teleport to="body">
    <div v-if="plateKeyboardVisible" class="popup-mask" @click.self="confirmPlateKeyboard">
      <div class="popup-panel plate-keyboard-panel">
        <!-- 预览车牌格子 -->
        <div class="plate-kb-preview">
          <div
            v-for="(char, idx) in plateChars"
            :key="idx"
            class="plate-kb-cell"
            :class="{ active: activePlateIdx === idx, 'new-energy': idx === 7 }"
            @click="idx !== 7 ? activePlateIdx = idx : undefined"
          >{{ idx === 7 ? '新能源' : char }}</div>
        </div>
        <!-- 键盘按键：第1格显示省份，其余格显示字母数字 -->
        <!-- 省份键盘 -->
        <div v-if="activePlateIdx === 0" class="plate-kb-keys">
          <button
            v-for="key in provinceKeys"
            :key="key"
            class="plate-kb-key"
            @click="inputPlateKey(key)"
          >{{ key }}</button>
        </div>
        <!-- 字母数字键盘 -->
        <div v-else class="plate-kb-keys alphanumeric">
          <button
            v-for="key in alphaNumKeys"
            :key="key"
            class="plate-kb-key"
            :class="{ 'key-wide': key === 'DEL' }"
            @click="key === 'DEL' ? deletePlateKey() : inputPlateKey(key)"
          >{{ key === 'DEL' ? '←⌫' : key }}</button>
        </div>
        <!-- 底部操作行 -->
        <div class="plate-kb-bottom">
          <button class="plate-kb-btn custom" @click="switchToTextInput">自定义</button>
          <button class="plate-kb-btn more" disabled>更多</button>
          <button class="plate-kb-btn delete" @click="deletePlateKey">←⌫</button>
          <button class="plate-kb-btn confirm" @click="confirmPlateKeyboard">确定</button>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { showLoadingToast, showSuccessToast, showFailToast, closeToast } from 'vant'
import 'vant/es/toast/style'

const router = useRouter()
const showBackConfirm = ref(false)

// 读取路由传入的工单数据（修改工单时回显原数据）
const stateOrder = (history.state?.order ?? null) as null | {
  id?: number;
  plateNo: string; ownerName: string; phone: string;
  vinCode: string; carModel: string; mileage: string;
  payStatus: string; remark: string;
  items: { name: string; price: string; qty: number }[]
}

const form = ref({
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

// 车牌输入模式: 'grid' 小格子 | 'text' 自定义文本框
const plateInputMode = ref<'grid' | 'text'>('grid')
const plateKeyboardVisible = ref(false)
const activePlateIdx = ref(0)
// 车牌各格内容：若有回显数据则抆开填充
const initPlateArr = (): string[] => {
  const arr: string[] = ['','','','','','','','']
  if (stateOrder?.plateNo) {
    stateOrder.plateNo.split('').forEach((c, i) => { if (i < 8) arr[i] = c })
  }
  return arr
}
const plateArr = ref<string[]>(initPlateArr())

// 第1格：省份简称键盘
const provinceKeys = [
  '京','津','冀','晋','蒙','辽','吉','黑','沪',
  '苏','皖','浙','闽','赣','鲁','豫','鄞','湘',
  '粤','桂','琼','陕','甘','青','宁','新','渝',
  '川','贵','云','藏',
]

// 第2格起：大写字母 + 数字 键盘
const alphaNumKeys = [
  '1','2','3','4','5','6','7','8','9','0',
  'Q','W','E','R','T','Y','U','I','O','P',
  'A','S','D','F','G','H','J','K','L',
  'Z','X','C','V','B','N','M','DEL',
]

const plateChars = computed(() => {
  const chars = [...plateArr.value]
  return chars
})

const openPlateKeyboard = (idx: number) => {
  activePlateIdx.value = idx
  plateKeyboardVisible.value = true
}

const inputPlateKey = (key: string) => {
  if (activePlateIdx.value >= 7) return
  plateArr.value[activePlateIdx.value] = key
  if (activePlateIdx.value < 6) {
    activePlateIdx.value++
  }
  syncPlateNo()
}

const deletePlateKey = () => {
  if (activePlateIdx.value >= 7) activePlateIdx.value = 6
  if (plateArr.value[activePlateIdx.value]) {
    plateArr.value[activePlateIdx.value] = ''
  } else if (activePlateIdx.value > 0) {
    activePlateIdx.value--
    plateArr.value[activePlateIdx.value] = ''
  }
  syncPlateNo()
}

const syncPlateNo = () => {
  // 车牌号只取前 7 位，第 8 格为固定新能源标识
  form.value.plateNo = plateArr.value.slice(0, 7).join('').trim()
}

const confirmPlateKeyboard = () => {
  plateKeyboardVisible.value = false
}

const switchToTextInput = () => {
  plateInputMode.value = 'text'
  plateKeyboardVisible.value = false
}

const recommendItems = ref([
  { name: '换机油',   selected: false },
  { name: '换机滤',   selected: false },
  { name: '换空气滤', selected: false },
  { name: '防冻液',   selected: false },
  { name: '换火花塞', selected: false },
  { name: '换刹车油', selected: false },
  { name: '换刹车片', selected: false },
  { name: '检检胎',   selected: false },
  { name: '标准洗车', selected: false },
  { name: '全车打蜡', selected: false },
  { name: '全车贴膜', selected: false },
  { name: '节气门清洗', selected: false },
])
// 回显时根据已有项目打上推荐列表选中状态
if (stateOrder?.items?.length) {
  const names = new Set(stateOrder.items.map(i => i.name))
  recommendItems.value.forEach(t => { if (names.has(t.name)) t.selected = true })
}

const toggleTag = (tag: any) => {
  tag.selected = !tag.selected
  if (tag.selected) {
    form.value.items.push({ name: tag.name, price: '0.00', qty: 1 })
  } else {
    const idx = form.value.items.findIndex(i => i.name === tag.name)
    if (idx > -1) form.value.items.splice(idx, 1)
  }
}

const removeItem = (idx: number) => {
  const item = form.value.items[idx]
  const tag = recommendItems.value.find(t => t.name === item.name)
  if (tag) tag.selected = false
  form.value.items.splice(idx, 1)
}

const changeQty = (idx: number, delta: number) => {
  const item = form.value.items[idx]
  const newQty = item.qty + delta
  if (newQty >= 1) item.qty = newQty
}

// 添加/修改项目弹窗
const showItemDialog = ref(false)
const editingIndex = ref(-1)
const itemForm = ref({ name: '', price: '', qty: 1 })

const onAddItem = () => {
  editingIndex.value = -1
  itemForm.value = { name: '', price: '', qty: 1 }
  showItemDialog.value = true
}

const confirmItemDialog = () => {
  const { name, price, qty } = itemForm.value
  if (!name.trim() || !price) return
  const priceStr = Number(price).toFixed(2)
  form.value.items.push({ name: name.trim(), price: priceStr, qty })
  showItemDialog.value = false
}

const totalAmount = computed(() =>
  form.value.items.reduce((sum, item) => sum + parseFloat(item.price) * item.qty, 0).toFixed(2)
)

const payStatusLabel = computed(() => {
  const map: Record<string, string> = { '1': '未收款', '2': '挂账', '3': '已收款' }
  return map[form.value.payStatus] || '未知'
})

const onBack = () => {
  // 如果表单有内容则弹确认，否则直接返回
  const hasContent = form.value.plateNo || form.value.ownerName || form.value.phone || form.value.items.length > 0
  if (hasContent) {
    showBackConfirm.value = true
  } else {
    confirmBack()
  }
}

const confirmBack = () => {
  router.push('/work-order/list')
}

// 提交开单 / 修改工单
const submitting = ref(false)

const onSubmit = async () => {
  // 校验
  if (!form.value.plateNo) {
    showFailToast('请输入车牌号')
    return
  }
  if (form.value.items.length === 0) {
    showFailToast('请至少添加一个维保项目')
    return
  }

  submitting.value = true
  showLoadingToast({ message: '提交中...', forbidClick: true })

  // 组装请求体，对齐后端 WorkOrderSubmitDTO
  const body = {
    plateNumber: form.value.plateNo,
    ownerName:   form.value.ownerName,
    phone:       form.value.phone,
    vinCode:     form.value.vinCode,
    carModel:    form.value.carModel,
    mileage:     form.value.mileage ? Number(form.value.mileage) : null,
    remark:      form.value.remark,
    totalAmount: Number(totalAmount.value),
    items:       form.value.items.map(item => ({
      itemId: null,
      name:   item.name,
      price:  Number(item.price),
      qty:    item.qty,
    })),
  }

  const isEdit = !!stateOrder?.id
  const url    = isEdit ? `/api/workOrder/${stateOrder!.id}` : '/api/workOrder/submit'
  const method = isEdit ? 'PUT' : 'POST'

  try {
    const res  = await fetch(url, {
      method,
      headers: { 'Content-Type': 'application/json' },
      body:    JSON.stringify(body),
    })
    const json = await res.json()

    if (json.code !== 1) {
      closeToast()
      showFailToast(json.msg || '操作失败')
      submitting.value = false
      return
    }

    closeToast()
    showSuccessToast(isEdit ? '修改成功' : '开单成功')

    // 跳转到工单详情页
    const orderId = isEdit ? stateOrder!.id : json.data?.id
    const orderNo = json.data?.orderNo ?? (stateOrder as any)?.orderNo ?? ''
    setTimeout(() => {
      router.push({
        path: `/work-order/detail/${orderId}`,
        state: { order: { ...form.value, id: orderId, orderNo } },
      })
    }, 800)
  } catch (e: any) {
    closeToast()
    showFailToast('网络错误，请重试')
    console.error('提交工单失败:', e)
    submitting.value = false
  }
}
</script>

<style>
/* 添加项目弹窗 */
.popup-mask {
  position: fixed; inset: 0; z-index: 2000;
  background: rgba(0,0,0,0.5);
  display: flex; align-items: flex-end;
}
/* 确认弹窗居中显示 */
.popup-mask:has(.confirm-panel) {
  align-items: center;
  justify-content: center;
}
.confirm-panel {
  width: 80% !important;
  border-radius: 12px !important;
  padding-bottom: 16px;
}
.confirm-message {
  padding: 16px 16px 8px;
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}
.popup-panel {
  width: 100%; background: #fff;
  border-radius: 16px 16px 0 0;
  padding-bottom: 34px;
  animation: slideUp 0.25s ease;
}
@keyframes slideUp {
  from { transform: translateY(100%); }
  to   { transform: translateY(0); }
}

/* 车牌键盘 */
.plate-keyboard-panel { padding-bottom: 16px; }
.plate-kb-preview {
  display: flex; gap: 5px; padding: 14px 12px;
  background: #f5f5f5; border-bottom: 1px solid #eee;
}
.plate-kb-cell {
  flex: 1; height: 42px; border: 1.5px solid #ccc;
  border-radius: 6px; background: #fff;
  display: flex; align-items: center; justify-content: center;
  font-size: 15px; font-weight: 700; color: #333;
  cursor: pointer;
}
.plate-kb-cell.active { border-color: #FF6600; background: #fff8f0; }
.plate-kb-cell.new-energy { border-color: #00c853; color: #00c853; font-size: 9px; font-weight: 400; }
.plate-kb-keys {
  display: grid; grid-template-columns: repeat(9, 1fr);
  gap: 5px; padding: 10px 10px 0;
}
.plate-kb-keys.alphanumeric {
  grid-template-columns: repeat(10, 1fr);
}
.plate-kb-key {
  height: 42px; border: 1px solid #e0e0e0;
  border-radius: 5px; background: #fff;
  font-size: 16px; color: #222; cursor: pointer;
  display: flex; align-items: center; justify-content: center;
}
.plate-kb-key:active { background: #eee; }
.plate-kb-key.key-wide {
  grid-column: span 2;
  font-size: 14px;
  background: #f0f0f0;
}
.plate-kb-bottom {
  display: grid; grid-template-columns: 1fr 1fr 1fr 1fr;
  gap: 5px; padding: 8px 10px 0;
}
.plate-kb-btn {
  height: 46px; border: 1px solid #e0e0e0;
  border-radius: 5px; font-size: 14px; cursor: pointer;
}
.plate-kb-btn.custom { background: #fff; color: #333; }
.plate-kb-btn.more { background: #f5f5f5; color: #bbb; cursor: not-allowed; }
.plate-kb-btn.delete { background: #fff; color: #333; font-size: 18px; }
.plate-kb-btn.confirm { background: #1976D2; color: #fff; font-weight: 700; border: none; }
.dialog-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 18px 16px 14px;
  border-bottom: 1px solid #f0f0f0;
}
.dialog-title {
  font-size: 16px; font-weight: 700; color: #222;
}
.dialog-close {
  font-size: 22px; color: #999; cursor: pointer; line-height: 1;
  padding: 0 4px;
}
.dialog-field {
  display: flex; align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
}
.field-label {
  width: 80px; font-size: 15px; color: #333; flex-shrink: 0;
}
.field-input {
  flex: 1; border: none; outline: none;
  font-size: 15px; color: #333;
  background: transparent;
}
.field-input::placeholder { color: #ccc; }
.dialog-actions {
  display: flex; gap: 12px;
  padding: 20px 16px 0;
}
.btn-cancel {
  flex: 1; height: 46px; border: 1px solid #e0e0e0;
  border-radius: 8px; background: #fff;
  font-size: 15px; color: #333; cursor: pointer;
}
.btn-save {
  flex: 1; height: 46px; border: none;
  border-radius: 8px; background: #FF6600;
  font-size: 15px; font-weight: 600; color: #fff; cursor: pointer;
}
.btn-save.disabled {
  background: #e0e0e0; color: #aaa; cursor: not-allowed;
}
</style>

<style scoped>
.work-order-edit-page {
  background: #f5f5f5;
  padding-bottom: 110px;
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

/* 蓝色区 */
.vehicle-section {
  background: #1976D2; padding: 0 16px 20px; color: #fff;
}
.section-header {
  display: flex; align-items: center; gap: 12px; padding: 14px 0 10px;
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

/* 车牌 */
.plate-area { margin-bottom: 16px; }
.plate-row-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px; }
.plate-label { font-size: 16px; font-weight: 700; }
.scan-plate-btn {
  display: flex; align-items: center; gap: 4px;
  background: #F9A825; border: none; border-radius: 6px;
  padding: 5px 12px; color: #fff; font-size: 13px; cursor: pointer;
}
.plate-cells { display: flex; gap: 6px; }
.plate-cell {
  width: 36px; height: 38px;
  border: 1.5px solid rgba(255,255,255,0.7); border-radius: 6px;
  display: flex; align-items: center; justify-content: center;
  font-size: 16px; font-weight: 700; color: #fff;
}
.plate-cell-new-energy { border-color: #00c853; color: #00c853; font-size: 8px; font-weight: 400; }
.plate-cell-active { border-color: #FF6600 !important; background: rgba(255,255,255,0.3); }

/* 自定义车牌文本输入模式 */
.plate-text-input {
  width: 100%; background: rgba(255,255,255,0.15);
  border: 1.5px solid rgba(255,255,255,0.8);
  border-radius: 8px; padding: 10px 14px;
  color: #fff; font-size: 16px; font-weight: 600;
  outline: none; box-sizing: border-box;
}
.plate-text-input::placeholder { color: rgba(255,255,255,0.5); }

.info-row {
  display: flex; justify-content: space-between;
  padding: 10px 0; border-bottom: 1px solid rgba(255,255,255,0.2);
}
.info-item { display: flex; align-items: center; gap: 10px; }
.info-label { font-size: 14px; color: rgba(255,255,255,0.8); white-space: nowrap; }
.info-value { font-size: 14px; color: #fff; }
.info-row-single {
  display: flex; align-items: center; gap: 14px;
  padding: 12px 0; border-bottom: 1px solid rgba(255,255,255,0.15);
}
.info-input {
  flex: 1; background: transparent; border: none; outline: none;
  color: rgba(255,255,255,0.85); font-size: 14px;
}
.info-input::placeholder { color: rgba(255,255,255,0.5); }
.km-unit { font-size: 13px; color: rgba(255,255,255,0.7); }

/* 维保项目 */
.maintenance-section { background: #fff; padding: 16px; }
.maintenance-header { display: flex; align-items: center; gap: 10px; margin-bottom: 12px; }
.maintenance-title { font-size: 16px; font-weight: 700; color: #222; }
.maintenance-hint { font-size: 12px; color: #bbb; }

.recommend-header { display: flex; justify-content: space-between; margin-bottom: 10px; }
.recommend-label { font-size: 13px; color: #999; }
.custom-link { font-size: 13px; color: #4a90e2; }

.recommend-tags { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 16px; }
.recommend-tag {
  position: relative;
  padding: 7px 14px; border-radius: 20px;
  background: #f5f5f5; font-size: 13px; color: #333;
  cursor: pointer; user-select: none;
}
.recommend-tag.selected { background: #fff3e8; color: #FF6600; border: 1px solid #ffcc99; }
.tag-close { position: absolute; top: -3px; right: -3px; background: #ffcc99; border-radius: 50%; }

.maintenance-item {
  display: flex; align-items: flex-start; gap: 12px;
  background: #f8f8f8; border-radius: 8px;
  padding: 14px 12px; margin-bottom: 10px;
}
.item-index {
  width: 32px; height: 32px; background: #e0e0e0; border-radius: 6px;
  display: flex; align-items: center; justify-content: center;
  font-size: 14px; color: #999; font-weight: 600; flex-shrink: 0; margin-top: 4px;
}
.item-info { flex: 1; }
.item-name-row { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; }
.item-name { font-size: 15px; font-weight: 600; color: #222; }
.item-ops { display: flex; align-items: center; gap: 4px; }
.op-link { font-size: 13px; color: #4a90e2; cursor: pointer; }
.op-divider { color: #e0e0e0; }
.item-price-row { display: flex; align-items: center; justify-content: space-between; }
.item-price { font-size: 15px; color: #e53935; font-weight: 600; }
.qty-control { display: flex; align-items: center; gap: 12px; }
.qty-btn {
  width: 28px; height: 28px; border: 1px solid #e0e0e0;
  border-radius: 4px; background: #fff; font-size: 18px;
  color: #333; cursor: pointer; display: flex; align-items: center; justify-content: center;
}
.qty-value { font-size: 15px; font-weight: 600; min-width: 20px; text-align: center; }

.add-item-btn {
  display: flex; align-items: center; justify-content: center; gap: 6px;
  padding: 16px; border-radius: 8px;
  background: #f5f5f5; color: #4a90e2; font-size: 15px; cursor: pointer;
}

/* 备注 */
.remark-section { background: #fff; margin-top: 10px; padding: 16px; }
.remark-title { font-size: 15px; font-weight: 700; margin-bottom: 8px; }
.remark-textarea {
  width: 100%; box-sizing: border-box;
  border: 1px solid #e0e0e0; border-radius: 6px;
  padding: 10px 12px; font-size: 14px; color: #333;
  resize: none; outline: none; line-height: 1.6;
  font-family: inherit; margin-bottom: 12px;
}
.remark-textarea::placeholder { color: #bbb; }
.upload-area {
  width: 64px; height: 64px; border: 1.5px dashed #e0e0e0;
  border-radius: 8px; display: flex; align-items: center; justify-content: center;
}

/* 底部 */
.bottom-bar {
  position: fixed; bottom: 0; left: 0; right: 0;
  max-width: 480px; margin: 0 auto;
  background: #fff; box-shadow: 0 -1px 8px rgba(0,0,0,0.1);
}
.bottom-summary {
  display: flex; align-items: center; gap: 16px;
  padding: 10px 16px; border-bottom: 1px solid #f0f0f0;
  font-size: 13px; color: #666;
}
.bottom-summary em { color: #e53935; font-style: normal; font-weight: 700; font-size: 16px; }
.status-unpaid { color: #e53935 !important; font-style: normal; font-weight: 600; }
.btn-submit {
  width: 100%; height: 48px; border: none;
  background: #FF6600; font-size: 16px; font-weight: 600; color: #fff; cursor: pointer;
}
</style>
