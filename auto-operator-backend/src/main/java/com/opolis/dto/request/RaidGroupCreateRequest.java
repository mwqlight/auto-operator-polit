package com.opolis.dto.request;

import com.opolis.entity.RaidGroup.RaidLevel;
import com.opolis.entity.RaidGroup.RaidGroupStatus;
import com.opolis.entity.RaidGroup.ReadWritePolicy;
import com.opolis.entity.RaidGroup.CachePolicy;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import java.util.List;

/**
 * RAID组创建请求DTO
 */
@Data
public class RaidGroupCreateRequest {

    /**
     * RAID组名称
     */
    @NotBlank(message = "RAID组名称不能为空")
    private String name;

    /**
     * RAID级别
     */
    @NotNull(message = "RAID级别不能为空")
    private RaidLevel raidLevel;

    /**
     * RAID组状态
     */
    @NotNull(message = "RAID组状态不能为空")
    private RaidGroupStatus status;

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
     * 条带大小(KB)
     */
    @Min(value = 0, message = "条带大小不能小于0")
    private Integer stripeSize;

    /**
     * 块大小(KB)
     */
    @Min(value = 0, message = "块大小不能小于0")
    private Integer blockSize;

    /**
     * 读写策略
     */
    private ReadWritePolicy readWritePolicy;

    /**
     * 缓存策略
     */
    private CachePolicy cachePolicy;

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
    @Min(value = 0, message = "重建进度不能小于0")
    @Max(value = 100, message = "重建进度不能大于100")
    private Integer rebuildProgress;

    /**
     * 重建速度(MB/s)
     */
    @Min(value = 0, message = "重建速度不能小于0")
    private Integer rebuildSpeed;

    /**
     * 读取性能(IOPS)
     */
    @Min(value = 0, message = "读取性能不能小于0")
    private Integer readIops;

    /**
     * 写入性能(IOPS)
     */
    @Min(value = 0, message = "写入性能不能小于0")
    private Integer writeIops;

    /**
     * 读取延迟(ms)
     */
    @Min(value = 0, message = "读取延迟不能小于0")
    private Double readLatency;

    /**
     * 写入延迟(ms)
     */
    @Min(value = 0, message = "写入延迟不能小于0")
    private Double writeLatency;

    /**
     * 包含的存储设备ID列表
     */
    @NotNull(message = "存储设备ID列表不能为空")
    private List<Long> storageDeviceIds;

    /**
     * 热备盘ID列表
     */
    private List<Long> hotSpareIds;

    /**
     * 所属服务器ID
     */
    @NotNull(message = "所属服务器ID不能为空")
    private Long serverId;
    
    // 手动添加 getter 方法，以防 Lombok 注解不生效
    public String getName() {
        return name;
    }
    
    public RaidLevel getRaidLevel() {
        return raidLevel;
    }
    
    public List<Long> getStorageDeviceIds() {
        return storageDeviceIds;
    }
    
    public List<Long> getHotSpareIds() {
        return hotSpareIds;
    }
    
    public Long getServerId() {
        return serverId;
    }
}