package com.opolis.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 服务实体类
 */
@Entity
@Table(name = "service")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class Service {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 服务名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * 服务显示名称
     */
    @Column(length = 100)
    private String displayName;

    /**
     * 服务描述
     */
    @Column(length = 500)
    private String description;

    /**
     * 服务类型
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServiceType serviceType;

    /**
     * 服务状态
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServiceStatus status;

    /**
     * 所属操作系统ID
     */
    @Column(name = "os_id", nullable = false)
    private Long osId;

    /**
     * 所属服务器ID
     */
    @Column(name = "server_id", nullable = false)
    private Long serverId;

    /**
     * 服务版本
     */
    @Column(length = 50)
    private String version;

    /**
     * 安装路径
     */
    @Column(length = 200)
    private String installPath;

    /**
     * 配置文件路径
     */
    @Column(name = "config_path", length = 200)
    private String configPath;

    /**
     * 日志文件路径
     */
    @Column(name = "log_path", length = 200)
    private String logPath;

    /**
     * 数据目录路径
     */
    @Column(name = "data_path", length = 200)
    private String dataPath;

    /**
     * 启动命令
     */
    @Column(name = "start_command", length = 200)
    private String startCommand;

    /**
     * 停止命令
     */
    @Column(name = "stop_command", length = 200)
    private String stopCommand;

    /**
     * 重启命令
     */
    @Column(name = "restart_command", length = 200)
    private String restartCommand;

    /**
     * 状态检查命令
     */
    @Column(name = "status_command", length = 200)
    private String statusCommand;

    /**
     * 端口号
     */
    private Integer port;

    /**
     * 协议类型
     */
    @Column(length = 20)
    private String protocol;

    /**
     * 进程ID
     */
    @Column(name = "process_id")
    private Integer processId;

    /**
     * 启动时间
     */
    @Column(name = "start_time")
    private LocalDateTime startTime;

    /**
     * 运行时间（秒）
     */
    private Long uptime;

    /**
     * CPU使用率（百分比）
     */
    @Column(name = "cpu_usage")
    private Double cpuUsage;

    /**
     * 内存使用量（MB）
     */
    @Column(name = "memory_usage")
    private Long memoryUsage;

    /**
     * 磁盘使用量（MB）
     */
    @Column(name = "disk_usage")
    private Long diskUsage;

    /**
     * 网络连接数
     */
    @Column(name = "connection_count")
    private Integer connectionCount;

    /**
     * 是否开机自启
     */
    @Column(name = "auto_start")
    private Boolean autoStart;

    /**
     * 是否启用监控
     */
    @Column(name = "monitoring_enabled")
    private Boolean monitoringEnabled;

    /**
     * 是否启用日志
     */
    @Column(name = "logging_enabled")
    private Boolean loggingEnabled;

    /**
     * 是否启用备份
     */
    @Column(name = "backup_enabled")
    private Boolean backupEnabled;

    /**
     * 备份策略
     */
    @Column(name = "backup_strategy", length = 100)
    private String backupStrategy;

    /**
     * 最后备份时间
     */
    @Column(name = "last_backup_time")
    private LocalDateTime lastBackupTime;

    /**
     * 健康检查URL
     */
    @Column(name = "health_check_url", length = 200)
    private String healthCheckUrl;

    /**
     * 健康检查间隔（秒）
     */
    @Column(name = "health_check_interval")
    private Integer healthCheckInterval;

    /**
     * 健康状态
     */
    @Enumerated(EnumType.STRING)
    private HealthStatus healthStatus;

    /**
     * 最后健康检查时间
     */
    @Column(name = "last_health_check_time")
    private LocalDateTime lastHealthCheckTime;

    /**
     * 依赖服务ID列表
     */
    @ElementCollection
    @CollectionTable(name = "service_dependencies", joinColumns = @JoinColumn(name = "service_id"))
    @Column(name = "dependency_id")
    private List<Long> dependencies;

    /**
     * 服务标签
     */
    @Column(length = 200)
    private String tags;

    /**
     * 服务配置（JSON格式）
     */
    @Column(columnDefinition = "TEXT")
    private String configuration;

    /**
     * 服务类型枚举
     */
    public enum ServiceType {
        DATABASE,      // 数据库
        WEB_SERVER,    // Web服务器
        APPLICATION,    // 应用服务器
        CACHE,         // 缓存
        MESSAGE_QUEUE, // 消息队列
        SEARCH_ENGINE, // 搜索引擎
        MONITORING,    // 监控
        LOGGING,       // 日志
        SECURITY,      // 安全
        NETWORK,       // 网络
        STORAGE,       // 存储
        SYSTEM,        // 系统服务
        CUSTOM         // 自定义
    }

    /**
     * 服务状态枚举
     */
    public enum ServiceStatus {
        INSTALLING,    // 安装中
        INSTALLED,     // 已安装
        CONFIGURING,   // 配置中
        STARTING,      // 启动中
        RUNNING,       // 运行中
        STOPPING,      // 停止中
        STOPPED,       // 已停止
        RESTARTING,    // 重启中
        UPDATING,      // 更新中
        ERROR,         // 错误
        UNINSTALLING   // 卸载中
    }

    /**
     * 健康状态枚举
     */
    public enum HealthStatus {
        HEALTHY,       // 健康
        WARNING,       // 警告
        CRITICAL,      // 严重
        UNKNOWN        // 未知
    }
}