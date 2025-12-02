<template>
  <div class="message-input">
    <div class="input-container">
      <q-input
        v-model="messageText"
        placeholder="请输入您的问题..."
        outlined
        dense
        bg-color="rgba(255, 255, 255, 0.05)"
        input-class="text-white"
        :disable="sending"
        @keydown.enter.prevent="handleSend"
        autogrow
        :rows="1"
        :max-rows="4"
      >
        <template v-slot:append>
          <q-btn
            flat
            round
            dense
            icon="send"
            color="primary"
            :disable="!messageText.trim() || sending"
            @click="handleSend"
          />
        </template>
      </q-input>
    </div>
    
    <div class="quick-actions">
      <q-chip
        v-for="action in quickActions"
        :key="action.text"
        clickable
        :icon="action.icon"
        color="rgba(255, 255, 255, 0.1)"
        text-color="white"
        @click="handleQuickAction(action.text)"
      >
        {{ action.text }}
      </q-chip>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, defineEmits } from 'vue'

interface QuickAction {
  text: string
  icon: string
}

const emit = defineEmits<{
  send: [message: string]
}>()

const messageText = ref('')
const sending = ref(false)

const quickActions: QuickAction[] = [
  { text: '服务器状态', icon: 'dns' },
  { text: '部署应用', icon: 'upload' },
  { text: '监控告警', icon: 'notifications' },
  { text: '故障诊断', icon: 'bug_report' }
]

const handleSend = async () => {
  if (!messageText.value.trim() || sending.value) return
  
  const message = messageText.value
  messageText.value = ''
  sending.value = true
  
  try {
    emit('send', message)
  } finally {
    // 延迟重置发送状态，给用户视觉反馈
    setTimeout(() => {
      sending.value = false
    }, 1000)
  }
}

const handleQuickAction = (actionText: string) => {
  messageText.value = actionText
}
</script>

<style lang="scss" scoped>
.message-input {
  padding: $spacing-md;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.input-container {
  margin-bottom: $spacing-sm;
}

.quick-actions {
  display: flex;
  flex-wrap: wrap;
  gap: $spacing-xs;
  
  .q-chip {
    background: rgba(255, 255, 255, 0.05);
    backdrop-filter: blur(10px);
    border: 1px solid rgba(255, 255, 255, 0.1);
    font-size: 12px;
    
    &:hover {
      background: rgba(255, 255, 255, 0.1);
    }
  }
}
</style>