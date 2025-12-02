package com.opolis.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * RAID组实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "raid_group")
public class RaidGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * RAID组名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * RAID级别
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RaidLevel raidLevel;

    /**
     * RAID组状态
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RaidGroupStatus status;

    /**
     * 总容量(GB)
     */
    @Column(nullable = false)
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
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ReadWritePolicy readWritePolicy;

    /**
     * 缓存策略
     */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private CachePolicy cachePolicy;

    /**
     * 是否为系统RAID组
     */
    @Column(nullable = false)
    private Boolean isSystemRaid;

    /**
     * 是否支持热备
     */
    @Column(nullable = false)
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
     * 所属服务器
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "server_id", nullable = false)
    private Server server;

    /**
     * 包含的存储设备
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "raid_group_storage_device",
        joinColumns = @JoinColumn(name = "raid_group_id"),
        inverseJoinColumns = @JoinColumn(name = "storage_device_id")
    )
    private List<StorageDevice> storageDevices = new ArrayList<>();

    /**
     * 热备盘
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "raid_group_hot_spare",
        joinColumns = @JoinColumn(name = "raid_group_id"),
        inverseJoinColumns = @JoinColumn(name = "storage_device_id")
    )
    private List<StorageDevice> hotSpares = new ArrayList<>();

    /**
     * RAID组分区
     */
    @OneToMany(mappedBy = "raidGroup", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<RaidPartition> partitions = new ArrayList<>();

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;

    /**
     * 最后检查时间
     */
    @Column(name = "last_check_time")
    private LocalDateTime lastCheckTime;

    /**
     * RAID级别枚举
     */
    public enum RaidLevel {
        RAID0("RAID 0"),
        RAID1("RAID 1"),
        RAID5("RAID 5"),
        RAID6("RAID 6"),
        RAID10("RAID 10"),
        RAID50("RAID 50"),
        RAID60("RAID 60"),
        JBOD("JBOD"),
        LINEAR("线性"),
        OTHER("其他");

        private final String description;

        RaidLevel(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * RAID组状态枚举
     */
    public enum RaidGroupStatus {
        CREATING("创建中"),
        ONLINE("在线"),
        OFFLINE("离线"),
        DEGRADED("降级"),
        REBUILDING("重建中"),
        FAILED("故障"),
        VERIFYING("校验中"),
        INITIALIZING("初始化中"),
        ACTIVE("活跃"),
        EXPANDING("扩展中"),
        SHRINKING("收缩中"),
        MIGRATING("迁移中"),
        UNKNOWN("未知");

        private final String description;

        RaidGroupStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 读写策略枚举
     */
    public enum ReadWritePolicy {
        READ_WRITE("读写"),
        READ_ONLY("只读"),
        WRITE_BACK("写回"),
        WRITE_THROUGH("写通");

        private final String description;

        ReadWritePolicy(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 缓存策略枚举
     */
    public enum CachePolicy {
        WRITE_BACK("写回"),
        WRITE_THROUGH("写通"),
        WRITE_AROUND("写绕过"),
        READ_THROUGH("读通"),
        READ_AROUND("读绕过"),
        CACHE_ASIDE("缓存旁路");

        private final String description;

        CachePolicy(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
    
    // 手动添加getter和setter方法以确保编译通过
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
    
    public Double getUsagePercentage() {
        return usagePercentage;
    }
    
    public void setUsagePercentage(Double usagePercentage) {
        this.usagePercentage = usagePercentage;
    }
    
    public Long getAvailableCapacity() {
        return availableCapacity;
    }
    
    public void setAvailableCapacity(Long availableCapacity) {
        this.availableCapacity = availableCapacity;
    }
    
    public List<StorageDevice> getStorageDevices() {
        return storageDevices;
    }
    
    public void setStorageDevices(List<StorageDevice> storageDevices) {
        this.storageDevices = storageDevices;
    }
    
    public List<StorageDevice> getHotSpares() {
        return hotSpares;
    }
    
    public void setHotSpares(List<StorageDevice> hotSpares) {
        this.hotSpares = hotSpares;
    }
    
    public RaidGroupStatus getStatus() {
        return status;
    }
    
    public void setStatus(RaidGroupStatus status) {
        this.status = status;
    }
    
    public Server getServer() {
        return server;
    }
    
    public void setServer(Server server) {
        this.server = server;
    }
    
    public void setDeviceIds(List<Long> deviceIds) {
        // 这个方法用于兼容旧的实现，实际使用setStorageDevices
        if (deviceIds != null) {
            // 在实际应用中，这里应该根据deviceIds加载对应的StorageDevice实体
            // 这里暂时不做处理，因为这是一个兼容方法
        }
    }
    
    public List<Long> getDeviceIds() {
        // 这个方法用于兼容旧的实现，实际使用getStorageDevices
        // 这里返回空列表，因为这是一个兼容方法
        return new ArrayList<>();
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updateTime = updatedAt;
    }
    
    public RaidLevel getLevel() {
        // 为了兼容性，返回raidLevel
        return this.raidLevel;
    }
}