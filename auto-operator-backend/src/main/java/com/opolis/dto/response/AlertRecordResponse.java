package com.opolis.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 预警记录响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "预警记录响应")
public class AlertRecordResponse {

    @Schema(description = "预警记录ID", example = "1")
    private Long id;

    @Schema(description = "预警规则ID", example = "1")
    private Long ruleId;

    @Schema(description = "预警规则名称", example = "CPU使用率过高预警")
    private String ruleName;

    @Schema(description = "指标名称", example = "cpu_usage")
    private String metricName;

    @Schema(description = "当前值", example = "85.5")
    private Double currentValue;

    @Schema(description = "阈值", example = "80.0")
    private Double threshold;

    @Schema(description = "比较操作符", example = "GREATER_THAN")
    private String operator;

    @Schema(description = "严重级别", example = "WARNING")
    private String severity;

    @Schema(description = "预警状态", example = "OPEN")
    private String status;

    @Schema(description = "服务器ID", example = "1")
    private Long serverId;

    @Schema(description = "服务器名称", example = "web-server-01")
    private String serverName;

    @Schema(description = "服务ID", example = "1")
    private Long serviceId;

    @Schema(description = "服务名称", example = "nginx")
    private String serviceName;

    @Schema(description = "预警消息", example = "CPU使用率超过阈值，当前值85.5%，阈值80.0%")
    private String message;

    @Schema(description = "附加信息", example = "{\"location\": \"beijing\"}")
    private Map<String, Object> additionalInfo;

    @Schema(description = "通知状态", example = "SENT")
    private String notificationStatus;

    @Schema(description = "触发时间", example = "2023-01-01T12:00:00")
    private LocalDateTime triggeredAt;

    @Schema(description = "解决时间", example = "2023-01-01T12:30:00")
    private LocalDateTime resolvedAt;

    @Schema(description = "解决人", example = "admin")
    private String resolvedBy;

    @Schema(description = "解决备注", example = "重启服务后恢复正常")
    private String resolutionNote;

    @Schema(description = "创建时间", example = "2023-01-01T12:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间", example = "2023-01-01T12:30:00")
    private LocalDateTime updatedAt;
}