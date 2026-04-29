<template>
  <div class="home-page">
    <div class="card">
      <h2 class="section-title">添加新内容</h2>
      <div class="form-group">
        <textarea
          v-model="newContentText"
          class="form-input"
          :disabled="isCreating || isOverThreshold"
          placeholder="输入内容..."
          rows="3"
        ></textarea>
      </div>
      <button
        class="btn btn-primary"
        :disabled="isCreating || isOverThreshold || !newContentText.trim()"
        @click="createContent"
      >
        <span v-if="isCreating" class="loading-spinner"></span>
        <span v-else>创建内容</span>
      </button>
    </div>

    <div class="card">
      <div class="card-header">
        <h2 class="section-title" style="margin-bottom: 0;">当前内容 ({{ contents.length }})</h2>
        <button class="btn btn-outline btn-sm" @click="refreshContents">
          刷新
        </button>
      </div>

      <div v-if="isLoading" class="empty-state">
        <div class="loading-spinner" style="width: 32px; height: 32px;"></div>
        <p style="margin-top: 12px;">加载中...</p>
      </div>

      <div v-else-if="contents.length === 0" class="empty-state">
        <div class="empty-state-icon">📝</div>
        <p>暂无内容，创建一个新内容开始吧！</p>
      </div>

      <div v-else>
        <div
          v-for="content in contents"
          :key="content.id"
          class="content-item card"
          style="margin-bottom: 16px; padding: 16px;"
        >
          <p class="content-text">{{ content.text }}</p>
          <div class="content-meta">
            <div
              class="countdown"
              :class="{ urgent: getRemainingSeconds(content) < 3600 }"
            >
              ⏱️ {{ formatRemainingTime(getRemainingSeconds(content)) }}
            </div>
            <div v-if="content.keepCount > 0">
              已保留 {{ content.keepCount }} 次
            </div>
          </div>
          <div class="content-actions">
            <button
              class="btn btn-primary btn-sm"
              :disabled="isKeeping[content.id] || isOverThreshold"
              @click="keepContent(content.id)"
            >
              <span v-if="isKeeping[content.id]" class="loading-spinner"></span>
              <span v-else>Keep (+24h)</span>
            </button>
            <button
              class="btn btn-danger btn-sm"
              :disabled="isExiling[content.id]"
              @click="exileContent(content.id)"
            >
              <span v-if="isExiling[content.id]" class="loading-spinner"></span>
              <span v-else>Exile</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, inject } from 'vue'
import { contentApi, userStateApi } from '../api'

const showToast = inject('showToast')

const newContentText = ref('')
const contents = ref([])
const isLoading = ref(false)
const isCreating = ref(false)
const isKeeping = ref({})
const isExiling = ref({})
const isOverThreshold = ref(false)

let countdownInterval = null
let refreshInterval = null

const formatRemainingTime = (seconds) => {
  if (seconds <= 0) return '已过期'
  
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60
  
  if (hours > 0) {
    return `${hours}时${minutes}分${secs}秒`
  } else if (minutes > 0) {
    return `${minutes}分${secs}秒`
  } else {
    return `${secs}秒`
  }
}

const getRemainingSeconds = (content) => {
  if (!content.remainingSeconds) return 0
  return content.remainingSeconds
}

const fetchContents = async () => {
  isLoading.value = true
  try {
    const response = await contentApi.getAll()
    if (response.data.success) {
      contents.value = response.data.data
    }
  } catch (error) {
    console.error('获取内容列表失败:', error)
    showToast('获取内容列表失败', 'error')
  } finally {
    isLoading.value = false
  }
}

const fetchUserState = async () => {
  try {
    const response = await userStateApi.get()
    if (response.data.success) {
      isOverThreshold.value = response.data.data.isOverThreshold
    }
  } catch (error) {
    console.error('获取用户状态失败:', error)
  }
}

const refreshContents = () => {
  fetchContents()
  fetchUserState()
}

const createContent = async () => {
  const text = newContentText.value.trim()
  if (!text || isOverThreshold.value) return
  
  isCreating.value = true
  try {
    const response = await contentApi.create(text)
    if (response.data.success) {
      newContentText.value = ''
      showToast('内容创建成功！', 'success')
      refreshContents()
    } else {
      showToast(response.data.message || '创建失败', 'error')
    }
  } catch (error) {
    const message = error.response?.data?.message || '创建失败'
    showToast(message, 'error')
  } finally {
    isCreating.value = false
  }
}

const keepContent = async (id) => {
  if (isKeeping.value[id] || isOverThreshold.value) return
  
  isKeeping.value = { ...isKeeping.value, [id]: true }
  try {
    const response = await contentApi.keep(id)
    if (response.data.success) {
      showToast('保留成功！+24小时', 'success')
      refreshContents()
    } else {
      showToast(response.data.message || '保留失败', 'error')
    }
  } catch (error) {
    const message = error.response?.data?.message || '保留失败'
    showToast(message, 'error')
  } finally {
    isKeeping.value = { ...isKeeping.value, [id]: false }
  }
}

const exileContent = async (id) => {
  if (isExiling.value[id]) return
  
  if (!confirm('确定要流放该内容吗？此操作不可恢复。')) {
    return
  }
  
  isExiling.value = { ...isExiling.value, [id]: true }
  try {
    const response = await contentApi.exile(id)
    if (response.data.success) {
      showToast('流放成功！', 'success')
      refreshContents()
    } else {
      showToast(response.data.message || '流放失败', 'error')
    }
  } catch (error) {
    const message = error.response?.data?.message || '流放失败'
    showToast(message, 'error')
  } finally {
    isExiling.value = { ...isExiling.value, [id]: false }
  }
}

const updateCountdowns = () => {
  contents.value = contents.value.map(content => {
    if (content.remainingSeconds > 0) {
      return {
        ...content,
        remainingSeconds: content.remainingSeconds - 1
      }
    }
    return content
  })
}

onMounted(() => {
  refreshContents()
  
  countdownInterval = setInterval(updateCountdowns, 1000)
  
  refreshInterval = setInterval(() => {
    fetchContents()
    fetchUserState()
  }, 30000)
})

onUnmounted(() => {
  if (countdownInterval) {
    clearInterval(countdownInterval)
  }
  if (refreshInterval) {
    clearInterval(refreshInterval)
  }
})
</script>

<style scoped>
.content-item {
  transition: all 0.2s ease;
}

.content-item:hover {
  box-shadow: var(--shadow-md);
}

textarea.form-input {
  resize: vertical;
  min-height: 80px;
}
</style>
