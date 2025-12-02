package com.opolis.dto.response;

import com.opolis.entity.Service;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 服务响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "服务响应信息")
public class ServiceResponse {

    @Schema(description = "服务ID")
    private Long id;

    @Schema(description = "服务名称")
    private String name;

    @Schema(description = "服务显示名称")
    private String displayName;

    @Schema(description = "服务描述")
    private String description;

    @Schema(description = "服务类型")
    private Service.ServiceType serviceType;

    @Schema(description = "服务状态")
    private Service.ServiceStatus status;

    @Schema(description = "所属操作系统ID")
    private Long osId;

    @Schema(description = "所属操作系统名称")
    private String osName;

    @Schema(description = "所属服务器ID")
    private Long serverId;

    @Schema(description = "所属服务器名称")
    private String serverName;

    @Schema(description = "服务版本")
    private String version;

    @Schema(description = "安装路径")
    private String installPath;

    @Schema(description = "配置文件路径")
    private String configPath;

    @Schema(description = "日志文件路径")
    private String logPath;

    @Schema(description = "数据目录路径")
    private String dataPath;

    @Schema(description = "启动命令")
    private String startCommand;

    @Schema(description = "停止命令")
    private String stopCommand;

    @Schema(description = "重启命令")
    private String restartCommand;

    @Schema(description = "状态检查命令")
    private String statusCommand;

    @Schema(description = "端口号")
    private Integer port;

    @Schema(description = "协议类型")
    private String protocol;

    @Schema(description = "进程ID")
    private Integer processId;

    @Schema(description = "启动时间")
    private LocalDateTime startTime;

    @Schema(description = "运行时间（秒）")
    private Long uptime;

    @Schema(description = "CPU使用率（百分比）")
    private Double cpuUsage;

    @Schema(description = "内存使用量（MB）")
    private Long memoryUsage;

    @Schema(description = "磁盘使用量（MB）")
    private Long diskUsage;

    @Schema(description = "网络连接数")
    private Integer connectionCount;

    @Schema(description = "是否开机自启")
    private Boolean autoStart;

    @Schema(description = "是否启用监控")
    private Boolean monitoringEnabled;

    @Schema(description = "是否启用日志")
    private Boolean loggingEnabled;

    @Schema(description = "是否启用备份")
    private Boolean backupEnabled;

    @Schema(description = "备份策略")
    private String backupStrategy;

    @Schema(description = "最后备份时间")
    private LocalDateTime lastBackupTime;

    @Schema(description = "健康检查URL")
    private String healthCheckUrl;

    @Schema(description = "健康检查间隔（秒）")
    private Integer healthCheckInterval;

    @Schema(description = "健康状态")
    private Service.HealthStatus healthStatus;

    @Schema(description = "最后健康检查时间")
    private LocalDateTime lastHealthCheckTime;

    @Schema(description = "依赖服务ID列表")
    private List<Long> dependencies;

    @Schema(description = "依赖服务名称列表")
    private List<String> dependencyNames;

    @Schema(description = "服务标签")
    private String tags;

    @Schema(description = "服务配置")
    private String configuration;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "创建人")
    private String creator;

    @Schema(description = "更新人")
    private String updater;
}