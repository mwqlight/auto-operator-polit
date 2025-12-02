package com.opolis.dto.response.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * 驾驶舱统计数据响应DTO
 * 
 * @author Auto Operator Team
 */
@Data
@Builder
@Schema(description = "驾驶舱统计数据响应")
public class DashboardStatsResponse {
    
    @Schema(description = "服务器总数")
    private Integer totalServers;
    
    @Schema(description = "在线服务器数")
    private Integer onlineServers;
    
    @Schema(description = "告警服务器数")
    private Integer warningServers;
    
    @Schema(description = "离线服务器数")
    private Integer offlineServers;
    
    @Schema(description = "总服务器数趋势百分比")
    private Double totalTrend;
    
    @Schema(description = "在线服务器数趋势百分比")
    private Double onlineTrend;
    
    @Schema(description = "告警服务器数趋势百分比")
    private Double warningTrend;
    
    @Schema(description = "离线服务器数趋势百分比")
    private Double offlineTrend;
    
    // 手动添加 builder 方法，解决 Lombok 注解处理器问题
    public static DashboardStatsResponseBuilder builder() {
        return new DashboardStatsResponseBuilder();
    }
    
    public static class DashboardStatsResponseBuilder {
        private Integer totalServers;
        private Integer onlineServers;
        private Integer warningServers;
        private Integer offlineServers;
        private Double totalTrend;
        private Double onlineTrend;
        private Double warningTrend;
        private Double offlineTrend;
        
        public DashboardStatsResponseBuilder totalServers(Integer totalServers) {
            this.totalServers = totalServers;
            return this;
        }
        
        public DashboardStatsResponseBuilder onlineServers(Integer onlineServers) {
            this.onlineServers = onlineServers;
            return this;
        }
        
        public DashboardStatsResponseBuilder warningServers(Integer warningServers) {
            this.warningServers = warningServers;
            return this;
        }
        
        public DashboardStatsResponseBuilder offlineServers(Integer offlineServers) {
            this.offlineServers = offlineServers;
            return this;
        }
        
        public DashboardStatsResponseBuilder totalTrend(Double totalTrend) {
            this.totalTrend = totalTrend;
            return this;
        }
        
        public DashboardStatsResponseBuilder onlineTrend(Double onlineTrend) {
            this.onlineTrend = onlineTrend;
            return this;
        }
        
        public DashboardStatsResponseBuilder warningTrend(Double warningTrend) {
            this.warningTrend = warningTrend;
            return this;
        }
        
        public DashboardStatsResponseBuilder offlineTrend(Double offlineTrend) {
            this.offlineTrend = offlineTrend;
            return this;
        }
        
        public DashboardStatsResponse build() {
            DashboardStatsResponse response = new DashboardStatsResponse();
            response.totalServers = this.totalServers;
            response.onlineServers = this.onlineServers;
            response.warningServers = this.warningServers;
            response.offlineServers = this.offlineServers;
            response.totalTrend = this.totalTrend;
            response.onlineTrend = this.onlineTrend;
            response.warningTrend = this.warningTrend;
            response.offlineTrend = this.offlineTrend;
            return response;
        }
    }
}