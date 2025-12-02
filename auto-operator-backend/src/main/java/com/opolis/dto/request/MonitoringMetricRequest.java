package com.opolis.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 监控指标请求DTO
 */
@Data
@Schema(description = "监控指标请求")
public class MonitoringMetricRequest {

    @NotBlank(message = "指标名称不能为空")
    @Size(max = 100, message = "指标名称长度不能超过100个字符")
    @Schema(description = "指标名称", example = "CPU使用率")
    private String name;

    @Size(max = 500, message = "指标描述长度不能超过500个字符")
    @Schema(description = "指标描述", example = "服务器CPU使用率监控")
    private String description;

    @NotBlank(message = "指标类型不能为空")
    @Schema(description = "指标类型", example = "system", allowableValues = {"system", "application", "business", "custom"})
    private String type;

    @NotBlank(message = "指标单位不能为空")
    @Schema(description = "指标单位", example = "percent")
    private String unit;

    @Schema(description = "服务器ID", example = "server-001")
    private String serverId;

    @Schema(description = "服务ID", example = "service-001")
    private String serviceId;

    @Schema(description = "标签", example = "{\"env\":\"prod\",\"region\":\"us-west-1\"}")
    private String tags;

    @Schema(description = "采集频率(秒)", example = "60")
    private Integer collectionFrequency;

    @Schema(description = "保留天数", example = "30")
    private Integer retentionDays;

    @Schema(description = "是否启用", example = "true")
    private Boolean enabled = true;

    @Schema(description = "创建者", example = "admin")
    private String creator;
    
    // 手动添加getter方法，以防Lombok注解不生效
    public String getName() {
        return this.name;
    }
    
    public String getDescription() {
        return this.description;
    }
    
    public String getType() {
        return this.type;
    }
    
    public String getUnit() {
        return this.unit;
    }
    
    public String getServerId() {
        return this.serverId;
    }
    
    public String getServiceId() {
        return this.serviceId;
    }
    
    public String getTags() {
        return this.tags;
    }
    
    public Integer getCollectInterval() {
        return this.collectionFrequency;
    }
    
    public Integer getRetentionDays() {
        return this.retentionDays;
    }
    
    public Boolean getEnabled() {
        return this.enabled;
    }
    
    public String getCreator() {
        return this.creator;
    }
}