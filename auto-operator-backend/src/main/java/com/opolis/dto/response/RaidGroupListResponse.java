package com.opolis.dto.response;

import lombok.Data;

import java.util.List;

/**
 * RAID组列表响应DTO
 */
@Data
public class RaidGroupListResponse {

    /**
     * RAID组列表
     */
    private List<RaidGroupResponse> items;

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
    private RaidGroupStatistics statistics;
    
    /**
     * 统计信息
     */
    private Statistics statistics2;
    
    // 添加构造函数以匹配RaidGroupServiceImpl中的使用
    public RaidGroupListResponse() {
    }
    
    public RaidGroupListResponse(List<RaidGroupResponse> items, Long total, Integer pages, 
                                 Integer current, Integer size, RaidGroupStatistics statistics) {
        this.items = items;
        this.total = total;
        this.pages = pages;
        this.current = current;
        this.size = size;
        this.statistics = statistics;
    }
    
    /**
     * 统计信息类
     */
    @Data
    public static class Statistics {
        /**
         * 总数
         */
        private Long totalCount;
        
        /**
         * 状态统计
         */
        private List<StatusStatistics> statusStatistics;
        
        /**
         * 级别统计
         */
        private List<LevelStatistics> levelStatistics;
        
        /**
         * 总容量
         */
        private Long totalCapacity;
        
        /**
         * 已使用容量
         */
        private Long usedCapacity;
        
        /**
         * 可用容量
         */
        private Long availableCapacity;
        
        /**
         * 平均读取速度
         */
        private Double avgReadSpeed;
        
        /**
         * 平均写入速度
         */
        private Double avgWriteSpeed;
        
        /**
         * 平均IOPS
         */
        private Double avgIops;
    }
    
    /**
     * 状态统计类
     */
    @Data
    public static class StatusStatistics {
        /**
         * 状态
         */
        private RaidGroupStatus status;
        
        /**
         * 数量
         */
        private Long count;
    }
    
    /**
     * 级别统计类
     */
    @Data
    public static class LevelStatistics {
        /**
         * 级别
         */
        private RaidLevel level;
        
        /**
         * 数量
         */
        private Long count;
    }

    /**
     * RAID组统计信息
     */
    @Data
    public static class RaidGroupStatistics {
        /**
         * 总RAID组数
         */
        private Long totalRaidGroups;

        /**
         * 在线RAID组数
         */
        private Long onlineRaidGroups;

        /**
         * 离线RAID组数
         */
        private Long offlineRaidGroups;

        /**
         * 降级RAID组数
         */
        private Long degradedRaidGroups;

        /**
         * 重建中RAID组数
         */
        private Long rebuildingRaidGroups;

        /**
         * 故障RAID组数
         */
        private Long failedRaidGroups;

        /**
         * 系统RAID组数
         */
        private Long systemRaidGroups;

        /**
         * 非系统RAID组数
         */
        private Long nonSystemRaidGroups;

        /**
         * 支持热备的RAID组数
         */
        private Long hotSpareSupportedRaidGroups;

        /**
         * RAID0组数
         */
        private Long raid0Groups;

        /**
         * RAID1组数
         */
        private Long raid1Groups;

        /**
         * RAID5组数
         */
        private Long raid5Groups;

        /**
         * RAID6组数
         */
        private Long raid6Groups;

        /**
         * RAID10组数
         */
        private Long raid10Groups;

        /**
         * RAID50组数
         */
        private Long raid50Groups;

        /**
         * RAID60组数
         */
        private Long raid60Groups;

        /**
         * JBOD组数
         */
        private Long jbodGroups;

        /**
         * 线性组数
         */
        private Long linearGroups;

        /**
         * 其他RAID组数
         */
        private Long otherRaidGroups;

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

        /**
         * 总读取性能(IOPS)
         */
        private Long totalReadIops;

        /**
         * 总写入性能(IOPS)
         */
        private Long totalWriteIops;

        /**
         * 平均读取延迟(ms)
         */
        private Double averageReadLatency;

        /**
         * 平均写入延迟(ms)
         */
        private Double averageWriteLatency;
        
        // 手动添加setter方法，以防Lombok注解不生效
        public void setTotalRaidGroups(Long totalRaidGroups) {
            this.totalRaidGroups = totalRaidGroups;
        }
        
        public void setOnlineRaidGroups(Long onlineRaidGroups) {
            this.onlineRaidGroups = onlineRaidGroups;
        }
        
        public void setOfflineRaidGroups(Long offlineRaidGroups) {
            this.offlineRaidGroups = offlineRaidGroups;
        }
        
        public void setDegradedRaidGroups(Long degradedRaidGroups) {
            this.degradedRaidGroups = degradedRaidGroups;
        }
        
        public void setRebuildingRaidGroups(Long rebuildingRaidGroups) {
            this.rebuildingRaidGroups = rebuildingRaidGroups;
        }
        
        public void setFailedRaidGroups(Long failedRaidGroups) {
            this.failedRaidGroups = failedRaidGroups;
        }
        
        public void setSystemRaidGroups(Long systemRaidGroups) {
            this.systemRaidGroups = systemRaidGroups;
        }
        
        public void setNonSystemRaidGroups(Long nonSystemRaidGroups) {
            this.nonSystemRaidGroups = nonSystemRaidGroups;
        }
        
        public void setHotSpareSupportedRaidGroups(Long hotSpareSupportedRaidGroups) {
            this.hotSpareSupportedRaidGroups = hotSpareSupportedRaidGroups;
        }
        
        public void setRaid0Groups(Long raid0Groups) {
            this.raid0Groups = raid0Groups;
        }
        
        public void setRaid1Groups(Long raid1Groups) {
            this.raid1Groups = raid1Groups;
        }
        
        public void setRaid5Groups(Long raid5Groups) {
            this.raid5Groups = raid5Groups;
        }
        
        public void setRaid6Groups(Long raid6Groups) {
            this.raid6Groups = raid6Groups;
        }
        
        public void setRaid10Groups(Long raid10Groups) {
            this.raid10Groups = raid10Groups;
        }
        
        public void setRaid50Groups(Long raid50Groups) {
            this.raid50Groups = raid50Groups;
        }
        
        public void setRaid60Groups(Long raid60Groups) {
            this.raid60Groups = raid60Groups;
        }
        
        public void setJbodGroups(Long jbodGroups) {
            this.jbodGroups = jbodGroups;
        }
        
        public void setLinearGroups(Long linearGroups) {
            this.linearGroups = linearGroups;
        }
        
        public void setOtherRaidGroups(Long otherRaidGroups) {
            this.otherRaidGroups = otherRaidGroups;
        }
        
        public void setTotalCapacity(Long totalCapacity) {
            this.totalCapacity = totalCapacity;
        }
        
        public void setUsedCapacity(Long usedCapacity) {
            this.usedCapacity = usedCapacity;
        }
        
        public void setAvailableCapacity(Long availableCapacity) {
            this.availableCapacity = availableCapacity;
        }
        
        public void setAverageUsagePercentage(Double averageUsagePercentage) {
            this.averageUsagePercentage = averageUsagePercentage;
        }
        
        public void setTotalReadIops(Long totalReadIops) {
            this.totalReadIops = totalReadIops;
        }
        
        public void setTotalWriteIops(Long totalWriteIops) {
            this.totalWriteIops = totalWriteIops;
        }
        
        public void setAverageReadLatency(Double averageReadLatency) {
            this.averageReadLatency = averageReadLatency;
        }
        
        public void setAverageWriteLatency(Double averageWriteLatency) {
            this.averageWriteLatency = averageWriteLatency;
        }
        
        public void setAverageIops(Double averageIops) {
            this.averageIops = averageIops;
        }
    }
}