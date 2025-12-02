package com.opolis.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

/**
 * 预警规则创建请求DTO
 */
@Data
@Schema(description = "预警规则创建请求")
public class AlertRuleCreateRequest {

    @NotBlank(message = "规则名称不能为空")
    @Schema(description = "规则名称", example = "CPU使用率过高预警")
    private String name;

    @Schema(description = "规则描述", example = "当CPU使用率超过80%时触发预警")
    private String description;

    @NotBlank(message = "指标名称不能为空")
    @Schema(description = "指标名称", example = "cpu_usage")
    private String metricName;

    @NotBlank(message = "比较操作符不能为空")
    @Schema(description = "比较操作符", example = "GREATER_THAN")
    private String operator;

    @NotNull(message = "阈值不能为空")
    @Schema(description = "阈值", example = "80.0")
    private Double threshold;

    @NotNull(message = "持续时间不能为空")
    @Schema(description = "持续时间(秒)", example = "300")
    private Integer duration;

    @NotBlank(message = "严重级别不能为空")
    @Schema(description = "严重级别", example = "WARNING")
    private String severity;

    @Schema(description = "规则状态", example = "ENABLED")
    private String status = "ENABLED";

    @Schema(description = "服务器ID", example = "1")
    private Long serverId;

    @Schema(description = "服务ID", example = "1")
    private Long serviceId;

    @Schema(description = "标签过滤条件", example = "{\"env\": \"prod\"}")
    private Map<String, String> labelFilters;

    @Schema(description = "通知配置", example = "{\"email\": true, \"sms\": false, \"webhook\": \"http://example.com/webhook\"}")
    private Map<String, Object> notificationConfig;

    @Schema(description = "恢复通知", example = "true")
    private Boolean recoveryNotification = true;

    @Schema(description = "抑制时间(秒)", example = "600")
    private Integer suppressionTime = 600;
    
    // 手动添加getter方法，以防Lombok注解不生效
    public String getName() {
        return this.name;
    }
    
    public String getDescription() {
        return this.description;
    }
    
    public String getMetricName() {
        return this.metricName;
    }
    
    public String getOperator() {
        return this.operator;
    }
    
    public Double getThreshold() {
        return this.threshold;
    }
    
    public Integer getDuration() {
        return this.duration;
    }
    
    public String getSeverity() {
        return this.severity;
    }
    
    public String getStatus() {
        return this.status;
    }
    
    public Long getServerId() {
        return this.serverId;
    }
    
    public Long getServiceId() {
        return this.serviceId;
    }
    
    public Map<String, String> getLabelFilters() {
        return this.labelFilters;
    }
    
    public Map<String, Object> getNotificationConfig() {
        return this.notificationConfig;
    }
    
    public Boolean getRecoveryNotification() {
        return this.recoveryNotification;
    }
    
    public Integer getSuppressionTime() {
        return this.suppressionTime;
    }
}