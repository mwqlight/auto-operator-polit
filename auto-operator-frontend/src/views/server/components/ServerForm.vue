<template>
  <div class="server-form">
    <q-form
      ref="formRef"
      @submit="onSubmit"
      class="q-gutter-md"
    >
      <div class="form-section">
        <h3 class="section-title">基本信息</h3>
        <div class="form-row">
          <q-input
            v-model="serverData.name"
            label="服务器名称"
            outlined
            dark
            color="secondary"
            class="form-input"
            :rules="[val => !!val || '请输入服务器名称']"
          />
          
          <q-input
            v-model="serverData.hostname"
            label="主机名"
            outlined
            dark
            color="secondary"
            class="form-input"
            :rules="[val => !!val || '请输入主机名']"
          />
        </div>
        
        <div class="form-row">
          <q-input
            v-model="serverData.ip"
            label="IP地址"
            outlined
            dark
            color="secondary"
            class="form-input"
            :rules="[
              val => !!val || '请输入IP地址',
              val => isValidIP(val) || '请输入有效的IP地址'
            ]"
          />
          
          <q-select
            v-model="serverData.type"
            :options="typeOptions"
            label="服务器类型"
            outlined
            dark
            color="secondary"
            class="form-input"
            :rules="[val => !!val || '请选择服务器类型']"
          />
        </div>
        
        <div class="form-row">
          <q-select
            v-model="serverData.status"
            :options="statusOptions"
            label="状态"
            outlined
            dark
            color="secondary"
            class="form-input"
            :rules="[val => !!val || '请选择状态']"
          />
          
          <q-input
            v-model="serverData.location"
            label="位置"
            outlined
            dark
            color="secondary"
            class="form-input"
            :rules="[val => !!val || '请输入位置']"
          />
        </div>
        
        <div class="form-row">
          <q-input
            v-model="serverData.os"
            label="操作系统"
            outlined
            dark
            color="secondary"
            class="form-input"
          />
          
          <q-input
            v-model="serverData.osVersion"
            label="系统版本"
            outlined
            dark
            color="secondary"
            class="form-input"
          />
        </div>
        
        <div class="form-row">
          <q-select
            v-model="serverData.tags"
            :options="tagOptions"
            label="标签"
            outlined
            dark
            color="secondary"
            multiple
            use-chips
            class="form-input"
          />
        </div>
      </div>
      
      <div class="form-section">
        <h3 class="section-title">硬件信息</h3>
        <div class="form-row">
          <q-input
            v-model.number="serverData.cpu.cores"
            label="CPU核心数"
            outlined
            dark
            color="secondary"
            type="number"
            class="form-input"
            :rules="[val => val > 0 || 'CPU核心数必须大于0']"
          />
          
          <q-input
            v-model="serverData.cpu.model"
            label="CPU型号"
            outlined
            dark
            color="secondary"
            class="form-input"
          />
        </div>
        
        <div class="form-row">
          <q-input
            v-model.number="serverData.memory.total"
            label="内存总量 (GB)"
            outlined
            dark
            color="secondary"
            type="number"
            class="form-input"
            :rules="[val => val > 0 || '内存总量必须大于0']"
          />
          
          <q-input
            v-model.number="serverData.storage.total"
            label="存储总量 (GB)"
            outlined
            dark
            color="secondary"
            type="number"
            class="form-input"
            :rules="[val => val > 0 || '存储总量必须大于0']"
          />
        </div>
      </div>
      
      <div class="form-actions">
        <q-btn
          label="取消"
          color="secondary"
          outline
          class="action-btn"
          @click="onCancel"
        />
        <q-btn
          label="保存"
          color="secondary"
          type="submit"
          class="action-btn cyber-button"
          :loading="loading"
        />
      </div>
    </q-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import { useQuasar } from 'quasar'
import type { Server } from '@/types/server'
import { addServer, updateServer } from '@/api/modules/server'

const props = defineProps<{
  server?: Server | null
  isEdit?: boolean
}>()

const emit = defineEmits<{
  submit: [server: Server]
  cancel: []
}>()

const $q = useQuasar()
const formRef = ref()
const loading = ref(false)

// 表单数据
const serverData = reactive<Partial<Server>>({
  name: '',
  hostname: '',
  ip: '',
  os: '',
  osVersion: '',
  status: 'online',
  type: 'physical',
  location: '',
  tags: [],
  cpu: {
    cores: 1,
    model: '',
    usage: 0
  },
  memory: {
    total: 1,
    used: 0,
    usage: 0
  },
  storage: {
    total: 1,
    used: 0,
    usage: 0
  },
  network: {
    inbound: 0,
    outbound: 0
  }
})

// 选项数据
const statusOptions = [
  { label: '在线', value: 'online' },
  { label: '离线', value: 'offline' },
  { label: '维护中', value: 'maintenance' }
]

const typeOptions = [
  { label: '物理机', value: 'physical' },
  { label: '虚拟机', value: 'virtual' },
  { label: '云主机', value: 'cloud' },
  { label: '容器', value: 'container' }
]

const tagOptions = [
  '生产环境',
  '测试环境',
  '开发环境',
  '核心业务',
  '数据库',
  '缓存',
  'Web服务器',
  '应用服务器'
]

// 如果是编辑模式，则填充表单数据
watch(() => props.server, (newServer) => {
  if (newServer && props.isEdit) {
    Object.assign(serverData, {
      ...newServer,
      cpu: { ...newServer.cpu },
      memory: { ...newServer.memory },
      storage: { ...newServer.storage },
      network: { ...newServer.network }
    })
  }
}, { immediate: true })

// 验证IP地址
const isValidIP = (ip: string) => {
  const regex = /^(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$/
  return regex.test(ip)
}

// 提交表单
const onSubmit = async () => {
  const isValid = await formRef.value.validate()
  
  if (!isValid) return
  
  loading.value = true
  
  try {
    let response
    
    if (props.isEdit && props.server) {
      // 更新服务器
      response = await updateServer(props.server.id, serverData as Partial<Server>)
    } else {
      // 添加服务器
      response = await addServer(serverData as Omit<Server, 'id' | 'createdAt' | 'updatedAt'>)
    }
    
    if (response.code === 200) {
      $q.notify({
        type: 'positive',
        message: props.isEdit ? '更新成功' : '添加成功'
      })
      emit('submit', response.data as Server)
    }
  } catch (error) {
    console.error('保存服务器失败:', error)
    $q.notify({
      type: 'negative',
      message: props.isEdit ? '更新服务器失败' : '添加服务器失败'
    })
  } finally {
    loading.value = false
  }
}

// 取消操作
const onCancel = () => {
  emit('cancel')
}
</script>

<style lang="scss" scoped>
.server-form {
  max-width: 800px;
  margin: 0 auto;
}

.form-section {
  margin-bottom: $spacing-xl;
}

.section-title {
  font-size: $font-size-lg;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: $spacing-md;
  padding-bottom: $spacing-sm;
  border-bottom: 1px solid $dark-border;
}

.form-row {
  display: flex;
  gap: $spacing-md;
  margin-bottom: $spacing-md;
  
  @media (max-width: 768px) {
    flex-direction: column;
  }
}

.form-input {
  flex: 1;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: $spacing-md;
  margin-top: $spacing-xl;
}

.action-btn {
  min-width: 120px;
}
</style>