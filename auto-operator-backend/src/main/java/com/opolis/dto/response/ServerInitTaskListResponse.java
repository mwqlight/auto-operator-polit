package com.opolis.dto.response;

import com.opolis.entity.ServerInitTask;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 服务器初始化任务列表响应DTO
 */
@Data
public class ServerInitTaskListResponse {

    /**
     * 任务ID
     */
    private Long id;

    /**
     * 任务名称
     */
    private String name;

    /**
     * 任务描述
     */
    private String description;

    /**
     * 任务类型
     */
    private ServerInitTask.InitTaskType type;

    /**
     * 任务状态
     */
    private ServerInitTask.InitTaskStatus status;

    /**
     * 当前重试次数
     */
    private Integer retryCount;

    /**
     * 最大重试次数
     */
    private Integer maxRetries;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 执行时间
     */
    private LocalDateTime executeTime;

    /**
     * 完成时间
     */
    private LocalDateTime completeTime;

    /**
     * 创建者
     */
    private String createdBy;

    /**
     * 服务器数量
     */
    private Integer serverCount;

    /**
     * 成功数量
     */
    private Integer successCount;

    /**
     * 失败数量
     */
    private Integer failureCount;

    /**
     * 运行中数量
     */
    private Integer runningCount;
}