<template>
  <el-dialog v-model="visible" title="导出对话" width="400px">
    <el-form label-width="80px">
      <el-form-item label="导出格式">
        <el-select v-model="format" style="width: 100%">
          <el-option label="Markdown (.md)" value="md" />
          <el-option label="文本文件 (.txt)" value="txt" />
          <el-option label="JSON (.json)" value="json" />
        </el-select>
      </el-form-item>
      
      <el-form-item label="包含内容">
        <el-checkbox v-model="includeTimestamp">时间戳</el-checkbox>
        <el-checkbox v-model="includeRole">角色标识</el-checkbox>
      </el-form-item>
    </el-form>
    
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="handleExport">
        <el-icon><Download /></el-icon>
        导出
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, defineProps, defineEmits, watch } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: Boolean,
  messages: {
    type: Array,
    default: () => []
  },
  title: {
    type: String,
    default: '对话'
  }
})

const emit = defineEmits(['update:modelValue'])

const visible = ref(false)
const format = ref('md')
const includeTimestamp = ref(true)
const includeRole = ref(true)

watch(() => props.modelValue, (val) => {
  visible.value = val
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

function formatTime(timeStr) {
  if (!timeStr) return ''
  return new Date(timeStr).toLocaleString('zh-CN')
}

function generateContent() {
  const lines = []
  
  if (format.value === 'md') {
    lines.push(`# ${props.title}`)
    lines.push('')
    lines.push(`导出时间: ${new Date().toLocaleString('zh-CN')}`)
    lines.push('')
    lines.push('---')
    lines.push('')
    
    for (const msg of props.messages) {
      if (includeRole.value) {
        const role = msg.role === 'user' ? '👤 用户' : '🤖 AI 助手'
        lines.push(`**${role}**`)
      }
      
      if (includeTimestamp.value && msg.createdAt) {
        lines.push(`*${formatTime(msg.createdAt)}*`)
      }
      
      lines.push('')
      lines.push(msg.content)
      lines.push('')
      lines.push('---')
      lines.push('')
    }
  } else if (format.value === 'txt') {
    lines.push(props.title)
    lines.push('='.repeat(50))
    lines.push(`导出时间: ${new Date().toLocaleString('zh-CN')}`)
    lines.push('')
    
    for (const msg of props.messages) {
      if (includeRole.value) {
        const role = msg.role === 'user' ? '用户' : 'AI 助手'
        lines.push(`[${role}]`)
      }
      
      if (includeTimestamp.value && msg.createdAt) {
        lines.push(`时间: ${formatTime(msg.createdAt)}`)
      }
      
      lines.push(msg.content)
      lines.push('')
      lines.push('-'.repeat(50))
      lines.push('')
    }
  } else if (format.value === 'json') {
    return JSON.stringify({
      title: props.title,
      exportTime: new Date().toISOString(),
      messages: props.messages.map(msg => ({
        role: msg.role,
        content: msg.content,
        createdAt: msg.createdAt
      }))
    }, null, 2)
  }
  
  return lines.join('\n')
}

function handleExport() {
  const content = generateContent()
  const filename = `${props.title}_${new Date().toISOString().slice(0, 10)}`
  
  let mimeType = 'text/plain'
  let extension = 'txt'
  
  if (format.value === 'md') {
    mimeType = 'text/markdown'
    extension = 'md'
  } else if (format.value === 'json') {
    mimeType = 'application/json'
    extension = 'json'
  }
  
  const blob = new Blob([content], { type: mimeType })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `${filename}.${extension}`
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  URL.revokeObjectURL(url)
  
  ElMessage.success('导出成功')
  visible.value = false
}
</script>