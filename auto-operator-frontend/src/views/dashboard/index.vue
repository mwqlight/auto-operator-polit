<template>
  <div class="dashboard-container">
    <!-- 顶部统计卡片 -->
    <div class="stats-row q-mb-md">
      <div class="stat-card glass-card">
        <div class="stat-icon">
          <q-icon name="computer" size="md" color="secondary" />
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.totalServers }}</div>
          <div class="stat-label">服务器总数</div>
        </div>
        <div class="stat-trend positive">
          <q-icon name="trending_up" />
          <span>+{{ stats.totalTrend }}%</span>
        </div>
      </div>
      
      <div class="stat-card glass-card">
        <div class="stat-icon">
          <q-icon name="check_circle" size="md" color="positive" />
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.onlineServers }}</div>
          <div class="stat-label">在线服务器</div>
        </div>
        <div class="stat-trend" :class="stats.onlineTrend >= 0 ? 'positive' : 'negative'">
          <q-icon :name="stats.onlineTrend >= 0 ? 'trending_up' : 'trending_down'" />
          <span>{{ stats.onlineTrend >= 0 ? '+' : '' }}{{ stats.onlineTrend }}%</span>
        </div>
      </div>
      
      <div class="stat-card glass-card">
        <div class="stat-icon">
          <q-icon name="error" size="md" color="warning" />
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.warningServers }}</div>
          <div class="stat-label">告警服务器</div>
        </div>
        <div class="stat-trend" :class="stats.warningTrend >= 0 ? 'negative' : 'positive'">
          <q-icon :name="stats.warningTrend >= 0 ? 'trending_up' : 'trending_down'" />
          <span>{{ stats.warningTrend >= 0 ? '+' : '' }}{{ stats.warningTrend }}%</span>
        </div>
      </div>
      
      <div class="stat-card glass-card">
        <div class="stat-icon">
          <q-icon name="cancel" size="md" color="negative" />
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.offlineServers }}</div>
          <div class="stat-label">离线服务器</div>
        </div>
        <div class="stat-trend" :class="stats.offlineTrend >= 0 ? 'negative' : 'positive'">
          <q-icon :name="stats.offlineTrend >= 0 ? 'trending_up' : 'trending_down'" />
          <span>{{ stats.offlineTrend >= 0 ? '+' : '' }}{{ stats.offlineTrend }}%</span>
        </div>
      </div>
    </div>
    
    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 左侧区域 -->
      <div class="left-section">
        <!-- 服务器状态分布 -->
        <div class="card-container glass-card q-mb-md">
          <div class="card-header">
            <h3 class="cyber-title">服务器状态分布</h3>
          </div>
          <div class="card-body">
            <div class="chart-container" ref="statusChartRef"></div>
          </div>
        </div>
        
        <!-- 资源使用率 -->
        <div class="card-container glass-card">
          <div class="card-header">
            <h3 class="cyber-title">资源使用率</h3>
          </div>
          <div class="card-body">
              <div class="chart-container" ref="resourceChartRef"></div>
          </div>
        </div>
      </div>
      
      <!-- 右侧区域 -->
      <div class="right-section">
        <!-- 服务器地理分布 -->
        <div class="card-container glass-card q-mb-md">
          <div class="card-header">
            <h3 class="cyber-title">服务器地理分布</h3>
          </div>
          <div class="card-body">
            <div ref="geoChartRef" class="chart-container"></div>
          </div>
        </div>
        
        <!-- 最新告警 -->
        <div class="card-container glass-card">
          <div class="card-header">
            <h3 class="cyber-title">最新告警</h3>
            <q-btn flat color="secondary" label="查看全部" />
          </div>
          <div class="card-body">
            <div class="alert-list">
              <div class="empty-state" v-if="alerts.length === 0">
                <q-icon name="check_circle" size="48px" color="positive" />
                <p>暂无告警信息</p>
              </div>
              <div v-else>
                <div 
                  v-for="alert in alerts" 
                  :key="alert.id"
                  class="alert-item"
                  :class="`alert-${alert.level.toLowerCase()}`"
                >
                  <div class="alert-header">
                    <span class="alert-title">{{ alert.title }}</span>
                    <span class="alert-level">{{ alert.level }}</span>
                  </div>
                  <div class="alert-server">{{ alert.serverName }}</div>
                  <div class="alert-time">{{ formatTime(alert.createTime) }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import {
  getDashboardStats,
  getServerStatusDistribution,
  getResourceUsage,
  getServerGeoDistribution,
  getLatestAlerts
} from '@/api/modules/dashboard'
import type {
  DashboardStatsResponse,
  ServerStatusDistributionResponse,
  ResourceUsageResponse,
  ServerGeoDistributionResponse,
  AlertListResponse
} from '@/api/modules/dashboard'

// 统计数据
const stats = ref<DashboardStatsResponse>({
  totalServers: 0,
  onlineServers: 0,
  warningServers: 0,
  offlineServers: 0,
  totalTrend: 0,
  onlineTrend: 0,
  warningTrend: 0,
  offlineTrend: 0
})

// 告警数据
const alerts = ref<AlertListResponse['items']>([])

// 图表引用
const statusChartRef = ref<HTMLDivElement>()
const resourceChartRef = ref<HTMLDivElement>()
const geoChartRef = ref<HTMLDivElement>()

// 加载数据
const loadData = async () => {
  try {
    // 加载统计数据
    const statsResponse = await getDashboardStats()
    if (statsResponse.data.code === 200) {
      stats.value = statsResponse.data.data
    }
    
    // 加载告警数据
    const alertsResponse = await getLatestAlerts()
    if (alertsResponse.data.code === 200) {
      alerts.value = alertsResponse.data.data.items.map(alert => ({
        ...alert,
        time: formatTime(alert.time)
      }))
    }
    
    // 初始化图表
    initCharts()
  } catch (error) {
    console.error('加载驾驶舱数据失败:', error)
  }
}

// 格式化时间
const formatTime = (time: string) => {
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  
  if (diff < 60 * 1000) {
    return '刚刚'
  } else if (diff < 60 * 60 * 1000) {
    return `${Math.floor(diff / (60 * 1000))}分钟前`
  } else if (diff < 24 * 60 * 60 * 1000) {
    return `${Math.floor(diff / (60 * 60 * 1000))}小时前`
  } else {
    return date.toLocaleDateString()
  }
}

// 获取告警颜色
const getAlertColor = (level: string) => {
  switch (level) {
    case '严重':
      return 'negative'
    case '警告':
      return 'warning'
    case '信息':
      return 'info'
    default:
      return 'secondary'
  }
}

// 获取告警图标
const getAlertIcon = (level: string) => {
  switch (level) {
    case '严重':
      return 'error'
    case '警告':
      return 'warning'
    case '信息':
      return 'info'
    default:
      return 'notification_important'
  }
}

// 初始化图表
const initCharts = async () => {
  await nextTick()
  
  // 服务器状态分布饼图
  if (statusChartRef.value) {
    try {
      const statusResponse = await getServerStatusDistribution()
      if (statusResponse.data.code === 200) {
        const statusData = statusResponse.data.data.items
        
        const statusChart = echarts.init(statusChartRef.value)
        const statusOption = {
          tooltip: {
            trigger: 'item',
            backgroundColor: 'rgba(10, 14, 42, 0.8)',
            borderColor: '#00f3ff',
            textStyle: {
              color: '#fff'
            }
          },
          legend: {
            bottom: '5%',
            left: 'center',
            textStyle: {
              color: '#fff'
            }
          },
          series: [
            {
              name: '服务器状态',
              type: 'pie',
              radius: ['40%', '70%'],
              avoidLabelOverlap: false,
              itemStyle: {
                borderRadius: 10,
                borderColor: '#0a0e2a',
                borderWidth: 2
              },
              label: {
                show: false,
                position: 'center'
              },
              emphasis: {
                label: {
                  show: true,
                  fontSize: 20,
                  fontWeight: 'bold',
                  color: '#fff'
                }
              },
              labelLine: {
                show: false
              },
              data: statusData
            }
          ]
        }
        statusChart.setOption(statusOption)
        
        // 响应式调整
        window.addEventListener('resize', () => {
          statusChart.resize()
        })
      }
    } catch (error) {
      console.error('加载服务器状态分布数据失败:', error)
    }
  }
  
  // 资源使用率柱状图
  if (resourceChartRef.value) {
    try {
      const resourceResponse = await getResourceUsage()
      if (resourceResponse.data.code === 200) {
        const resourceData = resourceResponse.data.data.items
        
        const resourceChart = echarts.init(resourceChartRef.value)
        const resourceOption = {
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'shadow'
            },
            backgroundColor: 'rgba(10, 14, 42, 0.8)',
            borderColor: '#00f3ff',
            textStyle: {
              color: '#fff'
            }
          },
          grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true
          },
          xAxis: {
            type: 'category',
            data: resourceData.map(item => item.name),
            axisLine: {
              lineStyle: {
                color: '#3a3f5c'
              }
            },
            axisLabel: {
              color: '#8892b0'
            }
          },
          yAxis: {
            type: 'value',
            max: 100,
            axisLine: {
              lineStyle: {
                color: '#3a3f5c'
              }
            },
            axisLabel: {
              color: '#8892b0',
              formatter: '{value}%'
            },
            splitLine: {
              lineStyle: {
                color: '#3a3f5c'
              }
            }
          },
          series: [
            {
              name: '使用率',
              type: 'bar',
              barWidth: '60%',
              data: resourceData.map(item => (item.usage * 100).toFixed(1)),
              itemStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  { offset: 0, color: '#00f3ff' },
                  { offset: 1, color: '#0066ff' }
                ]),
                borderRadius: [5, 5, 0, 0]
              }
            }
          ]
        }
        resourceChart.setOption(resourceOption)
        
        // 响应式调整
        window.addEventListener('resize', () => {
          resourceChart.resize()
        })
      }
    } catch (error) {
      console.error('加载资源使用率数据失败:', error)
    }
  }
  
  // 服务器地理分布地图
  if (geoChartRef.value) {
    try {
      const geoResponse = await getServerGeoDistribution()
      if (geoResponse.data.code === 200) {
        const geoData = geoResponse.data.data.items
        
        const mapChart = echarts.init(geoChartRef.value)
        const mapOption = {
          tooltip: {
            trigger: 'item',
            backgroundColor: 'rgba(10, 14, 42, 0.8)',
            borderColor: '#00f3ff',
            textStyle: {
              color: '#fff'
            },
            formatter: function(params: any) {
              return `${params.name}: ${params.value[2]}台服务器`
            }
          },
          geo: {
            map: 'china',
            roam: true,
            zoom: 1.2,
            center: [104.114129, 37.550339],
            label: {
              emphasis: {
                show: false
              }
            },
            itemStyle: {
              normal: {
                areaColor: '#0a0e2a',
                borderColor: '#1e2139'
              },
              emphasis: {
                areaColor: '#1e2139'
              }
            }
          },
          series: [
            {
              name: '服务器数量',
              type: 'scatter',
              coordinateSystem: 'geo',
              data: geoData.map(item => [item.coordinate.lng, item.coordinate.lat, item.value]),
              symbolSize: function (val: any) {
                return val[2] * 2
              },
              itemStyle: {
                color: '#00f3ff',
                shadowBlur: 10,
                shadowColor: '#00f3ff'
              },
              emphasis: {
                itemStyle: {
                  color: '#0066ff'
                }
              }
            }
          ]
        }
        
        // 加载中国地图数据
        try {
          // 尝试多种方式加载中国地图数据
          let chinaMap = null;
          
          // 方法1: 尝试从china-geojson导入
          try {
            const chinaGeoJson = await import('china-geojson');
            chinaMap = chinaGeoJson.default || chinaGeoJson.China;
          } catch (e) {
            console.warn('无法从china-geojson加载地图:', e);
          }
          
          // 方法2: 尝试从echarts-china-provinces-js导入
          if (!chinaMap) {
            try {
              chinaMap = await import('echarts-china-provinces-js/china.json');
            } catch (e) {
              console.warn('无法从echarts-china-provinces-js加载地图:', e);
            }
          }
          
          // 方法3: 尝试从echarts-countries-js导入
          if (!chinaMap) {
            try {
              chinaMap = await import('echarts-countries-js/china.json');
            } catch (e) {
              console.warn('无法从echarts-countries-js加载地图:', e);
            }
          }
          
          // 方法4: 尝试从china-map导入
          if (!chinaMap) {
            try {
              const chinaMapModule = await import('china-map');
              chinaMap = chinaMapModule.default || chinaMapModule;
            } catch (e) {
              console.warn('无法从china-map加载地图:', e);
            }
          }
          
          // 方法5: 尝试从echarts内置导入
          if (!chinaMap) {
            try {
              chinaMap = await import('echarts/maps/json/china.json');
            } catch (e) {
              console.warn('无法从echarts内置加载地图:', e);
            }
          }
          
          if (chinaMap) {
            echarts.registerMap('china', chinaMap.default || chinaMap);
            mapChart.setOption(mapOption);
            
            // 响应式调整
            window.addEventListener('resize', () => {
              mapChart.resize();
            });
          } else {
            throw new Error('无法加载中国地图数据');
          }
        } catch (mapError) {
          console.error('加载中国地图数据失败:', mapError);
          
          // 如果地图加载失败，显示一个简单的散点图
          const fallbackOption = {
            tooltip: {
              trigger: 'item',
              backgroundColor: 'rgba(10, 14, 42, 0.8)',
              borderColor: '#00f3ff',
              textStyle: {
                color: '#fff'
              },
              formatter: function(params: any) {
                return `${params.name}: ${params.value}台服务器`
              }
            },
            xAxis: {
              type: 'value',
              min: 73,
              max: 122,
              axisLine: {
                lineStyle: {
                  color: '#3a3f5c'
                }
              },
              axisLabel: {
                color: '#8892b0'
              }
            },
            yAxis: {
              type: 'value',
              min: 18,
              max: 44,
              axisLine: {
                lineStyle: {
                  color: '#3a3f5c'
                }
              },
              axisLabel: {
                color: '#8892b0'
              }
            },
            series: [
              {
                name: '服务器数量',
                type: 'scatter',
                data: geoData.map(item => [item.coordinate.lng, item.coordinate.lat, item.value]),
                symbolSize: function (val: any) {
                  return val[2] * 3
                },
                itemStyle: {
                  color: '#00f3ff',
                  shadowBlur: 10,
                  shadowColor: '#00f3ff'
                }
              }
            ]
          }
          mapChart.setOption(fallbackOption)
          
          // 响应式调整
          window.addEventListener('resize', () => {
            mapChart.resize()
          })
        }
      }
    } catch (error) {
      console.error('加载服务器地理分布数据失败:', error)
    }
  }
}

// 页面挂载时加载数据
onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  padding: $spacing-lg;
  height: 100vh;
  overflow-y: auto;
}

.stats-row {
  display: flex;
  gap: $spacing-md;
  margin-bottom: $spacing-lg;
  
  @media (max-width: 1024px) {
    flex-wrap: wrap;
  }
}

.stat-card {
  flex: 1;
  min-width: 200px;
  padding: $spacing-md;
  display: flex;
  align-items: center;
  position: relative;
  overflow: hidden;
  
  &::after {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 1px;
    background: linear-gradient(90deg, transparent, rgba(0, 243, 255, 0.5), transparent);
    animation: scan 3s linear infinite;
  }
}

.stat-icon {
  margin-right: $spacing-md;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: $text-primary;
  margin-bottom: 4px;
}

.stat-label {
  font-size: $font-size-sm;
  color: $text-secondary;
}

.stat-trend {
  display: flex;
  align-items: center;
  font-size: $font-size-sm;
  
  &.positive {
    color: $positive;
  }
  
  &.negative {
    color: $negative;
  }
  
  .q-icon {
    margin-right: 4px;
  }
}

.main-content {
  display: flex;
  gap: $spacing-md;
  
  @media (max-width: 1024px) {
    flex-direction: column;
  }
}

.left-section,
.right-section {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.card-container {
  flex: 1;
  margin-bottom: $spacing-md;
  min-height: 300px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: $spacing-md;
}

.card-body {
  height: calc(100% - 40px);
}

.chart-container {
  width: 100%;
  height: 100%;
  min-height: 250px;
}

.alert-list {
  max-height: 400px;
  overflow-y: auto;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 24px;
  color: #666;
  
  p {
    margin-top: 12px;
    font-size: 14px;
  }
}

.alert-item {
  padding: 12px;
  border-radius: 6px;
  margin-bottom: 8px;
  border-left: 4px solid;
  
  &.alert-critical {
    background-color: rgba(239, 83, 80, 0.1);
    border-left-color: #ef5350;
  }
  
  &.alert-warning {
    background-color: rgba(255, 193, 7, 0.1);
    border-left-color: #ffc107;
  }
  
  &.alert-info {
    background-color: rgba(33, 150, 243, 0.1);
    border-left-color: #2196f3;
  }
  
  .alert-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 4px;
    
    .alert-title {
      font-weight: 500;
      color: #333;
    }
    
    .alert-level {
      font-size: 12px;
      padding: 2px 8px;
      border-radius: 10px;
      font-weight: 500;
      
      .alert-critical & {
        background-color: #ef5350;
        color: white;
      }
      
      .alert-warning & {
        background-color: #ffc107;
        color: #333;
      }
      
      .alert-info & {
        background-color: #2196f3;
        color: white;
      }
    }
  }
  
  .alert-server {
    font-size: 13px;
    color: #666;
    margin-bottom: 2px;
  }
  
  .alert-time {
    font-size: 12px;
    color: #999;
  }
}
</style>