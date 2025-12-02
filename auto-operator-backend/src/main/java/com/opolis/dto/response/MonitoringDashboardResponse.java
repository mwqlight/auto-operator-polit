package com.opolis.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 监控仪表板响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "监控仪表板响应")
public class MonitoringDashboardResponse {

    @Schema(description = "仪表板ID", example = "1")
    private Long id;

    @Schema(description = "仪表板名称", example = "系统监控仪表板")
    private String name;

    @Schema(description = "仪表板描述", example = "展示系统整体监控指标")
    private String description;

    @Schema(description = "仪表板类型", example = "SYSTEM")
    private String type;

    @Schema(description = "是否公开", example = "true")
    private Boolean isPublic;

    @Schema(description = "仪表板配置", example = "{\"layout\": \"grid\", \"panels\": []}")
    private Map<String, Object> config;

    @Schema(description = "过滤条件", example = "{\"serverIds\": [1, 2, 3], \"timeRange\": \"1h\"}")
    private Map<String, Object> filters;

    @Schema(description = "标签列表", example = "[\"系统\", \"监控\"]")
    private List<String> tags;

    @Schema(description = "刷新间隔(秒)", example = "60")
    private Integer refreshInterval;

    @Schema(description = "创建者", example = "admin")
    private String creator;

    @Schema(description = "查看次数", example = "100")
    private Integer viewCount;

    @Schema(description = "是否收藏", example = "true")
    private Boolean isFavorite;

    @Schema(description = "创建时间", example = "2023-01-01T12:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间", example = "2023-01-01T12:00:00")
    private LocalDateTime updatedAt;
    
    // 手动添加 builder 方法，以防 Lombok 注解不生效
    public static MonitoringDashboardResponseBuilder builder() {
        return new MonitoringDashboardResponseBuilder();
    }
    
    public static class MonitoringDashboardResponseBuilder {
        private Long id;
        private String name;
        private String description;
        private String type;
        private Boolean isPublic;
        private Map<String, Object> config;
        private Map<String, Object> filters;
        private List<String> tags;
        private Integer refreshInterval;
        private String creator;
        private Integer viewCount;
        private Boolean isFavorite;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        
        public MonitoringDashboardResponseBuilder id(Long id) {
            this.id = id;
            return this;
        }
        
        public MonitoringDashboardResponseBuilder name(String name) {
            this.name = name;
            return this;
        }
        
        public MonitoringDashboardResponseBuilder description(String description) {
            this.description = description;
            return this;
        }
        
        public MonitoringDashboardResponseBuilder type(String type) {
            this.type = type;
            return this;
        }
        
        public MonitoringDashboardResponseBuilder isPublic(Boolean isPublic) {
            this.isPublic = isPublic;
            return this;
        }
        
        public MonitoringDashboardResponseBuilder config(Map<String, Object> config) {
            this.config = config;
            return this;
        }
        
        public MonitoringDashboardResponseBuilder filters(Map<String, Object> filters) {
            this.filters = filters;
            return this;
        }
        
        public MonitoringDashboardResponseBuilder tags(List<String> tags) {
            this.tags = tags;
            return this;
        }
        
        public MonitoringDashboardResponseBuilder refreshInterval(Integer refreshInterval) {
            this.refreshInterval = refreshInterval;
            return this;
        }
        
        public MonitoringDashboardResponseBuilder creator(String creator) {
            this.creator = creator;
            return this;
        }
        
        public MonitoringDashboardResponseBuilder viewCount(Integer viewCount) {
            this.viewCount = viewCount;
            return this;
        }
        
        public MonitoringDashboardResponseBuilder isFavorite(Boolean isFavorite) {
            this.isFavorite = isFavorite;
            return this;
        }
        
        public MonitoringDashboardResponseBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }
        
        public MonitoringDashboardResponseBuilder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }
        
        public MonitoringDashboardResponse build() {
            MonitoringDashboardResponse response = new MonitoringDashboardResponse();
            response.id = this.id;
            response.name = this.name;
            response.description = this.description;
            response.type = this.type;
            response.isPublic = this.isPublic;
            response.config = this.config;
            response.filters = this.filters;
            response.tags = this.tags;
            response.refreshInterval = this.refreshInterval;
            response.creator = this.creator;
            response.viewCount = this.viewCount;
            response.isFavorite = this.isFavorite;
            response.createdAt = this.createdAt;
            response.updatedAt = this.updatedAt;
            return response;
        }
    }
}