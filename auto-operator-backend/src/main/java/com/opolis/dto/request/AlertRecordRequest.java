package com.opolis.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 预警记录请求DTO
 */
@Data
@Schema(description = "预警记录请求")
public class AlertRecordRequest {

    @NotNull(message = "规则ID不能为空")
    @Schema(description = "规则ID", example = "1")
    private Long ruleId;

    @Schema(description = "服务器ID", example = "server-001")
    private String serverId;

    @Schema(description = "服务ID", example = "service-001")
    private String serviceId;

    @NotBlank(message = "指标名称不能为空")
    @Schema(description = "指标名称", example = "CPU使用率")
    private String metricName;

    @NotNull(message = "当前值不能为空")
    @Schema(description = "当前值", example = "85.5")
    private Double currentValue;

    @NotNull(message = "阈值不能为空")
    @Schema(description = "阈值", example = "80")
    private Double threshold;

    @NotBlank(message = "严重级别不能为空")
    @Schema(description = "严重级别", example = "high", allowableValues = {"low", "medium", "high", "critical"})
    private String severity;

    @NotBlank(message = "消息不能为空")
    @Size(max = 1000, message = "消息长度不能超过1000个字符")
    @Schema(description = "消息", example = "CPU使用率过高，当前值85.5%，超过阈值80%")
    private String message;

    @Size(max = 2000, message = "详情长度不能超过2000个字符")
    @Schema(description = "详情", example = "服务器server-001的CPU使用率持续过高，建议检查系统负载")
    private String details;

    @Schema(description = "是否已发送通知", example = "true")
    private Boolean notificationSent = false;

    @Schema(description = "创建者", example = "system")
    private String creator;
}