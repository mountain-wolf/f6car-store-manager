<template>
  <div class="live-replay">
    <div class="section-header">
      <div class="live-title">
        <span class="live-icon">
          <span class="bar"></span><span class="bar"></span><span class="bar"></span>
        </span>
        <span class="title-text">直播回顾</span>
        <span class="live-date">04月18日 20:00</span>
      </div>
    </div>
    <div class="video-list">
      <div class="video-card" v-for="item in videos" :key="item.id">
        <div class="video-thumb" :style="{ background: item.thumbBg }">
          <div class="thumb-title">{{ item.thumbTitle }}</div>
          <van-icon name="play-circle-o" size="26" color="rgba(255,255,255,0.85)" class="play-icon" />
        </div>
        <div class="video-info">
          <div class="video-title">{{ item.title }}</div>
          <div class="video-teacher">讲师：{{ item.teacher }}</div>
          <div class="replay-btn">看回放</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
const videos = [
  {
    id: 1,
    thumbBg: 'linear-gradient(135deg, #2a2a5a 0%, #1a3a6a 100%)',
    thumbTitle: '空调制冷剂回收加注步骤',
    title: '【新能源】车辆无法慢充\n如何维修',
    teacher: '张朝',
  },
  {
    id: 2,
    thumbBg: 'linear-gradient(135deg, #4a1a6a 0%, #6a2a9a 100%)',
    thumbTitle: '自动变速箱',
    title: '德国大众01M自动变速箱维修技巧',
    teacher: '李明',
  },
  {
    id: 3,
    thumbBg: 'linear-gradient(135deg, #1a4a2a 0%, #2a7a4a 100%)',
    thumbTitle: '发动机维修',
    title: '发动机异响诊断与处理方案',
    teacher: '王强',
  },
]
</script>

<style scoped>
.live-replay {
  background: #fff;
  margin-top: 8px;
  padding: 14px 14px 14px;
}

.section-header {
  margin-bottom: 12px;
}

.live-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.live-icon {
  display: flex;
  align-items: flex-end;
  gap: 2px;
  height: 16px;
}

.bar {
  display: inline-block;
  width: 3px;
  background: var(--color-primary);
  border-radius: 2px;
}

.bar:nth-child(1) { height: 8px; }
.bar:nth-child(2) { height: 14px; }
.bar:nth-child(3) { height: 10px; }

.title-text {
  font-size: 16px;
  font-weight: 700;
  color: #222;
}

.live-date {
  font-size: 13px;
  color: #666;
}

.video-list {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 4px;
  scrollbar-width: none;
}

.video-list::-webkit-scrollbar {
  display: none;
}

.video-card {
  flex-shrink: 0;
  width: 220px;
  background: #f9f9f9;
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
}

.video-thumb {
  width: 100%;
  height: 100px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  padding: 8px;
  position: relative;
}

.thumb-title {
  font-size: 11px;
  color: rgba(255,255,255,0.8);
  line-height: 1.3;
  max-width: 100px;
}

.play-icon {
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
}

.video-info {
  padding: 8px 10px 10px;
}

.video-title {
  font-size: 13px;
  font-weight: 600;
  color: #222;
  line-height: 1.4;
  white-space: pre-line;
  margin-bottom: 6px;
}

.video-teacher {
  font-size: 11px;
  color: #888;
  margin-bottom: 8px;
}

.replay-btn {
  display: inline-block;
  border: 1px solid #333;
  color: #333;
  font-size: 12px;
  padding: 3px 14px;
  border-radius: 4px;
  font-weight: 500;
}
</style>
