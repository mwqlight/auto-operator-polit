package com.opolis.dto.request;

import com.opolis.entity.RaidGroup.RaidLevel;
import com.opolis.entity.RaidGroup.RaidGroupStatus;
import com.opolis.entity.RaidGroup.ReadWritePolicy;
import com.opolis.entity.RaidGroup.CachePolicy;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import java.util.List;

/**
 * RAID组更新请求DTO
 */
@Data
public class RaidGroupUpdateRequest {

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
     * RAID组状态
     */
    private RaidGroupStatus status;

    /**
     * 总容量(GB)
     */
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
    private List<Long> storageDeviceIds;

    /**
     * 热备盘ID列表
     */
    private List<Long> hotSpareIds;
    
    // 手动添加getter和setter方法以确保编译通过
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public RaidLevel getRaidLevel() {
        return raidLevel;
    }
    
    public void setRaidLevel(RaidLevel raidLevel) {
        this.raidLevel = raidLevel;
    }
    
    public Long getTotalCapacity() {
        return totalCapacity;
    }
    
    public void setTotalCapacity(Long totalCapacity) {
        this.totalCapacity = totalCapacity;
    }
    
    public Long getUsedCapacity() {
        return usedCapacity;
    }
    
    public void setUsedCapacity(Long usedCapacity) {
        this.usedCapacity = usedCapacity;
    }
    
    public Long getAvailableCapacity() {
        return availableCapacity;
    }
    
    public void setAvailableCapacity(Long availableCapacity) {
        this.availableCapacity = availableCapacity;
    }
    
    public Double getUsagePercentage() {
        return usagePercentage;
    }
    
    public void setUsagePercentage(Double usagePercentage) {
        this.usagePercentage = usagePercentage;
    }
    
    public RaidGroupStatus getStatus() {
        return status;
    }
    
    public void setStatus(RaidGroupStatus status) {
        this.status = status;
    }
    
    public List<Long> getSpareDeviceIds() {
        return hotSpareIds;
    }
    
    public void setSpareDeviceIds(List<Long> spareDeviceIds) {
        this.hotSpareIds = spareDeviceIds;
    }
}