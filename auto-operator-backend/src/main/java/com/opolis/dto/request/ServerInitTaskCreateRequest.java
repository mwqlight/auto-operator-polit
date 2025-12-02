package com.opolis.dto.request;

import com.opolis.entity.ServerInitTask;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import lombok.Data;

import java.util.List;

/**
 * 服务器初始化任务创建请求DTO
 */
@Data
public class ServerInitTaskCreateRequest {

    /**
     * 任务名称
     */
    @NotBlank(message = "任务名称不能为空")
    private String name;

    /**
     * 任务描述
     */
    private String description;

    /**
     * 任务类型
     */
    @NotNull(message = "任务类型不能为空")
    private ServerInitTask.InitTaskType type;

    /**
     * 初始化脚本内容
     */
    private String script;

    /**
     * 初始化参数，JSON格式
     */
    private String parameters;

    /**
     * 超时时间（秒）
     */
    @Min(value = 1, message = "超时时间至少为1秒")
    @Max(value = 3600, message = "超时时间不能超过3600秒")
    private Integer timeoutSeconds = 600;

    /**
     * 最大重试次数
     */
    @Min(value = 0, message = "最大重试次数不能小于0")
    @Max(value = 10, message = "最大重试次数不能超过10")
    private Integer maxRetries = 0;

    /**
     * 目标服务器ID列表
     */
    @NotNull(message = "目标服务器不能为空")
    private List<Long> serverIds;
}