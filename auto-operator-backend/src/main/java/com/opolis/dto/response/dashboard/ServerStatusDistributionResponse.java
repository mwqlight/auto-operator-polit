package com.opolis.dto.response.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 服务器状态分布响应DTO
 * 
 * @author Auto Operator Team
 */
@Data
@Builder
@Schema(description = "服务器状态分布响应")
public class ServerStatusDistributionResponse {
    
    @Schema(description = "状态分布数据")
    private List<StatusItem> statusItems;
    
    // 手动添加 builder 方法，解决 Lombok 注解处理器问题
    public static ServerStatusDistributionResponseBuilder builder() {
        return new ServerStatusDistributionResponseBuilder();
    }
    
    public static class ServerStatusDistributionResponseBuilder {
        private List<StatusItem> statusItems;
        
        public ServerStatusDistributionResponseBuilder statusItems(List<StatusItem> statusItems) {
            this.statusItems = statusItems;
            return this;
        }
        
        public ServerStatusDistributionResponse build() {
            ServerStatusDistributionResponse response = new ServerStatusDistributionResponse();
            response.statusItems = this.statusItems;
            return response;
        }
    }
    
    @Data
    @Builder
    @Schema(description = "状态项")
    public static class StatusItem {
        
        @Schema(description = "状态名称")
        private String name;
        
        @Schema(description = "服务器数量")
        private Integer value;
        
        @Schema(description = "颜色")
        private String color;
        
        // 手动添加 builder 方法，解决 Lombok 注解处理器问题
        public static StatusItemBuilder builder() {
            return new StatusItemBuilder();
        }
        
        public static class StatusItemBuilder {
            private String name;
            private Integer value;
            private String color;
            
            public StatusItemBuilder name(String name) {
                this.name = name;
                return this;
            }
            
            public StatusItemBuilder value(Integer value) {
                this.value = value;
                return this;
            }
            
            public StatusItemBuilder color(String color) {
                this.color = color;
                return this;
            }
            
            public StatusItem build() {
                StatusItem item = new StatusItem();
                item.name = this.name;
                item.value = this.value;
                item.color = this.color;
                return item;
            }
        }
    }
}