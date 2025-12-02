package com.opolis.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 监控仪表板创建请求DTO
 */
@Data
@Schema(description = "监控仪表板创建请求")
public class MonitoringDashboardCreateRequest {

    @NotBlank(message = "仪表板名称不能为空")
    @Schema(description = "仪表板名称", example = "系统监控仪表板")
    private String name;

    @Schema(description = "仪表板描述", example = "展示系统整体监控指标")
    private String description;

    @NotBlank(message = "仪表板类型不能为空")
    @Schema(description = "仪表板类型", example = "SYSTEM")
    private String type;

    @Schema(description = "是否公开", example = "true")
    private Boolean isPublic = false;

    @Schema(description = "仪表板配置", example = "{\"layout\": \"grid\", \"panels\": []}")
    private Map<String, Object> config;

    @Schema(description = "过滤条件", example = "{\"serverIds\": [1, 2, 3], \"timeRange\": \"1h\"}")
    private Map<String, Object> filters;

    @Schema(description = "标签列表", example = "[\"系统\", \"监控\"]")
    private List<String> tags;

    @Schema(description = "刷新间隔(秒)", example = "60")
    private Integer refreshInterval = 60;
}