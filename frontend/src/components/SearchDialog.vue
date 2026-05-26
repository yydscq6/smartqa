<template>
  <el-dialog v-model="visible" title="搜索消息" width="600px" class="search-dialog">
    <div class="search-input">
      <el-input
        v-model="keyword"
        placeholder="输入关键词搜索..."
        prefix-icon="Search"
        size="large"
        clearable
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button @click="handleSearch">
            搜索
          </el-button>
        </template>
      </el-input>
    </div>
    
    <div v-if="searchResults.length > 0" class="search-results">
      <div class="results-header">
        <span>找到 {{ searchResults.length }} 条结果</span>
      </div>
      
      <div
        v-for="(result, index) in searchResults"
        :key="index"
        class="result-item"
        @click="goToMessage(result)"
      >
        <div class="result-header">
          <el-tag :type="result.role === 'user' ? '' : 'success'" size="small">
            {{ result.role === 'user' ? '用户' : 'AI' }}
          </el-tag>
          <span class="result-conv">{{ result.conversationTitle || '对话' }}</span>
          <span class="result-time">{{ formatTime(result.createdAt) }}</span>
        </div>
        <div class="result-content" v-html="highlightKeyword(result.content)" />
      </div>
    </div>
    
    <el-empty v-else-if="hasSearched" description="未找到相关消息" />
  </el-dialog>
</template>

<script setup>
import { ref, defineProps, defineEmits, watch } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const props = defineProps({
  modelValue: Boolean
})

const emit = defineEmits(['update:modelValue'])
const router = useRouter()

const visible = ref(false)
const keyword = ref('')
const searchResults = ref([])
const hasSearched = ref(false)
const loading = ref(false)

watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val) {
    keyword.value = ''
    searchResults.value = []
    hasSearched.value = false
  }
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

function formatTime(timeStr) {
  if (!timeStr) return ''
  return new Date(timeStr).toLocaleString('zh-CN')
}

function highlightKeyword(text) {
  if (!keyword.value || !text) return text
  
  const escapedKeyword = keyword.value.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
  const regex = new RegExp(`(${escapedKeyword})`, 'gi')
  return text.replace(regex, '<mark>$1</mark>')
}

async function handleSearch() {
  if (!keyword.value.trim()) return
  
  loading.value = true
  hasSearched.value = true
  
  try {
    // This would need a search API endpoint
    // For now, we'll search through loaded conversations
    const convRes = await request.get('/chat/conversations')
    const conversations = convRes.data
    
    const results = []
    
    for (const conv of conversations) {
      const msgRes = await request.get(`/chat/messages/${conv.id}`)
      const messages = msgRes.data
      
      for (const msg of messages) {
        if (msg.content && msg.content.toLowerCase().includes(keyword.value.toLowerCase())) {
          results.push({
            ...msg,
            conversationId: conv.id,
            conversationTitle: conv.title
          })
        }
      }
    }
    
    searchResults.value = results
  } catch (error) {
    console.error('Search failed:', error)
  } finally {
    loading.value = false
  }
}

function goToMessage(result) {
  visible.value = false
  router.push({
    path: '/',
    query: { conversation: result.conversationId }
  })
}
</script>

<style lang="scss" scoped>
.search-dialog {
  :deep(.el-dialog__body) {
    padding: 20px;
  }
}

.search-input {
  margin-bottom: 20px;
}

.results-header {
  margin-bottom: 12px;
  color: #666;
  font-size: 14px;
}

.result-item {
  padding: 12px;
  margin-bottom: 8px;
  background: #f5f7fa;
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.2s;
  
  &:hover {
    background: #ecf5ff;
  }
}

.result-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.result-conv {
  font-size: 12px;
  color: #999;
}

.result-time {
  margin-left: auto;
  font-size: 12px;
  color: #999;
}

.result-content {
  font-size: 14px;
  line-height: 1.5;
  color: #333;
  
  :deep(mark) {
    background: #ffd54f;
    padding: 0 2px;
    border-radius: 2px;
  }
}
</style>