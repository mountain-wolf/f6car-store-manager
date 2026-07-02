<template>
  <div class="banner-swipe">
    <van-swipe :autoplay="3000" indicator-color="#FF6600" lazy-render>
      <van-swipe-item v-for="(item, idx) in banners" :key="idx">
        <div class="banner-slide" :style="{ background: item.bg }">
          <div class="banner-content">
            <div class="banner-logos">
              <span class="brand-tag">{{ item.brand1 }}</span>
              <span class="brand-tag">{{ item.brand2 }}</span>
            </div>
            <div class="banner-text">
              <div class="banner-title">{{ item.title }}</div>
              <div class="banner-sub">{{ item.sub }}</div>
              <div class="banner-btn">{{ item.btn }}</div>
            </div>
          </div>
          <div class="banner-img-placeholder">
            <van-icon name="photo-o" size="60" color="rgba(255,255,255,0.4)" />
          </div>
        </div>
      </van-swipe-item>
    </van-swipe>
  </div>
</template>

<script setup lang="ts">
const banners = [
  {
    bg: 'linear-gradient(135deg, #1a1a2e 0%, #2d2d4e 100%)',
    brand1: 'MONROE',
    brand2: 'WALKER',
    title: '减振和排气系统解决方案',
    sub: '全面护航每一程',
    btn: '点击咨询 >>',
  },
  {
    bg: 'linear-gradient(135deg, #2c3e50 0%, #3498db 100%)',
    brand1: 'NGK',
    brand2: '',
    title: '火花塞专业解决方案',
    sub: '精准点火 稳定输出',
    btn: '了解更多 >>',
  },
  {
    bg: 'linear-gradient(135deg, #1a3a1a 0%, #2d7a2d 100%)',
    brand1: 'BOSCH',
    brand2: '',
    title: '博世汽车零部件',
    sub: '品质保障 原厂品质',
    btn: '立即选购 >>',
  },
]
</script>

<style scoped>
.banner-swipe {
  margin-top: 8px;
}

.banner-slide {
  height: 120px;
  display: flex;
  align-items: center;
  padding: 0 16px;
  position: relative;
  overflow: hidden;
}

.banner-content {
  flex: 1;
  z-index: 1;
}

.banner-logos {
  display: flex;
  gap: 8px;
  margin-bottom: 6px;
}

.brand-tag {
  font-size: 10px;
  font-weight: 700;
  color: rgba(255,255,255,0.8);
  letter-spacing: 1px;
}

.banner-title {
  font-size: 15px;
  font-weight: 700;
  color: #fff;
  line-height: 1.3;
}

.banner-sub {
  font-size: 12px;
  color: rgba(255,255,255,0.75);
  margin-top: 4px;
}

.banner-btn {
  margin-top: 8px;
  font-size: 11px;
  color: #FFD700;
  font-weight: 600;
}

.banner-img-placeholder {
  position: absolute;
  right: 10px;
  top: 50%;
  transform: translateY(-50%);
  opacity: 0.5;
}
</style>
