package com.opolis.dto.response.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 告警列表响应DTO
 * 
 * @author Auto Operator Team
 */
@Data
@Builder
@Schema(description = "告警列表响应")
public class AlertListResponse {
    
    @Schema(description = "告警列表")
    private List<AlertItem> alerts;
    
    // 手动添加 builder 方法，解决 Lombok 注解处理器问题
    public static AlertListResponseBuilder builder() {
        return new AlertListResponseBuilder();
    }
    
    public static class AlertListResponseBuilder {
        private List<AlertItem> alerts;
        
        public AlertListResponseBuilder alerts(List<AlertItem> alerts) {
            this.alerts = alerts;
            return this;
        }
        
        public AlertListResponse build() {
            AlertListResponse response = new AlertListResponse();
            response.alerts = this.alerts;
            return response;
        }
    }
    
    @Data
    @Builder
    @Schema(description = "告警项")
    public static class AlertItem {
        
        @Schema(description = "告警ID")
        private Long id;
        
        @Schema(description = "告警标题")
        private String title;
        
        @Schema(description = "服务器名称")
        private String server;
        
        @Schema(description = "告警级别")
        private String level;
        
        @Schema(description = "告警时间")
        private LocalDateTime time;
        
        @Schema(description = "告警描述")
        private String description;
        
        // 手动添加 builder 方法，解决 Lombok 注解处理器问题
        public static AlertItemBuilder builder() {
            return new AlertItemBuilder();
        }
        
        public static class AlertItemBuilder {
            private Long id;
            private String title;
            private String server;
            private String level;
            private LocalDateTime time;
            private String description;
            
            public AlertItemBuilder id(Long id) {
                this.id = id;
                return this;
            }
            
            public AlertItemBuilder title(String title) {
                this.title = title;
                return this;
            }
            
            public AlertItemBuilder server(String server) {
                this.server = server;
                return this;
            }
            
            public AlertItemBuilder level(String level) {
                this.level = level;
                return this;
            }
            
            public AlertItemBuilder time(LocalDateTime time) {
                this.time = time;
                return this;
            }
            
            public AlertItemBuilder description(String description) {
                this.description = description;
                return this;
            }
            
            public AlertItem build() {
                AlertItem item = new AlertItem();
                item.id = this.id;
                item.title = this.title;
                item.server = this.server;
                item.level = this.level;
                item.time = this.time;
                item.description = this.description;
                return item;
            }
        }
    }
}