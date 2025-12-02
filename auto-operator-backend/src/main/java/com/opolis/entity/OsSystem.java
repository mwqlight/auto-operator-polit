package com.opolis.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作系统实体类
 */
@Entity
@Table(name = "os_system")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class OsSystem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 操作系统名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * 操作系统版本
     */
    @Column(nullable = false, length = 50)
    private String version;

    /**
     * 操作系统类型
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OsType osType;

    /**
     * 操作系统架构
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OsArchitecture architecture;

    /**
     * 内核版本
     */
    @Column(length = 50)
    private String kernelVersion;

    /**
     * 安装路径
     */
    @Column(length = 200)
    private String installPath;

    /**
     * 安装大小（GB）
     */
    private Double installSize;

    /**
     * 系统状态
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OsStatus status;

    /**
     * 所属服务器ID
     */
    @Column(name = "server_id", nullable = false)
    private Long serverId;

    /**
     * 语言设置
     */
    @Column(length = 20)
    private String language;

    /**
     * 时区设置
     */
    @Column(length = 50)
    private String timezone;

    /**
     * 主机名
     */
    @Column(length = 100)
    private String hostname;

    /**
     * 域名
     */
    @Column(length = 100)
    private String domain;

    /**
     * IP地址
     */
    @Column(length = 50)
    private String ipAddress;

    /**
     * 子网掩码
     */
    @Column(length = 50)
    private String netmask;

    /**
     * 网关
     */
    @Column(length = 50)
    private String gateway;

    /**
     * DNS服务器
     */
    @Column(length = 200)
    private String dnsServers;

    /**
     * 启动时间
     */
    private LocalDateTime bootTime;

    /**
     * 运行时间（秒）
     */
    private Long uptime;

    /**
     * 最后更新时间
     */
    private LocalDateTime lastUpdateTime;

    /**
     * 是否启用自动更新
     */
    private Boolean autoUpdateEnabled;

    /**
     * 是否启用防火墙
     */
    private Boolean firewallEnabled;

    /**
     * 是否启用SELinux
     */
    private Boolean selinuxEnabled;

    /**
     * SELinux模式
     */
    @Column(length = 20)
    private String selinuxMode;

    /**
     * 系统描述
     */
    @Column(length = 500)
    private String description;

    /**
     * 系统标签
     */
    @Column(length = 200)
    private String tags;

    /**
     * 操作系统类型枚举
     */
    public enum OsType {
        LINUX,
        WINDOWS,
        UNIX,
        MACOS,
        OTHER
    }

    /**
     * 操作系统架构枚举
     */
    public enum OsArchitecture {
        X86_64,
        ARM64,
        AARCH64,
        PPC64LE,
        S390X,
        I386,
        OTHER
    }

    /**
     * 系统状态枚举
     */
    public enum OsStatus {
        INSTALLING,    // 安装中
        INSTALLED,     // 已安装
        CONFIGURING,   // 配置中
        RUNNING,       // 运行中
        STOPPED,       // 已停止
        UPDATING,      // 更新中
        ERROR,         // 错误
        UNINSTALLING   // 卸载中
    }
}