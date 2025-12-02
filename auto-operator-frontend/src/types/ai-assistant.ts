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