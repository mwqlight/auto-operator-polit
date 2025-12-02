package com.opolis.service;

import com.opolis.dto.response.dashboard.DashboardStatsResponse;
import com.opolis.dto.response.dashboard.ServerStatusDistributionResponse;
import com.opolis.dto.response.dashboard.ResourceUsageResponse;
import com.opolis.dto.response.dashboard.ServerGeoDistributionResponse;
import com.opolis.dto.response.dashboard.AlertListResponse;

/**
 * 驾驶舱服务接口
 * 
 * @author Auto Operator Team
 */
public interface DashboardService {
    
    /**
     * 获取驾驶舱统计数据
     */
    DashboardStatsResponse getDashboardStats(String username);
    
    /**
     * 获取服务器状态分布
     */
    ServerStatusDistributionResponse getServerStatusDistribution(String username);
    
    /**
     * 获取资源使用率
     */
    ResourceUsageResponse getResourceUsage(String username);
    
    /**
     * 获取服务器地理分布
     */
    ServerGeoDistributionResponse getServerGeoDistribution(String username);
    
    /**
     * 获取最新告警列表
     */
    AlertListResponse getLatestAlerts(String username);
}