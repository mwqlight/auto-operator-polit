package com.opolis.dto.response;

import com.opolis.entity.StorageDevice;
import lombok.Data;

import java.util.List;

/**
 * 存储设备列表响应DTO
 */
@Data
public class StorageDeviceListResponse {

    /**
     * 存储设备列表
     */
    private List<StorageDeviceResponse> items;

    /**
     * 总数
     */
    private Long total;

    /**
     * 当前页
     */
    private Integer current;

    /**
     * 每页大小
     */
    private Integer size;

    /**
     * 总页数
     */
    private Integer pages;

    /**
     * 是否有下一页
     */
    private Boolean hasNext;

    /**
     * 是否有上一页
     */
    private Boolean hasPrevious;

    /**
     * 是否为第一页
     */
    private Boolean isFirst;

    /**
     * 是否为最后一页
     */
    private Boolean isLast;

    /**
     * 统计信息
     */
    private Statistics statistics;

    /**
     * 统计信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Statistics {
        @Schema(description = "总数量")
        private Long totalCount;
        
        @Schema(description = "按类型统计")
        private List<TypeStatistics> typeStatistics;
        
        @Schema(description = "按状态统计")
        private List<StatusStatistics> statusStatistics;
        
        @Schema(description = "总容量")
        private Long totalCapacity;
        
        @Schema(description = "已使用容量")
        private Long usedCapacity;
        
        @Schema(description = "可用容量")
        private Long availableCapacity;
    }

    /**
     * 类型统计
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TypeStatistics {
        @Schema(description = "设备类型")
        private StorageDevice.StorageDeviceType type;
        
        @Schema(description = "数量")
        private Long count;
    }

    /**
     * 状态统计
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusStatistics {
        @Schema(description = "设备状态")
        private StorageDevice.StorageDeviceStatus status;
        
        @Schema(description = "数量")
        private Long count;
    }

    /**
     * 存储设备统计信息
     */
    @Data
    public static class StorageDeviceStatistics {
        /**
         * 总设备数
         */
        private Long totalDevices;

        /**
         * 在线设备数
         */
        private Long onlineDevices;

        /**
         * 离线设备数
         */
        private Long offlineDevices;

        /**
         * 故障设备数
         */
        private Long failedDevices;

        /**
         * 已分配设备数
         */
        private Long allocatedDevices;

        /**
         * 未分配设备数
         */
        private Long unallocatedDevices;

        /**
         * 系统设备数
         */
        private Long systemDevices;

        /**
         * 非系统设备数
         */
        private Long nonSystemDevices;

        /**
         * SSD设备数
         */
        private Long ssdDevices;

        /**
         * HDD设备数
         */
        private Long hddDevices;

        /**
         * NVMe设备数
         */
        private Long nvmeDevices;

        /**
         * 总容量(GB)
         */
        private Long totalCapacity;

        /**
         * 已使用容量(GB)
         */
        private Long usedCapacity;

        /**
         * 可用容量(GB)
         */
        private Long availableCapacity;

        /**
         * 平均使用率(%)
         */
        private Double averageUsagePercentage;
    }
}