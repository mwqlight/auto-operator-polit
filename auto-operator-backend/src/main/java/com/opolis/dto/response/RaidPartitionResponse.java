package com.opolis.dto.response;

import com.opolis.entity.RaidPartition.RaidPartitionStatus;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * RAID分区响应DTO
 */
@Data
public class RaidPartitionResponse {

    /**
     * 分区ID
     */
    private Long id;

    /**
     * 分区名称
     */
    private String name;

    /**
     * 分区路径
     */
    private String partitionPath;

    /**
     * 文件系统类型
     */
    private String fileSystem;

    /**
     * 挂载点
     */
    private String mountPoint;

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
     * 使用率(%)
     */
    private Double usagePercentage;

    /**
     * 分区状态
     */
    private RaidPartitionStatus status;

    /**
     * 分区状态描述
     */
    private String statusDescription;

    /**
     * 是否为系统分区
     */
    private Boolean isSystemPartition;

    /**
     * 是否为引导分区
     */
    private Boolean isBootPartition;

    /**
     * 是否为只读
     */
    private Boolean isReadOnly;

    /**
     * 是否自动挂载
     */
    private Boolean isAutoMount;

    /**
     * 挂载选项
     */
    private String mountOptions;

    /**
     * UUID
     */
    private String uuid;

    /**
     * 标签
     */
    private String label;

    /**
     * 所属RAID组ID
     */
    private Long raidGroupId;

    /**
     * 所属RAID组名称
     */
    private String raidGroupName;

    /**
     * 所属服务器ID
     */
    private Long serverId;

    /**
     * 所属服务器名称
     */
    private String serverName;

    /**
     * 所属服务器IP
     */
    private String serverIp;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 最后检查时间
     */
    private LocalDateTime lastCheckTime;
}