package com.opolis.dto.response;

import lombok.Data;

import java.util.List;

/**
 * RAID分区列表响应DTO
 */
@Data
public class RaidPartitionListResponse {

    /**
     * RAID分区列表
     */
    private List<RaidPartitionResponse> items;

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
    private RaidPartitionStatistics statistics;

    /**
     * RAID分区统计信息
     */
    @Data
    public static class RaidPartitionStatistics {
        /**
         * 总分区数
         */
        private Long totalPartitions;

        /**
         * 活动分区数
         */
        private Long activePartitions;

        /**
         * 非活动分区数
         */
        private Long inactivePartitions;

        /**
         * 已挂载分区数
         */
        private Long mountedPartitions;

        /**
         * 未挂载分区数
         */
        private Long unmountedPartitions;

        /**
         * 系统分区数
         */
        private Long systemPartitions;

        /**
         * 引导分区数
         */
        private Long bootPartitions;

        /**
         * 只读分区数
         */
        private Long readOnlyPartitions;

        /**
         * 自动挂载分区数
         */
        private Long autoMountPartitions;

        /**
         * ext4分区数
         */
        private Long ext4Partitions;

        /**
         * xfs分区数
         */
        private Long xfsPartitions;

        /**
         * ntfs分区数
         */
        private Long ntfsPartitions;

        /**
         * fat32分区数
         */
        private Long fat32Partitions;

        /**
         * btrfs分区数
         */
        private Long btrfsPartitions;

        /**
         * zfs分区数
         */
        private Long zfsPartitions;

        /**
         * 其他文件系统分区数
         */
        private Long otherFileSystemPartitions;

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