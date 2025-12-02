package com.opolis.controller;

import com.opolis.dto.response.ApiResponse;
import com.opolis.dto.response.dashboard.DashboardStatsResponse;
import com.opolis.dto.response.dashboard.ServerStatusDistributionResponse;
import com.opolis.dto.response.dashboard.ResourceUsageResponse;
import com.opolis.dto.response.dashboard.ServerGeoDistributionResponse;
import com.opolis.dto.response.dashboard.AlertListResponse;
import com.opolis.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 驾驶舱控制器
 * 
 * @author Auto Operator Team
 */
@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "驾驶舱管理", description = "驾驶舱相关接口")
public class DashboardController {
    
    private final DashboardService dashboardService;
    
    /**
     * 获取驾驶舱统计数据
     */
    @GetMapping("/stats")
    @PreAuthorize("hasPermission('dashboard:view')")
    @Operation(summary = "获取驾驶舱统计数据", description = "获取服务器总数、在线数、告警数、离线数等统计信息")
    public ApiResponse<DashboardStatsResponse> getDashboardStats(
            @AuthenticationPrincipal UserDetails userDetails) {
        DashboardStatsResponse response = dashboardService.getDashboardStats(userDetails.getUsername());
        return ApiResponse.success(response);
    }
    
    /**
     * 获取服务器状态分布
     */
    @GetMapping("/server-status-distribution")
    @PreAuthorize("hasPermission('dashboard:view')")
    @Operation(summary = "获取服务器状态分布", description = "获取服务器状态分布数据，用于饼图展示")
    public ApiResponse<ServerStatusDistributionResponse> getServerStatusDistribution(
            @AuthenticationPrincipal UserDetails userDetails) {
        ServerStatusDistributionResponse response = dashboardService.getServerStatusDistribution(userDetails.getUsername());
        return ApiResponse.success(response);
    }
    
    /**
     * 获取资源使用率
     */
    @GetMapping("/resource-usage")
    @PreAuthorize("hasPermission('dashboard:view')")
    @Operation(summary = "获取资源使用率", description = "获取CPU、内存、磁盘、网络等资源使用率，用于柱状图展示")
    public ApiResponse<ResourceUsageResponse> getResourceUsage(
            @AuthenticationPrincipal UserDetails userDetails) {
        ResourceUsageResponse response = dashboardService.getResourceUsage(userDetails.getUsername());
        return ApiResponse.success(response);
    }
    
    /**
     * 获取服务器地理分布
     */
    @GetMapping("/server-geo-distribution")
    @PreAuthorize("hasPermission('dashboard:view')")
    @Operation(summary = "获取服务器地理分布", description = "获取服务器地理分布数据，用于地图展示")
    public ApiResponse<ServerGeoDistributionResponse> getServerGeoDistribution(
            @AuthenticationPrincipal UserDetails userDetails) {
        ServerGeoDistributionResponse response = dashboardService.getServerGeoDistribution(userDetails.getUsername());
        return ApiResponse.success(response);
    }
    
    /**
     * 获取最新告警列表
     */
    @GetMapping("/alerts")
    @PreAuthorize("hasPermission('dashboard:view')")
    @Operation(summary = "获取最新告警列表", description = "获取最新告警列表，用于驾驶舱展示")
    public ApiResponse<AlertListResponse> getLatestAlerts(
            @AuthenticationPrincipal UserDetails userDetails) {
        AlertListResponse response = dashboardService.getLatestAlerts(userDetails.getUsername());
        return ApiResponse.success(response);
    }
}