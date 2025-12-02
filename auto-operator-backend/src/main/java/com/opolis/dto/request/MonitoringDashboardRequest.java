package com.opolis.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * 监控仪表板请求DTO
 */
@Data
@Schema(description = "监控仪表板请求")
public class MonitoringDashboardRequest {

    @NotBlank(message = "仪表板名称不能为空")
    @Size(max = 100, message = "仪表板名称长度不能超过100个字符")
    @Schema(description = "仪表板名称", example = "系统监控仪表板")
    private String name;

    @Size(max = 500, message = "仪表板描述长度不能超过500个字符")
    @Schema(description = "仪表板描述", example = "系统整体运行状态监控仪表板")
    private String description;

    @NotBlank(message = "仪表板类型不能为空")
    @Schema(description = "仪表板类型", example = "system", allowableValues = {"system", "application", "business", "custom"})
    private String type;

    @Schema(description = "是否公开", example = "true")
    private Boolean isPublic = false;

    @Schema(description = "标签", example = "[\"系统监控\",\"运维\"]")
    private List<String> tags;

    @NotBlank(message = "配置不能为空")
    @Schema(description = "配置", example = "{\"layout\":\"grid\",\"panels\":[{\"id\":1,\"title\":\"CPU使用率\",\"type\":\"chart\"}]}")
    private String config;

    @Schema(description = "创建者", example = "admin")
    private String creator;
}