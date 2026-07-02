<template>
  <van-tabbar v-model="active" active-color="#FF6600" inactive-color="#999" fixed>
    <van-tabbar-item name="home">
      <template #icon="props">
        <van-icon name="home-o" :color="props.active ? '#FF6600' : '#999'" size="22" />
      </template>
      首页
    </van-tabbar-item>
    <van-tabbar-item name="course">
      <template #icon="props">
        <van-icon name="records-o" :color="props.active ? '#FF6600' : '#999'" size="22" />
      </template>
      课程
    </van-tabbar-item>
    <van-tabbar-item name="mall">
      <template #icon="props">
        <div style="position:relative;display:inline-block">
          <van-icon name="shop-collect-o" :color="props.active ? '#FF6600' : '#999'" size="22" />
          <span class="cart-badge">去买货</span>
        </div>
      </template>
      全配
    </van-tabbar-item>
    <van-tabbar-item name="mine">
      <template #icon="props">
        <van-icon name="contact-o" :color="props.active ? '#FF6600' : '#999'" size="22" />
      </template>
      我的
    </van-tabbar-item>
  </van-tabbar>
</template>

<script setup lang="ts">
import { ref } from 'vue'
const active = ref('home')
</script>

<style scoped>
.cart-badge {
  position: absolute;
  top: -6px;
  right: -18px;
  background: #FF4444;
  color: #fff;
  font-size: 9px;
  padding: 1px 4px;
  border-radius: 7px;
  white-space: nowrap;
  font-weight: 600;
}
</style>
