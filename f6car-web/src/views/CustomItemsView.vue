<template>
  <div class="custom-items-page">
    <!-- 顶部导航 -->
    <div class="nav-bar">
      <span class="nav-cancel" @click="onCancel">取消</span>
      <span class="nav-title">自定义常用项目</span>
      <span class="nav-done" @click="onDone">完成</span>
    </div>

    <!-- 常用项目 -->
    <div class="section">
      <div class="section-header">
        <span class="section-title">常用项目</span>
        <span class="section-hint">长按拖动排序</span>
      </div>
      <div class="item-grid">
        <div
          v-for="(item, idx) in customItems"
          :key="idx"
          class="item-card"
        >
          <span class="icon-remove" @click="removeCustomItem(idx)">⊖</span>
          <div class="item-name" @click="editItem(item)">{{ item.name }}</div>
          <div class="item-price">¥{{ item.price }}</div>
        </div>
        <div v-if="customItems.length === 0" class="item-empty">暂无常用项目</div>
      </div>
    </div>

    <!-- 系统推荐 -->
    <div class="section">
      <div class="section-header">
        <span class="section-title">系统推荐</span>
        <span class="section-hint">点击名称编辑项目价格</span>
      </div>
      <div class="item-grid">
        <div
          v-for="(item, idx) in systemItems"
          :key="idx"
          class="item-card"
        >
          <!-- 已在常用列表中显示 ⊖，否则显示 ⊕ -->
          <span
            v-if="isInCustom(item.name)"
            class="icon-remove"
            @click="removeByName(item.name)"
          >⊖</span>
          <span
            v-else
            class="icon-add"
            @click="addSystemItem(item)"
          >⊕</span>
          <div class="item-name" @click="editItem(item)">{{ item.name }}</div>
          <div class="item-price">¥{{ item.price }}</div>
        </div>
      </div>
    </div>

    <!-- 自定义 -->
    <div class="section">
      <div class="section-header">
        <span class="section-title">自定义</span>
        <span class="section-hint">点击名称编辑项目内容</span>
      </div>
      <div class="item-grid">
        <div
          v-for="(item, idx) in userDefinedItems"
          :key="'ud-' + idx"
          class="item-card"
        >
          <span class="icon-remove" @click="removeUserDefined(idx)">⊖</span>
          <div class="item-name" @click="editItem(item)">{{ item.name }}</div>
          <div class="item-price">¥{{ item.price }}</div>
        </div>
        <!-- 添加按钮 -->
        <div class="item-card add-card" @click="onAddUserDefined">
          <span class="add-icon">+</span>
          <span class="add-text">添加</span>
        </div>
      </div>
    </div>
  </div>

  <!-- 编辑项目名称/价格弹窗 -->
  <Teleport to="body">
    <div v-if="showEditDialog" class="popup-mask" @click.self="showEditDialog = false">
      <div class="popup-panel">
        <div class="dialog-header">
          <span class="dialog-title">编辑项目</span>
          <span class="dialog-close" @click="showEditDialog = false">×</span>
        </div>
        <div class="dialog-field">
          <label class="field-label">项目名称</label>
          <input v-model="editForm.name" class="field-input" placeholder="请输入" />
        </div>
        <div class="dialog-field">
          <label class="field-label">项目价格</label>
          <input v-model="editForm.price" class="field-input" type="number" placeholder="请输入" />
        </div>
        <div class="dialog-actions">
          <button class="btn-cancel" @click="showEditDialog = false">取消</button>
          <button
            class="btn-save"
            :class="{ disabled: !editForm.name.trim() }"
            @click="confirmEditFinal"
          >保存</button>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

interface Item { name: string; price: string }

// 已加入常用的项目
const customItems = ref<Item[]>([
  { name: '换机油', price: '0.00' },
])

// 系统推荐项目列表
const systemItems = ref<Item[]>([
  { name: '换机油',   price: '0.00' },
  { name: '换机滤',   price: '0.00' },
  { name: '换空气滤', price: '0.00' },
  { name: '防冻液',   price: '0.00' },
  { name: '换火花塞', price: '0.00' },
  { name: '换剩车油', price: '0.00' },
  { name: '换剩车片', price: '0.00' },
  { name: '换轮胎',   price: '0.00' },
  { name: '标准洗车', price: '0.00' },
  { name: '全车打蜡', price: '0.00' },
  { name: '全车贴膜', price: '0.00' },
  { name: '节气门清洗', price: '0.00' },
])

// 用户自定义项目
const userDefinedItems = ref<Item[]>([])

const isInCustom = (name: string) => customItems.value.some(i => i.name === name)

const addSystemItem = (item: Item) => {
  if (!isInCustom(item.name)) {
    customItems.value.push({ ...item })
  }
}

const removeCustomItem = (idx: number) => {
  customItems.value.splice(idx, 1)
}

const removeByName = (name: string) => {
  const idx = customItems.value.findIndex(i => i.name === name)
  if (idx > -1) customItems.value.splice(idx, 1)
}

const removeUserDefined = (idx: number) => {
  userDefinedItems.value.splice(idx, 1)
}

// 编辑弹窗
const showEditDialog = ref(false)
const editingItem = ref<Item | null>(null)
const editForm = ref({ name: '', price: '' })

const editItem = (item: Item) => {
  editingItem.value = item
  editForm.value = { name: item.name, price: item.price }
  showEditDialog.value = true
}

const confirmEdit = () => {
  if (!editForm.value.name.trim()) return
  if (editingItem.value) {
    editingItem.value.name = editForm.value.name.trim()
    editingItem.value.price = editForm.value.price || '0.00'
  }
  showEditDialog.value = false
}

const onAddUserDefined = () => {
  editingItem.value = null
  editForm.value = { name: '', price: '' }
  showEditDialog.value = true
}

// 添加自定义项目（弹窗确认）
const confirmEditWithAdd = () => {
  if (!editForm.value.name.trim()) return
  if (editingItem.value) {
    editingItem.value.name = editForm.value.name.trim()
    editingItem.value.price = editForm.value.price || '0.00'
  } else {
    userDefinedItems.value.push({
      name: editForm.value.name.trim(),
      price: editForm.value.price || '0.00',
    })
  }
  showEditDialog.value = false
}

// 覆盖 confirmEdit 以处理新增逻辑
const confirmEditFinal = () => {
  if (editingItem.value === null) {
    confirmEditWithAdd()
  } else {
    confirmEdit()
  }
}

const onCancel = () => router.back()
const onDone  = () => router.back()
</script>

<style>
/* 弹窗全局样式（Teleport 后 scoped 失效，必须用全局） */
.popup-mask {
  position: fixed; inset: 0; z-index: 3000;
  background: rgba(0,0,0,0.5);
  display: flex; align-items: flex-end;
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
.dialog-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 16px 16px 12px;
  border-bottom: 1px solid #f0f0f0;
}
.dialog-title { font-size: 16px; font-weight: 600; color: #222; }
.dialog-close  { font-size: 22px; color: #999; cursor: pointer; line-height: 1; }
.dialog-field  {
  display: flex; align-items: center;
  padding: 14px 16px;
  border-bottom: 1px solid #f5f5f5;
}
.field-label { width: 70px; font-size: 14px; color: #666; flex-shrink: 0; }
.field-input  {
  flex: 1; border: none; outline: none;
  font-size: 15px; color: #222; background: transparent;
}
.dialog-actions {
  display: flex; gap: 12px;
  padding: 16px 16px 0;
}
.btn-cancel {
  flex: 1; height: 44px; border: 1px solid #e0e0e0;
  border-radius: 8px; background: #fff;
  font-size: 15px; color: #333; cursor: pointer;
}
.btn-save {
  flex: 1; height: 44px; border: none;
  border-radius: 8px; background: #FF6600;
  font-size: 15px; font-weight: 600; color: #fff; cursor: pointer;
}
.btn-save.disabled { background: #ccc; cursor: not-allowed; }
</style>

<style scoped>
.custom-items-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 40px;
}

/* 顶部导航 */
.nav-bar {
  display: flex; align-items: center; justify-content: space-between;
  padding: 14px 16px;
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
  position: sticky; top: 0; z-index: 10;
}
.nav-cancel { font-size: 15px; color: #333; cursor: pointer; }
.nav-title  { font-size: 17px; font-weight: 600; color: #222; }
.nav-done   { font-size: 15px; color: #FF6600; font-weight: 600; cursor: pointer; }

/* 区域 */
.section { background: #fff; margin-top: 10px; padding: 14px 16px; }
.section-header {
  display: flex; align-items: center; justify-content: space-between;
  margin-bottom: 12px;
}
.section-title { font-size: 15px; font-weight: 700; color: #222; }
.section-hint  { font-size: 12px; color: #999; }

/* 网格 */
.item-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
}
.item-card {
  position: relative;
  background: #f8f8f8;
  border-radius: 6px;
  padding: 10px 8px 8px;
  min-height: 60px;
  display: flex; flex-direction: column;
  align-items: flex-start;
}
.icon-remove {
  position: absolute; top: 4px; right: 6px;
  font-size: 18px; color: #e53935; cursor: pointer; line-height: 1;
}
.icon-add {
  position: absolute; top: 4px; right: 6px;
  font-size: 18px; color: #4a90e2; cursor: pointer; line-height: 1;
}
.item-name  { font-size: 13px; color: #333; margin-top: 2px; cursor: pointer; word-break: break-all; }
.item-price { font-size: 12px; color: #999; margin-top: 4px; }

/* 空状态 */
.item-empty { font-size: 13px; color: #bbb; padding: 10px 0; grid-column: 1 / -1; }

/* 添加卡片 */
.add-card {
  align-items: center; justify-content: center;
  border: 1px dashed #d0d0d0; background: #fff;
  cursor: pointer; gap: 4px;
}
.add-icon { font-size: 20px; color: #999; }
.add-text  { font-size: 13px; color: #999; }
</style>
