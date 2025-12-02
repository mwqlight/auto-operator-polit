<template>
  <div class="server-import">
    <div class="import-steps">
      <q-stepper
        v-model="step"
        ref="stepper"
        dark
        color="secondary"
        animated
      >
        <!-- 第一步：选择文件 -->
        <q-step
          :name="1"
          title="选择文件"
          icon="cloud_upload"
          :done="step > 1"
        >
          <div class="step-content">
            <p class="step-description">
              请上传包含服务器信息的CSV或Excel文件。文件应包含以下字段：
              服务器名称、主机名、IP地址、类型、位置、操作系统等。
            </p>
            
            <div class="upload-area" @drop="handleDrop" @dragover.prevent @dragenter.prevent>
              <input
                ref="fileInput"
                type="file"
                accept=".csv,.xlsx,.xls"
                @change="handleFileChange"
                style="display: none"
              />
              
              <div v-if="!file" class="upload-placeholder">
                <q-icon name="cloud_upload" size="xl" color="secondary" />
                <p class="upload-text">拖拽文件到此处或点击上传</p>
                <q-btn
                  color="secondary"
                  label="选择文件"
                  @click="$refs.fileInput.click()"
                />
              </div>
              
              <div v-else class="upload-file">
                <q-icon name="description" size="xl" color="secondary" />
                <p class="file-name">{{ file.name }}</p>
                <p class="file-size">{{ formatFileSize(file.size) }}</p>
                <q-btn
                  flat
                  color="negative"
                  icon="delete"
                  label="移除"
                  @click="removeFile"
                />
              </div>
            </div>
            
            <div class="template-download">
              <p>没有模板？</p>
              <q-btn
                flat
                color="secondary"
                icon="download"
                label="下载模板"
                @click="downloadTemplate"
              />
            </div>
          </div>
        </q-step>
        
        <!-- 第二步：预览数据 -->
        <q-step
          :name="2"
          title="预览数据"
          icon="preview"
          :done="step > 2"
        >
          <div class="step-content">
            <p class="step-description">
              请检查以下数据是否正确，系统将根据这些信息创建服务器。
            </p>
            
            <div class="preview-table">
              <q-table
                :rows="previewData"
                :columns="previewColumns"
                row-key="id"
                dark
                color="secondary"
                flat
                bordered
                :pagination="{ rowsPerPage: 10 }"
                class="preview-server-table"
              >
                <!-- 状态列 -->
                <template v-slot:body-cell-status="props">
                  <q-td :props="props">
                    <q-chip
                      :color="getStatusColor(props.value)"
                      text-color="white"
                      size="sm"
                    >
                      {{ getStatusText(props.value) }}
                    </q-chip>
                  </q-td>
                </template>
                
                <!-- 类型列 -->
                <template v-slot:body-cell-type="props">
                  <q-td :props="props">
                    <q-chip
                      color="secondary"
                      text-color="white"
                      size="sm"
                    >
                      {{ getTypeText(props.value) }}
                    </q-chip>
                  </q-td>
                </template>
                
                <!-- 验证状态列 -->
                <template v-slot:body-cell-validation="props">
                  <q-td :props="props">
                    <q-icon
                      :name="props.value ? 'check_circle' : 'error'"
                      :color="props.value ? 'positive' : 'negative'"
                      size="sm"
                    />
                  </q-td>
                </template>
              </q-table>
            </div>
            
            <div v-if="invalidCount > 0" class="validation-warning">
              <q-banner class="bg-warning text-white">
                <template v-slot:avatar>
                  <q-icon name="warning" />
                </template>
                发现 {{ invalidCount }} 条数据有错误，请检查并修正后再导入。
              </q-banner>
            </div>
          </div>
        </q-step>
        
        <!-- 第三步：导入结果 -->
        <q-step
          :name="3"
          title="导入结果"
          icon="done_all"
        >
          <div class="step-content">
            <div class="result-summary">
              <div class="result-stats">
                <div class="stat-item">
                  <div class="stat-value success">{{ successCount }}</div>
                  <div class="stat-label">成功导入</div>
                </div>
                <div class="stat-item">
                  <div class="stat-value error">{{ failCount }}</div>
                  <div class="stat-label">导入失败</div>
                </div>
                <div class="stat-item">
                  <div class="stat-value total">{{ totalCount }}</div>
                  <div class="stat-label">总计</div>
                </div>
              </div>
              
              <div v-if="failCount > 0" class="error-details">
                <h4>失败详情</h4>
                <q-list>
                  <q-item
                    v-for="(error, index) in errorDetails"
                    :key="index"
                    class="error-item"
                  >
                    <q-item-section avatar>
                      <q-avatar color="negative" text-color="white" icon="error" size="sm" />
                    </q-item-section>
                    <q-item-section>
                      <q-item-label>第 {{ error.row }} 行：{{ error.server }}</q-item-label>
                      <q-item-label caption>{{ error.message }}</q-item-label>
                    </q-item-section>
                  </q-item>
                </q-list>
              </div>
            </div>
            
            <div class="result-actions">
              <q-btn
                color="secondary"
                icon="add"
                label="继续添加"
                @click="resetImport"
              />
              <q-btn
                color="secondary"
                icon="done"
                label="完成"
                @click="finishImport"
              />
            </div>
          </div>
        </q-step>
      </q-stepper>
    </div>
    
    <div class="import-actions">
      <q-btn
        v-if="step > 1"
        flat
        color="secondary"
        icon="arrow_back"
        label="上一步"
        @click="$refs.stepper.previous()"
      />
      <q-btn
        v-if="step < 3"
        color="secondary"
        icon="arrow_forward"
        label="下一步"
        @click="nextStep"
        :disable="!canProceed"
      />
      <q-btn
        v-if="step === 2"
        color="secondary"
        icon="cloud_upload"
        label="开始导入"
        @click="startImport"
        :loading="importing"
      />
      <q-btn
        flat
        color="secondary"
        icon="cancel"
        label="取消"
        @click="$emit('cancel')"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useQuasar } from 'quasar'
import * as XLSX from 'xlsx'
import type { Server } from '@/types/server'

const emit = defineEmits<{
  import: []
  cancel: []
}>()

const $q = useQuasar()

// 步骤控制
const step = ref(1)
const fileInput = ref<HTMLInputElement>()
const file = ref<File | null>(null)
const importing = ref(false)

// 预览数据
const previewData = ref<any[]>([])
const successCount = ref(0)
const failCount = ref(0)
const totalCount = ref(0)
const errorDetails = ref<any[]>([])

// 是否可以进行下一步
const canProceed = computed(() => {
  if (step.value === 1) {
    return file.value !== null
  }
  if (step.value === 2) {
    return invalidCount.value === 0
  }
  return true
})

// 无效数据数量
const invalidCount = computed(() => {
  return previewData.value.filter(item => !item.valid).length
})

// 预览表格列定义
const previewColumns = [
  {
    name: 'name',
    required: true,
    label: '服务器名称',
    align: 'left',
    field: 'name'
  },
  {
    name: 'hostname',
    align: 'center',
    label: '主机名',
    field: 'hostname'
  },
  {
    name: 'ip',
    align: 'center',
    label: 'IP地址',
    field: 'ip'
  },
  {
    name: 'status',
    align: 'center',
    label: '状态',
    field: 'status'
  },
  {
    name: 'type',
    align: 'center',
    label: '类型',
    field: 'type'
  },
  {
    name: 'location',
    align: 'center',
    label: '位置',
    field: 'location'
  },
  {
    name: 'validation',
    align: 'center',
    label: '验证',
    field: 'valid'
  }
]

// 处理文件拖拽
const handleDrop = (e: DragEvent) => {
  const droppedFile = e.dataTransfer?.files[0]
  if (droppedFile) {
    processFile(droppedFile)
  }
}

// 处理文件选择
const handleFileChange = (e: Event) => {
  const target = e.target as HTMLInputElement
  const selectedFile = target.files?.[0]
  if (selectedFile) {
    processFile(selectedFile)
  }
}

// 处理文件
const processFile = (selectedFile: File) => {
  file.value = selectedFile
  const reader = new FileReader()
  
  reader.onload = (e) => {
    try {
      const data = e.target?.result
      const workbook = XLSX.read(data, { type: 'binary' })
      const sheetName = workbook.SheetNames[0]
      const worksheet = workbook.Sheets[sheetName]
      const jsonData = XLSX.utils.sheet_to_json(worksheet, { header: 1 })
      
      // 转换为服务器对象并验证
      const headers = jsonData[0] as string[]
      const rows = jsonData.slice(1) as any[][]
      
      const servers = rows.map((row, index) => {
        const server: any = {
          id: index + 1,
          valid: true,
          errors: []
        }
        
        headers.forEach((header, i) => {
          const key = header.toLowerCase().replace(/\s+/g, '_')
          server[key] = row[i] || ''
        })
        
        // 验证必填字段
        if (!server.name) {
          server.valid = false
          server.errors.push('服务器名称不能为空')
        }
        
        if (!server.ip) {
          server.valid = false
          server.errors.push('IP地址不能为空')
        } else if (!isValidIP(server.ip)) {
          server.valid = false
          server.errors.push('IP地址格式不正确')
        }
        
        // 设置默认值
        server.status = server.status || 'online'
        server.type = server.type || 'physical'
        
        return server
      })
      
      previewData.value = servers
    } catch (error) {
      console.error('文件解析失败:', error)
      $q.notify({
        type: 'negative',
        message: '文件解析失败，请检查文件格式'
      })
    }
  }
  
  reader.readAsBinaryString(selectedFile)
}

// 移除文件
const removeFile = () => {
  file.value = null
  previewData.value = []
}

// 验证IP地址
const isValidIP = (ip: string) => {
  const regex = /^(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$/
  return regex.test(ip)
}

// 格式化文件大小
const formatFileSize = (bytes: number) => {
  if (bytes === 0) return '0 B'
  
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

// 获取状态文本
const getStatusText = (status: string) => {
  const statusMap: Record<string, string> = {
    online: '在线',
    offline: '离线',
    maintenance: '维护中'
  }
  return statusMap[status] || status
}

// 获取状态颜色
const getStatusColor = (status: string) => {
  const statusMap: Record<string, string> = {
    online: 'positive',
    offline: 'negative',
    maintenance: 'warning'
  }
  return statusMap[status] || 'secondary'
}

// 获取类型文本
const getTypeText = (type: string) => {
  const typeMap: Record<string, string> = {
    physical: '物理机',
    virtual: '虚拟机',
    cloud: '云主机',
    container: '容器'
  }
  return typeMap[type] || type
}

// 下载模板
const downloadTemplate = () => {
  // 创建模板数据
  const templateData = [
    ['服务器名称', '主机名', 'IP地址', '状态', '类型', '位置', '操作系统', '系统版本', 'CPU核心数', '内存总量(GB)', '存储总量(GB)', '标签'],
    ['web-server-01', 'web01', '192.168.1.100', 'online', 'physical', '北京', 'CentOS', '7.9', '4', '16', '500', '生产环境,Web服务器'],
    ['db-server-01', 'db01', '192.168.1.101', 'online', 'physical', '北京', 'Ubuntu', '20.04', '8', '32', '1000', '生产环境,数据库']
  ]
  
  // 创建工作簿
  const wb = XLSX.utils.book_new()
  const ws = XLSX.utils.aoa_to_sheet(templateData)
  XLSX.utils.book_append_sheet(wb, ws, '服务器导入模板')
  
  // 下载文件
  XLSX.writeFile(wb, '服务器导入模板.xlsx')
}

// 下一步
const nextStep = () => {
  if (step.value < 3) {
    $refs.stepper.next()
  }
}

// 开始导入
const startImport = async () => {
  importing.value = true
  successCount.value = 0
  failCount.value = 0
  totalCount.value = previewData.value.length
  errorDetails.value = []
  
  // 模拟导入过程
  for (const server of previewData.value) {
    try {
      // 这里应该调用实际的API
      // await addServer(server)
      
      // 模拟成功和失败
      if (Math.random() > 0.1) {
        successCount.value++
      } else {
        failCount.value++
        errorDetails.value.push({
          row: server.id,
          server: server.name,
          message: '模拟导入失败'
        })
      }
      
      // 模拟延迟
      await new Promise(resolve => setTimeout(resolve, 100))
    } catch (error) {
      failCount.value++
      errorDetails.value.push({
        row: server.id,
        server: server.name,
        message: '导入失败'
      })
    }
  }
  
  importing.value = false
  $refs.stepper.next()
}

// 重置导入
const resetImport = () => {
  step.value = 1
  file.value = null
  previewData.value = []
  successCount.value = 0
  failCount.value = 0
  totalCount.value = 0
  errorDetails.value = []
}

// 完成导入
const finishImport = () => {
  emit('import')
}
</script>

<style lang="scss" scoped>
.server-import {
  min-width: 800px;
  min-height: 500px;
}

.import-steps {
  margin-bottom: $spacing-lg;
}

.step-content {
  padding: $spacing-lg;
}

.step-description {
  color: $text-secondary;
  margin-bottom: $spacing-lg;
}

.upload-area {
  border: 2px dashed $dark-border;
  border-radius: $border-radius-lg;
  padding: $spacing-xl;
  text-align: center;
  transition: $transition-normal;
  cursor: pointer;
  
  &:hover {
    border-color: $secondary;
  }
}

.upload-placeholder,
.upload-file {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: $spacing-md;
}

.upload-text {
  color: $text-secondary;
}

.file-name {
  font-weight: 500;
  color: $text-primary;
}

.file-size {
  color: $text-secondary;
  font-size: $font-size-sm;
}

.template-download {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: $spacing-sm;
  margin-top: $spacing-lg;
  color: $text-secondary;
}

.preview-table {
  margin: $spacing-lg 0;
}

.preview-server-table {
  max-height: 400px;
}

.validation-warning {
  margin-top: $spacing-md;
}

.result-summary {
  text-align: center;
}

.result-stats {
  display: flex;
  justify-content: center;
  gap: $spacing-xl;
  margin-bottom: $spacing-lg;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 36px;
  font-weight: 700;
  margin-bottom: $spacing-xs;
  
  &.success {
    color: $positive;
  }
  
  &.error {
    color: $negative;
  }
  
  &.total {
    color: $secondary;
  }
}

.stat-label {
  color: $text-secondary;
}

.error-details {
  text-align: left;
  margin-top: $spacing-lg;
  
  h4 {
    color: $text-primary;
    margin-bottom: $spacing-md;
  }
}

.error-item {
  border-bottom: 1px solid $dark-border;
}

.result-actions {
  display: flex;
  justify-content: center;
  gap: $spacing-md;
  margin-top: $spacing-xl;
}

.import-actions {
  display: flex;
  justify-content: space-between;
}
</style>