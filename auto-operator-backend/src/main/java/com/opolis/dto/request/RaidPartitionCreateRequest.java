package com.opolis.dto.request;

import com.opolis.entity.RaidPartition.RaidPartitionStatus;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

/**
 * RAID分区创建请求DTO
 */
@Data
public class RaidPartitionCreateRequest {

    /**
     * 分区名称
     */
    @NotBlank(message = "分区名称不能为空")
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
    @NotNull(message = "总容量不能为空")
    @Min(value = 1, message = "总容量必须大于0")
    private Long totalCapacity;

    /**
     * 已使用容量(GB)
     */
    @Min(value = 0, message = "已使用容量不能小于0")
    private Long usedCapacity;

    /**
     * 可用容量(GB)
     */
    @Min(value = 0, message = "可用容量不能小于0")
    private Long availableCapacity;

    /**
     * 使用率(%)
     */
    @Min(value = 0, message = "使用率不能小于0")
    @Max(value = 100, message = "使用率不能大于100")
    private Double usagePercentage;

    /**
     * 分区状态
     */
    @NotNull(message = "分区状态不能为空")
    private RaidPartitionStatus status;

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
    @NotNull(message = "所属RAID组ID不能为空")
    private Long raidGroupId;
}