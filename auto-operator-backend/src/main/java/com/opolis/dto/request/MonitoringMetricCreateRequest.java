package com.opolis.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

/**
 * 监控指标创建请求DTO
 */
@Data
@Schema(description = "监控指标创建请求")
public class MonitoringMetricCreateRequest {

    @NotBlank(message = "指标名称不能为空")
    @Schema(description = "指标名称", example = "cpu_usage")
    private String name;

    @NotBlank(message = "指标类型不能为空")
    @Schema(description = "指标类型", example = "SYSTEM")
    private String type;

    @NotNull(message = "指标值不能为空")
    @Schema(description = "指标值", example = "75.5")
    private Double value;

    @Schema(description = "指标单位", example = "%")
    private String unit;

    @Schema(description = "服务器ID", example = "1")
    private Long serverId;

    @Schema(description = "服务ID", example = "1")
    private Long serviceId;

    @Schema(description = "指标标签", example = "{\"location\": \"beijing\", \"env\": \"prod\"}")
    private Map<String, String> tags;

    @Schema(description = "指标描述", example = "CPU使用率")
    private String description;
}