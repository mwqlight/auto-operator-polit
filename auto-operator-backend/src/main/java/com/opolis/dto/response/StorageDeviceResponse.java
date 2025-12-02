package com.opolis.dto.response;

import com.opolis.entity.StorageDevice.StorageDeviceType;
import com.opolis.entity.StorageDevice.StorageDeviceStatus;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 存储设备响应DTO
 */
@Data
public class StorageDeviceResponse {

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
     * 存储设备类型描述
     */
    private String typeDescription;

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
     * 存储设备状态
     */
    private StorageDeviceStatus status;

    /**
     * 存储设备状态描述
     */
    private String statusDescription;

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
    private Integer readSpeed;

    /**
     * 写入速度(MB/s)
     */
    private Integer writeSpeed;

    /**
     * 读取延迟(ms)
     */
    private Double readLatency;

    /**
     * 写入延迟(ms)
     */
    private Double writeLatency;

    /**
     * 读取IOPS
     */
    private Integer readIops;

    /**
     * 写入IOPS
     */
    private Integer writeIops;

    /**
     * 功耗(W)
     */
    private Double powerConsumption;

    /**
     * 温度(°C)
     */
    private Double temperature;

    /**
     * SMART状态
     */
    private String smartStatus;

    /**
     * SMART信息(JSON格式)
     */
    private String smartInfo;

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