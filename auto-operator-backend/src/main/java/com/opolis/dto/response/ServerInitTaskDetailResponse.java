package com.opolis.dto.response;

import com.opolis.entity.ServerInitTask;
import com.opolis.entity.Server;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 服务器初始化任务详情响应DTO
 */
@Data
public class ServerInitTaskDetailResponse {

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
    private Integer timeoutSeconds;

    /**
     * 最大重试次数
     */
    private Integer maxRetries;

    /**
     * 当前重试次数
     */
    private Integer retryCount;

    /**
     * 创建者
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 执行时间
     */
    private LocalDateTime executeTime;

    /**
     * 完成时间
     */
    private LocalDateTime completeTime;

    /**
     * 关联的服务器列表
     */
    private List<ServerResponse> servers;

    /**
     * 执行记录列表
     */
    private List<ServerInitExecutionResponse> executions;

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