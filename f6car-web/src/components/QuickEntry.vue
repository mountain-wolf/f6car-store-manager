<template>
  <div class="quick-entry-wrapper">
    <!-- 快速体验条 -->
    <div class="quick-tip">
      <span class="tip-text">点我快速体验：</span>
      <span class="vin-tag">LHGGE887192014786</span>
    </div>
    <!-- 功能入口 -->
    <div class="quick-entry">
      <div class="entry-item" v-for="item in entries" :key="item.label">
        <div class="entry-icon-wrap">
          <div class="entry-icon" :style="item.bg ? { background: item.bg } : {}">
            <span class="icon-text">{{ item.icon }}</span>
          </div>
          <span v-if="item.badge" class="badge" :class="item.badgeType">{{ item.badge }}</span>
        </div>
        <span class="entry-label">{{ item.label }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
const entries = [
  { label: '远程服务', icon: 'F6', badge: '点我', badgeType: 'badge-red', bg: '' },
  { label: 'SFD',   icon: '远', badge: '', badgeType: '', bg: '' },
  { label: '维修案例', icon: '程', badge: '', badgeType: '', bg: '' },
  { label: '故障码',  icon: '服', badge: '', badgeType: '', bg: '' },
  { label: '电路图',  icon: '务', badge: '', badgeType: '', bg: '' },
]
</script>

<style scoped>
.quick-entry-wrapper {
  background: #fff;
  padding-bottom: 4px;
}

.quick-tip {
  display: flex;
  align-items: center;
  padding: 8px 14px;
  gap: 8px;
  border-bottom: 1px solid #f0f0f0;
}

.tip-text {
  font-size: 12px;
  color: #999;
}

.vin-tag {
  font-size: 12px;
  color: #555;
  background: #f5f5f5;
  border: 1px solid #e0e0e0;
  padding: 2px 10px;
  border-radius: 12px;
}

.quick-entry {
  display: flex;
  justify-content: space-around;
  padding: 14px 4px 10px;
}

.entry-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  position: relative;
}

.entry-icon-wrap {
  position: relative;
}

.entry-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: var(--color-primary);
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-text {
  color: #fff;
  font-size: 16px;
  font-weight: 700;
}

.badge {
  position: absolute;
  top: -4px;
  right: -6px;
  font-size: 10px;
  font-weight: 600;
  padding: 1px 5px;
  border-radius: 8px;
  white-space: nowrap;
}

.badge-red {
  background: #f00;
  color: #fff;
}

.entry-label {
  font-size: 12px;
  color: #333;
}
</style>
