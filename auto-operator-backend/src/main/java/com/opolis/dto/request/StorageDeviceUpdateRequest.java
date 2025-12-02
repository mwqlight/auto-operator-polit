package com.opolis.dto.request;

import com.opolis.entity.StorageDevice.StorageDeviceType;
import com.opolis.entity.StorageDevice.StorageDeviceStatus;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

/**
 * 存储设备更新请求DTO
 */
@Data
public class StorageDeviceUpdateRequest {

    /**
     * 存储设备ID
     */
    private Long id;

    /**
     * 存储设备名称
     */
    private String name;

    /**
     * 存储设备类型
     */
    private StorageDeviceType type;

    /**
     * 存储设备路径
     */
    private String path;

    /**
     * 存储设备型号
     */
    private String model;

    /**
     * 存储设备序列号
     */
    private String serialNumber;

    /**
     * 存储设备厂商
     */
    private String vendor;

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
     * 存储设备状态
     */
    private StorageDeviceStatus status;

    /**
     * 是否已分配
     */
    private Boolean isAllocated;

    /**
     * 是否为系统设备
     */
    private Boolean isSystemDevice;

    /**
     * 是否支持热插拔
     */
    private Boolean isHotSwappable;

    /**
     * 是否为SSD
     */
    private Boolean isSsd;

    /**
     * 是否为可移动设备
     */
    private Boolean isRemovable;

    /**
     * 转速(RPM)，仅适用于HDD
     */
    @Min(value = 0, message = "转速不能小于0")
    private Integer rpm;

    /**
     * 接口类型
     */
    private String interfaceType;

    /**
     * 固件版本
     */
    private String firmwareVersion;

    /**
     * 读取速度(MB/s)
     */
    @Min(value = 0, message = "读取速度不能小于0")
    private Integer readSpeed;

    /**
     * 写入速度(MB/s)
     */
    @Min(value = 0, message = "写入速度不能小于0")
    private Integer writeSpeed;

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
     * 读取IOPS
     */
    @Min(value = 0, message = "读取IOPS不能小于0")
    private Integer readIops;

    /**
     * 写入IOPS
     */
    @Min(value = 0, message = "写入IOPS不能小于0")
    private Integer writeIops;

    /**
     * 功耗(W)
     */
    @Min(value = 0, message = "功耗不能小于0")
    private Double powerConsumption;

    /**
     * 温度(°C)
     */
    @Min(value = 0, message = "温度不能小于0")
    private Double temperature;

    /**
     * SMART状态
     */
    private String smartStatus;

    /**
     * SMART信息(JSON格式)
     */
    private String smartInfo;
    
    // 手动添加getter方法，以防Lombok注解不生效
    public Long getId() {
        return this.id;
    }
    
    public String getName() {
        return this.name;
    }
    
    public String getPath() {
        return this.path;
    }
    
    public StorageDeviceType getType() {
        return this.type;
    }
    
    public String getModel() {
        return this.model;
    }
    
    public String getSerialNumber() {
        return this.serialNumber;
    }
    
    public Long getTotalCapacity() {
        return this.totalCapacity;
    }
    
    public Long getUsedCapacity() {
        return this.usedCapacity;
    }
    
    public Long getAvailableCapacity() {
        return this.availableCapacity;
    }
    
    public Double getUsagePercentage() {
        return this.usagePercentage;
    }
    
    public StorageDeviceStatus getStatus() {
        return this.status;
    }
    
    public Boolean getIsSystemDevice() {
        return this.isSystemDevice;
    }
    
    public Boolean getIsHotSwappable() {
        return this.isHotSwappable;
    }
    
    public Boolean getIsAllocated() {
        return this.isAllocated;
    }
    
    public Boolean getIsSsd() {
        return this.isSsd;
    }
    
    public Integer getReadSpeed() {
        return this.readSpeed;
    }
    
    public Integer getWriteSpeed() {
        return this.writeSpeed;
    }
    
    public Integer getRpm() {
        return this.rpm;
    }
    
    public String getInterfaceType() {
        return this.interfaceType;
    }
    
    public String getFirmwareVersion() {
        return this.firmwareVersion;
    }
    
    public String getSmartStatus() {
        return this.smartStatus;
    }
    
    public Double getTemperature() {
        return this.temperature;
    }
}