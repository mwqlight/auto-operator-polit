package com.opolis.dto.response;

import com.opolis.entity.ServerInitTask;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 服务器初始化执行记录响应DTO
 */
@Data
public class ServerInitExecutionResponse {

    /**
     * 执行记录ID
     */
    private Long id;

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 任务名称
     */
    private String taskName;

    /**
     * 服务器信息
     */
    private ServerResponse server;

    /**
     * 执行状态
     */
    private ServerInitTask.InitTaskStatus status;

    /**
     * 执行输出
     */
    private String output;

    /**
     * 错误信息
     */
    private String error;

    /**
     * 退出码
     */
    private Integer exitCode;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 执行时长（秒）
     */
    private Integer duration;

    /**
     * 重试次数
     */
    private Integer retryCount;
}