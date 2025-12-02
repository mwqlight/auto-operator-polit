package com.opolis.dto.response.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 服务器地理分布响应DTO
 * 
 * @author Auto Operator Team
 */
@Data
@Builder
@Schema(description = "服务器地理分布响应")
public class ServerGeoDistributionResponse {
    
    @Schema(description = "地理分布数据")
    private List<GeoItem> geoItems;
    
    // 手动添加 builder 方法，解决 Lombok 注解处理器问题
    public static ServerGeoDistributionResponseBuilder builder() {
        return new ServerGeoDistributionResponseBuilder();
    }
    
    public static class ServerGeoDistributionResponseBuilder {
        private List<GeoItem> geoItems;
        
        public ServerGeoDistributionResponseBuilder geoItems(List<GeoItem> geoItems) {
            this.geoItems = geoItems;
            return this;
        }
        
        public ServerGeoDistributionResponse build() {
            ServerGeoDistributionResponse response = new ServerGeoDistributionResponse();
            response.geoItems = this.geoItems;
            return response;
        }
    }
    
    @Data
    @Builder
    @Schema(description = "地理项")
    public static class GeoItem {
        
        @Schema(description = "地区名称")
        private String name;
        
        @Schema(description = "服务器数量")
        private Integer value;
        
        @Schema(description = "经度")
        private Double longitude;
        
        @Schema(description = "纬度")
        private Double latitude;
        
        // 手动添加 builder 方法，解决 Lombok 注解处理器问题
        public static GeoItemBuilder builder() {
            return new GeoItemBuilder();
        }
        
        public static class GeoItemBuilder {
            private String name;
            private Integer value;
            private Double longitude;
            private Double latitude;
            
            public GeoItemBuilder name(String name) {
                this.name = name;
                return this;
            }
            
            public GeoItemBuilder value(Integer value) {
                this.value = value;
                return this;
            }
            
            public GeoItemBuilder longitude(Double longitude) {
                this.longitude = longitude;
                return this;
            }
            
            public GeoItemBuilder latitude(Double latitude) {
                this.latitude = latitude;
                return this;
            }
            
            public GeoItem build() {
                GeoItem item = new GeoItem();
                item.name = this.name;
                item.value = this.value;
                item.longitude = this.longitude;
                item.latitude = this.latitude;
                return item;
            }
        }
    }
}