<template>
  <div 
    class="app" 
    :class="{
      'burden-level-1': burdenLevel >= 1,
      'burden-level-2': burdenLevel >= 2,
      'burden-level-3': burdenLevel >= 3
    }"
    :style="appStyle"
  >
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
              <span v-if="userState.finalKeepCount !== undefined" class="final-keep-count">
                🌟 {{ userState.finalKeepCount }}/{{ userState.maxFinalKeepCount }}
              </span>
            </div>
          </div>
        </div>
      </header>

      <div v-if="userState?.needsForceDecision" class="burden-danger" style="margin-bottom: 20px;">
        ⚠️ {{ userState.isOverThreshold ? '负担值已达上限！' : '内容数量过多！' }}必须执行强制决策。
      </div>
      <div v-else-if="userState?.percentage >= 70" class="burden-warning" style="margin-bottom: 20px;">
        ⚡ 负担值较高，请注意控制！{{ userState.percentage >= 80 ? '操作将出现延迟...' : '' }}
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
import { ref, computed, onMounted, onUnmounted, provide } from 'vue'
import { userStateApi } from './api'

const userState = ref(null)
const toast = ref({
  show: false,
  message: '',
  type: 'success'
})

let toastTimer = null
let refreshInterval = null

const burdenLevel = computed(() => {
  if (!userState.value) return 0
  const pct = userState.value.percentage
  if (pct >= 90) return 3
  if (pct >= 70) return 2
  if (pct >= 50) return 1
  return 0
})

const appStyle = computed(() => {
  if (!userState.value) return {}
  const pct = userState.value.percentage
  
  const darkness = Math.min(0.4, pct / 250)
  
  const slowdownFactor = 1 + Math.pow(pct / 100, 1.5) * 3
  
  const baseTransition = 0.2
  const baseAnimation = 0.8
  
  return {
    '--burden-darkness': darkness,
    '--slowdown-factor': slowdownFactor,
    '--transition-duration': `${baseTransition * slowdownFactor}s`,
    '--animation-duration': `${baseAnimation * slowdownFactor}s`,
    '--action-delay': `${Math.min(1200, pct * 8)}ms`
  }
})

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
provide('userState', userState)
provide('burdenLevel', burdenLevel)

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
  transition: filter var(--transition-duration, 0.2s) ease,
              background-color var(--transition-duration, 0.2s) ease;
}

.app.burden-level-1 {
  filter: brightness(0.95) contrast(0.95);
}

.app.burden-level-2 {
  filter: brightness(0.85) contrast(0.9);
}

.app.burden-level-3 {
  filter: brightness(0.7) contrast(0.85);
}

.burden-value.danger {
  color: var(--danger-color);
}

.final-keep-count {
  font-size: 12px;
  color: var(--text-secondary);
  padding: 2px 8px;
  background-color: rgba(99, 102, 241, 0.1);
  border-radius: 4px;
}
</style>
