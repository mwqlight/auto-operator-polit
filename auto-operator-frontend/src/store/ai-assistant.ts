import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { 
  getConversations, 
  getMessages, 
  sendMessage, 
  createConversation, 
  deleteConversation,
  type AiConversation,
  type AiMessage,
  type AiMessageRequest
} from '@/api'

export const useAiAssistantStore = defineStore('aiAssistant', () => {
  // 状态
  const conversations = ref<AiConversation[]>([])
  const currentConversationId = ref<number | null>(null)
  const messages = ref<AiMessage[]>([])
  const loading = ref(false)
  const sendingMessage = ref(false)

  // 计算属性
  const currentConversation = computed(() => {
    if (!currentConversationId.value) return null
    return conversations.value.find(c => c.id === currentConversationId.value) || null
  })

  // 操作
  async function loadConversations() {
    loading.value = true
    try {
      const response = await getConversations()
      conversations.value = response.data
    } catch (error) {
      console.error('加载对话列表失败:', error)
    } finally {
      loading.value = false
    }
  }

  async function loadMessages(conversationId: number) {
    loading.value = true
    try {
      const response = await getMessages(conversationId)
      messages.value = response.data
      currentConversationId.value = conversationId
    } catch (error) {
      console.error('加载消息失败:', error)
    } finally {
      loading.value = false
    }
  }

  async function sendNewMessage(content: string) {
    if (!content.trim()) return null
    
    sendingMessage.value = true
    try {
      const requestData: AiMessageRequest = {
        content,
        conversationId: currentConversationId.value || undefined
      }
      
      const response = await sendMessage(requestData)
      
      // 如果是新对话，更新对话列表
      if (!currentConversationId.value) {
        await loadConversations()
        currentConversationId.value = response.data.conversationId
      }
      
      // 重新加载消息
      await loadMessages(response.data.conversationId)
      
      return response.data
    } catch (error) {
      console.error('发送消息失败:', error)
      return null
    } finally {
      sendingMessage.value = false
    }
  }

  async function createNewConversation(title: string) {
    try {
      const response = await createConversation({ title })
      await loadConversations()
      return response.data
    } catch (error) {
      console.error('创建对话失败:', error)
      return null
    }
  }

  async function removeConversation(conversationId: number) {
    try {
      await deleteConversation(conversationId)
      
      // 从列表中移除
      conversations.value = conversations.value.filter(c => c.id !== conversationId)
      
      // 如果删除的是当前对话，清空消息
      if (currentConversationId.value === conversationId) {
        messages.value = []
        currentConversationId.value = null
      }
      
      return true
    } catch (error) {
      console.error('删除对话失败:', error)
      return false
    }
  }

  function clearCurrentConversation() {
    currentConversationId.value = null
    messages.value = []
  }

  return {
    // 状态
    conversations,
    currentConversationId,
    currentConversation,
    messages,
    loading,
    sendingMessage,
    
    // 操作
    loadConversations,
    loadMessages,
    sendNewMessage,
    createNewConversation,
    removeConversation,
    clearCurrentConversation
  }
})