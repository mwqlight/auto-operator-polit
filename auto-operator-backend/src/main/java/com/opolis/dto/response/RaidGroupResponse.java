package com.opolis.dto.response;

import com.opolis.entity.RaidGroup.RaidLevel;
import com.opolis.entity.RaidGroup.RaidGroupStatus;
import com.opolis.entity.RaidGroup.ReadWritePolicy;
import com.opolis.entity.RaidGroup.CachePolicy;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * RAID组响应DTO
 */
@Data
public class RaidGroupResponse {

    /**
     * RAID组ID
     */
    private Long id;

    /**
     * RAID组名称
     */
    private String name;

    /**
     * RAID级别
     */
    private RaidLevel raidLevel;

    /**
     * RAID级别描述
     */
    private String raidLevelDescription;

    /**
     * RAID组状态
     */
    private RaidGroupStatus status;

    /**
     * RAID组状态描述
     */
    private String statusDescription;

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
     * 条带大小(KB)
     */
    private Integer stripeSize;

    /**
     * 块大小(KB)
     */
    private Integer blockSize;

    /**
     * 读写策略
     */
    private ReadWritePolicy readWritePolicy;

    /**
     * 读写策略描述
     */
    private String readWritePolicyDescription;

    /**
     * 缓存策略
     */
    private CachePolicy cachePolicy;

    /**
     * 缓存策略描述
     */
    private String cachePolicyDescription;

    /**
     * 是否为系统RAID组
     */
    private Boolean isSystemRaid;

    /**
     * 是否支持热备
     */
    private Boolean supportHotSpare;

    /**
     * 重建进度(%)
     */
    private Integer rebuildProgress;

    /**
     * 重建速度(MB/s)
     */
    private Integer rebuildSpeed;

    /**
     * 读取性能(IOPS)
     */
    private Integer readIops;

    /**
     * 写入性能(IOPS)
     */
    private Integer writeIops;

    /**
     * 读取延迟(ms)
     */
    private Double readLatency;

    /**
     * 写入延迟(ms)
     */
    private Double writeLatency;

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
     * 包含的存储设备
     */
    private List<StorageDeviceResponse> storageDevices;

    /**
     * 热备盘
     */
    private List<StorageDeviceResponse> hotSpares;

    /**
     * RAID组分区
     */
    private List<RaidPartitionResponse> partitions;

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