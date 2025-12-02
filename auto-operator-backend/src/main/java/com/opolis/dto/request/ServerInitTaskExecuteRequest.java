package com.opolis.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 服务器初始化任务执行请求DTO
 */
@Data
public class ServerInitTaskExecuteRequest {

    /**
     * 任务ID
     */
    @NotNull(message = "任务ID不能为空")
    private Long taskId;

    /**
     * 服务器ID列表（可选，如果不指定则执行任务关联的所有服务器）
     */
    private List<Long> serverIds;

    /**
     * 任务参数（可选，覆盖任务中的参数）
     */
    private String parameters;
}