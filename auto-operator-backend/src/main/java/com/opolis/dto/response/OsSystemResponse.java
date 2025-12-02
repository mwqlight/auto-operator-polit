package com.opolis.dto.response;

import com.opolis.entity.OsSystem;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 操作系统响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "操作系统响应信息")
public class OsSystemResponse {

    @Schema(description = "操作系统ID")
    private Long id;

    @Schema(description = "操作系统名称")
    private String name;

    @Schema(description = "操作系统版本")
    private String version;

    @Schema(description = "操作系统类型")
    private OsSystem.OsType osType;

    @Schema(description = "操作系统架构")
    private OsSystem.OsArchitecture architecture;

    @Schema(description = "内核版本")
    private String kernelVersion;

    @Schema(description = "安装路径")
    private String installPath;

    @Schema(description = "安装大小（GB）")
    private Double installSize;

    @Schema(description = "系统状态")
    private OsSystem.OsStatus status;

    @Schema(description = "所属服务器ID")
    private Long serverId;

    @Schema(description = "所属服务器名称")
    private String serverName;

    @Schema(description = "语言设置")
    private String language;

    @Schema(description = "时区设置")
    private String timezone;

    @Schema(description = "主机名")
    private String hostname;

    @Schema(description = "域名")
    private String domain;

    @Schema(description = "IP地址")
    private String ipAddress;

    @Schema(description = "子网掩码")
    private String netmask;

    @Schema(description = "网关")
    private String gateway;

    @Schema(description = "DNS服务器")
    private String dnsServers;

    @Schema(description = "启动时间")
    private LocalDateTime bootTime;

    @Schema(description = "运行时间（秒）")
    private Long uptime;

    @Schema(description = "最后更新时间")
    private LocalDateTime lastUpdateTime;

    @Schema(description = "是否启用自动更新")
    private Boolean autoUpdateEnabled;

    @Schema(description = "是否启用防火墙")
    private Boolean firewallEnabled;

    @Schema(description = "是否启用SELinux")
    private Boolean selinuxEnabled;

    @Schema(description = "SELinux模式")
    private String selinuxMode;

    @Schema(description = "系统描述")
    private String description;

    @Schema(description = "系统标签")
    private String tags;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "创建人")
    private String creator;

    @Schema(description = "更新人")
    private String updater;
}