<template>
  <div class="chat-container">
    <div class="conversation-sidebar" :class="{ collapsed: sidebarCollapsed }">
      <div class="sidebar-header">
        <el-button type="primary" @click="createNewChat" style="width: 100%">
          <el-icon><Plus /></el-icon>
          {{ $t('chat.newChat') }}
        </el-button>
      </div>
      <div class="conversation-list">
        <div
          v-for="conv in chatStore.conversations"
          :key="conv.id"
          :class="['conversation-item', { active: chatStore.currentConversation?.id === conv.id }]"
          @click="selectConversation(conv)"
        >
          <div class="conv-info">
            <el-icon><ChatLineRound /></el-icon>
            <span class="conv-title">{{ conv.title || $t('chat.newChat') }}</span>
          </div>
          <el-button type="danger" icon="Delete" text size="small" @click.stop="deleteConversation(conv.id)" />
        </div>
        <el-empty v-if="chatStore.conversations.length === 0" :description="$t('common.noData')" />
      </div>
    </div>
    <div class="chat-main">
      <div class="chat-header">
        <h3>{{ chatStore.currentConversation?.title || $t('chat.newChat') }}</h3>
        <div class="header-actions">
          <el-select v-model="selectedModel" :placeholder="$t('chat.selectModel')" size="small">
            <el-option v-for="model in models" :key="model.modelName" :label="model.displayName" :value="model.modelName" />
          </el-select>
        </div>
      </div>
      <div ref="messagesContainer" class="messages-container">
        <div class="messages-list">
          <div v-for="(msg, index) in chatStore.messages" :key="index" :class="['message-item', msg.role]">
            <div class="message-avatar">
              <el-avatar v-if="msg.role === 'user'" icon="User" />
              <el-avatar v-else icon="Monitor" style="background: #409eff" />
            </div>
            <div class="message-content">
              <div class="message-header">
                <span class="role-name">{{ msg.role === 'user' ? $t('chat.user') : $t('chat.assistant') }}</span>
                <span class="message-time">{{ formatTime(msg.createdAt) }}</span>
              </div>
              <div class="message-text" v-html="renderMarkdown(msg.content)" />
            </div>
          </div>
          <div v-if="chatStore.loading" class="message-item assistant">
            <div class="message-avatar"><el-avatar icon="Monitor" style="background: #409eff" /></div>
            <div class="message-content">
              <div class="message-text typing"><span class="dot"></span><span class="dot"></span><span class="dot"></span></div>
            </div>
          </div>
          <div v-if="chatStore.messages.length === 0 && !chatStore.loading" class="empty-state">
            <el-icon :size="64" color="#c0c4cc"><ChatDotRound /></el-icon>
            <h3>{{ $t('chat.emptyTitle') }}</h3>
            <p>{{ $t('chat.emptyDesc') }}</p>
          </div>
        </div>
      </div>
      <div class="input-area">
        <div class="input-wrapper">
          <el-input ref="inputRef" v-model="inputMessage" type="textarea" :rows="1" :autosize="{ minRows: 1, maxRows: 4 }" :placeholder="$t('chat.sendPlaceholder')" @keydown="handleKeydown" :disabled="chatStore.loading" />
          <el-button type="primary" :icon="chatStore.loading ? 'Loading' : 'Promotion'" :loading="chatStore.loading" @click="sendMessage" :disabled="!inputMessage.trim()">{{ $t('common.send') }}</el-button>
        </div>
      </div>
    </div>
    <ShortcutHelpDialog v-model="showShortcutsHelp" :shortcuts="shortcuts" />
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useChatStore } from '@/stores/chat'
import { useThemeStore } from '@/stores/theme'
import { useKeyboardShortcuts } from '@/composables/useKeyboardShortcuts'
import { marked } from 'marked'
import hljs from 'highlight.js'
import 'highlight.js/styles/github-dark.css'
import ShortcutHelpDialog from '@/components/ShortcutHelpDialog.vue'

const chatStore = useChatStore()
const themeStore = useThemeStore()
const inputMessage = ref('')
const messagesContainer = ref(null)
const inputRef = ref(null)
const selectedModel = ref('')
const models = ref([])
const sidebarCollapsed = ref(false)

const { shortcuts, showHelpDialog: showShortcutsHelp, registerShortcut } = useKeyboardShortcuts()
registerShortcut('newChat', createNewChat)
registerShortcut('send', () => { if (inputMessage.value.trim()) sendMessage() })
registerShortcut('toggleTheme', () => themeStore.toggleTheme())
registerShortcut('toggleSidebar', () => { sidebarCollapsed.value = !sidebarCollapsed.value })
registerShortcut('focusInput', () => { if (inputRef.value) inputRef.value.focus() })
registerShortcut('showHelp', () => { showShortcutsHelp.value = !showShortcutsHelp.value })

marked.setOptions({
  highlight: function(code, lang) {
    if (lang && hljs.getLanguage(lang)) return hljs.highlight(code, { language: lang }).value
    return hljs.highlightAuto(code).value
  },
  breaks: true
})

function renderMarkdown(text) { return text ? marked(text) : '' }
function formatTime(timeStr) { return timeStr ? new Date(timeStr).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' }) : '' }
function scrollToBottom() { nextTick(() => { if (messagesContainer.value) messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight }) }

async function loadConversations() { await chatStore.getConversations() }
async function selectConversation(conv) { chatStore.setCurrentConversation(conv); await chatStore.getMessages(conv.id); scrollToBottom() }
function createNewChat() { chatStore.setCurrentConversation(null); chatStore.messages = []; inputMessage.value = '' }

async function deleteConversation(convId) {
  try { await ElMessageBox.confirm('确定要删除这个对话吗？', '提示', { type: 'warning' }); await chatStore.deleteConversation(convId); ElMessage.success('删除成功') } catch {}
}

async function sendMessage() {
  const message = inputMessage.value.trim()
  if (!message || chatStore.loading) return
  chatStore.addMessage({ role: 'user', content: message, createdAt: new Date().toISOString() })
  chatStore.addMessage({ role: 'assistant', content: '', createdAt: new Date().toISOString() })
  inputMessage.value = ''
  scrollToBottom()
  try {
    const result = await chatStore.sendMessage(message, chatStore.currentConversation?.id)
    if (!chatStore.currentConversation && result.conversationId) {
      await loadConversations()
      const newConv = chatStore.conversations.find(c => c.id === result.conversationId)
      if (newConv) chatStore.setCurrentConversation(newConv)
    }
  } catch (error) { ElMessage.error('发送失败：' + (error.message || '未知错误')); chatStore.messages.pop() }
}

function handleKeydown(e) { if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); sendMessage() } }

async function loadModels() {
  models.value = [{ modelName: 'MiMo-v2.5-pro', displayName: 'MiMo v2.5 Pro' }, { modelName: 'deepseek-chat', displayName: 'DeepSeek Chat' }]
  selectedModel.value = models.value[0]?.modelName || ''
}

onMounted(() => { loadConversations(); loadModels() })
watch(() => chatStore.messages.length, scrollToBottom)
</script>

<style lang="scss" scoped>
.chat-container { display: flex; height: calc(100vh - 120px); background: #fff; border-radius: 8px; overflow: hidden; }
.conversation-sidebar { width: 260px; background: #f5f7fa; border-right: 1px solid #e6e6e6; display: flex; flex-direction: column; transition: width 0.3s; &.collapsed { width: 0; overflow: hidden; } }
.sidebar-header { padding: 16px; border-bottom: 1px solid #e6e6e6; }
.conversation-list { flex: 1; overflow-y: auto; padding: 8px; }
.conversation-item { display: flex; align-items: center; justify-content: space-between; padding: 12px; margin-bottom: 4px; border-radius: 6px; cursor: pointer; transition: all 0.2s; &:hover { background: #e6e8eb; } &.active { background: #ecf5ff; color: #409eff; } .conv-info { display: flex; align-items: center; gap: 8px; flex: 1; overflow: hidden; } .conv-title { white-space: nowrap; overflow: hidden; text-overflow: ellipsis; font-size: 14px; } }
.chat-main { flex: 1; display: flex; flex-direction: column; }
.chat-header { padding: 16px 20px; border-bottom: 1px solid #e6e6e6; display: flex; align-items: center; justify-content: space-between; h3 { margin: 0; font-size: 16px; color: #333; } .header-actions { display: flex; align-items: center; gap: 8px; } }
.messages-container { flex: 1; overflow-y: auto; padding: 20px; }
.messages-list { max-width: 800px; margin: 0 auto; }
.message-item { display: flex; gap: 12px; margin-bottom: 24px; &.assistant .message-content { background: #f4f4f5; } }
.message-avatar { flex-shrink: 0; }
.message-content { flex: 1; background: #ecf5ff; border-radius: 8px; padding: 12px 16px; }
.message-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; .role-name { font-weight: 600; font-size: 14px; color: #333; } .message-time { font-size: 12px; color: #999; } }
.message-text { font-size: 14px; line-height: 1.6; color: #333; word-break: break-word; :deep(p) { margin: 8px 0; } :deep(pre) { background: #1e1e1e; color: #d4d4d4; padding: 16px; border-radius: 6px; overflow-x: auto; } :deep(code) { font-family: Consolas, Monaco, monospace; } :deep(ul), :deep(ol) { padding-left: 20px; } }
.typing { display: flex; gap: 4px; padding: 8px 0; .dot { width: 8px; height: 8px; background: #409eff; border-radius: 50%; animation: typing 1.4s infinite ease-in-out both; &:nth-child(1) { animation-delay: -0.32s; } &:nth-child(2) { animation-delay: -0.16s; } } }
@keyframes typing { 0%, 80%, 100% { transform: scale(0); } 40% { transform: scale(1); } }
.empty-state { text-align: center; padding: 60px 0; color: #909399; h3 { margin: 16px 0 8px; font-size: 18px; color: #606266; } p { margin: 0; font-size: 14px; } }
.input-area { padding: 16px 20px; border-top: 1px solid #e6e6e6; background: #fff; }
.input-wrapper { max-width: 800px; margin: 0 auto; display: flex; gap: 12px; align-items: flex-end; :deep(.el-textarea__inner) { resize: none; } .el-button { height: 40px; } }
</style>
