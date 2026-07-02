<template>
  <div class="top-search">
    <div class="top-header">
      <div class="logo">
        <span class="logo-icon">F6</span>
        <span class="logo-text">智数</span>
      </div>
      <div class="search-box">
        <van-icon name="search" color="#bbb" size="16" />
        <input type="text" placeholder="输入关键字查询" readonly />
      </div>
      <div class="msg-icon">
        <van-icon name="chat-o" color="#fff" size="22" />
      </div>
    </div>
    <div class="app-bar-title">
      <span>F6智慧门店</span>
      <a class="download-app">下载 App</a>
    </div>
  </div>
</template>

<script setup lang="ts">
</script>

<style scoped>
.top-search {
  background: var(--color-primary);
  padding: 0;
}

.app-bar-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 16px 4px;
  font-size: 13px;
  color: #fff;
}

.app-bar-title span {
  font-size: 15px;
  font-weight: 600;
  color: #fff;
}

.download-app {
  font-size: 13px;
  color: #fff;
  text-decoration: none;
  border: 1px solid rgba(255,255,255,0.6);
  padding: 2px 10px;
  border-radius: 12px;
}

.top-header {
  display: flex;
  align-items: center;
  padding: 10px 14px 8px;
  gap: 10px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

.logo-icon {
  background: #fff;
  color: var(--color-primary);
  font-weight: 900;
  font-size: 14px;
  width: 28px;
  height: 28px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-text {
  color: #fff;
  font-size: 15px;
  font-weight: 700;
}

.search-box {
  flex: 1;
  background: #fff;
  border-radius: 18px;
  display: flex;
  align-items: center;
  padding: 6px 12px;
  gap: 6px;
  cursor: pointer;
}

.search-box input {
  border: none;
  outline: none;
  flex: 1;
  font-size: 13px;
  color: #999;
  background: transparent;
  cursor: pointer;
}

.msg-icon {
  flex-shrink: 0;
}
</style>
