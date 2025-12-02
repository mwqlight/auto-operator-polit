<template>
  <div class="batch-task-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>批量任务管理</span>
          <el-button type="primary" @click="handleCreate">创建任务</el-button>
        </div>
      </template>
      
      <!-- 搜索表单 -->
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="任务名称">
          <el-input v-model="searchForm.name" placeholder="请输入任务名称" clearable />
        </el-form-item>
        <el-form-item label="任务类型">
          <el-select v-model="searchForm.type" placeholder="请选择任务类型" clearable>
            <el-option label="命令执行" value="COMMAND" />
            <el-option label="脚本执行" value="SCRIPT" />
            <el-option label="文件传输" value="FILE_TRANSFER" />
          </el-select>
        </el-form-item>
        <el-form-item label="任务状态">
          <el-select v-model="searchForm.status" placeholder="请选择任务状态" clearable>
            <el-option label="待执行" value="PENDING" />
            <el-option label="运行中" value="RUNNING" />
            <el-option label="成功" value="SUCCESS" />
            <el-option label="失败" value="FAILED" />
            <el-option label="部分失败" value="PARTIAL_FAILED" />
            <el-option label="已停止" value="STOPPED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 数据表格 -->
      <el-table :data="tableData" border style="width: 100%">
        <el-table-column prop="name" label="任务名称" />
        <el-table-column prop="type" label="任务类型">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">
              {{ getTypeLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="serverCount" label="服务器数量" width="100" />
        <el-table-column prop="successCount" label="成功数" width="80" />
        <el-table-column prop="failureCount" label="失败数" width="80" />
        <el-table-column prop="runningCount" label="运行中" width="80" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column prop="createdBy" label="创建人" width="120" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleView(row)">查看</el-button>
            <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button 
              size="small" 
              type="success" 
              @click="handleExecute(row)"
              :disabled="row.status === 'RUNNING'"
            >
              执行
            </el-button>
            <el-button 
              size="small" 
              type="warning" 
              @click="handleStop(row)"
              :disabled="row.status !== 'RUNNING'"
            >
              停止
            </el-button>
            <el-button 
              size="small" 
              type="info" 
              @click="handleRetry(row)"
              :disabled="!['FAILED', 'PARTIAL_FAILED'].includes(row.status)"
            >
              重试
            </el-button>
            <el-button 
              size="small" 
              type="danger" 
              @click="handleDelete(row)"
              :disabled="row.status === 'RUNNING'"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="任务名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入任务名称" />
        </el-form-item>
        <el-form-item label="任务描述">
          <el-input
            v-model="form.description"
            type="textarea"
            placeholder="请输入任务描述"
            :rows="2"
          />
        </el-form-item>
        <el-form-item label="任务类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择任务类型" style="width: 100%">
            <el-option label="命令执行" value="COMMAND" />
            <el-option label="脚本执行" value="SCRIPT" />
            <el-option label="文件传输" value="FILE_TRANSFER" />
          </el-select>
        </el-form-item>
        <el-form-item label="执行命令" v-if="form.type === 'COMMAND'">
          <el-input
            v-model="form.command"
            type="textarea"
            placeholder="请输入要执行的命令"
            :rows="3"
          />
        </el-form-item>
        <el-form-item label="执行脚本" v-if="form.type === 'SCRIPT'">
          <el-input
            v-model="form.script"
            type="textarea"
            placeholder="请输入要执行的脚本"
            :rows="5"
          />
        </el-form-item>
        <el-form-item label="超时时间(秒)">
          <el-input-number
            v-model="form.timeoutSeconds"
            :min="1"
            :max="3600"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="最大重试次数">
          <el-input-number
            v-model="form.maxRetries"
            :min="0"
            :max="10"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="任务参数">
          <el-input
            v-model="form.parameters"
            type="textarea"
            placeholder="请输入任务参数，JSON格式"
            :rows="3"
          />
        </el-form-item>
        <el-form-item label="目标服务器" prop="serverIds">
          <el-select
            v-model="form.serverIds"
            multiple
            placeholder="请选择目标服务器"
            style="width: 100%"
          >
            <el-option
              v-for="server in serverList"
              :key="server.id"
              :label="`${server.name} (${server.host})`"
              :value="server.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 任务详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="任务详情"
      width="1200px"
      destroy-on-close
    >
      <div v-if="taskDetail">
        <!-- 基本信息 -->
        <el-descriptions title="基本信息" :column="2" border>
          <el-descriptions-item label="任务名称">{{ taskDetail.name }}</el-descriptions-item>
          <el-descriptions-item label="任务类型">
            <el-tag :type="getTypeTagType(taskDetail.type)">
              {{ getTypeLabel(taskDetail.type) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="任务状态">
            <el-tag :type="getStatusTagType(taskDetail.status)">
              {{ getStatusLabel(taskDetail.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建人">{{ taskDetail.createdBy }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ taskDetail.createTime }}</el-descriptions-item>
          <el-descriptions-item label="执行时间">{{ taskDetail.executeTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="完成时间">{{ taskDetail.completeTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="重试次数">{{ taskDetail.retryCount }}/{{ taskDetail.maxRetries }}</el-descriptions-item>
          <el-descriptions-item label="超时时间">{{ taskDetail.timeoutSeconds }}秒</el-descriptions-item>
          <el-descriptions-item label="任务描述" :span="2">{{ taskDetail.description || '-' }}</el-descriptions-item>
          <el-descriptions-item label="执行命令" :span="2" v-if="taskDetail.command">{{ taskDetail.command }}</el-descriptions-item>
          <el-descriptions-item label="执行脚本" :span="2" v-if="taskDetail.script">
            <pre>{{ taskDetail.script }}</pre>
          </el-descriptions-item>
          <el-descriptions-item label="任务参数" :span="2" v-if="taskDetail.parameters">
            <pre>{{ taskDetail.parameters }}</pre>
          </el-descriptions-item>
        </el-descriptions>
        
        <!-- 服务器列表 -->
        <el-divider content-position="left">目标服务器</el-divider>
        <el-table :data="taskDetail.servers" border style="width: 100%">
          <el-table-column prop="name" label="服务器名称" />
          <el-table-column prop="host" label="主机地址" />
          <el-table-column prop="osType" label="操作系统" />
          <el-table-column prop="status" label="状态">
            <template #default="{ row }">
              <el-tag :type="row.status === 'ONLINE' ? 'success' : 'danger'">
                {{ row.status === 'ONLINE' ? '在线' : '离线' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
        
        <!-- 执行记录 -->
        <el-divider content-position="left">执行记录</el-divider>
        <el-table :data="taskDetail.executions" border style="width: 100%">
          <el-table-column prop="server.name" label="服务器名称" />
          <el-table-column prop="server.host" label="主机地址" />
          <el-table-column prop="status" label="状态">
            <template #default="{ row }">
              <el-tag :type="getStatusTagType(row.status)">
                {{ getStatusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="exitCode" label="退出码" width="80" />
          <el-table-column prop="duration" label="执行时长(秒)" width="120" />
          <el-table-column prop="startTime" label="开始时间" width="180" />
          <el-table-column prop="endTime" label="结束时间" width="180" />
          <el-table-column label="操作" width="80">
            <template #default="{ row }">
              <el-button size="small" @click="handleViewExecution(row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>
    
    <!-- 执行记录详情对话框 -->
    <el-dialog
      v-model="executionDialogVisible"
      title="执行记录详情"
      width="800px"
      destroy-on-close
    >
      <div v-if="currentExecution">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="服务器名称">{{ currentExecution.server.name }}</el-descriptions-item>
          <el-descriptions-item label="主机地址">{{ currentExecution.server.host }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusTagType(currentExecution.status)">
              {{ getStatusLabel(currentExecution.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="退出码">{{ currentExecution.exitCode }}</el-descriptions-item>
          <el-descriptions-item label="执行时长">{{ currentExecution.duration }}秒</el-descriptions-item>
          <el-descriptions-item label="重试次数">{{ currentExecution.retryCount }}</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ currentExecution.startTime }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ currentExecution.endTime || '-' }}</el-descriptions-item>
        </el-descriptions>
        
        <el-divider content-position="left">执行输出</el-divider>
        <pre v-if="currentExecution.output" class="output-content">{{ currentExecution.output }}</pre>
        <el-empty v-else description="无输出内容" />
        
        <el-divider content-position="left" v-if="currentExecution.error">错误信息</el-divider>
        <pre v-if="currentExecution.error" class="error-content">{{ currentExecution.error }}</pre>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import {
  createBatchTask,
  updateBatchTask,
  deleteBatchTask,
  getBatchTaskDetail,
  getBatchTaskList,
  executeBatchTask,
  stopBatchTask,
  retryBatchTask,
  getTaskExecutionResult,
  type BatchTaskListItem,
  type BatchTaskDetail,
  type BatchTaskExecution,
  type BatchTaskCreateRequest,
  type BatchTaskUpdateRequest
} from '@/api/modules/batchTask'
import { getServerList } from '@/api/modules/server'

// 搜索表单
const searchForm = reactive({
  name: '',
  type: '',
  status: ''
})

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 表格数据
const tableData = ref<BatchTaskListItem[]>([])

// 服务器列表
const serverList = ref<any[]>([])

// 对话框状态
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const executionDialogVisible = ref(false)

// 对话框标题
const dialogTitle = ref('')

// 表单引用
const formRef = ref<FormInstance>()

// 表单数据
const form = reactive<BatchTaskCreateRequest & { id?: number }>({
  name: '',
  description: '',
  type: '',
  command: '',
  script: '',
  timeoutSeconds: 300,
  maxRetries: 3,
  parameters: '',
  serverIds: []
})

// 表单验证规则
const formRules: FormRules = {
  name: [
    { required: true, message: '请输入任务名称', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择任务类型', trigger: 'change' }
  ],
  serverIds: [
    { required: true, message: '请选择目标服务器', trigger: 'change' }
  ]
}

// 任务详情
const taskDetail = ref<BatchTaskDetail | null>(null)

// 当前执行记录
const currentExecution = ref<BatchTaskExecution | null>(null)

// 获取任务类型标签类型
const getTypeTagType = (type: string) => {
  const typeMap: Record<string, string> = {
    COMMAND: 'primary',
    SCRIPT: 'success',
    FILE_TRANSFER: 'warning'
  }
  return typeMap[type] || ''
}

// 获取任务类型标签文本
const getTypeLabel = (type: string) => {
  const typeMap: Record<string, string> = {
    COMMAND: '命令执行',
    SCRIPT: '脚本执行',
    FILE_TRANSFER: '文件传输'
  }
  return typeMap[type] || type
}

// 获取状态标签类型
const getStatusTagType = (status: string) => {
  const statusMap: Record<string, string> = {
    PENDING: 'info',
    RUNNING: 'primary',
    SUCCESS: 'success',
    FAILED: 'danger',
    PARTIAL_FAILED: 'warning',
    STOPPED: ''
  }
  return statusMap[status] || ''
}

// 获取状态标签文本
const getStatusLabel = (status: string) => {
  const statusMap: Record<string, string> = {
    PENDING: '待执行',
    RUNNING: '运行中',
    SUCCESS: '成功',
    FAILED: '失败',
    PARTIAL_FAILED: '部分失败',
    STOPPED: '已停止'
  }
  return statusMap[status] || status
}

// 加载数据
const loadData = async () => {
  try {
    const params = {
      name: searchForm.name || undefined,
      type: searchForm.type || undefined,
      status: searchForm.status || undefined,
      page: pagination.page,
      size: pagination.size
    }
    
    const { data } = await getBatchTaskList(params)
    tableData.value = data.items
    pagination.total = data.total
  } catch (error) {
    console.error('加载批量任务列表失败:', error)
    ElMessage.error('加载批量任务列表失败')
  }
}

// 加载服务器列表
const loadServerList = async () => {
  try {
    const { data } = await getServerList({ page: 1, size: 1000 })
    serverList.value = data.items
  } catch (error) {
    console.error('加载服务器列表失败:', error)
    ElMessage.error('加载服务器列表失败')
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadData()
}

// 重置
const handleReset = () => {
  searchForm.name = ''
  searchForm.type = ''
  searchForm.status = ''
  pagination.page = 1
  loadData()
}

// 分页大小变化
const handleSizeChange = (size: number) => {
  pagination.size = size
  pagination.page = 1
  loadData()
}

// 当前页变化
const handleCurrentChange = (page: number) => {
  pagination.page = page
  loadData()
}

// 创建任务
const handleCreate = () => {
  dialogTitle.value = '创建批量任务'
  dialogVisible.value = true
  form.id = undefined
  form.name = ''
  form.description = ''
  form.type = ''
  form.command = ''
  form.script = ''
  form.timeoutSeconds = 300
  form.maxRetries = 3
  form.parameters = ''
  form.serverIds = []
}

// 编辑任务
const handleEdit = (row: BatchTaskListItem) => {
  dialogTitle.value = '编辑批量任务'
  dialogVisible.value = true
  form.id = row.id
  
  // 加载任务详情
  loadTaskDetail(row.id)
}

// 加载任务详情
const loadTaskDetail = async (id: number) => {
  try {
    const { data } = await getBatchTaskDetail(id)
    form.name = data.name
    form.description = data.description || ''
    form.type = data.type
    form.command = data.command || ''
    form.script = data.script || ''
    form.timeoutSeconds = data.timeoutSeconds
    form.maxRetries = data.maxRetries
    form.parameters = data.parameters || ''
    form.serverIds = data.servers.map((server: any) => server.id)
  } catch (error) {
    console.error('加载任务详情失败:', error)
    ElMessage.error('加载任务详情失败')
  }
}

// 查看任务
const handleView = async (row: BatchTaskListItem) => {
  try {
    const { data } = await getBatchTaskDetail(row.id)
    taskDetail.value = data
    detailDialogVisible.value = true
  } catch (error) {
    console.error('加载任务详情失败:', error)
    ElMessage.error('加载任务详情失败')
  }
}

// 执行任务
const handleExecute = (row: BatchTaskListItem) => {
  ElMessageBox.confirm('确定要执行该任务吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await executeBatchTask({ taskId: row.id })
      ElMessage.success('任务执行已启动')
      loadData()
    } catch (error) {
      console.error('执行任务失败:', error)
      ElMessage.error('执行任务失败')
    }
  })
}

// 停止任务
const handleStop = (row: BatchTaskListItem) => {
  ElMessageBox.confirm('确定要停止该任务吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await stopBatchTask(row.id)
      ElMessage.success('任务已停止')
      loadData()
    } catch (error) {
      console.error('停止任务失败:', error)
      ElMessage.error('停止任务失败')
    }
  })
}

// 重试任务
const handleRetry = (row: BatchTaskListItem) => {
  ElMessageBox.confirm('确定要重试该任务吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await retryBatchTask(row.id)
      ElMessage.success('任务重试已启动')
      loadData()
    } catch (error) {
      console.error('重试任务失败:', error)
      ElMessage.error('重试任务失败')
    }
  })
}

// 删除任务
const handleDelete = (row: BatchTaskListItem) => {
  ElMessageBox.confirm('确定要删除该任务吗？删除后不可恢复！', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteBatchTask(row.id)
      ElMessage.success('任务删除成功')
      loadData()
    } catch (error) {
      console.error('删除任务失败:', error)
      ElMessage.error('删除任务失败')
    }
  })
}

// 查看执行记录
const handleViewExecution = (row: BatchTaskExecution) => {
  currentExecution.value = row
  executionDialogVisible.value = true
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (form.id) {
          // 更新任务
          const updateData: BatchTaskUpdateRequest = {
            name: form.name,
            description: form.description,
            command: form.command,
            script: form.script,
            timeoutSeconds: form.timeoutSeconds,
            maxRetries: form.maxRetries,
            parameters: form.parameters,
            serverIds: form.serverIds
          }
          await updateBatchTask(form.id, updateData)
          ElMessage.success('任务更新成功')
        } else {
          // 创建任务
          await createBatchTask(form)
          ElMessage.success('任务创建成功')
        }
        
        dialogVisible.value = false
        loadData()
      } catch (error) {
        console.error('保存任务失败:', error)
        ElMessage.error('保存任务失败')
      }
    }
  })
}

// 初始化
onMounted(() => {
  loadData()
  loadServerList()
})
</script>

<style scoped>
.batch-task-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}

.output-content {
  background-color: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
  max-height: 300px;
  overflow-y: auto;
  white-space: pre-wrap;
  word-break: break-all;
}

.error-content {
  background-color: #fef0f0;
  color: #f56c6c;
  padding: 15px;
  border-radius: 4px;
  max-height: 300px;
  overflow-y: auto;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>