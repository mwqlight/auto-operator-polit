package com.opolis.service.impl;

import com.opolis.dto.response.dashboard.*;
import com.opolis.dto.response.dashboard.GeoCoordinate;
import com.opolis.entity.Alert;
import com.opolis.entity.Server;
import com.opolis.repository.AlertRepository;
import com.opolis.repository.ServerRepository;
import com.opolis.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 驾驶舱服务实现类
 * 
 * @author Auto Operator Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {
    
    private static final Logger log = LoggerFactory.getLogger(DashboardServiceImpl.class);
    
    private final ServerRepository serverRepository;
    private final AlertRepository alertRepository;
    
    @Override
    public DashboardStatsResponse getDashboardStats(String username) {
        log.debug("获取驾驶舱统计数据，用户: {}", username);
        
        // 获取服务器统计数据
        Long totalServers = serverRepository.getTotalServerCount();
        Long onlineServers = serverRepository.getOnlineServerCount();
        Long warningServers = serverRepository.getWarningServerCount();
        Long offlineServers = serverRepository.getOfflineServerCount();
        
        // 构建响应
        return DashboardStatsResponse.builder()
                .totalServers(totalServers != null ? totalServers.intValue() : 0)
                .onlineServers(onlineServers != null ? onlineServers.intValue() : 0)
                .warningServers(warningServers != null ? warningServers.intValue() : 0)
                .offlineServers(offlineServers != null ? offlineServers.intValue() : 0)
                // 模拟趋势数据，实际项目中应该从历史数据计算
                .totalTrend(5.2)
                .onlineTrend(3.8)
                .warningTrend(-12.5)
                .offlineTrend(-8.3)
                .build();
    }
    
    @Override
    public ServerStatusDistributionResponse getServerStatusDistribution(String username) {
        log.debug("获取服务器状态分布，用户: {}", username);
        
        // 获取状态分布数据
        List<Object[]> statusCounts = serverRepository.countByStatusGroupBy();
        
        // 转换为响应格式
        List<ServerStatusDistributionResponse.StatusItem> statusItems = new ArrayList<>();
        
        // 添加默认状态
        Map<String, String> statusColors = Map.of(
                "ONLINE", "#21ba45",
                "OFFLINE", "#c10015",
                "WARNING", "#f2c037",
                "MAINTENANCE", "#6c757d"
        );
        
        Map<String, String> statusNames = Map.of(
                "ONLINE", "在线",
                "OFFLINE", "离线",
                "WARNING", "告警",
                "MAINTENANCE", "维护中"
        );
        
        // 确保所有状态都有数据
        for (Server.ServerStatus status : Server.ServerStatus.values()) {
            String statusStr = status.name();
            long count = statusCounts.stream()
                    .filter(item -> item[0].equals(statusStr))
                    .mapToLong(item -> (Long) item[1])
                    .findFirst()
                    .orElse(0L);
            
            statusItems.add(ServerStatusDistributionResponse.StatusItem.builder()
                    .name(statusNames.getOrDefault(statusStr, statusStr))
                    .value((int) count)
                    .color(statusColors.getOrDefault(statusStr, "#888888"))
                    .build());
        }
        
        return ServerStatusDistributionResponse.builder()
                .statusItems(statusItems)
                .build();
    }
    
    @Override
    public ResourceUsageResponse getResourceUsage(String username) {
        log.debug("获取资源使用率，用户: {}", username);
        
        // 获取资源使用率数据
        Double avgCpuUsage = serverRepository.getAverageCpuUsage();
        Double avgMemoryUsage = serverRepository.getAverageMemoryUsage();
        Double avgStorageUsage = serverRepository.getAverageStorageUsage();
        Double avgNetworkUsage = serverRepository.getAverageNetworkUsage();
        
        // 构建响应
        List<ResourceUsageResponse.ResourceItem> resourceItems = List.of(
                ResourceUsageResponse.ResourceItem.builder()
                        .name("CPU")
                        .usage(avgCpuUsage != null ? avgCpuUsage : 0.0)
                        .build(),
                ResourceUsageResponse.ResourceItem.builder()
                        .name("内存")
                        .usage(avgMemoryUsage != null ? avgMemoryUsage : 0.0)
                        .build(),
                ResourceUsageResponse.ResourceItem.builder()
                        .name("磁盘")
                        .usage(avgStorageUsage != null ? avgStorageUsage : 0.0)
                        .build(),
                ResourceUsageResponse.ResourceItem.builder()
                        .name("网络")
                        .usage(avgNetworkUsage != null ? avgNetworkUsage : 0.0)
                        .build()
        );
        
        return ResourceUsageResponse.builder()
                .resourceItems(resourceItems)
                .build();
    }
    
    @Override
    public ServerGeoDistributionResponse getServerGeoDistribution(String username) {
        log.debug("获取服务器地理分布，用户: {}", username);
        
        // 获取位置分布数据
        List<Object[]> locationCounts = serverRepository.countByLocationGroupBy();
        
        // 预定义城市坐标
        Map<String, GeoCoordinate> cityCoordinates = Map.of(
                "北京", new GeoCoordinate(39.9042, 116.4074),
                "上海", new GeoCoordinate(31.2304, 121.4737),
                "广州", new GeoCoordinate(23.1291, 113.2644),
                "深圳", new GeoCoordinate(22.5431, 114.0579),
                "成都", new GeoCoordinate(30.5728, 104.0668),
                "杭州", new GeoCoordinate(30.2741, 120.1551),
                "武汉", new GeoCoordinate(30.5928, 114.3055),
                "西安", new GeoCoordinate(34.3416, 108.9398),
                "南京", new GeoCoordinate(32.0603, 118.7969),
                "重庆", new GeoCoordinate(29.5630, 106.5516)
        );
        
        // 转换为响应格式
        List<ServerGeoDistributionResponse.GeoItem> geoItems = locationCounts.stream()
                .map(item -> {
                    String location = (String) item[0];
                    Long count = (Long) item[1];
                    
                    GeoCoordinate coordinate = 
                            cityCoordinates.getOrDefault(location, new GeoCoordinate(0.0, 0.0));
                    
                    return ServerGeoDistributionResponse.GeoItem.builder()
                            .name(location)
                            .value(count.intValue())
                            .longitude(coordinate.getLongitude())
                            .latitude(coordinate.getLatitude())
                            .build();
                })
                .collect(Collectors.toList());
        
        return ServerGeoDistributionResponse.builder()
                .geoItems(geoItems)
                .build();
    }
    
    @Override
    public AlertListResponse getLatestAlerts(String username) {
        log.debug("获取最新告警列表，用户: {}", username);
        
        // 获取最新的10条未解决告警
        List<Alert> alerts = alertRepository.findTopUnresolvedAlerts(10);
        
        // 转换为响应格式
        List<AlertListResponse.AlertItem> alertItems = alerts.stream()
                .map(alert -> AlertListResponse.AlertItem.builder()
                        .id(alert.getId())
                        .title(alert.getTitle())
                        .server(alert.getServerName() != null ? alert.getServerName() : "未知服务器")
                        .level(alertLevelToString(alert.getLevel()))
                        .time(alert.getCreatedAt())
                        .description(alert.getDescription())
                        .build())
                .collect(Collectors.toList());
        
        return AlertListResponse.builder()
                .alerts(alertItems)
                .build();
    }
    
    /**
     * 将告警级别枚举转换为字符串
     */
    private String alertLevelToString(Alert.AlertLevel level) {
        if (level == null) {
            return "未知";
        }
        
        switch (level) {
            case CRITICAL:
                return "严重";
            case WARNING:
                return "警告";
            case INFO:
                return "信息";
            default:
                return "未知";
        }
    }
}