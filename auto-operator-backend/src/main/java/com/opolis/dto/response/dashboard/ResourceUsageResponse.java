package com.opolis.dto.response.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 资源使用率响应DTO
 * 
 * @author Auto Operator Team
 */
@Data
@Builder
@Schema(description = "资源使用率响应")
public class ResourceUsageResponse {
    
    @Schema(description = "资源使用率数据")
    private List<ResourceItem> resourceItems;
    
    // 手动添加 builder 方法，解决 Lombok 注解处理器问题
    public static ResourceUsageResponseBuilder builder() {
        return new ResourceUsageResponseBuilder();
    }
    
    public static class ResourceUsageResponseBuilder {
        private List<ResourceItem> resourceItems;
        
        public ResourceUsageResponseBuilder resourceItems(List<ResourceItem> resourceItems) {
            this.resourceItems = resourceItems;
            return this;
        }
        
        public ResourceUsageResponse build() {
            ResourceUsageResponse response = new ResourceUsageResponse();
            response.resourceItems = this.resourceItems;
            return response;
        }
    }
    
    @Data
    @Builder
    @Schema(description = "资源项")
    public static class ResourceItem {
        
        @Schema(description = "资源名称")
        private String name;
        
        @Schema(description = "使用率百分比")
        private Double usage;
        
        // 手动添加 builder 方法，解决 Lombok 注解处理器问题
        public static ResourceItemBuilder builder() {
            return new ResourceItemBuilder();
        }
        
        public static class ResourceItemBuilder {
            private String name;
            private Double usage;
            
            public ResourceItemBuilder name(String name) {
                this.name = name;
                return this;
            }
            
            public ResourceItemBuilder usage(Double usage) {
                this.usage = usage;
                return this;
            }
            
            public ResourceItem build() {
                ResourceItem item = new ResourceItem();
                item.name = this.name;
                item.usage = this.usage;
                return item;
            }
        }
    }
}