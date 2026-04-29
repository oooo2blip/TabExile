<template>
  <div class="app">
    <div class="container">
      <header class="header">
        <h1 class="header-title">标签流放地</h1>
        <div class="burden-bar">
          <div v-if="userState">
            <div class="burden-track">
              <div 
                class="burden-fill" 
                :class="{
                  'warning': userState.percentage >= 70 && userState.percentage < 100,
                  'danger': userState.percentage >= 100
                }"
                :style="{ width: Math.min(userState.percentage, 100) + '%' }"
              ></div>
            </div>
            <div style="display: flex; align-items: center; gap: 8px; margin-top: 4px;">
              <span class="burden-value" :class="{ 'danger': userState.isOverThreshold }">
                {{ userState.burdenScore }} / {{ userState.maxBurdenScore }}
              </span>
              <span class="burden-label">负担值</span>
            </div>
          </div>
        </div>
      </header>

      <div v-if="userState?.isOverThreshold" class="burden-danger" style="margin-bottom: 20px;">
        ⚠️ 负担值已达上限！无法创建新内容或执行保留操作。请先流放部分内容。
      </div>
      <div v-else-if="userState?.percentage >= 70" class="burden-warning" style="margin-bottom: 20px;">
        ⚡ 负担值较高，请注意控制！
      </div>

      <nav class="nav">
        <router-link to="/" class="nav-link" :class="{ active: $route.path === '/' }">
          内容管理
        </router-link>
        <router-link to="/exile-records" class="nav-link" :class="{ active: $route.path === '/exile-records' }">
          流放记录
        </router-link>
      </nav>

      <router-view />
    </div>

    <Teleport to="body">
      <div v-if="toast.show" class="toast" :class="toast.type">
        {{ toast.message }}
      </div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, provide } from 'vue'
import { userStateApi } from './api'

const userState = ref(null)
const toast = ref({
  show: false,
  message: '',
  type: 'success'
})

let toastTimer = null
let refreshInterval = null

const showToast = (message, type = 'success') => {
  if (toastTimer) {
    clearTimeout(toastTimer)
  }
  
  toast.value = {
    show: true,
    message,
    type
  }
  
  toastTimer = setTimeout(() => {
    toast.value.show = false
  }, 3000)
}

provide('showToast', showToast)

const fetchUserState = async () => {
  try {
    const response = await userStateApi.get()
    if (response.data.success) {
      userState.value = response.data.data
    }
  } catch (error) {
    console.error('获取用户状态失败:', error)
  }
}

onMounted(() => {
  fetchUserState()
  
  refreshInterval = setInterval(() => {
    fetchUserState()
  }, 30000)
})

onUnmounted(() => {
  if (refreshInterval) {
    clearInterval(refreshInterval)
  }
})
</script>

<style scoped>
.app {
  min-height: 100vh;
  padding-bottom: 40px;
}

.burden-value.danger {
  color: var(--danger-color);
}
</style>
