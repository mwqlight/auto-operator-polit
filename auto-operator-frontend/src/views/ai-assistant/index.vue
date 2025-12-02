<template>
  <div class="ai-assistant-page">
    <div class="page-header">
      <h2>AI运维助手</h2>
      <p>智能运维助手，提供自然语言交互和自动化建议</p>
    </div>
    
    <div class="content-container">
      <div class="glass-card">
        <div class="ai-assistant-container">
          <!-- 对话列表 -->
          <div class="conversation-sidebar">
            <ConversationList
              :conversations="conversations"
              :current-conversation-id="currentConversationId"
              @select="handleSelectConversation"
              @create="handleCreateConversation"
              @delete="handleDeleteConversation"
            />
          </div>
          
          <!-- 对话内容 -->
          <div class="conversation-main">
            <div v-if="currentConversationId" class="chat-container">
              <!-- 消息列表 -->
              <MessageList
                :messages="messages"
                :loading="sendingMessage"
              />
              
              <!-- 消息输入 -->
              <MessageInput
                @send="handleSendMessage"
              />
            </div>
            
            <!-- 空状态 -->
            <div v-else class="empty-chat">
              <div class="empty-content">
                <q-icon name="chat_bubble" size="64px" color="rgba(255, 255, 255, 0.3)" />
                <h3>欢迎使用AI运维助手</h3>
                <p>选择一个对话或创建新对话开始聊天</p>
                
                <div class="feature-list">
                  <div class="feature-item">
                    <q-icon name="psychology" size="24px" color="primary" />
                    <span>自然语言交互</span>
                  </div>
                  <div class="feature-item">
                    <q-icon name="build" size="24px" color="primary" />
                    <span>智能故障诊断</span>
                  </div>
                  <div class="feature-item">
                    <q-icon name="lightbulb" size="24px" color="primary" />
                    <span>自动化运维建议</span>
                  </div>
                  <div class="feature-item">
                    <q-icon name="menu_book" size="24px" color="primary" />
                    <span>运维知识库查询</span>
                  </div>
                </div>
                
                <q-btn
                  color="primary"
                  label="开始新对话"
                  icon="add"
                  @click="handleCreateConversation"
                />
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, computed } from 'vue'
import { useAiAssistantStore } from '@/store/ai-assistant'
import { useQuasar } from 'quasar'
import ConversationList from '@/components/ai-assistant/ConversationList.vue'
import MessageList from '@/components/ai-assistant/MessageList.vue'
import MessageInput from '@/components/ai-assistant/MessageInput.vue'

const aiAssistantStore = useAiAssistantStore()
const quasar = useQuasar()

// 计算属性
const conversations = computed(() => aiAssistantStore.conversations)
const currentConversationId = computed(() => aiAssistantStore.currentConversationId)
const messages = computed(() => aiAssistantStore.messages)
const sendingMessage = computed(() => aiAssistantStore.sendingMessage)

// 生命周期
onMounted(() => {
  loadConversations()
})

// 方法
async function loadConversations() {
  await aiAssistantStore.loadConversations()
}

async function handleSelectConversation(id: number) {
  await aiAssistantStore.loadMessages(id)
}

async function handleCreateConversation() {
  const result = await aiAssistantStore.createNewConversation('新对话')
  if (result) {
    await aiAssistantStore.loadMessages(result.id)
  }
}

async function handleDeleteConversation(id: number) {
  quasar.dialog({
    title: '确认删除',
    message: '确定要删除这个对话吗？此操作不可恢复。',
    cancel: true,
    persistent: true
  }).onOk(async () => {
    const success = await aiAssistantStore.removeConversation(id)
    if (success) {
      quasar.notify({
        type: 'positive',
        message: '对话已删除'
      })
    } else {
      quasar.notify({
        type: 'negative',
        message: '删除失败，请重试'
      })
    }
  })
}

async function handleSendMessage(message: string) {
  const result = await aiAssistantStore.sendNewMessage(message)
  if (!result) {
    quasar.notify({
      type: 'negative',
      message: '发送失败，请重试'
    })
  }
}
</script>

<style lang="scss" scoped>
.ai-assistant-page {
  padding: $spacing-lg;
  height: calc(100vh - 100px);
  display: flex;
  flex-direction: column;
  
  .page-header {
    margin-bottom: $spacing-lg;
    
    h2 {
      color: $secondary;
      margin-bottom: $spacing-xs;
    }
    
    p {
      color: $text-secondary;
    }
  }
  
  .content-container {
    flex: 1;
    overflow: hidden;
    
    .glass-card {
      height: 100%;
      padding: 0;
      
      .ai-assistant-container {
        height: 100%;
        display: flex;
        
        .conversation-sidebar {
          width: 280px;
          height: 100%;
          flex-shrink: 0;
        }
        
        .conversation-main {
          flex: 1;
          height: 100%;
          overflow: hidden;
          
          .chat-container {
            height: 100%;
            display: flex;
            flex-direction: column;
          }
          
          .empty-chat {
            height: 100%;
            display: flex;
            align-items: center;
            justify-content: center;
            
            .empty-content {
              text-align: center;
              max-width: 400px;
              
              h3 {
                color: white;
                margin: $spacing-md 0;
              }
              
              p {
                color: $text-secondary;
                margin-bottom: $spacing-lg;
              }
              
              .feature-list {
                display: grid;
                grid-template-columns: 1fr 1fr;
                gap: $spacing-md;
                margin-bottom: $spacing-lg;
                
                .feature-item {
                  display: flex;
                  flex-direction: column;
                  align-items: center;
                  gap: $spacing-xs;
                  padding: $spacing-md;
                  background: rgba(255, 255, 255, 0.05);
                  border-radius: $border-radius-md;
                  
                  span {
                    color: white;
                    font-size: 14px;
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
</style>