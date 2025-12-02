<template>
  <div class="server-management">
    <!-- 页面标题和操作区 -->
    <div class="page-header q-mb-md">
      <h1 class="cyber-title">服务器管理</h1>
      <div class="page-actions">
        <q-btn
          color="secondary"
          icon="add"
          label="添加服务器"
          class="cyber-button q-mr-sm"
          @click="showAddDialog = true"
        />
        <q-btn
          color="secondary"
          icon="upload_file"
          label="批量导入"
          class="cyber-button q-mr-sm"
          @click="showImportDialog = true"
        />
        <q-btn
          color="secondary"
          icon="download"
          label="导出"
          class="cyber-button"
          @click="exportServers"
        />
      </div>
    </div>

    <!-- 筛选和搜索区 -->
    <div class="filter-section glass-card q-mb-md">
      <div class="filter-row">
        <q-input
          v-model="filter.search"
          label="搜索服务器名称、IP或主机名"
          outlined
          dark
          color="secondary"
          clearable
          class="search-input"
          @update:model-value="handleSearch"
        >
          <template v-slot:prepend>
            <q-icon name="search" />
          </template>
        </q-input>
        
        <q-select
          v-model="filter.status"
          :options="statusOptions"
          label="状态"
          outlined
          dark
          color="secondary"
          clearable
          class="filter-select"
          @update:model-value="handleFilter"
        />
        
        <q-select
          v-model="filter.type"
          :options="typeOptions"
          label="类型"
          outlined
          dark
          color="secondary"
          clearable
          class="filter-select"
          @update:model-value="handleFilter"
        />
        
        <q-select
          v-model="filter.location"
          :options="locationOptions"
          label="位置"
          outlined
          dark
          color="secondary"
          clearable
          class="filter-select"
          @update:model-value="handleFilter"
        />
      </div>
    </div>

    <!-- 标签页 -->
    <div class="tab-container glass-card">
      <q-tabs
        v-model="tab"
        dense
        class="text-grey"
        active-color="secondary"
        indicator-color="secondary"
        align="justify"
        narrow-indicator
      >
        <q-tab name="servers" icon="dns" label="服务器列表" />
        <q-tab name="groups" icon="folder" label="分组管理" />
      </q-tabs>

      <q-separator dark />

      <!-- 标签页内容 -->
      <q-tab-panels v-model="tab" dark animated>
        <!-- 服务器列表标签页 -->
        <q-tab-panel name="servers" class="server-tab-panel">
    <div class="server-list glass-card">
      <q-table
        v-model:selected="selectedServers"
        :rows="servers"
        :columns="columns"
        row-key="id"
        selection="multiple"
        dark
        color="secondary"
        :pagination="pagination"
        :loading="loading"
        class="server-table"
        @request="onRequest"
      >
        <!-- 状态列 -->
        <template v-slot:body-cell-status="props">
          <q-td :props="props">
            <div class="status-cell">
              <span
                class="status-indicator"
                :class="props.value"
              ></span>
              <span>{{ getStatusText(props.value) }}</span>
            </div>
          </q-td>
        </template>
        
        <!-- CPU使用率列 -->
        <template v-slot:body-cell-cpu="props">
          <q-td :props="props">
            <div class="usage-cell">
              <q-linear-progress
                :value="props.value.usage / 100"
                color="secondary"
                size="md"
                class="usage-progress"
              />
              <span class="usage-text">{{ props.value.usage }}%</span>
            </div>
          </q-td>
        </template>
        
        <!-- 内存使用率列 -->
        <template v-slot:body-cell-memory="props">
          <q-td :props="props">
            <div class="usage-cell">
              <q-linear-progress
                :value="props.value.usage / 100"
                color="secondary"
                size="md"
                class="usage-progress"
              />
              <span class="usage-text">{{ props.value.usage }}%</span>
            </div>
          </q-td>
        </template>
        
        <!-- 存储使用率列 -->
        <template v-slot:body-cell-storage="props">
          <q-td :props="props">
            <div class="usage-cell">
              <q-linear-progress
                :value="props.value.usage / 100"
                color="secondary"
                size="md"
                class="usage-progress"
              />
              <span class="usage-text">{{ props.value.usage }}%</span>
            </div>
          </q-td>
        </template>
        
        <!-- 操作列 -->
        <template v-slot:body-cell-actions="props">
          <q-td :props="props">
            <div class="action-cell">
              <q-btn
                flat
                round
                color="secondary"
                icon="visibility"
                @click="viewServer(props.row)"
              >
                <q-tooltip>查看详情</q-tooltip>
              </q-btn>
              <q-btn
                flat
                round
                color="secondary"
                icon="edit"
                @click="editServer(props.row)"
              >
                <q-tooltip>编辑</q-tooltip>
              </q-btn>
              <q-btn
                flat
                round
                color="info"
                icon="settings_suggest"
                @click="initializeServerItem(props.row)"
              >
                <q-tooltip>初始化</q-tooltip>
              </q-btn>
              <q-btn
                flat
                round
                color="negative"
                icon="delete"
                @click="confirmDelete(props.row)"
              >
                <q-tooltip>删除</q-tooltip>
              </q-btn>
            </div>
          </q-td>
        </template>
      </q-table>
      
      <!-- 批量操作 -->
      <div v-if="selectedServers.length > 0" class="batch-actions">
        <span class="batch-info">已选择 {{ selectedServers.length }} 项</span>
        <div class="batch-buttons">
          <q-btn
            flat
            color="secondary"
            icon="power_settings_new"
            label="开机"
            @click="batchOperation('powerOn')"
          />
          <q-btn
            flat
            color="secondary"
            icon="power_off"
            label="关机"
            @click="batchOperation('powerOff')"
          />
          <q-btn
            flat
            color="secondary"
            icon="restart_alt"
            label="重启"
            @click="batchOperation('reboot')"
          />
          <q-btn
            flat
            color="info"
            icon="settings_suggest"
            label="批量初始化"
            @click="batchInitialize"
          />
          <q-btn
            flat
            color="negative"
            icon="delete"
            label="删除"
            @click="confirmBatchDelete"
          />
        </div>
      </div>
    </div>
        </q-tab-panel>
        
        <!-- 分组管理标签页 -->
        <q-tab-panel name="groups" class="group-tab-panel">
          <ServerGroup />
        </q-tab-panel>
      </q-tab-panels>
    </div>

    <!-- 添加/编辑服务器对话框 -->
    <q-dialog
      v-model="showAddDialog"
      persistent
      maximized
      transition-show="slide-up"
      transition-hide="slide-down"
    >
      <q-card class="dialog-card">
        <q-card-section class="row items-center q-pb-none">
          <div class="text-h6">{{ isEdit ? '编辑服务器' : '添加服务器' }}</div>
          <q-space />
          <q-btn
            icon="close"
            flat
            round
            dense
            v-close-popup
          />
        </q-card-section>
        
        <q-card-section>
          <server-form
            :server="currentServer"
            :is-edit="isEdit"
            @submit="handleServerSubmit"
            @cancel="showAddDialog = false"
          />
        </q-card-section>
      </q-card>
    </q-dialog>

    <!-- 服务器详情对话框 -->
    <q-dialog
      v-model="showDetailDialog"
      maximized
      transition-show="slide-up"
      transition-hide="slide-down"
    >
      <q-card class="dialog-card">
        <q-card-section class="row items-center q-pb-none">
          <div class="text-h6">服务器详情</div>
          <q-space />
          <q-btn
            icon="close"
            flat
            round
            dense
            v-close-popup
          />
        </q-card-section>
        
        <q-card-section>
          <server-detail :server="currentServer" />
        </q-card-section>
      </q-card>
    </q-dialog>

    <!-- 批量导入对话框 -->
    <q-dialog
      v-model="showImportDialog"
      persistent
    >
      <q-card class="dialog-card">
        <q-card-section class="row items-center q-pb-none">
          <div class="text-h6">批量导入服务器</div>
          <q-space />
          <q-btn
            icon="close"
            flat
            round
            dense
            v-close-popup
          />
        </q-card-section>
        
        <q-card-section>
          <server-import @import="handleImport" @cancel="showImportDialog = false" />
        </q-card-section>
      </q-card>
    </q-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useQuasar } from 'quasar'
import { useRouter } from 'vue-router'
import type { Server, ServerFilter } from '@/types/server'
import { getServerList, deleteServer, batchOperationServers, initializeServer } from '@/api/modules/server'
import ServerForm from './components/ServerForm.vue'
import ServerDetail from './components/ServerDetail.vue'
import ServerImport from './components/ServerImport.vue'
import ServerGroup from './components/ServerGroup.vue'
import * as XLSX from 'xlsx'

const router = useRouter()
const $q = useQuasar()

// 标签页
const tab = ref('servers')

// 状态
const loading = ref(false)
const servers = ref<Server[]>([])
const selectedServers = ref<Server[]>([])
const showAddDialog = ref(false)
const showDetailDialog = ref(false)
const showImportDialog = ref(false)
const isEdit = ref(false)
const currentServer = ref<Server | null>(null)

// 筛选条件
const filter = reactive<ServerFilter>({
  search: '',
  status: '',
  type: '',
  location: '',
  page: 1,
  pageSize: 20
})

// 分页
const pagination = ref({
  sortBy: 'id',
  descending: false,
  page: 1,
  rowsPerPage: 20,
  rowsNumber: 0
})

// 表格列定义
const columns = [
  {
    name: 'name',
    required: true,
    label: '服务器名称',
    align: 'left',
    field: 'name',
    sortable: true
  },
  {
    name: 'hostname',
    align: 'center',
    label: '主机名',
    field: 'hostname',
    sortable: true
  },
  {
    name: 'ip',
    align: 'center',
    label: 'IP地址',
    field: 'ip',
    sortable: true
  },
  {
    name: 'status',
    align: 'center',
    label: '状态',
    field: 'status',
    sortable: true
  },
  {
    name: 'type',
    align: 'center',
    label: '类型',
    field: 'type',
    sortable: true
  },
  {
    name: 'location',
    align: 'center',
    label: '位置',
    field: 'location',
    sortable: true
  },
  {
    name: 'cpu',
    align: 'center',
    label: 'CPU使用率',
    field: 'cpu',
    sortable: true
  },
  {
    name: 'memory',
    align: 'center',
    label: '内存使用率',
    field: 'memory',
    sortable: true
  },
  {
    name: 'storage',
    align: 'center',
    label: '存储使用率',
    field: 'storage',
    sortable: true
  },
  {
    name: 'actions',
    align: 'center',
    label: '操作',
    field: 'actions'
  }
]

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

const locationOptions = [
  { label: '北京', value: '北京' },
  { label: '上海', value: '上海' },
  { label: '广州', value: '广州' },
  { label: '深圳', value: '深圳' },
  { label: '杭州', value: '杭州' }
]

// 获取服务器列表
const loadServers = async () => {
  loading.value = true
  try {
    const params = {
      ...filter,
      page: pagination.value.page,
      pageSize: pagination.value.rowsPerPage
    }
    
    const response = await getServerList(params)
    
    if (response.code === 200) {
      servers.value = response.data.items
      pagination.value.rowsNumber = response.data.total
    }
  } catch (error) {
    console.error('获取服务器列表失败:', error)
    $q.notify({
      type: 'negative',
      message: '获取服务器列表失败'
    })
  } finally {
    loading.value = false
  }
}

// 保持向后兼容
const fetchServers = loadServers

// 表格请求处理
const onRequest = async (props: any) => {
  const { page, rowsPerPage, sortBy, descending } = props.pagination
  const filter = props.filter
  
  loading.value = true
  
  try {
    const response = await getServerList({
      page,
      size: rowsPerPage,
      sortBy,
      descending,
      ...filter
    })
    
    if (response.code === 200) {
      servers.value = response.data.items
      pagination.value.rowsNumber = response.data.total
      
      // 更新分页信息
      pagination.value.page = page
      pagination.value.rowsPerPage = rowsPerPage
      pagination.value.sortBy = sortBy
      pagination.value.descending = descending
    }
  } catch (error) {
    console.error('加载服务器列表失败:', error)
    $q.notify({
      type: 'negative',
      message: '加载服务器列表失败'
    })
  } finally {
    loading.value = false
  }
}

// 搜索处理
const handleSearch = () => {
  pagination.value.page = 1
  loadServers()
}

// 筛选处理
const handleFilter = () => {
  pagination.value.page = 1
  loadServers()
}

// 重置搜索
const resetSearch = () => {
  Object.assign(filter, {
    status: '',
    type: '',
    location: '',
    search: ''
  })
  pagination.value.page = 1
  loadServers()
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

// 查看服务器详情
const viewServer = (server: Server) => {
  currentServer.value = server
  showDetailDialog.value = true
}

// 编辑服务器
const editServer = (server: Server) => {
  currentServer.value = { ...server }
  isEdit.value = true
  showAddDialog.value = true
}

// 确认删除
const confirmDelete = (server: Server) => {
  $q.dialog({
    title: '确认删除',
    message: `确定要删除服务器 "${server.name}" 吗？`,
    ok: {
      label: '删除',
      color: 'negative'
    },
    cancel: {
      label: '取消',
      color: 'secondary'
    }
  }).onOk(async () => {
    try {
      const response = await deleteServer(server.id)
      
      if (response.code === 200) {
        $q.notify({
          type: 'positive',
          message: '删除成功'
        })
        loadServers()
      }
    } catch (error) {
      console.error('删除服务器失败:', error)
      $q.notify({
        type: 'negative',
        message: '删除服务器失败'
      })
    }
  })
}

// 确认批量删除
const confirmBatchDelete = () => {
  const serverNames = selectedServers.value.map(s => s.name).join(', ')
  
  $q.dialog({
    title: '确认批量删除',
    message: `确定要删除以下服务器吗？\n${serverNames}`,
    ok: {
      label: '删除',
      color: 'negative'
    },
    cancel: {
      label: '取消',
      color: 'secondary'
    }
  }).onOk(async () => {
    try {
      const serverIds = selectedServers.value.map(s => s.id)
      const response = await batchOperationServers({
        serverIds,
        operation: 'delete'
      })
      
      if (response.code === 200) {
        $q.notify({
          type: 'positive',
          message: '批量删除成功'
        })
        selectedServers.value = []
        loadServers()
      }
    } catch (error) {
      console.error('批量删除服务器失败:', error)
      $q.notify({
        type: 'negative',
        message: '批量删除服务器失败'
      })
    }
  })
}

// 批量操作
const batchOperation = (operation: string) => {
  if (selectedServers.value.length === 0) {
    $q.notify({
      type: 'warning',
      message: '请先选择服务器'
    })
    return
  }
  
  $q.dialog({
    title: '确认操作',
    message: `确定要对选中的 ${selectedServers.value.length} 台服务器执行 ${operation} 操作吗？`,
    cancel: true,
    persistent: true
  }).onOk(async () => {
    try {
      const serverIds = selectedServers.value.map(server => server.id)
      await batchOperationServers({
        operation,
        serverIds
      })
      
      $q.notify({
        type: 'positive',
        message: `批量${operation}操作成功`
      })
      
      selectedServers.value = []
      loadServers()
    } catch (error) {
      console.error(`批量${operation}操作失败:`, error)
      $q.notify({
        type: 'negative',
        message: `批量${operation}操作失败`
      })
    }
  })
}

// 导出服务器数据
const exportServers = () => {
  const data = servers.value.map(server => ({
    '服务器名称': server.name,
    '主机名': server.hostname,
    'IP地址': server.ip,
    '状态': getStatusText(server.status),
    '类型': getTypeText(server.type),
    '位置': server.location,
    'CPU使用率(%)': server.cpu?.usage || 0,
    '内存使用率(%)': server.memory?.usage || 0,
    '存储使用率(%)': server.storage?.usage || 0
  }))
  
  const wb = XLSX.utils.book_new()
  const ws = XLSX.utils.json_to_sheet(data)
  XLSX.utils.book_append_sheet(wb, ws, '服务器列表')
  XLSX.writeFile(wb, `服务器列表_${new Date().toISOString().slice(0, 10)}.xlsx`)
}

// 处理服务器表单提交
const handleServerSubmit = (server: Server) => {
  showAddDialog.value = false
  loadServers()
}

// 处理导入
const handleImport = () => {
  showImportDialog.value = false
  loadServers()
}

// 批量初始化服务器
const batchInitialize = () => {
  if (selectedServers.value.length === 0) {
    $q.notify({
      type: 'warning',
      message: '请先选择服务器'
    })
    return
  }
  
  $q.dialog({
    title: '确认批量初始化',
    message: `确定要对选中的 ${selectedServers.value.length} 台服务器执行初始化操作吗？这将执行系统初始化和基础配置。`,
    cancel: true,
    persistent: true
  }).onOk(async () => {
    try {
      const promises = selectedServers.value.map(server => initializeServer(server.id))
      await Promise.all(promises)
      
      $q.notify({
        type: 'positive',
        message: '批量初始化操作成功'
      })
      
      selectedServers.value = []
      loadServers()
    } catch (error) {
      console.error('批量初始化服务器失败:', error)
      $q.notify({
        type: 'negative',
        message: '批量初始化服务器失败'
      })
    }
  })
}

// 初始化服务器
const initializeServerItem = async (server: Server) => {
  $q.dialog({
    title: '确认初始化',
    message: `确定要初始化服务器 "${server.name}" 吗？这将执行系统初始化和基础配置。`,
    cancel: true,
    persistent: true
  }).onOk(async () => {
    try {
      await initializeServer(server.id)
      $q.notify({
        type: 'positive',
        message: '服务器初始化成功'
      })
      loadServers()
    } catch (error) {
      console.error('初始化服务器失败:', error)
      $q.notify({
        type: 'negative',
        message: '初始化服务器失败'
      })
    }
  })
}

// 页面挂载时获取数据
onMounted(() => {
  loadServers()
})
</script>

<style lang="scss" scoped>
.server-management {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 $spacing-lg;
}

.page-actions {
  display: flex;
  gap: $spacing-sm;
}

.filter-section {
  padding: $spacing-md;
  margin-bottom: $spacing-md;
}

.filter-row {
  display: flex;
  gap: $spacing-md;
  align-items: center;
  
  @media (max-width: 768px) {
    flex-direction: column;
    align-items: stretch;
  }
}

.search-input {
  flex: 1;
  min-width: 250px;
}

.filter-select {
  min-width: 150px;
}

.tab-container {
  margin: 0 $spacing-lg $spacing-lg $spacing-lg;
  overflow: hidden;
  flex: 1;
  min-height: 0;
}

.server-tab-panel,
.group-tab-panel {
  padding: 0;
  height: 100%;
}

.server-list {
  height: 100%;
  overflow: hidden;
  padding: 0;
}

.server-table {
  height: calc(100vh - 300px); /* 调整高度以确保布局正确 */
}

.status-cell {
  display: flex;
  align-items: center;
}

.usage-cell {
  display: flex;
  align-items: center;
  gap: $spacing-sm;
  width: 100%;
}

.usage-progress {
  flex: 1;
}

.usage-text {
  min-width: 40px;
  text-align: right;
}

.action-cell {
  display: flex;
  justify-content: center;
  gap: $spacing-xs;
}

.batch-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: $spacing-md;
  border-top: 1px solid $dark-border;
  background: rgba(255, 255, 255, 0.03);
  backdrop-filter: blur(10px);
  position: sticky;
  bottom: 0;
  z-index: 10;
}

.batch-info {
  color: $text-secondary;
}

.batch-buttons {
  display: flex;
  gap: $spacing-xs;
  
  @media (max-width: 768px) {
    flex-wrap: wrap;
  }
}

.dialog-card {
  background: $dark-bg;
  color: $text-primary;
}
</style>