package com.opolis.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 存储分区实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "storage_partition")
public class StoragePartition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 分区名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * 分区路径
     */
    @Column(length = 100)
    private String partitionPath;

    /**
     * 分区类型
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PartitionType type;

    /**
     * 文件系统类型
     */
    @Column(length = 20)
    private String fileSystem;

    /**
     * 挂载点
     */
    @Column(length = 200)
    private String mountPoint;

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
     * 分区状态
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PartitionStatus status;

    /**
     * 是否为系统分区
     */
    @Column(nullable = false)
    private Boolean isSystemPartition;

    /**
     * 是否为引导分区
     */
    @Column(nullable = false)
    private Boolean isBootPartition;

    /**
     * 是否为交换分区
     */
    @Column(nullable = false)
    private Boolean isSwapPartition;

    /**
     * 是否为只读
     */
    @Column(nullable = false)
    private Boolean isReadOnly;

    /**
     * 是否自动挂载
     */
    @Column(nullable = false)
    private Boolean isAutoMount;

    /**
     * 挂载选项
     */
    @Column(length = 200)
    private String mountOptions;

    /**
     * UUID
     */
    @Column(length = 50)
    private String uuid;

    /**
     * 标签
     */
    @Column(length = 100)
    private String label;

    /**
     * 所属存储设备
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "storage_device_id", nullable = false)
    private StorageDevice storageDevice;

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
     * 分区类型枚举
     */
    public enum PartitionType {
        PRIMARY("主分区"),
        EXTENDED("扩展分区"),
        LOGICAL("逻辑分区"),
        GPT("GPT分区"),
        LVM("LVM分区"),
        RAID("RAID分区"),
        SWAP("交换分区"),
        OTHER("其他");

        private final String description;

        PartitionType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 分区状态枚举
     */
    public enum PartitionStatus {
        ACTIVE("活动"),
        INACTIVE("非活动"),
        MOUNTED("已挂载"),
        UNMOUNTED("未挂载"),
        FORMATTING("格式化中"),
        RESIZING("调整大小中"),
        ERROR("错误"),
        UNKNOWN("未知");

        private final String description;

        PartitionStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}