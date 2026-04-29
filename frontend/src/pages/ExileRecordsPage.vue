<template>
  <div class="exile-records-page">
    <div class="card">
      <div class="card-header">
        <h2 class="section-title" style="margin-bottom: 0;">流放记录 ({{ records.length }})</h2>
        <button class="btn btn-outline btn-sm" @click="fetchRecords">
          刷新
        </button>
      </div>

      <div v-if="isLoading" class="empty-state">
        <div class="loading-spinner" style="width: 32px; height: 32px;"></div>
        <p style="margin-top: 12px;">加载中...</p>
      </div>

      <div v-else-if="records.length === 0" class="empty-state">
        <div class="empty-state-icon">🗑️</div>
        <p>暂无流放记录</p>
      </div>

      <div v-else>
        <div
          v-for="record in records"
          :key="record.id"
          class="record-item"
        >
          <p class="record-summary">{{ record.contentSummary }}</p>
          <div class="record-meta">
            <div class="record-badge" :class="getBadgeClass(record.exileType)">
              {{ getTypeLabel(record.exileType) }}
            </div>
            <span>{{ formatDate(record.exiledAt) }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { exileRecordApi } from '../api'

const records = ref([])
const isLoading = ref(false)

const getTypeLabel = (type) => {
  if (type === 'MANUAL') return '手动流放'
  if (type === 'AUTO_EXPIRED') return '自动过期'
  return type
}

const getBadgeClass = (type) => {
  if (type === 'MANUAL') return 'manual'
  if (type === 'AUTO_EXPIRED') return 'auto'
  return ''
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const fetchRecords = async () => {
  isLoading.value = true
  try {
    const response = await exileRecordApi.getAll()
    if (response.data.success) {
      records.value = response.data.data
    }
  } catch (error) {
    console.error('获取流放记录失败:', error)
  } finally {
    isLoading.value = false
  }
}

onMounted(() => {
  fetchRecords()
})
</script>

<style scoped>
.record-item {
  transition: background-color 0.2s ease;
}

.record-item:hover {
  background-color: var(--bg-color);
  border-radius: 8px;
}
</style>
