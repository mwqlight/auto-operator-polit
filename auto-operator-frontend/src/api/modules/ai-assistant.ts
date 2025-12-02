import request from '@/utils/request'

export interface AiConversation {
  id: number
  title: string
  createdAt: string
  updatedAt: string
}

export interface AiMessage {
  id: number
  conversationId: number
  role: 'user' | 'assistant'
  content: string
  createdAt: string
}

export interface AiConversationRequest {
  title: string
}

export interface AiMessageRequest {
  content: string
  conversationId?: number
}

// 创建新对话
export function createConversation(data: AiConversationRequest) {
  return request({
    url: '/api/v1/ai-assistant/conversations',
    method: 'post',
    data
  })
}

// 获取用户对话列表
export function getConversations() {
  return request({
    url: '/api/v1/ai-assistant/conversations',
    method: 'get'
  })
}

// 获取对话消息
export function getMessages(conversationId: number) {
  return request({
    url: `/api/v1/ai-assistant/conversations/${conversationId}/messages`,
    method: 'get'
  })
}

// 发送消息
export function sendMessage(data: AiMessageRequest) {
  return request({
    url: '/api/v1/ai-assistant/messages',
    method: 'post',
    data
  })
}

// 删除对话
export function deleteConversation(conversationId: number) {
  return request({
    url: `/api/v1/ai-assistant/conversations/${conversationId}`,
    method: 'delete'
  })
}