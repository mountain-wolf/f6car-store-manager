<template>
  <div class="store-manager">
    <div class="section-title">
      <span class="title-main">门店智能管家</span>
      <span class="title-sub">/ 10万+门店的选择</span>
    </div>
    <div class="manager-grid">
      <div class="manager-item" v-for="item in items" :key="item.label" @click="onItemClick(item)">
        <div class="item-icon-wrap">
          <div class="item-icon">
            <van-icon :name="item.vanIcon" size="28" color="#555" />
          </div>
          <span v-if="item.badge" class="badge" :class="item.badgeClass">{{ item.badge }}</span>
        </div>
        <span class="item-label">{{ item.label }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const items = [
  { label: '接车宝', vanIcon: 'edit', badge: '记一单', badgeClass: 'badge-gray', path: '/work-order/list' },
  { label: '会员宝', vanIcon: 'friends-o', badge: '', badgeClass: '', path: '/member-card' },
  { label: '智能仓', vanIcon: 'shop-o', badge: 'NEW', badgeClass: 'badge-red', path: '' },
  { label: 'SaaS', vanIcon: 'setting-o', badge: '体验', badgeClass: 'badge-blue', path: '' },
]

const onItemClick = (item: typeof items[0]) => {
  if (item.path) {
    router.push(item.path)
  }
}
</script>

<style scoped>
.store-manager {
  background: #fff;
  margin-top: 8px;
  padding: 14px;
}

.section-title {
  display: flex;
  align-items: baseline;
  gap: 6px;
  margin-bottom: 16px;
}

.title-main {
  font-size: 16px;
  font-weight: 700;
  color: #222;
}

.title-sub {
  font-size: 12px;
  color: #999;
}

.manager-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
}

.manager-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  position: relative;
}

.item-icon-wrap {
  position: relative;
}

.item-icon {
  width: 60px;
  height: 60px;
  background: #f8f8f8;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.badge {
  position: absolute;
  top: -5px;
  right: -10px;
  font-size: 10px;
  font-weight: 600;
  padding: 1px 5px;
  border-radius: 8px;
  white-space: nowrap;
}

.badge-gray {
  background: #e0e0e0;
  color: #555;
}

.badge-red {
  background: #FF4444;
  color: #fff;
}

.badge-blue {
  background: #4a90e2;
  color: #fff;
}

.item-label {
  font-size: 12px;
  color: #333;
}
</style>
