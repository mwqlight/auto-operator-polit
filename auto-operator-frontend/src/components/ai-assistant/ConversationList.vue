<template>
  <div class="conversation-list">
    <div class="list-header">
      <h3>对话列表</h3>
      <q-btn
        flat
        round
        dense
        icon="add"
        color="primary"
        @click="createNewConversation"
      />
    </div>
    
    <q-separator color="rgba(255, 255, 255, 0.1)" />
    
    <div class="list-content">
      <q-scroll-area class="scroll-area">
        <q-list class="conversation-items">
          <q-item
            v-for="conversation in conversations"
            :key="conversation.id"
            clickable
            :active="conversation.id === currentConversationId"
            active-class="active-conversation"
            @click="selectConversation(conversation.id)"
          >
            <q-item-section>
              <q-item-label class="conversation-title">{{ conversation.title }}</q-item-label>
              <q-item-label caption class="conversation-time">
                {{ formatTime(conversation.updatedAt) }}
              </q-item-label>
            </q-item-section>
            
            <q-item-section side>
              <q-btn
                flat
                round
                dense
                size="sm"
                icon="delete"
                color="negative"
                @click.stop="deleteConversation(conversation.id)"
              />
            </q-item-section>
          </q-item>
        </q-list>
        
        <div v-if="conversations.length === 0" class="empty-state">
          <q-icon name="chat" size="48px" color="rgba(255, 255, 255, 0.3)" />
          <p>暂无对话</p>
        </div>
      </q-scroll-area>
    </div>
  </div>
</template>

<script setup lang="ts">
import { defineEmits } from 'vue'
import type { AiConversation } from '@/types/ai-assistant'

interface Props {
  conversations: AiConversation[]
  currentConversationId: number | null
}

const props = defineProps<Props>()

const emit = defineEmits<{
  select: [id: number]
  create: []
  delete: [id: number]
}>()

const selectConversation = (id: number) => {
  emit('select', id)
}

const createNewConversation = () => {
  emit('create')
}

const deleteConversation = (id: number) => {
  emit('delete', id)
}

// 格式化时间
const formatTime = (timeString: string) => {
  const date = new Date(timeString)
  const now = new Date()
  
  // 如果是今天的消息，只显示时间
  if (date.toDateString() === now.toDateString()) {
    return date.toLocaleTimeString('zh-CN', { 
      hour: '2-digit', 
      minute: '2-digit' 
    })
  }
  
  // 如果是昨天
  const yesterday = new Date(now)
  yesterday.setDate(yesterday.getDate() - 1)
  if (date.toDateString() === yesterday.toDateString()) {
    return '昨天'
  }
  
  // 否则显示日期
  return date.toLocaleDateString('zh-CN', {
    month: '2-digit',
    day: '2-digit'
  })
}
</script>

<style lang="scss" scoped>
.conversation-list {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: rgba(255, 255, 255, 0.02);
  border-right: 1px solid rgba(255, 255, 255, 0.05);
}

.list-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: $spacing-md;
  
  h3 {
    margin: 0;
    font-size: 16px;
    font-weight: 500;
    color: white;
  }
}

.list-content {
  flex: 1;
  overflow: hidden;
}

.scroll-area {
  height: 100%;
}

.conversation-items {
  padding: 0;
}

.active-conversation {
  background: rgba(10, 14, 42, 0.6);
  
  .conversation-title {
    color: #00f3ff;
  }
}

.conversation-title {
  color: white;
  font-weight: 500;
}

.conversation-time {
  color: rgba(255, 255, 255, 0.6);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
  color: rgba(255, 255, 255, 0.5);
  
  p {
    margin-top: $spacing-sm;
    margin-bottom: 0;
  }
}
</style>