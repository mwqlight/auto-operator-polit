<template>
  <div class="server-detail" v-if="server">
    <!-- 基本信息 -->
    <div class="detail-section glass-card q-mb-md">
      <h3 class="section-title">基本信息</h3>
      <div class="info-grid">
        <div class="info-item">
          <div class="info-label">服务器名称</div>
          <div class="info-value">{{ server.name }}</div>
        </div>
        <div class="info-item">
          <div class="info-label">主机名</div>
          <div class="info-value">{{ server.hostname }}</div>
        </div>
        <div class="info-item">
          <div class="info-label">IP地址</div>
          <div class="info-value">{{ server.ip }}</div>
        </div>
        <div class="info-item">
          <div class="info-label">状态</div>
          <div class="info-value">
            <span
              class="status-indicator"
              :class="server.status"
            ></span>
            {{ getStatusText(server.status) }}
          </div>
        </div>
        <div class="info-item">
          <div class="info-label">类型</div>
          <div class="info-value">{{ getTypeText(server.type) }}</div>
        </div>
        <div class="info-item">
          <div class="info-label">位置</div>
          <div class="info-value">{{ server.location }}</div>
        </div>
        <div class="info-item">
          <div class="info-label">操作系统</div>
          <div class="info-value">{{ server.os }} {{ server.osVersion }}</div>
        </div>
        <div class="info-item">
          <div class="info-label">标签</div>
          <div class="info-value">
            <q-chip
              v-for="tag in server.tags"
              :key="tag"
              :label="tag"
              color="secondary"
              text-color="white"
              size="sm"
              class="q-mr-xs"
            />
          </div>
        </div>
      </div>
    </div>
    
    <!-- 资源使用情况 -->
    <div class="resource-section">
      <div class="row q-col-gutter-md">
        <!-- CPU使用率 -->
        <div class="col-12 col-md-4">
          <div class="resource-card glass-card">
            <div class="resource-header">
              <q-icon name="memory" size="md" color="secondary" />
              <div class="resource-title">CPU使用率</div>
            </div>
            <div class="resource-content">
              <div class="resource-chart-container">
                <div ref="cpuChartRef" class="resource-chart"></div>
              </div>
              <div class="resource-info">
                <div class="resource-value">{{ server.cpu.usage }}%</div>
                <div class="resource-detail">{{ server.cpu.cores }}核心 {{ server.cpu.model }}</div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 内存使用率 -->
        <div class="col-12 col-md-4">
          <div class="resource-card glass-card">
            <div class="resource-header">
              <q-icon name="sd_storage" size="md" color="secondary" />
              <div class="resource-title">内存使用率</div>
            </div>
            <div class="resource-content">
              <div class="resource-chart-container">
                <div ref="memoryChartRef" class="resource-chart"></div>
              </div>
              <div class="resource-info">
                <div class="resource-value">{{ server.memory.usage }}%</div>
                <div class="resource-detail">{{ formatBytes(server.memory.used) }} / {{ formatBytes(server.memory.total) }}</div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 存储使用率 -->
        <div class="col-12 col-md-4">
          <div class="resource-card glass-card">
            <div class="resource-header">
              <q-icon name="storage" size="md" color="secondary" />
              <div class="resource-title">存储使用率</div>
            </div>
            <div class="resource-content">
              <div class="resource-chart-container">
                <div ref="storageChartRef" class="resource-chart"></div>
              </div>
              <div class="resource-info">
                <div class="resource-value">{{ server.storage.usage }}%</div>
                <div class="resource-detail">{{ formatBytes(server.storage.used) }} / {{ formatBytes(server.storage.total) }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 网络流量 -->
    <div class="network-section glass-card q-mb-md">
      <h3 class="section-title">网络流量</h3>
      <div class="network-stats">
        <div class="network-stat">
          <div class="network-icon inbound">
            <q-icon name="arrow_downward" size="md" />
          </div>
          <div class="network-info">
            <div class="network-label">入站流量</div>
            <div class="network-value">{{ formatBytes(server.network.inbound) }}/s</div>
          </div>
        </div>
        <div class="network-stat">
          <div class="network-icon outbound">
            <q-icon name="arrow_upward" size="md" />
          </div>
          <div class="network-info">
            <div class="network-label">出站流量</div>
            <div class="network-value">{{ formatBytes(server.network.outbound) }}/s</div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 操作按钮 -->
    <div class="action-section">
      <q-btn
        color="secondary"
        icon="edit"
        label="编辑"
        class="action-btn q-mr-sm"
        @click="$emit('edit', server)"
      />
      <q-btn
        color="secondary"
        icon="terminal"
        label="连接终端"
        class="action-btn q-mr-sm"
        @click="openTerminal"
      />
      <q-btn
        color="secondary"
        icon="restart_alt"
        label="重启"
        class="action-btn q-mr-sm"
        @click="rebootServer"
      />
      <q-btn
        color="secondary"
        icon="power_settings_new"
        label="关机"
        class="action-btn q-mr-sm"
        @click="shutdownServer"
      />
      <q-btn
        color="negative"
        icon="delete"
        label="删除"
        class="action-btn"
        @click="$emit('delete', server)"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick, watch } from 'vue'
import { useQuasar } from 'quasar'
import * as echarts from 'echarts'
import type { Server } from '@/types/server'

const props = defineProps<{
  server: Server | null
}>()

const emit = defineEmits<{
  edit: [server: Server]
  delete: [server: Server]
}>()

const $q = useQuasar()

// 图表引用
const cpuChartRef = ref<HTMLDivElement>()
const memoryChartRef = ref<HTMLDivElement>()
const storageChartRef = ref<HTMLDivElement>()

// 图表实例
let cpuChart: echarts.ECharts | null = null
let memoryChart: echarts.ECharts | null = null
let storageChart: echarts.ECharts | null = null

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

// 格式化字节
const formatBytes = (bytes: number) => {
  if (bytes === 0) return '0 B'
  
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

// 初始化图表
const initCharts = () => {
  nextTick(() => {
    // CPU使用率图表
    if (cpuChartRef.value && props.server) {
      cpuChart = echarts.init(cpuChartRef.value)
      const cpuOption = {
        series: [
          {
            type: 'gauge',
            center: ['50%', '60%'],
            radius: '90%',
            startAngle: 200,
            endAngle: -20,
            min: 0,
            max: 100,
            splitNumber: 10,
            itemStyle: {
              color: '#00f3ff'
            },
            progress: {
              show: true,
              width: 8
            },
            pointer: {
              show: false
            },
            axisLine: {
              lineStyle: {
                width: 8,
                color: [[1, 'rgba(255, 255, 255, 0.1)']]
              }
            },
            axisTick: {
              show: false
            },
            splitLine: {
              show: false
            },
            axisLabel: {
              show: false
            },
            detail: {
              valueAnimation: true,
              width: '60%',
              lineHeight: 40,
              height: 40,
              borderRadius: 8,
              offsetCenter: [0, '0%'],
              fontSize: 20,
              fontWeight: 'bold',
              formatter: '{value}%',
              color: '#fff'
            },
            data: [
              {
                value: props.server.cpu.usage
              }
            ]
          }
        ]
      }
      cpuChart.setOption(cpuOption)
      
      // 响应式调整
      window.addEventListener('resize', () => {
        cpuChart?.resize()
      })
    }
    
    // 内存使用率图表
    if (memoryChartRef.value && props.server) {
      memoryChart = echarts.init(memoryChartRef.value)
      const memoryOption = {
        series: [
          {
            type: 'gauge',
            center: ['50%', '60%'],
            radius: '90%',
            startAngle: 200,
            endAngle: -20,
            min: 0,
            max: 100,
            splitNumber: 10,
            itemStyle: {
              color: '#00f3ff'
            },
            progress: {
              show: true,
              width: 8
            },
            pointer: {
              show: false
            },
            axisLine: {
              lineStyle: {
                width: 8,
                color: [[1, 'rgba(255, 255, 255, 0.1)']]
              }
            },
            axisTick: {
              show: false
            },
            splitLine: {
              show: false
            },
            axisLabel: {
              show: false
            },
            detail: {
              valueAnimation: true,
              width: '60%',
              lineHeight: 40,
              height: 40,
              borderRadius: 8,
              offsetCenter: [0, '0%'],
              fontSize: 20,
              fontWeight: 'bold',
              formatter: '{value}%',
              color: '#fff'
            },
            data: [
              {
                value: props.server.memory.usage
              }
            ]
          }
        ]
      }
      memoryChart.setOption(memoryOption)
      
      // 响应式调整
      window.addEventListener('resize', () => {
        memoryChart?.resize()
      })
    }
    
    // 存储使用率图表
    if (storageChartRef.value && props.server) {
      storageChart = echarts.init(storageChartRef.value)
      const storageOption = {
        series: [
          {
            type: 'gauge',
            center: ['50%', '60%'],
            radius: '90%',
            startAngle: 200,
            endAngle: -20,
            min: 0,
            max: 100,
            splitNumber: 10,
            itemStyle: {
              color: '#00f3ff'
            },
            progress: {
              show: true,
              width: 8
            },
            pointer: {
              show: false
            },
            axisLine: {
              lineStyle: {
                width: 8,
                color: [[1, 'rgba(255, 255, 255, 0.1)']]
              }
            },
            axisTick: {
              show: false
            },
            splitLine: {
              show: false
            },
            axisLabel: {
              show: false
            },
            detail: {
              valueAnimation: true,
              width: '60%',
              lineHeight: 40,
              height: 40,
              borderRadius: 8,
              offsetCenter: [0, '0%'],
              fontSize: 20,
              fontWeight: 'bold',
              formatter: '{value}%',
              color: '#fff'
            },
            data: [
              {
                value: props.server.storage.usage
              }
            ]
          }
        ]
      }
      storageChart.setOption(storageOption)
      
      // 响应式调整
      window.addEventListener('resize', () => {
        storageChart?.resize()
      })
    }
  })
}

// 打开终端
const openTerminal = () => {
  $q.notify({
    type: 'info',
    message: '终端连接功能开发中'
  })
}

// 重启服务器
const rebootServer = () => {
  $q.dialog({
    title: '确认重启',
    message: '确定要重启此服务器吗？',
    ok: {
      label: '重启',
      color: 'secondary'
    },
    cancel: {
      label: '取消',
      color: 'secondary'
    }
  }).onOk(() => {
    $q.notify({
      type: 'positive',
      message: '重启命令已发送'
    })
  })
}

// 关闭服务器
const shutdownServer = () => {
  $q.dialog({
    title: '确认关机',
    message: '确定要关闭此服务器吗？',
    ok: {
      label: '关机',
      color: 'negative'
    },
    cancel: {
      label: '取消',
      color: 'secondary'
    }
  }).onOk(() => {
    $q.notify({
      type: 'positive',
      message: '关机命令已发送'
    })
  })
}

// 监听服务器数据变化
watch(() => props.server, () => {
  if (props.server) {
    nextTick(() => {
      // 更新图表数据
      if (cpuChart) {
        cpuChart.setOption({
          series: [{
            data: [{ value: props.server!.cpu.usage }]
          }]
        })
      }
      
      if (memoryChart) {
        memoryChart.setOption({
          series: [{
            data: [{ value: props.server!.memory.usage }]
          }]
        })
      }
      
      if (storageChart) {
        storageChart.setOption({
          series: [{
            data: [{ value: props.server!.storage.usage }]
          }]
        })
      }
    })
  }
}, { deep: true })

onMounted(() => {
  initCharts()
})
</script>

<style lang="scss" scoped>
.server-detail {
  padding: $spacing-lg;
}

.detail-section {
  padding: $spacing-lg;
}

.section-title {
  font-size: $font-size-lg;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: $spacing-md;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: $spacing-md;
}

.info-item {
  padding: $spacing-sm;
  border-radius: $border-radius-md;
  background: rgba(255, 255, 255, 0.02);
}

.info-label {
  font-size: $font-size-sm;
  color: $text-secondary;
  margin-bottom: 4px;
}

.info-value {
  font-size: $font-size-md;
  color: $text-primary;
  font-weight: 500;
}

.resource-section {
  margin-bottom: $spacing-lg;
}

.resource-card {
  padding: $spacing-md;
  height: 100%;
}

.resource-header {
  display: flex;
  align-items: center;
  margin-bottom: $spacing-md;
}

.resource-title {
  font-size: $font-size-md;
  font-weight: 500;
  color: $text-primary;
  margin-left: $spacing-sm;
}

.resource-content {
  display: flex;
  align-items: center;
  gap: $spacing-md;
}

.resource-chart-container {
  flex: 1;
  height: 120px;
}

.resource-chart {
  width: 100%;
  height: 100%;
}

.resource-info {
  flex: 1;
}

.resource-value {
  font-size: 24px;
  font-weight: 700;
  color: $secondary;
  margin-bottom: 4px;
}

.resource-detail {
  font-size: $font-size-sm;
  color: $text-secondary;
}

.network-section {
  padding: $spacing-lg;
}

.network-stats {
  display: flex;
  gap: $spacing-xl;
}

.network-stat {
  display: flex;
  align-items: center;
  gap: $spacing-md;
}

.network-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  
  &.inbound {
    background: $positive;
  }
  
  &.outbound {
    background: $info;
  }
}

.network-info {
  flex: 1;
}

.network-label {
  font-size: $font-size-sm;
  color: $text-secondary;
  margin-bottom: 4px;
}

.network-value {
  font-size: $font-size-md;
  color: $text-primary;
  font-weight: 500;
}

.action-section {
  display: flex;
  justify-content: center;
  gap: $spacing-md;
  margin-top: $spacing-lg;
}

.action-btn {
  min-width: 120px;
}
</style>