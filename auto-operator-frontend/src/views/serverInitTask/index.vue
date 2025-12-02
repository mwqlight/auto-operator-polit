<template>
  <div class="server-init-task-container">
    <div class="page-header">
      <h2>服务器初始化任务</h2>
      <div class="header-actions">
        <el-button type="primary" @click="handleCreate">
          <el-icon><Plus /></el-icon>
          创建任务
        </el-button>
        <el-button @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <div class="filter-container">
      <el-form :inline="true" :model="queryParams" class="filter-form">
        <el-form-item label="任务状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable>
            <el-option
              v-for="status in taskStatuses"
              :key="status.value"
              :label="status.label"
              :value="status.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="任务类型">
          <el-select v-model="queryParams.type" placeholder="全部类型" clearable>
            <el-option
              v-for="type in taskTypes"
              :key="type.value"
              :label="type.label"
              :value="type.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="任务名称">
          <el-input v-model="queryParams.name" placeholder="请输入任务名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-container">
      <el-table
        v-loading="loading"
        :data="taskList"
        border
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="任务名称" min-width="150" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="scope">
            <el-tag :type="getTypeTagType(scope.row.type)">
              {{ getTypeLabel(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">
              {{ getStatusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="执行情况" width="180">
          <template #default="scope">
            <div class="execution-stats">
              <span class="stat-item success">成功: {{ scope.row.successCount || 0 }}</span>
              <span class="stat-item running">运行中: {{ scope.row.runningCount || 0 }}</span>
              <span class="stat-item failed">失败: {{ scope.row.failureCount || 0 }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="serverCount" label="服务器数量" width="100" />
        <el-table-column prop="createdBy" label="创建者" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleDetail(scope.row)">详情</el-button>
            <el-button
              v-if="scope.row.status === 'PENDING' || scope.row.status === 'FAILED' || scope.row.status === 'PARTIAL_FAILED'"
              size="small"
              type="primary"
              @click="handleExecute(scope.row)"
            >
              执行
            </el-button>
            <el-button
              v-if="scope.row.status === 'RUNNING'"
              size="small"
              type="warning"
              @click="handleStop(scope.row)"
            >
              停止
            </el-button>
            <el-button
              v-if="scope.row.status === 'FAILED' || scope.row.status === 'PARTIAL_FAILED'"
              size="small"
              type="info"
              @click="handleRetry(scope.row)"
            >
              重试
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <!-- 创建/编辑任务对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
      >
        <el-form-item label="任务名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入任务名称" />
        </el-form-item>
        <el-form-item label="任务描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="2"
            placeholder="请输入任务描述"
          />
        </el-form-item>
        <el-form-item label="任务类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择任务类型">
            <el-option
              v-for="type in taskTypes"
              :key="type.value"
              :label="type.label"
              :value="type.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="执行脚本" prop="script">
          <el-input
            v-model="form.script"
            type="textarea"
            :rows="6"
            placeholder="请输入执行脚本"
          />
        </el-form-item>
        <el-form-item label="脚本参数" prop="parameters">
          <el-input
            v-model="form.parameters"
            placeholder="请输入脚本参数"
          />
        </el-form-item>
        <el-form-item label="超时时间(秒)" prop="timeoutSeconds">
          <el-input-number
            v-model="form.timeoutSeconds"
            :min="30"
            :max="3600"
            placeholder="请输入超时时间"
          />
        </el-form-item>
        <el-form-item label="最大重试次数" prop="maxRetries">
          <el-input-number
            v-model="form.maxRetries"
            :min="0"
            :max="5"
            placeholder="请输入最大重试次数"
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
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 任务详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="任务详情"
      width="1000px"
      destroy-on-close
    >
      <div v-if="taskDetail" class="task-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="任务ID">{{ taskDetail.id }}</el-descriptions-item>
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
          <el-descriptions-item label="重试次数">{{ taskDetail.retryCount }} / {{ taskDetail.maxRetries }}</el-descriptions-item>
          <el-descriptions-item label="创建者">{{ taskDetail.createdBy }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ taskDetail.createTime }}</el-descriptions-item>
          <el-descriptions-item label="执行时间">{{ taskDetail.executeTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="完成时间">{{ taskDetail.completeTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">{{ taskDetail.description || '-' }}</el-descriptions-item>
        </el-descriptions>

        <div class="detail-section">
          <h3>执行脚本</h3>
          <pre class="script-content">{{ taskDetail.script || '-' }}</pre>
        </div>

        <div class="detail-section">
          <h3>脚本参数</h3>
          <p>{{ taskDetail.parameters || '-' }}</p>
        </div>

        <div class="detail-section">
          <h3>目标服务器 ({{ taskDetail.servers?.length || 0 }})</h3>
          <el-table :data="taskDetail.servers" border style="width: 100%">
            <el-table-column prop="name" label="服务器名称" />
            <el-table-column prop="host" label="主机地址" />
            <el-table-column prop="osType" label="操作系统" />
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <el-tag :type="scope.row.status === 'ONLINE' ? 'success' : 'danger'">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div class="detail-section">
          <h3>执行记录</h3>
          <el-table :data="taskDetail.executions" border style="width: 100%">
            <el-table-column prop="server.name" label="服务器" />
            <el-table-column prop="status" label="状态" width="120">
              <template #default="scope">
                <el-tag :type="getStatusTagType(scope.row.status)">
                  {{ getStatusLabel(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="startTime" label="开始时间" width="160" />
            <el-table-column prop="endTime" label="结束时间" width="160" />
            <el-table-column prop="duration" label="执行时长(秒)" width="120" />
            <el-table-column prop="retryCount" label="重试次数" width="100" />
            <el-table-column label="操作" width="100">
              <template #default="scope">
                <el-button size="small" @click="showExecutionDetail(scope.row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-dialog>

    <!-- 执行记录详情对话框 -->
    <el-dialog
      v-model="executionDialogVisible"
      title="执行记录详情"
      width="800px"
      destroy-on-close
    >
      <div v-if="executionDetail" class="execution-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="服务器">{{ executionDetail.server?.name }}</el-descriptions-item>
          <el-descriptions-item label="主机地址">{{ executionDetail.server?.host }}</el-descriptions-item>
          <el-descriptions-item label="执行状态">
            <el-tag :type="getStatusTagType(executionDetail.status)">
              {{ getStatusLabel(executionDetail.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="退出码">{{ executionDetail.exitCode || '-' }}</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ executionDetail.startTime }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ executionDetail.endTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="执行时长">{{ executionDetail.duration || '-' }} 秒</el-descriptions-item>
          <el-descriptions-item label="重试次数">{{ executionDetail.retryCount }}</el-descriptions-item>
        </el-descriptions>

        <div class="detail-section">
          <h3>执行输出</h3>
          <pre class="output-content">{{ executionDetail.output || '无输出' }}</pre>
        </div>

        <div v-if="executionDetail.error" class="detail-section">
          <h3>错误信息</h3>
          <pre class="error-content">{{ executionDetail.error }}</pre>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import {
  getServerInitTaskList,
  getServerInitTaskDetail,
  createServerInitTask,
  updateServerInitTask,
  deleteServerInitTask,
  executeServerInitTask,
  stopServerInitTask,
  retryServerInitTask,
  getServerInitTaskTypes,
  getServerInitTaskStatuses,
  type ServerInitTask,
  type ServerInitTaskCreateRequest,
  type ServerInitTaskUpdateRequest,
  type ServerInitTaskExecuteRequest,
  type ServerInitTaskDetailResponse,
  type ServerInitExecutionResponse
} from '@/api/modules/serverInitTask'
import { getServerList, type Server } from '@/api/modules/server'

// 响应式数据
const loading = ref(false)
const taskList = ref<ServerInitTask[]>([])
const total = ref(0)
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const executionDialogVisible = ref(false)
const dialogTitle = ref('创建任务')
const formRef = ref<FormInstance>()
const taskDetail = ref<ServerInitTaskDetailResponse | null>(null)
const executionDetail = ref<ServerInitExecutionResponse | null>(null)
const serverList = ref<Server[]>([])
const taskTypes = ref<{ value: string; label: string }[]>([])
const taskStatuses = ref<{ value: string; label: string }[]>([])

// 查询参数
const queryParams = reactive({
  status: '',
  type: '',
  name: '',
  page: 1,
  size: 10
})

// 表单数据
const form = reactive<ServerInitTaskCreateRequest & { id?: number }>({
  name: '',
  description: '',
  type: 'CUSTOM',
  script: '',
  parameters: '',
  timeoutSeconds: 300,
  maxRetries: 3,
  serverIds: []
})

// 表单验证规则
const rules: FormRules = {
  name: [{ required: true, message: '请输入任务名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择任务类型', trigger: 'change' }],
  script: [{ required: true, message: '请输入执行脚本', trigger: 'blur' }],
  serverIds: [{ required: true, message: '请选择目标服务器', trigger: 'change' }]
}

// 获取任务列表
const getTaskList = async () => {
  loading.value = true
  try {
    const res = await getServerInitTaskList(queryParams)
    if (res.code === 200) {
      taskList.value = res.data.items
      total.value = res.data.total
    }
  } catch (error) {
    console.error('获取任务列表失败:', error)
    ElMessage.error('获取任务列表失败')
  } finally {
    loading.value = false
  }
}

// 获取任务详情
const getTaskDetail = async (id: number) => {
  try {
    const res = await getServerInitTaskDetail(id)
    if (res.code === 200) {
      taskDetail.value = res.data
    }
  } catch (error) {
    console.error('获取任务详情失败:', error)
    ElMessage.error('获取任务详情失败')
  }
}

// 获取服务器列表
const getServers = async () => {
  try {
    const res = await getServerList({ page: 1, size: 1000 })
    if (res.code === 200) {
      serverList.value = res.data.items
    }
  } catch (error) {
    console.error('获取服务器列表失败:', error)
  }
}

// 获取任务类型
const getTaskTypes = async () => {
  try {
    const res = await getServerInitTaskTypes()
    if (res.code === 200) {
      taskTypes.value = res.data.map((type: string) => ({
        value: type,
        label: getTypeLabel(type)
      }))
    }
  } catch (error) {
    console.error('获取任务类型失败:', error)
  }
}

// 获取任务状态
const getTaskStatuses = async () => {
  try {
    const res = await getServerInitTaskStatuses()
    if (res.code === 200) {
      taskStatuses.value = res.data.map((status: string) => ({
        value: status,
        label: getStatusLabel(status)
      }))
    }
  } catch (error) {
    console.error('获取任务状态失败:', error)
  }
}

// 处理搜索
const handleSearch = () => {
  queryParams.page = 1
  getTaskList()
}

// 重置查询
const resetQuery = () => {
  queryParams.status = ''
  queryParams.type = ''
  queryParams.name = ''
  queryParams.page = 1
  getTaskList()
}

// 处理刷新
const handleRefresh = () => {
  getTaskList()
}

// 处理创建任务
const handleCreate = () => {
  dialogTitle.value = '创建任务'
  resetForm()
  dialogVisible.value = true
}

// 处理编辑任务
const handleEdit = (row: ServerInitTask) => {
  dialogTitle.value = '编辑任务'
  Object.assign(form, {
    id: row.id,
    name: row.name,
    description: row.description,
    type: row.type,
    script: row.script,
    parameters: row.parameters,
    timeoutSeconds: row.timeoutSeconds,
    maxRetries: row.maxRetries,
    serverIds: row.servers?.map(s => s.id!) || []
  })
  dialogVisible.value = true
}

// 处理删除任务
const handleDelete = (row: ServerInitTask) => {
  ElMessageBox.confirm(`确定要删除任务 "${row.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteServerInitTask(row.id!)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        getTaskList()
      }
    } catch (error) {
      console.error('删除任务失败:', error)
      ElMessage.error('删除任务失败')
    }
  }).catch(() => {
    // 用户取消删除
  })
}

// 处理任务详情
const handleDetail = (row: ServerInitTask) => {
  getTaskDetail(row.id!)
  detailDialogVisible.value = true
}

// 处理执行任务
const handleExecute = (row: ServerInitTask) => {
  ElMessageBox.confirm(`确定要执行任务 "${row.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const executeRequest: ServerInitTaskExecuteRequest = {
        taskId: row.id!,
        serverIds: row.servers?.map(s => s.id!),
        parameters: row.parameters
      }
      const res = await executeServerInitTask(row.id!, executeRequest)
      if (res.code === 200) {
        ElMessage.success('任务执行已启动')
        getTaskList()
      }
    } catch (error) {
      console.error('执行任务失败:', error)
      ElMessage.error('执行任务失败')
    }
  }).catch(() => {
    // 用户取消执行
  })
}

// 处理停止任务
const handleStop = (row: ServerInitTask) => {
  ElMessageBox.confirm(`确定要停止任务 "${row.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await stopServerInitTask(row.id!)
      if (res.code === 200) {
        ElMessage.success('任务已停止')
        getTaskList()
      }
    } catch (error) {
      console.error('停止任务失败:', error)
      ElMessage.error('停止任务失败')
    }
  }).catch(() => {
    // 用户取消停止
  })
}

// 处理重试任务
const handleRetry = (row: ServerInitTask) => {
  ElMessageBox.confirm(`确定要重试任务 "${row.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await retryServerInitTask(row.id!)
      if (res.code === 200) {
        ElMessage.success('任务重试已启动')
        getTaskList()
      }
    } catch (error) {
      console.error('重试任务失败:', error)
      ElMessage.error('重试任务失败')
    }
  }).catch(() => {
    // 用户取消重试
  })
}

// 显示执行记录详情
const showExecutionDetail = (execution: ServerInitExecutionResponse) => {
  executionDetail.value = execution
  executionDialogVisible.value = true
}

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let res
        if (form.id) {
          // 更新任务
          const updateRequest: ServerInitTaskUpdateRequest = {
            name: form.name,
            description: form.description,
            script: form.script,
            parameters: form.parameters,
            timeoutSeconds: form.timeoutSeconds,
            maxRetries: form.maxRetries,
            serverIds: form.serverIds
          }
          res = await updateServerInitTask(form.id, updateRequest)
        } else {
          // 创建任务
          res = await createServerInitTask(form)
        }
        
        if (res.code === 200) {
          ElMessage.success(form.id ? '更新成功' : '创建成功')
          dialogVisible.value = false
          getTaskList()
        }
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error('提交失败')
      }
    }
  })
}

// 重置表单
const resetForm = () => {
  Object.assign(form, {
    id: undefined,
    name: '',
    description: '',
    type: 'CUSTOM',
    script: '',
    parameters: '',
    timeoutSeconds: 300,
    maxRetries: 3,
    serverIds: []
  })
  formRef.value?.resetFields()
}

// 处理分页大小变化
const handleSizeChange = (size: number) => {
  queryParams.size = size
  queryParams.page = 1
  getTaskList()
}

// 处理当前页变化
const handleCurrentChange = (page: number) => {
  queryParams.page = page
  getTaskList()
}

// 获取类型标签样式
const getTypeTagType = (type: string) => {
  const typeMap: Record<string, string> = {
    'SYSTEM_CONFIG': 'primary',
    'SECURITY_HARDENING': 'danger',
    'SOFTWARE_INSTALL': 'success',
    'NETWORK_CONFIG': 'warning',
    'USER_MANAGEMENT': 'info',
    'CUSTOM': ''
  }
  return typeMap[type] || ''
}

// 获取状态标签样式
const getStatusTagType = (status: string) => {
  const statusMap: Record<string, string> = {
    'PENDING': 'info',
    'RUNNING': 'primary',
    'SUCCESS': 'success',
    'FAILED': 'danger',
    'PARTIAL_SUCCESS': 'warning',
    'PARTIAL_FAILED': 'warning',
    'STOPPED': 'info'
  }
  return statusMap[status] || ''
}

// 获取类型标签文本
const getTypeLabel = (type: string) => {
  const typeMap: Record<string, string> = {
    'SYSTEM_CONFIG': '系统配置',
    'SECURITY_HARDENING': '安全加固',
    'SOFTWARE_INSTALL': '软件安装',
    'NETWORK_CONFIG': '网络配置',
    'USER_MANAGEMENT': '用户管理',
    'CUSTOM': '自定义'
  }
  return typeMap[type] || type
}

// 获取状态标签文本
const getStatusLabel = (status: string) => {
  const statusMap: Record<string, string> = {
    'PENDING': '待执行',
    'RUNNING': '执行中',
    'SUCCESS': '成功',
    'FAILED': '失败',
    'PARTIAL_SUCCESS': '部分成功',
    'PARTIAL_FAILED': '部分失败',
    'STOPPED': '已停止'
  }
  return statusMap[status] || status
}

// 初始化
onMounted(() => {
  getTaskList()
  getServers()
  getTaskTypes()
  getTaskStatuses()
})
</script>

<style scoped>
.server-init-task-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.filter-container {
  margin-bottom: 20px;
}

.filter-form {
  background-color: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
}

.table-container {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.execution-stats {
  display: flex;
  flex-direction: column;
  gap: 2px;
  font-size: 12px;
}

.stat-item {
  padding: 2px 4px;
  border-radius: 2px;
}

.stat-item.success {
  color: #67c23a;
}

.stat-item.running {
  color: #409eff;
}

.stat-item.failed {
  color: #f56c6c;
}

.task-detail {
  max-height: 600px;
  overflow-y: auto;
}

.detail-section {
  margin-top: 20px;
}

.detail-section h3 {
  margin-bottom: 10px;
  font-size: 16px;
  font-weight: bold;
}

.script-content,
.output-content,
.error-content {
  background-color: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  font-family: monospace;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 200px;
  overflow-y: auto;
}

.error-content {
  background-color: #fef0f0;
  color: #f56c6c;
}
</style>