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
 * 存储设备实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "storage_device")
public class StorageDevice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 存储设备名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * 存储设备类型
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StorageDeviceType type;

    /**
     * 设备路径
     */
    @Column(length = 100)
    private String devicePath;

    /**
     * 设备型号
     */
    @Column(length = 100)
    private String model;

    /**
     * 设备序列号
     */
    @Column(length = 100)
    private String serialNumber;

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
     * 设备状态
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StorageDeviceStatus status;

    /**
     * 是否为系统盘
     */
    @Column(nullable = false)
    private Boolean isSystemDisk;

    /**
     * 是否为可热插拔
     */
    @Column(nullable = false)
    private Boolean isHotPluggable;

    /**
     * 是否为SSD
     */
    @Column(nullable = false)
    private Boolean isSSD;

    /**
     * 读取速度(MB/s)
     */
    private Integer readSpeed;

    /**
     * 写入速度(MB/s)
     */
    private Integer writeSpeed;

    /**
     * 转速(RPM)
     */
    private Integer rpm;

    /**
     * 接口类型
     */
    @Column(length = 20)
    private String interfaceType;

    /**
     * 固件版本
     */
    @Column(length = 50)
    private String firmwareVersion;

    /**
     * SMART状态
     */
    @Column(length = 20)
    private String smartStatus;

    /**
     * 温度(摄氏度)
     */
    private Integer temperature;

    /**
     * 上电时间(小时)
     */
    private Integer powerOnHours;

    /**
     * 所属服务器
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "server_id", nullable = false)
    private Server server;

    /**
     * 所属RAID组
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "raid_group_id")
    private RaidGroup raidGroup;

    /**
     * 分区列表
     */
    @OneToMany(mappedBy = "storageDevice", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<StoragePartition> partitions = new ArrayList<>();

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
    
    // 手动添加 getter/setter 方法，以防 Lombok 注解不生效
    public Server getServer() {
        return server;
    }
    
    public String getName() {
        return this.name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public StorageDeviceType getType() {
        return type;
    }
    
    public void setType(StorageDeviceType type) {
        this.type = type;
    }
    
    public String getDevicePath() {
        return devicePath;
    }
    
    public void setDevicePath(String devicePath) {
        this.devicePath = devicePath;
    }
    
    public String getModel() {
        return model;
    }
    
    public void setModel(String model) {
        this.model = model;
    }
    
    public String getSerialNumber() {
        return serialNumber;
    }
    
    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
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
    
    public StorageDeviceStatus getStatus() {
        return status;
    }
    
    public void setStatus(StorageDeviceStatus status) {
        this.status = status;
    }
    
    public Boolean getIsSystemDisk() {
        return isSystemDisk;
    }
    
    public void setIsSystemDisk(Boolean isSystemDisk) {
        this.isSystemDisk = isSystemDisk;
    }
    
    public Boolean getIsHotPluggable() {
        return isHotPluggable;
    }
    
    public void setIsHotPluggable(Boolean isHotPluggable) {
        this.isHotPluggable = isHotPluggable;
    }
    
    public Boolean getIsSSD() {
        return isSSD;
    }
    
    public void setIsSSD(Boolean isSSD) {
        this.isSSD = isSSD;
    }
    
    public Integer getReadSpeed() {
        return readSpeed;
    }
    
    public void setReadSpeed(Integer readSpeed) {
        this.readSpeed = readSpeed;
    }
    
    public Integer getWriteSpeed() {
        return writeSpeed;
    }
    
    public void setWriteSpeed(Integer writeSpeed) {
        this.writeSpeed = writeSpeed;
    }
    
    public Integer getRpm() {
        return rpm;
    }
    
    public void setRpm(Integer rpm) {
        this.rpm = rpm;
    }
    
    public String getInterfaceType() {
        return interfaceType;
    }
    
    public void setInterfaceType(String interfaceType) {
        this.interfaceType = interfaceType;
    }
    
    public String getFirmwareVersion() {
        return firmwareVersion;
    }
    
    public void setFirmwareVersion(String firmwareVersion) {
        this.firmwareVersion = firmwareVersion;
    }
    
    public String getSmartStatus() {
        return smartStatus;
    }
    
    public void setSmartStatus(String smartStatus) {
        this.smartStatus = smartStatus;
    }
    
    public Integer getTemperature() {
        return temperature;
    }
    
    public void setTemperature(Integer temperature) {
        this.temperature = temperature;
    }
    
    public Boolean getAllocated() {
        return allocated;
    }
    
    public void setAllocated(Boolean allocated) {
        this.allocated = allocated;
    }
    
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        // 为了兼容性，将updatedAt的值设置给updateTime
        this.updateTime = updatedAt;
    }
    
    private Boolean allocated;

    /**
     * 存储设备类型枚举
     */
    public enum StorageDeviceType {
        HDD("机械硬盘"),
        SSD("固态硬盘"),
        NVME("NVMe硬盘"),
        USB("USB存储"),
        NETWORK("网络存储"),
        OTHER("其他");

        private final String description;

        StorageDeviceType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 存储设备状态枚举
     */
    public enum StorageDeviceStatus {
        ONLINE("在线"),
        OFFLINE("离线"),
        FAULT("故障"),
        DEGRADED("降级"),
        REBUILDING("重建中"),
        FORMATTING("格式化中"),
        UNKNOWN("未知");

        private final String description;

        StorageDeviceStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}