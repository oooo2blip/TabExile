<template>
  <div class="home-page">
    <div class="card">
      <h2 class="section-title">添加新内容</h2>
      <div class="form-group">
        <textarea
          v-model="newContentText"
          class="form-input"
          :disabled="isCreating || userState?.needsForceDecision || !canCreate"
          :placeholder="placeholderText"
          rows="3"
        ></textarea>
      </div>
      <button
        class="btn btn-primary"
        :disabled="isCreating || userState?.needsForceDecision || !canCreate || !newContentText.trim()"
        @click="handleCreateContent"
      >
        <span v-if="isCreating" class="loading-spinner"></span>
        <span v-else>创建内容</span>
      </button>
    </div>

    <div class="card">
      <div class="card-header">
        <h2 class="section-title" style="margin-bottom: 0;">
          当前内容 ({{ contents.length }})
        </h2>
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
        <TransitionGroup name="list">
          <div
            v-for="content in contents"
            :key="content.id"
            class="content-item card"
            :class="[
              content.isFinalKeep ? 'final-keep' : '',
              getValueScoreClass(content.valueScore),
              isRemoving[content.id] ? 'is-removing' : ''
            ]"
          >
            <div class="content-header" v-if="content.isFinalKeep || content.valueScore < 30">
              <span v-if="content.isFinalKeep" class="final-keep-badge">
                🌟 最终保留
              </span>
              <span v-else-if="content.valueScore < 30" class="low-value-warning">
                ⚠️ 内容正在失去意义...
              </span>
            </div>
            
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
              <div class="value-score-container">
                <span class="value-score-label">价值:</span>
                <div class="value-score-bar">
                  <div 
                    class="value-score-fill" 
                    :class="getValueScoreClass(content.valueScore)"
                    :style="{ width: content.valueScore + '%' }"
                  ></div>
                </div>
                <span class="value-score-text">{{ Math.round(content.valueScore) }}%</span>
              </div>
            </div>
            
            <div class="content-actions">
              <button
                class="btn btn-primary btn-sm"
                :disabled="isKeeping[content.id] || userState?.needsForceDecision || content.isFinalKeep"
                @click="handleKeepContent(content.id)"
              >
                <span v-if="isKeeping[content.id]" class="loading-spinner"></span>
                <span v-else>Keep (+24h)</span>
              </button>
              
              <button
                class="btn btn-gold btn-sm"
                :disabled="isFinalKeeping[content.id] || userState?.needsForceDecision || content.isFinalKeep || !canSetFinalKeep"
                @click="handleFinalKeep(content.id)"
                :title="content.isFinalKeep ? '已标记为最终保留' : (canSetFinalKeep ? '永久保留此内容（消耗25负担值）' : '最终保留数量已达上限')"
              >
                <span v-if="isFinalKeeping[content.id]" class="loading-spinner"></span>
                <span v-else>🌟 最终保留</span>
              </button>
              
              <button
                class="btn btn-danger btn-sm"
                :disabled="isExiling[content.id] || content.isFinalKeep"
                @click="handleExileContent(content)"
              >
                <span v-if="isExiling[content.id]" class="loading-spinner"></span>
                <span v-else>Exile</span>
              </button>
            </div>
          </div>
        </TransitionGroup>
      </div>
    </div>

    <Teleport to="body">
      <div v-if="showForceDecisionModal" class="modal-overlay" @click.self.prevent>
        <div class="modal-content">
          <h2 class="modal-title">⚠️ 必须执行决策</h2>
          <p class="modal-subtitle">
            {{ userState?.isOverThreshold 
              ? '负担值已达上限，无法继续操作。' 
              : '内容数量过多，系统压力过大。' 
            }}
            请选择以下任一操作：
          </p>
          
          <div style="margin-bottom: 20px;">
            <h3 style="font-size: 16px; font-weight: 600; margin-bottom: 12px;">选项一：选择流放内容</h3>
            <p style="font-size: 13px; color: var(--text-secondary); margin-bottom: 12px;">
              选择要流放的内容（至少选择 {{ minItemsToExile }} 条）：
            </p>
            
            <div v-if="exileableContents.length === 0" style="padding: 20px; text-align: center; color: var(--text-secondary);">
              没有可流放的内容（所有内容都已标记为最终保留）
            </div>
            
            <div v-else style="max-height: 300px; overflow-y: auto;">
              <div 
                v-for="content in exileableContents" 
                :key="content.id"
                class="checkbox-item"
                :class="{ selected: selectedForExile.includes(content.id) }"
                @click="toggleExileSelection(content.id)"
              >
                <input 
                  type="checkbox" 
                  :checked="selectedForExile.includes(content.id)"
                  @change.stop
                >
                <label>
                  <div class="checkbox-text">{{ truncateText(content.text, 50) }}</div>
                  <div class="checkbox-meta">
                    剩余: {{ formatRemainingTime(content.remainingSeconds) }} | 
                    价值: {{ Math.round(content.valueScore) }}%
                  </div>
                </label>
              </div>
            </div>
          </div>
          
          <div style="margin-bottom: 20px; text-align: center; color: var(--text-secondary);">
            或
          </div>
          
          <div style="margin-bottom: 20px;">
            <h3 style="font-size: 16px; font-weight: 600; margin-bottom: 12px;">选项二：选择一条最终保留</h3>
            <p style="font-size: 13px; color: var(--text-secondary); margin-bottom: 12px;">
              选择一条内容标记为"最终保留"（消耗25负担值，可永久保留）：
            </p>
            
            <div v-if="!canSetFinalKeep && finalKeepableContents.length > 0" style="padding: 12px; background-color: #fef2f2; border-radius: 8px; margin-bottom: 12px;">
              <p style="font-size: 13px; color: #991b1b;">
                ⚠️ 最终保留数量已达上限 ({{ userState?.finalKeepCount }}/{{ userState?.maxFinalKeepCount }})
              </p>
            </div>
            
            <div v-if="finalKeepableContents.length === 0" style="padding: 20px; text-align: center; color: var(--text-secondary);">
              没有可标记为最终保留的内容
            </div>
            
            <div v-else style="max-height: 200px; overflow-y: auto;">
              <div 
                v-for="content in finalKeepableContents" 
                :key="content.id"
                class="checkbox-item"
                :class="{ selected: selectedForFinalKeep === content.id }"
                @click="selectForFinalKeep(content.id)"
              >
                <input 
                  type="radio" 
                  :checked="selectedForFinalKeep === content.id"
                  @change.stop
                >
                <label>
                  <div class="checkbox-text">{{ truncateText(content.text, 50) }}</div>
                  <div class="checkbox-meta">
                    剩余: {{ formatRemainingTime(content.remainingSeconds) }} | 
                    价值: {{ Math.round(content.valueScore) }}%
                  </div>
                </label>
              </div>
            </div>
          </div>
          
          <div class="modal-actions">
            <button 
              class="btn btn-danger btn-lg" 
              :disabled="selectedForExile.length < minItemsToExile || isPerformingAction"
              @click="performBatchExile"
            >
              <span v-if="isPerformingAction" class="loading-spinner"></span>
              <span v-else>流放选中内容 ({{ selectedForExile.length }}条)</span>
            </button>
            <button 
              class="btn btn-gold btn-lg" 
              :disabled="!selectedForFinalKeep || !canSetFinalKeep || isPerformingAction"
              @click="performFinalKeep"
            >
              <span v-if="isPerformingAction" class="loading-spinner"></span>
              <span v-else>🌟 标记为最终保留</span>
            </button>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, inject, watch } from 'vue'
import { contentApi, userStateApi } from '../api'

const showToast = inject('showToast')
const userState = inject('userState')

const newContentText = ref('')
const contents = ref([])
const isLoading = ref(false)
const isCreating = ref(false)
const isKeeping = ref({})
const isExiling = ref({})
const isFinalKeeping = ref({})
const isRemoving = ref({})
const showForceDecisionModal = ref(false)
const selectedForExile = ref([])
const selectedForFinalKeep = ref(null)
const isPerformingAction = ref(false)

let countdownInterval = null
let refreshInterval = null

const exileMessages = [
  '它走了...再也不会回来了。',
  '这份记忆，随风消散。',
  '有些东西，注定要被遗忘。',
  '再见了，曾经的思绪。',
  '放下，才能继续前行。',
  '时间会冲淡一切，包括这些文字。',
  '它们去了更好的地方...也许吧。',
  '这是一个艰难的决定，但也是必要的。',
  '每一次流放，都是一次解脱。',
  '标签流放地欢迎你，新的居民。'
]

const canCreate = computed(() => {
  if (!userState.value) return true
  return !userState.value.isOverThreshold && 
         (userState.value.activeContentCount === undefined || 
          userState.value.activeContentCount < 15)
})

const canSetFinalKeep = computed(() => {
  if (!userState.value) return true
  if (userState.value.finalKeepCount === undefined || 
      userState.value.maxFinalKeepCount === undefined) {
    return true
  }
  return userState.value.finalKeepCount < userState.value.maxFinalKeepCount
})

const placeholderText = computed(() => {
  if (userState.value?.needsForceDecision) {
    return '必须先执行强制决策才能创建新内容...'
  }
  if (!canCreate.value) {
    return '内容数量已达上限或负担值过高...'
  }
  return '输入内容...'
})

const exileableContents = computed(() => {
  return contents.value.filter(c => !c.isFinalKeep)
})

const finalKeepableContents = computed(() => {
  return contents.value.filter(c => !c.isFinalKeep)
})

const minItemsToExile = computed(() => {
  if (!userState.value) return 1
  const overage = Math.max(1, (userState.value.activeContentCount || 0) - 8)
  return Math.min(5, Math.max(1, overage))
})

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

const getValueScoreClass = (score) => {
  if (score >= 70) return 'high'
  if (score >= 30) return 'medium'
  return 'low'
}

const truncateText = (text, maxLength) => {
  if (text.length <= maxLength) return text
  return text.substring(0, maxLength) + '...'
}

const getRandomExileMessage = () => {
  return exileMessages[Math.floor(Math.random() * exileMessages.length)]
}

const getActionDelay = () => {
  if (!userState.value) return 0
  const pct = userState.value.percentage || 0
  return Math.min(800, pct * 5)
}

const delay = (ms) => new Promise(resolve => setTimeout(resolve, ms))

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
      userState.value = response.data.data
    }
  } catch (error) {
    console.error('获取用户状态失败:', error)
  }
}

const refreshContents = () => {
  fetchContents()
  fetchUserState()
}

const handleCreateContent = async () => {
  const text = newContentText.value.trim()
  if (!text || userState.value?.needsForceDecision) return
  
  await delay(getActionDelay())
  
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

const handleKeepContent = async (id) => {
  if (isKeeping.value[id] || userState.value?.needsForceDecision) return
  
  await delay(getActionDelay())
  
  isKeeping.value = { ...isKeeping.value, [id]: true }
  try {
    const response = await contentApi.keep(id)
    if (response.data.success) {
      showToast('保留成功！+24小时，负担值+10', 'success')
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

const handleFinalKeep = async (id) => {
  if (isFinalKeeping.value[id] || userState.value?.needsForceDecision || !canSetFinalKeep.value) return
  
  await delay(getActionDelay())
  
  isFinalKeeping.value = { ...isFinalKeeping.value, [id]: true }
  try {
    const response = await contentApi.finalKeep(id)
    if (response.data.success) {
      showToast('🌟 已标记为最终保留！负担值+25', 'success')
      refreshContents()
    } else {
      showToast(response.data.message || '操作失败', 'error')
    }
  } catch (error) {
    const message = error.response?.data?.message || '操作失败'
    showToast(message, 'error')
  } finally {
    isFinalKeeping.value = { ...isFinalKeeping.value, [id]: false }
  }
}

const handleExileContent = async (content) => {
  if (isExiling.value[content.id] || content.isFinalKeep) return
  
  if (!confirm('确定要流放该内容吗？此操作不可恢复。')) {
    return
  }
  
  await delay(getActionDelay())
  
  isRemoving.value = { ...isRemoving.value, [content.id]: true }
  isExiling.value = { ...isExiling.value, [content.id]: true }
  
  await delay(300)
  
  try {
    const response = await contentApi.exile(content.id)
    if (response.data.success) {
      showToast(getRandomExileMessage(), 'warning')
      contents.value = contents.value.filter(c => c.id !== content.id)
      fetchUserState()
    } else {
      showToast(response.data.message || '流放失败', 'error')
      isRemoving.value = { ...isRemoving.value, [content.id]: false }
    }
  } catch (error) {
    const message = error.response?.data?.message || '流放失败'
    showToast(message, 'error')
    isRemoving.value = { ...isRemoving.value, [content.id]: false }
  } finally {
    isExiling.value = { ...isExiling.value, [content.id]: false }
  }
}

const toggleExileSelection = (id) => {
  const index = selectedForExile.value.indexOf(id)
  if (index > -1) {
    selectedForExile.value.splice(index, 1)
  } else {
    selectedForExile.value.push(id)
  }
}

const selectForFinalKeep = (id) => {
  selectedForFinalKeep.value = selectedForFinalKeep.value === id ? null : id
}

const performBatchExile = async () => {
  if (selectedForExile.value.length < minItemsToExile.value || isPerformingAction.value) return
  
  isPerformingAction.value = true
  
  try {
    const response = await contentApi.batchExile(selectedForExile.value)
    if (response.data.success) {
      showToast(`已流放 ${selectedForExile.value.length} 条内容`, 'success')
      selectedForExile.value = []
      showForceDecisionModal.value = false
      refreshContents()
    } else {
      showToast(response.data.message || '操作失败', 'error')
    }
  } catch (error) {
    const message = error.response?.data?.message || '操作失败'
    showToast(message, 'error')
  } finally {
    isPerformingAction.value = false
  }
}

const performFinalKeep = async () => {
  if (!selectedForFinalKeep.value || !canSetFinalKeep.value || isPerformingAction.value) return
  
  isPerformingAction.value = true
  
  try {
    const response = await contentApi.finalKeep(selectedForFinalKeep.value)
    if (response.data.success) {
      showToast('🌟 已标记为最终保留！请继续流放其他内容减轻负担。', 'success')
      selectedForFinalKeep.value = null
      refreshContents()
    } else {
      showToast(response.data.message || '操作失败', 'error')
    }
  } catch (error) {
    const message = error.response?.data?.message || '操作失败'
    showToast(message, 'error')
  } finally {
    isPerformingAction.value = false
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

watch(() => userState.value?.needsForceDecision, (needsDecision) => {
  if (needsDecision) {
    showForceDecisionModal.value = true
    selectedForExile.value = []
    selectedForFinalKeep.value = null
  } else {
    showForceDecisionModal.value = false
  }
}, { immediate: true })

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
.home-page {
  transition: all calc(0.3s * var(--slowdown-factor, 1)) ease;
}

.content-header {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}

.value-score-container {
  display: flex;
  align-items: center;
  gap: 6px;
}

.value-score-label {
  font-size: 12px;
  color: var(--text-secondary);
}

.value-score-text {
  font-size: 12px;
  font-weight: 600;
  min-width: 36px;
}

.list-enter-active,
.list-leave-active {
  transition: all calc(0.5s * var(--slowdown-factor, 1)) ease;
}

.list-enter-from {
  opacity: 0;
  transform: translateY(-10px);
}

.list-leave-to {
  opacity: 0;
  transform: translateX(20px);
}

.list-move {
  transition: transform calc(0.5s * var(--slowdown-factor, 1)) ease;
}

.checkbox-item input[type="radio"] {
  width: 20px;
  height: 20px;
  cursor: pointer;
  margin-top: 2px;
}
</style>
