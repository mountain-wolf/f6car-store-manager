<template>
  <div class="vin-shortcut">
    <div class="vin-items">
      <div class="vin-item" v-for="item in items" :key="item.label">
        <div class="vin-icon">
          <component :is="item.icon" />
        </div>
        <span>{{ item.label }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { h } from 'vue'

// SVG图标组件
const ScanIcon = () => h('svg', { viewBox: '0 0 40 40', fill: 'none', xmlns: 'http://www.w3.org/2000/svg' }, [
  h('rect', { x: '4', y: '4', width: '10', height: '2', fill: '#fff' }),
  h('rect', { x: '4', y: '4', width: '2', height: '10', fill: '#fff' }),
  h('rect', { x: '26', y: '4', width: '10', height: '2', fill: '#fff' }),
  h('rect', { x: '34', y: '4', width: '2', height: '10', fill: '#fff' }),
  h('rect', { x: '4', y: '34', width: '10', height: '2', fill: '#fff' }),
  h('rect', { x: '4', y: '26', width: '2', height: '10', fill: '#fff' }),
  h('rect', { x: '26', y: '34', width: '10', height: '2', fill: '#fff' }),
  h('rect', { x: '34', y: '26', width: '2', height: '10', fill: '#fff' }),
  h('rect', { x: '8', y: '19', width: '24', height: '2', fill: '#fff', opacity: '0.8' }),
])

const CarIcon = () => h('svg', { viewBox: '0 0 40 28', fill: 'none', xmlns: 'http://www.w3.org/2000/svg' }, [
  h('path', { d: 'M6 18 L8 10 Q10 6 14 6 L26 6 Q30 6 32 10 L34 18 L36 19 L36 24 L32 24 L32 22 L8 22 L8 24 L4 24 L4 19 Z', fill: '#fff' }),
  h('circle', { cx: '12', cy: '23', r: '3', fill: 'none', stroke: 'var(--color-primary)', 'stroke-width': '2' }),
  h('circle', { cx: '28', cy: '23', r: '3', fill: 'none', stroke: 'var(--color-primary)', 'stroke-width': '2' }),
  h('path', { d: 'M12 10 L16 6 L24 6 L28 10 Z', fill: 'rgba(255,255,255,0.3)' }),
])

const VinIcon = () => h('div', { style: 'color:#fff;font-size:22px;font-weight:900;letter-spacing:1px;line-height:1' }, 'VIN')

const items = [
  { label: '扫VIN码', icon: ScanIcon },
  { label: '选择车型', icon: CarIcon },
  { label: '输入VIN码', icon: VinIcon },
]
</script>

<style scoped>
.vin-shortcut {
  background: var(--color-primary);
  padding: 4px 0 16px;
}

.vin-items {
  display: flex;
  justify-content: space-around;
}

.vin-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  cursor: pointer;
}

.vin-icon {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid rgba(255,255,255,0.7);
  border-radius: 10px;
  padding: 4px;
}

.vin-icon svg {
  width: 32px;
  height: 32px;
}

.vin-item span {
  color: #fff;
  font-size: 13px;
  font-weight: 500;
}
</style>
