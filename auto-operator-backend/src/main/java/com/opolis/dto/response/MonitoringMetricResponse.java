package com.opolis.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 监控指标响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "监控指标响应")
public class MonitoringMetricResponse {

    @Schema(description = "指标ID", example = "1")
    private Long id;

    @Schema(description = "指标名称", example = "cpu_usage")
    private String name;

    @Schema(description = "指标类型", example = "SYSTEM")
    private String type;

    @Schema(description = "指标值", example = "75.5")
    private Double value;

    @Schema(description = "指标单位", example = "%")
    private String unit;

    @Schema(description = "服务器ID", example = "1")
    private Long serverId;

    @Schema(description = "服务器名称", example = "web-server-01")
    private String serverName;

    @Schema(description = "服务ID", example = "1")
    private Long serviceId;

    @Schema(description = "服务名称", example = "nginx")
    private String serviceName;

    @Schema(description = "指标标签", example = "{\"location\": \"beijing\", \"env\": \"prod\"}")
    private Map<String, String> tags;

    @Schema(description = "指标描述", example = "CPU使用率")
    private String description;

    @Schema(description = "创建时间", example = "2023-01-01T12:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间", example = "2023-01-01T12:00:00")
    private LocalDateTime updatedAt;
}