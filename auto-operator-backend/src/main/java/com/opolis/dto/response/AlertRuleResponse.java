package com.opolis.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 预警规则响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "预警规则响应")
public class AlertRuleResponse {

    @Schema(description = "规则ID", example = "1")
    private Long id;

    @Schema(description = "规则名称", example = "CPU使用率过高预警")
    private String name;

    @Schema(description = "规则描述", example = "当CPU使用率超过80%时触发预警")
    private String description;

    @Schema(description = "指标名称", example = "cpu_usage")
    private String metricName;

    @Schema(description = "比较操作符", example = "GREATER_THAN")
    private String operator;

    @Schema(description = "阈值", example = "80.0")
    private Double threshold;

    @Schema(description = "持续时间(秒)", example = "300")
    private Integer duration;

    @Schema(description = "严重级别", example = "WARNING")
    private String severity;

    @Schema(description = "规则状态", example = "ENABLED")
    private String status;

    @Schema(description = "服务器ID", example = "1")
    private Long serverId;

    @Schema(description = "服务器名称", example = "web-server-01")
    private String serverName;

    @Schema(description = "服务ID", example = "1")
    private Long serviceId;

    @Schema(description = "服务名称", example = "nginx")
    private String serviceName;

    @Schema(description = "标签过滤条件", example = "{\"env\": \"prod\"}")
    private Map<String, String> labelFilters;

    @Schema(description = "通知配置", example = "{\"email\": true, \"sms\": false}")
    private Map<String, Object> notificationConfig;

    @Schema(description = "恢复通知", example = "true")
    private Boolean recoveryNotification;

    @Schema(description = "抑制时间(秒)", example = "600")
    private Integer suppressionTime;

    @Schema(description = "最后触发时间", example = "2023-01-01T12:00:00")
    private LocalDateTime lastTriggeredAt;

    @Schema(description = "创建时间", example = "2023-01-01T12:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间", example = "2023-01-01T12:00:00")
    private LocalDateTime updatedAt;
    
    // 手动添加 setter 方法，解决 Lombok 注解处理器问题
    public void setId(Long id) {
        this.id = id;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public void setMetricName(String metricName) {
        this.metricName = metricName;
    }
    
    public void setOperator(String operator) {
        this.operator = operator;
    }
    
    public void setThreshold(Double threshold) {
        this.threshold = threshold;
    }
    
    public void setDuration(Integer duration) {
        this.duration = duration;
    }
    
    public void setSeverity(String severity) {
        this.severity = severity;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public void setServerId(Long serverId) {
        this.serverId = serverId;
    }
    
    public void setServerName(String serverName) {
        this.serverName = serverName;
    }
    
    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }
    
    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }
    
    public void setLabelFilters(Map<String, String> labelFilters) {
        this.labelFilters = labelFilters;
    }
    
    public void setNotificationConfig(Map<String, Object> notificationConfig) {
        this.notificationConfig = notificationConfig;
    }
    
    public void setRecoveryNotification(Boolean recoveryNotification) {
        this.recoveryNotification = recoveryNotification;
    }
    
    public void setSuppressionTime(Integer suppressionTime) {
        this.suppressionTime = suppressionTime;
    }
    
    public void setLastTriggeredAt(LocalDateTime lastTriggeredAt) {
        this.lastTriggeredAt = lastTriggeredAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}