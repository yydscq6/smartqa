import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/utils/request'

export const useChatStore = defineStore('chat', () => {
  const conversations = ref([])
  const currentConversation = ref(null)
  const messages = ref([])
  const loading = ref(false)

  // Get conversation list
  async function getConversations() {
    const res = await request.get('/chat/conversations')
    conversations.value = res.data
    return res.data
  }

  // Get message history
  async function getMessages(conversationId) {
    const res = await request.get(`/chat/messages/${conversationId}`)
    messages.value = res.data
    return res.data
  }

  // Send message with SSE streaming
  function sendMessage(message, conversationId = null) {
    return new Promise((resolve, reject) => {
      loading.value = true
      
      const eventSource = new EventSource(
        `/api/chat/send?message=${encodeURIComponent(message)}${conversationId ? `&conversationId=${conversationId}` : ''}`
      )
      
      let fullResponse = ''
      let newConversationId = conversationId

      eventSource.onmessage = (event) => {
        if (event.data === '[DONE]') {
          eventSource.close()
          loading.value = false
          resolve({
            conversationId: newConversationId,
            content: fullResponse
          })
          return
        }

        try {
          const data = JSON.parse(event.data)
          if (data.conversationId) {
            newConversationId = data.conversationId
          }
          if (data.content) {
            fullResponse += data.content
            // Update last message in real-time
            if (messages.value.length > 0) {
              const lastMsg = messages.value[messages.value.length - 1]
              if (lastMsg.role === 'assistant') {
                lastMsg.content = fullResponse
              }
            }
          }
        } catch (e) {
          fullResponse += event.data
        }
      }

      eventSource.onerror = (error) => {
        eventSource.close()
        loading.value = false
        reject(error)
      }
    })
  }

  // Delete conversation
  async function deleteConversation(conversationId) {
    await request.delete(`/chat/conversations/${conversationId}`)
    conversations.value = conversations.value.filter(c => c.id !== conversationId)
    if (currentConversation.value?.id === conversationId) {
      currentConversation.value = null
      messages.value = []
    }
  }

  // Set current conversation
  function setCurrentConversation(conversation) {
    currentConversation.value = conversation
  }

  // Add message to list
  function addMessage(message) {
    messages.value.push(message)
  }

  return {
    conversations,
    currentConversation,
    messages,
    loading,
    getConversations,
    getMessages,
    sendMessage,
    deleteConversation,
    setCurrentConversation,
    addMessage
  }
})