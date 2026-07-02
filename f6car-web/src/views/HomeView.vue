<template>
  <div class="home-view">
    <TopSearch />
    <VinShortcut />
    <QuickEntry />
    <StoreManager />
    <BannerSwipe />
    <LiveReplay />
    <BottomTabBar />
  </div>
</template>

<script setup lang="ts">
import TopSearch from '../components/TopSearch.vue'
import VinShortcut from '../components/VinShortcut.vue'
import QuickEntry from '../components/QuickEntry.vue'
import StoreManager from '../components/StoreManager.vue'
import BannerSwipe from '../components/BannerSwipe.vue'
import LiveReplay from '../components/LiveReplay.vue'
import BottomTabBar from '../components/BottomTabBar.vue'
</script>

<style scoped>
.home-view {
  min-height: 100vh;
  background: #f5f5f5;
}
</style>
