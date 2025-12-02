<template>
  <div class="server-group-management">
    <div class="group-header">
      <div class="header-title">
        <h3>服务器分组管理</h3>
        <p>创建和管理服务器分组，便于批量操作和管理</p>
      </div>
      
      <div class="header-actions">
        <q-btn
          color="secondary"
          icon="add"
          label="新建分组"
          @click="showCreateDialog = true"
        />
      </div>
    </div>
    
    <div class="group-content">
      <div class="group-list">
        <div
          v-for="group in serverGroups"
          :key="group.id"
          class="group-card glass-card"
          :class="{ active: selectedGroupId === group.id }"
          @click="selectGroup(group.id)"
        >
          <div class="group-header-info">
            <div class="group-icon">
              <q-icon :name="getGroupIcon(group.type)" size="lg" :color="getGroupColor(group.type)" />
            </div>
            <div class="group-basic-info">
              <h4>{{ group.name }}</h4>
              <p>{{ group.description }}</p>
            </div>
            <div class="group-actions">
              <q-btn
                flat
                round
                color="secondary"
                icon="edit"
                @click.stop="editGroup(group)"
              />
              <q-btn
                flat
                round
                color="negative"
                icon="delete"
                @click.stop="confirmDeleteGroup(group)"
              />
            </div>
          </div>
          
          <div class="group-stats">
            <div class="stat-item">
              <div class="stat-value">{{ group.serverCount || 0 }}</div>
              <div class="stat-label">服务器</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ getOnlineServerCount(group) }}</div>
              <div class="stat-label">在线</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ getOfflineServerCount(group) }}</div>
              <div class="stat-label">离线</div>
            </div>
          </div>
          
          <div class="group-tags">
            <q-chip
              v-for="tag in group.tags"
              :key="tag"
              size="sm"
              color="secondary"
              text-color="white"
            >
              {{ tag }}
            </q-chip>
          </div>
        </div>
      </div>
      
      <div class="group-details" v-if="selectedGroup">
        <div class="details-header">
          <h4>{{ selectedGroup.name }} - 服务器列表</h4>
          <q-btn
            color="secondary"
            icon="add"
            label="添加服务器"
            @click="showAddServerDialog = true"
          />
        </div>
        
        <div class="server-list">
          <q-table
            :rows="groupServers"
            :columns="serverColumns"
            row-key="id"
            dark
            color="secondary"
            flat
            bordered
            selection="multiple"
            v-model:selected="selectedServers"
            :pagination="{ rowsPerPage: 10 }"
            class="server-table"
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
            
            <!-- CPU使用率列 -->
            <template v-slot:body-cell-cpu="props">
              <q-td :props="props">
                <div class="cpu-usage">
                  <q-linear-progress
                    :value="props.value / 100"
                    :color="getUsageColor(props.value)"
                    size="md"
                  />
                  <span class="usage-text">{{ props.value }}%</span>
                </div>
              </q-td>
            </template>
            
            <!-- 内存使用率列 -->
            <template v-slot:body-cell-memory="props">
              <q-td :props="props">
                <div class="memory-usage">
                  <q-linear-progress
                    :value="props.value / 100"
                    :color="getUsageColor(props.value)"
                    size="md"
                  />
                  <span class="usage-text">{{ props.value }}%</span>
                </div>
              </q-td>
            </template>
            
            <!-- 操作列 -->
            <template v-slot:body-cell-actions="props">
              <q-td :props="props">
                <q-btn
                  flat
                  round
                  color="secondary"
                  icon="remove"
                  @click="removeServerFromGroup(props.row)"
                >
                  <q-tooltip>从分组中移除</q-tooltip>
                </q-btn>
              </q-td>
            </template>
          </q-table>
        </div>
        
        <div class="batch-actions" v-if="selectedServers.length > 0">
          <q-btn
            color="secondary"
            icon="power_settings_new"
            label="批量关机"
            @click="batchOperation('shutdown')"
          />
          <q-btn
            color="secondary"
            icon="restart_alt"
            label="批量重启"
            @click="batchOperation('restart')"
          />
          <q-btn
            color="secondary"
            icon="delete"
            label="批量移除"
            @click="batchRemoveServers"
          />
        </div>
      </div>
      
      <div class="empty-state" v-else>
        <q-icon name="folder_open" size="xl" color="secondary" />
        <p>选择一个分组查看详情</p>
      </div>
    </div>
    
    <!-- 创建/编辑分组对话框 -->
    <q-dialog v-model="showCreateDialog" persistent>
      <q-card class="group-form-card glass-card">
        <q-card-section>
          <div class="text-h6">{{ editingGroup ? '编辑分组' : '创建分组' }}</div>
        </q-card-section>
        
        <q-separator dark />
        
        <q-card-section>
          <q-form ref="groupForm" @submit="saveGroup">
            <div class="form-row">
              <div class="form-col">
                <q-input
                  v-model="groupForm.name"
                  label="分组名称"
                  dark
                  color="secondary"
                  outlined
                  :rules="[val => !!val || '分组名称不能为空']"
                />
              </div>
              <div class="form-col">
                <q-select
                  v-model="groupForm.type"
                  :options="groupTypeOptions"
                  label="分组类型"
                  dark
                  color="secondary"
                  outlined
                  emit-value
                  map-options
                />
              </div>
            </div>
            
            <q-input
              v-model="groupForm.description"
              label="分组描述"
              dark
              color="secondary"
              outlined
              type="textarea"
              rows="3"
            />
            
            <q-select
              v-model="groupForm.tags"
              :options="tagOptions"
              label="标签"
              dark
              color="secondary"
              outlined
              multiple
              use-chips
              use-input
              new-value-mode="add-unique"
              @new-value="addTag"
            />
          </q-form>
        </q-card-section>
        
        <q-separator dark />
        
        <q-card-actions align="right">
          <q-btn flat color="secondary" label="取消" @click="cancelGroupForm" />
          <q-btn color="secondary" label="保存" @click="saveGroup" />
        </q-card-actions>
      </q-card>
    </q-dialog>
    
    <!-- 添加服务器到分组对话框 -->
    <q-dialog v-model="showAddServerDialog" persistent>
      <q-card class="add-server-card glass-card">
        <q-card-section>
          <div class="text-h6">添加服务器到分组</div>
        </q-card-section>
        
        <q-separator dark />
        
        <q-card-section>
          <q-table
            :rows="availableServers"
            :columns="serverColumns"
            row-key="id"
            dark
            color="secondary"
            flat
            bordered
            selection="multiple"
            v-model:selected="serversToAdd"
            :pagination="{ rowsPerPage: 10 }"
            class="server-table"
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
            
            <!-- CPU使用率列 -->
            <template v-slot:body-cell-cpu="props">
              <q-td :props="props">
                <div class="cpu-usage">
                  <q-linear-progress
                    :value="props.value / 100"
                    :color="getUsageColor(props.value)"
                    size="md"
                  />
                  <span class="usage-text">{{ props.value }}%</span>
                </div>
              </q-td>
            </template>
            
            <!-- 内存使用率列 -->
            <template v-slot:body-cell-memory="props">
              <q-td :props="props">
                <div class="memory-usage">
                  <q-linear-progress
                    :value="props.value / 100"
                    :color="getUsageColor(props.value)"
                    size="md"
                  />
                  <span class="usage-text">{{ props.value }}%</span>
                </div>
              </q-td>
            </template>
          </q-table>
        </q-card-section>
        
        <q-separator dark />
        
        <q-card-actions align="right">
          <q-btn flat color="secondary" label="取消" @click="showAddServerDialog = false" />
          <q-btn color="secondary" label="添加" @click="addServersToGroup" :disable="serversToAdd.length === 0" />
        </q-card-actions>
      </q-card>
    </q-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useQuasar } from 'quasar'
import { getServerGroups, createServerGroup, updateServerGroup, deleteServerGroup } from '@/api/modules/server'
import type { ServerGroup, Server } from '@/types/server'

const $q = useQuasar()

// 对话框状态
const showCreateDialog = ref(false)
const showAddServerDialog = ref(false)

// 分组数据
const serverGroups = ref<ServerGroup[]>([])
const selectedGroupId = ref<string | null>(null)
const editingGroup = ref<ServerGroup | null>(null)

// 分组表单
const groupForm = ref({
  name: '',
  description: '',
  type: 'environment',
  tags: [] as string[]
})

// 分组类型选项
const groupTypeOptions = [
  { label: '环境', value: 'environment' },
  { label: '功能', value: 'function' },
  { label: '业务', value: 'business' },
  { label: '其他', value: 'other' }
]

// 标签选项
const tagOptions = ref(['生产环境', '测试环境', '开发环境', 'Web服务器', '数据库', '缓存', '消息队列'])

// 服务器数据
const allServers = ref<Server[]>([])
const selectedServers = ref<Server[]>([])
const serversToAdd = ref<Server[]>([])

// 服务器表格列
const serverColumns = [
  {
    name: 'name',
    required: true,
    label: '服务器名称',
    align: 'left',
    field: 'name'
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
    name: 'cpu',
    align: 'center',
    label: 'CPU使用率',
    field: 'cpuUsage'
  },
  {
    name: 'memory',
    align: 'center',
    label: '内存使用率',
    field: 'memoryUsage'
  },
  {
    name: 'actions',
    align: 'center',
    label: '操作',
    field: 'actions'
  }
]

// 计算属性
const selectedGroup = computed(() => {
  return serverGroups.value.find(group => group.id === selectedGroupId.value)
})

const groupServers = computed(() => {
  if (!selectedGroup.value) return []
  return allServers.value.filter(server => 
    selectedGroup.value?.servers?.includes(server.id)
  )
})

const availableServers = computed(() => {
  if (!selectedGroup.value) return []
  return allServers.value.filter(server => 
    !selectedGroup.value?.servers?.includes(server.id)
  )
})

// 获取分组图标
const getGroupIcon = (type: string) => {
  const iconMap: Record<string, string> = {
    environment: 'cloud',
    function: 'settings',
    business: 'business',
    other: 'folder'
  }
  return iconMap[type] || 'folder'
}

// 获取分组颜色
const getGroupColor = (type: string) => {
  const colorMap: Record<string, string> = {
    environment: 'primary',
    function: 'secondary',
    business: 'accent',
    other: 'grey'
  }
  return colorMap[type] || 'grey'
}

// 获取在线服务器数量
const getOnlineServerCount = (group: ServerGroup) => {
  if (!group.servers) return 0
  return allServers.value.filter(server => 
    group.servers?.includes(server.id) && server.status === 'online'
  ).length
}

// 获取离线服务器数量
const getOfflineServerCount = (group: ServerGroup) => {
  if (!group.servers) return 0
  return allServers.value.filter(server => 
    group.servers?.includes(server.id) && server.status === 'offline'
  ).length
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

// 获取使用率颜色
const getUsageColor = (value: number) => {
  if (value < 50) return 'positive'
  if (value < 80) return 'warning'
  return 'negative'
}

// 选择分组
const selectGroup = (groupId: string) => {
  selectedGroupId.value = groupId
}

// 编辑分组
const editGroup = (group: ServerGroup) => {
  editingGroup.value = { ...group }
  groupForm.value = {
    name: group.name,
    description: group.description,
    type: group.type,
    tags: [...group.tags]
  }
  showCreateDialog.value = true
}

// 确认删除分组
const confirmDeleteGroup = (group: ServerGroup) => {
  $q.dialog({
    title: '确认删除',
    message: `确定要删除分组 "${group.name}" 吗？`,
    cancel: true,
    persistent: true
  }).onOk(() => {
    deleteGroup(group.id)
  })
}

// 删除分组
const deleteGroup = async (groupId: string) => {
  try {
    await deleteServerGroup(groupId)
    $q.notify({
      type: 'positive',
      message: '分组删除成功'
    })
    loadServerGroups()
    
    // 如果删除的是当前选中的分组，清空选择
    if (selectedGroupId.value === groupId) {
      selectedGroupId.value = null
    }
  } catch (error) {
    console.error('删除分组失败:', error)
    $q.notify({
      type: 'negative',
      message: '分组删除失败'
    })
  }
}

// 保存分组
const saveGroup = async () => {
  try {
    if (editingGroup.value) {
      // 更新分组
      await updateServerGroup(editingGroup.value.id, {
        name: groupForm.value.name,
        description: groupForm.value.description,
        type: groupForm.value.type,
        tags: groupForm.value.tags
      })
      $q.notify({
        type: 'positive',
        message: '分组更新成功'
      })
    } else {
      // 创建分组
      await createServerGroup({
        name: groupForm.value.name,
        description: groupForm.value.description,
        type: groupForm.value.type,
        tags: groupForm.value.tags
      })
      $q.notify({
        type: 'positive',
        message: '分组创建成功'
      })
    }
    
    showCreateDialog.value = false
    loadServerGroups()
    resetGroupForm()
  } catch (error) {
    console.error('保存分组失败:', error)
    $q.notify({
      type: 'negative',
      message: '保存分组失败'
    })
  }
}

// 取消分组表单
const cancelGroupForm = () => {
  showCreateDialog.value = false
  resetGroupForm()
}

// 重置分组表单
const resetGroupForm = () => {
  groupForm.value = {
    name: '',
    description: '',
    type: 'environment',
    tags: []
  }
  editingGroup.value = null
}

// 添加标签
const addTag = (val: string, done: (val?: string) => void) => {
  if (!tagOptions.value.includes(val)) {
    tagOptions.value.push(val)
  }
  done(val)
}

// 添加服务器到分组
const addServersToGroup = async () => {
  if (!selectedGroup.value || serversToAdd.value.length === 0) return
  
  try {
    const serverIds = [
      ...(selectedGroup.value.servers || []),
      ...serversToAdd.value.map(server => server.id)
    ]
    
    await updateServerGroup(selectedGroup.value.id, {
      servers: serverIds
    })
    
    $q.notify({
      type: 'positive',
      message: `已添加 ${serversToAdd.value.length} 台服务器到分组`
    })
    
    showAddServerDialog.value = false
    serversToAdd.value = []
    loadServerGroups()
  } catch (error) {
    console.error('添加服务器到分组失败:', error)
    $q.notify({
      type: 'negative',
      message: '添加服务器到分组失败'
    })
  }
}

// 从分组中移除服务器
const removeServerFromGroup = async (server: Server) => {
  if (!selectedGroup.value) return
  
  try {
    const serverIds = (selectedGroup.value.servers || []).filter(id => id !== server.id)
    
    await updateServerGroup(selectedGroup.value.id, {
      servers: serverIds
    })
    
    $q.notify({
      type: 'positive',
      message: `已从分组中移除服务器 "${server.name}"`
    })
    
    loadServerGroups()
  } catch (error) {
    console.error('从分组中移除服务器失败:', error)
    $q.notify({
      type: 'negative',
      message: '从分组中移除服务器失败'
    })
  }
}

// 批量移除服务器
const batchRemoveServers = async () => {
  if (!selectedGroup.value || selectedServers.value.length === 0) return
  
  $q.dialog({
    title: '确认移除',
    message: `确定要从分组中移除选中的 ${selectedServers.value.length} 台服务器吗？`,
    cancel: true,
    persistent: true
  }).onOk(async () => {
    try {
      const serverIdsToRemove = selectedServers.value.map(server => server.id)
      const serverIds = (selectedGroup.value?.servers || []).filter(id => 
        !serverIdsToRemove.includes(id)
      )
      
      await updateServerGroup(selectedGroup.value!.id, {
        servers: serverIds
      })
      
      $q.notify({
        type: 'positive',
        message: `已从分组中移除 ${selectedServers.value.length} 台服务器`
      })
      
      selectedServers.value = []
      loadServerGroups()
    } catch (error) {
      console.error('批量移除服务器失败:', error)
      $q.notify({
        type: 'negative',
        message: '批量移除服务器失败'
      })
    }
  })
}

// 批量操作
const batchOperation = (operation: string) => {
  if (selectedServers.value.length === 0) return
  
  $q.dialog({
    title: '确认操作',
    message: `确定要对选中的 ${selectedServers.value.length} 台服务器执行 ${operation} 操作吗？`,
    cancel: true,
    persistent: true
  }).onOk(() => {
    // 这里应该调用实际的批量操作API
    $q.notify({
      type: 'positive',
      message: `已对 ${selectedServers.value.length} 台服务器执行 ${operation} 操作`
    })
    
    selectedServers.value = []
  })
}

// 加载服务器分组
const loadServerGroups = async () => {
  try {
    const response = await getServerGroups()
    serverGroups.value = response.data.items
  } catch (error) {
    console.error('加载服务器分组失败:', error)
    $q.notify({
      type: 'negative',
      message: '加载服务器分组失败'
    })
  }
}

// 加载服务器数据
const loadServers = async () => {
  try {
    // 这里应该调用实际的API获取服务器列表
    // const response = await getServerList()
    // allServers.value = response.data.items
    
    // 模拟数据
    allServers.value = [
      {
        id: '1',
        name: 'web-server-01',
        hostname: 'web01',
        ip: '192.168.1.100',
        status: 'online',
        type: 'physical',
        location: '北京',
        os: 'CentOS',
        osVersion: '7.9',
        cpuCores: 4,
        memoryGB: 16,
        storageGB: 500,
        cpuUsage: 45,
        memoryUsage: 62,
        storageUsage: 38,
        networkIn: 1024,
        networkOut: 2048,
        uptime: 86400,
        tags: ['生产环境', 'Web服务器'],
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString()
      },
      {
        id: '2',
        name: 'db-server-01',
        hostname: 'db01',
        ip: '192.168.1.101',
        status: 'online',
        type: 'physical',
        location: '北京',
        os: 'Ubuntu',
        osVersion: '20.04',
        cpuCores: 8,
        memoryGB: 32,
        storageGB: 1000,
        cpuUsage: 78,
        memoryUsage: 85,
        storageUsage: 42,
        networkIn: 2048,
        networkOut: 1024,
        uptime: 172800,
        tags: ['生产环境', '数据库'],
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString()
      }
    ]
  } catch (error) {
    console.error('加载服务器数据失败:', error)
    $q.notify({
      type: 'negative',
      message: '加载服务器数据失败'
    })
  }
}

// 初始化
onMounted(() => {
  loadServerGroups()
  loadServers()
})
</script>

<style lang="scss" scoped>
.server-group-management {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.group-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: $spacing-lg;
  
  .header-title {
    h3 {
      margin: 0 0 $spacing-xs 0;
      color: $text-primary;
    }
    
    p {
      margin: 0;
      color: $text-secondary;
    }
  }
}

.group-content {
  display: flex;
  gap: $spacing-lg;
  flex: 1;
  min-height: 0;
}

.group-list {
  width: 320px;
  overflow-y: auto;
}

.group-card {
  padding: $spacing-md;
  margin-bottom: $spacing-md;
  cursor: pointer;
  transition: $transition-normal;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 16px rgba(0, 0, 0, 0.2);
  }
  
  &.active {
    border: 1px solid $secondary;
  }
}

.group-header-info {
  display: flex;
  align-items: flex-start;
  gap: $spacing-md;
  margin-bottom: $spacing-md;
  
  .group-icon {
    flex-shrink: 0;
  }
  
  .group-basic-info {
    flex: 1;
    
    h4 {
      margin: 0 0 $spacing-xs 0;
      color: $text-primary;
    }
    
    p {
      margin: 0;
      color: $text-secondary;
      font-size: $font-size-sm;
    }
  }
  
  .group-actions {
    display: flex;
    gap: $spacing-xs;
  }
}

.group-stats {
  display: flex;
  justify-content: space-between;
  margin-bottom: $spacing-md;
}

.stat-item {
  text-align: center;
  
  .stat-value {
    font-size: $font-size-lg;
    font-weight: 600;
    color: $text-primary;
  }
  
  .stat-label {
    font-size: $font-size-xs;
    color: $text-secondary;
  }
}

.group-tags {
  display: flex;
  flex-wrap: wrap;
  gap: $spacing-xs;
}

.group-details {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.details-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: $spacing-md;
  
  h4 {
    margin: 0;
    color: $text-primary;
  }
}

.server-list {
  flex: 1;
  overflow: hidden;
}

.server-table {
  height: 100%;
}

.cpu-usage,
.memory-usage {
  display: flex;
  align-items: center;
  gap: $spacing-sm;
  
  .usage-text {
    font-size: $font-size-sm;
    color: $text-secondary;
  }
}

.batch-actions {
  display: flex;
  gap: $spacing-sm;
  margin-top: $spacing-md;
}

.empty-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: $text-secondary;
  
  p {
    margin-top: $spacing-md;
  }
}

.group-form-card,
.add-server-card {
  min-width: 600px;
  max-width: 80vw;
  max-height: 80vh;
}

.form-row {
  display: flex;
  gap: $spacing-md;
  margin-bottom: $spacing-md;
}

.form-col {
  flex: 1;
}
</style>