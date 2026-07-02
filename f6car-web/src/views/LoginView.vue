<template>
  <div class="login-page">
    <!-- 顶部标题栏 -->
    <div class="login-header">
      <van-icon name="cross" size="20" color="#333" />
      <span class="title">登录</span>
      <van-icon name="ellipsis" size="20" color="#333" />
    </div>

    <!-- 顶部品牌栏 -->
    <div class="brand-bar">
      <div class="brand-left">
        <span class="brand-icon">F6</span>
        <span class="brand-text">F6智慧门店</span>
      </div>
      <a class="download-app">下载 App</a>
    </div>

    <!-- Logo 区域 -->
    <div class="logo-area">
      <div class="logo-circle">
        <span class="logo-f6">F6</span>
      </div>
      <h1 class="logo-title">智慧门店</h1>
    </div>

    <!-- 登录表单 -->
    <div class="login-form">
      <div class="input-row">
        <van-icon name="user-o" size="20" color="#333" />
        <input
          v-model="form.phone"
          type="tel"
          maxlength="11"
          placeholder="请输入手机号"
        />
      </div>

      <div class="input-row">
        <van-icon name="lock" size="20" color="#333" />
        <input
          v-model="form.password"
          :type="showPassword ? 'text' : 'password'"
          placeholder="请输入密码"
        />
        <van-icon
          :name="showPassword ? 'eye-o' : 'closed-eye'"
          size="20"
          color="#999"
          @click="showPassword = !showPassword"
        />
      </div>

      <div class="forget-row">
        <span @click="onForgetPassword">忘记密码</span>
      </div>

      <button class="login-btn" :disabled="!canSubmit" @click="onLogin">
        登录
      </button>

      <button class="sms-btn" @click="onSmsLogin">
        短信验证码登录
      </button>
    </div>

    <!-- 用户协议 -->
    <div class="agreement-row">
      <div class="checkbox" :class="{ checked: form.agreed }" @click="form.agreed = !form.agreed">
        <van-icon v-if="form.agreed" name="success" size="10" color="#fff" />
      </div>
      <span>已阅读并同意</span>
      <a @click="onAgreement">服务协议</a>
      <span>、</span>
      <a @click="onPrivacy">隐私政策</a>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const showPassword = ref(false)

const form = reactive({
  phone: '',
  password: '',
  agreed: false,
})

const canSubmit = computed(() => {
  return form.phone.length === 11 && form.password.length >= 6 && form.agreed
})

const onLogin = () => {
  if (!canSubmit.value) return
  // TODO: 调用登录接口
  console.log('登录', form)
  router.push('/home')
}

const onSmsLogin = () => {
  // TODO: 切换到短信登录
  console.log('短信验证码登录')
}

const onForgetPassword = () => {
  console.log('忘记密码')
}

const onAgreement = () => {
  console.log('服务协议')
}

const onPrivacy = () => {
  console.log('隐私政策')
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: #fff;
  padding-bottom: 40px;
}

.login-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
}

.login-header .title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}

.brand-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 16px;
}

.brand-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.brand-icon {
  width: 28px;
  height: 28px;
  background: var(--color-primary);
  color: #fff;
  font-size: 12px;
  font-weight: 900;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.brand-text {
  font-size: 15px;
  font-weight: 700;
  color: var(--color-primary);
}

.download-app {
  font-size: 13px;
  color: #4a90e2;
  text-decoration: none;
}

.logo-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 50px 0 60px;
}

.logo-circle {
  width: 90px;
  height: 90px;
  border: 3px solid var(--color-primary);
  border-radius: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  transform: rotate(-8deg);
  margin-bottom: 16px;
}

.logo-f6 {
  font-size: 40px;
  font-weight: 900;
  color: var(--color-primary);
  transform: rotate(8deg);
}

.logo-title {
  font-size: 26px;
  font-weight: 700;
  color: var(--color-primary);
  letter-spacing: 2px;
}

.login-form {
  padding: 0 32px;
}

.input-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
}

.input-row input {
  flex: 1;
  border: none;
  outline: none;
  font-size: 16px;
  color: #333;
  background: transparent;
}

.input-row input::placeholder {
  color: #ccc;
}

.forget-row {
  display: flex;
  justify-content: flex-start;
  padding: 14px 0 28px;
}

.forget-row span {
  font-size: 14px;
  color: #666;
  cursor: pointer;
}

.login-btn {
  width: 100%;
  height: 46px;
  border: none;
  border-radius: 8px;
  background: var(--color-primary);
  color: #fff;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  margin-bottom: 16px;
}

.login-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.sms-btn {
  width: 100%;
  height: 46px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  background: #fff;
  color: #333;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
}

.agreement-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  margin-top: 32px;
  font-size: 13px;
  color: #666;
}

.checkbox {
  width: 16px;
  height: 16px;
  border: 1px solid #ccc;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 4px;
  cursor: pointer;
}

.checkbox.checked {
  background: var(--color-primary);
  border-color: var(--color-primary);
}

.agreement-row a {
  color: var(--color-link);
  text-decoration: none;
}
</style>
