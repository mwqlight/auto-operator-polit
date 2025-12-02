package com.opolis.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 预警规则请求DTO
 */
@Data
@Schema(description = "预警规则请求")
public class AlertRuleRequest {

    @NotBlank(message = "规则名称不能为空")
    @Size(max = 100, message = "规则名称长度不能超过100个字符")
    @Schema(description = "规则名称", example = "CPU使用率过高预警")
    private String name;

    @Size(max = 500, message = "规则描述长度不能超过500个字符")
    @Schema(description = "规则描述", example = "当CPU使用率超过80%时触发预警")
    private String description;

    @NotBlank(message = "指标名称不能为空")
    @Schema(description = "指标名称", example = "CPU使用率")
    private String metricName;

    @NotBlank(message = "条件不能为空")
    @Schema(description = "条件", example = ">", allowableValues = {">", "<", ">=", "<=", "==", "!="})
    private String condition;

    @NotNull(message = "阈值不能为空")
    @Schema(description = "阈值", example = "80")
    private Double threshold;

    @NotBlank(message = "严重级别不能为空")
    @Schema(description = "严重级别", example = "high", allowableValues = {"low", "medium", "high", "critical"})
    private String severity;

    @Schema(description = "服务器ID", example = "server-001")
    private String serverId;

    @Schema(description = "服务ID", example = "service-001")
    private String serviceId;

    @NotNull(message = "执行频率不能为空")
    @Schema(description = "执行频率(秒)", example = "300")
    private Integer executionFrequency;

    @Schema(description = "通知配置", example = "{\"email\":[\"admin@example.com\"],\"webhook\":[\"http://example.com/webhook\"]}")
    private String notificationConfig;

    @Schema(description = "是否启用", example = "true")
    private Boolean isEnabled = true;

    @Schema(description = "创建者", example = "admin")
    private String creator;
}